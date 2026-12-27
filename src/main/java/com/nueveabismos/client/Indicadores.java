package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.entidad.EnemigoAbismo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Barras de vida y aguante, marca del enemigo fijado y destello que anuncia cada ataque. */
final class Indicadores {
    private static final int BLANCO = 0xFFF4F1E6, ROJO = 0xFFE5352B, VERDE_ALMA = 0xFF8FE3D0, AMBAR = 0xFFFFB02E;

    private Indicadores() {}

    static void dibujar(RenderLivingEvent.Post<?, ?> e) {
        LivingEntity o = e.getEntity();
        Minecraft mc = Minecraft.getInstance();
        boolean fijado = o == Fijado.objetivo();
        EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
        if (!o.isAlive() || mc.player == null || mc.options.hideGui || !fijado && enemigo == null) return;
        PoseStack pose = e.getPoseStack();
        MultiBufferSource buffer = e.getMultiBufferSource();

        pose.pushPose();
        pose.translate(0, o.getBbHeight() + 0.45, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.025F, -0.025F, 0.025F);
        boolean rematable = enemigo != null && enemigo.sePuedeRematar();
        if (enemigo != null && o.distanceToSqr(mc.player) < 24 * 24
                && (fijado || o.getHealth() < o.getMaxHealth() || enemigo.aguante() < 1)) {
            rect(pose, buffer, -21, -1, 21, 7, 0, 0xB0101418);
            rect(pose, buffer, -20, 0, -20 + 40 * o.getHealth() / o.getMaxHealth(), 3, 0.3F, 0xFFB3392F);
            rect(pose, buffer, -20, 4, -20 + 40 * (rematable ? 1 : enemigo.aguante()), 6, 0.3F, rematable ? VERDE_ALMA : 0xFFD9C27A);
        }
        if (rematable && o.distanceTo(mc.player) < Combate.ALCANCE_REMATE) {
            Component t = Component.translatable("hud.nueveabismos.rematar", Controles.PESADO.getTranslatedKeyMessage());
float mitad = mc.font.width(t) / 2F;
            rect(pose, buffer, -mitad - 3, -15, mitad + 3, -3, 0, 0xD0101418);
            pose.translate(0, 0, 0.6F);
            mc.font.drawInBatch(t, -mitad, -13, VERDE_ALMA, false, pose.last().pose(), buffer,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        }
        pose.popPose();

        if (fijado) rombo(mc, pose, buffer, o.getBbHeight() * 0.6F, o.getBbWidth() * 0.5F + 0.35F, 0.11F, AMBAR);
        if (enemigo != null && enemigo.estaAtacando()) {
            float falta = enemigo.ticksAviso(enemigo.accion()) - enemigo.tiempoAccion() - e.getPartialTick();
            if (falta > 0 && falta < 10) {
                float f = Mth.sin((1 - falta / 10) * Mth.PI);
                destello(mc, pose, buffer, o.getBbHeight() * 0.92F, 0.25F + 0.5F * f, enemigo.atacaImparable() ? ROJO : BLANCO);
            }
        }
    }

    private static void rombo(Minecraft mc, PoseStack pose, MultiBufferSource b, float alto, float cerca, float r, int color) {
        pose.pushPose();
        pose.translate(0, alto, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.translate(0, 0, cerca);
        cuad(pose, b, 0, -r * 1.6F, r * 1.6F, 0, 0, r * 1.6F, -r * 1.6F, 0, 0, 0xC0101418);
        cuad(pose, b, 0, -r, r, 0, 0, r, -r, 0, 0.01F, color);
        pose.popPose();
    }

    private static void destello(Minecraft mc, PoseStack pose, MultiBufferSource b, float alto, float r, int color) {
        pose.pushPose();
        pose.translate(0, alto, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.translate(0, 0, 0.6F);
        float n = r * 0.12F;
        cuad(pose, b, 0, -n, r, 0, 0, n, -r, 0, 0, color);
        cuad(pose, b, 0, -r, n, 0, 0, r, -n, 0, 0.01F, color);
        pose.popPose();
    }

    private static void rect(PoseStack p, MultiBufferSource b, float x0, float y0, float x1, float y1, float z, int c) {
        cuad(p, b, x0, y0, x0, y1, x1, y1, x1, y0, z, c);
    }

    private static void cuad(PoseStack p, MultiBufferSource b, float ax, float ay, float bx, float by, float cx, float cy,
                             float dx, float dy, float z, int color) {
        VertexConsumer v = b.getBuffer(RenderType.debugQuads());
        v.addVertex(p.last(), ax, ay, z).setColor(color);
        v.addVertex(p.last(), bx, by, z).setColor(color);
        v.addVertex(p.last(), cx, cy, z).setColor(color);
        v.addVertex(p.last(), dx, dy, z).setColor(color);
    }
}
