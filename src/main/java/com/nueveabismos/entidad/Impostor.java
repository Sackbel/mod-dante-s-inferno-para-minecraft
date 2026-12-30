package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Ligero que hace de uno de los hermanos: se sabe los golpes de ese y casi no le entran, pero no los del otro. Si el otro le da uno fuerte, o cualquiera
 * le para el suyo, se le cae la careta y ya no engaña a nadie. Cuando ese a quien copia da un golpe fuerte, él también quiere dar el suyo.
 */
public class Impostor extends EnemigoAbismo {
    public static final float SABIDO = 0.35F, SIN_CARETA = 1.25F;
    private static final int MAZO = 24, TAJO = 17, ESPERA_COPIA = 50;
    private static final int[] DOS = {14, 27};
    private static final double VE = 9;
    /** De quién hace: 0, del Sepulturero; 1, del Campanero. */
    private static final EntityDataAccessor<Boolean> DE_CAMPANERO = SynchedEntityData.defineId(Impostor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CARETA = SynchedEntityData.defineId(Impostor.class, EntityDataSerializers.BOOLEAN);

    private int proximaCopia;

    public Impostor(EntityType<? extends Impostor> tipo, Level nivel) {
        super(tipo, nivel);
        // por turnos, para que siempre haya de los dos
        if (!nivel.isClientSide) entityData.set(DE_CAMPANERO, getId() % 2 == 0);
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 4.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(DE_CAMPANERO, false);
        datos.define(CARETA, true);
    }

    public Hermano copia() { return entityData.get(DE_CAMPANERO) ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    public void copiar(Hermano h) { entityData.set(DE_CAMPANERO, h == Hermano.CAMPANERO); }
    public boolean conCareta() { return entityData.get(CARETA); }

    @Override protected float aguanteMaximo() { return 30; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS[0] : a == Accion.ATAQUE_LARGO ? MAZO : TAJO; }
    /** Donde ellos recogen el arma, él se tropieza con ella: da tiempo a castigarlo. */
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE_DOBLE ? 48 : a == Accion.ATAQUE_LARGO ? 54 : 34; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int almas() { return 7; }
    @Override protected boolean dejaCuerpo() { return false; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.7) return null;
        return random.nextInt(3) == 0 ? Accion.ATAQUE : copia() == Hermano.CAMPANERO ? Accion.ATAQUE_LARGO : Accion.ATAQUE_DOBLE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 3) playSound(SoundEvents.BAMBOO_WOOD_STEP, 1.2F, 0.6F);
        if (a == Accion.ATAQUE_DOBLE && t > DOS[0] + 3 && t < DOS[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 1.7) avanzar(0.2);
        if (a == Accion.ATAQUE_LARGO && t == MAZO - 3) avanzar(0.3);
        for (int g : golpes(a)) if (t == g) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, a == Accion.ATAQUE_LARGO ? 0.6F : 1.1F);
            golpear(a == Accion.ATAQUE_LARGO ? 2.8F : 2.7F, a == Accion.ATAQUE_LARGO ? 80 : 115, a == Accion.ATAQUE_LARGO ? 1.3F : a == Accion.ATAQUE ? 0.9F : 0.7F);
            if (a == Accion.ATAQUE_LARGO) playSound(SoundEvents.WOOD_BREAK, 1, 0.6F);
        }
    }

    // --- La careta ------------------------------------------------------------------------------

    /** Si el hermano al que copia está solo, a él también le entran los golpes. */
    private boolean hayOtro(Player suyo) {
        return level().players().stream().anyMatch(o -> o != suyo && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 40 * 40);
    }

    /** Vale en los dos lados: así se ve que le toca al otro. */
    @Override
    public boolean cubierto(Player j) { return j != null && conCareta() && !indefenso() && Hermano.de(j) == copia() && hayOtro(j); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.BAMBOO_WOOD_HIT, 1.2F, 1.2F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        return super.hurt(fuente, j == null ? dano : cubierto(j) ? dano * SABIDO : conCareta() ? dano : dano * SIN_CARETA);
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        boolean sabido = lastHurtByPlayer != null && cubierto(lastHurtByPlayer);
        super.perderAguante(sabido ? cantidad * SABIDO : cantidad, fuerte && !sabido);
        if (fuerte && !sabido && !level().isClientSide && isAlive() && lastHurtByPlayer != null) quitarCareta();
    }

    @Override
    public void sufrirParry(Player j) {
        quitarCareta();
        super.sufrirParry(j);
    }

    public void quitarCareta() {
        if (!conCareta()) return;
        entityData.set(CARETA, false);
        playSound(SoundEvents.SHIELD_BREAK, 0.8F, 1.5F);
        playSound(SoundEvents.VILLAGER_NO, 0.9F, 0.6F);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 0.7F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || !conCareta() || proximaCopia > 0 && --proximaCopia > 0 || accion() != Accion.NINGUNA) return;
        for (Player o : level().players()) {
            if (!(o instanceof ServerPlayer j) || Hermano.de(j) != copia() || j.distanceToSqr(this) > VE * VE) continue;
            Movimiento m = Combate.movimiento(j);
            if (!m.esAtaque() || !m.esFuerte()) continue;
            proximaCopia = ESPERA_COPIA;
            azuzar();
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.BAMBOO_WOOD_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ARMOR_STAND_BREAK; }
    @Override public float getVoicePitch() { return 0.55F; }
}
