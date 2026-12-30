package com.nueveabismos.client;

import static org.lwjgl.glfw.GLFW.*;

import com.nueveabismos.client.MandoEjes.Accion;
import com.nueveabismos.client.MandoEjes.Boton;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFWGamepadState;

/**
 * El mando, leído con GLFW. Cada juego lee el suyo y solo con su ventana delante. Los botones aprietan las mismas acciones
 * que el teclado, así que escenas, faenas y citas los entienden sin saber que hay mando.
 */
final class Mando {
    /** Grados por segundo con el stick derecho a tope. */
    private static final float GIRO = 220, CABECEO = 150;
    /** Alturas de ventana que recorre el cursor de los menús en un segundo. */
    private static final float CURSOR = 0.9F;
    private static final Boton[] BOTONES = Boton.values();
    /** En el orden de {@link Boton}; los gatillos son ejes y van aparte. */
    private static final int[] GLFW_BOTON = {GLFW_GAMEPAD_BUTTON_A, GLFW_GAMEPAD_BUTTON_B, GLFW_GAMEPAD_BUTTON_X, GLFW_GAMEPAD_BUTTON_Y,
            GLFW_GAMEPAD_BUTTON_LEFT_BUMPER, GLFW_GAMEPAD_BUTTON_RIGHT_BUMPER, -1, -1, GLFW_GAMEPAD_BUTTON_LEFT_THUMB,
            GLFW_GAMEPAD_BUTTON_RIGHT_THUMB, GLFW_GAMEPAD_BUTTON_DPAD_UP, GLFW_GAMEPAD_BUTTON_DPAD_RIGHT, GLFW_GAMEPAD_BUTTON_DPAD_DOWN,
            GLFW_GAMEPAD_BUTTON_DPAD_LEFT, GLFW_GAMEPAD_BUTTON_START};

    private static GLFWGamepadState estado;
    private static final boolean[] abajo = new boolean[BOTONES.length], ahora = new boolean[BOTONES.length];
    /** Lo que hizo cada botón al apretarlo: es lo que hay que soltar, aunque entretanto cambie el modificador. */
    private static final Accion[] haciendo = new Accion[BOTONES.length];
    private static final float[] ejes = new float[4], izquierdo = new float[2], derecho = new float[2];
    private static float empuje;
    private static boolean usando, playstation, corriendo, furia, golpeListo = true, clic;
    private static Screen pantalla;
    private static double cursorX, cursorY;
    private static boolean moviendoCursor;
    private static long ultimo, buscar;
    private static int mando = -1;

    // para las fotos: un mando de mentira
    private static int simulados, quedan;
    private static final float[] simulado = new float[4];

    private Mando() {}

    static boolean usando() { return usando; }

    /** Se ha tocado el teclado o el ratón: los avisos vuelven a sus teclas. */
    static void teclado() { usando = false; }

    /** Cuánto empuja el stick izquierdo hacia delante y hacia la izquierda. */
    static float adelante() { return -izquierdo[1]; }

    static float lado() { return -izquierdo[0]; }

    static boolean anda() { return empuje > 0; }

    /** El botón de ataque ligero no carga, aunque se deje apretado: para eso está el pesado. */
    static boolean sostiene(Accion a) {
        for (int i = 0; i < BOTONES.length; i++) if (abajo[i] && haciendo[i] == a) return true;
        return false;
    }

    static void simular(int botones, float lx, float ly, float rx, float ry, int ticks) {
        simulados = botones;
        simulado[0] = lx;
        simulado[1] = ly;
        simulado[2] = rx;
        simulado[3] = ry;
        quedan = ticks;
    }

    static void tick() { if (quedan > 0) quedan--; }

