package com.nueveabismos.entidad;

import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Disparos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Partida;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ánimas del Farol y flechas del Arco. El vuelo y los impactos se deciden en el servidor. */
public class Proyectil extends Entity {
    public enum Clase {
        ANIMA(0.75, 45, 0.45F), ANIMA_GRANDE(0.42, 50, 1.0F), FLECHA(2.1, 22, 0.4F), EXPLOSIVA(1.8, 26, 0.4F), PERFORANTE(2.6, 18, 0.6F), FILO(0.95, 8, 0.9F);

        final double velocidad;
        final int vida;
        final float grosor;

        Clase(double velocidad, int vida, float grosor) {
            this.velocidad = velocidad;
            this.vida = vida;
            this.grosor = grosor;
        }

        public boolean esAnima() { return this == ANIMA || this == ANIMA_GRANDE; }
        boolean atraviesa() { return this == ANIMA_GRANDE || this == PERFORANTE || this == FILO; }
        boolean quema() { return !esAnima() && this != FILO; }
    }

    private static final Clase[] CLASES = Clase.values();
    private static final EntityDataAccessor<Byte> CLASE = SynchedEntityData.defineId(Proyectil.class, EntityDataSerializers.BYTE);
    private static final double BUSCAR = 16;
    private static final float EXTRA_HILERA = 0.25F;

    /** Solo cliente: última posición recibida. */
    private Vec3 recibida;
    private ServerPlayer dueno;
    private Movimiento golpe;
    private EnemigoAbismo presa;
    private int atravesados;
    private final Set<Integer> golpeados = new HashSet<>();

    public Proyectil(EntityType<? extends Proyectil> tipo, Level nivel) {
        super(tipo, nivel);
        noPhysics = true;
    }

    public void lanzar(ServerPlayer j, Movimiento golpe, Clase clase, Vec3 direccion) {
        dueno = j;
        this.golpe = golpe;
        entityData.set(CLASE, (byte) clase.ordinal());
        Vec3 p = j.getEyePosition().add(direccion.scale(0.5)).add(0, -0.2, 0);
        setPos(p);
        apuntar(direccion);
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** Enemigos a los que no debe tocar. */
    public void ignorar(Set<Integer> quienes) { golpeados.addAll(quienes); }

    public Clase clase() { return CLASES[Math.floorMod(entityData.get(CLASE), CLASES.length)]; }

    private void apuntar(Vec3 d) {
        setDeltaMovement(d.normalize().scale(clase().velocidad));
        setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90);
        setXRot((float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder datos) { datos.define(CLASE, (byte) 0); }

    @Override
    public void lerpTo(double x, double y, double z, float giro, float inclinacion, int pasos) {
        recibida = new Vec3(x, y, z);
        setRot(giro, inclinacion);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (recibida != null) setPos(recibida);
            return;
        }
        if (dueno == null || dueno.isRemoved() || dueno.level() != level() || tickCount > clase().vida) {
            if (clase() == Clase.EXPLOSIVA && dueno != null && !dueno.isRemoved()) Disparos.explotar(dueno, golpe, position(), null);
            discard();
            return;
        }
        if (clase() == Clase.ANIMA) perseguir();
        volar();
    }

    private void perseguir() {
        if (presa == null || !presa.isAlive()) {
            Vec3 rumbo = getDeltaMovement().normalize();
            presa = level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(BUSCAR), e -> e.isAlive() && !golpeados.contains(e.getId())
                            && e.getBoundingBox().getCenter().subtract(position()).normalize().dot(rumbo) > 0.35 && dueno.hasLineOfSight(e))
                    .stream().min(java.util.Comparator.comparingDouble(e -> {
                        Vec3 d = e.getBoundingBox().getCenter().subtract(position());
                        return d.length() * (2.2 - d.normalize().dot(rumbo));
                    })).orElse(null);
        }
        if (presa == null) return;
        Vec3 hacia = presa.getBoundingBox().getCenter().subtract(position()).normalize();
        apuntar(getDeltaMovement().normalize().lerp(hacia, tickCount < 4 ? 0.12 : 0.4));
    }

