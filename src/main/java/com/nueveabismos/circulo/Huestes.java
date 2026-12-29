package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Diques.trazo;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Talas.estandarte;
import static com.nueveabismos.circulo.Talas.fosal;
import static com.nueveabismos.circulo.Talas.fuego;
import static com.nueveabismos.circulo.Talas.lanzas;
import static com.nueveabismos.circulo.Talas.ribazo;
import static com.nueveabismos.circulo.Talas.suelo;
import static com.nueveabismos.circulo.Talas.tumbado;

import com.nueveabismos.Registros;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. La batalla del séptimo círculo: por la mañana, entre los dos ejércitos; por la tarde, contra los que huyen. */
final class Huestes {
    /** De la primera a la última, como están en el archivo. */
    private static final List<String> SALAS = List.of("hondonada", "vanguardia", "carga", "choque", "palenque", "loma", "tropel", "fila", "despojos", "regreso");

    private Huestes() {}

    static void apuntar() {
        Ganchos.accion("saetas", Saetas::new);
        Ganchos.accion("retirada", Retirada::new);
        Ganchos.adorno("huestes", Huestes::huestes);
        Ganchos.adorno("real", Huestes::real);
        Ganchos.adorno("carga", Huestes::carga);
        Ganchos.adorno("choque", Huestes::choque);
        Ganchos.adorno("palenque", Huestes::palenque);
        Ganchos.adorno("loma", Huestes::loma);
        Ganchos.adorno("tropel", Huestes::tropel);
        Ganchos.adorno("fila", Huestes::fila);
        Ganchos.adorno("despojos", Huestes::despojos);
    }

    private static BlockState gente(Direction d, int tipo) { return Registros.BATALLADOR.get().de(d, tipo); }
    private static BlockState montura(Direction d, int tipo) { return Registros.MONTURA.get().de(d, tipo); }

    // --- Lo de alrededor --------------------------------------------------------------------------------------

    /** Lo alto que va el suelo por donde se anda, a esa altura del campo. */
    private static double base(Obra o, int z) {
        Sala a = o.salas.get(SALAS.get(0));
        for (String n : SALAS) {
            Sala t = o.salas.get(n);
            if (z <= t.z - t.largo) {
                int desde = a.z + a.largo, hasta = t.z - t.largo;
                return a.y + (t.y - a.y) * Math.clamp((z - desde) / (double) Math.max(1, hasta - desde), 0, 1);
            }
            a = t;
            if (z <= t.z + t.largo) break;
        }
        return a.y;
    }

