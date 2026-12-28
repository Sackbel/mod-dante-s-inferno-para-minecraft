package com.nueveabismos.entidad;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Combate;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Se queda lejos y lanza pedazos de lápida, que un parry devuelve. De cerca solo sabe apartarte de un empujón. */
public class Cantero extends EnemigoAbismo {
    /** Tick en el que suelta la piedra. */
    public static final int SUELTA = 22;
    private static final double[] CORRO = {7, 11};
    private static final double CERCA = 2.4, LEJOS = 15;

    public Cantero(EntityType<? extends Cantero> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.FOLLOW_RANGE, 28);
    }

    @Override protected float aguanteMaximo() { return 24; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 16 : SUELTA; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 32 : 40; }
    @Override public int almas() { return Olvidado.ALMAS; }
    @Override protected double[] corro(boolean delante) { return CORRO; }
    @Override protected double seDetieneA() { return CORRO[0]; }
    @Override protected boolean seLanza(double d) { return d < CERCA || d > 4.5; }

    /** El anillo de la pedrada va en la propia piedra. */
    @Override public int proximoGolpe() { return accion() == Accion.ATAQUE_LARGO ? -1 : super.proximoGolpe(); }

    @Override
    protected int[] llegadas(Accion a) {
        if (a != Accion.ATAQUE_LARGO || getTarget() == null) return super.llegadas(a);
        return new int[] {SUELTA + (int) (distanceTo(getTarget()) / Piedra.VELOCIDAD)};
    }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia < CERCA) return Accion.ATAQUE;
        return distancia > 4.5 && distancia < LEJOS ? Accion.ATAQUE_LARGO : null;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE) {
            if (t != ticksAviso(a)) return;
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, 0.7F);
            for (Player o : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(3), o -> Combate.alAlcance(this, o, 2.3F, 130))) {
                if (o.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.75F)) o.knockback(1, getX() - o.getX(), getZ() - o.getZ());
            }
            return;
        }
        LivingEntity o = getTarget();
        if (t < SUELTA - 1 && o != null) mirar(o, 25);
        if (t == 4) playSound(SoundEvents.GRINDSTONE_USE, 0.7F, 0.6F);
        if (t != SUELTA || o == null) return;
        Piedra p = Registros.PIEDRA.get().create(level());
        if (p == null) return;
        Vec3 frente = Vec3.directionFromRotation(0, getYRot());
        p.lanzar(this, position().add(frente.scale(0.7)).add(0, 1.55, 0), o, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        level().addFreshEntity(p);
        playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1, 0.5F);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DEEPSLATE_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DEEPSLATE_BREAK; }
}
