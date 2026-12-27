package com.nueveabismos.combate;

/** Tiempos en ticks (20 por segundo). El arco va en grados y el alcance en bloques. */
public enum Movimiento {
    NINGUNO(0, -1, 0, 0, 0, 0, 0, 0, 0),
    LIGERO1(13, 5, 8, 1.0F, 3.4F, 130, 6, 0.2F, 0.30F),
    LIGERO2(13, 5, 8, 1.0F, 3.4F, 130, 6, 0.2F, 0.30F),
    LIGERO3(14, 6, 9, 1.15F, 3.4F, 140, 8, 0.25F, 0.35F),
    LIGERO4(21, 9, 16, 1.7F, 3.8F, 80, 14, 0.4F, 0.45F),
    PESADO(23, 11, 18, 2.1F, 3.7F, 100, 20, 0.4F, 0.45F),
    CARGANDO(60, -1, 60, 0, 0, 0, 0, 0, 0),
    CARGADO(24, 8, 20, 2.6F, 4.2F, 360, 28, 1.0F, 0),
    ESQUIVA(10, -1, 8, 0, 0, 0, 0, 0, 0),
    BLOQUEO(Integer.MAX_VALUE, -1, 0, 0, 0, 0, 0, 0, 0),
    PARRY(9, -1, 3, 0, 0, 0, 0, 0, 0),
    REMATE(34, 19, 34, 0, 0, 0, 0, 0, 0);

    private static final Movimiento[] TODOS = values();

    public final int duracion, golpe, enlace, arco;
    public final float dano, alcance, aguante, empuje, avance;

    Movimiento(int duracion, int golpe, int enlace, float dano, float alcance, int arco,
               float aguante, float empuje, float avance) {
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

    Movimiento siguienteLigero() {
        return switch (this) {
            case LIGERO1 -> LIGERO2;
            case LIGERO2 -> LIGERO3;
            case LIGERO3 -> LIGERO4;
            default -> LIGERO1;
        };
    }
}
