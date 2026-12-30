package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.Tema.Rol;
import com.nueveabismos.juego.Ambiente;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Lee los archivos de un círculo y lo levanta en un {@link Lienzo}. Cómo se escriben está en {@code data/nueveabismos/circulos/LEEME.md}.
 * No necesita mundo: si algo está mal, falla aquí diciendo archivo y línea.
 */
public final class Obra {
    private static final String CARPETA = "/data/nueveabismos/circulos/";
    /** Alrededor de los caminos, los puntos de control y lo que se usa no cae atrezo suelto. */
    private static final int HOLGURA = 1;

    final String id;
    final Lienzo lienzo = new Lienzo();
    int altura = 100, siguiente;
    Ambiente ambiente = Ambiente.HONDO;
    final Map<String, Tema> temas = new LinkedHashMap<>();
    final Map<String, Figura> figuras = new LinkedHashMap<>();
    final Map<String, Sala> salas = new LinkedHashMap<>();
    final Map<String, Puerta> puertas = new LinkedHashMap<>();
    final Map<String, BlockPos> losas = new LinkedHashMap<>(), campanas = new LinkedHashMap<>(), braseros = new LinkedHashMap<>(), palancas = new LinkedHashMap<>();
    final List<BlockPos> altares = new ArrayList<>();
    final List<Union> uniones = new ArrayList<>();
    final List<Zona> zonas = new ArrayList<>();
    private final List<int[]> ocupado = new ArrayList<>();

    private Obra(String id) { this.id = id; }

    public int cuantasZonas() { return zonas.size(); }

