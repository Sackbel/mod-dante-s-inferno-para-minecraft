package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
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
    public static Consumer<Magia> alRecibirMagia = p -> {};
    public static Consumer<Espera> alRecibirEspera = p -> {};
    public static Consumer<Caido> alRecibirCaido = p -> {};
    public static Consumer<Gancho> alRecibirGancho = p -> {};
    public static Consumer<Elegir> alRecibirElegir = p -> {};
    public static Consumer<Reglas> alRecibirReglas = p -> {};
    public static Consumer<Cielo> alRecibirCielo = p -> {};
    public static Runnable alGuardar = () -> {};

    public enum Tipo {
        LIGERO, PESADO, REMATAR, CARGA_INICIO, CARGA_FIN, ESQUIVAR, VOLTERETA, ESPECIAL, FURIA, BLOQUEO_INICIO, BLOQUEO_FIN,
        LEVANTAR_INICIO, LEVANTAR_FIN, SOLTAR, ARMA1, ARMA2, MAGIA1, MAGIA2;
        private static final Tipo[] TODOS = values();
    }

    public enum Fuerza {
        LEVE, FUERTE, PARRY, BLOQUEADO, REMATE, COMBINADO;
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

    /** Servidor a su jugador: magia, de 0 a 1, y ticks que faltan para repetir cada hechizo equipado. */
    public record Magia(float carga, int primera, int segunda) implements CustomPacketPayload {
        public static final Type<Magia> TIPO = new Type<>(NueveAbismos.id("magia"));
        static final StreamCodec<RegistryFriendlyByteBuf, Magia> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Magia::carga, ByteBufCodecs.VAR_INT, Magia::primera, ByteBufCodecs.VAR_INT, Magia::segunda, Magia::new);
        @Override public Type<Magia> type() { return TIPO; }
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

    /** Servidor a su jugador: ticks que faltan para repetir el especial de un arma. */
    public record Espera(int arma, int ticks) implements CustomPacketPayload {
        public static final Type<Espera> TIPO = new Type<>(NueveAbismos.id("espera"));
        static final StreamCodec<RegistryFriendlyByteBuf, Espera> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Espera::arma, ByteBufCodecs.VAR_INT, Espera::ticks, Espera::new);
        @Override public Type<Espera> type() { return TIPO; }
    }

    /** Servidor a clientes: jugador caído, ticks que le quedan (-1 si ya está en pie) y cuánto lo han levantado, de 0 a 1. */
    public record Caido(int entidad, int quedan, float progreso) implements CustomPacketPayload {
        public static final Type<Caido> TIPO = new Type<>(NueveAbismos.id("caido"));
        static final StreamCodec<RegistryFriendlyByteBuf, Caido> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Caido::entidad, ByteBufCodecs.INT, Caido::quedan, ByteBufCodecs.FLOAT, Caido::progreso, Caido::new);
        @Override public Type<Caido> type() { return TIPO; }
    }

    /** Servidor a clientes: raíz de la que se cuelga un jugador, o vacío si se suelta. */
    public record Gancho(int entidad, Optional<BlockPos> raiz) implements CustomPacketPayload {
        public static final Type<Gancho> TIPO = new Type<>(NueveAbismos.id("gancho"));
        static final StreamCodec<RegistryFriendlyByteBuf, Gancho> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Gancho::entidad, ByteBufCodecs.optional(BlockPos.STREAM_CODEC), Gancho::raiz, Gancho::new);
        @Override public Type<Gancho> type() { return TIPO; }
    }

    /** Cliente a servidor: engancharse a una raíz. */
    public record Enganche(BlockPos raiz) implements CustomPacketPayload {
        public static final Type<Enganche> TIPO = new Type<>(NueveAbismos.id("enganche"));
        static final StreamCodec<RegistryFriendlyByteBuf, Enganche> CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Enganche::raiz, Enganche::new);
        @Override public Type<Enganche> type() { return TIPO; }
    }

    /** Servidor a su jugador: debe elegir hermano; {@code ocupado} es el que ya tiene el otro. */
    public record Elegir(int ocupado) implements CustomPacketPayload {
        public static final Type<Elegir> TIPO = new Type<>(NueveAbismos.id("elegir"));
        static final StreamCodec<RegistryFriendlyByteBuf, Elegir> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Elegir::ocupado, Elegir::new);
        @Override public Type<Elegir> type() { return TIPO; }
    }

    /** Servidor a clientes: dificultad, y espera como en {@code Partida.espera()}. */
    public record Reglas(int dificultad, int espera) implements CustomPacketPayload {
        public static final Type<Reglas> TIPO = new Type<>(NueveAbismos.id("reglas"));
        static final StreamCodec<RegistryFriendlyByteBuf, Reglas> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Reglas::dificultad, ByteBufCodecs.INT, Reglas::espera, Reglas::new);
        @Override public Type<Reglas> type() { return TIPO; }
    }

    /** Cliente a servidor: nos hemos atascado, al siguiente punto de control. */
    public record Saltar() implements CustomPacketPayload {
        public static final Type<Saltar> TIPO = new Type<>(NueveAbismos.id("saltar"));
        static final StreamCodec<RegistryFriendlyByteBuf, Saltar> CODEC = StreamCodec.unit(new Saltar());
        @Override public Type<Saltar> type() { return TIPO; }
    }

    /** Servidor a clientes: el punto de control ya está escrito en el disco. */
    public record Guardado() implements CustomPacketPayload {
        public static final Type<Guardado> TIPO = new Type<>(NueveAbismos.id("guardado"));
        static final StreamCodec<RegistryFriendlyByteBuf, Guardado> CODEC = StreamCodec.unit(new Guardado());
        @Override public Type<Guardado> type() { return TIPO; }
    }

    /** Cliente a servidor: hermano elegido. */
    public record Eleccion(int hermano) implements CustomPacketPayload {
        public static final Type<Eleccion> TIPO = new Type<>(NueveAbismos.id("eleccion"));
        static final StreamCodec<RegistryFriendlyByteBuf, Eleccion> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Eleccion::hermano, Eleccion::new);
        @Override public Type<Eleccion> type() { return TIPO; }
    }

    /** Servidor a clientes: luz y cielo del lugar. */
    public record Cielo(int ambiente) implements CustomPacketPayload {
        public static final Type<Cielo> TIPO = new Type<>(NueveAbismos.id("cielo"));
        static final StreamCodec<RegistryFriendlyByteBuf, Cielo> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Cielo::ambiente, Cielo::new);
        @Override public Type<Cielo> type() { return TIPO; }
    }

    /** Servidor a un cliente: un empellón del viento, que se suma a lo que él ande. */
    public record Empuje(float x, float z) implements CustomPacketPayload {
        public static final Type<Empuje> TIPO = new Type<>(NueveAbismos.id("empuje"));
        static final StreamCodec<RegistryFriendlyByteBuf, Empuje> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Empuje::x, ByteBufCodecs.FLOAT, Empuje::z, Empuje::new);
        @Override public Type<Empuje> type() { return TIPO; }
    }

    /** Cliente a servidor: hacia dónde mira la cámara, que va suelta del cuerpo. */
    public record Vista(float giro) implements CustomPacketPayload {
        public static final Type<Vista> TIPO = new Type<>(NueveAbismos.id("vista"));
        static final StreamCodec<RegistryFriendlyByteBuf, Vista> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Vista::giro, Vista::new);
        @Override public Type<Vista> type() { return TIPO; }
    }

    private static final java.util.Map<ServerPlayer, Float> VISTAS = new java.util.WeakHashMap<>();
    /** Hacia dónde mira la cámara de ese jugador; si no lo ha dicho, hacia donde su cuerpo. */
    public static float vista(ServerPlayer j) { return VISTAS.getOrDefault(j, j.getYRot()); }

    public static void registrar(RegisterPayloadHandlersEvent evento) {
        var r = evento.registrar("17");
        PaquetesEscena.registrar(r);
        r.playToServer(Accion.TIPO, Accion.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) Combate.recibir(j, p);
        });
        r.playToServer(Enganche.TIPO, Enganche.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) Combate.enganchar(j, p.raiz());
        });
        r.playToServer(Eleccion.TIPO, Eleccion.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) Partida.elegir(j, Hermano.de(p.hermano()));
        });
        r.playToServer(Saltar.TIPO, Saltar.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j) Partida.saltar(j);
        });
        r.playToServer(Vista.TIPO, Vista.CODEC, (p, c) -> {
            if (c.player() instanceof ServerPlayer j && Float.isFinite(p.giro())) VISTAS.put(j, p.giro());
        });
        r.playToClient(Espera.TIPO, Espera.CODEC, (p, c) -> alRecibirEspera.accept(p));
        r.playToClient(Caido.TIPO, Caido.CODEC, (p, c) -> alRecibirCaido.accept(p));
        r.playToClient(Gancho.TIPO, Gancho.CODEC, (p, c) -> alRecibirGancho.accept(p));
        r.playToClient(Reglas.TIPO, Reglas.CODEC, (p, c) -> alRecibirReglas.accept(p));
        r.playToClient(Cielo.TIPO, Cielo.CODEC, (p, c) -> alRecibirCielo.accept(p));
        r.playToClient(Guardado.TIPO, Guardado.CODEC, (p, c) -> alGuardar.run());
        r.playToClient(Elegir.TIPO, Elegir.CODEC, (p, c) -> alRecibirElegir.accept(p));
        r.playToClient(Estado.TIPO, Estado.CODEC, (p, c) -> alRecibirEstado.accept(p));
        r.playToClient(Furia.TIPO, Furia.CODEC, (p, c) -> alRecibirFuria.accept(p));
        r.playToClient(Magia.TIPO, Magia.CODEC, (p, c) -> alRecibirMagia.accept(p));
        r.playToClient(Efecto.TIPO, Efecto.CODEC, (p, c) -> Efecto.alRecibir.accept(p));
        r.playToClient(Empuje.TIPO, Empuje.CODEC, (p, c) -> c.player().push(p.x(), 0, p.z()));
        r.playToClient(Impacto.TIPO, Impacto.CODEC, (p, c) -> alRecibirImpacto.accept(p));
    }

    public static void enviar(ServerPlayer j, CustomPacketPayload paquete) {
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
