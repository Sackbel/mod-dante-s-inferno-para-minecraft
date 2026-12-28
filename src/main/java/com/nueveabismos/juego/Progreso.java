package com.nueveabismos.juego;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Punto de control alcanzado; es lo único que se guarda del nivel, que se reconstruye al abrir la partida. */
public final class Progreso extends SavedData {
    private int nivel, zona;

    public int nivel() { return nivel; }
    public int zona() { return zona; }

    void avanzar(int zona) {
        this.zona = zona;
        setDirty();
    }

    void cambiarNivel(int nivel) {
        this.nivel = nivel;
        avanzar(0);
    }

    static Progreso de(ServerLevel nivel) {
        return nivel.getDataStorage().computeIfAbsent(new Factory<>(Progreso::new, Progreso::leer), "nueveabismos_progreso");
    }

    private static Progreso leer(CompoundTag datos, HolderLookup.Provider registros) {
        Progreso p = new Progreso();
        p.nivel = Math.clamp(datos.getInt("nivel"), 0, 1);
        p.zona = Math.clamp(datos.getInt("zona"), 0, Nivel.SUPERADO);
        return p;
    }

    @Override
    public CompoundTag save(CompoundTag datos, HolderLookup.Provider registros) {
        datos.putInt("nivel", nivel);
        datos.putInt("zona", zona);
        return datos;
    }
}
