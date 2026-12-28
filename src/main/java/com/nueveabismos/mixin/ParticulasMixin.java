package com.nueveabismos.mixin;

import com.nueveabismos.client.Efectos;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
abstract class ParticulasMixin {
    /** Dentro del juego, las partículas de Minecraft dejan paso a los efectos propios. */
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void nueveabismos$sustituir(ParticleOptions que, double x, double y, double z, double vx, double vy, double vz,
                                        CallbackInfoReturnable<Particle> ci) {
        if (Efectos.sustituir(que, x, y, z, vx, vy, vz)) ci.setReturnValue(null);
    }
}
