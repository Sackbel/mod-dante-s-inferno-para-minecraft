package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Un jefe que son varios cuerpos con una sola vida: uno es el de verdad y los demás lo copian. */
public abstract class JefeVarios extends Jefe {
    private static final EntityDataAccessor<Boolean> COPIA = SynchedEntityData.defineId(JefeVarios.class, EntityDataSerializers.BOOLEAN);
    private JefeVarios original;

    protected JefeVarios(EntityType<? extends JefeVarios> tipo, Level nivel) { super(tipo, nivel); }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(COPIA, false);
    }

    public boolean esCopia() { return entityData.get(COPIA); }
    @Override public boolean enBarra() { return !esCopia(); }
    @Override public int almas() { return esCopia() ? 0 : super.almas(); }

    /** Lo que le hagan a este cuerpo lo sufre el de verdad. */
    public void copiar(JefeVarios de) {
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

    /** Solo para una escena: ni pelea, ni cuenta, ni se le puede herir. */
    public void figurar() {
        entityData.set(COPIA, true);
        setNoAi(true);
        setInvulnerable(true);
    }

    /** La vida es una sola: a quien hay que curar es al de verdad. */
    protected void curar(float vida) { (original != null ? original : this).heal(vida); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || original == null) return;
        if (!original.isAlive() || original.isRemoved()) {
            boolean vencido = !original.isRemoved() || original.getRemovalReason() == RemovalReason.KILLED;
            original = null;
            quedarSolo(vencido);
        } else if (getHealth() != original.getHealth()) setHealth(original.getHealth());
    }

    /** Ha caído el de verdad ({@code vencido}) o se lo han llevado. */
    protected void quedarSolo(boolean vencido) { desvanecer(); }

    public void desvanecer() {
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1);
        playSound(SoundEvents.GLASS_BREAK, 1, 0.5F);
        discard();
    }
}
