package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Dificultad;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Base de los enemigos del mod: ataques anunciados, aguante, aturdimiento, remate y reacciones a los golpes. */
public abstract class EnemigoAbismo extends Monster {
    /** Solo ATAQUE_IMPARABLE se anuncia en rojo, y solo deben usarlo enemigos pesados, élites y jefes. */
    public enum Accion { NINGUNA, ATAQUE, ATAQUE_LARGO, ATAQUE_IMPARABLE, TAMBALEO, ATURDIDO, REMATADO, DERRIBADO, LANZADO, ENRAIZADO }

    private static final Accion[] ACCIONES = Accion.values();
    private static final EntityDataAccessor<Byte> ACCION =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Float> AGUANTE =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> MARCADO =
            SynchedEntityData.defineId(EnemigoAbismo.class, EntityDataSerializers.BOOLEAN);
    public static final int TICKS_MARCA = 120, TICKS_MARCA_LARGA = 200;
    private static final double SALTO_MARCA = 7;
    /** Ticks en el suelo en los que aún se puede batear a quien ha lanzado el otro hermano. */
    private static final int MARGEN_BATEO = 8;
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
    private Dificultad dificultad = Dificultad.DESCENSO;
    /** Ticks que le quedan bajo el efecto de la campanada. */
    private int campana;
    private static final ResourceLocation FRENO = NueveAbismos.id("campanada");
    /** Solo cliente: sacudida visual de cada golpe recibido. */
    public final AnimationState sacudida = new AnimationState();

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
    /** Tick en el que golpea el ataque; antes de él se muestra el aviso. */
    public abstract int ticksAviso(Accion ataque);
    protected abstract int ticksAtaque(Accion ataque);
    protected abstract void tickAtaque(Accion ataque, int t);
    /** Ataque que elige a esa distancia cuando le toca el turno, o null para seguir acercándose. */
    public abstract Accion elegirAtaque(double distancia);
    public abstract int almas();
    /** El cliente la usa para arrancar la animación correspondiente. */
    protected void alCambiarAccion(Accion accion) {}

