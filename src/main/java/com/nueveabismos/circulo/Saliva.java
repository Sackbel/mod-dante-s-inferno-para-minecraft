package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java saliva sala meta x z [sala x z]...»: por detrás baja una riada desde esa sala hasta la de la meta, siempre hacia +Z. A quien alcanza lo hiere y
 * lo arrastra hacia delante. Los sitios del final son nervios: si el sepulturero los golpea, la garganta se cierra y la riada se para un rato. Al llegar
 * abajo se vacía y vuelve a empezar. Acaba con los dos en la meta.
 */
public final class Saliva implements Ganchos.Accion {
    /** Ticks por fila, filas que ocupa, ticks antes de la primera y de cada una de las siguientes, lo que la para un nervio y sus golpes. */
    public static final int RITMO = 6, FILAS = 9, SALE = 70, PARA = 130, GOLPES = 3;
    private static final double RADIO = 4;
    private static final int DANA = 16, ALTO = 3;
    private static final float DANO = 2, FUERZA = 0.07F;

    private Vec3 meta;
    private int z0, z1, frente, reloj, espera = SALE, parada, nervio, golpes;
    /** Casillas de cada fila, desde la primera. */
    private final List<List<BlockPos>> filas = new ArrayList<>();
    private final List<BlockPos> puestas = new ArrayList<>();
    private final List<Vec3> nervios = new ArrayList<>();
    private boolean ofrecido;

    @Override
    public void empezar(Circulo c, List<String> d) {
        Obra o = c.obra();
        Sala a = o.salas.get(d.get(0)), b = o.salas.get(d.get(1));
        meta = c.en(b.id, Double.parseDouble(d.get(2)), 0, Double.parseDouble(d.get(3)));
        for (int i = 4; i + 2 < d.size(); i += 3) nervios.add(c.en(d.get(i), Double.parseDouble(d.get(i + 1)), 0, Double.parseDouble(d.get(i + 2))));
        z0 = a.z - a.largo + 1;
        z1 = b.z - b.largo + 3;
        int medio = Math.max(a.ancho, b.ancho) + 2;
        for (int z = z0; z <= z1; z++) {
            List<BlockPos> f = new ArrayList<>();
            for (int x = a.x - medio; x <= a.x + medio; x++) {
                Integer y = suelo(o, x, z);
                if (y != null) for (int k = 0; k < ALTO; k++) if (o.lienzo.en(x, y + k, z).isAir()) f.add(new BlockPos(x, y + k, z));
            }
            filas.add(f);
        }
        frente = z0 - 1;
    }

    /** Lo primero hueco sobre el suelo de esa columna, en una sala o en el camino entre dos. */
    private static Integer suelo(Obra o, int x, int z) {
        for (Sala s : o.salas.values()) if (s.dentro(x, z) && s.techo) return s.y + 1;
        for (Union u : o.uniones) {
            if (u.tipo != Union.Tipo.PASILLO) continue;
            double[] c = u.cerca(x, z);
            if (c[0] <= u.mitad()) return (int) Math.floor(u.suelo(c[1])) + (u.suelo(c[1]) % 1 != 0 ? 2 : 1);
        }
        return null;
    }

    public boolean parada() { return parada > 0; }
    /** Primera fila que aún no ha mojado, medida como en los archivos. */
    public int frente() { return frente; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> suyos) {
        List<ServerPlayer> todos = c.hermanos();
        if (todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        ofrecer(c);
        mojar(c, todos);
        if (parada > 0) {
            if (--parada == 0) for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.SLIME_BLOCK_BREAK, 1.4F, 0.5F);
            return false;
        }
        if (espera > 0) {
            if (--espera == 40) for (ServerPlayer j : todos) {
                Reglas.sonar(c, j.position(), SoundEvents.WARDEN_AGITATED, 1.4F, 0.5F);
                Reglas.decir(j, "regla.saliva");
            }
            return false;
        }
        if (++reloj % RITMO != 0) return false;
        frente++;
        int i = frente - z0;
        if (i < filas.size()) for (BlockPos p : filas.get(i)) if (c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) {
            c.bloque(p.getX(), p.getY(), p.getZ(), Registros.SALIVA.get().defaultBlockState());
            puestas.add(p);
        }
        secar(c, frente - FILAS);
        if (i < filas.size() && !filas.get(i).isEmpty()) {
            Vec3 p = Vec3.atBottomCenterOf(c.origen().offset(filas.get(i).get(filas.get(i).size() / 2)));
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.SALIVA.get().defaultBlockState()), p.x, p.y + 2, p.z, 16, 4, 0.6, 0.4, 0.1);
            if (i % 2 == 0) Reglas.sonar(c, p, SoundEvents.PLAYER_SWIM, 1.6F, 0.5F);
        }
        if (i >= filas.size() + FILAS) volver(c);
        return false;
    }

    private void volver(Circulo c) {
        secar(c, Integer.MAX_VALUE);
        frente = z0 - 1;
        espera = SALE;
        nervio = golpes = 0;
        retirar(c);
    }

    /** Quita la que quede hasta esa fila. */
    private void secar(Circulo c, int hasta) {
        puestas.removeIf(p -> {
            if (p.getZ() > hasta) return false;
            c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            return true;
        });
    }

    private void mojar(Circulo c, List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            if (Caidos.caido(j) || !c.mundo().getBlockState(j.blockPosition()).is(Registros.SALIVA.get())) continue;
            if (parada == 0) Paquetes.enviar(j, new Paquetes.Empuje(0, FUERZA));
            if (j.tickCount % DANA == 0) j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano);
        }
    }

    /** El nervio que toca, mientras la riada no lo haya dejado atrás. */
    private void ofrecer(Circulo c) {
        while (nervio < nervios.size() && nervios.get(nervio).z - c.origen().getZ() < frente - 1) {
            nervio++;
            golpes = 0;
            retirar(c);
        }
        if (ofrecido || nervio >= nervios.size() || parada > 0) return;
        ofrecido = true;
        c.dar(Hermano.SEPULTURERO, new Faena(nervios.get(nervio), 2.8F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.nervio"), true, j -> golpear(c, j)));
    }

    private void golpear(Circulo c, ServerPlayer j) {
        if (parada > 0 || nervio >= nervios.size()) return;
        Vec3 p = nervios.get(nervio);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.CARNE.get().defaultBlockState()), p.x, p.y + 1.4, p.z, 14, 0.3, 0.4, 0.3, 0.1);
        Reglas.sonar(c, p, SoundEvents.SLIME_BLOCK_HIT, 1.6F, 0.6F + 0.2F * golpes);
        if (++golpes < GOLPES) return;
        golpes = 0;
        nervio++;
        parada = PARA;
        retirar(c);
        for (ServerPlayer o : c.hermanos()) {
            Reglas.sonar(c, o.position(), SoundEvents.RAVAGER_HURT, 1.4F, 0.5F);
            Reglas.decir(o, "regla.saliva.para");
        }
    }

    private void retirar(Circulo c) {
        if (ofrecido) c.dar(Hermano.SEPULTURERO, null);
        ofrecido = false;
    }

    @Override
    public void acabar(Circulo c) {
        secar(c, Integer.MAX_VALUE);
        retirar(c);
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
