package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Élite: cuando va perdiendo se arrodilla ante quien le pega y pide perdón. Es mentira. Si ese le pega, le da la espalda o espera demasiado, desaparece y lo
 * apuñala por detrás; pero el cuchillo lo tiene a la espalda, y quien le dé por ahí lo deja sin nada que hacer.
 */
public class Judas extends EnemigoAbismo {
    public static final int RUEGA = 100, PUNAL = 24;
    /** A qué parte de la vida se arrodilla, cada vez una. */
    private static final float[] SE_RINDE = {0.7F, 0.38F};
    private static final int TAJO = 17, CONFIA = 30;
    private static final int[] DOS = {15, 28};
    private static final float DE_FRENTE = 0.1F, POR_DETRAS = 2;
    private static final double[] RONDA = {3.4, 4.6}, RONDA_LARGA = {5, 6.4};

    private int veces;
    private ServerPlayer presa;
    /** Ese mismo golpe no le corta la puñalada a la que da pie. */
    private int salto = -100;

    public Judas(EntityType<? extends Judas> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 100)
                .add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.ATTACK_DAMAGE, 5.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.FOLLOW_RANGE, 30);
    }

    @Override protected float aguanteMaximo() { return 52; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS[0] : a == Accion.ATAQUE_LARGO ? PUNAL : TAJO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE_DOBLE ? 44 : a == Accion.ATAQUE_LARGO ? 54 : 34; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int ticksMuerte() { return 36; }
    @Override public int almas() { return 12; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }
    @Override protected double[] corro(boolean delante) { return delante ? RONDA : RONDA_LARGA; }

    public boolean rogando() { return accion() == Accion.CONJURAR; }

    /** La puñalada no la elige: solo sale de su mentira. */
    @Override public Accion elegirAtaque(double distancia) { return distancia > 2.7 ? null : random.nextInt(5) < 2 ? Accion.ATAQUE : Accion.ATAQUE_DOBLE; }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE_LARGO) {
            if (t == PUNAL - 9) playSound(SoundEvents.TRIDENT_RETURN, 1.2F, 1.6F);
            if (t == PUNAL - 3) avanzar(0.4);
            if (t != PUNAL) return;
            playSound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.2F);
            if (golpear(2.7F, 90, 1.6F)) {
                heal(getMaxHealth() * 0.08F);
                playSound(SoundEvents.WITCH_CELEBRATE, 1.4F, 0.7F);
            }
            return;
        }
        if (t == 3) playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.8F);
        if (a == Accion.ATAQUE_DOBLE && t == DOS[1] - 4) avanzar(0.3);
        for (int g : golpes(a)) if (t == g) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 1.4F);
            golpear(2.7F, 100, a == Accion.ATAQUE ? 1 : 0.75F);
        }
    }

    // --- La mentira -------------------------------------------------------------------------------

    /** Si le da la espalda a ese, medido hacia donde mira el cuerpo. Vale en los dos lados. */
    private boolean porDetras(Player j) {
        float a = (float) (Mth.atan2(j.getZ() - getZ(), j.getX() - getX()) * Mth.RAD_TO_DEG) - 90;
        return Mth.degreesDifferenceAbs(getYRot(), a) > 100;
    }

    /** Así se ve que de frente no sirve de nada. */
    @Override public boolean cubierto(Player j) { return j != null && rogando() && !porDetras(j); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (level().isClientSide || !(fuente.getEntity() instanceof ServerPlayer j) || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(fuente, dano);
        if (rogando()) {
            boolean detras = porDetras(j);
            if (!super.hurt(fuente, dano * (detras ? POR_DETRAS : DE_FRENTE)) || !isAlive()) return true;
            if (detras) descubrir();
            else traicionar(j);
            return true;
        }
        if (!super.hurt(fuente, dano)) return false;
        if (isAlive() && veces < SE_RINDE.length && getHealth() < getMaxHealth() * SE_RINDE[veces] && !indefenso() && !surgiendo() && accion() != Accion.LANZADO
                && accion() != Accion.ENRAIZADO && onGround()) rogar(j);
        return true;
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { if (tickCount != salto && !rogando()) super.perderAguante(cantidad, fuerte); }

    @Override
    public void reaccionar(com.nueveabismos.combate.Movimiento.Reaccion r, Player j) { if (tickCount != salto && !rogando()) super.reaccionar(r, j); }

    /** Suplica ante ese hermano. Ya no se gira más que un poco: al otro le deja la espalda. */
    public void rogar(ServerPlayer j) {
        veces++;
        presa = j;
        salto = tickCount;
        setDeltaMovement(Vec3.ZERO);
        mirar(j, 180);
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.CHAIN_FALL, 1.4F, 1.4F);
        playSound(SoundEvents.VILLAGER_HURT, 1.4F, 0.7F);
        avisar("", ".otro");
    }

    private void descubrir() {
        playSound(SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 1.4F);
        playSound(SoundEvents.WITCH_HURT, 1.6F, 0.7F);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 0.9F);
        iniciar(Accion.NINGUNA);
        super.perderAguante(aguanteMaximo() * 2, true);
        salto = tickCount;
        avisar(".bien", ".bien");
        presa = null;
    }

    /** Se deshace en nieve y aparece detrás. */
    private void traicionar(ServerPlayer j) {
        presa = j;
        salto = tickCount;
        setTarget(j);
        if (level() instanceof ServerLevel n) {
            Efecto.en(n, Efecto.Clase.HIELO_ROTO, getBoundingBox().getCenter(), 0.8F);
            Vec3 p = espalda(j);
            if (p != null) {
                getNavigation().stop();
                moveTo(p.x, p.y, p.z, getYRot(), 0);
                Efecto.en(n, Efecto.Clase.HIELO_ROTO, getBoundingBox().getCenter(), 0.5F);
            }
            mirar(j, 180);
            Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, PUNAL);
        }
        playSound(SoundEvents.WITCH_AMBIENT, 1.6F, 1.3F);
        iniciar(Accion.ATAQUE_LARGO);
        avisar(".detras", ".detras.otro");
    }

    /** Un sitio firme y libre justo detrás de él, o null. */
    private Vec3 espalda(ServerPlayer j) {
        Vec3 atras = Vec3.directionFromRotation(0, Paquetes.vista(j)).scale(-1);
        for (double lejos : new double[] {1.9, 1.5, 1.2}) for (float giro : new float[] {0, 0.6F, -0.6F}) for (double y : new double[] {0, 1, -1}) {
            Vec3 p = j.position().add(atras.yRot(giro).scale(lejos)).add(0, y, 0);
            AABB c = getDimensions(getPose()).makeBoundingBox(p);
            if (level().noCollision(this, c) && !level().noCollision(this, c.move(0, -0.6, 0))) return p;
        }
        return null;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        // sin nadie delante solo hace el gesto
        if (presa == null && t < RUEGA) return;
        if (presa == null || !presa.isAlive() || presa.isRemoved() || Caidos.caido(presa) || presa.distanceToSqr(this) > 24 * 24) {
            iniciar(Accion.NINGUNA);
            return;
        }
        if (t % 22 == 10) playSound(SoundEvents.VILLAGER_NO, 1.2F, 0.7F);
        if (t % 40 == 0) avisar("", ".otro");
        // en cuanto se fía y se vuelve, o cuando se cansa de esperar
        double x = getX() - presa.getX(), z = getZ() - presa.getZ();
        float hacia = (float) (Mth.atan2(z, x) * Mth.RAD_TO_DEG) - 90;
        if (t >= RUEGA || t > CONFIA && Mth.degreesDifferenceAbs(Paquetes.vista(presa), hacia) > 100) traicionar(presa);
    }

    private void avisar(String aEse, String alOtro) {
        if (level() instanceof ServerLevel n) for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.distanceToSqr(this) < 28 * 28)
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.judas" + (j == presa ? aEse : alOtro)), true);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.65F; }
}
