package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Ligero que ya no sabe de qué lado estaba: un golpe fuerte le cambia el bando y un rato pelea contra los suyos. Si un hermano lo hiere mientras tanto,
 * se acuerda y vuelve.
 */
public class Mesnadero extends EnemigoAbismo {
    public static final int DURA = 170, RECUERDA = 220;
    public static final float A_LOS_SUYOS = 9;
    /** Lo que se tarda en reconocer que se ha pasado: el mismo barrido que lo vuelve no lo devuelve. */
    private static final int MARGEN = 24;
    private static final double BUSCA = 14;
    private static final int[] DOS = {15, 29};
    private static final EntityDataAccessor<Boolean> PASADO = SynchedEntityData.defineId(Mesnadero.class, EntityDataSerializers.BOOLEAN);

    /** Tras un escudo, clavado en su puesto de una fila. */
    private static final EntityDataAccessor<Boolean> ESCUDO = SynchedEntityData.defineId(Mesnadero.class, EntityDataSerializers.BOOLEAN);
    private static final double ANDA = 0.26;
    private static final float DE_FRENTE = 100;

    /** Sin nadie que se lo rompa de frente, vale cualquier golpe fuerte. */
    private boolean blando;
    private int queda, descanso;
    private Player autor;

    public Mesnadero(EntityType<? extends Mesnadero> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 46)
                .add(Attributes.MOVEMENT_SPEED, ANDA)
                .add(Attributes.ATTACK_DAMAGE, 4.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(PASADO, false);
        datos.define(ESCUDO, false);
    }

    /** Pelea del lado de los hermanos. */
    public boolean pasado() { return entityData.get(PASADO); }

    @Override protected float aguanteMaximo() { return 30; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS[0] : 18; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE_DOBLE ? 44 : 34; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }
    @Override public int almas() { return 6; }

    @Override
    public Accion elegirAtaque(double distancia) { return distancia > 2.6 ? null : random.nextInt(3) == 0 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE; }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE_DOBLE && t > DOS[0] + 4 && t < DOS[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 1.7) avanzar(0.2);
        for (int g : golpes(a)) if (t == g) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F, g == DOS[1] ? 0.7F : 0.9F);
            if (pasado()) herirALosSuyos(a == Accion.ATAQUE ? 1 : 0.7F);
            else golpear(2.6F, 110, a == Accion.ATAQUE ? 1 : 0.75F);
        }
    }

    // --- El escudo de la fila ----------------------------------------------------------------------

    public boolean escudado() { return entityData.get(ESCUDO); }
    public void ablandar(boolean si) { blando = si; }

    public void escudar(boolean si) {
        entityData.set(ESCUDO, si);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(si ? 0 : ANDA);
        if (si) getNavigation().stop();
    }

    @Override
    public boolean cubierto(Player j) { return escudado() && Math.abs(net.minecraft.util.Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot)) < DE_FRENTE; }

    /** De frente solo lo parte el Badajo; por la espalda, cualquier golpe fuerte. */
    @Override
    public float factorDano(com.nueveabismos.combate.Movimiento golpe, Player j) {
        if (escudado() && golpe.esFuerte() && !surgiendo() && (golpe.esDeBadajo() || blando || !cubierto(j))) {
            escudar(false);
            playSound(SoundEvents.SHIELD_BREAK, 1.6F, 0.6F);
            Efecto.sobre(this, Efecto.Clase.PIEDRA_ROTA, 1);
        }
        return 1;
    }

    // --- El cambio de bando -----------------------------------------------------------------------

    @Override
    public void perderAguante(float cantidad, boolean fuerte) {
        super.perderAguante(cantidad, fuerte);
        if (fuerte && !level().isClientSide && isAlive() && !indefenso() && !surgiendo() && !escudado() && !pasado() && descanso == 0 && lastHurtByPlayer != null && presa() != null) pasarse(lastHurtByPlayer);
    }

    public void pasarse(Player j) {
        autor = j;
        queda = DURA;
        entityData.set(PASADO, true);
        playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.7F);
        playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1, 0.8F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 12);
    }

    private void acordarse() {
        queda = 0;
        descanso = RECUERDA;
        entityData.set(PASADO, false);
        setTarget(null);
        playSound(SoundEvents.VEX_CHARGE, 1, 0.6F);
    }

    /** El más cercano de los suyos. A un árbol que llora no lo toca: la culpa sería de los hermanos. */
    private EnemigoAbismo presa() {
        List<EnemigoAbismo> l = level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(BUSCA, 3, BUSCA),
                e -> e != this && vale(e) && hasLineOfSight(e));
        return l.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
    }

    private static boolean vale(EnemigoAbismo e) {
        return e.isAlive() && !e.surgiendo() && !e.oculto() && !(e instanceof Mesnadero m && m.pasado()) && !(e instanceof ArbolVivo a && a.llorando());
    }

    private void herirALosSuyos(float parte) {
        for (EnemigoAbismo e : level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(3), e -> e != this && vale(e) && Combate.alAlcance(this, e, 2.8F, 110))) {
            e.invulnerableTime = 0;
            // las almas, para quien lo ha convencido
            if (!e.hurt(autor != null && !autor.isRemoved() ? damageSources().playerAttack(autor) : damageSources().generic(), A_LOS_SUYOS * parte)) continue;
            Efecto.sobre(e, Efecto.Clase.CHOQUE, e.getYRot() + 180, 0.8F, 0);
            if (e.isAlive()) e.perderAguante(8, false);
        }
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (fuente.getEntity() instanceof Player j && cubierto(j) && !fuente.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            playSound(SoundEvents.SHIELD_BLOCK, 1, 0.7F);
            return false;
        }
        if (!super.hurt(fuente, dano)) return false;
        if (pasado() && isAlive() && queda < DURA - MARGEN && fuente.getEntity() instanceof Player) acordarse();
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (descanso > 0) descanso--;
        if (!pasado()) return;
        boolean sigue = getTarget() instanceof EnemigoAbismo e && vale(e) && distanceTo(e) < BUSCA + 4;
        EnemigoAbismo p = sigue ? (EnemigoAbismo) getTarget() : presa();
        // sin nadie a quien pegar, o pasado el rato, vuelve en sí
        if (--queda <= 0 || p == null) {
            if (estaAtacando()) iniciar(Accion.NINGUNA);
            acordarse();
        } else setTarget(p);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.PILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PILLAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.7F; }
}
