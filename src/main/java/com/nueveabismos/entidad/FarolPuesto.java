package com.nueveabismos.entidad;

import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Farol en el suelo: cura a los hermanos dentro de su luz. Como la Segadora, el objeto nunca sale del inventario. */
public class FarolPuesto extends Entity {
    public static final int DURACION = 160;
    public static final float RADIO = 4.5F;
    /** Media vida de corazón cada tantos ticks: diez en total por jugador. */
    private static final int CADA = DURACION / 10;
    private static final EntityDataAccessor<Integer> DUENO = SynchedEntityData.defineId(FarolPuesto.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FORMA = SynchedEntityData.defineId(FarolPuesto.class, EntityDataSerializers.INT);
    private final Map<Integer, Integer> curado = new HashMap<>();
    private ServerPlayer dueno;

    public FarolPuesto(EntityType<? extends FarolPuesto> tipo, Level nivel) { super(tipo, nivel); }

    public void poner(ServerPlayer j) {
        dueno = j;
        entityData.set(FORMA, Mejora.forma(j, Arma.FAROL));
        entityData.set(DUENO, j.getId());
        moveTo(j.getX(), j.getY(), j.getZ(), j.getYRot(), 0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder datos) { datos.define(DUENO, -1).define(FORMA, 1); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            FueraDeLaMano.anotar(entityData.get(DUENO), this);
            for (int i = 0; i < 3; i++) {
                float a = random.nextFloat() * Mth.TWO_PI;
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + Mth.cos(a) * RADIO, getY() + 0.1, getZ() + Mth.sin(a) * RADIO, 0, 0.02, 0);
            }
            return;
        }
        if (dueno == null || !dueno.isAlive() || dueno.isRemoved() || dueno.level() != level() || !Combate.armado(dueno)) {
            discard();
            return;
        }
        // se apoya en el suelo, sin atravesar plataformas
        setDeltaMovement(0, onGround() ? 0 : getDeltaMovement().y - 0.04, 0);
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (tickCount % CADA == 0) {
            for (ServerPlayer j : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(RADIO), this::ilumina)) {
                if (!j.isAlive() || Caidos.caido(j) || j.getHealth() >= j.getMaxHealth() || curado.merge(j.getId(), 1, Integer::sum) > 10) continue;
                j.heal(1);
                j.serverLevel().sendParticles(ParticleTypes.HEART, j.getX(), j.getY(1.1), j.getZ(), 1, 0.2, 0.1, 0.2, 0);
            }
        }
        if (tickCount >= DURACION) Combate.recogerFarol(dueno);
    }

    private boolean ilumina(ServerPlayer j) { return Math.abs(j.getY() - getY()) < 3 && j.distanceToSqr(getX(), j.getY(), getZ()) <= RADIO * RADIO; }

    /** Mejora: su luz protege a los dos. */
    public static boolean ampara(ServerPlayer j) {
        return !j.level().getEntitiesOfClass(FarolPuesto.class, j.getBoundingBox().inflate(RADIO + 1),
                f -> f.dueno != null && f.ilumina(j) && Mejora.AMPARO.la(f.dueno)).isEmpty();
    }

    /** Forma que tenía el arma al dejar la mano. */
    public int forma() { return entityData.get(FORMA); }

    @Override
    public void remove(RemovalReason motivo) {
        if (!level().isClientSide) playSound(SoundEvents.LANTERN_BREAK, 0.8F, 0.7F);
        super.remove(motivo);
    }

    @Override protected void readAdditionalSaveData(CompoundTag datos) {}
    @Override protected void addAdditionalSaveData(CompoundTag datos) {}
}
