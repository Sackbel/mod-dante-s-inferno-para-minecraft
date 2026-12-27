package com.nueveabismos.juego;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Primer nivel: umbral, arena, abismo, puerta de los dos y pelea final, en línea recta hacia +Z sobre el vacío.
 * Las coordenadas son relativas al origen; se camina sobre y = 0.
 */
public final class Nivel {
    public static final int ARENA = 0, ABISMO = 1, PUERTA = 2, FINAL = 3, SUPERADO = 4;
    public static final int TICKS_PUENTE = 300;
    private static final int[] INICIO = {3, 48, 79, 105, 105};

    public static final BlockPos CAMPANA_PUENTE = new BlockPos(10, 2, 54), CAMPANA_PUERTA = new BlockPos(8, 2, 96),
            LOSA_REJA = new BlockPos(-6, 1, 81), LOSA_PUERTA = new BlockPos(-8, 1, 96);
    public static final BlockPos[] RAICES = {new BlockPos(-6, 10, 62), new BlockPos(-6, 10, 71)};
    private static final Vec3 SALIDA = new Vec3(0.5, 1, 130.5);

    /** Hueco que se cierra con una reja. */
    public enum Paso {
        UMBRAL(-2, 1, 17, 2, 4, 17), ARENA(-2, 1, 45, 2, 4, 45), CAMPANERA(5, 1, 50, 8, 4, 50), DOBLE(-3, 1, 101, 3, 5, 101);
        final int[] c;
        Paso(int... c) { this.c = c; }
    }

    private static final int[] PUENTE = {5, 0, 57, 8, 0, 76};

    private final ServerLevel mundo;
    private final BlockPos origen;
    private final Progreso progreso;
    private final Supplier<List<ServerPlayer>> jugadores;
    private final RandomSource azar = RandomSource.create(9);
    private final List<EnemigoAbismo> enemigos = new ArrayList<>();
    private int oleada, espera, puente, reloj;
    private boolean pelea, rejaAbierta, umbralAbierto;

    public Nivel(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores) {
        this.mundo = mundo;
        this.origen = origen;
        this.progreso = progreso;
        this.jugadores = jugadores;
    }

    public int zona() { return progreso.zona(); }
    public boolean peleando() { return pelea; }
    public List<EnemigoAbismo> enemigos() { return enemigos; }
    public boolean abierto(Paso p) { return mundo.getBlockState(origen.offset(p.c[0], p.c[1], p.c[2])).isAir(); }
    public boolean hayPuente() { return puente > 0; }

    public Vec3 puntoDeControl(int lado) { return local(0.5 + lado * 1.5, 1, INICIO[zona()] + 0.5); }

    /** Cada hermano en su lado, que en el abismo es el de su camino. */
    Vec3 puntoDeControl(ServerPlayer j) {
        return puntoDeControl(switch (Hermano.de(j)) { case SEPULTURERO -> -1; case CAMPANERA -> 1; default -> 0; });
    }

    private Vec3 local(double x, double y, double z) { return new Vec3(origen.getX() + x, origen.getY() + y, origen.getZ() + z); }

    private double z(ServerPlayer j) { return j.getZ() - origen.getZ(); }

    // --- Avance ----------------------------------------------------------------------------

