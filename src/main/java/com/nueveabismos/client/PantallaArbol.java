package com.nueveabismos.client;

import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Arbol.Don;
import com.nueveabismos.almas.Arbol.Rama;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.almas.PaquetesAlmas;
import com.nueveabismos.almas.PaquetesAlmas.Que;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Árbol de habilidades: rama sacra, armas y hechizos, y rama impía. Se abre con Esc en lugar del menú de pausa. */
final class PantallaArbol extends Pantalla {
    private static final float[] COLUMNAS = {98, 248, 398, 548};
    /** Altura de cada nivel y de la raya que lo abre. La sacra sube y la impía baja. */
    private static final float[][] FILAS = {{745, 505, 265}, {285, 525, 765}}, PUERTAS = {{885, 632, 392}, {150, 418, 658}};
    private static final float[] NOMBRES = {850, 207};
    private static final int[] COLORES = {Lamina.SACRA, Lamina.IMPIA};
    private static final String[] ROMANOS = {"I", "II", "III"};

    /** Lo elegido. {@code nivel}: desde 0; en las mejoras de arma no se usa. */
    private record Nodo(Que que, int cual, int nivel) {}

    private Nodo elegido;

    PantallaArbol() { super("menu.nueveabismos.arbol"); }

    private static PaquetesAlmas.Estado estado() { return AlmasHud.estado; }
    private static int arbol() { return estado().arbol(); }
    private static void pedir(Que que, int cual) { PacketDistributor.sendToServer(new PaquetesAlmas.Compra(que, cual)); }
    static Component con(String clave, int nivel) { return Component.translatable(clave).append(" " + ROMANOS[nivel]); }
    static int color(Rama r) { return COLORES[r.ordinal()]; }

    @Override
    void pintar(GuiGraphics g) {
        float mx = margenX(), my = margenY();
        Lamina.rect(g, -mx - 2, -my - 2, 1924 + 2 * mx, 1084 + 2 * my, 0xFF060709);
        Fondo.pozo(g, -760 - mx, -330 - my, 2850 + 2 * mx, 0x33FFFFFF);
        Fondo.horizontal(g, -mx, -my, 640, 1080 + my, 0x806B4D17, 0x006B4D17);
        Fondo.horizontal(g, 1280, -my, 1920 + mx, 1080 + my, 0x00651610, 0x99651610);
        for (Rama r : Rama.values()) rama(g, r);
        centro(g);
        pie(g);
    }

    // --- Ramas -----------------------------------------------------------------------------

    private void rama(GuiGraphics g, Rama r) {
        int i = r.ordinal(), abierto = Arbol.abierto(arbol(), r), color = COLORES[i];
        float dx = i == 0 ? 0 : 1274, medio = 323 + dx;
        Lamina.centrado(g, Component.translatable(r.clave()), medio, 88, 54, color);
        for (int n = 0; n < Arbol.NIVELES; n++) {
            boolean ya = n < abierto;
            float y = PUERTAS[i][n];
            Lamina.filete(g, 40 + dx, 606 + dx, y, ya ? color : Lamina.APAGADO);
        }
        for (int c = 0; c < 4; c++) {
            Don d = Don.de(i * 4 + c);
            float x = COLUMNAS[c] + dx;
            int nivel = d.en(arbol());
            for (int n = 0; n < 2; n++) {
                float a = Math.min(FILAS[i][n], FILAS[i][n + 1]);
                Lamina.rect(g, x - 5, a, 10, 240, 0xFF0A0A0C);
                Lamina.rect(g, x - 2, a, 4, 240, n + 1 < nivel ? color : 0xFF45413C);
            }
            Lamina.centrado(g, Component.translatable(d.clave()), x, NOMBRES[i], 25, Lamina.HUESO);
        }
        for (int n = 0; n < Arbol.NIVELES; n++) puerta(g, r, n, medio, PUERTAS[i][n], abierto);
        for (int c = 0; c < 4; c++) for (int n = 0; n < Arbol.NIVELES; n++) don(g, Don.de(i * 4 + c), n, COLUMNAS[c] + dx, FILAS[i][n]);
    }

    private void puerta(GuiGraphics g, Rama r, int n, float x, float y, int abierto) {
        boolean ya = n < abierto;
        Nodo nodo = new Nodo(Que.NIVEL, r.ordinal(), n);
        float w = ya ? 210 : 340;
        boolean sobre = zona(x, y, w, 46, () -> elegido = nodo);
        int color = color(r);
        Lamina.placa(g, x, y, w, nodo.equals(elegido) ? Lamina.HUESO : ya || sobre ? color : Lamina.APAGADO);
        Component t = t("nivel", ROMANOS[n]);
        if (ya) Lamina.centrado(g, t, x, y + 8, 23, color);
        else {
            Lamina.centrado(g, t, x - 88, y + 8, 23, Lamina.HUESO);
            Lamina.centrado(g, t("abrir"), x + 12, y + 7, 19, Lamina.GRIS);
            Lamina.precio(g, Arbol.costeNivel(n), x + 82, y + 8, 23, n == abierto && AlmasHud.propias() >= Arbol.costeNivel(n) ? Lamina.VERDE : Lamina.NIEGA);
        }
    }

