package com.nueveabismos.entidad;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * ALTO: destripa. El último jefe. Su cuerpo es de bloques y no se mueve; esto son las partes de él que se pueden herir, con una sola vida: el nudo de hielo
 * que clava cada ala al suelo, las tres caras que asoman del lago, las costillas que hay que partir al subirle por el cuerpo, y las manos. Cuál es cada una, y cuándo, lo lleva {@code circulo/CaidoNoveno}.
 */
public class Caido extends JefeVarios {
    public enum Papel { NADA, NUDO, CARA, COSTILLA, MANO; private static final Papel[] TODOS = values(); }
    public static final int CALLA = 0, LLORA = 1, RIE = 2;
    private static final EntityDataAccessor<Byte> PAPEL = SynchedEntityData.defineId(Caido.class, EntityDataSerializers.BYTE),
            GESTO = SynchedEntityData.defineId(Caido.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DELATADA = SynchedEntityData.defineId(Caido.class, EntityDataSerializers.BOOLEAN),
            TAPADO = SynchedEntityData.defineId(Caido.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> RAJADO = SynchedEntityData.defineId(Caido.class, EntityDataSerializers.FLOAT);
    /** La parte de su vida que aguanta cada nudo, y lo que se tarda en volver a hundir una cara. */
    public static final float NUDO = 0.06F, A_TAPADO = 0.2F, A_ABIERTO = 1.6F;
    /** Lo que dura una mano abierta tras un parry, y clavada tras fallar el puñetazo; y lo que le duele de más a la abierta si le pega el otro. */
    public static final int PALMA = 110, CLAVADA = 55;
    private static final float DEL_OTRO = 1.4F;
    public static final int HUNDE = 14;
    private static final double ANDA = 0.2;
    /** Minecraft no deja a nadie pasar de 1024 de vida, por mucho que se le ponga: para que aguante como si tuviera {@code VIDA}, se le resta a cada golpe. */
    private static final float TOPE = 1024, VIDA = 3200;
    private static final int[] DOS = {24, 44};

    private boolean ataca, fingiendo, ventaja;
    private float mira, dureza = TOPE / VIDA;
    private ServerPlayer tocada;
    private int abre;
    private Player parador;
    /** Solo cliente: de 0, cerrada, a 1, con la palma al aire. */
    public float palma, palmaAntes;

    public Caido(EntityType<? extends Caido> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, TOPE)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder datos) {
        super.defineSynchedData(datos);
        datos.define(PAPEL, (byte) 0);
        datos.define(GESTO, (byte) CALLA);
        datos.define(DELATADA, false);
        datos.define(TAPADO, false);
        datos.define(RAJADO, 0F);
    }

    @Override
    public void ajustar(Dificultad d) {
        super.ajustar(d);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(TOPE);
        setHealth(getMaxHealth());
        dureza = TOPE / VIDA / d.vida;
    }

    /** Lo que le llega de cada golpe, sin contar sus defensas. */
    public float dureza() { return dureza; }

    // el aguante no lo tumba: para eso están las reglas de cada fase
    @Override protected float aguanteMaximo() { return 4000; }
    @Override protected double seDetieneA() { return 2.8; }
    @Override public int almas() { return esCopia() ? 0 : 240; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPickable() { return papel() != Papel.NADA && super.isPickable(); }
    @Override protected void doPush(Entity e) { if (papel() != Papel.NADA && !(e instanceof Player)) super.doPush(e); }
    @Override public boolean oculto() { return papel() == Papel.NADA; }
    @Override public AABB getBoundingBoxForCulling() { return super.getBoundingBoxForCulling().inflate(3, 2, 3); }

    // --- Qué parte es -----------------------------------------------------------------------------------------

    public Papel papel() { return Papel.TODOS[entityData.get(PAPEL)]; }

    /** Deja lo que fuera y pasa a ser otra cosa. {@code giro}: hacia dónde da la cara. */
    public void ser(Papel p, float giro) {
        entityData.set(PAPEL, (byte) p.ordinal());
        entityData.set(DELATADA, false);
        entityData.set(TAPADO, false);
        entityData.set(RAJADO, 0F);
        ataca = fingiendo = ventaja = false;
        tocada = null;
        abre = 0;
        parador = null;
        if (p == Papel.MANO) tapar(true);
        mira = giro;
        andar(false);
        if (accion() != Accion.CAMBIAR && accion() != Accion.RENDIDO) iniciar(Accion.NINGUNA);
        encarar();
    }

    private void encarar() {
        setYRot(mira);
        yBodyRot = yHeadRot = mira;
    }

    public void andar(boolean si) {
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(si ? ANDA : 0);
        if (!si) getNavigation().stop();
    }

    public void tapar(boolean si) { if (entityData.get(TAPADO) != si) entityData.set(TAPADO, si); }
    /** Mientras su hermana sopla y alguien para el viento, le duele más. */
    public void ventaja(boolean si) { ventaja = si; }
    public void atacar(boolean si) { ataca = si; }
    public void contenerse(int ticks) { esperaAtaque = Math.max(esperaAtaque, ticks); }
    @Override public boolean cubierto(Player j) { return entityData.get(TAPADO) && !indefenso(); }

    // --- El nudo -----------------------------------------------------------------------------------------------

    /** De 0, entero, a 1: a punto de partirse. */
    public float rajado() { return entityData.get(RAJADO); }
    public void rajar(float cuanto) { entityData.set(RAJADO, Math.clamp(cuanto, 0, 1)); }

    // --- Las manos -----------------------------------------------------------------------------------------------

    /** Con la palma al aire: solo se la abre un parry. */
    public boolean palmaArriba() { return papel() == Papel.MANO && delatada(); }
    /** Quién se la ha abierto, o null. */
    public Player parador() { return palmaArriba() ? parador : null; }

    private void abrir(int ticks, Player quien) {
        abre = Math.max(abre, ticks);
        tapar(false);
        andar(false);
        contenerse(ticks + 14);
        if (quien == null) return;
        parador = quien;
        delatar();
        playSound(SoundEvents.SHIELD_BREAK, 1.6F, 0.6F);
        Efecto.sobre(this, Efecto.Clase.LUZ, 16);
    }

    /** Las dos a la vez: tardan más en cerrarse. */
    public void prorrogar(int ticks) { if (palmaArriba()) abrir(abre + ticks, null); }

    private void cerrar() {
        abre = 0;
        parador = null;
        entityData.set(DELATADA, false);
        tapar(true);
        andar(ataca);
        playSound(SoundEvents.GLASS_STEP, 1.6F, 0.4F);
    }

    @Override
    public void sufrirParry(Player j) {
        super.sufrirParry(j);
        if (papel() != Papel.MANO) return;
        iniciar(Accion.TAMBALEO);
        abrir(PALMA, j);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) return;
        palmaAntes = palma;
        palma += ((palmaArriba() ? 1 : 0) - palma) * 0.3F;
    }

    // --- Las caras ----------------------------------------------------------------------------------------------

    public int gesto() { return entityData.get(GESTO); }
    public void gesto(int cual) { entityData.set(GESTO, (byte) cual); }
    public boolean delatada() { return entityData.get(DELATADA); }
    public void delatar() { if (!delatada()) entityData.set(DELATADA, true); }

    /** David solo distingue a la que llora y Daniel a la que ríe: la otra les parece callada. */
    public static int visto(int gesto, boolean delatada, Hermano h) { return !delatada && gesto == (h == Hermano.CAMPANERO ? RIE : LLORA) ? CALLA : gesto; }
    public int visto(Hermano h) { return visto(gesto(), delatada(), h); }

    /** Hasta que alguien la señale con un golpe, no le duele nada. */
    public void fingir(boolean si) {
        fingiendo = si;
        tocada = null;
    }
    /** Quién la ha señalado, una sola vez. */
    public ServerPlayer gastarTocada() {
        ServerPlayer j = tocada;
        tocada = null;
        return j;
    }

    /** Vuelve al hielo. */
    public void hundirse() {
        if (papel() == Papel.NADA || hundiendose()) return;
        ataca = fingiendo = false;
        andar(false);
        iniciar(Accion.ESCRIBIR);
        playSound(SoundEvents.GLASS_BREAK, 1, 0.5F);
    }
    public boolean hundiendose() { return accion() == Accion.ESCRIBIR; }

    // --- Lo que le duele -------------------------------------------------------------------------------------------

    @Override
    public boolean isInvulnerableTo(DamageSource fuente) {
        return super.isInvulnerableTo(fuente) || (papel() == Papel.NADA || hundiendose()) && !fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        if (level().isClientSide || !(fuente.getEntity() instanceof Player j) || fuente.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || isInvulnerableTo(fuente)) return super.hurt(fuente, dano);
        if (fingiendo) {
            if (tocada == null && j instanceof ServerPlayer s) tocada = s;
            playSound(SoundEvents.GLASS_HIT, 1, 0.6F);
            return false;
        }
        boolean nudo = papel() == Papel.NUDO || papel() == Papel.COSTILLA;
        dano *= dureza;
        if (cubierto(null)) {
            dano *= A_TAPADO;
            playSound(SoundEvents.GLASS_HIT, 1.2F, 0.5F);
        } else if (ventaja) dano *= A_ABIERTO;
        else if (parador() != null && parador() != j) dano *= DEL_OTRO;
        float cabe = NUDO * getMaxHealth();
        if (nudo) {
            dano = Math.min(dano, (1 - rajado()) * cabe);
            if (dano <= 0) {
                playSound(SoundEvents.GLASS_HIT, 1.2F, 1.4F);
                return false;
            }
        }
        float antes = getHealth();
        boolean dio = super.hurt(fuente, dano);
        // lo que le quite, no lo que le tiren: a dos golpes seguidos solo les vale el mayor
        if (nudo && dio) {
            float queda = rajado() + (antes - getHealth()) / cabe;
            rajar(queda > 0.995F ? 1 : queda);
        }
        return dio;
    }

    /** No muere aquí: se recoge en el hielo. */
    @Override
    public void vencer(ServerPlayer j) {
        if (!isAlive()) return;
        Almas.repartir(j, this, almas());
        discard();
    }

    @Override public void desvanecer() { discard(); }

    // --- Ataques -----------------------------------------------------------------------------------------------------

    @Override
    protected void mirar(LivingEntity o, float maximo) { if (suelta() && !palmaArriba()) super.mirar(o, maximo); }
    /** De una pieza: puede ir detrás de alguien. */
    private boolean suelta() { return papel() == Papel.CARA || papel() == Papel.MANO; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        // solo la cara o la mano que pelea sigue a alguien
        if (!suelta() || !ataca) encarar();
        if (abre > 0 && --abre == 0 && papel() == Papel.MANO) cerrar();
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a == Accion.ESCRIBIR && t >= HUNDE) ser(Papel.NADA, mira);
    }

