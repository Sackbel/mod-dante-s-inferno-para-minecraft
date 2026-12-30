package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.actor;
import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasCuarto.ines;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.ticks;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Comico;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Impostor;
import com.nueveabismos.entidad.Madre;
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
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del octavo círculo; los textos, en {@code octavo/textos.txt}. */
final class EscenasOctavo {
    /** Lo que cada uno le dice al que cree su hermano, y lo que hace cuando le cede el paso. */
    static final String SECRETO = "octavo.secreto", FALSO = "octavo.falso", PASAR = "pasar", CEDER = "ceder", PRUEBA = "prueba", CENA = JefesOctavo.Cena.CENA, LEVANTARSE = "levantarse";
    private static final String[] ACTOS = {"acto_uno", "acto_dos", "acto_tres", "acto_fin"};
    private static final float PUNALADA = 5;

    private EscenasOctavo() {}

    static void apuntar() {
        EscenasEstreno.apuntar();
        Ganchos.escena(CierreOctavo.ID, c -> new CierreOctavo(c).escena());
        Ganchos.escena("octavo.vecinos", EscenasOctavo::vecinos);
        Ganchos.escena("octavo.comedia", EscenasOctavo::comedia);
        Ganchos.escena(FALSO, EscenasOctavo::falso);
        Ganchos.escena("octavo.reencuentro", EscenasOctavo::reencuentro);
        Ganchos.escena(CENA, EscenasOctavo::cena);
        Ganchos.escena("octavo.cartel", EscenasOctavo::cartel);
    }

    /** Si Daniel sabe ya que se murió: porque David se lo contó en el confesionario o porque lo oyó tras el espejo. Lo mira la entrada del jefe. */
    static boolean sabeQueMurio(Memoria p) { return Confesionario.dijo(p, CAMPANERO) || p.es(SECRETO, CAMPANERO, Paso.CONTAR); }

    // --- Ayudas ----------------------------------------------------------------------------------------------

