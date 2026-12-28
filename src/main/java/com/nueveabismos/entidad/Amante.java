package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Efecto;
import java.util.Comparator;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Ligero que baila en pareja y ataca detrás de la suya. Si se la matan, enloquece unos segundos: corre y no se le interrumpe, pero descuida la guardia. */
public class Amante extends EnemigoAbismo {
    public static final int TICKS_DUELO = 100;
    private static final EntityDataAccessor<Boolean> DUELO = SynchedEntityData.defineId(Amante.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation PRISA = NueveAbismos.id("duelo");
    private static final int[] VUELTA = {16, 29};
    private static final int INICIO_CRUCE = 16;
    private static final float DANO_EN_DUELO = 1.3F;
    private static final double LAZO = 16;

    private Amante pareja;
    private int duelo;

    public Amante(EntityType<? extends Amante> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.15)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(DUELO, false);
    }

    @Override protected float aguanteMaximo() { return 24; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 16 : a == Accion.ATAQUE_DOBLE ? VUELTA[0] : 22; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 29 : a == Accion.ATAQUE_DOBLE ? 42 : 38; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? VUELTA : super.golpes(a); }
    @Override public int almas() { return Olvidado.ALMAS; }

    public Amante pareja() { return pareja; }
    public boolean enDuelo() { return entityData.get(DUELO); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 2.5) return random.nextInt(3) == 0 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
        return distancia > 3.5 && distancia < 7 && random.nextInt(enDuelo() ? 6 : 16) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (level().isClientSide) return;
        if (a == Accion.NINGUNA && duelo > 0) esperaAtaque = Math.min(esperaAtaque, 8);
        // donde pega uno, pega enseguida el otro
        if (estaAtacando() && pareja != null && pareja.isAlive() && pareja.accion() == Accion.NINGUNA) pareja.esperaAtaque = Math.min(pareja.esperaAtaque, 4);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.5F);
                golpear(2.4F, 120, 1);
            }
            // una vuelta de vals: el segundo golpe llega por el otro lado
            case ATAQUE_DOBLE -> {
                if (t > 6 && t < VUELTA[1] - 1 && getTarget() != null && distanceTo(getTarget()) > 1.6) avanzar(0.13);
                if (t != VUELTA[0] && t != VUELTA[1]) return;
                playSound(SoundEvents.PHANTOM_FLAP, 0.9F, t == VUELTA[0] ? 1.5F : 1.8F);
                golpear(2.3F, 360, 0.85F);
            }
            default -> {
                if (t == 4) playSound(SoundEvents.PHANTOM_SWOOP, 0.9F, 1.4F);
                if (t >= INICIO_CRUCE && t < ticksAviso(a) && (getTarget() == null || distanceTo(getTarget()) > 1.7)) avanzar(0.78);
                if (t == ticksAviso(a)) {
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.2F);
                    golpear(2.2F, 130, 1.3F);
                }
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (duelo > 0) {
            if (duelo % 25 == 0) playSound(SoundEvents.GHAST_WARN, 0.5F, 1.7F);
            if (--duelo == 0) calmarse();
        }
        if ((tickCount + getId()) % 20 != 0) return;
        if (pareja != null && (!pareja.isAlive() || pareja.isRemoved())) pareja = null;
        if (pareja == null && duelo == 0) emparejar();
        if (pareja != null && getId() < pareja.getId()) Efecto.sobre(this, Efecto.Clase.LAZO, 0, pareja.getId(), 30);
    }

    private void emparejar() {
        level().getEntitiesOfClass(Amante.class, getBoundingBox().inflate(LAZO), e -> e != this && e.isAlive() && e.pareja == null && e.duelo == 0)
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent(e -> {
                    pareja = e;
                    e.pareja = this;
                });
    }

    /** Se queda sin nadie con quien bailar. */
    public void enloquecer() {
        if (!isAlive()) return;
        pareja = null;
        duelo = TICKS_DUELO;
        esperaAtaque = Math.min(esperaAtaque, 6);
        entityData.set(DUELO, true);
        getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(new AttributeModifier(PRISA, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        Efecto.sobre(this, Efecto.Clase.DUELO, 0, getBbWidth(), TICKS_DUELO);
        playSound(SoundEvents.GHAST_SCREAM, 0.7F, 1.6F);
    }

    private void calmarse() {
        entityData.set(DUELO, false);
        getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(PRISA);
    }

    /** En pleno duelo los golpes fuertes no lo cortan. */
    @Override public void perderAguante(float cantidad, boolean fuerte) { super.perderAguante(cantidad, fuerte && duelo == 0); }

    @Override public boolean hurt(DamageSource fuente, float dano) { return super.hurt(fuente, duelo > 0 ? dano * DANO_EN_DUELO : dano); }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level().isClientSide) return;
        if (duelo > 0) Efecto.sobre(this, Efecto.Clase.DUELO, 0, 0, 0);
        Efecto.sobre(this, Efecto.Clase.LAZO, 0, 0, 0);
        if (pareja == null) return;
        Amante viuda = pareja;
        pareja = null;
        Efecto.sobre(viuda, Efecto.Clase.LAZO, 0, 0, 0);
        viuda.enloquecer();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.ALLAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ALLAY_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.6F; }
}
