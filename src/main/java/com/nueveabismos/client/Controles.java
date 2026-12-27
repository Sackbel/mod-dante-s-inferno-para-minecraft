package com.nueveabismos.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Paquetes.Tipo;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class Controles {
    private static final String CATEGORIA = "key.categories.nueveabismos";
    static final KeyMapping FIJAR = tecla("fijar", InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE);
    static final KeyMapping PESADO = tecla("pesado", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R);
    static final KeyMapping ESQUIVAR = tecla("esquivar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT);
    static final KeyMapping CAMARA = tecla("camara", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V);

    private static final int TICKS_PARA_CARGAR = 5;
    private static final int ESPERA_ESQUIVA = 14;
    private static int pesadoPulsado, proximaEsquiva, ultimoTickMov = -1;
    private static boolean cargando, bloqueando;

    private Controles() {}

    private static KeyMapping tecla(String nombre, InputConstants.Type tipo, int codigo) {
        return new KeyMapping("key.nueveabismos." + nombre, KeyConflictContext.IN_GAME, tipo, codigo, CATEGORIA);
    }

    static void registrarTeclas(RegisterKeyMappingsEvent e) {
        e.register(FIJAR);
        e.register(PESADO);
        e.register(ESQUIVAR);
        e.register(CAMARA);
    }

    static void registrarEventos() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(Controles::tick);
        bus.addListener(Controles::interaccion);
        bus.addListener(Controles::rueda);
        bus.addListener(Controles::moverse);
        bus.addListener((InputEvent.MouseButton.Post e) -> pulsado(InputConstants.Type.MOUSE.getOrCreate(e.getButton()), e.getAction()));
        bus.addListener((InputEvent.Key e) -> pulsado(InputConstants.getKey(e.getKey(), e.getScanCode()), e.getAction()));
        bus.addListener((CalculatePlayerTurnEvent e) -> {
            // -1/3 anula el giro del ratón en la fórmula de sensibilidad del juego
            if (Fijado.objetivo() != null) e.setMouseSensitivity(-1 / 3D);
        });
        bus.addListener((RenderFrameEvent.Pre e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) Fijado.fotograma(mc.player, e.getPartialTick().getGameTimeDeltaPartialTick(true));
        });
        bus.addListener(Camara::distancia);
        bus.addListener(Camara::angulos);
        bus.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> Camara.encender(true));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            Fijado.soltar();
            AnimacionJugador.limpiar();
            bloqueando = cargando = false;
            pesadoPulsado = proximaEsquiva = 0;
        });
        Paquetes.alRecibirEstado = Controles::estado;
        Paquetes.alRecibirImpacto = Controles::impacto;
    }

    private static boolean enCombate(Minecraft mc) {
        return mc.player != null && mc.screen == null && mc.player.isAlive() && !mc.player.isSpectator()
                && Combate.armado(mc.player);
    }

    private static void enviar(Tipo tipo, float angulo) {
        PacketDistributor.sendToServer(new Paquetes.Accion(tipo, angulo));
    }

    private static void pulsado(InputConstants.Key tecla, int accion) {
        Minecraft mc = Minecraft.getInstance();
        if (accion == GLFW.GLFW_PRESS && enCombate(mc) && mc.options.keyAttack.isActiveAndMatches(tecla)) {
            enviar(Tipo.LIGERO, 0);
        }
    }

    /** Con la Segadora en la mano, los clics son de combate: no se rompen bloques ni se copia el objeto. */
    private static void interaccion(InputEvent.InteractionKeyMappingTriggered e) {
        if (enCombate(Minecraft.getInstance())) {
            e.setCanceled(true);
            e.setSwingHand(false);
        }
    }

    private static void rueda(InputEvent.MouseScrollingEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (enCombate(mc) && Fijado.objetivo() != null && e.getScrollDeltaY() != 0) {
            Fijado.cambiar(mc.player, e.getScrollDeltaY() < 0 ? 1 : -1);
            e.setCanceled(true);
        }
    }

    private static void tick(ClientTickEvent.Post evento) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        if (j == null) return;
        boolean combate = enCombate(mc);

        while (CAMARA.consumeClick()) Camara.encender(mc.options.getCameraType() == CameraType.FIRST_PERSON);
        while (FIJAR.consumeClick()) if (combate) Fijado.alternar(j);
        if (!Combate.armado(j)) Fijado.soltar();
        Fijado.tick(j);

        boolean bloquear = combate && mc.options.keyUse.isDown();
        if (bloquear != bloqueando) {
            bloqueando = bloquear;
            enviar(bloquear ? Tipo.BLOQUEO_INICIO : Tipo.BLOQUEO_FIN, 0);
        }
        pesado(combate);
        if (proximaEsquiva > 0) proximaEsquiva--;
        while (ESQUIVAR.consumeClick()) if (combate && proximaEsquiva == 0) esquivar(j);
        avanzarConElGolpe(j);
    }

    private static void pesado(boolean combate) {
        boolean clic = false;
        while (PESADO.consumeClick()) clic = true;
        boolean abajo = combate && PESADO.isDown();
        if (abajo && (clic || pesadoPulsado > 0)) {
            if (++pesadoPulsado == TICKS_PARA_CARGAR) {
                cargando = true;
                enviar(Tipo.CARGA_INICIO, 0);
            }
        } else if (pesadoPulsado > 0 || clic) {
            if (cargando) enviar(Tipo.CARGA_FIN, 0);
            else if (combate) enviar(Tipo.PESADO, 0);
            pesadoPulsado = 0;
            cargando = false;
        }
    }

    private static void esquivar(LocalPlayer j) {
        if (AnimacionJugador.movimiento(j) == Movimiento.REMATE || !j.onGround()) return;
        proximaEsquiva = ESPERA_ESQUIVA;
        Input i = j.input;
        float lado = i.left == i.right ? 0 : i.left ? -1 : 1;
        float frente = i.up == i.down ? 0 : i.up ? 1 : -1;
        if (lado == 0 && frente == 0) frente = -1;
        float angulo = (float) (Mth.atan2(lado, frente) * Mth.RAD_TO_DEG);
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot() + angulo).scale(0.85);
        j.setDeltaMovement(d.x, 0.12, d.z);
        enviar(Tipo.ESQUIVAR, angulo);
    }

    /** Impulso corto hacia delante justo antes del impacto; lo mueve el propio cliente para que no haya tirones. */
    private static void avanzarConElGolpe(LocalPlayer j) {
        Movimiento m = AnimacionJugador.movimiento(j);
        int t = (int) AnimacionJugador.tiempo(j);
        if (m.avance <= 0 || t != m.golpe - 3 || ultimoTickMov == t || !j.onGround()) {
            if (t != m.golpe - 3) ultimoTickMov = -1;
            return;
        }
        ultimoTickMov = t;
        if (Fijado.objetivo() != null && j.distanceTo(Fijado.objetivo()) < 1.8F) return;
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot()).scale(m.avance);
        j.setDeltaMovement(j.getDeltaMovement().add(d.x, 0, d.z));
    }

    private static void moverse(MovementInputUpdateEvent e) {
        if (!(e.getEntity() instanceof LocalPlayer j)) return;
        Movimiento m = AnimacionJugador.movimiento(j);
        float f = switch (m) {
            case NINGUNO, ESQUIVA -> 1;
            case BLOQUEO, CARGANDO -> 0.45F;
            case REMATE -> 0;
            default -> 0.3F;
        };
        if (f == 1) return;
        Input i = e.getInput();
        i.forwardImpulse *= f;
        i.leftImpulse *= f;
        i.jumping = false;
        j.setSprinting(false);
    }

    // --- Mensajes del servidor -------------------------------------------------------------

    private static void estado(Paquetes.Estado p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(p.entidad()) instanceof Player j)) return;
        AnimacionJugador.iniciar(j, p.movimiento(), p.angulo());
        if (p.movimiento() != Movimiento.NINGUNO) j.yBodyRot = j.yBodyRotO = j.getYRot();
        if (j == mc.player && p.movimiento() == Movimiento.REMATE && Fijado.objetivo() == null) Fijado.alternar(mc.player);
        if (j == mc.player && p.movimiento().esAtaque() && mc.options.getCameraType().isFirstPerson()) {
            j.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static void impacto(Paquetes.Impacto p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(p.jugador()) instanceof Player j)) return;
        AnimacionJugador.pausar(j, p.fuerza(), mc.getTimer().getGameTimeDeltaPartialTick(true));
        if (j == mc.player) Camara.sacudir(p.fuerza());
    }
}