    /** De los archivos del mod. */
    public static Obra leer(String id) {
        return leer(id, archivo -> {
            try (InputStream s = Obra.class.getResourceAsStream(CARPETA + id + "/" + archivo)) {
                return s == null ? null : new String(s.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
        });
    }

    /** {@code archivos}: el texto de cada uno, o null si no existe. */
    public static Obra leer(String id, Function<String, String> archivos) {
        Obra o = new Obra(id);
        String primero = archivos.apply("circulo.txt");
        if (primero == null) throw new Nodo.Fallo(id + "/circulo.txt", "no existe");
        List<Nodo> todo = new ArrayList<>();
        for (Nodo n : Nodo.leer(id + "/circulo.txt", primero)) {
            if (!n.clave().equals("incluye")) {
                todo.add(n);
                continue;
            }
            for (String a : n.sinHijos().desde(1)) {
                String t = archivos.apply(a);
                if (t == null) throw n.fallo("no existe el archivo «" + a + "»");
                todo.addAll(Nodo.leer(id + "/" + a, t));
            }
        }
        o.levantar(todo);
        return o;
    }

    // --- Lectura ---------------------------------------------------------------------------

    private void levantar(List<Nodo> todo) {
        for (Nodo n : todo) {
            switch (n.clave()) {
                case "altura" -> altura = n.numero(1, "altura");
                case "siguiente" -> siguiente = n.numero(1, "nivel");
                case "ambiente" -> {
                    ambiente = ambiente(n);
                }
                case "tema" -> apuntar(temas, n, Tema.leer(n));
                case "pieza" -> apuntar(figuras, n, Figura.leer(n));
                case "sala", "union", "zona" -> { }
                default -> throw n.fallo("no se entiende «" + n.clave() + "»");
            }
        }
        Map<Sala, List<Nodo>> dentro = new LinkedHashMap<>();
        for (Nodo n : todo) if (n.clave().equals("sala")) {
            Sala s = new Sala(n);
            List<Nodo> resto = new ArrayList<>();
            for (Nodo h : n.hijos()) if (!s.leer(h, (l, t) -> buscar(temas, l, t, "el tema"))) resto.add(h);
            s.comprobar();
            apuntar(salas, n, s);
            dentro.put(s, resto);
        }
        for (Sala s : salas.values()) for (Sala t : salas.values()) if (s != t && s.nodo.linea() <= t.nodo.linea()) separadas(s, t);
        for (Nodo n : todo) if (n.clave().equals("union")) uniones.add(union(n));
        // primero todo lo macizo y después los huecos, para que nadie tapie el camino de otro
        salas.values().forEach(this::macizo);
        uniones.forEach(u -> camino(u, false));
        salas.values().forEach(this::vaciar);
        uniones.forEach(u -> camino(u, true));
        uniones.forEach(this::puertasDe);
        for (Nodo n : todo) if (n.clave().equals("zona")) for (Nodo h : n.hijos()) reservar(h);
        // el atrezo suelto va al final, cuando ya se sabe qué sitio queda
        dentro.forEach((s, l) -> l.stream().filter(n -> !n.clave().equals("esparce")).forEach(n -> contenido(s, n)));
        dentro.forEach((s, l) -> l.stream().filter(n -> n.clave().equals("esparce")).forEach(n -> esparcir(s, n)));
        for (Puerta p : puertas.values()) if (p.columna != null) p.columna.medir(lienzo);
        lienzo.unir();
        for (Sala s : salas.values()) aclarar(s);
        for (Nodo n : todo) if (n.clave().equals("zona")) {
            Zona z = Zona.leer(this, n);
            if (zonas.stream().anyMatch(o -> o.id.equals(z.id))) throw n.fallo("hay dos zonas «" + z.id + "»");
            zonas.add(z);
        }
        if (zonas.isEmpty()) throw new Nodo.Fallo(id, "no tiene ninguna zona");
        for (Zona z : zonas) {
            boolean ultima = z == zonas.get(zonas.size() - 1), sale = !z.ordenes.isEmpty() && z.ordenes.get(z.ordenes.size() - 1).tipo() == Orden.Tipo.SALIDA;
            if (ultima != sale) throw z.nodo.fallo(ultima ? "la última zona debe acabar en «salida»" : "solo la última zona acaba en «salida»");
        }
    }

    static Ambiente ambiente(Nodo n) {
        try {
            return Ambiente.valueOf(n.sinHijos().palabra(1, "ambiente").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) { throw n.fallo("no hay ambiente «" + n.palabras().get(1) + "»"); }
    }

    private static <T> void apuntar(Map<String, T> donde, Nodo n, T que) {
        if (donde.put(n.palabra(1, "nombre"), que) != null) throw n.fallo("ya hay otro «" + n.clave() + " " + n.palabras().get(1) + "»");
    }

    static <T> T buscar(Map<String, T> donde, Nodo n, String id, String que) {
        T t = donde.get(id);
        if (t == null) throw n.fallo("no existe " + que + " «" + id + "»; hay " + donde.keySet());
        return t;
    }

    Sala sala(Nodo n, int i) { return buscar(salas, n, n.palabra(i, "la sala"), "la sala"); }

    private void separadas(Sala s, Sala t) {
        if (s.alto() < t.bajo() || t.alto() < s.bajo()) return;
        for (int x = Math.max(s.x - s.ancho, t.x - t.ancho); x <= Math.min(s.x + s.ancho, t.x + t.ancho); x++)
            for (int z = Math.max(s.z - s.largo, t.z - t.largo); z <= Math.min(s.z + s.largo, t.z + t.largo); z++)
                if (s.dentro(x, z) && t.dentro(x, z)) throw t.nodo.fallo("la sala «" + t.id + "» se mete en «" + s.id + "»");
    }

    private Union union(Nodo n) {
        Sala a = sala(n, 1), b = sala(n, 2);
        String t = n.palabra(3, "tipo");
        Union.Tipo tipo;
        try {
            tipo = Union.Tipo.valueOf(t.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) { throw n.fallo("no hay unión «" + t + "»: pasillo, sendero, puente, raices o caida"); }
        Union u = new Union(n, tipo, a, b);
        u.puntos.add(new int[] {a.x, a.z});
        for (Nodo h : n.hijos()) {
            switch (h.sinHijos().clave()) {
                case "por" -> u.puntos.add(new int[] {h.numero(1, "x"), h.numero(2, "z")});
                case "ancho" -> u.ancho = h.numero(1, "ancho");
                case "alto" -> u.alto = h.numero(1, "alto");
                case "baranda" -> u.baranda = true;
                case "tema" -> u.tema = buscar(temas, h, h.palabra(1, "tema"), "el tema");
                case "puerta" -> { }
                default -> throw h.fallo("no se entiende «" + h.clave() + "» en una unión");
            }
        }
        u.puntos.add(new int[] {b.x, b.z});
        if (u.ancho < 3 || u.alto < 3) throw n.fallo("un camino mide al menos 3 de ancho y 3 de alto");
        if (tipo == Union.Tipo.CAIDA) {
            u.caeX = a.x + n.numero(4, "x del agujero");
            u.caeZ = a.z + n.numero(5, "z del agujero");
            if (b.y > a.y - 6) throw n.fallo("«" + b.id + "» debe quedar debajo de «" + a.id + "»");
            int r = u.ancho / 2 + 1;
            for (int s = -r; s <= r; s += r) for (int v = -r; v <= r; v += r)
                if (!a.dentro(u.caeX + s, u.caeZ + v) || !b.dentro(u.caeX + s, u.caeZ + v)) throw n.fallo("el agujero no cae dentro de las dos salas");
            ocupado.add(new int[] {u.caeX, a.y, u.caeZ, r + 1});
        } else u.trazar();
        return u;
    }

    // --- Levantar --------------------------------------------------------------------------

    private void macizo(Sala s) {
        for (int x = s.x - s.ancho - 2; x <= s.x + s.ancho + 2; x++) for (int z = s.z - s.largo - 2; z <= s.z + s.largo + 2; z++) {
            double f = s.borde(x, z);
            if (f > 1.6) continue;
            if (f <= 0) {
                lienzo.poner(x, s.y, z, s.tema.en(Rol.SUELO, x, s.y, z));
                // por debajo es más grueso cuanto más lejos del borde
                int hondo = 1 + (int) Math.min(s.hondo, -f / 2) + Tema.azar(x, 0, z, 7, 2);
                for (int y = 1; y <= hondo; y++) lienzo.poner(x, s.y - y, z, s.tema.en(Rol.HONDO, x, s.y - y, z));
            } else if (s.muro > 0) {
                boolean pilar = s.pilares > 0 && Math.floorMod(s.vuelta(x, z), s.pilares) == s.pilares / 2;
                int h = s.muro - (pilar || s.techo || s.roto == 0 ? 0 : Tema.azar(Math.floorDiv(x, 2), 0, Math.floorDiv(z, 2), 5, s.roto + 1));
                for (int y = -2; y <= h; y++) lienzo.poner(x, s.y + y, z, s.tema.en(y <= 0 ? Rol.HONDO : pilar ? Rol.PILAR : Rol.MURO, x, s.y + y, z));
                if (!s.techo) lienzo.poner(x, s.y + h + 1, z, pilar || s.roto == 0 ? s.tema.en(Rol.REMATE, x, s.y + h + 1, z) : Blocks.AIR.defaultBlockState());
            }
            if (s.techo) {
                int c = s.y + s.muro + (f < -3 ? 1 : 0);
                for (int y = c; y <= c + 1; y++) lienzo.poner(x, y, z, s.tema.en(Rol.TECHO, x, y, z));
            }
        }
    }

    private boolean enAlgunaSala(int x, int y, int z) {
        for (Sala s : salas.values()) if (y > s.y - 2 && y <= s.y + Math.max(4, s.muro) && s.dentro(x, z)) return true;
        return false;
    }

    /** Dentro no queda nada de los muros ajenos; luego, los pilares de dentro con su luz. */
    private void vaciar(Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0) continue;
            for (int y = s.y + 1; y < s.y + Math.max(4, s.muro); y++) lienzo.quitar(x, y, z);
            if (s.muro == 0 || s.pilares == 0 || f <= -1 || Math.floorMod(s.vuelta(x, z), s.pilares) != s.pilares / 2 || estorba(x, s.y, z, 1)) continue;
            int h = Math.min(4, s.muro - 2);
            for (int y = 1; y < h; y++) lienzo.poner(x, s.y + y, z, s.tema.en(Rol.PILAR, x, s.y + y, z));
            lienzo.poner(x, s.y + h, z, s.tema.en(Rol.LUZ, x, s.y + h, z));
        }
    }

    /** {@code hueco}: abre el paso; si no, levanta lo que lo rodea. */
    private void camino(Union u, boolean hueco) {
        if (u.tipo == Union.Tipo.CAIDA) {
            pozo(u, hueco);
            return;
        }
        int m = u.ancho / 2 + 3, x0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z0 = x0, z1 = x1;
        for (int[] p : u.puntos) {
            x0 = Math.min(x0, p[0] - m);
            x1 = Math.max(x1, p[0] + m);
            z0 = Math.min(z0, p[1] - m);
            z1 = Math.max(z1, p[1] + m);
        }
        if (u.tipo == Union.Tipo.RAICES) {
            if (hueco) raices(u);
            // el muro de las salas se abre igual a los dos lados
        }
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            double[] c = u.cerca(x, z);
            double d = c[0], h = u.suelo(c[1]);
            int y = (int) Math.floor(h);
            if (u.a.dentro(x, z) || u.b.dentro(x, z)) continue;
            boolean firme = u.tipo == Union.Tipo.PASILLO || u.tipo == Union.Tipo.SENDERO, junto = u.a.borde(x, z) <= 1.6 || u.b.borde(x, z) <= 1.6;
            if (d <= u.mitad()) {
                if (!hueco) {
                    if (u.tipo == Union.Tipo.PASILLO) for (int k = u.alto + 1; k <= u.alto + 2; k++) solido(u, Rol.TECHO, x, y + k, z);
                    continue;
                }
                for (int k = 1; k <= u.alto; k++) lienzo.quitar(x, y + k, z);
                if (!firme && !junto) continue;
                lienzo.poner(x, y, z, u.tema.en(Rol.SUELO, x, y, z));
                if (h > y) lienzo.poner(x, y + 1, z, u.tema.en(Rol.ESCALON, x, y + 1, z).trySetValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM));
                int hondo = 1 + (int) ((u.mitad() - d) / 1.5) + Tema.azar(x, 0, z, 8, 3);
                for (int k = 1; k <= hondo; k++) if (lienzo.en(x, y - k, z).isAir()) solido(u, Rol.HONDO, x, y - k, z);
            } else if (!hueco && u.tipo == Union.Tipo.PASILLO && d <= u.mitad() + 1.6) {
                boolean pilar = Math.floorMod((int) c[1], 7) == 3;
                for (int k = -1; k <= u.alto + 1; k++) solido(u, pilar ? Rol.PILAR : Rol.MURO, x, y + k, z);
                if (pilar && d <= u.mitad() + 1) solido(u, Rol.LUZ, x, y + 3, z);
            } else if (hueco && u.tipo == Union.Tipo.SENDERO && u.baranda && d <= u.mitad() + 1 && !junto) {
                solido(u, Rol.HONDO, x, y - 1, z);
                solido(u, Rol.SUELO, x, y, z);
                solido(u, Rol.BARANDA, x, y + 1, z);
                if (h > y) solido(u, Rol.BARANDA, x, y + 2, z);
            }
        }
    }

