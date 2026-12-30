package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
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
 * ALTO: destripa. Todo él es hierro, y apenas le entra nada. Embiste en línea recta a donde lo llaman; si se clava en un escudo, por la espalda se le puede
 * arrancar la chapa. Quién lo llama, desde dónde y quién se la arranca lo reparte {@code circulo/JefesSeptimo}.
 */
public class Minotauro extends Jefe {
    private static final EntityDataAccessor<Boolean> ABIERTO = SynchedEntityData.defineId(Minotauro.class, EntityDataSerializers.BOOLEAN);
    /** Lo que le entra cerrado (y si solo queda un hermano en pie), y lo que le entra por la fragua. */
    public static final float CERRADO = 0.28F, A_SOLAS = 0.6F, FRAGUA = 1.25F;
    public static final int ARRANQUE = 28, CARRERA = 80, CLAVADO = 100, SIN_CHAPA = 150;
    /** A qué distancia del sitio al que va se da por llegado. */
    private static final double TOPA = 2.4, PASO = 0.62;
    private static final int[] DOBLE = {20, 36}, NINGUNO = {};

    private final Set<Integer> alcanzados = new HashSet<>();
    private Vec3 meta;
    private boolean llegado, solo;
    private int abierto;

    public Minotauro(EntityType<? extends Minotauro> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1150)
                .add(Attributes.MOVEMENT_SPEED, 0.235)
                .add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, false);
    }

    @Override protected float aguanteMaximo() { return 190; }
    @Override protected int ticksAturdido() { return 110; }
    @Override protected double seDetieneA() { return 2.6; }
    @Override public int ticksMuerte() { return 80; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(2, 1.6, 2); }

    // --- La chapa -------------------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO); }
    public boolean clavado() { return accion() == Accion.ESCRIBIR; }
    public boolean corriendo() { return accion() == Accion.CARGA && tiempoAccion() >= ARRANQUE; }
    /** Sin su hermano no hay quien le arranque nada: que el que queda pueda defenderse. */
    public void aSolas(boolean si) { solo = si; }

    /** Vale en los dos lados: así se ve que el hierro para el golpe. */
    @Override public boolean cubierto(Player j) { return !abierto() && !indefenso(); }

    public void abrir(int ticks) {
        abierto = ticks;
        entityData.set(ABIERTO, true);
        playSound(SoundEvents.ANVIL_BREAK, 1.6F, 0.6F);
        playSound(SoundEvents.FIRECHARGE_USE, 1.6F, 0.5F);
        Efecto.sobre(this, Efecto.Clase.FUEGO, 1.4F);
        perderAguante(aguanteMaximo() * 0.2F, false);
    }

    public void cerrar() {
        abierto = 0;
        if (!abierto()) return;
        entityData.set(ABIERTO, false);
        playSound(SoundEvents.IRON_DOOR_CLOSE, 2, 0.5F);
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (abierto()) dano *= FRAGUA;
            else if (!indefenso()) {
                dano *= solo ? A_SOLAS : CERRADO;
                playSound(SoundEvents.ANVIL_PLACE, 0.35F, 1.4F);
            }
        }
        return super.hurt(fuente, dano);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (abierto > 0 && --abierto == 0) {
            cerrar();
            if (clavado()) iniciar(Accion.NINGUNA);
        }
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.003 && tickCount % 11 == 0) playSound(SoundEvents.RAVAGER_STEP, 1.2F, 0.6F);
    }

    // --- La embestida ---------------------------------------------------------------------------------------

    /** Sale derecho hacia allí, y no para hasta llegar. */
    public boolean embestir(Vec3 donde) {
        if (accion() != Accion.NINGUNA || !isAlive()) return false;
        meta = donde;
        llegado = false;
        alcanzados.clear();
        iniciar(Accion.CARGA);
        playSound(SoundEvents.RAVAGER_ROAR, 1.8F, 0.6F);
        return true;
    }

    /** Si acaba de llegar a donde lo llamaban, una sola vez. */
    public boolean gastarLlegada() {
        boolean si = llegado;
        llegado = false;
        return si;
    }

    /** Si en esta pasada se ha llevado a alguno. */
    public boolean alcanzo() { return !alcanzados.isEmpty(); }

    /** Se queda con los cuernos dentro. */
    public void clavarse() {
        iniciar(Accion.ESCRIBIR);
        setDeltaMovement(Vec3.ZERO);
    }

    private void encarar() {
        float giro = (float) (Mth.atan2(meta.z - getZ(), meta.x - getX()) * Mth.RAD_TO_DEG) - 90;
        setYRot(giro);
        yBodyRot = yHeadRot = giro;
    }

    private void correr(int t) {
        if (meta == null) {
            iniciar(Accion.NINGUNA);
            return;
        }
        if (t < ARRANQUE) {
            encarar();
            // escarba antes de salir
            if (t % 9 == 5) playSound(SoundEvents.RAVAGER_STEP, 1.8F, 0.5F);
            return;
        }
        double falta = meta.subtract(position()).horizontalDistance();
        if (falta > TOPA + 0.5) encarar();
        if (t % 5 == 0) {
            playSound(SoundEvents.RAVAGER_STEP, 2, 0.6F);
            Efecto.sobre(this, Efecto.Clase.PISOTON, 0.6F);
        }
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(2.4), j -> j.isAlive() && !j.isSpectator() && !alcanzados.contains(j.getId()))) {
            if (Caidos.caido(j) || !Combate.alAlcance(this, j, 1.7F, 110)) continue;
            // al que se aparta a tiempo ya no se lo encuentra
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F)) continue;
            alcanzados.add(j.getId());
            j.knockback(1.6, getX() - j.getX(), getZ() - j.getZ());
            j.hurtMarked = true;
        }
        if (falta <= TOPA || t > ARRANQUE + 12 && horizontalCollision && falta < TOPA + 2) {
            llegado = true;
            meta = null;
            setDeltaMovement(getDeltaMovement().multiply(0.1, 1, 0.1));
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 0.6F);
            Efecto.sobre(this, Efecto.Clase.PISOTON, 1.5F);
            iniciar(Accion.NINGUNA);
        } else avanzar(PASO);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.ESCRIBIR) return;
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        if (t % 18 == 6) playSound(SoundEvents.ANVIL_HIT, 0.8F, 0.6F);
        // sin nadie que le quite la chapa, se suelta solo
        if (!abierto() && t >= CLAVADO) iniciar(Accion.NINGUNA);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CARGA; }

    @Override
    public void cambiarDeFase() {
        cerrar();
        super.cambiarDeFase();
    }

    /** No cae muerto: se desarma, y lo que queda es chatarra de dos ejércitos. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        com.nueveabismos.almas.Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.PIEDRA_ROTA, 2);
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        playSound(SoundEvents.ANVIL_DESTROY, 1.6F, 0.6F);
        discard();
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 22; case ATAQUE_DOBLE -> DOBLE[0]; case CARGA -> ARRANQUE; default -> 38; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 44; case ATAQUE_DOBLE -> 58; case CARGA -> ARRANQUE + CARRERA; default -> 68; }; }

    /** De la carrera hay que apartarse: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.CARGA ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.9) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // cornada de abajo arriba
            case ATAQUE -> {
                if (t == 5) playSound(SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.6F);
                if (t == ticksAviso(a) - 2) avanzar(0.5);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.3F, 0.5F);
                golpear(4.2F, 90, 1.1F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, t == DOBLE[0] ? 0.5F : 0.4F);
                golpear(4.4F, 140, 0.75F);
                avanzar(0.25);
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.8F);
                if (t != ticksAviso(a)) return;
                pisar(5.2F, 1.45F);
                playSound(SoundEvents.ANVIL_LAND, 0.9F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.8F);
            }
            case CARGA -> correr(t);
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.RAVAGER_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return abierto() ? SoundEvents.RAVAGER_HURT : SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
