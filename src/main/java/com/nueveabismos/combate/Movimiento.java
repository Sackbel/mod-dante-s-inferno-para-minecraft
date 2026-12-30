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
    REMATE(34, 19, 34, 0, 0, 0, 0, 0, 0),
    // Badajo: más lento, más daño y mucho más aguante
    BADAJO1(16, 5, 9, 1.05F, 3.2F, 130, 11, 0.3F, 0.25F),
    BADAJO2(16, 5, 9, 1.05F, 3.2F, 130, 11, 0.3F, 0.25F),
    BADAJO3(27, 11, 20, 1.9F, 3.5F, 90, 22, 0.4F, 0.40F, Reaccion.DERRIBO),
    BADAJO_CORRIENDO(23, 8, 16, 1.7F, 3.4F, 100, 18, 0.4F, 0.75F, Reaccion.DERRIBO),
    BADAJO_CONTRA(23, 6, 16, 2.3F, 3.6F, 140, 24, 0.5F, 0.40F),
    /** Golpe al suelo cuya onda avanza en línea recta y rompe guardias. */
    ONDA(27, 11, 21, 1.6F, 5.5F, 44, 26, 0.3F, 0.20F, Reaccion.DERRIBO),
    BATAZO(24, 9, 17, 1.9F, 3.6F, 160, 20, 0, 0.40F, Reaccion.BATEAR),
    BADAJO_CARGADO(31, 13, 25, 2.5F, 4.8F, 360, 32, 0, 0.30F, Reaccion.LANZAR),
    CAMPANADA(26, 10, 21, 0, 0, 0, 0, 0, 0),
    // Farol y Arco: el daño y el aguante son los de cada ánima o flecha. A distancia no tienen alcance propio
    FAROL1(12, 4, 7, 0.55F, 0, 0, 4, 0, 0),
    FAROL2(12, 4, 7, 0.55F, 0, 0, 4, 0, 0),
    FAROL3(18, 6, 12, 0.55F, 0, 0, 4, 0, 0),
    FAROL_PESADO(26, 11, 19, 1.4F, 0, 0, 14, 0.2F, 0),
    FAROL_CARGADO(26, 10, 19, 0.35F, 0, 0, 5, 0.1F, 0),
    ARCO1(13, 4, 8, 0.75F, 0, 0, 5, 0, 0),
    ARCO2(13, 4, 8, 0.75F, 0, 0, 5, 0, 0),
    ARCO3(19, 7, 13, 0.75F, 0, 0, 5, 0, 0),
    ARCO_PESADO(27, 12, 20, 1.8F, 0, 0, 18, 0.4F, 0),
    ARCO_CARGADO(24, 5, 18, 2.4F, 0, 0, 22, 0.3F, 0),
    LLUVIA(27, 11, 20, 0.35F, 0, 0, 3, 0, 0),
    FAROL_DEJAR(18, 9, 14, 0, 0, 0, 0, 0, 0),
    /** Golpes débiles para apartar a quien se acerca demasiado. */
    FAROL_CERCA(14, 4, 9, 0.4F, 2.7F, 120, 8, 0.9F, 0.10F),
    ARCO_CERCA(14, 4, 9, 0.4F, 2.7F, 120, 8, 0.9F, 0.10F),
    /** Duran hasta que se sueltan. */
    LEVANTAR(Integer.MAX_VALUE, -1, Integer.MAX_VALUE, 0, 0, 0, 0, 0, 0),
    BALANCEO(Integer.MAX_VALUE, -1, Integer.MAX_VALUE, 0, 0, 0, 0, 0, 0),
    // Mejoras: la segunda vuelta es un movimiento; los demás solo son el golpe que añaden a otro
    CARGADO2(22, 6, 16, 1.6F, 4.2F, 360, 16, 0, 0, Reaccion.LANZAR),
    FILO(0, 0, 0, 0.9F, 0, 0, 6, 0.2F, 0),
    ONDA_ECO(0, 0, 0, 1.0F, 8.5F, 40, 15, 0.3F, 0, Reaccion.DERRIBO),
    RESCOLDO(0, 0, 0, 0.25F, 0, 0, 2, 0, 0),
    /** Gesto común de los hechizos. Los demás son el golpe que da cada uno. */
    CONJURO(20, 8, 14, 0, 0, 0, 0, 0, 0),
    LAMENTO(0, 0, 0, 1.5F, 0, 0, 20, 1.1F, 0),
    LAMENTO_HONDO(0, 0, 0, 1.5F, 0, 0, 26, 1.1F, 0),
    FOSA(0, 0, 0, 0.4F, 0, 0, 3, 0, 0),
    // Gestos sin pelea. Los largos duran hasta que otro los sustituye
    CAVAR(18, -1, 0, 0, 0, 0, 0, 0, 0),
    TIRAR(18, -1, 0, 0, 0, 0, 0, 0, 0),
    DAR(30, -1, 0, 0, 0, 0, 0, 0, 0),
    INCLINARSE(70, -1, 0, 0, 0, 0, 0, 0, 0),
    SUJETAR(26, -1, 0, 0, 0, 0, 0, 0, 0),
    SENTADO(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    DORMIDO(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    DESPIERTO(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    CAER(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    DE_RODILLAS(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    /** Ya sin armas en las manos: de pie, y abrazando a alguien. Solo en las escenas. */
    MANOS_VACIAS(100000, -1, 0, 0, 0, 0, 0, 0, 0), ABRAZAR(100000, -1, 0, 0, 0, 0, 0, 0, 0),
    /** Como {@link #SENTADO}, sin armas que tapen la cara: para hablar sentados. */
    A_LA_MESA(100000, -1, 0, 0, 0, 0, 0, 0, 0);

    public enum Reaccion { NINGUNA, LATERAL, DERRIBO, LANZAR, BATEAR }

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

    public boolean dePelea() { return ordinal() < CAVAR.ordinal(); }
    /** Gesto sin pelea que acaba solo. */
    public boolean esGesto() { return ordinal() >= CAVAR.ordinal() && ordinal() <= SUJETAR.ordinal(); }

    public boolean esAtaque() { return golpe >= 0; }

    public boolean esFuerte() { return aguante >= 14; }

    public boolean esPuno() { return this == PUNO1 || this == PUNO2 || this == PUNO3 || this == PUNO_FUERTE; }

    public boolean esDeBadajo() { return ordinal() >= BADAJO1.ordinal() && ordinal() <= CAMPANADA.ordinal() || this == ONDA_ECO; }

    /** Se suelta con {@link Disparos}, en vez de golpear a quien esté delante. */
    public boolean esDisparo() { return ordinal() >= FAROL1.ordinal() && ordinal() <= LLUVIA.ordinal(); }

    public boolean sinArmas() { return this == MANOS_VACIAS || this == ABRAZAR || this == A_LA_MESA; }

    public boolean sentado() { return this == SENTADO || this == A_LA_MESA; }

    public boolean tumbado() { return this == DORMIDO || this == DESPIERTO; }

    /** Golpes que apartan un escudo o una lápida. */
    public boolean rompeGuardia() { return this == EMPUJON || this == LAMENTO_HONDO || this == CARGADO || this == CARGADO2 || this == ONDA_ECO || this == ONDA || this == BADAJO_CARGADO; }

    Movimiento siguientePuno() {
        return switch (this) {
            case PUNO1 -> PUNO2;
            case PUNO2 -> PUNO3;
            default -> PUNO1;
        };
    }
}
