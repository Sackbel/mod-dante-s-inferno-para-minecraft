package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Dos mandíbulas que andan solas. Corre a comerse a los muertos: mientras come le duele más y un golpe fuerte se lo quita de la boca,
 * pero si acaba queda harta, más grande y más dura.
 */
public class Boca extends EnemigoAbismo {
    public static final int TICKS_COMER = 48;
    private static final int SALTO = 13, CAIDA = 22, PACIENCIA = 100;
    private static final double OLFATO = 10;
    private static final float DANO_COMIENDO = 1.6F, CURA_BOCADO = 5;
    private static final ResourceLocation HARTAZGO = NueveAbismos.id("hartazgo");
    private static final EntityDataAccessor<Boolean> HARTA = SynchedEntityData.defineId(Boca.class, EntityDataSerializers.BOOLEAN);

    /** Lo que va a comerse, y a quién avisa cuando ya no queda. */
    private Vec3 comida;
    private Runnable alAcabar;

    public Boca(EntityType<? extends Boca> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(HARTA, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new Festin());
    }

    public boolean harta() { return entityData.get(HARTA); }
    public boolean comiendo() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return harta() ? 30 : 18; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 15 : CAIDA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 28 : 40; }
    @Override public int almas() { return Olvidado.ALMAS; }
    @Override protected double seDetieneA() { return 1.6; }
    @Override public float factorDano(Movimiento golpe, Player j) { return comiendo() ? DANO_COMIENDO : 1; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 2) return Accion.ATAQUE;
        return distancia > 2.5 && distancia < 5.4 && onGround() && random.nextInt(5) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 3) playSound(SoundEvents.HOGLIN_ANGRY, 0.7F, a == Accion.ATAQUE ? 1.3F : 0.9F);
        if (a == Accion.ATAQUE_LARGO && t == SALTO && getTarget() != null) {
            avanzar(Math.min(1.15, Math.max(0, distanceTo(getTarget()) - 1) / 4.2));
            setDeltaMovement(getDeltaMovement().add(0, 0.32, 0));
            hasImpulse = true;
        }
        if (t != ticksAviso(a)) return;
        playSound(SoundEvents.EVOKER_FANGS_ATTACK, 0.8F, harta() ? 0.7F : 1.1F);
        if (golpear(a == Accion.ATAQUE ? 1.9F : 1.7F, 120, a == Accion.ATAQUE ? 1 : 1.2F)) heal(CURA_BOCADO);
    }

    // --- El hambre -----------------------------------------------------------------------------

    /** Ha muerto alguien: la más cercana con hambre va a por él. */
    static void oler(EnemigoAbismo muerto) {
        muerto.level().getEntitiesOfClass(Boca.class, muerto.getBoundingBox().inflate(OLFATO, 3, OLFATO), b -> b != muerto && b.conHambre())
                .stream().min(Comparator.comparingDouble(muerto::distanceToSqr)).ifPresent(b -> b.ofrecer(muerto.position(), null));
    }

    public boolean conHambre() { return isAlive() && !harta() && comida == null && !indefenso() && !surgiendo(); }

    /** @param alAcabar lo que hacer cuando se lo coma, se lo quiten o renuncie a ello; puede ser null */
    public boolean ofrecer(Vec3 donde, Runnable alAcabar) {
        if (!conHambre()) return false;
        comida = donde;
        this.alAcabar = alAcabar;
        playSound(SoundEvents.HOGLIN_AMBIENT, 1, 1.5F);
        return true;
    }

    private void dejarComida() {
        Runnable r = alAcabar;
        comida = null;
        alAcabar = null;
        if (r != null) r.run();
    }

    @Override
    public void iniciar(Accion a) {
        boolean comia = comiendo();
        super.iniciar(a);
        if (comia && a != Accion.CONJURAR) dejarComida();
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (t % 8 == 0) {
            playSound(SoundEvents.GENERIC_EAT, 1, 0.5F + t * 0.006F);
            if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.SANGRE, position().add(getLookAngle().multiply(0.8, 0, 0.8)), random.nextInt(360), 0.4F, 0);
        }
        if (t < TICKS_COMER) return;
        entityData.set(HARTA, true);
        getAttribute(Attributes.SCALE).addOrUpdateTransientModifier(new AttributeModifier(HARTAZGO, 0.35, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        getAttribute(Attributes.MAX_HEALTH).addOrUpdateTransientModifier(new AttributeModifier(HARTAZGO, 0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        getAttribute(Attributes.ATTACK_DAMAGE).addOrUpdateTransientModifier(new AttributeModifier(HARTAZGO, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        setHealth(getMaxHealth());
        playSound(SoundEvents.PLAYER_BURP, 1.6F, 0.4F);
        Efecto.sobre(this, Efecto.Clase.TIERRA, 1.2F);
        iniciar(Accion.NINGUNA);
    }

    @Override
    public void remove(RemovalReason motivo) {
        super.remove(motivo);
        dejarComida();
    }

    private class Festin extends Goal {
        private int lleva;

        Festin() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { return comida != null && !indefenso(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() { lleva = 0; }
        @Override public void stop() { getNavigation().stop(); }

        @Override
        public void tick() {
            if (comida == null || isImmobile()) return;
            getLookControl().setLookAt(comida.x, comida.y + 0.3, comida.z);
            if (position().subtract(comida).horizontalDistance() < 1.2 && Math.abs(getY() - comida.y) < 2) iniciar(Accion.CONJURAR);
            else if (++lleva > PACIENCIA) dejarComida();
            else if (lleva % 5 == 1) getNavigation().moveTo(comida.x, comida.y, comida.z, 1.5);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (harta() ? 0.7F : 1.2F); }
}
