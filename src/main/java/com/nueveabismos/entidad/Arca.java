package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
 * Pesado: cerrada, casi nada la hiere. Se abre para escupir oro o para tragarse el que haya suelto, que la cura; también un parry, o unos cuantos golpes
 * fuertes seguidos, le hacen saltar la tapa. Abierta le duele todo más.
 */
public class Arca extends EnemigoAbismo {
    public static final int FORCEJEOS = 4, ABIERTA_A_GOLPES = 90, TICKS_TRAGAR = 60;
    public static final float CERRADA = 0.25F, DESTAPADA = 1.5F;
    private static final int CANDADO = 24, SALTO = 22, CAIDA = 34, ESCUPE = 30, ABRE = 14, ESPERA_ORO = 150, OLVIDA = 80;
    private static final float ALCANCE_ORO = 7;
    private static final double RECOGE = 9;
    private static final EntityDataAccessor<Boolean> ABIERTA = SynchedEntityData.defineId(Arca.class, EntityDataSerializers.BOOLEAN);

    private int abierta, forcejeo, ultimoForcejeo, proximoOro = 80;
    /** Cuánto falta para que vuelva a tragar. */
    private int saciada;

    public Arca(EntityType<? extends Arca> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.MOVEMENT_SPEED, 0.19)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTA, false);
    }

    public boolean abierta() { return entityData.get(ABIERTA) || indefenso(); }

    @Override public boolean esPesado() { return true; }
    @Override protected float aguanteMaximo() { return 70; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? CANDADO : a == Accion.ATAQUE_LARGO ? ESCUPE : CAIDA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 44 : a == Accion.ATAQUE_LARGO ? 60 : 64; }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 20; }
    @Override public float danoRemate() { return getMaxHealth() * 0.6F; }
    @Override protected double seDetieneA() { return 2.3; }
    @Override protected boolean dejaCuerpo() { return false; }

    // --- La tapa -------------------------------------------------------------------------------

    @Override public boolean cubierto(Player j) { return !abierta(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (indefenso()) return 1;
        if (abierta()) return DESTAPADA;
        if (golpe.esFuerte()) forcejear();
        // el golpe que la abre ya entra
        return abierta() ? DESTAPADA : CERRADA;
    }

    private void forcejear() {
        if (level().isClientSide) return;
        if (tickCount - ultimoForcejeo > OLVIDA) forcejeo = 0;
        ultimoForcejeo = tickCount;
        playSound(SoundEvents.CHEST_LOCKED, 1.6F, 0.7F + forcejeo * 0.15F);
        if (++forcejeo >= FORCEJEOS) destapar(ABIERTA_A_GOLPES);
    }

    public void destapar(int ticks) {
        forcejeo = 0;
        abierta = Math.max(abierta, ticks);
        if (entityData.get(ABIERTA)) return;
        entityData.set(ABIERTA, true);
        playSound(SoundEvents.CHEST_OPEN, 2, 0.5F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.LUZ, position().add(0, 2, 0), 14);
    }

    private void tapar() {
        abierta = 0;
        entityData.set(ABIERTA, false);
        playSound(SoundEvents.CHEST_CLOSE, 2, 0.5F);
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        if (isAlive() && accion() != Accion.REMATADO && accion() != Accion.RENDIDO) destapar(ABIERTA_A_GOLPES);
    }

    // --- Lo que hace ---------------------------------------------------------------------------

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.6 && distancia < ALCANCE_ORO - 0.8 && proximoOro <= 0) {
            proximoOro = Math.round(ESPERA_ORO * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.1) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
        if (a == Accion.ATAQUE_LARGO && t == ABRE) destapar(ticksAtaque(a) - ABRE + 10);
        if (a == Accion.ATAQUE_IMPARABLE && t == SALTO && onGround()) {
            avanzar(0.25);
            setDeltaMovement(getDeltaMovement().add(0, 0.5, 0));
            hasImpulse = true;
        }
        if (t != ticksAviso(a) || !(level() instanceof ServerLevel n)) return;
        switch (a) {
            case ATAQUE -> {
                playSound(SoundEvents.ANVIL_LAND, 0.8F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), 2.9F, 120);
                golpear(2.9F, 120, 1.1F);
            }
            case ATAQUE_LARGO -> {
                playSound(SoundEvents.CHAIN_FALL, 2, 1.2F);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 1.5F);
                Efecto.sobre(this, Efecto.Clase.ESCUPIDO, getYRot(), ALCANCE_ORO, 0);
                for (Player j : n.players()) if (!j.isSpectator() && Combate.alAlcance(this, j, ALCANCE_ORO, 56) && hasLineOfSight(j))
                    j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                // lo que ha escupido se queda en el suelo, para quien lo quiera
                Vec3 p = position().add(Vec3.directionFromRotation(0, getYRot()).scale(4));
                if (!n.noCollision(getBoundingBox().move(p.subtract(position())).move(0, -1, 0)) && n.noCollision(getBoundingBox().deflate(0.5, 0, 0.5).move(p.subtract(position())).move(0, 0.1, 0)))
                    Calderilla.soltar(n, p, 1);
            }
            default -> {
                golpear(3.6F, 360, 1.6F);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.6F);
                Efecto.en(n, Efecto.Clase.PISOTON, position(), 1.3F);
            }
        }
    }

    /** Aspira las monedas sueltas: hay que quitárselas de delante o aprovechar que está abierta. */
    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        List<Calderilla> sueltas = Calderilla.sueltas(this, RECOGE);
        if (t % 8 == 0) playSound(SoundEvents.BREEZE_INHALE, 1.2F, 0.5F);
        Set<Integer> dentro = new HashSet<>();
        for (Calderilla c : sueltas) {
            Vec3 d = position().add(0, t > 25 ? 1.2 : 0, 0).subtract(c.position());
            if (d.horizontalDistance() < 1.4) dentro.add(c.getId());
            else if (t > 10) c.setPos(c.position().add(d.normalize().scale(0.24)));
        }
        for (Calderilla c : sueltas) if (dentro.contains(c.getId())) {
            heal(getMaxHealth() * 0.07F * c.monto());
            c.discard();
            playSound(SoundEvents.CHAIN_FALL, 1.4F, 1.4F);
            Efecto.sobre(this, Efecto.Clase.CURA, 1);
        }
        if (t >= TICKS_TRAGAR || t > 14 && sueltas.isEmpty()) iniciar(Accion.NINGUNA);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (proximoOro > 0) proximoOro--;
        if (saciada > 0) saciada--;
        if (abierta > 0 && --abierta == 0) tapar();
        if (accion() == Accion.NINGUNA && saciada == 0 && tickCount % 10 == 0 && onGround() && getHealth() < getMaxHealth() && !Calderilla.sueltas(this, RECOGE).isEmpty()) {
            saciada = Math.round(220 * dificultad().espera);
            iniciar(Accion.CONJURAR);
            destapar(TICKS_TRAGAR + 14);
        }
        if (accion() == Accion.NINGUNA && getDeltaMovement().horizontalDistanceSqr() > 0.002 && tickCount % 11 == 0) playSound(SoundEvents.CHAIN_STEP, 1.2F, 0.6F);
    }

    @Override
    public void die(DamageSource fuente) {
        boolean vivo = !dead;
        super.die(fuente);
        if (vivo && dead && level() instanceof ServerLevel n) Calderilla.soltar(n, position(), Calderilla.TOPE);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHEST_LOCKED; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return abierta() ? SoundEvents.IRON_GOLEM_HURT : SoundEvents.SHIELD_BLOCK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}