    private void solido(Union u, Rol r, int x, int y, int z) { if (!enAlgunaSala(x, y, z)) lienzo.poner(x, y, z, u.tema.en(r, x, y, z)); }

    private void pozo(Union u, boolean hueco) {
        double r = u.ancho / 2.0;
        int techo = u.b.y + (u.b.techo ? u.b.muro + 3 : u.b.muro + 1);
        for (int x = (int) (u.caeX - r - 2); x <= u.caeX + r + 2; x++) for (int z = (int) (u.caeZ - r - 2); z <= u.caeZ + r + 2; z++) {
            double d = Math.hypot(x - u.caeX, z - u.caeZ);
            if (d <= r && hueco) for (int y = u.b.y + 1; y <= u.a.y; y++) lienzo.quitar(x, y, z);
            else if (d > r && d <= r + 1.6 && !hueco) for (int y = techo; y < u.a.y; y++) lienzo.poner(x, y, z, u.tema.en(Rol.MURO, x, y, z));
        }
    }

    /** Masas de roca con una raíz colgando, a la distancia justa para encadenar los balanceos. */
    private void raices(Union u) {
        double largo = u.llega - u.sale;
        int n = Math.max(1, (int) Math.round(largo / 9.5));
        for (int i = 0; i < n; i++) {
            double s = u.sale + (i + 0.5) / n * largo;
            double[] p = u.punto(s);
            colgar(u.tema, (int) Math.floor(p[0]), (int) Math.round(u.suelo(s)) + 10, (int) Math.floor(p[1]));
        }
    }

