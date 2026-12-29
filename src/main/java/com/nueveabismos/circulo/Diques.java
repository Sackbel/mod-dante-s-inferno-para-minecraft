package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;

import com.nueveabismos.Registros;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Los decorados de la segunda mitad del quinto círculo. */
final class Diques {
    private Diques() {}

    static void apuntar() {
        Ganchos.adorno("cercado", Diques::cercado);
        Ganchos.adorno("anegada", Diques::anegada);
        Ganchos.adorno("pulso", Diques::pulso);
        Ganchos.adorno("partida", Diques::partida);
        Ganchos.adorno("raigones", Diques::raigones);
        Ganchos.adorno("nasas", Diques::nasas);
        Ganchos.adorno("trinchera", Diques::trinchera);
        Ganchos.adorno("verja", Diques::verja);
        Ganchos.adorno("espigon", Diques::espigon);
        Ganchos.adorno("ruedas", Diques::ruedas);
        Ganchos.adorno("pretil", Diques::pretil);
        Ganchos.adorno("alberca", Diques::alberca);
        Ganchos.adorno("rebosadero", Diques::rebosadero);
        Ganchos.adorno("fosa_manos", Diques::fosa);
        Ganchos.adorno("cuadernas", Diques::costillas);
        Ganchos.adorno("volcada", Diques::volcada);
        Ganchos.adorno("pasaje", Diques::pasaje);
    }

    private static BlockState piedra(int x, int y, int z) {
        int n = Tema.azar(x, y, z, 370, 9);
        return b(n < 4 ? Blocks.DEEPSLATE_BRICKS : n < 6 ? Blocks.CRACKED_DEEPSLATE_BRICKS : n < 7 ? Blocks.DARK_PRISMARINE : n < 8 ? Blocks.MOSSY_STONE_BRICKS : Blocks.DEEPSLATE_TILES);
    }

