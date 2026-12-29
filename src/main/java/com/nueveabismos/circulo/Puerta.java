package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que cierra un camino, o un puente que aparece y desaparece. Abierta siempre quiere decir que se puede pasar. */
final class Puerta {
    enum Tipo { REJA, ZARZA, ROCA, ATAUDES, CAJONES, SEBO, DIENTES, CARNE, PUENTE, TABLERO, ORO }

    final String id;
    final Tipo tipo;
    /** Como está antes de que nadie la toque. */
    final boolean deEntrada;
    final LongArrayList celdas = new LongArrayList();

    Puerta(String id, Tipo tipo, boolean deEntrada) {
        this.id = id;
        this.tipo = tipo;
        this.deEntrada = deEntrada;
    }

    BlockState bloque(boolean abierta) {
        return (switch (tipo) {
            case PUENTE -> abierta ? Registros.PUENTE.get() : Blocks.AIR;
            case TABLERO -> abierta ? Blocks.DARK_OAK_PLANKS : Blocks.AIR;
            case REJA -> abierta ? Blocks.AIR : Registros.REJA.get();
            case ZARZA -> abierta ? Blocks.AIR : Registros.ZARZA.get();
            case ATAUDES -> abierta ? Blocks.AIR : Registros.ATAUDES.get();
            case CAJONES -> abierta ? Blocks.AIR : Registros.CAJONES.get();
            case SEBO -> abierta ? Blocks.AIR : Registros.SEBO.get();
            case DIENTES -> abierta ? Blocks.AIR : Registros.MUELA.get();
            case CARNE -> abierta ? Blocks.AIR : Registros.MUCOSA.get();
            case ORO -> abierta ? Blocks.AIR : Registros.ORONEGRO.get();
            case ROCA -> abierta ? Blocks.AIR : Blocks.COBBLED_DEEPSLATE;
        }).defaultBlockState();
    }
}
