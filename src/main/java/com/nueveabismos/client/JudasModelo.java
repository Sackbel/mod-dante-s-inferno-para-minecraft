package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Judas;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Por delante, uno que llora y pide perdón; por detrás, otra cara muy contenta y el cuchillo, que solo ve el otro hermano. */
final class JudasModelo extends OlvidadoModelo<Judas> {
    /** Con la izquierda, de abajo arriba, en 0.85 s (tick 17). */
    private static final AnimationDefinition TAJO = animar(1.7F, false,
            "torso", "0.35 8 -28 0 | 0.72 10 -38 0 | 0.85 14 32 0 | 1.2 12 36 0", "cabeza", "0.72 -4 30 0 | 0.85 -8 -22 0 | 1.2 -8 -24 0", "brazoI", "0.35 10 0 -50 | 0.72 16 0 -70 | 0.85 -80 0 24 | 1.2 -90 0 34", "codoI", "0.72 -40 0 0 | 0.85 6 0 0 | 1.2 4 0 0",
            "brazoD", "0.72 -40 0 10 | 0.85 20 0 30", "musloI", "0.72 14 0 0 | 0.85 -26 0 0 | 1.2 -24 0 0", "piernaI", "0.85 22 0 0 | 1.2 20 0 0", "musloD", "0.85 16 0 0 | 1.2 14 0 0");
    /** Ida en 0.75 s (tick 15) y vuelta en 1.4 s (tick 28). */
    private static final AnimationDefinition DOS_TAJOS = animar(2.2F, false,
            "torso", "0.3 4 -30 0 | 0.62 6 -40 0 | 0.75 16 30 0 | 1 12 42 0 | 1.28 8 48 0 | 1.4 18 -30 0 | 1.7 16 -36 0", "cabeza", "0.62 0 30 0 | 0.75 -8 -20 0 | 1.28 -4 -36 0 | 1.4 -8 22 0 | 1.7 -8 26 0",
            "brazoI", "0.3 -60 0 -50 | 0.62 -70 0 -74 | 0.75 -70 0 20 | 1 -80 0 40 | 1.28 -86 0 46 | 1.4 -70 0 -46 | 1.7 -56 0 -60", "codoI", "0.62 -40 0 0 | 0.75 4 0 0 | 1 -40 0 0 | 1.28 -56 0 0 | 1.4 4 0 0 | 1.7 0 0 0", "brazoD", "0.75 20 0 34 | 1.28 -20 0 20 | 1.4 24 0 40",
            "musloI", "0.75 -24 0 0 | 1.28 -8 0 0 | 1.4 14 0 0", "piernaI", "0.75 20 0 0 | 1.4 10 0 0", "musloD", "0.75 14 0 0 | 1.28 6 0 0 | 1.4 -26 0 0 | 1.7 -24 0 0", "piernaD", "1.4 22 0 0 | 1.7 20 0 0");
    /** El cuchillo arriba, con las dos manos, y abajo en 1.2 s (tick 24). */
    private static final AnimationDefinition PUNALADA = animar(2.7F, false,
            "torso", "0.3 -12 0 0 | 1.05 -24 0 0 | 1.2 44 0 0 | 1.7 40 0 0", "cabeza", "1.05 14 0 10 | 1.2 -24 0 0 | 1.7 -20 0 0", "brazoI", "0.3 -130 0 6 | 1.05 -172 0 10 | 1.2 -50 0 10 | 1.7 -46 0 10", "codoI", "0.3 -40 0 0 | 1.05 -60 0 0 | 1.2 6 0 0 | 1.7 4 0 0", "manoI", "0.3 80 0 0 | 1.05 96 0 0 | 1.2 90 0 0 | 1.7 86 0 0",
            "brazoD", "0.3 -120 0 -6 | 1.05 -160 0 -10 | 1.2 -46 0 -12 | 1.7 -42 0 -12", "codoD", "1.05 -60 0 0 | 1.2 4 0 0", "musloD", "1.2 -36 0 0 | 1.7 -34 0 0", "piernaD", "1.2 40 0 0 | 1.7 38 0 0", "musloI", "1.2 20 0 0 | 1.7 18 0 0", "piernaI", "1.2 20 0 0 | 1.7 18 0 0");
    /** De rodillas, con la derecha tendida y la izquierda escondida a la espalda. */
    private static final AnimationDefinition RUEGO = animar(1.6F, true,
            "torso", "0 14 0 0 | 0.8 20 0 0 | 1.6 14 0 0", "cabeza", "0 -30 8 6 | 0.4 -26 -6 0 | 0.8 -32 -8 -6 | 1.2 -26 6 0 | 1.6 -30 8 6", "brazoD", "0 -60 0 -8 | 0.8 -70 0 -12 | 1.6 -60 0 -8", "codoD", "0 10 0 0 | 0.8 18 0 0 | 1.6 10 0 0", "manoD", "0 -50 0 0 | 1.6 -50 0 0",
            "brazoI", "0 62 0 30 | 0.8 58 0 32 | 1.6 62 0 30", "codoI", "0 -76 0 40 | 0.8 -80 0 40 | 1.6 -76 0 40", "musloD", "0 -6 0 4 | 1.6 -6 0 4", "piernaD", "0 82 0 0 | 1.6 82 0 0", "pieD", "0 40 0 0 | 1.6 40 0 0", "musloI", "0 -8 0 -4 | 1.6 -8 0 -4", "piernaI", "0 82 0 0 | 1.6 82 0 0", "pieI", "0 40 0 0 | 1.6 40 0 0");

    private final ModelPart ojos, filo, soga, bolsa;

    JudasModelo(ResourceManager recursos) {
        super("judas", recursos);
        postura("torso", 14, 8, 0);
        postura("cabeza", -6, -8, -5);
        postura("brazoD", -34, 0, 8);
        postura("codoD", -40, 0, 0);
        postura("brazoI", 10, 0, -14);
        postura("codoI", -40, 0, 0);
        postura("musloD", -12, 0, 3);
        postura("piernaD", 18, 0, 0);
        postura("pieD", -6, 0, 0);
        postura("musloI", 6, 0, -3);
        postura("piernaI", 10, 0, 0);
        postura("pieI", -14, 0, 0);
        ojos = hueso("ojos");
        filo = hueso("filo");
        soga = hueso("soga");
        bolsa = hueso("bolsa");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> DOS_TAJOS;
            case ATAQUE_LARGO -> PUNALADA;
            case CONJURAR -> RUEGO;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Judas e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        // la cara de atrás solo mira cuando la otra miente; el cuchillo brilla entonces y al clavarlo
        boolean miente = e.isAlive() && (e.rogando() || e.accion() == Accion.ATAQUE_LARGO);
        ojos.visible = filo.visible = miente;
        filo.xScale = filo.zScale = 1 + Mth.sin(edad * 0.5F) * 0.3F;
        soga.yRot += Mth.sin(edad * 0.06F) * 0.08F;
        bolsa.xRot += atras * 0.3F;
        bolsa.zRot += lado * 0.5F + Mth.sin(edad * 0.09F) * 0.05F;
    }
}
