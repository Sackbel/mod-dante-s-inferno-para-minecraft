package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Relicario;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Pesa como un altar. Las reliquias rotas desaparecen; sin ninguna, se le abren las puertas del pecho y se ve lo que guarda. */
final class RelicarioModelo extends OlvidadoModelo<Relicario> {
    /** El báculo de lado a lado en 1.2 s (tick 24). */
    private static final AnimationDefinition MANDOBLE = animar(2.3F, false,
            "torso", "0.5 4 36 0 | 1.06 4 50 0 | 1.2 16 -34 0 | 1.7 14 -42 0", "cabeza", "1.06 0 -36 0 | 1.2 -6 24 0 | 1.7 -4 30 0",
            "brazoD", "0.5 -50 0 50 | 1.06 -60 0 74 | 1.2 -70 0 -14 | 1.7 -60 0 -32", "codoD", "1.06 -20 0 0 | 1.2 24 0 0 | 1.7 16 0 0", "baculo", "1.06 10 0 0 | 1.2 20 0 0 | 1.7 16 0 0", "brazoI", "1.06 -30 0 -16 | 1.2 20 0 -36 | 1.7 16 0 -32",
            "musloD", "1.06 10 0 0 | 1.2 -24 0 0 | 1.7 -22 0 0", "piernaD", "1.2 22 0 0 | 1.7 20 0 0", "musloI", "1.06 -10 0 0 | 1.2 16 0 0 | 1.7 14 0 0");
    /** Lo levanta con las dos manos y lo descarga a plomo en 1.7 s (tick 34). */
    private static final AnimationDefinition PLOMO = animar(3.2F, false,
            "torso", "0.6 -16 0 0 | 1.55 -26 0 0 | 1.7 42 0 0 | 2.4 38 0 0", "cabeza", "1.55 12 0 0 | 1.7 -26 0 0 | 2.4 -22 0 0",
            "brazoD", "0.6 -130 0 -6 | 1.55 -170 0 -10 | 1.7 -64 0 -16 | 2.4 -58 0 -16", "brazoI", "0.6 -120 0 14 | 1.55 -160 0 20 | 1.7 -60 0 26 | 2.4 -54 0 26", "codoD", "0.6 -10 0 0 | 1.55 -34 0 0 | 1.7 22 0 0 | 2.4 18 0 0", "codoI", "0.6 -10 0 0 | 1.55 -40 0 0 | 1.7 20 0 0 | 2.4 16 0 0", "baculo", "1.55 -20 0 0 | 1.7 24 0 0 | 2.4 24 0 0",
            "musloD", "1.7 -50 0 6 | 2.4 -46 0 6", "piernaD", "1.7 64 0 0 | 2.4 58 0 0", "musloI", "1.7 -38 0 -6 | 2.4 -34 0 -6", "piernaI", "1.7 60 0 0 | 2.4 54 0 0");
    /** Clava el báculo en 0.7 s (tick 14), se arrodilla y tira hacia arriba en 1.9 s (tick 38): brotan los huesos. */
    private static final AnimationDefinition INVOCAR = animar(3, false,
            "torso", "0.4 -14 0 0 | 0.6 -16 0 0 | 0.7 26 0 0 | 1.75 34 0 0 | 1.9 -20 0 0 | 2.4 -16 0 0", "cabeza", "0.7 -10 0 0 | 1.75 16 0 0 | 1.9 -26 0 0 | 2.4 -22 0 0",
            "brazoD", "0.4 -110 0 10 | 0.6 -120 0 10 | 0.7 -50 0 0 | 1.75 -56 0 0 | 1.9 -70 0 20 | 2.4 -64 0 18", "baculo", "0.6 -30 0 0 | 0.7 -40 0 0 | 1.75 -34 0 0 | 1.9 -30 0 0", "brazoI", "0.7 10 0 -20 | 1.75 30 0 -10 | 1.9 -150 0 -30 | 2.4 -140 0 -28", "codoI", "0.7 -10 0 0 | 1.75 0 0 0 | 1.9 -20 0 0",
            "musloD", "0.7 -60 0 6 | 1.75 -66 0 6 | 1.9 -14 0 4 | 2.4 -10 0 4", "piernaD", "0.7 70 0 0 | 1.75 78 0 0 | 1.9 16 0 0", "musloI", "0.7 -10 0 -4 | 1.75 -12 0 -4 | 1.9 -6 0 -4", "piernaI", "0.7 82 0 0 | 1.75 88 0 0 | 1.9 14 0 0");
    /** Rebaña el suelo con la mano libre y se mete los huesos en el pecho. */
    private static final AnimationDefinition RECOGER = animar(1.2F, true,
            "torso", "0 46 -16 0 | 0.4 52 -22 0 | 0.8 30 10 0 | 1.2 46 -16 0", "cabeza", "0 -20 10 0 | 0.8 -4 -8 0 | 1.2 -20 10 0", "brazoI", "0 -40 0 -30 | 0.4 -56 0 10 | 0.8 -30 0 40 | 1.2 -40 0 -30", "codoI", "0 10 0 0 | 0.4 10 0 0 | 0.8 -90 0 0 | 1.2 10 0 0",
            "brazoD", "0 -30 0 20 | 1.2 -30 0 20", "musloD", "0 -50 0 8 | 1.2 -50 0 8", "piernaD", "0 74 0 0 | 1.2 74 0 0", "musloI", "0 -34 0 -8 | 1.2 -34 0 -8", "piernaI", "0 66 0 0 | 1.2 66 0 0");

