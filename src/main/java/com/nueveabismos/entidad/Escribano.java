package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import java.util.Comparator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Élite: escribe en el aire el nombre de otro enemigo y lo refuerza. Cualquier golpe fuerte le corta la escritura; muerto, sus nombres se borran. */
public class Escribano extends EnemigoAbismo {
    public static final int TICKS_ESCRIBIR = 60, TICKS_REFUERZO = 200;
    private static final int ESPERA = 160, ESPERA_CORTADO = 110;
    private static final double ALCANCE = 14;
    private static final double[] APARTE = {6, 8.5};

    private int proxima = 50;
    private EnemigoAbismo elegido;
    private boolean solo;

    public Escribano(EntityType<? extends Escribano> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override protected float aguanteMaximo() { return 40; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 18 : 28; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 34 : 50; }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }

    // con aliados se mantiene aparte y solo se defiende; solo, pelea como cualquiera
    @Override protected double[] corro(boolean delante) { return solo ? super.corro(delante) : APARTE; }
    @Override protected boolean seLanza(double d) { return d < 3 || solo; }

    /** El que más lo necesita: primero los pesados, y después el más cercano. */
    private EnemigoAbismo aliado(boolean sinNombre) {
        return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(ALCANCE), e -> e != this && e.isAlive() && !(e instanceof Escribano)
                        && !(sinNombre && (e.reforzado() || e.surgiendo() || e.indefenso())))
                .stream().min(Comparator.<EnemigoAbismo>comparingInt(e -> e.esPesado() ? 0 : 1).thenComparingDouble(this::distanceToSqr)).orElse(null);
    }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 2.8) return null;
        return random.nextInt(5) < 2 ? Accion.ATAQUE_IMPARABLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.1F);
            golpear(2.9F, 140, 1);
            return;
        }
        // cierra el libro de golpe: alcanza a todos los que tenga alrededor
        golpear(3.2F, 360, 1.5F);
        playSound(SoundEvents.BOOK_PUT, 1.5F, 0.5F);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 1.2F);
        if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 0.9F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (elegido != null && accion() != Accion.ESCRIBIR) cortar();
        if (tickCount % 10 == 0) solo = aliado(false) == null;
        if (proxima > 0) proxima--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && tickCount % 5 == 0) empezar();
    }

    private void empezar() {
        EnemigoAbismo e = aliado(true);
        if (e == null) return;
        elegido = e;
        iniciar(Accion.ESCRIBIR);
        // el efecto se dibuja entre los dos
        Efecto.sobre(this, Efecto.Clase.ESCRITURA, 0, e.getId(), TICKS_ESCRIBIR);
        playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 1.2F, 0.6F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.ESCRIBIR) return;
        if (elegido == null || !elegido.isAlive()) {
            iniciar(Accion.NINGUNA);
            return;
        }
        mirar(elegido, 12);
        if (t % 8 == 0) playSound(SoundEvents.BOOK_PAGE_TURN, 0.8F, 0.7F + t * 0.008F);
        if (t < TICKS_ESCRIBIR) return;
        elegido.reforzar(this, TICKS_REFUERZO);
        elegido = null;
        proxima = Math.round(ESPERA * dificultad().espera);
        playSound(SoundEvents.BELL_RESONATE, 0.8F, 1.5F);
        iniciar(Accion.NINGUNA);
    }

    private void cortar() {
        elegido = null;
        proxima = ESPERA_CORTADO;
        Efecto.sobre(this, Efecto.Clase.ESCRITURA, 0, 0, 0);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 1);
        playSound(SoundEvents.GLASS_BREAK, 0.8F, 0.7F);
    }

    @Override
    public void die(DamageSource fuente) {
        if (!level().isClientSide && elegido != null) cortar();
        super.die(fuente);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.BOOK_PAGE_TURN; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.55F; }
}
