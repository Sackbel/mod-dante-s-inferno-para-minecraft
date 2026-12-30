package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Efecto;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * ALTO: destripa. El jefe del octavo círculo: una culebra cubierta de caretas. Muerde, barre y da coletazos; qué cara se pone, qué hace con ella, en qué miente y a
 * quién escucha lo lleva {@code circulo/SierpeOctavo}.
 */
public class Sierpe extends Jefe {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Sierpe.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CUBIERTO = SynchedEntityData.defineId(Sierpe.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> CARA = SynchedEntityData.defineId(Sierpe.class, EntityDataSerializers.BYTE);
    /** La entidad de quien le habla, o -1: con él no baja la guardia, pero del otro se olvida. */
    private static final EntityDataAccessor<Integer> OYE = SynchedEntityData.defineId(Sierpe.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FLOJA = SynchedEntityData.defineId(Sierpe.class, EntityDataSerializers.BOOLEAN);
    /** Las caras que tiene, una por cada círculo; la que lleva las de los dos, y ninguna. */
    public static final int CARAS = 7, DOBLE = 7, NINGUNA = 8;
    /** Lo que tarda en ponerse una cara, y lo que escucha antes de morder a quien le habla. */
    public static final int PONE = 26, ESCUCHA = 120;
    /** Lo que le duele tapada. */
    public static final float A_CUBIERTO = 0.25F;
    private static final double ANDA = 0.225;
    private static final int[] DOS = {22, 40};

    private boolean puesta;
    private int gestoCara = NINGUNA, vivido;
    private final Map<UUID, Integer> golpes = new HashMap<>();

    public Sierpe(EntityType<? extends Sierpe> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2400)
                .add(Attributes.MOVEMENT_SPEED, ANDA)
                .add(Attributes.ATTACK_DAMAGE, 8.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, 0);
        datos.define(CUBIERTO, false);
        datos.define(CARA, (byte) NINGUNA);
        datos.define(OYE, -1);
        datos.define(FLOJA, false);
    }

    @Override protected float aguanteMaximo() { return 240; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 3.2; }
    @Override public int almas() { return 210; }
    @Override public int ticksMuerte() { return 80; }
    @Override public boolean isPushable() { return false; }
    /** La cola va muy por detrás. */
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(9, 4, 9); }

    // --- Lo que le duele -----------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    public void cubrir(boolean si) { if (entityData.get(CUBIERTO) != si) entityData.set(CUBIERTO, si); }

    @Override
    public boolean cubierto(Player j) {
        if (abierto() || !entityData.get(CUBIERTO)) return false;
        int oye = entityData.get(OYE);
        return oye < 0 || j == null || j.getId() == oye;
    }

