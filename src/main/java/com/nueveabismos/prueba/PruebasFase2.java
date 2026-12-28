package com.nueveabismos.prueba;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Balanceo;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Hermanos, Badajo, caídas, balanceo y primer nivel. Cada grupo va en su lote porque comparten la lista de jugadores. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasFase2 {
    private static final int LISTO = 65;

    private PruebasFase2() {}

    static ServerPlayer jugador(GameTestHelper prueba, Hermano h, double x, double z) {
        ServerPlayer j = prueba.makeMockServerPlayerInLevel();
        // el jugador simulado comparte identidad con los demás: aquí hace falta que sean distintos
        j.setUUID(java.util.UUID.randomUUID());
        j.getAbilities().invulnerable = false;
        j.setData(Registros.HERMANO, h);
        Partida.equipar(j);
        Vec3 p = prueba.absoluteVec(new Vec3(x, 2, z));
        j.moveTo(p.x, p.y, p.z, 0, 0);
        return j;
    }

    static void hacer(ServerPlayer j, Tipo tipo) { Combate.recibir(j, new Paquetes.Accion(tipo, 0, j.getYRot())); }

    static void encarar(ServerPlayer j, EnemigoAbismo e) {
        j.setYRot((float) Math.toDegrees(Math.atan2(e.getZ() - j.getZ(), e.getX() - j.getX())) - 90);
    }

    static void fin(GameTestHelper prueba, ServerPlayer... jugadores) {
        for (ServerPlayer j : jugadores) prueba.getLevel().getServer().getPlayerList().remove(j);
        prueba.succeed();
    }

    // --- Hermanos --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "hermanos")
    public static void cadaHermanoTieneSuArmaYSoloEsa(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.NINGUNO, 1.5, 1.5), otro = jugador(prueba, Hermano.NINGUNO, 3.5, 1.5);
        prueba.assertTrue(Partida.elegir(el, Hermano.SEPULTURERO), "el primero elige");
        prueba.assertFalse(Partida.elegir(otro, Hermano.SEPULTURERO), "no se puede repetir hermano");
        prueba.assertTrue(Partida.elegir(otro, Hermano.CAMPANERO), "queda el otro");
        prueba.assertFalse(Partida.elegir(el, Hermano.CAMPANERO), "la elección no se cambia");
        prueba.assertTrue(el.getMainHandItem().is(Registros.SEGADORA.get()), "el Sepulturero recibe la Segadora");
        prueba.assertTrue(otro.getMainHandItem().is(Registros.BADAJO.get()), "el Campanero recibe el Badajo");
        prueba.assertTrue(Combate.armado(otro), "su arma responde");
        otro.setItemInHand(InteractionHand.MAIN_HAND, Registros.SEGADORA.get().getDefaultInstance());
        prueba.assertFalse(Combate.armado(otro), "la del otro no");
        otro.getInventory().setItem(5, Items.DIRT.getDefaultInstance());
        Partida.equipar(otro);
        prueba.assertTrue(otro.getInventory().getItem(5).isEmpty() && Combate.armado(otro), "el inventario se reduce al arma");
        fin(prueba, el, otro);
    }

    // --- Badajo ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "badajo", timeoutTicks = 200)
    public static void comboDelBadajoTerminaEnBatazo(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.CAMPANERO, 2.5, 1.5);
        Olvidado o = prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 3.5));
        encarar(j, o);
        hacer(j, Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.BADAJO1, "primer golpe");
        hacer(j, Tipo.LIGERO);
        prueba.runAfterDelay(11, () -> {
            prueba.assertValueEqual(Combate.movimiento(j), Movimiento.BADAJO2, "segundo golpe");
            prueba.assertTrue(o.getHealth() < o.getMaxHealth(), "hiere");
            hacer(j, Tipo.PESADO);
        });
        prueba.runAfterDelay(22, () -> {
            prueba.assertValueEqual(Combate.movimiento(j), Movimiento.BATAZO, "pesado tras el segundo");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "badajo", timeoutTicks = 200)
    public static void laOndaRompeLaGuardiaDelLapidario(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.CAMPANERO, 2.5, 0.8);
        Lapidario l = prueba.spawnWithNoFreeWill(Registros.LAPIDARIO.get(), new Vec3(2.5, 2, 4));
        encarar(j, l);
        l.setYRot(j.getYRot() + 180);
        l.setAggressive(true);
        prueba.assertTrue(l.enGuardia(), "empieza cubierto");
        hacer(j, Tipo.PESADO);
        prueba.assertValueEqual(Combate.movimiento(j), Movimiento.ONDA, "pesado del Badajo");
        prueba.runAfterDelay(14, () -> {
            prueba.assertFalse(l.enGuardia(), "la onda abre la guardia");
            // el jugador simulado no recibe los atributos del arma: su daño base es 1
            float esperado = Movimiento.ONDA.dano * (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE);
            prueba.assertTrue(l.getMaxHealth() - l.getHealth() > esperado * 0.9F, "y el golpe entra entero");
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "badajo", timeoutTicks = 200)
    public static void laCampanadaFrenaYTieneEspera(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.CAMPANERO, 2.5, 1.5);
        Olvidado o = prueba.spawn(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 4));
        o.setTarget(null);
        hacer(j, Tipo.ESPECIAL);
        prueba.runAfterDelay(12, () -> prueba.assertTrue(o.frenadoPorCampana(), "el enemigo queda frenado"));
        prueba.runAfterDelay(30, () -> {
            hacer(j, Tipo.ESPECIAL);
            prueba.assertFalse(Combate.movimiento(j) == Movimiento.CAMPANADA, "no se repite sin esperar");
        });
        prueba.runAfterDelay(110, () -> {
            prueba.assertFalse(o.frenadoPorCampana(), "el freno se pasa");
            fin(prueba, j);
        });
    }

    // --- Caídas ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "caidas", timeoutTicks = 300)
    public static void unHermanoLevantaAlOtro(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> {
            el.hurt(el.damageSources().generic(), 100);
            prueba.assertTrue(el.isAlive() && Caidos.caido(el), "cae en vez de morir");
            hacer(el, Tipo.LIGERO);
            prueba.assertValueEqual(Combate.movimiento(el), Movimiento.NINGUNO, "caído no pelea");
            el.invulnerableTime = 0;
            el.hurt(el.damageSources().generic(), 100);
            prueba.assertTrue(el.isAlive(), "ni recibe más daño");
            hacer(otro, Tipo.LEVANTAR_INICIO);
            prueba.assertValueEqual(Combate.movimiento(otro), Movimiento.LEVANTAR, "su hermano lo ayuda");
        });
        prueba.runAfterDelay(LISTO + 30, () -> {
            otro.invulnerableTime = 0;
            otro.hurt(otro.damageSources().generic(), 1);
            prueba.assertValueEqual(Combate.movimiento(otro), Movimiento.NINGUNO, "un golpe lo interrumpe");
            hacer(otro, Tipo.LEVANTAR_INICIO);
        });
        prueba.runAfterDelay(LISTO + 60, () -> prueba.assertTrue(Caidos.caido(el), "hay que empezar de nuevo"));
        prueba.runAfterDelay(LISTO + 30 + Caidos.LEVANTAR + 3, () -> {
            prueba.assertFalse(Caidos.caido(el), "de pie");
            prueba.assertValueEqual(el.getHealth(), el.getMaxHealth() * 0.4F, "con parte de la vida");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "caidas2", timeoutTicks = 300)
    public static void siCaenLosDosVuelvenAlPunto(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> {
            el.hurt(el.damageSources().generic(), 100);
            otro.hurt(otro.damageSources().generic(), 100);
            prueba.assertTrue(Caidos.caido(el) && Caidos.caido(otro), "caen los dos");
        });
        prueba.runAfterDelay(LISTO + Caidos.SIN_AYUDA + 5, () -> {
            prueba.assertFalse(Caidos.caido(el) || Caidos.caido(otro), "vuelven en pie");
            prueba.assertValueEqual(otro.getHealth(), otro.getMaxHealth(), "y curados");
            fin(prueba, el, otro);
        });
    }

    @GameTest(template = "vacio", batch = "caidas3", timeoutTicks = 600)
    public static void sinAyudaSeAcabaElTiempo(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> el.hurt(el.damageSources().generic(), 100));
        prueba.runAfterDelay(LISTO + Dificultad.DESCENSO.rescate - 20, () -> prueba.assertTrue(Caidos.caido(el), "sigue esperando"));
        prueba.runAfterDelay(LISTO + Dificultad.DESCENSO.rescate + 5, () -> {
            prueba.assertFalse(Caidos.caido(el), "se agotó el tiempo");
            fin(prueba, el, otro);
        });
    }

    // --- Balanceo --------------------------------------------------------------------------

    /** Recorre el abismo con la misma física que usa el cliente: dos raíces y un salto final. */
    @GameTest(template = "vacio", batch = "balanceo")
    public static void lasDosRaicesBastanParaCruzarElAbismo(GameTestHelper prueba) {
        Vec3 pies = new Vec3(-5.5, 1, 55.5), v = null;
        Vec3 adelante = new Vec3(0, 0, 1);
        int ticks = 0;
        for (BlockPos raiz : Nivel.RAICES) {
            Vec3 ancla = raiz.getCenter(), mano = pies.add(0, Balanceo.MANO, 0);
            prueba.assertTrue(mano.distanceTo(ancla) < Combate.ALCANCE_RAIZ, "raíz al alcance desde z=" + pies.z + ": " + mano.distanceTo(ancla));
            double largo = Balanceo.largo(mano, ancla);
            if (v == null) v = Balanceo.impulsoInicial(mano, ancla);
            // se suelta o cambia de raíz cuando ya sube por el otro lado
            for (int t = 0; t < 120; t++, ticks++) {
                v = Balanceo.paso(mano, v, ancla, largo, adelante);
                mano = mano.add(v);
                if (mano.z > ancla.z + 1.5 && (v.y < 0.03 || mano.z > ancla.z + 4)) break;
            }
            pies = mano.add(0, -Balanceo.MANO, 0);
            prueba.assertTrue(pies.z > ancla.z + 1, "pasa de la raíz, z=" + pies.z);
        }
        v = Balanceo.alSoltar(v);
        while (pies.z < 76 && pies.y > -8) {
            pies = pies.add(v);
            v = new Vec3(v.x * 0.91, (v.y - 0.08) * 0.98, v.z * 0.91 + 0.02);
            ticks++;
        }
        prueba.assertTrue(pies.z >= 76 && pies.y >= 1, "debe llegar al otro lado: " + pies);
        prueba.assertTrue(ticks < 200, "sin eternizarse: " + ticks);
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "balanceo", timeoutTicks = 60)
    public static void soloLaSegadoraSeEngancha(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        BlockPos raiz = prueba.absolutePos(new BlockPos(2, 4, 4)), nada = prueba.absolutePos(new BlockPos(2, 3, 2));
        prueba.getLevel().setBlockAndUpdate(raiz, Registros.RAIZ.get().defaultBlockState());
        Combate.enganchar(otro, raiz);
        Combate.enganchar(el, nada);
        prueba.assertTrue(Combate.movimiento(otro) == Movimiento.NINGUNO && Combate.movimiento(el) == Movimiento.NINGUNO, "sin raíz o sin Segadora, no");
        Combate.enganchar(el, raiz);
        prueba.assertValueEqual(Combate.movimiento(el), Movimiento.BALANCEO, "enganchado");
        hacer(el, Tipo.SOLTAR);
        prueba.assertValueEqual(Combate.movimiento(el), Movimiento.NINGUNO, "suelto");
        fin(prueba, el, otro);
    }

    // --- Nivel -----------------------------------------------------------------------------

    /** Recorre el nivel entero con los dos hermanos, moviéndolos a mano y derrotando cada oleada. */
    @GameTest(template = "vacio", batch = "nivel", timeoutTicks = 100)
    public static void elNivelSeRecorreDePrincipioAFin(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 2000, 100, prueba.absolutePos(BlockPos.ZERO).getZ());
        List<ServerPlayer> dos = List.of(el, otro);
        boolean[] solo = {false};
        Nivel n = new Nivel(prueba.getLevel(), o, new Progreso(), () -> solo[0] ? List.of(el) : dos);
        n.construir();
        prueba.assertFalse(n.abierto(Nivel.Paso.UMBRAL), "empieza cerrado");
        ir(el, o, 0, 5);
        ir(otro, o, 1, 5);
        n.tick();
        prueba.assertTrue(n.abierto(Nivel.Paso.UMBRAL), "con los hermanos elegidos se abre");
        ir(el, o, 0, 25);
        n.tick();
        prueba.assertFalse(n.peleando(), "espera a que entren los dos");
        ir(otro, o, 1, 25);
        n.tick();
        prueba.assertTrue(n.peleando() && !n.abierto(Nivel.Paso.UMBRAL), "la pelea cierra el paso");
        prueba.assertValueEqual(vencer(n), 7, "enemigos de la arena");
        prueba.assertValueEqual(n.zona(), Nivel.ABISMO, "arena superada");
        prueba.assertTrue(n.abierto(Nivel.Paso.ARENA), "y camino abierto");

        ir(otro, o, 6, 48);
        ir(el, o, -5.5, 81.5);
        solo[0] = true;
        n.tick();
        prueba.assertValueEqual(n.zona(), Nivel.ABISMO, "nadie avanza solo");
        solo[0] = false;
        prueba.assertTrue(n.abierto(Nivel.Paso.CAMPANERO), "la losa abre la reja del Campanero");
        n.campana(Nivel.CAMPANA_PUENTE);
        prueba.assertTrue(n.hayPuente() && !prueba.getLevel().getBlockState(o.offset(6, 0, 66)).isAir(), "la campana tiende el puente");
        for (int i = 0; i <= Nivel.TICKS_PUENTE; i++) n.tick();
        prueba.assertTrue(prueba.getLevel().getBlockState(o.offset(6, 0, 66)).isAir(), "que después se desvanece");
        ir(otro, o, 6, 80);
        n.tick();
        prueba.assertValueEqual(n.zona(), Nivel.PUERTA, "los dos al otro lado");

        n.campana(Nivel.CAMPANA_PUERTA);
        prueba.assertFalse(n.abierto(Nivel.Paso.DOBLE), "la campana sola no basta");
        ir(el, o, -7.5, 96.5);
        n.tick();
        prueba.assertFalse(n.abierto(Nivel.Paso.DOBLE), "la losa sola tampoco");
        n.campana(Nivel.CAMPANA_PUERTA);
        prueba.assertTrue(n.abierto(Nivel.Paso.DOBLE), "las dos a la vez, sí");

        ir(el, o, 0, 112);
        ir(otro, o, 2, 112);
        n.tick();
        for (int i = 0; i < 25; i++) n.tick();
        prueba.assertTrue(n.peleando() && n.enemigos().size() == 3, "empieza la pelea final");
        n.reiniciarZona();
        prueba.assertTrue(!n.peleando() && n.enemigos().isEmpty() && n.zona() == Nivel.FINAL && n.abierto(Nivel.Paso.DOBLE), "al perder se repite solo esta zona");
        n.tick();
        prueba.assertValueEqual(vencer(n), 8, "enemigos del final");
        prueba.assertValueEqual(n.zona(), Nivel.SUPERADO, "nivel superado");
        fin(prueba, el, otro);
    }

    static void ir(ServerPlayer j, BlockPos origen, double x, double z) {
        j.moveTo(origen.getX() + x, origen.getY() + 1, origen.getZ() + z, 0, 0);
    }

    static int vencer(Mapa n) {
        int total = 0;
        for (int i = 0; i < 400 && n.peleando(); i++) {
            total += n.enemigos().size();
            n.enemigos().forEach(EnemigoAbismo::discard);
            n.tick();
        }
        return total;
    }
}
