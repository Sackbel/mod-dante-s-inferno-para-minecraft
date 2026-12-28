package com.nueveabismos.juego;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Altar de ánimas: aquí se gastan las almas en mejoras. */
public class Altar extends Block {
    public Altar(Properties p) { super(p); }

    @Override
    public void animateTick(BlockState s, Level mundo, BlockPos p, RandomSource azar) {
        for (int i = 0; i < 2; i++) {
            mundo.addParticle(azar.nextInt(4) == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME,
                    p.getX() + 0.5 + (azar.nextDouble() - 0.5) * 0.5, p.getY() + 1.05, p.getZ() + 0.5 + (azar.nextDouble() - 0.5) * 0.5, 0, 0.03, 0);
        }
    }
}
