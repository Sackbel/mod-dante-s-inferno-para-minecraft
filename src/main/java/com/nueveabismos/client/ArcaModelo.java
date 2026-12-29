package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Arca;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Un mueble que anda: el cajón se vence a cada paso, la tapa castañetea y los candados cuelgan de sus cadenas. */
final class ArcaModelo extends EnemigoModelo<Arca> {
    private static final AnimationDefinition REPOSO = animar(3, true, "torso", "0 0 0 -1 | 1.5 2 0 1 | 3 0 0 -1", "brazoD", "0 0 0 0 | 1.5 4 0 4 | 3 0 0 0", "brazoI", "0 0 0 0 | 1.5 -4 0 -4 | 3 0 0 0");
    private static final AnimationDefinition CAMINAR = animar(1, true,
            "torso", "0 0 5 -8 | 0.25 4 0 0 | 0.5 0 -5 8 | 0.75 4 0 0 | 1 0 5 -8",
            "musloD", "0 -28 0 0 | 0.25 0 0 0 | 0.5 26 0 0 | 0.75 0 0 0 | 1 -28 0 0", "musloI", "0 26 0 0 | 0.25 0 0 0 | 0.5 -28 0 0 | 0.75 0 0 0 | 1 26 0 0",
            "piernaD", "0 4 0 0 | 0.5 6 0 0 | 0.75 38 0 0 | 1 4 0 0", "piernaI", "0 6 0 0 | 0.25 38 0 0 | 0.5 4 0 0 | 1 6 0 0",
            "brazoD", "0 22 0 6 | 0.5 -22 0 10 | 1 22 0 6", "brazoI", "0 -22 0 -10 | 0.5 22 0 -6 | 1 -22 0 -10");
    /** Voltea los dos candados por encima y los descarga en 1.2 s (tick 24). */
    private static final AnimationDefinition CANDADAZO = animar(2.2F, false,
            "torso", "0.5 -10 0 0 | 1.05 -18 0 0 | 1.2 26 0 0 | 1.6 20 0 0", "brazoD", "0.5 -120 0 20 | 1.05 -176 0 26 | 1.2 -50 0 -14 | 1.6 -40 0 -12", "brazoI", "0.5 -120 0 -20 | 1.05 -176 0 -26 | 1.2 -50 0 14 | 1.6 -40 0 12",
            "codoD", "0.5 -20 0 0 | 1.05 -50 0 0 | 1.2 26 0 0 | 1.6 20 0 0", "codoI", "0.5 -20 0 0 | 1.05 -50 0 0 | 1.2 26 0 0 | 1.6 20 0 0",
            "musloD", "1.05 -10 0 0 | 1.2 -26 0 0 | 1.6 -20 0 0", "piernaD", "1.05 16 0 0 | 1.2 30 0 0 | 1.6 24 0 0", "musloI", "1.05 -10 0 0 | 1.2 10 0 0");
    /** Se agacha, salta en 1.1 s (tick 22) y cae a plomo en 1.7 s (tick 34). */
    private static final AnimationDefinition CAIDA = animar(3.2F, false,
            "torso", "0.5 12 0 0 | 1 20 0 0 | 1.15 -14 0 0 | 1.6 -8 0 0 | 1.7 12 0 0 | 2.4 6 0 0", "brazoD", "1 40 0 20 | 1.15 -110 0 60 | 1.6 -140 0 70 | 1.7 10 0 40 | 2.4 6 0 30", "brazoI", "1 40 0 -20 | 1.15 -110 0 -60 | 1.6 -140 0 -70 | 1.7 10 0 -40 | 2.4 6 0 -30",
            "musloD", "1 -46 0 0 | 1.15 10 0 0 | 1.5 -40 0 8 | 1.7 -78 0 14 | 2.4 -70 0 14", "musloI", "1 -46 0 0 | 1.15 10 0 0 | 1.5 -40 0 -8 | 1.7 -78 0 -14 | 2.4 -70 0 -14", "piernaD", "1 80 0 0 | 1.15 10 0 0 | 1.7 70 0 0 | 2.4 62 0 0", "piernaI", "1 80 0 0 | 1.15 10 0 0 | 1.7 70 0 0 | 2.4 62 0 0");
    /** Traga aire hacia atrás y lo escupe todo en 1.5 s (tick 30). */
    private static final AnimationDefinition ESCUPIR = animar(3, false,
            "torso", "0.4 -8 0 0 | 0.7 -10 0 0 | 1.35 -30 0 0 | 1.5 34 0 0 | 2.2 28 0 0", "brazoD", "0.7 20 0 30 | 1.35 40 0 50 | 1.5 50 0 60 | 2.2 40 0 50", "brazoI", "0.7 20 0 -30 | 1.35 40 0 -50 | 1.5 50 0 -60 | 2.2 40 0 -50",
            "musloD", "1.35 14 0 0 | 1.5 -24 0 0 | 2.2 -20 0 0", "piernaD", "1.5 22 0 0 | 2.2 18 0 0", "musloI", "1.35 -14 0 0 | 1.5 16 0 0");
    private static final AnimationDefinition TRAGAR = animar(0.8F, true,
            "torso", "0 20 0 -4 | 0.4 26 0 4 | 0.8 20 0 -4", "brazoD", "0 -30 0 -10 | 0.4 -60 0 -20 | 0.8 -30 0 -10", "brazoI", "0 -60 0 20 | 0.4 -30 0 10 | 0.8 -60 0 20", "musloD", "0 -30 0 6 | 0.8 -30 0 6", "musloI", "0 -30 0 -6 | 0.8 -30 0 -6", "piernaD", "0 50 0 0 | 0.8 50 0 0", "piernaI", "0 50 0 0 | 0.8 50 0 0");
    private static final AnimationDefinition ATURDIDO = animar(1.6F, true,
            "torso", "0 18 -4 -5 | 0.8 22 4 5 | 1.6 18 -4 -5", "brazoD", "0 -14 0 -10 | 1.6 -14 0 -10", "brazoI", "0 -14 0 10 | 1.6 -14 0 10", "musloD", "0 -30 0 8 | 1.6 -30 0 8", "musloI", "0 -30 0 -8 | 1.6 -30 0 -8", "piernaD", "0 60 0 0 | 1.6 60 0 0", "piernaI", "0 60 0 0 | 1.6 60 0 0");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -20 12 8 | 0.4 -8 6 4", "brazoD", "0.12 -40 0 40", "brazoI", "0.12 -40 0 -40");
    private static final AnimationDefinition SURGIR = animar(1.2F, false, "torso", "0.1 30 0 0 | 0.6 20 8 6 | 0.9 -8 0 0", "brazoD", "0.1 -150 0 0 | 0.7 -60 0 20", "brazoI", "0.1 -150 0 0 | 0.7 -80 0 -20");
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -6 6 4");
    /** Le ceden las patas y el cajón da contra el suelo. */
    private static final AnimationDefinition MUERTE = animar(2, false,
            "torso", "0.3 -14 0 10 | 0.6 10 0 -12 | 0.9 0 0 16 | 1.1 4 0 12 | 2 4 0 12", "musloD", "0.6 -50 0 20 | 0.9 -96 0 40 | 2 -96 0 40", "musloI", "0.6 -40 0 -20 | 0.9 -96 0 -34 | 2 -96 0 -34",
            "piernaD", "0.6 40 0 0 | 0.9 20 0 0 | 2 20 0 0", "piernaI", "0.6 40 0 0 | 0.9 20 0 0 | 2 20 0 0", "brazoD", "0.3 -70 0 50 | 0.9 0 0 50 | 2 0 0 54", "brazoI", "0.3 -70 0 -50 | 0.9 0 0 -50 | 2 0 0 -54");

