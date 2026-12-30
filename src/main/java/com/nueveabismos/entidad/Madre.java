package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Entera, casi nada le hace daño; solo se la puede herir de verdad mientras tiene las puntadas sueltas. A quién llama a la mesa, a quiénes cose
 * y cuándo tropieza lo lleva {@code circulo/JefesOctavo}.
 */
public class Madre extends Jefe {
    private static final EntityDataAccessor<Boolean> SUELTA = SynchedEntityData.defineId(Madre.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ARROPADA = SynchedEntityData.defineId(Madre.class, EntityDataSerializers.BOOLEAN),
            SIN_CARA = SynchedEntityData.defineId(Madre.class, EntityDataSerializers.BOOLEAN);
    public static final float ENTERA = 0.35F, HERIDA = 1.25F;
    public static final int DESCOSIDA = 160, ARRANQUE = 34;
    /** Lo que corre como mucho, por cuánto se pasa de largo, y hasta dónde le llegan los brazos. */
    private static final int CARRERA = 50;
    private static final double PASO = 0.62, PASA = 5;
    public static final double BRAZOS = 2.3;
    private static final int[] DOS = {20, 36}, NINGUNO = {};

    private final Set<Integer> abrazados = new HashSet<>();
    private int suelta;
    private Vec3 meta;
    private boolean paso;

    public Madre(EntityType<? extends Madre> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1250)
                .add(Attributes.MOVEMENT_SPEED, 0.225)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SUELTA, false);
        datos.define(ARROPADA, true);
        datos.define(SIN_CARA, false);
    }

    @Override protected float aguanteMaximo() { return 190; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 2.6; }
    @Override public int ticksMuerte() { return 80; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(2.4, 1.4, 2.4); }

    public boolean descosida() { return entityData.get(SUELTA); }
    /** Para el final: se le cae la cara, y debajo no hay otra. */
    public boolean sinCara() { return entityData.get(SIN_CARA); }
    public void quitarCara(boolean si) { entityData.set(SIN_CARA, si); }
    public void arropar(boolean si) { entityData.set(ARROPADA, si); }
    @Override public boolean cubierto(Player j) { return entityData.get(ARROPADA) && !descosida() && !indefenso(); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean de = fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY), nada = de && cubierto(null);
        if (nada && !level().isClientSide) playSound(SoundEvents.WOOL_HIT, 1.4F, 0.6F);
        return super.hurt(fuente, nada ? dano * ENTERA : de && descosida() ? dano * HERIDA : dano);
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { super.perderAguante(cubierto(null) ? cantidad * ENTERA : cantidad, fuerte); }

    /** Se le sueltan las puntadas: queda de rodillas, y con el pecho abierto. */
    public void descoser() {
        if (!isAlive() || accion() == Accion.RENDIDO || accion() == Accion.REMATADO || accion() == Accion.CAMBIAR) return;
        meta = null;
        suelta = DESCOSIDA;
        entityData.set(SUELTA, true);
        iniciar(Accion.ESCRIBIR);
        setDeltaMovement(getDeltaMovement().multiply(0.1, 1, 0.1));
        playSound(SoundEvents.SHEEP_SHEAR, 2, 0.5F);
        playSound(SoundEvents.ALLAY_HURT, 2, 0.5F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 24);
        Efecto.sobre(this, Efecto.Clase.TIERRA, 1.6F);
    }

    public void coserse() {
        suelta = 0;
        if (!descosida()) return;
        entityData.set(SUELTA, false);
        playSound(SoundEvents.LEASH_KNOT_PLACE, 1.8F, 0.6F);
        if (accion() == Accion.ESCRIBIR) iniciar(Accion.NINGUNA);
    }

    /** Llama a uno a la mesa, o cose a los dos: el gesto es el mismo. */
    public boolean llamar() {
        if (accion() != Accion.NINGUNA || descosida()) return false;
        iniciar(Accion.CONJURAR);
        return true;
    }

    public boolean llamando() { return accion() == Accion.CONJURAR; }
    public void acabarLlamada() { if (llamando()) iniciar(Accion.NINGUNA); }

    // --- El abrazo ------------------------------------------------------------------------------------------

    /** Corre con los brazos abiertos hacia ese punto, y se pasa de largo. */
    public boolean abrazar(Vec3 donde) {
        if (accion() != Accion.NINGUNA || descosida()) return false;
        Vec3 d = donde.subtract(position()).multiply(1, 0, 1);
        if (d.length() < 4) return false;
        meta = donde.add(d.normalize().scale(PASA));
        abrazados.clear();
        paso = false;
        iniciar(Accion.CARGA);
        playSound(SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 2, 0.5F);
        return true;
    }

    public boolean corriendo() { return accion() == Accion.CARGA && tiempoAccion() >= ARRANQUE; }
    /** Si en esta carrera ha cogido a alguno. */
    public boolean cogio() { return !abrazados.isEmpty(); }
    /** Ha llegado al final sin tropezar, una sola vez. */
    public boolean gastarPaso() {
        boolean si = paso;
        paso = false;
        return si;
    }

    private void encarar() {
        float giro = Efecto.hacia(position(), meta);
        setYRot(giro);
        yBodyRot = yHeadRot = giro;
    }

    private void correr(int t) {
        if (meta == null) {
            iniciar(Accion.NINGUNA);
            return;
        }
        double falta = meta.subtract(position()).horizontalDistance();
        if (falta > 1.2) encarar();
        if (t < ARRANQUE) {
            if (t % 10 == 4) playSound(SoundEvents.WOOL_STEP, 2, 0.5F);
            return;
        }
        if (t % 5 == 0) {
            playSound(SoundEvents.WOOD_STEP, 2, 0.5F);
            Efecto.sobre(this, Efecto.Clase.PISOTON, 0.6F);
        }
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(3), j -> j.isAlive() && !j.isSpectator() && !abrazados.contains(j.getId()))) {
            if (Caidos.caido(j) || j.position().subtract(position()).horizontalDistance() > BRAZOS) continue;
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3F)) continue;
            abrazados.add(j.getId());
            j.knockback(1.3, getX() - j.getX(), getZ() - j.getZ());
            j.hurtMarked = true;
        }
        if (falta <= 1 || t > ARRANQUE + 8 && horizontalCollision) {
            meta = null;
            paso = true;
            setDeltaMovement(getDeltaMovement().multiply(0.1, 1, 0.1));
            iniciar(Accion.NINGUNA);
        } else avanzar(PASO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (suelta > 0 && --suelta == 0) coserse();
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CONJURAR && accion() != Accion.CARGA; }

    @Override
    public void cambiarDeFase() {
        coserse();
        super.cambiarDeFase();
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 22; case ATAQUE_DOBLE -> DOS[0]; case ATAQUE_LARGO -> 27; case CARGA -> ARRANQUE; default -> 40; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 44; case ATAQUE_DOBLE -> 58; case ATAQUE_LARGO -> 52; case CARGA -> ARRANQUE + CARRERA; default -> 68; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : a == Accion.CARGA ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < 6.5) return Accion.ATAQUE_LARGO;
        if (distancia > 4) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // con el cazo, como a los niños que no comen
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.ANVIL_PLACE, 0.7F, 1.5F);
                golpear(4.2F, 100, 1.05F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, t == DOS[0] ? 0.8F : 0.65F);
                golpear(4.4F, 140, 0.75F);
                avanzar(0.2);
            }
            // la aguja, a fondo
            case ATAQUE_LARGO -> {
                if (t == 6) playSound(SoundEvents.TRIPWIRE_CLICK_ON, 1.8F, 0.6F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.8F);
                golpear(6.6F, 26, 1.2F);
                avanzar(0.3);
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.ALLAY_HURT, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(5, 1.45F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.7F);
            }
            case CARGA -> correr(t);
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.ALLAY_DEATH; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.ALLAY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ALLAY_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
