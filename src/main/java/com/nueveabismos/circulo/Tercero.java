package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Estampa;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Lo que el tercer círculo tiene en Java: sus decorados y sus mecánicas. */
final class Tercero {
    /** Hasta dónde llega el terreno de alrededor de una sala al raso. */
    private static final int VALLE = 26;

    private Tercero() {}

    static void apuntar() {
        Ganchos.accion("cienaga", Cienaga::new);
        Ganchos.accion("cuchilla", Cuchilla::new);
        Ganchos.accion("arquero", Arquero::new);
        Ganchos.adorno("valle", Tercero::valle);
        Ganchos.adorno("charcos", Tercero::charcos);
        Ganchos.adorno("vado", Tercero::vado);
        Ganchos.adorno("perchas", Tercero::perchas);
        Ganchos.adorno("colgaderos", Tercero::colgaderos);
        Ganchos.adorno("arbol", Tercero::arbol);
        Ganchos.adorno("chorretones", Tercero::chorretones);
        Ganchos.adorno("lamparones", Tercero::lamparones);
        Ganchos.adorno("toldos", Tercero::toldos);
        Ganchos.adorno("mesa", Tercero::mesa);
        Ganchos.adorno("panera", Tercero::panera);
        Ganchos.adorno("mantel", Tercero::mantel);
        Ganchos.adorno("vajilla", Tercero::vajilla);
        Ganchos.adorno("gigantes", Tercero::gigantes);
        Ganchos.adorno("plato", Tercero::plato);
        Ganchos.adorno("dientes", Tercero::dientes);
    }

    /** «java arquero sala x z variante»: cambia de postura a quien está allí de pie, mirando a quien llega. */
    private static final class Arquero implements Ganchos.Accion {
        @Override
        public void empezar(Circulo c, List<String> d) {
            arquero(c, c.en(d.get(0), Integer.parseInt(d.get(1)), 0, Integer.parseInt(d.get(2))), Integer.parseInt(d.get(3)));
        }

        @Override public boolean tick(Circulo c, List<ServerPlayer> todos) { return true; }
        @Override public boolean alInstante() { return true; }
    }

    /** 0: tensa el arco; 1: ya no lo tiene; 2: de rodillas; 3: ceniza. */
    static void arquero(Circulo c, Vec3 donde, int variante) {
        BlockPos p = BlockPos.containing(donde).subtract(c.origen());
        c.bloque(p.getX(), p.getY(), p.getZ(), Registros.ARQUERO.get().de(Direction.NORTH, variante));
    }

    private static BlockState estampa(net.neoforged.neoforge.registries.DeferredBlock<Estampa> e, Direction d, int tipo) { return e.get().de(d, tipo); }
    private static boolean dentro(Obra o, int x, int y, int z) {
        for (Sala t : o.salas.values()) if (y > t.y - 1 && y < t.y + Math.max(4, t.muro) && t.borde(x, z) <= 1.6) return true;
        return paso(o, x, y, z);
    }
    /** Por ahí se anda de una sala a otra. */
    private static boolean paso(Obra o, int x, int y, int z) {
        for (Union u : o.uniones) if (u.tipo != Union.Tipo.CAIDA && y < Math.max(u.a.y, u.b.y) + u.alto + 2 && u.cerca(x, z)[0] <= u.mitad() + 1.6) return true;
        return false;
    }
    /** Solo si no se mete donde se juega. */
    static void lejos(Obra o, int x, int y, int z, BlockState s) { if (!dentro(o, x, y, z)) o.bloque(x, y, z, s); }

    // --- El valle -----------------------------------------------------------------------------------

    /** Laderas de barro que suben alrededor de salas y caminos, con vetas rosadas y costillas que cruzan por encima. */
    private static void valle(Obra o, Sala s) {
        for (int x = s.x - s.ancho - VALLE; x <= s.x + s.ancho + VALLE; x++) for (int z = s.z - s.largo - VALLE; z <= s.z + s.largo + VALLE; z++) {
            double d = 99;
            int base = s.y;
            boolean abismo = false, lengua = false;
            for (Sala t : o.salas.values()) {
                double f = t.borde(x, z);
                if (f >= d) continue;
                d = f;
                base = t.y;
                abismo = t.muro == 0 || t.tema.id().equals("loza");
                lengua = t.tema.id().equals("lengua");
            }
            boolean sima = false, cantil = false;
            for (Union u : o.uniones) {
                double f = u.cerca(x, z)[0] - u.mitad();
                if (u.tipo != Union.Tipo.PASILLO && u.tipo != Union.Tipo.SENDERO || u.tema.id().equals("acero")) {
                    sima |= f < 11;
                    cantil |= f < 13;
                    continue;
                }
                if (f >= d) continue;
                d = f;
                base = (int) u.suelo(u.cerca(x, z)[1]);
                abismo = false;
            }
            if (abismo || sima || d < 1.7 || d > VALLE) continue;
            // un bancal junto al camino y luego laderas cada vez más altas, con lomos
            double lomo = Math.sin(x * 0.17 + z * 0.06) * 2.2 + Math.sin(z * 0.13 - x * 0.05) * 2.6;
            int alto = base + 2 + (int) Math.round(Math.min(d, 5) * 0.8 + Math.max(0, d - 5) * 0.85 + lomo * Math.min(1, d / 9));
            // hacia el fondo del valle la lengua queda llana, para que se vea lo que hay al final
            if (lengua && z > s.z && s.tema.id().equals("lengua")) alto = Math.min(alto, base - 1 + (int) (Math.max(0, Math.abs(x - s.x) - 22) * 0.9));
            int hondo = cantil ? base - 24 + azar(x, z, 119, 5) : d < 5 ? base - 2 : alto - 3;
            for (int y = Math.min(hondo, alto); y <= alto; y++) lejos(o, x, y, z, ladera(x, y, z, lomo, lengua));
        }
        costillas(o, s);
    }

