package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.fuera;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Lo que el sexto círculo tiene en Java: sus decorados y sus mecánicas. */
final class Sexto {
    /** Cada cuánto va un nervio de la bóveda. */
    private static final int TRAMO = 8;

    private Sexto() {}

    static void apuntar() {
        Ganchos.accion("guia", Guia::new);
        Ganchos.accion("filas", Filas::new);
        Ganchos.accion("rostros", Rostros::new);
        Ganchos.adorno("sepulcral", Sexto::sepulcral);
        Ganchos.adorno("vereda", Sexto::vereda);
        Ganchos.adorno("verjado", Sexto::verjado);
        Ganchos.adorno("fachada", Sexto::fachada);
        Ganchos.adorno("nervios", Sexto::nervios);
        Ganchos.adorno("santoral", Sexto::santoral);
        Ganchos.adorno("vidrieras", Sexto::vidrieras);
        Ganchos.adorno("sepulcros_ardiendo", Sexto::sepulcros);
        Ganchos.adorno("filas", Sexto::filas);
        Ganchos.adorno("coro_de_pulpitos", Sexto::pulpitos);
        Ganchos.adorno("cajoneria", Sexto::cajoneria);
        Ganchos.adorno("lena", Sexto::lena);
        Ganchos.adorno("cubas", Sexto::cubas);
        Ganchos.adorno("estrado", Sexto::estrado);
        Presbiterio.apuntar();
    }

    static BlockState cirio(int x, int z, int tipo) { return Registros.CIRIO.get().de(Quinto.cualquiera(x, z), tipo); }

    /** Un sepulcro abierto, con el fuego dentro; {@code ancho} va por X y {@code largo} por Z, del centro al borde. */
    private static void tumba(Obra o, int x, int y, int z, int ancho, int largo) {
        for (int a = -ancho; a <= ancho; a++) for (int c = -largo; c <= largo; c++) {
            boolean borde = Math.abs(a) == ancho || Math.abs(c) == largo, esquina = Math.abs(a) == ancho && Math.abs(c) == largo;
            o.bloque(x + a, y, z + c, b(esquina ? Blocks.CHISELED_DEEPSLATE : borde ? Blocks.POLISHED_DEEPSLATE : Registros.RESCOLDO.get()));
            if (!borde) o.bloque(x + a, y + 1, z + c, b(Registros.LLAMA.get()));
        }
    }

    /** Desde el eje hasta dónde llega la bóveda a esa altura, en apuntado. */
    private static int ojiva(Sala s, int y) {
        int arranca = s.muro / 2;
        if (y <= arranca) return s.ancho;
        double k = (y - arranca) / (double) (s.muro - arranca);
        return (int) Math.round(s.ancho * (1 - k * k));
    }

    // --- Fuera ----------------------------------------------------------------------------------------

