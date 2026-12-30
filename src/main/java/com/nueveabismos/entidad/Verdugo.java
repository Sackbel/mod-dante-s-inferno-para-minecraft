package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. No ve: va a por quien oye, y a ese le para los golpes con el mango. Cada golpe hace ruido, y los del que ya oye tapan los del otro.
 * En la segunda fase se para a escuchar, y entonces lo que hace falta es que no se mueva nadie: de eso se encarga {@code circulo/JefesSeptimo}.
 */
public class Verdugo extends Jefe {
    private static final EntityDataAccessor<Integer> OYE = SynchedEntityData.defineId(Verdugo.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CONFIADO = SynchedEntityData.defineId(Verdugo.class, EntityDataSerializers.BOOLEAN);
    public static final float PARADO = 0.25F, HERIDA = 1.25F;
    /** Ruido con el que se vuelve hacia alguien; lo que se va perdiendo, y lo que tapa cada golpe del otro. */
    public static final float SE_OYE = 100;
    private static final float SE_PIERDE = 0.3F, TAPA = 16, BASE = 6, POR_DANO = 1.2F, TOPE = 24;
    /** Lo que da para quedarse quietos, y hasta cuándo escucha. */
    public static final int GRACIA = 34, ESCUCHA = 110, SE_CONFIA = 150;
    private static final int RAJA = 26, SENALA = 10;
    private static final double DESDE = 2, HASTA = 17, PASO = 1, RADIO = 1.4;
    private static final int[] DOBLE = {20, 37}, NINGUNO = {};

    private final Map<UUID, Float> ruido = new HashMap<>();
    private final Set<Integer> alcanzados = new HashSet<>();
    private ServerPlayer oido, delator;
    private Vec3[] rumbos;
    private int confiado;
    private boolean cambio;

    public Verdugo(EntityType<? extends Verdugo> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1150)
                .add(Attributes.MOVEMENT_SPEED, 0.235)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(OYE, -1);
        datos.define(CONFIADO, false);
    }

    @Override protected float aguanteMaximo() { return 185; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 2.6; }
    @Override public int ticksMuerte() { return 80; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(2.4, 1.4, 2.4); }

    // --- El oído --------------------------------------------------------------------------------------------

    public ServerPlayer oido() { return oido; }
    public float ruido(Player j) { return ruido.getOrDefault(j.getUUID(), 0F); }
    public boolean confiado() { return entityData.get(CONFIADO); }
    public boolean escuchando() { return accion() == Accion.CONJURAR; }
    /** Cuando ya vale moverse mal: antes solo levanta las trompas. */
    public boolean atento() { return escuchando() && tiempoAccion() >= GRACIA; }

    /** Con null deja de oír a nadie en particular, y entonces cualquiera puede con él. */
    public void oir(ServerPlayer j) {
        if (oido == j) return;
        oido = j;
        cambio = j != null;
        entityData.set(OYE, j == null ? -1 : j.getId());
        ruido.clear();
        atender(j);
    }

    /** Si acaba de volverse hacia otro, una sola vez. */
    public boolean gastarCambio() {
        boolean si = cambio;
        cambio = false;
        return si;
    }

