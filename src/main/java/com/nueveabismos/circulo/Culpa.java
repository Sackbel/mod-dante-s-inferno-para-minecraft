package com.nueveabismos.circulo;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java culpa cada», en una pelea: a un hermano le cae la culpa encima. Si el otro se le arrima y aguantan juntos un momento, se rompe y tumba a los enemigos
 * que tengan alrededor; si nadie va con él, le duele y los enemigos se crecen. Toca una vez a cada uno.
 */
public final class Culpa implements Ganchos.Accion {
    public static final int PRIMERA = 140, DURA = 200, JUNTOS = 40;
    public static final double CERCA = 3.2;
    private static final double ONDA = 6;
    private static final float DANO = 14, AGUANTE = 26, PESA = 6;

    private int cada, reloj, proxima = PRIMERA, queda, juntos, veces;
    private ServerPlayer culpable;

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    public ServerPlayer culpable() { return culpable; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (culpable != null && (!todos.contains(culpable) || !Reglas.enPie(todos))) dejar();
        if (culpable == null) {
            if (reloj < proxima) return false;
            // sin los dos en pie, o ya sin enemigos, no toca a nadie
            if (!Reglas.enPie(todos) || c.enemigos().stream().noneMatch(EnemigoAbismo::isAlive)) {
                proxima = reloj + 20;
                return false;
            }
            if (veces == 0) veces = c.azar().nextInt(2);
            culpable = todos.get(veces++ % todos.size());
            queda = DURA;
            juntos = 0;
            Efecto.sobre(culpable, Efecto.Clase.SENTENCIA, 0, (float) CERCA, DURA);
            Reglas.sonar(c, culpable.position(), SoundEvents.SOUL_ESCAPE.value(), 3, 0.5F);
            Reglas.sonar(c, culpable.position(), SoundEvents.BELL_RESONATE, 1.4F, 0.5F);
        }
        ServerPlayer j = culpable, otro = todos.stream().filter(o -> o != j).findFirst().orElseThrow();
        boolean cerca = j.distanceTo(otro) < CERCA;
        if (cerca) {
            juntos++;
            if (juntos % 10 == 1) Reglas.sonar(c, j.position(), SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, 0.7F + juntos * 0.02F);
        }
        if (queda % 20 == 0) {
            Efecto.sobre(j, Efecto.Clase.LAZO, 0, otro.getId(), 30);
            Reglas.decir(j, "regla.culpa");
            Reglas.decir(otro, cerca ? "regla.culpa.aguanta" : "regla.culpa.otro");
        }
        if (juntos >= JUNTOS) romper(c, todos);
        else if (--queda <= 0) pesar(c, todos);
        return false;
    }

    private void romper(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = culpable;
        Vec3 p = j.position();
        dejar();
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, p.add(0, 1, 0), 40);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1.6F);
        Reglas.sonar(c, p, SoundEvents.GLASS_BREAK, 1.4F, 0.6F);
        Reglas.sonar(c, p, SoundEvents.BELL_BLOCK, 1.6F, 1.3F);
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e.isAlive() && e.distanceToSqr(p) < ONDA * ONDA) {
            Combate.golpeDevuelto(j, e, DANO, AGUANTE);
            if (e.isAlive()) e.derribar();
        }
        for (ServerPlayer o : todos) Reglas.decir(o, "regla.culpa.bien");
    }

    /** Nunca mata: la culpa solo pesa. */
    private void pesar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = culpable;
        dejar();
        float duele = Math.min(PESA, j.getHealth() - 1);
        if (duele > 0) {
            j.invulnerableTime = 0;
            j.hurt(j.damageSources().generic(), duele);
        }
        Reglas.sonar(c, j.position(), SoundEvents.WARDEN_HEARTBEAT, 3, 0.5F);
        for (EnemigoAbismo e : c.enemigos()) if (e.isAlive()) e.azuzar();
        for (ServerPlayer o : todos) Reglas.decir(o, "regla.culpa.mal");
    }

    private void dejar() {
        if (culpable != null) for (Efecto.Clase k : new Efecto.Clase[] {Efecto.Clase.LAZO, Efecto.Clase.SENTENCIA}) Efecto.sobre(culpable, k, 0, 0, 0);
        culpable = null;
        proxima = reloj + cada;
    }

    @Override public void acabar(Circulo c) { dejar(); }
}
