package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Élite: pone precio a un hermano. Mientras lo tiene, los golpes que recibe duelen más y enriquecen a los Acuñados, y los suyos apenas rozan al Tasador:
 * es el otro quien tiene que tumbarlo. Un golpe fuerte le corta la tasación.
 */
public class Tasador extends EnemigoAbismo {
    public static final int TICKS_TASAR = 46, DURA = 400;
    public static final float RECARGO = 1.4F;
    private static final int MARTILLAZO = 20, ADJUDICADO = 32, ESPERA = 200, ESPERA_CORTADO = 120;
    private static final int[] DOS = {16, 30};
    private static final double LEJOS = 15;
    private static final float DEL_TASADO = 0.2F;
    /** Quién le ha puesto precio a cada uno. Solo en el servidor. */
    private static final Map<UUID, Tasador> TASADOS = new HashMap<>();
    /** La entidad del hermano al que tiene puesto precio, o -1. */
    private static final EntityDataAccessor<Integer> TASADO = SynchedEntityData.defineId(Tasador.class, EntityDataSerializers.INT);

    private ServerPlayer mira, tasado;
    private int proxima = 60, queda;

    public Tasador(EntityType<? extends Tasador> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 78)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(TASADO, -1);
    }

    /** Si ese hermano tiene precio ahora mismo. */
    public static boolean tasado(Player j) {
        Tasador t = TASADOS.get(j.getUUID());
        return t != null && t.isAlive() && !t.isRemoved();
    }
    public boolean tasando() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return 44; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? MARTILLAZO : a == Accion.ATAQUE_DOBLE ? DOS[0] : ADJUDICADO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 38 : a == Accion.ATAQUE_DOBLE ? 48 : 58; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.8) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    /** A punto de tasar, se aparta para que lo dejen mirar. */
    @Override protected double[] corro(boolean delante) { return proxima < 30 && tasado == null ? APARTE : super.corro(delante); }
    private static final double[] APARTE = {5.5, 7.8};

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 5) playSound(SoundEvents.VILLAGER_NO, 1, a == Accion.ATAQUE_IMPARABLE ? 0.5F : 0.7F);
        for (int g : golpes(a)) {
            if (t == g - 2 && a != Accion.ATAQUE_IMPARABLE) avanzar(0.3);
            if (t != g) continue;
            playSound(SoundEvents.WOOD_BREAK, 1.4F, 0.6F);
            if (a == Accion.ATAQUE_IMPARABLE) {
                playSound(SoundEvents.ANVIL_LAND, 0.7F, 0.6F);
                golpear(3.4F, 360, 1.5F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.MAZAZO, position(), 0, 3.4F, 360);
            } else golpear(2.7F, 110, a == Accion.ATAQUE ? 1.2F : 0.8F);
        }
    }

    // --- El precio -----------------------------------------------------------------------------

    private static boolean sirve(ServerPlayer j) { return j != null && j.isAlive() && !j.isRemoved() && !j.isSpectator() && !Caidos.caido(j); }

    /** Sin un hermano en pie que lo golpee, no se cobra ventaja: nadie se queda sin poder herirlo. */
    private boolean hayOtro(Player j) { return level().players().stream().anyMatch(o -> o != j && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 40 * 40); }

    private void empezar() {
        if (!(getTarget() instanceof ServerPlayer j) || !sirve(j) || tasado(j) || !hayOtro(j) || distanceTo(j) > LEJOS || !hasLineOfSight(j)) return;
        mira = j;
        iniciar(Accion.CONJURAR);
        Efecto.sobre(j, Efecto.Clase.PRECIO, 1, 0, TICKS_TASAR);
        playSound(SoundEvents.SPYGLASS_USE, 2, 0.7F);
        playSound(SoundEvents.VILLAGER_TRADE, 1, 0.6F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (!sirve(mira)) {
            iniciar(Accion.NINGUNA);
            return;
        }
        mirar(mira, 15);
        if (t % 9 == 0) playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.7F + t * 0.015F);
        if (t < TICKS_TASAR) return;
        ServerPlayer j = mira;
        iniciar(Accion.NINGUNA);
        tasar(j);
    }

    public void tasar(ServerPlayer j) {
        destasar();
        if (tasado(j)) return;
        tasado = j;
        queda = DURA;
        TASADOS.put(j.getUUID(), this);
        entityData.set(TASADO, j.getId());
        playSound(SoundEvents.ANVIL_PLACE, 1, 1.2F);
        playSound(SoundEvents.VILLAGER_YES, 1.2F, 0.6F);
        avisar();
    }

    /** Se repite mientras dura: un cliente puede haber entrado después. */
    private void avisar() {
        Efecto.sobre(tasado, Efecto.Clase.PRECIO, 2, 0, 45);
        if (queda < DURA - 100) return;
        for (Player o : level().players()) if (o.distanceToSqr(this) < 40 * 40) o.displayClientMessage(Component.translatable("pista.nueveabismos.regla.precio" + (o == tasado ? "" : ".otro")), true);
    }

    public void destasar() {
        if (tasado == null) return;
        ServerPlayer j = tasado;
        TASADOS.remove(j.getUUID(), this);
        tasado = null;
        entityData.set(TASADO, -1);
        proxima = Math.round(ESPERA * dificultad().espera);
        Efecto.sobre(j, Efecto.Clase.PRECIO, 0, 0, 0);
        playSound(SoundEvents.CHAIN_BREAK, 1.4F, 1.4F);
    }

    @Override
    public void iniciar(Accion a) {
        boolean tasaba = tasando();
        super.iniciar(a);
        if (tasaba && a != Accion.CONJURAR) {
            if (mira != null && a != Accion.NINGUNA) {
                Efecto.sobre(mira, Efecto.Clase.PRECIO, 0, 0, 0);
                playSound(SoundEvents.GLASS_BREAK, 1, 1.3F);
            }
            mira = null;
            proxima = ESPERA_CORTADO;
        }
        if (a == Accion.ATURDIDO || a == Accion.REMATADO || a == Accion.RENDIDO) destasar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (tasado != null) {
            if (!sirve(tasado) || --queda <= 0 || distanceToSqr(tasado) > 45 * 45) destasar();
            else if (queda % 30 == 0) avisar();
            return;
        }
        if (proxima > 0) proxima--;
        else if (accion() == Accion.NINGUNA && onGround() && tickCount % 5 == 0) empezar();
    }

    /** Vale en los dos lados: así se ve que ahí no entra. */
    @Override public boolean cubierto(Player j) { return entityData.get(TASADO) == j.getId() && !indefenso() && hayOtro(j); }
    @Override public float factorDano(Movimiento golpe, Player j) { return cubierto(j) ? DEL_TASADO : 1; }

    /** El que tiene precio paga a quien le pega. */
    public static void cobrar(ServerPlayer j, LivingEntity autor) {
        if (autor instanceof Acunado a && tasado(j)) a.enriquecer(1);
    }

    @Override
    public void die(DamageSource fuente) {
        destasar();
        super.die(fuente);
    }

    @Override
    public void remove(RemovalReason motivo) {
        destasar();
        super.remove(motivo);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
