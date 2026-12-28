package com.nueveabismos.client;

import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Arbol.Don;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Magia;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Jefe;
import com.nueveabismos.juego.Hermano;
import java.util.Arrays;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Medalla del arma, vida, magia, Furia, hechizos y bendición, abajo a la izquierda; el hermano, arriba. */
final class Hud {
    private static final float CALMA = 0.5F;
    private static float furia, furiaVista, brillo, magia = 1, magiaVista = 1, vidaVista = 1, vidaAntes = 1, viveza = CALMA;
    private static boolean enFuria, pelea;
    /** El que tiene la barra de arriba, y lo que se ve de ella. */
    private static Jefe jefe;
    private static float jefeVista, jefeAntes, jefeSale;
    /** Ticks que faltan para repetir cada hechizo equipado y el especial de cada arma. */
    private static final int[] HECHIZOS = new int[Arbol.HUECOS], ESPECIALES = new int[Arma.values().length];

    private Hud() {}

    static void registrar() {
        // el chat queda por encima de las barras
        NeoForge.EVENT_BUS.addListener((CustomizeGuiOverlayEvent.Chat e) -> {
            if (Interfaz.enPartida()) e.setPosY(Math.min(e.getPosY(), Math.round(e.getWindow().getGuiScaledHeight() * 0.75F)));
        });
        Paquetes.alRecibirFuria = p -> {
            furia = p.carga();
            enFuria = p.activa();
        };
        Paquetes.alRecibirMagia = p -> {
            magia = p.carga();
            HECHIZOS[0] = p.primera();
            HECHIZOS[1] = p.segunda();
        };
        Paquetes.alRecibirEspera = p -> ESPECIALES[Math.floorMod(p.arma(), ESPECIALES.length)] = p.ticks();
    }

    static void limpiar() {
        furia = furiaVista = brillo = 0;
        magia = magiaVista = vidaVista = vidaAntes = 1;
        viveza = CALMA;
        enFuria = pelea = false;
        jefe = null;
        jefeSale = 0;
        Arrays.fill(HECHIZOS, 0);
        Arrays.fill(ESPECIALES, 0);
    }

    static void tick(LocalPlayer j) {
        for (int[] esperas : new int[][] {HECHIZOS, ESPECIALES}) for (int i = 0; i < esperas.length; i++) if (esperas[i] > 0) esperas[i]--;
        if (j != null && j.tickCount % 5 == 0) buscarJefe(j);
        if (j != null && j.tickCount % 4 == 0) pelea = !AlmasHud.estado.libre() || Controles.enPelea(j);
    }

    private static void buscarJefe(LocalPlayer j) {
        Jefe mejor = null;
        for (Entity e : ((ClientLevel) j.level()).entitiesForRendering()) if (e instanceof Jefe b && b.enBarra() && b.isAlive() && b.distanceToSqr(j) < 60 * 60) mejor = b;
        if (mejor == null || mejor == jefe) return;
        jefe = mejor;
        jefeVista = jefeAntes = 0;
        jefeSale = 0;
    }

