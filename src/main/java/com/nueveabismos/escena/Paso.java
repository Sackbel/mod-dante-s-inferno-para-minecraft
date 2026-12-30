package com.nueveabismos.escena;

import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.network.chat.Component;

/** Una parte de una escena: solo mirar, pulsar botones o decidir. */
public final class Paso {
    public enum Boton { ACCION, GOLPE, GUARDIA, SALTO; static final Boton[] TODOS = values(); }
    public enum Gesto { PULSAR, MANTENER, MACHACAR; static final Gesto[] TODOS = values(); }

    /** Lo que le toca hacer a un hermano. {@code cantidad}: veces al machacar o ticks al mantener, en la dificultad normal. */
    public record Mando(Boton boton, Gesto gesto, int cantidad) {
        public static Mando pulsar(Boton b) { return new Mando(b, Gesto.PULSAR, 1); }
        public static Mando mantener(Boton b, int ticks) { return new Mando(b, Gesto.MANTENER, ticks); }
        public static Mando machacar(Boton b, int veces) { return new Mando(b, Gesto.MACHACAR, veces); }
    }

    public enum Modo {
        /** Los dos eligen y ven lo que elige el otro. */
        ACUERDO,
        /** Decide uno solo; el otro oye la pregunta. */
        TURNO,
        /** Se elige sin ver la elección ajena y se revela a la vez. */
        SECRETO,
        /** Cada uno responde a lo suyo y el otro no se entera. */
        CONTAR,
        /** Cada uno responde a lo suyo sin que se le diga que hay otro respondiendo. Solo une o separa lo que diga {@link #pesa}. */
        A_CIEGAS;
        static final Modo[] TODOS = values();
    }

    /** {@code clave}: lo que se guarda en la partida. */
    public record Opcion(String clave, Component texto) {}
    public record Duda(Component pregunta, List<Opcion> opciones) {}
    public static final String DESACUERDO = "desacuerdo", CONTAR = "contar", CALLAR = "callar", MENTIR = "mentir", CONFESAR = "confesar";

    /** {@code porDefecto}: lo que queda si se acaba el tiempo. */
    record Pregunta(String id, Modo modo, Map<Hermano, Duda> dudas, String porDefecto) {}

    /** Ventana normal para responder a un botón, y la de una decisión. */
    public static final int VENTANA = 40, VENTANA_LARGA = 100, DECIDIR = 400;

    /** Lo que dura; en los botones y las decisiones, el tiempo para responder. */
    final int ticks;
    final Map<Hermano, Mando> mandos = new EnumMap<>(Hermano.class);
    final Map<Hermano, Vista> vistas = new EnumMap<>(Hermano.class);
    Pregunta pregunta;
    ToIntFunction<Memoria> pesa;
    boolean juntos, libre, cruzado, distintos;
    int aparece, desvanece;
    Predicate<Memoria> cuando = m -> true;
    Consumer<Marcha> alEmpezar = m -> {};
    BiConsumer<Marcha, Hermano> alIntentarSolo;
    String carrera;
    /** Lo que pasa en mitad del paso, y en qué tick. */
    final Map<Integer, Consumer<Marcha>> momentos = new TreeMap<>();

    private Paso(int ticks) { this.ticks = ticks; }

    // --- Tipos -----------------------------------------------------------------------------

    /** Escena sin control. */
    public static Paso toma(int ticks) { return new Paso(ticks); }

    /** El mismo botón para los dos, y casi en el mismo instante. */
    public static Paso aLaVez(Mando m) {
        Paso p = cadaUno(m, m);
        p.juntos = true;
        return p;
    }

    public static Paso individual(Hermano h, Mando m) {
        Paso p = new Paso(ventana(m));
        p.mandos.put(h, m);
        return p;
    }

    /** Los dos a la vez, cada uno con su botón. */
    public static Paso cadaUno(Mando sepulturero, Mando campanero) {
        Paso p = new Paso(Math.max(ventana(sepulturero), ventana(campanero)));
        p.mandos.put(Hermano.SEPULTURERO, sepulturero);
        p.mandos.put(Hermano.CAMPANERO, campanero);
        return p;
    }

    /** Con más tiempo del normal: para lo que haya que decirse en voz alta. */
    public static Paso cadaUno(int ticks, Mando sepulturero, Mando campanero) {
        Paso p = new Paso(ticks);
        p.mandos.put(Hermano.SEPULTURERO, sepulturero);
        p.mandos.put(Hermano.CAMPANERO, campanero);
        return p;
    }

