package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Boca;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** No cierra la boca ni andando. Los brazos trotan por fuera y la garganta va a rastras. */
final class BocaModelo extends EnemigoModelo<Boca> {
    private static final AnimationDefinition REPOSO = animar(2.4F, true,
            "cabeza", "0 0 0 0 | 1.2 -9 0 3 | 2.4 0 0 0", "quijada", "0 0 0 0 | 1.2 5 0 0 | 2.4 0 0 0", "lengua2", "0 0 0 0 | 0.8 -10 14 0 | 1.6 6 -14 0 | 2.4 0 0 0", "cola0", "0 0 0 0 | 1.2 0 8 0 | 2.4 0 0 0");
    private static final AnimationDefinition TROTAR = animar(1, true,
            "torso", "0 2 -9 6 | 0.25 -6 0 0 | 0.5 2 9 -6 | 0.75 -6 0 0 | 1 2 -9 6", "cabeza", "0 6 4 0 | 0.25 -14 0 0 | 0.5 6 -4 0 | 0.75 -14 0 0 | 1 6 4 0",
            "brazoD", "0 -44 0 0 | 0.5 40 0 0 | 0.75 0 0 24 | 1 -44 0 0", "brazoI", "0 40 0 0 | 0.25 0 0 -24 | 0.5 -44 0 0 | 1 40 0 0",
            "codoD", "0 0 0 0 | 0.5 0 0 0 | 0.75 -40 0 0 | 1 0 0 0", "codoI", "0 0 0 0 | 0.25 -40 0 0 | 0.5 0 0 0 | 1 0 0 0",
            "cola0", "0 0 16 0 | 0.5 0 -16 0 | 1 0 16 0", "cola1", "0 0 -14 0 | 0.5 0 14 0 | 1 0 -14 0", "cola2", "0 0 -24 0 | 0.5 0 24 0 | 1 0 -24 0");
    /** Se abre del todo y cierra de golpe en 0.75 s (tick 15). */
    private static final AnimationDefinition BOCADO = animar(1.4F, false,
            "torso", "0.4 -10 0 6 | 0.65 -14 0 8 | 0.75 8 0 0 | 1 6 0 0", "cabeza", "0.4 -30 0 0 | 0.65 -42 0 0 | 0.75 26 0 0 | 1 24 0 0", "quijada", "0.4 16 0 0 | 0.65 20 0 0 | 0.75 -16 0 0 | 1 -14 0 0",
            "lengua", "0.65 -20 0 0 | 0.75 10 0 0", "lengua2", "0.65 -40 0 0 | 0.75 -50 0 0 | 1 -40 0 0");
    /** Se encoge, salta en 0.65 s (tick 13) y muerde al caer en 1.1 s (tick 22). */
    private static final AnimationDefinition SALTO = animar(2, false,
            "torso", "0.3 10 0 0 | 0.6 14 0 0 | 0.75 -28 0 0 | 1 -20 0 0 | 1.1 12 0 0 | 1.4 8 0 0", "cabeza", "0.6 20 0 0 | 0.75 -36 0 0 | 1 -46 0 0 | 1.1 26 0 0 | 1.4 24 0 0", "quijada", "0.6 -10 0 0 | 0.75 20 0 0 | 1 26 0 0 | 1.1 -16 0 0 | 1.4 -14 0 0",
            "brazoD", "0.6 30 0 0 | 0.75 -60 0 30 | 1 -70 0 30 | 1.1 -10 0 0", "brazoI", "0.6 30 0 0 | 0.75 -60 0 -30 | 1 -70 0 -30 | 1.1 -10 0 0", "lengua", "0.75 -26 0 0 | 1 -30 0 0 | 1.1 0 0 0", "cola0", "0.75 24 0 0 | 1.1 -6 0 0");
    /** Hoza, arranca y traga echando la cabeza atrás. */
    private static final AnimationDefinition COMER = animar(0.8F, true,
            "torso", "0 20 0 0 | 0.2 26 16 10 | 0.4 22 -16 -10 | 0.6 -16 0 0 | 0.8 20 0 0", "cabeza", "0 -30 0 0 | 0.15 14 0 0 | 0.3 -20 0 0 | 0.4 16 0 0 | 0.6 -34 0 0 | 0.7 10 0 0 | 0.8 -30 0 0",
            "quijada", "0 10 0 0 | 0.15 -10 0 0 | 0.3 8 0 0 | 0.4 -10 0 0 | 0.6 14 0 0 | 0.8 10 0 0", "cola0", "0 -10 20 0 | 0.4 -10 -20 0 | 0.8 -10 20 0", "cola2", "0 0 -30 0 | 0.4 0 30 0 | 0.8 0 -30 0");
    private static final AnimationDefinition ATURDIDO = animar(1.6F, true,
            "cabeza", "0 24 0 -6 | 0.8 14 0 6 | 1.6 24 0 -6", "quijada", "0 4 0 0 | 1.6 4 0 0", "lengua", "0 0 24 0 | 1.6 0 24 0", "brazoD", "0 0 0 34 | 1.6 0 0 34", "brazoI", "0 0 0 -34 | 1.6 0 0 -34", "codoD", "0 0 0 -30 | 1.6 0 0 -30", "codoI", "0 0 0 30 | 1.6 0 0 30");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -26 18 16 | 0.4 -12 8 6", "cabeza", "0.12 -36 0 12", "quijada", "0.12 18 0 0", "brazoD", "0.12 -30 0 40", "brazoI", "0.12 -30 0 -40");
    /** Panza arriba, y se da la vuelta. */
    private static final AnimationDefinition DERRIBADO = animar(1.4F, false, "root", "0.15 0 0 172 | 0.95 0 0 176 | 1.2 0 0 60", "brazoD", "0.3 -40 0 0 | 0.6 40 0 0 | 0.9 -40 0 0", "brazoI", "0.3 40 0 0 | 0.6 -40 0 0 | 0.9 40 0 0", "cabeza", "0.3 -14 0 0 | 0.6 10 0 0 | 0.9 -14 0 0");
    private static final AnimationDefinition LANZADO = animar(1, true, "root", "0 0 0 0 | 0.5 -180 0 0 | 1 -360 0 0", "cabeza", "0 -34 0 0 | 1 -34 0 0", "brazoD", "0 -60 0 40 | 1 -60 0 40", "brazoI", "0 -60 0 -40 | 1 -60 0 -40");
    private static final AnimationDefinition ENRAIZADO = animar(0.7F, true, "torso", "0 4 -14 8 | 0.35 4 14 -8 | 0.7 4 -14 8", "cabeza", "0 -26 0 0 | 0.35 16 0 0 | 0.7 -26 0 0");
    private static final AnimationDefinition SURGIR = animar(1.2F, false, "torso", "0.05 -60 0 0 | 0.6 -40 12 6 | 0.95 8 0 0", "cabeza", "0.3 -40 0 0 | 0.8 -46 0 0 | 1 20 0 0", "quijada", "0.3 20 0 0 | 0.8 22 0 0", "brazoD", "0.3 -80 0 0 | 0.6 0 0 0", "brazoI", "0.45 -80 0 0 | 0.8 0 0 0");
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -14 14 10", "cabeza", "0.06 -20 0 10");
    /** Se vuelca y se cierra por fin. */
    private static final AnimationDefinition MUERTE = net.minecraft.client.animation.AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.2F, -16, 0, 20), giro(0.45F, 0, 0, 150), giro(0.6F, 0, 0, 184), giro(0.75F, 0, 0, 178), giro(1.6F, 0, 0, 178)))
            .addAnimation("cabeza", rotar(giro(0, -40, 0, 0), giro(0.7F, -30, 0, 0), giro(1, 28, 0, 0), giro(1.6F, 28, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 0), giro(0.6F, 30, 0, 0), giro(1, 0, 0, 40), giro(1.6F, 0, 0, 44)))
            .addAnimation("brazoI", rotar(giro(0, 40, 0, 0), giro(0.6F, -30, 0, 0), giro(1, 0, 0, -40), giro(1.6F, 0, 0, -44)))
            .build();

    private static final float[][] MANO = {{0, 1.4F, -3}, {0, 1.4F, 1}}, PANZA = {{0, 2, 3}, {0, -6, 3}, {0, 2, -4}}, QUIJADA = {{0, 4.8F, -3}, {0, 4, -11}}, ESPALDA = {{0, -7, 0}};

    private final ModelPart cadera, torso, cabeza, luz;
    private final ModelPart[] manos, cola, lengua, elTorso, laQuijada, laCabeza;

    BocaModelo(ResourceManager recursos) {
        super("boca", recursos);
        postura("torso", -3, 0, 0);
        postura("cabeza", -26, 0, 0);
        postura("quijada", 13, 0, 0);
        postura("brazoD", -14, 0, 48);
        postura("brazoI", -14, 0, -48);
        postura("codoD", -8, 0, -48);
        postura("codoI", -8, 0, 48);
        postura("manoD", 20, 0, 0);
        postura("manoI", 20, 0, 0);
        postura("lengua", -9, 0, 0);
        postura("lengua2", 28, 0, 0);
        postura("lengua3", 28, 0, 0);
        postura("cola0", -12, 0, 0);
        postura("cola1", -6, 0, 0);
        hondo = 0.8F;
        cadera = hueso("cadera");
        torso = hueso("torso");
        cabeza = hueso("cabeza");
        luz = hueso("luz");
        manos = new ModelPart[] {hueso("manoD"), hueso("manoI")};
        cola = serie("cola");
        lengua = serie("lengua");
        elTorso = new ModelPart[] {torso};
        laQuijada = new ModelPart[] {hueso("quijada")};
        laCabeza = new ModelPart[] {cabeza};
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BOCADO;
            case ATAQUE_LARGO -> SALTO;
            case CONJURAR -> COMER;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case DERRIBADO -> DERRIBADO;
            case LANZADO -> LANZADO;
            case ENRAIZADO -> ENRAIZADO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Boca e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        torso.yRot += Mth.clamp(giroCabeza, -35, 35) * Mth.DEG_TO_RAD * 0.6F;
        float desfase = desfase(e);
        animateWalk(TROTAR, paso + desfase, fuerzaPaso, 1.8F, 2.5F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? MUERTE : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        boolean brusco = a == Accion.TAMBALEO || a == Accion.DERRIBADO || a == Accion.LANZADO;
        fundir(e, edad, muerto ? -1 : a.ordinal(), brusco ? 1.5F : muerto ? 2.5F : 3);
        // las mandíbulas no se cruzan
        cabeza.xRot = Math.min(cabeza.xRot, 0.03F);
        if (muerto || a == Accion.DERRIBADO) root().y -= Math.max(hundido(elTorso, ESPALDA), hundido(laCabeza, ESPALDA));
        else if (a != Accion.LANZADO && e.onGround()) {
            if (a != Accion.ATURDIDO) apoyar(cadera, manos, MANO);
            cadera.y -= a == Accion.ATURDIDO ? hundido(laQuijada, QUIJADA) : Math.max(0, Math.max(hundido(elTorso, PANZA), hundido(laQuijada, QUIJADA)));
        }
        if (!lejos) {
            moverRopa(e, edad, fuerzaPaso);
            for (int i = 0; i < cola.length; i++) cola[i].yRot += lado * (0.3F + i * 0.2F);
            for (int i = 0; i < lengua.length; i++) {
                lengua[i].yRot += Mth.sin(edad * 0.13F - i * 0.9F) * 0.1F * i + lado * 0.3F * i;
                lengua[i].xRot += Mth.sin(edad * 0.1F - i) * 0.06F * i;
            }
        }
        // harta, le brilla todo lo que lleva dentro
        float k = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 900F) : (e.harta() ? 1.35F : 1) + Mth.sin(edad * 0.15F) * 0.06F;
        luz.xScale = luz.yScale = k;
    }
}
