package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.ArrayList;
import java.util.List;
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

/**
 * ALTO: destripa. Lleva un anillo por dedo y le sobran dedos. Mientras le queden sortijas apenas se le hiere: un golpe pesado o un parry le tira
 * una, y tiene que aplastarla el otro hermano. En la segunda fase pide matrimonio: encadena a uno, y el otro ha de meterse en medio.
 */
public class Pretendiente extends Jefe {
    private static final EntityDataAccessor<Byte> SORTIJAS = SynchedEntityData.defineId(Pretendiente.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> ABIERTO = SynchedEntityData.defineId(Pretendiente.class, EntityDataSerializers.BOOLEAN);
    public static final int CUANTAS = 3, TICKS_ABIERTO = 200, TICKS_PEDIR = 120;
    public static final float DANO_ENSORTIJADO = 0.3F;
    private static final int ENTRE = 30, ESPERA = 250, ESPERA_LARGO = 90;
    private static final float DANO_BODA = 1.4F;
    private static final int[] DOBLE = {17, 31};

    private int abierto, entre, proxima = 70, proximoLargo = 50;
    private boolean comprometido;
    private ServerPlayer novio;
    private final List<ServerPlayer> arrancan = new ArrayList<>();

    public Pretendiente(EntityType<? extends Pretendiente> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 860)
                .add(Attributes.MOVEMENT_SPEED, 0.245)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SORTIJAS, (byte) CUANTAS);
        datos.define(ABIERTO, false);
    }

    @Override protected float aguanteMaximo() { return 150; }

    // --- Las sortijas ---------------------------------------------------------------------------------

    public int sortijas() { return entityData.get(SORTIJAS); }
    public void ponerSortijas(int n) { entityData.set(SORTIJAS, (byte) Math.max(0, Math.min(CUANTAS, n))); }
    public boolean abierto() { return entityData.get(ABIERTO) || indefenso(); }
    @Override public boolean cubierto(Player j) { return !abierto(); }

    /** Le han aplastado la última: se queda con las manos desnudas un rato, y después se pone otras. */
    public void desnudar() {
        novio = null;
        iniciar(Accion.TAMBALEO);
        abierto = TICKS_ABIERTO;
        entityData.set(ABIERTO, true);
        playSound(SoundEvents.VEX_CHARGE, 1.6F, 0.5F);
    }

    private void vestir() {
        abierto = 0;
        entityData.set(ABIERTO, false);
        ponerSortijas(CUANTAS);
        playSound(SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.8F, 0.8F);
    }

    /** Quiénes le han hecho soltar una desde la última vez que se preguntó. */
    public List<ServerPlayer> arrancan() {
        if (arrancan.isEmpty()) return List.of();
        List<ServerPlayer> l = List.copyOf(arrancan);
        arrancan.clear();
        return l;
    }

    private void aflojar(Player j) {
        if (abierto() || entre > 0 || sortijas() == 0 || !(j instanceof ServerPlayer s)) return;
        entre = ENTRE;
        arrancan.add(s);
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (cubierto(j)) playSound(SoundEvents.ANVIL_LAND, 0.35F, 1.8F);
        if (golpe.esFuerte() && !surgiendo() && accion() != Accion.CAMBIAR) aflojar(j);
        return 1;
    }

    @Override
    public void sufrirParry(Player j) {
        aflojar(j);
        super.sufrirParry(j);
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) { return super.hurt(fuente, !abierto() && fuente.getEntity() instanceof Player ? dano * DANO_ENSORTIJADO : dano); }

    @Override
    public void vencer(ServerPlayer j) {
        entityData.set(ABIERTO, true);
        super.vencer(j);
    }

    @Override
    public void cambiarDeFase() {
        novio = null;
        vestir();
        super.cambiarDeFase();
    }

    // --- La pedida ------------------------------------------------------------------------------------

    /** Hinca la rodilla ante uno. Lo que pase mientras tanto lo lleva la pelea. */
    public boolean pedir(ServerPlayer j) {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        novio = j;
        comprometido = false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 0.7F);
        return true;
    }

    /** A quien tiene encadenado, o null. */
    public ServerPlayer novio() { return accion() == Accion.CONJURAR ? novio : null; }
    public boolean listo() { return fase() > 1 && proxima == 0 && accion() == Accion.NINGUNA && onGround() && !abierto(); }

    /** Alguien se ha opuesto. */
    public void rechazar() {
        novio = null;
        iniciar(Accion.TAMBALEO);
        playSound(SoundEvents.CHAIN_BREAK, 2, 0.8F);
        playSound(SoundEvents.VILLAGER_NO, 1.4F, 0.5F);
    }

    /** Nadie ha dicho nada: el abrazo duele, y se viste de nuevo. Nunca mata a quien está entero. */
    public void casarse() {
        ServerPlayer j = novio;
        novio = null;
        iniciar(Accion.NINGUNA);
        if (j == null) return;
        j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * DANO_BODA);
        j.knockback(1.1, getX() - j.getX(), getZ() - j.getZ());
        j.hurtMarked = true;
        if (!abierto()) ponerSortijas(CUANTAS);
        heal(getMaxHealth() * 0.02F);
        playSound(SoundEvents.BELL_BLOCK, 2, 1.2F);
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.2F, 0.6F);
        Efecto.sobre(this, Efecto.Clase.PISOTON, 1);
    }

    /** Se le ha acabado de acercar, o el tiempo. */
    public boolean gastarCompromiso() {
        boolean si = comprometido;
        comprometido = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (novio == null || novio.isRemoved() || !novio.isAlive() || Caidos.caido(novio)) {
            iniciar(Accion.NINGUNA);
            return;
        }
        mirar(novio, 14);
        if (t % 10 == 0) playSound(SoundEvents.CHAIN_PLACE, 1.2F, 0.6F + t * 0.006F);
        if (t >= TICKS_PEDIR || t > 20 && cerca(novio, 1.3)) comprometido = true;
    }

    @Override
    public void iniciar(Accion a) {
        if (a == Accion.CONJURAR) proxima = Math.round(ESPERA * dificultad().espera);
        super.iniciar(a);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (entre > 0) entre--;
        if (proximoLargo > 0) proximoLargo--;
        if (fase() > 1 && proxima > 0 && accion() != Accion.CONJURAR && accion() != Accion.CAMBIAR) proxima--;
        if (abierto > 0 && !indefenso() && --abierto == 0) vestir();
    }

    // --- Ataques --------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 21; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> 24; default -> 34; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 40; case ATAQUE_DOBLE -> 48; case ATAQUE_LARGO -> 46; default -> 58; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 4.5 && distancia < 9 && proximoLargo <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            proximoLargo = Math.round(ESPERA_LARGO * dificultad().espera);
            return Accion.ATAQUE_LARGO;
        }
        if (distancia > 3.3) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
                golpear(3.5F, 150, 1);
            }
            case ATAQUE_DOBLE -> {
                // un guantazo de ida y otro de vuelta
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.2F, t == DOBLE[0] ? 1 : 0.8F);
                golpear(3.4F, 120, 0.7F);
                avanzar(0.35);
            }
            case ATAQUE_LARGO -> {
                if (t == 15) playSound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.6F);
                if (t >= 15 && t < 24) avanzar(0.7);
                if (t == 24) golpear(3.1F, 100, 1.1F);
            }
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(4.3F, 1.5F);
                playSound(SoundEvents.ANVIL_LAND, 1, 0.6F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.4F);
            }
            default -> { }
        }
    }

    @Override protected SoundEvent rugido() { return SoundEvents.VINDICATOR_CELEBRATE; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WANDERING_TRADER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WANDERING_TRADER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WANDERING_TRADER_DEATH; }
    @Override public float getVoicePitch() { return 0.55F; }
}