    private void colgar(Tema t, int rx, int ry, int rz) {
        for (int x = -2; x <= 2; x++) for (int y = 1; y <= 4; y++) for (int z = -2; z <= 2; z++)
            if (x * x + z * z + (y - 2) * (y - 2) * 2 <= 5) lienzo.poner(rx + x, ry + y, rz + z, t.en(Rol.HONDO, rx + x, ry + y, rz + z));
        lienzo.poner(rx, ry, rz, Registros.RAIZ.get().defaultBlockState());
    }

    private void puertasDe(Union u) {
        if (u.tipo == Union.Tipo.PUENTE) {
            Puerta p = new Puerta(u.nodo.palabra(4, "nombre del puente"), Puerta.Tipo.PUENTE, false);
            columnas(u, (x, z, c) -> { if (c[0] <= u.mitad() && u.a.borde(x, z) > 1.6 && u.b.borde(x, z) > 1.6) p.celdas.add(BlockPos.asLong(x, u.a.y, z)); });
            apuntarPuerta(u.nodo, p);
        }
        for (Nodo h : u.nodo.hijos()) if (h.clave().equals("puerta")) {
            Puerta.Tipo tipo = Puerta.Tipo.REJA;
            double s = u.llega - 1.5;
            boolean abierta = false;
            for (String w : h.desde(2)) switch (w) {
                case "reja" -> tipo = Puerta.Tipo.REJA;
                case "zarza" -> tipo = Puerta.Tipo.ZARZA;
                case "roca" -> tipo = Puerta.Tipo.ROCA;
                case "ataudes" -> tipo = Puerta.Tipo.ATAUDES;
                case "cajones" -> tipo = Puerta.Tipo.CAJONES;
                case "sebo" -> tipo = Puerta.Tipo.SEBO;
                case "dientes" -> tipo = Puerta.Tipo.DIENTES;
                case "carne" -> tipo = Puerta.Tipo.CARNE;
                case "oro" -> tipo = Puerta.Tipo.ORO;
                case "muro" -> tipo = Puerta.Tipo.MURO;
                case "sello" -> tipo = Puerta.Tipo.SELLO;
                case "rama" -> tipo = Puerta.Tipo.RAMA;
                case "madera" -> tipo = Puerta.Tipo.MADERA;
                case "telon" -> tipo = Puerta.Tipo.TELON;
                case "hielo" -> tipo = Puerta.Tipo.HIELO;
                case "principio" -> s = u.sale + 1.5;
                case "medio" -> s = (u.sale + u.llega) / 2;
                case "abierta" -> abierta = true;
                default -> throw h.fallo("no se entiende «" + w + "» en una puerta");
            }
            Puerta p = new Puerta(h.palabra(1, "nombre"), tipo, abierta);
            double en = s;
            // en una caída es una trampilla
            if (u.tipo == Union.Tipo.CAIDA) {
                int r = u.ancho / 2 + 1;
                for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (Math.hypot(x, z) <= u.mitad()) p.celdas.add(BlockPos.asLong(u.caeX + x, u.a.y, u.caeZ + z));
            } else columnas(u, (x, z, c) -> {
                if (c[0] > u.mitad() || Math.abs(c[1] - en) > 0.75) return;
                double alto = u.suelo(c[1]);
                for (int y = (int) Math.floor(alto) + (alto > Math.floor(alto) ? 2 : 1); y <= Math.floor(alto) + u.alto; y++) p.celdas.add(BlockPos.asLong(x, y, z));
            });
            apuntarPuerta(h, p);
        }
    }

