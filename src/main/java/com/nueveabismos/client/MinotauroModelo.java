package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Minotauro;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Pesa, y se le nota: anda vencido por la giba y corre con la frente por delante. Sin la chapa se le ve arder por dentro. */
final class MinotauroModelo extends OlvidadoModelo<Minotauro> {
    /** Baja la frente y cornea hacia arriba en 1.1 s (tick 22). */
    private static final AnimationDefinition CORNADA = animar(2.2F, false,
            "torso", "0.5 22 -10 0 | 0.97 32 -14 0 | 1.1 -16 14 0 | 1.5 -14 16 0", "cabeza", "0.5 26 0 10 | 0.97 34 0 14 | 1.1 -38 0 -10 | 1.5 -34 0 -12",
            "brazoD", "0.97 26 0 16 | 1.1 40 0 30 | 1.5 36 0 28", "brazoI", "0.97 26 0 -16 | 1.1 44 0 -34 | 1.5 40 0 -30", "musloD", "0.97 -14 0 0 | 1.1 -26 0 0 | 1.5 -24 0 0", "piernaD", "0.97 24 0 0 | 1.1 16 0 0", "musloI", "1.1 18 0 0 | 1.5 16 0 0");
    /** Mazazo de ida en 1 s (tick 20) y de vuelta en 1.8 s (tick 36). */
    private static final AnimationDefinition MAZA = animar(2.9F, false,
            "torso", "0.45 -6 34 0 | 0.87 -8 46 0 | 1 16 -34 0 | 1.35 8 -44 0 | 1.67 2 -52 0 | 1.8 16 38 0 | 2.2 14 42 0", "cabeza", "0.87 0 -36 0 | 1 -8 26 0 | 1.67 0 40 0 | 1.8 -8 -28 0 | 2.2 -8 -32 0",
            "brazoD", "0.45 -50 0 50 | 0.87 -64 0 68 | 1 -58 0 -16 | 1.35 -50 0 -32 | 1.67 -60 0 -46 | 1.8 -58 0 46 | 2.2 -48 0 54", "codoD", "0.87 -20 0 0 | 1 34 0 0 | 1.67 0 0 0 | 1.8 40 0 0 | 2.2 36 0 0",
            "brazoI", "1 16 0 -26 | 1.8 -18 0 -14 | 2.2 -14 0 -12", "musloD", "1 -22 0 0 | 1.8 8 0 0", "musloI", "1 14 0 0 | 1.8 -22 0 0 | 2.2 -20 0 0");
    /** Los dos puños contra el suelo en 1.9 s (tick 38). */
    private static final AnimationDefinition APLASTAR = animar(3.4F, false,
            "torso", "0.7 -16 0 0 | 1.72 -26 0 0 | 1.9 40 0 0 | 2.6 36 0 0", "cabeza", "0.7 -16 0 0 | 1.72 -28 0 0 | 1.9 -14 0 0 | 2.6 -10 0 0",
            "brazoD", "0.7 -120 0 10 | 1.72 -154 0 6 | 1.9 -44 0 -6 | 2.6 -42 0 -6", "brazoI", "0.7 -120 0 -10 | 1.72 -154 0 -6 | 1.9 -44 0 6 | 2.6 -42 0 6", "codoD", "1.72 -14 0 0 | 1.9 30 0 0 | 2.6 28 0 0", "codoI", "1.72 -14 0 0 | 1.9 30 0 0 | 2.6 28 0 0",
            "musloD", "1.9 -44 0 8 | 2.6 -40 0 8", "piernaD", "1.9 50 0 0 | 2.6 46 0 0", "musloI", "1.9 -12 0 -6 | 2.6 -12 0 -6", "piernaI", "1.9 46 0 0 | 2.6 42 0 0");
    /** Escarba dos veces con la frente baja, y desde 1.4 s (tick 28) se echa encima. */
    private static final AnimationDefinition EMBESTIR = animar(1.5F, false,
            "torso", "0.3 24 0 0 | 1.3 30 0 0 | 1.5 42 0 0", "cabeza", "0.3 20 0 0 | 1.3 26 0 0 | 1.5 8 0 0", "brazoD", "0.3 30 0 20 | 1.3 36 0 26 | 1.5 62 0 16", "brazoI", "0.3 30 0 -20 | 1.3 36 0 -26 | 1.5 62 0 -16",
            "musloD", "0.3 -50 0 0 | 0.5 26 0 0 | 0.75 -50 0 0 | 0.95 26 0 0 | 1.3 0 0 0", "piernaD", "0.3 70 0 0 | 0.5 20 0 0 | 0.75 70 0 0 | 0.95 20 0 0 | 1.3 0 0 0", "musloI", "0.3 -14 0 0 | 1.3 -14 0 0", "piernaI", "0.3 26 0 0 | 1.3 26 0 0");
    /** Con los cuernos dentro, tira y no sale. */
    private static final AnimationDefinition CLAVADO = animar(1.2F, true,
            "torso", "0 44 0 0 | 0.4 34 6 4 | 0.6 46 0 0 | 1 36 -6 -4 | 1.2 44 0 0", "cabeza", "0 6 0 0 | 0.4 -2 -8 8 | 0.6 8 0 0 | 1 -2 8 -8 | 1.2 6 0 0",
            "brazoD", "0 -40 0 26 | 0.4 -54 0 30 | 0.6 -40 0 26 | 1.2 -40 0 26", "brazoI", "0 -40 0 -26 | 0.6 -40 0 -26 | 1 -54 0 -30 | 1.2 -40 0 -26", "musloD", "0 -30 0 4 | 1.2 -30 0 4", "piernaD", "0 30 0 0 | 1.2 30 0 0", "musloI", "0 24 0 -4 | 1.2 24 0 -4", "piernaI", "0 16 0 0 | 1.2 16 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 34 0 0 | 1.15 40 0 0 | 1.3 -26 0 0 | 1.9 -22 0 0", "cabeza", "0.4 24 18 0 | 0.7 24 -18 0 | 1.15 30 0 0 | 1.3 -40 0 0 | 1.9 -34 0 0",
            "brazoD", "0.5 -30 0 -20 | 1.15 -36 0 -26 | 1.3 -30 0 76 | 1.9 -28 0 70", "brazoI", "0.5 -30 0 20 | 1.15 -36 0 26 | 1.3 -30 0 -76 | 1.9 -28 0 -70", "codoD", "1.15 -50 0 0 | 1.3 10 0 0 | 1.9 10 0 0", "codoI", "1.15 -50 0 0 | 1.3 10 0 0 | 1.9 10 0 0");

