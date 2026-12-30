package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java reflejo sala»: una sala partida por un hielo que se ve a través, y cada hermano hace de reflejo del otro. Avanzan a la par, de marca en marca, llegando a la vez;
 * en cada una, uno hace los gestos que quiera (golpe, salto, guardia o esquiva) y el otro los repite en el mismo orden. Se turnan, y cada vez son más.
 */
public final class Reflejo implements Ganchos.Accion {
    /** Las marcas de Daniel, x y z; las de David, al otro lado. */
    static final int[][] MARCAS = {{6, -11}, {10, -5}, {4, 1}, {9, 7}, {5, 13}};
    /** Gestos en cada marca; ticks que pueden llevarse al llegar, y los que hay para repetirlos. */
    public static final int[] CUANTOS = {1, 1, 2, 2, 3};
    public static final int PAR = 34, REPITE = 200;
    private static final float RADIO = 1.9F;

    private final List<Gestos.Gesto> hechos = new ArrayList<>();
    private final Gestos gestos = new Gestos();
    private Sala s;
    private int marca, reloj, solo, repetidos, queda, fallos;
    private boolean puestos;

    @Override public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    // --- Para las pruebas
    public int marca() { return marca; }
    public int fallos() { return fallos; }
    public boolean puestos() { return puestos; }
    public boolean repite() { return puestos && hechos.size() >= CUANTOS[marca]; }
    public Hermano guia() { return marca % 2 == 0 ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    public Vec3 sitio(Circulo c, Hermano h) { return c.en(s.id, (h == Hermano.SEPULTURERO ? 1 : -1) * MARCAS[marca][0], 0, MARCAS[marca][1]); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (marca >= MARCAS.length) return true;
        if (todos.size() < 2) return false;
        if (reloj % 4 == 0) for (ServerPlayer j : todos) for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) luz(c, j, h, 24);
        // se miran en cada tick, para no tomar por nuevo lo que ya estaban haciendo
        Gestos.Gesto suyo = null, copia = null;
        int dentro = 0;
        for (ServerPlayer j : todos) {
            Gestos.Gesto g = gestos.de(j, reloj);
            if (Hermano.de(j) == guia()) suyo = g; else copia = g;
            if (dentro(c, j)) dentro++;
        }
        if (dentro < 2) {
            if (puestos) empezarMarca();
            if (dentro == 0 || marca == 0) solo = 0;
            else if (++solo > PAR) {
                fallar(c, todos, "regla.reflejo.solo");
                for (ServerPlayer j : todos) for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) luz(c, j, h, 0);
                marca--;
                empezarMarca();
            }
            return false;
        }
        if (!puestos) {
            puestos = true;
            Reglas.sonar(c, c.en(s.id, 0, 1, MARCAS[marca][1]), SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.7F);
        }
        hacer(c, suyo, copia);
        return false;
    }

    private void empezarMarca() {
        puestos = false;
        solo = repetidos = 0;
        hechos.clear();
    }

    private void hacer(Circulo c, Gestos.Gesto suyo, Gestos.Gesto copia) {
        if (hechos.size() < CUANTOS[marca]) {
            if (suyo == null) return;
            hechos.add(suyo);
            repetidos = 0;
            queda = REPITE;
            nota(c, hechos.size(), false);
            return;
        }
        if (copia == null) {
            if (--queda <= 0) otraVez(c, "regla.reflejo.tarde");
            return;
        }
        if (copia != hechos.get(repetidos)) {
            otraVez(c, "regla.reflejo.mal");
            return;
        }
        nota(c, ++repetidos, true);
        if (repetidos < hechos.size()) return;
        for (ServerPlayer j : c.hermanos()) for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) luz(c, j, h, 0);
        Vec3 p = c.en(s.id, 0, 2, MARCAS[marca][1]);
        c.mundo().sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 24, 0.2, 1.4, 1.6, 0.03);
        Reglas.sonar(c, p, SoundEvents.PLAYER_LEVELUP, 1, 0.7F + marca * 0.1F);
        marca++;
        empezarMarca();
    }

    /** Los gestos del guía se borran: los vuelve a hacer, o hace otros. */
    private void otraVez(Circulo c, String por) {
        fallar(c, c.hermanos(), por);
        hechos.clear();
        repetidos = 0;
    }

    private void fallar(Circulo c, List<ServerPlayer> todos, String por) {
        fallos++;
        Vec3 p = c.en(s.id, 0, 2, MARCAS[marca][1]);
        Reglas.sonar(c, p, SoundEvents.GLASS_BREAK, 1.4F, 0.5F);
        c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 24, 0.3, 1.4, 2, 0.01);
        for (ServerPlayer j : todos) Reglas.decir(j, por);
    }

    private void nota(Circulo c, int cual, boolean copia) {
        Reglas.sonar(c, c.en(s.id, 0, 1, MARCAS[marca][1]), SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, (copia ? 1.2F : 0.7F) + cual * 0.12F);
    }

    private boolean dentro(Circulo c, ServerPlayer j) { return !Caidos.caido(j) && j.position().subtract(sitio(c, Hermano.de(j))).horizontalDistance() <= RADIO; }

    private void luz(Circulo c, ServerPlayer j, Hermano h, int ticks) {
        Vec3 p = sitio(c, h);
        Paquetes.enviar(j, new Efecto(Efecto.Clase.FOCO, h == Hermano.SEPULTURERO ? 1 : 2, (float) p.x, (float) p.y + 0.1F, (float) p.z, puestos ? 1 : 0, RADIO, ticks));
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (marca >= MARCAS.length) return null;
        if (!puestos) return "regla.reflejo";
        boolean varios = CUANTOS[marca] > 1;
        if (!repite()) return h == guia() ? varios ? "regla.reflejo.guia." + CUANTOS[marca] : "regla.reflejo.guia" : varios ? "regla.reflejo.mira.varios" : "regla.reflejo.mira";
        return h == guia() ? "regla.reflejo.espera" : "regla.reflejo.repite";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return marca >= MARCAS.length ? null : sitio(c, h); }

    @Override
    public void imitar(Circulo c, ServerPlayer j) {
        if (marca >= MARCAS.length || !puestos) return;
        boolean guia = Hermano.de(j) == guia();
        if (guia != repite()) hacer(c, guia ? Gestos.Gesto.values()[(marca + hechos.size()) % 4] : null, guia ? null : hechos.get(repetidos));
    }

    @Override
    public void acabar(Circulo c) {
        if (marca < MARCAS.length) for (ServerPlayer j : c.hermanos()) for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) luz(c, j, h, 0);
    }
}
