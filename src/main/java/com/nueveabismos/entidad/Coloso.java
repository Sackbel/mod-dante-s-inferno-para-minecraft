package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. El jefe del cuarto círculo. No anda: se hunde en el oro y sale en otra parte. Lleva una costra de monedas que lo protege tanto como gruesa
 * sea; a golpes se le cae, y sin ella queda a pecho descubierto un rato, hasta que vuelve a juntarla. Lo demás lo lleva {@code circulo/ColosoCuarto}.
 */
public class Coloso extends Jefe {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Coloso.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLAVADO = SynchedEntityData.defineId(Coloso.class, EntityDataSerializers.INT);
    /** Lo que tarda por debajo del oro, y a quién le hace una oferta. */
    private static final EntityDataAccessor<Integer> VIAJE = SynchedEntityData.defineId(Coloso.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TENTADO = SynchedEntityData.defineId(Coloso.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> COSTRA = SynchedEntityData.defineId(Coloso.class, EntityDataSerializers.BYTE);
    public static final int COSTRA_MAXIMA = 6;
    /** Hundirse, salir, y lo que se queda clavado por la campanada. */
    public static final int HUNDE = 18, SALE = 18, CLAVA = 140;
    /** Recoger lo que tenga cerca para rehacer la costra. */
    public static final int RECOGE = 50;
    public static final int AVISO_OLA = 34;
    /** Lo que avanza la ola en cada tick, y hasta dónde llega. */
    public static final float OLA = 0.7F, LARGO_OLA = 20;
    private static final float POR_MONEDA = 24, POR_PLACA = 0.14F;
    private static final int[] DOBLE = {18, 36}, NINGUNO = {}, TOS = {14, 24, 34};
    private static final double CERCA = 5.6, PRISA = 0.6;

    private Vec3 desde, hasta;
    private float golpeado, disgusto;
    private int sueltas, tope = COSTRA_MAXIMA;
    private boolean tose, pelado;
    private Player ultimo;
    private final Set<UUID> mojados = new HashSet<>();

    public Coloso(EntityType<? extends Coloso> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2000)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, 0);
        datos.define(CLAVADO, 0);
        datos.define(VIAJE, 0);
        datos.define(TENTADO, -1);
        datos.define(COSTRA, (byte) COSTRA_MAXIMA);
    }

    @Override protected float aguanteMaximo() { return 210; }
    @Override public int almas() { return 130; }
    @Override public int ticksMuerte() { return 90; }
    @Override public boolean isPushable() { return false; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(4, 3, 4); }

    // --- La costra ------------------------------------------------------------------------------------

    public int costra() { return entityData.get(COSTRA); }
    private void costra(int n) { entityData.set(COSTRA, (byte) Math.clamp(n, 0, COSTRA_MAXIMA)); }
    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    @Override public boolean cubierto(Player j) { return !abierto() && !distraidoCon(j) && costra() > 2; }

    /** Hasta dónde se la rehace. */
    public void tope(int n) { tope = n; }

