package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.juego.Hermano;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java quiebra sala x z»: cruzar hielo fino hasta llegar los dos allí. No aguanta a los dos juntos ni a quien se queda parado: primero cruje y se
 * raya, y si nadie hace caso, se parte bajo sus pies. Lo que es fino lo dice el bloque ({@code na:hielo_fino}); lo demás es firme. El hueco se vuelve a helar.
 */
public final class Quiebra implements Ganchos.Accion {
    /** Bloques que han de guardar entre los dos, ticks hasta que se parte, los que se puede estar quieto sin que cruja, y lo que tarda en helarse. */
    public static final int MARGEN = 6, AGUANTA = 44, QUIETO = 34, HIELA = 110;
    private static final double RADIO = 2.4, LLEGA = 4.5;

    private static final class Peso {
        Vec3 antes;
        int quieto, carga;
        boolean junto;
    }

    private final Map<Hermano, Peso> pesos = new HashMap<>();
    /** Lo que ya no está como estaba: ticks que le quedan para volver a ser hielo fino. */
    private final Map<BlockPos, Integer> tocadas = new HashMap<>();
    private Sala s;
    private Vec3 meta;
    private int roturas, reloj;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) pesos.put(h, new Peso());
    }

    // --- Para las pruebas
    public int roturas() { return roturas; }
    public boolean cruje(Hermano h) { return pesos.get(h).carga > 0; }

    private static BlockState en(Circulo c, BlockPos p) { return c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()); }
    private static boolean fino(BlockState b) { return b.is(Registros.HIELO_FINO.get()) || b.is(Registros.HIELO_QUEBRADO.get()); }

    private BlockPos bajo(Circulo c, ServerPlayer j) { return new BlockPos(j.getBlockX() - c.origen().getX(), s.y, j.getBlockZ() - c.origen().getZ()); }
    /** Pisa hielo fino, o acaba de saltar sobre él. */
    private boolean encima(Circulo c, ServerPlayer j) {
        double alto = j.getY() - c.origen().getY() - s.y - 1;
        return !Caidos.caido(j) && alto > -0.3 && alto < 2 && fino(en(c, bajo(c, j)));
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        tocadas.entrySet().removeIf(e -> {
            if (e.getValue() > 1) {
                e.setValue(e.getValue() - 1);
                return false;
            }
            BlockPos p = e.getKey();
            c.bloque(p.getX(), p.getY(), p.getZ(), Registros.HIELO_FINO.get().defaultBlockState());
            return true;
        });
        if (todos.size() < 2) return false;
        if (todos.stream().allMatch(j -> j.position().distanceTo(meta) <= LLEGA)) return true;
        boolean juntos = todos.stream().allMatch(j -> encima(c, j)) && todos.get(0).position().subtract(todos.get(1).position()).horizontalDistance() < MARGEN;
        for (ServerPlayer j : todos) {
            Peso p = pesos.get(Hermano.de(j));
            if (p == null) continue;
            boolean anda = p.antes == null || p.antes.subtract(j.position()).horizontalDistanceSqr() > 0.0009;
            p.antes = j.position();
            p.quieto = anda ? Math.max(0, p.quieto - 3) : p.quieto + 1;
            p.junto = juntos;
            if (!encima(c, j)) {
                p.carga = p.quieto = 0;
                continue;
            }
            if (!juntos && p.quieto <= QUIETO) {
                p.carga = Math.max(0, p.carga - 2);
                continue;
            }
            p.carga++;
            if (p.carga >= AGUANTA) partir(c, p, bajo(c, j));
            else if (p.carga % 8 == 1) rayar(c, p, bajo(c, j));
        }
        return false;
    }

    /** Avisa: la raya se extiende cuanto más carga lleva. */
    private void rayar(Circulo c, Peso q, BlockPos p) {
        double r = 0.8 + RADIO * q.carga / AGUANTA;
        mancha(c, p, r, 40, Registros.HIELO_QUEBRADO.get().defaultBlockState());
        Reglas.sonar(c, Vec3.atCenterOf(c.origen().offset(p)), SoundEvents.GLASS_HIT, 1.6F, 0.9F - 0.5F * q.carga / AGUANTA);
    }

    private void partir(Circulo c, Peso q, BlockPos p) {
        q.carga = q.quieto = 0;
        roturas++;
        mancha(c, p, RADIO, HIELA, Blocks.AIR.defaultBlockState());
        Vec3 v = Vec3.atCenterOf(c.origen().offset(p));
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.HIELO_CLARO.get().defaultBlockState()), v.x, v.y + 0.6, v.z, 60, 1.4, 0.3, 1.4, 0.1);
        c.mundo().sendParticles(ParticleTypes.CLOUD, v.x, v.y + 0.4, v.z, 14, 1.2, 0.2, 1.2, 0.02);
        Reglas.sonar(c, v, SoundEvents.GLASS_BREAK, 2, 0.5F);
        Reglas.sonar(c, v, SoundEvents.GENERIC_SPLASH, 1.2F, 0.6F);
        for (ServerPlayer j : c.hermanos()) Reglas.decir(j, "regla.quiebra.mal");
    }

    private void mancha(Circulo c, BlockPos p, double r, int ticks, BlockState b) {
        int n = (int) Math.ceil(r);
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
            BlockPos k = p.offset(x, 0, z);
            if (Math.hypot(x, z) > r || !fino(en(c, k))) continue;
            tocadas.put(k, Math.max(ticks, tocadas.getOrDefault(k, 0)));
            if (en(c, k) != b) c.bloque(k.getX(), k.getY(), k.getZ(), b);
        }
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        Peso p = pesos.get(h);
        if (p != null && p.carga > 0) return p.junto ? "regla.quiebra.juntos" : "regla.quiebra.quieto";
        return "regla.quiebra";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }

    @Override
    public void acabar(Circulo c) {
        for (BlockPos p : tocadas.keySet()) c.bloque(p.getX(), p.getY(), p.getZ(), Registros.HIELO_FINO.get().defaultBlockState());
        tocadas.clear();
    }
}
