package com.nueveabismos.circulo;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;

/** Lo que hace un hermano con el cuerpo, visto desde fuera: se pregunta en cada tick, y dice lo que empieza a hacer en ese. */
final class Gestos {
    enum Gesto { GOLPE, SALTO, GUARDIA, ESQUIVA }

    /** Ticks en los que lo siguiente aún es parte de lo mismo. */
    static final int ESPERA = 12;
    private final Map<Hermano, Integer> desde = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Double> alto = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Movimiento> movia = new EnumMap<>(Hermano.class);

    /** El gesto que empieza ahora, o null. */
    Gesto de(ServerPlayer j, int reloj) {
        Hermano h = Hermano.de(j);
        Movimiento m = Combate.movimiento(j), antes = movia.put(h, m);
        double y = j.getY(), previo = alto.getOrDefault(h, y);
        alto.put(h, y);
        Gesto g = null;
        if (m != antes && m == Movimiento.BLOQUEO) g = Gesto.GUARDIA;
        else if (m != antes && (m == Movimiento.ESQUIVA || m == Movimiento.PASO)) g = Gesto.ESQUIVA;
        else if (m != antes && m != Movimiento.NINGUNO && m != Movimiento.CARGANDO && m != Movimiento.PARRY) g = Gesto.GOLPE;
        else if (y > previo + 0.15 && !j.onGround()) g = Gesto.SALTO;
        if (g == null || reloj - desde.getOrDefault(h, -99) < ESPERA) return null;
        desde.put(h, reloj);
        return g;
    }
}
