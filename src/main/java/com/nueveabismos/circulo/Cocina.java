package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Octavo.cadena;
import static com.nueveabismos.circulo.Octavo.lona;
import static com.nueveabismos.circulo.Octavo.tramoya;
import static com.nueveabismos.circulo.Octavo.tronco;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;

import com.nueveabismos.Registros;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. La casa de los hermanos en el octavo círculo: la calle pintada, la cocina (la del prólogo), la enorme y lo que hay detrás. */
final class Cocina {
    /** Algo de la cocina que puede cambiar: desde dónde se señala, cómo ha de estar y cómo está cuando está mal. */
    record Cosa(double x, double z, Map<Long, BlockState> bien, Map<Long, BlockState> mal) {}

    private Cocina() {}

    static void apuntar() {
        Ganchos.accion("faltas", Faltas::new);
        Ganchos.adorno("calleja", Cocina::calleja);
        Ganchos.adorno("cocina", Cocina::cocina);
        Ganchos.adorno("cocina_grande", Cocina::grande);
        Ganchos.adorno("trasera", Cocina::trasera);
    }

    private static BlockState silla(Direction d, int tipo) { return Registros.SILLA.get().de(d, tipo); }
    private static BlockState ajuar(Direction d, int tipo) { return Registros.AJUAR.get().de(d, tipo); }
    private static BlockState cama(Block q, BedPart p) { return b(q).setValue(BedBlock.FACING, Direction.SOUTH).setValue(BedBlock.PART, p); }

    // --- La cocina ---------------------------------------------------------------------------------------

    private static Cosa cosa(Sala s, double x, double z, Object... que) {
        Map<Long, BlockState> bien = new LinkedHashMap<>(), mal = new LinkedHashMap<>();
        for (int i = 0; i < que.length; i += 5) {
            long p = BlockPos.asLong(s.x + (int) que[i], s.y + (int) que[i + 1], s.z + (int) que[i + 2]);
            bien.put(p, (BlockState) que[i + 3]);
            mal.put(p, (BlockState) que[i + 4]);
        }
        return new Cosa(x, z, bien, mal);
    }

    /** Lo que se puede cambiar de sitio o de aspecto. Las mismas en todas las cocinas. */
    static List<Cosa> cosas(Sala s) {
        BlockState aire = b(Blocks.AIR), vidrio = b(Blocks.YELLOW_STAINED_GLASS), adobe = b(Blocks.MUD_BRICKS);
        return List.of(
                // la silla de la toquilla, caída
                cosa(s, 4, -1, 3, 1, 0, silla(Direction.WEST, 1), silla(Direction.NORTH, 3)),
                // la lumbre, azul
                cosa(s, 6, 2, 8, 1, 1, b(Blocks.CAMPFIRE), b(Blocks.SOUL_CAMPFIRE)),
                // dos velas en la mesa, o cuatro
                cosa(s, -1, 3, 0, 2, 0, b(Blocks.CANDLE).setValue(BlockStateProperties.CANDLES, 2), b(Blocks.RED_CANDLE).setValue(BlockStateProperties.CANDLES, 4)),
                // una de las mantas
                cosa(s, -5, 3, -4, 1, 5, cama(Blocks.BROWN_BED, BedPart.FOOT), cama(Blocks.RED_BED, BedPart.FOOT), -4, 1, 6, cama(Blocks.BROWN_BED, BedPart.HEAD), cama(Blocks.RED_BED, BedPart.HEAD)),
                // la ventana, tapiada
                cosa(s, -7, -1, -9, 2, -2, vidrio, adobe, -9, 3, -2, vidrio, adobe, -9, 2, -1, vidrio, adobe, -9, 3, -1, vidrio, adobe),
                // el puchero, o un montón de caretas
                cosa(s, 5, -4, 7, 1, -5, ajuar(Direction.WEST, 0), tramoya(Direction.WEST, 3)),
                // el vestido, o alguien con hábito
                cosa(s, -4, -5, -4, 1, -7, Vestuario.percha(Direction.NORTH, 0), Vestuario.percha(Direction.NORTH, 3)),
                // la cesta de la labor, encima del baúl o en el suelo, y en su lugar una careta que mira
                cosa(s, 5, 5, 7, 2, 6, ajuar(Direction.WEST, 3), aire, 7, 3, 6, aire, Registros.CARETA.get().de(Direction.WEST, 0)));
    }

