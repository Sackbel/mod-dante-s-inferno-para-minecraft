package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.actor;
import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasCuarto.ines;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa la historia. Guion técnico de las escenas del séptimo círculo; los textos, en {@code septimo/textos.txt}. */
final class EscenasSeptimo {
    static final String LEONOR = "septimo.leonor", QUEDARSE = "quedarse", SEGUIR = "seguir", VISPERA = "septimo.vispera", DELANTE = "delante", DETRAS = "detras", JUNTOS = "juntos", BEL = "septimo.bel";

    private EscenasSeptimo() {}

    static void apuntar() {
        Ganchos.escena("septimo.llegada", EscenasSeptimo::llegada);
        Ganchos.escena("septimo.venda", EscenasSeptimo::venda);
        Ganchos.escena(LEONOR, EscenasSeptimo::leonor);
        Ganchos.escena(VISPERA, EscenasSeptimo::vispera);
        Ganchos.escena(BEL, EscenasSeptimo::bel);
        Ganchos.escena("septimo.puesto", EscenasSeptimo::puesto);
        Ganchos.escena("septimo.hoyo", EscenasSeptimo::hoyo);
        Ganchos.escena(CierreSeptimo.ID, c -> new CierreSeptimo(c).escena());
        // «java descansa sala»: si se quedó con ella, ahí sigue sentada mientras se van
        Ganchos.accion("descansa", () -> EscenasSegundo.deUnaVez((c, d) -> {
            if (c.progreso().es(LEONOR, QUEDARSE)) sentada(c, new Plato(c, d.get(0), 0, 0));
        }));
    }

    // --- Ayudas ----------------------------------------------------------------------------------------------

