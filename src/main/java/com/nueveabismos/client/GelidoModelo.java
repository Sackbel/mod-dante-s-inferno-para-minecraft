package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Gelido;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;

/** Un caballero al que el hielo le ha crecido encima. Cuando se le parte, queda la malla podrida que había debajo. */
final class GelidoModelo extends OlvidadoModelo<Gelido> {
    /** De arriba abajo en 0.9 s (tick 18). */
    private static final AnimationDefinition TAJO = animar(1.8F, false,
            "torso", "0.35 -10 26 0 | 0.76 -16 36 0 | 0.9 30 -28 0 | 1.25 28 -32 0", "cabeza", "0.76 6 -28 0 | 0.9 -14 18 0 | 1.25 -12 20 0", "brazoD", "0.35 -110 0 36 | 0.76 -146 0 44 | 0.9 -44 0 -22 | 1.25 -36 0 -26", "codoD", "0.76 -46 0 0 | 0.9 14 0 0 | 1.25 10 0 0",
            "brazoI", "0.76 -20 0 -10 | 0.9 20 0 -26 | 1.25 16 0 -24", "musloD", "0.76 12 0 0 | 0.9 -24 0 0 | 1.25 -22 0 0", "piernaD", "0.9 20 0 0 | 1.25 18 0 0", "musloI", "0.9 14 0 0 | 1.25 12 0 0");
    /** Se encoge tras el escudo y pincha en 1.25 s (tick 25). */
    private static final AnimationDefinition ESTOCADA = animar(2.3F, false,
            "torso", "0.45 6 34 0 | 1.1 10 46 0 | 1.25 26 -34 0 | 1.6 24 -36 0", "cabeza", "1.1 -4 -40 0 | 1.25 -18 28 0 | 1.6 -16 30 0", "brazoD", "0.45 10 0 30 | 1.1 26 0 34 | 1.25 -78 0 -14 | 1.6 -74 0 -14", "codoD", "0.45 -66 0 0 | 1.1 -86 0 0 | 1.25 30 0 0 | 1.6 26 0 0", "manoD", "1.1 60 0 0 | 1.25 62 0 0 | 1.6 60 0 0",
            "brazoI", "0.45 -40 0 14 | 1.1 -46 0 18 | 1.25 24 0 -30 | 1.6 20 0 -28", "codoI", "1.1 -40 0 0 | 1.25 0 0 0", "musloD", "1.1 14 0 0 | 1.25 18 0 0 | 1.6 16 0 0", "musloI", "0.45 -16 0 0 | 1.1 -20 0 0 | 1.25 -40 0 0 | 1.6 -36 0 0", "piernaI", "1.1 30 0 0 | 1.25 40 0 0 | 1.6 36 0 0");

    private final ModelPart[] costras;
    private final ModelPart luz, ojos;

    GelidoModelo(ResourceManager recursos) {
        super("gelido", recursos);
        postura("torso", 6, -8, 0);
        postura("cabeza", 0, 8, 3);
        postura("brazoD", -24, 0, 12);
        postura("codoD", -42, 0, 0);
        postura("brazoI", -34, 0, -10);
        postura("codoI", -44, 0, 0);
        postura("musloD", 4, 0, 4);
        postura("piernaD", 8, 0, 0);
        postura("pieD", -8, 0, 0);
        postura("musloI", -12, 0, -4);
        postura("piernaI", 14, 0, 0);
        postura("pieI", -4, 0, 0);
        costras = serie("costra");
        luz = hueso("luz");
        ojos = hueso("ojos");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_LARGO -> ESTOCADA;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Gelido e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        for (ModelPart p : costras) p.visible = e.helado() && e.isAlive();
        // la herida del pecho solo se le ve sin hielo
        luz.visible = !e.helado();
        ojos.visible = e.isAlive();
    }
}