    private void don(GuiGraphics g, Don d, int n, float x, float y) {
        int nivel = d.en(arbol()), color = color(d.rama);
        boolean tiene = n < nivel, puede = n == nivel && Arbol.disponible(arbol(), d);
        Nodo nodo = new Nodo(Que.DON, d.ordinal(), n);
        boolean sobre = zona(x, y, 100, 100, () -> elegido = nodo), marcado = nodo.equals(elegido);
        Lamina.medalla(g, x, y, 40, tiene ? Lamina.Traza.TIENE : puede ? Lamina.Traza.PUEDE : Lamina.Traza.CERRADA, color);
        if (marcado) Lamina.elegida(g, x, y, 40);
        Lamina.icono(g, Pieza.de(d), x, y, 40, tiene ? color : puede || marcado || sobre ? Lamina.HUESO : 0xFF5B564D);
        if (tiene) return;
        int coste = Arbol.costeDon(n);
        Lamina.rect(g, x - 38, y + 52, 76, 32, 0xF0100E10);
        Lamina.precioCentrado(g, coste, x, y + 75, 21, puede && AlmasHud.propias() >= coste ? Lamina.VERDE : puede ? Lamina.NIEGA : Lamina.APAGADO);
    }

    // --- Centro ----------------------------------------------------------------------------

