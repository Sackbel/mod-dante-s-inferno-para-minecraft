package com.nueveabismos.prueba;

import net.minecraft.world.InteractionHand;
import java.util.function.Consumer;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Amante;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.circulo.Acarreo;
import com.nueveabismos.circulo.Avenida;
import com.nueveabismos.circulo.Prensas;
import com.nueveabismos.circulo.Tren;
import com.nueveabismos.circulo.Tronzador;
import com.nueveabismos.circulo.Saetas;
import com.nueveabismos.circulo.Retirada;
import com.nueveabismos.circulo.Embarque;
import com.nueveabismos.circulo.Embestida;
import com.nueveabismos.circulo.Flores;
import com.nueveabismos.circulo.Ceniza;
import com.nueveabismos.circulo.Pendon;
import com.nueveabismos.circulo.Bastidor;
import com.nueveabismos.circulo.Espaldas;
import com.nueveabismos.circulo.Ramas;
import com.nueveabismos.circulo.Candela;
import com.nueveabismos.circulo.Celosias;
import com.nueveabismos.circulo.Filas;
import com.nueveabismos.circulo.Guia;
import com.nueveabismos.circulo.Rostros;
import com.nueveabismos.circulo.Travesia;
import com.nueveabismos.juego.Palanca;
import com.nueveabismos.circulo.Cebo;
import com.nueveabismos.circulo.Puja;
import com.nueveabismos.circulo.Estampida;
import com.nueveabismos.circulo.Culpa;
import com.nueveabismos.circulo.Rina;
import com.nueveabismos.circulo.Sigilo;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.circulo.Cienaga;
import com.nueveabismos.circulo.Cuchilla;
import com.nueveabismos.circulo.Marea;
import com.nueveabismos.circulo.Puntal;
import com.nueveabismos.circulo.Saliva;
import com.nueveabismos.circulo.Velado;
import com.nueveabismos.circulo.Vendaval;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.ai.attributes.Attributes;
import com.nueveabismos.entidad.Caido;
import com.nueveabismos.entidad.Calderilla;
import com.nueveabismos.entidad.Cebado;
import com.nueveabismos.entidad.Barquero;
import com.nueveabismos.entidad.Papa;
import com.nueveabismos.entidad.Coloso;
import com.nueveabismos.entidad.Ala;
import com.nueveabismos.entidad.Comico;
import com.nueveabismos.entidad.Encadenado;
import com.nueveabismos.entidad.Madre;
import com.nueveabismos.entidad.Garganta;
import com.nueveabismos.entidad.Juez;
import com.nueveabismos.combate.Combate;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.circulo.Apuntador;
import com.nueveabismos.circulo.Automata;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.circulo.Arrastre;
import com.nueveabismos.circulo.Comediantes;
import com.nueveabismos.circulo.Contrapeso;
import com.nueveabismos.circulo.Cordada;
import com.nueveabismos.circulo.Lumbre;
import com.nueveabismos.circulo.Sogas;
import com.nueveabismos.circulo.Dobles;
import com.nueveabismos.circulo.Faltas;
import com.nueveabismos.circulo.Focos;
import com.nueveabismos.circulo.Grilletes;
import com.nueveabismos.circulo.Reflejo;
import com.nueveabismos.circulo.Quiebra;
import com.nueveabismos.circulo.Nodo;
import com.nueveabismos.circulo.Obra;
import com.nueveabismos.circulo.JefesNoveno;
import com.nueveabismos.circulo.JefesOctavo;
import com.nueveabismos.circulo.Publico;
import com.nueveabismos.circulo.Recorrido;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Alguacil;
import com.nueveabismos.entidad.Consorte;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.entidad.Relicario;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Maestresala;
import com.nueveabismos.entidad.Novia;
import com.nueveabismos.entidad.Partera;
import com.nueveabismos.entidad.Pretendiente;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.entidad.Reina;
import com.nueveabismos.entidad.Tenia;
import com.nueveabismos.entidad.Tuerto;
import com.nueveabismos.entidad.Mesnadero;
import com.nueveabismos.entidad.Sierpe;
import com.nueveabismos.entidad.Tome;
import com.nueveabismos.entidad.Yelmo;
import com.nueveabismos.entidad.Manojo;
import com.nueveabismos.entidad.Inquisidor;
import com.nueveabismos.entidad.Minotauro;
import com.nueveabismos.entidad.Verdugo;
import com.nueveabismos.entidad.Voz;
import com.nueveabismos.entidad.Viejos;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** El constructor de círculos. Las de {@link Circulos#todos()} valen para cualquiera que se añada. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasCirculos {
    private static final int LISTO = 65, ZONA_NIDO = 9, ZONA_ALGUACIL = 18, ZONA_JUZGADO = 19;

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
            // durante una escena no se construye: la primera se juega mientras tanto
            for (int k = 0; k < 4000 && !c.levantado(); k++) if (Escenas.activa()) a.tick(); else c.tick();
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
            prueba.assertTrue((a.enemigos > 0 || !c.conPeleas()) && a.vivos <= c.topeVivos(), "con sus peleas: " + a.enemigos + ", " + a.vivos + " a la vez");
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

    @GameTest(template = "vacio", batch = "circulo4", timeoutTicks = 400)
    public static void bajoLasRaicesNoEsCaerse(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 1, "primero", Progreso.leer(datos(Circulos.BASE + 1, 4)), List.of(el, otro));
            Vec3 sale = c.en("isla_uno", 0, 0, 0), codo = c.en("isla_uno", -22, -3, 20), llega = c.en("isla_raiz", 0, -1, 0);
            en(el, sale);
            el.setOnGround(true);
            c.fuera(el);
            el.setOnGround(false);
            for (Vec3[] tramo : new Vec3[][] {{sale, codo}, {codo, llega}})
                for (int i = 0; i <= 40; i++) {
                    Vec3 p = tramo[0].lerp(tramo[1], i / 40.0);
                    en(el, new Vec3(p.x, sale.y - 3, p.z));
                    prueba.assertFalse(c.fuera(el), "balanceándose por debajo de las raíces, no: " + p);
                }
            en(el, codo.add(0, -15, 0));
            prueba.assertTrue(c.fuera(el), "al vacío, sí");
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
        return enPelea(prueba, 1, "primero", zona, sala, el, otro);
    }

    private static Circulo enPelea(GameTestHelper prueba, int cual, String id, int zona, String sala, ServerPlayer el, ServerPlayer otro) {
        Progreso p = Progreso.leer(datos(Circulos.BASE + cual, zona));
        p.anotar(java.util.Map.of(), 0, "primero.juez");
        p.anotar(java.util.Map.of(), 0, "segundo.huracan");
        p.anotar(java.util.Map.of(), 0, "tercero.gargantas");
        p.anotar(java.util.Map.of(), 0, "cuarto.coloso");
        p.anotar(java.util.Map.of(), 0, "quinto.barquero");
        p.anotar(java.util.Map.of(), 0, "sexto.papa");
        p.anotar(java.util.Map.of(), 0, "septimo.haba.escena");
        p.anotar(java.util.Map.of(), 0, "octavo.sierpe");
        p.anotar(java.util.Map.of(), 0, "noveno.caido");
        Circulo c = circulo(prueba, Circulos.BASE + cual, id, p, List.of(el, otro));
        Automata a = new Automata(c, List.of(el, otro));
        for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals(sala)); i++) a.tick();
        prueba.assertTrue(c.peleando() && Automata.campo(c).equals(sala), "se llega a la pelea de " + sala);
        for (int i = 0; i < 40; i++) c.tick();
        prueba.assertTrue(c.enemigos().size() > (List.of("nido", "alguacil", "juzgado", "salon", "fuente", "tasacion", "pasarela", "tesoro", "quilla", "tribunal", "altar_mayor", "tajo", "fosa", "casa_grande", "escenario").contains(sala) ? 0 : 1), "y hay con quién");
        // el respiro que dan las escenas se cuenta en ticks del jugador, y a los de prueba no les pasan
        for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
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
        for (String k : List.of("golpe", "parry", "esquivar", "fijar", "rastrero", "especial", "cantero", "escribano", "rojo", "lapidario", "remate", "vacio", "sello", "amante", "celosa", "lecho", "boca", "trinchante", "cebado", "acunado", "tasador", "arca", "furioso", "atizador", "ancla", "predicador", "penitente", "relicario", "mesnadero", "centauro", "arbol", "impostor", "tramoyista", "titiritero", "gelido", "judas", "tempano"))
            prueba.assertTrue(Lectura.hay("pista.nueveabismos.leccion." + k), "falta el consejo " + k);
        for (String k : List.of("desprendimiento", "llamado", "llamado.otro", "tapar", "hilo", "rafagas", "rafagas.campana", "velados", "velados.otro", "baile", "baile.bien", "cebo", "cuchilla", "marea", "cienaga", "precio", "precio.otro", "puja", "puja.pierden", "puja.bien", "puja.mal", "acarreo", "prensas", "ancla", "ancla.encima", "ancla.otro", "rina", "rina.aguanta", "rina.otro", "rina.bien", "rina.solo", "rina.mal", "reliquia", "reliquia.otro", "reliquia.vacio", "culpa", "culpa.otro", "culpa.aguanta", "culpa.bien", "culpa.mal", "lanza", "lanza.otro", "corteza", "corteza.bien", "corteza.mal", "pendon", "pendon.sosten", "pendon.defiende", "pendon.bien", "pendon.mal", "tramoya", "tramoya.cambio", "tramoya.bien", "titeres", "titeres.bien", "bastidor", "bastidor.cebo", "bastidor.tira", "bastidor.fuera", "bastidor.bien", "bastidor.nadie", "bastidor.mal", "judas", "judas.otro", "judas.detras", "judas.detras.otro", "judas.bien", "tempano", "tempano.bien", "tempano.nadie", "espaldas", "espaldas.vuelve", "espaldas.aguanta", "espaldas.bien", "espaldas.mal", "comicos.careta", "comicos.coge", "comicos.otro", "comicos.guia", "comicos.pregunta", "comicos.rotos", "comicos.mal", "comicos.solo", "madre.entera", "madre.llama", "madre.llama.otro", "madre.aguanta", "madre.corta", "madre.flojo", "madre.sentado", "madre.levanta", "madre.postre", "madre.descosida", "madre.cose", "madre.cosidos", "madre.quietos", "madre.separense", "madre.abrazo", "madre.pasa", "madre.solo", "encadenados.enteros", "encadenados.aparta", "encadenados.aparta.otro", "encadenados.cruza", "encadenados.cruza.abran", "encadenados.tira", "encadenados.recoge", "encadenados.caidos", "encadenados.siega", "encadenados.siega.juntos", "encadenados.siega.pasa", "encadenados.siega.mal", "encadenados.solo", "ala.tapada", "ala.cae", "ala.cae.otro", "ala.sujeta", "ala.aguanta", "ala.raiz", "ala.nadie", "ala.viento", "ala.abrigo", "ala.rendida", "ala.mal", "ala.solo")) prueba.assertTrue(Lectura.hay("pista.nueveabismos.regla." + k), "falta " + k);
        prueba.succeed();
    }

    // --- Séptimo círculo: peleas ---------------------------------------------------------------------

    @BeforeBatch(batch = "circulo120") public static void previo120(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo120") public static void posterior120(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo121") public static void previo121(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo121") public static void posterior121(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo120", timeoutTicks = 400)
    public static void elPendonLoSostieneUnoYLoDefiendeElOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", 15, "choque", el, otro);
            List<ServerPlayer> todos = List.of(el, otro);
            EnemigoAbismo e = c.enemigos().get(0);
            for (int vez = 0; vez < 2; vez++) {
                Pendon k = new Pendon();
                k.empezar(c, List.of("200"));
                en(el, c.en("choque", -2, 0, 0));
                en(otro, c.en("choque", 2, 0, 0));
                for (int i = 0; i < 400 && k.sitio() == null; i++) { enPie(el, otro); k.tick(c, todos); }
                Vec3 p = k.sitio();
                prueba.assertTrue(p != null, "sale");
                en(el, p.add(8, 0, 0));
                en(otro, p.add(9, 0, 0));
                k.tick(c, todos);
                prueba.assertTrue(k.alferez() == null, "de lejos no lo sostiene nadie");
                c.enemigos().forEach(x -> x.iniciar(EnemigoAbismo.Accion.NINGUNA));
                e.setHealth(e.getMaxHealth() - 5);
                e.moveTo(p.x + 4, p.y, p.z);
                float vida = e.getHealth();
                if (vez == 0) {
                    en(el, p);
                    el.setHealth(8);
                    for (int i = 0; i < Pendon.HACE_FALTA - 2; i++) k.tick(c, todos);
                    prueba.assertTrue(k.alferez() == el && e.getHealth() == vida, "hay que aguantar");
                    // pegar es soltarlo
                    empuna(el, Arma.SEGADORA);
                    pide(el, com.nueveabismos.combate.Paquetes.Tipo.LIGERO);
                    k.tick(c, todos);
                    prueba.assertTrue(k.alferez() == null, "quien pega, lo suelta");
                    Combate.detener(el);
                    for (int i = 0; i < 6 && k.sitio() != null; i++) k.tick(c, todos);
                    prueba.assertTrue(k.sitio() == null && (e.getHealth() < vida || !e.isAlive()) && el.getHealth() > 8, "en pie, caen ellos y los hermanos respiran");
                } else {
                    for (int i = 0; i <= Pendon.DURA && k.sitio() != null; i++) k.tick(c, todos);
                    prueba.assertTrue(k.sitio() == null && e.getHealth() > vida, "si cae, se crecen");
                }
                k.acabar(c);
                e = c.enemigos().stream().filter(EnemigoAbismo::isAlive).findFirst().orElseThrow();
            }
        });
    }

    @GameTest(template = "vacio", batch = "circulo121", timeoutTicks = 600)
    public static void elBosqueRecuerdaLoQueHicieronConLasRamas(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            for (String que : List.of("respetadas", "cortadas")) {
                Progreso p = Progreso.leer(datos(Circulos.BASE + 7, 8));
                p.anotar(java.util.Map.of(Ramas.DECISION, que), 0, "septimo.ramas");
                Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", p, List.of(el, otro));
                Automata a = new Automata(c, List.of(el, otro));
                for (int i = 0; i < 3000 && !c.peleando(); i++) a.tick();
                for (int i = 0; i < 40; i++) c.tick();
                prueba.assertTrue(c.peleando(), "hay pelea de las dos formas");
                prueba.assertValueEqual(c.enemigos().stream().anyMatch(e -> e instanceof com.nueveabismos.entidad.ArbolVivo), que.equals("cortadas"), "si las cortan, empieza peor");
                limpiar(prueba.getLevel());
            }
        });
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

    // --- Jefes menores -----------------------------------------------------------------------------------

    /** El círculo y sus enemigos, a la vez: aquí nadie más los mueve. */
    private static void avanzar(Circulo c, int ticks) {
        for (int i = 0; i < ticks; i++) {
            for (EnemigoAbismo e : List.copyOf(c.enemigos())) e.tick();
            c.tick();
        }
    }

    private static float herir(EnemigoAbismo e, ServerPlayer j, float dano) {
        float antes = e.getHealth();
        e.invulnerableTime = 0;
        e.hurt(j.damageSources().playerAttack(j), dano);
        return antes - e.getHealth();
    }

    private static void enPie(ServerPlayer... todos) { for (ServerPlayer j : todos) j.setHealth(j.getMaxHealth()); }

    /** El último que ha salido ya puede pelear. */
    private static void levantar(Circulo c) { for (EnemigoAbismo e : c.enemigos()) if (e.surgiendo()) e.iniciar(EnemigoAbismo.Accion.NINGUNA); }

    @GameTest(template = "vacio", batch = "circulo200", timeoutTicks = 400)
    public static void elQueSeQuedaFueraDeAlcanceVuelve(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, ZONA_NIDO, "nido", el, otro);
            levantar(c);
            EnemigoAbismo jefe = c.enemigos().get(0);
            Vec3 sitio = jefe.position();
            el.setOnGround(true);
            otro.setOnGround(true);
            EnemigoAbismo suelto = Registros.OLVIDADO.get().create(prueba.getLevel());
            // en lo alto, sobre una losa suelta: ni baja ni se llega
            Vec3 fuera = sitio.add(0, 14, 0);
            BlockPos losa = BlockPos.containing(fuera).below();
            prueba.getLevel().setBlockAndUpdate(losa, Blocks.STONE.defaultBlockState());
            suelto.moveTo(fuera.x, fuera.y, fuera.z, 0, 0);
            prueba.getLevel().addFreshEntity(suelto);
            suelto.setOnGround(true);
            c.enemigos().add(suelto);
            prueba.assertFalse(suelto.perdido(List.of(el, otro)), "recién salido no se toca");
            suelto.tickCount += EnemigoAbismo.ABANDONO;
            jefe.tickCount += EnemigoAbismo.ABANDONO;
            prueba.assertTrue(suelto.perdido(List.of(el, otro)), "sin camino hasta nadie, está perdido");
            prueba.assertFalse(jefe.perdido(List.of(el, otro)), "los jefes no se mueven de su sitio");
            for (int i = 0; i < 80; i++) c.tick();
            prueba.assertTrue(suelto.isAlive() && suelto.getY() < fuera.y - 5, "vuelve junto a un hermano");
            prueba.getLevel().setBlockAndUpdate(losa, Blocks.AIR.defaultBlockState());
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo12")
    public static void elNombreArrancadoSoloLoDevuelveElHermano(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, ZONA_NIDO, "nido", el, otro);
            Partera p = (Partera) c.enemigos().get(0);
            levantar(c);
            Vec3 o = p.position();
            Runnable cerca = () -> {
                enPie(el, otro);
                en(el, o.add(5, 0, 0));
                en(otro, o.add(-5, 0, 0));
            };
            cerca.run();
            prueba.assertTrue(p.arrancar(List.of(el, otro)), "empieza a arrancar");
            ServerPlayer v = p.elegidos().get(0), h = v == el ? otro : el;
            p.factorDano(Movimiento.PESADO, v);
            prueba.assertValueEqual(p.elegidos().size(), 1, "el suyo no lo salva uno mismo");
            p.factorDano(Movimiento.LIGERO1, h);
            prueba.assertValueEqual(p.elegidos().size(), 1, "un golpe flojo no basta");
            p.factorDano(Movimiento.PESADO, h);
            prueba.assertTrue(p.elegidos().isEmpty() && p.accion() == EnemigoAbismo.Accion.TAMBALEO, "el pesado del hermano la corta");
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            cerca.run();
            prueba.assertTrue(p.arrancar(List.of(el, otro)), "lo intenta otra vez");
            ServerPlayer sin = p.elegidos().get(0), con = sin == el ? otro : el;
            avanzar(c, Partera.TICKS_ARRANCAR + 2);
            prueba.assertTrue(p.sinNombre(sin) && !p.sinNombre(con), "se queda sin nombre");
            prueba.assertTrue(c.faena(Hermano.de(sin)) == null && c.faena(Hermano.de(con)) != null, "y solo su hermano puede romper la lápida");
            BlockPos b = BlockPos.containing(c.faena(Hermano.de(con)).donde());
            prueba.assertTrue(prueba.getLevel().getBlockState(b).is(Registros.LAPIDA.get()), "que está ahí");
            prueba.assertTrue(herir(p, sin, 20) < herir(p, con, 20) * 0.35F, "sin nombre apenas hiere");
            for (int i = 0; i < 80 && p.sinNombre(sin); i++) {
                enPie(el, otro);
                c.faena(Hermano.de(con)).alPulsar().accept(con);
                c.tick();
            }
            prueba.assertTrue(!p.sinNombre(sin) && prueba.getLevel().getBlockState(b).isAir(), "rota la piedra, vuelve el nombre");
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            cerca.run();
            prueba.assertTrue(p.arrancar(List.of(el, otro)), "y a la tercera");
            for (int i = 0; i < 420 && c.enemigos().size() < 2; i++) {
                cerca.run();
                avanzar(c, 1);
            }
            prueba.assertTrue(c.enemigos().size() == 2 && c.enemigos().get(1) instanceof Lapidario, "si nadie la rompe, echa a andar");
            // segunda fase
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            prueba.assertTrue(p.getHealth() > p.getMaxHealth() * 0.5F, "no se salta la segunda fase");
            c.tick();
            prueba.assertValueEqual(p.fase(), 2, "cambia de fase");
            prueba.assertTrue(herir(p, el, 50) == 0, "y mientras cambia no se la hiere");
            for (int i = 0; i < 80 && p.accion() == EnemigoAbismo.Accion.CAMBIAR; i++) {
                cerca.run();
                avanzar(c, 1);
            }
            for (int i = 0; i < 20 && !p.arrancar(List.of(el, otro)); i++) {
                p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                cerca.run();
            }
            prueba.assertValueEqual(p.elegidos().size(), 2, "ahora va a por los dos");
            for (int i = 0; i < Partera.TICKS_ARRANCAR + 2; i++) {
                cerca.run();
                avanzar(c, 1);
            }
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null
                    && !c.faena(Hermano.SEPULTURERO).donde().equals(c.faena(Hermano.CAMPANERO).donde()), "y cada uno rompe la del otro");
            BlockPos una = BlockPos.containing(c.faena(Hermano.SEPULTURERO).donde());
            // sin fuerzas
            p.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO && p.isAlive(), "se rinde, pero no cae sin su escena");
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null && prueba.getLevel().getBlockState(una).isAir(), "y no quedan lápidas");
            prueba.assertTrue(c.enemigos().stream().noneMatch(e -> e instanceof Lapidario && e.isAlive()), "ni lo que talló");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo13")
    public static void soloHiereAlQueNoMira(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, ZONA_ALGUACIL, "alguacil", el, otro);
            Alguacil a = (Alguacil) c.enemigos().get(0);
            levantar(c);
            Vec3 o = a.position();
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(9, 0, 0));
                en(otro, o.add(-9, 0, 0));
            };
            lejos.run();
            c.tick();
            ServerPlayer visto = a.mira(el) ? el : otro, libre = visto == el ? otro : el;
            prueba.assertTrue(a.mira(visto) && !a.mira(libre), "mira a uno");
            prueba.assertTrue(a.cubierto(visto) && a.factorDano(Movimiento.PESADO, visto) < 0.2F && a.factorDano(Movimiento.PESADO, libre) == 1, "y solo lo hiere el otro");
            a.sufrirParry(visto);
            prueba.assertTrue(a.factorDano(Movimiento.PESADO, visto) == 1, "tras un parry, los dos");
            for (int i = 0; i < 400 && a.mira(visto); i++) {
                lejos.run();
                a.iniciar(EnemigoAbismo.Accion.NINGUNA);
                c.tick();
            }
            prueba.assertTrue(a.mira(libre), "y al rato cambia");
            a.acusar(null);
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            c.tick();
            prueba.assertTrue(a.mira(el) || a.mira(otro), "si pierde al que miraba, elige enseguida");
            a.setHealth(1);
            c.tick();
            prueba.assertValueEqual(a.fase(), 2, "cambia de fase");
            for (int i = 0; i < 200 && c.enemigos().stream().noneMatch(e -> ((Alguacil) e).esCopia()); i++) {
                lejos.run();
                avanzar(c, 1);
            }
            prueba.assertValueEqual(c.enemigos().size(), 2, "ahora son dos");
            Alguacil copia = (Alguacil) c.enemigos().get(1);
            levantar(c);
            for (int i = 0; i < 400 && !(a.mira(el) && copia.mira(otro) || a.mira(otro) && copia.mira(el)); i++) {
                a.iniciar(EnemigoAbismo.Accion.NINGUNA);
                copia.iniciar(EnemigoAbismo.Accion.NINGUNA);
                lejos.run();
                c.tick();
            }
            prueba.assertTrue(a.mira(el) != copia.mira(el) && a.mira(otro) != copia.mira(otro), "uno para cada hermano");
            float vida = a.getHealth();
            herir(copia, a.mira(el) ? el : otro, 20);
            prueba.assertTrue(a.getHealth() < vida, "con una sola vida");
            a.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(a.accion() == EnemigoAbismo.Accion.RENDIDO && c.enemigos().size() == 1, "al rendirse queda el de verdad");
            // si la escena sale mal, vuelven a ser dos
            a.rehacerse(a.getMaxHealth() * 0.2F);
            for (int i = 0; i < 200 && c.enemigos().size() < 2; i++) {
                lejos.run();
                avanzar(c, 1);
            }
            prueba.assertValueEqual(c.enemigos().size(), 2, "y si se rehace, otra vez dos");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo14")
    public static void laGuardiaSoloSeAbreEntreLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, ZONA_JUZGADO, "juzgado", el, otro);
            Juez z = (Juez) c.enemigos().get(0);
            levantar(c);
            Vec3 o = z.position();
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(13, 0, -3));
                en(otro, o.add(-13, 0, -3));
            };
            lejos.run();
            c.tick();
            prueba.assertTrue(z.cubierto(el) && z.cubierto(otro), "empieza en guardia");
            float cerrado = herir(z, el, 50), aguante = z.aguante();
            z.perderAguante(50, true);
            prueba.assertTrue(cerrado > 0 && cerrado < 50 * 0.2F && z.aguante() == aguante, "así apenas se le hiere: " + cerrado);
            // fase 1: los dos platos
            List<Vec3> platos = platos(c, lejos);
            prueba.assertTrue(platos.get(0).distanceTo(platos.get(1)) > 6, "lejos uno del otro");
            for (int i = 0; i < 80; i++) {
                lejos.run();
                en(el, platos.get(0));
                avanzarSinPegar(c, z);
            }
            prueba.assertTrue(z.cubierto(el), "uno solo no basta");
            for (int i = 0; i < 80 && z.cubierto(el); i++) {
                en(el, platos.get(0));
                en(otro, platos.get(1));
                avanzarSinPegar(c, z);
            }
            prueba.assertTrue(z.abierto() && platosPuestos(c) == 0, "los dos a la vez se la abren, y los platos se van");
            prueba.assertTrue(herir(z, el, 50) > 45, "y ahora sí se le hiere");
            // si uno se va no hay quien suba al otro plato
            for (int i = 0; i < 400 && z.abierto(); i++) avanzarSinPegar(c, z);
            prueba.assertTrue(z.cubierto(el), "al rato se vuelve a cubrir");
            // segunda fase: el peso
            z.setHealth(1);
            prueba.assertTrue(z.getHealth() > z.getMaxHealth() * 0.7F, "no se salta ninguna fase");
            for (int f = 2; f <= 3; f++) {
                // aunque lo pille con el mazo en alto
                if (f == 3) sentencia(prueba, c, z, lejos, el, otro);
                z.iniciar(EnemigoAbismo.Accion.NINGUNA);
                z.setHealth(1);
                c.tick();
                prueba.assertValueEqual(z.fase(), f, "cambia de fase");
                prueba.assertTrue(z.condenado() == null && platosPuestos(c) == 0 && !cargado(el) && !cargado(otro), "y no arrastra lo de antes");
                for (int i = 0; i < 60 && z.accion() == EnemigoAbismo.Accion.CAMBIAR; i++) {
                    lejos.run();
                    avanzar(c, 1);
                }
                if (f == 2) {
                    ServerPlayer uno = sentencia(prueba, c, z, lejos, el, otro);
                    float vida = uno.getHealth();
                    for (int i = 0; i < Juez.TICKS_SENTENCIA + 5 && cargado(uno); i++) avanzar(c, 1);
                    prueba.assertTrue(!cargado(uno) && uno.getHealth() < vida && z.cubierto(uno), "sin su hermano le cae el mazo");
                    ServerPlayer dos = sentencia(prueba, c, z, lejos, el, otro), h = dos == el ? otro : el;
                    prueba.assertTrue(uno != dos, "se turnan");
                    vida = dos.getHealth();
                    for (int i = 0; i < Juez.TICKS_SENTENCIA + 5 && cargado(dos); i++) {
                        en(h, dos.position().add(1.5, 0, 0));
                        if (Combate.movimiento(h) != Movimiento.BLOQUEO) Combate.recibir(h, new com.nueveabismos.combate.Paquetes.Accion(com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO, 0, 0));
                        avanzar(c, 1);
                    }
                    Combate.detener(h);
                    prueba.assertTrue(!cargado(dos) && dos.getHealth() == vida && z.abierto(), "si lo cubre, no le pasa nada y se le abre la guardia");
                }
            }
            // la tercera junta las dos cosas
            List<Vec3> dos = platos(c, lejos);
            prueba.assertTrue(cargado(el) != cargado(otro), "platos con uno cargado");
            for (int i = 0; i < 80 && z.cubierto(el); i++) {
                enPie(el, otro);
                en(el, dos.get(0));
                en(otro, dos.get(1));
                avanzarSinPegar(c, z);
            }
            prueba.assertTrue(z.abierto() && !cargado(el) && !cargado(otro), "y también se abre");
            platos(c, lejos);
            // desaparece de golpe, como al desconectarse: no puede quedar el peso
            z.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(z.accion() == EnemigoAbismo.Accion.RENDIDO && z.isAlive(), "se rinde, pero no cae sin su escena");
            prueba.assertTrue(platosPuestos(c) == 0 && !cargado(el) && !cargado(otro), "sin dejar nada puesto");
            z.rehacerse(z.getMaxHealth() * 0.08F);
            platos(c, lejos);
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando() && platosPuestos(c) == 0 && !cargado(el) && !cargado(otro), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo15")
    public static void aUnoSoloNoLePideLoDeDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Progreso p = Progreso.leer(datos(Circulos.BASE + 1, ZONA_JUZGADO));
            p.anotar(java.util.Map.of(), 0, "primero.juez");
            Circulo c = circulo(prueba, Circulos.BASE + 1, "primero", p, todos);
            Automata a = new Automata(c, List.of(el, otro));
            for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals("juzgado")); i++) a.tick();
            for (int i = 0; i < 40; i++) c.tick();
            Juez z = (Juez) c.enemigos().get(0);
            levantar(c);
            Vec3 o = z.position();
            platos(c, () -> {
                enPie(el, otro);
                en(el, o.add(13, 0, -3));
                en(otro, o.add(-13, 0, -3));
            });
            todos.remove(otro);
            for (int i = 0; i < 3; i++) c.tick();
            prueba.assertTrue(platosPuestos(c) == 0 && z.abierto(), "si el otro se va, la guardia queda abierta");
            todos.add(otro);
            c.reiniciarZona();
        });
    }

    /** El juez, quieto: aquí solo cuentan sus reglas. */
    private static void avanzarSinPegar(Circulo c, Juez z) {
        if (z.accion() != EnemigoAbismo.Accion.TAMBALEO && z.accion() != EnemigoAbismo.Accion.CONJURAR) z.iniciar(EnemigoAbismo.Accion.NINGUNA);
        avanzar(c, 1);
    }

    private static boolean cargado(ServerPlayer j) { return j.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(NueveAbismos.id("peso")); }

    /** Los centros de los platos que hay en el suelo de la sala del juicio. */
    private static List<Vec3> enElSuelo(Circulo c) {
        List<Vec3> r = new java.util.ArrayList<>();
        Vec3 o = c.en("juzgado", 0, 0, 0);
        for (BlockPos b : BlockPos.betweenClosed(BlockPos.containing(o).offset(-20, -1, -20), BlockPos.containing(o).offset(20, 3, 20)))
            if (c.mundo().getBlockState(b).is(Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB)) r.add(Vec3.atBottomCenterOf(b).add(0, 0.5, 0));
        return r;
    }

    private static int platosPuestos(Circulo c) { return enElSuelo(c).size(); }

    private static List<Vec3> platos(Circulo c, Runnable lejos) {
        Juez z = (Juez) c.enemigos().get(0);
        for (int i = 0; i < 1500; i++) {
            lejos.run();
            avanzarSinPegar(c, z);
            if (i % 5 == 0 && platosPuestos(c) == 2) return enElSuelo(c);
        }
        throw new net.minecraft.gametest.framework.GameTestAssertException("no caen los platos");
    }

    /** Hasta que le alza el mazo a uno. */
    private static ServerPlayer sentencia(GameTestHelper prueba, Circulo c, Juez z, Runnable lejos, ServerPlayer el, ServerPlayer otro) {
        for (int i = 0; i < 1500 && (z.condenado() == null || !cargado(z.condenado())); i++) {
            lejos.run();
            avanzarSinPegar(c, z);
        }
        prueba.assertTrue(z.condenado() != null && cargado(z.condenado()) && cargado(el) != cargado(otro), "carga a uno y le alza el mazo");
        return z.condenado();
    }

    // --- El segundo círculo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "circulo20", timeoutTicks = 400)
    public static void elFarolLoLlevaSoloElSepulturero(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo antes = circulo(prueba, Circulos.BASE + 2, "segundo", Progreso.leer(datos(Circulos.BASE + 2, 1)), List.of(el, otro));
            prueba.assertFalse(antes.segundaDe(Hermano.SEPULTURERO), "en la capilla aún no");
            Circulo c = circulo(prueba, Circulos.BASE + 2, "segundo", Progreso.leer(datos(Circulos.BASE + 2, 2)), List.of(el, otro));
            prueba.assertTrue(c.segundaDe(Hermano.SEPULTURERO) && !c.segundaDe(Hermano.CAMPANERO), "desde la galería, solo Daniel");
        });
    }

    @GameTest(template = "vacio", batch = "circulo21", timeoutTicks = 400)
    public static void elVendavalSoloAmainaConLaCampanaYTerminaAlLlegar(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 2, "segundo", Progreso.leer(datos(Circulos.BASE + 2, 5)), List.of(el, otro));
            Vendaval v = new Vendaval();
            v.empezar(c, List.of("rellano_dos", "8", "9", "viento_torre"));
            for (ServerPlayer j : List.of(el, otro)) en(j, c.en("rellano_dos", -9, 0, -9));
            prueba.assertFalse(v.tick(c, List.of(el, otro)), "sin llegar no acaba");
            en(el, c.en("rellano_dos", 6, 0, 4));
            prueba.assertFalse(v.resguardado(c, el) && v.resguardado(c, otro), "a cielo abierto no hay dónde taparse");
            for (ServerPlayer j : List.of(el, otro)) en(j, v.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(v.tick(c, List.of(el, otro)), "con los dos allí, pasado");
        });
    }

    @GameTest(template = "vacio", batch = "circulo22", timeoutTicks = 400)
    public static void elPuenteVeladoSoloExisteJuntoAlFarol(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 2, "segundo", Progreso.leer(datos(Circulos.BASE + 2, 2)), List.of(el, otro));
            c.levantarCerca("balcon");
            for (ServerPlayer j : List.of(el, otro)) en(j, c.en("balcon", 0, 0, -4));
            Velado v = new Velado();
            v.empezar(c, List.of("velo", "mirador", "0", "-4"));
            BlockPos cerca = BlockPos.containing(c.en("balcon", 0, -1, 14)), lejos = BlockPos.containing(c.en("balcon", 0, -1, 26));
            v.tick(c, List.of(el, otro));
            prueba.assertTrue(prueba.getLevel().getBlockState(cerca).isAir(), "sin Farol no hay nada");
            el.setItemInHand(InteractionHand.MAIN_HAND, Arma.FAROL.objeto().getDefaultInstance());
            en(el, c.en("balcon", 0, 0, 12));
            v.tick(c, List.of(el, otro));
            prueba.assertTrue(prueba.getLevel().getBlockState(cerca).is(Registros.PUENTE.get()), "a su luz, sí");
            prueba.assertTrue(prueba.getLevel().getBlockState(lejos).isAir(), "más allá, no");
        });
    }

    @GameTest(template = "vacio", batch = "circulo23", timeoutTicks = 400)
    public static void lasRafagasArrastranMenosALosAmantesYAmainanConLaCampana(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 5, "rellano_dos", el, otro);
            c.refuerzo(Registros.OLVIDADO.get(), new Vec3(2, 29, 613));
            for (int i = 0; i < 40; i++) c.tick();
            levantar(c);
            EnemigoAbismo suelto = c.enemigos().stream().filter(e -> e instanceof com.nueveabismos.entidad.Olvidado).findFirst().orElseThrow();
            EnemigoAbismo amante = c.enemigos().stream().filter(e -> e instanceof Amante).findFirst().orElseThrow();
            // sin su propio tick, lo que se mueven es lo que empuja el viento
            for (int i = 0; i < 200; i++) c.tick();
            prueba.assertTrue(suelto.getDeltaMovement().horizontalDistance() > 1, "a los demás los arrastra: " + suelto.getDeltaMovement());
            prueba.assertTrue(amante.getDeltaMovement().horizontalDistance() < 0.1, "los Amantes van con él");
            Automata.campana(c, "viento_torre");
            suelto.setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < 170; i++) c.tick();
            prueba.assertTrue(suelto.getDeltaMovement().horizontalDistance() < 0.1, "con la campana, calma");
        });
    }

    @GameTest(template = "vacio", batch = "circulo24", timeoutTicks = 400)
    public static void lejosDelFarolApenasSeLosHiere(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 2, "cortinas", el, otro);
            levantar(c);
            EnemigoAbismo e = c.enemigos().get(0);
            en(el, e.position().add(0, 0, 14));
            for (int i = 0; i < 50; i++) c.tick();
            prueba.assertTrue(e.velado() && Math.abs(herir(e, otro, 10) - 1.5) < 0.01, "a oscuras casi no le duele");
            el.setItemInHand(InteractionHand.MAIN_HAND, Arma.FAROL.objeto().getDefaultInstance());
            en(el, e.position().add(0, 0, 3));
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(!e.velado() && herir(e, otro, 10) > 9, "alumbrado, sí");
            en(el, e.position().add(0, 0, 14));
            for (int i = 0; i < 60; i++) c.tick();
            prueba.assertTrue(e.velado(), "y al irse la luz vuelve a borrarse");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nadie");
        });
    }

    @GameTest(template = "vacio", batch = "circulo25", timeoutTicks = 400)
    public static void elValsLosEmbelesaOLosDesata(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 6, "vestidor", el, otro);
            levantar(c);
            Vec3[] aro = {null};
            Consumer<Efecto> antes = Efecto.alEnviar;
            Efecto.alEnviar = e -> { if (e.clase() == Efecto.Clase.PLATO) aro[0] = new Vec3(e.x(), e.y(), e.z()); };
            try {
                for (int i = 0; i < 200 && aro[0] == null; i++) c.tick();
                prueba.assertTrue(aro[0] != null, "sale el aro");
                en(el, aro[0]);
                en(otro, aro[0].add(1, 0, 0));
                levantar(c);
                for (int i = 0; i < 24; i++) c.tick();
                prueba.assertTrue(c.enemigos().stream().allMatch(EnemigoAbismo::frenadoPorCampana), "los dos dentro: se quedan mirando");
                aro[0] = null;
                for (int i = 0; i < 420 && aro[0] == null; i++) c.tick();
                en(el, aro[0]);
                en(otro, aro[0].add(6, 0, 0));
                levantar(c);
                for (int i = 0; i < 175; i++) c.tick();
                prueba.assertTrue(c.enemigos().stream().anyMatch(e -> e instanceof Amante a && a.enDuelo()), "si uno no entra, se desatan");
            } finally {
                Efecto.alEnviar = antes;
            }
        });
    }

    // --- Ayudas ----------------------------------------------------------------------------------------

    private static CompoundTag datos(int nivel, int zona) {
        CompoundTag t = new CompoundTag();
        t.putInt("nivel", nivel);
        t.putInt("zona", zona);
        return t;
    }

    // --- Los jefes menores del segundo círculo

    /** El hermano llega a la sortija que le toca y la aplasta. */
    private static boolean aplastar(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        for (int i = 0; i < 40 && c.faena(h) != null; i++) {
            en(j, c.faena(h).donde());
            c.faena(h).alPulsar().accept(j);
            c.tick();
        }
        return c.faena(h) == null;
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo26")
    public static void lasSortijasLasAplastaElHermanoYLaCadenaTambien(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 3, "salon", el, otro);
            Pretendiente p = (Pretendiente) c.enemigos().get(0);
            levantar(c);
            Vec3 o = p.position();
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(6, 0, 0));
                en(otro, o.add(-6, 0, 0));
            };
            lejos.run();
            c.tick();
            prueba.assertTrue(p.cubierto(el) && p.cubierto(otro), "con sortijas está cubierto");
            float flojo = herir(p, el, 20);
            p.factorDano(Movimiento.LIGERO1, el);
            c.tick();
            prueba.assertValueEqual(p.sortijas(), 3, "un golpe flojo no le quita ninguna");
            p.factorDano(Movimiento.PESADO, el);
            c.tick();
            prueba.assertTrue(p.sortijas() == 2 && c.faena(Hermano.de(otro)) != null && c.faena(Hermano.de(el)) == null, "la que tira uno es para el otro");
            for (int i = 0; i < 200 && p.sortijas() < 3; i++) {
                lejos.run();
                c.tick();
            }
            prueba.assertTrue(p.sortijas() == 3 && c.faena(Hermano.de(otro)) == null, "si nadie la aplasta, vuelve a su dedo");
            for (int n = 0; n < 3; n++) {
                ServerPlayer tira = n % 2 == 0 ? el : otro;
                lejos.run();
                for (int i = 0; i < 40; i++) p.aiStep();
                p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                p.factorDano(Movimiento.PESADO, tira);
                c.tick();
                prueba.assertTrue(aplastar(c, tira == el ? otro : el), "aplasta la " + n);
            }
            c.tick();
            prueba.assertTrue(p.abierto() && !p.cubierto(el), "sin sortijas se le puede herir");
            prueba.assertTrue(herir(p, el, 20) > flojo * 2, "y se nota");
            for (int i = 0; i < 260 && p.abierto(); i++) {
                lejos.run();
                avanzar(c, 1);
            }
            prueba.assertTrue(!p.abierto() && p.sortijas() == 3, "y al rato se pone otras");
            p.setHealth(1);
            c.tick();
            prueba.assertValueEqual(p.fase(), 2, "cambia de fase");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && p.novio() == null; i++) {
                    lejos.run();
                    avanzar(c, 1);
                }
                ServerPlayer novio = p.novio(), h = novio == el ? otro : el;
                prueba.assertTrue(novio != null, "pide la mano de uno");
                Vec3 q = p.position();
                float antes = novio.getHealth();
                // a los jugadores de prueba no les pasan los ticks: un golpe de antes de la pedida los dejaría a salvo del siguiente
                novio.invulnerableTime = 0;
                for (int i = 0; i < 140 && p.novio() == novio; i++) {
                    en(novio, q.add(5, 0, 0));
                    en(h, vez == 0 && i > 20 ? q.add(2.5, 0, 0) : q.add(-5, 0, 4));
                    avanzar(c, 1);
                }
                if (vez == 0) prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.TAMBALEO && p.sortijas() == 2 && novio.getHealth() == antes, "si el otro se cruza, no hay boda");
                else prueba.assertTrue(novio.getHealth() < antes && novio.isAlive() && p.sortijas() == 3, "si nadie se opone, duele y se viste de nuevo");
            }
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO, "se rinde a la espera de la escena");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando() && c.faena(Hermano.SEPULTURERO) == null, "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo27")
    public static void aLasTresHayQueHacerlesCaso(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 6, "novias", el, otro);
            for (int i = 0; i < 100 && c.enemigos().size() < 3; i++) c.tick();
            List<Novia> todas = c.enemigos().stream().map(e -> (Novia) e).toList();
            levantar(c);
            prueba.assertTrue(todas.size() == 3 && todas.stream().filter(Novia::esCopia).count() == 2, "son tres con una sola vida");
            prueba.assertValueEqual(todas.stream().map(Novia::cual).distinct().count(), 3L, "y cada una es distinta");
            Novia a = todas.stream().filter(n -> !n.esCopia()).findFirst().orElseThrow(), b = todas.stream().filter(Novia::esCopia).findFirst().orElseThrow();
            Vec3 o = a.position();
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(7, 0, -6));
                en(otro, o.add(-7, 0, -6));
            };
            lejos.run();
            float vida = a.getHealth();
            herir(b, el, 20);
            prueba.assertTrue(a.getHealth() < vida, "lo que sufre una lo sufren todas");
            Runnable quietas = () -> todas.forEach(n -> { if (n.accion() != EnemigoAbismo.Accion.CONJURAR) n.iniciar(EnemigoAbismo.Accion.NINGUNA); });
            for (int i = 0; i < 500 && todas.stream().noneMatch(n -> n.accion() == EnemigoAbismo.Accion.CONJURAR); i++) {
                lejos.run();
                quietas.run();
                c.tick();
            }
            List<Novia> lloran = todas.stream().filter(n -> n.accion() == EnemigoAbismo.Accion.CONJURAR).toList();
            prueba.assertValueEqual(lloran.size(), 1, "si no les hacen caso llora una, y solo una");
            lloran.get(0).factorDano(Movimiento.LIGERO1, el);
            prueba.assertTrue(lloran.get(0).accion() == EnemigoAbismo.Accion.CONJURAR, "un golpe flojo no la calla");
            lloran.get(0).factorDano(Movimiento.PESADO, el);
            prueba.assertTrue(lloran.get(0).accion() == EnemigoAbismo.Accion.TAMBALEO, "uno pesado sí");
            lloran.get(0).atendida();
            enPie(el, otro);
            todas.forEach(Novia::atendida);
            b.iniciar(EnemigoAbismo.Accion.NINGUNA);
            b.plantar();
            en(el, o.add(3, 0, -3));
            en(otro, o.add(-3, 0, -3));
            for (int i = 0; i < 60 && b.accion() == EnemigoAbismo.Accion.CONJURAR; i++) b.tick();
            prueba.assertTrue(el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth(), "si nadie la calla, lo pagan los dos");
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            a.setHealth(1);
            c.tick();
            c.tick();
            prueba.assertTrue(a.fase() == 2, "cambia de fase");
            // el ramo: tres pases y al suelo
            boolean disputa = false, lanzado = false;
            for (int i = 0; i < 1600 && !disputa; i++) {
                enPie(el, otro);
                todas.forEach(Novia::atendida);
                boolean junta = i % 30 < 5;
                en(el, o.add(junta ? 0.8 : 7, 0, -6));
                en(otro, o.add(junta ? -0.8 : -7, 0, -6));
                avanzar(c, 1);
                lanzado |= todas.stream().anyMatch(Novia::conRamo);
                disputa = todas.stream().anyMatch(n -> n.accion() == EnemigoAbismo.Accion.DISPUTAR);
            }
            prueba.assertTrue(lanzado && disputa, "tiran el ramo y, tras pasárselo, se pelean por él");
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            a.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(todas.stream().allMatch(n -> n.accion() == EnemigoAbismo.Accion.RENDIDO), "se rinden las tres");
            a.rehacerse(a.getMaxHealth() * 0.2F);
            c.tick();
            prueba.assertTrue(todas.stream().noneMatch(n -> n.accion() == EnemigoAbismo.Accion.RENDIDO) && todas.stream().allMatch(Novia::isAlive), "y se rehacen las tres");
            a.vencer(el);
            for (Novia n : todas) n.aiStep();
            prueba.assertTrue(todas.stream().noneMatch(Novia::isAlive), "y caen juntas");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && !c.peleando(), "al reiniciar no queda nada");
        });
    }

    // --- El jefe del segundo círculo ----------------------------------------------------------------------

    private static Reina reina(Circulo c) { return (Reina) c.enemigos().stream().filter(e -> e instanceof Reina r && !r.esCopia()).findFirst().orElseThrow(); }
    private static Consorte consorte(Circulo c) { return (Consorte) c.enemigos().stream().filter(e -> e instanceof Consorte).findFirst().orElse(null); }

    /** Los del ojo, sin pegar: aquí solo cuentan sus reglas. */
    private static void mirar(Circulo c, ServerPlayer el, ServerPlayer otro) {
        enPie(el, otro);
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            var a = e.accion();
            if (a == EnemigoAbismo.Accion.ATAQUE || a == EnemigoAbismo.Accion.ATAQUE_DOBLE || a == EnemigoAbismo.Accion.CARGA || a == EnemigoAbismo.Accion.ATAQUE_IMPARABLE) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
        }
        avanzar(c, 1);
        enPie(el, otro);
    }

    /** Le quita la vida que falta para la fase siguiente, y espera a que cambie. */
    private static void pasarA(GameTestHelper prueba, Circulo c, int fase, ServerPlayer el, ServerPlayer otro) {
        Reina r = reina(c);
        r.setHealth(r.getMaxHealth() * (fase == 2 ? 0.7F : 0.42F));
        for (int i = 0; i < 160 && (r.fase() < fase || r.accion() == EnemigoAbismo.Accion.CAMBIAR); i++) mirar(c, el, otro);
        prueba.assertTrue(r.fase() == fase && r.accion() != EnemigoAbismo.Accion.CAMBIAR, "pasa a la fase " + fase + ": " + r.fase() + " " + r.accion());
        prueba.assertFalse(r.abierto(), "y vuelve a estar guardada");
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo28")
    public static void alJuntarlosSeLesVaElViento(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 7, "ojo", el, otro);
            levantar(c);
            Reina r = reina(c);
            Consorte k = consorte(c);
            Vec3 a = c.en("ojo", -8, 0, 0), b = c.en("ojo", 8, 0, 0);
            Runnable aparte = () -> {
                r.teleportTo(a.x, a.y, a.z);
                k.teleportTo(b.x, b.y, b.z);
                en(el, a.add(0, 0, 3));
                en(otro, b.add(0, 0, 3));
            };
            for (int i = 0; i < 80; i++) {
                aparte.run();
                mirar(c, el, otro);
            }
            prueba.assertTrue(r.cubierto(el) && k.cubierto(otro), "apartados, los guarda el viento");
            float flojo = herir(r, el, 20), vida = r.getHealth();
            herir(k, otro, 20);
            prueba.assertTrue(r.getHealth() < vida, "con una sola vida para los dos");
            for (int i = 0; i < 40 && !r.abierto(); i++) {
                k.teleportTo(a.x + 2, a.y, a.z);
                r.teleportTo(a.x, a.y, a.z);
                en(el, a.add(0, 0, 3));
                en(otro, a.add(2, 0, 3));
                mirar(c, el, otro);
            }
            prueba.assertTrue(r.abierto() && k.abierto(), "juntos, se quedan los dos sin viento");
            prueba.assertTrue(herir(r, el, 20) > flojo * 4, "y se nota");
            for (int i = 0; i < 260 && r.abierto(); i++) {
                aparte.run();
                mirar(c, el, otro);
            }
            prueba.assertFalse(r.abierto(), "y al rato les vuelve");
            c.reiniciarZona();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 600, batch = "circulo29")
    public static void lasDosCampanasHanDeSonarALaVez(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 7, "ojo", el, otro);
            levantar(c);
            Reina r = reina(c);
            BlockPos esquina = BlockPos.containing(c.en("ojo", 0, 0, 0));
            java.util.function.Supplier<List<net.minecraft.world.level.block.state.BlockState>> foto = () -> {
                List<net.minecraft.world.level.block.state.BlockState> l = new java.util.ArrayList<>();
                for (BlockPos p : BlockPos.betweenClosed(esquina.offset(-19, -2, -9), esquina.offset(19, 13, 9))) l.add(prueba.getLevel().getBlockState(p));
                return l;
            };
            var antes = foto.get();
            Runnable centro = () -> {
                en(el, c.en("ojo", -2, 0, -4));
                en(otro, c.en("ojo", 2, 0, -4));
            };
            centro.run();
            pasarA(prueba, c, 2, el, otro);
            for (int i = 0; i < 400 && (c.faena(Hermano.SEPULTURERO) == null || c.faena(Hermano.CAMPANERO) == null); i++) {
                centro.run();
                mirar(c, el, otro);
            }
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null, "sube el suelo, con una campana para cada uno");
            prueba.assertTrue(r.vuela() && r.getY() > esquina.getY() + 3, "y ella está en el aire");
            prueba.assertFalse(foto.get().equals(antes), "el suelo no está como estaba");
            var suya = c.faena(Hermano.SEPULTURERO);
            suya.alPulsar().accept(el);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && !r.abierto(), "una sola no basta");
            for (int i = 0; i < 300 && c.faena(Hermano.SEPULTURERO) == null; i++) {
                centro.run();
                mirar(c, el, otro);
            }
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && !r.abierto(), "si el otro tarda, hay que volver a tocarla");
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            prueba.assertTrue(r.abierto() && !r.vuela(), "las dos, y se viene abajo");
            for (int i = 0; i < 120; i++) {
                centro.run();
                mirar(c, el, otro);
            }
            prueba.assertTrue(foto.get().equals(antes), "el suelo vuelve a ser el que era");
            prueba.assertTrue(r.getY() < esquina.getY() + 1.5, "y ella está en él");
            // a mitad de todo, si se pierde o se cambia, tampoco queda nada
            for (int i = 0; i < 500 && c.faena(Hermano.SEPULTURERO) == null; i++) {
                centro.run();
                mirar(c, el, otro);
            }
            prueba.assertFalse(foto.get().equals(antes), "vuelve a subir");
            c.reiniciarZona();
            prueba.assertTrue(foto.get().equals(antes), "al empezar de nuevo no queda ninguna isla");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 600, batch = "circulo30")
    public static void soloUnaEsLaDeVerdad(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 2, "segundo", 7, "ojo", el, otro);
            levantar(c);
            Reina r = reina(c);
            Runnable centro = () -> {
                en(el, c.en("ojo", -2, 0, -1));
                en(otro, c.en("ojo", 2, 0, -1));
            };
            centro.run();
            pasarA(prueba, c, 2, el, otro);
            pasarA(prueba, c, 3, el, otro);
            prueba.assertTrue(r.vestida() && consorte(c) == null, "se lo pone encima");
            java.util.function.Supplier<List<Reina>> falsas = () -> c.enemigos().stream().filter(e -> e instanceof Reina x && x.esCopia() && x.isAlive()).map(e -> (Reina) e).toList();
            for (int i = 0; i < 200 && falsas.get().size() < 2; i++) {
                centro.run();
                mirar(c, el, otro);
            }
            for (int i = 0; i < 100 && (i < 10 || r.surgiendo()); i++) {
                centro.run();
                mirar(c, el, otro);
            }
            List<Reina> dos = falsas.get();
            prueba.assertTrue(dos.size() == 2 && dos.stream().allMatch(f -> f.vestida() && f.fase() == 3 && f.getHealth() == r.getHealth()), "tres, y por fuera iguales: " + dos.stream().map(f -> f.vestida() + " " + f.fase() + " " + f.getHealth() + "/" + r.getHealth()).toList());
            r.factorDano(Movimiento.PESADO, otro);
            mirar(c, el, otro);
            prueba.assertFalse(r.abierto(), "sin señalarla no vale");
            dos.get(0).marcar(el);
            mirar(c, el, otro);
            prueba.assertTrue(falsas.get().size() == 1 && !r.abierto(), "la falsa se deshace al señalarla");
            r.marcar(el);
            r.factorDano(Movimiento.PESADO, el);
            mirar(c, el, otro);
            prueba.assertFalse(r.abierto(), "quien la señala no puede arrancárselo");
            r.factorDano(Movimiento.LIGERO1, otro);
            mirar(c, el, otro);
            prueba.assertFalse(r.abierto(), "ni con un golpe flojo");
            r.factorDano(Movimiento.PESADO, otro);
            mirar(c, el, otro);
            prueba.assertTrue(r.abierto() && falsas.get().isEmpty(), "el otro, con uno fuerte, sí");
            for (int i = 0; i < 500 && falsas.get().size() < 2; i++) {
                centro.run();
                mirar(c, el, otro);
            }
            prueba.assertTrue(!r.abierto() && falsas.get().size() == 2, "y vuelta a empezar");
            // acorralada, espera a los dos
            r.setHealth(1);
            mirar(c, el, otro);
            for (int i = 0; i < 40 && r.accion() != EnemigoAbismo.Accion.RENDIDO; i++) mirar(c, el, otro);
            prueba.assertTrue(r.accion() == EnemigoAbismo.Accion.RENDIDO && falsas.get().isEmpty(), "se rinde, y se quedan solos con ella: " + r.accion());
            c.reiniciarZona();
            prueba.assertTrue(falsas.get().isEmpty() && !r.isAlive(), "y no queda nadie");
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 400, batch = "circulo31")
    public static void aUnoSoloNoLeGuardaElViento(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Progreso p = Progreso.leer(datos(Circulos.BASE + 2, 7));
            p.anotar(java.util.Map.of(), 0, "segundo.huracan");
            Circulo c = circulo(prueba, Circulos.BASE + 2, "segundo", p, todos);
            Automata a = new Automata(c, List.of(el, otro));
            for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals("ojo")); i++) a.tick();
            for (int i = 0; i < 40; i++) c.tick();
            levantar(c);
            c.tick();
            Reina r = reina(c);
            prueba.assertFalse(r.abierto(), "con los dos, guardada");
            todos.remove(otro);
            for (int i = 0; i < 3; i++) c.tick();
            prueba.assertTrue(r.abierto() && consorte(c).abierto(), "si el otro se va, se los puede herir");
            todos.add(otro);
            c.reiniciarZona();
        });
    }

    private static final int LOMO = 11;

    private static List<Garganta> gargantas(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Garganta && e.isAlive()).map(e -> (Garganta) e).toList(); }
    private static Garganta laPrimera(Circulo c) { return gargantas(c).stream().filter(g -> !g.esCopia()).findFirst().orElseThrow(); }
    private static boolean enElCorazon(Circulo c, ServerPlayer j) { return j.position().distanceTo(c.en("corazon", 0, 0, 0)) < 26; }

    /** Deja pasar el tiempo, los dos vivos y en su sitio, hasta que se cumpla algo. */
    private static boolean hasta(Circulo c, int tope, ServerPlayer el, ServerPlayer otro, Runnable sitio, java.util.function.BooleanSupplier que) {
        for (int i = 0; i < tope && !que.getAsBoolean(); i++) {
            enPie(el, otro);
            sitio.run();
            avanzar(c, 1);
        }
        return que.getAsBoolean();
    }

    @GameTest(template = "vacio", batch = "circulo50", timeoutTicks = 600)
    public static void elDeFueraLasClavaYElDeDentroLasCorta(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", LOMO, "lomo", el, otro);
            levantar(c);
            Runnable quietos = () -> {};
            en(el, c.en("lomo", -6, 0, -6));
            en(otro, c.en("lomo", 6, 0, -6));
            prueba.assertTrue(hasta(c, 400, el, otro, quietos, () -> enElCorazon(c, otro)), "se traga a uno");
            prueba.assertFalse(enElCorazon(c, el), "y el otro se queda fuera");
            prueba.assertValueEqual(gargantas(c).size(), 3, "son tres");
            Garganta g = laPrimera(c);
            float vida = g.getHealth();
            boolean pudo = false;
            for (int corte = 0; corte < 3; corte++) {
                prueba.assertTrue(c.faena(Hermano.CAMPANERO) == null, "sin nada atrancado no hay qué cortar");
                // aparta: que muerda el suelo
                prueba.assertTrue(hasta(c, 1500, el, otro, () -> {
                    for (Garganta x : gargantas(c)) if (x.accion() == EnemigoAbismo.Accion.ATAQUE && x.tiempoAccion() > Garganta.MORDISCO - 10) en(el, c.en("lomo", el.getX() > c.en("lomo", 0, 0, 0).x ? -9 : 9, 0, -8));
                }, () -> c.faena(Hermano.CAMPANERO) != null), "una muerde el suelo y dentro se hincha una arteria, la " + corte);
                Garganta clavada = gargantas(c).stream().filter(Garganta::caida).findFirst().orElseThrow();
                prueba.assertFalse(clavada.abierta(), "todavía no está abierta");
                Vec3 p = c.faena(Hermano.CAMPANERO).donde();
                en(otro, p.add(0, 0, -1.5));
                prueba.assertTrue(hasta(c, 200, el, otro, quietos, () -> {
                    if (c.faena(Hermano.CAMPANERO) == null) return true;
                    c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
                    return false;
                }), "a golpes se corta");
                prueba.assertTrue(corte == 2 || clavada.abierta(), "y esa se queda abierta");
                pudo |= clavada.abierta() && herir(clavada, el, 20) > 15;
                if (corte < 2) hasta(c, 200, el, otro, quietos, () -> !clavada.caida());
            }
            prueba.assertTrue(pudo, "abierta duele de verdad");
            prueba.assertTrue(g.getHealth() < vida - g.getMaxHealth() * 0.12F, "cada arteria le quita vida");
            hasta(c, 5, el, otro, quietos, () -> !enElCorazon(c, otro));
            prueba.assertTrue(!enElCorazon(c, otro) && gargantas(c).stream().allMatch(Garganta::abierta), "con las tres cortadas lo echa y se quedan las tres por el suelo");
            prueba.assertTrue(hasta(c, 700, el, otro, () -> {
                if (g.getHealth() < g.getMaxHealth() * 0.75F) g.setHealth(g.getMaxHealth() * 0.8F);
            }, () -> enElCorazon(c, el)), "y después le toca al otro");
            // si cae el de dentro, sale
            Combate.proteger(el, 0);
            el.setHealth(1);
            el.hurt(el.damageSources().generic(), 60);
            prueba.assertTrue(Caidos.caido(el), "cae dentro");
            for (int i = 0; i < 3; i++) c.tick();
            prueba.assertFalse(enElCorazon(c, el), "y lo echa para que lo levanten");
            prueba.assertTrue(el.distanceTo(otro) < 6, "al lado de su hermano: " + el.distanceTo(otro));
            Caidos.ponerEnPie(el);
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && c.faena(Hermano.CAMPANERO) == null && c.faena(Hermano.SEPULTURERO) == null, "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo51", timeoutTicks = 600)
    public static void alQueLlamaSoloLoCallaElHermano(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", LOMO, "lomo", el, otro);
            levantar(c);
            Garganta g = laPrimera(c);
            g.setHealth(1);
            c.tick();
            prueba.assertValueEqual(g.fase(), 2, "cambia de fase");
            Runnable lejos = () -> {
                en(el, c.en("lomo", -9, 0, -10));
                en(otro, c.en("lomo", 9, 0, -10));
            };
            java.util.function.Supplier<Garganta> llama = () -> gargantas(c).stream().filter(x -> x.accion() == EnemigoAbismo.Accion.CONJURAR).findFirst().orElse(null);
            prueba.assertTrue(hasta(c, 600, el, otro, lejos, () -> llama.get() != null), "una abre la boca y llama");
            for (int i = 0; i < 20; i++) avanzar(c, 1);
            Garganta x = llama.get();
            ServerPlayer suyo = (ServerPlayer) x.getTarget(), h = suyo == el ? otro : el;
            herir(x, suyo, 300);
            c.tick();
            prueba.assertTrue(x.ahogo() == 0 && llama.get() == x, "el llamado no puede callarla");
            herir(x, h, 200);
            avanzar(c, 1);
            prueba.assertTrue(gargantas(c).size() == 3 && gargantas(c).stream().allMatch(Garganta::abierta), "su hermano sí, y caen las tres");
            // si no la callan ni aguanta, se lo come
            prueba.assertTrue(hasta(c, 900, el, otro, lejos, () -> llama.get() != null && llama.get() != x), "luego llama otra");
            Garganta y = llama.get();
            ServerPlayer v = (ServerPlayer) y.getTarget();
            prueba.assertTrue(v != suyo, "y al otro hermano");
            for (int i = 0; i < 50; i++) avanzar(c, 1);
            v.setHealth(v.getMaxHealth());
            Combate.proteger(v, 0);
            float antes = v.getHealth();
            en(v, y.position().add(0, 0, -1.5));
            c.tick();
            prueba.assertTrue(v.getHealth() < antes && y.accion() != EnemigoAbismo.Accion.CONJURAR, "si llega a la boca, muerde");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo52", timeoutTicks = 600)
    public static void laQueQuedaSeAtragantaConLoQueComa(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", LOMO, "lomo", el, otro);
            levantar(c);
            Garganta g = laPrimera(c);
            Runnable lejos = () -> {
                en(el, c.en("lomo", -9, 0, -10));
                en(otro, c.en("lomo", 9, 0, -10));
            };
            for (int fase = 2; fase <= 3; fase++) {
                g.setHealth(1);
                c.tick();
                prueba.assertValueEqual(g.fase(), fase, "cambia de fase");
                hasta(c, 120, el, otro, lejos, () -> g.accion() != EnemigoAbismo.Accion.CAMBIAR);
            }
            avanzar(c, 2);
            prueba.assertTrue(gargantas(c).size() == 1 && g.enorme(), "se come a las otras y crece");
            java.util.function.Supplier<Cebado> cebado = () -> c.enemigos().stream().filter(e -> e instanceof Cebado && e.isAlive()).map(e -> (Cebado) e).findFirst().orElse(null);
            prueba.assertTrue(hasta(c, 400, el, otro, lejos, () -> cebado.get() != null), "sale un Cebado");
            // sano, la alimenta
            g.setHealth(g.getMaxHealth() * 0.3F);
            if (cebado.get().surgiendo()) cebado.get().iniciar(EnemigoAbismo.Accion.NINGUNA);
            float antes = g.getHealth();
            g.iniciar(EnemigoAbismo.Accion.NINGUNA);
            g.morderGrande(el);
            prueba.assertTrue(hasta(c, 120, el, otro, () -> {
                lejos.run();
                if (g.tiempoAccion() > Garganta.GIGANTE - 12) en(el, c.en("lomo", 0, 0, -16));
                if (cebado.get() != null) cebado.get().setPos(c.en("lomo", -9, 0, -10));
            }, () -> cebado.get() == null), "se lo come entero");
            prueba.assertTrue(g.getHealth() > antes && !g.abierta(), "sano, le sienta bien");
            // hinchado, revienta dentro
            prueba.assertTrue(hasta(c, 700, el, otro, lejos, () -> cebado.get() != null), "sale otro");
            Cebado x = cebado.get();
            if (x.surgiendo()) x.iniciar(EnemigoAbismo.Accion.NINGUNA);
            avanzar(c, 1);
            for (int i = 0; i < 40 && !x.hinchado(); i++) {
                herir(x, el, 40);
                c.tick();
            }
            prueba.assertTrue(x.hinchado(), "a golpes se hincha");
            g.iniciar(EnemigoAbismo.Accion.NINGUNA);
            float vida = g.getHealth();
            boolean cayo = hasta(c, 128, el, otro, () -> {
                for (ServerPlayer j : List.of(el, otro)) if (g.getTarget() == j && g.accion() == EnemigoAbismo.Accion.CARGA) en(j, g.tiempoAccion() > Garganta.GIGANTE - 12 ? c.en("lomo", 0, 0, -16) : x.position());
            }, g::abierta);
            prueba.assertTrue(cayo && g.getHealth() < vida && !x.isAlive(), "a punto de reventar, se atraganta: " + g.accion() + " " + g.getHealth() + " de " + vida);
            g.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(g.accion() == EnemigoAbismo.Accion.RENDIDO && c.enemigos().size() == 1, "se rinde, y ya no hay nadie más");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo53", timeoutTicks = 400)
    public static void siUnoSeVaDeLaBestiaSeSigue(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Progreso p = Progreso.leer(datos(Circulos.BASE + 3, LOMO));
            p.anotar(java.util.Map.of(), 0, "tercero.gargantas");
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", p, todos);
            Automata a = new Automata(c, List.of(el, otro));
            for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals("lomo")); i++) a.tick();
            for (int i = 0; i < 40; i++) c.tick();
            levantar(c);
            Runnable quietos = () -> {};
            prueba.assertTrue(hasta(c, 500, el, otro, quietos, () -> enElCorazon(c, otro)), "se traga a uno");
            // se va el de fuera: el de dentro tiene que salir
            todos.remove(el);
            for (int i = 0; i < 4; i++) c.tick();
            prueba.assertFalse(enElCorazon(c, otro), "sale, que dentro no podría hacer nada");
            prueba.assertTrue(gargantas(c).stream().allMatch(Garganta::abierta), "y se las puede herir");
            Garganta g = laPrimera(c);
            float vida = g.getHealth();
            herir(gargantas(c).get(2), otro, 30);
            prueba.assertTrue(g.getHealth() < vida - 20, "a cualquiera de las tres");
            todos.add(el);
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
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
    @BeforeBatch(batch = "circulo12") public static void antes12(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo12") public static void tras12(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo13") public static void antes13(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo13") public static void tras13(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo14") public static void antes14(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo14") public static void tras14(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo15") public static void antes15(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo15") public static void tras15(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo23") public static void antes23(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo23") public static void tras23(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo24") public static void antes24(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo24") public static void tras24(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo25") public static void antes25(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo25") public static void tras25(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo4") public static void antes4(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo4") public static void tras4(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo26") public static void antes26(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo26") public static void tras26(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo27") public static void antes27(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo27") public static void tras27(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo28") public static void antes28(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo28") public static void tras28(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo29") public static void antes29(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo29") public static void tras29(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo30") public static void antes30(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo30") public static void tras30(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo31") public static void antes31(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo31") public static void tras31(ServerLevel n) { limpiar(n); }

    // --- El tercer círculo -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "circulo40", timeoutTicks = 400)
    public static void elArcoLlegaDespuesQueElFarol(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo antes = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 1)), List.of(el, otro));
            prueba.assertTrue(antes.segundaDe(Hermano.SEPULTURERO) && !antes.segundaDe(Hermano.CAMPANERO), "hasta el árbol, solo el Farol");
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 2)), List.of(el, otro));
            prueba.assertTrue(c.segundaDe(Hermano.SEPULTURERO) && c.segundaDe(Hermano.CAMPANERO), "y después, los dos");
        });
    }

    @GameTest(template = "vacio", batch = "circulo41", timeoutTicks = 400)
    public static void delBarroHondoLoSacaSuHermano(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 0)), List.of(el, otro));
            c.levantarCerca("vado");
            List<ServerPlayer> todos = List.of(el, otro);
            Cienaga b = new Cienaga();
            b.empezar(c, List.of("vado", "0", "20"));
            en(el, c.en("vado", 3, -1, -1));
            en(otro, c.en("vado", 0, 0, -20));
            prueba.assertTrue(prueba.getLevel().getBlockState(el.blockPosition()).is(Registros.CIENAGA.get()), "ahí hay barro hondo");
            for (int i = 0; i < Cienaga.AGUANTA - 1; i++) b.tick(c, todos);
            prueba.assertFalse(b.preso(Hermano.SEPULTURERO), "un rato se aguanta");
            b.tick(c, todos);
            prueba.assertTrue(b.preso(Hermano.SEPULTURERO) && !b.preso(Hermano.CAMPANERO), "y luego se hunde solo él");
            for (int i = 0; i < 3; i++) c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            prueba.assertFalse(b.preso(Hermano.SEPULTURERO), "su hermano lo saca");
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "y no queda nada por hacer");
            // los dos a la vez: cada uno sale a pulso
            en(otro, c.en("vado", 3, -1, -2));
            for (int i = 0; i < 400 && !(b.preso(Hermano.SEPULTURERO) && b.preso(Hermano.CAMPANERO)); i++) b.tick(c, todos);
            prueba.assertTrue(b.preso(Hermano.SEPULTURERO) && b.preso(Hermano.CAMPANERO), "clavados los dos");
            for (int i = 0; i < 12; i++) c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            prueba.assertTrue(!b.preso(Hermano.SEPULTURERO) && b.preso(Hermano.CAMPANERO) && c.faena(Hermano.CAMPANERO) != null, "uno sale y el otro sigue teniendo su salida");
            b.acabar(c);
            prueba.assertTrue(c.faena(Hermano.CAMPANERO) == null && !otro.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "al acabar no queda nada puesto");
        });
    }

    @GameTest(template = "vacio", batch = "circulo42", timeoutTicks = 400)
    public static void laCuchillaSoloHiereEnLaRaya(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 4)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Cuchilla k = new Cuchilla();
            k.empezar(c, List.of("platos", "0", "29"));
            en(el, c.en("platos", 0, 0, 0));
            en(otro, c.en("platos", 0, 0, 4));
            float a = el.getHealth(), b = otro.getHealth();
            for (int i = 0; i < Cuchilla.CADA + Cuchilla.AVISO; i++) prueba.assertFalse(k.tick(c, todos), "sin llegar no acaba");
            prueba.assertTrue(el.getHealth() < a, "cae por donde iba uno");
            prueba.assertValueEqual(otro.getHealth(), b, "y al de al lado no lo toca");
            for (ServerPlayer j : todos) en(j, k.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(k.tick(c, todos), "al otro lado, pasado");
            k.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo43", timeoutTicks = 400)
    public static void laDentaduraSeAguantaPorTurnos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 6)), List.of(el, otro));
            c.levantarCerca("boca");
            c.levantarCerca("muelas");
            List<ServerPlayer> todos = List.of(el, otro);
            Puntal p = new Puntal();
            p.empezar(c, List.of("bocado", "boca", "0", "17", "muelas", "0", "-9"));
            Vec3 aqui = c.en("boca", 0, 0, 17), alli = c.en("muelas", 0, 0, -9);
            en(el, aqui);
            en(otro, aqui);
            for (int i = 0; i < 20; i++) p.tick(c, todos);
            prueba.assertFalse(c.abierta("bocado"), "sola no se abre");
            for (int i = 0; i < 4; i++) c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            p.tick(c, todos);
            prueba.assertTrue(c.abierta("bocado"), "a tirones, sí");
            Vec3 medio = aqui.add(alli).scale(0.5);
            en(otro, medio);
            for (int i = 0; i < 120; i++) p.tick(c, todos);
            prueba.assertTrue(c.abierta("bocado"), "con alguien debajo no se cierra");
            en(otro, alli);
            for (int i = 0; i < 3; i++) p.tick(c, todos);
            prueba.assertFalse(c.abierta("bocado"), "al pasar, se cierra");
            prueba.assertTrue(c.faena(Hermano.CAMPANERO).donde().distanceTo(alli) < 1, "y el que ha pasado la aguanta desde allí");
            for (int i = 0; i < 4; i++) c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            prueba.assertFalse(p.tick(c, todos), "falta uno");
            prueba.assertTrue(c.abierta("bocado"), "abierta para él");
            en(el, alli);
            prueba.assertTrue(p.tick(c, todos) && c.abierta("bocado"), "los dos al otro lado, queda abierta");
            p.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "y no queda nada por hacer");
        });
    }

    @GameTest(template = "vacio", batch = "circulo44", timeoutTicks = 400)
    public static void elNervioParaLaRiada(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 7)), List.of(el, otro));
            c.levantarCerca("esofago_uno");
            List<ServerPlayer> todos = List.of(el, otro);
            Saliva r = new Saliva();
            r.empezar(c, List.of("esofago_uno", "cardias", "0", "-8", "esofago_uno", "7", "8", "esofago_dos", "-7", "6"));
            Vec3 aqui = c.en("esofago_uno", 0, 0, -10), lejos = c.en("esofago_uno", 7, 0, 8);
            en(el, lejos);
            en(otro, aqui);
            float sano = otro.getHealth();
            BlockPos fila = BlockPos.containing(aqui);
            for (int i = 0; i < Saliva.SALE; i++) r.tick(c, List.of(el));
            prueba.assertValueEqual(otro.getHealth(), sano, "hay tiempo antes de que llegue");
            int i = 0;
            while (!prueba.getLevel().getBlockState(fila).is(Registros.SALIVA.get()) && i++ < 200) r.tick(c, List.of(el));
            prueba.assertTrue(i > 20 && i < 200, "baja fila a fila: " + i);
            int antes = r.frente();
            for (int k = 0; k < Saliva.GOLPES; k++) c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            prueba.assertTrue(r.parada(), "a golpes se cierra la garganta");
            for (int k = 0; k < Saliva.PARA - 1; k++) r.tick(c, List.of(el));
            prueba.assertTrue(r.frente() == antes && r.parada(), "y se queda quieta");
            for (int k = 0; k < Saliva.RITMO * (Saliva.FILAS + 2) + 2; k++) r.tick(c, List.of(el));
            prueba.assertTrue(prueba.getLevel().getBlockState(fila).isAir(), "luego pasa de largo");
            prueba.assertFalse(prueba.getLevel().getBlockState(BlockPos.containing(c.en("esofago_uno", 0, 0, r.frente() - 850))).isAir(), "y sigue bajando");
            for (int k = 0; k < 2000 && r.frente() > 830; k++) r.tick(c, List.of(el));
            prueba.assertTrue(r.frente() < 830, "abajo del todo se vacía y vuelve a empezar");
            for (ServerPlayer j : todos) en(j, r.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(r.tick(c, List.of(el)), "con los dos abajo, se acaba");
            r.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null, "sin nervios pendientes");
        });
    }

    @GameTest(template = "vacio", batch = "circulo45", timeoutTicks = 400)
    public static void laMareaNoLlegaALosTejados(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 3, "tercero", Progreso.leer(datos(Circulos.BASE + 3, 8)), List.of(el, otro));
            c.levantarCerca("pueblo");
            List<ServerPlayer> todos = List.of(el, otro);
            Marea m = new Marea();
            m.empezar(c, List.of("pueblo", "0", "28"));
            BlockPos abajo = BlockPos.containing(c.en("pueblo", 1, 0, 3)), arriba = BlockPos.containing(c.en("pueblo", 0, 1, -19));
            prueba.assertTrue(prueba.getLevel().getBlockState(abajo).isAir() && prueba.getLevel().getBlockState(arriba).isAir() && !prueba.getLevel().getBlockState(arriba.below()).isAir(), "suelo y tejado");
            en(el, Vec3.atBottomCenterOf(abajo));
            en(otro, Vec3.atBottomCenterOf(arriba));
            for (int i = 0; i < Marea.CALMA + Marea.AVISO; i++) m.tick(c, todos);
            prueba.assertFalse(m.subida(), "avisa antes");
            for (int i = 0; i < Marea.SUBE + 1; i++) m.tick(c, todos);
            prueba.assertTrue(prueba.getLevel().getBlockState(abajo).is(Registros.ACIDO.get()), "cubre el suelo");
            prueba.assertTrue(prueba.getLevel().getBlockState(arriba).isAir(), "y el tejado no");
            for (int i = 0; i < Marea.ALTA + Marea.BAJA; i++) m.tick(c, todos);
            prueba.assertTrue(!m.subida() && prueba.getLevel().getBlockState(abajo).isAir(), "se retira entera");
            for (int i = 0; i < Marea.CALMA + Marea.AVISO + Marea.SUBE; i++) m.tick(c, todos);
            m.acabar(c);
            prueba.assertTrue(!m.subida() && prueba.getLevel().getBlockState(abajo).isAir(), "y al cortarse no queda nada");
            for (ServerPlayer j : todos) en(j, m.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(m.tick(c, todos), "con los dos al otro lado, se acaba");
        });
    }

    @GameTest(template = "vacio", batch = "circulo46", timeoutTicks = 400)
    public static void laCarneCaeYSeRecogeAlAcabar(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", 2, "seberia", el, otro);
            Cebo r = new Cebo();
            r.empezar(c, List.of("60"));
            for (int i = 0; i < Cebo.PRIMERA + 300; i++) r.tick(c, List.of(el, otro));
            prueba.assertTrue(r.cuantos() > 0 && r.cuantos() <= 3, "hay carne, y nunca demasiada: " + r.cuantos());
            r.acabar(c);
            prueba.assertValueEqual(r.cuantos(), 0, "y al acabar no queda");
        });
    }

    @GameTest(template = "vacio", batch = "circulo47", timeoutTicks = 400)
    public static void laCuchillaTambienParteALosEnemigos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", 4, "platos", el, otro);
            Cuchilla r = new Cuchilla();
            r.empezar(c, List.of());
            for (int i = 0; i < Cuchilla.CADA * 2; i++) prueba.assertFalse(r.tick(c, List.of(el, otro)), "en una pelea no acaba sola");
            r.acabar(c);
            EnemigoAbismo e = c.enemigos().get(0), lejos = c.enemigos().get(1);
            for (EnemigoAbismo x : List.of(e, lejos)) x.iniciar(EnemigoAbismo.Accion.NINGUNA);
            e.moveTo(c.en("platos", 0, 0, 5));
            lejos.moveTo(c.en("platos", 0, 0, -10));
            float vida = e.getHealth(), suya = lejos.getHealth();
            r.golpear(c, List.of(el, otro), 5);
            prueba.assertTrue(e.getHealth() < vida && lejos.getHealth() == suya, "solo a los que pilla debajo");
        });
    }

    /** Dónde hay campanas de plata puestas por la pelea. */
    private static List<Vec3> campanas(Circulo c, Vec3 cerca) {
        return c.mundo().getEntitiesOfClass(Display.BlockDisplay.class, new AABB(cerca, cerca).inflate(40), d -> d.saveWithoutId(new CompoundTag()).toString().contains("campana_plata")).stream().map(d -> d.position()).toList();
    }

    @GameTest(template = "vacio", batch = "circulo48", timeoutTicks = 400)
    public static void laCampanaValeParaTodosYElPlatoSeDestapaEntreDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", 4, "fuente", el, otro);
            Maestresala m = (Maestresala) c.enemigos().get(0);
            levantar(c);
            Vec3 o = c.en("fuente", 0, 0, 0);
            Vec3 frente = Vec3.directionFromRotation(0, m.yBodyRot).scale(3);
            en(el, m.position().add(frente));
            en(otro, m.position().subtract(frente));
            prueba.assertTrue(m.cubierto(el) && !m.cubierto(otro), "la bandeja solo tapa de frente");
            prueba.assertTrue(herir(m, el, 20) * 3 < herir(m, otro, 20), "y se nota");
            Runnable lejos = () -> {
                enPie(el, otro);
                for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e != m) e.discard();
                en(el, o.add(6, 0, 0));
                en(otro, o.add(-6, 0, 0));
            };
            // se la llevan hasta él, que aquí no se mueve: con su embestida podría apartarse justo a tiempo
            Vec3 sitio = m.position();
            for (int i = 0; i < 700 && m.accion() != EnemigoAbismo.Accion.ATURDIDO; i++) {
                enPie(el, otro);
                m.moveTo(sitio);
                en(el, sitio.add(1, 0, 0));
                en(otro, sitio.add(-1, 0, 0));
                avanzar(c, 1);
            }
            prueba.assertTrue(m.accion() == EnemigoAbismo.Accion.ATURDIDO, "si le cae a él, queda vendido");
            prueba.assertTrue(!m.cubierto(el) && campanas(c, o).isEmpty(), "sin bandeja, y la campana rota");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && !Rastrero.sujeto(el) && !Rastrero.sujeto(otro); i++) {
                    lejos.run();
                    m.moveTo(o);
                    avanzar(c, 1);
                }
                ServerPlayer preso = Rastrero.sujeto(el) ? el : otro, libre = preso == el ? otro : el;
                prueba.assertTrue(Rastrero.sujeto(preso), "si le cae a un hermano, lo encierra");
                prueba.assertTrue(c.faena(Hermano.de(libre)) != null && c.faena(Hermano.de(preso)) != null, "y los dos pueden hacer algo");
                int tarda = 0;
                for (; tarda < 260 && Rastrero.sujeto(preso); tarda++) {
                    enPie(libre);
                    m.moveTo(o);
                    if (vez == 0) c.faena(Hermano.de(libre)).alPulsar().accept(libre);
                    avanzar(c, 1);
                }
                prueba.assertTrue(!Rastrero.sujeto(preso) && preso.isAlive() && !Caidos.caido(preso), "sale vivo");
                prueba.assertTrue(vez == 0 ? tarda < 60 : tarda > 150, "antes si lo sacan: " + tarda);
                prueba.assertTrue(c.faena(Hermano.de(libre)) == null && campanas(c, o).isEmpty(), "y no queda nada puesto");
            }
            lejos.run();
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            c.tick();
            prueba.assertValueEqual(m.fase(), 2, "cambia de fase");
            boolean bien = false, mal = false;
            for (int vez = 0; vez < 12 && !(bien && mal); vez++) {
                for (int i = 0; i < 2500 && campanas(c, o).size() < 3; i++) {
                    lejos.run();
                    avanzar(c, 1);
                }
                List<Vec3> tres = campanas(c, o);
                prueba.assertTrue(tres.size() == 3 && m.oculto() && !m.libre(), "se esconde bajo una de tres");
                prueba.assertTrue(herir(m, el, 20) == 0, "y ahí no se le puede herir");
                en(el, tres.get(vez % 3));
                en(otro, o);
                for (int i = 0; i < 40; i++) {
                    enPie(el, otro);
                    avanzar(c, 1);
                }
                prueba.assertTrue(m.oculto(), "uno solo no la levanta");
                Vec3 esta = campanas(c, o).get(vez % 3);
                en(el, esta);
                en(otro, esta);
                for (int i = 0; i < 40 && m.oculto(); i++) c.tick();
                prueba.assertTrue(!m.oculto() && campanas(c, o).isEmpty(), "entre los dos sí, y se recogen todas");
                if (m.accion() == EnemigoAbismo.Accion.ATURDIDO) bien = true;
                else {
                    mal = true;
                    prueba.assertTrue(c.enemigos().size() > 1, "de las otras salen enemigos");
                }
            }
            prueba.assertTrue(bien && mal, "unas veces aciertan y otras no: " + bien + ", " + mal);
            for (int i = 0; i < 2500 && campanas(c, o).size() < 3; i++) {
                lejos.run();
                avanzar(c, 1);
            }
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && campanas(c, o).isEmpty() && c.faena(Hermano.SEPULTURERO) == null, "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo49", timeoutTicks = 400)
    public static void lasDosPuntasSeSacanTirandoALaVez(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 3, "tercero", 9, "nido", el, otro);
            for (int i = 0; i < 60 && c.enemigos().size() < 2; i++) c.tick();
            List<Tenia> dos = c.enemigos().stream().map(e -> (Tenia) e).toList();
            levantar(c);
            Tenia t = dos.stream().filter(x -> !x.esCopia()).findFirst().orElseThrow(), cola = dos.stream().filter(Tenia::esCopia).findFirst().orElseThrow();
            float antes = t.getHealth(), dura = herir(cola, el, 20);
            prueba.assertTrue(dura > 0 && Math.abs(antes - t.getHealth() - dura) < 0.01, "la vida es una sola");
            Runnable encima = () -> {
                enPie(el, otro);
                en(el, t.position().add(2, 0, 0));
                en(otro, cola.position().add(2, 0, 0));
            };
            t.perderAguante(999, true);
            prueba.assertTrue(t.floja() && !t.fuera(), "cansada, se queda floja");
            for (int i = 0; i < 260; i++) {
                encima.run();
                avanzar(c, 1);
            }
            prueba.assertTrue(t.floja() && c.faena(Hermano.SEPULTURERO) == null, "con alguien encima no se recoge");
            for (int i = 0; i < 300 && (cola.oculto() || !cola.libre()); i++) {
                encima.run();
                avanzar(c, 1);
            }
            cola.perderAguante(999, true);
            encima.run();
            avanzar(c, 1);
            prueba.assertTrue(cola.floja() && c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null, "con las dos flojas, cada uno tira de una");
            for (int i = 0; i < 20 && c.faena(Hermano.de(el)) != null; i++) {
                c.faena(Hermano.de(el)).alPulsar().accept(el);
                avanzar(c, 1);
            }
            prueba.assertFalse(t.fuera(), "tirando uno solo no sale");
            for (int i = 0; i < 20 && c.faena(Hermano.de(otro)) != null; i++) {
                c.faena(Hermano.de(otro)).alPulsar().accept(otro);
                avanzar(c, 1);
            }
            prueba.assertTrue(t.fuera() && cola.fuera() && c.faena(Hermano.SEPULTURERO) == null, "tirando los dos, sale entera");
            prueba.assertTrue(herir(cola, el, 20) > dura * 2, "y duele mucho más");
            for (int i = 0; i < 200 && (t.fuera() || cola.fuera()); i++) {
                encima.run();
                avanzar(c, 1);
            }
            prueba.assertTrue(!t.fuera() && !cola.fuera(), "al rato vuelve a su agujero");
            t.iniciar(EnemigoAbismo.Accion.NINGUNA);
            t.perderAguante(999, true);
            for (int i = 0; i < 230 && t.floja(); i++) {
                enPie(el, otro);
                en(el, t.position().add(9, 0, 0));
                en(otro, t.position().add(9, 0, 0));
                avanzar(c, 1);
            }
            prueba.assertFalse(t.floja(), "sin nadie encima, se recoge sola");
            t.iniciar(EnemigoAbismo.Accion.NINGUNA);
            t.setHealth(1);
            c.tick();
            prueba.assertValueEqual(t.fase(), 2, "cambia de fase");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 2500 && t.trago() == null; i++) {
                    enPie(el, otro);
                    for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (!(e instanceof Tenia)) e.discard();
                    if (t.accion() == EnemigoAbismo.Accion.TAMBALEO || t.floja()) t.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    if (!t.oculto()) {
                        en(el, t.position().add(2.5, 0, 0));
                        en(otro, t.position().add(2.5, 0, 0));
                    }
                    avanzar(c, 1);
                }
                ServerPlayer dentro = t.trago(), h = dentro == el ? otro : el;
                prueba.assertTrue(dentro != null && Rastrero.sujeto(dentro), "se traga a uno");
                int tarda = 0;
                for (; tarda < 260 && t.trago() != null; tarda++) {
                    enPie(h);
                    if (vez == 0 && c.faena(Hermano.de(h)) != null) {
                        en(h, c.faena(Hermano.de(h)).donde().add(2, 0, 0));
                        c.faena(Hermano.de(h)).alPulsar().accept(h);
                    }
                    avanzar(c, 1);
                }
                prueba.assertTrue(t.trago() == null && !Rastrero.sujeto(dentro) && dentro.isAlive() && !Caidos.caido(dentro), "sale vivo");
                prueba.assertFalse(dentro.isInvisible() || dentro.hasEffect(MobEffects.BLINDNESS), "y se le vuelve a ver");
                prueba.assertTrue(vez == 0 ? tarda < 130 && t.floja() : tarda > 150, "antes si lo sacan por la otra punta: " + tarda);
                prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "sin tareas pendientes");
            }
            t.iniciar(EnemigoAbismo.Accion.NINGUNA);
            t.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(t.accion() == EnemigoAbismo.Accion.RENDIDO && cola.accion() == EnemigoAbismo.Accion.RENDIDO, "se rinden a la vez");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && cola.isRemoved() && !c.peleando(), "al reiniciar no queda nada");
        });
    }
    @BeforeBatch(batch = "circulo50") public static void previo50(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo50") public static void posterior50(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo51") public static void previo51(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo51") public static void posterior51(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo52") public static void previo52(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo52") public static void posterior52(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo53") public static void previo53(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo53") public static void posterior53(ServerLevel n) { limpiar(n); }

    // --- El cuarto círculo -----------------------------------------------------------------------------

    private static BlockPos lugar(Circulo c, String sala, int x, int alto, int z) { return BlockPos.containing(c.en(sala, x, alto, z)); }

    @GameTest(template = "vacio", batch = "circulo60", timeoutTicks = 1200)
    public static void laSegadoraTiraDeUnaPalancaLejana(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        Progreso p = Progreso.leer(datos(Circulos.BASE + 4, 4));
        Circulo[] c = new Circulo[1];
        BlockPos sitio = prueba.absolutePos(new BlockPos(2, 2, 12)), lejos = prueba.absolutePos(new BlockPos(2, 2, 40));
        // la prueba puede caer al borde de lo cargado: que lo que cruza la Segadora esté en marcha
        var trozos = net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(el.blockPosition()), new net.minecraft.world.level.ChunkPos(sitio)).toList();
        for (var t : trozos) prueba.getLevel().setChunkForced(t.x, t.z, true);
        prueba.startSequence().thenIdle(LISTO).thenWaitUntil(() -> {
            for (BlockPos q : List.of(el.blockPosition(), sitio)) prueba.assertTrue(prueba.getLevel().isPositionEntityTicking(q), "aún no");
        }).thenExecute(() -> {
            for (BlockPos q : List.of(sitio, lejos)) prueba.getLevel().setBlockAndUpdate(q, Registros.PALANCA.get().defaultBlockState());
            c[0] = new Circulo(prueba.getLevel(), new BlockPos(24_000, 0, 0), p, () -> List.of(el, otro), Circulos.obra("cuarto"));
            Partida.usar(null);
            Combate.tirar(otro, sitio);
            prueba.assertTrue(Combate.movimiento(otro) != Movimiento.LANZAR, "el Badajo no tira de nada");
            Combate.tirar(el, lejos);
            prueba.assertTrue(Combate.movimiento(el) != Movimiento.LANZAR, "tan lejos no llega");
            Combate.tirar(el, sitio);
            prueba.assertTrue(Combate.movimiento(el) == Movimiento.LANZAR, "lanza la Segadora");
        }).thenIdle(60).thenExecute(() -> {
            prueba.assertFalse(Combate.sinArma(el), "y ha vuelto a la mano");
            // en su círculo, tirar abre lo que toca, y solo a quien le toca
            for (ServerPlayer j : List.of(el, otro)) en(j, c[0].puntoDeControl(0));
            c[0].construir();
            c[0].tick();
            c[0].palanca(lugar(c[0], "cargadero", 6, 0, 8).subtract(c[0].origen()));
            c[0].tick();
            prueba.assertTrue(prueba.getLevel().getBlockState(lugar(c[0], "cargadero", 6, 0, 8)).getValue(Palanca.TIRADA), "queda tirada");
            prueba.assertTrue(c[0].abierta("tablero"), "y baja el tablero");
            c[0].reiniciarZona();
            prueba.assertFalse(prueba.getLevel().getBlockState(lugar(c[0], "cargadero", 6, 0, 8)).getValue(Palanca.TIRADA), "al reiniciar vuelve a su sitio");
            for (BlockPos q : List.of(sitio, lejos)) prueba.getLevel().removeBlock(q, false);
            for (var t : trozos) prueba.getLevel().setChunkForced(t.x, t.z, false);
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "circulo61", timeoutTicks = 400)
    public static void lasVagonetasArrollanYLaPalancaLasPara(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 4, "cuarto", Progreso.leer(datos(Circulos.BASE + 4, 3)), List.of(el, otro));
            c.levantarCerca("galeria");
            List<ServerPlayer> todos = List.of(el, otro);
            Acarreo a = new Acarreo();
            a.empezar(c, List.of("galeria", "0", "18"));
            en(el, c.en("galeria", 0, 0, -12));
            en(otro, c.en("galeria", 0, 0, -8));
            float antes = el.getHealth(), suyo = otro.getHealth();
            for (int i = 0; i < Acarreo.AVISO; i++) a.tick(c, todos);
            prueba.assertValueEqual(el.getHealth(), antes, "primero avisa");
            for (int i = 0; i < Acarreo.CADA; i++) a.tick(c, todos);
            prueba.assertTrue(el.getHealth() < antes, "en el carril, arrolla");
            prueba.assertValueEqual(otro.getHealth(), suyo, "entre carriles no hay peligro");
            a.palanca(c, lugar(c, "galeria", 0, 0, 0).subtract(c.origen()));
            enPie(el, otro);
            el.invulnerableTime = 0;
            antes = el.getHealth();
            for (int i = 0; i < Acarreo.PARADAS - 1; i++) a.tick(c, todos);
            prueba.assertTrue(a.paradas() && el.getHealth() == antes, "con la palanca echada se puede cruzar");
            a.tick(c, todos);
            prueba.assertFalse(a.paradas(), "y luego salta sola");
            for (ServerPlayer j : todos) en(j, a.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(a.tick(c, todos), "al otro lado, pasado");
            a.acabar(c);
        });
    }

    /** Hace lo que pide el tren, menos lo que se diga. */
    private static void viajar(Circulo c, Tren t, ServerPlayer el, ServerPlayer otro, boolean tira, boolean empuja) {
        for (ServerPlayer j : List.of(el, otro)) {
            var f = c.faena(Hermano.de(j));
            if (f != null && (empuja || f.boton() != com.nueveabismos.escena.Paso.Boton.GOLPE)) f.alPulsar().accept(j);
        }
        if (tira && t.pide(c) != null) t.palanca(c, t.pide(c));
    }

    @GameTest(template = "vacio", batch = "circulo62", timeoutTicks = 600)
    public static void elTrenRetrocedeSiFallanYNoMata(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 4, "cuarto", Progreso.leer(datos(Circulos.BASE + 4, 5)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Tren t = new Tren();
            t.empezar(c, List.of("apeadero", "fondo", "0", "-16"));
            t.tick(c, todos);
            prueba.assertTrue(el.isPassenger() && otro.isPassenger() && el.getVehicle() != otro.getVehicle(), "cada uno en la suya");
            el.stopRiding();
            prueba.assertTrue(el.isPassenger(), "en marcha no se baja nadie");
            // sin agacharse, duele
            enPie(el, otro);
            float sano = el.getHealth();
            int i = 0;
            while (t.superadas() == 0 && i++ < 600) t.tick(c, todos);
            prueba.assertTrue(el.getHealth() < sano, "la viga da");
            // sin palanca, vía muerta: chocan, reculan y otra vez, sin caer nunca
            for (int vez = 0; vez < 6; vez++) {
                for (i = 0; !t.retrocede() && i < 900; i++) t.tick(c, todos);
                prueba.assertTrue(t.retrocede() && t.superadas() == 1, "se choca y no se pasa");
                for (i = 0; t.retrocede() && i < 900; i++) t.tick(c, todos);
                prueba.assertFalse(t.retrocede(), "y se vuelve a intentar");
            }
            prueba.assertTrue(el.getHealth() >= 3.9F && otro.getHealth() >= 3.9F, "por mucho que fallen: " + el.getHealth());
            for (i = 0; t.superadas() < 3 && i < 2000; i++) { viajar(c, t, el, otro, true, false); t.tick(c, todos); }
            prueba.assertValueEqual(t.superadas(), 3, "con la palanca, se sigue");
            for (i = 0; !t.retrocede() && i < 900; i++) { viajar(c, t, el, otro, true, false); t.tick(c, todos); }
            prueba.assertTrue(t.retrocede() && t.superadas() == 3, "sin empujar, la reja no cede");
            // uno se va y vuelve: tiene su vagoneta
            var suya = otro.getVehicle();
            suya.discard();
            t.tick(c, todos);
            prueba.assertTrue(otro.isPassenger() && otro.getVehicle() != suya, "si falta su vagoneta, sale otra");
            boolean fin = false;
            enPie(el, otro);
            sano = el.getHealth();
            for (i = 0; !fin && i < 4000; i++) { viajar(c, t, el, otro, true, true); fin = t.tick(c, todos); prueba.assertFalse(c.fuera(el) || c.fuera(otro), "no cuenta como caída"); }
            prueba.assertTrue(fin && !el.isPassenger() && !otro.isPassenger(), "se llega y se bajan");
            prueba.assertTrue(el.position().distanceTo(c.en("fondo", 0, 0, -16)) < 2 && el.getHealth() == sano, "abajo, y sin un rasguño");
            t.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "sin nada pendiente");
        });
    }
    @GameTest(template = "vacio", batch = "circulo63", timeoutTicks = 600)
    public static void elOroLosArrastraJuntosYLasEsclusasVanPorTurnos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 4, "cuarto", Progreso.leer(datos(Circulos.BASE + 4, 7)), List.of(el, otro));
            c.levantarCerca("acueducto");
            List<ServerPlayer> todos = List.of(el, otro);
            Avenida a = new Avenida();
            a.empezar(c, List.of("acueducto", "0", "37"));
            enPie(el, otro);
            en(el, a.meta(c, Hermano.SEPULTURERO));
            en(otro, a.meta(c, Hermano.CAMPANERO));
            a.tick(c, todos);
            prueba.assertTrue(c.faena(Hermano.CAMPANERO) == null && a.pide(c) != null, "primero tira Daniel");
            BlockPos otra = lugar(c, "acueducto", 0, 3, 0).subtract(c.origen());
            a.palanca(c, otra);
            prueba.assertValueEqual(a.abiertas(), 0, "la de más allá todavía no vale");
            a.palanca(c, a.pide(c));
            prueba.assertTrue(a.abiertas() == 1 && c.abierta("esclusa_uno") && !c.abierta("esclusa_dos") && a.pide(c) == null, "se abre la de David, y ahora le toca a él");
            // si se quedan quietos, el oro llega, quema a uno, deja a los dos juntos y no mata por muchas veces que pase
            for (int vez = 0; vez < 8; vez++) {
                int i = 0;
                en(el, c.en("acueducto", 6, 0, -30));
                en(otro, c.en("acueducto", -6, 0, -26));
                while (el.position().distanceTo(c.en("acueducto", 6, 0, -30)) < 1 && i++ < 2000) a.tick(c, todos);
                prueba.assertTrue(i > 60 && i < 2000, "alcanza, y da tiempo: " + i);
                prueba.assertTrue(el.position().distanceTo(c.en("acueducto", 6, 0, -35)) < 1 && otro.position().distanceTo(c.en("acueducto", -6, 0, -35)) < 1, "cada uno al principio de su canal");
                prueba.assertTrue(a.abiertas() == 0 && !c.abierta("esclusa_uno") && a.frente() < -35, "y el tramo empieza de nuevo");
            }
            prueba.assertTrue(el.getHealth() >= 3.9F && el.getHealth() < el.getMaxHealth() && otro.getHealth() == otro.getMaxHealth(), "quema solo al que alcanza: " + el.getHealth());
            // y haciéndolo bien, se llega sin que toque a nadie
            enPie(el, otro);
            boolean fin = false;
            for (int i = 0; i < 1500 && !fin; i++) {
                en(el, a.meta(c, Hermano.SEPULTURERO));
                en(otro, a.meta(c, Hermano.CAMPANERO));
                if (i % 40 == 0 && a.pide(c) != null) a.palanca(c, a.pide(c));
                var f = c.faena(Hermano.CAMPANERO);
                if (i % 10 == 0 && f != null && f.alcanza(otro)) f.alPulsar().accept(otro);
                fin = a.tick(c, todos);
            }
            prueba.assertTrue(fin && el.getHealth() == el.getMaxHealth(), "se cruza");
            a.acabar(c);
            for (int z = -32; z <= 32; z++) prueba.assertFalse(prueba.getLevel().getBlockState(lugar(c, "acueducto", 6, 0, z)).is(Registros.COLADA.get()), "no queda oro en el canal");
            prueba.assertTrue(c.faena(Hermano.CAMPANERO) == null, "ni nada pendiente");
        });
    }

    @GameTest(template = "vacio", batch = "circulo64", timeoutTicks = 400)
    public static void enCadaGolpeUnaPrensaSeQuedaArriba(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 4, "cuarto", Progreso.leer(datos(Circulos.BASE + 4, 8)), List.of(el, otro));
            c.levantarCerca("prensas");
            List<ServerPlayer> todos = List.of(el, otro);
            Prensas a = new Prensas();
            a.empezar(c, List.of("prensas", "0", "17"));
            java.util.Set<Integer> libres = new java.util.HashSet<>();
            for (int golpe = 0; golpe < 6; golpe++) {
                while (a.abajo(0)) a.tick(c, todos);
                enPie(el, otro);
                el.invulnerableTime = otro.invulnerableTime = 0;
                float sano = el.getHealth();
                // justo antes de caer ya se sabe cuál no baja
                int i = 0;
                en(el, c.en("prensas", 0, 0, -5));
                en(otro, c.en("prensas", 0, 0, -5));
                while (!a.abajo(0) && i++ < 200) {
                    int libre = a.libre(0);
                    en(el, c.en("prensas", (libre - 1) * 8, 0, -10));
                    en(otro, c.en("prensas", ((libre + 1) % 3 - 1) * 8, 0, -10));
                    a.tick(c, todos);
                }
                libres.add(a.libre(0));
                prueba.assertTrue(el.getHealth() == sano, "debajo de la que se queda no pasa nada");
                prueba.assertTrue(otro.getHealth() < sano, "debajo de las otras, sí");
            }
            prueba.assertValueEqual(libres.size(), 3, "y va cambiando");
            enPie(el, otro);
            for (ServerPlayer j : todos) en(j, c.en("prensas", 0, 0, -5));
            otro.invulnerableTime = 0;
            for (int i = 0; i < Prensas.CADA * 2; i++) a.tick(c, todos);
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "entre fila y fila se está a salvo");
            for (ServerPlayer j : todos) en(j, a.meta(c, Hermano.SEPULTURERO));
            prueba.assertTrue(a.tick(c, todos), "al otro lado, pasado");
            a.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo65", timeoutTicks = 400)
    public static void elLoteEsDeQuienJuntaMasGente(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "cuarto", 1, "subasta", el, otro);
            Puja r = new Puja();
            r.empezar(c, List.of("300"));
            Acunado a = (Acunado) c.enemigos().stream().filter(e -> e instanceof Acunado).findFirst().orElseThrow();
            // aquí nadie les hace pasar el tiempo: ya han salido de la tierra
            c.enemigos().forEach(e -> e.iniciar(EnemigoAbismo.Accion.NINGUNA));
            // la primera, para los hermanos
            for (int i = 0; i <= Puja.PRIMERA && r.sitio() == null; i++) r.tick(c, List.of(el, otro));
            prueba.assertTrue(r.sitio() != null, "sale un lote");
            prueba.assertTrue(c.enemigos().stream().anyMatch(e -> e instanceof Acunado x && x.pujando()), "y van a por él");
            en(el, r.sitio());
            en(otro, r.sitio());
            for (int i = 0; i < Puja.HACE_FALTA / 2 + 1 && r.sitio() != null; i++) r.tick(c, List.of(el, otro));
            prueba.assertTrue(r.sitio() == null, "con los dos encima, es suyo enseguida");
            prueba.assertTrue(c.enemigos().stream().noneMatch(e -> e instanceof Acunado x && x.pujando()), "y dejan de pujar");
            // la segunda, para ellos
            for (int i = 0; i < 700 && r.sitio() == null; i++) r.tick(c, List.of(el, otro));
            Vec3 p = r.sitio();
            en(el, p.add(9, 0, 0));
            en(otro, p.add(9, 0, 0));
            c.enemigos().forEach(e -> e.moveTo(p.add(-9, 0, 0)));
            int antes = a.fortuna();
            for (int i = 0; i < Puja.DURA && r.sitio() != null; i++) {
                a.moveTo(p);
                r.tick(c, List.of(el, otro));
            }
            prueba.assertTrue(r.sitio() == null && a.fortuna() == antes + 1, "si lo ganan ellos, se enriquecen: " + a.fortuna());
            for (int i = 0; i < 700 && r.sitio() == null; i++) r.tick(c, List.of(el, otro));
            r.acabar(c);
            prueba.assertTrue(r.sitio() == null, "al acabar la pelea se retira");
        });
    }

    // --- Los jefes menores del cuarto ----------------------------------------------------------------

    /** Juega sin fallar la escena que cierra una pelea, y devuelve si ha acabado bien. */
    private static boolean rematarEscena(Circulo c, EnemigoAbismo jefe, ServerPlayer el, ServerPlayer otro) {
        for (int i = 0; i < 300 && !Escenas.activa(); i++) {
            enPie(el, otro);
            en(el, jefe.position().add(1.5, 0, 0));
            en(otro, jefe.position().add(-1.5, 0, 0));
            for (ServerPlayer j : List.of(el, otro)) Escenas.pulsar(j, com.nueveabismos.escena.PaquetesEscena.Pulsa.CITA, com.nueveabismos.escena.Paso.Boton.ACCION, true);
            c.tick();
        }
        if (!Escenas.activa()) return false;
        for (int i = 0; i < 4000 && Escenas.activa(); i++) {
            int n = Escenas.marcha().numero();
            for (ServerPlayer j : List.of(el, otro)) {
                Escenas.latido(j);
                if (!Escenas.activa()) break;
                for (var k : Escenas.marcha().cuadro(Hermano.de(j)).teclas()) if (k.tuyo() && Escenas.activa()) Escenas.pulsar(j, n, k.boton(), k.gesto() == com.nueveabismos.escena.Paso.Gesto.MANTENER || i % 2 == 0);
                if (!Escenas.activa()) break;
            }
            if (Escenas.activa()) Escenas.tick();
        }
        return !Escenas.activa();
    }

    @GameTest(template = "vacio", batch = "circulo66", timeoutTicks = 600)
    public static void leRobaElQueNoVeYLasDeudasSePaganALaVez(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "cuarto", 6, "tasacion", el, otro);
            Tuerto t = (Tuerto) c.enemigos().get(0);
            levantar(c);
            Vec3 o = c.en("tasacion", 0, 0, 0);
            prueba.assertTrue(t.bolsas() == Tuerto.CUANTAS && herir(t, el, 20) < 8, "con bolsas paga por los golpes");
            Vec3 frente = Vec3.directionFromRotation(0, t.yBodyRot), izquierda = Vec3.directionFromRotation(0, t.yBodyRot - 90);
            en(el, t.position().add(izquierda.scale(2.5)));
            en(otro, t.position().add(frente.scale(2.5)));
            prueba.assertTrue(t.parcheIzquierdo() && t.ciegoPara(el) && !t.ciegoPara(otro), "de ese lado no ve");
            en(el, t.position().subtract(izquierda.scale(2.5)));
            prueba.assertFalse(t.ciegoPara(el), "del otro sí");
            boolean[] roba = new boolean[2];
            for (int i = 0; i < 2500 && t.bolsas() > 0; i++) {
                enPie(el, otro);
                int antes = t.bolsas();
                ServerPlayer mira = t.getTarget() == otro ? otro : el, ladron = mira == el ? otro : el;
                en(mira, t.position().add(Vec3.directionFromRotation(0, t.yBodyRot).scale(2.5)));
                en(ladron, t.position().add(Vec3.directionFromRotation(0, t.yBodyRot + (t.parcheIzquierdo() ? -110 : 110)).scale(2.5)));
                var f = c.faena(Hermano.de(ladron));
                if (f != null) f.alPulsar().accept(ladron);
                avanzar(c, 1);
                if (t.bolsas() < antes) roba[ladron == el ? 0 : 1] = true;
            }
            prueba.assertTrue(t.bolsas() == 0 && t.accion() == EnemigoAbismo.Accion.ATURDIDO, "sin bolsas queda vendido: " + t.bolsas() + " " + t.accion());
            prueba.assertTrue(roba[0] && roba[1], "y han robado los dos, por turnos");
            prueba.assertTrue(herir(t, el, 20) >= 19, "y le duele entero");
            for (int i = 0; i < 260 && t.bolsas() == 0; i++) {
                enPie(el, otro);
                avanzar(c, 1);
            }
            prueba.assertValueEqual(t.bolsas(), Tuerto.CUANTAS, "al levantarse saca más");
            t.iniciar(EnemigoAbismo.Accion.NINGUNA);
            t.setHealth(1);
            c.tick();
            prueba.assertValueEqual(t.fase(), 2, "cambia de fase");
            var puestas = new java.util.LinkedHashSet<Vec3>();
            Consumer<Efecto> antes = Efecto.alEnviar;
            Efecto.alEnviar = e -> { if (e.clase() == Efecto.Clase.PLATO) puestas.add(new Vec3(e.x(), e.y(), e.z())); };
            boolean pagada = false, vencida = false, cambio = false, lado = t.parcheIzquierdo();
            try {
                for (int vez = 0; vez < 2; vez++) {
                    puestas.clear();
                    for (int i = 0; i < 2500 && puestas.size() < 4; i++) {
                        enPie(el, otro);
                        en(el, o.add(3, 0, 0));
                        en(otro, o.add(-3, 0, 0));
                        avanzar(c, 1);
                        cambio |= lado != t.parcheIzquierdo();
                    }
                    List<Vec3> l = List.copyOf(puestas);
                    prueba.assertValueEqual(l.size(), 4, "hay cuatro ventanillas");
                    for (int a = 0; a < 4 && vez == 0; a++) for (int b = 0; b < 4; b++) for (int i = 0; a != b && i < 25 && t.accion() != EnemigoAbismo.Accion.ATURDIDO; i++) {
                        enPie(el, otro);
                        en(el, l.get(a));
                        en(otro, l.get(b));
                        c.tick();
                    }
                    if (vez == 0) {
                        pagada = t.accion() == EnemigoAbismo.Accion.ATURDIDO && t.bolsas() == 0;
                        t.iniciar(EnemigoAbismo.Accion.NINGUNA);
                        continue;
                    }
                    enPie(el, otro);
                    en(el, o);
                    en(otro, o);
                    for (int i = 0; i < 360 && !vencida; i++) {
                        for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
                        c.tick();
                        vencida = el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth();
                    }
                }
            } finally {
                Efecto.alEnviar = antes;
            }
            prueba.assertTrue(pagada, "pagando los dos a la vez, se arruina");
            prueba.assertTrue(vencida, "si no pagan, les duele a los dos");
            prueba.assertTrue(cambio, "y se cambia el parche de ojo");
            t.iniciar(EnemigoAbismo.Accion.NINGUNA);
            t.setHealth(1);
            int almas = Almas.de(el);
            prueba.assertTrue(rematarEscena(c, t, el, otro), "la escena se juega entera");
            for (int i = 0; i < 60 && c.peleando(); i++) c.tick();
            prueba.assertTrue(!c.peleando() && t.isRemoved() && Almas.de(el) >= almas + t.almas(), "y la pelea se da por ganada");
            prueba.assertTrue(c.faena(Hermano.CAMPANERO) == null || !c.enemigos().contains(t), "sin nada suyo por medio");
        });
    }

    @GameTest(template = "vacio", batch = "circulo67", timeoutTicks = 600)
    public static void soloDanielLeAbreLaGuardiaYElCableSeTensa(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "cuarto", 9, "pasarela", el, otro);
            Yelmo y = (Yelmo) c.enemigos().get(0);
            levantar(c);
            Vec3 o = c.en("pasarela", 0, 0, 0);
            Runnable delante = () -> {
                enPie(el, otro);
                Vec3 f = Vec3.directionFromRotation(0, y.yBodyRot).scale(2.5);
                en(el, y.position().add(f));
                en(otro, y.position().add(f));
            };
            delante.run();
            prueba.assertTrue(y.cubierto(el) && y.cubierto(otro) && herir(y, el, 20) < 6, "de frente va cubierto");
            for (int i = 0; i < 4; i++) y.factorDano(Movimiento.BADAJO1, otro);
            prueba.assertTrue(!y.abierto() && y.accion() == EnemigoAbismo.Accion.NINGUNA, "los dos primeros de David no hacen nada");
            prueba.assertTrue(y.factorDano(Movimiento.BADAJO3, otro) < 0.1F && y.accion() == EnemigoAbismo.Accion.ATAQUE_DOBLE && !y.abierto(), "el tercero se lo devuelve");
            y.iniciar(EnemigoAbismo.Accion.NINGUNA);
            for (int i = 0; i < Yelmo.FUERTES; i++) y.factorDano(Movimiento.PESADO, el);
            prueba.assertTrue(y.abierto() && !y.cubierto(otro) && herir(y, otro, 20) > 20, "Daniel sí se la abre");
            for (int i = 0; i < Yelmo.DURA_ABIERTO + 20 && y.abierto(); i++) avanzar(c, 1);
            prueba.assertFalse(y.abierto(), "al rato se cubre");
            y.iniciar(EnemigoAbismo.Accion.NINGUNA);
            y.sufrirParry(otro);
            prueba.assertFalse(y.abierto(), "un parry de David no basta");
            y.sufrirParry(el);
            prueba.assertTrue(y.abierto(), "uno de Daniel, sí");
            // el reto: se aparta y queda vendido, sin salirse nunca de la pasarela
            boolean carga = false;
            for (int i = 0; i < 1800 && !(carga && y.abierto() && y.accion() != EnemigoAbismo.Accion.CARGA); i++) {
                enPie(el, otro);
                if (y.accion() != EnemigoAbismo.Accion.CARGA) {
                    if (carga) break;
                    en(el, o.add(6, 0, -12));
                    en(otro, o.add(0, 0, 14));
                } else {
                    // en el último momento: antes, lo sigue con la mirada
                    carga = true;
                    // y su hermano, fuera del camino: también se lo llevaría
                    if (y.tiempoAccion() >= 24) for (ServerPlayer j : List.of(el, otro)) en(j, y.position().add(Vec3.directionFromRotation(0, y.yBodyRot).scale(-4)));
                }
                avanzar(c, 1);
            }
            prueba.assertTrue(carga && y.abierto(), "si embiste y no pilla a nadie, se queda sin guardia: " + carga + " " + y.accion() + " " + y.position().subtract(o));
            prueba.assertTrue(y.isAlive() && Math.abs(y.getZ() - o.z) < 25 && y.getY() > o.y - 1, "y no se cae: " + y.position().subtract(o));
            y.iniciar(EnemigoAbismo.Accion.NINGUNA);
            y.setHealth(1);
            c.tick();
            prueba.assertValueEqual(y.fase(), 2, "cambia de fase");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 2500 && c.faena(Hermano.SEPULTURERO) == null; i++) {
                    enPie(el, otro);
                    en(el, o.add(4, 0, 6));
                    en(otro, o.add(-4, 0, 6));
                    avanzar(c, 1);
                }
                prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null, "corta un cable, y cualquiera puede tirar");
                Vec3 cabo = c.faena(Hermano.SEPULTURERO).donde();
                int tarda = 0;
                for (; tarda < 420 && c.faena(Hermano.SEPULTURERO) != null; tarda++) {
                    enPie(el, otro);
                    y.moveTo(o.add(0, 0, cabo.z > o.z ? -10 : 10));
                    y.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    en(el, cabo);
                    en(otro, cabo.add(0, 0, 1));
                    if (vez == 0) c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
                    c.tick();
                }
                prueba.assertTrue(vez == 0 ? tarda < 100 && y.abierto() : tarda > 300 && !y.abierto(), "si lo tensan, le abre la guardia; si no, se endereza solo: " + tarda + " " + y.abierto());
                prueba.assertTrue(el.isAlive() && !Caidos.caido(el) && c.faena(Hermano.CAMPANERO) == null, "y sin tareas pendientes");
                for (int i = 0; i < Yelmo.DURA_ABIERTO + 30 && y.abierto(); i++) avanzar(c, 1);
            }
            y.iniciar(EnemigoAbismo.Accion.NINGUNA);
            y.setHealth(1);
            prueba.assertTrue(y.getHealth() > y.getMaxHealth() * 0.4F, "se va con casi media vida");
            prueba.assertTrue(rematarEscena(c, y, el, otro), "la escena se juega entera");
            for (int i = 0; i < 60 && c.peleando(); i++) c.tick();
            prueba.assertTrue(!c.peleando() && y.isRemoved(), "y la pelea se da por ganada");
        });
    }

    // --- El jefe del cuarto --------------------------------------------------------------------------

    private static final int TESORO = 11;

    private static Coloso coloso(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Coloso).map(e -> (Coloso) e).findFirst().orElseThrow(); }
    private static List<Acunado> acunados(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Acunado && e.isAlive()).map(e -> (Acunado) e).toList(); }
    private static List<Calderilla> monedas(Circulo c) { return c.mundo().getEntitiesOfClass(Calderilla.class, new AABB(c.en("tesoro", 0, 0, 0), c.en("tesoro", 0, 0, 0)).inflate(40), m -> !m.isRemoved()); }

    private static void aFase(GameTestHelper prueba, Circulo c, Coloso g, int fase, ServerPlayer el, ServerPlayer otro) {
        while (g.fase() < fase) {
            g.iniciar(EnemigoAbismo.Accion.NINGUNA);
            g.setHealth(1);
            c.tick();
            hasta(c, 80, el, otro, () -> {}, () -> g.accion() != EnemigoAbismo.Accion.CAMBIAR);
        }
        prueba.assertValueEqual(g.fase(), fase, "cambia de fase");
    }

    @GameTest(template = "vacio", batch = "circulo70", timeoutTicks = 600)
    public static void unoLeQuitaLaCostraYElOtroCortaElPaso(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "cuarto", TESORO, "tesoro", el, otro);
            levantar(c);
            Coloso g = coloso(c);
            for (String p : new String[] {"techo_uno", "techo_cuatro"}) prueba.assertTrue(c.palancaTirada(p), "sin pesas no hay de qué tirar");
            en(el, g.position().add(0, 0, -4.5));
            en(otro, c.en("tesoro", 0, 0, -16));
            prueba.assertTrue(g.costra() == Coloso.COSTRA_MAXIMA && herir(g, el, 10) < 2, "con toda la costra casi no le duele");
            for (Acunado a : acunados(c)) a.discard();
            for (int i = 0; i < 4; i++) herir(g, el, 20);
            int quedan = g.costra();
            prueba.assertTrue(quedan < Coloso.COSTRA_MAXIMA - 2, "a golpes se le cae: " + quedan);
            c.tick();
            prueba.assertValueEqual(monedas(c).size(), Coloso.COSTRA_MAXIMA - quedan, "y queda por el suelo");
            for (Calderilla m : monedas(c)) prueba.assertTrue(m.position().distanceTo(el.position()) > 4, "lejos de quien pega: " + m.position().distanceTo(el.position()));
            // un Acuñado cargado se las devuelve
            prueba.assertTrue(hasta(c, 400, el, otro, () -> {}, () -> !acunados(c).isEmpty()), "llegan Acuñados");
            levantar(c);
            Acunado a = acunados(c).get(0);
            a.enriquecer(1);
            for (Calderilla m : monedas(c)) m.discard();
            avanzar(c, 1);
            prueba.assertTrue(a.pujando(), "con monedas encima, va hacia él");
            a.setPos(g.position().add(-4.4, 0, 0));
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            c.tick();
            prueba.assertTrue(g.costra() == quedan + 1 && a.fortuna() == 0, "se las entrega: " + g.costra() + " " + a.fortuna());
            prueba.assertTrue(Math.abs(a.getMaxHealth() - 34 * a.dificultad().vida) < 0.1F, "y vuelve a ser como antes: " + a.getMaxHealth());
            // sin nada encima
            for (int i = 0; i < 12 && !g.abierto(); i++) {
                herir(g, el, 24);
                c.tick();
            }
            prueba.assertTrue(g.costra() == 0 && g.abierto() && herir(g, otro, 20) >= 19, "sin costra le duele entero");
            prueba.assertTrue(hasta(c, 400, el, otro, () -> {}, () -> !g.abierto() && g.costra() > 0), "y al rato se la rehace");
            prueba.assertValueEqual(g.costra(), Coloso.COSTRA_MAXIMA, "entera");
            // la ola: a quien salta, no
            for (boolean salta : new boolean[] {false, true}) {
                g.iniciar(EnemigoAbismo.Accion.CARGA);
                enPie(el, otro);
                Combate.proteger(otro, 0);
                float antes = otro.getHealth();
                for (int i = 0; i < 64; i++) {
                    en(otro, g.position().add(0, salta ? 1 : 0, -9));
                    otro.invulnerableTime = 0;
                    g.tick();
                }
                prueba.assertTrue(salta == (otro.getHealth() == antes), "la ola " + (salta ? "se salta" : "da") + ": " + otro.getHealth() + " de " + antes);
            }
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && monedas(c).isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo71", timeoutTicks = 600)
    public static void clavadoNoSeLibraDeLaPesa(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 4, "cuarto", TESORO, "tesoro", el, otro);
            levantar(c);
            Coloso g = coloso(c);
            Runnable lejos = () -> {
                en(el, c.en("tesoro", 0, 0, -16));
                en(otro, c.en("tesoro", 2, 0, -16));
            };
            lejos.run();
            aFase(prueba, c, g, 2, el, otro);
            java.util.function.IntSupplier encima = () -> {
                for (int i = 0; i < 4; i++) if (g.position().distanceTo(c.en("tesoro", i % 2 == 0 ? 8 : -8, 0, i < 2 ? -6 : 9)) < 0.5 && !g.buceando()) return i;
                return -1;
            };
            String[] p = {"techo_uno", "techo_dos", "techo_tres", "techo_cuatro"};
            prueba.assertTrue(hasta(c, 200, el, otro, lejos, () -> encima.getAsInt() >= 0), "bucea hasta ponerse debajo de una");
            for (String x : p) prueba.assertFalse(c.palancaTirada(x), "ya hay de qué tirar");
            for (int i = 0; i < 10; i++) herir(g, el, 40);
            prueba.assertValueEqual(g.costra(), Coloso.COSTRA_MAXIMA, "a golpes ya no se le cae");
            // sin clavarlo, se escapa
            g.iniciar(EnemigoAbismo.Accion.NINGUNA);
            int primera = encima.getAsInt();
            c.palanca(c.palancaDe(p[primera]));
            prueba.assertTrue(g.buceando() && c.palancaTirada(p[primera]), "la ve venir y se hunde");
            en(otro, g.position());
            Combate.proteger(otro, 0);
            for (int i = 0; i < 22; i++) avanzar(c, 1);
            prueba.assertTrue(otro.getHealth() < otro.getMaxHealth() && !Caidos.caido(otro), "y a quien esté debajo le cae");
            prueba.assertTrue(hasta(c, 300, el, otro, lejos, () -> encima.getAsInt() >= 0 && encima.getAsInt() != primera), "sale debajo de otra");
            prueba.assertTrue(hasta(c, 400, el, otro, () -> {
                lejos.run();
                if (g.accion() == EnemigoAbismo.Accion.NINGUNA) g.frenarConCampana(80);
            }, g::clavado), "la campanada lo clava");
            int cual = encima.getAsInt();
            prueba.assertFalse(g.bucear(c.en("tesoro", 0, 0, 0)), "y no se puede hundir");
            float vida = g.getHealth();
            c.palanca(c.palancaDe(p[cual]));
            hasta(c, 40, el, otro, lejos, g::abierto);
            prueba.assertTrue(g.abierto() && g.costra() == 0 && g.getHealth() < vida - g.getMaxHealth() * 0.045F, "le cae encima: " + g.accion() + " " + g.getHealth() + " de " + vida);
            prueba.assertTrue(herir(g, otro, 20) >= 19, "y le duele todo");
            prueba.assertTrue(hasta(c, 400, el, otro, lejos, () -> !c.palancaTirada(p[cual]) && !c.palancaTirada(p[primera])), "las pesas vuelven a subir");
            // a uno solo no se le pide lo de dos
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nadie");
            prueba.assertTrue(c.mundo().getEntitiesOfClass(net.minecraft.world.entity.Display.class, new AABB(c.en("tesoro", 0, 0, 0), c.en("tesoro", 0, 0, 0)).inflate(40), d -> !d.isRemoved()).isEmpty(), "ni pesas");
        });
    }

    @GameTest(template = "vacio", batch = "circulo72", timeoutTicks = 600)
    public static void laOfertaSoloLaVeUnoYNoSirveAceptarla(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Progreso pr = Progreso.leer(datos(Circulos.BASE + 4, TESORO));
            pr.anotar(java.util.Map.of("cuarto.empeno/campanero", "voz"), 0, "cuarto.coloso");
            Circulo c = circulo(prueba, Circulos.BASE + 4, "cuarto", pr, todos);
            Automata au = new Automata(c, List.of(el, otro));
            for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals("tesoro")); i++) au.tick();
            for (int i = 0; i < 40; i++) c.tick();
            levantar(c);
            Coloso g = coloso(c);
            Runnable lejos = () -> {
                en(el, c.en("tesoro", 0, 0, -16));
                en(otro, c.en("tesoro", 2, 0, -16));
                for (Acunado a : acunados(c)) a.discard();
            };
            lejos.run();
            aFase(prueba, c, g, 2, el, otro);
            hasta(c, 80, el, otro, lejos, () -> false);
            hasta(c, 200, el, otro, lejos, () -> !g.buceando());
            aFase(prueba, c, g, 3, el, otro);
            for (String x : new String[] {"techo_uno", "techo_tres"}) prueba.assertTrue(c.palancaTirada(x), "ya no hay pesas");
            Hermano[] h = {Hermano.CAMPANERO, Hermano.SEPULTURERO, Hermano.CAMPANERO};
            String[] que = {"libre", "libre", "voz"};
            for (int vez = 0; vez < 3; vez++) {
                ServerPlayer suyo = h[vez] == Hermano.CAMPANERO ? otro : el, libre = suyo == el ? otro : el;
                Hermano hl = Hermano.de(libre);
                prueba.assertTrue(hasta(c, 1200, el, otro, lejos, g::ofreciendo), "hace una oferta, la " + vez);
                var f = c.faena(h[vez]);
                prueba.assertTrue(f != null && c.faena(hl) == null, "y solo la ve uno");
                prueba.assertTrue(f.texto().toString().contains("coloso." + que[vez]), "le ofrece " + que[vez] + ": " + f.texto());
                prueba.assertTrue(f.alcanza(suyo), "desde donde esté");
                if (vez == 0) {
                    g.setHealth(g.getMaxHealth() * 0.3F);
                    float vida = g.getHealth();
                    f.alPulsar().accept(suyo);
                    prueba.assertTrue(g.getHealth() > vida + g.getMaxHealth() * 0.045F && !g.ofreciendo() && c.faena(h[vez]) == null, "al aceptarla solo se cura él");
                    prueba.assertTrue(pr.es("cuarto.oferta/campanero", "aceptada"), "y queda dicho");
                    vida = g.getHealth();
                    f.alPulsar().accept(suyo);
                    prueba.assertValueEqual(g.getHealth(), vida, "una sola vez");
                } else if (vez == 1) {
                    for (int i = 0; i < 6; i++) herir(g, suyo, 30);
                    avanzar(c, 1);
                    prueba.assertTrue(g.ofreciendo(), "quien la oye no lo hace callar");
                    for (int i = 0; i < 12 && g.ofreciendo(); i++) {
                        prueba.assertTrue(herir(g, libre, 20) >= 19, "al otro no lo ve venir");
                        c.tick();
                    }
                    prueba.assertTrue(g.abierto() && g.costra() == 0 && c.faena(h[vez]) == null, "y retira la mano, sin nada encima");
                } else {
                    for (int i = 0; i < 240 && g.ofreciendo(); i++) {
                        lejos.run();
                        avanzar(c, 1);
                    }
                    prueba.assertTrue(g.accion() == EnemigoAbismo.Accion.ATAQUE_IMPARABLE && c.faena(h[vez]) == null, "si nadie contesta, se enfada: " + g.accion());
                }
            }
            // se va uno
            todos.remove(el);
            for (int i = 0; i < 4; i++) c.tick();
            prueba.assertTrue(g.abierto() && herir(g, otro, 20) >= 19, "si uno se va, el otro puede seguir");
            todos.add(el);
            avanzar(c, 30);
            g.iniciar(EnemigoAbismo.Accion.NINGUNA);
            g.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(g.accion() == EnemigoAbismo.Accion.RENDIDO && c.enemigos().size() == 1 && monedas(c).isEmpty(), "se rinde, y ya no hay nadie más");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @BeforeBatch(batch = "circulo70") public static void previo70(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo70") public static void posterior70(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo71") public static void previo71(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo71") public static void posterior71(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo72") public static void previo72(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo72") public static void posterior72(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo66") public static void previo66(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo66") public static void posterior66(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo67") public static void previo67(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo67") public static void posterior67(ServerLevel n) { limpiar(n); }

    @BeforeBatch(batch = "circulo65b") public static void previo65b(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo65b") public static void posterior65b(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo65") public static void previo65(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo65") public static void posterior65(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo63") public static void previo63(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo63") public static void posterior63(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo64") public static void previo64(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo64") public static void posterior64(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo60") public static void previo60(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo60") public static void posterior60(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo61") public static void previo61(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo61") public static void posterior61(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo62") public static void previo62(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo62") public static void posterior62(ServerLevel n) { limpiar(n); }

    // --- Los jefes menores del quinto ----------------------------------------------------------------

    /** La segunda pelea de una sala: la primera se da por ganada. */
    private static Circulo enSegundaPelea(GameTestHelper prueba, int zona, String sala, Class<? extends EnemigoAbismo> jefe, ServerPlayer el, ServerPlayer otro) {
        Circulo c = enPelea(prueba, 5, "quinto", zona, sala, el, otro);
        List.copyOf(c.enemigos()).forEach(net.minecraft.world.entity.Entity::discard);
        c.reiniciarZona();
        c.darPorGanada(sala);
        Automata a = new Automata(c, List.of(el, otro));
        for (int i = 0; i < 2000 && !(c.peleando() && c.enemigos().stream().anyMatch(jefe::isInstance)); i++) a.tick();
        prueba.assertTrue(c.enemigos().stream().anyMatch(jefe::isInstance), "se llega al jefe de " + sala);
        for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
        avanzar(c, 30);
        return c;
    }

    @GameTest(template = "vacio", batch = "circulo96", timeoutTicks = 600)
    public static void quierenLosMismosGolpesYSueltanAlQueSientan(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enSegundaPelea(prueba, 6, "banco", Viejos.class, el, otro);
            Viejos v = (Viejos) c.enemigos().get(0);
            Vec3 o = c.en("banco", 0, 0, -6);
            Runnable cerca = () -> {
                enPie(el, otro);
                Vec3 f = Vec3.directionFromRotation(0, v.yBodyRot).scale(3);
                en(el, v.position().add(f));
                en(otro, v.position().add(f).add(0.6, 0, 0));
            };
            cerca.run();
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            prueba.assertTrue(herir(v, el, 20) > 19, "al principio lo notan");
            for (int i = 0; i < 2; i++) herir(v, el, 20);
            prueba.assertTrue(v.sobra(el) && !v.sobra(otro) && herir(v, el, 20) < 6 && herir(v, otro, 5) > 4.5F, "con ventaja, a ese ya no; a su hermano, sí");
            for (int i = 0; i < 3; i++) herir(v, el, 20);
            float aguante = v.aguante();
            c.tick();
            prueba.assertTrue(v.accion() == EnemigoAbismo.Accion.CARGA && v.getTarget() == el && v.saldo() == 0, "si se empeña, van a por él: " + v.accion());
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            for (int i = 0; i < 4; i++) {
                herir(v, el, 15);
                herir(v, otro, 15);
            }
            c.tick();
            prueba.assertTrue(v.accion() == EnemigoAbismo.Accion.TAMBALEO && v.aguante() < aguante - 0.3F, "a la par, tablas: " + v.accion() + " " + v.aguante());
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            v.setHealth(1);
            c.tick();
            prueba.assertValueEqual(v.fase(), 2, "cambia de fase");
            // en la segunda sientan a uno: por turnos, y se le saca haciendo callar al que grita
            java.util.Set<ServerPlayer> presos = new java.util.HashSet<>();
            boolean libre = false, castigo = false, alAire = false;
            for (int vez = 0; vez < 3; vez++) {
                for (int i = 0; i < 1500 && v.sentado() == null && !(vez == 2 && v.accion() == EnemigoAbismo.Accion.CONJURAR); i++) {
                    cerca.run();
                    if (v.sePuedeRematar()) v.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    avanzar(c, 1);
                }
                if (vez == 2) {
                    // apartándose, no lo pillan
                    for (int i = 0; i < Viejos.FALLA; i++) {
                        enPie(el, otro);
                        en(el, o.add(12, 0, 0));
                        en(otro, o.add(-12, 0, 0));
                        avanzar(c, 1);
                        prueba.assertTrue(v.sentado() == null, "lejos no llegan");
                    }
                    alAire = v.accion() != EnemigoAbismo.Accion.AGARRAR;
                    break;
                }
                ServerPlayer preso = v.sentado(), suelto = preso == el ? otro : el;
                prueba.assertTrue(preso != null && Rastrero.sujeto(preso), "sientan a uno");
                presos.add(preso);
                int tarda = 0;
                float vida = preso.getHealth();
                for (; tarda < 400 && v.sentado() != null; tarda++) {
                    if (vez == 0) {
                        var f = c.faena(Hermano.de(preso));
                        if (f != null) f.alPulsar().accept(preso);
                        // siempre por el lado del que grita
                        en(suelto, v.position().add(Vec3.directionFromRotation(0, v.yBodyRot - 80 * v.habla()).scale(2.6)));
                        if (tarda % 12 == 0 && v.habla() != 0) herir(v, suelto, 3);
                    } else en(suelto, o.add(10, 0, 0));
                    avanzar(c, 1);
                }
                if (vez == 0) libre = tarda < 120 && preso.getHealth() >= vida;
                else castigo = tarda > 200 && preso.getHealth() < vida;
                prueba.assertTrue(!Rastrero.sujeto(preso) && c.faena(Hermano.de(preso)) == null, "y luego puede andar");
            }
            prueba.assertTrue(presos.size() == 2, "primero a uno y después al otro");
            prueba.assertTrue(libre && castigo && alAire, "se le saca entre los dos, y si no, le duele: " + libre + castigo + alAire);
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            v.setHealth(1);
            int almas = Almas.de(el);
            prueba.assertTrue(rematarEscena(c, v, el, otro), "la escena se juega entera");
            for (int i = 0; i < 60 && c.peleando(); i++) c.tick();
            prueba.assertTrue(!c.peleando() && v.isRemoved() && Almas.de(el) > almas, "y la pelea se da por ganada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo97", timeoutTicks = 600)
    public static void juntosAguantanLaOlaYGananElPulso(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enSegundaPelea(prueba, 11, "fosa", Manojo.class, el, otro);
            Manojo m = (Manojo) c.enemigos().get(0);
            Vec3 o = c.en("fosa", 0, 0, 0);
            Runnable juntos = () -> {
                enPie(el, otro);
                en(el, o.add(0, 0, -10));
                en(otro, o.add(1.5, 0, -10));
            }, separados = () -> {
                enPie(el, otro);
                en(el, o.add(9, 0, -9));
                en(otro, o.add(-9, 0, -12));
            };
            juntos.run();
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            prueba.assertTrue(m.cubierto(el) && herir(m, el, 20) < 7, "entera apenas lo nota");
            // separados se los lleva; juntos, rompe
            boolean duele = false;
            for (int vez = 0; vez < 2; vez++) {
                Runnable sitio = vez == 0 ? separados : juntos;
                for (int i = 0; i < 900 && !m.oculto(); i++) {
                    sitio.run();
                    avanzar(c, 1);
                }
                prueba.assertTrue(m.oculto() && herir(m, el, 20) == 0, "se hunde, y ahí no se la hiere");
                for (int i = 0; i < 300 && m.oculto(); i++) {
                    sitio.run();
                    avanzar(c, 1);
                    duele |= vez == 0 && el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth();
                    if (vez == 1) prueba.assertTrue(el.getHealth() == el.getMaxHealth(), "juntos no duele");
                }
                avanzar(c, 30);
                prueba.assertTrue(!m.oculto() && m.sePuedeRematar() == (vez == 1), "queda varada solo si la aguantan: " + vez + " " + m.accion());
            }
            prueba.assertTrue(herir(m, el, 20) > 19, "varada le duele entero");
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            c.tick();
            prueba.assertValueEqual(m.fase(), 2, "cambia de fase");
            boolean gana = false, pierde = false;
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 6000 && c.faena(Hermano.CAMPANERO) == null; i++) {
                    juntos.run();
                    if (m.sePuedeRematar()) m.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    avanzar(c, 1);
                }
                var a = c.faena(Hermano.SEPULTURERO);
                var b = c.faena(Hermano.CAMPANERO);
                prueba.assertTrue(a != null && b != null && a.donde().distanceTo(b.donde()) > 7, "una mano para cada uno");
                for (int i = 0; i < 400 && c.faena(Hermano.CAMPANERO) != null; i++) {
                    enPie(el, otro);
                    en(el, a.donde());
                    en(otro, b.donde());
                    a.alPulsar().accept(el);
                    // tirando solo uno no se gana
                    if (vez == 1 && i % 6 < 3) b.alPulsar().accept(otro);
                    avanzar(c, 1);
                    if (vez == 0) pierde |= c.faena(Hermano.CAMPANERO) == null && !m.sePuedeRematar() && el.getHealth() < el.getMaxHealth();
                    else gana |= m.sePuedeRematar();
                }
            }
            prueba.assertTrue(pierde && gana, "tirando a la vez se le gana, y solo así: " + pierde + gana);
            // la ola doble hay que aguantarla las dos veces
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            for (int i = 0; i < 900 && !m.oculto(); i++) {
                juntos.run();
                avanzar(c, 1);
            }
            for (int i = 0; i < 500 && m.oculto(); i++) {
                juntos.run();
                avanzar(c, 1);
            }
            avanzar(c, 30);
            prueba.assertTrue(m.sePuedeRematar(), "rota dos veces, queda varada");
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            prueba.assertTrue(rematarEscena(c, m, el, otro), "la escena se juega entera");
            for (int i = 0; i < 200 && c.peleando(); i++) avanzar(c, 1);
            prueba.assertTrue(!c.peleando() && !m.isAlive(), "y la pelea se da por ganada");
            prueba.assertTrue(c.mundo().getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, new AABB(o, o).inflate(26), d -> !d.isRemoved()).isEmpty(), "sin restos de olas ni de manos");
        });
    }

    @BeforeBatch(batch = "circulo96") public static void previo96(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo96") public static void posterior96(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo97") public static void previo97(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo97") public static void posterior97(ServerLevel n) { limpiar(n); }

    // --- El quinto círculo -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "circulo65b", timeoutTicks = 400)
    public static void losQueRinenCaenSiSeMetenLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 5, "quinto", 6, "banco", el, otro);
            c.enemigos().forEach(e -> e.iniciar(EnemigoAbismo.Accion.NINGUNA));
            for (int vez = 0; vez < 3; vez++) {
                Rina r = new Rina();
                r.empezar(c, List.of("300"));
                for (int i = 0; i < 400 && r.uno() == null; i++) r.tick(c, List.of(el, otro));
                Furioso a = r.uno(), b = r.dos();
                prueba.assertTrue(a != null && a != b && a.rival() == b && b.rival() == a, "dos se enzarzan");
                prueba.assertTrue(a.elegirAtaque(1) == null && a.factorDano(com.nueveabismos.combate.Movimiento.PESADO, el) == Furioso.DANO_ENZARZADO, "y no miran a nadie más");
                if (vez == 0) {
                    herir(a, el, 2);
                    for (int i = 0; i < Rina.VENTANA / 2; i++) r.tick(c, List.of(el, otro));
                    prueba.assertTrue(a.rival() == b, "uno solo no basta");
                    herir(b, otro, 2);
                    r.tick(c, List.of(el, otro));
                    prueba.assertTrue(a.sePuedeRematar() && b.sePuedeRematar(), "los dos, los tumban");
                } else {
                    if (vez == 1) herir(a, otro, 2);
                    for (int i = 0; i <= Rina.DURA; i++) if (r.uno() == a) r.tick(c, List.of(el, otro));
                    prueba.assertTrue(a.ira() == Furioso.IRA_MAXIMA && b.ira() == Furioso.IRA_MAXIMA, "si no, salen furiosos");
                    if (vez == 1) prueba.assertTrue(a.getTarget() == otro && b.getTarget() == otro, "y a por quien se metió solo");
                }
                prueba.assertTrue(r.uno() == null && a.rival() == null && b.rival() == null, "se acabó la riña");
                r.acabar(c);
                for (Furioso f : List.of(a, b)) {
                    f.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    f.enfriar();
                }
            }
        });
    }

    private static void remar(Circulo c, ServerPlayer... quienes) {
        for (ServerPlayer j : quienes) {
            var f = c.faena(Hermano.de(j));
            if (f != null) f.alPulsar().accept(j);
        }
    }

    @GameTest(template = "vacio", batch = "circulo90", timeoutTicks = 600)
    public static void enLaBarcaSeRemaALaVezYFallarNoMata(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 1)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Travesia t = new Travesia();
            t.empezar(c, List.of("barca", "remar", "escollo", "remar"));
            t.tick(c, todos);
            // uno solo, por mucho que reme, no avanza
            for (int i = 0; i < 80; i++) { remar(c, el); t.tick(c, todos); }
            prueba.assertValueEqual(t.juntas(), 0, "uno solo no la mueve");
            // con el retraso de la red de por medio, vale; más tarde, no
            for (int i = 0; i < Travesia.VENTANA + 4; i++) t.tick(c, todos);
            remar(c, el);
            for (int i = 0; i < Travesia.VENTANA + 4; i++) t.tick(c, todos);
            remar(c, otro);
            prueba.assertValueEqual(t.juntas(), 0, "a destiempo no cuenta");
            for (int i = 0; i < Travesia.VENTANA + 4; i++) t.tick(c, todos);
            for (int k = 1; k <= Travesia.PALADAS; k++) {
                remar(c, el);
                for (int i = 0; i < Travesia.VENTANA - 2; i++) t.tick(c, todos);
                remar(c, otro);
                prueba.assertValueEqual(t.juntas(), k, "las dos a la vez");
                for (int i = 0; i < 10; i++) t.tick(c, todos);
            }
            for (int i = 0; t.lance() != Travesia.Lance.ESCOLLO && i < 60; i++) t.tick(c, todos);
            // si nadie lo aparta, da, duele y abre una vía de agua
            enPie(el, otro);
            float sano = el.getHealth();
            for (int i = 0; t.choques() == 0 && i < 600; i++) t.tick(c, todos);
            prueba.assertTrue(t.choques() == 1 && el.getHealth() < sano && otro.getHealth() < sano, "el peñasco da");
            prueba.assertTrue(t.lance() == Travesia.Lance.FUGA, "y entra agua");
            for (int i = 0; i < 3000; i++) t.tick(c, todos);
            prueba.assertTrue(el.isAlive() && el.getHealth() >= 3.9F && otro.getHealth() >= 3.9F, "por mucho que tarden: " + el.getHealth());
            boolean fin = false;
            for (int i = 0; !fin && i < 900; i++) { remar(c, el, otro); fin = t.tick(c, todos); }
            prueba.assertTrue(fin && t.choques() == 1, "se tapa y se sigue");
            t.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "sin nada pendiente");
            c.reiniciarZona();
        });
    }

    @GameTest(template = "vacio", batch = "circulo91", timeoutTicks = 600)
    public static void elPenascoLoApartanEntreLosDosYSeTurnan(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 1)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Travesia t = new Travesia();
            t.empezar(c, List.of("barca", "escollo", "escollo"));
            float sano = el.getHealth();
            com.nueveabismos.escena.Paso.Boton primero = null;
            for (int i = 0; c.faena(Hermano.SEPULTURERO) == null && i < 400; i++) t.tick(c, todos);
            primero = c.faena(Hermano.SEPULTURERO).boton();
            prueba.assertTrue(primero != c.faena(Hermano.CAMPANERO).boton(), "cada uno, lo suyo");
            for (int k = 0; k < Travesia.GOLPES; k++) remar(c, el);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && t.lance() == Travesia.Lance.ESCOLLO, "falta el hermano");
            for (int k = 0; k < Travesia.GOLPES; k++) remar(c, otro);
            t.tick(c, todos);
            for (int i = 0; c.faena(Hermano.SEPULTURERO) == null && i < 400; i++) t.tick(c, todos);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO).boton() != primero, "y la próxima vez, al revés");
            for (int k = 0; k < Travesia.GOLPES; k++) remar(c, el, otro);
            boolean fin = false;
            for (int i = 0; !fin && i < 100; i++) fin = t.tick(c, todos);
            prueba.assertTrue(fin && t.choques() == 0 && el.getHealth() == sano, "sin un rasguño");
            t.acabar(c);
            c.reiniciarZona();
        });
    }

    @GameTest(template = "vacio", batch = "circulo92", timeoutTicks = 600)
    public static void loQuePasaDeLargoSeRecogeYElAguaHondaDevuelve(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 1)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            var caja = new net.minecraft.world.phys.AABB(BlockPos.containing(c.en("barca", 0, 0, 0))).inflate(130, 20, 130);
            java.util.function.IntSupplier cuantas = () -> prueba.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, caja, e -> !e.isRemoved()).size();
            for (ServerPlayer j : todos) en(j, c.puntoDeControl(0));
            int mas = 0;
            for (int i = 0; i < 1200; i++) {
                c.tick();
                if (i % 100 == 0) mas = Math.max(mas, cuantas.getAsInt());
            }
            prueba.assertTrue(mas > 40 && mas <= 130, "pasan cosas, y no se amontonan: " + mas);
            c.reiniciarZona();
            prueba.assertValueEqual(cuantas.getAsInt(), 0, "al reiniciar no queda ninguna");
            // por la borda se vuelve; en el charco del vado, no
            en(el, c.en("barca", 12, -3, 0));
            prueba.assertTrue(c.fuera(el), "quien cae al agua honda vuelve");
            en(el, c.en("barca", 0, 0, -5));
            prueba.assertFalse(c.fuera(el), "a bordo, no");
            // al zarpar, cada uno sigue donde estaba
            Embarque z = new Embarque();
            z.empezar(c, List.of("amarrada", "barca", "0", "-5"));
            en(el, c.en("amarrada", 3, 0, 2));
            prueba.assertFalse(z.tick(c, todos), "falta uno");
            en(otro, c.en("amarrada", -4, 0, -6));
            boolean fin = false;
            for (int i = 0; !fin && i < Embarque.NEGRO; i++) fin = z.tick(c, todos);
            prueba.assertTrue(fin && el.position().distanceTo(c.en("barca", 3, 0, 2)) < 0.1 && otro.position().distanceTo(c.en("barca", -4, 0, -6)) < 0.1, "en el mismo sitio de la otra");
        });
    }

    @GameTest(template = "vacio", batch = "circulo93", timeoutTicks = 600)
    public static void enElVadoAgarranYElHermanoSaca(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 0)), List.of(el, otro));
            c.levantarCerca("vado");
            List<ServerPlayer> todos = List.of(el, otro);
            Cienaga m = Travesia.manos();
            m.empezar(c, List.of("vado", "0", "18"));
            BlockPos charco = null;
            for (int x = -8; x <= 8 && charco == null; x++) {
                BlockPos p = lugar(c, "vado", x, -1, 0);
                if (prueba.getLevel().getBlockState(p).is(Registros.AGUANEGRA.get())) charco = p;
            }
            prueba.assertTrue(charco != null, "hay charcos");
            en(el, charco.getBottomCenter());
            en(otro, c.en("vado", 0, 0, -18));
            prueba.assertFalse(c.fuera(el), "ahí se hace pie");
            for (int i = 0; i <= Cienaga.AGUANTA; i++) m.tick(c, todos);
            prueba.assertTrue(m.preso(Hermano.SEPULTURERO), "lo agarran");
            for (int i = 0; i < 3; i++) remar(c, otro);
            prueba.assertFalse(m.preso(Hermano.SEPULTURERO), "y su hermano lo saca");
            m.acabar(c);
        });
    }

    private static final List<String> SIGILO = List.of("casa 0 0 plaza 3 -12 8 -21 9 -29 4 -37 3 -45 -5 -62".split(" ")),
            ESTAMPIDA = List.of("torre 0 -2 ahogada plaza -6,-68 -6,-60 4,-42 10,-22 0,0 -6,20 -8,32! -10,40 -3,58! -8,70 -8,79 -4,87 -4,91".split(" "));

    @GameTest(template = "vacio", batch = "huida1", timeoutTicks = 600)
    public static void enSilencioSoloSalvaTenerAlgoDelante(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 3)), List.of(el, otro));
            for (String s : List.of("plaza", "casa")) c.levantarCerca(s);
            List<ServerPlayer> todos = List.of(el, otro);
            Vec3 lejos = c.en("plaza", 0, 0, 10);
            Sigilo s = new Sigilo();
            s.empezar(c, SIGILO);
            prueba.assertTrue(s.parejas() == 6 && s.parejas() * 2 <= c.topeVivos(), "seis parejas riñendo");
            for (int i = 0; i < 6; i++) for (Furioso f : s.pareja(i)) prueba.assertTrue(f.getY() == lejos.y && prueba.getLevel().noCollision(f), "en la calle, no en un tejado: " + f.position().subtract(lejos) + prueba.getLevel().getBlockState(f.blockPosition()) + prueba.getLevel().getBlockState(f.blockPosition().below()));
            en(otro, lejos);
            List<Vec3> refugios = Automata.refugios(c);
            prueba.assertValueEqual(refugios.size(), 6, "refugios");
            for (int n = 0; n < refugios.size(); n++) {
                Vec3 r = refugios.get(n);
                prueba.assertTrue(prueba.getLevel().getBlockState(BlockPos.containing(r)).isAir() && !prueba.getLevel().getBlockState(BlockPos.containing(r).below()).isAir(), "se cabe en el refugio " + n);
                en(el, r);
                prueba.assertValueEqual(s.parejas(), 6, "antes del refugio " + n + ", nadie se ha enterado");
                for (int i = 0; !s.callados() && i < 400; i++) s.tick(c, todos);
                prueba.assertTrue(s.pareja(0).get(0).oteando(), "se callan todos");
                for (int i = 0; s.callados() && i < 400; i++) {
                    s.tick(c, todos);
                    prueba.assertTrue(s.visto(Hermano.SEPULTURERO) == 0, "en el refugio " + n + " no lo ven: " + el.position().subtract(c.en("plaza", 0, 0, 0)) + " " + java.util.stream.IntStream.range(0, s.parejas()).mapToObj(k -> s.pareja(k)).flatMap(List::stream).filter(f -> f.distanceTo(el) < 18 && f.hasLineOfSight(el)).map(f -> f.position().subtract(c.en("plaza", 0, 0, 0)).toString()).toList());
                }
            }
            prueba.assertFalse(s.pareja(0).get(0).oteando(), "y vuelven a reñir");
            // de pie y sin correr se pasa a su lado mientras riñen; corriendo, no
            Vec3 cerca = s.pareja(2).get(0).position().add(0, 0, 4);
            en(el, cerca);
            for (int i = 0; i < 40; i++) s.tick(c, todos);
            prueba.assertTrue(s.visto(Hermano.SEPULTURERO) == 0 && s.sueltos().isEmpty(), "andando no se enteran");
            el.setSprinting(true);
            for (int i = 0; i < Sigilo.TARDA / 2; i++) s.tick(c, todos);
            prueba.assertTrue(s.visto(Hermano.SEPULTURERO) > 0.3F && s.sueltos().isEmpty(), "corriendo sí, pero da tiempo a parar");
            el.setSprinting(false);
            en(el, lejos);
            for (int i = 0; i < Sigilo.OLVIDA; i++) s.tick(c, todos);
            prueba.assertValueEqual(s.visto(Hermano.SEPULTURERO), 0F, "y se les olvida");
            // uno cada uno: caen sin ruido
            List<Furioso> dos = s.pareja(0);
            herir(dos.get(0), el, 1);
            for (int i = 0; i < Sigilo.VENTANA - 5; i++) s.tick(c, todos);
            herir(dos.get(1), otro, 1);
            s.tick(c, todos);
            prueba.assertTrue(!dos.get(0).isAlive() && !dos.get(1).isAlive() && s.parejas() == 5 && s.sueltos().isEmpty(), "entre los dos, limpio");
            // uno solo: se vuelven contra él, y el ruido trae a otros
            dos = s.pareja(0);
            en(el, dos.get(0).position().add(0, 0, 3));
            herir(dos.get(0), el, 1);
            for (int i = 0; i <= Sigilo.VENTANA + 1; i++) s.tick(c, todos);
            prueba.assertTrue(s.sueltos().containsAll(dos) && dos.get(1).rival() == null && dos.get(1).getTarget() == el, "uno solo los despierta");
            en(el, c.en("plaza", -8, 0, 0));
            for (int i = 0; i <= Sigilo.ACUDEN; i++) s.tick(c, todos);
            prueba.assertValueEqual(s.sueltos().size(), 4, "y acuden más");
            for (ServerPlayer j : todos) en(j, s.meta(c, Hermano.SEPULTURERO));
            for (Furioso f : s.sueltos()) f.moveTo(el.position());
            prueba.assertFalse(s.tick(c, todos), "con ellos encima no se acaba");
            List.copyOf(s.sueltos()).forEach(net.minecraft.world.entity.Entity::discard);
            prueba.assertTrue(s.tick(c, todos), "y sin ellos, sí");
            s.acabar(c);
            var caja = new AABB(c.en("plaza", 0, 0, -35), c.en("plaza", 0, 0, -35)).inflate(60);
            prueba.assertValueEqual(prueba.getLevel().getEntitiesOfClass(Furioso.class, caja, f -> f.isAlive()).size(), 6, "los demás siguen a lo suyo");
            c.reiniciarZona();
            prueba.assertValueEqual(prueba.getLevel().getEntitiesOfClass(Furioso.class, caja, f -> f.isAlive()).size(), 0, "hasta que se reinicia");
        });
    }

    @GameTest(template = "vacio", batch = "huida2", timeoutTicks = 600)
    public static void laEstampidaNoSeAcabaHastaQueSuenaLaCampana(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 4)), List.of(el, otro));
            for (String s : List.of("casa", "plaza", "torre")) c.levantarCerca(s);
            List<ServerPlayer> todos = List.of(el, otro);
            BlockPos campana = BlockPos.containing(c.en("torre", 0, 1, 0)).subtract(c.origen());
            prueba.assertTrue(prueba.getLevel().getBlockState(c.origen().offset(campana)).is(Registros.CAMPANA.get()), "la campana está en su sitio");
            for (int vez = 0; vez < 2; vez++) {
                Estampida e = new Estampida();
                e.empezar(c, ESTAMPIDA);
                int adorno = e.quietos();
                prueba.assertTrue(adorno > 25, "hay de quien echar mano: " + adorno);
                prueba.assertTrue(e.trabas() == 2 && e.atranca().size() >= 9, "y la calle, atrancada: " + e.atranca().size());
                for (ServerPlayer j : todos) en(j, c.puntoDeControl(0));
                for (int i = 0; i < 400; i++) e.tick(c, todos);
                prueba.assertValueEqual(e.horda().size(), Estampida.TOPE, "salen hasta el tope");
                prueba.assertTrue(e.quietos() < adorno, "y son los que había de adorno");
                for (Furioso f : e.horda()) prueba.assertTrue(f.position().distanceTo(el.position()) > 5 && prueba.getLevel().noCollision(f), "ni encima de nadie ni dentro de un muro");
                for (int k = 0; k < 2; k++) {
                    List<BlockPos> l = List.copyOf(e.atranca());
                    double z = l.get(0).getZ() + c.origen().getZ();
                    prueba.assertFalse(prueba.getLevel().getBlockState(c.origen().offset(l.get(0))).isAir(), "el paso está cerrado");
                    for (ServerPlayer j : todos) en(j, e.meta(c, Hermano.SEPULTURERO));
                    for (int i = 0; i < 250; i++) e.tick(c, todos);
                    prueba.assertTrue(e.horda().stream().allMatch(f -> f.getZ() < z), "al otro lado no sale nadie");
                    // basta con uno, y dos van más deprisa
                    for (int i = 0; e.apartadas() == k && i < 200; i++) {
                        remar(c, k == 0 ? new ServerPlayer[] {el} : new ServerPlayer[] {el, otro});
                        e.tick(c, todos);
                    }
                    prueba.assertTrue(e.apartadas() == k + 1 && l.stream().allMatch(q -> prueba.getLevel().getBlockState(c.origen().offset(q)).isAir()), "se abre");
                }
                for (ServerPlayer j : todos) en(j, e.meta(c, Hermano.SEPULTURERO));
                e.campana(c, campana);
                e.tick(c, todos);
                prueba.assertTrue(e.toca(c) == null && !e.atada(), "sin atar no vale");
                if (vez == 0) {
                    // si caen, al volver está todo como estaba
                    e.acabar(c);
                    Estampida otra = new Estampida();
                    otra.empezar(c, ESTAMPIDA);
                    prueba.assertValueEqual(otra.quietos(), adorno, "vuelven a su sitio");
                    otra.acabar(c);
                    prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "sin nada pendiente");
                    c.reiniciarZona();
                    continue;
                }
                for (int i = 0; i < 40; i++) { remar(c, el); e.tick(c, todos); }
                prueba.assertFalse(e.atada(), "falta su hermano");
                for (int i = 0; i < 40; i++) { remar(c, otro); e.tick(c, todos); }
                prueba.assertTrue(e.atada() && !e.horda().isEmpty(), "atada, y siguen viniendo");
                e.campana(c, campana);
                boolean fin = false;
                for (int i = 0; !fin && i < 200; i++) fin = e.tick(c, todos);
                prueba.assertTrue(fin && e.quietos() == 0, "y al sonar no queda ninguno");
                e.acabar(c);
                var caja = new AABB(c.en("torre", 0, 0, -10), c.en("torre", 0, 0, -10)).inflate(60);
                prueba.assertValueEqual(prueba.getLevel().getEntitiesOfClass(Furioso.class, caja, f -> f.isAlive()).size(), 0, "ni vivo");
            }
        });
    }

    /** Las piezas sueltas de una columna que cae. */
    private static int figuras(Circulo c, String sala) {
        var caja = new net.minecraft.world.phys.AABB(BlockPos.containing(c.en(sala, 0, 0, 0))).inflate(40, 30, 40);
        return c.mundo().getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, caja, e -> !e.isRemoved()).size();
    }

    private static void mazazos(Circulo c, String sala, int x, int z, int cuantos) {
        for (int i = 0; i < cuantos; i++) c.mazazo(lugar(c, sala, x, 0, z).subtract(c.origen()));
    }

    @GameTest(template = "vacio", batch = "circulo94", timeoutTicks = 900)
    public static void soloLosGolpesFuertesDelBadajoTiranElMuro(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        Circulo[] c = new Circulo[1];
        Runnable delante = () -> {
            enPie(el, otro);
            en(el, c[0].en("noria", -6, 0, -3));
            en(otro, c[0].en("noria", 0, 0, 1));
        };
        Runnable fuerte = () -> {
            delante.run();
            PruebasFase2.hacer(otro, com.nueveabismos.combate.Paquetes.Tipo.PESADO);
            prueba.assertTrue(Combate.movimiento(otro).esFuerte(), "es fuerte: " + Combate.movimiento(otro));
        };
        var pasos = prueba.startSequence().thenIdle(LISTO).thenExecute(() -> {
            c[0] = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 9)), List.of(el, otro));
            c[0].darPorGanada("noria");
            c[0].levantarCerca("noria");
            for (ServerPlayer j : List.of(el, otro)) en(j, c[0].en("noria", 0, 0, -10));
            avanzar(c[0], 5);
            for (ServerPlayer j : List.of(el, otro)) en(j, c[0].en("noria", 0, 0, -3));
            for (int i = 0; i < 12; i++) { avanzar(c[0], 4); remar(c[0], el, otro); }
            avanzar(c[0], 2);
            delante.run();
            forzar(prueba, otro.blockPosition(), true);
        }).thenWaitUntil(() -> prueba.assertTrue(prueba.getLevel().isPositionEntityTicking(otro.blockPosition()), "aún no")).thenExecute(() -> {
            Partida.usar(c[0]);
            PruebasFase2.hacer(otro, com.nueveabismos.combate.Paquetes.Tipo.LIGERO);
            prueba.assertFalse(Combate.movimiento(otro).esFuerte(), "el primero es flojo");
        }).thenIdle(40);
        for (int k = 1; k <= Circulo.MAZAZOS; k++) pasos = pasos.thenExecute(() -> prueba.assertFalse(c[0].abierta("tabique"), "aún aguanta")).thenExecute(fuerte).thenIdle(45);
        pasos.thenExecute(() -> {
            prueba.assertTrue(c[0].abierta("tabique") && prueba.getLevel().getBlockState(lugar(c[0], "noria", 0, 0, 3)).isAir(), "al tercero cae");
            c[0].reiniciarZona();
            prueba.assertTrue(prueba.getLevel().getBlockState(lugar(c[0], "noria", 0, 0, 3)).is(Registros.AGRIETADO.get()), "al reiniciar vuelve");
            Partida.usar(null);
            forzar(prueba, lugar(c[0], "noria", 0, 0, 1), false);
            fin(prueba, el, otro);
        });
    }

    private static void forzar(GameTestHelper prueba, BlockPos p, boolean si) {
        net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(p), 1).forEach(q -> prueba.getLevel().setChunkForced(q.x, q.z, si));
    }

    @GameTest(template = "vacio", batch = "circulo95", timeoutTicks = 600)
    public static void laColumnaCaeEntreLosDosYElEmbalseSeVacia(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", Progreso.leer(datos(Circulos.BASE + 5, 10)), List.of(el, otro));
            c.darPorGanada("presa");
            c.levantarCerca("presa");
            c.levantarCerca("pilon");
            BlockPos argolla = lugar(c, "presa", 5, 4, 9).subtract(c.origen());
            prueba.assertTrue(prueba.getLevel().getBlockState(argolla.offset(c.origen())).is(Registros.PALANCA.get()), "ahí está la argolla");
            Runnable sitios = () -> { en(el, c.en("pilon", 0, 0, -4)); en(otro, c.en("presa", 3, 0, 1)); };
            hasta(c, 20, el, otro, sitios, () -> false);
            // tirar antes de tiempo no sirve
            c.palanca(argolla);
            hasta(c, 60, el, otro, sitios, () -> false);
            prueba.assertFalse(c.abierta("pila_norte"), "la base aún aguanta");
            mazazos(c, "presa", 5, 6, Circulo.MAZAZOS);
            prueba.assertTrue(c.cede() > 0, "cede");
            prueba.assertTrue(hasta(c, Circulo.CEDE + 2, el, otro, sitios, () -> c.cede() == 0), "si nadie tira, se asienta");
            c.palanca(argolla);
            prueba.assertValueEqual(figuras(c, "presa"), 0, "y no cae");
            mazazos(c, "presa", 5, 6, Circulo.MAZAZOS);
            hasta(c, 100, el, otro, sitios, () -> false);
            c.palanca(argolla);
            hasta(c, 10, el, otro, sitios, () -> false);
            prueba.assertTrue(figuras(c, "presa") > 0 && !c.abierta("pila_norte"), "está cayendo");
            // caerse los dos a media caída la devuelve a su sitio
            c.reiniciarZona();
            c.darPorGanada("presa");
            prueba.assertTrue(figuras(c, "presa") == 0 && prueba.getLevel().getBlockState(argolla.offset(c.origen())).is(Registros.PALANCA.get()), "vuelve entera");
            hasta(c, 20, el, otro, sitios, () -> false);
            mazazos(c, "presa", 5, 6, Circulo.MAZAZOS);
            c.palanca(argolla);
            prueba.assertTrue(hasta(c, 60, el, otro, sitios, () -> c.abierta("pila_norte")), "cae");
            prueba.assertValueEqual(figuras(c, "presa"), 0, "sin figuras sueltas");
            BlockPos paso = lugar(c, "presa", 5, -1, 13);
            prueba.assertFalse(prueba.getLevel().getBlockState(paso).getCollisionShape(prueba.getLevel(), paso).isEmpty(), "y es suelo");
            // el agua devuelve; cuando se va, se baja andando
            BlockPos hondo = lugar(c, "pilon", 5, -4, 15);
            prueba.assertTrue(prueba.getLevel().getBlockState(hondo).is(Registros.AGUANEGRA.get()), "hay agua");
            en(el, hondo.getBottomCenter());
            prueba.assertTrue(c.fuera(el), "y es honda");
            Runnable pilon = () -> { en(el, c.en("pilon", 2, 0, -4)); en(otro, c.en("pilon", 0, 0, 0)); };
            hasta(c, 20, el, otro, pilon, () -> false);
            mazazos(c, "pilon", -5, 4, Circulo.MAZAZOS);
            prueba.assertTrue(hasta(c, 80, el, otro, pilon, () -> c.abierta("embalse") && c.abierta("tapon")), "la segunda no necesita argolla");
            hasta(c, 160, el, otro, pilon, () -> false);
            prueba.assertTrue(prueba.getLevel().getBlockState(hondo).isAir(), "se ha vaciado");
            en(el, hondo.getBottomCenter());
            prueba.assertFalse(c.fuera(el), "y ya no devuelve");
            c.reiniciarZona();
            prueba.assertTrue(prueba.getLevel().getBlockState(hondo).is(Registros.AGUANEGRA.get()) && !c.abierta("pila_norte"), "al reiniciar, como estaba");
        });
    }

    @BeforeBatch(batch = "huida1") public static void previoHuida1(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "huida1") public static void posteriorHuida1(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "huida2") public static void previoHuida2(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "huida2") public static void posteriorHuida2(ServerLevel n) { limpiar(n); }

    @BeforeBatch(batch = "circulo90") public static void previo90(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo90") public static void posterior90(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo91") public static void previo91(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo91") public static void posterior91(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo92") public static void previo92(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo92") public static void posterior92(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo93") public static void previo93(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo93") public static void posterior93(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo94") public static void previo94(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo94") public static void posterior94(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo95") public static void previo95(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo95") public static void posterior95(ServerLevel n) { limpiar(n); }

    // --- El jefe del quinto --------------------------------------------------------------------------

    private static final int QUILLA = 12;
    private static final String[] MASTILES = {"mastil_uno", "mastil_dos", "mastil_tres"};

    private static Barquero barquero(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Barquero).map(e -> (Barquero) e).findFirst().orElseThrow(); }
    private static void sinAhogados(Circulo c) { for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Furioso) e.discard(); }
    /** A qué lado está: 1, -1 o 0 si es a popa. */
    private static int borda(Circulo c, Barquero b) {
        double x = b.getX() - c.en("quilla", 0, 0, 0).x;
        return x > 15 ? 1 : x < -15 ? -1 : 0;
    }

    private static void aFase(GameTestHelper prueba, Circulo c, Barquero b, int fase, ServerPlayer el, ServerPlayer otro) {
        for (int i = 0; b.fase() < fase; i++) {
            prueba.assertTrue(i < 4 && c.peleando() && b.isAlive() && !b.isRemoved(), "sigue la pelea: " + c.peleando() + " " + b.accion() + " " + b.position().subtract(c.en("quilla", 0, 0, 0)) + " " + c.zona() + " " + el.position() + " " + otro.position());
            hasta(c, 200, el, otro, () -> sinAhogados(c), () -> !b.buceando());
            b.iniciar(EnemigoAbismo.Accion.NINGUNA);
            b.setHealth(1);
            c.tick();
            hasta(c, 80, el, otro, () -> {}, () -> b.accion() != EnemigoAbismo.Accion.CAMBIAR);
        }
        prueba.assertValueEqual(b.fase(), fase, "cambia de fase");
    }

    private static int mojados(Circulo c) {
        int n = 0;
        BlockPos o = BlockPos.containing(c.en("quilla", 0, 0, 0));
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-24, 0, -30), o.offset(24, 0, 30))) if (c.mundo().getBlockState(p).is(Registros.AGUANEGRA.get())) n++;
        return n;
    }

    @GameTest(template = "vacio", batch = "circulo98", timeoutTicks = 600)
    public static void sinContrapesoSeCubreYElCascoSeVence(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 5, "quinto", QUILLA, "quilla", el, otro);
            levantar(c);
            Barquero b = barquero(c);
            Runnable cerca = () -> {
                sinAhogados(c);
                en(el, c.en("quilla", 14 * borda(c, b), 0, 2));
                en(otro, c.en("quilla", 12 * borda(c, b), 0, 4));
            }, repartidos = () -> {
                cerca.run();
                en(otro, c.en("quilla", -14 * borda(c, b), 0, 2));
            };
            prueba.assertTrue(hasta(c, 200, el, otro, cerca, () -> borda(c, b) != 0 && !b.buceando()), "asoma por una borda");
            int lado = borda(c, b);
            avanzar(c, 2);
            prueba.assertTrue(b.cubierto(el) && herir(b, el, 20) < 7, "con los dos encima se cubre");
            // el casco se vence, y no mata
            float vida = otro.getHealth();
            boolean dolio = false;
            for (int i = 0; i < 170 && !dolio; i++) {
                cerca.run();
                b.iniciar(EnemigoAbismo.Accion.NINGUNA);
                otro.setHealth(4);
                avanzar(c, 1);
                dolio = otro.getHealth() < 4;
            }
            prueba.assertTrue(dolio && !Caidos.caido(otro) && otro.isAlive(), "se vuelca, y nadie muere de eso: " + otro.getHealth());
            otro.setHealth(vida);
            repartidos.run();
            avanzar(c, 1);
            prueba.assertTrue(!b.cubierto(el) && herir(b, el, 20) >= 19, "con uno al otro lado tiene que agarrarse");
            for (int i = 0; i < 60; i++) { repartidos.run(); enPie(el, otro); avanzar(c, 1); }
            prueba.assertTrue(borda(c, b) == lado || b.buceando(), "y aguanta ahí un rato");
            // harto de golpes, cambia de borda
            for (int i = 0; i < 12; i++) herir(b, el, 20);
            prueba.assertTrue(hasta(c, 260, el, otro, repartidos, () -> borda(c, b) == -lado && !b.buceando()), "cambia de lado, y los papeles con él");
            // la raya del remo: a quien se aparta, no
            for (boolean dentro : new boolean[] {true, false}) {
                b.iniciar(EnemigoAbismo.Accion.ATAQUE_LARGO);
                enPie(el, otro);
                Combate.proteger(el, 0);
                Vec3 frente = Vec3.ZERO;
                for (int i = 0; i < 44; i++) {
                    if (i == 24) frente = Vec3.directionFromRotation(0, b.getYRot());
                    if (i >= 24) en(el, b.position().add(frente.scale(12)).add(dentro ? Vec3.ZERO : new Vec3(frente.z, 0, -frente.x).scale(4)));
                    el.invulnerableTime = 0;
                    b.tick();
                }
                prueba.assertTrue(dentro == (el.getHealth() < el.getMaxHealth()), "el remo " + (dentro ? "da" : "no da") + ": " + el.getHealth());
            }
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo99", timeoutTicks = 900)
    public static void entreLosDosLeEchanElMastilEncima(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 5, "quinto", QUILLA, "quilla", el, otro);
            levantar(c);
            Barquero b = barquero(c);
            Runnable lejos = () -> {
                sinAhogados(c);
                en(el, c.en("quilla", -1, 0, -24));
                en(otro, c.en("quilla", 1, 0, -24));
            };
            int seco = mojados(c);
            aFase(prueba, c, b, 2, el, otro);
            hasta(c, 90, el, otro, lejos, () -> false);
            prueba.assertTrue(mojados(c) > seco + 1500, "el agua cubre las tablas: " + mojados(c));
            java.util.function.IntSupplier donde = () -> b.buceando() ? -1 : switch (borda(c, b)) { case 1 -> 0; case -1 -> 1; default -> 2; };
            for (int vez = 0; vez < 2; vez++) {
                prueba.assertTrue(hasta(c, 700, el, otro, lejos, () -> donde.getAsInt() >= 0 && !c.abierta(MASTILES[donde.getAsInt()]) && b.accion() == EnemigoAbismo.Accion.NINGUNA && !b.abierto()), "se pone delante de un mástil en pie");
                int i = donde.getAsInt(), mal = (i + 1) % 3;
                int[][] pies = {{12, 2}, {-12, 2}, {5, 14}};
                if (!c.abierta(MASTILES[mal])) {
                    mazazos(c, "quilla", pies[mal][0], pies[mal][1], 6);
                    prueba.assertTrue(Automata.cedeElMastil(c) == 0, "donde no está él, no se parte");
                }
                c.palanca(Automata.argolla(c, MASTILES[i]));
                avanzar(c, 1);
                prueba.assertFalse(c.abierta(MASTILES[i]), "sin romper la base no cae");
                mazazos(c, "quilla", pies[i][0], pies[i][1], Circulo.MAZAZOS);
                prueba.assertTrue(Automata.cedeElMastil(c) > 100, "a los tres golpes cede");
                for (int k = 0; k < 3; k++) if (!c.abierta(MASTILES[k])) prueba.assertTrue(Combate.tirable(c.mundo().getBlockState(Automata.argolla(c, MASTILES[k]).offset(c.origen()))) == (k == i), "y solo se puede tirar de ese");
                if (vez == 0) {
                    // si nadie tira, se asienta
                    hasta(c, Circulo.CEDE + 5, el, otro, lejos, () -> Automata.cedeElMastil(c) == 0);
                    prueba.assertTrue(!c.abierta(MASTILES[i]) && donde.getAsInt() == i, "y se asienta, con él aún delante");
                    mazazos(c, "quilla", pies[i][0], pies[i][1], Circulo.MAZAZOS);
                }
                float vida = b.getHealth();
                c.palanca(Automata.argolla(c, MASTILES[i]));
                prueba.assertTrue(hasta(c, 60, el, otro, lejos, b::abierto), "le cae encima");
                prueba.assertTrue(c.abierta(MASTILES[i]) && b.getHealth() < vida - b.getMaxHealth() * 0.055F && herir(b, el, 20) >= 19, "le duele, y se queda descubierto: " + b.getHealth() + " de " + vida);
                BlockPos t = lugar(c, "quilla", pies[i][0] + (i == 0 ? 4 : i == 1 ? -4 : 0), 0, pies[i][1] + (i == 2 ? 4 : 0));
                prueba.assertTrue(c.mundo().getBlockState(t).isSolid() && c.mundo().getBlockState(t.above()).isAir(), "y el mástil queda de suelo seco");
                prueba.assertTrue(c.mundo().getBlockState(lugar(c, "quilla", pies[i][0], 0, pies[i][1])).is(Registros.AGUANEGRA.get()), "con agua donde estaba en pie");
            }
            // del agua salen manos
            en(el, c.en("quilla", 0, 0, -12));
            prueba.assertTrue(hasta(c, 200, el, otro, () -> {
                sinAhogados(c);
                en(el, c.en("quilla", 0, 0, -12));
                en(otro, c.en("quilla", 2, 1, -12));
            }, () -> c.faena(Hermano.SEPULTURERO) != null), "quien se queda en el agua acaba agarrado");
            aFase(prueba, c, b, 3, el, otro);
            hasta(c, 100, el, otro, lejos, () -> mojados(c) == seco);
            prueba.assertValueEqual(mojados(c), seco, "y al final el agua se va");
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null, "con las manos");
            c.reiniciarZona();
            for (String m : MASTILES) prueba.assertFalse(c.abierta(m), "al reiniciar, los tres en pie");
            prueba.assertTrue(c.enemigos().isEmpty() && figuras(c, "quilla") == 0 && c.mundo().getBlockState(lugar(c, "quilla", 16, 0, 2)).isAir(), "y nada por el suelo");
        });
    }

    @GameTest(template = "vacio", batch = "circulo99b", timeoutTicks = 900)
    public static void aQuienMeteEnElFondoLoSacaSuHermano(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Progreso pr = Progreso.leer(datos(Circulos.BASE + 5, QUILLA));
            pr.anotar(java.util.Map.of(), 0, "quinto.barquero");
            Circulo c = circulo(prueba, Circulos.BASE + 5, "quinto", pr, todos);
            Automata au = new Automata(c, List.of(el, otro));
            for (int i = 0; i < 3000 && !(c.peleando() && Automata.campo(c).equals("quilla")); i++) au.tick();
            for (int i = 0; i < 40; i++) c.tick();
            levantar(c);
            Barquero b = barquero(c);
            aFase(prueba, c, b, 2, el, otro);
            aFase(prueba, c, b, 3, el, otro);
            java.util.function.Predicate<ServerPlayer> abajo = j -> j.getY() < c.en("quilla", 0, 0, 0).y - 20;
            // 0: lo saca; 1: lo esquiva; 2: nadie hace nada; 3: cae el de arriba
            for (int vez = 0; vez < 4; vez++) {
                ServerPlayer suyo = vez % 2 == 0 ? el : otro, libre = suyo == el ? otro : el;
                boolean huye = vez == 1;
                // el respiro de haber vuelto arriba no pasa solo: a los de prueba no les corre el tiempo
                Combate.proteger(suyo, 0);
                Runnable sitio = () -> {
                    sinAhogados(c);
                    for (ServerPlayer j : todos) if (!abajo.test(j)) en(j, c.en("quilla", j == el ? -5 : 5, 0, 10));
                    if (huye && b.agarrando() && b.tiempoAccion() > Barquero.CIERRA - 6) en(suyo, c.en("quilla", 5, 0, 2));
                };
                prueba.assertTrue(hasta(c, 700, el, otro, sitio, b::agarrando), "mete el brazo, la " + vez);
                hasta(c, 60, el, otro, sitio, () -> abajo.test(suyo) || b.abierto());
                if (huye) {
                    prueba.assertTrue(b.abierto() && !abajo.test(suyo), "si se aparta, se le atranca la mano");
                    hasta(c, 200, el, otro, sitio, () -> !b.abierto());
                    continue;
                }
                prueba.assertTrue(abajo.test(suyo) && !abajo.test(libre) && c.faena(Hermano.de(suyo)) != null && c.faena(Hermano.de(libre)) == null, "se lo lleva al fondo, y solo a él, la " + vez + ": " + abajo.test(suyo) + abajo.test(libre) + " " + b.accion() + b.tiempoAccion() + " " + c.faena(Hermano.de(suyo)) + " " + c.faena(Hermano.de(libre)) + " " + suyo.position().subtract(c.en("quilla", 0, 0, 0)));
                prueba.assertFalse(c.fuera(suyo), "y allí no cuenta como caído al agua");
                if (vez == 0) {
                    for (int i = 0; i < 12; i++) {
                        avanzar(c, 6);
                        c.faena(Hermano.de(suyo)).alPulsar().accept(suyo);
                    }
                    int golpes = 0;
                    for (; golpes < 12 && abajo.test(suyo); golpes++) {
                        prueba.assertTrue(herir(b, libre, 12) >= 11, "con el brazo metido no se cubre");
                        avanzar(c, 1);
                    }
                    prueba.assertTrue(golpes < 6 && !abajo.test(suyo) && b.abierto(), "forcejeando, bastan unos pocos golpes: " + golpes);
                    prueba.assertTrue(suyo.distanceTo(libre) < 5 && c.faena(Hermano.de(suyo)) == null, "y vuelve junto a su hermano");
                    hasta(c, 260, el, otro, sitio, () -> !b.abierto());
                } else if (vez == 2) {
                    float vida = b.getHealth();
                    int t = 0;
                    for (; t < 260 && abajo.test(suyo); t++) {
                        suyo.setHealth(5);
                        libre.setHealth(libre.getMaxHealth());
                        avanzar(c, 1);
                    }
                    prueba.assertTrue(t > 200 && t < 250 && !abajo.test(suyo) && suyo.getHealth() < 5 && !Caidos.caido(suyo), "a los doce segundos lo suelta, y no lo mata: " + t + " " + suyo.getHealth());
                    prueba.assertTrue(b.getHealth() >= vida, "y él sale ganando");
                    enPie(el, otro);
                } else {
                    todos.remove(libre);
                    avanzar(c, 2);
                    prueba.assertTrue(!abajo.test(suyo) && c.faena(Hermano.de(suyo)) == null && b.abierto(), "si el otro se va, vuelve arriba y puede seguir solo");
                    todos.add(libre);
                }
            }
            hasta(c, 60, el, otro, () -> sinAhogados(c), () -> b.accion() == EnemigoAbismo.Accion.NINGUNA);
            b.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(b.accion() == EnemigoAbismo.Accion.RENDIDO && c.enemigos().size() == 1, "se rinde, y ya no hay nadie más: " + b.accion());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && figuras(c, "quilla") == 0, "al reiniciar no queda nada");
        });
    }

    @BeforeBatch(batch = "circulo98") public static void previo98(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo98") public static void posterior98(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo99") public static void previo99(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo99") public static void posterior99(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo99b") public static void previo99b(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo99b") public static void posterior99b(ServerLevel n) { limpiar(n); }

    // --- El sexto círculo ------------------------------------------------------------------------------

    private static void empuna(ServerPlayer j, Arma a) { j.setItemInHand(InteractionHand.MAIN_HAND, a.objeto().getDefaultInstance()); }
    /** Lo lleva andando de un sitio a otro, a ese paso, con la mecánica en marcha. Devuelve si ha terminado por el camino. */
    private static boolean andar(Circulo c, com.nueveabismos.circulo.Ganchos.Accion a, List<ServerPlayer> todos, ServerPlayer j, Vec3 hasta, double paso) {
        boolean fin = false;
        for (int i = 0; i < 2000 && !fin && j.position().distanceTo(hasta) > 0.01; i++) {
            Vec3 v = hasta.subtract(j.position());
            en(j, v.length() <= paso ? hasta : j.position().add(v.normalize().scale(paso)));
            fin = a.tick(c, todos);
        }
        return fin;
    }

    @GameTest(template = "vacio", batch = "circulo100", timeoutTicks = 600)
    public static void elAnimaSigueAlFarolYSeVuelveSiSeQuedaAOscuras(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 1)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Guia g = new Guia();
            g.empezar(c, List.of("nave", "0", "24", "nave", "-13", "-8"));
            Vec3 casa = g.casa(0);
            en(otro, casa);
            en(el, casa.add(3, 0, 0));
            empuna(el, Arma.SEGADORA);
            for (int i = 0; i < 20; i++) g.tick(c, todos);
            prueba.assertFalse(g.sigue(0), "sin el Farol en la mano no sigue a nadie");
            empuna(el, Arma.FAROL);
            Vec3 lejos = c.en("nave", 0, 0, 4);
            prueba.assertFalse(andar(c, g, todos, el, lejos, 0.18), "aún no ha llegado");
            prueba.assertTrue(g.sigue(0) && g.donde(0).distanceTo(lejos) < Guia.LUZ, "va detrás de la luz");
            // corriendo se la deja atrás; se para, y al rato se vuelve
            andar(c, g, todos, el, c.en("nave", 0, 0, 20), 0.6);
            prueba.assertFalse(g.sigue(0), "quien corre la pierde");
            Vec3 sitio = g.donde(0);
            for (int i = 0; i < Guia.SOLA / 2; i++) g.tick(c, todos);
            prueba.assertTrue(g.donde(0).equals(sitio), "espera un poco");
            for (int i = 0; i < Guia.SOLA; i++) g.tick(c, todos);
            prueba.assertTrue(g.donde(0).equals(casa), "y se vuelve");
            en(el, casa);
            g.tick(c, todos);
            boolean fin = andar(c, g, todos, el, g.sello(), 0.18);
            for (int i = 0; !fin && i < 60 + Guia.CEDE; i++) fin = g.tick(c, todos);
            prueba.assertTrue(fin && g.dentro() == 1, "al paso, llega y abre el sello");
            int antes = animas(prueba, c, "nave");
            g.acabar(c);
            prueba.assertValueEqual(antes + animas(prueba, c, "nave"), 0, "no queda ninguna suelta");
            // si se reinicia a medias, tampoco
            Guia otra = new Guia();
            otra.empezar(c, List.of("nave", "0", "24", "nave", "-13", "-8"));
            prueba.assertValueEqual(animas(prueba, c, "nave"), 1, "hay una esperando");
            otra.acabar(c);
            prueba.assertValueEqual(animas(prueba, c, "nave"), 0, "y se recoge");
        });
    }

    private static int animas(GameTestHelper prueba, Circulo c, String sala) {
        return prueba.getLevel().getEntitiesOfClass(Display.BlockDisplay.class, new AABB(BlockPos.containing(c.en(sala, 0, 0, 0))).inflate(45), e -> !e.isRemoved()).size();
    }

    @GameTest(template = "vacio", batch = "circulo101", timeoutTicks = 600)
    public static void lasHilerasQuemanPorTurnosYLaCampanaLasAhoga(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 2)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Filas f = new Filas();
            f.empezar(c, List.of("ardientes", "0", "31", "apagafuegos"));
            en(otro, c.en("ardientes", 0, 0, -31));
            en(el, f.fila(c, 0));
            enPie(el, otro);
            float sano = el.getHealth();
            for (int i = 0; i < Filas.AVISO - 1; i++) f.tick(c, todos);
            prueba.assertTrue(el.getHealth() == sano, "antes de arder, avisa");
            int[] veces = new int[f.cuantas()];
            for (int i = 0; i < Filas.CICLO; i++) {
                f.tick(c, todos);
                for (int k = 0; k < veces.length; k++) if (f.arde(k)) veces[k]++;
                prueba.assertTrue(!f.arde(0) || !f.arde(1), "nunca dos seguidas a la vez");
            }
            for (int v : veces) prueba.assertTrue(v >= Filas.ARDE - 1 && v <= Filas.ARDE + 1, "todas arden lo mismo: " + v);
            prueba.assertTrue(el.getHealth() < sano && el.isAlive() && otro.getHealth() == otro.getMaxHealth(), "quema a quien está encima, y solo a él");
            // ahogadas no queman, y al volver avisan otra vez
            Automata.campana(c, "apagafuegos");
            prueba.assertFalse(f.ahogadas(), "esa campana es de la zona, no de esta copia");
            f.campana(c, c.campanaDe("apagafuegos"));
            prueba.assertTrue(f.ahogadas() && !f.sirve(), "se ahogan");
            enPie(el, otro);
            el.invulnerableTime = 0;
            for (int i = 0; i < Filas.AHOGADAS + Filas.AVISO - 2; i++) {
                f.tick(c, todos);
                prueba.assertTrue(el.getHealth() == sano, "a salvo");
            }
            f.campana(c, c.campanaDe("apagafuegos"));
            prueba.assertFalse(f.ahogadas(), "la campana tarda en volver a servir");
            f.acabar(c);
            for (int k = 0; k < f.cuantas(); k++) for (int x = -21; x <= 21; x++) for (int z = -1; z <= 1; z++)
                prueba.assertFalse(prueba.getLevel().getBlockState(BlockPos.containing(f.fila(c, k)).offset(x, 0, z)).is(Registros.LLAMA.get()), "no queda ninguna llama");
        });
    }

    @GameTest(template = "vacio", batch = "circulo102", timeoutTicks = 600)
    public static void lasLlamasEspantanAlAnimaSiNadieTocaLaCampana(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 2)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Guia g = new Guia();
            g.empezar(c, List.of("ardientes", "0", "33", "ardientes", "13", "-30", "ardientes", "-13", "-30", "filas"));
            empuna(el, Arma.FAROL);
            en(el, g.casa(0));
            en(otro, c.en("ardientes", 12, 0, -1));
            g.tick(c, todos);
            // plantada sobre la primera hilera, acaba ardiendo
            andar(c, g, todos, el, g.filas().fila(c, 0).add(13, 0, 2.2), 0.18);
            for (int i = 0; i < Filas.CICLO * 2 && !g.donde(0).equals(g.casa(0)); i++) g.tick(c, todos);
            prueba.assertTrue(g.donde(0).equals(g.casa(0)) && g.dentro() == 0, "las llamas la devuelven a su sitio");
            // las dos a la vez, con el hermano tocando cada vez que puede y sin pisar lo que arde
            boolean fin = false;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i < 400 && !g.filas().sirve(); i++) g.tick(c, todos);
                en(el, g.casa(k));
                fin |= g.tick(c, todos);
                for (int i = 0; i < 6000 && g.dentro() == k; i++) {
                    if (g.filas().sirve()) g.campana(c, c.campanaDe("apagafuegos"));
                    enPie(el, otro);
                    en(el, g.meta(c, Hermano.SEPULTURERO));
                    fin |= g.tick(c, todos);
                }
                prueba.assertValueEqual(g.dentro(), k + 1, "llega la ánima " + k);
            }
            for (int i = 0; !fin && i <= Guia.CEDE; i++) fin = g.tick(c, todos);
            prueba.assertTrue(fin, "y el sello cede");
            g.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo103", timeoutTicks = 600)
    public static void lasEstatuasNoMiranIgualALosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 0)), List.of(el, otro));
            Rostros r = new Rostros();
            r.empezar(c, List.of("portico", "0", "5"));
            prueba.assertTrue(r.cuantas() >= 12, "hay estatuas: " + r.cuantas());
            Vec3 p = r.donde(c, 0);
            en(el, c.en("portico", 0, 0, -30));
            en(otro, p.add(4, 0, 0));
            for (int i = 0; i < 10; i++) r.tick(c, List.of(el, otro));
            prueba.assertTrue(r.mira(c, 0) == net.minecraft.core.Direction.EAST, "a uno lo siguen: " + r.mira(c, 0));
            en(el, p.add(4, 0, 0));
            for (int i = 0; i < 10; i++) r.tick(c, List.of(el, otro));
            prueba.assertTrue(r.mira(c, 0) == net.minecraft.core.Direction.WEST, "al otro le dan la espalda, aunque vayan juntos: " + r.mira(c, 0));
        });
    }

    @BeforeBatch(batch = "circulo100") public static void previo100(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo100") public static void posterior100(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo101") public static void previo101(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo101") public static void posterior101(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo102") public static void previo102(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo102") public static void posterior102(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo103") public static void previo103(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo103") public static void posterior103(ServerLevel n) { limpiar(n); }

    private static final List<String> LUCES = List.of("procesional", "0", "-17", "procesional", "17", "-3", "procesional", "-17", "2", "procesional", "0", "18");

    @GameTest(template = "vacio", batch = "circulo104", timeoutTicks = 600)
    public static void laLlamaSoloLlegaSiSeLaPasan(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 10)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Candela k = new Candela();
            k.empezar(c, LUCES);
            prueba.assertTrue(k.arde(c, 0) && !k.arde(c, 1) && !k.arde(c, 3), "solo arde el primero");
            enPie(el, otro);
            en(el, k.pie(0).add(0, 0, -1.5));
            en(otro, k.pie(0).add(2, 0, -1));
            k.tick(c, todos);
            pulsar(c, el);
            prueba.assertTrue(k.portador() == Hermano.de(el) && c.faena(Hermano.de(el)) == null, "la toma quien la pide");
            // uno solo, por deprisa que corra, no llega: quema y se apaga
            float sano = el.getHealth();
            andar(c, k, todos, el, k.pie(1), 0.3);
            prueba.assertTrue(k.prendidos() == 1 && k.apagadas() == 1 && k.portador() == null && el.getHealth() < sano, "solo no se llega");
            prueba.assertValueEqual(animas(prueba, c, "procesional"), 0, "la llama no se queda suelta");
            // entre los dos, pasándosela a mitad de camino, sí
            boolean fin = false;
            for (int i = 0; i < 4000 && !fin; i++) {
                enPie(el, otro);
                ServerPlayer j = k.portador() == null ? el : k.portador() == Hermano.de(el) ? otro : el;
                if (k.portador() == null) for (ServerPlayer x : todos) en(x, k.pie(k.prendidos() - 1).add(0, 0, -1.5));
                else for (ServerPlayer x : todos) {
                    Vec3 v = k.pie(k.prendidos()).subtract(x.position());
                    en(x, x.position().add(v.normalize().scale(Math.min(0.25, v.length()))));
                }
                fin = k.tick(c, todos);
                if (!fin && i % 30 == 5 && c.faena(Hermano.de(j)) != null) pulsar(c, j);
            }
            prueba.assertTrue(fin && k.prendidos() == k.cuantos() && k.apagadas() == 1, "a relevos se encienden todos: " + k.prendidos() + " " + k.apagadas());
            for (int i = 0; i < k.cuantos(); i++) prueba.assertTrue(k.arde(c, i), "arde el " + i);
            k.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null && animas(prueba, c, "procesional") == 0, "y no queda nada a medias");
            // al reiniciar la zona vuelven a estar apagados; si el que la lleva cae o se corta, tampoco queda nada
            Candela otra = new Candela();
            otra.empezar(c, LUCES);
            prueba.assertTrue(otra.arde(c, 0) && !otra.arde(c, 3), "se empieza de nuevo");
            en(otro, otra.pie(0).add(0, 0, -1.5));
            otra.tick(c, todos);
            pulsar(c, otro);
            otra.tick(c, List.of(el));
            prueba.assertTrue(otra.portador() == null && otra.apagadas() == 1, "si se va quien la lleva, se apaga");
            otra.tick(c, todos);
            pulsar(c, otro);
            otra.acabar(c);
            prueba.assertTrue(animas(prueba, c, "procesional") == 0 && c.faena(Hermano.de(el)) == null, "cortada a medias, se recoge");
        });
    }

    private static void pulsar(Circulo c, ServerPlayer j) {
        var f = c.faena(Hermano.de(j));
        if (f != null && f.alcanza(j)) f.alPulsar().accept(j);
    }

    @GameTest(template = "vacio", batch = "circulo105", timeoutTicks = 600)
    public static void lasCelosiasSeEnciendenAlPasar(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", Progreso.leer(datos(Circulos.BASE + 6, 8)), List.of(el, otro));
            Celosias k = new Celosias();
            k.empezar(c, List.of("penitencial", "0", "19"));
            prueba.assertTrue(k.cuantas() >= 10, "hay bastantes: " + k.cuantas());
            en(otro, c.en("tribunal", 0, 0, 0));
            en(el, k.donde(c, 0).add(0, 0, 1.5));
            for (int i = 0; i < 8; i++) k.tick(c, List.of(el, otro));
            prueba.assertTrue(k.alguien(c, 0), "al pasar cerca hay alguien");
            int lejos = 0;
            for (int i = 0; i < k.cuantas(); i++) if (k.donde(c, i).distanceTo(el.position()) > Celosias.CERCA) {
                lejos++;
                prueba.assertFalse(k.alguien(c, i), "y lejos no");
            }
            prueba.assertTrue(lejos > 0, "alguno queda lejos");
            en(el, c.en("tribunal", 0, 0, 0));
            for (int i = 0; i < 8; i++) k.tick(c, List.of(el, otro));
            prueba.assertFalse(k.alguien(c, 0), "al irse, se apaga");
            for (ServerPlayer j : List.of(el, otro)) en(j, k.meta(c, Hermano.de(j)));
            prueba.assertTrue(k.tick(c, List.of(el, otro)), "acaba al llegar los dos");
            k.acabar(c);
        });
    }

    @BeforeBatch(batch = "circulo104") public static void previo104(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo104") public static void posterior104(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo105") public static void previo105(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo105") public static void posterior105(ServerLevel n) { limpiar(n); }

    @BeforeBatch(batch = "circulo106") public static void previo106(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo106") public static void posterior106(ServerLevel n) { limpiar(n); }
    @GameTest(template = "vacio", batch = "circulo106", timeoutTicks = 400)
    public static void laCulpaSoloSeVaSiElOtroSeArrima(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "sexto", 6, "cereria", el, otro);
            List<ServerPlayer> todos = List.of(el, otro);
            EnemigoAbismo e = c.enemigos().get(0);
            c.enemigos().forEach(x -> x.iniciar(EnemigoAbismo.Accion.NINGUNA));
            Culpa k = new Culpa();
            k.empezar(c, List.of("200"));
            ServerPlayer antes = null;
            for (int vez = 0; vez < 2; vez++) {
                enPie(el, otro);
                en(el, c.en("cereria", 0, 0, -12));
                en(otro, c.en("cereria", 0, 0, 8));
                for (int i = 0; i < 400 && k.culpable() == null; i++) k.tick(c, todos);
                ServerPlayer j = k.culpable(), x = j == el ? otro : el;
                prueba.assertTrue(j != null && j != antes, "le cae a uno, y la siguiente vez al otro");
                antes = j;
                Combate.proteger(j, 0);
                float vida = j.getHealth();
                if (vez == 0) {
                    Vec3 p = j.position();
                    e.moveTo(p.x + 3, p.y, p.z);
                    float suya = e.getHealth();
                    en(x, p.add(-1.5, 0, 0));
                    for (int i = 0; i < Culpa.JUNTOS - 2; i++) k.tick(c, todos);
                    prueba.assertTrue(k.culpable() == j && e.getHealth() == suya, "hay que aguantar un momento");
                    for (int i = 0; i < 3; i++) k.tick(c, todos);
                    prueba.assertTrue(k.culpable() == null && e.getHealth() < suya && j.getHealth() == vida, "juntos, la pagan ellos");
                } else {
                    j.setHealth(3);
                    for (int i = 0; i <= Culpa.DURA && k.culpable() == j; i++) k.tick(c, todos);
                    prueba.assertTrue(k.culpable() == null && j.isAlive() && j.getHealth() < 3, "si nadie va, le duele, pero no mata: " + j.getHealth());
                }
            }
            // si uno se va, no se queda nada a medias
            for (int i = 0; i < 400 && k.culpable() == null; i++) { enPie(el, otro); k.tick(c, todos); }
            prueba.assertTrue(k.culpable() != null, "vuelve");
            k.tick(c, List.of(k.culpable()));
            prueba.assertTrue(k.culpable() == null, "sin los dos, se quita");
            k.acabar(c);
        });
    }

    @BeforeBatch(batch = "circulo107") public static void previo107(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo107") public static void posterior107(ServerLevel n) { limpiar(n); }
    @GameTest(template = "vacio", batch = "circulo107", timeoutTicks = 400)
    public static void lasPeleasDeLaCriptaDependenDelVinculo(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            for (int suma : new int[] {0, 10}) {
                Progreso p = Progreso.leer(datos(Circulos.BASE + 6, 9));
                p.anotar(java.util.Map.of(), suma, "prueba");
                Circulo c = circulo(prueba, Circulos.BASE + 6, "sexto", p, List.of(el, otro));
                Automata a = new Automata(c, List.of(el, otro));
                for (int i = 0; i < 3000 && !c.peleando(); i++) a.tick();
                // sin tocar a nadie, sale entera la primera oleada
                for (int i = 0; i < 400; i++) c.tick();
                prueba.assertValueEqual(c.enemigos().size(), 9, "la primera oleada, con " + p.vinculo());
                prueba.assertValueEqual(c.enemigos().stream().anyMatch(e -> e instanceof Relicario), suma > 0, "cada cual, la suya");
                for (int i = 0; i < 2000 && c.peleando(); i++) {
                    c.enemigos().forEach(EnemigoAbismo::discard);
                    c.tick();
                }
                boolean otraMas = false;
                for (int i = 0; i < 200; i++) {
                    c.tick();
                    otraMas |= c.peleando();
                }
                prueba.assertFalse(otraMas, "ganada una, la otra no sale");
            }
        });
    }

    // --- Los jefes menores del sexto -----------------------------------------------------------------

    @BeforeBatch(batch = "circulo108") public static void previo108(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo108") public static void posterior108(ServerLevel n) { limpiar(n); }
    @GameTest(template = "vacio", batch = "circulo108", timeoutTicks = 600)
    public static void soloJuntoALaLlamaNoSeLeCierranLasHeridas(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "sexto", 7, "tribunal", el, otro);
            Inquisidor q = (Inquisidor) c.enemigos().get(0);
            Vec3 o = c.en("tribunal", 0, 0, 0);
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(1, 0, -14));
                en(otro, o.add(-1, 0, -14));
            };
            lejos.run();
            levantar(c);
            avanzar(c, 3);
            // en frío
            q.iniciar(EnemigoAbismo.Accion.NINGUNA);
            float entera = q.getHealth();
            float quita = herir(q, el, 20);
            prueba.assertTrue(quita > 9 && quita < 11 && q.cubierto(el), "duro, la mitad: " + quita);
            for (int i = 0; i < Inquisidor.CIERRA + 5; i++) { lejos.run(); avanzar(c, 1); }
            prueba.assertTrue(q.getHealth() > entera - 0.1F, "y se le cierra");
            // solo enciende el que no ha sido señalado
            java.util.Set<Hermano> encienden = new java.util.HashSet<>();
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null; i++) { lejos.run(); avanzar(c, 1); }
                Hermano h = c.faena(Hermano.SEPULTURERO) != null ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
                prueba.assertTrue(c.faena(h) != null && (c.faena(Hermano.SEPULTURERO) == null || c.faena(Hermano.CAMPANERO) == null), "le toca a uno solo");
                encienden.add(h);
                ServerPlayer j = Hermano.de(el) == h ? el : otro;
                Vec3 p = c.faena(h).donde();
                prueba.assertTrue(q.getTarget() != j, "y él va a por el otro");
                c.faena(h).alPulsar().accept(j);
                prueba.assertTrue(c.faena(h) == null, "encendido");
                q.iniciar(EnemigoAbismo.Accion.NINGUNA);
                q.teleportTo(p.x + 2, p.y, p.z);
                avanzar(c, 2);
                prueba.assertTrue(q.blando() && !q.cubierto(j), "junto a la llama se ablanda");
                q.iniciar(EnemigoAbismo.Accion.NINGUNA);
                float antes = q.getHealth();
                prueba.assertTrue(herir(q, j, 20) > 19, "le entra entero");
                q.teleportTo(o.x, o.y, o.z);
                for (int i = 0; i < 260; i++) {
                    lejos.run();
                    if (q.blando() && i > 30) q.teleportTo(o.x, o.y, o.z);
                    avanzar(c, 1);
                }
                prueba.assertTrue(q.getHealth() < antes - 19 && !q.blando(), "y no se le cierra, aunque se enfríe: " + q.blando());
            }
            prueba.assertValueEqual(encienden.size(), 2, "se turnan");
            // segunda fase: el molde
            q.iniciar(EnemigoAbismo.Accion.NINGUNA);
            q.setHealth(1);
            c.tick();
            prueba.assertValueEqual(q.fase(), 2, "cambia de fase");
            boolean sale = false, cuaja = false;
            for (int vez = 0; vez < 2; vez++) {
                ServerPlayer preso = null;
                for (int i = 0; i < 3000 && preso == null; i++) {
                    enPie(el, otro);
                    Vec3 f = Vec3.directionFromRotation(0, q.yBodyRot).scale(3.5);
                    en(el, q.position().add(f));
                    en(otro, q.position().add(f).add(0.5, 0, 0));
                    if (q.sePuedeRematar()) q.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    avanzar(c, 1);
                    preso = Rastrero.sujeto(el) ? el : Rastrero.sujeto(otro) ? otro : null;
                }
                prueba.assertTrue(preso != null, "mete a uno en el molde");
                ServerPlayer suelto = preso == el ? otro : el;
                enPie(el, otro);
                en(suelto, o.add(14, 0, 0));
                int tarda = 0;
                for (; tarda < 400 && Rastrero.sujeto(preso); tarda++) {
                    if (vez == 0) {
                        if (c.faena(Hermano.de(preso)) != null) c.faena(Hermano.de(preso)).alPulsar().accept(preso);
                        if (c.faena(Hermano.de(suelto)) != null) c.faena(Hermano.de(suelto)).alPulsar().accept(suelto);
                    }
                    avanzar(c, 1);
                }
                if (vez == 0) sale = tarda < 60 && preso.getHealth() == preso.getMaxHealth() && q.blando();
                else cuaja = tarda > 180 && preso.getHealth() < preso.getMaxHealth();
                prueba.assertTrue(!Rastrero.sujeto(preso) && preso.isAlive(), "y queda libre");
            }
            prueba.assertTrue(sale && cuaja, "se le saca entre los dos, y si no, le duele: " + sale + cuaja);
            q.iniciar(EnemigoAbismo.Accion.NINGUNA);
            q.setHealth(1);
            int almas = Almas.de(el);
            prueba.assertTrue(rematarEscena(c, q, el, otro), "la escena se juega entera");
            for (int i = 0; i < 200 && c.peleando(); i++) avanzar(c, 1);
            prueba.assertTrue(!c.peleando() && q.isRemoved() && Almas.de(el) > almas, "y la pelea se da por ganada");
            for (int i = 0; i < 5; i++) c.tick();
            int cirios = 0;
            for (int x : new int[] {-8, 8}) for (int z : new int[] {-7, 7}) if (c.mundo().getBlockState(net.minecraft.core.BlockPos.containing(o.add(x, 0.2, z))).is(com.nueveabismos.Registros.CIRIO.get())) cirios++;
            prueba.assertValueEqual(cirios, 0, "sin cirios de más");
            prueba.assertTrue(c.mundo().getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, new AABB(o, o).inflate(20), d -> !d.isRemoved()).isEmpty(), "ni restos del molde");
        });
    }

    @BeforeBatch(batch = "circulo109") public static void previo109(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo109") public static void posterior109(ServerLevel n) { limpiar(n); }
    @GameTest(template = "vacio", batch = "circulo109", timeoutTicks = 600)
    public static void seLosCallaEnOrdenYPorTurnos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "sexto", 13, "coro", el, otro);
            List.copyOf(c.enemigos()).forEach(net.minecraft.world.entity.Entity::discard);
            c.reiniciarZona();
            c.saltarAPelea("voces");
            for (int i = 0; i < 400 && c.enemigos().size() < Voz.CUANTAS; i++) c.tick();
            prueba.assertValueEqual(c.enemigos().size(), Voz.CUANTAS, "salen los cuatro");
            for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
            levantar(c);
            List<Voz> todas = c.enemigos().stream().map(e -> (Voz) e).toList();
            c.tick();
            prueba.assertValueEqual(todas.stream().map(Voz::cual).distinct().count(), 4L, "cada uno, distinto");
            Voz jefe = todas.stream().filter(v -> !v.esCopia()).findFirst().orElseThrow();
            Vec3 o = c.en("coro", 0, 0, 0);
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(3, 0, -14));
                en(otro, o.add(-3, 0, -14));
            };
            lejos.run();
            todas.forEach(v -> v.iniciar(EnemigoAbismo.Accion.NINGUNA));
            prueba.assertTrue(herir(todas.get(1), el, 20) < 7, "arropados, apenas");
            for (int fase = 1; fase <= 2; fase++) {
                if (fase == 2) {
                    todas.forEach(v -> v.iniciar(EnemigoAbismo.Accion.NINGUNA));
                    jefe.setHealth(1);
                    c.tick();
                    prueba.assertValueEqual(jefe.fase(), 2, "cambia de fase");
                }
                boolean canta = false;
                for (int i = 0; i < 2500 && !canta; i++) {
                    lejos.run();
                    todas.forEach(v -> { if (v.sePuedeRematar() || v.estaAtacando()) v.iniciar(EnemigoAbismo.Accion.NINGUNA); });
                    avanzar(c, 1);
                    canta = todas.stream().anyMatch(Voz::cantando);
                }
                prueba.assertTrue(canta, "empiezan la pieza");
                int cuantas = (int) todas.stream().filter(Voz::cantando).count();
                prueba.assertValueEqual(cuantas, fase == 1 ? 3 : 4, "en la primera sobra uno");
                prueba.assertTrue(herir(todas.stream().filter(Voz::callada).findFirst().orElse(todas.get(0)), el, 20) == 0, "cantando no se les hiere");
                todas.forEach(Voz::gastarToque);
                // a ciegas: se prueba con cada uno y con cada hermano hasta dar; el que toca calla
                ServerPlayer antes = null;
                List<Voz> orden = new java.util.ArrayList<>();
                for (int vuelta = 0; vuelta < 60 && todas.stream().noneMatch(Voz::sePuedeRematar); vuelta++) {
                    lejos.run();
                    for (int i = 0; i < 13; i++) avanzar(c, 1);
                    boolean acierta = false;
                    // primero, lo que ya se sabe
                    int van = (int) todas.stream().filter(Voz::callada).count() - (4 - cuantas);
                    List<Voz> pruebo = van < orden.size() ? List.of(orden.get(van)) : todas.stream().filter(Voz::cantando).filter(v -> !orden.contains(v)).toList();
                    Voz v = pruebo.get(vuelta % pruebo.size());
                    for (ServerPlayer j : List.of(el, otro)) {
                        if (acierta || !v.cantando()) continue;
                        enPie(el, otro);
                        herir(v, j, 5);
                        c.tick();
                        if (v.callada() || v.sePuedeRematar()) {
                            acierta = true;
                            if (van >= orden.size()) orden.add(v);
                            if (van > 0) prueba.assertTrue(j != antes, "nunca el mismo dos veces seguidas");
                            antes = j;
                        }
                    }
                }
                prueba.assertTrue(todas.stream().allMatch(Voz::sePuedeRematar), "callados todos en su orden, se quedan sin voz (" + orden.size() + ")");
                prueba.assertTrue(herir(todas.get(2), otro, 20) > 19, "y entonces duele");
            }
            // si tardan, lo pagan
            todas.forEach(v -> v.iniciar(EnemigoAbismo.Accion.NINGUNA));
            boolean duele = false, empezo = false;
            for (int i = 0; i < 2500 && !duele; i++) {
                if (!empezo) lejos.run();
                else {
                    en(el, o.add(3 + i / 8 % 8, 0, -14));
                    en(otro, o.add(-3 - i / 8 % 8, 0, -14));
                }
                todas.forEach(v -> { if (v.estaAtacando()) v.iniciar(EnemigoAbismo.Accion.NINGUNA); });
                avanzar(c, 1);
                boolean canta = todas.stream().anyMatch(Voz::cantando);
                duele = empezo && !canta && el.getHealth() < el.getMaxHealth();
                empezo |= canta;
            }
            prueba.assertTrue(duele && el.isAlive() && otro.isAlive(), "si se acaba la pieza, duele, pero no mata");
            todas.forEach(v -> v.iniciar(EnemigoAbismo.Accion.NINGUNA));
            jefe.setHealth(1);
            prueba.assertTrue(rematarEscena(c, jefe, el, otro), "la escena se juega entera");
            for (int i = 0; i < 200 && c.peleando(); i++) avanzar(c, 1);
            prueba.assertTrue(!c.peleando() && todas.stream().noneMatch(Voz::isAlive), "y caen juntos");
        });
    }

    // --- El jefe del sexto ------------------------------------------------------------------------------

    private static final int ALTAR = 15;
    private static Papa papa(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Papa).map(e -> (Papa) e).findFirst().orElseThrow(); }
    private static void pide(ServerPlayer j, com.nueveabismos.combate.Paquetes.Tipo t) { Combate.recibir(j, new com.nueveabismos.combate.Paquetes.Accion(t, 0, 0)); }

    private static void aFase(GameTestHelper prueba, Circulo c, Papa p, int fase, ServerPlayer el, ServerPlayer otro) {
        while (p.fase() < fase) {
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            c.tick();
            hasta(c, 80, el, otro, () -> {}, () -> p.accion() != EnemigoAbismo.Accion.CAMBIAR);
        }
        prueba.assertValueEqual(p.fase(), fase, "cambia de fase");
    }

    @GameTest(template = "vacio", batch = "circulo110", timeoutTicks = 900)
    public static void loProhibidoSoloSeRompePecandoLosDosALaVez(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "sexto", ALTAR, "altar_mayor", el, otro);
            levantar(c);
            Papa p = papa(c);
            empuna(el, Arma.SEGADORA);
            empuna(otro, Arma.BADAJO);
            // sin que pegue: aquí se mira lo que hace la prohibición
            Runnable cerca = () -> {
                if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, p.position().add(-4, 0, -3));
                en(otro, p.position().add(4, 0, -3));
            };
            java.util.function.BiConsumer<ServerPlayer, Integer> peca = (j, que) -> {
                if (que == 0) pide(j, com.nueveabismos.combate.Paquetes.Tipo.LIGERO);
                else if (que == 1) j.setSprinting(true);
                else pide(j, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO);
            };
            Runnable quietos = () -> { for (ServerPlayer j : List.of(el, otro)) { pide(j, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_FIN); Combate.detener(j); j.setSprinting(false); } };
            for (int que = 0; que < 3; que++) {
                prueba.assertTrue(hasta(c, 700, el, otro, cerca, () -> p.cubierto(el)), "prohíbe algo, la " + que);
                hasta(c, 20, el, otro, cerca, () -> false);
                prueba.assertTrue(herir(p, el, 20) < 7, "y mientras vale, se cubre");
                Vec3 o = p.position();
                // uno solo: se quema y no muere
                peca.accept(el, que);
                boolean dolio = false;
                for (int i = 0; i < 40 && !dolio; i++) {
                    cerca.run();
                    el.setHealth(3);
                    avanzar(c, 1);
                    dolio = el.getHealth() < 3;
                }
                prueba.assertTrue(dolio && !Caidos.caido(el) && p.cubierto(el), "pecar solo quema, y no sirve, la " + que + ": " + el.getHealth());
                quietos.run();
                hasta(c, 36, el, otro, cerca, () -> false);
                // fuera de su círculo no vale
                peca.accept(el, que);
                peca.accept(otro, que);
                hasta(c, 6, el, otro, () -> { en(el, o.add(-12, 0, -3)); en(otro, o.add(12, 0, -3)); }, () -> false);
                prueba.assertTrue(p.cubierto(el), "ni fuera del círculo, la " + que);
                quietos.run();
                hasta(c, 34, el, otro, cerca, () -> false);
                // con el retraso que haya entre los dos
                peca.accept(el, que);
                hasta(c, 18, el, otro, cerca, () -> false);
                peca.accept(otro, que);
                prueba.assertTrue(hasta(c, 4, el, otro, cerca, p::abierto), "los dos a la vez, sí, la " + que);
                prueba.assertTrue(!p.cubierto(el) && herir(p, el, 20) >= 19 && el.getHealth() == el.getMaxHealth(), "y nadie se quema");
                quietos.run();
            }
            // a la que nadie desobedece, sale ganando
            prueba.assertTrue(hasta(c, 700, el, otro, cerca, () -> p.cubierto(el)), "vuelve a prohibir");
            float vida = p.getHealth();
            boolean dolio = false;
            for (int i = 0; i < 300 && !dolio; i++) {
                cerca.run();
                otro.setHealth(4);
                enPie(el);
                avanzar(c, 1);
                dolio = otro.getHealth() < 4;
            }
            prueba.assertTrue(dolio && !Caidos.caido(otro) && p.getHealth() > vida && !p.cubierto(el), "obedecer también cuesta: " + otro.getHealth());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo111", timeoutTicks = 900)
    public static void elHumoSoloTieneCuerpoConLumbreYUnAnima(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 6, "sexto", ALTAR, "altar_mayor", el, otro);
            levantar(c);
            Papa p = papa(c);
            empuna(el, Arma.FAROL);
            empuna(otro, Arma.ARCO);
            Runnable solos = () -> { for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e != p) e.discard(); };
            aFase(prueba, c, p, 2, el, otro);
            Vec3 lejos = c.en("altar_mayor", 0, 0, -26);
            Runnable aparte = () -> { solos.run(); en(el, lejos); en(otro, lejos); };
            prueba.assertTrue(hasta(c, 60, el, otro, aparte, p::oculto), "se deshace");
            prueba.assertTrue(herir(p, el, 50) == 0, "y al humo no se le hiere");
            hasta(c, 3, el, otro, aparte, () -> false);
            for (int vez = 0; vez < 5; vez++) {
                int i = Automata.brasero(c), mal = (i + 1) % 4;
                BlockPos b = Automata.brasero(c, i), otroB = Automata.brasero(c, mal);
                java.util.function.Predicate<BlockPos> arde = q -> c.mundo().getBlockState(q.offset(c.origen())).getValue(com.nueveabismos.juego.Brasero.ENCENDIDO);
                c.flecha(otroB);
                prueba.assertFalse(arde.test(otroB), "ese no era");
                c.flecha(b);
                prueba.assertTrue(arde.test(b), "se enciende el que brilla");
                if (vez == 0) {
                    prueba.assertTrue(hasta(c, 600, el, otro, aparte, () -> !arde.test(b)), "y al rato se apaga");
                    prueba.assertTrue(p.deshecho(), "sin ánima no hay cuerpo");
                    // el humo, encima de ella, la espanta
                    Vec3 casa = Automata.anima(c);
                    en(el, casa.add(4, 0, 0));
                    p.setPos(lejos);
                    for (int k = 0; k < 30; k++) { solos.run(); enPie(el, otro); en(otro, lejos); avanzar(c, 1); }
                    prueba.assertTrue(Automata.anima(c).distanceTo(casa) > 1, "sigue al Farol: " + Automata.anima(c).distanceTo(casa));
                    p.setPos(Automata.anima(c));
                    avanzar(c, 1);
                    prueba.assertTrue(Automata.anima(c).distanceTo(casa) < 0.5, "y si la alcanza el humo, vuelve a empezar");
                    c.flecha(b);
                }
                float vida = p.getHealth();
                Vec3 meta = Automata.alPie(c, i);
                Vec3[] va = {Automata.anima(c)};
                p.setPos(lejos);
                prueba.assertTrue(hasta(c, 400, el, otro, () -> {
                    solos.run();
                    en(otro, lejos);
                    Vec3 v = meta.subtract(va[0]);
                    if (v.length() > 0.3) va[0] = va[0].add(v.normalize().scale(Math.min(v.length(), 0.18)));
                    en(el, va[0]);
                }, () -> !p.deshecho()), "con las dos cosas, vuelve a tener cuerpo, la " + vez + ": " + Automata.anima(c).subtract(meta));
                prueba.assertTrue(p.getHealth() < vida && !arde.test(b) && p.abierto(), "y le cuesta");
                hasta(c, 30, el, otro, aparte, () -> !p.surgiendo());
                prueba.assertTrue(herir(p, el, 20) >= 19, "y se le puede herir");
                hasta(c, 1200, el, otro, () -> { aparte.run(); if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA); }, p::oculto);
                prueba.assertTrue(p.oculto(), "hasta que se deshace otra vez");
            }
            // ahoga, pero no mata
            for (int i = 0; i < 45; i++) {
                solos.run();
                el.setHealth(3);
                en(otro, lejos);
                en(el, p.position());
                avanzar(c, 1);
            }
            prueba.assertTrue(!Caidos.caido(el) && el.getHealth() <= 3, "el humo no mata: " + el.getHealth());
            aFase(prueba, c, p, 3, el, otro);
            prueba.assertTrue(!p.deshecho() && figuras(c, "altar_mayor") == 0, "y al pasar de fase no queda ánima: " + figuras(c, "altar_mayor"));
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo112", timeoutTicks = 900)
    public static void elAbsueltoAmparaAlMalditoYElMalditoLoHiere(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = new java.util.ArrayList<>(List.of(el, otro));
            Circulo c = enPelea(prueba, 6, "sexto", ALTAR, "altar_mayor", el, otro);
            levantar(c);
            Papa p = papa(c);
            aFase(prueba, c, p, 3, el, otro);
            Runnable lejos = () -> {
                if (p.accion() != EnemigoAbismo.Accion.NINGUNA) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, c.en("altar_mayor", -10, 0, -20));
                en(otro, c.en("altar_mayor", 10, 0, -20));
            };
            Hermano[] orden = {Hermano.SEPULTURERO, Hermano.CAMPANERO, Hermano.SEPULTURERO};
            for (Hermano h : orden) {
                ServerPlayer malo = h == Hermano.SEPULTURERO ? el : otro, bueno = malo == el ? otro : el;
                prueba.assertTrue(hasta(c, 340, el, otro, lejos, () -> Automata.maldito(c) == h), "le toca a " + h);
                lejos.run();
                prueba.assertTrue(p.pena(malo) == 2 && p.pena(bueno) == 0, "a uno el doble y a otro nada");
                prueba.assertTrue(p.cubierto(bueno) && !p.cubierto(malo) && herir(p, bueno, 20) < 10 && herir(p, malo, 20) >= 19, "y solo el maldito le hace daño");
                bueno.setHealth(bueno.getMaxHealth());
                bueno.invulnerableTime = 0;
                p.castigar(bueno, 8);
                prueba.assertTrue(bueno.getHealth() == bueno.getMaxHealth(), "al absuelto no le duele");
                malo.setHealth(malo.getMaxHealth());
                malo.invulnerableTime = 0;
                p.castigar(malo, 14);
                prueba.assertTrue(malo.getHealth() > 0 && !Caidos.caido(malo), "ni entero cae el maldito de un golpe: " + malo.getHealth());
                en(bueno, malo.position().add(2, 0, 0));
                prueba.assertTrue(p.pena(malo) == Papa.AMPARADO, "con su hermano al lado, la mitad");
            }
            // con uno en el suelo no juzga a nadie
            el.invulnerableTime = 0;
            el.hurt(el.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(el), "cae uno");
            avanzar(c, 2);
            prueba.assertTrue(p.pena(otro) == 1 && !p.cubierto(otro), "si cae uno, el otro puede defenderse");
            Caidos.ponerEnPie(el);
            enPie(el, otro);
            hasta(c, 60, el, otro, lejos, () -> Automata.maldito(c) != null);
            prueba.assertTrue(Automata.maldito(c) != null, "y al levantarse, sigue juzgando");
            hasta(c, 60, el, otro, lejos, () -> p.accion() == EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO && p.pena(el) == 1 && p.pena(otro) == 1, "se rinde: " + p.accion());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && figuras(c, "altar_mayor") == 0, "al reiniciar no queda nada");
        });
    }

    @BeforeBatch(batch = "circulo110") public static void previo110(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo110") public static void posterior110(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo111") public static void previo111(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo111") public static void posterior111(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo112") public static void previo112(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo112") public static void posterior112(ServerLevel n) { limpiar(n); }

    // --- El séptimo círculo ----------------------------------------------------------------------------

    private static boolean cuajada(Circulo c, Vec3 p) { return cuajo(c, p, Registros.COSTRA.get()) || cuajo(c, p, Registros.COSTRAVIVA.get()); }
    private static boolean cuajo(Circulo c, Vec3 p, net.minecraft.world.level.block.Block b) { return c.mundo().getBlockState(BlockPos.containing(p).below(2)).is(b); }
    /** La casilla que hierve bajo ese punto de la sala, como la da una flecha. */
    private static BlockPos hierve(Circulo c, Vec3 p) { return BlockPos.containing(p).below(2).subtract(c.origen()); }

    @GameTest(template = "vacio", batch = "circulo113", timeoutTicks = 600)
    public static void laFlechaCuajaLoQueHierveYElSepultureroLoAsienta(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 1)), List.of(el, otro));
            Partida.usar(c);
            List<ServerPlayer> todos = List.of(el, otro);
            for (int i = 0; i < 3; i++) c.tick();
            // una flecha de verdad, tirada desde la orilla hacia abajo
            en(otro, c.en("vado", 0, 0, -14));
            var f = Registros.PROYECTIL.get().create(c.mundo());
            f.lanzar(otro, Movimiento.ARCO1, com.nueveabismos.entidad.Proyectil.Clase.FLECHA, new Vec3(0, -0.45, 1));
            for (int i = 0; i < 20 && !f.isRemoved(); i++) f.tick();
            boolean hay = false;
            for (int z = -12; z <= 4; z++) hay |= cuajada(c, c.en("vado", 0, 0, z));
            prueba.assertTrue(f.isRemoved() && hay, "donde cae la flecha se cuaja");
            c.reiniciarZona();
            for (int z = -12; z <= 4; z++) prueba.assertFalse(cuajada(c, c.en("vado", 0, 0, z)), "al reiniciar no queda nada");

            Ceniza a = new Ceniza();
            a.empezar(c, List.of("vado", "0", "15"));
            Vec3 uno = c.en("vado", 0, 0, -9), dos = c.en("vado", 0, 0, -4), tres = c.en("vado", 0, 0, 1), cuatro = c.en("vado", 0, 0, 6);
            en(el, c.en("vado", 0, 0, -15));
            en(otro, c.en("vado", 0, 0, -15));
            a.flecha(c, hierve(c, uno));
            prueba.assertTrue(cuajada(c, uno) && !c.fuera(otro), "se puede pisar");
            for (int i = 0; i < Ceniza.VIDA - 1; i++) a.tick(c, todos);
            prueba.assertTrue(cuajo(c, uno, Registros.COSTRAVIVA.get()), "avisa antes de ceder");
            a.tick(c, todos);
            prueba.assertTrue(!cuajada(c, uno) && a.cuantas() == 0, "y cede");
            en(otro, uno.add(0, -2, 0));
            prueba.assertTrue(c.fuera(otro), "quien cae vuelve a su punto");
            // la asienta el sepulturero, y solo una vez
            a.flecha(c, hierve(c, uno));
            en(el, uno);
            en(otro, c.en("vado", 0, 0, -15));
            a.tick(c, todos);
            var asienta = c.faena(Hermano.SEPULTURERO);
            prueba.assertTrue(asienta != null && c.faena(Hermano.CAMPANERO) == null && asienta.alcanza(el), "se le señala a él");
            asienta.alPulsar().accept(el);
            asienta.alPulsar().accept(el);
            a.tick(c, todos);
            prueba.assertTrue(a.firme(0) && c.faena(Hermano.SEPULTURERO) == null, "asentada");
            for (int i = 0; i < Ceniza.VIDA + Ceniza.ASENTADA - 3; i++) a.tick(c, todos);
            prueba.assertTrue(cuajada(c, uno), "dura más");
            a.tick(c, todos);
            prueba.assertFalse(cuajada(c, uno), "pero no para siempre");
            // con la cuarta cede la más vieja en la que no haya nadie
            for (Vec3 p : List.of(uno, dos, tres)) a.flecha(c, hierve(c, p));
            a.flecha(c, BlockPos.containing(c.en("vado", 0, 0, 15)).below(2).subtract(c.origen()));
            prueba.assertValueEqual(a.cuantas(), Ceniza.TOPE, "en tierra firme no cuaja nada");
            en(el, uno);
            a.flecha(c, hierve(c, cuatro));
            prueba.assertTrue(cuajada(c, uno) && !cuajada(c, dos) && cuajada(c, tres) && cuajada(c, cuatro), "no se le quita el suelo a nadie");
            a.acabar(c);
            for (Vec3 p : List.of(uno, dos, tres, cuatro)) prueba.assertFalse(cuajada(c, p), "no queda ninguna");
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null, "ni la tarea");

            // con borbotones revienta una, salvo que la asienten
            Ceniza b = new Ceniza();
            b.empezar(c, List.of("vado", "0", "15", "borbotones"));
            en(el, c.en("vado", 0, 0, -15));
            for (int i = 0; i < Ceniza.CADA - 10; i++) b.tick(c, todos);
            b.flecha(c, hierve(c, uno));
            for (int i = 0; i < 12; i++) b.tick(c, todos);
            prueba.assertTrue(b.hierve(0) && cuajo(c, uno, Registros.COSTRAVIVA.get()), "avisa");
            for (int i = 0; i < Ceniza.HIERVE; i++) b.tick(c, todos);
            prueba.assertFalse(cuajada(c, uno), "y revienta");
            b.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo114", timeoutTicks = 600)
    public static void loQueCorrePorLasCallesAvisaYSeEsquivaEnUnHueco(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 3)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            Embestida e = new Embestida();
            e.empezar(c, List.of("calles", "0", "28"));
            // uno en medio de la calle del centro, el otro en un hueco de esa misma
            en(el, c.en("calles", 0, 0, 1));
            en(otro, c.en("calles", 4, 0, 0));
            enPie(el, otro);
            float sano = el.getHealth(), entero = otro.getHealth();
            for (int i = 0; i < Embestida.CADA; i++) e.tick(c, todos);
            prueba.assertTrue(e.calle() == 1 && e.avisa(), "viene por la suya: " + e.calle());
            for (int i = 0; i < Embestida.AVISO - 1; i++) e.tick(c, todos);
            prueba.assertTrue(el.getHealth() == sano, "primero avisa");
            for (int i = 0; i < 70; i++) e.tick(c, todos);
            prueba.assertTrue(el.getHealth() < sano && !Caidos.caido(el), "arrolla a quien no se aparta");
            prueba.assertTrue(otro.getHealth() == entero, "en el hueco no llega");
            prueba.assertTrue(e.calle() < 0, "y se va");
            // fuera de las calles no viene por nadie
            en(el, c.en("calles", 9, 0, 8));
            en(otro, c.en("calles", -9, 0, 8));
            for (int i = 0; i < Embestida.CADA * 2; i++) {
                e.tick(c, todos);
                prueba.assertTrue(e.calle() < 0, "en las travesías están a salvo");
            }
            en(el, c.en("calles", 1, 0, 28));
            en(otro, c.en("calles", -1, 0, 28));
            prueba.assertTrue(e.tick(c, todos), "se acaba al llegar los dos");
        });
    }

    @GameTest(template = "vacio", batch = "circulo115", timeoutTicks = 600)
    public static void lasRamasSeApartanSiNadieLasTocaYRecuerdanSiLasCortan(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            List<ServerPlayer> todos = List.of(el, otro);
            List<String> tres = List.of("rama_uno", "rama_dos", "rama_tres");
            for (int vez = 0; vez < 2; vez++) {
                Progreso p = Progreso.leer(datos(Circulos.BASE + 7, 6));
                Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", p, todos);
                Ramas r = new Ramas();
                r.empezar(c, tres);
                for (int k = 0; k < 3; k++) {
                    Vec3 m = r.meta(c, Hermano.SEPULTURERO);
                    en(el, m.add(1, 0, 0));
                    en(otro, m.add(-1, 0, 0));
                    // moviéndose no hacen nada
                    for (int i = 0; i < Ramas.PACIENCIA * 2; i++) {
                        en(el, m.add(i % 2, 0, 0));
                        r.tick(c, todos);
                    }
                    prueba.assertFalse(c.abierta(tres.get(k)), "con prisa no se abren");
                    if (vez == 1 && k == 1) {
                        // a golpes: el gesto tiene que empezar de nuevo cada vez
                        empuna(otro, Arma.BADAJO);
                        for (int i = 0; i < Ramas.GOLPES && r.cual() == k; i++) {
                            en(otro, m.add(-1, 0, 0));
                            pide(otro, com.nueveabismos.combate.Paquetes.Tipo.LIGERO);
                            r.tick(c, todos);
                            Combate.detener(otro);
                            r.tick(c, todos);
                        }
                        prueba.assertValueEqual(p.decision(Ramas.DECISION), "cortadas", "queda apuntado");
                    } else for (int i = 0; i < Ramas.PACIENCIA + 3 && r.cual() == k; i++) r.tick(c, todos);
                    prueba.assertTrue(r.cual() == k + 1 && c.abierta(tres.get(k)), "se abre la " + k);
                }
                prueba.assertTrue(r.tick(c, todos), "y se acaba");
                prueba.assertValueEqual(p.decision(Ramas.DECISION), vez == 0 ? "respetadas" : "cortadas", "lo que se recuerda");
            }
        });
    }

    @GameTest(template = "vacio", batch = "circulo116", timeoutTicks = 600)
    public static void cadaUnoVeLasFloresDelOtroYLasDejanJuntos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 9)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Flores a = new Flores();
            a.empezar(c, List.of("apartado", "0", "2", "apartado", "-14", "-4", "apartado", "14", "2", "apartado", "9", "-11", "apartado", "-8", "-12"));
            a.tick(c, todos);
            Hermano sep = Hermano.SEPULTURERO, cam = Hermano.CAMPANERO;
            prueba.assertTrue(a.ve(cam, sep) && a.ve(sep, cam) && !a.ve(sep, sep) && !a.ve(cam, cam), "cada uno ve la del otro");
            // la del hermano no se puede coger
            en(el, a.flor(cam));
            prueba.assertFalse(c.faena(sep).alcanza(el), "la que ve no es la suya");
            en(el, a.flor(sep));
            prueba.assertTrue(c.faena(sep).alcanza(el), "en la suya, sí");
            // pulsar dos veces seguidas no se lleva la siguiente, que está lejos
            var f = c.faena(sep);
            f.alPulsar().accept(el);
            prueba.assertTrue(a.lleva(sep) == 1 && a.lleva(cam) == 0 && !c.faena(sep).alcanza(el), "va una");
            // a quien tarda le acaba brillando la suya
            for (int i = 0; i < Flores.PACIENCIA; i++) a.tick(c, todos);
            prueba.assertTrue(a.ve(cam, cam), "tras mucho buscar, también la ve");
            for (ServerPlayer j : todos) while (a.flor(Hermano.de(j)) != null) {
                en(j, a.flor(Hermano.de(j)));
                c.faena(Hermano.de(j)).alPulsar().accept(j);
            }
            for (ServerPlayer j : todos) {
                prueba.assertFalse(a.tick(c, todos), "falta dejarlas");
                en(j, c.en("apartado", 0, 0, 2));
                var d = c.faena(Hermano.de(j));
                prueba.assertTrue(d.alcanza(j) && d.marcada(), "al pie del árbol");
                d.alPulsar().accept(j);
            }
            prueba.assertTrue(a.tick(c, todos) && c.faena(sep) == null && c.faena(cam) == null, "se acaba con las de los dos");
        });
    }

    @GameTest(template = "vacio", batch = "circulo117", timeoutTicks = 600)
    public static void laSierraDeDosVaPorTurnosYElMastilHaceDePuente(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 11)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Vec3 foso = c.en("serreria", 0, -1, 12);
            prueba.assertTrue(c.mundo().getBlockState(BlockPos.containing(foso)).isAir(), "el foso está abierto");
            Tronzador t = new Tronzador();
            t.empezar(c, List.of("mastil_seco", "serreria", "0", "5"));
            en(el, t.meta(c, Hermano.SEPULTURERO));
            en(otro, c.en("serreria", -4, 0, -10));
            for (int i = 0; i < 10; i++) t.tick(c, todos);
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            prueba.assertValueEqual(t.corte(), 0, "uno solo no puede");
            en(otro, t.meta(c, Hermano.CAMPANERO));
            // tira quien no le toca: se atasca, y mientras no corta nadie
            c.faena(Hermano.CAMPANERO).alPulsar().accept(otro);
            prueba.assertTrue(t.atascada(), "a destiempo se atasca");
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(el);
            prueba.assertValueEqual(t.corte(), 0, "atascada no corta");
            for (int i = 0; i < Tronzador.ATASCO; i++) t.tick(c, todos);
            prueba.assertFalse(t.atascada(), "se suelta sola");
            int tirones = 0;
            while (!t.cayendo() && tirones < 60) {
                ServerPlayer j = t.toca() == Hermano.SEPULTURERO ? el : otro;
                Hermano h = Hermano.de(j);
                c.faena(h).alPulsar().accept(j);
                // un dedo nervioso no la atasca
                if (!t.cayendo()) c.faena(h).alPulsar().accept(j);
                prueba.assertFalse(t.atascada(), "pulsar dos veces seguidas se perdona");
                tirones++;
                for (int i = 0; i < 12; i++) t.tick(c, todos);
            }
            prueba.assertTrue(t.cayendo() && tirones < Tronzador.CORTE, "a compás corta más: " + tirones);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "ya no hay nada que tirar");
            for (int i = 0; i < 50; i++) { c.tick(); }
            prueba.assertTrue(t.tick(c, todos) && c.abierta("mastil_seco"), "ha caído");
            prueba.assertFalse(c.mundo().getBlockState(BlockPos.containing(foso)).isAir(), "y se puede pisar sobre el foso");
            t.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo118", timeoutTicks = 600)
    public static void deLasFlechasTapanLosEscudosYElHermanoEnGuardia(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 14)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            List<String> tres = List.of("estacada_uno", "estacada_dos", "estacada_tres");
            Saetas a = new Saetas();
            a.empezar(c, List.of("carga", "0", "30", "estacada_uno", "estacada_dos", "estacada_tres"));
            // uno al raso; el otro, con el escudo clavado entre él y las flechas
            en(el, c.en("carga", 0, 0, -28));
            for (int i = 0; i < Saetas.CADA && !a.avisa(); i++) a.tick(c, todos);
            en(otro, c.en("carga", 5 - a.lado(), 0, -24));
            enPie(el, otro);
            float sano = el.getHealth(), entero = otro.getHealth();
            prueba.assertTrue(a.cubierto(c, otro, todos) && !a.cubierto(c, el, todos), "tapa por ese lado");
            en(otro, c.en("carga", 5 + a.lado(), 0, -24));
            prueba.assertFalse(a.cubierto(c, otro, todos), "y por el otro no");
            en(otro, c.en("carga", 5 - a.lado(), 0, -24));
            while (!a.llueven()) a.tick(c, todos);
            prueba.assertTrue(el.getHealth() == sano, "primero avisa");
            while (a.llueven()) a.tick(c, todos);
            prueba.assertTrue(el.getHealth() < sano && !Caidos.caido(el), "hieren a quien está al raso");
            prueba.assertTrue(otro.getHealth() == entero, "a cubierto no llegan");
            // la guardia de uno tapa a los dos, si van juntos
            enPie(el, otro);
            sano = el.getHealth();
            entero = otro.getHealth();
            en(el, c.en("carga", 0, 0, -28));
            en(otro, c.en("carga", 1.5, 0, -28));
            empuna(otro, Arma.BADAJO);
            pide(otro, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO);
            while (!a.llueven()) a.tick(c, todos);
            while (a.llueven()) a.tick(c, todos);
            prueba.assertTrue(el.getHealth() == sano && otro.getHealth() == entero, "en guardia no pasa ninguna");
            en(el, c.en("carga", 6, 0, -28));
            prueba.assertFalse(a.cubierto(c, el, todos) && a.cubierto(c, otro, todos), "lejos de él, ya no");
            Combate.detener(otro);
            // las estacadas, por turnos
            for (int k = 0; k < 3; k++) {
                Hermano h = a.turno(), no = h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO;
                ServerPlayer j = Hermano.de(el) == h ? el : otro;
                prueba.assertTrue(h == (k % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO) && c.faena(no) == null, "le toca a uno");
                for (int i = 0; i < 600 && a.cual() == k; i++) {
                    en(j, a.meta(c, h));
                    en(j == el ? otro : el, c.en("carga", 0, 0, -28));
                    enPie(el, otro);
                    var f = c.faena(h);
                    if (i % 6 == 0) f.alPulsar().accept(j);
                    a.tick(c, todos);
                }
                prueba.assertTrue(a.cual() == k + 1 && c.abierta(tres.get(k)), "se aparta la " + k);
            }
            prueba.assertTrue(a.turno() == null && !a.tick(c, todos), "falta llegar");
            for (ServerPlayer j : todos) en(j, c.en("carga", 0, 0, 30));
            prueba.assertTrue(a.tick(c, todos), "se acaba al llegar los dos");
            a.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo119", timeoutTicks = 600)
    public static void losQueHuyenArrastranAQuienVaSoloYSeAbrenSiVanJuntos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 7, "septimo", Progreso.leer(datos(Circulos.BASE + 7, 18)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            Hermano uno = Hermano.de(el), dos = Hermano.de(otro);
            Retirada r = new Retirada();
            r.empezar(c, List.of("tropel", "0", "32"));
            // uno al raso y el otro detrás de lo que quedó atravesado
            en(el, c.en("tropel", 0, 0, -28));
            en(otro, c.en("tropel", 6, 0, -23));
            int mas = 0;
            while (!r.tropel()) {
                r.tick(c, todos);
                prueba.assertTrue(r.tropel() || !r.arrastra(uno) && !r.arrastra(dos), "en la calma no empujan");
            }
            r.tick(c, todos);
            prueba.assertTrue(r.arrastra(uno) && !r.arrastra(dos), "arrastran a quien va solo y al raso");
            en(otro, c.en("tropel", 1.8, 0, -28));
            r.tick(c, todos);
            prueba.assertTrue(!r.arrastra(uno) && !r.arrastra(dos), "juntos pasan");
            // el caballo va por donde estaban
            enPie(el, otro);
            float sano = el.getHealth(), entero = otro.getHealth();
            Vec3 k = null;
            for (int i = 0; i < 200 && k == null; i++) {
                r.tick(c, todos);
                k = r.caballo(c);
                mas = Math.max(mas, r.cuantos());
            }
            prueba.assertTrue(k != null && Math.abs(k.x - el.getX()) < 1.4 && k.z > el.getZ() + 20, "viene derecho y de lejos");
            en(otro, c.en("tropel", 5, 0, -28));
            while (r.caballo(c) != null) {
                r.tick(c, todos);
                mas = Math.max(mas, r.cuantos());
            }
            prueba.assertTrue(el.getHealth() < sano && !Caidos.caido(el), "se lleva a quien no se aparta");
            prueba.assertTrue(otro.getHealth() == entero, "a un lado no toca");
            for (int i = 0; i < 600; i++) {
                r.tick(c, todos);
                mas = Math.max(mas, r.cuantos());
            }
            prueba.assertTrue(mas > 15 && mas <= 36, "se ve una multitud, con tope: " + mas);
            for (ServerPlayer j : todos) en(j, c.en("tropel", 0, 0, 32));
            prueba.assertTrue(r.tick(c, todos), "se acaba al llegar los dos");
            r.acabar(c);
            prueba.assertTrue(r.cuantos() == 0 && r.caballo(c) == null, "no queda nadie");
        });
    }

    @BeforeBatch(batch = "circulo113") public static void previo113(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo113") public static void posterior113(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo114") public static void previo114(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo114") public static void posterior114(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo115") public static void previo115(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo115") public static void posterior115(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo116") public static void previo116(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo116") public static void posterior116(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo117") public static void previo117(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo117") public static void posterior117(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo118") public static void previo118(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo118") public static void posterior118(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo119") public static void previo119(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo119") public static void posterior119(ServerLevel n) { limpiar(n); }

    // --- Los jefes menores del séptimo ---------------------------------------------------------------

    @BeforeBatch(batch = "circulo122") public static void previo122(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo122") public static void posterior122(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo123") public static void previo123(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo123") public static void posterior123(ServerLevel n) { limpiar(n); }

    /** Espera a que ofrezcan el escudo a uno y lo llama. Devuelve quién ha sido. */
    private static ServerPlayer citarlo(GameTestHelper prueba, Circulo c, Minotauro m, ServerPlayer el, ServerPlayer otro, Runnable lejos) {
        for (int i = 0; i < 900 && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null; i++) {
            lejos.run();
            if (m.sePuedeRematar()) m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            avanzar(c, 1);
        }
        prueba.assertTrue((c.faena(Hermano.SEPULTURERO) == null) != (c.faena(Hermano.CAMPANERO) == null), "le toca llamarlo a uno solo");
        ServerPlayer j = c.faena(Hermano.de(el)) != null ? el : otro;
        c.faena(Hermano.de(j)).alPulsar().accept(j);
        m.iniciar(EnemigoAbismo.Accion.NINGUNA);
        return j;
    }

    @GameTest(template = "vacio", batch = "circulo122", timeoutTicks = 600)
    public static void loLlamaUnoYElOtroLeArrancaLaChapa(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", 5, "coso", el, otro);
            List.copyOf(c.enemigos()).forEach(net.minecraft.world.entity.Entity::discard);
            c.reiniciarZona();
            c.saltarAPelea("minotauro");
            for (int i = 0; i < 400 && c.enemigos().stream().noneMatch(e -> e instanceof Minotauro); i++) c.tick();
            Minotauro m = (Minotauro) c.enemigos().stream().filter(e -> e instanceof Minotauro).findFirst().orElseThrow();
            for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
            levantar(c);
            Vec3 o = c.en("coso", 0, 0, 0);
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(1, 0, -19));
                en(otro, o.add(-1, 0, -19));
            };
            m.teleportTo(o.x, o.y, o.z);
            lejos.run();
            avanzar(c, 2);
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            float quita = herir(m, el, 20);
            prueba.assertTrue(quita > 5 && quita < 6.5F && m.cubierto(el), "cerrado, apenas: " + quita);
            ServerPlayer antes = null;
            for (int fase = 1; fase <= 2; fase++) {
                if (fase == 2) {
                    m.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    m.setHealth(1);
                    c.tick();
                    prueba.assertValueEqual(m.fase(), 2, "cambia de fase");
                    for (int i = 0; i < 60; i++) { lejos.run(); avanzar(c, 1); }
                }
                m.teleportTo(o.x, o.y, o.z);
                for (int pasada = 1; pasada <= fase; pasada++) {
                    ServerPlayer j = citarlo(prueba, c, m, el, otro, lejos);
                    prueba.assertTrue(j != antes, "se turnan");
                    antes = j;
                    boolean corrio = false;
                    for (int i = 0; i < 200 && !m.clavado(); i++) {
                        lejos.run();
                        avanzar(c, 1);
                        corrio |= m.corriendo();
                        if (pasada < fase && corrio && m.accion() != EnemigoAbismo.Accion.CARGA) break;
                    }
                    prueba.assertTrue(corrio, "embiste");
                    prueba.assertTrue(m.clavado() == (pasada == fase), "en la segunda fase no lo para el primero");
                }
                ServerPlayer h = antes == el ? otro : el;
                avanzar(c, 1);
                prueba.assertTrue(c.faena(Hermano.de(antes)) == null && c.faena(Hermano.de(h)) != null, "la chapa es cosa del otro");
                prueba.assertTrue(!m.abierto() && m.cubierto(h), "y hasta entonces, nada");
                c.faena(Hermano.de(h)).alPulsar().accept(h);
                prueba.assertTrue(m.abierto() && !m.cubierto(h) && herir(m, h, 20) > 24, "sin chapa, duele más");
                for (int i = 0; i < Minotauro.SIN_CHAPA + 5; i++) { lejos.run(); avanzar(c, 1); }
                prueba.assertTrue(!m.abierto() && !m.clavado(), "y se rehace");
            }
            // el que no se aparta, se lo lleva; y entonces no se clava
            m.teleportTo(o.x, o.y, o.z);
            ServerPlayer j = citarlo(prueba, c, m, el, otro, lejos);
            float sano = j.getHealth();
            boolean corrio = false;
            for (int i = 0; i < 200 && !(corrio && m.accion() != EnemigoAbismo.Accion.CARGA); i++) {
                Combate.proteger(j, 0);
                if (m.corriendo()) en(j, m.position().add(Vec3.directionFromRotation(0, m.getYRot()).scale(1.6)));
                avanzar(c, 1);
                corrio |= m.corriendo();
            }
            prueba.assertTrue(j.getHealth() < sano && j.isAlive() && !m.clavado(), "a quien no se aparta lo arrolla, y no se clava");
            // en la segunda, si el otro no lo llama, se revuelve
            enPie(el, otro);
            m.teleportTo(o.x, o.y, o.z);
            citarlo(prueba, c, m, el, otro, lejos);
            int carreras = 0;
            boolean va = false;
            for (int i = 0; i < 500 && carreras < 2; i++) {
                lejos.run();
                if (m.sePuedeRematar() || m.estaAtacando() && m.accion() != EnemigoAbismo.Accion.CARGA) m.iniciar(EnemigoAbismo.Accion.NINGUNA);
                avanzar(c, 1);
                if (m.corriendo() && !va) carreras++;
                va = m.corriendo();
            }
            prueba.assertValueEqual(carreras, 2, "nadie lo llama: vuelve él");
            for (int i = 0; i < 120 && m.accion() == EnemigoAbismo.Accion.CARGA; i++) { lejos.run(); avanzar(c, 1); }
            prueba.assertTrue(!m.clavado(), "y ahí no hay escudo en que clavarse");
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            int almas = Almas.de(el);
            prueba.assertTrue(rematarEscena(c, m, el, otro), "la escena se juega entera");
            for (int i = 0; i < 200 && c.peleando(); i++) avanzar(c, 1);
            prueba.assertTrue(!c.peleando() && m.isRemoved() && Almas.de(el) > almas, "y la pelea se da por ganada");
            for (int i = 0; i < 5; i++) c.tick();
            for (int x : new int[] {-12, 12}) for (int z : new int[] {-8, 8}) prueba.assertTrue(c.mundo().getBlockState(BlockPos.containing(o.add(x, 0.2, z))).isAir(), "sin escudos de más");
        });
    }

    @GameTest(template = "vacio", batch = "circulo123", timeoutTicks = 600)
    public static void oyeAUnoYSoloLoHiereElOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", 12, "tajo", el, otro);
            Verdugo v = (Verdugo) c.enemigos().get(0);
            Vec3 o = c.en("tajo", 0, 0, 0);
            Runnable lejos = () -> {
                enPie(el, otro);
                en(el, o.add(3, 0, -18));
                en(otro, o.add(-3, 0, -18));
            };
            lejos.run();
            levantar(c);
            avanzar(c, 3);
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            ServerPlayer a = v.oido(), b = a == el ? otro : el;
            prueba.assertTrue(a != null && v.cubierto(a) && !v.cubierto(b), "oye a uno");
            prueba.assertTrue(herir(v, a, 20) < 6, "a ese le para los golpes");
            prueba.assertTrue(herir(v, b, 20) > 19, "y el otro le hace daño");
            // el ruido del oído tapa el del otro
            float antes = v.ruido(b);
            herir(v, a, 5);
            prueba.assertTrue(antes > 0 && v.ruido(b) < antes, "tapa el ruido de su hermano");
            int golpes = 0;
            while (v.oido() == a && golpes < 20) {
                herir(v, b, 10);
                golpes++;
            }
            prueba.assertTrue(v.oido() == b && golpes >= 4 && golpes <= 8, "si nadie lo tapa, acaba oyéndolo: " + golpes);
            prueba.assertTrue(v.cubierto(b) && !v.cubierto(a), "y cambian los papeles");
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            v.setHealth(1);
            c.tick();
            prueba.assertValueEqual(v.fase(), 2, "cambia de fase");
            // quietos: se confía. Si se mueve uno: lo oye, y raja el suelo
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 1500 && !v.escuchando(); i++) {
                    lejos.run();
                    if (v.sePuedeRematar() || v.estaAtacando()) v.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    avanzar(c, 1);
                }
                prueba.assertTrue(v.escuchando(), "se para a escuchar");
                for (int i = 0; i < 25; i++) {
                    en(el, o.add(3 + i % 3, 0, -18));
                    avanzar(c, 1);
                }
                prueba.assertTrue(v.escuchando() && !v.atento(), "da tiempo a pararse");
                for (int i = 0; i < Verdugo.ESCUCHA && v.escuchando(); i++) {
                    if (vez == 1 && i > 20) en(otro, o.add(-3 - (i - 20) * 0.2, 0, -18));
                    avanzar(c, 1);
                }
                if (vez == 0) {
                    prueba.assertTrue(v.confiado() && !v.cubierto(el) && !v.cubierto(otro), "si no oye a nadie, se confía");
                    prueba.assertTrue(herir(v, el, 20) > 24 && herir(v, otro, 20) > 24, "y duele de los dos");
                    for (int i = 0; i < Verdugo.SE_CONFIA + 5; i++) { lejos.run(); avanzar(c, 1); }
                    prueba.assertTrue(!v.confiado(), "se le pasa");
                } else prueba.assertTrue(!v.confiado() && v.oido() == otro && v.accion() == EnemigoAbismo.Accion.ATAQUE_LARGO, "si se mueve uno, va a por él");
            }
            // la raja hiere a quien se queda en la marca
            otro.setHealth(otro.getMaxHealth());
            Combate.proteger(otro, 0);
            // desde el centro: a estas alturas puede estar en cualquier sitio, y la marca caería fuera del tajo
            v.moveTo(o.x, o.y, o.z, 180, 0);
            en(otro, o.add(0, 0, -8));
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            v.oir(otro);
            v.setTarget(otro);
            v.iniciar(EnemigoAbismo.Accion.ATAQUE_LARGO);
            Vec3 marca = otro.position();
            for (int i = 0; i < 50; i++) { en(otro, marca); avanzar(c, 1); }
            prueba.assertTrue(otro.getHealth() < otro.getMaxHealth() && otro.isAlive(), "la raja llega");
            v.iniciar(EnemigoAbismo.Accion.NINGUNA);
            v.setHealth(1);
            int almas = Almas.de(el);
            prueba.assertTrue(rematarEscena(c, v, el, otro), "la escena se juega entera");
            for (int i = 0; i < 200 && c.peleando(); i++) avanzar(c, 1);
            prueba.assertTrue(!c.peleando() && v.isRemoved() && Almas.de(el) > almas, "y la pelea se da por ganada");
        });
    }

    // --- El jefe del séptimo ------------------------------------------------------------------------------

    private static final int FOSA = 22;
    private static Tome tome(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Tome).map(e -> (Tome) e).findFirst().orElseThrow(); }

    private static void aFase(GameTestHelper prueba, Circulo c, Tome p, int fase, ServerPlayer el, ServerPlayer otro) {
        while (p.fase() < fase) {
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            c.tick();
            hasta(c, 80, el, otro, () -> {}, () -> p.accion() != EnemigoAbismo.Accion.CAMBIAR);
        }
        prueba.assertValueEqual(p.fase(), fase, "cambia de fase");
    }

    @GameTest(template = "vacio", batch = "circulo124", timeoutTicks = 900)
    public static void elDueloEsDeUnoYElOtroGuardaElCerco(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", FOSA, "fosa", el, otro);
            levantar(c);
            Tome p = tome(c);
            Vec3 o = c.en("fosa", 0, 0, -6);
            boolean[] solos = {true};
            Vec3[] sitio = {o.add(-3, 0, -1), o.add(3, 0, -1)};
            Runnable quietos = () -> {
                if (solos[0]) for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e != p) e.discard();
                if (p.accion() != EnemigoAbismo.Accion.NINGUNA) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                p.setPos(o);
                en(el, sitio[0]);
                en(otro, sitio[1]);
            };
            Hermano antes = null;
            for (int vez = 0; vez < 2; vez++) {
                sitio[0] = o.add(-9, 0, -4);
                sitio[1] = o.add(9, 0, -4);
                prueba.assertTrue(hasta(c, 700, el, otro, quietos, () -> Automata.retado(c) != null), "reta a uno, la " + vez);
                Hermano h = Automata.retado(c);
                prueba.assertTrue(h != antes, "se turnan");
                if (vez == 0) prueba.assertTrue(h == Hermano.CAMPANERO, "empieza por el mayor");
                antes = h;
                ServerPlayer suyo = Hermano.de(el) == h ? el : otro, fuera = suyo == el ? otro : el;
                sitio[suyo == el ? 0 : 1] = o.add(2, 0, -2);
                hasta(c, 3, el, otro, quietos, () -> false);
                prueba.assertTrue(p.cubierto(el) && p.cubierto(otro) && herir(p, fuera, 20) < 7, "en un duelo se cubre de los dos");
                p.sufrirParry(fuera);
                avanzar(c, 1);
                prueba.assertTrue(Automata.toques(c) == 0 && !p.abierto(), "lo del otro no cuenta");
                p.sufrirParry(suyo);
                avanzar(c, 1);
                prueba.assertTrue(Automata.toques(c) == 1, "uno: " + Automata.toques(c));
                // se cuela uno
                solos[0] = false;
                c.refuerzo(Registros.MESNADERO.get(), o.add(1, 0, 1).subtract(Vec3.atLowerCornerOf(c.origen())));
                boolean baja = hasta(c, 200, el, otro, () -> {
                    quietos.run();
                    for (EnemigoAbismo e : c.enemigos()) if (e != p) {
                        if (e.accion() != EnemigoAbismo.Accion.NINGUNA) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                        en2(e, o.add(1, 0, 1));
                    }
                }, () -> Automata.toques(c) == 0);
                prueba.assertTrue(baja && Automata.retado(c) == h, "quien se mete echa a perder un golpe");
                solos[0] = true;
                quietos.run();
                for (int i = 1; i <= 3; i++) {
                    p.sufrirParry(suyo);
                    prueba.assertTrue(!p.abierto(), "ni uno menos");
                    avanzar(c, 1);
                }
                prueba.assertTrue(p.abierto() && Automata.retado(c) == null && herir(p, fuera, 20) > 24, "a los tres pierde la guardia, y para los dos");
                hasta(c, 260, el, otro, quietos, () -> !p.abierto());
            }
            // y si se va a medias, sale ganando él
            prueba.assertTrue(hasta(c, 700, el, otro, quietos, () -> Automata.retado(c) != null), "vuelve a retar");
            sitio[0] = o.add(-14, 0, -8);
            sitio[1] = o.add(14, 0, -8);
            p.setHealth(p.getHealth() - 100);
            float vida = p.getHealth();
            prueba.assertTrue(hasta(c, 120, el, otro, quietos, () -> Automata.retado(c) == null), "irse es perderlo");
            prueba.assertTrue(p.getHealth() > vida && !p.abierto(), "y le da fuerzas");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    private static void en2(EnemigoAbismo e, Vec3 p) { e.setPos(p); }

    private static int hirviendo(Circulo c) {
        int n = 0;
        for (int x = -20; x <= 20; x += 2) for (int z = 10; z <= 16; z++) if (c.mundo().getBlockState(BlockPos.containing(c.en("fosa", x, 0, z)).below(2)).is(Registros.HIRVIENTE.get())) n++;
        return n;
    }

    @GameTest(template = "vacio", batch = "circulo125", timeoutTicks = 900)
    public static void losOnceSoloCedenAlBadajoOPorLaEspalda(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", FOSA, "fosa", el, otro);
            levantar(c);
            Tome p = tome(c);
            int antes = hirviendo(c);
            prueba.assertTrue(antes > 60, "hay zanja: " + antes);
            aFase(prueba, c, p, 2, el, otro);
            Vec3 lejos = c.en("fosa", 0, 0, -20);
            Runnable aparte = () -> {
                if (p.accion() != EnemigoAbismo.Accion.NINGUNA) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, lejos.add(-4, 0, 0));
                en(otro, lejos.add(4, 0, 0));
            };
            prueba.assertTrue(hasta(c, 700, el, otro, aparte, () -> Automata.escudos(c) == 11), "se levantan los once: " + Automata.escudos(c));
            hasta(c, 40, el, otro, aparte, () -> c.enemigos().stream().noneMatch(EnemigoAbismo::surgiendo));
            prueba.assertTrue(c.enemigos().size() == 12 && p.getZ() > c.en("fosa", 0, 0, 18).z, "y él, detrás");
            prueba.assertTrue(p.cubierto(el) && p.cubierto(otro) && herir(p, el, 20) < 7, "lo tapan");
            List<Mesnadero> fila = c.enemigos().stream().filter(e -> e instanceof Mesnadero).map(e -> (Mesnadero) e).toList();
            Mesnadero uno = fila.get(0), dos = fila.get(1);
            en(el, uno.position().add(0, 0, -2));
            en(otro, uno.position().add(0, 0, -2));
            uno.factorDano(Movimiento.PESADO, el);
            prueba.assertTrue(uno.escudado() && herir(uno, el, 20) == 0, "de frente, la Segadora no puede");
            uno.factorDano(Movimiento.BADAJO1, otro);
            prueba.assertTrue(uno.escudado(), "ni un golpe flojo del Badajo");
            uno.factorDano(Movimiento.BADAJO3, otro);
            prueba.assertTrue(!uno.escudado() && herir(uno, el, 5) > 4, "uno fuerte, sí");
            en(el, dos.position().add(0, 0, 2));
            prueba.assertTrue(herir(dos, el, 5) > 4 && dos.escudado(), "por la espalda se le hiere");
            dos.factorDano(Movimiento.PESADO, el);
            prueba.assertTrue(!dos.escudado(), "y se le rompe");
            avanzar(c, 1);
            prueba.assertValueEqual(Automata.escudos(c), 9, "quedan nueve");
            // se cruza por la ceniza
            Vec3 agua = c.en("fosa", 3, 0, 12);
            c.flecha(hierve(c, agua));
            prueba.assertTrue(cuajada(c, agua), "la flecha hace suelo");
            // con uno en el suelo, los escudos hacen de puente
            aparte.run();
            el.invulnerableTime = 0;
            Combate.proteger(el, 0);
            el.hurt(el.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(el), "cae uno");
            avanzar(c, 1);
            prueba.assertTrue(Automata.tendido(c) && hirviendo(c) == 0, "y se puede cruzar: " + hirviendo(c));
            Caidos.ponerEnPie(el);
            prueba.assertTrue(hasta(c, 320, el, otro, aparte, () -> !Automata.tendido(c)) && hirviendo(c) == antes, "un rato: " + hirviendo(c));
            for (int i = 2; i < 5; i++) fila.get(i).factorDano(Movimiento.BADAJO3, otro);
            avanzar(c, 1);
            prueba.assertTrue(Automata.escudos(c) == 6 && p.cubierto(el), "con seis aún lo tapan");
            fila.get(5).factorDano(Movimiento.BADAJO3, otro);
            avanzar(c, 2);
            en(el, p.position().add(0, 0, 1.5));
            p.factorDano(Movimiento.PESADO, otro);
            p.factorDano(Movimiento.PESADO, otro);
            prueba.assertTrue(p.abierto() && !p.cubierto(el), "con cinco, ya no, y se la abre cualquiera");
            aFase(prueba, c, p, 3, el, otro);
            hasta(c, 3, el, otro, () -> {}, () -> false);
            prueba.assertTrue(c.enemigos().size() == 1 && Automata.tendido(c) && p.getZ() < c.en("fosa", 0, 0, 8).z && p.sinEscudo(), "al final se queda solo, de este lado");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && hirviendo(c) == antes && figuras(c, "fosa") == 0, "al reiniciar no queda nada: " + figuras(c, "fosa"));
        });
    }

    @GameTest(template = "vacio", batch = "circulo126", timeoutTicks = 900)
    public static void loAcabaQuedarseASuLadoSinPegarle(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 7, "septimo", FOSA, "fosa", el, otro);
            levantar(c);
            Tome p = tome(c);
            aFase(prueba, c, p, 3, el, otro);
            Vec3 lejos = c.en("fosa", 0, 0, -20);
            Runnable aparte = () -> { en(el, lejos.add(-3, 0, 0)); en(otro, lejos.add(3, 0, 0)); };
            aparte.run();
            avanzar(c, 1);
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            prueba.assertTrue(!p.cubierto(el) && herir(p, el, 20) < 4.1F, "ya no se cubre, pero apenas sirve pegarle");
            float vida = p.getHealth();
            Runnable cuatro = () -> {
                for (int i = 0; i < Tome.GOLPES; i++) {
                    p.iniciar(EnemigoAbismo.Accion.ATAQUE);
                    p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                }
            };
            cuatro.run();
            prueba.assertTrue(p.getHealth() < vida && p.deRodillas(), "cada golpe suyo le cuesta, y al cuarto cae de rodillas");
            // pegarle lo levanta
            prueba.assertTrue(herir(p, el, 20) == 0, "de rodillas no se le hiere");
            avanzar(c, 1);
            prueba.assertTrue(!p.deRodillas(), "pero se levanta");
            cuatro.run();
            // uno solo no basta
            vida = p.getHealth();
            Runnable uno = () -> { en(el, p.position().add(1.6, 0, 0)); en(otro, lejos); };
            hasta(c, 70, el, otro, uno, () -> false);
            prueba.assertTrue(p.deRodillas() && p.getHealth() >= vida, "con uno al lado no basta");
            Runnable los2 = () -> { en(el, p.position().add(1.6, 0, 0)); en(otro, p.position().add(-1.6, 0, 0)); };
            prueba.assertTrue(hasta(c, 60, el, otro, los2, () -> !p.deRodillas()), "con los dos se calma");
            prueba.assertTrue(vida - p.getHealth() > p.getMaxHealth() * 0.06F, "y es lo que lo acaba: " + (vida - p.getHealth()));
            // si nadie se acerca, se levanta solo
            cuatro.run();
            vida = p.getHealth();
            aparte.run();
            prueba.assertTrue(hasta(c, Tome.DE_RODILLAS + 5, el, otro, aparte, () -> !p.deRodillas()) && p.getHealth() >= vida, "y si no va nadie, vuelve a empezar");
            // pararle un golpe también le cuesta
            vida = p.getHealth();
            p.iniciar(EnemigoAbismo.Accion.ATAQUE);
            p.sufrirParry(el);
            prueba.assertTrue(p.getHealth() < vida && !p.abierto(), "pararlo, también");
            p.setHealth(1);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO, "y se rinde: " + p.accion());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && hirviendo(c) > 60, "al reiniciar no queda nada");
        });
    }

    @BeforeBatch(batch = "circulo124") public static void previo124(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo124") public static void posterior124(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo125") public static void previo125(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo125") public static void posterior125(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo126") public static void previo126(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo126") public static void posterior126(ServerLevel n) { limpiar(n); }

    // --- El octavo círculo -----------------------------------------------------------------------------

    @BeforeBatch(batch = "circulo127") public static void previo127(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo127") public static void posterior127(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo128") public static void previo128(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo128") public static void posterior128(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo129") public static void previo129(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo129") public static void posterior129(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo130") public static void previo130(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo130") public static void posterior130(ServerLevel n) { limpiar(n); }

    @BeforeBatch(batch = "circulo131") public static void previo131(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo131") public static void posterior131(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo132") public static void previo132(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo132") public static void posterior132(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo127", timeoutTicks = 600)
    public static void lasPasarelasSeVencenSiUnoSeAdelanta(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 4)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            Contrapeso a = new Contrapeso();
            a.empezar(c, List.of("telar", "0", "22"));
            enPie(el, otro);
            // cada uno en la suya y a la par, no pasa nada
            en(el, c.en("telar", 6, 0, -14));
            en(otro, c.en("telar", -6, 0, -12));
            for (int i = 0; i < Contrapeso.AGUANTA * 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.vuelcos() == 0 && !a.cruje(), "a la par, aguanta");
            // el telón de Daniel lo levanta David, y no al revés
            prueba.assertTrue(a.cual(c) == 0 && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) != null, "el torno es del otro");
            en(otro, a.torno(c, 0));
            for (int i = 0; i < 60 && a.cual(c) == 0; i++) {
                var f = c.faena(Hermano.CAMPANERO);
                if (f != null && f.alcanza(otro)) f.alPulsar().accept(otro);
                a.tick(c, todos);
            }
            prueba.assertTrue(a.cual(c) == 1, "se levanta");
            a.tick(c, todos);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) == null, "y ahora le toca al otro");
            // uno se adelanta: cruje, y si no se corrige, cae
            float sano = el.getHealth();
            en(el, c.en("telar", 6, 0, -2));
            en(otro, c.en("telar", -6, 0, -12));
            for (int i = 0; i < Contrapeso.AGUANTA / 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.cruje() && a.vuelcos() == 0 && el.getHealth() == sano, "primero avisa");
            en(otro, c.en("telar", -6, 0, -4));
            for (int i = 0; i < Contrapeso.AGUANTA; i++) a.tick(c, todos);
            prueba.assertTrue(!a.cruje() && a.vuelcos() == 0, "da tiempo a corregir");
            en(otro, c.en("telar", -6, 0, -12));
            for (int i = 0; i < Contrapeso.AGUANTA && a.vuelcos() == 0; i++) a.tick(c, todos);
            prueba.assertTrue(a.vuelcos() == 1 && el.getHealth() < sano && !Caidos.caido(el), "se vence, y duele");
            prueba.assertTrue(Math.abs(el.getZ() - otro.getZ()) < 0.1 && el.getX() - otro.getX() > 10, "vuelven los dos al mismo descanso, cada uno a su lado");
            // los dos por la misma tampoco
            en(el, c.en("telar", 6, 0, -14));
            en(otro, c.en("telar", 6, 0, -13));
            for (int i = 0; i < Contrapeso.AGUANTA + 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.vuelcos() == 2, "con el peso a un lado, se vence");
            a.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo128", timeoutTicks = 600)
    public static void losComediantesSoloAndanSiNadieLosMira(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 5)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            Comediantes a = new Comediantes();
            a.empezar(c, List.of("almacen", "0", "17", "0,-3"));
            enPie(el, otro);
            Vec3 meta = c.en("almacen", 0, 0, 17);
            // uno de espaldas, en los nudos; el otro mirando
            el.moveTo(meta.x, meta.y, meta.z, 0, 0);
            otro.moveTo(meta.x + 1, meta.y, meta.z - 1, 180, 0);
            a.tick(c, todos);
            Vec3 casa = a.donde(0);
            for (int i = 0; i < 200; i++) a.tick(c, todos);
            prueba.assertTrue(a.donde(0).equals(casa), "mientras lo miran, no se mueve");
            // los dos de espaldas: viene, y pega
            otro.moveTo(meta.x + 1, meta.y, meta.z - 1, 0, 0);
            float sano = el.getHealth() + otro.getHealth();
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            prueba.assertTrue(a.donde(0).z > casa.z + 3, "si nadie mira, anda");
            otro.moveTo(meta.x + 1, meta.y, meta.z - 1, 180, 0);
            Vec3 medio = a.donde(0);
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            prueba.assertTrue(a.donde(0).equals(medio), "y se para en cuanto se vuelven");
            otro.moveTo(meta.x + 1, meta.y, meta.z - 1, 0, 0);
            for (int i = 0; i < 400 && el.getHealth() + otro.getHealth() >= sano; i++) a.tick(c, todos);
            prueba.assertTrue(el.getHealth() + otro.getHealth() < sano && !Caidos.caido(el) && !Caidos.caido(otro), "alcanza a uno");
            prueba.assertTrue(a.donde(0).equals(casa), "y vuelve a su sitio");
            // los nudos, uno a uno
            otro.moveTo(meta.x + 1, meta.y, meta.z - 1, 180, 0);
            var f = c.faena(Hermano.SEPULTURERO);
            f.alPulsar().accept(el);
            f.alPulsar().accept(el);
            prueba.assertValueEqual(a.nudos(), 1, "aporrear la tecla no corre más");
            boolean fin = false;
            for (int i = 0; i < 400 && !fin; i++) {
                if (c.faena(Hermano.SEPULTURERO) != null) f.alPulsar().accept(el);
                fin = a.tick(c, todos);
            }
            prueba.assertTrue(fin && a.nudos() == Comediantes.NUDOS, "y se acaba");
            a.acabar(c);
            prueba.assertTrue(a.cuantos() == 0 && c.faena(Hermano.SEPULTURERO) == null, "no queda ninguno");
        });
    }

    @GameTest(template = "vacio", batch = "circulo129", timeoutTicks = 600)
    public static void losFocosSoloAndanConLosDosDentro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 8)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            List<String> actos = List.of("acto_uno", "acto_dos", "acto_tres");
            Hermano uno = Hermano.de(el), dos = Hermano.de(otro);
            enPie(el, otro);
            Focos a = new Focos();
            a.empezar(c, List.of("corral", "acto_uno", "acto_dos", "acto_tres"));
            while (a.cambiando()) a.tick(c, todos);
            prueba.assertTrue(c.abierta("acto_uno") && !c.abierta("acto_dos"), "se levanta el primero");
            // con uno solo no anda, y mientras no han empezado no se repite nada
            Vec3 sale = a.foco(c, uno);
            en(el, sale);
            en(otro, c.en("corral", 0, 0, -20));
            for (int i = 0; i < 200; i++) a.tick(c, todos);
            prueba.assertTrue(a.foco(c, uno).equals(sale) && a.repes() == 0, "espera al otro");
            en(otro, a.foco(c, dos));
            for (int i = 0; i < 20; i++) a.tick(c, todos);
            prueba.assertFalse(a.foco(c, uno).equals(sale), "con los dos, anda");
            // salirse un momento se perdona; mucho, no
            en(otro, c.en("corral", 0, 0, -20));
            Vec3 iba = a.foco(c, uno);
            for (int i = 0; i < Focos.PERDONA - 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.repes() == 0 && a.foco(c, uno).equals(iba), "se para");
            for (int i = 0; i < 4; i++) a.tick(c, todos);
            prueba.assertTrue(a.repes() == 1 && a.foco(c, uno).equals(sale), "y se repite el tramo");
            boolean fin = false, guiados = false;
            for (int i = 0; i < 6000 && !fin; i++) {
                if (a.acto() < 3 && !a.cambiando()) {
                    en(el, a.foco(c, uno));
                    en(otro, a.foco(c, dos));
                    prueba.assertTrue(c.abierta(actos.get(a.acto())), "cada acto con su decorado");
                    if (a.acto() == 2) {
                        guiados = true;
                        prueba.assertTrue(!a.ve(uno, uno) && a.ve(uno, dos) && a.ve(dos, uno) && !a.ve(dos, dos), "en el último, cada uno ve el del otro");
                    } else prueba.assertTrue(a.ve(uno, uno) && a.ve(uno, dos), "antes, los dos");
                }
                fin = a.tick(c, todos);
            }
            prueba.assertTrue(fin && guiados && a.repes() == 1, "se acaba la función");
            for (String q : actos) prueba.assertFalse(c.abierta(q), "todo recogido");
            a.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo130", timeoutTicks = 600)
    public static void unDecoradoSePoneYSeQuitaSinDejarRastro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Progreso p = Progreso.leer(datos(Circulos.BASE + 8, 1));
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", p, List.of(el, otro));
            Vec3 a = c.en("villa", 0, 0, 0);
            for (ServerPlayer j : List.of(el, otro)) en(j, a);
            for (int i = 0; i < 400 && !c.levantado(); i++) c.tick();
            java.util.function.Supplier<List<net.minecraft.world.level.block.state.BlockState>> foto = () -> {
                java.util.List<net.minecraft.world.level.block.state.BlockState> l = new java.util.ArrayList<>();
                for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(a.add(-30, 1, -30)), BlockPos.containing(a.add(30, 34, 34)))) l.add(c.mundo().getBlockState(q));
                return l;
            };
            var antes = foto.get();
            c.abrir("cielo");
            prueba.assertFalse(foto.get().equals(antes), "aparece");
            c.cerrar("cielo");
            prueba.assertTrue(foto.get().equals(antes), "y vuelve lo que había");
            c.abrir("cielo");
            c.reiniciarZona();
            prueba.assertFalse(c.abierta("cielo"), "al volver a empezar la zona, no está");
            // en la siguiente ya está puesto
            Circulo d = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 2)), List.of(el, otro));
            prueba.assertTrue(d.abierta("cielo") && !d.abierta("trampilla"), "y después se queda");
        });
    }

    @BeforeBatch(batch = "circulo200") public static void previo200(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo200") public static void tras200(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo131", timeoutTicks = 600)
    public static void soloUnDobleHaceLoQueElHermano(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 9)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            enPie(el, otro);
            Hermano uno = Hermano.de(el), dos = Hermano.de(otro);
            Dobles a = new Dobles();
            a.empezar(c, List.of("espejos"));
            Vec3 suyo = c.en("espejos", -8, 0, -3), mio = c.en("espejos", 8, 0, -3);
            en(el, mio);
            en(otro, suyo);
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            // en la última ronda están todos los modos
            while (a.ronda() < 2) {
                en(el, a.delante(c, uno, a.puesto(uno, Dobles.Modo.FIEL)));
                en(otro, a.delante(c, dos, a.puesto(dos, Dobles.Modo.FIEL)));
                a.tick(c, todos);
                for (ServerPlayer j : todos) if (c.faena(Hermano.de(j)) != null) c.faena(Hermano.de(j)).alPulsar().accept(j);
                a.tick(c, todos);
            }
            prueba.assertValueEqual(a.fallos(), 0, "sin fallos");
            en(el, mio);
            en(otro, suyo);
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            java.util.function.Function<Dobles.Modo, Vec3> donde = m -> a.figura(uno, a.puesto(uno, m));
            Vec3 fiel = donde.apply(Dobles.Modo.FIEL), reves = donde.apply(Dobles.Modo.REVES), tarde = donde.apply(Dobles.Modo.TARDE), soso = donde.apply(Dobles.Modo.SINSALTO);
            en(otro, suyo.add(4, 1, 0));
            for (int i = 0; i < 4; i++) a.tick(c, todos);
            prueba.assertTrue(donde.apply(Dobles.Modo.FIEL).x > fiel.x + 0.5 && donde.apply(Dobles.Modo.FIEL).y > fiel.y + 0.8, "el de verdad se mueve y salta con él");
            prueba.assertTrue(donde.apply(Dobles.Modo.REVES).x < reves.x - 0.5, "otro va al revés");
            prueba.assertTrue(donde.apply(Dobles.Modo.TARDE).equals(tarde), "otro, tarde");
            prueba.assertTrue(donde.apply(Dobles.Modo.SINSALTO).y == soso.y && donde.apply(Dobles.Modo.SINSALTO).x > soso.x + 0.5, "y otro no salta");
            for (int i = 0; i < Dobles.RETRASO + 2; i++) a.tick(c, todos);
            prueba.assertTrue(donde.apply(Dobles.Modo.TARDE).x > tarde.x + 0.5, "pero llega");
            // al fallar duele y se barajan; la señal de antes ya no vale
            float sano = el.getHealth();
            en(el, a.delante(c, uno, a.puesto(uno, Dobles.Modo.REVES)));
            a.tick(c, todos);
            var f = c.faena(uno);
            f.alPulsar().accept(el);
            f.alPulsar().accept(el);
            prueba.assertTrue(a.fallos() == 1 && el.getHealth() < sano && !Caidos.caido(el) && a.ronda() == 2, "falla una vez, y sigue la ronda");
            // con uno solo hallado no se acaba
            boolean fin = false;
            en(el, a.delante(c, uno, a.puesto(uno, Dobles.Modo.FIEL)));
            a.tick(c, todos);
            c.faena(uno).alPulsar().accept(el);
            for (int i = 0; i < 20; i++) fin |= a.tick(c, todos);
            prueba.assertTrue(!fin && a.hallado(uno) && c.faena(uno) == null, "espera al otro");
            en(otro, a.delante(c, dos, a.puesto(dos, Dobles.Modo.FIEL)));
            a.tick(c, todos);
            c.faena(dos).alPulsar().accept(otro);
            prueba.assertTrue(a.tick(c, todos), "y se acaba");
            a.acabar(c);
            prueba.assertTrue(c.faena(uno) == null && c.faena(dos) == null, "no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo132", timeoutTicks = 600)
    public static void loQueNoEstabaAsiSeSenalaEntreLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 13)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            enPie(el, otro);
            Vec3 o = c.en("casa_dos", 0, 0, 0);
            for (ServerPlayer j : todos) en(j, o);
            for (int i = 0; i < 400 && !c.levantado(); i++) c.tick();
            c.reiniciarZona();
            java.util.function.Supplier<List<net.minecraft.world.level.block.state.BlockState>> foto = () -> {
                java.util.List<net.minecraft.world.level.block.state.BlockState> l = new java.util.ArrayList<>();
                for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(o.add(-9, 0, -8)), BlockPos.containing(o.add(9, 5, 8)))) l.add(c.mundo().getBlockState(q));
                return l;
            };
            var antes = foto.get();
            Faltas a = new Faltas();
            a.empezar(c, List.of("casa_dos"));
            a.tick(c, todos);
            prueba.assertTrue(a.mal().size() == Faltas.CUANTAS && !foto.get().equals(antes), "cambian tres cosas");
            java.util.function.BiConsumer<ServerPlayer, Integer> senalar = (j, i) -> {
                en(j, a.junto(c, i));
                a.tick(c, todos);
                c.faena(Hermano.de(j)).alPulsar().accept(j);
            };
            // uno solo no basta, y lo suyo caduca
            int mala = a.mal().first(), otra = a.mal().last();
            senalar.accept(el, mala);
            for (int i = 0; i < Faltas.VALE + 2; i++) a.tick(c, todos);
            senalar.accept(otro, mala);
            a.tick(c, todos);
            prueba.assertTrue(a.bien() == 0 && a.fallos() == 0, "con uno, no cuenta");
            // cada uno una, tampoco
            senalar.accept(el, otra);
            a.tick(c, todos);
            prueba.assertTrue(a.bien() == 0 && a.fallos() == 0, "si no están de acuerdo, tampoco");
            for (int i = 0; i < Faltas.VALE + 2; i++) a.tick(c, todos);
            senalar.accept(el, mala);
            senalar.accept(otro, mala);
            a.tick(c, todos);
            prueba.assertTrue(a.bien() == 1 && !a.mal().contains(mala), "los dos, sí");
            // señalar lo que está bien
            float sano = el.getHealth();
            int buena = 0;
            while (a.mal().contains(buena)) buena++;
            var quedaban = a.mal();
            senalar.accept(el, buena);
            senalar.accept(otro, buena);
            a.tick(c, todos);
            prueba.assertTrue(a.fallos() == 1 && el.getHealth() < sano && a.bien() == 1 && a.mal().size() == 2, "lo hallado no se pierde");
            prueba.assertTrue(java.util.Collections.disjoint(quedaban, a.mal()), "y cambian otras");
            boolean fin = false;
            for (int k = 0; k < 2; k++) {
                int i = a.mal().first();
                senalar.accept(el, i);
                senalar.accept(otro, i);
                a.tick(c, todos);
            }
            fin = a.tick(c, todos);
            prueba.assertTrue(fin && foto.get().equals(antes), "al final está todo como estaba");
            // si se corta a medias, también
            Faltas d = new Faltas();
            d.empezar(c, List.of("casa_dos"));
            d.tick(c, todos);
            d.acabar(c);
            prueba.assertTrue(foto.get().equals(antes) && c.faena(Hermano.SEPULTURERO) == null, "no deja rastro");
        });
    }

    // --- Octavo círculo: peleas -------------------------------------------------------------------

    @BeforeBatch(batch = "circulo135") public static void previo135(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo135") public static void posterior135(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo136") public static void previo136(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo136") public static void posterior136(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo135", timeoutTicks = 400)
    public static void elDecoradoLoTiraUnoSobreLosQueVanAPorElOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 7, "ensayo", el, otro);
            List<ServerPlayer> todos = List.of(el, otro);
            for (int vez = 0; vez < 2; vez++) {
                EnemigoAbismo e = c.enemigos().stream().filter(EnemigoAbismo::isAlive).findFirst().orElseThrow();
                Bastidor k = new Bastidor();
                k.empezar(c, List.of("200"));
                en(el, c.en("ensayo", -2, 0, 0));
                en(otro, c.en("ensayo", 2, 0, 0));
                for (int i = 0; i < 600 && k.pie() == null; i++) { enPie(el, otro); k.tick(c, todos); }
                prueba.assertTrue(k.pie() != null, "sale");
                Vec3 p = k.pie(), f = k.foco(), atras = p.subtract(f).normalize();
                en(el, f);
                en(otro, p.add(atras.scale(1.5)));
                c.enemigos().forEach(x -> x.iniciar(EnemigoAbismo.Accion.NINGUNA));
                e.setHealth(e.getMaxHealth());
                e.moveTo(f.x, f.y, f.z);
                float vida = e.getHealth();
                for (int i = 0; i < 24; i++) k.tick(c, todos);
                prueba.assertTrue(k.cebo() == el && !k.cediendo(), "a la luz van todos, y solo no se cae");
                if (vez == 0) {
                    // quien está en la luz no puede tirarlo
                    empuna(otro, Arma.BADAJO);
                    pide(otro, com.nueveabismos.combate.Paquetes.Tipo.PESADO);
                    for (int i = 0; i < 60 && !k.cediendo(); i++) k.tick(c, todos);
                    prueba.assertTrue(k.cediendo() && e.getHealth() == vida, "cruje antes de caer");
                    en(el, p.add(atras.scale(3)));
                    enPie(el, otro);
                    for (int i = 0; i < Bastidor.CRUJE + Bastidor.CAE; i++) k.tick(c, todos);
                    prueba.assertTrue(e.getHealth() < vida || !e.isAlive(), "aplasta a los que pilla");
                    prueba.assertTrue(el.getHealth() == el.getMaxHealth() && otro.getHealth() == otro.getMaxHealth(), "y no a quien se aparta");
                    for (int i = 0; i < 40; i++) k.tick(c, todos);
                    Combate.detener(otro);
                } else for (int i = 0; i <= Bastidor.DURA; i++) k.tick(c, todos);
                prueba.assertTrue(k.pie() == null, "y se retira");
                k.acabar(c);
            }
        });
    }

    @GameTest(template = "vacio", batch = "circulo136", timeoutTicks = 600)
    public static void separadosCadaUnoTieneSuPelea(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 9)), List.of(el, otro));
            Automata a = new Automata(c, List.of(el, otro));
            java.util.function.Supplier<List<EnemigoAbismo>> suyos = () -> c.mundo().getEntitiesOfClass(EnemigoAbismo.class, new net.minecraft.world.phys.AABB(BlockPos.containing(c.en("tocador_uno", 0, 0, 0))).inflate(80), EnemigoAbismo::isAlive);
            for (int i = 0; i < 3000 && suyos.get().size() < 3; i++) a.tick();
            prueba.assertTrue(suyos.get().size() >= 3 && !c.peleando(), "salen sin que sea una pelea de los dos");
            for (EnemigoAbismo e : suyos.get()) if (e instanceof com.nueveabismos.entidad.Impostor i) {
                ServerPlayer junto = i.distanceTo(el) < i.distanceTo(otro) ? el : otro;
                prueba.assertTrue(i.copia() != Hermano.de(junto), "copian al que no está");
            }
            int antes = a.enemigos;
            for (int i = 0; i < 9000 && el.position().distanceTo(c.en("espejos", 0, 0, 0)) > 20; i++) a.tick();
            prueba.assertTrue(a.enemigos > antes + 10, "hay varias tandas por el camino: " + a.enemigos);
            prueba.assertTrue(suyos.get().isEmpty(), "y no queda ninguno suelto");
        });
    }

    @BeforeBatch(batch = "circulo133") public static void previo133(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo133") public static void posterior133(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo134") public static void previo134(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo134") public static void posterior134(ServerLevel n) { limpiar(n); }

    /** Hace, con las armas o sin ellas, lo que sea ese papel. */
    private static void papel(Circulo c, Apuntador a, Apuntador.Papel p, ServerPlayer daniel, List<ServerPlayer> todos) {
        BlockPos q = BlockPos.containing(a.donde(c, p)).subtract(c.origen());
        switch (p) {
            case CAMPANA -> a.campana(c, q);
            case LLAMA -> a.flecha(c, q);
            case BOMBO -> a.mazazo(c, q);
            case GARFIO -> a.palanca(c, q);
            case SOGA -> c.faena(Hermano.SEPULTURERO).alPulsar().accept(daniel);
            case FAROL -> {
                empuna(daniel, Arma.FAROL);
                en(daniel, a.donde(c, p));
                for (int i = 0; i < Apuntador.ALUMBRA + 1; i++) a.tick(c, todos);
                empuna(daniel, Arma.SEGADORA);
                en(daniel, c.en("concha", 0, 0, 0));
            }
        }
    }

    @GameTest(template = "vacio", batch = "circulo133", timeoutTicks = 600)
    public static void elPapelDeCadaUnoLoSabeElOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 18)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) {
                Combate.proteger(j, 0);
                en(j, c.en("concha", 0, 0, 0));
            }
            enPie(el, otro);
            ServerPlayer daniel = Hermano.de(el) == Hermano.SEPULTURERO ? el : otro;
            Apuntador a = new Apuntador();
            a.empezar(c, List.of("concha"));
            Runnable dicta = () -> { for (int i = 0; i < 90 && a.pide(Hermano.SEPULTURERO) == null && a.pide(Hermano.CAMPANERO) == null; i++) a.tick(c, todos); };
            dicta.run();
            Hermano toca = a.pide(Hermano.SEPULTURERO) != null ? Hermano.SEPULTURERO : Hermano.CAMPANERO, dice = toca == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO;
            prueba.assertTrue(a.pide(dice) == null, "en el primer verso, de uno en uno");
            prueba.assertTrue(a.aviso(c, toca).endsWith(".pregunta") && a.aviso(c, dice).contains(".dile."), "a quien le toca no se le dice qué, y a su hermano sí");
            // lo que haga aquel al que no le toca nada no cuenta
            for (Apuntador.Papel p : Apuntador.Papel.values()) if (p.de == dice) {
                papel(c, a, p, daniel, todos);
                break;
            }
            prueba.assertTrue(a.fallos() == 0 && a.van() == 0, "no le tocaba");
            papel(c, a, a.pide(toca), daniel, todos);
            prueba.assertTrue(a.van() == 1 && a.fallos() == 0, "acierta");
            // equivocarse duele y vuelve al principio del verso
            dicta.run();
            Hermano ahora = a.pide(Hermano.SEPULTURERO) != null ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
            for (Apuntador.Papel p : Apuntador.Papel.values()) if (p.de == ahora && p != a.pide(ahora) && p != Apuntador.Papel.FAROL) {
                papel(c, a, p, daniel, todos);
                break;
            }
            prueba.assertTrue(a.fallos() == 1 && a.van() == 0 && el.getHealth() < el.getMaxHealth() && !Caidos.caido(el), "falla, y se repite el verso");
            // quedarse en blanco también, pero sin daño
            enPie(el, otro);
            dicta.run();
            for (int i = 0; i < Apuntador.TIEMPO + 5 && a.fallos() == 1; i++) a.tick(c, todos);
            prueba.assertTrue(a.fallos() == 2 && el.getHealth() == el.getMaxHealth(), "se acaba el tiempo");
            boolean juntos = false, fin = false;
            for (int i = 0; i < 40 && !fin; i++) {
                for (int k = 0; k < 90 && !fin && a.pide(Hermano.SEPULTURERO) == null && a.pide(Hermano.CAMPANERO) == null; k++) fin = a.tick(c, todos);
                juntos |= a.pide(Hermano.SEPULTURERO) != null && a.pide(Hermano.CAMPANERO) != null;
                for (Hermano h : Hermano.values()) if (a.pide(h) != null) papel(c, a, a.pide(h), daniel, todos);
            }
            prueba.assertTrue(fin && juntos && a.fallos() == 2, "se acaba, y al final les tocaba a los dos a la vez");
            prueba.assertTrue(!c.palancaTirada("cabo"), "la palanca vuelve a su sitio");
            a.acabar(c);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null, "no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo134", timeoutTicks = 600)
    public static void unoEntretieneMientrasElOtroSeCuela(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 8, "octavo", Progreso.leer(datos(Circulos.BASE + 8, 21)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            for (ServerPlayer j : todos) Combate.proteger(j, 0);
            enPie(el, otro);
            ServerPlayer daniel = Hermano.de(el) == Hermano.SEPULTURERO ? el : otro, david = daniel == el ? otro : el;
            Publico a = new Publico();
            a.empezar(c, List.of("patio"));
            en(daniel, c.en("patio", 0, 0, 24));
            en(david, c.en("patio", 0, 0, 24));
            for (int i = 0; i < 60; i++) a.tick(c, todos);
            prueba.assertTrue(a.cuantos() > 20 && a.gusto() == 100 && c.faena(Hermano.CAMPANERO) == null, "llena, y nadie corre hasta que sale el que actúa");
            en(daniel, a.tablas(c));
            en(david, a.cabo(c));
            a.tick(c, todos);
            var f = c.faena(Hermano.CAMPANERO);
            prueba.assertTrue(f != null && f.alcanza(david) && c.faena(Hermano.SEPULTURERO) == null, "la soga es del otro");
            // quieto, se aburren y lo ven
            float sano = david.getHealth();
            f.alPulsar().accept(david);
            prueba.assertValueEqual(a.tirones(), 1, "un tirón");
            for (int i = 0; i < 400 && a.pillados() == 0; i++) a.tick(c, todos);
            prueba.assertTrue(a.pillados() == 1 && a.tirones() == 0 && david.getHealth() < sano && daniel.getHealth() == daniel.getMaxHealth() && !Caidos.caido(david), "lo pillan a él, y pierde la soga");
            // variar gusta más que repetir
            double antes = a.gusto();
            java.util.function.BiConsumer<Double, Integer> salto = (y, n) -> {
                for (int i = 0; i < n; i++) {
                    Vec3 p = a.tablas(c).add(0, y * (i + 1) / n, 0);
                    en(daniel, p);
                    daniel.setOnGround(false);
                    a.tick(c, todos);
                }
                for (int i = 0; i < Publico.ESPERA; i++) {
                    en(daniel, a.tablas(c));
                    daniel.setOnGround(true);
                    a.tick(c, todos);
                }
            };
            salto.accept(0.8, 2);
            double nuevo = a.gusto() - antes;
            antes = a.gusto();
            salto.accept(0.8, 2);
            double repetido = a.gusto() - antes;
            prueba.assertTrue(nuevo > 5 && repetido < 1, "lo mismo otra vez ya no gusta: " + nuevo + ", " + repetido);
            // fuera del foco se cansan mucho antes
            antes = a.gusto();
            en(daniel, c.en("patio", 0, 0, 24));
            for (int i = 0; i < 10; i++) a.tick(c, todos);
            prueba.assertTrue(antes - a.gusto() > 10, "y sin nadie en el foco, menos");
            // los dos actos, sin que los pillen
            for (int acto = 0; acto < 2; acto++) {
                ServerPlayer actua = acto == 0 ? daniel : david, cuela = acto == 0 ? david : daniel;
                prueba.assertTrue(a.acto() == acto && a.actor() == Hermano.de(actua), "se cambian los papeles");
                for (int i = 0; i < 200 && a.acto() == acto; i++) {
                    en(actua, a.tablas(c));
                    en(cuela, a.cabo(c));
                    a.tick(c, todos);
                    var g = c.faena(Hermano.de(cuela));
                    if (g != null && g.alcanza(cuela)) g.alPulsar().accept(cuela);
                }
            }
            prueba.assertTrue(a.acto() == 2 && a.pillados() == 1, "sueltas las cuatro");
            // saludar uno solo no vale; a destiempo, tampoco
            a.tick(c, todos);
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(daniel);
            boolean fin = false;
            for (int i = 0; i < Publico.JUNTOS + 2; i++) fin |= a.tick(c, todos);
            c.faena(Hermano.CAMPANERO).alPulsar().accept(david);
            fin |= a.tick(c, todos);
            prueba.assertTrue(!fin, "a destiempo no");
            c.faena(Hermano.SEPULTURERO).alPulsar().accept(daniel);
            prueba.assertTrue(a.tick(c, todos), "a la vez, sí");
            a.acabar(c);
            prueba.assertTrue(a.cuantos() == 0 && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "no queda nadie");
        });
    }

    // --- Octavo círculo: jefes menores -------------------------------------------------------------

    @BeforeBatch(batch = "circulo137") public static void previo137(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo137") public static void posterior137(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo138") public static void previo138(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo138") public static void posterior138(ServerLevel n) { limpiar(n); }

    private static List<net.minecraft.world.entity.Display.BlockDisplay> piezasSueltas(Circulo c, Vec3 o) {
        return c.mundo().getEntitiesOfClass(net.minecraft.world.entity.Display.BlockDisplay.class, new AABB(o, o).inflate(34), d -> !d.isRemoved());
    }

    @GameTest(template = "vacio", batch = "circulo137", timeoutTicks = 600)
    public static void laCaretaLaQuitaUnoYLaCogeElOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 8, "corral", el, otro);
            List.copyOf(c.enemigos()).forEach(net.minecraft.world.entity.Entity::discard);
            c.reiniciarZona();
            c.saltarAPelea("comicos");
            for (int i = 0; i < 400 && c.enemigos().size() < Comico.CUANTOS; i++) c.tick();
            prueba.assertValueEqual(c.enemigos().size(), Comico.CUANTOS, "salen los tres");
            for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
            levantar(c);
            avanzar(c, 2);
            levantar(c);
            avanzar(c, 2);
            List<Comico> todos = c.enemigos().stream().map(e -> (Comico) e).toList();
            Comico jefe = todos.stream().filter(v -> !v.esCopia()).findFirst().orElseThrow();
            Vec3 o = c.en("corral", 0, 0, 0);
            int piezas = piezasSueltas(c, o).size();
            Runnable quietos = () -> {
                enPie(el, otro);
                todos.forEach(v -> { if (v.estaAtacando()) v.iniciar(EnemigoAbismo.Accion.NINGUNA); });
            };
            prueba.assertValueEqual(todos.stream().map(Comico::cual).distinct().count(), 3L, "cada uno, distinto");
            prueba.assertValueEqual(todos.stream().filter(Comico::conCareta).count(), 1L, "una sola careta");
            // en la primera fase la cogen; en la segunda, primero falla y luego también
            for (int vez = 0; vez < 3; vez++) {
                if (vez == 1) {
                    jefe.iniciar(EnemigoAbismo.Accion.NINGUNA);
                    jefe.setHealth(1);
                    c.tick();
                    prueba.assertValueEqual(jefe.fase(), 2, "cambia de fase");
                }
                for (int i = 0; i < 600 && (todos.stream().noneMatch(Comico::conCareta) || !todos.stream().allMatch(Comico::libre) || todos.stream().anyMatch(v -> v.fase() < jefe.fase()) || todos.stream().anyMatch(Comico::sePuedeRematar)); i++) { quietos.run(); avanzar(c, 1); }
                Comico lleva = todos.stream().filter(Comico::conCareta).findFirst().orElseThrow(), sin = todos.stream().filter(v -> !v.conCareta()).findFirst().orElseThrow();
                quietos.run();
                float poco = herir(sin, el, 20), mucho = herir(lleva, el, 20);
                prueba.assertTrue(poco < 7 && mucho > 19, "solo le duele al de la careta: " + poco + " y " + mucho + " " + vez + " " + sin.accion() + " " + lleva.accion() + " " + jefe.accion());
                ServerPlayer quita = vez == 1 ? otro : el, coge = vez == 1 ? el : otro;
                en(quita, o.add(0, 0, -8));
                en(coge, o.add(4, 0, 0));
                avanzar(c, 1);
                lleva.iniciar(EnemigoAbismo.Accion.NINGUNA);
                float vida = jefe.getHealth();
                for (int i = 0; i < Comico.FUERTES; i++) {
                    herir(lleva, quita, 1);
                    lleva.perderAguante(1, true);
                }
                c.tick();
                JefesOctavo.Comedia pelea = c.mecanica(JefesOctavo.Comedia.class);
                Vec3 cae = pelea.cae();
                prueba.assertTrue(cae != null && todos.stream().noneMatch(Comico::conCareta) && piezasSueltas(c, o).size() == piezas + 1, "salta por los aires");
                prueba.assertTrue(cae.subtract(quita.position()).horizontalDistance() > 5 && cae.subtract(coge.position()).horizontalDistance() < 11, "lejos de quien la quita, y al alcance del otro");
                for (int i = 0; i < 200 && pelea.cae() != null; i++) {
                    quietos.run();
                    // quien la ha quitado no puede cogerla
                    en(vez == 1 ? quita : coge, cae);
                    avanzar(c, 1);
                }
                prueba.assertValueEqual(piezasSueltas(c, o).size(), piezas, "ya no vuela");
                if (vez == 1) prueba.assertTrue(todos.stream().filter(Comico::conCareta).count() == 1 && todos.stream().noneMatch(Comico::sePuedeRematar) && jefe.getHealth() >= vida, "la cogen ellos");
                else {
                    prueba.assertTrue(todos.stream().allMatch(Comico::sePuedeRematar), "se vienen abajo los tres");
                    prueba.assertTrue(herir(todos.get(2), otro, 20) > 19, "y entonces duele");
                }
            }
            // el parry también se la quita; y si cae un hermano, se deja
            for (int i = 0; i < 600 && todos.stream().noneMatch(Comico::conCareta); i++) { quietos.run(); avanzar(c, 1); }
            Comico lleva = todos.stream().filter(Comico::conCareta).findFirst().orElseThrow();
            lleva.iniciar(EnemigoAbismo.Accion.NINGUNA);
            lleva.sufrirParry(otro);
            c.tick();
            prueba.assertTrue(c.mecanica(JefesOctavo.Comedia.class).cae() != null, "con un parry también");
            todos.forEach(v -> v.iniciar(EnemigoAbismo.Accion.NINGUNA));
            jefe.setHealth(1);
            c.tick();
            prueba.assertTrue(jefe.accion() == EnemigoAbismo.Accion.RENDIDO && piezasSueltas(c, o).size() == piezas, "se rinde y no queda nada en el aire");
            prueba.assertTrue(rematarEscena(c, jefe, el, otro), "la escena llega al final");
            for (int i = 0; i < 200 && !c.enemigos().isEmpty(); i++) avanzar(c, 1);
            prueba.assertTrue(c.enemigos().isEmpty(), "se van los tres");
        });
    }

    @GameTest(template = "vacio", batch = "circulo138", timeoutTicks = 600)
    public static void unoAguantaElHiloYElOtroLoCorta(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 14, "casa_grande", el, otro);
            Madre m = (Madre) c.enemigos().get(0);
            Vec3 o = c.en("casa_grande", 0, 0, 0);
            int piezas = piezasSueltas(c, o).size();
            Runnable quietos = () -> {
                enPie(el, otro);
                if (m.estaAtacando() && m.accion() != EnemigoAbismo.Accion.CARGA || m.sePuedeRematar()) m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            };
            levantar(c);
            avanzar(c, 3);
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            JefesOctavo.Cena pelea = c.mecanica(JefesOctavo.Cena.class);
            prueba.assertTrue(herir(m, el, 20) < 8, "entera, apenas");
            ServerPlayer primero = null;
            // la primera la cortan; en la segunda se sienta, y lo levantan
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && pelea.preso() == null; i++) { quietos.run(); en(el, o.add(3, 0, -8)); en(otro, o.add(-3, 0, -8)); avanzar(c, 1); }
                ServerPlayer preso = pelea.preso(), libre = preso == el ? otro : el;
                prueba.assertTrue(preso != null && preso != primero, "llama a uno, y luego al otro");
                primero = preso;
                Vec3 silla = pelea.silla();
                prueba.assertTrue(c.mundo().getBlockState(BlockPos.containing(silla.add(0, 0.1, 0))).isAir() && c.mundo().getBlockState(BlockPos.containing(silla.add(0, 1.1, 0))).isAir(), "la silla está en sitio libre");
                var f = c.faena(Hermano.de(libre));
                prueba.assertTrue(f != null && c.faena(Hermano.de(preso)) == null, "la silla es cosa del otro");
                en(libre, silla.add(1, 0, 0));
                if (vez == 0) {
                    en(preso, silla.add(3, 0, 0));
                    avanzar(c, 1);
                    f.alPulsar().accept(libre);
                    prueba.assertTrue(pelea.preso() == preso && !m.descosida(), "flojo no se corta");
                    en(preso, o.add(silla.x > o.x ? -2 : 2, 0, -6));
                    quietos.run();
                    avanzar(c, 1);
                    f.alPulsar().accept(libre);
                    prueba.assertTrue(pelea.preso() == null && m.descosida() && herir(m, el, 20) > 24, "tirante sí, y se le sueltan las puntadas");
                    for (int i = 0; i < Madre.DESCOSIDA + 5; i++) { quietos.run(); avanzar(c, 1); }
                    prueba.assertTrue(!m.descosida(), "se vuelve a coser");
                } else {
                    en(preso, silla.add(0.5, 0, 0));
                    avanzar(c, 1);
                    prueba.assertTrue(pelea.sentado(), "se sienta");
                    for (int i = 0; i < 40; i++) avanzar(c, 1);
                    en(preso, silla.add(5, 0, 0));
                    for (int i = 0; i < 6; i++) avanzar(c, 1);
                    prueba.assertTrue(preso.position().subtract(silla).horizontalDistance() < 1, "y no se puede levantar solo");
                    for (int i = 0; i < JefesOctavo.Cena.CORTES; i++) c.faena(Hermano.de(libre)).alPulsar().accept(libre);
                    prueba.assertTrue(pelea.preso() == null && !m.descosida(), "lo levanta su hermano");
                }
                prueba.assertTrue(c.faena(Hermano.de(libre)) == null && piezasSueltas(c, o).size() == piezas, "la silla no se queda");
            }
            // segunda fase: cosidos
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            c.tick();
            prueba.assertValueEqual(m.fase(), 2, "cambia de fase");
            for (int i = 0; i < 1500 && !pelea.cosidos(); i++) { quietos.run(); en(el, o.add(5, 0, -8)); en(otro, o.add(-5, 0, -8)); avanzar(c, 1); }
            prueba.assertTrue(pelea.cosidos(), "los cose");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 400 && m.accion() != EnemigoAbismo.Accion.CARGA; i++) {
                    quietos.run();
                    // con la primera, juntos; con la segunda, uno a cada lado
                    double x = vez == 0 ? 1 : 5;
                    en(el, o.add(x, 0, -8));
                    en(otro, o.add(-x, 0, -8));
                    if (m.accion() == EnemigoAbismo.Accion.NINGUNA) m.moveTo(o.x, o.y, o.z + 1);
                    avanzar(c, 1);
                }
                prueba.assertTrue(m.accion() == EnemigoAbismo.Accion.CARGA, "corre a abrazarlos");
                float vida = el.getHealth() + otro.getHealth();
                boolean cogio = false;
                for (int i = 0; i < 120 && m.accion() == EnemigoAbismo.Accion.CARGA; i++) { avanzar(c, 1); cogio |= m.cogio(); }
                if (vez == 0) prueba.assertTrue(cogio && !m.descosida() && el.getHealth() + otro.getHealth() < vida, "juntos, los abraza");
                else prueba.assertTrue(m.descosida() && !pelea.cosidos() && el.getHealth() + otro.getHealth() == vida, "separados, tropieza con el hilo");
            }
            m.coserse();
            m.iniciar(EnemigoAbismo.Accion.NINGUNA);
            m.setHealth(1);
            c.tick();
            prueba.assertTrue(m.accion() == EnemigoAbismo.Accion.RENDIDO, "se rinde");
            prueba.assertTrue(rematarEscena(c, m, el, otro), "la escena llega al final");
        });
    }

    // --- El jefe del octavo -------------------------------------------------------------------------------

    private static Sierpe sierpe(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Sierpe).map(e -> (Sierpe) e).findFirst().orElseThrow(); }

    private static void aFase(GameTestHelper prueba, Circulo c, Sierpe p, int fase, ServerPlayer el, ServerPlayer otro) {
        while (p.fase() < fase) {
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            p.setHealth(1);
            c.tick();
            hasta(c, 80, el, otro, () -> {}, () -> p.accion() != EnemigoAbismo.Accion.CAMBIAR);
        }
        prueba.assertValueEqual(p.fase(), fase, "cambia de fase");
    }

    private static void sanos(ServerPlayer... todos) {
        for (ServerPlayer j : todos) {
            j.setHealth(j.getMaxHealth());
            Combate.proteger(j, 0);
        }
    }

    @GameTest(template = "vacio", batch = "circulo150", timeoutTicks = 1600)
    public static void cadaCaretaHaceLoSuyoYLaQuitanEntreLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 22, "escenario", el, otro);
            levantar(c);
            Sierpe p = sierpe(c);
            empuna(el, Arma.SEGADORA);
            empuna(otro, Arma.BADAJO);
            Vec3 o = c.en("escenario", 0, 0, 0);
            Vec3[] sitio = {o.add(-9, 0, 0), o.add(9, 0, 0)};
            // no hay casi ninguna que alcance a quien hace lo que toca
            Runnable quietos = () -> {
                if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                p.setPos(o);
                en(el, sitio[0]);
                en(otro, sitio[1]);
            };
            java.util.Set<Integer> vistas = new java.util.HashSet<>();
            for (int vez = 0; vez < 7; vez++) {
                sitio[0] = o.add(-9, 0, 0);
                sitio[1] = o.add(9, 0, 0);
                prueba.assertTrue(hasta(c, 500, el, otro, quietos, () -> Automata.actua(c)), "se pone una, la " + vez);
                int cara = p.cara();
                vistas.add(cara);
                prueba.assertTrue(p.cubierto(el) && p.cubierto(otro) && herir(p, el, 20) < 6, "con ella puesta apenas le duele");
                sanos(el, otro);
                // mal hecho: quietos y cada uno por su lado; en la que prohíbe pegar, pegando
                if (cara == 4) sitio[0] = o.add(-3, 0, 0);
                if (cara == 5) {
                    hasta(c, 20, el, otro, quietos, () -> false);
                    pide(el, com.nueveabismos.combate.Paquetes.Tipo.LIGERO);
                }
                boolean[] duele = new boolean[2];
                hasta(c, 200, el, otro, quietos, () -> {
                    // cada tick los deja sanos: hay que apuntarlo sobre la marcha
                    duele[0] |= el.getHealth() < el.getMaxHealth();
                    duele[1] |= otro.getHealth() < otro.getMaxHealth();
                    return !Automata.actua(c);
                });
                prueba.assertTrue(otro.isAlive() && el.isAlive(), "ninguna mata");
                if (cara == 4) prueba.assertTrue(!duele[0] && duele[1], "el agua solo perdona al que está con ella");
                else if (cara == 5) prueba.assertTrue(duele[0] && !duele[1], "le arde solo al que pega");
                else prueba.assertTrue(duele[0] && duele[1], "a quien no hace nada le duele, con la " + cara);
                Combate.detener(el);
                prueba.assertTrue(Automata.floja(c) && p.floja() && !p.abierto(), "y queda floja");
                // uno solo no puede, ni los dos muy separados
                herir(p, el, 5);
                hasta(c, 40 + 4, el, otro, quietos, () -> false);
                herir(p, otro, 5);
                avanzar(c, 1);
                prueba.assertTrue(Automata.floja(c), "uno detrás de otro, no");
                herir(p, el, 5);
                avanzar(c, 1);
                prueba.assertTrue(!Automata.floja(c) && p.abierto() && p.cara() == Sierpe.NINGUNA && herir(p, el, 20) > 19, "los dos casi a la vez, sí");
                p.setHealth(p.getMaxHealth());
            }
            prueba.assertValueEqual(vistas.size(), 7, "salen las siete");
            // y si nadie se la quita, se la vuelve a sujetar
            hasta(c, 500, el, otro, quietos, () -> Automata.actua(c));
            hasta(c, 200, el, otro, quietos, () -> Automata.floja(c));
            sanos(el, otro);
            prueba.assertTrue(hasta(c, 260, el, otro, quietos, () -> !Automata.floja(c)) && !p.abierto(), "se le pasa el rato");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo151", timeoutTicks = 1200)
    public static void cadaPantallaMienteEnLoPropio(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 22, "escenario", el, otro);
            levantar(c);
            Sierpe p = sierpe(c);
            aFase(prueba, c, p, 2, el, otro);
            Vec3 o = c.en("escenario", 0, 0, 0);
            Vec3[] sitio = {o.add(-15, 0, -15), o.add(15, 0, -15)};
            Runnable quietos = () -> {
                if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, sitio[0]);
                en(otro, sitio[1]);
            };
            Hermano a = Hermano.de(el), b = Hermano.de(otro);
            for (int vez = 0; vez < 4; vez++) {
                prueba.assertTrue(hasta(c, 600, el, otro, quietos, () -> Automata.bueno(c, a) != null), "reparte, la " + vez);
                List<Vec3> cuatro = List.of(Automata.bueno(c, a), Automata.bueno(c, b), Automata.falso(c, a), Automata.falso(c, b));
                for (int i = 0; i < 4; i++) for (int k = 0; k < i; k++) prueba.assertTrue(cuatro.get(i).distanceTo(cuatro.get(k)) > 5, "los cuatro, distintos y sin tocarse");
                sanos(el, otro);
                p.setHealth(p.getMaxHealth() * 0.6F);
                // 0: cada uno se fía de sus ojos; 1: bien; 2: solo uno bien; 3: bien, tras un fallo
                boolean bienA = vez != 0, bienB = vez == 1 || vez == 3;
                sitio[0] = bienA ? cuatro.get(0) : cuatro.get(2);
                sitio[1] = bienB ? cuatro.get(1) : cuatro.get(3);
                prueba.assertTrue(p.cubierto(el) && p.cubierto(otro), "mientras, no se la hiere");
                prueba.assertTrue(hasta(c, 420, el, otro, quietos, () -> Automata.bueno(c, a) == null), "y se resuelve");
                prueba.assertTrue(el.getHealth() < el.getMaxHealth() == !bienA && otro.getHealth() < otro.getMaxHealth() == !bienB && el.isAlive() && otro.isAlive(), "solo le duele al que se equivoca, en " + vez);
                prueba.assertTrue(p.abierto() == (bienA && bienB), "y solo con los dos se la engaña, en " + vez);
                sitio[0] = o.add(-15, 0, -15);
                sitio[1] = o.add(15, 0, -15);
            }
            // si cae uno a medias, se espera a que lo levanten
            prueba.assertTrue(hasta(c, 600, el, otro, quietos, () -> Automata.bueno(c, a) != null), "otra más");
            sanos(el, otro);
            el.invulnerableTime = 0;
            el.hurt(el.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(el), "cae uno");
            avanzar(c, 2);
            prueba.assertTrue(Automata.bueno(c, a) == null && !p.cubierto(otro), "y no se le pide a uno solo lo de dos");
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty(), "al reiniciar no queda nada");
        });
    }

    @GameTest(template = "vacio", batch = "circulo152", timeoutTicks = 1200)
    public static void mientrasEscuchaAUnoSeOlvidaDelOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 8, "octavo", 22, "escenario", el, otro);
            levantar(c);
            Sierpe p = sierpe(c);
            aFase(prueba, c, p, 3, el, otro);
            Vec3 o = c.en("escenario", 0, 0, 0);
            boolean[] deja = {false};
            Vec3[] sitio = {o.add(-5, 0, 0), o.add(5, 0, 0)};
            Runnable quietos = () -> {
                if (!deja[0] && p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                p.setPos(o);
                en(el, sitio[0]);
                en(otro, sitio[1]);
                sanos(el, otro);
            };
            prueba.assertTrue(p.cara() == Sierpe.DOBLE && p.cubierto(el) && p.cubierto(otro), "se cubre de los dos");
            ServerPlayer habla = el, pega = otro;
            for (int vez = 0; vez < 3; vez++) {
                ServerPlayer h = habla, x = pega;
                deja[0] = false;
                prueba.assertTrue(hasta(c, 200, el, otro, quietos, () -> c.faena(Hermano.de(h)) != null && p.libre()), "le puede hablar, la " + vez);
                if (vez > 0) prueba.assertTrue(c.faena(Hermano.de(pega)) == null, "y solo él: se turnan");
                deja[0] = true;
                c.faena(Hermano.de(h)).alPulsar().accept(h);
                avanzar(c, 1);
                prueba.assertTrue(p.escuchando() && p.cubierto(h) && !p.cubierto(pega) && herir(p, pega, 10) > 9 && herir(p, h, 10) < 3, "del otro se olvida");
                if (vez == 1) {
                    // si se va, se corta
                    sitio[h == el ? 0 : 1] = o.add(h == el ? -16 : 16, 0, 0);
                    hasta(c, 3, el, otro, quietos, () -> false);
                    prueba.assertTrue(!p.escuchando() && p.cubierto(pega), "de lejos no lo oye");
                    sitio[h == el ? 0 : 1] = o.add(h == el ? -5 : 5, 0, 0);
                } else {
                    prueba.assertTrue(hasta(c, Sierpe.ESCUCHA + 10, el, otro, quietos, () -> p.accion() == EnemigoAbismo.Accion.ATAQUE) && p.getTarget() == h, "se cansa, y muerde al que hablaba");
                    prueba.assertTrue(!p.cubierto(pega), "aún se le puede pegar");
                    prueba.assertTrue(hasta(c, 80, el, otro, quietos, () -> p.cubierto(x)), "y vuelve a cubrirse");
                }
                habla = pega;
                pega = h;
            }
            // con uno en el suelo no hay a quién engañar: se la hiere sin más
            hasta(c, 10, el, otro, quietos, () -> false);
            el.invulnerableTime = 0;
            el.hurt(el.damageSources().generic(), 1000);
            avanzar(c, 2);
            prueba.assertTrue(Caidos.caido(el) && !p.cubierto(otro) && c.faena(Hermano.de(otro)) == null, "con uno solo, no");
            Caidos.ponerEnPie(el);
            p.setHealth(1);
            p.iniciar(EnemigoAbismo.Accion.NINGUNA);
            for (int i = 0; i < 5; i++) c.tick();
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO, "y se rinde: " + p.accion());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "al reiniciar no queda nada");
        });
    }

    @BeforeBatch(batch = "circulo150") public static void previo150(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo150") public static void posterior150(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo151") public static void previo151(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo151") public static void posterior151(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo152") public static void previo152(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo152") public static void posterior152(ServerLevel n) { limpiar(n); }

    // --- El noveno círculo ------------------------------------------------------------------------------

    @BeforeBatch(batch = "circulo160") public static void previo160(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo160") public static void posterior160(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo161") public static void previo161(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo161") public static void posterior161(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo160", timeoutTicks = 600)
    public static void elHieloFinoNoAguantaALosDosJuntos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 1)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Quiebra a = new Quiebra();
            a.empezar(c, List.of("lago", "9", "-11"));
            enPie(el, otro);
            Vec3 aqui = c.en("lago", 3, 0, -22), lejos = c.en("lago", 3, 0, -29);
            BlockPos hielo = BlockPos.containing(aqui).below();
            java.util.function.IntConsumer andar = i -> { en(el, aqui.add(i % 2 * 0.2, 0, 0)); en(otro, lejos.add(i % 2 * 0.2, 0, 0)); };
            for (int i = 0; i < 300; i++) { andar.accept(i); a.tick(c, todos); }
            prueba.assertTrue(a.roturas() == 0 && !a.cruje(Hermano.de(el)), "separados y andando, aguanta");
            // quieto uno: cruje solo bajo él, se raya y, si echa a andar, se le pasa
            for (int i = 0; i < Quiebra.QUIETO + 14; i++) { en(el, aqui); en(otro, lejos.add(i % 2 * 0.2, 0, 0)); a.tick(c, todos); }
            prueba.assertTrue(a.cruje(Hermano.de(el)) && !a.cruje(Hermano.de(otro)) && a.roturas() == 0, "parado, avisa");
            prueba.assertTrue(c.mundo().getBlockState(hielo).is(Registros.HIELO_QUEBRADO.get()), "y se ve la raya");
            for (int i = 0; i < 80; i++) { andar.accept(i); a.tick(c, todos); }
            prueba.assertTrue(!a.cruje(Hermano.de(el)) && c.mundo().getBlockState(hielo).is(Registros.HIELO_FINO.get()), "y se cierra");
            // juntos: avisa y se parte, aunque anden
            for (int i = 0; i < Quiebra.AGUANTA - 2; i++) { en(el, aqui.add(i % 2 * 0.2, 0, 0)); en(otro, aqui.add(2 + i % 2 * 0.2, 0, 0)); a.tick(c, todos); }
            prueba.assertTrue(a.roturas() == 0 && a.cruje(Hermano.de(el)) && a.cruje(Hermano.de(otro)), "primero avisa a los dos");
            for (int i = 0; i < 4; i++) { en(el, aqui.add(i % 2 * 0.2, 0, 0)); en(otro, aqui.add(2 + i % 2 * 0.2, 0, 0)); a.tick(c, todos); }
            prueba.assertTrue(a.roturas() > 0 && c.mundo().getBlockState(hielo).isAir(), "y se parte");
            en(el, aqui.add(0, -2, 0));
            prueba.assertTrue(c.fuera(el), "al agua: vuelve al punto");
            // en firme no pasa nada, y el hueco se hiela
            Vec3 isla = c.en("lago", 9, 0, -11);
            int van = a.roturas();
            boolean fin = false;
            en(el, isla);
            en(otro, c.en("lago", 0, 0, -37));
            for (int i = 0; i < Quiebra.HIELA + 5; i++) fin |= a.tick(c, todos);
            prueba.assertTrue(!fin && a.roturas() == van && c.mundo().getBlockState(hielo).is(Registros.HIELO_FINO.get()), "se vuelve a helar");
            en(otro, isla.add(1, 0, 0));
            prueba.assertTrue(a.tick(c, todos), "con los dos en la isla, se acaba");
            a.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo161", timeoutTicks = 600)
    public static void losBloquesResbalanHastaQueAlguienLosFrena(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 5)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Arrastre a = new Arrastre();
            a.empezar(c, List.of("canal"));
            enPie(el, otro);
            Vec3 fuera = c.en("canal", 0, 0, -14);
            en(el, fuera);
            en(otro, fuera);
            a.tick(c, todos);
            prueba.assertTrue(a.cuantos() == 3 && c.faena(Hermano.SEPULTURERO) == null, "tres, y nada que frenar");
            Runnable golpe = () -> { a.tick(c, todos); c.faena(Hermano.CAMPANERO).alPulsar().accept(otro); };
            java.util.function.BiConsumer<Integer, Runnable> hasta = (k, cada) -> { for (int i = 0; i < 200 && (i == 0 || a.va(k)); i++) { a.tick(c, todos); cada.run(); } };
            // sin freno, hasta el tocón o el muro
            en(otro, Arrastre.centro(c, "canal", -2, 0).add(-2.4, 0, 0));
            golpe.run();
            hasta.accept(2, () -> {});
            prueba.assertTrue(a.casilla(2)[0] == 1 && a.casilla(2)[1] == 0, "no para hasta que topa: " + a.casilla(2)[0]);
            // con Daniel, donde él quiera
            en(otro, Arrastre.centro(c, "canal", -3, -2).add(-2.4, 0, 0));
            golpe.run();
            hasta.accept(0, () -> { var f = c.faena(Hermano.SEPULTURERO); if (f != null && a.casilla(0)[0] == 0) f.alPulsar().accept(el); });
            prueba.assertTrue(a.casilla(0)[0] == 0 && a.casilla(0)[1] == -2, "lo frena en el medio: " + a.casilla(0)[0]);
            // un hermano delante también lo para, y no le hace daño
            float sano = el.getHealth();
            en(el, Arrastre.centro(c, "canal", 0, 1));
            en(otro, Arrastre.centro(c, "canal", 0, -2).add(0, 0, -2.4));
            golpe.run();
            hasta.accept(0, () -> {});
            prueba.assertTrue(a.casilla(0)[1] == 0 && el.getHealth() == sano, "se para delante de él");
            // por el hueco, al agua, y hace de suelo
            en(el, fuera);
            en(otro, Arrastre.centro(c, "canal", 0, 0).add(0, 0, -2.4));
            golpe.run();
            for (int i = 0; i < 100 && a.puestos() == 0; i++) a.tick(c, todos);
            prueba.assertTrue(a.puestos() == 1 && a.cuantos() == 2, "cae y queda de puente");
            prueba.assertTrue(c.mundo().getBlockState(BlockPos.containing(c.en("canal", 0, 0, 6)).below()).is(Registros.HIELO_FIRME.get()), "se pisa");
            // el que se pega al muro lo despega Daniel
            en(otro, Arrastre.centro(c, "canal", 3, -1).add(-2.4, 0, 0));
            golpe.run();
            hasta.accept(0, () -> {});
            prueba.assertTrue(a.casilla(0)[0] == 4, "contra el muro");
            en(el, Arrastre.centro(c, "canal", 1, -1));
            a.tick(c, todos);
            var f = c.faena(Hermano.SEPULTURERO);
            prueba.assertTrue(f != null && f.alcanza(el), "a David no le cabe detrás: tira Daniel");
            f.alPulsar().accept(el);
            prueba.assertTrue(a.casilla(0)[0] == 3 && !a.va(0), "una casilla");
            a.acabar(c);
            prueba.assertTrue(!c.abierta("tempanos") && c.mundo().getBlockState(BlockPos.containing(c.en("canal", 0, 0, 6)).below()).isAir(), "a medias, todo vuelve a su sitio");
            prueba.assertTrue(c.mundo().getBlockState(BlockPos.containing(Arrastre.centro(c, "canal", 3, -1)).above(1).east()).is(Registros.HIELO_CLARO.get()), "los bloques también");
        });
    }

    @BeforeBatch(batch = "circulo162") public static void previo162(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo162") public static void posterior162(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo163") public static void previo163(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo163") public static void posterior163(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo164") public static void previo164(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo164") public static void posterior164(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo162", timeoutTicks = 600)
    public static void encadenadosTumbanLosPostesTirandoALaVez(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 9)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Grilletes a = new Grilletes();
            a.empezar(c, List.of("surcos", "poste_uno", "valla_0", "poste_dos", "valla_1", "poste_tres", "valla_2"));
            enPie(el, otro);
            Vec3 p = a.poste(c, 0);
            // por el mismo lado, o sin tensarla, no hace nada
            en(el, p.add(3, 0, 0));
            en(otro, p.add(3, 0, 6));
            for (int i = 0; i < 100; i++) a.tick(c, todos);
            prueba.assertTrue(!a.tensa() && a.fuerza() == 0, "por el mismo lado, no");
            en(el, p.add(2.2, 0, 0));
            en(otro, p.add(-2.2, 0, 0));
            for (int i = 0; i < 100; i++) a.tick(c, todos);
            prueba.assertTrue(!a.tensa() && a.fuerza() == 0, "floja, tampoco");
            // tirante aguanta lo suyo; si aflojan, lo pierden poco a poco
            en(el, p.add(3.4, 0, 0));
            en(otro, p.add(-3.4, 0, 0));
            for (int i = 0; i < Grilletes.AGUANTA[0] - 5; i++) a.tick(c, todos);
            prueba.assertTrue(a.tensa() && a.van() == 0 && !c.abierta("valla_0"), "aún aguanta");
            en(otro, p.add(-1.8, 0, 0));
            for (int i = 0; i < 20; i++) a.tick(c, todos);
            prueba.assertTrue(a.fuerza() < Grilletes.AGUANTA[0] - 10, "al aflojar se pierde");
            for (int i = 0; i < 3; i++) {
                Vec3 q = a.poste(c, i);
                en(el, q.add(3.4, 0, 0));
                en(otro, q.add(-3.4, 0, 0));
                for (int k = 0; k < 220 && a.van() == i; k++) a.tick(c, todos);
                prueba.assertTrue(a.van() == i + 1 && c.abierta("valla_" + i), "cae el " + i);
            }
            prueba.assertTrue(a.tick(c, todos), "y se acaba");
            // a medias, todo en pie otra vez
            Grilletes otra = new Grilletes();
            otra.empezar(c, List.of("surcos", "poste_uno", "valla_0", "poste_dos", "valla_1"));
            otra.acabar(c);
            prueba.assertTrue(!c.abierta("valla_0") && !c.abierta("valla_1"), "si se corta, vuelve a su sitio");
            c.reiniciarZona();
        });
    }

    @GameTest(template = "vacio", batch = "circulo163", timeoutTicks = 600)
    public static void elReflejoRepiteLosGestosDelOtro(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 11)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Reflejo a = new Reflejo();
            a.empezar(c, List.of("espejo"));
            enPie(el, otro);
            Runnable alSitio = () -> { en(el, a.sitio(c, Hermano.de(el))); en(otro, a.sitio(c, Hermano.de(otro))); el.setOnGround(true); otro.setOnGround(true); };
            // en la primera se puede esperar al otro lo que haga falta
            en(el, a.sitio(c, Hermano.de(el)));
            en(otro, c.en("espejo", 0, 0, -20));
            for (int i = 0; i < 200; i++) a.tick(c, todos);
            prueba.assertTrue(!a.puestos() && a.fallos() == 0 && a.marca() == 0, "sin prisa");
            alSitio.run();
            a.tick(c, todos);
            prueba.assertTrue(a.puestos() && a.guia() == Hermano.CAMPANERO, "empieza David");
            // un salto de verdad: el guía salta, y el otro también
            Runnable quietos = () -> { for (int i = 0; i < 16; i++) { alSitio.run(); a.tick(c, todos); } };
            java.util.function.Consumer<ServerPlayer> salta = j -> { en(j, j.position().add(0, 0.4, 0)); j.setOnGround(false); a.tick(c, todos); };
            quietos.run();
            salta.accept(el);
            prueba.assertTrue(!a.repite(), "el que no guía no cuenta");
            quietos.run();
            salta.accept(otro);
            prueba.assertTrue(a.repite(), "el salto de David");
            quietos.run();
            salta.accept(el);
            prueba.assertTrue(a.marca() == 1 && a.fallos() == 0, "Daniel lo repite");
            // en las demás, si uno llega mucho antes, se vuelve a la anterior
            en(el, a.sitio(c, Hermano.de(el)));
            en(otro, c.en("espejo", -6, 0, -11));
            for (int i = 0; i < Reflejo.PAR + 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.marca() == 0 && a.fallos() == 1, "se empaña");
            // y si tarda en repetir, otra vez el guía
            alSitio.run();
            quietos.run();
            salta.accept(otro);
            for (int i = 0; i < Reflejo.REPITE + 2; i++) { alSitio.run(); a.tick(c, todos); }
            prueba.assertTrue(!a.repite() && a.fallos() == 2 && a.marca() == 0, "tarde");
            boolean fin = false;
            for (int i = 0; i < 200 && !fin; i++) { alSitio.run(); if (a.puestos()) for (ServerPlayer j : todos) a.imitar(c, j); fin = a.tick(c, todos); if (a.marca() == Reflejo.CUANTOS.length) break; }
            prueba.assertTrue(a.marca() == Reflejo.CUANTOS.length && a.fallos() == 2, "hasta el final: " + a.marca());
            a.acabar(c);
        });
    }

    @GameTest(template = "vacio", batch = "circulo164", timeoutTicks = 600)
    public static void laParedSoloSeSubeEntreLosDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 14)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Cordada a = new Cordada();
            a.empezar(c, List.of("barranca"));
            enPie(el, otro);
            Hermano yo = Hermano.de(el), suyo = Hermano.de(otro);
            en(el, a.pie(c, 0));
            en(otro, a.pie(c, 0));
            a.tick(c, todos);
            prueba.assertTrue(c.faena(suyo) != null && c.faena(yo) == null, "primero pone las manos David");
            c.faena(suyo).alPulsar().accept(otro);
            a.tick(c, todos);
            prueba.assertTrue(a.manos() && c.faena(yo) != null && c.faena(yo).alcanza(el), "y Daniel puede subir");
            // se aparta: se acabó
            en(otro, a.pie(c, 0).add(-5, 0, -2));
            a.tick(c, todos);
            prueba.assertTrue(!a.manos(), "si se aparta, no");
            en(otro, a.pie(c, 0));
            a.tick(c, todos);
            c.faena(suyo).alPulsar().accept(otro);
            a.tick(c, todos);
            c.faena(yo).alPulsar().accept(el);
            prueba.assertTrue(el.getDeltaMovement().y > 0.8 && el.hurtMarked, "sale hacia arriba");
            // aunque el retraso se coma el salto, acaba arriba
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            prueba.assertTrue(a.nivel(yo) == 1 && el.position().distanceTo(a.borde(c, 0)) < 1, "arriba");
            // para izarlo hacen falta los dos a la vez
            en(el, a.borde(c, 0));
            a.tick(c, todos);
            c.faena(yo).alPulsar().accept(el);
            for (int i = 0; i < Cordada.JUNTOS + 3; i++) a.tick(c, todos);
            c.faena(suyo).alPulsar().accept(otro);
            prueba.assertTrue(a.izados() == 0, "tarde");
            c.faena(yo).alPulsar().accept(el);
            prueba.assertTrue(a.izados() == 1, "a la vez, sí");
            for (int i = 0; i < 40; i++) a.tick(c, todos);
            prueba.assertTrue(a.nivel(suyo) == 1, "los dos en el primer escalón");
            // en el siguiente se cambian los papeles
            en(el, a.pie(c, 1));
            en(otro, a.pie(c, 1));
            a.tick(c, todos);
            prueba.assertTrue(c.faena(yo) != null && c.faena(suyo) == null, "ahora las pone Daniel");
            // el que se cae vuelve a estar abajo, y el otro se lo encuentra todo como antes
            en(otro, a.pie(c, 0));
            a.tick(c, todos);
            prueba.assertTrue(a.nivel(suyo) == 0 && c.faena(yo) != null && c.faena(suyo) != null, "se le vuelve a izar");
            // el viento llega, y quien pone las manos no se mueve
            boolean sopla = false;
            for (int i = 0; i < Cordada.CALMA + Cordada.AVISO + 5; i++) { a.tick(c, todos); sopla |= a.sopla(); }
            prueba.assertTrue(sopla && !a.sujeto(el), "sopla");
            boolean fin = false;
            for (int i = 0; i < 900 && !fin; i++) {
                for (ServerPlayer j : todos) {
                    Vec3 m = a.meta(c, Hermano.de(j));
                    if (m != null) en(j, m);
                    j.setOnGround(true);
                    var f = c.faena(Hermano.de(j));
                    if (f != null && f.alcanza(j)) f.alPulsar().accept(j);
                }
                fin = a.tick(c, todos);
            }
            prueba.assertTrue(fin && a.nivel(yo) == 3 && a.nivel(suyo) == 3, "los dos arriba");
            a.acabar(c);
        });
    }

    @BeforeBatch(batch = "circulo165") public static void previo165(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo165") public static void posterior165(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo166") public static void previo166(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo166") public static void posterior166(ServerLevel n) { limpiar(n); }

    /** Cada uno pulsa lo que se le ofrece, si está a su alcance. */
    private static boolean pulsaLoSuyo(Circulo c, ServerPlayer j) {
        var f = c.faena(Hermano.de(j));
        if (f == null || !f.alcanza(j)) return false;
        f.alPulsar().accept(j);
        return true;
    }

    @GameTest(template = "vacio", batch = "circulo165", timeoutTicks = 600)
    public static void laHogueraSeApagaSiNadieTapaElViento(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 19)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Lumbre a = new Lumbre();
            a.empezar(c, List.of("vigilia"));
            enPie(el, otro);
            BlockPos hoguera = BlockPos.containing(c.en("vigilia", 0, 0, 0)), monton = hoguera.subtract(c.origen());
            c.flecha(monton);
            a.flecha(c, monton);
            prueba.assertTrue(!a.arde(), "sin leña no prende");
            // dos haces cada uno
            for (int i = 0; i < 40 && a.puestos() < 4; i++) {
                a.tick(c, todos);
                for (ServerPlayer j : todos) { en(j, a.meta(c, Hermano.de(j))); pulsaLoSuyo(c, j); }
            }
            prueba.assertTrue(a.puestos() == 4 && !a.arde() && a.prende(c) != null, "la leña está puesta: " + a.puestos());
            a.flecha(c, monton);
            prueba.assertTrue(a.arde() && a.fuerza() == Lumbre.EMPIEZA && a.prende(c) == null, "prende con una flecha");
            // nadie tapa: se apaga y hay que volver a prenderla, sin buscar más leña
            for (int i = 0; i < Lumbre.CALMA + Lumbre.AVISO + Lumbre.SOPLA && a.arde(); i++) a.tick(c, todos);
            prueba.assertTrue(!a.arde() && a.apagones() == 1 && a.rafagas() == 0 && a.puestos() == 4, "el viento la apaga");
            a.flecha(c, monton);
            for (int i = 0; i < Lumbre.CALMA; i++) a.tick(c, todos);
            // en su sitio, pero sin cubrirse, no vale; en guardia, sí
            en(el, a.abrigo(c));
            prueba.assertTrue(a.avisa() && !a.tapado(c), "hay que cubrirse");
            pide(el, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO);
            prueba.assertTrue(a.tapado(c), "en guardia");
            for (int i = 0; i < Lumbre.AVISO + Lumbre.SOPLA; i++) a.tick(c, todos);
            prueba.assertTrue(a.rafagas() == 1 && a.fuerza() == Lumbre.EMPIEZA, "ni la mueve: " + a.fuerza());
            // la siguiente viene de otro lado
            for (int i = 0; i < Lumbre.CALMA; i++) a.tick(c, todos);
            prueba.assertTrue(a.avisa() && !a.tapado(c), "hay que cambiar de sitio");
            // soplar tiene su ritmo
            en(otro, a.fuelle(c));
            a.tick(c, todos);
            int van = a.fuerza();
            pulsaLoSuyo(c, otro);
            pulsaLoSuyo(c, otro);
            prueba.assertTrue(a.fuerza() == van + Lumbre.SOPLIDO, "no por darle deprisa");
            boolean fin = false;
            for (int i = 0; i < 1500 && !fin; i++) {
                for (ServerPlayer j : todos) { en(j, a.meta(c, Hermano.de(j))); a.imitar(c, j); }
                if (a.fuerza() == 0) a.flecha(c, monton);
                if (a.arde()) pulsaLoSuyo(c, otro);
                fin = a.tick(c, todos);
            }
            prueba.assertTrue(fin && a.rafagas() == Lumbre.RAFAGAS && a.apagones() == 1, "arde del todo");
            a.acabar(c);
            prueba.assertTrue(c.mundo().getBlockState(hoguera).isAir(), "sin «abrir», todo vuelve a su sitio");
            c.abrir("hoguera");
            prueba.assertTrue(c.mundo().getBlockState(hoguera).is(net.minecraft.world.level.block.Blocks.CAMPFIRE), "y abierta, arde");
        });
    }

    @GameTest(template = "vacio", batch = "circulo166", timeoutTicks = 600)
    public static void laTapaSoloBajaSiSueltanALaPar(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 20)), List.of(el, otro));
            List<ServerPlayer> todos = List.of(el, otro);
            Sogas a = new Sogas();
            a.empezar(c, List.of("brocal", "tapa", "fosa"));
            enPie(el, otro);
            Hermano yo = Hermano.de(el), suyo = Hermano.de(otro);
            Runnable alSitio = () -> { for (ServerPlayer j : todos) en(j, a.sitio(c, a.trabada() != null ? a.trabada() : Hermano.de(j))); };
            alSitio.run();
            a.tick(c, todos);
            prueba.assertTrue(pulsaLoSuyo(c, el), "suelta la suya");
            for (int i = 0; i < Sogas.ESPERA + 2; i++) a.tick(c, todos);
            prueba.assertTrue(a.baja() == 0 && a.resbalones() == 1 && c.faena(yo) != null, "solo, no baja y se vuelve atrás");
            // si el otro no está subido, tampoco
            pulsaLoSuyo(c, el);
            a.tick(c, todos);
            en(el, c.en("brocal", 0, 0, -10));
            pulsaLoSuyo(c, otro);
            for (int i = 0; i < 10; i++) a.tick(c, todos);
            prueba.assertTrue(a.baja() == 0, "hay que estar los dos encima");
            for (int i = 0; i < Sogas.ESPERA + 2; i++) a.tick(c, todos);
            alSitio.run();
            a.tick(c, todos);
            pulsaLoSuyo(c, el);
            pulsaLoSuyo(c, otro);
            prueba.assertTrue(a.moviendo(), "a la par, sí");
            BlockPos centro = BlockPos.containing(c.en("brocal", 0, 0, 13)).below();
            for (int i = 0; i < 100 && a.moviendo(); i++) {
                a.tick(c, todos);
                prueba.assertTrue(!c.mundo().getBlockState(centro.below(a.baja())).isAir(), "siempre hay tabla debajo");
            }
            prueba.assertTrue(a.baja() == Sogas.TRAMO && c.mundo().getBlockState(centro).isAir(), "un tramo: " + a.baja());
            // el que se cae de la tapa vuelve a ella
            en(el, c.en("brocal", 0, -20, 13));
            a.tick(c, todos);
            prueba.assertTrue(el.position().distanceTo(a.sitio(c, yo)) < 1, "nadie se queda atrás");
            // hasta que se traba una: el suyo no puede, el otro sí
            for (int i = 0; i < 400 && a.trabada() == null; i++) { alSitio.run(); a.tick(c, todos); if (a.trabada() == null) for (ServerPlayer j : todos) pulsaLoSuyo(c, j); }
            prueba.assertTrue(a.trabada() == Hermano.SEPULTURERO, "se traba la de Daniel");
            int van = a.baja();
            alSitio.run();
            a.tick(c, todos);
            prueba.assertTrue(c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) != null && !a.moviendo(), "la suelta David");
            // a medias, si se reinicia, la tapa está arriba
            a.acabar(c);
            prueba.assertTrue(van > 0 && !c.mundo().getBlockState(centro).isAir() && c.mundo().getBlockState(centro.below(van)).isAir(), "vuelve arriba");
            Sogas otra = new Sogas();
            otra.empezar(c, List.of("brocal", "tapa", "fosa"));
            boolean fin = false;
            for (int i = 0; i < 3000 && !fin; i++) {
                for (ServerPlayer j : todos) { en(j, otra.meta(c, Hermano.de(j)) == null ? j.position() : otra.meta(c, Hermano.de(j))); pulsaLoSuyo(c, j); }
                fin = otra.tick(c, todos);
            }
            prueba.assertTrue(fin && otra.baja() == otra.hondo(), "hasta el fondo: " + otra.baja());
            otra.acabar(c);
            c.abrir("tapa");
            c.abrir("sogas");
            prueba.assertTrue(c.mundo().getBlockState(centro).isAir() && c.mundo().getBlockState(centro.offset(4, -5, 0)).is(net.minecraft.world.level.block.Blocks.CHAIN), "las sogas quedan tendidas");
        });
    }

    // --- Noveno círculo: peleas -------------------------------------------------------------------

    @BeforeBatch(batch = "circulo167") public static void previo167(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo167") public static void posterior167(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo168") public static void previo168(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo168") public static void posterior168(ServerLevel n) { limpiar(n); }

    @GameTest(template = "vacio", batch = "circulo167", timeoutTicks = 400)
    public static void laVentiscaSeRechazaEspaldaConEspalda(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enPelea(prueba, 9, "noveno", 6, "camino", el, otro);
            List<ServerPlayer> todos = List.of(el, otro);
            for (int vez = 0; vez < 2; vez++) {
                levantar(c);
                EnemigoAbismo e = c.enemigos().stream().filter(EnemigoAbismo::isAlive).findFirst().orElseThrow();
                Espaldas k = new Espaldas();
                k.empezar(c, List.of("200"));
                en(el, c.en("camino", 0, 0, 0));
                en(otro, c.en("camino", 0, 0, 8));
                for (int i = 0; i < Espaldas.PRIMERA + 20 && !k.soplando(); i++) { enPie(el, otro); k.tick(c, todos); }
                prueba.assertTrue(k.soplando(), "se levanta");
                enPie(el, otro);
                Vec3 p = c.en("camino", 2, 0, 1);
                e.moveTo(p.x, p.y, p.z);
                e.setHealth(e.getMaxHealth());
                if (vez == 0) {
                    en(otro, c.en("camino", 0, 0, 1.5));
                    otro.setYRot(0);
                    el.setYRot(0);
                    for (int i = 0; i < Espaldas.JUNTOS + 5; i++) k.tick(c, todos);
                    prueba.assertTrue(k.soplando() && !Espaldas.espaldas(el, otro), "juntos no basta");
                    el.setYRot(180);
                    prueba.assertTrue(Espaldas.espaldas(el, otro), "cada uno a su lado");
                    k.tick(c, todos);
                    float vida = el.getHealth();
                    el.invulnerableTime = 0;
                    el.hurt(el.damageSources().mobAttack(e), 5);
                    prueba.assertTrue(el.getHealth() == vida, "mientras aguantan no les entra nada");
                    for (int i = 0; i < Espaldas.JUNTOS; i++) k.tick(c, todos);
                    prueba.assertTrue(!k.soplando() && (!e.isAlive() || e.getHealth() < e.getMaxHealth()), "la rechazan sobre ellos");
                    prueba.assertTrue(!(e instanceof com.nueveabismos.entidad.Gelido g) || !g.helado(), "y les parte el hielo");
                } else {
                    for (int i = 0; i <= Espaldas.AVISO + Espaldas.DURA + 1; i++) k.tick(c, todos);
                    prueba.assertTrue(!k.soplando() && el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth(), "separados, los hiela a los dos");
                    prueba.assertTrue(e.getHealth() == e.getMaxHealth(), "y a ellos no les hace nada");
                }
                k.acabar(c);
            }
        });
    }

    @GameTest(template = "vacio", batch = "circulo168", timeoutTicks = 600)
    public static void enLaNaveCadaUnoPeleaEnSuMitad(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = circulo(prueba, Circulos.BASE + 9, "noveno", Progreso.leer(datos(Circulos.BASE + 9, 4)), List.of(el, otro));
            Automata a = new Automata(c, List.of(el, otro));
            double medio = c.en("nave", 0, 0, 0).x;
            java.util.Set<EnemigoAbismo> vistos = new java.util.HashSet<>();
            for (int i = 0; i < 6000 && el.position().distanceTo(c.en("canal", 0, 0, 0)) > 20; i++) {
                a.tick();
                for (EnemigoAbismo e : c.mundo().getEntitiesOfClass(EnemigoAbismo.class, new net.minecraft.world.phys.AABB(BlockPos.containing(c.en("nave", 0, 0, 0))).inflate(32), EnemigoAbismo::isAlive)) {
                    if (!vistos.add(e)) continue;
                    ServerPlayer suyo = Math.abs(e.getX() - medio) < 0.5 ? null : e.getX() > medio ? el : otro;
                    prueba.assertTrue(suyo != null && (suyo.getX() > medio) == (e.getX() > medio), "sale en su mitad");
                }
            }
            prueba.assertTrue(vistos.size() >= 20, "tres tandas para cada uno: " + vistos.size());
        });
    }

    // --- Noveno círculo: jefes menores ------------------------------------------------------------

    @BeforeBatch(batch = "circulo169") public static void previo169(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo169") public static void posterior169(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo170") public static void previo170(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo170") public static void posterior170(ServerLevel n) { limpiar(n); }

    /** Los dos a la pelea especial de esa sala, con sus enemigos ya en pie. */
    private static Circulo enEspecial(GameTestHelper prueba, int zona, String sala, String java, int cuantos, ServerPlayer el, ServerPlayer otro) {
        Circulo c = enPelea(prueba, 9, "noveno", zona, sala, el, otro);
        List.copyOf(c.enemigos()).forEach(net.minecraft.world.entity.Entity::discard);
        c.reiniciarZona();
        c.saltarAPelea(java);
        for (int i = 0; i < 400 && c.enemigos().size() < cuantos; i++) c.tick();
        prueba.assertValueEqual(c.enemigos().size(), cuantos, "salen todos");
        for (ServerPlayer j : List.of(el, otro)) Combate.proteger(j, 0);
        levantar(c);
        avanzar(c, 2);
        levantar(c);
        avanzar(c, 2);
        return c;
    }

    @GameTest(template = "vacio", batch = "circulo169", timeoutTicks = 600)
    public static void lasDosCadenasSeTraban(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enEspecial(prueba, 10, "eras", "encadenados", 2, el, otro);
            List<Encadenado> dos = c.enemigos().stream().map(e -> (Encadenado) e).toList();
            Encadenado jefe = dos.stream().filter(e -> !e.esCopia()).findFirst().orElseThrow(), copia = dos.stream().filter(e -> e != jefe).findFirst().orElseThrow();
            JefesNoveno.Cadena pelea = c.mecanica(JefesNoveno.Cadena.class);
            Vec3 o = c.en("eras", 0, 0, 0);
            Runnable quietos = () -> {
                enPie(el, otro);
                dos.forEach(e -> { if (e.estaAtacando() && e.accion() != EnemigoAbismo.Accion.CARGA) e.iniciar(EnemigoAbismo.Accion.NINGUNA); });
            };
            prueba.assertTrue(jefe.muerto() != copia.muerto(), "son dos distintos");
            prueba.assertTrue(c.mecanica(com.nueveabismos.circulo.Grilletes.class) != null, "y los hermanos siguen encadenados");
            quietos.run();
            prueba.assertTrue(herir(jefe, el, 20) < 8, "de pie, apenas");
            // en la primera no la cruzan y lo recoge; en la segunda, sí
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && pelea.estado() != JefesNoveno.Cadena.Estado.TENDIDO; i++) { quietos.run(); en(el, o.add(3, 0, -8)); en(otro, o.add(-3, 0, -8)); avanzar(c, 1); }
                prueba.assertTrue(pelea.estado() == JefesNoveno.Cadena.Estado.TENDIDO && pelea.lanza() == jefe && pelea.arrojado() == copia, "el que mató arroja al otro");
                Vec3 p = pelea.lanza().position(), q = pelea.arrojado().position(), m = p.lerp(q, 0.5), u = q.subtract(p).multiply(1, 0, 1).normalize(), l = new Vec3(u.z, 0, -u.x);
                prueba.assertTrue(q.subtract(p).horizontalDistance() > 4 && Math.abs(q.y - p.y) < 1.5, "la cadena queda tendida en el suelo");
                if (vez == 0) {
                    // los dos del mismo lado, o cruzada pero floja: no vale
                    for (int i = 0; i < 40; i++) { quietos.run(); en(el, m.add(l.scale(2))); en(otro, m.add(l.scale(8))); avanzar(c, 1); }
                    prueba.assertTrue(pelea.trabada() == 0, "del mismo lado no se traba");
                    for (int i = 0; i < 40; i++) { quietos.run(); en(el, m.add(l.scale(1.5))); en(otro, m.add(l.scale(-1.5))); avanzar(c, 1); }
                    prueba.assertTrue(pelea.trabada() == 0, "floja, tampoco");
                    float vida = jefe.getHealth();
                    for (int i = 0; i < 300 && pelea.estado() != JefesNoveno.Cadena.Estado.NADA; i++) { quietos.run(); en(el, m.add(l.scale(6))); en(otro, m.add(l.scale(8))); avanzar(c, 1); }
                    prueba.assertTrue(jefe.getHealth() > vida && copia.position().distanceTo(p) < 4 && dos.stream().noneMatch(Encadenado::sePuedeRematar), "lo recoge");
                } else {
                    for (int i = 0; i < JefesNoveno.Cadena.TRABA + 4 && !jefe.sePuedeRematar(); i++) { quietos.run(); en(el, m.add(l.scale(3.4))); en(otro, m.add(l.scale(-3.4))); avanzar(c, 1); }
                    prueba.assertTrue(dos.stream().allMatch(Encadenado::sePuedeRematar), "al trabarse, se caen los dos");
                    prueba.assertTrue(herir(copia, otro, 20) > 19, "y entonces duele");
                    avanzar(c, 2);
                }
            }
            // segunda fase, aunque lo pille con el otro en el aire: corren con la cadena tendida
            dos.forEach(e -> e.iniciar(EnemigoAbismo.Accion.NINGUNA));
            for (int i = 0; i < 900 && pelea.estado() != JefesNoveno.Cadena.Estado.VOLTEA; i++) { quietos.run(); en(el, o.add(3, 0, -8)); en(otro, o.add(-3, 0, -8)); avanzar(c, 1); }
            avanzar(c, 20);
            jefe.setHealth(1);
            c.tick();
            prueba.assertTrue(pelea.estado() == JefesNoveno.Cadena.Estado.NADA && copia.position().y - o.y < 0.6, "lo deja en el suelo");
            c.tick();
            prueba.assertValueEqual(jefe.fase(), 2, "cambia de fase");
            for (int vez = 0; vez < 2; vez++) {
                double x = vez == 0 ? 0.6 : 1;
                for (int i = 0; i < 2500 && pelea.estado() != JefesNoveno.Cadena.Estado.SIEGA; i++) { quietos.run(); en(el, o.add(x, 0, -6)); en(otro, o.add(-x, 0, -6)); avanzar(c, 1); }
                prueba.assertTrue(pelea.estado() == JefesNoveno.Cadena.Estado.SIEGA, "tienden la cadena");
                enPie(el, otro);
                float vida = el.getHealth() + otro.getHealth();
                for (int i = 0; i < 160 && pelea.estado() == JefesNoveno.Cadena.Estado.SIEGA; i++) {
                    en(el, o.add(x, 0, -6));
                    en(otro, o.add(-x, 0, -6));
                    for (ServerPlayer j : List.of(el, otro)) {
                        Combate.proteger(j, 0);
                        j.invulnerableTime = 0;
                        if (vez == 1 && Combate.movimiento(j) != Movimiento.BLOQUEO) Combate.recibir(j, new Paquetes.Accion(Paquetes.Tipo.BLOQUEO_INICIO, 0, 0));
                    }
                    avanzar(c, 1);
                }
                if (vez == 0) prueba.assertTrue(el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth() && dos.stream().noneMatch(Encadenado::sePuedeRematar), "sin guardia se los llevan");
                else prueba.assertTrue(dos.stream().allMatch(Encadenado::sePuedeRematar) && el.getHealth() + otro.getHealth() == vida, "juntos y en guardia la paran");
            }
            dos.forEach(e -> e.iniciar(EnemigoAbismo.Accion.NINGUNA));
            jefe.setHealth(1);
            c.tick();
            prueba.assertTrue(jefe.accion() == EnemigoAbismo.Accion.RENDIDO, "se rinden");
            prueba.assertTrue(rematarEscena(c, jefe, el, otro), "la escena llega al final");
            for (int i = 0; i < 200 && !c.enemigos().isEmpty(); i++) avanzar(c, 1);
            prueba.assertTrue(c.enemigos().isEmpty(), "se van los dos");
        });
    }

    @GameTest(template = "vacio", batch = "circulo170", timeoutTicks = 600)
    public static void unoSujetaLaPuntaYElOtroPegaEnLaRaiz(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = enEspecial(prueba, 16, "percha", "ala", 1, el, otro);
            Ala a = (Ala) c.enemigos().get(0);
            JefesNoveno.Vuelo pelea = c.mecanica(JefesNoveno.Vuelo.class);
            Vec3 o = c.en("percha", 0, 0, 0);
            int piezas = piezasSueltas(c, o).size();
            Runnable quietos = () -> {
                enPie(el, otro);
                if (a.estaAtacando() && a.accion() != EnemigoAbismo.Accion.CARGA) a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            };
            quietos.run();
            prueba.assertTrue(herir(a, el, 20) < 8, "tapada, apenas");
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 900 && pelea.estado() != JefesNoveno.Vuelo.Estado.CLAVADA; i++) { quietos.run(); en(el, o.add(3, 0, -4)); en(otro, o.add(-3, 0, -4)); avanzar(c, 1); }
                prueba.assertTrue(a.clavada(), "se clava");
                avanzar(c, 1);
                ServerPlayer tiene = vez == 0 ? el : otro, pega = vez == 0 ? otro : el;
                Vec3 punta = a.punta(), raiz = a.position().add(0, 0, -2.5);
                prueba.assertTrue(c.faena(Hermano.SEPULTURERO) != null && c.faena(Hermano.CAMPANERO) != null, "la puede sujetar cualquiera");
                prueba.assertTrue(herir(a, pega, 20) < 8, "sin nadie en la punta sigue tapada");
                Vec3 lado = new Vec3(punta.z - a.getZ(), 0, a.getX() - punta.x).normalize().scale(1.6);
                en(tiene, punta.add(lado));
                en(pega, raiz);
                c.faena(Hermano.de(tiene)).alPulsar().accept(tiene);
                avanzar(c, 1);
                prueba.assertTrue(pelea.quien() == tiene && c.faena(Hermano.de(pega)) == null && herir(a, pega, 20) > 22, "sujeta, le duele en la raíz");
                for (int i = 0; i < 60; i++) {
                    quietos.run();
                    en(tiene, punta.add(lado));
                    if (i % 10 == 0) c.faena(Hermano.de(tiene)).alPulsar().accept(tiene);
                    avanzar(c, 1);
                }
                prueba.assertTrue(pelea.quien() == tiene, "la aguanta");
                for (int i = 0; i < JefesNoveno.Vuelo.AGARRE + 2; i++) { quietos.run(); avanzar(c, 1); }
                prueba.assertTrue(pelea.quien() == null && herir(a, pega, 20) < 8, "si la suelta, se vuelve a tapar");
                for (int i = 0; i < 120 && a.clavada(); i++) { quietos.run(); avanzar(c, 1); }
                prueba.assertTrue(!a.clavada() && c.faena(Hermano.SEPULTURERO) == null && c.faena(Hermano.CAMPANERO) == null, "y al cabo se suelta");
            }
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            a.setHealth(1);
            c.tick();
            prueba.assertValueEqual(a.fase(), 2, "cambia de fase");
            // al primer vendaval, uno fuera; al segundo, los dos detrás de la pluma
            for (int vez = 0; vez < 2; vez++) {
                for (int i = 0; i < 2500 && pelea.estado() != JefesNoveno.Vuelo.Estado.VENDAVAL; i++) { quietos.run(); en(el, o.add(1, 0, -6)); en(otro, o.add(-1, 0, -6)); avanzar(c, 1); }
                Vec3 pluma = pelea.pluma();
                prueba.assertTrue(pluma != null && piezasSueltas(c, o).size() == piezas + 1, "suelta una pluma");
                Vec3 u = pluma.subtract(a.position()).multiply(1, 0, 1).normalize(), l = new Vec3(u.z, 0, -u.x);
                enPie(el, otro);
                for (int i = 0; i < 260 && pelea.estado() == JefesNoveno.Vuelo.Estado.VENDAVAL; i++) {
                    en(el, pluma.add(u.scale(1.4)).add(l.scale(0.6)));
                    en(otro, vez == 0 ? pluma.add(u.scale(1.4)).add(l.scale(-4)) : pluma.add(u.scale(1.4)).add(l.scale(-0.6)));
                    for (ServerPlayer j : List.of(el, otro)) { Combate.proteger(j, 0); j.invulnerableTime = 0; }
                    avanzar(c, 1);
                }
                prueba.assertTrue(pelea.pluma() == null && piezasSueltas(c, o).size() == piezas, "la pluma no se queda");
                prueba.assertTrue(el.getHealth() == el.getMaxHealth(), "detrás no llega el viento");
                if (vez == 0) prueba.assertTrue(otro.getHealth() < otro.getMaxHealth() && !a.sePuedeRematar(), "fuera, sí");
                else prueba.assertTrue(otro.getHealth() == otro.getMaxHealth() && a.sePuedeRematar() && herir(a, el, 20) > 19, "los dos dentro, se agota");
            }
            a.iniciar(EnemigoAbismo.Accion.NINGUNA);
            a.setHealth(1);
            c.tick();
            prueba.assertTrue(a.accion() == EnemigoAbismo.Accion.RENDIDO, "se rinde");
            prueba.assertTrue(rematarEscena(c, a, el, otro), "la escena llega al final");
        });
    }

    // --- El último jefe -----------------------------------------------------------------------------------

    private static Circulo conElCaido(GameTestHelper prueba, ServerPlayer el, ServerPlayer otro) {
        Circulo c = enPelea(prueba, 9, "noveno", 21, "fosa", el, otro);
        levantar(c);
        return c;
    }

    private static int alas(Circulo c) { return (int) java.util.stream.Stream.of("ala_0_i", "ala_0_d", "ala_1_i", "ala_1_d", "ala_2_i").filter(c::abierta).count(); }

    @GameTest(template = "vacio", batch = "circulo201", timeoutTicks = 1200)
    public static void lasAlasSePartenDeDosEnDos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = conElCaido(prueba, el, otro);
            prueba.assertTrue(hasta(c, 200, el, otro, () -> {}, () -> c.enemigos().size() == 2 && Automata.nudo(c, -1) != null && Automata.nudo(c, 1).papel() == Caido.Papel.NUDO), "salen los dos nudos");
            boolean[] guardia = {false, false};
            Runnable quietos = () -> {
                Caido a = Automata.nudo(c, -1), b = Automata.nudo(c, 1);
                for (Caido x : new Caido[] {a, b}) if (x.estaAtacando()) x.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, a.position().add(3, 0, 0));
                en(otro, b.position().add(-3, 0, 0));
                if (guardia[0]) pide(el, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO); else Combate.detener(el);
                if (guardia[1]) pide(otro, com.nueveabismos.combate.Paquetes.Tipo.BLOQUEO_INICIO); else Combate.detener(otro);
            };
            for (int par = 0; par < 2; par++) {
                int cual = par;
                prueba.assertTrue(hasta(c, 100, el, otro, quietos, () -> Automata.par(c) == cual && !Automata.nudo(c, 1).surgiendo() && !Automata.nudo(c, -1).surgiendo() && Automata.nudo(c, 1).papel() == Caido.Papel.NUDO), "el par " + par);
                Caido a = Automata.nudo(c, -1), b = Automata.nudo(c, 1);
                prueba.assertTrue(a.position().distanceTo(b.position()) > 40, "uno a cada lado");
                // el viento: sin quien lo pare, los dos tapados; con él, solo el que bate
                guardia[0] = guardia[1] = false;
                prueba.assertTrue(hasta(c, 200, el, otro, quietos, () -> Automata.sopla(c) != 0), "bate una");
                int lado = Automata.sopla(c);
                Caido bate = Automata.nudo(c, lado), libre = Automata.nudo(c, -lado);
                prueba.assertTrue(bate.cubierto(el) && libre.cubierto(el) && herir(libre, lado > 0 ? el : otro, 10 / libre.dureza()) < 3, "el viento las hiela a las dos");
                guardia[lado > 0 ? 1 : 0] = true;
                hasta(c, 2, el, otro, quietos, () -> false);
                prueba.assertTrue(bate.cubierto(el) && !libre.cubierto(el) && herir(libre, lado > 0 ? el : otro, 10 / libre.dureza()) > 14, "si uno lo para, el otro hiere, y más");
                guardia[0] = guardia[1] = false;
                prueba.assertTrue(hasta(c, 200, el, otro, quietos, () -> Automata.sopla(c) == 0 && !a.cubierto(el) && !b.cubierto(el)), "y amaina");
                // una sola se vuelve a helar
                herir(a, el, 5000);
                prueba.assertTrue(a.rajado() >= 1 && herir(a, el, 50) == 0, "una rajada del todo no da para más");
                prueba.assertTrue(alas(c) == par * 2, "y no se parte sola");
                prueba.assertTrue(hasta(c, 200, el, otro, quietos, () -> a.rajado() < 1) && Automata.par(c) == par, "si la otra tarda, se rehace");
                prueba.assertTrue(hasta(c, 300, el, otro, quietos, () -> Automata.sopla(c) == 0 && !a.cubierto(el) && !b.cubierto(el)), "calma");
                herir(a, el, 5000);
                herir(b, otro, 5000);
                avanzar(c, 1);
                prueba.assertTrue(alas(c) == par * 2 + 2, "las dos a la vez, sí: " + alas(c));
            }
            Caido j = Automata.nudo(c, 1);
            prueba.assertTrue(hasta(c, 200, el, otro, () -> {}, () -> j.fase() == 2), "y cambia de fase");
            prueba.assertTrue(Math.abs(j.getHealth() / j.getMaxHealth() - 0.76F) < 0.02F, "con la vida que toca: " + j.getHealth() / j.getMaxHealth());
            c.reiniciarZona();
            prueba.assertTrue(c.enemigos().isEmpty() && alas(c) == 0, "al reiniciar, las alas vuelven a su sitio");
        });
    }

    @GameTest(template = "vacio", batch = "circulo202", timeoutTicks = 1600)
    public static void cadaHermanoDistingueSoloUnaCara(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = conElCaido(prueba, el, otro);
            Caido p = (Caido) c.enemigos().get(0);
            for (int i = 0; i < 300 && p.fase() < 2; i++) {
                enPie(el, otro);
                if (p.libre()) p.setHealth(1);
                avanzar(c, 1);
            }
            prueba.assertTrue(p.getMaxHealth() == 1024 && Math.abs(p.dureza() - 0.32F) < 0.001F, "la vida es la que cabe, y aguanta como si fuera más");
            prueba.assertTrue(p.fase() == 2 && alas(c) == 4, "saltando la primera, las alas caen igual");
            Vec3 o = c.en("fosa", 0, 0, -28);
            Runnable quietos = () -> {
                for (EnemigoAbismo e : c.enemigos()) if (e.estaAtacando()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, o.add(-2, 0, 0));
                en(otro, o.add(2, 0, 0));
            };
            java.util.function.BooleanSupplier duda = () -> Automata.ronda(c).equals("DUDA") && !Automata.callada(c).surgiendo();
            for (int vez = 0; vez < 4; vez++) {
                prueba.assertTrue(hasta(c, 500, el, otro, quietos, duda), "salen las tres, la " + vez);
                hasta(c, 30, el, otro, quietos, () -> false);
                Caido[] tres = Automata.caras(c);
                Caido calla = Automata.callada(c);
                for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) {
                    prueba.assertValueEqual((int) java.util.Arrays.stream(tres).filter(x -> x.visto(h) == Caido.CALLA).count(), 2, "cada uno ve callar a dos");
                    prueba.assertTrue(java.util.Arrays.stream(tres).anyMatch(x -> x.visto(h) == (h == Hermano.CAMPANERO ? Caido.LLORA : Caido.RIE)), "y distingue a la suya");
                }
                prueba.assertTrue(java.util.Arrays.stream(tres).filter(x -> x.visto(Hermano.SEPULTURERO) == Caido.CALLA && x.visto(Hermano.CAMPANERO) == Caido.CALLA).toList().equals(List.of(calla)), "entre los dos, solo queda una");
                float vida = p.getHealth();
                Caido otra = java.util.Arrays.stream(tres).filter(x -> x != calla).findFirst().orElseThrow();
                if (vez == 3) prueba.assertTrue(hasta(c, 400, el, otro, quietos, () -> Automata.ronda(c).equals("ENFADO")), "si no se deciden, empieza ella");
                else {
                    prueba.assertTrue(herir(vez % 2 == 0 ? calla : otra, el, 30) == 0, "el primer golpe solo señala");
                    c.tick();
                    prueba.assertValueEqual(Automata.ronda(c), vez % 2 == 0 ? "ABIERTA" : "ENFADO", "acierta o falla");
                }
                prueba.assertTrue(p.getHealth() >= vida, "y no le ha costado nada");
                hasta(c, 20, el, otro, quietos, () -> false);
                prueba.assertTrue(calla.delatada() && java.util.Arrays.stream(tres).filter(x -> x != calla).allMatch(Caido::oculto), "se queda sola");
                float dano = herir(calla, otro, 20 / calla.dureza());
                prueba.assertTrue(vez % 2 == 0 && vez < 3 ? dano > 19 : dano < 5, "le duele según, en " + vez + ": " + dano);
                avanzar(c, 1);
                prueba.assertTrue(Math.abs(p.getHealth() - calla.getHealth()) < 0.1F, "la vida es una sola");
            }
            // con uno en el suelo, el otro las ve como son
            prueba.assertTrue(hasta(c, 500, el, otro, quietos, duda), "otra vez");
            Combate.proteger(el, 0);
            el.invulnerableTime = 0;
            el.hurt(el.damageSources().generic(), 1000);
            avanzar(c, 2);
            prueba.assertTrue(Caidos.caido(el) && java.util.Arrays.stream(Automata.caras(c)).allMatch(Caido::delatada), "a uno solo no se le esconde nada");
            Caidos.ponerEnPie(el);
            for (int i = 0; i < 400 && p.accion() != EnemigoAbismo.Accion.RENDIDO; i++) {
                enPie(el, otro);
                quietos.run();
                p.setHealth(1);
                avanzar(c, 1);
            }
            prueba.assertTrue(p.accion() == EnemigoAbismo.Accion.RENDIDO && !p.oculto() && p.getHealth() >= p.getMaxHealth() * 0.5F, "se rinde a la mitad, a la vista");
            prueba.assertTrue(rematarEscena(c, p, el, otro), "la escena llega al final");
            prueba.assertTrue(p.isAlive() && p.fase() == 3 && c.abierta("ala_2_i") && Math.abs(p.getHealth() / p.getMaxHealth() - 0.5F) < 0.01F, "y sigue, ya sin alas");
            c.reiniciarZona();
            prueba.assertTrue(alas(c) == 0, "al reiniciar no queda nada");
        });
    }

    /** Hasta esa fase, sin quitarles las escenas. */
    private static Caido enFase(GameTestHelper prueba, Circulo c, int fase, ServerPlayer el, ServerPlayer otro) {
        Caido p = (Caido) c.enemigos().get(0);
        for (int i = 0; i < 1500 && p.fase() < fase; i++) {
            enPie(el, otro);
            if (p.accion() == EnemigoAbismo.Accion.RENDIDO) prueba.assertTrue(rematarEscena(c, p, el, otro), "la escena de en medio");
            else if (p.libre()) p.setHealth(1);
            avanzar(c, 1);
        }
        prueba.assertValueEqual(p.fase(), fase, "se llega a la fase");
        prueba.assertTrue(hasta(c, 80, el, otro, () -> {}, () -> p.accion() != EnemigoAbismo.Accion.CAMBIAR), "y empieza");
        return p;
    }

    @GameTest(template = "vacio", batch = "circulo203", timeoutTicks = 1600)
    public static void seLeSubePorElCuerpoAbriendosePasoPorTurnos(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = conElCaido(prueba, el, otro);
            Caido p = enFase(prueba, c, 3, el, otro);
            prueba.assertTrue(Automata.subida(c), "sale el camino");
            Vec3 suelo = c.en("fosa", 0, 0, -20);
            boolean[] arriba = {false, false};
            Runnable sitio = () -> {
                if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                int k = Math.min(3, Automata.costilla(c));
                en(el, arriba[0] ? Automata.repisa(c, k) : suelo);
                en(otro, arriba[1] ? Automata.repisa(c, k).add(1, 0, 0) : suelo.add(3, 0, 0));
                el.setOnGround(true);
                otro.setOnGround(true);
            };
            for (int k = 0; k < 4; k++) {
                int cual = k;
                arriba[0] = arriba[1] = false;
                prueba.assertTrue(hasta(c, 60, el, otro, sitio, () -> Automata.costilla(c) == cual && p.papel() == Caido.Papel.COSTILLA && !p.surgiendo()), "la costilla " + k);
                prueba.assertTrue(p.position().distanceTo(Automata.repisa(c, k).add(0, 0, 2)) < 0.6, "en su repisa: " + p.position());
                prueba.assertFalse(Automata.paso(c), "aún no hay paso a " + k);
                BlockPos q = Automata.pasoQueToca(c);
                switch (k) {
                    case 0 -> c.palanca(q);
                    case 1 -> c.flecha(q);
                    case 3 -> c.campana(q);
                    default -> {
                        el.getInventory().setItem(1, com.nueveabismos.combate.Arma.FAROL.objeto().getDefaultInstance());
                        el.getInventory().selected = 1;
                        en(el, c.en("fosa", 5, 8, 8));
                        c.tick();
                    }
                }
                prueba.assertTrue(Automata.paso(c), "lo abre el suyo, en " + k);
                BlockPos escalon = q.offset(c.origen());
                if (k == 1) prueba.assertTrue(prueba.getLevel().getBlockState(escalon).is(Registros.COSTRA.get()), "se cuaja");
                if (k == 2) {
                    el.getInventory().selected = 0;
                    prueba.assertTrue(prueba.getLevel().getBlockState(escalon).is(Registros.PUENTE.get()), "lo enseña el Farol");
                }
                if (k > 0) prueba.assertTrue(hasta(c, 260, el, otro, sitio, () -> !Automata.paso(c)), "y se cierra solo, en " + k);
                // con uno solo arriba apenas cede
                arriba[0] = true;
                hasta(c, 3, el, otro, sitio, () -> false);
                prueba.assertTrue(p.cubierto(el) && herir(p, el, 10 / p.dureza()) < 3, "sin el otro no cede, en " + k);
                arriba[1] = true;
                hasta(c, 3, el, otro, sitio, () -> false);
                prueba.assertTrue(!p.cubierto(el) && herir(p, el, 10 / p.dureza()) > 9, "con los dos, sí, en " + k);
                herir(p, el, 5000);
                avanzar(c, 1);
                prueba.assertValueEqual(Automata.costilla(c), k + 1, "se parte");
                prueba.assertTrue(Math.abs(p.getHealth() / p.getMaxHealth() - (0.5F - Caido.NUDO * (k + 1))) < 0.01F, "y se lleva lo suyo");
                if (k > 0) prueba.assertFalse(prueba.getLevel().getBlockState(escalon).isAir(), "el camino hecho ya no se cierra");
            }
            prueba.assertTrue(hasta(c, 200, el, otro, () -> {}, () -> p.fase() == 4 && p.accion() != EnemigoAbismo.Accion.CAMBIAR), "y pasa a la última");
            prueba.assertFalse(Automata.subida(c), "se los sacude");
            c.reiniciarZona();
            prueba.assertTrue(alas(c) == 0 && !c.abierta("brazos") && !c.aPelo(), "al reiniciar todo vuelve");
        });
    }

    @GameTest(template = "vacio", batch = "circulo204", timeoutTicks = 1600)
    public static void elLatidoTiraAQuienNoSeCubre(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = conElCaido(prueba, el, otro);
            Caido p = enFase(prueba, c, 3, el, otro);
            boolean[] arriba = {false};
            Runnable sitio = () -> {
                if (p.estaAtacando()) p.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, arriba[0] ? Automata.repisa(c, 0) : c.en("fosa", 0, 0, -20));
                en(otro, c.en("fosa", 3, 0, -20));
            };
            prueba.assertFalse(hasta(c, 400, el, otro, sitio, () -> Automata.late(c)), "abajo no llega");
            arriba[0] = true;
            prueba.assertTrue(hasta(c, 400, el, otro, sitio, () -> Automata.late(c)), "arriba, sí");
            prueba.assertTrue(hasta(c, 60, el, otro, sitio, () -> !Automata.late(c)), "y se le pasa");
        });
    }

    @GameTest(template = "vacio", batch = "circulo205", timeoutTicks = 1600)
    public static void aOscurasLasManosSeAbrenConUnParry(GameTestHelper prueba) {
        juntos(prueba, (el, otro) -> {
            Circulo c = conElCaido(prueba, el, otro);
            com.nueveabismos.juego.Partida.usar(c);
            Combate.llenarFuria(el);
            for (ServerPlayer j : List.of(el, otro)) j.setData(Registros.SEGUNDA, true);
            com.nueveabismos.juego.Partida.equipar(el);
            prueba.assertFalse(el.getInventory().getItem(1).isEmpty(), "antes lleva las dos armas");
            Caido p = enFase(prueba, c, 4, el, otro);
            for (ServerPlayer j : List.of(el, otro)) com.nueveabismos.juego.Partida.equipar(j);
            prueba.assertTrue(c.aPelo() && el.getInventory().getItem(1).isEmpty() && otro.getInventory().getItem(1).isEmpty(), "solo queda la primera");
            prueba.assertTrue(Combate.furia(el) == 0 && com.nueveabismos.combate.Magia.carga(el) == 0, "ni Furia ni magia");
            prueba.assertTrue(c.ambiente() == com.nueveabismos.juego.Ambiente.APAGADO && c.abierta("brazos"), "a oscuras");
            Runnable sitio = () -> {
                for (EnemigoAbismo e : c.enemigos()) if (e.estaAtacando()) e.iniciar(EnemigoAbismo.Accion.NINGUNA);
                en(el, c.en("fosa", -2, 0, -26));
                en(otro, c.en("fosa", 2, 0, -26));
            };
            prueba.assertTrue(hasta(c, 120, el, otro, sitio, () -> p.papel() == Caido.Papel.MANO && !p.surgiendo() && Automata.nudo(c, -1).papel() == Caido.Papel.MANO && !Automata.nudo(c, -1).surgiendo()), "salen las dos");
            Caido q = Automata.nudo(c, -1);
            hasta(c, 2, el, otro, sitio, () -> false);
            prueba.assertTrue(p.getTarget() == el && q.getTarget() == otro, "una para cada uno");
            prueba.assertTrue(p.cubierto(el) && herir(p, el, 10 / p.dureza()) < 3, "cerrada apenas le duele");
            p.sufrirParry(el);
            prueba.assertTrue(p.palmaArriba() && p.parador() == el, "el parry la abre");
            hasta(c, 2, el, otro, sitio, () -> false);
            float mio = herir(p, el, 10 / p.dureza()), suyo = herir(p, otro, 10 / p.dureza());
            prueba.assertTrue(mio > 9 && suyo > mio * 1.3F, "y le duele más si le pega el otro: " + mio + " y " + suyo);
            q.sufrirParry(otro);
            hasta(c, Caido.PALMA, el, otro, sitio, () -> false);
            prueba.assertTrue(p.palmaArriba() && q.palmaArriba(), "abiertas las dos a la vez, duran más");
            prueba.assertTrue(hasta(c, 120, el, otro, sitio, () -> !p.palmaArriba() && !q.palmaArriba()) && p.cubierto(el), "y se cierran");
            // el puñetazo se queda clavado
            p.iniciar(EnemigoAbismo.Accion.ATAQUE_IMPARABLE);
            for (int i = 0; i < 45; i++) avanzar(c, 1);
            prueba.assertTrue(!p.cubierto(el) && !p.palmaArriba(), "clavada se le puede pegar, sin abrirse");
            c.reiniciarZona();
            com.nueveabismos.juego.Partida.equipar(el);
            prueba.assertTrue(!c.aPelo() && !el.getInventory().getItem(1).isEmpty() && com.nueveabismos.combate.Magia.carga(el) == 1, "al reiniciar lo recupera todo");
            com.nueveabismos.juego.Partida.usar(null);
        });
    }

    @BeforeBatch(batch = "circulo201") public static void previo201(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo201") public static void posterior201(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo202") public static void previo202(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo202") public static void posterior202(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo203") public static void previo203(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo203") public static void posterior203(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo204") public static void previo204(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo204") public static void posterior204(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "circulo205") public static void previo205(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "circulo205") public static void posterior205(ServerLevel n) { limpiar(n); }
}
