package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.caja;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Lo que el octavo círculo tiene en Java: sus decorados y sus mecánicas. */
final class Octavo {
    private Octavo() {}

    static void apuntar() {
        Ganchos.accion("contrapeso", Contrapeso::new);
        Ganchos.accion("comediantes", Comediantes::new);
        Ganchos.accion("focos", Focos::new);
        Ganchos.accion("bastidor", Bastidor::new);
        Ganchos.accion("asalto", Asalto::new);
        Ganchos.accion("estreno", Estreno::new);
        Ganchos.adorno("pueblo_pintado", PuebloPintado::poner);
        Ganchos.adorno("zaguan", Octavo::zaguan);
        Ganchos.adorno("maquinaria", Octavo::maquinaria);
        Ganchos.adorno("pasarelas", Octavo::pasarelas);
        Ganchos.adorno("trasto", Octavo::trasto);
        Ganchos.adorno("bambalinas", Octavo::bambalinas);
        Ganchos.adorno("carromato", Octavo::carromato);
        Ganchos.adorno("corral", Octavo::corral);
        Ganchos.adorno("actos", Octavo::actos);
        Ganchos.adorno("camerinos", Octavo::camerinos);
        Ganchos.adorno("peine", Octavo::peine);
        Ganchos.adorno("caretas", Octavo::caretas);
        Vestuario.apuntar();
        Cocina.apuntar();
        Foso.apuntar();
    }

    static BlockState comediante(Direction d, int tipo) { return Registros.COMEDIANTE.get().de(d, tipo); }
    static BlockState tramoya(Direction d, int tipo) { return Registros.TRAMOYA.get().de(d, tipo); }
    static BlockState butaca(Direction d, int tipo) { return Registros.BUTACA.get().de(d, tipo); }
    static BlockState telon() { return b(Registros.TELON.get()); }
    static BlockState lona() { return b(Registros.LONA.get()); }
    static BlockState tronco(Direction.Axis eje) { return b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(RotatedPillarBlock.AXIS, eje); }
    static void cadena(Obra o, int x, int y0, int y1, int z) { for (int y = y0; y <= y1; y++) hueco(o, x, y, z, b(Blocks.CHAIN)); }

    // --- Para cualquier sala cerrada ---------------------------------------------------------------------

