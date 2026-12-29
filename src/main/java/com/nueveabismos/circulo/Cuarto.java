package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.caja;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;
import static com.nueveabismos.circulo.Tercero.lejos;

import com.nueveabismos.Registros;
import com.nueveabismos.juego.Estampa;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.neoforged.neoforge.registries.DeferredBlock;

/** ALTO: destripa la historia. Lo que el cuarto círculo tiene en Java: sus decorados y sus mecánicas. */
final class Cuarto {
    private Cuarto() {}

    static void apuntar() {
        EscenasCuarto.apuntar();
        Ganchos.accion("tren", Tren::new);
        Ganchos.accion("acarreo", Acarreo::new);
        Ganchos.adorno("via", Tren::via);
        Ganchos.adorno("ciudad", Cuarto::ciudad);
        Ganchos.adorno("muelle", Cuarto::muelle);
        Ganchos.adorno("mostradores", Cuarto::mostradores);
        Ganchos.adorno("pesa", Cuarto::pesa);
        Ganchos.adorno("estanterias", Cuarto::estanterias);
        Ganchos.adorno("jaulas", Cuarto::jaulas);
        Ganchos.adorno("puestos", Cuarto::puestos);
        Ganchos.adorno("tendales", Cuarto::tendales);
        Ganchos.adorno("gradas", Cuarto::gradas);
        Ganchos.adorno("mano", Cuarto::mano);
        Ganchos.adorno("tejado", Cuarto::tejado);
        Ganchos.adorno("castillete", Cuarto::castillete);
        Ganchos.adorno("fragua", Cuarto::fragua);
        Ganchos.adorno("entibado", Cuarto::entibado);
        Ganchos.adorno("carriles", Cuarto::carriles);
        Ganchos.adorno("grua_mina", Cuarto::grua);
        Ganchos.adorno("filon", Cuarto::filon);
        Ganchos.adorno("calderilla", Cuarto::calderilla);
        Hondura.apuntar();
    }

    static BlockState estampa(DeferredBlock<Estampa> e, Direction d, int tipo) { return e.get().de(d, tipo); }
    static Direction cualquiera(int x, int z) { return Direction.from2DDataValue(azar(x, z, 210, 4)); }
    static BlockState oro(int x, int y, int z) {
        int t = Tema.azar(x, y, z, 211, 9);
        return b(t < 5 ? Blocks.GOLD_BLOCK : t < 8 ? Blocks.RAW_GOLD_BLOCK : Blocks.GILDED_BLACKSTONE);
    }
    /** Suelo entero, sin nada encima y donde no estorba. */
    static boolean sitio(Obra o, Sala s, int x, int z, int radio) {
        return s.borde(x, z) <= -1 && Lienzo.alto(o.hay(x, s.y, z)) == 1 && o.hay(x, s.y + 1, z).isAir() && o.libreDePaso(x, s.y, z, radio);
    }

    // --- La ciudad ------------------------------------------------------------------------------------