    /** Vale en los dos lados: así se ve a quién le para los golpes. */
    @Override public boolean cubierto(Player j) { return entityData.get(OYE) == j.getId() && !confiado() && !indefenso(); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        ServerPlayer j = fuente.getEntity() instanceof ServerPlayer x && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? x : null;
        boolean para = j != null && cubierto(j);
        if (!super.hurt(fuente, para ? dano * PARADO : j != null && confiado() ? dano * HERIDA : dano)) return false;
        if (j == null || !isAlive()) return true;
        if (para) playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.6F);
        if (escuchando()) delator = j;
        else if (oido != null && !confiado() && !indefenso()) sonar(j, dano);
        return true;
    }

    private void sonar(ServerPlayer j, float dano) {
        if (j == oido) {
            // dos ruidos a la vez: el de más cerca tapa al otro
            ruido.replaceAll((q, r) -> Math.max(0, r - TAPA));
            return;
        }
        if (ruido.merge(j.getUUID(), Math.min(TOPE, BASE + dano * POR_DANO), Float::sum) < SE_OYE) return;
        oir(j);
        playSound(SoundEvents.WARDEN_LISTENING_ANGRY, 2, 0.8F);
    }

    // --- Quedarse a escuchar ----------------------------------------------------------------------------------

    public boolean escuchar() {
        if (accion() != Accion.NINGUNA || confiado()) return false;
        delator = null;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.WARDEN_LISTENING, 2.4F, 0.6F);
        return true;
    }

    /** Alguien ha hecho ruido mientras escuchaba. */
    public void delatar(ServerPlayer j) { delator = j; }

    private void confiarse() {
        confiado = SE_CONFIA;
        entityData.set(CONFIADO, true);
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.WOOD_BREAK, 2, 0.5F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 20);
        perderAguante(aguanteMaximo() * 0.15F, false);
    }

    private void desconfiar() {
        confiado = 0;
        if (!confiado()) return;
        entityData.set(CONFIADO, false);
        playSound(SoundEvents.WOOD_PLACE, 2, 0.5F);
        if (accion() == Accion.ESCRIBIR) iniciar(Accion.NINGUNA);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (t % 24 == 0) playSound(SoundEvents.WARDEN_HEARTBEAT, 2, t < GRACIA ? 0.6F : 0.9F);
        if (delator != null && t < GRACIA) delator = null;
        if (delator != null) {
            ServerPlayer j = delator;
            delator = null;
            if (oido != null) oir(j);
            setTarget(j);
            iniciar(Accion.ATAQUE_LARGO);
            playSound(SoundEvents.WARDEN_ROAR, 1.4F, 1.1F);
        } else if (t >= ESCUCHA) confiarse();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        ruido.replaceAll((q, r) -> Math.max(0, r - SE_PIERDE));
        if (confiado > 0 && --confiado == 0) desconfiar();
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.003 && tickCount % 13 == 0) playSound(SoundEvents.ROOTED_DIRT_BREAK, 1.2F, 0.5F);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CONJURAR; }

    @Override
    public void cambiarDeFase() {
        desconfiar();
        super.cambiarDeFase();
    }

    /** No cae: echa raíces, y ahí se queda. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.RAICES, 2);
        Efecto.sobre(this, Efecto.Clase.TIERRA, 2);
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        playSound(SoundEvents.WOOD_BREAK, 2, 0.4F);
        discard();
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 23; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> RAJA; default -> 40; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; case ATAQUE_LARGO -> 56; default -> 70; }; }

    /** La raja avisa por el suelo: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 6 && distancia < 15) return Accion.ATAQUE_LARGO;
        if (distancia > 4) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t == 6) playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.5F);
                if (t == ticksAviso(a) - 2) avanzar(0.4);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.AXE_STRIP, 2, 0.5F);
                golpear(4.6F, 60, 1.15F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, t == DOBLE[0] ? 0.55F : 0.45F);
                golpear(4.6F, 150, 0.75F);
                avanzar(0.2);
            }
            case ATAQUE_LARGO -> { if (level() instanceof ServerLevel n) rajar(n, t); }
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.WARDEN_AGITATED, 1.6F, 0.6F);
                if (t != ticksAviso(a)) return;
                pisar(5.4F, 1.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.8F);
            }
            default -> { }
        }
    }

    /** Parte el suelo en línea recta; en la segunda fase, en tres. */
    private void rajar(ServerLevel n, int t) {
        if (t <= SENALA && getTarget() != null) mirar(getTarget(), 40);
        if (t == SENALA) {
            alcanzados.clear();
            Vec3 d = getTarget() == null ? Vec3.directionFromRotation(0, getYRot()) : getTarget().position().subtract(position()).multiply(1, 0, 1);
            d = d.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, getYRot()) : d.normalize();
            rumbos = fase() > 1 ? new Vec3[] {d, d.yRot(0.5F), d.yRot(-0.5F)} : new Vec3[] {d};
            for (Vec3 r : rumbos) for (double k = DESDE; k <= HASTA; k += 2.4) {
                Vec3 p = suelo(n, r, k);
                if (p == null) break;
                Efecto.en(n, Efecto.Clase.SOMBRA, p, 0, (float) RADIO, RAJA - SENALA + (int) (k / PASO));
            }
        }
        if (t == RAJA) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
            playSound(SoundEvents.WOOD_BREAK, 2, 0.5F);
        }
        if (t < RAJA || rumbos == null) return;
        double k = DESDE + (t - RAJA) * PASO;
        if (k > HASTA) return;
        for (int i = 0; i < rumbos.length; i++) {
            Vec3 p = rumbos[i] == null ? null : suelo(n, rumbos[i], k);
            rumbos[i] = p == null ? null : rumbos[i];
            if (p == null) continue;
            if (t % 2 == 0) {
                Efecto.en(n, Efecto.Clase.TIERRA, p, 1);
                n.playSound(null, p.x, p.y, p.z, SoundEvents.WOOD_BREAK, getSoundSource(), 1.2F, 0.6F);
            }
            for (ServerPlayer j : n.players()) {
                if (j.isSpectator() || !j.isAlive() || Caidos.caido(j) || alcanzados.contains(j.getId()) || Math.abs(j.getY() - p.y) > 1.4
                        || j.position().subtract(p).horizontalDistance() > RADIO) continue;
                if (j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.1F)) alcanzados.add(j.getId());
            }
        }
    }

    private Vec3 suelo(ServerLevel n, Vec3 rumbo, double d) {
        Vec3 p = position().add(rumbo.scale(d));
        var s = n.clip(new ClipContext(p.add(0, 1.4, 0), p.add(0, -2.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return s.getType() == HitResult.Type.MISS || s.isInside() ? null : s.getLocation();
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WARDEN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WARDEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.8F; }
}