    private static int ventana(Mando m) { return m.gesto == Gesto.MACHACAR ? VENTANA_LARGA : VENTANA; }

    public static Paso acuerdo(String id, Component pregunta, Opcion... opciones) {
        return decision(id, Modo.ACUERDO, new Duda(pregunta, List.of(opciones)), DESACUERDO);
    }

    public static Paso secreto(String id, String porDefecto, Component pregunta, Opcion... opciones) {
        return decision(id, Modo.SECRETO, new Duda(pregunta, List.of(opciones)), porDefecto);
    }

    /** Con las mismas claves, pero escritas para cada hermano. */
    public static Paso secreto(String id, String porDefecto, Map<Hermano, Duda> dudas) {
        Paso p = new Paso(DECIDIR);
        p.pregunta = new Pregunta(id, Modo.SECRETO, new EnumMap<>(dudas), porDefecto);
        return p;
    }

    public static Paso turno(String id, Hermano quien, String porDefecto, Component pregunta, Opcion... opciones) {
        Duda d = new Duda(pregunta, List.of(opciones));
        Paso p = decision(id, Modo.TURNO, d, porDefecto);
        // el otro oye la pregunta, pero no puede votar
        p.pregunta.dudas.put(quien == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO, new Duda(pregunta, List.of()));
        return p;
    }

    /** Quien no tiene nada que contar no aparece en {@code dudas}. */
    public static Paso contar(String id, Map<Hermano, Duda> dudas) {
        Paso p = new Paso(DECIDIR);
        p.pregunta = new Pregunta(id, Modo.CONTAR, new EnumMap<>(dudas), CALLAR);
        return p;
    }

    /** Como {@link #contar}, con las claves y lo que queda por defecto a elegir. */
    public static Paso aCiegas(String id, String porDefecto, Map<Hermano, Duda> dudas) {
        Paso p = new Paso(DECIDIR);
        p.pregunta = new Pregunta(id, Modo.A_CIEGAS, new EnumMap<>(dudas), porDefecto);
        return p;
    }

    private static Paso decision(String id, Modo m, Duda d, String porDefecto) {
        Paso p = new Paso(DECIDIR);
        p.pregunta = new Pregunta(id, m, new EnumMap<>(Map.of(Hermano.SEPULTURERO, d, Hermano.CAMPANERO, d)), porDefecto);
        return p;
    }

    // --- Detalles --------------------------------------------------------------------------

    public Paso con(Vista ambos) { return con(ambos, ambos); }

    public Paso con(Vista sepulturero, Vista campanero) {
        vistas.put(Hermano.SEPULTURERO, sepulturero);
        vistas.put(Hermano.CAMPANERO, campanero);
        return this;
    }

    /** Sale del negro y vuelve a él. */
    public Paso negro(int aparece, int desvanece) {
        this.aparece = aparece;
        this.desvanece = desvanece;
        return this;
    }

    /** Sin límite de tiempo ni fallo posible. */
    public Paso libre() {
        libre = true;
        return this;
    }

    /** Cada pantalla enseña el botón del otro. Aquí equivocarse también es fallar. */
    public Paso cruzado() {
        cruzado = true;
        return this;
    }

    /** En una decisión secreta, lo que une es no elegir lo mismo. */
    public Paso distintos() {
        distintos = true;
        return this;
    }

    /** En una decisión secreta o a ciegas, lo que une o separa según lo elegido, en vez de lo de siempre. */
    public Paso pesa(ToIntFunction<Memoria> p) {
        pesa = p;
        return this;
    }

    /** Solo si se cumple, según lo decidido hasta ese momento. */
    public Paso cuando(Predicate<Memoria> p) {
        cuando = p;
        return this;
    }

    /** Lo que hace el servidor al llegar aquí: mover a alguien, un golpe fingido, un sonido... */
    public Paso alEmpezar(Consumer<Marcha> c) {
        alEmpezar = c;
        return this;
    }

    /** Algo que pasa a los {@code tick} ticks de empezar este paso. */
    public Paso al(int tick, Consumer<Marcha> c) {
        momentos.merge(tick, c, Consumer::andThen);
        return this;
    }

    /** Con dos que deben mantener a la vez: lo que pasa cada vez que uno lo intenta sin el otro. */
    public Paso siUnoSolo(BiConsumer<Marcha, Hermano> c) {
        alIntentarSolo = c;
        return this;
    }

    /** Gana quien pulse antes, y queda anotado en la partida con esa clave. */
    public Paso carrera(String clave) {
        carrera = clave;
        return this;
    }

    boolean esToma() { return mandos.isEmpty() && pregunta == null; }
}
