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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Las dos puntas de un mismo bicho: la de la corona es la de verdad. No andan: se hunden y salen por otra parte. Cansada, una punta se
 * queda floja; con las dos flojas, los hermanos pueden sacarla de su agujero. En la segunda fase se traga a uno.
 */
public class Tenia extends JefeVarios {
    public static final int HUNDE = 14, BROTA = 40, AVISO_TRAGO = 36, TICKS_FLOJA = 200;
    private static final int[] LATIGO = {18, 33};
    private static final int LEJOS = 45, ESPERA_HUNDIRSE = 230;
    private static final double ALCANCE = 4.3, TRAGA = 4.8;
    private static final float DANO_DURA = 0.45F, DANO_FLOJA = 0.75F, DANO_FUERA = 1.25F;

    private int floja, lejos, proximaHondura = 160;
    private boolean fuera, pideSitio;
    private ServerPlayer trago;

    public Tenia(EntityType<? extends Tenia> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 940)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 6.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override protected float aguanteMaximo() { return 70; }
    @Override protected int ticksAturdido() { return 130; }
    @Override public float danoRemate() { return getMaxHealth() * 0.06F; }

    // --- Cansarla y sacarla -----------------------------------------------------------------------------

    public boolean floja() { return accion() == Accion.ESCRIBIR; }
    /** Tirada por el suelo, con todo a la vista. */
    public boolean fuera() { return fuera; }
    /** Con un hermano encima no consigue recogerse. */
    public void sujeta() { if (floja < TICKS_FLOJA) floja++; }

    public void sacar() {
        fuera = true;
        iniciar(Accion.ATURDIDO);
        playSound(SoundEvents.HOGLIN_HURT, 2, 0.4F);
    }

    @Override
    public void iniciar(Accion a) {
        if (a == Accion.ATURDIDO && !fuera) {
            a = Accion.ESCRIBIR;
            floja = TICKS_FLOJA;
        } else if (fuera && a != Accion.ATURDIDO && a != Accion.REMATADO && a != Accion.RENDIDO) {
            fuera = false;
            proximaHondura = 0;
        }
        super.iniciar(a);
    }

