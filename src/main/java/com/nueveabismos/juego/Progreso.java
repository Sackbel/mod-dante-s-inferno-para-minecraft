package com.nueveabismos.juego;

import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.escena.Memoria;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Punto de control alcanzado y reglas de la partida; el nivel no se guarda, se reconstruye al abrirla. */
public final class Progreso extends SavedData implements Memoria {
    static final String ARCHIVO = "nueveabismos_progreso";

    private int nivel, zona;
    /** Nivel al que iban al acabar lo que había hecho; 0 si ninguno. Con la versión que lo traiga se sigue por él. */
    private int pendiente;
    private Dificultad dificultad = Dificultad.DESCENSO;
    /** Los dos hermanos ya han jugado juntos: desde entonces nadie sigue solo. */
    private boolean juntos;
    /** Antes del primer nivel, que en las partidas viejas ya era el 0. */
    public static final int PROLOGO = -1;
    private static final int VINCULO = 50;
    private final Map<String, String> decisiones = new TreeMap<>();
    /** Escenas ya vistas enteras. */
    private final Set<String> vistas = new TreeSet<>();
    /** De 0 a 100, de los dos. Nunca se enseña. */
    private int vinculo = VINCULO;

    public int nivel() { return nivel; }
    public int zona() { return zona; }
    public Dificultad dificultad() { return dificultad; }
    public boolean juntos() { return juntos; }

    @Override public String decision(String id) { return decisiones.get(id); }
    public boolean vista(String escena) { return vistas.contains(escena); }
    @Override public int vinculo() { return vinculo; }

    /** Guarda de una vez lo decidido en una escena. {@code vista}: su nombre si se ha visto entera, o null. */
    public void anotar(Map<String, String> nuevas, int cambioVinculo, String vista) {
        nuevas.forEach(decisiones::putIfAbsent);
        vinculo = Math.clamp(vinculo + cambioVinculo, 0, 100);
        if (vista != null) vistas.add(vista);
        setDirty();
        Partida.guardar(false);
    }

    /** Una conversación del camino, que tampoco se repite al volver a abrir la partida. Se guarda con el siguiente punto de control. */
    public void oir(String charla) {
        vistas.add(charla);
        setDirty();
    }

    void avanzar(int zona) {
        this.zona = zona;
        setDirty();
    }

    void cambiarNivel(int nivel) {
        if (nivel == PROLOGO) pendiente = 0;
        // todavía no está hecho: se vuelve a la Selva, pero se recuerda hasta dónde habían llegado
        if (nivel > Circulos.BASE && !Circulos.existe(nivel)) {
            pendiente = nivel;
            nivel = 0;
        }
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
        int n = datos.getInt("nivel");
        p.nivel = Circulos.existe(n) ? n : Math.clamp(n, PROLOGO, 1);
        p.zona = Math.clamp(datos.getInt("zona"), 0, p.nivel > 1 ? 99 : p.nivel == PROLOGO ? Prologo.FOSA : Nivel.SUPERADO);
        if (datos.contains("dificultad")) p.dificultad = Dificultad.de(datos.getInt("dificultad"));
        p.juntos = datos.getBoolean("juntos") || p.nivel > 0 || p.nivel == 0 && p.zona > Nivel.ABISMO;
        p.pendiente = datos.getInt("pendiente");
        if (Circulos.existe(p.pendiente)) {
            p.nivel = p.pendiente;
            p.zona = p.pendiente = 0;
            p.setDirty();
        }
        CompoundTag d = datos.getCompound("decisiones");
        for (String id : d.getAllKeys()) p.decisiones.put(id, d.getString(id));
        for (Tag t : datos.getList("escenas", Tag.TAG_STRING)) p.vistas.add(t.getAsString());
        if (datos.contains("vinculo")) p.vinculo = Math.clamp(datos.getInt("vinculo"), 0, 100);
        return p;
    }

    @Override
    public CompoundTag save(CompoundTag datos, HolderLookup.Provider registros) {
        datos.putInt("nivel", nivel);
        datos.putInt("zona", zona);
        datos.putInt("pendiente", pendiente);
        datos.putInt("dificultad", dificultad.ordinal());
        datos.putBoolean("juntos", juntos);
        CompoundTag d = new CompoundTag();
        decisiones.forEach(d::putString);
        datos.put("decisiones", d);
        ListTag e = new ListTag();
        vistas.forEach(v -> e.add(StringTag.valueOf(v)));
        datos.put("escenas", e);
        datos.putInt("vinculo", vinculo);
        return datos;
    }
}
