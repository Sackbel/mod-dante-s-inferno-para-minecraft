package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.circulo.Automata;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.circulo.Estreno;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Reina;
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
            SEGUNDO = Circulos.BASE + 2, CAPILLA = 1, GALERIA = 2, APOSENTOS = 4, ESCALERA = 5, OJO = 7,
            TERCERO = Circulos.BASE + 3, LLUVIA = 0, ARBOL = 1, MESA = 3, ESTOMAGO = 8, LABERINTO = 9, LOMO = 11,
            CUARTO = Circulos.BASE + 4, ADUANA = 0, MERCADO = 1, MINAS = 3, EMPENOS = 6, ACUEDUCTO = 7, PASARELA = 9, BOVEDA = 10, TESORO = 11,
            QUINTO = Circulos.BASE + 5, ORILLA = 0, FONDO = 3, BANCO = 6, BRAZO = 7, PARTIDOS = 8, QUILLA = 12,
            SEXTO = Circulos.BASE + 6, EXPLANADA = 0, SACRISTIA = 4, CERERIA = 6, PENITENCIAL = 8, COLUMBARIO = 11, NAVE_MAYOR = 14,
            SEPTIMO = Circulos.BASE + 7, RIBERA = 0, ESPESURA = 7, APARTADO = 9, LOMA17 = 17, TROPEL = 18, FILA = 19, YERMO = 21,
            OCTAVO = Circulos.BASE + 8, VILLA = 1, ALMACEN = 5, CORRAL = 8, CAMERINOS = 9, CASA_GRANDE = 14, AMBIGU = 20,
            NOVENO = Circulos.BASE + 9, HELADA = 0, CLARO = 3, CAMINO = 6, UMBRAL = 7, LUNA = 12, VIGILIA = 19;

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

    @GameTest(template = "vacio", batch = "relato10", timeoutTicks = 1200)
    public static void loUltimoDelSegundoSeDecideEntreLosDos(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, OJO, primero -> {
            String[] que = {"unida", "rematada", Paso.DESACUERDO};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEGUNDO, OJO);
                j.a.deDaniel = k == 1 ? 1 : 0;
                j.a.deDavid = k == 0 ? 0 : 1;
                // con Mencía o con su hueco
                boolean baila = k == 1;
                j.p.anotar(Map.of("segundo.mencia", baila ? "baile" : "verdad"), 0, "segundo.mencia");
                hastaRendirla(j);
                for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
                prueba.assertFalse(Escenas.activa(), "se acaba");
                prueba.assertValueEqual(j.p.decision("segundo.reina"), que[k], "lo que han decidido");
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.fail("no queda nadie de la pelea: " + e);
                if (!Escenas.activa()) j.hasta("segundo.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "segundo.cierre", "y después, el cierre");
                j.a.salta = false;
                int nombres = 0, tumbados = 0, bailan = 0;
                while (Escenas.activa()) {
                    j.a.tick();
                    int n = 0, t = 0, b = 0;
                    for (Vecino v : j.vecinos()) {
                        n++;
                        if (v.postura() == Vecino.Postura.TUMBADO) t++;
                        if (v.postura() == Vecino.Postura.BAILANDO) b++;
                    }
                    nombres = Math.max(nombres, n);
                    tumbados = Math.max(tumbados, t);
                    bailan = Math.max(bailan, b);
                }
                prueba.assertTrue(nombres > 10 && tumbados >= 22 && bailan == (baila ? 1 : 0), "los que han vuelto: " + nombres + " " + tumbados + " " + bailan);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty(), "y no queda ninguno");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato11", timeoutTicks = 1200)
    public static void cortarElFinalDelSegundoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, OJO, j -> {
            var luz = j.c.ambiente();
            for (int paso : new int[] {1, 6, 13, 17}) {
                hastaRendirla(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 6; i++) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(cuerpos(j).isEmpty() && j.c.ambiente() == luz && j.p.decision("segundo.reina") == null, "nada al cortar en " + paso + ": " + cuerpos(j));
                for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof Display && e.distanceToSqr(j.c.en("ojo", 0, 4, 0)) < 900, "ni lo que volaba, en " + paso);
                for (var p : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(j.c.en("ojo", -8, 1, -8)), net.minecraft.core.BlockPos.containing(j.c.en("ojo", 8, 8, 8))))
                    prueba.assertFalse(prueba.getLevel().getBlockState(p).is(net.minecraft.world.level.block.Blocks.BARRIER), "ni lo que pisaban, en " + paso);
            }
            j.hasta("segundo.cierre");
            j.a.salta = false;
            for (int i = 0; i < 120; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz, "ni del cierre");
        });
    }

    @GameTest(template = "vacio", batch = "relato12", timeoutTicks = 1200)
    public static void fallarUnBotonDelFinalNoDejaNadaEnElAire(GameTestHelper prueba) {
        jugar(prueba, SEGUNDO, OJO, j -> {
            var arriba = j.c.en("ojo", 0, 4, 0);
            for (int fallo = 1; fallo <= 6; fallo++) {
                hastaRendirla(j);
                int de = Escenas.marcha().indice();
                // el primero que venga se falla; tras cada vuelta se sigue por el siguiente
                for (int i = 0; Escenas.activa() && Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() && Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty(); i++) acertar(j, i);
                if (fallo > 1) {
                    int en = Escenas.marcha().indice();
                    for (int i = 0; Escenas.activa() && (Escenas.marcha().indice() == en || Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() && Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty()); i++) acertar(j, i);
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().indice() > de, "se sigue por donde iba, en el " + fallo);
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                j.c.tick();
                for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof Display && !e.isRemoved() && e.distanceToSqr(arriba) < 900, "queda algo en el aire tras fallar el " + fallo);
                prueba.assertTrue(j.daniel.getY() < arriba.y - 2 && j.david.getY() < arriba.y - 2, "y los dos vuelven al suelo");
            }
            hastaRendirla(j);
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            prueba.assertTrue(j.p.decision("segundo.reina") != null, "y al final se acaba");
        });
    }

    /** El autómata quita de en medio a los enemigos: a ella hay que pelearla. */
    private static void hastaRendirla(Juego j) {
        j.p.anotar(Map.of(), 0, "segundo.huracan");
        rendir(j, "ojo", Reina.class, "segundo.reina.fin");
    }

    private static void rendir(Juego j, String sala, Class<? extends EnemigoAbismo> quien, String fin) {
        for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals(sala)); i++) j.a.tick();
        for (int i = 0; i < 1800 && !Escenas.activa(); i++) {
            for (EnemigoAbismo e : List.copyOf(j.c.enemigos())) {
                e.tick();
                if (quien.isInstance(e) && !(e instanceof com.nueveabismos.entidad.JefeVarios v && v.esCopia())) {
                    EnemigoAbismo r = e;
                    if (r.accion() != EnemigoAbismo.Accion.RENDIDO) r.setHealth(1);
                    else for (ServerPlayer x : List.of(j.daniel, j.david)) {
                        x.moveTo(r.getX() + (x == j.daniel ? 1.5 : -1.5), r.getY(), r.getZ() - 1.5, 0, 0);
                        Escenas.pulsar(x, PaquetesEscena.Pulsa.CITA, Paso.Boton.ACCION, true);
                    }
                }
            }
            for (ServerPlayer x : List.of(j.daniel, j.david)) x.setHealth(x.getMaxHealth());
            j.c.tick();
        }
        j.prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals(fin), "se llega al final de la pelea");
    }

    /** Un tick de escena acertando los botones, que el autómata solo sabe de uno. */
    private static void acertar(Juego j, int i) {
        int n = Escenas.marcha().numero();
        for (ServerPlayer x : List.of(j.daniel, j.david)) {
            Escenas.latido(x);
            Escenas.votar(x, n, x == j.daniel ? j.a.deDaniel : j.a.deDavid);
            if (!Escenas.activa()) return;
            for (PaquetesEscena.Tecla k : Escenas.marcha().cuadro(Hermano.de(x)).teclas()) if (k.tuyo()) Escenas.pulsar(x, n, k.boton(), k.gesto() == Paso.Gesto.MANTENER || i % 2 == 0);
            if (!Escenas.activa()) return;
        }
        Escenas.tick();
    }

    private static List<EnemigoAbismo> enemigosVivos(Juego j) {
        List<EnemigoAbismo> l = new ArrayList<>();
        for (var e : prueba(j).getAllEntities()) if (e instanceof EnemigoAbismo x && x.isAlive()) l.add(x);
        return l;
    }

    private static List<String> cuerpos(Juego j) {
        List<String> l = new ArrayList<>();
        for (var e : prueba(j).getAllEntities()) if (e instanceof com.nueveabismos.entidad.Inseparable && !e.isRemoved()) l.add(e.toString());
        return l;
    }

    private static ServerLevel prueba(Juego j) { return j.prueba.getLevel(); }

    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        Escenas.cortar();
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
    }

    // --- Tercer círculo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato13", timeoutTicks = 600)
    public static void elPanSoloPremiaUnaVezAQuienCome(GameTestHelper prueba) {
        jugar(prueba, TERCERO, MESA, primero -> {
            for (int k = 0; k < 4; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, TERCERO, MESA);
                boolean uno = k % 2 == 0, otro = k < 2;
                j.a.deDaniel = uno ? 0 : 1;
                j.a.deDavid = otro ? 0 : 1;
                j.hasta("tercero.pan");
                int a = Almas.de(j.daniel), b = Almas.de(j.david), v = j.p.vinculo();
                j.daniel.setHealth(5);
                j.david.setHealth(5);
                j.acabarEscena();
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertValueEqual(j.p.decision("tercero.pan/sepulturero"), uno ? "comer" : "dejar", "lo de uno");
                prueba.assertValueEqual(j.p.decision("tercero.pan/campanero"), otro ? "comer" : "dejar", "lo del otro");
                prueba.assertTrue(Almas.de(j.daniel) - a == (uno ? 100 : 0) && Almas.de(j.david) - b == (otro ? 100 : 0), "almas solo para quien come, en " + k);
                prueba.assertTrue(j.daniel.getHealth() == (uno ? j.daniel.getMaxHealth() : 5) && j.david.getHealth() == (otro ? j.david.getMaxHealth() : 5), "y la vida igual, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, uno == otro ? 3 : -4, "coincidir une");
                // si hay que volver a este punto, no se come dos veces
                j.c.reiniciarZona();
                j.hasta("tercero.pan");
                j.acabarEscena();
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertTrue(Almas.de(j.daniel) - a == (uno ? 100 : 0) && Almas.de(j.david) - b == (otro ? 100 : 0), "una sola vez");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato14", timeoutTicks = 900)
    public static void deLasDosBocasSaleQuienSeDecide(GameTestHelper prueba) {
        jugar(prueba, TERCERO, LABERINTO, primero -> {
            String[] que = {"ines", "nueve", Paso.DESACUERDO};
            // los que se vuelven a casa y si la niña se va con ellos
            int[] duermen = {0, 9, 5};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, TERCERO, LABERINTO);
                j.a.deDaniel = k == 1 ? 1 : 0;
                j.a.deDavid = k == 0 ? 0 : 1;
                j.hasta("tercero.ines");
                j.a.salta = false;
                int mas = 0, fuera = 0;
                boolean ella = false;
                while (Escenas.activa()) {
                    j.a.tick();
                    int n = 0, salen = 0;
                    for (Vecino v : j.vecinos()) {
                        v.tick();
                        double x = v.getX() - j.c.en("compuertas", 0, 0, 0).x;
                        n++;
                        if (x > -13.5 && x < 0) salen++;
                        if (v.quien() == Vecino.Quien.INES && x < 12) ella = true;
                    }
                    mas = Math.max(mas, n);
                    fuera = Math.max(fuera, salen);
                }
                prueba.assertValueEqual(mas, 10, "los diez, tras sus compuertas");
                prueba.assertValueEqual(fuera, duermen[k], "los que salen si «" + que[k] + "»");
                prueba.assertTrue(ella == (k != 1), "y la niña");
                prueba.assertValueEqual(j.p.decision("tercero.ines"), que[k], "lo decidido");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "compuertas") == 0, "no queda nadie ni nada");
                prueba.assertTrue(j.daniel.distanceTo(j.david) < 4, "y siguen juntos");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato15", timeoutTicks = 900)
    public static void cadaUnoHablaConLosSuyosYDavidContesta(GameTestHelper prueba) {
        jugar(prueba, TERCERO, LABERINTO, primero -> {
            String[] que = {Paso.CONFESAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR}, destinos = {"ines", "nueve", Paso.DESACUERDO, "ines"}, silla = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR, null};
            int[] une = {12, 4, -2, -3};
            for (int k = 0; k < 4; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, TERCERO, LABERINTO);
                j.p.anotar(Map.of("tercero.ines", destinos[k]), 0, "tercero.ines");
                if (silla[k] != null) j.p.anotar(Map.of("segundo.silla/sepulturero", silla[k]), 0, null);
                // en la escena anterior ya está decidido, y no mueve nada
                j.a.deDavid = k;
                j.hasta("tercero.hambre");
                j.a.salta = false;
                int v = j.p.vinculo(), distintos = 0, visto = 0;
                boolean nina = false;
                while (Escenas.activa()) {
                    var m = Escenas.marcha();
                    var suyo = m.cuadro(Hermano.CAMPANERO);
                    var otro = m.cuadro(Hermano.SEPULTURERO);
                    prueba.assertTrue(suyo.ticks() == otro.ticks(), "duran lo mismo");
                    if (!suyo.vista().equals(otro.vista())) distintos++;
                    prueba.assertFalse(otro.vista().toString().contains("voz.nueveabismos.notario"), "él no lee lo que dice");
                    nina |= otro.vista().toString().contains("voz.nueveabismos.ines");
                    for (Vecino x : j.vecinos()) {
                        prueba.assertTrue(x.broadcastToPlayer(j.david) && !x.broadcastToPlayer(j.daniel), "ni lo ve");
                        visto++;
                    }
                    j.a.tick();
                }
                prueba.assertTrue(distintos > 400 && visto > 400, "un buen rato: " + distintos + " " + visto);
                prueba.assertTrue(nina == !destinos[k].equals("nueve"), "la niña habla solo si está");
                prueba.assertTrue(que[k].equals(j.p.decision("tercero.hambre/campanero")) && j.p.decision("tercero.hambre/sepulturero") == null, "solo responde quien lo ha visto");
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "nido") == 0, "y no queda nada");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato16", timeoutTicks = 1600)
    public static void lasDelTerceroCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, TERCERO, LLUVIA, primero -> {
            String[] escenas = {"tercero.llegada", "tercero.arco", "tercero.maestresala", "tercero.pan", "tercero.sancha", "tercero.ines", "tercero.hambre"},
                    salas = {"ribera", "arbol", "comedor", "panera", "ermita", "compuertas", "nido"};
            int[] zonas = {LLUVIA, ARBOL, MESA, MESA, ESTOMAGO, LABERINTO, LABERINTO};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, TERCERO, zonas[k]);
                j.p.anotar(Map.of("prologo.vela", k % 2 == 0 ? "cogida" : "dejada"), 0, null);
                var luz = j.c.ambiente();
                for (int paso : new int[] {0, 4, 8, 12}) {
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 12 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0, "no queda nada al cortar " + escenas[k] + " en " + paso);
                    for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof EnemigoAbismo x && !x.isRemoved(), "ni quien los recibía: " + e);
                    prueba.assertTrue(j.c.ambiente() == luz, "ni la luz");
                }
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después se sigue");
            }
        });
    }

    private static void hastaRendirALaBestia(Juego j) {
        j.p.anotar(Map.of(), 0, "tercero.gargantas");
        rendir(j, "lomo", com.nueveabismos.entidad.Garganta.class, "tercero.gargantas.fin");
    }

    @GameTest(template = "vacio", batch = "relato17", timeoutTicks = 1600)
    public static void elFinalDelTerceroCuentaALosQueVuelven(GameTestHelper prueba) {
        jugar(prueba, TERCERO, LOMO, primero -> {
            String[] ines = {"ines", "nueve", Paso.DESACUERDO}, dice = {Paso.CONFESAR, Paso.CALLAR, Paso.MENTIR};
            int[] tumbados = {23 + 7, 23 + 15, 22 + 12};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, TERCERO, LOMO);
                j.p.anotar(Map.of("tercero.ines", ines[k], "tercero.hambre/campanero", dice[k], "segundo.mencia", k == 2 ? "baile" : "verdad", "prologo.vela", k == 1 ? "dejada" : "cogida"), 0, null);
                // la entrada, entera
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("lomo")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) x.moveTo(j.c.en("lomo", 0, 0, -1));
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("tercero.gargantas"), "se presenta");
                j.a.salta = false;
                boolean voz = false;
                while (Escenas.activa()) {
                    voz |= Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString().contains("voz.nueveabismos." + new String[] {"sancha", "ines", "cuatro"}[k]);
                    j.a.tick();
                }
                prueba.assertTrue(voz, "habla con la voz de quien se tragó, " + ines[k]);
                j.a.salta = true;
                hastaRendirALaBestia(j);
                for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
                prueba.assertFalse(Escenas.activa(), "se acaba");
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.fail("no queda nadie de la pelea: " + e);
                if (!Escenas.activa()) j.hasta("tercero.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "tercero.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0;
                while (Escenas.activa()) {
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(v -> v.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, tumbados[k], "los que han vuelto con " + ines[k]);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "lomo") == 0, "y no queda ninguno");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato18", timeoutTicks = 1600)
    public static void cortarOFallarElFinalDelTerceroNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, TERCERO, LOMO, j -> {
            var luz = j.c.ambiente();
            for (int paso : new int[] {1, 5, 8, 11, 14}) {
                hastaRendirALaBestia(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 6; i++) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.c.ambiente() == luz && objetos(j, "lomo") == 0, "nada al cortar en " + paso);
            }
            for (int fallo = 1; fallo <= 4; fallo++) {
                hastaRendirALaBestia(j);
                for (int i = 0; Escenas.activa() && Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() && Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty(); i++) acertar(j, i);
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertFalse(e.isNoAi(), "y vuelve a pelear");
                prueba.assertTrue(j.c.peleando(), "no se da por ganada");
            }
            hastaRendirALaBestia(j);
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("tercero.cierre");
            j.a.salta = false;
            for (int i = 0; i < 120; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz, "ni del cierre");
        });
    }

    // --- Cuarto círculo ----------------------------------------------------------------------------

    /** Lo que se ha dicho en la escena en marcha, hasta que acaba. */
    private static String seDice(Juego j, Hermano h) {
        StringBuilder s = new StringBuilder();
        j.a.salta = false;
        int n = -1;
        for (int i = 0; Escenas.activa(); i++) {
            j.prueba.assertTrue(i < 20_000, "la escena no se acaba");
            if (n != Escenas.marcha().numero()) {
                n = Escenas.marcha().numero();
                s.append(Escenas.marcha().cuadro(h).vista());
            }
            j.a.tick();
        }
        return s.toString();
    }

    @GameTest(template = "vacio", batch = "relato20", timeoutTicks = 900)
    public static void loEmpenadoSePierdeYElegirLoMismoSepara(GameTestHelper prueba) {
        jugar(prueba, CUARTO, EMPENOS, primero -> {
            String[] que = {"voz", "nadar", "padre"};
            // quién pregunta por lo suyo, en ese orden
            String[] deDavid = {"empeno.12.david", "empeno.14.david", "empeno.16.david"}, deDaniel = {"empeno.18.daniel", "empeno.20.daniel", "empeno.22.daniel"}, deNadie = {"empeno.28.urraca", "empeno.29.urraca", "empeno.30.urraca"};
            for (int k = 0; k < 9; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, CUARTO, EMPENOS);
                int a = j.a.deDaniel = k % 3, b = j.a.deDavid = k / 3;
                j.hasta("cuarto.empeno");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.SEPULTURERO);
                prueba.assertTrue(que[a].equals(j.p.decision("cuarto.empeno/sepulturero")) && que[b].equals(j.p.decision("cuarto.empeno/campanero")), "se guarda lo de cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, a == b ? -4 : 3, "aquí lo malo es coincidir, en " + k);
                for (int i = 0; i < 3; i++) {
                    prueba.assertTrue(dicho.contains(deDavid[i]) == (a != b && i == b), "lo que pregunta David, en " + k);
                    prueba.assertTrue(dicho.contains(deDaniel[i]) == (a != b && i == a), "lo que pregunta Daniel, en " + k);
                    prueba.assertTrue(dicho.contains(deNadie[i]) == (a == b && i == a), "lo que ya nadie recuerda, en " + k);
                }
                j.c.tick();
                prueba.assertValueEqual(objetos(j, "recuerdos"), 0, "y no queda nada");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato21", timeoutTicks = 900)
    public static void elTratoSeCobraUnaVezYNuncaDeMas(GameTestHelper prueba) {
        jugar(prueba, CUARTO, EMPENOS, primero -> {
            // lo que contesta cada uno, lo que tiene cada uno y lo que le queda
            int[][] casos = {{0, 0, 400, 200, 250, 50}, {0, 0, 40, 500, 0, 240}, {0, 0, 150, 150, 0, 0}, {0, 0, 100, 199, 100, 199}, {1, 1, 400, 200, 400, 200}, {0, 1, 400, 200, 400, 200}};
            String[] sale = {"pagar", "pagar", "pagar", "pagar", "quitar", Paso.DESACUERDO};
            for (int k = 0; k < casos.length; k++) {
                int[] q = casos[k];
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, CUARTO, EMPENOS);
                j.a.deDaniel = q[0];
                j.a.deDavid = q[1];
                j.hasta("cuarto.gil");
                // el automático no gana almas: se ponen y se vuelve a empezar la escena con ellas
                Escenas.cortar();
                Almas.dar(j.daniel, q[2] - Almas.de(j.daniel));
                Almas.dar(j.david, q[3] - Almas.de(j.david));
                j.hasta("cuarto.gil");
                String dicho = seDice(j, Hermano.CAMPANERO);
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertValueEqual(j.p.decision("cuarto.gil"), sale[k], "lo decidido, en " + k);
                prueba.assertTrue(Almas.de(j.daniel) == q[4] && Almas.de(j.david) == q[5], "lo que les queda, en " + k + ": " + Almas.de(j.daniel) + " y " + Almas.de(j.david));
                prueba.assertValueEqual(j.p.decision("cuarto.moneda"), k == 3 ? "gastada" : "conservada", "la moneda, en " + k);
                prueba.assertTrue(dicho.contains("trato.16.gil") == (k == 3), "y se dice lo que toca, en " + k);
                prueba.assertTrue(objetos(j, "tasacion") == 0, "no queda nada");
                for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof EnemigoAbismo x && !x.isRemoved(), "ni él: " + e);
                // si hay que volver a este punto, no se paga dos veces
                j.c.reiniciarZona();
                j.a.salta = true;
                j.hasta("cuarto.gil");
                j.acabarEscena();
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertTrue(Almas.de(j.daniel) == q[4] && Almas.de(j.david) == q[5], "una sola vez, en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato22", timeoutTicks = 900)
    public static void cadaUnoSeGuardaSuPrecio(GameTestHelper prueba) {
        jugar(prueba, CUARTO, BOVEDA, primero -> {
            String[] que = {Paso.CONFESAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR, Paso.CONFESAR}, antes = {Paso.CONFESAR, Paso.CONTAR, null, Paso.MENTIR, Paso.CALLAR};
            int[] une = {12, 4, -2, -3, 12};
            for (int k = 0; k < que.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, CUARTO, BOVEDA);
                if (antes[k] != null) j.p.anotar(Map.of("tercero.hambre/campanero", antes[k]), 0, null);
                j.a.deDaniel = k % 4;
                j.hasta("cuarto.precio");
                j.a.salta = false;
                int v = j.p.vinculo(), distintos = 0, visto = 0, n = -1;
                StringBuilder dicho = new StringBuilder();
                while (Escenas.activa()) {
                    var m = Escenas.marcha();
                    var suyo = m.cuadro(Hermano.SEPULTURERO);
                    var otro = m.cuadro(Hermano.CAMPANERO);
                    if (n != m.numero()) dicho.append(suyo.vista());
                    n = m.numero();
                    prueba.assertTrue(suyo.ticks() == otro.ticks(), "duran lo mismo");
                    if (!suyo.vista().equals(otro.vista())) distintos++;
                    prueba.assertFalse(otro.vista().toString().contains("voz.nueveabismos.notario") || otro.vista().toString().contains("tablilla.4.nadie"), "David no lee lo de Daniel");
                    prueba.assertFalse(suyo.vista().toString().contains("tablilla.5.nadie") || suyo.vista().toString().contains("tablilla.12.david"), "ni Daniel lo de David");
                    for (Vecino x : j.vecinos()) {
                        prueba.assertTrue(x.broadcastToPlayer(j.daniel) && !x.broadcastToPlayer(j.david), "ni lo ve");
                        visto++;
                    }
                    j.a.tick();
                }
                String d = dicho.toString();
                prueba.assertTrue(distintos > 400 && visto > 400, "un buen rato: " + distintos + " " + visto);
                prueba.assertTrue(que[k].equals(j.p.decision("cuarto.precio/sepulturero")) && j.p.decision("cuarto.precio/campanero") == null, "solo responde quien lo ha visto");
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa");
                prueba.assertTrue(d.contains("tablilla.18.daniel") == (k == 0) && d.contains("tablilla.22.urraca") == (k == 0), "si ya se lo había dicho el otro, se nota, en " + k);
                prueba.assertTrue(d.contains("tablilla.19.daniel") == (k == 4) && d.contains("tablilla.17.david") == (k < 2), "y si no, también, en " + k);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "boveda") == 0, "y no queda nada");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato23", timeoutTicks = 1600)
    public static void lasDelCuartoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, CUARTO, ADUANA, primero -> {
            String[] escenas = {"cuarto.llegada", "cuarto.aduanero", "cuarto.puja", "cuarto.yunque", "cuarto.empeno", "cuarto.gil", "cuarto.silbido", "cuarto.muneca", "cuarto.precio"},
                    salas = {"muelle", "aduana", "subasta", "brocal", "recuerdos", "tasacion", "pasarela", "pasarela", "boveda"}, destinos = {"ines", "nueve", Paso.DESACUERDO};
            int[] zonas = {ADUANA, ADUANA, MERCADO, MINAS, EMPENOS, EMPENOS, PASARELA, PASARELA, BOVEDA};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, CUARTO, zonas[k]);
                j.p.anotar(Map.of("tercero.ines", destinos[k % 3]), 0, null);
                for (int paso : new int[] {0, 4, 8, 12}) {
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 36 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0, "no queda nada al cortar " + escenas[k] + " en " + paso);
                    for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof EnemigoAbismo x && !x.isRemoved(), "ni quien los recibía: " + e);
                }
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después se sigue");
            }
        });
    }

    // --- Quinto círculo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato30", timeoutTicks = 900)
    public static void laDiscusionUneOSeparaSegunCuantosCalmen(GameTestHelper prueba) {
        jugar(prueba, QUINTO, PARTIDOS, primero -> {
            // Daniel, David: 0 calma y 1 duele
            int[][] votos = {{0, 0}, {1, 1}, {1, 0}, {0, 1}};
            int[] une = {6, -8, -4, -4};
            String[] cuantos = {"dos", "ninguno", "uno", "uno"}, solo = {"filo.8.daniel", "filo.10.daniel", "filo.12.daniel", "filo.15.david"};
            for (int k = 0; k < votos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, QUINTO, PARTIDOS);
                j.a.deDaniel = votos[k][0];
                j.a.deDavid = votos[k][1];
                j.hasta("quinto.discusion");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.SEPULTURERO);
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa, en " + k);
                for (int i = 0; i < 4; i++) prueba.assertTrue(dicho.contains(solo[i]) == (i == k), "cada final, el suyo: " + solo[i] + " en " + k);
                prueba.assertTrue(dicho.contains("filo.6.urraca") == (votos[k][0] == 1), "esa palabra no pasa sin más, en " + k);
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertValueEqual(j.p.decision("quinto.calma"), cuantos[k], "y se recuerda, en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato31", timeoutTicks = 1200)
    public static void cadaUnoOyeLoSuyoAlMismoTiempoYLuegoLoDiceONo(GameTestHelper prueba) {
        jugar(prueba, QUINTO, PARTIDOS, primero -> {
            // lo que ya habían confesado antes, lo que eligen ahora y lo que queda guardado
            boolean[] el = {false, false, true, false, false}, yo = {false, false, true, false, false};
            int[] david = {0, 1, 0, 2, 3}, daniel = {0, 1, 0, 0, 0};
            String[] suya = {Paso.CONFESAR, Paso.CONTAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR}, otra = {Paso.CONFESAR, Paso.CALLAR, Paso.CONTAR, null, null},
                    dice = {"manzana.15.daniel", "manzana.21.daniel", "manzana.17.daniel", "manzana.27.daniel", "manzana.30.david"};
            int[] une = {24, 2, 8, -2, -3};
            for (int k = 0; k < david.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, QUINTO, PARTIDOS);
                if (el[k]) j.p.anotar(Map.of("tercero.hambre/campanero", Paso.CONFESAR), 0, null);
                if (yo[k]) j.p.anotar(Map.of("cuarto.precio/sepulturero", Paso.CONFESAR), 0, null);
                j.hasta("quinto.reja");
                j.a.salta = false;
                int distintos = 0;
                while (Escenas.activa()) {
                    var m = Escenas.marcha();
                    var a = m.cuadro(Hermano.SEPULTURERO);
                    var b = m.cuadro(Hermano.CAMPANERO);
                    prueba.assertTrue(a.ticks() == b.ticks(), "duran lo mismo");
                    prueba.assertFalse(a.vista().toString().contains("dialogo.nueveabismos.reja.") || b.vista().toString().contains("dialogo.nueveabismos.nasa."), "ninguno lee lo del otro");
                    if (!a.vista().equals(b.vista())) distintos++;
                    for (Vecino x : j.vecinos()) prueba.assertTrue(x.broadcastToPlayer(j.david) == (x.quien() == Vecino.Quien.CABALLERO) && x.broadcastToPlayer(j.daniel) != x.broadcastToPlayer(j.david), "ni ve al del otro");
                    j.a.tick();
                }
                prueba.assertTrue(distintos > 400, "un buen rato: " + distintos);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "nasas") == 0, "y no queda nada");
                prueba.assertTrue(j.daniel.position().distanceTo(j.c.en("nasas", 0, 0, 0)) < 12 && j.david.position().distanceTo(j.c.en("locutorio", 0, 0, 0)) < 12, "cada uno sigue en su lado");
                j.a.salta = true;
                j.a.deDaniel = daniel[k];
                j.a.deDavid = david[k];
                j.hasta("quinto.caballero");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.SEPULTURERO);
                prueba.assertValueEqual(j.p.decision("quinto.caballero/campanero"), suya[k], "lo de David, en " + k);
                prueba.assertTrue(java.util.Objects.equals(j.p.decision("quinto.sitio/sepulturero"), otra[k]), "a Daniel solo se le pregunta si lo sabe, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa, en " + k);
                for (int i = 0; i < 5; i++) prueba.assertTrue(dicho.contains(dice[i]) == (i == k), "se dice lo que toca: " + dice[i] + " en " + k);
                j.c.tick();
                prueba.assertValueEqual(objetos(j, "rompeolas"), 0, "ni las migas");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato32", timeoutTicks = 900)
    public static void soloElVeLoQuePagaYDecideQuienLoHaVisto(GameTestHelper prueba) {
        jugar(prueba, QUINTO, ORILLA, primero -> {
            String[] que = {"preguntar", "dejarlo"};
            for (int k = 0; k < 2; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, QUINTO, ORILLA);
                j.a.deDaniel = k;
                j.a.deDavid = 1 - k;
                j.hasta("quinto.peaje");
                j.a.salta = false;
                while (Escenas.activa()) {
                    var a = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
                    prueba.assertTrue(a.ticks() == Escenas.marcha().cuadro(Hermano.CAMPANERO).ticks(), "duran lo mismo");
                    for (String s : new String[] {"peaje.12.david", "peaje.14.david", "peaje.15.nadie", "peaje.17.david"}) prueba.assertFalse(a.vista().toString().contains(s), "Daniel no lo lee: " + s);
                    j.a.tick();
                }
                prueba.assertValueEqual(j.p.decision("quinto.peaje"), que[k], "decide Daniel");
                j.c.tick();
                prueba.assertValueEqual(objetos(j, "amarrada"), 0, "y la mano se ha ido");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato33", timeoutTicks = 1600)
    public static void lasDelQuintoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, QUINTO, ORILLA, primero -> {
            String[] escenas = {"quinto.llegada", "quinto.peaje", "quinto.casa", "quinto.apuesta", "quinto.reproche", "quinto.cadena", "quinto.discusion", "quinto.reja", "quinto.caballero"},
                    salas = {"orilla", "amarrada", "casa", "banco", "brazo", "brazo", "horca", "nasas", "rompeolas"}, destinos = {"ines", "nueve", Paso.DESACUERDO};
            int[] zonas = {ORILLA, ORILLA, FONDO, BANCO, BRAZO, BRAZO, PARTIDOS, PARTIDOS, PARTIDOS};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, QUINTO, zonas[k]);
                j.p.anotar(Map.of("tercero.ines", destinos[k % 3]), 0, null);
                j.a.deDaniel = j.a.deDavid = k % 2;
                for (int paso : new int[] {0, 3, 6, 11}) {
                    j.c.saltarACita(escenas[k]);
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 30 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0, "no queda nada al cortar " + escenas[k] + " en " + paso);
                    for (var e : prueba.getLevel().getAllEntities()) prueba.assertFalse(e instanceof EnemigoAbismo x && !x.isRemoved(), "ni quien los recibía: " + e);
                }
                j.c.saltarACita(escenas[k]);
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después de " + escenas[k] + " se sigue");
                j.c.reiniciarZona();
            }
        });
    }

    // --- Sexto círculo -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato40", timeoutTicks = 900)
    public static void alDelArconSeLeSueltaSeLeDejaOSeVa(GameTestHelper prueba) {
        jugar(prueba, SEXTO, SACRISTIA, primero -> {
            int[][] votos = {{0, 0}, {1, 1}, {0, 1}, {1, 0}};
            String[] queda = {"perdonar", "dejar", Paso.DESACUERDO, Paso.DESACUERDO}, dice = {"haba.26.david", "haba.31.beltran", "haba.35.beltran", "haba.35.beltran"};
            int[] une = {3, 3, -4, -4};
            for (int k = 0; k < votos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, SACRISTIA);
                // si ya le dijo que firmó un papel, su hermano pregunta por él
                boolean sabe = k % 2 == 1;
                if (sabe) j.p.anotar(Map.of("cuarto.precio/sepulturero", Paso.CONFESAR), 0, null);
                j.a.deDaniel = votos[k][0];
                j.a.deDavid = votos[k][1];
                j.hasta("sexto.beltran");
                prueba.assertTrue(j.vecinos().stream().filter(v -> v.quien() == Vecino.Quien.BELTRAN).count() == 1, "solo hay uno");
                int v = j.p.vinculo();
                StringBuilder el = new StringBuilder(), otro = new StringBuilder();
                j.a.salta = false;
                for (int i = 0; Escenas.activa(); i++) {
                    prueba.assertTrue(i < 20_000, "la escena no se acaba");
                    var a = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
                    var b = Escenas.marcha().cuadro(Hermano.CAMPANERO);
                    prueba.assertTrue(a.ticks() == b.ticks(), "duran lo mismo");
                    if (i % 10 == 0) {
                        el.append(a.vista());
                        otro.append(b.vista());
                    }
                    j.a.tick();
                }
                prueba.assertTrue(el.indexOf("haba.8.nadie") > 0 && otro.indexOf("haba.8.nadie") < 0 && otro.indexOf("haba.7.nadie") < 0, "lo escrito lo lee solo Daniel");
                prueba.assertTrue(el.indexOf(sabe ? "haba.18.david" : "haba.16.david") > 0 && el.indexOf(sabe ? "haba.16.david" : "haba.18.david") < 0, "pregunta lo que toca, en " + k);
                prueba.assertTrue(el.indexOf(dice[k]) > 0, "se dice " + dice[k]);
                prueba.assertValueEqual(j.p.decision("sexto.beltran"), queda[k], "lo decidido");
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "sacristia") == 0, "ni él ni sus cadenas");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato41", timeoutTicks = 1200)
    public static void cadaUnoLeeLoSuyoYLuegoLoDiceONo(GameTestHelper prueba) {
        jugar(prueba, SEXTO, COLUMBARIO, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR}, dice = {"medio.9.david", "medio.14.david", "medio.17.david"};
            int[] une = {4, -2, -3};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, COLUMBARIO);
                j.a.deDaniel = k;
                j.hasta("sexto.losa");
                j.a.salta = false;
                while (Escenas.activa()) {
                    var a = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
                    var b = Escenas.marcha().cuadro(Hermano.CAMPANERO);
                    prueba.assertTrue(a.ticks() == b.ticks(), "duran lo mismo");
                    prueba.assertFalse(a.vista().toString().contains("dialogo.nueveabismos.nicho.") || b.vista().toString().contains("dialogo.nueveabismos.losa."), "ninguno lee lo del otro");
                    j.a.tick();
                }
                j.c.tick();
                prueba.assertTrue(objetos(j, "columbario") == 0 && objetos(j, "osario") == 0, "y no queda nada escrito");
                prueba.assertTrue(j.daniel.position().distanceTo(j.c.en("columbario", 15, 0, 6)) < 8 && j.david.position().distanceTo(j.c.en("osario", 0, 0, 0)) < 8, "cada uno sigue en su lado");
                j.a.salta = true;
                j.hasta("sexto.luz");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.CAMPANERO);
                prueba.assertValueEqual(j.p.decision("sexto.luz/sepulturero"), que[k], "lo de Daniel");
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa, en " + k);
                for (int i = 0; i < 3; i++) prueba.assertTrue(dicho.contains(dice[i]) == (i == k), "cada respuesta, la suya: " + dice[i] + " en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato42", timeoutTicks = 1200)
    public static void loQuePideCadaUnoSeRecuerda(GameTestHelper prueba) {
        jugar(prueba, SEXTO, NAVE_MAYOR, primero -> {
            String[] que = {"hermano", "pueblo", "nada"}, finales = {"rezo.8.daniel", "rezo.10.daniel", "rezo.13.daniel", "rezo.14.urraca", "rezo.15.urraca"};
            for (int k = 0; k < 9; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, NAVE_MAYOR);
                int a = j.a.deDaniel = k % 3, b = j.a.deDavid = k / 3, toca = a == b ? a : a == 2 || b == 2 ? 4 : 3;
                j.hasta("sexto.rezo");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.SEPULTURERO);
                prueba.assertTrue(que[a].equals(j.p.decision("sexto.rezo/sepulturero")) && que[b].equals(j.p.decision("sexto.rezo/campanero")), "se guarda lo de cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, a == b ? 3 : -4, "lo que une o separa, en " + k);
                for (int i = 0; i < finales.length; i++) prueba.assertTrue(dicho.contains(finales[i]) == (i == toca), "se dice lo que toca: " + finales[i] + " en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato43", timeoutTicks = 1600)
    public static void lasDelSextoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, SEXTO, EXPLANADA, primero -> {
            String[] escenas = {"sexto.llegada", "sexto.estatuas", "sexto.beltran", "sexto.molde", "sexto.hermanas", "sexto.confesionario", "sexto.losa", "sexto.luz", "sexto.rezo"},
                    salas = {"explanada", "portico", "sacristia", "cereria", "cereria", "confesionario", "columbario", "columbario", "nave_mayor"}, destinos = {"ines", "nueve", Paso.DESACUERDO};
            int[] zonas = {EXPLANADA, EXPLANADA, SACRISTIA, CERERIA, CERERIA, PENITENCIAL, COLUMBARIO, COLUMBARIO, NAVE_MAYOR};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, zonas[k]);
                j.p.anotar(Map.of("tercero.ines", destinos[k % 3]), 0, null);
                // la mitad de las veces, los dos han confesado ya que firmaron
                if (k % 2 == 0) j.p.anotar(Map.of("tercero.hambre/campanero", Paso.CONFESAR, "cuarto.precio/sepulturero", Paso.CONFESAR), 0, null);
                j.a.deDaniel = j.a.deDavid = k % 2;
                for (int paso : new int[] {0, 3, 6, 11}) {
                    j.c.saltarACita(escenas[k]);
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 30 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0, "no queda nada al cortar " + escenas[k] + " en " + paso);
                }
                j.c.saltarACita(escenas[k]);
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después de " + escenas[k] + " se sigue");
                j.c.reiniciarZona();
            }
        });
    }

    /** Las cuatro formas de acabar y las dos de corresponder: lo que se oye en cada lado, lo que une y lo que se recuerda. */
    @GameTest(template = "vacio", batch = "relato44", timeoutTicks = 1600)
    public static void cadaUnoOyeAlOtroSinSaberQuienEs(GameTestHelper prueba) {
        // lo que hace Daniel, lo que hace David, si corresponde el que falta, quién condena (1, Daniel; 2, David) y lo que queda
        Object[][] casos = {{true, true, null, 0, "dos", 24}, {true, true, null, 3, "dos", 16}, {true, false, true, 2, "dos", 18}, {true, false, false, 0, "daniel", 5},
                {false, true, true, 1, "dos", 18}, {false, true, false, 0, "david", 5}, {false, false, null, 1, "ninguno", -8}};
        jugar(prueba, SEXTO, PENITENCIAL, primero -> {
            for (int k = 0; k < casos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, PENITENCIAL);
                Object[] q = casos[k];
                boolean yo = (boolean) q[0], el = (boolean) q[1];
                int condena = (int) q[3];
                j.hasta("sexto.confesionario");
                int v = j.p.vinculo(), n = -1;
                j.a.salta = false;
                StringBuilder a = new StringBuilder(), b = new StringBuilder(), antes = new StringBuilder();
                boolean ciegos = true;
                for (int i = 0; Escenas.activa(); i++) {
                    prueba.assertTrue(i < 20_000, "la escena no se acaba");
                    if (n != Escenas.marcha().numero()) {
                        n = Escenas.marcha().numero();
                        var x = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
                        var y = Escenas.marcha().cuadro(Hermano.CAMPANERO);
                        prueba.assertTrue(x.ticks() == y.ticks(), "duran lo mismo");
                        a.append(x.vista());
                        b.append(y.vista());
                        if (x.vista().toString().contains("caras.1.nadie")) ciegos = false;
                        if (ciegos) antes.append(x.vista().toString().replaceAll("culpa\\.\\d\\.daniel|oido\\.\\d\\.daniel", ""));
                        for (var c : List.of(x, y)) if (c.duda().isPresent()) {
                            String p = c.duda().get().toString();
                            boolean suyo = c == x;
                            int voto = p.contains("sexto.sentencia") ? (condena & (suyo ? 1 : 2)) != 0 ? 1 : 0 : p.contains("sexto.confesion") ? (suyo ? yo : el) ? 0 : 1 : p.contains("sexto.corresponde") ? (boolean) q[2] ? 0 : 1 : (k + (suyo ? 0 : 1)) % 3;
                            if (suyo) j.a.deDaniel = voto; else j.a.deDavid = voto;
                        }
                    }
                    j.a.tick();
                }
                String en = ", en " + k;
                prueba.assertTrue(antes.indexOf("voz.nueveabismos.david") < 0 && antes.indexOf("voz.nueveabismos.sombra") > 0, "a David no se le nombra hasta que se ven" + en);
                prueba.assertTrue(a.indexOf(el ? "culpa.6.david" : "culpa.7.david") > 0 && b.indexOf(yo ? "culpa.6.daniel" : "culpa.7.daniel") > 0, "cada uno oye lo del otro" + en);
                boolean dos = q[4].equals("dos");
                for (StringBuilder s : List.of(a, b)) {
                    prueba.assertTrue(s.indexOf("lamina5") > 0 == dos && s.indexOf("papeles.8.david") > 0 == dos, "los papeles, solo si han hablado los dos" + en);
                    prueba.assertTrue(s.indexOf("nada.4.nadie") > 0 == q[4].equals("ninguno"), "quien aplaude, solo si no ha hablado ninguno" + en);
                    prueba.assertTrue(s.indexOf("verdad.3.david") > 0 == (dos || el) && s.indexOf("verdad.7.daniel") > 0 == (dos || yo), "se cuenta lo que se ha contado" + en);
                }
                prueba.assertValueEqual(j.p.vinculo() - v, q[5], "lo que une o separa" + en);
                j.a.salta = true;
                for (int i = 0; i < 40 && j.p.decision("sexto.verdad") == null; i++) j.c.tick();
                prueba.assertValueEqual(j.p.decision("sexto.verdad"), q[4], "lo que se recuerda" + en);
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "confesionario") == 0, "no queda nada" + en);
                for (int i = 0; i < 20_000 && j.p.zona() == PENITENCIAL; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > PENITENCIAL, "y se sigue" + en);
                j.c.reiniciarZona();
            }
        });
    }

    @BeforeBatch(batch = "relato44") public static void antes44(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato44") public static void tras44(ServerLevel n) { limpiar(n); }

    /** Lo que flota en esa sala sin ser un bloque. */
    private static int objetos(Juego j, String sala) {
        int n = 0;
        for (var e : j.prueba.getLevel().getAllEntities()) if (e instanceof Display && !e.isRemoved() && e.distanceToSqr(j.c.en(sala, 0, 0, 0)) < 1600) n++;
        return n;
    }

    @BeforeBatch(batch = "relato40") public static void antes40(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato40") public static void tras40(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato41") public static void antes41(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato41") public static void tras41(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato42") public static void antes42(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato42") public static void tras42(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato43") public static void antes43(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato43") public static void tras43(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato30") public static void antes30(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato30") public static void tras30(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato31") public static void antes31(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato31") public static void tras31(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato32") public static void antes32(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato32") public static void tras32(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato33") public static void antes33(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato33") public static void tras33(ServerLevel n) { limpiar(n); }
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
    @BeforeBatch(batch = "relato10") public static void antes10(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato10") public static void tras10(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato11") public static void antes11(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato11") public static void tras11(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato12") public static void antes12(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato12") public static void tras12(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato13") public static void antes13(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato13") public static void tras13(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato14") public static void antes14(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato14") public static void tras14(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato15") public static void antes15(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato15") public static void tras15(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato16") public static void antes16(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato16") public static void tras16(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato17") public static void antes17(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato17") public static void tras17(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato18") public static void antes18(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato18") public static void tras18(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato20") public static void antes20(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato20") public static void tras20(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato21") public static void antes21(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato21") public static void tras21(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato22") public static void antes22(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato22") public static void tras22(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato23") public static void antes23(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato23") public static void tras23(ServerLevel n) { limpiar(n); }

    private static void hastaRendirAlColoso(Juego j) {
        j.p.anotar(Map.of(), 0, "cuarto.coloso");
        rendir(j, "tesoro", com.nueveabismos.entidad.Coloso.class, "cuarto.coloso.fin");
    }

    @GameTest(template = "vacio", batch = "relato24", timeoutTicks = 1600)
    public static void elFinalDelCuartoEchaBienLasCuentas(GameTestHelper prueba) {
        jugar(prueba, CUARTO, TESORO, primero -> {
            String[] gil = {"pagar", "quitar", Paso.DESACUERDO}, ines = {"ines", "nueve", Paso.DESACUERDO}, precio = {Paso.CONFESAR, Paso.CALLAR, Paso.CONTAR};
            int[] suma = {42, 47, 41};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, CUARTO, TESORO);
                j.p.anotar(Map.of("cuarto.gil", gil[k], "tercero.ines", ines[k], "segundo.mencia", k == 2 ? "baile" : "verdad", "cuarto.precio/sepulturero", precio[k], "cuarto.moneda", k == 0 ? "gastada" : "conservada", "cuarto.oferta/campanero", k == 1 ? "aceptada" : "no"), 0, null);
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("tesoro")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    j.daniel.moveTo(j.c.en("tesoro", -1, 0, -14));
                    j.david.moveTo(j.c.en("tesoro", 1, 0, -14));
                    for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("cuarto.coloso"), "se presenta");
                j.a.salta = false;
                boolean ganga = false;
                while (Escenas.activa()) {
                    ganga |= Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString().contains("coloso.7.david");
                    j.a.tick();
                }
                prueba.assertTrue(ganga == (k != 1), "David dice lo que sabe del precio, " + precio[k]);
                j.a.salta = true;
                hastaRendirAlColoso(j);
                for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
                prueba.assertFalse(Escenas.activa(), "se acaba");
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.fail("no queda nadie de la pelea: " + e);
                if (!Escenas.activa()) j.hasta("cuarto.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "cuarto.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0;
                boolean cuenta = false, trato = false;
                while (Escenas.activa()) {
                    String v = Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString();
                    cuenta |= v.contains("liquidacion.n" + suma[k] + ".david");
                    trato |= v.contains("liquidacion.15.david");
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(x -> x.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, suma[k], "los que han vuelto con " + gil[k] + " y " + ines[k]);
                prueba.assertTrue(cuenta && trato == (k == 1), "y las cuentas de David son las mismas");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "tesoro") == 0, "y no queda ninguno: " + objetos(j, "tesoro"));
            }
        });
    }

    /** Bloques de más en el aire de la sala: lo que se monta para la escena. */
    private static int andamios(Juego j) {
        int n = 0;
        Vec3 o = j.c.en("tesoro", 0, 0, 7);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(o.add(-6, 3, -5)), BlockPos.containing(o.add(6, 20, 5)))) if (!j.prueba.getLevel().getBlockState(p).isAir()) n++;
        return n;
    }

    @GameTest(template = "vacio", batch = "relato25", timeoutTicks = 1600)
    public static void cortarOFallarElFinalDelCuartoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, CUARTO, TESORO, j -> {
            var luz = j.c.ambiente();
            hastaRendirAlColoso(j);
            Escenas.cortar();
            j.c.reiniciarZona();
            int aire = andamios(j);
            for (int paso : new int[] {1, 3, 5, 9, 12, 14}) {
                hastaRendirAlColoso(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 6; i++) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.c.ambiente() == luz && objetos(j, "tesoro") == 0 && andamios(j) == aire, "nada al cortar en " + paso + ": " + objetos(j, "tesoro") + " " + andamios(j) + " de " + aire);
            }
            for (int fallo = 1; fallo <= 6; fallo++) {
                if (!j.c.peleando()) hastaRendirAlColoso(j);
                else rendir(j, "tesoro", com.nueveabismos.entidad.Coloso.class, "cuarto.coloso.fin");
                // los de antes, bien; este, no
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertFalse(e.isNoAi(), "y vuelve a pelear");
                prueba.assertTrue(j.c.peleando() && andamios(j) == aire, "no se da por ganada, y no queda nada montado: " + andamios(j) + " de " + aire);
                double suelo = j.c.en("tesoro", 0, 0, 0).y;
                for (ServerPlayer x : List.of(j.daniel, j.david)) prueba.assertTrue(x.getY() < suelo + 2, "con los dos en el suelo: " + (x.getY() - suelo));
            }
            rendir(j, "tesoro", com.nueveabismos.entidad.Coloso.class, "cuarto.coloso.fin");
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("cuarto.cierre");
            j.a.salta = false;
            for (int i = 0; i < 200; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz, "ni del cierre");
        });
    }

    @BeforeBatch(batch = "relato24") public static void antes24(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato24") public static void tras24(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato25") public static void antes25(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato25") public static void tras25(ServerLevel n) { limpiar(n); }

    private static void hastaRendirAlBarquero(Juego j) {
        j.p.anotar(Map.of(), 0, "quinto.barquero");
        rendir(j, "quilla", com.nueveabismos.entidad.Barquero.class, "quinto.barquero.fin");
    }

    @GameTest(template = "vacio", batch = "relato26", timeoutTicks = 1600)
    public static void elFinalDelQuintoEchaBienLasCuentas(GameTestHelper prueba) {
        jugar(prueba, QUINTO, QUILLA, primero -> {
            String[] gil = {"pagar", "quitar", Paso.DESACUERDO}, ines = {"ines", "nueve", Paso.DESACUERDO}, apuesta = {"primero", "segundo", "ninguno"}, calma = {"dos", "uno", "ninguno"};
            int[] suma = {53, 58, 52};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, QUINTO, QUILLA);
                j.p.anotar(Map.of("cuarto.gil", gil[k], "tercero.ines", ines[k], "segundo.mencia", k == 2 ? "baile" : "verdad", "quinto.apuesta", apuesta[k], "quinto.calma", calma[k], "quinto.peaje", k == 0 ? "preguntar" : "dejarlo",
                        "quinto.caballero/campanero", k == 2 ? Paso.CALLAR : Paso.CONTAR, "quinto.sitio/sepulturero", k == 0 ? Paso.CONFESAR : Paso.CALLAR), 0, null);
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("quilla")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    j.daniel.moveTo(j.c.en("quilla", -1, 0, -14));
                    j.david.moveTo(j.c.en("quilla", 1, 0, -14));
                    for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("quinto.barquero"), "se presenta");
                j.a.salta = false;
                boolean botones = false;
                while (Escenas.activa()) {
                    botones |= Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString().contains("sombrero.10.barquero");
                    j.a.tick();
                }
                prueba.assertTrue(botones == (k == 0), "lo de los botones, solo si Daniel preguntó");
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertFalse(e.isNoAi(), "y al acabar, pelea");
                EnemigoAbismo jefe = enemigosVivos(j).stream().filter(e -> e instanceof com.nueveabismos.entidad.Barquero).findFirst().orElseThrow();
                double centro = j.c.en("quilla", 0, 0, 0).x;
                for (int i = 0; i < 200 && (Math.abs(jefe.getX() - centro) < 20 || jefe.oculto()); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) x.setHealth(x.getMaxHealth());
                    jefe.tick();
                    j.c.tick();
                }
                prueba.assertTrue(Math.abs(jefe.getX() - centro) > 20, "y se va a la borda, que es donde empieza: " + jefe.position().subtract(j.c.en("quilla", 0, 0, 0)));
                j.a.salta = true;
                hastaRendirAlBarquero(j);
                for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
                prueba.assertFalse(Escenas.activa(), "se acaba");
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.fail("no queda nadie de la pelea: " + e);
                if (!Escenas.activa()) j.hasta("quinto.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "quinto.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0;
                String dicho = "";
                while (Escenas.activa()) {
                    String v = Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString();
                    for (String q : new String[] {"n" + suma[k] + ".david", "5.daniel", "6.daniel", "7.daniel", "10.daniel", "12.david", "14.david", "16.daniel", "19.daniel", "22.david"}) if (v.contains("lona." + q) && !dicho.contains(" " + q)) dicho += " " + q;
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(x -> x.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, suma[k], "los que han vuelto con " + gil[k] + " y " + ines[k]);
                prueba.assertValueEqual(dicho, " n" + suma[k] + ".david" + new String[] {" 5.daniel 10.daniel 16.daniel", " 6.daniel 12.david 19.daniel", " 7.daniel 14.david 22.david"}[k], "y lo que se dicen depende de lo que han hecho");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "quilla") == 0, "y no queda ninguno: " + objetos(j, "quilla"));
            }
        });
    }

    private static int enSuHombro(Juego j) {
        int n = 0;
        Vec3 o = j.c.en("quilla", 0, 0, 28);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(o.add(-6, 3, -5)), BlockPos.containing(o.add(6, 12, 3)))) if (j.prueba.getLevel().getBlockState(p).is(net.minecraft.world.level.block.Blocks.BARRIER)) n++;
        return n;
    }

    @GameTest(template = "vacio", batch = "relato27", timeoutTicks = 1600)
    public static void cortarOFallarElFinalDelQuintoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, QUINTO, QUILLA, j -> {
            var luz = j.c.ambiente();
            for (int paso : new int[] {1, 3, 5, 8, 9, 11, 13}) {
                hastaRendirAlBarquero(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 6; i++) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.c.ambiente() == luz && objetos(j, "quilla") == 0 && enSuHombro(j) == 0, "nada al cortar en " + paso + ": " + objetos(j, "quilla") + " " + enSuHombro(j));
            }
            for (int fallo = 1; fallo <= 6; fallo++) {
                if (!j.c.peleando()) hastaRendirAlBarquero(j);
                else rendir(j, "quilla", com.nueveabismos.entidad.Barquero.class, "quinto.barquero.fin");
                // los de antes, bien; este, no
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertFalse(e.isNoAi(), "y vuelve a pelear");
                prueba.assertTrue(j.c.peleando() && enSuHombro(j) == 0 && objetos(j, "quilla") == 0, "no se da por ganada, y no queda nada montado: " + objetos(j, "quilla"));
                double suelo = j.c.en("quilla", 0, 0, 0).y;
                for (ServerPlayer x : List.of(j.daniel, j.david)) prueba.assertTrue(x.getY() < suelo + 2, "con los dos en cubierta: " + (x.getY() - suelo));
            }
            rendir(j, "quilla", com.nueveabismos.entidad.Barquero.class, "quinto.barquero.fin");
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("quinto.cierre");
            j.a.salta = false;
            for (int i = 0; i < 200; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz, "ni del cierre");
        });
    }

    @BeforeBatch(batch = "relato26") public static void antes26(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato26") public static void tras26(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato27") public static void antes27(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato27") public static void tras27(ServerLevel n) { limpiar(n); }

    private static final int ALTAR = 15;

    private static void hastaRendirAlPapa(Juego j) {
        j.p.anotar(Map.of(), 0, "sexto.papa");
        rendir(j, "altar_mayor", com.nueveabismos.entidad.Papa.class, "sexto.papa.fin");
    }

    @GameTest(template = "vacio", batch = "relato50", timeoutTicks = 1600)
    public static void elFinalDelSextoEchaBienLasCuentas(GameTestHelper prueba) {
        jugar(prueba, SEXTO, ALTAR, primero -> {
            String[] gil = {"pagar", "quitar", Paso.DESACUERDO, "pagar"}, ines = {"ines", "nueve", Paso.DESACUERDO, "nueve"}, cura = {"perdonar", "dejar", Paso.DESACUERDO, "perdonar"}, verdad = {"dos", "daniel", "ninguno", "david"};
            int[] suma = {66, 70, 64, 74};
            for (int k = 0; k < 4; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEXTO, ALTAR);
                j.p.anotar(Map.of("cuarto.gil", gil[k], "tercero.ines", ines[k], "segundo.mencia", k == 2 ? "baile" : "verdad", "sexto.beltran", cura[k], "sexto.verdad", verdad[k]), 0, null);
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("altar_mayor")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    j.daniel.moveTo(j.c.en("altar_mayor", -1, 0, -8));
                    j.david.moveTo(j.c.en("altar_mayor", 1, 0, -8));
                    for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("sexto.papa"), "se presenta");
                j.a.salta = false;
                String dicho = "";
                while (Escenas.activa()) {
                    String v = Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString();
                    for (String q : new String[] {"9", "11", "13"}) if (v.contains("pontifice." + q + ".papa") && !dicho.contains(" " + q)) dicho += " " + q;
                    j.a.tick();
                }
                prueba.assertValueEqual(dicho, new String[] {" 9", " 13", " 11", " 13"}[k], "sabe lo que se han dicho");
                double suelo = j.c.en("altar_mayor", 0, 0, 0).y;
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi() && e.getY() < suelo + 0.5, "y al acabar baja y pelea");
                j.a.salta = true;
                hastaRendirAlPapa(j);
                for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
                prueba.assertFalse(Escenas.activa(), "se acaba");
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.fail("no queda nadie de la pelea: " + e);
                if (!Escenas.activa()) j.hasta("sexto.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "sexto.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0;
                dicho = "";
                while (Escenas.activa()) {
                    String v = Escenas.marcha().cuadro(Hermano.CAMPANERO).vista().toString();
                    for (String q : new String[] {"4.urraca", "5.urraca", "n" + suma[k] + ".david", "7.david", "9.david", "11.david", "14.urraca", "16.david", "18.daniel", "21.daniel"}) if (v.contains("tizne." + q) && !dicho.contains(" " + q)) dicho += " " + q;
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(x -> x.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, suma[k], "los que han vuelto con " + gil[k] + ", " + ines[k] + " y " + cura[k]);
                prueba.assertValueEqual(dicho, (k == 0 || k == 3 ? " 4.urraca" : " 5.urraca") + " n" + suma[k] + ".david" + new String[] {" 7.david 14.urraca", " 9.david 16.david", " 11.david 21.daniel", " 7.david 18.daniel"}[k], "y lo que se dicen depende de lo que han hecho");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "altar_mayor") == 0, "y no queda ninguno: " + objetos(j, "altar_mayor"));
            }
            // cualquier cuenta que pueda salir tiene su frase
            for (int n = 59; n <= 74; n++) prueba.assertTrue(com.nueveabismos.escena.Lectura.existe("tizne.n" + n + ".david"), "falta la cuenta " + n);
        });
    }

    @GameTest(template = "vacio", batch = "relato51", timeoutTicks = 1600)
    public static void cortarOFallarElFinalDelSextoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, SEXTO, ALTAR, j -> {
            var luz = j.c.ambiente();
            for (int paso : new int[] {1, 2, 4, 6, 8, 10, 12, 13}) {
                hastaRendirAlPapa(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 6; i++) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.c.ambiente() == luz && objetos(j, "altar_mayor") == 0, "nada al cortar en " + paso + ": " + objetos(j, "altar_mayor"));
            }
            double suelo = j.c.en("altar_mayor", 0, 0, 0).y;
            for (int fallo = 1; fallo <= 6; fallo++) {
                if (!j.c.peleando()) hastaRendirAlPapa(j);
                else rendir(j, "altar_mayor", com.nueveabismos.entidad.Papa.class, "sexto.papa.fin");
                // los de antes, bien; este, no
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi() && e.getY() < suelo + 0.5 && !(e instanceof com.nueveabismos.entidad.Papa p && (p.sinTiara() || p.deshecho())), "y vuelve a pelear, entero y abajo");
                prueba.assertTrue(j.c.peleando() && objetos(j, "altar_mayor") == 0, "no se da por ganada, y no queda nada montado: " + objetos(j, "altar_mayor"));
                for (ServerPlayer x : List.of(j.daniel, j.david)) prueba.assertTrue(x.getY() < suelo + 0.9, "con los dos abajo: " + (x.getY() - suelo));
            }
            rendir(j, "altar_mayor", com.nueveabismos.entidad.Papa.class, "sexto.papa.fin");
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("sexto.cierre");
            j.a.salta = false;
            for (int i = 0; i < 200; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz, "ni del cierre");
        });
    }

    @BeforeBatch(batch = "relato50") public static void antes50(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato50") public static void tras50(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato51") public static void antes51(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato51") public static void tras51(ServerLevel n) { limpiar(n); }

    // --- Séptimo círculo ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato52", timeoutTicks = 1200)
    public static void seQuedaSigueOCalla(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, APARTADO, primero -> {
            int[][] votos = {{0, 0}, {1, 1}, {0, 1}, {1, 0}};
            String[] queda = {"quedarse", "seguir", Paso.DESACUERDO, Paso.DESACUERDO}, dice = {"leonor.24.urraca", "leonor.31.urraca", "leonor.36.nadie", "leonor.36.nadie"};
            int[] une = {3, 3, -4, -4};
            for (int k = 0; k < votos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEPTIMO, APARTADO);
                j.a.deDaniel = votos[k][0];
                j.a.deDavid = votos[k][1];
                j.hasta("septimo.leonor");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.CAMPANERO);
                prueba.assertValueEqual(j.p.decision("septimo.leonor"), queda[k], "lo decidido");
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa");
                for (String d : List.of("leonor.24.urraca", "leonor.31.urraca", "leonor.36.nadie")) prueba.assertTrue(dicho.contains(d) == d.equals(dice[k]), "se dice lo que toca: " + d + " en " + k);
                for (int i = 0; i < 6; i++) j.c.tick();
                prueba.assertValueEqual(j.vecinos().stream().filter(x -> x.quien() == Vecino.Quien.URRACA && x.postura() == Vecino.Postura.SENTADO).count(), k == 0 ? 1L : 0L, "si se queda, ahí sigue sentada");
                prueba.assertValueEqual(j.vecinos().size(), k == 0 ? 1 : 0, "y no hay nadie más");
                j.c.reiniciarZona();
                j.vecinos().forEach(Vecino::discard);
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato53", timeoutTicks = 1600)
    public static void soloUnoOyeLaCampana(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, TROPEL, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR}, finales = {"bel.9.urraca", "bel.11.ines", "bel.13.nadie", "bel.17.daniel", "bel.19.daniel", "bel.22.david"};
            int[] une = {4, -2, -3};
            // lo que elige David, si Daniel contó lo suyo, qué fue de Urraca y qué fue de Inés
            Object[][] casos = {{0, true, "seguir", "ines", 0}, {0, true, "quedarse", "ines", 1}, {0, true, Paso.DESACUERDO, "nueve", 2}, {0, false, "seguir", "ines", 3}, {1, true, "seguir", "ines", 4}, {2, true, "seguir", "ines", 5}};
            for (int k = 0; k < casos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEPTIMO, TROPEL);
                int elige = j.a.deDavid = (int) casos[k][0];
                j.p.anotar(Map.of("sexto.luz/sepulturero", (boolean) casos[k][1] ? Paso.CONTAR : Paso.CALLAR, "septimo.leonor", (String) casos[k][2], "tercero.ines", (String) casos[k][3]), 0, null);
                j.c.saltarACita("septimo.bel");
                j.hasta("septimo.bel");
                int v = j.p.vinculo();
                StringBuilder dicho = new StringBuilder();
                j.a.salta = false;
                for (int i = 0; Escenas.activa(); i++) {
                    prueba.assertTrue(i < 20_000, "la escena no se acaba");
                    var a = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
                    var b = Escenas.marcha().cuadro(Hermano.CAMPANERO);
                    prueba.assertTrue(a.ticks() == b.ticks(), "duran lo mismo");
                    String deDaniel = a.vista().toString(), deDavid = b.vista().toString();
                    prueba.assertFalse(deDaniel.contains("dialogo.nueveabismos.sordo.") || deDaniel.contains("septimo.sordo.bel") || deDavid.contains("dialogo.nueveabismos.llama."), "cada uno, lo suyo");
                    if (i % 10 == 0) dicho.append(deDaniel);
                    j.a.tick();
                }
                j.a.salta = true;
                prueba.assertValueEqual(j.p.decision("septimo.bel/campanero"), que[elige], "lo de David");
                prueba.assertValueEqual(j.p.vinculo() - v, une[elige], "lo que une o separa, en " + k);
                for (int i = 0; i < finales.length; i++) prueba.assertTrue(dicho.indexOf(finales[i]) >= 0 == (i == (int) casos[k][4]), "se dice lo que toca: " + finales[i] + " en " + k);
                j.c.tick();
                prueba.assertTrue(objetos(j, "tropel") == 0, "y los que huían ya no están");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato54", timeoutTicks = 1600)
    public static void quienVaDelante(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, LOMA17, primero -> {
            String[] que = {"delante", "detras", "juntos"}, finales = {"vispera.23.daniel", "vispera.26.david", "vispera.28.daniel", "vispera.30.david", "vispera.32.daniel", "vispera.34.david"},
                    verdad = {"dos", "daniel", "david", "ninguno"}, cuenta = {"vispera.8.daniel", "vispera.13.david", "vispera.18.daniel", "vispera.19.nadie"};
            for (int k = 0; k < 9; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEPTIMO, LOMA17);
                int a = j.a.deDaniel = k % 3, b = j.a.deDavid = k / 3, toca = a == b ? a : a == 0 && b == 1 ? 3 : a == 1 && b == 0 ? 4 : 5;
                // la última vez, sin haber pasado por la escena que lo decide
                if (k < 8) j.p.anotar(Map.of("sexto.verdad", verdad[k % 4]), 0, null);
                j.hasta("septimo.vispera");
                int v = j.p.vinculo();
                String dicho = seDice(j, Hermano.SEPULTURERO);
                prueba.assertTrue(que[a].equals(j.p.decision("septimo.vispera/sepulturero")) && que[b].equals(j.p.decision("septimo.vispera/campanero")), "se guarda lo de cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, toca >= 2 && toca <= 4 ? 3 : -4, "une entenderse, no decir lo mismo, en " + k);
                for (int i = 0; i < finales.length; i++) prueba.assertTrue(dicho.contains(finales[i]) == (i == toca), "se dice lo que toca: " + finales[i] + " en " + k);
                for (int i = 0; i < 4; i++) prueba.assertTrue(dicho.contains(cuenta[i]) == (i == (k < 8 ? k % 4 : 3)), "y lo que saben: " + cuenta[i] + " en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato55", timeoutTicks = 2400)
    public static void lasDelSeptimoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, RIBERA, primero -> {
            String[] escenas = {"septimo.llegada", "septimo.venda", "septimo.leonor", "septimo.vispera", "septimo.bel", "septimo.puesto", "septimo.hoyo"},
                    salas = {"ribera", "espesura", "apartado", "loma", "tropel", "fila", "yermo"}, destinos = {"ines", "nueve", Paso.DESACUERDO};
            int[] zonas = {RIBERA, ESPESURA, APARTADO, LOMA17, TROPEL, FILA, YERMO};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEPTIMO, zonas[k]);
                Map<String, String> sabe = Map.of("tercero.ines", destinos[k % 3], "septimo.ramas", k % 2 == 0 ? "respetadas" : "cortadas", "sexto.confesion/sepulturero", k % 2 == 0 ? Paso.CONFESAR : Paso.CALLAR);
                j.p.anotar(sabe, 0, null);
                j.a.deDaniel = j.a.deDavid = k % 2;
                for (int paso : new int[] {0, 3, 9, 17}) {
                    j.c.saltarACita(escenas[k]);
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 30 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0 && objetos(j, "vado") == 0 && enemigosVivos(j).isEmpty(), "no queda nada al cortar " + escenas[k] + " en " + paso);
                }
                j.c.saltarACita(escenas[k]);
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después de " + escenas[k] + " se sigue");
                j.c.reiniciarZona();
                j.vecinos().forEach(Vecino::discard);
            }
        });
    }

    @BeforeBatch(batch = "relato52") public static void antes52(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato52") public static void tras52(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato53") public static void antes53(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato53") public static void tras53(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato54") public static void antes54(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato54") public static void tras54(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato55") public static void antes55(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato55") public static void tras55(ServerLevel n) { limpiar(n); }

    private static final int FOSA = 22;

    private static void hastaRendirATome(Juego j) {
        j.p.anotar(Map.of(), 0, "septimo.haba.escena");
        rendir(j, "fosa", com.nueveabismos.entidad.Tome.class, "septimo.tome.fin");
    }

    /** Lo que se dice hasta que acaba la escena, acertando todos los botones. */
    private static String dichoAcertando(Juego j) {
        StringBuilder s = new StringBuilder();
        int n = -1;
        j.a.salta = false;
        for (int i = 0; i < 40_000 && Escenas.activa(); i++) {
            if (n != Escenas.marcha().numero()) {
                n = Escenas.marcha().numero();
                s.append(Escenas.marcha().cuadro(Hermano.CAMPANERO).vista());
            }
            acertar(j, i);
        }
        j.prueba.assertFalse(Escenas.activa(), "se acaba");
        return s.toString();
    }

    @GameTest(template = "vacio", batch = "relato56", timeoutTicks = 2400)
    public static void loDeTomeDependeDeLosDosYDeSuHija(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, FOSA, primero -> {
            String[] ines = {"ines", "ines", "nueve", Paso.DESACUERDO, "ines", "nueve"}, sabe = {Paso.CONFESAR, Paso.CALLAR, Paso.CONFESAR, Paso.CALLAR, Paso.CALLAR, Paso.CALLAR};
            int[][] votos = {{0, 0}, {1, 1}, {0, 0}, {0, 0}, {0, 1}, {1, 0}};
            // lo último que se dice en cada final
            String[] acaba = {"molinera.13.ines", "molinera.26.daniel", "molinera.8.daniel", "molinera.18.ines", "molinera.31.david", "molinera.8.daniel"}, cierra = {"retal.6.david", "retal.10.david", "retal.10.david", "retal.6.david", "retal.8.david", "retal.10.david"};
            for (int k = 0; k < votos.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, SEPTIMO, FOSA);
                j.p.anotar(Map.of("tercero.ines", ines[k], "sexto.confesion/sepulturero", sabe[k], "septimo.leonor", k % 2 == 0 ? "seguir" : "quedarse", "cuarto.gil", "pagar", "sexto.beltran", "perdonar", "segundo.mencia", "verdad"), 0, null);
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("fosa")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    j.daniel.moveTo(j.c.en("fosa", -1, 0, -4));
                    j.david.moveTo(j.c.en("fosa", 1, 0, -4));
                    for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("septimo.haba.escena"), "se presenta");
                int v = j.p.vinculo();
                String dicho = dichoAcertando(j);
                boolean dijo = sabe[k].equals(Paso.CONFESAR);
                prueba.assertTrue(dicho.contains("negra.9.daniel") == dijo && dicho.contains("negra.15.daniel") != dijo, "lo confiesa o lo descubren, en " + k);
                prueba.assertTrue(dicho.contains("negra.4.nadie") == !ines[k].equals("nueve"), "tapa el Farol si va en él");
                prueba.assertValueEqual(j.p.vinculo() - v, dijo ? 0 : -12, "y lo que separa");
                prueba.assertValueEqual(j.p.decision("septimo.haba"), dijo ? "confesada" : "descubierta", "queda apuntado");
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi(), "y pelea");
                j.a.deDaniel = votos[k][0];
                j.a.deDavid = votos[k][1];
                j.a.salta = true;
                hastaRendirATome(j);
                dicho = dichoAcertando(j);
                for (String d : List.of(acaba)) prueba.assertTrue(dicho.contains(d) == d.equals(acaba[k]), "el final que toca: " + d + " en " + k);
                j.a.salta = true;
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                prueba.assertTrue(enemigosVivos(j).isEmpty(), "no queda nadie de la pelea");
                if (!Escenas.activa()) j.hasta("septimo.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "septimo.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0, suma = ines[k].equals("ines") ? 76 : ines[k].equals("nueve") ? 84 : 81;
                StringBuilder s = new StringBuilder();
                int n = -1;
                while (Escenas.activa()) {
                    if (n != Escenas.marcha().numero()) {
                        n = Escenas.marcha().numero();
                        s.append(Escenas.marcha().cuadro(Hermano.CAMPANERO).vista());
                    }
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(x -> x.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, suma, "los que duermen en " + k);
                prueba.assertTrue(s.toString().contains("retal.n" + suma + ".david"), "y David los cuenta");
                for (String d : List.of("retal.6.david", "retal.8.david", "retal.10.david")) prueba.assertTrue(s.toString().contains(d) == d.equals(cierra[k]), "lo que dicen de él: " + d + " en " + k);
                prueba.assertTrue(s.toString().contains("retal.3.urraca") == (k % 2 == 0) && s.toString().contains("retal.13.david") != dijo, "y lo demás, en " + k);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "fosa") == 0, "y no queda nada: " + objetos(j, "fosa"));
                j.c.reiniciarZona();
            }
            for (int n = 69; n <= 84; n++) prueba.assertTrue(com.nueveabismos.escena.Lectura.existe("retal.n" + n + ".david"), "falta la cuenta " + n);
        });
    }

    @GameTest(template = "vacio", batch = "relato57", timeoutTicks = 2400)
    public static void cortarOFallarElFinalDelSeptimoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, SEPTIMO, FOSA, j -> {
            var luz = j.c.ambiente();
            j.p.anotar(Map.of("tercero.ines", "ines"), 0, null);
            for (int paso : new int[] {1, 3, 5, 8, 11, 13, 15, 19, 26, 31}) {
                hastaRendirATome(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 30; i++) if (Escenas.activa()) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.vecinos().isEmpty() && j.c.ambiente() == luz && objetos(j, "fosa") == 0, "nada al cortar en " + paso + ": " + objetos(j, "fosa"));
            }
            double suelo = j.c.en("fosa", 0, 0, 0).y;
            for (int fallo = 1; fallo <= 6; fallo++) {
                if (!j.c.peleando()) hastaRendirATome(j);
                else rendir(j, "fosa", com.nueveabismos.entidad.Tome.class, "septimo.tome.fin");
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 400 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi() && Math.abs(e.getY() - suelo) < 0.6 && !(e instanceof com.nueveabismos.entidad.Tome p && p.sinEspada()), "y vuelve a pelear, con su espada");
                prueba.assertTrue(j.c.peleando() && objetos(j, "fosa") == 0, "no se da por ganada, y no queda nada montado: " + objetos(j, "fosa"));
            }
            rendir(j, "fosa", com.nueveabismos.entidad.Tome.class, "septimo.tome.fin");
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("septimo.cierre");
            j.a.salta = false;
            for (int i = 0; i < 240; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz && objetos(j, "fosa") == 0, "ni del cierre");
        });
    }

    @BeforeBatch(batch = "relato56") public static void antes56(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato56") public static void tras56(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato57") public static void antes57(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato57") public static void tras57(ServerLevel n) { limpiar(n); }

    // --- Octavo círculo ----------------------------------------------------------------------------

    /** Hasta el final de la escena, sin saltarse nada: lo que lee cada uno. Con dos respuestas se da la primera; con tres, la segunda. */
    private static String[] leen(Juego j, int[] daniel, int[] david) {
        StringBuilder a = new StringBuilder(), b = new StringBuilder();
        j.a.salta = false;
        for (int i = 0, n = -1; Escenas.activa(); i++) {
            j.prueba.assertTrue(i < 20_000, "la escena no se acaba");
            var uno = Escenas.marcha().cuadro(Hermano.SEPULTURERO);
            var otro = Escenas.marcha().cuadro(Hermano.CAMPANERO);
            j.prueba.assertTrue(uno.ticks() == otro.ticks(), "duran lo mismo");
            if (uno.duda().isPresent()) {
                int k = uno.duda().get().opciones().size() - 2;
                j.a.deDaniel = daniel[k];
                j.a.deDavid = david[k];
            }
            if (n != Escenas.marcha().numero()) {
                a.append(uno.vista());
                b.append(otro.vista());
            }
            n = Escenas.marcha().numero();
            j.a.tick();
        }
        j.a.salta = true;
        return new String[] {a.toString(), b.toString()};
    }

    @GameTest(template = "vacio", batch = "relato156", timeoutTicks = 2400)
    public static void tresRespuestasYUnaDescubre(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, CAMERINOS, primero -> {
            String[] secreto = {Paso.CONTAR, Paso.CALLAR}, salida = {"pasar", "ceder", "prueba"};
            // qué cuenta, qué responde (Daniel y David) y si David ya lo había contado antes
            int[][] casos = {{0, 2, 0, 2, 0}, {1, 0, 0, 1, 1}, {0, 1, 1, 2, 0}, {1, 2, 1, 0, 1}};
            for (int k = 0; k < casos.length; k++) {
                int[] q = casos[k];
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, CAMERINOS);
                if (q[4] == 1) j.p.anotar(Map.of("sexto.confesion/campanero", Paso.CONFESAR), 0, null);
                j.c.saltarACita("octavo.falso");
                j.hasta("octavo.falso");
                for (ServerPlayer x : List.of(j.daniel, j.david)) x.setHealth(x.getMaxHealth());
                int v = j.p.vinculo();
                String[] leido = leen(j, new int[] {q[0], q[1]}, new int[] {q[2], q[3]});
                prueba.assertTrue(secreto[q[0]].equals(j.p.decision("octavo.secreto/sepulturero")) && secreto[q[2]].equals(j.p.decision("octavo.secreto/campanero")), "lo que cuenta cada uno, en " + k);
                prueba.assertTrue(salida[q[1]].equals(j.p.decision("octavo.falso/sepulturero")) && salida[q[3]].equals(j.p.decision("octavo.falso/campanero")), "y lo que responde, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, (q[0] == 0 ? 4 : -2) + (q[2] == 0 ? 4 : -2), "lo que une o separa, en " + k);
                String suyo = q[2] == 1 ? "doble.25.david" : q[4] == 1 ? "doble.23.david" : "doble.21.david", mio = q[0] == 0 ? "doble.17.daniel" : "doble.19.daniel";
                for (String l : leido) prueba.assertTrue(l.contains(suyo) && l.contains(mio), "lo que dice cada uno se oye en los dos cuartos, en " + k);
                for (String d : List.of("doble.21.david", "doble.23.david", "doble.25.david")) prueba.assertTrue(leido[1].contains(d) == d.equals(suyo), "y solo lo que toca: " + d);
                prueba.assertTrue(leido[0].contains("doble.1.nadie") && !leido[1].contains("doble.1.nadie") && !leido[0].contains("doble.2.nadie"), "cada uno, su espejo");
                prueba.assertTrue(j.daniel.isAlive() && j.daniel.getHealth() < j.daniel.getMaxHealth() == (q[1] != 2), "a quien se fía le duele, en " + k + ": " + j.daniel.getHealth());
                prueba.assertTrue(j.david.isAlive() && j.david.getHealth() < j.david.getMaxHealth() == (q[3] != 2), "y al otro, en " + k + ": " + j.david.getHealth());
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && enemigosVivos(j).isEmpty(), "y no queda ninguno de los falsos");

                j.c.saltarACita("octavo.reencuentro");
                j.hasta("octavo.reencuentro");
                leido = leen(j, new int[2], new int[2]);
                String[] luego = {"primero.10.daniel", "primero.18.daniel", "primero.21.daniel", "primero.23.david"};
                int toca = q[2] == 0 ? q[4] : 2 + q[4];
                for (int i = 0; i < luego.length; i++) prueba.assertTrue(leido[0].contains(luego[i]) == (i == toca), "después se habla de lo que se oyó: " + luego[i] + " en " + k);
                prueba.assertTrue(leido[0].contains("primero.27.nadie") == (q[0] == 0) && leido[0].contains("primero.30.david") == (q[0] == 1), "y del frío, en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato157", timeoutTicks = 2400)
    public static void quienSeSientaALaMesa(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, CASA_GRANDE, primero -> {
            String[] que = {"quedarse", "levantarse"}, finales = {"caldo.54.nadie", "caldo.31.nadie", "caldo.35.nadie", "caldo.27.nadie"};
            for (int k = 0; k < 4; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, CASA_GRANDE);
                int a = k % 2, b = k / 2, toca = a == 0 && b == 0 ? 0 : a == 0 ? 1 : b == 0 ? 2 : 3;
                // quién empeñó su voz: nadie, Daniel, David o los dos
                boolean sinA = k % 2 == 1, sinB = k >= 2;
                j.p.anotar(Map.of("cuarto.empeno/sepulturero", sinA ? "voz" : "padre", "cuarto.empeno/campanero", sinB ? "voz" : "padre"), 0, null);
                j.c.saltarACita("octavo.cena");
                j.hasta("octavo.cena");
                int v = j.p.vinculo();
                String[] leido = leen(j, new int[] {a, 0}, new int[] {b, 0});
                prueba.assertTrue(que[a].equals(j.p.decision("octavo.cena/sepulturero")) && que[b].equals(j.p.decision("octavo.cena/campanero")), "lo de cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, a == b ? 3 : -4, "lo que une o separa, en " + k);
                for (int i = 0; i < 4; i++) for (String l : leido) prueba.assertTrue(l.contains(finales[i]) == (i == toca), "acaba como toca: " + finales[i] + " en " + k);
                prueba.assertTrue(leido[0].contains("caldo.18.quien") == sinA && leido[0].contains("caldo.18.madre") != sinA && leido[1].contains("caldo.18.quien") == sinB && leido[1].contains("caldo.18.madre") != sinB, "solo la reconoce quien la recuerda, en " + k);
                j.c.reiniciarZona();
                prueba.assertTrue(enemigosVivos(j).isEmpty(), "y no se queda en la cocina");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato158", timeoutTicks = 1600)
    public static void laFuncionEsLaSuya(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, CORRAL, primero -> {
            // la que bailaba, la niña, los doce, lo que se dijeron, el amigo, y las frases que salen
            Object[][] casos = {
                    {"baile", "ines", "pagar", "dos", "llevar", List.of(6, 13, 17, 22, 30)},
                    {"verdad", "nueve", "quitar", "daniel", "llevar", List.of(8, 10, 19, 24, 33)},
                    {"verdad", Paso.DESACUERDO, Paso.DESACUERDO, "david", Paso.DESACUERDO, List.of(8, 15, 20, 26, 31)},
                    {"baile", "ines", "pagar", "ninguno", "rematar", List.of(6, 13, 17, 28, 32)}};
            for (int k = 0; k < casos.length; k++) {
                Object[] q = casos[k];
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, CORRAL);
                j.p.anotar(Map.of("segundo.mencia", (String) q[0], "tercero.ines", (String) q[1], "cuarto.gil", (String) q[2], "sexto.verdad", (String) q[3], "septimo.tome", (String) q[4]), 0, null);
                j.c.saltarACita("octavo.comedia");
                j.hasta("octavo.comedia");
                String leido = leen(j, new int[2], new int[2])[0];
                for (int i : new int[] {6, 8, 10, 13, 15, 17, 19, 20, 22, 24, 26, 28, 30, 31, 32, 33}) prueba.assertTrue(leido.contains("comedia." + i + ".") == ((List<?>) q[5]).contains(i), "representan lo que pasó: " + i + " en " + k);
                for (String t : List.of("acto_uno", "acto_dos", "acto_tres", "acto_fin")) prueba.assertFalse(j.c.abierta(t), "y recogen los telones: " + t);
                j.c.reiniciarZona();
                prueba.assertTrue(enemigosVivos(j).isEmpty(), "no queda ningún cómico");
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato159", timeoutTicks = 3000)
    public static void lasDelOctavoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, ALMACEN, primero -> {
            String[] escenas = {"octavo.vecinos", "octavo.comedia", "octavo.falso", "octavo.reencuentro", "octavo.cena", "octavo.cartel"}, salas = {"almacen", "corral", "tocador_uno", "espejos", "casa_grande", "ambigu"},
                    leonor = {"seguir", "quedarse", Paso.DESACUERDO};
            int[] zonas = {ALMACEN, CORRAL, CAMERINOS, CAMERINOS, CASA_GRANDE, AMBIGU};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, zonas[k]);
                j.p.anotar(Map.of("septimo.leonor", leonor[k % 3], "tercero.ines", "ines", "sexto.confesion/campanero", k % 2 == 0 ? Paso.CONFESAR : Paso.CALLAR), 0, null);
                j.a.deDaniel = j.a.deDavid = k % 2;
                for (int paso : new int[] {0, 3, 9, 17}) {
                    j.c.saltarACita(escenas[k]);
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 30 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0 && enemigosVivos(j).isEmpty(), "no queda nada al cortar " + escenas[k] + " en " + paso);
                }
                j.c.saltarACita(escenas[k]);
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después de " + escenas[k] + " se sigue");
                j.c.reiniciarZona();
                j.vecinos().forEach(Vecino::discard);
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato160", timeoutTicks = 2400)
    public static void elPaseoSeAcabaEntreLosDos(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, VILLA, primero -> {
            String[] nina = {"ines", "nueve", Paso.DESACUERDO}, dice = {"alegria.6.ines", "alegria.8.ines", "alegria.11.ines"};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, VILLA);
                j.p.anotar(Map.of("tercero.ines", nina[k], "septimo.leonor", k == 1 ? "quedarse" : "seguir"), 0, null);
                j.hasta("octavo.sol");
                String leido = leen(j, new int[2], new int[2])[0];
                for (int i = 0; i < 3; i++) prueba.assertTrue(leido.contains(dice[i]) == (i == k), "lo suyo: " + dice[i] + " en " + k);
                // a su aire: sin señalar nada, tarda lo que tiene que tardar
                j.c.tick();
                Estreno e = j.c.mecanica(Estreno.class);
                j.c.tick();
                Vec3 plaza = j.c.en("villa", 5, 0, 0);
                for (ServerPlayer x : List.of(j.daniel, j.david)) ir(x, plaza);
                int gente = j.vecinos().size();
                prueba.assertTrue(gente > 15 && e.gente().size() >= gente, "está todo el pueblo: " + gente);
                int tarda = 0;
                if (k == 0) for (; !e.parado() && tarda < 5000; tarda++) j.c.tick();
                else for (; !e.parado() && tarda < 5000; tarda++) j.a.tick();
                prueba.assertValueEqual(e.vistas(), k == 0 ? 0 : 3, "lo que han señalado");
                prueba.assertTrue(k == 0 ? Math.abs(tarda - Estreno.DURA) < 5 : tarda < Estreno.DURA / 2, "con las tres corre más: " + tarda);
                // uno solo, por mucho que golpee, no basta
                for (ServerPlayer x : List.of(j.daniel, j.david)) ir(x, j.c.en("villa", 5, 0, -3));
                for (int i = 0; i < 600; i++) {
                    var f = j.c.faena(Hermano.CAMPANERO);
                    if (f != null && f.alcanza(j.david)) f.alPulsar().accept(j.david);
                    j.c.tick();
                }
                prueba.assertTrue(e.golpes(Hermano.CAMPANERO) == Estreno.GOLPES && e.golpes(Hermano.SEPULTURERO) == 0 && !Escenas.activa(), "falta el otro");
                j.hasta("octavo.desgarro");
                for (Vecino v : e.gente()) prueba.assertTrue(v.distanceTo(j.david) > 2, "nadie se les echa encima");
                leido = leen(j, new int[2], new int[2])[0];
                prueba.assertTrue(leido.contains("desgarro.12.urraca") == (k != 1), "ella, si sigue con ellos");
                prueba.assertTrue(j.c.abierta("cielo"), "se ha rasgado");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "villa") == 0, "y no queda nadie");
                for (int i = 0; i < 20_000 && j.p.zona() == VILLA; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > VILLA, "se sigue");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato161", timeoutTicks = 2400)
    public static void elPaseoCortadoVuelveAEmpezar(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, VILLA, j -> {
            for (String escena : List.of("octavo.sol", "octavo.desgarro")) for (int paso : new int[] {0, 5, 11, 14, 17}) {
                j.c.saltarACita(escena);
                j.hasta(escena);
                j.a.salta = false;
                for (int i = 0; i < 20_000 && Escenas.activa() && Escenas.marcha().indice() < paso; i++) j.a.tick();
                prueba.assertTrue(!Escenas.activa() || Escenas.marcha().indice() >= paso, "se llega al paso " + paso + " de " + escena);
                for (int i = 0; i < 40 && Escenas.activa(); i++) j.a.tick();
                if (Escenas.activa()) Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "villa") == 0 && !j.c.abierta("cielo"), "no queda nada al cortar " + escena + " en " + paso);
            }
            // a medio paseo, y ya parado
            for (int cuanto : new int[] {300, Estreno.DURA + 200}) {
                j.c.saltarAJava("estreno");
                for (ServerPlayer x : List.of(j.daniel, j.david)) ir(x, j.c.en("villa", 5, 0, -3));
                for (int i = 0; i < cuanto; i++) j.c.tick();
                prueba.assertTrue(j.c.mecanica(Estreno.class).parado() == (cuanto > Estreno.DURA) && !j.vecinos().isEmpty(), "en marcha");
                j.c.reiniciarZona();
                prueba.assertTrue(j.vecinos().isEmpty() && j.c.faena(Hermano.CAMPANERO) == null && j.c.faena(Hermano.SEPULTURERO) == null, "no queda nada tras " + cuanto);
            }
        });
    }

    @BeforeBatch(batch = "relato160") public static void antes160(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato160") public static void tras160(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato161") public static void antes161(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato161") public static void tras161(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato156") public static void antes156(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato156") public static void tras156(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato157") public static void antes157(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato157") public static void tras157(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato158") public static void antes158(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato158") public static void tras158(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato159") public static void antes159(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato159") public static void tras159(ServerLevel n) { limpiar(n); }

    private static final int ESCENARIO = 22;

    private static void hastaRendirALaSierpe(Juego j) {
        j.p.anotar(Map.of(), 0, "octavo.sierpe");
        rendir(j, "escenario", com.nueveabismos.entidad.Sierpe.class, "octavo.sierpe.fin");
    }

    @GameTest(template = "vacio", batch = "relato162", timeoutTicks = 2400)
    public static void loDeEneroSeSabeOSeDescubre(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, ESCENARIO, primero -> {
            // lo contó en el confesionario, lo dijo tras el espejo, o nada
            String[] confeso = {Paso.CONFESAR, Paso.CALLAR, Paso.CALLAR}, espejo = {Paso.CALLAR, Paso.CONTAR, Paso.CALLAR}, cura = {"perdonar", "dejar", Paso.DESACUERDO}, ines = {"ines", "nueve", Paso.DESACUERDO};
            int[] cuenta = {91, 98, 96};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, OCTAVO, ESCENARIO);
                j.p.anotar(Map.of("sexto.confesion/campanero", confeso[k], "octavo.secreto/campanero", espejo[k], "sexto.beltran", cura[k], "tercero.ines", ines[k], "septimo.leonor", k == 1 ? "quedarse" : "seguir", "cuarto.gil", "pagar", "segundo.mencia", "verdad"), 0, null);
                for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("escenario")); i++) j.a.tick();
                for (int i = 0; i < 500 && !Escenas.activa(); i++) {
                    j.daniel.moveTo(j.c.en("escenario", -1, 0, -10));
                    j.david.moveTo(j.c.en("escenario", 1, 0, -10));
                    for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    j.c.tick();
                }
                prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("octavo.sierpe"), "se presenta");
                int v = j.p.vinculo();
                String dicho = dichoAcertando(j);
                boolean sabe = k < 2;
                prueba.assertTrue(dicho.contains("piel.20.daniel") == sabe && dicho.contains("piel.17.david") != sabe, "la interrumpe o se entera, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, sabe ? 0 : -12, "y lo que separa");
                prueba.assertValueEqual(j.p.decision("octavo.enero"), sabe ? "sabida" : "descubierta", "queda apuntado");
                double suelo = j.c.en("escenario", 0, 0, 0).y;
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi() && Math.abs(e.getY() - suelo) < 0.6, "y pelea, arriba: " + (e.getY() - suelo));
                prueba.assertTrue(objetos(j, "escenario") == 0, "sin nada de la escena");
                hastaRendirALaSierpe(j);
                dicho = dichoAcertando(j);
                prueba.assertTrue(dicho.contains("ruego.4.nadie") && dicho.contains("ruego.8.nadie"), "el final");
                j.a.salta = true;
                for (int i = 0; i < 60; i++) if (!Escenas.activa()) j.a.tick();
                prueba.assertTrue(enemigosVivos(j).isEmpty(), "no queda nadie de la pelea");
                if (!Escenas.activa()) j.hasta("octavo.cierre");
                prueba.assertValueEqual(Escenas.marcha().escena.id(), "octavo.cierre", "y después, el cierre");
                j.a.salta = false;
                int t = 0, n = -1;
                StringBuilder s = new StringBuilder();
                while (Escenas.activa()) {
                    if (n != Escenas.marcha().numero()) {
                        n = Escenas.marcha().numero();
                        s.append(Escenas.marcha().cuadro(Hermano.CAMPANERO).vista());
                    }
                    j.a.tick();
                    t = Math.max(t, (int) j.vecinos().stream().filter(x -> x.postura() == Vecino.Postura.TUMBADO).count());
                }
                prueba.assertValueEqual(t, cuenta[k], "los que duermen en " + k);
                prueba.assertTrue(s.toString().contains("reparto.n" + cuenta[k] + ".david"), "y David los cuenta");
                prueba.assertTrue(s.toString().contains("reparto.8.david") == (k == 2), "el cura, si estaba escondido");
                prueba.assertTrue(s.toString().contains("reparto.15.nadie") != sabe && s.toString().contains("reparto.18.daniel") == sabe, "y lo de enero");
                prueba.assertTrue(s.toString().contains("reparto.3.urraca") == (k != 1), "ella, si sigue");
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "escenario") == 0, "y no queda nada: " + objetos(j, "escenario"));
                j.c.reiniciarZona();
            }
            for (int n = 84; n <= 100; n++) prueba.assertTrue(com.nueveabismos.escena.Lectura.existe("reparto.n" + n + ".david"), "falta la cuenta " + n);
        });
    }

    @GameTest(template = "vacio", batch = "relato163", timeoutTicks = 2400)
    public static void cortarOFallarElFinalDelOctavoNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, OCTAVO, ESCENARIO, j -> {
            var luz = j.c.ambiente();
            for (int paso : new int[] {1, 3, 6, 10, 13, 15, 16, 17, 19}) {
                hastaRendirALaSierpe(j);
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                for (int i = 0; i < 30; i++) if (Escenas.activa()) acertar(j, 1);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.vecinos().isEmpty() && j.c.ambiente() == luz && objetos(j, "escenario") == 0, "nada al cortar en " + paso + ": " + objetos(j, "escenario"));
            }
            double suelo = j.c.en("escenario", 0, 0, 0).y;
            for (int fallo = 1; fallo <= 7; fallo++) {
                if (!j.c.peleando()) hastaRendirALaSierpe(j);
                else rendir(j, "escenario", com.nueveabismos.entidad.Sierpe.class, "octavo.sierpe.fin");
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 500 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                for (EnemigoAbismo e : enemigosVivos(j)) prueba.assertTrue(!e.isNoAi() && Math.abs(e.getY() - suelo) < 0.6 && e instanceof com.nueveabismos.entidad.Sierpe p && p.cara() == com.nueveabismos.entidad.Sierpe.DOBLE, "y vuelve a pelear, con su cara");
                prueba.assertTrue(j.c.peleando() && objetos(j, "escenario") == 0, "no se da por ganada, y no queda nada montado: " + objetos(j, "escenario"));
            }
            rendir(j, "escenario", com.nueveabismos.entidad.Sierpe.class, "octavo.sierpe.fin");
            for (int i = 0; i < 20_000 && Escenas.activa(); i++) acertar(j, i);
            j.hasta("octavo.cierre");
            j.a.salta = false;
            for (int i = 0; i < 240; i++) j.a.tick();
            Escenas.cortar();
            j.c.reiniciarZona();
            prueba.assertTrue(j.vecinos().isEmpty() && j.c.ambiente() == luz && objetos(j, "escenario") == 0, "ni del cierre");
        });
    }

    @BeforeBatch(batch = "relato162") public static void antes162(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato162") public static void tras162(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato163") public static void antes163(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato163") public static void tras163(ServerLevel n) { limpiar(n); }

    // --- Noveno círculo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "relato170", timeoutTicks = 3000)
    public static void loQueSeHaceConElHielo(GameTestHelper prueba) {
        jugar(prueba, NOVENO, UMBRAL, primero -> {
            String[] que = {"romper", "dejar"}, leonor = {"seguir", Paso.DESACUERDO, "quedarse", "seguir"}, finales = {"umbrales.59.martin", "umbrales.63.martin", "umbrales.68.david", "umbrales.71.daniel"};
            int[][] votos = {{0, 0}, {1, 1}, {0, 1}, {1, 0}};
            int[] une = {5, 0, -4, -4};
            for (int k = 0; k < 4; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, UMBRAL);
                // quién empeñó esa cara: nadie, Daniel, David o los dos
                boolean sinA = k % 2 == 1, sinB = k >= 2;
                j.p.anotar(Map.of("cuarto.empeno/sepulturero", sinA ? "padre" : "voz", "cuarto.empeno/campanero", sinB ? "padre" : "nadar", "septimo.leonor", leonor[k]), 0, null);
                j.hasta("noveno.martin");
                prueba.assertValueEqual(j.vecinos().size(), 1, "ya estaba ahí, y solo hay uno");
                int v = j.p.vinculo();
                String[] leido = leen(j, new int[] {votos[k][0], 0}, new int[] {votos[k][1], 0});
                prueba.assertTrue(que[votos[k][0]].equals(j.p.decision("noveno.martin/sepulturero")) && que[votos[k][1]].equals(j.p.decision("noveno.martin/campanero")), "lo de cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, une[k], "lo que une o separa, en " + k);
                String[] sabe = {"umbrales.2.daniel", "umbrales.6.david", "umbrales.12.daniel", "umbrales.20.daniel"}, ella = {"umbrales.42.urraca", "umbrales.46.urraca", "umbrales.50.martin"};
                for (String l : leido) {
                    for (int i = 0; i < 4; i++) prueba.assertTrue(l.contains(finales[i]) == (i == k), "acaba como toca: " + finales[i] + " en " + k);
                    for (int i = 0; i < 4; i++) prueba.assertTrue(l.contains(sabe[i]) == (i == k), "lo reconoce quien lo recuerda: " + sabe[i] + " en " + k);
                    for (int i = 0; i < 3; i++) prueba.assertTrue(l.contains(ella[i]) == (i == k % 3), "y habla quien toca: " + ella[i] + " en " + k);
                }
                boolean consejo = leido[0].contains("umbrales.55.martin");
                prueba.assertTrue(consejo == (k != 1), "lo que sabe del oficio, en " + k);
                j.hasta("noveno.aldaba");
                prueba.assertValueEqual(j.vecinos().size(), k == 0 ? 0 : 1, "sigue ahí si no lo han sacado, en " + k);
                String luego = leen(j, new int[2], new int[2])[0];
                prueba.assertTrue(consejo || luego.contains("aldaba.7.martin"), "el consejo se oye siempre");
                prueba.assertTrue(luego.contains("aldaba.4.nadie") == (k == 0) && luego.contains("aldaba.12.martin") == (k > 1), "y tras la puerta, lo suyo, en " + k);
                for (int i = 0; i < 20; i++) j.a.tick();
                prueba.assertValueEqual(j.vecinos().size(), k == 0 ? 0 : 1, "y ahí se queda, en " + k);
                for (int i = 0; i < 20_000 && j.p.zona() == UMBRAL; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > UMBRAL, "y se sigue");
                j.c.reiniciarZona();
                j.vecinos().forEach(Vecino::discard);
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato171", timeoutTicks = 3000)
    public static void loQueCadaUnoVeEnSuHielo(GameTestHelper prueba) {
        jugar(prueba, NOVENO, LUNA, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
            int[] une = {4, -2, -3};
            String[][] luego = {{"24.daniel", "33.david", "37.david"}, {"35.daniel", "28.nadie", "41.david"}, {"39.daniel", "43.daniel", "31.nadie"}};
            for (int k = 0; k < 9; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, LUNA);
                j.c.saltarACita("noveno.espejo");
                j.hasta("noveno.espejo");
                int v = j.p.vinculo(), a = k / 3, b = k % 3;
                // de tres respuestas, «leen» da la segunda de la lista
                String[] leido = leen(j, new int[] {0, a}, new int[] {0, b});
                prueba.assertTrue(que[a].equals(j.p.decision("noveno.espejo/sepulturero")) && que[b].equals(j.p.decision("noveno.espejo/campanero")), "lo que dice cada uno, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, une[a] + une[b], "lo que une o separa, en " + k);
                prueba.assertTrue(leido[0].contains("azogue.12.acreedor") && !leido[0].contains("azogue.5.acreedor") && leido[1].contains("azogue.5.acreedor") && !leido[1].contains("azogue.12.acreedor"), "cada uno, lo suyo");
                for (int x = 0; x < 3; x++) for (int y = 0; y < 3; y++) for (String l : leido) prueba.assertTrue(l.contains("azogue." + luego[x][y]) == (x == a && y == b), "y lo que queda entre los dos: " + luego[x][y] + " en " + k);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "luna") == 0, "y no queda nadie en el hielo");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato172", timeoutTicks = 3000)
    public static void quienCantaEnLaNieve(GameTestHelper prueba) {
        jugar(prueba, NOVENO, CAMINO, primero -> {
            String[] fue = {"libre", "dejado", Paso.DESACUERDO}, dice = {"copla.8.rodrigo", "copla.10.daniel", "copla.16.nadie"};
            for (int k = 0; k < 3; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, CAMINO);
                j.p.anotar(Map.of("primero.rodrigo", fue[k]), 0, null);
                j.hasta("noveno.canto");
                String leido = leen(j, new int[2], new int[2])[0];
                for (int i = 0; i < 3; i++) prueba.assertTrue(leido.contains(dice[i]) == (i == k), dice[i] + " en " + fue[k]);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato174", timeoutTicks = 3000)
    public static void loQueQuedabaPorDecirJuntoAlFuego(GameTestHelper prueba) {
        jugar(prueba, NOVENO, VIGILIA, primero -> {
            String[] que = {Paso.CONFESAR, Paso.CALLAR}, empeno = {"voz", "nadar"}, rio = {null, "brasas.15.daniel", "brasas.21.david", "brasas.25.david"};
            // qué dijo cada uno en su día, el Vínculo con el que llegan y qué contestan
            int[][] casos = {{0, 0, 60, 0, 0}, {0, 0, 60, 1, 1}, {1, 0, 50, 0, 0}, {0, 1, 40, 0, 1}, {0, 0, 39, 0, 0}, {1, 1, 20, 0, 0}, {1, 0, 40, 0, 1}};
            for (int k = 0; k < casos.length; k++) {
                int[] d = casos[k];
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, VIGILIA);
                j.p.anotar(Map.of("sexto.confesion/sepulturero", que[1 - d[0]], "sexto.confesion/campanero", que[1 - d[1]], "cuarto.empeno/sepulturero", empeno[k % 2], "cuarto.empeno/campanero", empeno[k / 2 % 2]), d[2] - j.p.vinculo(), null);
                j.c.saltarACita("noveno.vigilia");
                j.hasta("noveno.vigilia");
                j.a.deDavid = d[4];
                String leido = leen(j, new int[] {d[3]}, new int[] {d[4]})[0];
                boolean puede = d[2] >= 40, a = d[0] == 0, b = d[1] == 0;
                prueba.assertTrue(java.util.Objects.equals(j.p.decision("noveno.confesion/sepulturero"), a && puede ? que[d[3]] : null), "lo de Daniel, en " + k);
                prueba.assertTrue(java.util.Objects.equals(j.p.decision("noveno.confesion/campanero"), b && puede ? que[d[4]] : null), "lo de David, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - d[2], !puede ? 0 : (a ? d[3] == 0 ? 12 : -2 : 0) + (b ? d[4] == 0 ? 12 : -2 : 0), "lo que une, en " + k);
                String[] sale = {"brasas.34.david", "brasas.39.david", "brasas.42.nadie", "brasas.45.nadie", "brasas.46.nadie", "brasas.47.nadie", "brasas.50.daniel"};
                boolean[] toca = {a && puede && d[3] == 0, b && puede && d[4] == 0, a && puede && d[3] == 1, b && puede && d[4] == 1, a && !puede, b && !puede, !a && !b};
                for (int i = 0; i < sale.length; i++) prueba.assertTrue(leido.contains(sale[i]) == toca[i], sale[i] + " en " + k);
                for (int i = 1; i < 4; i++) prueba.assertTrue(leido.contains(rio[i]) == (i == k % 4), "y el río, " + rio[i] + " en " + k);
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato175", timeoutTicks = 3000)
    public static void dosMitadesYLosQueSeDespiden(GameTestHelper prueba) {
        jugar(prueba, NOVENO, VIGILIA, primero -> {
            String[] que = {Paso.CONTAR, Paso.CALLAR}, leonor = {"seguir", Paso.DESACUERDO, "quedarse"}, ines = {"ines", "nueve", Paso.DESACUERDO}, rodrigo = {"libre", "dejado", Paso.DESACUERDO};
            // si lo contó cada uno en su día, y lo que contesta ahora
            int[][] casos = {{0, 0, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}, {0, 0, 1, 1}, {1, 1, 0, 0}, {1, 0, 0, 0}, {0, 1, 1, 0}};
            for (int k = 0; k < casos.length; k++) {
                int[] d = casos[k];
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, VIGILIA);
                j.p.anotar(Map.of("sexto.luz/sepulturero", que[1 - d[0]], "septimo.bel/campanero", que[1 - d[1]], "septimo.leonor", leonor[k % 3], "tercero.ines", ines[k % 3], "primero.rodrigo", rodrigo[k % 3], "septimo.tome", "llevar"), (k % 2 == 0 ? 80 : 50) - j.p.vinculo(), null);
                j.c.saltarACita("noveno.adioses");
                j.hasta("noveno.adioses");
                int v = j.p.vinculo();
                j.a.deDavid = d[3];
                String leido = leen(j, new int[] {d[2]}, new int[] {d[3]})[0];
                boolean a = d[0] == 0, b = d[1] == 0, luz = !a || d[2] == 0, bel = !b || d[3] == 0;
                prueba.assertTrue(java.util.Objects.equals(j.p.decision("noveno.nombre/sepulturero"), a ? que[d[2]] : null), "la de Daniel, en " + k);
                prueba.assertTrue(java.util.Objects.equals(j.p.decision("noveno.nombre/campanero"), b ? que[d[3]] : null), "la de David, en " + k);
                prueba.assertValueEqual(j.p.vinculo() - v, (a ? d[2] == 0 ? 4 : -2 : 0) + (b ? d[3] == 0 ? 4 : -2 : 0), "lo que une, en " + k);
                String[] sale = {"vela_final.2.daniel", "vela_final.5.nadie", "vela_final.8.david", "vela_final.11.nadie", "vela_final.16.nadie", "vela_final.20.nadie",
                        "vela_final.31.daniel", "vela_final.35.nadie", "vela_final.40.ines", "vela_final.46.urraca", "vela_final.48.david", "vela_final.56.daniel", "vela_final.60.david"};
                boolean[] toca = {a && luz, a && luz && !bel, b && bel, b && bel && !luz, (a || b) && luz && bel, !a && !b, k % 3 == 0, k % 3 != 1, k % 3 != 1, k % 3 != 2, k % 3 == 2, k % 2 == 0, true};
                for (int i = 0; i < sale.length; i++) prueba.assertTrue(leido.contains(sale[i]) == toca[i], sale[i] + " en " + k);
                j.c.tick();
                prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, "vigilia") == 0, "y no queda nadie mirando");
                for (int i = 0; i < 20_000 && j.p.zona() == VIGILIA; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > VIGILIA, "y se sigue");
                j.c.reiniciarZona();
            }
        });
    }

    @GameTest(template = "vacio", batch = "relato173", timeoutTicks = 3000)
    public static void lasDelNovenoCortadasNoDejanNada(GameTestHelper prueba) {
        jugar(prueba, NOVENO, HELADA, primero -> {
            String[] escenas = {"noveno.llegada", "noveno.debajo", "noveno.canto", "noveno.martin", "noveno.aldaba", "noveno.espejo", "noveno.vigilia", "noveno.adioses"}, salas = {"orilla", "claro", "camino", "umbral", "umbral", "luna", "vigilia", "vigilia"};
            int[] zonas = {HELADA, CLARO, CAMINO, UMBRAL, UMBRAL, LUNA, VIGILIA, VIGILIA};
            for (int k = 0; k < zonas.length; k++) {
                Juego j = k == 0 ? primero : new Juego(prueba, primero.daniel, primero.david, NOVENO, zonas[k]);
                j.p.anotar(Map.of("septimo.leonor", "seguir", "tercero.ines", "ines"), 0, null);
                for (int paso : new int[] {0, 2, 5, 34, 40}) {
                    j.c.saltarACita(escenas[k]);
                    j.hasta(escenas[k]);
                    j.a.salta = false;
                    while (Escenas.activa() && Escenas.marcha().indice() < paso) j.a.tick();
                    for (int i = 0; i < 30 && Escenas.activa(); i++) j.a.tick();
                    if (Escenas.activa()) Escenas.cortar();
                    j.c.reiniciarZona();
                    j.a.salta = true;
                    prueba.assertTrue(j.vecinos().isEmpty() && objetos(j, salas[k]) == 0, "no queda nada al cortar " + escenas[k] + " en " + paso);
                }
                j.c.saltarACita(escenas[k]);
                j.hasta(escenas[k]);
                j.acabarEscena();
                for (int i = 0; i < 20_000 && j.p.zona() == zonas[k]; i++) j.a.tick();
                prueba.assertTrue(j.p.zona() > zonas[k], "y después de " + escenas[k] + " se sigue");
                j.c.reiniciarZona();
                j.vecinos().forEach(Vecino::discard);
            }
        });
    }

    // --- El último jefe -----------------------------------------------------------------------------------

    private static final int FOSA_NOVENA = 21;

    private static boolean ultimaArriba(Juego j) { return !j.c.abierta("ala_2_i"); }
    /** Barreras de la escena que se hayan quedado puestas. */
    private static int barreras(Juego j) {
        int n = 0;
        for (int x = -6; x <= 3; x++) for (int z = -15; z <= -7; z++) for (int y = 5; y <= 12; y++) if (j.prueba.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(j.c.en("fosa", x, y, z))).is(net.minecraft.world.level.block.Blocks.BARRIER)) n++;
        return n;
    }

    @GameTest(template = "vacio", batch = "relato176", timeoutTicks = 2400)
    public static void laUltimaAlaSeArrancaYNoDejaNada(GameTestHelper prueba) {
        jugar(prueba, NOVENO, FOSA_NOVENA, j -> {
            for (int i = 0; i < 3000 && !(j.c.peleando() && Automata.campo(j.c).equals("fosa")); i++) j.a.tick();
            for (int i = 0; i < 600 && !Escenas.activa(); i++) {
                j.daniel.moveTo(j.c.en("fosa", -1, 0, -16));
                j.david.moveTo(j.c.en("fosa", 1, 0, -16));
                for (EnemigoAbismo e : j.c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                j.c.tick();
            }
            prueba.assertTrue(Escenas.activa() && Escenas.marcha().escena.id().equals("noveno.caido"), "se presenta");
            prueba.assertValueEqual(j.vecinos().size(), 1, "y se le ve dentro");
            String dicho = dichoAcertando(j);
            for (int i = 1; i <= 12; i++) prueba.assertTrue(dicho.contains("corazon." + i + "."), "dice la " + i);
            j.a.salta = true;
            var quien = com.nueveabismos.entidad.Caido.class;
            for (int paso : new int[] {1, 3, 5, 6, 7, 8, 9, 10, 12}) {
                rendir(j, "fosa", quien, "noveno.caido.mitad");
                j.a.salta = false;
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                Escenas.cortar();
                j.c.reiniciarZona();
                j.a.salta = true;
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.vecinos().isEmpty() && barreras(j) == 0 && ultimaArriba(j), "nada al cortar en " + paso);
            }
            for (int fallo = 1; fallo <= 5; fallo++) {
                rendir(j, "fosa", quien, "noveno.caido.mitad");
                for (int i = 0, bien = 1, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (bien++ >= (fallo == 1 ? 1 : 2)) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 500 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertTrue(j.c.peleando() && barreras(j) == 0 && ultimaArriba(j) && enemigosVivos(j).stream().allMatch(quien::isInstance), "y se vuelve a pelear, con el ala en su sitio, en " + fallo);
            }
            rendir(j, "fosa", quien, "noveno.caido.mitad");
            dicho = dichoAcertando(j);
            for (int i = 13; i <= 18; i++) prueba.assertTrue(dicho.contains("corazon." + i + "."), "dice la " + i);
            for (int i = 0; i < 5; i++) j.c.tick();
            prueba.assertTrue(j.c.peleando() && !enemigosVivos(j).isEmpty() && barreras(j) == 0 && !ultimaArriba(j), "sigue, sin el ala");
        });
    }

    /** Hasta la última escena, pasando por la de en medio. */
    private static void hastaLaMano(Juego j) {
        rendir(j, "fosa", com.nueveabismos.entidad.Caido.class, "noveno.caido.mitad");
        dichoAcertando(j);
        rendir(j, "fosa", com.nueveabismos.entidad.Caido.class, "noveno.caido.mano");
    }

    private static boolean limpio(Juego j) { return !j.c.abierta("pecho") && !Automata.subida(j.c); }

    @GameTest(template = "vacio", batch = "relato177", timeoutTicks = 2400)
    public static void loSacanDeLaManoYNoQuedaNada(GameTestHelper prueba) {
        jugar(prueba, NOVENO, FOSA_NOVENA, j -> {
            j.p.anotar(Map.of(), 0, "noveno.caido");
            var quien = com.nueveabismos.entidad.Caido.class;
            for (int paso : new int[] {1, 4, 8, 10, 14, 15, 17}) {
                hastaLaMano(j);
                for (int i = 0; Escenas.activa() && Escenas.marcha().indice() < paso; i++) acertar(j, i);
                prueba.assertTrue(Escenas.activa(), "se llega al paso " + paso);
                Escenas.cortar();
                j.c.reiniciarZona();
                prueba.assertTrue(enemigosVivos(j).isEmpty() && j.vecinos().isEmpty() && !j.c.abierta("pecho") && !j.c.abierta("brazos") && !j.c.aPelo() && ultimaArriba(j), "nada al cortar en " + paso);
                prueba.assertTrue(j.prueba.getLevel().getBlockState(net.minecraft.core.BlockPos.containing(j.c.en("fosa", 0, 14.5, 8))).isAir(), "ni repisas, en " + paso);
            }
            for (int fallo = 1; fallo <= 5; fallo++) {
                hastaLaMano(j);
                for (int i = 0, bien = 0, n = -1; Escenas.activa(); i++) {
                    boolean pide = !Escenas.marcha().cuadro(Hermano.SEPULTURERO).teclas().isEmpty() || !Escenas.marcha().cuadro(Hermano.CAMPANERO).teclas().isEmpty();
                    if (pide && Escenas.marcha().numero() != n) {
                        n = Escenas.marcha().numero();
                        if (++bien >= fallo) break;
                    }
                    acertar(j, i);
                }
                for (int i = 0; i < 500 && Escenas.activa(); i++) {
                    for (ServerPlayer x : List.of(j.daniel, j.david)) Escenas.latido(x);
                    Escenas.tick();
                }
                prueba.assertFalse(Escenas.activa(), "se falla el " + fallo);
                for (int i = 0; i < 3; i++) j.c.tick();
                prueba.assertTrue(j.c.peleando() && limpio(j) && j.c.aPelo() && enemigosVivos(j).stream().allMatch(quien::isInstance), "se vuelve a pelear abajo, en " + fallo);
                prueba.assertTrue(j.daniel.getY() < j.c.en("fosa", 0, 1, 0).y && j.david.getY() < j.c.en("fosa", 0, 1, 0).y, "los dos en el hielo, en " + fallo);
                j.c.reiniciarZona();
            }
            hastaLaMano(j);
            String dicho = dichoAcertando(j);
            for (int i = 34; i <= 40; i++) prueba.assertTrue(dicho.contains("corazon." + i + "."), "dice la " + i);
            for (int i = 0; i < 5; i++) j.c.tick();
            prueba.assertTrue(enemigosVivos(j).isEmpty() && j.vecinos().isEmpty() && !j.c.aPelo() && j.c.abierta("pecho"), "se acaba, y vuelve todo lo suyo");
        });
    }

    @BeforeBatch(batch = "relato177") public static void antes177(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato177") public static void tras177(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "relato176") public static void antes176(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "relato176") public static void tras176(ServerLevel n) { limpiar(n); }
}