    /** Se le cae lo que llevaba puesto y no sabe quién es. */
    public void descubrir(int ticks) {
        iniciar(Accion.TAMBALEO);
        cara(NINGUNA);
        abrir(ticks);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 2.2F);
        playSound(SoundEvents.SHIELD_BREAK, 2.2F, 0.5F);
        playSound(SoundEvents.WARDEN_HURT, 2, 1.3F);
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        boolean tapa = j != null && cubierto(j) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (tapa) playSound(SoundEvents.SHIELD_BLOCK, 0.5F, 1.5F);
        boolean dio = super.hurt(fuente, tapa ? dano * A_CUBIERTO : dano);
        if (dio && j != null) golpes.put(j.getUUID(), vivido);
        return dio;
    }

    /** Los ticks que hace que ese hermano le pegó por última vez. */
    public int desdeQueLePego(Player j) { return vivido - golpes.getOrDefault(j.getUUID(), -10_000); }
    public void olvidarGolpes() { golpes.clear(); }

    @Override
    public void cambiarDeFase() {
        entityData.set(ABIERTO, 0);
        callar();
        super.cambiarDeFase();
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CONJURAR && accion() != Accion.DISPUTAR; }

    // --- Las caras ---------------------------------------------------------------------------------------------

    public int cara() { return entityData.get(CARA); }
    public void cara(int cual) { if (cara() != cual) entityData.set(CARA, (byte) cual); }

    /** Se le mueve la que lleva: está a punto de caérsele. */
    public boolean floja() { return entityData.get(FLOJA); }
    public void aflojar(boolean si) { if (floja() != si) entityData.set(FLOJA, si); }

    /** Se tapa con el cuerpo y saca otra. */
    public boolean ponerse(int cual) {
        if (accion() != Accion.NINGUNA) return false;
        puesta = false;
        gestoCara = cual;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2, 0.5F);
        playSound(SoundEvents.WITCH_CELEBRATE, 1.6F, 0.5F);
        return true;
    }

    /** Si acaba de ponerse una, una sola vez. */
    public boolean gastarPuesta() {
        boolean si = puesta;
        puesta = false;
        return si;
    }

    /** Mientras hace lo que pide su cara, no se mueve de donde está. */
    public void plantarse(boolean si) {
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(si ? 0 : ANDA);
        if (si) getNavigation().stop();
    }

    // --- A quién escucha ----------------------------------------------------------------------------------------

    public boolean escuchando() { return accion() == Accion.DISPUTAR; }

    /** Se vuelve hacia él y no atiende a nada más. */
    public void escuchar(ServerPlayer j) {
        entityData.set(OYE, j.getId());
        atender(j);
        setTarget(j);
        iniciar(Accion.DISPUTAR);
        playSound(SoundEvents.WARDEN_LISTENING, 2, 0.7F);
    }

    /** Ya no le habla nadie. */
    public void callar() {
        if (entityData.get(OYE) < 0) return;
        entityData.set(OYE, -1);
        atender(null);
        if (escuchando()) iniciar(Accion.NINGUNA);
    }

    @Override public void perderAguante(float cantidad, boolean fuerte) { if (!escuchando()) super.perderAguante(cantidad, fuerte); }

    // --- Ataques ----------------------------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        vivido++;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (isNoAi()) return;
        if (a == Accion.CONJURAR && t == PONE / 2) cara(gestoCara);
        if (a == Accion.CONJURAR && t >= PONE) {
            puesta = true;
            playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.6F, 0.7F);
            iniciar(Accion.NINGUNA);
        }
        if (a != Accion.DISPUTAR) return;
        if (getTarget() != null) mirar(getTarget(), 12);
        // se cansa de oírlo, y le tira un bocado con su aviso
        if (t >= ESCUCHA) iniciar(Accion.ATAQUE);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a == Accion.NINGUNA && fase() > 2) esperaAtaque = Math.round(esperaAtaque * 0.75F);
    }

    /** Hasta que no acabe lo que pide su cara, ni muerde ni barre. */
    public void contenerse(int ticks) { esperaAtaque = Math.max(esperaAtaque, ticks); }

    @Override public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOS[0]; default -> 36; }; }
    @Override protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; default -> 64; }; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 5.2) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // el bocado: se echa atrás y se tira de cabeza
            case ATAQUE -> {
                if (t == 4) playSound(SoundEvents.CAT_HISS, 2, 0.5F);
                if (t == ticksAviso(a) - 2) avanzar(0.45);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1.8F, 0.6F);
                golpear(6, 60, 1.15F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, t == DOS[0] ? 0.5F : 0.4F);
                golpear(5.6F, 150, 0.75F);
                avanzar(0.25);
            }
            // el coletazo, todo alrededor
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.WARDEN_ROAR, 1, 1.5F);
                if (t != ticksAviso(a)) return;
                pisar(7, 1.35F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 2.4F);
            }
            default -> { }
        }
    }

    /** No muere: se queda en nada, y por dentro no había nadie. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        discard();
    }

    @Override protected void doPush(Entity e) { if (!(e instanceof Player)) super.doPush(e); }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.TIERRA; }
    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CAT_HISS; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WARDEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
