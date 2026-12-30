package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Octavo.butaca;
import static com.nueveabismos.circulo.Octavo.cadena;
import static com.nueveabismos.circulo.Octavo.comediante;
import static com.nueveabismos.circulo.Octavo.cuadro;
import static com.nueveabismos.circulo.Octavo.lona;
import static com.nueveabismos.circulo.Octavo.telon;
import static com.nueveabismos.circulo.Octavo.tramoya;
import static com.nueveabismos.circulo.Octavo.tronco;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Los adornos del final del octavo círculo: el foso, los tintes, la concha, la orquesta, el ambigú, el patio de butacas y el escenario. */
final class Foso {
    private Foso() {}

    static void apuntar() {
        Ganchos.accion("apuntador", Apuntador::new);
        Ganchos.accion("publico", Publico::new);
        Ganchos.adorno("remedos", Foso::remedos);
        Ganchos.adorno("tintes", Foso::tintes);
        Ganchos.adorno("concha", Foso::concha);
        Ganchos.adorno("orquesta", Foso::orquesta);
        Ganchos.adorno("ambigu", Foso::ambigu);
        Ganchos.adorno("patio", Foso::patio);
        Ganchos.adorno("escenario", Foso::escenario);
    }

    /** 0, atril; 1, contrabajo; 2, timbal; 3, serpentón en su silla. */
    static BlockState instrumento(Direction d, int tipo) { return Registros.INSTRUMENTO.get().de(d, tipo); }

    /** Si ahí se puede poner algo suelto, lo pone de pie en el suelo. */
    private static void suelto(Obra o, Sala s, int x, int z, BlockState v) { if (o.libre(s, s.x + x, s.z + z, 0)) o.bloque(s.x + x, s.y + 1, s.z + z, v); }

