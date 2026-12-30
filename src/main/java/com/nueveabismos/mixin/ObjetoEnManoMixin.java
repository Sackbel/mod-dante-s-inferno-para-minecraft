package com.nueveabismos.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.client.AnimacionJugador;
import com.nueveabismos.client.Efectos;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.entidad.FueraDeLaMano;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
abstract class ObjetoEnManoMixin {
    /** Mientras el arma está lanzada o en el suelo, o si el jugador ha caído, la mano se ve vacía. */
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void nueveabismos$ocultar(LivingEntity e, ItemStack objeto, ItemDisplayContext contexto, HumanoidArm brazo,
                                      PoseStack pose, MultiBufferSource buffer, int luz, CallbackInfo ci) {
        if (e instanceof Player j && brazo == j.getMainArm() && (FueraDeLaMano.es(j) || Caidos.caido(j) || AnimacionJugador.sinArmas(j))) ci.cancel();
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void nueveabismos$filo(LivingEntity e, ItemStack objeto, ItemDisplayContext contexto, HumanoidArm brazo,
                                   PoseStack pose, MultiBufferSource buffer, int luz, CallbackInfo ci) {
        if (!(e instanceof Player j) || brazo != j.getMainArm()) return;
        AnimacionJugador.girarArma(j, pose);
        Efectos.filo(j, objeto, pose);
    }
}
