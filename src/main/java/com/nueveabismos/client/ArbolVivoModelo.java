package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.ArbolVivo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Tronco hueco: las dos hojas de corteza solo se abren cuando lo dejan llorar hasta el final. */
final class ArbolVivoModelo extends OlvidadoModelo<ArbolVivo> {
    /** El brazo de fuera adentro en 1.1 s (tick 22). */
    private static final AnimationDefinition RAMALAZO = animar(2.2F, false,
            "torso", "0.45 -4 30 0 | 0.96 -6 44 0 | 1.1 18 -34 0 | 1.6 16 -40 0", "cabeza", "0.96 4 -30 0 | 1.1 -8 22 0 | 1.6 -6 26 0", "brazoD", "0.45 -50 0 50 | 0.96 -60 0 74 | 1.1 -60 0 -16 | 1.6 -50 0 -30", "codoD", "0.96 -30 0 0 | 1.1 16 0 0 | 1.6 10 0 0",
            "brazoI", "0.96 -20 0 -14 | 1.1 20 0 -30 | 1.6 16 0 -28", "musloD", "0.96 8 0 0 | 1.1 -20 0 0 | 1.6 -18 0 0", "piernaD", "1.1 18 0 0 | 1.6 16 0 0", "musloI", "1.1 12 0 0 | 1.6 10 0 0");
    /** Los dos brazos arriba y todo al suelo en 1.7 s (tick 34). */
    private static final AnimationDefinition DESPLOME = animar(3.1F, false,
            "torso", "0.6 -14 0 0 | 1.55 -22 0 0 | 1.7 40 0 0 | 2.4 36 0 0", "cabeza", "0.6 -14 0 0 | 1.55 -20 0 0 | 1.7 -10 0 0 | 2.4 -10 0 0", "brazoD", "0.6 -130 0 20 | 1.55 -165 0 26 | 1.7 -60 0 10 | 2.4 -56 0 12", "brazoI", "0.6 -130 0 -20 | 1.55 -165 0 -26 | 1.7 -60 0 -10 | 2.4 -56 0 -12",
            "codoD", "1.55 -30 0 0 | 1.7 16 0 0 | 2.4 12 0 0", "codoI", "1.55 -30 0 0 | 1.7 16 0 0 | 2.4 12 0 0", "musloD", "1.7 -34 0 4 | 2.4 -32 0 4", "piernaD", "1.7 44 0 0 | 2.4 40 0 0", "musloI", "1.7 -26 0 -4 | 2.4 -24 0 -4", "piernaI", "1.7 40 0 0 | 2.4 36 0 0");
    /** Hunde las manos en 0.7 s (tick 14) y tira de ellas en 1.5 s (tick 30). */
    private static final AnimationDefinition RAICES = animar(3.1F, false,
            "torso", "0.45 -16 0 0 | 0.6 -18 0 0 | 0.7 44 0 0 | 1.35 50 0 0 | 1.5 22 0 0 | 2.5 26 0 0", "cabeza", "0.6 6 0 0 | 0.7 -30 0 0 | 1.35 -34 0 0 | 1.5 -34 0 0 | 2.5 -30 0 0", "brazoD", "0.45 -110 0 24 | 0.6 -120 0 24 | 0.7 -50 0 4 | 1.35 -46 0 2 | 1.5 -74 0 14 | 1.8 -60 0 10 | 2.1 -74 0 14 | 2.5 -60 0 10",
            "brazoI", "0.45 -110 0 -24 | 0.6 -120 0 -24 | 0.7 -50 0 -4 | 1.35 -46 0 -2 | 1.5 -74 0 -14 | 1.8 -60 0 -10 | 2.1 -74 0 -14 | 2.5 -60 0 -10", "codoD", "0.7 30 0 0 | 1.35 34 0 0 | 1.5 0 0 0 | 2.5 10 0 0", "codoI", "0.7 30 0 0 | 1.35 34 0 0 | 1.5 0 0 0 | 2.5 10 0 0",
            "musloD", "0.7 -46 0 4 | 1.35 -50 0 4 | 1.5 -30 0 4 | 2.5 -30 0 4", "piernaD", "0.7 62 0 0 | 1.35 66 0 0 | 1.5 40 0 0 | 2.5 40 0 0", "musloI", "0.7 -36 0 -4 | 1.35 -40 0 -4 | 1.5 -22 0 -4 | 2.5 -22 0 -4", "piernaI", "0.7 58 0 0 | 1.35 62 0 0 | 1.5 36 0 0 | 2.5 36 0 0");
    /** Se tapa la cara y le tiemblan las ramas. */
    private static final AnimationDefinition LLANTO = animar(1.1F, true,
            "torso", "0 22 -4 0 | 0.3 28 0 0 | 0.55 20 4 0 | 0.85 28 0 0 | 1.1 22 -4 0", "cabeza", "0 24 -6 0 | 0.55 30 6 0 | 1.1 24 -6 0", "brazoD", "0 -92 0 -14 | 0.3 -98 0 -16 | 0.55 -90 0 -14 | 0.85 -98 0 -16 | 1.1 -92 0 -14", "brazoI", "0 -92 0 14 | 0.3 -98 0 16 | 0.55 -90 0 14 | 0.85 -98 0 16 | 1.1 -92 0 14",
            "codoD", "0 -84 0 0 | 0.55 -90 0 0 | 1.1 -84 0 0", "codoI", "0 -84 0 0 | 0.55 -90 0 0 | 1.1 -84 0 0", "musloD", "0 -20 0 0 | 1.1 -20 0 0", "piernaD", "0 34 0 0 | 1.1 34 0 0", "musloI", "0 -20 0 0 | 1.1 -20 0 0", "piernaI", "0 36 0 0 | 1.1 36 0 0");

