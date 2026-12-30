package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.encarar;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.hacer;
import static com.nueveabismos.prueba.PruebasFase2.ir;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.Ancla;
import com.nueveabismos.entidad.Arca;
import com.nueveabismos.entidad.Atizador;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.entidad.Penitente;
import com.nueveabismos.entidad.Predicador;
import com.nueveabismos.entidad.ArbolVivo;
import com.nueveabismos.entidad.Impostor;
import com.nueveabismos.entidad.Titiritero;
import com.nueveabismos.entidad.Gelido;
import com.nueveabismos.entidad.Judas;
import com.nueveabismos.entidad.Tempano;
import com.nueveabismos.entidad.Tramoyista;
import com.nueveabismos.entidad.Centauro;
import com.nueveabismos.entidad.Mesnadero;
import com.nueveabismos.entidad.Relicario;
import com.nueveabismos.entidad.Calderilla;
import com.nueveabismos.entidad.Tasador;
import com.nueveabismos.entidad.Boca;
import com.nueveabismos.entidad.Cebado;
import com.nueveabismos.entidad.Lecho;
import com.nueveabismos.entidad.Trinchante;
import com.nueveabismos.entidad.Celosa;
import com.nueveabismos.entidad.Amante;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.Cantero;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Escribano;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.Progreso;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Ritmo de las peleas: ataques nuevos, turnos, reparto entre los hermanos y oleadas. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasPeleas {
    private static final int LISTO = 65;

    private PruebasPeleas() {}

    /** Suelo amplio lejos de las demás pruebas. Sus trozos de mundo tardan unos ticks en ponerse en marcha. */
    private static BlockPos explanada(GameTestHelper prueba, int lejos) {
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + lejos, 100, prueba.absolutePos(BlockPos.ZERO).getZ());
        for (int x = o.getX() - 16 >> 4; x <= o.getX() + 16 >> 4; x++) for (int z = o.getZ() - 8 >> 4; z <= o.getZ() + 30 >> 4; z++) prueba.getLevel().setChunkForced(x, z, true);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-14, 0, -4), o.offset(14, 0, 26))) prueba.getLevel().setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        return o;
    }

    /** Hace algo cuando toda la explanada está ya en marcha, y otra cosa unos ticks después. */
    private static void enMarcha(GameTestHelper prueba, BlockPos o, Runnable primero, int espera, Runnable despues) {
        prueba.startSequence().thenIdle(LISTO).thenWaitUntil(() -> {
            for (BlockPos p : List.of(o.offset(-14, 1, -4), o.offset(14, 1, -4), o.offset(-14, 1, 26), o.offset(14, 1, 26), o.offset(0, 1, 11))) prueba.assertTrue(prueba.getLevel().isPositionEntityTicking(p), "aún no");
        }).thenExecute(primero).thenIdle(espera).thenExecute(despues);
    }

    private static <T extends EnemigoAbismo> T poner(GameTestHelper prueba, net.minecraft.world.entity.EntityType<T> tipo, BlockPos o, double x, double z) {
        T e = tipo.create(prueba.getLevel());
        e.moveTo(o.getX() + x, o.getY() + 1, o.getZ() + z, 180, 0);
        e.setPersistenceRequired();
        prueba.getLevel().addFreshEntity(e);
        return e;
    }

    // --- Ataques ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "peleas1", timeoutTicks = 200)
    public static void elZarpazoDobleDaDosGolpes(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Olvidado o = prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 3.3));
        encarar(j, o);
        float[] vida = new float[1];
        prueba.runAfterDelay(LISTO, () -> {
            o.setNoAi(false);
            o.setYRot(j.getYRot() + 180);
            vida[0] = j.getHealth();
            o.iniciar(Accion.ATAQUE_DOBLE);
            prueba.assertValueEqual(o.proximoGolpe(), 15, "avisa del primero");
        });
        prueba.runAfterDelay(LISTO + 20, () -> {
            prueba.assertTrue(j.getHealth() < vida[0], "entra el primero");
            prueba.assertValueEqual(o.proximoGolpe(), 28, "y avisa del segundo");
            vida[0] = j.getHealth();
        });
        prueba.runAfterDelay(LISTO + 32, () -> {
            prueba.assertTrue(j.getHealth() < vida[0], "y entra también");
            prueba.assertValueEqual(o.proximoGolpe(), -1, "ya no quedan más");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas1", timeoutTicks = 200)
    public static void unParryCortaElZarpazoDoble(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Olvidado o = prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 3.3));
        encarar(j, o);
        prueba.runAfterDelay(LISTO, () -> {
            o.setNoAi(false);
            o.setYRot(j.getYRot() + 180);
            o.iniciar(Accion.ATAQUE_DOBLE);
        });
        prueba.runAfterDelay(LISTO + 13, () -> hacer(j, Tipo.BLOQUEO_INICIO));
        prueba.runAfterDelay(LISTO + 17, () -> {
            prueba.assertValueEqual(o.accion(), Accion.TAMBALEO, "el segundo ya no llega");
            prueba.assertValueEqual(j.getHealth(), j.getMaxHealth(), "sin daño");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas2", timeoutTicks = 2000) // el terreno lejano tarda en ponerse en marcha
    public static void laCargaContraUnMuroLoAturde(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 6000);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-3, 1, 0), o.offset(3, 4, 0))) prueba.getLevel().setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        Lapidario l = poner(prueba, Registros.LAPIDARIO.get(), o, 0.5, 9.5);
        Olvidado enMedio = poner(prueba, Registros.OLVIDADO.get(), o, 0.5, 5);
        l.setYRot(180);
        l.iniciar(Accion.CARGA);
        prueba.assertTrue(l.atacaImparable() && l.enGuardia(), "se anuncia en rojo y va cubierto");
        boolean[] cayo = {false};
        prueba.onEachTick(() -> cayo[0] |= enMedio.accion() == Accion.DERRIBADO);
        prueba.succeedWhen(() -> {
            prueba.assertValueEqual(l.accion(), Accion.ATURDIDO, "choca y se aturde");
            prueba.assertTrue(cayo[0], "y se ha llevado por delante al que estaba en medio");
            l.discard();
            enMedio.discard();
        });
    }

    @GameTest(template = "vacio", batch = "peleas3", timeoutTicks = 2000) // el terreno lejano tarda en ponerse en marcha
    public static void laCargaFrenaAntesDelVacio(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 6100);
        Lapidario l = poner(prueba, Registros.LAPIDARIO.get(), o, 0.5, 4.5);
        l.setYRot(180);
        l.iniciar(Accion.CARGA);
        prueba.succeedWhen(() -> {
            prueba.assertValueEqual(l.accion(), Accion.NINGUNA, "ha frenado");
            prueba.assertTrue(l.getZ() < o.getZ() && l.isAlive() && l.getY() >= o.getY() + 0.9, "sigue en el borde");
            l.discard();
        });
    }

    // --- Rastrero --------------------------------------------------------------------------

    /** Salta sobre el jugador, que está a tres pasos. */
    private static Rastrero salto(GameTestHelper prueba, ServerPlayer j) {
        Rastrero r = prueba.spawnWithNoFreeWill(Registros.RASTRERO.get(), new Vec3(2.5, 2, 4.4));
        encarar(j, r);
        prueba.runAfterDelay(LISTO, () -> {
            r.setNoAi(false);
            r.setTarget(j);
            r.setYRot(j.getYRot() + 180);
            r.iniciar(Accion.ATAQUE_LARGO);
        });
        return r;
    }

    @GameTest(template = "vacio", batch = "peleas7", timeoutTicks = 200)
    public static void elRastreroAgarraYAcabaSoltando(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Rastrero r = salto(prueba, j);
        float[] vida = new float[1];
        prueba.runAfterDelay(LISTO + 21, () -> {
            prueba.assertValueEqual(r.accion(), Accion.AGARRAR, "lo tiene");
            prueba.assertTrue(Rastrero.sujeto(j) && j.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0, "y no puede andar");
            vida[0] = j.getHealth();
            hacer(j, Tipo.ESQUIVAR);
            prueba.assertTrue(Combate.movimiento(j) != Movimiento.PASO, "ni esquivar");
        });
        prueba.runAfterDelay(LISTO + 22 + Rastrero.TICKS_AGARRE, () -> {
            prueba.assertFalse(Rastrero.sujeto(j), "al rato suelta");
            prueba.assertTrue(j.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0, "y se vuelve a andar");
            prueba.assertTrue(j.getHealth() < vida[0] && j.getHealth() > j.getMaxHealth() / 2, "muerde, pero poco: " + j.getHealth());
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas7", timeoutTicks = 200)
    public static void unParryEvitaElAgarre(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Rastrero r = salto(prueba, j);
        prueba.runAfterDelay(LISTO + 16, () -> hacer(j, Tipo.BLOQUEO_INICIO));
        prueba.runAfterDelay(LISTO + 21, () -> {
            prueba.assertTrue(r.accion() == Accion.TAMBALEO || r.accion() == Accion.ATURDIDO, "lo aparta: " + r.accion());
            prueba.assertTrue(!Rastrero.sujeto(j) && j.getHealth() == j.getMaxHealth(), "ni agarre ni daño");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas7", timeoutTicks = 200)
    public static void cubrirseEvitaElAgarre(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Rastrero r = salto(prueba, j);
        prueba.runAfterDelay(LISTO + 2, () -> hacer(j, Tipo.BLOQUEO_INICIO));
        prueba.runAfterDelay(LISTO + 21, () -> {
            prueba.assertTrue(!Rastrero.sujeto(j) && r.accion() != Accion.AGARRAR, "no llega a la pierna");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas8", timeoutTicks = 200)
    public static void elOtroHermanoLoSueltaDeUnGolpe(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5), otro = jugador(prueba, Hermano.CAMPANERO, 4, 1.5);
        Rastrero r = salto(prueba, j);
        prueba.runAfterDelay(LISTO + 22, () -> {
            prueba.assertTrue(Rastrero.sujeto(j), "lo tiene");
            r.hurt(j.damageSources().playerAttack(j), 1);
            prueba.assertTrue(Rastrero.sujeto(j), "sus propios golpes no bastan");
            r.invulnerableTime = 0;
            r.hurt(otro.damageSources().playerAttack(otro), 1);
            prueba.assertFalse(Rastrero.sujeto(j), "el del hermano sí");
            prueba.assertValueEqual(r.accion(), Accion.DERRIBADO, "y lo deja panza arriba");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "peleas8", timeoutTicks = 200)
    public static void siDesapareceNoDejaANadieClavado(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Rastrero r = salto(prueba, j);
        prueba.runAfterDelay(LISTO + 22, () -> {
            prueba.assertTrue(Rastrero.sujeto(j), "lo tiene");
            r.discard();
            prueba.assertFalse(Rastrero.sujeto(j), "libre");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas15", timeoutTicks = 4000)
    public static void elSaltoLlegaDesdeCualquierDistancia(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 7100);
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        ir(j, o, 0, 4);
        double[] lejos = {2.6, 3.8, 5.1};
        int[] cual = {0};
        Rastrero[] r = new Rastrero[1];
        Runnable saltar = () -> {
            j.setHealth(j.getMaxHealth());
            j.invulnerableTime = 0;
            r[0] = poner(prueba, Registros.RASTRERO.get(), o, 0, 0);
            r[0].moveTo(j.getX(), j.getY(), j.getZ() + lejos[cual[0]++], 180, 0);
            r[0].setTarget(j);
            r[0].iniciar(Accion.ATAQUE_LARGO);
        };
        Runnable mirar = () -> {
            prueba.assertValueEqual(r[0].accion(), Accion.AGARRAR, "agarra desde " + lejos[cual[0] - 1]);
            r[0].discard();
        };
        enMarcha(prueba, o, saltar, 21, () -> {
            mirar.run();
            prueba.startSequence().thenIdle(5).thenExecute(saltar).thenIdle(21).thenExecute(mirar).thenIdle(5).thenExecute(saltar).thenIdle(21).thenExecute(() -> {
                mirar.run();
                fin(prueba, j);
            });
        });
    }

    @GameTest(template = "vacio", batch = "peleas9", timeoutTicks = 4000)
    public static void nadieAtacaEnRojoAlQueEstaAgarrado(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 6500);
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        ir(j, o, 0, 10);
        List<EnemigoAbismo> todos = new ArrayList<>();
        for (int i = 0; i < 3; i++) todos.add(poner(prueba, Registros.RASTRERO.get(), o, -3 + i * 3, 15));
        for (int i = 0; i < 2; i++) todos.add(poner(prueba, Registros.LAPIDARIO.get(), o, -3 + i * 6, 17));
        todos.forEach(e -> e.setTarget(j));
        int[] agarrado = {0};
        prueba.onEachTick(() -> {
            j.setHealth(j.getMaxHealth());
            if (!Rastrero.sujeto(j)) return;
            agarrado[0]++;
            for (EnemigoAbismo e : todos) prueba.assertFalse(e.atacaImparable() && e.proximoGolpe() >= 0 && e.accion() != Accion.AGARRAR, "golpe rojo con el jugador clavado");
        });
        enMarcha(prueba, o, () -> {}, 450, () -> {
            prueba.assertTrue(agarrado[0] > 30, "lo han agarrado: " + agarrado[0]);
            todos.forEach(EnemigoAbismo::discard);
            fin(prueba, j);
        });
    }

    // --- Cantero ---------------------------------------------------------------------------

    /** Lanza una piedra al jugador desde ocho bloques y espera a que salga. */
    private static Cantero pedrada(GameTestHelper prueba, int lejos, ServerPlayer j, int espera, Consumer<Cantero> despues) {
        BlockPos o = explanada(prueba, lejos);
        ir(j, o, 0, 4);
        Cantero c = poner(prueba, Registros.CANTERO.get(), o, 0, 12);
        c.setNoAi(true);
        encarar(j, c);
        enMarcha(prueba, o, () -> {
            c.setNoAi(false);
            c.setTarget(j);
            c.iniciar(Accion.ATAQUE_LARGO);
            prueba.assertValueEqual(c.proximoGolpe(), -1, "el aviso va en la piedra");
        }, Cantero.SUELTA + espera, () -> {
            despues.accept(c);
            c.discard();
            fin(prueba, j);
        });
        return c;
    }

    private static List<Piedra> piedras(Cantero c) { return c.level().getEntitiesOfClass(Piedra.class, c.getBoundingBox().inflate(30)); }

    /** Hace algo cuando a la piedra le faltan esos ticks para llegar. */
    private static void alFaltar(GameTestHelper prueba, Cantero c, ServerPlayer j, float ticks, Runnable que) {
        boolean[] hecho = {false};
        prueba.onEachTick(() -> {
            if (hecho[0]) return;
            for (Piedra p : piedras(c)) {
                float falta = p.llegada(j, 1);
                if (falta < 0 || falta > ticks) continue;
                hecho[0] = true;
                que.run();
            }
        });
    }

    @GameTest(template = "vacio", batch = "peleas10", timeoutTicks = 4000)
    public static void laPedradaHiere(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        int[] vuelo = {0};
        Cantero suyo = pedrada(prueba, 6600, j, 16, c -> {
            prueba.assertTrue(vuelo[0] >= 7, "se la ve venir: " + vuelo[0]);
            prueba.assertTrue(j.getHealth() < j.getMaxHealth(), "da");
            prueba.assertTrue(piedras(c).isEmpty(), "y se rompe");
        });
        prueba.onEachTick(() -> vuelo[0] += piedras(suyo).size());
    }

    @GameTest(template = "vacio", batch = "peleas11", timeoutTicks = 4000)
    public static void unParryDevuelveLaPiedra(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        boolean[] volvio = {false};
        Cantero suyo = pedrada(prueba, 6700, j, 26, c -> {
            prueba.assertTrue(volvio[0], "sale de vuelta");
            prueba.assertValueEqual(j.getHealth(), j.getMaxHealth(), "sin daño");
            prueba.assertTrue(c.getHealth() <= c.getMaxHealth() - 10, "y le da a él: " + c.getHealth());
        });
        alFaltar(prueba, suyo, j, 2, () -> hacer(j, Tipo.BLOQUEO_INICIO));
        prueba.onEachTick(() -> volvio[0] |= piedras(suyo).stream().anyMatch(Piedra::devuelta));
    }

    @GameTest(template = "vacio", batch = "peleas12", timeoutTicks = 4000)
    public static void laPiedraEsquivadaPasaDeLargo(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        double[] lejos = {100};
        Cantero suyo = pedrada(prueba, 6800, j, 18, c -> {
            prueba.assertValueEqual(j.getHealth(), j.getMaxHealth(), "sin daño");
            prueba.assertTrue(lejos[0] < -0.8, "sigue su camino: " + lejos[0]);
        });
        alFaltar(prueba, suyo, j, 2, () -> hacer(j, Tipo.ESQUIVAR));
        prueba.onEachTick(() -> piedras(suyo).forEach(p -> lejos[0] = Math.min(lejos[0], p.getZ() - j.getZ())));
    }

    // --- Escribano -------------------------------------------------------------------------

    /** Escribano y Olvidado con un jugador lejos, a punto de escribir. */
    private static Escribano escribano(GameTestHelper prueba, int lejos, ServerPlayer j, Olvidado[] aliado) {
        BlockPos o = explanada(prueba, lejos);
        ir(j, o, 0, 2);
        Escribano e = poner(prueba, Registros.ESCRIBANO.get(), o, 0, 16);
        aliado[0] = poner(prueba, Registros.OLVIDADO.get(), o, 4, 16);
        aliado[0].setNoAi(true);
        e.setTarget(j);
        prueba.onEachTick(() -> j.setHealth(j.getMaxHealth()));
        return e;
    }

    @GameTest(template = "vacio", batch = "peleas13", timeoutTicks = 4000)
    public static void elEscribanoRefuerzaYAlMorirSeBorra(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        Olvidado[] o = new Olvidado[1];
        Escribano e = escribano(prueba, 6900, j, o);
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(o[0].reforzado(), "nombre escrito")).thenExecute(() -> {
            float antes = o[0].getHealth();
            o[0].hurt(j.damageSources().playerAttack(j), 8);
            prueba.assertTrue(Math.abs(antes - o[0].getHealth() - 4) < 0.6, "recibe la mitad: " + (antes - o[0].getHealth()));
            // el aliado tiene que moverse para enterarse
            o[0].setNoAi(false);
            e.kill();
        }).thenIdle(3).thenExecute(() -> {
            prueba.assertFalse(o[0].reforzado(), "sin escribano no hay nombre");
            o[0].discard();
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "peleas14", timeoutTicks = 4000)
    public static void unGolpeFuerteLeCortaLaEscritura(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
        Olvidado[] o = new Olvidado[1];
        Escribano e = escribano(prueba, 7000, j, o);
        prueba.startSequence().thenWaitUntil(() -> prueba.assertValueEqual(e.accion(), Accion.ESCRIBIR, "escribe")).thenIdle(20).thenExecute(() -> {
            e.perderAguante(5, true);
            prueba.assertValueEqual(e.accion(), Accion.TAMBALEO, "se corta");
        }).thenIdle(Escribano.TICKS_ESCRIBIR).thenExecute(() -> {
            prueba.assertFalse(o[0].reforzado(), "y el nombre no llega a escribirse");
            e.discard();
            o[0].discard();
            fin(prueba, j);
        });
    }

    // --- Turnos ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "peleas4", timeoutTicks = 2200)
    public static void losGolpesNuncaLleganPegadosYSeRepartenEntreLosDos(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 6200);
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        ir(el, o, -4, 10);
        ir(otro, o, 4, 10);
        List<EnemigoAbismo> todos = new ArrayList<>();
        int[] ataques = {0}, reparto = {0};
        prueba.onEachTick(() -> {
            // los hermanos no se mueven ni caen: solo se mira el ritmo
            for (ServerPlayer j : List.of(el, otro)) {
                j.setHealth(j.getMaxHealth());
                List<Integer> golpes = new ArrayList<>();
                for (EnemigoAbismo e : todos) if (e.getTarget() == j && e.proximoGolpe() >= 0) golpes.add(e.proximoGolpe() - e.tiempoAccion());
                ataques[0] += golpes.size();
                prueba.assertTrue(golpes.size() <= 2, "como mucho dos a la vez");
                if (golpes.size() == 2) {
                    int entre = Math.abs(golpes.get(0) - golpes.get(1));
                    // el que actúa después en el mismo tick va uno por delante
                    prueba.assertTrue(entre >= EnemigoAbismo.SEPARACION - 1, "golpes separados: " + entre);
                }
            }
            if (todos.stream().filter(e -> e.getTarget() == otro).count() >= 2) reparto[0]++;
        });
        // si un trozo del suelo aún no está en marcha, el que lo pisa se queda parado a medio golpe y descuenta mal
        enMarcha(prueba, o, () -> {
            for (int i = 0; i < 6; i++) {
                Olvidado e = poner(prueba, Registros.OLVIDADO.get(), o, -6 + i, 15);
                e.setTarget(el);
                todos.add(e);
            }
            // un rato largo: en uno corto, tardar en arrancar pesaba más que el ritmo
        }, 1500, () -> {
            prueba.assertTrue(ataques[0] > 600, "no dejan de atacar: " + ataques[0]);
            prueba.assertTrue(reparto[0] > 750, "y no van todos a por el mismo: " + reparto[0]);
            todos.forEach(EnemigoAbismo::discard);
            fin(prueba, el, otro);
        });
    }

    // --- Oleadas ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "peleas5", timeoutTicks = 200)
    public static void quienSaleDeLaTierraNoRecibeDano(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Olvidado o = prueba.spawn(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 3.3));
        o.surgir();
        prueba.assertFalse(o.hurt(j.damageSources().playerAttack(j), 10), "aún no se le puede herir");
        prueba.runAfterDelay(EnemigoAbismo.TICKS_SURGIR + 3, () -> {
            prueba.assertFalse(o.surgiendo(), "ya ha salido");
            prueba.assertTrue(o.hurt(j.damageSources().playerAttack(j), 10), "y es un enemigo más");
            o.hurt(j.damageSources().playerAttack(j), 1000);
            o.kill();
        });
        prueba.runAfterDelay(EnemigoAbismo.TICKS_SURGIR + 10, () -> prueba.assertTrue(!o.isAlive() && !o.isRemoved(), "su caída se ve entera"));
        prueba.runAfterDelay(EnemigoAbismo.TICKS_SURGIR + 10 + o.ticksMuerte(), () -> {
            prueba.assertTrue(o.isRemoved(), "y desaparece");
            fin(prueba, j);
        });
    }

    /** Nivel de prueba que pide más enemigos de los que caben. */
    private static final class Multitud extends Nivel {
        Multitud(GameTestHelper prueba, BlockPos o, List<ServerPlayer> dos) { super(prueba.getLevel(), o, new Progreso(), () -> dos); }

        @Override protected boolean oleadaDura(int numero) { return numero == 3; }

        @Override
        protected boolean oleada(int numero) {
            if (numero > 3) return false;
            aparecer(Registros.LAPIDARIO.get(), 32, numero == 1 ? 3 : 0);
            aparecer(Registros.OLVIDADO.get(), 34, numero == 1 ? 9 : 2);
            return true;
        }
    }

    @GameTest(template = "vacio", batch = "peleas6", timeoutTicks = 100)
    public static void lasOleadasTienenTopeYSeEncadenan(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 6400, 100, prueba.absolutePos(BlockPos.ZERO).getZ());
        Nivel n = new Multitud(prueba, o, List.of(el, otro));
        n.construir();
        ir(el, o, 0, 25);
        ir(otro, o, 1, 25);
        for (int i = 0; i < 150; i++) n.tick();
        prueba.assertValueEqual(n.enemigos().size(), Mapa.TOPE_VIVOS, "no hay más a la vez");
        prueba.assertValueEqual(pesados(n), 2L, "ni más pesados");
        // al caer uno, sale el siguiente
        n.enemigos().stream().filter(EnemigoAbismo::esPesado).findFirst().orElseThrow().discard();
        for (int i = 0; i < 10; i++) n.tick();
        prueba.assertTrue(n.enemigos().size() == Mapa.TOPE_VIVOS && pesados(n) == 2, "su sitio lo ocupa otro");
        n.enemigos().stream().skip(2).toList().forEach(EnemigoAbismo::discard);
        for (int i = 0; i < 20; i++) n.tick();
        n.enemigos().stream().skip(2).toList().forEach(EnemigoAbismo::discard);
        for (int i = 0; i < 45; i++) n.tick();
        prueba.assertValueEqual(n.enemigos().size(), 4, "la segunda entra con dos aún en pie");
        n.enemigos().stream().skip(1).toList().forEach(EnemigoAbismo::discard);
        for (int i = 0; i < 100; i++) n.tick();
        prueba.assertValueEqual(n.enemigos().size(), 1, "la dura espera a que caigan todos");
        n.enemigos().forEach(EnemigoAbismo::discard);
        for (int i = 0; i < 80; i++) n.tick();
        prueba.assertValueEqual(n.enemigos().size(), 2, "y entonces entra");
        n.reiniciarZona();
        fin(prueba, el, otro);
    }

    // --- Los del segundo círculo ---------------------------------------------------------------

    @GameTest(template = "vacio", batch = "palacio1", timeoutTicks = 4000)
    public static void elAmanteQueSeQuedaSoloEnloqueceUnRato(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 7200);
        Amante[] a = new Amante[2];
        enMarcha(prueba, o, () -> {
            for (int i = 0; i < 2; i++) a[i] = poner(prueba, Registros.AMANTE.get(), o, i * 3, 10);
        }, 25, () -> {
            prueba.assertTrue(a[0].pareja() == a[1] && a[1].pareja() == a[0], "se emparejan solos");
            double antes = a[1].getAttributeValue(Attributes.MOVEMENT_SPEED);
            a[0].hurt(j.damageSources().playerAttack(j), 200);
            prueba.assertTrue(a[1].enDuelo() && a[1].getAttributeValue(Attributes.MOVEMENT_SPEED) > antes, "el otro se desata");
            for (int i = 0; i <= Amante.TICKS_DUELO; i++) a[1].aiStep();
            prueba.assertTrue(!a[1].enDuelo() && a[1].getAttributeValue(Attributes.MOVEMENT_SPEED) == antes, "y al rato se le pasa");
            a[1].discard();
            fin(prueba, j);
        });
    }

    /** Una Celosa que ya está cosiendo, con los dos hermanos cerca. */
    private static Celosa celosa(GameTestHelper prueba, BlockPos o, ServerPlayer el, ServerPlayer otro) {
        ir(el, o, -1, 6);
        ir(otro, o, 1, 6);
        Celosa c = poner(prueba, Registros.CELOSA.get(), o, 0, 14);
        c.goalSelector.removeAllGoals(g -> true);
        c.targetSelector.removeAllGoals(g -> true);
        c.setTarget(el);
        for (int i = 0; i < 90 && c.accion() != Accion.CONJURAR; i++) {
            c.setOnGround(true);
            c.aiStep();
            c.tickCount++;
        }
        prueba.assertTrue(c.accion() == Accion.CONJURAR, "se pone a coser: " + c.accion());
        return c;
    }

    @GameTest(template = "vacio", batch = "palacio2", timeoutTicks = 4000)
    public static void elHiloHiereSiSeSeparanYNoSiVanJuntos(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 7600);
        enMarcha(prueba, o, () -> {
            Celosa c = celosa(prueba, o, el, otro);
            for (int i = 0; i < Celosa.TICKS_COSER + 2; i++) c.aiStep();
            prueba.assertTrue(c.cosiendo(), "los ha cosido");
            for (int i = 0; i < 30; i++) c.aiStep();
            prueba.assertTrue(el.getHealth() == el.getMaxHealth() && otro.getHealth() == otro.getMaxHealth(), "juntos no pasa nada");
            ir(otro, o, 9, 6);
            for (int i = 0; i < 14; i++) c.aiStep();
            prueba.assertTrue(el.getHealth() < el.getMaxHealth() && otro.getHealth() < otro.getMaxHealth(), "separados, les tira a los dos");
            c.perderAguante(5, true);
            prueba.assertFalse(c.cosiendo(), "un golpe fuerte también corta el hilo ya cosido");
            c.discard();
        }, 1, () -> fin(prueba, el, otro));
    }

    @GameTest(template = "vacio", batch = "palacio3", timeoutTicks = 4000)
    public static void unGolpeFuerteLeCortaLaCostura(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 8000);
        enMarcha(prueba, o, () -> {
            Celosa c = celosa(prueba, o, el, otro);
            for (int i = 0; i < 10; i++) c.aiStep();
            c.perderAguante(5, true);
            for (int i = 0; i < Celosa.TICKS_COSER; i++) c.aiStep();
            prueba.assertFalse(c.cosiendo(), "no llega a terminar");
            c.discard();
        }, 1, () -> fin(prueba, el, otro));
    }

    /** Un Lecho que va a lanzarle la sábana al primero en 28 ticks. */
    private static Lecho sabana(GameTestHelper prueba, BlockPos o, ServerPlayer j) {
        Lecho l = poner(prueba, Registros.LECHO.get(), o, 0, 10);
        l.setNoAi(false);
        l.targetSelector.removeAllGoals(g -> true);
        l.goalSelector.removeAllGoals(g -> true);
        ir(j, o, 0, 6);
        l.setTarget(j);
        l.setYRot(180);
        l.yBodyRot = l.yHeadRot = 180;
        l.iniciar(Accion.ATAQUE_LARGO);
        return l;
    }

    @GameTest(template = "vacio", batch = "palacio4", timeoutTicks = 4000)
    public static void elLechoSueltaCuandoLePegaElOtro(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 8400);
        Lecho[] l = new Lecho[1];
        enMarcha(prueba, o, () -> {
            ir(otro, o, 5, 10);
            l[0] = sabana(prueba, o, el);
        }, 34, () -> {
            prueba.assertTrue(l[0].accion() == Accion.AGARRAR && Rastrero.sujeto(el), "lo tiene entre las sábanas: " + l[0].accion());
            l[0].invulnerableTime = 0;
            l[0].hurt(el.damageSources().playerAttack(el), 1);
            prueba.assertTrue(Rastrero.sujeto(el), "él solo no se suelta de un golpe");
            l[0].invulnerableTime = 0;
            l[0].hurt(otro.damageSources().playerAttack(otro), 1);
            prueba.assertFalse(Rastrero.sujeto(el), "con el del hermano, sí");
            l[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "palacio5", timeoutTicks = 4000)
    public static void siElLechoDesapareceNoDejaANadieClavado(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 8800);
        Lecho[] l = new Lecho[1];
        enMarcha(prueba, o, () -> l[0] = sabana(prueba, o, el), 34, () -> {
            prueba.assertTrue(Rastrero.sujeto(el), "lo tiene");
            l[0].discard();
            prueba.assertFalse(Rastrero.sujeto(el), "libre");
            fin(prueba, el);
        });
    }

    /** Quieto hasta que se le diga. */
    private static <T extends EnemigoAbismo> T solo(T e) {
        e.setNoAi(false);
        e.targetSelector.removeAllGoals(g -> true);
        return e;
    }

    private static void herir(EnemigoAbismo e, ServerPlayer j, float dano) {
        e.invulnerableTime = 0;
        e.hurt(j.damageSources().playerAttack(j), dano);
    }

    @GameTest(template = "vacio", batch = "bocas1", timeoutTicks = 4000)
    public static void laBocaSeComeAlCaidoYQuedaHartaSiNadieSeLoQuita(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 9600);
        Boca[] b = new Boca[2];
        enMarcha(prueba, o, () -> {
            ir(el, o, -10, -2);
            b[0] = solo(poner(prueba, Registros.BOCA.get(), o, -6, 6));
            b[1] = solo(poner(prueba, Registros.BOCA.get(), o, 6, 16));
            for (Boca x : b) {
                x.setHealth(10);
                herir(solo(poner(prueba, Registros.OLVIDADO.get(), o, x.getX() - o.getX() + 3, x.getZ() - o.getZ())), el, 1000);
            }
        }, 30, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(b[1] != null && b[0].comiendo() && b[1].comiendo(), "las dos van a comer"))
                .thenExecute(() -> b[1].perderAguante(1, true)).thenIdle(Boca.TICKS_COMER + 10).thenExecute(() -> {
                    prueba.assertTrue(b[0].harta() && b[0].getHealth() == b[0].getMaxHealth() && b[0].getMaxHealth() > 40 && b[0].getScale() > 1.3F, "la primera acaba, y crece");
                    prueba.assertTrue(!b[1].harta() && !b[1].comiendo() && b[1].getHealth() <= 10, "a la otra se lo han quitado de la boca");
                    prueba.assertFalse(b[0].ofrecer(b[0].position(), null), "harta ya no quiere más");
                    for (Boca x : b) x.discard();
                    fin(prueba, el);
                });
    }

    /** Un Trinchante que va a soltarle el garfio al primero en 28 ticks. */
    private static Trinchante garfio(GameTestHelper prueba, BlockPos o, ServerPlayer j) {
        Trinchante t = solo(poner(prueba, Registros.TRINCHANTE.get(), o, 0, 12));
        t.goalSelector.removeAllGoals(g -> true);
        ir(j, o, 0, 4);
        t.setTarget(j);
        t.setYRot(180);
        t.yBodyRot = t.yHeadRot = 180;
        t.iniciar(Accion.ATAQUE_LARGO);
        return t;
    }

    @GameTest(template = "vacio", batch = "bocas2", timeoutTicks = 4000)
    public static void elOtroHermanoParteLaCadenaDelGarfio(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 10000);
        Trinchante[] t = new Trinchante[1];
        enMarcha(prueba, o, () -> {
            ir(otro, o, 6, 12);
            t[0] = garfio(prueba, o, el);
        }, 34, () -> {
            prueba.assertTrue(t[0].accion() == Accion.AGARRAR && Rastrero.sujeto(el), "enganchado: " + t[0].accion());
            herir(t[0], el, 1);
            prueba.assertTrue(Rastrero.sujeto(el), "él solo no se suelta de un golpe");
            herir(t[0], otro, 1);
            prueba.assertTrue(!Rastrero.sujeto(el) && t[0].accion() == Accion.TAMBALEO && t[0].aguante() < 0.6F, "con el del hermano, sí, y lo deja tocado");
            t[0].iniciar(Accion.NINGUNA);
            // ahora lo trae hasta el cuchillo
            t[0].setTarget(el);
            t[0].iniciar(Accion.ATAQUE_LARGO);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(t[0] != null && t[0].aguante() < 0.6F && t[0].accion() == Accion.AGARRAR, "enganchado otra vez")).thenExecute(() -> ir(el, o, 0, 10.4)).thenIdle(3).thenExecute(() -> {
            prueba.assertTrue(!Rastrero.sujeto(el) && t[0].accion() == Accion.ATAQUE, "al llegar lo suelta y da un tajo que se puede parar: " + t[0].accion());
            t[0].iniciar(Accion.NINGUNA);
            ir(el, o, 0, 4);
            t[0].iniciar(Accion.ATAQUE_LARGO);
        }).thenIdle(34).thenExecute(() -> {
            prueba.assertTrue(Rastrero.sujeto(el), "y otra");
            t[0].discard();
            prueba.assertFalse(Rastrero.sujeto(el), "si desaparece, no deja a nadie clavado");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "bocas3", timeoutTicks = 4000)
    public static void elGarfioPasaDeLargoSiSeApartan(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 10400);
        Trinchante[] t = new Trinchante[1];
        float[] vida = new float[1];
        enMarcha(prueba, o, () -> {
            t[0] = garfio(prueba, o, el);
            vida[0] = el.getHealth();
        }, Trinchante.GARFIO - 2, () -> ir(el, o, 2.5, 4));
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(t[0] != null && t[0].accion() == Accion.NINGUNA, "aún no ha acabado")).thenExecute(() -> {
            prueba.assertTrue(!Rastrero.sujeto(el) && el.getHealth() >= vida[0], "ni herido ni enganchado");
            t[0].discard();
            fin(prueba, el);
        });
    }

    @GameTest(template = "vacio", batch = "bocas4", timeoutTicks = 4000)
    public static void elCebadoSeHinchaRuedaYRevientaEntreLosSuyos(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 10800);
        Cebado[] c = new Cebado[1];
        Olvidado[] v = new Olvidado[2];
        double[] z = new double[1];
        float[] vida = new float[1];
        int[] almas = new int[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 6);
            c[0] = solo(poner(prueba, Registros.CEBADO.get(), o, 0, 8));
            c[0].goalSelector.removeAllGoals(g -> true);
            v[0] = poner(prueba, Registros.OLVIDADO.get(), o, 0, 14);
            v[1] = poner(prueba, Registros.OLVIDADO.get(), o, 0, 23);
            for (Olvidado x : v) solo(x).goalSelector.removeAllGoals(g -> true);
            almas[0] = Almas.de(el);
            herir(c[0], el, 1000);
            prueba.assertTrue(c[0].isAlive() && c[0].hinchado(), "no se muere: se hincha");
            c[0].iniciar(Accion.NINGUNA);
            c[0].perderAguante(1000, true);
            prueba.assertTrue(c[0].hinchado(), "y nada lo para");
            z[0] = c[0].getZ();
            herir(c[0], el, 5);
        }, 15, () -> {
            prueba.assertTrue(c[0].getZ() > z[0] + 1.5, "un golpe lo aleja: " + (c[0].getZ() - z[0]));
            vida[0] = el.getHealth();
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(c[0] != null && !c[0].isAlive(), "aún no")).thenExecute(() -> {
            prueba.assertFalse(v[0].isAlive(), "el que tenía al lado cae con él");
            prueba.assertTrue(v[1].isAlive() && v[1].getHealth() == v[1].getMaxHealth(), "el de lejos, no");
            prueba.assertValueEqual(el.getHealth(), vida[0], "ni a quien se ha apartado");
            prueba.assertTrue(Almas.de(el) - almas[0] >= c[0].almas() + v[0].almas(), "y las almas son suyas: " + (Almas.de(el) - almas[0]));
            v[1].discard();
            fin(prueba, el);
        });
    }

    // --- Cuarto círculo --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "monedas1", timeoutTicks = 4000)
    public static void lasMonedasSonDelPrimeroQueLlega(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 11200);
        Acunado[] a = new Acunado[2];
        int[] almas = new int[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, -10, -2);
            for (int i = 0; i < 2; i++) {
                a[i] = solo(poner(prueba, Registros.ACUNADO.get(), o, i == 0 ? -7 : 8, i == 0 ? 5 : 20));
                herir(solo(poner(prueba, Registros.ACUNADO.get(), o, i == 0 ? -4 : 11, i == 0 ? 5 : 20)), el, 1000);
            }
        }, 1, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(a[1] != null && a[0].recogiendo() && a[1].recogiendo(), "los dos van a recoger"))
                .thenExecute(() -> a[1].perderAguante(1, true)).thenIdle(Acunado.TICKS_RECOGER + 4).thenExecute(() -> {
                    prueba.assertTrue(a[0].fortuna() == 1 && a[0].getMaxHealth() > 40 && a[0].getScale() > 1.05F, "el primero se hace más rico: " + a[0].fortuna());
                    prueba.assertTrue(a[1].fortuna() == 0 && !a[1].recogiendo(), "al otro se le han caído de las manos");
                    var sueltas = prueba.getLevel().getEntitiesOfClass(Calderilla.class, a[1].getBoundingBox().inflate(6));
                    prueba.assertValueEqual(sueltas.size(), 1, "y siguen en el suelo");
                    almas[0] = Almas.de(el);
                    Vec3 p = sueltas.get(0).position();
                    ir(el, o, p.x - o.getX(), p.z - o.getZ());
                }).thenIdle(3).thenExecute(() -> {
                    prueba.assertTrue(Almas.de(el) == almas[0] + Calderilla.ALMAS, "pisarlas basta para quedárselas: " + (Almas.de(el) - almas[0]));
                    a[0].enriquecer(9);
                    prueba.assertValueEqual(a[0].fortuna(), Acunado.FORTUNA_MAXIMA, "hay un tope");
                    a[1].discard();
                    ir(el, o, 12, 24);
                    herir(a[0], el, 1000);
                    var suyas = prueba.getLevel().getEntitiesOfClass(Calderilla.class, a[0].getBoundingBox().inflate(3));
                    prueba.assertTrue(suyas.size() == 1 && suyas.get(0).monto() == Calderilla.TOPE, "y al morir lo devuelve");
                    suyas.forEach(Calderilla::discard);
                    prueba.assertTrue(Calderilla.soltar(prueba.getLevel(), new Vec3(o.getX() + 40, 100, o.getZ()), 1) == null, "sobre el vacío se pierden");
                    fin(prueba, el);
                });
    }

    @GameTest(template = "vacio", batch = "monedas2", timeoutTicks = 4000)
    public static void aQuienTienePrecioLeDueleMasYElOtroLoLibra(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 11600);
        Tasador[] t = new Tasador[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 6);
            ir(otro, o, 6, 12);
            t[0] = solo(poner(prueba, Registros.TASADOR.get(), o, 0, 12));
            t[0].goalSelector.removeAllGoals(g -> true);
            t[0].setTarget(el);
        }, 1, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(t[0] != null && t[0].tasando(), "aún no mira"))
                .thenExecute(() -> t[0].perderAguante(1, true)).thenIdle(2).thenExecute(() -> {
                    prueba.assertTrue(!t[0].tasando() && !Tasador.tasado(el), "un golpe fuerte le corta la tasación");
                    t[0].iniciar(Accion.NINGUNA);
                }).thenWaitUntil(() -> prueba.assertTrue(Tasador.tasado(el), "aún sin precio")).thenExecute(() -> {
                    prueba.assertTrue(t[0].cubierto(el) && t[0].factorDano(Movimiento.PESADO, el) < 0.3F, "los golpes de quien tiene precio no le hacen nada");
                    prueba.assertTrue(!t[0].cubierto(otro) && t[0].factorDano(Movimiento.PESADO, otro) == 1, "los del otro, sí");
                    Acunado a = solo(poner(prueba, Registros.ACUNADO.get(), o, 3, 6));
                    float[] duele = new float[2];
                    for (int i = 0; i < 2; i++) {
                        ServerPlayer j = i == 0 ? el : otro;
                        Combate.proteger(j, 0);
                        j.setHealth(j.getMaxHealth());
                        j.invulnerableTime = 0;
                        j.hurt(j.damageSources().mobAttack(a), 4);
                        duele[i] = j.getMaxHealth() - j.getHealth();
                    }
                    prueba.assertTrue(duele[1] > 0 && Math.abs(duele[0] / duele[1] - Tasador.RECARGO) < 0.1F, "le duele más: " + duele[0] + " y " + duele[1]);
                    prueba.assertValueEqual(a.fortuna(), 1, "y paga a quien le pega, pero solo él");
                    a.discard();
                    t[0].perderAguante(1000, true);
                    prueba.assertTrue(!Tasador.tasado(el) && !t[0].cubierto(el), "aturdido, se acabó el precio");
                    t[0].iniciar(Accion.NINGUNA);
                    t[0].tasar(otro);
                    prueba.assertTrue(Tasador.tasado(otro), "ahora el otro");
                    t[0].discard();
                    prueba.assertFalse(Tasador.tasado(otro), "si desaparece, no deja a nadie marcado");
                    fin(prueba, el, otro);
                });
    }

    @GameTest(template = "vacio", batch = "monedas3", timeoutTicks = 4000)
    public static void elArcaCerradaNoSienteYAbiertaTragaMonedas(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.CAMPANERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 12000);
        Arca[] a = new Arca[1];
        float[] vida = new float[1];
        Calderilla[] m = new Calderilla[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, -11, 0);
            a[0] = solo(poner(prueba, Registros.ARCA.get(), o, 0, 12));
            a[0].goalSelector.removeAllGoals(g -> true);
        }, 5, () -> {
            prueba.assertTrue(!a[0].abierta() && a[0].cubierto(el) && a[0].factorDano(Movimiento.LIGERO1, el) == Arca.CERRADA, "cerrada, nada");
            for (int i = 1; i < Arca.FORCEJEOS; i++) prueba.assertTrue(a[0].factorDano(Movimiento.PESADO, el) == Arca.CERRADA, "aún aguanta");
            prueba.assertTrue(a[0].factorDano(Movimiento.PESADO, el) == Arca.DESTAPADA && a[0].abierta(), "a golpes fuertes salta la tapa");
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(a[0] != null && a[0].abierta(), "aún no")).thenIdle(Arca.ABIERTA_A_GOLPES + 2).thenExecute(() -> {
            prueba.assertFalse(a[0].abierta(), "al rato se cierra");
            a[0].iniciar(Accion.ATAQUE);
            a[0].sufrirParry(el);
            prueba.assertTrue(a[0].abierta(), "un parry también la abre");
            a[0].setHealth(40);
            vida[0] = a[0].getHealth();
            a[0].iniciar(Accion.NINGUNA);
            m[0] = Calderilla.soltar(prueba.getLevel(), a[0].position().add(5, 0, 0), 2);
        }).thenWaitUntil(() -> prueba.assertTrue(m[0].isRemoved(), "aún no se las ha tragado")).thenExecute(() -> {
            prueba.assertTrue(a[0].getHealth() > vida[0] + 5, "las monedas la curan: " + a[0].getHealth());
            a[0].discard();
            fin(prueba, el);
        });
    }

    // --- Sexto círculo ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "fe1", timeoutTicks = 4000)
    public static void elSermonCuraYCualquierGolpeLoCorta(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 13600);
        Predicador[] p = new Predicador[1];
        Olvidado[] h = new Olvidado[1];
        float[] vida = new float[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 0);
            p[0] = solo(poner(prueba, Registros.PREDICADOR.get(), o, 0, 16));
            h[0] = solo(poner(prueba, Registros.OLVIDADO.get(), o, 5, 16));
            p[0].goalSelector.removeAllGoals(g -> true);
            h[0].goalSelector.removeAllGoals(g -> true);
            p[0].setTarget(el);
        }, 200, () -> {
            prueba.assertFalse(p[0].predicando(), "sin heridos no predica");
            h[0].setHealth(vida[0] = 5);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(h[0] != null && h[0].getHealth() > vida[0] && vida[0] > 0, "aún no")).thenExecute(() -> {
            prueba.assertTrue(p[0].predicando(), "lo cura el sermón");
            herir(p[0], el, 1);
            prueba.assertTrue(p[0].accion() == Accion.TAMBALEO, "el golpe más leve lo atraganta");
            vida[0] = h[0].getHealth();
        }).thenIdle(60).thenExecute(() -> {
            prueba.assertValueEqual(h[0].getHealth(), vida[0], "y se acabó la cura");
            p[0].discard();
            h[0].discard();
            fin(prueba, el);
        });
    }

    @GameTest(template = "vacio", batch = "fe2", timeoutTicks = 4000)
    public static void elPenitenteDevuelveLoQueLePeganDeCara(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 14000);
        Penitente[] p = new Penitente[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 4);
            ir(otro, o, 0, 16);
            p[0] = solo(poner(prueba, Registros.PENITENTE.get(), o, 0, 10));
            p[0].goalSelector.removeAllGoals(g -> true);
            p[0].setTarget(el);
        }, 1, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(p[0] != null && p[0].azotandose() && p[0].tiempoAccion() > 20, "aún no"))
                .thenExecute(() -> p[0].perderAguante(1, true)).thenIdle(50).thenExecute(() -> {
                    prueba.assertFalse(p[0].mortificado(), "un golpe fuerte le corta la penitencia");
                }).thenWaitUntil(() -> prueba.assertTrue(p[0].mortificado(), "aún no")).thenExecute(() -> {
                    for (ServerPlayer j : List.of(el, otro)) {
                        Combate.proteger(j, 0);
                        j.setHealth(j.getMaxHealth());
                        j.invulnerableTime = 0;
                    }
                    prueba.assertTrue(p[0].cubierto(el) && !p[0].cubierto(otro), "el que está delante y el que está detrás");
                    float antes = p[0].getHealth();
                    herir(p[0], el, 10);
                    prueba.assertTrue(p[0].getHealth() < antes - 9, "el golpe entra entero");
                    prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "pero le duele a quien se lo da");
                    herir(p[0], otro, 10);
                    prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "por la espalda, no");
                    el.setHealth(1);
                    herir(p[0], el, 20);
                    prueba.assertTrue(el.isAlive() && el.getHealth() >= 1, "nunca mata");
                    p[0].perderAguante(1000, true);
                    prueba.assertFalse(p[0].mortificado(), "aturdido, se le pasa");
                    p[0].discard();
                    fin(prueba, el, otro);
                });
    }

    @GameTest(template = "vacio", batch = "fe3", timeoutTicks = 4000)
    public static void lasReliquiasSeRompenPorTurnos(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 14400);
        Relicario[] r = new Relicario[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, -5, 6);
            ir(otro, o, 5, 6);
            r[0] = solo(poner(prueba, Registros.RELICARIO.get(), o, 0, 12));
            r[0].goalSelector.removeAllGoals(g -> true);
        }, 5, () -> {
            for (int i = 0; i < Relicario.RELIQUIAS; i++) {
                ServerPlayer suya = r[0].turno() == Hermano.SEPULTURERO ? el : otro, no = suya == el ? otro : el;
                prueba.assertTrue(r[0].cubierto(no) && !r[0].cubierto(suya), "a cada uno le toca la suya");
                for (int k = 0; k < 6; k++) herir(r[0], no, 10);
                prueba.assertValueEqual(r[0].reliquias(), Relicario.RELIQUIAS - i, "la del otro no la rompe");
                for (int k = 0; k < 2; k++) herir(r[0], suya, Relicario.DURA * r[0].dificultad().vida / 2 + 0.1F);
                prueba.assertValueEqual(r[0].reliquias(), Relicario.RELIQUIAS - i - 1, "la suya, sí");
            }
            prueba.assertTrue(!r[0].cubierto(el) && !r[0].cubierto(otro), "vacío, vale cualquiera");
            float antes = r[0].getHealth();
            herir(r[0], el, 10);
            prueba.assertTrue(antes - r[0].getHealth() > 13, "y le duele más");
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(r[0] != null && r[0].recogiendo(), "aún no")).thenExecute(() -> {
            herir(r[0], el, Relicario.ESTORBO / 2);
            prueba.assertTrue(r[0].recogiendo(), "un golpe no basta");
            herir(r[0], otro, Relicario.ESTORBO / 2);
            prueba.assertTrue(!r[0].recogiendo() && r[0].reliquias() == 0, "a golpes no se rehace");
        }).thenWaitUntil(() -> prueba.assertTrue(r[0].reliquias() > 0, "si lo dejan, sí")).thenExecute(() -> {
            prueba.assertValueEqual(r[0].reliquias(), Relicario.RELIQUIAS - 1, "con una menos");
            // los huesos salen donde estaban al señalarlos, no donde están
            ir(el, o, -5, 6);
            ir(otro, o, 5, 6);
            r[0].setTarget(el);
            r[0].iniciar(Accion.CARGA);
        }).thenIdle(20).thenExecute(() -> {
            ir(otro, o, 11, 6);
            for (ServerPlayer j : List.of(el, otro)) {
                Combate.proteger(j, 0);
                j.setHealth(j.getMaxHealth());
                j.invulnerableTime = 0;
            }
        }).thenIdle(22).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a quien se queda le brotan debajo");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "a quien se aparta, no");
            // sin su hermano en pie, nadie se queda sin poder romperlas
            r[0].discard();
            fin(prueba, el, otro);
        });
    }

    // --- Séptimo círculo -------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "na1", timeoutTicks = 4000)
    public static void unGolpeFuerteLeCambiaElBandoHastaQueLeRecuerdanElSuyo(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 14800);
        Mesnadero[] m = new Mesnadero[1];
        EnemigoAbismo[] v = new EnemigoAbismo[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, -2);
            m[0] = solo(poner(prueba, Registros.MESNADERO.get(), o, 0, 12));
            v[0] = solo(poner(prueba, Registros.OLVIDADO.get(), o, 0, 16));
            v[0].goalSelector.removeAllGoals(g -> true);
        }, 5, () -> {
            herir(m[0], el, 1);
            m[0].perderAguante(4, false);
            prueba.assertFalse(m[0].pasado(), "uno flojo no basta");
            m[0].perderAguante(4, true);
            prueba.assertTrue(m[0].pasado(), "uno fuerte, sí");
            herir(m[0], el, 1);
            prueba.assertTrue(m[0].pasado(), "el resto del mismo golpe no lo devuelve");
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(v[0] != null && v[0].getHealth() < v[0].getMaxHealth(), "aún no")).thenExecute(() -> {
            prueba.assertTrue(m[0].pasado() && el.getHealth() == el.getMaxHealth(), "pega a los suyos y no al hermano");
        }).thenIdle(30).thenExecute(() -> {
            herir(m[0], el, 1);
            prueba.assertFalse(m[0].pasado(), "si lo hieren, se acuerda");
            m[0].perderAguante(4, true);
            prueba.assertFalse(m[0].pasado(), "y tarda en volver a olvidarse");
            m[0].discard();
            v[0].discard();
            // solo, no hay a quién pegar
            m[0] = solo(poner(prueba, Registros.MESNADERO.get(), o, 0, 12));
            herir(m[0], el, 1);
            m[0].perderAguante(4, true);
            prueba.assertFalse(m[0].pasado(), "sin nadie más, no cambia");
            m[0].discard();
            fin(prueba, el);
        });
    }

    @GameTest(template = "vacio", batch = "na2", timeoutTicks = 4000)
    public static void laCargaLaTumbaElHermanoAlQueNoApunta(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 15200);
        Centauro[] c = new Centauro[1];
        float[] vida = new float[1];
        Runnable carga = () -> {
            for (ServerPlayer j : List.of(el, otro)) {
                Combate.proteger(j, 0);
                j.setHealth(j.getMaxHealth());
                j.invulnerableTime = 0;
            }
            c[0].moveTo(o.getX(), o.getY() + 1, o.getZ() + 22, 180, 0);
            ir(el, o, 0, 6);
            ir(otro, o, 8, 14);
            c[0].setTarget(el);
            c[0].iniciar(Accion.CARGA);
        };
        enMarcha(prueba, o, () -> {
            c[0] = solo(poner(prueba, Registros.CENTAURO.get(), o, 0, 22));
            c[0].goalSelector.removeAllGoals(g -> true);
            carga.run();
        }, 5, () -> {
            prueba.assertTrue(c[0].cubierto(el) && !c[0].cubierto(otro), "de cara a quien apunta, casi no le entra");
            herir(c[0], otro, 1);
            prueba.assertTrue(c[0].accion() == Accion.CARGA, "al arrancar aún es pronto");
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(c[0] != null && c[0].corriendo(), "aún no")).thenExecute(() -> {
            vida[0] = c[0].getHealth();
            herir(c[0], el, 10);
            prueba.assertTrue(c[0].corriendo() && vida[0] - c[0].getHealth() < 5, "su presa no lo para");
            herir(c[0], otro, 1);
            prueba.assertTrue(c[0].accion() == Accion.DERRIBADO, "el otro, sí: " + c[0].accion());
            // sin nadie que lo tumbe, llega, hiere y pasa de largo
            carga.run();
        }).thenWaitUntil(() -> prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "aún no")).thenWaitUntil(() -> prueba.assertTrue(c[0].accion() != Accion.CARGA, "aún no")).thenExecute(() -> {
            prueba.assertTrue(c[0].getZ() < o.getZ() + 5, "pasa de largo: " + (c[0].getZ() - o.getZ()));
            prueba.assertTrue(c[0].getZ() > o.getZ() - 4 && c[0].getY() > o.getY(), "y no se tira por el borde");
            prueba.assertTrue(el.getHealth() > 0 && otro.getHealth() == otro.getMaxHealth(), "solo a quien estaba delante");
            // con su presa sola, cualquiera vale
            carga.run();
            ir(otro, o, 60, 14);
        }).thenIdle(24).thenExecute(() -> {
            prueba.assertFalse(c[0].cubierto(el), "sin su hermano, no se cubre");
            herir(c[0], el, 1);
            prueba.assertTrue(c[0].accion() == Accion.DERRIBADO, "y lo tumba él");
            c[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "na3", timeoutTicks = 4000)
    public static void siLoDejanLlorarSeAbreYSiNoSeRevuelve(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 15600);
        ArbolVivo[] a = new ArbolVivo[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, -3, 2);
            ir(otro, o, 11, 2);
            a[0] = solo(poner(prueba, Registros.ARBOL_VIVO.get(), o, 0, 16));
            a[0].goalSelector.removeAllGoals(g -> true);
        }, 5, () -> {
            float antes = a[0].getHealth();
            herir(a[0], el, 20);
            prueba.assertTrue(a[0].cubierto(el) && Math.abs(antes - a[0].getHealth() - 20 * ArbolVivo.CORTEZA) < 1.5F, "la corteza para la mitad: " + (antes - a[0].getHealth()));
            a[0].iniciar(Accion.CONJURAR);
            herir(a[0], el, ArbolVivo.ROCE / 2);
            prueba.assertTrue(a[0].llorando(), "un roce se le perdona");
            antes = a[0].getHealth();
            herir(a[0], otro, ArbolVivo.ROCE);
            prueba.assertTrue(!a[0].llorando() && a[0].accion() == Accion.ATAQUE_IMPARABLE && a[0].getHealth() > antes && !a[0].abierto(), "si le pegan, se cura y se revuelve");
            a[0].iniciar(Accion.CONJURAR);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(a[0] != null && a[0].abierto(), "aún no")).thenExecute(() -> {
            float antes = a[0].getHealth();
            herir(a[0], el, 10);
            prueba.assertTrue(!a[0].cubierto(el) && antes - a[0].getHealth() > 12, "abierto, le duele más");
        }).thenWaitUntil(() -> prueba.assertTrue(!a[0].abierto(), "aún no")).thenExecute(() -> {
            // las raíces van a donde estaba al señalarlas
            for (ServerPlayer j : List.of(el, otro)) {
                Combate.proteger(j, 0);
                j.setHealth(j.getMaxHealth());
                j.invulnerableTime = 0;
            }
            ir(el, o, 0, 7);
            ir(otro, o, 6, 7);
            a[0].setTarget(el);
            a[0].iniciar(Accion.CARGA);
        }).thenIdle(50).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a quien está en la línea lo alcanzan");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "a quien está a un lado, no");
            a[0].discard();
            fin(prueba, el, otro);
        });
    }

    // --- Noveno círculo --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "helada1", timeoutTicks = 4000)
    public static void elHieloSePartePorElGolpeFuerteYSaltaElDeAlLado(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 17200);
        Gelido[] g = new Gelido[4];
        enMarcha(prueba, o, () -> {
            ir(el, o, -10, 0);
            ir(otro, o, 10, 0);
            // tres en fila, a dos pasos uno de otro, y uno aparte
            for (int i = 0; i < 4; i++) {
                g[i] = solo(poner(prueba, Registros.GELIDO.get(), o, i == 3 ? -9 : i * 2.4, 18));
                g[i].goalSelector.removeAllGoals(x -> true);
            }
        }, 5, () -> {
            float vida = g[0].getHealth();
            herir(g[0], el, 10);
            g[0].perderAguante(4, false);
            prueba.assertTrue(vida - g[0].getHealth() < 5 && g[0].helado() && g[0].cubierto(el), "los flojos se quedan en el hielo");
            g[0].perderAguante(4, true);
            prueba.assertTrue(!g[0].helado() && g[1].helado(), "uno fuerte lo parte, y el de al lado tarda un poco");
            vida = g[0].getHealth();
            herir(g[0], otro, 10);
            prueba.assertTrue(vida - g[0].getHealth() > 11, "sin él, le duele más");
            g[3].sufrirParry(el);
            prueba.assertFalse(g[3].helado(), "un parry también lo parte");
            g[3].discard();
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(g[2] != null && !g[2].helado(), "aún no")).thenExecute(() -> {
            prueba.assertTrue(!g[1].helado() && g[1].getHealth() < g[1].getMaxHealth() && g[2].getHealth() < g[2].getMaxHealth(), "salta de uno a otro, y las esquirlas hieren");
            g[1].discard();
            g[2].discard();
        }).thenIdle(Gelido.CUAJA / 2).thenExecute(() -> herir(g[0], el, 0.1F)).thenIdle(Gelido.CUAJA / 2 + 20).thenExecute(() -> prueba.assertFalse(g[0].helado(), "si lo tocan, vuelve a empezar"))
                .thenIdle(Gelido.CUAJA / 2 + 20).thenExecute(() -> {
            prueba.assertTrue(g[0].helado(), "si lo dejan en paz, se le rehace");
            g[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "helada2", timeoutTicks = 4000)
    public static void elJudasMienteDeRodillasYSoloLoDescubrenPorLaEspalda(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 17600);
        Judas[] m = new Judas[1];
        Runnable nuevo = () -> {
            como(el, otro);
            ir(el, o, 0, 10);
            ir(otro, o, 0, 16);
            el.setYRot(0);
            otro.setYRot(180);
            m[0] = solo(poner(prueba, Registros.JUDAS.get(), o, 0, 13));
            m[0].goalSelector.removeAllGoals(g -> true);
        };
        enMarcha(prueba, o, nuevo, 5, () -> {
            herir(m[0], el, m[0].getMaxHealth() * 0.32F);
            m[0].perderAguante(8, true);
            prueba.assertTrue(m[0].rogando(), "va perdiendo y se arrodilla, aunque el golpe sea fuerte: " + m[0].accion());
            prueba.assertTrue(m[0].cubierto(el) && !m[0].cubierto(otro), "de frente no sirve; por detrás, sí");
            float vida = m[0].getHealth();
            herir(m[0], otro, 10);
            prueba.assertTrue(vida - m[0].getHealth() > 19 && m[0].accion() == Accion.ATURDIDO, "por la espalda lo descubren: " + m[0].accion());
            m[0].discard();
            nuevo.run();
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(m[0] != null && !m[0].rogando() && m[0].getHealth() == m[0].getMaxHealth() && m[0].onGround() && m[0].isAlive() && m[0].tickCount > 4, "aún no")).thenExecute(() -> {
            herir(m[0], el, m[0].getMaxHealth() * 0.32F);
            prueba.assertTrue(m[0].rogando(), "otra vez");
            float vida = m[0].getHealth();
            herir(m[0], el, 10);
            m[0].perderAguante(8, true);
            prueba.assertTrue(vida - m[0].getHealth() < 2 && m[0].accion() == Accion.ATAQUE_LARGO, "si le pega él, lo traiciona: " + m[0].accion());
            prueba.assertTrue(m[0].getZ() < el.getZ() - 0.8, "y sale a su espalda");
        }).thenIdle(Judas.PUNAL + 3).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth() && otro.getHealth() == otro.getMaxHealth(), "lo apuñala a él");
            m[0].discard();
            nuevo.run();
        }).thenIdle(6).thenExecute(() -> {
            m[0].rogar(el);
        }).thenIdle(45).thenExecute(() -> {
            prueba.assertTrue(m[0].rogando(), "mientras lo mira, sigue con el cuento");
            el.setYRot(180);
        }).thenIdle(3).thenExecute(() -> {
            prueba.assertTrue(m[0].accion() == Accion.ATAQUE_LARGO, "en cuanto le da la espalda, no");
            m[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "helada3", timeoutTicks = 4000)
    public static void alTempanoLeSacanLosPresosPorElLadoQueLlama(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 18000);
        Tempano[] t = new Tempano[1];
        Gelido[] g = new Gelido[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 10);
            ir(otro, o, 0, 18);
            t[0] = solo(poner(prueba, Registros.TEMPANO.get(), o, 0, 14));
            t[0].goalSelector.removeAllGoals(x -> true);
        }, 5, () -> {
            prueba.assertTrue(t[0].lado(el) == -1 && t[0].lado(otro) == 0, "de cara a uno, de espaldas al otro");
            float vida = t[0].getHealth();
            herir(t[0], el, 10);
            prueba.assertTrue(vida - t[0].getHealth() < 5, "con los tres dentro, casi nada");
            t[0].llamar(0);
            t[0].perderAguante(1, true);
            prueba.assertTrue(t[0].presos() == 3, "de cara no se saca a nadie");
            herir(t[0], otro, 1);
            t[0].perderAguante(1, false);
            prueba.assertTrue(t[0].presos() == 3, "ni con uno flojo");
            t[0].perderAguante(1, true);
            prueba.assertTrue(t[0].presos() == 2 && !t[0].dentro(0) && t[0].llama() == -1 && t[0].aguante() < 0.7F, "por su lado, sí");
            t[0].perderAguante(1, true);
            prueba.assertTrue(t[0].presos() == 2, "si no llama nadie, tampoco");
            // y los dos costados, cada uno por el suyo
            for (int i = 1; i <= 2; i++) {
                ir(otro, o, i == 1 ? 4 : -4, 14);
                if (t[0].lado(otro) != i) ir(otro, o, i == 1 ? -4 : 4, 14);
                prueba.assertTrue(t[0].lado(otro) == i, "cada costado es uno");
                t[0].rehacerse(200);
                t[0].llamar(i);
                herir(t[0], otro, 1);
                t[0].perderAguante(1, true);
            }
            prueba.assertTrue(t[0].presos() == 0, "salen los tres");
            t[0].rehacerse(200);
            vida = t[0].getHealth();
            herir(t[0], el, 10);
            prueba.assertTrue(vida - t[0].getHealth() > 9 && !t[0].cubierto(el), "vacío, le duele todo");
            // resbala en línea recta, y a los suyos les parte el hielo
            como(el, otro);
            ir(el, o, 0, 2);
            ir(otro, o, 7, 8);
            g[0] = solo(poner(prueba, Registros.GELIDO.get(), o, 0, 9));
            g[0].goalSelector.removeAllGoals(x -> true);
            g[0].iniciar(Accion.NINGUNA);
            t[0].iniciar(Accion.NINGUNA);
            t[0].setTarget(el);
            t[0].iniciar(Accion.CARGA);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(g[0] != null && t[0].accion() == Accion.NINGUNA, "aún no")).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a quien está en la línea se lo lleva");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "a quien está a un lado, no");
            prueba.assertFalse(g[0].isAlive() && g[0].helado(), "y al suyo le parte el hielo");
            prueba.assertTrue(t[0].getZ() > o.getZ() - 4, "no se tira al vacío");
            t[0].discard();
            g[0].discard();
            fin(prueba, el, otro);
        });
    }

    // --- Octavo círculo --------------------------------------------------------------------------

    private static void como(ServerPlayer... todos) {
        for (ServerPlayer j : todos) {
            Combate.proteger(j, 0);
            j.setHealth(j.getMaxHealth());
            j.invulnerableTime = 0;
        }
    }

    @GameTest(template = "vacio", batch = "tablas1", timeoutTicks = 4000)
    public static void alImpostorLeQuitaLaCaretaElHermanoAlQueNoCopia(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 16000);
        Impostor[] m = new Impostor[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, -6, 0);
            ir(otro, o, 6, 0);
            m[0] = solo(poner(prueba, Registros.IMPOSTOR.get(), o, 0, 18));
            m[0].goalSelector.removeAllGoals(g -> true);
            m[0].copiar(Hermano.SEPULTURERO);
        }, 5, () -> {
            float vida = m[0].getHealth();
            herir(m[0], el, 10);
            prueba.assertTrue(vida - m[0].getHealth() < 5, "sus propios golpes se los sabe");
            m[0].perderAguante(3, true);
            prueba.assertTrue(m[0].conCareta() && m[0].accion() == Accion.NINGUNA, "ni los fuertes");
            vida = m[0].getHealth();
            herir(m[0], otro, 10);
            m[0].perderAguante(3, false);
            prueba.assertTrue(vida - m[0].getHealth() > 9 && m[0].conCareta(), "los del otro, no");
            m[0].perderAguante(3, true);
            prueba.assertFalse(m[0].conCareta(), "y uno fuerte se la quita");
            vida = m[0].getHealth();
            herir(m[0], el, 8);
            prueba.assertTrue(vida - m[0].getHealth() > 9, "sin careta le duele más de los dos");
            m[0].discard();
            // con el otro lejos, vale cualquiera
            m[0] = solo(poner(prueba, Registros.IMPOSTOR.get(), o, 0, 18));
            m[0].copiar(Hermano.SEPULTURERO);
            ir(otro, o, 90, 0);
            prueba.assertFalse(m[0].cubierto(el), "solo, también puede");
            m[0].sufrirParry(el);
            prueba.assertFalse(m[0].conCareta(), "un parry también se la quita");
            m[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "tablas2", timeoutTicks = 4000)
    public static void elTramoyistaLosCambiaDeSitioSiNadieLoCorta(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 16400);
        Tramoyista[] t = new Tramoyista[1];
        net.minecraft.world.phys.Vec3[] donde = new net.minecraft.world.phys.Vec3[2];
        enMarcha(prueba, o, () -> {
            ir(el, o, -6, 6);
            ir(otro, o, 6, 10);
            t[0] = solo(poner(prueba, Registros.TRAMOYISTA.get(), o, 0, 20));
            t[0].goalSelector.removeAllGoals(g -> true);
        }, 5, () -> {
            t[0].iniciar(Accion.CONJURAR);
            herir(t[0], el, Tramoyista.ROCE / 2);
            prueba.assertTrue(t[0].tirando(), "un roce no lo corta");
            herir(t[0], otro, Tramoyista.ROCE);
            prueba.assertTrue(t[0].accion() == Accion.DERRIBADO, "entre los dos, sí: " + t[0].accion());
            t[0].iniciar(Accion.CONJURAR);
            herir(t[0], el, 1);
            t[0].perderAguante(1, true);
            prueba.assertTrue(!t[0].tirando(), "y uno fuerte, también");
            t[0].discard();
            t[0] = solo(poner(prueba, Registros.TRAMOYISTA.get(), o, 0, 20));
            t[0].goalSelector.removeAllGoals(g -> true);
            for (ServerPlayer j : List.of(el, otro)) j.setOnGround(true);
            donde[0] = el.position();
            donde[1] = otro.position();
            t[0].iniciar(Accion.CONJURAR);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(donde[0] != null && el.position().distanceTo(donde[1]) < 1, "aún no")).thenExecute(() -> {
            prueba.assertTrue(otro.position().distanceTo(donde[0]) < 1, "cada uno donde estaba el otro");
            prueba.assertTrue(el.getHealth() == el.getMaxHealth(), "el cambio solo no hiere");
            Combate.proteger(el, 0);
            Combate.proteger(otro, 0);
            ir(otro, o, -11, 6);
        }).thenIdle(40).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a quien se queda le cae el saco");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "a quien se aparta, no");
            t[0].discard();
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "tablas3", timeoutTicks = 4000)
    public static void elTitiriteroLevantaALosQueCaenDeUnGolpeFlojo(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 0.5);
        BlockPos o = explanada(prueba, 16800);
        Titiritero[] t = new Titiritero[1];
        EnemigoAbismo[] v = new EnemigoAbismo[2];
        enMarcha(prueba, o, () -> {
            ir(el, o, -12, -3);
            ir(otro, o, 12, -3);
            t[0] = solo(poner(prueba, Registros.TITIRITERO.get(), o, 0, 22));
            t[0].goalSelector.removeAllGoals(g -> true);
            for (int i = 0; i < 2; i++) {
                v[i] = solo(poner(prueba, Registros.OLVIDADO.get(), o, i * 5 - 3, 14));
                v[i].goalSelector.removeAllGoals(g -> true);
            }
        }, 5, () -> {
            float vida = t[0].getHealth();
            herir(t[0], el, 10);
            prueba.assertTrue(vida - t[0].getHealth() > 9, "sin nadie colgado, le entra todo");
            for (EnemigoAbismo e : v) herir(e, el, 500);
            prueba.assertTrue(v[0].isAlive() && v[0].colgado() && v[1].colgado() && t[0].colgados() == 2, "los recoge");
            vida = v[0].getHealth();
            herir(v[0], el, 500);
            prueba.assertTrue(v[0].isAlive() && v[0].getHealth() == vida, "mientras se levanta no se le puede herir");
            vida = t[0].getHealth();
            herir(t[0], el, 10);
            prueba.assertTrue(t[0].cubierto(null) && vida - t[0].getHealth() < 6, "con el telón echado, la mitad");
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(v[1] != null && v[1].colgado() && v[1].accion() == Accion.NINGUNA, "aún no")).thenIdle(3).thenExecute(() -> {
            herir(v[0], el, 1);
            v[0].perderAguante(1, true);
            prueba.assertFalse(v[0].isAlive(), "un golpe fuerte corta el hilo");
            prueba.assertTrue(v[1].isAlive(), "y el otro sigue");
            t[0].setHealth(t[0].getMaxHealth());
            herir(t[0], el, 1);
            t[0].perderAguante(500, true);
            prueba.assertTrue(t[0].accion() == Accion.ATURDIDO, "aturdido: " + t[0].accion());
        }).thenIdle(12).thenExecute(() -> {
            prueba.assertFalse(v[1].isAlive(), "si lo aturden, se le caen todos");
            prueba.assertTrue(t[0].colgados() == 0, "y se queda sin nadie");
            t[0].iniciar(Accion.NINGUNA);
            // el lazo va a donde estaba al apuntar
            como(el, otro);
            ir(el, o, 0, 12);
            ir(otro, o, 6, 12);
            t[0].setTarget(el);
            t[0].iniciar(Accion.CARGA);
        }).thenIdle(40).thenExecute(() -> {
            prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a quien está en la línea lo engancha");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "a quien está a un lado, no");
            // y sin él, los muertos se quedan muertos
            t[0].discard();
            v[0] = solo(poner(prueba, Registros.OLVIDADO.get(), o, -3, 16));
            herir(v[0], el, 500);
            prueba.assertFalse(v[0].isAlive(), "sin él no se levanta nadie");
            fin(prueba, el, otro);
        });
    }

    // --- Quinto círculo --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "ira1", timeoutTicks = 4000)
    public static void alQueNadieGolpeaLeCreceLaIra(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 12400);
        Furioso[] f = new Furioso[2];
        double[] antes = new double[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 0);
            for (int i = 0; i < 2; i++) {
                f[i] = solo(poner(prueba, Registros.AHOGADO.get(), o, i * 8 - 4, 18));
                f[i].goalSelector.removeAllGoals(g -> true);
                f[i].setTarget(el);
            }
            antes[0] = f[0].getAttributeValue(Attributes.MOVEMENT_SPEED);
        }, Furioso.TICKS_IRA - 20, () -> {
            prueba.assertTrue(f[0].ira() == 0, "aún está en calma");
            herir(f[1], el, 1);
        });
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(f[0] != null && f[0].ira() == 1, "aún no")).thenExecute(() -> {
            prueba.assertTrue(f[1].ira() == 0, "el golpe la deja a cero");
            prueba.assertTrue(f[0].getAttributeValue(Attributes.MOVEMENT_SPEED) > antes[0] * 1.1, "corre más");
        }).thenWaitUntil(() -> prueba.assertTrue(f[0].ira() == Furioso.IRA_MAXIMA, "aún no")).thenExecute(() -> {
            prueba.assertTrue(f[0].getAttributeValue(Attributes.ATTACK_DAMAGE) > 5, "y pega más");
            f[0].enfurecer(5);
            prueba.assertValueEqual(f[0].ira(), Furioso.IRA_MAXIMA, "hay un tope");
            herir(f[0], el, 1);
            prueba.assertTrue(f[0].ira() == 0 && f[0].getAttributeValue(Attributes.MOVEMENT_SPEED) == antes[0], "un golpe y vuelve a ser el de antes");
            fin(prueba, el);
        });
    }

    @GameTest(template = "vacio", batch = "ira2", timeoutTicks = 4000)
    public static void elTamborLosEnfureceYAlCortarloSeCalman(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.CAMPANERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 12800);
        Atizador[] a = new Atizador[1];
        Furioso[] f = new Furioso[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 0);
            a[0] = solo(poner(prueba, Registros.ATIZADOR.get(), o, 0, 16));
            f[0] = solo(poner(prueba, Registros.AHOGADO.get(), o, 5, 16));
            a[0].goalSelector.removeAllGoals(g -> true);
            f[0].goalSelector.removeAllGoals(g -> true);
            a[0].setTarget(el);
        }, 1, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(a[0] != null && a[0].redoblando() && f[0].ira() == 2, "aún no")).thenExecute(() -> {
            a[0].frenarConCampana(40);
            prueba.assertTrue(!a[0].redoblando() && a[0].accion() == Accion.TAMBALEO, "la campanada le rompe el compás");
            prueba.assertValueEqual(f[0].ira(), 0, "y se les pasa");
        }).thenWaitUntil(() -> prueba.assertTrue(a[0].redoblando() && f[0].ira() == 1, "aún no")).thenExecute(() -> {
            a[0].perderAguante(1, true);
            prueba.assertTrue(!a[0].redoblando() && f[0].ira() == 0, "un golpe fuerte, igual");
        }).thenWaitUntil(() -> prueba.assertTrue(f[0].ira() == Furioso.IRA_MAXIMA, "si nadie lo corta, al máximo")).thenExecute(() -> {
            f[0].discard();
            fin(prueba, el);
            a[0].discard();
        });
    }

    @GameTest(template = "vacio", batch = "ira3", timeoutTicks = 4000)
    public static void elAnclaClavadaSeSujetaPisandola(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5);
        BlockPos o = explanada(prueba, 13200);
        Ancla[] a = new Ancla[1];
        Olvidado[] enMedio = new Olvidado[1];
        enMarcha(prueba, o, () -> {
            ir(el, o, 0, 6);
            a[0] = solo(poner(prueba, Registros.ANCLA.get(), o, 0, 15));
            a[0].setTarget(el);
            a[0].goalSelector.removeAllGoals(g -> true);
            a[0].iniciar(Accion.CARGA);
        }, 1, () -> {});
        prueba.startSequence().thenWaitUntil(() -> prueba.assertTrue(a[0] != null && a[0].clavada() != null, "aún no")).thenExecute(() -> {
            prueba.assertTrue(a[0].clavada().distanceTo(el.position()) < 0.6, "cae donde estaba");
            // se aparta a tiempo
            ir(el, o, 8, 2);
            Combate.proteger(el, 0);
        }).thenWaitUntil(() -> prueba.assertTrue(a[0].tirando(), "aún no tira")).thenExecute(() -> {
            prueba.assertValueEqual(el.getHealth(), el.getMaxHealth(), "a quien se aparta no le da");
            enMedio[0] = solo(poner(prueba, Registros.OLVIDADO.get(), o, 0, 10));
            enMedio[0].goalSelector.removeAllGoals(g -> true);
            ir(el, o, 0.3, 8.6);
        }).thenWaitUntil(() -> prueba.assertTrue(el.getHealth() < el.getMaxHealth(), "a la vuelta barre a quien pilla")).thenExecute(() ->
            prueba.assertTrue(a[0].accion() == Accion.ATAQUE_LARGO, "al volver, no al tirar")).thenIdle(8).thenExecute(() -> {
            prueba.assertTrue(enMedio[0].accion() == Accion.DERRIBADO, "también a los suyos: " + enMedio[0].accion());
            enMedio[0].discard();
        }).thenWaitUntil(() -> prueba.assertTrue(a[0].clavada() == null && a[0].accion() == Accion.NINGUNA, "vuelve a su mano")).thenExecute(() -> {
            ir(el, o, 0, 6);
            a[0].iniciar(Accion.CARGA);
        }).thenWaitUntil(() -> prueba.assertTrue(a[0].tirando(), "otra vez")).thenExecute(() -> {
            Vec3 p = a[0].clavada();
            ir(el, o, p.x - o.getX(), p.z - o.getZ());
        }).thenIdle(Ancla.TIRAR + 2).thenExecute(() -> prueba.assertTrue(a[0].tirando(), "con un hermano encima no la arranca: " + a[0].accion()))
                .thenIdle(Ancla.RINDE - Ancla.TIRAR + 4).thenExecute(() -> {
                    prueba.assertTrue(a[0].sePuedeRematar(), "y acaba por rendirse: " + a[0].accion());
                    a[0].discard();
                    fin(prueba, el);
                });
    }

    private static long pesados(Mapa n) { return n.enemigos().stream().filter(EnemigoAbismo::esPesado).count(); }
}