    static final Predicate<Memoria> SIGUE = fue(EscenasSeptimo.LEONOR, EscenasSeptimo.SEGUIR), CALLADA = fue(EscenasSeptimo.LEONOR, Paso.DESACUERDO), SE_QUEDO = SIGUE.or(CALLADA).negate();
    /** Lo que ya se había contado antes de llegar aquí. */
    private static final Predicate<Memoria> SABIA = d -> Confesionario.dijo(d, CAMPANERO), NO_SABIA = SABIA.negate();

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }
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

    private static Display muneco(Circulo c, Vec3 p, Direction d, int cual) { return Atrezo.alumbrar(c.utileria(Gentio.figura(c, Registros.COMEDIANTE.get().de(d, cual), p, 1.05F, 2)), 11); }

    // --- 1. Los que faltan en el pueblo ----------------------------------------------------------------------

    /** El de Daniel, tumbado en su caja, o ya de pie junto al otro. */
    private static void enLaCaja(Display d) { Atrezo.mover(d, new Vector3f(-0.525F, 0.95F, -1.05F), new Quaternionf().rotateX((float) Math.PI / 2), new Vector3f(1.05F), 0); }

    private static Escena vecinos(Circulo c) {
        // la caja, atravesada en (0, 3); los demás, detrás
        Plato s = new Plato(c, "almacen", 0, 10);
        Plano todos = s.entre(3.6, 2.8, -3.4, 0, 1.2, 3, 2.8, 2.5, -2.6, 0, 1.2, 3), fila = s.entre(-1.2, 2.5, 0.8, -1.8, 1.3, 5, 1.2, 2.3, 1.2, 1.4, 1.3, 5), elSuyo = s.entre(1.4, 1.8, 1.9, 2.8, 1.3, 4.4, 1.6, 1.8, 2.2, 2.8, 1.4, 4.4), caja = s.entre(-1.5, 2.9, 1.2, -1.1, 0.5, 3.1, -1.4, 2.5, 1.5, -1.1, 0.5, 3.1),
                aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.6, 0), dePie = s.entre(1.9, 1.9, 0.9, 2, 1.3, 4.4, 1.9, 2, 0.1, 2, 1.3, 4.4);
        Display[] suyo = new Display[1], tapa = new Display[1];
        return Escena.de("octavo.vecinos",
                Paso.toma(56).negro(14, 0).con(Vista.de(todos)).alEmpezar(m -> {
                    alFrente(m, s, 1.2);
                    muneco(c, s.p(-3.4, 0, 5.2), Direction.NORTH, 2);
                    muneco(c, s.p(-2, 0, 5.6), Direction.NORTH, 3);
                    muneco(c, s.p(2.8, 0, 4.4), Direction.NORTH, 1);
                    muneco(c, s.p(4.4, 0, 5.4), Direction.NORTH, 3);
                    for (int l = -1; l <= 1; l += 2) cosa(c, m, s.p(-1.1 + l * 0.68, 0, 3), Blocks.SPRUCE_PLANKS, 0.12F, 0.6F, 2.5F);
                    for (int l = -1; l <= 1; l += 2) cosa(c, m, s.p(-1.1, 0, 3 + l * 1.2), Blocks.STRIPPED_SPRUCE_WOOD, 1.24F, 0.58F, 0.12F);
                    cosa(c, m, s.p(-1.1, 0, 3), Blocks.HAY_BLOCK, 1.24F, 0.14F, 2.3F);
                    tapa[0] = cosa(c, m, s.p(-2.4, 0, 3), Blocks.SPRUCE_PLANKS, 0.14F, 1.3F, 2.5F);
                    enLaCaja(suyo[0] = muneco(c, s.p(-1.1, 0, 3), Direction.NORTH, 0));
                }),
                toma(fila, 10, "madera.1.daniel"),
                toma(aDavid, 8, "madera.2.david"),
                toma(fila, 12, "madera.3.daniel"),
                toma(aDavid, 16, "madera.4.david"),
                toma(fila, 14, "madera.5.urraca").cuando(SIGUE),
                toma(elSuyo, 10, "madera.6.daniel"),
                toma(aDavid, 8, "madera.7.david"),
                toma(elSuyo, 14, "madera.8.daniel"),
                toma(aDavid, 6, "madera.9.david"),
                toma(caja, 20, "madera.10.daniel"),
                toma(caja, 24, "madera.11.daniel"),
                // si ya lo sabe, lo levantan
                toma(aDaniel, 14, "madera.12.daniel").cuando(SABIA),
                toma(aDavid, 8, "madera.13.david").cuando(SABIA),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(todos)).cuando(SABIA),
                Paso.toma(60).con(Vista.de(dePie)).cuando(SABIA).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 0.2, 3.9, 1.4, 4.4);
                    s.colocar(m, CAMPANERO, 4, 3.6, 1.4, 4.4);
                    los(m, Movimiento.SUJETAR);
                    suyo[0].discard();
                    suyo[0] = muneco(c, s.p(1.4, 0, 4.4), Direction.NORTH, 0);
                    sonarles(m, SoundEvents.WOOD_PLACE, 1.6F, 0.6F);
                }),
                toma(dePie, 28, "madera.14.daniel").cuando(SABIA).negro(0, 12),
                // si no, David cierra la caja
                toma(aDavid, 8, "madera.15.david").cuando(NO_SABIA),
                toma(caja, 14, "madera.16.daniel").cuando(NO_SABIA),
                Paso.toma(54).con(Vista.de(todos)).cuando(NO_SABIA).alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 0.4, 2.4, -1.1, 3);
                    m.representar(CAMPANERO, Movimiento.SUJETAR);
                }).al(16, m -> {
                    if (tapa[0] != null) tapa[0].discard();
                    cosa(c, m, s.p(-1.1, 0.6, 3), Blocks.SPRUCE_PLANKS, 1.5F, 0.14F, 2.56F);
                    sonarles(m, SoundEvents.CHEST_CLOSE, 1.8F, 0.6F);
                }),
                toma(todos, 28, "madera.17.david").cuando(NO_SABIA).negro(0, 12));
    }

    // --- 2. Hoy actúan ustedes -------------------------------------------------------------------------------

    /** Los cinco que salen a las tablas: el Barba a un lado, la Dama y el Gracioso, y en medio los dos que hacen de ellos. */
    private static final class Reparto {
        Comico barba, dama, gracioso;
        Impostor david, daniel;

        void posar(Accion deDavid, Accion deDaniel) {
            david.iniciar(deDavid);
            daniel.iniciar(deDaniel);
        }
    }

    private static Comico comico(Circulo c, Marcha m, int cual, Vec3 p, float giro) {
        Comico v = actor(c, m, Registros.COMICO.get(), p, giro);
        v.ser(cual);
        v.arropar(false);
        return v;
    }

    private static void girar(net.minecraft.world.entity.LivingEntity e, Vec3 mira) {
        float g = Efecto.hacia(e.position(), mira);
        e.setYRot(g);
        e.setYBodyRot(g);
        e.setYHeadRot(g);
    }

    /** Cambia el telón de fondo; con null, ninguno. */
    private static void telon(Circulo c, String cual) {
        for (String a : ACTOS) if (!a.equals(cual)) c.cerrar(a);
        if (cual != null) c.abrir(cual);
    }

    private static Consumer<Marcha> acto(Circulo c, String cual) {
        return m -> {
            telon(c, cual);
            sonarles(m, SoundEvents.WOOL_BREAK, 2, 0.5F);
            sonarles(m, SoundEvents.NOTE_BLOCK_SNARE.value(), 1.4F, 0.7F);
        };
    }

    private static Escena comedia(Circulo c) {
        // el tablado empieza en z 4 y está un bloque más alto; ellos, en el patio
        Plato s = new Plato(c, "corral", 0, 0);
        Vec3 patio = s.p(0, 1, -7);
        Plano boca = s.entre(0, 3.4, -13, 0, 3, 8, 0, 3, -10.4, 0, 2.8, 8), tablas = s.entre(-1.2, 2.7, 1.6, 0, 2.1, 8, 0.8, 2.6, 2, 0, 2.1, 8), alBarba = s.entre(4.4, 2.8, 2.6, 6.5, 2.6, 7, 4.8, 2.8, 3, 6.5, 2.7, 7), aLaDama = s.entre(-3.4, 2.6, 3.4, -5, 2.4, 7.4, -3.6, 2.6, 3.8, -5, 2.4, 7.4), alGracioso = s.entre(1.9, 2.6, 3.2, 3.4, 2.3, 7.6, 2.1, 2.6, 3.6, 3.4, 2.4, 7.6),
                falsoDavid = s.fijo(0.4, 2.6, 5.3, 1.3, 2.4, 8), falsoDaniel = s.fijo(-0.4, 2.6, 5.3, -1.3, 2.35, 8), aDaniel = s.fijo(0.4, 1.6, -4.9, -1.2, 1.45, -7), aDavid = s.fijo(-0.4, 1.7, -4.9, 1.2, 1.6, -7), dos = s.entre(0.4, 2, -2.8, 0, 1.4, -7, 0.2, 1.9, -3.5, 0, 1.4, -7);
        Predicate<Memoria> pierden = fue(EscenasTercero.INES, EscenasTercero.NUEVE), entera = ines(EscenasTercero.NINA), sinCara = pierden.or(entera).negate();
        Predicate<Memoria> baila = fue(EscenasSegundo.MENCIA, EscenasSegundo.BAILE), paga = fue(EscenasCuarto.GIL, EscenasCuarto.PAGAR), quita = fue(EscenasCuarto.GIL, EscenasCuarto.QUITAR);
        Predicate<Memoria> todo = fue(Confesionario.VERDAD, "dos"), elPequeno = fue(Confesionario.VERDAD, "daniel"), elMayor = fue(Confesionario.VERDAD, "david"), nada = todo.or(elPequeno).or(elMayor).negate();
        Predicate<Memoria> rematan = EscenasTome.PERDIDO.and(pierden.negate()), seVa = EscenasTome.PERDIDO.and(pierden);
        Reparto r = new Reparto();
        return Escena.de("octavo.comedia",
                Paso.toma(80).negro(16, 0).con(Vista.de(boca)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, -7, -1.2, 4);
                    s.colocar(m, CAMPANERO, 1.2, -7, 1.2, 4);
                    telon(c, null);
                    r.barba = comico(c, m, 0, s.p(6.5, 1, 7), 0);
                    r.dama = comico(c, m, 1, s.p(-5, 1, 7.4), 0);
                    r.gracioso = comico(c, m, 2, s.p(3.4, 1, 7.6), 0);
                    r.david = actor(c, m, Registros.IMPOSTOR.get(), s.p(1.3, 1, 8), 180);
                    r.david.copiar(CAMPANERO);
                    r.daniel = actor(c, m, Registros.IMPOSTOR.get(), s.p(-1.3, 1, 8), 180);
                    r.daniel.copiar(SEPULTURERO);
                    for (Comico v : List.of(r.barba, r.dama, r.gracioso)) girar(v, patio);
                }).al(24, m -> sonarles(m, SoundEvents.NOTE_BLOCK_SNARE.value(), 1.6F, 0.6F)).al(34, m -> sonarles(m, SoundEvents.NOTE_BLOCK_SNARE.value(), 1.6F, 0.6F)).al(44, acto(c, "acto_uno")),
                toma(aDaniel, 8, "comedia.1.daniel"),
                toma(alBarba, 12, "comedia.2.barba").alEmpezar(m -> r.barba.posar(Accion.ATAQUE_IMPARABLE)),
                toma(tablas, 8, "comedia.3.barba").alEmpezar(m -> {
                    r.barba.posar(Accion.NINGUNA);
                    r.posar(Accion.ATURDIDO, Accion.ATURDIDO);
                    sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.4F, 0.7F);
                }),
                toma(alGracioso, 16, "comedia.4.gracioso").alEmpezar(m -> risas(m)),
                Paso.toma(34).con(Vista.de(aDavid)),

                // la que bailaba
                toma(aLaDama, 8, "comedia.5.dama").cuando(baila).alEmpezar(m -> {
                    r.posar(Accion.NINGUNA, Accion.NINGUNA);
                    r.dama.posar(Accion.ATAQUE_DOBLE);
                }),
                toma(tablas, 18, "comedia.6.barba").cuando(baila).alEmpezar(m -> r.dama.posar(Accion.NINGUNA)),
                toma(aLaDama, 8, "comedia.7.dama").cuando(baila.negate()).alEmpezar(m -> r.posar(Accion.NINGUNA, Accion.NINGUNA)),
                toma(alGracioso, 18, "comedia.8.gracioso").cuando(baila.negate()).alEmpezar(m -> risas(m)),

                // la niña
                Paso.toma(60).con(Vista.de(tablas)).cuando(pierden).alEmpezar(m -> r.dama.posar(Accion.RENDIDO)),
                toma(aLaDama, 30, "comedia.9.dama").cuando(pierden),
                Paso.toma(80).con(Vista.de(tablas)).cuando(pierden).alEmpezar(m -> {
                    // los que hacen de ellos se dan la vuelta
                    girar(r.david, s.p(6, 1, 14));
                    girar(r.daniel, s.p(6, 1, 14));
                }),
                toma(aLaDama, 40, "comedia.10.dama").cuando(pierden),
                Paso.toma(70).con(Vista.de(dos)).cuando(pierden).alEmpezar(m -> los(m, Movimiento.INCLINARSE)),
                toma(alBarba, 26, "comedia.11.barba").cuando(pierden).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    r.dama.posar(Accion.NINGUNA);
                    girar(r.david, patio);
                    girar(r.daniel, patio);
                }),
                toma(aLaDama, 8, "comedia.12.dama").cuando(entera).alEmpezar(m -> risas(m)),
                toma(dos, 14, "comedia.13.ines").cuando(entera),
                toma(aLaDama, 10, "comedia.14.dama").cuando(sinCara),
                toma(dos, 16, "comedia.15.ines").cuando(sinCara),

                // el oro
                toma(tablas, 14, "comedia.16.barba").cuando(paga).alEmpezar(acto(c, "acto_dos")),
                toma(alGracioso, 16, "comedia.17.gracioso").cuando(paga).alEmpezar(m -> risas(m)),
                toma(tablas, 14, "comedia.18.barba").cuando(paga.negate()).alEmpezar(acto(c, "acto_dos")),
                toma(alGracioso, 16, "comedia.19.gracioso").cuando(quita).alEmpezar(m -> risas(m)),
                toma(alGracioso, 16, "comedia.20.gracioso").cuando(paga.or(quita).negate()).alEmpezar(m -> risas(m)),

                // lo que se dijeron, o no
                toma(alBarba, 8, "comedia.21.barba").cuando(todo).alEmpezar(m -> cara(r, s)),
                toma(alGracioso, 18, "comedia.22.gracioso").cuando(todo),
                toma(alBarba, 8, "comedia.23.barba").cuando(elPequeno).alEmpezar(m -> cara(r, s)),
                toma(falsoDavid, 18, "comedia.24.gracioso").cuando(elPequeno).alEmpezar(m -> risas(m)),
                toma(alBarba, 8, "comedia.25.barba").cuando(elMayor).alEmpezar(m -> cara(r, s)),
                toma(falsoDaniel, 18, "comedia.26.gracioso").cuando(elMayor).alEmpezar(m -> risas(m)),
                toma(alBarba, 8, "comedia.27.barba").cuando(nada).alEmpezar(m -> cara(r, s)),
                toma(alGracioso, 18, "comedia.28.gracioso").cuando(nada).alEmpezar(m -> risas(m)),

                // el amigo
                toma(tablas, 14, "comedia.29.barba").alEmpezar(acto(c, "acto_tres").andThen(m -> r.gracioso.posar(Accion.RENDIDO))),
                toma(alGracioso, 24, "comedia.30.gracioso").cuando(EscenasTome.PERDONADO),
                toma(alGracioso, 24, "comedia.31.gracioso").cuando(EscenasTome.ERRANTE),
                toma(alGracioso, 24, "comedia.32.gracioso").cuando(rematan),
                toma(alGracioso, 24, "comedia.33.gracioso").cuando(seVa),
                toma(aDavid, 14, "comedia.34.david"),

                // hasta aquí: dos hermanos miran una comedia
                toma(boca, 14, "comedia.35.barba").alEmpezar(acto(c, "acto_fin").andThen(m -> {
                    r.gracioso.posar(Accion.NINGUNA);
                    r.posar(Accion.NINGUNA, Accion.NINGUNA);
                    girar(r.david, s.p(1.3, 1, 14));
                    girar(r.daniel, s.p(-1.3, 1, 14));
                })),
                toma(tablas, 14, "comedia.36.nadie"),
                toma(falsoDavid, 10, "comedia.37.gracioso").alEmpezar(m -> {
                    cara(r, s);
                    sonarles(m, SoundEvents.BAMBOO_WOOD_HIT, 1.4F, 0.6F);
                }),
                toma(falsoDaniel, 26, "comedia.38.dama"),
                toma(aDaniel, 16, "comedia.39.daniel"),
                // y se vuelven los cinco a la vez
                Paso.toma(76).con(Vista.de(s.entre(0, 2.8, 0.6, 0, 2.2, 8, 0, 2.6, 2.6, 0, 2.3, 8))).al(18, m -> {
                    for (var v : List.of(r.barba, r.dama, r.gracioso, r.david, r.daniel)) girar(v, patio);
                    sonarles(m, SoundEvents.BAMBOO_WOOD_BREAK, 2, 0.5F);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.5F);
                }),
                toma(dos, 24, "comedia.40.daniel").negro(0, 10).alEmpezar(m -> los(m, Movimiento.BLOQUEO)),
                Paso.toma(10).con(Vista.de(dos)).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    telon(c, null);
                }));
    }

    /** Los dos de la careta, cara a cara. */
    private static void cara(Reparto r, Plato s) {
        r.posar(Accion.NINGUNA, Accion.NINGUNA);
        girar(r.david, r.daniel.position());
        girar(r.daniel, r.david.position());
    }

    private static void risas(Marcha m) {
        sonarles(m, SoundEvents.WITCH_CELEBRATE, 0.9F, 1.3F);
        sonarles(m, SoundEvents.BAMBOO_WOOD_HIT, 1, 1.2F);
    }

    // --- 3. Ahora que no nos oye nadie -----------------------------------------------------------------------

    /** Lo que ocurre a la vez en los dos tocadores, que son iguales y del revés. El de Daniel mira a +X y el de David a −X. */
    private static final class Tocador {
        private final Circulo c;
        private final Plato uno, dos;
        private final Vecino[] v = new Vecino[2];

        Tocador(Circulo c) {
            this.c = c;
            uno = new Plato(c, "tocador_uno", 0, 0);
            dos = new Plato(c, "tocador_dos", 0, 0);
        }

        Plato de(Hermano h) { return h == SEPULTURERO ? uno : dos; }
        private static int lado(Hermano h) { return h == SEPULTURERO ? 1 : -1; }

        /** {@code a}: hacia el espejo. */
        Vec3 p(Hermano h, double a, double alto, double z) { return de(h).p(a * lado(h), alto, z); }
        Plano plano(Hermano h, double... d) { return Plano.entre(p(h, d[0], d[1], d[2]), p(h, d[3], d[4], d[5]), p(h, d[6], d[7], d[8]), p(h, d[9], d[10], d[11])); }

        /** El hermano, ante el espejo; el otro, detrás. */
        void alEspejo(Marcha m) {
            for (Hermano h : DOS) {
                m.colocar(h, p(h, 5.6, 0, 0), p(h, 9, 0, 0));
                poner(h, p(h, 3.4, 0, 1.4), p(h, 9, 0, 0.6));
            }
        }

        void caraACara(Marcha m) {
            for (Hermano h : DOS) {
                m.colocar(h, p(h, 5.2, 0, 0), p(h, 2.6, 0, 0));
                poner(h, p(h, 2.6, 0, 0), p(h, 5.2, 0, 0));
            }
        }

        private void poner(Hermano h, Vec3 donde, Vec3 mira) {
            int i = h.ordinal() == SEPULTURERO.ordinal() ? 0 : 1;
            if (v[i] == null || v[i].isRemoved()) v[i] = c.utileria(Compania.vecino(c, i == 0 ? Quien.DAVID : Quien.DANIEL, donde, mira, Postura.DE_PIE));
            v[i].setPos(donde);
            v[i].encarar(mira);
        }

        /** Se le cae la careta, y con ella todo lo demás. */
        void descubrir(Marcha m, Hermano h) {
            int i = h == SEPULTURERO ? 0 : 1;
            Vec3 p = v[i].position();
            v[i].discard();
            Impostor f = actor(c, m, Registros.IMPOSTOR.get(), p, Efecto.hacia(p, m.jugador(h).position()));
            f.copiar(h == SEPULTURERO ? CAMPANERO : SEPULTURERO);
            f.quitarCareta();
            f.iniciar(Accion.TAMBALEO);
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, p.add(0, 1.6, 0), 1.2F);
            sonarle(m, h, SoundEvents.SHIELD_BREAK, 1.4F, 1.2F);
            sonarle(m, h, SoundEvents.BAMBOO_WOOD_BREAK, 1.6F, 0.6F);
        }
    }

    /** Vista de uno, con lo que se dice en su cuarto. */
    private static Paso cadaCual(Plano daniel, Plano david, int pausa, String[] aqui, String[] alli) {
        int t = Math.max(ticks(aqui), ticks(alli)) + pausa;
        return Paso.toma(t).con(en(Vista.de(daniel), 8, aqui), en(Vista.de(david), 8, alli));
    }

    private static String[] l(String... s) { return s; }

    private static Escena falso(Circulo c) {
        Tocador t = new Tocador(c);
        // desde el espejo: a él se le ve por encima del hombro
        Plano[] espejo = new Plano[2], suyo = new Plano[2], cara = new Plano[2], lado = new Plano[2];
        for (int i = 0; i < 2; i++) {
            Hermano h = DOS[i];
            espejo[i] = t.plano(h, 8.4, 1.75, 0.9, 4, 1.4, 0.6, 8.1, 1.75, 0.9, 3.8, 1.4, 0.6);
            suyo[i] = t.plano(h, 4.7, 1.7, 0.7, 2.6, 1.5, 0, 4.3, 1.7, 0.55, 2.6, 1.55, 0);
            cara[i] = t.plano(h, 3.3, 1.7, 0.75, 5.2, 1.5, 0, 3.5, 1.7, 0.65, 5.2, 1.5, 0);
            lado[i] = t.plano(h, 3.9, 2, 4.2, 3.9, 1.3, 0, 3.9, 1.9, 3.6, 3.9, 1.3, 0);
        }
        String[] contar = {Paso.CONTAR, Paso.CALLAR}, salida = {PASAR, CEDER, PRUEBA};
        List<Paso> l = new ArrayList<>();
        l.add(cadaCual(espejo[0], espejo[1], 40, l("doble.1.nadie"), l("doble.2.nadie")).negro(14, 0).alEmpezar(t::alEspejo));
        l.add(cadaCual(espejo[0], espejo[1], 16, l("doble.3.david", "doble.4.daniel"), l("doble.5.daniel", "doble.6.david")));
        l.add(cadaCual(suyo[0], suyo[1], 16, l("doble.7.david"), l("doble.8.daniel")).alEmpezar(t::caraACara));
        l.add(cadaCual(lado[0], lado[1], 14, l("doble.9.daniel", "doble.10.david"), l("doble.11.david", "doble.12.daniel")));
        l.add(cadaCual(suyo[0], suyo[1], 16, l("doble.13.david", "doble.14.david"), l("doble.15.daniel", "doble.16.daniel")));

        // lo que aún tiene cada uno por contar; lo de David depende de lo que ya dijo
        Duda deDaniel = duda(SECRETO, "daniel", contar);
        for (int k = 0; k < 2; k++) l.add(Paso.aCiegas(SECRETO, Paso.CALLAR, Map.of(SEPULTURERO, deDaniel, CAMPANERO, duda(SECRETO, k == 0 ? "enero" : "volver", contar)))
                .pesa(d -> suma(d, SEPULTURERO) + suma(d, CAMPANERO)).con(Vista.de(suyo[0]), Vista.de(suyo[1])).cuando(k == 0 ? NO_SABIA : SABIA).alEmpezar(t::caraACara));
        // primero se oye al uno y luego al otro, en los dos cuartos
        for (String q : contar) {
            String[] dicho = q.equals(Paso.CONTAR) ? l("doble.17.daniel", "doble.18.daniel") : l("doble.19.daniel");
            l.add(cruza(cara[0], espejo[1], "doble.20.nadie", dicho, SEPULTURERO).cuando(dice(SECRETO, SEPULTURERO, q)));
        }
        for (int k = 0; k < 3; k++) {
            String[] dicho = k == 0 ? l("doble.21.david", "doble.22.david") : k == 1 ? l("doble.23.david", "doble.24.david") : l("doble.25.david");
            Predicate<Memoria> dijo = dice(SECRETO, CAMPANERO, k == 2 ? Paso.CALLAR : Paso.CONTAR);
            l.add(cruza(cara[1], espejo[0], "doble.26.nadie", dicho, CAMPANERO).cuando(k == 0 ? dijo.and(NO_SABIA) : k == 1 ? dijo.and(SABIA) : dijo));
        }
        // no se inmuta, y cede el paso
        for (String a : contar) for (String b : contar) l.add(cadaCual(suyo[0], suyo[1], 14, l(a.equals(Paso.CONTAR) ? "doble.27.david" : "doble.28.david", "doble.29.david"), l(b.equals(Paso.CONTAR) ? "doble.30.daniel" : "doble.31.daniel", "doble.32.daniel"))
                .cuando(dice(SECRETO, SEPULTURERO, a).and(dice(SECRETO, CAMPANERO, b))).alEmpezar(t::caraACara));
        l.add(Paso.aCiegas(FALSO, PASAR, Map.of(SEPULTURERO, duda(FALSO, "daniel", salida), CAMPANERO, duda(FALSO, "david", salida))).con(Vista.de(suyo[0]), Vista.de(suyo[1])).alEmpezar(t::caraACara));
        // solo hay una pregunta que no sabe contestar
        for (String a : salida) for (String b : salida) {
            Paso p = cadaCual(lado[0], lado[1], 60, responde(a, 33, "daniel", "david"), responde(b, 38, "david", "daniel")).cuando(dice(FALSO, SEPULTURERO, a).and(dice(FALSO, CAMPANERO, b)));
            for (Hermano h : DOS) {
                String[] suyas = h == SEPULTURERO ? responde(a, 33, "daniel", "david") : responde(b, 38, "david", "daniel");
                boolean acierta = PRUEBA.equals(h == SEPULTURERO ? a : b);
                int fin = 8 + ticks(suyas);
                if (acierta) p.al(fin, m -> t.descubrir(m, h));
                else {
                    p.al(8 + ticks(suyas[0]), m -> m.colocar(h, t.p(h, 5.2, 0, 0), t.p(h, 9, 0, 0)));
                    p.al(fin, m -> {
                        t.descubrir(m, h);
                        m.herir(h, PUNALADA);
                        Efecto.sobre(m.jugador(h), Efecto.Clase.SANGRE, 180, 1.4F, 0);
                        sonarle(m, h, SoundEvents.PLAYER_ATTACK_CRIT, 1.6F, 0.7F);
                    });
                }
            }
            l.add(p);
        }
        for (boolean a : new boolean[] {true, false}) for (boolean b : new boolean[] {true, false})
            l.add(cadaCual(cara[0], cara[1], 24, l(a ? "doble.43.daniel" : "doble.44.daniel"), l(b ? "doble.45.david" : "doble.46.david")).negro(0, 12)
                    .cuando(acierta(SEPULTURERO, a).and(acierta(CAMPANERO, b))).alEmpezar(m -> { for (Hermano h : DOS) m.colocar(h, t.p(h, 5.2, 0, 0), t.p(h, 2.6, 0, 0)); }));
        return new Escena(FALSO, l);
    }

    private static Predicate<Memoria> acierta(Hermano h, boolean si) { return si ? dice(FALSO, h, PRUEBA) : dice(FALSO, h, PRUEBA).negate(); }
    private static int suma(Memoria d, Hermano h) { return d.es(SECRETO, h, Paso.CONTAR) ? 4 : -2; }

    private static Duda duda(String id, String de, String[] claves) {
        List<Opcion> o = new ArrayList<>();
        for (String k : claves) o.add(new Opcion(k, texto(id + "." + k + (k.equals(Paso.CONTAR) ? "." + de : ""))));
        return new Duda(texto(id), o);
    }

    /** Lo dice uno en su cuarto y en el otro se oye detrás del espejo. */
    private static Paso cruza(Plano propio, Plano ajeno, String tras, String[] dicho, Hermano habla) {
        String[] oye = new String[dicho.length + 1];
        oye[0] = tras;
        System.arraycopy(dicho, 0, oye, 1, dicho.length);
        Vista aqui = en(Vista.de(propio), 8 + ticks(tras), dicho), alli = en(Vista.de(ajeno), 8, oye);
        return Paso.toma(ticks(oye) + 24).con(habla == SEPULTURERO ? aqui : alli, habla == SEPULTURERO ? alli : aqui);
    }

    /** Lo que se le dice, y lo que contesta. */
    private static String[] responde(String que, int desde, String yo, String el) {
        int i = que.equals(PASAR) ? 0 : que.equals(CEDER) ? 1 : 3;
        return i == 0 ? l("doble." + desde + "." + yo) : l("doble." + (desde + i) + "." + yo, "doble." + (desde + i + 1) + "." + el);
    }

    // --- 4. Tú primero ---------------------------------------------------------------------------------------

    private static Escena reencuentro(Circulo c) {
        Plato s = new Plato(c, "espejos", 0, 14.5);
        Plano lejos = s.entre(0.6, 2.2, -5, 0, 1.4, 0, 0.4, 2.1, -4.2, 0, 1.4, 0), aDaniel = s.fijo(0.6, 1.7, -0.9, -2, 1.45, 0), aDavid = s.fijo(-0.6, 1.75, -0.9, 2, 1.6, 0), dos = s.entre(0.2, 1.95, -3.6, 0, 1.45, 0, 0.1, 1.9, -3, 0, 1.45, 0), juntos = s.entre(1.6, 1.9, -2.6, 0, 1.4, 0, 1.2, 1.85, -2.2, 0, 1.4, 0);
        Predicate<Memoria> el = dice(SECRETO, CAMPANERO, Paso.CONTAR), yo = dice(SECRETO, SEPULTURERO, Paso.CONTAR);
        Predicate<Memoria> nueva = el.and(NO_SABIA), sabida = el.and(SABIA), nada = el.negate().and(NO_SABIA), yaEsta = el.negate().and(SABIA);
        Consumer<Marcha> enGuardia = m -> {
            enfrente(m, s, 2);
            los(m, Movimiento.BLOQUEO);
        };
        return Escena.de("octavo.reencuentro",
                toma(lejos, 20, "primero.1.nadie").negro(12, 0).alEmpezar(enGuardia),
                toma(aDavid, 6, "primero.2.david"),
                toma(aDaniel, 14, "primero.3.daniel"),
                // lo tiene que decir él
                Paso.individual(CAMPANERO, Mando.pulsar(Boton.ACCION)).libre().con(Vista.de(aDavid)).alEmpezar(enGuardia),
                toma(aDavid, 34, "primero.4.david").alEmpezar(enGuardia),
                Paso.individual(SEPULTURERO, Mando.pulsar(Boton.ACCION)).libre().con(Vista.de(aDaniel)).alEmpezar(enGuardia),
                toma(aDaniel, 24, "primero.5.daniel").alEmpezar(enGuardia),
                toma(dos, 10, "primero.6.david").alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    enfrente(m, s, 1.2);
                }),
                toma(dos, 20, "primero.7.daniel"),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(juntos)).alEmpezar(m -> {
                    enfrente(m, s, 0.55);
                    los(m, Movimiento.ABRAZAR);
                }),
                Paso.toma(40).con(Vista.de(juntos)),

                // lo que se ha oído a través del espejo
                toma(aDaniel, 12, "primero.8.daniel").cuando(nueva).alEmpezar(m -> sueltos(m, s)),
                toma(aDavid, 10, "primero.9.david").cuando(nueva),
                toma(aDaniel, 40, "primero.10.daniel").cuando(nueva),
                toma(aDaniel, 24, "primero.11.daniel").cuando(nueva),
                toma(aDavid, 12, "primero.12.david").cuando(nueva),
                toma(aDaniel, 14, "primero.13.daniel").cuando(nueva),
                toma(aDavid, 16, "primero.14.david").cuando(nueva),
                toma(aDaniel, 24, "primero.15.daniel").cuando(nueva),
                toma(aDaniel, 10, "primero.16.daniel").cuando(sabida).alEmpezar(m -> sueltos(m, s)),
                toma(aDavid, 8, "primero.17.david").cuando(sabida),
                toma(aDaniel, 24, "primero.18.daniel").cuando(sabida),
                toma(aDaniel, 10, "primero.19.daniel").cuando(nada).alEmpezar(m -> sueltos(m, s)),
                toma(aDavid, 24, "primero.20.david").cuando(nada),
                toma(aDaniel, 24, "primero.21.daniel").cuando(nada),
                toma(aDaniel, 10, "primero.22.daniel").cuando(yaEsta).alEmpezar(m -> sueltos(m, s)),
                toma(aDavid, 24, "primero.23.david").cuando(yaEsta),

                toma(aDavid, 10, "primero.24.david").cuando(yo),
                toma(aDaniel, 12, "primero.25.daniel").cuando(yo),
                toma(juntos, 10, "primero.26.david").cuando(yo).alEmpezar(m -> enfrente(m, s, 0.7)),
                toma(juntos, 26, "primero.27.nadie").cuando(yo),
                toma(aDavid, 10, "primero.28.david").cuando(yo.negate()),
                toma(aDaniel, 10, "primero.29.daniel").cuando(yo.negate()),
                toma(aDavid, 24, "primero.30.david").cuando(yo.negate()),
                toma(dos, 30, "primero.31.daniel").negro(0, 12).alEmpezar(m -> sueltos(m, s)));
    }

    private static void sueltos(Marcha m, Plato s) {
        los(m, Movimiento.NINGUNO);
        enfrente(m, s, 1.2);
    }

    // --- 5. Se enfría la cena --------------------------------------------------------------------------------

    /** Lo que tararea mientras cose, en semitonos. */
    private static final int[] NANA = {12, 15, 17, 15, 12, 10, 12, 8, 10, 12, 10, 5};

    /** A quien empeñó su voz le suena desafinada: es la primera vez que la oye. */
    private static void canta(Circulo c, Paso p, int desde) {
        for (int i = 0; i < NANA.length; i++) {
            int nota = NANA[i], cual = i;
            p.al(desde + i * 9 + i / 4 * 6, m -> {
                for (Hermano h : DOS) sonarle(m, h, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.7F, (float) Math.pow(2, (nota - 18 + (olvido(c, h) ? cual % 3 == 1 ? 1.5 : -0.5 : 0)) / 12.0));
            });
        }
    }

    private static boolean olvido(Memoria p, Hermano h) { return p.es(EscenasCuarto.EMPENO, h, EscenasCuarto.VOZ); }
    private static boolean olvido(Circulo c, Hermano h) { return olvido(c.progreso(), h); }

    /** Lo que dice ella: para quien la recuerda, es su madre; para el otro, alguien que canta. */
    private static Paso ella(Circulo c, Plano p, int pausa, String... frases) {
        String[] deDaniel = new String[frases.length], deDavid = new String[frases.length];
        for (int i = 0; i < frases.length; i++) {
            deDaniel[i] = frases[i] + (olvido(c, SEPULTURERO) ? ".quien" : ".madre");
            deDavid[i] = frases[i] + (olvido(c, CAMPANERO) ? ".quien" : ".madre");
        }
        return cadaCual(p, p, pausa, deDaniel, deDavid);
    }

    private static Escena cena(Circulo c) {
        // la mesa, en el centro, con una silla a cada lado; ella, de pie detrás de la suya
        Plato s = new Plato(c, "casa_grande", 0, 7);
        Vec3 sitio = s.p(0, 0, 4);
        Plano lejos = s.entre(-6, 1.2, -13, 0, 3.4, 4, -4, 1.4, -9.5, 0, 3, 4), aElla = s.entre(1.2, 1.9, -2.6, 0, 2.6, 4, 0.8, 1.9, -1.9, 0, 2.7, 4), aDaniel = s.fijo(0.2, 1.65, -1.8, -1.6, 1.45, -3.6), aDavid = s.fijo(-0.2, 1.75, -1.8, 1.6, 1.6, -3.6), mesa = s.entre(2.4, 3.6, -3.4, 0, 1.2, 0.4, 1.6, 3.2, -3, 0, 1.2, 0.4),
                dos = s.entre(0.3, 1.9, 0.9, 0, 1.4, -3.6, 0.1, 1.9, 0.3, 0, 1.4, -3.6), alzado = s.entre(4.6, 2.4, -6.4, 0, 2, 1.6, 3.8, 2.3, -5.8, 0, 2, 1.6), cenan = s.entre(0, 2.7, -4.8, 0, 1.6, 1.4, 0, 2.5, -4, 0, 1.7, 1.4), aSuLado = s.entre(-0.4, 1.95, -0.9, -2.9, 1.2, 0, -0.7, 1.9, -0.8, -2.9, 1.2, 0), alOtro = s.entre(0.4, 1.95, -0.9, 2.9, 1.3, 0, 0.7, 1.9, -0.8, 2.9, 1.3, 0), plato = s.entre(-1.4, 2.4, -0.9, 0, 1.5, -1.4, -1, 2.3, -1.1, 0, 1.5, -1.4);
        boolean a = olvido(c, SEPULTURERO), b = olvido(c, CAMPANERO);
        Predicate<Memoria> ambos = dice(CENA, SEPULTURERO, JefesOctavo.Cena.QUEDARSE).and(dice(CENA, CAMPANERO, JefesOctavo.Cena.QUEDARSE)), solo = dice(CENA, SEPULTURERO, JefesOctavo.Cena.QUEDARSE).and(ambos.negate()), elOtro = dice(CENA, CAMPANERO, JefesOctavo.Cena.QUEDARSE).and(ambos.negate()), ninguno = ambos.or(solo).or(elOtro).negate();
        Madre[] g = new Madre[1];
        List<Paso> l = new ArrayList<>();
        Paso entrada = toma(lejos, 70, "caldo.1.nadie").negro(20, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.6, -3.6, 0, 4);
            s.colocar(m, CAMPANERO, 1.6, -3.6, 0, 4);
            g[0] = actor(c, m, Registros.MADRE.get(), sitio, 180);
            g[0].posar(Accion.CONJURAR);
        });
        canta(c, entrada, 6);
        l.add(entrada);
        String cual = a && b ? "d" : a ? "b" : b ? "c" : "a";
        // quién la conoce y quién no
        String[][] charla = switch (cual) {
            case "a" -> new String[][] {{"caldo.2.daniel", "caldo.3.david"}, {"caldo.4.daniel"}};
            case "b" -> new String[][] {{"caldo.5.daniel", "caldo.6.david"}, {"caldo.7.daniel", "caldo.8.david"}, {"caldo.9.daniel"}};
            case "c" -> new String[][] {{"caldo.10.david", "caldo.11.daniel"}, {"caldo.12.david", "caldo.13.daniel"}};
            default -> new String[][] {{"caldo.14.daniel", "caldo.15.david"}, {"caldo.16.daniel", "caldo.17.david"}};
        };
        for (String[] f : charla) for (int i = 0; i < f.length; i++) l.add(toma(f[i].endsWith("daniel") ? aDaniel : aDavid, i == f.length - 1 ? 16 : 8, f[i]));
        l.add(ella(c, aElla, 14, "caldo.18").alEmpezar(m -> g[0].posar(Accion.NINGUNA)));
        l.add(ella(c, aElla, 12, "caldo.19"));
        l.add(toma(plato, 10, "caldo.20.daniel"));
        l.add(ella(c, aElla, 14, "caldo.21"));
        l.add(toma(dos, 10, "caldo.22.nadie"));
        l.add(ella(c, aElla, 20, "caldo.23"));
        String[] claves = {JefesOctavo.Cena.QUEDARSE, LEVANTARSE};
        Map<Hermano, Duda> dudas = new java.util.EnumMap<>(Hermano.class);
        for (Hermano h : DOS) {
            List<Opcion> o = new ArrayList<>();
            for (String k : claves) o.add(new Opcion(k, texto(CENA + "." + k)));
            dudas.put(h, new Duda(texto(CENA + (olvido(c, h) ? ".quien" : "")), o));
        }
        l.add(Paso.secreto(CENA, LEVANTARSE, dudas).con(Vista.de(mesa)));

        // de pie los dos
        l.add(toma(aDavid, 8, b ? "caldo.25.david" : "caldo.24.david").cuando(ninguno));
        l.add(toma(aDaniel, 14, "caldo.26.daniel").cuando(ninguno));
        l.add(toma(aElla, 40, "caldo.27.nadie").cuando(ninguno).alEmpezar(m -> g[0].posar(Accion.CONJURAR)));

        // uno se sienta
        for (int k = 0; k < 2; k++) {
            Hermano sienta = DOS[k];
            Predicate<Memoria> es = k == 0 ? solo : elOtro;
            l.add(Paso.toma(34).con(Vista.de(alzado)).cuando(es).alEmpezar(m -> sentar(m, s, sienta)));
            l.add(toma(k == 0 ? aSuLado : alOtro, 12, k == 0 ? "caldo.28.daniel" : "caldo.32.david").cuando(es));
            l.add(toma(k == 0 ? aDavid : aDaniel, 10, k == 0 ? "caldo.29.david" : "caldo.33.daniel").cuando(es));
            l.add(ella(c, aElla, 14, k == 0 ? "caldo.30" : "caldo.34").cuando(es));
            l.add(toma(k == 0 ? aSuLado : alOtro, 34, k == 0 ? "caldo.31.nadie" : "caldo.35.nadie").cuando(es));
        }

        // un minuto en casa
        l.add(Paso.toma(50).con(Vista.de(cenan)).cuando(ambos).alEmpezar(m -> {
            sentar(m, s, SEPULTURERO);
            sentar(m, s, CAMPANERO);
        }));
        l.add(ella(c, aElla, 14, "caldo.36").cuando(ambos));
        l.add(toma(aSuLado, 10, "caldo.37.daniel").cuando(ambos).al(4, EscenasOctavo::sorbe));
        l.add(toma(aSuLado, 30, "caldo.38.nadie").cuando(ambos));
        l.add(toma(alOtro, 8, "caldo.39.david").cuando(ambos).al(4, EscenasOctavo::sorbe));
        l.add(ella(c, aElla, 14, "caldo.40").cuando(ambos));
        l.add(toma(aSuLado, 8, "caldo.41.daniel").cuando(ambos));
        l.add(ella(c, aElla, 8, "caldo.42").cuando(ambos));
        l.add(toma(aSuLado, 8, "caldo.43.daniel").cuando(ambos));
        l.add(ella(c, cenan, 10, "caldo.44").cuando(ambos));
        l.add(toma(alOtro, 10, "caldo.45.david").cuando(ambos));
        l.add(ella(c, cenan, 10, "caldo.46").cuando(ambos));
        l.add(toma(cenan, 40, "caldo.47.nadie").cuando(ambos));
        Paso vela = toma(mesa, 60, "caldo.48.nadie").cuando(ambos).alEmpezar(m -> g[0].posar(Accion.CONJURAR));
        canta(c, vela, 10);
        l.add(vela);
        l.add(toma(alOtro, 8, b ? "caldo.50.david" : "caldo.49.david").cuando(ambos));
        l.add(ella(c, aElla, 8, "caldo.51").cuando(ambos).alEmpezar(m -> g[0].posar(Accion.NINGUNA)));
        l.add(toma(alOtro, 30, "caldo.52.david").cuando(ambos));
        l.add(ella(c, aElla, 14, "caldo.53").cuando(ambos).alEmpezar(m -> g[0].posar(Accion.NINGUNA)));
        l.add(toma(s.entre(-2.6, 0.7, -3.4, 0, 0.4, 0, -2, 0.6, -2.8, 0, 0.4, 0), 40, "caldo.54.nadie").cuando(ambos).al(10, m -> sonarles(m, SoundEvents.LEASH_KNOT_PLACE, 1.8F, 0.6F)));
        l.add(Paso.toma(20).negro(0, 14).con(Vista.de(aElla)).alEmpezar(m -> sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.6F)));
        l.add(Paso.toma(6).con(Vista.de(aElla)).alEmpezar(m -> {
            los(m, Movimiento.NINGUNO);
            s.colocar(m, SEPULTURERO, -2, -8, 0, 4);
            s.colocar(m, CAMPANERO, 2, -8, 0, 4);
        }));
        return new Escena(CENA, l);
    }

    /** Daniel, a un lado de la mesa; David, al otro. */
    private static void sentar(Marcha m, Plato s, Hermano h) {
        int l = h == SEPULTURERO ? -1 : 1;
        m.colocar(h, s.p(l * 2.9, 0.12, 0), s.p(0, 0, 0));
        m.representar(h, Movimiento.A_LA_MESA);
        sonarles(m, SoundEvents.WOOD_PLACE, 1, 0.6F);
    }

    private static void sorbe(Marcha m) { sonarles(m, SoundEvents.GENERIC_DRINK, 0.7F, 0.8F); }

    // --- 6. Uno en blanco ------------------------------------------------------------------------------------

    private static Escena cartel(Circulo c) {
        // el que quedaba en blanco, en la pared del fondo
        Plato s = new Plato(c, "ambigu", 11, 7);
        Plano espaldas = s.entre(-0.4, 2.6, -4, 0, 3.6, 3, -0.2, 2.6, -3.2, 0, 3.8, 3), cartel = s.entre(0, 2.9, -1.2, 0, 3.4, 3, 0, 3, -0.7, 0, 3.4, 3), aDaniel = s.fijo(0.3, 1.7, 2, -1, 1.45, 0), aDavid = s.fijo(-0.3, 1.75, 2, 1, 1.6, 0), dos = s.entre(0.2, 2, 2.4, 0, 1.45, 0, 0, 1.95, 2.3, 0, 1.45, 0);
        Predicate<Memoria> todo = fue(Confesionario.VERDAD, "dos");
        List<Display> letras = new ArrayList<>();
        return Escena.de("octavo.cartel",
                toma(espaldas, 14, "anuncio.1.daniel").negro(12, 0).alEmpezar(m -> alFrente(m, s, 1)),
                Paso.toma(64).con(Vista.de(cartel)).al(8, m -> escribe(c, m, s, letras, 0)).al(24, m -> escribe(c, m, s, letras, 1)).al(38, m -> escribe(c, m, s, letras, 2)),
                toma(cartel, 12, "anuncio.2.daniel"),
                toma(aDavid, 14, "anuncio.3.david"),
                toma(cartel, 14, "anuncio.4.daniel").alEmpezar(m -> {
                    escribe(c, m, s, letras, 3);
                    escribe(c, m, s, letras, 4);
                }),
                toma(cartel, 14, "anuncio.5.urraca").cuando(SIGUE).alEmpezar(m -> escribe(c, m, s, letras, 5)),
                toma(cartel, 10, "anuncio.6.daniel").cuando(CALLADA).alEmpezar(m -> escribe(c, m, s, letras, 5)),
                toma(aDaniel, 16, "anuncio.7.nadie").cuando(CALLADA),
                toma(cartel, 10, "anuncio.8.daniel").cuando(SE_QUEDO).alEmpezar(m -> escribe(c, m, s, letras, 6)),
                toma(aDavid, 14, "anuncio.9.david").cuando(SE_QUEDO),
                toma(aDavid, 8, "anuncio.10.david"),
                toma(cartel, 20, "anuncio.11.daniel").alEmpezar(m -> escribe(c, m, s, letras, 7)),
                toma(aDavid, 8, "anuncio.12.david"),
                toma(cartel, 16, "anuncio.13.daniel").alEmpezar(m -> escribe(c, m, s, letras, 8)),
                toma(aDavid, 20, "anuncio.14.david").cuando(todo),
                toma(aDavid, 20, "anuncio.15.david").cuando(todo.negate()),
                toma(dos, 34, "anuncio.16.nadie").negro(0, 12).al(6, m -> campanilla(m)).al(18, m -> campanilla(m)).al(50, m -> campanilla(m)));
    }

    private static void campanilla(Marcha m) { sonarles(m, SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, 1.4F); }

    /** Las líneas del cartel: dos de título, el subtítulo, tres papeles (el tercero, de dos maneras), el que falta y el autor. */
    private static final float[][] LINEAS = {{5.18F, 0.5F}, {4.75F, 0.85F}, {4.48F, 0.4F}, {4.1F, 0.42F}, {3.85F, 0.42F}, {3.6F, 0.42F}, {3.6F, 0.42F}, {3.35F, 0.42F}, {2.95F, 0.42F}};

    private static void escribe(Circulo c, Marcha m, Plato s, List<Display> letras, int i) {
        Component t = texto("octavo.cartel." + (i + 1));
        letras.add(c.utileria(Atrezo.letrero(m.mundo, s.p(0, LINEAS[i][0] - 0.4, 2.46), t, 180, LINEAS[i][1] * 1.5F, i == 7 ? 0x8A1A1A : 0x1A100A)));
        sonarles(m, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 0.8F, 0.8F);
    }
}
