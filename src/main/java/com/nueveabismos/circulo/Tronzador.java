package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java tronzador columna sala x z»: la sierra de dos. Uno a cada lado del tronco, tiran por turnos: tira uno, y el otro la deja ir. Si llevan el compás corta el
 * doble; si tira a quien no le toca, se atasca. Al acabar, la columna (escrita con «serrada», en ese mismo sitio) cae y hace de puente. Detrás, «abrir columna».
 */
public final class Tronzador implements Ganchos.Accion {
    /** Lo que hay que cortar; ticks que se atasca; y lo que se puede tardar sin perder el compás. */
    public static final int CORTE = 24, ATASCO = 30, COMPAS = 26, RACHA = 3;
    /** Quien acaba de tirar puede pulsar otra vez sin querer. */
    private static final int REBOTE = 7;
    public static final double LADO = 3.6;
    private static final float ALCANCE = 1.7F, TALLA = 2.2F;
    private static final double RECORRE = 0.7;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private String columna;
    private Vec3 pie;
    private Hermano toca = Hermano.SEPULTURERO;
    private int reloj, ultima = -99, atasco, corte, racha;
    private boolean cayendo, hecho;
    private Display sierra;

    @Override
    public void empezar(Circulo c, List<String> d) {
        columna = d.get(0);
        pie = c.en(d.get(1), Double.parseDouble(d.get(2)), 0, Double.parseDouble(d.get(3)));
        sierra = Guia.figura(c, Registros.SIERRA.get().de(Direction.NORTH, 0), hoja(), TALLA);
        for (Hermano h : DOS) ofrecer(c, h);
    }

    // --- Para las pruebas
    public Hermano toca() { return toca; }
    public int corte() { return corte; }
    public boolean atascada() { return atasco > 0; }
    public boolean cayendo() { return cayendo; }

    private static int lado(Hermano h) { return h == Hermano.SEPULTURERO ? 1 : -1; }
    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    private Vec3 puesto(Hermano h) { return pie.add(lado(h) * LADO, 0, -0.6); }

    /** Más adentro cuanto más lleva cortado, y hacia quien tiró el último. */
    private Vec3 hoja() {
        double x = ultima < 0 ? 0 : lado(otro(toca)) * RECORRE;
        return pie.add(x, 0.2, -2 + 2.6 * Math.min(1, corte / (double) CORTE));
    }

    private void ofrecer(Circulo c, Hermano h) {
        boolean suya = h == toca;
        c.dar(h, new Faena(puesto(h), ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.tronzador" + (suya ? "" : ".suelta")), true, j -> tirar(c, h)));
    }

    private void tirar(Circulo c, Hermano h) {
        if (cayendo || atasco > 0) return;
        if (h != toca) {
            if (reloj - ultima <= REBOTE) return;
            atasco = ATASCO;
            racha = 0;
            corte = Math.max(0, corte - 1);
            Reglas.sonar(c, pie, SoundEvents.ANVIL_PLACE, 1, 1.5F);
            c.mundo().sendParticles(ParticleTypes.CRIT, pie.x, pie.y + 1.2, pie.z - 1.5, 14, 1, 0.2, 0.2, 0.2);
            return;
        }
        // el otro no puede haber tirado estando lejos: tienen que seguir los dos en su puesto
        if (c.hermanos().stream().anyMatch(j -> puesto(Hermano.de(j)).subtract(j.position()).horizontalDistance() > ALCANCE + 1)) {
            for (ServerPlayer j : c.hermanos()) Reglas.decir(j, "regla.tronzador.dos");
            return;
        }
        racha = reloj - ultima <= COMPAS ? racha + 1 : 0;
        corte += racha >= RACHA ? 2 : 1;
        ultima = reloj;
        toca = otro(h);
        Reglas.sonar(c, pie, SoundEvents.UI_STONECUTTER_TAKE_RESULT, 1.4F, (h == Hermano.SEPULTURERO ? 0.62F : 0.5F) + (racha >= RACHA ? 0.12F : 0));
        Reglas.sonar(c, pie, SoundEvents.WOOD_BREAK, 0.8F, 0.6F);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STRIPPED_OAK_WOOD.defaultBlockState()), pie.x + lado(h) * 1.7, pie.y + 1.1, pie.z - 0.8, racha >= RACHA ? 26 : 14, 0.2, 0.15, 0.7, 0.08);
        if (corte >= CORTE) caer(c);
        else for (Hermano x : DOS) ofrecer(c, x);
    }

    private void caer(Circulo c) {
        cayendo = true;
        for (Hermano h : DOS) c.dar(h, null);
        quitar();
        c.derribar(columna, () -> hecho = true);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (atasco > 0) atasco--;
        if (sierra != null) {
            Vec3 p = hoja();
            // atascada, tiembla
            if (atasco > 0) p = p.add(reloj % 4 < 2 ? 0.05 : -0.05, 0, 0);
            sierra.moveTo(p.x, p.y, p.z, 0, 0);
        }
        // a punto de caer, se queja
        if (!cayendo && corte > CORTE * 0.7 && reloj % 22 == 0) Reglas.sonar(c, pie, SoundEvents.WOODEN_DOOR_OPEN, 1.4F, 0.5F);
        return hecho;
    }

    private void quitar() {
        if (sierra != null) sierra.discard();
        sierra = null;
    }

    @Override
    public String aviso(Circulo c, Hermano h) { return cayendo ? "regla.tronzador.cae" : atasco > 0 ? "regla.tronzador.atasco" : h == toca ? "regla.tronzador" : "regla.tronzador.suelta"; }
    @Override public Vec3 meta(Circulo c, Hermano h) { return cayendo ? null : puesto(h); }

    @Override
    public void acabar(Circulo c) {
        quitar();
        for (Hermano h : DOS) c.dar(h, null);
    }
}
