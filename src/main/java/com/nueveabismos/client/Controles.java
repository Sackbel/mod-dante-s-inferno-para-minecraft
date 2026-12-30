package com.nueveabismos.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nueveabismos.almas.PaquetesAlmas;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.entidad.FueraDeLaMano;
import java.util.Comparator;
import net.minecraft.client.CameraType;
import com.nueveabismos.juego.Hermano;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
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

/** Controles de combate, de teclado, ratón y mando (ver {@link Mando}). Solo actúan con el arma en la mano; sin ella mandan las teclas normales del juego. */
final class Controles {
    private static final String CATEGORIA = "key.categories.nueveabismos";
    static final KeyMapping FIJAR = tecla("fijar", InputConstants.Type.MOUSE, GLFW.GLFW_MOUSE_BUTTON_MIDDLE);
    static final KeyMapping ESQUIVAR = tecla("esquiva", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SPACE);
    static final KeyMapping REMATAR = tecla("rematar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_E);
    static final KeyMapping CORRER = tecla("correr", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT);
    static final KeyMapping AGACHAR = tecla("agachar", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_CONTROL);
    static final KeyMapping ESPECIAL = tecla("especial", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R);
    static final KeyMapping FURIA = tecla("furia", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G);
    static final KeyMapping MAGIA1 = tecla("magia1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Q);
    static final KeyMapping MAGIA2 = tecla("magia2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F);
    static final KeyMapping CAMARA = tecla("camara", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V);

    private static final int TICKS_PARA_PESADO = 5, MEMORIA_ESQUIVA = 6;
    private static final double RADIO_PELEA = 10;
    private static int ataquePulsado, proximaEsquiva, ventanaVoltereta, esquivaPendiente;
    private static boolean cargando, bloqueando, pesando, avancePendiente, levantando, mudada;
    /** Dirección pedida con las teclas de movimiento, en grados respecto a la cámara; NaN si no hay ninguna. */
    private static float direccion = Float.NaN;

    private Controles() {}

    private static KeyMapping tecla(String nombre, InputConstants.Type tipo, int codigo) {
        return new KeyMapping("key.nueveabismos." + nombre, KeyConflictContext.IN_GAME, tipo, codigo, CATEGORIA);
    }

    static void registrarTeclas(RegisterKeyMappingsEvent e) {
        for (KeyMapping t : new KeyMapping[] {FIJAR, ESQUIVAR, REMATAR, CORRER, AGACHAR, ESPECIAL, FURIA, MAGIA1, MAGIA2, CAMARA}) e.register(t);
    }

    /** Hasta la 0.8.0 la Furia estaba en la Q, y así quedó guardada: si coincide con un hechizo, vuelve a su tecla. */
    private static void mudarFuria() {
        mudada = true;
        if (!FURIA.same(MAGIA1) && !FURIA.same(MAGIA2)) return;
        FURIA.setKey(FURIA.getDefaultKey());
        KeyMapping.resetMapping();
        Minecraft.getInstance().options.save();
    }

    static void registrarEventos() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(Controles::tick);
        bus.addListener(Controles::interaccion);
        bus.addListener(Controles::rueda);
        bus.addListener(Controles::moverse);
        bus.addListener((InputEvent.MouseButton.Post e) -> {
            if (e.getAction() == GLFW.GLFW_PRESS) Mando.teclado();
            pulsado(InputConstants.Type.MOUSE.getOrCreate(e.getButton()), e.getAction());
        });
        bus.addListener((InputEvent.Key e) -> {
            if (e.getAction() == GLFW.GLFW_PRESS) Mando.teclado();
            pulsado(InputConstants.getKey(e.getKey(), e.getScanCode()), e.getAction());
        });
        bus.addListener((CalculatePlayerTurnEvent e) -> {
            // -1/3 anula el giro del ratón en la fórmula de sensibilidad del juego
            if (Fijado.objetivo() != null) e.setMouseSensitivity(-1 / 3D);
        });
        bus.addListener((RenderFrameEvent.Pre e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) Camara.actualizarModo(mc.player);
            // también en el menú principal, sin jugador
            Mando.fotograma(mc);
            if (mc.player == null) return;
            Fijado.fotograma(mc.player, e.getPartialTick().getGameTimeDeltaPartialTick(true));
        });
        bus.addListener(Camara::distancia);
        bus.addListener(Camara::angulos);
        bus.addListener(Camara::campo);
        bus.addListener(Avisos::capturar);
        bus.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> Camara.encender(true));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            Fijado.soltar();
            AnimacionJugador.limpiar();
            Hud.limpiar();
            Gancho.limpiar();
            Interfaz.limpiar();
            EscenaCliente.limpiar();
            Mando.soltar();
            bloqueando = cargando = levantando = pesando = false;
            ataquePulsado = proximaEsquiva = esquivaPendiente = ventanaVoltereta = 0;
        });
        Paquetes.alRecibirEstado = Controles::estado;
        Paquetes.alRecibirImpacto = Controles::impacto;
        Paquetes.alRecibirGancho = Gancho::recibir;
    }

    /** Lleva a su hermano, con armas o sin ellas: la cámara y el andar son los de este juego. */
    static boolean enPersonaje(Player j) { return Combate.armado(j) || Interfaz.enPartida() && Hermano.de(j) != Hermano.NINGUNO; }

    static boolean enCombate(Minecraft mc) {
        return mc.player != null && mc.screen == null && mc.player.isAlive() && !mc.player.isSpectator()
                && Combate.armado(mc.player) && !Caidos.caido(mc.player) && !EscenaCliente.activa();
    }

    /** Hay pelea si se ha fijado a alguien o un enemigo cercano ya va a por algún jugador. */
    static boolean enPelea(Player j) {
        if (j.getAbilities().flying || j.isInWater() || j.isInLava()) return false;
        return j instanceof LocalPlayer && Fijado.objetivo() != null || !j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(RADIO_PELEA),
                o -> o instanceof Enemy && o.isAlive() && (o.isAggressive() || o instanceof EnemigoAbismo e && e.sePuedeRematar())).isEmpty();
    }

    static void enviar(LocalPlayer j, Tipo tipo, float angulo) {
        PacketDistributor.sendToServer(new Paquetes.Accion(tipo, angulo, j.getYRot()));
    }

    static void pulsado(InputConstants.Key tecla, int accion) {
        if (EscenaCliente.pulsado(tecla, accion)) return;
        Minecraft mc = Minecraft.getInstance();
        if (accion != GLFW.GLFW_PRESS) return;
        // esas teclas ahora son de los hechizos: ni tirar el arma al suelo ni pasarla a la otra mano
        if (enCombate(mc) || Interfaz.enPartida()) for (KeyMapping k : new KeyMapping[] {mc.options.keyDrop, mc.options.keySwapOffhand}) {
            if (k.isActiveAndMatches(tecla)) while (k.consumeClick()) { }
        }
        if (!enCombate(mc)) return;
        LocalPlayer j = mc.player;
        if (Gancho.colgado(j)) {
            if (ESQUIVAR.isActiveAndMatches(tecla)) Gancho.soltar(j, true);
            else if (ESPECIAL.isActiveAndMatches(tecla)) especial(j);
            return;
        }
        if (mc.options.keyAttack.isActiveAndMatches(tecla)) {
            ataquePulsado = 1;
            enviar(j, Tipo.LIGERO, encarar(j));
        }
        if (ESQUIVAR.isActiveAndMatches(tecla) && (ventanaVoltereta > 0 || enPelea(j))) esquivaPendiente = MEMORIA_ESQUIVA;
        if (Interfaz.enPartida()) cambiarArma(mc, j, tecla);
        if (ESPECIAL.isActiveAndMatches(tecla)) especial(j);
        if (FURIA.isActiveAndMatches(tecla)) enviar(j, Tipo.FURIA, 0);
        for (KeyMapping k : new KeyMapping[] {MAGIA1, MAGIA2}) {
            if (!k.isActiveAndMatches(tecla)) continue;
            encarar(j);
            enviar(j, k == MAGIA1 ? Tipo.MAGIA1 : Tipo.MAGIA2, 0);
        }
        if (REMATAR.isActiveAndMatches(tecla)) {
            Player caido = Caidos.cercano(j);
            if (caido != null) {
                levantando = true;
                mirar(j, caido);
                enviar(j, Tipo.LEVANTAR_INICIO, 0);
                return;
            }
            LivingEntity victima = rematable(j);
            boolean altar = victima == null && Interfaz.juntoAlAltar();
            if (victima == null && !altar && !enPelea(j)) return;
            // la misma tecla abre el inventario: en plena pelea se descarta esa pulsación
            if (mc.options.keyInventory.isActiveAndMatches(tecla)) while (mc.options.keyInventory.consumeClick()) { }
            if (altar) PacketDistributor.sendToServer(new PaquetesAlmas.Compra(PaquetesAlmas.Que.ALTAR, 0));
            if (victima == null) return;
            mirar(j, victima);
            enviar(j, Tipo.REMATAR, 0);
        }
    }

    /** El ataque pesado del mando: al apretar empieza a cargar; soltado pronto es el pesado, aguantado es el cargado. */
    static void pesado(boolean abajo) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        if (j == null) return;
        if (abajo) {
            if (!enCombate(mc) || Gancho.colgado(j) || cargando) return;
            pesando = true;
            enviar(j, Tipo.CARGA_INICIO, 0);
        } else if (pesando) {
            pesando = false;
            enviar(j, Tipo.CARGA_FIN, enCombate(mc) ? encarar(j) : 0);
        }
    }

    /** Las teclas de la barra de objetos eligen arma; la decide el servidor, así que se descarta la pulsación normal. */
    private static void cambiarArma(Minecraft mc, LocalPlayer j, InputConstants.Key tecla) {
        for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
            KeyMapping k = mc.options.keyHotbarSlots[i];
            if (!k.isActiveAndMatches(tecla)) continue;
            while (k.consumeClick()) { }
            if (i < 2 && i != j.getInventory().selected && Arma.de(j.getInventory().getItem(i)) != null) enviar(j, i == 0 ? Tipo.ARMA1 : Tipo.ARMA2, 0);
        }
    }

    /** Prepara el cuerpo para el golpe y devuelve la inclinación del disparo, si el arma dispara. */
    private static float encarar(LocalPlayer j) {
        Arma a = Arma.de(j);
        if (a != null && a.aDistancia() && !FueraDeLaMano.es(j)) return apuntar(j);
        orientar(j);
        return 0;
    }

    static boolean apuntando(LocalPlayer j) {
        Arma a = Arma.de(j);
        return a != null && a.aDistancia() && Fijado.objetivo() == null;
    }

    /** Punto del mundo que queda bajo el centro de la pantalla. */
    private static Vec3 puntoMirado(LocalPlayer j) {
        var camara = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 dir = new Vec3(camara.getLookVector()), desde = camara.getPosition().add(dir.scale(camara.getPosition().distanceTo(j.getEyePosition())));
        Vec3 choca = j.level().clip(new ClipContext(desde, desde.add(dir.scale(40)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, j)).getLocation();
        // lo que hierve se atraviesa, pero es a donde se quiere tirar
        var p = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (double d = 0; d < desde.distanceTo(choca); d += 0.25) {
            Vec3 v = desde.add(dir.scale(d));
            if (j.level().getBlockState(p.set(v.x, v.y, v.z)).is(com.nueveabismos.Registros.HIRVIENTE.get())) return v;
        }
        return choca;
    }

    /** Con la Segadora, una raíz a la vista tiene prioridad salvo que haya un enemigo fijado. */
    private static void especial(LocalPlayer j) {
        if (Gancho.cercana() != null && Fijado.objetivo() == null) PacketDistributor.sendToServer(new Paquetes.Enganche(Gancho.cercana()));
        else if (!Gancho.colgado(j)) enviar(j, Tipo.ESPECIAL, apuntar(j));
    }

    /** Encara al enemigo fijado, al más centrado en la vista o, si no hay, al frente. Devuelve la inclinación del tiro. */
    private static float apuntar(LocalPlayer j) {
        LivingEntity o = Fijado.objetivo() != null ? Fijado.objetivo() : Fijado.haciaRumbo(j, Camara.giro(j), 18, 18);
        Vec3 d = (o != null ? new Vec3(o.getX(), o.getY(0.6), o.getZ()) : puntoMirado(j)).subtract(j.getEyePosition().add(0, -0.2, 0));
        if (d.horizontalDistance() < 0.5) {
            j.setYRot(Camara.giro(j));
            return Camara.inclinacion(j);
        }
        j.setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90);
        return (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    static LivingEntity rematable(LocalPlayer j) {
        return j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(Combate.ALCANCE_REMATE + 1),
                        o -> (o.sePuedeRematar() || o.admiteOtroRemate() && AnimacionJugador.movimiento(j) != Movimiento.REMATE) && Combate.alAlcance(j, o, Combate.ALCANCE_REMATE, 360) && j.hasLineOfSight(o))
                .stream().min(Comparator.comparingDouble(j::distanceToSqr)).orElse(null);
    }

    private static void mirar(LocalPlayer j, LivingEntity o) {
        j.setYRot((float) (Mth.atan2(o.getZ() - j.getZ(), o.getX() - j.getX()) * Mth.RAD_TO_DEG) - 90);
    }

    /** Antes de golpear: hacia el enemigo más cercano en la dirección pedida o, si no hay, hacia esa dirección. */
    private static void orientar(LocalPlayer j) {
        if (!Camara.libre() || Fijado.objetivo() != null) return;
        float rumbo = Camara.giro(j) + (Float.isNaN(direccion) ? 0 : direccion);
        LivingEntity o = Fijado.haciaRumbo(j, rumbo, 6, 65);
        if (o == null && Float.isNaN(direccion)) o = Fijado.haciaRumbo(j, rumbo, 3.5, 180);
        if (o != null) mirar(j, o);
        else j.setYRot(rumbo);
    }

    /** Con el arma en la mano, los clics son de combate: no se rompen bloques ni se copia el objeto. */
    private static void interaccion(InputEvent.InteractionKeyMappingTriggered e) {
        if (enCombate(Minecraft.getInstance()) || Interfaz.enPartida()) {
            e.setCanceled(true);
            e.setSwingHand(false);
        }
    }

    private static void rueda(InputEvent.MouseScrollingEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (enCombate(mc) && Fijado.objetivo() != null && e.getScrollDeltaY() != 0) {
            Fijado.cambiar(mc.player, e.getScrollDeltaY() < 0 ? 1 : -1);
            e.setCanceled(true);
        } else if (Interfaz.enPartida()) {
            e.setCanceled(true);
        }
    }

    /** Cada juego hace caer al suyo; el otro se dibuja a la misma altura aunque llegue con retraso. */
    private static void caerJuntos(LocalPlayer j) {
        for (Player o : j.level().players()) {
            if (o == j || AnimacionJugador.movimiento(o) != Movimiento.CAER) continue;
            o.setPos(o.getX(), j.getY() - 0.4, o.getZ());
            o.yo = o.yOld = j.yo - 0.4;
        }
    }

    private static void tick(ClientTickEvent.Post evento) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        // las teclas guardadas se leen al acabar la carga, no antes
        if (!mudada && mc.getOverlay() == null) mudarFuria();
        if (j == null) return;
        EscenaCliente.tick();
        Mando.tick();
        if (AnimacionJugador.movimiento(j) == Movimiento.CAER) caerJuntos(j);
        boolean combate = enCombate(mc);

        while (CAMARA.consumeClick()) if (!EscenaCliente.activa()) Camara.encender(mc.options.getCameraType() == CameraType.FIRST_PERSON);
        while (FIJAR.consumeClick()) if (combate) Fijado.alternar(j);
        if (!Combate.armado(j)) Fijado.soltar();
        Fijado.tick(j);
        Camara.tick(j);

        boolean bloquear = combate && mc.options.keyUse.isDown();
        if (bloquear) cubrirse(j);
        if (bloquear != bloqueando) {
            bloqueando = bloquear;
            enviar(j, bloquear ? Tipo.BLOQUEO_INICIO : Tipo.BLOQUEO_FIN, 0);
        }
        mantenerAtaque(j, combate && mc.options.keyAttack.isDown() && !Mando.sostiene(MandoEjes.Accion.LIGERO));
        if (proximaEsquiva > 0) proximaEsquiva--;
        if (ventanaVoltereta > 0) ventanaVoltereta--;
        if (esquivaPendiente > 0) {
            esquivaPendiente--;
            if (combate) esquivar(j);
        }
        if (levantando && (!REMATAR.isDown() || !combate)) {
            levantando = false;
            enviar(j, Tipo.LEVANTAR_FIN, 0);
        }
        if (EscenaCliente.activa()) avancePendiente = false;
        avanzarConElGolpe(j);
        Gancho.tick(j, direccion);
    }

    /** Mantener el clic encadena el pesado tras el ligero; aguantarlo más lo convierte en cargado. */
    private static void mantenerAtaque(LocalPlayer j, boolean abajo) {
        if (ataquePulsado == 0) return;
        if (abajo) {
            if (++ataquePulsado == TICKS_PARA_PESADO) {
                cargando = true;
                enviar(j, Tipo.CARGA_INICIO, 0);
            }
            return;
        }
        if (cargando) {
            enviar(j, Tipo.CARGA_FIN, encarar(j));
        }
        ataquePulsado = 0;
        cargando = false;
    }

    /** Sin fijar a nadie, la guardia se orienta sola hacia quien ataca o, si no, hacia donde mira la cámara. */
    private static void cubrirse(LocalPlayer j) {
        if (!Camara.libre() || Fijado.objetivo() != null) return;
        Movimiento m = AnimacionJugador.movimiento(j);
        if (m != Movimiento.NINGUNO && m != Movimiento.BLOQUEO) return;
        // una pedrada a punto de llegar va antes que nadie
        for (Piedra p : j.level().getEntitiesOfClass(Piedra.class, j.getBoundingBox().inflate(9))) {
            float falta = p.llegada(j, 1);
            if (falta < 0 || falta > 11) continue;
            j.setYRot(Efecto.hacia(j.position(), p.position()));
            return;
        }
        LivingEntity o = j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(7),
                e -> e.isAlive() && e.estaAtacando()).stream()
                .min(Comparator.comparingDouble(e -> e.proximoGolpe() < 0 ? 1000 : j.distanceToSqr(e))).orElse(null);
        if (o == null) o = Fijado.haciaRumbo(j, Camara.giro(j), 6, 65);
        if (o != null) mirar(j, o);
        else j.setYRot(Camara.giro(j));
    }

    private static void esquivar(LocalPlayer j) {
        if (AnimacionJugador.movimiento(j) == Movimiento.REMATE) return;
        boolean voltereta = ventanaVoltereta > 0;
        if (!voltereta && (proximaEsquiva > 0 || !j.onGround())) return;
        esquivaPendiente = 0;
        if (Rastrero.sujeto(j)) return;
        ventanaVoltereta = voltereta ? 0 : Combate.VENTANA_VOLTERETA;
        proximaEsquiva = voltereta ? Combate.ESPERA_VOLTERETA : Combate.ESPERA_PASO;
        float rumbo = Float.isNaN(direccion) ? j.getYRot() + 180 : Camara.giro(j) + direccion;
        Vec3 d = Vec3.directionFromRotation(0, rumbo).scale(voltereta ? 0.95 : 0.8);
        j.setDeltaMovement(d.x, voltereta ? 0.1 : 0, d.z);
        enviar(j, voltereta ? Tipo.VOLTERETA : Tipo.ESQUIVAR, Mth.wrapDegrees(rumbo - j.getYRot()));
    }

    /** Cierra la distancia con el enemigo al golpear; lo mueve el propio cliente para que no haya tirones. */
    private static void avanzarConElGolpe(LocalPlayer j) {
        Movimiento m = AnimacionJugador.movimiento(j);
        if (!avancePendiente || AnimacionJugador.tiempo(j) < m.golpe - 4) return;
        avancePendiente = false;
        if (!j.onGround()) return;
        LivingEntity o = Fijado.objetivo() != null ? Fijado.objetivo() : Fijado.haciaRumbo(j, j.getYRot(), 5.5, 45);
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot());
        double fuerza = m.avance;
        if (o != null && j.distanceTo(o) < 6) {
            d = o.position().subtract(j.position()).multiply(1, 0, 1);
            // el rozamiento del suelo hace recorrer unas 2,2 veces el impulso
            fuerza = Mth.clamp((d.length() - 1.7) / 2.2, 0, 1.5);
            d = d.normalize();
        }
        if (!Rastrero.sujeto(j)) j.setDeltaMovement(d.x * fuerza, j.getDeltaMovement().y, d.z * fuerza);
    }

    private static void moverse(MovementInputUpdateEvent e) {
        if (!(e.getEntity() instanceof LocalPlayer j)) return;
        Input i = e.getInput();
        if (EscenaCliente.activa()) {
            i.forwardImpulse = i.leftImpulse = 0;
            i.jumping = i.shiftKeyDown = false;
            j.setSprinting(false);
            direccion = Float.NaN;
            return;
        }
        if (Mando.anda() && Minecraft.getInstance().screen == null && i.forwardImpulse == 0 && i.leftImpulse == 0) {
            // el stick anda tan deprisa como se empuje; agachado, al paso de siempre
            float paso = j.isMovingSlowly() ? (float) j.getAttributeValue(Attributes.SNEAKING_SPEED) : 1;
            i.forwardImpulse = Mando.adelante() * paso;
            i.leftImpulse = Mando.lado() * paso;
            i.up = i.forwardImpulse > 0;
            i.down = i.forwardImpulse < 0;
        }
        boolean quieto = Math.abs(i.forwardImpulse) < 0.01F && Math.abs(i.leftImpulse) < 0.01F;
        direccion = quieto ? Float.NaN : (float) (Mth.atan2(-i.leftImpulse, i.forwardImpulse) * Mth.RAD_TO_DEG);
        if (!enPersonaje(j)) return;

        if (Caidos.caido(j)) {
            i.jumping = i.shiftKeyDown = false;
            j.setSprinting(false);
        }
        if (Gancho.colgado(j)) {
            i.forwardImpulse = i.leftImpulse = 0;
            i.jumping = i.shiftKeyDown = false;
            j.setSprinting(false);
            return;
        }
        Movimiento m = AnimacionJugador.movimiento(j);
        i.shiftKeyDown = AGACHAR.isDown() && !Caidos.caido(j);
        if (ESQUIVAR.isDown() && i.jumping && (ventanaVoltereta > 0 || enPelea(j))) i.jumping = false;

        if (Camara.libre() && Fijado.objetivo() == null && !quieto) {
            float rumbo = Camara.giro(j) + direccion;
            if (m == Movimiento.NINGUNO) j.setYRot(j.getYRot() + Mth.wrapDegrees(rumbo - j.getYRot()) * 0.5F);
            // el impulso se expresa respecto al cuerpo: se gira para avanzar siempre hacia el rumbo pedido
            float a = Mth.wrapDegrees(rumbo - j.getYRot()) * Mth.DEG_TO_RAD;
            float fuerza = Math.min(1, Mth.sqrt(i.forwardImpulse * i.forwardImpulse + i.leftImpulse * i.leftImpulse));
            i.forwardImpulse = Mth.cos(a) * fuerza;
            i.leftImpulse = -Mth.sin(a) * fuerza;
        }
        if (CORRER.isDown() && !quieto && !Caidos.caido(j) && m == Movimiento.NINGUNO && !i.shiftKeyDown && i.forwardImpulse > 0.5F
                && (j.getFoodData().getFoodLevel() > 6 || j.getAbilities().mayfly)) {
            j.setSprinting(true);
        }
        float f = switch (m) {
            case NINGUNO, PASO, ESQUIVA -> 1;
            case BLOQUEO, CARGANDO -> 0.45F;
            case REMATE, LEVANTAR, CAVAR, TIRAR, DAR -> 0;
            default -> m.esDisparo() ? 0.6F : 0.3F;
        };
        if (f == 1) return;
        i.forwardImpulse *= f;
        i.leftImpulse *= f;
        i.jumping = false;
        j.setSprinting(false);
    }

    // --- Mensajes del servidor -------------------------------------------------------------

    private static void estado(Paquetes.Estado p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(p.entidad()) instanceof Player j)) return;
        AnimacionJugador.iniciar(j, p.movimiento(), p.angulo(), p.rapidez());
        Efectos.alMoverse(j, p.movimiento(), p.rapidez());
        if (j == mc.player) avancePendiente = p.movimiento().avance > 0;
        if (p.movimiento() != Movimiento.NINGUNO) j.yBodyRot = j.yBodyRotO = j.getYRot();
        if (j == mc.player && p.movimiento().esAtaque() && mc.options.getCameraType().isFirstPerson()) {
            j.swing(InteractionHand.MAIN_HAND);
        }
    }

    private static void impacto(Paquetes.Impacto p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(p.jugador()) instanceof Player j)) return;
        if (mc.level.getEntity(p.otro()) instanceof EnemigoAbismo e && p.fuerza() != Paquetes.Fuerza.BLOQUEADO) {
            e.sacudida.start(e.tickCount);
            e.retenido = e.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(true) + switch (p.fuerza()) { case FUERTE -> 2.6F; case PARRY -> 3; case REMATE, COMBINADO -> 4; default -> 1.2F; };
        }
        Efectos.impacto(p);
        AnimacionJugador.pausar(j, p.fuerza(), mc.getTimer().getGameTimeDeltaPartialTick(true));
        if (j == mc.player) Camara.sacudir(p.fuerza());
    }
}
