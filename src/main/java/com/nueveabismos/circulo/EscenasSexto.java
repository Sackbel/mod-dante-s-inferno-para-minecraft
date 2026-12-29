package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.aparte;
import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasCuarto.ines;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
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
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del sexto círculo, menos la grande ({@link Confesionario}); los textos, en {@code sexto/textos.txt}. */
final class EscenasSexto {
    static final String BELTRAN = "sexto.beltran", PERDONAR = "perdonar", DEJAR = "dejar", LUZ = "sexto.luz", REZO = "sexto.rezo", HERMANO = "hermano", PUEBLO = "pueblo", NADA = "nada";

    private EscenasSexto() {}

    static void apuntar() {
        Ganchos.escena("sexto.llegada", EscenasSexto::llegada);
        Ganchos.escena("sexto.estatuas", EscenasSexto::estatuas);
        Ganchos.escena(BELTRAN, EscenasSexto::beltran);
        Ganchos.escena("sexto.molde", EscenasSexto::molde);
        Ganchos.escena("sexto.hermanas", EscenasSexto::hermanas);
        Ganchos.escena("sexto.losa", EscenasSexto::losa);
        Ganchos.escena(LUZ, EscenasSexto::medio);
        Ganchos.escena(REZO, EscenasSexto::rezo);
        Confesionario.apuntar();
        Ganchos.escena(CierreSexto.ID, c -> new CierreSexto(c).escena());
    }

    // --- Ayudas ----------------------------------------------------------------------------------------------

