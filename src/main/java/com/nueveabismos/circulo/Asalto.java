package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Impostor;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java asalto sala z0 z1 [izquierda|derecha] olvidado*3 [/ impostor*2 ...]»: una pelea para uno solo, dentro de su parte de un «separados». Salen por tandas entre esas dos
 * alturas de la sala (y, si se dice, en esa mitad: la izquierda es +X) y acaba al caer todos. Los que copian a un hermano, ahí copian al que no está.
 */
public final class Asalto implements Ganchos.Accion {
    /** Entre las dos mitades no pasan de los 16 de una pelea. */
    private static final int TOPE = 7, ENTRE = 9, RESPIRO = 26;
    private Sala sala;
    private int z0, z1, lado, tanda, espera = 10, reloj;
    private final List<List<Orden.Grupo>> tandas = new ArrayList<>();
    private final List<Orden.Grupo> porSalir = new ArrayList<>();
    private final List<EnemigoAbismo> vivos = new ArrayList<>();

    @Override
    public void empezar(Circulo c, List<String> datos) {
        sala = c.obra().salas.get(datos.get(0));
        z0 = Integer.parseInt(datos.get(1));
        z1 = Integer.parseInt(datos.get(2));
        List<Orden.Grupo> g = new ArrayList<>();
        tandas.add(g);
        lado = datos.get(3).equals("izquierda") ? 1 : datos.get(3).equals("derecha") ? -1 : 0;
        for (String w : datos.subList(lado == 0 ? 3 : 4, datos.size())) {
            if (w.equals("/")) tandas.add(g = new ArrayList<>());
            else g.add(Orden.grupo(sala, w));
        }
    }

    @Override public List<EnemigoAbismo> suyos() { return vivos; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        // si se le va la conexión, se le espera
        if (todos.isEmpty()) return false;
        ServerPlayer j = todos.get(0);
        reloj++;
        vivos.removeIf(e -> {
            if (e.isAlive() && e.getY() < c.en(sala.id, 0, 0, 0).y - 4) e.despenarse();
            return !e.isAlive() || e.isRemoved();
        });
        for (EnemigoAbismo e : vivos) {
            e.atender(j);
            if (reloj % 40 == 0 && j.onGround() && !Caidos.caido(j) && e.perdido(todos)) e.recuperar(j.position());
        }
        if (espera > 0) espera--;
        else if (!porSalir.isEmpty()) {
            if (vivos.size() < TOPE) sacar(c, j, porSalir.remove(porSalir.size() - 1));
        } else if (vivos.size() <= (tanda < tandas.size() && tanda > 0 ? 1 : 0)) {
            if (tanda >= tandas.size()) return true;
            for (Orden.Grupo g : tandas.get(tanda++)) for (int i = 0; i < g.cuantos(); i++) porSalir.add(g);
            espera = tanda > 1 ? RESPIRO : 0;
            Reglas.sonar(c, j.position(), SoundEvents.SOUL_ESCAPE.value(), 2, 0.5F);
        }
        return false;
    }

    private void sacar(Circulo c, ServerPlayer j, Orden.Grupo g) {
        espera = ENTRE;
        EnemigoAbismo e = g.tipo().create(c.mundo());
        if (e == null) return;
        e.ajustar(c.progreso().dificultad());
        Vec3 p = sitio(c, j);
        e.moveTo(p.x, p.y, p.z, 180, 0);
        e.setPersistenceRequired();
        if (e instanceof Impostor i) i.copiar(Hermano.de(j) == Hermano.CAMPANERO ? Hermano.SEPULTURERO : Hermano.CAMPANERO);
        c.mundo().addFreshEntity(e);
        e.surgir();
        e.atender(j);
        vivos.add(e);
    }

    /** Dentro de esas dos alturas, a unos pasos de él y no encima de otro. */
    private Vec3 sitio(Circulo c, ServerPlayer j) {
        Vec3 mejor = null;
        double nota = -Double.MAX_VALUE;
        int n = sala.claros.size();
        for (int k = 0; k < 400 && (k < 60 || mejor == null); k++) {
            BlockPos p = BlockPos.of(sala.claros.getLong(c.azar().nextInt(n)));
            if (p.getZ() < sala.z + z0 || p.getZ() > sala.z + z1 || (p.getX() - sala.x) * lado < 0 || !c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) continue;
            Vec3 q = Vec3.atBottomCenterOf(p.offset(c.origen()));
            double d = q.distanceTo(j.position()), junto = 4;
            for (EnemigoAbismo e : vivos) junto = Math.min(junto, e.position().distanceTo(q));
            double v = junto * 2 - Math.abs(d - 7) + (d < 3 ? -20 : 0);
            if (v <= nota) continue;
            nota = v;
            mejor = q;
        }
        return mejor != null ? mejor : j.position();
    }

    @Override
    public void acabar(Circulo c) {
        vivos.forEach(EnemigoAbismo::discard);
        vivos.clear();
        porSalir.clear();
    }
}
