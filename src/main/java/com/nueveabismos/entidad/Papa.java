package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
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
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. El jefe del sexto círculo: ceniza con tiara. Predica, se deshace en humo y juzga; qué prohíbe, quién le da cuerpo y a quién absuelve lo lleva
 * {@code circulo/PapaSexto}.
 */
public class Papa extends Jefe {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Papa.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CUBIERTO = SynchedEntityData.defineId(Papa.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SIN_TIARA = SynchedEntityData.defineId(Papa.class, EntityDataSerializers.BOOLEAN);
    /** La entidad del hermano al que ha absuelto, o -1. */
    private static final EntityDataAccessor<Integer> ABSUELTO = SynchedEntityData.defineId(Papa.class, EntityDataSerializers.INT);
    /** Lo que tarda en dictar, y en deshacerse. */
    public static final int PREDICA = 34, DESHACE = 14;
    /** Lo que le duele cubierto; lo que le duele al maldito, solo y con su hermano al lado, y hasta dónde vale estar al lado. */
    public static final float A_CUBIERTO = 0.3F, MALDITO = 2, AMPARADO = 0.5F;
    public static final double AMPARA = 3.4;
    /** Ni maldito cae de un golpe quien está entero. */
    private static final float TOPE = 15;
    private static final double ANDA = 0.215;
    private static final int[] DOBLE = {20, 38}, NINGUNO = {};

    private boolean dictado, brasas;
    private UUID absuelto, maldito;

    public Papa(EntityType<? extends Papa> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 2200)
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
        datos.define(SIN_TIARA, false);
        datos.define(ABSUELTO, -1);
    }

    @Override protected float aguanteMaximo() { return 230; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 3; }
    @Override public int almas() { return 170; }
    @Override public int ticksMuerte() { return 80; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.INCENDIO; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(3, 4, 3); }

    public boolean sinTiara() { return entityData.get(SIN_TIARA); }
    public void sinTiara(boolean si) { entityData.set(SIN_TIARA, si); }

    // --- Lo que le duele --------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    public void cubrir(boolean si) { if (entityData.get(CUBIERTO) != si) entityData.set(CUBIERTO, si); }
    /** Lo que ha prohibido lo guarda a él, y al que absuelve ya no le debe nada. */
    @Override public boolean cubierto(Player j) { return !abierto() && (entityData.get(CUBIERTO) || j != null && j.getId() == entityData.get(ABSUELTO)); }

