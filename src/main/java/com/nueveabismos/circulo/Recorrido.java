package com.nueveabismos.circulo;

import com.nueveabismos.juego.Hermano;
import com.nueveabismos.escena.Cita;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Anda un círculo entero sin mundo ni jugadores, cumpliendo sus órdenes: a todo se llega, también tras caerse o volver a entrar, y desde ningún
 * sitio al que se pueda llegar se queda nadie atrapado. Es prudente: no cuenta con los saltos.
 */
public final class Recorrido {
    /** Alto de un hermano, lo que sube sin saltar y desde dónde tira el arco. */
    private static final double TALLA = 1.8, ESCALON = 1.001;
    private static final int TIRO = 26;

    /** El suelo más bajo de cada columna. */
    static final class Suelos {
        private final Long2IntOpenHashMap bajos = new Long2IntOpenHashMap();

        Suelos(Lienzo l) {
            bajos.defaultReturnValue(Integer.MAX_VALUE);
            l.todos((p, s) -> {
                if (s.isAir() || Lienzo.alto(s) == 0) return;
                long c = BlockPos.asLong(BlockPos.getX(p), 0, BlockPos.getZ(p));
                bajos.put(c, Math.min(bajos.get(c), BlockPos.getY(p)));
            });
        }

        int bajo(int x, int z) { return bajos.get(BlockPos.asLong(x, 0, z)); }
    }

    private final Obra obra;
    private final Lienzo lienzo;
    private final Suelos suelos;
    private final Map<BlockState, Double> altos = new java.util.IdentityHashMap<>();
    /** Dónde está cada uno: el último sitio al que ha llegado y aquel al que vuelve si se cae. */
    private final Map<Hermano, Long> aqui = new EnumMap<>(Hermano.class), vuelta = new EnumMap<>(Hermano.class);
    private int ordenes;

    private Recorrido(Obra obra) {
        this.obra = obra;
        lienzo = obra.lienzo;
        for (Puerta p : obra.puertas.values()) obra.poner(p, true);
        suelos = new Suelos(lienzo);
    }

    /** Lanza un {@link Nodo.Fallo} si algo no se puede hacer. Devuelve cuántas órdenes ha cumplido. */
    public static int comprobar(Obra obra) {
        Recorrido r = new Recorrido(obra);
        for (int i = 0; i < obra.zonas.size(); i++) r.zona(i);
        return r.ordenes;
    }

    // --- Puertas al empezar cada zona -----------------------------------------------------------

    static List<Set<String>> estados(Obra obra) {
        Set<String> abre = new TreeSet<>();
        for (Puerta p : obra.puertas.values()) if (p.deEntrada) abre.add(p.id);
        List<Set<String>> r = new ArrayList<>();
        for (Zona z : obra.zonas) {
            r.add(new HashSet<>(abre));
            aplicar(z.ordenes, abre);
        }
        return r;
    }

    private static void aplicar(List<Orden> l, Set<String> abre) {
        for (Orden o : l) {
            switch (o.tipo()) {
                case ABRIR -> abre.addAll(o.claves());
                case CERRAR -> o.claves().forEach(abre::remove);
                case PRENDER, TIRAR, DERRIBAR -> abre.add(o.nombre());
                default -> { }
            }
            aplicar(o.sepulturero(), abre);
            aplicar(o.campanero(), abre);
        }
    }

    // --- Recorrido -------------------------------------------------------------------------

