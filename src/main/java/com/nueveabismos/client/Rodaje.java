package com.nueveabismos.client;

import com.mojang.logging.LogUtils;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Solo para las pruebas: los dos juegos se conectan solos, siguen un guion y hacen fotos. Lo lanza herramientas/ver.py,
 * que explica las órdenes. En el juego normal no hace nada.
 */
final class Rodaje {
    private static final String GUION = System.getProperty("nueveabismos.tomas");
    private static List<String> lineas;
    private static int yo, linea, espera = 60, suelta, toma = -1, retratada;
    private static boolean entrando, empezado, hecho;
    private static KeyMapping pulsada;
    private static Path carpeta;

    private Rodaje() {}

    static void registrar() {
        if (GUION == null) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            try {
                tick(Minecraft.getInstance());
            } catch (IOException | RuntimeException x) {
                LogUtils.getLogger().error("RODAJE roto en la línea {}", linea, x);
                Minecraft.getInstance().stop();
            }
        });
    }

    private static void tick(Minecraft mc) throws IOException {
        if (hecho) return;
        if (lineas == null) {
            lineas = Files.readAllLines(Path.of(GUION)).stream().map(String::strip).filter(l -> !l.isEmpty() && !l.startsWith("#")).toList();
            yo = mc.getUser().getName().equals("Jugador2") ? 2 : 1;
            carpeta = mc.gameDirectory.toPath().toAbsolutePath().normalize().getParent();
        }
        if (mc.player == null || mc.getConnection() == null) {
            // el otro juego ha acabado y ha cerrado la partida: no queda nada que retratar
            if (empezado) {
                hecho = true;
                mc.stop();
            } else if (!entrando && mc.screen != null && mc.getOverlay() == null) entrar(mc);
            return;
        }
        var servidor = mc.getSingleplayerServer();
        Path puerto = carpeta.resolve("puerto");
        if (servidor != null && servidor.isPublished() && !Files.exists(puerto)) Files.writeString(puerto, "" + servidor.getPort());
        if (mc.screen instanceof ElegirHermano && mc.player.tickCount % 20 == 0) PacketDistributor.sendToServer(new Paquetes.Eleccion(yo));
        if (!empezado) {
            empezado = mc.level.players().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).count() == 2 && mc.screen == null;
            return;
        }
        if (suelta > 0 && --suelta == 0) pulsada.setDown(false);
        if (espera > 0) espera--;
        if (toma >= 0 && espera == 0) {
            if (EscenaCliente.llevaToma() < toma || EscenaCliente.numero() == retratada) return;
            toma = -1;
            retratada = EscenaCliente.numero();
        }
        while (espera == 0 && toma < 0 && !hecho) {
            if (linea == lineas.size()) {
                hecho = true;
                mc.stop();
            } else orden(mc, lineas.get(linea++));
        }
    }

    private static void entrar(Minecraft mc) throws IOException {
        if (yo == 1) {
            entrando = true;
            Menus.nuevaPartida(mc.screen, Dificultad.DESCENSO);
            return;
        }
        Path puerto = carpeta.resolve("puerto");
        if (!Files.exists(puerto)) return;
        String donde = "localhost:" + Files.readString(puerto);
        if (donde.endsWith(":")) return;
        entrando = true;
        ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(donde), new ServerData("tomas", donde, ServerData.Type.LAN), false, null);
    }

    private static void orden(Minecraft mc, String l) throws IOException {
        if (l.startsWith("1:") || l.startsWith("2:")) {
            if (l.charAt(0) - '0' != yo) return;
            l = l.substring(2).strip();
        }
        if (l.startsWith("/")) {
            mc.getConnection().sendCommand(l.substring(1));
            return;
        }
        String[] p = l.split("\\s+");
        switch (p[0]) {
            case "espera" -> espera = Integer.parseInt(p[1]);
            case "toma" -> toma = Integer.parseInt(p[1]);
            case "mira" -> {
                mc.player.setYRot(Float.parseFloat(p[1]));
                mc.player.setXRot(Float.parseFloat(p[2]));
                // la cámara puede ir suelta del personaje
                Camara.mirar(Float.parseFloat(p[1]), Float.parseFloat(p[2]));
            }
            case "pulsa" -> {
                if (pulsada != null) pulsada.setDown(false);
                pulsada = java.util.Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().equals(p[1])).findFirst().orElseThrow(() -> new IllegalArgumentException("no hay tecla " + p[1]));
                // las faenas y las citas escuchan el teclado, no la acción
                if (EscenaCliente.pulsado(pulsada.getKey(), org.lwjgl.glfw.GLFW.GLFW_PRESS)) return;
                pulsada.setDown(true);
                KeyMapping.click(pulsada.getKey());
                // y las de combate, también
                if (p[1].startsWith("key.nueveabismos.") || p[1].equals("key.attack")) Controles.pulsado(pulsada.getKey(), org.lwjgl.glfw.GLFW.GLFW_PRESS);
                suelta = p.length > 2 ? Integer.parseInt(p[2]) : 2;
            }
            // «mando A+LB 10», «mando - 30 0 -1 0 0»: botones (o «-»), ticks y los dos sticks
            case "mando" -> {
                int botones = 0;
                if (!p[1].equals("-")) for (String b : p[1].split("\\+")) botones |= 1 << MandoEjes.Boton.valueOf(b).ordinal();
                float[] e = new float[4];
                for (int i = 0; i < 4 && 3 + i < p.length; i++) e[i] = Float.parseFloat(p[3 + i]);
                Mando.simular(botones, e[0], e[1], e[2], e[3], Integer.parseInt(p[2]));
            }
            case "pausa" -> mc.setScreen(new Menus.Pausa(null));
            case "boton" -> {
                String que = l.substring(6);
                for (var b : mc.screen.children()) if (b instanceof net.minecraft.client.gui.components.AbstractWidget w && w.getMessage().getString().equals(que)) {
                    w.onClick(w.getX() + 1, w.getY() + 1);
                    return;
                }
                throw new IllegalArgumentException("no hay botón " + que);
            }
            case "foto" -> {
                Screenshot.grab(mc.gameDirectory, p[1] + ".png", mc.getMainRenderTarget(), t -> {});
                Files.writeString(carpeta.resolve("fotos.txt"), yo + " " + p[1] + " " + mc.getFps() + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
            default -> throw new IllegalArgumentException("orden desconocida: " + l);
        }
    }
}
