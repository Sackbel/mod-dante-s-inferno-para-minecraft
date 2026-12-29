package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java filas sala x z [campana]»: hileras de rescoldo que arden por turnos, de tres en tres, hasta que los dos llegan allí. Las pinta el adorno «filas».
 * Si el campanero toca la campana, se ahogan todas un rato; luego tarda en volver a servir. En una pelea, sin datos: también queman a los enemigos.
 */
public final class Filas implements Ganchos.Accion {
    public static final int CICLO = 126, AVISO = 26, ARDE = 42, AHOGADAS = 130, REARMA = 60;
    private static final int GRUPOS = 3, ENTRE = 8;
    private static final double RADIO = 4, MEDIA = 1.6;
    private static final float DANO = 3, DANO_ENEMIGO = 12;

    private Sala s;
    private Vec3 meta;
    private BlockPos campana;
    private int reloj, despierta, quietas, espera;
    private int[] filas;
    private boolean[] prendidas;

    /** Dónde van, medidas desde el centro de la sala: entre una y otra caben cinco pasos a salvo. */
    static int[] filas(Sala s) {
        int n = (s.largo * 2 - 22) / ENTRE;
        int[] f = new int[n];
        for (int i = 0; i < n; i++) f[i] = -s.largo + 12 + i * ENTRE;
        return f;
    }

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        if (d.size() > 3) campana = c.obra().campanas.get(d.get(3));
        preparar();
    }

    /** Sin meta: la que manda es otra mecánica. */
    void empezar(Circulo c, Sala sala) {
        s = sala;
        for (BlockPos p : c.obra().campanas.values()) if (s.contiene(p.getX(), p.getY(), p.getZ())) campana = p;
        preparar();
    }

    private void preparar() {
        filas = filas(s);
        prendidas = new boolean[filas.length];
    }

    private int fase(int i) { return (reloj + i % GRUPOS * (CICLO / GRUPOS)) % CICLO; }
    public boolean ahogadas() { return quietas > 0; }
    public boolean sirve() { return quietas == 0 && espera == 0; }
    public int cuantas() { return filas.length; }
    public boolean arde(int i) { return quietas == 0 && despierta >= AVISO && toca(i); }
    private boolean toca(int i) { return fase(i) >= AVISO && fase(i) < AVISO + ARDE; }
    public Vec3 fila(Circulo c, int i) { return c.en(s.id, 0, 0, filas[i]); }

    /** Si en ese punto hay llamas ahora mismo. */
    boolean quema(Circulo c, Vec3 p) {
        Vec3 m = c.en(s.id, 0, 0, 0);
        if (Math.abs(p.x - m.x) > s.ancho || Math.abs(p.y - m.y) > 1.5) return false;
        for (int i = 0; i < filas.length; i++) if (arde(i) && Math.abs(p.z - m.z - filas[i]) <= MEDIA) return true;
        return false;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (quietas > 0) {
            if (--quietas == 0) {
                espera = REARMA;
                // al volver, también avisan antes
                despierta = 0;
            }
        } else {
            reloj++;
            despierta++;
            if (espera > 0) espera--;
        }
        for (int i = 0; i < filas.length; i++) {
            pintar(c, i, arde(i));
            int f = fase(i);
            if (quietas > 0 || f >= AVISO + ARDE) continue;
            Vec3 p = fila(c, i);
            if (f < AVISO || despierta < AVISO) {
                // antes de arder echa humo y chispas
                if (f % 4 == 0) c.mundo().sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 5, s.ancho * 0.5, 0.1, 0.6, 0);
                if (f % 6 == 0) c.mundo().sendParticles(ParticleTypes.SMOKE, p.x, p.y + 0.2, p.z, 16, s.ancho * 0.5, 0.1, 0.6, 0.02);
            } else {
                if (f == AVISO || despierta == AVISO) for (ServerPlayer j : todos) if (Math.abs(j.getZ() - p.z) < 20) Reglas.sonar(c, new Vec3(j.getX(), p.y, p.z), SoundEvents.FIRECHARGE_USE, 0.8F, 0.6F);
                if (f % 5 == 0) c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.8, p.z, 18, s.ancho * 0.5, 0.6, 0.5, 0.02);
            }
        }
        for (ServerPlayer j : todos) {
            if (!quema(c, j.position()) || Caidos.caido(j) || Combate.esquivando(j) || !j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano)) continue;
            // hacia el lado por el que se sale antes
            double z = j.getZ() - c.en(s.id, 0, 0, 0).z;
            int cerca = 0;
            for (int i = 1; i < filas.length; i++) if (Math.abs(z - filas[i]) < Math.abs(z - filas[cerca])) cerca = i;
            Paquetes.enviar(j, new Paquetes.Empuje(0, z < filas[cerca] ? -0.5F : 0.5F));
            Reglas.sonar(c, j.position(), SoundEvents.PLAYER_HURT_ON_FIRE, 0.8F, 0.9F);
        }
        if (!todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos()))
            if (e.isAlive() && e.invulnerableTime == 0 && quema(c, e.position())) e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO);
        return false;
    }

    /** Las llamas que se ven, una casilla sí y otra no. */
    private void pintar(Circulo c, int i, boolean arde) {
        if (prendidas[i] == arde) return;
        prendidas[i] = arde;
        for (int x = s.x - s.ancho + 1; x < s.x + s.ancho; x++) {
            int z = s.z + filas[i] + Math.floorMod(x, 3) - 1;
            var hay = c.obra().lienzo.en(x, s.y + 1, z);
            if (!c.obra().lienzo.en(x, s.y, z).is(Registros.RESCOLDO.get()) || !hay.isAir() && !hay.is(Registros.LLAMA.get())) continue;
            c.bloque(x, s.y + 1, z, (arde ? Registros.LLAMA.get() : Blocks.AIR).defaultBlockState());
        }
    }

    @Override
    public void campana(Circulo c, BlockPos p) {
        if (!p.equals(campana)) return;
        if (!sirve()) {
            for (ServerPlayer j : c.hermanos()) if (quietas == 0 && Hermano.de(j) == Hermano.CAMPANERO) Reglas.decir(j, "regla.filas.espera");
            return;
        }
        quietas = AHOGADAS;
        for (ServerPlayer j : c.hermanos()) Reglas.sonar(c, j.position(), SoundEvents.FIRE_EXTINGUISH, 1, 0.6F);
    }

    @Override public void acabar(Circulo c) { for (int i = 0; i < filas.length; i++) pintar(c, i, false); }
    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
    @Override public BlockPos toca(Circulo c) { return sirve() ? campana : null; }
}
