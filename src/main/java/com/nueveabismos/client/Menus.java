package com.nueveabismos.client;

import com.mojang.logging.LogUtils;
import com.nueveabismos.juego.Partida;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.server.LanServer;
import net.minecraft.client.server.LanServerDetection;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Menús propios, que ocupan el lugar de los de Minecraft. */
final class Menus {
    private static final String PREFIJO = "nueveabismos_";

    private Menus() {}

    static void abrir(ScreenEvent.Opening e) {
        Screen s = e.getNewScreen();
        if (s instanceof TitleScreen || s instanceof JoinMultiplayerScreen) e.setNewScreen(new Principal());
        else if (s instanceof PauseScreen p && p.showsPauseMenu() && Interfaz.enPartida()) e.setNewScreen(new Pausa());
    }

    private static Component t(String clave, Object... datos) { return Component.translatable("menu.nueveabismos." + clave, datos); }

    // --- Partidas guardadas ----------------------------------------------------------------

    private record Guardada(String carpeta, String numero, long fecha) {}

    /** Partidas del mod, de la más reciente a la más antigua. Los demás mundos no se muestran ni se tocan. */
    private static List<Guardada> guardadas() {
        List<Guardada> r = new ArrayList<>();
        Path base = Minecraft.getInstance().getLevelSource().getBaseDir();
        if (!Files.isDirectory(base)) return r;
        try (Stream<Path> carpetas = Files.list(base)) {
            for (Path p : (Iterable<Path>) carpetas::iterator) {
                String n = p.getFileName().toString();
                Path datos = p.resolve("level.dat");
                if (n.startsWith(PREFIJO) && Files.isRegularFile(datos)) {
                    r.add(new Guardada(n, n.substring(PREFIJO.length()), Files.getLastModifiedTime(datos).toMillis()));
                }
            }
        } catch (IOException ex) {
            LogUtils.getLogger().warn("No se pudieron leer las partidas", ex);
        }
        r.sort(Comparator.comparingLong(Guardada::fecha).reversed());
        return r;
    }

