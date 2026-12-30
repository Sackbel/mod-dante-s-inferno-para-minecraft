package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * ALTO: destripa. Uno de los tres de la Compañía: tres cuerpos, una vida y una sola careta. A quien no la lleva apenas le duele nada; al que la lleva, unos cuantos
 * golpes fuertes o un parry se la hacen saltar. Adónde va a parar y quién la coge es cosa de {@code circulo/JefesOctavo}.
 */
public class Comico extends JefeVarios {
    private static final EntityDataAccessor<Byte> CUAL = SynchedEntityData.defineId(Comico.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> CARETA = SynchedEntityData.defineId(Comico.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ARROPADO = SynchedEntityData.defineId(Comico.class, EntityDataSerializers.BOOLEAN);
    public static final int CUANTOS = 3, FUERTES = 3;
    public static final float SIN_CARA = 0.3F;
    private static final float[] TONO = {0.6F, 1.15F, 1.45F};
    private static final int[] DOS = {16, 29};

    private int fuertes;
    private ServerPlayer suelta;

    public Comico(EntityType<? extends Comico> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1150)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 5.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(CUAL, (byte) 0);
        datos.define(CARETA, false);
        datos.define(ARROPADO, true);
    }

    @Override protected float aguanteMaximo() { return 140; }
    @Override protected int ticksAturdido() { return 140; }
    @Override public float danoRemate() { return getMaxHealth() * 0.04F; }

    /** 0, el Barba; 1, la Dama; 2, el Gracioso. */
    public int cual() { return entityData.get(CUAL); }
    public void ser(int cual) { entityData.set(CUAL, (byte) cual); }
    public float tono() { return TONO[cual() % TONO.length]; }
    public boolean conCareta() { return entityData.get(CARETA); }
    /** Con un hermano en el suelo no hay a quién pasarle la careta: entonces a todos les duele. */
    public void arropar(boolean si) { entityData.set(ARROPADO, si); }

    public void poner(boolean careta) {
        fuertes = 0;
        suelta = null;
        entityData.set(CARETA, careta);
    }

    /** Vale en los dos lados: así se ve a cuál hay que pegarle. */
    @Override public boolean cubierto(Player j) { return !conCareta() && entityData.get(ARROPADO) && !indefenso(); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean nada = fuente.getEntity() instanceof Player j && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && cubierto(j);
        if (nada && !level().isClientSide) playSound(SoundEvents.DECORATED_POT_HIT, 1, tono());
        return super.hurt(fuente, nada ? dano * SIN_CARA : dano);
    }

    // --- La careta --------------------------------------------------------------------------------------------

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        super.perderAguante(cubierto(null) ? cantidad * SIN_CARA : cantidad, fuerte);
        if (fuerte && conCareta() && entityData.get(ARROPADO) && lastHurtByPlayer instanceof ServerPlayer j && ++fuertes >= FUERTES) saltar(j);
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        if (conCareta() && entityData.get(ARROPADO) && j instanceof ServerPlayer s) saltar(s);
    }

    private void saltar(ServerPlayer j) {
        if (level().isClientSide || accion() == Accion.CAMBIAR || accion() == Accion.RENDIDO) return;
        suelta = j;
    }

    /** Quién acaba de hacerle saltar la careta, una sola vez. */
    public ServerPlayer gastarSuelta() {
        ServerPlayer j = suelta;
        suelta = null;
        return j;
    }

    /** Sin careta que valga, se vienen abajo los tres. */
    public void desplomarse() {
        if (accion() == Accion.REMATADO || accion() == Accion.RENDIDO || surgiendo()) return;
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * 2, true);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 0.8F);
    }

    /** Se van a la vez. */
    @Override
    protected void quedarSolo(boolean vencido) {
        if (!vencido) {
            discard();
            return;
        }
        limitar(0);
        iniciar(Accion.NINGUNA);
        invulnerableTime = 0;
        kill();
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 19; case ATAQUE_DOBLE -> DOS[0]; case ATAQUE_LARGO -> 26; default -> 36; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 38; case ATAQUE_DOBLE -> 50; case ATAQUE_LARGO -> 48; default -> 58; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.6 && distancia < 7) return Accion.ATAQUE_LARGO;
        if (distancia > 3) return null;
        int d = random.nextInt(10);
        return d < 1 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t == 4) playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1, 1.3F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, tono());
                avanzar(0.25);
                golpear(3, 110, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, t == DOS[0] ? 1.2F : 0.9F);
                avanzar(0.3);
                golpear(3, 115, 0.7F);
            }
            // una estocada de teatro: tres pasos y a fondo
            case ATAQUE_LARGO -> {
                if (t == 6) playSound(SoundEvents.NOTE_BLOCK_SNARE.value(), 1.6F, tono());
                if (t > ticksAviso(a) - 9 && t < ticksAviso(a) - 1 && getTarget() != null && distanceTo(getTarget()) > 2.4) avanzar(0.5);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.3F);
                golpear(3.4F, 50, 1.15F);
            }
            // la reverencia: sombrero al suelo y a los que haya alrededor
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 1.8F, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(3.8F, 1.4F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.1F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WITCH_CELEBRATE; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WANDERING_TRADER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.BAMBOO_WOOD_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ARMOR_STAND_BREAK; }
    @Override public float getVoicePitch() { return tono(); }
}
