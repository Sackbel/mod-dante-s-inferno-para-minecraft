package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. El jefe del segundo círculo, con {@link Consorte}. De cerca araña y gira; de lejos manda el viento en línea recta. Puede quedarse
 * en el aire, donde no se la alcanza, y al final se lo pone a él encima.
 */
public class Reina extends Inseparable {
    private static final EntityDataAccessor<Boolean> VUELA = SynchedEntityData.defineId(Reina.class, EntityDataSerializers.BOOLEAN),
            VESTIDA = SynchedEntityData.defineId(Reina.class, EntityDataSerializers.BOOLEAN);
    public static final int TICKS_CONJURAR = 44, SUELTA = 28;
    private static final int[] DOBLE = {16, 29};
    private static final int AVISO_SOPLO = 32;
    private static final double LARGO_SOPLO = 17, ANCHO_SOPLO = 1.8;

    private int proximoSoplo = 80;
    private boolean conjurado, desgarrada, deshecha;
    private Vec3 cielo, rumbo = Vec3.ZERO;

    public Reina(EntityType<? extends Reina> tipo, Level nivel) { super(tipo, nivel); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(VUELA, false);
        datos.define(VESTIDA, false);
    }

    @Override public int almas() { return esCopia() ? 0 : 100; }
    @Override public int ticksMuerte() { return deshecha ? 1 : 80; }
    /** Al acabar su escena ya no está: que no quede un cuerpo cayendo. */
    public void deshacer() { deshecha = true; }

    /** Lo lleva puesto. */
    public boolean vestida() { return entityData.get(VESTIDA); }
    public void vestir(boolean si) { entityData.set(VESTIDA, si); }

    @Override
    public void igualar(Inseparable otro) {
        super.igualar(otro);
        vestir(otro instanceof Reina r && r.vestida());
    }

    // --- En el aire -----------------------------------------------------------------------------------

    public boolean vuela() { return entityData.get(VUELA); }

    /** Sube hasta ahí y se queda. */
    public void volar(Vec3 donde) {
        cielo = donde;
        entityData.set(VUELA, true);
        setNoGravity(true);
        if (accion() != Accion.CAMBIAR) iniciar(Accion.NINGUNA);
    }

    public void bajar() {
        cielo = null;
        entityData.set(VUELA, false);
        setNoGravity(false);
        resetFallDistance();
    }

    /** En el aire no persigue a nadie. */
    @Override protected boolean isImmobile() { return super.isImmobile() || cielo != null; }
    @Override public boolean causeFallDamage(float alto, float parte, DamageSource fuente) { return false; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || isNoAi()) return;
        if (proximoSoplo > 0) proximoSoplo--;
        if (cielo == null) return;
        Vec3 v = cielo.subtract(position());
        setDeltaMovement(v.length() > 3 ? v.normalize().scale(0.3) : v.scale(0.1));
        if (getTarget() != null) mirar(getTarget(), 6);
    }

    /** Alza los brazos: lo que venga después lo decide la pelea, que lo pregunta con {@link #gastarConjuro}. */
    public boolean conjurar() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        conjurado = false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 2, 0.6F);
        return true;
    }

    public boolean gastarConjuro() {
        boolean si = conjurado;
        conjurado = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (t == SUELTA) {
            conjurado = true;
            playSound(SoundEvents.PHANTOM_FLAP, 2, 0.4F);
        }
        if (t >= TICKS_CONJURAR) iniciar(Accion.NINGUNA);
    }

    // --- Con él encima --------------------------------------------------------------------------------

    /** Señalada por uno, el golpe fuerte del otro se lo arranca. */
    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (vestida() && !esCopia() && !abierto() && marcado() && golpe.esFuerte() && marcadoPor() != j) desgarrada = true;
        return super.factorDano(golpe, j);
    }

    public boolean gastarDesgarro() {
        boolean si = desgarrada;
        desgarrada = false;
        return si;
    }

    // --- Ataques --------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> DOBLE[0]; case CARGA -> AVISO_SOPLO; default -> 34; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 38; case ATAQUE_DOBLE -> 46; default -> 56; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < LARGO_SOPLO && proximoSoplo <= 0 && Math.abs(getTarget().getY() - getY()) < 2) {
            proximoSoplo = Math.round(130 * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.4) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.9F);
                golpear(3.5F, 130, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1, t == DOBLE[0] ? 1 : 0.8F);
                golpear(3.4F, 110, 0.7F);
                avanzar(0.3);
            }
            case CARGA -> soplar(t);
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.ELYTRA_FLYING, 0.5F, 1.4F);
                if (t != ticksAviso(a)) return;
                pisar(4.4F, 1.4F);
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.5F);
            }
            default -> { }
        }
    }

    /** Un soplo en línea recta: avisa en el suelo y no la sigue. */
    private void soplar(int t) {
        if (!(level() instanceof ServerLevel mundo)) return;
        if (t == 1) {
            if (getTarget() != null) mirar(getTarget(), 180);
            rumbo = Vec3.directionFromRotation(0, getYRot());
            for (double d = 2.5; d <= LARGO_SOPLO; d += 3) Efecto.en(mundo, Efecto.Clase.SOMBRA, position().add(rumbo.scale(d)), 0, (float) ANCHO_SOPLO, AVISO_SOPLO);
            playSound(SoundEvents.PHANTOM_SWOOP, 1.6F, 0.5F);
        }
        if (t != AVISO_SOPLO) return;
        playSound(SoundEvents.ENDER_DRAGON_FLAP, 2, 0.6F);
        for (double d = 2.5; d <= LARGO_SOPLO; d += 1.5) {
            Vec3 p = position().add(rumbo.scale(d));
            for (int i = 0; i < 5; i++) mundo.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, p.x + random.nextDouble() * 2.4 - 1.2, p.y + 0.3 + random.nextDouble() * 2, p.z + random.nextDouble() * 2.4 - 1.2, 0, rumbo.x, 0.1, rumbo.z, 0.9);
        }
        for (Player j : mundo.getEntitiesOfClass(Player.class, getBoundingBox().inflate(LARGO_SOPLO + 1, 0, LARGO_SOPLO + 1), j -> j.isAlive() && !j.isSpectator())) {
            Vec3 v = j.position().subtract(position());
            double lejos = v.x * rumbo.x + v.z * rumbo.z;
            if (lejos < 0 || lejos > LARGO_SOPLO + 1 || Math.abs(v.x * rumbo.z - v.z * rumbo.x) > ANCHO_SOPLO || Math.abs(v.y) > 2.5) continue;
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 1.2F)) continue;
            j.knockback(1.2, -rumbo.x, -rumbo.z);
            j.hurtMarked = true;
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VEX_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GHAST_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