    /** Se queda un rato sin poder defenderse. */
    public void descubrir(int ticks) {
        iniciar(Accion.TAMBALEO);
        abrir(ticks);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 2);
        playSound(SoundEvents.EVOKER_HURT, 2.4F, 0.4F);
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean tapa = fuente.getEntity() instanceof Player j && cubierto(j) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (tapa) playSound(SoundEvents.FIRE_EXTINGUISH, 0.5F, 1.6F);
        return super.hurt(fuente, tapa ? dano * A_CUBIERTO : dano);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) { return super.isInvulnerableTo(fuente) || deshecho() && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    @Override public boolean libre() { return super.libre() && accion() != Accion.ESCRIBIR && accion() != Accion.CONJURAR; }

    @Override
    public void cambiarDeFase() {
        entityData.set(ABIERTO, 0);
        super.cambiarDeFase();
    }

    // --- El sermón -----------------------------------------------------------------------------------------

    public boolean predicar() {
        if (accion() != Accion.NINGUNA) return false;
        dictado = false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2, 0.5F);
        return true;
    }

    /** Si acaba de prohibir algo, una sola vez. */
    public boolean gastarDictado() {
        boolean si = dictado;
        dictado = false;
        return si;
    }

    /** Mientras vale lo que ha prohibido, no se mueve de donde lo ha dicho. */
    public void plantarse(boolean si) {
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(si ? 0 : ANDA);
        if (si) getNavigation().stop();
    }

    // --- El humo ---------------------------------------------------------------------------------------------

    public void deshacer() {
        iniciar(Accion.ESCRIBIR);
        entityData.set(ABIERTO, 0);
        Efecto.sobre(this, Efecto.Clase.INCENDIO, 1.6F);
        playSound(SoundEvents.FIRE_EXTINGUISH, 2.4F, 0.4F);
    }

    public boolean deshecho() { return accion() == Accion.ESCRIBIR; }
    @Override public boolean oculto() { return deshecho() && tiempoAccion() >= DESHACE; }
    @Override public boolean isPickable() { return super.isPickable() && !deshecho(); }
    @Override protected void doPush(Entity e) { if (!deshecho()) super.doPush(e); }
    @Override public boolean isPushable() { return false; }

    /** Vuelve a tener cuerpo ahí, y al principio no sabe usarlo. */
    public void cuajar(Vec3 p, int torpe) {
        setPos(p);
        surgir();
        abrir(TICKS_SURGIR + torpe);
        playSound(SoundEvents.FIRECHARGE_USE, 2, 0.4F);
    }

    // --- El juicio ----------------------------------------------------------------------------------------------

    /** A uno no le hace nada, ni él a él; al otro, el doble. Con null, a ninguno. */
    public void juzgar(ServerPlayer absuelve, ServerPlayer maldice) {
        absuelto = absuelve == null ? null : absuelve.getUUID();
        maldito = maldice == null ? null : maldice.getUUID();
        entityData.set(ABSUELTO, absuelve == null ? -1 : absuelve.getId());
        atender(maldice);
    }

    /** Por cuánto le duele a ese lo que haga él. */
    public float pena(Player j) {
        if (j.getUUID().equals(absuelto)) return 0;
        if (!j.getUUID().equals(maldito)) return 1;
        Player otro = level().getPlayerByUUID(absuelto);
        return otro != null && otro.distanceTo(j) < AMPARA ? AMPARADO : MALDITO;
    }

    /** Un golpe suyo, venga de donde venga. */
    public boolean castigar(Player j, float dano) {
        float p = pena(j);
        if (p == 0) {
            j.level().playSound(null, j.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, getSoundSource(), 1.2F, 0.6F);
            return false;
        }
        return j.hurt(damageSources().mobAttack(this), p > 1 ? Math.min(dano * p, Math.max(TOPE, dano)) : dano * p);
    }

    @Override
    protected boolean golpear(float alcance, float arco, float multiplicador) {
        boolean acierto = false;
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(alcance + 1), j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, alcance, arco)))
            acierto |= castigar(j, (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * multiplicador);
        return acierto;
    }

    // --- Ataques ----------------------------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR || t < PREDICA) return;
        dictado = true;
        playSound(SoundEvents.BELL_BLOCK, 2, 0.4F);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.6F);
        iniciar(Accion.NINGUNA);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        if (a == Accion.NINGUNA && fase() > 2) esperaAtaque = Math.round(esperaAtaque * 0.75F);
    }

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 22; default -> 38; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; case ATAQUE_LARGO -> 46; default -> 66; }; }

    /** Las brasas avisan donde van a caer: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 6 && distancia < 22) return Accion.ATAQUE_LARGO;
        if (distancia > 4.8) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 3 ? Accion.ATAQUE_LARGO : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // la contera del báculo, de punta
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.4);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.5F);
                golpear(5.8F, 60, 1.1F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, t == DOBLE[0] ? 0.5F : 0.4F);
                golpear(5.4F, 140, 0.75F);
                avanzar(0.25);
            }
            // agacha la cabeza, y la chimenea escupe
            case ATAQUE_LARGO -> {
                if (t != ticksAviso(a)) return;
                brasas = true;
                playSound(SoundEvents.FIRECHARGE_USE, 2, 0.5F);
                Efecto.sobre(this, Efecto.Clase.FUEGO, 2);
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 2, 0.4F);
                if (t != ticksAviso(a)) return;
                pisar(6.6F, 1.4F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 2.2F);
                Efecto.sobre(this, Efecto.Clase.FUEGO, 2);
            }
            default -> { }
        }
    }

    /** Si la chimenea acaba de escupir. */
    public boolean gastarBrasas() {
        boolean si = brasas;
        brasas = false;
        return si;
    }

    /** No muere: se queda sin nada que lo tenga en pie. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        discard();
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WITHER_SPAWN; }
    @Override protected SoundEvent getAmbientSound() { return deshecho() ? SoundEvents.FIRE_AMBIENT : SoundEvents.EVOKER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.EVOKER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.EVOKER_DEATH; }
    @Override public float getVoicePitch() { return 0.45F; }
}
