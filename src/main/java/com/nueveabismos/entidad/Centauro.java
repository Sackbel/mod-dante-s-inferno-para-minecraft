package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Combate;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Élite: ronda desde lejos, elige a un hermano y le pasa por encima con la lanza. A ese le toca apartarse, y al otro, pegarle mientras pasa: así lo tumba.
 * De cerca pincha y se encabrita. Necesita sitio para correr.
 */
public class Centauro extends EnemigoAbismo {
    public static final int ARRANQUE = 28, CARRERA = 34;
    /** Antes de echar a correr ya se le puede tumbar, si se llega a tiempo. */
    private static final int VENTANA = 12;
    private static final int PINCHA = 20, PISA = 28, ESPERA = 130;
    private static final float DE_FRENTE = 0.35F, TUMBA = 0.6F;
    private static final double[] RONDA = {5.5, 7.5}, RONDA_LARGA = {7, 9};
    /** Entidad de aquel a quien apunta, o -1. */
    private static final EntityDataAccessor<Integer> PRESA = SynchedEntityData.defineId(Centauro.class, EntityDataSerializers.INT);

    private final Set<Integer> alcanzados = new HashSet<>();
    private int proxima = 50;

    public Centauro(EntityType<? extends Centauro> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 88)
                .add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 30);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(PRESA, -1);
    }

    @Override protected float aguanteMaximo() { return 50; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? PINCHA : a == Accion.CARGA ? ARRANQUE : PISA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 38 : a == Accion.CARGA ? ARRANQUE + CARRERA : 50; }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 11; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }
    @Override protected double seDetieneA() { return 2.6; }
    @Override protected double[] corro(boolean delante) { return delante ? RONDA : RONDA_LARGA; }

    public boolean corriendo() { return accion() == Accion.CARGA && tiempoAccion() >= ARRANQUE; }
    private boolean apuntando() { return accion() == Accion.CARGA && tiempoAccion() >= ARRANQUE - VENTANA; }

    /** Con la carga a punto espera en su ronda, en vez de acercarse a pinchar. */
    @Override protected boolean seLanza(double distancia) { return distancia < 4 || proxima <= 0 || proxima > 60; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.5 && distancia < 17 && proxima <= 0 && onGround() && getTarget() instanceof Player j && Math.abs(j.getY() - getY()) < 1.5) return Accion.CARGA;
        if (distancia > 3.8) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    public void iniciar(Accion a) {
        boolean cargaba = accion() == Accion.CARGA;
        super.iniciar(a);
        if (level().isClientSide) return;
        if (a == Accion.CARGA) {
            alcanzados.clear();
            proxima = Math.round(ESPERA * dificultad().espera) + ARRANQUE + CARRERA;
            entityData.set(PRESA, getTarget() == null ? -1 : getTarget().getId());
            if (getTarget() instanceof ServerPlayer j) {
                Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, ARRANQUE + 10);
                avisar(j);
            }
        } else if (cargaba) entityData.set(PRESA, -1);
    }

    private void avisar(ServerPlayer presa) {
        for (ServerPlayer j : presa.serverLevel().players()) if (!j.isSpectator() && j.distanceToSqr(this) < 30 * 30)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.lanza" + (j == presa ? "" : ".otro")), true);
    }

    // --- Golpes --------------------------------------------------------------------------------------

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.CARGA) {
            if (t == 3) playSound(SoundEvents.HORSE_ANGRY, 1.8F, 0.6F);
            if (t < ARRANQUE && t % 9 == 5) playSound(SoundEvents.HORSE_STEP_WOOD, 1.4F, 0.5F);
            if (t >= ARRANQUE) correr(t);
            return;
        }
        if (t == 4) playSound(a == Accion.ATAQUE ? SoundEvents.ARMOR_EQUIP_CHAIN.value() : SoundEvents.HORSE_ANGRY, 1.4F, 0.7F);
        if (a == Accion.ATAQUE && t == PINCHA - 2) avanzar(0.45);
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.7F);
            golpear(4, 60, 1.1F);
            return;
        }
        golpear(3.8F, 360, 1.5F);
        playSound(SoundEvents.HORSE_LAND, 2, 0.5F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 0.8F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.3F);
    }

    /** En línea recta y sin poder girar: pasa de largo, y a los suyos también se los lleva. */
    private void correr(int t) {
        if (t == ARRANQUE) playSound(SoundEvents.RAVAGER_ROAR, 0.7F, 1.3F);
        if (t % 4 == 0) playSound(SoundEvents.HORSE_GALLOP, 1.8F, 0.6F);
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(3), j -> j.isAlive() && !j.isSpectator() && !alcanzados.contains(j.getId()))) {
            if (Caidos.caido(j) || !Combate.alAlcance(this, j, 2.2F, 100)) continue;
            // quien esquiva a tiempo ya no se lo encuentra otra vez en la misma pasada
            alcanzados.add(j.getId());
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F)) continue;
            playSound(SoundEvents.TRIDENT_HIT, 1.4F, 0.7F);
        }
        for (EnemigoAbismo e : level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(0.3), e -> e != this && e.isAlive() && !e.esPesado() && !(e instanceof Centauro))) e.arrollado();
        if (t > ARRANQUE + 2 && horizontalCollision) {
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.7F);
            if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1);
            tumbar();
            return;
        }
        Vec3 delante = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2.2));
        boolean suelo = false;
        for (double y : new double[] {-0.5, -1.5}) suelo |= level().getBlockState(BlockPos.containing(delante.x, getY() + y, delante.z)).blocksMotion();
        if (!suelo) iniciar(Accion.TAMBALEO);
        else avanzar(0.66);
    }

    /** Se le va el cuerpo de lado. A la segunda, ya no se levanta a tiempo. */
    private void tumbar() {
        playSound(SoundEvents.HORSE_DEATH, 1.6F, 0.7F);
        playSound(SoundEvents.HORSE_LAND, 2, 0.5F);
        iniciar(Accion.NINGUNA);
        perderAguante(aguanteMaximo() * TUMBA, true);
        if (accion() != Accion.ATURDIDO) iniciar(Accion.DERRIBADO);
        setDeltaMovement(getDeltaMovement().multiply(0.3, 1, 0.3));
    }

    // --- De frente y de lado ----------------------------------------------------------------------

    /** Si su presa está sola, cualquiera puede tumbarlo. */
    private boolean hayOtro(Player presa) {
        return level().players().stream().anyMatch(o -> o != presa && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 40 * 40);
    }

    /** Vale en los dos lados: así se ve que le toca al otro. */
    @Override
    public boolean cubierto(Player j) { return accion() == Accion.CARGA && entityData.get(PRESA) == j.getId() && hayOtro(j); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.8F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        boolean suyo = j != null && cubierto(j), delOtro = j != null && !suyo && apuntando();
        if (!super.hurt(fuente, suyo ? dano * DE_FRENTE : dano)) return false;
        if (delOtro && !level().isClientSide && isAlive() && accion() == Accion.CARGA) {
            Efecto.sobre(this, Efecto.Clase.CHOQUE, getYRot() + 90, 1.6F, 0);
            tumbar();
        }
        return true;
    }

    /** Pesa demasiado para que vuele: solo se cae. */
    @Override
    public void reaccionar(Movimiento.Reaccion r, Player j) { if (r == Movimiento.Reaccion.DERRIBO && accion() != Accion.CARGA) super.reaccionar(r, j); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (proxima > 0) proxima--;
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.004 && tickCount % 7 == 0) playSound(SoundEvents.HORSE_STEP, 0.9F, 0.6F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SKELETON_HORSE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.SKELETON_HORSE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SKELETON_HORSE_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}
