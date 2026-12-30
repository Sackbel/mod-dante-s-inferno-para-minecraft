package com.nueveabismos.client;

import com.nueveabismos.combate.Arma;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** ALTO: destripa la historia. Nombres que suben por la derecha mientras se sigue jugando. El servidor dice por dónde van; el último se queda en el centro. */
final class Creditos {
    private record Linea(Component que, Component quien) {}

    private static final String CLAVE = "creditos.nueveabismos.octavo.";
    private static final float PASO = 128, ANCHO = 520;
    /** Sin noticias del servidor durante esos ticks, se apagan. */
    private static final int CALLA = 60;
    private static List<Linea> lineas = List.of();
    private static float va, ritmo, sale, crece;
    private static int total, sinNoticia;

    private Creditos() {}

    static void poner(float por, float aprisa, int ticks) {
        sinNoticia = 0;
        if (ticks == 0) {
            total = 0;
            return;
        }
        if (total == 0) {
            lineas = leer();
            va = por;
        }
        // un pequeño desfase se corrige sin que salten
        va = Math.abs(por - va) > 25 ? por : Mth.lerp(0.3F, va, por);
        ritmo = aprisa;
        total = ticks;
    }

    static void limpiar() {
        total = 0;
        sale = crece = 0;
    }

    /** Con el nombre de quien lleva a cada hermano. */
    private static List<Linea> leer() {
        Component david = nombre(Hermano.CAMPANERO), daniel = nombre(Hermano.SEPULTURERO);
        List<Linea> l = new ArrayList<>();
        for (int i = 1; Language.getInstance().has(CLAVE + i + ".quien"); i++) l.add(new Linea(Component.translatable(CLAVE + i + ".que"), Component.translatable(CLAVE + i + ".quien", david, daniel)));
        return List.copyOf(l);
    }

    private static Component nombre(Hermano h) {
        var mundo = Minecraft.getInstance().level;
        if (mundo != null) for (Player j : mundo.players()) {
            Arma a = Arma.de(j);
            if (a != null && Interfaz.hermano(a) == h) return j.getName();
        }
        return Component.translatable(h.clave());
    }

    static void tick() {
        if (total > 0 && ++sinNoticia > CALLA) total = 0;
        if (total > 0) va = Math.min(total, va + ritmo);
        sale = Mth.approach(sale, total > 0 ? 1 : 0, 0.05F);
        crece = Mth.approach(crece, total > 0 && va >= total ? 1 : 0, 0.025F);
    }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (sale <= 0 || lineas.isEmpty() || mc.options.hideGui || mc.screen instanceof Pantalla) return;
        float k = Math.min(g.guiHeight() / 1080F, g.guiWidth() / 1500F), w = g.guiWidth() / k, h = g.guiHeight() / k;
        float ahora = total > 0 ? Math.min(total, va + ritmo * reloj.getGameTimeDeltaPartialTick(false)) : va, x = w - ANCHO / 2 - 30;
        int ultima = lineas.size() - 1;
        float corre = total > 0 ? (1 - ahora / total) * (h * 0.55F + 80 + ultima * PASO) : 0;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        Fondo.horizontal(g, w - ANCHO - 160, 0, w, h, 0x00101418, Math.round(0x86 * sale) << 24 | 0x101418);
        for (int i = 0; i <= ultima; i++) {
            float y = h * 0.45F + (i - ultima) * PASO + corre;
            if (y < 30 || y > h - 60) continue;
            float a = Math.min(1, Math.min((y - 30) / 130, (h - 60 - y) / 170)) * sale;
            boolean fin = i == ultima;
            Lamina.opacidad = fin ? a : a * (1 - crece);
            if (Lamina.opacidad < 0.04F) continue;
            Linea l = lineas.get(i);
            Lamina.ajustado(g, l.que, x - Math.min(ANCHO, Lamina.ancho(l.que, 24)) / 2, y - 22, 24, ANCHO, Lamina.GRIS);
            float talla = fin ? 40 + 34 * crece : 40;
            float largo = Math.min(ANCHO, Lamina.ancho(l.quien, talla));
            Lamina.ajustado(g, l.quien, x - largo / 2, y + 24 + (fin ? 22 * crece : 0), talla, ANCHO, fin && crece > 0 ? Lamina.ORO : Lamina.HUESO);
        }
        Lamina.opacidad = 1;
        g.flush();
        g.pose().popPose();
    }
}
