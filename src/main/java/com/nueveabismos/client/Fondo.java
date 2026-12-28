package com.nueveabismos.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.NueveAbismos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Aspecto común de los menús: la escena del descenso, el título, la letra y los botones. */
final class Fondo {
    static final int ORO = 0xFFE0A94A, HUESO = 0xFFE8E0CC, APAGADO = 0xFF6B6257, VERDE = 0xFF8FE3D0, ROJO = 0xFFE86A55, GRIS = 0xFFB9AD97;
    private static final ResourceLocation POZO = imagen("pozo"), HERMANOS = imagen("hermanos"), TITULO = imagen("titulo");
    private static final Style LETRA = Style.EMPTY.withFont(NueveAbismos.id("titulo"));
    /** Medidas de las imágenes que dibuja herramientas/menu.py, y centro del noveno círculo en ellas. */
    private static final int ANCHO = 1600, ALTO = 900, FONDO_X = 1048, FONDO_Y = 660;
    private static final int ANIMAS = 26, CENIZAS = 60;
    private static float miraX, miraY;
    private static long antes;

    private Fondo() {}

    private static ResourceLocation imagen(String n) { return NueveAbismos.id("textures/gui/menu_" + n + ".png"); }

    static Component letra(Component t) { return t.copy().withStyle(LETRA); }

    // --- Escena ----------------------------------------------------------------------------

    /**
     * El pozo, las ánimas que suben, los dos hermanos y la ceniza. Son dos imágenes y unos pocos polígonos.
     * @param velo oscuridad de 0 a 1 para que se lea lo que va encima
     */
    static void escena(GuiGraphics g, float velo) {
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        long ahora = System.nanoTime();
        float paso = Math.min(0.1F, (ahora - antes) / 1e9F), t = ahora / 1_000_000L % 3_600_000L / 1000F;
        antes = ahora;
        // los planos se separan un poco al mover el ratón: el de los hermanos, más
        float rx = (float) (mc.mouseHandler.xpos() / Math.max(1, mc.getWindow().getScreenWidth())) - 0.5F;
        float ry = (float) (mc.mouseHandler.ypos() / Math.max(1, mc.getWindow().getScreenHeight())) - 0.5F;
        miraX += (Mth.clamp(rx, -0.5F, 0.5F) - miraX) * Math.min(1, paso * 4);
        miraY += (Mth.clamp(ry, -0.5F, 0.5F) - miraY) * Math.min(1, paso * 4);
        float k = Math.max(w / (float) ANCHO, h / (float) ALTO) * 1.03F;
        float x = w - ANCHO * k * 0.985F, y = (h - ALTO * k) / 2;

        g.fill(0, 0, w, h, 0xFF07080B);
        RenderSystem.enableBlend();
        g.pose().pushPose();
        g.pose().translate(x - miraX * 14 * k, y - miraY * 10 * k, 0);
        g.pose().scale(k, k, 1);
        g.blit(POZO, 0, 0, 0, 0, ANCHO, ALTO, ANCHO, ALTO);
        resplandor(g, FONDO_X, FONDO_Y, 210, 120, 0.13F + 0.07F * Mth.sin(t * 1.1F));
        for (int i = 0; i < ANIMAS; i++) anima(g, i, t);
        g.flush();
        g.pose().popPose();

        g.pose().pushPose();
        g.pose().translate(x - miraX * 44 * k, y - miraY * 22 * k + 6 * k, 0);
        g.pose().scale(k, k, 1);
        RenderSystem.enableBlend();
        g.blit(HERMANOS, 680, 180, 0, 0, 920, 720, 920, 720);
        for (int i = 0; i < CENIZAS; i++) ceniza(g, i, t);
        g.flush();
        g.pose().popPose();
        // el pie de la imagen de los hermanos nunca asoma, y a la izquierda se lee el menú
        horizontal(g, 0, 0, w * 0.45F, h, 0xB0060709, 0x00060709);
        if (velo > 0) g.fill(0, 0, w, h, (int) (velo * 255) << 24 | 0x060709);
        g.flush();
    }

    /** Número fijo entre 0 y 1 para cada partícula. */
    private static float azar(int i, int n) {
        int v = i * 374761393 + n * 668265263;
        v = (v ^ v >>> 13) * 1274126177;
        return ((v ^ v >>> 16) & 0xFFFF) / 65535F;
    }

