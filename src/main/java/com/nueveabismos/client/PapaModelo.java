package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Papa;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Anda como en procesión, apoyado en el báculo. Con lo que predica se le aviva la chimenea, y sin cuerpo no es más que humo. */
final class PapaModelo extends OlvidadoModelo<Papa> {
    /** La contera por delante en 1.2 s (tick 24). */
    private static final AnimationDefinition PUNTA = animar(2.3F, false,
            "torso", "0.55 -10 30 0 | 1.06 -14 40 0 | 1.2 22 -26 0 | 1.6 20 -30 0", "cabeza", "1.06 6 -32 0 | 1.2 -12 20 0 | 1.6 -10 24 0",
            "brazoD", "0.55 20 0 28 | 1.06 32 0 34 | 1.2 -66 0 -10 | 1.6 -60 0 -12", "codoD", "0.55 -46 0 0 | 1.06 -60 0 0 | 1.2 38 0 0 | 1.6 34 0 0", "baculo", "0.55 -60 0 0 | 1.06 -76 0 0 | 1.2 -80 0 0 | 1.6 -76 0 0",
            "brazoI", "1.06 -40 0 -10 | 1.2 26 0 -26 | 1.6 22 0 -24", "musloD", "1.06 10 0 0 | 1.2 -28 0 0 | 1.6 -26 0 0", "piernaD", "1.2 24 0 0 | 1.6 22 0 0", "musloI", "1.2 18 0 0 | 1.6 16 0 0");
    /** Ida en 1 s (tick 20) y vuelta en 1.9 s (tick 38). */
    private static final AnimationDefinition BARRER = animar(3, false,
            "torso", "0.45 -6 36 0 | 0.88 -8 48 0 | 1 14 -34 0 | 1.4 8 -46 0 | 1.78 2 -52 0 | 1.9 14 36 0 | 2.4 12 42 0", "cabeza", "0.88 4 -36 0 | 1 -8 26 0 | 1.78 0 42 0 | 1.9 -8 -28 0 | 2.4 -8 -32 0",
            "brazoD", "0.45 -50 0 50 | 0.88 -60 0 66 | 1 -56 0 -18 | 1.4 -50 0 -34 | 1.78 -60 0 -46 | 1.9 -56 0 44 | 2.4 -46 0 54", "codoD", "0.88 -20 0 0 | 1 34 0 0 | 1.78 0 0 0 | 1.9 40 0 0 | 2.4 36 0 0", "baculo", "0.45 -66 0 0 | 2.4 -72 0 0",
            "brazoI", "1 14 0 -26 | 1.9 -16 0 -14 | 2.4 -12 0 -12", "musloD", "1 -22 0 0 | 1.9 8 0 0", "musloI", "1 14 0 0 | 1.9 -22 0 0 | 2.4 -20 0 0");
    /** Coge aire y echa la cabeza adelante en 1.1 s (tick 22): lo que vuela sale de la tiara. */
    private static final AnimationDefinition ESCUPIR = animar(2.3F, false,
            "torso", "0.5 -14 0 0 | 0.97 -20 0 0 | 1.1 34 0 0 | 1.6 30 0 0", "cabeza", "0.5 -18 0 0 | 0.97 -26 0 0 | 1.1 34 0 0 | 1.6 28 0 0",
            "brazoI", "0.97 -20 0 -60 | 1.1 30 0 -40 | 1.6 26 0 -36", "brazoD", "0.97 -10 0 24 | 1.1 -26 0 10 | 1.6 -24 0 10", "musloD", "1.1 -20 0 0 | 1.6 -18 0 0", "piernaD", "1.1 26 0 0 | 1.6 24 0 0");
    /** El báculo entero contra las losas en 1.9 s (tick 38). */
    private static final AnimationDefinition MARTILLO = animar(3.3F, false,
            "torso", "0.8 -12 0 0 | 1.72 -20 0 0 | 1.9 34 0 0 | 2.6 30 0 0", "cabeza", "1.72 -20 0 0 | 1.9 -12 0 0 | 2.6 -8 0 0",
            "brazoD", "0.8 -110 0 -8 | 1.72 -136 0 -12 | 1.9 -40 0 -14 | 2.6 -38 0 -14", "brazoI", "0.8 -90 0 8 | 1.72 -116 0 12 | 1.9 -20 0 20 | 2.6 -18 0 20", "codoD", "1.72 -10 0 0 | 1.9 30 0 0 | 2.6 28 0 0", "codoI", "1.72 -10 0 0 | 1.9 30 0 0 | 2.6 28 0 0", "baculo", "0.8 100 0 0 | 1.72 120 0 0 | 1.9 -24 0 0 | 2.6 -22 0 0",
            "musloD", "1.72 6 0 4 | 1.9 -40 0 8 | 2.6 -36 0 8", "piernaD", "1.9 46 0 0 | 2.6 42 0 0", "musloI", "1.9 -10 0 -6 | 2.6 -10 0 -6", "piernaI", "1.9 42 0 0 | 2.6 38 0 0");
    /** Levanta la mano, y a los 1.7 s (tick 34) la deja caer: queda prohibido. */
    private static final AnimationDefinition PREDICAR = animar(2.1F, false,
            "torso", "0.5 -10 -8 0 | 1.5 -18 -10 0 | 1.7 16 6 0 | 1.95 12 4 0", "cabeza", "0.5 -14 0 0 | 0.8 -16 14 0 | 1.1 -16 -14 0 | 1.5 -22 0 0 | 1.7 6 0 0", "quijada", "0.3 20 0 0 | 0.6 6 0 0 | 0.9 24 0 0 | 1.2 8 0 0 | 1.5 34 0 0 | 1.95 20 0 0",
            "brazoI", "0.5 -96 0 -16 | 1.5 -120 0 -20 | 1.7 -30 0 -20 | 1.95 -26 0 -18", "codoI", "0.5 10 0 0 | 1.5 24 0 0 | 1.7 20 0 0", "brazoD", "1.5 -14 0 20 | 1.7 -10 0 12", "baculo", "1.5 28 0 0 | 1.7 0 0 0");
    /** Le sujetan las manos: solo en la escena. */
    private static final AnimationDefinition FORCEJEO = animar(1.2F, true, "torso", "0 18 8 4 | 0.6 24 -8 -4 | 1.2 18 8 4", "cabeza", "0 -6 -12 8 | 0.6 -10 12 -8 | 1.2 -6 -12 8", "quijada", "0 26 0 0 | 0.6 40 0 0 | 1.2 26 0 0",
            "brazoD", "0 -34 0 44 | 0.6 -26 0 52 | 1.2 -34 0 44", "brazoI", "0 14 0 -40 | 0.6 6 0 -50 | 1.2 14 0 -40");
    /** Se dobla sobre la lumbre que se le escapa y brama en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 34 0 0 | 1.15 40 0 0 | 1.3 -24 0 0 | 1.9 -20 0 0", "cabeza", "0.5 24 0 10 | 1.15 28 0 -10 | 1.3 -32 0 0 | 1.9 -28 0 0", "quijada", "1.15 0 0 0 | 1.3 44 0 0 | 1.9 38 0 0",
            "brazoD", "0.5 -20 0 -10 | 1.15 -20 0 -14 | 1.3 -40 0 66 | 1.9 -38 0 60", "brazoI", "0.5 -10 0 20 | 1.15 -10 0 24 | 1.3 -20 0 -76 | 1.9 -18 0 -70", "codoI", "1.15 -50 0 0 | 1.3 30 0 0 | 1.9 28 0 0");

    private final ModelPart fuegos, ascua, tiara, quijada, torso, cabeza, luz;

    PapaModelo(ResourceManager recursos) {
        super("papa", recursos);
        postura("torso", 5, 0, 0);
        postura("cabeza", 1, 0, 0);
        postura("quijada", 8, 0, 0);
        postura("brazoD", -30, 0, 14);
        postura("codoD", -38, 0, 0);
        postura("baculo", -20, 0, 0);
        postura("brazoI", -38, 0, -16);
        postura("codoI", -44, 0, 0);
        postura("musloD", -6, 0, 3);
        postura("piernaD", 9, 0, 0);
        postura("pieD", -3, 0, 0);
        postura("musloI", 3, 0, -3);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -9, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -8 : 10, 0, 0);
        postura("faldon7", 0, 0, 9);
        postura("faldon8", 0, 0, -9);
        hondo = 5;
        escala = 1.7F;
        fuegos = hueso("fuegos");
        ascua = hueso("ascua");
        tiara = hueso("tiara");
        quijada = hueso("quijada");
        torso = hueso("torso");
        cabeza = hueso("cabeza");
        luz = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PUNTA;
            case ATAQUE_DOBLE -> BARRER;
            case ATAQUE_LARGO -> ESCUPIR;
            case ATAQUE_IMPARABLE -> MARTILLO;
            case CONJURAR -> PREDICAR;
            case DISPUTAR -> FORCEJEO;
            case CAMBIAR -> CAMBIAR;
            // sin gesto: se le va el cuerpo
            case ESCRIBIR -> null;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Papa e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.6F, edad, giroCabeza * 0.7F, inclinacion);
        Accion a = e.accion();
        tiara.visible = !e.sinTiara();
        float viva = a == Accion.CONJURAR || a == Accion.ATAQUE_LARGO || a == Accion.CAMBIAR ? 1.9F : 1;
        fuegos.yScale = viva + Mth.sin(edad * 0.7F) * 0.16F;
        fuegos.yRot = edad * 0.09F;
        ascua.yRot = edad * 0.05F;
        ascua.xScale = ascua.yScale = ascua.zScale = (e.estaAtacando() ? 1.5F : 1) + Mth.sin(edad * 0.3F) * 0.08F;
        if (!e.isAlive()) return;
        luz.xScale = luz.yScale = (viva > 1 ? 1.25F : 0.95F) + Mth.sin(edad * 0.35F) * 0.06F;
        if (e.abierto() && a == Accion.NINGUNA) {
            // recién hecho, o recién desmentido: no se tiene
            torso.xRot += 0.3F;
            torso.zRot += Mth.sin(edad * 0.14F) * 0.08F;
            cabeza.xRot += 0.2F;
            quijada.xRot += 0.4F;
        }
        if (a == Accion.ESCRIBIR) {
            float k = Mth.clamp((e.tiempoAccion() + edad - e.tickCount) / Papa.DESHACE, 0, 1);
            root().yScale = Math.max(0.02F, 1 - k * k);
            root().xScale = root().zScale = 1 + k * 0.5F;
            root().y = SUELO * (1 - root().yScale) + root().y * root().yScale;
        }
    }
}
