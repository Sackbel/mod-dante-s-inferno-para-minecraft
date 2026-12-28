package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.circulo.Automata;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** ALTO: destripa la historia. Escenas, decisiones, conversaciones y compañía del primer círculo. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasRelato {
    private static final int NIVEL = Circulos.BASE + 1, FERETRO = 3, ISLAS = 4, NOMBRES = 15, JUZGADO = 19,
            SEGUNDO = Circulos.BASE + 2, CAPILLA = 1, GALERIA = 2, APOSENTOS = 4, ESCALERA = 5;

    private PruebasRelato() {}

    /** Una partida del primer círculo desde esa zona, con quien la juega sola. */
    private static final class Juego {
        final GameTestHelper prueba;
        final ServerPlayer daniel, david;
        final Progreso p;
        final Circulo c;
        final Automata a;

        Juego(GameTestHelper prueba, ServerPlayer daniel, ServerPlayer david, int nivel, int zona) {
            this.prueba = prueba;
            this.daniel = daniel;
            this.david = david;
            CompoundTag t = new CompoundTag();
            t.putInt("nivel", nivel);
            t.putInt("zona", zona);
            p = Progreso.leer(t);
            p.anotar(Map.of(), 0, "primero.cola");
            c = new Circulo(prueba.getLevel(), new BlockPos(20_000 + nivel * 1000, 0, 0), p, () -> List.of(daniel, david), Circulos.obra(Circulos.todos().get(nivel)));
            c.construir();
            for (ServerPlayer j : List.of(daniel, david)) ir(j, c.puntoDeControl(0));
            Partida.usar(c);
            a = new Automata(c, List.of(daniel, david));
        }

        /** Hasta que empiece esa escena. */
        void hasta(String escena) {
            for (int i = 0; i < 20_000; i++) {
                if (Escenas.activa() && Escenas.marcha().escena.id().equals(escena)) return;
                a.tick();
            }
            prueba.fail("no se llega a " + escena);
        }

        void acabarEscena() {
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) a.tick();
            prueba.assertFalse(Escenas.activa(), "la escena se acaba");
        }

        List<Vecino> vecinos() {
            List<Vecino> l = new ArrayList<>();
            for (var e : prueba.getLevel().getAllEntities()) if (e instanceof Vecino v && !v.isRemoved() && (v.distanceTo(daniel) < 60 || v.distanceTo(david) < 60)) l.add(v);
            return l;
        }
    }

    private static void ir(ServerPlayer j, Vec3 v) {
        j.moveTo(v.x, v.y, v.z, 0, 0);
        j.setOnGround(true);
    }

    private static void jugar(GameTestHelper prueba, int nivel, int zona, Consumer<Juego> que) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(65, () -> {
            Juego j = null;
            try {
                que.accept(j = new Juego(prueba, el, otro, nivel, zona));
            } finally {
                Escenas.cortar();
                if (j != null) {
                    j.c.reiniciarZona();
                    j.vecinos().forEach(Vecino::discard);
                }
                Partida.usar(null);
            }
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "relato1", timeoutTicks = 400)
    public static void loDecididoTraeSuPelea(GameTestHelper prueba) {
        int[][] votos = {{0, 0}, {1, 1}, {0, 1}, {1, 0}};
        String[] sale = {"libre", "dejado", Paso.DESACUERDO, Paso.DESACUERDO};
        int[] nacen = {11, 0, 7, 7};
        jugar(prueba, NIVEL, FERETRO, primero -> {
            for (int k = 0; k < votos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NIVEL, FERETRO);
                j.a.deDaniel = votos[k][0];
                j.a.deDavid = votos[k][1];
                j.hasta("primero.rodrigo");
                j.acabarEscena();
                prueba.assertValueEqual(j.p.decision("primero.rodrigo"), sale[k], "lo decidido");
                int antes = j.a.enemigos;
                for (int i = 0; i < 20_000 && j.p.zona() == FERETRO; i++) j.a.tick();
                prueba.assertValueEqual(j.p.zona(), ISLAS, "se sigue");
                prueba.assertValueEqual(j.a.enemigos - antes, nacen[k], "los que vienen si «" + sale[k] + "»");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato2", timeoutTicks = 600)
    public static void cadaUnoVeLoSuyoYDuraLoMismo(GameTestHelper prueba) {
        jugar(prueba, NIVEL, JUZGADO, j -> {
            j.a.deDaniel = 2;
            j.a.salta = false;
            j.hasta("primero.firma");
            int privados = 0, solos = 0;
            while (Escenas.activa()) {
                var m = Escenas.marcha();
                var a = m.cuadro(Hermano.SEPULTURERO).vista();
                var b = m.cuadro(Hermano.CAMPANERO).vista();
                prueba.assertTrue(m.cuadro(Hermano.SEPULTURERO).ticks() == m.cuadro(Hermano.CAMPANERO).ticks(), "los dos esperan lo mismo");
                if (!a.equals(b)) {
                    privados++;
                    for (Vecino v : j.vecinos()) {
                        boolean uno = v.broadcastToPlayer(j.daniel), otro = v.broadcastToPlayer(j.david);
                        prueba.assertTrue(uno != otro, "cada figura es de uno solo");
                        // la cámara del otro está lejos: ni con retraso la vería de cerca
                        prueba.assertTrue(v.distanceTo(uno ? j.daniel : j.david) < 6 && v.distanceTo(uno ? j.david : j.daniel) > 8, "y está con el suyo");
                        solos++;
                    }
                }
                j.a.tick();
            }
            prueba.assertValueEqual(privados, 800, "ticks de cada visión");
            prueba.assertTrue(solos > 800, "con alguien delante");
            prueba.assertTrue(Paso.MENTIR.equals(j.p.decision("primero.firma/sepulturero")) && Paso.CONTAR.equals(j.p.decision("primero.firma/campanero")), "se guarda lo de cada uno");
            j.c.tick();
            prueba.assertTrue(j.p.nivel() != NIVEL, "y se baja sin andar más");
        });
    }

    @GameTest(template = "vacio", batch = "relato3", timeoutTicks = 600)
    public static void unaEscenaCortadaNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, NIVEL, JUZGADO, j -> {
            var luz = j.c.ambiente();
            // en cada paso de la más larga
            for (int paso : new int[] {0, 1, 5, 7, 10, 13, 16}) {
                j.c.reiniciarZona();
                j.hasta("primero.firma");
                j.a.salta = false;
                while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                for (int i = 0; i < 6; i++) j.a.tick();
                Escenas.cortar();
                j.c.reiniciarZona();
                prueba.assertTrue(j.vecinos().isEmpty(), "no queda nadie al cortar en " + paso + ": " + j.vecinos());
                for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof Display.ItemDisplay d && d.distanceToSqr(j.c.en("juzgado", 0, 0, 4)) < 400, "ni la página");
                prueba.assertTrue(j.c.ambiente() == luz && j.p.decision("primero.firma/sepulturero") == null, "ni la luz ni lo a medio decidir");
            }
            // y después se puede ver entera
            j.hasta("primero.firma");
            j.acabarEscena();
        });
    }

    @GameTest(template = "vacio", batch = "relato4", timeoutTicks = 400)
    public static void loLeidoSeContestaPorSeparado(GameTestHelper prueba) {
        jugar(prueba, NIVEL, NOMBRES, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
            for (int k = 0; k < 9; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NIVEL, NOMBRES);
                j.a.deDaniel = k % 3;
                j.a.deDavid = k / 3;
                j.hasta("primero.hoja");
                j.a.salta = false;
                var laminas = new java.util.HashSet<String>();
                while (Escenas.activa()) {
                    for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) Escenas.marcha().cuadro(h).vista().imagen().ifPresent(i -> laminas.add(h + " " + i.getPath()));
                    j.a.tick();
                }
                prueba.assertValueEqual(laminas.size(), 2, "una hoja para cada uno");
                prueba.assertTrue(que[k % 3].equals(j.p.decision("primero.hoja/sepulturero")) && que[k / 3].equals(j.p.decision("primero.hoja/campanero")), "lo que dijo cada uno");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato5", timeoutTicks = 400)
    public static void acompanaSeApartaYVuelve(GameTestHelper prueba) {
        jugar(prueba, NIVEL, FERETRO, j -> {
            Vec3 a = j.c.puntoDeControl(0);
            for (int i = 0; i < 60; i++) {
                ir(j.daniel, a.add(0, 0, i * 0.1));
                ir(j.david, a.add(1, 0, i * 0.1));
                j.c.tick();
                j.vecinos().forEach(Vecino::tick);
            }
            prueba.assertValueEqual(j.vecinos().size(), 1, "va una con ellos");
            prueba.assertTrue(j.vecinos().get(0).distanceTo(j.daniel) < 6, "y cerca");
            // si uno se va lejos, no se queda atrás
            Vec3 lejos = j.c.en("despedida", 0, 0, -8);
            for (int i = 0; i < 60; i++) {
                ir(j.daniel, lejos.add(0, 0, i * 0.1));
                ir(j.david, lejos.add(1, 0, i * 0.1));
                j.c.tick();
                j.vecinos().forEach(Vecino::tick);
            }
            prueba.assertTrue(j.vecinos().size() == 1 && j.vecinos().get(0).distanceTo(j.daniel) < 8, "los alcanza");
            j.c.saltarAPelea("despedida");
            for (int i = 0; i < 5; i++) j.c.tick();
            prueba.assertTrue(j.c.peleando() && j.vecinos().isEmpty(), "en la pelea no está");
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty(), "ni al volver al punto de control hasta que andan");
        });
    }

    @GameTest(template = "vacio")
    public static void loInterrumpidoSeRetomaUnaVez(GameTestHelper prueba) {
        List<String> dicho = new ArrayList<>();
        Voces v = new Voces();
        v.decir(dicho::add, "muerden.1.david", "muerden.2.daniel", "muerden.3.david");
        v.tick(List.of());
        prueba.assertTrue(dicho.equals(List.of("david")), "empieza");
        v.interrumpir(List.of());
        prueba.assertFalse(v.calladas(), "queda por decir");
        // «como te decía», la frase entera otra vez, y sigue
        for (int i = 0; i < 2000 && !v.calladas(); i++) v.tick(List.of());
        prueba.assertTrue(dicho.equals(List.of("david", "david", "david", "daniel", "david")), "se retoma: " + dicho);
        v.decir(dicho::add, "corre.1.david");
        v.tick(List.of());
        v.interrumpir(List.of());
        dicho.clear();
        for (int i = 0; i < 2000 && !v.calladas(); i++) v.tick(List.of());
        prueba.assertTrue(dicho.equals(List.of("david")), "la muletilla no se repite: " + dicho);
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "relato6", timeoutTicks = 400)
    public static void lasConversacionesSeOyenUnaVez(GameTestHelper prueba) {
        jugar(prueba, NIVEL, 1, j -> {
            String id = "charla.muerden.1.david";
            Vec3 a = j.c.en("galeria", 0, 0, 0);
            ir(j.daniel, a);
            ir(j.david, j.c.en("boca", 0, 0, 12));
            for (int i = 0; i < 30; i++) j.c.tick();
            prueba.assertFalse(j.p.vista(id), "hacen falta los dos");
            ir(j.david, a.add(1, 0, 0));
            for (int i = 0; i < 30; i++) j.c.tick();
            prueba.assertTrue(j.p.vista(id), "ahora sí");
            Progreso otra = Progreso.leer(j.p.save(new CompoundTag(), prueba.getLevel().registryAccess()));
            prueba.assertTrue(otra.vista(id), "y queda guardado");
        });
    }

    // --- Segundo círculo ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato7", timeoutTicks = 400)
    public static void elBaileDecideUnoSolo(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, APOSENTOS, primero -> {
            int[] nacen = new int[2];
            for (int k = 0; k < 2; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEGUNDO, APOSENTOS);
                j.a.deDavid = k;
                // lo que quiera el otro no cuenta
                j.a.deDaniel = 1 - k;
                j.hasta("segundo.mencia");
                int bailan = 0;
                for (Vecino v : j.vecinos()) if (v.postura() == Vecino.Postura.BAILANDO) bailan++;
                prueba.assertValueEqual(bailan, 2, "la pareja ya estaba en la sala, y no se repite");
                j.acabarEscena();
                prueba.assertValueEqual(j.p.decision("segundo.mencia"), k == 0 ? "verdad" : "baile", "lo que dice el mayor");
                int antes = j.a.enemigos;
                for (int i = 0; i < 20_000 && j.p.zona() == APOSENTOS; i++) j.a.tick();
                nacen[k] = j.a.enemigos - antes;
                prueba.assertTrue(j.p.zona() == ESCALERA && j.vecinos().isEmpty(), "se sigue, y no queda nadie bailando");
            }
            prueba.assertValueEqual(nacen[0] - nacen[1], 4, "los que trae decir la verdad");
        });
    }

    @GameTest(template = "vacio", batch = "relato8", timeoutTicks = 600)
    public static void soloUnoVeAlDeLaSilla(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, ESCALERA, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEGUNDO, ESCALERA);
                j.a.deDaniel = k;
                j.hasta("segundo.silla");
                j.a.salta = false;
                int distintos = 0, visto = 0;
                while (Escenas.activa()) {
                    var m = Escenas.marcha();
                    var suyo = m.cuadro(Hermano.SEPULTURERO);
                    var otro = m.cuadro(Hermano.CAMPANERO);
                    prueba.assertTrue(suyo.ticks() == otro.ticks(), "duran lo mismo");
                    if (!suyo.vista().equals(otro.vista())) distintos++;
                    prueba.assertFalse(otro.vista().toString().contains("voz.nueveabismos.notario"), "el otro no lee lo que dice");
                    for (Vecino v : j.vecinos()) {
                        prueba.assertTrue(v.broadcastToPlayer(j.daniel) && !v.broadcastToPlayer(j.david), "ni lo ve");
                        visto++;
                    }
                    j.a.tick();
                }
                prueba.assertTrue(distintos > 300 && visto > 300, "un buen rato: " + distintos);
                prueba.assertTrue(que[k].equals(j.p.decision("segundo.silla/sepulturero")) && j.p.decision("segundo.silla/campanero") == null, "solo responde quien lo ha visto");
                prueba.assertTrue(j.vecinos().isEmpty(), "y ya no está");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato9", timeoutTicks = 600)
    public static void lasDelSegundoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, CAPILLA, primero -> {
            String[] escenas = {"segundo.farol", "segundo.caballero", "segundo.mencia", "segundo.silla"};
            int[] zonas = {CAPILLA, GALERIA, APOSENTOS, ESCALERA};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEGUNDO, zonas[k]);
                var luz = j.c.ambiente();
                for (int paso : new int[] {0, 3, 6}) {
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 6; i++) j.a.tick();
                    Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty(), "no queda nadie al cortar " + escenas[k] + " en " + paso + ": " + j.vecinos());
                    prueba.assertTrue(j.c.ambiente() == luz && j.p.decision("segundo.mencia") == null, "ni la luz ni lo a medio decidir");
                }
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después se sigue");
                prueba.assertTrue(k > 0 || j.vecinos().isEmpty(), "la que iba a pie ya no va");
            }
        });
    }

    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        Escenas.cortar();
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
    }

    @BeforeBatch(batch = "relato1") public static void antes1(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato1") public static void tras1(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato2") public static void antes2(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato2") public static void tras2(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato3") public static void antes3(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato3") public static void tras3(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato4") public static void antes4(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato4") public static void tras4(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato5") public static void antes5(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato5") public static void tras5(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato6") public static void antes6(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato6") public static void tras6(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato7") public static void antes7(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato7") public static void tras7(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato8") public static void antes8(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato8") public static void tras8(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato9") public static void antes9(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato9") public static void tras9(ServerLevel n) { limpiar(n); }
}
