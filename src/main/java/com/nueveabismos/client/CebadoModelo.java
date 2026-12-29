package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Cebado;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Anda bamboleándose, con la barriga siempre un poco por detrás de él. Al hincharse crece a golpes, y solo le quedan en pie las piernas. */
final class CebadoModelo extends EnemigoModelo<Cebado> {
    private static final AnimationDefinition REPOSO = animar(3, true,
            "torso", "0 0 0 0 | 1.5 2 0 1 | 3 0 0 0", "cabeza", "0 0 0 -4 | 1.5 5 0 4 | 3 0 0 -4",
            "brazoD", "0 0 0 0 | 1.5 0 0 5 | 3 0 0 0", "brazoI", "0 0 0 0 | 1.5 0 0 -5 | 3 0 0 0");
    private static final AnimationDefinition CAMINAR = animar(1, true,
            "torso", "0 0 6 -7 | 0.25 3 0 0 | 0.5 0 -6 7 | 0.75 3 0 0 | 1 0 6 -7", "cabeza", "0 0 -4 6 | 0.5 0 4 -6 | 1 0 -4 6",
            "musloD", "0 -26 0 0 | 0.25 0 0 0 | 0.5 26 0 0 | 0.75 0 0 0 | 1 -26 0 0", "musloI", "0 26 0 0 | 0.25 0 0 0 | 0.5 -26 0 0 | 0.75 0 0 0 | 1 26 0 0",
            "piernaD", "0 4 0 0 | 0.5 6 0 0 | 0.75 34 0 0 | 1 4 0 0", "piernaI", "0 6 0 0 | 0.25 34 0 0 | 0.5 4 0 0 | 1 6 0 0",
            "brazoD", "0 14 0 4 | 0.5 -14 0 8 | 1 14 0 4", "brazoI", "0 -14 0 -8 | 0.5 14 0 -4 | 1 -14 0 -8");
    /** Coge aire hacia atrás y mete la barriga en 1.2 s (tick 24). */
    private static final AnimationDefinition PANZAZO = animar(2.2F, false,
            "torso", "0.5 14 0 0 | 1.05 24 0 0 | 1.2 -24 0 0 | 1.6 -18 0 0", "cabeza", "1.05 -16 0 0 | 1.2 20 0 0 | 1.6 16 0 0",
            "brazoD", "0.5 20 0 30 | 1.05 30 0 44 | 1.2 40 0 70 | 1.6 30 0 60", "brazoI", "0.5 20 0 -30 | 1.05 30 0 -44 | 1.2 40 0 -70 | 1.6 30 0 -60",
            "musloD", "1.05 -20 0 0 | 1.2 16 0 0", "musloI", "1.05 -20 0 0 | 1.2 -20 0 0 | 1.6 -14 0 0", "piernaD", "1.05 34 0 0 | 1.2 4 0 0", "piernaI", "1.05 34 0 0 | 1.2 16 0 0");
    /** Se agacha, salta en 1.1 s (tick 22) y cae sentado en 1.7 s (tick 34). */
    private static final AnimationDefinition SENTADA = animar(3.3F, false,
            "torso", "0.5 20 0 0 | 1 30 0 0 | 1.15 -14 0 0 | 1.6 -10 0 0 | 1.7 16 0 0 | 2.5 12 0 0", "cabeza", "1 -20 0 0 | 1.15 -30 0 0 | 1.7 20 0 0 | 2.5 16 0 0",
            "brazoD", "1 40 0 20 | 1.15 -100 0 60 | 1.6 -120 0 70 | 1.7 10 0 40 | 2.5 6 0 30", "brazoI", "1 40 0 -20 | 1.15 -100 0 -60 | 1.6 -120 0 -70 | 1.7 10 0 -40 | 2.5 6 0 -30",
            "musloD", "1 -46 0 0 | 1.15 10 0 0 | 1.5 -50 0 10 | 1.7 -84 0 16 | 2.5 -80 0 16", "musloI", "1 -46 0 0 | 1.15 10 0 0 | 1.5 -50 0 -10 | 1.7 -84 0 -16 | 2.5 -80 0 -16",
            "piernaD", "1 80 0 0 | 1.15 10 0 0 | 1.7 14 0 0 | 2.5 14 0 0", "piernaI", "1 80 0 0 | 1.15 10 0 0 | 1.7 14 0 0 | 2.5 14 0 0");
    /** Arcadas cada vez mayores, y lo echa todo en 1.4 s (tick 28). */
    private static final AnimationDefinition ARCADA = animar(2.7F, false,
            "torso", "0.3 -8 0 0 | 0.5 6 0 0 | 0.7 -12 0 0 | 0.9 6 0 0 | 1.25 -22 0 0 | 1.4 34 0 0 | 2 30 0 0", "cabeza", "0.3 -20 0 0 | 0.5 6 0 0 | 0.7 -26 0 0 | 0.9 6 0 0 | 1.25 -40 0 0 | 1.4 -14 0 0 | 2 -12 0 0",
            "brazoD", "0.5 -40 0 -14 | 1.25 -60 0 -24 | 1.4 30 0 40 | 2 26 0 34", "brazoI", "0.5 -40 0 14 | 1.25 -60 0 24 | 1.4 30 0 -40 | 2 26 0 -34", "codoD", "0.5 -40 0 0 | 1.25 -50 0 0 | 1.4 0 0 0", "codoI", "0.5 -40 0 0 | 1.25 -50 0 0 | 1.4 0 0 0");
    private static final AnimationDefinition HINCHARSE = animar(0.4F, true,
            "torso", "0 -10 0 -3 | 0.1 -8 0 3 | 0.2 -10 0 -3 | 0.3 -8 0 3 | 0.4 -10 0 -3", "cabeza", "0 -30 6 0 | 0.2 -30 -6 0 | 0.4 -30 6 0",
            "brazoD", "0 -30 0 60 | 0.2 -40 0 70 | 0.4 -30 0 60", "brazoI", "0 -40 0 -70 | 0.2 -30 0 -60 | 0.4 -40 0 -70");
    private static final AnimationDefinition ATURDIDO = animar(1.6F, true,
            "torso", "0 22 -4 -4 | 0.8 26 4 4 | 1.6 22 -4 -4", "cabeza", "0 24 0 -12 | 0.8 28 0 12 | 1.6 24 0 -12", "brazoD", "0 -20 0 -10 | 1.6 -20 0 -10", "brazoI", "0 -20 0 10 | 1.6 -20 0 10",
            "musloD", "0 -30 0 8 | 1.6 -30 0 8", "musloI", "0 -30 0 -8 | 1.6 -30 0 -8", "piernaD", "0 60 0 0 | 1.6 60 0 0", "piernaI", "0 60 0 0 | 1.6 60 0 0");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -18 12 8 | 0.4 -8 6 4", "cabeza", "0.12 -20 0 14", "brazoD", "0.12 -40 0 40", "brazoI", "0.12 -40 0 -40");
    private static final AnimationDefinition SURGIR = animar(1.2F, false, "torso", "0.1 40 0 0 | 0.6 24 8 6 | 0.9 -8 0 0", "brazoD", "0.1 -150 0 0 | 0.7 -60 0 20", "brazoI", "0.1 -150 0 0 | 0.7 -80 0 -20", "cabeza", "0.5 -20 0 0");
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -7 8 4", "cabeza", "0.06 -10 -14 10");
    /** Las piernas solas dan un par de pasos sin saber adónde ir, y se caen. */
    private static final AnimationDefinition MUERTE = animar(1.8F, false,
            "root", "0.7 0 0 0 | 1 -30 0 0 | 1.15 -90 0 0 | 1.8 -90 0 0", "musloD", "0.15 -30 0 0 | 0.35 24 0 0 | 0.55 -20 0 0 | 0.8 0 0 0 | 1.8 0 0 0", "musloI", "0.15 24 0 0 | 0.35 -30 0 0 | 0.55 20 0 0 | 0.8 0 0 0 | 1.8 0 0 0");

