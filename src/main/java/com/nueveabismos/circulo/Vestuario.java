package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Octavo.cadena;
import static com.nueveabismos.circulo.Octavo.comediante;
import static com.nueveabismos.circulo.Octavo.telon;
import static com.nueveabismos.circulo.Octavo.tramoya;
import static com.nueveabismos.circulo.Octavo.tronco;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Los adornos de los dos caminos gemelos del octavo círculo: tocadores, vestuarios, espejos y el guardarropa. */
final class Vestuario {
    /** Hileras de ropa de cada vestuario, a lo largo: el hueco va cambiando de lado. */
    private static final int[] HILERAS = {-10, 0, 9};

    private Vestuario() {}

    static void apuntar() {
        Ganchos.accion("dobles", Dobles::new);
        Ganchos.adorno("tocador", Vestuario::tocador);
        Ganchos.adorno("vestuario", Vestuario::vestuario);
        Ganchos.adorno("espejos", Vestuario::espejos);
        Ganchos.adorno("guardarropa", Vestuario::guardarropa);
    }

    static BlockState percha(Direction d, int tipo) { return Registros.PERCHA.get().de(d, tipo); }

    /** Un marco de bombillas con su espejo empañado, en una pared. {@code d}: hacia dónde queda la pared. */
    private static void espejo(Obra o, int x, int y, int z, Direction d, int medio, int alto, boolean roto) {
        Direction l = d.getClockWise();
        for (int a = -medio; a <= medio; a++) for (int k = 0; k <= alto; k++) {
            boolean marco = Math.abs(a) == medio || k == 0 || k == alto;
            BlockState v = marco ? b((a + k) % 2 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.STRIPPED_DARK_OAK_WOOD) : roto && Tema.azar(a, k, z, 861, 3) == 0 ? b(Blocks.BLACK_CONCRETE) : b(k > alto / 2 ? Blocks.LIGHT_BLUE_TERRACOTTA : Blocks.LIGHT_GRAY_CONCRETE);
            o.bloque(x + l.getStepX() * a, y + k, z + l.getStepZ() * a, v);
        }
    }

