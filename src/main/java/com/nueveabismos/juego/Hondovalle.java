package com.nueveabismos.juego;

import com.nueveabismos.NueveAbismos;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * El pueblo: iglesia y cementerio en lo alto, una calle que baja hasta la plaza y, al final, la casa de los hermanos.
 * El suelo es firme en toda la calle; las casas, las tapias y los setos son sus límites.
 */
public final class Hondovalle {
    /** La calle, de la iglesia a casa. */
    public static final double[][] CALLE = {{8, 27}, {8, 34}, {2, 48}, {10, 64}, {6, 84}, {0, 104}, {-10, 126}, {-4, 146}, {6, 164}, {6.5, 172}};
    private static final double ANCHO = 2.9, PLAZA = 11.5;
    private static final int PX = 0, PZ = 104;
    static final int CERRO = 4, ALTO_TORRE = 19;
    /** Cementerio, atrio de la iglesia y, a trozos, lo que hay entre ambos y la torre. */
    private static final int[][] LLANOS = {{-28, -8, -5, 22}, {-3, 15, 20, 27}};
    private static final int LEJOS = 58;

    /** Tumba que se cava, con la cabeza al oeste. */
    static final int TX = -19, TZ = 4;
    /** La otra. */
    static final int FX = -14, FZ = 12, FONDO = 14;
    static final Vec3 CAMPANA = new Vec3(4.5, 25, 11.5), SOGA = new Vec3(3.55, 23, 11.5);
    /** Cuarto cerrado y sin luz, bajo el cerro de detrás de la casa, para ver la campana de cerca. */
    static final int[] CUARTO = {24, -16, 174, 34, -6, 184};
    static final int[] SIMA = {110, 104, 7};
    static final int SIMA_ALTA = 185, SIMA_BAJA = -58;

    /** Donde se levanta cuando no es en el mundo: el lienzo de un círculo. */
    public interface Destino {
        void poner(int x, int y, int z, BlockState s);
        BlockState hay(int x, int y, int z);
    }

    private final ServerLevel mundo;
    private Destino destino;
    private final BlockPos origen;
    private final RandomSource azar = RandomSource.create(1212);
    private final Map<Long, Integer> alturas = new HashMap<>();
    /** Vallas, muros y escaleras: se unen entre sí cuando todo está en su sitio. */
    private final List<BlockPos> uniones = new ArrayList<>();

    Hondovalle(ServerLevel mundo, BlockPos origen) {
        this.mundo = mundo;
        this.origen = origen;
    }

    /** El pueblo en el sitio donde se levantó para el prólogo, para volver a él desde un círculo. */
    public static Hondovalle otraVez(ServerLevel mundo) {
        Hondovalle p = new Hondovalle(mundo, sitio());
        p.construir();
        p.fosa(false);
        p.tumba(2);
        return p;
    }

    /** Lo mismo, bloque a bloque, en otra parte. Las vallas las une quien lo recibe. */
    public static Hondovalle copiar(Destino d) {
        Hondovalle p = new Hondovalle(null, BlockPos.ZERO);
        p.destino = d;
        p.casco();
        p.fosa(false);
        p.tumba(0);
        p.entrada(false);
        p.hogarAbierto(true);
        return p;
    }

    private BlockState hay(int x, int y, int z) { return destino != null ? destino.hay(x, y, z) : mundo.getBlockState(origen.offset(x, y, z)); }

    /** Desde dónde se mide. */
    public static BlockPos sitio() { return Partida.origen(Progreso.PROLOGO); }

