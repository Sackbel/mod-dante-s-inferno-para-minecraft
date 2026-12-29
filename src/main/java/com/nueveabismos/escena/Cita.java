package com.nueveabismos.escena;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Escena.Final;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Progreso;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** Aviso que espera a los dos hermanos para empezar una escena, en un sitio o junto a un jefe con la vida ya baja. */
public final class Cita {
    public static final double RADIO = 5;
    private static final int DESCANSO = 40, ESPERA_SITIO = 200;
    /** La que está a la vista. */
    private static Cita abierta;

    private final Supplier<Escena> escena;
    private final Supplier<Vec3> donde;
    private final double radio;
    private final EnemigoAbismo jefe;
    private final float limite;
    private final Runnable alAcabar;
    private final Set<UUID> listos = new HashSet<>();
    private boolean sola, acabada;
    private int punto, descanso, reloj, espera;
    private List<ServerPlayer> todos = List.of();

    private Cita(Supplier<Escena> escena, Supplier<Vec3> donde, double radio, EnemigoAbismo jefe, float parte, Runnable alAcabar) {
        this.escena = escena;
        this.donde = donde;
        this.radio = radio;
        this.jefe = jefe;
        this.alAcabar = alAcabar;
        limite = jefe == null ? 0 : jefe.getMaxHealth() * parte;
        if (jefe != null) jefe.limitar(limite);
    }

    public static Cita en(Vec3 donde, Supplier<Escena> escena, Runnable alAcabar) { return new Cita(escena, () -> donde, RADIO, null, 0, alAcabar); }

    /**
     * El jefe no baja de esa parte de su vida hasta superar la escena. Al llegar se rinde y sale el aviso; si se falla, recupera
     * vida y hay que quitársela. {@code alAcabar} decide si después muere o sigue peleando.
     */
    public static Cita jefe(EnemigoAbismo jefe, float parte, Supplier<Escena> escena, Runnable alAcabar) {
        return new Cita(escena, () -> jefe.position().add(0, jefe.getBbHeight() * 0.7, 0), RADIO + jefe.getBbWidth() / 2, jefe, parte, alAcabar);
    }

    /** Empieza en cuanto están los dos, sin aviso. */
    public Cita sinAviso() {
        sola = true;
        return this;
    }

    public boolean acabada() { return acabada; }
    public boolean estaAbierta() { return abierta == this; }

    public void tick(List<ServerPlayer> todos, Progreso p, Dificultad d) {
        if (acabada || Escenas.activa()) return;
        this.todos = todos;
        reloj++;
        if (descanso > 0) descanso--;
        boolean toca = todos.size() >= 2 && descanso == 0 && (jefe == null || jefe.isAlive() && jefe.getHealth() <= limite + 0.01F && !jefe.surgiendo());
        if (toca != estaAbierta() && !sola) {
            abierta = toca ? this : null;
            listos.clear();
            if (toca) {
                if (jefe != null) jefe.rendir();
                for (ServerPlayer j : todos) j.level().playSound(null, j.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1, 0.7F);
            }
            avisar();
        }
        if (!toca) return;
        if (!sola) {
            boolean cambia = listos.removeIf(id -> todos.stream().noneMatch(j -> j.getUUID().equals(id) && puede(j)));
            if (cambia || reloj % 10 == 0) avisar();
            if (!todos.stream().allMatch(j -> listos.contains(j.getUUID()))) return;
        }
        if (sola && !cargado() && espera++ < ESPERA_SITIO) return;
        if (!Escenas.iniciar(escena.get(), punto, todos, p, d, f -> alTerminar(f, d))) return;
        cerrar();
    }

    /** Las que empiezan solas: recién vuelto a un punto de control, lo que se ponga donde aún no se ha cargado el mundo no llega a verse. */
    private boolean cargado() {
        Vec3 p = donde.get();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
            if (!todos.get(0).serverLevel().isPositionEntityTicking(BlockPos.containing(p.x + x * 16, p.y, p.z + z * 16))) return false;
        return true;
    }

    private boolean puede(ServerPlayer j) { return !Caidos.caido(j) && j.position().distanceTo(donde.get().multiply(1, 0, 1).add(0, j.getY(), 0)) <= radio; }

    static void pulsar(ServerPlayer j) {
        if (abierta == null || Hermano.de(j) == Hermano.NINGUNO || !abierta.puede(j)) return;
        if (abierta.listos.add(j.getUUID())) abierta.avisar();
    }

    private void avisar() {
        Vec3 p = donde.get();
        for (ServerPlayer j : todos) {
            boolean otro = listos.stream().anyMatch(id -> !id.equals(j.getUUID()));
            Paquetes.enviar(j, new PaquetesEscena.Aviso(estaAbierta(), p, (float) radio, listos.contains(j.getUUID()), otro));
        }
    }

    private void cerrar() {
        if (!estaAbierta()) return;
        abierta = null;
        avisar();
    }

    private void alTerminar(Final f, Dificultad d) {
        if (f == Final.COMPLETA) {
            acabada = true;
            if (jefe != null) jefe.limitar(0);
            alAcabar.run();
        } else if (f == Final.FALLADA) {
            punto = Escenas.ultimoPunto();
            descanso = DESCANSO;
            if (jefe != null) jefe.rehacerse(jefe.getMaxHealth() * d.recupera);
        } else reiniciar();
    }

    /** Como si no hubiera pasado nada: se vuelve a empezar desde el principio. */
    private void reiniciar() {
        punto = 0;
        descanso = DESCANSO;
        listos.clear();
    }

    /** La zona se reinicia. */
    public void cancelar() {
        cerrar();
        acabada = true;
    }

    static void olvidar() { abierta = null; }
}
