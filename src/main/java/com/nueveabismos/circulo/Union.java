package com.nueveabismos.circulo;

import java.util.ArrayList;
import java.util.List;

/** Camino entre dos salas: sale del centro de una, pasa por donde se diga y llega al centro de la otra. */
final class Union {
    enum Tipo { PASILLO, SENDERO, PUENTE, RAICES, CAIDA }

    final Nodo nodo;
    final Tipo tipo;
    final Sala a, b;
    int ancho = 5, alto = 5;
    boolean baranda;
    Tema tema;
    final List<int[]> puntos = new ArrayList<>();
    /** Trozo del camino que queda fuera de las dos salas. */
    double sale, llega;
    int caeX, caeZ;

    Union(Nodo nodo, Tipo tipo, Sala a, Sala b) {
        this.nodo = nodo;
        this.tipo = tipo;
        this.a = a;
        this.b = b;
        tema = a.tema;
    }

    double mitad() { return ancho / 2.0; }

    /** Con todos los puntos puestos, dónde deja una sala y dónde entra en la otra. */
    void trazar() {
        double total = largo();
        sale = 0;
        while (sale < total && a.dentro((int) Math.floor(punto(sale)[0]), (int) Math.floor(punto(sale)[1]))) sale += 0.25;
        llega = total;
        while (llega > 0 && b.dentro((int) Math.floor(punto(llega)[0]), (int) Math.floor(punto(llega)[1]))) llega -= 0.25;
        if (llega - sale < 1.5) throw nodo.fallo("«" + a.id + "» y «" + b.id + "» están pegadas: deja al menos 3 bloques entre ellas");
        if (tipo == Tipo.PUENTE && a.y != b.y) throw nodo.fallo("un puente une salas a la misma altura");
        if (Math.abs(a.y - b.y) > (llega - sale) * 0.8 && tipo != Tipo.RAICES) throw nodo.fallo("la cuesta es demasiado empinada: " + Math.abs(a.y - b.y) + " de alto en " + Math.round(llega - sale) + " de largo");
    }

    double largo() {
        double t = 0;
        for (int i = 1; i < puntos.size(); i++) t += Math.hypot(puntos.get(i)[0] - puntos.get(i - 1)[0], puntos.get(i)[1] - puntos.get(i - 1)[1]);
        return t;
    }

    double[] punto(double s) {
        for (int i = 1; i < puntos.size(); i++) {
            int[] p = puntos.get(i - 1), q = puntos.get(i);
            double l = Math.hypot(q[0] - p[0], q[1] - p[1]);
            if (s <= l || i == puntos.size() - 1) return new double[] {p[0] + 0.5 + (q[0] - p[0]) * s / l, p[1] + 0.5 + (q[1] - p[1]) * s / l};
            s -= l;
        }
        throw new IllegalStateException();
    }

    /** A qué distancia del camino está esa columna, y a qué altura de él. */
    double[] cerca(int x, int z) {
        double mejor = Double.MAX_VALUE, en = 0, antes = 0;
        for (int i = 1; i < puntos.size(); i++) {
            int[] p = puntos.get(i - 1), q = puntos.get(i);
            double dx = q[0] - p[0], dz = q[1] - p[1], l = Math.hypot(dx, dz), t = Math.clamp(((x - p[0]) * dx + (z - p[1]) * dz) / (l * l), 0, 1);
            double d = Math.hypot(x - p[0] - dx * t, z - p[1] - dz * t);
            if (d < mejor) {
                mejor = d;
                en = antes + t * l;
            }
            antes += l;
        }
        return new double[] {mejor, en};
    }

    /** Altura del suelo, en medios bloques. */
    double suelo(double s) {
        double t = Math.clamp((s - sale - 1) / Math.max(1, llega - sale - 2), 0, 1);
        return Math.round((a.y + (b.y - a.y) * t) * 2) / 2.0;
    }
}
