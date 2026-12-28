package com.nueveabismos.juego;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Atrezo de un solo bloque, aunque se vea mayor, que mira hacia un lado y tiene cuatro variantes. */
public final class Estampa extends HorizontalDirectionalBlock {
    public static final IntegerProperty TIPO = IntegerProperty.create("tipo", 0, 3);
    private final VoxelShape[] formas;

    /** {@code altos}: lo que ocupa cada variante, en dieciseisavos; con más de 16 no se puede subir a ella. */
    public Estampa(Properties p, int... altos) {
        super(p);
        formas = new VoxelShape[4];
        for (int i = 0; i < 4; i++) formas[i] = Block.box(1, 0, 1, 15, altos[i % altos.length], 15);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TIPO, 0));
    }

    /** Vuelta hacia ese lado y con esa variante. */
    public BlockState de(Direction hacia, int tipo) { return defaultBlockState().setValue(FACING, hacia).setValue(TIPO, tipo); }

    @Override protected MapCodec<Estampa> codec() { return simpleCodec(p -> new Estampa(p, 16)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> e) { e.add(FACING, TIPO); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) { return formas == null ? Block.box(1, 0, 1, 15, 16, 15) : formas[s.getValue(TIPO)]; }
}
