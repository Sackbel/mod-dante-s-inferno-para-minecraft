package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java retirada sala x z»: llegar los dos allí andando contra un ejército que huye. Viene a oleadas: a quien va solo lo arrastra; si los dos van hombro con
 * hombro, la gente se abre, y detrás de algo macizo tampoco llega. En cada oleada baja un caballo suelto derecho a ellos, y hay que apartarse a la vez.
 * Sin datos, en una pelea.
 */
public final class Retirada implements Ganchos.Accion {
    public static final int CALMA = 70, AVISO = 30, TROPEL = 130;
    /** Lo juntos que tienen que ir. */
    public static final double JUNTOS = 2.4;
    public static final int CABALLO = 24, GALOPA = 36;
    private static final double LLEGA = 4, RAPIDEZ = 0.95, ANCHO = 1.4, LEJOS = 32;
    private static final float FUERZA = 0.085F, DANO = 5;

    private final Gentio gente = new Gentio();
    private Sala s;
    private Vec3 meta;
    private int reloj = 20;
    private Display.BlockDisplay caballo;
    private double calle, z;
    private boolean viene;
    private final Set<Hermano> arrastrados = EnumSet.noneOf(Hermano.class);

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.sala(d.get(0));
        if (d.size() > 2) meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
    }

    // --- Para las pruebas
    public boolean tropel() { return fase() >= CALMA + AVISO; }
    public int cuantos() { return gente.cuantos(); }
    /** Por dónde va el caballo, o null. */
    public Vec3 caballo(Circulo c) { return caballo == null ? null : c.en(s.id, calle, 0, z); }
    public boolean arrastra(Hermano h) { return arrastrados.contains(h); }

    private int fase() { return reloj % (CALMA + AVISO + TROPEL); }

    private double local(Circulo c, ServerPlayer j, boolean x) {
        Vec3 o = c.en(s.id, 0, 0, 0);
        return x ? j.getX() - o.x : j.getZ() - o.z;
    }

    private boolean dentro(Circulo c, ServerPlayer j) { return Math.abs(local(c, j, false)) < s.largo && Math.abs(local(c, j, true)) < s.ancho + 1; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= LLEGA)) return true;
        reloj++;
        int t = fase();
        arrastrados.clear();
        double mas = -s.largo;
        for (ServerPlayer j : todos) mas = Math.max(mas, local(c, j, false));
        double desde = Math.min(s.largo - 4, mas + LEJOS);
        // en la calma pasan los rezagados
        gente.tick(c, s, todos, t >= CALMA ? 3 : 16, desde);
        if (t == CALMA) for (ServerPlayer j : todos) {
            Reglas.sonar(c, j.position().add(0, 2, 12), SoundEvents.RAID_HORN.value(), 4, 0.6F);
            Reglas.sonar(c, j.position().add(0, 0, 9), SoundEvents.RAVAGER_STEP, 2, 0.5F);
        }
        if (t >= CALMA && t % 7 == 0) for (ServerPlayer j : todos) if (dentro(c, j)) Reglas.sonar(c, j.position().add(c.azar().nextInt(7) - 3, 0, 5), SoundEvents.HORSE_STEP, 1.2F, 0.5F + c.azar().nextFloat() * 0.3F);
        if (t >= CALMA + AVISO) empujar(c, todos, t);
        jaco(c, todos, t);
        return false;
    }

    private void empujar(Circulo c, List<ServerPlayer> todos, int t) {
        boolean juntos = todos.size() >= 2 && todos.get(0).position().distanceTo(todos.get(1).position()) <= JUNTOS && todos.stream().noneMatch(Caidos::caido);
        for (ServerPlayer j : todos) {
            if (juntos || Caidos.caido(j) || !dentro(c, j) || Vendaval.resguardado(c, j.blockPosition(), 0, 1)) continue;
            arrastrados.add(Hermano.de(j));
            Paquetes.enviar(j, new Paquetes.Empuje(0, -FUERZA));
            if (t % 12 == 0) {
                c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), j.getX(), j.getY() + 0.3, j.getZ() + 0.6, 6, 0.5, 0.3, 0.2, 0.05);
                Reglas.sonar(c, j.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.7F, 0.6F);
            }
        }
    }

    /** El caballo: primero se marca por dónde va a pasar. */
    private void jaco(Circulo c, List<ServerPlayer> todos, int t) {
        if (t == CALMA + AVISO + CABALLO) {
            double x = 0, delante = -s.largo;
            int n = 0;
            for (ServerPlayer j : todos) if (dentro(c, j)) {
                x += local(c, j, true);
                delante = Math.max(delante, local(c, j, false));
                n++;
            }
            viene = n > 0;
            if (!viene) return;
            // separados, a por el que va más adelantado
            if (n > 1 && Math.abs(local(c, todos.get(0), true) - local(c, todos.get(1), true)) > 3) {
                for (ServerPlayer j : todos) if (local(c, j, false) == delante) x = local(c, j, true);
            } else x /= n;
            calle = x;
            z = Math.min(s.largo - 1, delante + LEJOS);
            for (int k = 0; k < 4; k++) Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, c.en(s.id, calle, 0.2, Math.min(s.largo - 1, delante - 1 + k * 3)), 0, (float) ANCHO, GALOPA + 10);
            Reglas.sonar(c, c.en(s.id, calle, 1, Math.min(z, delante + 14)), SoundEvents.HORSE_ANGRY, 4, 0.7F);
        }
        if (!viene || t < CALMA + AVISO + CABALLO + GALOPA / 2) return;
        if (caballo == null) caballo = Gentio.figura(c, Registros.MONTURA.get().de(Direction.NORTH, 0), c.en(s.id, calle, 0, z), 1.5F, 2);
        // sale cuando ya se ha visto la marca, y llega un momento después
        z -= RAPIDEZ;
        if (z < -s.largo + 1 || t < CALMA) {
            quitar();
            return;
        }
        Vec3 p = c.en(s.id, calle, 0, z);
        caballo.setPos(p.add(0, Math.abs(Math.sin(t * 0.45)) * 0.35, 0));
        if (t % 5 == 0) {
            Reglas.sonar(c, p, SoundEvents.HORSE_GALLOP, 2.4F, 0.7F);
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), p.x, p.y + 0.3, p.z, 10, 0.5, 0.2, 0.6, 0.1);
        }
        for (ServerPlayer j : todos) {
            double dx = local(c, j, true) - calle, dz = local(c, j, false) - z;
            if (Math.abs(dx) > ANCHO || Math.abs(dz) > 1.5 || Caidos.caido(j) || Combate.esquivando(j) || Vendaval.resguardado(c, j.blockPosition(), 0, 1)) continue;
            if (!j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano)) continue;
            Paquetes.enviar(j, new Paquetes.Empuje(dx < 0 ? -0.5F : 0.5F, -0.7F));
            Reglas.sonar(c, p, SoundEvents.HORSE_LAND, 1.6F, 0.6F);
        }
    }

    private void quitar() {
        if (caballo != null) caballo.discard();
        caballo = null;
        viene = false;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (viene) return "regla.retirada.caballo";
        if (arrastrados.contains(h)) return "regla.retirada.juntos";
        return fase() >= CALMA ? "regla.retirada" : null;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }

    @Override
    public void acabar(Circulo c) {
        gente.quitar();
        quitar();
    }
}
