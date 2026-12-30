package com.nueveabismos.entidad;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Gente que no pelea. No tiene inteligencia propia: la mueve el mapa o la escena en que aparece. */
public class Vecino extends Mob {
    public enum Quien {
        BELTRAN(1), SANCHA(0.97F), GIL(1), MENCIA(0.96F), VIEJO1(0.94F), VIEJO2(0.95F), HOMBRE(1.03F), MUJER(0.96F),
        INES(0.64F), NINO(0.6F), NINA(0.55F), PERRO(1),
        /** Los dos hermanos, cuando una escena necesita a uno donde no está su jugador. */
        DAVID(1), DANIEL(1),
        URRACA(0.93F), NADIE(1.02F),
        /** El marido de Mencía, que se trasluce, y el del yelmo cerrado. */
        MARIDO(1.03F), CABALLERO(1.05F),
        /** El que se quedó a tres días. */
        MARTIN(1.02F);
        static final Quien[] TODOS = values();
        public final float escala;
        Quien(float escala) { this.escala = escala; }
    }

    /** {@code EN_VELA}: de pie, con los ojos abiertos y sin ver. */
    public enum Postura { DE_PIE, SENTADO, TUMBADO, EN_VELA, LEYENDO, OFRECIENDO, TRABAJANDO, BAILANDO, SENALANDO, CAYENDO; static final Postura[] TODAS = values(); }

    private static final EntityDataAccessor<Byte> QUIEN = SynchedEntityData.defineId(Vecino.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> POSTURA = SynchedEntityData.defineId(Vecino.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> VELA = SynchedEntityData.defineId(Vecino.class, EntityDataSerializers.BOOLEAN);

    private final Deque<Vec3> camino = new ArrayDeque<>();
    private double paso = 0.12;
    private Entity mira;
    /** Alrededor de dónde baila, y en qué lado de la pareja. */
    private Vec3 pista;
    private double fase, deriva;
    private java.util.UUID soloPara;

    public Vecino(EntityType<? extends Vecino> tipo, Level mundo) {
        super(tipo, mundo);
        setNoAi(true);
        setInvulnerable(true);
        setSilent(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(QUIEN, (byte) 0);
        b.define(POSTURA, (byte) 0);
        b.define(VELA, false);
    }

    public Quien quien() { return Quien.TODOS[Math.floorMod(entityData.get(QUIEN), Quien.TODOS.length)]; }
    public void quien(Quien q) { entityData.set(QUIEN, (byte) q.ordinal()); }
    public Postura postura() { return Postura.TODAS[Math.floorMod(entityData.get(POSTURA), Postura.TODAS.length)]; }
    public void postura(Postura p) { entityData.set(POSTURA, (byte) p.ordinal()); }
    public boolean vela() { return entityData.get(VELA); }
    public void vela(boolean si) { entityData.set(VELA, si); }

    /** Los demás no lo ven: ni siquiera se les dice que existe. */
    public Vecino soloPara(net.minecraft.world.entity.player.Player j) {
        soloPara = j.getUUID();
        return this;
    }

    @Override public boolean broadcastToPlayer(net.minecraft.server.level.ServerPlayer j) { return soloPara == null || soloPara.equals(j.getUUID()); }

    /** Echa a andar por esos puntos; al acabar se queda allí. */
    public void andar(double paso, Vec3... puntos) {
        this.paso = paso;
        camino.clear();
        for (Vec3 p : puntos) camino.add(p);
    }

    /** Da vueltas con su pareja, que es la de la {@code fase} opuesta. {@code deriva}: cuánto recorren la sala. Con null, deja de bailar. */
    public void bailar(Vec3 centro, double fase, double deriva) {
        pista = centro;
        this.fase = fase;
        this.deriva = deriva;
        postura(centro == null ? Postura.DE_PIE : Postura.BAILANDO);
    }

    private void vuelta() {
        long t = level().getGameTime();
        double g = t * 0.055 + fase, d = t * 0.012;
        Vec3 c = pista.add(Math.cos(d) * deriva, 0, Math.sin(d) * deriva);
        setPos(c.add(Math.cos(g) * 0.4, 0, Math.sin(g) * 0.4));
        encarar(c);
    }

    public boolean andando() { return !camino.isEmpty(); }

    /** Vuelve la cabeza hacia alguien; con null, al frente. */
    public void mirar(Entity e) { mira = e; }

    public void encarar(Vec3 p) {
        float g = hacia(p);
        setYRot(g);
        setYBodyRot(g);
        setYHeadRot(g);
    }

    private float hacia(Vec3 p) { return (float) (Mth.atan2(p.z - getZ(), p.x - getX()) * Mth.RAD_TO_DEG) - 90; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (pista != null) {
            vuelta();
            return;
        }
        Vec3 meta = camino.peek();
        if (meta != null) {
            Vec3 d = meta.subtract(position());
            if (d.length() <= paso) {
                setPos(meta);
                camino.poll();
            } else {
                Vec3 p = position().add(d.normalize().scale(paso));
                setPos(p);
                setYRot(Mth.rotLerp(0.3F, getYRot(), hacia(meta)));
            }
        }
        float quiere = mira != null && mira.isAlive() && meta == null ? hacia(mira.position()) : getYRot();
        // la cabeza no da la vuelta entera
        quiere = getYRot() + Mth.clamp(Mth.wrapDegrees(quiere - getYRot()), -70, 70);
        setYHeadRot(Mth.rotLerp(0.2F, getYHeadRot(), quiere));
        float baja = mira == null ? 0 : (float) (-Mth.atan2(mira.getEyeY() - getEyeY(), Math.max(0.5, mira.position().subtract(position()).horizontalDistance())) * Mth.RAD_TO_DEG);
        setXRot(Mth.lerp(0.2F, getXRot(), Mth.clamp(baja, -35, 35)));
    }

    @Override public boolean hurt(DamageSource s, float d) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean canBeCollidedWith() { return quien().ordinal() < Quien.PERRO.ordinal() && postura() != Postura.TUMBADO; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean shouldShowName() { return false; }
}
