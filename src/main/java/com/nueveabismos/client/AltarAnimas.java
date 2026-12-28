package com.nueveabismos.client;

import com.nueveabismos.almas.Mejora;
import com.nueveabismos.almas.PaquetesAlmas;
import com.nueveabismos.combate.Arma;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/** Altar de ánimas: una columna por arma, con sus cuatro mejoras y el aspecto que va tomando. */
final class AltarAnimas extends Screen {
    private static final int CABECERA = 44, FILA = 37, TINTA = 0xFFC9C2B2;
    private int compradas;

    private AltarAnimas(int compradas) {
        super(Component.translatable("menu.nueveabismos.altar"));
        this.compradas = compradas;
    }

    static void recibir(PaquetesAlmas.Altar p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof AltarAnimas a) a.compradas = p.compradas();
        else if (mc.screen == null) mc.setScreen(new AltarAnimas(p.compradas()));
    }

    /** Las armas que ya lleva. */
    private List<Arma> armas() {
        List<Arma> r = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Arma a = Arma.de(minecraft.player.getInventory().getItem(i));
            if (a != null) r.add(a);
        }
        return r;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float parcial) { g.fillGradient(0, 0, width, height, 0xB00B0D11, 0xE017100D); }
    @Override public void tick() { if (minecraft.player == null || !minecraft.player.isAlive() || !Interfaz.juntoAlAltar()) onClose(); }

    private int ancho() { return Math.min(206, width / 2 - 12); }
    private int arriba() { return Math.max(32, (height - alto()) / 2 + 8); }
    private static int alto() { return CABECERA + FILA * Mejora.POR_ARMA + 4; }
    private int izquierda(int i, int total) { return total == 1 ? (width - ancho()) / 2 : width / 2 + (i == 0 ? -ancho() - 5 : 5); }
    private static int color(Arma a) { return a == Arma.BADAJO || a == Arma.ARCO ? Fondo.ORO : Fondo.VERDE; }

    private Mejora bajoElRaton(double x, double y) {
        List<Arma> armas = armas();
        for (int i = 0; i < armas.size(); i++) {
            int fila = (int) Math.floor((y - arriba() - CABECERA) / FILA), x0 = izquierda(i, armas.size());
            if (x >= x0 && x < x0 + ancho() && fila >= 0 && fila < Mejora.POR_ARMA) return Mejora.de(armas.get(i), fila);
        }
        return null;
    }

    private boolean alcanza(Mejora m) { return !m.en(compradas) && AlmasHud.propias() >= Mejora.coste(compradas, m.arma); }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        Mejora m = boton == 0 ? bajoElRaton(x, y) : null;
        if (m == null || !alcanza(m)) return super.mouseClicked(x, y, boton);
        PacketDistributor.sendToServer(new PaquetesAlmas.Compra(m.ordinal()));
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int codigo, int modificadores) {
        if (!Controles.REMATAR.matches(tecla, codigo)) return super.keyPressed(tecla, codigo, modificadores);
        onClose();
        return true;
    }

    @Override
    public void render(GuiGraphics g, int rx, int ry, float parcial) {
        super.render(g, rx, ry, parcial);
        List<Arma> armas = armas();
        Mejora sobre = bajoElRaton(rx, ry);
        int y = arriba(), borde = izquierda(0, armas.size());
        Fondo.texto(g, title, borde, y - 20, 1.6F, Fondo.HUESO);
        Component almas = Component.translatable("hud.nueveabismos.almas", AlmasHud.propias());
        int fin = izquierda(armas.size() - 1, armas.size()) + ancho();
        Fondo.texto(g, almas, fin - font.width(almas) * 1.3F, y - 17, 1.3F, Fondo.VERDE);
        for (int i = 0; i < armas.size(); i++) columna(g, armas.get(i), izquierda(i, armas.size()), y, sobre);
        Component pie = Component.translatable("menu.nueveabismos.altar.pie");
        if (y + alto() + 14 < height) g.drawCenteredString(font, pie, width / 2, y + alto() + 5, Fondo.APAGADO);
    }

    private void columna(GuiGraphics g, Arma a, int x, int y, Mejora sobre) {
        int w = ancho(), color = color(a), forma = Mejora.forma(compradas, a), coste = Mejora.coste(compradas, a);
        g.fillGradient(x, y, x + w, y + alto(), 0xD814161A, 0xE80C0D10);
        g.renderOutline(x, y, w, alto(), 0xFF3A3630);
        g.pose().pushPose();
        g.pose().translate(x + 6, y + 4, 0);
        g.pose().scale(2.2F, 2.2F, 1);
        g.renderItem(Mejora.muestra(a, forma), 0, 0);
        g.pose().popPose();
        Fondo.texto(g, a.objeto().getDescription(), x + 48, y + 8, 1.15F, color);
        g.drawString(font, Component.translatable("menu.nueveabismos.forma", forma, (forma - 1) * 10), x + 48, y + 21, TINTA);
        for (int i = 0; i < Mejora.POR_ARMA; i++) {
            int lleno = i < Mejora.cuantas(compradas, a) ? color : 0xFF3A3630;
            g.fill(x + 48 + i * 14, y + 33, x + 60 + i * 14, y + 36, lleno);
        }
        for (int i = 0; i < Mejora.POR_ARMA; i++) {
            Mejora m = Mejora.de(a, i);
            boolean tiene = m.en(compradas), puede = alcanza(m), marcada = m == sobre && puede;
            int f = y + CABECERA + i * FILA;
            g.fill(x + 4, f, x + w - 4, f + FILA - 3, marcada ? 0x90402A14 : tiene ? 0x40FFFFFF & (color & 0xFFFFFF | 0x28000000) : 0x50000000);
            g.fill(x + 4, f, x + 6, f + FILA - 3, tiene || marcada ? color : 0xFF3A3630);
            g.drawString(font, Component.translatable(m.clave()), x + 11, f + 3, tiene ? color : puede ? Fondo.HUESO : Fondo.APAGADO);
            Component precio = tiene ? Component.translatable("menu.nueveabismos.comprada") : Component.literal(String.valueOf(coste));
            g.drawString(font, precio, x + w - 9 - font.width(precio), f + 3, tiene ? color : puede ? Fondo.VERDE : 0xFF9A4A40);
            int linea = f + 13;
            for (FormattedCharSequence t : font.split(Component.translatable(m.clave() + ".texto"), w - 20)) {
                g.drawString(font, t, x + 11, linea, tiene || puede ? TINTA : 0xFF7D766B, false);
                linea += 9;
            }
        }
    }
}
