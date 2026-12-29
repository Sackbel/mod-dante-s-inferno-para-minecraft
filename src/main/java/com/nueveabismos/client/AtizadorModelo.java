package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Atizador;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Anda al compás, echado hacia atrás por el peso del vientre. El pellejo del tambor cede en cada golpe. */
final class AtizadorModelo extends OlvidadoModelo<Atizador> {
    /** Un porrazo de arriba abajo en 0.95 s (tick 19). */
    private static final AnimationDefinition PORRAZO = animar(1.8F, false,
            "torso", "0.4 -12 22 0 | 0.84 -18 32 0 | 0.95 24 -22 0 | 1.3 22 -24 0", "cabeza", "0.84 6 -24 0 | 0.95 -14 14 0 | 1.3 -12 16 0",
            "brazoD", "0.4 -120 0 20 | 0.84 -158 0 28 | 0.95 -46 0 -10 | 1.3 -40 0 -12", "codoD", "0.4 -40 0 0 | 0.84 -60 0 0 | 0.95 20 0 0 | 1.3 18 0 0", "baquetaD", "0.84 -30 0 0 | 0.95 20 0 0 | 1.3 16 0 0",
            "brazoI", "0.84 -16 0 -20 | 0.95 30 0 -30 | 1.3 26 0 -28", "musloD", "0.84 10 0 0 | 0.95 -28 0 0 | 1.3 -26 0 0", "piernaD", "0.95 24 0 0 | 1.3 22 0 0", "musloI", "0.95 18 0 0 | 1.3 16 0 0");
    /** Una baqueta tras otra, de fuera adentro: 0.75 s (tick 15) y 1.4 s (tick 28). */
    private static final AnimationDefinition RIPIO = animar(2.3F, false,
            "torso", "0.3 0 30 0 | 0.65 0 38 0 | 0.75 12 -30 0 | 1 8 -38 0 | 1.3 4 -44 0 | 1.4 12 34 0 | 1.7 12 38 0", "cabeza", "0.65 0 -28 0 | 0.75 -8 24 0 | 1.3 0 34 0 | 1.4 -8 -28 0 | 1.7 -8 -30 0",
            "brazoD", "0.3 -50 0 56 | 0.65 -56 0 72 | 0.75 -70 0 -16 | 1 -60 0 -24 | 1.4 -10 0 24 | 1.7 -8 0 22", "codoD", "0.65 -20 0 0 | 0.75 30 0 0 | 1 26 0 0", "brazoI", "0.75 -10 0 -24 | 1 -50 0 -56 | 1.3 -56 0 -72 | 1.4 -70 0 16 | 1.7 -60 0 24", "codoI", "1.3 -10 0 0 | 1.4 40 0 0 | 1.7 34 0 0",
            "musloD", "0.75 -22 0 0 | 1.4 12 0 0", "musloI", "0.75 14 0 0 | 1.4 -22 0 0 | 1.7 -20 0 0");
    /** Las dos baquetas a la vez contra el suelo en 1.5 s (tick 30). */
    private static final AnimationDefinition TEMBLOR = animar(2.8F, false,
            "torso", "0.5 -12 0 0 | 1.36 -28 0 0 | 1.5 46 0 0 | 2.1 40 0 0", "cabeza", "1.36 18 0 0 | 1.5 -30 0 0 | 2.1 -26 0 0",
            "brazoD", "0.5 -130 0 10 | 1.36 -178 0 -6 | 1.5 -50 0 -6 | 2.1 -44 0 -6", "brazoI", "0.5 -130 0 -10 | 1.36 -178 0 6 | 1.5 -50 0 6 | 2.1 -44 0 6", "codoD", "0.5 -40 0 0 | 1.36 -56 0 0 | 1.5 26 0 0 | 2.1 22 0 0", "codoI", "0.5 -30 0 0 | 1.36 -40 0 0 | 1.5 40 0 0 | 2.1 34 0 0",
            "musloD", "1.5 -54 0 6 | 2.1 -50 0 6", "piernaD", "1.5 70 0 0 | 2.1 64 0 0", "musloI", "1.5 -40 0 -6 | 2.1 -36 0 -6", "piernaI", "1.5 62 0 0 | 2.1 56 0 0");
    /** Tres redobles contra su propio vientre: 0.9, 1.8 y 2.7 s (ticks 18, 36 y 54). Levanta las baquetas cada vez más. */
    private static final AnimationDefinition REDOBLE = animar(3.3F, false,
            "torso", "0.5 -10 0 0 | 0.8 -14 0 0 | 0.9 6 0 0 | 1.4 -14 0 0 | 1.7 -18 0 0 | 1.8 8 0 0 | 2.3 -18 0 0 | 2.6 -26 0 0 | 2.7 12 0 0 | 3 8 0 0", "cabeza", "0.8 -10 0 0 | 0.9 14 0 0 | 1.7 -14 0 0 | 1.8 16 0 0 | 2.6 -24 0 0 | 2.7 18 0 0 | 3 14 0 0",
            "brazoD", "0.5 -90 0 40 | 0.8 -110 0 50 | 0.9 -30 0 -4 | 1.4 -110 0 44 | 1.7 -130 0 54 | 1.8 -30 0 -4 | 2.3 -140 0 40 | 2.6 -165 0 48 | 2.7 -28 0 -6 | 3 -30 0 0",
            "brazoI", "0.5 -90 0 -40 | 0.8 -110 0 -50 | 0.9 -30 0 4 | 1.4 -110 0 -44 | 1.7 -130 0 -54 | 1.8 -30 0 4 | 2.3 -140 0 -40 | 2.6 -165 0 -48 | 2.7 -28 0 6 | 3 -30 0 0",
            "codoD", "0.8 -40 0 0 | 0.9 -64 0 0 | 1.7 -40 0 0 | 1.8 -64 0 0 | 2.6 -40 0 0 | 2.7 -66 0 0 | 3 -56 0 0", "codoI", "0.8 -20 0 0 | 0.9 -44 0 0 | 1.7 -20 0 0 | 1.8 -44 0 0 | 2.6 -20 0 0 | 2.7 -46 0 0 | 3 -40 0 0",
            "musloD", "0.9 -10 0 6 | 1.8 -12 0 6 | 2.7 -16 0 8", "musloI", "0.9 -10 0 -6 | 1.8 -12 0 -6 | 2.7 -16 0 -8", "piernaD", "0.9 16 0 0 | 1.8 18 0 0 | 2.7 26 0 0", "piernaI", "0.9 16 0 0 | 1.8 18 0 0 | 2.7 26 0 0");

