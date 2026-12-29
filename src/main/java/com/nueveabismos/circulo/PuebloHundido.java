package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Hondovalle;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * ALTO: destripa la historia. El pueblo del prólogo, el mismo bloque a bloque, pero en el fondo del pantano y del revés: la casa queda hacia -Z y la
 * iglesia hacia +Z. Aquí todo se mide como en {@link Hondovalle}; {@link #x} y {@link #z} lo pasan al círculo. Lo levanta el adorno de la sala de la plaza.
 */
final class PuebloHundido {
    /** Lo que mide el pueblo desde su origen hasta la plaza. */
    static final int PLAZA = 104;
    /** Restos tras los que caben dos agachados, a los lados de la calle: z del pueblo y lado. El sigilo cuenta con ellos. */
    static final int[][] COBIJOS = {{122, 1}, {129, -1}, {137, 1}, {145, -1}, {153, 1}, {161, -1}, {84, 1}, {76, -1}, {68, 1}, {59, -1}, {50, 1}, {42, -1}, {35, 1}};
    /** Los de la plaza: x y z del pueblo. */
    static final int[][] CORROS = {{7, 98}, {-7, 108}, {6, 111}, {-3, 95}};
    private static final int SUPERFICIE = 40;

    private final Obra o;
    private final Sala s;
    private final Map<Long, BlockState> todo = new LinkedHashMap<>();
    private Hondovalle pueblo;

    private PuebloHundido(Obra o, Sala s) {
        this.o = o;
        this.s = s;
    }

    static int x(Sala plaza, int x) { return plaza.x - x; }
    static int z(Sala plaza, int z) { return plaza.z + PLAZA - z; }

    /** Centro de la calle a esa altura del pueblo. */
    static double calle(double z) {
        double[][] c = Hondovalle.CALLE;
        for (int i = 1; i < c.length; i++) if (z <= c[i][1]) {
            double t = c[i][1] == c[i - 1][1] ? 0 : (z - c[i - 1][1]) / (c[i][1] - c[i - 1][1]);
            return c[i - 1][0] + (c[i][0] - c[i - 1][0]) * Math.max(0, t);
        }
        return c[c.length - 1][0];
    }

    static void poner(Obra o, Sala s) {
        PuebloHundido p = new PuebloHundido(o, s);
        p.pueblo = Hondovalle.copiar(new Hondovalle.Destino() {
            @Override public void poner(int x, int y, int z, BlockState b) { p.todo.put(BlockPos.asLong(x, y, z), b); }
            @Override public BlockState hay(int x, int y, int z) { return p.hay(x, y, z); }
        });
        Map<Long, BlockState> seco = new LinkedHashMap<>(p.todo);
        p.todo.clear();
        seco.forEach((q, b) -> p.todo.put(q, p.ahogar(b, BlockPos.getX(q), BlockPos.getY(q), BlockPos.getZ(q))));
        p.iglesia();
        p.cobijos();
        p.fondo();
        p.pasar();
    }

    private BlockState hay(int x, int y, int z) { return todo.getOrDefault(BlockPos.asLong(x, y, z), b(Blocks.AIR)); }
    private void bloque(int x, int y, int z, BlockState b) { todo.put(BlockPos.asLong(x, y, z), b); }
    private void hueco(int x, int y, int z, BlockState b) { if (hay(x, y, z).isAir()) bloque(x, y, z, b); }

    /** Lo que le hace el agua a cada cosa. */
    private BlockState ahogar(BlockState v, int x, int y, int z) {
        Block q = v.getBlock();
        int n = Tema.azar(x, y, z, 301, 12);
        if (q == Blocks.GRASS_BLOCK) return b(n < 8 ? Blocks.SOUL_SOIL : n < 10 ? Blocks.MUDDY_MANGROVE_ROOTS : n < 11 ? Blocks.GRAVEL : Blocks.MOSS_BLOCK);
        if (q == Blocks.DIRT_PATH) return b(n < 8 ? Blocks.PACKED_MUD : n < 11 ? Blocks.GRAVEL : Blocks.MUDDY_MANGROVE_ROOTS);
        if (q == Blocks.COARSE_DIRT || q == Blocks.FARMLAND || q == Blocks.PODZOL || q == Blocks.ROOTED_DIRT) return b(n < 8 ? Blocks.SOUL_SOIL : Blocks.PACKED_MUD);
        if (q == Blocks.WHEAT || q == Blocks.SHORT_GRASS || q == Blocks.POPPY || q == Blocks.OXEYE_DAISY || q == Blocks.DEAD_BUSH) return b(n < 7 ? Registros.ALGA.get() : Blocks.AIR);
        if (q == Blocks.OAK_LEAVES || q == Blocks.AZALEA_LEAVES || q == Blocks.SPRUCE_LEAVES) {
            // los setos cierran la calle: esos siguen enteros
            if (Hondovalle.fuera(x, z) <= 1.05) return b(n < 6 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : Blocks.MOSS_BLOCK);
            return b(n < 8 ? Blocks.AIR : n < 10 ? Registros.ALGA.get() : Blocks.DEAD_HORN_CORAL_BLOCK);
        }
        if (q == Blocks.OAK_LOG || q == Blocks.SPRUCE_LOG) return Blocks.DARK_OAK_LOG.withPropertiesOf(v);
        if (q == Blocks.WHITE_TERRACOTTA) return b(n < 6 ? Blocks.LIGHT_GRAY_TERRACOTTA : n < 10 ? Blocks.CYAN_TERRACOTTA : Blocks.PRISMARINE);
        if (q == Blocks.CALCITE) return b(n < 7 ? Blocks.DIORITE : n < 10 ? Blocks.PRISMARINE : Blocks.LIGHT_GRAY_TERRACOTTA);
        if (q == Blocks.MUD_BRICKS) return b(n < 8 ? Blocks.MUD_BRICKS : Blocks.PRISMARINE);
        if (q == Blocks.SPRUCE_STAIRS || q == Blocks.DARK_OAK_STAIRS) return (n < 9 ? Blocks.DARK_PRISMARINE_STAIRS : Blocks.DARK_OAK_STAIRS).withPropertiesOf(v);
        if (q == Blocks.STONE_BRICKS || q == Blocks.ANDESITE) return b(n < 6 ? Blocks.MOSSY_STONE_BRICKS : n < 8 ? Blocks.PRISMARINE : q);
        if (q == Blocks.COBBLESTONE) return b(n < 7 ? Blocks.MOSSY_COBBLESTONE : q);
        if (q == Blocks.LANTERN) return Blocks.SOUL_LANTERN.withPropertiesOf(v);
        if (q == Blocks.BROWN_STAINED_GLASS) return b(n < 7 ? Blocks.CYAN_STAINED_GLASS : Blocks.BLACK_STAINED_GLASS);
        if (q == Blocks.WHITE_WOOL || q == Blocks.RED_WOOL) return b(n < 4 ? Blocks.AIR : q == Blocks.RED_WOOL ? Blocks.BROWN_WOOL : Blocks.CYAN_WOOL);
        if (q == Blocks.HAY_BLOCK) return b(Blocks.MOSS_BLOCK);
        if (q == Blocks.WATER_CAULDRON) return b(Blocks.CAULDRON);
        // nada arde aquí abajo
        return v.hasProperty(BlockStateProperties.LIT) ? v.setValue(BlockStateProperties.LIT, false) : v;
    }

    /** La torre abierta por abajo, el atrio que llega hasta las dos puertas y la nave, con los bancos flotando. */
    private void iglesia() {
        BlockState nada = b(Blocks.AIR);
        for (int x = 1; x <= 20; x++) for (int z = 15; z <= 19; z++) {
            bloque(x, 3, z, b(Blocks.SOUL_SOIL));
            bloque(x, 4, z, b(azar(x, z, 302, 3) == 0 ? Blocks.MOSSY_COBBLESTONE : azar(x, z, 303, 3) == 0 ? Blocks.GRAVEL : Blocks.PACKED_MUD));
            for (int y = 5; y <= 8; y++) if (z > 15) bloque(x, y, z, nada);
        }
        for (int y = 5; y <= 6; y++) {
            for (int z = 15; z <= 19; z++) for (int x : new int[] {0, 21}) bloque(x, y, z, b(Blocks.MOSSY_COBBLESTONE_WALL));
            for (int x = 16; x <= 21; x++) bloque(x, y, 20, b(Blocks.MOSSY_COBBLESTONE_WALL));
        }
        // las dos puertas, sin hojas
        for (int y = 5; y <= 7; y++) {
            for (int x = 3; x <= 5; x++) bloque(x, y, 14, nada);
            for (int x = 13; x <= 15; x++) for (int z = 14; z <= 15; z++) bloque(x, y, z, nada);
        }
        for (int z = 14; z <= 15; z++) bloque(14, 8, z, nada);
        for (int y = 5; y < 19; y += 5) bloque(4, y, 9, nada);
        for (int y = 8; y < 19; y++) bloque(4, y, 11, b(Blocks.CHAIN));
        // bancos: unos en su sitio y otros a medio subir
        for (int z = -7; z <= 11; z += 3) for (int l = -1; l <= 1; l += 2) {
            int alto = azar(z, l, 304, 3) == 0 ? 3 + azar(z, l, 305, 4) : 0;
            for (int k = 2; k <= 4; k++) bloque(14 + l * k, 5 + alto, z, b(Blocks.DARK_OAK_STAIRS).setValue(StairBlock.FACING, Direction.SOUTH));
            if (alto > 0) bloque(14 + l * 3, 6 + alto, z, Registros.FURIOSO.get().de(l > 0 ? Direction.WEST : Direction.EAST, 0));
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -10; z <= 12; z += 5) {
            bloque(14 + l * 4, 12, z, b(Blocks.CHAIN));
            bloque(14 + l * 4, 11, z, Blocks.SOUL_LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        }
        // el altar mayor, volcado a un lado
        for (int x = 10; x <= 11; x++) for (int z = -10; z <= -8; z++) bloque(x, 5, z, b(x == 10 ? Blocks.POLISHED_ANDESITE : Blocks.POLISHED_DIORITE));
        bloque(10, 6, -9, Registros.LAPIDA.get().de(Direction.EAST, 2));
    }

    private void cobijos() {
        int n = 0;
        for (int[] c : COBIJOS) {
            int px = (int) Math.floor(calle(c[0]) + c[1] * 1.9), z = c[0];
            for (int k = -1; k <= 1; k++) for (int a = 0; a <= 1; a++) resto(px + a * c[1], z + k, k, a, n);
            n++;
        }
        for (int[] c : CORROS) {
            for (int a = -1; a <= 1; a++) for (int k = 0; k <= 1; k++) resto(c[0] + a, c[1] + k, a, k, n);
            n++;
        }
    }

    /** Un carro volcado, ataúdes, el derrumbe de una pared o los muebles de alguien: dos de alto. */
    private void resto(int x, int z, int k, int a, int cual) {
        int y = pueblo.alto(x, z);
        for (int i = 1; i <= 2; i++) {
            BlockState q = switch (cual % 4) {
                case 0 -> i == 1 ? k == 0 ? b(Blocks.BARREL) : b(Blocks.DARK_OAK_PLANKS) : a == 0 ? b(Blocks.SPRUCE_PLANKS) : b(Blocks.STRIPPED_DARK_OAK_WOOD);
                case 1 -> b(Registros.ATAUDES.get());
                case 2 -> i == 1 ? b(Blocks.MOSSY_COBBLESTONE) : k == 0 ? b(Blocks.STRIPPED_DARK_OAK_LOG) : b(Blocks.CYAN_TERRACOTTA);
                default -> k == 1 && i == 2 ? b(Blocks.BARREL) : b(Registros.CAJONES.get());
            };
            bloque(x, y + i, z, q);
        }
    }

    /** Fuera de la calle: algas, los que siguen peleándose y, por encima de todo, lo que flota y las quillas de las barcas. */
    private void fondo() {
        for (int x = -60; x <= 60; x++) for (int z = -30; z <= 210; z++) {
            double d = Hondovalle.fuera(x, z);
            if (d < 1.6 || d > 40) continue;
            // dentro de las casas y de la iglesia, nadie
            if (x > -1 && x < 14 && z > 173 && z < 187 || x > 0 && x < 22 && z > -13 && z < 21) continue;
            int y = pueblo.alto(x, z) + 1, q = azar(x, z, 306, 700);
            if (!hay(x, y, z).isAir() && !hay(x, y, z).is(Registros.ALGA.get()) || hay(x, y - 1, z).isAir() || !hay(x, y + 1, z).isAir()) continue;
            // cuanto más cerca de la calle, más gente
            if (q < (d < 9 ? 22 : 7)) bloque(x, y, z, Registros.FURIOSO.get().de(Direction.from2DDataValue(azar(x, z, 307, 4)), new int[] {0, 0, 0, 1, 3}[azar(x, z, 308, 5)]));
            else if (q < 60) for (int i = 0; i < 2 + azar(x, z, 309, 7); i++) hueco(x, y + i, z, b(Registros.ALGA.get()));
        }
        for (int i = 0; i < 40; i++) {
            int z = 26 + azar(i, 1, 310, 160), x = (int) calle(z) - 9 + azar(i, 2, 311, 19), y = 9 + azar(i, 3, 312, 16);
            Direction g = Direction.from2DDataValue(azar(i, 4, 313, 4));
            hueco(x, y, z, switch (azar(i, 5, 314, 6)) {
                case 0, 1 -> Registros.ATAUD.get().de(g, 2 + i % 2);
                case 2 -> b(Blocks.BARREL);
                case 3 -> b(Blocks.SPRUCE_STAIRS).setValue(StairBlock.FACING, g).setValue(BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
                case 4 -> Registros.FURIOSO.get().de(g, 0);
                default -> b(Registros.CAJONES.get());
            });
        }
        for (int[] q : new int[][] {{-20, 62, 9}, {24, 82, 7}, {-24, 118, 8}, {22, 142, 10}, {-16, 160, 7}}) for (int k = -q[2]; k <= q[2]; k++) {
            int r = (int) Math.round(3 * Math.sqrt(1 - k * k / (double) (q[2] * q[2] + 1)));
            for (int a = -r; a <= r; a++) for (int y = 0; y <= 2; y++) if (Math.abs(a) <= r - 2 + y && (y == 0 || Math.abs(a) >= r - 3 + y))
                hueco(q[0] + a, SUPERFICIE - 3 + y, q[1] + k, b(a == 0 && y == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS));
        }
    }

    /** Todo dado la vuelta, sin tocar lo que es de otra sala ni los caminos que salen de aquí. */
    private void pasar() {
        for (Union u : o.uniones) if (u.tipo == Union.Tipo.CAIDA && u.b == s) {
            // la tubería por la que se cae no llega al suelo: se corta muy por encima de los tejados
            int r = u.ancho / 2 + 2;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) for (int y = 1; y < SUPERFICIE - 8; y++) o.lienzo.quitar(u.caeX + x, s.y + y, u.caeZ + z);
        }
        todo.forEach((q, v) -> {
            int px = x(s, BlockPos.getX(q)), py = s.y + BlockPos.getY(q), pz = z(s, BlockPos.getZ(q));
            if (!ajeno(px, py, pz)) o.bloque(px, py, pz, v.rotate(Rotation.CLOCKWISE_180));
        });
    }

    private boolean ajeno(int px, int py, int pz) {
        for (Sala t : o.salas.values()) if (t.muro > 0 && py >= t.bajo() - 1 && py <= t.alto() + 1 && t.borde(px, pz) <= 2) return true;
        for (Union u : o.uniones) {
            if (u.tipo == Union.Tipo.CAIDA) {
                if (py >= s.y + SUPERFICIE - 9 && Math.hypot(px - u.caeX, pz - u.caeZ) <= u.mitad() + 2) return true;
                continue;
            }
            if (u.a.dentro(px, pz) || u.b.dentro(px, pz)) continue;
            double[] c = u.cerca(px, pz);
            if (c[0] <= u.mitad() + 1.7 && py >= u.suelo(c[1]) - 3 && py <= u.suelo(c[1]) + u.alto + 2) return true;
        }
        return false;
    }
}