    static void nuevaPartida(Screen anterior) {
        Minecraft mc = Minecraft.getInstance();
        int n = 1;
        while (Files.exists(mc.getLevelSource().getBaseDir().resolve(PREFIJO + n))) n++;
        LevelSettings ajustes = new LevelSettings("Nueve Abismos " + n, GameType.ADVENTURE, false, Difficulty.NORMAL, false,
                Partida.reglas(), WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(PREFIJO + n, ajustes, new WorldOptions(9, false, false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(Partida.MUNDO).value().createWorldDimensions(), anterior);
    }

    private static void continuar(Guardada g) {
        Minecraft mc = Minecraft.getInstance();
        mc.createWorldOpenFlows().openWorld(g.carpeta, () -> mc.setScreen(new Principal()));
    }

    // --- Pantallas -------------------------------------------------------------------------

    private abstract static class Base extends Screen {
        private int siguiente;

        Base(Component titulo) { super(titulo); }

        int izquierda() { return Math.max(20, width / 12); }

        void columna(int y) { siguiente = y; }

        Fondo.Boton boton(Component texto, Runnable accion) {
            var b = addRenderableWidget(new Fondo.Boton(izquierda(), siguiente, 190, texto, accion));
            siguiente += 22;
            return b;
        }

        @Override public void renderBackground(GuiGraphics g, int x, int y, float parcial) { Fondo.pozo(g); }
    }

    static final class Principal extends Base {
        Principal() { super(Component.literal("Nueve Abismos")); }

        @Override
        protected void init() {
            List<Guardada> g = guardadas();
            columna(Math.max(96, height / 2 - 30));
            boton(t("continuar"), () -> {
                if (g.size() == 1) continuar(g.getFirst());
                else minecraft.setScreen(new Partidas(g));
            }).active = !g.isEmpty();
            boton(t("nueva"), () -> nuevaPartida(this));
            boton(t("unirse"), () -> minecraft.setScreen(new Unirse()));
            boton(t("opciones"), () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
            boton(t("salir"), minecraft::stop);
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            Fondo.titulo(g, izquierda() + 8, Math.max(20, height / 2 - 106));
        }

        @Override public boolean shouldCloseOnEsc() { return false; }
    }

    private static final class Partidas extends Base {
        private final List<Guardada> lista;

        Partidas(List<Guardada> lista) {
            super(t("continuar"));
            this.lista = lista;
        }

        @Override
        protected void init() {
            columna(50);
            DateFormat f = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
            int caben = Math.max(1, (height - 100) / 22);
            for (Guardada g : lista.subList(0, Math.min(caben, lista.size()))) {
                boton(t("partida", g.numero, f.format(new Date(g.fecha))), () -> continuar(g));
            }
            boton(CommonComponents.GUI_BACK, this::onClose);
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            Fondo.texto(g, title, izquierda() + 8, 24, 1.6F, Fondo.ORO);
        }

        @Override public void onClose() { minecraft.setScreen(new Principal()); }
    }

    /** Busca la partida del hermano en la red local; la dirección a mano es por si el router la oculta. */
    private static final class Unirse extends Base {
        private final LanServerDetection.LanServerList encontradas = new LanServerDetection.LanServerList();
        private LanServerDetection.LanServerDetector detector;
        private List<LanServer> lista = List.of();
        private EditBox direccion;

        Unirse() { super(t("unirse")); }

        @Override
        protected void init() {
            if (detector == null) {
                try {
                    detector = new LanServerDetection.LanServerDetector(encontradas);
                    detector.start();
                } catch (IOException ex) {
                    LogUtils.getLogger().warn("No se puede buscar en la red local", ex);
                }
            }
            columna(66);
            for (LanServer s : lista.subList(0, Math.min(4, lista.size()))) {
                boton(Component.literal(s.getMotd()), () -> conectar(s.getAddress()));
            }
            String escrito = direccion == null ? "" : direccion.getValue();
            direccion = addRenderableWidget(new EditBox(font, izquierda() + 8, height - 82, 170, 18, t("direccion")));
            direccion.setMaxLength(128);
            direccion.setHint(t("direccion"));
            direccion.setValue(escrito);
            columna(height - 58);
            boton(t("conectar"), () -> { if (!direccion.getValue().isBlank()) conectar(direccion.getValue().trim()); });
            boton(CommonComponents.GUI_BACK, this::onClose);
        }

        @Override
        public void tick() {
            List<LanServer> nuevas = encontradas.takeDirtyServers();
            if (nuevas == null) return;
            lista = nuevas;
            rebuildWidgets();
        }

        private void conectar(String donde) {
            ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(donde),
                    new ServerData("Nueve Abismos", donde, ServerData.Type.LAN), false, null);
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            Fondo.texto(g, title, izquierda() + 8, 24, 1.6F, Fondo.ORO);
            g.drawString(font, t(lista.isEmpty() ? "buscando" : "encontradas"), izquierda() + 8, 50, Fondo.HUESO);
        }

        @Override
        public void removed() {
            if (detector != null) detector.interrupt();
            detector = null;
        }

        @Override public void onClose() { minecraft.setScreen(new Principal()); }
    }

    private static final class Pausa extends Base {
        Pausa() { super(t("pausa")); }

        @Override
        protected void init() {
            columna(height / 2 - 30);
            boton(t("seguir"), this::onClose);
            boton(t("opciones"), () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
            boton(t(minecraft.isLocalServer() ? "guardar" : "desconectar"), () -> {
                boolean propia = minecraft.isLocalServer();
                minecraft.level.disconnect();
                if (propia) minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
                else minecraft.disconnect();
                minecraft.setScreen(new Principal());
            });
        }

        @Override
        public void renderBackground(GuiGraphics g, int x, int y, float parcial) {
            g.fillGradient(0, 0, width, height, 0xD0101418, 0xB0201410);
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            Fondo.texto(g, title, izquierda() + 8, height / 2F - 62, 2, Fondo.ORO);
        }
    }
}
