package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MarcadorAlmas(List<Entrada> entradas) implements CustomPacketPayload {
    /** Último marcador recibido. Solo lo usa el cliente. */
    public static volatile List<Entrada> actual = List.of();

    public static final Type<MarcadorAlmas> TIPO = new Type<>(NueveAbismos.id("marcador_almas"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MarcadorAlmas> CODEC = StreamCodec.composite(
            Entrada.CODEC.apply(ByteBufCodecs.list()), MarcadorAlmas::entradas, MarcadorAlmas::new);

    @Override
    public Type<MarcadorAlmas> type() { return TIPO; }

    public record Entrada(UUID id, String nombre, int almas) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entrada> CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Entrada::id,
                ByteBufCodecs.STRING_UTF8, Entrada::nombre,
                ByteBufCodecs.VAR_INT, Entrada::almas,
                Entrada::new);
    }
}
