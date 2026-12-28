package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Piedra;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** El pedazo de lápida que lanza el Cantero, dando vueltas en el aire. */
final class PiedraRenderer extends EntityRenderer<Piedra> {
    private static final class Pedazo extends EnemigoModelo<EnemigoAbismo> {
        Pedazo(ResourceManager recursos) { super("piedra", recursos); }

        @Override public void setupAnim(EnemigoAbismo e, float paso, float fuerza, float edad, float giro, float inclinacion) {}
    }

    private final Pedazo modelo;

    PiedraRenderer(EntityRendererProvider.Context c) {
        super(c);
        modelo = new Pedazo(c.getResourceManager());
    }

    @Override
    public void render(Piedra e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float t = e.tickCount + parcial;
        pose.pushPose();
        if (e.desprendida()) pose.scale(2.6F, 2.6F, 2.6F);
        pose.mulPose(Axis.YP.rotationDegrees(t * 14));
        pose.mulPose(Axis.XP.rotationDegrees(t * (e.devuelta() ? -46 : 31)));
        // el dibujo cuelga del suelo del modelo, un bloque y medio más abajo
        pose.translate(0, -1.5F, 0);
        modelo.renderToBuffer(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(modelo.textura)), luz, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e, giro, parcial, pose, buffer, luz);
    }

    @Override public ResourceLocation getTextureLocation(Piedra e) { return modelo.textura; }
}