    private void volar() {
        Vec3 desde = position(), hasta = desde.add(getDeltaMovement());
        BlockHitResult pared = level().clip(new ClipContext(desde, hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        boolean choca = pared.getType() != HitResult.Type.MISS;
        if (choca) hasta = pared.getLocation();
        for (LivingEntity o : alcanzados(desde, hasta)) {
            golpeados.add(o.getId());
            if (clase() == Clase.EXPLOSIVA) Disparos.explotar(dueno, golpe, o.getBoundingBox().getCenter(), o);
            else Combate.golpeADistancia(dueno, o, golpe, atravesados());
            if (clase() == Clase.PERFORANTE) atravesados++;
            if (clase().esAnima() && o instanceof EnemigoAbismo e) e.marcar(dueno);
            if (!clase().atraviesa()) {
                setPos(o.getX(), o.getY(0.6), o.getZ());
                discard();
                return;
            }
        }
        if (clase().quema() && encender(desde, hasta)) choca = true;
        if (clase().quema()) {
            Vec3 cae = enLoQueHierve(desde, hasta);
            if (cae != null) {
                hasta = cae;
                choca = true;
            }
        }
        setPos(hasta);
        if (!choca) return;
        if (clase() == Clase.EXPLOSIVA) Disparos.explotar(dueno, golpe, hasta, null);
        else Efecto.en((net.minecraft.server.level.ServerLevel) level(), clase().quema() ? Efecto.Clase.FLECHA_ROTA : Efecto.Clase.ANIMA_ROTA, hasta, 1);
        discard();
    }

    /** Mejora del Arco: cada enemigo atravesado da más daño contra el siguiente. */
    private float atravesados() { return clase() == Clase.PERFORANTE && Mejora.HILERA.la(dueno) ? 1 + EXTRA_HILERA * Math.min(4, atravesados) : 1; }

    /** El fuego de las flechas prende braseros y zarzas aunque solo pase rozándolos. */
    private boolean encender(Vec3 desde, Vec3 hasta) {
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(new AABB(desde, hasta).inflate(0.7).getMinPosition()),
                BlockPos.containing(new AABB(desde, hasta).inflate(0.7).getMaxPosition()))) {
            if (Partida.prende(level().getBlockState(p)) && new AABB(p).inflate(0.7).clip(desde, hasta.add(getDeltaMovement().scale(0.05))).isPresent()) {
                Partida.flechazo(dueno, p.immutable());
                return true;
            }
        }
        return false;
    }

    /** Mejora del Arco: donde se hunde una flecha, lo que hierve se cuaja. Devuelve ese punto, o null. */
    private Vec3 enLoQueHierve(Vec3 desde, Vec3 hasta) {
        int n = Math.max(1, (int) Math.ceil(desde.distanceTo(hasta) * 5));
        for (int i = 1; i <= n; i++) {
            Vec3 p = desde.lerp(hasta, i / (double) n);
            BlockPos b = BlockPos.containing(p);
            if (!level().getBlockState(b).is(com.nueveabismos.Registros.HIRVIENTE.get())) continue;
            Partida.flechazo(dueno, b);
            return p;
        }
        return null;
    }

    private java.util.List<LivingEntity> alcanzados(Vec3 desde, Vec3 hasta) {
        return level().getEntitiesOfClass(LivingEntity.class, new AABB(desde, hasta).inflate(1.2), o -> {
            if (!Combate.golpeable(o) || golpeados.contains(o.getId())) return false;
            AABB caja = o.getBoundingBox().inflate(clase().grosor);
            return caja.contains(desde) || caja.clip(desde, hasta).isPresent();
        }).stream().sorted(java.util.Comparator.comparingDouble(o -> o.distanceToSqr(desde))).toList();
    }

    @Override protected void readAdditionalSaveData(CompoundTag datos) {}
    @Override protected void addAdditionalSaveData(CompoundTag datos) {}
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
}
