package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Noveno.carambano;
import static com.nueveabismos.circulo.Noveno.firme;
import static com.nueveabismos.circulo.Noveno.helado;
import static com.nueveabismos.circulo.Noveno.jornada;
import static com.nueveabismos.circulo.Noveno.negro;
import static com.nueveabismos.circulo.Noveno.nieve;
import static com.nueveabismos.circulo.Noveno.transparente;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. La tercera parte del noveno círculo: la espada, los ocho arcos, la última hoguera y la fosa. */
final class Vigilia {
    private Vigilia() {}

    static void apuntar() {
        Ganchos.accion("lumbre", Lumbre::new);
        Ganchos.accion("sogas", Sogas::new);
        Ganchos.adorno("espada", Vigilia::espada);
        Ganchos.adorno("ocho_arcos", Vigilia::arcos);
        Ganchos.adorno("mano_helada", Vigilia::mano);
        Ganchos.adorno("brocal_helado", Vigilia::brocal);
        Ganchos.adorno("primer_caido", Vigilia::fosa);
    }

    static BlockState velada(Direction d, int tipo) { return Registros.VELADA.get().de(d, tipo); }
    private static BlockState acero(int x, int z) { return b(azar(x, z, 1100, 5) == 0 ? Blocks.SMOOTH_STONE : azar(x, z, 1101, 4) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.IRON_BLOCK); }

    // --- 7. La espada ------------------------------------------------------------------------------------------

    /** Media anchura de la hoja, de la guarda y del puño a esa altura del camino. */
    private static double filo(int z) { return z < 16 ? 4.5 + (z + 38) * 0.085 : z <= 21 ? 13 : 4.5; }

