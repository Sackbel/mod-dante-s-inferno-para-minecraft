package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Aspecto común de los menús: el pozo de los nueve círculos, el título y los botones de texto. */
final class Fondo {
    static final int ORO = 0xFFE0A94A, HUESO = 0xFFE8E0CC, APAGADO = 0xFF6B6257, VERDE = 0xFF8FE3D0;

    private Fondo() {}

    /** Nueve anillos vistos desde arriba, que se hunden y laten despacio hacia una luz verdosa. */
    static void pozo(GuiGraphics g) {
        int w = g.guiWidth(), h = g.guiHeight();
        g.fillGradient(0, 0, w, h, 0xFF0B0D11, 0xFF17100D);
        float cx = w * 0.68F, cy = h * 0.42F, radio = Math.max(w * 0.46F, h * 0.72F);
        float t = (System.nanoTime() / 1_000_000L % 1_000_000L) / 1000F;
        for (int i = 0; i < 9; i++) {
            float f = 1 - i / 9F, r = radio * f * f * 0.95F + 6;
            float y = cy + i * h * 0.03F;
            int base = i % 2 == 0 ? 0x1C : 0x14;
            int c = 0xFF000000 | base + i * 3 << 16 | base + i * 2 << 8 | base + i * 2;
            elipse(g, cx, y, r, r * 0.42F, 0, c);
            float brillo = 0.35F + 0.25F * Mth.sin(t * 0.9F - i * 0.7F);
            int borde = (int) (brillo * 255) << 24 | (i < 6 ? 0xB07A3A : 0x5FB8A6);
            elipse(g, cx, y, r, r * 0.42F, 0.985F, borde);
        }
        float luz = 0.75F + 0.2F * Mth.sin(t * 1.6F);
        elipse(g, cx, cy + h * 0.24F, 7, 3, 0, (int) (luz * 255) << 24 | 0x8FE3D0);
        g.fillGradient(0, h * 2 / 3, w, h, 0x00000000, 0xC0000000);
        g.flush();
    }

    /** Elipse rellena, o solo su borde si {@code hueco} > 0. */
    private static void elipse(GuiGraphics g, float x, float y, float rx, float ry, float hueco, int color) {
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        int lados = 64;
        for (int i = 0; i < lados; i++) {
            float a = Mth.TWO_PI * i / lados, b = Mth.TWO_PI * (i + 1) / lados;
            float ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b), sb = Mth.sin(b);
            v.addVertex(m, x + ca * rx, y + sa * ry, 0).setColor(color);
            v.addVertex(m, x + ca * rx * hueco, y + sa * ry * hueco, 0).setColor(color);
            v.addVertex(m, x + cb * rx * hueco, y + sb * ry * hueco, 0).setColor(color);
            v.addVertex(m, x + cb * rx, y + sb * ry, 0).setColor(color);
        }
    }

    static void texto(GuiGraphics g, Component t, float x, float y, float escala, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(escala, escala, 1);
        g.drawString(Minecraft.getInstance().font, t, 0, 0, color);
        g.pose().popPose();
    }

    static void titulo(GuiGraphics g, int x, int y) {
        texto(g, Component.literal("NUEVE"), x, y, 3, HUESO);
        texto(g, Component.literal("ABISMOS"), x, y + 28, 3, ORO);
        g.fill(x, y + 56, x + 126, y + 57, 0x80E0A94A);
    }

    /** Botón de solo texto con una marca al pasar por encima. */
    static final class Boton extends Button {
        Boton(int x, int y, int ancho, Component texto, Runnable accion) {
            super(x, y, ancho, 20, texto, b -> accion.run(), DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics g, int rx, int ry, float parcial) {
            boolean marcado = active && isHoveredOrFocused();
            if (marcado) {
                g.fillGradient(getX(), getY(), getX() + getWidth(), getY() + 20, 0x70402A14, 0x70402A14);
                g.fill(getX(), getY(), getX() + 2, getY() + 20, ORO);
            }
            g.drawString(Minecraft.getInstance().font, getMessage(), getX() + (marcado ? 12 : 8), getY() + 6,
                    !active ? APAGADO : marcado ? 0xFFFFE2A8 : HUESO);
        }
    }
}
