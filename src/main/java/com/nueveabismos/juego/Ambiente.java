package com.nueveabismos.juego;

/** Luz, cielo y niebla de cada parte del juego. Lo decide el servidor y lo pinta el cliente. */
public enum Ambiente {
    /** El de los abismos: sin cielo y con niebla espesa. */
    HONDO, TARDE, OCASO, NOCHE, ALBA, SIMA;

    private static final Ambiente[] TODOS = values();

    public static Ambiente de(int orden) { return orden >= 0 && orden < TODOS.length ? TODOS[orden] : HONDO; }
}
