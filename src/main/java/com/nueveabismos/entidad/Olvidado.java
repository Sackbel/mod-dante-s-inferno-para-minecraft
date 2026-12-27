package com.nueveabismos.entidad;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Alma del Limbo cuyo nombre ya nadie recuerda. Enemigo ligero: todos sus ataques admiten parry. */
public class Olvidado extends EnemigoAbismo {
    public static final int ALMAS = 10;
    /** La carrera empieza antes del golpe para que el impacto coincida con el final del anillo. */
    private static final int INICIO_EMBESTIDA = 13;

    public final AnimationState reposo = new AnimationState(), zarpazo = new AnimationState(), embestida = new AnimationState(),
            tambaleo = new AnimationState(), aturdido = new AnimationState(), derribado = new AnimationState(),
            lanzado = new AnimationState(), enraizado = new AnimationState();

    public Olvidado(EntityType<? extends Olvidado> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override protected float aguanteMaximo() { return 28; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 17 : 20; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 30 : 38; }
    @Override public int almas() { return ALMAS; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 2.6) return Accion.ATAQUE;
        return distancia > 3.5 && distancia < 6 && random.nextInt(25) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) reposo.startIfStopped(tickCount);
    }

    @Override
    protected void alCambiarAccion(Accion a) {
        zarpazo.animateWhen(a == Accion.ATAQUE, tickCount);
        embestida.animateWhen(a == Accion.ATAQUE_LARGO, tickCount);
        tambaleo.animateWhen(a == Accion.TAMBALEO, tickCount);
        aturdido.animateWhen(a == Accion.ATURDIDO || a == Accion.REMATADO, tickCount);
        derribado.animateWhen(a == Accion.DERRIBADO, tickCount);
        lanzado.animateWhen(a == Accion.LANZADO, tickCount);
        enraizado.animateWhen(a == Accion.ENRAIZADO, tickCount);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE) {
            if (t == ticksAviso(a)) golpear(2.4F, 110, 1);
            return;
        }
        if (t == INICIO_EMBESTIDA) playSound(SoundEvents.VEX_CHARGE, 1, 0.6F);
        if (t >= INICIO_EMBESTIDA && t < ticksAviso(a) && (getTarget() == null || distanceTo(getTarget()) > 1.7)) {
            Vec3 frente = Vec3.directionFromRotation(0, getYRot()).scale(0.62);
            setDeltaMovement(frente.x, getDeltaMovement().y, frente.z);
        }
        if (t == ticksAviso(a)) golpear(2.2F, 120, 1.4F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
}