    private interface Vertical { void en(int x, int z, double[] cerca); }

    /** Las del camino que quedan fuera de las dos salas. */
    private static void columnas(Union u, Vertical que) {
        int m = u.ancho / 2 + 1;
        for (int x = u.puntos.stream().mapToInt(p -> p[0]).min().getAsInt() - m; x <= u.puntos.stream().mapToInt(p -> p[0]).max().getAsInt() + m; x++)
            for (int z = u.puntos.stream().mapToInt(p -> p[1]).min().getAsInt() - m; z <= u.puntos.stream().mapToInt(p -> p[1]).max().getAsInt() + m; z++)
                if (!u.a.dentro(x, z) && !u.b.dentro(x, z)) que.en(x, z, u.cerca(x, z));
    }

    private void apuntarPuerta(Nodo n, Puerta p) {
        if (p.celdas.isEmpty()) throw n.fallo("«" + p.id + "» se queda sin sitio: alarga el camino");
        if (puertas.put(p.id, p) != null) throw n.fallo("ya hay otra puerta «" + p.id + "»");
        poner(p, p.deEntrada);
    }

    void poner(Puerta p, boolean abierta) { p.cada(abierta, lienzo::poner); }

    /** Para los adornos: agua con fondo que se puede vaciar con «abrir». Mientras la hay, no se hace pie. */
    void embalsar(String nombre, it.unimi.dsi.fastutil.longs.LongArrayList celdas) {
        Puerta p = new Puerta(nombre, Puerta.Tipo.AGUA, false);
        // se vacía de arriba abajo
        celdas.sort((a, b) -> BlockPos.getY(b) - BlockPos.getY(a));
        p.celdas.addAll(celdas);
        lienzo.profundas.addAll(celdas);
        if (puertas.put(nombre, p) != null) throw new IllegalStateException("ya hay otra puerta «" + nombre + "»");
        poner(p, false);
    }

    /** Para los adornos: algo que no está y aparece con «abrir», cada casilla con su bloque; con «cerrar» vuelve lo que había. */
    void decorado(String nombre, java.util.Map<Long, BlockState> celdas) {
        Puerta p = new Puerta(nombre, Puerta.Tipo.DECORADO, false);
        p.puesto = new java.util.LinkedHashMap<>(celdas);
        p.quitado = new java.util.LinkedHashMap<>();
        celdas.forEach((c, s) -> p.quitado.put(c, lienzo.en(c)));
        p.celdas.addAll(celdas.keySet());
        if (puertas.put(nombre, p) != null) throw new IllegalStateException("ya hay otra puerta «" + nombre + "»");
        poner(p, false);
    }

    /** Para los adornos: un paso de costra firme sobre lo que hierve, que aparece con «abrir». */
    void cuajar(String nombre, it.unimi.dsi.fastutil.longs.LongArrayList celdas) {
        Puerta p = new Puerta(nombre, Puerta.Tipo.CUAJO, false);
        p.celdas.addAll(celdas);
        if (puertas.put(nombre, p) != null) throw new IllegalStateException("ya hay otra puerta «" + nombre + "»");
        poner(p, false);
    }

    // --- Lo de dentro ----------------------------------------------------------------------

