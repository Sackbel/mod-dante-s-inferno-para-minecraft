package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
 * ALTO: destripa. De frente lo tapa la bandeja. A toque de campanilla le cae a un hermano una campana de plata, que también vale para él; y en la
 * segunda fase se sirve a sí mismo bajo una de tres.
 */
public class Maestresala extends Jefe {
    private static final EntityDataAccessor<Boolean> OCULTO = SynchedEntityData.defineId(Maestresala.class, EntityDataSerializers.BOOLEAN);
    public static final int TOQUE = 16, TICKS_TOCAR = 34, TICKS_REVERENCIA = 24;
    private static final int[] DOBLE = {17, 32};
    private static final float DANO_BANDEJA = 0.25F, DANO_ESPALDA = 1.15F, ARCO_BANDEJA = 75;

    private int proximoLargo = 60;
    private boolean tocado;
    /** Solo para dibujarlo: ya se ha quitado la tapa. */
    public boolean destapado;

    public Maestresala(EntityType<? extends Maestresala> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900)
                .add(Attributes.MOVEMENT_SPEED, 0.225)
                .add(Attributes.ATTACK_DAMAGE, 6.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(OCULTO, false);
    }

    @Override protected float aguanteMaximo() { return 130; }
    @Override protected int ticksAturdido() { return 110; }

    // --- La bandeja -------------------------------------------------------------------------------------

    @Override
    public boolean cubierto(Player j) {
        if (indefenso() || !isAlive() || accion() == Accion.TAMBALEO || accion() == Accion.CAMBIAR) return false;
        return Math.abs(Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot)) < ARCO_BANDEJA;
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.ANVIL_LAND, 0.4F, 1.5F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (accion() != Accion.REMATADO && fuente.getEntity() instanceof Player j && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            dano *= cubierto(j) ? DANO_BANDEJA : DANO_ESPALDA;
        return super.hurt(fuente, dano);
    }

    @Override
    public void vencer(ServerPlayer j) {
        mostrar();
        super.vencer(j);
    }

    // --- La campanilla ----------------------------------------------------------------------------------

    public boolean tocar() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        tocado = false;
        iniciar(Accion.CONJURAR);
        return true;
    }

    /** Si acaba de sonar. */
    public boolean gastarToque() {
        boolean si = tocado;
        tocado = false;
        return si;
    }

    /** Le ha caído encima la campana. */
    public void tragarseLaCampana() { perderAguante(aguanteMaximo() * 2, true); }

    // --- El plato del día -------------------------------------------------------------------------------

    /** Hace una reverencia y desaparece bajo una campana. */
    public boolean servirse() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.WANDERING_TRADER_YES, 1.6F, 0.5F);
        return true;
    }

    @Override public boolean oculto() { return entityData.get(OCULTO); }

    public void salir(Vec3 donde, boolean pillado) {
        mostrar();
        teleportTo(donde.x, donde.y, donde.z);
        iniciar(Accion.NINGUNA);
        if (pillado) tragarseLaCampana();
        else playSound(SoundEvents.WITCH_CELEBRATE, 1.6F, 0.6F);
    }

    private void mostrar() { entityData.set(OCULTO, false); }

    @Override public boolean libre() { return super.libre() && !oculto(); }
    @Override public boolean isPickable() { return super.isPickable() && !oculto(); }
    @Override public boolean isPushable() { return super.isPushable() && !oculto(); }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || oculto() && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        switch (a) {
            case CONJURAR -> {
                if (t == TOQUE || t == TOQUE + 5) playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 2.4F, 1.6F);
                if (t == TOQUE) tocado = true;
                if (t >= TICKS_TOCAR) iniciar(Accion.NINGUNA);
            }
            case ESCRIBIR -> {
                if (t < TICKS_REVERENCIA) return;
                entityData.set(OCULTO, true);
                Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1);
                iniciar(Accion.DISPUTAR);
            }
            // quien lleva la pelea lo saca; si no hay nadie, sale solo
            case DISPUTAR -> { if (t > 460) salir(position(), false); }
            default -> { }
        }
    }

    @Override
    public void calmar() {
        if (oculto()) salir(position(), false);
        super.calmar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && proximoLargo > 0) proximoLargo--;
    }

    // --- Ataques ----------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 21; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 24; default -> 33; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 40; case ATAQUE_DOBLE -> 50; case ATAQUE_LARGO -> 46; default -> 56; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < 8.5 && proximoLargo <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximoLargo = Math.round(120 * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.4) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // pincha
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.35);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1, 0.8F);
                golpear(3.7F, 60, 1.1F);
            }
            // un bandejazo y, al volver, el tenedor
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                boolean bandeja = t == DOBLE[0];
                playSound(bandeja ? SoundEvents.ANVIL_LAND : SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, bandeja ? 1.4F : 0.7F);
                golpear(3.1F, 130, 0.75F);
                avanzar(0.25);
            }
            // se desliza con el tenedor por delante
            case ATAQUE_LARGO -> {
                if (t == 14) playSound(SoundEvents.GRINDSTONE_USE, 1, 1.5F);
                if (t >= 14 && t < 24) avanzar(0.68);
                if (t == 24) golpear(3.3F, 70, 1.2F);
            }
            // la bandeja, contra el suelo
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(3.9F, 1.4F);
                playSound(SoundEvents.ANVIL_LAND, 1.3F, 0.6F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WITCH_CELEBRATE; }
    @Override protected SoundEvent getAmbientSound() { return oculto() ? null : SoundEvents.WANDERING_TRADER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WANDERING_TRADER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WANDERING_TRADER_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