    /** Deja en {@code ahora} y {@code ejes} lo que tiene el mando; false si no hay mando que leer. */
    private static boolean leer(Minecraft mc) {
        if (quedan > 0) {
            for (int i = 0; i < BOTONES.length; i++) ahora[i] = (simulados & 1 << i) != 0;
            System.arraycopy(simulado, 0, ejes, 0, 4);
            return true;
        }
        if (!mc.isWindowActive()) return false;
        if (mando < 0 || !glfwJoystickIsGamepad(mando)) {
            // sin mando no hace falta preguntar en cada fotograma
            long t = System.nanoTime();
            if (t - buscar < 1_000_000_000L) return false;
            buscar = t;
            mando = -1;
            for (int i = GLFW_JOYSTICK_1; i <= GLFW_JOYSTICK_LAST && mando < 0; i++) if (glfwJoystickIsGamepad(i)) mando = i;
            if (mando < 0) return false;
            String n = String.valueOf(glfwGetGamepadName(mando));
            playstation = n.contains("PS") || n.contains("DualSense") || n.contains("DualShock") || n.contains("Sony");
        }
        if (estado == null) estado = GLFWGamepadState.create();
        if (!glfwGetGamepadState(mando, estado)) return false;
        for (int i = 0; i < BOTONES.length; i++) if (GLFW_BOTON[i] >= 0) ahora[i] = estado.buttons(GLFW_BOTON[i]) == GLFW_PRESS;
        ahora[Boton.LT.ordinal()] = MandoEjes.gatillo(abajo[Boton.LT.ordinal()], estado.axes(GLFW_GAMEPAD_AXIS_LEFT_TRIGGER));
        ahora[Boton.RT.ordinal()] = MandoEjes.gatillo(abajo[Boton.RT.ordinal()], estado.axes(GLFW_GAMEPAD_AXIS_RIGHT_TRIGGER));
        for (int i = 0; i < 4; i++) ejes[i] = estado.axes(GLFW_GAMEPAD_AXIS_LEFT_X + i);
        return true;
    }

    static void fotograma(Minecraft mc) {
        long t = System.nanoTime();
        float dt = Math.min(0.1F, (t - ultimo) / 1e9F);
        ultimo = t;
        if (!leer(mc)) {
            soltar();
            return;
        }
        empuje = MandoEjes.radial(ejes[0], ejes[1], MandoEjes.IZQUIERDO_DENTRO, MandoEjes.FUERA, izquierdo);
        float mirada = MandoEjes.radial(ejes[2], ejes[3], MandoEjes.DERECHO_DENTRO, MandoEjes.FUERA, derecho);
        if (empuje > 0 || mirada > 0) usando = true;
        // al abrir o cerrar una pantalla se suelta todo: lo que siga apretado no cuenta hasta volver a apretarlo
        if (mc.screen != pantalla) {
            soltarAcciones();
            pantalla = mc.screen;
            clic = moviendoCursor = false;
        }
        for (int i = 0; i < BOTONES.length; i++) {
            if (ahora[i] == abajo[i]) continue;
            abajo[i] = ahora[i];
            if (abajo[i]) usando = true;
            if (mc.screen != null) enMenu(mc, BOTONES[i], abajo[i]);
            else if (abajo[i]) apretar(mc, i);
            else dejar(mc, i);
            // si eso ha abierto o cerrado una pantalla, el resto espera al fotograma siguiente
            if (mc.screen != pantalla) return;
        }
        if (mc.screen != null) {
            cursor(mc, dt);
            return;
        }
        if (corriendo && empuje == 0) {
            corriendo = false;
            Controles.CORRER.setDown(false);
        }
        // otras teclas pueden haberse soltado por su cuenta: lo apretado sigue apretado
        if (corriendo) Controles.CORRER.setDown(true);
        for (int i = 0; i < BOTONES.length; i++) if (abajo[i] && haciendo[i] != null) sujetar(mc, haciendo[i], true);
        camara(mc, mirada, dt);
    }

    private static void camara(Minecraft mc, float mirada, float dt) {
        if (mc.player == null) return;
        if (Fijado.objetivo() != null) {
            // con alguien fijado, un golpe de stick a un lado cambia de enemigo
            if (Math.abs(ejes[2]) < 0.3F) golpeListo = true;
            else if (golpeListo && Math.abs(ejes[2]) > 0.7F) {
                golpeListo = false;
                Fijado.cambiar(mc.player, ejes[2] > 0 ? 1 : -1);
            }
            return;
        }
        if (mirada == 0 || EscenaCliente.activa()) return;
        // curva suave: cerca del centro se apunta fino
        double x = derecho[0] * mirada * GIRO * dt / 0.15, y = derecho[1] * mirada * CABECEO * dt / 0.15;
        if (mc.options.invertYMouse().get()) y = -y;
        if (Camara.libre()) Camara.girar(x, y);
        else mc.player.turn(x, y);
    }

