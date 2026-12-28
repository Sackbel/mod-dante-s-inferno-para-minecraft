package com.nueveabismos.juego;

/**
 * Se elige al crear la partida, vale para los dos hermanos y no cambia. No toca la ventana de parry, los avisos,
 * el círculo rojo ni las almas. Ningún golpe debe matar de una vez a quien tiene toda la vida.
 */
public enum Dificultad {
    PENITENTE(0.75F, 0.6F, 1.4F, 1, 600),
    DESCENSO(1, 1, 1, 2, 400),
    CONDENA(1.3F, 1.4F, 0.75F, 3, 300),
    ABISMO(1.6F, 1.75F, 0.55F, 3, 200);

    private static final Dificultad[] TODAS = values();

    /** Multiplicadores de los enemigos: vida, daño y espera entre ataques. */
    public final float vida, dano, espera;
    /** Enemigos que atacan a la vez a un mismo hermano. */
    public final int atacantes;
    /** Ticks para levantar al hermano caído. */
    public final int rescate;

    Dificultad(float vida, float dano, float espera, int atacantes, int rescate) {
        this.vida = vida;
        this.dano = dano;
        this.espera = espera;
        this.atacantes = atacantes;
        this.rescate = rescate;
    }

    public static Dificultad de(int i) { return i >= 0 && i < TODAS.length ? TODAS[i] : DESCENSO; }

    public String clave() { return "dificultad.nueveabismos." + name().toLowerCase(java.util.Locale.ROOT); }
}
