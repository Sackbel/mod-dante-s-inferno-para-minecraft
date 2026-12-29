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

/** Élite: engancha de lejos a un hermano y lo trae hasta el cuchillo. Un golpe del otro parte la cadena; al llegar, el tajo se puede parar. */
public class Trinchante extends EnemigoAbismo {
    public static final int GARFIO = 28, TICKS_ARRASTRE = 44;
    private static final int REMOLINO = 28, PRISA_POR_GOLPE = 6, ESPERA_GARFIO = 130;
    private static final int[] DOS_TAJOS = {16, 32};
    private static final double LARGO = 11, GRUESO = 0.95, LLEGA = 2.3;
    private static final float AGUANTE_SOLTAR = 22;

    private ServerPlayer presa;
    private int arrastrando, proximoGarfio = 40;

    public Trinchante(EntityType<? extends Trinchante> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 76)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override protected float aguanteMaximo() { return 44; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 19 : a == Accion.ATAQUE_DOBLE ? DOS_TAJOS[0] : a == Accion.ATAQUE_LARGO ? GARFIO : REMOLINO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 36 : a == Accion.ATAQUE_DOBLE ? 50 : a == Accion.ATAQUE_LARGO ? 48 : 52; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS_TAJOS : super.golpes(a); }
    @Override protected boolean agarra(Accion a) { return a == Accion.ATAQUE_LARGO; }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < LARGO - 1 && proximoGarfio <= 0 && getTarget() instanceof Player j && !Rastrero.sujeto(j) && hasLineOfSight(j)) {
            proximoGarfio = Math.round(ESPERA_GARFIO * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 2.8) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    /** Con el garfio listo prefiere esperar su turno lejos. */
    @Override protected double[] corro(boolean delante) { return proximoGarfio < 30 ? DE_LEJOS : super.corro(delante); }
    private static final double[] DE_LEJOS = {5.2, 7.4};

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE_LARGO) {
            // voltea la cadena por encima de la cabeza
            if (t < GARFIO && t % 7 == 3) playSound(SoundEvents.CHAIN_PLACE, 1.3F, 0.6F + t * 0.02F);
            if (t == GARFIO) lanzar();
            return;
        }
        if (a == Accion.ATAQUE_IMPARABLE && t == 5) playSound(SoundEvents.GRINDSTONE_USE, 1, 0.7F);
        for (int g : golpes(a)) if (t == g - 2 && a != Accion.ATAQUE_IMPARABLE) avanzar(0.3);
        for (int g : golpes(a)) if (t == g) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6F);
            if (a == Accion.ATAQUE_IMPARABLE) {
                golpear(3.5F, 360, 1.5F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.MAZAZO, position(), 0, 3.5F, 360);
            } else golpear(2.6F, 110, a == Accion.ATAQUE ? 1.2F : 0.8F);
        }
    }

    private void lanzar() {
        playSound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.7F);
        Vec3 frente = Vec3.directionFromRotation(0, getYRot());
        ServerPlayer j = level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(LARGO, 3, LARGO), x -> x.isAlive() && !x.isSpectator() && !Caidos.caido(x) && enLinea(x, frente) && hasLineOfSight(x))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        // quien se aparta a tiempo la ve pasar de largo
        if (j == null || !j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F)) {
            Efecto.hasta(this, Efecto.Clase.CADENA, position().add(frente.scale(LARGO)).add(0, 1, 0), -1, 12);
            return;
        }
        Efecto.hasta(this, Efecto.Clase.CADENA, j.position().add(0, 1, 0), j.getId(), 12);
        if (!j.isAlive() || Caidos.caido(j) || Combate.movimiento(j) == Movimiento.BLOQUEO || accion() != Accion.ATAQUE_LARGO || Rastrero.sujeto(j)) return;
        presa = j;
        arrastrando = 0;
        Rastrero.sujetar(j);
        iniciar(Accion.AGARRAR);
        Efecto.hasta(this, Efecto.Clase.CADENA, j.position().add(0, 1, 0), j.getId(), TICKS_ARRASTRE + 6);
        playSound(SoundEvents.CHAIN_BREAK, 1.4F, 0.6F);
    }

    private boolean enLinea(Player j, Vec3 frente) {
        Vec3 d = j.position().subtract(position()).multiply(1, 0, 1);
        double largo = d.dot(frente);
        return largo > 0 && largo < LARGO && d.subtract(frente.scale(largo)).length() < GRUESO;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.AGARRAR || presa == null) return;
        mirar(presa, 20);
        Vec3 d = position().subtract(presa.position()).multiply(1, 0, 1);
        if (d.length() <= LLEGA) {
            soltar();
            iniciar(Accion.ATAQUE);
            return;
        }
        if (++arrastrando >= TICKS_ARRASTRE) {
            soltar();
            iniciar(Accion.TAMBALEO);
            return;
        }
        if (t % 6 == 0) playSound(SoundEvents.CHAIN_STEP, 1.3F, 0.7F);
        if (t % 2 != 0) return;
        Vec3 v = d.normalize().scale(0.38);
        presa.setDeltaMovement(v.x, presa.onGround() ? 0.08 : Math.min(presa.getDeltaMovement().y, 0), v.z);
        presa.hurtMarked = true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && proximoGarfio > 0) proximoGarfio--;
    }

    @Override
    public void tick() {
        super.tick();
        if (presa != null && (accion() != Accion.AGARRAR || !isAlive() || !presa.isAlive() || presa.isRemoved() || Caidos.caido(presa) || distanceToSqr(presa) > 200)) {
            soltar();
            if (isAlive() && accion() == Accion.AGARRAR) iniciar(Accion.TAMBALEO);
        }
    }

    private void soltar() {
        if (presa == null) return;
        Rastrero.soltar(presa);
        presa = null;
        Efecto.sobre(this, Efecto.Clase.CADENA, 0, 0, 0);
    }

    /** El golpe del otro hermano parte la cadena; los del enganchado solo la acortan. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (!super.hurt(fuente, dano)) return false;
        if (presa == null) return true;
        if (fuente.getEntity() == presa) arrastrando += PRISA_POR_GOLPE;
        else if (fuente.getEntity() instanceof Player) {
            soltar();
            playSound(SoundEvents.CHAIN_BREAK, 1.6F, 1.2F);
            if (!isAlive()) return true;
            iniciar(Accion.TAMBALEO);
            perderAguante(AGUANTE_SOLTAR, true);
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

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VINDICATOR_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VINDICATOR_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VINDICATOR_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}
