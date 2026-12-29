package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tasador;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Anda despacio y doblado hacia delante, como quien busca un defecto. El mazo lo levanta igual para vender que para matar. */
final class TasadorModelo extends OlvidadoModelo<Tasador> {
    /** Adjudica en 1 s (tick 20). */
    private static final AnimationDefinition MARTILLAZO = animar(1.9F, false,
            "torso", "0.4 -14 24 0 | 0.88 -22 36 0 | 1 34 -20 0 | 1.35 32 -22 0", "cabeza", "0.88 14 -28 0 | 1 -24 14 0 | 1.35 -22 16 0",
            "brazoD", "0.4 -110 0 20 | 0.88 -150 0 28 | 1 -30 0 -12 | 1.35 -26 0 -14", "codoD", "0.4 -50 0 0 | 0.88 -66 0 0 | 1 24 0 0 | 1.35 22 0 0", "mazo", "0.88 -30 0 0 | 1 -34 0 0 | 1.35 -34 0 0",
            "brazoI", "0.88 -20 0 -20 | 1 34 0 -30 | 1.35 30 0 -28", "musloD", "0.88 -14 0 0 | 1 -34 0 0 | 1.35 -32 0 0", "piernaD", "1 26 0 0 | 1.35 24 0 0", "musloI", "1 22 0 0 | 1.35 22 0 0");
    /** De un lado a otro: 0.8 s (tick 16) y 1.5 s (tick 30). */
    private static final AnimationDefinition A_LA_UNA = animar(2.4F, false,
            "torso", "0.4 4 40 0 | 0.7 4 50 0 | 0.8 14 -40 0 | 1.05 10 -48 0 | 1.4 4 -56 0 | 1.5 14 42 0 | 1.8 14 46 0", "cabeza", "0.7 0 -40 0 | 0.8 -10 32 0 | 1.4 0 44 0 | 1.5 -10 -34 0 | 1.8 -10 -36 0",
            "brazoD", "0.4 -50 0 50 | 0.7 -56 0 66 | 0.8 -66 0 -20 | 1.05 -60 0 -44 | 1.4 -62 0 -54 | 1.5 -66 0 46 | 1.8 -60 0 54", "codoD", "0.7 -30 0 0 | 0.8 34 0 0 | 1.4 -10 0 0 | 1.5 34 0 0 | 1.8 32 0 0",
            "mazo", "0.7 -50 0 0 | 0.8 -60 0 0 | 1.5 -60 0 0 | 1.8 -56 0 0", "brazoI", "0.7 -20 0 -20 | 0.8 24 0 -34 | 1.5 -10 0 -30 | 1.8 -8 0 -28", "musloD", "0.8 -26 0 0 | 1.4 -10 0 0 | 1.5 14 0 0", "musloI", "0.8 18 0 0 | 1.5 -26 0 0 | 1.8 -24 0 0");
    /** A la una, a las dos... y a las tres, contra el suelo, en 1.6 s (tick 32). */
    private static final AnimationDefinition ADJUDICADO = animar(2.9F, false,
            "torso", "0.35 -10 0 0 | 0.55 4 0 0 | 0.8 -16 0 0 | 1 4 0 0 | 1.45 -34 0 0 | 1.6 56 0 0 | 2.2 50 0 0", "cabeza", "0.8 -6 0 0 | 1.45 20 0 0 | 1.6 -36 0 0 | 2.2 -30 0 0",
            "brazoD", "0.35 -120 0 0 | 0.55 -90 0 0 | 0.8 -130 0 0 | 1 -90 0 0 | 1.45 -176 0 -10 | 1.6 -40 0 -14 | 2.2 -36 0 -14", "brazoI", "0.35 -110 0 0 | 0.55 -80 0 0 | 0.8 -120 0 0 | 1 -80 0 0 | 1.45 -170 0 10 | 1.6 -40 0 20 | 2.2 -36 0 18",
            "codoD", "0.35 -30 0 0 | 1.45 -50 0 0 | 1.6 20 0 0 | 2.2 18 0 0", "codoI", "0.35 -10 0 0 | 1.45 -20 0 0 | 1.6 40 0 0 | 2.2 36 0 0",
            "musloD", "1.45 6 0 0 | 1.6 -60 0 0 | 2.2 -56 0 0", "piernaD", "1.6 66 0 0 | 2.2 60 0 0", "musloI", "1.45 -6 0 0 | 1.6 -10 0 0 | 2.2 -8 0 0", "piernaI", "1.6 60 0 0 | 2.2 54 0 0");
    /** Inclinado sobre la lupa, cada vez más cerca, apuntando con el ramal de etiquetas. */
    private static final AnimationDefinition TASAR = animar(2.4F, false,
            "torso", "0.4 10 -16 0 | 1.4 20 -22 0 | 2.2 34 -26 0", "cabeza", "0.4 -8 14 -10 | 1 -10 18 12 | 1.6 -16 20 -10 | 2.2 -24 22 6",
            "brazoI", "0.4 -70 0 -6 | 1.2 -88 0 4 | 2.2 -100 0 8", "codoI", "0.4 40 0 0 | 2.2 56 0 0", "brazoD", "0.4 10 0 14 | 2.2 34 0 24", "codoD", "0.4 -20 0 0 | 2.2 -40 0 0", "musloI", "0.4 -16 0 0 | 2.2 -30 0 0", "piernaI", "0.4 10 0 0 | 2.2 24 0 0", "musloD", "2.2 14 0 0");

    private final ModelPart lupa, ramal, brillo;

    TasadorModelo(ResourceManager recursos) {
        super("tasador", recursos);
        postura("torso", 10, 0, 0);
        postura("cabeza", 2, 0, -3);
        postura("brazoD", -16, 0, 11);
        postura("codoD", -30, 0, 0);
        postura("mazo", 40, 0, 0);
        postura("brazoI", -34, 0, -10);
        postura("codoI", -56, 0, 0);
        postura("musloD", -6, 0, 3);
        postura("piernaD", 9, 0, 0);
        postura("pieD", -3, 0, 0);
        postura("musloI", 4, 0, -3);
        postura("piernaI", 5, 0, 0);
        postura("pieI", -9, 0, 0);
        hondo = 1;
        lupa = hueso("lupa");
        ramal = hueso("ramal");
        brillo = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MARTILLAZO;
            case ATAQUE_DOBLE -> A_LA_UNA;
            case ATAQUE_IMPARABLE -> ADJUDICADO;
            case CONJURAR -> TASAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Tasador e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza, inclinacion);
        if (e.muerte.isStarted()) return;
        float t = e.tiempoAccion() + edad - e.tickCount;
        // la lupa enfoca: se alarga mientras tasa
        lupa.zScale = e.accion() == Accion.CONJURAR ? 1 + 0.7F * Mth.clamp(t / Tasador.TICKS_TASAR, 0, 1) + Mth.sin(t * 0.7F) * 0.06F : 1;
        brillo.xScale = brillo.yScale = 1 + Mth.sin(edad * 0.12F) * 0.08F;
        if (lejos) return;
        // las etiquetas cuelgan a plomo aunque el brazo suba
        ramal.xRot += Mth.clamp(-lugar(ramal).getNormalizedRotation(new org.joml.Quaternionf()).getEulerAnglesZYX(new org.joml.Vector3f()).x, -2.2F, 2.2F) + Mth.sin(edad * 0.08F) * 0.08F;
        ramal.zRot += lado * 0.5F;
    }
}
