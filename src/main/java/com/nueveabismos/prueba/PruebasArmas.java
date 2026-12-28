package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.encarar;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.hacer;
import static com.nueveabismos.prueba.PruebasFase2.ir;
import static com.nueveabismos.prueba.PruebasFase2.vencer;

import com.mojang.serialization.JsonOps;
import com.google.gson.JsonPrimitive;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Disparos;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.NivelDos;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Farol, Arco, cambio de arma, ataques combinados y segundo nivel. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasArmas {
    private static final int LISTO = 65;

    private PruebasArmas() {}

    /** Jugador con sus dos armas y la segunda en la mano. */
    private static ServerPlayer conSegunda(GameTestHelper prueba, Hermano h, double x, double z) {
        ServerPlayer j = PruebasFase2.jugador(prueba, h, x, z);
        j.setData(Registros.SEGUNDA, true);
        Partida.equipar(j);
        hacer(j, Tipo.ARMA2);
        return j;
    }

    private static Olvidado olvidado(GameTestHelper prueba, double x, double z) {
        return prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(x, 2, z));
    }

    private static float perdida(EnemigoAbismo e) { return e.getMaxHealth() - e.getHealth(); }

    // --- Cambio de arma --------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "cambio", timeoutTicks = 100)
    public static void cadaHermanoCambiaEntreSusDosArmas(GameTestHelper prueba) {
        ServerPlayer j = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 2.5, 1.5);
        hacer(j, Tipo.ARMA2);
        prueba.assertValueEqual(Arma.de(j), Arma.BADAJO, "sin conseguirla no hay segunda arma");
        j.setData(Registros.SEGUNDA, true);
        Partida.equipar(j);
        hacer(j, Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.BADAJO1, "empieza el combo");
        hacer(j, Tipo.ARMA2);
        prueba.assertValueEqual(Arma.de(j), Arma.ARCO, "cambia en mitad del combo");
        prueba.assertTrue(Combate.armado(j), "y responde");
        hacer(j, Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.ARCO1, "ataca con la nueva");
        Partida.equipar(j);
        prueba.assertValueEqual(Arma.de(j), Arma.ARCO, "el equipo respeta la elegida");
        prueba.runAfterDelay(20, () -> {
            hacer(j, Tipo.ARMA1);
            prueba.assertValueEqual(Arma.de(j), Arma.BADAJO, "y vuelve");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "cambio")
    public static void lasPartidasAntiguasConservanAlCampanero(GameTestHelper prueba) {
        Hermano h = Hermano.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive("CAMPANERA")).getOrThrow();
        prueba.assertValueEqual(h, Hermano.CAMPANERO, "nombre de la 0.5.0");
        prueba.succeed();
    }

    // --- Farol -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "farol1", timeoutTicks = 300)
    public static void lasAnimasPersiguenYMarcan(GameTestHelper prueba) {
        ServerPlayer j = conSegunda(prueba, Hermano.SEPULTURERO, 2.5, 0.5);
        Olvidado o = olvidado(prueba, 4.5, 4.5);
        // apunta al frente, no al enemigo: el ánima corrige sola
        j.setYRot(0);
        hacer(j, Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.FAROL1, "ligero del Farol");
        prueba.runAfterDelay(30, () -> {
            prueba.assertTrue(perdida(o) > 0 && o.marcado(), "hiere y marca");
        });
        prueba.runAfterDelay(30 + EnemigoAbismo.TICKS_MARCA, () -> {
            prueba.assertFalse(o.marcado(), "la marca se pasa");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "farol2", timeoutTicks = 400)
    public static void elFarolEnElSueloCuraALosDos(GameTestHelper prueba) {
        ServerPlayer el = conSegunda(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 3.5, 2.5);
        el.setHealth(4);
        otro.setHealth(4);
        hacer(el, Tipo.ESPECIAL);
        prueba.runAfterDelay(20, () -> {
            prueba.assertTrue(Combate.sinArma(el), "queda en el suelo");
            hacer(el, Tipo.LIGERO);
            prueba.assertValueEqual(Combate.movimiento(el), Movimiento.PUNO1, "mientras, pelea con los puños");
        });
        prueba.runAfterDelay(FarolPuesto.DURACION + 20, () -> {
            prueba.assertValueEqual(el.getHealth(), 14F, "cinco corazones");
            prueba.assertValueEqual(otro.getHealth(), 14F, "también a su hermano");
            prueba.assertFalse(Combate.sinArma(el), "vuelve a la mano");
        });
        prueba.runAfterDelay(FarolPuesto.DURACION + 35, () -> {
            hacer(el, Tipo.ESPECIAL);
            prueba.assertFalse(Combate.movimiento(el) == Movimiento.FAROL_DEJAR, "y hay que esperar para repetirlo");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "farol3", timeoutTicks = 200)
    public static void elAnilloHiereYSeApaga(GameTestHelper prueba) {
        ServerPlayer j = conSegunda(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Olvidado o = olvidado(prueba, 2.5, 3.8);
        encarar(j, o);
        hacer(j, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> hacer(j, Tipo.CARGA_FIN));
        prueba.runAfterDelay(50, () -> prueba.assertTrue(Disparos.conAnillo(j) && perdida(o) > 0 && o.marcado(), "gira, hiere y marca"));
        prueba.runAfterDelay(40 + Disparos.TICKS_ANILLO, () -> {
            prueba.assertFalse(Disparos.conAnillo(j), "se apaga");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "farol4", timeoutTicks = 100)
    public static void deCercaAparta(GameTestHelper prueba) {
        ServerPlayer j = conSegunda(prueba, Hermano.SEPULTURERO, 2.5, 1.5);
        Olvidado o = olvidado(prueba, 2.5, 2.8);
        encarar(j, o);
        double antes = o.distanceTo(j);
        hacer(j, Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.FAROL_CERCA, "golpe de cerca");
        prueba.runAfterDelay(12, () -> {
            prueba.assertTrue(o.distanceTo(j) > antes + 0.5, "lo aparta");
            fin(prueba, j);
        });
    }

    // --- Arco ------------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "arco1", timeoutTicks = 100)
    public static void laFlechaCargadaAtraviesaLaFila(GameTestHelper prueba) {
        ServerPlayer j = conSegunda(prueba, Hermano.CAMPANERO, 2.5, 0);
        Olvidado a = olvidado(prueba, 2.5, 3), b = olvidado(prueba, 2.5, 4.5);
        j.setYRot(0);
        hacer(j, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> {
            hacer(j, Tipo.CARGA_FIN);
            prueba.assertValueEqual(Combate.movimiento(j), Movimiento.ARCO_CARGADO, "cargado");
        });
        prueba.runAfterDelay(35, () -> {
            prueba.assertTrue(perdida(a) > 0 && perdida(b) > 0, "alcanza a los dos");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "arco2", timeoutTicks = 200)
    public static void laLluviaCaeSobreUnaZonaYTieneEspera(GameTestHelper prueba) {
        ServerPlayer j = conSegunda(prueba, Hermano.CAMPANERO, 2.5, 0);
        Olvidado o = olvidado(prueba, 2.5, 4);
        encarar(j, o);
        hacer(j, Tipo.ESPECIAL);
        float[] pronto = {0};
        prueba.runAfterDelay(30, () -> pronto[0] = perdida(o));
        prueba.runAfterDelay(80, () -> {
            prueba.assertTrue(pronto[0] > 0 && perdida(o) > pronto[0], "sigue cayendo");
            hacer(j, Tipo.ESPECIAL);
            prueba.assertFalse(Combate.movimiento(j) == Movimiento.LLUVIA, "no se repite sin esperar");
            fin(prueba, j);
        });
    }

    // --- Combinaciones ---------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "combo1", timeoutTicks = 200)
    public static void laMarcaHaceEstallarLaFlecha(GameTestHelper prueba) {
        ServerPlayer el = conSegunda(prueba, Hermano.SEPULTURERO, 0.5, 0.5), otro = conSegunda(prueba, Hermano.CAMPANERO, 2.5, 0);
        Olvidado marcado = olvidado(prueba, 2.5, 3.5), cerca = olvidado(prueba, 4.3, 4.3);
        marcado.marcar(el);
        otro.setYRot(0);
        hacer(otro, Tipo.PESADO);
        prueba.runAfterDelay(20, () -> {
            prueba.assertFalse(marcado.marcado(), "la marca se gasta");
            // los jugadores simulados no reciben los atributos del arma: los dos golpes parten de la misma base
            float razon = perdida(marcado) / perdida(cerca);
            prueba.assertTrue(Math.abs(razon - Disparos.EXTRA_MARCA) < 0.05F, "un 60 % más en el marcado y daño entero alrededor: " + razon);
            prueba.assertTrue(Combate.furia(el) > 5, "Furia también para quien marcó");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "combo2", timeoutTicks = 200)
    public static void elBadajoBateaALosLanzados(GameTestHelper prueba) {
        ServerPlayer el = PruebasFase2.jugador(prueba, Hermano.SEPULTURERO, 1.5, 0.5), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 2.5, 0.5);
        Olvidado bala = olvidado(prueba, 2.5, 1.7), a = olvidado(prueba, 2.1, 3.4), b = olvidado(prueba, 2.9, 4.4);
        bala.setNoAi(false);
        otro.setYRot(0);
        bala.reaccionar(Movimiento.Reaccion.LANZAR, otro);
        prueba.assertFalse(bala.sePuedeBatear(otro), "a quien lanza uno mismo no");
        bala.iniciar(Accion.NINGUNA);
        bala.reaccionar(Movimiento.Reaccion.LANZAR, el);
        prueba.assertTrue(bala.sePuedeBatear(otro), "a quien lanza su hermano, sí");
        // quieto en el aire para que el golpe no dependa de la trayectoria
        bala.setDeltaMovement(Vec3.ZERO);
        hacer(otro, Tipo.LIGERO);
        prueba.runAfterDelay(25, () -> {
            prueba.assertTrue(perdida(a) >= 14 && perdida(b) >= 14, "arrolla a los demás: " + perdida(a) + ", " + perdida(b));
            prueba.assertTrue(Combate.furia(el) > 5 && Combate.furia(otro) > 5, "Furia para los dos");
            fin(prueba, el, otro);
        });
    }

    /** El golpe cargado y el pesado que cierra el combo de tres lanzan de verdad, aunque agoten el aguante. */
    @GameTest(template = "vacio", batch = "combo5", timeoutTicks = 200)
    public static void losGolpesQueLanzanDejanVolarAlEnemigo(GameTestHelper prueba) {
        ServerPlayer el = PruebasFase2.jugador(prueba, Hermano.SEPULTURERO, 2.5, 0.8), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 0.5, 0.5);
        Olvidado o = olvidado(prueba, 2.5, 2.6);
        o.setNoAi(false);
        encarar(el, o);
        o.perderAguante(24, false);
        hacer(el, Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> hacer(el, Tipo.CARGA_FIN));
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2 + Movimiento.CARGADO.golpe + 2, () -> {
            prueba.assertValueEqual(o.accion(), Accion.LANZADO, "sale por el aire");
            prueba.assertTrue(o.sePuedeBatear(otro), "y su hermano puede batearlo");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "combo3", timeoutTicks = 200)
    public static void elRemateDobleQuitaMasVida(GameTestHelper prueba) {
        ServerPlayer el = PruebasFase2.jugador(prueba, Hermano.SEPULTURERO, 1, 2), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 4, 2);
        Lapidario l = prueba.spawnWithNoFreeWill(Registros.LAPIDARIO.get(), new Vec3(2.5, 2, 4));
        l.setNoAi(false);
        l.iniciar(Accion.ATURDIDO);
        encarar(el, l);
        encarar(otro, l);
        el.setHealth(10);
        otro.setHealth(10);
        hacer(el, Tipo.REMATAR);
        prueba.assertValueEqual(l.accion(), Accion.REMATADO, "empieza uno");
        prueba.runAfterDelay(9, () -> {
            hacer(otro, Tipo.REMATAR);
            prueba.assertValueEqual(Combate.movimiento(otro), Movimiento.REMATE, "se suma el otro");
        });
        prueba.runAfterDelay(24, () -> {
            prueba.assertTrue(perdida(l) > l.danoRemate() * 1.5F, "más daño que el normal: " + perdida(l));
            prueba.assertTrue(el.getHealth() == 16 && otro.getHealth() == 16, "cura a los dos");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "combo4", timeoutTicks = 200)
    public static void siElOtroLlegaTardeSaleElRemateNormal(GameTestHelper prueba) {
        ServerPlayer el = PruebasFase2.jugador(prueba, Hermano.SEPULTURERO, 1, 2), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 4, 2);
        Lapidario l = prueba.spawnWithNoFreeWill(Registros.LAPIDARIO.get(), new Vec3(2.5, 2, 4));
        l.setNoAi(false);
        l.iniciar(Accion.ATURDIDO);
        encarar(el, l);
        encarar(otro, l);
        hacer(el, Tipo.REMATAR);
        prueba.runAfterDelay(Combate.VENTANA_REMATE_DOBLE + 2, () -> {
            hacer(otro, Tipo.REMATAR);
            prueba.assertValueEqual(Combate.movimiento(otro), Movimiento.NINGUNO, "ya no puede sumarse");
        });
        prueba.runAfterDelay(26, () -> {
            prueba.assertTrue(Math.abs(perdida(l) - l.danoRemate()) < 1, "remate normal: " + perdida(l));
            fin(prueba, el, otro);
        });
    }

    // --- Segundo nivel ---------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "nivel2", timeoutTicks = 100)
    public static void elSegundoNivelSeRecorreDePrincipioAFin(GameTestHelper prueba) {
        ServerPlayer el = PruebasFase2.jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = PruebasFase2.jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 3000, 100, prueba.absolutePos(BlockPos.ZERO).getZ());
        NivelDos n = new NivelDos(prueba.getLevel(), o, new Progreso(), () -> List.of(el, otro));
        n.construir();
        ir(el, o, 0.5, 4);
        ir(otro, o, 1.5, 4);
        n.tick();
        prueba.assertFalse(n.abierto(NivelDos.Paso.SALA), "cerrado hasta tener las armas");
        ir(otro, o, 5.5, 10.5);
        n.tick();
        prueba.assertFalse(otro.getData(Registros.SEGUNDA), "el Farol no es para el Campanero");
        ir(el, o, 5.5, 10.5);
        ir(otro, o, -4.5, 10.5);
        n.tick();
        prueba.assertTrue(el.getData(Registros.SEGUNDA) && otro.getData(Registros.SEGUNDA) && n.abierto(NivelDos.Paso.SALA), "cada uno con la suya");
        ir(el, o, 0, 25);
        ir(otro, o, 1, 25);
        n.tick();
        prueba.assertValueEqual(vencer(n), 7, "enemigos de la sala");
        prueba.assertValueEqual(n.zona(), NivelDos.SENDERO, "sala superada");

        prueba.assertTrue(n.hayZarzas(), "zarzas en el sendero");
        ir(el, o, 0.5, 56);
        n.tick();
        prueba.assertFalse(n.plataformaVisible(0), "con la Segadora no se ve nada");
        hacer(el, Tipo.ARMA2);
        n.tick();
        prueba.assertTrue(n.plataformaVisible(0) && !n.plataformaVisible(6), "el Farol revela lo cercano");
        ir(el, o, 0.5, 48);
        for (int i = 0; i < 30; i++) n.tick();
        prueba.assertFalse(n.plataformaVisible(0), "y al alejarse se oculta");
        n.flecha(new BlockPos(0, 1, 69));
        prueba.assertFalse(n.hayZarzas(), "la flecha quema las zarzas");
        ir(el, o, 0, 87);
        ir(otro, o, 1, 87);
        n.tick();
        prueba.assertValueEqual(n.zona(), NivelDos.BRASEROS, "sendero cruzado");

        for (int i = 0; i < 2; i++) n.flecha(NivelDos.PEBETEROS[i]);
        for (int i = 0; i <= NivelDos.TICKS_BRASERO; i++) n.tick();
        prueba.assertFalse(n.encendido(0), "se apagan solos");
        BlockPos brasero = o.offset(NivelDos.PEBETEROS[2]);
        prueba.assertTrue(prueba.getLevel().getBlockState(brasero).isAir(), "sin luz no se ve");
        ir(el, o, -8, 104);
        n.tick();
        prueba.assertTrue(prueba.getLevel().getBlockState(brasero).is(Registros.BRASERO.get()), "con el Farol, sí");
        for (BlockPos p : NivelDos.PEBETEROS) n.flecha(p);
        n.tick();
        prueba.assertTrue(n.zona() == NivelDos.FINAL && n.abierto(NivelDos.Paso.PUERTA), "los tres a la vez abren la puerta");

        ir(el, o, 0, 122);
        ir(otro, o, 2, 122);
        n.tick();
        prueba.assertValueEqual(vencer(n), 8, "enemigos del final");
        prueba.assertValueEqual(n.zona(), NivelDos.SUPERADO, "nivel superado");
        fin(prueba, el, otro);
    }

    /** Con el Farol en el borde de cada plataforma, la siguiente ya se ve y queda a un salto normal. */
    @GameTest(template = "vacio", batch = "nivel2")
    public static void elSenderoSePuedeCruzar(GameTestHelper prueba) {
        BlockPos antes = new BlockPos(0, 0, 56);
        for (BlockPos p : NivelDos.PLATAFORMAS) {
            int hueco = p.getZ() - antes.getZ() - (antes.getZ() == 56 ? 1 : 2) - 1, lado = Math.max(0, Math.abs(p.getX() - antes.getX()) - 2 - 1);
            prueba.assertTrue(hueco <= 1 && (antes.getZ() == 56 || lado <= 1), "salto corto hasta " + p);
            prueba.assertTrue(antes.getZ() == 56 || Math.sqrt(antes.distSqr(p)) + 1.5 < NivelDos.LUZ + 1, "visible desde la anterior " + p);
            antes = p;
        }
        prueba.assertTrue(84 - antes.getZ() - 2 <= 1, "y se llega al otro lado");
        prueba.succeed();
    }
}
