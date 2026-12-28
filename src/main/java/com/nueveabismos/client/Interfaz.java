package com.nueveabismos.client;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Partida;
import java.util.Arrays;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.util.HttpUtil;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/** Interfaz de la partida lineal: sustituye a la de Minecraft y muestra vida, especial y hermano caído. */
final class Interfaz {
    static final int MARGEN = 32, ANCHO_VIDA = 110;
    private static final int FONDO = 0xB0101418, ROJO = 0xFFB4382E, ROJO_CLARO = 0xFFE86A55, HUESO = 0xFFE8E0CC, ORO = 0xFFE0A94A, VERDE = 0xFF8FE3D0;
    private static final Set<ResourceLocation> OCULTAS = Set.of(VanillaGuiLayers.HOTBAR, VanillaGuiLayers.EXPERIENCE_BAR,
            VanillaGuiLayers.EXPERIENCE_LEVEL, VanillaGuiLayers.PLAYER_HEALTH, VanillaGuiLayers.ARMOR_LEVEL, VanillaGuiLayers.FOOD_LEVEL,
            VanillaGuiLayers.AIR_LEVEL, VanillaGuiLayers.SELECTED_ITEM_NAME, VanillaGuiLayers.EFFECTS, VanillaGuiLayers.CROSSHAIR);
    private static float vidaMostrada = 1;
    /** Ticks que faltan para repetir el especial de cada arma. */
    private static final int[] ESPERAS = new int[Arma.values().length];
    private static boolean publicada, junto;
    /** Puerto fijo si está libre: así el hermano puede volver a entrar aunque se cierre y abra la partida. */
    private static final int PUERTO = 24899, TICKS_GUARDADO = 50;
    private static Dificultad dificultad = Dificultad.DESCENSO;
    /** Como en {@code Partida.espera()}. */
    private static int espera, guardado;

    private Interfaz() {}

