package com.nueveabismos.juego;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Palanca con una argolla de la que solo se puede tirar de lejos, con la Segadora. Lo que mueve lo decide el nivel. */
public final class Palanca extends Block {
    public static final BooleanProperty TIRADA = BooleanProperty.create("tirada");
    private static final VoxelShape FORMA = Block.box(3, 0, 3, 13, 24, 13);

    public Palanca(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(TIRADA, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> e) { e.add(TIRADA); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) { return FORMA; }
}
