package com.nueveabismos.escena;

import com.nueveabismos.juego.Hermano;

/** Lo que la partida recuerda de las decisiones. */
public interface Memoria {
    /** Opción elegida, o null si aún no se ha decidido. */
    String decision(String id);

    /** Lo unidos que están, de 0 a 100, contando lo de la escena en marcha. */
    int vinculo();

    /** En las decisiones secretas y en las de contar, cada hermano tiene la suya. */
    default String decision(String id, Hermano h) { return decision(clave(id, h)); }

    default boolean es(String id, String opcion) { return opcion.equals(decision(id)); }
    default boolean es(String id, Hermano h, String opcion) { return opcion.equals(decision(id, h)); }

    static String clave(String id, Hermano h) { return id + "/" + h.name().toLowerCase(java.util.Locale.ROOT); }
}
