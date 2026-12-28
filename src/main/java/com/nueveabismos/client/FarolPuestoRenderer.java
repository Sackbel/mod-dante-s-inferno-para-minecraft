package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.Registros;
import com.nueveabismos.entidad.FarolPuesto;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El Farol, de pie en el suelo. */
public class FarolPuestoRenderer extends EntityRenderer<FarolPuesto> {
    private final ItemRenderer objetos;
    private final ItemStack arma = new ItemStack(Registros.FAROL.get());

    public FarolPuestoRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        objetos = contexto.getItemRenderer();
    }

    @Override
    public void render(FarolPuesto e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        pose.scale(1.15F, 1.15F, 1.15F);
        pose.translate(0, 1, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        objetos.renderStatic(arma, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer, e.level(), e.getId());
        pose.popPose();
        super.render(e, giro, parcial, pose, buffer, luz);
    }

    @Override public ResourceLocation getTextureLocation(FarolPuesto e) { return InventoryMenu.BLOCK_ATLAS; }
}
