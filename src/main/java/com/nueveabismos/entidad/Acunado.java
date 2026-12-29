package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.EnumSet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Ligero: al caer suelta lo que llevaba, y los demás corren a recogerlo. Cada puñado lo hace más grande y más duro, hasta tres; muerto, lo devuelve todo.
 * Agachado a por monedas le duele más, y un golpe fuerte lo levanta con las manos vacías.
 */
public class Acunado extends EnemigoAbismo {
    public static final int TICKS_RECOGER = 26, FORTUNA_MAXIMA = 3;
    private static final int CABEZAZO = 20, SALTO = 20, PACIENCIA = 110, DISTRAIDO = 50;
    private static final int[] DOBLE = {15, 28};
    private static final float DANO_AGACHADO = 1.5F;
    private static final ResourceLocation FORTUNA_ID = NueveAbismos.id("fortuna");
    private static final EntityDataAccessor<Byte> FORTUNA = SynchedEntityData.defineId(Acunado.class, EntityDataSerializers.BYTE);

    private Calderilla monedas;
    /** El lote de una puja: se planta encima hasta que se adjudica. */
    private Vec3 lote;
    private int distraido;

    public Acunado(EntityType<? extends Acunado> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34)
                .add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(FORTUNA, (byte) 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new Codicia());
    }

    public int fortuna() { return entityData.get(FORTUNA); }
    public boolean recogiendo() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return 24 + 5 * fortuna(); }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? CABEZAZO : a == Accion.ATAQUE_DOBLE ? DOBLE[0] : SALTO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 34 : a == Accion.ATAQUE_DOBLE ? 42 : 38; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }
    @Override public int almas() { return Olvidado.ALMAS; }
    @Override public float factorDano(Movimiento golpe, Player j) { return recogiendo() ? DANO_AGACHADO : 1; }
    /** Es de metal: las Bocas no lo quieren. */
    @Override protected boolean dejaCuerpo() { return false; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 2.5) return random.nextInt(3) == 0 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
        return distancia > 3.5 && distancia < 6 && random.nextInt(25) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE && t == 6) playSound(SoundEvents.CHAIN_PLACE, 1, 1.4F);
        if (a == Accion.ATAQUE && t == CABEZAZO - 2) avanzar(0.35);
        if (a == Accion.ATAQUE_DOBLE && t > DOBLE[0] + 4 && t < DOBLE[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 1.6) avanzar(0.2);
        if (a == Accion.ATAQUE_LARGO) {
            if (t == 12) playSound(SoundEvents.CHAIN_BREAK, 1, 1.5F);
            if (t >= 12 && t < SALTO && (getTarget() == null || distanceTo(getTarget()) > 1.7)) avanzar(0.6);
        }
        for (int g : golpes(a)) if (t == g) {
            playSound(a == Accion.ATAQUE ? SoundEvents.ANVIL_PLACE : SoundEvents.PLAYER_ATTACK_WEAK, 0.5F, a == Accion.ATAQUE ? 1.7F : 0.8F);
            golpear(2.4F, a == Accion.ATAQUE ? 90 : 110, a == Accion.ATAQUE ? 1.15F : a == Accion.ATAQUE_DOBLE ? 0.8F : 1.3F);
        }
    }

    // --- El dinero -----------------------------------------------------------------------------

    public boolean codicioso() {
        return isAlive() && fortuna() < FORTUNA_MAXIMA && monedas == null && lote == null && distraido == 0 && !indefenso() && !surgiendo();
    }

    public void codiciar(Calderilla c) {
        if (codicioso()) monedas = c;
    }

    /** @param p dónde está el lote por el que se puja, o null si ya no hay */
    public void pujar(Vec3 p) { lote = p; }
    public boolean pujando() { return lote != null; }

    public void enriquecer(int cuanto) {
        int antes = fortuna(), f = Math.min(FORTUNA_MAXIMA, antes + cuanto);
        if (f == antes || !isAlive()) return;
        entityData.set(FORTUNA, (byte) f);
        float vida = getMaxHealth();
        poner(Attributes.SCALE, 0.11 * f, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        poner(Attributes.MAX_HEALTH, 0.35 * f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        poner(Attributes.ATTACK_DAMAGE, 0.15 * f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        heal(getMaxHealth() - vida + 6);
        playSound(SoundEvents.CHAIN_FALL, 1.4F, 1.9F - f * 0.2F);
        playSound(SoundEvents.PLAYER_LEVELUP, 0.5F, 0.6F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.LUZ, position().add(0, getBbHeight() * 0.7, 0), 8 + 6 * f);
    }

    /** Lo entrega todo, y vuelve a ser el de antes. */
    public int vaciar() {
        int f = fortuna();
        if (f == 0) return 0;
        entityData.set(FORTUNA, (byte) 0);
        for (var a : java.util.List.of(Attributes.SCALE, Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE)) getAttribute(a).removeModifier(FORTUNA_ID);
        setHealth(Math.min(getHealth(), getMaxHealth()));
        return f;
    }

    private void poner(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> cual, double cuanto, AttributeModifier.Operation como) {
        getAttribute(cual).addOrUpdateTransientModifier(new AttributeModifier(FORTUNA_ID, cuanto, como));
    }

    @Override
    public void iniciar(Accion a) {
        boolean recogia = recogiendo();
        super.iniciar(a);
        // con las manos vacías, tarda en volver a pensar en el dinero
        if (recogia && a != Accion.CONJURAR) {
            monedas = null;
            if (a != Accion.NINGUNA) distraido = DISTRAIDO;
        }
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (monedas == null || monedas.isRemoved()) {
            iniciar(Accion.NINGUNA);
            return;
        }
        if (t % 6 == 0) playSound(SoundEvents.CHAIN_STEP, 1, 1.5F + t * 0.015F);
        if (t < TICKS_RECOGER) return;
        int cuanto = monedas.monto();
        monedas.discard();
        iniciar(Accion.NINGUNA);
        enriquecer(cuanto);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (distraido > 0) distraido--;
    }

    @Override
    public void die(DamageSource fuente) {
        boolean vivo = !dead;
        super.die(fuente);
        if (vivo && dead && level() instanceof ServerLevel n) Calderilla.soltar(n, position(), 1 + fortuna());
    }

    private class Codicia extends Goal {
        private int lleva;

        Codicia() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { return !indefenso() && distraido == 0 && (lote != null || monedas != null); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() { lleva = 0; }
        @Override public void stop() { getNavigation().stop(); }

        @Override
        public void tick() {
            if (monedas != null && monedas.isRemoved()) monedas = null;
            Vec3 p = lote != null ? lote : monedas != null ? monedas.position() : null;
            if (p == null || isImmobile()) return;
            getLookControl().setLookAt(p.x, p.y + 0.3, p.z);
            double falta = position().subtract(p).horizontalDistance();
            if (falta < (lote != null ? 1.6 : 1.1) && Math.abs(getY() - p.y) < 2) {
                getNavigation().stop();
                if (lote == null) iniciar(Accion.CONJURAR);
            } else if (lote == null && ++lleva > PACIENCIA) {
                monedas = null;
                distraido = DISTRAIDO;
            } else if (tickCount % 5 == 0) getNavigation().moveTo(p.x, p.y, p.z, 1.4);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PIGLIN_ADMIRING_ITEM; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.COPPER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PIGLIN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (1.1F - 0.12F * fortuna()); }
}