    /** Se cruza el vacío por encima de una espada del tamaño de una calle: la hoja, la guarda y el puño, clavado en la otra orilla. */
    private static void espada(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z, a = Math.abs(x);
            double w = filo(z);
            for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(px, s.y - y, pz);
            if (a > w) continue;
            boolean hoja = z < 16, guarda = !hoja && z <= 21;
            BlockState que = hoja ? a > w - 1.2 ? firme() : a == 1 ? b(Blocks.POLISHED_DEEPSLATE) : a == 0 ? Math.floorMod(z, 9) == 4 ? b(Blocks.SEA_LANTERN) : negro() : azar(x, z, 1102, 11) == 0 ? nieve() : acero(x, z)
                    : guarda ? a % 5 == 0 || z == 16 || z == 21 ? b(Blocks.GILDED_BLACKSTONE) : b(Blocks.POLISHED_BLACKSTONE)
                    : Math.floorMod(z + a, 4) == 0 ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : b(Blocks.DARK_OAK_WOOD);
            o.bloque(px, s.y, pz, que);
            // por debajo se afila
            for (int y = 1; y <= (hoja ? (w - a) / 3 : 3); y++) o.bloque(px, s.y - y, pz, hoja ? acero(x, z + y) : b(Blocks.POLISHED_BLACKSTONE));
        }
        // la guarda se levanta por las puntas
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 13; k++) for (int z = 16; z <= 21; z++) for (int g = 0; g <= 2; g++)
            hueco(o, s.x + l * (14 + k), s.y + 1 + g + k * k / 14, s.z + z, k == 13 || z == 16 || z == 21 ? b(Blocks.GILDED_BLACKSTONE) : b(Blocks.POLISHED_BLACKSTONE));
        // un aro de luz partido, vencido hacia un lado, que ya no corona a nadie
        aro(o, s.x, s.y + 17, s.z - 6, 17, 0.35, 0.2, 5.2);
        aro(o, s.x - 33, s.y + 4, s.z + 6, 9, 1.1, 1.4, 5.6);
        aro(o, s.x + 34, s.y + 22, s.z - 24, 11, 0.9, 3.4, 5.0);
        // las de los demás, a lo lejos, clavadas de punta en lo que no se ve
        int[][] otras = {{31, -30, 40, 1}, {-29, -14, 52, 0}, {38, 12, 58, 0}, {-40, 24, 46, 1}, {-24, -44, 34, 1}};
        for (int[] p : otras) clavada(o, s.x + p[0], s.y - 26, s.z + p[1], p[2], p[3] == 0);
        for (int[] p : new int[][] {{5, -8, 2}, {-6, 6, 0}, {10, 18, 3}, {-10, 19, 2}, {4, -20, 1}}) if (o.libre(s, s.x + p[0], s.z + p[1], 0)) o.bloque(s.x + p[0], s.y + 1, s.z + p[1], p[2] == 1 ? carambano(Direction.NORTH, 2) : helado(cualquiera(p[0], p[1]), p[2]));
    }

    private static void aro(Obra o, int x, int y, int z, int r, double vence, double desde, double hasta) {
        for (double g = desde; g < desde + hasta; g += 0.6 / r) for (int k = 0; k <= 1; k++) {
            double c = Math.cos(g) * (r - k), d = Math.sin(g) * (r - k);
            hueco(o, x + (int) Math.round(c * Math.cos(vence)), y + (int) Math.round(c * Math.sin(vence)), z + (int) Math.round(d), k == 1 ? b(Blocks.GILDED_BLACKSTONE) : Math.floorMod((int) (g * r), 6) == 0 ? b(Blocks.SHROOMLIGHT) : b(Blocks.RAW_GOLD_BLOCK));
        }
    }

    private static void clavada(Obra o, int x, int y, int z, int alto, boolean enX) {
        int guarda = (int) (alto * 0.74);
        for (int k = 0; k <= alto; k++) {
            int w = k < guarda ? 3 : k <= guarda + 1 ? 8 : k > alto - 3 ? 2 : 1;
            for (int a = -w; a <= w; a++) for (int g = 0; g <= (k < guarda && Math.abs(a) == w ? 0 : 1); g++)
                hueco(o, x + (enX ? a : g), y + k, z + (enX ? g : a), k < guarda ? a == 0 ? negro() : a == w ? firme() : acero(a, k) : k <= guarda + 1 ? b(Blocks.GILDED_BLACKSTONE) : b(Blocks.POLISHED_BLACKSTONE));
        }
    }

    // --- 7. Los ocho arcos --------------------------------------------------------------------------------------

    /** Dónde está el fondo de cada arco; todos miran al centro. Del primero al cuarto, a la izquierda. */
    static final int[][] ARCOS = {{14, -13}, {19, -5}, {19, 5}, {14, 13}, {-14, -13}, {-19, -5}, {-19, 5}, {-14, 13}};

    /** Un arco por cada noche que ya ha pasado, con algo de ella dentro. Sin luz; se va encendiendo con «abrir resto_N». */
    private static void arcos(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double r = Math.hypot(x, z), g = Math.atan2(z, x);
            if (!s.dentro(s.x + x, s.z + z)) continue;
            if (Math.abs(r - 9) < 0.55 || Math.abs(r - 11) < 0.5) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.POLISHED_DEEPSLATE));
            else if (r < 9) o.bloque(s.x + x, s.y, s.z + z, r < 1.5 ? b(Blocks.CHISELED_DEEPSLATE) : Math.abs(Math.sin(g * 4.5)) < 0.9 / Math.max(1, r) ? firme() : negro());
        }
        BlockState[] fondos = {b(Registros.OSARIO.get()), b(Blocks.CRIMSON_HYPHAE), b(Registros.MUCOSA.get()), b(Registros.CAJETINES.get()), b(Registros.MANOS.get()), b(Registros.CERA.get()), b(Registros.CORTEZA.get()), b(Registros.TELON.get())};
        BlockState[] luces = {b(Blocks.SEA_LANTERN), b(Blocks.SHROOMLIGHT), b(Blocks.OCHRE_FROGLIGHT), b(Blocks.GLOWSTONE), b(Blocks.VERDANT_FROGLIGHT), b(Blocks.SHROOMLIGHT), b(Blocks.OCHRE_FROGLIGHT), b(Blocks.PEARLESCENT_FROGLIGHT)};
        for (int i = 0; i < ARCOS.length; i++) {
            int x = s.x + ARCOS[i][0], z = s.z + ARCOS[i][1], l = Integer.signum(ARCOS[i][0]);
            Direction mira = l > 0 ? Direction.WEST : Direction.EAST;
            Map<Long, BlockState> luz = new LinkedHashMap<>();
            for (int a = -3; a <= 3; a++) for (int y = 1; y <= 7; y++) {
                // un arco apuntado: jambas, y arriba se cierra
                boolean jamba = Math.abs(a) == 3 && y < 6 || Math.abs(a) == 2 && y >= 5 && y < 7 || Math.abs(a) <= 1 && y == 7;
                boolean dentro = Math.abs(a) < 3 && !jamba && y < 7;
                if (jamba) for (int k = 0; k <= 2; k++) o.bloque(x - l * k, s.y + y, z + a, b(y == 1 ? Blocks.POLISHED_DEEPSLATE : azar(a + i, y, 1110, 5) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS));
                if (jamba || dentro) o.bloque(x + l, s.y + y, z + a, dentro ? fondos[i] : negro());
            }
            for (int a = -1; a <= 1; a++) hueco(o, x - l, s.y + 8, z + a, a == 0 ? firme() : nieve());
            for (int a = -2; a <= 2; a++) for (int k = 0; k <= 2; k++) o.bloque(x - l * k, s.y, z + a, b(Blocks.DEEPSLATE_TILES));
            for (int a = -1; a <= 1; a++) luz.put(BlockPos.asLong(x, s.y + 6, z + a), luces[i]);
            for (int a = -2; a <= 2; a += 4) luz.put(BlockPos.asLong(x - l * 2, s.y, z + a), luces[i]);
            int f = i;
            java.util.function.BiConsumer<Integer, BlockState> pon = (a, que) -> o.bloque(x, s.y + 1, z + a, que);
            switch (f) {
                case 0 -> { pon.accept(0, Registros.LAPIDA.get().de(mira, 0)); pon.accept(-2, Registros.ATAUD.get().de(mira, 0)); pon.accept(2, Registros.ANIMA.get().de(mira, 1)); }
                case 1 -> { pon.accept(-2, Registros.AMANTES.get().de(mira, 0)); pon.accept(2, Registros.NOVIA.get().de(mira, 0)); }
                case 2 -> { pon.accept(-2, Registros.COMENSAL.get().de(mira, 0)); pon.accept(2, Registros.COMENSAL.get().de(mira, 1)); o.bloque(x, s.y + 4, z, Registros.VIANDA.get().de(mira, 1)); }
                case 3 -> { pon.accept(-2, Registros.MONEDAS.get().de(mira, 3)); pon.accept(0, Registros.RECUERDO.get().de(mira, 3)); pon.accept(2, Registros.GENERO.get().de(mira, 0)); }
                case 4 -> { pon.accept(-2, b(Registros.JUNCO.get())); pon.accept(0, Registros.FURIOSO.get().de(mira, 3)); pon.accept(2, b(Registros.JUNCO.get())); }
                case 5 -> { pon.accept(-2, Registros.ESTATUA.get().de(mira, 1)); pon.accept(2, Registros.CIRIO.get().de(mira, 3)); }
                case 6 -> { pon.accept(-2, Registros.PANOPLIA.get().de(mira, 2)); pon.accept(0, Registros.ARBOLADO.get().de(mira, 1)); pon.accept(2, Registros.PANOPLIA.get().de(mira, 0)); }
                default -> { pon.accept(-2, Registros.BUTACA.get().de(mira, 1)); pon.accept(2, Registros.COMEDIANTE.get().de(mira, 3)); for (int a = -1; a <= 1; a++) o.bloque(x, s.y + 4, z + a, Registros.CARETA.get().de(mira, a + 1)); }
            }
            o.decorado("resto_" + i, luz);
        }
    }

    // --- 7. La hoguera ------------------------------------------------------------------------------------------

    /** Una mano que asomó del hielo, abierta, más grande que una casa: los dedos se cierran sobre el sitio de la hoguera y le quitan el viento. */
    private static void mano(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (!s.dentro(s.x + x, s.z + z)) continue;
            // las rayas de la palma
            boolean raya = Math.abs(z - 5 - x * x * 0.02 + x * 0.2) < 0.7 && x > -11 || Math.abs(z + 5 + Math.sin(x * 0.2) * 3) < 0.7 && x > -9 || Math.abs(x + 6 + z * z * 0.03) < 0.7;
            o.bloque(s.x + x, s.y, s.z + z, raya ? negro() : azar(x / 2, z / 2, 1120, 5) == 0 ? nieve() : firme());
        }
        int[][] dedos = {{-10, 12, 4}, {-3, 15, 2}, {4, 14, 3}, {11, 11, 6}};
        for (int[] d : dedos) {
            // nace fuera, sube y se dobla dos veces sobre la hoguera
            double[][] p = {{s.ancho + 3, -3}, {s.ancho + 2, d[1] * 0.62}, {s.ancho - 4, d[1]}, {d[2] + 3, d[1] + 0.5}, {d[2], d[1] - 3}};
            for (int i = 0; i + 1 < p.length; i++) for (int k = 0; k <= 24; k++) {
                double t = k / 24.0, x = p[i][0] + (p[i + 1][0] - p[i][0]) * t, y = p[i][1] + (p[i + 1][1] - p[i][1]) * t, g = i == 3 ? 1.7 - t * 0.6 : i < 2 ? 2.5 : 2.1;
                bola(o, s.x + x, s.y + 1 + y, s.z + d[0] * (1 - x * 0.006), g, k < 3 && i > 0 ? negro() : null);
            }
            hueco(o, s.x + d[2] - 1, s.y + d[1] - 3, s.z + d[0], carambano(Direction.NORTH, 0));
        }
        // el pulgar, por el otro lado, y la muñeca con su argolla rota
        for (int k = 0; k <= 40; k++) {
            double t = k / 40.0;
            bola(o, s.x - s.ancho - 2 + t * 7, s.y - 1 + Math.sin(t * 2.3) * 9, s.z - 11 + t * 3, 2.5 - t, null);
        }
        for (int k = 0; k <= 22; k++) bola(o, s.x - s.ancho - 4 - k, s.y + 3 - k * 0.12, s.z + 4, 5.4, k > 7 && k < 11 ? b(Blocks.NETHERITE_BLOCK) : null);
        // el corro: piedras alrededor del sitio de la lumbre, y donde sentarse
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            double r = Math.hypot(x, z);
            if (r < 2.4) o.bloque(s.x + x, s.y, s.z + z, b(r > 1.5 ? Blocks.COBBLED_DEEPSLATE : Blocks.BLACKSTONE));
        }
        o.bloque(s.x + 4, s.y + 1, s.z + 4, velada(Direction.NORTH, 2));
        o.bloque(s.x - 4, s.y + 1, s.z + 4, velada(Direction.NORTH, 2));
        o.bloque(s.x + 6, s.y + 1, s.z + 5, velada(Direction.WEST, 1));
        o.bloque(s.x - 6, s.y + 1, s.z + 5, velada(Direction.EAST, 1));
        o.bloque(s.x + 5, s.y + 1, s.z + 2, velada(Direction.WEST, 3));
        o.bloque(s.x - 6, s.y + 1, s.z + 2, jornada(Direction.EAST, 3));
        Map<Long, BlockState> arde = new LinkedHashMap<>();
        for (int i = 0; i < Lumbre.HACES.length; i++) {
            BlockPos p = Lumbre.haz(s, i), q = Lumbre.pila(s, i);
            o.bloque(p.getX(), p.getY(), p.getZ(), velada(cualquiera(p.getX(), p.getZ()), 0));
            arde.put(p.asLong(), b(Blocks.AIR));
            arde.put(q.asLong(), velada(Lumbre.LADOS[i], 0));
        }
        arde.put(BlockPos.asLong(s.x, s.y + 1, s.z), fuego(true));
        arde.put(BlockPos.asLong(s.x, s.y + 2, s.z), b(Registros.LLAMA.get()));
        o.decorado("hoguera", arde);
    }

    static BlockState fuego(boolean arde) { return b(Blocks.CAMPFIRE).setValue(CampfireBlock.LIT, arde); }

    /** Una bola maciza de hielo con escarcha por encima; {@code de}, si es de otra cosa. Solo donde no haya nada. */
    private static void bola(Obra o, double x, double y, double z, double r, BlockState de) {
        for (int a = (int) Math.floor(x - r); a <= x + r; a++) for (int c = (int) Math.floor(y - r); c <= y + r; c++) for (int d = (int) Math.floor(z - r); d <= z + r; d++) {
            double q = Math.hypot(Math.hypot(a - x, c - y), d - z);
            if (q <= r) hueco(o, a, c, d, de != null ? de : c - y > r * 0.45 ? nieve() : azar(a + c * 3, d, 1121, 4) == 0 ? negro() : firme());
        }
    }

    // --- 8. La fosa ---------------------------------------------------------------------------------------------

    /** El borde: una sepultura abierta para alguien enorme, con su losa sin nombre, la tierra a los lados y el andamio de bajar a los muertos. */
    private static void brocal(Obra o, Sala s) {
        Sala f = o.salas.get("fosa");
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            double r = Math.hypot(x, z - Sogas.Z);
            if (r > 4.6 && r < 6.6) o.bloque(px, s.y, pz, b(Blocks.POLISHED_DEEPSLATE));
            else if (r >= 6.6) o.bloque(px, s.y, pz, azar(x / 2, z / 2, 1130, 3) == 0 ? b(Blocks.COARSE_DIRT) : azar(x, z, 1131, 4) == 0 ? b(Blocks.GRAVEL) : nieve());
            // sobre la fosa, un pretil por el que se ve y no se salta
            if (s.borde(px, pz) > -1.5 && f.borde(px, pz) < 8) for (int y = 1; y <= 3; y++) o.bloque(px, s.y + y, pz, y == 1 || (x + 40) % 4 == 0 ? firme() : transparente());
        }
        // la tierra sacada, helada, a los dos lados
        for (int l = -1; l <= 1; l += 2) for (int x = -5; x <= 5; x++) for (int z = -6; z <= 6; z++) {
            int px = s.x + l * 15 + x, pz = s.z - 1 + z, alto = (int) Math.round(4.6 - Math.hypot(x * 0.95, z * 0.7) + azar(px, pz, 1132, 2) * 0.5);
            if (!s.dentro(px, pz) || f.borde(px, pz) < 10) continue;
            for (int y = 1; y <= alto; y++) o.bloque(px, s.y + y, pz, y == alto && azar(px, pz, 1133, 3) == 0 ? nieve() : b(azar(px + y, pz, 1134, 3) == 0 ? Blocks.GRAVEL : Blocks.COARSE_DIRT));
        }
        // una pala tan grande como la fosa
        for (int k = 1; k <= 17; k++) for (int a = 0; a <= 1; a++) hueco(o, s.x - 15 + k / 5, s.y + k + 2, s.z - 2 + a, k > 14 ? firme() : b(Blocks.DARK_OAK_WOOD));
        for (int a = -2; a <= 3; a++) hueco(o, s.x - 12, s.y + 20, s.z - 2 + a, b(Blocks.DARK_OAK_WOOD));
        // la losa, al otro lado del hoyo: no hay nada escrito
        for (int x = -4; x <= 4; x++) for (int y = 1; y <= 13; y++) for (int g = 0; g <= 1; g++) {
            if (Math.hypot(x, Math.max(0, y - 9)) > 4.6) continue;
            boolean canto = Math.abs(x) == 4 || Math.hypot(x, Math.max(0, y - 9)) > 3.7;
            hueco(o, s.x + x, s.y + y, s.z + s.largo + 1 + g, canto ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : y == 10 && g == 0 && Math.abs(x) < 3 ? negro() : b(azar(x, y, 1135, 7) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE));
        }
        // el andamio: dos caballetes, la viga y las poleas; de ellas cuelgan las sogas de la tapa
        for (int l = -1; l <= 1; l += 2) {
            for (int d = -1; d <= 1; d += 2) for (int y = 1; y <= 9; y++) o.bloque(s.x + l * 6, s.y + y, s.z + Sogas.Z + d * (3 - y / 4), b(Blocks.STRIPPED_DARK_OAK_LOG));
            for (int y = 2; y <= 8; y++) o.bloque(s.x + l * Sogas.SOGA, s.y + y, s.z + Sogas.Z, b(Blocks.CHAIN));
            o.bloque(s.x + l * Sogas.SOGA, s.y + 1, s.z + Sogas.Z, b(Blocks.CHAIN));
            o.bloque(s.x + l * 6, s.y + 8, s.z + Sogas.Z, b(Blocks.GRINDSTONE));
        }
        for (int x = -7; x <= 7; x++) hueco(o, s.x + x, s.y + 9, s.z + Sogas.Z, b(Math.abs(x) == Sogas.SOGA ? Blocks.NETHERITE_BLOCK : Blocks.DARK_OAK_LOG));
        Map<Long, BlockState> sogas = new LinkedHashMap<>();
        for (int l = -1; l <= 1; l += 2) for (int y = f.y + 4; y <= s.y; y++) sogas.put(BlockPos.asLong(s.x + l * Sogas.SOGA, y, s.z + Sogas.Z), b(Blocks.CHAIN));
        o.decorado("sogas", sogas);
    }

    /** La piel de lo que está ahí desde el principio: casi negra, con vetas. */
    private static BlockState piel(int x, int y, int z) {
        double v = Math.sin(x * 0.7 + y * 0.35) + Math.sin(z * 0.8 - y * 0.5);
        return v > 1.8 ? firme() : azar(x + y * 5, z, 1140, 7) == 0 ? b(Blocks.DEEPSLATE) : b(Blocks.BLACKSTONE);
    }

    private static boolean esPiel(BlockState q) { return q.is(Blocks.BLACKSTONE) || q.is(Blocks.DEEPSLATE) || q.equals(firme()); }

    /** Un bulto de su cuerpo, con las tres medias medidas. */
    private static void bulto(Obra o, double x, double y, double z, double rx, double ry, double rz) {
        for (int a = (int) Math.floor(x - rx); a <= x + rx; a++) for (int c = (int) Math.floor(y - ry); c <= y + ry; c++) for (int d = (int) Math.floor(z - rz); d <= z + rz; d++)
            if (Math.pow((a - x) / rx, 2) + Math.pow((c - y) / ry, 2) + Math.pow((d - z) / rz, 2) <= 1) o.bloque(a, c, d, piel(a, c, d));
    }

    private static void miembro(Obra o, double[] p, double[] q, double r0, double r1) {
        for (int k = 0; k <= 30; k++) {
            double t = k / 30.0, r = r0 + (r1 - r0) * t;
            bulto(o, p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t, p[2] + (q[2] - p[2]) * t, r, r, r);
        }
    }

    /** Dónde está hundido, medido desde el centro de la sala, y dónde apoya la punta cada ala. */
    static final int CUERPO = 19;
    static final int[] PUNTAS = {-15, -4, 7};

    /** El fondo: nueve cercos en el hielo, nueve franjas en la pared y, en medio de todo, él, hundido hasta la cintura. */
    private static void fosa(Obra o, Sala s) {
        BlockState[] franjas = {firme(), b(Registros.LONA.get()), b(Registros.CORTEZA.get()), b(Registros.CERA.get()), b(Registros.MANOS.get()), b(Registros.ORONEGRO.get()), b(Registros.TRIPA.get()), b(Blocks.CRIMSON_HYPHAE), b(Registros.OSARIO.get())};
        for (int x = -s.ancho - 2; x <= s.ancho + 2; x++) for (int z = -s.largo - 2; z <= s.largo + 2; z++) {
            int px = s.x + x, pz = s.z + z;
            double r = Math.hypot(x, z), f = s.borde(px, pz);
            if (f <= 0) {
                boolean cerco = Math.abs(r / 3.7 - Math.round(r / 3.7)) < 0.13 && r > 3;
                double g = Math.atan2(z - CUERPO, x);
                boolean grieta = Math.abs(Math.sin(g * 5 + Math.sin(r * 0.5) * 0.35)) < 0.75 / Math.max(3, Math.hypot(x, z - CUERPO));
                if (grieta) {
                    o.bloque(px, s.y, pz, transparente());
                    o.bloque(px, s.y - 1, pz, b(Blocks.SEA_LANTERN));
                } else if (cerco) o.bloque(px, s.y, pz, b(Blocks.POLISHED_DEEPSLATE));
            } else if (f <= 1.6) for (int y = 1; y < s.muro; y++) {
                int k = Math.min(8, y * 9 / s.muro);
                boolean raya = y * 9 / s.muro != (y - 1) * 9 / s.muro;
                if (raya) o.bloque(px, s.y + y, pz, b(Blocks.POLISHED_DEEPSLATE));
                else if (azar(px * 2 + y, pz + y * 7, 1142, 9) == 0) o.bloque(px, s.y + y, pz, franjas[k]);
            }
        }
        orla(o, s);
        int cx = s.x, cz = s.z + CUERPO;
        // el cuerpo: cintura, vientre, pecho, hombros, cuello y cabeza
        bulto(o, cx, s.y + 1, cz, 10, 8, 7.5);
        bulto(o, cx, s.y + 12, cz, 9, 9, 6.6);
        bulto(o, cx, s.y + 21, cz, 12.5, 9.5, 7.6);
        List<Long> brazos = new ArrayList<>();
        for (int l = -1; l <= 1; l += 2) {
            bulto(o, cx + l * 5, s.y + 23.5, cz - 4.4, 5, 4, 3.4);
            bulto(o, cx + l * 13, s.y + 26, cz, 5, 4.6, 4.8);
            double[] hombro = {cx + l * 14, s.y + 25, cz}, codo = {cx + l * 22, s.y + 13, cz - 6}, puno = {cx + l * 16, s.y + 3, cz - 15};
            miembro(o, hombro, codo, 3.8, 3);
            List<Long> libres = new ArrayList<>();
            for (int x = 9; x <= 28; x++) for (int y = 0; y <= 18; y++) for (int z = -30; z <= 4; z++) if (y == 0 || o.hay(cx + l * x, s.y + y, cz + z).isAir()) libres.add(BlockPos.asLong(cx + l * x, s.y + y, cz + z));
            miembro(o, codo, puno, 3, 2.3);
            // las manos, abiertas sobre el hielo
            bulto(o, puno[0], s.y + 1.4, puno[2] - 2, 3.4, 1.6, 3.6);
            for (int d = -2; d <= 2; d++) miembro(o, new double[] {puno[0] + d * 1.5, s.y + 1.6, puno[2] - 4}, new double[] {puno[0] + d * 2, s.y + 1, puno[2] - 8 + Math.abs(d)}, 0.9, 0.7);
            for (long p : libres) if (esPiel(o.hay(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p)))) brazos.add(p);
        }
        miembro(o, new double[] {cx, s.y + 28, cz}, new double[] {cx, s.y + 32, cz - 1}, 4, 3.4);
        // escarcha en todo lo que mira hacia arriba
        for (int x = cx - 30; x <= cx + 30; x++) for (int z = cz - 26; z <= cz + 9; z++) for (int y = s.y + 2; y <= s.y + 45; y++)
            if (s.dentro(x, z) && !o.hay(x, y, z).isAir() && o.hay(x, y + 1, z).isAir() && azar(x, z, 1143, 5) != 0) o.bloque(x, y, z, nieve());
        // al final los hunde: del codo abajo, en vez de apoyarse, atraviesan el hielo
        Map<Long, BlockState> hunde = new LinkedHashMap<>();
        for (long p : brazos) hunde.put(p, BlockPos.getY(p) == s.y ? firme() : b(Blocks.AIR));
        for (int l = -1; l <= 1; l += 2) for (int y = 1; y <= 13; y++) for (int x = 18; x <= 27; x++) for (int z = -10; z <= -1; z++) {
            double r = 2.9 - (13 - y) * 0.05;
            if (Math.hypot(x - 22.5, z + 5.5) <= r) hunde.put(BlockPos.asLong(cx + l * x, s.y + y, cz + z), piel(cx + l * x, s.y + y, cz + z));
        }
        o.decorado("brazos", hunde);
        cara(o, s, cx, s.y + 37, cz - 1);
        pecho(o, s, cx, cz);
        for (int i = 0; i < 3; i++) for (int l = -1; l <= 1; l += 2) ala(o, s, cx, cz, i, l);
        // los que bajaron antes, contra la pared
        for (int k = 0; k < 40; k++) {
            double g = k * Math.PI / 20;
            int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho - 3)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo - 3));
            if (o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, azar(k, 1, 1144, 3) == 0 ? carambano(cualquiera(x, z), 2) : helado(Direction.getNearest(-Math.cos(g), 0, -Math.sin(g)), azar(k, 2, 1145, 4)));
        }
    }

    /** Lo de arriba de la pared, hasta el campo: que no quede una raja entre la fosa y la nieve, y una cresta por la que nadie se asome a caer solo. */
    private static void orla(Obra o, Sala s) {
        Sala arriba = o.salas.get("brocal");
        for (int x = s.x - s.ancho - 9; x <= s.x + s.ancho + 9; x++) for (int z = s.z - s.largo - 9; z <= s.z + s.largo + 9; z++) {
            double f = s.borde(x, z);
            if (f < 0.5 || f > 8 || arriba.borde(x, z) < 1) continue;
            int alto = arriba.y + 2 + azar(x / 2, z / 2, 1146, 3) + (f > 3 && f < 4.8 ? 12 : 0);
            for (int y = f < 2 ? s.y + s.muro - 1 : arriba.y - 5; y <= alto; y++) hueco(o, x, y, z, y == alto ? nieve() : negro());
        }
    }

    /** Tres caras en una cabeza: de frente, la que calla; a un lado, la que llora, y al otro, la que ríe. */
    private static void cara(Obra o, Sala s, int x, int y, int z) {
        bulto(o, x, y, z, 5.6, 6.6, 5.6);
        for (int cual = 0; cual < 3; cual++) for (int a = -4; a <= 4; a++) for (int k = -5; k <= 5; k++) {
            if (Math.hypot(a / 4.2, k / 5.4) > 1) continue;
            // la cara, plana; lo hondo, a oscuras, y los ojos, con un hilo de luz
            int fuera = 6 - (Math.abs(a) > 3 || Math.abs(k) > 4 ? 1 : 0);
            boolean ojo = Math.abs(Math.abs(a) - 2) < (cual == 0 ? 2 : 1) * 0.6 && (k == 1 || cual != 1 && k == 2), nariz = a == 0 && k <= 1 && k >= -1;
            boolean boca = cual == 0 ? k == -3 && Math.abs(a) < 3 : cual == 1 ? k == -3 - Math.abs(a) / 2 && Math.abs(a) < 3 : (k == -3 + Math.abs(a) / 2 || k == -4 + Math.abs(a) / 2) && Math.abs(a) < 4;
            boolean llanto = cual == 1 && Math.abs(a) == 2 && k < 1;
            for (int h = 3; h <= fuera + (nariz ? 1 : 0); h++) {
                int px = cual == 0 ? x + a : x + (cual == 1 ? h : -h), pz = cual == 0 ? z - h : z + a;
                boolean flor = h >= fuera;
                BlockState que = ojo ? flor ? b(Blocks.AIR) : h == fuera - 1 ? cual == 0 ? negro() : b(Blocks.SEA_LANTERN) : negro() : boca ? flor ? b(Blocks.AIR) : negro() : llanto && flor ? transparente() : flor ? nieve() : firme();
                if (s.dentro(px, pz)) o.bloque(px, y + k, pz, que);
            }
        }
    }

    /** El hueco del pecho, a {@value #HUECO} bloques del hielo: dentro, una silla. Por delante, hielo claro, que se quita con «abrir pecho». */
    static final int HUECO = 15;
    private static void pecho(Obra o, Sala s, int cx, int cz) {
        Map<Long, BlockState> abre = new LinkedHashMap<>();
        for (int x = -3; x <= 3; x++) for (int y = 0; y <= 6; y++) for (int z = -10; z <= -1; z++) {
            double r = Math.hypot(x, (y - 2.6) * 0.95);
            if (r > 3.3 && !(y == 0 && Math.abs(x) < 3)) continue;
            boolean suelo = y == 0, fondo = z == -1, frente = z == -6;
            BlockState que = suelo ? b(Blocks.POLISHED_DEEPSLATE) : fondo ? x == 0 && y == 5 ? b(Blocks.SHROOMLIGHT) : negro() : frente ? transparente() : b(Blocks.AIR);
            if (suelo && z < -7) continue;
            o.bloque(cx + x, s.y + HUECO + y, cz + z, que);
            if (frente && !suelo) abre.put(BlockPos.asLong(cx + x, s.y + HUECO + y, cz + z), b(Blocks.AIR));
        }
        // las costillas, por fuera
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 4; k++) for (int a = 3; a <= 8; a++) {
            int y = s.y + HUECO - 2 + k * 3 + a / 3, z = cz - 8;
            while (z < cz && o.hay(cx + l * a, y, z).isAir()) z++;
            o.bloque(cx + l * a, y, z - 1, b(Blocks.BONE_BLOCK));
        }
        o.bloque(cx, s.y + HUECO + 1, cz - 3, Registros.SILLA.get().de(Direction.NORTH, 0));
        o.decorado("pecho", abre);
    }

    /** Un ala rota, de la espalda al hielo; con «abrir ala_N_i» (o d, la de la derecha) solo queda el muñón. La sexta ya falta. */
    private static void ala(Obra o, Sala s, int cx, int cz, int i, int l) {
        Map<Long, BlockState> cae = new LinkedHashMap<>();
        double[][] p = {{7, 24 + i * 2, 5}, {17 + i * 2, 46 - i * 3, 4 - i}, {33, 34 - i * 5, PUNTAS[i] - CUERPO + 6}, {i == 2 ? 26 : 24, 1, PUNTAS[i] - CUERPO}};
        for (int k = 0; k <= 130; k++) {
            double t = k / 130.0, u = 1 - t, x = 0, y = 0, z = 0;
            double[] w = {u * u * u, 3 * u * u * t, 3 * u * t * t, t * t * t};
            for (int q = 0; q < 4; q++) { x += w[q] * p[q][0]; y += w[q] * p[q][1]; z += w[q] * p[q][2]; }
            int px = cx + l * (int) Math.round(x), py = s.y + (int) Math.round(y), pz = cz + (int) Math.round(z);
            if (s.borde(px, pz) > -1) continue;
            int g = t < 0.55 ? 1 : 0;
            for (int a = -g; a <= g; a++) for (int c = -g; c <= g; c++) for (int d = -g; d <= g; d++) if (Math.abs(a) + Math.abs(c) + Math.abs(d) <= g + 1) pluma(o, s, cae, t, px + a, py + c, pz + d, azar(px + a, pz + d, 1150, 6) == 0 ? firme() : b(Blocks.BONE_BLOCK));
            // las que le quedan, colgando y a trozos: más largas hacia el medio
            if (t < 0.18 || t > 0.86 || k % 9 == 0) continue;
            int largo = (int) ((6 + 9 * Math.sin((t - 0.18) / 0.68 * Math.PI)) * (0.55 + 0.45 * azar(k / 9, i + l, 1151, 10) / 10.0));
            for (int q = 1; q <= largo && py - q > s.y + 5; q++) pluma(o, s, cae, t, px + (q > largo * 0.6 ? l : 0), py - q, pz, q == largo || k % 9 == 4 ? firme() : nieve());
        }
        // la que se les echó encima más arriba: aquí ya solo está el muñón
        if (i == 2 && l < 0) cae.forEach((p2, q) -> o.bloque(BlockPos.getX(p2), BlockPos.getY(p2), BlockPos.getZ(p2), q));
        else o.decorado("ala_" + i + (l > 0 ? "_i" : "_d"), cae);
    }

    private static void pluma(Obra o, Sala s, Map<Long, BlockState> cae, double t, int x, int y, int z, BlockState que) {
        if (y <= s.y || s.borde(x, z) > 0 || !o.hay(x, y, z).isAir() || !o.libreDePaso(x, s.y, z, 0)) return;
        o.bloque(x, y, z, que);
        if (t > 0.24) cae.put(BlockPos.asLong(x, y, z), b(Blocks.AIR));
    }
}
