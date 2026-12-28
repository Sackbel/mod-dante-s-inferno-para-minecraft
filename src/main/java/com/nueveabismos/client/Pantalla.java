package com.nueveabismos.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** Base del árbol y del altar: un lienzo de 1920 por 1080 centrado en la ventana, con zonas que se pueden pulsar. */
abstract class Pantalla extends Screen {
    private record Zona(float x, float y, float w, float h, Runnable accion) {
        boolean dentro(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    private final List<Zona> zonas = new ArrayList<>();
    private double ratonX, ratonY;

    Pantalla(String clave) { super(Component.translatable(clave)); }

    static Component t(String clave, Object... datos) { return Component.translatable("menu.nueveabismos." + clave, datos); }

    private float escala() { return Math.min(width / 1920F, height / 1080F); }
    float margenX() { return (width / escala() - 1920) / 2; }
    float margenY() { return (height / escala() - 1080) / 2; }

    /** Se llama en cada fotograma con el lienzo ya escalado. */
    abstract void pintar(GuiGraphics g);

    /** Añade una zona alrededor de un punto y dice si el ratón está encima. */
    boolean zona(float cx, float cy, float w, float h, Runnable accion) {
        Zona z = new Zona(cx - w / 2, cy - h / 2, w, h, accion);
        zonas.add(z);
        return z.dentro(ratonX, ratonY);
    }

    void boton(GuiGraphics g, float x, float y, float w, Component t, int color, Runnable accion) {
        boolean sobre = accion != null && zona(x, y, w, 62, accion);
        Lamina.boton(g, x, y, w, accion == null ? Lamina.APAGADO : sobre ? -1 : color);
        Lamina.centrado(g, t, x, y + 8, 24, accion == null ? Lamina.APAGADO : sobre ? -1 : color);
    }

    /** Botón con precio. Sin {@code accion}, sale apagado. */
    void botonPrecio(GuiGraphics g, float x, float y, float w, Component t, int precio, int color, Runnable accion) {
        boton(g, x, y, w, Component.empty(), color, accion);
        float a = Lamina.ancho(t, 24), total = a + 44 + Lamina.ancho(Component.literal(String.valueOf(precio)), 24);
        Lamina.texto(g, t, x - total / 2, y + 8, 24, accion == null ? Lamina.APAGADO : color);
        Lamina.precio(g, precio, x - total / 2 + a + 29, y + 8, 24, accion == null ? Lamina.NIEGA : Lamina.VERDE);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float parcial) { }

    @Override
    public final void render(GuiGraphics g, int rx, int ry, float parcial) {
        zonas.clear();
        float k = escala();
        ratonX = rx / k - margenX();
        ratonY = ry / k - margenY();
        Lamina.opacidad = 1;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        g.pose().translate(margenX(), margenY(), 0);
        pintar(g);
        g.flush();
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        double px = x / escala() - margenX(), py = y / escala() - margenY();
        if (boton == 0) for (Zona z : List.copyOf(zonas)) {
            if (!z.dentro(px, py)) continue;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.1F));
            z.accion.run();
            return true;
        }
        return super.mouseClicked(x, y, boton);
    }
}
