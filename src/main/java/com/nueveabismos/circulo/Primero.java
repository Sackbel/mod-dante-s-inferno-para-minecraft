package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Estampa;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Lo que el primer círculo tiene en Java: sus grandes decorados y sus mecánicas. */
final class Primero {
    private Primero() {}

    static void apuntar() {
        Ganchos.accion("feretro", Feretro::new);
        Ganchos.accion("derrumbe", Derrumbe::new);
        Ganchos.adorno("fosa", Primero::fosa);
        Ganchos.adorno("cola", Primero::cola);
        Ganchos.adorno("cola_suelta", Primero::colaSuelta);
        Ganchos.adorno("lapidas", Primero::lapidas);
        Ganchos.adorno("colosos", Primero::colosos);
        Ganchos.adorno("raices", Primero::raices);
        Ganchos.adorno("inacabado", Primero::inacabado);
        Ganchos.adorno("grua", Primero::grua);
        Ganchos.adorno("rendijas", Primero::rendijas);
        Ganchos.adorno("costillas", Primero::costillas);
        Ganchos.adorno("calavera", Primero::calavera);
        Ganchos.adorno("platillos", Primero::platillos);
        Ganchos.adorno("estantes", Primero::estantes);
        Ganchos.adorno("tribunal", Primero::tribunal);
    }

    // --- Ayudas ----------------------------------------------------------------------------------

    private static int azar(int x, int z, int cual, int tope) { return Tema.azar(x, 0, z, cual, tope); }
    private static BlockState b(Block b) { return b.defaultBlockState(); }
    private static BlockState anima(Direction d, int x, int z) { return Registros.ANIMA.get().de(d, azar(x, z, 40, 4)); }
    private static BlockState lapida(Direction d, int x, int z) { return Registros.LAPIDA.get().de(d, azar(x, z, 41, 4)); }
    private static BlockState cadena() { return b(Blocks.CHAIN); }

    /** Solo donde no haya nada, para no tapar un paso. */
    private static void hueco(Obra o, int x, int y, int z, BlockState s) { if (o.hay(x, y, z).isAir()) o.bloque(x, y, z, s); }

