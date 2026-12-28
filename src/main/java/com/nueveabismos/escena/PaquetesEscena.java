package com.nueveabismos.escena;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Gesto;
import com.nueveabismos.escena.Paso.Modo;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Mensajes de las escenas. El servidor manda cada paso una vez; el cliente lo dibuja solo y devuelve lo que se pulsa. */
public final class PaquetesEscena {
    private PaquetesEscena() {}

    /** Los pone el cliente. */
    public interface Receptor {
        void cuadro(Cuadro p);
        void avance(Avance p);
        void votos(Votos p);
        void resultado(Resultado p);
        void pausa(boolean si);
        void fin();
        void aviso(Aviso p);
        void habla(Habla p);
        void faena(Tajo p);
    }
    public static Receptor receptor;

    private static final StreamCodec<RegistryFriendlyByteBuf, Vec3> PUNTO = StreamCodec.of(
            (b, v) -> { b.writeDouble(v.x); b.writeDouble(v.y); b.writeDouble(v.z); }, b -> new Vec3(b.readDouble(), b.readDouble(), b.readDouble()));
    private static final StreamCodec<RegistryFriendlyByteBuf, Vista.Plano> PLANO = StreamCodec.composite(
            PUNTO, Vista.Plano::ojo, PUNTO, Vista.Plano::mira, PUNTO, Vista.Plano::ojoFin, PUNTO, Vista.Plano::miraFin,
            ByteBufCodecs.VAR_INT, Vista.Plano::entidad, ByteBufCodecs.FLOAT, Vista.Plano::campo, Vista.Plano::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, Vista.Linea> LINEA = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Vista.Linea::desde, ByteBufCodecs.VAR_INT, Vista.Linea::ticks,
            ComponentSerialization.STREAM_CODEC, Vista.Linea::quien, ComponentSerialization.STREAM_CODEC, Vista.Linea::texto, Vista.Linea::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, Vista> VISTA = StreamCodec.composite(
            ByteBufCodecs.optional(PLANO), Vista::plano, LINEA.apply(ByteBufCodecs.list()), Vista::lineas,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), Vista::imagen, ByteBufCodecs.optional(ComponentSerialization.STREAM_CODEC), Vista::titulo, Vista::new);

    /** Botón que sale en pantalla. {@code oculto}: el que solo ve el otro. */
    public record Tecla(Hermano quien, boolean tuyo, Boton boton, Gesto gesto, int meta, boolean oculto) {
        static final StreamCodec<RegistryFriendlyByteBuf, Tecla> CODEC = StreamCodec.of((b, k) -> {
            b.writeByte(k.quien.ordinal());
            b.writeBoolean(k.tuyo);
            // el oculto ni siquiera viaja: el jugador tiene que preguntarlo
            b.writeByte(k.oculto ? 0 : k.boton.ordinal());
            b.writeByte(k.gesto.ordinal());
            b.writeVarInt(k.meta);
            b.writeBoolean(k.oculto);
        }, b -> new Tecla(Hermano.de(b.readByte()), b.readBoolean(), Boton.TODOS[Math.floorMod(b.readByte(), Boton.TODOS.length)],
                Gesto.TODOS[Math.floorMod(b.readByte(), Gesto.TODOS.length)], b.readVarInt(), b.readBoolean()));
    }