    void construir() {
        casco();
        cuarto();
        sima();
        for (BlockPos p : uniones) {
            BlockState antes = mundo.getBlockState(p), s = Block.updateFromNeighbourShapes(antes, mundo, p);
            if (s != antes && !s.isAir()) mundo.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        bioma();
    }

    private void casco() {
        terreno();
        iglesia();
        cementerio();
        // de la iglesia a la plaza
        casa(11, 33, 18, 41, Direction.WEST, 5, Blocks.WHITE_TERRACOTTA, true);
        casa(-6, 40, 0, 47, Direction.EAST, 4, Blocks.MUD_BRICKS, true);
        casa(8, 47, 15, 55, Direction.WEST, 5, Blocks.CALCITE, true);
        casa(-3, 57, 5, 65, Direction.EAST, 5, Blocks.WHITE_TERRACOTTA, true);
        casa(13, 66, 21, 74, Direction.WEST, 6, Blocks.MUD_BRICKS, true);
        casa(-3, 74, 4, 81, Direction.EAST, 4, Blocks.CALCITE, true);
        casa(10, 80, 17, 87, Direction.WEST, 5, Blocks.WHITE_TERRACOTTA, true);
        plaza();
        // de la plaza a casa
        casa(-19, 116, -11, 123, Direction.EAST, 5, Blocks.CALCITE, true);
        casa(-4, 118, 3, 126, Direction.WEST, 5, Blocks.MUD_BRICKS, true);
        casa(-18, 131, -11, 138, Direction.EAST, 4, Blocks.WHITE_TERRACOTTA, true);
        mencia();
        casa(4, 150, 11, 158, Direction.WEST, 5, Blocks.CALCITE, true);
        casa(-6, 156, 1, 164, Direction.EAST, 4, Blocks.MUD_BRICKS, true);
        humilladero();
        hogar();
        campo();
    }

    // --- Terreno ---------------------------------------------------------------------------------

    /** Distancia al suelo por el que se anda: 0 o menos, dentro. */
    public static double fuera(double x, double z) {
        double d = Math.hypot(x - PX, z - PZ) - PLAZA;
        for (int i = 0; i + 1 < CALLE.length; i++) {
            double ax = CALLE[i][0], az = CALLE[i][1], bx = CALLE[i + 1][0] - ax, bz = CALLE[i + 1][1] - az;
            double t = Mth.clamp(((x - ax) * bx + (z - az) * bz) / (bx * bx + bz * bz), 0, 1);
            d = Math.min(d, Math.hypot(x - ax - bx * t, z - az - bz * t) - ANCHO);
        }
        for (int[] r : LLANOS) d = Math.min(d, Math.hypot(Math.max(0, Math.max(r[0] - x, x - r[2])), Math.max(0, Math.max(r[1] - z, z - r[3]))));
        return d;
    }

    /** El cerro de la iglesia, y la cuesta que baja de él. */
    private static int loma(double z) { return Mth.clamp(CERRO - Mth.floor((z - 28) / 5), 0, CERRO); }

    /** Altura del suelo en esa columna; se anda un bloque por encima. */
    public int alto(int x, int z) {
        return alturas.computeIfAbsent((long) x << 32 | z & 0xFFFFFFFFL, k -> {
            double d = fuera(x, z);
            // el borde sube con lo más alto que tenga al lado, para que nadie salte la valla desde la cuesta
            if (d <= 0) return loma(z);
            if (d < 3) return loma(z - 3);
            double monte = Math.max(0, d - 13), ruido = Math.sin(x * 0.11 + z * 0.05) * 1.6 + Math.sin(z * 0.13 - x * 0.07) * 1.4;
            return loma(z - 3) + (int) Math.round(Math.min(17, monte * 0.42) + Math.min(1, monte / 8) * ruido);
        });
    }

    private void terreno() {
        for (int x = -28 - LEJOS; x <= 20 + LEJOS; x++) for (int z = -8 - LEJOS; z <= 184 + LEJOS; z++) {
            double d = fuera(x, z);
            if (d > LEJOS) continue;
            int h = alto(x, z), bajo = h - 2;
            for (Direction q : Direction.Plane.HORIZONTAL) bajo = Math.min(bajo, d > LEJOS - 2 ? h - 5 : alto(x + q.getStepX(), z + q.getStepZ()) - 1);
            for (int y = bajo; y < h; y++) bloque(x, y, z, (y < h - 2 ? Blocks.STONE : Blocks.DIRT).defaultBlockState());
            bloque(x, h, z, suelo(d, x, z));
            if (d > 0 && d <= 1) lindero(x, h + 1, z);
            else if (d > 1.5 && azar.nextInt(6) == 0) bloque(x, h + 1, z, (azar.nextInt(14) == 0 ? Blocks.POPPY : azar.nextInt(9) == 0 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS).defaultBlockState());
        }
    }

    /** Veredas del atrio y del cementerio. */
    private static final double[][] VEREDAS = {{8, 27, 14, 17}, {8, 24, -4, 18.5}, {-4, 18.5, -11, 17}, {-11, 17, -16, 7.5}};

    private BlockState suelo(double d, int x, int z) {
        if (d > 0.6) return Blocks.GRASS_BLOCK.defaultBlockState();
        // corros de tierra de varios bloques, no un ajedrez
        double corro = Math.sin(x * 0.9 + z * 0.35) + Math.sin(z * 0.8 - x * 0.45) + azar.nextFloat() * 0.8;
        if (z < 28) {
            double v = 9;
            for (double[] r : VEREDAS) {
                double bx = r[2] - r[0], bz = r[3] - r[1], t = Mth.clamp(((x + 0.5 - r[0]) * bx + (z + 0.5 - r[1]) * bz) / (bx * bx + bz * bz), 0, 1);
                v = Math.min(v, Math.hypot(x + 0.5 - r[0] - bx * t, z + 0.5 - r[1] - bz * t));
            }
            return (v < 1.1 + azar.nextFloat() * 0.5 ? Blocks.DIRT_PATH : v < 2 || corro > 2.1 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState();
        }
        if (d > -0.8) return (corro > 0.8 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK).defaultBlockState();
        return (corro > 1.7 ? Blocks.COARSE_DIRT : corro < -1.1 ? Blocks.PACKED_MUD : azar.nextInt(40) == 0 ? Blocks.GRAVEL : Blocks.DIRT_PATH).defaultBlockState();
    }

    /** Tapias, setos y vallas por tramos. */
    private void lindero(int x, int y, int z) {
        if (z < 28) {
            if (x < -2) muro(x, y, z, Blocks.COBBLESTONE_WALL);
            else seto(x, y, z);
            return;
        }
        switch (Math.floorMod(z / 9 + (x > 3 ? 1 : 0), 3)) {
            case 0 -> seto(x, y, z);
            case 1 -> muro(x, y, z, Blocks.MOSSY_COBBLESTONE_WALL);
            default -> muro(x, y, z, Blocks.SPRUCE_FENCE);
        }
    }

    private void muro(int x, int y, int z, Block b) {
        bloque(x, y, z, b.defaultBlockState());
    }

    private void seto(int x, int y, int z) {
        for (int i = 0; i < 2; i++) bloque(x, y + i, z, hojas(Blocks.OAK_LEAVES));
    }

    private static BlockState hojas(Block b) { return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true); }

    /** Árboles, trigo y un molino en los cerros. */
    private void campo() {
        for (int i = 0; i < 420; i++) {
            int x = -28 - LEJOS + azar.nextInt(48 + 2 * LEJOS), z = -8 - LEJOS + azar.nextInt(192 + 2 * LEJOS);
            double d = fuera(x, z);
            if (d < 14 || d > LEJOS - 4) continue;
            arbol(x, alto(x, z) + 1, z, azar.nextInt(5) == 0);
        }
        for (int[] t : new int[][] {{26, 96, 10}, {-36, 92, 12}, {24, 128, 9}, {-34, 150, 10}}) for (int x = -t[2]; x <= t[2]; x++) for (int z = -t[2]; z <= t[2]; z++) {
            int a = t[0] + x, b = t[1] + z;
            if (Math.hypot(x, z * 1.2) > t[2] || fuera(a, b) < 9) continue;
            int h = alto(a, b);
            if (!hay(a, h + 1, b).canBeReplaced()) continue;
            bloque(a, h, b, Blocks.FARMLAND.defaultBlockState());
            bloque(a, h + 1, b, Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, 7));
        }
        molino(38, 86);
        // un ciprés solo, fuera de las tapias, con la tierra removida al pie
        int cx = -34, cz = 9, ch = alto(cx, cz);
        for (int y = 1; y <= 10; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if (x == 0 && z == 0 && y < 10) bloque(cx, ch + y, cz, Blocks.SPRUCE_LOG.defaultBlockState());
            else if (y > 1 && (x == 0 || z == 0 || y > 2 && y < 7)) bloque(cx + x, ch + y, cz + z, hojas(Blocks.SPRUCE_LEAVES));
        }
        bloque(cx, ch + 11, cz, hojas(Blocks.SPRUCE_LEAVES));
        for (int z = 2; z <= 3; z++) bloque(cx + 1, alto(cx + 1, cz + z), cz + z, Blocks.PODZOL.defaultBlockState());
    }

