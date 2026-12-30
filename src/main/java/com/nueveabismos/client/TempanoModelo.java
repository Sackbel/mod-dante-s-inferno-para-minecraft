package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tempano;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Un bloque de lago con piernas y tres presos dentro. El que llama se enciende y aporrea; de los que salen, solo queda el hueco. */
final class TempanoModelo extends OlvidadoModelo<Tempano> {
    /** El puño de fuera adentro en 1.2 s (tick 24). */
    private static final AnimationDefinition MANOTAZO = animar(2.4F, false,
            "torso", "0.5 -4 28 0 | 1.05 -6 40 0 | 1.2 18 -32 0 | 1.7 16 -38 0", "cabeza", "1.05 4 -28 0 | 1.2 -8 20 0 | 1.7 -6 24 0", "brazoD", "0.5 -50 0 50 | 1.05 -60 0 70 | 1.2 -66 0 -18 | 1.7 -56 0 -30", "codoD", "1.05 -30 0 0 | 1.2 14 0 0 | 1.7 10 0 0",
            "brazoI", "1.05 -20 0 -10 | 1.2 20 0 -24 | 1.7 16 0 -22", "musloD", "1.05 8 0 0 | 1.2 -18 0 0 | 1.7 -16 0 0", "piernaD", "1.2 16 0 0 | 1.7 14 0 0", "musloI", "1.2 12 0 0 | 1.7 10 0 0");
    /** Los dos puños arriba y al suelo en 1.8 s (tick 36). */
    private static final AnimationDefinition DESPLOME = animar(3.3F, false,
            "torso", "0.6 -12 0 0 | 1.64 -20 0 0 | 1.8 40 0 0 | 2.6 36 0 0", "cabeza", "1.64 -14 0 0 | 1.8 -14 0 0 | 2.6 -12 0 0", "brazoD", "0.6 -130 0 16 | 1.64 -168 0 20 | 1.8 -60 0 6 | 2.6 -56 0 8", "brazoI", "0.6 -130 0 -16 | 1.64 -168 0 -20 | 1.8 -60 0 -6 | 2.6 -56 0 -8",
            "codoD", "1.64 -24 0 0 | 1.8 14 0 0 | 2.6 10 0 0", "codoI", "1.64 -24 0 0 | 1.8 14 0 0 | 2.6 10 0 0", "musloD", "1.8 -30 0 4 | 2.6 -28 0 4", "piernaD", "1.8 40 0 0 | 2.6 36 0 0", "musloI", "1.8 -24 0 -4 | 2.6 -22 0 -4", "piernaI", "1.8 36 0 0 | 2.6 32 0 0");
    /** Escarba, se agacha y desde 1.6 s (tick 32) resbala de bruces, con los puños por delante. */
    private static final AnimationDefinition RESBALON = animar(3.2F, false,
            "torso", "0.4 14 -8 0 | 0.8 18 8 0 | 1.45 26 0 0 | 1.6 32 0 0 | 2.8 34 0 0", "cabeza", "0.8 -10 0 0 | 1.45 -20 0 0 | 1.6 -28 0 0 | 2.8 -28 0 0", "brazoD", "0.4 -20 0 20 | 0.8 -50 0 14 | 1.45 20 0 30 | 1.6 -92 0 6 | 2.8 -94 0 6", "brazoI", "0.4 -50 0 -14 | 0.8 -20 0 -20 | 1.45 20 0 -30 | 1.6 -92 0 -6 | 2.8 -94 0 -6",
            "codoD", "1.45 -50 0 0 | 1.6 10 0 0 | 2.8 10 0 0", "codoI", "1.45 -50 0 0 | 1.6 10 0 0 | 2.8 10 0 0", "musloD", "0.4 -20 0 0 | 0.8 10 0 0 | 1.45 -20 0 0 | 1.6 28 0 0 | 2.8 30 0 0", "piernaD", "0.4 30 0 0 | 0.8 8 0 0 | 1.45 34 0 0 | 1.6 14 0 0 | 2.8 14 0 0",
            "musloI", "0.4 8 0 0 | 0.8 -20 0 0 | 1.45 -28 0 0 | 1.6 -34 0 0 | 2.8 -32 0 0", "piernaI", "0.8 30 0 0 | 1.45 44 0 0 | 1.6 50 0 0 | 2.8 48 0 0");

    private final ModelPart[] presos, llamadas;
    private final ModelPart luz, ojos;

    TempanoModelo(ResourceManager recursos) {
        super("tempano", recursos);
        postura("torso", 6, 0, 0);
        postura("cabeza", 4, 0, 4);
        postura("brazoD", -18, 0, 10);
        postura("codoD", -28, 0, 0);
        postura("brazoI", -14, 0, -10);
        postura("codoI", -32, 0, 0);
        postura("musloD", -6, 0, 4);
        postura("piernaD", 10, 0, -3);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 4, 0, 3);
        postura("pieI", -8, 0, 0);
        hondo = 2;
        cuerpo = new float[][] {{0, 0, 8}, {0, -14, 8}, {0, 1, 0}};
        presos = serie("preso");
        llamadas = serie("llamada");
        luz = hueso("luz");
        ojos = hueso("ojos");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MANOTAZO;
            case ATAQUE_IMPARABLE -> DESPLOME;
            case CARGA -> RESBALON;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Tempano e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza, inclinacion);
        boolean vivo = e.isAlive();
        luz.visible = ojos.visible = vivo;
        for (int i = 0; i < presos.length; i++) {
            boolean llama = vivo && e.llama() == i;
            presos[i].visible = e.dentro(i);
            llamadas[i].visible = llama && Mth.sin(edad * 0.6F) > -0.5F;
            // golpea desde dentro: dos seguidos y un respiro
            if (llama) presos[i].xRot += Math.max(0, Mth.sin(edad * 0.9F)) * (edad % 28 < 14 ? 0.03F : 0);
        }
    }
}
