package com.nueveabismos.entidad;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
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
 * ALTO: destripa. Arranca el nombre a un hermano y lo pone en una lápida, de la que nace un Lapidario. Mientras lo arranca, solo el otro puede salvarlo,
 * con un golpe pesado; sin nombre, los golpes de su dueño casi no la hieren. En la segunda fase va a por los dos a la vez.
 */
public class Partera extends Jefe {
    public static final int TICKS_ARRANCAR = 64;
    private static final int ESPERA = 170, ESPERA_CORTADO = 130;
    public static final float DANO_SIN_NOMBRE = 0.2F;
    private static final double LEJOS = 30;
    private static final int[] DOBLE = {18, 34};

    private int proxima = 110;
    private boolean temblor;
    private final Set<UUID> sinNombre = new HashSet<>();
    private final List<ServerPlayer> elegidos = new ArrayList<>(), arrancados = new ArrayList<>();

    public Partera(EntityType<? extends Partera> tipo, Level nivel) { super(tipo, nivel); }

    public static AttributeSupplier.Builder crearAtributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 800)
                .add(Attributes.MOVEMENT_SPEED, 0.215)
                .add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override protected float aguanteMaximo() { return 150; }
    @Override protected double seDetieneA() { return 2.3; }

    @Override
    public int ticksAviso(Accion a) {
        return switch (a) { case ATAQUE -> 24; case ATAQUE_DOBLE -> DOBLE[0]; default -> 34; };
    }

    @Override
    protected int ticksAtaque(Accion a) {
        return switch (a) { case ATAQUE -> 44; case ATAQUE_DOBLE -> 54; default -> 60; };
    }

    @Override protected int[] golpes(Accion a) { return a == Accion.ATAQUE_DOBLE ? DOBLE : super.golpes(a); }

    @Override
    public Accion elegirAtaque(double distancia) {
        if (distancia > 3.4) return null;
        int d = random.nextInt(10);
        return d < 3 ? Accion.ATAQUE_IMPARABLE : d < 6 ? Accion.ATAQUE_DOBLE : Accion.ATAQUE;
    }

    @Override
    protected void tickAtaque(Accion a, int t) {
        switch (a) {
            case ATAQUE -> {
                if (t != ticksAviso(a)) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.45F);
                golpear(3.5F, 150, 1);
            }
            case ATAQUE_DOBLE -> {
                // primero el cincel, corto y recto; después, la maza
                if (t == DOBLE[0]) {
                    playSound(SoundEvents.TRIDENT_THROW.value(), 1, 0.7F);
                    golpear(3.2F, 100, 0.6F);
                    avanzar(0.35);
                } else if (t == DOBLE[1]) {
                    playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.45F);
                    golpear(3.5F, 150, 0.9F);
                }
            }
            case ATAQUE_IMPARABLE -> {
                if (t != ticksAviso(a)) return;
                pisar(4.1F, 1.6F);
                Vec3 p = position().add(Vec3.directionFromRotation(0, getYRot()).scale(1.8));
                if (level() instanceof ServerLevel n) Efecto.en(n, Efecto.Clase.PISOTON, p, 1.4F);
                temblor = true;
            }
            default -> { }
        }
    }

    /** Si acaba de dar un mazazo que hace caer piedras. */
    public boolean gastarTemblor() {
        boolean si = temblor;
        temblor = false;
        return si && fase() > 1;
    }

    // --- Los nombres --------------------------------------------------------------------------------

    public boolean sinNombre(Player j) { return sinNombre.contains(j.getUUID()); }
    public void quitarNombre(ServerPlayer j) { sinNombre.add(j.getUUID()); }
    public void devolverNombre(UUID j) {
        sinNombre.remove(j);
        proxima = Math.max(proxima, Math.round(ESPERA * dificultad().espera));
    }

    /** A quiénes se los ha arrancado desde la última vez que se preguntó. */
    public List<ServerPlayer> arrancados() {
        if (arrancados.isEmpty()) return List.of();
        List<ServerPlayer> l = List.copyOf(arrancados);
        arrancados.clear();
        return l;
    }

    public List<ServerPlayer> elegidos() { return elegidos; }

    /** En la primera fase va a por quien persigue; en la segunda, a por los dos. */
    public boolean arrancar(List<ServerPlayer> hermanos) {
        List<ServerPlayer> a = hermanos.stream().filter(j -> j.isAlive() && !Caidos.caido(j) && distanceTo(j) < LEJOS && !sinNombre(j)).toList();
        // sin hermano que pueda impedirlo no sería justo
        if (hermanos.size() < 2 || a.size() < 2 || !sinNombre.isEmpty()) return false;
        elegidos.clear();
        if (fase() > 1) elegidos.addAll(a);
        else elegidos.add(getTarget() instanceof ServerPlayer j && a.contains(j) ? j : a.get(random.nextInt(a.size())));
        iniciar(Accion.CONJURAR);
        for (ServerPlayer j : elegidos) Efecto.sobre(j, Efecto.Clase.ARRANCAR, 0, getId(), TICKS_ARRANCAR);
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.4F, 0.6F);
        return true;
    }

    /** El golpe pesado de un hermano salva el nombre del otro, nunca el suyo. */
    @Override
    public float factorDano(Movimiento golpe, Player j) {
        if (accion() == Accion.CONJURAR && golpe.esFuerte()) salvar(j);
        return 1;
    }

    private void salvar(Player quien) {
        for (ServerPlayer j : List.copyOf(elegidos)) {
            if (j == quien) continue;
            elegidos.remove(j);
            Efecto.sobre(j, Efecto.Clase.ARRANCAR, 0, 0, 0);
            Efecto.sobre(j, Efecto.Clase.NOMBRE_ROTO, 1);
            playSound(SoundEvents.GLASS_BREAK, 1.2F, 0.7F);
            playSound(SoundEvents.BELL_BLOCK, 0.8F, 1.4F);
        }
        if (elegidos.isEmpty()) iniciar(Accion.TAMBALEO);
    }

    @Override
    protected void tickPropio(Accion a, int t) {
        super.tickPropio(a, t);
        if (a != Accion.CONJURAR) return;
        elegidos.removeIf(j -> j.isRemoved() || !j.isAlive() || Caidos.caido(j));
        if (elegidos.isEmpty()) {
            iniciar(Accion.NINGUNA);
            return;
        }
        mirar(elegidos.get(0), 12);
        if (t % 8 == 0) playSound(SoundEvents.GRINDSTONE_USE, 0.8F, 0.5F + t * 0.006F);
        if (t < TICKS_ARRANCAR) return;
        arrancados.addAll(elegidos);
        elegidos.clear();
        playSound(SoundEvents.EVOKER_CAST_SPELL, 1.4F, 0.5F);
        iniciar(Accion.NINGUNA);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        // aturdida, rendida o cortada: los nombres que tenía a medias vuelven solos
        if (accion() != Accion.CONJURAR && !elegidos.isEmpty()) {
            for (ServerPlayer j : elegidos) Efecto.sobre(j, Efecto.Clase.ARRANCAR, 0, 0, 0);
            elegidos.clear();
        }
        if (accion() == Accion.TAMBALEO) proxima = Math.max(proxima, ESPERA_CORTADO);
        if (proxima > 0 && sinNombre.isEmpty() && accion() != Accion.CONJURAR) proxima--;
    }

    /** Le toca arrancar otro, y nada se lo impide. */
    public boolean lista() { return proxima == 0 && accion() == Accion.NINGUNA && onGround() && getTarget() != null && sinNombre.isEmpty(); }

    @Override
    public void iniciar(Accion a) {
        if (a == Accion.CONJURAR) proxima = Math.round(ESPERA * dificultad().espera);
        super.iniciar(a);
    }

    @Override
    public boolean hurt(DamageSource fuente, float dano) {
        return super.hurt(fuente, fuente.getEntity() instanceof Player j && sinNombre(j) ? dano * DANO_SIN_NOMBRE : dano);
    }

    @Override public boolean cubierto(Player j) { return false; }
    @Override protected SoundEvent rugido() { return SoundEvents.RAVAGER_ROAR; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.WITCH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource fuente) { return SoundEvents.DEEPSLATE_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DEEPSLATE_BREAK; }
    @Override public float getVoicePitch() { return 0.55F; }
}
