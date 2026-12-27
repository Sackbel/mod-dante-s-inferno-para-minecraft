package com.nueveabismos.combate;

/** Tiempos en ticks (20 por segundo). El arco va en grados y el alcance en bloques. */
public enum Movimiento {
    NINGUNO(0, -1, 0, 0, 0, 0, 0, 0, 0),
    LIGERO1(11, 3, 6, 1.0F, 3.4F, 130, 6, 0.1F, 0.25F),
    LIGERO2(11, 3, 6, 1.0F, 3.4F, 130, 6, 0.1F, 0.25F),
    LIGERO3(13, 4, 8, 1.15F, 3.4F, 140, 8, 0.15F, 0.30F),
    LIGERO4(20, 7, 14, 1.7F, 3.8F, 80, 14, 0.4F, 0.40F, Reaccion.DERRIBO),
    /** Golpe largo al correr o al salir de una voltereta. */
    CORRIENDO(17, 5, 11, 1.4F, 3.6F, 120, 12, 0.3F, 0.75F, Reaccion.LATERAL),
    /** Solo disponible justo después de un parry. */
    CONTRAATAQUE(18, 4, 12, 2.2F, 3.8F, 140, 18, 0.4F, 0.40F),
    PESADO(21, 9, 16, 2.1F, 3.7F, 100, 20, 0.4F, 0.45F, Reaccion.DERRIBO),
    /** Final alternativo del combo si se hace una pausa breve. */
    FINAL_LENTO(24, 10, 18, 2.3F, 3.8F, 90, 22, 0.4F, 0.50F, Reaccion.DERRIBO),
    /** Pesados que dependen del golpe del combo tras el que salen. */
    BARRIDO(20, 7, 14, 1.8F, 4.0F, 200, 16, 0, 0.35F, Reaccion.LATERAL),
    ASCENDENTE(21, 7, 14, 1.8F, 3.4F, 80, 16, 0, 0.35F, Reaccion.LANZAR),
    EMPUJON(12, 3, 8, 0.4F, 2.7F, 120, 10, 0.9F, 0.30F),
    LANZAR(13, 5, 9, 0, 0, 0, 0, 0, 0),
    ATRAPAR(8, -1, 3, 0, 0, 0, 0, 0, 0),
    PUNO1(9, 3, 5, 0.45F, 2.6F, 100, 8, 0.1F, 0.25F),
    PUNO2(9, 3, 5, 0.45F, 2.6F, 100, 8, 0.1F, 0.25F),
    PUNO3(14, 5, 10, 0.8F, 2.7F, 100, 13, 0.4F, 0.35F),
    PUNO_FUERTE(18, 7, 13, 1.0F, 2.8F, 100, 20, 0.6F, 0.40F),
    FURIA(16, -1, 14, 0, 0, 0, 0, 0, 0),
    CARGANDO(60, -1, 60, 0, 0, 0, 0, 0, 0),
    CARGADO(24, 8, 20, 2.6F, 4.2F, 360, 28, 0, 0, Reaccion.LANZAR),
    PASO(7, -1, 4, 0, 0, 0, 0, 0, 0),
    ESQUIVA(11, -1, 7, 0, 0, 0, 0, 0, 0),
    BLOQUEO(Integer.MAX_VALUE, -1, 0, 0, 0, 0, 0, 0, 0),
    PARRY(9, -1, 3, 0, 0, 0, 0, 0, 0),
    REMATE(34, 19, 34, 0, 0, 0, 0, 0, 0);

    public enum Reaccion { NINGUNA, LATERAL, DERRIBO, LANZAR }

    private static final Movimiento[] TODOS = values();

    public final int duracion, golpe, enlace, arco;
    public final Reaccion reaccion;
    public final float dano, alcance, aguante, empuje, avance;

    Movimiento(int duracion, int golpe, int enlace, float dano, float alcance, int arco,
               float aguante, float empuje, float avance) {
        this(duracion, golpe, enlace, dano, alcance, arco, aguante, empuje, avance, Reaccion.NINGUNA);
    }

    Movimiento(int duracion, int golpe, int enlace, float dano, float alcance, int arco,
               float aguante, float empuje, float avance, Reaccion reaccion) {
        this.reaccion = reaccion;
        this.duracion = duracion;
        this.golpe = golpe;
        this.enlace = enlace;
        this.dano = dano;
        this.alcance = alcance;
        this.arco = arco;
        this.aguante = aguante;
        this.empuje = empuje;
        this.avance = avance;
    }

    public static Movimiento de(int orden) {
        return orden >= 0 && orden < TODOS.length ? TODOS[orden] : NINGUNO;
    }

    public boolean esAtaque() { return golpe >= 0; }

    public boolean esFuerte() { return aguante >= 14; }

    public boolean esPuno() { return this == PUNO1 || this == PUNO2 || this == PUNO3 || this == PUNO_FUERTE; }

    /** Pesado que corresponde según el golpe del combo tras el que se pide. */
    Movimiento pesadoTras() {
        return switch (this) {
            case LIGERO2 -> BARRIDO;
            case LIGERO3 -> ASCENDENTE;
            default -> PESADO;
        };
    }

    Movimiento siguientePuno() {
        return switch (this) {
            case PUNO1 -> PUNO2;
            case PUNO2 -> PUNO3;
            default -> PUNO1;
        };
    }

    Movimiento siguienteLigero() {
        return switch (this) {
            case LIGERO1, CORRIENDO, CONTRAATAQUE -> LIGERO2;
            case LIGERO2 -> LIGERO3;
            case LIGERO3 -> LIGERO4;
            default -> LIGERO1;
        };
    }
}