    /** Un llano de ceniza sin fin, por debajo del camino: sepulcros en hilera, púlpitos y arcos rotos. */
    private static void sepulcral(Obra o, Sala s) {
        int r = 44, y = s.y - 6;
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            if (Math.hypot(Math.max(0, Math.abs(x - s.x) - s.ancho), Math.max(0, Math.abs(z - s.z) - s.largo)) > r || !fuera(o, x, z, 1)) continue;
            int n = azar(x, z, 400, 9);
            o.bloque(x, y, z, b(n < 4 ? Blocks.TUFF : n < 7 ? Blocks.COBBLED_DEEPSLATE : Blocks.GRAVEL));
        }
        for (int x = s.x - s.ancho - r + 6; x <= s.x + s.ancho + r - 6; x += 8) for (int z = s.z - s.largo - r + 6; z <= s.z + s.largo + r - 6; z += 9) {
            int px = x + azar(x, z, 401, 3) - 1, que = azar(x, z, 402, 12);
            if (!fuera(o, px, z, 5) || o.hay(px, y, z).isAir()) continue;
            if (que < 8) tumba(o, px, y + 1, z, 1, 2);
            else if (que < 10) {
                for (int h = 1; h <= 3; h++) o.bloque(px, y + h, z, b(Blocks.POLISHED_BASALT));
                o.bloque(px, y + 4, z, Registros.PULPITO.get().de(Quinto.cualquiera(px, z), 1));
            } else arco(o, px, y + 1, z, 9 + azar(z, px, 403, 12));
        }
    }

    /** Un arco apuntado al que le falta un trozo. */
    private static void arco(Obra o, int x, int y, int z, int alto) {
        for (int k = 0; k <= alto; k++) {
            double t = k / (double) alto;
            int a = (int) Math.round(4 * (t < 0.5 ? 1 : 1 - (t - 0.5) * (t - 0.5) * 4));
            o.bloque(x - a, y + k, z, b(Blocks.DEEPSLATE_BRICKS));
            if (k < alto * 0.75) o.bloque(x + a, y + k, z, b(k % 5 == 4 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS));
        }
    }

    /** El camino enlosado que lleva a la escalinata, con cirios a los lados. */
    private static void vereda(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -3; x <= 3; x++)
            if (s.dentro(s.x + x, s.z + z)) o.bloque(s.x + x, s.y, s.z + z, b(Math.abs(x) == 3 ? Blocks.POLISHED_BLACKSTONE : azar(x, z, 404, 4) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES));
        for (int z = -s.largo + 5; z <= s.largo - 3; z += 6) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 5;
            if (!o.libre(s, x, s.z + z, 0)) continue;
            o.bloque(x, s.y + 1, s.z + z, b(Blocks.POLISHED_TUFF));
            o.bloque(x, s.y + 2, s.z + z, cirio(x, z, Math.floorMod(z, 4) == 0 ? 0 : 1));
        }
    }

    /** Verja de hierro en el borde de la explanada. */
    private static void verjado(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            if (!s.dentro(x, z) || s.dentro(x + 1, z) && s.dentro(x - 1, z) && s.dentro(x, z + 1) && s.dentro(x, z - 1)) continue;
            if (enCamino(o, x, z)) continue;
            boolean poste = Math.floorMod(x + z, 5) == 0;
            for (int y = 1; y <= 2; y++) o.bloque(x, s.y + y, z, b(poste ? Blocks.DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICK_WALL));
            if (poste) o.bloque(x, s.y + 3, z, b(Blocks.DEEPSLATE_BRICK_WALL));
        }
    }

    private static boolean enCamino(Obra o, int x, int z) {
        for (Union u : o.uniones) if (u.tipo != Union.Tipo.CAIDA && u.cerca(x, z)[0] <= u.mitad()) return true;
        return false;
    }

    /** Lo que se ve desde la explanada: dos torres con ascuas dentro, un gablete y un rosetón encendido. */
    private static void fachada(Obra o, Sala s) {
        int z0 = s.z - s.largo - 2;
        Tema t = s.tema;
        for (int l = -1; l <= 1; l += 2) for (int x = 11; x <= 20; x++) for (int c = 0; c <= 8; c++) for (int y = -14; y <= 46; y++) {
            int px = s.x + l * x, pz = z0 - c;
            boolean cara = x == 11 || x == 20 || c == 0 || c == 8;
            int mengua = Math.max(0, y - 34) / 2;
            if (y > 34 && (x < 11 + mengua || x > 20 - mengua || c < mengua || c > 8 - mengua)) continue;
            boolean borde = y > 34 ? true : cara, ventana = y > 12 && y < 30 && Math.floorMod(y, 9) < 6 && (x == 15 || x == 16) && c == 8;
            if (borde) o.bloque(px, s.y + y, pz, ventana ? b(Blocks.ORANGE_STAINED_GLASS) : t.en(Tema.Rol.MURO, px, s.y + y, pz));
            if (ventana) o.bloque(px, s.y + y, pz + 1, b(Blocks.SHROOMLIGHT));
        }
        roseton(o, s, z0, 1);
    }

    /** Un gablete con su rosetón, encendido por el lado de la sala. */
    static void roseton(Obra o, Sala s, int z0, int dentro) {
        Tema t = s.tema;
        for (int x = -10; x <= 10; x++) for (int y = 9; y <= 38 - Math.abs(x); y++) {
            double d = Math.hypot(x, y - 18);
            if (d > 7.2) o.bloque(s.x + x, s.y + y, z0, t.en(Tema.Rol.MURO, s.x + x, s.y + y, z0));
            else {
                boolean radio = d > 6.2 || x == 0 || y == 18 || Math.abs(x) == Math.abs(y - 18);
                o.bloque(s.x + x, s.y + y, z0, b(radio ? Blocks.POLISHED_BLACKSTONE : d < 3 ? Blocks.YELLOW_STAINED_GLASS : Blocks.RED_STAINED_GLASS));
                o.bloque(s.x + x, s.y + y, z0 + dentro, b(Blocks.SHROOMLIGHT));
            }
        }
    }

    // --- Bajo la bóveda ---------------------------------------------------------------------------------

    /** Pilares arrimados al muro que suben, se cierran en ojiva y se juntan en la clave, con una lámpara colgando. */
    private static void nervios(Obra o, Sala s) {
        BlockState nervio = b(Blocks.POLISHED_BASALT), clave = b(Blocks.CHISELED_DEEPSLATE);
        for (int z = s.z - s.largo + 4; z <= s.z + s.largo - 3; z += TRAMO) {
            for (int l = -1; l <= 1; l += 2) {
                int antes = s.ancho;
                for (int y = 1; y <= s.muro; y++) {
                    int a = ojiva(s, y);
                    for (int x = Math.min(a, antes); x <= Math.max(a, antes); x++) {
                        int px = s.x + l * x;
                        if (y < 8 && (!o.libreDePaso(px, s.y, z, 1) || !o.hay(px, s.y + y, z).isAir())) continue;
                        o.bloque(px, s.y + y, z, nervio);
                        if (y > s.muro / 2 && x > 0) hueco(o, px, s.y + y, z + 1, b(Blocks.DEEPSLATE_BRICK_WALL));
                    }
                    antes = a;
                }
                int px = s.x + l * (s.ancho - 1);
                if (o.libre(s, s.x + l * (s.ancho - 2), z, 0) && o.hay(px, s.y + 1, z).isAir()) o.bloque(px, s.y + 1, z, cirio(px, z, azar(px, z, 405, 3)));
            }
            o.bloque(s.x, s.y + s.muro, z, clave);
            int largo = 4 + azar(z, s.x, 406, 5);
            for (int k = 1; k <= largo; k++) o.bloque(s.x, s.y + s.muro - k, z, k == largo ? colgado() : b(Blocks.CHAIN));
        }
    }

    /** Vidrieras altas entre nervio y nervio, encendidas por detrás. */
    private static void vidrieras(Obra o, Sala s) {
        Block[] tinta = {Blocks.RED_STAINED_GLASS, Blocks.ORANGE_STAINED_GLASS, Blocks.PURPLE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS};
        arrimados(o, s, (p, d) -> {
            if (d.getAxis() != Direction.Axis.X) return;
            int a = Math.floorMod(p.getZ() - (s.z - s.largo + 4), TRAMO);
            if (a < 2 || a > 6) return;
            int cima = s.muro / 2 + 3 - Math.abs(a - 4) * 2;
            for (int y = 5; y <= cima; y++) {
                int x = p.getX() + d.getStepX();
                boolean plomo = a == 2 || a == 6 || y == 5 || Math.floorMod(y, 4) == 0;
                // una figura sin cara en cada una
                boolean santo = a == 4 && y > 6 && y < cima - 2 || Math.abs(a - 4) == 1 && y > 6 && y < cima - 5;
                o.bloque(x, s.y + y, p.getZ(), b(plomo ? Blocks.BLACK_STAINED_GLASS : santo ? Blocks.WHITE_STAINED_GLASS : tinta[Tema.azar(p.getZ(), y / 3, x, 407, tinta.length)]));
                o.bloque(x + d.getStepX(), s.y + y, p.getZ(), b(plomo ? Blocks.DEEPSLATE_BRICKS : Blocks.SHROOMLIGHT));
            }
        });
    }

    /** Dos filas de estatuas en peanas, a los lados del paso. */
    private static void santoral(Obra o, Sala s) {
        alfombra(o, s, b(Blocks.POLISHED_BLACKSTONE), b(Blocks.GRAY_GLAZED_TERRACOTTA));
        for (int z = -s.largo + 3; z <= s.largo - 3; z += 4) for (int l = -1; l <= 1; l += 2) for (int fila = 0; fila < 2; fila++) {
            int x = s.x + l * (6 + fila * 6), pz = s.z + z + fila * 2;
            if (!o.libre(s, x, pz, 0)) continue;
            o.bloque(x, s.y + 1, pz, b(Blocks.CHISELED_DEEPSLATE));
            o.bloque(x, s.y + 2, pz, Registros.ESTATUA.get().de(l > 0 ? Direction.WEST : Direction.EAST, azar(x, pz, 408, 4)));
            if (fila == 0 && o.libre(s, x + l * 2, pz, 0)) o.bloque(x + l * 2, s.y + 1, pz, cirio(x, pz, 1));
        }
    }

    static void alfombra(Obra o, Sala s, BlockState orla, BlockState centro) {
        for (int z = s.z - s.largo; z <= s.z + s.largo; z++) for (int x = -3; x <= 3; x++)
            if (s.dentro(s.x + x, z) && !o.hay(s.x + x, s.y, z).is(Registros.LOSA.get())) o.bloque(s.x + x, s.y, z, Math.abs(x) == 3 ? orla : x == 0 ? centro : b(Blocks.POLISHED_DEEPSLATE));
    }

    /** Sepulcros alineados que arden, con la tapa corrida al lado, y quien espera de rodillas. */
    private static void sepulcros(Obra o, Sala s) {
        alfombra(o, s, b(Blocks.POLISHED_BLACKSTONE), b(Blocks.CHISELED_DEEPSLATE));
        for (int z = -s.largo + 6; z <= s.largo - 5; z += TRAMO) for (int l = -1; l <= 1; l += 2) for (int x = 7; x <= s.ancho - 4; x += 7) {
            int px = s.x + l * x, pz = s.z + z;
            if (!o.libre(s, px, pz, 3)) continue;
            tumba(o, px, s.y + 1, pz, 1, 2);
            for (int c = -2; c <= 1; c++) o.bloque(px + l * 2, s.y + 1, pz + c, b(Blocks.POLISHED_BLACKSTONE_SLAB));
            if (azar(px, pz, 409, 2) == 0) {
                o.bloque(px, s.y + 1, pz - 3, Registros.PULPITO.get().de(Direction.SOUTH, 3));
                hueco(o, px, s.y + 1, pz - 4, Registros.ANIMA.get().de(Direction.SOUTH, 2));
            }
        }
    }

    /** Rejillas de rescoldo de lado a lado y, entre ellas, sepulcros atravesados. */
    private static void filas(Obra o, Sala s) {
        int[] f = Filas.filas(s);
        for (int i = 0; i < f.length; i++) for (int x = s.x - s.ancho + 1; x < s.x + s.ancho; x++) for (int z = -1; z <= 1; z++) o.bloque(x, s.y, s.z + f[i] + z, b(Registros.RESCOLDO.get()));
        for (int i = 0; i < f.length - 1; i++) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * (i % 2 == 0 ? 8 : 15), z = s.z + f[i] + 4;
            if (!o.libreDePaso(x, s.y, z, 3)) continue;
            tumba(o, x, s.y + 1, z, 2, 1);
            for (int a = -1; a <= 1; a += 2) hueco(o, x + a * 4, s.y + 1, z, cirio(x + a, z, 1));
        }
    }

    /** Una rueda de púlpitos que predican a la vez y, en medio, el que lleva la voz. */
    private static void pulpitos(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            if (s.dentro(s.x + x, s.z + z) && (Math.abs(d - 5) < 0.5 || Math.abs(d - 10) < 0.5) && o.hay(s.x + x, s.y + 1, s.z + z).isAir()) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.POLISHED_BLACKSTONE));
        }
        for (int i = 0; i < 16; i++) {
            double g = i * Math.PI / 8;
            int r = i % 2 == 0 ? 13 : 10, x = s.x + (int) Math.round(Math.cos(g) * r), z = s.z + (int) Math.round(Math.sin(g) * r);
            if (!o.libre(s, x, z, 0)) continue;
            Direction d = Direction.getNearest(s.x - x, 0, s.z - z);
            int alto = i % 2 == 0 ? 3 : 1;
            for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, z, b(y == alto ? Blocks.CHISELED_DEEPSLATE : Blocks.DARK_OAK_LOG));
            o.bloque(x, s.y + alto + 1, z, Registros.PULPITO.get().de(d, i % 4 == 0 ? 0 : 1));
            Direction lado = d.getClockWise();
            for (int k = -1; k <= 1; k += 2) if (o.libreDePaso(x + lado.getStepX() * k, s.y, z + lado.getStepZ() * k, 0)) hueco(o, x + lado.getStepX() * k, s.y + 1, z + lado.getStepZ() * k, cirio(x + k, z, i % 2));
        }
        // el de en medio, que habla sin nadie dentro
        for (int x = -1; x <= 1; x++) for (int z = 2; z <= 4; z++) o.bloque(s.x + x, s.y + 1, s.z + z, b(x == 0 && z == 2 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE));
        o.bloque(s.x, s.y + 2, s.z + 2, Registros.PULPITO.get().de(Direction.NORTH, 0));
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l, s.y + 2, s.z + 3, cirio(l, 2, 0));
        for (int i = 0; i < 9; i++) {
            double g = i * Math.PI * 2 / 9;
            int x = s.x + (int) Math.round(Math.cos(g) * 7), z = s.z + (int) Math.round(Math.sin(g) * 7), largo = 5 + i % 3 * 2;
            for (int k = 0; k <= largo; k++) hueco(o, x, s.y + s.muro - k, z, k == largo ? colgado() : b(Blocks.CHAIN));
        }
    }

    // --- La sacristía y los bajos -----------------------------------------------------------------------------

    /** Cajoneras hasta media pared, casullas colgadas, un facistol y, en medio, el arcón. */
    private static void cajoneria(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) return;
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            for (int y = 1; y <= 2; y++) o.bloque(p.getX(), s.y + y, p.getZ(), b(Registros.CAJONES.get()));
            int q = Math.floorMod(a, 6);
            if (q == 0) o.bloque(p.getX(), s.y + 3, p.getZ(), cirio(p.getX(), p.getZ(), 1));
            else if (q == 3) o.bloque(p.getX(), s.y + 3, p.getZ(), b(Registros.PAPELES.get()));
            else if (q > 3) for (int y = 5; y <= 6; y++) o.bloque(p.getX(), s.y + y, p.getZ(), Registros.CORTINA.get().de(d.getOpposite(), q == 4 ? 0 : 3));
        });
        for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y + 1, s.z + 6, b(x == 0 ? Blocks.BARREL : Registros.CAJONES.get()));
        o.bloque(s.x, s.y + 2, s.z + 6, b(Registros.PAPELES.get()));
        for (int l = -1; l <= 1; l += 2) {
            // las cadenas que bajan del techo hasta él
            for (int y = 2; y <= s.muro; y++) o.bloque(s.x + l * 2, s.y + y, s.z + 6, b(Blocks.CHAIN));
            for (int z = -4; z <= 0; z += 4) if (o.libre(s, s.x + l * 6, s.z + z, 0)) o.bloque(s.x + l * 6, s.y + 1, s.z + z, Registros.PULPITO.get().de(l > 0 ? Direction.WEST : Direction.EAST, z == 0 ? 3 : 2));
        }
        for (int x = -8; x <= 8; x += 8) for (int k = 0; k <= 2; k++) o.bloque(s.x + x, s.y + s.muro - k, s.z - 2, k == 2 ? colgado() : b(Blocks.CHAIN));
    }

    /** Pilas de leña contra los muros, y hatos preparados para la hoguera. */
    private static void lena(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 1) || !o.hay(p.getX(), s.y + 1, p.getZ()).isAir()) return;
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX(), alto = 2 + azar(Math.floorDiv(a, 3), d.ordinal(), 410, 3);
            for (int y = 1; y <= alto; y++) o.bloque(p.getX(), s.y + y, p.getZ(), b(Blocks.SPRUCE_LOG).setValue(BlockStateProperties.AXIS, d.getAxis()));
        });
        for (int i = 0; i < 12; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 411, s.ancho * 2), z = s.z - s.largo + azar(s.x, i, 412, s.largo * 2);
            if (!o.libre(s, x, z, 1)) continue;
            for (int y = 1; y <= 4; y++) o.bloque(x, s.y + y, z, b(y == 4 ? Blocks.DARK_OAK_FENCE : Blocks.STRIPPED_DARK_OAK_LOG));
            for (Direction d : Direction.Plane.HORIZONTAL) o.bloque(x + d.getStepX(), s.y + 1, z + d.getStepZ(), b(Blocks.SPRUCE_LOG).setValue(BlockStateProperties.AXIS, d.getClockWise().getAxis()));
        }
    }

    // --- La cera -------------------------------------------------------------------------------------------------

    /** Cubas de cera caliente, los moldes con alguien dentro, velas del tamaño de una columna y goterones del techo. */
    private static void cubas(Obra o, Sala s) {
        for (int x = -s.ancho + 1; x < s.ancho; x++) for (int z = -s.largo + 1; z < s.largo; z++) {
            double m = Math.sin((s.x + x) * 0.33) + Math.sin((s.z + z) * 0.27 + 1);
            if (m > 1.05 && Math.abs(x) > 2 && o.hay(s.x + x, s.y + 1, s.z + z).isAir()) o.bloque(s.x + x, s.y, s.z + z, b(Registros.CERABLANDA.get()));
            int q = azar(s.x + x, s.z + z, 413, 30), techo = s.y + s.muro - (s.borde(s.x + x, s.z + z) < -3 ? 0 : 1);
            if (q == 0) for (int k = 0; k <= 1 + azar(x, z, 414, 4); k++) hueco(o, s.x + x, techo - k, s.z + z, b(k < 2 ? Registros.CERA.get() : Blocks.SANDSTONE_WALL));
        }
        for (int l = -1; l <= 1; l += 2) {
            // el marco del molde, justo detrás de donde se golpea; la tapa es una compuerta
            int mx = s.x + l * 13, mz = s.z + (l > 0 ? -2 : 8);
            for (int y = 1; y <= 6; y++) for (int a = -2; a <= 2; a++) {
                boolean marco = Math.abs(a) == 2 && y < 6 || y == 5 || y == 6 && Math.abs(a) < 2;
                if (marco) o.bloque(mx + a, s.y + y, mz, b(Math.abs(a) == 2 ? Blocks.STRIPPED_DARK_OAK_LOG : Registros.CERA.get()));
                // por detrás se trasluce la lumbre: cuando se rompe, alumbra a quien había dentro
                if (y < 6) o.bloque(mx + a, s.y + y, mz + 1, b(Math.abs(a) < 2 && y < 5 ? Blocks.OCHRE_FROGLIGHT : Registros.CERA.get()));
            }
            // la cuba
            int cx = s.x + l * 13, cz = s.z + (l > 0 ? 12 : -13);
            for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) {
                double d = Math.hypot(a, c);
                if (d > 3.4 || !o.libreDePaso(cx + a, s.y, cz + c, 0)) continue;
                for (int y = 1; y <= 3; y++) o.bloque(cx + a, s.y + y, cz + c, b(d > 2.4 ? Blocks.COPPER_BLOCK : y == 3 ? Registros.CERABLANDA.get() : Registros.CERA.get()));
            }
            for (int y = 4; y <= s.muro; y++) o.bloque(cx, s.y + y, cz, b(y < 7 ? Registros.CERA.get() : Blocks.CHAIN));
        }
        for (int i = 0; i < 6; i++) velon(o, s, s.x + (i % 2 == 0 ? 17 : -17), s.z - 17 + i / 2 * 16, 6 + i * 5 % 7);
    }

    private static void velon(Obra o, Sala s, int x, int z, int alto) {
        if (!o.libreDePaso(x, s.y, z, 2) || s.borde(x, z) > -2) return;
        for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) {
            int h = alto - azar(x + a, z + c, 415, 3) - (a != 0 && c != 0 ? 2 : 0);
            for (int y = 1; y <= h; y++) o.bloque(x + a, s.y + y, z + c, b(Registros.CERA.get()));
        }
        for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, z, b(y == alto ? Blocks.SHROOMLIGHT : Registros.CERA.get()));
        o.bloque(x, s.y + alto + 1, z, b(Registros.LLAMA.get()));
    }

    /** El sitial de quien juzga, al fondo; un anillo de velones y los que asistieron, hechos de cera. */
    private static void estrado(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            if (s.dentro(s.x + x, s.z + z) && (Math.abs(d - 9) < 0.6 || d < 9 && (x == 0 || z == 0) || Math.abs(d - 16) < 0.6)) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.POLISHED_BLACKSTONE));
        }
        int fz = s.z + s.largo - 5;
        for (int x = -6; x <= 6; x++) for (int z = 0; z <= 3; z++) for (int y = 1; y <= 6; y++) {
            boolean frente = z == 0;
            o.bloque(s.x + x, s.y + y, fz + z, b(y == 6 ? Blocks.DARK_OAK_SLAB : frente && Math.floorMod(x, 3) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
        }
        // tres respaldos altos, el del medio vacío y con la cera escurriendo
        for (int k = -1; k <= 1; k++) for (int x = -1; x <= 1; x++) for (int y = 6; y <= (k == 0 ? 14 : 11) - Math.abs(x); y++)
            o.bloque(s.x + k * 4 + x, s.y + y, fz + 3, b(k == 0 && azar(x, y, 416, 3) == 0 ? Registros.CERA.get() : Blocks.STRIPPED_DARK_OAK_WOOD));
        for (int k = -1; k <= 1; k += 2) o.bloque(s.x + k * 4, s.y + 6, fz + 1, Registros.PULPITO.get().de(Direction.NORTH, 1));
        for (int i = 0; i < 18; i++) {
            double g = (i + 0.5) * Math.PI / 9;
            int x = s.x + (int) Math.round(Math.cos(g) * 19), z = s.z + (int) Math.round(Math.sin(g) * 19);
            if (z > fz - 3 || !o.libreDePaso(x, s.y, z, 1)) continue;
            if (i % 3 == 0) velon(o, s, x, z, 7 + i % 4);
            else {
                o.bloque(x, s.y + 1, z, b(Registros.CERA.get()));
                o.bloque(x, s.y + 2, z, i % 3 == 1 ? Registros.ESTATUA.get().de(Direction.getNearest(s.x - x, 0, s.z - z), i % 4) : cirio(x, z, 1));
            }
        }
        for (int i = 0; i < 12; i++) {
            double g = i * Math.PI / 6;
            int x = s.x + (int) Math.round(Math.cos(g) * 9), z = s.z + (int) Math.round(Math.sin(g) * 9), largo = 7 + i % 3;
            for (int k = 0; k <= largo; k++) hueco(o, x, s.y + s.muro - k, z, k == largo ? colgado() : b(Blocks.CHAIN));
        }
    }
}
