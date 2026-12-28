package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.encarar;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.hacer;
import static com.nueveabismos.prueba.PruebasFase2.ir;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.Progreso;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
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

    @GameTest(template = "vacio", batch = "peleas2", timeoutTicks = 200)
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

    @GameTest(template = "vacio", batch = "peleas3", timeoutTicks = 200)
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

    // --- Turnos ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "peleas4", timeoutTicks = 700)
    public static void losGolpesNuncaLleganPegadosYSeRepartenEntreLosDos(GameTestHelper prueba) {
        BlockPos o = explanada(prueba, 6200);
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        ir(el, o, -4, 10);
        ir(otro, o, 4, 10);
        List<EnemigoAbismo> todos = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Olvidado e = poner(prueba, Registros.OLVIDADO.get(), o, -6 + i, 15);
            e.setTarget(el);
            todos.add(e);
        }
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
        prueba.runAfterDelay(500, () -> {
            prueba.assertTrue(ataques[0] > 200, "no dejan de atacar: " + ataques[0]);
            prueba.assertTrue(reparto[0] > 250, "y no van todos a por el mismo: " + reparto[0]);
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

    private static long pesados(Mapa n) { return n.enemigos().stream().filter(EnemigoAbismo::esPesado).count(); }
}
