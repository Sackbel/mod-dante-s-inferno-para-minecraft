package com.nueveabismos.client;

/** Zonas muertas y reparto de botones del mando. No usa nada del juego, para poder probarlo en el servidor de pruebas. */
public final class MandoEjes {
    public static final float IZQUIERDO_DENTRO = 0.20F, DERECHO_DENTRO = 0.15F, FUERA = 0.95F;
    public static final float GATILLO_PULSA = 0.35F, GATILLO_SUELTA = 0.20F;

    public enum Boton { A, B, X, Y, LB, RB, LT, RT, L3, R3, ARRIBA, DERECHA, ABAJO, IZQUIERDA, START }

    public enum Accion {
        NADA, ESQUIVAR, USAR, LIGERO, PESADO, GUARDIA, ESPECIAL, HECHIZO1, HECHIZO2, AGACHAR, CORRER, FIJAR,
        OPCION1, OPCION2, OPCION3, OPCION4, CAMARA, PAUSA
    }

    private MandoEjes() {}

    /**
     * Zona muerta redonda: nada por dentro, a tope por fuera y en medio se reparte desde cero, sin cambiar la dirección.
     * Deja en {@code sale} x e y y devuelve cuánto se empuja, de 0 a 1.
     */
    public static float radial(float x, float y, float dentro, float fuera, float[] sale) {
        float largo = (float) Math.sqrt(x * x + y * y);
        if (!(largo > dentro)) {
            sale[0] = sale[1] = 0;
            return 0;
        }
        float fuerza = Math.min(1, (largo - dentro) / (fuera - dentro));
        sale[0] = x / largo * fuerza;
        sale[1] = y / largo * fuerza;
        return fuerza;
    }

    /** @param crudo el gatillo como lo da GLFW, de -1 (suelto) a 1 (a fondo) */
    public static boolean gatillo(boolean antes, float crudo) {
        float v = (crudo + 1) / 2;
        return antes ? v > GATILLO_SUELTA : v >= GATILLO_PULSA;
    }

    /** Qué hace un botón. {@code magia}: LT está apretado. {@code decidiendo}: hay opciones en pantalla. */
    public static Accion accion(Boton b, boolean magia, boolean decidiendo) {
        return switch (b) {
            case A -> Accion.ESQUIVAR;
            case B -> Accion.USAR;
            case X -> magia ? Accion.HECHIZO1 : Accion.LIGERO;
            case Y -> magia ? Accion.HECHIZO2 : Accion.PESADO;
            case LB -> Accion.GUARDIA;
            case RB -> Accion.ESPECIAL;
            case LT -> Accion.NADA;
            case RT -> Accion.AGACHAR;
            case L3 -> Accion.CORRER;
            case R3 -> Accion.FIJAR;
            case IZQUIERDA -> Accion.OPCION1;
            case ARRIBA -> decidiendo ? Accion.OPCION2 : Accion.CAMARA;
            case DERECHA -> decidiendo ? Accion.OPCION3 : Accion.OPCION2;
            case ABAJO -> decidiendo ? Accion.OPCION4 : Accion.NADA;
            case START -> Accion.PAUSA;
        };
    }
}
