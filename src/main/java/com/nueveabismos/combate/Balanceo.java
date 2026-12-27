package com.nueveabismos.combate;

import net.minecraft.world.phys.Vec3;

/** Péndulo de la Segadora enganchada a una raíz. Lo mueve el cliente del propio jugador. */
public final class Balanceo {
    /** Altura de la mano sobre los pies: el punto que cuelga de la raíz. */
    public static final double MANO = 1.6;
    private static final double GRAVEDAD = 0.05, ROCE = 0.997, EMPUJE = 0.014, MAXIMA = 1.25;

    private Balanceo() {}

    /** La cuerda se recoge un poco al engancharse, para despegar del suelo. */
    public static double largo(Vec3 mano, Vec3 raiz) { return Math.max(3, mano.distanceTo(raiz) - 1.6); }

    public static Vec3 impulsoInicial(Vec3 mano, Vec3 raiz) {
        Vec3 d = raiz.subtract(mano).multiply(1, 0, 1);
        return (d.lengthSqr() < 0.01 ? Vec3.ZERO : d.normalize().scale(0.38)).add(0, 0.3, 0);
    }

    /** Desplazamiento del siguiente tick. {@code previa}: lo que se movió de verdad en el anterior. */
    public static Vec3 paso(Vec3 mano, Vec3 previa, Vec3 raiz, double largo, Vec3 empuje) {
        Vec3 v = previa.scale(ROCE).add(empuje.x * EMPUJE, -GRAVEDAD, empuje.z * EMPUJE);
        Vec3 radio = mano.add(v).subtract(raiz);
        // la cuerda cede poco a poco si al engancharse era más corta que la distancia
        double limite = Math.max(largo, mano.distanceTo(raiz) - 0.22);
        if (radio.length() > limite) v = raiz.add(radio.normalize().scale(limite)).subtract(mano);
        return v.length() > MAXIMA ? v.normalize().scale(MAXIMA) : v;
    }

    /** Al soltarse sale despedido en la dirección en que iba. */
    public static Vec3 alSoltar(Vec3 v) { return new Vec3(v.x * 1.35, Math.max(v.y, 0) * 0.8 + 0.42, v.z * 1.35); }
}
