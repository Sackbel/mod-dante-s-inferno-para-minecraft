package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Reina;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Altísima y siempre a punto de irse volando: el pelo y la cola del vestido nunca caen, y la corona no llega a tocarla. */
final class ReinaModelo extends OlvidadoModelo<Reina> {
    /**
     * Una animación escrita por huesos: «hueso», «segundo x y z | segundo x y z...». Las que no se repiten empiezan y acaban en la postura.
     */
    static AnimationDefinition animar(float dura, boolean bucle, String... huesos) {
        AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(dura);
        if (bucle) b.looping();
        for (int i = 0; i < huesos.length; i += 2) {
            List<Keyframe> l = new ArrayList<>();
            if (!bucle) l.add(giro(0, 0, 0, 0));
            for (String paso : huesos[i + 1].split("\\|")) {
                String[] n = paso.trim().split(" +");
                l.add(giro(Float.parseFloat(n[0]), Float.parseFloat(n[1]), Float.parseFloat(n[2]), Float.parseFloat(n[3])));
            }
            if (!bucle) l.add(giro(dura, 0, 0, 0));
            b.addAnimation(huesos[i], rotar(l.toArray(Keyframe[]::new)));
        }
        return b.build();
    }

    /** Un revés de abajo arriba en 1 s (tick 20). */
    private static final AnimationDefinition REVES = animar(1.9F, false,
            "torso", "0.4 14 34 0 | 0.9 18 44 0 | 1 -14 -30 0 | 1.3 -12 -34 0",
            "cabeza", "0.9 -10 -36 8 | 1 6 18 0 | 1.3 8 22 0",
            "brazoD", "0.4 20 0 -30 | 0.9 34 0 -44 | 1 -120 0 40 | 1.3 -138 0 56",
            "codoD", "0.9 -46 0 0 | 1 40 0 0 | 1.3 44 0 0",
            "brazoI", "0.9 -30 0 -20 | 1 30 0 -34 | 1.3 30 0 -34",
            "musloD", "0.9 -10 0 0 | 1 18 0 0 | 1.3 18 0 0",
            "musloI", "0.9 10 0 0 | 1 -28 0 0 | 1.3 -28 0 0");
    /** Las dos manos, una detrás de otra: 0.8 s (tick 16) y 1.45 s (tick 29). */
    private static final AnimationDefinition TIJERA = animar(2.3F, false,
            "torso", "0.35 -8 34 0 | 0.7 -10 42 0 | 0.8 16 -28 0 | 1.05 10 -36 0 | 1.35 -4 -44 0 | 1.45 24 30 0 | 1.7 22 34 0",
            "cabeza", "0.7 8 -34 0 | 0.8 -8 22 0 | 1.35 2 34 0 | 1.45 -14 -22 0 | 1.7 -12 -24 0",
            "brazoD", "0.35 -70 0 50 | 0.7 -86 0 70 | 0.8 -70 0 -24 | 1.05 -46 0 -28 | 1.45 26 0 24",
            "codoD", "0.7 -10 0 0 | 0.8 36 0 0 | 1.45 -10 0 0",
            "brazoI", "0.7 24 0 -20 | 1.05 -70 0 -56 | 1.35 -88 0 -74 | 1.45 -70 0 24 | 1.7 -56 0 28",
            "codoI", "1.35 -8 0 0 | 1.45 50 0 0 | 1.7 46 0 0",
            "musloD", "0.8 -26 0 0 | 1.45 16 0 0", "musloI", "0.8 16 0 0 | 1.45 -28 0 0 | 1.7 -26 0 0");
    /** Recoge el aire contra el pecho y lo suelta con las dos palmas en 1.6 s (tick 32). */
    private static final AnimationDefinition SOPLO = animar(2.8F, false,
            "torso", "0.5 -16 0 0 | 1.45 -24 0 0 | 1.6 26 0 0 | 2.1 24 0 0",
            "cabeza", "0.5 12 0 0 | 1.45 18 0 0 | 1.6 -28 0 0 | 2.1 -26 0 0",
            "brazoD", "0.5 -40 0 60 | 1 -60 0 30 | 1.45 -34 0 -14 | 1.6 -84 0 -6 | 2.1 -88 0 4",
            "brazoI", "0.5 -40 0 -60 | 1 -60 0 -30 | 1.45 -34 0 14 | 1.6 -84 0 6 | 2.1 -88 0 -4",
            "codoD", "0.5 10 0 0 | 1.45 -70 0 0 | 1.6 44 0 0 | 2.1 44 0 0", "codoI", "0.5 10 0 0 | 1.45 -70 0 0 | 1.6 44 0 0 | 2.1 44 0 0",
            "manoD", "1.45 40 0 0 | 1.6 -70 0 0 | 2.1 -70 0 0", "manoI", "1.45 40 0 0 | 1.6 -70 0 0 | 2.1 -70 0 0",
            "musloD", "1.45 -10 0 0 | 1.6 24 0 0 | 2.1 22 0 0", "musloI", "1.45 14 0 0 | 1.6 -30 0 0 | 2.1 -28 0 0");
    /** Se encoge y se abre girando en 1.7 s (tick 34). */
    private static final AnimationDefinition REMOLINO = animar(2.8F, false,
            "torso", "0.6 24 26 0 | 1.4 32 36 0 | 1.55 -10 0 0 | 1.7 -18 0 0 | 2.1 -14 0 0",
            "cabeza", "0.6 16 0 10 | 1.4 20 0 -10 | 1.7 -26 0 0 | 2.1 -22 0 0",
            "brazoD", "0.6 -16 0 -30 | 1.4 -20 0 -36 | 1.55 0 0 70 | 1.7 4 0 86 | 2.1 2 0 80",
            "brazoI", "0.6 -16 0 30 | 1.4 -20 0 36 | 1.55 0 0 -70 | 1.7 4 0 -86 | 2.1 2 0 -80",
            "codoD", "1.4 -34 0 0 | 1.55 30 0 0 | 2.1 30 0 0", "codoI", "1.4 -34 0 0 | 1.55 30 0 0 | 2.1 30 0 0",
            "faldon1", "1.4 6 0 0 | 1.55 -40 0 0 | 1.8 -50 0 0 | 2.1 -24 0 0", "faldon2", "1.4 6 0 0 | 1.55 -40 0 0 | 1.8 -50 0 0 | 2.1 -24 0 0", "faldon3", "1.4 6 0 0 | 1.55 -40 0 0 | 1.8 -50 0 0 | 2.1 -24 0 0",
            "faldon4", "1.4 -6 0 0 | 1.55 40 0 0 | 1.8 50 0 0 | 2.1 24 0 0", "faldon5", "1.4 -6 0 0 | 1.55 40 0 0 | 1.8 50 0 0 | 2.1 24 0 0", "faldon6", "1.4 -6 0 0 | 1.55 40 0 0 | 1.8 50 0 0 | 2.1 24 0 0",
            "faldon7", "1.4 0 0 -4 | 1.6 0 0 44 | 1.8 0 0 48 | 2.1 0 0 20", "faldon8", "1.4 0 0 4 | 1.6 0 0 -44 | 1.8 0 0 -48 | 2.1 0 0 -20");
    /** Alza los brazos, y los deja caer en 1.4 s (tick 28). */
    private static final AnimationDefinition CONJURO = animar(2.2F, false,
            "torso", "0.5 -14 0 0 | 1.2 -26 0 0 | 1.4 22 0 0 | 1.8 18 0 0",
            "cabeza", "0.5 -20 0 0 | 1.2 -34 0 0 | 1.4 -4 0 0 | 1.8 -4 0 0",
            "brazoD", "0.5 -100 0 30 | 1.2 -150 0 40 | 1.4 -40 0 30 | 1.8 -30 0 30", "brazoI", "0.5 -100 0 -30 | 1.2 -150 0 -40 | 1.4 -40 0 -30 | 1.8 -30 0 -30",
            "codoD", "0.5 30 0 0 | 1.2 36 0 0 | 1.4 40 0 0 | 1.8 36 0 0", "codoI", "0.5 30 0 0 | 1.2 36 0 0 | 1.4 40 0 0 | 1.8 36 0 0");
    /** De un soplo, inclinada y con los brazos atrás. */
    private static final AnimationDefinition LLEVADA = animar(2.3F, false,
            "torso", "0.4 34 0 0 | 2 34 0 0", "cabeza", "0.4 -30 0 0 | 2 -30 0 0",
            "brazoD", "0.4 60 0 24 | 2 66 0 26", "brazoI", "0.4 60 0 -24 | 2 66 0 -26", "codoD", "0.4 40 0 0 | 2 40 0 0", "codoI", "0.4 40 0 0 | 2 40 0 0",
            "musloD", "0.4 34 0 0 | 2 34 0 0", "musloI", "0.4 26 0 0 | 2 26 0 0", "piernaD", "0.4 24 0 0 | 2 24 0 0", "piernaI", "0.4 34 0 0 | 2 34 0 0");
    /** Lo rodea con los brazos y deja caer la cabeza. */
    private static final AnimationDefinition ABRAZO = animar(4, true,
            "torso", "0 10 0 0 | 2 12 0 2 | 4 10 0 0", "cabeza", "0 14 10 20 | 2 16 10 23 | 4 14 10 20",
            "brazoD", "0 -58 0 -26 | 2 -60 0 -28 | 4 -58 0 -26", "brazoI", "0 -74 0 26 | 2 -76 0 28 | 4 -74 0 26",
            "codoD", "0 -24 0 -30 | 4 -24 0 -30", "codoI", "0 -20 0 34 | 4 -20 0 34");
    /** De rodillas, con una mano tendida. */
    private static final AnimationDefinition RUEGO = animar(4, true,
            "torso", "0 24 0 0 | 2 28 0 0 | 4 24 0 0", "cabeza", "0 -14 0 6 | 2 -18 0 8 | 4 -14 0 6",
            "brazoD", "0 -76 0 6 | 2 -82 0 4 | 4 -76 0 6", "codoD", "0 40 0 0 | 4 40 0 0", "manoD", "0 -20 0 0 | 2 -26 0 0 | 4 -20 0 0",
            "brazoI", "0 10 0 -8 | 4 10 0 -8", "codoI", "0 20 0 0 | 4 20 0 0",
            "musloD", "0 -20 0 6 | 4 -20 0 6", "piernaD", "0 96 0 0 | 4 96 0 0", "pieD", "0 30 0 0 | 4 30 0 0",
            "musloI", "0 -20 0 -6 | 4 -20 0 -6", "piernaI", "0 96 0 0 | 4 96 0 0", "pieI", "0 30 0 0 | 4 30 0 0");
    /** Se agarra la cabeza y grita en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 34 0 0 | 1.15 40 0 0 | 1.3 -28 0 0 | 1.9 -24 0 0",
            "cabeza", "0.4 18 24 0 | 0.6 18 -24 0 | 0.8 18 24 0 | 1 22 -24 0 | 1.15 26 0 0 | 1.3 -38 0 0 | 1.9 -34 0 0",
            "brazoD", "0.5 -126 0 -16 | 1.15 -132 0 -20 | 1.3 -24 0 80 | 1.9 -24 0 74", "brazoI", "0.5 -126 0 16 | 1.15 -132 0 20 | 1.3 -24 0 -80 | 1.9 -24 0 -74",
            "codoD", "0.5 -60 0 0 | 1.15 -64 0 0 | 1.3 30 0 0 | 1.9 30 0 0", "codoI", "0.5 -60 0 0 | 1.15 -64 0 0 | 1.3 30 0 0 | 1.9 30 0 0");

    private final ModelPart suyo, antifaz, corona, musloD, musloI, piernaD, piernaI, pieD, pieI;
    private final ModelPart[] pelo, puntas;

    ReinaModelo(ResourceManager recursos) {
        super("reina", recursos);
        postura("torso", -3, 0, 0);
        postura("cabeza", 7, 0, 4);
        postura("brazoD", -14, 0, 16);
        postura("codoD", -24, 0, 0);
        postura("brazoI", -10, 0, -18);
        postura("codoI", -20, 0, 0);
        postura("musloD", 3, 0, 2);
        postura("piernaD", 4, 0, 0);
        postura("pieD", -7, 0, 0);
        postura("musloI", -5, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -1, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -14 : 16, 0, 0);
        postura("faldon7", 0, 0, 15);
        postura("faldon8", 0, 0, -15);
        hondo = 1.2F;
        suyo = hueso("suyo");
        antifaz = hueso("antifaz");
        corona = hueso("corona");
        musloD = hueso("musloD");
        musloI = hueso("musloI");
        piernaD = hueso("piernaD");
        piernaI = hueso("piernaI");
        pieD = hueso("pieD");
        pieI = hueso("pieI");
        pelo = serie("pelo");
        puntas = serie("punta");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> REVES;
            case ATAQUE_DOBLE -> TIJERA;
            case CARGA -> SOPLO;
            case ATAQUE_IMPARABLE -> REMOLINO;
            case CONJURAR -> CONJURO;
            case DISPUTAR -> LLEVADA;
            case AGARRAR -> ABRAZO;
            case ATURDIDO, REMATADO -> RUEGO;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Reina e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.5F, edad, giroCabeza, inclinacion);
        suyo.visible = antifaz.visible = e.vestida();
        if (e.isAlive() && e.accion() == Accion.ATAQUE_IMPARABLE) root().yRot += Mth.clamp((e.tiempoAccion() + edad - e.tickCount - 26) / 8, 0, 1) % 1 * Mth.TWO_PI;
        if (e.isAlive() && e.vuela()) {
            // en el aire las piernas cuelgan
            root().y += Mth.sin(edad * 0.07F) * 2.4F;
            for (ModelPart p : new ModelPart[] {musloD, musloI}) p.xRot = 0.24F + Mth.sin(edad * 0.06F + (p == musloD ? 0 : 1)) * 0.08F;
            piernaD.xRot = 0.34F;
            piernaI.xRot = 0.16F;
            pieD.xRot = pieI.xRot = 0.8F;
        }
        // con el viento quitado, todo se le viene abajo
        float brio = !e.isAlive() || e.abierto() ? 0.25F : 1;
        corona.yRot += edad * 0.02F;
        corona.y += Mth.sin(edad * 0.09F) * 0.5F + (1 - brio) * 2;
        if (lejos) return;
        for (int i = 0; i < pelo.length; i++) {
            pelo[i].xRot += Mth.sin(edad * 0.13F + i * 1.7F) * 0.16F - (1 - brio) * 1.3F - atras * 0.5F;
            pelo[i].zRot += Mth.sin(edad * 0.1F + i * 2.3F) * 0.14F;
            puntas[i].xRot += Mth.sin(edad * 0.17F + i * 1.7F - 1) * 0.3F;
            puntas[i].zRot += Mth.sin(edad * 0.14F + i * 2.3F - 1) * 0.24F;
        }
    }
}