    /** Sin opciones, solo se oye la pregunta. */
    public record Duda(Modo modo, Component pregunta, List<Component> opciones) {
        static final StreamCodec<RegistryFriendlyByteBuf, Duda> CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> Modo.TODOS[Math.floorMod(i, Modo.TODOS.length)], Modo::ordinal), Duda::modo,
                ComponentSerialization.STREAM_CODEC, Duda::pregunta, ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), Duda::opciones, Duda::new);
    }

    /** Servidor a cada jugador: empieza un paso. {@code ticks} es 0 si no hay límite. */
    public record Cuadro(int numero, int ticks, Vista vista, int aparece, int desvanece, boolean saltable, boolean juntos, List<Tecla> teclas, Optional<Duda> duda)
            implements CustomPacketPayload {
        public static final Type<Cuadro> TIPO = new Type<>(NueveAbismos.id("escena"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cuadro> CODEC = StreamCodec.of((b, p) -> {
            b.writeVarInt(p.numero);
            b.writeVarInt(p.ticks);
            VISTA.encode(b, p.vista);
            b.writeVarInt(p.aparece);
            b.writeVarInt(p.desvanece);
            b.writeBoolean(p.saltable);
            b.writeBoolean(p.juntos);
            Tecla.CODEC.apply(ByteBufCodecs.list()).encode(b, p.teclas);
            ByteBufCodecs.optional(Duda.CODEC).encode(b, p.duda);
        }, b -> new Cuadro(b.readVarInt(), b.readVarInt(), VISTA.decode(b), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean(),
                Tecla.CODEC.apply(ByteBufCodecs.list()).decode(b), ByteBufCodecs.optional(Duda.CODEC).decode(b)));
        @Override public Type<Cuadro> type() { return TIPO; }
    }

    /** Cuánto lleva cada uno del botón en curso, o de saltar la escena, de 0 a 1. */
    public record Avance(int numero, float mio, float suyo) implements CustomPacketPayload {
        public static final Type<Avance> TIPO = new Type<>(NueveAbismos.id("escena_avance"));
        static final StreamCodec<RegistryFriendlyByteBuf, Avance> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Avance::numero, ByteBufCodecs.FLOAT, Avance::mio, ByteBufCodecs.FLOAT, Avance::suyo, Avance::new);
        @Override public Type<Avance> type() { return TIPO; }
    }

    public record Votos(int numero, int mio, int suyo, boolean cerrado) implements CustomPacketPayload {
        public static final int NADA = -1, OCULTO = -2;
        public static final Type<Votos> TIPO = new Type<>(NueveAbismos.id("escena_votos"));
        static final StreamCodec<RegistryFriendlyByteBuf, Votos> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Votos::numero, ByteBufCodecs.INT, Votos::mio, ByteBufCodecs.INT, Votos::suyo, ByteBufCodecs.BOOL, Votos::cerrado, Votos::new);
        @Override public Type<Votos> type() { return TIPO; }
    }

    public record Resultado(int numero, boolean bien) implements CustomPacketPayload {
        public static final Type<Resultado> TIPO = new Type<>(NueveAbismos.id("escena_resultado"));
        static final StreamCodec<RegistryFriendlyByteBuf, Resultado> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Resultado::numero, ByteBufCodecs.BOOL, Resultado::bien, Resultado::new);
        @Override public Type<Resultado> type() { return TIPO; }
    }

    /** Se espera a que el otro vuelva a responder. */
    public record Pausa(boolean si) implements CustomPacketPayload {
        public static final Type<Pausa> TIPO = new Type<>(NueveAbismos.id("escena_pausa"));
        static final StreamCodec<RegistryFriendlyByteBuf, Pausa> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Pausa::si, Pausa::new);
        @Override public Type<Pausa> type() { return TIPO; }
    }

    public record Fin() implements CustomPacketPayload {
        public static final Type<Fin> TIPO = new Type<>(NueveAbismos.id("escena_fin"));
        static final StreamCodec<RegistryFriendlyByteBuf, Fin> CODEC = StreamCodec.unit(new Fin());
        @Override public Type<Fin> type() { return TIPO; }
    }

    /** Hay una escena esperando ahí. {@code yo} y {@code otro}: quién ha pulsado ya. */
    public record Aviso(boolean abierto, Vec3 donde, float radio, boolean yo, boolean otro) implements CustomPacketPayload {
        public static final Type<Aviso> TIPO = new Type<>(NueveAbismos.id("escena_aviso"));
        static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Aviso::abierto, PUNTO, Aviso::donde, ByteBufCodecs.FLOAT, Aviso::radio, ByteBufCodecs.BOOL, Aviso::yo, ByteBufCodecs.BOOL, Aviso::otro, Aviso::new);
        @Override public Type<Aviso> type() { return TIPO; }
    }

    /** Una frase fuera de los pasos de una escena. {@code ticks} es 0 para callar. */
    public record Habla(int ticks, Component quien, Component texto) implements CustomPacketPayload {
        public static final Type<Habla> TIPO = new Type<>(NueveAbismos.id("habla"));
        static final StreamCodec<RegistryFriendlyByteBuf, Habla> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Habla::ticks, ComponentSerialization.STREAM_CODEC, Habla::quien, ComponentSerialization.STREAM_CODEC, Habla::texto, Habla::new);
        @Override public Type<Habla> type() { return TIPO; }
    }

    /** Lo que se ve de una {@link Faena}. */
    public record Tajo(boolean abierta, Vec3 donde, float radio, Boton boton, Component texto, boolean marcada) implements CustomPacketPayload {
        public static final Tajo NINGUNO = new Tajo(false, Vec3.ZERO, 0, Boton.ACCION, Component.empty(), false);
        public static final Type<Tajo> TIPO = new Type<>(NueveAbismos.id("faena"));
        static final StreamCodec<RegistryFriendlyByteBuf, Tajo> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Tajo::abierta, PUNTO, Tajo::donde, ByteBufCodecs.FLOAT, Tajo::radio,
                ByteBufCodecs.idMapper(i -> Boton.TODOS[Math.floorMod(i, Boton.TODOS.length)], Boton::ordinal), Tajo::boton, ComponentSerialization.STREAM_CODEC, Tajo::texto,
                ByteBufCodecs.BOOL, Tajo::marcada, Tajo::new);
        @Override public Type<Tajo> type() { return TIPO; }

        public static Tajo de(Faena f) { return new Tajo(true, f.donde(), f.radio(), f.boton(), f.texto(), f.marcada()); }
    }

    /** Cliente a servidor. {@code numero}: el del paso al que responde, o {@link #CITA} para el aviso. */
    public record Pulsa(int numero, Boton boton, boolean abajo) implements CustomPacketPayload {
        public static final int CITA = 0;
        public static final Type<Pulsa> TIPO = new Type<>(NueveAbismos.id("escena_pulsa"));
        static final StreamCodec<RegistryFriendlyByteBuf, Pulsa> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pulsa::numero,
                ByteBufCodecs.idMapper(i -> Boton.TODOS[Math.floorMod(i, Boton.TODOS.length)], Boton::ordinal), Pulsa::boton, ByteBufCodecs.BOOL, Pulsa::abajo, Pulsa::new);
        @Override public Type<Pulsa> type() { return TIPO; }
    }

    public record Vota(int numero, int opcion) implements CustomPacketPayload {
        public static final Type<Vota> TIPO = new Type<>(NueveAbismos.id("escena_vota"));
        static final StreamCodec<RegistryFriendlyByteBuf, Vota> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Vota::numero, ByteBufCodecs.VAR_INT, Vota::opcion, Vota::new);
        @Override public Type<Vota> type() { return TIPO; }
    }

    /** El cliente sigue ahí y dibujando. */
    public record Latido() implements CustomPacketPayload {
        public static final Type<Latido> TIPO = new Type<>(NueveAbismos.id("escena_latido"));
        static final StreamCodec<RegistryFriendlyByteBuf, Latido> CODEC = StreamCodec.unit(new Latido());
        @Override public Type<Latido> type() { return TIPO; }
    }

    private static <T extends CustomPacketPayload> void aCliente(PayloadRegistrar r, CustomPacketPayload.Type<T> tipo, StreamCodec<RegistryFriendlyByteBuf, T> codec, Consumer<T> alLlegar) {
        r.playToClient(tipo, codec, (p, c) -> { if (receptor != null) alLlegar.accept(p); });
    }

    public static void registrar(PayloadRegistrar r) {
        aCliente(r, Cuadro.TIPO, Cuadro.CODEC, p -> receptor.cuadro(p));
        aCliente(r, Avance.TIPO, Avance.CODEC, p -> receptor.avance(p));
        aCliente(r, Votos.TIPO, Votos.CODEC, p -> receptor.votos(p));
        aCliente(r, Resultado.TIPO, Resultado.CODEC, p -> receptor.resultado(p));
        aCliente(r, Pausa.TIPO, Pausa.CODEC, p -> receptor.pausa(p.si()));
        aCliente(r, Fin.TIPO, Fin.CODEC, p -> receptor.fin());
        aCliente(r, Aviso.TIPO, Aviso.CODEC, p -> receptor.aviso(p));
        aCliente(r, Habla.TIPO, Habla.CODEC, p -> receptor.habla(p));
        aCliente(r, Tajo.TIPO, Tajo.CODEC, p -> receptor.faena(p));
        r.playToServer(Pulsa.TIPO, Pulsa.CODEC, (p, c) -> { if (c.player() instanceof ServerPlayer j) Escenas.pulsar(j, p.numero(), p.boton(), p.abajo()); });
        r.playToServer(Vota.TIPO, Vota.CODEC, (p, c) -> { if (c.player() instanceof ServerPlayer j) Escenas.votar(j, p.numero(), p.opcion()); });
        r.playToServer(Latido.TIPO, Latido.CODEC, (p, c) -> { if (c.player() instanceof ServerPlayer j) Escenas.latido(j); });
    }
}
