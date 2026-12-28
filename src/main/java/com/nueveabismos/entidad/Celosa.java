package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Élite: cose a los dos hermanos con un hilo que los hiere si se separan. Un golpe fuerte le corta la labor, y también el hilo ya cosido. */
public class Celosa extends EnemigoAbismo {
    public static final int TICKS_COSER = 50, TICKS_HILO = 220;
    /** Hasta dónde da el hilo de sí. */
    public static final double LARGO = 6.5;
    private static final int ESPERA = 170, ESPERA_CORTADO = 120, CADA = 12;
    private static final int[] PUNTADAS = {17, 30};
    private static final double ALCANCE = 22;
    private static final float DANO_HILO = 1.5F, TIRON = 0.06F;
    private static final double[] APARTE = {5.5, 8};

    private int proxima = 60, hilo;
    private ServerPlayer uno, otro;

    public Celosa(EntityType<? extends Celosa> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 76)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    @Override protected float aguanteMaximo() { return 42; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? 18 : a == Accion.ATAQUE_DOBLE ? PUNTADAS[0] : 28; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 34 : a == Accion.ATAQUE_DOBLE ? 46 : 50; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? PUNTADAS : super.golpes(a); }
    @Override public int ticksMuerte() { return 40; }
    @Override public int almas() { return 10; }
    @Override public float danoRemate() { return getMaxHealth() * 0.7F; }

    public boolean cosiendo() { return hilo > 0; }

    // mientras los tiene atados le basta con mirar desde lejos
    @Override protected double[] corro(boolean delante) { return cosiendo() ? APARTE : super.corro(delante); }
    @Override protected boolean seLanza(double d) { return d < 3 || !cosiendo(); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3) return null;
        int n = random.nextInt(5);
        return n < 2 ? Accion.ATAQUE : n < 4 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE_IMPARABLE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (a == Accion.ATAQUE_DOBLE && t > PUNTADAS[0] + 4 && t < PUNTADAS[1] - 2 && getTarget() != null && distanceTo(getTarget()) > 2) avanzar(0.2);
        for (int g : golpes(a)) if (t == g) {
            if (a == Accion.ATAQUE_IMPARABLE) {
                // recoge de golpe toda la hebra: corta a quien tenga alrededor
                golpear(3.4F, 360, 1.5F);
                playSound(SoundEvents.SHEEP_SHEAR, 1.5F, 0.5F);
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6F);
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, position(), 0.9F);
            } else {
                playSound(SoundEvents.TRIDENT_THROW.value(), 0.8F, 1.5F);
                golpear(3.2F, 70, a == Accion.ATAQUE ? 1.1F : 0.8F);
            }
        }
    }

    // --- El hilo ---------------------------------------------------------------------------

    private List<ServerPlayer> hermanos() {
        return ((ServerLevel) level()).getPlayers(j -> j.isAlive() && !j.isSpectator() && !Caidos.caido(j) && distanceTo(j) < ALCANCE);
    }

    /** Dos hilos a la vez serían un castigo, no un problema que resolver. */
    private boolean libres() {
        return level().getEntitiesOfClass(Celosa.class, getBoundingBox().inflate(40), e -> e != this && e.isAlive() && (e.cosiendo() || e.accion() == Accion.CONJURAR)).isEmpty();
    }

    @Override
    public void iniciar(Accion a) {
        if (accion() == Accion.CONJURAR && a != Accion.CONJURAR && hilo == 0) dejarLabor();
        super.iniciar(a);
        if (cosiendo() && (a == Accion.TAMBALEO || a == Accion.ATURDIDO || a == Accion.DERRIBADO || a == Accion.LANZADO)) cortar();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (hilo > 0) tensar();
        else if (proxima > 0) proxima--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && tickCount % 5 == 0) enhebrar();
    }

    private void enhebrar() {
        List<ServerPlayer> dos = hermanos();
        if (dos.size() < 2 || !libres()) return;
        uno = dos.get(0);
        otro = dos.get(1);
        iniciar(Accion.CONJURAR);
        for (ServerPlayer j : List.of(uno, otro)) Efecto.sobre(this, Efecto.Clase.HILO, 2, j.getId(), TICKS_COSER);
        playSound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, 0.6F);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (!valen()) {
            iniciar(Accion.NINGUNA);
            return;
        }
        mirar(uno.distanceToSqr(this) < otro.distanceToSqr(this) ? uno : otro, 12);
        if (t % 8 == 0) playSound(SoundEvents.TRIPWIRE_CLICK_ON, 0.9F, 0.8F + t * 0.014F);
        if (t < TICKS_COSER) return;
        hilo = TICKS_HILO;
        Efecto.sobre(this, Efecto.Clase.HILO, 0, 0, 0);
        for (ServerPlayer j : List.of(uno, otro)) {
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.hilo"), true);
            level().playSound(null, j.blockPosition(), SoundEvents.CROSSBOW_LOADING_END.value(), getSoundSource(), 1, 0.7F);
        }
        iniciar(Accion.NINGUNA);
    }

    private boolean valen() {
        for (ServerPlayer j : new ServerPlayer[] {uno, otro}) if (j == null || !j.isAlive() || j.isRemoved() || Caidos.caido(j) || j.level() != level()) return false;
        return true;
    }

    private void tensar() {
        if (--hilo == 0 || !valen()) {
            cortar();
            return;
        }
        Vec3 d = otro.position().subtract(uno.position()).multiply(1, 0, 1);
        boolean tenso = d.length() > LARGO;
        if (hilo % 5 == 0) Efecto.sobre(uno, Efecto.Clase.HILO, tenso ? 1 : 0, otro.getId(), 12);
        if (!tenso) return;
        Vec3 v = d.normalize().scale(TIRON);
        Paquetes.enviar(uno, new Paquetes.Empuje((float) v.x, (float) v.z));
        Paquetes.enviar(otro, new Paquetes.Empuje((float) -v.x, (float) -v.z));
        if (hilo % CADA != 0) return;
        for (ServerPlayer j : List.of(uno, otro)) {
            // avisa y desgasta, pero no remata a nadie
            float dano = DANO_HILO * dificultad().dano;
            if (j.getHealth() > dano + 1) j.hurt(j.damageSources().generic(), dano);
            j.displayClientMessage(Component.translatable("pista.nueveabismos.regla.hilo"), true);
            level().playSound(null, j.blockPosition(), SoundEvents.TRIPWIRE_DETACH, getSoundSource(), 1.2F, 0.6F);
        }
    }

    private void cortar() {
        if (uno != null) Efecto.sobre(uno, Efecto.Clase.HILO, 0, 0, 0);
        playSound(SoundEvents.SHEEP_SHEAR, 1.2F, 1.3F);
        hilo = 0;
        uno = otro = null;
        proxima = Math.round(ESPERA * dificultad().espera);
    }

    private void dejarLabor() {
        Efecto.sobre(this, Efecto.Clase.HILO, 0, 0, 0);
        uno = otro = null;
        proxima = ESPERA_CORTADO;
    }

    @Override
    public void die(DamageSource fuente) {
        if (!level().isClientSide) recoger();
        super.die(fuente);
    }

    @Override
    public void remove(RemovalReason motivo) {
        if (!level().isClientSide) recoger();
        super.remove(motivo);
    }

    private void recoger() {
        if (cosiendo()) cortar();
        else if (accion() == Accion.CONJURAR) dejarLabor();
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WITCH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.WITCH_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WITCH_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.75F; }
}
