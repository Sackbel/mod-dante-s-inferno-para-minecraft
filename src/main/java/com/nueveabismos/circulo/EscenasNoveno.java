package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasOctavo.CALLADA;
import static com.nueveabismos.circulo.EscenasOctavo.SE_QUEDO;
import static com.nueveabismos.circulo.EscenasOctavo.SIGUE;
import static com.nueveabismos.circulo.EscenasOctavo.cadaCual;
import static com.nueveabismos.circulo.EscenasOctavo.l;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del noveno círculo; los textos, en {@code noveno/textos.txt}. */
final class EscenasNoveno {
    static final String MARTIN = "noveno.martin", ROMPER = "romper", DEJAR = "dejar", ESPEJO = "noveno.espejo";

    /** Lo que fue de él, para el epílogo: libre, dejado o, si no coincidieron, disputado. */
    static final Predicate<Memoria> LIBRE = d -> d.es(MARTIN, SEPULTURERO, ROMPER) && d.es(MARTIN, CAMPANERO, ROMPER),
            DEJADO = d -> d.es(MARTIN, SEPULTURERO, DEJAR) && d.es(MARTIN, CAMPANERO, DEJAR), DISPUTADO = LIBRE.or(DEJADO).negate();

    private EscenasNoveno() {}

    static void apuntar() {
        EscenasVigilia.apuntar();
        Ganchos.escena("noveno.llegada", EscenasNoveno::llegada);
        Ganchos.escena("noveno.debajo", EscenasNoveno::debajo);
        Ganchos.escena("noveno.canto", EscenasNoveno::canto);
        Ganchos.escena(MARTIN, EscenasNoveno::martin);
        Ganchos.escena("noveno.aldaba", EscenasNoveno::aldaba);
        Ganchos.escena(ESPEJO, EscenasNoveno::espejo);
        // «java martin sala»: ahí sigue, hundido hasta el cuello, salvo que lo hayan sacado
        Ganchos.accion("martin", () -> EscenasSegundo.deUnaVez((c, d) -> {
            if (LIBRE.test(c.progreso())) c.abrir("hoyo");
            else hundido(c);
        }));
    }

