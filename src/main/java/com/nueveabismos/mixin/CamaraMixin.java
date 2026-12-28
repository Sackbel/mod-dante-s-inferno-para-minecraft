package com.nueveabismos.mixin;

import com.nueveabismos.client.Camara;
import com.nueveabismos.client.EscenaCliente;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CamaraMixin {
    @Shadow private Vec3 position;
    @Shadow protected abstract void setPosition(Vec3 posicion);
    @Shadow public abstract Vector3f getLeftVector();

    /** Desplaza la cámara sobre el hombro derecho sin atravesar paredes. */
    @Inject(method = "setup", at = @At("TAIL"))
    private void nueveabismos$hombro(BlockGetter nivel, Entity entidad, boolean separada, boolean invertida,
                                     float parcial, CallbackInfo ci) {
        Vec3 escena = EscenaCliente.camara(parcial);
        if (escena != null) {
            setPosition(escena);
            return;
        }
        if (!separada || invertida || !Camara.activa()) return;
        Vec3 mover = Camara.desplazamiento(new Vec3(getLeftVector()).scale(-1));
        double largo = mover.length(), margen = 0.2;
        if (largo < 0.01) return;
        Vec3 rumbo = mover.scale(1 / largo);
        HitResult choque = entidad.level().clip(new ClipContext(position, position.add(rumbo.scale(largo + margen)),
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entidad));
        double libre = choque.getType() == HitResult.Type.MISS ? largo
                : Math.max(0, choque.getLocation().distanceTo(position) - margen);
        setPosition(position.add(rumbo.scale(libre)));
    }
}
