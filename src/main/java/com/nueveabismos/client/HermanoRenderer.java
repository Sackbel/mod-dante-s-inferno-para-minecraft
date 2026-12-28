package com.nueveabismos.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/** Dibuja a David o a Daniel en lugar del personaje de Minecraft. */
final class HermanoRenderer extends PlayerRenderer {
    private static final EnumMap<Hermano, HermanoRenderer> TODOS = new EnumMap<>(Hermano.class);
    /** Fuera de una partida nadie elige hermano, pero las armas son solo de uno. */
    private static final Map<Integer, Hermano> VISTOS = new HashMap<>();

    private HermanoRenderer(EntityRendererProvider.Context c, Hermano h) {
        super(c, false);
        model = new HermanoModelo(h, c.getResourceManager());
        layers.clear();
        addLayer(new PlayerItemInHandLayer<>(this, c.getItemInHandRenderer()));
    }

    static void crear(EntityRenderersEvent.AddLayers e) {
        for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) TODOS.put(h, new HermanoRenderer(e.getContext(), h));
    }

    static void limpiar() { VISTOS.clear(); }

    static Hermano de(Player j) {
        if (Hermano.de(j) != Hermano.NINGUNO) return Hermano.de(j);
        Arma a = Arma.de(j);
        if (a != null) VISTOS.put(j.getId(), Hermano.CAMPANERO.puedeUsar(a) ? Hermano.CAMPANERO : Hermano.SEPULTURERO);
        return VISTOS.get(j.getId());
    }

    static void sustituir(RenderPlayerEvent.Pre e) {
        if (e.getRenderer() instanceof HermanoRenderer || !(e.getEntity() instanceof AbstractClientPlayer j)) return;
        HermanoRenderer r = TODOS.get(de(j) == null ? Hermano.NINGUNO : de(j));
        if (r == null || j.isSpectator()) return;
        e.setCanceled(true);
        r.render(j, j.getYRot(), e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight());
    }

    /** Al agacharse, Minecraft baja el cuerpo entero; aquí se doblan las rodillas. */
    @Override public Vec3 getRenderOffset(AbstractClientPlayer j, float parcial) { return Vec3.ZERO; }

    @Override public ResourceLocation getTextureLocation(AbstractClientPlayer j) { return ((HermanoModelo) model).textura; }

    @Override
    protected RenderType getRenderType(AbstractClientPlayer j, boolean visible, boolean fantasma, boolean contorno) {
        return visible ? RenderType.entityCutoutNoCull(getTextureLocation(j)) : super.getRenderType(j, visible, fantasma, contorno);
    }

    /**
     * En una pantalla, sin jugador. {@code x, y}: entre los pies.
     * @param escala píxeles por bloque
     */
    static void enPantalla(GuiGraphics g, Esqueleto e, Esqueleto.Datos d, ItemStack arma, float x, float y, float escala, float giro) {
        HermanoRenderer r = TODOS.get(d.hermano);
        if (r == null) return;
        HermanoModelo m = (HermanoModelo) r.model;
        e.resolver(d, m);
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y - 1.5F * escala, 150);
        pose.scale(escala, escala, -escala);
        pose.mulPose(Axis.YP.rotationDegrees(giro));
        g.flush();
        Lighting.setupForEntityInInventory();
        m.renderToBuffer(pose, g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(m.textura)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        if (!arma.isEmpty()) {
            m.translateToHand(HumanoidArm.RIGHT, pose);
            pose.mulPose(Axis.XP.rotationDegrees(-90));
            pose.mulPose(Axis.YP.rotationDegrees(180));
            pose.translate(1 / 16F, 0.125F, -0.625F);
            e.girarArma(d.arma, pose);
            Minecraft mc = Minecraft.getInstance();
            mc.getItemRenderer().renderStatic(arma, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, g.bufferSource(), null, 0);
        }
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
