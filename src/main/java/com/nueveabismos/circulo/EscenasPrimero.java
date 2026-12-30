package com.nueveabismos.circulo;

import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Hondovalle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del primer círculo; los textos, en {@code primero/textos.txt}. */
final class EscenasPrimero {
    /** A oscuras, lo que tarda en llegar un sitio lejano; y lo que duran las dos visiones, que es lo mismo para los dos. */
    static final int CARGA = 40;
    private static final int VISION = 800;
    static final Hermano[] DOS = {SEPULTURERO, CAMPANERO};
    static final String CONTAR = Paso.CONTAR, CALLAR = Paso.CALLAR, MENTIR = Paso.MENTIR;

    private EscenasPrimero() {}

    static void apuntar() {
        Ganchos.escena("primero.llegada", EscenasPrimero::llegada);
        Ganchos.escena("primero.cola", EscenasPrimero::cola);
        Ganchos.escena("primero.rodrigo", EscenasPrimero::rodrigo);
        Ganchos.escena("primero.muro", EscenasPrimero::muro);
        Ganchos.escena("primero.hoja", EscenasPrimero::hoja);
        Ganchos.escena("primero.firma", c -> new Cierre(c).escena());
        // «java urraca sala x z»: se la ve ahí desde lejos, antes de hablar con ella
        Ganchos.accion("urraca", () -> new Ganchos.Accion() {
            private Vec3 p;
            @Override public boolean alInstante() { return true; }
            @Override public void empezar(Circulo c, List<String> d) { p = c.en(d.get(0), Integer.parseInt(d.get(1)), 0.5, Integer.parseInt(d.get(2))); }
            @Override
            public boolean tick(Circulo c, List<ServerPlayer> todos) {
                c.compania().poner(c, Quien.URRACA, p, p.add(-3, 0, 0), Postura.SENTADO).mirar(todos.get(0));
                return true;
            }
        });
    }

    // --- Ayudas ------------------------------------------------------------------------------------

    /** Sitios y planos medidos desde un punto de una sala. */
    record Plato(Circulo c, String sala, double x, double z) {
        Vec3 p(double a, double alto, double b) { return c.en(sala, x + a, alto, z + b); }
        Plano fijo(double... d) { return Plano.fijo(p(d[0], d[1], d[2]), p(d[3], d[4], d[5])); }
        Plano entre(double... d) { return Plano.entre(p(d[0], d[1], d[2]), p(d[3], d[4], d[5]), p(d[6], d[7], d[8]), p(d[9], d[10], d[11])); }
        void colocar(Marcha m, Hermano h, double a, double b, double miraA, double miraB) { m.colocar(h, p(a, 0, b), p(miraA, 0, miraB)); }
    }

    static Paso negro(int ticks) { return Paso.toma(ticks).negro(ticks * 20, 0); }
    static void los(Marcha m, Movimiento que) { for (Hermano h : DOS) m.representar(h, que); }
    static void sonarles(Marcha m, SoundEvent s, float volumen, float tono) { for (Hermano h : DOS) sonarle(m, h, s, volumen, tono); }
    /** Solo lo oye uno. */
    static void sonarle(Marcha m, Hermano h, SoundEvent s, float volumen, float tono) { m.jugador(h).playNotifySound(s, SoundSource.BLOCKS, volumen, tono); }
    static void motas(Marcha m, Hermano h, ParticleOptions que, Vec3 p, int cuantas, double ancho, double alto, double prisa) {
        m.mundo.sendParticles(m.jugador(h), que, true, p.x, p.y, p.z, cuantas, ancho, alto, ancho, prisa);
    }
    static Component texto(String clave) { return Component.translatable("escena.nueveabismos." + clave); }

    /** Contarlo, callarlo o mentir: la misma pregunta para los dos, y ninguno ve la respuesta del otro. */
    private static Paso contar(String id) {
        Duda d = new Duda(texto("primero.contar"), List.of(new Opcion(CONTAR, texto("primero.contar.si")), new Opcion(CALLAR, texto("primero.contar.no")), new Opcion(MENTIR, texto("primero.contar.miente"))));
        return Paso.contar(id, Map.of(SEPULTURERO, d, CAMPANERO, d));
    }

