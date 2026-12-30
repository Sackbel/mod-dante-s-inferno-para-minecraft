package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa la historia. «java dobles sala»: cada hermano, en su mitad, ve tras un cristal a cuatro que se parecen al otro. Solo uno hace lo que el otro está
 * haciendo de verdad: anda, se gira y salta con él. Cada uno tiene que dar con el suyo; al fallar se barajan. Tres rondas, y cada vez imitan mejor.
 * La sala la parte el adorno «espejos»; detrás, «abrir» con los cristales.
 */
public final class Dobles implements Ganchos.Accion {
    /** Lo que se nota que no es él: nada; se gira y anda al revés; va con retraso; no salta; o hace lo que le parece. */
    public enum Modo { FIEL, REVES, TARDE, SINSALTO, SUYO }
    private static final Modo[][] RONDAS = {
            {Modo.FIEL, Modo.SUYO, Modo.SUYO, Modo.SUYO}, {Modo.FIEL, Modo.REVES, Modo.SUYO, Modo.SUYO}, {Modo.FIEL, Modo.REVES, Modo.TARDE, Modo.SINSALTO}};
    /** Del centro de la sala al de cada mitad, dónde está el cristal, y entre un puesto y otro. */
    static final int LADO = 8, VIDRIO = 6, ENTRE = 3;
    /** Ticks de más del que llega tarde. */
    public static final int RETRASO = 26;
    private static final int CADA = 2;
    private static final double ALCANCE = 1.45;
    private static final float DANO = 3;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    /** Cómo está alguien: lo que se aparta del centro de su mitad, lo que se levanta y hacia dónde mira. */
    private record Gesto(double x, double z, double alto, float giro) {}

