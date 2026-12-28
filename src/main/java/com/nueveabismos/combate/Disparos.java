package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Proyectil;
import com.nueveabismos.entidad.Proyectil.Clase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Ataques del Farol y del Arco que no son un golpe cuerpo a cuerpo. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Disparos {
    /** Una marca hace estallar la flecha con más daño y en más espacio. */
    public static final float EXTRA_MARCA = 1.6F, RADIO = 2.4F, RADIO_MARCA = 3.8F;
    public static final int TICKS_ANILLO = 100, TICKS_LLUVIA = 80;
    /** Con sus mejoras. */
    public static final int TICKS_ANILLO_LARGO = 160, TICKS_TORMENTA = 120, TICKS_RESCOLDO = 60;
    private static final float RADIO_RESCOLDO = 2.2F;
    public static final float RADIO_ANILLO = 2.7F, RADIO_LLUVIA = 3.4F;
    private static final double ALCANCE_LLUVIA = 18;

    private static final Map<UUID, Integer> ANILLOS = new HashMap<>();
    private static final Map<UUID, Lluvia> LLUVIAS = new HashMap<>();

    private static final Map<UUID, List<Lluvia>> RESCOLDOS = new HashMap<>();

    private record Lluvia(ServerLevel mundo, Vec3 centro, int fin) {}

    private Disparos() {}

    static void hacer(ServerPlayer j, Movimiento m, float inclinacion) {
        switch (m) {
            case FAROL1, FAROL2 -> soltar(j, m, Clase.ANIMA, inclinacion, m == Movimiento.FAROL1 ? 12 : -12);
            case FAROL3 -> {
                soltar(j, m, Clase.ANIMA, inclinacion, 24);
                if (Mejora.ENJAMBRE.la(j)) soltar(j, m, Clase.ANIMA, inclinacion, 0);
                soltar(j, m, Clase.ANIMA, inclinacion, -24);
            }
            case FAROL_PESADO -> soltar(j, m, Clase.ANIMA_GRANDE, inclinacion, 0);
            case FAROL_CARGADO -> {
                int dura = Mejora.VORAZ.la(j) ? TICKS_ANILLO_LARGO : TICKS_ANILLO;
                ANILLOS.put(j.getUUID(), j.server.getTickCount() + dura);
                Efecto.sobre(j, Efecto.Clase.ANILLO, 0, RADIO_ANILLO, dura);
            }
            case ARCO1, ARCO2 -> soltar(j, m, Clase.FLECHA, inclinacion, 0);
            case ARCO3 -> {
                boolean tres = Mejora.ANDANADA.la(j);
                if (tres) soltar(j, m, Clase.FLECHA, inclinacion, 0);
                soltar(j, m, Clase.FLECHA, inclinacion, tres ? 3.5F : 2.2F);
                soltar(j, m, Clase.FLECHA, inclinacion, tres ? -3.5F : -2.2F);
            }
            case ARCO_PESADO -> soltar(j, m, Clase.EXPLOSIVA, inclinacion, 0);
            case ARCO_CARGADO -> soltar(j, m, Clase.PERFORANTE, inclinacion, 0);
            case LLUVIA -> {
                int dura = Mejora.TORMENTA.la(j) ? TICKS_TORMENTA : TICKS_LLUVIA;
                Lluvia l = new Lluvia(j.serverLevel(), destino(j, inclinacion), j.server.getTickCount() + dura);
                if (LLUVIAS.put(j.getUUID(), l) != null) Efecto.cesar(j, Efecto.Clase.LLUVIA);
                Efecto.de(j, Efecto.Clase.LLUVIA, l.centro, 0, RADIO_LLUVIA, dura);
            }
            default -> {}
        }
        if (m.ordinal() <= Movimiento.FAROL_CARGADO.ordinal()) sonar(j, j.position(), m.esFuerte() ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.VEX_CHARGE, 0.8F, m.esFuerte() ? 0.6F : 1.3F);
        else sonar(j, j.position(), SoundEvents.ARROW_SHOOT, 1, m.esFuerte() ? 0.6F : 1.1F);
    }

    /** Mejora de la Segadora: el último golpe del combo sigue adelante sin ella. No repite a quien ya ha cortado. */
    static void filo(ServerPlayer j, Set<Integer> golpeados) {
        soltar(j, Movimiento.FILO, Clase.FILO, 0, 0, golpeados);
        sonar(j, j.position(), SoundEvents.SOUL_ESCAPE.value(), 0.9F, 1.5F);
    }

    private static void soltar(ServerPlayer j, Movimiento m, Clase clase, float inclinacion, float desvio) { soltar(j, m, clase, inclinacion, desvio, Set.of()); }

    private static void soltar(ServerPlayer j, Movimiento m, Clase clase, float inclinacion, float desvio, Set<Integer> ignorados) {
        Proyectil p = Registros.PROYECTIL.get().create(j.level());
        if (p == null) return;
        p.ignorar(ignorados);
        p.lanzar(j, m, clase, Vec3.directionFromRotation(inclinacion, j.getYRot() + desvio));
        j.level().addFreshEntity(p);
    }

    /** Suelo bajo el punto al que se apunta; si no se apunta a nada, el que queda al alcance. */
    private static Vec3 destino(ServerPlayer j, float inclinacion) {
        Vec3 ojos = j.getEyePosition(), dir = Vec3.directionFromRotation(inclinacion, j.getYRot());
        LivingEntity o = j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(ALCANCE_LLUVIA), EnemigoAbismo::isAlive).stream()
                .filter(e -> e.getBoundingBox().inflate(0.6).clip(ojos, ojos.add(dir.scale(ALCANCE_LLUVIA))).isPresent())
                .min(java.util.Comparator.comparingDouble(j::distanceToSqr)).orElse(null);
        if (o != null) return o.position();
        Vec3 p = j.level().clip(new ClipContext(ojos, ojos.add(dir.scale(ALCANCE_LLUVIA)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, j)).getLocation();
        var suelo = j.level().clip(new ClipContext(p.subtract(dir.scale(0.3)), p.add(0, -12, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, j));
        return suelo.getType() == HitResult.Type.MISS ? p : suelo.getLocation();
    }

    /** Explosión de la flecha de ceniza. Las marcas del Farol dentro de ella se gastan y la agrandan. */
    public static void explotar(ServerPlayer j, Movimiento m, Vec3 centro, LivingEntity directo) {
        ServerLevel mundo = j.serverLevel();
        // basta con que estalle junto a un marcado
        EnemigoAbismo marcado = directo instanceof EnemigoAbismo e && e.marcado() ? e
                : mundo.getEntitiesOfClass(EnemigoAbismo.class, new AABB(centro, centro).inflate(RADIO), e -> e.isAlive() && e.marcado()
                        && e.getBoundingBox().getCenter().distanceTo(centro) <= RADIO).stream()
                        .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(centro))).orElse(null);
        float radio = marcado != null ? RADIO_MARCA : RADIO;
        for (LivingEntity o : List.copyOf(mundo.getEntitiesOfClass(LivingEntity.class, new AABB(centro, centro).inflate(radio + 1),
                o -> Combate.golpeable(o) && o.getBoundingBox().getCenter().distanceTo(centro) <= radio + o.getBbWidth() / 2))) {
            boolean suyo = o instanceof EnemigoAbismo e && e.marcado();
            float parte = o == directo || marcado != null ? 1 : 0.5F;
            ServerPlayer autor = suyo ? ((EnemigoAbismo) o).gastarMarca() : null;
            Combate.golpeADistancia(j, o, m, parte * (suyo ? EXTRA_MARCA : 1));
            if (o == marcado) Combate.combinacion(j, autor, o);
        }
        Efecto.en(mundo, marcado != null ? Efecto.Clase.EXPLOSION_MARCADA : Efecto.Clase.EXPLOSION, centro, radio);
        if (Mejora.RESCOLDO.la(j)) prender(j, centro);
        sonar(j, centro, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, marcado != null ? 0.8F : 1.3F);
    }

    private static void prender(ServerPlayer j, Vec3 centro) {
        var suelo = j.level().clip(new ClipContext(centro.add(0, 0.2, 0), centro.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, j));
        if (suelo.getType() == HitResult.Type.MISS) return;
        RESCOLDOS.computeIfAbsent(j.getUUID(), id -> new ArrayList<>()).add(new Lluvia(j.serverLevel(), suelo.getLocation(), j.server.getTickCount() + TICKS_RESCOLDO));
        Efecto.de(j, Efecto.Clase.RESCOLDO, suelo.getLocation(), 0, RADIO_RESCOLDO, TICKS_RESCOLDO);
    }

    private static void arder(ServerPlayer j, Lluvia l, int quedan) {
        if (quedan % 10 == 0) quemar(j, l, RADIO_RESCOLDO, Movimiento.RESCOLDO);
    }

    private static void quemar(ServerPlayer j, Lluvia l, float radio, Movimiento m) {
        Vec3 c = l.centro;
        for (LivingEntity o : l.mundo.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radio, 3, radio), Combate::golpeable)) {
            if (o.distanceToSqr(c.x, o.getY(), c.z) > radio * radio) continue;
            Combate.golpeADistancia(j, o, m, 1);
            if (m == Movimiento.LLUVIA && Mejora.TORMENTA.la(j) && o instanceof EnemigoAbismo e) e.frenar(20);
        }
    }

    public static boolean conAnillo(ServerPlayer j) { return ANILLOS.containsKey(j.getUUID()); }

    /** Cesa todo lo que el jugador tenga en marcha, al caer o volver al punto de control. */
    static void cesar(ServerPlayer j) {
        if (ANILLOS.remove(j.getUUID()) != null) Efecto.cesar(j, Efecto.Clase.ANILLO);
        if (LLUVIAS.remove(j.getUUID()) != null) Efecto.cesar(j, Efecto.Clase.LLUVIA);
        if (RESCOLDOS.remove(j.getUUID()) != null) Efecto.cesar(j, Efecto.Clase.RESCOLDO);
    }

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) {
        if (ANILLOS.isEmpty() && LLUVIAS.isEmpty() && RESCOLDOS.isEmpty()) return;
        int ahora = evento.getServer().getTickCount();
        for (ServerPlayer j : evento.getServer().getPlayerList().getPlayers()) {
            Integer fin = ANILLOS.get(j.getUUID());
            if (fin != null) {
                if (ahora >= fin || !j.isAlive()) ANILLOS.remove(j.getUUID());
                else girar(j, ahora);
            }
            List<Lluvia> fuegos = RESCOLDOS.get(j.getUUID());
            if (fuegos != null) {
                fuegos.removeIf(f -> ahora >= f.fin || f.mundo != j.level());
                if (fuegos.isEmpty()) RESCOLDOS.remove(j.getUUID());
                for (Lluvia f : fuegos) arder(j, f, f.fin - ahora);
            }
            Lluvia l = LLUVIAS.get(j.getUUID());
            if (l != null) {
                if (ahora >= l.fin || l.mundo != j.level()) LLUVIAS.remove(j.getUUID());
                else llover(j, l, l.fin - ahora);
            }
        }
    }

    private static void girar(ServerPlayer j, int ahora) {
        if (ahora % 10 != 0) return;
        boolean hiere = false;
        for (LivingEntity o : j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(RADIO_ANILLO, 0.5, RADIO_ANILLO), Combate::golpeable)) {
            if (o.distanceTo(j) - o.getBbWidth() / 2 > RADIO_ANILLO) continue;
            Combate.golpeADistancia(j, o, Movimiento.FAROL_CARGADO, 1);
            if (o instanceof EnemigoAbismo e) e.marcar(j);
            hiere = true;
        }
        if (hiere && Mejora.VORAZ.la(j)) j.heal(0.5F);
    }

    private static void llover(ServerPlayer j, Lluvia l, int quedan) {
        Vec3 c = l.centro;
        if (quedan % 10 != 0) return;
        sonar(j, c, SoundEvents.FIRE_AMBIENT, 1.4F, 0.8F);
        quemar(j, l, RADIO_LLUVIA, Movimiento.LLUVIA);
    }

    private static void sonar(ServerPlayer j, Vec3 p, net.minecraft.sounds.SoundEvent s, float volumen, float tono) {
        j.level().playSound(null, p.x, p.y, p.z, s, SoundSource.PLAYERS, volumen, tono);
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) { if (evento.getEntity() instanceof ServerPlayer j) cesar(j); }

    @SubscribeEvent
    static void alParar(ServerStoppedEvent evento) {
        ANILLOS.clear();
        LLUVIAS.clear();
        RESCOLDOS.clear();
    }
}
