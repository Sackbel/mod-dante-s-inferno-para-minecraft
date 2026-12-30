package com.nueveabismos.juego;

import com.nueveabismos.Registros;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Bendicion;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Jefe;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.escena.Voces;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Base de los niveles: un camino recto hacia +Z sobre el vacío, dividido en zonas que son puntos de control.
 * Las coordenadas son relativas al origen; se camina sobre y = 0.
 */
public abstract class Mapa {
    /** Hueco que se cierra con una reja. */
    public interface Hueco { int[] c(); }

    /** Qué ha pasado al pedir saltar: hay que llevar a los dos al punto, ya está hecho sin moverlos, el jefe se rinde, están hablando o no hay nada que saltar. */
    public enum Salto { LLEVAR, HECHO, JEFE, OIR, NADA }

    protected final ServerLevel mundo;
    protected final BlockPos origen;
    protected final Progreso progreso;
    protected final Supplier<List<ServerPlayer>> jugadores;
    protected final RandomSource azar = RandomSource.create(9);
    protected final List<EnemigoAbismo> enemigos = new ArrayList<>();
    /** Enemigos vivos a la vez, para que siempre vaya fluido y se entienda la pelea. Los demás esperan bajo tierra. */
    public static final int TOPE_VIVOS = 8, TOPE_VIVOS_HONDOS = 16, TOPE_PESADOS = 2;
    private static final int ENTRE_ENEMIGOS = 5, RESPIRO = 20, RESPIRO_LARGO = 55;
    private record Pendiente(EntityType<? extends EnemigoAbismo> tipo, Vec3 donde, boolean sellado) {}
    private final List<Pendiente> bajoTierra = new ArrayList<>();
    protected int reloj, oleada;
    protected boolean pelea;
    private int espera, salida, ultimaOleada;
    /** Escena que espera a los dos, en el camino o en plena pelea con un jefe. */
    private Cita cita;
    /** Lo que cada hermano puede hacer ahora mismo, y lo que se dice por el camino. */
    private final Map<Hermano, Faena> faenas = new EnumMap<>(Hermano.class);
    protected final Voces voces = new Voces();
    public static final double ALCANCE_ALTAR = 3;
    private static final double AVISO_ALTAR = 14;
    private final List<BlockPos> altares = new ArrayList<>();

    protected Mapa(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores) {
        this.mundo = mundo;
        this.origen = origen;
        this.progreso = progreso;
        this.jugadores = jugadores;
    }

    public abstract void construir();
    /** Deja la zona actual como recién alcanzada. */
    public abstract void reiniciarZona();
    /** La última zona, de la que solo se sale andando. */
    protected abstract int ultima();
    /** Se han atascado: hasta el siguiente punto de control o, si antes hay algo que ver, hasta ello. */
    public Salto saltar(List<ServerPlayer> todos) {
        if (zona() >= ultima()) return Salto.NADA;
        avanzar(zona() + 1, todos, null);
        reiniciarZona();
        return Salto.LLEVAR;
    }
    protected abstract void avanzarZona(List<ServerPlayer> todos);
    /** Crea la oleada pedida, o devuelve false si ya no quedan. */
    protected abstract boolean oleada(int numero);
    /** Cuántos puede haber en pie a la vez en este nivel. */
    public int topeVivos() { return TOPE_VIVOS; }
    /** Las duras no se encadenan: se espera a que caigan todos y hay un respiro antes. */
    protected boolean oleadaDura(int numero) { return false; }
    protected abstract void peleaGanada(List<ServerPlayer> todos);
    /** Indicación para ese jugador, o null. */
    protected abstract Component pista(ServerPlayer j, List<ServerPlayer> todos);
    protected abstract int inicio(int zona);
    /** Si a estas alturas cada hermano ya debe tener su segunda arma. */
    public boolean segundasArmas() { return false; }
    /** Puede que uno la tenga antes que el otro. */
    public boolean segundaDe(Hermano h) { return segundasArmas(); }
    /** Si ya llevan sus armas; si no, en la mano va lo que diga {@link #enMano}. */
    public boolean armados() { return true; }
    /** Si se ha apagado todo lo demás: solo las primeras armas, sin magia y sin Furia. */
    public boolean aPelo() { return false; }
    public ItemStack enMano(Hermano h) { return ItemStack.EMPTY; }
    public Ambiente ambiente() { return Ambiente.HONDO; }
    /** Hacia dónde mira cada uno al aparecer en su punto de control. */
    protected float giroDeControl(ServerPlayer j) { return 0; }

