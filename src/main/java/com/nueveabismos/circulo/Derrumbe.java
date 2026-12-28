package com.nueveabismos.circulo;

import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * El suelo de una sala larga se va cayendo detrás de los hermanos: «java derrumbe sala». Empieza cuando los dos han entrado. Si uno se cae, vuelve al
 * punto de control, el suelo se rehace y se empieza otra vez: por eso va siempre al final de una zona o antes de otro punto.
 */
final class Derrumbe implements Ganchos.Accion {
    /** Ticks por fila: algo más lento que correr. Cuántas filas avisan antes, y cuánto suelo queda a cada extremo. */
    private static final int RITMO = 5, AVISO = 4, FIRME = 4;

    private record Quitado(int x, int y, int z, BlockState s) {}

    private final List<Quitado> quitados = new ArrayList<>();
    private Sala s;
    private int reloj, fila;
    private boolean corre, hecho;

    @Override public void empezar(Circulo c, List<String> datos) { s = c.obra().salas.get(datos.get(0)); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        double salida = s.z + s.largo - FIRME;
        if (todos.size() < 2) return false;
        if (todos.stream().allMatch(j -> z(c, j) > salida && enSuAltura(c, j))) return hecho = true;
        if (!corre) {
            if (!todos.stream().allMatch(j -> z(c, j) > s.z - s.largo + FIRME + 3 && enSuAltura(c, j))) return false;
            corre = true;
            reloj = 0;
            fila = s.z - s.largo + FIRME;
            todos.forEach(j -> c.mundo().playSound(null, j.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.BLOCKS, 1.4F, 0.5F));
            return false;
        }
        // ha vuelto al principio: se rehace todo
        if (todos.stream().anyMatch(j -> z(c, j) < s.z - s.largo - 1)) {
            rehacer(c);
            return false;
        }
        if (++reloj % RITMO != 0 || fila > salida) return false;
        avisar(c, Math.min(fila + AVISO, (int) salida));
        tirar(c, fila++);
        return false;
    }

    private static double z(Circulo c, ServerPlayer j) { return j.getZ() - c.origen().getZ(); }
    private boolean enSuAltura(Circulo c, ServerPlayer j) { return Math.abs(j.getY() - c.origen().getY() - s.y - 1) < 6; }

    private void avisar(Circulo c, int z) {
        Vec3 p = c.en(s.id, 0, 0.1, z - s.z);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CALCITE.defaultBlockState()), p.x, p.y, p.z, 14, s.ancho * 0.5, 0.1, 0.4, 0.1);
        if (z % 2 == 0) c.mundo().playSound(null, p.x, p.y, p.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 1.6F, 0.5F);
    }

    private void tirar(Circulo c, int z) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int y = s.y + 4; y >= s.bajo() - 1; y--) {
            BlockState b = c.obra().lienzo.en(x, y, z);
            if (b.isAir()) continue;
            quitados.add(new Quitado(x, y, z, b));
            c.bloque(x, y, z, Blocks.AIR.defaultBlockState());
        }
    }

    private void rehacer(Circulo c) {
        // de abajo arriba, para que nada se quede en el aire
        for (int i = quitados.size() - 1; i >= 0; i--) {
            Quitado q = quitados.get(i);
            c.bloque(q.x, q.y, q.z, q.s);
        }
        quitados.clear();
        corre = false;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return c.en(s.id, 0, 0, corre ? s.largo - 2 : -s.largo + FIRME + 5); }

    @Override public void acabar(Circulo c) { if (!hecho) rehacer(c); }
}
