package com.nueveabismos.escena;

import com.nueveabismos.combate.Paquetes;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;

/** Conversaciones fuera de las escenas: suenan mientras se camina, de una en una. */
public final class Voces {
    private record Frase(String clave, Consumer<String> alDecir) {}
    private final Deque<Frase> cola = new ArrayDeque<>();
    private int queda;

    /** {@code alDecir}: recibe quién habla, al empezar cada frase. */
    public void decir(Consumer<String> alDecir, String... claves) { for (String c : claves) cola.add(new Frase(c, alDecir)); }

    public boolean calladas() { return cola.isEmpty() && queda <= 0; }

    public void tick(List<ServerPlayer> todos) {
        if (queda > 0 && --queda > 0) return;
        Frase f = cola.poll();
        if (f == null) return;
        int t = Lectura.ticks(f.clave);
        queda = t + Lectura.RESPIRO;
        for (ServerPlayer j : todos) decir(j, f.clave);
        f.alDecir.accept(Lectura.voz(f.clave));
    }

    /** Una frase suelta para un jugador. También se ve durante una escena. */
    public static void decir(ServerPlayer j, String clave) {
        Paquetes.enviar(j, new PaquetesEscena.Habla(Lectura.ticks(clave), Lectura.quien(clave), Lectura.texto(clave)));
    }

    public void callar(List<ServerPlayer> todos) {
        if (calladas()) return;
        cola.clear();
        queda = 0;
        for (ServerPlayer j : todos) Paquetes.enviar(j, new PaquetesEscena.Habla(0, net.minecraft.network.chat.Component.empty(), net.minecraft.network.chat.Component.empty()));
    }
}
