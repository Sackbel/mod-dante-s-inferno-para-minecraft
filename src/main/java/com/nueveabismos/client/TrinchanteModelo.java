package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Trinchante;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Ancho de hombros y tranquilo, con el cuchillo bajo y el garfio colgando. Todo lo hace con el oficio de quien lleva siglos trinchando. */
final class TrinchanteModelo extends OlvidadoModelo<Trinchante> {
    /** De arriba abajo en 0.95 s (tick 19). */
    private static final AnimationDefinition TAJO = animar(1.8F, false,
            "torso", "0.4 -14 24 0 | 0.85 -20 34 0 | 0.95 30 -20 0 | 1.25 30 -22 0",
            "cabeza", "0.85 14 -26 0 | 0.95 -22 14 0 | 1.25 -20 16 0",
            "brazoD", "0.4 -110 0 20 | 0.85 -146 0 26 | 0.95 -26 0 -14 | 1.25 -22 0 -16",
            "codoD", "0.4 -50 0 0 | 0.85 -64 0 0 | 0.95 24 0 0 | 1.25 22 0 0",
            "cuchillo", "0.85 -30 0 0 | 0.95 -56 0 0 | 1.25 -56 0 0",
            "brazoI", "0.85 -20 0 -10 | 0.95 34 0 -24 | 1.25 30 0 -22",
            "musloD", "0.85 -14 0 0 | 0.95 -34 0 0 | 1.25 -32 0 0", "musloI", "0.95 24 0 0 | 1.25 24 0 0", "piernaD", "0.95 26 0 0 | 1.25 24 0 0");
    /** Ida y vuelta: 0.8 s (tick 16) y 1.6 s (tick 32). */
    private static final AnimationDefinition DOS_TAJOS = animar(2.5F, false,
            "torso", "0.4 4 40 0 | 0.7 4 50 0 | 0.8 14 -40 0 | 1.1 10 -48 0 | 1.5 4 -56 0 | 1.6 14 42 0 | 1.9 14 46 0",
            "cabeza", "0.7 0 -40 0 | 0.8 -10 32 0 | 1.5 0 44 0 | 1.6 -10 -34 0 | 1.9 -10 -36 0",
            "brazoD", "0.4 -50 0 50 | 0.7 -56 0 66 | 0.8 -66 0 -20 | 1.1 -60 0 -44 | 1.5 -62 0 -54 | 1.6 -66 0 46 | 1.9 -60 0 54",
            "codoD", "0.7 -30 0 0 | 0.8 34 0 0 | 1.5 -10 0 0 | 1.6 34 0 0 | 1.9 32 0 0",
            "cuchillo", "0.7 -50 0 0 | 0.8 -70 0 0 | 1.6 -70 0 0 | 1.9 -66 0 0",
            "brazoI", "0.7 -20 0 -20 | 0.8 24 0 -34 | 1.6 -10 0 -30 | 1.9 -8 0 -28",
            "musloD", "0.8 -26 0 0 | 1.5 -10 0 0 | 1.6 14 0 0", "musloI", "0.8 18 0 0 | 1.6 -26 0 0 | 1.9 -24 0 0");
    /** Voltea la cadena sobre la cabeza y la suelta en 1.4 s (tick 28). */
    private static final AnimationDefinition GARFIO = animar(2.4F, false,
            "torso", "0.3 -6 -20 0 | 1.1 -10 -30 0 | 1.3 -14 -44 0 | 1.4 22 34 0 | 1.9 16 24 0",
            "cabeza", "0.3 2 18 0 | 1.3 8 40 0 | 1.4 -16 -30 0 | 1.9 -12 -20 0",
            "brazoI", "0.3 -130 0 -20 | 0.5 -150 0 14 | 0.7 -130 0 -26 | 0.9 -150 0 14 | 1.1 -130 0 -28 | 1.3 -150 0 -50 | 1.4 -64 0 6 | 1.9 -56 0 0",
            "codoI", "0.3 -20 0 0 | 1.3 -30 0 0 | 1.4 60 0 0 | 1.9 50 0 0",
            "brazoD", "0.4 -20 0 20 | 1.3 -30 0 24 | 1.4 34 0 20 | 1.9 30 0 18",
            "musloD", "1.3 12 0 0 | 1.4 20 0 0 | 1.9 16 0 0", "musloI", "1.3 -8 0 0 | 1.4 -34 0 0 | 1.9 -28 0 0", "piernaI", "1.4 26 0 0 | 1.9 20 0 0");
    /** Tira de la cadena, una mano detrás de otra. */
    private static final AnimationDefinition TIRAR = animar(0.8F, true,
            "torso", "0 -14 16 0 | 0.4 -22 -20 0 | 0.8 -14 16 0", "cabeza", "0 12 -14 0 | 0.4 18 16 0 | 0.8 12 -14 0",
            "brazoI", "0 -46 0 14 | 0.4 -10 0 -6 | 0.8 -46 0 14", "codoI", "0 34 0 0 | 0.4 -40 0 0 | 0.8 34 0 0",
            "brazoD", "0 -16 0 -10 | 0.4 -60 0 -24 | 0.8 -16 0 -10", "codoD", "0 -50 0 0 | 0.4 20 0 0 | 0.8 -50 0 0",
            "musloD", "0 20 0 0 | 0.8 20 0 0", "musloI", "0 -34 0 0 | 0.8 -34 0 0", "piernaI", "0 30 0 0 | 0.8 30 0 0");
    /** Se enrosca y da una vuelta entera con el cuchillo por delante en 1.4 s (tick 28). */
    private static final AnimationDefinition REMOLINO = animar(2.6F, false,
            "torso", "0.5 20 50 0 | 1.15 28 62 0 | 1.4 10 -10 0 | 1.9 12 -20 0",
            "cabeza", "0.5 -6 -44 0 | 1.15 -10 -52 0 | 1.4 -6 0 0 | 1.9 -8 10 0",
            "brazoD", "0.5 -40 0 -30 | 1.15 -46 0 -44 | 1.3 -70 0 70 | 1.4 -74 0 80 | 1.9 -66 0 70",
            "codoD", "1.15 -40 0 0 | 1.3 36 0 0 | 1.9 34 0 0", "cuchillo", "1.15 -40 0 0 | 1.3 -76 0 0 | 1.9 -70 0 0",
            "brazoI", "1.15 20 0 -10 | 1.3 -60 0 -80 | 1.9 -50 0 -70",
            "musloD", "1.15 -26 0 0 | 1.4 -20 0 8 | 1.9 -18 0 8", "musloI", "1.15 -26 0 0 | 1.4 -20 0 -8 | 1.9 -18 0 -8", "piernaD", "1.15 46 0 0 | 1.4 34 0 0 | 1.9 30 0 0", "piernaI", "1.15 46 0 0 | 1.4 34 0 0 | 1.9 30 0 0");