    /** Los pesados no se derriban, ni se lanzan, ni se tambalean con golpes normales. */
    public boolean esPesado() { return false; }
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
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> clave) {
        super.onSyncedDataUpdated(clave);
        if (ACCION.equals(clave) && level().isClientSide) {
            tiempo = 0;
            alCambiarAccion(accion());
        }
    }

    public Accion accion() { return ACCIONES[Math.floorMod(entityData.get(ACCION), ACCIONES.length)]; }
    public int tiempoAccion() { return tiempo; }
    /** De 0 (a punto de caer) a 1 (entero). */
    public float aguante() { return entityData.get(AGUANTE); }
    public boolean estaAtacando() {
        return accion() == Accion.ATAQUE || accion() == Accion.ATAQUE_LARGO || accion() == Accion.ATAQUE_IMPARABLE;
    }
    public boolean atacaImparable() { return accion() == Accion.ATAQUE_IMPARABLE; }
    /** Un pesado que ya está siendo rematado: el otro hermano aún puede sumarse. */
    public boolean admiteOtroRemate() { return isAlive() && esPesado() && accion() == Accion.REMATADO && tiempo <= Combate.VENTANA_REMATE_DOBLE; }
    public boolean sePuedeRematar() { return isAlive() && accion() == Accion.ATURDIDO; }
    private boolean indefenso() { return accion() == Accion.ATURDIDO || accion() == Accion.REMATADO; }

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
        if (level().isClientSide && marcado() && tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.7), getRandomY(), getRandomZ(0.7), 0, 0.03, 0);
        }
        if (level().isClientSide || !isAlive()) return;
        if (marca > 0 && --marca == 0) gastarMarca();
        if (frenado > 0) frenado--;
        if (campana > 0 && --campana == 0) getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(FRENO);
        // aturdido por la campana espera más entre ataques, pero los que ya ha empezado conservan su ritmo
        if (esperaAtaque > 0 && (campana == 0 || campana % (esPesado() ? 3 : 2) != 0)) esperaAtaque--;
        if (proyectado > 0) {
            proyectado--;
            comprobarChoque();
        }
        switch (a) {
            case ATAQUE, ATAQUE_LARGO, ATAQUE_IMPARABLE -> {
                if (tiempo <= ticksAviso(a) - 3 && getTarget() != null) mirar(getTarget(), 25);
                tickAtaque(a, tiempo);
                if (accion() == a && tiempo >= ticksAtaque(a)) iniciar(Accion.NINGUNA);
            }
            case TAMBALEO -> { if (tiempo >= TICKS_TAMBALEO) iniciar(Accion.NINGUNA); }
            case DERRIBADO -> { if (tiempo >= TICKS_DERRIBADO) iniciar(Accion.NINGUNA); }
            case LANZADO -> { if (tiempo > 3 && onGround() || tiempo > 60) iniciar(Accion.DERRIBADO); }
            case ENRAIZADO -> {
                if (tiempo % 5 == 0) raices();
                if (tiempo >= TICKS_ENRAIZADO) iniciar(Accion.NINGUNA);
            }
            case ATURDIDO -> {
                if (tiempo >= TICKS_ATURDIDO) {
                    entityData.set(AGUANTE, 1F);
                    iniciar(Accion.NINGUNA);
                }
            }
            default -> {}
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

    /** Golpea a los jugadores dentro del alcance y el arco. Devuelve si alcanzó a alguno. */
    protected boolean golpear(float alcance, float arco, float multiplicador) {
        boolean acierto = false;
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(alcance + 1),
                j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, alcance, arco))) {
            acierto |= j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplicador);
        }
        return acierto;
    }

    // --- Reacciones ------------------------------------------------------------------------

    /** @param fuerte los golpes fuertes interrumpen, salvo a los pesados o durante un ataque imparable */
    public void perderAguante(float cantidad, boolean fuerte) {
        ultimoGolpe = tickCount;
        if (indefenso()) return;
        float queda = aguante() - cantidad / aguanteMaximo();
        entityData.set(AGUANTE, Math.max(0, queda));
        if (queda <= 0.001F) {
            iniciar(Accion.ATURDIDO);
            playSound(SoundEvents.SHIELD_BREAK, 1, 0.6F);
        } else if (accion() == Accion.ENRAIZADO || accion() == Accion.LANZADO || accion() == Accion.DERRIBADO || esPesado()) {
            return;
        } else if (fuerte && !atacaImparable()) {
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
        if (r == Movimiento.Reaccion.NINGUNA || esPesado() || indefenso() || !isAlive() || accion() == Accion.ENRAIZADO) return;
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

    public boolean marcado() { return entityData.get(MARCADO); }

    /** Con la mejora del Farol, la marca de un muerto salta al enemigo más cercano. */
    @Override
    public void die(DamageSource fuente) {
        if (!level().isClientSide && marcado() && marcadoPor != null && Mejora.CONTAGIO.la(marcadoPor)) {
            ServerPlayer j = gastarMarca();
            level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(SALTO_MARCA), e -> e != this && e.isAlive() && !e.marcado())
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent(e -> {
                        e.marcar(j);
                        ((ServerLevel) level()).sendParticles(ParticleTypes.SOUL, e.getX(), e.getY(0.6), e.getZ(), 14, 0.3, 0.5, 0.3, 0.05);
                    });
        }
        super.die(fuente);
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
        if (esPesado() || indefenso() || !isAlive()) return;
        proyectado = 0;
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        iniciar(Accion.ENRAIZADO);
        raices();
    }

    public void soltarRaices() { if (isAlive() && accion() == Accion.ENRAIZADO) iniciar(Accion.TAMBALEO); }

    private void raices() {
        if (level() instanceof ServerLevel n) {
            n.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()),
                    getX(), getY() + 0.3, getZ(), 10, 0.35, 0.3, 0.35, 0.02);
        }
    }

    public void sufrirParry(Player j) {
        if (accion() == Accion.REMATADO) return;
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

    /** Rodea a la presa y ataca por turnos: solo dos enemigos a la vez contra el mismo jugador. */
    private class Acechar extends Goal {
        private int recalcular, cambioLado;
        private float lado = 0.5F;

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
            boolean turno = esperaAtaque <= 0 && atacantesDe(o) < dificultad.atacantes;
            if (!turno && distancia < 5.5 && hasLineOfSight(o)) {
                rodear(o, distancia);
                return;
            }
            if (distancia < 2) getNavigation().stop();
            else if (--recalcular <= 0) {
                recalcular = 6;
                getNavigation().moveTo(o, distancia > 7 || turno ? 1.35 : 1);
            }
            if (!turno || !hasLineOfSight(o)) return;
            Accion a = elegirAtaque(distancia);
            if (a != null) iniciar(a);
        }

        private void rodear(LivingEntity o, double distancia) {
            getNavigation().stop();
            if (--cambioLado <= 0) {
                cambioLado = 25 + random.nextInt(35);
                lado = random.nextBoolean() ? 0.9F : -0.9F;
            }
            lookAt(o, 30, 30);
            getMoveControl().strafe(distancia > 3.6 ? 0.8F : distancia < 2.7 ? -0.9F : 0, lado);
        }

        private int atacantesDe(LivingEntity o) {
            return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(10),
                    e -> e != EnemigoAbismo.this && e.estaAtacando() && e.getTarget() == o).size();
        }
    }
}