    private static final float[][] SUELAS = {{0, 1.3F, 2.6F}, {0, 1.3F, -5.4F}}, CAIDO = {{0, 1.3F, 0}, {0, 0, 4.4F}, {0, 0, -4.4F}};

    private final ModelPart cadera, cabeza, torso, barriga, luz;
    private final ModelPart[] pies, piernas;

    CebadoModelo(ResourceManager recursos) {
        super("cebado", recursos);
        postura("brazoD", -10, 0, 34);
        postura("brazoI", -10, 0, -34);
        postura("codoD", -26, 0, -12);
        postura("codoI", -26, 0, 12);
        postura("musloD", -3, 0, 3);
        postura("musloI", 3, 0, -3);
        postura("embudo", -8, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -10 : 9, 0, 0);
        postura("faldon7", 0, 0, 9);
        postura("faldon8", 0, 0, -9);
        hondo = 0.7F;
        cadera = hueso("cadera");
        cabeza = hueso("cabeza");
        torso = hueso("torso");
        barriga = hueso("barriga");
        luz = hueso("luz");
        pies = new ModelPart[] {hueso("pieD"), hueso("pieI")};
        piernas = new ModelPart[] {pies[0], pies[1], hueso("musloD"), hueso("musloI")};
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PANZAZO;
            case ATAQUE_IMPARABLE -> SENTADA;
            case ATAQUE_LARGO -> ARCADA;
            case CAMBIAR -> HINCHARSE;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Cebado e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -35, 35) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -20, 20) * Mth.DEG_TO_RAD;
        float desfase = desfase(e);
        animateWalk(CAMINAR, paso + desfase, fuerzaPaso, 1.4F, 2.8F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? MUERTE : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal(), a == Accion.TAMBALEO ? 2 : muerto ? 1 : 4);
        torso.visible = !muerto;
        if (muerto) apoyar(root(), piernas, CAIDO);
        else if (e.onGround()) cadera.y -= hundido(pies, SUELAS);
        float t = e.tiempoAccion() + edad - e.tickCount;
        // respira con toda la barriga; al hincharse crece a tirones hasta no caber en las cuerdas
        float k = 1 + Mth.sin(edad * 0.1F + desfase) * 0.015F;
        if (a == Accion.CAMBIAR) k += 0.42F * Mth.clamp(t / Cebado.TICKS_HINCHAR, 0, 1) + Mth.sin(t * (0.5F + t * 0.012F)) * 0.04F;
        if (a == Accion.ATAQUE_LARGO) k += t < 28 ? 0.12F * t / 28 : -0.06F;
        barriga.xScale = k;
        barriga.yScale = 1 + (k - 1) * 0.55F;
        barriga.zScale = 1 + (k - 1) * 1.15F;
        luz.xScale = luz.yScale = a == Accion.CAMBIAR ? 1.1F + Mth.sin(t * 0.9F) * 0.15F : 1;
        if (lejos) return;
        moverRopa(e, edad, fuerzaPaso);
        moverFaldones(edad);
        barriga.zRot += lado * 0.12F;
        barriga.xRot -= atras * 0.06F;
    }
}
