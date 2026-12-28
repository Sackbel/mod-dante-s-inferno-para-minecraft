package com.nueveabismos.entidad;

import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Lo común a los dos que forman el jefe del segundo círculo: comparten la vida y el viento los protege, así que apenas sienten los
 * golpes hasta que los hermanos se lo quitan. Cómo, depende de la fase y lo lleva {@code circulo/ReinaSegundo}.
 */
public abstract class Inseparable extends JefeVarios {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Inseparable.class, EntityDataSerializers.INT);
    /** Parte del daño que les entra a través del viento. */
    public static final float DANO_CERRADO = 0.12F;
    public static final int TICKS_DESLIZAR = 46;

    private Vec3 destino;

    protected Inseparable(EntityType<? extends Inseparable> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1650)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, 0);
    }

    @Override protected float aguanteMaximo() { return 200; }
    @Override public float danoRemate() { return getMaxHealth() * 0.06F; }

    // --- El viento que los guarda ---------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    public void cerrar() { entityData.set(ABIERTO, 0); }
    @Override public boolean cubierto(Player j) { return !abierto(); }

    /** Se le va el viento de golpe. */
    public void vencerGuardia(int ticks) {
        iniciar(Accion.TAMBALEO);
        abrir(ticks);
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!abierto()) playSound(SoundEvents.PHANTOM_FLAP, 0.9F, 1.5F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) { return super.hurt(fuente, !abierto() && fuente.getEntity() instanceof Player ? dano * DANO_CERRADO : dano); }

    @Override public void perderAguante(float cantidad, boolean fuerte) { if (abierto()) super.perderAguante(cantidad, fuerte); }

    @Override
    public void vencer(ServerPlayer j) {
        abrir(20);
        super.vencer(j);
    }

    @Override
    public void cambiarDeFase() {
        cerrar();
        super.cambiarDeFase();
    }

    /** Para el cuerpo que sale a mitad de la pelea. */
    public void igualar(Inseparable otro) {
        copiar(otro);
        ponerFase(otro.fase());
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
    }

    // --- Llevado por el viento ------------------------------------------------------------------------

    /** Se va de un soplo a ese sitio. Mientras, ni pega ni se le para. */
    public boolean deslizar(Vec3 donde) {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        destino = donde;
        iniciar(Accion.DISPUTAR);
        playSound(SoundEvents.ELYTRA_FLYING, 0.5F, 1.6F);
        return true;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.DISPUTAR) return;
        if (destino == null) {
            if (t > TICKS_DESLIZAR) iniciar(Accion.NINGUNA);
            return;
        }
        Vec3 v = destino.subtract(position()).multiply(1, 0, 1);
        if (t >= TICKS_DESLIZAR || v.length() < 0.8) {
            destino = null;
            setDeltaMovement(0, getDeltaMovement().y, 0);
            iniciar(Accion.NINGUNA);
            return;
        }
        // coge vuelo antes de salir
        v = v.normalize().scale(Math.min(0.62, 0.05 * t));
        setDeltaMovement(v.x, getDeltaMovement().y, v.z);
        setYRot(com.nueveabismos.combate.Efecto.hacia(position(), destino));
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a != Accion.DISPUTAR) destino = null;
    }

    // --- Ataques --------------------------------------------------------------------------------------

    /** Con la carga ya anunciada no se vuelven. */
    @Override
    protected void mirar(LivingEntity o, float maximo) { if (accion() != Accion.CARGA || tiempoAccion() <= 1) super.mirar(o, maximo); }

    @Override protected SoundEvent rugido() { return SoundEvents.GHAST_SCREAM; }
}
