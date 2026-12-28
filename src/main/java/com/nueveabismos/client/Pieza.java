package com.nueveabismos.client;

import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Bendicion;

/** Recortes de {@code textures/gui/interfaz.png}: x, y, ancho y alto, tal como los imprime herramientas/interfaz.py. */
enum Pieza {
    MEDALLA_160(132, 0, 160, 160),
    ARO_160(294, 0, 160, 160),
    MEDALLA_100(122, 202, 100, 100),
    ARO_100(224, 202, 100, 100),
    MEDALLA_60(280, 324, 60, 60),
    ARO_60(342, 324, 60, 60),
    RESPLANDOR(456, 0, 160, 160),
    HUESOS(618, 0, 160, 160),
    ELECCION(0, 202, 120, 120),
    COPA(780, 0, 136, 160),
    LLAMA(0, 0, 130, 200),
    PUERTA(442, 324, 64, 46),
    FILO_PUERTA(508, 324, 64, 46),
    BOTON(132, 324, 72, 62),
    FILO_BOTON(206, 324, 72, 62),
    TECLA(0, 390, 38, 34),
    ALMA(404, 324, 36, 48),
    ROMBO(40, 390, 26, 26),
    MARCO_VIDA(574, 324, 416, 36),
    MARCO_MAGIA(68, 390, 326, 26),
    MARCO_FURIA(704, 390, 266, 22),
    MARCO_HERMANO(396, 390, 276, 25),
    VIDA(674, 390, 8, 24),
    MAGIA(684, 390, 8, 24),
    FURIA(694, 390, 8, 24),
    ICONO_PLEGARIA(326, 202, 64, 64),
    ICONO_HALO(392, 202, 64, 64),
    ICONO_VIDA(458, 202, 64, 64),
    ICONO_MAGIA(524, 202, 64, 64),
    ICONO_LAMENTO(590, 202, 64, 64),
    ICONO_FOSA(656, 202, 64, 64),
    ICONO_FUERZA(722, 202, 64, 64),
    ICONO_FURIA(788, 202, 64, 64),
    ICONO_ALIENTO(854, 202, 64, 64),
    ICONO_MANO(920, 202, 64, 64),
    ICONO_MANTO(0, 324, 64, 64),
    ICONO_CALIZ(66, 324, 64, 64);

    static final int ANCHO_HOJA = 1024, ALTO_HOJA = 512;
    final int x, y, ancho, alto;

    Pieza(int x, int y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    /** Las tallas de una medalla y de su aro, de mayor a menor. */
    static Pieza medalla(float lado) { return lado > 130 ? MEDALLA_160 : lado > 80 ? MEDALLA_100 : MEDALLA_60; }
    static Pieza aro(float lado) { return lado > 130 ? ARO_160 : lado > 80 ? ARO_100 : ARO_60; }

    static Pieza de(Arbol.Don d) { return valueOf("ICONO_" + d.name()); }
    static Pieza de(Bendicion b) { return b == Bendicion.IRA ? ICONO_FURIA : valueOf("ICONO_" + b.name()); }
}
