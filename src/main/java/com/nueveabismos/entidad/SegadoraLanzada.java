package com.nueveabismos.entidad;

import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Combate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Segadora en el aire. El objeto nunca sale del inventario: si esto desaparece, el arma vuelve a la mano. */
public class SegadoraLanzada extends Entity {
    public static final byte VUELO = 0, CLAVADA = 1, REGRESO = 2;
    private static final EntityDataAccessor<Integer> DUENO = SynchedEntityData.defineId(SegadoraLanzada.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FORMA = SynchedEntityData.defineId(SegadoraLanzada.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> ESTADO = SynchedEntityData.defineId(SegadoraLanzada.class, EntityDataSerializers.BYTE);
    private static final int VUELO_MAXIMO = 16;
    private static final double VELOCIDAD = 1.35, ALCANCE_RAICES = 3;

    /** Solo cliente: última posición recibida; se aplica en cada tick para que el vuelo se vea fluido. */
    private Vec3 recibida;
    private ServerPlayer dueno;
    private LivingEntity victima;
    /** Va derecha a ella, sin herir a nadie ni chocar por el camino. */
    private BlockPos palanca;
    /** Mejora: los demás enemigos que alcanzan sus raíces. */
    private final List<EnemigoAbismo> sujetos = new ArrayList<>();
    private final Set<Integer> golpeados = new HashSet<>();

    public SegadoraLanzada(EntityType<? extends SegadoraLanzada> tipo, Level nivel) {
        super(tipo, nivel);
        noPhysics = true;
    }

    public void lanzar(ServerPlayer j, Vec3 direccion) {
        dueno = j;
        entityData.set(FORMA, Mejora.forma(j, Arma.SEGADORA));
        entityData.set(DUENO, j.getId());
        Vec3 p = j.getEyePosition().add(direccion.scale(0.6)).add(0, -0.3, 0);
        moveTo(p.x, p.y, p.z, j.getYRot(), 0);
        setDeltaMovement(direccion.scale(VELOCIDAD));
    }

    public void dirigir(ServerPlayer j, BlockPos p) {
        lanzar(j, p.getCenter().add(0, 0.8, 0).subtract(j.getEyePosition()).normalize());
        palanca = p;
    }

    public byte estado() { return entityData.get(ESTADO); }

    public void regresar() {
        if (estado() == REGRESO) return;
        soltar();
        victima = null;
        golpeados.clear();
        entityData.set(ESTADO, REGRESO);
        playSound(SoundEvents.TRIDENT_RETURN, 1, 0.7F);
    }

    private void soltar() {
        if (victima instanceof EnemigoAbismo e) e.soltarRaices();
        sujetos.forEach(EnemigoAbismo::soltarRaices);
        sujetos.clear();
    }

    /** Forma que tenía el arma al dejar la mano. */
    public int forma() { return entityData.get(FORMA); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        datos.define(DUENO, -1);
        datos.define(FORMA, 1);
        datos.define(ESTADO, VUELO);
    }

    @Override
    public void lerpTo(double x, double y, double z, float giro, float inclinacion, int pasos) { recibida = new Vec3(x, y, z); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (recibida != null) setPos(recibida);
            FueraDeLaMano.anotar(entityData.get(DUENO), this);
            return;
        }
        if (dueno == null || !dueno.isAlive() || dueno.isRemoved() || dueno.level() != level() || !Combate.armado(dueno)
                || distanceToSqr(dueno) > 48 * 48) {
            discard();
            return;
        }
        switch (estado()) {
            case VUELO -> volar();
            case CLAVADA -> {
                if (victima == null) return;
                if (!victima.isAlive()) regresar();
                else setPos(victima.getX(), victima.getY(0.6), victima.getZ());
            }
            default -> volver();
        }
    }

    private void volar() {
        if (palanca != null) {
            Vec3 falta = palanca.getCenter().add(0, 0.8, 0).subtract(position());
            if (falta.length() > VELOCIDAD * 1.4) {
                setPos(position().add(falta.normalize().scale(VELOCIDAD * 1.4)));
                return;
            }
            setPos(position().add(falta));
            com.nueveabismos.juego.Partida.tirar(dueno, palanca);
            regresar();
            return;
        }
        Vec3 desde = position(), hasta = desde.add(getDeltaMovement());
        BlockHitResult pared = level().clip(new ClipContext(desde, hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (pared.getType() != HitResult.Type.MISS) hasta = pared.getLocation();
        LivingEntity o = primero(desde, hasta);
        if (o != null) {
            setPos(o.getX(), o.getY(0.6), o.getZ());
            Combate.golpeLanzado(dueno, o, 1.2F);
            victima = o;
            if (o instanceof EnemigoAbismo e) e.enraizar();
            if (Mejora.RAICES.la(dueno)) {
                sujetos.addAll(level().getEntitiesOfClass(EnemigoAbismo.class, o.getBoundingBox().inflate(ALCANCE_RAICES), e -> e != o && e.isAlive() && !e.esPesado()));
                sujetos.forEach(EnemigoAbismo::enraizar);
            }
            clavar();
        } else {
            setPos(hasta);
            if (pared.getType() != HitResult.Type.MISS) clavar();
            else if (tickCount >= VUELO_MAXIMO) regresar();
        }
    }

    private void clavar() {
        setDeltaMovement(Vec3.ZERO);
        entityData.set(ESTADO, CLAVADA);
        playSound(SoundEvents.TRIDENT_HIT_GROUND, 1, 0.7F);
    }

    private void volver() {
        Vec3 falta = dueno.position().add(0, 1.1, 0).subtract(position());
        if (falta.length() < VELOCIDAD * 1.2) {
            Combate.atrapar(dueno);
            discard();
            return;
        }
        Vec3 desde = position(), hasta = desde.add(falta.normalize().scale(VELOCIDAD * 1.15));
        LivingEntity o = primero(desde, hasta);
        if (o != null && golpeados.add(o.getId())) Combate.golpeLanzado(dueno, o, 0.7F);
        setPos(hasta);
    }

    private LivingEntity primero(Vec3 desde, Vec3 hasta) {
        LivingEntity mejor = null;
        double cerca = Double.MAX_VALUE;
        for (LivingEntity o : level().getEntitiesOfClass(LivingEntity.class, new AABB(desde, hasta).inflate(1),
                o -> o.isAlive() && !(o instanceof Player) && !(o instanceof ArmorStand) && !golpeados.contains(o.getId()))) {
            AABB caja = o.getBoundingBox().inflate(0.35);
            if (!caja.contains(desde) && caja.clip(desde, hasta).isEmpty()) continue;
            double d = o.distanceToSqr(desde);
            if (d < cerca) {
                cerca = d;
                mejor = o;
            }
        }
        return mejor;
    }

    @Override
    public void remove(RemovalReason motivo) {
        if (!level().isClientSide) soltar();
        super.remove(motivo);
    }

    @Override protected void readAdditionalSaveData(CompoundTag datos) {}
    @Override protected void addAdditionalSaveData(CompoundTag datos) {}
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
}
