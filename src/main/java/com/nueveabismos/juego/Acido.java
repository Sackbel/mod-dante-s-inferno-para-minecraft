package com.nueveabismos.juego;

import com.nueveabismos.combate.Caidos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Quema a los hermanos mientras lo pisan; a los de allí no les hace nada. */
public final class Acido extends Liquido {
    public static final int CADA = 14;
    private static final float DANO = 2;

    /** El que sube y baja no alumbra: recalcular la luz de media sala de golpe cuesta demasiado. */
    public static final BooleanProperty MAREA = BooleanProperty.create("marea");

    public Acido(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(MAREA, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> e) { e.add(MAREA); }

    @Override
    protected void entityInside(BlockState s, Level m, BlockPos p, Entity e) {
        // solo cuenta el bloque de los pies, o quemaría una vez por cada uno que toca
        if (e instanceof ServerPlayer j && j.tickCount % CADA == 0 && j.blockPosition().equals(p) && !Caidos.caido(j)) j.hurt(j.damageSources().generic(), DANO);
    }
}
