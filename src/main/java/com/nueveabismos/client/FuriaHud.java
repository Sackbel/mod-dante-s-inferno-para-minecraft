package com.nueveabismos.client;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Paquetes;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Barra de la Furia de Ánimas y resplandor en los bordes mientras dura. */
final class FuriaHud {
    private static final int ANCHO = 92, VERDE = 0xFF8FE3D0, APAGADO = 0xFF4F8F86;
    private static float carga, mostrada, brillo;
    private static boolean activa;

    private FuriaHud() {}

    static void recibir(Paquetes.Furia p) {
        carga = p.carga();
        activa = p.activa();
    }

    static void limpiar() {
        carga = mostrada = brillo = 0;
        activa = false;
    }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.player.isSpectator()) return;
        float dt = Math.min(1, reloj.getRealtimeDeltaTicks() * 0.3F);
        mostrada = Mth.lerp(dt, mostrada, carga);
        brillo = Mth.lerp(dt, brillo, activa ? 1 : 0);
        int w = g.guiWidth(), h = g.guiHeight();
        if (brillo > 0.02F) {
            int color = (int) (brillo * 0x70) << 24 | 0x3FBFA8;
            g.fillGradient(0, 0, w, h / 6, color, 0x003FBFA8);
            g.fillGradient(0, h - h / 6, w, h, 0x003FBFA8, color);
        }
        if (!Combate.armado(mc.player)) return;
        boolean partida = Interfaz.enPartida();
        int x = partida ? Interfaz.MARGEN : 8, y = h - 14;
        boolean llena = !activa && carga >= 1;
        g.fill(x - 1, y - 1, x + ANCHO + 1, y + 6, 0xB0101418);
        g.fill(x, y, x + Math.round(ANCHO * mostrada), y + 5, activa || llena ? VERDE : APAGADO);
        if (llena) {
            Component t = Component.translatable("hud.nueveabismos.furia", Controles.FURIA.getTranslatedKeyMessage());
            if (partida) y -= 18;
            g.fill(x - 1, y - 14, x + 5 + mc.font.width(t), y - 2, 0xB0101418);
            g.drawString(mc.font, t, x + 2, y - 12, VERDE);
        }
    }
}
