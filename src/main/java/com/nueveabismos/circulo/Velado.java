package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * «java velado puente sala x z»: ese puente solo existe donde alumbra el Farol, hasta que los dos llegan allí. Debajo va «abrir puente»,
 * que lo deja firme.
 */
public final class Velado implements Ganchos.Accion {
    private static final double LUZ = 7, RADIO = 4;
    /** Lo oculto tarda un poco en desvanecerse, para que un paso en falso no sea el final. */
    private static final int DURA = 30;

    private Puerta puente;
    private Vec3 meta;
    private int[] queda;

    @Override
    public void empezar(Circulo c, List<String> datos) {
        puente = c.obra().puertas.get(datos.get(0));
        meta = c.en(datos.get(1), Double.parseDouble(datos.get(2)), 0, Double.parseDouble(datos.get(3)));
        queda = new int[puente.celdas.size()];
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        List<Vec3> luces = new java.util.ArrayList<>();
        BlockPos o = c.origen();
        for (ServerPlayer j : todos) if (Arma.de(j) == Arma.FAROL) luces.add(j.position());
        if (!todos.isEmpty()) for (FarolPuesto f : c.mundo().getEntitiesOfClass(FarolPuesto.class, new AABB(meta, meta).inflate(80))) luces.add(f.position());
        int sonadas = 0;
        for (int i = 0; i < queda.length; i++) {
            long l = puente.celdas.getLong(i);
            double x = o.getX() + BlockPos.getX(l) + 0.5, y = o.getY() + BlockPos.getY(l) + 1, z = o.getZ() + BlockPos.getZ(l) + 0.5;
            boolean luz = false;
            for (Vec3 v : luces) luz |= Math.hypot(v.x - x, v.z - z) <= LUZ && Math.abs(v.y - y) < 5;
            int antes = queda[i];
            queda[i] = luz ? DURA : Math.max(0, antes - 1);
            if (antes > 0 == queda[i] > 0) continue;
            c.bloque(BlockPos.getX(l), BlockPos.getY(l), BlockPos.getZ(l), (luz ? Registros.PUENTE.get() : Blocks.AIR).defaultBlockState());
            if (luz && sonadas++ % 6 == 0) c.mundo().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 2, 0.3, 0.1, 0.3, 0.01);
        }
        return false;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
