package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.juego.Hermano;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java rina cada», en una pelea: dos Furiosos se enzarzan entre ellos. Si los dos hermanos se meten, uno poco después del otro, los tumban a ambos;
 * si se mete solo uno, se vuelven los dos contra él; y si nadie los separa, salen de ahí más furiosos que nunca.
 */
public final class Rina implements Ganchos.Accion {
    public static final int PRIMERA = 120, DURA = 260, VENTANA = 90;
    private static final double JUNTOS = 13;

    private int cada, reloj, proxima = PRIMERA, queda, ventana;
    private Furioso uno, dos;

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    public Furioso uno() { return uno; }
    public Furioso dos() { return dos; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (uno == null) {
            if (reloj < proxima) return false;
            // si no hay pareja, lo vuelve a mirar al cabo de un segundo
            if (!Reglas.enPie(todos) || !elegir(c)) {
                proxima = reloj + 20;
                return false;
            }
        }
        if (!uno.isAlive() || !dos.isAlive() || uno.isRemoved() || dos.isRemoved()) {
            dejar();
            return false;
        }
        Set<Hermano> metidos = EnumSet.noneOf(Hermano.class);
        metidos.addAll(uno.metidos());
        metidos.addAll(dos.metidos());
        ventana = metidos.isEmpty() ? 0 : ventana + 1;
        Vec3 medio = uno.position().lerp(dos.position(), 0.5);
        if (queda % 20 == 0) {
            Efecto.sobre(uno, Efecto.Clase.LAZO, 0, dos.getId(), 30);
            for (ServerPlayer j : todos) Reglas.decir(j, metidos.isEmpty() ? "regla.rina" : metidos.contains(Hermano.de(j)) ? "regla.rina.aguanta" : "regla.rina.otro");
        }
        if (metidos.size() > 1) {
            Furioso a = uno, b = dos;
            dejar();
            for (Furioso f : List.of(a, b)) f.perderAguante(1000, true);
            Efecto.en(c.mundo(), Efecto.Clase.LUZ, medio.add(0, 1, 0), 40);
            Reglas.sonar(c, medio, SoundEvents.BELL_BLOCK, 1.4F, 1.4F);
            for (ServerPlayer j : todos) Reglas.decir(j, "regla.rina.bien");
        } else if (ventana > VENTANA) {
            ServerPlayer quien = todos.stream().filter(j -> metidos.contains(Hermano.de(j))).findFirst().orElse(null);
            acabarMal(todos, "regla.rina.solo", quien);
        } else if (--queda <= 0) acabarMal(todos, "regla.rina.mal", null);
        return false;
    }

    /** Los dos que estén libres y más cerca el uno del otro. */
    private boolean elegir(Circulo c) {
        List<Furioso> l = c.enemigos().stream().filter(e -> e instanceof Furioso f && f.libre()).map(e -> (Furioso) e).toList();
        double mejor = JUNTOS * JUNTOS;
        for (int i = 0; i < l.size(); i++) for (int k = i + 1; k < l.size(); k++) {
            double d = l.get(i).distanceToSqr(l.get(k));
            if (d >= mejor) continue;
            mejor = d;
            uno = l.get(i);
            dos = l.get(k);
        }
        if (uno == null) return false;
        uno.renir(dos);
        dos.renir(uno);
        queda = DURA;
        ventana = 0;
        Reglas.sonar(c, uno.position(), SoundEvents.DROWNED_HURT_WATER, 2, 0.5F);
        return true;
    }

    private void acabarMal(List<ServerPlayer> todos, String dice, ServerPlayer contra) {
        Furioso a = uno, b = dos;
        dejar();
        for (Furioso f : List.of(a, b)) {
            f.enfurecer(Furioso.IRA_MAXIMA);
            if (contra != null && f.canAttack(contra)) f.setTarget(contra);
        }
        for (ServerPlayer j : todos) Reglas.decir(j, dice);
    }

    private void dejar() {
        for (EnemigoAbismo e : new EnemigoAbismo[] {uno, dos}) if (e instanceof Furioso f) {
            Efecto.sobre(f, Efecto.Clase.LAZO, 0, 0, 0);
            f.renir(null);
        }
        uno = dos = null;
        proxima = reloj + cada;
    }

    @Override public void acabar(Circulo c) { dejar(); }
}
