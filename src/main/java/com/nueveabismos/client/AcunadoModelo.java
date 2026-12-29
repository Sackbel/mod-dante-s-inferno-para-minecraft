package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Cargado de hombros por el peso de la cabeza, que se le balancea como una moneda a punto de caer de canto. */
final class AcunadoModelo extends OlvidadoModelo<Acunado> {
    /** Echa atrás la moneda y la descarga en 1 s (tick 20). */
    private static final AnimationDefinition CABEZAZO = animar(1.7F, false,
            "torso", "0.4 -20 0 0 | 0.88 -32 0 0 | 1 48 0 0 | 1.3 42 0 0", "cabeza", "0.4 -20 0 0 | 0.88 -34 0 0 | 1 30 0 0 | 1.3 24 0 0",
            "brazoD", "0.4 30 0 24 | 0.88 46 0 34 | 1 30 0 40 | 1.3 24 0 34", "brazoI", "0.4 30 0 -24 | 0.88 46 0 -34 | 1 30 0 -40 | 1.3 24 0 -34",
            "codoD", "0.88 -50 0 0 | 1 0 0 0", "codoI", "0.88 -50 0 0 | 1 0 0 0",
            "musloD", "0.88 16 0 0 | 1 -34 0 0 | 1.3 -30 0 0", "piernaD", "0.88 6 0 0 | 1 28 0 0 | 1.3 24 0 0", "musloI", "0.88 -10 0 0 | 1 22 0 0 | 1.3 18 0 0");
    /** En cuclillas, a dos manos y mirando de reojo. */
    private static final AnimationDefinition RECOGER = animar(0.6F, true,
            "torso", "0 48 8 0 | 0.3 52 -8 0 | 0.6 48 8 0", "cabeza", "0 -34 -20 0 | 0.3 -30 24 0 | 0.6 -34 -20 0",
            "brazoD", "0 -74 0 -6 | 0.15 -40 0 -20 | 0.3 -74 0 14 | 0.6 -74 0 -6", "brazoI", "0 -74 0 -14 | 0.3 -74 0 6 | 0.45 -40 0 20 | 0.6 -74 0 -14",
            "codoD", "0 0 0 0 | 0.15 -70 0 0 | 0.3 0 0 0 | 0.6 0 0 0", "codoI", "0 0 0 0 | 0.3 0 0 0 | 0.45 -70 0 0 | 0.6 0 0 0",
            "musloD", "0 -84 0 8 | 0.6 -84 0 8", "musloI", "0 -60 0 -8 | 0.6 -60 0 -8", "piernaD", "0 104 0 0 | 0.6 104 0 0", "piernaI", "0 104 0 0 | 0.6 104 0 0", "pieI", "0 -30 0 0 | 0.6 -30 0 0");

    private final ModelPart moneda, ranura;

    AcunadoModelo(ResourceManager recursos) {
        super("acunado", recursos);
        postura("torso", 14, 0, 0);
        postura("cabeza", -10, 0, 5);
        moneda = hueso("cabeza");
        ranura = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> CABEZAZO;
            case CONJURAR -> RECOGER;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Acunado e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        if (e.muerte.isStarted()) return;
        moneda.zRot += Mth.sin(edad * 0.09F + e.getId()) * 0.05F + lado * 0.25F;
        // cuanto más lleva dentro, más le brilla la ranura
        ranura.yScale = 1 + 0.9F * e.fortuna() + Mth.sin(edad * 0.2F) * 0.15F;
        ranura.xScale = 1 + 0.06F * e.fortuna();
    }
}
