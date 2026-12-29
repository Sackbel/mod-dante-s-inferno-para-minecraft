package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * ALTO: destripa. Una cabeza al final de un cuello que se pierde en la niebla. No anda ni decide: va por el aire a donde le toca, y quien lleva la
 * pelea le dice a quién morder. Arriba apenas se la hiere; si falla el mordisco, se queda clavada y entonces sí.
 */
public class Garganta extends JefeVarios {
    public static final int MORDISCO = 30, BARRE = 46, GIGANTE = 46, TRAGO = 44, ARCADA = 28, FIN_ARCADA = 58;
    /** Lo que tarda en caer una vez que se lanza. */
    public static final int CAIDA = 7;
    public static final float CRECE = 1.55F;
    private static final int CLAVADA = 100, CLAVADA_PARRY = 150, SE_ATRANCA = 60;
    private static final float ARRIBA = 0.3F, ATRANCADA = 0.8F, LLAMANDO = 0.75F;
    private static final double LARGO_BARRIDO = 11, FLOTA = 6;
    private static final EntityDataAccessor<Vector3f> ANCLA = SynchedEntityData.defineId(Garganta.class, EntityDataSerializers.VECTOR3);

    private static final EntityDataAccessor<Boolean> ABIERTA = SynchedEntityData.defineId(Garganta.class, EntityDataSerializers.BOOLEAN);

    private Vec3 puesto, marca, desde, boca;
    private double suelo = Double.NaN;
    private int clavada;
    private boolean trago, mordisco;
    private float ahogo;
    private UUID llamado;
    private final Set<UUID> dados = new HashSet<>();

