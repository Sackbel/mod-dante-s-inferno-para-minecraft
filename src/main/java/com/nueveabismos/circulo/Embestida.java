package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java embestida sala x z»: algo que no se llega a ver recorre las calles rectas de esa sala, de punta a punta, y se lleva a quien no se haya apartado, hasta
 * que los dos llegan allí. Elige la calle de uno de los hermanos. Las calles y sus huecos los levanta el adorno «calles». En una pelea, sin datos.
 */
public final class Embestida implements Ganchos.Accion {
    public static final int CADA = 170, AVISO = 48;
    /** El centro de cada calle, medido desde el de la sala, y lo que mide del centro al muro. */
    public static final int[] CALLES = {-18, 0, 18};
    static final int MEDIA = 2;
    private static final double VELOCIDAD = 1.15, LLEGA = 4;
    private static final float DANO = 6, DANO_ENEMIGO = 20;

    private Sala s;
    private Vec3 meta;
    private int reloj, calle = -1, hacia = 1;
    private final java.util.Set<Hermano> enMedio = java.util.EnumSet.noneOf(Hermano.class);
    private Hermano ultimo = Hermano.CAMPANERO;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
    }

    /** Por qué calle viene, o -1. */
    public int calle() { return calle; }
    public boolean avisa() { return calle >= 0 && reloj < AVISO; }
    private double donde() { return hacia * ((reloj - AVISO) * VELOCIDAD - s.largo); }
    public Vec3 sitio(Circulo c) { return calle < 0 || avisa() ? null : c.en(s.id, CALLES[calle], 0, donde()); }

    /** La calle en la que está, contando sus huecos, o -1. */
    static int calleDe(double x) {
        for (int i = 0; i < CALLES.length; i++) if (Math.abs(x - CALLES[i]) <= MEDIA + 3) return i;
        return -1;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= LLEGA)) return true;
        Vec3 centro = c.en(s.id, 0, 0, 0);
        if (++reloj >= CADA) {
            reloj = 0;
            calle = -1;
            // una vez por cada uno; y si ese no está en ninguna, a por el otro
            ultimo = ultimo == Hermano.CAMPANERO ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
            for (ServerPlayer j : todos) {
                int suya = Math.abs(j.getZ() - centro.z) > s.largo ? -1 : calleDe(j.getX() - centro.x);
                if (suya < 0 || calle >= 0 && Hermano.de(j) != ultimo) continue;
                calle = suya;
                // viene del lado que tiene más lejos
                hacia = j.getZ() > centro.z ? 1 : -1;
            }
        }
        enMedio.clear();
        if (calle < 0) return false;
        for (ServerPlayer j : todos) if (Math.abs(j.getX() - centro.x - CALLES[calle]) <= MEDIA + 0.6) enMedio.add(Hermano.de(j));
        if (reloj < AVISO) {
            // se oye venir, y tiembla la calle entera
            if (reloj % 8 == 0) {
                Vec3 boca = c.en(s.id, CALLES[calle], 0, -hacia * (s.largo - 2));
                Reglas.sonar(c, boca, SoundEvents.RAVAGER_STEP, 4, 0.5F);
                for (ServerPlayer j : todos) if (calleDe(j.getX() - centro.x) == calle) Reglas.sonar(c, new Vec3(boca.x, boca.y, j.getZ() + (boca.z - j.getZ()) * 0.4), SoundEvents.RAVAGER_STEP, 1.4F, 0.5F + reloj * 0.006F);
                var polvo = new BlockParticleOption(ParticleTypes.BLOCK, Registros.PAVES.get().defaultBlockState());
                for (int z = -s.largo + 3; z < s.largo; z += 5) for (int l = -1; l <= 1; l += 2) {
                    Vec3 p = c.en(s.id, CALLES[calle] + l * (MEDIA + 0.1), 3 + Math.floorMod(z, 3), z);
                    levantar(c, todos, polvo, p, 9, 0.1, 1, 0.05);
                    levantar(c, todos, ParticleTypes.WHITE_ASH, p, 3, 0.2, 1, 0);
                }
            }
            // el suelo se raja a su alrededor: se ve aunque no se oiga
            if (reloj % 12 == 6) for (ServerPlayer j : todos) if (enMedio.contains(Hermano.de(j)))
                Efecto.en(c.mundo(), Efecto.Clase.PISOTON, new Vec3(centro.x + CALLES[calle] + (reloj % 24 == 6 ? -1.4 : 1.4), centro.y, j.getZ() - hacia * (reloj % 24 == 6 ? 4 : 7)), 0.6F);
            if (reloj == 4) Reglas.sonar(c, c.en(s.id, CALLES[calle], 2, -hacia * (s.largo - 2)), SoundEvents.RAVAGER_ROAR, 5, 0.6F);
            return false;
        }
        double z = donde();
        if (Math.abs(z) > s.largo + 1) {
            calle = -1;
            return false;
        }
        Vec3 p = c.en(s.id, CALLES[calle], 0, z);
        levantar(c, todos, ParticleTypes.CAMPFIRE_COSY_SMOKE, p.add(0, 1.4, 0), 9, 1.1, 0.5, 0.01);
        levantar(c, todos, ParticleTypes.LARGE_SMOKE, p.add(0, 1.6, 0), 12, 1, 0.4, 0.02);
        levantar(c, todos, new BlockParticleOption(ParticleTypes.BLOCK, Registros.PAVES.get().defaultBlockState()), p.add(0, 1.2, 0), 24, 1.4, 0.4, 0.2);
        // dos brasas a la altura de los ojos: es todo lo que se ve
        for (int l = -1; l <= 1; l += 2) levantar(c, todos, ParticleTypes.FLAME, p.add(l * 0.45, 2.7, hacia * 0.8), 3, 0.05, 0.05, 0);
        if (reloj % 4 == 0) {
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1);
            Reglas.sonar(c, p, SoundEvents.RAVAGER_STEP, 3, 0.6F);
        }
        arrollar(c, todos, p);
        return false;
    }

    /** Que se vea desde la otra punta de la calle. */
    private static void levantar(Circulo c, List<ServerPlayer> todos, net.minecraft.core.particles.ParticleOptions que, Vec3 p, int cuanto, double ancho, double largo, double prisa) {
        for (ServerPlayer j : todos) c.mundo().sendParticles(j, que, true, p.x, p.y, p.z, cuanto, ancho, 0.8, largo, prisa);
    }

    private void arrollar(Circulo c, List<ServerPlayer> todos, Vec3 p) {
        for (ServerPlayer j : todos) {
            if (Math.abs(j.getX() - p.x) > MEDIA + 0.6 || Math.abs(j.getZ() - p.z) > 1.5 || Math.abs(j.getY() - p.y) > 3 || Caidos.caido(j) || Combate.esquivando(j)) continue;
            if (!j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano)) continue;
            Paquetes.enviar(j, new Paquetes.Empuje(j.getX() < p.x ? -0.5F : 0.5F, hacia * 0.9F));
            Reglas.sonar(c, p, SoundEvents.RAVAGER_ATTACK, 1.8F, 0.6F);
        }
        if (todos.isEmpty()) return;
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            if (!e.isAlive() || e.invulnerableTime > 0 || Math.abs(e.getX() - p.x) > MEDIA + 0.6 || Math.abs(e.getZ() - p.z) > 1.6) continue;
            if (!e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO) || !e.isAlive()) continue;
            e.perderAguante(20, true);
            e.derribar();
        }
    }

    @Override public String aviso(Circulo c, Hermano h) { return enMedio.contains(h) ? "regla.embestida.viene" : null; }
    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
