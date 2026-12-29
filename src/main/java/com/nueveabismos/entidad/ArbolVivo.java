package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado: la corteza le quita la mitad de cada golpe. Cada tanto se para a llorar; si nadie lo toca hasta que acaba, se abre y le duele todo más. Si lo
 * hieren llorando, se cierra, se cura un poco y se revuelve contra todos.
 */
public class ArbolVivo extends EnemigoAbismo {
    public static final int LLANTO = 84, ABIERTO = 220;
    public static final float CORTEZA = 0.5F, HERIDA = 1.4F;
    /** Lo que se le perdona mientras llora: un roce no cuenta. */
    public static final float ROCE = 4;
    private static final float CURA = 0.08F, RADIO = 1.5F;
    private static final int RAMALAZO = 22, PLOMO = 34, SENALA = 14, BROTA = 30, ESPERA = 210, ESPERA_ROTO = 150, ESPERA_SURCO = 170;
    /** Lo que recorre el surco, y a qué paso. */
    private static final double DESDE = 2, HASTA = 15, PASO = 0.95;
    private static final EntityDataAccessor<Boolean> SE_ABRE = SynchedEntityData.defineId(ArbolVivo.class, EntityDataSerializers.BOOLEAN);

    private final Set<Integer> alcanzados = new HashSet<>();
    private Vec3 rumbo, raiz;
    private float herido;
    private int queda, proximo = 120, proximoSurco = 70;

