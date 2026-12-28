package com.nueveabismos.client;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.almas.PaquetesAlmas;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/** Altar de ánimas: cinco copas, una por bendición. */
final class PantallaAltar extends Pantalla {
    private static final ResourceLocation LOSA = NueveAbismos.id("textures/gui/losa.png");
    private Bendicion elegida = Bendicion.ALIENTO;

    PantallaAltar() { super("menu.nueveabismos.altar"); }

    @Override public void tick() { if (minecraft.player == null || !minecraft.player.isAlive() || !Interfaz.juntoAlAltar()) onClose(); }

    @Override
    public boolean keyPressed(int tecla, int codigo, int modificadores) {
        if (!Controles.REMATAR.matches(tecla, codigo)) return super.keyPressed(tecla, codigo, modificadores);
        onClose();
        return true;
    }

    @Override
    void pintar(GuiGraphics g) {
        float mx = margenX(), my = margenY();
        Bendicion lleva = Bendicion.de(AlmasHud.estado.bendicion());
        Lamina.rect(g, -mx - 2, -my - 2, 1924 + 2 * mx, 1084 + 2 * my, 0xFF060609);
        Fondo.pozo(g, -1180 - mx, -1040 - my, 3800 + 2 * mx, 0x38FFFFFF);
        Lamina.centrado(g, title, 960, 104, 56, Lamina.HUESO);
        Lamina.centrado(g, t("altar.pie"), 960, 150, 25, Lamina.GRIS);
        Lamina.precioCentrado(g, AlmasHud.propias(), 960, 207, 38, Lamina.VERDE);
        Lamina.imagen(g, LOSA, 160, 558, 1600, 250, 0, 0, 1, 1, -1);
        float ahora = System.nanoTime() / 1_000_000L % 3_600_000L / 1000F;
        for (Bendicion b : Bendicion.values()) copa(g, b, lleva, ahora);
        Lamina.filete(g, 420, 1500, 832, 0xFF8C8375);
        Lamina.centrado(g, Component.translatable(elegida.clave()), 960, 878, 36, Lamina.VERDE);
        Lamina.centrado(g, Component.translatable(elegida.clave() + ".texto"), 960, 920, 26, Lamina.HUESO);
        Lamina.centrado(g, lleva != null ? t("altar.lleva", Component.translatable(lleva.clave())) : t("altar.una"), 960, 954, 21, lleva != null ? Lamina.ORO : Lamina.GRIS);
        boolean puede = lleva == null && AlmasHud.propias() >= elegida.coste;
        int cual = elegida.ordinal();
        botonPrecio(g, 960, 1014, 340, t("ofrecer"), elegida.coste, Lamina.VERDE,
                puede ? () -> PacketDistributor.sendToServer(new PaquetesAlmas.Compra(PaquetesAlmas.Que.BENDICION, cual)) : null);
        Lamina.tecla(g, Controles.REMATAR.getTranslatedKeyMessage(), 1660, 1014, Lamina.HUESO);
        Lamina.texto(g, t("cerrar"), 1692, 1022, 23, Lamina.GRIS);
    }

    private void copa(GuiGraphics g, Bendicion b, Bendicion lleva, float ahora) {
        boolean marcada = b == elegida, arde = b == lleva;
        float x = 360 + b.ordinal() * 300, y = marcada ? 400 : 430;
        boolean sobre = zona(x, 560, 250, 470, () -> elegida = b);
        Lamina.pieza(g, Pieza.COPA, x - 68, y + 70, 136, 560 - y, -1);
        float viva = (arde ? 0.95F : marcada ? 0.6F : sobre ? 0.4F : 0.22F) * (0.9F + 0.1F * Mth.sin(ahora * 5 + b.ordinal() * 2)), alto = (marcada || arde ? 200 : 172) * (1 + 0.04F * Mth.sin(ahora * 7 + b.ordinal()));
        Lamina.pieza(g, Pieza.LLAMA, x - 65, y + 88 - alto, 130, alto, (int) (viva * 255) << 24 | 0x8FE3D0);
        Lamina.medalla(g, x, y, 54, marcada || arde ? Lamina.Traza.TIENE : Lamina.Traza.PUEDE, Lamina.VERDE);
        if (marcada) Lamina.elegida(g, x, y, 54);
        Lamina.icono(g, Pieza.de(b), x, y, 54, marcada || arde ? Lamina.VERDE : Lamina.HUESO);
        Lamina.centrado(g, Component.translatable(b.clave()), x, 732, 27, marcada ? Lamina.VERDE : Lamina.HUESO);
        Lamina.precioCentrado(g, b.coste, x, 776, 26, AlmasHud.propias() >= b.coste ? Lamina.VERDE : Lamina.NIEGA);
    }
}
