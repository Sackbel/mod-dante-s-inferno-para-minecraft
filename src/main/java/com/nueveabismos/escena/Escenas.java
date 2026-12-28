package com.nueveabismos.escena;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.escena.Escena.Final;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** La escena en marcha, si la hay. Nunca hay dos: los hermanos las viven siempre juntos. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Escenas {
    private static Marcha marcha;
    private static boolean castigando;
    private static int ultimoPunto;
    /** Hasta dónde se ha visto cada escena desde que se abrió la partida: lo ya visto se puede saltar aunque se cortara. */
    private static final Map<String, Integer> VISTO = new HashMap<>();

    private Escenas() {}

    public static boolean activa() { return marcha != null; }
    public static Marcha marcha() { return marcha; }

    /** Solo servidor: ese jugador está en una escena. */
    public static boolean en(Player j) { return marcha != null && marcha.jugador(Hermano.SEPULTURERO) == j || marcha != null && marcha.jugador(Hermano.CAMPANERO) == j; }

    /**
     * Hacen falta los dos hermanos en pie. Devuelve si ha empezado.
     * @param desde paso por el que empezar: 0, o el de {@link Marcha#punto()} tras un fallo
     */
    public static boolean iniciar(Escena e, int desde, List<ServerPlayer> jugadores, Progreso p, Dificultad d, Consumer<Final> alAcabar) {
        ServerPlayer sepulturero = de(jugadores, Hermano.SEPULTURERO), campanero = de(jugadores, Hermano.CAMPANERO);
        if (marcha != null || sepulturero == null || campanero == null || sepulturero.level() != campanero.level()
                || Caidos.caido(sepulturero) || Caidos.caido(campanero)) return false;
        marcha = new Marcha(e, desde, sepulturero, campanero, p, d, alAcabar);
        marcha.empezar();
        return true;
    }

    private static ServerPlayer de(List<ServerPlayer> todos, Hermano h) { return todos.stream().filter(j -> Hermano.de(j) == h).findFirst().orElse(null); }

    /** Se acaba sin guardar nada: se empezará de nuevo. */
    public static void cortar() { if (marcha != null) marcha.acabar(Final.CORTADA); }

    static void soltar(Marcha m) {
        ultimoPunto = m.punto();
        if (marcha == m) marcha = null;
    }

    /** Por dónde seguir la última escena que se ha fallado. */
    static int ultimoPunto() { return ultimoPunto; }

    static int vistoHasta(String id) { return VISTO.getOrDefault(id, 0); }
    static void visto(String id, int indice) { VISTO.merge(id, indice, Math::max); }

    // --- Mensajes de los clientes ------------------------------------------------------------

    public static void latido(ServerPlayer j) { if (marcha != null) marcha.latido(j); }

    public static void pulsar(ServerPlayer j, int numero, Paso.Boton b, boolean abajo) {
        if (marcha != null) marcha.pulsar(j, numero, b, abajo);
        else if (numero == PaquetesEscena.Pulsa.CITA && abajo) {
            if (b == Paso.Boton.ACCION) Cita.pulsar(j);
            Partida.faena(j, b);
        }
    }

    public static void votar(ServerPlayer j, int numero, int opcion) { if (marcha != null) marcha.votar(j, numero, opcion); }

    // --- Reglas ----------------------------------------------------------------------------

    static void castigar(ServerPlayer j, float dano) {
        castigando = true;
        try {
            j.invulnerableTime = 0;
            j.hurt(j.damageSources().generic(), dano);
        } finally { castigando = false; }
    }

    /** En una escena solo hieren los fallos. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void alRecibirDano(LivingIncomingDamageEvent evento) {
        if (!castigando && evento.getEntity() instanceof Player j && en(j)) evento.setCanceled(true);
    }

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) { tick(); }

    public static void tick() { if (marcha != null) marcha.tick(); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) { if (en(evento.getEntity())) cortar(); }

    @SubscribeEvent
    static void alParar(ServerStoppedEvent evento) {
        marcha = null;
        VISTO.clear();
        Cita.olvidar();
    }
}
