package com.nueveabismos.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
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
    private static int pesadoPulsado, proximaEsquiva, ventanaVoltereta;
    private static boolean cargando, bloqueando, avancePendiente;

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
        bus.addListener(Camara::campo);
        bus.addListener(Avisos::capturar);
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
        Camara.tick(j);

        boolean bloquear = combate && mc.options.keyUse.isDown();
        if (bloquear != bloqueando) {
            bloqueando = bloquear;
            enviar(bloquear ? Tipo.BLOQUEO_INICIO : Tipo.BLOQUEO_FIN, 0);
        }
        pesado(combate);
        if (proximaEsquiva > 0) proximaEsquiva--;
        if (ventanaVoltereta > 0) ventanaVoltereta--;
        while (ESQUIVAR.consumeClick()) if (combate) esquivar(j);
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
        if (AnimacionJugador.movimiento(j) == Movimiento.REMATE) return;
        boolean voltereta = ventanaVoltereta > 0;
        if (!voltereta && (proximaEsquiva > 0 || !j.onGround())) return;
        ventanaVoltereta = voltereta ? 0 : Combate.VENTANA_VOLTERETA;
        proximaEsquiva = voltereta ? Combate.ESPERA_VOLTERETA : Combate.ESPERA_PASO;
        Input i = j.input;
        float lado = i.left == i.right ? 0 : i.left ? -1 : 1;
        float frente = i.up == i.down ? 0 : i.up ? 1 : -1;
        if (lado == 0 && frente == 0) frente = -1;
        float angulo = (float) (Mth.atan2(lado, frente) * Mth.RAD_TO_DEG);
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot() + angulo).scale(voltereta ? 0.95 : 0.8);
        j.setDeltaMovement(d.x, voltereta ? 0.1 : 0, d.z);
        enviar(voltereta ? Tipo.VOLTERETA : Tipo.ESQUIVAR, angulo);
    }

    /** Cierra la distancia con el enemigo al golpear; lo mueve el propio cliente para que no haya tirones. */
    private static void avanzarConElGolpe(LocalPlayer j) {
        Movimiento m = AnimacionJugador.movimiento(j);
        if (!avancePendiente || AnimacionJugador.tiempo(j) < m.golpe - 4) return;
        avancePendiente = false;
        if (!j.onGround()) return;
        LivingEntity o = Fijado.objetivo() != null ? Fijado.objetivo() : Fijado.alFrente(j, 5.5, 45);
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot());
        double fuerza = m.avance;
        if (o != null && j.distanceTo(o) < 6) {
            d = o.position().subtract(j.position()).multiply(1, 0, 1);
            // el rozamiento del suelo hace recorrer unas 2,2 veces el impulso
            fuerza = Mth.clamp((d.length() - 1.7) / 2.2, 0, 1.5);
            d = d.normalize();
        }
        j.setDeltaMovement(d.x * fuerza, j.getDeltaMovement().y, d.z * fuerza);
    }

    private static void moverse(MovementInputUpdateEvent e) {
        if (!(e.getEntity() instanceof LocalPlayer j)) return;
        Movimiento m = AnimacionJugador.movimiento(j);
        float f = switch (m) {
            case NINGUNO, PASO, ESQUIVA -> 1;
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
        if (j == mc.player) avancePendiente = p.movimiento().avance > 0;
        if (p.movimiento() != Movimiento.NINGUNO) j.yBodyRot = j.yBodyRotO = j.getYRot();
        if (j == mc.player && p.movimiento() == Movimiento.REMATE && Fijado.objetivo() == null) Fijado.alternar(mc.player);
        if (j == mc.player && p.movimiento().esAtaque() && mc.options.getCameraType().isFirstPerson()) {
            j.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static void impacto(Paquetes.Impacto p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(p.jugador()) instanceof Player j)) return;
        if (mc.level.getEntity(p.otro()) instanceof EnemigoAbismo e && p.fuerza() != Paquetes.Fuerza.BLOQUEADO) {
            e.sacudida.start(e.tickCount);
        }
        AnimacionJugador.pausar(j, p.fuerza(), mc.getTimer().getGameTimeDeltaPartialTick(true));
        if (j == mc.player) Camara.sacudir(p.fuerza());
    }
}
