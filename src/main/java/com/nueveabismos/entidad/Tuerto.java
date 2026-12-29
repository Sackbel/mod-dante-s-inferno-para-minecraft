package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * ALTO: destripa. Paga cada golpe de sus bolsas, así que mientras le queden apenas le duele. Del lado del parche no ve: por ahí se las quita un hermano
 * mientras el otro lo entretiene. En la segunda fase se cambia el parche de ojo y reclama deudas.
 */
public class Tuerto extends Jefe {
    private static final EntityDataAccessor<Byte> BOLSAS = SynchedEntityData.defineId(Tuerto.class, EntityDataSerializers.BYTE);
    /** El lado del que no ve: 1, su izquierda. */
    private static final EntityDataAccessor<Boolean> IZQUIERDO = SynchedEntityData.defineId(Tuerto.class, EntityDataSerializers.BOOLEAN);
    public static final int CUANTAS = 3, TICKS_PARCHE = 30, TICKS_LIBRO = 32;
    private static final int[] DOBLE = {17, 31};
    private static final float[] PAGA = {1, 0.72F, 0.5F, 0.3F};
    /** Desde qué ángulo deja de ver por ese lado. */
    private static final float CIEGO = 28;

    private int proximoLargo = 80;
    private boolean leido, ladron;

    public Tuerto(EntityType<? extends Tuerto> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 940)
                .add(Attributes.MOVEMENT_SPEED, 0.215)
                .add(Attributes.ATTACK_DAMAGE, 6.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(BOLSAS, (byte) CUANTAS);
        datos.define(IZQUIERDO, true);
    }

    @Override protected float aguanteMaximo() { return 140; }
    @Override protected int ticksAturdido() { return 130; }

    // --- Las bolsas y el parche --------------------------------------------------------------------------

    public int bolsas() { return entityData.get(BOLSAS); }
    public boolean parcheIzquierdo() { return entityData.get(IZQUIERDO); }

    /** Si está del lado del parche, o a su espalda. */
    public boolean ciegoPara(LivingEntity j) {
        float a = Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot);
        // hacia su derecha el giro crece
        return Math.abs(a) > 150 || (parcheIzquierdo() ? -a : a) > CIEGO;
    }

    /** Le quitan una. Con la última se queda sin nada con que pagar. */
    public void perderBolsa() {
        if (bolsas() == 0) return;
        entityData.set(BOLSAS, (byte) (bolsas() - 1));
        playSound(SoundEvents.CHAIN_FALL, 2, 1.5F);
        playSound(SoundEvents.VILLAGER_HURT, 1.6F, 0.6F);
        if (level() instanceof ServerLevel n) Calderilla.soltar(n, position().add(random.nextDouble() * 4 - 2, 1, random.nextDouble() * 4 - 2), 1);
        if (bolsas() == 0) arruinar();
        else if (accion() == Accion.NINGUNA || estaAtacando() && !atacaImparable()) {
            // se revuelve: el que se las ha quitado tiene que salir de ahí
            ladron = true;
            iniciar(Accion.ATAQUE_IMPARABLE);
        }
    }

    public void arruinar() {
        entityData.set(BOLSAS, (byte) 0);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1.4F);
        playSound(SoundEvents.ANVIL_DESTROY, 1.4F, 1.3F);
        if (accion() != Accion.REMATADO && accion() != Accion.RENDIDO) {
            iniciar(Accion.NINGUNA);
            perderAguante(aguanteMaximo() * 2, true);
        }
    }

    /** Siempre guardaba algo más. */
    public void llenar() {
        entityData.set(BOLSAS, (byte) CUANTAS);
        playSound(SoundEvents.CHAIN_PLACE, 2, 1.4F);
        playSound(SoundEvents.VILLAGER_YES, 1.4F, 0.6F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 24);
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (accion() != Accion.REMATADO && fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            dano *= PAGA[bolsas()];
            if (bolsas() > 0) playSound(SoundEvents.CHAIN_STEP, 1, 1.8F);
        }
        return super.hurt(fuente, dano);
    }

    @Override public boolean cubierto(Player j) { return bolsas() > 0 && !indefenso() && accion() != Accion.CAMBIAR; }

    /** Pasa el parche al otro ojo, a la vista de todos. */
    public boolean cambiarParche() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F);
        return true;
    }

    // --- El libro de deudas ------------------------------------------------------------------------------

    public boolean reclamar() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        leido = false;
        iniciar(Accion.CONJURAR);
        return true;
    }

    /** Si acaba de leer en voz alta lo que le deben. */
    public boolean gastarLectura() {
        boolean si = leido;
        leido = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.ESCRIBIR) {
            if (t == TICKS_PARCHE / 2) {
                entityData.set(IZQUIERDO, !parcheIzquierdo());
                playSound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.8F);
            }
            if (t >= TICKS_PARCHE) iniciar(Accion.NINGUNA);
        } else if (a == Accion.CONJURAR) {
            if (t % 7 == 0) playSound(SoundEvents.BOOK_PAGE_TURN, 1.6F, 0.7F + t * 0.01F);
            if (t == TICKS_LIBRO - 6) {
                playSound(SoundEvents.BELL_BLOCK, 1.6F, 1.5F);
                leido = true;
            }
            if (t >= TICKS_LIBRO) iniciar(Accion.NINGUNA);
        }
    }

    /** Tras su escena no muere: se queda sin nada, y con ganas de hacer un trato. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        playSound(SoundEvents.CHAIN_FALL, 2, 1.2F);
        discard();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && proximoLargo > 0) proximoLargo--;
    }

    // --- Ataques ----------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 21; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 26; default -> 32; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 40; case ATAQUE_DOBLE -> 48; case ATAQUE_LARGO -> 46; default -> 56; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < 9 && proximoLargo <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximoLargo = Math.round(130 * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.4) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // la pesa, de arriba abajo
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.35);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.ANVIL_LAND, 0.8F, 0.9F);
                golpear(3.4F, 80, 1.15F);
            }
            // va y vuelve
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.1F, t == DOBLE[0] ? 0.7F : 0.55F);
                golpear(3.3F, 130, 0.75F);
                avanzar(0.25);
            }
            // lanza el gancho y se trae a quien pille
            case ATAQUE_LARGO -> {
                if (t == 18) playSound(SoundEvents.CHAIN_PLACE, 1.6F, 0.7F);
                if (t != ticksAviso(a)) return;
                Efecto.hasta(this, Efecto.Clase.CADENA, position().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, getYRot()).scale(9)).add(0, 1.2, 0), -1, 14);
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.7F);
                for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(10), j -> j.isAlive() && !j.isSpectator() && com.nueveabismos.combate.Combate.alAlcance(this, j, 9, 16))) {
                    if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F)) continue;
                    double d = distanceTo(j);
                    j.setDeltaMovement((getX() - j.getX()) / d * Math.min(1.5, d * 0.22), 0.28, (getZ() - j.getZ()) / d * Math.min(1.5, d * 0.22));
                    j.hurtMarked = true;
                }
            }
            // la romana entera, a la redonda
            case ATAQUE_IMPARABLE -> {
                if (t == 3 && ladron) playSound(SoundEvents.VILLAGER_NO, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                ladron = false;
                pisar(4, 1.35F);
                playSound(SoundEvents.ANVIL_LAND, 1.2F, 0.6F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.VILLAGER_NO; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_TRADE; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}