    private final Map<Hermano, List<Modo>> puestos = new EnumMap<>(Hermano.class);
    private final Map<Hermano, List<Display>> figuras = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Deque<Gesto>> hace = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Integer> ofrecido = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Boolean> hallado = new EnumMap<>(Hermano.class);
    private Sala s;
    private int reloj, ronda, fallos;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        for (Hermano h : DOS) {
            hace.put(h, new ArrayDeque<>());
            hallado.put(h, false);
        }
    }

    // --- Para las pruebas
    public int ronda() { return ronda; }
    public int fallos() { return fallos; }
    public boolean hallado(Hermano h) { return hallado.get(h); }
    /** Dónde está el que hace eso entre los que ve {@code h}, o -1. */
    public int puesto(Hermano h, Modo m) { return puestos.get(h).indexOf(m); }
    public Vec3 figura(Hermano h, int i) { return figuras.get(h).get(i).position(); }
    public Vec3 delante(Circulo c, Hermano h, int i) { return c.en(s.id, equis(h, i), 0, VIDRIO - 1.6); }

    private static int lado(Hermano h) { return h == Hermano.SEPULTURERO ? 1 : -1; }
    private static double equis(Hermano h, int i) { return lado(h) * LADO + (i - 1.5) * ENTRE; }
    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }

    private void barajar(Circulo c, Hermano h) {
        List<Modo> l = new ArrayList<>(List.of(RONDAS[ronda]));
        for (int i = l.size() - 1; i > 0; i--) Collections.swap(l, i, c.azar().nextInt(i + 1));
        puestos.put(h, l);
        ofrecido.put(h, -1);
        c.dar(h, null);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (ronda >= RONDAS.length) return true;
        if (reloj++ == 0) for (Hermano h : DOS) {
            barajar(c, h);
            List<Display> l = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                Display q = Gentio.figura(c, Registros.COMEDIANTE.get().de(Direction.NORTH, h == Hermano.SEPULTURERO ? 1 : 0), c.en(s.id, equis(h, i), 0, VIDRIO + 2.6), 1.4F, CADA + 1);
                Atrezo.alumbrar(q, 15);
                l.add(q);
            }
            figuras.put(h, l);
        }
        for (ServerPlayer j : todos) {
            Vec3 p = j.position().subtract(c.en(s.id, lado(Hermano.de(j)) * LADO, 0, -3));
            Deque<Gesto> l = hace.get(Hermano.de(j));
            l.addLast(new Gesto(Math.clamp(p.x, -6, 6) * 0.17, Math.clamp(p.z, -7, 7) * 0.13, Math.clamp(p.y, 0, 1.4), j.getYRot()));
            if (l.size() > RETRASO + 1) l.removeFirst();
        }
        if (todos.size() < 2) return false;
        if (reloj % CADA == 0) for (Hermano h : DOS) for (int i = 0; i < 4; i++) mover(c, h, i);
        for (ServerPlayer j : todos) ofrecer(c, j);
        if (!DOS.stream().allMatch(hallado::get)) return false;
        for (Hermano h : DOS) hallado.put(h, false);
        if (++ronda >= RONDAS.length) return true;
        for (Hermano h : DOS) barajar(c, h);
        for (ServerPlayer j : todos) Reglas.decir(j, "regla.dobles.otra");
        return false;
    }

    /** Es un espejo: quien se acerca al cristal ve que se le acercan. */
    private void mover(Circulo c, Hermano h, int i) {
        Deque<Gesto> l = hace.get(otro(h));
        if (l.isEmpty()) return;
        Modo m = puestos.get(h).get(i);
        Gesto g = m == Modo.TARDE ? l.peekFirst() : l.peekLast();
        double x = g.x, z = -g.z, alto = g.alto;
        float giro = -g.giro;
        switch (m) {
            case REVES -> {
                x = -x;
                giro = -giro;
            }
            case SINSALTO -> alto = 0;
            case SUYO -> {
                double t = (reloj + i * 37) * 0.045;
                x = Math.sin(t) * 0.7;
                z = Math.sin(t * 0.7 + i) * 0.5;
                giro = (float) (Math.sin(t * 0.9 + i * 2) * 80);
                alto = Math.max(0, Math.sin((reloj + i * 53) * 0.26)) * ((reloj + i * 53) / 24 % 5 == 0 ? 1.1 : 0);
            }
            default -> { }
        }
        Display q = figuras.get(h).get(i);
        q.setPos(c.en(s.id, equis(h, i) + x, alto, VIDRIO + 2.6 + z));
        q.setYRot(giro);
    }

    /** Se señala al que se tenga delante, pegado al cristal. */
    private void ofrecer(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        int cual = -1;
        if (!hallado.get(h)) for (int i = 0; i < 4; i++) if (j.position().subtract(delante(c, h, i)).horizontalDistance() < ALCANCE) cual = i;
        // solo al cambiar: cada aviso es un mensaje
        if (ofrecido.put(h, cual) == cual) return;
        int i = cual;
        List<Modo> l = puestos.get(h);
        c.dar(h, i < 0 ? null : new Faena(delante(c, h, i), (float) ALCANCE + 0.3F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.dobles"), true, o -> {
            // con retraso de red puede llegar cuando ya se han barajado
            if (puestos.get(h) == l && !hallado.get(h)) elegir(c, o, h, i);
        }));
    }

    private void elegir(Circulo c, ServerPlayer j, Hermano h, int i) {
        Vec3 p = c.en(s.id, equis(h, i), 1, VIDRIO);
        if (puestos.get(h).get(i) == Modo.FIEL) {
            hallado.put(h, true);
            Reglas.sonar(c, p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.9F + ronda * 0.2F);
            return;
        }
        fallos++;
        Reglas.sonar(c, p, SoundEvents.GLASS_HIT, 2, 0.5F);
        Reglas.sonar(c, p, SoundEvents.WITCH_CELEBRATE, 1.4F, 1.2F);
        Tren.herir(c, j, DANO);
        barajar(c, h);
        Reglas.decir(j, "regla.dobles.mal");
    }

    @Override public String aviso(Circulo c, Hermano h) { return hallado.get(h) ? "regla.dobles.espera" : "regla.dobles"; }

    @Override public Vec3 meta(Circulo c, Hermano h) { return puestos.isEmpty() || ronda >= RONDAS.length ? null : hallado.get(h) ? c.en(s.id, lado(h) * LADO, 0, -3) : delante(c, h, puesto(h, Modo.FIEL)); }

    @Override public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        figuras.values().forEach(l -> l.forEach(Display::discard));
        figuras.clear();
    }
}
