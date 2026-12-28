package com.nueveabismos.escena;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Lo que ve y lee una pantalla durante un paso. Cada hermano puede tener la suya. */
public record Vista(Optional<Plano> plano, List<Linea> lineas, Optional<ResourceLocation> imagen, Optional<Component> titulo) {
    /** Sin plano, la cámara se queda como estaba. */
    public static final Vista VACIA = new Vista(Optional.empty(), List.of(), Optional.empty(), Optional.empty());

    /** Subtítulo: desde qué tick, cuántos dura, quién habla (vacío si nadie) y qué dice. */
    public record Linea(int desde, int ticks, Component quien, Component texto) {}

    /**
     * Movimiento de cámara, de un punto a otro a lo largo del paso. Con una entidad, las posiciones son relativas a ella y la siguen.
     * {@code campo}: 1 es el normal; menos, más cerca.
     */
    public record Plano(Vec3 ojo, Vec3 mira, Vec3 ojoFin, Vec3 miraFin, int entidad, float campo) {
        public static Plano fijo(Vec3 ojo, Vec3 mira) { return new Plano(ojo, mira, ojo, mira, -1, 1); }
        public static Plano entre(Vec3 ojo, Vec3 mira, Vec3 ojoFin, Vec3 miraFin) { return new Plano(ojo, mira, ojoFin, miraFin, -1, 1); }
        public Plano con(int entidad) { return new Plano(ojo, mira, ojoFin, miraFin, entidad, campo); }
        public Plano campo(float c) { return new Plano(ojo, mira, ojoFin, miraFin, entidad, c); }
    }

    public static Vista de(Plano p) { return new Vista(Optional.of(p), List.of(), Optional.empty(), Optional.empty()); }

    public Vista dice(int desde, int ticks, Component quien, Component texto) {
        List<Linea> todas = new ArrayList<>(lineas);
        todas.add(new Linea(desde, ticks, quien, texto));
        return new Vista(plano, List.copyOf(todas), imagen, titulo);
    }

    public Vista imagen(ResourceLocation i) { return new Vista(plano, lineas, Optional.of(i), titulo); }

    /** Letrero grande en el centro, que aparece poco a poco. */
    public Vista titulo(Component t) { return new Vista(plano, lineas, imagen, Optional.of(t)); }
}
