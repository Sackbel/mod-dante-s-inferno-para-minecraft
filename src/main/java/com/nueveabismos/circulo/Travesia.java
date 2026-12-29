package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java travesia sala remar escollo fuga...»: lo que hay que hacer por el camino en una sala que va en marcha (la zona lleva «viaje sala»), en ese orden.
 * Remar: una palada cada uno, a la vez. Escollo: uno lo aparta desde la proa y el otro lleva el timón; la próxima vez, al revés. Fuga: una vía de agua para
 * cada uno. Fallar duele y abre otra vía, pero nunca mata ni hace volver atrás.
 */
public final class Travesia implements Ganchos.Accion {
    public enum Lance { REMAR, ESCOLLO, FUGA }

    /** Ticks de margen entre las dos paladas, para el retraso de la red; paladas a la vez que hacen falta, y golpes de cada cosa. */
    public static final int VENTANA = 14, PALADAS = 5, GOLPES = 3, TAPONES = 4;
    private static final int ENTRE = 6, AGUANTA = 240, CADA = 60;
    /** Desde dónde viene el escollo, desde dónde se alcanza y dónde da. */
    private static final double VIENE = 52, ALCANCE = 34, DA = 11;
    private static final float DANO = 4;
    /** Donde se abren las vías de agua, medido desde el centro. */
    private static final int[][] VIAS = {{4, 6}, {-4, -4}, {4, -6}, {-4, 7}, {3, 0}, {-3, 11}};
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private Sala s;
    private final List<Lance> lances = new ArrayList<>();
    private final Map<Hermano, Integer> palada = new EnumMap<>(Hermano.class), hechos = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Vec3> puesto = new EnumMap<>(Hermano.class);
    private boolean empezado, avisado;
    private int reloj, desde, juntas, usada, escollos, vias, choques, pausa;
    private double falta;
    private Paisaje.Cosa cosa;

    @Override
    public void empezar(Circulo c, List<String> datos) {
        s = c.sala(datos.get(0));
        for (String d : datos.subList(1, datos.size())) lances.add(Lance.valueOf(d.toUpperCase(Locale.ROOT)));
    }

    /** Para las pruebas: la del agua que agarra. */
    public static Cienaga manos() { return new Quinto.Manos(); }

    public Lance lance() { return lances.isEmpty() ? null : lances.get(0); }
    public int choques() { return choques; }
    public int juntas() { return juntas; }

