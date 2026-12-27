package com.nueveabismos.mixin;

import com.nueveabismos.client.Camara;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MouseHandler.class)
abstract class RatonMixin {
    /** Con la cámara libre, el ratón gira la cámara y no al personaje. */
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void nueveabismos$girar(LocalPlayer j, double x, double y) {
        if (Camara.libre()) Camara.girar(x, y);
        else j.turn(x, y);
    }
}
