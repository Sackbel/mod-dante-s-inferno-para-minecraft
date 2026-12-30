package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Titiritero;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Un retablo que anda: el telón del pecho se echa mientras sostiene a alguien, y las crucetas de las manos no paran. */
final class TitiriteroModelo extends OlvidadoModelo<Titiritero> {
    /** La cruceta de fuera adentro en 1.1 s (tick 22). */
    private static final AnimationDefinition CRUCETA = animar(2.2F, false,
            "torso", "0.45 -4 30 0 | 0.96 -6 44 0 | 1.1 18 -34 0 | 1.6 16 -40 0", "cabeza", "0.96 4 -30 0 | 1.1 -8 22 0 | 1.6 -6 26 0", "brazoD", "0.45 -50 0 50 | 0.96 -60 0 74 | 1.1 -62 0 -16 | 1.6 -52 0 -30", "codoD", "0.96 -30 0 0 | 1.1 16 0 0 | 1.6 10 0 0",
            "brazoI", "0.96 -20 0 -14 | 1.1 20 0 -30 | 1.6 16 0 -28", "musloD", "0.96 8 0 0 | 1.1 -20 0 0 | 1.6 -18 0 0", "piernaD", "1.1 18 0 0 | 1.6 16 0 0", "musloI", "1.1 12 0 0 | 1.6 10 0 0");
    /** Las dos crucetas arriba y al suelo en 1.7 s (tick 34). */
    private static final AnimationDefinition DESPLOME = animar(3.1F, false,
            "torso", "0.6 -12 0 0 | 1.55 -20 0 0 | 1.7 38 0 0 | 2.4 34 0 0", "cabeza", "1.55 -16 0 0 | 1.7 -12 0 0 | 2.4 -12 0 0", "brazoD", "0.6 -130 0 24 | 1.55 -166 0 30 | 1.7 -58 0 12 | 2.4 -54 0 14", "brazoI", "0.6 -130 0 -24 | 1.55 -166 0 -30 | 1.7 -58 0 -12 | 2.4 -54 0 -14",
            "codoD", "1.55 -26 0 0 | 1.7 16 0 0 | 2.4 12 0 0", "codoI", "1.55 -26 0 0 | 1.7 16 0 0 | 2.4 12 0 0", "musloD", "1.7 -34 0 4 | 2.4 -32 0 4", "piernaD", "1.7 44 0 0 | 2.4 40 0 0", "musloI", "1.7 -26 0 -4 | 2.4 -24 0 -4", "piernaI", "1.7 40 0 0 | 2.4 36 0 0");
    /** Echa los hilos en 1.5 s (tick 30) y tira de ellos con todo el cuerpo. */
    private static final AnimationDefinition LAZO = animar(2.6F, false,
            "torso", "0.4 -8 26 0 | 1.15 -14 34 0 | 1.38 -16 36 0 | 1.5 26 -10 0 | 1.62 26 -10 0 | 1.8 -26 20 0 | 2.1 -20 16 0", "cabeza", "1.15 4 -26 0 | 1.5 -18 8 0 | 1.8 14 -14 0 | 2.1 10 -10 0", "brazoD", "0.4 -90 0 30 | 1.15 -140 0 40 | 1.38 -150 0 44 | 1.5 -88 0 -4 | 1.62 -88 0 -4 | 1.8 -30 0 30 | 2.1 -34 0 26",
            "codoD", "1.15 -70 0 0 | 1.38 -76 0 0 | 1.5 8 0 0 | 1.62 8 0 0 | 1.8 -90 0 0 | 2.1 -80 0 0", "brazoI", "1.15 -40 0 -20 | 1.5 -84 0 4 | 1.62 -84 0 4 | 1.8 -34 0 -30 | 2.1 -36 0 -26", "codoI", "1.15 -30 0 0 | 1.5 6 0 0 | 1.62 6 0 0 | 1.8 -86 0 0 | 2.1 -78 0 0",
            "musloD", "1.38 10 0 0 | 1.5 -24 0 0 | 1.8 -30 0 0 | 2.1 -28 0 0", "piernaD", "1.5 24 0 0 | 1.8 14 0 0 | 2.1 14 0 0", "musloI", "1.5 14 0 0 | 1.8 -4 0 0", "piernaI", "1.8 30 0 0 | 2.1 28 0 0");

    private final ModelPart telonD, telonI, muneca, luz, ojos, crucetaD, crucetaI;
    private final ModelPart[] hebrasD, hebrasI;

    TitiriteroModelo(ResourceManager recursos) {
        super("titiritero", recursos);
        postura("torso", 5, 0, 0);
        postura("cabeza", 6, 0, -5);
        postura("brazoD", -40, 0, 18);
        postura("codoD", -44, 0, 0);
        postura("brazoI", -34, 0, -20);
        postura("codoI", -50, 0, 0);
        postura("musloD", -6, 0, 5);
        postura("piernaD", 10, 0, -4);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -5);
        postura("piernaI", 4, 0, 4);
        postura("pieI", -8, 0, 0);
        hondo = 1.9F;
        cuerpo = new float[][] {{0, 0, 7.4F}, {0, -14, 7.4F}, {0, 1, 0}};
        telonD = hueso("telonD");
        telonI = hueso("telonI");
        muneca = hueso("muneca");
        luz = hueso("luz");
        ojos = hueso("ojos");
        crucetaD = hueso("crucetaD");
        crucetaI = hueso("crucetaI");
        hebrasD = serie("hebraD");
        hebrasI = serie("hebraI");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> CRUCETA;
            case ATAQUE_IMPARABLE -> DESPLOME;
            case CARGA -> LAZO;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Titiritero e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.75F, edad, giroCabeza, inclinacion);
        boolean vivo = e.isAlive(), echado = vivo && e.cubierto(null);
        // recogido a los lados cuando no sostiene a nadie: es cuando le duele todo
        float ancho = echado ? 1 + Mth.sin(edad * 0.1F) * 0.02F : 0.24F;
        telonD.xScale = telonI.xScale = ancho;
        luz.visible = ojos.visible = vivo;
        muneca.visible = !echado;
        muneca.yRot += Mth.sin(edad * 0.08F) * 0.5F;
        muneca.zRot += Mth.sin(edad * 0.13F) * 0.12F;
        // con alguien colgado, mueve las crucetas sin descanso
        float brio = echado ? 0.24F : 0.07F, v = echado ? 0.4F : 0.1F;
        crucetaD.xRot += Mth.sin(edad * v) * brio;
        crucetaD.zRot += Mth.cos(edad * v * 0.8F) * brio;
        crucetaI.xRot += Mth.cos(edad * v * 0.9F) * brio;
        crucetaI.zRot += Mth.sin(edad * v * 1.1F) * brio;
        for (int i = 0; i < hebrasD.length; i++) {
            hebrasD[i].xRot += Mth.sin(edad * 0.11F + i * 1.7F) * 0.08F + atras * 0.4F;
            hebrasD[i].zRot += Mth.cos(edad * 0.09F + i) * 0.07F + lado * 0.4F;
        }
        for (int i = 0; i < hebrasI.length; i++) {
            hebrasI[i].xRot += Mth.sin(edad * 0.1F + i * 2.1F) * 0.08F + atras * 0.4F;
            hebrasI[i].zRot += Mth.cos(edad * 0.12F + i) * 0.07F + lado * 0.4F;
        }
    }
}
