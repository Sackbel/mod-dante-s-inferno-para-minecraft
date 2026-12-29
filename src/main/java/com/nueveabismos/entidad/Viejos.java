package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Dos cabezas, un cuerpo y un banco. Una lleva la cuenta de los golpes de Daniel y la otra, de los de David: a quien va por delante apenas
 * lo sienten, y si la diferencia crece se revuelven. Lo que no soportan es el empate. En la segunda fase sientan a uno entre los dos.
 */
public class Viejos extends Jefe {
    /** Cuánto más ha pegado Daniel (hacia 1) o David (hacia -1). */
    private static final EntityDataAccessor<Float> SALDO = SynchedEntityData.defineId(Viejos.class, EntityDataSerializers.FLOAT);
    /** Con uno sentado, el lado del que grita: 1, el izquierdo de ellos; -1, el derecho; 0, ninguno. */
    private static final EntityDataAccessor<Byte> HABLA = SynchedEntityData.defineId(Viejos.class, EntityDataSerializers.BYTE);
    /** Desde qué saldo dejan de sentir los golpes de quien va ganando, y lo que le entra entonces. */
    public static final float DESIGUAL = 0.5F, SOBRA = 0.22F;
    /** Daño que hace falta para llevar el saldo de 0 a 1, y el de cada uno para que cuente como empate. */
    public static final float TOPE = 95, EMPATE = 55;
    public static final int ACERCA = 34, FALLA = 62, ARRANCA = 30, FRENA = 50;
    private static final int[] DOBLE = {18, 33};
    private static final double ALCANZA = 6.5, DELANTE = 2.3;

    private final float[] cuenta = new float[2];
    private boolean empate, harto;
    private int proximaCarga = 100;
    private ServerPlayer elegido, sentado;
    private boolean acierto;
    private int toque;
    private final Set<Integer> llevados = new HashSet<>();

