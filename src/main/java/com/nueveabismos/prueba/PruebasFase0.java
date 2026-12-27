package com.nueveabismos.prueba;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.entidad.Olvidado;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Pruebas automáticas: ./gradlew runGameTestServer */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasFase0 {
    private PruebasFase0() {}

    @GameTest(template = "vacio")
    public static void matarDaAlmasSoloAlAutor(GameTestHelper prueba) {
        ServerPlayer autor = prueba.makeMockServerPlayerInLevel();
        Olvidado enemigo = prueba.spawn(Registros.OLVIDADO.get(), 2, 1, 2);
        int antes = Almas.de(autor);
        enemigo.hurt(prueba.getLevel().damageSources().playerAttack(autor), 1000);
        prueba.assertValueEqual(Almas.de(autor), antes + Olvidado.ALMAS, "almas del autor");
        prueba.getLevel().getServer().getPlayerList().remove(autor);
        prueba.succeed();
    }

    @GameTest(template = "vacio")
    public static void morirSinJugadorNoDaAlmas(GameTestHelper prueba) {
        ServerPlayer testigo = prueba.makeMockServerPlayerInLevel();
        prueba.spawn(Registros.OLVIDADO.get(), 2, 1, 2).kill();
        prueba.assertValueEqual(Almas.de(testigo), 0, "almas del testigo");
        prueba.getLevel().getServer().getPlayerList().remove(testigo);
        prueba.succeed();
    }

    @GameTest(template = "vacio")
    public static void segadoraTieneDanoYAlcance(GameTestHelper prueba) {
        double[] suma = new double[2];
        Registros.SEGADORA.get().getDefaultInstance().forEachModifier(EquipmentSlot.MAINHAND, (atributo, mod) -> {
            if (atributo.is(Attributes.ATTACK_DAMAGE)) suma[0] += mod.amount();
            if (atributo.is(Attributes.ENTITY_INTERACTION_RANGE)) suma[1] += mod.amount();
        });
        prueba.assertValueEqual(suma[0], 7.0, "daño añadido");
        prueba.assertValueEqual(suma[1], 1.0, "alcance añadido");
        prueba.succeed();
    }
}
