package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * «java acarreo sala x z»: vagonetas cargadas que cruzan la sala de lado a lado por sus carriles y se llevan por delante a quien pillen, hasta que los
 * dos llegan allí. Si en la sala hay una palanca, al tirar de ella se paran un rato y luego salta sola. En una pelea, sin datos: también arrollan a los enemigos.
 */
public final class Acarreo implements Ganchos.Accion {
    public static final int CADA = 104, AVISO = 30, PARADAS = 170;
    /** Dónde van los carriles, medido desde el centro de la sala. Los pinta el adorno «carriles». */
    static final int[] CARRILES = {-12, -4, 4, 12};
    private static final double VELOCIDAD = 0.6, RADIO = 4, LARGO = 1.7, ANCHO = 1.35;
    private static final float DANO = 5, DANO_ENEMIGO = 18;

    private Sala s;
    private Vec3 meta;
    private BlockPos palanca;
    private int reloj, paradas;
    private final Display.BlockDisplay[] carros = new Display.BlockDisplay[CARRILES.length];

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.obra().salas.get(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        for (BlockPos p : c.obra().palancas.values()) if (s.contiene(p.getX(), p.getY(), p.getZ())) palanca = p;
        if (palanca != null) c.tirada(palanca, false);
    }

    public boolean paradas() { return paradas > 0; }
    /** Por dónde va la de ese carril, medido desde el centro de la sala; fuera de ella no hay ninguna. */
    public double donde(int i) {
        double x = ((reloj + i * 37) % CADA - AVISO) * VELOCIDAD - s.ancho - 1;
        return i % 2 == 0 ? x : -x;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (paradas > 0) {
            if (--paradas == 0) {
                if (palanca != null) c.tirada(palanca, false);
                for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.PISTON_EXTEND, 1.2F, 0.5F);
            } else if (paradas < 50 && paradas % 10 == 0 && palanca != null) Reglas.sonar(c, Vec3.atCenterOf(c.origen().offset(palanca)), SoundEvents.LEVER_CLICK, 1.6F, 1.4F);
            return false;
        }
        if (palanca != null && reloj % 10 == 0 && meta != null) c.destello(palanca);
        if (reloj < 200 && reloj % 40 == 1) for (ServerPlayer j : todos) Reglas.decir(j, "regla.acarreo" + (Hermano.de(j) == Hermano.SEPULTURERO && palanca != null ? "" : ".otro"), net.minecraft.network.chat.Component.keybind("key.nueveabismos.especial"));
        reloj++;
        for (int i = 0; i < CARRILES.length; i++) {
            int t = (reloj + i * 37) % CADA;
            double x = donde(i);
            int hacia = i % 2 == 0 ? 1 : -1;
            if (t < AVISO) {
                // se oye venir y saltan chispas en la boca del túnel
                quitar(i);
                Vec3 boca = c.en(s.id, -hacia * (s.ancho - 1), 0.6, CARRILES[i]);
                if (t % 5 == 0) c.mundo().sendParticles(ParticleTypes.LAVA, boca.x, boca.y, boca.z, 2, 0.2, 0.3, 0.6, 0);
                if (t % 10 == 0) Reglas.sonar(c, boca, SoundEvents.NETHERITE_BLOCK_STEP, 1.8F, 0.5F + t * 0.01F);
                continue;
            }
            if (Math.abs(x) > s.ancho + 1.5) {
                quitar(i);
                continue;
            }
            if (carros[i] == null) sacar(c, i, x);
            Vec3 p = c.en(s.id, x, 0.02, CARRILES[i]);
            carros[i].moveTo(p.x, p.y, p.z, 0, 0);
            if (t % 12 == 0) Reglas.sonar(c, p, SoundEvents.NETHERITE_BLOCK_STEP, 1.6F, 0.6F);
            arrollar(c, todos, p, hacia);
        }
        return false;
    }

    private void arrollar(Circulo c, List<ServerPlayer> todos, Vec3 p, int hacia) {
        for (ServerPlayer j : todos) {
            if (Math.abs(j.getX() - p.x) > LARGO || Math.abs(j.getZ() - p.z) > ANCHO || Math.abs(j.getY() - p.y) > 1.6 || Caidos.caido(j) || Combate.esquivando(j)) continue;
            if (!j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano)) continue;
            Paquetes.enviar(j, new Paquetes.Empuje((float) (hacia * 0.5), (float) (j.getZ() < p.z ? -0.7 : 0.7)));
            Reglas.sonar(c, p, SoundEvents.IRON_GOLEM_DAMAGE, 1.4F, 0.6F);
        }
        if (todos.isEmpty()) return;
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            if (!e.isAlive() || e.invulnerableTime > 0 || Math.abs(e.getX() - p.x) > LARGO + e.getBbWidth() / 2 || Math.abs(e.getZ() - p.z) > ANCHO + e.getBbWidth() / 2 || Math.abs(e.getY() - p.y) > 2) continue;
            if (!e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO) || !e.isAlive()) continue;
            e.perderAguante(20, true);
            e.derribar();
        }
    }

    private void sacar(Circulo c, int i, double x) {
        Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(Registros.VAGONETA.get().de(i % 2 == 0 ? Direction.EAST : Direction.WEST, 1 + i % 3)));
        t.putInt("teleport_duration", 1);
        t.putFloat("width", 5);
        t.putFloat("height", 4);
        forma.put("translation", Feretro.lista(-1, 0, -1));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(2, 1.8F, 2));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        d.load(d.saveWithoutId(new CompoundTag()).merge(t));
        Vec3 p = c.en(s.id, x, 0.02, CARRILES[i]);
        d.moveTo(p.x, p.y, p.z, 0, 0);
        c.mundo().addFreshEntity(d);
        carros[i] = d;
    }

    private void quitar(int i) {
        if (carros[i] != null) carros[i].discard();
        carros[i] = null;
    }

    @Override
    public void palanca(Circulo c, BlockPos p) {
        if (!p.equals(palanca) || paradas > 0) return;
        paradas = PARADAS;
        c.tirada(palanca, true);
        for (ServerPlayer j : c.hermanos()) Reglas.sonar(c, j.position(), SoundEvents.ANVIL_LAND, 0.8F, 0.4F);
    }

    @Override
    public void acabar(Circulo c) {
        for (int i = 0; i < carros.length; i++) quitar(i);
        if (palanca != null) c.tirada(palanca, true);
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
