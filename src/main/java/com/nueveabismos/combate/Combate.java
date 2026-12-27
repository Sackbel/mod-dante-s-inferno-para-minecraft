package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Paquetes.Fuerza;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.SegadoraLanzada;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

/** Reglas del combate. Todo se decide en el servidor; el cliente solo pide y anima. */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Combate {
    public static final int VENTANA_PARRY = 4;
    public static final int CARGA_MINIMA = 12;
    public static final int ALMAS_REMATE = 5;
    public static final float ALCANCE_REMATE = 5;
    /** Ticks para pulsar de nuevo y convertir el paso en voltereta. */
    public static final int VENTANA_VOLTERETA = 7;
    public static final int ESPERA_PASO = 11, ESPERA_VOLTERETA = 17;
    private static final int INVULNERABLE_PASO = 5, INVULNERABLE_VOLTERETA = 9;
    private static final int VENTANA_CONTRAATAQUE = 22;
    private static final int ESPERA_PARRY = 12;
    private static final int MEMORIA_COMBO = 14, PAUSA_MINIMA = 3, MEMORIA_BOTON = 10;
    private static final float DANO_BLOQUEADO = 0.2F;
    private static final DustParticleOptions ESTELA = new DustParticleOptions(new Vector3f(0.56F, 0.89F, 0.82F), 1.1F);

    /** La Furia se llena peleando, dura unos segundos y acelera, fortalece y cura. */
    public static final float FURIA_MAXIMA = 100;
    /** Ritmo al que se llena la barra con cada golpe, parry o remate. */
    private static final float GANANCIA_FURIA = 1 / 3F;
    private static final float FURIA_POR_TICK = FURIA_MAXIMA / 160, RAPIDEZ_FURIA = 1.25F, DANO_FURIA = 1.25F, CURA_FURIA = 0.7F;

    private static final Map<UUID, Estado> ESTADOS = new HashMap<>();

    private static final class Estado {
        Movimiento movimiento = Movimiento.NINGUNO, ultimo = Movimiento.NINGUNO;
        Movimiento previoCarga = Movimiento.NINGUNO;
        Tipo pendiente;
        float angulo;
        int inicio, finUltimo, invulnerableHasta, esquivaLista, parryListo, parryHasta, volteretaHasta, contraHasta, pendienteHasta;
        boolean bloqueando;
        EnemigoAbismo rematado;
        SegadoraLanzada lanzada;
        float furia, rapidez = 1;
        boolean enFuria;
        /** Último tick ya procesado: con la Furia el tiempo avanza a saltos y no debe perderse ningún golpe. */
        int procesado;

        int t(int ahora) { return (int) ((ahora - inicio) * rapidez); }
    }

    private Combate() {}

    public static boolean armado(Player j) { return j.getMainHandItem().is(Registros.SEGADORA.get()); }

    public static Movimiento movimiento(ServerPlayer j) { return estado(j).movimiento; }

    public static boolean sinArma(ServerPlayer j) {
        Estado e = estado(j);
        return e.lanzada != null && !e.lanzada.isRemoved();
    }

    public static float furia(ServerPlayer j) { return estado(j).furia; }

    public static boolean enFuria(ServerPlayer j) { return estado(j).enFuria; }

    private static Estado estado(ServerPlayer j) { return ESTADOS.computeIfAbsent(j.getUUID(), id -> new Estado()); }

    private static int ahora(ServerPlayer j) { return j.server.getTickCount(); }

    // --- Entrada ---------------------------------------------------------------------------

    public static void recibir(ServerPlayer j, Paquetes.Accion accion) {
        Estado e = estado(j);
        if (accion.tipo() == Tipo.BLOQUEO_FIN) {
            e.bloqueando = false;
            // un toque basta para el parry: la guardia se mantiene hasta que pasa su ventana
            if (e.movimiento == Movimiento.BLOQUEO && ahora(j) > e.parryHasta) iniciar(j, e, Movimiento.NINGUNO, 0);
            return;
        }
        if (!j.isAlive() || j.isSpectator() || !armado(j)
                || !Float.isFinite(accion.angulo()) || !Float.isFinite(accion.giro())) return;
        if (e.movimiento != Movimiento.REMATE) j.setYRot(Mth.wrapDegrees(accion.giro()));
        if (accion.tipo() == Tipo.LANZAR) e.angulo = Mth.clamp(accion.angulo(), -80, 80);
        int t = e.t(ahora(j));
        switch (accion.tipo()) {
            case BLOQUEO_INICIO -> {
                e.bloqueando = true;
                if (libre(e, t) || cancelable(e, t)) {
                    e.pendiente = null;
                    bloquear(j, e);
                }
            }
            case ESQUIVAR -> {
                if (e.movimiento == Movimiento.REMATE || ahora(j) < e.esquivaLista) return;
                e.pendiente = null;
                e.invulnerableHasta = ahora(j) + INVULNERABLE_PASO;
                e.esquivaLista = ahora(j) + ESPERA_PASO;
                e.volteretaHasta = ahora(j) + VENTANA_VOLTERETA + 2;
                iniciar(j, e, Movimiento.PASO, accion.angulo());
                sonar(j, SoundEvents.PLAYER_ATTACK_WEAK, 0.7F, 0.7F);
            }
            case VOLTERETA -> {
                if (ahora(j) > e.volteretaHasta
                        || e.movimiento != Movimiento.PASO && e.movimiento != Movimiento.NINGUNO) return;
                e.volteretaHasta = 0;
                e.pendiente = null;
                e.invulnerableHasta = ahora(j) + INVULNERABLE_VOLTERETA;
                e.esquivaLista = ahora(j) + ESPERA_VOLTERETA;
                iniciar(j, e, Movimiento.ESQUIVA, accion.angulo());
            }
            case CARGA_FIN -> {
                if (e.movimiento == Movimiento.CARGANDO) {
                    iniciar(j, e, sinArma(j) ? Movimiento.PUNO_FUERTE
                            : t >= CARGA_MINIMA ? Movimiento.CARGADO : e.previoCarga.pesadoTras(), 0);
                } else if (e.pendiente == Tipo.CARGA_INICIO) {
                    e.pendiente = Tipo.PESADO;
                    e.pendienteHasta = Integer.MAX_VALUE;
                }
            }
            default -> {
                if (libre(e, t)) ejecutar(j, e, accion.tipo());
                else {
                    e.pendiente = accion.tipo();
                    // la carga sigue pedida mientras se mantenga el botón
                    e.pendienteHasta = accion.tipo() == Tipo.CARGA_INICIO ? Integer.MAX_VALUE : ahora(j) + MEMORIA_BOTON;
                }
            }
        }
    }

    private static boolean libre(Estado e, int t) {
        return e.movimiento == Movimiento.NINGUNO || t >= e.movimiento.enlace;
    }

    /** La guardia corta la preparación y el final de un golpe, pero no el impacto. */
    private static boolean cancelable(Estado e, int t) {
        return e.movimiento.esAtaque() && e.movimiento != Movimiento.REMATE
                && (t < e.movimiento.golpe - 1 || t > e.movimiento.golpe + 1);
    }

    private static void ejecutar(ServerPlayer j, Estado e, Tipo tipo) {
        e.pendiente = null;
        switch (tipo) {
            case LIGERO -> {
                if (e.movimiento == Movimiento.BLOQUEO && e.bloqueando && ahora(j) > e.contraHasta) {
                    iniciar(j, e, Movimiento.EMPUJON, 0);
                    return;
                }
                Movimiento previo = e.movimiento != Movimiento.NINGUNO ? e.movimiento
                        : ahora(j) - e.finUltimo <= MEMORIA_COMBO ? e.ultimo : Movimiento.NINGUNO;
                Movimiento golpe = previo.siguienteLigero();
                boolean pausa = e.movimiento == Movimiento.NINGUNO && ahora(j) - e.finUltimo >= PAUSA_MINIMA
                        && (previo == Movimiento.LIGERO2 || previo == Movimiento.LIGERO3);
                if (sinArma(j)) golpe = previo.siguientePuno();
                else if (pausa) golpe = Movimiento.FINAL_LENTO;
                else if (ahora(j) <= e.contraHasta) golpe = Movimiento.CONTRAATAQUE;
                else if (previo == Movimiento.ESQUIVA || previo == Movimiento.NINGUNO && j.isSprinting()) golpe = Movimiento.CORRIENDO;
                e.contraHasta = 0;
                iniciar(j, e, golpe, 0);
            }
            case PESADO -> iniciar(j, e, sinArma(j) ? Movimiento.PUNO_FUERTE : previoReciente(j, e).pesadoTras(), 0);
            case REMATAR -> {
                EnemigoAbismo victima = rematable(j);
                if (victima != null) {
                    e.rematado = victima;
                    victima.iniciarRemate(j);
                    acercar(j, victima);
                    e.invulnerableHasta = ahora(j) + Movimiento.REMATE.duracion;
                    iniciar(j, e, Movimiento.REMATE, 0);
                }
            }
            case CARGA_INICIO -> {
                e.previoCarga = previoReciente(j, e);
                iniciar(j, e, Movimiento.CARGANDO, 0);
            }
            case LANZAR -> {
                if (sinArma(j)) e.lanzada.regresar();
                else iniciar(j, e, Movimiento.LANZAR, 0);
            }
            case FURIA -> {
                if (e.enFuria || e.furia < FURIA_MAXIMA) return;
                e.enFuria = true;
                e.invulnerableHasta = ahora(j) + Movimiento.FURIA.duracion;
                iniciar(j, e, Movimiento.FURIA, 0);
                Paquetes.enviar(j, new Paquetes.Furia(1, true));
                sonar(j, SoundEvents.WARDEN_SONIC_CHARGE, 0.8F, 1.5F);
                for (LivingEntity o : j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(3.5), Combate::golpeable)) {
                    o.knockback(0.9, j.getX() - o.getX(), j.getZ() - o.getZ());
                }
            }
            default -> {}
        }
    }

    /** Lleva al jugador junto a la víctima; el rozamiento del suelo lo frena a la distancia justa. */
    private static void acercar(ServerPlayer j, LivingEntity v) {
        Vec3 d = v.position().subtract(j.position()).multiply(1, 0, 1);
        double falta = d.length() - 1.7;
        if (falta <= 0) return;
        j.setDeltaMovement(d.normalize().scale(falta / 2.2));
        j.hurtMarked = true;
    }

    private static Movimiento previoReciente(ServerPlayer j, Estado e) {
        return e.movimiento != Movimiento.NINGUNO ? e.movimiento
                : ahora(j) - e.finUltimo <= MEMORIA_COMBO ? e.ultimo : Movimiento.NINGUNO;
    }

    private static boolean golpeable(LivingEntity o) {
        return o.isAlive() && !(o instanceof Player) && !(o instanceof ArmorStand);
    }

    private static void ganarFuria(ServerPlayer j, float cantidad) {
        Estado e = estado(j);
        if (e.enFuria || e.furia >= FURIA_MAXIMA) return;
        e.furia = Math.min(FURIA_MAXIMA, e.furia + cantidad * GANANCIA_FURIA);
        if (e.furia >= FURIA_MAXIMA) sonar(j, SoundEvents.BELL_RESONATE, 0.8F, 1.2F);
        Paquetes.enviar(j, new Paquetes.Furia(e.furia / FURIA_MAXIMA, false));
    }

    private static void gastarFuria(ServerPlayer j, Estado e) {
        e.furia -= FURIA_POR_TICK;
        if (e.furia <= 0 || !j.isAlive()) {
            e.furia = 0;
            e.enFuria = false;
        }
        if (!e.enFuria || ahora(j) % 5 == 0) Paquetes.enviar(j, new Paquetes.Furia(e.furia / FURIA_MAXIMA, e.enFuria));
        if (ahora(j) % 3 == 0) {
            j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, j.getX(), j.getY(0.5), j.getZ(), 2, 0.3, 0.5, 0.3, 0.01);
        }
    }

    /** Golpe de la Segadora en vuelo, a la ida o a la vuelta. */
    public static void golpeLanzado(ServerPlayer j, LivingEntity o, float multiplicador) {
        o.invulnerableTime = 0;
        if (!o.hurt(j.damageSources().playerAttack(j), (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplicador)) return;
        if (o instanceof EnemigoAbismo e && o.isAlive()) e.perderAguante(6, false);
        impacto(j, o, Fuerza.LEVE);
        ganarFuria(j, 3);
    }

    public static void atrapar(ServerPlayer j) {
        Estado e = estado(j);
        e.lanzada = null;
        sonar(j, SoundEvents.TRIDENT_RETURN, 1, 1.3F);
        if (libre(e, e.t(ahora(j)))) iniciar(j, e, Movimiento.ATRAPAR, 0);
    }

    private static void soltarSegadora(ServerPlayer j, Estado e) {
        SegadoraLanzada s = Registros.SEGADORA_LANZADA.get().create(j.level());
        if (s == null) return;
        s.lanzar(j, Vec3.directionFromRotation(e.angulo, j.getYRot()));
        j.level().addFreshEntity(s);
        e.lanzada = s;
        sonar(j, SoundEvents.TRIDENT_THROW.value(), 1, 0.7F);
    }

    private static void bloquear(ServerPlayer j, Estado e) {
        if (ahora(j) >= e.parryListo) {
            e.parryHasta = ahora(j) + VENTANA_PARRY;
            e.parryListo = e.parryHasta + ESPERA_PARRY;
        }
        iniciar(j, e, Movimiento.BLOQUEO, 0);
    }

    private static void iniciar(ServerPlayer j, Estado e, Movimiento m, float angulo) {
        if (e.movimiento == Movimiento.REMATE && e.rematado != null) {
            e.rematado.soltarRemate();
            e.rematado = null;
        }
        if (e.movimiento != Movimiento.NINGUNO) {
            e.ultimo = e.movimiento;
            e.finUltimo = ahora(j);
        }
        e.movimiento = m;
        e.inicio = ahora(j);
        e.procesado = 0;
        e.rapidez = e.enFuria && m.esAtaque() && m != Movimiento.REMATE ? RAPIDEZ_FURIA : 1;
        Paquetes.difundir(j, new Paquetes.Estado(j.getId(), m, angulo, e.rapidez));
    }

    // --- Avance por tick -------------------------------------------------------------------

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) {
        for (ServerPlayer j : evento.getServer().getPlayerList().getPlayers()) {
            Estado e = ESTADOS.get(j.getUUID());
            if (e == null) continue;
            if (e.enFuria) gastarFuria(j, e);
            if (e.movimiento != Movimiento.NINGUNO) avanzar(j, e);
        }
    }

    private static void avanzar(ServerPlayer j, Estado e) {
        if (!j.isAlive() || !armado(j)) {
            e.pendiente = null;
            e.bloqueando = false;
            iniciar(j, e, Movimiento.NINGUNO, 0);
            return;
        }
        Movimiento m = e.movimiento;
        int t = e.t(ahora(j)), antes = e.procesado;
        e.procesado = t;
        if (m.esAtaque() && antes < m.golpe - 2 && t >= m.golpe - 2) {
            sonar(j, m.esFuerte() ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                    0.8F, m.esFuerte() ? 0.6F : Math.min(1.4F, 0.9F + 0.12F * m.ordinal()));
        }
        if (m.esAtaque() && antes < m.golpe && t >= m.golpe) {
            if (m == Movimiento.REMATE) consumarRemate(j, e);
            else if (m == Movimiento.LANZAR) soltarSegadora(j, e);
            else golpear(j, m);
        }
        if (m == Movimiento.CARGANDO) {
            if (antes < CARGA_MINIMA && t >= CARGA_MINIMA) sonar(j, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.6F);
            if (t >= m.duracion) iniciar(j, e, sinArma(j) ? Movimiento.PUNO_FUERTE : Movimiento.CARGADO, 0);
            return;
        }
        if (m == Movimiento.BLOQUEO && !e.bloqueando && ahora(j) > e.parryHasta) {
            iniciar(j, e, Movimiento.NINGUNO, 0);
            return;
        }
        if (e.pendiente != null && ahora(j) > e.pendienteHasta) e.pendiente = null;
        if (e.pendiente != null && t >= m.enlace) ejecutar(j, e, e.pendiente);
        else if (t >= m.duracion) {
            if (e.bloqueando) bloquear(j, e);
            else iniciar(j, e, Movimiento.NINGUNO, 0);
        }
    }

    private static void golpear(ServerPlayer j, Movimiento m) {
        if (!m.esPuno() && m != Movimiento.EMPUJON) estela(j, m);
        boolean furia = estado(j).enFuria;
        float base = (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE) * (furia ? DANO_FURIA : 1);
        for (LivingEntity o : j.level().getEntitiesOfClass(LivingEntity.class,
                j.getBoundingBox().inflate(m.alcance + 1, 1.5, m.alcance + 1),
                Combate::golpeable)) {
            if (!alAlcance(j, o, m.alcance, m.arco) || !j.hasLineOfSight(o)) continue;
            o.invulnerableTime = 0;
            EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
            float factor = enemigo != null ? enemigo.factorDano(m, j) : 1;
            if (!o.hurt(j.damageSources().playerAttack(j), base * m.dano * factor)) continue;
            if (m.empuje > 0) o.knockback(m.empuje, j.getX() - o.getX(), j.getZ() - o.getZ());
            if (enemigo != null && o.isAlive()) {
                enemigo.perderAguante(m.aguante * Math.max(0.5F, factor), m.esFuerte());
                if (factor == 1) enemigo.reaccionar(m.reaccion, j);
            }
            ganarFuria(j, m.esFuerte() ? 6 : 3);
            if (furia) j.heal(CURA_FURIA);
            impacto(j, o, m.esFuerte() ? Fuerza.FUERTE : Fuerza.LEVE);
            j.serverLevel().sendParticles(ParticleTypes.CRIT, o.getX(), o.getY(0.6), o.getZ(),
                    m.esFuerte() ? 18 : 9, 0.2, 0.3, 0.2, 0.45);
            sonar(j, m.esFuerte() ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9F, 0.8F);
        }
    }

    private static void consumarRemate(ServerPlayer j, Estado e) {
        EnemigoAbismo v = e.rematado;
        if (v == null || !v.isAlive()) return;
        v.invulnerableTime = 0;
        v.hurt(j.damageSources().playerAttack(j), v.danoRemate());
        impacto(j, v, Fuerza.REMATE);
        j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, v.getX(), v.getY(0.5), v.getZ(), 40, 0.3, 0.6, 0.3, 0.12);
        sonar(j, SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 1.4F);
        sonar(j, SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.5F);
        j.heal(4);
        ganarFuria(j, 15);
        Almas.dar(j, ALMAS_REMATE);
    }

    private static EnemigoAbismo rematable(ServerPlayer j) {
        List<EnemigoAbismo> cerca = j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(ALCANCE_REMATE + 1),
                o -> o.sePuedeRematar() && alAlcance(j, o, ALCANCE_REMATE, 160) && j.hasLineOfSight(o));
        return cerca.stream().min(Comparator.comparingDouble(j::distanceToSqr)).orElse(null);
    }

    public static boolean alAlcance(LivingEntity quien, LivingEntity otro, float alcance, float arco) {
        double dx = otro.getX() - quien.getX(), dz = otro.getZ() - quien.getZ();
        double distancia = Math.sqrt(dx * dx + dz * dz) - otro.getBbWidth() / 2;
        if (distancia > alcance || Math.abs(otro.getY() - quien.getY()) > 2.5) return false;
        return distancia < 0.7 || Math.abs(diferencia(quien.getYRot(), dx, dz)) <= arco / 2;
    }

    private static float diferencia(float giro, double dx, double dz) {
        return Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - giro);
    }

    private static void estela(ServerPlayer j, Movimiento m) {
        boolean vertical = m == Movimiento.LIGERO4 || m == Movimiento.PESADO
                || m == Movimiento.FINAL_LENTO || m == Movimiento.ASCENDENTE;
        for (int i = 0; i <= 14; i++) {
            float f = i / 14F - 0.5F;
            float giro = (j.getYRot() + (vertical ? 0 : f * m.arco)) * Mth.DEG_TO_RAD;
            double r = m.alcance - 0.5, alto = 1.1;
            if (vertical) {
                double a = (0.05 + (f + 0.5) * 0.6) * Math.PI;
                r = Math.sin(a) * (m.alcance - 0.5);
                alto = 0.4 + Math.cos(a) * 2.6;
            }
            j.serverLevel().sendParticles(ESTELA, j.getX() - Mth.sin(giro) * r, j.getY() + Math.max(0.1, alto),
                    j.getZ() + Mth.cos(giro) * r, 1, 0.05, 0.05, 0.05, 0);
        }
    }

    private static void impacto(ServerPlayer j, LivingEntity o, Fuerza f) {
        Paquetes.difundir(j, new Paquetes.Impacto(j.getId(), o.getId(), f));
    }

    private static void sonar(ServerPlayer j, SoundEvent sonido, float volumen, float tono) {
        j.level().playSound(null, j.getX(), j.getY(), j.getZ(), sonido, SoundSource.PLAYERS, volumen, tono);
    }

    // --- Defensa ---------------------------------------------------------------------------

    @SubscribeEvent
    static void alRecibirDano(LivingIncomingDamageEvent evento) {
        DamageSource fuente = evento.getSource();
        if (!(evento.getEntity() instanceof ServerPlayer j) || fuente.getEntity() == null
                || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Estado e = ESTADOS.get(j.getUUID());
        if (e == null) return;
        if (ahora(j) < e.invulnerableHasta) {
            evento.setCanceled(true);
            return;
        }
        Vec3 origen = fuente.getSourcePosition();
        if (e.movimiento != Movimiento.BLOQUEO || origen == null
                || Math.abs(diferencia(j.getYRot(), origen.x - j.getX(), origen.z - j.getZ())) > 75) return;
        EnemigoAbismo enemigo = fuente.getEntity() instanceof EnemigoAbismo x ? x : null;
        if (enemigo != null && enemigo.atacaImparable()) return;
        LivingEntity atacante = fuente.getEntity() instanceof LivingEntity x ? x : j;
        Vec3 frente = j.getEyePosition().add(j.getLookAngle().scale(0.8));
        if (ahora(j) <= e.parryHasta) {
            evento.setCanceled(true);
            e.parryListo = 0;
            e.contraHasta = ahora(j) + VENTANA_CONTRAATAQUE;
            iniciar(j, e, Movimiento.PARRY, 0);
            if (enemigo != null) enemigo.sufrirParry(j);
            j.serverLevel().sendParticles(ParticleTypes.END_ROD, frente.x, frente.y, frente.z, 16, 0.1, 0.1, 0.1, 0.18);
            sonar(j, SoundEvents.ANVIL_LAND, 0.5F, 1.8F);
            ganarFuria(j, 12);
            impacto(j, atacante, Fuerza.PARRY);
        } else {
            evento.setAmount(evento.getAmount() * DANO_BLOQUEADO);
            sonar(j, SoundEvents.SHIELD_BLOCK, 0.9F, 0.8F);
            impacto(j, atacante, Fuerza.BLOQUEADO);
        }
    }

    @SubscribeEvent
    static void alEmpujar(LivingKnockBackEvent evento) {
        if (evento.getEntity() instanceof ServerPlayer j) {
            Estado e = ESTADOS.get(j.getUUID());
            if (e != null && e.movimiento == Movimiento.BLOQUEO) evento.setStrength(evento.getStrength() * 0.4F);
        }
    }

    @SubscribeEvent
    static void alSalir(PlayerEvent.PlayerLoggedOutEvent evento) {
        Estado e = ESTADOS.remove(evento.getEntity().getUUID());
        if (e != null && e.rematado != null) e.rematado.soltarRemate();
        if (e != null && e.lanzada != null) e.lanzada.discard();
    }
}