    private static BlockState ladera(int x, int y, int z, double lomo, boolean lengua) {
        int t = Tema.azar(x, y, z, 120, 12);
        if (lengua || lomo > 3.2) return b(t < 7 ? Registros.LENGUA.get() : t < 9 ? Registros.CARNE.get() : Blocks.PINK_TERRACOTTA);
        return b(t < 5 ? Blocks.PACKED_MUD : t < 7 ? Registros.LODO.get() : t < 9 ? Blocks.BROWN_TERRACOTTA : t < 11 ? Blocks.COARSE_DIRT : Blocks.MUD);
    }

    /** Arcos de hueso de ladera a ladera, altos, que acompañan el camino. */
    private static void costillas(Obra o, Sala s) {
        for (int k = -1; k <= 1; k++) {
            int cz = s.z + k * (s.largo - 3), r = s.ancho + 9;
            for (int i = 0; i <= 90; i++) {
                double a = Math.PI * i / 90;
                // el de la derecha está partido a media altura
                if (k == 0 && i > 40 && i < 56 || azar(s.x + k, s.z, 121, 3) == 0 && i > 62) continue;
                double x = s.x + Math.cos(a) * r, y = s.y + 1 + Math.sin(a) * (r * 0.62), z = cz + Math.sin(a) * 3;
                int g = i < 12 || i > 78 ? 2 : 1;
                for (int p = 0; p <= g; p++) for (int q = 0; q <= g; q++)
                    if (y > s.y + 9 || s.borde((int) x, (int) z) > 2) lejos(o, Mth.floor(x) + p, Mth.floor(y) + q, Mth.floor(z), b(Blocks.BONE_BLOCK));
            }
        }
    }

