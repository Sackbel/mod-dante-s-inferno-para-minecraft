package com.nueveabismos.juego;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Brasero que prende una flecha de ceniza y se apaga al rato. La lógica está en {@link NivelDos}. */
public final class Brasero extends Block {
    public static final BooleanProperty ENCENDIDO = BooleanProperty.create("encendido");

    public Brasero(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(ENCENDIDO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> e) { e.add(ENCENDIDO); }
}
