package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Un hermano sin vida cae en vez de morir: el otro tiene un tiempo para levantarlo. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Caidos {
    public static final int LEVANTAR = 60;
    /** Lo que tarda en volver al punto de control cuando nadie puede ayudarlo. */
    public static final int SIN_AYUDA = 50;
    public static final double ALCANCE = 2.6;
    private static final float VIDA_AL_LEVANTAR = 0.4F;

    private static final Map<UUID, Estado> ESTADOS = new HashMap<>();
    /** Solo cliente: último aviso recibido de cada jugador caído. */
    public static final Map<Integer, Paquetes.Caido> CLIENTE = new HashMap<>();

    private static final class Estado {
        int quedan = Partida.dificultad().rescate, progreso;
    }

    private Caidos() {}

    public static boolean caido(Player j) {
        return j.level().isClientSide ? CLIENTE.containsKey(j.getId()) : ESTADOS.containsKey(j.getUUID());
    }

    /** Compañero caído al alcance, o null. Sirve en ambos lados. */
    public static Player cercano(Player j) {
        return j.level().getEntitiesOfClass(Player.class, j.getBoundingBox().inflate(ALCANCE),
                        o -> o != j && caido(o) && o.distanceTo(j) <= ALCANCE).stream()
                .min(Comparator.comparingDouble(j::distanceToSqr)).orElse(null);
    }

    static ServerPlayer alcanzable(ServerPlayer j) { return cercano(j) instanceof ServerPlayer o ? o : null; }

    /** Avanza la ayuda un tick. Devuelve false si ya no hay a quién ayudar. */
    static boolean levantar(ServerPlayer j, ServerPlayer caido) {
        Estado e = ESTADOS.get(caido.getUUID());
        if (e == null || caido.level() != j.level() || caido.distanceTo(j) > ALCANCE + 0.8) return false;
        if (++e.progreso < LEVANTAR) {
            if (e.progreso % 4 == 0) avisar(caido, e);
            if (e.progreso % 6 == 0) {
                j.serverLevel().sendParticles(ParticleTypes.SOUL, caido.getX(), caido.getY() + 0.3, caido.getZ(), 2, 0.3, 0.1, 0.3, 0.02);
            }
            return true;
        }
        alzar(caido);
        return false;
    }

    /** Lo levanta al instante. */
    static void alzar(ServerPlayer caido) {
        ponerEnPie(caido);
        revivir(caido, VIDA_AL_LEVANTAR);
    }

    private static void revivir(ServerPlayer j, float parte) {
        j.setHealth(j.getMaxHealth() * parte);
        Combate.proteger(j, 40);
        j.level().playSound(null, j.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.5F, 1.4F);
    }

    static void dejarDeLevantar(ServerPlayer caido) {
        Estado e = ESTADOS.get(caido.getUUID());
        if (e == null) return;
        e.progreso = 0;
        avisar(caido, e);
    }

    /** Quita el estado de caído sin tocar la vida. */
    public static void ponerEnPie(ServerPlayer j) {
        if (ESTADOS.remove(j.getUUID()) == null) return;
        j.setForcedPose(null);
        difundir(j, new Paquetes.Caido(j.getId(), -1, 0));
    }

    private static void avisar(ServerPlayer j, Estado e) {
        difundir(j, new Paquetes.Caido(j.getId(), e.quedan, e.progreso / (float) LEVANTAR));
    }

    private static void difundir(ServerPlayer j, Paquetes.Caido p) {
        for (ServerPlayer o : j.server.getPlayerList().getPlayers()) Paquetes.enviar(o, p);
    }

    private static boolean enPie(ServerPlayer j) {
        return j.isAlive() && !j.isSpectator() && Hermano.de(j) != Hermano.NINGUNO && !ESTADOS.containsKey(j.getUUID());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void alMorir(LivingDeathEvent evento) {
        if (!(evento.getEntity() instanceof ServerPlayer j) || Hermano.de(j) == Hermano.NINGUNO) return;
        evento.setCanceled(true);
        j.setHealth(1);
        j.clearFire();
        if (ESTADOS.containsKey(j.getUUID())) return;
        if (Bendicion.ALIENTO.gastar(j)) {
            revivir(j, 0.5F);
            j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, j.getX(), j.getY(0.5), j.getZ(), 60, 0.4, 0.8, 0.4, 0.12);
            return;
        }
        Combate.detener(j);
        Estado e = new Estado();
        ESTADOS.put(j.getUUID(), e);
        j.setForcedPose(Pose.SWIMMING);
        for (Mob m : j.level().getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(32), m -> m.getTarget() == j)) m.setTarget(null);
        j.level().playSound(null, j.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1, 0.5F);
        avisar(j, e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void alRecibirDano(LivingIncomingDamageEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer j && ESTADOS.containsKey(j.getUUID())) evento.setCanceled(true);
    }

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) {
        if (ESTADOS.isEmpty()) return;
        MinecraftServer servidor = evento.getServer();
        List<ServerPlayer> todos = servidor.getPlayerList().getPlayers();
        for (ServerPlayer j : todos) {
            Estado e = ESTADOS.get(j.getUUID());
            if (e == null) continue;
            if (todos.stream().noneMatch(o -> o.level() == j.level() && enPie(o))) e.quedan = Math.min(e.quedan, SIN_AYUDA);
            // mientras lo levantan, el tiempo no corre
            if (e.progreso == 0) e.quedan--;
            if (e.quedan <= 0) {
                Partida.volverAlPunto(servidor);
                return;
            }
            if (e.quedan % 10 == 0) avisar(j, e);
        }
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer j) ponerEnPie(j);
    }
}