    private final ModelPart puertaD, puertaI, luz, huesos;
    private final ModelPart[] reliquias;

    RelicarioModelo(ResourceManager recursos) {
        super("relicario", recursos);
        postura("torso", 5, 0, 0);
        postura("cabeza", -2, 0, 0);
        postura("brazoD", -16, 0, 14);
        postura("codoD", -34, 0, 0);
        postura("baculo", -42, 0, 0);
        postura("brazoI", -10, 0, -14);
        postura("codoI", -26, 0, 0);
        postura("musloD", -5, 0, 4);
        postura("piernaD", 10, 0, 0);
        postura("pieD", -5, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -10, 0, 0);
        hondo = 1.7F;
        puertaD = hueso("puertaD");
        puertaI = hueso("puertaI");
        luz = hueso("luz");
        huesos = hueso("huesos");
        reliquias = serie("reliquia");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MANDOBLE;
            case ATAQUE_IMPARABLE -> PLOMO;
            case CARGA -> INVOCAR;
            case CONJURAR -> RECOGER;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Relicario e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.75F, edad, giroCabeza, inclinacion);
        int quedan = e.reliquias();
        boolean abierto = quedan == 0;
        LocalPlayer yo = Minecraft.getInstance().player;
        // la que toca late solo en la pantalla de quien puede romperla
        for (int i = 0; i < reliquias.length; i++) {
            reliquias[i].visible = i < quedan;
            float k = i == quedan - 1 && yo != null && e.isAlive() && !e.cubierto(yo) ? 1.12F + Mth.sin(edad * 0.35F) * 0.1F : 1;
            reliquias[i].xScale = reliquias[i].yScale = reliquias[i].zScale = k;
        }
        float abre = abierto ? 1.9F + Mth.sin(paso * 0.66F) * 0.2F * fuerzaPaso + Mth.sin(edad * 0.12F) * 0.05F : 0;
        puertaD.yRot -= abre;
        puertaI.yRot += abre;
        luz.visible = huesos.visible = abierto;
        // al recoger se le va llenando
        float lleno = e.recogiendo() ? Mth.clamp(e.tiempoAccion() / (float) Relicario.TICKS_RECOGER, 0.25F, 1) : abierto ? 0.9F : 1;
        huesos.yScale = lleno;
    }
}