    private void arbol(int x, int y, int z, boolean alto) {
        if (!hay(x, y - 1, z).is(Blocks.GRASS_BLOCK)) return;
        int t = alto ? 7 : 4 + azar.nextInt(2), r = alto ? 3 : 2;
        for (int i = 0; i < t; i++) bloque(x, y + i, z, Blocks.OAK_LOG.defaultBlockState());
        for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) for (int c = -r; c <= r; c++) {
            if (a * a + b * b * 1.6 + c * c > r * r + 0.8 || azar.nextInt(9) == 0) continue;
            if (hay(x + a, y + t + b, z + c).canBeReplaced()) bloque(x + a, y + t + b, z + c, hojas(azar.nextInt(5) == 0 ? Blocks.AZALEA_LEAVES : Blocks.OAK_LEAVES));
        }
    }

    private void molino(int x, int z) {
        int h = alto(x, z);
        for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (int y = -4; y <= 11; y++) {
            double r = 3.9 - Math.max(0, y) * 0.09;
            if (Math.hypot(a, b) <= r) bloque(x + a, h + y, z + b, (y < 1 ? Blocks.COBBLESTONE : y > 10 ? Blocks.SPRUCE_PLANKS : Blocks.WHITE_TERRACOTTA).defaultBlockState());
        }
        for (int i = -7; i <= 7; i++) for (int s = -1; s <= 1; s += 2) {
            if (i == 0) continue;
            bloque(x - 5, h + 9 + i, z + i * s, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            if (Math.abs(i) > 2) bloque(x - 5, h + 9 + i, z + i * s + 1, Blocks.WHITE_WOOL.defaultBlockState());
        }
        bloque(x - 5, h + 9, z, Blocks.SPRUCE_LOG.defaultBlockState());
        bloque(x - 4, h + 9, z, Blocks.SPRUCE_LOG.defaultBlockState());
    }

    // --- Casas -----------------------------------------------------------------------------------

    /** Muros de adobe con entramado, puerta hacia la calle y tejado a dos aguas. {@code maciza}: nadie entra ni ve su interior. */
    private int casa(int x0, int z0, int x1, int z1, Direction puerta, int alto, Block pared, boolean maciza) {
        boolean ejeZ = puerta.getAxis() == Direction.Axis.X;
        int px = puerta == Direction.WEST ? x0 : puerta == Direction.EAST ? x1 : (x0 + x1) / 2, pz = puerta == Direction.NORTH ? z0 : puerta == Direction.SOUTH ? z1 : (z0 + z1) / 2;
        int y0 = alto(px + puerta.getStepX() * 2, pz + puerta.getStepZ() * 2);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean ex = x == x0 || x == x1, ez = z == z0 || z == z1;
            for (int y = Math.min(y0, alto(x, z)) - 3; y <= y0; y++) bloque(x, y, z, (ex || ez ? Blocks.COBBLESTONE : Blocks.PACKED_MUD).defaultBlockState());
            for (int y = y0 + 1; y <= y0 + alto; y++) {
                BlockState s = Blocks.AIR.defaultBlockState();
                int largo = ex ? z - z0 : x - x0;
                if (ex && ez) s = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
                else if (ex || ez) {
                    s = y == y0 + 1 ? Blocks.COBBLESTONE.defaultBlockState() : y == y0 + alto ? viga(ex) : largo % 3 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : pared.defaultBlockState();
                    if (y == y0 + 3 && largo % 3 == 1) s = maciza ? Blocks.BROWN_STAINED_GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState();
                }
                bloque(x, y, z, s);
            }
        }
        if (maciza) {
            // detrás de los postigos hay una luz: desde fuera parece habitada
            caja(x0 + 1, y0 + 1, z0 + 1, x1 - 1, y0 + alto, z1 - 1, Blocks.AIR.defaultBlockState());
            if (azar.nextInt(3) > 0) bloque((x0 + x1) / 2, y0 + 1, (z0 + z1) / 2, Blocks.LANTERN.defaultBlockState());
        }
        tejado(x0, z0, x1, z1, y0 + alto + 1, ejeZ, pared);
        puerta(px, y0 + 1, pz, puerta);
        entrada(px, y0, pz, puerta);
        farol(px + puerta.getStepX() + (ejeZ ? 0 : 2), y0 + 3, pz + puerta.getStepZ() + (ejeZ ? 2 : 0));
        return y0;
    }

    /** Cancela en la valla y vereda hasta la puerta. */
    private void entrada(int x, int y0, int z, Direction calle) {
        for (int i = 1; i < 6; i++) {
            int a = x + calle.getStepX() * i, b = z + calle.getStepZ() * i, h = alto(a, b);
            double d = fuera(a, b);
            if (d <= 0) return;
            bloque(a, h, b, Blocks.COARSE_DIRT.defaultBlockState());
            for (int y = h + 1; y <= h + 2; y++) bloque(a, y, b, Blocks.AIR.defaultBlockState());
            if (d <= 1) bloque(a, h + 1, b, Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue(net.minecraft.world.level.block.FenceGateBlock.FACING, calle));
        }
    }

    private static BlockState viga(boolean ejeZ) { return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, ejeZ ? Direction.Axis.Z : Direction.Axis.X); }

    /** {@code ejeZ}: la cumbrera corre a lo largo de Z. */
    private void tejado(int x0, int z0, int x1, int z1, int y, boolean ejeZ, Block pared) {
        int a0 = ejeZ ? x0 - 1 : z0 - 1, a1 = ejeZ ? x1 + 1 : z1 + 1, b0 = ejeZ ? z0 - 1 : x0 - 1, b1 = ejeZ ? z1 + 1 : x1 + 1;
        for (int i = 0; a0 + i <= a1 - i; i++) for (int b = b0; b <= b1; b++) {
            int a = a0 + i, c = a1 - i;
            Direction sube = ejeZ ? Direction.EAST : Direction.SOUTH;
            boolean cumbre = a == c, hastial = (b == b0 + 1 || b == b1 - 1);
            if (cumbre) poner(ejeZ, a, y - 1 + i, b, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
            else {
                poner(ejeZ, a, y - 1 + i, b, teja().setValue(StairBlock.FACING, sube));
                poner(ejeZ, c, y - 1 + i, b, teja().setValue(StairBlock.FACING, sube.getOpposite()));
            }
            if (hastial) for (int m = a + 1; m < c; m++) if (y - 1 + i >= y) poner(ejeZ, m, y - 1 + i, b, m == (a0 + a1) / 2 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : pared.defaultBlockState());
        }
    }

    private BlockState teja() { return (azar.nextInt(6) == 0 ? Blocks.DARK_OAK_STAIRS : Blocks.SPRUCE_STAIRS).defaultBlockState(); }

    private void poner(boolean ejeZ, int a, int y, int b, BlockState s) { bloque(ejeZ ? a : b, y, ejeZ ? b : a, s); }

    /** Cerrada, vista desde la calle. */
    void puerta(int x, int y, int z, Direction calle) {
        for (DoubleBlockHalf m : DoubleBlockHalf.values()) {
            bloque(x, y + (m == DoubleBlockHalf.UPPER ? 1 : 0), z, Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, calle).setValue(DoorBlock.HALF, m));
        }
    }

    private void farol(int x, int y, int z) {
        bloque(x, y, z, Blocks.SPRUCE_FENCE.defaultBlockState());
        bloque(x, y - 1, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    // --- Iglesia y cementerio -----------------------------------------------------------------------

    private BlockState sillar() {
        int n = azar.nextInt(12);
        return (n == 0 ? Blocks.MOSSY_STONE_BRICKS : n == 1 ? Blocks.CRACKED_STONE_BRICKS : n < 4 ? Blocks.ANDESITE : n < 6 ? Blocks.COBBLESTONE : Blocks.STONE_BRICKS).defaultBlockState();
    }

    private void iglesia() {
        int y0 = CERRO;
        // nave
        for (int x = 8; x <= 20; x++) for (int z = -12; z <= 14; z++) {
            for (int y = y0 - 3; y <= y0; y++) bloque(x, y, z, sillar());
            boolean muro = x == 8 || x == 20 || z == -12 || z == 14;
            for (int y = y0 + 1; y <= y0 + 9; y++) {
                boolean ventana = (x == 8 || x == 20) && Math.floorMod(z, 6) == 1 && y >= y0 + 4 && y <= y0 + 7;
                bloque(x, y, z, !muro ? Blocks.AIR.defaultBlockState() : ventana ? Blocks.GRAY_STAINED_GLASS.defaultBlockState() : sillar());
            }
        }
        for (int i = 0; i <= 7; i++) for (int z = -13; z <= 15; z++) {
            int a = 7 + i, c = 21 - i;
            if (a == c) bloque(a, y0 + 9 + i, z, Blocks.DEEPSLATE_TILES.defaultBlockState());
            else {
                bloque(a, y0 + 9 + i, z, Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
                bloque(c, y0 + 9 + i, z, Blocks.DEEPSLATE_TILE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
            }
            if (i > 0 && (z == -12 || z == 14)) for (int m = a + 1; m < c; m++) bloque(m, y0 + 9 + i, z, sillar());
        }
        // portada con arquivoltas y un ojo de vidrio
        for (int x = 12; x <= 16; x++) for (int y = 1; y <= 5; y++) {
            boolean hueco = Math.abs(x - 14) <= 1 && y <= 3 || x == 14 && y == 4;
            bloque(x, y0 + y, 15, hueco ? Blocks.AIR.defaultBlockState() : Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            if (hueco) bloque(x, y0 + y, 14, Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        bloque(14, y0 + 8, 14, Blocks.YELLOW_STAINED_GLASS.defaultBlockState());
        // torre
        for (int x = 1; x <= 7; x++) for (int z = 8; z <= 14; z++) {
            boolean muro = x == 1 || x == 7 || z == 8 || z == 14, esquina = (x == 1 || x == 7) && (z == 8 || z == 14);
            for (int y = y0 - 3; y <= y0; y++) bloque(x, y, z, sillar());
            for (int y = y0 + 1; y <= ALTO_TORRE + 8; y++) {
                boolean vano = muro && !esquina && y > ALTO_TORRE && y < ALTO_TORRE + 6;
                BlockState s = !muro && y != ALTO_TORRE && y != ALTO_TORRE + 7 ? Blocks.AIR.defaultBlockState() : y == ALTO_TORRE && !muro ? Blocks.SPRUCE_PLANKS.defaultBlockState() : sillar();
                if (vano) s = Blocks.AIR.defaultBlockState();
                if ((y == ALTO_TORRE - 1 || y == ALTO_TORRE + 8) && muro) s = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
                bloque(x, y, z, s);
            }
            if (muro && !esquina) muro(x, ALTO_TORRE + 1, z, Blocks.STONE_BRICK_WALL);
        }
        for (int i = 0; i <= 4; i++) for (int x = i; x <= 8 - i; x++) for (int z = 7 + i; z <= 15 - i; z++) {
            boolean borde = x == i || x == 8 - i || z == 7 + i || z == 15 - i;
            if (borde) bloque(x, ALTO_TORRE + 9 + i, z, (i == 4 ? Blocks.DEEPSLATE_TILES : Blocks.DEEPSLATE_TILE_SLAB).defaultBlockState());
            else if (i < 4) bloque(x, ALTO_TORRE + 9 + i, z, Blocks.DEEPSLATE_TILES.defaultBlockState());
        }
        for (int y = 0; y < 3; y++) muro(4, ALTO_TORRE + 14 + y, 11, Blocks.STONE_BRICK_WALL);
        // yugo de la campana
        caja(2, ALTO_TORRE + 6, 11, 6, ALTO_TORRE + 6, 11, viga(false));
        // escalera de mano por dentro, para que se vea por dónde se sube
        for (int y = y0 + 1; y < ALTO_TORRE; y += 5) bloque(4, y, 9, Blocks.LANTERN.defaultBlockState());
        // cepillo y arcón junto a la puerta
        bloque(10, y0 + 1, 16, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
    }

    private void cementerio() {
        int y = CERRO + 1;
        for (int x = -26; x <= -7; x += 4) for (int z = -5; z <= 19; z += 6) {
            if (Math.abs(x + 18) < 5 && Math.abs(z - 4) < 7 || Math.abs(x - FX) < 6 && Math.abs(z - FZ) < 5 || x > -9 && z > 12) continue;
            lapida(x, y, z);
        }
        for (int[] c : new int[][] {{-25, 16}, {-7, -5}}) {
            caja(c[0], y, c[1], c[0], y + 2, c[1], Blocks.POLISHED_ANDESITE.defaultBlockState());
            muro(c[0], y + 3, c[1], Blocks.STONE_BRICK_WALL);
        }
        // arco de la entrada
        for (int z : new int[] {16, 20}) caja(-4, y, z, -4, y + 3, z, Blocks.STONE_BRICKS.defaultBlockState());
        caja(-4, y + 4, 16, -4, y + 4, 20, Blocks.STONE_BRICKS.defaultBlockState());
        bloque(-4, y + 5, 18, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        muro(-4, y + 6, 18, Blocks.STONE_BRICK_WALL);
        entrada(true);
    }

    private void lapida(int x, int y, int z) {
        switch (azar.nextInt(4)) {
            case 0 -> muro(x, y, z, Blocks.COBBLESTONE_WALL);
            case 1 -> {
                bloque(x, y, z, Blocks.POLISHED_ANDESITE.defaultBlockState());
                bloque(x, y + 1, z, Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState());
            }
            default -> bloque(x, y, z, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
        }
        for (int i = 1; i <= 2; i++) bloque(x + i, y - 1, z, (azar.nextInt(3) == 0 ? Blocks.PODZOL : Blocks.COARSE_DIRT).defaultBlockState());
        if (azar.nextInt(4) == 0) bloque(x + 1, y, z, Blocks.DEAD_BUSH.defaultBlockState());
    }

    /** Cancela del cementerio. */
    void entrada(boolean cerrada) {
        for (int z = 17; z <= 19; z++) bloque(-4, CERRO + 1, z, cerrada ? Blocks.SPRUCE_FENCE.defaultBlockState().setValue(CrossCollisionBlock.NORTH, true).setValue(CrossCollisionBlock.SOUTH, true) : Blocks.AIR.defaultBlockState());
        caja(-4, CERRO, 17, -4, CERRO, 19, Blocks.COARSE_DIRT.defaultBlockState());
    }

    /** {@code honda}: 0, sin empezar; 1 o 2 bloques; 3, ya cubierta. La tierra amontonada la pone {@link Prologo#tumba}. */
    void tumba(int honda) {
        for (int x = TX; x < TX + 3; x++) {
            for (int y = CERRO - 3; y <= CERRO; y++) {
                boolean hueco = honda > 0 && honda < 3 && y > CERRO - honda;
                bloque(x, y, TZ, hueco ? Blocks.AIR.defaultBlockState() : (y == CERRO && honda == 0 ? Blocks.GRASS_BLOCK : Blocks.COARSE_DIRT).defaultBlockState());
            }
        }
    }

    /** Tres por dos, a plomo y sin una mota de tierra fuera. */
    void fosa(boolean abierta) {
        for (int x = FX - 1; x <= FX + 3; x++) for (int z = FZ - 1; z <= FZ + 2; z++) {
            boolean dentro = x >= FX && x < FX + 3 && z >= FZ && z < FZ + 2;
            for (int y = CERRO - FONDO; y <= CERRO; y++) {
                BlockState s = !abierta ? (y == CERRO ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState()
                        : dentro ? (y == CERRO - FONDO ? Blocks.BLACK_CONCRETE : Blocks.AIR).defaultBlockState()
                        : (y == CERRO ? Blocks.GRASS_BLOCK : y > CERRO - 4 ? Blocks.DIRT : y > CERRO - 7 ? Blocks.DEEPSLATE : Blocks.BLACK_CONCRETE).defaultBlockState();
                bloque(x, y, z, s);
            }
        }
        for (int y = 1; y <= 2; y++) for (int z = FZ; z <= FZ + 1; z++) {
            bloque(FX - 1, CERRO + y, z, (abierta ? Blocks.POLISHED_DIORITE : Blocks.AIR).defaultBlockState());
        }
    }

    // --- Plaza -------------------------------------------------------------------------------------

    private void plaza() {
        for (int x = -12; x <= 12; x++) for (int z = PZ - 12; z <= PZ + 12; z++) {
            if (Math.hypot(x, z - PZ) > PLAZA - 0.5) continue;
            int n = azar.nextInt(8);
            bloque(x, 0, z, (n < 4 ? Blocks.COBBLESTONE : n < 6 ? Blocks.ANDESITE : n == 6 ? Blocks.GRAVEL : Blocks.MOSSY_COBBLESTONE).defaultBlockState());
        }
        // pozo
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            boolean centro = x == 0 && z == 0;
            bloque(x, 1, PZ + z, (centro ? Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3) : Blocks.STONE_BRICKS.defaultBlockState()));
            if (!centro && x != 0 && z != 0) for (int y = 2; y <= 3; y++) muro(x, y, PZ + z, Blocks.SPRUCE_FENCE);
            bloque(x, 4, PZ + z, Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        casa(10, 90, 18, 98, Direction.WEST, 5, Blocks.MUD_BRICKS, true);
        casa(-19, 94, -10, 102, Direction.EAST, 5, Blocks.WHITE_TERRACOTTA, true);
        casa(-19, 105, -11, 112, Direction.EAST, 4, Blocks.CALCITE, true);
        // la tahona: un mostrador bajo un toldo y, dentro, tres camas
        int y0 = casa(11, 101, 21, 110, Direction.WEST, 5, Blocks.WHITE_TERRACOTTA, false);
        caja(11, y0 + 1, 103, 11, y0 + 3, 108, Blocks.AIR.defaultBlockState());
        caja(11, y0 + 1, 103, 11, y0 + 1, 108, Blocks.SPRUCE_PLANKS.defaultBlockState());
        for (int z = 101; z <= 110; z++) {
            for (int x = 9; x <= 10; x++) bloque(x, y0 + 4, z, (z % 2 == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).defaultBlockState());
        }
        for (int z : new int[] {101, 110}) for (int y = 1; y <= 3; y++) muro(9, y0 + y, z, Blocks.SPRUCE_FENCE);
        for (int z : new int[] {103, 105, 108}) bloque(11, y0 + 2, z, Blocks.BROWN_CARPET.defaultBlockState());
        for (int z = 105; z <= 108; z++) for (int y = 1; y <= 3; y++) bloque(20, y0 + y, z, Blocks.BRICKS.defaultBlockState());
        bloque(20, y0 + 1, 106, Blocks.FURNACE.defaultBlockState().setValue(net.minecraft.world.level.block.FurnaceBlock.FACING, Direction.WEST).setValue(net.minecraft.world.level.block.FurnaceBlock.LIT, true));
        for (int z = 101 + 1; z <= 109; z++) bloque(15, y0 + 4, z, viga(true));
        for (int z : new int[] {103, 105, 107}) cama(17, y0 + 1, z, Direction.EAST, Blocks.BROWN_BED);
        bloque(16, y0 + 1, 109, Blocks.BARREL.defaultBlockState());
        bloque(16, y0 + 2, 109, Blocks.LANTERN.defaultBlockState());
        for (int[] p : new int[][] {{-8, 96}, {-9, 97}, {7, 112}}) bloque(p[0], 1, p[1], Blocks.BARREL.defaultBlockState());
        bloque(-8, 1, 111, Blocks.HAY_BLOCK.defaultBlockState());
        bloque(-9, 1, 110, Blocks.HAY_BLOCK.defaultBlockState());
        // banco de los viejos, contra la segunda casa, y mesa del prestamista
        for (int z = 53; z <= 54; z++) bloque(7, alto(6, 54) + 1, z, Blocks.SPRUCE_SLAB.defaultBlockState());
        int yg = alto(10, 70);
        for (int z = 69; z <= 70; z++) bloque(10, yg + 1, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        bloque(10, yg + 2, 69, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
    }

    static final Vec3 BANCO = new Vec3(7.5, 0, 53.5), GIL = new Vec3(11.4, 0, 70), MOSTRADOR = new Vec3(12.6, 0, 105.5);

    void cama(int x, int y, int z, Direction cabeza, Block b) {
        BlockState s = b.defaultBlockState().setValue(BedBlock.FACING, cabeza);
        bloque(x, y, z, s.setValue(BedBlock.PART, BedPart.FOOT));
        bloque(x + cabeza.getStepX(), y, z + cabeza.getStepZ(), s.setValue(BedBlock.PART, BedPart.HEAD));
    }

    /** Pilar de piedra con velas, a la salida de la plaza. */
    private void humilladero() {
        int x = -14, z = 127, y = 1;
        caja(x, y, z, x, y + 2, z, Blocks.STONE_BRICKS.defaultBlockState());
        bloque(x, y + 3, z, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
        muro(x, y + 4, z, Blocks.STONE_BRICK_WALL);
        for (int i = -1; i <= 1; i++) {
            bloque(x + 1, y, z + i, Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
            bloque(x + 1, y + 1, z + i, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2 + Math.floorMod(i, 3)).setValue(CandleBlock.LIT, i != 0));
        }
    }

    static final Vec3 MENCIA = new Vec3(2.5, 1, 143.9);

    /** Sin contraventanas: desde la calle se ve la mesa puesta para dos. */
    private void mencia() {
        int y0 = casa(-2, 139, 6, 147, Direction.WEST, 4, Blocks.WHITE_TERRACOTTA, false);
        caja(-2, y0 + 2, 141, -2, y0 + 3, 145, Blocks.AIR.defaultBlockState());
        caja(-2, y0 + 1, 141, -2, y0 + 1, 145, Blocks.COBBLESTONE.defaultBlockState());
        puerta(-2, y0 + 1, 146, Direction.WEST);
        for (int z = 143; z <= 144; z++) bloque(1, y0 + 1, z, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        bloque(1, y0 + 1, 141, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
        bloque(1, y0 + 1, 145, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
        bloque(5, y0 + 1, 140, Blocks.LANTERN.defaultBlockState());
        bloque(1, y0 + 3, 143, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        bloque(1, y0 + 4, 143, viga(false));
        cama(4, y0 + 1, 145, Direction.EAST, Blocks.BLACK_BED);
        cama(4, y0 + 1, 146, Direction.EAST, Blocks.BLACK_BED);
    }

    // --- Casa de los hermanos -----------------------------------------------------------------------

    /** Mesa en el centro, lumbre a poniente y dos camas al fondo. */
    private void hogar() {
        casa(0, 174, 13, 186, Direction.NORTH, 4, Blocks.MUD_BRICKS, false);
        for (int x = 1; x <= 12; x++) for (int z = 175; z <= 185; z++) bloque(x, 0, z, (azar.nextInt(4) == 0 ? Blocks.COARSE_DIRT : azar.nextInt(3) == 0 ? Blocks.ROOTED_DIRT : Blocks.PACKED_MUD).defaultBlockState());
        for (int x = 1; x <= 12; x++) for (int z : new int[] {178, 182}) bloque(x, 4, z, viga(false));
        caja(5, 1, 179, 7, 1, 179, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        bloque(6, 2, 179, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
        // cinco asientos: dos son suyos
        for (int[] s : new int[][] {{5, 177}, {7, 177}, {3, 179}, {9, 179}, {6, 181}}) bloque(s[0], 1, s[1], Blocks.SPRUCE_SLAB.defaultBlockState());
        for (int z = 177; z <= 181; z++) for (int y = 1; y <= 4; y++) if (z != 179 || y > 2) bloque(1, y, z, Blocks.COBBLESTONE.defaultBlockState());
        bloque(1, 1, 179, Blocks.CAMPFIRE.defaultBlockState());
        cama(8, 1, 184, Direction.SOUTH, Blocks.BROWN_BED);
        cama(11, 1, 184, Direction.SOUTH, Blocks.BROWN_BED);
        bloque(12, 1, 184, Blocks.BARREL.defaultBlockState());
        bloque(12, 2, 184, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
        bloque(12, 1, 176, Blocks.CRAFTING_TABLE.defaultBlockState());
        bloque(12, 1, 178, Blocks.CAULDRON.defaultBlockState());
        bloque(2, 1, 184, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
    }

    static final Vec3 SILLA_DAVID = new Vec3(7.5, 1.5, 177.5), SILLA_DANIEL = new Vec3(6.5, 1.5, 181.5);
    static final Vec3 CAMA_DAVID = new Vec3(8.5, 1.57, 184.12), CAMA_DANIEL = new Vec3(11.5, 1.57, 184.12);

    void hogarAbierto(boolean si) {
        if (si) caja(6, 1, 174, 6, 2, 174, Blocks.AIR.defaultBlockState());
        else puerta(6, 1, 174, Direction.NORTH);
    }

    // --- Lugares que no son del pueblo ----------------------------------------------------------------

    private void cuarto() {
        int[] c = CUARTO;
        caja(c[0], c[1], c[2], c[3], c[4], c[5], Blocks.BLACK_CONCRETE.defaultBlockState());
        caja(c[0] + 1, c[1] + 1, c[2] + 1, c[3] - 1, c[4] - 1, c[5] - 1, Blocks.AIR.defaultBlockState());
        caja(c[0] + 1, c[1] + 1, c[2] + 1, c[3] - 1, c[1] + 1, c[2] + 1, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 9));
    }

    /** Pozo hondo de paredes rotas: arriba tierra y raíces, luego ataúdes y, al final, piedra negra. */
    private void sima() {
        int cx = SIMA[0], cz = SIMA[1], r = SIMA[2], tramo = SIMA_ALTA - SIMA_BAJA;
        for (int y = SIMA_BAJA; y <= SIMA_ALTA; y++) {
            float hondo = (SIMA_ALTA - y) / (float) tramo;
            for (int x = -r - 2; x <= r + 2; x++) for (int z = -r - 2; z <= r + 2; z++) {
                double d = Math.hypot(x, z), pared = r + Math.sin(y * 0.31 + Math.atan2(z, x) * 3) * 0.9;
                if (d < pared || d > pared + 1.5) continue;
                int n = azar.nextInt(10);
                Block b = hondo + (n - 5) * 0.015 < 0.24 ? (n < 5 ? Blocks.DIRT : n < 8 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT)
                        : hondo + (n - 5) * 0.015 < 0.6 ? (n < 6 ? Blocks.DEEPSLATE : n < 8 ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE)
                        : (n < 6 ? Blocks.BLACKSTONE : n < 9 ? Blocks.BASALT : Blocks.SOUL_SOIL);
                bloque(cx + x, y, cz + z, b.defaultBlockState());
            }
            if (y % 9 == 0) bloque(cx + (int) Math.round(Math.cos(y * 1.7) * (r - 1)), y, cz + (int) Math.round(Math.sin(y * 1.7) * (r - 1)), Blocks.SOUL_LANTERN.defaultBlockState());
            double a = y * 2.4;
            // raíces que cruzan y ataúdes que asoman de la pared
            if (hondo < 0.34 && y % 5 == 0) for (int i = 3; i <= r; i++) bloque(cx + (int) Math.round(Math.cos(a) * i), y - (r - i) / 2, cz + (int) Math.round(Math.sin(a) * i), Blocks.MANGROVE_ROOTS.defaultBlockState());
            if (hondo > 0.28 && hondo < 0.72 && y % 7 == 0) {
                boolean ejeX = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a));
                for (int i = 4; i <= r; i++) {
                    int x = ejeX ? (int) Math.signum(Math.cos(a)) * i : 0, z = ejeX ? 0 : (int) Math.signum(Math.sin(a)) * i;
                    bloque(cx + x, y, cz + z, Blocks.DARK_OAK_PLANKS.defaultBlockState());
                    bloque(cx + x, y + 1, cz + z, Blocks.DARK_OAK_SLAB.defaultBlockState());
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            int y = SIMA_BAJA + 22 + i * 13, x = cx + (int) Math.round(Math.cos(i * 2.2) * 5), z = cz + (int) Math.round(Math.sin(i * 2.2) * 5);
            for (int k = 1; k <= 7; k++) bloque(x, y + k, z, Blocks.CHAIN.defaultBlockState());
            bloque(x, y, z, com.nueveabismos.Registros.CAMPANA.get().defaultBlockState());
        }
    }

    // --- Ayudas ------------------------------------------------------------------------------------

    /** Hierba de verano y sin la ceniza ni los lamentos de los abismos. */
    private void bioma() {
        var b = mundo.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(ResourceKey.create(Registries.BIOME, NueveAbismos.id("hondovalle")));
        List<net.minecraft.world.level.chunk.ChunkAccess> todos = new ArrayList<>();
        for (int x = origen.getX() - 28 - LEJOS >> 4; x <= origen.getX() + SIMA[0] + 12 >> 4; x++) for (int z = origen.getZ() - 8 - LEJOS >> 4; z <= origen.getZ() + 184 + LEJOS >> 4; z++) {
            LevelChunk c = mundo.getChunk(x, z);
            if (c.getNoiseBiome(c.getPos().getMinBlockX() >> 2, 16, c.getPos().getMinBlockZ() >> 2).is(b)) continue;
            c.fillBiomesFromNoise((i, j, k, s) -> b, mundo.getChunkSource().randomState().sampler());
            c.setUnsaved(true);
            todos.add(c);
        }
        mundo.getChunkSource().chunkMap.resendBiomesForChunks(todos);
    }

    void caja(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) bloque(x, y, z, s);
    }

    void bloque(int x, int y, int z, BlockState s) {
        if (destino != null) {
            destino.poner(x, y, z, s);
            return;
        }
        BlockPos p = origen.offset(x, y, z);
        mundo.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (s.getBlock() instanceof WallBlock || s.getBlock() instanceof CrossCollisionBlock) uniones.add(p);
    }
}
