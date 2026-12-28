package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * «java vendaval sala x z [campana]»: hay que llegar los dos allí mientras sopla a ráfagas de lado. Avisa antes. Quien tenga algo macizo a
 * barlovento, a dos bloques o menos, ni lo nota; y si el otro golpea la campana, amaina un rato.
 */
public final class Vendaval implements Ganchos.Accion {
    static final int CALMA = 60, AVISO = 24, RAFAGA = 44, AMAINA = 180;
    private static final double RADIO = 4;
    private static final float FUERZA = 0.085F;

    private Vec3 meta;
    private BlockPos campana;
    private Sala sala;
    private int reloj, quieto;
    /** De qué lado viene: cambia en cada ráfaga. */
    private int lado = 1;

    @Override
    public void empezar(Circulo c, List<String> datos) {
        sala = c.obra().salas.get(datos.get(0));
        meta = c.en(datos.get(0), Double.parseDouble(datos.get(1)), 0, Double.parseDouble(datos.get(2)));
        if (datos.size() > 3) campana = c.obra().campanas.get(datos.get(3));
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (quieto > 0) {
            quieto--;
            reloj = 0;
            return false;
        }
        int t = reloj++ % (CALMA + AVISO + RAFAGA);
        if (t == CALMA) {
            lado = -lado;
            for (ServerPlayer j : todos) {
                c.mundo().playSound(null, j.blockPosition(), SoundEvents.ELYTRA_FLYING, SoundSource.WEATHER, 0.5F, 1.4F);
                Reglas.decir(j, "regla.vendaval");
            }
        }
        if (t < CALMA) return false;
        for (ServerPlayer j : todos) {
            // las motas cruzan hacia donde va a empujar
            Vec3 p = j.position();
            for (int i = 0; i < (t < CALMA + AVISO ? 1 : 4); i++)
                c.mundo().sendParticles(j, ParticleTypes.CLOUD, false, p.x + lado * (3 + i), p.y + 0.4 + c.azar().nextDouble() * 2, p.z + c.azar().nextDouble() * 6 - 3, 0, -lado, 0, 0, t < CALMA + AVISO ? 0.25 : 0.8);
            if (t >= CALMA + AVISO && !Caidos.caido(j) && !resguardado(c, j)) {
                Paquetes.enviar(j, new Paquetes.Empuje(-lado * FUERZA, 0));
                if (t % 10 == 0) c.mundo().playSound(null, j.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.WEATHER, 0.7F, 0.5F);
            }
        }
        return false;
    }

    public boolean resguardado(Circulo c, ServerPlayer j) { return resguardado(c, j.blockPosition(), lado, 0); }

    /** Hay pared, columna o mueble hacia ese lado, a dos bloques o menos. */
    static boolean resguardado(Circulo c, BlockPos q, int dx, int dz) {
        BlockPos p = q.subtract(c.origen());
        for (int i = 1; i <= 2; i++) if (Lienzo.alto(c.obra().lienzo.en(p.getX() + dx * i, p.getY(), p.getZ() + dz * i)) > 0) return true;
        return false;
    }

    @Override
    public void campana(Circulo c, BlockPos p) {
        if (p.equals(campana)) quieto = AMAINA;
    }

    @Override public Vec3 meta(Circulo c, com.nueveabismos.juego.Hermano h) { return meta; }
}
