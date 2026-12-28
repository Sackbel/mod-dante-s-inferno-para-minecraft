package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.circulo.Automata;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.circulo.Nodo;
import com.nueveabismos.circulo.Obra;
import com.nueveabismos.circulo.Recorrido;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** El constructor de círculos. Las de {@link Circulos#todos()} valen para cualquiera que se añada. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasCirculos {
    private static final int LISTO = 65;

    private PruebasCirculos() {}

    // --- Para cualquier círculo ------------------------------------------------------------------

    @GameTest(template = "vacio")
    public static void todoCirculoSeAndaSinQuedarseAtrapado(GameTestHelper prueba) {
        Circulos.todos().forEach((n, id) -> {
            long t = System.nanoTime();
            Obra o = Circulos.obra(id);
            long levantado = System.nanoTime();
            int ordenes = Recorrido.comprobar(o);
            com.mojang.logging.LogUtils.getLogger().info("Círculo {}: {} ms en levantarse, {} ms en andarlo, {} órdenes", id, (levantado - t) / 1_000_000, (System.nanoTime() - levantado) / 1_000_000, ordenes);
            prueba.assertTrue(ordenes > 10, "hay algo que hacer en " + id);
            for (int z = 0; z < o.cuantasZonas(); z++) prueba.assertTrue(Lectura.hay("zona.nueveabismos." + n + "." + z), "falta el nombre de la zona " + z + " de " + id);
            prueba.assertTrue(Progreso.leer(datos(n, 1)).nivel() == n && Progreso.leer(datos(n, 1)).zona() == 1, "se guarda por dónde van");
        });
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "circulo1", timeoutTicks = 400)
    public static void todoCirculoSeJuegaEntero(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> Circulos.todos().forEach((n, id) -> {
            Progreso p = Progreso.leer(datos(n, 0));
            Circulo c = circulo(prueba, n, id, p, List.of(el, otro));
            Automata a = new Automata(c, List.of(el, otro));
            for (int k = 0; k < 2000 && !c.levantado(); k++) c.tick();
            prueba.assertTrue(c.levantado(), "todo lo que se ve queda levantado");
            int zona = -1, desde = 0, i = 0;
            for (; i < 200_000 && p.nivel() == n; i++) {
                if (p.zona() != zona) {
                    zona = p.zona();
                    desde = i;
                }
                prueba.assertTrue(i - desde < 20_000, "la zona " + zona + " de " + id + " no se acaba");
                a.tick();
            }
            prueba.assertTrue(p.nivel() != n, "se sale de " + id);
            prueba.assertTrue((a.enemigos > 0 || !c.conPeleas()) && a.vivos <= Mapa.TOPE_VIVOS, "con sus peleas: " + a.enemigos + ", " + a.vivos + " a la vez");
        }));
    }

    @GameTest(template = "vacio", batch = "circulo2", timeoutTicks = 400)
    public static void cadaPuntoDeControlFunciona(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> Circulos.todos().forEach((n, id) -> {
            int zonas = Circulos.obra(id).cuantasZonas();
            for (int z = 0; z < zonas; z++) {
                Progreso p = Progreso.leer(datos(n, z));
                Circulo c = circulo(prueba, n, id, p, List.of(el, otro));
                Partida.usar(c);
                Vec3 s = c.puntoDeControl(-1), b = c.puntoDeControl(1);
                for (Vec3 v : List.of(s, b)) {
                    BlockPos q = BlockPos.containing(v);
                    prueba.assertTrue(!prueba.getLevel().getBlockState(q.below()).getCollisionShape(prueba.getLevel(), q.below()).isEmpty(), "hay suelo en la zona " + z);
                    prueba.assertTrue(prueba.getLevel().getBlockState(q).isAir() && prueba.getLevel().getBlockState(q.above()).isAir(), "y se cabe en la zona " + z);
                }
                // a medias, se reinicia y se acaba igual
                Automata a = new Automata(c, List.of(el, otro));
                for (int i = 0; i < 90 && p.zona() == z && p.nivel() == n; i++) a.tick();
                if (Escenas.activa()) Escenas.cortar();
                if (p.nivel() != n) continue;
                int ahora = p.zona();
                c.reiniciarZona();
                prueba.assertTrue(!c.peleando() && c.enemigos().isEmpty() && c.faena(Hermano.SEPULTURERO) == null, "limpia");
                for (int i = 0; i < 20_000 && p.zona() == ahora && p.nivel() == n; i++) a.tick();
                prueba.assertTrue(p.zona() != ahora || p.nivel() != n, "y la zona " + ahora + " se acaba después de volver");
            }
            Partida.usar(null);
        }));
    }

    // --- Mecánicas ---------------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "circulo3", timeoutTicks = 400)
    public static void elPuenteSeRecogeYLaCampanaLoVuelveATender(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Progreso p = Progreso.leer(datos(Circulos.FERIA, 1));
            Circulo c = circulo(prueba, Circulos.FERIA, "feria", p, List.of(el, otro));
            for (ServerPlayer j : List.of(el, otro)) en(j, c.en("mirador", 0, 0, 0));
            c.tick();
            prueba.assertFalse(c.abierta("tablones"), "al principio no está");
            BlockPos campana = BlockPos.containing(c.en("mirador", 9, 1, 3)).subtract(c.origen());
            prueba.assertTrue(prueba.getLevel().getBlockState(c.origen().offset(campana)).is(Registros.CAMPANA.get()), "la campana está en su sitio");
            for (int vez = 0; vez < 2; vez++) {
                c.campana(campana);
                prueba.assertTrue(c.abierta("tablones"), "al tocar aparece");
                for (int i = 0; i < 259; i++) c.tick();
                prueba.assertTrue(c.abierta("tablones"), "dura lo suyo");
                c.tick();
                prueba.assertFalse(c.abierta("tablones"), "y se recoge");
            }
            prueba.assertValueEqual(p.zona(), 1, "sin avanzar");
        });
    }

    @GameTest(template = "vacio", batch = "circulo4", timeoutTicks = 400)
    public static void quienSeCaeVuelve(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.FERIA, "feria", Progreso.leer(datos(Circulos.FERIA, 1)), List.of(el, otro));
            Vec3 borde = c.en("mirador", 0, 0, 0);
            en(el, borde);
            el.setOnGround(true);
            prueba.assertFalse(c.fuera(el), "en el suelo, no");
            el.setOnGround(false);
            en(el, borde.add(0, -9, 24));
            prueba.assertFalse(c.fuera(el), "cayendo, todavía no");
            en(el, borde.add(0, -15, 24));
            prueba.assertTrue(c.fuera(el), "al vacío, sí");
            en(el, c.en("carpa", 0, 0, 5));
            el.setOnGround(true);
            c.fuera(el);
            el.setOnGround(false);
            en(el, c.en("carpa", 0, -20, 9));
            prueba.assertFalse(c.fuera(el), "por el agujero hay adonde caer");
        });
    }

    @GameTest(template = "vacio", batch = "circulo5", timeoutTicks = 400)
    public static void elAtaudSeLlevaEntreLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 1, "primero", Progreso.leer(datos(Circulos.BASE + 1, 3)), List.of(el, otro));
            Vec3 caja = c.en("feretros", 0, 0, -9);
            en(el, caja.add(1, 0, 0));
            en(otro, caja.add(-1, 0, 0));
            c.tick();
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null, "se ofrece a los dos");
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            c.tick();
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) != null, "uno ya lo tiene y espera al otro");
            c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            for (int i = 0; i < 4; i++) {
                en(el, caja.add(1, 0, i));
                en(otro, caja.add(-1, 0, i));
                c.tick();
            }
            en(otro, caja.add(-9, 0, 3));
            c.tick();
            prueba.assertTrue(c.faena(Hermano.CAMPANERO) != null && c.faena(Hermano.CAMPANERO).donde().z > caja.z + 2, "si se separan, se queda donde iba");
            prueba.assertFalse(c.abierta("feretros_sale"), "y la puerta sigue cerrada");
            en(otro, caja.add(-1, 0, 3));
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            for (int i = 3; i <= 20; i++) {
                en(el, caja.add(1, 0, i));
                en(otro, caja.add(-1, 0, i));
                c.tick();
            }
            prueba.assertTrue(c.abierta("feretros_sale"), "al dejarlo en su sitio, se abre");
        });
    }

    @GameTest(template = "vacio", batch = "circulo6", timeoutTicks = 400)
    public static void elSueloQueSeCaeSeRehaceSiUnoVuelve(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "isla_cuatro", el, otro);
            for (int i = 0; i < 2000 && c.peleando(); i++) {
                List.copyOf(c.enemigos()).forEach(EnemigoAbismo::discard);
                c.tick();
            }
            prueba.assertFalse(c.peleando(), "ganada la pelea");
            for (int i = 0; i < 40; i++) c.tick();
            BlockPos fila = BlockPos.containing(c.en("corredera", 0, -1, -30));
            Vec3 a = c.en("corredera", 0, 0, -28);
            en(el, a);
            for (int i = 0; i < 60; i++) c.tick();
            prueba.assertFalse(prueba.getLevel().getBlockState(fila).isAir(), "no empieza con uno solo");
            en(otro, a);
            for (int i = 0; i < 60; i++) c.tick();
            prueba.assertTrue(prueba.getLevel().getBlockState(fila).isAir(), "con los dos dentro, se cae por detrás");
            en(otro, c.en("isla_cuatro", 0, 0, 0));
            c.tick();
            prueba.assertFalse(prueba.getLevel().getBlockState(fila).isAir(), "si uno vuelve al punto, se rehace");
            en(el, c.en("corredera", 0, 0, 36));
            en(otro, c.en("corredera", 0, 0, 36));
            c.tick();
            en(el, c.en("rellano", 0, 0, 0));
            en(otro, c.en("rellano", 0, 0, 0));
            c.tick();
            prueba.assertValueEqual(c.zona(), 7, "y al llegar los dos se sigue");
        });
    }

    // --- Reglas de las peleas ------------------------------------------------------------------------

    /** Lleva a los dos hasta una pelea del primer círculo, con los enemigos ya fuera. */
    private static Circulo enPelea(GameTestHelper prueba, int zona, String sala, ServerPlayer el, ServerPlayer otro) {
        Circulo c = circulo(prueba, Circulos.BASE + 1, "primero", Progreso.leer(datos(Circulos.BASE + 1, zona)), List.of(el, otro));
        Automata a = new Automata(c, List.of(el, otro));
        for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals(sala)); i++) a.tick();
        prueba.assertTrue(c.peleando() && Automata.campo(c).equals(sala), "se llega a la pelea de " + sala);
        for (int i = 0; i < 40; i++) c.tick();
        prueba.assertTrue(c.enemigos().size() > 1, "y hay con quién");
        return c;
    }

    @GameTest(template = "vacio", batch = "circulo7", timeoutTicks = 400)
    public static void losAtaudesSeTapanYNoSePierdenSusAlmas(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 1, "boca", el, otro);
            int antes = Almas.de(otro);
            for (int caja = 0; caja < 2; caja++) {
                Vec3 p = c.faena(Hermano.SEPULTURERO).donde();
                BlockPos b = BlockPos.containing(p);
                prueba.assertTrue(prueba.getLevel().getBlockState(b).is(Registros.ATAUD.get()), "hay un ataúd");
                en(el, p.add(1, 0, 0));
                for (int i = 0; i < 40 && c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.SEPULTURERO).donde().equals(p); i++) {
                    c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
                    c.tick();
                }
            }
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "tapados los dos, no queda nada que hacer");
            prueba.assertValueEqual(Almas.de(otro) - antes, 20, "las almas de dentro son para los dos");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando(), "y al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo8", timeoutTicks = 400)
    public static void alLlamadoVanTodosYSuHermanoPegaMas(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "turnos", el, otro);
            for (int i = 0; i < 110; i++) c.tick();
            EnemigoAbismo e = c.enemigos().get(0);
            for (EnemigoAbismo x : c.enemigos()) if (x.surgiendo()) x.iniciar(EnemigoAbismo.Accion.NINGUNA);
            float vida = e.getHealth();
            e.invulnerableTime = 0;
            e.hurt(el.damageSources().playerAttack(el), 5);
            float uno = vida - e.getHealth();
            vida = e.getHealth();
            e.invulnerableTime = 0;
            e.hurt(otro.damageSources().playerAttack(otro), 5);
            float dos = vida - e.getHealth();
            prueba.assertTrue(Math.abs(uno - 5) < 0.01 && Math.abs(dos - 7) < 0.01, "la espalda duele más: " + uno + " y " + dos);
            for (int i = 0; i < 180; i++) c.tick();
            vida = e.getHealth();
            e.invulnerableTime = 0;
            e.hurt(otro.damageSources().playerAttack(otro), 5);
            prueba.assertTrue(Math.abs(vida - e.getHealth() - 5) < 0.01, "al acabar el turno, todo como antes");
        });
    }

    @GameTest(template = "vacio", batch = "circulo9", timeoutTicks = 400)
    public static void quienCaeAlVacioDaSusAlmas(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "isla_uno", el, otro);
            EnemigoAbismo tirado = c.enemigos().get(0), solo = c.enemigos().get(1);
            for (EnemigoAbismo x : List.of(tirado, solo)) {
                x.iniciar(EnemigoAbismo.Accion.NINGUNA);
                x.invulnerableTime = 0;
            }
            int antes = Almas.de(otro);
            tirado.hurt(el.damageSources().playerAttack(el), 1);
            for (EnemigoAbismo x : List.of(tirado, solo)) x.setPos(x.getX(), x.getY() - 30, x.getZ());
            c.tick();
            prueba.assertTrue(!c.enemigos().contains(tirado) && !c.enemigos().contains(solo), "ya no cuentan");
            prueba.assertValueEqual(Almas.de(otro) - antes, tirado.almas(), "y solo da almas el que han tirado ellos");
        });
    }

    @GameTest(template = "vacio", batch = "circulo10", timeoutTicks = 200)
    public static void lasPiedrasHierenATodosMenosAlQueSeAparta(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "talud", el, otro);
            EnemigoAbismo e = c.enemigos().get(0);
            e.iniciar(EnemigoAbismo.Accion.NINGUNA);
            en(el, e.position());
            en(otro, e.position().add(5, 0, 0));
            float vida = e.getHealth(), suya = el.getHealth(), lejos = otro.getHealth();
            el.invulnerableTime = 0;
            Automata.piedra(c, e.position());
            prueba.assertTrue(e.getHealth() < vida && el.getHealth() < suya, "al que pilla debajo le duele");
            prueba.assertTrue(e.esPesado() || e.accion() == EnemigoAbismo.Accion.DERRIBADO || e.sePuedeRematar(), "y lo tumba: " + e.accion());
            prueba.assertValueEqual(otro.getHealth(), lejos, "a quien está lejos, no");
        });
    }

    @GameTest(template = "vacio", batch = "circulo11", timeoutTicks = 200)
    public static void laDobleFirmaLaRompenLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 14, "lectura", el, otro);
            EnemigoAbismo e = c.enemigos().stream().filter(EnemigoAbismo::sellado).findFirst().orElseThrow();
            e.iniciar(EnemigoAbismo.Accion.NINGUNA);
            for (int i = 0; i < 2; i++) {
                float vida = e.getHealth();
                e.invulnerableTime = 0;
                e.hurt(el.damageSources().playerAttack(el), 6);
                prueba.assertTrue(Math.abs(vida - e.getHealth() - 3) < 0.01 && e.sellado() && e.reforzado(), "uno solo no la rompe");
            }
            for (int i = 0; i <= EnemigoAbismo.TICKS_FIRMA; i++) e.aiStep();
            e.invulnerableTime = 0;
            e.hurt(otro.damageSources().playerAttack(otro), 1);
            prueba.assertTrue(e.sellado(), "si tardan demasiado, hay que empezar otra vez");
            e.invulnerableTime = 0;
            e.hurt(el.damageSources().playerAttack(el), 1);
            prueba.assertTrue(!e.sellado() && !e.reforzado(), "los dos seguidos, sí");
        });
    }

    @GameTest(template = "vacio")
    public static void cadaConsejoTieneSuTexto(GameTestHelper prueba) {
        for (String k : List.of("golpe", "parry", "esquivar", "fijar", "rastrero", "especial", "cantero", "escribano", "rojo", "lapidario", "remate", "vacio", "sello"))
            prueba.assertTrue(Lectura.hay("pista.nueveabismos.leccion." + k), "falta el consejo " + k);
        for (String k : List.of("desprendimiento", "llamado", "llamado.otro", "tapar")) prueba.assertTrue(Lectura.hay("pista.nueveabismos.regla." + k), "falta " + k);
        prueba.succeed();
    }

    // --- Errores -------------------------------------------------------------------------------------

    private static final String TEMA = "tema t\n  suelo stone\n  hondo stone\n  muro stone\n  pilar stone\n  remate stone\n  techo stone\n  luz glowstone\n  escalon stone_slab\n  baranda oak_fence\n";
    private static final String SALAS = "sala a\n  en 0 0 0\n  forma rectangular 8 8\n  tema t\nsala b\n  en 0 0 30\n  forma rectangular 8 8\n  tema t\n";
    private static final String UNION = "union a b pasillo\n  puerta p\n";
    private static final String ZONA = "zona z\n  punto a 0 0 0\n  abrir p\n  llegar b\n  salida b 0 0\n";

    private static int probar(String salas, String zonas) {
        Map<String, String> m = Map.of("circulo.txt", "incluye salas.txt zonas.txt\n" + TEMA, "salas.txt", salas, "zonas.txt", zonas);
        return Recorrido.comprobar(Obra.leer("mini", m::get));
    }

    private static void falla(GameTestHelper prueba, String salas, String zonas, String... dice) {
        try {
            probar(salas, zonas);
        } catch (Nodo.Fallo e) {
            for (String d : dice) prueba.assertTrue(e.getMessage().contains(d), "debe decir «" + d + "»: " + e.getMessage());
            return;
        }
        prueba.fail("debía fallar con " + List.of(dice));
    }

    @GameTest(template = "vacio")
    public static void losErroresDicenArchivoYLinea(GameTestHelper prueba) {
        prueba.assertValueEqual(probar(SALAS + UNION, ZONA), 3, "el pequeño está bien");
        falla(prueba, SALAS.replace("redonda", "").replace("tema t\nsala", "tema u\nsala") + UNION, ZONA, "mini/salas.txt:4", "«u»");
        falla(prueba, SALAS + UNION, ZONA.replace("abrir p", "abrir q"), "mini/zonas.txt:3", "«q»");
        falla(prueba, SALAS + UNION, ZONA.replace("llegar b", "llegar b\n    pista nada_de_eso"), "mini/zonas.txt:5", "falta el texto");
        falla(prueba, SALAS + UNION, ZONA.replace("llegar b", "hablar no.existe.nadie"), "mini/zonas.txt:4", "diálogo");
        falla(prueba, SALAS + UNION, ZONA.replace("llegar b", "pelea b\n    oleada gallina*3"), "mini/zonas.txt:5", "gallina");
        falla(prueba, SALAS.replace("0 0 30", "0 0 10") + UNION, ZONA, "mini/salas.txt:5", "se mete en");
        falla(prueba, SALAS.replace("0 0 30", "0 60 30") + UNION, ZONA, "mini/salas.txt:9", "empinada");
        falla(prueba, SALAS + "  pon nada 0 0\n" + UNION, ZONA, "mini/salas.txt:9", "la pieza");
        falla(prueba, SALAS + UNION, ZONA.replace("  salida b 0 0\n", ""), "mini/zonas.txt:1", "salida");
        prueba.succeed();
    }

    @GameTest(template = "vacio")
    public static void seDescubreDondeUnoSeQuedaAtrapado(GameTestHelper prueba) {
        falla(prueba, SALAS + UNION, ZONA.replace("  abrir p\n", ""), "mini/zonas.txt:3", "no puede llegar a «b»");
        // quien se cae vuelve al punto, y la puerta se ha cerrado delante
        falla(prueba, SALAS + UNION, ZONA.replace("  salida", "  cerrar p\n  salida"), "mini/zonas.txt:6", "tras caerse");
        probar(SALAS + UNION, ZONA.replace("  salida", "  punto b 0 0 0\n  cerrar p\n  salida"));
        // un hoyo de paredes lisas
        String hoyo = "  bloques -6 0 -2 -3 -3 2 air\n  bloques -6 -4 -2 -3 -4 2 stone\n  bloques -7 -4 -3 -7 -1 3 stone\n";
        falla(prueba, SALAS.replace("sala b", hoyo + "sala b") + UNION, ZONA, "atrapado en «a»");
        probar(SALAS.replace("sala b", "  foso -6 -2 -3 2 3\nsala b") + UNION, ZONA);
        // un muro de lado a lado
        falla(prueba, SALAS.replace("sala b", "  bloques -8 1 4 8 3 4 oak_fence\nsala b") + UNION, ZONA, "no puede llegar");
        // separados, cada uno espera la puerta que abre el otro
        falla(prueba, SALAS + "  losa l 0 0\n" + UNION, ZONA.replace("  abrir p\n  llegar b", "  separados\n    sepulturero\n      pisar l\n      abrir p\n    campanero\n      llegar b"), "la losa «l»");
        prueba.succeed();
    }

    // --- Ayudas ----------------------------------------------------------------------------------------

    private static CompoundTag datos(int nivel, int zona) {
        CompoundTag t = new CompoundTag();
        t.putInt("nivel", nivel);
        t.putInt("zona", zona);
        return t;
    }

    private static void en(ServerPlayer j, Vec3 p) { j.moveTo(p.x, p.y, p.z, 0, 0); }

    private static Circulo circulo(GameTestHelper prueba, int n, String id, Progreso p, List<ServerPlayer> todos) {
        Circulo c = new Circulo(prueba.getLevel(), new BlockPos(20_000 + n * 1000, 0, 0), p, () -> todos, Circulos.obra(id));
        c.construir();
        for (ServerPlayer j : todos) en(j, c.puntoDeControl(0));
        return c;
    }

    private static void juntos(GameTestHelper prueba, BiConsumer<ServerPlayer, ServerPlayer> que) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> {
            try {
                que.accept(el, otro);
            } finally {
                Escenas.cortar();
                Partida.usar(null);
            }
            fin(prueba, el, otro);
        });
    }

    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        Escenas.cortar();
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
    }

    @BeforeBatch(batch = "circulo1") public static void antes1(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo1") public static void tras1(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo2") public static void antes2(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo2") public static void tras2(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo3") public static void antes3(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo3") public static void tras3(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo5") public static void antes5(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo5") public static void tras5(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo6") public static void antes6(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo6") public static void tras6(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo7") public static void antes7(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo7") public static void tras7(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo8") public static void antes8(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo8") public static void tras8(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo9") public static void antes9(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo9") public static void tras9(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo10") public static void antes10(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo10") public static void tras10(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo11") public static void antes11(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo11") public static void tras11(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo4") public static void antes4(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo4") public static void tras4(ServerLevel n) { limpiar(n); }
}
