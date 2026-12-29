package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java flores sala x z sala x z...»: lo primero, donde se dejan; lo demás, dónde hay una flor, por turnos: una para Daniel, otra para David. Cada uno solo ve
 * brillar las de su hermano, así que se tienen que guiar el uno al otro. Cuando los dos tienen las suyas, las dejan en el sitio. Al que lleva mucho sin
 * dar con la suya le brilla también a él.
 */
public final class Flores implements Ganchos.Accion {
    /** Ticks hasta que uno empieza a ver también la suya. */
    public static final int PACIENCIA = 700;
    /** Lo que se queda encendida la columna de luz cada vez que se manda: poco, para que se apague al cogerla. */
    private static final int BRILLA = 16;
    private static final float ALCANCE = 2.2F;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private Vec3 sitio;
    private final Map<Hermano, List<Vec3>> flores = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Integer> lleva = new EnumMap<>(Hermano.class), espera = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Boolean> dejadas = new EnumMap<>(Hermano.class);
    private boolean empezado;
    private int reloj;

    @Override
    public void empezar(Circulo c, List<String> d) {
        for (Hermano h : DOS) {
            flores.put(h, new ArrayList<>());
            lleva.put(h, 0);
            espera.put(h, 0);
        }
        for (int i = 0; i < d.size() / 3; i++) {
            Vec3 p = c.en(d.get(i * 3), Double.parseDouble(d.get(i * 3 + 1)), 0, Double.parseDouble(d.get(i * 3 + 2)));
            if (i == 0) sitio = p; else flores.get(DOS.get((i - 1) % 2)).add(p);
        }
    }

    // --- Para las pruebas
    public Vec3 flor(Hermano h) { return acabo(h) ? null : flores.get(h).get(lleva.get(h)); }
    public int lleva(Hermano h) { return lleva.get(h); }
    /** Si ese hermano ve brillar la flor de {@code h}. */
    public boolean ve(Hermano quien, Hermano h) { return !acabo(h) && (quien != h || espera.get(h) >= PACIENCIA); }

    private boolean acabo(Hermano h) { return lleva.get(h) >= flores.get(h).size(); }
    private boolean todas() { return DOS.stream().allMatch(this::acabo); }

    private void ofrecer(Circulo c, Hermano h) {
        if (dejadas.containsKey(h)) c.dar(h, null);
        else if (todas()) c.dar(h, new Faena(sitio, ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.flores.dejar"), true, j -> dejar(c, h)));
        else c.dar(h, acabo(h) ? null : new Faena(flor(h), ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.flores"), false, j -> coger(c, h)));
    }

    private void coger(Circulo c, Hermano h) {
        if (acabo(h)) return;
        Vec3 p = flor(h);
        lleva.merge(h, 1, Integer::sum);
        espera.put(h, 0);
        for (ServerPlayer j : c.hermanos()) c.mundo().sendParticles(j, ParticleTypes.CHERRY_LEAVES, true, p.x, p.y + 0.6, p.z, 10, 0.3, 0.3, 0.3, 0);
        Reglas.sonar(c, p, SoundEvents.AZALEA_LEAVES_BREAK, 1, 1.2F);
        Reglas.sonar(c, p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.7F + 0.2F * lleva.get(h));
        for (Hermano x : DOS) ofrecer(c, x);
    }

    private void dejar(Circulo c, Hermano h) {
        if (dejadas.put(h, true) != null) return;
        // un ramo a cada lado
        int lado = h == Hermano.SEPULTURERO ? 1 : -1;
        BlockPos o = BlockPos.containing(sitio).subtract(c.origen());
        BlockState[] ramo = {Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.WHITE_TULIP.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState()};
        for (int i = 0; i < ramo.length; i++) {
            BlockPos p = o.offset(lado * (1 + i), 0, 1 - i % 2);
            if (c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) c.bloque(p.getX(), p.getY(), p.getZ(), ramo[i]);
        }
        Reglas.sonar(c, sitio, SoundEvents.CHERRY_LEAVES_PLACE, 1.4F, 0.8F);
        ofrecer(c, h);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (!empezado) {
            empezado = true;
            for (Hermano h : DOS) ofrecer(c, h);
        }
        if (dejadas.size() == DOS.size()) return true;
        for (Hermano h : DOS) {
            if (acabo(h)) continue;
            espera.merge(h, 1, Integer::sum);
            Vec3 p = flor(h);
            for (ServerPlayer j : todos) if (reloj % 10 == 0 && ve(Hermano.de(j), h)) Paquetes.enviar(j, new Efecto(Efecto.Clase.SALIDA, -1, (float) p.x, (float) p.y, (float) p.z, 0, 1, BRILLA));
            for (ServerPlayer j : todos) if (reloj % 4 == 0 && ve(Hermano.de(j), h)) c.mundo().sendParticles(j, ParticleTypes.END_ROD, true, p.x, p.y + 0.9, p.z, 2, 0.12, 0.7, 0.12, 0.004);
        }
        return false;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        return todas() ? dejadas.containsKey(h) ? "regla.flores.espera" : "regla.flores.dejar" : acabo(h) ? "regla.flores.guia" : espera.get(h) >= PACIENCIA ? "regla.flores.tuya" : "regla.flores";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return todas() ? sitio : flor(h); }
    @Override public void acabar(Circulo c) { for (Hermano h : DOS) c.dar(h, null); }
}
