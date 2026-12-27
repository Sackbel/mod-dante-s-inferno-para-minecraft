package com.nueveabismos.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.client.AnimacionJugador;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
abstract class JugadorRendererMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("TAIL"))
    private void nueveabismos$girar(AbstractClientPlayer j, PoseStack pose, float edad, float giro, float parcial,
                                    float escala, CallbackInfo ci) {
        AnimacionJugador.girarCuerpo(j, pose, edad);
    }
}
