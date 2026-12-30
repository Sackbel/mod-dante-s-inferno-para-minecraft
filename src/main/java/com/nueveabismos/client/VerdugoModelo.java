package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Verdugo;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Nunca mira a quien ataca: le pone la oreja. Las trompas se mueven solas, cada una a lo suyo, hasta que oyen algo. */
final class VerdugoModelo extends OlvidadoModelo<Verdugo> {
    /** Como quien parte un leño, en 1.15 s (tick 23). */
    private static final AnimationDefinition TAJO = animar(2.3F, false,
            "torso", "0.5 -16 14 0 | 1.02 -24 18 0 | 1.15 34 -8 0 | 1.6 32 -10 0", "cabeza", "1.02 4 -30 10 | 1.15 -10 -20 0 | 1.6 -8 -20 0",
            "brazoD", "0.5 -110 0 10 | 1.02 -146 0 14 | 1.15 -38 0 -8 | 1.6 -34 0 -8", "brazoI", "0.5 -110 0 10 | 1.02 -146 0 16 | 1.15 -46 0 26 | 1.6 -42 0 26", "codoD", "1.02 -30 0 0 | 1.15 28 0 0 | 1.6 26 0 0", "codoI", "1.02 -30 0 0 | 1.15 20 0 0 | 1.6 18 0 0",
            "musloD", "1.02 6 0 0 | 1.15 -28 0 0 | 1.6 -26 0 0", "piernaD", "1.15 24 0 0 | 1.6 22 0 0", "musloI", "1.15 16 0 0 | 1.6 14 0 0");
    /** Siega en 1 s (tick 20) y vuelve en 1.85 s (tick 37). */
    private static final AnimationDefinition SEGAR = animar(3, false,
            "torso", "0.45 0 40 0 | 0.87 -2 54 0 | 1 14 -38 0 | 1.4 8 -52 0 | 1.72 2 -58 0 | 1.85 14 42 0 | 2.3 12 48 0", "cabeza", "0.87 0 -44 6 | 1 -4 30 0 | 1.72 0 46 -6 | 1.85 -6 -32 0 | 2.3 -6 -36 0",
            "brazoD", "0.45 -56 0 50 | 0.87 -66 0 66 | 1 -62 0 -14 | 1.4 -56 0 -30 | 1.72 -62 0 -44 | 1.85 -60 0 48 | 2.3 -52 0 56", "codoD", "0.87 -10 0 0 | 1 36 0 0 | 1.72 6 0 0 | 1.85 40 0 0 | 2.3 36 0 0",
            "brazoI", "0.87 -50 0 40 | 1 -30 0 -20 | 1.72 -50 0 -40 | 1.85 -40 0 20 | 2.3 -36 0 22", "musloD", "1 -20 0 0 | 1.85 8 0 0", "musloI", "1 14 0 0 | 1.85 -20 0 0 | 2.3 -18 0 0");
    /** Clava el hacha en 1.3 s (tick 26) y la raja sale sola. */
    private static final AnimationDefinition RAJAR = animar(2.7F, false,
            "torso", "0.5 -14 0 0 | 1.17 -26 0 0 | 1.3 42 0 0 | 2.1 38 0 0", "cabeza", "0.4 10 40 14 | 1.17 0 0 0 | 1.3 -22 0 0 | 2.1 -20 0 0",
            "brazoD", "0.5 -130 0 -6 | 1.17 -160 0 -8 | 1.3 -40 0 -12 | 2.1 -38 0 -12", "brazoI", "0.5 -130 0 14 | 1.17 -160 0 16 | 1.3 -46 0 24 | 2.1 -44 0 24", "codoD", "1.17 -20 0 0 | 1.3 34 0 0 | 2.1 30 0 0", "codoI", "1.17 -20 0 0 | 1.3 26 0 0 | 2.1 24 0 0",
            "musloD", "1.3 -44 0 6 | 2.1 -40 0 6", "piernaD", "1.3 48 0 0 | 2.1 44 0 0", "musloI", "1.3 10 0 0 | 2.1 8 0 0", "piernaI", "1.3 30 0 0 | 2.1 26 0 0");
    /** Una vuelta entera sobre la cabeza, y al suelo en 2 s (tick 40). */
    private static final AnimationDefinition SENTENCIA = animar(3.5F, false,
            "torso", "0.6 -10 30 0 | 1.2 -16 -30 0 | 1.82 -28 0 0 | 2 44 0 0 | 2.7 40 0 0", "cabeza", "0.6 0 -30 0 | 1.2 0 30 0 | 1.82 -20 0 0 | 2 -18 0 0 | 2.7 -14 0 0",
            "brazoD", "0.6 -140 0 40 | 1.2 -150 0 -40 | 1.82 -165 0 0 | 2 -44 0 -8 | 2.7 -42 0 -8", "brazoI", "0.6 -120 0 30 | 1.2 -120 0 -30 | 1.82 -165 0 10 | 2 -50 0 22 | 2.7 -48 0 22", "codoD", "1.82 -14 0 0 | 2 34 0 0 | 2.7 30 0 0", "codoI", "1.82 -14 0 0 | 2 28 0 0 | 2.7 26 0 0",
            "musloD", "2 -40 0 8 | 2.7 -36 0 8", "piernaD", "2 46 0 0 | 2.7 42 0 0", "musloI", "2 -14 0 -8 | 2.7 -12 0 -8", "piernaI", "2 44 0 0 | 2.7 40 0 0");
    /** Con el hacha en alto y la cabeza de lado. */
    private static final AnimationDefinition ESCUCHAR = animar(5.5F, false,
            "torso", "0.6 10 0 0 | 1.7 14 -16 0 | 3 14 18 0 | 4.2 16 -10 0 | 5.5 16 0 0", "cabeza", "0.6 6 0 16 | 1.7 8 -34 22 | 3 8 36 -22 | 4.2 10 -20 24 | 5.5 10 0 0",
            "brazoD", "0.6 -110 0 26 | 1.7 -124 0 30 | 5.5 -124 0 30", "codoD", "0.6 -20 0 0 | 5.5 -20 0 0", "brazoI", "0.6 -70 0 -30 | 1.7 -80 0 -36 | 5.5 -80 0 -36", "codoI", "0.6 -30 0 0 | 5.5 -30 0 0", "musloD", "0.6 -14 0 4 | 5.5 -14 0 4", "piernaD", "0.6 20 0 0 | 5.5 20 0 0");
    /** Baja el hacha, se apoya en ella y respira. */
    private static final AnimationDefinition CONFIADO = animar(3, true,
            "torso", "0 24 0 0 | 1.5 30 0 0 | 3 24 0 0", "cabeza", "0 26 0 0 | 1.5 32 0 4 | 3 26 0 0", "brazoD", "0 -10 0 8 | 1.5 -6 0 8 | 3 -10 0 8", "codoD", "0 10 0 0 | 3 10 0 0", "hacha", "0 -60 0 0 | 3 -60 0 0", "brazoI", "0 14 0 -4 | 1.5 20 0 -4 | 3 14 0 -4", "codoI", "0 24 0 0 | 3 24 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 26 0 0 | 1.15 32 0 0 | 1.3 -24 0 0 | 1.9 -20 0 0", "cabeza", "0.35 20 26 0 | 0.6 20 -26 0 | 0.85 22 26 0 | 1.15 28 0 0 | 1.3 -30 0 0 | 1.9 -26 0 0",
            "brazoD", "0.5 -40 0 -10 | 1.15 -44 0 -14 | 1.3 -70 0 70 | 1.9 -66 0 64", "brazoI", "0.5 -126 0 20 | 1.15 -130 0 24 | 1.3 -40 0 -70 | 1.9 -36 0 -64", "codoI", "0.5 -40 0 0 | 1.15 -46 0 0 | 1.3 10 0 0 | 1.9 10 0 0");