    private final ModelPart chapaD, chapaI, fragua, rojos, luz, vaho;
    private final ModelPart musloD, musloI, piernaD, piernaI;

    MinotauroModelo(ResourceManager recursos) {
        super("minotauro", recursos);
        postura("torso", 14, 0, 0);
        postura("cabeza", 4, 0, 0);
        postura("brazoD", -16, 0, 16);
        postura("codoD", -38, 0, 0);
        postura("maza", 66, 0, 0);
        postura("brazoI", -20, 0, -16);
        postura("codoI", -34, 0, 0);
        postura("musloD", -14, 0, 4);
        postura("piernaD", 20, 0, 0);
        postura("pieD", -6, 0, 0);
        postura("musloI", 0, 0, -4);
        postura("piernaI", 12, 0, 0);
        postura("pieI", -12, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -7 : 8, 0, 0);
        postura("faldon7", 0, 0, 9);
        postura("faldon8", 0, 0, -9);
        hondo = 3.4F;
        escala = 1.08F;
        chapaD = hueso("chapaD");
        chapaI = hueso("chapaI");
        fragua = hueso("fragua");
        rojos = hueso("rojos");
        luz = hueso("luz");
        vaho = hueso("vaho");
        musloD = hueso("musloD");
        musloI = hueso("musloI");
        piernaD = hueso("piernaD");
        piernaI = hueso("piernaI");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> CORNADA;
            case ATAQUE_DOBLE -> MAZA;
            case ATAQUE_IMPARABLE -> APLASTAR;
            case CARGA -> EMBESTIR;
            case ESCRIBIR -> CLAVADO;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Minotauro e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza * 0.6F, inclinacion);
        boolean corre = e.isAlive() && e.corriendo();
        if (corre) {
            float z = edad * 0.62F;
            musloD.xRot = Mth.sin(z) * 0.95F - 0.2F;
            musloI.xRot = Mth.sin(z + Mth.PI) * 0.95F - 0.2F;
            piernaD.xRot = 0.35F + Math.max(0, Mth.cos(z)) * 0.95F;
            piernaI.xRot = 0.35F + Math.max(0, Mth.cos(z + Mth.PI)) * 0.95F;
        }
        boolean abierto = e.isAlive() && e.abierto(), rojo = e.isAlive() && e.fase() > 1;
        // las dos chapas cuelgan de los goznes
        float abre = abierto ? 2 + Mth.sin(edad * 0.3F) * 0.08F : 0;
        chapaD.yRot += abre;
        chapaI.yRot -= abre;
        fragua.visible = abierto;
        fragua.xScale = fragua.yScale = 1 + Mth.sin(edad * 0.5F) * 0.06F;
        rojos.visible = rojo;
        vaho.visible = e.isAlive() && (rojo || e.estaAtacando());
        vaho.xScale = vaho.yScale = 1 + Mth.sin(edad * 0.7F) * 0.3F;
        if (e.isAlive()) luz.xScale = rojo || e.estaAtacando() ? 1.5F + Mth.sin(edad * 0.4F) * 0.2F : 0.8F;
    }
}
