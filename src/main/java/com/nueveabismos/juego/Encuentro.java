package com.nueveabismos.juego;

/** Decide si la partida corre, espera al hermano que se ha ido o cuenta atrás tras su regreso. */
public final class Encuentro {
    public static final int CUENTA = 60;

    public enum Paso {
        JUGAR,
        /** Se acaba de quedar solo: la zona se reinicia. */
        SEPARAR,
        ESPERAR,
        /** Ha vuelto: los dos al punto de control. */
        REUNIR,
        CONTAR
    }

    /** -1 si falta un hermano, ticks de la cuenta atrás, o 0 si se juega. */
    private int estado;

    public int estado() { return estado; }

    public Paso avanzar(boolean juntos, int hermanos) {
        if (!juntos) return Paso.JUGAR;
        if (hermanos < 2) {
            if (estado < 0) return Paso.ESPERAR;
            estado = -1;
            return Paso.SEPARAR;
        }
        if (estado < 0) {
            estado = CUENTA;
            return Paso.REUNIR;
        }
        return estado > 0 && --estado > 0 ? Paso.CONTAR : Paso.JUGAR;
    }
}
