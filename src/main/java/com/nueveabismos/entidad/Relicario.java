package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado: una armadura llena de huesos con tres reliquias que la guardan. Cada una la rompe un hermano distinto, por turnos; hasta quedarse sin ellas apenas
 * se le hiere. Vacío, le duele todo más, hasta que recoge sus huesos: a golpes tampoco lo consigue.
 */
public class Relicario extends EnemigoAbismo {
    public static final int RELIQUIAS = 3, VACIO = 260, TICKS_RECOGER = 70;
    /** Lo que aguanta cada reliquia, y los golpes que le impiden rehacerse. */
    public static final float DURA = 18, ESTORBO = 24;
    public static final float DEL_OTRO = 0.15F, GUARDADO = 0.4F, ABIERTO = 1.35F, RADIO = 2.2F;
    private static final int MANDOBLE = 24, PLOMO = 34, SENALA = 14, BROTAN = 38, ESPERA_HUESOS = 190;
    private static final EntityDataAccessor<Integer> QUEDAN = SynchedEntityData.defineId(Relicario.class, EntityDataSerializers.INT);
    /** A quién le toca romper la siguiente. */
    private static final EntityDataAccessor<Integer> TURNO = SynchedEntityData.defineId(Relicario.class, EntityDataSerializers.INT);

    private final List<Vec3> senalados = new ArrayList<>();
    private float grieta, estorbo;
    private int vacio, proximosHuesos = 90;

    public Relicario(EntityType<? extends Relicario> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(QUEDAN, RELIQUIAS);
        datos.define(TURNO, (random.nextBoolean() ? Hermano.SEPULTURERO : Hermano.CAMPANERO).ordinal());
    }

