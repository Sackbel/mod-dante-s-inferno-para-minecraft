package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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

/**
 * Ligero con el hielo por armadura: casi no le entra nada hasta que un golpe fuerte o un parry se lo parte, y al saltar parte también el de los que tenga al
 * lado, uno detrás de otro. Si lo dejan en paz un buen rato, se le vuelve a cuajar. Su estocada deja a los hermanos ateridos.
 */
public class Gelido extends EnemigoAbismo {
    public static final float CON_HIELO = 0.35F, SIN_HIELO = 1.2F;
    /** Ticks sin que nadie lo toque para que se le rehaga, y lo que tarda en pasar de uno a otro cuando se parte. */
    public static final int CUAJA = 220, SALTO = 5;
    public static final double JUNTO = 3.2;
    private static final int TAJO = 18, ESTOCADA = 25, CRUJE = 40;
    private static final float ESQUIRLAS = 5;
    private static final EntityDataAccessor<Boolean> HELADO = SynchedEntityData.defineId(Gelido.class, EntityDataSerializers.BOOLEAN);

    /** Para que le salte el hielo por el del vecino, y desde cuándo está sin que lo toquen. */
    private int porPartir, quieto;
    private int partido = -100;
    private Player culpable;

    public Gelido(EntityType<? extends Gelido> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 48)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 4.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(HELADO, true);
    }

    public boolean helado() { return entityData.get(HELADO); }

    @Override protected float aguanteMaximo() { return 30; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE_LARGO ? ESTOCADA : TAJO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE_LARGO ? 46 : 36; }
    @Override public int almas() { return 7; }
    @Override protected boolean dejaCuerpo() { return false; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.6) return null;
        return distancia > 2.5 || random.nextInt(3) == 0 ? Accion.ATAQUE_LARGO : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 3) playSound(a == Accion.ATAQUE ? SoundEvents.ARMOR_EQUIP_CHAIN.value() : SoundEvents.ARMOR_EQUIP_IRON.value(), 1.3F, 0.6F);
        if (a == Accion.ATAQUE_LARGO && t == ESTOCADA - 3) avanzar(0.5);
        if (t != ticksAviso(a)) return;
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, a == Accion.ATAQUE ? 0.8F : 1.3F);
        if (a == Accion.ATAQUE) {
            golpear(2.8F, 110, 1);
            return;
        }
        for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(4.4), j -> j.isAlive() && !j.isSpectator() && Combate.alAlcance(this, j, 3.4F, 50))) {
            if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.1F)) continue;
            j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, false));
            playSound(SoundEvents.PLAYER_HURT_FREEZE, 1, 0.9F);
        }
    }

    // --- El hielo ---------------------------------------------------------------------------------

    /** Vale en los dos lados: así se ve que el golpe da en el hielo. */
    @Override public boolean cubierto(Player j) { return helado() && !indefenso(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.GLASS_HIT, 1.2F, 0.7F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, !(fuente.getEntity() instanceof Player) ? dano : cubierto(null) ? dano * CON_HIELO : helado() ? dano : dano * SIN_HIELO)) return false;
        quieto = 0;
        return true;
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        boolean tapado = cubierto(null);
        super.perderAguante(tapado ? cantidad * 0.5F : cantidad, fuerte);
        if (tapado && fuerte && !level().isClientSide && isAlive() && !surgiendo()) partir(lastHurtByPlayer);
    }

    /** El golpe que le parte el hielo se gasta en eso: lo tambalea, pero no se lo lleva. */
    @Override
    public void reaccionar(Movimiento.Reaccion r, Player j) { if (tickCount != partido) super.reaccionar(r, j); }

    @Override
    public void sufrirParry(Player j) {
        partir(j);
        super.sufrirParry(j);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        // aturdido, el hielo ya no lo sostiene
        if (a == Accion.ATURDIDO && !level().isClientSide) partir(lastHurtByPlayer);
    }

    public void partir(Player j) {
        if (!helado() || !(level() instanceof ServerLevel n)) return;
        entityData.set(HELADO, false);
        partido = tickCount;
        porPartir = quieto = 0;
        playSound(SoundEvents.GLASS_BREAK, 1.4F, 0.7F);
        Efecto.en(n, Efecto.Clase.HIELO_ROTO, getBoundingBox().getCenter(), 1);
        for (Gelido e : n.getEntitiesOfClass(Gelido.class, getBoundingBox().inflate(JUNTO), e -> e != this && e.isAlive() && e.helado() && !e.surgiendo() && e.porPartir == 0 && e.distanceTo(this) < JUNTO)) {
            e.porPartir = SALTO;
            e.culpable = j;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (porPartir > 0 && --porPartir == 0 && helado()) {
            // se comprueba antes de herirlo: si muere de las esquirlas, la cadena sigue
            Player j = culpable;
            culpable = null;
            partir(j);
            invulnerableTime = 0;
            hurt(j != null && !j.isRemoved() ? damageSources().playerAttack(j) : damageSources().generic(), ESQUIRLAS);
            if (isAlive()) super.perderAguante(6, true);
            return;
        }
        if (helado() || indefenso()) return;
        if (++quieto == CUAJA - CRUJE) playSound(SoundEvents.POWDER_SNOW_STEP, 2, 0.5F);
        if (quieto < CUAJA) return;
        quieto = 0;
        entityData.set(HELADO, true);
        playSound(SoundEvents.GLASS_PLACE, 1.6F, 0.5F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SKELETON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return helado() ? SoundEvents.GLASS_HIT : SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GLASS_BREAK; }
    @Override public float getVoicePitch() { return 0.6F; }
}