    /** Lo que hay encima de un escenario: varas cruzadas, telas recogidas, sogas con sacos y candiles. */
    private static void peine(Obra o, Sala s) {
        int alto = s.y + s.muro - 2;
        for (int z = -s.largo + 3; z <= s.largo - 3; z += 6) {
            boolean tela = Math.floorMod(z / 6, 2) == 0;
            for (int x = -s.ancho; x <= s.ancho; x++) if (s.dentro(s.x + x, s.z + z)) {
                hueco(o, s.x + x, alto, s.z + z, tronco(Direction.Axis.X));
                if (tela) for (int k = 1; k <= 2 + (Math.abs(x) % 6 == 0 ? 1 : 0); k++) hueco(o, s.x + x, alto - k, s.z + z, telon());
            }
        }
        for (int i = 0; i < (s.ancho + s.largo) / 3; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 810, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 811, s.largo * 2), baja = 2 + azar(x, z, 812, Math.max(2, s.muro - 9));
            if (!s.dentro(x, z) || !o.hay(x, alto - baja, z).isAir()) continue;
            cadena(o, x, alto - baja + 1, alto + 1, z);
            hueco(o, x, alto - baja, z, i % 3 == 0 ? colgado() : i % 3 == 1 ? tramoya(cualquiera(x, z), 0) : b(Blocks.SHROOMLIGHT));
        }
    }

    /** Caras colgadas por las paredes, más juntas cuanto más arriba. */
    private static void caretas(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            for (int y = 3; y < s.muro - 1; y++) {
                int q = Tema.azar(p.getX(), y, p.getZ(), 813, 60);
                if (q > y * 2 || !o.hay(p.getX() + d.getStepX(), s.y + y, p.getZ() + d.getStepZ()).canOcclude()) continue;
                hueco(o, p.getX(), s.y + y, p.getZ(), Registros.CARETA.get().de(d.getOpposite(), q % 7 == 0 ? 2 : q % 5 == 0 ? 3 : q % 2));
            }
        });
    }

    // --- 1. La salida ------------------------------------------------------------------------------------

    /** Un vestíbulo a oscuras: alfombra, taquilla, percheros con la ropa de alguien y, al fondo, una puerta por la que se cuela el sol. */
    private static void zaguan(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y, s.z + z, b(x == 0 ? Blocks.RED_WOOL : Registros.TELON.get()));
        arrimados(o, s, (p, d) -> {
            if (d == Direction.SOUTH || d == Direction.NORTH) return;
            int z = p.getZ() - s.z;
            for (int y = 1; y < s.muro; y++) if (Math.floorMod(z, 4) != 0) hueco(o, p.getX(), s.y + y, p.getZ(), y > 5 ? telon() : y == 5 ? b(Blocks.DARK_OAK_PLANKS) : b(Blocks.AIR));
            if (Math.floorMod(z, 4) == 0) for (int y = 1; y < s.muro; y++) o.bloque(p.getX(), s.y + y, p.getZ(), y == 4 ? b(Blocks.SHROOMLIGHT) : b(Blocks.STRIPPED_DARK_OAK_LOG));
            else if (Math.floorMod(z, 4) == 2) o.bloque(p.getX(), s.y + 1, p.getZ(), z < -2 ? butaca(d.getOpposite(), Math.floorMod(z, 8) == 2 ? 0 : 3) : comediante(d.getOpposite(), z > 4 ? 3 : 2));
            else if (Math.floorMod(z, 4) == 1) hueco(o, p.getX(), s.y + 3, p.getZ(), Registros.CARETA.get().de(d.getOpposite(), Math.floorMod(z, 8) == 1 ? 0 : 1));
        });
        // el fondo: todo cerrado menos una puerta ribeteada de luz
        int fz = s.z + s.largo;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int y = 1; y < s.muro; y++) {
            boolean hueco = Math.abs(x) <= 1 && y <= 3, borde = Math.abs(x) <= 2 && y <= 4;
            if (!hueco) o.bloque(s.x + x, s.y + y, fz, borde ? b(Blocks.OCHRE_FROGLIGHT) : telon());
            if (hueco) o.bloque(s.x + x, s.y + y, fz + 1, b(Blocks.AIR));
        }
        for (int l = -1; l <= 1; l += 2) {
            o.bloque(s.x + l * 3, s.y + 1, fz - 1, tramoya(Direction.NORTH, 2));
            o.bloque(s.x + l * 4, s.y + 1, fz - 1, comediante(Direction.NORTH, l > 0 ? 0 : 1));
        }
    }

    // --- 2. Bastidores -----------------------------------------------------------------------------------

    private static void rueda(Obra o, int cx, int cy, int cz, int r, boolean enX) {
        for (int a = -r; a <= r; a++) for (int k = -r; k <= r; k++) {
            double d = Math.hypot(a, k), g = Math.atan2(k, a) * 8 / Math.PI;
            boolean diente = d <= r + 0.4 && d > r - 0.7 && Math.floorMod(Math.round(g), 2) == 0, aro = d <= r - 0.6 && d > r - 2.1, radio = d <= r - 1 && (Math.abs(a) < 0.6 || Math.abs(k) < 0.6 || Math.abs(Math.abs(a) - Math.abs(k)) < 0.6 && r > 4);
            if (diente || aro || radio) o.bloque(cx + (enX ? a : 0), cy + k, cz + (enX ? 0 : a), b(d < 1.2 ? Blocks.IRON_BLOCK : diente ? Blocks.DARK_OAK_PLANKS : aro ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_DARK_OAK_WOOD));
        }
    }

    /** Debajo de las tablas: un bosque de puntales, engranajes, tornos y lo que asoma cada noche por las trampillas. */
    private static void maquinaria(Obra o, Sala s) {
        for (int x = -s.ancho + 5; x <= s.ancho - 5; x += 8) for (int z = -s.largo + 5; z <= s.largo - 4; z += 8) {
            int px = s.x + x, pz = s.z + z;
            if (!o.libre(s, px, pz, 0)) continue;
            for (int y = 1; y < s.muro; y++) o.bloque(px, s.y + y, pz, b(y == 4 && azar(px, pz, 820, 2) == 0 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_LOG));
            // tornapuntas en lo alto
            for (int k = 1; k <= 3; k++) for (Direction d : Direction.Plane.HORIZONTAL) hueco(o, px + d.getStepX() * k, s.y + s.muro - 5 + k, pz + d.getStepZ() * k, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
        for (int l = -1; l <= 1; l += 2) {
            rueda(o, s.x + l * (s.ancho - 1), s.y + 6, s.z - 5, 5, false);
            rueda(o, s.x + l * (s.ancho - 1), s.y + 9, s.z + 5, 4, false);
            rueda(o, s.x + l * 13, s.y + 7, s.z + s.largo - 1, 5, true);
            rueda(o, s.x + l * 5, s.y + 11, s.z - s.largo + 1, 3, true);
            // el eje que las une, de pared a pared
            for (int x = 3; x < s.ancho; x++) hueco(o, s.x + l * x, s.y + 11, s.z - s.largo + 2, tronco(Direction.Axis.X));
        }
        for (int i = 0, van = 0; i < 160 && van < 26; i++) {
            int x = s.x - s.ancho + azar(i, s.x + 1, 821, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 822, s.largo * 2);
            if (!o.libre(s, x, z, 1)) continue;
            van++;
            switch (van % 6) {
                case 0 -> o.bloque(x, s.y + 1, z, tramoya(cualquiera(x, z), 1));
                case 1 -> o.bloque(x, s.y + 1, z, tramoya(cualquiera(x, z), 3));
                case 2 -> caja(o, x, s.y + 1, z, x, s.y + 1 + azar(x, z, 823, 2), z, b(Blocks.BARREL), b(Registros.CAJONES.get()));
                case 3 -> o.bloque(x, s.y + 1, z, comediante(cualquiera(x, z), azar(x, z, 824, 4)));
                case 4 -> o.bloque(x, s.y + 1, z, tramoya(cualquiera(x, z), 2));
                default -> {
                    // una cola de sogas que baja del techo
                    cadena(o, x, s.y + 4, s.y + s.muro - 1, z);
                    hueco(o, x, s.y + 3, z, tramoya(cualquiera(x, z), 0));
                }
            }
        }
        bastidores(o, s, 6);
    }

    /** Decorados viejos apoyados contra las paredes, de cara a quien pase: cada uno es un sitio en el que ya han estado. */
    private static void bastidores(Obra o, Sala s, int alto) {
        arrimados(o, s, (p, d) -> {
            int largo = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x, a = Math.floorMod(largo, 11), cual = Math.floorDiv(largo, 11);
            if (a > 7 || !o.libreDePaso(p.getX(), s.y, p.getZ(), 2)) return;
            for (int y = 1; y <= alto; y++) hueco(o, p.getX(), s.y + y, p.getZ(), a == 0 || a == 7 || y == alto ? b(Blocks.STRIPPED_SPRUCE_LOG) : cuadro(Math.floorMod(cual * 3 + d.ordinal(), 6), a - 1, y - 1, 6, alto - 1));
        });
    }

    /** Un cuadro pintado a brocha gorda: 0, tumbas; 1, viento; 2, lluvia de grasa; 3, oro; 4, llamas; 5, bosque y sangre. */
    static BlockState cuadro(int cual, int a, int y, int ancho, int alto) {
        double u = a / (double) Math.max(1, ancho - 1), v = y / (double) Math.max(1, alto - 1);
        return b(switch (cual) {
            case 0 -> v < 0.3 ? Blocks.GRAY_CONCRETE : v < 0.65 && Math.floorMod(a, 3) == 1 ? Blocks.STONE : v < 0.5 && Math.floorMod(a, 3) == 1 ? Blocks.STONE : Blocks.LIGHT_GRAY_CONCRETE;
            case 1 -> Math.sin(u * 5 + v * 9) > 0.35 ? Blocks.MAGENTA_TERRACOTTA : Math.sin(u * 5 + v * 9) > -0.3 ? Blocks.PURPLE_TERRACOTTA : Blocks.BLACK_CONCRETE;
            case 2 -> v < 0.25 ? Blocks.BROWN_CONCRETE : Math.floorMod(a * 2 + y, 5) == 0 ? Blocks.YELLOW_TERRACOTTA : Blocks.BROWN_TERRACOTTA;
            case 3 -> v < 0.35 + 0.5 * Math.abs(Math.sin(u * 7)) ? (Math.floorMod(a + y, 3) == 0 ? Blocks.YELLOW_CONCRETE : Blocks.ORANGE_TERRACOTTA) : Blocks.BLACK_TERRACOTTA;
            case 4 -> v < 0.3 + 0.45 * Math.abs(Math.sin(u * 9 + 1)) ? (v < 0.25 ? Blocks.YELLOW_CONCRETE : Blocks.ORANGE_CONCRETE) : Blocks.RED_TERRACOTTA;
            default -> v < 0.25 ? Blocks.RED_CONCRETE : Math.floorMod(a, 3) == 0 ? Blocks.BLACK_CONCRETE : v > 0.75 ? Blocks.BLACK_CONCRETE : Blocks.CYAN_TERRACOTTA;
        });
    }

    /** Sobre el vacío: dos pasarelas gemelas que cuelgan de la misma viga, con un telón que corta cada tramo y su torno en la de enfrente. */
    private static void pasarelas(Obra o, Sala s) {
        int punta = Contrapeso.PUNTA, lado = Contrapeso.LADO, mitad = Contrapeso.MITAD;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -punta + 1; z <= punta - 1; z++) {
            for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(s.x + x, s.y - y, s.z + z);
            boolean pasa = Math.abs(Math.abs(x) - lado) <= mitad, descanso = false;
            for (int d : Contrapeso.DESCANSOS) descanso |= Math.abs(z - d) <= 1 && Math.abs(Math.abs(x) - lado) <= mitad + 1;
            if (pasa || descanso) o.bloque(s.x + x, s.y, s.z + z, b(!pasa ? Blocks.DARK_OAK_PLANKS : Math.floorMod(z, 5) == 0 ? Blocks.DARK_OAK_WOOD : azar(x, z, 830, 6) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS));
        }
        // barandas de soga solo a trozos: se ve el fondo
        for (int l = -1; l <= 1; l += 2) for (int z = -punta + 1; z <= punta - 1; z++) for (int k = -1; k <= 1; k += 2) {
            int x = s.x + l * lado + k * (mitad + 1);
            if (Math.floorMod(z, 6) == 3) {
                for (int y = 0; y <= 17; y++) hueco(o, x, s.y + y, s.z + z, b(y == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.CHAIN));
            }
        }
        for (int z = -punta + 3; z <= punta - 1; z += 6) for (int x = -s.ancho - 6; x <= s.ancho + 6; x++) hueco(o, s.x + x, s.y + 18, s.z + Math.floorDiv(z, 6) * 6 + 3, tronco(Direction.Axis.X));
        for (int i = 0; i < Contrapeso.TELONES.length; i++) {
            int[] t = Contrapeso.TELONES[i];
            Puerta p = new Puerta(Contrapeso.telon(i), Puerta.Tipo.TELON, false);
            for (int a = -mitad; a <= mitad; a++) for (int y = 1; y <= 5; y++) p.celdas.add(BlockPos.asLong(s.x + t[0] * lado + a, s.y + y, s.z + t[1]));
            if (o.puertas.put(p.id, p) != null) throw new IllegalStateException("hay dos salas con pasarelas");
            o.poner(p, false);
            for (int a = -mitad - 1; a <= mitad + 1; a++) o.bloque(s.x + t[0] * lado + a, s.y + 6, s.z + t[1], tronco(Direction.Axis.X));
            // el torno, en un saliente de la otra
            int tx = s.x - t[0] * (lado + mitad + 1), tz = s.z + t[1] - 2;
            o.bloque(tx, s.y, tz, b(Blocks.DARK_OAK_PLANKS));
            o.bloque(tx, s.y + 1, tz, tramoya(t[0] > 0 ? Direction.EAST : Direction.WEST, 1));
            o.bloque(tx, s.y - 1, tz, b(Blocks.SHROOMLIGHT));
        }
        // a los lados, a distintas alturas, telas enormes a medio bajar y otras pasarelas a las que nadie llega
        for (int i = 0; i < 12; i++) {
            int l = i % 2 == 0 ? 1 : -1, x = s.x + l * (s.ancho + 7 + azar(i, 1, 831, 16)), z = s.z - 24 + i * 4, y0 = s.y - 12 + azar(i, 2, 832, 14), w = 4 + azar(i, 3, 833, 4), h = 9 + azar(i, 4, 834, 8);
            for (int a = -w; a <= w; a++) for (int y = 0; y <= h; y++) if (y > azar(x, z + a, 835, 3)) hueco(o, x, y0 + y, z + a, i % 3 == 0 ? telon() : Math.abs(a) == w || y == h ? b(Blocks.STRIPPED_SPRUCE_LOG) : cuadro(i % 6, a + w, y, w * 2 + 1, h + 1));
            cadena(o, x, y0 + h + 1, s.y + 22, z - w + 1);
            cadena(o, x, y0 + h + 1, s.y + 22, z + w - 1);
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -30; z <= 30; z++) hueco(o, s.x + l * (s.ancho + 26), s.y + 5, s.z + z, b(Math.floorMod(z, 10) == 0 ? Blocks.SHROOMLIGHT : Blocks.DARK_OAK_PLANKS));
        for (int i = 0; i < 18; i++) {
            int x = s.x - 4 + azar(i, 5, 836, 9), z = s.z - punta + 2 + i * 2, y = s.y - 6 - azar(i, 6, 837, 10);
            if (i % 2 == 0) x += (i % 4 == 0 ? 1 : -1) * 14;
            cadena(o, x, y + 1, s.y + 22, z);
            hueco(o, x, y, z, i % 3 == 0 ? comediante(cualquiera(x, z), i % 4) : i % 3 == 1 ? colgado() : tramoya(cualquiera(x, z), 0));
        }
    }

    /** El almacén: pasillos de estantes con pedazos de otros sitios y muñecos en fila. Unos cuantos no son de atrezo. */
    private static void trasto(Obra o, Sala s) {
        for (int z = -s.largo + 6; z <= s.largo - 7; z += 7) for (int l = -1; l <= 1; l += 2) for (int a = 10; a <= 16; a++) {
            int x = s.x + l * a, pz = s.z + z;
            if (s.borde(x, pz) > -3 || !o.libreDePaso(x, s.y, pz, 1)) continue;
            boolean poste = a == 10 || a == 16;
            for (int y = 1; y <= 7; y++) {
                if (poste) o.bloque(x, s.y + y, pz, b(Blocks.STRIPPED_DARK_OAK_LOG));
                else if (y % 3 == 0) o.bloque(x, s.y + y, pz, b(Blocks.DARK_OAK_PLANKS));
                else if (y % 3 == 1) {
                    int q = Tema.azar(x, y, pz, 840, 12);
                    o.bloque(x, s.y + y, pz, switch (q) {
                        case 0, 1 -> tramoya(Direction.NORTH, 3);
                        case 2 -> Registros.LAPIDA.get().de(Direction.NORTH, 1);
                        case 3 -> Registros.ESTATUA.get().de(Direction.NORTH, 0);
                        case 4 -> b(Registros.CAJONES.get());
                        case 5 -> Septimo.panoplia(x, pz, 2);
                        case 6 -> Registros.RECUERDO.get().de(Direction.NORTH, y % 4);
                        case 7 -> b(Blocks.BARREL);
                        case 8 -> tramoya(Direction.NORTH, 2);
                        case 9 -> b(Registros.PAPELES.get());
                        default -> comediante(cualquiera(x, pz + y), q % 4);
                    });
                }
            }
        }
        // en fila junto a la entrada, los que ya tienen papel
        for (int k = 0; k < 6; k++) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * (4 + k * 2), z = s.z - s.largo + 3;
            if (o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, comediante(Direction.SOUTH, (k + (l > 0 ? 0 : 1)) % 3));
        }
        // rayas de tiza en el suelo, por donde se los lleva
        for (int z = -s.largo + 2; z <= s.largo - 2; z++) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 7;
            if (s.dentro(x, s.z + z) && Math.floorMod(z, 5) < 3 && o.hay(x, s.y + 1, s.z + z).isAir()) o.bloque(x, s.y, s.z + z, b(Blocks.STRIPPED_BIRCH_WOOD));
        }
        bastidores(o, s, 7);
    }

    /** Detrás de los decorados: bastidores que entran por los dos lados, vistos por la lona, y un tabique en medio con ventanas para verse. Quien se vuelve ve lo pintado. */
    private static void bambalinas(Obra o, Sala s) {
        for (int z = -19; z <= 17; z++) for (int y = 1; y <= 8; y++) {
            boolean ventana = Math.floorMod(z, 6) >= 2 && Math.floorMod(z, 6) <= 4 && y >= 2 && y <= 4;
            o.bloque(s.x, s.y + y, s.z + z, ventana ? b(Blocks.IRON_BARS) : Math.floorMod(z, 6) == 0 || y == 8 ? b(Blocks.STRIPPED_DARK_OAK_LOG) : lona());
        }
        int n = 0;
        for (int z = -16; z <= 14; z += 5, n++) for (int l = -1; l <= 1; l += 2) {
            // unos salen del muro y otros del tabique: hay que ir haciendo eses
            boolean fuera = (n + (l > 0 ? 0 : 1)) % 2 == 0;
            for (int a = fuera ? 6 : 1; a <= (fuera ? s.ancho : 8); a++) for (int y = 1; y <= 9; y++) {
                int x = s.x + l * a, pz = s.z + z;
                boolean canto = a == (fuera ? 6 : 8) || y == 9;
                if (!o.hay(x, s.y + y, pz).isAir()) continue;
                o.bloque(x, s.y + y, pz, canto ? b(Blocks.STRIPPED_SPRUCE_LOG) : lona());
                hueco(o, x, s.y + y, pz + 1, canto ? b(Blocks.AIR) : cuadro((n * 2 + (l > 0 ? 0 : 1)) % 6, a - 1, y - 1, 8, 8));
            }
            int px = s.x + l * (fuera ? 4 : 11);
            hueco(o, px, s.y + 10, s.z + z, b(Blocks.SHROOMLIGHT));
            cadena(o, px, s.y + 11, s.y + s.muro, s.z + z);
            int bx = s.x + l * (fuera ? 12 : 2), bz = s.z + z - 2;
            if (o.libre(s, bx, bz, 0)) o.bloque(bx, s.y + 1, bz, n % 3 == 0 ? tramoya(cualquiera(bx, bz), 1) : n % 3 == 1 ? comediante(l > 0 ? Direction.WEST : Direction.EAST, 2) : tramoya(cualquiera(bx, bz), 3));
        }
    }

    // --- 3. La compañía ----------------------------------------------------------------------------------

    private static void ruedaDeCarro(Obra o, int x, int y, int z, int r) {
        for (int a = -r; a <= r; a++) for (int k = -r; k <= r; k++) {
            double d = Math.hypot(a, k);
            if (d <= r + 0.3 && (d > r - 0.8 || a == 0 || k == 0)) o.bloque(x, y + k, z + a, b(d < 1 ? Blocks.IRON_BLOCK : Blocks.DARK_OAK_PLANKS));
        }
    }

    /** El campamento de los cómicos: su carro, que se abre en escenario, hogueras, ropa tendida y baúles. Todo bajo una carpa a rayas. */
    private static void carromato(Obra o, Sala s) {
        int cx = s.x - 11, cz = s.z + 3;
        for (int x = -4; x <= 4; x++) for (int z = -6; z <= 6; z++) {
            boolean pared = x == -4 || Math.abs(z) == 6;
            o.bloque(cx + x, s.y + 3, cz + z, b(Math.floorMod(z, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Blocks.SPRUCE_PLANKS));
            for (int y = 4; y <= 8; y++) if (pared) o.bloque(cx + x, s.y + y, cz + z, y == 6 && Math.floorMod(x + z, 3) == 0 ? b(Blocks.SHROOMLIGHT) : b(Math.abs(z) == 6 && x == 4 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.RED_TERRACOTTA));
            // techo de tonel, a rayas
            int alza = (int) Math.round(Math.sqrt(Math.max(0, 25 - x * x)) * 0.6);
            for (int y = 8; y <= 8 + alza; y++) if (y == 8 + alza || Math.abs(z) == 6) o.bloque(cx + x, s.y + y, cz + z, b(Math.floorMod(z, 4) < 2 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL));
        }
        // la boca, hacia la explanada: cortinas recogidas, candilejas y tres que esperan su turno
        for (int z = -5; z <= 5; z++) for (int y = 4; y <= 8; y++) if (Math.abs(z) >= 4 || y == 8) o.bloque(cx + 4, s.y + y, cz + z, telon());
        for (int z = -3; z <= 3; z += 3) o.bloque(cx + 4, s.y + 4, cz + z, tramoya(Direction.WEST, 2));
        for (int z = -2; z <= 2; z += 2) o.bloque(cx + 1, s.y + 4, cz + z, comediante(Direction.EAST, z == 0 ? 2 : z < 0 ? 0 : 1));
        for (int l = -1; l <= 1; l += 2) for (int k = -1; k <= 1; k += 2) ruedaDeCarro(o, cx + l * 5, s.y + 3, cz + k * 4, 2);
        for (int z = 7; z <= 12; z++) o.bloque(cx, s.y + 1 + (12 - z) / 3, cz + z, tronco(Direction.Axis.Z));
        // carpa: postes en corro y tela a rayas desde el muro hasta el mástil
        double r = Math.min(s.ancho, s.largo);
        for (int x = -s.ancho - 1; x <= s.ancho + 1; x++) for (int z = -s.largo - 1; z <= s.largo + 1; z++) {
            double d = Math.hypot(x, z);
            if (d > r + 1.5 || d < 2.4) continue;
            int alto = s.muro + (int) Math.round((1 - d / (r + 1)) * 9);
            boolean raya = Math.floorMod((int) Math.floor((Math.atan2(z, x) + Math.PI) * 12 / Math.PI), 2) == 0;
            for (int y = alto; y <= alto + 1; y++) hueco(o, s.x + x, s.y + y, s.z + z, b(raya ? Blocks.RED_WOOL : Blocks.WHITE_WOOL));
        }
        // la lámpara del medio
        for (int y = s.muro + 3; y <= s.muro + 9; y++) hueco(o, s.x, s.y + y, s.z, b(Blocks.CHAIN));
        for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) if (Math.abs(a) + Math.abs(c) == 2 || a == 0 && c == 0) hueco(o, s.x + a, s.y + s.muro + 2, s.z + c, b(Blocks.SHROOMLIGHT));
        // hogueras con quien se calienta, y ropa tendida
        for (int[] f : new int[][] {{8, -7}, {9, 8}}) {
            int x = s.x + f[0], z = s.z + f[1];
            if (!o.libre(s, x, z, 1)) continue;
            o.bloque(x, s.y, z, b(Registros.RESCOLDO.get()));
            o.bloque(x, s.y + 1, z, b(Registros.LLAMA.get()));
            for (Direction d : Direction.Plane.HORIZONTAL) hueco(o, x + d.getStepX() * 2, s.y + 1, z + d.getStepZ() * 2, d == Direction.NORTH ? b(Blocks.BARREL) : butaca(d.getOpposite(), d == Direction.EAST ? 1 : 0));
        }
        for (int z = -3; z <= 5; z++) {
            int x = s.x + 14;
            if (Math.abs(z - 1) == 4) for (int y = 1; y <= 5; y++) hueco(o, x, s.y + y, s.z + z, b(Blocks.STRIPPED_DARK_OAK_LOG));
            else {
                hueco(o, x, s.y + 5, s.z + z, tronco(Direction.Axis.Z));
                if (z % 2 != 0) for (int y = 3; y <= 4; y++) hueco(o, x, s.y + y, s.z + z, b(z == 1 ? Blocks.BLACK_WOOL : z < 1 ? Blocks.BROWN_WOOL : Blocks.GRAY_WOOL));
            }
        }
        // el arcón de los papeles, con caretas alrededor
        for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y + 1, s.z + 9, b(x == 0 ? Registros.CAJONES.get() : Blocks.BARREL));
        o.bloque(s.x, s.y + 2, s.z + 9, tramoya(Direction.NORTH, 3));
        for (int l = -1; l <= 1; l += 2) hueco(o, s.x + l * 2, s.y + 1, s.z + 9, tramoya(Direction.NORTH, 3));
    }

    /** Un corral de comedias: patio empedrado, dos pisos de galerías llenas de muñecos y, al fondo, el tablado con su boca de telón. */
    private static void corral(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z, f = s.ancho - Math.abs(x);
            if (!s.dentro(px, pz)) continue;
            if (f <= 4 && z < s.largo - 3) {
                // galerías a los lados: barandilla, público y arcos de madera
                for (int piso = 0; piso < 2; piso++) {
                    int y = s.y + 5 + piso * 5;
                    o.bloque(px, y, pz, b(Blocks.SPRUCE_PLANKS));
                    if (f == 4) {
                        o.bloque(px, y + 1, pz, b(Blocks.DARK_OAK_FENCE));
                        if (Math.floorMod(z, 6) == 0) for (int k = 1; k < 5; k++) o.bloque(px, y + k, pz, b(Blocks.STRIPPED_DARK_OAK_LOG));
                    } else if (f == 3 || f == 1) {
                        int q = azar(px, pz + piso * 7, 850, 12);
                        if (q < 9) o.bloque(px, y + 1, pz, butaca(x > 0 ? Direction.WEST : Direction.EAST, q < 5 ? 1 : q < 8 ? 2 : 0));
                    }
                }
                if (f == 4 && Math.floorMod(z, 6) == 0) for (int k = 1; k < 5; k++) o.bloque(px, s.y + k, pz, b(k == 4 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_LOG));
                else if (f == 1 && Math.floorMod(z, 3) == 1 && o.libreDePaso(px, s.y, pz, 0) && o.hay(px, s.y + 1, pz).isAir()) o.bloque(px, s.y + 1, pz, Math.floorMod(z, 6) == 1 ? b(Blocks.BARREL) : comediante(x > 0 ? Direction.WEST : Direction.EAST, 2));
            }
        }
        // la boca: dos columnas, el telón recogido arriba y a los lados, y una careta enorme que se ríe
        int bz = s.z + 2;
        for (int l = -1; l <= 1; l += 2) {
            for (int y = 1; y <= 13; y++) for (int a = 16; a <= 17; a++) o.bloque(s.x + l * a, s.y + y, bz, b(y % 5 == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.STRIPPED_DARK_OAK_LOG));
            for (int y = 2; y <= 12; y++) for (int a = 15 - Math.max(0, y - 7) / 2; a <= 15; a++) o.bloque(s.x + l * a, s.y + y, bz + 1, telon());
        }
        for (int x = -17; x <= 17; x++) for (int y = 11 + (Math.floorMod(x, 6) < 3 ? 0 : 1); y <= 13; y++) o.bloque(s.x + x, s.y + y, bz, telon());
        for (int a = -4; a <= 4; a++) for (int k = -5; k <= 4; k++) {
            if (a * a / 18.0 + k * k / 27.0 > 1) continue;
            boolean ojo = k == 1 && Math.abs(a) >= 1 && Math.abs(a) <= 2, boca = k == -3 && Math.abs(a) <= 1 || k == -2 && Math.abs(a) == 2;
            o.bloque(s.x + a, s.y + 13 + k, bz - 1, b(ojo || boca ? Blocks.BLACK_CONCRETE : Blocks.SMOOTH_QUARTZ));
        }
        for (int x = -14; x <= 14; x += 4) if (Math.abs(x) > 2) hueco(o, s.x + x, s.y + 2, s.z + 4, tramoya(Direction.SOUTH, 2));
        // bancos del patio
        for (int z = -s.largo + 6; z <= -7; z += 4) for (int x = 5; x <= 13; x++) for (int l = -1; l <= 1; l += 2) {
            int px = s.x + l * x, pz = s.z + z;
            if (x % 5 == 4 || !o.libre(s, px, pz, 0)) continue;
            o.bloque(px, s.y + 1, pz, butaca(Direction.SOUTH, azar(px, pz, 851, 9) < 3 ? 0 : azar(px, pz, 851, 9) < 6 ? 1 : azar(px, pz, 851, 9) < 8 ? 2 : 3));
        }
    }

    /** Los tres decorados de la obra y el último, en el que salen ellos. Cada uno, un telón de fondo y algún bulto a los lados del tablado. */
    private static void actos(Obra o, Sala s) {
        int fondo = s.z + 15;
        String[] nombres = {"acto_uno", "acto_dos", "acto_tres", "acto_fin"};
        for (int i = 0; i < nombres.length; i++) {
            Map<Long, BlockState> m = new LinkedHashMap<>();
            for (int x = -16; x <= 16; x++) for (int y = 0; y <= 9; y++) m.put(BlockPos.asLong(s.x + x, s.y + 2 + y, fondo), telonDe(i, x, y));
            for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 2; k++) {
                // bultos recortados: el mismo a los dos lados, como quien no tiene más tela
                int bx = s.x + l * 15, z = s.z + 6 + k * 6;
                for (int y = 0; y < 4 + k * 2; y++) m.put(BlockPos.asLong(bx, s.y + 2 + y, z), b(switch (i) {
                    case 0 -> y == 3 + k * 2 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.GRAY_CONCRETE;
                    case 1 -> y % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.ORANGE_TERRACOTTA;
                    case 2 -> y > 2 ? Blocks.BLACK_WOOL : Blocks.BROWN_TERRACOTTA;
                    default -> Registros.TELON.get();
                }));
            }
            o.decorado(nombres[i], m);
        }
    }

    private static BlockState telonDe(int acto, int x, int y) {
        Block q = switch (acto) {
            // tumbas, árboles secos y una luna mal cortada
            case 0 -> Math.hypot(x - 9, y - 7) < 1.8 ? Blocks.SMOOTH_QUARTZ : y < 2 ? Blocks.GRAY_CONCRETE : y < 4 && Math.floorMod(x, 5) < 3 || y == 4 && Math.floorMod(x, 5) == 1 ? Blocks.STONE : x == -9 || x == 2 && y < 8 || y > 5 && Math.abs(x + 9) == y - 5 || y > 4 && y < 8 && Math.abs(x - 2) == y - 4 ? Blocks.BLACK_CONCRETE : Blocks.LIGHT_GRAY_CONCRETE;
            // torres de oro y monedas que caen
            case 1 -> y < 3 + Math.floorMod(Math.floorDiv(x + 20, 4) * 5, 6) ? (Math.floorMod(x, 4) == 1 && y % 2 == 1 ? Blocks.OCHRE_FROGLIGHT : Math.floorMod(x + y, 5) == 0 ? Blocks.ORANGE_TERRACOTTA : Blocks.YELLOW_CONCRETE) : Math.floorMod(x * 3 + y * 5, 11) == 0 ? Blocks.YELLOW_CONCRETE : Blocks.PURPLE_TERRACOTTA;
            // un río rojo y, detrás, árboles con cara
            case 2 -> y < 2 + (Math.sin(x * 0.8) > 0 ? 1 : 0) ? Blocks.RED_CONCRETE : Math.floorMod(x, 6) < 2 ? y == 6 ? Blocks.WHITE_CONCRETE : Blocks.BROWN_TERRACOTTA : y > 7 || Math.floorMod(x + y, 6) == 3 ? Blocks.BLACK_WOOL : Blocks.CYAN_TERRACOTTA;
            // este mismo tablado, y dos de espaldas
            default -> espaldas(x, y);
        };
        return b(q);
    }

    private static Block espaldas(int x, int y) {
        for (int l = -1; l <= 1; l += 2) {
            int a = Math.abs(x - l * 4), ancho = l > 0 ? 1 : 2;
            if (y >= 1 && y <= 2 && a <= 1 && a > 0) return Blocks.BROWN_CONCRETE;
            if (y >= 3 && y <= 5 && a <= ancho) return l > 0 ? Blocks.GRAY_TERRACOTTA : Blocks.BROWN_TERRACOTTA;
            if (y >= 6 && y <= 7 && a <= 1) return l > 0 ? Blocks.BLACK_CONCRETE : Blocks.TERRACOTTA;
        }
        if (Math.abs(x) >= 13 || y == 9) return Registros.TELON.get();
        return y == 0 ? Blocks.SPRUCE_PLANKS : y == 8 && Math.floorMod(x, 4) == 0 ? Blocks.OCHRE_FROGLIGHT : Math.floorMod(x, 3) == 0 && y < 7 ? Blocks.SMOOTH_QUARTZ : Blocks.BLACK_CONCRETE;
    }

    /** Un pasillo alfombrado y, al fondo, dos puertas iguales con un nombre borrado. */
    private static void camerinos(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) if (Math.abs(x) <= 1 || Math.abs(Math.abs(x) - 6) <= 1 && z > 0 || Math.abs(z) <= 1 && Math.abs(x) <= 7) o.bloque(s.x + x, s.y, s.z + z, telon());
        int fz = s.z + s.largo;
        for (int l = -1; l <= 1; l += 2) {
            for (int a = -2; a <= 2; a++) for (int y = 1; y <= 5; y++) o.bloque(s.x + l * 6 + a, s.y + y, fz, b(Math.abs(a) == 2 || y == 5 ? Blocks.OCHRE_FROGLIGHT : y == 4 && a == 0 ? Blocks.YELLOW_CONCRETE : Blocks.DARK_OAK_PLANKS));
            o.bloque(s.x + l * 6, s.y + 3, fz - 1, Registros.CARETA.get().de(Direction.NORTH, l > 0 ? 0 : 1));
            // se abren hacia dentro, y con ellas se va la careta
            Map<Long, BlockState> hoja = new LinkedHashMap<>();
            for (int a = -1; a <= 1; a++) for (int y = 1; y <= 4; y++) for (int z = -1; z <= 0; z++) hoja.put(BlockPos.asLong(s.x + l * 6 + a, s.y + y, fz + z), b(Blocks.AIR));
            o.decorado(l > 0 ? "camerino_uno" : "camerino_dos", hoja);
            hueco(o, s.x + l * 9, s.y + 1, fz - 1, comediante(Direction.NORTH, l > 0 ? 0 : 1));
            // tocadores con candilejas
            for (int z = -6; z <= 2; z += 4) {
                hueco(o, s.x + l * (s.ancho - 1), s.y + 1, s.z + z, b(Blocks.BARREL));
                hueco(o, s.x + l * (s.ancho - 1), s.y + 2, s.z + z, tramoya(l > 0 ? Direction.WEST : Direction.EAST, 2));
                hueco(o, s.x + l * (s.ancho - 3), s.y + 1, s.z + z, butaca(l > 0 ? Direction.EAST : Direction.WEST, 0));
            }
        }
        for (int y = 1; y <= 5; y++) o.bloque(s.x, s.y + y, fz, y == 3 ? b(Blocks.SHROOMLIGHT) : telon());
        o.bloque(s.x, s.y + 1, fz - 1, tramoya(Direction.NORTH, 3));
    }
}
