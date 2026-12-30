package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * «java comediantes sala x z x,z x,z...»: muñecos que solo andan cuando no los mira ninguno de los dos. Lo primero, el telón atado que hay que soltar entre tirones, de
 * espaldas a ellos; lo demás, dónde espera cada muñeco. Uno suelta y el otro vigila. Al que alcanzan le duele, y el muñeco vuelve a su sitio.
 */
public final class Comediantes implements Ganchos.Accion {
    /** Lo que se ve, a cada lado de hacia donde se mira y de lejos; ticks por zancada; y los que se queda quieto tras pegar. */
    public static final int CAMPO = 56, LEJOS = 36, ZANCADA = 7, CALMA = 70, NUDOS = 14;
    private static final double PASO = 1.05, TOCA = 1.5, RADIO = 4;
    private static final int ENTRE = 9;
    private static final float DANO = 4;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private static final class Uno {
        final Display d;
        final Vec3 casa;
        Vec3 en;
        int calma = 40;

        Uno(Display d, Vec3 casa) {
            this.d = d;
            this.casa = en = casa;
        }
    }

    private final List<Uno> todos = new ArrayList<>();
    private final List<Vec3> casas = new ArrayList<>();
    private Vec3 meta;
    private Sala s;
    private int reloj, nudos, ultimo = -99;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        for (String q : d.subList(3, d.size())) {
            String[] p = q.split(",");
            casas.add(c.en(s.id, Double.parseDouble(p[0]), 0, Double.parseDouble(p[1])));
        }
    }

    // --- Para las pruebas
    public int cuantos() { return todos.size(); }
    public int nudos() { return nudos; }
    public Vec3 donde(int i) { return todos.get(i).en; }

    /** Lo tiene delante de la cámara. */
    public static boolean ve(ServerPlayer j, Vec3 p) {
        if (Caidos.caido(j)) return false;
        double x = p.x - j.getX(), z = p.z - j.getZ(), lejos = Math.hypot(x, z);
        if (lejos > LEJOS) return false;
        // la cámara va por detrás: lo que está pegado también se ve
        return lejos < 0.8 || Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Mth.atan2(z, x)) - 90 - Paquetes.vista(j))) < CAMPO;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> dos) {
        if (reloj++ == 0) {
            for (Hermano h : DOS) c.dar(h, new Faena(meta, 2.6F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.comediantes"), true, j -> soltar(c)));
            for (int i = 0; i < casas.size(); i++) {
            Vec3 p = casas.get(i);
            Display d = Gentio.figura(c, Registros.COMEDIANTE.get().de(Direction.NORTH, i % 4), p, 1.05F, ZANCADA);
            com.nueveabismos.juego.Atrezo.alumbrar(d, 9);
            todos.add(new Uno(d, p));
            }
        }
        if (nudos >= NUDOS && dos.size() >= 2 && dos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (dos.size() < 2) return false;
        for (int i = 0; i < todos.size(); i++) {
            Uno u = todos.get(i);
            if (u.calma > 0) u.calma--;
            else if ((reloj + i) % ZANCADA == 0) andar(c, u, dos);
        }
        return false;
    }

    private void soltar(Circulo c) {
        if (reloj - ultimo < ENTRE || nudos >= NUDOS) return;
        ultimo = reloj;
        if (++nudos == NUDOS) for (Hermano h : DOS) c.dar(h, null);
        Reglas.sonar(c, meta, nudos == NUDOS ? SoundEvents.WOOL_BREAK : SoundEvents.LEASH_KNOT_BREAK, 1.4F, 0.6F + nudos * 0.05F);
    }

    private void andar(Circulo c, Uno u, List<ServerPlayer> dos) {
        if (dos.stream().anyMatch(j -> ve(j, u.en))) return;
        ServerPlayer cerca = null;
        for (ServerPlayer j : dos) if (!Caidos.caido(j) && (cerca == null || j.distanceToSqr(u.en) < cerca.distanceToSqr(u.en))) cerca = j;
        if (cerca == null || !s.contiene(cerca.getX() - c.origen().getX(), cerca.getY() - c.origen().getY(), cerca.getZ() - c.origen().getZ())) return;
        Vec3 hacia = cerca.position().subtract(u.en).multiply(1, 0, 1);
        if (hacia.length() <= TOCA) {
            pegar(c, u, cerca);
            return;
        }
        double g = Math.atan2(hacia.z, hacia.x);
        // si tiene algo delante, lo rodea
        for (double tuerce : new double[] {0, 0.6, -0.6, 1.2, -1.2}) {
            Vec3 p = u.en.add(Math.cos(g + tuerce) * PASO, 0, Math.sin(g + tuerce) * PASO);
            if (!cabe(c, p) || todos.stream().anyMatch(o -> o != u && o.en.distanceToSqr(p) < 1)) continue;
            u.en = p;
            break;
        }
        u.d.setPos(u.en);
        // el modelo mira a -z
        u.d.setYRot((float) Math.toDegrees(g) - 90 + 180);
        Reglas.sonar(c, u.en, SoundEvents.WOOD_STEP, 0.9F, 0.6F);
    }

    private boolean cabe(Circulo c, Vec3 p) {
        int x = Mth.floor(p.x) - c.origen().getX(), z = Mth.floor(p.z) - c.origen().getZ();
        return s.borde(x, z) < 0 && Lienzo.alto(c.obra().lienzo.en(x, s.y + 1, z)) == 0 && Lienzo.alto(c.obra().lienzo.en(x, s.y, z)) == 1;
    }

    private void pegar(Circulo c, Uno u, ServerPlayer j) {
        Tren.herir(c, j, DANO);
        Reglas.sonar(c, u.en, SoundEvents.WITCH_CELEBRATE, 1.4F, 1.3F);
        Reglas.decir(j, "regla.comediantes.mal");
        c.mundo().sendParticles(ParticleTypes.LARGE_SMOKE, u.en.x, u.en.y + 1, u.en.z, 12, 0.3, 0.6, 0.3, 0.02);
        u.en = u.casa;
        u.d.setPos(u.casa);
        u.calma = CALMA;
    }

    @Override public String aviso(Circulo c, Hermano h) {
        if (nudos >= NUDOS) return "regla.comediantes.fin";
        return todos.stream().anyMatch(u -> u.calma == 0 && c.hermanos().stream().noneMatch(j -> ve(j, u.en)) && c.hermanos().stream().anyMatch(j -> Hermano.de(j) == h && j.distanceToSqr(u.en) < 64)) ? "regla.comediantes.detras" : "regla.comediantes";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }

    @Override public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        todos.forEach(u -> u.d.discard());
        todos.clear();
        reloj = 0;
    }
}
