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
    private Frase ahora;
    /** Se han quedado a medias, y quién ha dicho ya que retoma el hilo. */
    private boolean cortadas;
    private final java.util.Set<String> retomadas = new java.util.HashSet<>();

    /** {@code alDecir}: recibe quién habla, al empezar cada frase. */
    public void decir(Consumer<String> alDecir, String... claves) { for (String c : claves) cola.add(new Frase(c, alDecir)); }

    /** Lo que queda por decir, con lo que se ha quedado a medias, para decirlo en otra parte. */
    public List<String> resto() {
        List<String> r = new java.util.ArrayList<>();
        if (ahora != null && queda > 0) r.add(ahora.clave);
        for (Frase f : cola) r.add(f.clave);
        r.removeIf(k -> k.startsWith("retomar."));
        return r;
    }

    /** La frase que suena, o null. */
    public String ahora() { return ahora == null || queda <= 0 ? null : ahora.clave; }

    public boolean calladas() { return cola.isEmpty() && queda <= 0; }

    public void tick(List<ServerPlayer> todos) {
        if (queda > 0 && --queda > 0) return;
        ahora = null;
        if (cola.isEmpty()) return;
        String retoma = "retomar." + Lectura.voz(cola.peek().clave);
        // «como te decía…»: cada uno, una sola vez
        if (cortadas && Lectura.existe(retoma) && retomadas.add(retoma)) cola.addFirst(new Frase(retoma, cola.peek().alDecir));
        cortadas = false;
        Frase f = ahora = cola.poll();
        int t = Lectura.ticks(f.clave);
        queda = t + Lectura.RESPIRO;
        for (ServerPlayer j : todos) decir(j, f.clave);
        f.alDecir.accept(Lectura.voz(f.clave));
    }

    /** Ha empezado una pelea: lo que se estaba diciendo se deja a medias y se dirá entero después. */
    public void interrumpir(List<ServerPlayer> todos) {
        if (ahora == null || queda <= 0) return;
        cola.addFirst(ahora);
        ahora = null;
        queda = 0;
        cortadas = true;
        silencio(todos);
    }

    private static void silencio(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) Paquetes.enviar(j, new PaquetesEscena.Habla(0, net.minecraft.network.chat.Component.empty(), net.minecraft.network.chat.Component.empty()));
    }

    /** Una frase suelta para un jugador. También se ve durante una escena. */
    public static void decir(ServerPlayer j, String clave) {
        Paquetes.enviar(j, new PaquetesEscena.Habla(Lectura.ticks(clave), Lectura.quien(clave), Lectura.texto(clave)));
    }

    public void callar(List<ServerPlayer> todos) {
        if (calladas()) return;
        cola.clear();
        queda = 0;
        ahora = null;
        cortadas = false;
        silencio(todos);
    }
}