    public int reliquias() { return entityData.get(QUEDAN); }
    public Hermano turno() { return Hermano.de(entityData.get(TURNO)); }
    public boolean recogiendo() { return accion() == Accion.CONJURAR; }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 74; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? MANDOBLE : a == Accion.CARGA ? BROTAN : PLOMO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 46 : a == Accion.CARGA ? 60 : 64; }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override protected boolean dejaCuerpo() { return false; }

    // --- Las reliquias -------------------------------------------------------------------------

    /** Si el otro hermano no está para romper la suya, vale cualquiera: nadie se queda sin poder herirlo. */
    private boolean estaElOtro(Player j) {
        return level().players().stream().anyMatch(o -> o != j && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && Hermano.de(o) == turno() && o.distanceToSqr(this) < 40 * 40);
    }

    /** Vale en los dos lados: así se ve que esa reliquia no es la suya. */
    @Override
    public boolean cubierto(Player j) { return reliquias() > 0 && !indefenso() && Hermano.de(j) != turno() && estaElOtro(j); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.ANVIL_LAND, 0.35F, 1.7F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || indefenso()) return super.hurt(fuente, dano);
        Player j = fuente.getEntity() instanceof Player x ? x : null;
        boolean guarda = reliquias() > 0, suya = guarda && j != null && !cubierto(j);
        if (!super.hurt(fuente, dano * (!guarda ? ABIERTO : j == null || suya ? GUARDADO : DEL_OTRO))) return false;
        if (level().isClientSide || !isAlive()) return true;
        if (suya && (grieta += dano) >= DURA * dificultad().vida) romper(j);
        if (recogiendo() && (estorbo += dano) >= ESTORBO) desparramar();
        return true;
    }

    private void romper(Player j) {
        int quedan = reliquias() - 1;
        grieta = 0;
        entityData.set(QUEDAN, quedan);
        entityData.set(TURNO, (Hermano.de(j) == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO).ordinal());
        playSound(SoundEvents.GLASS_BREAK, 1.6F, 0.6F);
        playSound(SoundEvents.BELL_BLOCK, 1, 1.5F);
        Efecto.sobre(this, Efecto.Clase.HALO_ROTO, 1.2F);
        perderAguante(aguanteMaximo() * 0.12F, true);
        if (quedan == 0) {
            vacio = VACIO;
            playSound(SoundEvents.SKELETON_DEATH, 2, 0.5F);
            Efecto.sobre(this, Efecto.Clase.TIERRA, 2);
        }
        avisar();
    }

    private void avisar() {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 30 * 30)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.reliquia" + (reliquias() == 0 ? ".vacio" : cubierto(j) ? ".otro" : "")), true);
    }

    private void desparramar() {
        iniciar(Accion.NINGUNA);
        vacio = VACIO * 2 / 3;
        playSound(SoundEvents.SKELETON_DEATH, 2, 0.6F);
        Efecto.sobre(this, Efecto.Clase.TIERRA, 2);
        perderAguante(aguanteMaximo() * 0.2F, true);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        // quien lo aturde se gana el rato entero: no se rehace nada más levantarse
        if (a == Accion.ATURDIDO && reliquias() == 0) vacio = Math.max(vacio, 160);
        if (a == Accion.CONJURAR) estorbo = 0;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (t % 8 == 0) {
            playSound(SoundEvents.SKELETON_STEP, 1.6F, 0.5F + t * 0.008F);
            Efecto.sobre(this, Efecto.Clase.TIERRA, 0.8F);
        }
        if (t < TICKS_RECOGER) return;
        entityData.set(QUEDAN, RELIQUIAS - 1);
        grieta = 0;
        playSound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 2, 0.5F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.LUZ, position().add(0, 2, 0), 14);
        iniciar(Accion.NINGUNA);
        avisar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (proximosHuesos > 0) proximosHuesos--;
        if (vacio > 0) vacio--;
        else if (reliquias() == 0 && accion() == Accion.NINGUNA && onGround()) iniciar(Accion.CONJURAR);
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 12 == 0) playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.2F, 0.5F);
    }

    // --- Ataques -------------------------------------------------------------------------------

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.4 && distancia < 12 && proximosHuesos <= 0) {
            proximosHuesos = Math.round(ESPERA_HUESOS * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.2) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 2, 0.5F);
        if (a == Accion.ATAQUE && t == MANDOBLE - 3) avanzar(0.3);
        if (!(level() instanceof ServerLevel n)) return;
        if (a == Accion.CARGA && t == SENALA) senalar(n);
        if (a == Accion.CARGA && t > SENALA && t < BROTAN && t % 6 == 0) for (Vec3 p : senalados) n.playSound(null, p.x, p.y, p.z, SoundEvents.SKELETON_STEP, getSoundSource(), 1.4F, 0.5F + t * 0.02F);
        if (t != ticksAviso(a)) return;
        switch (a) {
            case ATAQUE -> {
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
                playSound(SoundEvents.ANVIL_LAND, 0.5F, 0.7F);
                Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), 3.4F, 140);
                golpear(3.4F, 140, 1.1F);
            }
            case ATAQUE_IMPARABLE -> {
                golpear(3.9F, 360, 1.6F);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
                Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.4F);
            }
            default -> brotar(n);
        }
    }

    /** Señala el suelo que pisa cada hermano: el que se queda ahí se lleva los huesos. */
    private void senalar(ServerLevel n) {
        senalados.clear();
        for (ServerPlayer j : n.players()) {
            if (j.isSpectator() || !j.isAlive() || Caidos.caido(j) || j.distanceToSqr(this) > 15 * 15) continue;
            var suelo = n.clip(new ClipContext(j.position().add(0, 0.5, 0), j.position().add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (suelo.getType() == HitResult.Type.MISS) continue;
            senalados.add(suelo.getLocation());
            Efecto.en(n, Efecto.Clase.SOMBRA, suelo.getLocation(), 0, RADIO, BROTAN - SENALA);
        }
        playSound(SoundEvents.WARDEN_DIG, 0.7F, 1.4F);
    }

    private void brotar(ServerLevel n) {
        for (Vec3 p : senalados) {
            n.playSound(null, p.x, p.y, p.z, SoundEvents.SKELETON_DEATH, getSoundSource(), 1.8F, 0.6F);
            n.playSound(null, p.x, p.y, p.z, SoundEvents.EVOKER_FANGS_ATTACK, getSoundSource(), 1.6F, 0.6F);
            Efecto.en(n, Efecto.Clase.PISOTON, p, 0.8F);
            Efecto.en(n, Efecto.Clase.TIERRA, p, RADIO);
        }
        // dos sombras encima del mismo no le pegan dos veces
        for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.isAlive()
                && senalados.stream().anyMatch(p -> j.position().subtract(p).horizontalDistance() < RADIO + 0.2 && Math.abs(j.getY() - p.y) < 1.4))
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2F);
        senalados.clear();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SKELETON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return reliquias() > 0 ? SoundEvents.SHIELD_BLOCK : SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
