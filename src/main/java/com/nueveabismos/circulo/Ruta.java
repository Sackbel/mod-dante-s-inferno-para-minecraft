package com.nueveabismos.circulo;

import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Un camino por puntos, relativo al origen del círculo: cuánto se lleva andado, qué hay a esa altura y dónde se pisa. */
final class Ruta {
    /** Hasta dónde se busca el suelo por encima y por debajo de la sala desde la que se mide. */
    private static final int SUBE = 7, BAJA = 3;

    private final Obra o;
    private final int base;
    private final double[][] puntos;
    private final double[] andado;

    /** {@code puntos}: x y z del círculo. */
    Ruta(Obra o, Sala desde, List<double[]> puntos) {
        this.o = o;
        base = desde.y;
        this.puntos = puntos.toArray(double[][]::new);
        andado = new double[puntos.size()];
        for (int i = 1; i < andado.length; i++) andado[i] = andado[i - 1] + Math.hypot(this.puntos[i][0] - this.puntos[i - 1][0], this.puntos[i][1] - this.puntos[i - 1][1]);
    }

    double largo() { return andado[andado.length - 1]; }
    double andado(int punto) { return andado[punto]; }

    /** Lo andado por quien está ahí. */
    double donde(double x, double z) {
        double mejor = Double.MAX_VALUE, s = 0;
        for (int i = 1; i < puntos.length; i++) {
            double[] a = puntos[i - 1], b = puntos[i];
            double bx = b[0] - a[0], bz = b[1] - a[1], t = Mth.clamp(((x - a[0]) * bx + (z - a[1]) * bz) / (bx * bx + bz * bz), 0, 1);
            double d = Math.hypot(x - a[0] - bx * t, z - a[1] - bz * t);
            if (d >= mejor) continue;
            mejor = d;
            s = andado[i - 1] + (andado[i] - andado[i - 1]) * t;
        }
        return s;
    }

    /** x y z a esa altura del camino, apartado {@code lado} bloques. */
    double[] en(double s, double lado) {
        int i = tramo(s);
        double[] a = puntos[i - 1], b = puntos[i];
        double l = andado[i] - andado[i - 1], t = Mth.clamp((s - andado[i - 1]) / l, 0, 1), dx = (b[0] - a[0]) / l, dz = (b[1] - a[1]) / l;
        return new double[] {a[0] + (b[0] - a[0]) * t - dz * lado, a[1] + (b[1] - a[1]) * t + dx * lado};
    }

    /** Hacia dónde se avanza ahí, en grados. */
    float giro(double s) {
        int i = tramo(s);
        return (float) (Mth.atan2(puntos[i][1] - puntos[i - 1][1], puntos[i][0] - puntos[i - 1][0]) * Mth.RAD_TO_DEG) - 90;
    }

    private int tramo(double s) {
        int i = 1;
        while (i < puntos.length - 1 && s > andado[i]) i++;
        return i;
    }

    /** Altura a la que se está de pie en esa columna, o null si no se cabe. */
    Integer pie(double x, double z) {
        int px = Mth.floor(x), pz = Mth.floor(z);
        // de abajo arriba: por encima de la calle hay aleros y cosas flotando
        for (int y = base - BAJA; y <= base + SUBE; y++)
            if (Lienzo.alto(o.lienzo.en(px, y, pz)) == 1 && Lienzo.alto(o.lienzo.en(px, y + 1, pz)) == 0) return Lienzo.alto(o.lienzo.en(px, y + 2, pz)) == 0 ? y + 1 : null;
        return null;
    }

    /** De pie en mitad del camino: a un lado si justo ahí hay algo. */
    Vec3 pisar(double s) {
        for (double lado : new double[] {0, 1, -1, 2, -2}) {
            double[] p = en(s, lado);
            Integer y = pie(p[0], p[1]);
            if (y != null) return new Vec3(p[0], y, p[1]);
        }
        return null;
    }
}
