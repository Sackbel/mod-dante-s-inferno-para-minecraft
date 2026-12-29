package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Estampa;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa la historia. «java rostros sala x z»: hasta que los dos llegan allí, las estatuas de la sala le dan la espalda a uno y siguen con la mirada al otro. */
public final class Rostros implements Ganchos.Accion {
    public static final double CERCA = 9;
    private static final double RADIO = 4, MIRA = 14;
    private final List<BlockPos> estatuas = new ArrayList<>();
    private Vec3 meta;
    private int reloj;

    @Override
    public void empezar(Circulo c, List<String> d) {
        Sala s = c.obra().salas.get(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) for (int y = s.y + 1; y <= s.y + 4; y++)
            if (c.obra().lienzo.en(x, y, z).is(Registros.ESTATUA.get())) estatuas.add(new BlockPos(x, y, z));
    }

    public int cuantas() { return estatuas.size(); }
    public Vec3 donde(Circulo c, int i) { return Vec3.atBottomCenterOf(c.origen().offset(estatuas.get(i))); }
    public Direction mira(Circulo c, int i) { return c.obra().lienzo.en(estatuas.get(i).asLong()).getValue(Estampa.FACING); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        reloj++;
        // unas pocas por tick, y nunca todas a la vez
        for (int i = reloj % 5; i < estatuas.size(); i += 5) {
            Vec3 p = donde(c, i);
            Vec3 hacia = null;
            for (ServerPlayer j : todos) {
                double d = j.position().distanceTo(p);
                if (Hermano.de(j) == Hermano.SEPULTURERO && d < CERCA) {
                    hacia = p.subtract(j.position());
                    break;
                }
                if (Hermano.de(j) == Hermano.CAMPANERO && d < MIRA) hacia = j.position().subtract(p);
            }
            if (hacia == null) continue;
            Direction f = Direction.getNearest(hacia.x, 0, hacia.z);
            if (f.getAxis() == Direction.Axis.Y || f == mira(c, i)) continue;
            BlockPos b = estatuas.get(i);
            c.bloque(b.getX(), b.getY(), b.getZ(), c.obra().lienzo.en(b.asLong()).setValue(Estampa.FACING, f));
            Reglas.sonar(c, p, SoundEvents.GRINDSTONE_USE, 0.5F, 0.5F + 0.1F * (i % 3));
        }
        return false;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
