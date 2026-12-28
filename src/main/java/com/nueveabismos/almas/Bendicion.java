package com.nueveabismos.almas;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Combate;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Favores de un solo uso que se consiguen ofreciendo almas en un altar. Cada hermano lleva uno como mucho. */
public enum Bendicion {
    /** La próxima caída lo levanta solo, con media vida. */
    ALIENTO(200, false),
    /** Levanta al hermano al instante. */
    MANO(120, false),
    /** Menos daño en la próxima pelea. */
    MANTO(100, true),
    /** Magia al doble de ritmo en la próxima pelea. */
    CALIZ(100, true),
    /** Empieza la próxima pelea con la Furia llena. */
    IRA(80, true);

    public static final float DANO_MANTO = 0.75F;
    private static final Bendicion[] TODAS = values();

    public final int coste;
    /** Dura hasta ganar una pelea: si hay que repetirla, no se pierde. */
    private final boolean dePelea;

    Bendicion(int coste, boolean dePelea) {
        this.coste = coste;
        this.dePelea = dePelea;
    }

    public static Bendicion de(int i) { return i >= 0 && i < TODAS.length ? TODAS[i] : null; }
    public static Bendicion de(Player j) { return de(j.getData(Registros.BENDICION) - 1); }
    public String clave() { return "bendicion.nueveabismos." + name().toLowerCase(Locale.ROOT); }

    public boolean la(Player j) { return de(j) == this; }

    public static boolean alcanza(ServerPlayer j) { return de(j) == null && Almas.de(j) >= IRA.coste; }

    /** Quien llama comprueba que haya un altar cerca. */
    public boolean comprar(ServerPlayer j) {
        if (de(j) != null || Almas.de(j) < coste) return false;
        j.setData(Registros.BENDICION, ordinal() + 1);
        Almas.dar(j, -coste);
        Arbol.celebrar(j, true);
        return true;
    }

    /** Si la lleva, la gasta. */
    public boolean gastar(ServerPlayer j) {
        if (!la(j)) return false;
        j.setData(Registros.BENDICION, 0);
        j.serverLevel().sendParticles(ParticleTypes.END_ROD, j.getX(), j.getY(0.6), j.getZ(), 30, 0.3, 0.6, 0.3, 0.12);
        Arbol.informar(j, false);
        return true;
    }

    public static void alEmpezarPelea(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            if (IRA.la(j)) Combate.llenarFuria(j);
            Arbol.informar(j, false);
        }
    }

    public static void alGanarPelea(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            Bendicion b = de(j);
            if (b != null && b.dePelea) b.gastar(j);
            else Arbol.informar(j, false);
        }
    }
}
