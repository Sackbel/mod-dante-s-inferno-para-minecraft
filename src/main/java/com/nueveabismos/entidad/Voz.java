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
 * ALTO: destripa. Cuatro que cantan y una sola vida. Lo que cantan los arropa: apenas se les hiere hasta que se les calla a todos, y en su orden; eso lo lleva
 * {@code circulo/JefesSexto}. Cada uno se distingue por lo que lleva en la cabeza.
 */
public class Voz extends JefeVarios {
    private static final EntityDataAccessor<Byte> CUAL = SynchedEntityData.defineId(Voz.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> ARROPADA = SynchedEntityData.defineId(Voz.class, EntityDataSerializers.BOOLEAN);
    public static final int CUANTAS = 4;
    public static final float ARROPA = 0.3F;
    /** De la más grave a la más aguda. */
    private static final float[] TONO = {0.5F, 0.67F, 0.84F, 1.12F};
    private static final int[] DOBLE = {17, 30};

    private ServerPlayer toque;

    public Voz(EntityType<? extends Voz> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1100)
                .add(Attributes.MOVEMENT_SPEED, 0.215)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(CUAL, (byte) 0);
        datos.define(ARROPADA, true);
    }

    @Override protected float aguanteMaximo() { return 130; }
    @Override protected int ticksAturdido() { return 130; }
    @Override public float danoRemate() { return getMaxHealth() * 0.035F; }

    public int cual() { return entityData.get(CUAL); }
    public void ser(int cual) { entityData.set(CUAL, (byte) cual); }
    public float tono() { return TONO[cual() % TONO.length]; }
    public void arropar(boolean si) { entityData.set(ARROPADA, si); }

    // --- El canto -------------------------------------------------------------------------------------------

    public boolean cantando() { return accion() == Accion.CONJURAR; }
    public boolean callada() { return accion() == Accion.ESCRIBIR; }
    @Override public boolean cubierto(Player j) { return !indefenso() && entityData.get(ARROPADA); }

    /** Deja lo que hiciera y se pone a cantar. */
    public void cantar() {
        if (indefenso() || surgiendo() || accion() == Accion.CAMBIAR) return;
        toque = null;
        iniciar(Accion.CONJURAR);
    }

    /** Cierra la boca hasta que acabe la pieza. */
    public void callar() {
        toque = null;
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.GLASS_BREAK, 1, 0.5F + tono() * 0.4F);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 0.8F);
    }

    /** Se le ha quebrado la voz: al suelo, y con todo a la vista. */
    public void quebrar() {
        if (accion() == Accion.REMATADO || accion() == Accion.RENDIDO) return;
        iniciar(Accion.NINGUNA);
        perderAguante(aguanteMaximo() * 2, true);
    }

    /** Quien acaba de pegarle mientras cantaba. */
    public ServerPlayer gastarToque() {
        ServerPlayer j = toque;
        toque = null;
        return j;
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (level().isClientSide || !(fuente.getEntity() instanceof ServerPlayer j) || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || indefenso()) return super.hurt(fuente, dano);
        if (cantando() || callada()) {
            // ni les duele ni pierden pie: aquí solo cuenta a cuál se le pega
            if (cantando()) toque = j;
            playSound(SoundEvents.VEX_HURT, 0.8F, tono());
            return false;
        }
        return super.hurt(fuente, cubierto(j) ? dano * ARROPA : dano);
    }

    /** Mientras canta no lo tumban a golpes. */
    @Override
    public void perderAguante(float cantidad, boolean fuerte) { if (!cantando() && !callada()) super.perderAguante(cantidad, fuerte); }

    @Override public void sufrirParry(Player j) { if (!cantando() && !callada()) super.sufrirParry(j); }

    @Override public boolean libre() { return super.libre() && !cantando() && !callada(); }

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
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 26; default -> 34; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 38; case ATAQUE_DOBLE -> 48; case ATAQUE_LARGO -> 46; default -> 56; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.6 && distancia < 6.5) return Accion.ATAQUE_LARGO;
        if (distancia > 3.2) return null;
        int d = random.nextInt(10);
        return d < 1 ? Accion.ATAQUE_IMPARABLE : d < 4 ? Accion.ATAQUE_DOBLE : d < 5 ? Accion.ATAQUE_LARGO : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // el cantoral, con las dos manos
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.BOOK_PUT, 1.6F, 0.5F);
                golpear(3.2F, 120, 1.05F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, t == DOBLE[0] ? 0.9F : 0.75F);
                golpear(3.1F, 110, 0.7F);
                avanzar(0.25);
            }
            // una nota sostenida, a la cara
            case ATAQUE_LARGO -> {
                if (t == 8) playSound(SoundEvents.GHAST_WARN, 1, tono());
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.GHAST_SCREAM, 1.2F, tono());
                Efecto.sobre(this, Efecto.Clase.MAZAZO, yBodyRot, 5.5F, 50);
                golpear(6, 50, 0.9F);
            }
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(3.8F, 1.4F);
                playSound(SoundEvents.GHAST_SCREAM, 1.2F, tono() * 0.8F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.1F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.GHAST_SCREAM; }
    @Override protected SoundEvent getAmbientSound() { return callada() ? null : SoundEvents.GHAST_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public float getVoicePitch() { return tono(); }
}
