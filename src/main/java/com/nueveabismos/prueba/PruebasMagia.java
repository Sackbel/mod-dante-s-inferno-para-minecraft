package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.encarar;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.hacer;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Arbol.Don;
import com.nueveabismos.almas.Arbol.Rama;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.almas.PaquetesAlmas;
import com.nueveabismos.almas.PaquetesAlmas.Que;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Magia;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Ramas sacra e impía, hechizos, barra de magia y bendiciones. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasMagia {
    /** Ticks que tarda un jugador recién llegado en poder recibir daño. */
    private static final int LISTO = 65;

    private PruebasMagia() {}

    /** Con esa habilidad al nivel dado y, si es un hechizo, en el primer hueco. */
    private static void dar(ServerPlayer j, Don d, int nivel) {
        while (Arbol.abierto(Arbol.de(j), d.rama) < nivel) {
            Almas.dar(j, Arbol.costeNivel(Arbol.abierto(Arbol.de(j), d.rama)));
            Arbol.abrir(j, d.rama);
        }
        while (d.en(j) < nivel) {
            Almas.dar(j, Arbol.costeDon(d.en(j)));
            Arbol.comprar(j, d);
        }
        if (d.hechizo) Arbol.equipar(j, 0, d);
    }

    private static ServerPlayer con(GameTestHelper prueba, double x, double z, Don d, int nivel) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, x, z);
        dar(j, d, nivel);
        return j;
    }

    private static Olvidado olvidado(GameTestHelper prueba, double x, double z) { return prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(x, 2, z)); }
    private static float perdida(EnemigoAbismo e) { return e.getMaxHealth() - e.getHealth(); }
    private static void golpear(ServerPlayer j, EnemigoAbismo e, float dano) {
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().mobAttack(e), dano);
    }

    // --- Árbol -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "magia1")
    public static void cadaNivelSeAbreYCadaDonPideElAnterior(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.CAMPANERO, 1.5, 1.5);
        Almas.dar(j, 149);
        prueba.assertFalse(Arbol.abrir(j, Rama.SACRA), "no alcanza para el nivel I");
        Almas.dar(j, 10_001);
        prueba.assertFalse(Arbol.comprar(j, Don.VIDA), "sin el nivel abierto no se compra");
        prueba.assertTrue(Arbol.abrir(j, Rama.SACRA), "se abre");
        prueba.assertValueEqual(Almas.de(j), 10_000, "por 150");
        prueba.assertFalse(Arbol.comprar(j, Don.FUERZA), "la otra rama va aparte");
        prueba.assertTrue(Arbol.comprar(j, Don.VIDA), "Vida I");
        prueba.assertFalse(Arbol.comprar(j, Don.VIDA), "Vida II pide el nivel II");
        prueba.assertTrue(Arbol.abrir(j, Rama.SACRA) && Arbol.comprar(j, Don.VIDA), "nivel II y Vida II");
        prueba.assertTrue(Arbol.abrir(j, Rama.SACRA) && Arbol.comprar(j, Don.VIDA), "nivel III y Vida III");
        prueba.assertValueEqual(Almas.de(j), 10_000 - 80 - 250 - 150 - 350 - 220, "precios");
        prueba.assertFalse(Arbol.abrir(j, Rama.SACRA) || Arbol.comprar(j, Don.VIDA), "no hay un cuarto");
        prueba.assertTrue(Arbol.comprar(j, Don.MAGIA), "Magia empieza por su primer nivel");
        prueba.assertValueEqual(Don.MAGIA.en(j), 1, "aunque el III esté abierto");
        prueba.assertValueEqual(j.getMaxHealth(), 30F, "quince corazones");
        fin(prueba, j);
    }

    @GameTest(template = "vacio", batch = "magia2")
    public static void todoElArbolCuestaLoPrevisto(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 1.5);
        j.setData(Registros.SEGUNDA, true);
        Partida.equipar(j);
        Almas.dar(j, 6080);
        for (Rama r : Rama.values()) for (int i = 0; i < 3; i++) prueba.assertTrue(Arbol.abrir(j, r), "nivel");
        for (Don d : Don.values()) for (int i = 0; i < 3; i++) prueba.assertTrue(Arbol.comprar(j, d), "don");
        for (Mejora m : Mejora.values()) if (Hermano.SEPULTURERO.puedeUsar(m.arma)) prueba.assertTrue(m.comprar(j), "mejora");
        prueba.assertValueEqual(Almas.de(j), 0, "6080 almas justas");
        prueba.assertTrue(Math.abs(Arbol.fuerza(j) - 1.15F) < 0.001F && Math.abs(Arbol.ritmoFuria(j) - 1.3F) < 0.001F, "Fuerza y Furia");
        prueba.assertTrue(Math.abs(Magia.maximo(Arbol.de(j)) - 145) < 0.01F, "barra de magia");
        fin(prueba, j);
    }

    @GameTest(template = "vacio", batch = "magia3")
    public static void dosHechizosDeCualquierRama(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 1.5, 1.5, Don.HALO, 1);
        dar(j, Don.FOSA, 1);
        prueba.assertTrue(Arbol.equipado(j, 0) == Don.FOSA && Arbol.equipado(j, 1) == Don.HALO, "se intercambian, no se repiten");
        prueba.assertFalse(Arbol.equipar(j, 0, Don.PLEGARIA), "sin comprar no se lleva");
        dar(j, Don.VIDA, 1);
        prueba.assertFalse(Arbol.equipar(j, 0, Don.VIDA), "ni lo que no es un hechizo");
        prueba.assertFalse(Arbol.equipar(j, 2, Don.HALO) || Arbol.equipar(j, -1, Don.HALO), "ni en otro hueco");
        fin(prueba, j);
    }

    @GameTest(template = "vacio", batch = "magia4")
    public static void elArbolYLaBendicionSeGuardan(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 1.5, 1.5, Don.VIDA, 2), copia = jugador(prueba, Hermano.NINGUNO, 3.5, 1.5);
        dar(j, Don.LAMENTO, 1);
        j.setData(Registros.BENDICION, Bendicion.CALIZ.ordinal() + 1);
        CompoundTag guardado = j.saveWithoutId(new CompoundTag());
        var id = copia.getUUID();
        copia.load(guardado);
        copia.setUUID(id);
        Partida.equipar(copia);
        prueba.assertValueEqual(Arbol.de(copia), Arbol.de(j), "árbol");
        prueba.assertTrue(Bendicion.CALIZ.la(copia), "bendición");
        prueba.assertValueEqual(copia.getMaxHealth(), 26F, "vida máxima al volver");
        // una partida de la 0.8.0 no trae nada de esto, pero sí las mejoras y las almas
        CompoundTag datos = guardado.getCompound("neoforge:attachments");
        for (String k : new String[] {"arbol", "bendicion", "regalo"}) datos.remove(NueveAbismos.ID + ":" + k);
        datos.putInt(NueveAbismos.ID + ":mejoras", 5);
        datos.putInt(NueveAbismos.ID + ":almas", 33);
        ServerPlayer vieja = jugador(prueba, Hermano.NINGUNO, 2.5, 1.5);
        id = vieja.getUUID();
        vieja.load(guardado);
        vieja.setUUID(id);
        Partida.equipar(vieja);
        prueba.assertTrue(Arbol.de(vieja) == 0 && Bendicion.de(vieja) == null && !vieja.getData(Registros.REGALO), "empieza el árbol de cero");
        prueba.assertTrue(Mejora.compradas(vieja) == 5 && Almas.de(vieja) == 33 && vieja.getMaxHealth() == 20, "y conserva lo suyo");
        fin(prueba, j, copia, vieja);
    }

    /** Pasa por el mismo camino que los mensajes del cliente. */
    @GameTest(template = "vacio", batch = "magia5")
    public static void seCompraEnCualquierSitioSalvoEnPelea(GameTestHelper prueba) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        List<ServerPlayer> dos = List.of(el, otro);
        BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 4000, 100, prueba.absolutePos(BlockPos.ZERO).getZ() + 400);
        Mapa n = new Nivel(prueba.getLevel(), o, new Progreso(), () -> dos);
        n.construir();
        Partida.usar(n);
        for (ServerPlayer j : dos) Almas.dar(j, 1000);
        PruebasFase2.ir(el, o, 0, 12);
        PaquetesAlmas.comprar(el, Que.MEJORA, Mejora.GIRO.ordinal());
        PaquetesAlmas.comprar(el, Que.NIVEL, 0);
        PaquetesAlmas.comprar(el, Que.DON, Don.HALO.ordinal());
        prueba.assertTrue(Mejora.GIRO.la(el) && Don.HALO.en(el) == 1, "lejos del altar se compra");
        PaquetesAlmas.comprar(el, Que.BENDICION, Bendicion.IRA.ordinal());
        prueba.assertTrue(Bendicion.de(el) == null, "pero la bendición pide un altar");
        PruebasFase2.ir(el, o, 4.5, 7);
        PaquetesAlmas.comprar(el, Que.BENDICION, Bendicion.IRA.ordinal());
        PaquetesAlmas.comprar(el, Que.BENDICION, Bendicion.MANTO.ordinal());
        prueba.assertTrue(Bendicion.IRA.la(el), "una, y solo una");
        prueba.assertValueEqual(Almas.de(el), 1000 - 60 - 150 - 80 - 80, "cuentas");
        for (int malo : new int[] {-1, 99}) for (Que q : Que.values()) PaquetesAlmas.comprar(el, q, malo);
        prueba.assertValueEqual(Almas.de(el), 630, "lo que no existe no se cobra");
        PruebasFase2.ir(el, o, 0, 25);
        PruebasFase2.ir(otro, o, 1, 25);
        n.tick();
        n.tick();
        prueba.assertTrue(n.peleando(), "empieza la pelea");
        prueba.assertValueEqual(Combate.furia(el), 100F, "Ira guardada llena la Furia");
        PaquetesAlmas.comprar(el, Que.MEJORA, Mejora.FILO.ordinal());
        prueba.assertFalse(Mejora.FILO.la(el), "en plena pelea no se compra");
        n.reiniciarZona();
        prueba.assertTrue(Bendicion.IRA.la(el), "repetir la pelea no la gasta");
        Bendicion.alGanarPelea(dos);
        prueba.assertTrue(Bendicion.de(el) == null, "ganarla, sí");
        Partida.usar(null);
        fin(prueba, el, otro);
    }

    // --- Hechizos --------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "magia6", timeoutTicks = 100)
    public static void laPlegariaCuraALosDosYGastaMagia(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 1.5, 1.5, Don.PLEGARIA, 1), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        j.setHealth(5);
        otro.setHealth(6);
        hacer(j, Tipo.MAGIA1);
        prueba.runAfterDelay(12, () -> {
            prueba.assertTrue(j.getHealth() >= 11 && otro.getHealth() >= 12, "tres corazones a cada uno: " + j.getHealth() + " y " + otro.getHealth());
            float queda = Magia.carga(j);
            prueba.assertTrue(queda > 0.49F && queda < 0.52F, "gasta la mitad: " + queda);
            j.setHealth(5);
        });
        prueba.runAfterDelay(25, () -> hacer(j, Tipo.MAGIA1));
        prueba.runAfterDelay(40, () -> {
            prueba.assertTrue(j.getHealth() < 7, "aún se está recargando");
            prueba.assertTrue(Magia.carga(j) > 0.51F, "y la barra se recupera sola");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "magia7", timeoutTicks = 120)
    public static void laPlegariaTresLevanta(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 1.5, 1.5, Don.PLEGARIA, 3), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        prueba.runAfterDelay(LISTO, () -> {
            otro.hurt(otro.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(otro), "cae");
            hacer(j, Tipo.MAGIA1);
        });
        prueba.runAfterDelay(LISTO + 12, () -> {
            prueba.assertTrue(!Caidos.caido(otro) && otro.isAlive(), "y se levanta");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "magia8", timeoutTicks = 140)
    public static void elHaloParaUnGolpe(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 1.5, 1.5, Don.HALO, 3), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        Olvidado e = olvidado(prueba, 2, 3);
        prueba.runAfterDelay(LISTO, () -> hacer(j, Tipo.MAGIA1));
        prueba.runAfterDelay(LISTO + 12, () -> {
            prueba.assertTrue(Magia.conHalo(otro), "el nivel II protege al hermano");
            float antes = j.getHealth();
            golpear(j, e, 6);
            prueba.assertValueEqual(j.getHealth(), antes, "primer golpe");
            prueba.assertTrue(e.accion() == Accion.DERRIBADO, "el nivel III derriba al romperse");
            golpear(j, e, 6);
            prueba.assertTrue(j.getHealth() < antes, "el segundo ya entra");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "magia9", timeoutTicks = 100)
    public static void elLamentoHiereYAbreLaGuardia(GameTestHelper prueba) {
        ServerPlayer uno = con(prueba, 1.5, 0.5, Don.LAMENTO, 1), tres = con(prueba, 3.5, 0.5, Don.LAMENTO, 3);
        Lapidario e = prueba.spawnWithNoFreeWill(Registros.LAPIDARIO.get(), new Vec3(2.5, 2, 3));
        e.setAggressive(true);
        e.setYRot(180);
        e.yBodyRot = e.yHeadRot = 180;
        prueba.assertTrue(e.enGuardia(), "se cubre");
        encarar(uno, e);
        encarar(tres, e);
        hacer(uno, Tipo.MAGIA1);
        float[] antes = new float[1];
        prueba.runAfterDelay(12, () -> {
            antes[0] = perdida(e);
            prueba.assertTrue(antes[0] > 0 && antes[0] < 4 && e.enGuardia(), "la lápida para casi todo el nivel I: " + antes[0]);
            hacer(tres, Tipo.MAGIA1);
        });
        prueba.runAfterDelay(24, () -> {
            prueba.assertTrue(perdida(e) - antes[0] > 12, "el III hiere entero: " + perdida(e));
            prueba.assertFalse(e.enGuardia(), "y abre la guardia");
            fin(prueba, uno, tres);
        });
    }

    @GameTest(template = "vacio", batch = "magia10", timeoutTicks = 200)
    public static void laFosaHiereUnRatoYCura(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, 2.5, 0.5, Don.FOSA, 3);
        Olvidado e = olvidado(prueba, 2.5, 3.5);
        encarar(j, e);
        j.setHealth(4);
        hacer(j, Tipo.MAGIA1);
        float[] antes = new float[1];
        prueba.runAfterDelay(35, () -> antes[0] = perdida(e));
        prueba.runAfterDelay(80, () -> {
            prueba.assertTrue(antes[0] > 0 && perdida(e) > antes[0], "sigue hiriendo: " + antes[0] + " y " + perdida(e));
            prueba.assertTrue(j.getHealth() > 5, "y cura: " + j.getHealth());
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "magia11", timeoutTicks = 60)
    public static void laFuerzaYLosGolpesRecargan(GameTestHelper prueba) {
        ServerPlayer base = con(prueba, 0.8, 1, Don.FUERZA, 0), fuerte = con(prueba, 4.2, 1, Don.FUERZA, 3);
        Olvidado a = olvidado(prueba, 0.8, 3), b = olvidado(prueba, 4.2, 3);
        encarar(base, a);
        encarar(fuerte, b);
        hacer(base, Tipo.LIGERO);
        hacer(fuerte, Tipo.LIGERO);
        prueba.runAfterDelay(10, () -> {
            prueba.assertTrue(perdida(a) > 0 && Math.abs(perdida(b) / perdida(a) - 1.15F) < 0.02F, "daños: " + perdida(a) + " y " + perdida(b));
            fin(prueba, base, fuerte);
        });
    }

    // --- Bendiciones -----------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "favor1", timeoutTicks = 120)
    public static void elSegundoAlientoLevantaUnaVez(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        j.setData(Registros.BENDICION, Bendicion.ALIENTO.ordinal() + 1);
        prueba.runAfterDelay(LISTO, () -> {
            j.hurt(j.damageSources().generic(), 1000);
            prueba.assertTrue(!Caidos.caido(j) && j.getHealth() == 10 && Bendicion.de(j) == null, "en pie con media vida, y gastada");
        });
        prueba.runAfterDelay(LISTO + 45, () -> {
            j.invulnerableTime = 0;
            j.hurt(j.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(j), "la segunda vez cae");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "favor2", timeoutTicks = 100)
    public static void laManoTendidaLevantaAlTocar(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = jugador(prueba, Hermano.CAMPANERO, 2.5, 1.5);
        j.setData(Registros.BENDICION, Bendicion.MANO.ordinal() + 1);
        prueba.runAfterDelay(LISTO, () -> {
            otro.hurt(otro.damageSources().generic(), 1000);
            prueba.assertTrue(Caidos.caido(otro), "cae");
            hacer(j, Tipo.LEVANTAR_INICIO);
            prueba.assertTrue(!Caidos.caido(otro) && Bendicion.de(j) == null, "en pie al instante, y gastada");
            fin(prueba, j, otro);
        });
    }

    @GameTest(template = "vacio", batch = "favor3", timeoutTicks = 100)
    public static void elMantoSoloProtegeEnPelea(GameTestHelper prueba) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 1.5, 1.5), otro = jugador(prueba, Hermano.CAMPANERO, 3.5, 1.5);
        List<ServerPlayer> dos = List.of(j, otro);
        Olvidado e = olvidado(prueba, 2.5, 3);
        j.setData(Registros.BENDICION, Bendicion.MANTO.ordinal() + 1);
        prueba.runAfterDelay(LISTO, () -> {
            golpear(j, e, 8);
            float fuera = j.getMaxHealth() - j.getHealth();
            prueba.assertTrue(fuera > 0 && Bendicion.MANTO.la(j), "sin pelea hiere entero y no se gasta: " + fuera);
            BlockPos o = new BlockPos(prueba.absolutePos(BlockPos.ZERO).getX() + 4000, 100, prueba.absolutePos(BlockPos.ZERO).getZ() + 800);
            Mapa n = new Nivel(prueba.getLevel(), o, new Progreso(), () -> dos);
            n.construir();
            Partida.usar(n);
            PruebasFase2.ir(j, o, 0, 25);
            PruebasFase2.ir(otro, o, 1, 25);
            n.tick();
            n.tick();
            prueba.assertTrue(n.peleando(), "empieza la pelea");
            j.setHealth(j.getMaxHealth());
            golpear(j, e, 8);
            float dentro = j.getMaxHealth() - j.getHealth();
            n.reiniciarZona();
            Partida.usar(null);
            prueba.assertTrue(Math.abs(dentro / fuera - 0.75F) < 0.01F, "en pelea, un 25 % menos: " + fuera + " y " + dentro);
            fin(prueba, j, otro);
        });
    }
}
