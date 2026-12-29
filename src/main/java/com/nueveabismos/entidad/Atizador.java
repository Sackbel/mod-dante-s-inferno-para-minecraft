package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Élite: marca el compás en el tambor que lleva por vientre. Cada redoble enfurece a los Furiosos y azuza a los demás. Un golpe fuerte, una flecha explosiva
 * o la campanada le hacen perder el ritmo, y entonces se les pasa la ira a todos los que lo oían.
 */
public class Atizador extends EnemigoAbismo {
    public static final int[] REDOBLES = {18, 36, 54};
    public static final float OYEN = 14;
    private static final int FIN_REDOBLE = 66, PORRAZO = 19, TEMBLOR = 30, ESPERA = 220, ESPERA_CORTADO = 160;
    private static final int[] DOS = {15, 28};

    private int proximo = 70;

    public Atizador(EntityType<? extends Atizador> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    public boolean redoblando() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return 44; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? PORRAZO : a == Accion.ATAQUE_DOBLE ? DOS[0] : TEMBLOR; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 36 : a == Accion.ATAQUE_DOBLE ? 46 : 56; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.SALPICADURA; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.8) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    /** A punto de redoblar se queda detrás de los suyos. */
    @Override protected double[] corro(boolean delante) { return proximo < 50 && !oyentes().isEmpty() ? DETRAS : super.corro(delante); }
    private static final double[] DETRAS = {6.5, 9};

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.DROWNED_AMBIENT, 1.2F, 0.45F);
        for (int g : golpes(a)) {
            if (t == g - 2 && a != Accion.ATAQUE_IMPARABLE) avanzar(0.3);
            if (t != g) continue;
            tambor(a == Accion.ATAQUE_IMPARABLE ? 0.5F : 0.9F);
            if (a == Accion.ATAQUE_IMPARABLE) {
                golpear(3.6F, 360, 1.5F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.MAZAZO, position(), 0, 3.6F, 360);
                Efecto.sobre(this, Efecto.Clase.REDOBLE, 4);
            } else golpear(2.7F, 110, a == Accion.ATAQUE ? 1.2F : 0.8F);
        }
    }

    // --- El tambor -----------------------------------------------------------------------------

    private void tambor(float tono) {
        playSound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 3, tono);
        playSound(SoundEvents.WARDEN_HEARTBEAT, 2, tono);
    }

    private List<EnemigoAbismo> oyentes() {
        return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(OYEN), e -> e != this && e.isAlive() && !(e instanceof Atizador) && e.distanceTo(this) < OYEN);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (getTarget() != null) mirar(getTarget(), 8);
        for (int i = 0; i < REDOBLES.length; i++) if (t == REDOBLES[i]) {
            tambor(0.6F + 0.15F * i);
            Efecto.sobre(this, Efecto.Clase.REDOBLE, OYEN);
            for (EnemigoAbismo e : oyentes()) if (e instanceof Furioso f) f.enfurecer(1); else e.azuzar();
        }
        if (t >= FIN_REDOBLE) iniciar(Accion.NINGUNA);
    }

    @Override
    public void iniciar(Accion a) {
        boolean tocaba = redoblando();
        super.iniciar(a);
        if (!tocaba || a == Accion.CONJURAR) return;
        proximo = Math.round((a == Accion.NINGUNA ? ESPERA : ESPERA_CORTADO) * dificultad().espera);
        if (a == Accion.NINGUNA) return;
        playSound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
        for (EnemigoAbismo e : oyentes()) if (e instanceof Furioso f) f.enfriar();
    }

    /** Una campana encima de su compás se lo rompe. */
    @Override
    public void frenarConCampana(int ticks) {
        super.frenarConCampana(ticks);
        if (redoblando()) iniciar(Accion.TAMBALEO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (proximo > 0) proximo--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && tickCount % 5 == 0) {
            if (oyentes().isEmpty()) proximo = 40;
            else iniciar(Accion.CONJURAR);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.DROWNED_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DROWNED_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DROWNED_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
