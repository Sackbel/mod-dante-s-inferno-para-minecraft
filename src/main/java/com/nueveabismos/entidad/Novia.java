package com.nueveabismos.entidad;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
 * ALTO: destripa. Son tres y los hermanos dos: siempre hay una a la que nadie hace caso, y a la que se le acaba la paciencia. En la segunda fase
 * tiran el ramo, y a quien le toque van las tres.
 */
public class Novia extends JefeVarios {
    private static final EntityDataAccessor<Byte> CUAL = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> RAMO = SynchedEntityData.defineId(Novia.class, EntityDataSerializers.BOOLEAN);
    public static final int TICKS_LLANTO = 44, TICKS_TIRAR = 40, TIRA = 24, TICKS_DISPUTA = 140;
    private static final double ALCANCE_LLANTO = 30;
    private static final float DANO_LLANTO = 0.8F, CURA = 0.03F, DANO_DISPUTA = 1.5F;
    private static final int[] DOBLE = {16, 29};

    /** Ticks que lleva sin que nadie la toque. */
    private int sola, proximoLargo = 60;
    private boolean tirado;
    private Vec3 disputa;

    public Novia(EntityType<? extends Novia> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 980)
                .add(Attributes.MOVEMENT_SPEED, 0.235)
                .add(Attributes.ATTACK_DAMAGE, 5.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(CUAL, (byte) 0);
        datos.define(RAMO, false);
    }

    @Override protected float aguanteMaximo() { return 110; }
    @Override public float danoRemate() { return getMaxHealth() * 0.05F; }

    /** Cuál de las tres: 0, 1 o 2. */
    public int cual() { return entityData.get(CUAL); }
    public void ser(int cual) { entityData.set(CUAL, (byte) cual); }
    public boolean conRamo() { return entityData.get(RAMO); }
    public void darRamo(boolean si) { entityData.set(RAMO, si); }

    // --- La paciencia ---------------------------------------------------------------------------------

    public int sola() { return sola; }
    public void esperar() { sola++; }
    public void atendida() { sola = 0; }

    /** Se harta: si nadie le pega fuerte antes, lo pagan todos. */
    public boolean plantar() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.GHAST_WARN, 1.6F, 0.7F);
        return true;
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (accion() == Accion.CONJURAR && golpe.esFuerte()) {
            iniciar(Accion.TAMBALEO);
            playSound(SoundEvents.GLASS_BREAK, 1.2F, 0.8F);
        }
        return 1;
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean si = super.hurt(fuente, accion() == Accion.DISPUTAR ? dano * DANO_DISPUTA : dano);
        if (si && fuente.getEntity() instanceof Player) sola = 0;
        return si;
    }

    private void llorar() {
        sola = 0;
        playSound(SoundEvents.GHAST_SCREAM, 2, 0.6F);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1.6F);
        for (ServerPlayer j : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(ALCANCE_LLANTO), j -> j.isAlive() && !j.isSpectator() && !Caidos.caido(j) && !Combate.esquivando(j))) {
            j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * DANO_LLANTO);
            j.knockback(0.7, getX() - j.getX(), getZ() - j.getZ());
            j.hurtMarked = true;
        }
        curar(getMaxHealth() * CURA);
        Efecto.sobre(this, Efecto.Clase.LUZ, 16);
    }

    // --- El ramo --------------------------------------------------------------------------------------

    public boolean tirar() {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        tirado = false;
        darRamo(true);
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.BELL_BLOCK, 1.4F, 1.5F);
        return true;
    }

    /** Si acaba de salir de su mano. */
    public boolean gastarRamo() {
        boolean si = tirado;
        tirado = false;
        return si;
    }

    /** Las tres se tiran a por él. */
    public void disputar(Vec3 donde) {
        if (indefenso() || surgiendo() || accion() == Accion.CAMBIAR) return;
        disputa = donde;
        sola = 0;
        iniciar(Accion.DISPUTAR);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        switch (a) {
            case CONJURAR -> {
                if (t % 8 == 0) playSound(SoundEvents.GHAST_AMBIENT, 1, 0.8F + t * 0.012F);
                if (t < TICKS_LLANTO) return;
                llorar();
                iniciar(Accion.NINGUNA);
            }
            case ESCRIBIR -> {
                if (t == TIRA && conRamo()) {
                    darRamo(false);
                    tirado = true;
                    playSound(SoundEvents.SNOWBALL_THROW, 1.4F, 0.6F);
                }
                if (t >= TICKS_TIRAR) iniciar(Accion.NINGUNA);
            }
            case DISPUTAR -> {
                if (disputa != null) {
                    Vec3 v = disputa.subtract(position()).multiply(1, 0, 1);
                    if (v.length() > 1.5) {
                        v = v.normalize().scale(0.32);
                        setDeltaMovement(v.x, getDeltaMovement().y, v.z);
                    }
                    setYRot(Efecto.hacia(position(), disputa));
                    yBodyRot = yHeadRot = getYRot();
                }
                if (t % 9 == cual() * 3) playSound(SoundEvents.CAT_HISS, 1.1F, 0.6F + random.nextFloat() * 0.3F);
                if (t >= TICKS_DISPUTA) iniciar(Accion.NINGUNA);
            }
            default -> { }
        }
    }

    @Override
    public void iniciar(Accion a) {
        // si la cortan con el ramo aún en la mano, se queda sin él
        if (a != Accion.ESCRIBIR && conRamo()) darRamo(false);
        super.iniciar(a);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && proximoLargo > 0) proximoLargo--;
    }

    /** Las tres se van juntas. */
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

    // --- Ataques --------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 20; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 22; default -> 32; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 38; case ATAQUE_DOBLE -> 46; case ATAQUE_LARGO -> 44; default -> 54; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4 && distancia < 8.5 && proximoLargo <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximoLargo = Math.round(110 * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.2) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 5 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.1F);
                golpear(3.2F, 130, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.TRIDENT_THROW.value(), 0.8F, t == DOBLE[0] ? 1.3F : 1.1F);
                golpear(3.1F, 100, 0.7F);
                avanzar(0.3);
            }
            case ATAQUE_LARGO -> {
                if (t == 13) playSound(SoundEvents.PHANTOM_SWOOP, 1.2F, 0.8F);
                if (t >= 13 && t < 22) avanzar(0.7);
                if (t == 22) golpear(2.9F, 100, 1.1F);
            }
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(3.8F, 1.4F);
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.1F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.GHAST_SCREAM; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VEX_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public float getVoicePitch() { return 0.6F + cual() * 0.12F; }
}