    /** Un camerino: tocadores con bombillas a los lados, ropa por las sillas y alguien sentado que no se vuelve. */
    private static void tocador(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y, s.z + z, telon());
        for (int l = -1; l <= 1; l += 2) {
            Direction pared = l > 0 ? Direction.EAST : Direction.WEST;
            int px = s.x + l * s.ancho;
            for (int z = -8; z <= 8; z += 8) {
                espejo(o, px + l, s.y + 2, s.z + z, pared, 2, 4, z == -8 && l > 0);
                for (int a = -2; a <= 2; a++) o.bloque(px, s.y + 1, s.z + z + a, b(a == 0 ? Blocks.BARREL : Blocks.DARK_OAK_PLANKS));
                o.bloque(px, s.y + 2, s.z + z - 2, tramoya(pared.getOpposite(), 2));
                o.bloque(px, s.y + 2, s.z + z + 2, z == 0 ? tramoya(pared.getOpposite(), 3) : Registros.AJUAR.get().de(pared.getOpposite(), 2));
                if (z != 0) o.bloque(px - l * 2, s.y + 1, s.z + z, Octavo.butaca(pared.getOpposite(), z < 0 && l > 0 ? 2 : 0));
            }
            for (int z = -4; z <= 4; z += 8) for (int a = -1; a <= 1; a++) hueco(o, px, s.y + 1, s.z + z + a, percha(Direction.EAST, azar(px, z + a, 862, 3)));
            for (int z = -11; z <= 11; z += 22) o.bloque(px, s.y + 1, s.z + z, comediante(pared.getOpposite(), z > 0 ? 3 : 2));
        }
        // bombillas por el techo, en guirnalda
        for (int z = -10; z <= 10; z += 5) for (int x = -s.ancho; x <= s.ancho; x++) hueco(o, s.x + x, s.y + s.muro - 1, s.z + z, x % 4 == 0 ? b(Blocks.OCHRE_FROGLIGHT) : tronco(Direction.Axis.X));
    }

    /** Un pasillo hecho de ropa colgada, en dos pisos. Los dos vestuarios son iguales, uno al revés que el otro. */
    private static void vestuario(Obra o, Sala s) {
        int lado = s.x > 0 ? 1 : -1;
        for (int i = 0; i < HILERAS.length; i++) for (int x = -s.ancho; x <= s.ancho; x++) {
            int z = s.z + HILERAS[i], hueco = lado * (i % 2 == 0 ? 6 : -6);
            boolean paso = Math.abs(x - hueco) <= 2;
            if (!paso) o.bloque(s.x + x, s.y + 1, z, percha(Direction.NORTH, azar(x, z, 863, 4)));
            o.bloque(s.x + x, s.y + 5, z, percha(Direction.SOUTH, azar(x, z, 864, 4)));
            o.bloque(s.x + x, s.y + 7, z, tronco(Direction.Axis.X));
            if (Math.abs(x - hueco) == 3) for (int y = 1; y <= 7; y++) o.bloque(s.x + x, s.y + y, z, y == 4 ? b(Blocks.SHROOMLIGHT) : tronco(Direction.Axis.Y));
        }
        arrimados(o, s, (p, d) -> {
            if (d.getAxis() != Direction.Axis.X || !o.hay(p.getX(), s.y + 1, p.getZ()).isAir()) return;
            int z = p.getZ() - s.z;
            // baldas con sombrereras y cabezas de madera
            if (z >= 3 && z <= 7 || z >= -6 && z <= -2) return;
            o.bloque(p.getX(), s.y + 3, p.getZ(), b(Blocks.DARK_OAK_PLANKS));
            if (Math.floorMod(z, 3) == 0) hueco(o, p.getX(), s.y + 4, p.getZ(), z % 2 == 0 ? b(Blocks.BARREL) : tramoya(d.getOpposite(), 3));
            if (Math.floorMod(z, 5) == 1) hueco(o, p.getX(), s.y + 1, p.getZ(), comediante(d.getOpposite(), azar(z, s.x, 865, 3)));
        });
        for (int i = 0; i < 5; i++) {
            int x = s.x - 6 + azar(i, s.x, 866, 13), z = s.z - 13 + i * 6;
            cadena(o, x, s.y + 8, s.y + s.muro, z);
            hueco(o, x, s.y + 7, z, b(Blocks.SHROOMLIGHT));
        }
    }

    /** Una sala partida en dos: en cada mitad, un ventanal entre bombillas y, detrás, un escaparate con luz. */
    private static void espejos(Obra o, Sala s) {
        for (int z = -s.largo; z <= 11; z++) for (int x = -1; x <= 1; x++) for (int y = 1; y < s.muro; y++) o.bloque(s.x + x, s.y + y, s.z + z, x == 0 ? b(Blocks.DARK_OAK_PLANKS) : Math.floorMod(z, 6) == 0 ? tronco(Direction.Axis.Y) : y == 1 || y == 8 ? b(Blocks.DARK_OAK_PLANKS) : telon());
        int vz = s.z + Dobles.VIDRIO;
        for (int l = -1; l <= 1; l += 2) {
            for (int x = 2; x <= s.ancho; x++) {
                for (int y = 6; y < s.muro; y++) o.bloque(s.x + l * x, s.y + y, vz, y == 6 ? b(x % 2 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.STRIPPED_DARK_OAK_WOOD) : telon());
                // el suelo del escaparate, y la raya que no se pasa
                for (int z = Dobles.VIDRIO; z <= 11; z++) o.bloque(s.x + l * x, s.y, s.z + z, b(z == Dobles.VIDRIO ? Blocks.STRIPPED_DARK_OAK_WOOD : (x + z) % 2 == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_QUARTZ));
                for (int z = Dobles.VIDRIO + 1; z <= 10; z += 3) if (x % 3 == 2) hueco(o, s.x + l * x, s.y + s.muro - 1, s.z + z, b(Blocks.SHROOMLIGHT));
            }
            // un cerco en el suelo: ahí se ven mejor el uno al otro
            for (int x = -6; x <= 6; x++) for (int z = -7; z <= 3; z++) if (Math.abs(Math.hypot(x, (z + 2) * 1.2) - 5.6) < 0.6) o.bloque(s.x + l * Dobles.LADO + x, s.y, s.z + z, b(Blocks.STRIPPED_BIRCH_WOOD));
            int px = s.x + l * s.ancho;
            for (int z = -13; z <= 1; z += 7) espejo(o, px + l, s.y + 1, s.z + z, l > 0 ? Direction.EAST : Direction.WEST, 2, 6, z == 1);
            for (int z = -16; z <= 4; z += 7) hueco(o, px, s.y + 1, s.z + z, comediante(l > 0 ? Direction.WEST : Direction.EAST, l > 0 ? 1 : 0));
        }
    }

    /** El traje de alguien enorme, vacío, colgado del techo: manto, mangas y una careta donde iría la cara. */
    private static void traje(Obra o, Sala s, int cx, int cz, int y0, int alto, Block tela, Block vuelta, boolean risa) {
        int hx = Integer.signum(s.x - cx) * (Math.abs(s.x - cx) >= Math.abs(s.z - cz) ? 1 : 0), hz = hx != 0 ? 0 : Integer.signum(s.z - cz);
        for (int y = 0; y < alto; y++) {
            double r = 3.3 - 1.6 * y / alto + 0.3 * Math.sin(y * 1.1);
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z), g = Math.atan2(z, x);
                if (d > r + 0.3 || d < r - 0.9 || y < Tema.azar(cx + x, 0, cz + z, 867, 3)) continue;
                // por delante va abierto: dentro no hay nada
                if ((x * hx + z * hz) > r - 1.2 && Math.abs(x * hz + z * hx) < 1) continue;
                hueco(o, cx + x, y0 + y, cz + z, b(Math.sin(g * 7) > 0.5 ? vuelta : tela));
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int k = 2; k <= 5; k++) for (int y = 0; y <= 1; y++) hueco(o, cx + l * k * Math.abs(hz), y0 + alto - 2 - (k - 2) + y, cz + l * k * Math.abs(hx), b(k == 5 ? vuelta : tela));
        for (int a = -2; a <= 2; a++) for (int k = 0; k <= 4; k++) {
            if (Math.abs(a) == 2 && (k == 0 || k == 4)) continue;
            boolean ojo = k == 3 && Math.abs(a) == 1, boca = risa ? k == 1 && Math.abs(a) <= 1 : k == 1 && a == 0;
            o.bloque(cx + hx + a * Math.abs(hz), y0 + alto + k, cz + hz + a * Math.abs(hx), b(ojo || boca ? Blocks.BLACK_CONCRETE : Blocks.SMOOTH_QUARTZ));
        }
        cadena(o, cx, y0 + alto, s.y + s.muro, cz);
    }

    /** Donde se guarda la ropa de todos los que ya han salido: trajes gigantes por arriba, percheros en corro y, al fondo, un armario por el que se sale. */
    private static void guardarropa(Obra o, Sala s) {
        Block[][] telas = {{Blocks.GRAY_WOOL, Blocks.BLACK_WOOL}, {Blocks.PURPLE_TERRACOTTA, Blocks.BLACK_WOOL}, {Blocks.BROWN_WOOL, Blocks.BROWN_TERRACOTTA}, {Blocks.WHITE_TERRACOTTA, Blocks.RED_TERRACOTTA}, {Blocks.CYAN_TERRACOTTA, Blocks.BLUE_TERRACOTTA}, {Blocks.RED_TERRACOTTA, Blocks.BLACK_WOOL}};
        int[][] sitios = {{12, -7}, {-12, -7}, {13, 5}, {-13, 5}, {6, -13}, {-6, -13}};
        for (int i = 0; i < sitios.length; i++) traje(o, s, s.x + sitios[i][0], s.z + sitios[i][1], s.y + 5, 6, telas[i][0], telas[i][1], i % 2 == 0);
        // percheros bajos, contra el muro
        for (int g = 0; g < 360; g += 6) {
            double r = Math.toRadians(g);
            int x = s.x + (int) Math.round(Math.cos(r) * 15.5), z = s.z + (int) Math.round(Math.sin(r) * 15.5);
            if (g / 6 % 5 == 4 || s.borde(x, z) > -1 || !o.libre(s, x, z, 0)) continue;
            o.bloque(x, s.y + 1, z, percha(Math.abs(Math.cos(r)) > 0.7 ? Direction.EAST : Direction.NORTH, azar(x, z, 868, 4)));
        }
        // baúles y maniquíes sueltos
        for (int i = 0, van = 0; i < 90 && van < 9; i++) {
            int x = s.x - 14 + azar(i, 3, 869, 29), z = s.z - 14 + azar(i, 4, 870, 26);
            if (Math.hypot(x - s.x, z - s.z) < 9 || !o.libre(s, x, z, 1)) continue;
            o.bloque(x, s.y + 1, z, van++ % 3 == 0 ? comediante(cualquiera(x, z), van % 4) : van % 3 == 1 ? tramoya(cualquiera(x, z), 3) : b(Blocks.BARREL));
        }
        // el armario: cuerpo de madera, cornisa y las dos hojas a los lados
        int fz = s.z + s.largo;
        for (int x = -6; x <= 6; x++) for (int y = 1; y <= 11; y++) for (int z = -2; z <= 0; z++) {
            boolean vano = Math.abs(x) <= 2 && y <= 5;
            if (vano) continue;
            boolean canto = Math.abs(x) == 6 || Math.abs(x) == 3 || y == 1 || y == 6 || y == 10;
            o.bloque(s.x + x, s.y + y, fz + z, y == 11 ? tronco(Direction.Axis.X) : b(canto ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.SPRUCE_PLANKS));
        }
        for (int l = -1; l <= 1; l += 2) {
            o.bloque(s.x + l * 3, s.y + 3, fz - 3, b(Blocks.OCHRE_FROGLIGHT));
            for (int a = -1; a <= 1; a++) o.bloque(s.x + l * 5 + a, s.y + 8, fz - 3, Registros.CARETA.get().de(Direction.NORTH, a == 0 ? 2 : a > 0 ? 0 : 1));
        }
    }
}
