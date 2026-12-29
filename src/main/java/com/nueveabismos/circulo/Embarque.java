package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java zarpar sala sala x z»: con los dos en la primera, la pantalla se va a negro y siguen en la segunda, cada uno en el mismo sitio y mirando igual.
 * Las dos han de tener las mismas medidas. {@code x z}: adónde se vuelve al caer.
 */
public final class Embarque implements Ganchos.Accion {
    public static final int NEGRO = 60, CAMBIA = 26;
    private Sala desde;
    private String hasta;
    private Vec3 punto;
    private int t;

    @Override
    public void empezar(Circulo c, List<String> d) {
        desde = c.sala(d.get(0));
        hasta = d.get(1);
        punto = c.en(hasta, Double.parseDouble(d.get(2)), 0, Double.parseDouble(d.get(3)));
        c.levantarCerca(hasta);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        Vec3 centro = c.en(desde.id, 0, 0, 0);
        if (t == 0 && (todos.size() < 2 || !todos.stream().allMatch(j -> dentro(j, centro)))) return false;
        if (t++ == 0) {
            Efecto.en(c.mundo(), Efecto.Clase.NEGRO, centro, 0, 1, NEGRO);
            if (c.deViaje()) Reglas.sonar(c, centro, SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
            if (c.deViaje()) Reglas.sonar(c, centro, SoundEvents.BOAT_PADDLE_WATER, 1.6F, 0.5F);
        }
        if (t < CAMBIA) return false;
        Vec3 va = c.en(hasta, 0, 0, 0).subtract(centro);
        for (ServerPlayer j : todos) {
            // quien se haya salido entre tanto llega al punto
            Vec3 p = dentro(j, centro) ? j.position().add(va) : punto;
            j.teleportTo(c.mundo(), p.x, p.y, p.z, j.getYRot(), j.getXRot());
            j.fallDistance = 0;
        }
        c.puntoEn(punto, 0);
        return true;
    }

    private boolean dentro(ServerPlayer j, Vec3 centro) {
        Vec3 p = j.position().subtract(centro);
        return Math.abs(p.y) < 3 && Math.abs(p.x) < desde.ancho && Math.abs(p.z) < desde.largo;
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return t == 0 ? c.en(desde.id, h == Hermano.SEPULTURERO ? 1.5 : -1.5, 0, -4) : null; }
    @Override public boolean lleva() { return true; }
}
