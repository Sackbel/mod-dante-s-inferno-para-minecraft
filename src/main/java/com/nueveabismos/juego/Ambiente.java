package com.nueveabismos.juego;

/** Luz, cielo y niebla de cada parte del juego. Lo decide el servidor y lo pinta el cliente. */
public enum Ambiente {
    /** El de los abismos: sin cielo y con niebla espesa. */
    HONDO, TARDE, OCASO, NOCHE, ALBA, SIMA,
    /** Al raso y sin cielo, gris por todas partes; y bajo techo, a la luz de las velas. */
    LIMBO, OSARIO, ARCHIVO,
    /** En el huracán: al raso, y dentro de su palacio. */
    HURACAN, PALACIO,
    /** Bajo la lluvia de grasa, y a la mesa. */
    GRASA, COMILONA,
    /** Por dentro, y donde se digiere. */
    TRIPAS, BILIS,
    /** Entre oro negro, y bajo tierra. */
    ORO, MINA,
    /** Entre vitrinas, junto al metal fundido y donde acaba todo lo que se paga. */
    EMPENOS, CECA, TESORO,
    /** En el pantano, bajo una tormenta seca; y debajo del agua. */
    PANTANO, HUNDIDO,
    /** Bajo el pantano, entre barro que se mueve. */
    SENTINA,
    /** Entre sepulcros que arden, bajo una bóveda que no se acaba; y donde todo es cera. */
    HEREJIA, CERERIA,
    /** Donde se amontonan los nichos, y ante el altar, donde llueve ceniza. */
    CRIPTA, CENIZA,
    /** Junto a la sangre que hierve, con una batalla a lo lejos; y en un bosque que se cierra por arriba. */
    SANGRE, BOSQUE,
    /** Una calma que no parece de aquí; un claro talado, entre serrín; y el campo de noche, cuando ya no queda nadie en pie. */
    REMANSO, TALA, YERMO,
    /** La batalla: por la mañana, entre polvo dorado; por la tarde, con el sol caído y todo ardiendo. */
    BATALLA, RETIRADA,
    /** El teatro: un día demasiado bueno; por detrás, a oscuras y entre sogas; y con la función empezada. */
    COMEDIA, TRAMOYA, FUNCION,
    /** Una noche pintada, con su luna; y una cocina con la lumbre encendida. */
    NOCTURNO, HOGAR,
    /** Los cimientos del teatro, entre brasas y cobre; y la sala encendida, toda de oro y grana. */
    CIMIENTOS, GALA,
    /** El lago: a oscuras, sin un ruido; donde el hielo es claro y la luz viene de abajo; y en un camino nevado. */
    SILENCIO, HIELO, VENTISCA,
    /** Una noche sin nada alrededor, para una hoguera; y el fondo de todo, con la luz por debajo del hielo. */
    VIGILIA, FONDO,
    /** Ese mismo fondo, cuando se apaga lo poco que alumbraba. */
    APAGADO;

    private static final Ambiente[] TODOS = values();

    public static Ambiente de(int orden) { return orden >= 0 && orden < TODOS.length ? TODOS[orden] : HONDO; }
}
