package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Dificultad;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Base de los enemigos del mod: ataques anunciados, aguante, aturdimiento, remate y reacciones a los golpes. */
public abstract class EnemigoAbismo extends Monster {
    /** Solo ATAQUE_IMPARABLE y CARGA se anuncian en rojo, y solo deben usarlos enemigos pesados, élites y jefes. */
    public enum Accion {
        NINGUNA, ATAQUE, ATAQUE_LARGO, ATAQUE_IMPARABLE, TAMBALEO, ATURDIDO, REMATADO, DERRIBADO, LANZADO, ENRAIZADO,
        ATAQUE_DOBLE, CARGA, SURGIR, AGARRAR, ESCRIBIR,
        /** Un jefe sin fuerzas que espera la escena de botones. */
        RENDIDO,
        /** Lo que un jefe prepara a la vista de todos, y el paso de una fase a otra. */
        CONJURAR, CAMBIAR,
        /** Pelean entre ellos por algo, y a los hermanos ni los miran. */
        DISPUTAR
    }

    private static final Accion[] ACCIONES = Accion.values();
    private static final EntityDataAccessor<Byte> ACCION =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> AGUANTE =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> MARCADO =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> REFORZADO =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BOOLEAN);
    public static final int TICKS_MARCA = 120, TICKS_MARCA_LARGA = 200;
    private static final double SALTO_MARCA = 7;
    /** Ticks en el suelo en los que aún se puede batear a quien ha lanzado el otro hermano. */
    private static final int MARGEN_BATEO = 8;
    /** Sale de la tierra sin poder recibir daño ni atacar. */
    public static final int TICKS_SURGIR = 24;
    /** Entre los golpes de dos enemigos al mismo hermano: siempre da tiempo a responder a los dos. */
    public static final int SEPARACION = 10;
    private static final int TICKS_TAMBALEO = 14, TICKS_ATURDIDO = 90, TICKS_DERRIBADO = 28, TICKS_ENRAIZADO = 120,
            ESPERA_AGUANTE = 60;
    private static final float DANO_AGUANTE_PARRY = 16, DANO_CHOQUE = 6, DANO_BATEADO = 16, DANO_ARROLLAR = 10;

    /** Ticks desde que empezó la acción actual (en ambos lados). */
    private int tiempo;
    private int ultimoGolpe;
    /** Pausa breve tras un golpe ligero. */
    private int frenado;
    /** Mientras dura, chocar contra una pared u otro enemigo hace daño. */
    private int proyectado;
    private Player proyectadoPor;
    /** Quién lo lanzó por el aire, y si después lo han bateado: entonces arrolla a todos los que toca. */
    private Player lanzadoPor;
    private boolean bateado;
    private float danoBateo;
    private final Set<Integer> arrollados = new HashSet<>();
    private int marca;
    private ServerPlayer marcadoPor;
    protected int esperaAtaque = 20;
    /** Vida de la que no baja hasta superar una escena. */
    private float limite;
    private Dificultad dificultad = Dificultad.DESCENSO;
    /** Ticks que le quedan bajo el efecto de la campanada. */
    private int campana;
    private static final ResourceLocation FRENO = NueveAbismos.id("campanada"), PRISA = NueveAbismos.id("refuerzo");
    /** Parte del daño que recibe con su nombre escrito. */
    private static final float DANO_REFORZADO = 0.5F;
    private int refuerzo;
    private Escribano autorRefuerzo;
    /** Nombre con doble firma: protege hasta que lo hieren los dos hermanos, uno poco después del otro. */
    public static final int TICKS_FIRMA = 100;
    private boolean sellado;
    private Player firma;
    private int quedaFirma;
    /** A quien le ha tocado el turno: van todos a por él y descuidan la espalda. */
    private ServerPlayer atiende;
    private static final float DANO_DESCUIDADO = 1.4F, DANO_VELADO = 0.15F;
    private boolean velado;
    // Solo cliente: animaciones en curso
    public final AnimationState reposo = new AnimationState(), gesto = new AnimationState(), sacudida = new AnimationState(), muerte = new AnimationState();
    /** Si murió derribado o por el aire: ya no tiene que caer. */
    public boolean murioTumbado;
    /** Hasta cuándo se queda clavado en su postura por la fuerza del último golpe. */
    public float retenido;

    /** Cuánto aguanta sin un golpe antes de comprobar si se ha quedado fuera de alcance. */
    public static final int ABANDONO = 600;
    private int ultimoDano;

    /** Quien lo ha vuelto a levantar y lo tiene colgado de un hilo, lo que tarda en ponerse en pie y las veces que lo ha hecho. */
    private Titiritero titere;
    private int izando, izadas;
    private static final int ALMAS_LIGERO = 8, IZADAS = 2;
    private static final float VIDA_IZADO = 0.45F;
    /** Ya no hay quien lo levante. */
    private boolean definitivo;

    protected EnemigoAbismo(EntityType<? extends EnemigoAbismo> tipo, Level nivel) { super(tipo, nivel); }

    /** Se llama una sola vez, al crearlo. */
    public void ajustar(Dificultad d) {
        dificultad = d;
        var vida = getAttribute(Attributes.MAX_HEALTH);
        var dano = getAttribute(Attributes.ATTACK_DAMAGE);
        vida.setBaseValue(vida.getBaseValue() * d.vida);
        dano.setBaseValue(dano.getBaseValue() * d.dano);
        setHealth(getMaxHealth());
    }

    public Dificultad dificultad() { return dificultad; }

    protected abstract float aguanteMaximo();
    protected int ticksAturdido() { return TICKS_ATURDIDO; }
    /** No se le ve ni se le puede fijar: está bajo tierra o bajo otra cosa. También lo sabe el cliente. */
    public boolean oculto() { return false; }
    /** Tick en el que golpea el ataque; antes de él se muestra el aviso. */
    public abstract int ticksAviso(Accion ataque);
    protected abstract int ticksAtaque(Accion ataque);
    protected abstract void tickAtaque(Accion ataque, int t);
    /** Ataque que elige a esa distancia cuando le toca el turno, o null para seguir acercándose. */
    public abstract Accion elegirAtaque(double distancia);
    public abstract int almas();
    /** Ticks en los que golpea ese ataque. */
    protected int[] golpes(Accion ataque) { return new int[] {ticksAviso(ataque)}; }
    /** Tick del próximo golpe del ataque en curso, o -1 si ya no queda ninguno. */
    public int proximoGolpe() {
        if (estaAtacando()) for (int g : golpes(accion())) if (g >= tiempo) return g;
        return -1;
    }
    /** Cuándo llega el daño de ese ataque: no es lo mismo que el golpe si lo que hace es lanzar algo. */
    protected int[] llegadas(Accion ataque) { return golpes(ataque); }
    /** Lo que no es un ataque pero hace por su cuenta. */
    protected void tickPropio(Accion a, int t) {}
    /** Si ese ataque deja a su presa sin poder moverse. */
    protected boolean agarra(Accion ataque) { return false; }
    /** Si a esa distancia quiere dejar el corro para atacar. */
    protected boolean seLanza(double distancia) { return true; }
    /** Lo que tarda en desaparecer tras morir. */
    public int ticksMuerte() { return 32; }
    /** A qué distancia deja de acercarse cuando le toca atacar. */
    protected double seDetieneA() { return 2; }

    /** Los pesados no se derriban, ni se lanzan, ni se tambalean con golpes normales. */
    public boolean esPesado() { return false; }
    /** Si los golpes de ese jugador dan en su guardia y no en él. También lo sabe el cliente. */
    public boolean cubierto(Player j) { return false; }
    /** Multiplicador del daño de un golpe. Permite defensas propias de cada enemigo. */
    public float factorDano(Movimiento golpe, Player j) { return 1; }
    /** Daño del remate. Los más fuertes devuelven solo una parte de su vida. */
    public float danoRemate() { return getMaxHealth() * 2; }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Acechar());
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ACCION, (byte) 0);
        datos.define(AGUANTE, 1F);
        datos.define(MARCADO, false);
        datos.define(REFORZADO, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> clave) {
        super.onSyncedDataUpdated(clave);
        if (ACCION.equals(clave) && level().isClientSide) {
            tiempo = 0;
            // el remate continúa el aturdimiento
            if (accion() != Accion.REMATADO || !gesto.isStarted()) gesto.start(tickCount);
        }
    }

    public Accion accion() { return ACCIONES[Math.floorMod(entityData.get(ACCION), ACCIONES.length)]; }
    /** Para las animaciones: rendido y rematado se ven aturdidos. */
    public Accion postura() { return accion() == Accion.RENDIDO ? Accion.ATURDIDO : accion(); }
    public int tiempoAccion() { return tiempo; }
    /** De 0 (a punto de caer) a 1 (entero). */
    public float aguante() { return entityData.get(AGUANTE); }
    public boolean estaAtacando() {
        return switch (accion()) { case ATAQUE, ATAQUE_LARGO, ATAQUE_DOBLE, ATAQUE_IMPARABLE, CARGA -> true; default -> false; };
    }
    public boolean atacaImparable() { return accion() == Accion.ATAQUE_IMPARABLE || accion() == Accion.CARGA || accion() == Accion.AGARRAR; }
    public boolean surgiendo() { return accion() == Accion.SURGIR; }
    /** Un pesado que ya está siendo rematado: el otro hermano aún puede sumarse. */
    public boolean admiteOtroRemate() { return isAlive() && esPesado() && accion() == Accion.REMATADO && tiempo <= Combate.VENTANA_REMATE_DOBLE; }
    public boolean sePuedeRematar() { return isAlive() && accion() == Accion.ATURDIDO; }
    protected boolean indefenso() { return accion() == Accion.ATURDIDO || accion() == Accion.REMATADO || accion() == Accion.RENDIDO; }

    /** Entra en la pelea saliendo de la tierra. */
    public void surgir() {
        iniciar(Accion.SURGIR);
        Efecto.sobre(this, alSurgir(), getBbWidth() / 0.7F);
    }

    /** Lo que levanta al salir: tierra, o agua si es un ahogado. */
    protected Efecto.Clase alSurgir() { return Efecto.Clase.TIERRA; }

    /** Deja de esperar su turno: el tambor de un Atizador, o una culpa que nadie ha compartido. */
    public void azuzar() { if (!indefenso() && !surgiendo()) esperaAtaque = Math.min(esperaAtaque, 6); }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || (surgiendo() || izando > 0 || accion() == Accion.RENDIDO) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) reposo.startIfStopped(tickCount);
        else if ((tickCount + getId()) % 10 == 0) repartirse();
    }

    public void iniciar(Accion accion) {
        // Solo un ataque propio reinicia la espera: si no, golpearlo sin parar lo dejaría indefenso.
        if (accion == Accion.NINGUNA) esperaAtaque = estaAtacando() ? Math.round((14 + random.nextInt(18)) * dificultad.espera) : Math.max(esperaAtaque, 6);
        tiempo = 0;
        entityData.set(ACCION, (byte) accion.ordinal());
        if (accion != Accion.NINGUNA) getNavigation().stop();
    }

    @Override
    protected boolean isImmobile() { return super.isImmobile() || frenado > 0 || accion() != Accion.NINGUNA; }

    @Override
    public void aiStep() {
        super.aiStep();
        Accion a = accion();
        tiempo++;
        if (level().isClientSide || !isAlive()) return;
        if (marca > 0 && --marca == 0) gastarMarca();
        if (refuerzo > 0 && (--refuerzo == 0 || !autorRefuerzo.isAlive())) perderRefuerzo();
        if (quedaFirma > 0 && --quedaFirma == 0) {
            firma = null;
            renglones();
        }
        if (sellado && tickCount % 20 == 5) renglones();
        if (atiende != null && getTarget() != atiende && canAttack(atiende)) setTarget(atiende);
        if (titere != null) colgar();
        if (!isAlive()) return;
        if (frenado > 0) frenado--;
        if (campana > 0 && --campana == 0) getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(FRENO);
        // aturdido por la campana espera más entre ataques, pero los que ya ha empezado conservan su ritmo
        if (esperaAtaque > 0 && (campana == 0 || campana % (esPesado() ? 3 : 2) != 0)) esperaAtaque--;
        if (proyectado > 0) {
            proyectado--;
            comprobarChoque();
        }
        switch (a) {
            case ATAQUE, ATAQUE_LARGO, ATAQUE_DOBLE, ATAQUE_IMPARABLE, CARGA -> {
                if (tiempo <= proximoGolpe() - 3 && getTarget() != null) mirar(getTarget(), 25);
                tickAtaque(a, tiempo);
                if (accion() == a && tiempo >= ticksAtaque(a)) iniciar(Accion.NINGUNA);
            }
            case SURGIR -> { if (tiempo >= TICKS_SURGIR) iniciar(Accion.NINGUNA); }
            case TAMBALEO -> { if (tiempo >= TICKS_TAMBALEO) iniciar(Accion.NINGUNA); }
            case DERRIBADO -> { if (tiempo >= TICKS_DERRIBADO) iniciar(Accion.NINGUNA); }
            case LANZADO -> { if (tiempo > 3 && onGround() || tiempo > 60) iniciar(Accion.DERRIBADO); }
            case ENRAIZADO -> {
                if (tiempo % 5 == 0) raices();
                if (tiempo >= TICKS_ENRAIZADO) iniciar(Accion.NINGUNA);
            }
            case ATURDIDO -> {
                if (tiempo >= ticksAturdido()) {
                    entityData.set(AGUANTE, 1F);
                    iniciar(Accion.NINGUNA);
                }
            }
            default -> tickPropio(a, tiempo);
        }
        if (!indefenso() && aguante() < 1 && tickCount - ultimoGolpe > ESPERA_AGUANTE) {
            entityData.set(AGUANTE, Math.min(1, aguante() + 0.02F));
        }
    }

    protected void mirar(LivingEntity o, float maximo) {
        float giro = (float) (Mth.atan2(o.getZ() - getZ(), o.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(Mth.approachDegrees(getYRot(), giro, maximo));
        yBodyRot = yHeadRot = getYRot();
    }

    /** Empujón hacia delante durante un ataque. */
    protected void avanzar(double fuerza) {
        Vec3 frente = Vec3.directionFromRotation(0, getYRot()).scale(fuerza);
        setDeltaMovement(frente.x, getDeltaMovement().y, frente.z);
    }

    /** Golpea a los jugadores dentro del alcance y el arco. Devuelve si alcanzó a alguno. */
    protected boolean golpear(float alcance, float arco, float multiplicador) {
        boolean acierto = false;
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(alcance + 1),
                j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, alcance, arco))) {
            acierto |= j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplicador);
        }
        return acierto;
    }

    /** Si un hermano tiene a muchos más encima, alguno se va con el otro. */
    private void repartirse() {
        if (atiende != null || accion() != Accion.NINGUNA || !(getTarget() instanceof Player presa)) return;
        List<? extends Player> otras = level().players().stream()
                .filter(j -> j != presa && j.isAlive() && canAttack(j) && j.canBeSeenAsEnemy() && distanceTo(j) < Math.min(20, distanceTo(presa) + 13)).toList();
        if (otras.isEmpty()) return;
        int peso = esPesado() ? 2 : 1;
        for (Player otra : otras) {
            if (encima(presa) - encima(otra) <= peso || !hasLineOfSight(otra)) continue;
            setTarget(otra);
            return;
        }
    }

    private int encima(Player j) {
        return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(24), e -> e.isAlive() && e.getTarget() == j)
                .stream().mapToInt(e -> e.esPesado() ? 2 : 1).sum();
    }

    // --- Reacciones ------------------------------------------------------------------------

    /** @param fuerte los golpes fuertes interrumpen, salvo a los pesados o durante un ataque imparable */
    public void perderAguante(float cantidad, boolean fuerte) {
        ultimoGolpe = tickCount;
        if (fuerte && colgado() && izando == 0 && !level().isClientSide) {
            cortarHilo();
            return;
        }
        if (indefenso() || surgiendo() || izando > 0) return;
        float queda = aguante() - cantidad / aguanteMaximo();
        entityData.set(AGUANTE, Math.max(0, queda));
        if (queda <= 0.001F) {
            iniciar(Accion.ATURDIDO);
            playSound(SoundEvents.SHIELD_BREAK, 1, 0.6F);
        } else if (accion() == Accion.ENRAIZADO || accion() == Accion.LANZADO || accion() == Accion.DERRIBADO || esPesado()) {
            return;
        } else if (fuerte && !atacaImparable() && !reforzado()) {
            iniciar(Accion.TAMBALEO);
        } else if (!estaAtacando()) {
            frenado = 7;
        }
    }

    /** Un golpe que lanza por el aire no aturde a la vez: si no, el enemigo se quedaría clavado en vez de volar. */
    public void perderAguante(Movimiento golpe, float cantidad) {
        boolean vuela = !esPesado() && (golpe.reaccion == Movimiento.Reaccion.LANZAR || golpe.reaccion == Movimiento.Reaccion.BATEAR);
        perderAguante(vuela ? Math.min(cantidad, Math.max(0, aguante() - 0.1F) * aguanteMaximo()) : cantidad, golpe.esFuerte());
    }

    /** Desplaza, derriba o lanza según el golpe. Solo afecta a los enemigos ligeros. */
    public void reaccionar(Movimiento.Reaccion r, Player j) {
        if (r == Movimiento.Reaccion.NINGUNA || esPesado() || indefenso() || surgiendo() || izando > 0 || !isAlive() || accion() == Accion.ENRAIZADO) return;
        Vec3 fuera = position().subtract(j.position()).multiply(1, 0, 1).normalize();
        switch (r) {
            case LATERAL -> {
                // hacia la izquierda del jugador, que es donde termina el barrido
                proyectar(new Vec3(fuera.z, 0, -fuera.x).scale(0.85).add(fuera.scale(0.25)).add(0, 0.18, 0), 9, j);
                iniciar(Accion.TAMBALEO);
            }
            case DERRIBO -> iniciar(Accion.DERRIBADO);
            case LANZAR -> {
                proyectar(fuera.scale(0.55).add(0, 0.62, 0), 24, j);
                iniciar(Accion.LANZADO);
                lanzadoPor = j;
            }
            case BATEAR -> {
                proyectar(fuera.scale(1.35).add(0, 0.34, 0), 20, j);
                if (Mejora.ARROLLAR.la(j)) arrollarDesdeAhora(DANO_ARROLLAR);
                iniciar(Accion.LANZADO);
            }
            default -> {}
        }
    }

    private void proyectar(Vec3 impulso, int ticks, Player j) {
        setDeltaMovement(impulso);
        hasImpulse = true;
        proyectado = ticks;
        proyectadoPor = j;
        lanzadoPor = null;
        bateado = false;
    }

    /** En el aire por obra del otro hermano: un golpe del Badajo lo convierte en proyectil. */
    public boolean sePuedeBatear(Player j) {
        return isAlive() && lanzadoPor != null && lanzadoPor != j
                && (accion() == Accion.LANZADO || accion() == Accion.DERRIBADO && tiempo <= MARGEN_BATEO);
    }

    /** Lo dispara hacia donde mira el jugador. Devuelve al hermano que lo había lanzado. */
    public Player batear(Player j) {
        Player autor = lanzadoPor;
        Vec3 d = Vec3.directionFromRotation(0, j.getYRot());
        proyectar(d.scale(1.9).add(0, 0.24, 0), 22, j);
        arrollarDesdeAhora(DANO_BATEADO);
        iniciar(Accion.LANZADO);
        return autor;
    }

    private void arrollarDesdeAhora(float dano) {
        bateado = true;
        danoBateo = dano;
        arrollados.clear();
    }

    private void arrollar() {
        for (EnemigoAbismo e : level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().expandTowards(getDeltaMovement()).inflate(0.4),
                e -> e != this && e.isAlive() && !arrollados.contains(e.getId()))) {
            arrollados.add(e.getId());
            chocar(e, danoBateo);
            if (e.isAlive() && !e.esPesado() && !e.indefenso()) e.iniciar(Accion.DERRIBADO);
        }
        if (!horizontalCollision) return;
        proyectado = 0;
        bateado = false;
        chocar(this, danoBateo);
    }

    private void comprobarChoque() {
        if (bateado) {
            arrollar();
            return;
        }
        EnemigoAbismo otro = level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(0.25),
                e -> e != this && e.isAlive()).stream().findFirst().orElse(null);
        if (otro == null && !horizontalCollision) return;
        proyectado = 0;
        playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1, 0.5F);
        chocar(this, DANO_CHOQUE);
        if (otro != null) chocar(otro, DANO_CHOQUE);
        setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
    }

    private void chocar(EnemigoAbismo e, float dano) {
        e.invulnerableTime = 0;
        e.hurt(proyectadoPor != null ? damageSources().playerAttack(proyectadoPor) : damageSources().generic(), dano);
        Efecto.sobre(e, Efecto.Clase.CHOQUE, e.getYRot() + 180, dano > DANO_CHOQUE ? 1.4F : 0.8F, 0);
        if (e.isAlive()) e.perderAguante(dano > DANO_CHOQUE ? 22 : 8, true);
    }

    /** La campanada del Badajo lo frena; a los pesados, la mitad. */
    public void frenarConCampana(int ticks) {
        esperaAtaque = Math.max(esperaAtaque, 12);
        frenar(ticks);
    }

    /** Interrumpe un instante a los ligeros. */
    public void aturdirUnMomento() {
        if (isAlive() && !esPesado() && (accion() == Accion.NINGUNA || estaAtacando())) iniciar(Accion.TAMBALEO);
    }

    public void frenar(int ticks) {
        campana = Math.max(campana, ticks);
        getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(
                new AttributeModifier(FRENO, esPesado() ? -0.3 : -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** Marca de las ánimas del Farol: la flecha explosiva la remata. */
    public void marcar(ServerPlayer j) {
        if (!isAlive()) return;
        marca = Mejora.CONTAGIO.la(j) ? TICKS_MARCA_LARGA : TICKS_MARCA;
        marcadoPor = j;
        entityData.set(MARCADO, true);
    }

    public ServerPlayer marcadoPor() { return marcadoPor; }
    public boolean marcado() { return entityData.get(MARCADO); }

    // --- Nombre escrito por un Escribano -----------------------------------------------------

    public boolean reforzado() { return entityData.get(REFORZADO); }

    /** Aguanta el doble, corre más y los golpes fuertes no le cortan los ataques. No pega más fuerte. */
    void reforzar(Escribano autor, int ticks) {
        refuerzo = ticks;
        autorRefuerzo = autor;
        entityData.set(REFORZADO, true);
        getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(new AttributeModifier(PRISA, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        Efecto.sobre(this, Efecto.Clase.NOMBRE, 0, getBbWidth(), ticks);
    }

    void perderRefuerzo() {
        refuerzo = quedaFirma = 0;
        autorRefuerzo = null;
        sellado = false;
        firma = null;
        entityData.set(REFORZADO, false);
        getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(PRISA);
        Efecto.sobre(this, Efecto.Clase.NOMBRE, 0, 0, 0);
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean protegido = reforzado() && !indefenso() && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        Player autor = fuente.getEntity() instanceof Player j ? j : null;
        if (protegido) dano *= DANO_REFORZADO;
        if (velado && !indefenso() && autor != null) {
            dano *= DANO_VELADO;
            playSound(SoundEvents.PHANTOM_FLAP, 0.6F, 1.6F);
        }
        if (atiende != null && autor != null && autor != atiende) dano *= DANO_DESCUIDADO;
        if (!super.hurt(fuente, dano)) return false;
        ultimoDano = tickCount;
        if (sellado && autor != null && isAlive()) firmar(autor);
        return true;
    }

    // --- Reglas de algunas peleas --------------------------------------------------------------

    public void sellar() {
        sellado = true;
        entityData.set(REFORZADO, true);
    }

    /** Se repite mientras dura: un cliente puede no conocerlo todavía. */
    private void renglones() { Efecto.sobre(this, Efecto.Clase.NOMBRE, firma == null ? 1 : 2, getBbWidth(), 50); }

    public boolean sellado() { return sellado; }

    private void firmar(Player j) {
        if (firma != null && firma != j) {
            perderRefuerzo();
            Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1);
            playSound(SoundEvents.GLASS_BREAK, 1, 0.6F);
            playSound(SoundEvents.BELL_BLOCK, 0.8F, 1.5F);
            perderAguante(aguanteMaximo() * 0.35F, true);
            return;
        }
        boolean primera = firma == null;
        firma = j;
        if (primera) {
            renglones();
            playSound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.6F);
        }
        quedaFirma = TICKS_FIRMA;
    }

    // --- Colgado de un Titiritero --------------------------------------------------------------

    public boolean colgado() { return titere != null; }
    boolean deEste(Titiritero t) { return titere == t; }

    /** Los ligeros que caen de un golpe flojo. Los que ya ha levantado dos veces se le deshacen en las manos. */
    boolean seLevanta() { return !esPesado() && !definitivo && !sellado && izadas < IZADAS && almas() <= ALMAS_LIGERO && accion() != Accion.REMATADO; }

    /** En vez de morir, se queda en el suelo mientras los hilos se tensan. */
    void izar(Titiritero t) {
        titere = t;
        izando = TICKS_DERRIBADO;
        izadas++;
        gastarMarca();
        setHealth(getMaxHealth() * VIDA_IZADO);
        entityData.set(AGUANTE, 1F);
        proyectado = 0;
        iniciar(Accion.DERRIBADO);
    }

    private void colgar() {
        if (izando > 0) izando--;
        if (!titere.sostiene()) cortarHilo();
        else if (tickCount % 8 == 0) Efecto.sobre(this, Efecto.Clase.HILO, izando > 0 ? 2 : 0, titere.getId(), 12);
    }

    /** Sin hilo no se tiene en pie. */
    void cortarHilo() {
        Player j = lastHurtByPlayer != null ? lastHurtByPlayer : titere.lastHurtByPlayer != null ? titere.lastHurtByPlayer : level().getNearestPlayer(this, 40);
        Efecto.sobre(this, Efecto.Clase.CHOQUE, getYRot() + 180, 1.2F, 0);
        playSound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.7F);
        titere = null;
        izando = 0;
        definitivo = true;
        if (j instanceof ServerPlayer s) vencer(s);
        else discard();
    }

    /** Lejos de la luz del Farol apenas se le ve, y los golpes lo atraviesan casi del todo. */
    public void velar(boolean si) {
        velado = si;
        setInvisible(si);
    }

    public boolean velado() { return velado; }

    /** Así se dibuja traslúcido en vez de desaparecer. */
    @Override public boolean isInvisibleTo(Player j) { return false; }

    /** Se queda mirando: deja lo que hacía y tarda en volver a la pelea. */
    public void embelesar(int ticks) {
        if (surgiendo() || indefenso()) return;
        if (esPesado()) perderAguante(aguanteMaximo() * 0.25F, false);
        else aturdirUnMomento();
        esperaAtaque = Math.max(esperaAtaque, ticks);
        frenar(ticks);
    }

    /** Lo que arrastra una ráfaga; el viento no puede con los pesados. */
    public void ventear(double x, double z) {
        if (esPesado() || surgiendo() || accion() == Accion.ENRAIZADO || accion() == Accion.AGARRAR || !isAlive()) return;
        setDeltaMovement(getDeltaMovement().add(x, 0, z));
    }

    /** Con null vuelve a elegir presa como siempre. */
    public void atender(ServerPlayer j) { atiende = j; }

    /**
     * Lleva mucho sin que nadie le pegue y no tiene por dónde llegar a ningún hermano: un golpe
     * lo ha dejado donde no se le alcanza, y sin él la pelea no acabaría nunca.
     */
    public boolean perdido(List<ServerPlayer> hermanos) {
        if (tickCount - ultimoDano < ABANDONO || this instanceof Jefe || isNoAi() || surgiendo() || accion() == Accion.RENDIDO
                || isPassenger() || getAttributeBaseValue(Attributes.MOVEMENT_SPEED) <= 0) return false;
        for (ServerPlayer j : hermanos) {
            Path camino = getNavigation().createPath(j, 1);
            if (camino != null && camino.canReach()) return false;
        }
        return true;
    }

    /** Vuelve a salir de la tierra al lado de un hermano. */
    public void recuperar(Vec3 donde) {
        ultimoDano = tickCount;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        fallDistance = 0;
        moveTo(donde.x, donde.y, donde.z, getYRot(), 0);
        surgir();
    }

    /** Se ha caído al vacío: si lo ha tirado un hermano, cuenta como suyo. */
    public void despenarse() {
        definitivo = true;
        if (isAlive() && lastHurtByPlayer instanceof ServerPlayer j && !j.isRemoved()) {
            limite = 0;
            invulnerableTime = 0;
            super.hurt(damageSources().playerAttack(j), getMaxHealth() * 100);
        }
        discard();
    }

    /** Con la mejora del Farol, la marca de un muerto salta al enemigo más cercano. */
    @Override
    public void die(DamageSource fuente) {
        if (!level().isClientSide && Titiritero.recoger(this, fuente)) return;
        if (!level().isClientSide && marcado() && marcadoPor != null && Mejora.CONTAGIO.la(marcadoPor)) {
            ServerPlayer j = gastarMarca();
            level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(SALTO_MARCA), e -> e != this && e.isAlive() && !e.marcado())
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent(e -> {
                        e.marcar(j);
                        Efecto.en((ServerLevel) level(), Efecto.Clase.ANIMAS, e.getBoundingBox().getCenter(), 10);
                    });
        }
        if (level().isClientSide && !muerte.isStarted()) {
            murioTumbado = accion() == Accion.DERRIBADO || accion() == Accion.LANZADO;
            muerte.start(tickCount);
        }
        if (!level().isClientSide && reforzado()) perderRefuerzo();
        super.die(fuente);
        if (!level().isClientSide && dejaCuerpo()) Boca.oler(this);
    }

    /** Si queda algo de él que las Bocas puedan comerse. */
    protected boolean dejaCuerpo() { return true; }

    /** El lodo y el ácido solo frenan a los hermanos. */
    @Override protected float getBlockSpeedFactor() { return 1; }

    /** Cae y se hunde en la tierra, en vez de volcarse y esfumarse. */
    @Override
    protected void tickDeath() {
        if (++deathTime >= ticksMuerte() && !level().isClientSide && !isRemoved()) remove(RemovalReason.KILLED);
    }

    /** Quita la marca y devuelve quién la puso. */
    public ServerPlayer gastarMarca() {
        ServerPlayer j = marcadoPor;
        marca = 0;
        marcadoPor = null;
        entityData.set(MARCADO, false);
        return j;
    }

    public boolean frenadoPorCampana() { return campana > 0; }

    /** Los jugadores caídos dejan de ser una presa. */
    @Override
    public boolean canAttack(LivingEntity o) { return super.canAttack(o) && !(o instanceof Player j && Caidos.caido(j)); }

    /** La Segadora clavada echa raíces y sujeta a los enemigos ligeros. */
    public void enraizar() {
        if (esPesado() || indefenso() || surgiendo() || !isAlive()) return;
        proyectado = 0;
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        iniciar(Accion.ENRAIZADO);
        raices();
    }

    public void soltarRaices() { if (isAlive() && accion() == Accion.ENRAIZADO) iniciar(Accion.TAMBALEO); }

    private void raices() {
        Efecto.sobre(this, Efecto.Clase.RAICES, 1);
    }

    /** Algo le cae encima. */
    public void derribar() { if (!esPesado() && accion() != Accion.ENRAIZADO) arrollado(); }

    /** Un pesado a la carrera se lo lleva por delante. */
    void arrollado() { if (!indefenso() && !surgiendo() && accion() != Accion.DERRIBADO && accion() != Accion.LANZADO) iniciar(Accion.DERRIBADO); }

    // --- Escenas ---------------------------------------------------------------------------

    public void limitar(float vida) { limite = vida; }

    @Override
    public void setHealth(float vida) { super.setHealth(limite > 0 ? Math.max(vida, limite) : vida); }

    public void rendir() {
        gastarMarca();
        iniciar(Accion.RENDIDO);
    }

    /** Vuelve a la pelea con más vida. */
    public void rehacerse(float vida) {
        if (!isAlive()) return;
        heal(vida);
        entityData.set(AGUANTE, 1F);
        iniciar(Accion.NINGUNA);
    }

    /** Muere al acabar la escena, y sus almas son para los dos. */
    public void vencer(ServerPlayer j) {
        limite = 0;
        definitivo = true;
        iniciar(Accion.NINGUNA);
        invulnerableTime = 0;
        hurt(damageSources().playerAttack(j), getMaxHealth() * 100);
    }

    /** Deja lo que estuviera haciendo antes de quedarse quieto. */
    public void calmar() {
        if (estaAtacando() || accion() == Accion.AGARRAR || accion() == Accion.ESCRIBIR) iniciar(Accion.NINGUNA);
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
    }

    public void sufrirParry(Player j) {
        if (accion() == Accion.REMATADO || accion() == Accion.RENDIDO) return;
        iniciar(Accion.TAMBALEO);
        perderAguante(DANO_AGUANTE_PARRY, true);
        knockback(0.4, j.getX() - getX(), j.getZ() - getZ());
    }

    public void iniciarRemate(Player j) {
        iniciar(Accion.REMATADO);
        mirar(j, 180);
    }

    public void soltarRemate() {
        if (isAlive() && accion() == Accion.REMATADO) {
            entityData.set(AGUANTE, 1F);
            iniciar(Accion.NINGUNA);
        }
    }

    /**
     * Rodea a la presa y ataca por turnos: solo unos pocos a la vez contra el mismo jugador, y nunca con dos golpes juntos.
     * Los dos más próximos esperan de cerca y los demás, en un corro más amplio.
     */
    private class Acechar extends Goal {
        private int recalcular, cambioLado, contar;
        private float lado = 0.5F;
        private boolean delante = true;

        Acechar() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() {
            LivingEntity o = getTarget();
            return o != null && o.isAlive() && canAttack(o);
        }

        @Override public void start() { recalcular = 0; setAggressive(true); }
        @Override public void stop() { getNavigation().stop(); setAggressive(false); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity o = getTarget();
            if (o == null || isImmobile()) return;
            getLookControl().setLookAt(o, 30, 30);
            double distancia = distanceTo(o) - getBbWidth() / 2 + 0.35;
            if (--contar <= 0) {
                contar = 10;
                delante = companeros(o).stream().filter(e -> e.distanceToSqr(o) < distanceToSqr(o)).count() < 2;
            }
            boolean turno = esperaAtaque <= 0 && companeros(o).stream().filter(EnemigoAbismo::estaAtacando).count() < dificultad.atacantes
                    && seLanza(distancia);
            double[] corro = corro(delante);
            if (!turno && distancia < corro[1] + 1.9 && hasLineOfSight(o)) {
                rodear(o, distancia, corro);
                return;
            }
            if (distancia < seDetieneA()) getNavigation().stop();
            else if (--recalcular <= 0) {
                recalcular = 6;
                getNavigation().moveTo(o, distancia > 7 || turno ? 1.35 : 1);
            }
            if (!turno || !hasLineOfSight(o)) return;
            Accion a = elegirAtaque(distancia);
            if (a != null && cabe(o, a)) iniciar(a);
        }

        private void rodear(LivingEntity o, double distancia, double[] corro) {
            getNavigation().stop();
            if (--cambioLado <= 0) {
                cambioLado = 25 + random.nextInt(35);
                lado = random.nextBoolean() ? 0.9F : -0.9F;
            }
            lookAt(o, 30, 30);
            getMoveControl().strafe(distancia > corro[1] ? 0.8F : distancia < corro[0] ? -0.9F : 0, lado);
        }

        private List<EnemigoAbismo> companeros(LivingEntity o) {
            return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(16),
                    e -> e != EnemigoAbismo.this && e.isAlive() && e.getTarget() == o);
        }

        /** Ninguno de sus golpes debe llegar pegado al de otro enemigo. */
        private boolean cabe(LivingEntity o, Accion a) {
            boolean rojo = a == Accion.ATAQUE_IMPARABLE || a == Accion.CARGA;
            if (rojo && o instanceof Player j && Rastrero.sujeto(j)) return false;
            for (EnemigoAbismo e : companeros(o)) {
                if (!e.estaAtacando()) continue;
                // un agarre no puede dejar a nadie clavado delante de un golpe que solo se esquiva
                if (rojo && e.agarra(e.accion())
                        || e.atacaImparable() && agarra(a)) return false;
                for (int suyo : e.llegadas(e.accion())) {
                    if (suyo < e.tiempo) continue;
                    for (int mio : llegadas(a)) if (Math.abs(suyo - e.tiempo - mio) < SEPARACION) return false;
                }
            }
            return true;
        }
    }

    /** Distancias mínima y máxima a las que espera su turno. */
    protected double[] corro(boolean delante) { return delante ? CORRO : CORRO_AMPLIO; }

    private static final double[] CORRO = {2.7, 3.6}, CORRO_AMPLIO = {4.6, 5.8};
}
