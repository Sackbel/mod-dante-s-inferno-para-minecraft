package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Sierpe;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. El cuello es una curva y la cola otra: cada gesto las cambia enteras. Por fuera, todo son caras; la de delante es la que se ha puesto. */
final class SierpeModelo extends EnemigoModelo<Sierpe> {
    private static final int N = 7, COLA = 13;
    /** Grados que dobla cada anillo hacia delante, en cada postura. */
    private static final float[] QUIETA = {-20, -17, -7, 6, 14, 15, 9}, ERGUIDA = {-6, -7, -2, 3, 5, 5, 2}, ATRAS = {-34, -24, -8, 12, 24, 22, 12}, MORDER = {40, 26, 16, 4, -6, -14, -16}, TUMBADA = {62, 24, 4, -2, -4, -4, -2}, ESCONDE = {-10, -4, 14, 30, 34, 34, 30},
            ATENTA = {4, -8, -14, -2, 14, 20, 16}, SIN_FUERZA = {24, 16, 6, 14, 20, 14, 8};

    private final ModelPart cabeza, quijada, lengua, ojos, capuchaD, capuchaI, punta;
    private final ModelPart[] anillos, cuerpo, caras;
    private final float[] dobla = new float[N];

    SierpeModelo(ResourceManager recursos) {
        super("sierpe", recursos);
        cabeza = hueso("cabezota");
        quijada = hueso("quijada");
        lengua = hueso("lengua");
        ojos = hueso("ojos");
        capuchaD = hueso("capuchaD");
        capuchaI = hueso("capuchaI");
        punta = hueso("punta");
        anillos = serie("anillo");
        cuerpo = serie("cuerpo");
        caras = serie("cara");
        hondo = 6;
        escala = 1.5F;
    }

    private void hacia(float[] postura, float k) { for (int i = 0; i < N; i++) dobla[i] = Mth.lerp(k, dobla[i], postura[i]); }

