package com.nueveabismos.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.nueveabismos.NueveAbismos;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.NeoForgeRenderTypes;
import org.joml.Matrix4f;

/**
 * Dibujo en hierro y hueso del árbol, el altar y la interfaz de combate. Las medidas son las de los bocetos, de 1920 por 1080,
 * y quien dibuja escala antes el lienzo.
 */
final class Lamina {
    static final int HUESO = 0xFFE8E0CC, ORO = 0xFFE9BE68, VERDE = 0xFF8FE3D0, GRIS = 0xFFB9AD97, APAGADO = 0xFF7D7468, NIEGA = 0xFFB06A5C,
            SACRA = 0xFFF3D58A, IMPIA = 0xFFE2553F;
    private static final ResourceLocation HOJA = NueveAbismos.id("textures/gui/interfaz.png");
    private static final Style LETRA = Style.EMPTY.withFont(NueveAbismos.id("interfaz")), GRANDE = Style.EMPTY.withFont(NueveAbismos.id("interfaz_grande"));
    /** Tamaño de cada letra en su archivo. */
    private static final int TALLA = 30, TALLA_GRANDE = 56;
    /** Opacidad de todo lo que se dibuje, de 0 a 1. */
    static float opacidad = 1;

    enum Traza { TIENE, PUEDE, CERRADA }

    private Lamina() {}

    private static int apagar(int color) { return Math.round((color >>> 24) * opacidad) << 24 | color & 0xFFFFFF; }

    // --- Piezas ----------------------------------------------------------------------------

