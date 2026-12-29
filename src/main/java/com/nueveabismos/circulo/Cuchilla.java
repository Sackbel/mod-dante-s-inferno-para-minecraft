package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java cuchilla sala x z»: mientras no llegan los dos allí, una hoja enorme parte la mesa de lado a lado, cada vez por donde va uno de los dos.
 * Una fila de sombras avisa de por dónde. En los extremos de la sala no cae. En una pelea, sin datos: dura lo que ella, y también parte a los enemigos.
 */
public final class Cuchilla implements Ganchos.Accion {
    public static final int CADA = 74, AVISO = 36;
    private static final int BAJA = 5, QUEDA = 16;
    private static final double RADIO = 4, GRUESO = 1.5, ALTO = 26, MARGEN = 8;
    private static final float DANO = 6, DANO_ENEMIGO = 18;

    private Sala s;
    private Vec3 meta;
    private int reloj, turno;
    /** Por dónde va a caer, medido desde el centro de la sala. */
    private double z;
    private Display.BlockDisplay hoja;

    @Override
    public void empezar(Circulo c, List<String> datos) {
        s = datos.isEmpty() ? c.campo() : c.obra().salas.get(datos.get(0));
        if (datos.size() > 2) meta = c.en(s.id, Double.parseDouble(datos.get(1)), 0, Double.parseDouble(datos.get(2)));
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        int t = ++reloj % CADA;
        if (t == 0) apuntar(c, todos);
        if (reloj < CADA) return false;
        if (t == AVISO - BAJA) sacar(c);
        if (hoja != null && t >= AVISO - BAJA && t <= AVISO) mover(c, ALTO * (AVISO - t) / BAJA);
        if (t == AVISO) golpear(c, todos, z);
        if (t > AVISO + QUEDA && hoja != null) mover(c, (t - AVISO - QUEDA) * 2.5);
        if (t == AVISO + QUEDA + 12) quitar();
        return false;
    }

    private void apuntar(Circulo c, List<ServerPlayer> todos) {
        if (todos.isEmpty()) return;
        ServerPlayer j = todos.get(turno++ % todos.size());
        z = Math.clamp(j.getZ() - c.en(s.id, 0, 0, 0).z, -s.largo + MARGEN, s.largo - MARGEN);
        for (int x = -s.ancho + 2; x < s.ancho; x += 4) Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, c.en(s.id, x, 0, z), 0, (float) GRUESO, AVISO);
        for (ServerPlayer o : todos) {
            Reglas.sonar(c, o.position(), SoundEvents.TRIDENT_RIPTIDE_3.value(), 1, 0.5F);
            if (turno < 4) Reglas.decir(o, "regla.cuchilla");
        }
    }

    private void sacar(Circulo c) {
        quitar();
        hoja = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(Blocks.IRON_BLOCK.defaultBlockState()));
        t.putInt("teleport_duration", 1);
        t.putFloat("width", s.ancho * 2 + 8);
        t.putFloat("height", 14);
        forma.put("translation", Feretro.lista(-s.ancho - 2, 0, -0.2F));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(s.ancho * 2 + 4, 11, 0.4F));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        hoja.load(hoja.saveWithoutId(new CompoundTag()).merge(t));
        mover(c, ALTO);
        c.mundo().addFreshEntity(hoja);
    }

    private void mover(Circulo c, double alto) {
        Vec3 p = c.en(s.id, 0, alto, z);
        hoja.moveTo(p.x, p.y, p.z, 0, 0);
    }

    /** Hiere a quien pille debajo, menos si está esquivando. */
    public void golpear(Circulo c, List<ServerPlayer> todos, double donde) {
        Vec3 p = c.en(s.id, 0, 0, donde);
        for (int x = -s.ancho + 3; x < s.ancho; x += 6) Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p.add(x, 0, 0), 0.5F);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WHITE_WOOL.defaultBlockState()), p.x, p.y + 0.2, p.z, 60, s.ancho * 0.5, 0.2, 0.4, 0.2);
        Reglas.sonar(c, p, SoundEvents.ANVIL_LAND, 1.6F, 0.4F);
        for (ServerPlayer j : todos)
            if (Math.abs(j.getZ() - p.z) < GRUESO && Math.abs(j.getY() - p.y) < 8 && !Caidos.caido(j) && !Combate.esquivando(j))
                j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano);
        if (todos.isEmpty()) return;
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            if (!e.isAlive() || Math.abs(e.getZ() - p.z) >= GRUESO + e.getBbWidth() / 2 || Math.abs(e.getY() - p.y) >= 8) continue;
            e.invulnerableTime = 0;
            if (!e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO) || !e.isAlive()) continue;
            e.perderAguante(20, true);
            e.derribar();
        }
    }

    private void quitar() {
        if (hoja != null) hoja.discard();
        hoja = null;
    }

    @Override public void acabar(Circulo c) { quitar(); }
    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
