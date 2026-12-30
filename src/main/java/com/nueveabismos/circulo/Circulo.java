package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Brasero;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

/** Un círculo descrito en archivos: lo pasa del {@link Lienzo} al mundo y hace que se cumplan las órdenes de cada zona. */
public final class Circulo extends Mapa {
    /** Los que ya estaban hechos conservan su tope; del quinto en adelante caben más. */
    private static final Set<String> DE_OCHO = Set.of("primero", "segundo", "tercero", "cuarto", "feria");
    /** Trozos de mundo que se levantan de golpe junto al punto de control, y tiempo por tick para el resto. */
    private static final int CERCA = 5;
    private static final long POR_TICK = 6_000_000;
    /** Más allá no se levanta nada: la niebla lo tapa, y cuesta fotogramas. */
    private static final int LEJOS = 11;
    private static final int TREGUA = 40, CAIDA = 14, ENTRE_TOQUES = 6;
    /** Lo que tarda en vaciarse un embalse, los golpes fuertes que aguanta lo agrietado y, si lleva argolla, los ticks que cede. */
    private static final int DESAGUE = 110;
    public static final int MAZAZOS = 3, CEDE = 160;

    /** Una lista de órdenes en marcha: la de los dos o, separados, la de cada uno. */
    private final class Hilo {
        final List<Orden> ordenes;
        final Hermano solo;
        int i, reloj;
        boolean empezada;
        /** Veces que ha pulsado cada uno, y si ya ha acabado lo suyo. */
        final Map<Hermano, Integer> veces = new EnumMap<>(Hermano.class);
        boolean hecha;
        /** Lo que hay que derribar: golpes que lleva y ticks que le quedan a su base antes de asentarse. */
        int golpes, cede;
        Ganchos.Accion accion;
        Hilo a, b;

        Hilo(List<Orden> ordenes, Hermano solo) {
            this.ordenes = ordenes;
            this.solo = solo;
        }

        Orden actual() { return i < ordenes.size() ? ordenes.get(i) : null; }
        boolean acabado() { return i >= ordenes.size(); }

        void soltar() {
            if (accion != null) accion.acabar(Circulo.this);
            accion = null;
            if (a != null) a.soltar();
            if (b != null) b.soltar();
            a = b = null;
        }

        void siguiente() {
            Orden o = actual();
            soltar();
            if (o.tipo() == Orden.Tipo.TAREA) for (Hermano h : quienes()) faena(h, null);
            i++;
            reloj = golpes = cede = 0;
            veces.clear();
            empezada = hecha = false;
        }

        List<Hermano> quienes() { return solo == null ? List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO) : List.of(solo); }

        /** Hace seguidas todas las que no esperan a nada. */
        void tick(List<ServerPlayer> todos) {
            while (!acabado() && !pelea) {
                int antes = i;
                Orden o = actual();
                if (!empezada) {
                    empezada = true;
                    empezar(o, this, todos);
                }
                reloj++;
                if (pelea || !hecha && !cumplida(o, this, todos)) return;
                // una orden puede haber cambiado de zona
                if (acabado() || i != antes || principal != this && principal.a != this && principal.b != this) return;
                siguiente();
            }
        }

