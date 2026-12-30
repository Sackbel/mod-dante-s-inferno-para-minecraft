package com.nueveabismos.circulo;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Gelido;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * «java espaldas cada», en una pelea: se levanta una ventisca que ciega. Si los hermanos se ponen espalda con espalda, cada uno mirando a un lado, nada los
 * toca, y al poco la rechazan sobre los enemigos y les parte el hielo; si no, los hiela a los dos.
 */
public final class Espaldas implements Ganchos.Accion {
    public static final int PRIMERA = 160, AVISO = 50, DURA = 130, JUNTOS = 36;
    public static final double CERCA = 2.6;
    private static final double ONDA = 8;
    private static final float DANO = 12, AGUANTE = 26, HIELA = 5;

    private int cada, reloj, proxima = PRIMERA, queda = -1, juntos;

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    public boolean soplando() { return queda >= 0; }

    /** Cada uno tiene al otro a la espalda. Se mira la cámara: con el arma en la mano, el cuerpo se tuerce. */
    public static boolean espaldas(ServerPlayer a, ServerPlayer b) { return a.distanceTo(b) < CERCA && detras(a, b) && detras(b, a); }

    private static boolean detras(ServerPlayer j, ServerPlayer otro) {
        float hacia = (float) (Mth.atan2(otro.getZ() - j.getZ(), otro.getX() - j.getX()) * Mth.RAD_TO_DEG) - 90;
        return Mth.degreesDifferenceAbs(Paquetes.vista(j), hacia) > 105;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        boolean sigue = Reglas.enPie(todos) && c.enemigos().stream().anyMatch(EnemigoAbismo::isAlive);
        if (!soplando()) {
            if (reloj < proxima) return false;
            // sin los dos en pie, o ya sin enemigos, no sopla
            if (!sigue) {
                proxima = reloj + 20;
                return false;
            }
            queda = AVISO + DURA;
            juntos = 0;
        } else if (!sigue) {
            dejar();
            return false;
        }
        ServerPlayer a = todos.get(0), b = todos.get(1);
        boolean ya = espaldas(a, b);
        for (ServerPlayer j : todos) {
            soplo(c, j);
            if (queda % 20 == 0) Reglas.decir(j, ya ? "regla.espaldas.aguanta" : a.distanceTo(b) < CERCA ? "regla.espaldas.vuelve" : "regla.espaldas");
        }
        if (queda % 25 == 0) Reglas.sonar(c, a.position().lerp(b.position(), 0.5), SoundEvents.PHANTOM_FLAP, 3, 0.4F);
        if (ya) {
            juntos++;
            // mientras se cubren, no entra nada
            for (ServerPlayer j : todos) Combate.proteger(j, 3);
            if (juntos % 9 == 1) {
                Reglas.sonar(c, a.position(), SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4F, 0.7F + juntos * 0.02F);
                Efecto.sobre(a, Efecto.Clase.LAZO, 0, b.getId(), 14);
            }
        }
        if (juntos >= JUNTOS) rechazar(c, todos);
        else if (--queda < 0) helar(c, todos);
        return false;
    }

    /** Nieve de lado, más espesa cuando ya ha llegado. Cada uno ve la suya. */
    private void soplo(Circulo c, ServerPlayer j) {
        boolean encima = queda < DURA;
        if (!encima && reloj % 2 != 0) return;
        Vec3 p = j.position();
        for (int i = 0; i < (encima ? 5 : 2); i++) c.mundo().sendParticles(j, i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, false,
                p.x + 7 - c.azar().nextDouble() * 6, p.y + 0.3 + c.azar().nextDouble() * 3, p.z + c.azar().nextDouble() * 12 - 6, 0, -1, 0, 0.15, encima ? 0.8 : 0.4);
    }

    private void rechazar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = todos.get(0);
        Vec3 p = j.position().lerp(todos.get(1).position(), 0.5);
        dejar();
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, p.add(0, 1, 0), 40);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1.8F);
        Reglas.sonar(c, p, SoundEvents.GLASS_BREAK, 1.6F, 0.6F);
        Reglas.sonar(c, p, SoundEvents.BELL_BLOCK, 1.6F, 1.2F);
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e.isAlive() && !e.surgiendo() && e.distanceToSqr(p) < ONDA * ONDA) {
            if (e instanceof Gelido g) g.partir(j);
            Combate.golpeDevuelto(j, e, DANO, AGUANTE);
            if (e.isAlive()) e.derribar();
        }
        for (ServerPlayer o : todos) Reglas.decir(o, "regla.espaldas.bien");
    }

    /** Nunca mata: solo los deja ateridos un momento. */
    private void helar(Circulo c, List<ServerPlayer> todos) {
        dejar();
        for (ServerPlayer j : todos) {
            float duele = Math.min(HIELA, j.getHealth() - 1);
            if (duele > 0) {
                j.invulnerableTime = 0;
                j.hurt(j.damageSources().generic(), duele);
            }
            j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false, false));
            Reglas.sonar(c, j.position(), SoundEvents.PLAYER_HURT_FREEZE, 1.6F, 0.7F);
            Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, j.position().add(0, 1, 0), 0.6F);
            Reglas.decir(j, "regla.espaldas.mal");
        }
    }

    private void dejar() {
        queda = -1;
        juntos = 0;
        proxima = reloj + cada;
    }

    @Override public void acabar(Circulo c) { dejar(); }
}