    /** Se queda sin nada encima. */
    public void desnudar(int ticks) {
        costra(0);
        pelado = false;
        entityData.set(CLAVADO, 0);
        golpeado = 0;
        iniciar(Accion.TAMBALEO);
        abrir(ticks);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 2);
        playSound(SoundEvents.CHAIN_BREAK, 2.4F, 0.4F);
        playSound(SoundEvents.SHIELD_BREAK, 2, 0.5F);
    }

    /** Le devuelven monedas. Devuelve si le hacían falta. */
    public boolean cobrar(int n) {
        if (abierto() || !isAlive() || costra() >= tope) return false;
        costra(Math.min(tope, costra() + n));
        heal(getMaxHealth() * 0.004F * n);
        Efecto.sobre(this, Efecto.Clase.LUZ, 14);
        playSound(SoundEvents.CHAIN_FALL, 2, 0.6F);
        return true;
    }

    /** Cuántas se le han caído desde la última vez, y quién se las ha tirado. */
    public int gastarSueltas() {
        int n = sueltas;
        sueltas = 0;
        return n;
    }

    /** Si acaban de quitarle la última. */
    public boolean gastarPelado() {
        boolean si = pelado;
        pelado = false;
        return si;
    }

    public Player ultimo() { return ultimo; }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.COPPER_HIT, 1.4F, 0.5F + 0.05F * costra());
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        boolean tapado = j != null && !abierto() && !distraidoCon(j);
        float antes = getHealth();
        if (!super.hurt(fuente, tapado ? dano * (1 - POR_PLACA * costra()) : dano)) return false;
        if (j == null) return true;
        ultimo = j;
        if (distraidoCon(j)) disgusto += Math.max(antes - getHealth(), dano * 0.5F);
        // bajo las pesas, o con la mano tendida, lo tiene todo bien sujeto: a golpes no se le quita
        if (!tapado || fase() == 2 || ofreciendo() || costra() == 0) return true;
        golpeado += dano;
        while (golpeado >= POR_MONEDA && costra() > 0) {
            golpeado -= POR_MONEDA;
            costra(costra() - 1);
            sueltas++;
            if (costra() == 0) pelado = true;
            playSound(SoundEvents.CHAIN_BREAK, 1.6F, 0.8F);
        }
        return true;
    }

    @Override public void perderAguante(float cantidad, boolean fuerte) { if (abierto()) super.perderAguante(cantidad, fuerte); }

    /** Sin fuerzas también se le puede dar por vencido. */
    @Override
    public void vencer(ServerPlayer j) {
        abrir(20);
        super.vencer(j);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.ESCRIBIR; }

    @Override
    public void cambiarDeFase() {
        entityData.set(ABIERTO, 0);
        entityData.set(CLAVADO, 0);
        retirar();
        super.cambiarDeFase();
    }

    // --- Por debajo del oro ---------------------------------------------------------------------------

    /** Se hunde aquí y sale allí. */
    public boolean bucear(Vec3 a) {
        if (accion() != Accion.NINGUNA || clavado()) return false;
        desde = position();
        hasta = a;
        entityData.set(VIAJE, Math.max(14, (int) Math.round(desde.distanceTo(a) / PRISA)));
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.CHAIN_FALL, 2.4F, 0.4F);
        return true;
    }

    public int viaje() { return entityData.get(VIAJE); }
    public boolean buceando() { return accion() == Accion.ESCRIBIR; }
    /** Del todo bajo el oro. */
    @Override public boolean oculto() { return buceando() && tiempoAccion() > HUNDE && tiempoAccion() < HUNDE + viaje(); }
    @Override public boolean isInvulnerableTo(DamageSource f) { return super.isInvulnerableTo(f) || buceando() && !f.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY); }
    @Override protected void doPush(net.minecraft.world.entity.Entity e) { if (!oculto()) super.doPush(e); }

    public void clavar(int ticks) { entityData.set(CLAVADO, Math.max(entityData.get(CLAVADO), ticks)); }
    public boolean clavado() { return entityData.get(CLAVADO) > 0; }

    /** La campanada lo cuaja en el sitio: no se puede hundir. */
    @Override
    public void frenarConCampana(int ticks) {
        super.frenarConCampana(ticks);
        if (fase() != 2 || !libre() || abierto()) return;
        clavar(CLAVA);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.4F);
        playSound(SoundEvents.ANVIL_LAND, 2, 0.4F);
    }

    private void bucear(int t, int viaje) {
        if (hasta == null) {
            iniciar(Accion.NINGUNA);
            return;
        }
        ServerLevel n = (ServerLevel) level();
        if (t <= HUNDE) {
            if (t % 5 == 0) Efecto.sobre(this, Efecto.Clase.TIERRA, 1.6F);
            return;
        }
        if (t <= HUNDE + viaje) {
            Vec3 p = desde.lerp(hasta, (t - HUNDE) / (double) viaje);
            setPos(p);
            if (t % 3 == 0) Efecto.en(n, Efecto.Clase.OLA, p, 0, 0.12F, 12);
            if (t % 8 == 0) playSound(SoundEvents.CHAIN_STEP, 2.4F, 0.5F);
            if (t == HUNDE + viaje - 12) Efecto.en(n, Efecto.Clase.SOMBRA, hasta, 0, 4.4F, 16);
            return;
        }
        if (t == HUNDE + viaje + 4) {
            // aparta sin hacer mucho daño: ya ha avisado
            pisar(5, 0.6F);
            Efecto.sobre(this, Efecto.Clase.PISOTON, 2);
            for (Player j : n.getEntitiesOfClass(Player.class, getBoundingBox().inflate(3), j -> j.isAlive() && !j.isSpectator())) {
                j.knockback(1.2, getX() - j.getX(), getZ() - j.getZ());
                j.hurtMarked = true;
            }
        }
        if (t >= HUNDE + viaje + SALE) iniciar(Accion.NINGUNA);
    }

    // --- La oferta --------------------------------------------------------------------------------------

    /** Le tiende la mano a uno. Mientras, no ve venir al otro. */
    public boolean ofrecer(ServerPlayer j) {
        if (accion() != Accion.NINGUNA || abierto()) return false;
        disgusto = 0;
        entityData.set(TENTADO, j.getId());
        setTarget(j);
        iniciar(Accion.DISPUTAR);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.4F, 0.5F);
        return true;
    }

    public boolean ofreciendo() { return accion() == Accion.DISPUTAR && entityData.get(TENTADO) >= 0; }
    /** Parte de la vida que le han quitado con la mano tendida. */
    public float disgusto() { return disgusto / getMaxHealth(); }
    public void retirar() {
        entityData.set(TENTADO, -1);
        if (accion() == Accion.DISPUTAR) iniciar(Accion.NINGUNA);
    }
    private boolean distraidoCon(Player j) { return ofreciendo() && j.getId() != entityData.get(TENTADO); }

    // --- Ataques --------------------------------------------------------------------------------------------

    /** Con la ola ya anunciada no se vuelve. */
    @Override protected void mirar(LivingEntity o, float maximo) { if (accion() != Accion.CARGA) super.mirar(o, maximo); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        int abierto = entityData.get(ABIERTO), clavado = entityData.get(CLAVADO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
        if (clavado > 0) entityData.set(CLAVADO, clavado - 1);
        if (isNoAi() || accion() != Accion.NINGUNA) return;
        if (!abierto() && costra() == 0) iniciar(Accion.CONJURAR);
        else if (getTarget() != null) mirar(getTarget(), 3.5F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        switch (a) {
            case ESCRIBIR -> bucear(t, viaje());
            case CONJURAR -> {
                if (t % 10 == 0) {
                    playSound(SoundEvents.CHAIN_FALL, 2, 0.5F + t * 0.01F);
                    Efecto.sobre(this, Efecto.Clase.TIERRA, 1.4F);
                }
                if (t < RECOGE) return;
                costra(tope);
                Efecto.sobre(this, Efecto.Clase.LUZ, 24);
                iniciar(Accion.NINGUNA);
            }
            case DISPUTAR -> {
                if (getTarget() != null) mirar(getTarget(), 6);
                // en una escena solo es el gesto
                if (t > 400) iniciar(Accion.NINGUNA);
            }
            default -> { }
        }
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a != Accion.DISPUTAR && !level().isClientSide) entityData.set(TENTADO, -1);
        if (a == Accion.CARGA) mojados.clear();
        if (a == Accion.NINGUNA && fase() > 2) esperaAtaque = Math.round(esperaAtaque * 0.7F);
    }

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> TOS[0]; case CARGA -> AVISO_OLA; default -> 34; };
    }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; case ATAQUE_LARGO -> 52; case CARGA -> 66; default -> 62; }; }

    /** Lo que tira avisa en el suelo: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        int d = random.nextInt(10);
        if (distancia > CERCA) return d < 5 ? Accion.ATAQUE_LARGO : Accion.CARGA;
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 3 ? Accion.CARGA : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t == 8) playSound(SoundEvents.CHAIN_PLACE, 2, 0.4F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
                playSound(SoundEvents.CHAIN_FALL, 1.6F, 0.6F);
                golpear(7.4F, 170, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.ANVIL_LAND, 1, 0.5F);
                Efecto.sobre(this, Efecto.Clase.TIERRA, 1.6F);
                golpear(7.2F, 110, 0.7F);
            }
            case ATAQUE_LARGO -> {
                if (t == 4) playSound(SoundEvents.PLAYER_BURP, 2, 0.4F);
                for (int g : TOS) if (t == g) {
                    tose = true;
                    playSound(SoundEvents.CHAIN_BREAK, 2, 0.5F);
                }
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.CHAIN_PLACE, 2, 0.35F);
                if (t != ticksAviso(a)) return;
                pisar(8, 1.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 2.6F);
            }
            case CARGA -> romper(t);
            default -> { }
        }
    }

    /** Si acaba de toser oro sobre ellos. */
    public boolean gastarTos() {
        boolean si = tose;
        tose = false;
        return si;
    }

    /** Un anillo de monedas que crece a ras de suelo: se salta, o se esquiva al pasar. */
    private void romper(int t) {
        if (!(level() instanceof ServerLevel n)) return;
        if (t == 1) playSound(SoundEvents.CHAIN_FALL, 2, 0.4F);
        if (t == AVISO_OLA) {
            Efecto.en(n, Efecto.Clase.OLA, position(), 1, OLA, Math.round(LARGO_OLA / OLA));
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.6F);
        }
        float r = (t - AVISO_OLA) * OLA;
        if (r < 2.4F || r > LARGO_OLA) return;
        for (ServerPlayer j : n.players()) {
            double d = j.position().subtract(position()).horizontalDistance();
            if (j.isSpectator() || Caidos.caido(j) || Math.abs(d - r) > 0.8 || mojados.contains(j.getUUID())) continue;
            // a quien le pasa por debajo ya no le vuelve a pasar
            mojados.add(j.getUUID());
            if (j.getY() - getY() > 0.45 || Combate.esquivando(j)) continue;
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.1F);
            j.knockback(0.9, getX() - j.getX(), getZ() - j.getZ());
            j.hurtMarked = true;
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHAIN_STEP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return abierto() ? SoundEvents.WARDEN_HURT : SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