    private final ModelPart cortezaD, cortezaI, corazon, luz, ojos;
    private final ModelPart[] copas;

    ArbolVivoModelo(ResourceManager recursos) {
        super("arbol", recursos);
        postura("torso", 5, 0, 0);
        postura("cabeza", 4, 0, 4);
        postura("brazoD", -14, 0, 14);
        postura("codoD", -24, 0, 0);
        postura("brazoI", -22, 0, -16);
        postura("codoI", -28, 0, 0);
        postura("musloD", -6, 0, 5);
        postura("piernaD", 10, 0, -4);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -5);
        postura("piernaI", 4, 0, 4);
        postura("pieI", -8, 0, 0);
        hondo = 1.9F;
        cuerpo = new float[][] {{0, 0, 7.4F}, {0, -14, 7.4F}, {0, 1, 0}};
        cortezaD = hueso("cortezaD");
        cortezaI = hueso("cortezaI");
        corazon = hueso("corazon");
        luz = hueso("luz");
        ojos = hueso("ojos");
        copas = serie("copa");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> RAMALAZO;
            case ATAQUE_IMPARABLE -> DESPLOME;
            case CARGA -> RAICES;
            case CONJURAR -> LLANTO;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(ArbolVivo e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.75F, edad, giroCabeza, inclinacion);
        float t = e.tiempoAccion() + edad - e.tickCount;
        boolean llora = e.isAlive() && e.llorando(), abierto = e.abierto();
        // mientras llora se le va abriendo una rendija: avisa de lo que falta
        float abre = abierto ? 1.9F + Mth.sin(edad * 0.12F) * 0.06F : llora ? Mth.clamp(t / ArbolVivo.LLANTO, 0, 1) * 0.5F + Mth.sin(edad * 1.4F) * 0.03F : 0;
        cortezaD.yRot -= abre;
        cortezaI.yRot += abre;
        corazon.visible = abierto || llora;
        luz.visible = e.isAlive() && (abierto || llora);
        ojos.visible = e.isAlive();
        // menudo, para que la luz de detrás se vea alrededor
        corazon.xScale = corazon.yScale = 0.64F + (abierto ? Math.max(0, Mth.sin(edad * 0.45F)) * 0.1F : 0);
        float tiembla = llora ? 0.06F : 0.015F;
        for (int i = 0; i < copas.length; i++) {
            copas[i].xRot += Mth.sin(edad * (llora ? 1.3F : 0.07F) + i * 1.7F) * tiembla + atras * 0.12F;
            copas[i].zRot += Mth.sin(edad * (llora ? 1.1F : 0.053F) + i * 2.3F) * tiembla + lado * 0.2F;
        }
    }
}