    /** Nombre, vida, aguante y una muesca donde cambia la pelea. Al morir se vacía y se va. */
    private static void jefe(GuiGraphics g, float w, float dt) {
        if (jefe == null) return;
        boolean vive = jefe.isAlive() && !jefe.isRemoved();
        jefeSale = Mth.lerp(dt * 0.5F, jefeSale, vive ? 1 : 0);
        if (!vive && jefeSale < 0.02F) {
            jefe = null;
            return;
        }
        float vida = vive ? jefe.getHealth() / jefe.getMaxHealth() : 0;
        jefeVista = Mth.lerp(dt, jefeVista, vida);
        jefeAntes = vida > jefeAntes ? vida : Mth.lerp(dt * 0.2F, jefeAntes, vida);
        Lamina.opacidad = jefeSale;
        float largo = 620, x = (w - largo) / 2, y = 78;
        Lamina.centrado(g, jefe.getType().getDescription(), w / 2, y - 14, 30, Lamina.HUESO);
        Lamina.rect(g, x - 5, y - 5, largo + 10, 28, 0xC0101418);
        Lamina.rect(g, x - 5, y - 5, largo + 10, 1.5F, 0xFF7D7468);
        Lamina.rect(g, x - 5, y + 21.5F, largo + 10, 1.5F, 0xFF7D7468);
        Lamina.rect(g, x, y, largo * Mth.clamp(jefeAntes, 0, 1), 12, 0xC0E8D9B0);
        Lamina.rect(g, x, y, largo * jefeVista, 12, 0xFFB3392F);
        Lamina.rect(g, x, y, largo * jefeVista, 4, 0x30FFFFFF);
        Lamina.rect(g, x, y + 14, largo * (jefe.sePuedeRematar() ? 1 : jefe.aguante()), 4, jefe.sePuedeRematar() ? Lamina.VERDE : 0xFFD9C27A);
        Lamina.opacidad = 1;
    }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        if (mc.options.hideGui || j == null || j.isSpectator() || mc.screen instanceof Pantalla) return;
        float dt = Math.min(1, reloj.getRealtimeDeltaTicks() * 0.3F), vida = j.getHealth() / j.getMaxHealth();
        furiaVista = Mth.lerp(dt, furiaVista, furia);
        magiaVista = Mth.lerp(dt, magiaVista, magia);
        vidaVista = Mth.lerp(Math.min(1, dt * 2), vidaVista, vida);
        // la parte perdida se queda un momento a la vista
        vidaAntes = vida > vidaAntes ? vida : Mth.lerp(dt * 0.2F, vidaAntes, vida);
        brillo = Mth.lerp(dt, brillo, enFuria ? 1 : 0);
        viveza = Mth.lerp(dt * 0.6F, viveza, pelea || enFuria ? 1 : CALMA);
        int w = g.guiWidth(), h = g.guiHeight();
        if (brillo > 0.02F) {
            int color = (int) (brillo * 0x70) << 24 | 0x3FBFA8;
            g.fillGradient(0, 0, w, h / 6, color, 0x003FBFA8);
            g.fillGradient(0, h - h / 6, w, h, 0x003FBFA8, color);
        }
        if (!Combate.armado(j)) return;
        float k = Math.min(h / 1080F, w / 1500F);
        g.pose().pushPose();
        if (Interfaz.enPartida()) {
            g.pose().scale(k, k, 1);
            hermanos(g, mc, j);
            jefe(g, w / k, dt);
            Lamina.opacidad = viveza;
            g.pose().translate(44, h / k - 248, 0);
            propio(g, mc, j);
        } else {
            // fuera de la partida manda la interfaz de Minecraft: basta con la Furia
            g.pose().scale(k, k, 1);
            g.pose().translate(-110, h / k - 140, 0);
            barraFuria(g);
        }
        Lamina.opacidad = 1;
        g.flush();
        g.pose().popPose();
    }

    private static void barraFuria(GuiGraphics g) {
        boolean llena = !enFuria && furia >= 1;
        Lamina.barra(g, Pieza.MARCO_FURIA, Pieza.FURIA, 150, 97, furiaVista, 0, enFuria || llena ? -1 : 0xFF9AA8A5);
        if (llena) Lamina.tecla(g, Controles.FURIA.getTranslatedKeyMessage(), 432, 102, Lamina.VERDE);
    }

    private static void propio(GuiGraphics g, Minecraft mc, LocalPlayer j) {
        float vida = j.getHealth() / j.getMaxHealth();
        Lamina.barra(g, Pieza.MARCO_VIDA, Pieza.VIDA, 150, 28, vidaVista, vidaAntes, vida < 0.3F && j.tickCount / 6 % 2 == 0 ? 0xFFFFC0B0 : -1);
        // una marca por corazón
        int corazones = Math.round(j.getMaxHealth() / 2);
        for (int i = 1; i < corazones; i++) Lamina.rect(g, 150 + 390F * i / corazones - 1, 28, 2, 24, 0x60000000);
        Lamina.barra(g, Pieza.MARCO_MAGIA, Pieza.MAGIA, 158, 68, magiaVista, 0, -1);
        barraFuria(g);

        ItemStack enMano = j.getMainHandItem();
        Arma arma = Arma.de(enMano);
        int espera = arma == null ? 0 : ESPECIALES[arma.ordinal()];
        Lamina.medalla(g, 84, 72, 66, pelea && espera == 0 ? Lamina.Traza.TIENE : Lamina.Traza.PUEDE, Lamina.VERDE);
        Lamina.objeto(g, enMano, 84, 72, 88, espera > 0 ? 0.55F : 1);
        encima(g);
        if (espera > 0) sombra(g, 84, 72, 62, espera / (float) Math.max(1, arma.espera()));
        Lamina.centrada(g, Pieza.HUESOS, 84, 72, 156, 156, -1);
        Lamina.tecla(g, Controles.ESPECIAL.getTranslatedKeyMessage(), 84, 142, espera > 0 ? Lamina.APAGADO : Lamina.HUESO);
        g.pose().popPose();

        int otro = j.getInventory().selected == 0 ? 1 : 0;
        ItemStack guardada = j.getInventory().getItem(otro);
        if (Arma.de(guardada) != null) {
            Lamina.medalla(g, 170, 152, 24, Lamina.Traza.PUEDE, Lamina.HUESO);
            Lamina.objeto(g, guardada, 170, 152, 30, 0.85F);
            Lamina.centrado(g, mc.options.keyHotbarSlots[otro].getTranslatedKeyMessage(), 206, 159, 20, Lamina.GRIS);
        }
        hechizo(g, 0, 262, Controles.MAGIA1);
        hechizo(g, 1, 350, Controles.MAGIA2);
        Bendicion b = Bendicion.de(AlmasHud.estado.bendicion());
        if (b != null) {
            Lamina.medalla(g, 430, 152, 22, Lamina.Traza.TIENE, Lamina.VERDE);
            Lamina.icono(g, Pieza.de(b), 430, 152, 22, Lamina.VERDE);
        }
    }

    /** Los objetos se dibujan adelantados: lo que va sobre ellos, más. Quien llama deshace el cambio. */
    private static void encima(GuiGraphics g) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
    }

    private static void hechizo(GuiGraphics g, int hueco, float x, KeyMapping tecla) {
        int arbol = AlmasHud.estado.arbol();
        Don d = Arbol.equipado(arbol, hueco);
        if (d == null) return;
        int color = PantallaArbol.color(d.rama);
        boolean listo = HECHIZOS[hueco] == 0 && magia * Magia.maximo(arbol) >= Magia.coste(d) - 0.5F;
        Lamina.medalla(g, x, 152, 32, listo ? Lamina.Traza.TIENE : Lamina.Traza.CERRADA, color);
        Lamina.icono(g, Pieza.de(d), x, 152, 32, listo ? color : color & 0xFFFFFF | 0x70000000);
        if (HECHIZOS[hueco] > 0) sombra(g, x, 152, 29, HECHIZOS[hueco] / (float) Magia.espera(d));
        Lamina.tecla(g, tecla.getTranslatedKeyMessage(), x, 196, listo ? Lamina.HUESO : Lamina.APAGADO);
    }

    /** Sector oscuro que se va cerrando mientras se recarga. */
    private static void sombra(GuiGraphics g, float x, float y, float r, float parte) { Fondo.sector(g, x, y, r, parte, (int) (0x90 * Lamina.opacidad) << 24); }

    private static void hermanos(GuiGraphics g, Minecraft mc, LocalPlayer j) {
        float y = 82;
        for (Player o : mc.level.players()) {
            Arma a = Arma.de(o);
            if (o == j || a == null) continue;
            Paquetes.Caido p = Caidos.CLIENTE.get(o.getId());
            Hermano h = Interfaz.hermano(a);
            float vida = o.getHealth() / o.getMaxHealth();
            Lamina.opacidad = p != null || vida < 0.5F ? 1 : Math.max(viveza, 0.6F);
            Lamina.medalla(g, 78, y, 34, p != null ? Lamina.Traza.CERRADA : Lamina.Traza.TIENE, Lamina.SACRA);
            Lamina.objeto(g, o.getMainHandItem(), 78, y, 44, p != null ? 0.4F : 1);
            Component nombre = h == Hermano.NINGUNO ? o.getName() : Component.translatable(h.clave());
            Lamina.texto(g, nombre, 132, y - 12, 27, p != null ? Lamina.APAGADO : Lamina.ORO);
            if (p != null) Lamina.texto(g, Component.translatable("hud.nueveabismos.hermano.caido", Mth.ceil(p.quedan() / 20F)), 134, y + 20, 22, Lamina.IMPIA);
            else Lamina.barra(g, Pieza.MARCO_HERMANO, Pieza.VIDA, 134, y + 4, vida, 0, -1);
            y += 96;
        }
    }
}
