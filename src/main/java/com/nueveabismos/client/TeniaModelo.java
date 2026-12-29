package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tenia;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/**
 * ALTO: destripa. Siete anillos en fila y, encima, la cabeza coronada o la punta. No usa animaciones escritas: cada gesto es una curva del cuerpo entero.
 */
final class TeniaModelo extends EnemigoModelo<Tenia> {
    private static final int N = 7;
    /** Grados que dobla cada anillo, hacia delante, en cada postura. */
    private static final float[] QUIETA = {-10, -14, -8, 8, 16, 20, 20}, ERGUIDA = {-4, -5, 0, 2, 5, 6, 6}, ATRAS = {-18, -18, -14, -6, 4, 12, 18}, MORDER = {30, 24, 20, 14, 8, 2, -4},
            TUMBADA = {74, 14, 2, 0, 0, 0, 0}, FLOJA = {30, 26, 22, 16, 10, 4, 0};
    private static final float BAJO_TIERRA = 100;

    private final ModelPart cabezota, corona, fauce;
    private final ModelPart[] anillos, petalos, puntas;
    private final float[] dobla = new float[N];

    TeniaModelo(ResourceManager recursos) {
        super("tenia", recursos);
        cabezota = hueso("cabezota");
        corona = hueso("corona");
        fauce = hueso("fauce");
        anillos = serie("tenia");
        petalos = serie("petalo");
        puntas = serie("punta");
        hondo = 2.2F;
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

    private void hacia(float[] postura, float k) { for (int i = 0; i < N; i++) dobla[i] = Mth.lerp(k, dobla[i], postura[i]); }

    @Override
    public void setupAnim(Tenia e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        boolean cola = e.esCopia(), muerta = e.muerte.isStarted();
        cabezota.visible = !cola;
        puntas[0].visible = cola;
        float v = edad + desfase(e), t = e.tiempoAccion() + edad - e.tickCount, giro = 0, baja = 0, abre = 0.12F + 0.06F * Mth.sin(v * 0.09F), vaiven = 1, cabeza = 24, retuerce = 0;
        Accion a = e.accion();
        System.arraycopy(QUIETA, 0, dobla, 0, N);
        if (muerta) {
            hacia(FLOJA, Math.min(1, e.muerte.getAccumulatedTime() / 700F));
            vaiven = 0.2F;
            abre = 0.6F;
        } else switch (a) {
            case ATAQUE -> {
                hacia(ATRAS, curva(t, 0, 0, 10, 1, 17, 1.15F, 20, 0));
                hacia(MORDER, curva(t, 17, 0, 20, 1, 27, 1, 40, 0));
                cabeza = curva(t, 0, 24, 17, 40, 20, -6, 27, -6, 40, 24);
                abre = curva(t, 0, 0.1F, 14, 0.9F, 19, 0.9F, 21, -0.1F, 40, 0.1F);
            }
            case ATAQUE_DOBLE -> {
                hacia(MORDER, curva(t, 0, 0, 12, 0.75F, 42, 0.75F, 52, 0));
                giro = curva(t, 0, 0, 12, -80, 16, -88, 20, 64, 27, 80, 31, 84, 35, -66, 42, -66, 52, 0);
            }
            case ATAQUE_IMPARABLE -> {
                hacia(ERGUIDA, curva(t, 0, 0, 14, 1, 31, 1));
                hacia(TUMBADA, curva(t, 30, 0, 34, 1, 46, 1, 62, 0));
                cabeza = curva(t, 0, 24, 14, 0, 46, 0, 62, 24);
                baja = curva(t, 30, 0, 34, -8, 46, -8, 62, 0);
                abre = curva(t, 0, 0.1F, 14, 1, 46, 1, 62, 0.1F);
                if (t < 31) retuerce = Math.min(1, t / 14) * 0.35F;
            }
            case CARGA -> {
                baja = curva(t, 0, 0, 3, -5, 13, BAJO_TIERRA, 37, BAJO_TIERRA, 41, -9, 47, 0);
                hacia(ERGUIDA, curva(t, 0, 0, 6, 1, 47, 1, 62, 0));
                cabeza = curva(t, 0, 24, 6, 0, 47, 0, 62, 24);
                abre = curva(t, 0, 0.1F, 36, 0.1F, 41, 1.1F, 50, 0.1F);
                giro = t < 14 ? t * 9 : 0;
            }
            case CONJURAR -> {
                hacia(ATRAS, curva(t, 0, 0, 18, 1.4F, 31, 1.5F, 36, 0));
                hacia(MORDER, curva(t, 32, 0, 36, 1.1F, 44, 1.1F));
                cabeza = curva(t, 0, 24, 18, 52, 31, 56, 36, -10);
                abre = curva(t, 0, 0.1F, 18, 1.25F, 35, 1.25F, 38, -0.1F);
                retuerce = 0.15F;
            }
            case AGARRAR -> {
                hacia(ERGUIDA, curva(t, 0, 0, 10, 1));
                cabeza = curva(t, 0, -10, 10, 4);
                abre = -0.12F;
                retuerce = 0.3F;
            }
            case CAMBIAR -> {
                hacia(ERGUIDA, curva(t, 0, 0, 10, 1, 40, 1, 46, 0));
                retuerce = curva(t, 0, 0, 8, 1, 24, 1.2F, 28, 0.2F, 46, 0);
                abre = curva(t, 22, 0.1F, 26, 1.2F, 38, 1.2F, 46, 0.1F);
            }
            case TAMBALEO -> {
                hacia(ATRAS, curva(t, 0, 0, 3, 1.4F, 14, 0));
                abre = 0.7F;
            }
            case ESCRIBIR, RENDIDO -> {
                hacia(FLOJA, curva(t, 0, 0, 7, 1.12F, 11, 1));
                cabeza = 6;
                abre = 0.5F + 0.2F * Mth.sin(v * 0.12F);
                vaiven = 0.7F;
            }
            case ATURDIDO, REMATADO -> {
                hacia(TUMBADA, a == Accion.REMATADO ? 1 : curva(t, 0, 0, 7, 1));
                baja = a == Accion.REMATADO ? -13 : curva(t, 0, 0, 7, -13);
                cabeza = 0;
                abre = 0.7F + 0.3F * Mth.sin(v * 0.3F);
                vaiven = 2.6F;
            }
            default -> { }
        }
        if (e.sacudida.isStarted()) {
            float s = 1 - e.sacudida.getAccumulatedTime() / 300F;
            if (s > 0) for (int i = 2; i < N; i++) dobla[i] -= s * 5;
        }
        root().y += baja;
        root().yRot += giro * Mth.DEG_TO_RAD;
        float mira = Mth.clamp(giroCabeza, -60, 60) * Mth.DEG_TO_RAD;
        for (int i = 0; i < N; i++) {
            float onda = Mth.sin(v * 0.055F * (vaiven > 2 ? 2.4F : 1) + i * 0.75F) * 3.4F * vaiven + Mth.sin(v * 0.9F + i * 1.3F) * 13 * retuerce;
            anillos[i].xRot += (dobla[i] + Mth.sin(v * 0.047F + i * 0.6F) * 2 * vaiven) * Mth.DEG_TO_RAD;
            anillos[i].zRot += onda * Mth.DEG_TO_RAD;
            if (vaiven == 1 && (i == 2 || i == 5)) anillos[i].yRot += mira * 0.5F;
        }
        cabezota.xRot += (cabeza - inclinacion * 0.3F) * Mth.DEG_TO_RAD;
        fundir(e, edad, muerta ? -1 : a.ordinal(), a == Accion.TAMBALEO ? 1.5F : 4);
        hinchar(a == Accion.AGARRAR && !muerta ? N + 0.5F - t * 0.16F % (N + 2) : -9, v);
        for (int i = 0; i < 4; i++) {
            float g = i * Mth.HALF_PI, k = abre * 0.95F;
            petalos[i].xRot += Mth.cos(g) * k;
            petalos[i].zRot += Mth.sin(g) * k;
        }
        fauce.xScale = fauce.zScale = 0.8F + Math.max(0, abre) * 0.6F;
        corona.y += Mth.sin(v * 0.07F) * 0.4F;
        for (int i = 0; i < puntas.length; i++) {
            puntas[i].xRot += (0.2F + Mth.sin(v * 0.13F - i * 0.8F) * 0.2F) * (a == Accion.ATAQUE || a == Accion.ATAQUE_IMPARABLE ? 0.2F : 1);
            puntas[i].zRot += Mth.sin(v * 0.1F - i * 0.9F) * 0.24F;
        }
    }

    /** Lo que se ha tragado va bajando: ensancha los anillos por donde pasa. El tamaño de un hueso lo heredan los siguientes, así que se deshace en cada uno. */
    private void hinchar(float donde, float v) {
        float antes = 1;
        for (int i = 0; i < N; i++) {
            float d = i - donde, k = 1 + 0.42F * (float) Math.exp(-d * d * 0.8F) + 0.02F * Mth.sin(v * 0.12F + i);
            anillos[i].xScale = anillos[i].zScale = k / antes;
            antes = k;
        }
        cabezota.xScale = cabezota.zScale = puntas[0].xScale = puntas[0].zScale = 1 / antes;
    }
}
