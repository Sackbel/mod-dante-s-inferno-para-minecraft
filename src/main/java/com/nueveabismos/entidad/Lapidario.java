package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Alma enorme que carga con su propia lápida: escudo cuando espera, maza cuando ataca. */
public class Lapidario extends EnemigoAbismo {
    private static final EntityDataAccessor<Integer> GUARDIA_ROTA =
            SynchedEntityData.defineId(Lapidario.class, EntityDataSerializers.INT);
    private static final int TICKS_GUARDIA_ROTA = 100;
    private static final float DANO_EN_GUARDIA = 0.2F;

    public final AnimationState reposo = new AnimationState(), guardia = new AnimationState(), barrido = new AnimationState(),
            aplastamiento = new AnimationState(), tambaleo = new AnimationState(), aturdido = new AnimationState();

    public Lapidario(EntityType<? extends Lapidario> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(GUARDIA_ROTA, 0);
    }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 70; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 22 : 30; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 40 : 56; }
    @Override public int almas() { return 40; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }

    /** La lápida lo cubre por delante salvo si ataca, está indefenso o le han roto la guardia. */
    public boolean enGuardia() { return entityData.get(GUARDIA_ROTA) == 0 && accion() == Accion.NINGUNA && isAggressive(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!enGuardia() || !Combate.alAlcance(this, j, 8, 150)) return 1;
        if (golpe == Movimiento.EMPUJON || golpe == Movimiento.CARGADO) {
            romperGuardia();
            return 1;
        }
        playSound(SoundEvents.SHIELD_BLOCK, 1, 0.5F);
        return DANO_EN_GUARDIA;
    }

    private void romperGuardia() {
        entityData.set(GUARDIA_ROTA, TICKS_GUARDIA_ROTA);
        iniciar(Accion.TAMBALEO);
        playSound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        entityData.set(GUARDIA_ROTA, TICKS_GUARDIA_ROTA);
    }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.2) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            reposo.startIfStopped(tickCount);
            guardia.animateWhen(enGuardia(), tickCount);
        } else if (entityData.get(GUARDIA_ROTA) > 0) {
            entityData.set(GUARDIA_ROTA, entityData.get(GUARDIA_ROTA) - 1);
        }
    }

    @Override
    protected void alCambiarAccion(Accion a) {
        barrido.animateWhen(a == Accion.ATAQUE, tickCount);
        aplastamiento.animateWhen(a == Accion.ATAQUE_IMPARABLE, tickCount);
        tambaleo.animateWhen(a == Accion.TAMBALEO, tickCount);
        aturdido.animateWhen(a == Accion.ATURDIDO || a == Accion.REMATADO, tickCount);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.5F);
            golpear(3.2F, 150, 1);
            return;
        }
        golpear(3.6F, 200, 1.6F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.7F);
        Vec3 p = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2));
        if (level() instanceof ServerLevel n) {
            n.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()),
                    p.x, p.y + 0.1, p.z, 60, 1.4, 0.1, 1.4, 0.15);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DEEPSLATE_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DEEPSLATE_BREAK; }
    @Override public float getVoicePitch() { return 0.6F; }
}
