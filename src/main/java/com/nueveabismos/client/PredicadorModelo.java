package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Predicador;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Anda como en procesión, con las manos sobre el libro. Al predicar abre los brazos y se le enciende el pecho. */
final class PredicadorModelo extends OlvidadoModelo<Predicador> {
    /** Arranca el libro del atril y lo estampa en 0.85 s (tick 17). */
    private static final AnimationDefinition LIBRAZO = animar(1.6F, false,
            "torso", "0.35 -14 26 0 | 0.74 -20 34 0 | 0.85 30 -24 0 | 1.15 28 -28 0", "cabeza", "0.74 10 -28 0 | 0.85 -16 18 0 | 1.15 -14 20 0", "atril", "0.74 -20 0 0 | 0.85 26 0 0 | 1.15 20 0 0",
            "brazoD", "0.35 -90 0 24 | 0.74 -120 0 30 | 0.85 -30 0 -20 | 1.15 -24 0 -22", "codoD", "0.74 -20 0 0 | 0.85 36 0 0 | 1.15 32 0 0", "brazoI", "0.74 20 0 -20 | 0.85 40 0 -26 | 1.15 36 0 -24",
            "musloD", "0.74 10 0 0 | 0.85 -26 0 0 | 1.15 -24 0 0", "piernaD", "0.85 22 0 0 | 1.15 20 0 0", "musloI", "0.85 16 0 0 | 1.15 14 0 0");
    /** Señala con el brazo entero en 1.2 s (tick 24): por ahí corre el humo. */
    private static final AnimationDefinition ENSALMO = animar(2.2F, false,
            "torso", "0.5 -10 -20 0 | 1.06 -16 -26 0 | 1.2 18 14 0 | 1.6 16 16 0", "cabeza", "0.5 -12 14 0 | 1.06 -18 18 0 | 1.2 8 -10 0 | 1.6 6 -12 0",
            "brazoI", "0.5 -110 0 -16 | 1.06 -140 0 -20 | 1.2 -40 0 12 | 1.6 -36 0 12", "codoI", "0.5 10 0 0 | 1.06 -20 0 0 | 1.2 50 0 0 | 1.6 48 0 0", "brazoD", "1.06 10 0 24 | 1.2 40 0 30 | 1.6 36 0 28", "codoD", "1.2 20 0 0 | 1.6 18 0 0",
            "musloI", "1.06 8 0 0 | 1.2 -24 0 0 | 1.6 -22 0 0", "piernaI", "1.2 20 0 0 | 1.6 18 0 0", "musloD", "1.2 16 0 0 | 1.6 14 0 0");
    /** Tres versículos, en 1.2, 2.2 y 3.2 s (ticks 24, 44 y 64): alza los brazos y los abre en cada uno. */
    private static final AnimationDefinition SERMON = animar(3.7F, false,
            "torso", "0.5 -8 0 0 | 1.05 4 0 0 | 1.2 -16 0 0 | 1.7 -4 6 0 | 2.05 6 4 0 | 2.2 -18 0 0 | 2.7 -4 -6 0 | 3.05 8 -4 0 | 3.2 -24 0 0 | 3.5 -18 0 0", "cabeza", "1.05 16 0 0 | 1.2 -22 0 0 | 2.05 18 -10 0 | 2.2 -24 0 0 | 3.05 20 10 0 | 3.2 -30 0 0 | 3.5 -26 0 0",
            "brazoD", "0.5 -30 0 10 | 1.05 -20 0 -6 | 1.2 -84 0 44 | 1.7 -50 0 26 | 2.05 -30 0 0 | 2.2 -96 0 52 | 2.7 -60 0 30 | 3.05 -30 0 -4 | 3.2 -116 0 60 | 3.5 -108 0 56", "brazoI", "0.5 -30 0 -10 | 1.05 -20 0 6 | 1.2 -84 0 -44 | 1.7 -50 0 -26 | 2.05 -30 0 0 | 2.2 -96 0 -52 | 2.7 -60 0 -30 | 3.05 -30 0 4 | 3.2 -116 0 -60 | 3.5 -108 0 -56",
            "codoD", "1.05 -10 0 0 | 1.2 34 0 0 | 2.05 0 0 0 | 2.2 38 0 0 | 3.05 0 0 0 | 3.2 44 0 0 | 3.5 40 0 0", "codoI", "1.05 -10 0 0 | 1.2 34 0 0 | 2.05 0 0 0 | 2.2 38 0 0 | 3.05 0 0 0 | 3.2 44 0 0 | 3.5 40 0 0");

    private final ModelPart luz, tornavoz;

    PredicadorModelo(ResourceManager recursos) {
        super("predicador", recursos);
        postura("torso", 8, 0, 0);
        postura("cabeza", -4, 0, 3);
        postura("brazoD", -38, 0, 8);
        postura("codoD", -46, 0, -10);
        postura("brazoI", -38, 0, -8);
        postura("codoI", -46, 0, 10);
        postura("musloD", -4, 0, 2);
        postura("piernaD", 8, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 2, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -8, 0, 0);
        luz = hueso("luz");
        tornavoz = hueso("tornavoz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> LIBRAZO;
            case ATAQUE_LARGO -> ENSALMO;
            case CONJURAR -> SERMON;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Predicador e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza, inclinacion);
        tornavoz.zRot += Mth.sin(paso * 0.66F) * 0.05F * fuerzaPaso;
        if (!e.isAlive()) return;
        float t = e.tiempoAccion() + edad - e.tickCount, voz = 0;
        if (e.predicando()) for (int v : Predicador.VERSICULOS) if (t >= v) voz = Math.max(0, 1 - (t - v) / 14);
        luz.xScale = luz.yScale = (e.predicando() ? 1.15F + Mth.sin(edad * 0.7F) * 0.08F : 0.75F + Mth.sin(edad * 0.1F) * 0.05F) + voz * 0.7F;
        luz.zScale = 1 + voz * 2;
    }
}
