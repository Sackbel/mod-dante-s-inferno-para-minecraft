package com.nueveabismos.client;

import com.mojang.logging.LogUtils;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Guardadas;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import com.nueveabismos.mixin.DesconexionAcceso;
import java.io.IOException;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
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
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Menús propios, que ocupan el lugar de los de Minecraft. */
final class Menus {
    private Menus() {}

    static void abrir(ScreenEvent.Opening e) {
        Screen s = e.getNewScreen();
        if (s instanceof TitleScreen || s instanceof JoinMultiplayerScreen) e.setNewScreen(new Principal());
        else if (s != null && s.getClass() == DisconnectedScreen.class) e.setNewScreen(new Desconectado(((DesconexionAcceso) s).nueveabismos$detalles().reason()));
        else if (s instanceof PauseScreen p && p.showsPauseMenu() && Interfaz.enPartida()) e.setNewScreen(new PantallaArbol());
    }

    /** Las pantallas de Minecraft que quedan, como las opciones, comparten la escena cuando no hay partida. */
    static void fondo(ScreenEvent.BackgroundRendered e) {
        if (Minecraft.getInstance().level == null && !(e.getScreen() instanceof Base)) Fondo.escena(e.getGuiGraphics(), 0.7F);
    }

    private static Component t(String clave, Object... datos) { return Component.translatable("menu.nueveabismos." + clave, datos); }

    // --- Partidas guardadas ----------------------------------------------------------------

    private static List<Guardadas.Partida> guardadas() { return Guardadas.listar(Minecraft.getInstance().getLevelSource().getBaseDir()); }

    private static Component lugar(Progreso p) {
        boolean prologo = p.nivel() == Progreso.PROLOGO;
        Component zona = Component.translatable("zona.nueveabismos." + (prologo ? "prologo" : p.nivel()) + "." + p.zona()), dificultad = Component.translatable(p.dificultad().clave());
        if (p.nivel() > Circulos.BASE) return t("partida.circulo", p.nivel() - Circulos.BASE, zona, dificultad);
        return prologo ? t("partida.prologo", zona, dificultad) : t("partida.lugar", p.nivel() + 1, zona, dificultad);
    }

    static void nuevaPartida(Screen anterior, Dificultad d) {
        Minecraft mc = Minecraft.getInstance();
        String carpeta = Guardadas.libre(mc.getLevelSource().getBaseDir());
        LevelSettings ajustes = new LevelSettings("Nueve Abismos " + Guardadas.numero(carpeta), GameType.ADVENTURE, false, Difficulty.NORMAL, false,
                Partida.reglas(), WorldDataConfiguration.DEFAULT);
        Partida.nueva = d;
        mc.createWorldOpenFlows().createFreshLevel(carpeta, ajustes, new WorldOptions(9, false, false),
                r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(Partida.MUNDO).value().createWorldDimensions(), anterior);
    }

    private static void continuar(Guardadas.Partida p) {
        Minecraft mc = Minecraft.getInstance();
        Partida.nueva = null;
        mc.createWorldOpenFlows().openWorld(p.carpeta(), () -> mc.setScreen(new Principal()));
    }

    // --- Pantallas -------------------------------------------------------------------------

    private abstract static class Base extends Screen {
        private int siguiente;

        Base(Component titulo) { super(titulo); }

        int izquierda() { return Math.max(16, width / 16); }

        void columna(int y) { siguiente = y; }

        Fondo.Boton boton(Component texto, Runnable accion) { return boton(texto, null, accion); }

        Fondo.Boton boton(Component texto, Component detalle, Runnable accion) {
            int alto = detalle == null ? 20 : 28;
            var b = addRenderableWidget(new Fondo.Boton(izquierda(), siguiente, 190, alto, texto, detalle, accion));
            siguiente += alto + 1;
            return b;
        }

        /** Párrafo a la izquierda; devuelve dónde acaba. */
        int parrafo(GuiGraphics g, Component texto, int x, int y, int ancho, int color) {
            for (var linea : font.split(texto, ancho)) {
                g.drawString(font, linea, x, y, color);
                y += 11;
            }
            return y;
        }

        float velo() { return 0.55F; }