    @Override public int ticksAviso(Accion a) { return switch (a) { case ATAQUE -> 26; case ATAQUE_DOBLE -> DOS[0]; default -> 40; }; }
    @Override protected int ticksAtaque(Accion a) { return switch (a) { case ATAQUE -> 48; case ATAQUE_DOBLE -> 66; default -> 64; }; }
    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOS : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (!ataca || distancia > 4.6) return null;
        // en una repisa no hay adónde apartarse
        if (papel() == Papel.COSTILLA) return Accion.ATAQUE;
        if (palmaArriba()) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 && suelta() ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        boolean cara = suelta();
        switch (a) {
            // la cara muerde; el nudo tira del hielo y salta en esquirlas
            case ATAQUE -> {
                if (t == 6) playSound(cara ? SoundEvents.WARDEN_AMBIENT : SoundEvents.GLASS_STEP, 2, 0.5F);
                if (t == ticksAviso(a) - 3 && cara) avanzar(0.5);
                if (t != ticksAviso(a)) return;
                playSound(papel() == Papel.MANO ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : cara ? SoundEvents.EVOKER_FANGS_ATTACK : SoundEvents.GLASS_BREAK, 1.8F, 0.6F);
                golpear(cara ? 5 : 4.6F, cara ? 80 : 360, 1);
            }
            case ATAQUE_DOBLE -> {
                if (t != DOS[0] && t != DOS[1]) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, t == DOS[0] ? 0.5F : 0.4F);
                golpear(5, 150, 0.75F);
                avanzar(0.25);
            }
            // todo el hielo de alrededor se levanta
            case ATAQUE_IMPARABLE -> {
                if (t == 8) playSound(SoundEvents.WARDEN_SONIC_CHARGE, 1.4F, 0.6F);
                if (t != ticksAviso(a)) return;
                pisar(5.6F, 1.35F);
                Efecto.sobre(this, Efecto.Clase.PISOTON, 1.8F);
                Efecto.sobre(this, Efecto.Clase.HIELO_ROTO, 2);
                // el puño se queda un momento metido en el hielo
                if (papel() == Papel.MANO) abrir(CLAVADA, null);
            }
            default -> { }
        }
    }

    @Override protected Efecto.Clase alSurgir() { return Efecto.Clase.HIELO_ROTO; }
    @Override protected SoundEvent rugido() { return SoundEvents.WARDEN_ROAR; }
    /** Cuál calla lo tienen que averiguar ellos: ninguna hace ruido por su cuenta. */
    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return suelta() ? SoundEvents.WARDEN_HURT : SoundEvents.GLASS_BREAK; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WARDEN_DEATH; }
    @Override public float getVoicePitch() { return 0.5F; }
}