    private final ModelPart orejaD, orejaI, oyeD, oyeI, heridas, luz;

    VerdugoModelo(ResourceManager recursos) {
        super("verdugo", recursos);
        postura("torso", 9, 0, 0);
        postura("cabeza", 4, 0, 5);
        postura("brazoD", -28, 0, 12);
        postura("codoD", -36, 0, 0);
        postura("hacha", 62, 0, 0);
        postura("brazoI", -24, 0, -12);
        postura("codoI", -40, 0, 0);
        postura("musloD", -8, 0, 3);
        postura("piernaD", 12, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -3);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -10, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -6 : 7, 0, 0);
        postura("faldon7", 0, 0, 7);
        postura("faldon8", 0, 0, -7);
        hondo = 3.2F;
        escala = 1.1F;
        orejaD = hueso("orejaD");
        orejaI = hueso("orejaI");
        oyeD = hueso("oyeD");
        oyeI = hueso("oyeI");
        heridas = hueso("heridas");
        luz = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> SEGAR;
            case ATAQUE_LARGO -> RAJAR;
            case ATAQUE_IMPARABLE -> SENTENCIA;
            case CONJURAR -> ESCUCHAR;
            case ESCRIBIR -> CONFIADO;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Verdugo e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        // ladea la cabeza: es la oreja lo que vuelve hacia él
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza * 0.5F, inclinacion);
        boolean vive = e.isAlive(), escucha = vive && e.escuchando(), confiado = vive && e.confiado();
        float gira = !vive || confiado ? 0 : escucha ? 0.55F : 0.22F, prisa = escucha ? 0.35F : 0.09F;
        orejaD.yRot += Mth.sin(edad * prisa) * gira;
        orejaI.yRot += Mth.sin(edad * prisa * 1.3F + 2) * gira;
        orejaD.zRot += confiado ? -0.6F : Mth.sin(edad * prisa * 0.7F) * gira * 0.4F;
        orejaI.zRot += confiado ? 0.6F : Mth.sin(edad * prisa * 0.8F + 1) * gira * 0.4F;
        float grande = escucha ? 1.06F + (e.atento() ? 0.16F : 0) : 1;
        orejaD.xScale = orejaD.yScale = orejaD.zScale = orejaI.xScale = orejaI.yScale = orejaI.zScale = grande;
        oyeD.visible = oyeI.visible = vive && !confiado;
        oyeD.yScale = oyeD.zScale = oyeI.yScale = oyeI.zScale = escucha ? 1.7F + Mth.sin(edad * 0.8F) * 0.3F : 1;
        heridas.visible = confiado;
        if (vive) luz.xScale = luz.yScale = confiado ? 1.25F + Mth.sin(edad * 0.3F) * 0.1F : 0.85F;
    }
}
