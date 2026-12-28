package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.entidad.SegadoraLanzada;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** La guadaña gira tumbada mientras vuela y queda clavada en diagonal. */
public class SegadoraLanzadaRenderer extends EntityRenderer<SegadoraLanzada> {
    private final ItemRenderer objetos;
    private final ItemStack[] formas = {Mejora.muestra(Arma.SEGADORA, 1), Mejora.muestra(Arma.SEGADORA, 2), Mejora.muestra(Arma.SEGADORA, 3)};

    public SegadoraLanzadaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        objetos = contexto.getItemRenderer();
    }

    @Override
    public void render(SegadoraLanzada e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        if (e.estado() == SegadoraLanzada.CLAVADA) {
            pose.mulPose(Axis.YP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(-35));
        } else {
            pose.mulPose(Axis.XP.rotationDegrees(80));
            pose.mulPose(Axis.ZP.rotationDegrees((e.tickCount + parcial) * 55));
        }
        pose.scale(0.9F, 0.9F, 0.9F);
        objetos.renderStatic(formas[Mth.clamp(e.forma() - 1, 0, 2)], ItemDisplayContext.NONE, luz, OverlayTexture.NO_OVERLAY, pose, buffer, e.level(), e.getId());
        pose.popPose();
        super.render(e, giro, parcial, pose, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(SegadoraLanzada e) { return InventoryMenu.BLOCK_ATLAS; }
}
