package com.nueveabismos.entidad;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Base de los enemigos del mod: ataques anunciados, barra de aguante, aturdimiento y remate. */
public abstract class EnemigoAbismo extends Monster {
    public enum Accion { NINGUNA, ATAQUE, ATAQUE_IMPARABLE, TAMBALEO, ATURDIDO, REMATADO }

    private static final Accion[] ACCIONES = Accion.values();
    private static final EntityDataAccessor<Byte> ACCION =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> AGUANTE =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.FLOAT);
    private static final int TICKS_TAMBALEO = 14, TICKS_ATURDIDO = 90, ESPERA_AGUANTE = 60;
    private static final float DANO_AGUANTE_PARRY = 16;

    /** Ticks desde que empezó la acción actual (en ambos lados). */
    private int tiempo;
    private int ultimoGolpe;
    /** Pausa breve tras un golpe ligero. */
    private int frenado;
    /** Solo cliente: sacudida visual de cada golpe recibido. */
    public final AnimationState sacudida = new AnimationState();

    protected EnemigoAbismo(EntityType<? extends EnemigoAbismo> tipo, Level nivel) { super(tipo, nivel); }

    protected abstract float aguanteMaximo();
    /** Tick en el que golpea el ataque; antes de él se muestra el aviso. */
    public abstract int ticksAviso(Accion ataque);
    protected abstract int ticksAtaque(Accion ataque);
    protected abstract void tickAtaque(Accion ataque, int t);
    /** El cliente la usa para arrancar la animación correspondiente. */
    protected void alCambiarAccion(Accion accion) {}

    /** Daño del remate. Los jefes podrán devolver solo una parte de su vida. */
    public float danoRemate() { return getMaxHealth() * 2; }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ACCION, (byte) 0);
        datos.define(AGUANTE, 1F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> clave) {
        super.onSyncedDataUpdated(clave);
        if (ACCION.equals(clave) && level().isClientSide) {
            tiempo = 0;
            alCambiarAccion(accion());
        }
    }

    public Accion accion() { return ACCIONES[Math.floorMod(entityData.get(ACCION), ACCIONES.length)]; }
    public int tiempoAccion() { return tiempo; }
    /** De 0 (a punto de caer) a 1 (entero). */
    public float aguante() { return entityData.get(AGUANTE); }
    public boolean estaAtacando() { return accion() == Accion.ATAQUE || accion() == Accion.ATAQUE_IMPARABLE; }
    public boolean atacaImparable() { return accion() == Accion.ATAQUE_IMPARABLE; }
    public boolean sePuedeRematar() { return isAlive() && accion() == Accion.ATURDIDO; }

    public void iniciar(Accion accion) {
        tiempo = 0;
        entityData.set(ACCION, (byte) accion.ordinal());
        if (accion != Accion.NINGUNA) getNavigation().stop();
    }

    @Override
    protected boolean isImmobile() { return super.isImmobile() || frenado > 0 || accion() != Accion.NINGUNA; }

    @Override
    public void aiStep() {
        super.aiStep();
        Accion a = accion();
        tiempo++;
        if (level().isClientSide || !isAlive()) return;
        if (frenado > 0) frenado--;
        switch (a) {
            case ATAQUE, ATAQUE_IMPARABLE -> {
                if (tiempo <= ticksAviso(a) - 3 && getTarget() != null) mirar(getTarget(), 25);
                tickAtaque(a, tiempo);
                if (accion() == a && tiempo >= ticksAtaque(a)) iniciar(Accion.NINGUNA);
            }
            case TAMBALEO -> { if (tiempo >= TICKS_TAMBALEO) iniciar(Accion.NINGUNA); }
            case ATURDIDO -> {
                if (tiempo >= TICKS_ATURDIDO) {
                    entityData.set(AGUANTE, 1F);
                    iniciar(Accion.NINGUNA);
                }
            }
            default -> {}
        }
        if (accion() != Accion.ATURDIDO && accion() != Accion.REMATADO && aguante() < 1
                && tickCount - ultimoGolpe > ESPERA_AGUANTE) {
            entityData.set(AGUANTE, Math.min(1, aguante() + 0.02F));
        }
    }

    protected void mirar(LivingEntity o, float maximo) {
        float giro = (float) (Mth.atan2(o.getZ() - getZ(), o.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(Mth.approachDegrees(getYRot(), giro, maximo));
        yBodyRot = yHeadRot = getYRot();
    }

    /** @param fuerte los golpes fuertes interrumpen, salvo durante un ataque imparable */
    public void perderAguante(float cantidad, boolean fuerte) {
        ultimoGolpe = tickCount;
        if (accion() == Accion.ATURDIDO || accion() == Accion.REMATADO) return;
        float queda = aguante() - cantidad / aguanteMaximo();
        entityData.set(AGUANTE, Math.max(0, queda));
        if (queda <= 0.001F) {
            iniciar(Accion.ATURDIDO);
            playSound(SoundEvents.SHIELD_BREAK, 1, 0.6F);
        } else if (fuerte && !atacaImparable()) {
            iniciar(Accion.TAMBALEO);
        } else if (!estaAtacando()) {
            frenado = 7;
        }
    }

    public void sufrirParry(Player j) {
        if (accion() == Accion.REMATADO) return;
        iniciar(Accion.TAMBALEO);
        perderAguante(DANO_AGUANTE_PARRY, true);
        knockback(0.4, j.getX() - getX(), j.getZ() - getZ());
    }

    public void iniciarRemate(Player j) {
        iniciar(Accion.REMATADO);
        mirar(j, 180);
    }

    public void soltarRemate() {
        if (isAlive() && accion() == Accion.REMATADO) {
            entityData.set(AGUANTE, 1F);
            iniciar(Accion.NINGUNA);
        }
    }
}