    private static final Predicate<Memoria> CON_ELLA = ines(EscenasTercero.NINA).or(ines(Paso.DESACUERDO)), SIN_ELLA = CON_ELLA.negate();

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }
    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }
    /** Si Daniel le ha contado ya lo de las habas. */
    private static final Predicate<Memoria> SABE = d -> Confesionario.dijo(d, SEPULTURERO), NO_SABE = SABE.negate();

    /** Uno al lado del otro, mirando a +Z. */
    private static void alFrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, -a, 8);
        s.colocar(m, CAMPANERO, a, 0, a, 8);
    }

    private static void enfrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, a, 0);
        s.colocar(m, CAMPANERO, a, 0, -a, 0);
    }

    // --- 1. ¿Quién va ganando? ----------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "ribera", 0, -14), rio = new Plato(c, "vado", 0, 0);
        Plano lejos = s.entre(0.6, 2.2, -5.4, 0, 2.4, 8, 0.3, 4.6, -6.6, 0, 3, 30), dos = s.entre(0.5, 2, 4.4, 0, 1.3, 0, 0.2, 1.9, 3.7, 0, 1.3, 0), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0),
                corriente = rio.entre(-5, 3.4, -12, 2, -0.6, 0, -3.4, 2.4, -10, 2, -0.4, -1), aEl = rio.entre(0.8, 0.9, -6.4, 2, 0, -2.4, 1, 0.7, -5.8, 2, 0, -2.4);
        return Escena.de("septimo.llegada",
                negro(44).alEmpezar(m -> {
                    alFrente(m, s, 1.2);
                    sonarles(m, SoundEvents.BELL_RESONATE, 1, 0.5F);
                    actor(c, m, Registros.MESNADERO.get(), rio.p(2, -1.35, -2.4), 180);
                    for (int i = 0; i < 4; i++) c.utileria(Gentio.figura(c, Registros.BATALLADOR.get().de(Direction.NORTH, i == 2 ? 1 : 0), rio.p(-7 + i * 4.6, -1.4 - i % 2 * 0.25, 2.5 + i % 3 * 1.8), 1, 1));
                }).al(24, m -> sonarles(m, SoundEvents.LAVA_AMBIENT, 1.4F, 0.6F)),
                Paso.toma(76).negro(30, 0).con(Vista.de(lejos)),
                toma(aDaniel, 8, "sangre.1.daniel"),
                toma(aDavid, 8, "sangre.2.david"),
                toma(aDaniel, 6, "sangre.3.daniel"),
                toma(aDavid, 14, "sangre.4.david"),
                toma(corriente, 10, "sangre.5.urraca").alEmpezar(m -> sonarles(m, SoundEvents.LAVA_POP, 1.4F, 0.6F)),
                toma(corriente, 10, "sangre.6.urraca"),
                toma(aEl, 6, "sangre.7.caido"),
                toma(dos, 6, "sangre.8.david"),
                toma(aEl, 8, "sangre.9.caido"),
                toma(dos, 6, "sangre.10.daniel"),
                toma(aEl, 18, "sangre.11.caido"),
                toma(dos, 8, "sangre.12.ines").cuando(CON_ELLA),
                toma(dos, 8, "sangre.13.daniel").cuando(SIN_ELLA),
                toma(aDavid, 18, "sangre.14.david"),
                toma(aDavid, 8, "sangre.15.david").cuando(NO_SABE),
                toma(aDaniel, 8, "sangre.16.daniel").cuando(NO_SABE),
                toma(aDavid, 8, "sangre.17.david").cuando(NO_SABE),
                toma(aDaniel, 30, "sangre.18.daniel").cuando(NO_SABE).negro(0, 12),
                toma(aDavid, 8, "sangre.19.david").cuando(SABE),
                toma(aDaniel, 8, "sangre.20.daniel").cuando(SABE),
                toma(aDavid, 10, "sangre.21.david").cuando(SABE).alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDaniel, 30, "sangre.22.daniel").cuando(SABE).negro(0, 12));
    }

    // --- 2. Alguien pregunta ---------------------------------------------------------------------------------------

    private static Escena venda(Circulo c) {
        // él es el árbol viejo: la cara, a la altura de los ojos y un poco más
        Plato s = new Plato(c, "espesura", -1, 0);
        Predicate<Memoria> bien = fue(Ramas.DECISION, "respetadas"), mal = fue(Ramas.DECISION, "cortadas");
        Plano todos = s.entre(-5.4, 2.6, -4.2, 0.4, 2.4, 4, -4.6, 2.4, -3.4, 0.4, 2.4, 4), aEl = s.entre(-2.8, 2.2, -0.4, 0.6, 3.7, 4.6, -2.4, 2.3, 0.3, 0.6, 3.8, 4.6), aDaniel = s.fijo(0.3, 1.6, 2.1, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, 2.1, 1.1, 1.6, 0), dos = s.entre(0.3, 2, 4, 0, 1.3, 0, 0.1, 1.9, 3.4, 0, 1.3, 0);
        return Escena.de("septimo.venda",
                Paso.toma(40).negro(12, 0).con(Vista.de(todos)).alEmpezar(m -> {
                    alFrente(m, s, 1.1);
                    cruje(m, 0.5F);
                }),
                toma(aEl, 12, "venda.1.arbol").cuando(bien),
                toma(aEl, 10, "venda.2.arbol").cuando(mal),
                toma(aDaniel, 12, "venda.3.daniel").cuando(mal).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.INCLINARSE)),
                toma(aEl, 8, "venda.4.arbol").alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    cruje(m, 0.6F);
                }),
                toma(aDaniel, 8, "venda.5.daniel"),
                toma(aEl, 14, "venda.6.arbol"),
                toma(aDavid, 6, "venda.7.david"),
                toma(todos, 14, "venda.8.arbol").alEmpezar(m -> cruje(m, 0.5F)),
                toma(aDavid, 8, "venda.9.david"),
                toma(aEl, 26, "venda.10.arbol"),
                toma(aDavid, 10, "venda.11.david").alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDaniel, 20, "venda.12.daniel"),
                toma(dos, 10, "venda.13.daniel"),
                toma(dos, 24, "venda.14.urraca").negro(0, 12).alEmpezar(m -> alFrente(m, s, 1.1)));
    }

    private static void cruje(Marcha m, float tono) {
        sonarles(m, SoundEvents.MANGROVE_ROOTS_STEP, 1.6F, tono);
        sonarles(m, SoundEvents.WOOD_BREAK, 0.6F, tono);
    }

    // --- 3. Lo que no pide -----------------------------------------------------------------------------------------------

    /** Al pie del árbol, de cara a la vereda. */
    private static Vecino sentada(Circulo c, Plato s) { return c.utileria(Compania.vecino(c, Quien.URRACA, s.p(-0.9, 0, 3.7), s.p(-2.5, 0, 0), Postura.SENTADO)); }

    private static void tiembla(Marcha m, float fuerza) {
        Vec3 p = m.jugador(SEPULTURERO).position().add(0, 0.9, 0);
        for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL_FIRE_FLAME, p, Math.round(14 * fuerza), 0.35, 0.3, 0.02);
        sonarles(m, SoundEvents.CANDLE_EXTINGUISH, fuerza, 0.6F);
    }

    static void animas(Marcha m, Vec3 p, float tono) {
        for (double h = 0.3; h < 1.9; h += 0.4) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, p.add(0, h, 0), 0.8F);
        sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.4F, tono);
    }

    private static Escena leonor(Circulo c) {
        // el árbol, en (0, 5); ella, entre el árbol y los hermanos
        Plato s = new Plato(c, "apartado", 0, 0);
        Vec3 ella = s.p(-0.4, 0, 2.3), arbol = s.p(0, 0, 5);
        Plano todos = s.entre(5, 2.6, -4.4, 0, 2, 3, 4.2, 2.4, -3.6, 0, 2, 3), alArbol = s.entre(2.9, 1.8, 1, 0.2, 3, 5, 2.7, 1.9, 1.5, 0.2, 3.4, 5), aElla = s.fijo(1.1, 1.65, 4.1, -0.4, 1.3, 2.3), aDaniel = s.fijo(0.1, 1.6, 1.5, -1.6, 1.45, -0.5), aDavid = s.fijo(-0.1, 1.7, 1.5, 1.6, 1.6, -0.5),
                lapida = s.entre(3.3, 2.5, 13.2, 5.3, 0.6, 15, 3.6, 2.1, 13.4, 5.2, 0.6, 15), juntas = s.entre(3.6, 2, 0.4, 0, 1.6, 4, 3, 1.8, 0.9, 0, 1.6, 4), alPie = s.entre(-3.8, 1.8, 0.6, -0.3, 1.5, 4.2, -4.8, 2.6, -1.6, 0, 2.4, 4.4);
        Predicate<Memoria> queda = fue(LEONOR, QUEDARSE), sigue = fue(LEONOR, SEGUIR), medias = fue(LEONOR, Paso.DESACUERDO);
        Vecino[] v = new Vecino[1];
        return Escena.de(LEONOR,
                toma(todos, 14, "leonor.1.urraca").negro(16, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.6, -0.5, 0, 5);
                    s.colocar(m, CAMPANERO, 1.6, -0.5, 0, 5);
                    tiembla(m, 1);
                }),
                toma(aDaniel, 12, "leonor.2.daniel"),
                Paso.toma(46).con(Vista.de(todos)).al(6, m -> tiembla(m, 1.4F)).al(14, m -> {
                    v[0] = c.utileria(Compania.vecino(c, Quien.URRACA, ella, arbol, Postura.DE_PIE));
                    animas(m, ella, 0.8F);
                }),
                toma(alArbol, 26, "leonor.3.urraca"),
                toma(alArbol, 20, "leonor.4.leonor").alEmpezar(m -> hojas(m, s)),
                toma(aElla, 10, "leonor.5.urraca"),
                toma(aElla, 20, "leonor.6.urraca"),
                toma(alArbol, 12, "leonor.7.leonor").alEmpezar(m -> hojas(m, s)),
                toma(aElla, 26, "leonor.8.urraca"),
                toma(aDaniel, 18, "leonor.9.daniel").alEmpezar(m -> v[0].encarar(m.jugador(SEPULTURERO).position())),
                toma(lapida, 10, "leonor.10.daniel"),
                toma(lapida, 16, "leonor.11.daniel"),
                toma(aDavid, 8, "leonor.12.david").alEmpezar(m -> s.colocar(m, CAMPANERO, 1.6, -0.5, -1.6, -0.5)),
                toma(aDaniel, 14, "leonor.13.daniel"),
                Paso.toma(50).con(Vista.de(todos)).al(10, m -> tiembla(m, 1)),
                toma(alArbol, 14, "leonor.14.leonor").alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 1.6, -0.5, 0, 5);
                    v[0].encarar(arbol);
                    hojas(m, s);
                }),
                toma(aElla, 16, "leonor.15.urraca"),
                toma(juntas, 10, "leonor.16.leonor"),
                toma(juntas, 26, "leonor.17.urraca"),
                toma(aElla, 14, "leonor.18.urraca").alEmpezar(m -> v[0].encarar(s.p(0, 0, -0.5))),
                Paso.acuerdo(LEONOR, texto(LEONOR), new Opcion(QUEDARSE, texto(LEONOR + "." + QUEDARSE)), new Opcion(SEGUIR, texto(LEONOR + "." + SEGUIR))).con(Vista.de(aElla)),

                // se queda
                toma(aDavid, 10, "leonor.19.david").cuando(queda),
                toma(aElla, 8, "leonor.20.urraca").cuando(queda),
                toma(aDaniel, 14, "leonor.21.daniel").cuando(queda),
                toma(aElla, 20, "leonor.22.urraca").cuando(queda),
                Paso.toma(56).con(Vista.de(juntas)).cuando(queda).alEmpezar(m -> v[0].andar(0.07, s.p(-0.9, 0, 3.6))),
                toma(alPie, 10, "leonor.23.leonor").cuando(queda).alEmpezar(m -> {
                    v[0].discard();
                    v[0] = sentada(c, s);
                    hojas(m, s);
                }),
                toma(alPie, 40, "leonor.24.urraca").cuando(queda),
                toma(aDaniel, 34, "leonor.25.nadie").cuando(queda).negro(0, 16).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.INCLINARSE)),

                // sigue con ellos
                toma(aDaniel, 10, "leonor.26.daniel").cuando(sigue),
                toma(aElla, 20, "leonor.27.urraca").cuando(sigue),
                toma(alArbol, 12, "leonor.28.leonor").cuando(sigue).alEmpezar(m -> {
                    v[0].encarar(arbol);
                    hojas(m, s);
                }),
                toma(juntas, 10, "leonor.29.urraca").cuando(sigue),
                toma(alArbol, 18, "leonor.30.leonor").cuando(sigue),
                toma(aElla, 16, "leonor.31.urraca").cuando(sigue).alEmpezar(m -> v[0].encarar(s.p(-1.6, 0, -0.5))),
                Paso.toma(50).con(Vista.de(todos)).cuando(sigue).negro(0, 14).al(8, m -> seMete(m, v)),

                // cada uno una cosa: decide sola
                toma(aElla, 14, "leonor.32.urraca").cuando(medias),
                toma(alArbol, 14, "leonor.33.leonor").cuando(medias).alEmpezar(m -> {
                    v[0].encarar(arbol);
                    hojas(m, s);
                }),
                toma(aElla, 14, "leonor.34.urraca").cuando(medias).alEmpezar(m -> v[0].encarar(s.p(-1.6, 0, -0.5))),
                Paso.toma(44).con(Vista.de(todos)).cuando(medias).al(8, m -> seMete(m, v)),
                toma(aDaniel, 24, "leonor.35.daniel").cuando(medias),
                toma(aDaniel, 24, "leonor.36.nadie").cuando(medias).negro(0, 14));
    }

    private static void seMete(Marcha m, Vecino[] v) {
        animas(m, v[0].position(), 0.7F);
        v[0].discard();
        tiembla(m, 1);
    }

    private static void hojas(Marcha m, Plato s) {
        for (Hermano h : DOS) motas(m, h, ParticleTypes.CHERRY_LEAVES, s.p(0, 5.5, 4), 18, 2.2, 0.8, 0);
        sonarles(m, SoundEvents.CHERRY_LEAVES_STEP, 1.2F, 0.7F);
    }

    // --- 4. Antes del cuerno -------------------------------------------------------------------------------------------------

    private static Escena vispera(Circulo c) {
        Plato s = new Plato(c, "loma", 0, -9);
        Plano campo = s.entre(1, 4, 5.4, 0, 1.6, -4, 0.6, 5, 6.4, 0, 0, -30), dos = s.entre(0.4, 2, 4.2, 0, 1.4, 0, 0.2, 1.9, 3.5, 0, 1.4, 0), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.6, 0), cuerno = s.entre(-1.4, 1.8, -3, 2.6, 5, 12, -1, 1.8, -2.4, 2.8, 5.4, 12);
        String v = Confesionario.VERDAD;
        Predicate<Memoria> los2 = fue(v, "dos"), elPequeno = fue(v, "daniel"), elMayor = fue(v, "david"), ninguno = los2.or(elPequeno).or(elMayor).negate();
        Predicate<Memoria> a = dice(VISPERA, SEPULTURERO, DELANTE), b = dice(VISPERA, CAMPANERO, DELANTE), ta = dice(VISPERA, SEPULTURERO, DETRAS), tb = dice(VISPERA, CAMPANERO, DETRAS), juntos = dice(VISPERA, SEPULTURERO, JUNTOS).and(dice(VISPERA, CAMPANERO, JUNTOS));
        Predicate<Memoria> chocan = a.and(b), ceden = ta.and(tb), va = a.and(tb), vb = b.and(ta), cruzado = chocan.or(ceden).or(va).or(vb).or(juntos).negate();
        return Escena.de(VISPERA,
                Paso.toma(70).negro(14, 0).con(Vista.de(campo)).alEmpezar(m -> {
                    // de espaldas a lo que viene, mirando de dónde vienen
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, -8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, -8);
                    sonarles(m, SoundEvents.BELL_RESONATE, 0.8F, 0.5F);
                }),
                toma(campo, 10, "vispera.1.daniel"),
                toma(dos, 12, "vispera.2.david").alEmpezar(m -> alFrente(m, s, 1.2)),
                toma(aDaniel, 8, "vispera.3.daniel"),
                toma(aDavid, 22, "vispera.4.david"),

                toma(aDaniel, 10, "vispera.5.daniel").cuando(los2),
                toma(aDavid, 14, "vispera.6.david").cuando(los2),
                toma(aDavid, 10, "vispera.7.david").cuando(los2).alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDaniel, 24, "vispera.8.daniel").cuando(los2),

                toma(aDavid, 10, "vispera.9.david").cuando(elPequeno),
                toma(aDaniel, 14, "vispera.10.daniel").cuando(elPequeno),
                toma(aDavid, 14, "vispera.11.david").cuando(elPequeno).alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDaniel, 8, "vispera.12.daniel").cuando(elPequeno),
                toma(aDavid, 24, "vispera.13.david").cuando(elPequeno),

                toma(aDaniel, 10, "vispera.14.daniel").cuando(elMayor.or(ninguno)),
                toma(aDavid, 14, "vispera.15.david").cuando(elMayor.or(ninguno)),
                toma(aDaniel, 12, "vispera.16.daniel").cuando(elMayor).alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDavid, 6, "vispera.17.david").cuando(elMayor),
                toma(aDaniel, 24, "vispera.18.daniel").cuando(elMayor),
                toma(dos, 24, "vispera.19.nadie").cuando(ninguno),

                toma(cuerno, 12, "vispera.20.david").alEmpezar(m -> alFrente(m, s, 1.2)),
                Paso.secreto(VISPERA, JUNTOS, texto(VISPERA), new Opcion(DELANTE, texto(VISPERA + "." + DELANTE)), new Opcion(DETRAS, texto(VISPERA + "." + DETRAS)), new Opcion(JUNTOS, texto(VISPERA + "." + JUNTOS)))
                        .pesa(d -> juntos.or(va).or(vb).test(d) ? 3 : -4).con(Vista.de(dos)).alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDaniel, 1, "vispera.21.daniel").cuando(chocan),
                toma(aDavid, 12, "vispera.22.david").cuando(chocan),
                toma(dos, 24, "vispera.23.daniel").cuando(chocan),
                toma(aDavid, 6, "vispera.24.david").cuando(ceden),
                toma(aDaniel, 10, "vispera.25.daniel").cuando(ceden),
                toma(dos, 24, "vispera.26.david").cuando(ceden),
                toma(aDavid, 8, "vispera.27.david").cuando(juntos),
                toma(aDaniel, 26, "vispera.28.daniel").cuando(juntos),
                toma(aDaniel, 8, "vispera.29.daniel").cuando(va),
                toma(aDavid, 26, "vispera.30.david").cuando(va),
                toma(aDavid, 8, "vispera.31.david").cuando(vb),
                toma(aDaniel, 26, "vispera.32.daniel").cuando(vb),
                toma(aDaniel, 8, "vispera.33.daniel").cuando(cruzado),
                toma(aDavid, 24, "vispera.34.david").cuando(cruzado),
                Paso.toma(24).negro(0, 10).con(Vista.de(dos)).alEmpezar(m -> alFrente(m, s, 1.2)));
    }

    // --- 5. Media palabra --------------------------------------------------------------------------------------------------------

    private static Escena bel(Circulo c) {
        Plato s = new Plato(c, "tropel", 0, 28);
        // en la de David, los que huyen se han parado a media zancada; Daniel mira para el otro lado
        Plano parados = s.entre(0.9, 2, 3.4, 0.2, 1.4, -4, 0.7, 1.9, 2.6, 0.2, 1.4, -4), aEl = s.entre(2.7, 1.75, -1.5, 0.9, 1.65, 0, 2.3, 1.75, -1.2, 0.9, 1.65, 0), cielo = s.entre(0.2, 1.4, 3, 0.4, 3, -3, 0.2, 1.2, 3.4, 0.4, 9, -8),
                espalda = s.entre(-3, 1.9, -3.4, 0.9, 1.4, 0.4, -2.4, 1.8, -2.6, 0.9, 1.4, 0.4), cara = s.fijo(1.4, 1.7, -2.4, 0.4, 1.55, 0), dos = s.entre(0.3, 2.1, 4.2, 0, 1.4, 0, 0.1, 2, 3.4, 0, 1.4, 0), aDaniel = s.fijo(0, 1.65, 1.7, -1.1, 1.45, 0), aDavid = s.fijo(0, 1.75, 1.7, 1.1, 1.6, 0);
        Predicate<Memoria> cuenta = dice(BEL, CAMPANERO, Paso.CONTAR), calla = dice(BEL, CAMPANERO, Paso.CALLAR), miente = dice(BEL, CAMPANERO, Paso.MENTIR);
        Predicate<Memoria> juntan = cuenta.and(dice(EscenasSexto.LUZ, SEPULTURERO, Paso.CONTAR)), sola = cuenta.and(dice(EscenasSexto.LUZ, SEPULTURERO, Paso.CONTAR).negate());
        Predicate<Memoria> conUrraca = juntan.and(fue(LEONOR, SEGUIR)), conInes = juntan.and(fue(LEONOR, SEGUIR).negate()).and(CON_ELLA), solos = juntan.and(fue(LEONOR, SEGUIR).negate()).and(SIN_ELLA);
        List<net.minecraft.world.entity.Display> quietos = new ArrayList<>();
        List<Opcion> que = new ArrayList<>();
        for (String q : List.of(Paso.CONTAR, Paso.CALLAR, Paso.MENTIR)) que.add(new Opcion(q, texto(BEL + "." + q)));
        int t1 = Math.max(Lectura.ticks("sordo.1.nadie", "sordo.2.nadie"), Lectura.ticks("llama.1.daniel", "llama.2.daniel")) + 18, t2 = 90, t3 = Math.max(Lectura.ticks("sordo.3.nadie", "sordo.4.david"), Lectura.ticks("llama.4.daniel")) + 18;
        return Escena.de(BEL,
                Paso.toma(t1).negro(10, 0).con(en(Vista.de(espalda), 8, "llama.1.daniel", "llama.2.daniel"), en(Vista.de(parados), 8, "sordo.1.nadie", "sordo.2.nadie")).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0.4, 0.9, 0);
                    s.colocar(m, CAMPANERO, 0.9, 0, 0.9, -8);
                    double[][] sitios = {{-2.6, -4.4}, {2.8, -3.6}, {0.2, -6.6}, {-4.8, -7}, {4.6, -7.4}, {-1.8, -9.6}, {2.6, -10.4}, {6.6, -4.6}};
                    for (int i = 0; i < sitios.length; i++) quietos.add(c.utileria(Gentio.figura(c, Registros.BATALLADOR.get().de(Direction.NORTH, i == 4 ? 1 : 0), s.p(sitios[i][0], i % 2 * 0.16, sitios[i][1]), 1, 1)));
                    sonarle(m, CAMPANERO, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.5F);
                }),
                Paso.toma(t2).con(en(Vista.de(cara), 14, "llama.3.nadie"), Vista.de(cielo).titulo(texto("septimo.sordo.bel"))).al(4, m -> {
                    sonarle(m, CAMPANERO, SoundEvents.BELL_BLOCK, 2, 0.5F);
                    sonarle(m, CAMPANERO, SoundEvents.BELL_RESONATE, 2, 0.5F);
                }).al(46, m -> sonarle(m, CAMPANERO, SoundEvents.BELL_RESONATE, 1.4F, 0.5F)),
                Paso.toma(t3).negro(0, 10).con(en(Vista.de(espalda), t3 - Lectura.ticks("llama.4.daniel") - 12, "llama.4.daniel"), en(Vista.de(aEl), 8, "sordo.3.nadie", "sordo.4.david")),
                toma(dos, 8, "bel.1.daniel").negro(10, 0).alEmpezar(m -> {
                    quietos.forEach(net.minecraft.world.entity.Display::discard);
                    enfrente(m, s, 1.1);
                }),
                toma(aDavid, 8, "bel.2.david"),
                toma(aDaniel, 16, "bel.3.daniel"),
                Paso.contar(BEL, Map.of(CAMPANERO, new Duda(texto(BEL), que))).con(Vista.de(dos)),
                toma(aDavid, 10, "bel.4.david").cuando(cuenta),
                toma(aDaniel, 8, "bel.5.daniel").cuando(cuenta),
                toma(aDavid, 18, "bel.6.david").cuando(cuenta),
                toma(dos, 1, "bel.7.urraca").cuando(conUrraca),
                toma(dos, 14, "bel.8.nadie").cuando(conUrraca).alEmpezar(m -> tiembla(m, 1.4F)),
                toma(dos, 14, "bel.9.urraca").cuando(conUrraca),
                toma(dos, 14, "bel.10.ines").cuando(conInes),
                toma(dos, 20, "bel.11.ines").cuando(conInes).alEmpezar(m -> tiembla(m, 1.4F)),
                toma(aDaniel, 1, "bel.12.daniel").cuando(solos),
                toma(dos, 10, "bel.13.nadie").cuando(solos).alEmpezar(m -> tiembla(m, 1.6F)),
                toma(aDavid, 20, "bel.14.david").cuando(solos),
                toma(aDaniel, 12, "bel.15.daniel").cuando(sola),
                toma(aDavid, 14, "bel.16.david").cuando(sola),
                toma(aDaniel, 20, "bel.17.daniel").cuando(sola),
                toma(aDavid, 8, "bel.18.david").cuando(calla),
                toma(aDaniel, 24, "bel.19.daniel").cuando(calla),
                toma(aDavid, 8, "bel.20.david").cuando(miente),
                toma(aDaniel, 8, "bel.21.daniel").cuando(miente),
                toma(aDavid, 20, "bel.22.david").cuando(miente),
                Paso.toma(24).negro(0, 10).con(Vista.de(dos)).alEmpezar(m -> alFrente(m, s, 1.1)));
    }

    // --- 6. Un hueco de su tamaño --------------------------------------------------------------------------------------------------

    private static Escena puesto(Circulo c) {
        Plato s = new Plato(c, "fila", 0, 0);
        Plano fila = s.entre(-5, 2.4, -1.4, 1, 1.4, 6, -3.6, 2.2, -0.6, 1, 1.4, 6), aDavid = s.entre(-0.5, 1.7, 3.2, 0, 1.55, 6, -0.3, 1.7, 3.8, 0, 1.55, 6), aEl = s.fijo(-0.2, 1.7, 3.9, 1.1, 1.5, 6), aDaniel = s.fijo(-0.6, 1.65, 4.2, 1.4, 1.45, 2.2), dos = s.entre(-3.4, 2, 1.6, 0.6, 1.4, 4.6, -3, 1.9, 2, 0.6, 1.4, 4.6);
        return Escena.de("septimo.puesto",
                Paso.toma(56).negro(12, 0).con(Vista.de(fila)).alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 0, 6, 0, -4);
                    s.colocar(m, SEPULTURERO, 1.4, 2.2, 0, 6);
                }).al(20, m -> sonarles(m, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.6F)),
                toma(aEl, 10, "puesto.1.caido"),
                toma(aDavid, 14, "puesto.2.caido"),
                toma(aDavid, 8, "puesto.3.david"),
                toma(aEl, 14, "puesto.4.caido"),
                toma(fila, 12, "puesto.5.caido").alEmpezar(m -> sonarles(m, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.6F)),
                toma(aDavid, 14, "puesto.6.david").cuando(SABE),
                toma(aEl, 18, "puesto.7.caido").cuando(SABE),
                toma(aDavid, 8, "puesto.8.david").cuando(NO_SABE),
                toma(aEl, 22, "puesto.9.caido").cuando(NO_SABE),
                toma(aDaniel, 6, "puesto.10.daniel"),
                toma(aEl, 14, "puesto.11.caido"),
                toma(aDaniel, 8, "puesto.12.daniel"),
                toma(dos, 20, "puesto.13.david").negro(0, 10));
    }

    // --- 7. Uno por enterrar ------------------------------------------------------------------------------------------------------------

    private static Escena hoyo(Circulo c) {
        // el ataúd quedó en (0, 4)
        Plato s = new Plato(c, "yermo", 7, 6);
        Plano todos = s.entre(3.6, 2.8, -3.6, 0, 0.9, 2.6, 2.9, 2.5, -2.8, 0, 0.9, 2.6), aDaniel = s.fijo(0.3, 1.6, 3, -1.1, 1.45, 0.8), aDavid = s.fijo(-0.3, 1.7, 3, 1.1, 1.6, 0.8), tabla = s.entre(0.5, 2, 1.2, 0, 0.7, 4.4, 0.3, 1.8, 1.7, 0, 0.7, 4.4), verja = s.entre(0.4, 2.4, -3.4, -4, 1.8, 14, 0.2, 2.3, -2.6, -5, 1.8, 18);
        Predicate<Memoria> saben = fue(Confesionario.VERDAD, "dos");
        Paso suena = Paso.toma(76).con(Vista.de(verja)), toques = toma(s.entre(1.9, 2.3, 6.6, 0.2, 1, 2.6, 1.7, 2.1, 6.2, 0.2, 1, 2.6), 22, "hoyo.10.nadie").alEmpezar(m -> {
            m.representar(SEPULTURERO, Movimiento.NINGUNO);
            s.colocar(m, CAMPANERO, 0.8, 2, 0, 4);
            m.representar(CAMPANERO, Movimiento.INCLINARSE);
        });
        for (int i = 0; i < 3; i++) toques.al(12 + i * 18, m -> sonarles(m, SoundEvents.WOOD_HIT, 1.8F, 0.6F));
        EscenasCuarto.silba(suena, 10, EscenasCuarto.BAJA);
        return Escena.de("septimo.hoyo",
                toma(todos, 10, "hoyo.1.daniel").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0.8, 0, 4);
                    s.colocar(m, CAMPANERO, 1.1, 0.8, 0, 4);
                    cosa(c, m, s.p(0, 0, 5.4), net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS, 0.14F, 1.2F, 0.1F);
                    cosa(c, m, s.p(0, 0.75, 5.34), net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD, 1, 0.45F, 0.1F);
                }),
                toma(aDavid, 8, "hoyo.2.david"),
                toma(aDaniel, 14, "hoyo.3.daniel"),
                toma(aDavid, 10, "hoyo.4.david"),
                toma(aDaniel, 14, "hoyo.5.daniel").cuando(saben),
                toma(aDaniel, 14, "hoyo.6.daniel").cuando(saben.negate()),
                toma(tabla, 16, "hoyo.7.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -0.8, 2, 0, 4);
                    m.representar(SEPULTURERO, Movimiento.SUJETAR);
                    sonarles(m, SoundEvents.AXE_STRIP, 0.8F, 0.8F);
                }),
                toma(aDavid, 8, "hoyo.8.david").alEmpezar(m -> {
                    m.representar(SEPULTURERO, Movimiento.NINGUNO);
                    s.colocar(m, SEPULTURERO, -1.1, 0.8, 1.1, 0.8);
                }),
                toma(aDaniel, 8, "hoyo.9.daniel"),
                toques,
                suena.alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    s.colocar(m, SEPULTURERO, -1.1, 0.8, -5, 18);
                    s.colocar(m, CAMPANERO, 1.1, 0.8, -5, 18);
                }),
                toma(aDavid, 10, "hoyo.11.david"),
                toma(verja, 14, "hoyo.12.ines").cuando(ines(EscenasTercero.NINA)),
                toma(verja, 14, "hoyo.13.ines").cuando(ines(Paso.DESACUERDO)),
                toma(aDaniel, 10, "hoyo.14.daniel"),
                toma(aDavid, 22, "hoyo.15.david"),
                toma(todos, 26, "hoyo.16.david").negro(0, 14));
    }
}
