package com.nueveabismos.circulo;

import java.util.Map;
import java.util.TreeMap;

/** Qué círculos hay y qué número de nivel tiene cada uno. El primero es el 11; el 99 es inventado, para probar. */
public final class Circulos {
    public static final int BASE = 10, FERIA = 99;
    private static final Map<Integer, String> NIVELES = new TreeMap<>(Map.of(BASE + 1, "primero", BASE + 2, "segundo", BASE + 3, "tercero", BASE + 4, "cuarto", BASE + 5, "quinto", BASE + 6, "sexto", BASE + 7, "septimo", BASE + 8, "octavo", BASE + 9, "noveno"));

    static { NIVELES.put(FERIA, "feria"); }

    static {
        Reglas.apuntar();
        Feria.apuntar();
        Primero.apuntar();
        JefesPrimero.apuntar();
        EscenasPrimero.apuntar();
        Segundo.apuntar();
        JefesSegundo.apuntar();
        JefesTercero.apuntar();
        EscenasSegundo.apuntar();
        Tercero.apuntar();
        Entranas.apuntar();
        EscenasTercero.apuntar();
        Cuarto.apuntar();
        JefesCuarto.apuntar();
        Quinto.apuntar();
        JefesQuinto.apuntar();
        EscenasQuinto.apuntar();
        Sexto.apuntar();
        JefesSexto.apuntar();
        EscenasSexto.apuntar();
        EscenasSeptimo.apuntar();
        Septimo.apuntar();
        JefesSeptimo.apuntar();
        Octavo.apuntar();
        Noveno.apuntar();
        JefesNoveno.apuntar();
        JefesOctavo.apuntar();
        EscenasOctavo.apuntar();
        EscenasNoveno.apuntar();
    }

    private Circulos() {}

    public static boolean existe(int nivel) { return NIVELES.containsKey(nivel); }
    public static String nombre(int nivel) { return NIVELES.get(nivel); }
    public static Map<Integer, String> todos() { return Map.copyOf(NIVELES); }
    /** Levantado de nuevo cada vez: las puertas y los puentes lo van cambiando. */
    public static Obra obra(String nombre) { return Obra.leer(nombre); }
}
