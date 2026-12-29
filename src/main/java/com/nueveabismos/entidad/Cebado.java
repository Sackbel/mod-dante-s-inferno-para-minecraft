package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado: la barriga se come los golpes, así que uno lo entretiene y el otro le da por la espalda. Al quedarse sin vida se hincha y revienta;
 * hasta entonces, cada golpe lo echa a rodar, y conviene que sea hacia los suyos.
 */
public class Cebado extends EnemigoAbismo {
    public static final int TICKS_HINCHAR = 64;
    public static final float RADIO = 4.2F, DANO_REVENTON = 45;
    private static final int PANZAZO = 24, SALTO = 22, SENTADA = 34, ARCADA = 28, ESPERA_ARCADA = 140;
    private static final float DE_FRENTE = 0.6F, POR_DETRAS = 1.3F, ALCANCE_ARCADA = 6.5F;

    private int mecha = TICKS_HINCHAR;
    private boolean hinchado, reventado;
    private int proximaArcada = 60;
    private Vec3 empujon;
    private ServerPlayer ultimo;

    public Cebado(EntityType<? extends Cebado> tipo, Level nivel) {
        super(tipo, nivel);
        limitar(1);
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Lo que tarda en reventar, si no es lo de siempre. */
    public void mecha(int ticks) { mecha = ticks; }
    public boolean hinchado() { return accion() == Accion.CAMBIAR; }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 70; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? PANZAZO : a == Accion.ATAQUE_LARGO ? ARCADA : SENTADA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 44 : a == Accion.ATAQUE_LARGO ? 54 : 66; }
    @Override public int ticksMuerte() { return 36; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.3; }
    /** De él no queda nada que comerse. */
    @Override protected boolean dejaCuerpo() { return false; }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (indefenso()) return 1;
        Vec3 d = j.position().subtract(position()).multiply(1, 0, 1).normalize();
        double k = d.dot(Vec3.directionFromRotation(0, yBodyRot));
        return k > 0.25 ? DE_FRENTE : k < -0.25 ? POR_DETRAS : 1;
    }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.6 && distancia < ALCANCE_ARCADA - 0.8 && proximaArcada <= 0) {
            proximaArcada = Math.round(ESPERA_ARCADA * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(a == Accion.ATAQUE_LARGO ? SoundEvents.PLAYER_BURP : SoundEvents.RAVAGER_AMBIENT, 1.4F, a == Accion.ATAQUE_LARGO ? 0.4F : 0.8F);
        if (a == Accion.ATAQUE_IMPARABLE && t == SALTO && onGround()) {
            avanzar(0.25);
            setDeltaMovement(getDeltaMovement().add(0, 0.62, 0));
            hasImpulse = true;
        }
        if (a == Accion.ATAQUE && t == PANZAZO - 2) avanzar(0.45);
        if (t != ticksAviso(a) || !(level() instanceof ServerLevel n)) return;
        switch (a) {
            case ATAQUE -> {
                playSound(SoundEvents.SLIME_ATTACK, 1.6F, 0.4F);
                golpear(2.9F, 130, 1);
            }
            case ATAQUE_LARGO -> {
                playSound(SoundEvents.LLAMA_SPIT, 1.8F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.VOMITO, getYRot(), ALCANCE_ARCADA, 0);
                for (Player j : n.players()) if (Combate.alAlcance(this, j, ALCANCE_ARCADA, 60) && hasLineOfSight(j)
                        && j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.6F))
                    j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false));
            }
            default -> {
                golpear(3.6F, 360, 1.6F);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
                Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.3F);
            }
        }
    }

    // --- Lo que lleva dentro ---------------------------------------------------------------------

    /** Una vez que empieza a hincharse, nada lo para. */
    @Override public void iniciar(Accion a) { if (!hinchado || a == Accion.CAMBIAR) super.iniciar(a); }
    @Override public void perderAguante(float cantidad, boolean fuerte) { if (!hinchado) super.perderAguante(cantidad, fuerte); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, dano) || reventado) return isDeadOrDying();
        if (fuente.getEntity() instanceof ServerPlayer j) {
            ultimo = j;
            // se aplica en su propio tick: los golpes le devuelven la velocidad que llevaba
            if (hinchado) empujon = position().subtract(j.position()).multiply(1, 0, 1).normalize().scale(1.25).add(0, 0.28, 0);
        }
        if (!hinchado && isAlive() && getHealth() <= 1) hinchar();
        return true;
    }

    private void hinchar() {
        iniciar(Accion.CAMBIAR);
        hinchado = true;
        playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 2, 0.4F);
        Efecto.sobre(this, Efecto.Clase.HINCHADO, 0, RADIO, mecha);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CAMBIAR) return;
        if (empujon != null) {
            setDeltaMovement(empujon);
            hasImpulse = true;
            empujon = null;
            playSound(SoundEvents.SLIME_BLOCK_FALL, 1.6F, 0.6F);
        }
        if (t % Math.max(4, 14 - t / 6) == 0) playSound(SoundEvents.SLIME_SQUISH, 1.4F, 0.5F + t * 0.014F);
        if (t >= mecha) reventar();
    }

    private void reventar() {
        if (!(level() instanceof ServerLevel n)) return;
        reventado = true;
        Efecto.sobre(this, Efecto.Clase.REVENTON, RADIO);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.8F);
        playSound(SoundEvents.SLIME_DEATH, 2, 0.4F);
        ServerPlayer j = ultimo != null && !ultimo.isRemoved() ? ultimo : n.getNearestPlayer(this, 64) instanceof ServerPlayer x ? x : null;
        for (ServerPlayer o : n.players()) if (alcanza(o) && !o.isSpectator() && !Caidos.caido(o) && !Combate.esquivando(o))
            o.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F);
        for (EnemigoAbismo e : n.getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(RADIO), e -> e != this && e.isAlive() && alcanza(e))) {
            e.invulnerableTime = 0;
            if (!e.hurt(j != null ? damageSources().playerAttack(j) : damageSources().generic(), DANO_REVENTON) || !e.isAlive()) continue;
            e.perderAguante(40, true);
            e.derribar();
        }
        if (j != null) vencer(j);
        else {
            limitar(0);
            invulnerableTime = 0;
            super.hurt(damageSources().generic(), getMaxHealth() * 100);
        }
    }

    private boolean alcanza(net.minecraft.world.entity.Entity o) {
        return o.position().subtract(position()).horizontalDistance() - o.getBbWidth() / 2 < RADIO && Math.abs(o.getY() - getY()) < 3;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (proximaArcada > 0) proximaArcada--;
        // algo que no es un golpe también puede dejarlo sin vida
        if (!hinchado && isAlive() && getHealth() <= 1) hinchar();
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 11 == 0) playSound(SoundEvents.SLIME_SQUISH_SMALL, 0.9F, 0.4F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PIGLIN_BRUTE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PIGLIN_BRUTE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
