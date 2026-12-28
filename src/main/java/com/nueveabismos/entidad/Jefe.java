package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Lo común a los jefes: tienen fases, su vida se ve arriba y no caen sin su escena. Lo que cambia las reglas de la pelea (qué sale, cuándo pasa
 * de fase, qué escena la cierra) lo lleva una acción del círculo, que es quien los mira cada tick.
 */
public abstract class Jefe extends EnemigoAbismo {
    private static final EntityDataAccessor<Byte> FASE = SynchedEntityData.defineId(Jefe.class, EntityDataSerializers.BYTE);
    public static final int TICKS_CAMBIAR = 46;
    private static final int RUGE = 26;
    private static final double APARTA = 5.5;

    protected Jefe(EntityType<? extends Jefe> tipo, Level nivel) { super(tipo, nivel); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(FASE, (byte) 1);
    }

    public int fase() { return entityData.get(FASE); }
    /** Sin pasar por el cambio: para el cuerpo que sale a mitad de la pelea. */
    protected void ponerFase(int f) { entityData.set(FASE, (byte) f); }
    /** Si su vida va en la barra de arriba. */
    public boolean enBarra() { return true; }
    protected abstract SoundEvent rugido();

    /** Pasa a la fase siguiente: nadie puede herirlo mientras tanto, y aparta a los que tenga encima sin hacerles daño. */
    public void cambiarDeFase() {
        entityData.set(FASE, (byte) (fase() + 1));
        gastarMarca();
        iniciar(Accion.CAMBIAR);
    }

    /** Está en condiciones de empezar algo nuevo. */
    public boolean libre() { return isAlive() && !indefenso() && !surgiendo() && accion() != Accion.CAMBIAR; }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CAMBIAR) return;
        if (t == RUGE) {
            playSound(rugido(), 2, 0.6F);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.6F);
            Efecto.sobre(this, Efecto.Clase.PISOTON, 1.5F);
            for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(APARTA), j -> j.isAlive() && !j.isSpectator())) {
                j.knockback(1.3, getX() - j.getX(), getZ() - j.getZ());
                j.hurtMarked = true;
            }
        }
        if (t >= TICKS_CAMBIAR) iniciar(Accion.NINGUNA);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || accion() == Accion.CAMBIAR && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public void calmar() {
        if (accion() == Accion.CONJURAR) iniciar(Accion.NINGUNA);
        super.calmar();
    }

    /** Para las escenas, que él también tenga su papel: hace el gesto sin que nadie decida por él. */
    public void posar(Accion a) { iniciar(a); }

    @Override public boolean esPesado() { return true; }
    @Override public float danoRemate() { return getMaxHealth() * 0.09F; }
    @Override public int ticksMuerte() { return 60; }
    @Override public int almas() { return 50; }

    /** Barrido o pisotón: a quien esté dentro. Devuelve si ha dado a alguien. */
    protected boolean pisar(float radio, float multiplicador) {
        boolean dio = golpear(radio, 360, multiplicador);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.6F);
        return dio;
    }

    protected boolean cerca(Player j, double d) { return Combate.alAlcance(this, j, (float) d, 360); }
}