    private static final float[][] SUELAS = {{0, 1.5F, 3}, {0, 1.5F, -5}}, FONDO = {{12, 0, 8}, {-12, 0, 8}, {12, 0, -8}, {-12, 0, -8}};

    private final ModelPart cadera, tapa, luz;
    private final ModelPart[] pies, cajon, trapos;

    ArcaModelo(ResourceManager recursos) {
        super("arca", recursos);
        postura("torso", 2, 0, 0);
        postura("brazoD", -8, 0, 16);
        postura("brazoI", -8, 0, -16);
        postura("codoD", -12, 0, -10);
        postura("codoI", -12, 0, 10);
        postura("musloD", -3, 0, 3);
        postura("musloI", 3, 0, -3);
        hondo = 1.4F;
        cadera = hueso("cadera");
        tapa = hueso("cabeza");
        luz = hueso("luz");
        pies = new ModelPart[] {hueso("pieD"), hueso("pieI")};
        cajon = new ModelPart[] {hueso("torso")};
        trapos = serie("capa");
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> CANDADAZO;
            case ATAQUE_IMPARABLE -> CAIDA;
            case ATAQUE_LARGO -> ESCUPIR;
            case CONJURAR -> TRAGAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Arca e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        float desfase = desfase(e), t = e.tiempoAccion() + edad - e.tickCount;
        animateWalk(CAMINAR, paso + desfase, fuerzaPaso, 1.4F, 2.8F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? MUERTE : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        // la tapa: cerrada castañetea al andar; abierta, según lo que esté haciendo
        boolean abierta = e.abierta() || muerto;
        float abre = !abierta ? 0.03F * Math.abs(Mth.sin(paso * 0.7F)) * Math.min(1, fuerzaPaso * 3) : a == Accion.ATAQUE_LARGO && !muerto ? t < 28 ? 0.7F : 1.5F
                : a == Accion.CONJURAR ? 1.25F + Mth.sin(t * 0.5F) * 0.15F : a == Accion.ATURDIDO || muerto ? 1.7F + Mth.sin(edad * 0.2F) * 0.05F : 0.75F + Mth.sin(edad * 0.45F) * 0.1F;
        tapa.xRot -= abre;
        fundir(e, edad, muerto ? -1 : a.ordinal() * 2 + (abierta ? 1 : 0), a == Accion.TAMBALEO ? 2 : 4);
        cadera.y -= muerto ? Math.max(hundido(cajon, FONDO), hundido(pies, SUELAS)) : e.onGround() ? hundido(pies, SUELAS) : 0;
        luz.yScale = muerto ? Math.max(0.05F, 1 - e.muerte.getAccumulatedTime() / 1200F) : 1 + Mth.sin(edad * 0.15F) * 0.05F;
        luz.visible = abierta || abre > 0.02F;
        if (lejos) return;
        moverRopa(e, edad, fuerzaPaso);
        for (int i = 0; i < trapos.length; i++) colgar(trapos[i], 1, edad, i, 0.8F);
    }
}
