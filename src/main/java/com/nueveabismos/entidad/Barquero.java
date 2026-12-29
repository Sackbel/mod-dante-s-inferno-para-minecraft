package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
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
 * ALTO: destripa. El jefe del quinto círculo. Está de pie en el fondo y asoma de cintura para arriba por el borde: para cambiar de sitio se hunde y pasa por
 * debajo. Cuándo se cubre, cuándo no puede y a quién agarra lo lleva {@code circulo/BarqueroQuinto}.
 */
public class Barquero extends Jefe {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Barquero.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CUBIERTO = SynchedEntityData.defineId(Barquero.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> VIAJE = SynchedEntityData.defineId(Barquero.class, EntityDataSerializers.INT);
    /** Le han roto el remo. */
    private static final EntityDataAccessor<Boolean> SIN_REMO = SynchedEntityData.defineId(Barquero.class, EntityDataSerializers.BOOLEAN);
    /** Hundirse y salir, lo que tarda en cerrar la mano y cuándo cae el remo. */
    public static final int HUNDE = 18, SALE = 18, CIERRA = 40, REMAZO = 40;
    /** Lo que alcanza el remo, de su centro a la pala. */
    public static final double LARGO_REMO = 21;
    /** Lo que le duele cuando se cubre. */
    public static final float A_CUBIERTO = 0.3F;
    private static final int APUNTA = 24, MAXIMO_PRESA = 500;
    private static final int[] DOBLE = {18, 36}, NINGUNO = {};
    /** FONDO: no mucho más, o la pelea lo da por caído al abismo. */
    private static final double CERCA = 6.4, PRISA = 0.75, FONDO = 9, ANCHO_REMO = 2;

    private Vec3 desde, hasta, linea;
    private float sufrido;

    public Barquero(EntityType<? extends Barquero> tipo, Level nivel) {
        super(tipo, nivel);
        // no pisa la cubierta: pisa el fondo
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2100)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 8.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, 0);
        datos.define(CUBIERTO, true);
        datos.define(VIAJE, 0);
        datos.define(SIN_REMO, false);
    }

    @Override protected float aguanteMaximo() { return 220; }
    @Override public int almas() { return 150; }
    @Override public int ticksMuerte() { return 90; }
    @Override public boolean isPushable() { return false; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.SALPICADURA; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(9, 5, 9); }

    public boolean sinRemo() { return entityData.get(SIN_REMO); }
    public void sinRemo(boolean si) { entityData.set(SIN_REMO, si); }

    // --- Lo que le duele --------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    public void cubrir(boolean si) { if (entityData.get(CUBIERTO) != si) entityData.set(CUBIERTO, si); }
    /** Con el brazo metido hasta el hombro no se cubre de nadie. */
    @Override public boolean cubierto(Player j) { return entityData.get(CUBIERTO) && !abierto() && accion() != Accion.AGARRAR; }

    /** Se queda un rato sin poder defenderse. */
    public void descubrir(int ticks) {
        iniciar(Accion.TAMBALEO);
        abrir(ticks);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 2);
        playSound(SoundEvents.WARDEN_HURT, 2.4F, 0.5F);
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.WOOD_HIT, 1.4F, 0.5F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean tapa = fuente.getEntity() instanceof Player j && cubierto(j) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        float antes = getHealth();
        if (!super.hurt(fuente, tapa ? dano * A_CUBIERTO : dano)) return false;
        // aunque su vida no pueda bajar más por ahora, el golpe cuenta
        if (accion() == Accion.AGARRAR) sufrido += Math.max(antes - getHealth(), dano * 0.5F);
        return true;
    }

    @Override public void perderAguante(float cantidad, boolean fuerte) { if (abierto()) super.perderAguante(cantidad, fuerte); }

    @Override
    public void vencer(ServerPlayer j) {
        abrir(20);
        super.vencer(j);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.ESCRIBIR && accion() != Accion.AGARRAR; }

    @Override
    public void cambiarDeFase() {
        entityData.set(ABIERTO, 0);
        super.cambiarDeFase();
    }

    // --- Por debajo ---------------------------------------------------------------------------------------

    /** Se hunde aquí y asoma allí. */
    public boolean bucear(Vec3 a) {
        if (accion() != Accion.NINGUNA) return false;
        desde = position();
        hasta = a;
        entityData.set(VIAJE, Math.max(20, (int) Math.round(desde.distanceTo(a) / PRISA)));
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.4F, 0.4F);
        return true;
    }

    public int viaje() { return entityData.get(VIAJE); }
    public boolean buceando() { return accion() == Accion.ESCRIBIR; }
    @Override public boolean oculto() { return buceando() && tiempoAccion() > HUNDE && tiempoAccion() < HUNDE + viaje(); }
    @Override public boolean isPickable() { return super.isPickable() && !oculto(); }
    @Override protected void doPush(Entity e) { if (!oculto()) super.doPush(e); }
    @Override public boolean isInvulnerableTo(DamageSource f) { return super.isInvulnerableTo(f) || buceando() && !f.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    private void bucear(int t, int viaje) {
        if (hasta == null) {
            iniciar(Accion.NINGUNA);
            return;
        }
        if (t <= HUNDE) {
            if (t % 5 == 0) Efecto.sobre(this, Efecto.Clase.SALPICADURA, 2.4F);
            return;
        }
        if (t < HUNDE + viaje) {
            double k = (t - HUNDE) / (double) viaje;
            Vec3 p = desde.lerp(hasta, k);
            setPos(p.x, p.y - FONDO * Math.min(1, Math.min(k, 1 - k) * 5), p.z);
            // se le oye rozar la tablazón
            if (t % 9 == 0) level().playSound(null, p.x, p.y, p.z, SoundEvents.WOOD_BREAK, getSoundSource(), 1.6F, 0.4F);
            return;
        }
        if (t == HUNDE + viaje) {
            setPos(hasta);
            Efecto.sobre(this, Efecto.Clase.SALPICADURA, 3.4F);
            playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.4F, 0.5F);
        }
        if (t >= HUNDE + viaje + SALE) iniciar(Accion.NINGUNA);
    }

    // --- La mano ----------------------------------------------------------------------------------------------

    /** Mete el brazo por debajo del casco. A quién busca y si lo encuentra, lo dice la pelea. */
    public boolean buscar() {
        if (accion() != Accion.NINGUNA || abierto()) return false;
        sufrido = 0;
        iniciar(Accion.AGARRAR);
        playSound(SoundEvents.WARDEN_ANGRY, 2.4F, 0.5F);
        return true;
    }

    public boolean agarrando() { return accion() == Accion.AGARRAR; }
    /** Parte de su vida que le han hecho desde que metió el brazo. */
    public float sufrido() { return sufrido / getMaxHealth(); }

    // --- Ataques -------------------------------------------------------------------------------------------------

    /** Con el remo ya apuntado, o con el brazo metido, no se vuelve. */
    @Override
    protected void mirar(LivingEntity o, float maximo) {
        if (accion() == Accion.ATAQUE_LARGO && tiempoAccion() >= APUNTA) return;
        super.mirar(o, Math.min(maximo, 9));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
        if (!isNoAi() && accion() == Accion.NINGUNA && getTarget() != null) mirar(getTarget(), 3.5F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.ESCRIBIR) bucear(t, viaje());
        // por si la pelea lo dejara a medias
        else if (a == Accion.AGARRAR && t > MAXIMO_PRESA) iniciar(Accion.NINGUNA);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a == Accion.NINGUNA && fase() > 2) esperaAtaque = Math.round(esperaAtaque * 0.75F);
    }

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> REMAZO; default -> 36; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; case ATAQUE_LARGO -> 66; default -> 64; }; }

    /** El remo avisa en el suelo: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > LARGO_REMO - 1) return null;
        if (distancia > CERCA) return Accion.ATAQUE_LARGO;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 4 ? Accion.ATAQUE_LARGO : d < 7 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
                golpear(8.4F, 170, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.6F, 0.5F);
                golpear(8.2F, 110, 0.7F);
            }
            case ATAQUE_LARGO -> remar(t);
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.WARDEN_AGITATED, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(9, 1.5F);
                Vec3 p = position().add(getLookAngle().multiply(1, 0, 1).normalize().scale(4));
                Efecto.en((ServerLevel) level(), Efecto.Clase.PISOTON, p, 2.6F);
            }
            default -> { }
        }
    }

    /** El remo entero contra la cubierta: una raya de sombra, y hay que salirse de ella. */
    private void remar(int t) {
        if (!(level() instanceof ServerLevel n)) return;
        if (t == 4) playSound(SoundEvents.WOOD_STEP, 2.4F, 0.4F);
        if (t == APUNTA) {
            linea = Vec3.directionFromRotation(0, getYRot());
            for (double k = 4.6; k <= LARGO_REMO; k += 2.6) Efecto.en(n, Efecto.Clase.SOMBRA, position().add(linea.scale(k)), 0, (float) ANCHO_REMO, REMAZO - APUNTA);
        }
        if (t != REMAZO || linea == null) return;
        for (double k = 6; k <= LARGO_REMO; k += 5) Efecto.en(n, Efecto.Clase.PISOTON, position().add(linea.scale(k)), 1.1F);
        Vec3 pala = position().add(linea.scale(LARGO_REMO * 0.6));
        n.playSound(null, pala.x, pala.y, pala.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, getSoundSource(), 2, 0.5F);
        for (ServerPlayer j : n.players()) {
            Vec3 v = j.position().subtract(position());
            double a = v.x * linea.x + v.z * linea.z, l = Math.abs(v.x * linea.z - v.z * linea.x);
            if (j.isSpectator() || Caidos.caido(j) || a < 1 || a > LARGO_REMO + 1 || l > ANCHO_REMO || Math.abs(v.y) > 3 || Combate.esquivando(j)) continue;
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F);
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return oculto() ? null : SoundEvents.DROWNED_AMBIENT_WATER; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return abierto() ? SoundEvents.WARDEN_HURT : SoundEvents.DROWNED_HURT_WATER; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.4F; }
}