    @Override
    public void perderAguante(float cantidad, boolean fuerte) { if (!floja() && !fuera && !oculto() && accion() != Accion.AGARRAR) super.perderAguante(cantidad, fuerte); }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (fuente.getEntity() instanceof Player j) {
            if (j == trago) return false;
            if (!fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) dano *= fuera ? DANO_FUERA : floja() ? DANO_FLOJA : DANO_DURA;
        }
        return super.hurt(fuente, dano);
    }

    /** Suena a duro mientras no se la ablande. */
    @Override public boolean cubierto(Player j) { return isAlive() && !fuera && !floja() && !indefenso(); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.SLIME_BLOCK_HIT, 0.7F, 0.5F);
        return 1;
    }

    // --- Por debajo -------------------------------------------------------------------------------------

    @Override public boolean oculto() { return accion() == Accion.CARGA && tiempoAccion() >= HUNDE - 1 && tiempoAccion() < BROTA; }
    @Override public boolean libre() { return super.libre() && !oculto(); }
    @Override public boolean isPickable() { return super.isPickable() && !oculto(); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) { if (e != trago && !oculto()) super.doPush(e); }

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || oculto() && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    /** Si se ha hundido y hay que decirle dónde sale. */
    public boolean pideSitio() {
        boolean si = pideSitio;
        pideSitio = false;
        return si;
    }

    public void brotar(Vec3 p) {
        teleportTo(p.x, p.y, p.z);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.SOMBRA, p, 0, 2.3F, Math.max(1, BROTA - tiempoAccion()));
    }

    /** Se hunde cuanto antes. */
    public void hundirse() { proximaHondura = 0; }

    // --- El trago ---------------------------------------------------------------------------------------

    public boolean abrirLaBoca() {
        if (accion() != Accion.NINGUNA || surgiendo() || esCopia()) return false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.HOGLIN_ANGRY, 2, 0.5F);
        return true;
    }

    @Override public boolean atacaImparable() { return super.atacaImparable() || accion() == Accion.CONJURAR; }
    /** A quien tiene dentro. */
    public ServerPlayer trago() { return trago; }

    /** Lo suelta y se queda floja del susto. */
    public void escupir() {
        soltarTrago();
        if (accion() == Accion.AGARRAR) iniciar(Accion.NINGUNA);
    }

    public void ablandar() { if (libre() && !fuera && accion() != Accion.AGARRAR) iniciar(Accion.ATURDIDO); }

    private void soltarTrago() {
        if (trago != null) Rastrero.soltar(trago);
        trago = null;
    }

    private void tragar() {
        playSound(SoundEvents.PLAYER_BURP, 2, 0.4F);
        Vec3 frente = Vec3.directionFromRotation(0, getYRot());
        ServerPlayer j = level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(TRAGA), x -> x.isAlive() && !x.isSpectator() && !Caidos.caido(x) && !Combate.esquivando(x)
                && distanceTo(x) < TRAGA && x.position().subtract(position()).multiply(1, 0, 1).normalize().dot(frente) > 0.6)
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        // que la otra punta acabe de darle no lo salva
        if (j != null) j.invulnerableTime = 0;
        if (j == null || !j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4F) || !j.isAlive() || Caidos.caido(j) || Rastrero.sujeto(j)) {
            // se ha dejado los dientes en el suelo
            super.perderAguante(aguanteMaximo() * 0.45F, false);
            if (accion() == Accion.CONJURAR) iniciar(Accion.TAMBALEO);
            return;
        }
        trago = j;
        Rastrero.sujetar(j);
        iniciar(Accion.AGARRAR);
        playSound(SoundEvents.GENERIC_EAT, 2, 0.5F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        switch (a) {
            case CONJURAR -> {
                if (t < AVISO_TRAGO - 6 && getTarget() != null) mirar(getTarget(), 12);
                if (t == AVISO_TRAGO) tragar();
            }
            case ESCRIBIR -> {
                if (t % 24 == 0) playSound(SoundEvents.HOGLIN_AMBIENT, 1, 0.5F);
                if (--floja <= 0) rehacerse(0);
            }
            case AGARRAR -> { if (trago == null || t > 400) escupir(); }
            default -> { }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (trago != null && (accion() != Accion.AGARRAR || !isAlive() || !trago.isAlive() || trago.isRemoved() || Caidos.caido(trago))) soltarTrago();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0);
        if (level().isClientSide || !isAlive()) return;
        if (proximaHondura > 0) proximaHondura--;
        lejos = getTarget() != null && distanceTo(getTarget()) > ALCANCE + 1.2 ? lejos + 1 : 0;
        if (accion() == Accion.NINGUNA && getTarget() != null && (proximaHondura <= 0 || lejos > LEJOS)) {
            lejos = 0;
            proximaHondura = Math.round((ESPERA_HUNDIRSE + random.nextInt(80)) * dificultad().espera);
            iniciar(Accion.CARGA);
        }
    }

    /** Las dos puntas se van juntas. */
    @Override
    protected void quedarSolo(boolean vencido) {
        if (!vencido) {
            discard();
            return;
        }
        limitar(0);
        iniciar(Accion.NINGUNA);
        invulnerableTime = 0;
        kill();
    }

    @Override
    public void die(DamageSource fuente) {
        soltarTrago();
        super.die(fuente);
    }

    @Override
    public void remove(RemovalReason motivo) {
        soltarTrago();
        super.remove(motivo);
    }

    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(4, 1, 4); }

    // --- Ataques ----------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> LATIGO[0]; case CARGA -> BROTA; default -> 34; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 40; case ATAQUE_DOBLE -> 52; case CARGA -> 62; default -> 62; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? LATIGO : super.golpes(a); }
    @Override protected double seDetieneA() { return ALCANCE; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > ALCANCE) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(esCopia() ? SoundEvents.TRIDENT_THROW.value() : SoundEvents.EVOKER_FANGS_ATTACK, 1.2F, 0.6F);
                golpear(4.3F, 60, 1.1F);
            }
            case ATAQUE_DOBLE -> {
                if (t != LATIGO[0] && t != LATIGO[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.3F, 0.5F);
                golpear(4, 150, 0.7F);
            }
            // se deja caer cuan larga es
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.6F);
                golpear(5.2F, 44, 1.5F);
                Vec3 p = position().add(Vec3.directionFromRotation(0, getYRot()).scale(3));
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, p, 1.2F);
            }
            case CARGA -> {
                if (t == 2) playSound(SoundEvents.SLIME_BLOCK_BREAK, 1.6F, 0.4F);
                if (t == HUNDE) pideSitio = true;
                if (t > HUNDE && t < BROTA && t % 6 == 0) {
                    playSound(SoundEvents.SLIME_BLOCK_STEP, 1.6F, 0.4F);
                    Efecto.sobre(this, Efecto.Clase.TIERRA, 0.6F);
                }
                if (t != BROTA) return;
                playSound(SoundEvents.SLIME_BLOCK_BREAK, 2, 0.5F);
                golpear(1.9F, 360, 1.3F);
                Efecto.sobre(this, Efecto.Clase.TIERRA, 2);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.HOGLIN_ANGRY; }
    @Override protected SoundEvent getAmbientSound() { return oculto() ? null : SoundEvents.SLIME_SQUISH; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.SLIME_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public float getVoicePitch() { return esCopia() ? 0.7F : 0.5F; }
}
