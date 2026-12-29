package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Estampa;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa la historia. «java celosias sala x z»: hasta que los dos llegan allí, en los confesionarios por los que pasan se enciende luz y hay alguien. */
public final class Celosias implements Ganchos.Accion {
    public static final double CERCA = 7;
    private static final double RADIO = 4;
    private final List<BlockPos> cajas = new ArrayList<>();
    private Vec3 meta;
    private int reloj;

    @Override
    public void empezar(Circulo c, List<String> d) {
        Sala s = c.sala(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            var b = c.obra().lienzo.en(x, s.y + 1, z);
            if (b.is(Registros.CONFESIONARIO.get()) && b.getValue(Estampa.TIPO) < 2) cajas.add(new BlockPos(x, s.y + 1, z));
        }
    }

    public int cuantas() { return cajas.size(); }
    public Vec3 donde(Circulo c, int i) { return Vec3.atBottomCenterOf(c.origen().offset(cajas.get(i))); }
    public boolean alguien(Circulo c, int i) { return c.obra().lienzo.en(cajas.get(i).asLong()).getValue(Estampa.TIPO) == 1; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        reloj++;
        for (int i = reloj % 4; i < cajas.size(); i += 4) {
            Vec3 p = donde(c, i);
            boolean hay = todos.stream().anyMatch(j -> j.position().distanceTo(p) < CERCA);
            if (hay == alguien(c, i)) continue;
            poner(c, i, hay);
            Reglas.sonar(c, p, hay ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.CANDLE_EXTINGUISH, hay ? 1.4F : 0.8F, 0.5F + 0.1F * (i % 4));
        }
        return false;
    }

    private void poner(Circulo c, int i, boolean hay) {
        BlockPos b = cajas.get(i);
        c.bloque(b.getX(), b.getY(), b.getZ(), c.obra().lienzo.en(b.asLong()).setValue(Estampa.TIPO, hay ? 1 : 0));
    }

    @Override public void acabar(Circulo c) { for (int i = 0; i < cajas.size(); i++) if (alguien(c, i)) poner(c, i, false); }
    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
