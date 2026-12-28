package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.Proyectil;
import com.nueveabismos.entidad.Proyectil.Clase;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Las ánimas miran siempre a la cámara; el filo de la Segadora vuela tumbado y las flechas son dos planos cruzados que apuntan hacia donde vuelan. */
public class ProyectilRenderer extends EntityRenderer<Proyectil> {
    private static final ResourceLocation ANIMA = NueveAbismos.id("textures/entity/anima.png"), FLECHA = NueveAbismos.id("textures/entity/flecha.png"),
            FILO = NueveAbismos.id("textures/entity/filo.png");

    public ProyectilRenderer(EntityRendererProvider.Context contexto) { super(contexto); }

    @Override
    public void render(Proyectil e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        Clase c = e.clase();
        VertexConsumer v = buffer.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(e)));
        pose.pushPose();
        pose.translate(0, e.getBbHeight() / 2, 0);
        if (c == Clase.FILO) {
            // tumbada y algo ladeada, con el corte por delante
            pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(parcial, e.yRotO, e.getYRot())));
            pose.mulPose(Axis.ZP.rotationDegrees(18));
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            cara(v, pose, -1.25F, 0.8F);
        } else if (c.esAnima()) {
            pose.mulPose(entityRenderDispatcher.cameraOrientation());
            float r = (c == Clase.ANIMA_GRANDE ? 0.75F : 0.32F) * (1 + 0.12F * Mth.sin((e.tickCount + parcial) * 0.9F));
            cara(v, pose, -r, r);
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(parcial, e.yRotO, e.getYRot())));
            pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(parcial, e.xRotO, e.getXRot())));
            // el dibujo va a lo largo de X y la flecha vuela hacia +Z
            pose.mulPose(Axis.YP.rotationDegrees(-90));
            pose.mulPose(Axis.XP.rotationDegrees(45));
            float largo = c == Clase.FLECHA ? 0.55F : 0.75F, r = c == Clase.FLECHA ? 0.16F : 0.24F;
            for (int i = 0; i < 2; i++) {
                cara(v, pose, -largo, r);
                pose.mulPose(Axis.XP.rotationDegrees(90));
            }
        }
        pose.popPose();
        super.render(e, giro, parcial, pose, buffer, luz);
    }

    /** Plano visible por los dos lados. */
    private static void cara(VertexConsumer v, PoseStack pose, float x, float y) {
        punto(v, pose, x, -y, 0, 1);
        punto(v, pose, -x, -y, 1, 1);
        punto(v, pose, -x, y, 1, 0);
        punto(v, pose, x, y, 0, 0);
    }

    private static void punto(VertexConsumer v, PoseStack pose, float x, float y, float u, float w) {
        v.addVertex(pose.last(), x, y, 0).setColor(-1).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 1, 0);
    }

    @Override public ResourceLocation getTextureLocation(Proyectil e) { return e.clase().esAnima() ? ANIMA : e.clase() == Clase.FILO ? FILO : FLECHA; }
}
