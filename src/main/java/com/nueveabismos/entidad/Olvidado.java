package com.nueveabismos.entidad;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Alma del Limbo cuyo nombre ya nadie recuerda. Enemigo básico del primer círculo. */
public class Olvidado extends Monster {
    public static final int ALMAS = 10;
    private static final byte EVENTO_ATAQUE = 4;

    public final AnimationState reposo = new AnimationState();
    public final AnimationState ataque = new AnimationState();

    public Olvidado(EntityType<? extends Olvidado> tipo, Level nivel) {
        super(tipo, nivel);
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) reposo.startIfStopped(tickCount);
    }

    @Override
    public boolean doHurtTarget(Entity objetivo) {
        level().broadcastEntityEvent(this, EVENTO_ATAQUE);
        return super.doHurtTarget(objetivo);
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ATAQUE) ataque.start(tickCount);
        else super.handleEntityEvent(evento);
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }

    @Override
    protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
}
