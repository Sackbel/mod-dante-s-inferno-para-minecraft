package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Conoce a David: le para el tercer golpe del combo y se lo devuelve. Solo Daniel le abre la guardia, con golpes fuertes o con un parry.
 * No dice nada, y no se le puede vencer del todo: se marcha.
 */
public class Yelmo extends Jefe {
    private static final EntityDataAccessor<Boolean> ABIERTO = SynchedEntityData.defineId(Yelmo.class, EntityDataSerializers.BOOLEAN);
    public static final int DURA_ABIERTO = 130, FUERTES = 2, TICKS_CORTAR = 34, CORTA = 24;
    private static final int[] DOBLE = {15, 29};
    private static final int ARRANCA = 26, FRENA = 50;
    private static final float ARCO = 105, DE_FRENTE = 0.22F, DESCUBIERTO = 1.3F, SABIDO = 0.05F;

    private int abierto, fuertes, proximoLargo = 70, proximaCarga = 200;
    private boolean cortado, acierto;
    private ServerPlayer retado;
    /** Solo para dibujarlo: cuánto se le han caído los brazos, y cuándo se miró. */
    public float bajada, vista;
    private final Set<Integer> llevados = new HashSet<>();

    public Yelmo(EntityType<? extends Yelmo> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1150)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 6.8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 50);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, false);
    }

    @Override protected float aguanteMaximo() { return 150; }
    @Override protected int ticksAturdido() { return 100; }

    // --- La guardia -------------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO); }

    public void abrir() { abrir(DURA_ABIERTO); }

    public void abrir(int ticks) {
        if (!isAlive() || indefenso()) return;
        abierto = ticks;
        fuertes = 0;
        entityData.set(ABIERTO, true);
        iniciar(Accion.TAMBALEO);
        playSound(SoundEvents.SHIELD_BREAK, 1.4F, 0.8F);
        Efecto.sobre(this, Efecto.Clase.HALO_ROTO, 1.2F);
    }

    private void cerrar() {
        abierto = 0;
        entityData.set(ABIERTO, false);
        if (isAlive()) playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 1.6F, 0.7F);
    }

    /** Si ese hermano puede abrirle la guardia. */
    protected boolean seAbreCon(Player j) { return Hermano.de(j) != Hermano.CAMPANERO || solo(j); }

    protected boolean guardado() { return !abierto() && !indefenso() && isAlive() && accion() != Accion.TAMBALEO && accion() != Accion.CAMBIAR; }

    /** De frente, a los dos; con uno solo en pie, ya nadie podría abrírsela. */
    @Override
    public boolean cubierto(Player j) {
        return guardado() && Math.abs(Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot)) < ARCO;
    }

    private boolean solo(Player j) { return level().players().stream().noneMatch(o -> o != j && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 50 * 50); }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!guardado()) return 1;
        boolean campanero = Hermano.de(j) == Hermano.CAMPANERO;
        if (campanero && golpe == Movimiento.BADAJO3 && cubierto(j) && accion() != Accion.CARGA && !surgiendo()) {
            // ese golpe lo conoce
            playSound(SoundEvents.ANVIL_LAND, 1.2F, 1.4F);
            j.knockback(1.1, getX() - j.getX(), getZ() - j.getZ());
            j.hurtMarked = true;
            mirar(j, 180);
            iniciar(Accion.ATAQUE_DOBLE);
            if (j instanceof ServerPlayer p) p.displayClientMessage(net.minecraft.network.chat.Component.translatable("pista.nueveabismos.regla.yelmo.sabido"), true);
            return SABIDO;
        }
        if (cubierto(j)) playSound(SoundEvents.ANVIL_LAND, 0.4F, 1.6F);
        if (golpe.esFuerte() && seAbreCon(j) && ++fuertes >= FUERTES) abrir();
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (accion() != Accion.REMATADO && fuente.getEntity() instanceof Player j && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            dano *= abierto() || indefenso() ? DESCUBIERTO : cubierto(j) ? solo(j) ? 0.6F : DE_FRENTE : 1;
        return super.hurt(fuente, dano);
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        if (seAbreCon(j)) abrir();
    }

    // --- El reto y los cables ---------------------------------------------------------------------------

    /** Lo señala con la espada y se le echa encima en línea recta. */
    public boolean retar(ServerPlayer j) {
        if (accion() != Accion.NINGUNA || surgiendo() || abierto() || proximaCarga > 0 || distanceTo(j) < 5) return false;
        proximaCarga = Math.round(320 * dificultad().espera);
        retado = j;
        acierto = false;
        llevados.clear();
        setTarget(j);
        iniciar(Accion.CARGA);
        playSound(SoundEvents.RAID_HORN.value(), 6, 1.4F);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, ARRANCA + 6);
        return true;
    }

    public boolean cortar() {
        if (accion() != Accion.NINGUNA || surgiendo() || abierto()) return false;
        cortado = false;
        iniciar(Accion.CONJURAR);
        return true;
    }

    /** Si acaba de dar el tajo. */
    public boolean gastarTajo() {
        boolean si = cortado;
        cortado = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (t == 4) playSound(SoundEvents.TRIDENT_RETURN, 1.6F, 0.6F);
        if (t == CORTA) {
            cortado = true;
            playSound(SoundEvents.CHAIN_BREAK, 3, 0.5F);
            playSound(SoundEvents.ANVIL_DESTROY, 1.6F, 0.7F);
        }
        if (t >= TICKS_CORTAR) iniciar(Accion.NINGUNA);
    }

    /** Se va por donde ha venido: ya habrá otra ocasión. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        discard();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (proximoLargo > 0) proximoLargo--;
        if (proximaCarga > 0) proximaCarga--;
        if (abierto > 0 && !indefenso() && --abierto == 0) cerrar();
        // el hilo de harina que va dejando
        if (tickCount % 6 == 0 && onGround() && getDeltaMovement().horizontalDistanceSqr() > 0.0004 && level() instanceof net.minecraft.server.level.ServerLevel n)
            n.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, getX(), getY() + 0.4, getZ(), 4, 0.15, 0.2, 0.15, 0);
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.CARGA; }

    // --- Ataques ----------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 19; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 23; case CARGA -> ARRANCA; default -> 33; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 36; case ATAQUE_DOBLE -> 44; case ATAQUE_LARGO -> 44; case CARGA -> FRENA + 16; default -> 56; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < 8.5 && proximoLargo <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximoLargo = Math.round(110 * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.5) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.4);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                golpear(3.6F, 130, 1.1F);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, t == DOBLE[0] ? 0.8F : 0.65F);
                golpear(3.5F, 120, 0.75F);
                avanzar(0.35);
            }
            // una estocada larga
            case ATAQUE_LARGO -> {
                if (t == 14) playSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.7F);
                if (t >= 14 && t < 23) avanzar(0.72);
                if (t == 23) golpear(3.5F, 50, 1.2F);
            }
            // el mandoble, contra el suelo
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(3.9F, 1.45F);
                playSound(SoundEvents.ANVIL_LAND, 1.2F, 0.7F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.2F);
            }
            case CARGA -> cargar(t);
            default -> { }
        }
    }

    /** En una pasarela, un paso de más es el último. */
    @Override
    protected void avanzar(double fuerza) {
        if (alBorde()) setDeltaMovement(0, getDeltaMovement().y, 0);
        else super.avanzar(fuerza);
    }

    private boolean alBorde() {
        Vec3 d = Vec3.directionFromRotation(0, getYRot());
        return level().noCollision(this, getBoundingBox().move(d.x * 1.3, -1.2, d.z * 1.3));
    }

    private void cargar(int t) {
        if (t < ARRANCA) {
            if (retado != null && t < ARRANCA - 4) mirar(retado, 30);
            return;
        }
        if (t == ARRANCA) playSound(SoundEvents.HORSE_GALLOP, 2, 0.6F);
        if (t < FRENA) {
            avanzar(0.86);
            for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.9, 0.2, 0.9), j -> j.isAlive() && !j.isSpectator() && !llevados.contains(j.getId()))) {
                llevados.add(j.getId());
                if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F)) continue;
                acierto = true;
                j.knockback(1.4, getX() - j.getX(), getZ() - j.getZ());
                j.hurtMarked = true;
            }
            if (t < ARRANCA + 4 || !horizontalCollision && !alBorde()) return;
        } else if (t > FRENA) return;
        setDeltaMovement(Vec3.ZERO);
        // si no se lleva a nadie, se queda sin guardia
        if (!acierto) abrir();
    }

    @Override protected SoundEvent rugido() { return SoundEvents.RAID_HORN.value(); }
    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE.value(); }
    @Override public float getVoicePitch() { return 0.8F; }
}