    /** Araña de brazos en corro, que cuelga de una cadena. */
    private static void arana(Obra o, int x, int y, int z, int r, int techo) {
        cadena(o, x, y + 1, techo, z);
        o.bloque(x, y, z, b(Blocks.GOLD_BLOCK));
        for (int a = -r; a <= r; a++) for (int k = -r; k <= r; k++) {
            double d = Math.hypot(a, k);
            if (d > r + 0.3 || a == 0 && k == 0) continue;
            if (d > r - 0.7) {
                hueco(o, x + a, y - 1, z + k, b(Blocks.GOLD_BLOCK));
                if ((a + k) % 2 == 0) hueco(o, x + a, y, z + k, b(Blocks.OCHRE_FROGLIGHT));
            } else if (a == 0 || k == 0) hueco(o, x + a, y, z + k, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
    }

    // --- El foso -------------------------------------------------------------------------------------------

    /** Ocho escaparates con un sitio en cada uno, tal como lo pintaría quien nunca ha estado; y un tabique de decorado que corta el paso. */
    private static void remedos(Obra o, Sala s) {
        int[] centros = {-14, -1, 8, 16};
        for (int i = 0; i < 8; i++) {
            int l = i % 2 == 0 ? 1 : -1, cz = s.z + centros[i / 2];
            Direction fuera = l > 0 ? Direction.WEST : Direction.EAST;
            for (int z = -4; z <= 4; z++) for (int a = 12; a <= s.ancho; a++) {
                int x = s.x + l * a, pz = cz + z;
                if (Math.abs(z) == 4) {
                    // los marcos, con su cortina recogida
                    if (a > 12) for (int y = 1; y <= 7; y++) hueco(o, x, s.y + y, pz, lona());
                    else for (int y = 1; y <= 8; y++) hueco(o, x, s.y + y, pz, b(y % 4 == 0 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_LOG));
                    continue;
                }
                if (a == 12) {
                    hueco(o, x, s.y + 8, pz, tronco(Direction.Axis.Z));
                    hueco(o, x, s.y + 7, pz, telon());
                    if (Math.abs(z) == 3) hueco(o, x, s.y + 6, pz, telon());
                }
                if (a == s.ancho) for (int y = 1; y <= 7; y++) hueco(o, x, s.y + y, pz, i == 7 ? b(Blocks.BLACK_CONCRETE) : cuadro(i % 6, z + 3, y - 1, 7, 7));
                if (a > 12) o.bloque(x, s.y, pz, suelo(i, x, pz));
            }
            // lo de dentro: dos o tres bultos y alguien que hace de alguien
            for (int k = 0; k < 5; k++) {
                int x = s.x + l * (14 + k % 2), z = cz - 3 + (k * 3) / 2;
                BlockState v = bulto(i, k, fuera, x, z);
                if (v != null && o.hay(x, s.y + 1, z).isAir()) o.bloque(x, s.y + 1, z, v);
            }
        }
        // el tabique: por aquí no se pasa sin romperlo
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) {
            boolean paso = Math.abs(x) <= 2 && y <= 4;
            if (!paso) o.bloque(s.x + x, s.y + y, s.z - 7, x % 6 == 0 || y == 5 || y == s.muro - 1 ? b(Blocks.STRIPPED_SPRUCE_LOG) : Math.abs(x) < 12 ? cuadro(Math.floorDiv(x + 12, 6) + (y > 5 ? 2 : 0), Math.floorMod(x, 6) - 1, y > 5 ? y - 6 : y - 1, 5, y > 5 ? 5 : 4) : b(Blocks.BLACK_CONCRETE));
        }
        // arcos de los cimientos
        for (int z = -20; z <= 20; z += 10) for (int x = -s.ancho; x <= s.ancho; x++) {
            int baja = Math.abs(x) > s.ancho - 2 ? 4 : Math.abs(x) > s.ancho - 5 ? 2 : 1;
            for (int y = 1; y <= baja; y++) hueco(o, s.x + x, s.y + s.muro - y, s.z + z, b(Blocks.BRICKS));
            if (x == 0) hueco(o, s.x, s.y + s.muro - 2, s.z + z, colgado());
        }
        for (int l = -1; l <= 1; l += 2) {
            suelto(o, s, l * 4, 17, tramoya(cualquiera(l, 3), 1));
            suelto(o, s, l * 10, -20, tramoya(cualquiera(l, 5), 3));
            suelto(o, s, l * 11, 20, tramoya(Direction.NORTH, 0));
        }
    }

    private static BlockState suelo(int i, int x, int z) {
        boolean q = azar(x, z, 890, 3) == 0;
        return b(switch (i) {
            case 0 -> q ? Blocks.PODZOL : Blocks.COARSE_DIRT;
            case 1 -> q ? Blocks.PURPLE_TERRACOTTA : Blocks.BLACK_CONCRETE;
            case 2 -> q ? Blocks.YELLOW_TERRACOTTA : Blocks.BROWN_TERRACOTTA;
            case 3 -> q ? Blocks.GOLD_BLOCK : Blocks.YELLOW_CONCRETE;
            case 4 -> q ? Blocks.CYAN_TERRACOTTA : Blocks.GREEN_TERRACOTTA;
            case 5 -> q ? Blocks.ORANGE_CONCRETE : Blocks.RED_TERRACOTTA;
            case 6 -> q ? Blocks.RED_TERRACOTTA : Blocks.RED_CONCRETE;
            default -> Blocks.BLACK_CONCRETE;
        });
    }

    private static BlockState bulto(int i, int k, Direction d, int x, int z) {
        if (k == 2) return i == 7 ? Registros.SILLA.get().de(d, 0) : comediante(d, i % 4);
        return switch (i) {
            case 0 -> k % 2 == 0 ? Registros.ATAUD.get().de(d, 0) : Registros.LAPIDA.get().de(d, k % 4);
            case 1 -> k % 2 == 0 ? Registros.TELON.get().defaultBlockState() : comediante(d, 1);
            case 2 -> k % 2 == 0 ? Registros.AJUAR.get().de(d, 0) : Registros.AJUAR.get().de(d, 1);
            case 3 -> Registros.MONEDAS.get().de(d, 1 + azar(x, z, 891, 3));
            case 4 -> k % 2 == 0 ? b(Registros.JUNCO.get()) : Registros.FURIOSO.get().de(d, 0);
            case 5 -> k % 2 == 0 ? Registros.CIRIO.get().de(d, 0) : Registros.ESTATUA.get().de(d, k % 4);
            case 6 -> k % 2 == 0 ? Registros.ARBOLADO.get().de(d, 0) : Registros.BATALLADOR.get().de(d, 2);
            // el último está vacío: solo una silla
            default -> null;
        };
    }

    // --- Los tintes ----------------------------------------------------------------------------------------

    /** Donde se tiñen los telones: una tina que hierve de orilla a orilla, con una tarima en medio, y encima las telas recién sacadas. */
    private static void tintes(Obra o, Sala s) {
        LongArrayList paso = new LongArrayList();
        int orilla = s.largo - 6;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            boolean tarima = x >= 2 && x <= 8 && Math.abs(z) <= 3;
            if (Math.abs(z) > orilla) {
                if (Math.abs(z) == orilla + 1) o.bloque(px, s.y, pz, tronco(Direction.Axis.X));
                continue;
            }
            for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(px, s.y - y, pz);
            if (tarima) {
                o.bloque(px, s.y, pz, b((x + z) % 3 == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS));
                o.bloque(px, s.y - 1, pz, b(Blocks.STRIPPED_DARK_OAK_WOOD));
                continue;
            }
            o.bloque(px, s.y - 1, pz, b(Registros.HIRVIENTE.get()));
            if (Math.abs(x) <= 2) paso.add(BlockPos.asLong(px, s.y - 1, pz));
        }
        o.cuajar("cuajo_" + s.id, paso);
        // telas colgadas por parejas, de colores, y las cañerías que dan a la tina
        int alto = s.muro - 2;
        for (int z = -14; z <= 14; z += 7) {
            Block tinte = z == 0 ? Blocks.PURPLE_WOOL : z % 2 == 0 ? Blocks.RED_WOOL : Blocks.BLACK_WOOL;
            for (int x = -s.ancho; x <= s.ancho; x++) {
                hueco(o, s.x + x, s.y + alto, s.z + z, tronco(Direction.Axis.X));
                if (Math.floorMod(x, 6) < 4) for (int y = 1; y <= 3 + azar(Math.floorDiv(x, 6), z, 893, 4); y++) hueco(o, s.x + x, s.y + alto - y, s.z + z, b(tinte));
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -12; z <= 12; z += 8) {
            int px = s.x + l * s.ancho;
            for (int y = 0; y <= 5; y++) o.bloque(px, s.y + y, s.z + z, b(y == 5 ? Blocks.SHROOMLIGHT : Blocks.CUT_COPPER));
            o.bloque(px - l, s.y + 3, s.z + z, b(Blocks.CUT_COPPER));
            hueco(o, px - l, s.y + 2, s.z + z, b(Blocks.CHAIN));
        }
        for (int k = -1; k <= 1; k += 2) for (int l = -1; l <= 1; l += 2) {
            suelto(o, s, l * 10, k * (s.largo - 2), b(Blocks.BARREL));
            suelto(o, s, l * 8, k * (s.largo - 2), Vestuario.percha(Direction.NORTH, k > 0 ? 0 : 1));
            suelto(o, s, l * 12, k * (s.largo - 3), tramoya(Direction.NORTH, 1));
        }
    }

    // --- La concha -----------------------------------------------------------------------------------------

    /** Una concha enorme sobre la salida, con un ojo que lee dentro; por el suelo, las hojas del papel; y en corro, lo que se puede tocar. */
    private static void concha(Obra o, Sala s) {
        // costillas: del pie de la salida hacia arriba, abiertas como un abanico
        for (int k = -7; k <= 7; k++) for (int r = 4; r <= 11; r++) {
            double g = Math.PI / 2 + k * 0.2;
            for (int hondo = 0; hondo < 2; hondo++) {
                int x = (int) Math.round(Math.cos(g) * r), y = 6 + (int) Math.round(Math.sin(g) * r * 0.75), z = s.largo - 1 - hondo - (r > 8 ? 2 : r > 6 ? 1 : 0);
                if (y < 1 || !s.dentro(s.x + x, s.z + z)) continue;
                o.bloque(s.x + x, s.y + y, s.z + z, b(k % 2 == 0 ? Blocks.SMOOTH_QUARTZ : r == 11 ? Blocks.GOLD_BLOCK : Blocks.PINK_TERRACOTTA));
            }
        }
        for (int x = -3; x <= 3; x++) for (int y = 7; y <= 10; y++) {
            double d = Math.hypot(x / 1.6, y - 8.5);
            if (d < 2) o.bloque(s.x + x, s.y + y, s.z + s.largo - 3, b(d < 0.8 ? Blocks.BLACK_CONCRETE : d < 1.4 ? Blocks.OCHRE_FROGLIGHT : Blocks.WHITE_CONCRETE));
        }
        // el papel: renglones escritos de un lado a otro del suelo
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            if (d > 9.5 || !s.dentro(s.x + x, s.z + z) || o.hay(s.x + x, s.y, s.z + z).is(Registros.LOSA.get())) continue;
            boolean letra = Math.floorMod(z, 3) == 0 && azar(x, z, 895, 5) > 0;
            o.bloque(s.x + x, s.y, s.z + z, b(d > 8.6 ? Blocks.STRIPPED_DARK_OAK_WOOD : letra ? Blocks.BLACK_TERRACOTTA : Blocks.BIRCH_PLANKS));
        }
        // dónde se alza el Farol: un círculo negro; y dónde está atada la soga
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x, z) < 2.4) o.bloque(s.x + Apuntador.FAROLERO[0] + x, s.y, s.z + Apuntador.FAROLERO[1] + z, b(Math.hypot(x, z) < 1.5 ? Blocks.BLACK_CONCRETE : Blocks.CYAN_TERRACOTTA));
        int sx = s.x + Apuntador.AMARRE[0], sz = s.z + Apuntador.AMARRE[1];
        o.bloque(sx, s.y + 1, sz + 1, tramoya(Direction.NORTH, 1));
        cadena(o, sx, s.y + 2, s.y + s.muro - 1, sz + 1);
        // el bombo, metido en su aro
        BlockPos t = BlockPos.of(o.puertas.get(Apuntador.TAMBOR).celdas.getLong(0));
        for (int a = -1; a <= 3; a++) for (int y = 1; y <= 4; y++) if (a < 0 || a > 2 || y > 3) hueco(o, t.getX() + a, s.y + y, t.getZ(), b(y == 4 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_DARK_OAK_LOG));
        // caras en lo alto, y atriles por los rincones
        arrimados(o, s, (p, d) -> {
            for (int y = 6; y < s.muro - 1; y += 3) if (azar(p.getX() + y, p.getZ(), 896, 4) == 0 && o.hay(p.getX() + d.getStepX(), s.y + y, p.getZ() + d.getStepZ()).canOcclude())
                hueco(o, p.getX(), s.y + y, p.getZ(), Registros.CARETA.get().de(d.getOpposite(), azar(p.getX(), y, 897, 4)));
        });
        for (int[] p : new int[][] {{14, 2}, {-14, 2}, {8, -12}, {-8, -12}, {13, 8}, {-13, 8}}) suelto(o, s, p[0], p[1], instrumento(Direction.NORTH, 0));
        for (int i = 0; i < 10; i++) {
            int x = s.x - 11 + azar(i, 1, 898, 23), z = s.z - 11 + azar(i, 2, 899, 20), y = s.y + 8 + azar(i, 3, 900, 4);
            cadena(o, x, y + 1, s.y + s.muro - 1, z);
            hueco(o, x, y, z, i % 2 == 0 ? b(Blocks.SHROOMLIGHT) : tramoya(cualquiera(x, z), 0));
        }
    }

    // --- La orquesta ---------------------------------------------------------------------------------------

    /** El foso de los músicos: sillas y atriles en arcos, y a los lados instrumentos tan grandes que no los tocaría nadie. */
    private static void orquesta(Obra o, Sala s) {
        for (int r = 14; r <= 20; r += 3) for (int g = -7; g <= 7; g++) {
            int x = (int) Math.round(Math.sin(g * 0.19) * r), z = 7 - (int) Math.round(Math.cos(g * 0.19) * r * 0.85);
            if (Math.abs(x) < 6) continue;
            suelto(o, s, x, z, g % 3 == 0 ? instrumento(Direction.SOUTH, 3) : g % 3 == 1 || g % 3 == -2 ? butaca(Direction.SOUTH, azar(x, z, 901, 3) == 0 ? 1 : 0) : instrumento(Direction.SOUTH, 0));
        }
        // entarimado en gradas alrededor del podio, y paños entre los pilares del fondo
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, (z - 8) * 1.15);
            o.bloque(s.x + x, s.y, s.z + z, b(d < 3 ? Blocks.RED_WOOL : Math.floorMod((int) d, 6) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Math.floorMod((int) d, 6) < 4 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS));
        }
        for (int k = -1; k <= 1; k += 2) for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) {
            int q = Math.floorMod(x, 10);
            if (Math.abs(x) > 3 || y > 7) hueco(o, s.x + x, s.y + y, s.z + k * s.largo, q == 0 ? b(y % 5 == 0 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_LOG) : y >= s.muro - 3 - Math.abs(q - 5) / 2 || q == 1 || q == 9 ? telon() : b(Blocks.AIR));
        }
        // un contrabajo del tamaño de una casa, apoyado en el rincón
        int bx = s.x + 20, bz = s.z + s.largo - 2;
        for (int a = -4; a <= 4; a++) for (int y = 1; y <= 11; y++) {
            double w = y < 6 ? 4.3 - Math.abs(y - 3) * 0.45 : y == 6 ? 2.6 : 3.4 - Math.abs(y - 8) * 0.5;
            if (Math.abs(a) > w) continue;
            boolean borde = Math.abs(a) > w - 1, efe = y >= 4 && y <= 7 && Math.abs(a) == 2;
            o.bloque(bx + a, s.y + y, bz, b(efe ? Blocks.BLACK_CONCRETE : borde ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.STRIPPED_ACACIA_WOOD));
            if (a == 0 && y > 2) hueco(o, bx, s.y + y, bz - 1, b(Blocks.CHAIN));
        }
        for (int y = 12; y < s.muro; y++) o.bloque(bx, s.y + y, bz, b(Blocks.STRIPPED_DARK_OAK_LOG));
        // el arco, tirado contra la pared
        for (int k = 0; k < 12; k++) hueco(o, s.x + 14 - k / 4, s.y + 1 + k, bz + 1, b(k == 0 || k == 11 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_BIRCH_LOG));
        // un arpa al otro lado: la columna, el cuello y las cuerdas
        int ax = s.x - 20;
        for (int k = 0; k <= 9; k++) {
            int alto = 13 - (int) Math.round(2.4 * Math.sin(k * 0.6)) - k / 3;
            o.bloque(ax + k, s.y + alto, bz, b(Blocks.GOLD_BLOCK));
            o.bloque(ax + k, s.y + 1 + Math.max(0, k - 5), bz, b(Blocks.STRIPPED_DARK_OAK_WOOD));
            if (k > 0 && k % 2 == 1) for (int y = 2 + Math.max(0, k - 5); y < alto; y++) hueco(o, ax + k, s.y + y, bz, b(Blocks.CHAIN));
        }
        for (int y = 1; y <= 13; y++) o.bloque(ax, s.y + y, bz, b(y % 6 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK));
        // tubos de órgano en las dos paredes
        arrimados(o, s, (p, d) -> {
            if (d.getAxis() != Direction.Axis.X) return;
            int z = p.getZ() - s.z, alto = 6 + (int) Math.round(4 * Math.abs(Math.sin(z * 0.24)));
            if (z > 7) return;
            for (int y = 1; y <= alto; y++) hueco(o, p.getX(), s.y + y, p.getZ(), Registros.TUBO.get().de(d.getOpposite(), y == alto ? 2 : y == 2 ? 1 : 0));
        });
        for (int l = -1; l <= 1; l += 2) {
            suelto(o, s, l * 12, 9, instrumento(Direction.SOUTH, 2));
            suelto(o, s, l * 15, 8, instrumento(Direction.SOUTH, 2));
            suelto(o, s, l * 10, 11, instrumento(Direction.SOUTH, 1));
            suelto(o, s, l * 8, 10, instrumento(Direction.SOUTH, 1));
            // el borde de las tablas de arriba, con sus candilejas: se está justo debajo
            for (int x = 4; x <= s.ancho; x++) for (int y = s.muro - 3; y < s.muro; y++) hueco(o, s.x + l * x, s.y + y, s.z - s.largo + 1, y == s.muro - 3 ? b(x % 4 == 0 ? Blocks.SHROOMLIGHT : Blocks.GOLD_BLOCK) : telon());
        }
        // el podio de quien dirige: un atril y nadie detrás
        hueco(o, s.x + 1, s.y + 1, s.z + 6, instrumento(Direction.NORTH, 0));
        for (int x = -10; x <= 10; x += 10) arana(o, s.x + x, s.y + s.muro - 4, s.z, 2, s.y + s.muro - 1);
    }

    // --- El ambigú -----------------------------------------------------------------------------------------

    /** Un salón para el descanso: mostrador, espejos, carteles de lo que ya se ha representado y unas butacas donde sentarse. */
    private static void ambigu(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -2; x <= 2; x++) if (!o.hay(s.x + x, s.y, s.z + z).is(Blocks.POLISHED_BLACKSTONE)) o.bloque(s.x + x, s.y, s.z + z, b(Math.abs(x) == 2 ? Blocks.ORANGE_TERRACOTTA : Blocks.RED_WOOL));
        // el mostrador, a la izquierda, con alguien que no sirve a nadie
        for (int z = -5; z <= 5; z++) {
            o.bloque(s.x + 10, s.y + 1, s.z + z, b(Math.abs(z) == 5 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
            if (z % 2 != 0) hueco(o, s.x + 10, s.y + 2, s.z + z, Registros.AJUAR.get().de(Direction.WEST, z % 3 == 0 ? 1 : 2));
            for (int y = 2; y <= 5; y++) hueco(o, s.x + s.ancho, s.y + y, s.z + z, y % 2 == 0 ? b(Blocks.DARK_OAK_PLANKS) : Math.abs(z) == 5 ? b(Blocks.SHROOMLIGHT) : Registros.AJUAR.get().de(Direction.WEST, 2 * azar(z, y, 905, 2)));
        }
        hueco(o, s.x + 12, s.y + 1, s.z, comediante(Direction.WEST, 2));
        // carteles: los siete de antes, y uno en blanco
        int n = 0;
        for (int l = -1; l <= 1; l += 2) for (int x = 5; x <= 11; x += 6) for (int k = -1; k <= 1; k += 2) {
            int cual = n++, pz = s.z + k * (s.largo + 1), px = s.x + l * x;
            for (int a = -2; a <= 2; a++) for (int y = 2; y <= 6; y++) {
                boolean marco = Math.abs(a) == 2 || y == 2 || y == 6;
                o.bloque(px + a, s.y + y, pz, marco ? b((a + y) % 2 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK) : cual == 7 ? b(Blocks.WHITE_CONCRETE) : cuadro(cual % 6, a + 1, y - 3, 3, 3));
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -5; z <= 5; z += 10) suelto(o, s, -12, z + l, butaca(Direction.EAST, z > 0 && l > 0 ? 1 : 0));
        suelto(o, s, 6, -6, Registros.PERCHA.get().de(Direction.NORTH, 2));
        suelto(o, s, -6, 6, comediante(Direction.WEST, 0));
        suelto(o, s, -7, 6, comediante(Direction.EAST, 1));
        arana(o, s.x, s.y + s.muro - 3, s.z, 2, s.y + s.muro);
    }

    // --- El patio de butacas -------------------------------------------------------------------------------

    /** Tres pisos de palcos llenos, filas de butacas a los lados de un pasillo, una araña enorme y la embocadura dorada al fondo. */
    private static void patio(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -2; x <= 2; x++) o.bloque(s.x + x, s.y, s.z + z, b(Math.abs(x) == 2 ? Blocks.ORANGE_TERRACOTTA : Blocks.RED_WOOL));
        // filas: las de Publico.FILAS quedan libres para quien se pone de pie
        for (int z = -20; z <= 4; z += 4) for (int l = -1; l <= 1; l += 2) for (int x = 5; x <= 16; x++) {
            boolean dePie = false;
            for (int f : Publico.FILAS) for (int q : Publico.SITIOS) dePie |= f == z && q == x;
            int q = azar(l * x, z, 910, 10);
            suelto(o, s, l * x, z, butaca(Direction.SOUTH, dePie ? 0 : q < 5 ? 1 : q < 7 ? 2 : q < 9 ? 0 : 3));
        }
        // palcos
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo - 7; z++) {
            int f = Math.min(s.ancho - Math.abs(x), z + s.largo), largo = s.ancho - Math.abs(x) <= z + s.largo ? z : x;
            if (f > 4) continue;
            for (int piso = 0; piso < 3; piso++) {
                int y = s.y + 7 + piso * 6;
                Direction d = largo == z ? x > 0 ? Direction.WEST : Direction.EAST : Direction.SOUTH;
                o.bloque(s.x + x, y, s.z + z, b(f == 4 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.DARK_OAK_PLANKS));
                boolean poste = Math.floorMod(largo, 6) == 0;
                if (f == 4) {
                    o.bloque(s.x + x, y + 1, s.z + z, b(poste ? Blocks.GOLD_BLOCK : Math.floorMod(largo, 3) == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.SMOOTH_QUARTZ));
                    if (poste) for (int k = 2; k < 6; k++) o.bloque(s.x + x, y + k, s.z + z, b(k == 5 ? Blocks.OCHRE_FROGLIGHT : Blocks.STRIPPED_DARK_OAK_LOG));
                    else hueco(o, s.x + x, y + 5, s.z + z, telon());
                } else if (poste) for (int k = 1; k < 6; k++) hueco(o, s.x + x, y + k, s.z + z, telon());
                else if (f == 3 && !poste && azar(s.x + x, s.z + z + piso * 9, 911, 5) < 3) o.bloque(s.x + x, y + 1, s.z + z, azar(x, z + piso, 912, 3) == 0 ? comediante(d, azar(x, z, 913, 4)) : butaca(d, 1 + azar(x, z + piso, 914, 2)));
            }
            // lo que sostiene el primer piso
            if (f == 4 && Math.floorMod(largo, 12) == 0 && o.libreDePaso(s.x + x, s.y, s.z + z, 1)) for (int y = 1; y < 7; y++) o.bloque(s.x + x, s.y + y, s.z + z, b(y == 1 || y == 6 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_DARK_OAK_LOG));
        }
        // las sogas que hay que soltar, con su saco
        for (int[][] acto : Publico.SOGAS) for (int[] p : acto) {
            int x = s.x + p[0] + (p[0] > 0 ? 2 : -2), z = s.z + p[1];
            o.bloque(x, s.y + 1, z, tramoya(p[0] > 0 ? Direction.WEST : Direction.EAST, 1));
            cadena(o, x, s.y + 2, s.y + 6, z);
        }
        // la embocadura
        int fz = s.z + s.largo;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) {
            int m = Math.abs(x);
            boolean vano = m <= 9 && y <= 15;
            if (vano) continue;
            boolean marco = m <= 11 && y <= 17;
            o.bloque(s.x + x, s.y + y, fz, marco ? b((x + y) % 4 == 0 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.GOLD_BLOCK) : m <= 14 && y <= 20 ? b(Blocks.STRIPPED_DARK_OAK_WOOD) : telon());
        }
        careta(o, s.x - 6, s.y + 20, fz - 1, true);
        careta(o, s.x + 6, s.y + 20, fz - 1, false);
        for (int l = -1; l <= 1; l += 2) for (int x = 10; x <= 19; x += 3) suelto(o, s, l * x, s.largo - 2, tramoya(Direction.SOUTH, 2));
        arana(o, s.x, s.y + 17, s.z - 6, 6, s.y + s.muro);
        arana(o, s.x, s.y + 16, s.z - 6, 3, s.y + 17);
    }

    /** Una cara de nueve por nueve, en la pared. */
    private static void careta(Obra o, int cx, int cy, int z, boolean rie) {
        for (int a = -4; a <= 4; a++) for (int k = -5; k <= 4; k++) {
            if (a * a / 18.0 + k * k / 27.0 > 1) continue;
            int boca = rie ? -3 + (Math.abs(a) == 2 ? 1 : 0) : -2 - (Math.abs(a) == 2 ? 1 : 0);
            boolean ojo = k == 1 && Math.abs(a) >= 1 && Math.abs(a) <= 2;
            o.bloque(cx + a, cy + k, z, b(ojo || Math.abs(a) <= 2 && k == boca ? Blocks.BLACK_CONCRETE : Blocks.SMOOTH_QUARTZ));
        }
    }

    // --- El escenario --------------------------------------------------------------------------------------

    /** Tablas de lado a lado, sin nada en medio. A los lados, bastidores con todo lo de antes; al fondo, un telón del que solo se ve lo de abajo; y arriba, oscuridad. */
    private static void escenario(Obra o, Sala s) {
        // corros de trampillas y las rayas de tiza de quien ensayó
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            Block v = Math.abs(d - 16) < 0.6 ? Blocks.STRIPPED_BIRCH_WOOD : Math.abs(d - 7) < 0.6 ? Blocks.DARK_OAK_WOOD : d < 6.4 && (x == 0 || z == 0) ? Blocks.STRIPPED_DARK_OAK_WOOD : null;
            if (v != null) o.bloque(s.x + x, s.y, s.z + z, b(v));
        }
        // bastidores a los lados, uno por cada círculo, del más cercano al más hondo
        for (int i = 0; i < 6; i++) for (int l = -1; l <= 1; l += 2) {
            int z = s.z - 18 + i * 7, desde = 23 - (i % 2);
            for (int a = desde; a <= s.ancho; a++) for (int y = 1; y <= 13; y++) {
                boolean canto = a == desde || y == 13;
                hueco(o, s.x + l * a, s.y + y, z, canto ? b(Blocks.STRIPPED_SPRUCE_LOG) : cuadro(i, a - desde - 1, y - 1, 6, 12));
                hueco(o, s.x + l * a, s.y + y, z + 1, canto ? b(Blocks.STRIPPED_SPRUCE_LOG) : lona());
            }
            hueco(o, s.x + l * (desde + 2), s.y + 1, z - 2, comediante(l > 0 ? Direction.WEST : Direction.EAST, (i + (l > 0 ? 0 : 2)) % 4));
            hueco(o, s.x + l * (s.ancho - 1), s.y + 1, z - 3, tramoya(l > 0 ? Direction.WEST : Direction.EAST, i % 2));
        }
        // el fondo: pliegues, y debajo asoma una franja con todos los sitios seguidos
        int fz = s.z + s.largo;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) {
            int borde = 9 + (int) Math.round(2.2 * Math.abs(Math.sin(x * 0.35)));
            boolean franja = y < borde;
            hueco(o, s.x + x, s.y + y, fz, franja ? cuadro(Math.floorMod(Math.floorDiv(x + s.ancho, 10), 6), Math.floorMod(x + s.ancho, 10), y - 1, 10, 10) : telon());
            if (!franja && Math.floorMod(x, 4) < 2) hueco(o, s.x + x, s.y + y, fz - 1, telon());
            if (y == borde) hueco(o, s.x + x, s.y + y, fz - 1, b(Blocks.GOLD_BLOCK));
        }
        // la embocadura vista desde dentro: todo es lona y puntales
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) if (Math.abs(x) > 9 || y > 14)
            hueco(o, s.x + x, s.y + y, s.z - s.largo, x % 5 == 0 || y % 6 == 0 ? b(Blocks.STRIPPED_SPRUCE_LOG) : lona());
        for (int x = -18; x <= 18; x += 3) if (Math.abs(x) > 9) hueco(o, s.x + x, s.y + 1, s.z - s.largo + 1, tramoya(Direction.SOUTH, 2));
        // focos altos, en dos varas, que dan al centro
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 4; z <= s.largo - 4; z += 5) {
            hueco(o, s.x + l * 19, s.y + 15, s.z + z, b(Blocks.SHROOMLIGHT));
            cadena(o, s.x + l * 19, s.y + 16, s.y + s.muro - 2, s.z + z);
        }
    }
}