    private static void apretar(Minecraft mc, int i) {
        Boton b = BOTONES[i];
        // L3 y R3 a la vez: la Furia
        if ((b == Boton.L3 && abajo[Boton.R3.ordinal()]) || (b == Boton.R3 && abajo[Boton.L3.ordinal()])) {
            furia = true;
            pulsar(Controles.FURIA);
            return;
        }
        Accion a = MandoEjes.accion(b, abajo[Boton.LT.ordinal()], EscenaCliente.decidiendo());
        haciendo[i] = a;
        switch (a) {
            case NADA -> {}
            case FIJAR -> furia = false; // se fija al soltar, por si venía la Furia
            case CORRER -> {
                corriendo = true;
                Controles.CORRER.setDown(true);
            }
            case PESADO -> Controles.pesado(true);
            case CAMARA -> {
                if (!EscenaCliente.activa() && mc.player != null) Camara.encender(mc.options.getCameraType().isFirstPerson());
            }
            case PAUSA -> {
                if (mc.level != null) mc.pauseGame(false);
            }
            case ESQUIVAR -> {
                mc.options.keyJump.setDown(true);
                pulsar(Controles.ESQUIVAR);
            }
            default -> pulsar(tecla(mc, a));
        }
    }

    private static void dejar(Minecraft mc, int i) {
        Accion a = haciendo[i];
        haciendo[i] = null;
        if (BOTONES[i] == Boton.L3 || BOTONES[i] == Boton.R3) {
            if (a == Accion.FIJAR && !furia && Controles.enCombate(mc)) Fijado.alternar(mc.player);
            return;
        }
        if (a == null) return;
        switch (a) {
            case NADA, CAMARA, PAUSA -> {}
            case PESADO -> Controles.pesado(false);
            default -> {
                sujetar(mc, a, false);
                KeyMapping k = a == Accion.ESQUIVAR ? Controles.ESQUIVAR : tecla(mc, a);
                Controles.pulsado(k.getKey(), GLFW_RELEASE);
            }
        }
    }

    private static void sujetar(Minecraft mc, Accion a, boolean si) {
        switch (a) {
            case NADA, FIJAR, CORRER, PESADO, CAMARA, PAUSA -> {}
            case ESQUIVAR -> {
                Controles.ESQUIVAR.setDown(si);
                mc.options.keyJump.setDown(si);
            }
            default -> tecla(mc, a).setDown(si);
        }
    }

    private static KeyMapping tecla(Minecraft mc, Accion a) {
        return switch (a) {
            case USAR -> Controles.REMATAR;
            case LIGERO -> mc.options.keyAttack;
            case GUARDIA -> mc.options.keyUse;
            case ESPECIAL -> Controles.ESPECIAL;
            case HECHIZO1 -> Controles.MAGIA1;
            case HECHIZO2 -> Controles.MAGIA2;
            case AGACHAR -> Controles.AGACHAR;
            case OPCION1 -> mc.options.keyHotbarSlots[0];
            case OPCION2 -> mc.options.keyHotbarSlots[1];
            case OPCION3 -> mc.options.keyHotbarSlots[2];
            case OPCION4 -> mc.options.keyHotbarSlots[3];
            default -> throw new IllegalStateException("sin tecla: " + a);
        };
    }

    private static void pulsar(KeyMapping k) {
        k.setDown(true);
        Controles.pulsado(k.getKey(), GLFW_PRESS);
    }

