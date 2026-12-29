package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Maestresala;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Muy tieso, con la bandeja por delante y el tenedor en ristre. La cabeza va servida, y no se destapa hasta la segunda fase. */
final class MaestresalaModelo extends OlvidadoModelo<Maestresala> {
    /** Pincha en 1.05 s (tick 21). */
    private static final AnimationDefinition PINCHAR = animar(2, false,
            "torso", "0.45 -6 30 0 | 0.95 -8 40 0 | 1.05 18 -24 0 | 1.35 18 -26 0", "cabeza", "0.95 0 -34 0 | 1.05 -12 20 0 | 1.35 -12 22 0",
            "brazoD", "0.45 34 0 10 | 0.95 46 0 12 | 1.05 -64 0 -4 | 1.35 -60 0 -4", "codoD", "0.95 -40 0 0 | 1.05 50 0 0 | 1.35 46 0 0",
            "musloD", "0.95 14 0 0 | 1.05 -30 0 0 | 1.35 -28 0 0", "piernaD", "1.05 24 0 0 | 1.35 22 0 0", "musloI", "1.05 20 0 0 | 1.35 18 0 0");
    /** La bandeja en 0.85 s (tick 17) y el tenedor en 1.6 s (tick 32). */
    private static final AnimationDefinition DOS = animar(2.5F, false,
            "torso", "0.4 0 -30 0 | 0.75 -4 -42 0 | 0.85 12 30 0 | 1.1 6 40 0 | 1.5 2 46 0 | 1.6 20 -26 0 | 1.9 16 -30 0",
            "cabeza", "0.75 0 34 0 | 0.85 -8 -22 0 | 1.5 0 -36 0 | 1.6 -12 20 0 | 1.9 -10 22 0",
            "brazoI", "0.75 14 0 -54 | 0.85 -54 0 22 | 1.1 -46 0 18 | 1.6 10 0 -14 | 1.9 8 0 -12",
            "brazoD", "0.85 24 0 22 | 1.5 -58 0 72 | 1.6 -66 0 -20 | 1.9 -56 0 -28", "codoD", "1.5 22 0 0 | 1.6 44 0 0 | 1.9 38 0 0",
            "musloI", "0.75 10 0 0 | 0.85 -24 0 0 | 1.1 -10 0 0", "musloD", "1.5 8 0 0 | 1.6 -26 0 0 | 1.9 -22 0 0", "piernaD", "1.6 20 0 0 | 1.9 18 0 0");
    /** Se desliza desde 0.7 s y pincha en 1.2 s (tick 24). */
    private static final AnimationDefinition DESLIZAR = animar(2.3F, false,
            "torso", "0.55 -16 22 0 | 0.72 24 -8 0 | 1.1 28 -12 0 | 1.2 36 -22 0 | 1.5 32 -20 0", "cabeza", "0.55 8 -18 0 | 0.72 -22 6 0 | 1.5 -28 18 0",
            "brazoD", "0.55 42 0 10 | 0.72 -44 0 0 | 1.2 -70 0 0 | 1.5 -62 0 0", "codoD", "0.55 -30 0 0 | 0.72 42 0 0 | 1.5 46 0 0", "brazoI", "0.72 34 0 -30 | 1.5 30 0 -26",
            "musloD", "0.55 10 0 0 | 0.72 -44 0 0 | 1.5 -38 0 0", "piernaD", "0.72 40 0 0 | 1.5 34 0 0", "musloI", "0.72 34 0 0 | 1.5 28 0 0", "piernaI", "0.72 14 0 0 | 1.5 12 0 0");
    /** Bandejazo al suelo en 1.65 s (tick 33). */
    private static final AnimationDefinition BANDEJAZO = animar(2.8F, false,
            "torso", "0.6 -14 0 0 | 1.5 -24 0 0 | 1.65 42 0 0 | 2.1 38 0 0", "cabeza", "1.5 14 0 0 | 1.65 -24 0 0 | 2.1 -22 0 0",
            "brazoI", "0.6 -104 0 -8 | 1.5 -124 0 -12 | 1.65 -14 0 8 | 2.1 -10 0 8", "codoI", "0.6 30 0 0 | 1.5 20 0 0 | 1.65 44 0 0 | 2.1 44 0 0",
            "bandeja", "0.6 -30 0 0 | 1.5 -40 0 0 | 1.65 36 0 0 | 2.1 36 0 0", "brazoD", "1.5 -50 0 54 | 1.65 24 0 44 | 2.1 24 0 40",
            "musloD", "1.65 -30 0 0 | 2.1 -28 0 0", "piernaD", "1.65 44 0 0 | 2.1 40 0 0", "musloI", "1.65 -30 0 0 | 2.1 -28 0 0", "piernaI", "1.65 44 0 0 | 2.1 40 0 0");
    /** Da con el tenedor en la bandeja, como en un gong: en 0.8 s (tick 16) y otra vez al poco. */
    private static final AnimationDefinition LLAMAR = animar(1.7F, false,
            "torso", "0.5 -8 18 0 | 0.7 -10 24 0 | 0.8 -2 -8 0 | 0.95 -4 6 0 | 1.05 -2 -8 0 | 1.3 -4 0 0", "cabeza", "0.7 -10 -16 0 | 1.3 -14 0 0",
            "brazoI", "0.5 -40 0 14 | 1.3 -40 0 14", "brazoD", "0.5 -34 0 48 | 0.7 -40 0 58 | 0.8 -58 0 -26 | 0.93 -46 0 10 | 1.05 -58 0 -26 | 1.3 -40 0 10", "codoD", "0.7 -30 0 0 | 0.8 -20 0 0 | 1.3 -20 0 0");
    private static final AnimationDefinition REVERENCIA = animar(2.2F, false,
            "torso", "0.45 30 0 0 | 1 64 0 0 | 1.9 64 0 0", "cabeza", "1 -30 0 0 | 1.9 -30 0 0", "brazoD", "0.45 -30 0 60 | 1 -10 0 76 | 1.9 -10 0 76", "brazoI", "1 30 0 0 | 1.9 30 0 0",
            "musloD", "1 26 0 0 | 1.9 26 0 0", "piernaI", "1 24 0 0 | 1.9 24 0 0", "musloI", "1 -26 0 0 | 1.9 -26 0 0");
    /** Se destapa en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 22 0 0 | 1.15 28 0 0 | 1.3 -22 0 0 | 1.9 -18 0 0", "cabeza", "0.4 10 16 8 | 0.6 10 -16 -8 | 0.8 10 16 8 | 1 12 -16 -8 | 1.15 14 0 0 | 1.3 -24 0 0 | 1.9 -20 0 0",
            "brazoD", "0.5 -20 0 10 | 1.15 -10 0 6 | 1.3 -40 0 84 | 1.9 -40 0 78", "brazoI", "0.5 -20 0 -6 | 1.15 -10 0 -4 | 1.3 -10 0 -80 | 1.9 -10 0 -74",
            "codoD", "1.15 -20 0 0 | 1.3 40 0 0 | 1.9 40 0 0", "codoI", "1.15 -20 0 0 | 1.3 50 0 0 | 1.9 50 0 0");

    private final ModelPart tapa, testa, pano;

    MaestresalaModelo(ResourceManager recursos) {
        super("maestresala", recursos);
        postura("torso", -2, 0, 0);
        postura("cabeza", 0, 0, 0);
        postura("brazoD", -10, 0, 10);
        postura("codoD", -64, 0, 0);
        postura("brazoI", -34, 0, 12);
        postura("codoI", -56, 0, 0);
        postura("bandeja", 66, 0, 0);
        postura("musloD", 3, 0, 2);
        postura("piernaD", 3, 0, 0);
        postura("pieD", -6, 0, 0);
        postura("musloI", -5, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -1, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -6 : 10, 0, 0);
        postura("faldon7", 0, 0, 7);
        postura("faldon8", 0, 0, -7);
        hondo = 1.4F;
        tapa = hueso("tapa");
        testa = hueso("testa");
        pano = hueso("pano");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PINCHAR;
            case ATAQUE_DOBLE -> DOS;
            case ATAQUE_LARGO -> DESLIZAR;
            case ATAQUE_IMPARABLE -> BANDEJAZO;
            case CONJURAR -> LLAMAR;
            case ESCRIBIR -> REVERENCIA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Maestresala e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        // la fuente no se inclina: se le caería
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza * 0.6F, inclinacion * 0.3F);
        float t = e.tiempoAccion() + edad - e.tickCount;
        boolean abre = e.accion() == Accion.CAMBIAR;
        // en su final vuelve a hacer ese gesto, pero ya sin tapa
        if (e.fase() > 1 && !abre) e.destapado = true;
        abre &= !e.destapado;
        tapa.visible = e.fase() < 2 || abre && t < 36;
        if (abre) {
            float k = Mth.clamp((t - 23) / 5, 0, 1);
            tapa.xRot -= k * 2.1F;
            tapa.y -= Math.max(0, t - 26) * 1.6F;
            tapa.z += Math.max(0, t - 26) * 1.8F;
        } else if (e.fase() < 2) tapa.xRot -= Math.max(0, Mth.sin(edad * 0.09F) - 0.7F) * 0.35F;
        // destapada, la cabeza no para quieta en el plato
        else {
            testa.yRot += Mth.sin(edad * 0.08F) * 0.25F;
            testa.zRot += Mth.sin(edad * 0.13F) * 0.1F;
        }
        if (!lejos) colgar(pano, -1, edad, 4, 0.8F);
    }
}
