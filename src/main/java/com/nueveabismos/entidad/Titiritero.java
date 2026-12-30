package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado: a los ligeros que caen cerca de un golpe flojo los vuelve a levantar, colgados de un hilo. Un golpe fuerte corta el hilo y los acaba. Mientras le
 * quede alguno colgado, el telón de su pecho está echado y le duele la mitad. Aturdido, se le caen todos.
 */
public class Titiritero extends EnemigoAbismo {
    public static final int HILOS = 4, ALCANCE = 18;
    public static final float ECHADO = 0.5F;
    private static final int CRUCETA = 22, DESPLOME = 34, LAZO = 30, APUNTA = 23, ESPERA_LAZO = 150;
    private static final double LARGO = 14, ANCHO = 1.3;
    private static final EntityDataAccessor<Integer> COLGADOS = SynchedEntityData.defineId(Titiritero.class, EntityDataSerializers.INT);

    private Vec3 rumbo;
    private int proximoLazo = 80, proximoAviso;

    public Titiritero(EntityType<? extends Titiritero> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(COLGADOS, 0);
    }

    public int colgados() { return entityData.get(COLGADOS); }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 80; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? CRUCETA : a == Accion.CARGA ? LAZO : DESPLOME; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 44 : a == Accion.CARGA ? 52 : 62; }
    @Override public int ticksMuerte() { return 44; }
    @Override public int almas() { return 22; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.5; }
    @Override protected boolean dejaCuerpo() { return false; }

    // --- Los hilos --------------------------------------------------------------------------------

    /** Los titeres le preguntan si aún puede con ellos. */
    boolean sostiene() { return isAlive() && !isRemoved() && !indefenso(); }

    private List<EnemigoAbismo> suyos() { return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(48), e -> e.isAlive() && e.deEste(this)); }

    /** Alguien acaba de morir: si un Titiritero lo tiene a mano y le queda un hilo, no muere. */
    static boolean recoger(EnemigoAbismo e, DamageSource fuente) {
        if (!(fuente.getEntity() instanceof ServerPlayer j) || !e.seLevanta() || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Movimiento m = Combate.movimiento(j);
        if (m.esAtaque() && m.esFuerte()) return false;
        Titiritero t = e.level().getEntitiesOfClass(Titiritero.class, e.getBoundingBox().inflate(ALCANCE), x -> x.sostiene() && !x.surgiendo() && (e.deEste(x) || x.suyos().size() < HILOS))
                .stream().min(Comparator.comparingDouble(e::distanceToSqr)).orElse(null);
        if (t == null) return false;
        e.izar(t);
        t.contar();
        t.playSound(SoundEvents.NOTE_BLOCK_XYLOPHONE.value(), 1.6F, 0.5F);
        t.playSound(SoundEvents.LEASH_KNOT_PLACE, 1.6F, 0.6F);
        if (t.proximoAviso <= 0) {
            t.proximoAviso = 160;
            t.avisar("");
        }
        return true;
    }

    private void contar() {
        int n = suyos().size(), antes = colgados();
        if (n == antes) return;
        entityData.set(COLGADOS, n);
        if (n == 0) {
            playSound(SoundEvents.WOOL_BREAK, 2, 0.5F);
            avisar("bien");
        } else if (antes == 0) playSound(SoundEvents.WOOL_PLACE, 2, 0.5F);
    }

    private void avisar(String que) {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 28 * 28)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.titeres" + (que.isEmpty() ? "" : "." + que)), true);
    }

    /** Vale en los dos lados: así se ve que el telón para el golpe. */
    @Override public boolean cubierto(Player j) { return colgados() > 0 && !indefenso(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.WOOL_HIT, 1.4F, 0.5F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        return super.hurt(fuente, cubierto(null) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? dano * ECHADO : dano);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (proximoLazo > 0) proximoLazo--;
        if (proximoAviso > 0) proximoAviso--;
        if (tickCount % 10 == 0) contar();
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 13 == 0) playSound(SoundEvents.WOOD_STEP, 1.4F, 0.5F);
    }

    // --- Ataques ------------------------------------------------------------------------------------

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < LARGO - 1 && proximoLazo <= 0) {
            proximoLazo = Math.round(ESPERA_LAZO * dificultad().espera);
            return Accion.CARGA;
        }
        if (distancia > 3.6) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.BAMBOO_WOOD_HIT, 2, 0.4F);
        if (a == Accion.ATAQUE && t == CRUCETA - 3) avanzar(0.25);
        if (!(level() instanceof ServerLevel n)) return;
        if (a == Accion.CARGA) {
            lazo(n, t);
            return;
        }
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
            Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), 3.8F, 150);
            golpear(3.8F, 150, 1.1F);
            return;
        }
        golpear(4.1F, 360, 1.6F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
        Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.6F);
    }

    /** Echa los hilos en línea recta hacia donde estaba su presa: a quien enganchan, se lo trae. Basta con hacerse a un lado. */
    private void lazo(ServerLevel n, int t) {
        if (t == 2 && getTarget() instanceof ServerPlayer j) {
            Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, LAZO);
            Efecto.sobre(j, Efecto.Clase.HILO, 2, getId(), APUNTA);
        }
        if (t == APUNTA) {
            rumbo = getTarget() == null ? Vec3.directionFromRotation(0, getYRot()) : getTarget().position().subtract(position()).multiply(1, 0, 1).normalize();
            playSound(SoundEvents.CROSSBOW_LOADING_END.value(), 1.6F, 0.6F);
        }
        if (t != LAZO || rumbo == null) return;
        playSound(SoundEvents.FISHING_BOBBER_THROW, 2, 0.4F);
        for (ServerPlayer j : n.players()) {
            Vec3 d = j.position().subtract(position());
            double hacia = d.x * rumbo.x + d.z * rumbo.z, lado = Math.abs(d.x * rumbo.z - d.z * rumbo.x);
            if (j.isSpectator() || !j.isAlive() || Caidos.caido(j) || hacia < 0 || hacia > LARGO || lado > ANCHO || Math.abs(d.y) > 2.5 || !hasLineOfSight(j)) continue;
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7F)) continue;
            // cuanto más lejos, más fuerte tira, y se queda a dos pasos
            float f = (float) Math.min(2, Math.max(0, hacia - 3) * 0.2);
            Paquetes.enviar(j, new Paquetes.Empuje((float) -rumbo.x * f, (float) -rumbo.z * f));
            Efecto.sobre(j, Efecto.Clase.HILO, 1, getId(), 16);
            playSound(SoundEvents.FISHING_BOBBER_RETRIEVE, 2, 0.5F);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WITCH_CELEBRATE; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.BAMBOO_WOOD_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WITCH_DEATH; }
    @Override public float getVoicePitch() { return 0.45F; }
}