        /** Lo que tiene entre manos ese hermano, o null si ya ha acabado. */
        Hilo de(Hermano h) { return a == null ? this : h == Hermano.CAMPANERO ? b : a; }
    }

    private final Obra obra;
    private final Recorrido.Suelos suelos;
    private final Long2ObjectOpenHashMap<LongArrayList> pendientes;
    /** Puertas abiertas al empezar cada zona. */
    private final List<Set<String>> estados;
    private final Map<String, Boolean> abiertas = new HashMap<>();
    /** Puentes que cuentan atrás, y campanas que los vuelven a tender. */
    private final Map<Puerta, Integer> tendidos = new HashMap<>();
    /** Columnas en el aire, y agua que se está yendo. */
    private final Map<Columna.Caida, Runnable> cayendo = new HashMap<>();
    private final LongArrayList desagua = new LongArrayList();
    private int porTick;
    private final Map<BlockPos, Orden> repiten = new HashMap<>();
    private final Map<Hermano, Vec3> puntos = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Float> giros = new EnumMap<>(Hermano.class);
    private final Map<UUID, Double> pisado = new HashMap<>();
    private Hilo principal;
    private final Map<Hermano, String> avisos = new HashMap<>();
    private final Compania compania = new Compania();
    private final Paisaje paisaje = new Paisaje();
    /** Lo que saca una escena, y la luz que pone: dura lo que ella. */
    private final List<Entity> utileria = new ArrayList<>();
    private Ambiente luz;
    private boolean aPelo;
    /** Solo para las pruebas: la pelea se juega aunque lo decidido diga que no. */
    private boolean forzada;
    /** Se han atascado con un jefe y han pedido saltar: va derecho a su escena. */
    private boolean rindiendo;
    /** Lo que se habrían dicho en lo que se han saltado: no se sigue hasta que acaben. Y un respiro para que cargue el sitio. */
    private List<String> porOir = List.of();
    private int tregua;

    @Override
    public int topeVivos() { return DE_OCHO.contains(obra.id) ? TOPE_VIVOS : TOPE_VIVOS_HONDOS; }

    public Circulo(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores, Obra obra) {
        super(mundo, origen.atY(obra.altura), progreso, jugadores);
        this.obra = obra;
        estados = Recorrido.estados(obra);
        for (Puerta p : obra.puertas.values()) obra.poner(p, true);
        suelos = new Recorrido.Suelos(obra.lienzo);
        pendientes = obra.lienzo.trozos(this.origen);
        obra.altares.forEach(this::apuntarAltar);
        if (zona() >= obra.zonas.size()) avanzar(obra.zonas.size() - 1, List.of(), null);
        principal = new Hilo(zonaActual().ordenes, null);
    }

    private Zona zonaActual() { return obra.zonas.get(zona()); }

    // --- Para lo escrito en Java --------------------------------------------------------------

    public ServerLevel mundo() { return mundo; }
    public BlockPos origen() { return origen; }
    public Progreso progreso() { return progreso; }
    public List<ServerPlayer> hermanos() { return jugadores.get(); }
    /** Punto del mundo sobre el suelo de una sala, medido desde su centro. */
    public Vec3 en(String sala, double x, double alto, double z) {
        Sala s = obra.salas.get(sala);
        return local(s.x + x + 0.5, s.y + 1 + alto, s.z + z + 0.5);
    }
    /** Lo quita el círculo al acabar la escena o si se corta. */
    public <T extends Entity> T utileria(T e) {
        utileria.add(e);
        return e;
    }
    /** Lo de esa clase que había dejado puesto otra mecánica: pasa a ser de quien lo pide. */
    <T extends Entity> List<T> adoptar(Class<T> clase) {
        List<T> l = utileria.stream().filter(e -> clase.isInstance(e) && e.isAlive() && !e.isRemoved()).map(clase::cast).toList();
        utileria.removeAll(l);
        return l;
    }
    public Compania compania() { return compania; }
    Paisaje paisaje() { return paisaje; }
    /** La zona pasa en una sala que va en marcha. */
    boolean deViaje() { return zonaActual().viaje != null; }
    Sala sala(String nombre) { return obra.salas.get(nombre); }
    /** La luz de la escena en marcha; null, la de la zona. */
    public void luz(Ambiente a) { luz = a; }
    /** Quita a los dos todo lo que no sea su primera arma, o se lo devuelve. */
    void aPelo(boolean si) {
        if (si == aPelo) return;
        aPelo = si;
        for (ServerPlayer j : hermanos()) {
            if (!si) {
                com.nueveabismos.combate.Magia.restaurar(j);
                continue;
            }
            Combate.detener(j);
            Combate.apagarFuria(j);
            com.nueveabismos.combate.Magia.vaciar(j);
        }
    }
    @Override public boolean aPelo() { return aPelo; }
    /** Antes de llevar a los dos a otra parte: que haya suelo. */
    public void levantarCerca(String sala) {
        Sala s = obra.salas.get(sala);
        levantarCerca(new BlockPos(s.x, s.y, s.z));
    }
    /** Lo mismo, junto a un punto del círculo. */
    void levantarEn(double x, double z) { levantar(ChunkPos.asLong(origen.getX() + Mth.floor(x) >> 4, origen.getZ() + Mth.floor(z) >> 4)); }
    /** Se lleva todo lo que ha puesto una escena. */
    void recoger() {
        utileria.forEach(Entity::discard);
        utileria.clear();
        luz = null;
    }

    public void abrir(String puerta) { mover(obra.puertas.get(puerta), true, true); }
    public void cerrar(String puerta) { mover(obra.puertas.get(puerta), false, true); }
    public boolean abierta(String puerta) { return abiertas.get(puerta); }
    public void cita(Cita c) { citar(c); }
    public void dar(Hermano h, Faena f) { faena(h, f); }
    /** No hay ninguna conversación en marcha. */
    boolean callados() { return voces.calladas(); }
    public void hablar(String... frases) { voces.decir(q -> {}, frases); }
    /** Desde ahora se vuelve a ese sitio al caer: lo pide lo que se los lleva lejos. */
    void puntoEn(Vec3 p, float giro) {
        for (Hermano x : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) puntoEn(x, alLado(p, giro, x == Hermano.SEPULTURERO ? -0.9 : 0.9), giro);
    }
    /** Lo mismo, pero solo para uno. */
    void puntoEn(Hermano x, Vec3 p, float giro) {
        puntos.put(x, p);
        giros.put(x, giro);
    }
    /** Trae enemigos de más a la pelea en marcha. */
    public void refuerzo(net.minecraft.world.entity.EntityType<? extends EnemigoAbismo> tipo, Vec3 local) { aparecer(tipo, local); }

    /** Para las pruebas: da por hecho lo de la zona hasta esa mecánica de Java, y la empieza. */
    public boolean saltarAJava(String nombre) {
        List<Orden> l = zonaActual().ordenes;
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i).tipo() != Orden.Tipo.JAVA || !l.get(i).nombre().equals(nombre)) continue;
            reiniciarZona();
            for (Orden o : l.subList(0, i)) if (o.tipo() == Orden.Tipo.ABRIR) o.claves().forEach(this::abrir);
            principal.i = i;
            return true;
        }
        return false;
    }

    // --- Saltar cuando se atascan ----------------------------------------------------------------

    boolean rindiendo() { return rindiendo; }
    /** La frase que suena por el camino, o null. */
    public String diciendo() { return voces.ahora(); }
    @Override protected int ultima() { return obra.zonas.size() - 1; }
    /** Esperando a que acaben de decirse lo que se han saltado. */
    boolean oyendo() { return tregua > 0 || !porOir.isEmpty(); }
    /** Lo siguiente es algo que hay que ver. */
    boolean enHistoria() { return principal.actual() != null && para(principal.actual()); }
    /** Lo que nadie debe perderse de esa zona, tal como han decidido las cosas. */
    List<String> frases(boolean charlas) {
        List<String> l = new java.util.ArrayList<>();
        if (charlas) for (Zona.Charla c : zonaActual().charlas) if (c.si().stream().allMatch(s -> s.vale(progreso))) l.addAll(c.frases());
        apuntar(zonaActual().ordenes, null, l);
        return l;
    }
    List<String> escenas() { return zonaActual().ordenes.stream().filter(o -> o.tipo() == Orden.Tipo.CITA).map(Orden::nombre).toList(); }

    private static boolean historia(Orden o) {
        return switch (o.tipo()) {
            case PELEA -> o.claves().stream().anyMatch(k -> Ganchos.accion(o.nodo(), k.split(" ")[0]).get().historia());
            case JAVA -> Ganchos.accion(o.nodo(), o.nombre()).get().historia();
            default -> false;
        };
    }

    /** Lo que no se puede pasar de largo: una escena, un jefe, algo que hay que oír sobre la marcha o la salida, que ya es otro círculo. */
    private boolean para(Orden o) { return o.tipo() == Orden.Tipo.CITA || o.tipo() == Orden.Tipo.SALIDA || o.si().vale(progreso) && historia(o); }

    @Override
    public Salto saltar(List<ServerPlayer> todos) {
        if (pelea && historia(principal.actual())) {
            rindiendo = true;
            alLadoDelRendido(todos);
            return Salto.JEFE;
        }
        List<Orden> l = zonaActual().ordenes;
        int desde = principal.i, k = desde;
        while (k < l.size() && !para(l.get(k))) k++;
        if (k == l.size() && zona() >= ultima()) return Salto.NADA;
        List<String> frases = voces.resto();
        // lo que se dice de paso en las salas que ya quedan atrás, también en la primera
        BlockPos sale = zonaActual().punto;
        for (Sala s : obra.salas.values()) {
            if (k == 0 || !s.dentro(sale.getX(), sale.getZ()) && l.subList(0, k).stream().noneMatch(o -> o.sala() == s)) continue;
            for (Zona.Charla c : zonaActual().charlas) if (s.dentro(c.donde().getX(), c.donde().getZ())) apuntar(c, frases);
        }
        for (int i = desde; i < k; i++) apuntar(l.get(i), i == desde ? principal : null, frases);
        if (k == l.size()) {
            for (Zona.Charla c : zonaActual().charlas) apuntar(c, frases);
            alInstante(l, principal.empezada ? desde + 1 : desde, k, todos);
            porOir = List.of();
            avanzar(zona() + 1, todos, null);
            reiniciarZona();
        } else {
            porOir = List.of();
            reiniciarZona();
            pararse(l, k, todos);
        }
        porOir = List.copyOf(frases);
        voces.decir(q -> {}, frases.toArray(String[]::new));
        tregua = TREGUA;
        return Salto.LLEVAR;
    }

    private void apuntar(Zona.Charla c, List<String> frases) {
        String clave = "charla." + c.frases().get(0);
        if (progreso.vista(clave) || !c.si().stream().allMatch(s -> s.vale(progreso))) return;
        progreso.oir(clave);
        frases.addAll(c.frases());
    }

    /** Lo que se dice en esa orden y no se ha dicho aún. {@code h}: por dónde van, si ya está en marcha. */
    private void apuntar(Orden o, Hilo h, List<String> frases) {
        if (o.tipo() == Orden.Tipo.HABLAR && (h == null || !h.empezada) && o.si().vale(progreso)) frases.addAll(o.claves());
        if (o.tipo() != Orden.Tipo.SEPARADOS) return;
        boolean en = h != null && h.a != null;
        apuntar(o.sepulturero(), en ? h.a : null, frases);
        apuntar(o.campanero(), en ? h.b : null, frases);
    }

    private void apuntar(List<Orden> l, Hilo h, List<String> frases) {
        for (int i = h == null ? 0 : h.i; i < l.size(); i++) apuntar(l.get(i), h != null && i == h.i ? h : null, frases);
    }

    /** Lo que se hace de golpe y tiene consecuencias, o deja a alguien puesto para la escena siguiente. */
    private void alInstante(List<Orden> l, int desde, int hasta, List<ServerPlayer> todos) {
        for (Orden o : l.subList(Math.min(desde, hasta), hasta)) {
            if (o.tipo() != Orden.Tipo.JAVA || !Ganchos.accion(o.nodo(), o.nombre()).get().alInstante()) continue;
            Ganchos.Accion a = accion(o, o.claves());
            a.tick(this, todos);
            a.acabar(this);
        }
    }

    /** Deja la zona como si se hubiera hecho todo hasta esa orden, y a cada uno donde le toca. */
    private void pararse(List<Orden> l, int k, List<ServerPlayer> todos) {
        List<Orden> antes = l.subList(0, k);
        Set<String> abre = new java.util.HashSet<>(estados.get(zona()));
        Recorrido.aplicar(antes, abre);
        ponerPuertas(abre);
        principal.i = k;
        int ultimaCita = 0;
        for (int i = 0; i < k; i++) {
            Orden o = l.get(i);
            if (o.tipo() == Orden.Tipo.CITA) ultimaCita = i + 1;
            if (o.tipo() == Orden.Tipo.TOCAR && o.claves().get(1) != null) repiten.put(obra.campanas.get(o.nombre()), o);
        }
        alInstante(l, ultimaCita, k, todos);
        puntoEn(centro(zonaActual().punto), zonaActual().giro);
        for (Orden o : antes) andar(o, null);
        Orden o = l.get(k);
        if (o.tipo() == Orden.Tipo.PELEA) entrar(o.sala(), null);
        else if (o.tipo() == Orden.Tipo.SALIDA || o.tipo() == Orden.Tipo.CITA && o.n() != Orden.APARTE) situar(o.donde(), null);
        for (Vec3 p : puntos.values()) levantarCerca(BlockPos.containing(p).subtract(origen));
    }

    /** Dónde los habría dejado esa orden. {@code solo}: null, a los dos. */
    private void andar(Orden o, Hermano solo) {
        switch (o.tipo()) {
            case PUNTO -> {
                for (Hermano x : quienes(solo)) giros.put(x, (float) o.n());
                situar(o.donde(), solo);
            }
            case LLEGAR -> { if (o.donde() != null) situar(o.donde(), solo); else entrar(o.sala(), solo); }
            case PELEA -> entrar(o.sala(), solo);
            case CITA -> { if (o.n() != Orden.APARTE) situar(o.donde(), solo); }
            case JAVA -> {
                if (!Ganchos.accion(o.nodo(), o.nombre()).get().lleva()) return;
                List<String> d = o.claves();
                int n = d.size();
                situar(BlockPos.containing(en(d.get(n - 3), Integer.parseInt(d.get(n - 2)), 0, Integer.parseInt(d.get(n - 1)))).subtract(origen), solo);
            }
            case SEPARADOS -> {
                for (Orden q : o.sepulturero()) andar(q, Hermano.SEPULTURERO);
                for (Orden q : o.campanero()) andar(q, Hermano.CAMPANERO);
            }
            default -> { }
        }
    }

    private static List<Hermano> quienes(Hermano solo) { return solo == null ? List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO) : List.of(solo); }

    /** Uno a cada lado, si cabe. */
    private void situar(BlockPos p, Hermano solo) {
        for (Hermano x : quienes(solo)) {
            float giro = giros.getOrDefault(x, (float) zonaActual().giro);
            Vec3 a = alLado(centro(p), giro, solo != null ? 0 : x == Hermano.SEPULTURERO ? -0.9 : 0.9);
            BlockPos b = BlockPos.containing(a).subtract(origen);
            boolean cabe = Lienzo.alto(obra.lienzo.en(b.getX(), b.getY() - 1, b.getZ())) > 0 && Lienzo.alto(obra.lienzo.en(b.getX(), b.getY(), b.getZ())) == 0
                    && Lienzo.alto(obra.lienzo.en(b.getX(), b.getY() + 1, b.getZ())) == 0;
            puntoEn(x, cabe ? a : centro(p), giro);
        }
    }

    /** A esa sala, por el lado por el que se llega; si ya estaban en ella, donde estaban. */
    private void entrar(Sala s, Hermano solo) {
        for (Hermano x : quienes(solo)) {
            Vec3 p = puntos.get(x).subtract(origen.getX(), origen.getY(), origen.getZ());
            if (s.contiene(p.x, p.y, p.z) && s.borde(Mth.floor(p.x), Mth.floor(p.z)) < -1) continue;
            BlockPos mejor = null;
            for (long c : s.claros) {
                BlockPos b = BlockPos.of(c);
                if (s.borde(b.getX(), b.getZ()) < -1 && (mejor == null || b.distToCenterSqr(p) < mejor.distToCenterSqr(p))) mejor = b;
            }
            if (mejor != null) situar(mejor, x);
        }
    }

    /** Ya solo falta pulsar los dos junto a él: si no podían llegar, se les acerca. */
    private void alLadoDelRendido(List<ServerPlayer> todos) {
        for (EnemigoAbismo e : enemigos) {
            if (e.accion() != EnemigoAbismo.Accion.RENDIDO || e instanceof com.nueveabismos.entidad.JefeVarios v && v.esCopia()) continue;
            Vec3 p = Reglas.Desprendimiento.claro(this, e.position());
            for (ServerPlayer j : todos) {
                j.teleportTo(mundo, p.x, p.y, p.z, Efecto.hacia(p, e.position()), 0);
                j.resetFallDistance();
            }
            return;
        }
    }

    // --- Lo que pregunta la partida ------------------------------------------------------------

    @Override public Ambiente ambiente() { return luz != null ? luz : zonaActual().ambiente; }
    @Override public boolean segundasArmas() { return zonaActual().segundas; }
    @Override public boolean segundaDe(Hermano h) { return zonaActual().segundas || h == Hermano.SEPULTURERO && zonaActual().farol; }
    @Override protected int inicio(int zona) { return obra.zonas.get(zona).punto.getZ(); }
    @Override public Vec3 puntoDeControl(int lado) { return alLado(centro(zonaActual().punto), zonaActual().giro, lado * 0.9); }

    private static Vec3 suma(Vec3 v, BlockPos o) { return v.add(o.getX(), o.getY(), o.getZ()); }
    private Vec3 centro(BlockPos p) { return suma(new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5), origen); }
    /** A la derecha o a la izquierda de quien mira hacia ese giro. */
    private static Vec3 alLado(Vec3 p, float giro, double lado) {
        float r = giro * Mth.DEG_TO_RAD;
        return p.add(-Mth.cos(r) * lado, 0, -Mth.sin(r) * lado);
    }

    @Override
    protected Vec3 puntoDeControl(ServerPlayer j) {
        Vec3 p = puntos.get(Hermano.de(j));
        return p != null ? p : super.puntoDeControl(j);
    }

    @Override protected float giroDeControl(ServerPlayer j) { return giros.getOrDefault(Hermano.de(j), (float) zonaActual().giro); }

    /** Se ha caído del camino: bajo él no queda nada en que caer, o lo ha atravesado. */
    @Override
    public boolean fuera(ServerPlayer j) {
        if (j.onGround()) pisado.put(j.getUUID(), j.getY());
        double y = j.getY() - origen.getY(), ultimo = pisado.getOrDefault(j.getUUID(), j.getY()) - origen.getY();
        int bajo = suelos.bajo(j.getBlockX() - origen.getX(), j.getBlockZ() - origen.getZ());
        // lo que cuelga muy por encima de donde pisó no es su suelo: la roca de las raíces, sobre el vacío
        boolean si = bajo == Integer.MAX_VALUE || bajo > ultimo + 4 ? y < ultimo - CAIDA : y < bajo - 5;
        // mientras se vacía, nadie se ahoga: baja con ella
        si |= desagua.isEmpty() && obra.lienzo.honda(j.getBlockX() - origen.getX(), j.getBlockY() - origen.getY(), j.getBlockZ() - origen.getZ());
        // al volver arriba o abajo se empieza a contar de nuevo
        if (si) pisado.remove(j.getUUID());
        return si;
    }

    @Override protected boolean enFirme(ServerPlayer j) { return j.getY() > pisado.getOrDefault(j.getUUID(), j.getY()) - 1.5; }

    @Override
    protected boolean seCae(Entity e) {
        Orden o = principal.actual();
        if (o == null || o.sala() == null) return false;
        // hay peleas que siguen en otra sala, más abajo
        int suyo = suelos.bajo(e.getBlockX() - origen.getX(), e.getBlockZ() - origen.getZ());
        return e.getY() < origen.getY() + Math.min(suyo, o.sala().bajo()) - 4;
    }

    // --- Construcción ----------------------------------------------------------------------

    @Override public void construir() { reiniciarZona(); }

    /** Lo de alrededor de un sitio, ya mismo. */
    private void levantarCerca(BlockPos p) {
        int cx = origen.getX() + p.getX() >> 4, cz = origen.getZ() + p.getZ() >> 4;
        for (int x = -CERCA; x <= CERCA; x++) for (int z = -CERCA; z <= CERCA; z++) levantar(ChunkPos.asLong(cx + x, cz + z));
    }

    private void levantar(long trozo) {
        LongArrayList l = pendientes.remove(trozo);
        if (l != null) for (long p : l) super.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), obra.lienzo.en(p));
    }

    /** El resto, poco a poco y empezando por lo más cercano a quien juega. */
    private void seguirObra(List<ServerPlayer> todos) {
        long fin = System.nanoTime() + POR_TICK;
        while (!pendientes.isEmpty() && System.nanoTime() < fin) {
            long mejor = 0;
            double nota = Double.MAX_VALUE;
            for (long t : pendientes.keySet()) for (ServerPlayer j : todos) {
                double d = Mth.square(ChunkPos.getX(t) - j.chunkPosition().x) + Mth.square(ChunkPos.getZ(t) - j.chunkPosition().z);
                if (d < nota) {
                    nota = d;
                    mejor = t;
                }
            }
            if (nota > LEJOS * LEJOS) return;
            levantar(mejor);
        }
    }

    /** Donde se está peleando. */
    Sala campo() { return principal.actual().sala(); }
    RandomSource azar() { return azar; }

    /** Mientras se construye un círculo puede no tener todavía ninguna. */
    public boolean conPeleas() { return obra.zonas.stream().anyMatch(z -> z.ordenes.stream().anyMatch(o -> o.tipo() == Orden.Tipo.PELEA)); }

    /** Ya está todo lo que se puede ver desde donde están. */
    public boolean levantado() {
        return pendientes.keySet().longStream().noneMatch(t -> jugadores.get().stream()
                .anyMatch(j -> Mth.square(ChunkPos.getX(t) - j.chunkPosition().x) + Mth.square(ChunkPos.getZ(t) - j.chunkPosition().z) <= LEJOS * LEJOS));
    }

    @Override
    protected void bloque(int x, int y, int z, net.minecraft.world.level.block.state.BlockState s) {
        obra.lienzo.poner(x, y, z, s);
        if (!pendientes.containsKey(Lienzo.trozo(origen, x, z))) super.bloque(x, y, z, s);
    }

    private void mover(Puerta p, boolean abierta, boolean suena) {
        if (abierta == abiertas.getOrDefault(p.id, !abierta)) return;
        abiertas.put(p.id, abierta);
        if (p.tipo == Puerta.Tipo.AGUA && abierta && suena) {
            // el último, el de más arriba: así se quitan por el final
            for (int i = p.celdas.size() - 1; i >= 0; i--) desagua.add(p.celdas.getLong(i));
            porTick = Math.max(1, desagua.size() / DESAGUE);
        } else p.cada(abierta, (c, s) -> bloque(BlockPos.getX(c), BlockPos.getY(c), BlockPos.getZ(c), s));
        if (!suena) return;
        long c = p.celdas.getLong(p.celdas.size() / 2);
        SoundEvent s = switch (p.tipo) {
            case REJA -> abierta ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE;
            case ZARZA -> abierta ? SoundEvents.FIRECHARGE_USE : SoundEvents.VINE_PLACE;
            case ROCA -> SoundEvents.DEEPSLATE_BREAK;
            case ATAUDES, CAJONES -> SoundEvents.BARREL_OPEN;
            case SEBO -> SoundEvents.HONEY_BLOCK_BREAK;
            case DIENTES -> SoundEvents.BONE_BLOCK_BREAK;
            case CARNE -> SoundEvents.SLIME_BLOCK_BREAK;
            case PUENTE -> abierta ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE;
            case TABLERO -> SoundEvents.WOOD_PLACE;
            case ORO -> SoundEvents.NETHERITE_BLOCK_BREAK;
            case MURO, COLUMNA -> SoundEvents.DEEPSLATE_BREAK;
            case CERA -> SoundEvents.HONEY_BLOCK_BREAK;
            case CUAJO -> SoundEvents.FIRE_EXTINGUISH;
            case RAMA -> SoundEvents.ROOTS_BREAK;
            case TELON -> SoundEvents.WOOL_BREAK;
            case DECORADO -> SoundEvents.PAINTING_PLACE;
            case CRISTAL, HIELO -> SoundEvents.GLASS_BREAK;
            case FILA -> SoundEvents.ARMOR_EQUIP_CHAIN.value();
            case MADERA -> abierta ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE;
            case SELLO -> SoundEvents.BEACON_DEACTIVATE;
            case AGUA -> SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE;
        };
        sonido(BlockPos.getX(c), BlockPos.getY(c), BlockPos.getZ(c), s, 1.6F, p.tipo == Puerta.Tipo.PUENTE ? 0.8F : 0.5F);
    }

    // --- Zonas -----------------------------------------------------------------------------

    @Override
    public void reiniciarZona() {
        principal.soltar();
        limpiarPelea();
        recoger();
        compania.quitar();
        paisaje.quitar();
        forzada = rindiendo = false;
        aPelo(false);
        tregua = 0;
        principal = new Hilo(zonaActual().ordenes, null);
        // lo que se quedó a medias: el agua acaba de irse y la columna vuelve a su sitio
        while (!desagua.isEmpty()) desaguar();
        for (Columna.Caida k : cayendo.keySet()) {
            k.quitar();
            abiertas.remove(k.puerta.id);
        }
        cayendo.clear();
        tendidos.clear();
        repiten.clear();
        puntos.clear();
        giros.clear();
        pisado.clear();
        ponerPuertas(estados.get(zona()));
        levantarCerca(zonaActual().punto);
        // si se cortan antes de acabar de oírlo, otra vez
        voces.decir(q -> {}, porOir.toArray(String[]::new));
    }

    private void ponerPuertas(Set<String> abre) {
        for (Puerta p : obra.puertas.values()) mover(p, abre.contains(p.id), false);
        obra.braseros.forEach((n, p) -> brasero(p, abre.contains(n)));
        obra.palancas.forEach((n, p) -> tirada(p, abre.contains(n)));
    }

    void brasero(BlockPos p, boolean arde) {
        bloque(p.getX(), p.getY(), p.getZ(), Registros.BRASERO.get().defaultBlockState().setValue(Brasero.ENCENDIDO, arde));
    }

    @Override
    protected void avanzarZona(List<ServerPlayer> todos) {
        seguirObra(todos);
        paisaje.tick(this, zonaActual().viaje);
        puentes();
        caer();
        if (tregua > 0) tregua--;
        if (!porOir.isEmpty() && voces.calladas()) porOir = List.of();
        if (reloj % 10 == 0 && porOir.isEmpty()) charlas(todos);
        if (!juntos(todos)) return;
        var quien = zonaActual().compania;
        compania.seguir(this, quien != null && progreso.vista(quien.desde()) && principal.a == null ? quien.quien() : null, todos);
        if (tregua > 0 || !porOir.isEmpty()) return;
        principal.tick(todos);
        avisar(todos);
        if (!principal.acabado() || zona() + 1 >= obra.zonas.size()) return;
        avanzar(zona() + 1, todos, null);
        // las puertas se quedan como estén: solo cambian si hay que volver a este punto
        principal = new Hilo(zonaActual().ordenes, null);
        repiten.clear();
        puntos.clear();
        giros.clear();
        levantarCerca(zonaActual().punto);
    }

    /** Lo que una mecánica quiere que se lea cambia en el acto, sin esperar a que toque repetir la pista. */
    private void avisar(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            Hermano h = Hermano.de(j);
            Hilo q = principal.de(h);
            String s = q == null || q.accion == null ? null : q.accion.aviso(this, h);
            if (java.util.Objects.equals(s, avisos.put(h, s)) || s == null || Caidos.caido(j)) continue;
            j.displayClientMessage(pista(j, todos), true);
        }
    }

    /** Sigue lo que se está viniendo abajo, y el agua que se va. */
    private void caer() {
        if (!desagua.isEmpty()) desaguar();
        for (Columna.Caida k : List.copyOf(cayendo.keySet())) {
            if (!k.tick(this)) continue;
            k.quitar();
            mover(k.puerta, true, false);
            cayendo.remove(k).run();
        }
    }

    private void desaguar() {
        for (int i = 0; i < porTick && !desagua.isEmpty(); i++) {
            long p = desagua.removeLong(desagua.size() - 1);
            bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        }
    }

    /** Echa abajo un muro o una columna; {@code luego}, cuando ya esté en el suelo. */
    public void derribar(String cual, Runnable luego) {
        Puerta p = obra.puertas.get(cual);
        if (abierta(cual) || cayendo.keySet().stream().anyMatch(k -> k.puerta == p)) return;
        if (p.columna != null) {
            cayendo.put(new Columna.Caida(this, p), luego);
            return;
        }
        for (int i = 0; i < p.celdas.size(); i += 3) {
            Vec3 v = centro(BlockPos.of(p.celdas.getLong(i)));
            mundo.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, p.bloque(false)), v.x, v.y + 0.5, v.z, 14, 0.4, 0.4, 0.4, 0.2);
        }
        Efecto.en(mundo, Efecto.Clase.PISOTON, centro(BlockPos.of(p.celdas.getLong(0))), 1);
        mover(p, true, true);
        luego.run();
    }

    private void puentes() {
        for (Puerta p : List.copyOf(tendidos.keySet())) {
            int queda = tendidos.merge(p, -1, Integer::sum);
            long c = p.celdas.getLong(p.celdas.size() / 2);
            if (queda <= 0) {
                tendidos.remove(p);
                mover(p, false, true);
            } else if (queda <= 60 && queda % 15 == 0) sonido(BlockPos.getX(c), BlockPos.getY(c), BlockPos.getZ(c), SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.6F);
        }
    }

    private void charlas(List<ServerPlayer> todos) {
        if (!voces.calladas()) return;
        for (Zona.Charla c : zonaActual().charlas) {
            Vec3 p = centro(c.donde());
            if (progreso.vista("charla." + c.frases().get(0)) || !c.si().stream().allMatch(s -> s.vale(progreso)) || !todos.stream().allMatch(j -> j.position().distanceTo(p) <= c.radio())) continue;
            progreso.oir("charla." + c.frases().get(0));
            hablar(c.frases().toArray(String[]::new));
            return;
        }
    }

    // --- Órdenes ---------------------------------------------------------------------------

    private void empezar(Orden o, Hilo h, List<ServerPlayer> todos) {
        if (!forzada && !o.si().vale(progreso)) {
            h.hecha = true;
            return;
        }
        forzada = false;
        switch (o.tipo()) {
            case TITULO -> titulo(todos, o.nombre());
            case HABLAR -> hablar(o.claves().toArray(String[]::new));
            case ABRIR -> o.claves().forEach(this::abrir);
            case CERRAR -> o.claves().forEach(this::cerrar);
            case PUNTO -> {
                for (Hermano x : h.quienes()) {
                    puntos.put(x, alLado(centro(o.donde()), o.n(), h.solo != null ? 0 : x == Hermano.SEPULTURERO ? -0.9 : 0.9));
                    giros.put(x, (float) o.n());
                }
            }
            case PELEA -> {
                if (!o.claves().isEmpty()) h.accion = Reglas.juntas(this, o);
                empezarPelea(null);
            }
            case TAREA -> {
                for (Hermano x : h.quienes()) faena(x, new Faena(centro(o.donde()), Orden.RADIO_TAREA, o.boton(), Component.translatable("faena.nueveabismos." + o.nombre()), true, j -> pulsada(o, h, j)));
            }
            case TOCAR -> { if (o.claves().get(1) != null) repiten.put(obra.campanas.get(o.nombre()), o); }
            case CITA -> {
                var escena = Ganchos.escena(o.nodo(), o.nombre());
                Cita c = Cita.en(centro(o.donde()), () -> escena.apply(this), () -> {
                    recoger();
                    h.hecha = true;
                });
                citar(o.n() > 0 ? c.sinAviso() : c);
            }
            case JAVA -> h.accion = accion(o, o.claves());
            case SEPARADOS -> {
                h.a = new Hilo(o.sepulturero(), Hermano.SEPULTURERO);
                h.b = new Hilo(o.campanero(), Hermano.CAMPANERO);
            }
            default -> { }
        }
    }

    private Ganchos.Accion accion(Orden o, List<String> datos) {
        Ganchos.Accion a = Ganchos.accion(o.nodo(), o.nombre()).get();
        a.empezar(this, datos);
        return a;
    }

    private void pulsada(Orden o, Hilo h, ServerPlayer j) {
        if (h.actual() != o || h.reloj < 0) return;
        Hermano x = Hermano.de(j);
        int antes = h.veces.getOrDefault(x, 0);
        Integer ultima = ultimas.put(x, reloj);
        if (ultima != null && reloj - ultima < ENTRE_TOQUES) {
            ultimas.put(x, ultima);
            return;
        }
        h.veces.put(x, antes + 1);
        BlockPos p = o.donde();
        sonido(p.getX(), p.getY(), p.getZ(), SoundEvents.CHAIN_PLACE, 1.2F, 0.7F + 0.5F * (antes + 1) / o.n());
        if (antes + 1 >= o.n()) faena(x, null);
    }

    private final Map<Hermano, Integer> ultimas = new EnumMap<>(Hermano.class);

    private boolean cumplida(Orden o, Hilo h, List<ServerPlayer> todos) {
        List<ServerPlayer> suyos = h.solo == null ? todos : todos.stream().filter(j -> Hermano.de(j) == h.solo).toList();
        return switch (o.tipo()) {
            case TITULO, HABLAR, ABRIR, CERRAR, PUNTO -> true;
            case ESCUCHAR -> voces.calladas();
            case PAUSA -> h.reloj > o.n();
            case LLEGAR -> !suyos.isEmpty() && suyos.stream().allMatch(j -> haLlegado(o, j));
            case PELEA, CITA, TOCAR, PRENDER, TIRAR -> {
                if (o.tipo() == Orden.Tipo.TIRAR && h.reloj % 8 == 1) destello(obra.palancas.get(o.nombre()));
                yield false;
            }
            case DERRIBAR -> {
                cediendo(o, h, todos);
                yield false;
            }
            case TAREA -> h.quienes().stream().allMatch(x -> h.veces.getOrDefault(x, 0) >= o.n());
            case PISAR -> {
                boolean si = true;
                for (String l : o.claves()) si &= pisada(suyos, obra.losas.get(l));
                yield si;
            }
            case JAVA -> h.accion.tick(this, suyos);
            case SEPARADOS -> {
                h.a.tick(todos);
                if (h.b != null && !pelea) h.b.tick(todos);
                yield h.a != null && h.a.acabado() && h.b.acabado();
            }
            case SALIDA -> {
                salida(todos, centro(o.donde()), obra.siguiente);
                yield false;
            }
        };
    }

    boolean haLlegado(Orden o, ServerPlayer j) {
        Vec3 p = j.position().subtract(origen.getX(), origen.getY(), origen.getZ());
        if (o.donde() != null) return centro(o.donde()).distanceTo(j.position()) <= o.n();
        return o.sala().contiene(p.x, p.y, p.z) && o.sala().borde(Mth.floor(p.x), Mth.floor(p.z)) < -1;
    }

    private List<Hilo> hilos() { return principal.a == null ? List.of(principal) : List.of(principal.a, principal.b); }

    @Override
    public void campana(BlockPos p) {
        Orden r = repiten.get(p);
        if (r != null) {
            Puerta puente = obra.puertas.get(r.claves().get(1));
            mover(puente, true, true);
            tendidos.put(puente, r.n());
        }
        for (Hilo h : hilos()) if (h.accion != null) h.accion.campana(this, p);
        for (Hilo h : hilos()) {
            Orden o = h.actual();
            if (o == null || o.tipo() != Orden.Tipo.TOCAR || !p.equals(obra.campanas.get(o.nombre()))) continue;
            if (o.claves().get(0) == null || pisada(jugadores.get(), obra.losas.get(o.claves().get(0)))) h.hecha = true;
        }
    }

    @Override
    public void flecha(BlockPos p) {
        for (Hilo h : hilos()) if (h.accion != null) h.accion.flecha(this, p);
        for (Hilo h : hilos()) {
            Orden o = h.actual();
            if (o == null || o.tipo() != Orden.Tipo.PRENDER) continue;
            Puerta z = obra.puertas.get(o.nombre());
            if (p.equals(obra.braseros.get(o.nombre()))) {
                brasero(p, true);
                sonido(p.getX(), p.getY(), p.getZ(), SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
                h.hecha = true;
            } else if (z != null && z.celdas.contains(p.asLong())) {
                Efecto.en(mundo, Efecto.Clase.INCENDIO, centro(p), 6);
                mover(z, true, true);
                h.hecha = true;
            }
        }
    }

    /** Chispas donde hay que dar o de donde hay que tirar, y el tiempo que le queda a una base que cede. */
    private void cediendo(Orden o, Hilo h, List<ServerPlayer> todos) {
        Puerta p = obra.puertas.get(o.nombre());
        BlockPos a = p.columna == null ? null : p.columna.argolla;
        if (h.cede > 0) {
            if (h.reloj % 8 == 1) destello(a);
            if (h.reloj % 14 == 0) {
                Vec3 v = centro(p.columna.base);
                mundo.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, p.bloque(false)), v.x, v.y + 1, v.z, 12, 1.3, 0.8, 1.3, 0.05);
                Reglas.sonar(this, v, SoundEvents.DEEPSLATE_HIT, 1.8F, 0.5F + 0.4F * h.cede / CEDE);
            }
            if (--h.cede > 0) return;
            h.golpes = 0;
            for (ServerPlayer j : todos) Reglas.decir(j, "regla.derribar.asienta");
        } else if (h.reloj % 10 == 1) {
            Vec3 v = centro(p.columna != null ? p.columna.base : BlockPos.of(p.celdas.getLong(p.celdas.size() / 2)));
            for (ServerPlayer j : todos) if (Hermano.de(j) == Hermano.CAMPANERO) mundo.sendParticles(j, net.minecraft.core.particles.ParticleTypes.WAX_ON, true, v.x, v.y + 1, v.z, 8, 1.6, 1, 1.6, 2);
        }
    }

    /** Ticks que le quedan a la base que está cediendo. Lo usan las pruebas. */
    public int cede() { return principal.cede; }

    @Override
    public void mazazo(BlockPos p) {
        for (Hilo h : hilos()) if (h.accion != null) h.accion.mazazo(this, p);
        for (Hilo h : hilos()) {
            Orden o = h.actual();
            if (o == null || o.tipo() != Orden.Tipo.DERRIBAR || h.cede > 0) continue;
            Puerta q = obra.puertas.get(o.nombre());
            if (abierta(q.id) || !q.celdas.contains(p.asLong()) || ++h.golpes < MAZAZOS) continue;
            if (q.columna == null || q.columna.argolla == null) derribar(q.id, () -> h.hecha = true);
            else {
                h.cede = CEDE;
                for (ServerPlayer j : jugadores.get()) Reglas.decir(j, Hermano.de(j) == Hermano.SEPULTURERO ? "regla.derribar.tira" : "regla.derribar.cede", Component.keybind("key.nueveabismos.especial"));
            }
        }
    }

    /** Mueve una palanca, o la devuelve a su sitio. */
    void tirada(BlockPos p, boolean si) { bloque(p.getX(), p.getY(), p.getZ(), Registros.PALANCA.get().defaultBlockState().setValue(com.nueveabismos.juego.Palanca.TIRADA, si)); }

    /** Chispas en la argolla: esa es la que hay que buscar. */
    void destello(BlockPos p) {
        Vec3 v = centro(p).add(0, 1.6, 0);
        for (ServerPlayer j : jugadores.get()) if (Hermano.de(j) == Hermano.SEPULTURERO) mundo.sendParticles(j, net.minecraft.core.particles.ParticleTypes.WAX_ON, true, v.x, v.y, v.z, 5, 0.35, 0.35, 0.35, 3);
    }

    @Override
    public void palanca(BlockPos p) {
        for (Hilo h : hilos()) if (h.accion != null) h.accion.palanca(this, p);
        for (Hilo h : hilos()) {
            Orden o = h.actual();
            if (o == null || o.tipo() != Orden.Tipo.TIRAR || !p.equals(obra.palancas.get(o.nombre()))) continue;
            tirada(p, true);
            h.hecha = true;
        }
        for (Hilo h : hilos()) {
            Orden o = h.actual();
            if (o == null || o.tipo() != Orden.Tipo.DERRIBAR) continue;
            Columna c = obra.puertas.get(o.nombre()).columna;
            if (c == null || !p.equals(c.argolla) || abierta(o.nombre())) continue;
            if (h.cede > 0) {
                h.cede = 0;
                h.golpes = -1000;
                derribar(o.nombre(), () -> h.hecha = true);
            } else for (ServerPlayer j : jugadores.get()) Reglas.decir(j, "regla.derribar.aguanta");
        }
    }

    // --- Peleas ----------------------------------------------------------------------------

    private List<Orden.Oleada> oleadas() { return principal.actual().oleadas(); }

    @Override protected boolean oleadaDura(int numero) { return numero <= oleadas().size() && oleadas().get(numero - 1).dura(); }

    @Override
    protected boolean oleada(int numero) {
        if (numero > oleadas().size()) return false;
        List<BlockPos> usados = new ArrayList<>();
        for (Orden.Grupo g : oleadas().get(numero - 1).grupos()) for (int i = 0; i < g.cuantos(); i++) {
            BlockPos p = g.donde() != null && i == 0 ? g.donde() : sitio(principal.actual().sala(), usados);
            usados.add(p);
            aparecer(g.tipo(), new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5), g.sellado());
        }
        BlockPos p = usados.get(0);
        sonido(p.getX(), p.getY(), p.getZ(), SoundEvents.SOUL_ESCAPE.value(), 2, 0.5F);
        return true;
    }

    /** Ni encima de un hermano ni en la otra punta, y separado de los demás. */
    private BlockPos sitio(Sala s, List<BlockPos> usados) {
        BlockPos mejor = null;
        double nota = -Double.MAX_VALUE;
        for (int k = 0; k < 24 || mejor == null; k++) {
            BlockPos p = BlockPos.of(s.claros.getLong(azar.nextInt(s.claros.size())));
            // una regla de la pelea puede haber puesto algo ahí
            if (k < 200 && !obra.lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) continue;
            double cerca = 99, junto = 99;
            for (ServerPlayer j : jugadores.get()) cerca = Math.min(cerca, centro(p).distanceTo(j.position()));
            for (BlockPos u : usados) junto = Math.min(junto, Math.sqrt(u.distSqr(p)));
            double n = Math.min(junto, 4) * 2 - (cerca < 6 ? (6 - cerca) * 6 : cerca > 14 ? cerca - 14 : 0);
            // a una sala en marcha se sube por la borda
            if (zonaActual().viaje == s) n -= (s.ancho - Math.abs(p.getX() - s.x)) * 1.5;
            if (n > nota) {
                nota = n;
                mejor = p;
            }
        }
        return mejor;
    }

    @Override protected void durantePelea(List<ServerPlayer> todos) {
        seguirObra(todos);
        compania.apartar(this, todos);
        caer();
        paisaje.tick(this, zonaActual().viaje);
        if (principal.accion != null) principal.accion.tick(this, todos);
        // los que salen antes que el jefe, o los que quedan cuando ya no está
        if (rindiendo && enemigos.stream().noneMatch(e -> e instanceof com.nueveabismos.entidad.Jefe && e.isAlive())) enemigos.forEach(Entity::discard);
    }

    @Override protected void peleaGanada(List<ServerPlayer> todos) {
        rindiendo = false;
        principal.hecha = true;
    }

    // --- Textos ----------------------------------------------------------------------------

    @Override
    protected Component pista(ServerPlayer j, List<ServerPlayer> todos) {
        if (!juntos(todos)) return texto("solo");
        if (tregua > 0 || !porOir.isEmpty()) return null;
        Hilo h = principal.de(Hermano.de(j));
        Orden o = h.actual();
        if (o == null) return h == principal ? null : texto("espera");
        if (o.tipo() == Orden.Tipo.LLEGAR && haLlegado(o, j)) return h.solo == null ? texto("espera") : null;
        if (o.tipo() == Orden.Tipo.TAREA && h.solo == null && h.veces.getOrDefault(Hermano.de(j), 0) >= o.n()) return texto("espera");
        String p = h.accion == null ? null : h.accion.aviso(this, Hermano.de(j));
        if (p == null) p = o.pistas().get(Hermano.de(j));
        if (p == null) return o.tipo() == Orden.Tipo.SALIDA ? texto("salida") : null;
        return Component.translatable("pista.nueveabismos." + p, Component.keybind("key.nueveabismos.especial"));
    }

    // --- Para las pruebas --------------------------------------------------------------------

    /** Zona en la que está esa pelea, o -1. Vale el nombre de la sala o, si en ella hay varias, el de una de sus reglas de Java. */
    public int zonaDePelea(String sala) {
        for (int z = 0; z < obra.zonas.size(); z++) if (pelea(z, sala) >= 0) return z;
        return -1;
    }

    /** Zona en la que se cita para esa escena, o -1. */
    public int zonaDeCita(String escena) {
        for (int z = 0; z < obra.zonas.size(); z++) if (cita(z, escena) >= 0) return z;
        return -1;
    }

    private int cita(int zona, String escena) {
        List<Orden> l = obra.zonas.get(zona).ordenes;
        for (int i = 0; i < l.size(); i++) if (l.get(i).tipo() == Orden.Tipo.CITA && l.get(i).nombre().equals(escena)) return i;
        return -1;
    }

    /** Se salta lo que haya antes de esa cita de la zona actual, y dice dónde es. */
    public Vec3 saltarACita(String escena) {
        principal.soltar();
        principal.empezada = principal.hecha = false;
        principal.i = cita(zona(), escena);
        levantarCerca(principal.actual().donde());
        return centro(principal.actual().donde());
    }

    private int pelea(int zona, String sala) {
        List<Orden> l = obra.zonas.get(zona).ordenes;
        for (int i = 0; i < l.size(); i++) if (l.get(i).tipo() == Orden.Tipo.PELEA && (l.get(i).sala().id.equals(sala) || l.get(i).claves().stream().anyMatch(k -> k.equals(sala) || k.startsWith(sala + " ")))) return i;
        return -1;
    }

    /** Se salta lo que haya antes de esa pelea de la zona actual. */
    public void saltarAPelea(String sala) {
        principal.soltar();
        principal.empezada = principal.hecha = false;
        principal.i = pelea(zona(), sala);
        forzada = true;
    }

    /** Lo que venga después de esa pelea de la zona actual, como si ya la hubieran ganado. */
    public void darPorGanada(String sala) {
        saltarAPelea(sala);
        principal.i++;
        forzada = false;
    }

    /** Lo que tiene que hacer ahora ese hermano, o null si ya ha acabado lo suyo. */
    Orden pendiente(Hermano h) { return principal.de(h).actual(); }
    Vec3 metaDeJava(Hermano h) {
        Ganchos.Accion a = principal.de(h).accion;
        return a == null ? null : a.meta(this, h);
    }
    com.nueveabismos.combate.Arma armaDeJava(Hermano h) {
        Ganchos.Accion a = principal.de(h).accion;
        return a == null ? null : a.empuna(h);
    }
    List<EnemigoAbismo> enemigosDeJava(Hermano h) {
        Ganchos.Accion a = principal.de(h).accion;
        return a == null ? List.of() : a.suyos();
    }
    BlockPos campanaDeJava(Hermano h) {
        Ganchos.Accion a = principal.de(h).accion;
        return a == null ? null : a.toca(this);
    }
    BlockPos palancaDeJava(Hermano h) {
        Ganchos.Accion a = principal.de(h).accion;
        return a == null ? null : a.pide(this);
    }
    /** La flecha o el mazazo que pide ahora una acción, dados por David. */
    void imitarDeJava(ServerPlayer j) {
        Hermano h = Hermano.de(j);
        Ganchos.Accion a = principal.de(h).accion;
        if (a != null) a.imitar(this, j);
        if (a == null || h != Hermano.CAMPANERO) return;
        BlockPos prende = a.prende(this), golpea = a.golpea(this);
        if (prende != null) flecha(prende);
        if (golpea != null) mazazo(golpea);
    }
    /** La mecánica en marcha, si es de esa clase. */
    public <A extends Ganchos.Accion> A mecanica(Class<A> cual) { return principal.accion == null ? null : principal.accion.busca(cual); }
    int palancaQueda() { return principal.accion == null ? 0 : principal.accion.queda(); }
    public BlockPos campanaDe(String nombre) { return obra.campanas.get(nombre); }
    /** Dónde está esa palanca, y si ya no se puede tirar de ella. */
    public BlockPos palancaDe(String nombre) { return obra.palancas.get(nombre); }
    public boolean palancaTirada(String nombre) { return !com.nueveabismos.combate.Combate.tirable(mundo.getBlockState(palancaDe(nombre).offset(origen))); }
    Obra obra() { return obra; }
}
