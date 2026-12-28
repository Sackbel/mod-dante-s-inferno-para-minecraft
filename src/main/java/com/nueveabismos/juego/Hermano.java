package com.nueveabismos.juego;

import com.mojang.serialization.Codec;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import net.minecraft.world.entity.player.Player;

/** Personaje que lleva cada jugador. Se elige una vez por partida y decide qué arma puede usar. */
public enum Hermano {
    NINGUNO(null, null), SEPULTURERO(Arma.SEGADORA, Arma.FAROL), CAMPANERO(Arma.BADAJO, Arma.ARCO);

    private static final Hermano[] TODOS = values();
    public static final Codec<Hermano> CODEC = Codec.STRING.xmap(Hermano::porNombre, Hermano::name);

    /** La segunda arma se consigue durante el descenso. */
    public final Arma arma, segunda;

    Hermano(Arma arma, Arma segunda) {
        this.arma = arma;
        this.segunda = segunda;
    }

    public boolean puedeUsar(Arma a) { return this == NINGUNO || a == arma || a == segunda; }

    public static Hermano de(int orden) { return orden > 0 && orden < TODOS.length ? TODOS[orden] : NINGUNO; }

    private static Hermano porNombre(String nombre) {
        // así se llamaba en las partidas de la 0.5.0
        if (nombre.equals("CAMPANERA")) return CAMPANERO;
        for (Hermano h : TODOS) if (h.name().equals(nombre)) return h;
        return NINGUNO;
    }

    /** Solo servidor: el cliente no conoce la elección, le basta con el arma que recibe. */
    public static Hermano de(Player j) { return j.getData(Registros.HERMANO); }

    public String clave() { return "hermano.nueveabismos." + name().toLowerCase(java.util.Locale.ROOT); }
}
