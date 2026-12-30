package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tramoyista;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Largo y encorvado, con una rueda a la espalda, un saco de lastre colgando, el bichero en una mano y el cabo en la otra. */
final class TramoyistaModelo extends OlvidadoModelo<Tramoyista> {
    /** El bichero de fuera adentro en 1 s (tick 20). */
    private static final AnimationDefinition BARRIDO = animar(1.9F, false,
            "torso", "0.4 -4 40 0 | 0.86 -8 58 0 | 1 20 -44 0 | 1.4 18 -54 0", "cabeza", "0.86 4 -44 0 | 1 -10 30 0 | 1.4 -8 34 0", "brazoD", "0.4 -56 0 56 | 0.86 -64 0 82 | 1 -66 0 -20 | 1.4 -56 0 -36", "codoD", "0.4 -30 0 0 | 0.86 -40 0 0 | 1 14 0 0 | 1.4 8 0 0",
            "brazoI", "0.86 -30 0 -10 | 1 24 0 -40 | 1.4 20 0 -36", "musloD", "0.86 14 0 0 | 1 -26 0 0 | 1.4 -24 0 0", "piernaD", "1 22 0 0 | 1.4 20 0 0", "musloI", "0.86 -12 0 0 | 1 16 0 0 | 1.4 14 0 0", "piernaI", "0.86 16 0 0 | 1 8 0 0");
    /** Alza el lastre con la izquierda y lo descarga en 1.5 s (tick 30). */
    private static final AnimationDefinition DESCARGA = animar(2.6F, false,
            "torso", "0.5 -10 -20 0 | 1.34 -26 -26 0 | 1.5 52 14 0 | 2 48 12 0", "cabeza", "1.34 -10 16 0 | 1.5 -30 -8 0 | 2 -26 -6 0", "brazoI", "0.5 -120 0 -20 | 1.34 -172 0 -14 | 1.5 -44 0 8 | 2 -40 0 6", "codoI", "0.5 -40 0 0 | 1.34 -54 0 0 | 1.5 6 0 0 | 2 4 0 0",
            "brazoD", "0.5 -20 0 40 | 1.34 -10 0 58 | 1.5 30 0 40 | 2 26 0 36", "musloD", "1.34 12 0 0 | 1.5 20 0 0 | 2 18 0 0", "musloI", "1.34 -8 0 0 | 1.5 -46 0 0 | 2 -42 0 0", "piernaI", "1.5 50 0 0 | 2 46 0 0", "piernaD", "1.5 24 0 0 | 2 22 0 0");
    /** Mano sobre mano, como quien sube un telón: un tirón cada 0.9 s. */
    private static final AnimationDefinition TIRA = animar(0.9F, true,
            "torso", "0 -8 -16 0 | 0.45 24 14 0 | 0.9 -8 -16 0", "cabeza", "0 -34 10 0 | 0.45 -50 -10 0 | 0.9 -34 10 0", "brazoI", "0 -172 0 8 | 0.45 -70 0 12 | 0.9 -172 0 8", "codoI", "0 -8 0 0 | 0.45 -80 0 0 | 0.9 -8 0 0",
            "brazoD", "0 -80 0 -10 | 0.45 -160 0 -8 | 0.9 -80 0 -10", "codoD", "0 -76 0 0 | 0.45 -10 0 0 | 0.9 -76 0 0", "musloD", "0 -10 0 6 | 0.45 -34 0 6 | 0.9 -10 0 6", "piernaD", "0 14 0 0 | 0.45 46 0 0 | 0.9 14 0 0", "musloI", "0 8 0 -8 | 0.45 -8 0 -8 | 0.9 8 0 -8", "piernaI", "0 4 0 0 | 0.45 34 0 0 | 0.9 4 0 0");

    private final ModelPart rueda, saco, ojos;

    TramoyistaModelo(ResourceManager recursos) {
        super("tramoyista", recursos);
        postura("torso", 16, 0, 0);
        postura("cabeza", -10, 0, 5);
        postura("brazoD", -30, 0, 14);
        postura("codoD", -40, 0, 0);
        postura("brazoI", -20, 0, -10);
        postura("codoI", -34, 0, 0);
        postura("musloD", -10, 0, 4);
        postura("piernaD", 18, 0, 0);
        postura("pieD", -8, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 10, 0, 0);
        postura("pieI", -14, 0, 0);
        hondo = 1.2F;
        rueda = hueso("rueda");
        saco = hueso("saco");
        ojos = hueso("ojos");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_IMPARABLE -> DESCARGA;
            case CONJURAR -> TIRA;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Tramoyista e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        ojos.visible = e.isAlive();
        // la rueda gira a tirones mientras muda la escena, y al andar, despacio
        if (e.isAlive() && e.tirando()) {
            float t = (e.tiempoAccion() + edad - e.tickCount) / 18;
            float v = t - Mth.floor(t);
            rueda.zRot += (Mth.floor(t) + Math.min(1, v * 2)) * 1.05F;
        } else rueda.zRot += paso * 0.12F;
        saco.xRot += atras * 0.3F + Mth.sin(edad * 0.09F) * 0.05F;
        saco.zRot += lado * 0.4F + Mth.cos(edad * 0.07F) * 0.06F;
    }
}
