package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa la historia. «java faltas sala»: en una sala con el adorno «cocina», tres cosas dejan de estar como en la primera. Solo vale señalarlas entre los
 * dos: uno, y el otro lo mismo antes de que pase un rato. Lo acertado vuelve a su sitio; al fallar se apaga la luz y cambian las que quedaban por encontrar.
 */
public final class Faltas implements Ganchos.Accion {
    /** Cuántas hay, y ticks que vale lo que señala uno mientras llega el otro. */
    public static final int CUANTAS = 3, VALE = 120;
    /** A partir de aquí, sin acertar ninguna, se les insinúa dónde mirar. */
    public static final int PACIENCIA = 1600;
    private static final double ALCANCE = 2;
    private static final float DANO = 2;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private Sala s;
    private List<Cocina.Cosa> cosas;
    private final TreeSet<Integer> mal = new TreeSet<>();
    private final Map<Hermano, Integer> ofrecido = new EnumMap<>(Hermano.class), senala = new EnumMap<>(Hermano.class), desde = new EnumMap<>(Hermano.class);
    private int reloj, bien, fallos, lento;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        cosas = Cocina.cosas(s);
    }

    // --- Para las pruebas
    public TreeSet<Integer> mal() { return new TreeSet<>(mal); }
    public int bien() { return bien; }
    public int fallos() { return fallos; }
    public int cuantas() { return cosas.size(); }
    public Vec3 junto(Circulo c, int i) { return c.en(s.id, cosas.get(i).x(), 0, cosas.get(i).z()); }

    private void poner(Circulo c, int i, boolean comoEstaba) {
        Cocina.Cosa q = cosas.get(i);
        (comoEstaba ? q.bien() : q.mal()).forEach((p, v) -> c.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), v));
    }

    /** A oscuras, para que nadie lo vea cambiar. */
    private void cambiar(Circulo c, List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) Efecto.de(j, Efecto.Clase.NEGRO, j.position(), 0, 0, 24);
        for (int i : mal) poner(c, i, true);
        TreeSet<Integer> antes = new TreeSet<>(mal);
        mal.clear();
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < cosas.size(); i++) if (!antes.contains(i)) l.add(i);
        while (mal.size() < CUANTAS - bien) mal.add(l.remove(c.azar().nextInt(l.size())));
        for (int i : mal) poner(c, i, false);
        senala.clear();
        lento = 0;
        Reglas.sonar(c, c.en(s.id, 0, 1, 0), SoundEvents.CANDLE_EXTINGUISH, 2, 0.6F);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (reloj++ == 0) cambiar(c, todos);
        if (bien >= CUANTAS) return true;
        senala.keySet().removeIf(h -> reloj - desde.get(h) > VALE);
        for (ServerPlayer j : todos) ofrecer(c, j);
        if (++lento > PACIENCIA && reloj % 12 == 0) {
            Vec3 p = junto(c, mal.first());
            c.mundo().sendParticles(ParticleTypes.END_ROD, p.x, p.y + 1, p.z, 2, 0.5, 0.6, 0.5, 0.004);
        }
        if (senala.size() < 2) return false;
        int a = senala.get(Hermano.SEPULTURERO), b = senala.get(Hermano.CAMPANERO);
        if (a != b) return false;
        senala.clear();
        if (mal.remove(a)) {
            bien++;
            lento = 0;
            poner(c, a, true);
            Reglas.sonar(c, junto(c, a), SoundEvents.AMETHYST_BLOCK_CHIME, 1.8F, 0.8F + bien * 0.15F);
            for (ServerPlayer j : todos) Reglas.decir(j, "regla.faltas.bien");
            return false;
        }
        fallos++;
        cambiar(c, todos);
        Reglas.sonar(c, junto(c, a), SoundEvents.WITCH_CELEBRATE, 1.4F, 0.7F);
        for (ServerPlayer j : todos) {
            Tren.herir(c, j, DANO);
            Reglas.decir(j, "regla.faltas.mal");
        }
        return false;
    }

    private void ofrecer(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        int cual = -1;
        double cerca = ALCANCE;
        for (int i = 0; i < cosas.size(); i++) {
            Vec3 v = j.position().subtract(junto(c, i));
            if (Math.abs(v.y) > 3 || v.horizontalDistance() >= cerca) continue;
            cerca = v.horizontalDistance();
            cual = i;
        }
        // lo ya señalado no se vuelve a ofrecer hasta que caduque
        if (cual >= 0 && senala.getOrDefault(h, -1) == cual) cual = -1;
        if (ofrecido.getOrDefault(h, -1) == cual) return;
        ofrecido.put(h, cual);
        int i = cual;
        c.dar(h, i < 0 ? null : new Faena(junto(c, i), (float) ALCANCE + 0.3F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.faltas"), true, o -> {
            senala.put(h, i);
            desde.put(h, reloj);
            Reglas.sonar(c, junto(c, i), SoundEvents.NOTE_BLOCK_HAT.value(), 1.2F, h == Hermano.SEPULTURERO ? 1.2F : 0.8F);
        }));
    }

    @Override public String aviso(Circulo c, Hermano h) {
        return senala.containsKey(h) ? "regla.faltas.tuya" : senala.isEmpty() ? "regla.faltas" : "regla.faltas.suya";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return mal.isEmpty() ? null : junto(c, mal.first()); }

    @Override public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        for (int i : mal) poner(c, i, true);
        mal.clear();
    }
}
