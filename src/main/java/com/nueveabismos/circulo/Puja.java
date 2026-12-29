package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * «java puja cada», en una pelea: sale un lote y se lo lleva quien junte más gente encima. Los dos hermanos juntos ganan a cualquiera, y los enemigos se
 * quedan un rato sin saber qué hacer; si lo ganan ellos, los Acuñados se enriquecen y los demás se curan.
 */
public final class Puja implements Ganchos.Accion {
    public static final int PRIMERA = 130, DURA = 220, HACE_FALTA = 80;
    static final float RADIO = 2.6F;
    private static final int POSTORES = 2, ATONTADOS = 90;

    private int cada, reloj, queda, nuestro, suyo;
    private Vec3 sitio;
    private Display.BlockDisplay lote;

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    public Vec3 sitio() { return sitio; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        int t = ++reloj - PRIMERA;
        if (sitio == null) {
            if (t < 0 || t % cada != 0 || !Reglas.enPie(todos) || c.enemigos().isEmpty()) return false;
            sacar(c, todos);
        }
        queda--;
        int hermanos = 0, otros = 0;
        for (ServerPlayer j : todos) if (!Caidos.caido(j) && encima(j.position())) hermanos++;
        for (EnemigoAbismo e : c.enemigos()) if (e.isAlive() && !e.surgiendo() && !e.sePuedeRematar() && encima(e.position())) otros++;
        // empatados no avanza nadie; con los dos encima, siempre se gana algo
        if (hermanos > otros || hermanos == 2) nuestro += hermanos;
        else if (otros > hermanos) suyo++;
        if (queda % 10 == 0) postores(c);
        if (queda % 4 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, sitio, Math.min(1, nuestro / (float) HACE_FALTA), RADIO, 12);
        if (queda % 12 == 0 && hermanos + otros > 0) Reglas.sonar(c, sitio, hermanos >= otros ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_BASS.value(), 1.4F, 0.6F + (hermanos >= otros ? nuestro : suyo) * 1.0F / HACE_FALTA);
        if (queda % 20 == 0) for (ServerPlayer j : todos) Reglas.decir(j, otros > hermanos ? "regla.puja.pierden" : "regla.puja");
        if (lote != null) lote.moveTo(sitio.x, sitio.y, sitio.z, lote.getYRot() + 4, 0);
        if (nuestro >= HACE_FALTA) ganar(c, todos);
        else if (suyo >= HACE_FALTA) perder(c, todos);
        else if (queda <= 0) quitar(c);
        return false;
    }

    private boolean encima(Vec3 p) { return p.subtract(sitio).horizontalDistance() <= RADIO && Math.abs(p.y - sitio.y) < 2; }

    private void sacar(Circulo c, List<ServerPlayer> todos) {
        sitio = ReglasPalacio.Baile.elegir(c, todos.get(0).position().lerp(todos.get(1).position(), 0.5));
        queda = DURA;
        nuestro = suyo = 0;
        lote = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(Registros.MONEDAS.get().de(Direction.NORTH, 3)));
        t.putInt("teleport_duration", 2);
        forma.put("translation", Feretro.lista(-0.6F, 0, -0.6F));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(1.2F, 1.2F, 1.2F));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        lote.load(lote.saveWithoutId(new CompoundTag()).merge(t));
        lote.moveTo(sitio.x, sitio.y, sitio.z, 0, 0);
        c.mundo().addFreshEntity(lote);
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, sitio.add(0, 1, 0), 20);
        for (int i = 0; i < 2; i++) Reglas.sonar(c, sitio, SoundEvents.WOOD_BREAK, 2, 0.6F + i * 0.2F);
        Reglas.sonar(c, sitio, SoundEvents.BELL_BLOCK, 1.6F, 1.5F);
        postores(c);
    }

    /** Los que estén más cerca van a por él. */
    private void postores(Circulo c) {
        List<Acunado> l = c.enemigos().stream().filter(e -> e instanceof Acunado && e.isAlive() && !e.surgiendo()).map(e -> (Acunado) e)
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(sitio))).toList();
        for (int i = 0; i < l.size(); i++) l.get(i).pujar(i < POSTORES ? sitio : null);
    }

    private void ganar(Circulo c, List<ServerPlayer> todos) {
        c.enemigos().forEach(e -> e.embelesar(ATONTADOS));
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, sitio.add(0, 0.8, 0), 40);
        Reglas.sonar(c, sitio, SoundEvents.PLAYER_LEVELUP, 1, 1.4F);
        Reglas.sonar(c, sitio, SoundEvents.CHAIN_FALL, 2, 1.6F);
        for (ServerPlayer j : todos) Reglas.decir(j, "regla.puja.bien");
        quitar(c);
    }

    private void perder(Circulo c, List<ServerPlayer> todos) {
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
            if (!e.isAlive() || e.surgiendo()) continue;
            if (e instanceof Acunado a) a.enriquecer(1);
            else e.heal(e.getMaxHealth() * 0.15F);
        }
        Reglas.sonar(c, sitio, SoundEvents.ANVIL_LAND, 1, 0.6F);
        for (ServerPlayer j : todos) Reglas.decir(j, "regla.puja.mal");
        quitar(c);
    }

    private void quitar(Circulo c) {
        sitio = null;
        if (lote != null) lote.discard();
        lote = null;
        c.enemigos().forEach(e -> { if (e instanceof Acunado a) a.pujar(null); });
    }

    @Override public void acabar(Circulo c) { quitar(c); }
}