    // --- 1. El fondo de la fosa ------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "fondo", 0, -3);
        Plano dos = s.entre(3.4, 5.5, 4.5, 0, 0.3, 0, 2.6, 3.4, 3.6, 0, 0.6, 0), aDaniel = s.fijo(0.6, 1.75, 2.1, -1.1, 1.35, 0), aDavid = s.fijo(-0.6, 1.85, 2.1, 1.2, 1.5, 0);
        return Escena.de("primero.llegada",
                negro(50).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, 6);
                    s.colocar(m, CAMPANERO, 1.2, 0.3, 1.2, 6);
                    los(m, Movimiento.DORMIDO);
                }).al(16, m -> {
                    sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.4F, 0.6F);
                    sonarles(m, SoundEvents.ROOTED_DIRT_BREAK, 1.4F, 0.5F);
                }).al(26, m -> sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.4F, 0.5F)),
                Paso.toma(80).negro(50, 0).con(Vista.de(dos)).al(40, m -> m.representar(CAMPANERO, Movimiento.DESPIERTO)).al(56, m -> m.representar(SEPULTURERO, Movimiento.DESPIERTO)),
                toma(s.fijo(0.1, 2.6, 1.6, 0, 0.3, -0.6), 16, "llegada.1.daniel", "llegada.2.david", "llegada.3.daniel", "llegada.4.david"),
                Paso.toma(30).con(Vista.de(dos)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, 0.4, 1.2);
                    s.colocar(m, CAMPANERO, 1.2, 0.2, -0.4, 1.4);
                    los(m, Movimiento.NINGUNO);
                }),
                toma(s.entre(0, 1.6, -3.6, 0, 3, 6, 0, 1.6, -4.2, 0, 20, 4), 14, "llegada.5.david", "llegada.6.daniel"),
                // con el frío, a uno se le ve el aliento
                toma(aDavid, 12, "llegada.7.david").al(8, m -> aliento(m, s)).al(38, m -> aliento(m, s)),
                toma(aDaniel, 22, "llegada.8.daniel"),
                toma(s.fijo(3.2, 2.4, -4, -0.4, 1.4, 1.5), 20, "llegada.9.david"));
    }

    private static void aliento(Marcha m, Plato s) { for (Hermano h : DOS) motas(m, h, ParticleTypes.CLOUD, s.p(1.05, 1.5, 0.75), 2, 0.04, 0.03, 0.005); }

    // --- 2. La cola ---------------------------------------------------------------------------------------

    private static Escena cola(Circulo c) {
        Plato s = new Plato(c, "llano", 0, -14);
        Vec3 ella = s.p(3, 0.5, 0);
        Plano todos = s.entre(-2.6, 2.9, -4.6, 1.4, 1.1, 0, -1.8, 2.4, -3.8, 1.6, 1.1, 0), aElla = s.fijo(0.7, 1.7, -0.7, 3, 1.25, 0), cerca = s.entre(1.1, 1.6, 0.5, 3, 1.35, 0, 1.5, 1.55, 0.4, 3, 1.4, 0),
                aDaniel = s.fijo(2.2, 1.5, -0.4, 0, 1.45, -0.9), aDavid = s.fijo(2.2, 1.6, 0.4, 0, 1.6, 0.9);
        return Escena.de("primero.cola",
                toma(todos, 16, "cola.1.urraca").negro(10, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 0, -0.9, 3, 0);
                    s.colocar(m, CAMPANERO, 0, 0.9, 3, 0);
                    c.compania().poner(c, Quien.URRACA, ella, s.p(0, 0, 0), Postura.SENTADO).mirar(m.jugador(SEPULTURERO));
                }),
                toma(aDaniel, 8, "cola.2.daniel"),
                toma(aElla, 8, "cola.3.urraca").alEmpezar(m -> c.compania().quien().mirar(m.jugador(CAMPANERO))),
                toma(aElla, 6, "cola.4.urraca"),
                toma(aDavid, 8, "cola.5.david"),
                toma(aElla, 20, "cola.6.urraca"),
                toma(aDaniel, 14, "cola.7.daniel").alEmpezar(m -> c.compania().quien().mirar(m.jugador(SEPULTURERO))),
                toma(cerca, 16, "cola.8.urraca", "cola.9.urraca"),
                toma(cerca, 12, "cola.10.urraca", "cola.11.urraca"),
                // los dos apartan la vista a la vez, y ninguno ve al otro hacerlo
                Paso.toma(70).con(Vista.de(s.entre(1.9, 1.7, 0, 0, 1.5, 0, 2.3, 1.7, 0, 0, 1.5, 0))).al(18, m -> {
                    s.colocar(m, SEPULTURERO, 0, -0.9, 1.6, -4);
                    s.colocar(m, CAMPANERO, 0, 0.9, 1.6, 4);
                }),
                toma(aDavid, 10, "cola.12.david").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 0, -0.9, 3, 0);
                    s.colocar(m, CAMPANERO, 0, 0.9, 3, 0);
                }),
                toma(aElla, 10, "cola.13.urraca", "cola.14.urraca"),
                toma(aDaniel, 8, "cola.15.daniel"),
                toma(aElla, 12, "cola.16.urraca"),
                toma(s.fijo(0.6, 2.2, -3.4, 1.4, 1.1, 0), 14, "cola.17.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 1.6, -0.3, 3, 0);
                    m.representar(SEPULTURERO, Movimiento.DAR);
                }).al(24, m -> sonarles(m, SoundEvents.CHAIN_PLACE, 0.8F, 1.7F)),
                toma(aElla, 20, "cola.18.urraca"),
                Paso.toma(30).negro(0, 12).con(Vista.de(todos)).alEmpezar(m -> {
                    c.compania().poner(c, Quien.URRACA, s.p(1.8, 0, 1.2), s.p(0, 0, 8), Postura.DE_PIE);
                    s.colocar(m, SEPULTURERO, 0, -0.9, 0, 8);
                    s.colocar(m, CAMPANERO, 0, 0.9, 0, 8);
                }));
    }

    // --- 3. El de la fila ------------------------------------------------------------------------------------

    static final String RODRIGO = "primero.rodrigo", LIBRE = "libre", DEJADO = "dejado";

    private static Escena rodrigo(Circulo c) {
        Plato s = new Plato(c, "despedida", 0, 2);
        Vec3 el = s.p(0, 0, 1.4);
        Plano todos = s.entre(4.2, 2.8, -4.4, 0, 1.2, 0.2, 3, 2.3, -3.6, 0, 1.2, 0.4), aEl = s.fijo(0.5, 1.75, -0.9, 0, 1.45, 1.4), aDaniel = s.fijo(0.7, 1.5, 0.4, -1, 1.45, -1.3), aDavid = s.fijo(-0.1, 1.6, 0.6, 1, 1.6, -1.3),
                aElla = s.fijo(2.3, 1.6, 0.6, 2.6, 1.4, -1.6), lejos = s.fijo(-3.4, 2.2, 4.6, 0, 1.2, 0);
        EnemigoAbismo[] r = new EnemigoAbismo[1];
        Predicate<Memoria> si = d -> d.es(RODRIGO, LIBRE), no = d -> d.es(RODRIGO, DEJADO), medias = d -> d.es(RODRIGO, Paso.DESACUERDO);
        return Escena.de("primero.rodrigo",
                toma(todos, 20, "rodrigo.1.rodrigo").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1, -1.3, 0, 1.4);
                    s.colocar(m, CAMPANERO, 1, -1.3, 0, 1.4);
                    c.compania().poner(c, Quien.URRACA, s.p(2.6, 0, -1.6), el, Postura.DE_PIE);
                    r[0] = c.utileria(Registros.OLVIDADO.get().create(m.mundo));
                    r[0].setNoAi(true);
                    r[0].setSilent(true);
                    r[0].setInvulnerable(true);
                    r[0].moveTo(el.x, el.y, el.z, 180, 0);
                    r[0].setYBodyRot(180);
                    r[0].setYHeadRot(180);
                    m.mundo.addFreshEntity(r[0]);
                }),
                toma(aDaniel, 10, "rodrigo.2.daniel"),
                toma(aEl, 16, "rodrigo.3.rodrigo", "rodrigo.4.rodrigo", "rodrigo.5.rodrigo"),
                toma(aElla, 10, "rodrigo.6.urraca", "rodrigo.7.urraca"),
                Paso.acuerdo(RODRIGO, texto("primero.rodrigo"), new Opcion(LIBRE, texto("primero.rodrigo.decir")), new Opcion(DEJADO, texto("primero.rodrigo.seguir"))).con(Vista.de(aEl)),
                // su nombre, a coro
                toma(lejos, 16, "rodrigo.8.losdos").cuando(si).al(8, m -> {
                    for (ServerPlayer j : new ServerPlayer[] {m.jugador(SEPULTURERO), m.jugador(CAMPANERO)}) Efecto.sobre(j, Efecto.Clase.TANIDO, 1);
                    sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.7F);
                }),
                toma(aEl, 30, "rodrigo.9.rodrigo").cuando(si),
                Paso.toma(50).con(Vista.de(todos)).cuando(si).alEmpezar(m -> {
                    r[0].discard();
                    for (double h = 0.4; h < 2; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, el.add(0, h, 0), 1);
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 1.2F);
                }),
                toma(aElla, 16, "rodrigo.10.urraca").cuando(si),
                toma(aDavid, 10, "rodrigo.11.david").cuando(no),
                toma(aEl, 30, "rodrigo.12.rodrigo").cuando(no),
                toma(aDaniel, 24, "rodrigo.13.daniel").cuando(no),
                toma(aDaniel, 0, "rodrigo.14.daniel").cuando(medias),
                toma(aDavid, 4, "rodrigo.15.david").cuando(medias),
                toma(aEl, 24, "rodrigo.16.rodrigo", "rodrigo.17.rodrigo").cuando(medias),
                Paso.toma(24).con(Vista.de(s.fijo(0.3, 1.6, 0, 0, 1.6, 1.4))).cuando(medias).alEmpezar(m -> sonarles(m, SoundEvents.RAVAGER_ROAR, 1, 1.4F)));
    }

    // --- 4. Un muro en medio ------------------------------------------------------------------------------------

    private static Escena muro(Circulo c) {
        Plato s = new Plato(c, "osario", 0, -4);
        Plano dos = s.fijo(0, 2.2, 3.6, 0, 1.4, -0.4), puertas = s.entre(0, 2.4, -3.4, 0, 1.8, 8, 0, 2.2, -1.6, 0, 1.8, 10);
        return Escena.de("primero.muro",
                toma(puertas, 24, "muro.1.urraca").negro(10, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 1.1, 0, 1.1, 8);
                    s.colocar(m, CAMPANERO, -1.1, 0, -1.1, 8);
                    c.compania().poner(c, Quien.URRACA, s.p(0, 0, -1.8), s.p(0, 0, 6), Postura.DE_PIE);
                }),
                toma(s.fijo(-0.2, 1.7, 2, 1.1, 1.5, 0), 8, "muro.2.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 1.1, 0, -1.1, 0.4);
                    s.colocar(m, CAMPANERO, -1.1, 0, 1.1, 0.4);
                }),
                toma(dos, 30, "muro.3.david", "muro.4.daniel"),
                toma(s.fijo(1, 1.8, 0.4, 0, 1.4, -1.8), 12, "muro.5.urraca"));
    }

    // --- 5. Los cajones con nombre --------------------------------------------------------------------------------

    static final String HOJA = "primero.hoja";

    private static Escena hoja(Circulo c) {
        Plato s = new Plato(c, "nombres", 0, 0);
        Plano a = s.fijo(-7.4, 2.4, 0.2, -10, 1.2, 2), b = s.fijo(7.4, 2.4, 0.2, 10, 1.2, 2), dos = s.entre(0.4, 2.3, -4.6, 0, 1.3, 0, 0, 2, -4, 0, 1.4, 0);
        Plano aDaniel = s.fijo(0.5, 1.6, -1.6, -1.1, 1.45, 0), aDavid = s.fijo(-0.5, 1.7, -1.6, 1.1, 1.6, 0), aElla = s.fijo(0, 1.7, -0.6, 0, 1.4, 2);
        // la hoja de cada uno se queda en la pantalla lo mismo
        int leer = Math.max(Lectura.ticks("hoja.1.nadie", "hoja.2.nadie"), Lectura.ticks("hoja.3.nadie", "hoja.4.nadie")) + 30;
        Predicate<Memoria> dicenAlgo = d -> d.es(HOJA, SEPULTURERO, CONTAR) || d.es(HOJA, CAMPANERO, CONTAR), dicenTodo = d -> d.es(HOJA, SEPULTURERO, CONTAR) && d.es(HOJA, CAMPANERO, CONTAR),
                callan = d -> d.es(HOJA, SEPULTURERO, CALLAR) && d.es(HOJA, CAMPANERO, CALLAR);
        return Escena.de("primero.hoja",
                Paso.toma(50).negro(10, 0).con(Vista.de(a), Vista.de(b)).alEmpezar(m -> {
                    m.colocar(SEPULTURERO, s.p(-9, 0, 1.6), s.p(-11, 0, 2));
                    m.colocar(CAMPANERO, s.p(9, 0, 1.6), s.p(11, 0, 2));
                    c.compania().poner(c, Quien.URRACA, s.p(0, 0, 2), s.p(0, 0, -4), Postura.DE_PIE);
                }).al(16, m -> {
                    los(m, Movimiento.TIRAR);
                    sonarles(m, SoundEvents.BARREL_OPEN, 1, 0.7F);
                }).al(38, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.7F)),
                Paso.toma(leer).con(en(Vista.de(a).imagen(lamina("lamina1")), 14, "hoja.1.nadie", "hoja.2.nadie"), en(Vista.de(b).imagen(lamina("lamina2")), 14, "hoja.3.nadie", "hoja.4.nadie"))
                        .al(leer - 8, m -> sonarles(m, SoundEvents.BARREL_CLOSE, 1, 0.7F)),
                toma(dos, 16, "hoja.5.urraca").negro(10, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, 0);
                    s.colocar(m, CAMPANERO, 1.1, 0, -1.1, 0);
                }),
                contar(HOJA).con(Vista.de(dos)),
                toma(dos, 20, "hoja.6.losdos").cuando(callan),
                toma(aDaniel, 10, "hoja.7.daniel", "hoja.8.daniel").cuando(d -> d.es(HOJA, SEPULTURERO, CONTAR)),
                toma(aDaniel, 10, "hoja.9.daniel").cuando(d -> d.es(HOJA, SEPULTURERO, CALLAR) && !callan.test(d)),
                toma(aDaniel, 10, "hoja.10.daniel").cuando(d -> d.es(HOJA, SEPULTURERO, MENTIR)),
                toma(aDavid, 10, "hoja.11.david", "hoja.12.david").cuando(d -> d.es(HOJA, CAMPANERO, CONTAR)),
                toma(aDavid, 10, "hoja.13.david").cuando(d -> d.es(HOJA, CAMPANERO, CALLAR) && !callan.test(d)),
                toma(aDavid, 10, "hoja.14.david").cuando(d -> d.es(HOJA, CAMPANERO, MENTIR)),
                toma(aElla, 20, "hoja.15.urraca", "hoja.16.urraca").cuando(dicenTodo),
                toma(aElla, 14, "hoja.17.urraca").cuando(callan),
                toma(aElla, 14, "hoja.18.urraca").cuando(d -> dicenAlgo.test(d) && !dicenTodo.test(d)),
                toma(aElla, 14, "hoja.19.urraca").cuando(d -> !dicenAlgo.test(d) && !callan.test(d)));
    }

    static net.minecraft.resources.ResourceLocation lamina(String n) { return NueveAbismos.id("textures/gui/" + n + ".png"); }

    // --- 6. El cierre ------------------------------------------------------------------------------------------------

    /** La página, el pueblo al anochecer y lo que cada uno firmó. Las dos visiones pasan en el mismo cementerio, y cada pantalla solo tiene la suya. */
    private static final class Cierre {
        static final String ID = "primero.firma";
        private static final int[] PARTES = {150, 110, 180, 210, 150};
        private final Circulo c;
        private final Plato s;
        private Hondovalle pueblo;
        private Display pagina;
        private final List<Vecino> vecinos = new ArrayList<>(), despiertos = new ArrayList<>();
        private Vecino hermano, notario;

        Cierre(Circulo c) {
            this.c = c;
            s = new Plato(c, "juzgado", 0, 4);
        }

        private Vec3 q(double x, double y, double z) {
            var o = Hondovalle.sitio();
            return new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z);
        }
        private Plano vista(double... d) { return Plano.entre(q(d[0], d[1], d[2]), q(d[3], d[4], d[5]), q(d[6], d[7], d[8]), q(d[9], d[10], d[11])); }

        Escena escena() {
            List<Paso> l = new ArrayList<>();
            caeLaPagina(l);
            anochece(l);
            firman(l);
            despiertan(l);
            return new Escena(ID, l);
        }

        private void caeLaPagina(List<Paso> l) {
            Plano arriba = s.entre(0, 1.8, -5.4, 0, 6, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(2.4, 2.3, 3.6, 0, 1.4, -1);
            l.add(Paso.toma(110).negro(12, 0).con(Vista.de(arriba)).alEmpezar(m -> {
                s.colocar(m, SEPULTURERO, 2.3, -0.6, 0, 0.4);
                s.colocar(m, CAMPANERO, -2.1, -0.6, 0, 0.4);
                c.compania().poner(c, Quien.URRACA, s.p(3.4, 0, 1.8), s.p(0, 0, 0.6), Postura.DE_PIE);
                pagina = c.utileria(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
            }).al(2, m -> pagina(0.7F, 9, 1.2F, 0)).al(8, m -> pagina(-0.8F, 6, -0.5F, 26)).al(34, m -> pagina(0.6F, 3, 0.5F, 26)).al(60, m -> {
                pagina(0, 0, 0, 26);
                sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F);
            }));
            // los nueve se encienden de tres en tres
            Paso enciende = Paso.toma(110).con(Vista.de(nombres));
            for (int i = 0; i < 3; i++) {
                int fila = i;
                enciende.al(10 + i * 30, m -> {
                    c.utileria(Atrezo.letrero(m.mundo, s.p(0, 1.98 - fila * 0.4, 0.36), texto("primero.pagina." + (fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.21F, 0x9A1C08));
                    sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.8F + fila * 0.15F);
                });
            }
            l.add(enciende);
            l.add(toma(dos, 14, "firma.1.daniel", "firma.2.david"));
            l.add(toma(s.fijo(1.7, 1.7, 1, 3.4, 1.4, 1.8), 14, "firma.3.urraca"));
            // la tocan los dos a la vez
            l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
            l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
                los(m, Movimiento.DAR);
                sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
                Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
            }));
        }

        /** Lleva la hoja, por su centro, a ese lado y a esa altura. */
        private void pagina(float x, float y, float g, int ticks) {
            Quaternionf r = new Quaternionf().rotateZ(g);
            Vector3f v = r.transform(new Vector3f(-1.2F, -0.75F, 0)).add(x, y, 0);
            Atrezo.mover(pagina, v, r, new Vector3f(2.4F, 1.5F, 0.02F), ticks);
        }

        /** Nueve de los que siguen en pie se tumban por fin. */
        private void anochece(List<Paso> l) {
            l.add(negro(CARGA + 20).alEmpezar(m -> {
                c.luz(Ambiente.OCASO);
                pueblo = Hondovalle.otraVez(m.mundo);
                // detrás de la cámara, donde no se les ve
                m.colocar(SEPULTURERO, q(-2.4, 1, 88), q(0, 1, 104));
                m.colocar(CAMPANERO, q(-3.6, 1, 88), q(0, 1, 104));
                // recién llegados, ese trozo de mundo aún no está en marcha y se perderían
            }).al(30, m -> {
                Quien[] nueve = {Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE, Quien.MUJER, Quien.MUJER, Quien.HOMBRE, Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE};
                double[][] donde = {{-3.4, 101}, {-1.9, 99.4}, {3.2, 101.4}, {4.6, 99.8}, {2.1, 98.6}, {-5, 99}, {-4.6, 103.4}, {5.6, 103.2}, {0.4, 107.4}};
                for (int i = 0; i < nueve.length; i++) vecinos.add(vecino(nueve[i], donde[i][0], 1, donde[i][1], 180 + i * 23 % 40 - 20, Postura.EN_VELA));
                Quien[] otros = {Quien.SANCHA, Quien.INES, Quien.GIL, Quien.VIEJO1, Quien.VIEJO2, Quien.BELTRAN};
                double[][] quedan = {{6.8, 105.8}, {-0.3, 101.4}, {-6.6, 106}, {3.4, 106.6}, {4.7, 107}, {-3, 106.4}};
                for (int i = 0; i < otros.length; i++) despiertos.add(vecino(otros[i], quedan[i][0], 1, quedan[i][1], 180 + i * 17 % 30 - 15, Postura.EN_VELA));
            }));
            Plano plaza = vista(-1.5, 6.4, 90.5, 0, 1.2, 102, 0.5, 4.4, 93, 0, 1.1, 102), suelo = vista(-5.2, 2.2, 95.4, -1.4, 1, 101, -4.2, 2, 95.8, -0.8, 1.1, 101), ella = vista(-1.2, 1.7, 98.7, -0.3, 1.8, 101.4, -1, 1.7, 99.4, -0.3, 1.9, 101.4);
            Paso cae = Paso.toma(150).negro(30, 0).con(Vista.de(plaza));
            for (int i = 0; i < 9; i++) {
                int cual = i;
                cae.al(44 + i * 10, m -> {
                    vecinos.get(cual).postura(Postura.TUMBADO);
                    sonarles(m, SoundEvents.WOOL_FALL, 1, 0.6F + cual * 0.03F);
                });
            }
            l.add(cae);
            // un cuervo los cuenta desde el campanario
            Paso cuenta = Paso.toma(110).con(Vista.de(suelo));
            for (int i = 0; i < 9; i++) cuenta.al(8 + i * 10, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
            l.add(cuenta);
            l.add(Paso.toma(90).negro(0, 24).con(Vista.de(ella)));
        }

        private Vecino vecino(Quien quien, double x, double y, double z, float giro, Postura p) {
            Vec3 v = q(x, y, z);
            return c.utileria(Compania.vecino(c, quien, v, v.add(Vec3.directionFromRotation(0, giro)), p));
        }

        // Cada visión tiene su rincón y su cámara mira hacia fuera del otro.
        private static final double EX = -18.3, EZ = 2.2, AX = -10.4, AZ = 12.2;

        private void firman(List<Paso> l) {
            l.add(negro(CARGA).alEmpezar(m -> {
                c.luz(Ambiente.NOCHE);
                vecinos.forEach(Vecino::discard);
                despiertos.forEach(Vecino::discard);
                m.colocar(CAMPANERO, q(EX + 0.6, 5, EZ + 1.1), q(EX + 0.6, 5, EZ + 4));
                m.colocar(SEPULTURERO, q(AX - 0.9, 5, AZ + 0.8), q(AX + 1.2, 5, AZ - 0.2));
                hermano = vecino(Quien.DAVID, AX + 1.2, 5, AZ - 0.2, 68, Postura.OFRECIENDO).soloPara(m.jugador(SEPULTURERO));
                hermano.mirar(m.jugador(SEPULTURERO));
            }));
            Plano cava = vista(EX + 4.2, 7, EZ + 4.6, EX, 5.6, EZ + 0.8, EX + 3.6, 6.7, EZ + 4, EX, 5.6, EZ + 0.6), tierra = vista(EX + 2.6, 6.7, EZ + 2.6, EX - 0.2, 5.2, EZ + 0.2, EX + 2.2, 6.4, EZ + 2.2, EX - 0.2, 5.2, EZ + 0.2),
                    eneroEl = vista(EX + 1.9, 6.3, EZ + 0.6, EX - 0.6, 5.9, EZ - 1.6, EX + 1.6, 6.2, EZ + 0.3, EX - 0.6, 5.9, EZ - 1.6), eneroDos = vista(EX + 3.4, 6.7, EZ - 0.2, EX, 5.8, EZ - 0.4, EX + 3, 6.6, EZ - 0.2, EX, 5.8, EZ - 0.4);
            Plano haba = vista(AX - 1.3, 6.9, AZ - 1.9, AX + 0.4, 6, AZ + 0.3, AX - 1, 6.7, AZ - 1.6, AX + 0.5, 6.1, AZ + 0.2), solo = vista(AX - 3.6, 7.2, AZ - 2.6, AX - 0.4, 5.8, AZ + 0.6, AX - 3, 6.9, AZ - 2.2, AX - 0.4, 5.8, AZ + 0.6),
                    abrilEl = vista(AX - 1.5, 6.6, AZ - 1.1, AX + 1.2, 6.15, AZ + 0.1, AX - 1.2, 6.5, AZ - 0.9, AX + 1.2, 6.15, AZ + 0.1), abrilDos = vista(AX - 1.6, 6.8, AZ - 2.9, AX + 0.2, 5.8, AZ + 0.6, AX - 1.4, 6.6, AZ - 2.5, AX + 0.2, 5.8, AZ + 0.6);
            // 1. Enero: escarba bajo la lluvia. Abril: le enseña la haba, y sonríe
            Paso uno = privado(0, haba, cava, new String[] {"abril.1.nadie", "abril.2.david"}, new String[] {"enero.1.nadie"}).negro(16, 0);
            for (int t = 14; t < PARTES[0] - 20; t += 22) uno.al(t, m -> {
                m.representar(CAMPANERO, Movimiento.CAVAR);
                sonarle(m, CAMPANERO, SoundEvents.ROOTED_DIRT_BREAK, 1, 0.6F);
            });
            uno.al(24, m -> c.utileria(Atrezo.bloque(m.mundo, q(AX + 0.66, 6.02, AZ + 0.05), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.05F), new Vector3f(0.1F, 0.07F, 0.14F))));
            // 2. Enero: lo saca, y no respira. Abril: solo, de noche
            Paso dos = privado(1, solo, tierra, new String[] {"abril.3.daniel"}, new String[] {"enero.2.david"}).alEmpezar(m -> {
                hermano.discard();
                for (Display d : m.mundo.getEntitiesOfClass(Display.class, m.jugador(SEPULTURERO).getBoundingBox().inflate(4))) d.discard();
                hermano = vecino(Quien.DANIEL, EX - 0.9, 5.02, EZ + 0.2, 90, Postura.TUMBADO).soloPara(m.jugador(CAMPANERO));
                m.colocar(CAMPANERO, q(EX, 5, EZ + 1.1), q(EX - 0.1, 5, EZ));
                m.representar(CAMPANERO, Movimiento.INCLINARSE);
            });
            // 3. En los dos sitios alguien abre una silla plegable
            Paso tres = privado(2, abrilEl, eneroEl, new String[] {"abril.4.notario", "abril.5.notario"}, new String[] {"enero.3.notario", "enero.4.notario"}).alEmpezar(m -> {
                notario(m, SEPULTURERO, AX + 1.2, AZ - 0.2, 68);
                notario = notario(m, CAMPANERO, EX - 0.8, EZ - 1.7, -20);
                m.colocar(CAMPANERO, q(EX + 0.3, 5, EZ + 1), q(EX - 0.8, 5, EZ - 1.7));
                sonarles(m, SoundEvents.WOODEN_TRAPDOOR_OPEN, 0.9F, 0.8F);
            });
            Paso cuatro = privado(3, abrilDos, eneroDos, new String[] {"abril.6.daniel", "abril.7.notario", "abril.8.daniel"}, new String[] {"enero.5.david", "enero.6.notario", "enero.7.david"});
            // 5. Cada uno ve su contrato
            Paso cinco = privado(4, abrilDos, eneroDos, new String[] {"abril.9.nadie"}, new String[] {"enero.8.nadie"});
            cinco.con(con(cinco, SEPULTURERO, "lamina3"), con(cinco, CAMPANERO, "lamina4")).negro(6, 30).al(4, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.6F))
                    .al(130, m -> sonarle(m, CAMPANERO, SoundEvents.PLAYER_BREATH, 1.2F, 1.1F));
            Paso[] todos = {uno, dos, tres, cuatro, cinco};
            for (int i = 0; i < todos.length; i++) {
                for (int t = 1; t < PARTES[i]; t += 3) todos[i].al(t, this::llueve);
                l.add(todos[i]);
            }
        }

        private final Vista[][] privadas = new Vista[PARTES.length][];

        /** Dura lo mismo para los dos, digan lo que digan en cada pantalla. */
        private Paso privado(int parte, Plano daniel, Plano david, String[] suyas, String[] otras) {
            int t = PARTES[parte];
            if (Math.max(Lectura.ticks(suyas), Lectura.ticks(otras)) + 8 > t) throw new IllegalStateException("la visión " + parte + " no cabe en " + t + " ticks: " + Lectura.ticks(suyas) + " y " + Lectura.ticks(otras));
            privadas[parte] = new Vista[] {en(Vista.de(daniel), 8, suyas), en(Vista.de(david), 8, otras)};
            return Paso.toma(t).con(privadas[parte][0], privadas[parte][1]);
        }

        private Vista con(Paso p, Hermano h, String imagen) { return privadas[4][h == SEPULTURERO ? 0 : 1].imagen(lamina(imagen)); }

        private void llueve(Marcha m) { motas(m, CAMPANERO, ParticleTypes.FALLING_WATER, q(EX + 1, 13, EZ + 1), 64, 3, 0.6, 0); }

        /** Sentado, y con una sombra que no es de su talla. */
        private Vecino notario(Marcha m, Hermano para, double x, double z, float giro) {
            for (int i = 0; i < 6; i++) {
                Display ala = c.utileria(Atrezo.bloque(m.mundo, q(x, 5.005 + i * 0.002, z), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
                float g = (float) Math.toRadians(-giro + 180 + (i < 3 ? 28 + i * 30 : -28 - (i - 3) * 30));
                Quaternionf r = new Quaternionf().rotateY(g);
                Atrezo.mover(ala, r.transform(new Vector3f(-0.16F, 0, 0)), r, new Vector3f(0.32F, 0.002F, 2.3F - i % 3 * 0.35F), 40);
            }
            Vecino v = vecino(Quien.NADIE, x, 5.5, z, giro, Postura.SENTADO).soloPara(m.jugador(para));
            v.mirar(m.jugador(para));
            return v;
        }

        /** Otra vez en el juzgado, y la tierra vuelve a abrirse. */
        private void despiertan(List<Paso> l) {
            Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(-0.3, 1.6, -1.7, 1.1, 1.45, 0), aDavid = s.fijo(0.3, 1.7, -1.7, -1.1, 1.6, 0), arriba = s.entre(0.6, 6.4, -1.6, 0, 0.6, 0, 0.6, 4.6, -1.2, 0, 0, 0);
            l.add(negro(CARGA).alEmpezar(m -> {
                c.luz(null);
                c.levantarCerca("juzgado");
                s.colocar(m, SEPULTURERO, 1.1, 0, 1.1, -5);
                s.colocar(m, CAMPANERO, -1.1, 0, -1.1, -5);
            }));
            l.add(Paso.toma(60).negro(20, 0).con(Vista.de(dos)));
            l.add(toma(dos, 14, "firma.4.daniel").alEmpezar(m -> {
                s.colocar(m, SEPULTURERO, 1.1, 0, -1.1, 0);
                s.colocar(m, CAMPANERO, -1.1, 0, 1.1, 0);
            }));
            l.add(contar(ID).con(Vista.de(dos)));
            // contarlo se queda a medias, pero queda dicho que lo intentó
            l.add(toma(aDaniel, 0, "firma.5.daniel").cuando(d -> d.es(ID, SEPULTURERO, CONTAR)));
            l.add(toma(aDaniel, 0, "firma.6.daniel").cuando(d -> d.es(ID, SEPULTURERO, CALLAR)));
            l.add(toma(aDaniel, 0, "firma.7.daniel").cuando(d -> d.es(ID, SEPULTURERO, MENTIR)));
            l.add(toma(aDavid, 0, "firma.8.david").cuando(d -> d.es(ID, CAMPANERO, CONTAR)));
            l.add(toma(aDavid, 0, "firma.9.david").cuando(d -> d.es(ID, CAMPANERO, CALLAR)));
            l.add(toma(aDavid, 0, "firma.10.david").cuando(d -> d.es(ID, CAMPANERO, MENTIR)));
            l.add(toma(arriba, 0, "firma.11.urraca").alEmpezar(m -> temblar(m, 0.6F)).al(14, m -> temblar(m, 0.5F)).al(28, m -> temblar(m, 0.4F)));
            l.add(Paso.toma(26).negro(0, 14).con(Vista.de(arriba)).alEmpezar(m -> {
                los(m, Movimiento.CAER);
                sonarles(m, SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
                for (int i = 0; i < 9; i++) c.utileria(Atrezo.bloque(m.mundo, s.p(i % 3 * 1.6 - 1.6, 0.01, i / 3 * 1.4 - 1.4), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(-0.8F, 0, -0.7F), new Vector3f(1.6F, 0.01F, 1.4F)));
            }).al(6, m -> { for (Hermano h : DOS) m.jugador(h).teleportTo(m.jugador(h).getX(), m.jugador(h).getY() - 1.2, m.jugador(h).getZ()); }));
            l.add(negro(50).al(4, m -> sonarles(m, SoundEvents.ELYTRA_FLYING, 0.5F, 0.6F)).alEmpezar(m -> {
                // donde está la salida: al abrirse la imagen ya es el círculo siguiente
                m.colocar(SEPULTURERO, c.en("juzgado", 0.7, 0, 12), c.en("juzgado", 0.7, 0, 20));
                m.colocar(CAMPANERO, c.en("juzgado", -0.7, 0, 12), c.en("juzgado", -0.7, 0, 20));
            }));
        }

        private void temblar(Marcha m, float tono) {
            sonarles(m, SoundEvents.DEEPSLATE_BREAK, 2, tono);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 0), 2);
        }
    }

    static { if (java.util.stream.IntStream.of(Cierre.PARTES).sum() != VISION) throw new AssertionError("las visiones duran " + VISION + " ticks"); }
}
