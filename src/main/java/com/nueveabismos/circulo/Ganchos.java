package com.nueveabismos.circulo;

import com.nueveabismos.escena.Escena;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Lo que un círculo tiene de único y no cabe en sus archivos: escenas, mecánicas, jefes y adornos. Se escribe en Java y los archivos lo llaman
 * por su nombre. Cada círculo apunta lo suyo en {@link Circulos}.
 */
public final class Ganchos {
    /** Una mecánica propia. Se crea de nuevo cada vez que se llega a ella. */
    public interface Accion {
        /** {@code datos}: lo que sigue a su nombre en el archivo. */
        default void empezar(Circulo c, List<String> datos) {}
        /** Cada tick. Devuelve si ha terminado; en una pelea, nadie lo mira: acaba con el último enemigo. */
        boolean tick(Circulo c, List<ServerPlayer> todos);
        /** Adónde ha de ir ese hermano para que acabe, o null si basta con esperar. Lo usan las pruebas. */
        default Vec3 meta(Circulo c, Hermano h) { return null; }
        /** Alguien golpea una campana mientras dura. */
        default void campana(Circulo c, net.minecraft.core.BlockPos p) {}
        /** La Segadora tira de una palanca mientras dura. */
        default void palanca(Circulo c, net.minecraft.core.BlockPos p) {}
        /** Una flecha de ceniza se clava en algo mientras dura. */
        default void flecha(Circulo c, net.minecraft.core.BlockPos p) {}
        /** El Badajo golpea fuerte algo agrietado mientras dura. */
        default void mazazo(Circulo c, net.minecraft.core.BlockPos p) {}
        /** La palanca de la que hay que tirar ahora, o null. Lo usan las pruebas. */
        default net.minecraft.core.BlockPos pide(Circulo c) { return null; }
        /** Ticks que quedan para tirar de ella, si corre prisa. Lo usan las pruebas. */
        default int queda() { return 0; }
        /** La campana que hay que tocar ahora, o null. Lo usan las pruebas. */
        default net.minecraft.core.BlockPos toca(Circulo c) { return null; }
        /** Lo que hay que encender ahora con una flecha, o null. Lo usan las pruebas. */
        default net.minecraft.core.BlockPos prende(Circulo c) { return null; }
        /** Lo que hay que golpear ahora con el Badajo, o null. Lo usan las pruebas. */
        default net.minecraft.core.BlockPos golpea(Circulo c) { return null; }
        /** Hace por él lo que se le pide con el cuerpo, si no es ir a un sitio ni pulsar algo. Lo usan las pruebas. */
        default void imitar(Circulo c, ServerPlayer j) {}
        /** El arma que ha de llevar en la mano para que acabe, o null si da igual. Lo usan las pruebas. */
        default com.nueveabismos.combate.Arma empuna(Hermano h) { return null; }
        /** Los enemigos que lleva por su cuenta, fuera de una pelea. Lo usan las pruebas. */
        default List<com.nueveabismos.entidad.EnemigoAbismo> suyos() { return List.of(); }
        /** Lo que ha de leer ahora ese hermano, o null si basta con la pista del archivo. */
        default String aviso(Circulo c, Hermano h) { return null; }
        /** Si se los lleva a otra parte, dónde los deja; se dice en el archivo con «sala x z» al final. */
        default boolean lleva() { return false; }
        /** Ella misma o, si son varias juntas, la que sea de esa clase. Lo usan las pruebas. */
        default <A extends Accion> A busca(Class<A> cual) { return cual.isInstance(this) ? cual.cast(this) : null; }
        /** Lleva dentro algo que hay que ver u oír: el botón de saltar se para en ella en vez de pasarla de largo. */
        default boolean historia() { return false; }
        /** Se hace de golpe y deja algo hecho: aunque se salte, se cumple. */
        default boolean alInstante() { return false; }
        /** Al terminar o si se reinicia la zona: que no quede nada suelto. */
        default void acabar(Circulo c) {}
    }

    public interface Adorno { void poner(Obra o, Sala s); }

    private static final Map<String, Function<Circulo, Escena>> ESCENAS = new TreeMap<>();
    private static final Map<String, Supplier<Accion>> ACCIONES = new TreeMap<>();
    private static final Map<String, Adorno> ADORNOS = new TreeMap<>();

    private Ganchos() {}

    public static void escena(String nombre, Function<Circulo, Escena> e) { nuevo(ESCENAS.put(nombre, e), nombre); }
    public static void accion(String nombre, Supplier<Accion> a) { nuevo(ACCIONES.put(nombre, a), nombre); }
    public static void adorno(String nombre, Adorno a) { nuevo(ADORNOS.put(nombre, a), nombre); }
    /** Dos círculos con un nombre igual se pisarían sin que se notara. */
    private static void nuevo(Object antes, String nombre) { if (antes != null) throw new IllegalStateException("ya hay otro «" + nombre + "»"); }

    static Function<Circulo, Escena> escena(Nodo n, String nombre) { return Obra.buscar(ESCENAS, n, nombre, "la escena"); }
    static Supplier<Accion> accion(Nodo n, String nombre) { return Obra.buscar(ACCIONES, n, nombre, "la acción de Java"); }
    static Adorno adorno(Nodo n, String nombre) { return Obra.buscar(ADORNOS, n, nombre, "el adorno"); }
}
