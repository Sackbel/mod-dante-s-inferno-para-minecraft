package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.encarar;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.hacer;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Disparos;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.Proyectil;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.NivelDos;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Almas compartidas, compra de mejoras y efecto de cada una de las dieciséis. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasMejoras {
    /** Ticks que tarda un jugador recién llegado en poder recibir daño. */
    private static final int LISTO = 65;

    private PruebasMejoras() {}

    /** Quita la barrera invisible del recinto, para probar alcances mayores que él. */
    private static void abrir(GameTestHelper prueba) {
        for (int x = 0; x < 5; x++) for (int y = 1; y < 6; y++) prueba.setBlock(x, y, -1, Blocks.AIR);
    }

    private static ServerPlayer con(GameTestHelper prueba, Hermano h, double x, double z, Mejora... mejoras) {
        ServerPlayer j = PruebasFase2.jugador(prueba, h, x, z);
        j.setData(Registros.SEGUNDA, true);
        int bits = 0;
        for (Mejora m : mejoras) bits |= 1 << m.ordinal();
        j.setData(Registros.MEJORAS, bits);
        Partida.equipar(j);
        if (mejoras.length > 0 && mejoras[0].arma == h.segunda) hacer(j, Tipo.ARMA2);
        return j;
    }

    private static Olvidado olvidado(GameTestHelper prueba, double x, double z) {
        return prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(x, 2, z));
    }

    private static float perdida(EnemigoAbismo e) { return e.getMaxHealth() - e.getHealth(); }

    private static int disparos(ServerPlayer j) {
        return j.level().getEntitiesOfClass(Proyectil.class, j.getBoundingBox().inflate(12)).size();
    }

    private static void rematar(ServerPlayer j, EnemigoAbismo e) { e.hurt(j.damageSources().playerAttack(j), 1000); }

    // --- Almas y compras -------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "almas1")
    public static void lasAlmasSonParaLosDos(GameTestHelper prueba) {
        ServerPlayer el = con(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = con(prueba, Hermano.CAMPANERO, 3.5, 1.5),
                nadie = PruebasFase2.jugador(prueba, Hermano.NINGUNO, 2.5, 0.5);
        rematar(el, olvidado(prueba, 2.5, 3.5));
        prueba.assertValueEqual(Almas.de(el), Olvidado.ALMAS, "almas de quien derrota");
        prueba.assertValueEqual(Almas.de(otro), Olvidado.ALMAS, "y las mismas para su hermano");
        prueba.assertValueEqual(Almas.de(nadie), 0, "quien aún no ha elegido no recibe");
        fin(prueba, el, otro, nadie);
    }

    @GameTest(template = "vacio", batch = "almas2")
    public static void lasMejorasCuestanMasCadaVezYCambianLaForma(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 1.5, 1.5);
        Almas.dar(j, 59);
        prueba.assertFalse(Mejora.GIRO.comprar(j), "no alcanza");
        Almas.dar(j, 1);
        prueba.assertTrue(Mejora.GIRO.comprar(j), "alcanza justo, y en cualquier orden");
        prueba.assertValueEqual(Almas.de(j), 0, "se gastan");
        Almas.dar(j, 1000);
        prueba.assertFalse(Mejora.GIRO.comprar(j), "no se repite");
        prueba.assertFalse(Mejora.ECO.comprar(j), "ni se compran las del hermano");
        prueba.assertValueEqual(Mejora.forma(j, Arma.SEGADORA), 1, "forma con una");
        prueba.assertTrue(Mejora.FILO.comprar(j), "segunda");
        prueba.assertValueEqual(Almas.de(j), 910, "a 90");
        prueba.assertValueEqual(Mejora.forma(j, Arma.SEGADORA), 2, "forma con dos");
        Partida.equipar(j);
        prueba.assertValueEqual(j.getMainHandItem().get(DataComponents.CUSTOM_MODEL_DATA).value(), 2, "se ve en la mano");
        prueba.assertTrue(Mejora.RAICES.comprar(j) && Mejora.COSECHA.comprar(j), "tercera y cuarta");
        prueba.assertValueEqual(Almas.de(j), 570, "a 140 y 200");
        prueba.assertValueEqual(Mejora.forma(j, Arma.SEGADORA), 3, "forma con cuatro");
        prueba.assertValueEqual(Mejora.fuerza(j, Arma.SEGADORA), 1.2F, "daño");
        prueba.assertValueEqual(Mejora.fuerza(j, Arma.FAROL), 1F, "sin tocar la otra arma");
        prueba.assertValueEqual(Mejora.coste(Mejora.compradas(j), Arma.FAROL), 60, "que lleva su propia cuenta");
        fin(prueba, j);
    }

    @GameTest(template = "vacio", batch = "almas3")
    public static void sinLaSegundaArmaNoSeMejora(GameTestHelper prueba) {
        ServerPlayer j = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 1.5, 1.5);
        Almas.dar(j, 500);
        prueba.assertFalse(Mejora.ANDANADA.comprar(j), "todavía no tiene el Arco");
        prueba.assertTrue(Mejora.ECO.comprar(j), "el Badajo sí");
        fin(prueba, j);
    }

    @GameTest(template = "vacio", batch = "almas4")
    public static void lasMejorasSeGuardanConElJugador(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 1.5, 1.5, Mejora.FILO, Mejora.VORAZ), copia = PruebasFase2.jugador(prueba, Hermano.NINGUNO, 3.5, 1.5);
        Almas.dar(j, 77);
        var id = copia.getUUID();
        copia.load(j.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        copia.setUUID(id);
        prueba.assertValueEqual(Mejora.compradas(copia), Mejora.compradas(j), "mejoras");
        prueba.assertValueEqual(Almas.de(copia), 77, "almas");
        fin(prueba, j, copia);
    }

    @GameTest(template = "vacio", batch = "almas5")
    public static void cadaNivelTieneDosAltaresYNoSirvenEnPelea(GameTestHelper prueba) {
        ServerPlayer el = con(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = con(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 4000, 100, prueba.absolutePos(BlockPos.ZERO).getZ());
        List<ServerPlayer> dos = List.of(el, otro);
        Mapa uno = new Nivel(prueba.getLevel(), o, new Progreso(), () -> dos), segundo = new NivelDos(prueba.getLevel(), o.east(100), new Progreso(), () -> dos);
        uno.construir();
        segundo.construir();
        int[][] sitios = {{4, 5}, {7, 105}}, sitios2 = {{6, 5}, {7, 116}};
        for (int[] s : sitios) probarAltar(prueba, uno, el, o, s);
        for (int[] s : sitios2) probarAltar(prueba, segundo, el, o.east(100), s);
        PruebasFase2.ir(el, o, 0, 25);
        PruebasFase2.ir(otro, o, 1, 25);
        uno.tick();
        uno.tick();
        prueba.assertTrue(uno.peleando(), "empieza la pelea");
        PruebasFase2.ir(el, o, 4.5, 7);
        prueba.assertFalse(uno.enAltar(el), "en plena pelea no se compra");
        uno.reiniciarZona();
        fin(prueba, el, otro);
    }

    private static void probarAltar(GameTestHelper prueba, Mapa n, ServerPlayer j, BlockPos o, int[] s) {
        prueba.assertTrue(j.level().getBlockState(o.offset(s[0], 1, s[1])).is(Registros.ALTAR.get()), "altar en su sitio");
        PruebasFase2.ir(j, o, s[0] + 0.5, s[1] + 2.5);
        prueba.assertTrue(n.enAltar(j), "a su lado se usa");
        PruebasFase2.ir(j, o, s[0] + 0.5, s[1] + 6.5);
        prueba.assertFalse(n.enAltar(j), "de lejos no");
    }

    /** Un golpe idéntico con la tercera forma hace un 20 % más de daño. */
    @GameTest(template = "vacio", batch = "forma", timeoutTicks = 60)
    public static void cadaFormaDaMasDano(GameTestHelper prueba) {
        ServerPlayer base = con(prueba, Hermano.SEPULTURERO, 0.8, 1), mejor = con(prueba, Hermano.SEPULTURERO, 4.2, 1, Mejora.FILO, Mejora.GIRO, Mejora.RAICES, Mejora.COSECHA);
        Olvidado a = olvidado(prueba, 0.8, 3), b = olvidado(prueba, 4.2, 3);
        encarar(base, a);
        encarar(mejor, b);
        hacer(base, Tipo.LIGERO);
        hacer(mejor, Tipo.LIGERO);
        prueba.runAfterDelay(10, () -> {
            prueba.assertTrue(perdida(a) > 0 && Math.abs(perdida(b) / perdida(a) - 1.2F) < 0.02F, "daños: " + perdida(a) + " y " + perdida(b));
            fin(prueba, base, mejor);
        });
    }

    // --- Segadora --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "mejora1", timeoutTicks = 200)
    public static void filoSigueTrasElCuartoGolpe(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, -3, Mejora.FILO);
        // el jugador queda fuera de la plantilla: si cae en el chunk vecino, sin esto el filo no avanzaría
        ChunkPos suyo = j.chunkPosition();
        boolean cargado = prueba.getLevel().setChunkForced(suyo.x, suyo.z, true);
        abrir(prueba);
        Olvidado lejos = olvidado(prueba, 2.5, 3.5);
        lejos.setNoGravity(true);
        j.setYRot(0);
        for (int i = 0; i < 4; i++) prueba.runAfterDelay(1 + i * 10L, () -> hacer(j, Tipo.LIGERO));
        prueba.runAfterDelay(75, () -> {
            prueba.assertTrue(perdida(lejos) > 0, "corta a quien está fuera del alcance");
            if (cargado) prueba.getLevel().setChunkForced(suyo.x, suyo.z, false);
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora2", timeoutTicks = 200)
    public static void giroDaDosVueltas(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, 1.5, Mejora.GIRO);
        Olvidado o = olvidado(prueba, 2.5, 3.5);
        float[] primera = {0};
        encarar(j, o);
        hacer(j, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> hacer(j, Tipo.CARGA_FIN));
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 13, () -> {
            primera[0] = perdida(o);
            prueba.assertTrue(primera[0] > 0 && o.accion() != Accion.LANZADO, "la primera vuelta hiere sin lanzarlo");
        });
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 26, () -> {
            prueba.assertTrue(perdida(o) > primera[0], "la segunda también hiere");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora3", timeoutTicks = 200)
    public static void raicesSujetanALosCercanos(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, 0.5, Mejora.RAICES);
        Olvidado o = olvidado(prueba, 2.5, 3.8), cerca = olvidado(prueba, 4.3, 4.2);
        o.setNoAi(false);
        cerca.setNoAi(false);
        encarar(j, o);
        hacer(j, Tipo.ESPECIAL);
        prueba.runAfterDelay(18, () -> {
            prueba.assertTrue(o.accion() == Accion.ENRAIZADO && cerca.accion() == Accion.ENRAIZADO, "sujeta a los dos: " + o.accion() + ", " + cerca.accion());
            hacer(j, Tipo.ESPECIAL);
        });
        prueba.runAfterDelay(22, () -> {
            prueba.assertFalse(cerca.accion() == Accion.ENRAIZADO, "y los suelta al volver");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora4", timeoutTicks = 60)
    public static void cosechaCura(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, 1.5, Mejora.COSECHA);
        Olvidado o = olvidado(prueba, 2.5, 3.3);
        o.setHealth(1);
        j.setHealth(10);
        encarar(j, o);
        hacer(j, Tipo.LIGERO);
        prueba.runAfterDelay(10, () -> {
            prueba.assertFalse(o.isAlive(), "lo derrota");
            prueba.assertValueEqual(j.getHealth(), 12F, "un corazón");
            fin(prueba, j);
        });
    }

    // --- Badajo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "mejora5", timeoutTicks = 100)
    public static void replicaLlegaMasLejos(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, -3, Mejora.REPLICA);
        abrir(prueba);
        Olvidado lejos = olvidado(prueba, 2.5, 4);
        j.setYRot(0);
        hacer(j, Tipo.PESADO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.ONDA, "golpe pesado");
        prueba.runAfterDelay(14, () -> prueba.assertValueEqual(perdida(lejos), 0F, "la primera onda no llega"));
        prueba.runAfterDelay(24, () -> {
            prueba.assertTrue(perdida(lejos) > 0, "la réplica sí");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora6", timeoutTicks = 100)
    public static void arieteDerribaALosQueGolpea(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, 0, Mejora.ARROLLAR);
        Olvidado bola = olvidado(prueba, 2.5, 1.6), detras = olvidado(prueba, 2.5, 3.8);
        bola.setNoAi(false);
        detras.setNoAi(false);
        boolean[] derribado = {false};
        bola.reaccionar(Movimiento.Reaccion.BATEAR, j);
        prueba.onEachTick(() -> derribado[0] |= detras.accion() == Accion.DERRIBADO);
        prueba.runAfterDelay(20, () -> {
            prueba.assertTrue(derribado[0] && perdida(detras) > 0, "lo derriba y lo hiere");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora7", timeoutTicks = 100)
    public static void granCampanadaLlegaADiezBloques(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, -4.5, Mejora.ECO);
        Olvidado o = olvidado(prueba, 2.5, 4);
        boolean[] aturdido = {false};
        o.setNoAi(false);
        hacer(j, Tipo.ESPECIAL);
        prueba.onEachTick(() -> aturdido[0] |= o.accion() == Accion.TAMBALEO);
        prueba.runAfterDelay(20, () -> {
            prueba.assertTrue(o.frenadoPorCampana() && aturdido[0], "lo frena y lo aturde un momento");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora8", timeoutTicks = 100)
    public static void templeDeHierroReduceElDano(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 1, 2, Mejora.HIERRO), sin = con(prueba, Hermano.CAMPANERO, 4, 2);
        Olvidado o = olvidado(prueba, 2.5, 4.5);
        prueba.runAfterDelay(LISTO, () -> {
            hacer(j, Tipo.PESADO);
            hacer(sin, Tipo.PESADO);
        });
        prueba.runAfterDelay(LISTO + 4, () -> {
            for (ServerPlayer x : List.of(j, sin)) {
                x.invulnerableTime = 0;
                x.setHealth(20);
                x.hurt(o.damageSources().mobAttack(o), 10);
            }
            float a = 20 - j.getHealth(), b = 20 - sin.getHealth();
            prueba.assertTrue(b > 0 && Math.abs(a / b - 0.6F) < 0.02F, "daño recibido: " + a + " frente a " + b);
            fin(prueba, j, sin);
        });
    }

    // --- Farol -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "mejora9", timeoutTicks = 100)
    public static void enjambreLanzaTres(GameTestHelper prueba) { finalDeCombo(prueba, Hermano.SEPULTURERO, Mejora.ENJAMBRE); }

    @GameTest(template = "vacio", batch = "mejora10", timeoutTicks = 100)
    public static void andanadaDisparaTres(GameTestHelper prueba) { finalDeCombo(prueba, Hermano.CAMPANERO, Mejora.ANDANADA); }

    private static void finalDeCombo(GameTestHelper prueba, Hermano h, Mejora m) {
        ServerPlayer j = con(prueba, h, 2.5, 1, m);
        int[] maximo = {0};
        j.setYRot(0);
        for (int i = 0; i < 3; i++) prueba.runAfterDelay(1 + i * 9L, () -> hacer(j, Tipo.LIGERO));
        Movimiento ultimo = h == Hermano.SEPULTURERO ? Movimiento.FAROL3 : Movimiento.ARCO3;
        prueba.onEachTick(() -> {
            if (Combate.movimiento(j) == ultimo) maximo[0] = Math.max(maximo[0], disparos(j));
        });
        prueba.runAfterDelay(50, () -> {
            prueba.assertTrue(maximo[0] >= 3, "a la vez en el aire: " + maximo[0]);
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora11", timeoutTicks = 300)
    public static void laMarcaSaltaYDuraMas(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, 0.5, Mejora.CONTAGIO);
        Olvidado o = olvidado(prueba, 1.5, 3.5), otro = olvidado(prueba, 3.5, 3.5);
        o.marcar(j);
        rematar(j, o);
        prueba.assertTrue(otro.marcado(), "salta al más cercano");
        prueba.runAfterDelay(EnemigoAbismo.TICKS_MARCA + 20, () -> {
            prueba.assertTrue(otro.marcado(), "y dura más");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora12", timeoutTicks = 300)
    public static void elAnilloVorazCuraYDuraMas(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.SEPULTURERO, 2.5, 1.5, Mejora.VORAZ);
        Olvidado o = olvidado(prueba, 2.5, 3.8);
        encarar(j, o);
        j.setHealth(10);
        hacer(j, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> hacer(j, Tipo.CARGA_FIN));
        prueba.runAfterDelay(40 + Disparos.TICKS_ANILLO, () -> {
            prueba.assertTrue(Disparos.conAnillo(j), "sigue encendido");
            prueba.assertTrue(j.getHealth() > 10, "ha curado");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora13", timeoutTicks = 100)
    public static void elAmparoProtegeALosDos(GameTestHelper prueba) {
        ServerPlayer el = con(prueba, Hermano.SEPULTURERO, 1.5, 2.5, Mejora.AMPARO), otro = con(prueba, Hermano.CAMPANERO, 3.5, 2.5);
        Olvidado o = olvidado(prueba, 2.5, 4.5);
        prueba.runAfterDelay(LISTO - 20, () -> hacer(el, Tipo.ESPECIAL));
        prueba.runAfterDelay(LISTO, () -> {
            for (ServerPlayer x : List.of(el, otro)) {
                x.invulnerableTime = 0;
                x.setHealth(20);
                x.hurt(o.damageSources().mobAttack(o), 10);
                prueba.assertTrue(Math.abs(20 - x.getHealth() - 7) < 0.1F, "daño recibido: " + (20 - x.getHealth()));
            }
            fin(prueba, el, otro);
        });
    }

    // --- Arco ------------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "mejora14", timeoutTicks = 100)
    public static void elRescoldoSigueQuemando(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, 0.5, Mejora.RESCOLDO);
        Olvidado o = olvidado(prueba, 2.5, 3.5);
        float[] explosion = {0};
        Disparos.explotar(j, Movimiento.ARCO_PESADO, o.position().add(0, 0.5, 0), null);
        explosion[0] = perdida(o);
        prueba.runAfterDelay(30, () -> {
            prueba.assertTrue(explosion[0] > 0 && perdida(o) > explosion[0], "arde tras la explosión");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora15", timeoutTicks = 100)
    public static void laHileraAumentaElDano(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, 0, Mejora.HILERA);
        Olvidado a = olvidado(prueba, 2.5, 3), b = olvidado(prueba, 2.5, 4.5);
        j.setYRot(0);
        hacer(j, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> hacer(j, Tipo.CARGA_FIN));
        prueba.runAfterDelay(35, () -> {
            prueba.assertTrue(perdida(a) > 0 && Math.abs(perdida(b) / perdida(a) - 1.25F) < 0.03F, "daños: " + perdida(a) + " y " + perdida(b));
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "mejora16", timeoutTicks = 200)
    public static void laTormentaDuraMasYFrena(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Hermano.CAMPANERO, 2.5, 0, Mejora.TORMENTA);
        Olvidado o = olvidado(prueba, 2.5, 4);
        float[] antes = {0};
        encarar(j, o);
        hacer(j, Tipo.ESPECIAL);
        prueba.runAfterDelay(16 + Disparos.TICKS_LLUVIA, () -> {
            prueba.assertTrue(o.frenadoPorCampana(), "frena");
            antes[0] = perdida(o);
            o.setHealth(o.getMaxHealth());
        });
        prueba.runAfterDelay(20 + Disparos.TICKS_TORMENTA, () -> {
            prueba.assertTrue(antes[0] > 0 && perdida(o) > 0, "sigue cayendo");
            fin(prueba, j);
        });
    }
}
