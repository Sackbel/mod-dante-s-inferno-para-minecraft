package com.nueveabismos.entidad;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Alma del Limbo cuyo nombre ya nadie recuerda. Enemigo ligero: todos sus ataques admiten parry. */
public class Olvidado extends EnemigoAbismo {
    public static final int ALMAS = 5;
    /** La carrera empieza antes del golpe para que el impacto coincida con el final del anillo. */
    private static final int INICIO_EMBESTIDA = 13;
    private static final int[] DOBLE = {15, 28};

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
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 17 : a == Accion.ATAQUE_DOBLE ? DOBLE[0] : 20; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 30 : a == Accion.ATAQUE_DOBLE ? 42 : 38; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }
    @Override public int almas() { return ALMAS; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 2.6) return random.nextInt(3) == 0 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
        return distancia > 3.5 && distancia < 6 && random.nextInt(25) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE) {
            if (t == ticksAviso(a)) golpear(2.4F, 110, 1);
            return;
        }
        if (a == Accion.ATAQUE_DOBLE) {
            // entre un zarpazo y otro da un paso para no quedarse corto
            if (t > DOBLE[0] + 4 && t < DOBLE[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 1.6) avanzar(0.2);
            if (t == DOBLE[0] || t == DOBLE[1]) {
                playSound(SoundEvents.PLAYER_ATTACK_WEAK, 0.8F, t == DOBLE[0] ? 0.7F : 0.55F);
                golpear(2.4F, 110, 0.85F);
            }
            return;
        }
        if (t == INICIO_EMBESTIDA) playSound(SoundEvents.VEX_CHARGE, 1, 0.6F);
        if (t >= INICIO_EMBESTIDA && t < ticksAviso(a) && (getTarget() == null || distanceTo(getTarget()) > 1.7)) {
            avanzar(0.62);
        }
        if (t == ticksAviso(a)) golpear(2.2F, 120, 1.4F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
}