    /** Manchas de lodo, que frenan, y donde no molesta alguna cosa a medio hundir. */
    private static void charcos(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            if (s.borde(x, z) > 0 || Lienzo.alto(o.hay(x, s.y, z)) != 1 || !o.hay(x, s.y + 1, z).isAir()) continue;
            double m = Math.sin(x * 0.42 + s.z) + Math.sin(z * 0.37 - x * 0.12 + s.x) + Math.sin((x + z) * 0.21);
            if (m > 1.25) o.bloque(x, s.y, z, b(Registros.LODO.get()));
            else if (m > 1.05 && azar(x, z, 122, 3) == 0) o.bloque(x, s.y, z, b(Blocks.HONEYCOMB_BLOCK));
            else if (azar(x, z, 123, 90) == 0 && o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, azar(x, z, 124, 2) == 0 ? b(Blocks.SKELETON_SKULL) : b(Blocks.DEAD_BUSH));
        }
    }

    /** El barro hondo, de orilla a orilla, con islas de hueso y tablas entre las que hay que ir saltando. */
    private static void vado(Obra o, Sala s) {
        int[][] islas = {{-2, -9}, {7, -5}, {-10, -5}, {-3, 0}, {13, 1}, {4, 4}, {-12, 4}, {-5, 9}, {10, 10}};
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -15; z <= 15; z++) {
            int px = s.x + x, pz = s.z + z;
            if (s.borde(px, pz) > 0) continue;
            double cerca = 99;
            int cual = 0;
            for (int i = 0; i < islas.length; i++) {
                double d = Math.hypot(x - islas[i][0], z - islas[i][1]) - azar(i, 0, 125, 2) * 0.5;
                if (d < cerca) { cerca = d; cual = i; }
            }
            if (cerca <= 2.1) {
                o.bloque(px, s.y, pz, cual % 3 == 0 ? b(Blocks.BONE_BLOCK) : cual % 3 == 1 ? b(Blocks.STRIPPED_DARK_OAK_WOOD) : b(azar(px, pz, 126, 3) == 0 ? Blocks.BONE_BLOCK : Blocks.PACKED_MUD));
                continue;
            }
            o.bloque(px, s.y, pz, b(Registros.CIENAGA.get()));
            for (int k = 1; k <= 3; k++) o.bloque(px, s.y - k, pz, b(Blocks.PACKED_MUD));
            // manos y costillas que asoman
            if (cerca > 3 && azar(px, pz, 127, 34) == 0) {
                int alto = 1 + azar(px, pz, 128, 3);
                for (int k = 0; k <= alto; k++) o.bloque(px, s.y + k, pz, b(k == 0 ? Blocks.BONE_BLOCK : Blocks.DIORITE_WALL));
            }
        }
        // un farol en cada isla del centro, para que se lea el camino
        for (int i : new int[] {0, 3, 5, 7}) {
            int x = s.x + islas[i][0] + 1, z = s.z + islas[i][1] + 1;
            for (int k = 1; k <= 2; k++) o.bloque(x, s.y + k, z, b(Blocks.DARK_OAK_FENCE));
            o.bloque(x, s.y + 3, z, b(Blocks.OCHRE_FROGLIGHT));
        }
    }

    // --- Lo que cuelga --------------------------------------------------------------------------------

    /** Una vianda de su cadena, con la punta por encima de las cabezas. */
    private static void colgar(Obra o, int x, int techo, int z, int largo, int tipo) {
        for (int y = techo; y > techo - largo; y--) hueco(o, x, y, z, b(Blocks.CHAIN));
        hueco(o, x, techo - largo, z, estampa(Registros.VIANDA, Direction.from2DDataValue(azar(x, z, 129, 4)), tipo));
    }

    /** Arrimados a los muros, un brazo de madera y algo colgando. */
    private static void perchas(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            int alto = Math.min(6, s.muro - 1);
            if (Math.floorMod(a, 5) != 0 || !o.libreDePaso(p.getX(), s.y, p.getZ(), 1) || !o.hay(p.getX(), s.y + alto, p.getZ()).isAir()) return;
            o.bloque(p.getX(), s.y + alto, p.getZ(), b(Blocks.DARK_OAK_FENCE));
            colgar(o, p.getX(), s.y + alto - 1, p.getZ(), 1, azar(a, p.getZ(), 130, 4));
        });
    }

    /** Filas de vigas con ganchos: se camina entre la carne. */
    private static void colgaderos(Obra o, Sala s) {
        for (int z = -s.largo + 3; z <= s.largo - 3; z += 3) for (int x = -s.ancho; x <= s.ancho; x++) {
            int px = s.x + x, pz = s.z + z, techo = s.y + s.muro - 3;
            o.bloque(px, techo + 1, pz, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            if (Math.abs(x) < 2 || Math.floorMod(x + z, 3) != 0) continue;
            int t = azar(px, pz, 131, 9);
            if (t < 7) colgar(o, px, techo, pz, 2 + t % 3, t % 4);
        }
        for (int z = -s.largo + 6; z <= s.largo - 4; z += 9) {
            hueco(o, s.x, s.y + s.muro - 3, s.z + z, b(Blocks.CHAIN));
            hueco(o, s.x, s.y + s.muro - 4, s.z + z, colgado());
        }
        // sangraderas en el suelo
        for (int z = -s.largo; z <= s.largo; z++) for (int l = -1; l <= 1; l += 2) if (azar(z, l, 132, 5) > 0) o.bloque(s.x + l * 6, s.y, s.z + z, b(Blocks.RED_TERRACOTTA));
    }

    // --- El árbol -------------------------------------------------------------------------------------

    /** Enorme, hueco y partido por el rayo, con las brasas todavía dentro. */
    private static void arbol(Obra o, Sala s) {
        int cx = s.x, cz = s.z + 3;
        for (int y = -1; y <= 24; y++) {
            double r = 4.6 - y * 0.1 + Math.max(0, 3 - y) * 0.9;
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
                double g = Math.atan2(z, x), d = Math.hypot(x, z) + Math.sin(g * 5 + y * 0.15) * 0.7;
                if (d > r) continue;
                // la grieta del rayo mira a quien llega
                boolean grieta = z < 0 && Math.abs(x + Math.sin(y * 0.6)) < 1.1 && y > 0;
                BlockState k = d < r - 1.6 || grieta && d < r - 0.8 ? b(Tema.azar(x, y, z, 133, 3) == 0 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK) : grieta ? null
                        : b(Tema.azar(x, y, z, 134, 5) == 0 ? Blocks.BLACKSTONE : Blocks.POLISHED_BASALT);
                if (k != null && (y < 20 || Tema.azar(x, 0, z, 135, 6) + 19 > y)) o.bloque(cx + x, s.y + y, cz + z, k);
            }
        }
        for (int i = 0; i < 9; i++) {
            double giro = i * 0.698 + 0.3, x = cx, y = s.y + 11 + i % 4 * 3, z = cz, sube = 0.25 + azar(i, 1, 136, 4) * 0.12;
            int largo = 13 + azar(i, 2, 137, 8);
            for (int k = 0; k < largo; k++) {
                x += Math.cos(giro);
                z += Math.sin(giro);
                y += sube;
                giro += (azar(i, k, 138, 5) - 2) * 0.13;
                int bx = Mth.floor(x), by = Mth.floor(y), bz = Mth.floor(z), g = k < 6 ? 1 : 0;
                for (int a = 0; a <= g; a++) for (int c = 0; c <= g; c++) o.bloque(bx + a, by + c, bz, b(k > largo - 3 ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BASALT));
                // cuelgan sogas de las ramas: alguien quiso aprovecharlas
                if (k == largo / 2) for (int q = 1; q <= 4 + i % 3; q++) hueco(o, bx, by - q, bz, q == 4 + i % 3 ? estampa(Registros.VIANDA, Direction.NORTH, 3) : b(Blocks.CHAIN));
            }
        }
        // raíces que rompen el suelo, a ras
        for (int i = 0; i < 9; i++) {
            double giro = i * 0.7, x = cx, z = cz;
            for (int k = 0; k < 17; k++) {
                x += Math.cos(giro);
                z += Math.sin(giro);
                giro += (azar(i, k, 139, 3) - 1) * 0.2;
                int bx = Mth.floor(x), bz = Mth.floor(z);
                if (s.borde(bx, bz) <= -1 && Lienzo.alto(o.hay(bx, s.y, bz)) == 1) o.bloque(bx, s.y, bz, b(k % 4 == 3 ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BASALT));
            }
        }
        // sauces no: ceniza amontonada contra los muros
        arrimados(o, s, (p, d) -> { if (azar(p.getX(), p.getZ(), 140, 3) == 0 && o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) hueco(o, p.getX(), s.y + 1, p.getZ(), b(Blocks.GRAY_CARPET)); });
    }

    // --- La sebería -----------------------------------------------------------------------------------

    private static void chorretones(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ(), a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            int largo = 2 + azar(a, d.get2DDataValue(), 141, s.muro - 2);
            if (azar(a, d.get2DDataValue(), 142, 3) == 0) for (int k = 0; k < largo; k++) if (!o.hay(x, s.y + s.muro - 1 - k, z).isAir()) o.bloque(x, s.y + s.muro - 1 - k, z, b(Registros.SEBO.get()));
        });
        // canales del suelo, que van de las calderas al fogón
        for (int l = -9; l <= 9; l += 18) for (int z = -2; z <= 14; z++) if (Lienzo.alto(o.hay(s.x + l, s.y, s.z + z)) == 1) o.bloque(s.x + l, s.y, s.z + z, b(Registros.SEBO.get()));
        for (int x = -9; x <= 9; x++) o.bloque(s.x + x, s.y, s.z + 14, b(Registros.SEBO.get()));
    }

    /** Ruedas de velas a medio hacer, colgadas por el pabilo. */
    private static void lamparones(Obra o, Sala s) {
        for (int z = -s.largo + 6; z <= s.largo - 5; z += 8) for (int x = -9; x <= 9; x += 9) {
            int px = s.x + x, pz = s.z + z, y = s.y + s.muro - 4;
            for (int k = y + 1; k < s.y + s.muro; k++) hueco(o, px, k, pz, b(Blocks.CHAIN));
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) {
                hueco(o, px + a, y, pz + c, b(Blocks.DARK_OAK_SLAB));
                if (a != 0 && c != 0) hueco(o, px + a, y - 1, pz + c, b(Blocks.END_ROD).setValue(BlockStateProperties.FACING, Direction.DOWN));
            }
        }
    }

    // --- La mesa --------------------------------------------------------------------------------------

    /** Paños que se comban de lado a lado bajo el techo, cosidos de pellejo. */
    private static void toldos(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -s.ancho; x <= s.ancho; x++) {
            int px = s.x + x, pz = s.z + z, fila = Math.floorMod(z, 14);
            double panza = Math.sin(Math.PI * fila / 14) * 2.5 * Math.cos(Math.PI * x / (s.ancho * 2.2));
            hueco(o, px, s.y + s.muro - 1 - (int) panza, pz, b(fila == 0 ? Blocks.STRIPPED_MANGROVE_LOG : (Math.floorMod(x, 6) < 3 ? Blocks.RED_WOOL : Blocks.PINK_TERRACOTTA)));
        }
    }

    /** De punta a punta de la sala: mantel, platos, velas y gente que no se levanta. */
    private static void mesa(Obra o, Sala s) {
        for (int z = -s.largo + 9; z <= s.largo; z++) {
            int pz = s.z + z;
            for (int x = -1; x <= 1; x++) {
                if (!o.libreDePaso(s.x + x, s.y, pz, 0)) continue;
                o.bloque(s.x + x, s.y + 1, pz, b(x == 0 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL));
                if (azar(x, z, 143, 5) > 1) o.bloque(s.x + x, s.y + 2, pz, estampa(Registros.BANQUETE, x < 0 ? Direction.EAST : Direction.WEST, x == 0 ? 1 + azar(x, z, 144, 2) : azar(x, z, 145, 2) * 3));
            }
            if (Math.floorMod(z, 3) == 0) for (int l = -1; l <= 1; l += 2) {
                int x = s.x + l * 2, tipo = azar(z, l, 146, 7);
                if (o.libreDePaso(x, s.y, pz, 1)) o.bloque(x, s.y + 1, pz, estampa(Registros.COMENSAL, l < 0 ? Direction.EAST : Direction.WEST, tipo > 3 ? 3 - tipo % 2 * 3 : tipo));
            }
        }
        for (int z = -s.largo + 10; z < s.largo - 2; z += 9) {
            for (int k = 1; k <= 3; k++) hueco(o, s.x, s.y + s.muro - 3 - k, s.z + z, b(Blocks.CHAIN));
            hueco(o, s.x, s.y + s.muro - 7, s.z + z, colgado());
        }
    }

    /** La fuente que da pan: lo único limpio de todo el círculo. */
    private static void panera(Obra o, Sala s) {
        int z0 = s.z + 2;
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            double d = Math.hypot(x, z);
            if (d > 3.4) continue;
            if (d > 2.3) o.bloque(s.x + x, s.y + 1, z0 + z, b(Blocks.SMOOTH_SANDSTONE));
            else o.bloque(s.x + x, s.y + 1, z0 + z, b(Tema.azar(x, 0, z, 147, 3) == 0 ? Blocks.HAY_BLOCK : Blocks.HONEYCOMB_BLOCK));
        }
        for (int y = 2; y <= 4; y++) o.bloque(s.x, s.y + y, z0, b(y == 4 ? Blocks.CHISELED_SANDSTONE : Blocks.SANDSTONE_WALL));
        for (Direction d : Direction.Plane.HORIZONTAL) o.bloque(s.x + d.getStepX(), s.y + 4, z0 + d.getStepZ(), b(Blocks.HAY_BLOCK));
        o.bloque(s.x, s.y + 5, z0, b(Blocks.HAY_BLOCK));
        for (int y = 6; y < s.muro; y++) hueco(o, s.x, s.y + y, z0, b(Blocks.CHAIN));
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l * 3, s.y + 2, z0, vela(4));
        // baldas con hogazas
        arrimados(o, s, (p, d) -> {
            for (int y = 2; y <= 5; y += 3) if (azar(p.getX() + y, p.getZ(), 148, 3) > 0 && y > 2 | o.libreDePaso(p.getX(), s.y, p.getZ(), 1) && o.hay(p.getX(), s.y + y, p.getZ()).isAir() && o.libreDePaso(p.getX(), s.y, p.getZ(), 0)) {
                hueco(o, p.getX(), s.y + y, p.getZ(), b(Blocks.OAK_SLAB));
                if (azar(p.getX(), p.getZ() + y, 149, 2) == 0) hueco(o, p.getX(), s.y + y + 1, p.getZ(), b(Blocks.HAY_BLOCK));
            }
        });
    }

    // --- El mantel ------------------------------------------------------------------------------------

    /** Cuadros bordados, manchas del tamaño de un charco, y la caída de tela por los bordes. */
    private static void mantel(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (o.hay(px, s.y, pz).is(Registros.LOSA.get())) continue;
            double mancha = Math.sin(x * 0.31 + 2) + Math.sin(z * 0.23) + Math.sin((x - z) * 0.14);
            boolean cenefa = Math.abs(x) == s.ancho - 2 || Math.abs(z) == s.largo - 2, hilo = Math.floorMod(x, 10) == 5 || Math.floorMod(z, 10) == 5;
            if (mancha > 2) o.bloque(px, s.y, pz, b(azar(px, pz, 150, 4) == 0 ? Blocks.RED_WOOL : Blocks.RED_CONCRETE_POWDER));
            else if (cenefa) o.bloque(px, s.y, pz, b(Blocks.RED_WOOL));
            else if (hilo) o.bloque(px, s.y, pz, b(Blocks.PINK_WOOL));
            boolean borde = Math.abs(x) == s.ancho || Math.abs(z) == s.largo;
            if (borde) for (int k = 1; k <= 7 + (int) (2 * Math.sin((x + z) * 0.5)); k++) o.bloque(px, s.y - k, pz, b(k > 6 ? Blocks.PINK_WOOL : Blocks.WHITE_WOOL));
        }
        // el tablero y las patas, que se pierden abajo
        for (int l = -1; l <= 1; l += 2) for (int e = -1; e <= 1; e += 2) for (int y = 3; y <= 44; y++) for (int a = 0; a <= 3; a++) for (int c = 0; c <= 3; c++)
            o.bloque(s.x + l * (s.ancho - 4) + a, s.y - y, s.z + e * (s.largo - 5) + c, b(Blocks.DARK_OAK_PLANKS));
    }

    private static void disco(Obra o, int x, int y, int z, double r, BlockState borde, BlockState fondo) {
        for (int a = -(int) r - 1; a <= r + 1; a++) for (int c = -(int) r - 1; c <= r + 1; c++) {
            double d = Math.hypot(a, c);
            if (d <= r) o.bloque(x + a, y, z + c, d > r - 1.2 ? borde : fondo);
        }
    }

    private static void bulto(Obra o, int x, int y, int z, double rx, double ry, double rz, BlockState... s) {
        for (int a = -(int) rx; a <= rx; a++) for (int k = 0; k <= ry; k++) for (int c = -(int) rz; c <= rz; c++)
            if (a * a / (rx * rx) + k * k / (ry * ry) + c * c / (rz * rz) <= 1) o.bloque(x + a, y + k, z + c, s[Tema.azar(x + a, y + k, z + c, 151, s.length)]);
    }

    /** Todo lo que hay en una mesa, a la escala de quien se sienta a ella. */
    private static void vajilla(Obra o, Sala s) {
        int y = s.y + 1;
        BlockState loza = b(Blocks.SMOOTH_QUARTZ), azul = b(Blocks.LIGHT_BLUE_TERRACOTTA), hierro = b(Blocks.IRON_BLOCK), carne = b(Registros.CARNE.get());
        // asado con su hueso
        disco(o, s.x - 11, y, s.z - 18, 6.4, azul, loza);
        bulto(o, s.x - 11, y + 1, s.z - 18, 4.5, 4, 3.5, b(Blocks.BROWN_TERRACOTTA), b(Blocks.TERRACOTTA), b(Blocks.BROWN_TERRACOTTA), carne);
        for (int k = 0; k < 5; k++) o.bloque(s.x - 11 + 4 + k, y + 3, s.z - 18, b(Blocks.BONE_BLOCK).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        // un ojo que aún mira hacia donde se entra
        disco(o, s.x + 10, y, s.z - 5, 6.4, azul, loza);
        for (int a = -3; a <= 3; a++) for (int k = 0; k <= 6; k++) for (int c = -3; c <= 3; c++) {
            double d = Math.sqrt(a * a + (k - 3) * (k - 3) + c * c);
            if (d > 3.4) continue;
            double iris = Math.hypot(a, k - 3);
            o.bloque(s.x + 10 + a, y + 1 + k, s.z - 5 + c, b(c < -1 && iris < 1.1 ? Blocks.BLACK_CONCRETE : c < -1 && iris < 2.2 ? Blocks.YELLOW_TERRACOTTA : Tema.azar(a, k, c, 152, 9) == 0 ? Blocks.RED_TERRACOTTA : Blocks.WHITE_CONCRETE));
        }
        // la raspa de un pescado
        disco(o, s.x + 9, y, s.z + 15, 6.4, azul, loza);
        for (int k = -5; k <= 5; k++) {
            o.bloque(s.x + 9, y + 1, s.z + 15 + k, b(Blocks.BONE_BLOCK).setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
            if (k % 2 == 0 && Math.abs(k) < 5) for (int l = -1; l <= 1; l += 2) for (int a = 1; a <= 3 - Math.abs(k) / 3; a++) o.bloque(s.x + 9 + l * a, y + 1 + a / 2, s.z + 15 + k, b(Blocks.DIORITE_WALL));
        }
        // hogazas
        bulto(o, s.x - 12, y, s.z + 6, 4.4, 3.4, 3.2, b(Blocks.HAY_BLOCK), b(Blocks.ORANGE_TERRACOTTA), b(Blocks.ORANGE_TERRACOTTA));
        bulto(o, s.x - 8, y, s.z + 12, 3.2, 2.6, 2.6, b(Blocks.ORANGE_TERRACOTTA), b(Blocks.HAY_BLOCK));
        copa(o, s.x + 12, y, s.z - 22, false);
        copa(o, s.x - 14, y, s.z + 21, true);
        for (int[] p : new int[][] {{-13, -4}, {14, 5}, {15, -14}, {-4, 24}}) velon(o, s.x + p[0], y, s.z + p[1], 5 + azar(p[0], p[1], 153, 5));
        // cubiertos que cortan el camino recto: hay que rodearlos o subirse
        for (int x = -7; x <= 3; x++) o.bloque(s.x + x, y, s.z - 10, hierro);
        for (int d = 0; d < 4; d++) for (int x = 4; x <= 7; x++) o.bloque(s.x + x, y, s.z - 11 + d, x == 4 || d != 1 ? hierro : b(Blocks.AIR));
        for (int x = -3; x <= 7; x++) o.bloque(s.x + x, y, s.z + 4, b(Blocks.STRIPPED_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        bulto(o, s.x - 5, y, s.z + 4, 2.4, 1, 2, hierro);
        // migas
        for (int i = 0; i < 40; i++) {
            int x = s.x - s.ancho + 3 + azar(i, 3, 154, s.ancho * 2 - 5), z = s.z - s.largo + 5 + azar(i, 4, 155, s.largo * 2 - 9);
            if (o.libre(s, x, z, 0) && Math.abs(z - s.z) < 24) o.bloque(x, y, z, b(i % 3 == 0 ? Blocks.CUT_SANDSTONE_SLAB : Blocks.ORANGE_CARPET));
        }
    }

    private static void copa(Obra o, int x, int y, int z, boolean volcada) {
        BlockState oro = b(Blocks.GOLD_BLOCK), vino = b(Blocks.RED_CONCRETE);
        if (volcada) {
            for (int k = 0; k < 6; k++) for (int a = -2; a <= 2; a++) for (int c = 0; c <= 4; c++) {
                double d = Math.hypot(a, c - 2);
                if (d <= 2.4 && (d > 1.4 || k == 0)) o.bloque(x + k, y + c, z + a, oro);
            }
            for (int i = 0; i < 26; i++) {
                int a = x + 6 + azar(i, x, 156, 7), c = z - 3 + azar(i, z, 157, 7);
                if (Lienzo.alto(o.hay(a, y - 1, c)) == 1 && !o.hay(a, y - 1, c).is(Registros.LOSA.get())) o.bloque(a, y - 1, c, vino);
            }
            return;
        }
        disco(o, x, y, z, 2.4, oro, oro);
        for (int k = 1; k <= 3; k++) o.bloque(x, y + k, z, oro);
        for (int k = 4; k <= 8; k++) disco(o, x, y + k, z, k == 4 ? 2.2 : 3.2, oro, k == 4 ? oro : k == 7 ? vino : b(Blocks.AIR));
    }

    private static void velon(Obra o, int x, int y, int z, int alto) {
        for (int k = 0; k < alto; k++) disco(o, x, y + k, z, k == 0 ? 2.3 : 1.5, b(Registros.SEBO.get()), b(Registros.SEBO.get()));
        o.bloque(x, y + alto, z, b(Blocks.SHROOMLIGHT));
        o.bloque(x, y + alto + 1, z, b(Blocks.SHROOMLIGHT));
        o.bloque(x, y + alto + 2, z, vela(1));
    }

    /** Los que cenan: sentados alrededor, del tamaño de una casa, con servilleta y sin cara. Uno se ha dejado caer sobre la mesa. */
    private static void gigantes(Obra o, Sala s) {
        boolean redonda = s.forma == Sala.Forma.REDONDA;
        int n = redonda ? 4 : 6;
        for (int i = 0; i < n; i++) {
            int lado = i % 2 == 0 ? -1 : 1, x = s.x + lado * (s.ancho + 14), z = redonda ? s.z + (i < 2 ? -9 : 15) : s.z - 24 + i / 2 * 24;
            gigante(o, x, s.y - 14, z, -lado, i == 3 && !redonda, azar(x, z, 158, 3));
        }
    }

    private static void gigante(Obra o, int cx, int cy, int cz, int hacia, boolean caido, int traje) {
        BlockState[] ropa = {b(new Block[] {Blocks.BLACK_TERRACOTTA, Blocks.PURPLE_TERRACOTTA, Blocks.GREEN_TERRACOTTA}[traje]), b(Blocks.BROWN_TERRACOTTA)};
        BlockState piel = b(Blocks.TERRACOTTA), piel2 = b(Blocks.PINK_TERRACOTTA);
        cascara(o, cx, cy + 6, cz, 9, 17, 9, (x, y, z) -> (x - cx) * hacia > 5 && Math.abs(z - cz) < 5 - (cy + 18 - y) / 4 && y > cy + 6 ? b(Blocks.WHITE_WOOL) : ropa[Tema.azar(x, y / 3, z, 159, 5) == 0 ? 1 : 0]);
        int hx = cx + hacia * (caido ? 11 : 3), hy = cy + (caido ? 19 : 28);
        cascara(o, hx, hy, cz, 5.5, 6.5, 5.5, (x, y, z) -> {
            int cara = (x - hx) * hacia;
            // sin ojos: solo la boca, abierta de lado a lado
            if (!caido && cara > 3 && Math.abs(z - cz) < 4 && y <= hy - 1 && y >= hy - 3) return b(y == hy - 2 ? Blocks.BLACK_CONCRETE : Math.floorMod(z, 2) == 0 ? Blocks.BONE_BLOCK : Blocks.BLACK_CONCRETE);
            return Tema.azar(x, y, z, 160, 4) == 0 ? piel2 : piel;
        });
        // los brazos llegan hasta el borde de la mesa
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 12; k++) {
            int x = cx + hacia * (3 + k), y = cy + 17 - Math.min(k, 3), z = cz + l * (9 - k / 4);
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) lejos(o, x, y + a, z + c, k > 9 ? piel : ropa[0]);
        }
    }

    private interface Piel { BlockState en(int x, int y, int z); }

    private static void cascara(Obra o, int cx, int cy, int cz, double rx, double ry, double rz, Piel p) {
        for (int x = -(int) rx; x <= rx; x++) for (int y = -(int) ry; y <= ry; y++) for (int z = -(int) rz; z <= rz; z++) {
            double d = Math.sqrt(x * x / (rx * rx) + y * y / (ry * ry) + z * z / (rz * rz));
            if (d <= 1 && d > 1 - 1.7 / Math.min(rx, rz)) lejos(o, cx + x, cy + y, cz + z, p.en(cx + x, cy + y, cz + z));
        }
    }

    /** El plato grande: aros azules, el fondo rebañado y la silla del que preside, por entre cuyas patas se sale. */
    private static void plato(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (s.borde(s.x + x, s.z + z) > 0 || !o.hay(s.x + x, s.y, s.z + z).is(Blocks.SMOOTH_QUARTZ) && !o.hay(s.x + x, s.y, s.z + z).is(Blocks.WHITE_CONCRETE) && !o.hay(s.x + x, s.y, s.z + z).is(Blocks.CALCITE)) continue;
            double d = Math.hypot(x, z), g = Math.atan2(z, x);
            double salsa = Math.sin(g * 3 + d * 0.35) + Math.sin(x * 0.4 - z * 0.23);
            if (d > 18.4 && d < 19.6 || d > 16 && d < 16.8) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.LIGHT_BLUE_TERRACOTTA));
            else if (d >= 16.8 && d <= 18.4 && Math.floorMod((int) (g * 9), 4) == 0) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.BLUE_TERRACOTTA));
            else if (d < 14 && salsa > 1.35) o.bloque(s.x + x, s.y, s.z + z, b(azar(x, z, 161, 4) == 0 ? Registros.CARNE.get() : Blocks.BROWN_TERRACOTTA));
        }
        // respaldo y brazos de la silla, por encima de la salida
        int fondo = s.z + s.largo + 7;
        for (int x = -11; x <= 11; x++) for (int y = -20; y <= 34; y++) for (int g = 0; g <= 1; g++) {
            boolean montante = Math.abs(x) >= 9, liston = y > 8 && y < 30 && Math.floorMod(x, 4) == 0, travesano = y >= 30 || y >= 8 && y <= 9;
            if (y > 31 + 3 * Math.cos(x * 0.25) || !montante && !liston && !travesano) continue;
            lejos(o, s.x + x, s.y + y, fondo + g, b(travesano && Tema.azar(x, y, 0, 162, 7) == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.DARK_OAK_PLANKS));
        }
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 4; k++) hueco(o, s.x + l * 10, s.y + 35 + k, fondo, k == 3 ? vela(4) : b(Blocks.GOLD_BLOCK));
    }

    // --- Lo que hay más allá --------------------------------------------------------------------------

    /** A lo lejos, lo que parecen montañas: dos filas de picos blancos, demasiado iguales. */
    private static void dientes(Obra o, Sala s) {
        for (int fila = 0; fila < 2; fila++) for (int i = -6; i <= 6; i++) {
            // el que falta es por donde se entra
            if (fila == 0 && i == 0) continue;
            double a = i * 0.2;
            int x = s.x + (int) (Math.sin(a) * 46), z = s.z + s.largo + 14 + (int) (Math.cos(a) * 30), alto = 17 + azar(i, fila, 163, 6) - Math.abs(i);
            int base = fila == 0 ? s.y + 2 : s.y + 52 - Math.abs(i) * 2;
            if (azar(i, fila, 164, 8) == 0) alto /= 3;
            for (int k = 0; k <= alto; k++) {
                double r = 3.6 * Math.sqrt(1 - k / (alto + 1.0));
                int y = fila == 0 ? base + k : base - k;
                for (int c = -4; c <= 4; c++) for (int e = -4; e <= 4; e++) if (Math.hypot(c, e) <= r) lejos(o, x + c, y, z + e, b(Tema.azar(x + c, y, z + e, 165, 11) == 0 ? Blocks.YELLOW_TERRACOTTA : k < 2 ? Blocks.BONE_BLOCK : Blocks.CALCITE));
            }
            // la encía
            for (int c = -6; c <= 6; c++) for (int e = -5; e <= 6; e++) for (int k = 0; k <= 5; k++) if (Math.hypot(c, e) + k * 0.6 <= 6.4) {
                int y = fila == 0 ? base - 4 + k : base + 4 - k;
                if (o.hay(x + c, y, z + e).isAir()) lejos(o, x + c, y, z + e, b(Tema.azar(x + c, y, z + e, 166, 3) == 0 ? Registros.CARNE.get() : Registros.LENGUA.get()));
            }
        }
    }
}
