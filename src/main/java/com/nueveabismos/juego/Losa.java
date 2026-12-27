package com.nueveabismos.juego;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Losa del suelo que se ilumina mientras alguien la pisa. La lógica está en {@link Nivel}. */
public final class Losa extends Block {
    public static final BooleanProperty PULSADA = BooleanProperty.create("pulsada");

    public Losa(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PULSADA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> e) { e.add(PULSADA); }
}
