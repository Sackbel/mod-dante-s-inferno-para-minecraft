package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import java.util.EnumSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Alma del Limbo cuyo nombre ya nadie recuerda. Enemigo básico del primer círculo. */
public class Olvidado extends EnemigoAbismo {
    public static final int ALMAS = 10;
    private static final int TICKS_EMBESTIDA = 7;
    private static final int ATACANTES_A_LA_VEZ = 2;

    public final AnimationState reposo = new AnimationState();
    public final AnimationState zarpazo = new AnimationState();
    public final AnimationState embestida = new AnimationState();
    public final AnimationState tambaleo = new AnimationState();
    public final AnimationState aturdido = new AnimationState();

    private int esperaAtaque = 20;
    private boolean yaGolpeo;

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
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 30 : 40; }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Acechar());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void iniciar(Accion accion) {
        // Solo un ataque propio reinicia la espera: si no, golpearlo sin parar lo dejaría indefenso.
        if (accion == Accion.NINGUNA) esperaAtaque = estaAtacando() ? 14 + random.nextInt(18) : Math.max(esperaAtaque, 6);
        super.iniciar(accion);
        yaGolpeo = false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) reposo.startIfStopped(tickCount);
        else if (esperaAtaque > 0) esperaAtaque--;
    }

    @Override
    protected void alCambiarAccion(Accion a) {
        zarpazo.animateWhen(a == Accion.ATAQUE, tickCount);
        embestida.animateWhen(a == Accion.ATAQUE_IMPARABLE, tickCount);
        tambaleo.animateWhen(a == Accion.TAMBALEO, tickCount);
        aturdido.animateWhen(a == Accion.ATURDIDO || a == Accion.REMATADO, tickCount);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        int aviso = ticksAviso(a);
        if (a == Accion.ATAQUE) {
            if (t == aviso) golpear(2.4F, 110, 1);
        } else if (t >= aviso && t < aviso + TICKS_EMBESTIDA) {
            if (t == aviso) playSound(SoundEvents.VEX_CHARGE, 1, 0.6F);
            Vec3 frente = Vec3.directionFromRotation(0, getYRot()).scale(0.62);
            setDeltaMovement(frente.x, getDeltaMovement().y, frente.z);
            if (!yaGolpeo) golpear(1.3F, 140, 1.75F);
        }
    }

    private void golpear(float alcance, float arco, float multiplicador) {
        float dano = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplicador;
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(alcance + 1),
                j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, alcance, arco))) {
            yaGolpeo = true;
            j.hurt(damageSources().mobAttack(this), dano);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }

    /** Se acerca y elige ataque. Solo dos Olvidados atacan a la vez al mismo jugador. */
    private class Acechar extends Goal {
        private int recalcular, cambioLado;
        private float lado = 0.5F;

        Acechar() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() {
            LivingEntity o = getTarget();
            return o != null && o.isAlive();
        }

        @Override public void start() { recalcular = 0; setAggressive(true); }
        @Override public void stop() { getNavigation().stop(); setAggressive(false); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity o = getTarget();
            if (o == null || accion() != Accion.NINGUNA) return;
            getLookControl().setLookAt(o, 30, 30);
            double distancia = distanceTo(o);
            boolean turno = esperaAtaque <= 0 && atacantesDe(o) < ATACANTES_A_LA_VEZ;
            if (!turno && distancia < 5.5 && hasLineOfSight(o)) {
                rodear(o, distancia);
                return;
            }
            if (distancia < 2) getNavigation().stop();
            else if (--recalcular <= 0) {
                recalcular = 6;
                getNavigation().moveTo(o, distancia > 7 || turno ? 1.35 : 1);
            }
            if (!turno || !hasLineOfSight(o)) return;
            if (distancia < 2.6) iniciar(random.nextInt(4) == 0 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE);
            else if (distancia > 3.5 && distancia < 6 && random.nextInt(25) == 0) iniciar(Accion.ATAQUE_IMPARABLE);
        }

        /** Se mueve en círculo a media distancia mientras espera su turno. */
        private void rodear(LivingEntity o, double distancia) {
            getNavigation().stop();
            if (--cambioLado <= 0) {
                cambioLado = 25 + random.nextInt(35);
                lado = random.nextBoolean() ? 0.9F : -0.9F;
            }
            lookAt(o, 30, 30);
            getMoveControl().strafe(distancia > 3.6 ? 0.8F : distancia < 2.7 ? -0.9F : 0, lado);
        }

        private int atacantesDe(LivingEntity o) {
            return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(10),
                    e -> e != Olvidado.this && e.estaAtacando() && e.getTarget() == o).size();
        }
    }
}
