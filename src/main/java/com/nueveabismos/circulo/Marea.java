package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Acido;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java marea sala x z»: cruzar los dos una sala que se inunda de ácido cada poco. Sale de sus charcas, cubre el suelo llano y se retira; en lo que
 * esté un bloque más alto no se moja nadie. En los dos extremos de la sala no llega. En una pelea va solo con la sala: dura lo que ella.
 */
public final class Marea implements Ganchos.Accion {
    public static final int CALMA = 130, AVISO = 44, SUBE = 24, ALTA = 60, BAJA = 24;
    private static final double RADIO = 4;
    private static final int MARGEN = 7;

    private Sala s;
    private Vec3 meta;
    /** Las casillas que se inundan, de la más cercana a una charca a la más lejana. */
    private final List<BlockPos> casillas = new ArrayList<>();
    private int reloj, llenas;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        Lienzo l = c.obra().lienzo;
        List<BlockPos> charcas = new ArrayList<>();
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo + MARGEN; z <= s.z + s.largo - MARGEN; z++) {
            if (!s.dentro(x, z)) continue;
            boolean charca = l.en(x, s.y, z).is(Registros.ACIDO.get());
            if (charca) charcas.add(new BlockPos(x, s.y, z));
            if ((charca || Lienzo.alto(l.en(x, s.y, z)) == 1) && l.en(x, s.y + 1, z).isAir()) casillas.add(new BlockPos(x, s.y + 1, z));
        }
        if (charcas.isEmpty()) charcas.add(new BlockPos(s.x, s.y, s.z));
        var lejos = new java.util.HashMap<BlockPos, Double>();
        for (BlockPos p : casillas) lejos.put(p, charcas.stream().mapToDouble(p::distSqr).min().getAsDouble());
        casillas.sort(Comparator.comparingDouble(lejos::get));
    }

    /** Está cubriendo el suelo, aunque sea a medias. */
    public boolean subida() { return llenas > 0; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        int t = reloj++ % (CALMA + AVISO + SUBE + ALTA + BAJA);
        if (t == CALMA) for (ServerPlayer j : todos) {
            Reglas.sonar(c, j.position(), SoundEvents.WARDEN_HEARTBEAT, 2, 0.5F);
            Reglas.decir(j, "regla.marea");
        }
        if (t > CALMA && t < CALMA + AVISO && t % 4 == 0 && !casillas.isEmpty()) for (int i = 0; i < 6; i++) {
            // borbotea primero por donde va a salir
            Vec3 p = Vec3.atBottomCenterOf(c.origen().offset(casillas.get(c.azar().nextInt(Math.max(1, casillas.size() / 3)))));
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.ACIDO.get().defaultBlockState()), p.x, p.y + 0.1, p.z, 4, 0.3, 0.1, 0.3, 0.1);
        }
        if (t == CALMA + AVISO || t == CALMA + AVISO + SUBE + ALTA) for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.6F, 0.6F);
        int sube = t - CALMA - AVISO, baja = sube - SUBE - ALTA;
        if (sube >= 0 && sube < SUBE) llenar(c, casillas.size() * (sube + 1) / SUBE);
        else if (baja >= 0) llenar(c, casillas.size() * (BAJA - 1 - baja) / BAJA);
        return false;
    }

    private void llenar(Circulo c, int cuantas) {
        for (; llenas < cuantas; llenas++) poner(c, casillas.get(llenas), true);
        while (llenas > cuantas) poner(c, casillas.get(--llenas), false);
    }

    private static void poner(Circulo c, BlockPos p, boolean acido) { c.bloque(p.getX(), p.getY(), p.getZ(), acido ? Registros.ACIDO.get().defaultBlockState().setValue(Acido.MAREA, true) : Blocks.AIR.defaultBlockState()); }

    @Override public void acabar(Circulo c) { llenar(c, 0); }
    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