    private static int lado(Hermano h) { return h == Hermano.SEPULTURERO ? 1 : -1; }
    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (pausa > 0) {
            pausa--;
            return false;
        }
        if (lances.isEmpty()) return true;
        if (!empezado) {
            empezado = true;
            avisado = false;
            desde = reloj;
            hechos.clear();
            palada.clear();
            puesto.clear();
            preparar(c, todos);
        }
        switch (lance()) {
            case REMAR -> remar(c, todos);
            case ESCOLLO -> escollo(c, todos);
            case FUGA -> fuga(c, todos);
        }
        return false;
    }

    private void preparar(Circulo c, List<ServerPlayer> todos) {
        switch (lance()) {
            case REMAR -> {
                juntas = 0;
                usada = reloj;
                for (Hermano h : DOS) dar(c, h, new Vec3(lado(h) * (s.ancho - 2), 0, -2), Boton.ACCION, "remar", j -> palada(c, h, j));
                decir(todos, "remar", "remar");
            }
            case ESCOLLO -> {
                falta = VIENE;
                cosa = c.paisaje().escollo(c, s, lado(proel()), VIENE);
                for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.BELL_BLOCK, 1.4F, 0.6F);
                if (proel() == Hermano.SEPULTURERO) decir(todos, "escollo", "timon"); else decir(todos, "timon", "escollo");
            }
            case FUGA -> {
                for (Hermano h : DOS) {
                    int[] v = VIAS[vias++ % VIAS.length];
                    dar(c, h, new Vec3(v[0], 0, v[1]), Boton.ACCION, "fuga", j -> golpe(c, h, TAPONES, SoundEvents.WOOD_HIT));
                }
                Vec3 p = c.en(s.id, 0, 0, 0);
                Reglas.sonar(c, p, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.6F);
                decir(todos, "fuga", "fuga");
            }
        }
    }

    /** A quién le toca la proa. */
    private Hermano proel() { return escollos % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO; }

    private static void decir(List<ServerPlayer> todos, String daniel, String david) {
        for (ServerPlayer j : todos) Reglas.decir(j, "regla.travesia." + (Hermano.de(j) == Hermano.SEPULTURERO ? daniel : david));
    }

    private void dar(Circulo c, Hermano h, Vec3 donde, Boton b, String texto, java.util.function.Consumer<ServerPlayer> que) {
        Vec3 p = c.en(s.id, donde.x, 0, donde.z);
        puesto.put(h, p);
        c.dar(h, new Faena(p, 2.4F, b, Component.translatable("faena.nueveabismos.regla.travesia." + texto), true, que));
    }

    // --- Remar ---------------------------------------------------------------------------------------

    private void palada(Circulo c, Hermano h, ServerPlayer j) {
        Integer antes = palada.get(h), suya = palada.get(otro(h));
        if (antes != null && reloj - antes < ENTRE) return;
        palada.put(h, reloj);
        Vec3 p = c.en(s.id, lado(h) * (s.ancho + 2), -2, -2);
        c.mundo().sendParticles(ParticleTypes.SPLASH, p.x, p.y, p.z, 24, 0.5, 0.1, 0.8, 0.1);
        Reglas.sonar(c, p, SoundEvents.PLAYER_SPLASH, 0.7F, 0.6F);
        if (suya == null || suya <= usada || reloj - suya > VENTANA) return;
        usada = reloj;
        juntas++;
        Reglas.sonar(c, c.en(s.id, 0, 0, 0), SoundEvents.NOTE_BLOCK_BELL.value(), 1.2F, 0.6F + juntas * 0.12F);
        if (juntas >= PALADAS) acabado(c, 20);
    }

    private void remar(Circulo c, List<ServerPlayer> todos) {
        // el compás, para darle a la vez
        if ((reloj - desde) % 30 == 5) Reglas.sonar(c, c.en(s.id, 0, 0, 0), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.6F, 0.6F);
        for (Hermano h : DOS) {
            Integer p = palada.get(h);
            if (p == null || p <= usada || reloj - p != VENTANA + 1) continue;
            // una sola pala la hace girar
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, 0, 0), -lado(h), 0.6F, 12);
            if (!avisado) decir(todos, "compas", "compas");
            avisado = true;
        }
    }

    // --- Lo que viene de frente ------------------------------------------------------------------------

    private void escollo(Circulo c, List<ServerPlayer> todos) {
        falta -= Paisaje.PASO;
        Hermano proa = proel(), popa = otro(proa);
        if (!avisado && falta <= ALCANCE) {
            avisado = true;
            dar(c, proa, new Vec3(lado(proa) * (s.ancho - 2), 0, 8), Boton.GOLPE, "escollo", j -> golpe(c, proa, GOLPES, SoundEvents.ANVIL_PLACE));
            dar(c, popa, new Vec3(0, 0, -13), Boton.ACCION, "timon", j -> golpe(c, popa, GOLPES, SoundEvents.WOODEN_TRAPDOOR_CLOSE));
        }
        if (falta > DA) return;
        choques++;
        Vec3 p = c.en(s.id, lado(proa) * s.ancho, 0, DA);
        for (ServerPlayer j : todos) Tren.herir(c, j, DANO);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1);
        Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, 0, 0), -lado(proa), 1, 24);
        Reglas.sonar(c, p, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 2, 0.4F);
        // el golpe abre una vía, si no venía ya otra
        if (lances.size() < 2 || lances.get(1) != Lance.FUGA) lances.add(1, Lance.FUGA);
        librar();
        acabado(c, 24);
    }

    private void librar() {
        if (cosa != null) cosa.apartar(lado(proel()));
        cosa = null;
        escollos++;
    }

    // --- Lo que se hace a golpes -------------------------------------------------------------------------

    private void golpe(Circulo c, Hermano h, int cuantos, net.minecraft.sounds.SoundEvent suena) {
        int n = hechos.merge(h, 1, Integer::sum);
        Reglas.sonar(c, puesto.get(h), suena, 1, 0.6F + n * 0.12F);
        if (n < cuantos) return;
        c.dar(h, null);
        if (hechos.getOrDefault(otro(h), 0) < cuantos) return;
        if (lance() == Lance.ESCOLLO) librar();
        acabado(c, lance() == Lance.ESCOLLO ? 40 : 20);
    }

    private void fuga(Circulo c, List<ServerPlayer> todos) {
        for (Hermano h : DOS) {
            if (hechos.getOrDefault(h, 0) >= TAPONES || reloj % 3 != 0) continue;
            Vec3 p = puesto.get(h);
            c.mundo().sendParticles(ParticleTypes.FALLING_WATER, p.x, p.y + 1.3, p.z, 8, 0.15, 0.4, 0.15, 0);
            c.mundo().sendParticles(ParticleTypes.SPLASH, p.x, p.y + 0.1, p.z, 10, 0.4, 0, 0.4, 0);
            if (reloj % 24 == 0) Reglas.sonar(c, p, SoundEvents.BUCKET_EMPTY, 0.8F, 0.6F);
        }
        int va = reloj - desde - AGUANTA;
        if (va >= 0 && va % CADA == 0) for (ServerPlayer j : todos) Tren.herir(c, j, 1);
    }

    private void acabado(Circulo c, int espera) {
        for (Hermano h : DOS) c.dar(h, null);
        lances.remove(0);
        empezado = false;
        pausa = espera;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return puesto.get(h); }

    @Override public void acabar(Circulo c) { for (Hermano h : DOS) c.dar(h, null); }
}
