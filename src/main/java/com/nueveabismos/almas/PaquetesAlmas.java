package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Magia;
import com.nueveabismos.juego.Partida;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Mensajes de las almas y de todo lo que se compra con ellas. */
public final class PaquetesAlmas {
    private PaquetesAlmas() {}

    /** Los asigna el cliente al arrancar, para no cargar clases de cliente en el servidor. */
    public static Consumer<Cosecha> alRecibirCosecha = p -> {};
    public static Consumer<Estado> alRecibirEstado = p -> {};

    /** Servidor a clientes: almas que vuelan desde un punto hacia los jugadores que las reciben. */
    public record Cosecha(float x, float y, float z, int cantidad, List<Integer> destinos) implements CustomPacketPayload {
        public static final Type<Cosecha> TIPO = new Type<>(NueveAbismos.id("cosecha"));
        static final StreamCodec<RegistryFriendlyByteBuf, Cosecha> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Cosecha::x, ByteBufCodecs.FLOAT, Cosecha::y, ByteBufCodecs.FLOAT, Cosecha::z,
                ByteBufCodecs.VAR_INT, Cosecha::cantidad, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), Cosecha::destinos, Cosecha::new);
        @Override public Type<Cosecha> type() { return TIPO; }
    }

    /**
     * Servidor a su jugador: todo lo que ha comprado.
     * @param bendicion posición de la que lleva, o -1
     * @param libre si ahora puede gastar almas: no hay pelea ni está caído
     * @param altar si además debe abrirse el altar
     */
    public record Estado(int mejoras, int arbol, int bendicion, boolean libre, boolean altar) implements CustomPacketPayload {
        public static final Estado VACIO = new Estado(0, 0, -1, false, false);
        public static final Type<Estado> TIPO = new Type<>(NueveAbismos.id("comprado"));
        static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Estado::mejoras, ByteBufCodecs.VAR_INT, Estado::arbol, ByteBufCodecs.INT, Estado::bendicion,
                ByteBufCodecs.BOOL, Estado::libre, ByteBufCodecs.BOOL, Estado::altar, Estado::new);
        @Override public Type<Estado> type() { return TIPO; }
    }

    public enum Que {
        /** Abrir el altar que tiene al lado. */
        ALTAR,
        MEJORA, NIVEL, DON,
        /** Hueco por 8 más el hechizo. */
        EQUIPAR,
        BENDICION;
        private static final Que[] TODOS = values();
    }

    /** Cliente a servidor. {@code cual}: posición de lo que quiere en su lista. */
    public record Compra(Que que, int cual) implements CustomPacketPayload {
        public static final Type<Compra> TIPO = new Type<>(NueveAbismos.id("compra"));
        static final StreamCodec<RegistryFriendlyByteBuf, Compra> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> Que.TODOS[Math.floorMod(i, Que.TODOS.length)], Que::ordinal), Compra::que,
                ByteBufCodecs.VAR_INT, Compra::cual, Compra::new);
        @Override public Type<Compra> type() { return TIPO; }
    }

    /** Los altares solo dan bendiciones; lo demás se compra en cualquier sitio, pero nunca en plena pelea. */
    public static void comprar(ServerPlayer j, Que que, int cual) {
        boolean altar = Partida.enAltar(j);
        boolean hecho = Partida.puedeComprar(j) && switch (que) {
            case ALTAR -> false;
            case MEJORA -> Mejora.de(cual) != null && Mejora.de(cual).comprar(j);
            case NIVEL -> cual >= 0 && cual < Arbol.Rama.values().length && Arbol.abrir(j, Arbol.Rama.values()[cual]);
            case DON -> Arbol.Don.de(cual) != null && Arbol.comprar(j, Arbol.Don.de(cual));
            case EQUIPAR -> cual >= 0 && Arbol.equipar(j, cual / 8, Arbol.Don.de(cual % 8));
            case BENDICION -> altar && Bendicion.de(cual) != null && Bendicion.de(cual).comprar(j);
        };
        if (hecho) {
            Partida.equipar(j);
            Magia.informar(j);
            Partida.guardar(false);
        }
        Arbol.informar(j, que == Que.ALTAR && altar);
    }

    public static void registrar(RegisterPayloadHandlersEvent evento) {
        var r = evento.registrar("3");
        r.playToClient(MarcadorAlmas.TIPO, MarcadorAlmas.CODEC, (p, c) -> MarcadorAlmas.actual = p.entradas());
        r.playToClient(Cosecha.TIPO, Cosecha.CODEC, (p, c) -> alRecibirCosecha.accept(p));
        r.playToClient(Estado.TIPO, Estado.CODEC, (p, c) -> alRecibirEstado.accept(p));
        r.playToServer(Compra.TIPO, Compra.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) comprar(j, p.que(), p.cual());
        });
    }
}