    private final ModelPart parche, luz;

    AtizadorModelo(ResourceManager recursos) {
        super("atizador", recursos);
        postura("torso", -5, 0, 0);
        postura("cabeza", 8, 0, -3);
        postura("brazoD", -34, 0, 16);
        postura("codoD", -42, 0, 0);
        postura("brazoI", -28, 0, -16);
        postura("codoI", -50, 0, 0);
        postura("musloD", -5, 0, 4);
        postura("piernaD", 9, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 5, 0, 0);
        postura("pieI", -9, 0, 0);
        hondo = 1;
        parche = hueso("parche");
        luz = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PORRAZO;
            case ATAQUE_DOBLE -> RIPIO;
            case ATAQUE_IMPARABLE -> TEMBLOR;
            case CONJURAR -> REDOBLE;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Atizador e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza, inclinacion);
        if (e.muerte.isStarted()) return;
        float t = e.tiempoAccion() + edad - e.tickCount, golpe = 0;
        if (e.redoblando()) for (int r : Atizador.REDOBLES) if (t >= r) golpe = Math.max(0, 1 - (t - r) / 9);
        // el pellejo se hunde y vibra, y las costuras se encienden
        parche.z += golpe * 1.6F * Mth.cos((1 - golpe) * 14);
        luz.xScale = luz.yScale = 1 + 0.12F * golpe + Mth.sin(edad * 0.1F) * 0.015F;
        luz.zScale = 1 + 2 * golpe;
    }
}
