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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * «java prensas sala x z»: tres filas de tres prensas que golpean una fila tras otra, hasta que los dos llegan allí. En cada golpe caen dos y una se queda
 * arriba, y cada vez es otra. Las bancadas y las campanas de las que salen las pone el adorno «prensas». En una pelea, sin datos: también acuñan a los enemigos.
 */
public final class Prensas implements Ganchos.Accion {
    public static final int CADA = 90, AVISO = 36;
    private static final int BAJA = 4, QUEDA = 14, SUBE = 18;
    /** Centros de las filas y las columnas, desde el centro de la sala, y lo que ocupa cada una a cada lado. */
    static final int[] FILAS = {-10, 0, 10}, COLUMNAS = {-8, 0, 8};
    static final int MITAD = 3, ALTO = 10;
    private static final double LADO = MITAD + 0.5, RADIO = 4;
    private static final float DANO = 7, DANO_ENEMIGO = 24;

    private Sala s;
    private Vec3 meta;
    private int reloj;
    private final Display.BlockDisplay[][] prensas = new Display.BlockDisplay[FILAS.length][COLUMNAS.length];
    private final double[][] altura = new double[FILAS.length][COLUMNAS.length];

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
    }

    private int fase(int fila) { return Math.floorMod(reloj - fila * CADA / FILAS.length, CADA); }
    /** La que se queda arriba en el golpe de ahora de esa fila. */
    public int libre(int fila) { return Math.floorMod(Math.floorDiv(reloj - fila * CADA / FILAS.length, CADA) * 2 + fila, COLUMNAS.length); }
    /** Si esa fila está cayendo o en el suelo. */
    public boolean abajo(int fila) { return fase(fila) >= AVISO && fase(fila) < AVISO + QUEDA; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (reloj < 200 && reloj % 60 == 1) for (ServerPlayer j : todos) Reglas.decir(j, "regla.prensas");
        reloj++;
        for (int f = 0; f < FILAS.length; f++) {
            int t = fase(f);
            for (int k = 0; k < COLUMNAS.length; k++) {
                if (prensas[f][k] == null) sacar(c, f, k);
                boolean cae = k != libre(f);
                if (cae && t == 0) avisar(c, f, k);
                double y = !cae ? ALTO : t < AVISO - BAJA ? ALTO - (t % 4 < 2 ? 0.35 : 0) : t < AVISO ? ALTO * (AVISO - t) / (double) BAJA : t < AVISO + QUEDA ? 0
                        : Math.min(ALTO, ALTO * (t - AVISO - QUEDA) / (double) SUBE);
                mover(c, f, k, y);
                if (!cae) continue;
                if (t == AVISO) golpear(c, todos, f, k);
                else if (t > AVISO && t < AVISO + QUEDA) for (ServerPlayer j : todos) if (debajo(c, j.position(), f, k)) apartar(c, j, f);
            }
        }
        return false;
    }

    private boolean debajo(Circulo c, Vec3 p, int f, int k) {
        Vec3 q = c.en(s.id, COLUMNAS[k], 0, FILAS[f]);
        return Math.abs(p.x - q.x) < LADO && Math.abs(p.z - q.z) < LADO && Math.abs(p.y - q.y) < 3;
    }

    private void avisar(Circulo c, int f, int k) {
        Vec3 p = c.en(s.id, COLUMNAS[k], 0, FILAS[f]);
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, p, 0, (float) LADO, AVISO);
        Reglas.sonar(c, p, SoundEvents.PISTON_EXTEND, 1.4F, 0.5F);
    }

    private void golpear(Circulo c, List<ServerPlayer> todos, int f, int k) {
        Vec3 p = c.en(s.id, COLUMNAS[k], 0, FILAS[f]);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 0.7F);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.CUNO.get().defaultBlockState()), p.x, p.y + 0.3, p.z, 30, 2.6, 0.2, 2.6, 0.2);
        Reglas.sonar(c, p, SoundEvents.ANVIL_LAND, 1.5F, 0.4F);
        for (ServerPlayer j : todos) {
            if (!debajo(c, j.position(), f, k) || Caidos.caido(j)) continue;
            // quien esquiva sale rodando sin un rasguño, pero sale
            if (!Combate.esquivando(j)) j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano);
            apartar(c, j, f);
        }
        if (todos.isEmpty()) return;
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            if (!e.isAlive() || !debajo(c, e.position(), f, k)) continue;
            e.invulnerableTime = 0;
            if (!e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO) || !e.isAlive()) continue;
            e.perderAguante(20, true);
            e.derribar();
        }
    }

    /** Hacia el borde más cercano de la bancada. */
    private void apartar(Circulo c, ServerPlayer j, int f) { if (!Caidos.caido(j)) Paquetes.enviar(j, new Paquetes.Empuje(0, j.getZ() < c.en(s.id, 0, 0, FILAS[f]).z ? -0.5F : 0.5F)); }

    private void sacar(Circulo c, int f, int k) {
        Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        float n = (float) LADO * 2 - 0.1F;
        t.put("block_state", NbtUtils.writeBlockState(Registros.PRENSA.get().defaultBlockState()));
        t.putInt("teleport_duration", 1);
        t.putFloat("width", 9);
        t.putFloat("height", 14);
        forma.put("translation", Feretro.lista(-n / 2, 0.02F, -n / 2));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(n, n, n));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        d.load(d.saveWithoutId(new CompoundTag()).merge(t));
        prensas[f][k] = d;
        altura[f][k] = -1;
        mover(c, f, k, ALTO);
        c.mundo().addFreshEntity(d);
    }

    private void mover(Circulo c, int f, int k, double y) {
        // quieta no manda nada por la red
        if (altura[f][k] == y) return;
        altura[f][k] = y;
        Vec3 p = c.en(s.id, COLUMNAS[k], y, FILAS[f]);
        prensas[f][k].moveTo(p.x, p.y, p.z, 0, 0);
    }

    @Override
    public void acabar(Circulo c) {
        for (var fila : prensas) for (int k = 0; k < fila.length; k++) {
            if (fila[k] != null) fila[k].discard();
            fila[k] = null;
        }
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
