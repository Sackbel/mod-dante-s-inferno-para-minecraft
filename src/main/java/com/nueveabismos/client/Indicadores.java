package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Jefe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Barras de vida y aguante, y aviso de remate, sobre la cabeza del enemigo. */
final class Indicadores {
    private static final int VERDE_ALMA = 0xFF8FE3D0;

    private Indicadores() {}

    static void dibujar(RenderLivingEvent.Post<?, ?> e) {
        LivingEntity o = e.getEntity();
        Minecraft mc = Minecraft.getInstance();
        boolean fijado = o == Fijado.objetivo();
        EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
        if (!o.isAlive() || mc.player == null || mc.options.hideGui || EscenaCliente.activa() || !fijado && enemigo == null) return;
        PoseStack pose = e.getPoseStack();
        MultiBufferSource buffer = e.getMultiBufferSource();

        pose.pushPose();
        pose.translate(0, o.getBbHeight() + 0.45, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.025F, -0.025F, 0.025F);
        String combinacion = combinacion(mc, enemigo);
        if (enemigo != null && enemigo.marcado() && combinacion == null) {
            // rombo de la marca, visible para los dos
            cuad(pose, buffer, 0, -14, -6, -8, 0, -2, 6, -8, 0, 0xD0101418);
            cuad(pose, buffer, 0, -12, -4, -8, 0, -4, 4, -8, 0.3F, VERDE_ALMA);
        }
        boolean rematable = enemigo != null && enemigo.sePuedeRematar();
        if (enemigo != null && o.distanceToSqr(mc.player) < 24 * 24
                && (fijado || o.getHealth() < o.getMaxHealth() || enemigo.aguante() < 1 || enemigo.reforzado())
                && !(enemigo instanceof Jefe)) {
            // con su nombre escrito, la barra lleva un marco verde: ahora mismo aguanta el doble
            if (enemigo.reforzado()) rect(pose, buffer, -22.5F, -2.5F, 22.5F, 8.5F, -0.2F, VERDE_ALMA);
            rect(pose, buffer, -21, -1, 21, 7, 0, enemigo.reforzado() ? 0xFF101418 : 0xB0101418);
            rect(pose, buffer, -20, 0, -20 + 40 * o.getHealth() / o.getMaxHealth(), 3, 0.3F, 0xFFB3392F);
            rect(pose, buffer, -20, 4, -20 + 40 * (rematable ? 1 : enemigo.aguante()), 6, 0.3F, rematable ? VERDE_ALMA : 0xFFD9C27A);
        }
        if (rematable && o == Controles.rematable(mc.player)) {
            aviso(pose, buffer, mc, Component.translatable("hud.nueveabismos.rematar", Controles.REMATAR.getTranslatedKeyMessage()), VERDE_ALMA);
        } else if (combinacion != null) aviso(pose, buffer, mc, Component.translatable("hud.nueveabismos." + combinacion, Controles.REMATAR.getTranslatedKeyMessage()), 0xFFFFC23D);
        pose.popPose();
    }

    /** Lo que el jugador puede rematar ahora mismo de lo que ha preparado su hermano, o null. */
    private static String combinacion(Minecraft mc, EnemigoAbismo e) {
        if (e == null || e.distanceToSqr(mc.player) > 24 * 24) return null;
        Arma a = Arma.de(mc.player);
        if (e.admiteOtroRemate() && e == Controles.rematable(mc.player)) return "doble";
        if (a == Arma.BADAJO && e.accion() == EnemigoAbismo.Accion.LANZADO && e.distanceToSqr(mc.player) < 64
                && AnimacionJugador.movimiento(mc.player).reaccion == com.nueveabismos.combate.Movimiento.Reaccion.NINGUNA) return "batear";
        return a == Arma.ARCO && e.marcado() ? "marca" : null;
    }

    private static void aviso(PoseStack pose, MultiBufferSource buffer, Minecraft mc, Component t, int color) {
        float mitad = mc.font.width(t) / 2F;
        rect(pose, buffer, -mitad - 3, -15, mitad + 3, -3, 0, 0xD0101418);
        pose.translate(0, 0, 0.6F);
        mc.font.drawInBatch(t, -mitad, -13, color, false, pose.last().pose(), buffer,
                Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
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