    /** Las armas que ya lleva. */
    private List<Arma> armas() {
        List<Arma> r = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Arma a = Arma.de(minecraft.player.getInventory().getItem(i));
            if (a != null) r.add(a);
        }
        return r;
    }

    private void centro(GuiGraphics g) {
        List<Arma> armas = armas();
        Hermano h = armas.isEmpty() ? Hermano.NINGUNO : Interfaz.hermano(armas.getFirst());
        if (h != Hermano.NINGUNO) Lamina.centrado(g, Component.translatable(h.clave()), 960, 62, 34, Lamina.HUESO);
        Lamina.precioCentrado(g, AlmasHud.propias(), 960, 115, 38, Lamina.VERDE);
        for (int i = 0; i < armas.size(); i++) arma(g, armas.get(i), armas.size() == 1 ? 960 : i == 0 ? 812 : 1108);
        Lamina.filete(g, 680, 1240, 640, Lamina.APAGADO);
        Lamina.centrado(g, t("hechizos"), 960, 680, 24, Lamina.GRIS);
        hueco(g, 0, 872, Controles.MAGIA1);
        hueco(g, 1, 1048, Controles.MAGIA2);
    }

    private void arma(GuiGraphics g, Arma a, float x) {
        int compradas = estado().mejoras(), forma = Mejora.forma(compradas, a), coste = Mejora.coste(compradas, a);
        Fondo.resplandor(g, x, 250, 150, 125, 0.28F);
        g.flush();
        Lamina.objeto(g, Mejora.muestra(a, forma), x, 245, 180, 1);
        Lamina.centrado(g, a.objeto().getDescription(), x, 374, 30, Lamina.HUESO);
        Lamina.centrado(g, t("forma", ROMANOS[forma - 1], (forma - 1) * 10), x, 402, 19, Lamina.GRIS);
        for (int i = 0; i < Mejora.POR_ARMA; i++) {
            Mejora m = Mejora.de(a, i);
            boolean tiene = m.en(compradas);
            float y = 446 + i * 47;
            Nodo nodo = new Nodo(Que.MEJORA, m.ordinal(), 0);
            boolean sobre = zona(x, y, 280, 44, () -> elegido = nodo), marcado = nodo.equals(elegido);
            if (marcado || sobre) Lamina.rect(g, x - 140, y - 21, 280, 42, marcado ? 0x40E8E0CC : 0x20E8E0CC);
            Lamina.centrada(g, Pieza.ROMBO, x - 118, y, 24, 24, tiene ? Lamina.VERDE : 0xFF8C8375);
            if (!tiene) Lamina.centrada(g, Pieza.ROMBO, x - 118, y, 18, 18, 0xFF0C0B0E);
            Lamina.ajustado(g, Component.translatable(m.clave()), x - 96, y + 7, 20, tiene ? 230 : 160, tiene ? Lamina.VERDE : Lamina.HUESO);
            if (!tiene) Lamina.precio(g, coste, x + 84, y + 7, 20, AlmasHud.propias() >= coste ? Lamina.VERDE : Lamina.NIEGA);
        }
    }

    private void hueco(GuiGraphics g, int h, float x, KeyMapping tecla) {
        Don d = Arbol.equipado(arbol(), h);
        Don nuevo = paraEquipar(h);
        boolean sobre = zona(x, 752, 120, 130, () -> {
            if (nuevo != null && estado().libre()) pedir(Que.EQUIPAR, h * 8 + nuevo.ordinal());
        });
        Lamina.medalla(g, x, 752, 46, d != null ? Lamina.Traza.TIENE : Lamina.Traza.CERRADA, d != null ? color(d.rama) : Lamina.HUESO);
        if (sobre && nuevo != null && estado().libre()) Lamina.elegida(g, x, 752, 46);
        if (d != null) Lamina.icono(g, Pieza.de(d), x, 752, 46, color(d.rama));
        Lamina.tecla(g, tecla.getTranslatedKeyMessage(), x, 812, Lamina.HUESO);
        Lamina.centrado(g, d != null ? con(d.clave(), d.en(arbol()) - 1) : t("hueco"), x, 860, 21, d != null ? Lamina.HUESO : Lamina.APAGADO);
    }

    /** Al pulsar un hueco se pone el hechizo elegido o, si no hay ninguno, el siguiente de los comprados. */
    private Don paraEquipar(int h) {
        Don actual = Arbol.equipado(arbol(), h), marcado = elegido != null && elegido.que == Que.DON ? Don.de(elegido.cual) : null;
        if (marcado != null && marcado.hechizo && marcado != actual && marcado.en(arbol()) > 0) return marcado;
        int total = Don.values().length, desde = actual == null ? total - 1 : actual.ordinal();
        for (int i = 1; i <= total; i++) {
            Don d = Don.de((desde + i) % total);
            if (d.hechizo && d != actual && d.en(arbol()) > 0) return d;
        }
        return null;
    }

    // --- Pie -------------------------------------------------------------------------------

    private void pie(GuiGraphics g) {
        float mx = margenX();
        Lamina.rect(g, -mx - 2, 922, 1924 + 2 * mx, 160 + margenY(), 0xE0060609);
        Lamina.filete(g, 0, 1920, 922, 0xFF8C8375);
        boton(g, 1475, 1000, 220, t("opciones"), Lamina.HUESO, () -> minecraft.setScreen(new Menus.Pausa(this)));
        boton(g, 1735, 1000, 220, t("volver"), Lamina.HUESO, this::onClose);
        Lamina.tecla(g, Component.literal("Esc"), 1735, 1052, Lamina.HUESO);
        if (elegido == null) {
            Lamina.parrafo(g, t(estado().libre() ? "arbol.ayuda" : "arbol.pelea"), 60, 985, 24, 1000, false, Lamina.GRIS);
            return;
        }
        int cual = elegido.cual, n = elegido.nivel, a = arbol(), coste, color = Lamina.VERDE;
        boolean tiene, puede;
        Component nombre, texto, falta;
        Pieza icono = Pieza.ALMA;
        switch (elegido.que) {
            case DON -> {
                Don d = Don.de(cual);
                color = color(d.rama);
                icono = Pieza.de(d);
                tiene = n < d.en(a);
                puede = n == d.en(a) && Arbol.disponible(a, d);
                coste = Arbol.costeDon(n);
                nombre = con(d.clave(), n);
                texto = Component.translatable(d.clave() + "." + (n + 1));
                falta = tiene ? t(d.hechizo ? "arbol.equipar" : "comprada")
                        : n == 0 ? t("requiere.nivel", ROMANOS[n]) : t("requiere", con(d.clave(), n - 1), ROMANOS[n]);
            }
            case NIVEL -> {
                Rama r = Rama.values()[cual];
                int abierto = Arbol.abierto(a, r);
                color = color(r);
                tiene = n < abierto;
                puede = n == abierto;
                coste = Arbol.costeNivel(n);
                nombre = Component.translatable(r.clave()).append(": ").append(t("nivel", ROMANOS[n]));
                texto = t("nivel.texto", ROMANOS[n]);
                falta = tiene ? t("abierto") : n == 0 ? Component.empty() : t("requiere.nivel", ROMANOS[n - 1]);
            }
            default -> {
                Mejora m = Mejora.de(cual);
                tiene = m.en(estado().mejoras());
                puede = !tiene;
                coste = Mejora.coste(estado().mejoras(), m.arma);
                nombre = Component.translatable(m.clave());
                texto = Component.translatable(m.clave() + ".texto");
                falta = tiene ? t("comprada") : t("mejora.pie");
            }
        }
        if (!estado().libre() && !tiene) falta = t("arbol.pelea");
        Lamina.medalla(g, 98, 1000, 44, Lamina.Traza.TIENE, color);
        if (icono == Pieza.ALMA) Lamina.alma(g, 98, 1000, 1.5F);
        else Lamina.icono(g, icono, 98, 1000, 44, color);
        Lamina.texto(g, nombre, 172, 966, 31, color);
        float y = Lamina.parrafo(g, texto, 172, 998, 22, 730, false, Lamina.HUESO);
        Lamina.texto(g, falta, 172, Math.max(y, 1030) + 2, 18, Lamina.GRIS);
        if (tiene) return;
        boolean compra = puede && estado().libre() && AlmasHud.propias() >= coste;
        Que que = elegido.que;
        botonPrecio(g, 1110, 1000, 330, t(que == Que.NIVEL ? "abrir.boton" : "comprar"), coste, color, compra ? () -> pedir(que, cual) : null);
    }
}
