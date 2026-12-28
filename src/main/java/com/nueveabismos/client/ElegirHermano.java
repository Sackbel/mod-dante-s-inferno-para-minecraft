package com.nueveabismos.client;

import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/** Primera pantalla de la partida: dos tarjetas, una por hermano. */
final class ElegirHermano extends Screen {
    private static final Hermano[] OPCIONES = {Hermano.SEPULTURERO, Hermano.CAMPANERO};
    private int ocupado;

    ElegirHermano(int ocupado) {
        super(Component.translatable("menu.nueveabismos.elige"));
        this.ocupado = ocupado;
    }

    void ocupado(int nuevo) { ocupado = nuevo; }

    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int x, int y, float parcial) { Fondo.escena(g, 0.6F); }

    @Override
    public void tick() { if (minecraft.player != null && Arma.de(minecraft.player) != null) onClose(); }

    private int ancho() { return Math.min(170, width / 2 - 20); }
    private int arriba() { return Math.max(40, height / 2 - 88); }
    private int alto() { return Math.min(190, height - arriba() - 12); }
    private int izquierda(int i) { return i == 0 ? width / 2 - ancho() - 8 : width / 2 + 8; }

    private int bajoElRaton(double x, double y) {
        for (int i = 0; i < 2; i++) {
            if (x >= izquierda(i) && x < izquierda(i) + ancho() && y >= arriba() && y < arriba() + alto()) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double x, double y, int boton) {
        int i = bajoElRaton(x, y);
        if (i < 0 || OPCIONES[i].ordinal() == ocupado) return false;
        PacketDistributor.sendToServer(new Paquetes.Eleccion(OPCIONES[i].ordinal()));
        return true;
    }

    @Override
    public void render(GuiGraphics g, int rx, int ry, float parcial) {
        super.render(g, rx, ry, parcial);
        Component encabezado = Fondo.letra(title), dificultad = Component.translatable("menu.nueveabismos.dificultad.actual", Component.translatable(Interfaz.dificultad().clave()));
        Fondo.texto(g, encabezado, (width - font.width(encabezado) * 1.6F) / 2, arriba() - 34, 1.6F, Fondo.HUESO);
        g.drawCenteredString(font, dificultad, width / 2, arriba() - 13, Fondo.GRIS);
        int sobre = bajoElRaton(rx, ry);
        for (int i = 0; i < 2; i++) {
            Hermano h = OPCIONES[i];
            boolean libre = h.ordinal() != ocupado, marcado = libre && sobre == i;
            int x = izquierda(i), y = arriba(), w = ancho(), color = !libre ? Fondo.APAGADO : i == 0 ? Fondo.VERDE : Fondo.ORO;
            g.fillGradient(x, y, x + w, y + alto(), marcado ? 0xE8281E18 : 0xD814161A, 0xE80C0D10);
            g.renderOutline(x, y, w, alto(), marcado ? color : 0xFF3A3630);
            g.pose().pushPose();
            g.pose().translate(x + w / 2F - 28, y + 8, 0);
            g.pose().scale(3.5F, 3.5F, 1);
            g.renderItem(h.arma.objeto().getDefaultInstance(), 0, 0);
            g.pose().popPose();
            Component nombre = Fondo.letra(Component.translatable(h.clave()));
            Fondo.texto(g, nombre, x + (w - font.width(nombre) * 1.4F) / 2, y + 68, 1.4F, color);
            int linea = y + 86;
            for (FormattedCharSequence t : font.split(Component.translatable(libre ? h.clave() + ".texto" : "menu.nueveabismos.ocupado"), w - 16)) {
                g.drawString(font, t, x + 8, linea, libre ? 0xFFC9C2B2 : Fondo.APAGADO);
                linea += 10;
            }
        }
    }
}