    private static final Predicate<Memoria> CON_ELLA = ines(EscenasTercero.NINA).or(ines(Paso.DESACUERDO)), SIN_ELLA = CON_ELLA.negate();

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }
    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }

    /** Si ya le ha dicho a su hermano que firmó un papel. */
    static boolean firmo(Memoria p, Hermano h) {
        return h == CAMPANERO ? p.es(EscenasTercero.HAMBRE, h, Paso.CONFESAR) || p.es(EscenasQuinto.CABALLERO, h, Paso.CONFESAR)
                : p.es(EscenasCuarto.PRECIO, h, Paso.CONFESAR) || p.es(EscenasQuinto.SITIO, h, Paso.CONFESAR);
    }

    private static void enfrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, a, 0);
        s.colocar(m, CAMPANERO, a, 0, -a, 0);
    }

    /** Uno al lado del otro, mirando a +Z. */
    private static void alFrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, -a, 8);
        s.colocar(m, CAMPANERO, a, 0, a, 8);
    }

    private static void seVa(Marcha m, Vecino v, float tono) {
        for (double h = 0.3; h < 1.9; h += 0.4) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, v.position().add(0, h, 0), 0.8F);
        sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.4F, tono);
        v.discard();
    }

    // --- 1. Nieva hacia arriba -----------------------------------------------------------------------------------

    /** Un sepulcro abierto con la lumbre dentro. */
    private static void sepulcro(Circulo c, Marcha m, Plato s, double a, double b) {
        for (int l = -1; l <= 1; l += 2) {
            cosa(c, m, s.p(a + l * 0.95, 0, b), Blocks.POLISHED_DEEPSLATE, 0.3F, 0.95F, 3);
            cosa(c, m, s.p(a, 0, b + l * 1.35), Blocks.CHISELED_DEEPSLATE, 1.6F, 0.94F, 0.3F);
        }
        Atrezo.alumbrar(cosa(c, m, s.p(a, 0, b), Registros.RESCOLDO.get(), 1.6F, 0.5F, 2.4F), 15);
        for (int i = -1; i <= 1; i++) Atrezo.alumbrar(cosa(c, m, s.p(a, 0.5, b + i * 0.75), Registros.LLAMA.get(), 0.9F, 0.9F, 0.9F), 15);
        // la tapa, corrida
        cosa(c, m, s.p(a - 1.7, 0, b + 0.3), Blocks.POLISHED_BLACKSTONE, 0.9F, 0.25F, 2.9F);
    }

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "explanada", 0, -14);
        Plano lejos = s.entre(0.6, 2, -5.4, 0, 3, 8, 0.3, 4.4, -6.6, 0, 7, 30), dos = s.entre(0.5, 2, 4.4, 0, 1.3, 0, 0.2, 1.9, 3.7, 0, 1.3, 0), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0),
                tumba = s.entre(0.6, 2.4, 0.4, -2.7, 0.8, 3.2, 0.1, 2.1, 0.8, -2.7, 0.8, 3.2), mano = s.fijo(-0.4, 1.7, 4.6, -2, 1.15, 2.8);
        return Escena.de("sexto.llegada",
                negro(44).alEmpezar(m -> {
                    alFrente(m, s, 1.2);
                    sepulcro(c, m, s, -2.9, 3.2);
                    sonarles(m, SoundEvents.BELL_RESONATE, 1, 0.5F);
                }).al(24, m -> sonarles(m, SoundEvents.FIRE_AMBIENT, 1.4F, 0.6F)),
                Paso.toma(76).negro(30, 0).con(Vista.de(lejos)).al(20, m -> ceniza(m, s.p(0, 3, 0))).al(46, m -> ceniza(m, s.p(0, 3, 0))),
                toma(aDaniel, 8, "ceniza.1.daniel").alEmpezar(m -> ceniza(m, s.p(-1, 2.2, 0.6))),
                toma(aDavid, 8, "ceniza.2.david"),
                toma(aDaniel, 6, "ceniza.3.daniel"),
                toma(dos, 14, "ceniza.4.urraca").alEmpezar(m -> ceniza(m, s.p(0, 2.4, 1))),
                toma(lejos, 14, "ceniza.5.urraca"),
                toma(tumba, 6, "ceniza.6.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.3, 2.4, -3, 3.2);
                    s.colocar(m, CAMPANERO, 1, 1, -3, 3.2);
                }),
                toma(tumba, 12, "ceniza.7.urraca"),
                toma(tumba, 10, "ceniza.8.ines").cuando(CON_ELLA),
                toma(tumba, 12, "ceniza.9.daniel").cuando(CON_ELLA),
                toma(tumba, 10, "ceniza.10.daniel").cuando(SIN_ELLA),
                toma(tumba, 12, "ceniza.11.urraca").cuando(SIN_ELLA),
                toma(mano, 10, "ceniza.12.daniel").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.SUJETAR)),
                toma(mano, 6, "ceniza.13.david").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.SUJETAR)),
                toma(mano, 30, "ceniza.14.daniel").negro(0, 12).alEmpezar(m -> {
                    m.representar(SEPULTURERO, Movimiento.SUJETAR);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.2F, 0.6F);
                }).al(60, m -> alFrente(m, s, 1.2)));
    }

    private static void ceniza(Marcha m, Vec3 p) { for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, p, 60, 2.6, 1.2, 0.01); }

    // --- 2. De espaldas --------------------------------------------------------------------------------------------

    /** Un santo en su peana, que se puede girar. {@code giro}: 0 mira a -Z. */
    private static final class Santo {
        private static final float TALLA = 1.15F;
        private final Display cara, tapada;

        Santo(Circulo c, Marcha m, Vec3 p, double giro) {
            cosa(c, m, p, Blocks.CHISELED_DEEPSLATE, 1, 0.8F, 1);
            cara = cosa(c, m, p.add(0, 0.8, 0), Registros.ESTATUA.get().de(Direction.NORTH, 1), TALLA, TALLA, TALLA);
            tapada = cosa(c, m, p.add(0, 0.8, 0), Registros.ESTATUA.get().de(Direction.NORTH, 0), 0.001F, 0.001F, 0.001F);
            girar(giro, 0);
        }

        void girar(double grados, int ticks) { poner(cara, grados, TALLA, ticks); }

        void taparse(double grados) {
            poner(cara, grados, 0.001F, 0);
            poner(tapada, grados, TALLA, 0);
        }

        private static void poner(Display d, double grados, float talla, int ticks) {
            Quaternionf q = new Quaternionf().rotateY((float) Math.toRadians(grados));
            Atrezo.mover(d, q.transform(new Vector3f(-talla / 2, 0, -talla / 2)), q, new Vector3f(talla), ticks);
        }
    }

    private static Escena estatuas(Circulo c) {
        Plato s = new Plato(c, "portico", 0, 5);
        Plano nave = s.entre(0, 2.4, -5.6, 0, 2, 4, 0, 2.2, -4.4, 0, 2, 6), aDaniel = s.fijo(0.4, 1.65, 2.1, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.75, 2.1, 1.2, 1.6, 0), dos = s.entre(0.5, 2, 4.2, 0, 1.3, 0, 0.2, 1.9, 3.6, 0, 1.3, 0),
                santo = s.entre(-4.4, 2.2, -1.5, -2.3, 1.85, 1.4, -4.3, 2.1, -1.2, -2.4, 1.85, 1.5);
        Santo[] e = new Santo[1];
        Paso prueba = toma(santo, 26, "espalda.5.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.3, 0.3, -2.8, 2));
        for (int i = 1; i <= 5; i++) {
            int k = i;
            prueba.al(20 + i * 8, m -> {
                e[0].girar(-k * 36, 8);
                sonarles(m, SoundEvents.GRINDSTONE_USE, 0.5F, 0.5F + k * 0.03F);
            });
        }
        return Escena.de("sexto.estatuas",
                toma(nave, 10, "espalda.1.daniel").negro(12, 0).alEmpezar(m -> {
                    alFrente(m, s, 1.2);
                    e[0] = new Santo(c, m, s.p(-2.8, 0, 2), 0);
                    sonarles(m, SoundEvents.GRINDSTONE_USE, 0.6F, 0.5F);
                }),
                toma(aDavid, 8, "espalda.2.david"),
                toma(nave, 8, "espalda.3.daniel"),
                toma(aDavid, 12, "espalda.4.david"),
                prueba,
                toma(dos, 12, "espalda.6.urraca").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0)),
                toma(aDaniel, 8, "espalda.7.daniel"),
                toma(aDavid, 12, "espalda.8.david").alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, 0, -1.2, 0)),
                // y cuando vuelve a mirar, se ha tapado la cara
                toma(santo, 14, "espalda.9.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.3, 0.3, -2.8, 2);
                    e[0].taparse(0);
                    sonarles(m, SoundEvents.BELL_RESONATE, 0.6F, 0.6F);
                }),
                toma(dos, 26, "espalda.10.david").negro(0, 12).alEmpezar(m -> alFrente(m, s, 1.2)));
    }

    // --- 3. El que contó las habas -----------------------------------------------------------------------------------

    private static Escena beltran(Circulo c) {
        // el arcón queda en medio; él, al otro lado
        Plato s = new Plato(c, "sacristia", 0, 4);
        Vec3 el = s.p(0, 0, 3.7);
        Plano todos = s.entre(3.8, 2.8, -3.4, 0, 1.2, 1.6, 3, 2.5, -2.8, 0, 1.2, 2), aEl = s.entre(0.7, 1.9, 0.9, 0, 1.45, 3.7, 0.5, 1.85, 1.3, 0, 1.45, 3.7), aDaniel = s.fijo(0.2, 1.65, 1.9, -1.2, 1.45, -0.2), aDavid = s.fijo(-0.2, 1.75, 1.9, 1.2, 1.6, -0.2),
                dos = s.entre(0.4, 2.1, 2.9, 0, 1.4, -0.2, 0.2, 2, 2.5, 0, 1.4, -0.2), papel = s.entre(-0.5, 2.5, 1, 0, 1, 2.4, -0.3, 2.2, 1.3, 0, 1, 2.4), espalda = s.fijo(1.6, 1.9, 1, 0, 1.35, 3.6), huye = s.entre(-3, 2.4, 0, 3, 1.2, 3, -2.6, 2.3, 0, 9, 1.4, 0);
        Predicate<Memoria> si = fue(BELTRAN, PERDONAR), no = fue(BELTRAN, DEJAR), medias = fue(BELTRAN, Paso.DESACUERDO);
        Predicate<Memoria> sabe = d -> firmo(c.progreso(), SEPULTURERO), nada = sabe.negate();
        Vecino[] v = new Vecino[1];
        List<Display> cadenas = new ArrayList<>();
        return Escena.de(BELTRAN,
                toma(aEl, 8, "haba.1.beltran").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, -0.2, 0, 3.7);
                    s.colocar(m, CAMPANERO, 1.2, -0.2, 0, 3.7);
                    v[0] = EscenasSegundo.hallar(c, Quien.BELTRAN, el, s.p(0, 0, 0));
                    v[0].setPos(el);
                    v[0].encarar(s.p(0, 0, 0));
                    v[0].postura(Postura.TRABAJANDO);
                    for (int l = -1; l <= 1; l += 2) for (int i = 0; i < 2; i++) cadenas.add(cosa(c, m, s.p(l * 0.42, 0.55 + i * 0.18, 2.75 + i * 0.4), Blocks.CHAIN.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z), 0.5F, 0.5F, 0.5F));
                    sonarles(m, SoundEvents.CHAIN_STEP, 1.4F, 0.6F);
                }),
                toma(aDaniel, 6, "haba.2.daniel"),
                toma(aEl, 10, "haba.3.beltran"),
                toma(aDavid, 6, "haba.4.david"),
                toma(aEl, 10, "haba.5.beltran").alEmpezar(m -> escribe(m)),
                toma(todos, 12, "haba.6.urraca"),
                // solo Daniel está en el lado desde el que se lee
                aparte(papel, espalda, new String[] {"haba.7.nadie", "haba.8.nadie"}, "haba.9.beltran", "haba.10.david").alEmpezar(m -> escribe(m)).al(50, m -> escribe(m)).al(90, m -> escribe(m)),
                toma(aEl, 6, "haba.11.beltran").alEmpezar(m -> v[0].postura(Postura.DE_PIE)),
                toma(aEl, 10, "haba.12.beltran"),
                toma(aDavid, 6, "haba.13.david"),
                toma(aEl, 1, "haba.14.beltran"),
                // antes de que nadie más pueda hablar
                toma(aDaniel, 22, "haba.15.daniel").alEmpezar(m -> {
                    sonarles(m, SoundEvents.BELL_RESONATE, 0.8F, 0.5F);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.6F);
                }),
                toma(aDavid, 8, "haba.16.david").cuando(nada).alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, -0.2, -1.2, -0.2)),
                toma(aDaniel, 12, "haba.17.daniel").cuando(nada),
                toma(aDavid, 8, "haba.18.david").cuando(sabe).alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, -0.2, -1.2, -0.2)),
                toma(aDaniel, 14, "haba.19.daniel").cuando(sabe),
                toma(aEl, 12, "haba.20.beltran").alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, -0.2, 0, 3.7)),
                toma(todos, 10, "haba.21.urraca"),
                Paso.acuerdo(BELTRAN, texto(BELTRAN), new Opcion(PERDONAR, texto(BELTRAN + "." + PERDONAR)), new Opcion(DEJAR, texto(BELTRAN + "." + DEJAR))).con(Vista.de(aEl)),

                // se lo perdonan
                toma(aDavid, 10, "haba.22.david").cuando(si),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 34)).libre().con(Vista.de(todos)).cuando(si).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -0.9, 0.9, -0.4, 3);
                    s.colocar(m, CAMPANERO, 0.9, 0.9, 0.4, 3);
                    los(m, Movimiento.SUJETAR);
                    sonarles(m, SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
                }),
                toma(aEl, 8, "haba.23.beltran").cuando(si).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    s.colocar(m, SEPULTURERO, -1.2, -0.2, 0, 3.7);
                    s.colocar(m, CAMPANERO, 1.2, -0.2, 0, 3.7);
                    sueltan(m, cadenas, s.p(0, 0.8, 2.9));
                }),
                toma(todos, 8, "haba.24.daniel").cuando(si),
                toma(aEl, 6, "haba.25.beltran").cuando(si),
                toma(todos, 14, "haba.26.david").cuando(si),
                Paso.toma(50).con(Vista.de(todos)).cuando(si).al(8, m -> seVa(m, v[0], 1.1F)),
                toma(dos, 24, "haba.27.urraca").cuando(si).negro(0, 10).alEmpezar(m -> enBucle(m, s)),

                // ahí se queda
                toma(aDavid, 12, "haba.28.david").cuando(no),
                toma(aEl, 12, "haba.29.beltran").cuando(no),
                toma(aDaniel, 10, "haba.30.daniel").cuando(no),
                toma(aEl, 8, "haba.31.beltran").cuando(no),
                Paso.toma(60).negro(0, 14).con(Vista.de(papel)).cuando(no).alEmpezar(m -> {
                    v[0].postura(Postura.TRABAJANDO);
                    escribe(m);
                }).al(26, m -> escribe(m)).al(44, m -> escribe(m)),

                // cada uno una cosa, y no hace falta ninguna
                toma(dos, 10, "haba.32.urraca").cuando(medias).alEmpezar(m -> enBucle(m, s)),
                toma(aEl, 10, "haba.33.beltran").cuando(medias),
                Paso.toma(30).con(Vista.de(espalda)).cuando(medias).al(6, m -> sueltan(m, cadenas, s.p(0, 0.8, 2.9))),
                toma(aDaniel, 6, "haba.34.daniel").cuando(medias).alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, -0.2, 0, 3.7)),
                toma(aEl, 16, "haba.35.beltran").cuando(medias),
                toma(huye, 34, "haba.36.david").cuando(medias).alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 1.2, -0.8, 9, 0);
                    v[0].andar(0.26, s.p(3.4, 0, 3.4), s.p(5, 0, 0.6), s.p(13, 0, 0));
                    sonarles(m, SoundEvents.CHAIN_STEP, 1.2F, 0.9F);
                }),
                toma(todos, 26, "haba.37.daniel").negro(0, 12).cuando(medias).alEmpezar(m -> v[0].discard()));
    }

    /** De cara el uno al otro, a este lado del arcón. */
    private static void enBucle(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.2, -0.2, 1.2, -0.2);
        s.colocar(m, CAMPANERO, 1.2, -0.2, -1.2, -0.2);
    }

    private static void escribe(Marcha m) { sonarles(m, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 0.7F, 0.8F); }

    private static void sueltan(Marcha m, List<Display> cadenas, Vec3 p) {
        cadenas.forEach(Display::discard);
        sonarles(m, SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
        for (Hermano h : DOS) motas(m, h, ParticleTypes.WAX_OFF, p, 14, 0.4, 0.2, 0.5);
    }

    // --- 4. Dentro de los moldes ----------------------------------------------------------------------------------------

    private static void gotea(Marcha m, Vec3 p) { for (Hermano h : DOS) motas(m, h, ParticleTypes.FALLING_HONEY, p.add(0, 1.2, 0), 26, 0.35, 0.5, 0); }

    private static Escena molde(Circulo c) {
        Plato s = new Plato(c, "cereria", 13, -5);
        Vec3 ella = s.p(0, 0, 2.4);
        Plano todos = s.entre(0, 2.9, -4.4, 0, 1.4, 2.4, 0, 2.6, -3.6, 0, 1.4, 2.4), aElla = s.entre(0.5, 1.7, 0, 0, 1.4, 2.4, 0.4, 1.65, 0.4, 0, 1.4, 2.4), aDaniel = s.fijo(0.2, 1.6, 1.4, -1.2, 1.45, -0.6), aDavid = s.fijo(-0.2, 1.7, 1.4, 1.2, 1.6, -0.6);
        Vecino[] v = new Vecino[1];
        return Escena.de("sexto.molde",
                toma(todos, 12, "cera.1.brianda").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, -0.6, 0, 2.4);
                    s.colocar(m, CAMPANERO, 1.2, -0.6, 0, 2.4);
                    v[0] = c.utileria(Compania.vecino(c, Quien.MUJER, ella, s.p(0, 0, -1), Postura.DE_PIE));
                    gotea(m, ella);
                    sonarles(m, SoundEvents.HONEY_BLOCK_BREAK, 1.4F, 0.6F);
                }),
                toma(aDaniel, 6, "cera.2.daniel"),
                toma(aElla, 12, "cera.3.brianda").alEmpezar(m -> gotea(m, ella)),
                toma(aDavid, 6, "cera.4.david"),
                toma(aElla, 12, "cera.5.brianda"),
                toma(aDaniel, 6, "cera.6.daniel"),
                toma(aElla, 14, "cera.7.brianda"),
                toma(aElla, 16, "cera.8.brianda").alEmpezar(m -> gotea(m, ella)),
                toma(todos, 26, "cera.9.brianda").negro(0, 10));
    }

    private static Escena hermanas(Circulo c) {
        Plato s = new Plato(c, "cereria", -13, 5);
        Vec3 una = s.p(1.1, 0, 0.9), otra = s.p(-0.2, 0, 2.4);
        Plano todos = s.entre(0.1, 3.1, -5.4, 0.4, 1.3, 1.8, 0.1, 2.8, -4.6, 0.4, 1.3, 1.8), aOlalla = s.fijo(1, 1.7, 0.1, -0.2, 1.4, 2.4), aBrianda = s.fijo(-0.6, 1.7, 2.3, 1.1, 1.4, 0.9), ellas = s.entre(-2.6, 1.8, -0.4, 0.4, 1.3, 1.7, -2.3, 1.7, -0.1, 0.4, 1.3, 1.7),
                ellos = s.entre(-0.5, 2, 1.2, 0, 1.3, -1.8, -0.4, 1.9, 0.8, 0, 1.3, -1.8);
        Predicate<Memoria> ambos = d -> firmo(c.progreso(), SEPULTURERO) && firmo(c.progreso(), CAMPANERO), no = ambos.negate();
        Vecino[] v = new Vecino[2];
        return Escena.de("sexto.hermanas",
                toma(todos, 14, "hermanas.1.olalla").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.5, -1.8, -0.2, 2.4);
                    s.colocar(m, CAMPANERO, 1.5, -1.8, -0.2, 2.4);
                    // la que se quedó junto a su molde viene a este
                    v[0] = EscenasSegundo.hallar(c, Quien.MUJER, c.en("cereria", 13, 0, -3), una);
                    v[0].setPos(una);
                    v[0].encarar(otra);
                    v[1] = c.utileria(Compania.vecino(c, Quien.MUJER, otra, una, Postura.DE_PIE));
                    gotea(m, otra);
                    sonarles(m, SoundEvents.HONEY_BLOCK_BREAK, 1.4F, 0.6F);
                }),
                toma(aBrianda, 12, "hermanas.2.brianda"),
                toma(aOlalla, 6, "hermanas.3.olalla"),
                toma(aBrianda, 24, "hermanas.4.brianda"),
                toma(aOlalla, 18, "hermanas.5.olalla").alEmpezar(m -> gotea(m, otra)),
                toma(aBrianda, 8, "hermanas.6.brianda"),
                toma(aOlalla, 8, "hermanas.7.olalla"),
                toma(ellas, 8, "hermanas.8.brianda"),
                toma(ellas, 16, "hermanas.9.olalla"),
                // y los otros dos, mirando al suelo
                Paso.toma(44).con(Vista.de(ellos)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.5, -1.8, -1.9, -0.6);
                    s.colocar(m, CAMPANERO, 1.5, -1.8, 1.9, -0.6);
                    los(m, Movimiento.INCLINARSE);
                }),
                toma(ellos, 10, "hermanas.10.urraca"),
                toma(ellos, 6, "hermanas.11.david").cuando(no).alEmpezar(m -> los(m, Movimiento.NINGUNO)),
                toma(ellos, 14, "hermanas.12.daniel").cuando(no),
                toma(ellos, 8, "hermanas.13.daniel").cuando(ambos).alEmpezar(m -> los(m, Movimiento.NINGUNO)),
                toma(ellos, 16, "hermanas.14.david").cuando(ambos),
                Paso.toma(70).negro(0, 12).con(Vista.de(todos)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.5, -1.8, -0.2, 2.4);
                    s.colocar(m, CAMPANERO, 1.5, -1.8, -0.2, 2.4);
                    v[0].andar(0.05, otra.add(0.62, 0, -0.5));
                }).al(26, m -> {
                    seVa(m, v[0], 1);
                    seVa(m, v[1], 1.2F);
                }));
    }

    // --- 5. Cada uno, lo que lee --------------------------------------------------------------------------------------------

    /** Tres letras de luz en la losa. Se mira hacia +X, así que se lee de -Z a +Z. */
    private static final class Letras {
        private static final float GRUESO = 0.17F, HONDO = 0.05F;
        private final Display[] trazos = new Display[8];
        /** Dónde empieza (z, y), lo que mide (z, y) y lo que se inclina cada trazo; los dos primeros son de la L; los tres siguientes, de la U, y el resto, de la Z. */
        private static final float[][] FORMA = {{-2.1F, 1.6F, GRUESO, 1.6F, 0}, {-2.1F, 1.6F, 0.95F, GRUESO, 0}, {-0.7F, 1.6F, GRUESO, 1.6F, 0}, {-0.7F, 1.6F, 0.95F, GRUESO, 0}, {0.08F, 1.6F, GRUESO, 1.6F, 0},
                {0.7F, 1.6F, 0.95F, GRUESO, 0}, {0.7F, 3.03F, 0.95F, GRUESO, 0}, {0.72F, 1.68F, GRUESO, 1.62F, 0.5F}};
        private static final int[] DESDE = {0, 2, 5, 8};

        Letras(Circulo c, Marcha m, Vec3 pared) {
            for (int i = 0; i < trazos.length; i++) {
                trazos[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, pared, Blocks.OCHRE_FROGLIGHT.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 15));
                poner(i, 0.001F, 0);
            }
            // donde falta lo demás, la piedra está arrancada
            float[][] roto = {{2F, 1.5F, 0.5F, 0.9F}, {2.3F, 2.1F, 0.6F, 0.8F}, {1.95F, 2.7F, 0.7F, 0.6F}};
            for (float[] r : roto) c.utileria(Atrezo.bloque(m.mundo, pared, Blocks.BLACKSTONE.defaultBlockState(), new Vector3f(-0.03F, r[1], r[0]), new Vector3f(0.04F, r[3], r[2])));
        }

        private void poner(int i, float parte, int ticks) {
            float[] f = FORMA[i];
            Quaternionf q = new Quaternionf().rotateX(f[4]);
            Atrezo.mover(trazos[i], new Vector3f(-HONDO, f[1], f[0]), q, new Vector3f(HONDO * parte + 0.01F, f[2] < f[3] ? f[3] * parte : f[3] * Math.min(1, parte * 20), f[2] < f[3] ? f[2] * Math.min(1, parte * 20) : f[2] * parte), ticks);
        }

        void encender(int letra) { for (int i = DESDE[letra]; i < DESDE[letra + 1]; i++) poner(i, 1, 14); }
        void apagar() { for (int i = 0; i < trazos.length; i++) poner(i, 0.001F, 10); }
    }

    /** En una pared, Daniel lee media palabra; en la otra punta, David lee la suya entera. */
    private static Escena losa(Circulo c) {
        Plato d = new Plato(c, "columbario", 15, 6), o = new Plato(c, "osario", 0, 0);
        Vec3 pared = d.p(3.49, 0, 0);
        Plano llega = d.entre(-3.4, 2.4, -2.6, 3.4, 2, 0, -2.6, 2.3, -2, 3.4, 2.2, 0), muro = d.entre(0.7, 2.3, -0.2, 3.4, 2.35, -0.2, 1, 2.3, -0.2, 3.4, 2.35, -0.2), aDaniel = d.fijo(1.7, 1.7, 0.7, -0.6, 1.5, -0.4), roto = d.entre(0.6, 2.4, 0.9, 3.4, 2.4, 2, 1, 2.4, 1.3, 3.4, 2.4, 2.2);
        Plano entra = o.entre(3, 2.3, -3, 0, 1.2, 5, 2.2, 2.1, -2, 0, 1.2, 5), hueco = o.entre(0.8, 1.8, 1.6, 0, 1.4, 5.4, 0.5, 1.75, 2.2, 0, 1.45, 5.4), nombre = o.entre(0.2, 1.9, 3, 0, 1.85, 5.4, 0.1, 1.9, 3.5, 0, 1.85, 5.4), aDavid = o.fijo(0.9, 1.75, 4.4, -0.3, 1.6, 2.4);
        Letras[] l = new Letras[1];
        Paso lee = aparte(muro, nombre, new String[] {"losa.3.daniel"}, "nicho.4.nadie");
        Paso luz = Paso.toma(78).con(Vista.de(muro), com.nueveabismos.escena.Lectura.en(Vista.de(hueco), 8, "nicho.3.nadie"));
        for (int i = 0; i < 3; i++) {
            int k = i;
            luz.al(8 + i * 20, m -> {
                l[0].encender(k);
                sonarle(m, SEPULTURERO, SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.6F + k * 0.15F);
            });
        }
        return Escena.de("sexto.losa",
                Paso.toma(46).negro(12, 0).con(Vista.de(llega), Vista.de(entra)).alEmpezar(m -> {
                    d.colocar(m, SEPULTURERO, -0.6, -0.4, 6, 0);
                    o.colocar(m, CAMPANERO, -0.3, 2.4, 0, 6);
                    l[0] = new Letras(c, m, pared);
                    nicho(c, m, o);
                    sonarle(m, SEPULTURERO, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.6F);
                    sonarle(m, CAMPANERO, SoundEvents.BONE_BLOCK_STEP, 1, 0.7F);
                }).al(14, m -> motas(m, SEPULTURERO, ParticleTypes.SOUL_FIRE_FLAME, d.p(3.1, 1.6, 0), 30, 0.3, 0.7, 0.01)),
                aparte(llega, entra, new String[] {"losa.1.daniel", "losa.2.nadie"}, "nicho.1.david", "nicho.2.david"),
                luz,
                lee,
                aparte(aDaniel, aDavid, new String[] {"losa.4.urraca", "losa.5.daniel"}, "nicho.5.david"),
                aparte(aDaniel, nombre, new String[] {"losa.6.urraca"}, "nicho.6.nadie"),
                aparte(roto, aDavid, new String[] {"losa.7.nadie", "losa.8.daniel"}, "nicho.7.david"),
                Paso.toma(60).negro(0, 14).con(Vista.de(muro), Vista.de(hueco)).al(16, m -> {
                    l[0].apagar();
                    sonarle(m, SEPULTURERO, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
                    sonarle(m, CAMPANERO, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
                }));
    }

    /** Un hueco por estrenar, con su lápida y dos velas. */
    private static void nicho(Circulo c, Marcha m, Plato o) {
        double z = 5.9;
        cosa(c, m, o.p(0, 0, z), Blocks.TUFF_BRICKS, 3, 2.8F, 0.9F);
        cosa(c, m, o.p(0, 0.55, z - 0.02), Blocks.BLACK_CONCRETE, 1.9F, 0.85F, 0.9F);
        cosa(c, m, o.p(0, 1.5, z - 0.04), Blocks.POLISHED_DEEPSLATE, 2.3F, 0.85F, 0.9F);
        cosa(c, m, o.p(0, 0.45, z - 0.15), Blocks.CHISELED_DEEPSLATE, 2.3F, 0.1F, 1);
        for (int l = -1; l <= 1; l += 2) Atrezo.alumbrar(cosa(c, m, o.p(l * 1.15, 0, z - 0.9), Registros.CIRIO.get().de(Direction.NORTH, 0), 0.8F, 0.8F, 0.8F), 14);
        letra(c, m, o.p(0, 1.95, z - 0.52), "sexto.nicho.nombre", 0.3F, false);
        letra(c, m, o.p(0, 1.66, z - 0.52), "sexto.nicho.fecha", 0.25F, true);
    }

    private static void letra(Circulo c, Marcha m, Vec3 p, String clave, float talla, boolean tachada) {
        var t = texto(clave).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz")));
        c.utileria(Atrezo.letrero(m.mundo, p, tachada ? t.withStyle(ChatFormatting.STRIKETHROUGH) : t, 180, talla, 0xD8CDB4));
    }

    // --- 6. Medio nombre ------------------------------------------------------------------------------------------------------

    private static Escena medio(Circulo c) {
        Plato s = new Plato(c, "columbario", 0, 12);
        Plano dos = s.entre(0.3, 2.1, -4.2, 0, 1.4, 0, 0.1, 2, -3.4, 0, 1.4, 0), aDaniel = s.fijo(0, 1.65, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(0, 1.75, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> cuenta = dice(LUZ, SEPULTURERO, Paso.CONTAR), calla = dice(LUZ, SEPULTURERO, Paso.CALLAR), miente = dice(LUZ, SEPULTURERO, Paso.MENTIR);
        List<Opcion> que = new ArrayList<>();
        for (String q : List.of(Paso.CONTAR, Paso.CALLAR, Paso.MENTIR)) que.add(new Opcion(q, texto(LUZ + "." + q)));
        return Escena.de(LUZ,
                toma(dos, 8, "medio.1.david").negro(12, 0).alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDaniel, 10, "medio.2.daniel"),
                toma(aDavid, 10, "medio.3.david"),
                Paso.contar(LUZ, Map.of(SEPULTURERO, new Duda(texto(LUZ), que))).con(Vista.de(dos)),
                toma(aDaniel, 12, "medio.4.daniel").cuando(cuenta),
                toma(aDavid, 10, "medio.5.david").cuando(cuenta),
                toma(dos, 14, "medio.6.urraca").cuando(cuenta).alEmpezar(m -> {
                    sonarles(m, SoundEvents.BELL_RESONATE, 0.8F, 0.5F);
                    for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, s.p(0, 1.4, 0), 40, 1.6, 0.8, 0.02);
                }),
                toma(aDavid, 12, "medio.7.david").cuando(cuenta),
                toma(aDaniel, 6, "medio.8.daniel").cuando(cuenta),
                toma(aDavid, 16, "medio.9.david").cuando(cuenta),
                toma(aDaniel, 26, "medio.10.daniel").cuando(cuenta.and(d -> !Confesionario.dijo(d, SEPULTURERO))),
                // si ya sabe quién la cambió, sabe qué día es ese
                toma(aDavid, 10, "medio.19.david").cuando(cuenta.and(d -> Confesionario.dijo(d, SEPULTURERO))),
                toma(aDaniel, 26, "medio.20.daniel").cuando(cuenta.and(d -> Confesionario.dijo(d, SEPULTURERO))),
                toma(aDaniel, 4, "medio.11.daniel").cuando(calla),
                toma(dos, 1, "medio.12.urraca").cuando(calla),
                toma(aDaniel, 12, "medio.13.daniel").cuando(calla),
                toma(aDavid, 24, "medio.14.david").cuando(calla),
                toma(aDaniel, 14, "medio.15.daniel").cuando(miente),
                toma(dos, 10, "medio.16.urraca").cuando(miente),
                toma(aDavid, 12, "medio.17.david").cuando(miente),
                toma(aDaniel, 24, "medio.18.daniel").cuando(miente),
                Paso.toma(24).negro(0, 10).con(Vista.de(dos)).alEmpezar(m -> alFrente(m, s, 1.1)));
    }

    // --- 7. Dos sitios vacíos --------------------------------------------------------------------------------------------------

    private static Escena rezo(Circulo c) {
        Plato s = new Plato(c, "nave_mayor", 0, 22);
        Plano nave = s.entre(0, 5, 8, 0, 1.4, -6, 0, 4, 6.6, 0, 1.4, -6), sitios = s.entre(0.3, 2.6, -3.4, 0, 0.6, 1.6, 0.2, 2.4, -2.8, 0, 0.6, 1.6), aDaniel = s.fijo(0.3, 1.65, 2.2, -1.2, 1.45, 0), aDavid = s.fijo(-0.3, 1.75, 2.2, 1.2, 1.6, 0),
                frente = s.entre(0, 2.7, 5.2, 0, 0.9, 1.4, 0, 2.5, 4.8, 0, 0.9, 1.4), fondo = s.entre(0, 2.2, 5.4, 0, 1.6, -8, 0, 2.4, 6.2, 0, 2.6, -20);
        Predicate<Memoria> iguales = d -> d.decision(REZO, SEPULTURERO).equals(d.decision(REZO, CAMPANERO)), elPor = dice(REZO, CAMPANERO, HERMANO), elTodos = dice(REZO, CAMPANERO, PUEBLO), alguno = dice(REZO, SEPULTURERO, NADA).or(dice(REZO, CAMPANERO, NADA));
        return Escena.de(REZO,
                Paso.toma(60).negro(14, 0).con(Vista.de(nave)).alEmpezar(m -> {
                    alFrente(m, s, 1.2);
                    for (int l = -1; l <= 1; l += 2) {
                        cosa(c, m, s.p(l * 1.2, 0, 1.7), Blocks.RED_WOOL, 0.95F, 0.16F, 0.8F);
                        cosa(c, m, s.p(l * 1.2, 0, 2.7), Blocks.DARK_OAK_PLANKS, 1.3F, 0.75F, 0.22F);
                    }
                    sonarles(m, SoundEvents.BELL_RESONATE, 1, 0.5F);
                }),
                toma(sitios, 8, "rezo.1.daniel"),
                toma(aDavid, 8, "rezo.2.david"),
                toma(sitios, 12, "rezo.3.daniel"),
                toma(aDavid, 10, "rezo.4.david"),
                toma(nave, 12, "rezo.5.urraca"),
                Paso.toma(40).con(Vista.de(frente)).alEmpezar(m -> arrodillar(m, s)),
                Paso.secreto(REZO, NADA, texto(REZO), new Opcion(HERMANO, texto(REZO + "." + HERMANO)), new Opcion(PUEBLO, texto(REZO + "." + PUEBLO)), new Opcion(NADA, texto(REZO + "." + NADA))).con(Vista.de(frente)).alEmpezar(m -> arrodillar(m, s)),
                toma(aDaniel, 6, "rezo.6.daniel").cuando(iguales.and(elPor)).alEmpezar(m -> dePie(m, s)),
                toma(aDavid, 6, "rezo.7.david").cuando(iguales.and(elPor)),
                toma(aDaniel, 18, "rezo.8.daniel").cuando(iguales.and(elPor)),
                toma(aDavid, 8, "rezo.9.david").cuando(iguales.and(elTodos)).alEmpezar(m -> dePie(m, s)),
                toma(aDaniel, 18, "rezo.10.daniel").cuando(iguales.and(elTodos)),
                toma(aDaniel, 6, "rezo.11.daniel").cuando(iguales.and(elPor.or(elTodos).negate())).alEmpezar(m -> dePie(m, s)),
                toma(aDavid, 6, "rezo.12.david").cuando(iguales.and(elPor.or(elTodos).negate())),
                toma(aDaniel, 18, "rezo.13.daniel").cuando(iguales.and(elPor.or(elTodos).negate())),
                toma(frente, 20, "rezo.14.urraca").cuando(iguales.negate().and(alguno.negate())).alEmpezar(m -> dePie(m, s)),
                toma(frente, 20, "rezo.15.urraca").cuando(iguales.negate().and(alguno)).alEmpezar(m -> dePie(m, s)),
                // al fondo contesta alguien
                toma(fondo, 24, "rezo.16.nadie").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, -8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, -8);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.5F);
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.5F);
                }),
                toma(aDavid, 6, "rezo.17.david").alEmpezar(m -> enfrente(m, s, 1.2)),
                toma(aDaniel, 30, "rezo.18.daniel").negro(0, 12));
    }

    private static void arrodillar(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.2, 1.4, -1.2, 9);
        s.colocar(m, CAMPANERO, 1.2, 1.4, 1.2, 9);
        los(m, Movimiento.INCLINARSE);
        sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1, 0.7F);
    }

    private static void dePie(Marcha m, Plato s) {
        los(m, Movimiento.NINGUNO);
        enfrente(m, s, 1.2);
    }
}
