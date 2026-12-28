package com.nueveabismos.circulo;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Locale;
import net.minecraft.util.Mth;

/** Un sitio del círculo: dónde está, qué planta tiene y qué hay dentro. Lo de dentro se mide desde su centro. */
final class Sala {
    enum Forma { RECTANGULAR, OCHAVADA, REDONDA, IRREGULAR, CRUZ }

    final Nodo nodo;
    final String id;
    int x, y, z, ancho, largo, muro = 8, pilares = 8, roto, hondo = 3;
    Forma forma;
    boolean techo;
    Tema tema;
    /** Suelo llano y despejado, donde puede salir un enemigo. */
    final LongArrayList claros = new LongArrayList();

    Sala(Nodo nodo) {
        this.nodo = nodo;
        id = nodo.palabra(1, "nombre");
        nodo.hasta(2);
    }

    /** Apunta lo que diga esa línea de la propia sala, o devuelve false si habla de lo que hay dentro. */
    boolean leer(Nodo n, java.util.function.BiFunction<Nodo, String, Tema> temas) {
        switch (n.clave()) {
            case "en" -> {
                x = n.numero(1, "x");
                y = n.numero(2, "y");
                z = n.numero(3, "z");
                n.hasta(4);
            }
            case "forma" -> {
                String f = n.palabra(1, "forma");
                try {
                    forma = Forma.valueOf(f.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) { throw n.fallo("no hay forma «" + f + "»: " + java.util.Arrays.toString(Forma.values()).toLowerCase(Locale.ROOT)); }
                ancho = n.numero(2, "ancho");
                largo = n.numero(3, "largo", ancho);
                n.hasta(4);
                if (ancho < 4 || largo < 4 || ancho > 60 || largo > 60) throw n.fallo("el ancho y el largo van del centro al muro: de 4 a 60");
            }
            case "tema" -> tema = temas.apply(n, n.palabra(1, "tema"));
            case "muro" -> muro = n.numero(1, "alto");
            case "techo" -> techo = true;
            case "pilares" -> pilares = n.numero(1, "cada cuánto");
            case "roto" -> roto = n.numero(1, "cuánto");
            case "hondo" -> hondo = n.numero(1, "cuánto");
            default -> { return false; }
        }
        n.sinHijos();
        return true;
    }

    void comprobar() {
        if (forma == null) throw nodo.fallo("a la sala «" + id + "» le falta «forma»");
        if (tema == null) throw nodo.fallo("a la sala «" + id + "» le falta «tema»");
        if (muro != 0 && muro < 4) throw nodo.fallo("el muro de «" + id + "» mide 0 o al menos 4");
        if (techo && muro == 0) throw nodo.fallo("«" + id + "» no puede tener techo sin muro");
    }

    /** Cuánto falta para el borde: negativo dentro, positivo fuera. */
    double borde(int px, int pz) {
        double dx = px - x, dz = pz - z, ax = Math.abs(dx), az = Math.abs(dz);
        return switch (forma) {
            case RECTANGULAR -> Math.max(ax - ancho, az - largo);
            case OCHAVADA -> Math.max(Math.max(ax - ancho, az - largo), (ax + az - (ancho + largo) * 0.74) * 0.707);
            case REDONDA -> (Math.sqrt(dx * dx / (ancho * ancho) + dz * dz / (largo * largo)) - 1) * Math.min(ancho, largo);
            case IRREGULAR -> {
                double a = Mth.atan2(dz, dx), k = x * 0.7 + z * 1.3 + y;
                double bulto = 1 - 0.09 - 0.05 * Math.sin(3 * a + k) - 0.05 * Math.sin(5 * a + k * 2) - 0.03 * Math.sin(11 * a + k * 3);
                yield (Math.sqrt(dx * dx / (ancho * ancho) + dz * dz / (largo * largo)) / bulto - 1) * Math.min(ancho, largo);
            }
            case CRUZ -> Math.min(Math.max(ax - ancho, az - largo * 0.42), Math.max(ax - ancho * 0.42, az - largo));
        };
    }

    boolean dentro(int px, int pz) { return borde(px, pz) <= 0; }
    /** En la sala y a su altura, aunque sea subido a algo o en un hoyo. */
    boolean contiene(double px, double py, double pz) { return Math.abs(py - y - 1) < 7 && dentro(Mth.floor(px), Mth.floor(pz)); }

    /** Medida a lo largo del borde, para repartir los pilares. */
    int vuelta(int px, int pz) {
        if (forma == Forma.REDONDA || forma == Forma.IRREGULAR) return Mth.floor(Mth.atan2(pz - z, px - x) * (ancho + largo) / 2);
        return Math.abs(px - x) >= ancho || forma == Forma.CRUZ && Math.abs(px - x) >= ancho * 0.42 && Math.abs(pz - z) < largo ? pz - z : px - x;
    }

    int bajo() { return y - hondo - 2; }
    int alto() { return y + Math.max(muro, 4) + (techo ? 3 : 1); }
}
