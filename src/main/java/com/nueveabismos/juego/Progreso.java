package com.nueveabismos.juego;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Punto de control alcanzado y reglas de la partida; el nivel no se guarda, se reconstruye al abrirla. */
public final class Progreso extends SavedData {
    static final String ARCHIVO = "nueveabismos_progreso";

    private int nivel, zona;
    private Dificultad dificultad = Dificultad.DESCENSO;
    /** Los dos hermanos ya han jugado juntos: desde entonces nadie sigue solo. */
    private boolean juntos;

    public int nivel() { return nivel; }
    public int zona() { return zona; }
    public Dificultad dificultad() { return dificultad; }
    public boolean juntos() { return juntos; }

    void avanzar(int zona) {
        this.zona = zona;
        setDirty();
    }

    void cambiarNivel(int nivel) {
        this.nivel = nivel;
        avanzar(0);
    }

    public void dificultad(Dificultad d) {
        dificultad = d;
        setDirty();
    }

    void juntar() {
        juntos = true;
        setDirty();
    }

    static Progreso de(ServerLevel nivel) {
        return nivel.getDataStorage().computeIfAbsent(new Factory<>(Progreso::new, (datos, registros) -> leer(datos)), ARCHIVO);
    }

    /** Las partidas anteriores a la 0.8.0 no guardaban dificultad ni si ya estaban los dos. */
    public static Progreso leer(CompoundTag datos) {
        Progreso p = new Progreso();
        p.nivel = Math.clamp(datos.getInt("nivel"), 0, 1);
        p.zona = Math.clamp(datos.getInt("zona"), 0, Nivel.SUPERADO);
        if (datos.contains("dificultad")) p.dificultad = Dificultad.de(datos.getInt("dificultad"));
        p.juntos = datos.getBoolean("juntos") || p.nivel > 0 || p.zona > Nivel.ABISMO;
        return p;
    }

    @Override
    public CompoundTag save(CompoundTag datos, HolderLookup.Provider registros) {
        datos.putInt("nivel", nivel);
        datos.putInt("zona", zona);
        datos.putInt("dificultad", dificultad.ordinal());
        datos.putBoolean("juntos", juntos);
        return datos;
    }
}
