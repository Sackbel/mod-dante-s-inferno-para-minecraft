package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java ceniza sala x z [borbotones]»: cruzar lo que hierve en esa sala hasta llegar allí. Donde cae una flecha de ceniza se cuaja una plancha que aguanta
 * un rato; el sepulturero la asienta de un golpe, y entonces dura más. Con «borbotones», de vez en cuando revienta una de las que nadie ha asentado.
 * También sirve en la parte del campanero de un «separados» y, sin datos, dentro de una pelea.
 */
public final class Ceniza implements Ganchos.Accion {
    /** Lo que aguanta una plancha, lo que gana si la asientan, y cuánto antes de ceder se pone al rojo. */
    public static final int VIDA = 170, ASENTADA = 220, AVISO = 50;
    /** Planchas a la vez, y cada cuánto y con cuánto aviso revienta una. */
    public static final int TOPE = 3, CADA = 150, HIERVE = 44;
    public static final double RADIO = 2.6;
    private static final double LLEGA = 4, ALCANCE = 7;

    private static final class Plancha {
        final List<BlockPos> celdas = new ArrayList<>();
        final Vec3 centro;
        int queda = VIDA, hierve;
        boolean firme, viva;

        Plancha(Vec3 centro) { this.centro = centro; }
    }

    private final List<Plancha> planchas = new ArrayList<>();
    private Sala s;
    private Vec3 meta;
    private boolean borbotones, avisado;
    private int reloj;
    private Plancha suya;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        borbotones = d.contains("borbotones");
    }

    public int cuantas() { return planchas.size(); }
    public boolean firme(int i) { return planchas.get(i).firme; }
    public boolean hierve(int i) { return planchas.get(i).hierve > 0; }

    @Override
    public void flecha(Circulo c, BlockPos p) {
        if (p.getY() != s.y - 1 || !s.dentro(p.getX(), p.getZ()) || !hierve(c, p)) return;
        Plancha n = new Plancha(Vec3.atBottomCenterOf(c.origen().offset(p)).add(0, 1, 0));
        int r = (int) Math.ceil(RADIO);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            BlockPos q = p.offset(x, 0, z);
            if (Math.hypot(x, z) <= RADIO && s.dentro(q.getX(), q.getZ()) && hierve(c, q)) n.celdas.add(q);
        }
        // de más: cede la más vieja en la que no haya nadie
        if (planchas.size() >= TOPE) ceder(c, planchas.stream().filter(k -> c.hermanos().stream().noneMatch(j -> encima(k, j))).findFirst().orElse(planchas.get(0)));
        planchas.add(n);
        pintar(c, n, Registros.COSTRA.get());
        c.mundo().sendParticles(ParticleTypes.CLOUD, n.centro.x, n.centro.y + 0.2, n.centro.z, 26, 1.3, 0.2, 1.3, 0.03);
        c.mundo().sendParticles(ParticleTypes.ASH, n.centro.x, n.centro.y + 0.6, n.centro.z, 50, 1.5, 0.5, 1.5, 0);
        Reglas.sonar(c, n.centro, SoundEvents.LAVA_EXTINGUISH, 1.1F, 0.7F);
    }

    private static boolean hierve(Circulo c, BlockPos p) { return c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).is(Registros.HIRVIENTE.get()); }
    private static boolean encima(Plancha p, ServerPlayer j) { return Math.abs(j.getY() - p.centro.y) < 2.5 && j.position().subtract(p.centro).horizontalDistance() <= RADIO + 0.6; }

    private static void pintar(Circulo c, Plancha p, Block b) {
        BlockState e = b.defaultBlockState();
        for (BlockPos q : p.celdas) c.bloque(q.getX(), q.getY(), q.getZ(), e);
    }

    private void ceder(Circulo c, Plancha p) {
        planchas.remove(p);
        pintar(c, p, Registros.HIRVIENTE.get());
        c.mundo().sendParticles(ParticleTypes.LAVA, p.centro.x, p.centro.y, p.centro.z, 14, 1.2, 0.1, 1.2, 0);
        c.mundo().sendParticles(ParticleTypes.LARGE_SMOKE, p.centro.x, p.centro.y, p.centro.z, 14, 1.2, 0.1, 1.2, 0.02);
        Reglas.sonar(c, p.centro, SoundEvents.BASALT_BREAK, 1.6F, 0.5F);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && !todos.isEmpty() && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= LLEGA)) return true;
        reloj++;
        if (borbotones && reloj % CADA == 0) planchas.stream().filter(p -> !p.firme && p.hierve == 0 && p.queda > HIERVE).findFirst().ifPresent(p -> p.hierve = HIERVE);
        for (Plancha p : List.copyOf(planchas)) {
            if (p.hierve > 0) {
                if (p.hierve % 4 == 0) c.mundo().sendParticles(ParticleTypes.LAVA, p.centro.x, p.centro.y, p.centro.z, 3, 1, 0, 1, 0);
                if (p.hierve % 11 == 0) Reglas.sonar(c, p.centro, SoundEvents.LAVA_POP, 2, 0.6F);
                if (--p.hierve == 0) {
                    ceder(c, p);
                    Reglas.sonar(c, p.centro, SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.7F);
                    continue;
                }
            }
            if (--p.queda <= 0) {
                ceder(c, p);
                continue;
            }
            boolean viva = p.queda <= AVISO || p.hierve > 0;
            if (viva != p.viva) {
                p.viva = viva;
                pintar(c, p, viva ? Registros.COSTRAVIVA.get() : Registros.COSTRA.get());
            }
            if (viva && p.queda % 12 == 0) {
                c.mundo().sendParticles(ParticleTypes.SMOKE, p.centro.x, p.centro.y + 0.1, p.centro.z, 10, 1.2, 0.05, 1.2, 0.01);
                Reglas.sonar(c, p.centro, SoundEvents.BASALT_HIT, 1.4F, 0.5F + 0.4F * p.queda / AVISO);
            }
        }
        asentar(c, todos);
        return false;
    }

    /** Al sepulturero se le señala la que más falta hace de las que tiene cerca. */
    private void asentar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = todos.stream().filter(q -> Hermano.de(q) == Hermano.SEPULTURERO && !Caidos.caido(q)).findFirst().orElse(null);
        Plancha p = j == null ? null : planchas.stream().filter(k -> !k.firme && k.centro.distanceTo(j.position()) < ALCANCE)
                .min(Comparator.comparingInt(k -> encima(k, j) ? k.queda - VIDA : k.queda)).orElse(null);
        if (p == suya) return;
        suya = p;
        c.dar(Hermano.SEPULTURERO, p == null ? null : new Faena(p.centro, (float) RADIO + 1, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.ceniza"), true, q -> firme(c, p)));
    }

    private void firme(Circulo c, Plancha p) {
        if (p.firme || !planchas.contains(p)) return;
        p.firme = true;
        p.hierve = 0;
        p.queda += ASENTADA;
        c.mundo().sendParticles(ParticleTypes.CRIT, p.centro.x, p.centro.y + 0.2, p.centro.z, 24, 1.3, 0.1, 1.3, 0.1);
        Reglas.sonar(c, p.centro, SoundEvents.BASALT_PLACE, 1.8F, 0.6F);
        if (!avisado) for (ServerPlayer j : c.hermanos()) Reglas.decir(j, "regla.ceniza.firme");
        avisado = true;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (planchas.stream().anyMatch(p -> p.hierve > 0)) return "regla.ceniza.hierve";
        if (h == Hermano.CAMPANERO) return "regla.ceniza";
        return suya != null ? "regla.ceniza.asienta" : "regla.ceniza.otro";
    }

    @Override
    public void acabar(Circulo c) {
        for (Plancha p : planchas) pintar(c, p, Registros.HIRVIENTE.get());
        planchas.clear();
        if (suya != null) c.dar(Hermano.SEPULTURERO, null);
        suya = null;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
