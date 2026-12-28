package com.nueveabismos.juego;

/**
 * Se elige al crear la partida, vale para los dos hermanos y no cambia. No toca la ventana de parry, los avisos,
 * el círculo rojo ni las almas. Ningún golpe debe matar de una vez a quien tiene toda la vida.
 */
public enum Dificultad {
    PENITENTE(0.75F, 0.6F, 1.4F, 1, 600, 1.5F, 0.6F, 0.05F),
    DESCENSO(1, 1, 1, 2, 400, 1, 1, 0.08F),
    CONDENA(1.3F, 1.4F, 0.75F, 3, 300, 0.8F, 1.25F, 0.1F),
    ABISMO(1.6F, 1.75F, 0.55F, 3, 200, 0.65F, 1.5F, 0.12F);

    private static final Dificultad[] TODAS = values();

    /** Multiplicadores de los enemigos: vida, daño y espera entre ataques. */
    public final float vida, dano, espera;
    /** Enemigos que atacan a la vez a un mismo hermano. */
    public final int atacantes;
    /** Ticks para levantar al hermano caído. */
    public final int rescate;
    /** Escenas de botones: multiplicadores del tiempo para responder y de lo que hay que machacar o mantener, y parte de su vida que recupera el jefe. */
    public final float respuesta, esfuerzo, recupera;

    Dificultad(float vida, float dano, float espera, int atacantes, int rescate, float respuesta, float esfuerzo, float recupera) {
        this.vida = vida;
        this.dano = dano;
        this.espera = espera;
        this.atacantes = atacantes;
        this.rescate = rescate;
        this.respuesta = respuesta;
        this.esfuerzo = esfuerzo;
        this.recupera = recupera;
    }

    public static Dificultad de(int i) { return i >= 0 && i < TODAS.length ? TODAS[i] : DESCENSO; }

    public String clave() { return "dificultad.nueveabismos." + name().toLowerCase(java.util.Locale.ROOT); }
}
