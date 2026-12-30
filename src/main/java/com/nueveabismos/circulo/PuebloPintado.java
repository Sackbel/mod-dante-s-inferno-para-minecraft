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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * ALTO: destripa la historia. El pueblo del prólogo otra vez, demasiado bien hecho: flores en fila, hojas de tela y ni una mala hierba. Va derecho, con la iglesia
 * hacia -Z; la x es la misma y a la z se le resta {@link #PLAZA}. Con «abrir cielo» aparece lo que era: telas pintadas que cuelgan de unas vigas.
 */
final class PuebloPintado {
    static final int PLAZA = 104, VIGAS = 33;
    /** Telas del cielo, medidas desde la plaza: dónde, si se ven de frente a la x, medio ancho, de qué alto a qué alto. */
    private static final int[][] TELAS = {{-3, 34, 0, 13, 9, 29}, {24, 27, 0, 9, 12, 28}, {-28, 24, 1, 10, 11, 30}, {31, 5, 1, 12, 10, 31}, {-30, -6, 1, 12, 10, 29}, {25, -27, 0, 9, 11, 30}, {-20, -30, 0, 10, 11, 28}, {7, -34, 0, 8, 13, 31}};

    private PuebloPintado() {}

    static void poner(Obra o, Sala s) {
        Map<Long, BlockState> todo = new LinkedHashMap<>();
        Hondovalle.copiar(new Hondovalle.Destino() {
            @Override public void poner(int x, int y, int z, BlockState v) { todo.put(BlockPos.asLong(x, y, z), v); }
            @Override public BlockState hay(int x, int y, int z) { return todo.getOrDefault(BlockPos.asLong(x, y, z), b(Blocks.AIR)); }
        });
        atrio(todo);
        todo.forEach((q, v) -> {
            int x = s.x + BlockPos.getX(q), y = s.y + BlockPos.getY(q), z = s.z + BlockPos.getZ(q) - PLAZA;
            if (!ajeno(o, s, x, y, z)) o.bloque(x, y, z, retocar(v, x, y, z));
        });
        cielo(o, s);
    }

    /** Del portal de la iglesia a la calle, sin tapias de por medio. */
    private static void atrio(Map<Long, BlockState> todo) {
        for (int x = 9; x <= 19; x++) for (int z = 15; z <= 19; z++) {
            todo.put(BlockPos.asLong(x, 3, z), b(Blocks.DIRT));
            todo.put(BlockPos.asLong(x, 4, z), b(Math.abs(x - 14) <= 1 ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK));
            for (int y = 5; y <= 8; y++) if (z > 15) todo.put(BlockPos.asLong(x, y, z), b(Blocks.AIR));
        }
        for (int z = 16; z <= 19; z++) for (int x : new int[] {8, 20}) for (int y = 5; y <= 6; y++) todo.put(BlockPos.asLong(x, y, z), b(Blocks.AZALEA_LEAVES).setValue(BlockStateProperties.PERSISTENT, true));
        for (int x = 16; x <= 20; x++) for (int y = 5; y <= 6; y++) todo.put(BlockPos.asLong(x, y, 20), b(Blocks.AZALEA_LEAVES).setValue(BlockStateProperties.PERSISTENT, true));
        for (int y = 5; y <= 7; y++) for (int x = 13; x <= 15; x++) for (int z = 14; z <= 15; z++) todo.put(BlockPos.asLong(x, y, z), b(Blocks.AIR));
    }

    private static boolean ajeno(Obra o, Sala s, int x, int y, int z) {
        for (Sala t : o.salas.values()) if (t.muro > 0 && y >= t.bajo() - 1 && y <= t.alto() + 1 && t.borde(x, z) <= 1.6) return true;
        // la trampilla de la plaza y el tubo de debajo
        for (Union u : o.uniones) if (u.tipo == Union.Tipo.CAIDA && u.a == s && y <= s.y && Math.hypot(x - u.caeX, z - u.caeZ) <= u.mitad() + 1.6) return true;
        return false;
    }

    /** Lo que alguien haría si solo se lo hubieran contado: el color de siempre, sin matices, y todo en orden. */
    private static BlockState retocar(BlockState v, int x, int y, int z) {
        Block q = v.getBlock();
        if (q == Blocks.GRASS_BLOCK) return b(azar(x, z, 801, 9) == 0 ? Blocks.GREEN_WOOL : Blocks.MOSS_BLOCK);
        if (q == Blocks.OAK_LEAVES || q == Blocks.SPRUCE_LEAVES) return b(azar(x + y, z, 802, 12) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES).setValue(BlockStateProperties.PERSISTENT, true);
        // las flores, en filas y todas a la misma distancia
        if (q == Blocks.SHORT_GRASS || q == Blocks.POPPY || q == Blocks.OXEYE_DAISY || q == Blocks.DEAD_BUSH) return b(Math.floorMod(x, 3) != 0 || Math.floorMod(z, 3) != 0 ? Blocks.AIR : Math.floorMod(x + z, 2) == 0 ? Blocks.RED_TULIP : Blocks.OXEYE_DAISY);
        if (q == Blocks.MOSSY_COBBLESTONE) return b(Blocks.COBBLESTONE);
        if (q == Blocks.MOSSY_STONE_BRICKS || q == Blocks.CRACKED_STONE_BRICKS) return b(Blocks.STONE_BRICKS);
        if (q == Blocks.BROWN_STAINED_GLASS) return b(Blocks.YELLOW_STAINED_GLASS);
        return v;
    }

    /** Lo que había detrás del cielo. Solo ocupa sitios en los que no haya nada. */
    private static void cielo(Obra o, Sala s) {
        Map<Long, BlockState> m = new LinkedHashMap<>();
        for (int[] t : TELAS) for (int a = -t[3]; a <= t[3]; a++) for (int y = t[4]; y <= t[5]; y++) {
            int x = s.x + t[0] + (t[2] == 0 ? a : 0), z = s.z + t[1] + (t[2] == 0 ? 0 : a), alto = y - t[4], ancho = t[3];
            // un desgarrón que baja en diagonal, y el borde de abajo hecho jirones
            double raja = a + ancho * 0.4 - (alto - 6) * 0.7 + Math.sin(alto * 1.3) * 1.2;
            if (Math.abs(raja) < 0.4 + alto * 0.11 || alto < Tema.azar(x, 0, z, 803, 5)) continue;
            boolean canto = Math.abs(a) == ancho || y == t[5];
            hueco(o, m, x, s.y + y, z, canto ? b(Blocks.STRIPPED_SPRUCE_LOG) : pintura(a, alto, x + z));
            // por detrás, el bastidor
            if ((a + ancho) % 6 == 0) hueco(o, m, x + (t[2] == 0 ? 0 : Integer.signum(t[0])), s.y + y, z + (t[2] == 0 ? Integer.signum(t[1]) : 0), b(Blocks.DARK_OAK_PLANKS));
            if (y == t[5] && Math.abs(a) % 6 == 0) for (int k = y + 1; k < VIGAS; k++) hueco(o, m, x, s.y + k, z, b(Blocks.CHAIN));
        }
        for (int z = -36; z <= 36; z += 9) for (int x = -34; x <= 34; x++) hueco(o, m, s.x + x, s.y + VIGAS, s.z + z, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        for (int x = -24; x <= 24; x += 24) for (int z = -36; z <= 36; z++) hueco(o, m, s.x + x, s.y + VIGAS + 1, s.z + z, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
        // el sol, que cuelga de una cadena: un disco amarillo con cara
        for (int a = -4; a <= 4; a++) for (int k = -4; k <= 4; k++) {
            if (Math.hypot(a, k) > 4.3) continue;
            boolean ojo = Math.abs(a) == 2 && k == 1, boca = k == -2 && Math.abs(a) <= 1 || k == -1 && Math.abs(a) == 2;
            hueco(o, m, s.x + 12 + a, s.y + 22 + k, s.z + 20, b(ojo || boca ? Blocks.BLACK_CONCRETE : Math.hypot(a, k) > 3.2 ? Blocks.ORANGE_CONCRETE : Blocks.OCHRE_FROGLIGHT));
        }
        for (int k = 27; k < VIGAS; k++) hueco(o, m, s.x + 12, s.y + k, s.z + 20, b(Blocks.CHAIN));
        // focos en las vigas y sacos que se han quedado a media altura
        for (int i = 0; i < 14; i++) {
            int x = s.x - 30 + azar(i, 1, 804, 60), z = s.z - 36 + 9 * azar(i, 2, 805, 9), baja = 3 + azar(i, 3, 806, 9);
            for (int k = 1; k < baja; k++) hueco(o, m, x, s.y + VIGAS - k, z, b(Blocks.CHAIN));
            hueco(o, m, x, s.y + VIGAS - baja, z, i % 2 == 0 ? b(Blocks.SHROOMLIGHT) : Registros.TRAMOYA.get().de(Direction.NORTH, 0));
        }
        // trozos de cielo por el suelo de la plaza
        for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
            double q = Math.sin(x * 0.7 + 2) + Math.sin(z * 0.8 + x * 0.3) + azar(x, z, 807, 10) * 0.05;
            int px = s.x + x, pz = s.z + z;
            if (q > 1.25 && Lienzo.alto(o.hay(px, s.y, pz)) == 1 && o.libreDePaso(px, s.y, pz, 0)) hueco(o, m, px, s.y + 1, pz, b(q > 1.6 ? Blocks.WHITE_CARPET : Blocks.LIGHT_BLUE_CARPET));
        }
        o.decorado("cielo", m);
    }

    private static void hueco(Obra o, Map<Long, BlockState> m, int x, int y, int z, BlockState v) { if (o.hay(x, y, z).isAir()) m.putIfAbsent(BlockPos.asLong(x, y, z), v); }

    /** Cielo a brochazos, con sus nubes; abajo, cerros. */
    static BlockState pintura(int a, int alto, int cual) {
        double cerro = 3 + 2 * Math.sin(a * 0.35 + cual) + Math.sin(a * 0.8);
        if (alto < cerro) return b(alto < cerro - 2 ? Blocks.GREEN_CONCRETE : Blocks.LIME_TERRACOTTA);
        double nube = Math.sin(a * 0.45 + cual * 0.7) + Math.sin(alto * 0.9 + a * 0.2 + cual);
        return b(nube > 1.05 ? Blocks.WHITE_WOOL : alto > 13 ? Blocks.LIGHT_BLUE_CONCRETE : Blocks.LIGHT_BLUE_WOOL);
    }
}