    private void reservar(Nodo n) {
        if (n.clave().equals("charla")) return;
        n.hijos().forEach(this::reservar);
        // cualquier línea de una zona que diga «sala x z» guarda ese sitio
        for (int i = 1; i + 2 < n.largo(); i++) {
            Sala s = salas.get(n.palabras().get(i));
            if (s != null && n.palabras().get(i + 1).matches("-?\\d+") && n.palabras().get(i + 2).matches("-?\\d+"))
                ocupado.add(new int[] {s.x + n.numero(i + 1, "x"), s.y, s.z + n.numero(i + 2, "z"), 2});
        }
    }

    private boolean estorba(int x, int y, int z, int radio) {
        for (int[] o : ocupado) if (Math.abs(o[1] - y) < 8 && Math.hypot(o[0] - x, o[2] - z) < o[3] + radio) return true;
        for (Union u : uniones) if (u.tipo != Union.Tipo.CAIDA && (Math.abs(u.a.y - y) < 8 || Math.abs(u.b.y - y) < 8) && u.cerca(x, z)[0] < u.mitad() + radio) {
            // dentro de una sala solo se guarda la boca del camino, no todo hasta el centro
            double[] c = u.cerca(x, z);
            if (c[1] > u.sale - 6 && c[1] < u.llega + 6) return true;
        }
        return false;
    }

    private int[] sitio(Sala s, Nodo n, int i) {
        int x = s.x + n.numero(i, "x"), z = s.z + n.numero(i + 1, "z");
        if (!s.dentro(x, z)) throw n.fallo("ese sitio queda fuera de «" + s.id + "»");
        return new int[] {x, z};
    }

