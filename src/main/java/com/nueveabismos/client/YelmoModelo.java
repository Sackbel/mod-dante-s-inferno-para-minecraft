package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Yelmo;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Derecho, con la espada en alto delante de la cara; cuando le abren la guardia, la punta le cae al suelo. */
class YelmoModelo<T extends Yelmo> extends OlvidadoModelo<T> {
    /** Tajo cruzado en 0.95 s (tick 19). */
    private static final AnimationDefinition TAJO = animar(1.8F, false,
            "torso", "0.4 -8 34 0 | 0.85 -12 46 0 | 0.95 22 -30 0 | 1.25 20 -34 0", "cabeza", "0.85 4 -40 0 | 0.95 -14 24 0 | 1.25 -12 26 0",
            "brazoD", "0.4 -70 0 30 | 0.85 -92 0 38 | 0.95 -20 0 -28 | 1.25 -12 0 -32", "codoD", "0.85 -10 0 0 | 0.95 44 0 0 | 1.25 44 0 0", "espada", "0.85 0 0 0 | 0.95 44 0 0 | 1.25 48 0 0",
            "brazoI", "0.85 -30 0 20 | 0.95 40 0 -30 | 1.25 40 0 -30", "musloD", "0.85 14 0 0 | 0.95 -30 0 0 | 1.25 -28 0 0", "piernaD", "0.95 26 0 0 | 1.25 24 0 0", "musloI", "0.95 22 0 0 | 1.25 20 0 0");
    /** Contra de ida, en 0.75 s (tick 15), y vuelta en 1.45 s (tick 29). */
    private static final AnimationDefinition CONTRA = animar(2.2F, false,
            "torso", "0.3 0 -40 0 | 0.65 -4 -52 0 | 0.75 12 32 0 | 1 8 44 0 | 1.35 -8 52 0 | 1.45 24 -28 0 | 1.75 20 -32 0",
            "cabeza", "0.65 0 44 0 | 0.75 -8 -26 0 | 1.35 0 -44 0 | 1.45 -14 22 0 | 1.75 -12 24 0",
            "brazoD", "0.3 -14 0 -34 | 0.65 -20 0 -46 | 0.75 -34 0 44 | 1.35 -78 0 50 | 1.45 -24 0 -26 | 1.75 -16 0 -30", "codoD", "0.65 0 0 0 | 0.75 46 0 0 | 1.35 0 0 0 | 1.45 46 0 0 | 1.75 44 0 0",
            "espada", "0.3 30 0 0 | 0.75 46 0 0 | 1.35 10 0 0 | 1.45 46 0 0 | 1.75 46 0 0", "brazoI", "0.75 40 0 -40 | 1.35 10 0 -20 | 1.45 40 0 -30 | 1.75 36 0 -28",
            "musloI", "0.75 -28 0 0 | 1 -14 0 0", "musloD", "1.45 -28 0 0 | 1.75 -24 0 0", "piernaD", "1.45 22 0 0 | 1.75 20 0 0");
    /** Corre desde 0.7 s y clava en 1.15 s (tick 23). */
    private static final AnimationDefinition ESTOCADA = animar(2.2F, false,
            "torso", "0.5 -8 40 0 | 0.68 -4 48 0 | 0.75 20 40 0 | 1.05 24 40 0 | 1.15 30 -30 0 | 1.5 28 -28 0", "cabeza", "0.68 0 -42 0 | 1.05 -18 -36 0 | 1.15 -22 26 0 | 1.5 -20 24 0",
            "brazoD", "0.5 36 0 10 | 1.05 44 0 10 | 1.15 -50 0 -6 | 1.5 -44 0 -6", "codoD", "0.5 -34 0 0 | 1.05 -38 0 0 | 1.15 56 0 0 | 1.5 54 0 0", "espada", "0.5 62 0 0 | 1.05 62 0 0 | 1.15 62 0 0 | 1.5 60 0 0",
            "brazoI", "0.68 -30 0 -10 | 1.05 -34 0 -10 | 1.15 40 0 -40 | 1.5 38 0 -36", "musloD", "0.68 16 0 0 | 0.8 -34 0 0 | 0.95 20 0 0 | 1.15 -46 0 0 | 1.5 -42 0 0", "piernaD", "1.15 44 0 0 | 1.5 40 0 0",
            "musloI", "0.8 24 0 0 | 0.95 -30 0 0 | 1.15 34 0 0 | 1.5 30 0 0");
    /** El mandoble a dos manos, al suelo en 1.65 s (tick 33). */
    private static final AnimationDefinition MANDOBLE = animar(2.8F, false,
            "torso", "0.6 -14 0 0 | 1.5 -26 0 0 | 1.65 44 0 0 | 2.1 40 0 0", "cabeza", "1.5 16 0 0 | 1.65 -26 0 0 | 2.1 -22 0 0",
            "brazoD", "0.6 -96 0 -8 | 1.5 -124 0 -10 | 1.65 -10 0 -10 | 2.1 -8 0 -10", "codoD", "1.5 -10 0 0 | 1.65 50 0 0 | 2.1 48 0 0", "espada", "1.5 -10 0 0 | 1.65 56 0 0 | 2.1 56 0 0",
            "brazoI", "0.6 -96 0 8 | 1.5 -124 0 12 | 1.65 -10 0 16 | 2.1 -8 0 16", "codoI", "1.65 46 0 0 | 2.1 44 0 0",
            "musloD", "1.65 -34 0 0 | 2.1 -32 0 0", "piernaD", "1.65 48 0 0 | 2.1 44 0 0", "musloI", "1.65 -34 0 0 | 2.1 -32 0 0", "piernaI", "1.65 48 0 0 | 2.1 44 0 0");
    /** Señala con la espada y corre desde 1.3 s (tick 26) hasta 2.5 s. */
    private static final AnimationDefinition RETAR = animar(3.3F, false,
            "torso", "0.4 -8 -20 0 | 1.1 -8 -24 0 | 1.3 30 10 0 | 2.4 30 10 0 | 2.6 -14 0 0", "cabeza", "0.4 -4 18 0 | 1.1 -4 20 0 | 1.3 -26 -8 0 | 2.4 -26 -8 0",
            "brazoD", "0.4 -56 0 -4 | 1.1 -58 0 -4 | 1.3 10 0 12 | 2.4 10 0 12", "codoD", "0.4 52 0 0 | 1.1 54 0 0 | 1.3 0 0 0 | 2.4 0 0 0", "espada", "0.4 64 0 0 | 1.1 64 0 0 | 1.3 56 0 0 | 2.4 56 0 0",
            "brazoI", "0.4 30 0 -20 | 1.1 30 0 -20 | 1.3 -20 0 10 | 1.6 50 0 0 | 1.9 -20 0 0 | 2.2 50 0 0 | 2.4 0 0 0",
            "musloD", "1.3 -44 0 0 | 1.45 30 0 0 | 1.6 -44 0 0 | 1.75 30 0 0 | 1.9 -44 0 0 | 2.05 30 0 0 | 2.2 -44 0 0 | 2.4 24 0 0", "musloI", "1.3 30 0 0 | 1.45 -44 0 0 | 1.6 30 0 0 | 1.75 -44 0 0 | 1.9 30 0 0 | 2.05 -44 0 0 | 2.2 30 0 0 | 2.4 -30 0 0",
            "piernaD", "1.3 20 0 0 | 1.45 50 0 0 | 1.6 20 0 0 | 1.75 50 0 0 | 1.9 20 0 0 | 2.05 50 0 0 | 2.4 20 0 0", "piernaI", "1.3 50 0 0 | 1.45 20 0 0 | 1.6 50 0 0 | 1.75 20 0 0 | 1.9 50 0 0 | 2.05 20 0 0 | 2.4 30 0 0");
    /** El tajo que corta el cable, en 1.2 s (tick 24). */
    private static final AnimationDefinition CORTAR = animar(1.7F, false,
            "torso", "0.5 -10 60 0 | 1.1 -14 72 0 | 1.2 6 -56 0 | 1.45 4 -60 0", "cabeza", "1.1 -10 -20 0 | 1.2 -10 20 0 | 1.45 -8 20 0",
            "brazoD", "0.5 -80 0 50 | 1.1 -96 0 64 | 1.2 -50 0 -34 | 1.45 -40 0 -40", "codoD", "1.1 10 0 0 | 1.2 50 0 0 | 1.45 50 0 0", "espada", "1.1 20 0 0 | 1.2 50 0 0 | 1.45 50 0 0", "brazoI", "1.2 40 0 -50 | 1.45 40 0 -50");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 26 0 0 | 1.15 34 0 0 | 1.3 -16 0 0 | 1.9 -12 0 0", "cabeza", "1.15 14 0 0 | 1.3 -22 0 0 | 1.9 -16 0 0",
            "brazoD", "0.5 10 0 0 | 1.15 14 0 0 | 1.3 -120 0 20 | 1.9 -112 0 18", "codoD", "1.15 0 0 0 | 1.3 40 0 0 | 1.9 38 0 0", "espada", "1.15 20 0 0 | 1.3 0 0 0", "brazoI", "1.15 -10 0 14 | 1.3 30 0 -50 | 1.9 28 0 -46", "codoI", "1.3 40 0 0 | 1.9 40 0 0");

    private final ModelPart brazoD, codoD, brazoI, codoI, espada, torso, saco;

    YelmoModelo(ResourceManager recursos) { this("yelmo", recursos); }

    protected YelmoModelo(String nombre, ResourceManager recursos) {
        super(nombre, recursos);
        postura("torso", 3, 0, 0);
        postura("cabeza", 2, 0, 0);
        postura("brazoD", -38, 0, -8);
        postura("codoD", -62, 0, 0);
        postura("espada", -156, 0, 8);
        postura("brazoI", -40, 0, 16);
        postura("codoI", -66, 0, 0);
        postura("musloD", 7, 0, 4);
        postura("piernaD", 5, 0, 0);
        postura("pieD", -12, 0, 0);
        postura("musloI", -10, 0, -4);
        postura("piernaI", 9, 0, 0);
        postura("pieI", 1, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -4 : 6, 0, 0);
        postura("faldon7", 0, 0, 5);
        postura("faldon8", 0, 0, -5);
        for (int i = 0; i < 4; i++) postura("capa" + i, 7, 0, 0);
        hondo = 1.4F;
        brazoD = hueso("brazoD");
        codoD = hueso("codoD");
        brazoI = hueso("brazoI");
        codoI = hueso("codoI");
        espada = hueso("espada");
        torso = hueso("torso");
        saco = hueso("saco");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> CONTRA;
            case ATAQUE_LARGO -> ESTOCADA;
            case ATAQUE_IMPARABLE -> MANDOBLE;
            case CARGA -> RETAR;
            case CONJURAR -> CORTAR;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(T e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.9F, edad, giroCabeza * 0.8F, inclinacion * 0.6F);
        // sin guardia, los brazos le pesan; atacando los usa igual
        boolean caidos = e.abierto() && !e.estaAtacando() || e.postura() == Accion.ATURDIDO || e.postura() == Accion.REMATADO;
        e.bajada = Mth.clamp(e.bajada + (caidos ? 0.12F : -0.12F) * Mth.clamp(edad - e.vista, 0, 4), 0, 1);
        e.vista = edad;
        float k = e.bajada * e.bajada * (3 - 2 * e.bajada);
        if (k > 0) {
            float d = Mth.DEG_TO_RAD;
            brazoD.xRot += k * 26 * d;
            brazoD.zRot += k * 18 * d;
            codoD.xRot += k * 44 * d;
            espada.xRot += k * 70 * d;
            brazoI.xRot += k * 34 * d;
            brazoI.zRot -= k * 26 * d;
            codoI.xRot += k * 40 * d;
            torso.xRot += k * 9 * d;
        }
        orientar(saco, new Quaternionf().rotationX(fuerzaPaso * 0.25F * Mth.sin(paso * 0.7F)));
    }
}
