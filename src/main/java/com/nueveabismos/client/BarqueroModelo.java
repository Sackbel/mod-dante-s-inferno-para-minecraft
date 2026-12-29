package com.nueveabismos.client;

import com.nueveabismos.entidad.Barquero;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Un gigante metido en el agua hasta la cintura, con los antebrazos apoyados en la borda y un remo más largo que su barca. */
final class BarqueroModelo extends EnemigoModelo<Barquero> {
    private static final AnimationDefinition REPOSO = animar(6, true, "torso", "0 0 0 -1.5 | 3 4 0 1.5 | 6 0 0 -1.5", "cabeza", "0 0 -4 2 | 3 3 4 -2 | 6 0 -4 2",
            "brazoD", "0 0 0 0 | 3 -4 0 3 | 6 0 0 0", "brazoI", "0 -3 0 -4 | 3 0 0 0 | 6 -3 0 -4", "quijada", "0 0 0 0 | 3 4 0 0 | 6 0 0 0");
    /** La mano libre, a ras de cubierta, en 1.2 s (tick 24). */
    private static final AnimationDefinition BARRIDO = animar(2.3F, false,
            "torso", "0.6 6 -34 -8 | 1.05 10 -46 -10 | 1.2 26 22 6 | 1.6 24 40 8", "cabeza", "1.05 -4 34 0 | 1.2 -18 -14 0 | 1.6 -16 -28 0",
            "brazoI", "0.6 -10 0 -60 | 1.05 4 0 -78 | 1.2 -46 0 -18 | 1.6 -50 0 22", "codoI", "1.05 26 0 0 | 1.2 30 0 0 | 1.6 12 0 0", "manoI", "1.05 0 0 36 | 1.2 0 0 -30 | 1.6 0 0 -26");
    /** Un puño, y luego el otro con el remo: ticks 18 y 36. */
    private static final AnimationDefinition DOBLE = animar(3, false,
            "torso", "0.76 -14 -16 -6 | 0.9 30 14 4 | 1.2 24 12 4 | 1.66 -14 16 6 | 1.8 32 -14 -4 | 2.2 28 -12 -4", "cabeza", "0.76 6 10 0 | 0.9 -22 -8 0 | 1.66 6 -10 0 | 1.8 -24 8 0",
            "brazoI", "0.4 -90 0 -20 | 0.76 -124 0 -14 | 0.9 -40 0 6 | 1.2 -36 0 6 | 1.8 0 0 -14", "codoI", "0.76 -30 0 0 | 0.9 36 0 0 | 1.2 32 0 0 | 1.8 0 0 0",
            "brazoD", "0.9 4 0 16 | 1.3 -90 0 18 | 1.66 -124 0 14 | 1.8 -40 0 -4 | 2.2 -36 0 -4", "codoD", "0.9 0 0 0 | 1.66 -30 0 0 | 1.8 36 0 0 | 2.2 32 0 0");
    /** Levanta el remo por encima de la cabeza y lo descarga a lo largo, en 2 s (tick 40). */
    private static final AnimationDefinition REMAZO = animar(3.3F, false,
            "torso", "0.9 -16 -10 0 | 1.8 -26 -8 0 | 2 40 6 0 | 2.6 36 6 0", "cabeza", "1.8 14 6 0 | 2 -32 -4 0 | 2.6 -28 0 0",
            "brazoD", "0.9 -100 0 4 | 1.8 -140 0 -6 | 2 -34 0 -14 | 2.6 -30 0 -14", "codoD", "0.9 0 0 0 | 1.8 -16 0 0 | 2 24 0 0 | 2.6 22 0 0", "manoD", "0.9 46 0 0 | 1.8 60 0 0 | 2 0 0 0 | 2.6 0 0 0",
            "brazoI", "0.9 -100 0 6 | 1.8 -140 0 22 | 2 -40 0 26 | 2.6 -36 0 24", "codoI", "1.8 -16 0 0 | 2 20 0 0 | 2.6 18 0 0");
    /** Las dos manos a la vez sobre la borda, en 1.8 s (tick 36). */
    private static final AnimationDefinition APLASTAR = animar(3.2F, false,
            "torso", "0.8 -12 0 0 | 1.62 -24 0 0 | 1.8 42 0 0 | 2.4 38 0 0", "cabeza", "1.62 12 0 0 | 1.8 -32 0 0 | 2.4 -28 0 0",
            "brazoD", "0.8 -120 0 0 | 1.62 -150 0 -10 | 1.8 -46 0 -8 | 2.4 -42 0 -8", "brazoI", "0.8 -120 0 0 | 1.62 -150 0 10 | 1.8 -46 0 8 | 2.4 -42 0 8",
            "codoD", "1.62 -20 0 0 | 1.8 34 0 0 | 2.4 32 0 0", "codoI", "1.62 -20 0 0 | 1.8 34 0 0 | 2.4 32 0 0", "quijada", "1.62 0 0 0 | 1.8 30 0 0 | 2.4 22 0 0");
    /** Se vence hacia ese lado y mete el brazo entero por debajo del casco. */
    private static final AnimationDefinition BUSCAR = animar(4, true, "torso", "0 34 14 -26 | 1 38 10 -28 | 2 34 16 -26 | 3 40 12 -29 | 4 34 14 -26", "cabeza", "0 -30 -8 16 | 2 -26 -20 18 | 4 -30 -8 16",
            "brazoI", "0 34 0 -4 | 1 26 0 -8 | 2 36 0 2 | 3 28 0 -6 | 4 34 0 -4", "codoI", "0 26 0 0 | 2 34 0 0 | 4 26 0 0", "brazoD", "0 -30 0 24 | 2 -34 0 28 | 4 -30 0 24", "quijada", "0 10 0 0 | 2 20 0 0 | 4 10 0 0");
    /** Tira del remo con las dos manos: solo en la escena. */
    private static final AnimationDefinition FORCEJEO = animar(1.6F, true, "torso", "0 -10 8 0 | 0.8 -18 -6 0 | 1.6 -10 8 0", "cabeza", "0 6 -8 0 | 0.8 12 8 0 | 1.6 6 -8 0",
            "brazoD", "0 -34 0 -10 | 0.8 -26 0 -14 | 1.6 -34 0 -10", "brazoI", "0 -38 0 12 | 0.8 -30 0 16 | 1.6 -38 0 12", "quijada", "0 14 0 0 | 0.8 24 0 0 | 1.6 14 0 0");
    /** Se palpa la cabeza, donde ya no hay nada, y brama en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 20 0 -5 | 1.1 24 0 5 | 1.3 -24 0 0 | 1.9 -20 0 3", "cabeza", "0.5 22 10 0 | 1.1 24 -10 0 | 1.3 -30 0 0 | 1.6 -28 12 0 | 1.9 -28 -12 0", "quijada", "1.1 0 0 0 | 1.3 38 0 0 | 1.9 34 0 0",
            "brazoI", "0.5 -140 0 24 | 1.1 -146 0 30 | 1.3 -50 0 -80 | 1.9 -46 0 -72", "codoI", "0.5 -60 0 0 | 1.1 -66 0 0 | 1.3 0 0 0", "brazoD", "0.5 -30 0 0 | 1.1 -26 0 0 | 1.3 -50 0 80 | 1.9 -46 0 72");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -24 10 6 | 0.4 -14 6 3", "cabeza", "0.15 -26 0 14", "brazoD", "0.12 -40 0 56", "brazoI", "0.12 -40 0 -56", "quijada", "0.12 30 0 0");
    /** Tumbado de pecho en la borda, sin aire. */
    private static final AnimationDefinition ATURDIDO = animar(2.4F, true, "torso", "0 42 -4 0 | 1.2 47 4 0 | 2.4 42 -4 0", "cabeza", "0 6 0 -10 | 1.2 12 0 10 | 2.4 6 0 -10", "quijada", "0 16 0 0 | 1.2 26 0 0 | 2.4 16 0 0",
            "brazoD", "0 -44 0 26 | 1.2 -48 0 30 | 2.4 -44 0 26", "brazoI", "0 -48 0 -30 | 1.2 -44 0 -26 | 2.4 -48 0 -30");
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(2.6F)
            .addAnimation("torso", rotar(giro(0, 42, 0, 0), giro(0.6F, -16, 0, 0), giro(1.4F, -26, 6, 8), giro(2.6F, -34, 8, 12)))
            .addAnimation("cabeza", rotar(giro(0, 6, 0, 0), giro(0.6F, -30, 0, 0), giro(1.4F, -36, 0, 10), giro(2.6F, -40, 0, 14)))
            .addAnimation("quijada", rotar(giro(0, 16, 0, 0), giro(0.6F, 40, 0, 0), giro(2.6F, 34, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -44, 0, 26), giro(0.6F, -90, 0, 50), giro(2.6F, -140, 0, 40)))
            .addAnimation("brazoI", rotar(giro(0, -48, 0, -30), giro(0.6F, -90, 0, -50), giro(2.6F, -150, 0, -36)))
            .build();
    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, 40, 0, 0), giro(0.7F, 24, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -130, 0, 10), giro(0.7F, -90, 0, 20), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -130, 0, -10), giro(0.7F, -90, 0, -20), giro(1.2F, 0, 0, 0)))
            .build();
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -5 4 2", "cabeza", "0.06 -8 -8 6");
    /** Lo que baja al hundirse, en dieciseisavos del modelo. */
    private static final float ALTO = 84;

    private final ModelPart cabeza, torso, monton, cadera, remo;
    private final ModelPart[] capa, barba, grena, jiron, algaD, algaI, dedosD, dedosI;

    BarqueroModelo(ResourceManager recursos) {
        super("barquero", recursos);
        postura("torso", 10, 0, 0);
        postura("cabeza", -4, 0, 0);
        postura("brazoD", -34, 0, 10);
        postura("codoD", -30, 0, 0);
        postura("brazoI", -34, 0, -10);
        postura("codoI", -34, 0, 0);
        cabeza = hueso("cabeza");
        torso = hueso("torso");
        monton = hueso("monton");
        cadera = hueso("cadera");
        remo = hueso("remo");
        capa = serie("capa");
        barba = serie("barba");
        grena = serie("grena");
        jiron = serie("jiron");
        algaD = serie("algaD");
        algaI = serie("algaI");
        dedosD = serie("dedoD");
        dedosI = serie("dedoI");
        escala = 2;
        hondo = 11;
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_LARGO -> REMAZO;
            case ATAQUE_IMPARABLE -> APLASTAR;
            case AGARRAR -> BUSCAR;
            case DISPUTAR -> FORCEJEO;
            case CAMBIAR -> CAMBIAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Barquero e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -20, 34) * Mth.DEG_TO_RAD;
        animate(e.reposo, REPOSO, edad);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition g = muerto ? MUERTE : gesto(a);
        if (g != null) animate(muerto ? e.muerte : e.gesto, g, edad);
        else if (e.abierto()) {
            // de bruces, con los brazos por delante
            torso.xRot += 0.42F;
            cabeza.xRot -= 0.2F;
            hueso("brazoD").zRot += 0.4F;
            hueso("brazoI").zRot -= 0.4F;
        } else if (!e.cubierto(null) && a == Accion.NINGUNA) {
            // agarrado a la borda con las dos manos, y tira de ella
            torso.xRot += 0.26F + 0.03F * Mth.sin(edad * 0.5F);
            hueso("brazoD").xRot -= 0.16F;
            hueso("brazoI").xRot -= 0.16F;
        }
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal() + (e.abierto() ? 100 : 0), a == Accion.TAMBALEO ? 2 : 7);
        float suelta = a == Accion.AGARRAR || a == Accion.ATAQUE ? 0.1F : 0.4F;
        for (int i = 0; i < dedosD.length; i++) {
            // la derecha no suelta el remo
            dedosD[i].zRot -= 0.9F;
            dedosI[i].zRot += suelta + 0.05F * Mth.sin(edad * 0.11F + i);
        }
        // con el remo en vilo, a lo largo; si no, cruzado sobre la borda
        if (a != Accion.ATAQUE_LARGO && a != Accion.ATAQUE_DOBLE) remo.yRot += 0.9F;
        remo.visible = !muerto && !e.sinRemo();
        float baja = baja(e, edad - e.tickCount);
        monton.y += baja;
        cadera.y += baja;
        if (lejos) return;
        moverRopa(e, edad, 0);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 0.4F);
        for (int i = 0; i < barba.length; i++) colgar(barba[i], -1, edad, i, 0.5F);
        for (int i = 0; i < grena.length; i++) colgar(grena[i], i % 2 == 0 ? 1 : -1, edad, i, 0.4F);
        for (int i = 0; i < jiron.length; i++) colgar(jiron[i], 1, edad, i, 0.3F);
        for (int i = 0; i < algaD.length; i++) {
            colgar(algaD[i], 1, edad, i, 0.6F);
            colgar(algaI[i], 1, edad, i + 4, 0.6F);
        }
    }

    private static float baja(Barquero e, float parcial) {
        if (!e.buceando()) return 0;
        float t = e.tiempoAccion() + parcial, f = t < Barquero.HUNDE ? t / Barquero.HUNDE : 1 - Mth.clamp((t - Barquero.HUNDE - e.viaje()) / 10, 0, 1);
        return ALTO * f * f;
    }
}
