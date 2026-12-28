package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Alguien que baja con los hermanos. Va por donde han pasado ellos, así que nunca se pierde ni se cae; en las peleas y cuando se separan
 * se quita de en medio, y vuelve después.
 */
public final class Compania {
    private static final double CERCA = 3.2, LEJOS = 14, PASO = 0.7, SITIO = 2.2;
    private static final int HUELLAS = 40;
    private final Deque<Vec3> huellas = new ArrayDeque<>();
    private Vecino e;
    /** Puesto en un sitio por una escena o a la espera de ella: no sigue a nadie. */
    private boolean quieto;

    /** Cada tick sin pelea. {@code quien}: null si ahora no va nadie. */
    void seguir(Circulo c, Quien quien, List<ServerPlayer> todos) {
        if (quien == null) {
            huellas.clear();
            if (!quieto) irse(c);
            return;
        }
        quieto = false;
        ServerPlayer guia = todos.stream().filter(j -> Hermano.de(j) == Hermano.SEPULTURERO).findFirst().orElse(todos.get(0));
        pisar(guia);
        double lejos = e == null || e.isRemoved() ? 99 : e.position().distanceTo(guia.position());
        if (lejos > LEJOS) {
            aparecer(c, quien, todos);
            return;
        }
        // lo que ya ha dejado atrás no le sirve
        while (!huellas.isEmpty() && huellas.peek().distanceTo(e.position()) < 0.4) huellas.poll();
        if (e.andando()) return;
        if (lejos <= CERCA || huellas.isEmpty()) e.mirar(guia);
        else e.andar(lejos > 6 ? 0.3 : 0.17, huellas.poll());
    }

    private void pisar(ServerPlayer j) {
        if (!j.onGround() || Caidos.caido(j) || !huellas.isEmpty() && huellas.peekLast().distanceTo(j.position()) < PASO) return;
        huellas.add(j.position());
        if (huellas.size() > HUELLAS) huellas.poll();
    }

    /** En la última huella que no pise nadie y que siga teniendo suelo. */
    private void aparecer(Circulo c, Quien quien, List<ServerPlayer> todos) {
        for (Iterator<Vec3> i = huellas.descendingIterator(); i.hasNext(); ) {
            Vec3 p = i.next();
            if (todos.stream().anyMatch(j -> j.position().distanceTo(p) < SITIO) || c.mundo().getBlockState(BlockPos.containing(p.x, p.y - 0.2, p.z)).isAir()) continue;
            crear(c, quien, p, todos.get(0).position(), Postura.DE_PIE);
            Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, p, 0.6F);
            while (!huellas.isEmpty() && huellas.poll() != p) { }
            return;
        }
    }

    /** Empieza una pelea. */
    void apartar(Circulo c, List<ServerPlayer> todos) {
        if (!quieto) irse(c);
        for (ServerPlayer j : todos) if (Hermano.de(j) == Hermano.SEPULTURERO) pisar(j);
    }

    private void irse(Circulo c) {
        if (e == null) return;
        if (!e.isRemoved()) Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, e.position(), 0.6F);
        e.discard();
        e = null;
    }

    private void crear(Circulo c, Quien quien, Vec3 p, Vec3 mira, Postura postura) {
        if (e != null) e.discard();
        e = vecino(c, quien, p, mira, postura);
    }

    /** Uno suelto. */
    static Vecino vecino(Circulo c, Quien quien, Vec3 p, Vec3 mira, Postura postura) {
        Vecino v = Registros.VECINO.get().create(c.mundo());
        v.quien(quien);
        v.postura(postura);
        v.setNoGravity(true);
        v.setPos(p);
        v.encarar(mira);
        v.setOldPosAndRot();
        c.mundo().addFreshEntity(v);
        return v;
    }

    /** Se queda ahí hasta que vuelva a seguir a los hermanos. */
    public Vecino poner(Circulo c, Quien quien, Vec3 p, Vec3 mira, Postura postura) {
        crear(c, quien, p, mira, postura);
        huellas.clear();
        quieto = true;
        return e;
    }

    public Vecino quien() { return e; }

    void quitar() {
        if (e != null) e.discard();
        e = null;
        quieto = false;
        huellas.clear();
    }
}
