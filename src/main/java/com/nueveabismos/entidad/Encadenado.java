package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Uno de los dos primeros hermanos: el que mató y el muerto, con una sola vida y la misma cadena. De pie apenas les duele nada. Cuándo uno arroja al
 * otro, cuándo corren con la cadena tendida y qué los echa abajo lo lleva {@code circulo/JefesNoveno}.
 */
public class Encadenado extends JefeVarios {
    private static final EntityDataAccessor<Boolean> MUERTO = SynchedEntityData.defineId(Encadenado.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ARROPADO = SynchedEntityData.defineId(Encadenado.class, EntityDataSerializers.BOOLEAN);
    public static final float ENTERO = 0.3F;
    /** Lo que tardan en colocarse antes de correr. */
    public static final int ARRANQUE = 46;
    private static final int[] DOS = {17, 31}, NINGUNO = {};

    public Encadenado(EntityType<? extends Encadenado> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1350)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(MUERTO, false);
        datos.define(ARROPADO, true);
    }

    @Override protected float aguanteMaximo() { return 170; }
    @Override protected int ticksAturdido() { return 150; }
    @Override public float danoRemate() { return getMaxHealth() * 0.04F; }

    /** El que no levantó la mano. */
    public boolean muerto() { return entityData.get(MUERTO); }
    public void ser(boolean muerto) { entityData.set(MUERTO, muerto); }
    public void arropar(boolean si) { entityData.set(ARROPADO, si); }
    @Override public boolean cubierto(Player j) { return entityData.get(ARROPADO) && !indefenso(); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean nada = fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && cubierto(null);
        if (nada && !level().isClientSide) playSound(SoundEvents.CHAIN_HIT, 1.2F, muerto() ? 1.1F : 0.7F);
        return super.hurt(fuente, nada ? dano * ENTERO : dano);
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { super.perderAguante(cubierto(null) ? cantidad * ENTERO : cantidad, fuerte); }

    /** Con la cadena trabada, se van los dos al suelo. */
    public void desplomarse() {
        if (accion() == Accion.REMATADO || accion() == Accion.RENDIDO || surgiendo()) return;
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * 2, true);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
    }

    /** No empieza nada nuevo durante un rato: van a hacer algo los dos. */
    public void esperar(int ticks) { esperaAtaque = Math.max(esperaAtaque, ticks); }

    /** Lo que está haciendo lo lleva la pelea, y no él. */
    public boolean ocupado() { return switch (accion()) { case CONJURAR, AGARRAR, ESCRIBIR, CARGA -> true; default -> false; }; }
    @Override public boolean libre() { return super.libre() && !ocupado(); }

    public void encarar(Vec3 donde) {
        float giro = Efecto.hacia(position(), donde);
        setYRot(giro);
        yBodyRot = yHeadRot = giro;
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
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> DOS[0]; case ATAQUE_LARGO -> 27; case CARGA -> ARRANQUE; default -> 38; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 40; case ATAQUE_DOBLE -> 52; case ATAQUE_LARGO -> 50; case CARGA -> ARRANQUE + 80; default -> 62; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : a == Accion.CARGA ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.8 && distancia < 6.8) return Accion.ATAQUE_LARGO;
        if (distancia > 3.2) return null;
        int d = random.nextInt(10);
        return d < (muerto() ? 0 : 2) ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        // el cayado llega más lejos; la quijada pega más
        float largo = muerto() ? 3.7F : 3.1F, fuerza = muerto() ? 0.85F : 1.1F;
        switch (a) {
            case ATAQUE -> {
                if (t == 4) playSound(SoundEvents.CHAIN_STEP, 1.2F, 0.8F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, muerto() ? 1 : 0.7F);
                avanzar(0.25);
                golpear(largo, 110, fuerza);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, t == DOS[0] ? 0.9F : 0.7F);
                avanzar(0.3);
                golpear(largo, 120, fuerza * 0.7F);
            }
            case ATAQUE_LARGO -> {
                if (t > ticksAviso(a) - 9 && t < ticksAviso(a) - 1 && getTarget() != null && distanceTo(getTarget()) > 2.4) avanzar(0.48);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.7F);
                golpear(largo + 0.4F, 60, fuerza * 1.1F);
            }
            // el golpe de aquel día, otra vez
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.6F);
                if (t != ticksAviso(a)) return;
                pisar(4, 1.4F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
            }
            default -> { }
        }
    }

    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.HIELO_ROTO; }
    @Override protected SoundEvent rugido() { return SoundEvents.CHAIN_BREAK; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHAIN_STEP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PLAYER_HURT_FREEZE; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GLASS_BREAK; }
    @Override public float getVoicePitch() { return muerto() ? 0.9F : 0.6F; }
}