    private final ModelPart garfio, punta, gorro;

    TrinchanteModelo(ResourceManager recursos) {
        super("trinchante", recursos);
        postura("torso", 9, 0, 0);
        postura("cabeza", -2, 0, 3);
        postura("brazoD", -20, 0, 12);
        postura("codoD", -34, 0, 0);
        postura("cuchillo", 34, 0, 0);
        postura("brazoI", -26, 0, -12);
        postura("codoI", -40, 0, 0);
        postura("garfio", 62, 0, 0);
        postura("musloD", -7, 0, 4);
        postura("piernaD", 11, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -10, 0, 0);
        hondo = 1;
        garfio = hueso("garfio");
        punta = hueso("garfio2");
        gorro = hueso("capa0");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> DOS_TAJOS;
            case ATAQUE_LARGO -> GARFIO;
            case ATAQUE_IMPARABLE -> REMOLINO;
            case AGARRAR -> TIRAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Trinchante e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza, inclinacion);
        boolean vivo = !e.muerte.isStarted();
        float t = e.tiempoAccion() + edad - e.tickCount;
        Accion a = e.accion();
        // mientras la cadena está fuera, el garfio no cuelga de su mano
        garfio.visible = !vivo || a != Accion.AGARRAR && (a != Accion.ATAQUE_LARGO || t < Trinchante.GARFIO || t > Trinchante.GARFIO + 13);
        if (vivo && a == Accion.ATAQUE_IMPARABLE) root().yRot -= Mth.clamp((t - 23) / 9, 0, 1) % 1 * Mth.TWO_PI;
        if (vivo && a == Accion.ATAQUE_LARGO && t < Trinchante.GARFIO) garfio.zRot += t * 0.62F;
        if (lejos) return;
        garfio.xRot += Mth.sin(edad * 0.08F) * 0.07F + atras * 0.3F;
        garfio.zRot += lado * 0.6F;
        punta.xRot += Mth.sin(edad * 0.08F + 1) * 0.1F;
        gorro.xRot = Math.max(0.05F, gorro.xRot * 0.5F);
    }
}
