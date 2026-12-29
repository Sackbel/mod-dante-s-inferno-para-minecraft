package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Furioso;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Un cuerpo que tira de dos puños demasiado grandes. Con la ira se le abre la brasa del pecho, se yergue y tiembla. */
final class FuriosoModelo extends OlvidadoModelo<Furioso> {
    /** Voltea el puño por encima del hombro y lo descarga en 0.9 s (tick 18). */
    private static final AnimationDefinition PUNETAZO = animar(1.6F, false,
            "torso", "0.35 -16 34 0 | 0.78 -22 44 0 | 0.9 36 -34 0 | 1.15 34 -38 0", "cabeza", "0.78 8 -34 0 | 0.9 -26 26 0 | 1.15 -24 28 0",
            "brazoD", "0.35 -100 0 40 | 0.78 -136 0 56 | 0.9 -64 0 -18 | 1.15 -52 0 -26", "codoD", "0.35 -60 0 0 | 0.78 -84 0 0 | 0.9 24 0 0 | 1.15 20 0 0",
            "brazoI", "0.78 -34 0 -14 | 0.9 42 0 -30 | 1.15 38 0 -28", "codoI", "0.78 -50 0 0 | 0.9 -20 0 0",
            "musloD", "0.78 12 0 0 | 0.9 -34 0 0 | 1.15 -32 0 0", "piernaD", "0.9 28 0 0 | 1.15 26 0 0", "musloI", "0.78 -12 0 0 | 0.9 24 0 0 | 1.15 22 0 0");
    /** Derecha en 0.7 s (tick 14) e izquierda en 1.3 s (tick 26), a la altura de la cara. */
    private static final AnimationDefinition UNO_DOS = animar(2, false,
            "torso", "0.3 0 34 0 | 0.6 0 42 0 | 0.7 22 -38 0 | 0.9 16 -44 0 | 1.2 8 -52 0 | 1.3 24 42 0 | 1.55 22 46 0", "cabeza", "0.6 -4 -34 0 | 0.7 -18 30 0 | 1.2 -10 42 0 | 1.3 -18 -34 0 | 1.55 -18 -36 0",
            "brazoD", "0.3 -40 0 36 | 0.6 -30 0 48 | 0.7 -92 0 -10 | 0.9 -78 0 -14 | 1.3 10 0 24 | 1.55 10 0 22", "codoD", "0.6 -96 0 0 | 0.7 16 0 0 | 0.9 0 0 0 | 1.3 -70 0 0 | 1.55 -66 0 0",
            "brazoI", "0.7 10 0 -24 | 0.9 -20 0 -36 | 1.2 -30 0 -50 | 1.3 -94 0 10 | 1.55 -84 0 14", "codoI", "0.7 -70 0 0 | 1.2 -100 0 0 | 1.3 16 0 0 | 1.55 8 0 0",
            "musloD", "0.7 -24 0 0 | 1.3 16 0 0 | 1.55 14 0 0", "piernaD", "0.7 18 0 0 | 1.3 6 0 0", "musloI", "0.7 14 0 0 | 1.3 -28 0 0 | 1.55 -26 0 0", "piernaI", "1.3 22 0 0 | 1.55 20 0 0");
    /** Dos ahogados a golpes: se turnan para dar y para encajar. */
    private static final AnimationDefinition RENIR = animar(1.3F, true,
            "torso", "0 4 38 0 | 0.15 24 -36 0 | 0.4 10 -40 0 | 0.6 -18 10 10 | 0.8 6 -44 0 | 0.95 24 38 0 | 1.15 -16 -6 -10 | 1.3 4 38 0", "cabeza", "0 0 -30 0 | 0.15 -20 26 0 | 0.6 -24 20 14 | 0.95 -20 -28 0 | 1.15 -22 -20 -14 | 1.3 0 -30 0",
            "brazoD", "0 -44 0 50 | 0.15 -92 0 -10 | 0.4 -60 0 0 | 0.6 -30 0 40 | 0.95 0 0 26 | 1.3 -44 0 50", "codoD", "0 -96 0 0 | 0.15 14 0 0 | 0.6 -60 0 0 | 1.3 -96 0 0",
            "brazoI", "0 0 0 -26 | 0.6 -30 0 -40 | 0.8 -44 0 -50 | 0.95 -92 0 10 | 1.15 -40 0 -30 | 1.3 0 0 -26", "codoI", "0 -60 0 0 | 0.8 -96 0 0 | 0.95 14 0 0 | 1.15 -50 0 0 | 1.3 -60 0 0",
            "musloD", "0 10 0 0 | 0.15 -22 0 0 | 0.95 14 0 0 | 1.3 10 0 0", "musloI", "0 -12 0 0 | 0.15 14 0 0 | 0.95 -24 0 0 | 1.3 -12 0 0");

    private final ModelPart brasa, ojos, quijada, torso;

    FuriosoModelo(ResourceManager recursos) {
        super("furioso", recursos);
        postura("torso", 20, 0, 0);
        postura("cabeza", -14, 0, 4);
        postura("brazoD", -16, 0, 12);
        postura("brazoI", -10, 0, -12);
        postura("quijada", 14, 0, 0);
        brasa = hueso("luz");
        ojos = hueso("ojos");
        quijada = hueso("quijada");
        torso = hueso("torso");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PUNETAZO;
            case ATAQUE_DOBLE -> UNO_DOS;
            case DISPUTAR -> RENIR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Furioso e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        int ira = e.enzarzado() ? Furioso.IRA_MAXIMA : e.ira();
        boolean muerto = e.muerte.isStarted();
        float late = Mth.sin(edad * (0.12F + 0.14F * ira) + e.getId());
        // la brasa: un rescoldo en calma, el pecho entero al máximo
        brasa.xScale = brasa.yScale = muerto ? Math.max(0.05F, 0.5F - e.muerte.getAccumulatedTime() / 1600F) : 0.42F + 0.22F * ira + late * (0.03F + 0.02F * ira);
        brasa.zScale = muerto ? 1 : 1 + 0.7F * ira;
        ojos.visible = !muerto;
        ojos.xScale = ojos.yScale = 0.7F + 0.22F * ira;
        if (muerto) return;
        quijada.xRot += 0.16F * ira + Math.max(0, late) * 0.08F * ira;
        if (ira == Furioso.IRA_MAXIMA) torso.zRot += Mth.sin(edad * 2.1F) * 0.025F;
    }
}
