package com.nueveabismos.prueba;

import static com.nueveabismos.escena.Paso.Boton.ACCION;
import static com.nueveabismos.escena.Paso.Boton.GOLPE;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Hondovalle;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import com.nueveabismos.juego.Prologo;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** El prólogo, jugado de principio a fin sin esperar al reloj. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasPrologo {
    /** Hasta entonces, quien acaba de entrar no recibe daño ni avanza. */
    private static final int LISTO = 65;
    private static final int ALTURA = 64;
    /** Se levanta una vez; cada prueba lo deja en la zona que le hace falta. */
    private static BlockPos sitio;

    private PruebasPrologo() {}

    private static Progreso en(int zona) {
        CompoundTag t = new CompoundTag();
        t.putInt("nivel", Progreso.PROLOGO);
        t.putInt("zona", zona);
        return Progreso.leer(t);
    }

    /** Los dos hermanos y el pueblo en esa zona. */
    private static final class Mesa {
        final GameTestHelper prueba;
        final ServerPlayer el, otro;
        final Progreso progreso;
        final Prologo mapa;
        private int pulsado = -9, reloj;

        Mesa(GameTestHelper prueba, ServerPlayer el, ServerPlayer otro, int zona) {
            this.prueba = prueba;
            this.el = el;
            this.otro = otro;
            progreso = en(zona);
            boolean nuevo = sitio == null;
            if (nuevo) sitio = prueba.absolutePos(BlockPos.ZERO).east(6000).atY(ALTURA);
            mapa = new Prologo(prueba.getLevel(), sitio, progreso, this::todos);
            long antes = System.nanoTime();
            if (nuevo) {
                mapa.construir();
                com.mojang.logging.LogUtils.getLogger().info("Pueblo levantado en {} ms", (System.nanoTime() - antes) / 1_000_000);
            } else mapa.reiniciarZona();
        }

        List<ServerPlayer> todos() { return List.of(el, otro); }

        void llevar(double x, double y, double z) { for (ServerPlayer j : todos()) j.moveTo(sitio.getX() + x, sitio.getY() + y, sitio.getZ() + z, 0, 0); }

        /** Un tick de partida con los dos pulsando lo que se les pide. */
        void tick(boolean juegan) {
            reloj++;
            if (Escenas.activa()) {
                for (ServerPlayer j : todos()) Escenas.latido(j);
                int n = Escenas.marcha().numero();
                if (juegan && n != pulsado) {
                    pulsado = n;
                    for (ServerPlayer j : todos()) Escenas.pulsar(j, n, ACCION, true);
                }
                if (juegan && reloj % 20 == 0) for (ServerPlayer j : todos()) {
                    if (!Escenas.activa()) break;
                    Escenas.pulsar(j, Escenas.marcha().numero(), GOLPE, reloj % 40 == 0);
                }
                Escenas.tick();
                return;
            }
            pulsado = -9;
            if (juegan) {
                for (ServerPlayer j : todos()) {
                    Escenas.pulsar(j, PaquetesEscena.Pulsa.CITA, ACCION, true);
                    var f = mapa.faena(Hermano.de(j));
                    if (f != null && f.boton() == GOLPE) f.alPulsar().accept(j);
                }
            }
            mapa.tick();
        }

        void hasta(int zona, int tope) {
            for (int i = 0; i < tope && (progreso.nivel() == Progreso.PROLOGO && mapa.zona() != zona); i++) tick(true);
        }

        void callar() { for (int i = 0; i < 2400; i++) tick(false); }
    }

    private static void mesa(GameTestHelper prueba, int zona, java.util.function.Consumer<Mesa> que) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> {
            try {
                que.accept(new Mesa(prueba, el, otro, zona));
            } finally { Escenas.cortar(); }
            fin(prueba, el, otro);
        });
    }

    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        Escenas.cortar();
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
    }

    @BeforeBatch(batch = "prologo1") public static void antes1(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo1") public static void tras1(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "prologo2") public static void antes2(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo2") public static void tras2(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "prologo3") public static void antes3(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo3") public static void tras3(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "prologo4") public static void antes4(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo4") public static void tras4(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "prologo5") public static void antes5(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo5") public static void tras5(ServerLevel n) { limpiar(n); }

    // --- De principio a fin --------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "prologo1", timeoutTicks = 400)
    public static void elPrologoSeJuegaEntero(GameTestHelper prueba) {
        mesa(prueba, Prologo.ENTIERRO, m -> {
            prueba.assertValueEqual(m.mapa.ambiente(), Ambiente.TARDE, "empieza de día");
            m.hasta(Prologo.CAMINO, 6000);
            prueba.assertValueEqual(m.mapa.zona(), Prologo.CAMINO, "tras el trabajo, el camino");
            prueba.assertTrue(m.mapa.paladas() == 0 && m.mapa.faena(Hermano.SEPULTURERO) == null, "sin nada pendiente");
            prueba.assertTrue(m.mapa.frasesEscritas(), "las conversaciones del camino existen");
            int charlas = m.mapa.encuentros();
            for (double[] p : Hondovalle.CALLE) {
                m.llevar(p[0], 1 + (p[1] < 60 ? 4 : 0), p[1]);
                for (int i = 0; i < 1100 && m.mapa.zona() == Prologo.CAMINO; i++) m.tick(false);
            }
            prueba.assertTrue(charlas >= 5 && m.progreso.decision("prologo.oido.mencia") != null, "se han oído");
            prueba.assertValueEqual(m.mapa.zona(), Prologo.CASA, "se llega a casa");
            m.hasta(Prologo.NOCHE, 6000);
            prueba.assertValueEqual(m.mapa.zona(), Prologo.NOCHE, "acaba el día");
            prueba.assertTrue(m.progreso.decision("prologo.friega") != null, "queda apuntado quién fue más rápido");
            prueba.assertValueEqual(m.mapa.ambiente(), Ambiente.NOCHE, "y es de noche");
            m.hasta(Prologo.ALBA, 6000);
            prueba.assertValueEqual(m.mapa.zona(), Prologo.ALBA, "amanece");
            prueba.assertTrue(m.mapa.frasesEscritas(), "las conversaciones del amanecer existen");
            m.callar();
            for (int i = Hondovalle.CALLE.length - 1; i >= 0; i--) {
                m.llevar(Hondovalle.CALLE[i][0], 1, Hondovalle.CALLE[i][1]);
                for (int k = 0; k < 900; k++) m.tick(false);
            }
            prueba.assertValueEqual(m.mapa.zona(), Prologo.ALBA, "aún no han vuelto");
            m.llevar(-7, 5, 18);
            for (int i = 0; i < 1500 && m.mapa.zona() == Prologo.ALBA; i++) m.tick(false);
            prueba.assertValueEqual(m.mapa.zona(), Prologo.FOSA, "de vuelta al principio");
            prueba.assertTrue(m.progreso.decision("prologo.vela") != null, "lo que no se hace también queda");
            m.llevar(-10, 5, 13);
            m.hasta(-1, 6000);
            prueba.assertValueEqual(m.progreso.nivel(), com.nueveabismos.circulo.Circulos.BASE + 1, "se llega al primer círculo");
            prueba.assertValueEqual(m.progreso.zona(), 0, "desde su principio");
            prueba.assertTrue(m.mapa.enMano(Hermano.SEPULTURERO).is(Registros.SEGADORA.get()), "ya armados");
            for (ServerPlayer j : m.todos()) prueba.assertTrue(Math.abs(j.getAttributeValue(Attributes.GRAVITY) - 0.08) < 1e-6, "vuelve a pesar lo suyo");
            for (Quien q : Quien.values()) prueba.assertTrue(m.mapa.vecino(q) == null, "no queda nadie: " + q);
        });
    }

    /** Pidiéndolo siempre que se puede: ninguna conversación ni escena se queda por el camino. */
    @GameTest(template = "vacio", batch = "prologo6", timeoutTicks = 400)
    public static void saltandoSePasaPorTodo(GameTestHelper prueba) {
        mesa(prueba, Prologo.ENTIERRO, m -> {
            var escenas = new TreeSet<String>();
            int saltos = 0, charlas = 0, zona = -1;
            for (int i = 0; i < 60_000 && m.progreso.nivel() == Progreso.PROLOGO; i++) {
                if (m.mapa.zona() != zona) {
                    prueba.assertValueEqual(m.mapa.zona(), zona + 1, "de una en una");
                    zona = m.mapa.zona();
                    if (zona == Prologo.CAMINO || zona == Prologo.ALBA) charlas += m.mapa.encuentros();
                }
                if (Escenas.activa()) escenas.add(Escenas.marcha().escena.id());
                else if (i % 40 == 20) {
                    Partida.usar(m.mapa);
                    Partida.saltar(m.el);
                    saltos++;
                    for (ServerPlayer j : m.todos()) prueba.assertTrue(prueba.getLevel().noCollision(j) && !prueba.getLevel().noCollision(j.getBoundingBox().move(0, -1.2, 0)), "zona " + zona + ", en suelo firme: " + j.position().subtract(Vec3.atLowerCornerOf(sitio)));
                }
                m.tick(true);
            }
            Partida.usar(null);
            prueba.assertTrue(m.progreso.nivel() != Progreso.PROLOGO, "se acaba, y va por la zona " + zona);
            prueba.assertTrue(m.progreso.decision("prologo.vela") != null && m.progreso.decision("prologo.friega") != null, "con sus decisiones");
            long oidas = m.progreso.save(new CompoundTag(), prueba.getLevel().registryAccess()).toString().split("prologo\\.oido\\.", -1).length - 1;
            prueba.assertTrue(charlas >= 10 && oidas == charlas, "se oye todo: " + oidas + " de " + charlas);
            prueba.assertTrue(escenas.size() >= 4, "y se ven sus escenas: " + escenas);
            com.mojang.logging.LogUtils.getLogger().info("SALTOS prólogo: {} saltos, {} charlas, {}", saltos, oidas, escenas);
        });
    }

    @GameTest(template = "vacio", batch = "prologo7", timeoutTicks = 400)
    public static void noSeSaltaASolasNiEnUnaEscenaNiDosVeces(GameTestHelper prueba) {
        mesa(prueba, Prologo.CAMINO, m -> {
            Partida.usar(m.mapa);
            m.llevar(8, 5, 27);
            Vec3 antes = m.el.position();
            m.el.setData(Registros.HERMANO, Hermano.NINGUNO);
            Partida.saltar(m.otro);
            Partida.saltar(m.el);
            m.el.setData(Registros.HERMANO, Hermano.SEPULTURERO);
            prueba.assertTrue(m.el.position().equals(antes) && m.mapa.zona() == Prologo.CAMINO, "hacen falta los dos");
            Partida.saltar(m.el);
            prueba.assertFalse(m.el.position().equals(antes), "los dos, sí");
            m.llevar(8, 5, 27);
            Partida.saltar(m.otro);
            prueba.assertTrue(m.el.position().equals(antes), "si lo piden los dos a la vez, vale por uno");
            Mesa casa = new Mesa(prueba, m.el, m.otro, Prologo.CASA);
            casa.llevar(5.6, 1, 170.5);
            for (int i = 0; i < 400 && !Escenas.activa(); i++) casa.tick(true);
            prueba.assertTrue(Escenas.activa(), "empieza la escena");
            var marcha = Escenas.marcha();
            Partida.usar(casa.mapa);
            Partida.saltar(m.el);
            prueba.assertTrue(Escenas.activa() && Escenas.marcha() == marcha && casa.mapa.zona() == Prologo.CASA, "y no se corta");
            Partida.usar(null);
        });
    }

    @BeforeBatch(batch = "prologo6") public static void antes6(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo6") public static void tras6(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "prologo7") public static void antes7(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "prologo7") public static void tras7(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "prologo2", timeoutTicks = 200)
    public static void elTrabajoTieneSuRitmo(GameTestHelper prueba) {
        mesa(prueba, Prologo.ENTIERRO, m -> {
            for (int i = 0; i < 1500 && m.mapa.faena(Hermano.CAMPANERO) == null; i++) m.tick(false);
            var tocar = m.mapa.faena(Hermano.CAMPANERO);
            var cavar = m.mapa.faena(Hermano.SEPULTURERO);
            prueba.assertTrue(tocar != null && cavar != null, "cada uno tiene su tarea");
            for (int i = 0; i < 5; i++) cavar.alPulsar().accept(m.el);
            prueba.assertValueEqual(m.mapa.paladas(), 1, "machacar no cava más deprisa");
            tocar.alPulsar().accept(m.otro);
            prueba.assertTrue(m.mapa.toques() == 1 && m.mapa.fallos() == 0, "a compás");
            for (int i = 0; i < 60; i++) m.tick(false);
            tocar.alPulsar().accept(m.otro);
            prueba.assertTrue(m.mapa.toques() == 2 && m.mapa.fallos() == 1, "a destiempo también suena");
            prueba.assertTrue(Prologo.frases().stream().allMatch(Lectura::existe), "sus frases existen");
        });
    }

    // --- Camino -------------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "prologo3", timeoutTicks = 200)
    public static void lasCharlasSeCortanAlAlejarse(GameTestHelper prueba) {
        mesa(prueba, Prologo.CAMINO, m -> {
            m.llevar(8, 5, 27);
            for (int i = 0; i < 5; i++) m.tick(false);
            prueba.assertTrue(m.progreso.decision("prologo.oido.beltran") != null, "empieza la primera");
            m.llevar(6, 1, 104);
            for (int i = 0; i < 3; i++) m.tick(false);
            prueba.assertTrue(m.progreso.decision("prologo.oido.sancha") != null, "y la siguiente no espera a la que quedó atrás");
            prueba.assertTrue(m.progreso.decision("prologo.oido.gil") == null, "la que se salta no cuenta");
            m.otro.moveTo(sitio.getX() + 6, sitio.getY() + 1, sitio.getZ() + 172);
            for (int i = 0; i < 900; i++) m.tick(false);
            prueba.assertValueEqual(m.mapa.zona(), Prologo.CAMINO, "uno solo no llega a casa");
        });
    }

    @GameTest(template = "vacio", batch = "prologo3", timeoutTicks = 200)
    public static void deLaFosaSeSale(GameTestHelper prueba) {
        mesa(prueba, Prologo.FOSA, m -> {
            m.llevar(-12.5, 2, 13);
            m.tick(false);
            for (ServerPlayer j : m.todos()) prueba.assertTrue(j.getY() >= sitio.getY() + 5, "vuelve al borde: " + j.position());
        });
    }

    // --- Equipo y desconexión -------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "prologo4", timeoutTicks = 200)
    public static void enElPrologoNoHayArmas(GameTestHelper prueba) {
        mesa(prueba, Prologo.ENTIERRO, m -> {
            Partida.usar(m.mapa);
            for (ServerPlayer j : m.todos()) Partida.equipar(j);
            prueba.assertTrue(m.el.getMainHandItem().is(Items.IRON_SHOVEL), "lleva la pala");
            prueba.assertTrue(m.otro.getMainHandItem().isEmpty(), "el otro, nada");
            prueba.assertTrue(m.el.getAttributeValue(Attributes.STEP_HEIGHT) >= 1, "pero suben escalones igual");
            Partida.usar(null);
            for (ServerPlayer j : m.todos()) Partida.equipar(j);
            prueba.assertTrue(m.el.getMainHandItem().is(Registros.SEGADORA.get()), "fuera sí");
        });
    }

    @GameTest(template = "vacio", batch = "prologo5", timeoutTicks = 300)
    public static void siUnoSeVaAMediaEscenaSeRepite(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        Progreso p = en(Prologo.CASA);
        var lista = prueba.getLevel().getServer().getPlayerList();
        prueba.runAfterDelay(LISTO, () -> {
            if (sitio == null) new Mesa(prueba, el, otro, Prologo.CASA);
            Prologo n = new Prologo(prueba.getLevel(), sitio, p, () -> lista.getPlayers().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).toList());
            n.reiniciarZona();
            Partida.usar(n);
            for (ServerPlayer j : List.of(el, otro)) j.moveTo(sitio.getX() + 6.5, sitio.getY() + 1, sitio.getZ() + 171.5);
        });
        prueba.runAfterDelay(LISTO + 5, () -> { for (ServerPlayer j : List.of(el, otro)) Escenas.pulsar(j, PaquetesEscena.Pulsa.CITA, ACCION, true); });
        prueba.runAfterDelay(LISTO + 10, () -> {
            prueba.assertTrue(Escenas.activa(), "la escena ha empezado");
            lista.remove(otro);
        });
        prueba.runAfterDelay(LISTO + 20, () -> {
            prueba.assertFalse(Escenas.activa(), "se corta");
            prueba.assertValueEqual(Partida.espera(), -1, "y se espera al hermano");
            prueba.assertValueEqual(p.zona(), Prologo.CASA, "sin perder el sitio");
            prueba.assertTrue(el.position().distanceTo(new Vec3(sitio.getX() + 7.2, sitio.getY() + 1, sitio.getZ() + 170.5)) < 1.5, "a la puerta: " + el.position());
            Partida.usar(null);
            fin(prueba, el);
        });
    }

    @GameTest(template = "vacio", batch = "prologo3", timeoutTicks = 200)
    public static void elPuebloNoDejaCosasSueltas(GameTestHelper prueba) {
        mesa(prueba, Prologo.CAMINO, m -> {
            m.llevar(6, 1, 104);
            m.tick(false);
            var hay = new java.util.TreeMap<String, Integer>();
            var caja = new net.minecraft.world.phys.AABB(sitio).inflate(300);
            for (var e : prueba.getLevel().getEntities((net.minecraft.world.entity.Entity) null, caja, e -> !(e instanceof ServerPlayer))) hay.merge(e.getType().toShortString(), 1, Integer::sum);
            prueba.assertTrue(!hay.containsKey("item") && hay.values().stream().mapToInt(i -> i).sum() < 40, "sobran cosas: " + hay);
        });
    }

    // --- Guardado y textos -----------------------------------------------------------------------

    @GameTest(template = "vacio")
    public static void lasPartidasViejasSiguenDondeEstaban(GameTestHelper prueba) {
        prueba.assertValueEqual(Progreso.leer(new CompoundTag()).nivel(), 0, "las de antes no vuelven al prólogo");
        prueba.assertValueEqual(en(3).nivel(), Progreso.PROLOGO, "las nuevas sí");
        prueba.assertValueEqual(en(3).zona(), 3, "en su zona");
        prueba.assertValueEqual(en(40).zona(), Prologo.FOSA, "sin pasarse");
        CompoundTag t = en(Prologo.ALBA).save(new CompoundTag(), prueba.getLevel().registryAccess());
        prueba.assertTrue(Progreso.leer(t).nivel() == Progreso.PROLOGO && Progreso.leer(t).zona() == Prologo.ALBA, "se guarda y se lee igual");
        prueba.assertFalse(en(Prologo.ENTIERRO).juntos(), "al empezar aún no han jugado juntos");
        prueba.succeed();
    }

    @GameTest(template = "vacio")
    public static void losVecinosNoSeGuardan(GameTestHelper prueba) {
        prueba.assertFalse(Registros.VECINO.get().canSerialize(), "se vuelven a crear al abrir la partida");
        prueba.succeed();
    }

    private static JsonObject idioma(String i) {
        try (var r = new InputStreamReader(PruebasPrologo.class.getResourceAsStream("/assets/nueveabismos/lang/" + i + ".json"), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(r).getAsJsonObject();
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    @GameTest(template = "vacio")
    public static void losDialogosEstanEnTodosLosIdiomas(GameTestHelper prueba) {
        prueba.assertTrue(Lectura.todas().size() > 60, "hay diálogos");
        for (String c : Lectura.todas()) {
            prueba.assertTrue(Lectura.existe(c), "se sabe quién dice " + c);
            prueba.assertTrue(Lectura.ticks(c) >= 34, "da tiempo a leer " + c);
        }
        var claves = new TreeSet<>(idioma("es_es").keySet());
        for (String i : List.of("es_mx", "es_ar", "es_cl", "es_ec", "es_uy", "es_ve", "en_us")) {
            if (PruebasPrologo.class.getResource("/assets/nueveabismos/lang/" + i + ".json") == null) continue;
            prueba.assertValueEqual(new TreeSet<>(idioma(i).keySet()), claves, "mismas claves en " + i);
        }
        prueba.succeed();
    }
}