    // --- Ayudas ----------------------------------------------------------------------------------------------

    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }

    /** Uno al lado del otro, mirando a +Z. */
    private static void alFrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, -a, 8);
        s.colocar(m, CAMPANERO, a, 0, a, 8);
    }

    private static void enfrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, a, 0);
        s.colocar(m, CAMPANERO, a, 0, -a, 0);
    }

    // --- 1. Eso ----------------------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "orilla", 0, -8);
        Plano lejos = s.entre(0.4, 2.2, -5.6, 0, 2, 8, 0.2, 5.6, -8.4, 0, 2.6, 24), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0), dos = s.entre(0.5, 2, 4.6, 0, 1.3, 0, 0.2, 1.9, 3.6, 0, 1.3, 0);
        // sin música ni palabras: a uno se le ve el aliento, y al otro no
        return Escena.de("noveno.llegada",
                Paso.toma(110).negro(40, 0).con(Vista.de(lejos)).alEmpezar(m -> alFrente(m, s, 1.2)),
                Paso.toma(60).con(Vista.de(aDavid)).al(6, m -> vaho(m, s)).al(34, m -> vaho(m, s)),
                Paso.toma(44).con(Vista.de(aDaniel)),
                toma(aDaniel, 14, "hielo.1.daniel"),
                toma(aDavid, 14, "hielo.2.david"),
                toma(dos, 50, "hielo.3.daniel").negro(0, 14));
    }

    private static void vaho(Marcha m, Plato s) { for (Hermano h : DOS) EscenasPrimero.motas(m, h, ParticleTypes.CLOUD, s.p(1.15, 1.5, 0.4), 3, 0.05, 0.03, 0.005); }

    // --- 2. Más abajo ----------------------------------------------------------------------------------------

    private static Escena debajo(Circulo c) {
        Plato s = new Plato(c, "claro", 0, 0);
        Plano suelo = s.entre(-3.4, 4.6, -4.4, 0, -0.6, 1.4, 3, 5.4, -3.4, 0.4, -0.6, 2.4), hondo = s.entre(0.4, 2.7, 1.2, 0.2, -1, 3.2, 0.2, 1.7, 1.8, 0.2, -1, 3.2), dos = s.entre(0.4, 1.1, 4.4, 0, 1.3, 0, 0.2, 1, 3.8, 0, 1.3, 0), aDaniel = s.fijo(0.4, 1.5, 2.1, -1.1, 1.4, 0), aDavid = s.fijo(-0.4, 1.6, 2.1, 1.1, 1.55, 0);
        return Escena.de("noveno.debajo",
                toma(suelo, 10, "cristal.1.daniel").negro(12, 0).alEmpezar(m -> {
                    alFrente(m, s, 1.1);
                    for (int i = 0; i < 4; i++) c.abrir("escarcha_" + i);
                }),
                toma(aDavid, 6, "cristal.2.david"),
                toma(suelo, 14, "cristal.3.daniel"),
                toma(dos, 14, "cristal.4.urraca").cuando(SIGUE),
                toma(aDavid, 14, "cristal.5.david").cuando(SIGUE.negate()),
                toma(aDaniel, 8, "cristal.6.daniel"),
                toma(aDavid, 8, "cristal.7.david"),
                toma(aDaniel, 8, "cristal.8.daniel"),
                toma(aDavid, 16, "cristal.9.david"),
                toma(hondo, 10, "cristal.10.abajo").alEmpezar(m -> cruje(m, 0.6F)),
                toma(aDaniel, 8, "cristal.11.daniel"),
                toma(hondo, 8, "cristal.12.abajo"),
                toma(aDavid, 4, "cristal.13.david"),
                toma(aDaniel, 10, "cristal.14.daniel"),
                toma(hondo, 16, "cristal.15.abajo"),
                toma(aDavid, 8, "cristal.16.david"),
                toma(hondo, 24, "cristal.17.abajo"),
                toma(dos, 24, "cristal.18.nadie").negro(0, 10).al(10, m -> golpe(m, s)).al(34, m -> golpe(m, s)).al(52, m -> golpe(m, s)));
    }

    private static void cruje(Marcha m, float tono) { sonarles(m, SoundEvents.GLASS_STEP, 1.6F, tono); }

    private static void golpe(Marcha m, Plato s) {
        sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6F);
        cruje(m, 0.5F);
        Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 2.4), 0.6F);
    }

    // --- 3. De cruz en cruz ----------------------------------------------------------------------------------

    private static Escena canto(Circulo c) {
        Plato s = new Plato(c, "camino", 0, -33);
        Predicate<Memoria> libre = d -> d.es(EscenasPrimero.RODRIGO, EscenasPrimero.LIBRE), perdido = d -> d.es(EscenasPrimero.RODRIGO, Paso.DESACUERDO), dejado = libre.or(perdido).negate();
        Plano lejos = s.entre(-2.6, 2.2, -3.8, 1, 2, 12, -1.6, 2.6, -3.2, 1.6, 2.6, 16), dos = s.entre(0.6, 2, -3.8, 0, 1.5, 4, 0.3, 1.9, -3.2, 0, 1.6, 4), aDaniel = s.fijo(0.3, 1.6, 1.9, -1.1, 1.4, 0), aDavid = s.fijo(-0.3, 1.7, 1.9, 1.1, 1.55, 0);
        return Escena.de("noveno.canto",
                toma(dos, 14, "copla.1.daniel").negro(12, 0).alEmpezar(m -> alFrente(m, s, 1.1)),
                conNieve(toma(lejos, 8, "copla.2.nadie"), s).cuando(libre),
                canta(conNieve(toma(lejos, 6, "copla.3.rodrigo"), s)).cuando(libre),
                canta(conNieve(toma(lejos, 16, "copla.4.rodrigo"), s)).cuando(libre),
                toma(aDaniel, 8, "copla.5.daniel").cuando(libre),
                toma(lejos, 10, "copla.6.rodrigo").cuando(libre),
                toma(aDavid, 8, "copla.7.david").cuando(libre),
                toma(lejos, 24, "copla.8.rodrigo").cuando(libre).negro(0, 10),

                toma(aDavid, 12, "copla.9.david").cuando(dejado),
                toma(aDaniel, 14, "copla.10.daniel").cuando(dejado),
                toma(aDavid, 20, "copla.11.david").cuando(dejado),
                toma(lejos, 24, "copla.12.daniel").cuando(dejado).negro(0, 10),

                conNieve(toma(lejos, 8, "copla.13.nadie"), s).cuando(perdido),
                canta(conNieve(toma(lejos, 14, "copla.14.rodrigo"), s)).cuando(perdido),
                toma(aDaniel, 8, "copla.15.daniel").cuando(perdido).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.INCLINARSE)),
                conNieve(toma(lejos, 20, "copla.16.nadie"), s).cuando(perdido),
                toma(aDavid, 6, "copla.17.david").cuando(perdido).alEmpezar(m -> los(m, Movimiento.NINGUNO)),
                toma(aDaniel, 18, "copla.18.daniel").cuando(perdido),
                toma(dos, 20, "copla.19.david").cuando(perdido).negro(0, 10));
    }

    /** Las notas de la copla, en semitonos; con la nieve, llegan bajas. */
    static final int[] COPLA = {5, 8, 10, 8, 12, 10, 8, 5};

    private static Paso canta(Paso p) {
        for (int i = 0; i < COPLA.length; i++) {
            int nota = COPLA[i];
            p.al(6 + i * 8, m -> sonarles(m, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.35F, (float) Math.pow(2, (nota - 12) / 12.0)));
        }
        return p;
    }

    private static Paso conNieve(Paso p, Plato s) {
        for (int t = 2; t < 60; t += 4) p.al(t, m -> {
            var r = m.mundo.random;
            for (Hermano h : DOS) for (int i = 0; i < 5; i++)
                m.mundo.sendParticles(m.jugador(h), ParticleTypes.SNOWFLAKE, true, s.p(7, 0, 0).x + r.nextDouble() * 3, s.p(0, 0.4, 0).y + r.nextDouble() * 4, s.p(0, 0, 0).z + r.nextDouble() * 12, 0, -1, r.nextDouble() * 0.1 - 0.06, 0.1, 0.5);
        });
        return p;
    }

    // --- 4. A tres días --------------------------------------------------------------------------------------

    /** Lo que se hunde: la barbilla queda a ras del hielo. */
    private static final double HONDO = 1.37;

    private static Plato umbral(Circulo c) { return new Plato(c, "umbral", 0, 2); }

    private static Vecino hallado(Circulo c) {
        Vec3 p = umbral(c).p(0, 0, 0);
        for (Vecino v : c.mundo().getEntitiesOfClass(Vecino.class, new AABB(p, p).inflate(3), v -> v.quien() == Quien.MARTIN && !v.isRemoved())) return v;
        return null;
    }

    /** En su sitio, de cara a la puerta, con el hielo alrededor del cuello. */
    private static Vecino hundido(Circulo c) {
        Vecino v = hallado(c);
        if (v != null) return v;
        Plato s = umbral(c);
        v = c.utileria(Compania.vecino(c, Quien.MARTIN, s.p(0, -HONDO, 0), s.p(0, -HONDO, 5), Postura.DE_PIE));
        double[][] placas = {{-0.42, 0.06, 0.34, 0.2, 0.9}, {0.43, -0.05, 0.34, 0.16, 0.86}, {0.05, -0.46, 1.1, 0.24, 0.34}, {-0.04, 0.5, 0.96, 0.09, 0.3}, {-0.62, -0.42, 0.4, 0.12, 0.44}, {0.64, 0.4, 0.42, 0.1, 0.4}};
        for (int i = 0; i < placas.length; i++) {
            double[] q = placas[i];
            c.utileria(Atrezo.bloque(c.mundo(), s.p(q[0], 0, q[1]), i == 2 || i == 4 ? Noveno.nieve() : Noveno.firme(), new Vector3f((float) -q[2] / 2, 0, (float) -q[4] / 2), new Vector3f((float) q[2], (float) q[3], (float) q[4])));
        }
        return v;
    }

    private static void sinHielo(Circulo c) {
        Vec3 p = umbral(c).p(0, 0, 0);
        c.mundo().getEntitiesOfClass(Display.class, new AABB(p, p).inflate(1.2)).forEach(Display::discard);
    }

    private static void rodean(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.15, 2.3, 0, 0);
        s.colocar(m, CAMPANERO, 1.15, 2.3, 0, 0);
    }

    private static Predicate<Memoria> olvido(Hermano h) { return d -> d.es(EscenasCuarto.EMPENO, h, EscenasCuarto.PADRE); }

    private static Escena martin(Circulo c) {
        Plato s = umbral(c);
        Plano espalda = s.entre(0.9, 2.3, -6.4, 0, 1.2, 1.5, 0.5, 1.5, -4.6, 0, 0.9, 1.5), aEl = s.entre(0.3, 0.72, 1.9, 0, 0.34, 0, 0.2, 0.66, 1.5, 0, 0.34, 0), cerca = s.fijo(-0.25, 0.55, 1.25, 0, 0.34, 0),
                aDaniel = s.fijo(0, 0.95, 0.5, -1.15, 1.42, 2.3), aDavid = s.fijo(0, 1.05, 0.5, 1.15, 1.6, 2.3), dos = s.entre(0.5, 1.2, -2.2, 0, 1.15, 2.3, 0.3, 1.1, -1.8, 0, 1.15, 2.3), lado = s.entre(-3.6, 1.6, 0.6, 0, 0.9, 1, -3, 1.4, 0.7, 0, 0.9, 1),
                rina = s.entre(-2.4, 1.9, -1.5, 0, 1.2, 2, -2, 1.8, -1.1, 0, 1.2, 2), dePie = s.entre(0.3, 1.7, 2.2, 0, 1.55, 0, 0.2, 1.65, 1.9, 0, 1.55, 0), tres = s.entre(-4, 2, 0, 0, 1.2, 1.1, -3.4, 1.9, 0.3, 0, 1.2, 1.1), puerta = s.entre(1.6, 1.8, -1.6, 0, 1.7, 5, 1.2, 1.7, -0.8, 0, 1.8, 5);
        Predicate<Memoria> a = olvido(SEPULTURERO), b = olvido(CAMPANERO), ambos = a.and(b), soloDaniel = a.and(b.negate()), soloDavid = b.and(a.negate()), ninguno = a.or(b).negate();
        Predicate<Memoria> tira = dice(MARTIN, SEPULTURERO, ROMPER).and(LIBRE.negate()), tiraElOtro = dice(MARTIN, CAMPANERO, ROMPER).and(LIBRE.negate()), disputa = tira.or(tiraElOtro);
        Vecino[] v = new Vecino[1];
        Opcion[] que = {new Opcion(ROMPER, texto(MARTIN + "." + ROMPER)), new Opcion(DEJAR, texto(MARTIN + "." + DEJAR))};
        return Escena.de(MARTIN,
                Paso.toma(66).negro(14, 0).con(Vista.de(espalda)).alEmpezar(m -> {
                    c.cerrar("hoyo");
                    s.colocar(m, SEPULTURERO, -1.1, -2.8, 0, 0);
                    s.colocar(m, CAMPANERO, 1.1, -2.8, 0, 0);
                    v[0] = hundido(c);
                }).al(20, m -> sonarles(m, SoundEvents.CHAIN_STEP, 1.2F, 0.7F)).al(34, m -> sonarles(m, SoundEvents.CHAIN_STEP, 1.2F, 0.6F)),
                toma(espalda, 16, "umbrales.1.cuello"),
                // rodean, para verle la cara
                Paso.toma(50).con(Vista.de(aEl)).alEmpezar(m -> {
                    rodean(m, s);
                    v[0].mirar(m.jugador(SEPULTURERO));
                }),
                toma(aDaniel, 20, "umbrales.2.daniel").cuando(ninguno),
                toma(aDaniel, 10, "umbrales.3.daniel").cuando(ninguno),

                toma(aDaniel, 8, "umbrales.5.daniel").cuando(soloDaniel),
                toma(aDavid, 14, "umbrales.6.david").cuando(soloDaniel),
                toma(aDaniel, 8, "umbrales.7.daniel").cuando(soloDaniel),
                toma(aEl, 12, "umbrales.8.martin").cuando(soloDaniel),
                toma(aDavid, 10, "umbrales.9.david").cuando(soloDaniel),

                toma(aDavid, 8, "umbrales.11.david").cuando(soloDavid),
                toma(aDaniel, 14, "umbrales.12.daniel").cuando(soloDavid),
                toma(aDavid, 8, "umbrales.13.david").cuando(soloDavid),
                toma(aEl, 14, "umbrales.14.martin").cuando(soloDavid),
                toma(aDaniel, 10, "umbrales.3.daniel").cuando(soloDavid),

                toma(aDavid, 8, "umbrales.16.david").cuando(ambos),
                toma(aDaniel, 8, "umbrales.17.daniel").cuando(ambos),
                toma(aDavid, 16, "umbrales.18.david").cuando(ambos),
                toma(cerca, 14, "umbrales.19.martin").cuando(ambos),
                toma(aDaniel, 8, "umbrales.20.daniel").cuando(ambos),
                toma(cerca, 16, "umbrales.21.martin").cuando(ambos),
                toma(aDavid, 10, "umbrales.22.david").cuando(ambos),

                toma(aEl, 24, "umbrales.4.martin"),
                toma(cerca, 10, "umbrales.24.martin"),
                toma(cerca, 10, "umbrales.25.martin"),
                toma(aEl, 10, "umbrales.26.martin"),
                toma(aEl, 18, "umbrales.27.martin"),
                toma(aDaniel, 16, "umbrales.28.daniel"),
                toma(aDavid, 14, "umbrales.29.david").alEmpezar(m -> v[0].mirar(m.jugador(CAMPANERO))),
                toma(cerca, 14, "umbrales.30.martin"),
                toma(cerca, 16, "umbrales.31.martin"),
                toma(aDavid, 30, "umbrales.32.nadie"),
                toma(aEl, 10, "umbrales.33.martin").alEmpezar(m -> v[0].mirar(m.jugador(SEPULTURERO))),
                toma(aDaniel, 10, "umbrales.34.daniel"),
                toma(aEl, 8, "umbrales.35.martin"),
                toma(aDaniel, 12, "umbrales.36.daniel"),
                toma(aEl, 24, "umbrales.37.martin"),

                // la que él enterró
                toma(dos, 14, "umbrales.38.urraca").cuando(SIGUE),
                toma(cerca, 8, "umbrales.39.martin").cuando(SIGUE),
                toma(dos, 14, "umbrales.40.urraca").cuando(SIGUE),
                toma(cerca, 14, "umbrales.41.martin").cuando(SIGUE),
                toma(dos, 26, "umbrales.42.urraca").cuando(SIGUE),
                toma(dos, 12, "umbrales.43.nadie").cuando(CALLADA),
                toma(dos, 14, "umbrales.44.urraca").cuando(CALLADA),
                toma(cerca, 18, "umbrales.45.martin").cuando(CALLADA),
                toma(dos, 30, "umbrales.46.urraca").cuando(CALLADA),
                toma(aDaniel, 12, "umbrales.47.daniel").cuando(SE_QUEDO),
                toma(aEl, 8, "umbrales.48.martin").cuando(SE_QUEDO),
                toma(aDaniel, 14, "umbrales.49.daniel").cuando(SE_QUEDO),
                toma(cerca, 22, "umbrales.50.martin").cuando(SE_QUEDO),

                Paso.secreto(MARTIN, DEJAR, texto(MARTIN), que).pesa(d -> LIBRE.test(d) ? 5 : DEJADO.test(d) ? 0 : -4).con(Vista.de(dos)),

                // lo sacan
                toma(aEl, 10, "umbrales.51.martin").cuando(LIBRE),
                Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).libre().con(Vista.de(lado)).cuando(LIBRE).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -0.9, 1.9, 0, 0);
                    s.colocar(m, CAMPANERO, 0.9, 1.9, 0, 0);
                }),
                Paso.toma(44).con(Vista.de(lado)).cuando(LIBRE).alEmpezar(m -> los(m, Movimiento.PESADO)).al(9, m -> {
                    sinHielo(c);
                    c.abrir("hoyo");
                    for (int i = -1; i <= 1; i++) Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, s.p(i * 0.5, 0.3, i * 0.2), 1.3F);
                    sonarles(m, SoundEvents.GLASS_BREAK, 2, 0.5F);
                    sonarles(m, SoundEvents.PLAYER_HURT_FREEZE, 1, 0.6F);
                }),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 30)).libre().con(Vista.de(lado)).cuando(LIBRE).alEmpezar(m -> los(m, Movimiento.DE_RODILLAS)),
                sube(toma(lado, 40, "umbrales.52.nadie"), v, s).cuando(LIBRE).alEmpezar(m -> cruje(m, 0.6F)),
                toma(dePie, 18, "umbrales.53.martin").cuando(LIBRE).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    rodean(m, s);
                    v[0].setPos(s.p(0, 0, 0));
                }),
                toma(dePie, 12, "umbrales.54.martin").cuando(LIBRE),
                toma(dePie, 18, "umbrales.55.martin").cuando(LIBRE),
                toma(tres, 8, "umbrales.56.daniel").cuando(LIBRE),
                toma(tres, 18, "umbrales.57.martin").cuando(LIBRE),
                toma(puerta, 12, "umbrales.58.martin").cuando(LIBRE).alEmpezar(m -> {
                    v[0].mirar(null);
                    v[0].encarar(s.p(0, 0, 5));
                    s.colocar(m, SEPULTURERO, -1.6, 2.3, 0, 5);
                    s.colocar(m, CAMPANERO, 1.6, 2.3, 0, 5);
                }),
                toma(puerta, 30, "umbrales.59.martin").cuando(LIBRE).negro(0, 14),

                // lo dejan
                toma(aDaniel, 12, "umbrales.60.daniel").cuando(DEJADO),
                toma(aEl, 12, "umbrales.61.martin").cuando(DEJADO),
                toma(aDavid, 12, "umbrales.62.david").cuando(DEJADO),
                toma(cerca, 16, "umbrales.63.martin").cuando(DEJADO),

                // uno golpea, y el otro le sujeta el brazo
                Paso.toma(40).con(Vista.de(rina)).cuando(disputa).alEmpezar(m -> {
                    boolean el = tira.test(m);
                    s.colocar(m, SEPULTURERO, el ? -0.4 : -0.75, el ? 1.7 : 2.2, 0, 0);
                    s.colocar(m, CAMPANERO, el ? 0.75 : 0.4, el ? 2.2 : 1.7, 0, 0);
                    m.representar(el ? SEPULTURERO : CAMPANERO, Movimiento.CARGANDO);
                }).al(16, m -> {
                    m.representar(tira.test(m) ? CAMPANERO : SEPULTURERO, Movimiento.SUJETAR);
                    sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.7F);
                }),
                toma(rina, 8, "umbrales.65.david").cuando(tira),
                toma(rina, 8, "umbrales.67.daniel").cuando(tira),
                toma(rina, 14, "umbrales.68.david").cuando(tira),
                toma(rina, 8, "umbrales.69.daniel").cuando(tiraElOtro),
                toma(rina, 8, "umbrales.70.david").cuando(tiraElOtro),
                toma(rina, 14, "umbrales.71.daniel").cuando(tiraElOtro),
                toma(aEl, 16, "umbrales.66.martin").cuando(disputa).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    rodean(m, s);
                }),
                toma(cerca, 10, "umbrales.72.martin").cuando(disputa),
                toma(cerca, 18, "umbrales.55.martin").cuando(disputa),
                toma(dos, 30, "umbrales.64.martin").cuando(LIBRE.negate()).negro(0, 14));
    }

    /** Tiran de él, y sale poco a poco. */
    private static Paso sube(Paso p, Vecino[] v, Plato s) {
        for (int i = 1; i <= 20; i++) {
            double queda = HONDO * (1 - i / 20.0);
            p.al(i * 2, m -> v[0].setPos(s.p(0, -queda, 0)));
        }
        return p;
    }

    private static Escena aldaba(Circulo c) {
        Plato s = umbral(c);
        // de espaldas a él y de cara a la puerta, que está en z 5
        Plano llaman = s.entre(2.8, 2, -0.6, 0, 1.6, 4.6, 2.2, 1.9, 0.2, 0, 1.6, 4.6), rendija = s.entre(1, 1.1, 2.4, 0, 0.3, 5, 0.7, 0.8, 2.9, 0, 0.3, 5), vacio = s.entre(0, 2.2, 4.1, 0, 0.3, 0, 0, 2.3, 4.2, 0, 0.8, -4), aEl = s.entre(-0.7, 0.6, 1.5, 0, 0.34, 0, -0.5, 0.55, 1.2, 0, 0.34, 0),
                aDaniel = s.fijo(0.1, 1.55, 0.7, -1, 1.45, 2.6), aDavid = s.fijo(-0.1, 1.65, 0.7, 1, 1.6, 2.6);
        Paso golpes = Paso.toma(70).negro(10, 0).con(Vista.de(llaman)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1, 3.2, 0, 5);
            s.colocar(m, CAMPANERO, 1, 3.2, 0, 5);
            if (LIBRE.test(m)) c.abrir("hoyo");
            else hundido(c);
        });
        for (int i = 0; i < 3; i++) golpes.al(12 + i * 14, m -> sonarles(m, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.9F, 0.6F));
        Consumer<Marcha> vuelve = m -> {
            s.colocar(m, SEPULTURERO, -1, 2.6, 0, 0);
            s.colocar(m, CAMPANERO, 1, 2.6, 0, 0);
        };
        return Escena.de("noveno.aldaba",
                golpes,
                toma(llaman, 24, "aldaba.1.nadie"),
                toma(vacio, 16, "aldaba.2.daniel").cuando(LIBRE).alEmpezar(vuelve),
                toma(aDavid, 14, "aldaba.3.david").cuando(LIBRE),
                toma(rendija, 30, "aldaba.4.nadie").cuando(LIBRE).al(20, m -> sonarles(m, SoundEvents.WOOD_STEP, 1.2F, 0.6F)).al(28, m -> sonarles(m, SoundEvents.CAMPFIRE_CRACKLE, 1.6F, 1)),
                toma(aDavid, 24, "aldaba.5.david").cuando(LIBRE).negro(0, 12),
                toma(aEl, 10, "aldaba.6.martin").cuando(DEJADO).alEmpezar(vuelve),
                toma(aEl, 18, "aldaba.7.martin").cuando(DEJADO),
                toma(aDaniel, 8, "aldaba.8.daniel").cuando(DEJADO),
                toma(aEl, 30, "aldaba.9.martin").cuando(DEJADO).negro(0, 12),
                toma(aEl, 10, "aldaba.10.martin").cuando(DISPUTADO).alEmpezar(vuelve),
                toma(aDavid, 10, "aldaba.11.david").cuando(DISPUTADO),
                toma(aEl, 30, "aldaba.12.martin").cuando(DISPUTADO).negro(0, 12));
    }

    // --- 5. Lo que cuesta ------------------------------------------------------------------------------------

    /** El de Daniel, a +X; el de David, a −X. {@code a}: hacia el hielo. */
    private static Plano plano(Plato s, int l, double... d) { return s.entre(d[0] * l, d[1], d[2], d[3] * l, d[4], d[5], d[6] * l, d[7], d[8], d[9] * l, d[10], d[11]); }

    private static Escena espejo(Circulo c) {
        Plato s = new Plato(c, "luna", 0, 0);
        Plano[] lejos = new Plano[2], figura = new Plano[2], aEl = new Plano[2], cara = new Plano[2];
        for (int i = 0; i < 2; i++) {
            int l = i == 0 ? 1 : -1;
            lejos[i] = plano(s, l, 4.4, 2.2, -2.8, 11, 1.8, 0.4, 5.4, 2, -2.2, 11, 1.6, 0.3);
            figura[i] = i == 0 ? plano(s, l, 9, 1.8, -1.5, 11.3, 1.3, 0, 9.4, 1.75, -1.2, 11.3, 1.35, 0) : plano(s, l, 9.2, 2.3, -1.6, 11.2, 0.6, 0, 9.8, 2.1, -1.3, 11.2, 0.6, -0.2);
            aEl[i] = plano(s, l, 8.3, 1.75, 0.9, 9.6, 1.7, 2.5, 8.5, 1.75, 1.1, 9.6, 1.75, 2.5);
            cara[i] = plano(s, l, 9.7, 1.75, -0.8, 7.6, 1.5, 0, 9.5, 1.75, -0.7, 7.6, 1.5, 0);
        }
        Plano dos = s.entre(0.3, 2.1, -4.2, 0, 1.4, 0, 0.1, 2, -3.4, 0, 1.4, 0), aDaniel = s.fijo(0, 1.65, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(0, 1.75, -1.7, 1.1, 1.6, 0), pies = s.entre(0, 3, -1.8, 0, 0, 0.2, 0, 2.7, -1.5, 0, 0, 0.2);
        Predicate<Memoria>[] a = tres(SEPULTURERO), b = tres(CAMPANERO);
        List<net.minecraft.world.entity.Entity> suyo = new ArrayList<>();
        String[] claves = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
        List<Paso> l = new ArrayList<>();
        l.add(cadaCual(lejos[0], lejos[1], 30, l("azogue.8.nadie"), l("azogue.1.nadie")).negro(14, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 7.6, 0, 13, 0);
            s.colocar(m, CAMPANERO, -7.6, 0, -13, 0);
            visiones(c, m, s, suyo);
            for (Hermano h : DOS) sonarle(m, h, SoundEvents.BEACON_DEACTIVATE, 0.8F, 0.5F);
        }));
        l.add(cadaCual(figura[0], figura[1], 18, l("azogue.9.acreedor", "azogue.10.daniel"), l("azogue.2.acreedor", "azogue.3.david")).alEmpezar(m -> escarcha(c, m, s, suyo, 0)));
        l.add(cadaCual(aEl[0], aEl[1], 14, l("azogue.11.acreedor", "azogue.12.acreedor"), l("azogue.4.acreedor", "azogue.5.acreedor")).alEmpezar(m -> escarcha(c, m, s, suyo, 1)));
        l.add(cadaCual(cara[0], cara[1], 14, l("azogue.13.daniel"), l("azogue.6.david")));
        l.add(cadaCual(aEl[0], aEl[1], 12, l("azogue.14.acreedor"), l("azogue.7.acreedor")));
        l.add(cadaCual(figura[0], figura[1], 40, l("azogue.15.acreedor"), l("azogue.15.acreedor")).negro(0, 12).alEmpezar(m -> escarcha(c, m, s, suyo, 2)).al(50, m -> sonarles(m, SoundEvents.GLASS_BREAK, 1.4F, 0.5F)));

        l.add(toma(dos, 14, "azogue.16.david").negro(14, 0).alEmpezar(m -> {
            suyo.forEach(net.minecraft.world.entity.Entity::discard);
            suyo.clear();
            enfrente(m, s, 1.1);
        }));
        l.add(toma(aDaniel, 16, "azogue.17.daniel"));
        Map<Hermano, Duda> dudas = new java.util.EnumMap<>(Hermano.class);
        for (Hermano h : DOS) {
            List<Opcion> o = new ArrayList<>();
            for (String k : claves) o.add(new Opcion(k, texto(ESPEJO + "." + k)));
            dudas.put(h, new Duda(texto(ESPEJO + (h == SEPULTURERO ? ".daniel" : ".david")), o));
        }
        l.add(Paso.contar(ESPEJO, dudas).con(Vista.de(aDavid), Vista.de(aDaniel)));
        for (int i = 0; i < 3; i++) l.add(toma(aDaniel, 16, "azogue." + (18 + i) + ".daniel").cuando(a[i]));
        for (int i = 0; i < 3; i++) l.add(toma(aDavid, 18, "azogue." + (21 + i) + ".david").cuando(b[i]));
        // lo que queda entre los dos, según lo que ha dicho cada uno
        String[][][] luego = {
                {{"azogue.24.daniel", "azogue.25.david", "azogue.26.daniel"}, {"azogue.32.daniel", "azogue.33.david"}, {"azogue.36.daniel", "azogue.37.david"}},
                {{"azogue.34.david", "azogue.35.daniel"}, {"azogue.28.nadie"}, {"azogue.40.daniel", "azogue.41.david"}},
                {{"azogue.38.david", "azogue.39.daniel"}, {"azogue.42.david", "azogue.43.daniel"}, {"azogue.29.daniel", "azogue.30.david", "azogue.31.nadie"}}};
        for (int i = 0; i < 3; i++) for (int k = 0; k < 3; k++) for (int f = 0; f < luego[i][k].length; f++) {
            String t = luego[i][k][f];
            Paso p = toma(t.endsWith("daniel") ? aDaniel : t.endsWith("david") ? aDavid : i == 1 ? pies : dos, f == luego[i][k].length - 1 ? 34 : 10, t).cuando(a[i].and(b[k]));
            l.add(f == luego[i][k].length - 1 ? p.negro(0, 12) : p);
        }
        return new Escena(ESPEJO, l);
    }

    @SuppressWarnings("unchecked")
    private static Predicate<Memoria>[] tres(Hermano h) { return new Predicate[] {dice(ESPEJO, h, Paso.CONTAR), dice(ESPEJO, h, Paso.CALLAR), dice(ESPEJO, h, Paso.MENTIR)}; }

    /** Cada uno ve al otro como quedaría, y a quien se lo enseña. */
    private static void visiones(Circulo c, Marcha m, Plato s, List<net.minecraft.world.entity.Entity> suyo) {
        // el de David, en una losa; el de Daniel, de pie
        suyo.add(cosa(c, m, s.p(-11.2, 0, -0.1), Noveno.firme(), 1, 0.45F, 2.2F));
        suyo.add(c.utileria(Compania.vecino(c, Quien.DANIEL, s.p(-11.2, 0.45, 0.8), s.p(-11.2, 0.45, 4), Postura.TUMBADO)).soloPara(m.jugador(CAMPANERO)));
        suyo.add(c.utileria(Compania.vecino(c, Quien.DAVID, s.p(11.3, 0, 0), s.p(0, 0, 0), Postura.EN_VELA)).soloPara(m.jugador(SEPULTURERO)));
        Display asta = Atrezo.alumbrar(cosa(c, m, s.p(11.3, 1.22, 0), Blocks.DARK_OAK_WOOD, 0.07F, 0.07F, 2.4F), 9);
        Quaternionf q = new Quaternionf().rotateY((float) Math.toRadians(-62)).rotateX((float) Math.toRadians(-24));
        Atrezo.mover(asta, q.transform(new Vector3f(-0.035F, -0.035F, -0.4F)), q, new Vector3f(0.07F, 0.07F, 2.4F), 0);
        suyo.add(asta);
        for (int i = 0; i < 2; i++) EscenasSegundo.notario(c, m, DOS[i], s.p(i == 0 ? 9.6 : -9.6, 0.6, 2.5), 0.6);
        for (int l = -1; l <= 1; l += 2) {
            Vec3 p = s.p(9.6 * l, 0.6, 2.5);
            suyo.addAll(c.mundo().getEntitiesOfClass(Vecino.class, new AABB(p, p).inflate(1), v -> v.quien() == Quien.NADIE));
            suyo.addAll(c.mundo().getEntitiesOfClass(Display.class, new AABB(p, p).inflate(1.7)));
        }
    }

    /** El hielo va cerrándose sobre el que está tumbado. */
    private static void escarcha(Circulo c, Marcha m, Plato s, List<net.minecraft.world.entity.Entity> suyo, int cuanto) {
        double[][] donde = {{-0.3, 0.6}, {0.28, 0.2}, {-0.1, -0.35}, {0.3, -0.7}, {-0.34, -0.1}, {0.1, 0.75}, {0, 0.3}, {-0.25, 0.1}, {0.22, -0.3}};
        for (int i = cuanto * 3; i < cuanto * 3 + 3; i++) suyo.add(Atrezo.alumbrar(cosa(c, m, s.p(-11.2 + donde[i][0], 0.62, donde[i][1]), i % 2 == 0 ? Noveno.nieve() : Noveno.firme(), 0.3F, 0.12F + i % 3 * 0.05F, 0.36F), 11));
        sonarle(m, CAMPANERO, SoundEvents.PLAYER_HURT_FREEZE, 0.6F, 0.5F);
    }
}
