package com.nueveabismos.escena;

import java.util.List;

/** Guion técnico de una escena. {@code id} es lo que recuerda la partida para poder saltarla después. */
public record Escena(String id, List<Paso> pasos) {
    public Escena {
        if (pasos.isEmpty()) throw new IllegalArgumentException("escena vacía: " + id);
        pasos = List.copyOf(pasos);
    }

    public static Escena de(String id, Paso... pasos) { return new Escena(id, List.of(pasos)); }

    public enum Final {
        COMPLETA,
        /** Se ha fallado un botón: se repite desde el último paso superado. */
        FALLADA,
        /** Alguien se ha ido: empieza de nuevo cuando vuelva. */
        CORTADA
    }
}