    /** Una campana suena o una flecha de ceniza se clava en esa posición, relativa al origen. */
    public void campana(BlockPos p) {}
    public void flecha(BlockPos p) {}
    /** La Segadora ha tirado de esa palanca. */
    public void palanca(BlockPos p) {}
    /** El Badajo ha dado un golpe fuerte en algo agrietado. */
    public void mazazo(BlockPos p) {}

    final void sonar(BlockPos absoluta) { campana(absoluta.subtract(origen)); }
    final void romper(BlockPos absoluta) { mazazo(absoluta.subtract(origen)); }
    final void tirar(BlockPos absoluta) { palanca(absoluta.subtract(origen)); }
    final void flechazo(BlockPos absoluta) { flecha(absoluta.subtract(origen)); }

    /** Se ha caído del nivel y hay que devolverlo a su punto de control. */
    public boolean fuera(ServerPlayer j) { return j.getY() < origen.getY() - 14; }
    /** No está cayendo: se puede aparecer a su lado. */
    protected boolean enFirme(ServerPlayer j) { return j.getY() >= origen.getY(); }
    /** Un enemigo que ya no puede volver a la pelea. */
    protected boolean seCae(Entity e) { return e.getY() < origen.getY() - 6; }
    /** Lo propio de esa pelea, cada tick. */
    protected void durantePelea(List<ServerPlayer> todos) {}

    public final int zona() { return progreso.zona(); }
    public final boolean peleando() { return pelea; }
    public final List<EnemigoAbismo> enemigos() { return enemigos; }
    public final boolean abierto(Hueco p) { return mundo.getBlockState(origen.offset(p.c()[0], p.c()[1], p.c()[2])).isAir(); }

    public Vec3 puntoDeControl(int lado) { return local(0.5 + lado * 1.5, 1, inicio(zona()) + 0.5); }

    /** Cada hermano en su lado. */
    protected Vec3 puntoDeControl(ServerPlayer j) {
        return puntoDeControl(switch (Hermano.de(j)) { case SEPULTURERO -> -1; case CAMPANERO -> 1; default -> 0; });
    }

    protected final Vec3 local(double x, double y, double z) { return new Vec3(origen.getX() + x, origen.getY() + y, origen.getZ() + z); }
    protected final double z(ServerPlayer j) { return j.getZ() - origen.getZ(); }

    // --- Avance ----------------------------------------------------------------------------

    public final void tick() {
        // durante una escena no corre nada del nivel
        if (Escenas.activa()) return;
        reloj++;
        List<ServerPlayer> todos = jugadores.get();
        if (todos.isEmpty()) return;
        if (pelea) voces.interrumpir(todos);
        else voces.tick(todos);
        if (reloj % 20 == 0) todos.forEach(this::informarFaena);
        if (cita != null) {
            cita.tick(todos, progreso, progreso.dificultad());
            if (cita != null && cita.acabada()) cita = null;
            if (Escenas.activa()) return;
        }
        if (pelea) pelear(todos);
        else avanzarZona(todos);
        if (!pelea && reloj % 30 == 0) {
            for (ServerPlayer j : todos) {
                Component p = Caidos.caido(j) ? null : pista(j, todos);
                if (p == null && !Caidos.caido(j) && Bendicion.alcanza(j) && !enAltar(j) && altarCercano(j, AVISO_ALTAR)) p = texto("altar");
                if (p != null) j.displayClientMessage(p, true);
            }
        }
    }

    public final boolean enAltar(ServerPlayer j) { return !pelea && altarCercano(j, ALCANCE_ALTAR); }

    private boolean altarCercano(ServerPlayer j, double alcance) {
        return altares.stream().anyMatch(a -> j.distanceToSqr(local(a.getX() + 0.5, a.getY(), a.getZ() + 0.5)) <= alcance * alcance);
    }

    protected static Component texto(String pista) { return pista == null ? null : Component.translatable("pista.nueveabismos." + pista); }

