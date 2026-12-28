package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Pesado: una cama que anda sobre brazos ajenos. Con la sábana atrapa a un hermano y lo arrastra a la boca hasta que el otro la golpea;
 * cuando se deja caer con todo su peso, tarda en levantarse y le duele más.
 */
public class Lecho extends EnemigoAbismo {
    public static final int TICKS_ARROPAR = 64;
    private static final int LATIGAZO = 28, DESPLOME = 32, MORDISCO = 14, PRISA_POR_GOLPE = 8, ESPERA_SABANA = 150;
    private static final float DANO_TENDIDO = 1.4F, AGUANTE_SOLTAR = 26;
    private static final double LARGO = 5.6, BOCA = 1.9;

    private ServerPlayer presa;
    private int sujetando, proximaSabana = 50;

    public Lecho(EntityType<? extends Lecho> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 130)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 72; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 22 : a == Accion.ATAQUE_LARGO ? LATIGAZO : DESPLOME; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 42 : a == Accion.ATAQUE_LARGO ? 50 : 72; }
    @Override public int ticksMuerte() { return 50; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.4; }
    @Override protected boolean agarra(Accion a) { return a == Accion.ATAQUE_LARGO; }

    /** Desplomado: las manos no le hacen pie todavía. */
    public boolean tendido() { return accion() == Accion.ATAQUE_IMPARABLE && tiempoAccion() > DESPLOME && tiempoAccion() < 62; }

    @Override public float factorDano(Movimiento golpe, Player j) { return tendido() ? DANO_TENDIDO : 1; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.6 && distancia < LARGO && proximaSabana <= 0 && getTarget() instanceof Player j && !Rastrero.sujeto(j) && random.nextInt(4) == 0) {
            proximaSabana = Math.round(ESPERA_SABANA * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.2) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE_IMPARABLE && t == 6) playSound(SoundEvents.CHEST_OPEN, 1.6F, 0.4F);
        if (a == Accion.ATAQUE_LARGO && t == 4) playSound(SoundEvents.WOOL_BREAK, 1.6F, 0.5F);
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.5F);
            golpear(3.3F, 130, 1);
        } else if (a == Accion.ATAQUE_LARGO) {
            playSound(SoundEvents.LEASH_KNOT_BREAK, 1.6F, 0.5F);
            atrapar();
        } else {
            golpear(3.5F, 360, 1.6F);
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
            playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.6F, 0.6F);
            if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.3F);
        }
    }

    private void atrapar() {
        ServerPlayer j = level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(LARGO), x -> x.isAlive() && !x.isSpectator() && Combate.alAlcance(this, x, (float) LARGO, 50))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (j == null || !j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F)) return;
        // cubrirse basta para que no lo envuelva
        if (!j.isAlive() || Caidos.caido(j) || Combate.movimiento(j) == Movimiento.BLOQUEO || accion() != Accion.ATAQUE_LARGO || Rastrero.sujeto(j)) return;
        presa = j;
        sujetando = 0;
        Rastrero.sujetar(j);
        Vec3 d = position().subtract(j.position()).multiply(1, 0, 1);
        Vec3 v = d.normalize().scale(Math.max(0, d.length() - BOCA) / 3.4);
        j.setDeltaMovement(v.x, 0.22, v.z);
        j.hurtMarked = true;
        iniciar(Accion.AGARRAR);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.AGARRAR || presa == null) return;
        mirar(presa, 20);
        if (++sujetando >= TICKS_ARROPAR) {
            soltar();
            return;
        }
        if (t % MORDISCO != 0) return;
        presa.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.16F);
        playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.6F, 0.7F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (proximaSabana > 0) proximaSabana--;
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 9 == 0) playSound(SoundEvents.LADDER_STEP, 0.9F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (presa != null && (accion() != Accion.AGARRAR || !isAlive() || !presa.isAlive() || presa.isRemoved() || Caidos.caido(presa) || distanceToSqr(presa) > 49)) soltar();
    }

    private void soltar() {
        if (presa == null) return;
        Rastrero.soltar(presa);
        presa = null;
        if (isAlive() && accion() == Accion.AGARRAR) iniciar(Accion.TAMBALEO);
    }

    /** Un golpe del otro hermano lo obliga a soltar la presa y lo deja tocado; los de dentro solo lo acortan. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, dano)) return false;
        if (presa == null) return true;
        if (fuente.getEntity() == presa) sujetando += PRISA_POR_GOLPE;
        else if (fuente.getEntity() instanceof Player) {
            soltar();
            playSound(SoundEvents.WOOL_BREAK, 1.6F, 0.8F);
            if (isAlive()) perderAguante(AGUANTE_SOLTAR, true);
        }
        return true;
    }

    @Override
    public void die(DamageSource fuente) {
        soltar();
        super.die(fuente);
    }

    @Override
    public void remove(RemovalReason motivo) {
        soltar();
        super.remove(motivo);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHEST_LOCKED; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WOOD_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR; }
    @Override public float getVoicePitch() { return 0.55F; }
}