    /** Mesa en el centro, lumbre a un lado, dos camas al fondo: la del prólogo, con lo que recuerdan de antes. */
    private static void cocina(Obra o, Sala s) {
        // entramado: postes en los muros y vigas en el techo
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x;
            for (int y = 1; y < s.muro; y++) if (Math.floorMod(a, 4) == 3 && !o.hay(p.getX() + d.getStepX(), s.y + 1, p.getZ() + d.getStepZ()).isAir()) o.bloque(p.getX() + d.getStepX(), s.y + y, p.getZ() + d.getStepZ(), tronco(Direction.Axis.Y));
        });
        for (int z = -5; z <= 5; z += 5) for (int x = -s.ancho; x <= s.ancho; x++) hueco(o, s.x + x, s.y + s.muro - 1, s.z + z, tronco(Direction.Axis.X));
        for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y + 1, s.z, b(Blocks.SPRUCE_PLANKS));
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l, s.y + 2, s.z, ajuar(l > 0 ? Direction.NORTH : Direction.SOUTH, 1));
        o.bloque(s.x - 3, s.y + 1, s.z, silla(Direction.EAST, 0));
        o.bloque(s.x, s.y + 1, s.z - 2, silla(Direction.SOUTH, 0));
        o.bloque(s.x, s.y + 1, s.z + 2, silla(Direction.NORTH, 2));
        // el hogar, metido en la pared
        for (int z = -1; z <= 3; z++) for (int y = 1; y < s.muro; y++) if (z == -1 || z == 3 || y > 2) o.bloque(s.x + 8, s.y + y, s.z + z, b(y == 3 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.COBBLESTONE));
        for (int z = 0; z <= 2; z++) for (int y = 1; y <= 2; y++) o.bloque(s.x + 9, s.y + y, s.z + z, b(Blocks.BLACKSTONE));
        for (int z = 0; z <= 2; z += 2) o.bloque(s.x + 8, s.y + 1, s.z + z, b(Blocks.SPRUCE_LOG));
        for (int z = 0; z <= 2; z++) o.bloque(s.x + 7, s.y + 4, s.z + z, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        for (int z = 0; z <= 2; z += 2) o.bloque(s.x + 7, s.y + 5, s.z + z, ajuar(Direction.WEST, 2));
        o.bloque(s.x + 8, s.y + 1, s.z - 5, b(Blocks.BARREL));
        o.bloque(s.x + 8, s.y + 2, s.z - 5, ajuar(Direction.WEST, 2));
        o.bloque(s.x + 8, s.y + 1, s.z - 6, b(Blocks.CAULDRON));
        // la otra cama, el baúl y lo que hay por las paredes
        o.bloque(s.x - 7, s.y + 1, s.z + 5, cama(Blocks.BROWN_BED, BedPart.FOOT));
        o.bloque(s.x - 7, s.y + 1, s.z + 6, cama(Blocks.BROWN_BED, BedPart.HEAD));
        o.bloque(s.x - 6, s.y + 1, s.z + 7, b(Blocks.BARREL));
        o.bloque(s.x + 7, s.y + 1, s.z + 6, b(Blocks.BARREL));
        o.bloque(s.x + 6, s.y + 1, s.z + 7, b(Blocks.CRAFTING_TABLE));
        for (int k = 2; k <= 4; k++) hueco(o, s.x - 4 - k, s.y + 1, s.z - 7, k == 3 ? b(Blocks.HAY_BLOCK) : b(Blocks.BARREL));
        hueco(o, s.x - 4, s.y + 4, s.z, colgado());
        hueco(o, s.x + 4, s.y + 4, s.z + 5, colgado());
        hueco(o, s.x + 4, s.y + 4, s.z - 5, colgado());
        for (Cosa q : cosas(s)) q.bien.forEach((p, v) -> o.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), v));
        // en la primera, alguien ha dejado las velas encendidas
        if (o.puertas.containsKey("velas_una")) return;
        o.bloque(s.x, s.y + 2, s.z, vela(2));
        o.decorado("velas_una", Map.of(BlockPos.asLong(s.x, s.y + 2, s.z), b(Blocks.CANDLE).setValue(BlockStateProperties.CANDLES, 2)));
    }

    // --- La calle ----------------------------------------------------------------------------------------

    /** Una fachada pintada en una tabla: entramado, ventanas con luz y tejado en punta. Fuera de ella, noche. */
    private static BlockState fachada(int a, int y, int cual) {
        int ancho = 9, m = Math.abs(a - ancho / 2), alto = 5 + cual % 2;
        if (y <= alto) {
            if (a == 0 || a == ancho - 1 || y == alto) return b(Blocks.STRIPPED_DARK_OAK_WOOD);
            if (y <= 2 && m == 0) return b(Blocks.SPRUCE_PLANKS);
            if (y == 3 && m == 2 || y == 4 && m == 2 && cual % 3 == 0) return b(cual % 4 == 3 ? Blocks.BLACK_CONCRETE : Blocks.OCHRE_FROGLIGHT);
            return b(y == 1 ? Blocks.COBBLESTONE : cual % 3 == 0 ? Blocks.WHITE_TERRACOTTA : cual % 3 == 1 ? Blocks.MUD_BRICKS : Blocks.CALCITE);
        }
        int k = y - alto - 1;
        return k <= ancho / 2 - m ? b(k == ancho / 2 - m ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS) : null;
    }

    private static BlockState noche(int x, int y, int z) { return b(Tema.azar(x, y, z, 871, 70) == 0 ? Blocks.OCHRE_FROGLIGHT : y < 6 + 2 * Math.sin((x + z) * 0.3) ? Blocks.GREEN_TERRACOTTA : Blocks.BLUE_CONCRETE); }

    /** La calle del pueblo, de noche y en una sola tabla: casas sin fondo, árboles recortados y una luna que cuelga de una cadena. */
    private static void calleja(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z + s.largo : p.getX() - s.x + 40, casa = Math.floorDiv(a, 11), en = Math.floorMod(a, 11);
            for (int y = 1; y < s.muro; y++) {
                int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
                if (o.hay(x, s.y + y, z).isAir()) continue;
                BlockState q = d.getAxis() == Direction.Axis.X && en < 9 ? fachada(en, y, casa * 2 + (d == Direction.EAST ? 1 : 0)) : null;
                o.bloque(x, s.y + y, z, q != null ? q : noche(x, y, z));
            }
        });
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (Math.abs(x + 1.5 * Math.sin(z * 0.25)) < 3) o.bloque(px, s.y, pz, b(azar(px, pz, 872, 4) == 0 ? Blocks.COBBLESTONE : Blocks.GRAVEL));
            else if (Math.abs(x) > 7) o.bloque(px, s.y, pz, b(azar(px, pz, 873, 5) == 0 ? Blocks.GREEN_WOOL : Blocks.MOSS_BLOCK));
            if (azar(px, pz, 874, 60) == 0) o.bloque(px, s.y + s.muro, pz, b(Blocks.OCHRE_FROGLIGHT));
        }
        // la casa: esta sí tiene puerta, y luz por debajo
        int fz = s.z + s.largo;
        for (int x = -7; x <= 7; x++) for (int y = 1; y <= 12; y++) {
            int m = Math.abs(x);
            if (m <= 1 && y <= 3 || y > 5 && y - 5 > 8 - m) continue;
            BlockState q = y > 5 ? b(y - 5 == 8 - m ? Blocks.DARK_OAK_PLANKS : m == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.MUD_BRICKS)
                    : m == 7 || m == 2 || y == 5 ? b(Blocks.STRIPPED_DARK_OAK_WOOD) : y == 3 && (m == 4 || m == 5) ? b(Blocks.OCHRE_FROGLIGHT) : b(y == 1 ? Blocks.COBBLESTONE : Blocks.MUD_BRICKS);
            o.bloque(s.x + x, s.y + y, fz, q);
        }
        for (int l = -1; l <= 1; l += 2) {
            for (int y = 1; y <= 3; y++) hueco(o, s.x + l * 3, s.y + y, fz - 2, b(y == 3 ? Blocks.LANTERN : Blocks.SPRUCE_FENCE));
            // árboles y setos recortados, con su pie de madera por detrás
            for (int z = -12; z <= 8; z += 10) {
                int cx = s.x + l * 9, pz = s.z + z + (l > 0 ? 0 : 5);
                for (int a = -2; a <= 2; a++) for (int y = 1; y <= 8; y++) {
                    boolean tronco = a == 0 && y <= 4, copa = Math.hypot(a, (y - 5.5) * 0.8) < 2.3;
                    if (!tronco && !copa) continue;
                    hueco(o, cx + a, s.y + y, pz, b(copa ? (a + y) % 3 == 0 ? Blocks.LIME_TERRACOTTA : Blocks.GREEN_CONCRETE : Blocks.BROWN_CONCRETE));
                    if (a == 0 && y <= 6) hueco(o, cx, s.y + y, pz + 1, tronco(Direction.Axis.Y));
                }
                hueco(o, cx + 1, s.y + 1, pz + 1, tramoya(Direction.NORTH, 0));
            }
        }
        // la luna: un disco con cara
        for (int a = -3; a <= 3; a++) for (int k = -3; k <= 3; k++) {
            if (Math.hypot(a, k) > 3.3) continue;
            boolean ojo = k == 1 && Math.abs(a) == 1, boca = k == -1 && Math.abs(a) <= 1;
            hueco(o, s.x + 7 + a, s.y + 10 + k, s.z + 9, b(ojo || boca ? Blocks.BLACK_CONCRETE : Math.hypot(a, k) > 2.6 ? Blocks.SMOOTH_QUARTZ : Blocks.PEARLESCENT_FROGLIGHT));
        }
        cadena(o, s.x + 7, s.y + 14, s.y + s.muro, s.z + 9);
        for (int i = 0; i < 9; i++) {
            int x = s.x - 10 + azar(i, 7, 875, 21), z = s.z - 15 + i * 3;
            cadena(o, x, s.y + 12, s.y + s.muro, z);
            hueco(o, x, s.y + 11, z, b(i % 3 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.SMOOTH_QUARTZ));
        }
    }

    // --- La grande ---------------------------------------------------------------------------------------

    /** Una silla en la que haría falta una escalera. {@code l}: de qué lado tiene el respaldo. */
    private static void sillon(Obra o, int cx, int y0, int cz, int l, boolean toquilla) {
        for (int a = -4; a <= 4; a++) for (int c = -4; c <= 4; c++) {
            boolean pata = Math.abs(a) >= 3 && Math.abs(c) >= 3, respaldo = a * l >= 3;
            if (pata) for (int y = 1; y <= (respaldo ? 20 : 7); y++) o.bloque(cx + a, y0 + y, cz + c, b(Blocks.STRIPPED_DARK_OAK_WOOD));
            o.bloque(cx + a, y0 + 8, cz + c, b(Math.abs(a) == 4 || Math.abs(c) == 4 ? Blocks.STRIPPED_DARK_OAK_WOOD : (a + c) % 2 == 0 ? Blocks.HAY_BLOCK : Blocks.YELLOW_TERRACOTTA));
            if (a * l == 4 && !pata) for (int y : new int[] {12, 13, 17, 18}) o.bloque(cx + a, y0 + y, cz + c, b(Blocks.DARK_OAK_PLANKS));
            if (toquilla && a * l == 3) for (int y = 11; y <= 19; y++) if (y > 11 + azar(c, cz, 876, 3)) o.bloque(cx + a, y0 + y, cz + c, b((c + y) % 5 == 0 ? Blocks.LIGHT_BLUE_WOOL : Blocks.BLUE_WOOL));
        }
    }

    /** La misma cocina vista por un niño: sillas como torres, una chimenea en la que se cabe de pie y una aguja del tamaño de una lanza. En medio, la mesa de verdad. */
    private static void grande(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x;
            for (int y = 1; y < s.muro; y++) {
                int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
                if (o.hay(x, s.y + y, z).isAir()) continue;
                if (Math.floorMod(a, 12) >= 10 || y % 12 == 0) o.bloque(x, s.y + y, z, b(Blocks.STRIPPED_DARK_OAK_WOOD));
                // un ventanal a cada lado, con la noche pintada
                if (d.getAxis() == Direction.Axis.X && Math.abs(a) <= 5 && y >= 11 && y <= 19) o.bloque(x, s.y + y, z, Math.abs(a) == 5 || a == 0 || y == 11 || y == 19 || y == 15 ? b(Blocks.STRIPPED_DARK_OAK_WOOD) : noche(x, y + 6, z));
            }
        });
        for (int z = -18; z <= 18; z += 9) for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y <= 2; y++) hueco(o, s.x + x, s.y + s.muro - y, s.z + z, tronco(Direction.Axis.X));
        for (int l = -1; l <= 1; l += 2) {
            sillon(o, s.x + l * 18, s.y, s.z - 11, l, l > 0);
            sillon(o, s.x + l * 18, s.y, s.z + 10, l, false);
        }
        // la chimenea
        int fz = s.z + s.largo;
        for (int x = -9; x <= 9; x++) for (int y = 1; y < s.muro; y++) for (int z = -3; z <= 0; z++) {
            int m = Math.abs(x);
            boolean vano = m <= 5 && y <= 8;
            if (vano && z < 0 || vano && m <= 1 && y <= 4 || y > 12 && m > 9 - (y - 12) / 3) continue;
            boolean repisa = y >= 10 && y <= 11;
            if (repisa || z > -3 || m <= 9 && y > 11) o.bloque(s.x + x, s.y + y, fz + z, b(vano ? Blocks.BLACKSTONE : repisa ? Blocks.STRIPPED_DARK_OAK_WOOD : azar(x, y, 877, 4) == 0 ? Blocks.ANDESITE : Blocks.COBBLESTONE));
        }
        for (int l = -1; l <= 1; l += 2) {
            for (int x = 2; x <= 5; x++) for (int z = -2; z <= -1; z++) {
                o.bloque(s.x + l * x, s.y, fz + z, b(Registros.RESCOLDO.get()));
                o.bloque(s.x + l * x, s.y + 1, fz + z, x == 3 && z == -1 ? b(Blocks.SPRUCE_LOG) : b(Registros.LLAMA.get()));
            }
            for (int y = 1; y <= 3; y++) o.bloque(s.x + l * 7, s.y + 11 + y, fz - 3, b(y == 3 ? Blocks.OCHRE_FROGLIGHT : Blocks.SMOOTH_QUARTZ));
        }
        // la olla cuelga delante, y se aparta hacia arriba
        int oz = fz - 6;
        Map<Long, BlockState> olla = new LinkedHashMap<>();
        for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) for (int y = 1; y <= 6; y++) {
            double d = Math.hypot(x, z * 1.2), r = y == 1 ? 2.8 : y == 6 ? 4.3 : 3.9;
            if (d > r || y > 1 && d < r - 1.3) continue;
            BlockState v = b(y == 6 || y == 5 && d > 3.4 ? Blocks.POLISHED_BLACKSTONE : Blocks.BLACKSTONE);
            o.bloque(s.x + x, s.y + y, oz + z, v);
            olla.putIfAbsent(BlockPos.asLong(s.x + x, s.y + y, oz + z), b(Blocks.AIR));
            olla.put(BlockPos.asLong(s.x + x, s.y + y + 11, oz + z), v);
        }
        for (int y = 7; y < s.muro; y++) {
            o.bloque(s.x, s.y + y, oz, b(Blocks.CHAIN));
            if (y <= 11) olla.putIfAbsent(BlockPos.asLong(s.x, s.y + y, oz), b(Blocks.AIR));
        }
        o.decorado("olla", olla);
        // la mesa de siempre, puesta para cuatro
        int mz = s.z + 7;
        for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y + 1, mz, b(Blocks.SPRUCE_PLANKS));
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l, s.y + 2, mz, ajuar(l > 0 ? Direction.NORTH : Direction.SOUTH, 1));
        o.bloque(s.x, s.y + 2, mz, vela(2));
        o.bloque(s.x + 3, s.y + 1, mz, silla(Direction.WEST, 1));
        o.bloque(s.x - 3, s.y + 1, mz, silla(Direction.EAST, 0));
        o.bloque(s.x, s.y + 1, mz - 2, silla(Direction.SOUTH, 0));
        o.bloque(s.x, s.y + 1, mz + 2, silla(Direction.NORTH, 2));
        // la aguja, clavada en el suelo, y su hilo hasta el techo
        for (int k = 0; k <= 13; k++) o.bloque(s.x - 20 + k / 4, s.y + 1 + k, s.z, b(k == 12 ? Blocks.BLACK_CONCRETE : Blocks.IRON_BLOCK));
        for (int k = 0; k <= 16; k++) hueco(o, s.x - 17 - k / 6, s.y + 13 + (int) (k * 0.6), s.z + k / 5, b(Blocks.LIGHT_BLUE_WOOL));
        // un plato y una cuchara apoyados en la otra pared
        for (int a = -5; a <= 5; a++) for (int k = 0; k <= 10; k++) {
            double d = Math.hypot(a, k - 5);
            if (d <= 5.2) o.bloque(s.x + 23 - (k < 4 ? 1 : 0), s.y + 1 + k, s.z + a, b(d > 4 ? Blocks.BROWN_TERRACOTTA : d > 3 ? Blocks.TERRACOTTA : Blocks.ORANGE_TERRACOTTA));
        }
        // migas
        for (int i = 0, van = 0; i < 60 && van < 8; i++) {
            int x = s.x - 21 + azar(i, 8, 878, 43), z = s.z - 21 + azar(i, 9, 879, 38);
            if (Math.hypot(x - s.x, z - s.z) < 13 || !o.libre(s, x, z, 1)) continue;
            van++;
            o.bloque(x, s.y + 1, z, b(van % 2 == 0 ? Blocks.MUSHROOM_STEM : Blocks.PACKED_MUD));
        }
    }

    /** Detrás de la chimenea: el revés del decorado, con sus puntales. */
    private static void trasera(Obra o, Sala s) {
        int fz = s.z - s.largo;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) if (Math.abs(x) > 2 || y > 5) hueco(o, s.x + x, s.y + y, fz, x % 5 == 0 || y % 6 == 0 ? b(Blocks.STRIPPED_SPRUCE_LOG) : lona());
        for (int l = -1; l <= 1; l += 2) for (int x = 5; x <= 10; x += 5) for (int k = 1; k <= 5; k++) hueco(o, s.x + l * x, s.y + 6 - k, fz + k, tronco(Direction.Axis.Y));
        for (int i = 0, van = 0; i < 60 && van < 9; i++) {
            int x = s.x - 10 + azar(i, 10, 880, 21), z = s.z - 3 + azar(i, 11, 881, 11);
            if (!o.libre(s, x, z, 0)) continue;
            o.bloque(x, s.y + 1, z, van++ % 3 == 0 ? silla(cualquiera(x, z), van % 4) : van % 3 == 1 ? tramoya(cualquiera(x, z), 1) : Vestuario.percha(Direction.NORTH, van % 4));
        }
    }
}
