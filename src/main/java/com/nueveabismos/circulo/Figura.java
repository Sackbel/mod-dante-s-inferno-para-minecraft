package com.nueveabismos.circulo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Atrezo dibujado con letras, capa a capa desde el suelo: cada círculo trae el suyo. */
record Figura(String id, int ancho, int largo, List<Celda> celdas) {
    record Celda(int x, int y, int z, BlockState bloque) {}

    static Figura leer(Nodo n) {
        Map<Character, BlockState> claves = new HashMap<>();
        List<Celda> c = new ArrayList<>();
        int y = 1, ancho = 0, largo = 0;
        for (Nodo h : n.hijos()) {
            h.sinHijos();
            if (h.clave().equals("letra")) {
                String l = h.palabra(1, "letra");
                if (l.length() != 1 || l.equals(".")) throw h.fallo("«letra» lleva una sola letra, que no sea el punto");
                claves.put(l.charAt(0), Tema.bloque(h, h.palabra(2, "bloque")));
                h.hasta(3);
                continue;
            }
            // «capa mmm|m.m» o, si se repite hacia arriba, «capa*3 mmm|m.m»; «bajo» sustituye el suelo
            boolean bajo = h.clave().equals("bajo");
            if (!bajo && !h.clave().matches("capa(\\*\\d+)?")) throw h.fallo("en una pieza van «letra», «capa» y «bajo», no «" + h.clave() + "»");
            int veces = h.clave().contains("*") ? Integer.parseInt(h.clave().substring(5)) : 1;
            String[] filas = h.palabra(1, "dibujo").split("\\|");
            h.hasta(2);
            int w = filas[0].length();
            if (ancho == 0) {
                ancho = w;
                largo = filas.length;
            }
            if (largo != filas.length) throw h.fallo("todas las capas deben tener " + largo + " filas");
            for (int v = 0; v < veces; v++) {
                for (int z = 0; z < largo; z++) {
                    if (filas[z].length() != ancho) throw h.fallo("la fila " + (z + 1) + " debe tener " + ancho + " letras");
                    for (int x = 0; x < ancho; x++) {
                        char l = filas[z].charAt(x);
                        if (l == '.') continue;
                        if (!claves.containsKey(l)) throw h.fallo("no se ha dicho qué es la letra «" + l + "»");
                        c.add(new Celda(x - ancho / 2, bajo ? 0 : y, z - largo / 2, claves.get(l)));
                    }
                }
                if (!bajo) y++;
            }
        }
        if (c.isEmpty()) throw n.fallo("la pieza «" + n.palabra(1, "nombre") + "» está vacía");
        return new Figura(n.palabra(1, "nombre"), ancho, largo, c);
    }

    /** {@code giro}: cuartos de vuelta. */
    Figura girada(int giro) {
        giro &= 3;
        if (giro == 0) return this;
        Rotation r = Rotation.values()[giro];
        List<Celda> c = new ArrayList<>();
        for (Celda o : celdas) {
            int x = o.x, z = o.z;
            for (int i = 0; i < giro; i++) {
                int t = x;
                x = -z;
                z = t;
            }
            c.add(new Celda(x, o.y, z, o.bloque.rotate(r)));
        }
        return new Figura(id, giro % 2 == 0 ? ancho : largo, giro % 2 == 0 ? largo : ancho, c);
    }

    int radio() { return Math.max(ancho, largo) / 2 + 1; }
}