    /** Torres de oro negro hundidas en lo hondo, con ventanas, tejados dorados y pasarelas entre ellas. */
    private static void ciudad(Obra o, Sala s) {
        int puestas = 0, antesX = 0, antesZ = 0, antesY = 0;
        for (int i = 0; i < 90 && puestas < 10; i++) {
            double giro = i * 2.4 + azar(s.x, s.z, 212, 6), lejos = Math.max(s.ancho, s.largo) * 0.7 + 16 + azar(s.z + i, s.x, 213, 26);
            int x = s.x + (int) (Math.cos(giro) * lejos), z = s.z + (int) (Math.sin(giro) * lejos), r = 4 + azar(x, z, 214, 4);
            if (!Segundo.fuera(o, x, z, r + 4) || !o.hay(x, s.y - 8, z).isAir() || !o.hay(x + r, s.y - 8, z + r).isAir() || !o.hay(x - r, s.y - 8, z - r).isAir()) continue;
            puestas++;
            int cima = s.y + 7 + azar(x, z, 215, 22), pie = s.y - 24;
            for (int y = pie; y <= cima; y++) for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
                boolean muro = Math.abs(a) == r || Math.abs(c) == r, esquina = Math.abs(a) == r && Math.abs(c) == r;
                if (!muro && y != cima) continue;
                int piso = Math.floorMod(y - pie, 6), hueco = Math.floorMod(a + c, 3);
                boolean ventana = !esquina && hueco == 0 && (piso == 2 || piso == 3);
                boolean encendida = Tema.azar(x + a, (y - pie) / 6, z + c, 216, 5) < 2;
                BlockState m = esquina ? b(Blocks.POLISHED_BLACKSTONE) : ventana ? b(encendida ? piso == 2 ? Blocks.SHROOMLIGHT : Blocks.OCHRE_FROGLIGHT : Blocks.BLACK_CONCRETE)
                        : piso == 0 ? b(Blocks.GILDED_BLACKSTONE) : b(Tema.azar(x + a, y, z + c, 217, 5) == 0 ? Registros.ORONEGRO.get() : Blocks.POLISHED_BLACKSTONE_BRICKS);
                o.bloque(x + a, y, z + c, m);
            }
            // tejado de cuatro aguas o cúpula, siempre de oro
            boolean cupula = azar(x, z, 218, 3) == 0;
            for (int k = 0; k <= r; k++) {
                double g = cupula ? r * Math.sqrt(1 - k * k / (double) (r * r + 1)) : r - k;
                for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
                    double d = cupula ? Math.hypot(a, c) : Math.max(Math.abs(a), Math.abs(c));
                    if (d <= g + 0.3 && d > g - 1.4) o.bloque(x + a, cima + 1 + k, z + c, oro(x + a, cima + k, z + c));
                }
            }
            for (int k = 0; k < 4; k++) o.bloque(x, cima + r + 2 + k, z, b(k == 3 ? Blocks.SHROOMLIGHT : Blocks.POLISHED_BLACKSTONE_WALL));
            // cadenas de torre a torre
            if (puestas > 1) {
                int n = (int) Math.hypot(x - antesX, z - antesZ);
                if (n < 46) for (int k = 0; k <= n; k++) {
                    double q = k / (double) n;
                    int cx = (int) Math.round(antesX + (x - antesX) * q), cz = (int) Math.round(antesZ + (z - antesZ) * q), cy = (int) Math.round(antesY + (cima - antesY) * q - Math.sin(Math.PI * q) * 6);
                    if (o.hay(cx, cy, cz).isAir()) lejos(o, cx, cy, cz, b(k % 7 == 3 ? Blocks.OCHRE_FROGLIGHT : Blocks.DARK_OAK_FENCE));
                }
            }
            antesX = x;
            antesZ = z;
            antesY = cima;
        }
    }

    /** Monedas por los rincones, más cuanto más cerca del muro, y alguna suelta por el camino. */
    private static void calderilla(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > -0.5 || Lienzo.alto(o.hay(x, s.y, z)) != 1 || !o.hay(x, s.y + 1, z).isAir()) continue;
            double m = Math.sin(x * 0.5 + s.z) + Math.sin(z * 0.43 + s.x) + Math.sin((x - z) * 0.27);
            if (m > 0.9 && f > -3 && o.libreDePaso(x, s.y, z, 1)) o.bloque(x, s.y + 1, z, estampa(Registros.MONEDAS, cualquiera(x, z), f > -1.6 && m > 1.6 ? 2 : m > 1.3 ? 1 : 0));
            else if (azar(x, z, 219, 26) == 0 && !o.hay(x, s.y, z).is(Registros.LOSA.get())) o.bloque(x, s.y + 1, z, estampa(Registros.MONEDAS, cualquiera(x, z), 0));
        }
    }

    // --- La aduana ------------------------------------------------------------------------------------

    /** El embarcadero: norays con cadenas, faroles, los que esperan turno y la barcaza que acaba de dejarlos. */
    private static void muelle(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * s.ancho, pz = s.z + z;
            if (!o.hay(x, s.y, pz).isAir()) {
                boolean noray = Math.floorMod(z, 6) == 0;
                o.bloque(x, s.y + 1, pz, b(noray ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_WALL));
                if (noray) {
                    o.bloque(x, s.y + 2, pz, b(Math.floorMod(z, 12) == 0 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE_WALL));
                    o.bloque(x, s.y + 3, pz, b(Math.floorMod(z, 12) == 0 ? Blocks.SHROOMLIGHT : Blocks.AIR));
                }
            }
            // pilotes
            if (Math.floorMod(z, 8) == 4) for (int y = 4; y <= 26; y++) o.bloque(x - l, s.y - y, pz, b(y % 7 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BASALT));
        }
        for (int x = -s.ancho; x <= s.ancho; x++) if (!o.hay(s.x + x, s.y, s.z - s.largo).isAir()) o.bloque(s.x + x, s.y + 1, s.z - s.largo, b(Blocks.POLISHED_BLACKSTONE_WALL));
        // la raya de oro del suelo, que se sigue sola
        for (int z = -s.largo; z <= s.largo; z++) for (int l = -3; l <= 3; l += 6) if (z % 5 != 0) o.bloque(s.x + l, s.y, s.z + z, b(Blocks.GILDED_BLACKSTONE));
        // la fila de los que declaran, entre cordones, y sus bultos
        for (int z = -14; z <= 20; z += 2) {
            int x = s.x + 7 + azar(z, 0, 220, 2), pz = s.z + z;
            if (sitio(o, s, x, pz, 1)) o.bloque(x, s.y + 1, pz, estampa(Registros.ANIMA, Direction.SOUTH, z % 4 == 0 ? 3 : azar(z, 1, 221, 3)));
            if (z % 6 == 0 && sitio(o, s, s.x + 10, pz, 1)) o.bloque(s.x + 10, s.y + 1, pz, estampa(Registros.GENERO, Direction.WEST, 2));
            if (z % 4 == 0 && sitio(o, s, s.x + 5, pz, 0)) o.bloque(s.x + 5, s.y + 1, pz, b(Blocks.POLISHED_BLACKSTONE_WALL));
        }
        barcaza(o, s.x - s.ancho - 7, s.y - 1, s.z - 2);
        barcaza(o, s.x + s.ancho + 8, s.y - 2, s.z + 9);
        // el río: abajo, muy abajo, corre lo que han fundido
        for (int x = s.x - 58; x <= s.x + 58; x++) for (int z = s.z - 40; z <= s.z + 46; z++)
            if (Math.abs(x - s.x + Math.sin(z * 0.09) * 6) < 48 && o.hay(x, s.y - 25, z).isAir()) o.bloque(x, s.y - 25, z, b(Registros.COLADA.get()));
    }

    private static void barcaza(Obra o, int cx, int cy, int cz) {
        for (int z = -9; z <= 9; z++) {
            int r = Math.abs(z) > 7 ? 1 : Math.abs(z) > 5 ? 2 : 3;
            for (int x = -r; x <= r; x++) {
                lejos(o, cx + x, cy, cz + z, b(Blocks.DARK_OAK_PLANKS));
                if (Math.abs(x) == r || Math.abs(z) == 9) for (int y = 1; y <= (Math.abs(z) > 6 ? 3 : 1); y++) lejos(o, cx + x, cy + y, cz + z, b(y == 3 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_DARK_OAK_WOOD));
                else if (z % 2 == 0 && azar(cx + x, cz + z, 224, 3) > 0) lejos(o, cx + x, cy + 1, cz + z, estampa(Registros.ANIMA, Direction.EAST, azar(x, z, 225, 3)));
            }
        }
        for (int y = 1; y <= 11; y++) lejos(o, cx, cy + y, cz, b(Blocks.STRIPPED_DARK_OAK_LOG));
        for (int y = 4; y <= 10; y++) for (int z = -5; z <= 5; z++) if (Math.abs(z) <= 5 - (y - 4) / 3 && Tema.azar(cx, y, z, 226, 9) > 0) lejos(o, cx + 1, cy + y, cz + z, b(Math.floorMod(z, 4) < 2 ? Blocks.PURPLE_WOOL : Blocks.YELLOW_TERRACOTTA));
    }

    /** Ventanillas a los dos lados, con su género incautado, su vela y el escribiente que falta; por el medio se pasa. */
    private static void mostradores(Obra o, Sala s) {
        for (int z = -s.largo + 5; z <= 6; z += 7) for (int l = -1; l <= 1; l += 2) {
            for (int k = 0; k < 6; k++) {
                int x = s.x + l * 11, pz = s.z + z + k;
                if (!o.libreDePaso(x, s.y, pz, 1)) continue;
                boolean poste = k == 0 || k == 5;
                o.bloque(x, s.y + 1, pz, b(poste ? Blocks.POLISHED_BLACKSTONE : Registros.ORONEGRO.get()));
                if (poste) {
                    for (int y = 2; y <= 4; y++) o.bloque(x, s.y + y, pz, b(y == 4 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE_WALL));
                    continue;
                }
                o.bloque(x, s.y + 4, pz, b(Blocks.GILDED_BLACKSTONE));
                int q = azar(x, pz, 227, 6);
                if (q < 3) o.bloque(x, s.y + 2, pz, b(Registros.REJA.get()));
                o.bloque(x, s.y + (q < 3 ? 3 : 2), pz, q == 3 ? b(Registros.BALANZA.get()) : q == 4 ? vela(3) : q == 5 ? b(Registros.PAPELES.get()) : b(Registros.REJA.get()));
                // detrás, lo incautado
                int d = s.x + l * 15;
                if (sitio(o, s, d, pz, 1)) o.bloque(d, s.y + 1, pz, estampa(Registros.GENERO, l < 0 ? Direction.EAST : Direction.WEST, azar(d, pz, 228, 3)));
            }
        }
        // cordones que obligan a hacer cola
        for (int z = -16; z <= 4; z += 4) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 5, pz = s.z + z;
            for (int k = 0; k < 3; k++) if (sitio(o, s, x, pz + k, 0)) o.bloque(x, s.y + 1, pz + k, b(k == 1 ? Blocks.CHAIN : Blocks.POLISHED_BLACKSTONE_WALL).trySetValue(BlockStateProperties.AXIS, Direction.Axis.Z));
            if (z % 8 == 0 && sitio(o, s, s.x + l * 7, pz, 0)) o.bloque(s.x + l * 7, s.y + 1, pz, estampa(Registros.ANIMA, l < 0 ? Direction.WEST : Direction.EAST, 3));
        }
        for (int z = -s.largo + 6; z <= s.largo - 4; z += 9) for (int l = -1; l <= 1; l++) araña(o, s.x + l * 8, s.y + s.muro - 1, s.z + z, 4);
    }

    /** Lámpara de aro, de oro, con velas. */
    static void araña(Obra o, int x, int techo, int z, int largo) {
        for (int k = 0; k < largo; k++) hueco(o, x, techo - k, z, b(Blocks.CHAIN));
        int y = techo - largo;
        for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) {
            hueco(o, x + a, y, z + c, b(a == 0 && c == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK));
            if (a != 0 && c != 0) hueco(o, x + a, y + 1, z + c, vela(3));
        }
    }

    /** Una balanza como una casa: el fiel en medio, y de los brazos cuelgan los dos platillos en los que hay que ponerse. */
    private static void pesa(Obra o, Sala s) {
        int z = s.z + 13, alto = s.y + 11;
        for (int y = s.y + 1; y <= alto; y++) for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++)
            if (a == 0 || c == 0 || y < s.y + 3) o.bloque(s.x + a, y, z + c, y < s.y + 3 ? b(Registros.ORONEGRO.get()) : oro(s.x + a, y, z + c));
        for (int x = -10; x <= 10; x++) o.bloque(s.x + x, alto - Math.abs(x) / 5, z, b(Blocks.GOLD_BLOCK));
        // el fiel es un ojo
        for (int a = -2; a <= 2; a++) for (int y = -1; y <= 1; y++) if (Math.abs(a) + Math.abs(y) < 3) o.bloque(s.x + a, alto + 1 + y, z - 1, b(a == 0 && y == 0 ? Blocks.BLACK_CONCRETE : Math.abs(a) == 2 ? Blocks.GOLD_BLOCK : Blocks.SHROOMLIGHT));
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 9;
            for (int a = -1; a <= 1; a += 2) for (int c = -1; c <= 1; c += 2) for (int y = s.y + 1; y < alto - 1; y++) {
                // las cadenas se abren hacia el plato
                int g = y < s.y + 6 ? 2 : 1;
                hueco(o, x + a * g, y, z + c * g, b(Blocks.CHAIN));
            }
            for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) if (Math.max(Math.abs(a), Math.abs(c)) == 2) o.bloque(x + a, s.y, z + c, b(Blocks.GOLD_BLOCK));
        }
    }

    /** Pasillos de baldas hasta el techo, llenas de lo que otros querían. */
    private static void estanterias(Obra o, Sala s) {
        for (int x0 : new int[] {-14, -9, 8, 13}) for (int z = -s.largo + 3; z <= s.largo - 3; z++) {
            // cortes para cruzar de un pasillo a otro
            if (Math.floorMod(z + x0, 13) < 3) continue;
            for (int a = 0; a <= 1; a++) {
                int x = s.x + x0 + a, pz = s.z + z;
                if (!o.libreDePaso(x, s.y, pz, 1)) continue;
                for (int y = 1; y <= 8; y++) {
                    boolean balda = y % 3 == 1;
                    int q = Tema.azar(x, y, pz, 229, 12);
                    o.bloque(x, s.y + y, pz, balda ? b(Blocks.DARK_OAK_PLANKS) : Math.floorMod(z, 6) == 0 ? b(Blocks.STRIPPED_DARK_OAK_LOG)
                            : y % 3 == 0 ? b(q < 2 ? Registros.CAJONES.get() : Blocks.AIR) : q < 4 ? estampa(Registros.GENERO, a == 0 ? Direction.WEST : Direction.EAST, q % 3)
                            : q < 6 ? b(Registros.CAJONES.get()) : q == 6 ? estampa(Registros.LAPIDA, a == 0 ? Direction.WEST : Direction.EAST, 0) : q == 7 ? b(Blocks.BARREL) : q == 8 ? vela(2) : b(Blocks.AIR));
                }
            }
        }
        for (int z = -s.largo + 5; z < s.largo - 3; z += 8) araña(o, s.x, s.y + s.muro - 1, s.z + z, 3);
    }

    /** Jaulas que cuelgan de sus cadenas, unas ocupadas y otras esperando. */
    private static void jaulas(Obra o, Sala s) {
        int techo = s.y + s.muro - 1;
        for (int x = -s.ancho + 3; x <= s.ancho - 3; x += 5) for (int z = -s.largo + 4; z <= s.largo - 4; z += 6) {
            int px = s.x + x + azar(x, z, 230, 3) - 1, pz = s.z + z + azar(z, x, 231, 3) - 1;
            if (s.borde(px, pz) > -2 || azar(px, pz, 232, 3) == 0) continue;
            int y = s.y + 5 + azar(px, pz, 233, Math.max(1, s.muro - 8));
            if (!o.hay(px, y, pz).isAir() || !o.hay(px, y + 1, pz).isAir()) continue;
            for (int k = y + 1; k <= (s.techo ? techo : techo + 8); k++) hueco(o, px, k, pz, b(Blocks.CHAIN));
            o.bloque(px, y, pz, estampa(Registros.GENERO, cualquiera(px, pz), 1));
        }
    }

    // --- El mercado -----------------------------------------------------------------------------------

    private static final Block[][] LONAS = {{Blocks.PURPLE_WOOL, Blocks.YELLOW_WOOL}, {Blocks.RED_WOOL, Blocks.BLACK_WOOL}, {Blocks.GREEN_WOOL, Blocks.YELLOW_WOOL}, {Blocks.BROWN_WOOL, Blocks.WHITE_WOOL}};

    /** Puestos a los dos lados, cada uno con su lona, su género, su vendedor y sus precios. */
    private static void puestos(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 4; z <= s.largo - 8; z += 8) {
            Block[] lona = LONAS[azar(z, l + s.z, 234, 4)];
            Direction calle = l < 0 ? Direction.EAST : Direction.WEST;
            boolean cabe = true;
            for (int k = -1; k <= 6; k++) for (int a = 6; a <= 12; a++) cabe &= o.libreDePaso(s.x + l * a, s.y, s.z + z + k, 0);
            if (!cabe) continue;
            for (int k = 0; k <= 5; k++) {
                int pz = s.z + z + k;
                o.bloque(s.x + l * 8, s.y + 1, pz, b(k == 0 || k == 5 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
                if (k > 0 && k < 5) {
                    int q = azar(z + k, l * 7 + s.x, 235, 6);
                    o.bloque(s.x + l * 8, s.y + 2, pz, q < 3 ? estampa(Registros.GENERO, calle, q) : q == 3 ? estampa(Registros.MONEDAS, calle, 1) : q == 4 ? b(Registros.BALANZA.get()) : vela(3));
                }
                for (int y = 2; y <= 4; y++) if (k == 0 || k == 5) {
                    o.bloque(s.x + l * 8, s.y + y, pz, b(Blocks.DARK_OAK_FENCE));
                    o.bloque(s.x + l * 12, s.y + y, pz, b(Blocks.DARK_OAK_FENCE));
                }
                // la lona cae hacia la calle
                for (int a = 7; a <= 13; a++) hueco(o, s.x + l * a, s.y + (a < 9 ? 4 : a < 11 ? 5 : 6), pz, b(lona[Math.floorMod(k / 2, 2)]));
                if (Math.floorMod(k, 2) == 0) hueco(o, s.x + l * 7, s.y + 3, pz, b(lona[Math.floorMod(k / 2, 2)] == Blocks.YELLOW_WOOL ? Blocks.YELLOW_CARPET : Blocks.AIR));
            }
            o.bloque(s.x + l * 11, s.y + 1, s.z + z + 2, estampa(Registros.POSTOR, calle, 1 + azar(z, l, 236, 2)));
            hueco(o, s.x + l * 9, s.y + 4, s.z + z + 3, colgado());
            o.bloque(s.x + l * 11, s.y + 1, s.z + z + 4, estampa(Registros.GENERO, calle, azar(z, l, 237, 2) + 1));
            o.bloque(s.x + l * 7, s.y + 1, s.z + z + 5, estampa(Registros.GENERO, calle, 3));
        }
        // clientela parada a mirar
        for (int z = -s.largo + 6; z < s.largo - 5; z += 5) {
            int l = azar(z, s.x, 238, 2) * 2 - 1, x = s.x + l * 6;
            if (sitio(o, s, x, s.z + z, 1)) o.bloque(x, s.y + 1, s.z + z, estampa(Registros.ANIMA, l < 0 ? Direction.WEST : Direction.EAST, azar(z, 2, 239, 4)));
        }
    }

    /** Cuerdas de fachada a fachada, con faroles, paños y etiquetas. */
    private static void tendales(Obra o, Sala s) {
        for (int z = -s.largo + 4; z <= s.largo - 3; z += 6) {
            int alto = s.y + 8 + azar(z, 0, 240, 3);
            for (int x = -s.ancho; x <= s.ancho; x++) {
                int px = s.x + x, pz = s.z + z, y = alto - (int) Math.round(2 * Math.cos(Math.PI * x / (2.0 * s.ancho)));
                hueco(o, px, y, pz, b(Blocks.CHAIN).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
                int q = Math.floorMod(x + z, 5);
                if (q == 0) hueco(o, px, y - 1, pz, colgado());
                else if (q == 2) hueco(o, px, y - 1, pz, b(LONAS[azar(x, z, 241, 4)][0]));
            }
        }
    }

    /** Por ahí se baja al ruedo: la grada se abre delante de cada camino. */
    static boolean escalera(Obra o, Sala s, int x, int z) {
        for (Union u : o.uniones) if ((u.a == s || u.b == s) && u.cerca(x, z)[0] <= u.mitad() + 1.5) return true;
        return false;
    }

    /** Alrededor del ruedo, tres filas de los que pujan. */
    private static void gradas(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double d = Math.hypot(x - s.x, z - s.z);
            if (s.borde(x, z) > 0 || d < 15 || !o.libreDePaso(x, s.y, z, 1) || escalera(o, s, x, z)) continue;
            int fila = d < 18 ? 1 : d < 21 ? 2 : 3;
            for (int y = 1; y <= fila; y++) o.bloque(x, s.y + y, z, b(y < fila ? Blocks.POLISHED_BLACKSTONE_BRICKS : Tema.azar(x, y, z, 242, 6) == 0 ? Registros.ORONEGRO.get() : Blocks.POLISHED_BLACKSTONE));
        }
        for (int fila = 1; fila <= 3; fila++) {
            double r = 13.6 + fila * 3;
            int n = (int) (r * 2.1);
            for (int i = 0; i < n; i++) {
                double g = 2 * Math.PI * (i + fila * 0.4) / n;
                int x = s.x + (int) Math.round(Math.cos(g) * r), z = s.z + (int) Math.round(Math.sin(g) * r);
                if (!o.libreDePaso(x, s.y, z, 2) || escalera(o, s, x, z) || o.hay(x, s.y + fila, z).isAir() || !o.hay(x, s.y + fila + 1, z).isAir()) continue;
                int q = azar(x, z, 243, 9);
                Direction d = Direction.getNearest(s.x - x, 0, s.z - z);
                if (q < 7) o.bloque(x, s.y + fila + 1, z, estampa(Registros.POSTOR, d, q < 3 ? 0 : q < 4 ? 1 : q < 6 ? 2 : 3));
            }
        }
        // el ruedo: aros de oro y, en el centro, donde se pone lo que se vende
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            double d = Math.hypot(x, z);
            if (d > 12.4 && d < 13.6 || d > 6.4 && d < 7.2) if (!o.hay(s.x + x, s.y, s.z + z).is(Registros.LOSA.get())) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.GILDED_BLACKSTONE));
        }
        for (int i = 0; i < 8; i++) {
            double g = i * Math.PI / 4 + 0.39;
            int x = s.x + (int) Math.round(Math.cos(g) * 14), z = s.z + (int) Math.round(Math.sin(g) * 14);
            if (!o.libreDePaso(x, s.y, z, 1)) continue;
            for (int y = 1; y <= 5; y++) o.bloque(x, s.y + y, z, b(y == 5 ? Blocks.SHROOMLIGHT : y == 1 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE_WALL));
        }
    }

    /** Sale de lo alto y sostiene un mazo encima del ruedo: el que adjudica no se molesta en bajar. */
    private static void mano(Obra o, Sala s) {
        int y = s.y + 19, x0 = s.x, z0 = s.z + 2;
        for (int k = 0; k <= 30; k++) for (int a = -4; a <= 4; a++) for (int c = -4; c <= 4; c++) {
            double r = k < 9 ? 3.1 : 3.9;
            // el antebrazo entra por el lado de la ciudad
            if (Math.hypot(a, c) <= r && Math.hypot(a, c) > r - 1.6) o.bloque(x0 + 5 + k, y + 2 + a / 2 + k / 2, z0 + c, k > 8 ? b(Math.floorMod(k, 5) < 2 ? Blocks.PURPLE_WOOL : Blocks.BLACK_WOOL) : k == 8 ? b(Blocks.WHITE_WOOL) : oro(k, a, c));
        }
        for (int a = -2; a <= 6; a++) for (int k = -3; k <= 3; k++) for (int c = -4; c <= 4; c++) if (a * a / 20.0 + k * k / 9.0 + c * c / 16.0 <= 1.1) o.bloque(x0 + a, y + 1 + k, z0 + c, oro(a, k, c));
        // cuatro dedos que se cierran sobre el mango
        for (int f = 0; f < 4; f++) for (int k = 0; k < 6; k++) o.bloque(x0 - 2 - (k < 3 ? k : 2), y + 2 - (k < 3 ? 0 : k - 2), z0 - 3 + f * 2, oro(f, k, 0));
        for (int z = -5; z <= 14; z++) for (int a = 0; a <= 1; a++) o.bloque(x0 - 3 + a, y - 1, z0 + z - 9, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        for (int a = -3; a <= 3; a++) for (int k = -4; k <= 4; k++) for (int c = -3; c <= 3; c++) if (Math.hypot(a, c) <= 3.2) o.bloque(x0 - 3 + a, y - 1 + k, z0 - 15 + c, b(Math.abs(k) == 3 ? Blocks.GOLD_BLOCK : Blocks.DARK_OAK_PLANKS));
    }

    /** Arriba: chimeneas, tejas de oro y las cuerdas de los tendales. */
    private static void tejado(Obra o, Sala s) {
        for (int i = 0; i < 40; i++) {
            int x = s.x - s.ancho + azar(i, s.x, 244, s.ancho * 2), z = s.z - s.largo + azar(i, s.z, 245, s.largo * 2);
            if (!sitio(o, s, x, z, 1) || i % 4 != 0) continue;
            int alto = 2 + azar(x, z, 246, 3);
            for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, z, b(y == alto ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE_BRICKS));
            o.bloque(x, s.y + alto + 1, z, b(Blocks.CAMPFIRE));
        }
        // debajo no hay vacío: es una casa, con sus ventanas
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0 || f <= -1.2) continue;
            for (int y = 3; y <= 26; y++) if (o.hay(x, s.y - y, z).isAir()) o.bloque(x, s.y - y, z, b(y % 6 < 2 && Math.floorMod(x + z, 3) == 0 ? Tema.azar(x, y / 6, z, 247, 2) == 0 ? Blocks.SHROOMLIGHT : Blocks.BLACK_CONCRETE : y % 6 == 5 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS));
        }
    }

    // --- Las minas ------------------------------------------------------------------------------------

    /** La torre del pozo, con su rueda, y el cable que baja. */
    private static void castillete(Obra o, Sala s) {
        int cx = s.x, cz = s.z + 5, alto = 22;
        for (int y = 0; y <= alto; y++) {
            int r = 7 - y / 5;
            for (int a = -1; a <= 1; a += 2) for (int c = -1; c <= 1; c += 2) o.bloque(cx + a * r, s.y + 1 + y, cz + c * r, b(Blocks.STRIPPED_DARK_OAK_LOG));
            if (y % 5 == 4) for (int k = -r; k <= r; k++) {
                for (int l = -1; l <= 1; l += 2) {
                    hueco(o, cx + k, s.y + 1 + y, cz + l * r, b(Blocks.DARK_OAK_PLANKS));
                    hueco(o, cx + l * r, s.y + 1 + y, cz + k, b(Blocks.DARK_OAK_PLANKS));
                }
            }
        }
        for (int a = -7; a <= 7; a++) for (int k = -7; k <= 7; k++) {
            double d = Math.hypot(a, k);
            boolean radio = Math.abs(a) < 1 || Math.abs(k) < 1 || Math.abs(a) == Math.abs(k);
            if (d <= 7 && d > 5.6) for (int l = 0; l <= 1; l++) o.bloque(cx + a, s.y + alto + 9 + k, cz + l, oro(a, k, l));
            else if (d <= 5.6 && radio) o.bloque(cx + a, s.y + alto + 9 + k, cz, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
        for (int y = s.y + 9; y < s.y + alto + 3; y++) hueco(o, cx, y, cz, b(Blocks.CHAIN));
        for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) hueco(o, cx + a, s.y + 8, cz + c, b(a == 0 && c == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.GILDED_BLACKSTONE));
        arrimados(o, s, (p, d) -> {
            if (Math.floorMod(p.getX() + p.getZ(), 7) == 0 && sitio(o, s, p.getX(), p.getZ(), 1)) o.bloque(p.getX(), s.y + 1, p.getZ(), estampa(Registros.VAGONETA, d.getClockWise(), azar(p.getX(), p.getZ(), 248, 4)));
        });
    }

    /** Donde se arregla la Segadora: fogón, yunque, fuelle y ganchos de muestra. */
    private static void fragua(Obra o, Sala s) {
        int x = s.x - 11, z = s.z - 2;
        for (int a = -1; a <= 1; a++) for (int y = 1; y <= 6; y++) for (int c = -1; c <= 1; c++) {
            boolean boca = a == 1 && c == 0 && y < 4 || a == 0 && c == 0 && y > 1 && y < 6;
            o.bloque(x + a, s.y + y, z + c, boca ? y == 1 ? b(Blocks.MAGMA_BLOCK) : b(Blocks.AIR) : a == 0 && c == 0 && y == 1 ? b(Blocks.MAGMA_BLOCK) : b(y == 4 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS));
        }
        o.bloque(x, s.y + 2, z, b(Blocks.CAMPFIRE));
        // apartado de la pata del castillete
        o.bloque(x + 3, s.y + 1, z + 2, b(Blocks.ANVIL));
        o.bloque(x, s.y + 1, z + 3, b(Blocks.BARREL));
        for (int k = 0; k < 4; k++) {
            o.bloque(x - 1 + k, s.y + 5, z - 3, b(Blocks.DARK_OAK_FENCE));
            o.bloque(x - 1 + k, s.y + 4, z - 3, b(k % 2 == 0 ? Blocks.CHAIN : Blocks.IRON_BARS));
        }
        for (int l = -1; l <= 2; l += 3) for (int y = 1; y <= 4; y++) o.bloque(x + l, s.y + y, z - 3, b(Blocks.STRIPPED_DARK_OAK_LOG));
    }

    /** Cuadros de madera cada tanto, vetas en los muros, y los que las pican, encadenados. */
    private static void entibado(Obra o, Sala s) {
        for (int z = -s.largo + 3; z <= s.largo - 2; z += 8) for (int x = -s.ancho; x <= s.ancho; x++) {
            int px = s.x + x, pz = s.z + z, y = s.y + s.muro - 3;
            if (s.borde(px, pz) > 0) continue;
            o.bloque(px, y, pz, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            if (Math.floorMod(x, 9) == 0 && x != 0 && o.libreDePaso(px, s.y, pz, 1) && Math.abs(x) > 6) for (int k = 1; k < s.muro - 3; k++) hueco(o, px, s.y + k, pz, b(Blocks.DARK_OAK_LOG));
            if (Math.floorMod(x, 9) == 4) {
                hueco(o, px, y - 1, pz, b(Blocks.CHAIN));
                hueco(o, px, y - 2, pz, colgado());
            }
        }
        arrimados(o, s, (p, d) -> {
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ(), a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            for (int y = 1; y < s.muro; y++) if (Math.sin(a * 0.45 + y * 0.6) + Math.sin(a * 0.19 - y * 0.35) > 1.05 && !o.hay(x, s.y + y, z).isAir()) o.bloque(x, s.y + y, z, b(Registros.MENA.get()));
            if (Math.floorMod(a, 5) != 2 || !sitio2(o, s, p)) return;
            o.bloque(p.getX(), s.y + 1, p.getZ(), estampa(Registros.MINERO, d, azar(a, p.getX(), 249, 7) == 0 ? 3 : Math.floorMod(a, 2)));
        });
    }

    static boolean sitio2(Obra o, Sala s, BlockPos p) { return Lienzo.alto(o.hay(p.getX(), s.y, p.getZ())) == 1 && o.hay(p.getX(), s.y + 1, p.getZ()).isAir() && o.libreDePaso(p.getX(), s.y, p.getZ(), 2); }

    /** Los raíles que cruzan la sala, y a cada lado la boca negra por la que salen las vagonetas. */
    private static void carriles(Obra o, Sala s) {
        for (int c : Acarreo.CARRILES) {
            for (int x = -s.ancho; x <= s.ancho; x++) {
                int px = s.x + x, pz = s.z + c;
                for (int l = -1; l <= 1; l++) {
                    o.bloque(px, s.y, pz + l, b(l == 0 || x % 2 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.GRAVEL));
                    // fuera de en medio lo que hubiera puesto otro
                    for (int y = 1; y <= 3; y++) o.bloque(px, s.y + y, pz + l, b(Blocks.AIR));
                }
                o.bloque(px, s.y + 1, pz, b(Blocks.RAIL).setValue(BlockStateProperties.RAIL_SHAPE, RailShape.EAST_WEST));
            }
            for (int l = -1; l <= 1; l += 2) for (int k = -2; k <= 2; k++) for (int y = 1; y <= 4; y++) {
                boolean marco = Math.abs(k) == 2 || y == 4;
                o.bloque(s.x + l * (s.ancho + 1), s.y + y, s.z + c + k, b(marco ? y == 4 ? Blocks.GILDED_BLACKSTONE : Blocks.STRIPPED_DARK_OAK_LOG : Blocks.BLACK_CONCRETE));
            }
        }
    }

    /** La sima que parte la sala y la grúa de la que cuelga el tablero. */
    private static void grua(Obra o, Sala s) {
        int cx = s.x + 9, cz = s.z + 9;
        for (int y = 1; y <= 9; y++) for (int a = 0; a <= 1; a++) for (int c = 0; c <= 1; c++) o.bloque(cx + a, s.y + y, cz + c, b(Blocks.STRIPPED_DARK_OAK_LOG));
        // el brazo, hasta encima de la sima
        for (int k = -2; k <= 13; k++) {
            int x = cx - (int) Math.round(Math.max(0, k) * 0.7), z = cz - (int) Math.round(Math.max(0, k) * 0.7);
            o.bloque(x, s.y + 10, z, b(Blocks.DARK_OAK_PLANKS));
            o.bloque(x + 1, s.y + 10, z, b(Blocks.DARK_OAK_PLANKS));
        }
        for (int y = 4; y <= 9; y++) hueco(o, s.x, s.y + y, s.z, b(Blocks.CHAIN));
        for (int z = -s.largo; z <= s.largo; z += 1) for (int l = -1; l <= 1; l += 2) {
            // la sima brilla por abajo
            if (Math.abs(z) > 4) continue;
            for (int x = 0; x <= s.ancho; x++) if (s.borde(s.x + l * x, s.z + z) <= 1) o.bloque(s.x + l * x, s.y - 17, s.z + z, b(Registros.COLADA.get()));
        }
        for (int[] p : new int[][] {{-11, 11, 2}, {-13, 6, 1}, {-9, -12, 1}, {12, -10, 3}})
            if (sitio(o, s, s.x + p[0], s.z + p[1], 1)) o.bloque(s.x + p[0], s.y + 1, s.z + p[1], estampa(Registros.VAGONETA, Direction.EAST, p[2]));
    }

    /** En la pared, a medio sacar, una cara de oro del tamaño de una iglesia; por los andamios trepan los que la desentierran. */
    private static void filon(Obra o, Sala s) {
        int cx = s.x - s.ancho - 13, cy = s.y + 12, cz = s.z + 2;
        // el cantil de detrás
        for (int z = -30; z <= 30; z++) for (int y = -10; y <= 34; y++) {
            int x = cx - 5 - (int) (Math.sin(z * 0.21 + y * 0.1) * 2 + z * z / 160.0);
            for (int k = 0; k <= 2; k++) lejos(o, x + k + (int) (z * z / 60.0), cy - 10 + y, cz + z, b(Math.sin(z * 0.3 + y * 0.4) > 0.8 ? Registros.MENA.get() : Tema.azar(x, y, z, 251, 3) == 0 ? Blocks.BLACKSTONE : Blocks.BASALT));
        }
        for (int y = -16; y <= 16; y++) for (int z = -12; z <= 12; z++) {
            double q = 1 - y * y / 256.0 - z * z / 144.0;
            if (q <= 0) continue;
            int fondo = (int) Math.round(Math.sqrt(q) * 9);
            boolean ojo = Math.abs(y - 4) <= 2 && Math.abs(Math.abs(z) - 5) <= 2, nariz = Math.abs(z) <= 1 && y > -4 && y < 5, boca = y <= -7 && y >= -9 && Math.abs(z) <= 5;
            if (nariz) fondo += 3 - Math.max(0, y) / 2;
            for (int k = Math.max(0, fondo - 2); k <= fondo; k++) {
                boolean cara = k == fondo;
                BlockState m = ojo ? cara ? b(Blocks.AIR) : b(Math.abs(y - 4) + Math.abs(Math.abs(z) - 5) < 2 ? Blocks.SHROOMLIGHT : Blocks.BLACK_CONCRETE) : boca ? cara ? b(Blocks.AIR) : b(Blocks.BLACK_CONCRETE)
                        : y < -10 + Math.sin(z) * 2 || Tema.azar(k, y / 2, z / 2, 252, 7) == 0 ? b(Registros.MENA.get()) : oro(k, y, z);
                lejos(o, cx + k, cy + y, cz + z, m);
            }
        }
        // andamios por delante
        for (int piso = 0; piso < 4; piso++) for (int z = -14; z <= 14; z++) {
            if (Math.abs(z) < 3 && piso > 0) continue;
            int y = s.y + 2 + piso * 6;
            for (int x = 11; x <= 12; x++) lejos(o, cx + x, y, cz + z, b(Blocks.DARK_OAK_PLANKS));
            if (Math.floorMod(z, 7) == 0) for (int k = 1; k <= 5; k++) lejos(o, cx + 12, y + k, cz + z, b(Blocks.DARK_OAK_FENCE));
            else if (Math.floorMod(z, 4) == 1) lejos(o, cx + 11, y + 1, cz + z, estampa(Registros.MINERO, Direction.WEST, Math.floorMod(z + piso, 2)));
            else if (Math.floorMod(z, 9) == 2) lejos(o, cx + 12, y + 1, cz + z, b(Blocks.LANTERN));
        }
        // montones alrededor del suelo
        for (int i = 0; i < 9; i++) {
            double g = i * 0.7 + 0.2;
            int x = s.x + (int) (Math.cos(g) * (s.ancho - 6)), z = s.z + (int) (Math.sin(g) * (s.largo - 6)), r = 2 + azar(i, 3, 253, 3);
            for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
                int alto = (int) Math.round(r * 0.8 - Math.hypot(a, c) * 0.8);
                if (alto < 1 || !sitio(o, s, x + a, z + c, 2)) continue;
                for (int y = 1; y <= alto; y++) o.bloque(x + a, s.y + y, z + c, oro(x + a, y, z + c));
                o.bloque(x + a, s.y + alto + 1, z + c, estampa(Registros.MONEDAS, cualquiera(x + a, z + c), azar(x + a, z + c, 254, 2)));
            }
        }
    }
}