        /** El ratón mueve la selección del teclado: así nunca hay dos botones encendidos. */
        @Override
        public void mouseMoved(double x, double y) {
            if (getFocused() instanceof EditBox) return;
            for (var c : children()) if (c instanceof Fondo.Boton b && b.active && b.isMouseOver(x, y) && getFocused() != b) setFocused(b);
        }

        @Override public void renderBackground(GuiGraphics g, int x, int y, float parcial) { Fondo.escena(g, velo()); }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            encabezado(g);
        }

        void encabezado(GuiGraphics g) {
            Fondo.texto(g, Fondo.letra(title), izquierda() + 8, 20, 1.7F, Fondo.ORO);
            Fondo.horizontal(g, izquierda() + 8, 41, izquierda() + 230, 42, 0xC0E0A94A, 0x00E0A94A);
        }

        @Override public void onClose() { minecraft.setScreen(new Principal()); }
    }

    static final class Principal extends Base {
        Principal() { super(Component.literal("Nueve Abismos")); }

        private int altoTitulo() { return Mth.clamp(height * 3 / 10, 60, 130); }

        @Override
        protected void init() {
            List<Guardadas.Partida> g = guardadas();
            int arriba = Math.max(6, height / 24), hueco = height - arriba - altoTitulo() - 134;
            columna(arriba + altoTitulo() + Mth.clamp(hueco / 3, 4, 40));
            if (!g.isEmpty()) boton(t("continuar"), lugar(g.getFirst().progreso()), () -> continuar(g.getFirst()));
            boton(t("nueva"), () -> minecraft.setScreen(new Elector()));
            boton(t("partidas"), () -> minecraft.setScreen(new Partidas(0, null))).active = !g.isEmpty();
            boton(t("unirse"), () -> minecraft.setScreen(new Unirse()));
            boton(t("opciones"), () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
            boton(t("salir"), minecraft::stop);
        }

        @Override float velo() { return 0; }

        @Override void encabezado(GuiGraphics g) { Fondo.titulo(g, izquierda() + 8, Math.max(6, height / 24), altoTitulo()); }

        @Override public boolean shouldCloseOnEsc() { return false; }
    }

    /** Dificultad de la partida nueva: a la izquierda los nombres y a la derecha lo que cambia. */
    private static final class Elector extends Base {
        private final List<Fondo.Boton> opciones = new ArrayList<>();
        private int vista = Dificultad.DESCENSO.ordinal();

        Elector() { super(t("dificultad")); }

        @Override
        protected void init() {
            opciones.clear();
            columna(58);
            for (Dificultad d : Dificultad.values()) {
                Fondo.Boton b = boton(Component.translatable(d.clave()), () -> nuevaPartida(this, d));
                b.setWidth(130);
                opciones.add(b);
            }
            columna(height - 34);
            boton(CommonComponents.GUI_BACK, this::onClose);
            setInitialFocus(opciones.get(vista));
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            for (int i = 0; i < opciones.size(); i++) if (opciones.get(i).isFocused()) vista = i;
            for (int i = 0; i < opciones.size(); i++) if (opciones.get(i).isHovered()) vista = i;
            Dificultad d = Dificultad.de(vista);
            int px = izquierda() + 146, ancho = Math.min(230, width - px - 16), color = new int[] {Fondo.VERDE, Fondo.ORO, 0xFFE07A3C, Fondo.ROJO}[vista];
            g.fill(px, 58, px + ancho, 58 + 104, 0xA0101216);
            g.fill(px, 58, px + 1, 58 + 104, color);
            Fondo.texto(g, Fondo.letra(Component.translatable(d.clave())), px + 10, 66, 1.3F, color);
            parrafo(g, Component.translatable(d.clave() + ".texto"), px + 10, 84, ancho - 18, Fondo.HUESO);
            parrafo(g, t("dificultad.nota"), izquierda() + 8, 170, width - izquierda() * 2, Fondo.GRIS);
        }
    }

    private static final class Partidas extends Base {
        private static final int FILA = 32;
        private final Component aviso;
        private int pagina;
        private int paginas = 1;
        private boolean vacia;

        Partidas(int pagina, Component aviso) {
            super(t("partidas"));
            this.pagina = pagina;
            this.aviso = aviso;
        }

        @Override
        protected void init() {
            List<Guardadas.Partida> lista = guardadas();
            vacia = lista.isEmpty();
            int caben = Math.max(1, (height - 100) / FILA);
            paginas = Math.max(1, (lista.size() + caben - 1) / caben);
            pagina = Mth.clamp(pagina, 0, paginas - 1);
            DateFormat f = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
            int y = 52, ancho = Math.min(280, width - izquierda() * 2 - 70);
            for (Guardadas.Partida p : lista.subList(pagina * caben, Math.min(lista.size(), (pagina + 1) * caben))) {
                addRenderableWidget(new Fondo.Boton(izquierda(), y, ancho, FILA - 2, t("partida", p.numero()),
                        t("partida.detalle", lugar(p.progreso()), f.format(new Date(p.fecha()))), () -> continuar(p)));
                addRenderableWidget(new Fondo.Boton(izquierda() + ancho + 6, y, 64, FILA - 2, t("borrar"), null,
                        () -> minecraft.setScreen(new Borrar(p, pagina)))).color(Fondo.ROJO);
                y += FILA;
            }
            int abajo = height - 34;
            addRenderableWidget(new Fondo.Boton(izquierda(), abajo, 80, 20, CommonComponents.GUI_BACK, null, this::onClose));
            if (paginas == 1) return;
            addRenderableWidget(new Fondo.Boton(izquierda() + 90, abajo, 110, 20, t("anterior"), null, () -> pasar(-1))).active = pagina > 0;
            addRenderableWidget(new Fondo.Boton(izquierda() + 204, abajo, 100, 20, t("siguiente"), null, () -> pasar(1))).active = pagina < paginas - 1;
        }

        private void pasar(int d) {
            pagina += d;
            rebuildWidgets();
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            if (vacia) g.drawString(font, t("sin_partidas"), izquierda() + 8, 58, Fondo.HUESO);
            if (aviso != null) g.drawString(font, aviso, izquierda() + 8, height - 46, Fondo.ROJO);
            if (paginas > 1) g.drawString(font, t("pagina", pagina + 1, paginas), izquierda() + 316, height - 28, Fondo.GRIS);
        }
    }

    /** Confirmación: el botón que ya está elegido es el que conserva la partida. */
    private static final class Borrar extends Base {
        private final Guardadas.Partida partida;
        private final int pagina;

        Borrar(Guardadas.Partida partida, int pagina) {
            super(t("borrar.titulo", partida.numero()));
            this.partida = partida;
            this.pagina = pagina;
        }

        @Override
        protected void init() {
            columna(112);
            setInitialFocus(boton(t("borrar.no"), this::onClose));
            columna(140);
            boton(t("borrar.si"), this::borrar).color(Fondo.ROJO);
        }

        private void borrar() {
            Component aviso = null;
            try {
                Guardadas.borrar(minecraft.getLevelSource(), partida.carpeta());
            } catch (IOException ex) {
                LogUtils.getLogger().warn("No se pudo borrar {}", partida.carpeta(), ex);
                aviso = t("borrar.error", partida.numero());
            }
            minecraft.setScreen(new Partidas(pagina, aviso));
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            g.drawString(font, lugar(partida.progreso()), izquierda() + 8, 54, Fondo.GRIS);
            parrafo(g, t("borrar.texto"), izquierda() + 8, 72, Math.min(300, width - izquierda() * 2), Fondo.HUESO);
        }

        @Override public void onClose() { minecraft.setScreen(new Partidas(pagina, null)); }
    }

    /** Última partida ajena a la que se entró, para volver tras un corte. */
    private static String ultima;

    private static void conectar(Screen desde, String donde) {
        ultima = donde;
        ConnectScreen.startConnecting(desde, Minecraft.getInstance(), ServerAddress.parseString(donde),
                new ServerData("Nueve Abismos", donde, ServerData.Type.LAN), false, null);
    }

    private static final class Desconectado extends Base {
        private final Component motivo;

        Desconectado(Component motivo) {
            super(t("desconexion"));
            this.motivo = motivo;
        }

        @Override
        protected void init() {
            columna(136);
            boton(t("volver_entrar"), () -> conectar(this, ultima)).active = ultima != null;
            boton(t("buscar"), () -> minecraft.setScreen(new Unirse()));
            boton(t("inicio"), this::onClose);
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            int ancho = Math.min(320, width - izquierda() * 2);
            int abajo = 54;
            for (var linea : font.split(motivo, ancho).stream().limit(3).toList()) {
                g.drawString(font, linea, izquierda() + 8, abajo, Fondo.ROJO);
                abajo += 11;
            }
            parrafo(g, t("desconexion.texto"), izquierda() + 8, abajo + 6, ancho, Fondo.HUESO);
        }

        @Override public boolean shouldCloseOnEsc() { return false; }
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
                boton(Component.literal(s.getMotd()), () -> conectar(this, s.getAddress()));
            }
            String escrito = direccion == null ? "" : direccion.getValue();
            direccion = addRenderableWidget(new EditBox(font, izquierda() + 8, height - 82, 170, 18, t("direccion")));
            direccion.setMaxLength(128);
            direccion.setHint(t("direccion"));
            direccion.setValue(escrito);
            columna(height - 58);
            boton(t("conectar"), () -> { if (!direccion.getValue().isBlank()) conectar(this, direccion.getValue().trim()); });
            boton(CommonComponents.GUI_BACK, this::onClose);
        }

        @Override
        public void tick() {
            List<LanServer> nuevas = encontradas.takeDirtyServers();
            if (nuevas == null) return;
            lista = nuevas;
            rebuildWidgets();
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            g.drawString(font, t(lista.isEmpty() ? "buscando" : "encontradas"), izquierda() + 8, 50, Fondo.HUESO);
        }

        @Override
        public void removed() {
            if (detector != null) detector.interrupt();
            detector = null;
        }
    }

    /** Con la partida detrás, que no se detiene. */
    private abstract static class EnPartida extends Base {
        EnPartida(Component titulo) { super(titulo); }

        @Override
        public void renderBackground(GuiGraphics g, int x, int y, float parcial) {
            g.fillGradient(0, 0, width, height, 0x90101418, 0x90201410);
            Fondo.horizontal(g, 0, 0, width * 0.6F, height, 0xE0060709, 0x00060709);
        }

        @Override void encabezado(GuiGraphics g) { Fondo.texto(g, Fondo.letra(title), izquierda() + 8, height / 2F - 66, 2, Fondo.ORO); }
        @Override public boolean isPauseScreen() { return false; }
    }

    /** Por si se atascan. Lo que haga falta ver lo decide el servidor. */
    private static final class Saltar extends EnPartida {
        private final Screen anterior;

        Saltar(Screen anterior) {
            super(t("saltar.titulo"));
            this.anterior = anterior;
        }

        @Override
        protected void init() {
            columna(height / 2 + 22);
            setInitialFocus(boton(t("saltar.no"), this::onClose));
            boton(t("saltar.si"), () -> {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.nueveabismos.combate.Paquetes.Saltar());
                minecraft.setScreen(null);
            });
        }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            parrafo(g, t("saltar.texto"), izquierda() + 8, height / 2 - 40, Math.min(300, width - izquierda() * 2), Fondo.HUESO);
        }

        @Override public void onClose() { minecraft.setScreen(anterior); }
    }

    /** Se abre desde el árbol. */
    static final class Pausa extends EnPartida {
        private final Screen anterior;

        Pausa(Screen anterior) {
            super(t("pausa"));
            this.anterior = anterior;
        }

        @Override
        protected void init() {
            columna(height / 2 - 22);
            boton(t("seguir"), () -> minecraft.setScreen(null));
            boton(t("saltar"), () -> minecraft.setScreen(new Saltar(this))).setWidth(230);
            boton(t("ajustes"), () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
            boton(t(minecraft.isLocalServer() ? "guardar" : "desconectar"), () -> {
                boolean propia = minecraft.isLocalServer();
                minecraft.level.disconnect();
                if (propia) minecraft.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
                else minecraft.disconnect();
                minecraft.setScreen(new Principal());
            });
        }

        @Override public void onClose() { minecraft.setScreen(anterior); }

        @Override
        public void render(GuiGraphics g, int x, int y, float parcial) {
            super.render(g, x, y, parcial);
            g.drawString(font, t("dificultad.actual", Component.translatable(Interfaz.dificultad().clave())), izquierda() + 8, height / 2 - 40, Fondo.GRIS);
        }
    }
}
