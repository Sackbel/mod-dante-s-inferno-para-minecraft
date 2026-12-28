package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.Vec3;

/** Alma enorme que carga con su propia lápida: escudo cuando espera, maza cuando ataca. */
public class Lapidario extends EnemigoAbismo {
    private static final EntityDataAccessor<Integer> GUARDIA_ROTA =
            SynchedEntityData.defineId(Lapidario.class, EntityDataSerializers.INT);
    private static final int TICKS_GUARDIA_ROTA = 100;
    private static final float DANO_EN_GUARDIA = 0.2F;

    /** Solo cliente. */
    public final AnimationState guardia = new AnimationState();
    /** La carga: cuándo arranca, cuánto corre como mucho y cuánto espera para repetirla. */
    private static final int ARRANQUE = 24, CARRERA = 26, ESPERA_CARGA = 170;
    private int proximaCarga = 60;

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
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 22 : a == Accion.CARGA ? ARRANQUE : 30; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 40 : a == Accion.CARGA ? ARRANQUE + CARRERA : 56; }
    @Override public int ticksMuerte() { return 46; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }

    /** La lápida lo cubre por delante mientras espera y mientras carga, salvo si le han roto la guardia. */
    public boolean enGuardia() {
        return accion() == Accion.CARGA || entityData.get(GUARDIA_ROTA) == 0 && accion() == Accion.NINGUNA && isAggressive();
    }

    @Override public boolean cubierto(Player j) { return enGuardia(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!enGuardia() || !Combate.alAlcance(this, j, 8, 150)) return 1;
        if (golpe.rompeGuardia()) {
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
        if (distancia > 4.5 && distancia < 12 && proximaCarga <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5 && random.nextInt(15) == 0) {
            proximaCarga = Math.round(ESPERA_CARGA * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.2) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            guardia.animateWhen(enGuardia() && accion() == Accion.NINGUNA, tickCount);
            return;
        }
        if (proximaCarga > 0) proximaCarga--;
        if (entityData.get(GUARDIA_ROTA) > 0) entityData.set(GUARDIA_ROTA, entityData.get(GUARDIA_ROTA) - 1);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.CARGA) {
            if (t >= ARRANQUE) cargar(t);
            else if (t % 8 == 1) playSound(SoundEvents.DEEPSLATE_HIT, 0.9F, 0.5F);
            return;
        }
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.5F);
            golpear(3.2F, 150, 1);
            return;
        }
        golpear(3.6F, 200, 1.6F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.7F);
        Vec3 p = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2));
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, p, 1);
    }

    /** Corre en línea recta sin poder girar. Contra un muro se aturde él solo; si alcanza a un hermano o se le acaba el impulso, frena. */
    private void cargar(int t) {
        if (t == ARRANQUE) playSound(SoundEvents.RAVAGER_ROAR, 0.8F, 0.6F);
        if (t % 5 == 0) playSound(SoundEvents.DEEPSLATE_STEP, 1.5F, 0.5F);
        if (golpear(1.9F, 130, 1.2F)) {
            playSound(SoundEvents.ANVIL_LAND, 0.6F, 0.6F);
            iniciar(Accion.TAMBALEO);
            return;
        }
        if (t > ARRANQUE + 1 && horizontalCollision) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.6F);
            if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1);
            perderAguante(aguanteMaximo(), true);
            return;
        }
        for (EnemigoAbismo e : level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(0.3), e -> e != this && e.isAlive() && !e.esPesado())) {
            e.arrollado();
        }
        Vec3 delante = position().add(Vec3.directionFromRotation(0, getYRot()).scale(1.6));
        if (!level().getBlockState(BlockPos.containing(delante.x, getY() - 0.5, delante.z)).blocksMotion()
                && !level().getBlockState(BlockPos.containing(delante.x, getY() - 1.5, delante.z)).blocksMotion() || t >= ARRANQUE + CARRERA - 1) {
            iniciar(Accion.TAMBALEO);
            return;
        }
        avanzar(0.52);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DEEPSLATE_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DEEPSLATE_BREAK; }
    @Override public float getVoicePitch() { return 0.6F; }
}
