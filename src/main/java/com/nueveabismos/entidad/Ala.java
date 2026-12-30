package com.nueveabismos.entidad;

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
 * ALTO: destripa. Un ala arrancada que se arrastra sola. Tapada con sus plumas casi nada le duele: hay que hacer que se clave y que uno le sujete la punta mientras
 * el otro le da en la raíz. Quién la sujeta, y el vendaval, los lleva {@code circulo/JefesNoveno}.
 */
public class Ala extends Jefe {
    private static final EntityDataAccessor<Boolean> SUJETA = SynchedEntityData.defineId(Ala.class, EntityDataSerializers.BOOLEAN),
            ARROPADA = SynchedEntityData.defineId(Ala.class, EntityDataSerializers.BOOLEAN);
    public static final float TAPADA = 0.3F, ABIERTA = 1.2F;
    /** Cuándo cae la punta, cuándo deja de apuntar y a qué distancia se clava. */
    public static final int CAE = 44, APUNTA = 33;
    public static final double PUNTA = 9;
    /** El vendaval: lo que tarda en empezar, lo que dura cada aletazo, en qué tick empuja y cuántos son. */
    public static final int PREVIO = 50, BATE = 44, SOPLO = 30, ALETAZOS = 3;
    private static final int[] DOS = {24, 44}, MIRA = {APUNTA + 3};

    public Ala(EntityType<? extends Ala> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1450)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 8.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SUJETA, false);
        datos.define(ARROPADA, true);
    }

    @Override protected float aguanteMaximo() { return 200; }
    @Override protected int ticksAturdido() { return 150; }
    @Override protected double seDetieneA() { return 3.4; }
    @Override public int ticksMuerte() { return 90; }
    /** Es mucho más grande de lo que pisa. */
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(10, 5, 10); }

    public boolean sujeta() { return entityData.get(SUJETA); }
    public void sujetar(boolean si) { entityData.set(SUJETA, si); }
    public void arropar(boolean si) { entityData.set(ARROPADA, si); }
    public boolean clavada() { return accion() == Accion.ESCRIBIR; }
    public boolean batiendo() { return accion() == Accion.DISPUTAR; }
    @Override public boolean cubierto(Player j) { return entityData.get(ARROPADA) && !sujeta() && !indefenso(); }
    @Override public boolean libre() { return super.libre() && accion() != Accion.CARGA && !clavada() && !batiendo(); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean de = fuente.getEntity() instanceof Player && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY), nada = de && cubierto(null);
        if (nada && !level().isClientSide) playSound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.6F);
        return super.hurt(fuente, nada ? dano * TAPADA : de && sujeta() ? dano * ABIERTA : dano);
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { super.perderAguante(cubierto(null) ? cantidad * TAPADA : cantidad, fuerte); }

    @Override
    public void cambiarDeFase() {
        sujetar(false);
        super.cambiarDeFase();
    }

    // --- La punta -------------------------------------------------------------------------------------------

    private Vec3 frente() { return Vec3.directionFromRotation(0, getYRot()); }
    public Vec3 punta() { return position().add(frente().scale(PUNTA)); }

    /** Se alza entera sobre uno y se deja caer. */
    public boolean alzarse(ServerPlayer sobre) {
        if (accion() != Accion.NINGUNA) return false;
        setTarget(sobre);
        iniciar(Accion.CARGA);
        playSound(SoundEvents.PHANTOM_AMBIENT, 2, 0.4F);
        return true;
    }

    private void caer() {
        Vec3 u = frente();
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.6F);
        playSound(SoundEvents.GLASS_BREAK, 1.8F, 0.5F);
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(PUNTA + 3), j -> j.isAlive() && !j.isSpectator())) {
            Vec3 v = j.position().subtract(position());
            double largo = v.x * u.x + v.z * u.z, lado = Math.abs(v.x * u.z - v.z * u.x);
            if (largo < 0.5 || largo > PUNTA + 1.8 || lado > (largo > PUNTA - 2 ? 2 : 1.3) || Math.abs(v.y) > 3 || j instanceof ServerPlayer s && (Caidos.caido(s) || Combate.esquivando(s))) continue;
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.35F);
        }
        if (level() instanceof net.minecraft.server.level.ServerLevel n) {
            Efecto.en(n, Efecto.Clase.HIELO_ROTO, punta().add(0, 0.4, 0), 1.2F);
            Efecto.en(n, Efecto.Clase.PISOTON, punta(), 1.4F);
        }
        iniciar(Accion.ESCRIBIR);
    }

    /** Deja lo que le esté marcando la pelea. */
    public void soltarse() {
        sujetar(false);
        if (accion() == Accion.CARGA || clavada() || batiendo()) iniciar(Accion.NINGUNA);
    }

    public boolean batir() {
        if (accion() != Accion.NINGUNA) return false;
        iniciar(Accion.DISPUTAR);
        playSound(SoundEvents.ELYTRA_FLYING, 0.8F, 0.6F);
        return true;
    }

    /** Agotada: se viene abajo abierta del todo. */
    public void desplomarse() {
        if (!isAlive() || accion() == Accion.REMATADO || accion() == Accion.RENDIDO) return;
        sujetar(false);
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * 2, true);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.8F);
    }

    // --- Ataques --------------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 26; case ATAQUE_DOBLE -> DOS[0]; case ATAQUE_LARGO -> 30; case CARGA -> CAE; default -> 40; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 48; case ATAQUE_DOBLE -> 68; case ATAQUE_LARGO -> 54; case CARGA -> CAE + 4; default -> 66; }; }

    /** Al alzarse, el aviso llega hasta que deja de apuntar: desde ahí ya se sabe dónde cae. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : a == Accion.CARGA ? MIRA : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 5.2 && distancia < 7.6) return Accion.ATAQUE_LARGO;
        if (distancia > 5.2) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t == 8) playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.8F, 1.2F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.8F);
                golpear(5.4F, 130, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, t == DOS[0] ? 1 : 0.7F);
                golpear(5.4F, 140, 0.75F);
            }
            // el hueso de la punta, de frente
            case ATAQUE_LARGO -> {
                if (t == 8) playSound(SoundEvents.BONE_BLOCK_HIT, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.6F);
                golpear(7.6F, 24, 1.15F);
            }
            // una vuelta entera a ras de suelo
            case ATAQUE_IMPARABLE -> {
                if (t == 10) playSound(SoundEvents.PHANTOM_AMBIENT, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(5.6F, 1.35F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.7F);
            }
            case CARGA -> { if (t == CAE) caer(); }
            default -> { }
        }
    }

    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.HIELO_ROTO; }
    @Override protected SoundEvent rugido() { return SoundEvents.PHANTOM_DEATH; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PHANTOM_FLAP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
    @Override public float getVoicePitch() { return 0.4F; }
}
