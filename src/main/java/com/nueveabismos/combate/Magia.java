package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Arbol.Don;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

/** Barra de magia y los cuatro hechizos. Como el resto del combate, todo se decide en el servidor. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Magia {
    public static final float BASE = 100;
    private static final float POR_TICK = 0.075F, POR_NIVEL = 0.15F;
    public static final int TICKS_AMPARO = 100, TICKS_HALO = 200;
    private static final double CERCA = 8, ALCANCE_FOSA = 10;
    private static final float DANO_PLEGARIA = 0.8F;
    /** Daño base de los hechizos: el de la Segadora, lleven el arma que lleven. */
    private static final float DANO = 8;
    private static final DustParticleOptions ORO = new DustParticleOptions(new Vector3f(0.95F, 0.82F, 0.5F), 1.1F);
    private static final DustParticleOptions SANGRE = new DustParticleOptions(new Vector3f(0.75F, 0.16F, 0.12F), 1.3F);

    private static final Map<UUID, Estado> ESTADOS = new HashMap<>();

    private static final class Estado {
        /** De 0 a 1: así ampliar la barra no la vacía. */
        float carga = 1, enviada = -1;
        final int[] listo = new int[Don.values().length];
        int amparoHasta, haloHasta;
        boolean haloFuerte;
        final List<Pozo> pozos = new ArrayList<>();
    }

    private record Pozo(ServerLevel mundo, Vec3 centro, int fin, int nivel) {
        float radio() { return nivel >= 2 ? 3.5F : 2.5F; }
    }

    private Magia() {}

    private static Estado estado(ServerPlayer j) { return ESTADOS.computeIfAbsent(j.getUUID(), id -> new Estado()); }
    private static int ahora(ServerPlayer j) { return j.server.getTickCount(); }

    // --- Cuentas, iguales en el servidor y en la interfaz ----------------------------------------

    public static float maximo(int arbol) { return BASE * (1 + POR_NIVEL * Don.MAGIA.en(arbol)); }

    public static int coste(Don d) {
        return switch (d) { case PLEGARIA -> 50; case HALO -> 35; case LAMENTO -> 30; case FOSA -> 40; default -> 0; };
    }

    /** Ticks hasta poder repetirlo. */
    public static int espera(Don d) {
        return switch (d) { case PLEGARIA -> 200; case HALO, FOSA -> 160; case LAMENTO -> 50; default -> 0; };
    }

    // --- Barra -----------------------------------------------------------------------------

    /** Magia que tiene, de 0 a 1. */
    public static float carga(ServerPlayer j) { return estado(j).carga; }

    static void ganar(ServerPlayer j, float cantidad) {
        Estado e = estado(j);
        if (Bendicion.CALIZ.la(j) && Partida.peleando()) cantidad *= 2;
        e.carga = Math.min(1, e.carga + cantidad / maximo(Arbol.de(j)));
    }

    /** Llena la barra y quita las esperas y los efectos, al volver al punto de control. */
    public static void restaurar(ServerPlayer j) {
        ESTADOS.put(j.getUUID(), new Estado());
        informar(j, estado(j));
    }

    static boolean puede(ServerPlayer j, Don d) {
        Estado e = estado(j);
        return d != null && d.en(j) > 0 && ahora(j) >= e.listo[d.ordinal()] && e.carga * maximo(Arbol.de(j)) >= coste(d) - 0.01F;
    }

    private static void informar(ServerPlayer j, Estado e) {
        e.enviada = e.carga;
        int[] faltan = new int[Arbol.HUECOS];
        for (int h = 0; h < faltan.length; h++) {
            Don d = Arbol.equipado(j, h);
            if (d != null) faltan[h] = Math.max(0, e.listo[d.ordinal()] - ahora(j));
        }
        Paquetes.enviar(j, new Paquetes.Magia(e.carga, faltan[0], faltan[1]));
    }

    /** Tras cambiar los hechizos equipados. */
    public static void informar(ServerPlayer j) { informar(j, estado(j)); }

    // --- Hechizos --------------------------------------------------------------------------

    /** El gesto ha llegado a su punto: gasta la magia y hace efecto. */
    static void conjurar(ServerPlayer j, Don d) {
        if (!puede(j, d)) return;
        Estado e = estado(j);
        e.carga = Math.max(0, e.carga - coste(d) / maximo(Arbol.de(j)));
        e.listo[d.ordinal()] = ahora(j) + espera(d);
        int nivel = d.en(j);
        switch (d) {
            case PLEGARIA -> rezar(j, nivel);
            case HALO -> cubrir(j, nivel);
            case LAMENTO -> gritar(j, nivel);
            case FOSA -> {
                e.pozos.add(new Pozo(j.serverLevel(), sitioDeFosa(j), ahora(j) + (nivel >= 2 ? 140 : 100), nivel));
                sonar(j, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.5F);
                sonar(j, SoundEvents.ROOTS_BREAK, 1.2F, 0.5F);
            }
            default -> {}
        }
        informar(j, e);
    }

    private static List<ServerPlayer> hermanosCerca(ServerPlayer j) {
        return j.serverLevel().players().stream()
                .filter(o -> o == j || Hermano.de(o) != Hermano.NINGUNO && o.isAlive() && o.distanceTo(j) <= CERCA).toList();
    }

    private static void rezar(ServerPlayer j, int nivel) {
        for (ServerPlayer o : hermanosCerca(j)) {
            if (Caidos.caido(o)) {
                if (nivel < 3) continue;
                Caidos.alzar(o);
            } else o.heal(nivel >= 2 ? 8 : 6);
            if (nivel >= 2) estado(o).amparoHasta = ahora(j) + TICKS_AMPARO;
            o.serverLevel().sendParticles(ParticleTypes.HEART, o.getX(), o.getY(1), o.getZ(), 4, 0.4, 0.3, 0.4, 0);
            columna(o);
        }
        sonar(j, SoundEvents.BELL_RESONATE, 1, 1.6F);
        sonar(j, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.8F);
    }

    private static void columna(ServerPlayer o) {
        for (int i = 0; i < 26; i++) {
            float a = i * 0.9F;
            o.serverLevel().sendParticles(ORO, o.getX() + Mth.cos(a) * 0.9, o.getY() + i * 0.09, o.getZ() + Mth.sin(a) * 0.9, 1, 0, 0, 0, 0);
        }
    }

    private static void cubrir(ServerPlayer j, int nivel) {
        for (ServerPlayer o : nivel >= 2 ? hermanosCerca(j) : List.of(j)) {
            Estado e = estado(o);
            e.haloHasta = ahora(j) + TICKS_HALO;
            e.haloFuerte = nivel >= 3;
        }
        sonar(j, SoundEvents.BEACON_ACTIVATE, 0.9F, 1.5F);
    }

    private static void gritar(ServerPlayer j, int nivel) {
        float alcance = nivel >= 2 ? 7 : 5;
        for (LivingEntity o : j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(alcance + 1, 1.5, alcance + 1), Combate::golpeable)) {
            if (Combate.alAlcance(j, o, alcance, 110) && j.hasLineOfSight(o)) {
                Combate.golpeMagico(j, o, nivel >= 3 ? Movimiento.LAMENTO_HONDO : Movimiento.LAMENTO, DANO * (nivel >= 2 ? 1.4F : 1));
            }
        }
        for (float r = 1; r <= alcance; r += 0.8F) {
            int n = 3 + Math.round(r * 2);
            for (int i = 0; i <= n; i++) {
                float a = (j.getYRot() + (i / (float) n - 0.5F) * 105) * Mth.DEG_TO_RAD;
                j.serverLevel().sendParticles(i % 3 == 0 ? ParticleTypes.SOUL : SANGRE, j.getX() - Mth.sin(a) * r, j.getY() + 1.1, j.getZ() + Mth.cos(a) * r, 1, 0.05, 0.25, 0.05, 0.01);
            }
        }
        sonar(j, SoundEvents.GHAST_SCREAM, 0.7F, 0.6F);
        sonar(j, SoundEvents.WARDEN_SONIC_BOOM, 0.5F, 1.5F);
    }

    /** Bajo el enemigo más cercano que tenga delante o, si no hay, a unos pasos. */
    private static Vec3 sitioDeFosa(ServerPlayer j) {
        return j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(ALCANCE_FOSA, 3, ALCANCE_FOSA),
                        o -> o.isAlive() && Combate.alAlcance(j, o, (float) ALCANCE_FOSA, 80) && j.hasLineOfSight(o)).stream()
                .min(Comparator.comparingDouble(j::distanceToSqr)).map(LivingEntity::position)
                .orElseGet(() -> j.position().add(Vec3.directionFromRotation(0, j.getYRot()).scale(3.5)));
    }

    private static void hundir(ServerPlayer j, Pozo p, int quedan) {
        Vec3 c = p.centro;
        float radio = p.radio();
        for (int i = 0; i < 4; i++) {
            float a = j.getRandom().nextFloat() * Mth.TWO_PI, r = radio * Mth.sqrt(j.getRandom().nextFloat());
            p.mundo.sendParticles(i == 0 ? ParticleTypes.SCULK_SOUL : ParticleTypes.LARGE_SMOKE, c.x + Mth.cos(a) * r, c.y + 0.15, c.z + Mth.sin(a) * r, 0, 0, 1, 0, 0.04);
        }
        if (quedan % 10 != 0) return;
        for (int i = 0; i < 22; i++) {
            float a = Mth.TWO_PI * i / 22;
            p.mundo.sendParticles(SANGRE, c.x + Mth.cos(a) * radio, c.y + 0.12, c.z + Mth.sin(a) * radio, 1, 0, 0, 0, 0);
        }
        boolean hiere = false;
        for (LivingEntity o : p.mundo.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radio, 2, radio), Combate::golpeable)) {
            if (o.distanceToSqr(c.x, o.getY(), c.z) > radio * radio) continue;
            hiere |= Combate.golpeMagico(j, o, Movimiento.FOSA, DANO);
            if (o instanceof EnemigoAbismo e && e.isAlive()) e.frenar(20);
        }
        if (hiere && p.nivel >= 3) j.heal(0.5F);
    }

    // --- Defensa ---------------------------------------------------------------------------

    /** Parte del daño que le llega con la Plegaria y el Manto. */
    static float defensa(ServerPlayer j) {
        Estado e = ESTADOS.get(j.getUUID());
        return (e != null && ahora(j) < e.amparoHasta ? DANO_PLEGARIA : 1) * (Bendicion.MANTO.la(j) && Partida.peleando() ? Bendicion.DANO_MANTO : 1);
    }

    public static boolean conHalo(ServerPlayer j) {
        Estado e = ESTADOS.get(j.getUUID());
        return e != null && ahora(j) < e.haloHasta;
    }

    /** El Halo se rompe y para el golpe entero. */
    static boolean absorber(ServerPlayer j) {
        if (!conHalo(j)) return false;
        Estado e = estado(j);
        e.haloHasta = 0;
        j.serverLevel().sendParticles(ORO, j.getX(), j.getY(0.6), j.getZ(), 60, 0.6, 0.7, 0.6, 0.2);
        sonar(j, SoundEvents.GLASS_BREAK, 1, 0.7F);
        sonar(j, SoundEvents.BELL_BLOCK, 0.7F, 1.6F);
        if (!e.haloFuerte) return true;
        for (EnemigoAbismo o : j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(3.5), EnemigoAbismo::isAlive)) {
            o.reaccionar(Movimiento.Reaccion.DERRIBO, j);
        }
        return true;
    }

    // --- Avance por tick -------------------------------------------------------------------

    /** Cesan las fosas y el halo, al caer. */
    static void cesar(ServerPlayer j) {
        Estado e = ESTADOS.get(j.getUUID());
        if (e == null) return;
        e.pozos.clear();
        e.haloHasta = e.amparoHasta = 0;
    }

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) {
        int t = evento.getServer().getTickCount();
        for (ServerPlayer j : evento.getServer().getPlayerList().getPlayers()) {
            if (Hermano.de(j) == Hermano.NINGUNO) continue;
            Estado e = estado(j);
            if (e.carga < 1 && !Caidos.caido(j)) ganar(j, POR_TICK);
            if (t % 5 == 0 && e.carga != e.enviada) informar(j, e);
            if (!e.pozos.isEmpty()) {
                e.pozos.removeIf(p -> t >= p.fin || p.mundo != j.level());
                for (Pozo p : List.copyOf(e.pozos)) hundir(j, p, p.fin - t);
            }
            if (t < e.haloHasta && t % 2 == 0) {
                for (int i = 0; i < 3; i++) {
                    float a = t * 0.16F + Mth.TWO_PI * i / 3;
                    j.serverLevel().sendParticles(ORO, j.getX() + Mth.cos(a) * 0.75, j.getY() + 1.15 + 0.35 * Mth.sin(a * 2 + t * 0.05F), j.getZ() + Mth.sin(a) * 0.75, 1, 0, 0, 0, 0);
                }
            }
        }
    }

    private static void sonar(ServerPlayer j, SoundEvent s, float volumen, float tono) {
        j.level().playSound(null, j.getX(), j.getY(), j.getZ(), s, SoundSource.PLAYERS, volumen, tono);
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) { ESTADOS.remove(evento.getEntity().getUUID()); }

    @SubscribeEvent
    static void alParar(ServerStoppedEvent evento) { ESTADOS.clear(); }
}