    private static void caja(Obra o, int x0, int y0, int z0, int x1, int y1, int z1, BlockState... s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) o.bloque(x, y, z, s[Tema.azar(x, y, z, 42, s.length)]);
    }

    /** Bola achatada, con lo que diga cada punto; null no toca nada. */
    private interface Punto { BlockState en(int x, int y, int z); }

    private static void bola(Obra o, int cx, int cy, int cz, double rx, double ry, double rz, Punto que) {
        for (int x = (int) -rx; x <= rx; x++) for (int y = (int) -ry; y <= ry; y++) for (int z = (int) -rz; z <= rz; z++) {
            if (x * x / (rx * rx) + y * y / (ry * ry) + z * z / (rz * rz) > 1) continue;
            BlockState s = que.en(x, y, z);
            if (s != null) o.bloque(cx + x, cy + y, cz + z, s);
        }
    }

    // --- La fosa ------------------------------------------------------------------------------------

    /** Paredes altísimas con ataúdes asomando y raíces que cuelgan del borde. */
    private static void fosa(Obra o, Sala s) {
        for (int x = s.x - s.ancho - 1; x <= s.x + s.ancho + 1; x++) for (int z = s.z - s.largo - 1; z <= s.z + s.largo + 1; z++) {
            double f = s.borde(x, z);
            // la pared se cierra hacia arriba
            if (f <= 0 && f > -3.4) for (int y = Math.max(9, (int) (s.muro * 0.45 - f * 3.4)); y < s.muro; y++) hueco(o, x, s.y + y, z, s.tema.en(Tema.Rol.MURO, x, s.y + y, z));
            if (f > 0 || f <= -1) continue;
            int t = azar(x, z, 43, 10);
            if (t > 3) continue;
            Direction d = haciaDentro(s, x, z);
            int y = s.y + 1 + azar(x, z, 44, 3) * 3;
            if (o.hay(x, y, z).isAir() && o.hay(x, y + 1, z).isAir() && !o.hay(x - d.getStepX(), y, z - d.getStepZ()).isAir() && o.libreDePaso(x, s.y, z, 2)) {
                if (y > s.y + 1) o.bloque(x, y - 1, z, b(Blocks.ROOTED_DIRT));
                o.bloque(x, y, z, Registros.ATAUD.get().de(d, t < 2 ? 1 : 0));
            }
        }
        raices(o, s);
    }

    private static Direction haciaDentro(Sala s, int x, int z) {
        double dx = (s.x - x) / (double) s.ancho, dz = (s.z - z) / (double) s.largo;
        return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Direction.EAST : Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** Raíces gordas que bajan por los muros y otras finas que cuelgan. */
    private static void raices(Obra o, Sala s) {
        int alto = s.techo ? s.muro - 1 : s.muro;
        for (int i = 0; i < (s.ancho + s.largo) / 3; i++) {
            int x = s.x - s.ancho + Tema.azar(i, s.x, s.z, 45, s.ancho * 2), z = s.z - s.largo + Tema.azar(i, s.z, s.x, 46, s.largo * 2);
            double f = s.borde(x, z);
            if (f > -1 || !s.techo && f < -3) continue;
            int largo = 2 + Tema.azar(i, x, z, 47, Math.max(2, alto - 5));
            for (int y = alto; y > alto - largo && y > 3; y--) hueco(o, x, s.y + y, z, b(y > alto - largo / 2 ? Blocks.MANGROVE_ROOTS : Blocks.HANGING_ROOTS));
        }
    }

    // --- La cola ------------------------------------------------------------------------------------

    /** Una sola fila que da vueltas por toda la llanura y sigue más allá de sus muros, hasta perderse en la niebla. */
    private static void cola(Obra o, Sala s) {
        int vuelta = 0;
        for (int z = -s.largo + 9; z <= s.largo - 8; z += 6, vuelta++) {
            Direction d = vuelta % 2 == 0 ? Direction.EAST : Direction.WEST;
            for (int x = -s.ancho; x <= s.ancho; x += 2) {
                int px = s.x + x, pz = s.z + z + azar(x, z, 48, 5) / 4;
                if (azar(px, pz, 49, 14) > 0 && s.borde(px, pz) < -3 && o.libreDePaso(px, s.y, pz, 1) && o.hay(px, s.y + 1, pz).isAir()) o.bloque(px, s.y + 1, pz, anima(d, px, pz));
            }
            // el extremo por el que gira
            for (int k = 2; k < 6; k += 2) {
                int px = s.x + (d == Direction.EAST ? 1 : -1) * (s.ancho - 11), pz = s.z + z + k;
                if (s.borde(px, pz) < -3 && o.hay(px, s.y + 1, pz).isAir()) o.bloque(px, s.y + 1, pz, anima(Direction.SOUTH, px, pz));
            }
        }
        for (int lado = -1; lado <= 1; lado += 2) for (int fila = 0; fila < 3; fila++) {
            int z0 = s.z - 18 + fila * 17;
            for (int x = s.ancho + 5; x < s.ancho + 58; x++) {
                int px = s.x + lado * x, pz = z0 + (int) Math.round(Math.sin(x * 0.13 + fila) * 3);
                for (int k = -2; k <= 2; k++) {
                    o.bloque(px, s.y + 3, pz + k, s.tema.en(Tema.Rol.SUELO, px, s.y, pz + k));
                    if (Math.abs(k) < 2) o.bloque(px, s.y + 2, pz + k, s.tema.en(Tema.Rol.HONDO, px, s.y, pz + k));
                }
                if (x % 2 == 0) o.bloque(px, s.y + 4, pz, anima(lado > 0 ? Direction.WEST : Direction.EAST, px, pz));
            }
        }
    }

    /** Dos hileras a los lados del paso, que miran hacia donde se va. */
    private static void colaSuelta(Obra o, Sala s) {
        for (int lado = -1; lado <= 1; lado += 2) for (int fila = 0; fila < 2; fila++) for (int z = -s.largo + 3; z < s.largo - 2; z += 2) {
            int x = s.x + lado * (s.ancho * (6 + fila * 2) / 10) + azar(z, lado, 50, 2), pz = s.z + z;
            if (azar(x, pz, 51, 5) > 0 && o.libre(s, x, pz, 0)) o.bloque(x, s.y + 1, pz, anima(Direction.SOUTH, x, pz));
        }
    }

    // --- Las lápidas en blanco -------------------------------------------------------------------------

    /** Hileras de cementerio, todas hacia quien llega. */
    private static void lapidas(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x += 3) for (int z = -s.largo; z <= s.largo; z += 4) {
            int px = s.x + x, pz = s.z + z;
            // el centro queda despejado para pelear
            if (s.borde(px, pz) < -Math.min(s.ancho, s.largo) * 0.45 || azar(px, pz, 52, 5) == 0 || !o.libre(s, px, pz, 0)) continue;
            o.bloque(px, s.y + 1, pz, lapida(Direction.NORTH, px, pz));
        }
    }

    /** Lápidas como torres, clavadas en el vacío alrededor. */
    private static void colosos(Obra o, Sala s) {
        BlockState[] piedra = {b(Blocks.CALCITE), b(Blocks.DIORITE), b(Blocks.CALCITE), b(Blocks.TUFF)};
        for (int i = 0; i < 4; i++) {
            int lado = i % 2 == 0 ? 1 : -1, x = s.x + lado * (s.ancho + 20 + Tema.azar(i, s.z, 0, 53, 16)), z = s.z - s.largo + i * s.largo * 2 / 3 + Tema.azar(i, s.z, 1, 54, 8);
            int ancho = 5 + Tema.azar(i, s.z, 2, 55, 4), alto = 18 + Tema.azar(i, s.z, 3, 56, 16), pie = s.y - 22;
            boolean sitio = true;
            for (Sala t : o.salas.values()) if (Math.abs(t.y - s.y) < 40 && t.borde(x, z) < 12) sitio = false;
            for (Union u : o.uniones) if (u.cerca(x, z)[0] < 16) sitio = false;
            if (!sitio) continue;
            for (int a = -ancho; a <= ancho; a++) for (int y = pie; y <= s.y + alto; y++) for (int k = 0; k < 3; k++) {
                int arriba = y - (s.y + alto - ancho);
                if (arriba > 0 && a * a + arriba * arriba > ancho * ancho) continue;
                // el hueco donde iba el nombre
                boolean nombre = k != 1 && Math.abs(a) < ancho - 1 && y > s.y + alto - ancho * 2.2 && arriba < 1;
                if (!nombre) o.bloque(x + a, y - Tema.azar(a, i, 0, 57, 2), z + k, piedra[Tema.azar(x + a, y, z, 58, 4)]);
            }
        }
    }

    // --- El nido ----------------------------------------------------------------------------------------

    /** Un gigante a medio esculpir que sale de la pared, con su lápida a cuestas. */
    private static void inacabado(Obra o, Sala s) {
        int x = s.x + s.ancho - 10, z = s.z + 2, y = s.y;
        BlockState[] roca = {b(Blocks.DEEPSLATE), b(Blocks.COBBLED_DEEPSLATE), b(Blocks.POLISHED_DEEPSLATE), b(Blocks.DEEPSLATE)}, lisa = {b(Blocks.CALCITE), b(Blocks.CALCITE), b(Blocks.DIORITE)};
        caja(o, x - 1, y + 1, z - 6, x + 5, y + 6, z + 6, roca);
        caja(o, x - 2, y + 7, z - 5, x + 4, y + 14, z + 5, roca);
        bola(o, x - 1, y + 18, z, 4.2, 4.6, 3.8, (a, h, c) -> a < -2 && h < 2 && h > -2 ? b(Blocks.CALCITE) : roca[Tema.azar(a, h, c, 59, 4)]);
        // brazo apoyado en el suelo, y el otro sin acabar
        for (int i = 0; i < 9; i++) caja(o, x - 3 - i / 3, y + 13 - i, z - 8, x - i / 3, y + 14 - i, z - 6, roca);
        caja(o, x - 8, y + 1, z - 9, x - 4, y + 3, z - 5, roca);
        caja(o, x - 3, y + 10, z + 6, x, y + 13, z + 8, lisa);
        // la lápida, en blanco
        caja(o, x + 4, y + 4, z - 8, x + 6, y + 24, z + 8, lisa);
        for (int lado = -7; lado <= 7; lado += 14) for (int h = 5; h < 23; h += 3) o.bloque(x + 3, y + h, z + lado, b(Blocks.SHROOMLIGHT));
        // y otros más pequeños en sus nichos, esperando turno
        for (int i = 0; i < 7; i++) {
            double g = Math.PI * (0.62 + i * 0.13);
            int px = s.x + (int) Math.round(Math.cos(g) * (s.ancho - 2)), pz = s.z + (int) Math.round(Math.sin(g) * (s.largo - 2));
            if (!o.libreDePaso(px, s.y, pz, 3)) continue;
            caja(o, px - 1, y + 1, pz - 1, px + 1, y + 3 + i % 3, pz + 1, roca);
            o.bloque(px, y + 4 + i % 3, pz, b(i % 2 == 0 ? Blocks.SMOOTH_STONE : Blocks.CHISELED_STONE_BRICKS));
        }
    }

    /** Mástil con un brazo del que cuelga una losa, sobre el agujero. */
    private static void grua(Obra o, Sala s) {
        int x = s.x + 5, z = s.z + 15, y = s.y;
        for (int h = 1; h <= 13; h++) o.bloque(x, y + h, z, b(Blocks.STRIPPED_SPRUCE_LOG));
        for (int i = -7; i <= 2; i++) o.bloque(x + i, y + 13, z, b(Blocks.STRIPPED_SPRUCE_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        for (int h = 8; h <= 12; h++) o.bloque(x - 5, y + h, z, cadena());
        caja(o, x - 7, y + 6, z, x - 3, y + 7, z, b(Blocks.SMOOTH_STONE));
        o.bloque(x + 2, y + 12, z, b(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true));
    }

    // --- El osario --------------------------------------------------------------------------------------

    /** El muro que separa a los hermanos tiene barrotes: se oyen y se ven. */
    private static void rendijas(Obra o, Sala s) {
        for (int z = -4; z <= 4; z += 2) for (int y = 2; y <= 3; y++) for (int k = 1; k <= 2; k++) {
            int x = s.x - s.ancho - k;
            if (k == 1) o.bloque(x, s.y + y, s.z + z, b(Blocks.IRON_BARS));
        }
    }

    /** El camino va por dentro de un costillar enorme. */
    private static void costillas(Obra o, Sala s) {
        BlockState hueso = b(Blocks.BONE_BLOCK);
        for (int z = -s.largo + 3; z <= s.largo - 3; z += 6) {
            double k = 1 - Math.abs(z) / (s.largo * 2.2), rx = (s.ancho + 4) * k + 2, ry = 13 * k;
            for (int i = 0; i <= 60; i++) {
                double g = Math.PI * i / 60;
                int x = (int) Math.round(Math.cos(g) * rx), y = (int) Math.round(Math.sin(g) * ry) + 2;
                for (int t = 0; t < 2; t++) o.bloque(s.x + x, s.y + y, s.z + z + t, hueso);
            }
            // vértebra
            caja(o, s.x - 1, s.y + (int) ry + 1, s.z + z - 1, s.x + 1, s.y + (int) ry + 3, s.z + z + 2, hueso);
            o.bloque(s.x, s.y + (int) ry, s.z + z, cadena());
            o.bloque(s.x, s.y + (int) ry - 1, s.z + z, b(Blocks.SOUL_LANTERN).setValue(BlockStateProperties.HANGING, true));
        }
        for (int z = -s.largo; z <= s.largo; z++) o.bloque(s.x, s.y + 13 - Math.abs(z) / 5, s.z + z, hueso);
    }

    /** Una calavera del tamaño de una iglesia, incrustada en el muro, con luz en las cuencas. */
    private static void calavera(Obra o, Sala s) {
        int x = s.x + s.ancho - 1, y = s.y + 9;
        BlockState hueso = b(Blocks.BONE_BLOCK), negro = b(Blocks.BLACK_CONCRETE);
        bola(o, x, y, s.z, 7, 8.5, 9, (a, h, c) -> {
            if (a > 4) return null;
            boolean cuenca = Math.hypot((Math.abs(c) - 3.6) / 2.3, (h - 0.5) / 2.2) < 1, nariz = Math.abs(c) <= (-h - 2) / 2.0 && h < -2 && h > -6;
            if ((cuenca || nariz) && a < -2) return b(Blocks.AIR);
            if (cuenca && a < 0) return b(Blocks.SHROOMLIGHT);
            return nariz && a < 0 ? negro : hueso;
        });
        // dientes
        for (int c = -5; c <= 5; c++) for (int h = 1; h <= 3; h++) if (Math.floorMod(c, 2) == 0 || h == 3) o.bloque(x - 4, s.y + h, s.z + c, hueso);
    }

    // --- Los papeles --------------------------------------------------------------------------------------

    /** Platos de balanza colgados del techo, a distintas alturas. */
    private static void platillos(Obra o, Sala s) {
        int alto = s.muro - (s.techo ? 1 : -4);
        for (int i = 0; i < (s.ancho + s.largo) * 2 / 3; i++) {
            int x = s.x - s.ancho + Tema.azar(i, s.x, s.z, 60, s.ancho * 2), z = s.z - s.largo + Tema.azar(i, s.z, s.x, 61, s.largo * 2);
            if (s.borde(x, z) > -2) continue;
            int y = 5 + Tema.azar(i, x, z, 62, Math.max(1, alto - 7));
            if (!s.techo) continue;
            for (int h = y + 1; h <= alto; h++) hueco(o, x, s.y + h, z, cadena());
            hueco(o, x, s.y + y, z, b(Registros.BALANZA.get()));
        }
    }

    /** Estanterías que suben hasta perderse, con escaleras de mano. */
    private static void estantes(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0 || f <= -1) continue;
            for (int y = 7; y < s.muro; y++) if (y % 5 == 2) hueco(o, x, s.y + y, z, b(Blocks.DARK_OAK_SLAB));
            if (azar(x, z, 63, 9) == 0) {
                hueco(o, x, s.y + 8, z, b(Blocks.LANTERN));
            }
        }
    }

    // --- El juzgado ----------------------------------------------------------------------------------------

    /** El estrado, hecho de ataúdes, y la balanza mayor, que cuelga sobre las dos losas. */
    private static void tribunal(Obra o, Sala s) {
        BlockState caja = b(Registros.ATAUDES.get()), roble = b(Blocks.DARK_OAK_PLANKS), oro = b(Blocks.GILDED_BLACKSTONE), bronce = b(Blocks.CUT_COPPER);
        int y = s.y;
        for (int i = 0; i < 6; i++) caja(o, s.x - 15 + i * 2, y + 1 + i * 2, s.z + 22 + i, s.x + 15 - i * 2, y + 2 + i * 2, s.z + 29, i % 2 == 0 ? caja : roble, caja);
        for (int lado = -1; lado <= 1; lado += 2) {
            for (int h = 1; h <= 19; h++) for (int a = 0; a < 2; a++) o.bloque(s.x + lado * 18 + a, y + h, s.z + 23, h % 6 == 0 ? oro : b(Blocks.POLISHED_BLACKSTONE_BRICKS));
            o.bloque(s.x + lado * 18, y + 20, s.z + 23, b(Blocks.SOUL_LANTERN));
            o.bloque(s.x + lado * 18 + 1, y + 20, s.z + 23, b(Blocks.SOUL_LANTERN));
        }
        // el fiel, y el brazo vencido hacia un lado
        for (int h = 14; h <= 25; h++) o.bloque(s.x, y + h, s.z, h > 21 ? oro : cadena());
        for (int x = -15; x <= 15; x++) for (int k = 0; k < 2; k++) o.bloque(s.x + x, y + 21 + k + Math.round(x / 7.5F), s.z, bronce);
        for (int lado = -1; lado <= 1; lado += 2) {
            int cx = s.x + lado * 14, plato = y + 9 + lado * 2;
            for (int[] e : new int[][] {{3, 0}, {-3, 0}, {0, 3}, {0, -3}}) for (int h = plato + 1; h <= y + 21 + lado * 2; h++) {
                double t = (h - plato) / (double) (y + 21 + lado * 2 - plato);
                o.bloque(cx + (int) Math.round(e[0] * (1 - t)), h, s.z + (int) Math.round(e[1] * (1 - t)), cadena());
            }
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z);
                if (d <= 4.3) o.bloque(cx + x, plato + (d > 3.4 ? 1 : 0), s.z + z, bronce);
            }
        }
        // cientos de platillos, sin techo del que colgar: de los muros salen vigas
        for (int i = 0; i < 28; i++) {
            double g = i * Math.PI / 14;
            for (int r = 2; r <= 5 + i % 3 * 2; r++) {
                int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho - r)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo - r)), h = y + 13 + i * 5 % 9;
                hueco(o, x, h, z, roble);
                if (r % 3 != 1) continue;
                int largo = 1 + (i + r) % 4;
                for (int k = 1; k <= largo; k++) hueco(o, x, h - k, z, cadena());
                hueco(o, x, h - largo - 1, z, b(Registros.BALANZA.get()));
            }
        }
    }
}
