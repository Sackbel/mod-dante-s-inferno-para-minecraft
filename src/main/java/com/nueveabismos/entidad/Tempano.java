package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado con tres presos en el hielo: uno a la espalda y uno a cada lado. Cada tanto llama uno; un golpe fuerte por su lado mientras llama lo saca, y al
 * Témpano se le va un pedazo. Cuantos menos le queden, más le duele todo. Como siempre da la cara a uno, el que los saca es el otro. También se lanza a
 * resbalar en línea recta: parte el hielo de los suyos y, si topa con algo, se resiente.
 */
public class Tempano extends EnemigoAbismo {
    public static final int PRESOS = 3, LLAMA = 80;
    /** Lo que para el hielo por cada uno que queda dentro. */
    public static final float TAPA = 0.2F;
    private static final int MANOTAZO = 24, DESPLOME = 36, ARRANQUE = 32, RESBALA = 26, ENTRE = 90, ESPERA = 210;
    private static final float SACAR = 16, PEDAZO = 0.4F, TOPAR = 0.3F, ALIVIO = 4;
    private static final double LARGO = 15;
    /** Un bit por cada preso: 0, espalda; 1, su izquierda; 2, su derecha. */
    private static final EntityDataAccessor<Integer> DENTRO = SynchedEntityData.defineId(Tempano.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CUAL = SynchedEntityData.defineId(Tempano.class, EntityDataSerializers.INT);

    private int reloj = ENTRE / 2, proxima = 100;
    private final Set<Integer> alcanzados = new HashSet<>();

    public Tempano(EntityType<? extends Tempano> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150)
                .add(Attributes.MOVEMENT_SPEED, 0.18)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(DENTRO, (1 << PRESOS) - 1);
        datos.define(CUAL, -1);
    }

