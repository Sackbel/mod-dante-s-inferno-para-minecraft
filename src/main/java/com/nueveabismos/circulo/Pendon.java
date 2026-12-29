package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java pendon cada», en una pelea: aparece un pendón que se cae. Un hermano lo sostiene, sin apartarse ni pegar, y todos van a por él y descuidan la espalda;
 * el otro lo defiende. Si aguanta en pie, caen los enemigos de alrededor y los hermanos recobran el aliento; si nadie lo levanta, se crecen ellos.
 */
public final class Pendon implements Ganchos.Accion {
    public static final int PRIMERA = 150, DURA = 340, HACE_FALTA = 130;
    static final float RADIO = 1.9F;
    private static final double ONDA = 10;
    private static final float DANO = 16, AGUANTE = 28, ALIENTO = 5;

    private int cada, reloj, proximo = PRIMERA, queda, lleva;
    private Vec3 sitio;
    private ServerPlayer alferez;
    private final List<Display.BlockDisplay> piezas = new ArrayList<>();

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    // --- Para las pruebas
    public Vec3 sitio() { return sitio; }
    public ServerPlayer alferez() { return alferez; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (sitio == null) {
            if (reloj < proximo) return false;
            // sin los dos en pie, o ya sin enemigos, no sale
            if (!Reglas.enPie(todos) || c.enemigos().stream().noneMatch(EnemigoAbismo::isAlive)) {
                proximo = reloj + 20;
                return false;
            }
            plantar(c, todos);
        }
        queda--;
        ServerPlayer antes = alferez;
        alferez = todos.stream().filter(j -> !Caidos.caido(j) && !Combate.movimiento(j).esAtaque() && cerca(j)).min(Comparator.comparingDouble(j -> j.distanceToSqr(sitio))).orElse(null);
        // soltarlo un momento no lo echa todo a perder
        if (alferez != null) lleva++;
        else if (queda % 2 == 0 && lleva > 0) lleva--;
        if (alferez != antes) Reglas.sonar(c, sitio, alferez != null ? SoundEvents.ARMOR_EQUIP_LEATHER.value() : SoundEvents.WOOD_FALL, 1.6F, 0.8F);
        // también a los que van saliendo; con otro hermano en pie que lo defienda
        for (EnemigoAbismo e : c.enemigos()) e.atender(alferez != null && Reglas.enPie(todos) ? alferez : null);
        if (queda % 4 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, sitio, Math.min(1, lleva / (float) HACE_FALTA), RADIO, 12);
        if (alferez != null && lleva % 16 == 0) Reglas.sonar(c, sitio, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2, 0.6F + lleva * 0.6F / HACE_FALTA);
        if (queda % 20 == 0) for (ServerPlayer j : todos) Reglas.decir(j, alferez == null ? "regla.pendon" : j == alferez ? "regla.pendon.sosten" : "regla.pendon.defiende");
        ondear(c);
        if (lleva >= HACE_FALTA) alzar(c, todos);
        else if (queda <= 0) perder(c, todos);
        return false;
    }

    private boolean cerca(ServerPlayer j) { return j.position().subtract(sitio).horizontalDistance() <= RADIO && Math.abs(j.getY() - sitio.y) < 2; }

    private void plantar(Circulo c, List<ServerPlayer> todos) {
        sitio = ReglasPalacio.Baile.elegir(c, todos.get(0).position().lerp(todos.get(1).position(), 0.5));
        queda = DURA;
        lleva = 0;
        // todas las piezas giran sobre el pie: así cae y se levanta entero
        pieza(c, Blocks.STRIPPED_BIRCH_LOG.defaultBlockState(), 0, 0, 0.16F, 4.4F);
        pieza(c, Blocks.GOLD_BLOCK.defaultBlockState(), 0, 4.4, 0.3F, 0.3F);
        pieza(c, Blocks.STRIPPED_BIRCH_LOG.defaultBlockState(), 0.85, 4.1, 1.8F, 0.1F);
        for (int i = 0; i < 3; i++) for (int k = 0; k < 2; k++) pieza(c, ((i + k) % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).defaultBlockState(), 0.37 + i * 0.55, k == 0 ? 3.1 : 2.1 + i * 0.15, 0.55F, k == 0 ? 1 : 1 - i * 0.15F);
        ondear(c);
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, sitio.add(0, 2, 0), 24);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, sitio, 1.4F);
        Reglas.sonar(c, sitio, SoundEvents.RAID_HORN.value(), 4, 1.2F);
    }

    private void pieza(Circulo c, BlockState que, double lado, double alto, float ancho, float largo) {
        piezas.add(Gentio.figura(c, que, sitio, new Vec3(lado, alto, 0), ancho, largo, Math.min(ancho, 0.16F), 2));
    }

    /** Vencido mientras nadie lo sostiene; se endereza según se aguanta. */
    private void ondear(Circulo c) {
        float cae = (1 - Math.min(1, lleva / (HACE_FALTA * 0.4F))) * 34 + (alferez == null ? 6 : 0) + (float) Math.sin(reloj * 0.16) * 2, giro = (float) Math.sin(reloj * 0.11) * 9;
        for (Display.BlockDisplay d : piezas) {
            d.setXRot(cae);
            d.setYRot(giro);
        }
    }

    private void alzar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = alferez != null ? alferez : todos.get(0);
        Vec3 p = sitio;
        quitar(c);
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, p.add(0, 2, 0), 50);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 2);
        Reglas.sonar(c, p, SoundEvents.RAID_HORN.value(), 5, 1);
        Reglas.sonar(c, p, SoundEvents.BELL_BLOCK, 2, 1);
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e.isAlive() && !e.surgiendo() && e.distanceToSqr(p) < ONDA * ONDA) {
            Combate.golpeDevuelto(j, e, DANO, AGUANTE);
            if (e.isAlive()) e.derribar();
        }
        for (ServerPlayer o : todos) {
            if (!Caidos.caido(o)) o.heal(ALIENTO);
            Reglas.decir(o, "regla.pendon.bien");
        }
    }

    private void perder(Circulo c, List<ServerPlayer> todos) {
        Vec3 p = sitio;
        quitar(c);
        for (EnemigoAbismo e : c.enemigos()) if (e.isAlive()) {
            e.heal(e.getMaxHealth() * 0.12F);
            e.azuzar();
        }
        Reglas.sonar(c, p, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.2F, 0.7F);
        for (ServerPlayer o : todos) Reglas.decir(o, "regla.pendon.mal");
    }

    private void quitar(Circulo c) {
        if (sitio != null) c.enemigos().forEach(e -> e.atender(null));
        sitio = null;
        alferez = null;
        proximo = reloj + cada;
        piezas.forEach(Display.BlockDisplay::discard);
        piezas.clear();
    }

    @Override public void acabar(Circulo c) { quitar(c); }
}
