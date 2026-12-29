package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Ligero: cuanto más rato pasa sin que nadie lo golpee, más se enfurece, hasta tres veces: corre más, pega más y ataca más seguido. Cualquier golpe lo
 * devuelve a la calma. También se pelean entre ellos ({@link #renir}).
 */
public class Furioso extends EnemigoAbismo {
    public static final int IRA_MAXIMA = 3, TICKS_IRA = 140;
    private static final int PUNETAZO = 18, PLACAJE = 20, BUFIDO = 30, PACIENCIA = 120;
    private static final int[] DOBLE = {14, 26};
    /** Enzarzado con otro apenas nota a quien se mete. */
    public static final float DANO_ENZARZADO = 0.35F;
    private static final ResourceLocation IRA_ID = NueveAbismos.id("ira");
    private static final EntityDataAccessor<Byte> IRA = SynchedEntityData.defineId(Furioso.class, EntityDataSerializers.BYTE);

    private int sinGolpe;
    private Furioso rival;
    private int buscando;
    /** Hacia dónde mira cuando deja de reñir para escuchar. */
    private Float oteo;
    private boolean sinAlmas;
    /** Los hermanos que se han metido en la riña desde que empezó. */
    private final Set<Hermano> metidos = EnumSet.noneOf(Hermano.class);

    public Furioso(EntityType<? extends Furioso> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(IRA, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new Encararse());
    }

    public int ira() { return entityData.get(IRA); }

    @Override protected float aguanteMaximo() { return 24; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? PUNETAZO : a == Accion.ATAQUE_DOBLE ? DOBLE[0] : PLACAJE; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 32 : a == Accion.ATAQUE_DOBLE ? 40 : 38; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }
    @Override public int almas() { return sinAlmas ? 0 : Olvidado.ALMAS; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.SALPICADURA; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (rival != null) return null;
        if (distancia < 2.5) return random.nextInt(5) < 1 + ira() ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
        return distancia > 3.4 && distancia < 6 && random.nextInt(ira() == IRA_MAXIMA ? 10 : 25) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.DROWNED_AMBIENT_WATER, 1, 0.6F + 0.12F * ira());
        if (a == Accion.ATAQUE && t == PUNETAZO - 2) avanzar(0.35);
        if (a == Accion.ATAQUE_DOBLE && t > DOBLE[0] + 4 && t < DOBLE[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 1.6) avanzar(0.22);
        if (a == Accion.ATAQUE_LARGO && t >= 12 && t < PLACAJE && (getTarget() == null || distanceTo(getTarget()) > 1.7)) avanzar(0.6);
        for (int g : golpes(a)) if (t == g) {
            playSound(SoundEvents.PLAYER_ATTACK_STRONG, 0.8F, 0.6F);
            golpear(2.4F, 110, a == Accion.ATAQUE ? 1.1F : a == Accion.ATAQUE_DOBLE ? 0.8F : 1.25F);
        }
    }

    // --- La ira --------------------------------------------------------------------------------

    public void enfurecer(int cuanto) {
        int antes = ira(), i = Math.min(IRA_MAXIMA, antes + cuanto);
        sinGolpe = 0;
        if (i == antes || !isAlive() || indefenso() || surgiendo()) return;
        poner(i);
        playSound(SoundEvents.DROWNED_HURT_WATER, 1, 0.9F - i * 0.15F);
        if (i == IRA_MAXIMA) playSound(SoundEvents.FIRE_EXTINGUISH, 0.7F, 0.7F);
        Efecto.sobre(this, Efecto.Clase.IRA, i);
    }

    public void enfriar() {
        sinGolpe = 0;
        if (ira() == 0) return;
        poner(0);
        playSound(SoundEvents.FIRE_EXTINGUISH, 0.6F, 1.3F);
        Efecto.sobre(this, Efecto.Clase.IRA, 0);
    }

    private void poner(int i) {
        entityData.set(IRA, (byte) i);
        for (var a : java.util.List.of(Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE)) {
            getAttribute(a).removeModifier(IRA_ID);
            if (i > 0) getAttribute(a).addTransientModifier(new AttributeModifier(IRA_ID, 0.12 * i, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, dano)) return false;
        if (!level().isClientSide && fuente.getEntity() instanceof Player j) {
            if (rival != null) metidos.add(Hermano.de(j));
            else enfriar();
        }
        return true;
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        // con la ira al máximo apenas descansa entre golpe y golpe
        if (a == Accion.NINGUNA) esperaAtaque = Math.round(esperaAtaque * (1 - 0.18F * ira()));
        if (a == Accion.ATURDIDO) enfriar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || rival != null || surgiendo() || indefenso() || getTarget() == null) return;
        if (++sinGolpe >= TICKS_IRA) enfurecer(1);
        if (ira() == IRA_MAXIMA && (tickCount + getId()) % BUFIDO == 0) Efecto.sobre(this, Efecto.Clase.IRA, 1);
    }

    // --- Entre ellos ---------------------------------------------------------------------------

    /** Sin nada entre manos: puede ponerse a reñir. */
    public boolean libre() { return isAlive() && rival == null && accion() == Accion.NINGUNA; }
    public Furioso rival() { return rival; }
    public boolean enzarzado() { return accion() == Accion.DISPUTAR; }
    public Set<Hermano> metidos() { return metidos; }

    /** Va a por otro de los suyos y se olvida de los hermanos. Con null, lo deja. */
    public void renir(Furioso otro) {
        rival = otro;
        buscando = 0;
        metidos.clear();
        if (otro == null && accion() == Accion.DISPUTAR) iniciar(Accion.NINGUNA);
    }

    /** En plena riña se calla, se yergue y mira hacia ese giro. Con null, vuelve a lo suyo. */
    public void otear(Float giro) {
        if (rival == null && giro != null || java.util.Objects.equals(oteo, giro)) return;
        oteo = giro;
        if (giro != null && accion() == Accion.DISPUTAR) iniciar(Accion.NINGUNA);
        buscando = 0;
    }
    public boolean oteando() { return oteo != null; }

    /** Uno de muchos: con esa parte de su vida. {@code paga}: si da almas. */
    public void enHorda(float vida, boolean paga) {
        var a = getAttribute(Attributes.MAX_HEALTH);
        a.setBaseValue(a.getBaseValue() * vida);
        setHealth(getMaxHealth());
        sinAlmas = !paga;
    }

    @Override public float factorDano(Movimiento golpe, Player j) { return rival != null && !indefenso() ? DANO_ENZARZADO : 1; }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.DISPUTAR || rival == null) return;
        mirar(rival, 25);
        if ((t + getId() * 5) % 13 != 0) return;
        playSound(SoundEvents.PLAYER_ATTACK_STRONG, 0.9F, 0.55F + random.nextFloat() * 0.2F);
        Efecto.sobre(rival, Efecto.Clase.SALPICADURA, 0.5F);
    }

    private class Encararse extends Goal {
        Encararse() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { return rival != null && !indefenso(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { getNavigation().stop(); }

        @Override
        public void tick() {
            if (rival == null || isImmobile()) return;
            if (oteo != null) {
                getNavigation().stop();
                setYRot(Mth.approachDegrees(getYRot(), oteo, 18));
                yBodyRot = getYRot();
                // la cabeza barre de lado a lado, cada uno a su aire
                yHeadRot = getYRot() + Mth.sin((tickCount + getId() * 9) * 0.11F) * 40;
                return;
            }
            getLookControl().setLookAt(rival, 30, 30);
            // si no se alcanzan, riñen a voces desde donde estén
            if (distanceTo(rival) < 1.7 || ++buscando > PACIENCIA) {
                getNavigation().stop();
                iniciar(Accion.DISPUTAR);
            } else if (tickCount % 5 == 0) getNavigation().moveTo(rival, 1.4);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.DROWNED_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DROWNED_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DROWNED_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (0.85F - 0.08F * ira()); }
}
