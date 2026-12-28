package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. El jefe del primer círculo. No se mueve del sitio, y apenas siente los golpes hasta que los dos hermanos le abren la guardia: cómo,
 * depende de la fase y lo lleva {@code circulo/JuezPrimero}. De cerca barre y aplasta; de lejos, tira balanzas y parte el suelo en línea recta.
 */
public class Juez extends Jefe {
    private static final EntityDataAccessor<Integer> ABIERTO = SynchedEntityData.defineId(Juez.class, EntityDataSerializers.INT);
    /** Parte del daño que le entra con la guardia cerrada. */
    public static final float DANO_CERRADO = 0.12F;
    /** Lo que tarda en caer el mazo de una sentencia. */
    public static final int TICKS_SENTENCIA = 70;
    private static final int[] DOBLE = {18, 36}, NINGUNO = {}, LLUVIA = {14, 24, 34};
    private static final int AVISO_GRIETA = 34;
    private static final double LARGO_GRIETA = 19, ANCHO_GRIETA = 1.9;
    private static final double CERCA = 5.2;

    private ServerPlayer condenado;
    private boolean dictada, lluvia;
    private Vec3 rumbo = Vec3.ZERO;

    public Juez(EntityType<? extends Juez> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1400)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(ABIERTO, 0);
    }

    @Override protected float aguanteMaximo() { return 190; }
    @Override public int almas() { return 100; }
    @Override public int ticksMuerte() { return 90; }
    @Override public boolean isPushable() { return false; }
    /** Los brazos y el fiel asoman mucho de su caja. */
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(4, 2, 4); }

    // --- La guardia -----------------------------------------------------------------------------------

    public boolean abierto() { return entityData.get(ABIERTO) > 0 || indefenso(); }
    public void abrir(int ticks) { entityData.set(ABIERTO, Math.max(entityData.get(ABIERTO), ticks)); }
    @Override public boolean cubierto(Player j) { return !abierto(); }

    /** Le han parado el mazo, o los platos han quedado a la par: se le va la guardia. */
    public void vencerGuardia(int ticks) {
        iniciar(Accion.TAMBALEO);
        abrir(ticks);
    }

    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (!abierto()) playSound(SoundEvents.SHIELD_BLOCK, 1, 0.6F);
        return 1;
    }

    /** Aquí y no en {@link #factorDano}: así vale también para lo que se lanza y para la magia. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) { return super.hurt(fuente, !abierto() && fuente.getEntity() instanceof Player ? dano * DANO_CERRADO : dano); }

    @Override public void perderAguante(float cantidad, boolean fuerte) { if (abierto()) super.perderAguante(cantidad, fuerte); }

    /** Sin fuerzas también se le puede dar por vencido. */
    @Override
    public void vencer(ServerPlayer j) {
        abrir(20);
        super.vencer(j);
    }

    @Override
    public void cambiarDeFase() {
        entityData.set(ABIERTO, 0);
        super.cambiarDeFase();
    }

    // --- La sentencia ---------------------------------------------------------------------------------

    /** Alza el mazo contra uno. Lo que pase al caer lo decide la pelea, que lo pregunta con {@link #gastarSentencia}. */
    public boolean sentenciar(ServerPlayer j) {
        if (accion() != Accion.NINGUNA) return false;
        condenado = j;
        dictada = false;
        iniciar(Accion.CONJURAR);
        playSound(SoundEvents.BELL_BLOCK, 2, 0.5F);
        return true;
    }

    public ServerPlayer condenado() { return condenado; }

    public boolean gastarSentencia() {
        boolean si = dictada;
        dictada = false;
        return si;
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        if (condenado == null || condenado.isRemoved() || !condenado.isAlive() || Caidos.caido(condenado)) {
            // en una escena solo es el gesto
            if (condenado != null || t > TICKS_SENTENCIA) {
                iniciar(Accion.NINGUNA);
            }
            return;
        }
        if (t < TICKS_SENTENCIA - 4) mirar(condenado, 12);
        if (t % 14 == 0) playSound(SoundEvents.CHAIN_PLACE, 1.4F, 0.5F + t * 0.005F);
        if (t == TICKS_SENTENCIA) {
            dictada = true;
            playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.5F);
        }
        // un poco más, hasta que se levante del golpe
        if (t >= TICKS_SENTENCIA + 14) {
            iniciar(Accion.NINGUNA);
        }
    }

    // --- Ataques --------------------------------------------------------------------------------------

    /** Con la grieta ya anunciada no se vuelve: caerá donde ha avisado. */
    @Override
    protected void mirar(LivingEntity o, float maximo) { if (accion() != Accion.CARGA || tiempoAccion() <= 1) super.mirar(o, maximo); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        int abierto = entityData.get(ABIERTO);
        if (abierto > 0) entityData.set(ABIERTO, abierto - 1);
        // no anda, así que nadie lo giraría
        if (!isNoAi() && accion() == Accion.NINGUNA && getTarget() != null) mirar(getTarget(), 3.5F);
    }

    @Override
    public void iniciar(Accion a) {
        super.iniciar(a);
        // si algo le corta la sentencia, no queda a medias
        if (a != Accion.CONJURAR) {
            condenado = null;
            dictada = false;
        }
        // con la venda arrancada no da respiro
        if (a == Accion.NINGUNA && fase() > 2) esperaAtaque = Math.round(esperaAtaque * 0.6F);
    }

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; case ATAQUE_LARGO -> LLUVIA[0]; case CARGA -> AVISO_GRIETA; default -> 34; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 44; case ATAQUE_DOBLE -> 58; case ATAQUE_LARGO -> 50; default -> 60; };
    }

    /** Lo que tira avisa en el suelo: el anillo del parry confundiría. */
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : a == Accion.ATAQUE_LARGO ? NINGUNO : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        int d = random.nextInt(10);
        // la distancia que llega ya descuenta medio cuerpo
        if (distancia > CERCA) return d < 5 ? Accion.ATAQUE_LARGO : Accion.CARGA;
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F);
                golpear(6.6F, 170, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOBLE[0] && t != DOBLE[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, t == DOBLE[0] ? 0.6F : 0.45F);
                golpear(6.4F, 120, 0.7F);
            }
            case ATAQUE_LARGO -> {
                for (int g : LLUVIA) if (t == g) {
                    lluvia = true;
                    playSound(SoundEvents.CHAIN_BREAK, 1.6F, 0.5F);
                }
            }
            case ATAQUE_IMPARABLE -> {
                if (t == 6) playSound(SoundEvents.CHAIN_PLACE, 1.6F, 0.4F);
                if (t != ticksAviso(a)) return;
                pisar(7.4F, 1.5F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 2.4F);
            }
            case CARGA -> agrietar(t);
            default -> { }
        }
    }

    /** Si acaba de soltar balanzas sobre ellos. */
    public boolean gastarLluvia() {
        boolean si = lluvia;
        lluvia = false;
        return si;
    }

    private void agrietar(int t) {
        if (!(level() instanceof ServerLevel mundo)) return;
        if (t == 1) {
            if (getTarget() != null) mirar(getTarget(), 180);
            rumbo = Vec3.directionFromRotation(0, getYRot());
            for (double d = 3; d <= LARGO_GRIETA; d += 3.2) Efecto.en(mundo, Efecto.Clase.SOMBRA, position().add(rumbo.scale(d)), 0, (float) ANCHO_GRIETA, AVISO_GRIETA);
            playSound(SoundEvents.DEEPSLATE_BREAK, 1.6F, 0.4F);
        }
        if (t != AVISO_GRIETA) return;
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.2F, 0.6F);
        for (double d = 3; d <= LARGO_GRIETA; d += 3.2) Efecto.en(mundo, Efecto.Clase.PISOTON, position().add(rumbo.scale(d)), 0.8F);
        for (Player j : mundo.getEntitiesOfClass(Player.class, getBoundingBox().inflate(LARGO_GRIETA + 1, 0, LARGO_GRIETA + 1), j -> j.isAlive() && !j.isSpectator())) {
            Vec3 v = j.position().subtract(position());
            if (enGrieta(rumbo, v)) j.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3F);
        }
    }

    /** {@code v}: del juez a quien puede recibirla. */
    static boolean enGrieta(Vec3 rumbo, Vec3 v) {
        double lejos = v.x * rumbo.x + v.z * rumbo.z;
        return lejos > 0 && lejos < LARGO_GRIETA + 1 && Math.abs(v.x * rumbo.z - v.z * rumbo.x) < ANCHO_GRIETA && Math.abs(v.y) < 2.5;
    }

    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.CHAIN_STEP; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WARDEN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.6F; }
}
