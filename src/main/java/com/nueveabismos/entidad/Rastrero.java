package com.nueveabismos.entidad;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Media alma que se arrastra deprisa y se agarra a las piernas. El otro hermano lo suelta de un golpe; solo, hay que aguantar un momento. */
public class Rastrero extends EnemigoAbismo {
    public static final int TICKS_AGARRE = 40;
    private static final int SALTO = 10, CAIDA = 18, MORDISCO = 12, PRISA_POR_GOLPE = 10;
    private static final ResourceLocation AGARRE = NueveAbismos.id("agarre");

    private ServerPlayer presa;
    private int sujetando;

    public Rastrero(EntityType<? extends Rastrero> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override protected float aguanteMaximo() { return 16; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 14 : CAIDA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 27 : 36; }
    @Override public int almas() { return Olvidado.ALMAS; }
    @Override protected double seDetieneA() { return 1.5; }

    /** Si alguien lo tiene agarrado. Vale en los dos lados: el freno viaja con los atributos del jugador. */
    public static boolean sujeto(Player j) { return j.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(AGARRE); }

    public static void sujetar(ServerPlayer j) {
        for (var x : List.of(j.getAttribute(Attributes.MOVEMENT_SPEED), j.getAttribute(Attributes.JUMP_STRENGTH)))
            x.addOrUpdateTransientModifier(new AttributeModifier(AGARRE, -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    public static void soltar(ServerPlayer j) {
        j.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(AGARRE);
        j.getAttribute(Attributes.JUMP_STRENGTH).removeModifier(AGARRE);
    }

    @Override protected boolean agarra(Accion a) { return a == Accion.ATAQUE_LARGO; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < 1.9) return Accion.ATAQUE;
        return distancia > 2.4 && distancia < 5.2 && onGround() && getTarget() instanceof Player j && !sujeto(j) && random.nextInt(5) == 0 ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE) {
            if (t == ticksAviso(a)) {
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.3F);
                golpear(1.7F, 120, 1);
            }
            return;
        }
        if (t == 2) playSound(SoundEvents.VEX_CHARGE, 0.8F, 0.6F);
        if (t == SALTO && getTarget() != null) {
            // lo justo para caer sobre sus piernas cuando se cierra el anillo
            double falta = Math.max(0, distanceTo(getTarget()) - 0.9);
            avanzar(Math.min(1.15, falta / 3.9));
            setDeltaMovement(getDeltaMovement().add(0, 0.3, 0));
            hasImpulse = true;
        }
        if (t == CAIDA) agarrar();
    }

    private void agarrar() {
        for (ServerPlayer j : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(1.6), j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, 1.4F, 130))) {
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE))) continue;
            // la guardia no evita el golpe, pero sí que se agarre
            if (!j.isAlive() || Caidos.caido(j) || Combate.movimiento(j) == Movimiento.BLOQUEO || accion() != Accion.ATAQUE_LARGO || sujeto(j)) continue;
            presa = j;
            sujetando = 0;
            sujetar(j);
            j.setDeltaMovement(Vec3.ZERO);
            j.hurtMarked = true;
            iniciar(Accion.AGARRAR);
            playSound(SoundEvents.CHAIN_PLACE, 1, 0.6F);
            return;
        }
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.AGARRAR || presa == null) return;
        Vec3 d = position().subtract(presa.position()).multiply(1, 0, 1);
        Vec3 p = presa.position().add((d.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, presa.getYRot()) : d.normalize()).scale(0.75));
        setPos(p.x, presa.getY(), p.z);
        setDeltaMovement(Vec3.ZERO);
        mirar(presa, 180);
        if (++sujetando >= TICKS_AGARRE) {
            iniciar(Accion.TAMBALEO);
            return;
        }
        if (t % MORDISCO == 0) {
            presa.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.3F);
            playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.4F, 1.8F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (presa != null && (accion() != Accion.AGARRAR || !isAlive() || !presa.isAlive() || presa.isRemoved() || Caidos.caido(presa) || distanceToSqr(presa) > 9)) soltar();
    }

    private void soltar() {
        if (presa == null) return;
        soltar(presa);
        presa = null;
        if (isAlive() && accion() == Accion.AGARRAR) iniciar(Accion.TAMBALEO);
    }

    /** El otro hermano se lo quita de encima con cualquier golpe; los del agarrado solo lo acortan. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, dano)) return false;
        if (presa == null) return true;
        if (fuente.getEntity() == presa) sujetando += PRISA_POR_GOLPE;
        else if (fuente.getEntity() instanceof Player) {
            soltar();
            if (isAlive()) iniciar(Accion.DERRIBADO);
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

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SKELETON_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.8F; }
}
