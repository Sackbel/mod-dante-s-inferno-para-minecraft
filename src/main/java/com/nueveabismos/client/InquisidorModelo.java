package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Inquisidor;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Anda sin prisa, arrastrando el hierro. Junto a la llama se le prenden los cirios y todo él se vence, como lo que es. */
final class InquisidorModelo extends OlvidadoModelo<Inquisidor> {
    /** El hierro de punta en 1.1 s (tick 22). */
    private static final AnimationDefinition MARCAR = animar(2.1F, false,
            "torso", "0.5 -10 30 0 | 0.97 -14 40 0 | 1.1 24 -26 0 | 1.5 22 -30 0", "cabeza", "0.97 6 -32 0 | 1.1 -14 20 0 | 1.5 -12 24 0",
            "brazoD", "0.5 20 0 30 | 0.97 34 0 36 | 1.1 -70 0 -10 | 1.5 -64 0 -12", "codoD", "0.5 -50 0 0 | 0.97 -64 0 0 | 1.1 40 0 0 | 1.5 36 0 0", "hierro", "0.5 -70 0 0 | 0.97 -90 0 0 | 1.1 -86 0 0 | 1.5 -84 0 0",
            "brazoI", "0.97 -50 0 -10 | 1.1 24 0 -24 | 1.5 20 0 -22", "musloD", "0.97 10 0 0 | 1.1 -28 0 0 | 1.5 -26 0 0", "piernaD", "1.1 24 0 0 | 1.5 22 0 0", "musloI", "1.1 18 0 0 | 1.5 16 0 0");
    /** Ida en 0.95 s (tick 19) y vuelta en 1.7 s (tick 34). */
    private static final AnimationDefinition BARRER = animar(2.7F, false,
            "torso", "0.4 -6 36 0 | 0.83 -8 48 0 | 0.95 16 -34 0 | 1.3 8 -46 0 | 1.58 2 -52 0 | 1.7 16 36 0 | 2.1 14 42 0", "cabeza", "0.83 4 -36 0 | 0.95 -8 26 0 | 1.58 0 42 0 | 1.7 -8 -28 0 | 2.1 -8 -32 0",
            "brazoD", "0.4 -50 0 50 | 0.83 -60 0 66 | 0.95 -56 0 -18 | 1.3 -50 0 -34 | 1.58 -60 0 -46 | 1.7 -56 0 44 | 2.1 -46 0 54", "codoD", "0.83 -20 0 0 | 0.95 34 0 0 | 1.58 0 0 0 | 1.7 40 0 0 | 2.1 36 0 0", "hierro", "0.4 -40 0 0 | 2.1 -40 0 0",
            "brazoI", "0.95 14 0 -26 | 1.7 -16 0 -14 | 2.1 -12 0 -12", "musloD", "0.95 -22 0 0 | 1.7 8 0 0", "musloI", "0.95 14 0 0 | 1.7 -22 0 0 | 2.1 -20 0 0");
    /** Sacude la mano derretida en 1.1 s (tick 22): lo que se suelta vuela. */
    private static final AnimationDefinition SALPICAR = animar(2.2F, false,
            "torso", "0.5 -8 -30 0 | 0.97 -14 -40 0 | 1.1 16 22 0 | 1.5 14 26 0", "cabeza", "0.97 -6 32 0 | 1.1 0 -16 0 | 1.5 0 -20 0",
            "brazoI", "0.5 -60 0 -50 | 0.97 -100 0 -66 | 1.1 -70 0 26 | 1.5 -50 0 30", "codoI", "0.97 -40 0 0 | 1.1 46 0 0 | 1.5 42 0 0", "manoI", "0.97 -40 0 0 | 1.1 40 0 0 | 1.5 34 0 0", "brazoD", "1.1 20 0 20 | 1.5 18 0 18", "musloI", "1.1 -22 0 0 | 1.5 -20 0 0");
    /** Con las dos manos, el hierro contra el suelo en 1.8 s (tick 36). */
    private static final AnimationDefinition SELLAR = animar(3.2F, false,
            "torso", "0.7 -12 0 0 | 1.62 -22 0 0 | 1.8 38 0 0 | 2.5 34 0 0", "cabeza", "0.7 -10 0 0 | 1.62 -24 0 0 | 1.8 -10 0 0 | 2.5 -8 0 0",
            "brazoD", "0.7 -120 0 -8 | 1.62 -150 0 -12 | 1.8 -40 0 -14 | 2.5 -38 0 -14", "brazoI", "0.7 -120 0 8 | 1.62 -150 0 12 | 1.8 -46 0 20 | 2.5 -44 0 20", "codoD", "1.62 -10 0 0 | 1.8 30 0 0 | 2.5 28 0 0", "codoI", "1.62 -10 0 0 | 1.8 30 0 0 | 2.5 28 0 0",
            "musloD", "1.62 6 0 4 | 1.8 -44 0 8 | 2.5 -40 0 8", "piernaD", "1.8 50 0 0 | 2.5 46 0 0", "musloI", "1.8 -12 0 -6 | 2.5 -12 0 -6", "piernaI", "1.8 46 0 0 | 2.5 42 0 0");
    /** Recoge lo que le chorrea del pecho y lo vuelca entero en 1.6 s (tick 32). */
    private static final AnimationDefinition VOLCAR = animar(2.9F, false,
            "torso", "0.5 20 0 0 | 1 24 6 0 | 1.46 -26 0 0 | 1.6 32 0 0 | 2.2 28 0 0", "cabeza", "0.5 24 0 0 | 1 26 0 0 | 1.46 -26 0 0 | 1.6 -6 0 0 | 2.2 -4 0 0",
            "brazoD", "0.5 -20 0 -26 | 1 -26 0 -30 | 1.46 -150 0 20 | 1.6 -66 0 8 | 2.2 -56 0 10", "brazoI", "0.5 -20 0 26 | 1 -26 0 30 | 1.46 -150 0 -20 | 1.6 -66 0 -8 | 2.2 -56 0 -10", "codoD", "0.5 -40 0 0 | 1 -46 0 0 | 1.46 0 0 0 | 1.6 40 0 0 | 2.2 36 0 0", "codoI", "0.5 -40 0 0 | 1 -46 0 0 | 1.46 0 0 0 | 1.6 40 0 0 | 2.2 36 0 0", "hierro", "0.5 -60 0 0 | 2.2 -60 0 0",
            "musloD", "1.6 -26 0 0 | 2.2 -24 0 0", "piernaD", "1.6 24 0 0 | 2.2 22 0 0", "musloI", "1.6 14 0 0 | 2.2 12 0 0");
    /** Se le viene la cara abajo, se la recoloca y grita en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.4 26 0 0 | 1.15 34 0 0 | 1.3 -24 0 0 | 1.9 -20 0 0", "cabeza", "0.4 34 0 14 | 0.7 30 20 -10 | 1 38 -16 10 | 1.15 40 0 0 | 1.3 -32 0 0 | 1.9 -28 0 0",
            "brazoD", "0.4 -96 0 -16 | 1.15 -100 0 -20 | 1.3 -40 0 70 | 1.9 -38 0 64", "brazoI", "0.4 -96 0 16 | 1.15 -100 0 20 | 1.3 -40 0 -70 | 1.9 -38 0 -64", "codoD", "0.4 -50 0 0 | 1.15 -56 0 0 | 1.3 30 0 0 | 1.9 28 0 0", "codoI", "0.4 -50 0 0 | 1.15 -56 0 0 | 1.3 30 0 0 | 1.9 28 0 0");

    private final ModelPart fuegos, fuegosC, luz, ascua, torso, cabeza;

    InquisidorModelo(ResourceManager recursos) {
        super("inquisidor", recursos);
        postura("torso", 8, 0, 0);
        postura("cabeza", 2, 0, 5);
        postura("brazoD", -26, 0, 14);
        postura("codoD", -40, 0, 0);
        postura("hierro", 62, 0, 0);
        postura("brazoI", -12, 0, -16);
        postura("codoI", -34, 0, 0);
        postura("musloD", -6, 0, 3);
        postura("piernaD", 9, 0, 0);
        postura("pieD", -3, 0, 0);
        postura("musloI", 3, 0, -3);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -9, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -7 : 9, 0, 0);
        postura("faldon7", 0, 0, 8);
        postura("faldon8", 0, 0, -8);
        hondo = 3.4F;
        escala = 1.16F;
        fuegos = hueso("fuegos");
        fuegosC = hueso("fuegosC");
        luz = hueso("luz");
        ascua = hueso("ascua");
        torso = hueso("torso");
        cabeza = hueso("cabeza");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MARCAR;
            case ATAQUE_DOBLE -> BARRER;
            case ATAQUE_LARGO -> SALPICAR;
            case ATAQUE_IMPARABLE -> SELLAR;
            case CONJURAR -> VOLCAR;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Inquisidor e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.65F, edad, giroCabeza * 0.7F, inclinacion);
        boolean blando = e.blando() && e.isAlive();
        fuegos.visible = fuegosC.visible = blando;
        if (blando) {
            // cada mecha baila, y él se dobla bajo el calor
            fuegos.yScale = 1 + Mth.sin(edad * 0.6F) * 0.03F;
            fuegosC.yScale = 1 + Mth.sin(edad * 0.7F + 2) * 0.12F;
            cabeza.zRot += Mth.sin(edad * 0.12F) * 0.12F + 0.12F;
            torso.zRot += Mth.sin(edad * 0.09F) * 0.05F;
            torso.yScale = 0.97F + Mth.sin(edad * 0.12F) * 0.015F;
        }
        if (e.isAlive()) luz.xScale = luz.yScale = blando ? 1.35F + Mth.sin(edad * 0.4F) * 0.12F : 0.7F + Mth.sin(edad * 0.08F) * 0.06F;
        // el hierro se pone al rojo antes de cada golpe
        ascua.yScale = e.estaAtacando() ? 1.8F : 1;
    }
}