    private static void anima(GuiGraphics g, int i, float t) {
        float f = Mth.frac(t * (0.035F + 0.03F * azar(i, 1)) + azar(i, 2)), fuerza = Mth.sin(f * Mth.PI) * (0.45F + 0.5F * azar(i, 3));
        float giro = t * 0.5F + i * 2.4F, radio = 40 + f * 330 * (0.4F + 0.6F * azar(i, 4));
        float x = FONDO_X + Mth.cos(giro * 0.4F + f * 3) * radio, y = FONDO_Y - f * 520 + Mth.sin(giro * 0.4F + f * 3) * radio * 0.3F;
        float s = 5 + 5 * f;
        int a = (int) (fuerza * 235);
        resplandor(g, x, y, s * 4, s * 4, fuerza * 0.3F);
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        float cola = Mth.sin(giro * 3) * s * 0.8F;
        cuadro(v, m, x, y - s * 1.6F, x - s * 0.6F, y, x, y + s * 0.7F, x + s * 0.6F, y, a << 24 | 0xD8FFF4, a << 24 | 0x8FE3D0);
        cuadro(v, m, x - s * 0.4F, y + s * 0.2F, x + cola, y + s * 5, x + cola, y + s * 5, x + s * 0.4F, y + s * 0.2F, a / 2 << 24 | 0x8FE3D0, 0x008FE3D0);
    }

    /** El primer y el cuarto vértice llevan el color {@code a}; los otros dos, el {@code b}. */
    private static void cuadro(VertexConsumer v, Matrix4f m, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3, int a, int b) {
        v.addVertex(m, x0, y0, 0).setColor(a);
        v.addVertex(m, x1, y1, 0).setColor(b);
        v.addVertex(m, x2, y2, 0).setColor(b);
        v.addVertex(m, x3, y3, 0).setColor(a);
    }

    private static void ceniza(GuiGraphics g, int i, float t) {
        float f = Mth.frac(t * (0.02F + 0.04F * azar(i, 5)) + azar(i, 6));
        float x = azar(i, 7) * ANCHO + Mth.sin(t * 0.7F + i) * 26 + f * 90, y = f * (ALTO + 40) - 20, s = 1.6F + 2.4F * azar(i, 8);
        boolean brasa = i % 4 == 0;
        int a = (int) ((brasa ? 150 + 80 * Mth.sin(t * 5 + i) : 90) * Mth.sin(f * Mth.PI)), c = Math.max(a, 0) << 24 | (brasa ? 0xFF9A3C : 0x9A948C);
        cuadro(g.bufferSource().getBuffer(RenderType.gui()), g.pose().last().pose(), x, y, x, y + s, x + s, y + s, x + s, y, c, c);
    }

    /** Luz verdosa que se apaga hacia el borde. */
    static void resplandor(GuiGraphics g, float x, float y, float rx, float ry, float fuerza) {
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        int lados = 20, centro = (int) (Mth.clamp(fuerza, 0, 1) * 255) << 24 | 0x8FE3D0;
        for (int i = 0; i < lados; i += 2) {
            v.addVertex(m, x, y, 0).setColor(centro);
            for (int j = 2; j >= 0; j--) {
                float a = Mth.TWO_PI * (i + j) / lados;
                v.addVertex(m, x + Mth.cos(a) * rx, y + Mth.sin(a) * ry, 0).setColor(0x008FE3D0);
            }
        }
    }

    /** El pozo solo, sin animar, como fondo tenue de otra pantalla. */
    static void pozo(GuiGraphics g, float x, float y, float ancho, int color) { Lamina.imagen(g, POZO, x, y, ancho, ancho * ALTO / ANCHO, 0, 0, 1, 1, color); }

    /** Parte de un círculo, desde arriba y en el sentido de las agujas del reloj. */
    static void sector(GuiGraphics g, float x, float y, float r, float parte, int color) {
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        int pasos = Math.max(1, Mth.ceil(24 * Mth.clamp(parte, 0, 1)));
        float a = Mth.TWO_PI * Mth.clamp(parte, 0, 1) / pasos;
        for (int i = 0; i < pasos; i++) {
            v.addVertex(m, x, y, 0).setColor(color);
            v.addVertex(m, x + Mth.sin(a * (i + 1)) * r, y - Mth.cos(a * (i + 1)) * r, 0).setColor(color);
            v.addVertex(m, x + Mth.sin(a * (i + 0.5F)) * r, y - Mth.cos(a * (i + 0.5F)) * r, 0).setColor(color);
            v.addVertex(m, x + Mth.sin(a * i) * r, y - Mth.cos(a * i) * r, 0).setColor(color);
        }
        g.flush();
    }

