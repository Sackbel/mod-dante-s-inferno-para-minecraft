package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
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
 * Pesado: lanza su ancla y queda atado a ella. Mientras tira para arrancarla aguanta menos; si un hermano se planta encima no puede, y acaba por rendirse.
 * Si la arranca, el ancla vuelve a ras de suelo y se lleva por delante lo que haya entre los dos.
 */
public class Ancla extends EnemigoAbismo {
    /** Cuándo la suelta y cuándo cae, dentro del lanzamiento; cuándo empieza a volver y cuándo ha vuelto, dentro del tirón. */
    public static final int SUELTA = 26, CAE = 34, VUELVE = 16, LLEGA = 27;
    /** Lo que tarda en arrancarla, y lo que resiste con un hermano encima antes de rendirse. */
    public static final int TIRAR = 66, RINDE = 80;
    private static final int APUNTA = 12, BARRIDO = 24, MOLINETE = 34, ESPERA = 170, CRUJE = 18;
    public static final float RADIO = 2.4F, PISA = 1.7F;
    private static final double LARGO = 13;
    private static final float ANCHO = 1.3F, SIN_PIE = 1.6F;
    private static final Vector3f NADA = new Vector3f(0, -10000, 0);
    private static final EntityDataAccessor<Vector3f> CLAVADA = SynchedEntityData.defineId(Ancla.class, EntityDataSerializers.VECTOR3);

    private Vec3 destino;
    private int proximo = 60, tirando, pisada;
    private final Set<Integer> barridos = new HashSet<>();

    public Ancla(EntityType<? extends Ancla> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(CLAVADA, NADA);
    }

