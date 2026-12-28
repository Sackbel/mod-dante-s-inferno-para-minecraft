package com.nueveabismos.entidad;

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
 * ALTO: destripa. No tiene cara: lleva la de quien mira. Los golpes de ese no le hacen nada, salvo tras un parry; los de su hermano, sí. En la segunda
 * fase son dos, cada uno con la cara de un hermano y una sola vida para los dos.
 */
public class Alguacil extends Jefe {
    private static final EntityDataAccessor<Integer> ACUSADO = SynchedEntityData.defineId(Alguacil.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> CARA = SynchedEntityData.defineId(Alguacil.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Alguacil.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> COPIA = SynchedEntityData.defineId(Alguacil.class, EntityDataSerializers.BOOLEAN);
    private static final int TICKS_ABIERTO = 90, ESPERA_ESTOCADA = 90;
    public static final float DANO_ACUSADO = 0.08F;
    private static final int[] DOBLE = {16, 30};

    private int proximaEstocada = 40;
    private Alguacil original;

    public Alguacil(EntityType<? extends Alguacil> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 760)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ACUSADO, -1);
        datos.define(CARA, (byte) 0);
        datos.define(ABIERTO, 0);
        datos.define(COPIA, false);
    }

    @Override protected float aguanteMaximo() { return 140; }
    @Override public boolean enBarra() { return !esCopia(); }
    @Override public int almas() { return esCopia() ? 0 : super.almas(); }

    // --- La mirada ------------------------------------------------------------------------------------

    /** Mira a ese hermano: va a por él y se pone su cara. */
    public void acusar(ServerPlayer j) {
        atender(j);
        entityData.set(ACUSADO, j == null ? -1 : j.getId());
        entityData.set(CARA, (byte) (j == null ? 0 : Hermano.de(j).ordinal()));
        esperaAtaque = Math.max(esperaAtaque, 24);
    }

    /** La cara que lleva puesta. */
    public Hermano cara() { return Hermano.de(entityData.get(CARA)); }
    public boolean mira(Player j) { return entityData.get(ACUSADO) == j.getId(); }
    /** Tras un parry, los dos pueden herirlo un rato. */
    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    @Override public boolean cubierto(Player j) { return mira(j) && !abierto(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!cubierto(j)) return 1;
        playSound(SoundEvents.SHIELD_BLOCK, 1, 0.8F);
        return DANO_ACUSADO;
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        entityData.set(ABIERTO, TICKS_ABIERTO);
    }

    // --- La copia -------------------------------------------------------------------------------------

    public boolean esCopia() { return entityData.get(COPIA); }

    /** Lo que le hagan a ella lo sufre el de verdad. */
    public void copiar(Alguacil de) {
        original = de;
        entityData.set(COPIA, true);
        limitar(1);
        setHealth(de.getHealth());
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (original == null) return super.hurt(fuente, dano);
        if (!original.isAlive() || original.accion() == Accion.RENDIDO) return false;
        float antes = getHealth();
        boolean si = super.hurt(fuente, dano);
        if (si && getHealth() < antes) original.setHealth(original.getHealth() - (antes - getHealth()));
        return si;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (original != null) {
            if (!original.isAlive() || original.isRemoved()) desvanecer();
            else if (getHealth() != original.getHealth()) setHealth(original.getHealth());
        }
        if (proximaEstocada > 0) proximaEstocada--;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
    }

    public void desvanecer() {
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1);
        playSound(SoundEvents.GLASS_BREAK, 1, 0.5F);
        discard();
    }

    // --- Ataques --------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 24; default -> 32; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 38; case ATAQUE_DOBLE -> 46; case ATAQUE_LARGO -> 44; default -> 56; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.5 && distancia < 9 && proximaEstocada <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximaEstocada = Math.round(ESPERA_ESTOCADA * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.5) return null;
        // si el otro se le ha pegado a la espalda, gira más a menudo
        boolean rodeado = level().players().stream().anyMatch(j -> j != getTarget() && j.isAlive() && !j.isSpectator() && cerca(j, 3.4));
        int d = random.nextInt(10);
        return d < (rodeado ? 4 : 2) ? Accion.ATAQUE_IMPARABLE : d < 7 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.7F);
                golpear(3.7F, 150, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1, t == DOBLE[0] ? 0.9F : 0.75F);
                golpear(3.8F, 80, 0.7F);
                avanzar(0.3);
            }
            case ATAQUE_LARGO -> {
                if (t >= 17 && t < 24) avanzar(0.75);
                if (t == 17) playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6F, 0.7F);
                if (t == 24) golpear(3, 90, 1.1F);
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.CHAIN_PLACE, 1.5F, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(4.2F, 1.5F);
                playSound(SoundEvents.CHAIN_BREAK, 1.6F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.BELL_BLOCK; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHAIN_STEP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
