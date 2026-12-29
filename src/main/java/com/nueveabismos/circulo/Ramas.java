package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java ramas puerta puerta...»: ramas vivas que cierran el paso, en ese orden. Si los dos se paran delante sin tocarlas, se apartan solas. A golpes también
 * ceden, y antes, pero sangran, y queda apuntado en la decisión «septimo.ramas» («cortadas» o «respetadas»). Detrás, «abrir» con las mismas puertas.
 */
public final class Ramas implements Ganchos.Accion {
    /** Ticks quietos los dos hasta que se apartan, y golpes hasta que se parten. */
    public static final int PACIENCIA = 80, GOLPES = 4;
    public static final String DECISION = "septimo.ramas";
    private static final double CERCA = 7, A_MANO = 5, QUIETO = 0.04;

    private List<String> puertas = List.of();
    private int cual, calma, golpes, dolor;
    private final Map<UUID, Vec3> antes = new HashMap<>();
    private final Map<UUID, Movimiento> gestos = new HashMap<>();

    @Override public void empezar(Circulo c, List<String> datos) { puertas = List.copyOf(datos); }

    public int cual() { return cual; }

    private Vec3 donde(Circulo c) {
        var l = c.obra().puertas.get(puertas.get(cual)).celdas;
        double x = 0, y = 999, z = 0;
        for (long p : l) {
            x += BlockPos.getX(p);
            y = Math.min(y, BlockPos.getY(p));
            z += BlockPos.getZ(p);
        }
        BlockPos o = c.origen();
        return new Vec3(o.getX() + x / l.size() + 0.5, o.getY() + y, o.getZ() + z / l.size() + 0.5);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (cual >= puertas.size()) return true;
        Vec3 p = donde(c);
        if (dolor > 0) dolor--;
        boolean quietos = todos.size() >= 2;
        for (ServerPlayer j : todos) {
            Vec3 v = j.position(), a = antes.put(j.getUUID(), v);
            Movimiento m = Combate.movimiento(j), g = gestos.put(j.getUUID(), m);
            boolean cerca = v.distanceTo(p) <= CERCA;
            quietos &= cerca && a != null && v.distanceTo(a) < QUIETO && !m.esAtaque();
            if (m.esAtaque() && m != g && !m.esDisparo() && v.distanceTo(p) <= A_MANO && mira(j, p)) {
                herir(c, p, m.esFuerte() ? 2 : 1);
                if (golpes >= GOLPES) {
                    c.progreso().anotar(Map.of(DECISION, "cortadas"), 0, null);
                    for (ServerPlayer q : todos) Reglas.decir(q, "regla.ramas.rotas");
                    pasar(c, p, true);
                    return false;
                }
            }
        }
        if (!quietos) {
            calma = Math.max(0, calma - 3);
            return false;
        }
        if (++calma % 16 == 0) {
            c.mundo().sendParticles(ParticleTypes.CHERRY_LEAVES, p.x, p.y + 2.4, p.z, 5, 1.4, 1, 0.4, 0);
            Reglas.sonar(c, p, SoundEvents.ROOTS_STEP, 1.4F, 0.6F + 0.4F * calma / PACIENCIA);
        }
        if (calma >= PACIENCIA) pasar(c, p, false);
        return false;
    }

    private static boolean mira(ServerPlayer j, Vec3 p) {
        Vec3 d = p.subtract(j.position()).multiply(1, 0, 1);
        return d.length() < 1.5 || Vec3.directionFromRotation(0, j.getYRot()).dot(d.normalize()) > 0.4;
    }

    private void herir(Circulo c, Vec3 p, int cuanto) {
        golpes += cuanto;
        calma = 0;
        dolor = 60;
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()), p.x, p.y + 1.4, p.z, 30, 1.2, 0.8, 0.3, 0.1);
        Reglas.sonar(c, p, SoundEvents.PLAYER_HURT, 1.2F, 0.5F);
        Reglas.sonar(c, p, SoundEvents.ROOTS_BREAK, 1.4F, 0.5F);
    }

    private void pasar(Circulo c, Vec3 p, boolean rota) {
        c.abrir(puertas.get(cual));
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.RAMA.get().defaultBlockState()), p.x, p.y + 1.6, p.z, 40, 1.4, 1.2, 0.3, 0.05);
        if (rota) Reglas.sonar(c, p, SoundEvents.GHAST_HURT, 0.9F, 0.5F);
        cual++;
        calma = golpes = dolor = 0;
        // si nadie ha cortado ninguna, no se apunta otra cosa: la primera respuesta es la que vale
        if (cual >= puertas.size()) c.progreso().anotar(Map.of(DECISION, "respetadas"), 0, null);
    }

    @Override public String aviso(Circulo c, Hermano h) { return dolor > 0 ? "regla.ramas.sangra" : calma > 8 ? "regla.ramas.calma" : "regla.ramas"; }
    @Override public Vec3 meta(Circulo c, Hermano h) { return cual >= puertas.size() ? null : donde(c).add(0, 0, -3); }
}
