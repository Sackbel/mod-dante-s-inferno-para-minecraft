package com.nueveabismos.entidad;

import com.nueveabismos.combate.Efecto;
import java.util.List;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Ligero: predica desde atrás, y su sermón va cerrando las heridas de los demás. Cualquier golpe, hasta el más leve, le corta la palabra. */
public class Predicador extends EnemigoAbismo {
    public static final int[] VERSICULOS = {24, 44, 64};
    public static final double OYEN = 10;
    private static final int FIN_SERMON = 74, LIBRAZO = 17, ENSALMO = 24, ESPERA = 170, ESPERA_CORTADO = 130;
    private static final float CURA = 0.12F, CURA_PESADO = 0.04F, ALCANCE_ENSALMO = 4.6F;
    private static final double[] APARTE = {6, 8.5};

    private int proximo;
    private boolean solo;

    public Predicador(EntityType<? extends Predicador> tipo, Level nivel) {
        super(tipo, nivel);
        // si salen varios a la vez, no empiezan todos juntos
        proximo = 60 + random.nextInt(100);
    }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34)
                .add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 26);
    }

    public boolean predicando() { return accion() == Accion.CONJURAR; }

    @Override protected float aguanteMaximo() { return 24; }
    @Override public int ticksAviso(Accion a) { return a == Accion.ATAQUE ? LIBRAZO : ENSALMO; }
    @Override protected int ticksAtaque(Accion a) { return a == Accion.ATAQUE ? 32 : 44; }
    @Override public int almas() { return Olvidado.ALMAS; }

    // mientras le quede público se mantiene atrás; solo, pelea como cualquiera
    @Override protected double[] corro(boolean delante) { return solo ? super.corro(delante) : APARTE; }
    @Override protected boolean seLanza(double d) { return d < 4 || solo; }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > ALCANCE_ENSALMO - 0.6) return null;
        return distancia > 2.4 || random.nextInt(4) == 0 ? Accion.ATAQUE_LARGO : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        if (t == 4) playSound(SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.6F);
        if (a == Accion.ATAQUE && t == LIBRAZO - 2) avanzar(0.3);
        if (t != ticksAviso(a)) return;
        if (a == Accion.ATAQUE) {
            playSound(SoundEvents.BOOK_PUT, 1.6F, 0.6F);
            golpear(2.5F, 100, 1);
            return;
        }
        // un ramalazo de humo que se arrastra hasta donde señala
        playSound(SoundEvents.FIRECHARGE_USE, 0.8F, 0.6F);
        Efecto.sobre(this, Efecto.Clase.MAZAZO, getYRot(), ALCANCE_ENSALMO, 44);
        golpear(ALCANCE_ENSALMO, 44, 0.9F);
    }

    // --- El sermón -----------------------------------------------------------------------------

    private List<EnemigoAbismo> publico(boolean heridos) {
        return level().getEntitiesOfClass(EnemigoAbismo.class, getBoundingBox().inflate(OYEN), e -> e != this && e.isAlive() && !(e instanceof Predicador)
                && !e.surgiendo() && e.distanceTo(this) < OYEN && (!heridos || e.getHealth() < e.getMaxHealth() - 0.5F && !e.indefenso()));
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        if (a != Accion.CONJURAR) return;
        if (getTarget() != null) mirar(getTarget(), 8);
        if (t % 11 == 3) playSound(SoundEvents.EVOKER_AMBIENT, 1.1F, 0.5F + t * 0.004F);
        for (int v : VERSICULOS) if (t == v) {
            playSound(SoundEvents.BELL_RESONATE, 1, 1.3F);
            Efecto.sobre(this, Efecto.Clase.PLEGARIA, 1.4F);
            for (EnemigoAbismo e : publico(true)) {
                e.heal(e.getMaxHealth() * (e.esPesado() ? CURA_PESADO : CURA));
                Efecto.sobre(e, Efecto.Clase.CURA, 1);
            }
        }
        if (t >= FIN_SERMON) iniciar(Accion.NINGUNA);
    }

    @Override
    public void iniciar(Accion a) {
        boolean hablaba = predicando();
        super.iniciar(a);
        if (!hablaba || a == Accion.CONJURAR) return;
        proximo = Math.round((a == Accion.NINGUNA ? ESPERA : ESPERA_CORTADO) * dificultad().espera) + random.nextInt(50);
        if (a == Accion.NINGUNA) return;
        playSound(SoundEvents.EVOKER_HURT, 1.4F, 1.4F);
        Efecto.sobre(this, Efecto.Clase.NOMBRE_ROTO, 0.7F);
    }

    /** No hace falta que sea un golpe fuerte: se atraganta con cualquiera. */
    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        boolean herido = super.hurt(fuente, dano);
        if (herido && isAlive() && predicando()) iniciar(Accion.TAMBALEO);
        return herido;
    }

    @Override
    public void frenarConCampana(int ticks) {
        super.frenarConCampana(ticks);
        if (predicando()) iniciar(Accion.TAMBALEO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || surgiendo()) return;
        if (tickCount % 10 == 0) solo = publico(false).isEmpty();
        if (proximo > 0) proximo--;
        else if (accion() == Accion.NINGUNA && getTarget() != null && onGround() && tickCount % 5 == 0 && !publico(true).isEmpty()) iniciar(Accion.CONJURAR);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.EVOKER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.EVOKER_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.7F; }
}
