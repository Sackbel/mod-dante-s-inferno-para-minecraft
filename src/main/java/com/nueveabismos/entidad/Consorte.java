package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** ALTO: destripa. Hecho de viento y de trozos de otros. Va siempre hacia alguien con los brazos abiertos, y no sabe para qué los abre. */
public class Consorte extends Inseparable {
    private static final int[] DOBLE = {17, 30};
    private static final int ARRANCA = 26, LLEGA = 44;
    private int proximaCarga = 90;
    private boolean arrollado;

    public Consorte(EntityType<? extends Consorte> tipo, Level nivel) { super(tipo, nivel); }

    @Override public int almas() { return 0; }

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 22; case ATAQUE_DOBLE -> DOBLE[0]; case CARGA -> ARRANCA; default -> 32; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 42; case ATAQUE_DOBLE -> 50; case CARGA -> 66; default -> 58; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && proximaCarga > 0) proximaCarga--;
    }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.5 && distancia < 11 && proximaCarga <= 0 && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximaCarga = Math.round(170 * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.3) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                golpear(3.4F, 130, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, t == DOBLE[0] ? 0.9F : 0.7F);
                golpear(3.3F, 110, 0.7F);
                avanzar(0.3);
            }
            case CARGA -> {
                if (t == 1) arrollado = false;
                if (t == 4) playSound(SoundEvents.PHANTOM_AMBIENT, 1.4F, 0.4F);
                if (t == ARRANCA) playSound(SoundEvents.PHANTOM_SWOOP, 1.6F, 0.5F);
                if (t < ARRANCA || t > LLEGA) return;
                avanzar(0.66);
                if (!arrollado) arrollado = golpear(1.9F, 160, 1.3F);
            }
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                // el abrazo: aprieta con todo lo que tiene
                playSound(SoundEvents.SKELETON_HURT, 1.6F, 0.5F);
                golpear(3.6F, 140, 1.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PHANTOM_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SKELETON_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