    @Override
    public void setupAnim(Sierpe e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        boolean muerta = e.muerte.isStarted();
        float v = edad + desfase(e), t = e.tiempoAccion() + edad - e.tickCount, anda = Math.min(1, fuerzaPaso * 1.6F);
        // hacia dónde mira la cara respecto al frente, cuánto abre la boca y la capucha, giro del cuello y de la cola
        float cae = 0, abre = 4, ala = 0.25F, giro = 0, azota = 0, vaiven = 1, tiembla = 0, ladea = 0;
        int cara = e.cara();
        Accion a = e.accion();
        System.arraycopy(QUIETA, 0, dobla, 0, N);
        if (muerta) {
            hacia(TUMBADA, Math.min(1, e.muerte.getAccumulatedTime() / 900F));
            vaiven = 0.2F;
        } else switch (a) {
            case ATAQUE -> {
                hacia(ATRAS, curva(t, 0, 0, 12, 1, 20, 1.12F, 24, 0));
                hacia(MORDER, curva(t, 20, 0, 24, 1, 31, 1, 46, 0));
                cae = curva(t, 0, 0, 14, -10, 24, 18, 31, 16, 46, 0);
                abre = curva(t, 0, 4, 14, 46, 23, 58, 25, 0, 46, 4);
                ala = curva(t, 0, 0.25F, 12, 1, 22, 1.1F, 26, -0.2F, 46, 0.25F);
            }
            case ATAQUE_DOBLE -> {
                hacia(MORDER, curva(t, 0, 0, 14, 0.5F, 46, 0.5F, 60, 0));
                giro = curva(t, 0, 0, 14, -62, 19, -70, 23, 52, 29, 64, 37, 70, 41, -56, 48, -60, 60, 0);
                abre = curva(t, 0, 4, 16, 34, 44, 34, 60, 4);
                ladea = giro * 0.25F;
            }
            case ATAQUE_IMPARABLE -> {
                hacia(ERGUIDA, curva(t, 0, 0, 16, 1, 48, 1, 64, 0));
                ala = curva(t, 0, 0.25F, 14, 1.2F, 46, 1.2F, 64, 0.25F);
                azota = curva(t, 0, 0, 30, -40, 34, -46, 40, 300, 46, 314, 64, 360);
                abre = curva(t, 0, 4, 14, 40, 46, 40, 60, 4);
                tiembla = t < 34 ? Math.min(1, t / 20) : 0;
            }
            // se tapa la cara con la capucha, y cuando la enseña ya es otra
            case CONJURAR -> {
                hacia(ESCONDE, curva(t, 0, 0, 11, 1, 15, 1, 24, 0));
                hacia(ERGUIDA, curva(t, 14, 0, 24, 1, 40, 1));
                cae = curva(t, 0, 0, 11, 50, 15, 50, 24, -8);
                ala = curva(t, 0, 0.25F, 10, -0.9F, 15, -0.9F, 24, 1.1F);
            }
            case DISPUTAR -> {
                hacia(ATENTA, curva(t, 0, 0, 12, 1));
                cae = 6;
                ladea = 14 * Mth.sin(v * 0.05F);
                ala = 0.05F;
                vaiven = 1.6F;
            }
            case CAMBIAR -> {
                hacia(ESCONDE, curva(t, 0, 0, 12, 1, 20, 1, 27, 0));
                hacia(ATRAS, curva(t, 21, 0, 27, 1, 40, 1, 46, 0));
                cae = curva(t, 12, 50, 20, 50, 27, -30, 40, -26, 46, 0);
                abre = curva(t, 20, 4, 27, 62, 40, 56, 46, 4);
                ala = curva(t, 0, 0.25F, 12, -0.8F, 20, -0.8F, 27, 1.3F, 46, 0.3F);
                tiembla = 1;
            }
            case TAMBALEO -> {
                hacia(ATRAS, curva(t, 0, 0, 4, 1.2F, 14, 0));
                abre = 44;
            }
            case ATURDIDO, REMATADO, RENDIDO -> {
                hacia(a == Accion.RENDIDO ? SIN_FUERZA : TUMBADA, a == Accion.REMATADO ? 1 : curva(t, 0, 0, 8, 1));
                cae = 10;
                abre = 22 + 6 * Mth.sin(v * 0.16F);
                ala = -0.3F;
                vaiven = 0.7F;
            }
            default -> {
                if (e.abierto()) {
                    hacia(SIN_FUERZA, 0.75F);
                    ladea = 12 * Mth.sin(v * 0.18F);
                    abre = 24;
                    ala = -0.25F;
                    vaiven = 1.8F;
                }
            }
        }
        if (e.sacudida.isStarted()) {
            float s = 1 - e.sacudida.getAccumulatedTime() / 300F;
            if (s > 0) for (int i = 2; i < N; i++) dobla[i] -= s * 4;
        }
        float suma = 0, mira = Mth.clamp(giroCabeza, -50, 50);
        for (int i = 0; i < N; i++) {
            float x = dobla[i] + Mth.sin(v * 0.05F + i * 0.6F) * 1.6F * vaiven;
            suma += x;
            anillos[i].xRot += x * Mth.DEG_TO_RAD;
            anillos[i].zRot += (Mth.sin(v * 0.06F * (vaiven > 1.7F ? 2 : 1) + i * 0.8F) * 3 * vaiven + Mth.sin(v * 1.1F + i) * 1.6F * tiembla) * Mth.DEG_TO_RAD;
            anillos[i].yRot += (giro + mira * 0.5F) / N * Mth.DEG_TO_RAD;
        }
        // la cara va derecha, se doble como se doble el cuello
        cabeza.xRot += (cae - suma + inclinacion * 0.3F) * Mth.DEG_TO_RAD;
        cabeza.zRot += ladea * Mth.DEG_TO_RAD;
        cabeza.yRot += mira * 0.4F * Mth.DEG_TO_RAD;
        fundir(e, edad, muerta ? -1 : a.ordinal(), a == Accion.TAMBALEO ? 1.5F : 4);
        quijada.xRot += abre * Mth.DEG_TO_RAD;
        lengua.zScale = 0.2F + Math.max(0, Mth.sin(v * 0.23F) * Mth.sin(v * 0.041F)) * 1.6F;
        lengua.xRot = Mth.sin(v * 0.9F) * 0.12F;
        capuchaD.yRot -= ala * 0.55F;
        capuchaI.yRot += ala * 0.55F;
        // quieta, enroscada; andando se estira y culebrea
        float rosca = Mth.lerp(anda, 27, 0);
        for (int i = 0; i < COLA; i++) {
            float ola = Mth.sin(v * 0.05F - i * 0.7F) * 4 * (1 - anda) + Mth.sin(paso * 0.55F - i * 0.75F) * 24 * anda * (i == 0 ? 0.5F : 1);
            cuerpo[i].yRot += (rosca * (i == 0 ? 1.2F : 1) + ola) * Mth.DEG_TO_RAD;
        }
        if (azota != 0) cuerpo[0].yRot += azota * Mth.DEG_TO_RAD;
        punta.yRot += Mth.sin(v * 0.4F) * 0.3F;
        punta.xRot += 0.35F;
        for (int i = 0; i < caras.length; i++) {
            caras[i].visible = i == cara;
            if (i != cara || !e.floja()) continue;
            caras[i].zRot += 0.2F + Mth.sin(v * 0.35F) * 0.16F;
            caras[i].xRot += 0.18F;
        }
        ojos.visible = cara != Sierpe.DOBLE;
        ojos.xScale = ojos.yScale = e.estaAtacando() ? 1.4F : cara == Sierpe.NINGUNA ? 1.8F : 1;
    }

    /** Pasa por esos valores, suavizando entre uno y otro: tick, valor, tick, valor... */
    private static float curva(float t, float... p) {
        if (t <= p[0]) return p[1];
        for (int i = 2; i < p.length; i += 2) if (t < p[i]) {
            float f = (t - p[i - 2]) / (p[i] - p[i - 2]);
            return Mth.lerp(f * f * (3 - 2 * f), p[i - 1], p[i + 1]);
        }
        return p[p.length - 1];
    }
}