    private static void soltarAcciones() {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < BOTONES.length; i++) if (haciendo[i] != null) {
            // al soltar sin querer no se fija a nadie
            furia = true;
            dejar(mc, i);
        }
        if (corriendo) Controles.CORRER.setDown(false);
        corriendo = false;
    }

    /** El mando se ha ido, o la ventana: nada se queda apretado. */
    static void soltar() {
        soltarAcciones();
        java.util.Arrays.fill(abajo, false);
        izquierdo[0] = izquierdo[1] = empuje = 0;
    }

    // --- Menús -----------------------------------------------------------------------------

    private static double enPantalla(Minecraft mc, double x) { return x * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth(); }

    private static double enAltura(Minecraft mc, double y) { return y * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight(); }

    private static void enMenu(Minecraft mc, Boton b, boolean apretado) {
        Screen s = mc.screen;
        if (!moviendoCursor) {
            cursorX = mc.mouseHandler.xpos();
            cursorY = mc.mouseHandler.ypos();
        }
        if (b == Boton.A) {
            if (apretado) {
                clic = true;
                s.mouseClicked(enPantalla(mc, cursorX), enAltura(mc, cursorY), 0);
            } else if (clic) {
                clic = false;
                s.mouseReleased(enPantalla(mc, cursorX), enAltura(mc, cursorY), 0);
            }
        } else if (apretado && (b == Boton.B || b == Boton.START)) {
            s.keyPressed(GLFW_KEY_ESCAPE, 0, 0);
        }
    }

    private static void cursor(Minecraft mc, float dt) {
        if (empuje == 0) {
            moviendoCursor = false;
            return;
        }
        if (!moviendoCursor) {
            cursorX = mc.mouseHandler.xpos();
            cursorY = mc.mouseHandler.ypos();
            moviendoCursor = true;
        }
        double paso = empuje * mc.getWindow().getScreenHeight() * CURSOR * dt;
        double x = Math.clamp(cursorX + izquierdo[0] * paso, 0, mc.getWindow().getScreenWidth() - 1);
        double y = Math.clamp(cursorY + izquierdo[1] * paso, 0, mc.getWindow().getScreenHeight() - 1);
        if (clic) mc.screen.mouseDragged(enPantalla(mc, x), enAltura(mc, y), 0, enPantalla(mc, x - cursorX), enAltura(mc, y - cursorY));
        cursorX = x;
        cursorY = y;
        glfwSetCursorPos(mc.getWindow().getWindow(), x, y);
    }

    // --- Avisos ----------------------------------------------------------------------------

    /** Lo que hay que apretar para esa acción, en el mando o en el teclado, según lo último que se haya tocado. */
    static Component nombre(KeyMapping k) {
        String s = usando ? boton(k) : null;
        return s == null ? k.getTranslatedKeyMessage() : Component.literal(s);
    }

    /** Cómo se cierra un menú. */
    static Component cerrar() { return Component.literal(!usando ? "Esc" : playstation ? "○" : "B"); }

    private static String boton(KeyMapping k) {
        var o = Minecraft.getInstance().options;
        String x = playstation ? "□" : "X", y = playstation ? "△" : "Y", lt = playstation ? "L2" : "LT";
        if (k == Controles.REMATAR) return playstation ? "○" : "B";
        if (k == Controles.ESQUIVAR || k == o.keyJump) return playstation ? "✕" : "A";
        if (k == o.keyAttack) return x;
        if (k == o.keyUse) return playstation ? "L1" : "LB";
        if (k == Controles.ESPECIAL) return playstation ? "R1" : "RB";
        if (k == Controles.MAGIA1) return lt + "+" + x;
        if (k == Controles.MAGIA2) return lt + "+" + y;
        if (k == Controles.AGACHAR) return playstation ? "R2" : "RT";
        if (k == Controles.FURIA) return "L3+R3";
        if (k == Controles.CORRER) return "L3";
        if (k == Controles.FIJAR) return "R3";
        if (k == Controles.CAMARA) return "↑";
        for (int i = 0; i < 4; i++) if (k == o.keyHotbarSlots[i]) {
            // fuera de las decisiones solo hay dos armas, a izquierda y derecha
            if (EscenaCliente.decidiendo()) return new String[] {"←", "↑", "→", "↓"}[i];
            return i == 0 ? "←" : i == 1 ? "→" : null;
        }
        return null;
    }

    /** Para las teclas que nombran los mensajes del servidor. */
    static Supplier<Component> resolver(String nombre) {
        Supplier<Component> teclado = KeyMapping.createNameSupplier(nombre);
        return () -> {
            if (usando) for (KeyMapping k : Minecraft.getInstance().options.keyMappings) if (k.getName().equals(nombre)) return nombre(k);
            return teclado.get();
        };
    }
}