    /** Dónde está clavada el ancla, o null si la lleva en la mano. */
    public Vec3 clavada() {
        Vector3f v = entityData.get(CLAVADA);
        return v.y < -9000 ? null : new Vec3(v);
    }
    public boolean tirando() { return accion() == Accion.CONJURAR; }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 72; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? BARRIDO : a == Accion.CARGA ? CAE : a == Accion.ATAQUE_LARGO ? VUELVE + 4 : MOLINETE; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 44 : a == Accion.CARGA ? CAE + 3 : a == Accion.ATAQUE_LARGO ? LLEGA + 12 : 62; }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.SALPICADURA; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.2 && distancia < LARGO - 1 && proximo <= 0) return Accion.CARGA;
        if (distancia > 3.4) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    /** El ancla ya va por el aire: no puede corregir. */
    @Override protected void mirar(LivingEntity o, float maximo) { if (accion() != Accion.CARGA || tiempoAccion() < APUNTA) super.mirar(o, maximo); }

    private void encarar(Vec3 p) {
        float giro = (float) (Mth.atan2(p.z - getZ(), p.x - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(Mth.approachDegrees(getYRot(), giro, 12));
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case CARGA -> lanzar(t);
            case ATAQUE_LARGO -> recoger(t);
            default -> {
                if (t == 4 || a == Accion.ATAQUE_IMPARABLE && t % 7 == 4 && t < MOLINETE) playSound(SoundEvents.CHAIN_PLACE, 1.8F, 0.5F + t * 0.01F);
                if (a == Accion.ATAQUE && t == BARRIDO - 2) avanzar(0.25);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.ANVIL_LAND, 0.9F, 0.5F);
                boolean todo = a == Accion.ATAQUE_IMPARABLE;
                golpear(todo ? 4.3F : 3.5F, todo ? 360 : 130, todo ? 1.4F : 1.2F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.MAZAZO, position(), getYRot(), todo ? 4.3F : 3.5F, todo ? 360 : 90);
            }
        }
    }

    // --- El ancla ------------------------------------------------------------------------------

    private void lanzar(int t) {
        if (!(level() instanceof ServerLevel n)) return;
        if (t < SUELTA && t % 6 == 2) playSound(SoundEvents.CHAIN_PLACE, 2, 0.5F + t * 0.02F);
        if (t == APUNTA) {
            destino = getTarget() == null ? null : firme(getTarget().position());
            if (destino == null) {
                proximo = 40;
                iniciar(Accion.NINGUNA);
                return;
            }
            Efecto.en(n, Efecto.Clase.SOMBRA, destino, 0, RADIO, CAE - APUNTA);
        }
        if (destino == null) return;
        if (t > APUNTA) encarar(destino);
        if (t == SUELTA) {
            proximo = Math.round(ESPERA * dificultad().espera);
            entityData.set(CLAVADA, destino.toVector3f());
            playSound(SoundEvents.TRIDENT_THROW.value(), 2, 0.4F);
        }
        if (t != CAE) return;
        tirando = pisada = 0;
        n.playSound(null, destino.x, destino.y, destino.z, SoundEvents.ANVIL_LAND, getSoundSource(), 1.6F, 0.45F);
        Efecto.en(n, Efecto.Clase.PISOTON, destino, 1);
        for (Player j : level().getEntitiesOfClass(Player.class, new AABB(destino, destino).inflate(RADIO + 1), j -> j.isAlive() && !j.isSpectator() && encima(j, RADIO))) dano(j, 1.3F);
    }

    /** El suelo bajo ese punto, o null si da al vacío. */
    private Vec3 firme(Vec3 p) {
        BlockPos.MutableBlockPos b = BlockPos.containing(p.x, p.y + 0.1, p.z).mutable();
        for (int i = 0; i < 5; i++, b.move(0, -1, 0)) {
            double alto = level().getBlockState(b).getCollisionShape(level(), b).max(net.minecraft.core.Direction.Axis.Y);
            if (alto > 0) return new Vec3(p.x, b.getY() + alto, p.z);
        }
        return null;
    }

    private boolean encima(LivingEntity e, float radio) { return destino != null && e.position().subtract(destino).horizontalDistance() < radio && Math.abs(e.getY() - destino.y) < 2; }

    private void dano(Player j, float por) { j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * por); }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR || destino == null) return;
        encarar(destino);
        boolean sujeta = level().players().stream().anyMatch(j -> j.isAlive() && !j.isSpectator() && !Caidos.caido(j) && encima(j, PISA));
        if (sujeta) pisada++;
        else tirando++;
        if (t % 12 == 0) playSound(SoundEvents.CHAIN_STEP, 2, sujeta ? 0.5F + pisada * 0.006F : 0.6F);
        if (t % 20 == 1) for (Player j : level().players()) if (j.distanceToSqr(this) < 30 * 30)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.ancla" + (!sujeta ? "" : encima(j, PISA) ? ".encima" : ".otro")), true);
        if (!sujeta && tirando == TIRAR - CRUJE) playSound(SoundEvents.CHAIN_BREAK, 2, 0.4F);
        if (pisada >= RINDE) {
            playSound(SoundEvents.CHAIN_BREAK, 2, 0.7F);
            perderAguante(aguanteMaximo() * 2, false);
        } else if (tirando >= TIRAR) {
            barridos.clear();
            iniciar(Accion.ATAQUE_LARGO);
        }
    }

    /** Vuelve hacia él a ras de suelo. */
    private void recoger(int t) {
        if (destino == null) return;
        if (t < VUELVE) encarar(destino);
        if (t == VUELVE) playSound(SoundEvents.CHAIN_FALL, 2, 0.5F);
        if (t <= VUELVE || t > LLEGA) return;
        Vec3 desde = tramo(t - 1), hasta = tramo(t);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(desde, hasta).inflate(ANCHO + 0.5, 1.5, ANCHO + 0.5), e -> e != this && e.isAlive() && !barridos.contains(e.getId()))) {
            if (junto(e.position(), desde, hasta) > ANCHO) continue;
            if (e instanceof Player j && !j.isSpectator()) {
                barridos.add(e.getId());
                dano(j, 1);
                if (accion() != Accion.ATAQUE_LARGO) return;
            } else if (e instanceof EnemigoAbismo o) {
                barridos.add(e.getId());
                o.derribar();
            }
        }
        if (t == LLEGA) soltar();
    }

    private Vec3 tramo(int t) { return destino.lerp(position(), Mth.clamp((t - VUELVE) / (double) (LLEGA - VUELVE), 0, 1)); }

    private static double junto(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 d = b.subtract(a).multiply(1, 0, 1), q = p.subtract(a).multiply(1, 0, 1);
        double f = d.lengthSqr() < 1e-6 ? 0 : Mth.clamp(q.dot(d) / d.lengthSqr(), 0, 1);
        return q.subtract(d.scale(f)).length();
    }

    private void soltar() {
        destino = null;
        entityData.set(CLAVADA, NADA);
    }

    /** Tirando con todo el cuerpo es más fácil que se le vayan los pies. */
    @Override public void perderAguante(float cantidad, boolean fuerte) { super.perderAguante(tirando() ? cantidad * SIN_PIE : cantidad, fuerte); }

    /** Si lo paran a media vuelta, el ancla ya está con él. */
    @Override
    public void iniciar(Accion a) {
        boolean volvia = accion() == Accion.ATAQUE_LARGO;
        super.iniciar(a);
        if (volvia && a != Accion.ATAQUE_LARGO && !level().isClientSide) soltar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (proximo > 0) proximo--;
        // atado a ella no puede hacer otra cosa; tras un aturdimiento ya la tiene medio arrancada
        if (clavada() == null || accion() != Accion.NINGUNA) return;
        if (pisada > 0) tirando = Math.max(tirando, TIRAR / 2);
        pisada = 0;
        iniciar(Accion.CONJURAR);
    }

    /** El ancla y la cadena se ven aunque él quede fuera de la pantalla. */
    @Override public AABB getBoundingBoxForCulling() { return clavada() == null ? super.getBoundingBoxForCulling() : super.getBoundingBoxForCulling().inflate(LARGO, 1, LARGO); }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.DROWNED_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DROWNED_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DROWNED_DEATH; }
    @Override public float getVoicePitch() { return 0.4F; }
}