    /** A partir del abismo nadie avanza solo. */
    protected static boolean juntos(List<ServerPlayer> todos) { return todos.size() >= 2; }

    /** {@code nombre}: el título que sale, o null. */
    protected void avanzar(int zona, List<ServerPlayer> todos, String nombre) {
        progreso.avanzar(zona);
        for (ServerPlayer j : todos) if (!Caidos.caido(j)) j.setHealth(j.getMaxHealth());
        if (nombre != null) titulo(todos, nombre);
        Partida.guardar(true);
    }

    protected boolean pisada(List<ServerPlayer> todos, BlockPos losa) {
        AABB zona = new AABB(origen.offset(losa)).inflate(0.6, 0.3, 0.6);
        boolean si = todos.stream().anyMatch(j -> !Caidos.caido(j) && zona.contains(j.position()));
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos p = origen.offset(losa).offset(x, -1, z);
                BlockState s = mundo.getBlockState(p);
                if (!s.is(Registros.LOSA.get()) || s.getValue(Losa.PULSADA) == si) continue;
                mundo.setBlock(p, s.setValue(Losa.PULSADA, si), Block.UPDATE_CLIENTS);
                if (x == 0 && z == 0 && si) sonido(losa.getX(), 1, losa.getZ(), SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, 1, 0.5F);
            }
        }
        return si;
    }

    // --- Peleas ----------------------------------------------------------------------------

    protected final void empezarPelea(Hueco detras) {
        pelea = true;
        oleada = 0;
        espera = RESPIRO;
        ultimaOleada = 0;
        bajoTierra.clear();
        if (detras != null) cerrar(detras);
        Bendicion.alEmpezarPelea(jugadores.get());
    }

    private void pelear(List<ServerPlayer> todos) {
        durantePelea(todos);
        enemigos.removeIf(e -> {
            if (e.isAlive() && seCae(e)) e.despenarse();
            return !e.isAlive() || e.isRemoved();
        });
        if (reloj % 40 == 0) recogerPerdidos(todos);
        if (salida > 0) salida--;
        else sacarAlguno();
        if (!bajoTierra.isEmpty()) return;
        // la siguiente entra cuando quedan uno o dos, sin esperar al último
        boolean dura = oleadaDura(oleada + 1);
        if (enemigos.size() > (dura || oleada == 0 ? 0 : ultimaOleada > 3 ? 2 : ultimaOleada > 1 ? 1 : 0)) {
            espera = dura ? RESPIRO_LARGO : RESPIRO;
            return;
        }
        if (--espera > 0) return;
        espera = RESPIRO;
        if (oleada(oleada + 1)) {
            oleada++;
            ultimaOleada = bajoTierra.size();
            if (dura) for (ServerPlayer j : todos) mundo.playSound(null, j.blockPosition(), SoundEvents.WARDEN_NEARBY_CLOSER, SoundSource.HOSTILE, 1.2F, 0.7F);
            return;
        }
        if (!enemigos.isEmpty()) return;
        pelea = false;
        Bendicion.alGanarPelea(todos);
        peleaGanada(todos);
    }

    /** Nadie se queda donde no se le puede alcanzar. */
    private void recogerPerdidos(List<ServerPlayer> todos) {
        List<ServerPlayer> vivos = todos.stream().filter(j -> j.isAlive() && !j.isSpectator()).toList();
        ServerPlayer junto = vivos.stream().filter(j -> j.onGround() && !Caidos.caido(j)).findFirst().orElse(null);
        if (junto == null) return;
        for (EnemigoAbismo e : enemigos) if (e.perdido(vivos)) e.recuperar(junto.position());
    }

    /** Solo puede haber una a la vez. */
    protected final void citar(Cita c) {
        if (cita != null) cita.cancelar();
        cita = c;
    }

    /** Le da a un hermano algo que hacer, o se lo quita con null. */
    protected final void faena(Hermano h, Faena f) {
        if (f == null ? faenas.remove(h) == null : faenas.put(h, f) == f) return;
        for (ServerPlayer j : jugadores.get()) if (Hermano.de(j) == h) informarFaena(j);
    }

    public final Faena faena(Hermano h) { return faenas.get(h); }

    private void informarFaena(ServerPlayer j) {
        Faena f = faenas.get(Hermano.de(j));
        Paquetes.enviar(j, f == null ? PaquetesEscena.Tajo.NINGUNO : PaquetesEscena.Tajo.de(f));
    }

    final void faena(ServerPlayer j, com.nueveabismos.escena.Paso.Boton b) {
        Faena f = faenas.get(Hermano.de(j));
        if (f != null && f.boton() == b && f.alcanza(j) && !Caidos.caido(j)) f.alPulsar().accept(j);
    }

    protected final void limpiarPelea() {
        citar(null);
        voces.callar(jugadores.get());
        for (Hermano h : List.copyOf(faenas.keySet())) faena(h, null);
        enemigos.forEach(EnemigoAbismo::discard);
        enemigos.clear();
        bajoTierra.clear();
        pelea = false;
        for (ServerPlayer j : jugadores.get()) Arbol.informar(j, false);
    }

    /** Pide enemigos para esta oleada, en fila a esa altura del camino. Salen de la tierra uno tras otro según haya sitio. */
    protected void aparecer(EntityType<? extends EnemigoAbismo> tipo, int z, int cuantos) {
        for (int i = 0; i < cuantos; i++) aparecer(tipo, new Vec3(0.5 + (i - (cuantos - 1) / 2.0) * 4.5, 1, z + 0.5 + (i % 2) * 2));
        sonido(0, 1, z, SoundEvents.SOUL_ESCAPE.value(), 2, 0.5F);
    }

    /** {@code donde}: relativo al origen. */
    protected final void aparecer(EntityType<? extends EnemigoAbismo> tipo, Vec3 donde) { aparecer(tipo, donde, false); }
    /** {@code sellado}: con doble firma. */
    protected final void aparecer(EntityType<? extends EnemigoAbismo> tipo, Vec3 donde, boolean sellado) { bajoTierra.add(new Pendiente(tipo, donde, sellado)); }

    private void sacarAlguno() {
        if (bajoTierra.isEmpty() || enemigos.size() >= topeVivos()) return;
        boolean otroPesado = enemigos.stream().filter(EnemigoAbismo::esPesado).count() < TOPE_PESADOS;
        for (Pendiente q : bajoTierra) {
            EnemigoAbismo e = q.tipo.create(mundo);
            // los jefes que son varios salen todos
            if (e == null || e.esPesado() && !otroPesado && !(e instanceof Jefe)) continue;
            bajoTierra.remove(q);
            e.ajustar(progreso.dificultad());
            Vec3 p = local(q.donde.x, q.donde.y, q.donde.z);
            e.moveTo(p.x, p.y, p.z, 180, 0);
            e.setPersistenceRequired();
            mundo.addFreshEntity(e);
            enemigos.add(e);
            e.surgir();
            if (q.sellado) e.sellar();
            salida = ENTRE_ENEMIGOS;
            return;
        }
    }

    /** Luz del final: cuando los dos están en ella, se pasa al nivel siguiente. */
    protected final void salida(List<ServerPlayer> todos, double z, int siguiente) { salida(todos, local(0.5, 1, z), siguiente); }

    protected final void salida(List<ServerPlayer> todos, Vec3 s, int siguiente) {
        if (reloj % 20 == 1) Efecto.en(mundo, Efecto.Clase.SALIDA, s, 0, 1, 30);
        if (!juntos(todos) || todos.stream().anyMatch(j -> Caidos.caido(j) || j.distanceToSqr(s) > 9)) return;
        progreso.cambiarNivel(siguiente);
        Partida.siguienteNivel(todos);
        Partida.guardar(true);
    }

    protected static void titulo(List<ServerPlayer> todos, String nombre) {
        String clave = "nivel.nueveabismos." + nombre;
        for (ServerPlayer j : todos) {
            j.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
            j.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(clave + ".sub")));
            j.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(clave)));
        }
    }

    // --- Construcción ----------------------------------------------------------------------

    protected void sonido(double x, double y, double z, SoundEvent s, float volumen, float tono) {
        Vec3 p = local(x, y, z);
        mundo.playSound(null, p.x, p.y, p.z, s, SoundSource.BLOCKS, volumen, tono);
    }

    protected final void abrir(Hueco p) {
        if (abierto(p)) return;
        poner(p, true);
        sonido((p.c()[0] + p.c()[3]) / 2.0, 2, p.c()[2], SoundEvents.IRON_DOOR_OPEN, 1.6F, 0.5F);
    }

    protected final void cerrar(Hueco p) {
        poner(p, false);
        sonido((p.c()[0] + p.c()[3]) / 2.0, 2, p.c()[2], SoundEvents.IRON_DOOR_CLOSE, 1.6F, 0.5F);
    }

    protected final void poner(Hueco p, boolean abierto) {
        rellenar(p.c(), abierto ? Blocks.AIR.defaultBlockState() : Registros.REJA.get().defaultBlockState());
    }

    protected void rellenar(int[] c, BlockState s) { caja(c[0], c[1], c[2], c[3], c[4], c[5], s); }

    protected void caja(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) bloque(x, y, z, s);
    }

    protected void bloque(int x, int y, int z, BlockState s) {
        mundo.setBlock(origen.offset(x, y, z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    protected BlockState piedra() {
        return (switch (azar.nextInt(9)) {
            case 0, 1 -> Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
            case 2 -> Blocks.BLACKSTONE;
            default -> Blocks.POLISHED_BLACKSTONE_BRICKS;
        }).defaultBlockState();
    }

    protected BlockState suelo() {
        return (switch (azar.nextInt(10)) {
            case 0, 1 -> Blocks.CRACKED_DEEPSLATE_TILES;
            case 2 -> Blocks.COBBLED_DEEPSLATE;
            case 3 -> Blocks.SOUL_SOIL;
            default -> Blocks.DEEPSLATE_TILES;
        }).defaultBlockState();
    }

    /** Suelo grueso y roto por debajo, muros laterales con pilares y faroles de almas. */
    protected void sala(int z0, int z1, int ancho, int alto) {
        for (int x = -ancho; x <= ancho; x++) {
            for (int z = z0; z <= z1; z++) {
                bloque(x, 0, z, suelo());
                int fondo = 2 + azar.nextInt(3);
                for (int y = 1; y <= fondo; y++) bloque(x, -y, z, piedra());
            }
        }
        for (int z = z0; z <= z1; z++) {
            boolean pilar = (z - z0) % 5 == 2;
            int h = pilar ? alto : alto - 2 - azar.nextInt(2);
            for (int lado = -1; lado <= 1; lado += 2) {
                for (int y = 1; y <= h; y++) bloque(lado * ancho, y, z, piedra());
                if (!pilar) continue;
                for (int y = 1; y <= 4; y++) bloque(lado * (ancho - 1), y, z, Blocks.BASALT.defaultBlockState());
                bloque(lado * (ancho - 1), 5, z, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
                bloque(lado * (ancho - 1), 6, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            }
        }
        if (z0 == 0) for (int x = -ancho; x <= ancho; x++) for (int y = 1; y < alto; y++) bloque(x, y, 0, piedra());
    }

    protected void muro(int z, int ancho) {
        for (int x = -ancho; x <= ancho; x++) {
            int h = 7 + azar.nextInt(2);
            for (int y = 1; y <= h; y++) bloque(x, y, z, piedra());
        }
        for (int lado : new int[] {-5, 5}) for (int s : new int[] {-1, 1}) {
            bloque(lado, 1, z + s, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            bloque(lado, 2, z + s, Blocks.SOUL_LANTERN.defaultBlockState());
        }
    }

    protected void losa(BlockPos p) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) bloque(p.getX() + x, 0, p.getZ() + z, Registros.LOSA.get().defaultBlockState());
    }

    /** Altar de ánimas sobre una base de piedra tallada, con dos faroles. */
    protected void altar(int x, int z) {
        caja(x - 1, 0, z - 1, x + 1, 0, z + 1, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
        bloque(x, 0, z, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        bloque(x, 1, z, Registros.ALTAR.get().defaultBlockState());
        apuntarAltar(new BlockPos(x, 1, z));
    }

    protected final void apuntarAltar(BlockPos p) { altares.add(p); }

    protected void tumba(int x, int z) {
        bloque(x, 1, z, Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
        bloque(x, 2, z, Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
        bloque(x, 0, z - 1, Blocks.SOUL_SOIL.defaultBlockState());
    }
}
