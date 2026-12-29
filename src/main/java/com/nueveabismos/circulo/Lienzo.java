package com.nueveabismos.circulo;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Todo un círculo en memoria, relativo a su origen: así se comprueba sin mundo y luego se pasa a él poco a poco. */
final class Lienzo {
    private static final BlockState AIRE = Blocks.AIR.defaultBlockState();
    private final Long2ObjectOpenHashMap<BlockState> bloques = new Long2ObjectOpenHashMap<>();

    /** Agua por la que no se anda aunque tenga fondo. */
    final it.unimi.dsi.fastutil.longs.LongOpenHashSet profundas = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();

    BlockState en(int x, int y, int z) { return bloques.getOrDefault(BlockPos.asLong(x, y, z), AIRE); }
    BlockState en(long p) { return bloques.getOrDefault(p, AIRE); }
    /** El aire también se apunta: puede que en el mundo guardado haya otra cosa. */
    void poner(long p, BlockState s) { bloques.put(p, s); }
    void poner(int x, int y, int z, BlockState s) { bloques.put(BlockPos.asLong(x, y, z), s); }
    void quitar(int x, int y, int z) { bloques.remove(BlockPos.asLong(x, y, z)); }
    int cuantos() { return bloques.size(); }

    /** Hasta dónde llega lo que choca de ese bloque: 0 si se atraviesa, 1.5 una valla. */
    static double alto(BlockState s) {
        if (s.isAir()) return 0;
        VoxelShape v = s.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
        return v.isEmpty() ? 0 : v.max(Direction.Axis.Y);
    }

    /** Agua negra sin fondo que pisar: quien cae en ella se hunde, aunque muy abajo haya otra cosa. */
    boolean honda(int x, int y, int z) {
        if (!agua(en(x, y, z))) return false;
        if (profundas.contains(BlockPos.asLong(x, y, z))) return true;
        while (agua(en(x, y, z))) y--;
        return alto(en(x, y, z)) == 0;
    }

    private static boolean agua(BlockState s) { return s.is(com.nueveabismos.Registros.AGUANEGRA.get()) || s.is(com.nueveabismos.Registros.CORRIENTE.get()) || s.is(com.nueveabismos.Registros.HIRVIENTE.get()); }

    /** Une vallas, muretes y cristaleras con lo que tienen al lado. */
    void unir() {
        LongArrayList sueltos = new LongArrayList();
        bloques.forEach((p, s) -> { if (s.getBlock() instanceof CrossCollisionBlock || s.getBlock() instanceof WallBlock) sueltos.add((long) p); });
        for (long p : sueltos) {
            int x = BlockPos.getX(p), y = BlockPos.getY(p), z = BlockPos.getZ(p);
            BlockState s = en(p);
            boolean[] une = new boolean[4];
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockState o = en(x + d.getStepX(), y, z + d.getStepZ());
                boolean si = o.getBlock().getClass() == s.getBlock().getClass() || o.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                une[d.get2DDataValue()] = si;
                if (s.getBlock() instanceof CrossCollisionBlock) s = s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), si);
                else s = s.setValue(switch (d) { case NORTH -> WallBlock.NORTH_WALL; case SOUTH -> WallBlock.SOUTH_WALL; case EAST -> WallBlock.EAST_WALL; default -> WallBlock.WEST_WALL; },
                        si ? WallSide.LOW : WallSide.NONE);
            }
            boolean recto = une[0] == une[2] && une[1] == une[3] && une[0] != une[1];
            if (s.getBlock() instanceof WallBlock) s = s.setValue(WallBlock.UP, !recto || !en(x, y + 1, z).isAir());
            bloques.put(p, s);
        }
    }

    /** Lo reparte por trozos de mundo de 16 por 16. */
    Long2ObjectOpenHashMap<LongArrayList> trozos(BlockPos origen) {
        Long2ObjectOpenHashMap<LongArrayList> r = new Long2ObjectOpenHashMap<>();
        for (long p : bloques.keySet()) r.computeIfAbsent(trozo(origen, BlockPos.getX(p), BlockPos.getZ(p)), k -> new LongArrayList()).add(p);
        return r;
    }

    static long trozo(BlockPos origen, int x, int z) { return net.minecraft.world.level.ChunkPos.asLong(origen.getX() + x >> 4, origen.getZ() + z >> 4); }

    void todos(BiConsumer<Long, BlockState> que) { bloques.forEach(que); }
}