    private void contenido(Sala s, Nodo n) {
        n.sinHijos();
        switch (n.clave()) {
            case "pon" -> {
                int[] p = sitio(s, n, 2);
                n.hasta(6);
                Figura f = buscar(figuras, n, n.palabra(1, "pieza"), "la pieza").girada(n.numero(4, "giro", 0));
                pegar(f, p[0], s.y + n.numero(5, "alto", 0), p[1]);
                ocupado.add(new int[] {p[0], s.y, p[1], f.radio()});
            }
            case "bloques" -> {
                Tema.Rol r = Rol.de(n.palabra(7, "bloque o parte del tema"));
                Tema.Mezcla m = r != null ? s.tema.roles().get(r) : Tema.Mezcla.leer(n, n.desde(7));
                caja(s, n, 1, (x, y, z) -> lienzo.poner(x, y, z, m.en(x, y, z)));
            }
            case "tarima", "foso" -> {
                boolean sube = n.clave().equals("tarima");
                int a = n.numero(5, sube ? "alto" : "hondo");
                n.hasta(6);
                if (a < 1 || a > 12) throw n.fallo("de 1 a 12 bloques");
                int x0 = s.x + Math.min(n.numero(1, "x"), n.numero(3, "x")), x1 = s.x + Math.max(n.numero(1, "x"), n.numero(3, "x"));
                int z0 = s.z + Math.min(n.numero(2, "z"), n.numero(4, "z")), z1 = s.z + Math.max(n.numero(2, "z"), n.numero(4, "z"));
                // los lados van en escalones de uno, para que siempre se pueda subir
                for (int x = x0 - a; x <= x1 + a; x++) for (int z = z0 - a; z <= z1 + a; z++) {
                    int fuera = Math.max(Math.max(x0 - x, x - x1), Math.max(z0 - z, z - z1));
                    int h = sube ? Math.min(a, a - fuera) : Math.min(a, 1 - fuera);
                    if (h <= 0 || !s.dentro(x, z)) continue;
                    if (sube) for (int y = 1; y <= h; y++) lienzo.poner(x, s.y + y, z, s.tema.en(y == h ? Rol.SUELO : Rol.HONDO, x, s.y + y, z));
                    else {
                        for (int y = 0; y < h; y++) lienzo.quitar(x, s.y - y, z);
                        for (int y = h; y <= h + 2; y++) lienzo.poner(x, s.y - y, z, s.tema.en(y == h ? Rol.SUELO : Rol.HONDO, x, s.y - y, z));
                    }
                }
                ocupado.add(new int[] {(x0 + x1) / 2, s.y, (z0 + z1) / 2, Math.max(x1 - x0, z1 - z0) / 2 + a});
            }
            case "vacio" -> {
                int[] p = sitio(s, n, 1), q = sitio(s, n, 3);
                n.hasta(5);
                for (int x = Math.min(p[0], q[0]); x <= Math.max(p[0], q[0]); x++) for (int z = Math.min(p[1], q[1]); z <= Math.max(p[1], q[1]); z++) {
                    for (int y = 0; y <= s.hondo + 3; y++) lienzo.quitar(x, s.y - y, z);
                    ocupado.add(new int[] {x, s.y, z, 1});
                }
            }
            case "altar" -> {
                int[] p = sitio(s, n, 1);
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) lienzo.poner(p[0] + x, s.y, p[1] + z, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                lienzo.poner(p[0], s.y + 1, p[1], Registros.ALTAR.get().defaultBlockState());
                altares.add(new BlockPos(p[0], s.y + 1, p[1]));
                ocupado.add(new int[] {p[0], s.y, p[1], 3});
            }
            case "losa" -> {
                int[] p = sitio(s, n, 2);
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) lienzo.poner(p[0] + x, s.y, p[1] + z, Registros.LOSA.get().defaultBlockState());
                nombrar(losas, n, new BlockPos(p[0], s.y + 1, p[1]));
                ocupado.add(new int[] {p[0], s.y, p[1], 3});
            }
            case "campana" -> {
                int[] p = sitio(s, n, 2);
                for (int l = -2; l <= 2; l += 4) for (int y = 1; y <= 4; y++) lienzo.poner(p[0] + l, s.y + y, p[1], s.tema.en(Rol.PILAR, p[0] + l, s.y + y, p[1]));
                for (int x = -2; x <= 2; x++) lienzo.poner(p[0] + x, s.y + 5, p[1], s.tema.en(Rol.REMATE, p[0] + x, s.y + 5, p[1]));
                for (int y = 3; y <= 4; y++) lienzo.poner(p[0], s.y + y, p[1], Blocks.CHAIN.defaultBlockState());
                lienzo.poner(p[0], s.y + 2, p[1], Registros.CAMPANA.get().defaultBlockState());
                nombrar(campanas, n, new BlockPos(p[0], s.y + 2, p[1]));
                ocupado.add(new int[] {p[0], s.y, p[1], 4});
            }
            case "brasero" -> {
                int[] p = sitio(s, n, 2);
                int h = n.numero(4, "alto");
                for (int y = 1; y < h; y++) lienzo.poner(p[0], s.y + y, p[1], s.tema.en(Rol.PILAR, p[0], s.y + y, p[1]));
                lienzo.poner(p[0], s.y + h, p[1], Registros.BRASERO.get().defaultBlockState());
                nombrar(braseros, n, new BlockPos(p[0], s.y + h, p[1]));
                ocupado.add(new int[] {p[0], s.y, p[1], 2});
            }
            case "palanca" -> {
                int[] p = sitio(s, n, 2);
                int h = n.numero(4, "alto", 1);
                n.hasta(5);
                for (int y = 1; y < h; y++) lienzo.poner(p[0], s.y + y, p[1], s.tema.en(Rol.PILAR, p[0], s.y + y, p[1]));
                lienzo.poner(p[0], s.y + h, p[1], Registros.PALANCA.get().defaultBlockState());
                nombrar(palancas, n, new BlockPos(p[0], s.y + h, p[1]));
                ocupado.add(new int[] {p[0], s.y, p[1], 2});
            }
            case "raiz" -> {
                int[] p = sitio(s, n, 1);
                colgar(s.tema, p[0], s.y + n.numero(3, "alto"), p[1]);
            }
            // compuerta nombre x z x z alto [tipo] [abierta]
            case "compuerta" -> {
                int[] p = sitio(s, n, 2), q = sitio(s, n, 4);
                int alto = n.numero(6, "alto");
                boolean abierta = n.tiene("abierta");
                String t = n.largo() > 7 && !n.palabras().get(7).equals("abierta") ? n.palabras().get(7) : "reja";
                n.hasta(7 + (n.largo() > 7 && t.equals(n.palabras().get(7)) ? 1 : 0) + (abierta ? 1 : 0));
                Puerta.Tipo tipo;
                try {
                    tipo = Puerta.Tipo.valueOf(t.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) { throw n.fallo("no hay puerta «" + t + "»"); }
                Puerta c = new Puerta(n.palabra(1, "nombre"), tipo, abierta);
                for (int x = Math.min(p[0], q[0]); x <= Math.max(p[0], q[0]); x++) for (int z = Math.min(p[1], q[1]); z <= Math.max(p[1], q[1]); z++) {
                    for (int y = 1; y <= alto; y++) c.celdas.add(BlockPos.asLong(x, s.y + y, z));
                    ocupado.add(new int[] {x, s.y, z, 1});
                }
                apuntarPuerta(n, c);
            }
            // columna nombre x z giro alto [argolla] [encima] [serrada]
            case "columna" -> {
                int[] p = sitio(s, n, 2);
                int giro = n.numero(4, "giro"), alto = n.numero(5, "alto");
                boolean encima = n.tiene("encima");
                n.hasta(6 + (n.tiene("argolla") ? 1 : 0) + (encima ? 1 : 0) + (n.tiene("serrada") ? 1 : 0));
                if (giro != 0 && Math.abs(giro) != 90 && giro != 180) throw n.fallo("una columna cae hacia 0, 90, -90 o 180");
                if (alto < 4 || alto > 24) throw n.fallo("una columna mide de 4 a 24");
                Puerta c = new Puerta(n.palabra(1, "nombre"), Puerta.Tipo.COLUMNA, false);
                c.columna = new Columna(s.tema, p[0], s.y, p[1], giro, alto, n.tiene("argolla"), encima, n.tiene("serrada"));
                c.celdas.addAll(c.columna.pie.keySet());
                for (int k = 0; k <= alto + 1; k += 2) ocupado.add(new int[] {p[0] + c.columna.dx * k, s.y, p[1] + c.columna.dz * k, 2});
                apuntarPuerta(n, c);
            }
            case "adorno" -> Ganchos.adorno(n, n.palabra(1, "nombre")).poner(this, s);
            default -> throw n.fallo("no se entiende «" + n.clave() + "» en una sala");
        }
    }

