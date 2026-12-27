package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** El servidor decide las almas de cada jugador y envía el marcador completo a todos. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Almas {
    private Almas() {}

    public static void registrarPaquetes(RegisterPayloadHandlersEvent evento) {
        evento.registrar("1").playToClient(MarcadorAlmas.TIPO, MarcadorAlmas.CODEC,
                (paquete, contexto) -> MarcadorAlmas.actual = paquete.entradas());
    }

    public static int de(ServerPlayer jugador) {
        return jugador.getData(Registros.ALMAS);
    }

    public static void dar(ServerPlayer jugador, int cantidad) {
        jugador.setData(Registros.ALMAS, Math.max(0, de(jugador) + cantidad));
        difundir(jugador.server, null);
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
            dar(jugador, enemigo.almas());
            jugador.serverLevel().sendParticles(ParticleTypes.SOUL,
                    enemigo.getX(), enemigo.getY(0.6), enemigo.getZ(), 12, 0.3, 0.5, 0.3, 0.04);
        }
    }

    @SubscribeEvent
    static void alEntrar(PlayerEvent.PlayerLoggedInEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer jugador) difundir(jugador.server, null);
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer jugador) difundir(jugador.server, jugador);
    }
}