    private void zona(int i) {
        Zona z = obra.zonas.get(i);
        long punto = bajo(z.punto);
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) {
            // se llega andando desde la anterior
            if (i > 0) ir(z.nodo, h, aqui.get(h), LongOpenHashSet.of(punto), "el punto de control de «" + z.id + "»", true);
        }
        Set<String> abre = estados(obra).get(i);
        for (Puerta p : obra.puertas.values()) obra.poner(p, abre.contains(p.id));
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) {
            aqui.put(h, punto);
            vuelta.put(h, punto);
        }
        if (!pisable(punto)) throw z.nodo.fallo("en el punto de control no se cabe de pie");
        for (Orden o : z.ordenes) hacer(o, List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO));
    }

    /** Devuelve si ha podido. Con uno solo puede que haya que esperar a lo que haga el otro. */
    private boolean puede(Orden o, Hermano h) {
        try {
            for (Meta m : metas(o, List.of(h))) {
                ir(o.nodo(), h, aqui.get(h), m.celdas, m.que, false);
                ir(o.nodo(), h, vuelta.get(h), m.celdas, m.que, false);
            }
            return true;
        } catch (Nodo.Fallo e) { return false; }
    }

    private record Meta(Hermano quien, LongOpenHashSet celdas, String que, BlockPos centro) {}

    private void hacer(Orden o, List<Hermano> quienes) {
        ordenes++;
        for (Meta m : metas(o, quienes)) {
            LongOpenHashSet alcance = ir(o.nodo(), m.quien, aqui.get(m.quien), m.celdas, m.que, true);
            // en plena pelea se vuelve junto al hermano, y nadie cruza un hueco peleando; en lo demás, andando desde el punto
            LongOpenHashSet l = o.tipo() == Orden.Tipo.PELEA ? alcance : ir(o.nodo(), m.quien, vuelta.get(m.quien), m.celdas, m.que + ", tras caerse y volver al punto", true);
            aqui.put(m.quien, cercana(l, m.centro));
        }
        switch (o.tipo()) {
            case ABRIR -> o.claves().forEach(c -> obra.poner(obra.puertas.get(c), true));
            case CERRAR -> o.claves().forEach(c -> obra.poner(obra.puertas.get(c), false));
            case DERRIBAR -> obra.poner(obra.puertas.get(o.nombre()), true);
            case PRENDER -> { if (obra.puertas.containsKey(o.nombre())) obra.poner(obra.puertas.get(o.nombre()), true); }
            case TOCAR -> { if (o.claves().get(1) != null) obra.poner(obra.puertas.get(o.claves().get(1)), true); }
            case PUNTO -> { for (Hermano h : quienes) vuelta.put(h, bajo(o.donde())); }
            case SEPARADOS -> separados(o);
            // «java tren ... sala x z»: los lleva y los deja allí
            case JAVA -> {
                if (!Ganchos.accion(o.nodo(), o.nombre()).get().lleva()) return;
                List<String> d = o.claves();
                Sala s = obra.salas.get(d.get(d.size() - 3));
                long p = BlockPos.asLong(s.x + Integer.parseInt(d.get(d.size() - 2)), s.y, s.z + Integer.parseInt(d.get(d.size() - 1)));
                if (!pisable(p)) throw o.nodo().fallo("no los puede dejar ahí");
                for (Hermano h : quienes) { aqui.put(h, p); vuelta.put(h, p); }
            }
            default -> { }
        }
    }

    /** Avanza el que puede; si ninguno puede, se han quedado esperándose el uno al otro. */
    private void separados(Orden o) {
        int a = 0, b = 0;
        while (a < o.sepulturero().size() || b < o.campanero().size()) {
            int antes = a + b;
            while (a < o.sepulturero().size() && puede(o.sepulturero().get(a), Hermano.SEPULTURERO)) hacer(o.sepulturero().get(a++), List.of(Hermano.SEPULTURERO));
            while (b < o.campanero().size() && puede(o.campanero().get(b), Hermano.CAMPANERO)) hacer(o.campanero().get(b++), List.of(Hermano.CAMPANERO));
            if (a + b > antes) continue;
            hacer(a < o.sepulturero().size() ? o.sepulturero().get(a) : o.campanero().get(b), List.of(a < o.sepulturero().size() ? Hermano.SEPULTURERO : Hermano.CAMPANERO));
            throw o.nodo().fallo("ninguno de los dos puede seguir");
        }
    }

    /** Dónde hay que estar para cumplirla. */
    private List<Meta> metas(Orden o, List<Hermano> quienes) {
        List<Meta> r = new ArrayList<>();
        switch (o.tipo()) {
            case LLEGAR, PELEA -> {
                BlockPos c = o.donde() != null ? o.donde() : new BlockPos(o.sala().x, o.sala().y + 1, o.sala().z);
                LongOpenHashSet l = o.donde() != null ? alrededor(c, o.n() - 0.7) : enSala(o.sala());
                for (Hermano h : quienes) r.add(new Meta(h, l, "«" + o.sala().id + "»", c));
            }
            case TAREA, CITA, SALIDA, PUNTO -> {
                // cada uno la ve desde donde está
                if (o.tipo() == Orden.Tipo.CITA && o.n() == Orden.APARTE) break;
                double radio = o.tipo() == Orden.Tipo.CITA ? Cita.RADIO - 0.7 : o.tipo() == Orden.Tipo.PUNTO ? 0.5 : Orden.RADIO_TAREA - 0.3;
                for (Hermano h : quienes) r.add(new Meta(h, alrededor(o.donde(), radio), "ese sitio de «" + o.sala().id + "»", o.donde()));
            }
            case PISAR -> {
                for (int i = 0; i < o.claves().size(); i++) for (Hermano h : quienes) losa(r, o.claves().get(i), h);
            }
            case TOCAR -> {
                BlockPos c = obra.campanas.get(o.nombre());
                Hermano h = quienes.contains(Hermano.CAMPANERO) ? Hermano.CAMPANERO : Hermano.SEPULTURERO;
                if (h == Hermano.SEPULTURERO) throw o.nodo().fallo("solo el campanero toca las campanas");
                r.add(new Meta(h, alrededor(c.below(), 2.2), "la campana «" + o.nombre() + "»", c));
                if (o.claves().get(0) != null) losa(r, o.claves().get(0), Hermano.SEPULTURERO);
            }
            case PRENDER -> {
                if (!quienes.contains(Hermano.CAMPANERO)) throw o.nodo().fallo("solo el campanero lleva arco");
                BlockPos c = obra.braseros.get(o.nombre());
                if (c == null) c = BlockPos.of(obra.puertas.get(o.nombre()).celdas.getLong(0));
                BlockPos b = c;
                LongOpenHashSet l = alrededor(b, TIRO, 24);
                l.removeIf(p -> !seVe(p, b));
                r.add(new Meta(Hermano.CAMPANERO, l, "un sitio desde el que tirar a «" + o.nombre() + "»", b));
            }
            case TIRAR -> {
                BlockPos b = obra.palancas.get(o.nombre());
                LongOpenHashSet l = alrededor(b, com.nueveabismos.combate.Combate.ALCANCE_PALANCA - 3, 6);
                l.removeIf(p -> !seVe(p, b));
                r.add(new Meta(Hermano.SEPULTURERO, l, "un sitio desde el que tirar de «" + o.nombre() + "»", b));
            }
            case DERRIBAR -> {
                Puerta p = obra.puertas.get(o.nombre());
                BlockPos b = p.columna != null ? p.columna.base : BlockPos.of(p.celdas.getLong(p.celdas.size() / 2)).atY(p.celdas.longStream().mapToInt(BlockPos::getY).min().getAsInt());
                if (quienes.contains(Hermano.CAMPANERO)) r.add(new Meta(Hermano.CAMPANERO, alrededor(b, 3), "«" + o.nombre() + "»", b));
                if (p.columna == null || p.columna.argolla == null) break;
                BlockPos a = p.columna.argolla;
                LongOpenHashSet l = alrededor(a, com.nueveabismos.combate.Combate.ALCANCE_PALANCA - 3, 8);
                l.removeIf(q -> !seVe(q, a));
                r.add(new Meta(Hermano.SEPULTURERO, l, "un sitio desde el que tirar de «" + o.nombre() + "»", a));
            }
            default -> { }
        }
        return r;
    }

    private void losa(List<Meta> r, String cual, Hermano h) {
        BlockPos p = obra.losas.get(cual);
        r.add(new Meta(h, LongOpenHashSet.of(bajo(p)), "la losa «" + cual + "»", p));
    }

    /** Sin nada macizo por medio, de los ojos al blanco. */
    private boolean seVe(long p, BlockPos b) {
        double x = BlockPos.getX(p) + 0.5, y = BlockPos.getY(p) + 2.6, z = BlockPos.getZ(p) + 0.5, dx = b.getX() + 0.5 - x, dy = b.getY() + 0.5 - y, dz = b.getZ() + 0.5 - z;
        int n = (int) Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) * 3);
        for (int i = 1; i < n; i++) {
            int cx = (int) Math.floor(x + dx * i / n), cy = (int) Math.floor(y + dy * i / n), cz = (int) Math.floor(z + dz * i / n);
            if (cx == b.getX() && cy == b.getY() && cz == b.getZ()) return true;
            if (alto(cx, cy, cz) > 0) return false;
        }
        return true;
    }

    // --- Andar -----------------------------------------------------------------------------

    private static long bajo(BlockPos pies) { return pies.below().asLong(); }

    private double alto(int x, int y, int z) {
        BlockState s = lienzo.en(x, y, z);
        return s.isAir() ? 0 : altos.computeIfAbsent(s, Lienzo::alto);
    }

    /** Una celda es el bloque que se pisa. */
    private boolean pisable(long p) { return cabe(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p)); }

    private boolean cabe(int x, int y, int z) {
        double a = alto(x, y, z);
        // un bloque más bajo que la mitad se pisa con lo que tenga debajo; una valla no se pisa
        return a > 0 && a <= 1 && libre(x, z, y + a, y + 1);
    }

    /** Nada que choque en esa columna, de los pies a la cabeza. */
    private boolean libre(int x, int z, double pies, int desde) {
        for (int y = desde; y < pies + TALLA; y++) if (alto(x, y, z) > 0) return false;
        // una valla del bloque de abajo asoma medio más
        return alto(x, desde - 1, z) <= 1;
    }

    private LongOpenHashSet alrededor(BlockPos c, double radio) { return alrededor(c, radio, 3); }

    private LongOpenHashSet alrededor(BlockPos c, double radio, int altura) {
        LongOpenHashSet l = new LongOpenHashSet();
        int r = (int) Math.ceil(radio);
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = -altura; y <= altura; y++)
            if (Math.hypot(x, z) <= radio && cabe(c.getX() + x, c.getY() - 1 + y, c.getZ() + z)) l.add(BlockPos.asLong(c.getX() + x, c.getY() - 1 + y, c.getZ() + z));
        return l;
    }

    private LongOpenHashSet enSala(Sala s) {
        LongOpenHashSet l = new LongOpenHashSet();
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) if (s.borde(x, z) < -1)
            for (int y = s.y - 6; y <= s.y + 6; y++) if (cabe(x, y, z)) l.add(BlockPos.asLong(x, y, z));
        return l;
    }

    private static long cercana(LongOpenHashSet l, BlockPos c) {
        long mejor = 0;
        double d = Double.MAX_VALUE;
        for (long p : l) {
            double e = BlockPos.of(p).distSqr(c);
            if (e < d) {
                d = e;
                mejor = p;
            }
        }
        return mejor;
    }

    /**
     * Las metas a las que se llega desde ahí. {@code vueltas}: además, desde todo sitio al que se pueda ir a parar se tiene que poder
     * seguir hasta ellas; caerse al vacío vale, porque devuelve al punto.
     */
    private LongOpenHashSet ir(Nodo n, Hermano h, long desde, LongOpenHashSet metas, String que, boolean vueltas) {
        Long2ObjectOpenHashMap<LongArrayList> atras = new Long2ObjectOpenHashMap<>();
        LongArrayFIFOQueue cola = new LongArrayFIFOQueue();
        cola.enqueue(desde);
        atras.put(desde, new LongArrayList());
        LongArrayList pasos = new LongArrayList();
        while (!cola.isEmpty()) {
            long p = cola.dequeueLong();
            pasos.clear();
            vecinos(p, h, pasos);
            for (long v : pasos) {
                LongArrayList l = atras.get(v);
                if (l == null) {
                    atras.put(v, l = new LongArrayList(4));
                    cola.enqueue(v);
                }
                l.add(p);
            }
        }
        LongOpenHashSet llega = new LongOpenHashSet();
        for (long m : metas) if (atras.containsKey(m)) llega.add(m);
        if (llega.isEmpty()) throw n.fallo("el " + h.name().toLowerCase(java.util.Locale.ROOT) + " no puede llegar a " + que + " desde " + lugar(desde));
        if (!vueltas) return llega;
        LongOpenHashSet bien = new LongOpenHashSet(llega);
        for (long m : llega) cola.enqueue(m);
        while (!cola.isEmpty()) for (long v : atras.get(cola.dequeueLong())) if (bien.add(v)) cola.enqueue(v);
        for (long p : atras.keySet()) if (!bien.contains(p))
            throw n.fallo("se puede quedar atrapado en " + lugar(p) + ": desde ahí no se llega a " + que);
        return llega;
    }

    private void vecinos(long p, Hermano h, LongArrayList r) {
        int x = BlockPos.getX(p), y = BlockPos.getY(p), z = BlockPos.getZ(p);
        double pies = y + alto(x, y, z);
        for (int d = 0; d < 4; d++) {
            int vx = x + (d == 0 ? 1 : d == 1 ? -1 : 0), vz = z + (d == 2 ? 1 : d == 3 ? -1 : 0);
            // lo más alto a lo que se sube de un paso y, si no, a donde se caiga
            for (int k = (int) Math.floor(pies + ESCALON); k >= suelos.bajo(vx, vz); k--) {
                double a = alto(vx, k, vz);
                if (a == 0 && lienzo.honda(vx, k, vz)) break;
                if (a == 0) continue;
                double cima = k + a;
                if (cima > pies + ESCALON) break;
                if (a <= 1 && libre(vx, vz, Math.max(cima, pies), k + 1) && (cima <= pies || libre(x, z, cima, y + 1))) r.add(BlockPos.asLong(vx, k, vz));
                break;
            }
        }
        if (h == Hermano.SEPULTURERO) for (Union u : obra.uniones) if (u.tipo == Union.Tipo.RAICES) {
            long a = orilla(u, true), b = orilla(u, false);
            if (cercaDe(p, a)) r.add(b);
            if (cercaDe(p, b)) r.add(a);
        }
    }

    private static boolean cercaDe(long p, long q) {
        return Math.abs(BlockPos.getY(p) - BlockPos.getY(q)) <= 1 && Math.hypot(BlockPos.getX(p) - BlockPos.getX(q), BlockPos.getZ(p) - BlockPos.getZ(q)) <= 2;
    }

    /** Desde donde se salta a la primera raíz, y donde se cae de la última. */
    private static long orilla(Union u, boolean primera) {
        double[] p = u.punto(primera ? u.sale - 2 : u.llega + 2);
        return BlockPos.asLong((int) Math.floor(p[0]), primera ? u.a.y : u.b.y, (int) Math.floor(p[1]));
    }

    /** Un sitio, dicho como en los archivos. */
    private String lugar(long p) {
        int x = BlockPos.getX(p), y = BlockPos.getY(p), z = BlockPos.getZ(p);
        for (Sala s : obra.salas.values()) if (y > s.bajo() && y <= s.alto() + 1 && s.borde(x, z) <= 2) return "«" + s.id + "» (" + (x - s.x) + ", " + (z - s.z) + ", a " + (y - s.y) + " de su suelo)";
        return x + " " + y + " " + z + ", fuera de las salas";
    }
}