    static void registrar() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((RenderGuiLayerEvent.Pre e) -> { if (enPartida() && OCULTAS.contains(e.getName())) e.setCanceled(true); });
        bus.addListener((ToastAddEvent e) -> { if (enPartida()) e.setCanceled(true); });
        bus.addListener(Interfaz::abrirPantalla);
        bus.addListener(Interfaz::tick);
        Paquetes.alRecibirEspera = p -> ESPERAS[Math.floorMod(p.arma(), ESPERAS.length)] = p.ticks();
        Paquetes.alRecibirReglas = p -> {
            dificultad = Dificultad.de(p.dificultad());
            espera = p.espera();
        };
        Paquetes.alGuardar = () -> guardado = TICKS_GUARDADO;
        Paquetes.alRecibirCaido = Interfaz::caido;
        Paquetes.alRecibirElegir = p -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof ElegirHermano pantalla) pantalla.ocupado(p.ocupado());
            else if (mc.screen == null) mc.setScreen(new ElegirHermano(p.ocupado()));
        };
    }

    static Dificultad dificultad() { return dificultad; }

    static boolean enPartida() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && Partida.es(mc.level);
    }

    static void limpiar() {
        Caidos.CLIENTE.clear();
        Arrays.fill(ESPERAS, 0);
        publicada = junto = false;
        espera = guardado = 0;
        dificultad = Dificultad.DESCENSO;
        vidaMostrada = 1;
    }

    /** Inventario, logros y contactos no existen en este juego. */
    private static void abrirPantalla(ScreenEvent.Opening e) {
        var s = e.getNewScreen();
        if (enPartida() && (s instanceof InventoryScreen || s instanceof CreativeModeInventoryScreen
                || s instanceof AdvancementsScreen || s instanceof SocialInteractionsScreen)) e.setCanceled(true);
    }

    private static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < ESPERAS.length; i++) if (ESPERAS[i] > 0) ESPERAS[i]--;
        if (espera > 0) espera--;
        if (guardado > 0) guardado--;
        Caidos.CLIENTE.replaceAll((id, p) -> p.quedan() > 0 && p.progreso() == 0
                ? new Paquetes.Caido(p.entidad(), p.quedan() - 1, 0) : p);
        if (mc.player != null && mc.player.tickCount % 4 == 0) junto = enPartida() && hayAltar(mc.player);
        // la partida se abre sola en la red local, para que el hermano pueda entrar
        var servidor = mc.getSingleplayerServer();
        if (!publicada && servidor != null && mc.player != null && mc.player.tickCount > 20 && enPartida()) {
            publicada = true;
            if (!servidor.isPublished()) servidor.publishServer(GameType.ADVENTURE, false, HttpUtil.isPortAvailable(PUERTO) ? PUERTO : HttpUtil.getAvailablePort());
        }
    }

    /** Junto a un altar y sin pelea: la tecla de rematar lo abre. */
    static boolean juntoAlAltar() { return junto; }

    private static boolean hayAltar(LocalPlayer j) {
        if (Caidos.caido(j) || Controles.enPelea(j)) return false;
        for (BlockPos p : BlockPos.betweenClosed(j.blockPosition().offset(-3, -1, -3), j.blockPosition().offset(3, 1, 3))) {
            if (j.level().getBlockState(p).is(Registros.ALTAR.get()) && j.distanceToSqr(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) <= Mapa.ALCANCE_ALTAR * Mapa.ALCANCE_ALTAR) return true;
        }
        return false;
    }

    private static void caido(Paquetes.Caido p) {
        Minecraft mc = Minecraft.getInstance();
        if (p.quedan() < 0) Caidos.CLIENTE.remove(p.entidad());
        else Caidos.CLIENTE.put(p.entidad(), p);
        if (mc.player != null && mc.player.getId() == p.entidad()) mc.player.setForcedPose(p.quedan() < 0 ? null : Pose.SWIMMING);
    }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        if (j == null || mc.options.hideGui || j.isSpectator() || !enPartida()) return;
        int h = g.guiHeight(), w = g.guiWidth();
        Arma arma = Arma.de(j);
        if (arma != null) {
            vidaMostrada = Mth.lerp(Math.min(1, reloj.getRealtimeDeltaTicks() * 0.3F), vidaMostrada, j.getHealth() / j.getMaxHealth());
            arma(g, j.getMainHandItem(), arma, h - 29, true);
            int otro = j.getInventory().selected == 0 ? 1 : 0;
            ItemStack guardada = j.getInventory().getItem(otro);
            if (Arma.de(guardada) != null) {
                arma(g, guardada, Arma.de(guardada), h - 55, false);
                g.drawString(mc.font, mc.options.keyHotbarSlots[otro].getTranslatedKeyMessage(), 33, h - 48, 0xFFC9C2B2);
            }
            barra(g, MARGEN, h - 28, ANCHO_VIDA, 8, vidaMostrada, vidaMostrada < 0.3F ? ROJO_CLARO : ROJO);
        }
        // bajo la fila de almas del compañero
        int y = 43;
        for (Player o : mc.level.players()) {
            if (o == j || Arma.de(o) == null) continue;
            barra(g, 8, y, 70, 4, o.getHealth() / o.getMaxHealth(), Caidos.caido(o) ? 0xFF6B6257 : ROJO);
            y += 8;
        }
        if (Controles.apuntando(j) && !Caidos.caido(j)) {
            g.fill(w / 2 - 2, h / 2 - 2, w / 2 + 2, h / 2 + 2, 0x90101418);
            g.fill(w / 2 - 1, h / 2 - 1, w / 2 + 1, h / 2 + 1, HUESO);
        }
        if (guardado > 0) {
            Component t = Component.translatable("hud.nueveabismos.guardado");
            int a = Math.min(255, Math.min(guardado, TICKS_GUARDADO - guardado + 1) * 25), x = w - mc.font.width(t) - 12;
            if (a > 8) {
                g.drawString(mc.font, t, x, h - 18, a << 24 | 0x8FE3D0);
                g.fill(x - 9, h - 16, x - 5, h - 12, a << 24 | 0x8FE3D0);
            }
        }
        Paquetes.Caido yo = Caidos.CLIENTE.get(j.getId());
        if (yo != null) {
            int velo = 0x9A3A0806;
            g.fillGradient(0, 0, w, h / 3, velo, 0x003A0806);
            g.fillGradient(0, h - h / 3, w, h, 0x003A0806, velo);
            centrado(g, mc, Component.translatable("hud.nueveabismos.caido", segundos(yo)), h / 2 - 30, ROJO_CLARO);
            if (yo.progreso() > 0) barra(g, w / 2 - 50, h / 2 - 14, 100, 6, yo.progreso(), VERDE);
            return;
        }
        if (espera != 0) {
            centrado(g, mc, espera < 0 ? Component.translatable("hud.nueveabismos.esperando") : Component.translatable("hud.nueveabismos.reunidos", Mth.ceil(espera / 20F)), 26, espera < 0 ? ORO : VERDE);
            if (espera < 0) centrado(g, mc, Component.translatable("hud.nueveabismos.esperando.texto"), 41, HUESO);
        }
        for (Player o : mc.level.players()) {
            Paquetes.Caido p = Caidos.CLIENTE.get(o.getId());
            if (p == null || o == j) continue;
            boolean cerca = o.distanceTo(j) <= Caidos.ALCANCE;
            centrado(g, mc, cerca ? Component.translatable("hud.nueveabismos.levantar", Controles.REMATAR.getTranslatedKeyMessage())
                    : Component.translatable("hud.nueveabismos.hermano_caido", segundos(p), Math.round(o.distanceTo(j))), 26, cerca ? VERDE : ROJO_CLARO);
            if (p.progreso() > 0) barra(g, w / 2 - 50, 42, 100, 6, p.progreso(), VERDE);
            if (!cerca) Avisos.flecha(g, mc, o, ROJO_CLARO);
            return;
        }
        if (junto && mc.screen == null) {
            centrado(g, mc, Component.translatable("hud.nueveabismos.altar", Controles.REMATAR.getTranslatedKeyMessage()), h / 2 + 34, VERDE);
        } else if (AnimacionJugador.movimiento(j) == Movimiento.BALANCEO) {
            centrado(g, mc, Component.translatable("hud.nueveabismos.soltar", Controles.ESQUIVAR.getTranslatedKeyMessage()), h / 2 + 34, HUESO);
        } else if (Gancho.cercana() != null && Fijado.objetivo() == null) {
            centrado(g, mc, Component.translatable("hud.nueveabismos.enganchar", Controles.ESPECIAL.getTranslatedKeyMessage()), h / 2 + 34, VERDE);
        }
    }

    /** Recuadro de un arma con la espera de su especial. */
    private static void arma(GuiGraphics g, ItemStack objeto, Arma a, int y, boolean enMano) {
        int espera = ESPERAS[a.ordinal()];
        g.fill(7, y, 29, y + 22, FONDO);
        g.renderOutline(7, y, 22, 22, espera > 0 || !enMano ? 0xFF5A5448 : a == Arma.BADAJO || a == Arma.ARCO ? ORO : VERDE);
        g.renderItem(objeto, 10, y + 3);
        if (espera > 0 && a.espera() > 0) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(8, y + 21 - Math.round(20F * espera / a.espera()), 28, y + 21, 0xC0101418);
            g.pose().popPose();
        }
    }

    private static int segundos(Paquetes.Caido p) { return Mth.ceil(p.quedan() / 20F); }

    private static void barra(GuiGraphics g, int x, int y, int ancho, int alto, float parte, int color) {
        g.fill(x - 1, y - 1, x + ancho + 1, y + alto + 1, FONDO);
        int lleno = Math.round(ancho * Mth.clamp(parte, 0, 1));
        g.fill(x, y, x + lleno, y + alto, color);
        g.fill(x, y, x + lleno, y + 1, 0x40FFFFFF);
    }

    private static void centrado(GuiGraphics g, Minecraft mc, Component t, int y, int color) {
        int ancho = mc.font.width(t), x = (g.guiWidth() - ancho) / 2;
        g.fill(x - 5, y - 3, x + ancho + 5, y + 11, FONDO);
        g.drawString(mc.font, t, x, y, color);
    }
}
