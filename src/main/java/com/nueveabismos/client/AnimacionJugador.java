package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Poses del jugador por fotogramas clave, mezcladas con la animación normal del juego. */
public final class AnimacionJugador {
    private static final float MEZCLA = 2.5F;
    private static final int N = 9;
    private static final Map<Integer, Anim> ACTIVAS = new HashMap<>();
    private static final EnumMap<Movimiento, float[][]> CLAVES = new EnumMap<>(Movimiento.class);

    private static final class Anim {
        Movimiento movimiento = Movimiento.NINGUNO;
        float inicio, angulo, pausaDesde = -1, pausa;
        /** Pose mostrada en el último fotograma y pose de la que parte la mezcla. */
        final float[] ultima = new float[N];
        float[] origen;

        float tiempo(float edad) {
            if (pausaDesde >= 0) {
                if (edad < pausaDesde + pausa) return Math.max(0, pausaDesde - inicio);
                inicio += pausa;
                pausaDesde = -1;
            }
            return Math.max(0, edad - inicio);
        }
    }

    // tick | brazo derecho x,y,z | brazo izquierdo x,y,z | torso giro, inclinación | giro del filo
    static {
        CLAVES.put(Movimiento.LIGERO1, new float[][] {
                {0, -30, 0, 25, -40, 20, 0, 40, 0, 90}, {3, -28, 0, 35, -45, 25, 0, 62, 4, 90},
                {6, -14, 0, 5, -42, 20, 0, -45, 12, 90}, {9, -14, 0, 0, -40, 15, 0, -58, 8, 90},
                {13, -25, 0, 0, -20, 5, 0, -25, 3, 45}});
        CLAVES.put(Movimiento.LIGERO2, new float[][] {
                {0, -20, 0, 0, -45, 15, 0, -50, 5, -90}, {3, -20, 0, 0, -45, 15, 0, -66, 6, -90},
                {6, -14, 0, 10, -42, 20, 0, 42, 12, -90}, {9, -16, 0, 20, -42, 20, 0, 58, 8, -90},
                {13, -25, 0, 5, -20, 5, 0, 25, 3, -45}});
        CLAVES.put(Movimiento.LIGERO3, new float[][] {
                {0, -80, 0, 40, -60, 25, 0, 45, -4, 60}, {4, -115, 0, 45, -75, 30, 0, 66, -8, 55},
                {7, -35, 0, -5, -45, 20, 0, -50, 18, 70}, {10, -20, 0, -10, -35, 15, 0, -62, 16, 70},
                {14, -20, 0, 0, -20, 5, 0, -25, 4, 35}});
        CLAVES.put(Movimiento.LIGERO4, new float[][] {
                {0, -90, 0, 5, -90, 25, 0, -10, -5, 0}, {6, -178, 0, 8, -170, 22, 0, 6, -16, 0},
                {9, -45, 0, 0, -48, 28, 0, 0, 26, 0}, {15, -28, 0, 0, -32, 28, 0, 0, 30, 0},
                {21, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.PESADO, new float[][] {
                {0, -80, 0, 15, -80, 25, 0, 20, -5, 0}, {8, -185, 0, 14, -172, 20, 0, 28, -18, 0},
                {11, -42, 0, -4, -46, 28, 0, -12, 30, 0}, {17, -26, 0, -4, -30, 28, 0, -14, 32, 0},
                {23, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.CARGANDO, new float[][] {
                {0, -40, 0, 20, -40, 20, 0, 30, 4, 90}, {12, -48, 0, 42, -55, 30, 0, 74, 16, 90},
                {60, -50, 0, 46, -55, 30, 0, 80, 18, 90}});
        CLAVES.put(Movimiento.CARGADO, new float[][] {
                {0, -48, 0, 42, -55, 30, 0, 70, 14, 90}, {4, -16, 0, 25, -50, 20, 0, 20, 12, 90},
                {14, -14, 0, 10, -50, 15, 0, -30, 12, 90}, {24, -22, 0, 0, -15, 0, 0, 0, 2, 45}});
        CLAVES.put(Movimiento.ESQUIVA, new float[][] {
                {0, -30, 0, 10, -30, 0, -10, 0, 10, 0}, {3, -75, 0, 0, -75, 0, 0, 0, 34, 0},
                {7, -70, 0, 0, -70, 0, 0, 0, 34, 0}, {10, -20, 0, 5, -10, 0, -5, 0, 6, 0}});
        CLAVES.put(Movimiento.BLOQUEO, new float[][] {
                {0, -60, -20, -10, -60, 25, 0, 0, 4, 90}, {2, -78, -35, -20, -82, 38, 0, 10, 8, 90}});
        CLAVES.put(Movimiento.PARRY, new float[][] {
                {0, -78, -35, -20, -82, 38, 0, 10, 8, 90}, {2, -110, 20, 40, -70, 20, 0, 48, -6, 90},
                {9, -45, 0, 15, -30, 10, 0, 20, 0, 60}});
        CLAVES.put(Movimiento.REMATE, new float[][] {
                {0, -60, 0, 10, -60, 25, 0, 20, 4, 0}, {7, -100, 0, 25, -100, 25, 0, 34, -4, 0},
                {15, -188, 0, 10, -180, 18, 0, 10, -20, 0}, {19, -35, 0, 0, -38, 28, 0, 0, 34, 0},
                {27, -30, 0, 0, -34, 28, 0, 0, 34, 0}, {34, -20, 0, 0, -10, 0, 0, 0, 0, 0}});
    }

    private AnimacionJugador() {}

    static void iniciar(Player j, Movimiento m, float angulo) {
        Anim a = ACTIVAS.computeIfAbsent(j.getId(), i -> new Anim());
        a.movimiento = m;
        a.angulo = angulo;
        a.inicio = j.tickCount;
        a.pausaDesde = -1;
        a.origen = a.ultima.clone();
    }

    /** Congela la animación un instante al golpear, para que se note el peso. */
    static void pausar(Player j, Paquetes.Fuerza fuerza, float parcial) {
        Anim a = ACTIVAS.get(j.getId());
        if (a == null || a.pausaDesde >= 0) return;
        a.pausaDesde = j.tickCount + parcial;
        a.pausa = switch (fuerza) { case LEVE -> 1; case BLOQUEADO -> 1; case FUERTE, PARRY -> 2.2F; case REMATE -> 3.5F; };
    }

    static Movimiento movimiento(Player j) {
        Anim a = ACTIVAS.get(j.getId());
        return a == null ? Movimiento.NINGUNO : a.movimiento;
    }

    static float tiempo(Player j) {
        Anim a = ACTIVAS.get(j.getId());
        return a == null ? 0 : a.tiempo(j.tickCount);
    }

    static void limpiar() { ACTIVAS.clear(); }

    public static void aplicar(Player j, PlayerModel<?> m, float edad) {
        Anim a = ACTIVAS.computeIfAbsent(j.getId(), i -> new Anim());
        float[] normal = {m.rightArm.xRot, m.rightArm.yRot, m.rightArm.zRot, m.leftArm.xRot, m.leftArm.yRot,
                m.leftArm.zRot, m.body.yRot, m.body.xRot, 0};
        float t = a.tiempo(edad);
        float[] pose = normal;
        if (a.movimiento != Movimiento.NINGUNO) {
            pose = muestrear(CLAVES.get(a.movimiento), t);
        } else if (a.origen == null || t >= MEZCLA * 2) {
            a.origen = null;
            System.arraycopy(normal, 0, a.ultima, 0, N);
            return;
        }
        float mezcla = a.origen == null ? 1 : suave(t / (a.movimiento == Movimiento.NINGUNO ? MEZCLA * 2 : MEZCLA));
        for (int i = 0; i < N; i++) {
            a.ultima[i] = a.origen == null ? pose[i] : Mth.lerp(mezcla, a.origen[i], pose[i]);
        }
        float[] p = a.ultima;
        float giro = p[6];
        m.rightArm.setRotation(p[0], p[1] + giro, p[2]);
        m.leftArm.setRotation(p[3], p[4] + giro, p[5]);
        m.body.yRot = giro;
        m.body.xRot = p[7];
        m.rightArm.z = Mth.sin(giro) * 5;
        m.rightArm.x = -Mth.cos(giro) * 5;
        m.leftArm.z = -Mth.sin(giro) * 5;
        m.leftArm.x = Mth.cos(giro) * 5;
        // las piernas siguen la cadera cuando el torso se inclina
        float cadera = 12 * Mth.sin(p[7]);
        m.rightLeg.z = m.leftLeg.z = cadera;
        if (a.movimiento == Movimiento.ESQUIVA) {
            m.rightLeg.xRot = -1.1F;
            m.leftLeg.xRot = -0.8F;
        } else if (a.movimiento.esAtaque() && j.walkAnimation.speed() < 0.3F) {
            m.rightLeg.xRot = 0.35F;
            m.leftLeg.xRot = -0.35F;
        }
        m.jacket.copyFrom(m.body);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
    }

    private static float[] muestrear(float[][] c, float t) {
        int i = 1;
        while (i < c.length - 1 && t > c[i][0]) i++;
        float f = suave((t - c[i - 1][0]) / (c[i][0] - c[i - 1][0]));
        float[] r = new float[N];
        for (int k = 0; k < N; k++) r[k] = Mth.lerp(f, c[i - 1][k + 1], c[i][k + 1]) * Mth.DEG_TO_RAD;
        return r;
    }

    private static float suave(float f) {
        f = Mth.clamp(f, 0, 1);
        return f * f * (3 - 2 * f);
    }

    /** Voltereta de la esquiva y giro completo del ataque cargado. */
    public static void girarCuerpo(Player j, PoseStack pose, float edad) {
        Anim a = ACTIVAS.get(j.getId());
        if (a == null) return;
        float t = a.tiempo(edad);
        if (a.movimiento == Movimiento.ESQUIVA) {
            float f = suave(t / 9);
            float centro = 0.75F;
            pose.translate(0, centro - 0.35F * Mth.sin(f * Mth.PI), 0);
            pose.mulPose(Axis.YP.rotationDegrees(-a.angulo));
            pose.mulPose(Axis.XP.rotationDegrees(-360 * f));
            pose.mulPose(Axis.YP.rotationDegrees(a.angulo));
            pose.translate(0, -centro, 0);
        } else if (a.movimiento == Movimiento.CARGADO) {
            pose.mulPose(Axis.YP.rotationDegrees(360 * suave((t - 3) / 11)));
        }
    }

    public static void girarArma(Player j, PoseStack pose) {
        Anim a = ACTIVAS.get(j.getId());
        if (a != null && a.ultima[8] != 0) pose.mulPose(Axis.YP.rotation(a.ultima[8]));
    }
}