    public boolean dentro(int i) { return (entityData.get(DENTRO) >> i & 1) != 0; }
    public int presos() { return Integer.bitCount(entityData.get(DENTRO)); }
    /** Quién llama ahora, o -1. */
    public int llama() { return entityData.get(CUAL); }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 85; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? MANOTAZO : a == Accion.CARGA ? ARRANQUE : DESPLOME; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 48 : a == Accion.CARGA ? ARRANQUE + RESBALA : 66; }
    @Override public int ticksMuerte() { return 44; }
    @Override public int almas() { return 23; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.5; }
    @Override protected boolean dejaCuerpo() { return false; }

    // --- Los de dentro ------------------------------------------------------------------------------

    /** Por qué lado le da ese: 0, la espalda; 1, su izquierda; 2, su derecha; -1, de cara. */
    public int lado(Player j) {
        float hacia = (float) (Mth.atan2(j.getZ() - getZ(), j.getX() - getX()) * Mth.RAD_TO_DEG) - 90, d = Mth.wrapDegrees(hacia - getYRot());
        return Math.abs(d) > 125 ? 0 : d < -40 ? 1 : d > 40 ? 2 : -1;
    }

    /** Llama uno al azar, para que haya que buscarlo. Lo usan también las pruebas. */
    public void llamar(int cual) {
        entityData.set(CUAL, cual);
        reloj = LLAMA;
        avisar("");
    }

    public boolean sacar(Player j) {
        int i = llama();
        if (i < 0 || !(j instanceof ServerPlayer s) || indefenso() || lado(j) != i && hayOtro(j)) return false;
        entityData.set(DENTRO, entityData.get(DENTRO) & ~(1 << i));
        entityData.set(CUAL, -1);
        reloj = ENTRE;
        playSound(SoundEvents.GLASS_BREAK, 2, 0.5F);
        playSound(SoundEvents.SOUL_ESCAPE.value(), 2, 1.2F);
        if (level() instanceof ServerLevel n) {
            Vec3 p = getBoundingBox().getCenter().add(j.position().subtract(position()).multiply(1, 0, 1).normalize());
            Efecto.en(n, Efecto.Clase.HIELO_ROTO, p, 1.7F);
            Efecto.en(n, Efecto.Clase.ANIMAS, p, 12);
            // lo agradece, y lo notan los dos
            for (ServerPlayer o : n.players()) if (!o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 28 * 28) {
                o.heal(ALIVIO);
                Efecto.sobre(o, Efecto.Clase.CURA, 1);
            }
        }
        invulnerableTime = 0;
        super.hurt(damageSources().playerAttack(s), SACAR);
        if (isAlive()) super.perderAguante(aguanteMaximo() * PEDAZO, true);
        avisar(presos() == 0 ? ".nadie" : ".bien");
        return true;
    }

    /** A solas, vale por cualquier lado: no se lo puede rodear. */
    private boolean hayOtro(Player j) {
        return level().players().stream().anyMatch(o -> o != j && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 40 * 40);
    }

    private void avisar(String que) {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 28 * 28)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.tempano" + que), true);
    }

    /** Vale en los dos lados: así se ve que el hielo para el golpe, menos por donde llaman. */
    @Override public boolean cubierto(Player j) { return presos() > 0 && !indefenso() && (j == null || llama() < 0 || lado(j) != llama()); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.GLASS_HIT, 1.4F, 0.4F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        return super.hurt(fuente, indefenso() || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? dano : dano * (1 - TAPA * presos()));
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        if (fuerte && !level().isClientSide && !surgiendo() && lastHurtByPlayer != null && sacar(lastHurtByPlayer)) return;
        super.perderAguante(cantidad, fuerte);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (proxima > 0) proxima--;
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 14 == 0) playSound(SoundEvents.GLASS_STEP, 2, 0.4F);
        if (llama() >= 0 && reloj % 14 == 0) playSound(reloj % 28 == 0 ? SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR : SoundEvents.GLASS_HIT, 1.2F, 1.1F);
        if (presos() == 0 || indefenso() || --reloj > 0) return;
        if (llama() >= 0) {
            entityData.set(CUAL, -1);
            reloj = ENTRE;
            return;
        }
        int k = random.nextInt(presos());
        for (int i = 0; i < PRESOS; i++) if (dentro(i) && k-- == 0) llamar(i);
    }

    // --- Ataques ------------------------------------------------------------------------------------

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.5 && distancia < LARGO && proxima <= 0 && onGround() && getTarget() != null && Math.abs(getTarget().getY() - getY()) < 1.5) return Accion.CARGA;
        if (distancia > 3.7) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a != Accion.CARGA || level().isClientSide) return;
        alcanzados.clear();
        proxima = Math.round(ESPERA * dificultad().espera) + ARRANQUE + RESBALA;
        if (getTarget() instanceof ServerPlayer j) Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, ARRANQUE + 6);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.GLASS_PLACE, 2, 0.4F);
        if (a == Accion.CARGA) {
            if (t < ARRANQUE && t % 8 == 6) playSound(SoundEvents.GLASS_STEP, 2, 0.5F + t * 0.01F);
            if (t >= ARRANQUE) resbalar(t);
            return;
        }
        if (a == Accion.ATAQUE && t == MANOTAZO - 3) avanzar(0.25);
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.4F);
            Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), 3.8F, 140);
            golpear(3.8F, 140, 1.1F);
            return;
        }
        golpear(4.2F, 360, 1.6F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
        playSound(SoundEvents.GLASS_BREAK, 1.6F, 0.4F);
        if (level() instanceof ServerLevel n) {
            Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.7F);
            Efecto.en(n, Efecto.Clase.HIELO_ROTO, position().add(0, 0.4, 0), 1.2F);
        }
    }

    /** En línea recta y sin poder girar ni pararse. */
    private void resbalar(int t) {
        if (t == ARRANQUE) playSound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 1, 0.5F);
        if (t % 4 == 0) playSound(SoundEvents.GLASS_STEP, 2, 0.6F);
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(2.5), j -> j.isAlive() && !j.isSpectator() && !alcanzados.contains(j.getId()))) {
            if (Caidos.caido(j) || !Combate.alAlcance(this, j, 1.8F, 120)) continue;
            // quien esquiva a tiempo ya no se lo encuentra otra vez en la misma pasada
            alcanzados.add(j.getId());
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F);
        }
        for (EnemigoAbismo e : level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(0.4), e -> e != this && e.isAlive() && !e.esPesado())) {
            if (e instanceof Gelido g) g.partir(getTarget() instanceof Player j ? j : null);
            e.arrollado();
        }
        if (t > ARRANQUE + 2 && horizontalCollision) {
            topar();
            return;
        }
        Vec3 delante = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2.2));
        boolean suelo = false;
        for (double y : new double[] {-0.5, -1.5}) suelo |= level().getBlockState(BlockPos.containing(delante.x, getY() + y, delante.z)).blocksMotion();
        if (suelo) avanzar(0.6);
        else {
            setDeltaMovement(0, getDeltaMovement().y, 0);
            iniciar(Accion.NINGUNA);
        }
    }

    private void topar() {
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
        playSound(SoundEvents.GLASS_BREAK, 2, 0.5F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.HIELO_ROTO, getBoundingBox().getCenter(), 1.5F);
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * TOPAR, true);
        esperaAtaque = Math.max(esperaAtaque, 50);
        // del golpe, los de dentro se despiertan
        if (llama() < 0 && accion() != Accion.ATURDIDO) reloj = 1;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.POWDER_SNOW_BREAK; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.GLASS_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GLASS_BREAK; }
    @Override public float getVoicePitch() { return 0.4F; }
}
