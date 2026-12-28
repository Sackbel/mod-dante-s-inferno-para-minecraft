package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Partida;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Mensajes de las almas y del altar donde se gastan. */
public final class PaquetesAlmas {
    private PaquetesAlmas() {}

    /** Los asigna el cliente al arrancar, para no cargar clases de cliente en el servidor. */
    public static Consumer<Cosecha> alRecibirCosecha = p -> {};
    public static Consumer<Altar> alRecibirAltar = p -> {};

    /** Servidor a clientes: almas que vuelan desde un punto hacia los jugadores que las reciben. */
    public record Cosecha(float x, float y, float z, int cantidad, List<Integer> destinos) implements CustomPacketPayload {
        public static final Type<Cosecha> TIPO = new Type<>(NueveAbismos.id("cosecha"));
        static final StreamCodec<RegistryFriendlyByteBuf, Cosecha> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Cosecha::x, ByteBufCodecs.FLOAT, Cosecha::y, ByteBufCodecs.FLOAT, Cosecha::z,
                ByteBufCodecs.VAR_INT, Cosecha::cantidad, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Cosecha::destinos, Cosecha::new);
        @Override public Type<Cosecha> type() { return TIPO; }
    }

    /** Servidor a su jugador: abre el altar o, si ya está abierto, lo pone al día. */
    public record Altar(int compradas) implements CustomPacketPayload {
        public static final Type<Altar> TIPO = new Type<>(NueveAbismos.id("altar"));
        static final StreamCodec<RegistryFriendlyByteBuf, Altar> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Altar::compradas, Altar::new);
        @Override public Type<Altar> type() { return TIPO; }
    }

    /** Cliente a servidor: mejora que quiere comprar, o -1 para abrir el altar. */
    public record Compra(int mejora) implements CustomPacketPayload {
        public static final Type<Compra> TIPO = new Type<>(NueveAbismos.id("compra"));
        static final StreamCodec<RegistryFriendlyByteBuf, Compra> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Compra::mejora, Compra::new);
        @Override public Type<Compra> type() { return TIPO; }
    }

    public static void registrar(RegisterPayloadHandlersEvent evento) {
        var r = evento.registrar("2");
        r.playToClient(MarcadorAlmas.TIPO, MarcadorAlmas.CODEC, (p, c) -> MarcadorAlmas.actual = p.entradas());
        r.playToClient(Cosecha.TIPO, Cosecha.CODEC, (p, c) -> alRecibirCosecha.accept(p));
        r.playToClient(Altar.TIPO, Altar.CODEC, (p, c) -> alRecibirAltar.accept(p));
        r.playToServer(Compra.TIPO, Compra.CODEC, (p, c) -> {
            if (!(c.player() instanceof ServerPlayer j) || !Partida.enAltar(j)) return;
            Mejora m = Mejora.de(p.mejora());
            if (m != null && m.comprar(j)) {
                Partida.equipar(j);
                Partida.guardar(false);
            }
            Paquetes.enviar(j, new Altar(Mejora.compradas(j)));
        });
    }
}