    private static void nombrar(Map<String, BlockPos> donde, Nodo n, BlockPos p) {
        if (donde.put(n.palabra(1, "nombre"), p) != null) throw n.fallo("ya hay otra «" + n.clave() + " " + n.palabras().get(1) + "»");
    }

    interface Celda { void en(int x, int y, int z); }

    private static void caja(Sala s, Nodo n, int i, Celda que) {
        int[] c = new int[6];
        for (int k = 0; k < 6; k++) c[k] = n.numero(i + k, "medida") + (k % 3 == 0 ? s.x : k % 3 == 1 ? s.y : s.z);
        for (int x = Math.min(c[0], c[3]); x <= Math.max(c[0], c[3]); x++) for (int y = Math.min(c[1], c[4]); y <= Math.max(c[1], c[4]); y++)
            for (int z = Math.min(c[2], c[5]); z <= Math.max(c[2], c[5]); z++) que.en(x, y, z);
    }

    private void pegar(Figura f, int x, int y, int z) { for (Figura.Celda c : f.celdas()) lienzo.poner(x + c.x(), y + c.y(), z + c.z(), c.bloque()); }

    private void esparcir(Sala s, Nodo n) {
        Figura f = buscar(figuras, n.sinHijos(), n.palabra(1, "pieza"), "la pieza");
        int cuantas = n.numero(2, "cuántas"), puestas = 0, separacion = n.numero(3, "separación", HOLGURA);
        n.hasta(4);
        for (int i = 0; i < cuantas * 40 && puestas < cuantas; i++) {
            int x = s.x - s.ancho + Tema.azar(s.x, i, s.z, n.linea(), s.ancho * 2 + 1), z = s.z - s.largo + Tema.azar(s.z, i, s.x, n.linea() + 1, s.largo * 2 + 1);
            Figura g = f.girada(Tema.azar(x, i, z, 9, 4));
            if (s.borde(x, z) > -g.radio() - 1 || estorba(x, s.y, z, g.radio() + separacion) || !llano(s, x, z, g.radio())) continue;
            pegar(g, x, s.y, z);
            ocupado.add(new int[] {x, s.y, z, g.radio()});
            puestas++;
        }
        if (puestas < (cuantas + 1) / 2) throw n.fallo("solo caben " + puestas + " de " + cuantas + " «" + f.id() + "»");
    }

    private boolean llano(Sala s, int x, int z, int r) {
        for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) {
            if (Lienzo.alto(lienzo.en(x + a, s.y, z + b)) != 1) return false;
            for (int y = 1; y <= 3; y++) if (!lienzo.en(x + a, s.y + y, z + b).isAir()) return false;
        }
        return true;
    }

    private void aclarar(Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++)
            if (s.borde(x, z) < -2 && llano(s, x, z, 1)) s.claros.add(BlockPos.asLong(x, s.y + 1, z));
    }

    // --- Para los adornos escritos en Java ----------------------------------------------------

    public void bloque(int x, int y, int z, BlockState b) { lienzo.poner(x, y, z, b); }
    BlockState hay(int x, int y, int z) { return lienzo.en(x, y, z); }
    /** Ni en la boca de un camino ni encima de algo que se usa. */
    boolean libreDePaso(int x, int y, int z, int radio) { return !estorba(x, y, z, radio); }
    /** Suelo llano de esa sala, sin nada encima y lejos de los pasos y de lo que se usa. */
    boolean libre(Sala s, int x, int z, int radio) { return s.borde(x, z) < -1 - radio && !estorba(x, s.y, z, radio) && llano(s, x, z, radio); }
}
