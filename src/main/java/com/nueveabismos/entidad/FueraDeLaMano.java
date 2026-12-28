package com.nueveabismos.entidad;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Solo cliente: jugadores cuya arma está lanzada o en el suelo, para no dibujarla también en la mano. */
public final class FueraDeLaMano {
    private static final Map<Integer, Entity> ARMAS = new HashMap<>();

    private FueraDeLaMano() {}

    static void anotar(int jugador, Entity arma) { ARMAS.put(jugador, arma); }

    public static boolean es(Player j) {
        Entity e = ARMAS.get(j.getId());
        return e != null && !e.isRemoved() && e.level() == j.level();
    }
}