    public ArbolVivo(EntityType<? extends ArbolVivo> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 140)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SE_ABRE, false);
    }

    public boolean abierto() { return entityData.get(SE_ABRE); }
    public boolean llorando() { return accion() == Accion.CONJURAR; }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 76; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? RAMALAZO : a == Accion.CARGA ? BROTA : PLOMO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 44 : a == Accion.CARGA ? 62 : 62; }
    @Override public int ticksMuerte() { return 44; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override protected boolean dejaCuerpo() { return false; }

    // --- El llanto -------------------------------------------------------------------------------

    /** Vale en los dos lados: así se ve que la corteza para el golpe. */
    @Override public boolean cubierto(Player j) { return !abierto() && !indefenso(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.WOOD_HIT, 1, 0.6F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || indefenso()) return super.hurt(fuente, dano);
        boolean lloraba = llorando();
        if (!super.hurt(fuente, dano * (abierto() ? HERIDA : CORTEZA))) return false;
        if (!level().isClientSide && isAlive() && lloraba && llorando() && fuente.getEntity() instanceof Player && (herido += dano) >= ROCE) revolverse();
        return true;
    }

    private void revolverse() {
        heal(getMaxHealth() * CURA);
        playSound(SoundEvents.GHAST_HURT, 1.6F, 0.5F);
        Efecto.sobre(this, Efecto.Clase.RAICES, 2);
        iniciar(Accion.ATAQUE_IMPARABLE);
        proximo = Math.round(ESPERA_ROTO * dificultad().espera);
        avisar("mal");
    }

    private void abrirse() {
        queda = ABIERTO;
        entityData.set(SE_ABRE, true);
        proximo = ABIERTO + Math.round(ESPERA * dificultad().espera);
        iniciar(Accion.NINGUNA);
        esperaAtaque = Math.max(esperaAtaque, 40);
        playSound(SoundEvents.WOOD_BREAK, 2, 0.5F);
        playSound(SoundEvents.WARDEN_HEARTBEAT, 2.4F, 0.8F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.LUZ, position().add(0, 2, 0), 20);
        avisar("bien");
    }

    private void cerrarse() {
        queda = 0;
        if (!abierto()) return;
        entityData.set(SE_ABRE, false);
        playSound(SoundEvents.WOOD_PLACE, 2, 0.5F);
    }

    private void avisar(String que) {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 26 * 26)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.corteza" + (que.isEmpty() ? "" : "." + que)), true);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a == Accion.CONJURAR) herido = 0;
        if (a == Accion.CARGA) raiz = null;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (t % 22 == 2) {
            playSound(SoundEvents.GHAST_AMBIENT, 1.4F, 0.5F);
            Efecto.sobre(this, Efecto.Clase.LAMENTO, 0.8F);
        }
        if (t % 20 == 1) avisar("");
        if (t >= LLANTO) abrirse();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (queda > 0 && --queda == 0) cerrarse();
        if (proximoSurco > 0) proximoSurco--;
        if (proximo > 0) proximo--;
        else if (accion() == Accion.NINGUNA && !abierto() && getTarget() != null && onGround()) {
            iniciar(Accion.CONJURAR);
        }
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 14 == 0) playSound(SoundEvents.ROOTED_DIRT_BREAK, 1.2F, 0.5F);
    }

    // --- Ataques ---------------------------------------------------------------------------------

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.6 && distancia < 13 && proximoSurco <= 0) {
            proximoSurco = Math.round(ESPERA_SURCO * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.4) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.CHERRY_WOOD_HIT, 2, 0.4F);
        if (a == Accion.ATAQUE && t == RAMALAZO - 3) avanzar(0.25);
        if (!(level() instanceof ServerLevel n)) return;
        if (a == Accion.CARGA) {
            surco(n, t);
            return;
        }
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
            Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), 3.7F, 150);
            golpear(3.7F, 150, 1.1F);
            return;
        }
        golpear(4.1F, 360, 1.6F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
        Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.6F);
    }

    /** Las raíces van por debajo del suelo en línea recta: primero se ve por dónde, y luego salen, de cerca a lejos. */
    private void surco(ServerLevel n, int t) {
        if (t == SENALA) {
            alcanzados.clear();
            rumbo = getTarget() == null ? Vec3.directionFromRotation(0, getYRot()) : getTarget().position().subtract(position()).multiply(1, 0, 1).normalize();
            for (double d = DESDE; d <= HASTA; d += 2.6) {
                Vec3 p = suelo(n, d);
                if (p == null) break;
                Efecto.en(n, Efecto.Clase.SOMBRA, p, 0, RADIO, BROTA - SENALA + (int) (d / PASO));
            }
            playSound(SoundEvents.WARDEN_DIG, 1, 0.8F);
        }
        if (t < BROTA || rumbo == null) return;
        double d = DESDE + (t - BROTA) * PASO;
        if (d > HASTA) return;
        Vec3 p = suelo(n, d);
        if (p == null) {
            rumbo = null;
            return;
        }
        raiz = p;
        if (t % 2 == 0) {
            Efecto.en(n, Efecto.Clase.TIERRA, p, 1.2F);
            n.playSound(null, p.x, p.y, p.z, SoundEvents.ROOTED_DIRT_BREAK, getSoundSource(), 1.6F, 0.6F);
        }
        for (ServerPlayer j : n.players()) {
            if (j.isSpectator() || !j.isAlive() || Caidos.caido(j) || alcanzados.contains(j.getId()) || Math.abs(j.getY() - p.y) > 1.4
                    || j.position().subtract(p).horizontalDistance() > RADIO) continue;
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.1F)) continue;
            alcanzados.add(j.getId());
            Efecto.sobre(j, Efecto.Clase.RAICES, 1);
            j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 36, 2, false, false, false));
        }
    }

    /** Por dónde van ahora las raíces, o null. */
    public Vec3 raiz() { return raiz; }

    private Vec3 suelo(ServerLevel n, double d) {
        Vec3 p = position().add(rumbo.scale(d));
        var s = n.clip(new ClipContext(p.add(0, 1.4, 0), p.add(0, -2.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        return s.getType() == HitResult.Type.MISS || s.isInside() ? null : s.getLocation();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WOOD_STEP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return abierto() ? SoundEvents.GHAST_HURT : SoundEvents.WOOD_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GHAST_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
