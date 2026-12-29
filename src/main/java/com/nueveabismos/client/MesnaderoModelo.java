package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Mesnadero;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Medio tabardo de cada ejército. La costura solo se le enciende mientras pelea del otro lado. */
final class MesnaderoModelo extends OlvidadoModelo<Mesnadero> {
    /** Levanta la espada y la baja en 0.9 s (tick 18). */
    private static final AnimationDefinition TAJO = animar(1.7F, false,
            "torso", "0.35 -10 24 0 | 0.77 -16 34 0 | 0.9 26 -24 0 | 1.25 24 -28 0", "cabeza", "0.77 8 -28 0 | 0.9 -14 18 0 | 1.25 -12 22 0",
            "brazoD", "0.35 -120 0 26 | 0.77 -150 0 30 | 0.9 -50 0 -14 | 1.25 -40 0 -18", "codoD", "0.35 -30 0 0 | 0.77 -46 0 0 | 0.9 30 0 0 | 1.25 26 0 0", "espada", "0.77 -26 0 0 | 0.9 26 0 0 | 1.25 24 0 0",
            "brazoI", "0.77 -26 0 -8 | 0.9 26 0 -24 | 1.25 22 0 -22", "musloD", "0.77 8 0 0 | 0.9 -28 0 0 | 1.25 -26 0 0", "piernaD", "0.9 24 0 0 | 1.25 22 0 0", "musloI", "0.9 16 0 0 | 1.25 14 0 0");
    /** Con el escudo en 0.75 s (tick 15) y con el filo en 1.45 s (tick 29). */
    private static final AnimationDefinition ESCUDO_Y_FILO = animar(2.2F, false,
            "torso", "0.3 -4 -24 0 | 0.64 -6 -34 0 | 0.75 16 30 0 | 1 4 40 0 | 1.32 -8 46 0 | 1.45 20 -34 0 | 1.8 18 -38 0", "cabeza", "0.64 0 26 0 | 0.75 -8 -24 0 | 1.32 0 -36 0 | 1.45 -10 26 0 | 1.8 -10 30 0",
            "brazoI", "0.3 -20 0 -40 | 0.64 -10 0 -54 | 0.75 -56 0 14 | 1 -46 0 10 | 1.45 20 0 -26 | 1.8 18 0 -24", "codoI", "0.64 -30 0 0 | 0.75 20 0 0 | 1 10 0 0",
            "brazoD", "0.75 20 0 20 | 1 -40 0 50 | 1.32 -60 0 72 | 1.45 -56 0 -14 | 1.8 -46 0 -24", "codoD", "1.32 -30 0 0 | 1.45 36 0 0 | 1.8 30 0 0", "espada", "1.32 0 0 0 | 1.45 26 0 0 | 1.8 22 0 0",
            "musloI", "0.75 -26 0 0 | 1 -20 0 0 | 1.45 14 0 0 | 1.8 12 0 0", "piernaI", "0.75 22 0 0 | 1 18 0 0 | 1.45 8 0 0", "musloD", "0.75 14 0 0 | 1.45 -28 0 0 | 1.8 -26 0 0", "piernaD", "1.45 24 0 0 | 1.8 22 0 0");

    private final ModelPart luz;

    MesnaderoModelo(ResourceManager recursos) {
        super("mesnadero", recursos);
        postura("torso", 9, -8, 0);
        postura("cabeza", 0, 8, 3);
        postura("brazoD", 4, 0, 10);
        postura("codoD", -46, 0, 0);
        postura("espada", -10, 0, 0);
        postura("brazoI", -26, 0, -8);
        postura("codoI", -58, 0, 0);
        postura("musloD", -10, 0, 3);
        postura("piernaD", 14, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 6, 0, -3);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -12, 0, 0);
        luz = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> ESCUDO_Y_FILO;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Mesnadero e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        luz.visible = e.isAlive() && e.pasado();
        luz.xScale = 1.2F + Mth.sin(edad * 0.4F) * 0.3F;
        luz.yScale = 1;
        luz.zScale = 1.5F;
    }
}
