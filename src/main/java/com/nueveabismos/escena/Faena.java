package com.nueveabismos.escena;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Algo que un hermano puede hacer en un sitio con una tecla, sin entrar en una escena.
 * {@code marcada}: se señala desde lejos; si no, solo se descubre al acercarse.
 */
public record Faena(Vec3 donde, float radio, Paso.Boton boton, Component texto, boolean marcada, Consumer<ServerPlayer> alPulsar) {
    public boolean alcanza(ServerPlayer j) { return j.position().subtract(donde).horizontalDistance() <= radio && Math.abs(j.getY() - donde.y) < 4; }
}