    /**
     * Las dos laderas, con un ejército en cada una, mirándose: en primera fila, gente de verdad; detrás, renglones de escudos y picas hasta donde alcanza la
     * vista, que son bloques enteros y casi no pesan. Alrededor de la loma el terreno cae, y se ve el campo entero.
     */
    private static void huestes(Obra o, Sala s) {
        int r = 34;
        Sala loma = o.salas.get("loma"), primera = o.salas.get("hondonada"), ultima = o.salas.get("regreso");
        // por la tarde quedan menos, y más desordenados
        boolean tarde = s.z > loma.z;
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            if (z < primera.z - 8 || z > ultima.z - 20) continue;
            double d = Septimo.lejania(o, x, z);
            if (d < 1 || d > r) continue;
            double cae = Math.clamp(1 - Math.abs(z - loma.z) / 50.0, 0, 1), y0 = base(o, z);
            double sube = Math.min(9, d * 0.28) * (1 - cae * 1.7) + Math.sin(x * 0.17) * 0.8 + Math.sin(z * 0.13 + 1) * 0.8;
            // junto al paso, siempre más alto de lo que se salta
            int alto = (int) Math.round(y0) + 2 + (int) Math.round(d < 3 ? Math.max(0, sube) : sube);
            for (int y = alto - (d < 4 || d > r - 2 ? 7 : 2); y <= alto; y++) hueco(o, x, y, z, b(y < alto ? Blocks.ROOTED_DIRT : azar(x, z, 700, 6) == 0 ? Blocks.PODZOL : azar(x, z, 701, 3) == 0 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT));
            if (!o.hay(x, alto + 1, z).isAir() || o.hay(x, alto, z).isAir()) continue;
            Direction mira = x > s.x ? Direction.WEST : Direction.EAST;
            int fila = (int) Math.round(Math.abs(x - s.x) + Math.sin(z * 0.11) * 2), q = azar(x, z, 702, 100);
            if (d < 4) continue;
            if (d < 9) {
                if (fila % 3 == 0 && Math.floorMod(z, 2) == 0 && q < (tarde ? 14 : 62)) o.bloque(x, alto + 1, z, gente(tarde ? Direction.NORTH : mira, tarde ? q % 2 : s.id.equals("carga") ? 2 : q % 5 == 0 ? 1 : 3));
                else if (tarde && q > 97) o.bloque(x, alto + 1, z, q == 98 ? montura(cualquiera(x, z), 1) : fosal(cualquiera(x, z), 1));
            } else if (d > 11 && fila % 5 == 0 && q < (tarde ? 26 : 84) && Math.floorMod(Math.floorDiv(z, 11) + fila, 4) > 0) {
                // un renglón de escudos, y de cada tres asoma una pica
                o.bloque(x, alto + 1, z, b(Registros.PAVES.get()));
                if (q % 3 == 0) for (int k = 2; k <= 4 + q % 2; k++) hueco(o, x, alto + k, z, b(Blocks.DARK_OAK_FENCE));
                else if (q % 7 == 1) hueco(o, x, alto + 2, z, b(Blocks.POLISHED_ANDESITE));
            }
        }
        for (int i = 0; i < 26; i++) {
            int l = i % 2 == 0 ? 1 : -1, x = s.x + l * (s.ancho + 10 + azar(i, s.z, 703, 20)), z = s.z - s.largo + azar(s.z, i, 704, s.largo * 2), y = s.y + 20;
            while (y > s.y - 8 && o.hay(x, y, z).isAir()) y--;
            if (Septimo.lejania(o, x, z) < 7 || !o.hay(x, y, z).is(Blocks.COARSE_DIRT)) continue;
            if (i % 9 == 4 && Septimo.lejania(o, x, z) > 14) Septimo.torre(o, x, y, z, 14, l);
            else if (tarde && i % 3 == 0) fuego(o, x, y, z);
            else estandarte(o, x, y, z);
        }
    }

    /** Pisoteado, con manchas y lo que se les va cayendo. */
    private static void hollado(Obra o, Sala s, int cuanto) {
        ribazo(o, s);
        suelo(o, s, (x, z, f) -> {
            if (f > -2 || !o.hay(x, s.y + 1, z).isAir()) return;
            if (azar(x, z, 705, 15) == 0) o.bloque(x, s.y, z, b(azar(z, x, 706, 3) == 0 ? Blocks.RED_TERRACOTTA : Blocks.BROWN_TERRACOTTA));
            if (azar(x, z, 707, cuanto) == 0 && o.libre(s, x, z, 0)) {
                int q = azar(z, x, 708, 8);
                o.bloque(x, s.y + 1, z, q < 5 ? Septimo.panoplia(x, z, q % 4) : montura(cualquiera(x, z), q == 5 ? 3 : 1));
            }
        });
    }

    // --- La mañana ----------------------------------------------------------------------------------------------

    /** Un pabellón redondo, a gajos de dos colores gastados, abierto por delante. */
    private static void tienda(Obra o, int x, int y, int z, int r, Block uno, Block otro, int haciaX) {
        int alto = r * 2 + 1;
        for (int k = 1; k <= alto; k++) {
            double radio = k <= 3 ? r : r * (alto + 1 - k) / (double) (alto - 2);
            for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
                double d = Math.hypot(a, c);
                if (d > radio + 0.3 || d <= radio - 0.9) continue;
                if (k <= 3 && Math.abs(c) <= 1 && a * haciaX > 0) continue;
                o.bloque(x + a, y + k, z + c, b(Math.floorMod((int) Math.floor((Math.atan2(c, a) + Math.PI) * 8 / Math.PI / 2), 2) == 0 ? uno : otro));
            }
        }
        for (int k = 1; k <= alto + 2; k++) o.bloque(x, y + k, z, b(k == 4 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_LOG));
        o.bloque(x, y + alto + 3, z, b(Blocks.DARK_OAK_FENCE));
        o.bloque(x - haciaX, y + 1, z + 1, montura(Direction.NORTH, 3));
    }

    /** El campamento de quienes esperan para entrar: pabellones, hogueras y la gente formada junto a la salida. */
    private static void real(Obra o, Sala s) {
        ribazo(o, s);
        Block[][] telas = {{Blocks.WHITE_WOOL, Blocks.RED_WOOL}, {Blocks.LIGHT_GRAY_WOOL, Blocks.YELLOW_TERRACOTTA}, {Blocks.WHITE_TERRACOTTA, Blocks.GRAY_WOOL}, {Blocks.LIGHT_GRAY_WOOL, Blocks.GREEN_TERRACOTTA}};
        int van = 0;
        for (int[] p : new int[][] {{17, 2}, {-17, -4}, {-15, 9}, {16, 13}, {-12, -15}}) {
            int x = s.x + p[0], z = s.z + p[1], r = 3 + van % 2;
            if (!o.libre(s, x, z, r)) r = 3;
            if (o.libre(s, x, z, r)) tienda(o, x, s.y, z, r, telas[van % 4][0], telas[van % 4][1], p[0] > 0 ? -1 : 1);
            van++;
        }
        // en dos bloques, dejando el paso
        for (int l = -1; l <= 1; l += 2) for (int f = 0; f < 3; f++) for (int k = 0; k < 4; k++) {
            int x = s.x + l * (5 + k * 2), z = s.z + 13 + f * 3;
            if (azar(x, z, 710, 6) > 0 && o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, gente(Direction.SOUTH, 3));
        }
        for (int[] p : new int[][] {{8, -2}, {-7, 3}, {-6, -11}}) if (o.libre(s, s.x + p[0], s.z + p[1], 1)) {
            fuego(o, s.x + p[0], s.y, s.z + p[1]);
            for (Direction d : Direction.Plane.HORIZONTAL) if (d != Direction.NORTH) o.bloque(s.x + p[0] + d.getStepX() * 2, s.y + 1, s.z + p[1] + d.getStepZ() * 2, d == Direction.SOUTH ? Septimo.panoplia(p[0], p[1], 1) : b(Blocks.DARK_OAK_SLAB));
        }
        for (int l = -1; l <= 1; l += 2) if (o.libre(s, s.x + l * 5, s.z - 14, 0)) estandarte(o, s.x + l * 5, s.y, s.z - 14);
    }

    /** Campo abierto, erizado de flechas: solo tapan los escudos que alguien dejó clavados. */
    private static void carga(Obra o, Sala s) {
        hollado(o, s, 150);
        for (int i = 0, van = 0; i < 400 && van < 70; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 711, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 712, s.largo * 2);
            if (!o.libre(s, x, z, 0)) continue;
            o.bloque(x, s.y + 1, z, b(Blocks.DEAD_BUSH));
            van++;
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -26; z <= 26; z += 13) if (o.libre(s, s.x + l * 16, s.z + z, 0)) estandarte(o, s.x + l * 16, s.y, s.z + z);
    }

    /** Donde se encuentran los dos: a cada lado una línea que empuja, y en medio, el claro que han dejado los que cayeron. */
    private static void choque(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 7; z <= s.largo - 7; z++) for (int f = 0; f < 3; f++) {
            int x = s.x + l * ((int) Math.round(18 + Math.sin(z * 0.3) * 1.6) + f * 2), pz = s.z + z, q = azar(x, pz, 713, 10);
            if (q > 6 - f || !o.libre(s, x, pz, 0)) continue;
            o.bloque(x, s.y + 1, pz, gente(l > 0 ? Direction.WEST : Direction.EAST, f == 0 ? 3 : q < 2 ? 2 : 1));
        }
        hollado(o, s, 60);
        // la torre que nadie llegó a arrimar
        if (o.libre(s, s.x - 12, s.z - 14, 4)) Septimo.torre(o, s.x - 12, s.y, s.z - 14, 17, 1);
    }

    /** Una línea de hombres encadenados unos a otros, de parte a parte, y detrás el pabellón rojo por el que se sale. */
    private static void palenque(Obra o, Sala s) {
        int z = s.z + 8;
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) {
            if (!s.dentro(x, z) || Math.abs(x - s.x) <= 2) continue;
            int q = Math.floorMod(x - s.x, 4);
            if (q == 3) for (int y = 1; y <= 4; y++) o.bloque(x, s.y + y, z, b(y == 4 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BASALT));
            else {
                o.bloque(x, s.y + 1, z, q == 1 ? gente(Direction.NORTH, 3) : b(Blocks.DARK_OAK_FENCE));
                if (q != 1) o.bloque(x, s.y + 2, z, tumbado(Blocks.CHAIN, Direction.Axis.X));
                o.bloque(x, s.y + 3, z, tumbado(Blocks.CHAIN, Direction.Axis.X));
            }
        }
        // el pabellón: dos paños y una cumbrera altísima
        for (int pz = s.z + 13; pz <= s.z + 21; pz++) for (int x = -9; x <= 9; x++) {
            int techo = 7 + (9 - Math.abs(x)) * 3 / 4;
            boolean oro = Math.floorMod(x, 6) == 3;
            for (int k = 0; k <= 1; k++) o.bloque(s.x + x, s.y + techo + k, pz, b(oro ? Blocks.YELLOW_TERRACOTTA : azar(x, pz, 714, 4) == 0 ? Blocks.RED_TERRACOTTA : Blocks.RED_WOOL));
            if (Math.abs(x) == 9) for (int y = 1; y < 7; y++) o.bloque(s.x + x, s.y + y, pz, b(Math.floorMod(pz, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.RED_WOOL));
            else if (Math.abs(x) <= 2) o.bloque(s.x + x, s.y, pz, b(Math.abs(x) == 2 ? Blocks.YELLOW_TERRACOTTA : Blocks.RED_TERRACOTTA));
            if (Math.abs(x) == 5 && pz % 4 == 0) {
                for (int y = 1; y < techo; y++) o.bloque(s.x + x, s.y + y, pz, b(Blocks.STRIPPED_DARK_OAK_LOG));
                o.bloque(s.x + x - Integer.signum(x), s.y + techo - 1, pz, colgado());
            }
        }
        for (int l = -1; l <= 1; l += 2) if (o.libre(s, s.x + l * 13, s.z + 14, 1)) {
            fuego(o, s.x + l * 13, s.y, s.z + 14);
            o.bloque(s.x + l * 13, s.y + 1, s.z + 12, gente(Direction.NORTH, 3));
        }
        hollado(o, s, 90);
    }

    /** Lo alto del campo: una peña desde la que se ve todo, y el cuerno que manda en los dos lados. */
    private static void loma(Obra o, Sala s) {
        ribazo(o, s);
        int x = s.x + 4, z = s.z + 5, y = s.y + 2;
        // sobre dos horcas, con la boca hacia el campo
        for (int k = 0; k <= 1; k++) for (int h = 1; h <= 3 + k; h++) o.bloque(x, y + h, z - 2 + k * 5, b(Blocks.STRIPPED_DARK_OAK_LOG));
        trazo(o, x, y + 4, z - 3, x, y + 5, z + 2, 0.6, b(Blocks.BONE_BLOCK));
        trazo(o, x, y + 5, z + 2, x, y + 8, z + 6, 1.1, b(Blocks.BONE_BLOCK));
        trazo(o, x, y + 8, z + 6, x, y + 11, z + 7, 1.7, b(Blocks.BONE_BLOCK));
        suelo(o, s, (px, pz, f) -> {
            if (f < -2 && azar(px, pz, 715, 26) == 0 && o.libre(s, px, pz, 0)) o.bloque(px, s.y + 1, pz, azar(pz, px, 716, 3) == 0 ? fosal(Direction.NORTH, 0) : Septimo.panoplia(px, pz, azar(pz, px, 717, 4)));
        });
        for (int l = -1; l <= 1; l += 2) if (o.libre(s, s.x + l * 11, s.z - 6, 0)) estandarte(o, s.x + l * 11, s.y, s.z - 6);
    }

    // --- La tarde -------------------------------------------------------------------------------------------------

    /** La vaguada por la que huyen todos: surcos, y lo que dejó en medio quien ya no pudo seguir. */
    private static void tropel(Obra o, Sala s) {
        ribazo(o, s);
        suelo(o, s, (x, z, f) -> {
            if (f > -2 || !o.hay(x, s.y + 1, z).isAir()) return;
            boolean surco = Math.floorMod((int) Math.round(x - s.x + Math.sin(z * 0.13) * 2), 5) == 0;
            if (surco) o.bloque(x, s.y, z, b(azar(x, z, 718, 4) == 0 ? Blocks.RED_TERRACOTTA : Blocks.BROWN_TERRACOTTA));
        });
        for (int l = -1; l <= 1; l += 2) for (int z = -30; z <= 30; z += 12) {
            int x = s.x + l * 17;
            if (o.libre(s, x, s.z + z + l * 3, 0)) o.bloque(x, s.y + 1, s.z + z + l * 3, z % 24 == 6 ? montura(Direction.SOUTH, 1) : Septimo.panoplia(x, z, 3));
        }
    }

    /** Siguen formados, hombro con hombro, y no miran a nadie. En la primera fila falta uno. */
    private static void fila(Obra o, Sala s) {
        for (int f = 0; f < 4; f++) {
            int z = s.z + 6 + (f == 0 ? 0 : 1 + f * 4 - 4);
            for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) {
                int px = Math.abs(x - s.x);
                if (!s.dentro(x, z)) continue;
                // delante, un solo hueco; detrás, la puerta, que son ellos mismos; y luego un pasillo
                if (f == 0 ? px == 0 : f == 1 ? px <= 2 : px <= 3 || !o.libre(s, x, z, 0)) continue;
                if (f <= 1 && !o.hay(x, s.y + 1, z).isAir()) continue;
                if (f > 1 && azar(x, z, 719, 3) == 0) continue;
                if (px % 2 == 1 || f > 1) o.bloque(x, s.y + 1, z, gente(Direction.NORTH, 3));
                else {
                    o.bloque(x, s.y + 1, z, b(Registros.PAVES.get()));
                    o.bloque(x, s.y + 2, z, b(Registros.PAVES.get()));
                }
            }
        }
        hollado(o, s, 110);
        for (int l = -1; l <= 1; l += 2) if (o.libre(s, s.x + l * 4, s.z - 3, 0)) fuego(o, s.x + l * 14, s.y, s.z - 5);
    }

    /** Lo que queda al caer el sol: carros ardiendo, caballos, y los primeros bultos en hilera. */
    private static void despojos(Obra o, Sala s) {
        for (int[] p : new int[][] {{14, -6}, {-15, 3}, {12, 11}, {-10, -13}}) {
            int x = s.x + p[0], z = s.z + p[1];
            if (!o.libre(s, x, z, 2)) continue;
            o.bloque(x, s.y + 1, z, montura(cualquiera(x, z), 2));
            for (int k = -1; k <= 1; k += 2) fuego(o, x + k, s.y, z + 2);
            trazo(o, x - 1, s.y + 1, z - 1, x + 2, s.y + 5, z - 2, 0.5, b(Blocks.STRIPPED_DARK_OAK_LOG));
        }
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 5; k++) {
            int x = s.x + l * (6 + k * 2), z = s.z + 15;
            if (o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, fosal(Direction.EAST, 1));
        }
        for (int i = 0, van = 0; i < 60 && van < 6; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 720, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 721, s.largo * 2);
            if (!o.libre(s, x, z, 1) || Math.hypot(x - s.x, z - s.z) < 9) continue;
            if (van++ % 2 == 0) lanzas(o, x, s.y, z);
            else o.bloque(x, s.y + 1, z, montura(cualquiera(x, z), 1));
        }
        hollado(o, s, 70);
    }
}
