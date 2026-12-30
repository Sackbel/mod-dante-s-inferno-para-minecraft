package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Impostor;
import com.nueveabismos.juego.Hermano;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Un muñeco de madera con la ropa y la careta de uno de los hermanos. Imita sus golpes, pero a tirones y sin saber acabarlos. */
final class ImpostorModelo extends OlvidadoModelo<Impostor> {
    /** El mazo por encima de la cabeza y al suelo en 1.2 s (tick 24); después se va detrás de él. */
    private static final AnimationDefinition MAZAZO = animar(2.7F, false,
            "torso", "0.4 -12 14 0 | 0.6 -22 8 0 | 1.06 -28 6 0 | 1.2 48 -6 0 | 1.5 54 -4 6 | 1.8 40 10 -8 | 2.1 46 -6 6 | 2.35 20 4 0", "cabeza", "0.6 -6 0 0 | 1.06 6 0 0 | 1.2 -30 0 0 | 1.5 -34 0 10 | 1.8 -20 0 -14 | 2.1 -28 0 8",
            "brazoD", "0.4 -90 0 20 | 0.6 -160 0 10 | 1.06 -176 0 8 | 1.2 -46 0 -8 | 1.5 -40 0 -8 | 1.8 -46 0 4 | 2.1 -40 0 -4", "codoD", "0.6 -40 0 0 | 1.06 -58 0 0 | 1.2 8 0 0 | 2.1 6 0 0",
            "brazoI", "0.4 -80 0 10 | 0.6 -150 0 18 | 1.06 -166 0 20 | 1.2 -50 0 22 | 1.5 -44 0 20 | 1.8 10 0 -40 | 2.1 -20 0 -30", "codoI", "0.6 -44 0 0 | 1.06 -60 0 0 | 1.2 0 0 0 | 1.8 -20 0 0",
            "musloD", "1.06 10 0 0 | 1.2 -30 0 0 | 1.5 -30 0 0 | 1.8 10 0 0 | 2.1 -16 0 0", "piernaD", "1.06 10 0 0 | 1.2 26 0 0 | 1.5 26 0 0 | 1.8 20 0 0 | 2.1 20 0 0", "musloI", "1.2 18 0 0 | 1.5 16 0 0 | 1.8 -26 0 0 | 2.1 8 0 0", "piernaI", "1.2 14 0 0 | 1.8 30 0 0 | 2.1 10 0 0");
    /** De fuera adentro en 0.7 s (tick 14) y de vuelta en 1.35 s (tick 27). */
    private static final AnimationDefinition DOS_TAJOS = animar(2.4F, false,
            "torso", "0.3 -8 36 0 | 0.58 -10 48 0 | 0.7 20 -36 0 | 0.95 16 -52 0 | 1.23 10 -58 0 | 1.35 22 34 0 | 1.6 20 46 0", "cabeza", "0.58 4 -36 0 | 0.7 -10 24 0 | 1.23 -4 42 0 | 1.35 -12 -24 0 | 1.6 -10 -30 0",
            "brazoD", "0.3 -70 0 50 | 0.58 -80 0 76 | 0.7 -70 0 -24 | 0.95 -80 0 -44 | 1.23 -88 0 -50 | 1.35 -70 0 50 | 1.6 -50 0 70", "codoD", "0.3 -40 0 0 | 0.58 -52 0 0 | 0.7 0 0 0 | 0.95 -46 0 0 | 1.23 -60 0 0 | 1.35 6 0 0 | 1.6 0 0 0",
            "brazoI", "0.58 -20 0 -30 | 0.7 26 0 -40 | 1.23 -40 0 -20 | 1.35 20 0 -50 | 1.6 26 0 -56", "codoI", "0.58 -50 0 0 | 0.7 -20 0 0 | 1.23 -60 0 0 | 1.35 -10 0 0",
            "musloD", "0.58 12 0 0 | 0.7 -26 0 0 | 1.23 -10 0 0 | 1.35 16 0 0 | 1.6 14 0 0", "piernaD", "0.7 20 0 0 | 1.35 10 0 0", "musloI", "0.58 -8 0 0 | 0.7 14 0 0 | 1.23 8 0 0 | 1.35 -28 0 0 | 1.6 -26 0 0", "piernaI", "0.7 8 0 0 | 1.35 24 0 0 | 1.6 22 0 0");

    private final ModelPart[] deUno, deOtro;
    private final ModelPart luz, testa;

    ImpostorModelo(ResourceManager recursos) {
        super("impostor", recursos);
        postura("torso", 4, -10, 0);
        postura("cabeza", 0, 8, 7);
        postura("brazoD", -26, 0, 12);
        postura("codoD", -44, 0, 0);
        postura("brazoI", -14, 0, -14);
        postura("codoI", -38, 0, 0);
        postura("musloD", 4, 0, 5);
        postura("piernaD", 8, 0, 0);
        postura("pieD", -8, 0, 0);
        postura("musloI", -14, 0, -5);
        postura("piernaI", 14, 0, 0);
        postura("pieI", -2, 0, 0);
        deUno = new ModelPart[] {hueso("pechoA"), hueso("mazoA"), hueso("caretaA")};
        deOtro = new ModelPart[] {hueso("pechoB"), hueso("hozB"), hueso("caretaB")};
        luz = hueso("luz");
        testa = hueso("cabeza");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE_LARGO -> MAZAZO;
            case ATAQUE_DOBLE -> DOS_TAJOS;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Impostor e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        boolean campanero = e.copia() == Hermano.CAMPANERO;
        for (ModelPart p : deUno) p.visible = campanero;
        for (ModelPart p : deOtro) p.visible = !campanero;
        if (!e.conCareta()) deUno[2].visible = deOtro[2].visible = false;
        luz.visible = e.isAlive();
        // de vez en cuando se le va la cabeza de lado, de golpe
        float tic = Mth.sin(edad * 0.09F + e.getId());
        if (tic > 0.93F && e.isAlive()) testa.zRot += (tic - 0.93F) * 5;
    }
}
