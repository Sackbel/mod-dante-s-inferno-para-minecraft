package com.nueveabismos.combate;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Paquetes.Fuerza;
import com.nueveabismos.combate.Paquetes.Tipo;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.entidad.SegadoraLanzada;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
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
    public static final int ALMAS_REMATE = 2;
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
    private static final DustParticleOptions BRONCE = new DustParticleOptions(new Vector3f(0.92F, 0.66F, 0.28F), 1.2F);

    /** La Furia se llena peleando, dura unos segundos y acelera, fortalece y cura. */
    public static final float FURIA_MAXIMA = 100;
    /** Ritmo al que se llena la barra con cada golpe, parry o remate. */
    private static final float GANANCIA_FURIA = 1 / 3F;
    private static final float FURIA_POR_TICK = FURIA_MAXIMA / 160, RAPIDEZ_FURIA = 1.25F, DANO_FURIA = 1.25F, CURA_FURIA = 0.7F;

    public static final int ESPERA_CAMPANADA = 240;
    public static final float RADIO_CAMPANADA = 7;
    /** Con la mejora del Badajo. */
    public static final float RADIO_ECO = 10;
    private static final int TICKS_CAMPANADA = 80, TICK_SEGUNDA_VUELTA = 14, TICK_REPLICA = 18;
    /** Parte del daño que llega con las mejoras de defensa. */
    private static final float DANO_HIERRO = 0.6F, DANO_AMPARO = 0.7F;
    public static final double ALCANCE_RAIZ = 13;
    /** Ticks que tiene el otro hermano para sumarse a un remate ya empezado. */
    public static final int VENTANA_REMATE_DOBLE = 16;
    private static final float DANO_REMATE_DOBLE = 1.6F, FURIA_COMBINACION = 24, DANO_BATEAR = 1.3F;
    private static final double PEGADO = 2.1;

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
        FarolPuesto farol;
        /** Hermano que se ha sumado al remate en curso. */
        ServerPlayer ayudante;
        /** Compañero al que está levantando y raíz de la que cuelga. */
        ServerPlayer levantado;
        BlockPos raiz;
        /** El que está conjurando. */
        Arbol.Don hechizo;
        final int[] especialListo = new int[Arma.values().length];
        float furia, rapidez = 1;
        boolean enFuria;
        /** Último tick ya procesado: con la Furia el tiempo avanza a saltos y no debe perderse ningún golpe. */
        int procesado;

        int t(int ahora) { return (int) ((ahora - inicio) * rapidez); }
    }

    private Combate() {}

    /** Lleva en la mano un arma que puede usar: la del otro hermano no responde. */
    public static boolean armado(Player j) {
        Arma a = Arma.de(j);
        if (a == null || j.level().isClientSide) return a != null;
        Hermano h = Hermano.de(j);
        return h.puedeUsar(a);
    }

    public static Movimiento movimiento(ServerPlayer j) { return estado(j).movimiento; }

    /** La Segadora está lanzada o el Farol en el suelo: se pelea con los puños. */
    public static boolean sinArma(ServerPlayer j) {
        Estado e = estado(j);
        return e.lanzada != null && !e.lanzada.isRemoved() || e.farol != null && !e.farol.isRemoved();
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
        if (accion.tipo() == Tipo.LEVANTAR_FIN || accion.tipo() == Tipo.SOLTAR) {
            if (e.movimiento == (accion.tipo() == Tipo.SOLTAR ? Movimiento.BALANCEO : Movimiento.LEVANTAR)) {
                iniciar(j, e, Movimiento.NINGUNO, 0);
            }
            return;
        }
        if (!j.isAlive() || j.isSpectator() || Caidos.caido(j) || !armado(j)
                || !Float.isFinite(accion.angulo()) || !Float.isFinite(accion.giro())) return;
        if (e.movimiento != Movimiento.REMATE) j.setYRot(Mth.wrapDegrees(accion.giro()));
        boolean apunta = accion.tipo() == Tipo.LIGERO || accion.tipo() == Tipo.CARGA_FIN || accion.tipo() == Tipo.PESADO;
        if (accion.tipo() == Tipo.ESPECIAL || apunta && Arma.de(j).aDistancia()) e.angulo = Mth.clamp(accion.angulo(), -80, 80);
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
                if (e.movimiento == Movimiento.REMATE || e.movimiento == Movimiento.BALANCEO || ahora(j) < e.esquivaLista) return;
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
                            : t >= CARGA_MINIMA ? Arma.de(j).cargado : Arma.de(j).pesado(e.previoCarga), 0);
                } else if (e.pendiente == Tipo.CARGA_INICIO) {
                    e.pendiente = Tipo.PESADO;
                    e.pendienteHasta = Integer.MAX_VALUE;
                }
            }
            case LEVANTAR_INICIO -> {
                ServerPlayer caido = Caidos.alcanzable(j);
                if (caido == null || !libre(e, t)) return;
                e.pendiente = null;
                if (Bendicion.MANO.gastar(j)) {
                    Caidos.alzar(caido);
                    return;
                }
                iniciar(j, e, Movimiento.LEVANTAR, 0);
                e.levantado = caido;
            }
            default -> {
                boolean cambio = accion.tipo() == Tipo.ARMA1 || accion.tipo() == Tipo.ARMA2;
                if (libre(e, t) || cambio && (e.movimiento == Movimiento.CARGANDO || cancelable(e, t))) ejecutar(j, e, accion.tipo());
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
                Arma arma = Arma.de(j);
                Movimiento golpe = arma.ligero(previo), trasPausa = arma.trasPausa(previo);
                boolean pausa = e.movimiento == Movimiento.NINGUNO && ahora(j) - e.finUltimo >= PAUSA_MINIMA && trasPausa != null;
                if (sinArma(j)) golpe = previo.siguientePuno();
                else if (pausa) golpe = trasPausa;
                else if (ahora(j) <= e.contraHasta) golpe = arma.contraataque;
                else if (previo == Movimiento.ESQUIVA || previo == Movimiento.NINGUNO && j.isSprinting()) golpe = arma.corriendo;
                Movimiento cerca = arma.cerca();
                if (cerca != null && !sinArma(j) && previo != cerca && golpe != arma.contraataque && alguienPegado(j)) golpe = cerca;
                e.contraHasta = 0;
                iniciar(j, e, golpe, 0);
            }
            case PESADO -> iniciar(j, e, sinArma(j) ? Movimiento.PUNO_FUERTE : Arma.de(j).pesado(previoReciente(j, e)), 0);
            case REMATAR -> {
                EnemigoAbismo victima = rematable(j);
                if (victima != null) {
                    e.rematado = victima;
                    victima.iniciarRemate(j);
                    acercar(j, victima);
                    e.invulnerableHasta = ahora(j) + Movimiento.REMATE.duracion;
                    iniciar(j, e, Movimiento.REMATE, 0);
                } else sumarse(j, e);
            }
            case CARGA_INICIO -> {
                e.previoCarga = previoReciente(j, e);
                iniciar(j, e, Movimiento.CARGANDO, 0);
            }
            case ESPECIAL -> {
                Arma arma = Arma.de(j);
                if (sinArma(j)) {
                    if (arma == Arma.FAROL) recogerFarol(j);
                    else e.lanzada.regresar();
                } else if (ahora(j) >= e.especialListo[arma.ordinal()]) iniciar(j, e, arma.especial, 0);
            }
            case MAGIA1, MAGIA2 -> {
                Arbol.Don hechizo = Arbol.equipado(j, tipo == Tipo.MAGIA2 ? 1 : 0);
                if (!Magia.puede(j, hechizo)) return;
                e.hechizo = hechizo;
                iniciar(j, e, Movimiento.CONJURO, 0);
            }
            case ARMA1, ARMA2 -> cambiarArma(j, e, tipo == Tipo.ARMA2 ? 1 : 0);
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

    public static boolean golpeable(LivingEntity o) {
        return o.isAlive() && !(o instanceof Player) && !(o instanceof ArmorStand);
    }

    private static void ganarFuria(ServerPlayer j, float cantidad) {
        Estado e = estado(j);
        if (e.enFuria || e.furia >= FURIA_MAXIMA) return;
        e.furia = Math.min(FURIA_MAXIMA, e.furia + cantidad * GANANCIA_FURIA * Arbol.ritmoFuria(j));
        if (e.furia >= FURIA_MAXIMA) sonar(j, SoundEvents.BELL_RESONATE, 0.8F, 1.2F);
        Paquetes.enviar(j, new Paquetes.Furia(e.furia / FURIA_MAXIMA, false));
    }

    public static void llenarFuria(ServerPlayer j) {
        Estado e = estado(j);
        if (e.enFuria) return;
        e.furia = FURIA_MAXIMA;
        Paquetes.enviar(j, new Paquetes.Furia(1, false));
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

    /** Las dos armas van en los dos primeros huecos; la que esté fuera de la mano vuelve con el cambio. */
    private static void cambiarArma(ServerPlayer j, Estado e, int hueco) {
        var inv = j.getInventory();
        Arma otra = Arma.de(inv.getItem(hueco));
        if (inv.selected == hueco || otra == null || !Hermano.de(j).puedeUsar(otra)) return;
        guardarFuera(e);
        inv.selected = hueco;
        j.connection.send(new ClientboundSetCarriedItemPacket(hueco));
        iniciar(j, e, Movimiento.NINGUNO, 0);
        sonar(j, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.8F, 0.8F);
    }

    private static void guardarFuera(Estado e) {
        if (e.lanzada != null) e.lanzada.discard();
        if (e.farol != null) e.farol.discard();
        e.lanzada = null;
        e.farol = null;
    }

    private static boolean alguienPegado(ServerPlayer j) {
        return !j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(PEGADO + 1),
                o -> golpeable(o) && alAlcance(j, o, (float) PEGADO, 120) && j.hasLineOfSight(o)).isEmpty();
    }

    /** Se une al remate que el hermano acaba de empezar; su animación se acelera para golpear a la vez. */
    private static void sumarse(ServerPlayer j, Estado e) {
        for (ServerPlayer o : j.serverLevel().players()) {
            Estado suyo = ESTADOS.get(o.getUUID());
            if (o == j || suyo == null || suyo.movimiento != Movimiento.REMATE || suyo.rematado == null || suyo.ayudante != null) continue;
            EnemigoAbismo v = suyo.rematado;
            int van = suyo.t(ahora(o));
            if (!v.isAlive() || !v.esPesado() || van > VENTANA_REMATE_DOBLE || !alAlcance(j, v, ALCANCE_REMATE, 160)) continue;
            suyo.ayudante = j;
            acercar(j, v);
            e.invulnerableHasta = ahora(j) + Movimiento.REMATE.duracion;
            iniciar(j, e, Movimiento.REMATE, 0, Math.min(5, Movimiento.REMATE.golpe / (float) Math.max(1, Movimiento.REMATE.golpe - van)));
            return;
        }
    }

    /** Premio común a las combinaciones: Furia para los dos y un destello propio. */
    static void combinacion(ServerPlayer j, Player hermano, LivingEntity o) {
        ganarFuria(j, FURIA_COMBINACION);
        if (hermano instanceof ServerPlayer h && h != j && !h.isRemoved()) ganarFuria(h, FURIA_COMBINACION);
        impacto(j, o, Fuerza.COMBINADO);
        j.serverLevel().sendParticles(ParticleTypes.FLASH, o.getX(), o.getY(0.6), o.getZ(), 1, 0, 0, 0, 0);
        j.serverLevel().sendParticles(ParticleTypes.END_ROD, o.getX(), o.getY(0.6), o.getZ(), 30, 0.2, 0.3, 0.2, 0.25);
        sonar(j, SoundEvents.BELL_BLOCK, 1, 1.5F);
        sonar(j, SoundEvents.TRIDENT_THUNDER.value(), 0.4F, 1.8F);
    }

    /** Impacto de un ánima, una flecha, el anillo o la lluvia de ceniza. */
    public static void golpeADistancia(ServerPlayer j, LivingEntity o, Movimiento m, float parte) {
        boolean furia = estado(j).enFuria;
        EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
        float factor = enemigo != null ? enemigo.factorDano(m, j) : 1;
        Vec3 antes = o.getDeltaMovement();
        o.invulnerableTime = 0;
        if (!o.hurt(j.damageSources().playerAttack(j), dano(j, m) * parte * factor)) return;
        // el empujón es el de cada ataque, no el normal de Minecraft
        o.setDeltaMovement(antes);
        if (m.empuje > 0) o.knockback(m.empuje, j.getX() - o.getX(), j.getZ() - o.getZ());
        if (enemigo != null && o.isAlive()) enemigo.perderAguante(m.aguante * Math.max(0.5F, factor), m.esFuerte());
        ganarFuria(j, m.esFuerte() ? 5 : 1.5F);
        Magia.ganar(j, m.esFuerte() ? 3 : 1);
        if (furia) j.heal(CURA_FURIA / 2);
        if (m == Movimiento.FILO) cosechar(j, o);
        if (m != Movimiento.LLUVIA && m != Movimiento.FAROL_CARGADO && m != Movimiento.RESCOLDO) impacto(j, o, m.esFuerte() ? Fuerza.FUERTE : Fuerza.LEVE);
        j.serverLevel().sendParticles(ParticleTypes.CRIT, o.getX(), o.getY(0.6), o.getZ(), 6, 0.2, 0.3, 0.2, 0.3);
    }

    /** Golpe de un hechizo: no recarga la magia. Devuelve si ha herido. */
    static boolean golpeMagico(ServerPlayer j, LivingEntity o, Movimiento m, float base) {
        EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
        float factor = enemigo != null ? enemigo.factorDano(m, j) : 1;
        Vec3 antes = o.getDeltaMovement();
        o.invulnerableTime = 0;
        if (!o.hurt(j.damageSources().playerAttack(j), base * m.dano * factor * Arbol.fuerza(j) * (estado(j).enFuria ? DANO_FURIA : 1))) return false;
        o.setDeltaMovement(antes);
        if (m.empuje > 0 && factor == 1) o.knockback(m.empuje, j.getX() - o.getX(), j.getZ() - o.getZ());
        if (enemigo != null && o.isAlive()) enemigo.perderAguante(m.aguante * Math.max(0.5F, factor), m.esFuerte());
        ganarFuria(j, m.esFuerte() ? 5 : 0.5F);
        if (m.esFuerte()) impacto(j, o, Fuerza.FUERTE);
        return true;
    }

    private static float dano(ServerPlayer j, Movimiento m) {
        // si cambia de arma con el disparo en el aire, cuenta la que lo hizo
        Arma arma = m == Movimiento.FILO ? Arma.SEGADORA : m.ordinal() <= Movimiento.FAROL_CARGADO.ordinal() ? Arma.FAROL : Arma.ARCO;
        float base = Arma.de(j) == arma ? (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE) : 6;
        return base * m.dano * Mejora.fuerza(j, arma) * (estado(j).enFuria ? DANO_FURIA : 1);
    }

    /** Mejora de la Segadora: cada enemigo que derrota la alimenta. */
    private static void cosechar(ServerPlayer j, LivingEntity o) {
        if (o.isAlive() || !Mejora.COSECHA.la(j)) return;
        j.heal(2);
        ganarFuria(j, 18);
        j.serverLevel().sendParticles(ParticleTypes.HEART, j.getX(), j.getY(1.1), j.getZ(), 1, 0.2, 0.1, 0.2, 0);
    }

    private static void dejarFarol(ServerPlayer j, Estado e) {
        FarolPuesto f = Registros.FAROL_PUESTO.get().create(j.level());
        if (f == null) return;
        f.poner(j);
        j.level().addFreshEntity(f);
        e.farol = f;
        gastarEspecial(j, e, Arma.FAROL);
        sonar(j, SoundEvents.LANTERN_PLACE, 1, 0.7F);
        sonar(j, SoundEvents.SOUL_ESCAPE.value(), 1, 0.8F);
    }

    public static void recogerFarol(ServerPlayer j) {
        Estado e = estado(j);
        if (e.farol != null) e.farol.discard();
        e.farol = null;
        if (libre(e, e.t(ahora(j)))) iniciar(j, e, Movimiento.ATRAPAR, 0);
    }

    private static void gastarEspecial(ServerPlayer j, Estado e, Arma arma) {
        e.especialListo[arma.ordinal()] = ahora(j) + arma.espera();
        Paquetes.enviar(j, new Paquetes.Espera(arma.ordinal(), arma.espera()));
    }

    /** Golpe de la Segadora en vuelo, a la ida o a la vuelta. */
    public static void golpeLanzado(ServerPlayer j, LivingEntity o, float multiplicador) {
        o.invulnerableTime = 0;
        if (!o.hurt(j.damageSources().playerAttack(j), (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE) * Mejora.fuerza(j, Arma.SEGADORA) * multiplicador)) return;
        if (o instanceof EnemigoAbismo e && o.isAlive()) e.perderAguante(6, false);
        impacto(j, o, Fuerza.LEVE);
        ganarFuria(j, 3);
        cosechar(j, o);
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

    /** Campanada: frena a los enemigos cercanos y hace sonar las campanas del camino. */
    private static void tanerCampanada(ServerPlayer j, Estado e) {
        gastarEspecial(j, e, Arma.BADAJO);
        boolean eco = Mejora.ECO.la(j);
        float radio = eco ? RADIO_ECO : RADIO_CAMPANADA;
        for (EnemigoAbismo o : j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(radio),
                o -> o.isAlive() && o.distanceTo(j) <= radio)) {
            o.frenarConCampana(TICKS_CAMPANADA);
            if (eco) o.aturdirUnMomento();
            j.serverLevel().sendParticles(ParticleTypes.NOTE, o.getX(), o.getY(1.1), o.getZ(), 3, 0.3, 0.1, 0.3, 0);
        }
        for (float r = 1.5F; r <= radio; r += 1.8F) {
            for (int i = 0; i < 20; i++) {
                float a = Mth.TWO_PI * i / 20;
                j.serverLevel().sendParticles(BRONCE, j.getX() + Mth.cos(a) * r, j.getY() + 0.25, j.getZ() + Mth.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
        sonar(j, SoundEvents.BELL_BLOCK, 1.6F, 0.5F);
        sonar(j, SoundEvents.BELL_RESONATE, 1.2F, 0.7F);
        Partida.golpearCampanas(j, radio, 360);
        impacto(j, j, Fuerza.FUERTE);
    }

    // --- Balanceo y ayuda al compañero -----------------------------------------------------

    public static void enganchar(ServerPlayer j, BlockPos raiz) {
        Estado e = estado(j);
        if (!j.isAlive() || Caidos.caido(j) || !armado(j) || Arma.de(j) != Arma.SEGADORA || sinArma(j)
                || e.movimiento != Movimiento.BALANCEO && !libre(e, e.t(ahora(j)))
                || raiz.getCenter().distanceTo(j.getEyePosition()) > ALCANCE_RAIZ + 1.5
                || !j.level().getBlockState(raiz).is(Registros.RAIZ.get())) return;
        e.pendiente = null;
        e.raiz = raiz;
        iniciar(j, e, Movimiento.BALANCEO, 0);
        Paquetes.difundir(j, new Paquetes.Gancho(j.getId(), Optional.of(raiz)));
        sonar(j, SoundEvents.ROOTS_BREAK, 1, 0.7F);
        sonar(j, SoundEvents.TRIDENT_RETURN, 0.6F, 1.2F);
    }

    /** Deja al jugador en reposo, por ejemplo al caer o al volver al punto de control. */
    public static void detener(ServerPlayer j) {
        Estado e = ESTADOS.get(j.getUUID());
        if (e == null) return;
        e.pendiente = null;
        e.bloqueando = false;
        guardarFuera(e);
        Disparos.cesar(j);
        Magia.cesar(j);
        if (e.movimiento != Movimiento.NINGUNO) iniciar(j, e, Movimiento.NINGUNO, 0);
    }

    public static void proteger(ServerPlayer j, int ticks) { estado(j).invulnerableHasta = ahora(j) + ticks; }

    private static void bloquear(ServerPlayer j, Estado e) {
        if (ahora(j) >= e.parryListo) {
            e.parryHasta = ahora(j) + VENTANA_PARRY;
            e.parryListo = e.parryHasta + ESPERA_PARRY;
        }
        iniciar(j, e, Movimiento.BLOQUEO, 0);
    }

    private static void iniciar(ServerPlayer j, Estado e, Movimiento m, float angulo) {
        iniciar(j, e, m, angulo, e.enFuria && m.esAtaque() && m != Movimiento.REMATE ? RAPIDEZ_FURIA : 1);
    }

    private static void iniciar(ServerPlayer j, Estado e, Movimiento m, float angulo, float rapidez) {
        if (e.movimiento == Movimiento.REMATE && e.rematado != null) {
            e.rematado.soltarRemate();
            e.rematado = null;
        }
        e.ayudante = null;
        if (e.levantado != null) Caidos.dejarDeLevantar(e.levantado);
        e.levantado = null;
        if (e.raiz != null && m != Movimiento.BALANCEO) {
            e.raiz = null;
            Paquetes.difundir(j, new Paquetes.Gancho(j.getId(), Optional.empty()));
        }
        if (e.movimiento != Movimiento.NINGUNO) {
            e.ultimo = e.movimiento;
            e.finUltimo = ahora(j);
        }
        e.movimiento = m;
        e.inicio = ahora(j);
        e.procesado = 0;
        e.rapidez = rapidez;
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
        if (m == Movimiento.LEVANTAR) {
            if (e.levantado == null || !Caidos.levantar(j, e.levantado)) iniciar(j, e, Movimiento.NINGUNO, 0);
            return;
        }
        if (m == Movimiento.BALANCEO) {
            j.resetFallDistance();
            if (e.raiz == null || !j.level().getBlockState(e.raiz).is(Registros.RAIZ.get())
                    || e.raiz.getCenter().distanceTo(j.position()) > ALCANCE_RAIZ + 6) iniciar(j, e, Movimiento.NINGUNO, 0);
            return;
        }
        if (m.esAtaque() && !m.esDisparo() && m != Movimiento.CONJURO && antes < m.golpe - 2 && t >= m.golpe - 2) {
            sonar(j, m.esFuerte() ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                    0.8F, m.esFuerte() ? 0.6F : Math.min(1.4F, 0.9F + 0.12F * m.ordinal()));
        }
        if (m.esAtaque() && antes < m.golpe && t >= m.golpe) {
            if (m == Movimiento.REMATE) consumarRemate(j, e);
            else if (m == Movimiento.CONJURO) Magia.conjurar(j, e.hechizo);
            else if (m == Movimiento.LANZAR) soltarSegadora(j, e);
            else if (m == Movimiento.CAMPANADA) tanerCampanada(j, e);
            else if (m == Movimiento.FAROL_DEJAR) dejarFarol(j, e);
            else if (m.esDisparo()) {
                if (m == Movimiento.LLUVIA) gastarEspecial(j, e, Arma.ARCO);
                Disparos.hacer(j, m, e.angulo);
            } else golpear(j, m);
        }
        if (m == Movimiento.ONDA && antes < TICK_REPLICA && t >= TICK_REPLICA && Mejora.REPLICA.la(j)) golpear(j, Movimiento.ONDA_ECO);
        if (m == Movimiento.CARGADO && t >= TICK_SEGUNDA_VUELTA && Mejora.GIRO.la(j)) {
            iniciar(j, e, Movimiento.CARGADO2, 0);
            return;
        }
        if (m == Movimiento.CARGANDO) {
            if (antes < CARGA_MINIMA && t >= CARGA_MINIMA) sonar(j, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.6F);
            if (t >= m.duracion) iniciar(j, e, sinArma(j) ? Movimiento.PUNO_FUERTE : Arma.de(j).cargado, 0);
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
        if (m.esDeBadajo()) {
            mazazo(j, m);
            if (m != Movimiento.ONDA_ECO) Partida.golpearCampanas(j, 3.6F, 200);
        } else if (!m.esPuno() && m != Movimiento.EMPUJON) estela(j, m);
        boolean furia = estado(j).enFuria;
        Arma arma = m.esPuno() || m == Movimiento.EMPUJON ? null : Arma.de(j);
        float base = (float) j.getAttributeValue(Attributes.ATTACK_DAMAGE) * (furia ? DANO_FURIA : 1) * Mejora.fuerza(j, arma);
        // si va a dar otra vuelta, la primera no los manda lejos
        Movimiento.Reaccion reaccion = m == Movimiento.CARGADO && Mejora.GIRO.la(j) ? Movimiento.Reaccion.NINGUNA : m.reaccion;
        Set<Integer> golpeados = new HashSet<>();
        for (LivingEntity o : j.level().getEntitiesOfClass(LivingEntity.class,
                j.getBoundingBox().inflate(m.alcance + 1, 1.5, m.alcance + 1),
                Combate::golpeable)) {
            if (!alAlcance(j, o, m.alcance, m.arco) || !j.hasLineOfSight(o)) continue;
            o.invulnerableTime = 0;
            EnemigoAbismo enemigo = o instanceof EnemigoAbismo x ? x : null;
            boolean batear = m.esDeBadajo() && enemigo != null && enemigo.sePuedeBatear(j);
            float factor = enemigo != null ? enemigo.factorDano(m, j) : 1;
            if (!o.hurt(j.damageSources().playerAttack(j), base * m.dano * factor * (batear ? DANO_BATEAR : 1))) continue;
            golpeados.add(o.getId());
            if (m.empuje > 0) o.knockback(m.empuje, j.getX() - o.getX(), j.getZ() - o.getZ());
            if (batear) combinacion(j, enemigo.batear(j), o);
            else if (enemigo != null && o.isAlive()) {
                enemigo.perderAguante(m, m.aguante * Math.max(0.5F, factor));
                if (factor == 1) enemigo.reaccionar(reaccion, j);
            }
            ganarFuria(j, m.esFuerte() ? 6 : 3);
            Magia.ganar(j, m.esFuerte() ? 5 : 2.5F);
            if (furia) j.heal(CURA_FURIA);
            if (arma == Arma.SEGADORA) cosechar(j, o);
            impacto(j, o, m.esFuerte() ? Fuerza.FUERTE : Fuerza.LEVE);
            j.serverLevel().sendParticles(ParticleTypes.CRIT, o.getX(), o.getY(0.6), o.getZ(),
                    m.esFuerte() ? 18 : 9, 0.2, 0.3, 0.2, 0.45);
            sonar(j, m.esFuerte() ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9F, 0.8F);
        }
        if (m == Movimiento.LIGERO4 && Mejora.FILO.la(j)) Disparos.filo(j, golpeados);
    }

    private static void consumarRemate(ServerPlayer j, Estado e) {
        EnemigoAbismo v = e.rematado;
        if (v == null || !v.isAlive()) return;
        v.invulnerableTime = 0;
        ServerPlayer h = e.ayudante != null && !e.ayudante.isRemoved() && !Caidos.caido(e.ayudante) ? e.ayudante : null;
        v.hurt(j.damageSources().playerAttack(j), v.danoRemate() * (h != null ? DANO_REMATE_DOBLE : 1));
        impacto(j, v, Fuerza.REMATE);
        if (h != null) {
            combinacion(j, h, v);
            h.heal(6);
        }
        j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, v.getX(), v.getY(0.5), v.getZ(), 40, 0.3, 0.6, 0.3, 0.12);
        sonar(j, SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 1.4F);
        sonar(j, SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.5F);
        j.heal(h != null ? 6 : 4);
        ganarFuria(j, 15);
        Magia.ganar(j, 15);
        Almas.repartir(j, v, ALMAS_REMATE);
        if (Arma.de(j) == Arma.SEGADORA && !sinArma(j)) cosechar(j, v);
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

    /** Los golpes al suelo levantan losas; los laterales dejan un arco de bronce. */
    private static void mazazo(ServerPlayer j, Movimiento m) {
        boolean suelo = m == Movimiento.BADAJO3 || m == Movimiento.ONDA || m == Movimiento.ONDA_ECO || m == Movimiento.BADAJO_CARGADO || m == Movimiento.BADAJO_CORRIENDO;
        if (!suelo) {
            for (int i = 0; i <= 12; i++) {
                float a = (j.getYRot() + (i / 12F - 0.5F) * m.arco) * Mth.DEG_TO_RAD;
                j.serverLevel().sendParticles(BRONCE, j.getX() - Mth.sin(a) * 2.4, j.getY() + 1, j.getZ() + Mth.cos(a) * 2.4, 1, 0.05, 0.08, 0.05, 0);
            }
            return;
        }
        BlockState piso = j.level().getBlockState(j.getOnPos());
        var polvo = new BlockParticleOption(ParticleTypes.BLOCK, piso.isAir() ? Blocks.DEEPSLATE.defaultBlockState() : piso);
        int rayos = m.arco == 360 ? 16 : 3;
        for (int i = 0; i < rayos; i++) {
            float a = (j.getYRot() + (m.arco == 360 ? i * 22.5F : (i - 1) * m.arco * 0.3F)) * Mth.DEG_TO_RAD;
            for (float r = 1.4F; r <= m.alcance; r += 0.9F) {
                j.serverLevel().sendParticles(polvo, j.getX() - Mth.sin(a) * r, j.getY() + 0.15, j.getZ() + Mth.cos(a) * r, 5, 0.18, 0.1, 0.18, 0.12);
            }
        }
        sonar(j, SoundEvents.GENERIC_EXPLODE.value(), 0.45F, m == Movimiento.BADAJO3 ? 1.3F : 0.9F);
        sonar(j, SoundEvents.BELL_BLOCK, 0.7F, 0.6F);
        if (m == Movimiento.ONDA || m == Movimiento.BADAJO_CARGADO) impacto(j, j, Fuerza.FUERTE);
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
        if (FarolPuesto.ampara(j)) evento.setAmount(evento.getAmount() * DANO_AMPARO);
        evento.setAmount(evento.getAmount() * Magia.defensa(j));
        Estado e = estado(j);
        if (e.movimiento.esDeBadajo() && e.movimiento.esFuerte() && Mejora.HIERRO.la(j)) evento.setAmount(evento.getAmount() * DANO_HIERRO);
        if (ahora(j) < e.invulnerableHasta) {
            evento.setCanceled(true);
            return;
        }
        Vec3 origen = fuente.getSourcePosition();
        EnemigoAbismo enemigo = fuente.getEntity() instanceof EnemigoAbismo x ? x : null;
        if (e.movimiento != Movimiento.BLOQUEO || origen == null
                || Math.abs(diferencia(j.getYRot(), origen.x - j.getX(), origen.z - j.getZ())) > 75
                || enemigo != null && enemigo.atacaImparable()) {
            if (Magia.absorber(j)) evento.setCanceled(true);
            return;
        }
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
            Magia.ganar(j, 8);
            impacto(j, atacante, Fuerza.PARRY);
        } else {
            evento.setAmount(evento.getAmount() * DANO_BLOQUEADO);
            sonar(j, SoundEvents.SHIELD_BLOCK, 0.9F, 0.8F);
            impacto(j, atacante, Fuerza.BLOQUEADO);
        }
    }

    /** Un golpe interrumpe la ayuda al compañero y suelta de la raíz. */
    @SubscribeEvent
    static void trasRecibirDano(LivingDamageEvent.Post evento) {
        if (!(evento.getEntity() instanceof ServerPlayer j) || evento.getNewDamage() <= 0) return;
        Estado e = ESTADOS.get(j.getUUID());
        if (e != null && (e.movimiento == Movimiento.LEVANTAR || e.movimiento == Movimiento.BALANCEO)) iniciar(j, e, Movimiento.NINGUNO, 0);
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
        if (e != null) guardarFuera(e);
        if (e != null && e.levantado != null) Caidos.dejarDeLevantar(e.levantado);
    }
}