    /** Una línea gruesa de un punto a otro: brazos, raíces, costillas y cadenas. */
    private static void trazo(Obra o, double x0, double y0, double z0, double x1, double y1, double z1, double grueso, BlockState... s) {
        double l = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
        int n = (int) Math.ceil(l * 2), r = (int) Math.ceil(grueso);
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n, cx = x0 + (x1 - x0) * t, cy = y0 + (y1 - y0) * t, cz = z0 + (z1 - z0) * t;
            for (int a = -r; a <= r; a++) for (int k = -r; k <= r; k++) for (int c = -r; c <= r; c++) {
                int x = (int) Math.round(cx) + a, y = (int) Math.round(cy) + k, z = (int) Math.round(cz) + c;
                if (Math.sqrt(sq(x - cx) + sq(y - cy) + sq(z - cz)) <= grueso) o.bloque(x, y, z, s[Tema.azar(x, y, z, 371, s.length)]);
            }
        }
    }

    private static double sq(double v) { return v * v; }

    private static void furioso(Obra o, int x, int y, int z, int tipo) { o.bloque(x, y, z, Registros.FURIOSO.get().de(Quinto.cualquiera(x, z), tipo)); }

    /** Un borde que no deja caer al agua, de lo que sea el sitio, abierto donde sale un camino. */
    private static void cercado(Obra o, Sala s) {
        boolean piedra = s.tema.id().equals("represa");
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0 || s.dentro(x + 1, z) && s.dentro(x - 1, z) && s.dentro(x, z + 1) && s.dentro(x, z - 1)) continue;
            if (Lienzo.alto(o.hay(x, s.y, z)) == 0 || !o.hay(x, s.y + 1, z).isAir() || paso(o, x, z, s.y)) continue;
            if (piedra) {
                o.bloque(x, s.y + 1, z, piedra(x, s.y + 1, z));
                if (Math.floorMod(x + z, 4) < 2) o.bloque(x, s.y + 2, z, b(Blocks.POLISHED_ANDESITE));
            } else if (s.tema.id().equals("fango") || s.tema.id().equals("manglar")) Quinto.ribete(o, x, s.y, z);
            else {
                boolean poste = Math.floorMod(x + z, 5) == 0;
                o.bloque(x, s.y + 1, z, b(poste ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
                if (poste) o.bloque(x, s.y + 2, z, b(Math.floorMod(x + z, 10) == 0 ? Blocks.LANTERN : Blocks.DARK_OAK_FENCE));
            }
        }
    }

    /** Por ahí pasa un camino, a esa altura. */
    private static boolean paso(Obra o, int x, int z, int y) {
        for (Union u : o.uniones) {
            if (u.tipo == Union.Tipo.CAIDA) continue;
            double[] c = u.cerca(x, z);
            if (c[0] <= u.mitad() + 0.6 && Math.abs(u.suelo(c[1]) - y) < 3) return true;
        }
        return false;
    }

    // --- El brazo de agua ---------------------------------------------------------------------------------

    /** Agua a la cintura por todas partes, faroles torcidos que marcan el camino y, a los lados, los que no han dejado de reñir. */
    private static void anegada(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0) continue;
            int lado = Math.abs(x - s.x), q = azar(x, z, 372, 60);
            // más allá del camino, lomas de barro con árboles muertos
            boolean loma = lado > 8 && Math.sin(x * 0.5 + z * 0.21) + Math.sin(z * 0.37 - x * 0.2) > 1.15;
            if (loma) for (int y = 1; y <= 2; y++) o.bloque(x, s.y + y, z, Quinto.barro(x, s.y + y, z));
            else o.bloque(x, s.y + 1, z, b(Registros.AGUANEGRA.get()));
            if (loma ? q < 14 : lado > 5 && q < 5) hueco(o, x, s.y + (loma ? 3 : 2), z, b(Registros.JUNCO.get()));
            else if (!loma && lado > 4 && q < 8) furioso(o, x, s.y + 2, z, q == 5 ? 3 : 2);
            else if (loma && q == 20) Quinto.arbolSeco(o, x, s.y + 3, z, 8 + azar(z, x, 373, 7));
        }
        for (int z = -24, l = 1; z <= 24; z += 8, l = -l) {
            int x = s.x + l * (4 + azar(z, 1, 374, 2));
            for (int k = 1; k <= 7; k++) o.bloque(x + (k > 4 ? l : 0), s.y + k, s.z + z, b(k < 3 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
            o.bloque(x, s.y + 7, s.z + z, b(Blocks.DARK_OAK_FENCE));
            o.bloque(x, s.y + 6, s.z + z, colgado());
        }
    }

    /** Dos brazos de gigante salen del agua y tiran de la misma cadena, que pasa por encima del camino y no se decide por ninguno. */
    private static void pulso(Obra o, Sala s) {
        BlockState[] piel = {b(Blocks.PRISMARINE), b(Blocks.MOSSY_COBBLESTONE), b(Blocks.PRISMARINE), b(Blocks.ANDESITE)};
        int y = s.y;
        for (int l = -1; l <= 1; l += 2) {
            trazo(o, s.x + l * 17, y - 1, s.z + l * 2, s.x + l * 15, y + 9, s.z, 2.2, piel);
            trazo(o, s.x + l * 15, y + 9, s.z, s.x + l * 10, y + 13, s.z, 1.9, piel);
            // el puño, con los dedos cerrados
            for (int a = -1; a <= 2; a++) for (int k = -2; k <= 2; k++) for (int c = -2; c <= 2; c++)
                o.bloque(s.x + l * (7 + a), y + 14 + k, s.z + c, b(Math.abs(c) == 2 && k % 2 == 0 ? Blocks.DARK_PRISMARINE : Blocks.PRISMARINE));
        }
        for (int x = -6; x <= 6; x++) for (int k = 0; k <= 1; k++) if (Math.floorMod(x, 3) != 0 || k == 0) o.bloque(s.x + x, y + 14 + (Math.floorMod(x, 3) == 0 ? 0 : k), s.z, b(Blocks.POLISHED_DEEPSLATE));
        for (int k = 1; k <= 3; k++) o.bloque(s.x, y + 14 - k, s.z, b(Blocks.CHAIN));
        o.bloque(s.x, y + 10, s.z, colgado());
    }

    // --- El camino partido -------------------------------------------------------------------------------

    /** Una piedra que fue una sola, abierta de arriba abajo: cada mitad se inclina hacia un camino. */
    private static void partida(Obra o, Sala s) {
        for (int k = 0; k <= 15; k++) for (int l = -1; l <= 1; l += 2) {
            double sale = 0.6 + k * 0.22, ancho = 4.4 - k * 0.2;
            for (int a = 0; a <= ancho; a++) for (int c = -2; c <= 2; c++) {
                if (Math.abs(c) == 2 && (a > ancho - 1.2 || k > 12)) continue;
                int x = s.x + l * (int) Math.round(sale + a), z = s.z + 9 + c;
                // la cara de la fractura todavía arde
                o.bloque(x, s.y + 1 + k, z, a == 0 ? b(Tema.azar(x, k, c, 375, 4) == 0 ? Blocks.SHROOMLIGHT : Blocks.CRACKED_DEEPSLATE_TILES) : piedra(x, k, z));
            }
        }
        // dos figuras dándose la espalda, al pie
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l * 6, s.y + 1, s.z + 5, Registros.ANIMA.get().de(l > 0 ? Direction.EAST : Direction.WEST, l > 0 ? 1 : 2));
        for (int l = -1; l <= 1; l += 2) Quinto.poste(o, s.x + l * 11, s.y + 1, s.z + 10, 4, -l);
    }

    /** Raíces como arcos de iglesia, con algas colgando. */
    private static void raigones(Obra o, Sala s) {
        BlockState[] raiz = {b(Blocks.MANGROVE_WOOD), b(Blocks.MANGROVE_WOOD), b(Blocks.MUDDY_MANGROVE_ROOTS)};
        for (int i = 0; i < 9; i++) {
            double g = i * Math.PI * 2 / 9 + 0.3;
            int x = s.x + (int) (Math.cos(g) * (s.ancho - 2.5)), z = s.z + (int) (Math.sin(g) * (s.largo - 2.5));
            if (s.borde(x, z) > -2 || !o.libreDePaso(x, s.y, z, 2)) continue;
            double mx = s.x + Math.cos(g) * 5, mz = s.z + Math.sin(g) * 5;
            trazo(o, x, s.y - 1, z, mx, s.y + 11, mz, 1.05, raiz);
            trazo(o, mx, s.y + 11, mz, s.x, s.y + 14, s.z, 1.2, raiz);
            for (int h = 1; h <= 2 + azar(x, z, 376, 4); h++) hueco(o, (int) mx, s.y + 10 - h, (int) mz, b(Registros.ALGA.get()));
        }
        trazo(o, s.x, s.y + 13, s.z, s.x + 2, s.y + 24, s.z + 1, 1.8, raiz);
        o.bloque(s.x, s.y + 12, s.z, b(Blocks.SHROOMLIGHT));
        for (int k = 1; k <= 4; k++) hueco(o, s.x, s.y + 12 - k, s.z, b(k == 4 ? Blocks.SHROOMLIGHT : Blocks.CHAIN));
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            int q = azar(x, z, 377, 40);
            if (q < 3 && o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, b(Registros.JUNCO.get()));
            else if (q == 3 && o.libre(s, x, z, 1)) furioso(o, x, s.y + 1, z, 2);
        }
    }

    /** Jaulas de pesca del tamaño de una persona: en fila, apiladas y colgando de su pluma. La del centro es la que se abre. */
    private static void nasas(Obra o, Sala s) {
        jaula(o, s.x, s.y + 1, s.z + 5, 3);
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 4; z <= s.largo - 4; z += 6) {
            int x = s.x + l * (s.ancho - 3);
            if (!o.libreDePaso(x, s.y, s.z + z, 1)) continue;
            jaula(o, x, s.y + 1, s.z + z, azar(x, z, 378, 4));
            if (azar(z, x, 379, 2) == 0) jaula(o, x, s.y + 4, s.z + z, azar(x, z, 380, 4));
        }
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * (s.ancho - 1), z = s.z + l * 3;
            for (int k = 1; k <= 11; k++) o.bloque(x, s.y + k, z, b(Blocks.STRIPPED_DARK_OAK_LOG));
            for (int k = 1; k <= 6; k++) o.bloque(x - l * k, s.y + 11, z, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            for (int k = 8; k <= 10; k++) o.bloque(x - l * 6, s.y + k, z, b(Blocks.CHAIN));
            jaula(o, x - l * 6, s.y + 5, z, 0);
        }
        for (int x = -s.ancho; x <= s.ancho; x += 6) for (int z = -s.largo; z <= s.largo; z += 7) for (int y = 1; y <= 5; y++) o.bloque(s.x + x, s.y - y, s.z + z, b(Blocks.STRIPPED_DARK_OAK_LOG));
    }

    private static void jaula(Obra o, int x, int y, int z, int tipo) {
        for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) for (int k = 0; k <= 2; k++) {
            boolean esquina = Math.abs(a) == 1 && Math.abs(c) == 1;
            if (a == 0 && c == 0 && k < 2) continue;
            o.bloque(x + a, y + k, z + c, b(k == 2 ? Blocks.SPRUCE_SLAB : esquina ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.IRON_BARS));
        }
        furioso(o, x, y, z, tipo);
    }

    /** Una trinchera que no defendía de nadie: caballos de frisa, escudos y los que siguen a golpes detrás. */
    private static void trinchera(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) for (int z = -10; z <= 10; z += 5) {
            int x = s.x + l * 6;
            if (!o.libreDePaso(x, s.y, s.z + z, 1)) continue;
            for (int k = -1; k <= 1; k++) o.bloque(x, s.y + 1, s.z + z + k, b(k == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.MUD_BRICKS));
            o.bloque(x, s.y + 2, s.z + z, b(azar(x, z, 381, 3) == 0 ? Blocks.SKELETON_SKULL : Blocks.DARK_OAK_FENCE));
            if (azar(z, x, 382, 2) == 0) furioso(o, x + l * 2, s.y + 1, s.z + z, azar(x, z, 383, 2));
        }
        Segundo.arrimados(o, s, (p, d) -> {
            if (Math.floorMod(p.getX() + p.getZ(), 9) == 4 && o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) {
                o.bloque(p.getX(), s.y + 3, p.getZ(), b(Blocks.DARK_OAK_FENCE));
                o.bloque(p.getX(), s.y + 2, p.getZ(), colgado());
            }
        });
    }

    /** Una reja de lado a lado y, detrás, un sitio para otro: una silla, una vela y un yelmo de harina en el suelo. */
    private static void verja(Obra o, Sala s) {
        int rx = s.x - 6;
        for (int z = -s.largo; z <= s.largo; z++) for (int y = 1; y < s.muro; y++) if (s.dentro(rx, s.z + z)) {
            boolean poste = Math.floorMod(z, 6) == 3;
            o.bloque(rx, s.y + y, s.z + z, poste || y == 1 && z % 2 == 0 || y == s.muro - 1 ? piedra(rx, y, z) : b(Registros.REJA.get()));
        }
        o.bloque(rx - 2, s.y + 1, s.z, b(Blocks.DARK_OAK_STAIRS).setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.WEST));
        o.bloque(rx - 3, s.y + 1, s.z + 3, b(Blocks.STRIPPED_DARK_OAK_LOG));
        o.bloque(rx - 3, s.y + 2, s.z + 3, vela(2));
        for (int z = -4; z <= 4; z += 2) o.bloque(rx - 2 - Math.abs(z) % 3, s.y, s.z + z, b(Blocks.CALCITE));
        for (int k = 0; k < 3; k++) o.bloque(rx - 3, s.y + 1 + k, s.z - 4, b(k == 2 ? Blocks.POLISHED_DEEPSLATE_WALL : Blocks.POLISHED_DEEPSLATE));
        // de este lado, reclinatorios vacíos de cara a la reja
        for (int z = -6; z <= 6; z += 4) if (o.libreDePaso(rx + 2, s.y, s.z + z, 0)) o.bloque(rx + 2, s.y + 1, s.z + z, b(Blocks.DARK_OAK_STAIRS).setValue(net.minecraft.world.level.block.StairBlock.FACING, Direction.EAST));
        for (int z = -8; z <= 8; z += 8) {
            o.bloque(s.x, s.y + s.muro, s.z + z, b(Blocks.CHAIN));
            o.bloque(s.x, s.y + s.muro - 1, s.z + z, b(Blocks.CHAIN));
            o.bloque(s.x, s.y + s.muro - 2, s.z + z, colgado());
        }
    }

    // --- Los diques ----------------------------------------------------------------------------------------

    /** Bloques como casas amontonados contra el oleaje, muñones de columnas y boyas con campanillas mudas. */
    private static void espigon(Obra o, Sala s) {
        for (int i = 0; i < 46; i++) {
            int l = i % 2 == 0 ? 1 : -1, x = s.x - s.ancho - 2 + azar(i, 3, 384, s.ancho * 2 + 4), z = s.z + l * (s.largo + 2 + azar(i, 4, 385, 5)), r = 1 + azar(x, z, 386, 2), alto = azar(z, x, 387, 4) - 2;
            if (!Segundo.fuera(o, x, z, r + 1)) continue;
            for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) for (int y = -4; y <= alto; y++) o.bloque(x + a, s.y + y, z + c, piedra(x + a, y, z + c));
        }
        for (int x : new int[] {-38, -20, -12, 22, 38}) for (int l = -1; l <= 1; l += 2) {
            int px = s.x + x, z = s.z + l * 8, h = 2 + azar(px, z, 388, 5);
            if (!o.libreDePaso(px, s.y, z, 2)) continue;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) for (int y = 1; y <= h - azar(px + a, z + c, 389, 2); y++) o.bloque(px + a, s.y + y, z + c, b(y == 1 ? Blocks.POLISHED_ANDESITE : Blocks.DEEPSLATE_TILES));
        }
        for (int l = -1; l <= 1; l += 2) for (int x : new int[] {-26, 26}) {
            int z = s.z + l * 9;
            if (!o.libreDePaso(s.x + x, s.y, z, 1)) continue;
            Quinto.poste(o, s.x + x, s.y + 1, z, 5, x > 0 ? -1 : 1);
        }
    }

    /** Dos ruedas de cangilones más altas que una casa, que ya no mueven nada, con quien se agarró a ellas. */
    private static void ruedas(Obra o, Sala s) {
        BlockState palo = b(Blocks.STRIPPED_DARK_OAK_WOOD), tabla = b(Blocks.SPRUCE_PLANKS), hierro = b(Blocks.POLISHED_DEEPSLATE);
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 13, cz = s.z - 6, cy = s.y + 6;
            for (int z = -7; z <= 7; z++) for (int y = -6; y <= 7; y++) {
                double d = Math.hypot(z, y), g = Math.atan2(y, z);
                boolean aro = d > 4.6 && d < 5.6, radio = d < 5 && Math.abs(Math.sin(g * 3)) * d < 0.6;
                if (cy + y <= s.y) continue;
                if (aro || radio) o.bloque(x, cy + y, cz + z, aro ? palo : tabla);
                if (d >= 5 && d < 6.6 && Math.abs(Math.sin(g * 4)) < 0.3) for (int a = -1; a <= 1; a++) o.bloque(x + a, cy + y, cz + z, tabla);
            }
            // el eje, que se pierde en el muro
            for (int a = -1; a <= 5; a++) if (s.dentro(x + l * a, cz)) o.bloque(x + l * a, cy, cz, hierro);
            furioso(o, x - l, s.y + 1, cz + 3, 3);
            furioso(o, x - l, s.y + 1, cz - 4, 2);
            // el canal seco de debajo
            for (int z = -8; z <= 8; z++) for (int a = -2; a <= 2; a++) if (s.dentro(x + a, cz + z) && Lienzo.alto(o.hay(x + a, s.y, cz + z)) == 1 && s.z + 3 > cz + z) o.bloque(x + a, s.y, cz + z, b(azar(x + a, z, 390, 3) == 0 ? Blocks.MOSS_BLOCK : Blocks.DARK_PRISMARINE));
            // al otro lado del muro, engranajes de pie contra la pared
            int ex = s.x + l * 17, ez = s.z + 11;
            for (int z = -4; z <= 4; z++) for (int y = -4; y <= 4; y++) {
                double d = Math.hypot(z, y), g = Math.atan2(y, z);
                if (d < 3.3 && d > 2 || d < 0.8 || d < 4.4 && d >= 3.3 && Math.sin(g * 6) > 0.2 || d <= 2 && (z == 0 || y == 0)) o.bloque(ex, s.y + 6 + y, ez + z, d < 0.8 ? b(Blocks.SHROOMLIGHT) : hierro);
            }
        }
        // el freno: una viga con contrapeso entre las dos ruedas
        int fz = s.z - 1;
        for (int x = -3; x <= 3; x++) o.bloque(s.x + x, s.y + 1, fz, x == 0 ? hierro : palo);
        for (int y = 2; y <= 4; y++) o.bloque(s.x, s.y + y, fz, b(Blocks.DARK_OAK_FENCE));
        for (int l = -1; l <= 1; l += 2) for (int z : new int[] {-12, 9}) {
            for (int y = 0; y <= 3; y++) o.bloque(s.x + l * 5, s.y + s.muro - y, s.z + z, y == 3 ? colgado() : b(Blocks.CHAIN));
        }
    }

    /** Lo alto de la presa: pretil a los lados, rostros que escupían agua y dos faroles junto a la boca. */
    private static void pretil(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            boolean lado = Math.abs(x) == s.ancho || z == -s.largo, frente = z == s.largo;
            if (!lado && !frente || paso(o, px, pz, s.y) || !o.hay(px, s.y + 1, pz).isAir()) continue;
            // donde caerá la columna y por donde se salta, abierto
            if (frente && x >= -4 && x <= 8) continue;
            o.bloque(px, s.y + 1, pz, piedra(px, 1, pz));
            if (Math.floorMod(x + z, 4) < 2) o.bloque(px, s.y + 2, pz, b(Blocks.POLISHED_ANDESITE));
        }
        for (int x : new int[] {-14, 14}) {
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) for (int y = 1; y <= 8; y++) o.bloque(s.x + x + a, s.y + y, s.z + 6 + c, y == 5 && c == -1 && a != 0 ? b(Blocks.SHROOMLIGHT) : piedra(x + a, y, c));
            for (int y = 1; y <= 2; y++) o.bloque(s.x + x, s.y + 2 + y, s.z + 5, b(Registros.ALGA.get()));
        }
        for (int l = -1; l <= 1; l += 2) Quinto.poste(o, s.x + l * 6, s.y + 1, s.z - 8, 4, -l);
    }

    private static final int MURO = 19, FONDO = -7;

    /** El embalse entero, alrededor del pilón: muros, el fondo con lo que se tragó, la escalera que baja y el agua que lo tapa. */
    private static void alberca(Obra o, Sala s) {
        int z0 = s.z - 17, z1 = s.z + 27;
        for (int x = -MURO - 2; x <= MURO + 2; x++) for (int z = z0 - 3; z <= z1 + 3; z++) {
            int px = s.x + x;
            boolean muro = Math.abs(x) >= MURO || z > z1;
            if (z < z0 && Math.abs(x) >= MURO) continue;
            if (muro) {
                int alto = 7 + (Math.floorMod(x + z, 6) < 3 ? 1 : 0) + (z > z1 ? 3 : 0);
                for (int y = FONDO - 1; y <= alto; y++) if (!enCamino(o, px, y, z)) {
                    // contrafuertes y, en lo alto, una hilera de aliviaderos con luz
                    BlockState q = y == 4 && Math.floorMod(x + z, 9) == 0 ? b(Blocks.SEA_LANTERN) : y == alto ? b(Blocks.POLISHED_ANDESITE) : piedra(px, y, z);
                    o.bloque(px, y, z, q);
                }
                continue;
            }
            double d = Math.hypot(x, z - s.z);
            for (int y = FONDO - 1; y <= -1; y++) {
                boolean macizo = y <= FONDO || z < z0 || d <= s.ancho && y < -1;
                if (macizo && Lienzo.alto(o.hay(px, y, z)) == 0) o.bloque(px, y, z, y <= FONDO ? Quinto.barro(px, y, z) : piedra(px, y, z));
                else if (!macizo && o.hay(px, y, z).is(Registros.AGUANEGRA.get())) o.lienzo.quitar(px, y, z);
            }
        }
        // la escalera, del pilón al fondo
        for (int k = 1; k <= -FONDO; k++) for (int x = -2; x <= 3; x++) for (int y = FONDO; y <= -k; y++) o.bloque(s.x + x, y, s.z + s.largo + k, y == -k ? b(Blocks.DEEPSLATE_TILES) : piedra(x, y, k));
        // lo que había en el fondo: tejados, ataúdes, una barca y los que ni se enteraron del agua
        for (int i = 0; i < 70; i++) {
            int x = s.x - MURO + 2 + azar(i, 1, 391, MURO * 2 - 3), z = z0 + 1 + azar(i, 2, 392, z1 - z0 - 2), y = FONDO + 1;
            if (Math.hypot(x - s.x, z - s.z) < s.ancho + 1.5 || Math.abs(x - s.x) < 6 && z > s.z || !o.hay(x, y, z).isAir() || Lienzo.alto(o.hay(x, y - 1, z)) != 1) continue;
            switch (i % 5) {
                case 0 -> o.bloque(x, y, z, Registros.ATAUD.get().de(Quinto.cualquiera(x, z), 2 + i % 2));
                case 1, 2 -> furioso(o, x, y, z, i % 3 == 0 ? 1 : 0);
                case 3 -> { for (int k = 0; k < 2 + i % 3; k++) o.bloque(x, y + k, z, b(Registros.ALGA.get())); }
                default -> o.bloque(x, y, z, Registros.LAPIDA.get().de(Quinto.cualquiera(x, z), 1 + i % 3));
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int k = -4; k <= 4; k++) for (int a = -3; a <= 3; a++) for (int y = 0; y <= 3 - Math.abs(a); y++)
            o.bloque(s.x + l * 13 + a, FONDO + 1 + y, s.z + 10 + k + l * 3, b(Tema.azar(a, y, k, 393, 5) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_PRISMARINE));
        LongArrayList agua = new LongArrayList();
        for (int x = s.x - MURO + 1; x < s.x + MURO; x++) for (int z = z0; z <= z1; z++) for (int y = FONDO + 1; y <= Quinto.AGUA; y++) {
            BlockState q = o.hay(x, y, z);
            if (q.isAir() || q.is(Registros.AGUANEGRA.get())) agua.add(BlockPos.asLong(x, y, z));
        }
        o.embalsar("embalse", agua);
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l * 7, s.y + 1, s.z + (l > 0 ? 3 : -3), b(Blocks.LANTERN));
    }

    /** Hueco o pared de un camino cubierto: eso no se tapa. */
    private static boolean enCamino(Obra o, int x, int y, int z) {
        for (Union u : o.uniones) if (u.tipo == Union.Tipo.PASILLO) {
            double[] c = u.cerca(x, z);
            double h = u.suelo(c[1]);
            if (c[0] <= u.mitad() + 1.6 && y >= h - 1 && y <= h + u.alto + 2) return true;
        }
        return false;
    }

    /** Donde va a parar lo que rebosa: una pila en medio, bocas en los muros y las marcas de hasta dónde llegó cada riada. */
    private static void rebosadero(Obra o, Sala s) {
        for (int i = 0; i < 8; i++) {
            double g = (i + 0.5) * Math.PI / 4;
            int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho - 1.4)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo - 1.4));
            if (!o.libreDePaso(x, s.y, z, 1)) continue;
            o.bloque(x, s.y + 4, z, b(Blocks.POLISHED_ANDESITE));
            for (int y = 1; y <= 3; y++) o.bloque(x, s.y + y, z, b(Registros.ALGA.get()));
            o.bloque(x, s.y, z, b(Blocks.MOSS_BLOCK));
        }
        Segundo.arrimados(o, s, (p, d) -> {
            BlockPos q = p.relative(d);
            for (int y : new int[] {3, 6}) if (!o.hay(q.getX(), s.y + y, q.getZ()).isAir()) o.bloque(q.getX(), s.y + y, q.getZ(), b(Blocks.POLISHED_BLACKSTONE_BRICKS));
        });
        for (int l = -1; l <= 1; l += 2) for (int y = 0; y <= 3; y++) o.bloque(s.x + l * 5, s.y + s.muro - y, s.z + 3, y == 3 ? b(Blocks.SOUL_LANTERN).setValue(BlockStateProperties.HANGING, true) : b(Blocks.CHAIN));
    }

    // --- La fosa ---------------------------------------------------------------------------------------------

    /** Un pozo de barro vivo. Las paredes agarran, los charcos también, y seis manos enormes sostienen el techo. */
    private static void fosa(Obra o, Sala s) {
        BlockState[] piel = {b(Registros.MANOS.get()), b(Blocks.PRISMARINE), b(Blocks.PACKED_MUD)};
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z), d = Math.hypot(x - s.x, z - s.z - 2);
            if (f > -3 || d < 7.5 || Lienzo.alto(o.hay(x, s.y, z)) == 0) continue;
            // charcos en anillos partidos, con terrones a un paso unos de otros
            boolean charco = Math.sin(d * 0.9) + 0.7 * Math.sin(Math.atan2(z - s.z, x - s.x) * 7 + d * 0.3) > 0.1;
            if (charco && o.libreDePaso(x, s.y, z, 0)) {
                o.bloque(x, s.y, z, b(Registros.AGUANEGRA.get()));
                o.bloque(x, s.y - 1, z, b(Registros.MANOS.get()));
                hueco(o, x, s.y - 2, z, b(Blocks.SOUL_SOIL));
                if (azar(x, z, 394, 12) == 0) furioso(o, x, s.y + 1, z, azar(z, x, 395, 5) == 0 ? 3 : 2);
            }
        }
        for (int i = 0; i < 6; i++) {
            double g = (i + 0.5) * Math.PI / 3, cx = s.x + Math.cos(g) * (s.ancho - 4), cz = s.z + Math.sin(g) * (s.largo - 4);
            if (!o.libreDePaso((int) cx, s.y, (int) cz, 2)) continue;
            double ix = -Math.cos(g), iz = -Math.sin(g);
            trazo(o, cx, s.y - 1, cz, cx + ix * 1.5, s.y + 9, cz + iz * 1.5, 1.7, piel);
            // la palma abierta contra el techo, con los dedos doblados
            for (int k = -2; k <= 2; k++) {
                double lx = cx + ix * 2 - iz * k * 1.3, lz = cz + iz * 2 + ix * k * 1.3;
                trazo(o, cx + ix * 1.5, s.y + 10, cz + iz * 1.5, lx, s.y + 13, lz, 0.9, piel);
                trazo(o, lx, s.y + 13, lz, lx + ix * (k == -2 ? 1 : 4), s.y + (k == -2 ? 12 : 15), lz + iz * (k == -2 ? 1 : 4), 0.7, piel);
            }
        }
        // de las paredes salen brazos, y de alguno cuelga la luz que le quitó a alguien
        Segundo.arrimados(o, s, (p, d) -> {
            int q = azar(p.getX(), p.getZ(), 396, 7), y = s.y + 2 + azar(p.getZ(), p.getX(), 397, 7);
            if (q > 1 || !o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) return;
            Direction v = d.getOpposite();
            for (int k = 0; k <= 1 + q; k++) o.bloque(p.getX() + v.getStepX() * k, y, p.getZ() + v.getStepZ() * k, b(Registros.MANOS.get()));
            if (y > s.y + 4) hueco(o, p.getX() + v.getStepX() * (1 + q), y - 1, p.getZ() + v.getStepZ() * (1 + q), b(Blocks.SOUL_LANTERN).setValue(BlockStateProperties.HANGING, true));
        });
    }

    // --- La quilla -------------------------------------------------------------------------------------------------

    /** Un cementerio de barcas: costillares de pie a los lados del camino, como una nave sin techo. */
    private static void costillas(Obra o, Sala s) {
        BlockState[] madera = {b(Blocks.STRIPPED_DARK_OAK_WOOD), b(Blocks.DARK_OAK_WOOD)};
        for (int z = -9; z <= 9; z += 3) for (int l = -1; l <= 1; l += 2) {
            if (azar(z, l, 398, 6) == 0) continue;
            int x = s.x + l * 11;
            if (s.borde(x, s.z + z) > -1 || !o.libreDePaso(x, s.y, s.z + z, 1)) continue;
            trazo(o, x - l * 2, s.y, s.z + z, x + l, s.y + 6, s.z + z, 0.6, madera);
            trazo(o, x + l, s.y + 6, s.z + z, x - l * 3, s.y + 12 - azar(z, l, 399, 4), s.z + z, 0.6, madera);
        }
        for (int l = -1; l <= 1; l += 2) Quinto.poste(o, s.x + l * 5, s.y + 1, s.z + 12, 5, -l);
        for (int i = 0; i < 6; i++) {
            int x = s.x - 14 + azar(i, 5, 400, 28), z = s.z - 12 + azar(i, 6, 401, 24);
            if (o.libre(s, x, z, 1)) o.bloque(x, s.y + 1, z, Registros.MONEDAS.get().de(Quinto.cualquiera(x, z), i % 2));
        }
    }

    /** El casco boca abajo: tablas a lo largo, la quilla por el medio, vías tapadas con lo que hubiera y una cadena que baja a algo. */
    private static void volcada(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            int tabla = Tema.azar(x, 0, Math.floorDiv(z + (x & 1) * 5, 9), 402, 9);
            Block q = x == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Math.floorMod(z, 10) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : tabla < 5 ? Blocks.DARK_OAK_PLANKS : tabla < 8 ? Blocks.SPRUCE_PLANKS : Blocks.MUDDY_MANGROVE_ROOTS;
            o.bloque(px, s.y, pz, x == 0 ? b(q).setValue(BlockStateProperties.AXIS, Direction.Axis.Z) : b(q));
            // el costado, que se curva hasta el agua
            double f = s.borde(px, pz);
            if (f > -3) for (int y = 1; y <= 4; y++) hueco(o, px, s.y - y, pz, b(Blocks.DARK_OAK_WOOD));
            if (f > -6 && f < -2 && azar(px, pz, 403, 40) == 0 && o.libre(s, px, pz, 0)) o.bloque(px, s.y + 1, pz, b(Blocks.BARREL));
        }
        // por los costados se le ven las cuadernas, más altas hacia popa y alguna partida
        BlockState[] madera = {b(Blocks.STRIPPED_DARK_OAK_WOOD), b(Blocks.DARK_OAK_WOOD)};
        for (int z = -20; z <= 24; z += 6) for (int l = -1; l <= 1; l += 2) {
            // por aquí le falta un pedazo
            if (z == -2 || z == 4) continue;
            double ancho = s.ancho * Math.sqrt(1 - sq(z / (double) s.largo)) - 1.5;
            int x = s.x + l * (int) ancho, alto = azar(z, l, 404, 4) == 0 ? 5 : 9 + (z + 20) / 6;
            if (!o.libreDePaso(x, s.y, s.z + z, 2)) continue;
            trazo(o, x, s.y - 2, s.z + z, x + l * 2, s.y + alto * 0.6, s.z + z, 1, madera);
            trazo(o, x + l * 2, s.y + alto * 0.6, s.z + z, x - l * 2, s.y + alto * 1.3, s.z + z, 0.8, madera);
            if (alto > 5 && z % 4 == 0) for (int k = 0; k < 4; k++) hueco(o, x - l, s.y + alto - k, s.z + z, k == 3 ? colgado() : b(Blocks.CHAIN));
        }
        bocados(o, s);
        // a los lados, una cadena de eslabones como puertas
        for (int l = -1; l <= 1; l += 2) for (int i = 0; i < 5; i++) {
            int x = s.x + l * (s.ancho + 2 + i * 3), y = s.y + 1 - i, cz = s.z + 13 * l;
            for (int a = -1; a <= 1; a++) for (int k = -2; k <= 2; k++) if (Math.abs(a) == 1 || Math.abs(k) == 2)
                o.bloque(x + (i % 2 == 0 ? 0 : a), y + k, cz + (i % 2 == 0 ? a : 0), b(Blocks.POLISHED_DEEPSLATE));
        }
    }

    /** Donde al casco le falta un pedazo: a los dos lados y a popa. Alrededor, las tablas que quedan de punta. */
    private static void bocados(Obra o, Sala s) {
        for (double[] p : new double[][] {{24, 2}, {-24, 2}, {0, 30}}) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            int px = s.x + (int) p[0] + x, pz = s.z + (int) p[1] + z;
            double d = Math.hypot(x, z);
            if (!s.dentro(px, pz)) continue;
            if (d < 4.7) for (int y = -8; y <= 5; y++) o.lienzo.quitar(px, s.y + y, pz);
            else if (d < 5.7) {
                o.bloque(px, s.y + 1, pz, b(Blocks.DARK_OAK_FENCE));
                if (azar(px, pz, 405, 4) == 0) o.bloque(px, s.y + 2, pz, b(Blocks.DARK_OAK_FENCE));
            }
        }
    }

    /** Lo que hay debajo: las piernas del que lleva la barca puesta y, delante, los pasajeros que nunca llegaron, sentados. Falta uno. */
    private static void pasaje(Obra o, Sala s) {
        BlockState[] piel = {b(Blocks.PRISMARINE), b(Blocks.PRISMARINE), b(Blocks.MOSSY_COBBLESTONE)}, madera = {b(Blocks.STRIPPED_DARK_OAK_WOOD), b(Blocks.DARK_OAK_WOOD)};
        for (int l = -1; l <= 1; l += 2) {
            trazo(o, s.x + l * 6, s.y + 1, s.z + 9, s.x + l * 5, s.y + s.muro + 1, s.z + 9, 2.2, piel);
            for (int k = 0; k < 4; k++) trazo(o, s.x + l * 6 - 1.5 + k, s.y + 1, s.z + 6, s.x + l * 6 - 1.5 + k, s.y + 1, s.z + 4, 0.7, piel);
        }
        // la barca de los que ya pasaron
        for (int z = -2; z <= 8; z++) {
            int m = z > 6 ? 2 : 3;
            for (int l = -1; l <= 1; l += 2) for (int y = 1; y <= (z % 4 == 0 ? 3 : 2); y++) if (Tema.azar(z, y, l, 406, 7) > 0) o.bloque(s.x + l * m, s.y + y, s.z + z, madera[y % 2]);
            if (z % 2 != 0 || z > 6) continue;
            for (int x = -2; x <= 2; x++) if (x != 0) {
                o.bloque(s.x + x, s.y + 1, s.z + z, b(Blocks.DARK_OAK_SLAB));
                // en el primer banco hay un hueco, con el agua de otro color
                boolean libre = z == -2 && x == 1;
                if (libre) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.SEA_LANTERN));
                else if (Math.abs(x) == 1 || azar(x, z, 407, 3) > 0) o.bloque(s.x + x, s.y + 2, s.z + z, Registros.ANIMA.get().de(Direction.NORTH, azar(x, z, 408, 4)));
            }
        }
        o.bloque(s.x, s.y + 3, s.z + 8, b(Blocks.LANTERN));
        for (int y = 1; y <= 2; y++) o.bloque(s.x, s.y + y, s.z + 8, madera[0]);
        for (int x = -s.ancho + 1; x < s.ancho; x++) for (int z = -s.largo + 1; z < s.largo; z++) {
            int px = s.x + x, pz = s.z + z, q = azar(px, pz, 409, 26);
            if (s.borde(px, pz) > -1 || Math.hypot(x, z + 6) < 3 || !o.hay(px, s.y + 1, pz).isAir()) continue;
            if (q < 4) for (int y = 1; y <= 1 + azar(pz, px, 410, 4); y++) hueco(o, px, s.y + y, pz, b(Registros.ALGA.get()));
            else if (q == 5) o.bloque(px, s.y + 1, pz, Registros.MONEDAS.get().de(Quinto.cualquiera(px, pz), azar(px, pz, 411, 2)));
            else if (q == 6) furioso(o, px, s.y + 1, pz, 2);
            else if (q == 7) o.bloque(px, s.y, pz, b(Blocks.SEA_LANTERN));
        }
    }
}
