package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Arbol.Don;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Efecto.Clase;
import com.nueveabismos.combate.Magia;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;

/** Lo que el servidor manda para que los clientes dibujen los efectos. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasEfectos {
    private PruebasEfectos() {}

    /** Apunta los efectos de ese jugador que se envían desde ahora. */
    private static List<Efecto> escuchar(ServerPlayer j) {
        List<Efecto> vistos = new ArrayList<>();
        Efecto.alEnviar = e -> { if (e.entidad() == j.getId()) vistos.add(e); };
        return vistos;
    }

    private static long cuantos(List<Efecto> vistos, Clase c) { return vistos.stream().filter(e -> e.clase() == c).count(); }

    private static ServerPlayer con(GameTestHelper prueba, Don d) {
        ServerPlayer j = jugador(prueba, Hermano.SEPULTURERO, 2.5, 2.5);
        Almas.dar(j, 1000);
        Arbol.abrir(j, d.rama);
        Arbol.comprar(j, d);
        Arbol.equipar(j, 0, d);
        prueba.assertTrue(Arbol.equipado(j, 0) == d, "tiene el hechizo");
        return j;
    }

    private static void conjurar(ServerPlayer j) { Combate.recibir(j, new Paquetes.Accion(Paquetes.Tipo.MAGIA1, 0, 0)); }

    @GameTest(template = "vacio", batch = "efectos1")
    public static void cadaEfectoLlegaComoSale(GameTestHelper prueba) {
        for (Clase c : Clase.values()) {
            Efecto e = new Efecto(c, c.ordinal() - 1, 1.5F, -60, 3000.25F, -135, 4.5F, 200);
            var b = new RegistryFriendlyByteBuf(Unpooled.buffer(), prueba.getLevel().registryAccess(), ConnectionType.NEOFORGE);
            Efecto.CODEC.encode(b, e);
            prueba.assertTrue(b.readableBytes() < 40, "ocupa poco");
            prueba.assertValueEqual(Efecto.CODEC.decode(b), e, c.name());
            b.release();
        }
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "efectos2", timeoutTicks = 200)
    public static void unHechizoEsUnSoloMensaje(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Don.FOSA);
        List<Efecto> vistos = escuchar(j);
        conjurar(j);
        prueba.runAfterDelay(60, () -> {
            prueba.assertValueEqual(cuantos(vistos, Clase.FOSA), 1L, "mensajes de la Fosa");
            Efecto e = vistos.stream().filter(x -> x.clase() == Clase.FOSA).findFirst().orElseThrow();
            prueba.assertTrue(e.ticks() == 100 && e.fuerza() > 0, "con su duración y su radio");
            Efecto.alEnviar = x -> {};
            fin(prueba, j);
        });
    }

    @GameTest(template = "vacio", batch = "efectos3", timeoutTicks = 200)
    public static void elHaloSeVeHastaQueSeRompe(GameTestHelper prueba) {
        ServerPlayer j = con(prueba, Don.HALO);
        var enemigo = prueba.spawnWithNoFreeWill(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 4.5));
        List<Efecto> vistos = escuchar(j);
        conjurar(j);
        prueba.runAfterDelay(65, () -> {
            prueba.assertTrue(Magia.conHalo(j), "lleva el Halo");
            prueba.assertTrue(cuantos(vistos, Clase.HALO) == 1 && vistos.stream().anyMatch(e -> e.clase() == Clase.HALO && e.ticks() == Magia.TICKS_HALO), "empieza una vez");
            j.invulnerableTime = 0;
            j.hurt(j.damageSources().mobAttack(enemigo), 4);
            prueba.assertFalse(Magia.conHalo(j), "se ha roto");
            prueba.assertTrue(vistos.stream().anyMatch(e -> e.clase() == Clase.HALO && e.ticks() == 0) && cuantos(vistos, Clase.HALO_ROTO) == 1, "cesa y estalla");
            prueba.assertValueEqual(cuantos(vistos, Clase.SANGRE), 0L, "sin sangre: no ha recibido daño");
            Efecto.alEnviar = e -> {};
            fin(prueba, j);
        });
    }
}
