package com.nueveabismos.juego;

import com.mojang.serialization.Codec;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import net.minecraft.world.entity.player.Player;

/** Personaje que lleva cada jugador. Se elige una vez por partida y decide qué arma puede usar. */
public enum Hermano {
    NINGUNO(null), SEPULTURERO(Arma.SEGADORA), CAMPANERA(Arma.BADAJO);

    private static final Hermano[] TODOS = values();
    public static final Codec<Hermano> CODEC = Codec.STRING.xmap(Hermano::porNombre, Hermano::name);

    public final Arma arma;

    Hermano(Arma arma) { this.arma = arma; }

    public static Hermano de(int orden) { return orden > 0 && orden < TODOS.length ? TODOS[orden] : NINGUNO; }

    private static Hermano porNombre(String nombre) {
        for (Hermano h : TODOS) if (h.name().equals(nombre)) return h;
        return NINGUNO;
    }

    /** Solo servidor: el cliente no conoce la elección, le basta con el arma que recibe. */
    public static Hermano de(Player j) { return j.getData(Registros.HERMANO); }

    public String clave() { return "hermano.nueveabismos." + name().toLowerCase(java.util.Locale.ROOT); }
}
