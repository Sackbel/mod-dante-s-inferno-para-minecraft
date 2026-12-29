package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. La Marea de Manos. No anda: se hunde y vuelve a salir. Por cada mano que le cortan hay otra que agarra, así que apenas la hieren hasta que
 * queda varada; cómo, lo lleva {@code circulo/JefesQuinto}: aguantando juntos su ola, o ganándole el pulso entre los dos.
 */
public class Manojo extends Jefe {
    private static final EntityDataAccessor<Boolean> HUNDIDO = SynchedEntityData.defineId(Manojo.class, EntityDataSerializers.BOOLEAN);
    public static final float ENTERA = 0.28F;
    public static final int HUNDE = 26, TIENDE = 24;
    /** De su centro a cada palma tendida. */
    public static final double PALMA = 4.4;
    private static final int[] DOBLE = {20, 38}, BROTES = {20, 34, 48}, NINGUNO = {};

    private boolean brote, pulso;
    private float rumbo;

    public Manojo(EntityType<? extends Manojo> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 7.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(HUNDIDO, false);
    }

    @Override protected float aguanteMaximo() { return 170; }
    @Override protected int ticksAturdido() { return 150; }
    @Override public int ticksMuerte() { return 80; }
    @Override public boolean isPushable() { return false; }
    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.SALPICADURA; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(5, 1, 5); }

    // --- Bajo el barro ----------------------------------------------------------------------------------

    @Override public boolean oculto() { return entityData.get(HUNDIDO); }
    @Override public boolean libre() { return super.libre() && accion() != Accion.ESCRIBIR; }
    @Override public boolean isPickable() { return super.isPickable() && !oculto(); }
    @Override protected void doPush(Entity e) { if (!oculto()) super.doPush(e); }

    public boolean hundirse() {
        if (!libre() || accion() == Accion.CONJURAR || estaAtacando()) return false;
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.DROWNED_DEATH_WATER, 2.4F, 0.4F);
        return true;
    }

    /** Vuelve a salir ahí. */
    public void salir(Vec3 p) {
        teleportTo(p.x, p.y, p.z);
        surgir();
        playSound(SoundEvents.DROWNED_HURT_WATER, 2.4F, 0.4F);
    }

    /** Se ha quedado en seco, con lo de dentro a la vista. */
    public void varar() {
        if (accion() == Accion.REMATADO || accion() == Accion.RENDIDO || accion() == Accion.ATURDIDO) return;
        iniciar(Accion.NINGUNA);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1.8F);
        perderAguante(aguanteMaximo() * 2, true);
    }

    @Override
    public void iniciar(Accion a) {
        if (a != Accion.ESCRIBIR && entityData.get(HUNDIDO)) entityData.set(HUNDIDO, false);
        super.iniciar(a);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || accion() == Accion.ESCRIBIR && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override public boolean cubierto(Player j) { return !indefenso(); }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean entera = !indefenso() && fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        if (entera) playSound(SoundEvents.SLIME_ATTACK, 0.8F, 0.6F);
        return super.hurt(fuente, entera ? dano * ENTERA : dano);
    }

    // --- El pulso -----------------------------------------------------------------------------------------

    /** Tiende una mano a cada lado, mirando hacia ese giro. Las palmas quedan donde dice {@link #palma}. */
    public boolean tender(float giro) {
        if (accion() != Accion.NINGUNA) return false;
        rumbo = giro;
        pulso = false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.WARDEN_EMERGE, 1.4F, 0.7F);
        return true;
    }

    /** 1, la de su izquierda; -1, la de su derecha. */
    public Vec3 palma(int lado) { return position().add(Vec3.directionFromRotation(0, rumbo - 90 * lado).scale(PALMA)); }

    public boolean gastarPulso() {
        boolean si = pulso;
        pulso = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.ESCRIBIR) {
            if (t % 6 == 0 && t < HUNDE) Efecto.sobre(this, Efecto.Clase.SALPICADURA, 1.6F);
            if (t == HUNDE) entityData.set(HUNDIDO, true);
        } else if (a == Accion.CONJURAR) {
            setYRot(rumbo);
            yBodyRot = yHeadRot = rumbo;
            if (t == TIENDE) {
                pulso = true;
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.6F);
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // no anda, así que nadie lo giraría
        if (!level().isClientSide && isAlive() && !isNoAi() && accion() == Accion.NINGUNA && getTarget() != null) mirar(getTarget(), 4);
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    /** Con las manos ya buscando por el suelo, no se vuelve. */
    @Override protected void mirar(LivingEntity o, float maximo) { super.mirar(o, accion() == Accion.ATAQUE_LARGO ? Math.min(maximo, 5) : maximo); }

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> BROTES[0]; default -> 36; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 46; case ATAQUE_DOBLE -> 60; case ATAQUE_LARGO -> 70; default -> 64; }; }

    /** Lo que sale del suelo avisa donde va a salir: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 5.4) return Accion.ATAQUE_LARGO;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : d < 8 ? Accion.ATAQUE : Accion.ATAQUE_LARGO;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // un manotazo de lado a lado
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
                golpear(5.6F, 170, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, t == DOBLE[0] ? 0.6F : 0.45F);
                golpear(5.6F, 130, 0.72F);
            }
            case ATAQUE_LARGO -> {
                for (int g : BROTES) if (t == g) {
                    brote = true;
                    playSound(SoundEvents.DROWNED_AMBIENT_WATER, 1.6F, 0.5F);
                }
            }
            // las dos palmas contra el suelo
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.WARDEN_ANGRY, 1.4F, 0.6F);
                if (t != ticksAviso(a)) return;
                pisar(6.4F, 1.45F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 2.2F);
            }
            default -> { }
        }
    }

    /** Si acaba de mandar una mano por debajo del suelo. */
    public boolean gastarBrote() {
        boolean si = brote;
        brote = false;
        return si;
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return oculto() ? null : SoundEvents.DROWNED_AMBIENT_WATER; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DROWNED_HURT_WATER; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DROWNED_DEATH_WATER; }
    @Override public float getVoicePitch() { return 0.45F; }
}
