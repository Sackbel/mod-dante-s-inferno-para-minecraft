package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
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
 * ALTO: destripa. Todo él es cera: fría, las heridas le gotean y se le cierran; junto a una llama se ablanda y se quedan abiertas. Quién lo lleva hasta la
 * llama y quién la enciende lo reparte {@code circulo/JefesSexto}. En la segunda fase vuelca cera sobre uno y lo deja dentro.
 */
public class Inquisidor extends Jefe {
    private static final EntityDataAccessor<Boolean> BLANDO = SynchedEntityData.defineId(Inquisidor.class, EntityDataSerializers.BOOLEAN);
    /** Lo que le entra estando duro, y lo que tarda en cerrársele después del último golpe. */
    public static final float DURO = 0.5F;
    public static final int CIERRA = 50;
    public static final int VUELCA = 32, FALLA = 58;
    private static final double ALCANZA = 7;
    private static final int[] DOBLE = {19, 34}, NINGUNO = {};

    private int blando, cierra;
    private float abierta;
    private boolean gota;
    private ServerPlayer elegido, vaciado;

    public Inquisidor(EntityType<? extends Inquisidor> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1050)
                .add(Attributes.MOVEMENT_SPEED, 0.225)
                .add(Attributes.ATTACK_DAMAGE, 7.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(BLANDO, false);
    }

    @Override protected float aguanteMaximo() { return 180; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override public int ticksMuerte() { return 80; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(1.5, 0.8, 1.5); }

    // --- La cera ------------------------------------------------------------------------------------------

    public boolean blando() { return entityData.get(BLANDO); }
    /** Lo que aún se le puede cerrar. */
    public float abierta() { return abierta; }
    @Override public boolean cubierto(Player j) { return !blando() && !indefenso(); }

    /** Se repite mientras esté junto a la llama. Lo que tuviera abierto ya no se cierra. */
    public void ablandar(int ticks) {
        blando = Math.max(blando, ticks);
        if (blando()) return;
        entityData.set(BLANDO, true);
        abierta = 0;
        playSound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.6F);
        playSound(SoundEvents.HONEY_BLOCK_BREAK, 2, 0.5F);
        Efecto.sobre(this, Efecto.Clase.FUEGO, 1);
        perderAguante(aguanteMaximo() * 0.12F, false);
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean duro = !blando() && !indefenso() && fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        float antes = getHealth();
        if (!super.hurt(fuente, duro ? dano * DURO : dano)) return false;
        if (duro && getHealth() < antes) {
            abierta += antes - getHealth();
            cierra = CIERRA;
            playSound(SoundEvents.HONEY_BLOCK_HIT, 1, 0.6F);
        }
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (blando > 0 && --blando == 0) {
            entityData.set(BLANDO, false);
            playSound(SoundEvents.FIRE_EXTINGUISH, 1, 0.7F);
        }
        if (abierta <= 0 || indefenso() || --cierra > 0) return;
        heal(abierta);
        abierta = 0;
        playSound(SoundEvents.HONEY_BLOCK_PLACE, 2, 0.5F);
        Efecto.sobre(this, Efecto.Clase.CURA, 1);
    }

    // --- El molde -----------------------------------------------------------------------------------------

    public boolean volcar(ServerPlayer j) {
        if (accion() != Accion.NINGUNA || surgiendo() || distanceTo(j) > ALCANZA) return false;
        elegido = j;
        vaciado = null;
        setTarget(j);
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.6F, 0.6F);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, VUELCA);
        return true;
    }

    /** A quien acaba de dejar dentro, una sola vez. */
    public ServerPlayer gastarVaciado() {
        ServerPlayer j = vaciado;
        vaciado = null;
        return j;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (elegido != null && t < VUELCA - 5) mirar(elegido, 12);
        if (t == VUELCA) {
            ServerPlayer j = elegido;
            elegido = null;
            playSound(SoundEvents.HONEY_BLOCK_BREAK, 2, 0.4F);
            Vec3 p = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(3));
            Efecto.en((net.minecraft.server.level.ServerLevel) level(), Efecto.Clase.PISOTON, p, 1);
            if (j != null && j.isAlive() && !j.isRemoved() && !Caidos.caido(j) && !Combate.esquivando(j) && Combate.alAlcance(this, j, (float) ALCANZA, 70)) vaciado = j;
            else perderAguante(aguanteMaximo() * 0.22F, false);
        }
        if (t >= FALLA && accion() == a) iniciar(Accion.NINGUNA);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CONJURAR; }

    /** No muere como los demás: se deshace, y no queda más que un charco. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.INCENDIO, 1.4F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        playSound(SoundEvents.FIRE_EXTINGUISH, 2, 0.5F);
        discard();
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 22; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 22; default -> 36; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 42; case ATAQUE_DOBLE -> 54; case ATAQUE_LARGO -> 44; default -> 64; }; }

    /** La cera que lanza avisa donde va a caer: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 5 && distancia < 14) return Accion.ATAQUE_LARGO;
        if (distancia > 3.7) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // el hierro de marcar, de punta
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.45);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.6F);
                golpear(4.3F, 60, 1.1F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F, t == DOBLE[0] ? 0.6F : 0.5F);
                golpear(4.1F, 130, 0.75F);
                avanzar(0.25);
            }
            case ATAQUE_LARGO -> {
                if (t != ticksAviso(a)) return;
                gota = true;
                playSound(SoundEvents.HONEY_BLOCK_SLIDE, 2, 0.6F);
            }
            // marca el suelo entero
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(5.2F, 1.45F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.7F);
                Efecto.sobre(this, Efecto.Clase.FUEGO, 1.6F);
            }
            default -> { }
        }
    }

    /** Si acaba de lanzar una salpicadura. */
    public boolean gastarGota() {
        boolean si = gota;
        gota = false;
        return si;
    }

    @Override protected SoundEvent rugido() { return SoundEvents.EVOKER_PREPARE_SUMMON; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.EVOKER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.EVOKER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.EVOKER_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
