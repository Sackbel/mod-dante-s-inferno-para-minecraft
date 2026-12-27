package com.nueveabismos.prueba;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Olvidado;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasCombate {
    /** Al aparecer, un jugador no recibe daño durante 60 ticks. */
    private static final int LISTO = 65;

    private PruebasCombate() {}

    private record Escena(GameTestHelper prueba, ServerPlayer jugador, Olvidado enemigo) {
        void hacer(Tipo tipo) { Combate.recibir(jugador, new Paquetes.Accion(tipo, 0, jugador.getYRot())); }
        void atacar() { jugador.invulnerableTime = 0; jugador.hurt(enemigo.damageSources().mobAttack(enemigo), 4); }
        void fin() {
            prueba.getLevel().getServer().getPlayerList().remove(jugador);
            prueba.succeed();
        }
    }

    private static Escena escena(GameTestHelper prueba) {
        ServerPlayer j = prueba.makeMockServerPlayerInLevel();
        j.getAbilities().invulnerable = false;
        j.setItemInHand(InteractionHand.MAIN_HAND, Registros.SEGADORA.get().getDefaultInstance());
        Vec3 p = prueba.absoluteVec(new Vec3(2.5, 2, 1.5));
        j.moveTo(p.x, p.y, p.z, 0, 0);
        Olvidado o = prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 3.5));
        o.setNoAi(false);
        Vec3 q = o.position();
        double dx = q.x - p.x, dz = q.z - p.z;
        j.setYRot((float) Math.toDegrees(Math.atan2(dz, dx)) - 90);
        return new Escena(prueba, j, o);
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void comboEncadenaYGolpea(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.hacer(Tipo.LIGERO);
        prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.LIGERO1, "primer golpe");
        e.hacer(Tipo.LIGERO);
        prueba.runAfterDelay(10, () -> {
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.LIGERO2, "segundo golpe");
            prueba.assertTrue(e.enemigo.getHealth() < e.enemigo.getMaxHealth(), "el primer golpe debe herir");
            prueba.assertTrue(e.enemigo.aguante() < 1, "y restar aguante");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void parryAnulaElDanoYTambalea(GameTestHelper prueba) {
        Escena e = escena(prueba);
        prueba.runAfterDelay(LISTO, () -> {
            float vida = e.jugador.getHealth();
            e.hacer(Tipo.BLOQUEO_INICIO);
            e.atacar();
            prueba.assertValueEqual(e.jugador.getHealth(), vida, "vida tras parry");
            prueba.assertValueEqual(e.enemigo.accion(), Accion.TAMBALEO, "enemigo");
            prueba.runAfterDelay(4, () -> e.hacer(Tipo.LIGERO));
        });
        prueba.runAfterDelay(LISTO + 5, () -> {
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.CONTRAATAQUE, "tras el parry");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void unToqueBastaParaElParry(GameTestHelper prueba) {
        Escena e = escena(prueba);
        prueba.runAfterDelay(LISTO, () -> {
            e.hacer(Tipo.BLOQUEO_INICIO);
            e.hacer(Tipo.BLOQUEO_FIN);
        });
        prueba.runAfterDelay(LISTO + 4, () -> {
            float vida = e.jugador.getHealth();
            e.atacar();
            prueba.assertValueEqual(e.jugador.getHealth(), vida, "vida tras el toque");
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.PARRY, "movimiento");
        });
        prueba.runAfterDelay(LISTO + 30, () -> {
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.NINGUNO, "la guardia debe bajar");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void bloqueoTardioReduceElDano(GameTestHelper prueba) {
        Escena e = escena(prueba);
        prueba.runAfterDelay(LISTO, () -> e.hacer(Tipo.BLOQUEO_INICIO));
        prueba.runAfterDelay(LISTO + Combate.VENTANA_PARRY + 4, () -> {
            float vida = e.jugador.getHealth();
            e.atacar();
            float perdida = vida - e.jugador.getHealth();
            prueba.assertTrue(perdida > 0 && perdida < 1.5F, "daño bloqueado: " + perdida);
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void ataqueRojoAtraviesaElBloqueoPeroSeEsquiva(GameTestHelper prueba) {
        Escena e = escena(prueba);
        prueba.runAfterDelay(LISTO, () -> {
            float vida = e.jugador.getHealth();
            e.enemigo.iniciar(Accion.ATAQUE_IMPARABLE);
            e.hacer(Tipo.ESQUIVAR);
            e.atacar();
            prueba.assertValueEqual(e.jugador.getHealth(), vida, "vida al esquivar");
        });
        prueba.runAfterDelay(LISTO + 12, () -> {
            float vida = e.jugador.getHealth();
            e.hacer(Tipo.BLOQUEO_INICIO);
            e.enemigo.iniciar(Accion.ATAQUE_IMPARABLE);
            e.atacar();
            prueba.assertTrue(vida - e.jugador.getHealth() > 3, "el bloqueo no debe pararlo");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void dosToquesHacenVolteretaYAtaqueDeSalida(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.hacer(Tipo.VOLTERETA);
        prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.NINGUNO, "sin paso previo no hay voltereta");
        e.hacer(Tipo.ESQUIVAR);
        prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.PASO, "primer toque");
        e.hacer(Tipo.VOLTERETA);
        prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.ESQUIVA, "segundo toque");
        e.hacer(Tipo.LIGERO);
        prueba.runAfterDelay(9, () -> {
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.CORRIENDO, "al salir");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void aturdirYRematarDaAlmasExtra(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.enemigo.perderAguante(1000, true);
        prueba.assertValueEqual(e.enemigo.accion(), Accion.ATURDIDO, "enemigo");
        e.hacer(Tipo.REMATAR);
        prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.REMATE, "movimiento");
        prueba.runAfterDelay(Movimiento.REMATE.golpe + 3, () -> {
            prueba.assertFalse(e.enemigo.isAlive(), "debe morir");
            prueba.assertValueEqual(Almas.de(e.jugador), Olvidado.ALMAS + Combate.ALMAS_REMATE, "almas");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void mantenerElClicEncadenaElPesado(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.hacer(Tipo.LIGERO);
        e.hacer(Tipo.CARGA_INICIO);
        prueba.runAfterDelay(8, () -> {
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.CARGANDO, "botón mantenido");
            e.hacer(Tipo.CARGA_FIN);
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.PESADO, "al soltar");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void laGuardiaCancelaLaPreparacion(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.hacer(Tipo.PESADO);
        prueba.runAfterDelay(3, () -> {
            e.hacer(Tipo.BLOQUEO_INICIO);
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.BLOQUEO, "movimiento");
            e.fin();
        });
    }

    @GameTest(template = "vacio", timeoutTicks = 200)
    public static void cargaCompletaSueltaElGiro(GameTestHelper prueba) {
        Escena e = escena(prueba);
        e.hacer(Tipo.CARGA_INICIO);
        prueba.runAfterDelay(Combate.CARGA_MINIMA + 2, () -> {
            e.hacer(Tipo.CARGA_FIN);
            prueba.assertValueEqual(Combate.movimiento(e.jugador), Movimiento.CARGADO, "movimiento");
            e.fin();
        });
    }
}