    static void imagen(GuiGraphics g, ResourceLocation imagen, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int color) {
        int c = apagar(color);
        if (c >>> 24 == 0) return;
        g.flush();
        RenderSystem.setShaderTexture(0, imagen);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        b.addVertex(m, x, y, 0).setUv(u0, v0).setColor(c);
        b.addVertex(m, x, y + h, 0).setUv(u0, v1).setColor(c);
        b.addVertex(m, x + w, y + h, 0).setUv(u1, v1).setColor(c);
        b.addVertex(m, x + w, y, 0).setUv(u1, v0).setColor(c);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Un trozo de la pieza, medido en sus propios píxeles. */
    private static void trozo(GuiGraphics g, Pieza p, float px, float py, float pw, float ph, float x, float y, float w, float h, int color) {
        float a = Pieza.ANCHO_HOJA, b = Pieza.ALTO_HOJA;
        imagen(g, HOJA, x, y, w, h, (p.x + px) / a, (p.y + py) / b, (p.x + px + pw) / a, (p.y + py + ph) / b, color);
    }

    static void pieza(GuiGraphics g, Pieza p, float x, float y, float w, float h, int color) { trozo(g, p, 0, 0, p.ancho, p.alto, x, y, w, h, color); }

    static void centrada(GuiGraphics g, Pieza p, float cx, float cy, float w, float h, int color) { pieza(g, p, cx - w / 2, cy - h / 2, w, h, color); }

    /** Estira solo el centro, para que las puntas conserven su forma. */
    private static void estirada(GuiGraphics g, Pieza p, float cx, float cy, float w, float alto, int color) {
        float punta = p.ancho * 0.36F, k = alto / p.alto, lado = punta * k, x = cx - w / 2, y = cy - alto / 2;
        trozo(g, p, 0, 0, punta, p.alto, x, y, lado, alto, color);
        trozo(g, p, punta, 0, p.ancho - 2 * punta, p.alto, x + lado, y, w - 2 * lado, alto, color);
        trozo(g, p, p.ancho - punta, 0, punta, p.alto, x + w - lado, y, lado, alto, color);
    }

    static void rect(GuiGraphics g, float x, float y, float w, float h, int color) {
        g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), apagar(color));
    }

    /** Raya que se afina hacia los dos extremos. */
    static void filete(GuiGraphics g, float x0, float x1, float y, int color) {
        int c = apagar(color), nada = c & 0xFFFFFF;
        float m = (x0 + x1) / 2;
        Fondo.horizontal(g, x0, y - 1, m, y + 1, nada, c);
        Fondo.horizontal(g, m, y - 1, x1, y + 1, c, nada);
    }

    // --- Conjuntos -------------------------------------------------------------------------

    /** Medalla de hierro. {@code r}: radio hasta el borde de dentro. */
    static void medalla(GuiGraphics g, float x, float y, float r, Traza t, int color) {
        float lado = r / 0.43F;
        if (t == Traza.TIENE) centrada(g, Pieza.RESPLANDOR, x, y, r * 3.3F, r * 3.3F, color & 0xFFFFFF | 0xA0000000);
        centrada(g, Pieza.medalla(lado), x, y, lado, lado, -1);
        centrada(g, Pieza.aro(lado), x, y, lado, lado, t == Traza.TIENE ? color : t == Traza.PUEDE ? 0xFF6F675C : 0xFF38352F);
    }

    static void elegida(GuiGraphics g, float x, float y, float r) { centrada(g, Pieza.ELECCION, x, y, r * 2 + 26, r * 2 + 26, HUESO); }

    static void icono(GuiGraphics g, Pieza p, float x, float y, float r, int color) { centrada(g, p, x, y, r * 1.5F, r * 1.5F, color); }

    static void alma(GuiGraphics g, float x, float y, float escala) { centrada(g, Pieza.ALMA, x, y, 36 * escala * 0.8F, 48 * escala * 0.8F, -1); }

    /** Almas y cantidad, desde la izquierda. {@code y}: línea del texto. */
    static void precio(GuiGraphics g, int cuanto, float x, float y, float talla, int color) {
        alma(g, x, y - talla * 0.36F, talla / 24);
        texto(g, Component.literal(String.valueOf(cuanto)), x + talla * 0.62F, y, talla, color);
    }

    static void precioCentrado(GuiGraphics g, int cuanto, float x, float y, float talla, int color) {
        float w = ancho(Component.literal(String.valueOf(cuanto)), talla);
        precio(g, cuanto, x - (w + talla * 0.3F) / 2, y, talla, color);
    }

    static void tecla(GuiGraphics g, Component t, float x, float y, int color) {
        float w = Math.max(38, ancho(t, 20) + 18);
        trozo(g, Pieza.TECLA, 0, 0, 12, 34, x - w / 2, y - 17, 12, 34, -1);
        trozo(g, Pieza.TECLA, 12, 0, 14, 34, x - w / 2 + 12, y - 17, w - 24, 34, -1);
        trozo(g, Pieza.TECLA, 26, 0, 12, 34, x + w / 2 - 12, y - 17, 12, 34, -1);
        centrado(g, t, x, y + 7, 20, color);
    }

    static void placa(GuiGraphics g, float x, float y, float w, int color) {
        estirada(g, Pieza.PUERTA, x, y, w, 46, -1);
        estirada(g, Pieza.FILO_PUERTA, x, y, w, 46, color);
    }

    static void boton(GuiGraphics g, float x, float y, float w, int color) {
        estirada(g, Pieza.BOTON, x, y, w, 62, -1);
        estirada(g, Pieza.FILO_BOTON, x, y, w, 62, color);
    }

    /** {@code x, y}: esquina del hueco. {@code antes}: parte que se acaba de perder. */
    static void barra(GuiGraphics g, Pieza marco, Pieza relleno, float x, float y, float parte, float antes, int color) {
        float w = marco.ancho - 26, h = marco.alto - 12;
        pieza(g, marco, x - 8, y - 6, marco.ancho, marco.alto, -1);
        parte = Mth.clamp(parte, 0, 1);
        if (antes > parte) rect(g, x, y, w * Math.min(1, antes), h, 0xC0E8D9B0);
        pieza(g, relleno, x, y, w * parte, h, color);
    }

    /** Un objeto de {@code lado} píxeles. Los modelos no admiten transparencia, así que se oscurecen. */
    static void objeto(GuiGraphics g, ItemStack objeto, float x, float y, float lado, float luz) {
        g.flush();
        float l = luz * (0.55F + 0.45F * opacidad);
        RenderSystem.setShaderColor(l, l, l, 1);
        g.pose().pushPose();
        g.pose().translate(x - lado / 2, y - lado / 2, 0);
        g.pose().scale(lado / 16, lado / 16, 1);
        g.renderItem(objeto, 0, 0);
        g.pose().popPose();
        g.flush();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    // --- Letra -----------------------------------------------------------------------------

    private static Font letra() { return Minecraft.getInstance().font; }
    private static Component con(Component t, float talla) { return t.copy().withStyle(talla > 31 ? GRANDE : LETRA); }
    private static float escala(float talla) { return talla / (talla > 31 ? TALLA_GRANDE : TALLA); }

    static float ancho(Component t, float talla) { return letra().width(con(t, talla)) * escala(talla); }

    /** {@code y}: línea sobre la que se apoya la letra. */
    static void texto(GuiGraphics g, Component t, float x, float y, float talla, int color) { escribir(g, Language.getInstance().getVisualOrder(con(t, talla)), x, y, talla, color); }

    static void centrado(GuiGraphics g, Component t, float x, float y, float talla, int color) { texto(g, t, x - ancho(t, talla) / 2, y, talla, color); }

    /** Como {@link #texto}, encogiendo la letra si no cabe. */
    static void ajustado(GuiGraphics g, Component t, float x, float y, float talla, float maximo, int color) {
        float w = ancho(t, talla);
        texto(g, t, x, y, w > maximo ? talla * maximo / w : talla, color);
    }

    /** Devuelve la línea en la que seguiría. */
    static float parrafo(GuiGraphics g, Component t, float x, float y, float talla, float maximo, boolean centrado, int color) {
        List<FormattedCharSequence> lineas = letra().split(con(t, talla), Math.round(maximo / escala(talla)));
        for (FormattedCharSequence l : lineas) {
            escribir(g, l, centrado ? x - letra().width(l) * escala(talla) / 2 : x, y, talla, color);
            y += talla * 1.35F;
        }
        return y;
    }

    static float altoParrafo(Component t, float talla, float maximo) { return letra().split(con(t, talla), Math.round(maximo / escala(talla))).size() * talla * 1.35F; }

    private static void escribir(GuiGraphics g, FormattedCharSequence t, float x, float y, float talla, int color) {
        int c = apagar(color);
        // el juego toma por opaca una letra casi transparente
        if (c >>> 24 < 8) return;
        float k = escala(talla);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1);
        g.flush();
        NeoForgeRenderTypes.enableTextTextureLinearFiltering = true;
        g.drawString(letra(), t, 0, -7, c, true);
        g.flush();
        NeoForgeRenderTypes.enableTextTextureLinearFiltering = false;
        g.pose().popPose();
    }
}
