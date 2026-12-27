package com.nueveabismos.mixin;

import com.nueveabismos.client.AnimacionJugador;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class JugadorModeloMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void nueveabismos$pose(LivingEntity e, float paso, float fuerza, float edad, float giro, float inclinacion,
                                   CallbackInfo ci) {
        if (e instanceof Player j) AnimacionJugador.aplicar(j, (PlayerModel<?>) (Object) this, edad);
    }
}
