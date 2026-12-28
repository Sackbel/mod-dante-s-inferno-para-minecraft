package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Pedazo de lápida en vuelo. Va recto, así que se esquiva apartándose; un parry a tiempo lo devuelve a quien lo lanzó. */
public class Piedra extends Entity {
    public static final double VELOCIDAD = 0.75;
    private static final double VUELTA = 1.35;
    private static final int VIDA = 44;
    private static final float GROSOR = 0.25F, DANO_DEVUELTA = 14, AGUANTE_DEVUELTA = 20;
    private static final EntityDataAccessor<Boolean> DEVUELTA = SynchedEntityData.defineId(Piedra.class, EntityDataSerializers.BOOLEAN);

    /** Solo cliente: última posición recibida. */
    private Vec3 recibida;
    private Cantero autor;
    private ServerPlayer dueno;
    private float dano;
    private int vuelo;
    /** Solo en las que se desprenden del techo: lo que pasa donde caen. */
    private Consumer<Vec3> alCaer;
    private final Set<Integer> esquivada = new HashSet<>();

    public Piedra(EntityType<? extends Piedra> tipo, Level nivel) {
        super(tipo, nivel);
        noPhysics = true;
    }

    void lanzar(Cantero autor, Vec3 desde, LivingEntity a, float dano) {
        this.autor = autor;
        this.dano = dano;
        setPos(desde);
        setDeltaMovement(a.position().add(0, a.getBbHeight() * 0.6, 0).subtract(desde).normalize().scale(VELOCIDAD));
    }

    /** Se desprende sobre ese punto y tarda esos ticks en llegar. No se puede devolver. */
    public static void soltar(ServerLevel mundo, Vec3 suelo, double alto, int ticks, Consumer<Vec3> alCaer) {
        Piedra p = com.nueveabismos.Registros.PIEDRA.get().create(mundo);
        if (p == null) return;
        p.alCaer = alCaer;
        p.setPos(suelo.add(0, alto, 0));
        p.setDeltaMovement(0, -alto / ticks, 0);
        mundo.addFreshEntity(p);
    }

    /** Vale en los dos lados. */
    public boolean desprendida() { return getDeltaMovement().horizontalDistanceSqr() < 1e-6; }

    public boolean devuelta() { return entityData.get(DEVUELTA); }

    /** Vuelve más deprisa y busca a quien la lanzó. */
    public void devolver(ServerPlayer j) {
        dueno = j;
        vuelo = 0;
        entityData.set(DEVUELTA, true);
        setDeltaMovement(getDeltaMovement().normalize().scale(-VUELTA));
        playSound(SoundEvents.ANVIL_PLACE, 0.5F, 1.7F);
    }

    /** Ticks que le faltan para darle a ese cuerpo si nadie se mueve, o -1 si va a pasar de largo. */
    public float llegada(LivingEntity o, float parcial) {
        if (devuelta() || desprendida()) return -1;
        Vec3 p = getPosition(parcial), v = getDeltaMovement();
        AABB caja = o.getBoundingBox().inflate(GROSOR);
        if (caja.contains(p)) return 0;
        return caja.clip(p, p.add(v.scale(VIDA))).map(c -> (float) (c.distanceTo(p) / v.length())).orElse(-1F);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder datos) { datos.define(DEVUELTA, false); }

    @Override public void lerpTo(double x, double y, double z, float giro, float inclinacion, int pasos) { recibida = new Vec3(x, y, z); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (recibida != null) setPos(recibida);
            return;
        }
        if (++vuelo > VIDA) {
            romper(position());
            return;
        }
        if (devuelta() && autor != null && autor.isAlive()) {
            setDeltaMovement(autor.getBoundingBox().getCenter().subtract(position()).normalize().scale(VUELTA));
        }
        Vec3 desde = position(), hasta = desde.add(getDeltaMovement());
        var pared = level().clip(new ClipContext(desde, hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        boolean choca = pared.getType() != HitResult.Type.MISS;
        if (choca) hasta = pared.getLocation();
        if (alCaer != null) {
            setPos(hasta);
            if (!choca) return;
            romper(hasta);
            alCaer.accept(hasta);
            return;
        }
        if (devuelta() ? vengarse(desde, hasta) : pegar(desde, hasta)) return;
        setPos(hasta);
        if (choca) romper(hasta);
    }

    private boolean pegar(Vec3 desde, Vec3 hasta) {
        for (ServerPlayer j : level().getEntitiesOfClass(ServerPlayer.class, new AABB(desde, hasta).inflate(1), j -> j.isAlive() && !j.isSpectator() && !esquivada.contains(j.getId()) && toca(j, desde, hasta))) {
            boolean herido = j.hurt(damageSources().mobProjectile(this, autor), dano);
            if (devuelta()) return true;
            if (herido || Combate.movimiento(j) == Movimiento.BLOQUEO) {
                romper(j.position().add(0, j.getBbHeight() * 0.6, 0));
                return true;
            }
            // la ha esquivado: sigue de largo
            esquivada.add(j.getId());
        }
        return false;
    }

    private boolean vengarse(Vec3 desde, Vec3 hasta) {
        EnemigoAbismo e = level().getEntitiesOfClass(EnemigoAbismo.class, new AABB(desde, hasta).inflate(1), o -> o.isAlive() && toca(o, desde, hasta))
                .stream().min(Comparator.comparingDouble(o -> o.distanceToSqr(desde))).orElse(null);
        if (e == null) return false;
        if (dueno != null && !dueno.isRemoved()) Combate.golpeDevuelto(dueno, e, DANO_DEVUELTA, AGUANTE_DEVUELTA);
        romper(e.getBoundingBox().getCenter());
        return true;
    }

    private static boolean toca(LivingEntity o, Vec3 desde, Vec3 hasta) {
        AABB caja = o.getBoundingBox().inflate(GROSOR);
        return caja.contains(desde) || caja.clip(desde, hasta).isPresent();
    }

    private void romper(Vec3 p) {
        Efecto.en((ServerLevel) level(), Efecto.Clase.PIEDRA_ROTA, p, 1);
        playSound(SoundEvents.DEEPSLATE_BREAK, 1, 0.8F);
        discard();
    }

    @Override protected void readAdditionalSaveData(CompoundTag datos) {}
    @Override protected void addAdditionalSaveData(CompoundTag datos) {}
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 64 * 64; }
}