    public Garganta(EntityType<? extends Garganta> tipo, Level nivel) {
        super(tipo, nivel);
        setNoGravity(true);
        noPhysics = true;
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1800)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 7.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTA, false);
        datos.define(ANCLA, new Vector3f(0, 20, 16));
    }

    /** De dónde sale el cuello, medido desde el mundo. */
    public Vector3f ancla() { return entityData.get(ANCLA); }
    @Override protected void registerGoals() {}
    @Override protected float aguanteMaximo() { return 90; }
    @Override protected int ticksAturdido() { return 110; }
    @Override public float danoRemate() { return getMaxHealth() * 0.045F; }
    @Override protected boolean isImmobile() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean isInWall() { return false; }
    @Override public void travel(Vec3 v) { setDeltaMovement(Vec3.ZERO); }
    @Override public void knockback(double f, double x, double z) {}

    // --- Dónde está ---------------------------------------------------------------------------------------

    /** Su sitio cuando no hace nada, de dónde cuelga y a qué altura está el suelo. */
    public void situar(Vec3 puesto, Vec3 ancla, double suelo) {
        this.puesto = puesto;
        this.suelo = suelo;
        entityData.set(ANCLA, ancla.toVector3f());
    }

    public boolean situada() { return puesto != null; }

    /** Baja de la niebla, no sale de la tierra. */
    @Override
    public void surgir() {
        suelo = getY();
        puesto = position().add(0, FLOTA, 0);
        entityData.set(ANCLA, position().add(0, 24, 18).toVector3f());
        setPos(getX(), getY() + 18, getZ() + 6);
        iniciar(Accion.NINGUNA);
    }

    private void ir(Vec3 a, double parte, double tope) {
        Vec3 v = a.subtract(position()).scale(parte);
        if (v.length() > tope) v = v.normalize().scale(tope);
        setPos(position().add(v));
    }

    private Vec3 enElSuelo(Vec3 p) { return new Vec3(p.x, suelo, p.z); }

    private void mover() {
        if (puesto == null) {
            suelo = getY();
            puesto = position().add(0, FLOTA, 0);
            entityData.set(ANCLA, position().add(0, 24, 18).toVector3f());
        }
        Accion a = accion();
        int t = tiempoAccion();
        LivingEntity presa = getTarget();
        switch (a) {
            case ATAQUE, CARGA, AGARRAR -> {
                int cae = llega(a);
                if (t <= cae - (a == Accion.ATAQUE ? 17 : a == Accion.CARGA ? 13 : CAIDA) && presa != null) marca = enElSuelo(presa.position());
                if (marca == null) marca = enElSuelo(position());
                if (t < cae - CAIDA) {
                    Vec3 atras = puesto.subtract(marca).multiply(1, 0, 1);
                    ir(marca.add(atras.lengthSqr() < 1 ? Vec3.ZERO : atras.normalize().scale(4.5)).add(0, FLOTA + 0.5, 0), 0.16, 1.3);
                    desde = position();
                } else if (t <= cae) {
                    double k = (t - cae + CAIDA) / (double) CAIDA;
                    setPos((desde == null ? position() : desde).lerp(marca, k * k));
                } else ir(puesto, 0.08, 0.7);
                if (t <= cae) girar(marca, 30);
            }
            case ATAQUE_IMPARABLE -> {
                Vec3 centro = marca == null ? enElSuelo(position()) : marca;
                if (t <= 24 && presa != null) {
                    centro = marca = enElSuelo(presa.position());
                    girar(centro, 20);
                }
                Vec3 v = centro.subtract(puesto).multiply(1, 0, 1).normalize(), lado = new Vec3(-v.z, 0, v.x).scale(getId() % 2 == 0 ? LARGO_BARRIDO : -LARGO_BARRIDO);
                if (t < BARRE - 9) ir(centro.add(lado).add(0, 0.3, 0), 0.16, 1.3);
                else if (t <= BARRE + 9) {
                    if (t == BARRE - 9) desde = position();
                    setPos(desde.lerp(centro.subtract(lado).add(0, 0.3, 0), (t - BARRE + 9) / 18.0));
                } else ir(puesto, 0.1, 0.8);
            }
            case ATAQUE_LARGO -> {
                Vec3 p = presa == null ? puesto : presa.position();
                ir(puesto.lerp(new Vec3(p.x, puesto.y, p.z), 0.35).add(0, -1.2, 0), 0.12, 0.8);
                if (presa != null) girar(p, 6);
            }
            case CONJURAR, DISPUTAR -> {
                ir(boca == null ? enElSuelo(position()).add(0, 1, 0) : boca, 0.14, 0.9);
                if (presa != null) girar(presa.position(), 8);
            }
            case ESCRIBIR, ATURDIDO, REMATADO, RENDIDO -> ir(enElSuelo(position()), 0.35, 1.2);
            default -> {
                ir(puesto, 0.1, 0.8);
                if (presa != null) girar(presa.position(), 9);
            }
        }
        yBodyRot = yHeadRot = getYRot();
    }

    private void girar(Vec3 a, float maximo) {
        if (a.subtract(position()).horizontalDistanceSqr() < 0.6) return;
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), Efecto.hacia(position(), a), maximo));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && !isNoAi()) mover();
    }

    // --- Lo que le mandan ---------------------------------------------------------------------------------

    public boolean ociosa() { return isAlive() && accion() == Accion.NINGUNA; }

    private void contra(ServerPlayer j, Accion a, SoundEvent s, float tono) {
        setTarget(j);
        marca = enElSuelo(j.position());
        desde = null;
        dados.clear();
        iniciar(a);
        playSound(s, 2.4F, tono);
    }

    public void morder(ServerPlayer j) { contra(j, Accion.ATAQUE, SoundEvents.RAVAGER_AMBIENT, 0.5F); }
    public void vomitar(ServerPlayer j) { contra(j, Accion.ATAQUE_LARGO, SoundEvents.PLAYER_BURP, 0.35F); }
    public void barrer(ServerPlayer j) { contra(j, Accion.ATAQUE_IMPARABLE, SoundEvents.RAVAGER_ROAR, 0.6F); }
    public void morderGrande(ServerPlayer j) {
        contra(j, Accion.CARGA, SoundEvents.RAVAGER_ROAR, 0.45F);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, GIGANTE - 8);
    }
    /** Se lo lleva sin hacerle daño; quien lleva la pelea sabe a dónde. */
    public void tragar(ServerPlayer j) {
        contra(j, Accion.AGARRAR, SoundEvents.RAVAGER_ROAR, 0.5F);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, TRAGO);
    }

    /** Abre la boca a ras de suelo y tira de alguien. */
    public void llamar(ServerPlayer j, Vec3 boca) {
        contra(j, Accion.CONJURAR, SoundEvents.SOUL_ESCAPE.value(), 0.5F);
        this.boca = boca;
        llamado = j.getUUID();
        ahogo = 0;
    }

    public void aspirar(ServerPlayer j, Vec3 boca) {
        contra(j, Accion.DISPUTAR, SoundEvents.RAVAGER_ROAR, 0.35F);
        this.boca = boca;
        llamado = null;
        ahogo = 0;
    }

    public boolean gastarTrago() {
        boolean si = trago;
        trago = false;
        return si;
    }

    /** Ha cerrado la boca grande sobre algo. */
    public boolean gastarMordisco() {
        boolean si = mordisco;
        mordisco = false;
        return si;
    }

    /** Parte de la vida que le han quitado a la garganta abierta. */
    public float ahogo() { return ahogo / getMaxHealth(); }
    public boolean atrancada() { return accion() == Accion.ESCRIBIR; }
    public boolean caida() { return atrancada() || accion() == Accion.ATURDIDO || accion() == Accion.REMATADO; }
    public boolean abierta() { return entityData.get(ABIERTA) && caida(); }
    /** Mientras algo la tenga cogida por dentro, no consigue soltarse. */
    public void sujeta() { if (atrancada() && clavada < 30) clavada = 30; }

    private void clavarse(int ticks) {
        clavada = ticks;
        iniciar(Accion.ESCRIBIR);
    }

    /** Por el suelo y sin defensa. */
    public void abrir(int ticks) {
        entityData.set(ABIERTA, true);
        if (accion() == Accion.ESCRIBIR) clavada = Math.max(clavada, ticks);
        else if (accion() == Accion.ATURDIDO || accion() == Accion.REMATADO || accion() == Accion.RENDIDO) return;
        else clavarse(ticks);
    }

    /** Después de comerse a las otras. */
    public void crecer() {
        getAttribute(Attributes.SCALE).setBaseValue(CRECE);
        refreshDimensions();
    }

    public boolean enorme() { return getScale() > 1.2F; }

    @Override
    public void iniciar(Accion a) {
        if (a == Accion.NINGUNA) entityData.set(ABIERTA, false);
        super.iniciar(a);
    }

    // --- Daño -----------------------------------------------------------------------------------------------

    @Override public boolean cubierto(Player j) { return isAlive() && !caida() && accion() != Accion.CONJURAR && accion() != Accion.DISPUTAR && !indefenso(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.BONE_BLOCK_HIT, 1, 0.5F);
        return 1;
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { if (atrancada()) super.perderAguante(cantidad, fuerte); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean llama = accion() == Accion.CONJURAR || accion() == Accion.DISPUTAR;
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        if (j != null && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            dano *= abierta() || indefenso() ? 1 : atrancada() ? ATRANCADA : llama && !j.getUUID().equals(llamado) ? LLAMANDO : ARRIBA;
        float antes = getHealth();
        if (!super.hurt(fuente, dano)) return false;
        if (llama && j != null && !j.getUUID().equals(llamado)) ahogo += Math.max(antes - getHealth(), dano * 0.5F);
        return true;
    }

    /** Un parry a tiempo le deja los dientes en el suelo. */
    @Override
    public void sufrirParry(Player j) {
        if (accion() != Accion.ATAQUE) return;
        playSound(SoundEvents.BONE_BLOCK_BREAK, 2, 0.5F);
        clavarse(CLAVADA_PARRY);
    }

    // --- Ataques -------------------------------------------------------------------------------------------

    private static int llega(Accion a) { return a == Accion.ATAQUE ? MORDISCO : a == Accion.CARGA ? GIGANTE : TRAGO; }

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> MORDISCO; case CARGA -> GIGANTE; case ATAQUE_LARGO -> ARCADA; default -> BARRE; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 50; case CARGA -> 76; case ATAQUE_LARGO -> FIN_ARCADA + 12; default -> BARRE + 26; }; }

    /** Quien lleva la pelea decide. */
    @Override public Accion elegirAtaque(double distancia) { return null; }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (!(level() instanceof ServerLevel n)) return;
        switch (a) {
            case ATAQUE -> {
                if (t == MORDISCO - 16 && marca != null) Efecto.en(n, Efecto.Clase.SOMBRA, marca, 0, 2.6F, 16);
                if (t != MORDISCO) return;
                boolean dio = cerrar(n, 2.4F * getScale(), 1.2F, 1.4F);
                // si se lo han parado, ya está clavada
                if (accion() == a && !dio) clavarse(enorme() ? SE_ATRANCA : CLAVADA);
            }
            case CARGA -> {
                if (t == GIGANTE - 12 && marca != null) Efecto.en(n, Efecto.Clase.SOMBRA, marca, 0, 4, 12);
                if (t != GIGANTE) return;
                mordisco = true;
                boolean dio = cerrar(n, 3.8F, 1.8F, 2.4F);
                if (accion() == a && !dio) clavarse(SE_ATRANCA);
            }
            case ATAQUE_IMPARABLE -> {
                if (t == BARRE - 20) playSound(SoundEvents.RAVAGER_AMBIENT, 2.4F, 0.4F);
                if (t < BARRE - 9 || t > BARRE + 9) return;
                if (t % 3 == 0) {
                    Efecto.sobre(this, Efecto.Clase.TIERRA, 1.6F);
                    playSound(SoundEvents.RAVAGER_STEP, 2, 0.4F);
                }
                for (Player j : n.players()) {
                    if (j.isSpectator() || Caidos.caido(j) || dados.contains(j.getUUID()) || Math.abs(j.getY() - getY()) > 2 || j.position().subtract(position()).horizontalDistance() > 2.4 * getScale()) continue;
                    dados.add(j.getUUID());
                    j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F);
                }
            }
            case ATAQUE_LARGO -> {
                if (t == ARCADA) playSound(SoundEvents.LLAMA_SPIT, 2.4F, 0.35F);
                if (t > ARCADA && t < FIN_ARCADA && t % 6 == 0) playSound(SoundEvents.SLIME_SQUISH, 2, 0.4F);
            }
            default -> { }
        }
    }

    private boolean cerrar(ServerLevel n, float radio, float fuerza, float temblor) {
        playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2.4F, 0.45F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
        Efecto.en(n, Efecto.Clase.PISOTON, position(), temblor);
        Efecto.en(n, Efecto.Clase.TIERRA, position(), temblor);
        return golpear(radio, 360, fuerza);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        switch (a) {
            case ESCRIBIR -> {
                if (t % 26 == 0) playSound(SoundEvents.RAVAGER_HURT, 1.6F, 0.45F);
                if (--clavada <= 0) iniciar(Accion.NINGUNA);
            }
            case AGARRAR -> {
                if (t == TRAGO) {
                    trago = true;
                    playSound(SoundEvents.GENERIC_EAT, 2.4F, 0.4F);
                    playSound(SoundEvents.PLAYER_BURP, 2, 0.3F);
                }
                if (t >= TRAGO + 24) iniciar(Accion.NINGUNA);
            }
            case CONJURAR, DISPUTAR -> { if (t > 400) iniciar(Accion.NINGUNA); }
            case TAMBALEO -> { if (t > 20) iniciar(Accion.NINGUNA); }
            default -> { }
        }
    }

    @Override
    public void desvanecer() {
        Efecto.sobre(this, Efecto.Clase.REVENTON, 3);
        playSound(SoundEvents.GENERIC_EAT, 2.4F, 0.3F);
        discard();
    }

    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(28); }
    @Override protected SoundEvent rugido() { return SoundEvents.RAVAGER_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override public float getVoicePitch() { return enorme() ? 0.4F : esCopia() ? 0.6F : 0.5F; }
    @Override protected float getSoundVolume() { return 2; }
}