    public void tick() {
        reloj++;
        List<ServerPlayer> todos = jugadores.get();
        if (todos.isEmpty()) return;
        if (puente > 0 && --puente <= 60) {
            if (puente == 0) quitarPuente();
            else if (puente % 15 == 0) sonido(PUENTE[0], 1, 66, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.6F);
        }
        if (pelea) pelear(todos);
        else switch (zona()) {
            case ARENA -> {
                if (!umbralAbierto) {
                    umbralAbierto = true;
                    abrir(Paso.UMBRAL);
                    titulo(todos, "umbral");
                }
                if (todos.stream().allMatch(j -> z(j) > 21)) empezarPelea(Paso.UMBRAL);
            }
            case ABISMO -> {
                if (!rejaAbierta && pisada(todos, LOSA_REJA)) {
                    rejaAbierta = true;
                    abrir(Paso.CAMPANERA);
                }
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 77 && j.getY() >= origen.getY())) avanzar(PUERTA, todos, "puerta");
            }
            case PUERTA -> pisada(todos, LOSA_PUERTA);
            case FINAL -> {
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 108)) empezarPelea(Paso.DOBLE);
            }
            default -> terminado(todos);
        }
        if (reloj % 30 == 0) for (ServerPlayer j : todos) indicar(j, todos);
    }

    /** A partir del abismo nadie avanza solo. */
    private static boolean juntos(List<ServerPlayer> todos) { return todos.size() >= 2; }

    private void avanzar(int zona, List<ServerPlayer> todos, String nombre) {
        progreso.avanzar(zona);
        for (ServerPlayer j : todos) if (!Caidos.caido(j)) j.setHealth(j.getMaxHealth());
        titulo(todos, nombre);
    }

    /** La campana del puente lo tiende un rato; la de la puerta solo sirve si el otro pisa la losa a la vez. */
    void sonar(BlockPos absoluta) {
        BlockPos p = absoluta.subtract(origen);
        if (p.equals(CAMPANA_PUENTE) && zona() == ABISMO) {
            puente = TICKS_PUENTE;
            rellenar(PUENTE, Registros.PUENTE.get().defaultBlockState());
            sonido(6, 1, 58, SoundEvents.BEACON_ACTIVATE, 1.5F, 0.8F);
        } else if (p.equals(CAMPANA_PUERTA) && zona() == PUERTA && pisada(jugadores.get(), LOSA_PUERTA)) {
            abrir(Paso.DOBLE);
            avanzar(FINAL, jugadores.get(), "final");
        }
    }

    public void tocar(BlockPos campana) { sonar(campana.offset(origen)); }

    private boolean pisada(List<ServerPlayer> todos, BlockPos losa) {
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

    private void empezarPelea(Paso detras) {
        pelea = true;
        oleada = 0;
        espera = 20;
        cerrar(detras);
    }

    private void pelear(List<ServerPlayer> todos) {
        enemigos.removeIf(e -> {
            if (e.isAlive() && e.getY() < origen.getY() - 6) e.discard();
            return !e.isAlive() || e.isRemoved();
        });
        if (!enemigos.isEmpty() || --espera > 0) return;
        oleada++;
        espera = 30;
        if (zona() == ARENA) {
            switch (oleada) {
                case 1 -> aparecer(Registros.OLVIDADO.get(), 32, 3);
                case 2 -> aparecer(Registros.OLVIDADO.get(), 36, 4);
                default -> {
                    pelea = false;
                    abrir(Paso.UMBRAL);
                    abrir(Paso.ARENA);
                    avanzar(ABISMO, todos, "abismo");
                }
            }
            return;
        }
        switch (oleada) {
            case 1 -> {
                aparecer(Registros.LAPIDARIO.get(), 122, 1);
                aparecer(Registros.OLVIDADO.get(), 118, 2);
            }
            case 2 -> {
                aparecer(Registros.LAPIDARIO.get(), 122, 1);
                aparecer(Registros.OLVIDADO.get(), 116, 4);
            }
            default -> {
                pelea = false;
                abrir(Paso.DOBLE);
                avanzar(SUPERADO, todos, "superado");
            }
        }
    }

    private void aparecer(EntityType<? extends EnemigoAbismo> tipo, int z, int cuantos) {
        for (int i = 0; i < cuantos; i++) {
            EnemigoAbismo e = tipo.create(mundo);
            if (e == null) continue;
            Vec3 p = local(0.5 + (i - (cuantos - 1) / 2.0) * 4.5, 1, z + 0.5 + (i % 2) * 2);
            e.moveTo(p.x, p.y, p.z, 180, 0);
            e.setPersistenceRequired();
            mundo.addFreshEntity(e);
            enemigos.add(e);
            mundo.sendParticles(ParticleTypes.SOUL, p.x, p.y + 1, p.z, 25, 0.4, 0.8, 0.4, 0.05);
        }
        sonido(0, 1, z, SoundEvents.SOUL_ESCAPE.value(), 2, 0.5F);
    }

    // --- Final y reinicio ------------------------------------------------------------------

    private void terminado(List<ServerPlayer> todos) {
        Vec3 s = local(SALIDA.x, SALIDA.y, SALIDA.z);
        if (reloj % 4 == 0) mundo.sendParticles(ParticleTypes.END_ROD, s.x, s.y + 1.5, s.z, 4, 0.5, 1.2, 0.5, 0.01);
        if (!juntos(todos) || todos.stream().anyMatch(j -> j.distanceToSqr(s) > 9)) return;
        progreso.avanzar(ARENA);
        reiniciarZona();
        Partida.reunir(todos);
    }

    /** Deja la zona actual como recién alcanzada. */
    public void reiniciarZona() {
        enemigos.forEach(EnemigoAbismo::discard);
        enemigos.clear();
        pelea = rejaAbierta = umbralAbierto = false;
        quitarPuente();
        poner(Paso.UMBRAL, zona() > ARENA);
        poner(Paso.ARENA, zona() > ARENA);
        poner(Paso.CAMPANERA, zona() > ABISMO);
        poner(Paso.DOBLE, zona() > PUERTA);
    }

    // --- Textos ----------------------------------------------------------------------------

    private static void titulo(List<ServerPlayer> todos, String nombre) {
        String clave = "nivel.nueveabismos." + nombre;
        for (ServerPlayer j : todos) {
            j.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 20));
            j.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(clave + ".sub")));
            j.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(clave)));
        }
    }

    private void indicar(ServerPlayer j, List<ServerPlayer> todos) {
        if (Caidos.caido(j) || pelea) return;
        boolean ella = Hermano.de(j) == Hermano.CAMPANERA;
        String pista = switch (zona()) {
            case ARENA -> z(j) > 17 && !todos.stream().allMatch(o -> z(o) > 21) ? "espera" : null;
            case ABISMO -> !juntos(todos) ? "solo" : z(j) > 76 ? (ella || rejaAbierta ? "espera" : "losa")
                    : !ella ? "raiz" : !rejaAbierta ? "reja" : hayPuente() ? "cruza" : "campana";
            case PUERTA -> !juntos(todos) ? "solo" : ella ? "campana_puerta" : "losa_puerta";
            case FINAL -> juntos(todos) ? null : "solo";
            default -> "salida";
        };
        if (pista == null) return;
        j.displayClientMessage(pista.equals("raiz")
                ? Component.translatable("pista.nueveabismos.raiz", Component.keybind("key.nueveabismos.especial"))
                : Component.translatable("pista.nueveabismos." + pista), true);
    }

    // --- Construcción ----------------------------------------------------------------------

    private void sonido(double x, double y, double z, SoundEvent s, float volumen, float tono) {
        Vec3 p = local(x, y, z);
        mundo.playSound(null, p.x, p.y, p.z, s, SoundSource.BLOCKS, volumen, tono);
    }

    private void abrir(Paso p) {
        if (abierto(p)) return;
        poner(p, true);
        sonido((p.c[0] + p.c[3]) / 2.0, 2, p.c[2], SoundEvents.IRON_DOOR_OPEN, 1.6F, 0.5F);
    }

    private void cerrar(Paso p) {
        poner(p, false);
        sonido((p.c[0] + p.c[3]) / 2.0, 2, p.c[2], SoundEvents.IRON_DOOR_CLOSE, 1.6F, 0.5F);
    }

    private void poner(Paso p, boolean abierto) {
        rellenar(p.c, abierto ? Blocks.AIR.defaultBlockState() : Registros.REJA.get().defaultBlockState());
    }

    private void quitarPuente() {
        puente = 0;
        rellenar(PUENTE, Blocks.AIR.defaultBlockState());
    }

    private void rellenar(int[] c, BlockState s) { caja(c[0], c[1], c[2], c[3], c[4], c[5], s); }

    private void caja(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) bloque(x, y, z, s);
    }

    private void bloque(int x, int y, int z, BlockState s) {
        mundo.setBlock(origen.offset(x, y, z), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private BlockState piedra() {
        return (switch (azar.nextInt(9)) {
            case 0, 1 -> Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS;
            case 2 -> Blocks.BLACKSTONE;
            default -> Blocks.POLISHED_BLACKSTONE_BRICKS;
        }).defaultBlockState();
    }

    private BlockState suelo() {
        return (switch (azar.nextInt(10)) {
            case 0, 1 -> Blocks.CRACKED_DEEPSLATE_TILES;
            case 2 -> Blocks.COBBLED_DEEPSLATE;
            case 3 -> Blocks.SOUL_SOIL;
            default -> Blocks.DEEPSLATE_TILES;
        }).defaultBlockState();
    }

    public void construir() {
        azar.setSeed(9);
        sala(0, 17, 7, 7);
        sala(17, 45, 13, 8);
        sala(45, 56, 13, 7);
        sala(76, 101, 13, 8);
        sala(101, 133, 15, 9);
        for (int z : new int[] {17, 45, 101, 133}) muro(z, z == 17 ? 13 : 15);
        // el abismo queda abierto por los dos lados
        caja(-12, 1, 56, 12, 9, 56, Blocks.AIR.defaultBlockState());
        caja(-12, 1, 76, 12, 9, 76, Blocks.AIR.defaultBlockState());
        // recinto de la campana, solo para ella
        for (int z = 50; z <= 56; z++) for (int y = 1; y <= 5; y++) bloque(1, y, z, piedra());
        for (int x = 1; x <= 12; x++) for (int y = 1; y <= 5; y++) bloque(x, y, 50, piedra());
        campana(CAMPANA_PUENTE);
        campana(CAMPANA_PUERTA);
        losa(LOSA_REJA);
        losa(LOSA_PUERTA);
        for (BlockPos r : RAICES) {
            for (int x = -2; x <= 2; x++) for (int y = 1; y <= 4; y++) for (int z = -2; z <= 2; z++) {
                if (x * x + z * z + (y - 2) * (y - 2) * 2 <= 5) bloque(r.getX() + x, r.getY() + y, r.getZ() + z, y == 1 ? Blocks.MANGROVE_ROOTS.defaultBlockState() : suelo());
            }
            bloque(r.getX(), r.getY(), r.getZ(), Registros.RAIZ.get().defaultBlockState());
        }
        // altar de salida
        caja(-1, 0, 129, 2, 0, 132, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int[] t : new int[][] {{-5, 9}, {5, 9}, {-9, 27}, {9, 27}, {-9, 37}, {9, 37}, {-9, 90}, {9, 90}, {-11, 112}, {11, 112}, {-11, 124}, {11, 124}}) tumba(t[0], t[1]);
        reiniciarZona();
    }

    /** Suelo grueso y roto por debajo, muros laterales con pilares y faroles de almas. */
    private void sala(int z0, int z1, int ancho, int alto) {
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

    private void muro(int z, int ancho) {
        for (int x = -ancho; x <= ancho; x++) {
            int h = 7 + azar.nextInt(2);
            for (int y = 1; y <= h; y++) bloque(x, y, z, piedra());
        }
        for (int lado : new int[] {-5, 5}) for (int s : new int[] {-1, 1}) {
            bloque(lado, 1, z + s, Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            bloque(lado, 2, z + s, Blocks.SOUL_LANTERN.defaultBlockState());
        }
    }

    private void campana(BlockPos p) {
        for (int lado = -2; lado <= 2; lado += 4) for (int y = 1; y <= 4; y++) bloque(p.getX() + lado, y, p.getZ(), Blocks.BASALT.defaultBlockState());
        for (int x = -2; x <= 2; x++) bloque(p.getX() + x, 5, p.getZ(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        for (int y = p.getY() + 1; y <= 4; y++) bloque(p.getX(), y, p.getZ(), Blocks.CHAIN.defaultBlockState());
        bloque(p.getX(), p.getY(), p.getZ(), Registros.CAMPANA.get().defaultBlockState());
    }

    private void losa(BlockPos p) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) bloque(p.getX() + x, 0, p.getZ() + z, Registros.LOSA.get().defaultBlockState());
    }

    private void tumba(int x, int z) {
        bloque(x, 1, z, Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState());
        bloque(x, 2, z, Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
        bloque(x, 0, z - 1, Blocks.SOUL_SOIL.defaultBlockState());
    }
}
