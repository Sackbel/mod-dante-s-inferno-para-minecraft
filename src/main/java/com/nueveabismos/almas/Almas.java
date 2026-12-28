package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** El servidor decide las almas de cada jugador y envía el marcador completo a todos. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Almas {
    private Almas() {}

    public static int de(ServerPlayer jugador) {
        return jugador.getData(Registros.ALMAS);
    }

    public static void dar(ServerPlayer jugador, int cantidad) {
        jugador.setData(Registros.ALMAS, Math.max(0, de(jugador) + cantidad));
        difundir(jugador.server, null);
    }

    /** Los dos hermanos reciben el valor completo, gane quien gane el golpe; las almas vuelan hasta ellos. */
    public static void repartir(ServerPlayer autor, Entity origen, int cantidad) {
        List<ServerPlayer> todos = autor.server.getPlayerList().getPlayers().stream()
                .filter(j -> j == autor || Hermano.de(autor) != Hermano.NINGUNO && Hermano.de(j) != Hermano.NINGUNO).toList();
        for (ServerPlayer j : todos) j.setData(Registros.ALMAS, de(j) + cantidad);
        difundir(autor.server, null);
        var vuelo = new PaquetesAlmas.Cosecha((float) origen.getX(), (float) origen.getY(0.6), (float) origen.getZ(), cantidad,
                todos.stream().map(Entity::getId).toList());
        for (ServerPlayer j : autor.serverLevel().players()) Paquetes.enviar(j, vuelo);
    }

    private static void difundir(MinecraftServer servidor, ServerPlayer saliente) {
        List<MarcadorAlmas.Entrada> entradas = servidor.getPlayerList().getPlayers().stream()
                .filter(j -> j != saliente)
                .map(j -> new MarcadorAlmas.Entrada(j.getUUID(), j.getGameProfile().getName(), de(j)))
                .toList();
        MarcadorAlmas marcador = new MarcadorAlmas(entradas);
        for (ServerPlayer j : servidor.getPlayerList().getPlayers()) {
            if (j != saliente && j.connection.hasChannel(MarcadorAlmas.TIPO)) {
                PacketDistributor.sendToPlayer(j, marcador);
            }
        }
    }

    @SubscribeEvent
    static void alMorir(LivingDeathEvent evento) {
        if (evento.getEntity() instanceof EnemigoAbismo enemigo
                && evento.getSource().getEntity() instanceof ServerPlayer jugador) {
            repartir(jugador, enemigo, enemigo.almas());
            jugador.serverLevel().sendParticles(ParticleTypes.SOUL,
                    enemigo.getX(), enemigo.getY(0.6), enemigo.getZ(), 12, 0.3, 0.5, 0.3, 0.04);
        }
    }

    @SubscribeEvent
    static void alEntrar(PlayerEvent.PlayerLoggedInEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer jugador) {
            difundir(jugador.server, null);
            Arbol.informar(jugador, false);
        }
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer jugador) difundir(jugador.server, jugador);
    }
}
