package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Élite: se azota, y si nadie se lo impide reparte después su dolor: quien lo hiere de cara se lleva parte del golpe. Por la espalda no se entera,
 * así que le toca pegar al hermano al que no está mirando. Un golpe fuerte o la campanada le cortan la penitencia.
 */
public class Penitente extends EnemigoAbismo {
    public static final int[] LATIGAZOS = {16, 32, 48};
    public static final int DURA = 200;
    public static final float DEVUELVE = 0.3F, TOPE = 4;
    private static final float DE_CARA = 85;
    private static final int FIN_PENITENCIA = 58, AZOTE = 20, REMOLINO = 32, ESPERA = 190, ESPERA_CORTADO = 130;
    private static final int[] DOS = {16, 31};
    private static final EntityDataAccessor<Boolean> MORTIFICADO = SynchedEntityData.defineId(Penitente.class, EntityDataSerializers.BOOLEAN);

    private int proximo = 70, queda;

    public Penitente(EntityType<? extends Penitente> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 82)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(MORTIFICADO, false);
    }

    public boolean mortificado() { return entityData.get(MORTIFICADO); }
    public boolean azotandose() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return 46; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? AZOTE : a == Accion.ATAQUE_DOBLE ? DOS[0] : REMOLINO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 38 : a == Accion.ATAQUE_DOBLE ? 48 : 58; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }

    /** El azote llega más lejos que una mano. */
    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.4) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.CHAIN_HIT, 1.2F, 0.6F);
        if (a == Accion.ATAQUE_IMPARABLE && t < REMOLINO && t % 8 == 0) playSound(SoundEvents.CHAIN_STEP, 1.4F, 0.6F + t * 0.02F);
        for (int g : golpes(a)) {
            if (t == g - 2 && a != Accion.ATAQUE_IMPARABLE) avanzar(0.25);
            if (t != g) continue;
            chasquido();
            if (a == Accion.ATAQUE_IMPARABLE) {
                golpear(3.9F, 360, 1.5F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.MAZAZO, position(), 0, 3.9F, 360);
            } else golpear(3.3F, 90, a == Accion.ATAQUE ? 1.2F : 0.8F);
        }
    }

    private void chasquido() {
        playSound(SoundEvents.CHAIN_BREAK, 1.4F, 0.7F);
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
    }

    // --- La penitencia -------------------------------------------------------------------------

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (getTarget() != null) mirar(getTarget(), 8);
        for (int g : LATIGAZOS) if (t == g) {
            chasquido();
            playSound(SoundEvents.PILLAGER_HURT, 1, 0.5F);
            Efecto.sobre(this, Efecto.Clase.CHOQUE, getYRot() + 180, 0.8F, 0);
        }
        if (t == LATIGAZOS[2] + 2) mortificar();
        if (t >= FIN_PENITENCIA) iniciar(Accion.NINGUNA);
    }

    public void mortificar() {
        queda = DURA;
        entityData.set(MORTIFICADO, true);
        playSound(SoundEvents.RAVAGER_ROAR, 0.7F, 1.4F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.LUZ, position().add(0, 1.6, 0), 10);
    }

    private void aliviar() {
        queda = 0;
        if (mortificado()) entityData.set(MORTIFICADO, false);
    }

    @Override
    public void iniciar(Accion a) {
        boolean seAzotaba = azotandose();
        super.iniciar(a);
        if (a == Accion.ATURDIDO || a == Accion.REMATADO || a == Accion.RENDIDO) aliviar();
        if (!seAzotaba || a == Accion.CONJURAR) return;
        proximo = Math.round((a == Accion.NINGUNA ? DURA + ESPERA : ESPERA_CORTADO) * dificultad().espera);
        if (a != Accion.NINGUNA) playSound(SoundEvents.CHAIN_FALL, 1.6F, 0.7F);
    }

    @Override
    public void frenarConCampana(int ticks) {
        super.frenarConCampana(ticks);
        if (azotandose()) iniciar(Accion.TAMBALEO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (queda > 0 && --queda == 0) aliviar();
        if (proximo > 0) proximo--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && tickCount % 5 == 0) iniciar(Accion.CONJURAR);
    }

    /** Vale en los dos lados: así se ve que por ahí le toca al otro. */
    @Override
    public boolean cubierto(Player j) { return mortificado() && !indefenso() && Math.abs(Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot)) < DE_CARA; }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.THORNS_HIT, 1, 0.7F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. Nunca mata: el dolor no llega a tanto. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean cara = fuente.getEntity() instanceof Player j && cubierto(j);
        float antes = getHealth();
        if (!super.hurt(fuente, dano)) return false;
        if (cara && fuente.getEntity() instanceof LivingEntity j) {
            float vuelve = Math.min(Math.min(TOPE, (antes - getHealth()) * DEVUELVE), j.getHealth() - 1);
            if (vuelve > 0.2F) {
                Efecto.sobre(j, Efecto.Clase.CHOQUE, j.getYRot() + 180, 0.7F, 0);
                // ni lo protege del golpe siguiente ni lo gasta
                int margen = j.invulnerableTime;
                j.invulnerableTime = 0;
                j.hurt(damageSources().generic(), vuelve);
                j.invulnerableTime = margen;
            }
        }
        return true;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
