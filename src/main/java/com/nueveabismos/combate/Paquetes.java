package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Paquetes {
    private Paquetes() {}

    /** Los asigna el cliente al arrancar, para no cargar clases de cliente en el servidor. */
    public static Consumer<Estado> alRecibirEstado = p -> {};
    public static Consumer<Impacto> alRecibirImpacto = p -> {};
    public static Consumer<Furia> alRecibirFuria = p -> {};

    public enum Tipo {
        LIGERO, PESADO, REMATAR, CARGA_INICIO, CARGA_FIN, ESQUIVAR, VOLTERETA, LANZAR, FURIA, BLOQUEO_INICIO, BLOQUEO_FIN;
        private static final Tipo[] TODOS = values();
    }

    public enum Fuerza {
        LEVE, FUERTE, PARRY, BLOQUEADO, REMATE;
        private static final Fuerza[] TODAS = values();
    }

    /** Cliente a servidor. {@code angulo}: dirección de la esquiva respecto al cuerpo; {@code giro}: hacia dónde mira el cuerpo. */
    public record Accion(Tipo tipo, float angulo, float giro) implements CustomPacketPayload {
        public static final Type<Accion> TIPO = new Type<>(NueveAbismos.id("accion"));
        static final StreamCodec<RegistryFriendlyByteBuf, Accion> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> Tipo.TODOS[Math.floorMod(i, Tipo.TODOS.length)], Tipo::ordinal), Accion::tipo,
                ByteBufCodecs.FLOAT, Accion::angulo, ByteBufCodecs.FLOAT, Accion::giro, Accion::new);
        @Override public Type<Accion> type() { return TIPO; }
    }

    /** Servidor a clientes: movimiento que empieza a hacer un jugador. */
    public record Estado(int entidad, Movimiento movimiento, float angulo, float rapidez) implements CustomPacketPayload {
        public static final Type<Estado> TIPO = new Type<>(NueveAbismos.id("estado"));
        static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Estado::entidad,
                ByteBufCodecs.idMapper(Movimiento::de, Movimiento::ordinal), Estado::movimiento,
                ByteBufCodecs.FLOAT, Estado::angulo, ByteBufCodecs.FLOAT, Estado::rapidez, Estado::new);
        @Override public Type<Estado> type() { return TIPO; }
    }

    /** Servidor a su jugador: carga de la Furia, de 0 a 1. */
    public record Furia(float carga, boolean activa) implements CustomPacketPayload {
        public static final Type<Furia> TIPO = new Type<>(NueveAbismos.id("furia"));
        static final StreamCodec<RegistryFriendlyByteBuf, Furia> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Furia::carga, ByteBufCodecs.BOOL, Furia::activa, Furia::new);
        @Override public Type<Furia> type() { return TIPO; }
    }

    /** Servidor a clientes: un golpe conectó. */
    public record Impacto(int jugador, int otro, Fuerza fuerza) implements CustomPacketPayload {
        public static final Type<Impacto> TIPO = new Type<>(NueveAbismos.id("impacto"));
        static final StreamCodec<RegistryFriendlyByteBuf, Impacto> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Impacto::jugador, ByteBufCodecs.VAR_INT, Impacto::otro,
                ByteBufCodecs.idMapper(i -> Fuerza.TODAS[Math.floorMod(i, Fuerza.TODAS.length)], Fuerza::ordinal),
                Impacto::fuerza, Impacto::new);
        @Override public Type<Impacto> type() { return TIPO; }
    }

    public static void registrar(RegisterPayloadHandlersEvent evento) {
        var r = evento.registrar("5");
        r.playToServer(Accion.TIPO, Accion.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) Combate.recibir(j, p);
        });
        r.playToClient(Estado.TIPO, Estado.CODEC, (p, c) -> alRecibirEstado.accept(p));
        r.playToClient(Furia.TIPO, Furia.CODEC, (p, c) -> alRecibirFuria.accept(p));
        r.playToClient(Impacto.TIPO, Impacto.CODEC, (p, c) -> alRecibirImpacto.accept(p));
    }

    static void enviar(ServerPlayer j, CustomPacketPayload paquete) {
        if (j.connection.hasChannel(paquete.type())) PacketDistributor.sendToPlayer(j, paquete);
    }

    static void difundir(ServerPlayer origen, CustomPacketPayload paquete) {
        for (ServerPlayer j : origen.serverLevel().players()) {
            if (j.distanceToSqr(origen) < 96 * 96 && j.connection.hasChannel(paquete.type())) {
                PacketDistributor.sendToPlayer(j, paquete);
            }
        }
    }

}