    public Viejos(EntityType<? extends Viejos> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1050)
                .add(Attributes.MOVEMENT_SPEED, 0.215)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(SALDO, 0F);
        datos.define(HABLA, (byte) 0);
    }

    @Override protected float aguanteMaximo() { return 170; }
    @Override protected int ticksAturdido() { return 120; }
    @Override protected double seDetieneA() { return 2.6; }
    /** El banco y los bastones asoman de su caja. */
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(2.5, 1, 2.5); }

    // --- La cuenta --------------------------------------------------------------------------------------

    public float saldo() { return entityData.get(SALDO); }
    /** Va por delante de su hermano: mientras siga así, ni lo notan. */
    public boolean sobra(Player j) { return !indefenso() && saldo() * (Hermano.de(j) == Hermano.SEPULTURERO ? 1 : -1) > DESIGUAL && acompanado(j); }
    @Override public boolean cubierto(Player j) { return sobra(j); }

    /** Con el otro caído o fuera no hay con quién empatar. */
    private boolean acompanado(Player j) { return level().players().stream().anyMatch(o -> o != j && o.isAlive() && !o.isSpectator() && !Caidos.caido(o) && o.distanceToSqr(this) < 60 * 60); }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (level().isClientSide || accion() == Accion.REMATADO || !(fuente.getEntity() instanceof Player j) || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(fuente, dano);
        boolean sobra = sobra(j);
        if (!super.hurt(fuente, sobra ? dano * SOBRA : dano)) return false;
        if (sobra) playSound(SoundEvents.VILLAGER_NO, 0.7F, 0.6F);
        if (accion() == Accion.AGARRAR && j != sentado) toque = lado(j) == habla() ? 1 : -1;
        if (indefenso() || accion() == Accion.AGARRAR || !acompanado(j)) return true;
        int i = Hermano.de(j) == Hermano.CAMPANERO ? 1 : 0;
        cuenta[i] += dano;
        float s = Mth.clamp(saldo() + (i == 0 ? dano : -dano) / TOPE, -1, 1);
        entityData.set(SALDO, s);
        if (Math.abs(s) >= 1) harto = true;
        else if (cuenta[0] >= EMPATE && cuenta[1] >= EMPATE && Math.abs(s) < DESIGUAL) empate = true;
        return true;
    }

    public void saldar() {
        entityData.set(SALDO, 0F);
        cuenta[0] = cuenta[1] = 0;
        empate = harto = false;
    }

    /** Los dos les han dado lo mismo: se culpan el uno al otro a cabezazos. */
    public boolean gastarEmpate() {
        if (!empate || !libre() || atacaImparable()) return false;
        saldar();
        playSound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
        playSound(SoundEvents.VILLAGER_HURT, 2, 0.7F);
        Efecto.sobre(this, Efecto.Clase.HALO_ROTO, 1.4F);
        iniciar(Accion.TAMBALEO);
        perderAguante(aguanteMaximo() * 0.42F, false);
        return true;
    }

    /** Uno se ha llevado casi todos los golpes, y no lo soporta. Devuelve de quién eran: 1, de Daniel; -1, de David; 0, si no ha pasado. */
    public int gastarHarto() {
        if (!harto || accion() != Accion.NINGUNA) return 0;
        int quien = saldo() > 0 ? 1 : -1;
        saldar();
        return quien;
    }

    // --- Un sitio entre los dos --------------------------------------------------------------------------

    public ServerPlayer sentado() { return sentado; }
    public int habla() { return entityData.get(HABLA); }
    public void hablar(int lado) {
        entityData.set(HABLA, (byte) lado);
        if (lado != 0) playSound(SoundEvents.VILLAGER_NO, 2, lado > 0 ? 0.55F : 0.8F);
    }

    /** Si el que está de pie acaba de pegarle: 1, al que gritaba; -1, al otro. */
    public int gastarToque() {
        int q = toque;
        toque = 0;
        return q;
    }

    /** De qué lado de ellos está: 1, a su izquierda. */
    public int lado(LivingEntity j) { return Mth.wrapDegrees(Efecto.hacia(position(), j.position()) - yBodyRot) < 0 ? 1 : -1; }

    public boolean invitar(ServerPlayer j) {
        if (accion() != Accion.NINGUNA || surgiendo()) return false;
        elegido = j;
        setTarget(j);
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.VILLAGER_YES, 2, 0.6F);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, ACERCA);
        return true;
    }

    public void soltar() {
        if (sentado == null) return;
        Rastrero.soltar(sentado);
        sentado = null;
        entityData.set(HABLA, (byte) 0);
        if (isAlive() && accion() == Accion.AGARRAR) iniciar(Accion.NINGUNA);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.CONJURAR) {
            if (elegido != null && t < ACERCA - 4) mirar(elegido, 14);
            if (t == ACERCA) sentar();
            // al aire: se sientan ellos solos, y les cuesta levantarse
            if (t == ACERCA + 1) {
                playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1, 0.6F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 0.9F);
                perderAguante(aguanteMaximo() * 0.3F, false);
            }
            if (t >= FALLA && accion() == a) iniciar(Accion.NINGUNA);
        } else if (a == Accion.AGARRAR && sentado == null) iniciar(Accion.NINGUNA);
    }

    private void sentar() {
        ServerPlayer j = elegido;
        elegido = null;
        if (j == null || !j.isAlive() || j.isRemoved() || Caidos.caido(j) || Combate.esquivando(j) || !Combate.alAlcance(this, j, (float) ALCANZA, 100)) return;
        sentado = j;
        toque = 0;
        Rastrero.sujetar(j);
        Vec3 p = sitio();
        j.teleportTo(j.serverLevel(), p.x, p.y, p.z, j.getYRot(), j.getXRot());
        playSound(SoundEvents.LEASH_KNOT_PLACE, 2, 0.5F);
        iniciar(Accion.AGARRAR);
    }

    /** Delante de las dos barbas. */
    private Vec3 sitio() { return position().add(Vec3.directionFromRotation(0, yBodyRot).scale(DELANTE)); }

    @Override
    public void tick() {
        super.tick();
        if (sentado != null && (accion() != Accion.AGARRAR || !isAlive() || !sentado.isAlive() || sentado.isRemoved() || Caidos.caido(sentado) || distanceToSqr(sentado) > 36)) soltar();
    }

    @Override
    public void remove(RemovalReason motivo) {
        soltar();
        super.remove(motivo);
    }

    /** Lo que se hayan traído a la boca lo sueltan antes de quedarse quietos. */
    @Override
    public void calmar() {
        soltar();
        super.calmar();
    }

    /** No mueren: han quedado en tablas, y eso hay que discutirlo sentados. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        soltar();
        Almas.repartir(j, this, almas());
        Efecto.sobre(this, Efecto.Clase.SALPICADURA, 2.4F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 40);
        discard();
    }

    @Override public boolean libre() { return super.libre() && accion() != Accion.AGARRAR && accion() != Accion.CONJURAR; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (proximaCarga > 0) proximaCarga--;
        // se le va olvidando a quién le tocaba quejarse
        if (tickCount % 20 == 0 && saldo() != 0 && !harto) entityData.set(SALDO, Mth.approach(saldo(), 0, 0.025F));
        if (accion() == Accion.NINGUNA && tickCount % 11 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.002) playSound(SoundEvents.LADDER_STEP, 1.2F, 0.5F);
    }

    // --- Ataques ----------------------------------------------------------------------------------------

    @Override
    public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 22; case ATAQUE_DOBLE -> DOBLE[0]; case CARGA -> ARRANCA; default -> 34; }; }

    @Override
    protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 42; case ATAQUE_DOBLE -> 52; case CARGA -> FRENA + 24; default -> 60; }; }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 5.5 && distancia < 14 && proximaCarga <= 0 && onGround() && Math.abs(getTarget().getY() - getY()) < 1.5) {
            embestir();
            return Accion.CARGA;
        }
        if (distancia > 3.9) return null;
        int d = random.nextInt(10);
        return d < 2 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    private void embestir() {
        proximaCarga = Math.round(240 * dificultad().espera);
        acierto = false;
        llevados.clear();
        playSound(SoundEvents.VILLAGER_NO, 2, 0.5F);
    }

    /** A por ese, con el banco por delante. */
    public void embestir(ServerPlayer j) {
        embestir();
        setTarget(j);
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, ARRANCA + 6);
        iniciar(Accion.CARGA);
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            // el bastón de uno, de arriba abajo
            case ATAQUE -> {
                if (t == ticksAviso(a) - 2) avanzar(0.35);
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1, 0.7F);
                golpear(4.2F, 80, 1.15F);
            }
            // el del otro, que no va a ser menos
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, t == DOBLE[0] ? 0.7F : 0.55F);
                golpear(4.1F, 125, 0.75F);
                avanzar(0.25);
            }
            // se dejan caer sentados
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.VILLAGER_YES, 2, 0.5F);
                if (t != ticksAviso(a)) return;
                pisar(5, 1.45F);
                playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.6F);
            }
            case CARGA -> cargar(t);
            default -> { }
        }
    }

    private void cargar(int t) {
        if (t == ARRANCA) playSound(SoundEvents.HORSE_GALLOP, 2, 0.5F);
        if (t < ARRANCA || t > FRENA) return;
        if (t < FRENA) {
            avanzar(0.8);
            for (Player j : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(0.7, 0.2, 0.7), j -> j.isAlive() && !j.isSpectator() && !llevados.contains(j.getId()))) {
                llevados.add(j.getId());
                if (!j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.4F)) continue;
                acierto = true;
                j.knockback(1.4, getX() - j.getX(), getZ() - j.getZ());
                j.hurtMarked = true;
            }
            if (t < ARRANCA + 4 || !horizontalCollision) return;
        }
        setDeltaMovement(Vec3.ZERO);
        // si no pillan a nadie, tropiezan con sus propias patas
        if (!acierto) {
            playSound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.7F);
            iniciar(Accion.TAMBALEO);
            perderAguante(aguanteMaximo() * 0.25F, false);
        } else iniciar(Accion.NINGUNA);
    }

    @Override protected SoundEvent rugido() { return SoundEvents.VILLAGER_NO; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    @Override public float getVoicePitch() { return random.nextBoolean() ? 0.5F : 0.7F; }
}