    static void horizontal(GuiGraphics g, float x0, float y0, float x1, float y1, int izquierda, int derecha) {
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        v.addVertex(m, x0, y0, 0).setColor(izquierda);
        v.addVertex(m, x0, y1, 0).setColor(izquierda);
        v.addVertex(m, x1, y1, 0).setColor(derecha);
        v.addVertex(m, x1, y0, 0).setColor(derecha);
        g.flush();
    }

    // --- Texto y botones -------------------------------------------------------------------

    static void texto(GuiGraphics g, Component t, float x, float y, float escala, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(escala, escala, 1);
        g.drawString(Minecraft.getInstance().font, t, 0, 0, color);
        g.pose().popPose();
    }

    /** Título de la obra, de proporción 1000 por 470. */
    static void titulo(GuiGraphics g, int x, int y, int alto) {
        float k = alto / 470F;
        RenderSystem.enableBlend();
        g.pose().pushPose();
        g.pose().translate(x - 24 * k, y, 0);
        g.pose().scale(k, k, 1);
        g.blit(TITULO, 0, 0, 0, 0, 1000, 470, 1000, 470);
        g.pose().popPose();
    }

    /** Botón de solo texto, con una línea de detalle opcional, que se enciende poco a poco al pasar por encima. */
    static final class Boton extends Button {
        private final Component detalle;
        private int color = HUESO;
        private float encendido;
        private boolean marcadoAntes;
        private long antes = System.nanoTime();

        Boton(int x, int y, int ancho, int alto, Component texto, Component detalle, Runnable accion) {
            super(x, y, ancho, alto, texto, b -> accion.run(), DEFAULT_NARRATION);
            this.detalle = detalle;
        }

        Boton color(int c) {
            color = c;
            return this;
        }

        @Override
        public void playDownSound(SoundManager s) { s.play(SimpleSoundInstance.forUI(SoundEvents.BELL_BLOCK, 0.62F, 0.45F)); }

        @Override
        protected void renderWidget(GuiGraphics g, int rx, int ry, float parcial) {
            Minecraft mc = Minecraft.getInstance();
            boolean marcado = active && isHoveredOrFocused();
            if (marcado && !marcadoAntes) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.55F, 0.22F));
            marcadoAntes = marcado;
            long ahora = System.nanoTime();
            float paso = Math.min(0.1F, (ahora - antes) / 1e9F) * 7;
            antes = ahora;
            encendido = Mth.clamp(encendido + (marcado ? paso : -paso), 0, 1);
            float e = encendido * encendido * (3 - 2 * encendido);
            int x = getX(), y = getY(), h = getHeight(), acento = color == HUESO ? ORO : color;
            if (e > 0.01F) {
                horizontal(g, x, y, x + getWidth() * (0.5F + 0.5F * e), y + h, (int) (e * 150) << 24 | (color == ROJO ? 0x5A1D16 : 0x5E3C18), 0x00100C08);
                horizontal(g, x, y + h * (0.5F - 0.5F * e), x + 2, y + h * (0.5F + 0.5F * e), acento, acento);
            }
            int c = !active ? APAGADO : mezcla(color, color == HUESO ? 0xFFFFE2A8 : 0xFFFFFFFF, e);
            float alto = detalle == null ? (h - 9) / 2F : h / 2F - 10;
            texto(g, letra(getMessage()), x + 8 + 4 * e, y + alto, 1, c);
            if (detalle != null) texto(g, detalle, x + 8 + 4 * e, y + alto + 12, 0.8F, active ? GRIS : APAGADO);
        }

        private static int mezcla(int a, int b, float t) {
            int r = 0xFF000000;
            for (int d = 0; d <= 16; d += 8) r |= Math.round(Mth.lerp(t, a >> d & 255, b >> d & 255)) << d;
            return r;
        }
    }
}
