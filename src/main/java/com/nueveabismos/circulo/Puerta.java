package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.function.BiConsumer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que cierra un camino, o un puente que aparece y desaparece. Abierta siempre quiere decir que se puede pasar. */
final class Puerta {
    enum Tipo { REJA, ZARZA, ROCA, ATAUDES, CAJONES, SEBO, DIENTES, CARNE, PUENTE, TABLERO, ORO, MURO, COLUMNA, AGUA, SELLO, CERA, MADERA, CUAJO, RAMA, FILA, TELON, CRISTAL, HIELO, DECORADO }

    final String id;
    final Tipo tipo;
    /** Como está antes de que nadie la toque. */
    final boolean deEntrada;
    final LongArrayList celdas = new LongArrayList();
    /** Solo si es una columna que se echa abajo. */
    Columna columna;
    /** Solo si es un decorado: lo que hay en cada celda antes de ponerlo, y puesto. */
    java.util.Map<Long, BlockState> quitado, puesto;

    Puerta(String id, Tipo tipo, boolean deEntrada) {
        this.id = id;
        this.tipo = tipo;
        this.deEntrada = deEntrada;
    }

    /** Lo que hay en cada celda suya, abierta o cerrada. */
    void cada(boolean abierta, BiConsumer<Long, BlockState> que) {
        if (puesto != null) {
            (abierta ? puesto : quitado).forEach(que);
            return;
        }
        if (columna == null) {
            for (long c : celdas) que.accept(c, bloque(abierta));
            return;
        }
        columna.pie.forEach((p, s) -> que.accept(p, abierta ? Blocks.AIR.defaultBlockState() : s));
        (abierta ? columna.tendida : columna.antes).forEach(que);
    }

    /** Las derriba el Badajo. */
    boolean seDerriba() { return tipo == Tipo.MURO || tipo == Tipo.COLUMNA; }

    /** Con lo que está hecha: de una columna, solo la base. */
    BlockState bloque(boolean abierta) {
        // gente hombro con hombro: una sola celda de alto
        if (tipo == Tipo.FILA) return abierta ? Blocks.AIR.defaultBlockState() : Registros.BATALLADOR.get().de(net.minecraft.core.Direction.NORTH, 3);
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
            case MURO, COLUMNA -> abierta ? Blocks.AIR : Registros.AGRIETADO.get();
            case AGUA -> abierta ? Blocks.AIR : Registros.AGUANEGRA.get();
            case SELLO -> abierta ? Blocks.AIR : Registros.SELLO.get();
            case CERA -> abierta ? Blocks.AIR : Registros.CERA.get();
            case CUAJO -> abierta ? Registros.COSTRA.get() : Registros.HIRVIENTE.get();
            case RAMA -> abierta ? Blocks.AIR : Registros.RAMA.get();
            case MADERA -> abierta ? Blocks.AIR : Blocks.DARK_OAK_PLANKS;
            case TELON -> abierta ? Blocks.AIR : Registros.TELON.get();
            // tan limpio que no se ve: lo dicen el marco y las bombillas
            case HIELO -> abierta ? Blocks.AIR : Registros.HIELO_CLARO.get();
            case CRISTAL -> abierta ? Blocks.AIR : Blocks.BARRIER;
            case FILA, DECORADO -> throw new IllegalStateException();
            case ROCA -> abierta ? Blocks.AIR : Blocks.COBBLED_DEEPSLATE;
        }).defaultBlockState();
    }
}
