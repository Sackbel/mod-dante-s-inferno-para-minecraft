package com.nueveabismos.circulo;

import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java puntal puerta sala x z sala x z»: una puerta que se cierra sola. Mientras uno la aguanta a fuerza de pulsar desde el primer sitio, el otro pasa
 * y la aguanta desde el segundo. Nunca se cierra con alguien debajo. Al acabar queda abierta; en el archivo, detrás va «abrir puerta».
 */
public final class Puntal implements Ganchos.Accion {
    /** Lo que da cada tirón, desde cuánto se abre y hasta dónde se puede acumular: margen de sobra para el retraso de la red. */
    public static final int TIRON = 16, ABRE = 40, TOPE = 64;
    private static final float ALCANCE = 2.6F;

    private String puerta;
    private Vec3 aqui, alli, medio;
    private int fuerza;
    private final Map<Hermano, Boolean> pasado = new EnumMap<>(Hermano.class);

    @Override
    public void empezar(Circulo c, List<String> d) {
        puerta = d.get(0);
        aqui = sitio(c, d, 1);
        alli = sitio(c, d, 4);
        var celdas = c.obra().puertas.get(puerta).celdas;
        medio = Vec3.atBottomCenterOf(c.origen().offset(BlockPos.of(celdas.getLong(celdas.size() / 2))));
        c.cerrar(puerta);
    }

    private static Vec3 sitio(Circulo c, List<String> d, int i) { return c.en(d.get(i), Double.parseDouble(d.get(i + 1)), 0, Double.parseDouble(d.get(i + 2))); }

    /** Cuánto ha dejado atrás la puerta, en bloques. */
    private double lado(Vec3 p) {
        Vec3 v = alli.subtract(aqui).multiply(1, 0, 1).normalize();
        return p.subtract(medio).dot(v);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        List<ServerPlayer> dos = c.hermanos();
        for (ServerPlayer j : dos) {
            Hermano h = Hermano.de(j);
            boolean ya = lado(j.position()) > 1.5;
            if (pasado.getOrDefault(h, !ya) == ya) continue;
            pasado.put(h, ya);
            c.dar(h, new Faena(ya ? alli : aqui, ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.puntal"), true, q -> tirar(c, q)));
        }
        if (dos.size() >= 2 && dos.stream().allMatch(j -> pasado.get(Hermano.de(j)))) {
            c.abrir(puerta);
            return true;
        }
        if (fuerza > 0) fuerza--;
        if (fuerza >= ABRE) c.abrir(puerta);
        else if (fuerza == 0 && c.abierta(puerta) && dos.stream().noneMatch(j -> Math.abs(lado(j.position())) < 2.2 && j.position().distanceTo(medio) < 9)) {
            c.cerrar(puerta);
            Reglas.sonar(c, medio, SoundEvents.ANVIL_LAND, 1, 0.5F);
        } else if (fuerza > 0 && fuerza < 24 && fuerza % 6 == 0 && c.abierta(puerta)) {
            // avisa de que se viene abajo
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, c.obra().puertas.get(puerta).bloque(false)), medio.x, medio.y + 4, medio.z, 10, 1.5, 0.2, 0.6, 0.1);
            Reglas.sonar(c, medio, SoundEvents.BONE_BLOCK_HIT, 1.4F, 0.5F);
        }
        return false;
    }

    private void tirar(Circulo c, ServerPlayer j) {
        fuerza = Math.min(TOPE, fuerza + TIRON);
        Reglas.sonar(c, j.position(), SoundEvents.BONE_BLOCK_PLACE, 1.2F, 0.5F + 0.5F * fuerza / TOPE);
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return c.abierta(puerta) || pasado.getOrDefault(h, false) ? alli : aqui; }

    @Override public void acabar(Circulo c) { for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.dar(h, null); }
}
