package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Cuarto.araña;
import static com.nueveabismos.circulo.Cuarto.cualquiera;
import static com.nueveabismos.circulo.Cuarto.escalera;
import static com.nueveabismos.circulo.Cuarto.estampa;
import static com.nueveabismos.circulo.Cuarto.oro;
import static com.nueveabismos.circulo.Cuarto.sitio;
import static com.nueveabismos.circulo.Cuarto.sitio2;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;
import static com.nueveabismos.circulo.Tercero.lejos;

import com.nueveabismos.Registros;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Los decorados de la segunda mitad del cuarto círculo, de la casa de empeños al tesoro. */
final class Hondura {
    private Hondura() {}

    static void apuntar() {
        Ganchos.accion("avenida", Avenida::new);
        Ganchos.accion("prensas", Prensas::new);
        Ganchos.adorno("empenos", Hondura::empenos);
        Ganchos.adorno("recuerdos", Hondura::recuerdos);
        Ganchos.adorno("tasacion", Hondura::tasacion);
        Ganchos.adorno("toma", Hondura::toma);
        Ganchos.adorno("acueducto", Hondura::acueducto);
        Ganchos.adorno("partidor", Hondura::partidor);
        Ganchos.adorno("crisol", Hondura::crisol);
        Ganchos.adorno("prensas", Hondura::prensas);
        Ganchos.adorno("pasarela", Hondura::pasarela);
        Ganchos.adorno("precios", Hondura::precios);
        Ganchos.adorno("camara", Hondura::camara);
        Ganchos.adorno("boveda_oro", Hondura::boveda);
        Ganchos.adorno("tesoro", Hondura::tesoro);
    }

    private static BlockState colada() { return b(Registros.COLADA.get()); }

    /** Bola de oro hueca, por si hay que colgarla. */
    private static void bola(Obra o, int cx, int cy, int cz, int r) {
        for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
            double d = Math.sqrt(x * x + y * y + z * z);
            if (d <= r + 0.3 && d > r - 1.2) o.bloque(cx + x, cy + y, cz + z, b(Tema.azar(cx + x, y, z, 260, 7) == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK));
        }
    }

    private static void cadena(Obra o, int x, int y0, int y1, int z) { for (int y = y0; y <= y1; y++) hueco(o, x, y, z, b(Blocks.CHAIN)); }

    /** Una balsa de oro fundido con pretil: nadie entra andando. */
    private static void balsa(Obra o, Sala s, int cx, int cz, int r) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            double d = Math.hypot(x, z);
            if (d > r + 0.3 || !o.libreDePaso(cx + x, s.y, cz + z, 0)) continue;
            if (d > r - 0.8) {
                o.bloque(cx + x, s.y + 1, cz + z, b(Registros.ORONEGRO.get()));
                o.bloque(cx + x, s.y + 2, cz + z, b(Blocks.POLISHED_BLACKSTONE_WALL));
            } else o.bloque(cx + x, s.y + 1, cz + z, colada());
        }
    }

    // --- La casa de empeños -----------------------------------------------------------------------------

    /** La tienda: el mostrador con su reja, las tres bolas de oro y las paredes llenas de lo que dejaron otros. */
    private static void empenos(Obra o, Sala s) {
        // tres bolas colgadas, la enseña del oficio
        for (int[] p : new int[][] {{0, -7, 9}, {-5, -7, 10}, {5, -7, 10}}) {
            bola(o, s.x + p[0], s.y + p[2] - 1, s.z + p[1], 1);
            cadena(o, s.x + p[0], s.y + p[2] + 1, s.y + s.muro, s.z + p[1]);
        }
        // el mostrador parte la sala y deja un hueco en medio
        for (int l = -1; l <= 1; l += 2) for (int x = 4; x <= s.ancho; x++) {
            int px = s.x + l * x, z = s.z + 7;
            boolean poste = (x - 4) % 5 == 0;
            o.bloque(px, s.y + 1, z, b(poste ? Blocks.GOLD_BLOCK : Registros.ORONEGRO.get()));
            for (int y = 2; y <= 6; y++) o.bloque(px, s.y + y, z, b(poste ? Blocks.STRIPPED_DARK_OAK_LOG : y == 6 ? Blocks.DARK_OAK_PLANKS : y == 2 && x % 5 == 1 ? Blocks.AIR : Registros.REJA.get()));
            o.bloque(px, s.y + 7, z, b(poste ? Blocks.OCHRE_FROGLIGHT : Blocks.GILDED_BLACKSTONE));
            if (!poste && x % 5 == 1) o.bloque(px, s.y + 2, z, b(Registros.BALANZA.get()));
        }
        for (int x = -3; x <= 3; x++) for (int y = 6; y <= 7; y++) o.bloque(s.x + x, s.y + y, s.z + 7, b(y == 6 ? Blocks.DARK_OAK_PLANKS : Blocks.GILDED_BLACKSTONE));
        // escaparates con recuerdos, y delante, los que se lo piensan
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 3; z <= 3; z += 4) {
            int x = s.x + l * 10, pz = s.z + z;
            if (!sitio(o, s, x, pz, 1)) continue;
            o.bloque(x, s.y + 1, pz, b(Registros.ORONEGRO.get()));
            o.bloque(x, s.y + 2, pz, estampa(Registros.RECUERDO, l < 0 ? Direction.EAST : Direction.WEST, azar(x, pz, 261, 4)));
            if (azar(pz, x, 262, 2) == 0 && sitio(o, s, x - l * 3, pz, 1)) o.bloque(x - l * 3, s.y + 1, pz, estampa(Registros.ANIMA, l < 0 ? Direction.WEST : Direction.EAST, azar(pz, 1, 263, 3)));
        }
        baldas(o, s, 2, 9, 0);
        for (int z = -s.largo + 6; z <= s.largo - 4; z += 11) for (int l = -1; l <= 1; l += 2) araña(o, s.x + l * 6, s.y + s.muro - 1, s.z + z, 2);
    }

    /** Baldas contra la pared, con género de todo tipo. {@code desde}: la fila en la que empiezan. */
    private static void baldas(Obra o, Sala s, int abajo, int arriba, int brillo) {
        arrimados(o, s, (p, d) -> {
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 1) || Lienzo.alto(o.hay(p.getX(), s.y, p.getZ())) != 1) return;
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            for (int y = 1; y <= arriba; y++) {
                int q = Tema.azar(a, y, d.get2DDataValue(), 264, 12);
                if (!o.hay(p.getX(), s.y + y, p.getZ()).isAir()) continue;
                o.bloque(p.getX(), s.y + y, p.getZ(), y == 1 || y % 3 == 0 ? b(y == 1 ? Registros.CAJETINES.get() : Blocks.DARK_OAK_PLANKS) : Math.floorMod(a, 6) == 0 ? b(Blocks.STRIPPED_DARK_OAK_LOG)
                        : y % 3 == 2 ? b(y < abajo ? Registros.CAJETINES.get() : Blocks.AIR)
                        : q < 3 + brillo ? estampa(Registros.RECUERDO, d.getOpposite(), q % 4) : q < 7 ? estampa(Registros.GENERO, d.getOpposite(), q % 3) : q < 9 ? vela(3) : q == 9 ? b(Registros.BALANZA.get()) : b(Registros.CAJONES.get()));
            }
        });
    }

    /** El almacén: calles de baldas y, entre rejas, dos ratos enteros de la vida de alguien, con su luz y todo. */
    private static void recuerdos(Obra o, Sala s) {
        baldas(o, s, 2, 9, 3);
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 3; z <= s.largo - 4; z++) {
            int x = s.x + l * 6, pz = s.z + z;
            if (Math.floorMod(z, 5) == 0 && sitio(o, s, x, pz, 1)) {
                o.bloque(x, s.y + 1, pz, b(Registros.ORONEGRO.get()));
                o.bloque(x, s.y + 2, pz, estampa(Registros.RECUERDO, l < 0 ? Direction.EAST : Direction.WEST, azar(x, pz, 265, 4)));
            }
        }
        cocina(o, s, s.x + 11, s.z - 12);
        orilla(o, s, s.x - 18, s.z - 12);
        // otros que ya vaciaron: la misma jaula, con el suelo limpio
        for (int l = -1; l <= 1; l += 2) jaula(o, s, l > 0 ? s.x + 11 : s.x - 18, s.z + 1, false);
        // urnas que cuelgan de lo alto, como lámparas
        for (int i = 0; i < 26; i++) {
            int x = s.x - s.ancho + 3 + azar(i, s.x, 266, s.ancho * 2 - 5), z = s.z - s.largo + 3 + azar(i, s.z, 267, s.largo * 2 - 5), y = s.y + 7 + azar(i, 3, 268, 5);
            if (!o.hay(x, y, z).isAir() || !o.hay(x, y + 1, z).isAir() || !o.hay(x, y - 1, z).isAir()) continue;
            o.bloque(x, y, z, estampa(Registros.RECUERDO, cualquiera(x, z), azar(x, z, 269, 4)));
            cadena(o, x, y + 1, s.y + s.muro, z);
        }
    }

    private static final int JAULA = 7;

    private static void jaula(Obra o, Sala s, int x0, int z0, boolean viva) {
        for (int x = 0; x <= JAULA; x++) for (int z = 0; z <= JAULA; z++) {
            boolean borde = x == 0 || z == 0 || x == JAULA || z == JAULA, poste = (x == 0 || x == JAULA) && (z == 0 || z == JAULA);
            o.bloque(x0 + x, s.y, z0 + z, b(borde ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE));
            for (int y = 1; y <= 5; y++) o.bloque(x0 + x, s.y + y, z0 + z, b(poste ? Blocks.GOLD_BLOCK : borde ? y == 5 ? Blocks.GILDED_BLACKSTONE : y == 1 && !viva ? Registros.CAJETINES.get() : Blocks.IRON_BARS : Blocks.AIR));
        }
        if (!viva) o.bloque(x0 + 4, s.y + 1, z0 + 4, estampa(Registros.GENERO, Direction.NORTH, 3));
    }

    /** Una cocina con la lumbre encendida, la mesa puesta para tres y una silla de más. */
    private static void cocina(Obra o, Sala s, int x0, int z0) {
        jaula(o, s, x0, z0, true);
        for (int x = 1; x < JAULA; x++) for (int z = 1; z < JAULA; z++) o.bloque(x0 + x, s.y, z0 + z, b(Blocks.OAK_PLANKS));
        for (int y = 1; y <= 4; y++) for (int z = 2; z <= 4; z++) o.bloque(x0 + 6, s.y + y, z0 + z, b(z == 3 && y < 3 ? y == 1 ? Blocks.CAMPFIRE : Blocks.AIR : Blocks.STONE_BRICKS));
        for (int z = 3; z <= 4; z++) {
            o.bloque(x0 + 3, s.y + 1, z0 + z, b(Blocks.OAK_FENCE));
            o.bloque(x0 + 3, s.y + 2, z0 + z, b(Blocks.BROWN_CARPET));
        }
        o.bloque(x0 + 2, s.y + 1, z0 + 4, b(Blocks.OAK_STAIRS).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        o.bloque(x0 + 3, s.y + 1, z0 + 5, b(Blocks.OAK_STAIRS).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        o.bloque(x0 + 3, s.y + 1, z0 + 2, b(Blocks.OAK_STAIRS));
        o.bloque(x0 + 5, s.y + 1, z0 + 6, b(Blocks.BARREL));
        o.bloque(x0 + 5, s.y + 2, z0 + 6, vela(2));
        o.bloque(x0 + 1, s.y + 1, z0 + 6, b(Blocks.HAY_BLOCK));
        o.bloque(x0 + 3, s.y + 4, z0 + 3, Segundo.colgado());
    }

    /** Un recodo de río al sol: el único verde que hay en todo el círculo. */
    private static void orilla(Obra o, Sala s, int x0, int z0) {
        jaula(o, s, x0, z0, true);
        for (int x = 1; x < JAULA; x++) for (int z = 1; z < JAULA; z++) {
            boolean agua = z + Math.sin(x * 0.9) > 4;
            o.bloque(x0 + x, s.y, z0 + z, b(agua ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.MOSS_BLOCK));
            if (agua) o.bloque(x0 + x, s.y - 1, z0 + z, b(Blocks.SEA_LANTERN));
            else if (azar(x, z, 270, 3) == 0) o.bloque(x0 + x, s.y + 1, z0 + z, b(azar(z, x, 271, 2) == 0 ? Blocks.OXEYE_DAISY : Blocks.SHORT_GRASS));
        }
        for (int y = 1; y <= 3; y++) o.bloque(x0 + 5, s.y + y, z0 + 1, b(Blocks.OAK_LOG));
        for (int x = 4; x <= 6; x++) for (int z = 1; z <= 2; z++) hueco(o, x0 + x, s.y + 4, z0 + z, b(Blocks.OAK_LEAVES).setValue(BlockStateProperties.PERSISTENT, true));
        o.bloque(x0 + 3, s.y + 5, z0 + 3, b(Blocks.SEA_LANTERN));
    }

    /** Una sala redonda para mirar de cerca: la lupa en lo alto, y alrededor los que tasan. */
    private static void tasacion(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            int px = s.x + x, pz = s.z + z;
            if (d > 5.4 && d < 6.4 || d > 12.4 && d < 13.4 || d < 13 && d > 6 && (x == 0 || z == 0)) o.bloque(px, s.y, pz, b(Blocks.GILDED_BLACKSTONE));
            if (d < 2.4) o.bloque(px, s.y, pz, b(Registros.CUNO.get()));
            // el estrado corrido
            if (s.borde(px, pz) > 0 || d < 20 || !o.libreDePaso(px, s.y, pz, 1) || escalera(o, s, px, pz)) continue;
            for (int y = 1; y <= 3; y++) o.bloque(px, s.y + y, pz, b(y == 3 ? Blocks.POLISHED_BLACKSTONE : Tema.azar(px, y, pz, 272, 3) == 0 ? Registros.ORONEGRO.get() : Registros.CAJETINES.get()));
        }
        for (int i = 0; i < 40; i++) {
            double g = 2 * Math.PI * i / 40;
            int x = s.x + (int) Math.round(Math.cos(g) * 21), z = s.z + (int) Math.round(Math.sin(g) * 21);
            if (!o.hay(x, s.y + 3, z).is(Blocks.POLISHED_BLACKSTONE) || !o.hay(x, s.y + 4, z).isAir()) continue;
            int q = azar(x, z, 273, 8);
            Direction d = Direction.getNearest(s.x - x, 0, s.z - z);
            o.bloque(x, s.y + 4, z, q < 4 ? estampa(Registros.POSTOR, d, q % 3) : q == 4 ? b(Registros.BALANZA.get()) : q == 5 ? vela(4) : estampa(Registros.RECUERDO, d, q % 4));
        }
        // la lupa: aro de oro, cristal y mango, colgada de tres cadenas
        int y = s.y + 11;
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double d = Math.hypot(x, z);
            if (d <= 6.6 && d > 5.4) for (int k = 0; k <= 1; k++) o.bloque(s.x + x, y + k, s.z + z, oro(x, k, z));
            else if (d <= 5.4) o.bloque(s.x + x, y, s.z + z, b(d < 1.5 ? Blocks.SEA_LANTERN : Blocks.LIGHT_BLUE_STAINED_GLASS));
        }
        for (int k = 7; k <= 15; k++) for (int a = 0; a <= 1; a++) o.bloque(s.x + k, y + a, s.z, b(k < 9 ? Blocks.GOLD_BLOCK : Blocks.STRIPPED_DARK_OAK_WOOD));
        for (int i = 0; i < 3; i++) {
            double g = i * Math.PI * 2 / 3 + 0.5;
            cadena(o, s.x + (int) Math.round(Math.cos(g) * 6), y + 2, s.y + s.muro, s.z + (int) Math.round(Math.sin(g) * 6));
        }
        for (int i = 0; i < 6; i++) araña(o, s.x + (int) Math.round(Math.cos(i * 1.047 + 0.4) * 16), s.y + s.muro - 1, s.z + (int) Math.round(Math.sin(i * 1.047 + 0.4) * 16), 4);
    }

    // --- Los acueductos ---------------------------------------------------------------------------------

    /** Una cara en el muro que escupe oro en su balsa. */
    private static void mascaron(Obra o, int cx, int cy, int cz, Direction hacia, int suelo) {
        Direction l = hacia.getClockWise();
        for (int a = -3; a <= 3; a++) for (int y = -3; y <= 4; y++) {
            if (Math.abs(a) + Math.abs(y) > 5) continue;
            boolean ojo = Math.abs(a) == 2 && y == 1, boca = Math.abs(a) <= 1 && y <= -1 && y >= -2, frente = Math.abs(a) <= 1 && y == 0;
            for (int k = 0; k <= (frente ? 2 : 1); k++) o.bloque(cx + l.getStepX() * a + hacia.getStepX() * k, cy + y, cz + l.getStepZ() * a + hacia.getStepZ() * k,
                    ojo && k == 1 ? b(Blocks.SHROOMLIGHT) : boca ? colada() : oro(a, y, k));
        }
        for (int y = cy - 2; y > suelo; y--) for (int a = -1; a <= 1; a++) for (int k = 2; k <= 3; k++) o.bloque(cx + l.getStepX() * a + hacia.getStepX() * k, y, cz + l.getStepZ() * a + hacia.getStepZ() * k, colada());
    }

    private static void rueda(Obra o, int cx, int cy, int cz, int r, boolean enX) {
        for (int a = -r; a <= r; a++) for (int y = -r; y <= r; y++) {
            double d = Math.hypot(a, y);
            if (d > r + 0.3) continue;
            boolean aro = d > r - 0.8, radio = a == 0 || y == 0;
            if (aro || radio) o.bloque(cx + (enX ? a : 0), cy + y, cz + (enX ? 0 : a), aro ? b(Blocks.GOLD_BLOCK) : b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
    }

    private static void toma(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) {
            balsa(o, s, s.x + l * 14, s.z, 4);
            mascaron(o, s.x + l * 18, s.y + 8, s.z, l < 0 ? Direction.EAST : Direction.WEST, s.y);
        }
        // la rueda de la toma, encima de la salida
        rueda(o, s.x, s.y + 9, s.z + s.largo - 1, 3, true);
        for (int x = -4; x <= 4; x++) for (int y = 1; y <= 6; y++) if (Math.abs(x) == 4) o.bloque(s.x + x, s.y + y, s.z + s.largo - 1, b(y == 6 ? Blocks.SHROOMLIGHT : Registros.ORONEGRO.get()));
        for (int z = -s.largo; z <= s.largo; z++) for (int l = -3; l <= 3; l += 6) if (!o.hay(s.x + l, s.y, s.z + z).isAir()) o.bloque(s.x + l, s.y, s.z + z, b(Blocks.GILDED_BLACKSTONE));
        // colada que se derrama por fuera, hasta lo hondo
        for (int i = 0; i < 8; i++) {
            double g = i * 0.785 + 0.39;
            int x = s.x + (int) Math.round(Math.cos(g) * 24), z = s.z + (int) Math.round(Math.sin(g) * 22);
            if (!Segundo.fuera(o, x, z, 3)) continue;
            for (int y = 3; y >= -20; y--) for (int a = 0; a <= 1; a++) lejos(o, x + a, s.y + y, z, y == 3 ? b(Blocks.GILDED_BLACKSTONE) : colada());
        }
    }

    /** Los dos canales, con sus pretiles, sus esclusas y sus ruedas; debajo, la arcada; y a lo lejos, otros como este. */
    private static void acueducto(Obra o, Sala s) {
        for (int z = Avenida.DESDE; z <= Avenida.HASTA; z++) for (int l = -1; l <= 1; l += 2) for (int x : new int[] {3, 9}) {
            boolean poste = Math.floorMod(z, 7) == 0;
            o.bloque(s.x + l * x, s.y + 1, s.z + z, b(poste ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_WALL));
            if (poste) o.bloque(s.x + l * x, s.y + 2, s.z + z, b(x == 9 ? Blocks.SHROOMLIGHT : Blocks.GOLD_BLOCK));
        }
        // en los extremos no se puede uno caer por el hueco de en medio, ni por los lados
        for (int x = -2; x <= 2; x++) for (int z : new int[] {-33, 34}) o.bloque(s.x + x, s.y + 1, s.z + z, b(Blocks.POLISHED_BLACKSTONE_WALL));
        for (int z = -s.largo; z <= s.largo; z++) if (z < Avenida.DESDE || z > Avenida.HASTA) for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l * 9, s.y + 1, s.z + z, b(Blocks.POLISHED_BLACKSTONE_WALL));
        // el lecho está quemado por donde pasa siempre
        for (int z = Avenida.DESDE; z <= Avenida.HASTA; z++) for (int l = -1; l <= 1; l += 2) for (int x = 5; x <= 7; x++) {
            int q = Tema.azar(x * l, 0, s.z + z, 274, 7);
            if (q < 3) o.bloque(s.x + l * x, s.y, s.z + z, b(q == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GILDED_BLACKSTONE));
        }
        for (String e : Avenida.ESCLUSAS) {
            long c = o.puertas.get(e).celdas.getLong(0);
            int z = BlockPos.getZ(c), l = BlockPos.getX(c) < s.x ? -1 : 1;
            for (int x = 3; x <= 9; x++) for (int y = 1; y <= 6; y++) {
                boolean poste = x == 3 || x == 9;
                if (poste && y <= 5 || y == 4 || y == 5) o.bloque(s.x + l * x, s.y + y, z, y == 5 ? oro(x, y, z) : b(poste ? Blocks.POLISHED_BASALT : Registros.ORONEGRO.get()));
                else if (y == 6 && poste) o.bloque(s.x + l * x, s.y + y, z, b(Blocks.SHROOMLIGHT));
            }
        }
        for (int z : Avenida.RUEDAS) {
            for (int y = 1; y <= 2; y++) o.bloque(s.x - 3, s.y + y, s.z + z, b(Registros.ORONEGRO.get()));
            rueda(o, s.x - 3, s.y + 3, s.z + z, 1, false);
        }
        for (String p : Avenida.PALANCAS) {
            BlockPos q = o.palancas.get(p);
            for (int y = s.y; y >= s.y - 26; y--) o.bloque(q.getX(), y, q.getZ(), b(Blocks.POLISHED_BASALT));
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x != 0 || z != 0) o.bloque(q.getX() + x, q.getY() - 1, q.getZ() + z, b(x != 0 && z != 0 ? Blocks.GOLD_BLOCK : Blocks.GILDED_BLACKSTONE));
        }
        for (int l = -1; l <= 1; l += 2) arcada(o, s, s.x + l * 6, 3, s.y - 3, -s.largo, s.largo, false);
        arcada(o, s, s.x + 38, 2, s.y + 7, -s.largo - 14, s.largo + 10, true);
        arcada(o, s, s.x - 36, 2, s.y - 9, -s.largo - 10, s.largo + 14, true);
        arcada(o, s, s.x - 58, 3, s.y + 14, -s.largo - 6, s.largo + 6, true);
    }

    /** Pilas y arcos bajo una obra larga. {@code llena}: además lleva su canal, con el oro corriendo, y una fuga que cae. */
    private static void arcada(Obra o, Sala s, int cx, int mitad, int y, int z0, int z1, boolean llena) {
        for (int z = z0; z <= z1; z++) {
            int fase = Math.floorMod(z, 14) - 7;
            double arco = Math.sqrt(Math.max(0, 36 - fase * fase));
            int baja = fase == -7 || Math.abs(fase) >= 6 ? 26 : (int) Math.round(7 - arco);
            for (int x = -mitad; x <= mitad; x++) {
                for (int k = 0; k <= baja; k++) lejos(o, cx + x, y - k, s.z + z, b(k == 7 ? Blocks.GILDED_BLACKSTONE : Tema.azar(cx + x, k, z, 275, 6) == 0 ? Registros.ORONEGRO.get() : Blocks.POLISHED_BLACKSTONE_BRICKS));
                if (llena) lejos(o, cx + x, y + 1, s.z + z, Math.abs(x) == mitad ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : colada());
            }
            if (llena && Math.floorMod(z, 42) == 5) for (int k = 1; k <= 34; k++) lejos(o, cx + (cx < s.x ? mitad + 1 : -mitad - 1), y + 1 - k, s.z + z, colada());
        }
    }

    /** Donde se reparte: la fuente de cuatro caños en medio, los regueros del suelo y el sumidero. */
    private static void partidor(Obra o, Sala s) {
        int fz = s.z - 5;
        balsa(o, s, s.x, fz, 4);
        for (int y = 1; y <= 8; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (x == 0 || z == 0) o.bloque(s.x + x, s.y + y, fz + z, y > 6 ? oro(x, y, z) : b(Registros.ORONEGRO.get()));
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (int k = 2; k <= 3; k++) o.bloque(s.x + d.getStepX() * k, s.y + 7, fz + d.getStepZ() * k, k == 2 ? b(Blocks.GOLD_BLOCK) : colada());
            for (int y = 2; y <= 6; y++) o.bloque(s.x + d.getStepX() * 3, s.y + y, fz + d.getStepZ() * 3, colada());
        }
        o.bloque(s.x, s.y + 9, fz, b(Blocks.SHROOMLIGHT));
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (Lienzo.alto(o.hay(px, s.y, pz)) != 1 || o.hay(px, s.y, pz).is(Registros.LOSA.get())) continue;
            double sumidero = Math.hypot(x, z - 8);
            boolean reguero = z == 2 && Math.abs(x) > 4 && Math.abs(x) < 11 || Math.abs(x) == 11 && z > 2 && z <= 8 || z == 8 && Math.abs(x) > 4 && Math.abs(x) < 12;
            if (reguero) o.bloque(px, s.y, pz, b(Blocks.RAW_GOLD_BLOCK));
            else if (sumidero > 3.6 && sumidero < 5) o.bloque(px, s.y, pz, b(Blocks.GOLD_BLOCK));
        }
        for (int l = -1; l <= 1; l += 2) mascaronBajo(o, s, l);
    }

    private static void mascaronBajo(Obra o, Sala s, int l) {
        // dos figuras sin cara, a los lados, que vierten lo que les queda
        int x = s.x + l * 16, z = s.z - 9;
        if (!o.libreDePaso(x, s.y, z, 2)) return;
        for (int y = 1; y <= 9; y++) for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (y > 2 || Math.abs(a) + Math.abs(c) < 3) o.bloque(x + a, s.y + y, z + c, b(y == 9 ? Blocks.GOLD_BLOCK : y > 6 ? Blocks.POLISHED_BLACKSTONE : Registros.ORONEGRO.get()));
        for (int k = 2; k <= 4; k++) o.bloque(x - l * k, s.y + 6, z, b(Blocks.POLISHED_BLACKSTONE));
        for (int y = 1; y <= 5; y++) o.bloque(x - l * 4, s.y + y, z, colada());
        for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (a != 0 || c != 0) o.bloque(x - l * 4 + a, s.y + 1, z + c, b(Blocks.POLISHED_BLACKSTONE_WALL));
    }

    // --- La ceca ----------------------------------------------------------------------------------------

    /** La cuchara, llena, colgada encima de la salida; hornos en la pared y chimeneas. */
    private static void crisol(Obra o, Sala s) {
        int cx = s.x, cy = s.y + 13, cz = s.z + 11;
        for (int x = -6; x <= 6; x++) for (int y = -6; y <= 2; y++) for (int z = -6; z <= 6; z++) {
            double d = y > 0 ? Math.hypot(x, z) : Math.sqrt(x * x + y * y + z * z);
            if (d <= 5.6 && d > 4.4) o.bloque(cx + x, cy + y, cz + z, y == 1 ? oro(x, y, z) : b(Tema.azar(x, y, z, 276, 4) == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_BASALT));
            else if (d <= 4.4 && y == 0) o.bloque(cx + x, cy + y, cz + z, colada());
        }
        for (int l = -1; l <= 1; l += 2) {
            for (int k = 5; k <= 8; k++) o.bloque(cx + l * k, cy, cz, b(Blocks.GOLD_BLOCK));
            cadena(o, cx + l * 8, cy + 1, s.y + s.muro, cz);
        }
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x, fase = Math.floorMod(a, 9);
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 2)) return;
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            // bocas de horno: el fuego queda metido en el muro
            if (fase >= 3 && fase <= 5) for (int y = 1; y <= 4; y++) o.bloque(x, s.y + y, z, b(y == 4 ? Blocks.GILDED_BLACKSTONE : y == 1 ? Blocks.MAGMA_BLOCK : Tema.azar(x, y, z, 277, 2) == 0 ? Blocks.SHROOMLIGHT : Blocks.ORANGE_STAINED_GLASS));
            else if (fase == 0) for (int y = 1; y < s.muro; y++) hueco(o, p.getX(), s.y + y, p.getZ(), b(y % 5 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BASALT));
        });
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z + 4);
            // donde caen los que bajan por el sumidero: una pila de monedas aplastadas
            if (d < 4.4 && !o.hay(s.x + x, s.y, s.z + z).isAir()) o.bloque(s.x + x, s.y, s.z + z, b(d < 3.4 ? Blocks.RAW_GOLD_BLOCK : Blocks.GILDED_BLACKSTONE));
        }
    }

    /** Las bancadas con el cuño, las campanas de las que bajan las prensas y la maquinaria de los lados. */
    private static void prensas(Obra o, Sala s) {
        int m = Prensas.MITAD, techo = s.y + s.muro;
        for (int f : Prensas.FILAS) {
            for (int k : Prensas.COLUMNAS) {
                for (int x = -m - 1; x <= m + 1; x++) for (int z = -m - 1; z <= m + 1; z++) {
                    int px = s.x + k + x, pz = s.z + f + z;
                    boolean borde = Math.abs(x) == m + 1 || Math.abs(z) == m + 1, marco = !borde && (Math.abs(x) == m || Math.abs(z) == m);
                    if (borde) for (int y = s.y + Prensas.ALTO; y < techo; y++) o.bloque(px, y, pz, b(y == s.y + Prensas.ALTO ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BASALT));
                    else o.bloque(px, s.y, pz, b(marco ? Blocks.GILDED_BLACKSTONE : (x + z) % 2 == 0 ? Registros.CUNO.get() : Blocks.GOLD_BLOCK));
                }
            }
            // guías entre prensa y prensa: dos postes que no dejan pasar de largo
            for (int l = -1; l <= 1; l += 2) for (int c = -1; c <= 1; c += 2) {
                for (int y = 1; y < Prensas.ALTO; y++) o.bloque(s.x + l * 4, s.y + y, s.z + f + c * m, b(y % 4 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BASALT));
            }
            // y por los lados, engranajes hasta el muro
            for (int l = -1; l <= 1; l += 2) for (int x = 12; x <= s.ancho; x++) for (int z = -m; z <= m; z++) for (int y = 1; y <= 5; y++)
                o.bloque(s.x + l * x, s.y + y, s.z + f + z, b(y == 5 ? Blocks.POLISHED_BLACKSTONE : y == 3 && z % 2 == 0 ? Blocks.GOLD_BLOCK : y == 1 ? Blocks.CHISELED_DEEPSLATE : Tema.azar(x, y, z, 278, 3) == 0 ? Registros.ORONEGRO.get() : Blocks.POLISHED_BASALT));
        }
        // lo que ya está acuñado, a la salida, y los que esperan, a la entrada
        for (int x = -10; x <= 10; x += 2) {
            if (Math.abs(x) < 5) continue;
            if (sitio(o, s, s.x + x, s.z + s.largo - 2, 1)) o.bloque(s.x + x, s.y + 1, s.z + s.largo - 2, estampa(Registros.MONEDAS, cualquiera(x, 3), 1 + azar(x, 5, 279, 2)));
            if (sitio(o, s, s.x + x, s.z - s.largo + 2, 1)) o.bloque(s.x + x, s.y + 1, s.z - s.largo + 2, estampa(Registros.ANIMA, Direction.SOUTH, azar(x, 6, 280, 4)));
        }
        for (int z : new int[] {-17, -5, 5, 17}) for (int l = -1; l <= 1; l += 2) hueco(o, s.x + l * 12, s.y + 4, s.z + z, b(Blocks.SHROOMLIGHT));
    }

    /** Un tablero estrecho colgado de cuatro torres, y muy abajo, el mar de lo que se funde. */
    private static void pasarela(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int l = -1; l <= 1; l += 2) {
            boolean poste = Math.floorMod(z, 8) == 0;
            o.bloque(s.x + l * s.ancho, s.y + 1, s.z + z, b(poste ? Blocks.GOLD_BLOCK : Blocks.POLISHED_DEEPSLATE_WALL));
            if (poste) o.bloque(s.x + l * s.ancho, s.y + 2, s.z + z, b(Blocks.SHROOMLIGHT));
            // los cables bajan en curva de torre a torre
            int cable = s.y + 4 + (int) Math.round(z * z / 36.0);
            for (int k = 0; k <= 1; k++) hueco(o, s.x + l * (s.ancho + 1), cable + k, s.z + z, b(Registros.ORONEGRO.get()));
            if (z % 4 == 0) cadena(o, s.x + l * (s.ancho + 1), s.y + 1, cable - 1, s.z + z);
            o.bloque(s.x + l * 6, s.y, s.z + z, b(Blocks.GILDED_BLACKSTONE));
        }
        for (int l = -1; l <= 1; l += 2) for (int c = -1; c <= 1; c += 2) for (int y = -22; y <= 23; y++) for (int a = 0; a <= 2; a++) for (int k = 0; k <= 2; k++)
            lejos(o, s.x + l * (s.ancho + 1 + a), s.y + y, s.z + c * (s.largo - k), y > 20 ? oro(a, y, k) : b(Math.floorMod(y, 6) == 0 ? Blocks.GILDED_BLACKSTONE : Tema.azar(a, y, k, 281, 4) == 0 ? Registros.ORONEGRO.get() : Blocks.DEEPSLATE_BRICKS));
        for (int x = s.x - 52; x <= s.x + 52; x++) for (int z = s.z - 50; z <= s.z + 50; z++)
            if (Math.hypot(x - s.x, z - s.z) < 50 + Math.sin(x * 0.3) * 2 && o.hay(x, s.y - 23, z).isAir()) lejos(o, x, s.y - 23, z, colada());
    }

    // --- La bóveda --------------------------------------------------------------------------------------

    /** Columnas de oro y nombres con su precio; al fondo, la lista, del tamaño de un retablo. */
    private static void precios(Obra o, Sala s) {
        for (int z = -s.largo + 4; z <= s.largo - 3; z += 6) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 9, pz = s.z + z;
            if (!o.libreDePaso(x, s.y, pz, 2)) continue;
            for (int y = 1; y < s.muro; y++) for (int a = 0; a <= 1; a++) for (int c = 0; c <= 1; c++) o.bloque(x + l * a, s.y + y, pz + c, y < 3 || y > s.muro - 3 ? b(Registros.ORONEGRO.get()) : oro(a, y, c));
            araña(o, s.x, s.y + s.muro - 1, pz, 3);
        }
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            if (Math.floorMod(a, 3) != 1 || !sitio2(o, s, p)) return;
            o.bloque(p.getX(), s.y + 1, p.getZ(), azar(a, p.getX(), 282, 3) == 0 ? estampa(Registros.GENERO, d.getOpposite(), 3) : estampa(Registros.LAPIDA, d.getOpposite(), azar(a, p.getZ(), 283, 2)));
        });
        int z = s.z + s.largo;
        for (int x = -9; x <= 9; x++) for (int y = 1; y <= 12; y++) {
            boolean marco = Math.abs(x) == 9 || y == 1 || y == 12, renglon = y % 2 == 0 && Math.abs(x) < 8;
            int q = Tema.azar(x, y, 0, 284, 7);
            o.bloque(s.x + x, s.y + y, z, marco ? oro(x, y, 0) : !renglon ? b(Blocks.SMOOTH_SANDSTONE) : x > 4 ? b(q < 3 ? Blocks.RED_TERRACOTTA : Blocks.GOLD_BLOCK) : q == 0 ? b(Blocks.SMOOTH_SANDSTONE) : b(Blocks.BLACK_TERRACOTTA));
        }
        // dos renglones están arrancados: el hueco brilla
        for (int y : new int[] {6, 8}) for (int x = -7; x <= 4; x++) o.bloque(s.x + x, s.y + y, z, b(Math.abs(x + 2) < 4 ? Blocks.OCHRE_FROGLIGHT : Blocks.SMOOTH_SANDSTONE));
        for (int l = -1; l <= 1; l += 2) {
            o.bloque(s.x + l * 4, s.y + 1, z - 3, b(Registros.ORONEGRO.get()));
            o.bloque(s.x + l * 4, s.y + 2, z - 3, vela(4));
        }
    }

    /** Una cámara de cajetines: unos cuantos abiertos, con su luz dentro, y en medio lo que no cabía en ninguno. */
    private static void camara(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            for (int y = 1; y < s.muro; y++) {
                if (o.hay(x, s.y + y, z).isAir()) continue;
                int q = Tema.azar(x, y, z, 285, 14);
                if (q < 2) o.bloque(x, s.y + y, z, q == 0 ? b(Blocks.OCHRE_FROGLIGHT) : estampa(Registros.RECUERDO, d.getOpposite(), azar(x, y, 286, 4)));
            }
        });
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 5; z <= s.largo - 5; z += 5) {
            int x = s.x + l * 7, pz = s.z + z;
            if (!sitio(o, s, x, pz, 2)) continue;
            for (int y = 1; y <= 5; y++) for (int a = 0; a <= 1; a++) o.bloque(x, s.y + y, pz + a, b(y == 5 ? Blocks.GILDED_BLACKSTONE : Registros.CAJETINES.get()));
            o.bloque(x, s.y + 6, pz, vela(3));
        }
        for (int z = -s.largo + 6; z <= s.largo - 6; z += 9) araña(o, s.x, s.y + s.muro - 1, s.z + z, 2);
    }

    /** Pilas de monedas como columnas, nervios de oro en el techo y la puerta redonda del fondo. */
    private static void boveda(Obra o, Sala s) {
        for (int i = 0; i < 12; i++) {
            double g = i * Math.PI / 6 + 0.26;
            int cx = s.x + (int) Math.round(Math.cos(g) * 21), cz = s.z + (int) Math.round(Math.sin(g) * 21);
            if (!o.libreDePaso(cx, s.y, cz, 3) || escalera(o, s, cx, cz)) continue;
            for (int y = 1; y < s.muro; y++) {
                // cada moneda, un poco corrida respecto a la de abajo
                double dx = Math.sin(y * 1.7 + i) * 0.4, dz = Math.cos(y * 2.3 + i) * 0.4;
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.hypot(x - dx, z - dz) < 2.3) o.bloque(cx + x, s.y + y, cz + z, b(y % 3 == 0 ? Blocks.GILDED_BLACKSTONE : Tema.azar(cx + x, y, cz + z, 287, 6) == 0 ? Blocks.RAW_GOLD_BLOCK : Blocks.GOLD_BLOCK));
            }
        }
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z), g = Math.atan2(z, x);
            if (s.borde(s.x + x, s.z + z) > 0) continue;
            boolean nervio = Math.abs(Math.sin(g * 6)) * d < 3 && d > 4;
            // cúpula: baja hacia los lados
            int alto = s.muro - 1 - (int) Math.round(d * d / 150.0);
            for (int y = alto; y < s.muro; y++) hueco(o, s.x + x, s.y + y, s.z + z, nervio ? oro(x, y, z) : b(Tema.azar(x, y, z, 288, 5) == 0 ? Registros.ORONEGRO.get() : Blocks.POLISHED_BLACKSTONE_BRICKS));
            if (d < 3.4) o.bloque(s.x + x, s.y + alto, s.z + z, b(d < 2 ? Blocks.SHROOMLIGHT : Blocks.GOLD_BLOCK));
            // en el suelo, la moneda: la misma cara que en todas
            if (Lienzo.alto(o.hay(s.x + x, s.y, s.z + z)) != 1 || o.hay(s.x + x, s.y, s.z + z).is(Registros.LOSA.get()) || o.hay(s.x + x, s.y + 1, s.z + z).is(Registros.ALTAR.get())) continue;
            if (d > 9 && d < 10.2 || d < 9 && d > 8 && Math.floorMod((int) (g * 8), 2) == 0 || nervio && d > 10.2 && d < 18) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.GOLD_BLOCK));
            else if (d < 5) o.bloque(s.x + x, s.y, s.z + z, b(d < 4 ? Registros.CUNO.get() : Blocks.GILDED_BLACKSTONE));
        }
        // la puerta del caudal: aro, cerrojos y rueda, alrededor del paso
        int pz = s.z + s.largo + 1;
        for (int x = -9; x <= 9; x++) for (int y = 1; y <= 14; y++) {
            double d = Math.hypot(x, y - 5);
            if (Math.abs(x) <= 4 && y <= 9 || d > 9.3) continue;
            boolean cerrojo = d > 7.4 && Math.floorMod((int) Math.round(Math.atan2(y - 5, x) * 6), 3) == 0;
            for (int k = -1; k <= 0; k++) o.bloque(s.x + x, s.y + y, pz + k, cerrojo ? b(Blocks.IRON_BLOCK) : d > 8.2 ? b(Registros.ORONEGRO.get()) : oro(x, y, k));
        }
    }

    // --- El tesoro --------------------------------------------------------------------------------------

    private static double monton(Sala s, int x, int z) {
        double d = Math.hypot(x, z);
        // cuestas suaves: por todas partes se sube y se baja andando
        double alto = Math.min((d - 25) * 0.55 + Math.sin(x * 0.17 + 1) * 1.1 + Math.sin(z * 0.19) * 1.1, 7);
        // delante de la entrada se abren
        return z < 0 ? Math.min(alto, (Math.abs(x) - 5) * 0.8) : alto;
    }

    /** Dunas de monedas alrededor de un claro, y asomando, lo que se tragó: una corona, un trono, manos. Arriba, las palancas. */
    private static void tesoro(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (s.borde(px, pz) > 0) continue;
            double d = Math.hypot(x, z);
            int techo = s.muro - 1 - (int) Math.round(d * d / 170.0);
            boolean nervio = Math.abs(Math.sin(Math.atan2(z, x) * 5)) * d < 4 && d > 6;
            for (int y = techo; y < s.muro; y++) hueco(o, px, s.y + y, pz, nervio ? b(Blocks.POLISHED_BASALT) : s.tema.en(Tema.Rol.TECHO, px, s.y + y, pz));
            if (!o.libreDePaso(px, s.y, pz, 1)) continue;
            int alto = Math.max(0, (int) Math.floor(monton(s, x, z)));
            for (int y = 1; y <= alto; y++) o.bloque(px, s.y + y, pz, b(Tema.azar(px, y, pz, 290, 5) == 0 ? Blocks.RAW_GOLD_BLOCK : Tema.azar(px, y, pz, 291, 9) == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.GOLD_BLOCK));
            if (azar(px, pz, 292, alto > 0 ? 4 : 13) == 0) o.bloque(px, s.y + alto + 1, pz, estampa(Registros.MONEDAS, cualquiera(px, pz), 0));
        }
        corona(o, s.x - 24, s.y + 5, s.z + 13);
        trono(o, s);
        for (int[] p : new int[][] {{25, 12}, {-27, -9}, {13, -27}, {26, -10}}) mano(o, s.x + p[0], s.y + Math.max(0, (int) monton(s, p[0], p[1])), s.z + p[1]);
        // hilos de oro que caen de lo alto y se pierden en las dunas
        for (int[] p : new int[][] {{30, 1}, {-30, 3}, {-18, 25}, {18, 25}}) {
            int piso = Math.max(0, (int) Math.floor(monton(s, p[0], p[1])));
            for (int y = piso + 2; y < s.muro; y++) hueco(o, s.x + p[0], s.y + y, s.z + p[1], colada());
        }
        // cuatro palancas colgadas, cada una en su jaula sin barrotes
        String[] nombres = {"techo_uno", "techo_dos", "techo_tres", "techo_cuatro"};
        for (int i = 0; i < 4; i++) {
            int x = s.x + (i % 2 == 0 ? 13 : -13), z = s.z + (i < 2 ? -9 : 12), y = s.y + 9;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) {
                o.bloque(x + a, y, z + c, b(a == 0 && c == 0 ? Registros.ORONEGRO.get() : Blocks.GILDED_BLACKSTONE));
                if (a != 0 && c != 0) cadena(o, x + a, y + 1, s.y + s.muro, z + c);
            }
            o.bloque(x, y - 1, z, b(Blocks.SHROOMLIGHT));
            o.bloque(x, y + 1, z, b(Registros.PALANCA.get()));
            o.palancas.put(nombres[i], new BlockPos(x, y + 1, z));
        }
    }

    /** Media enterrada y torcida. */
    private static void corona(Obra o, int cx, int cy, int cz) {
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            double d = Math.hypot(x, z), g = Math.atan2(z, x);
            if (d > 6 || d < 4.8) continue;
            int punta = 3 + (int) Math.round(Math.max(0, Math.cos(g * 5)) * 4), base = (int) Math.round(x * 0.4);
            for (int y = -4; y <= punta; y++) o.bloque(cx + x, cy + base + y, cz + z, y == 1 && Math.cos(g * 5) > 0.7 ? b(Blocks.REDSTONE_BLOCK) : y == punta && punta > 6 ? b(Blocks.SHROOMLIGHT) : oro(x, y, z));
        }
    }

    /** Al fondo, vacío, y demasiado grande para nadie. */
    private static void trono(Obra o, Sala s) {
        int z0 = s.z + s.largo - 7;
        for (int x = -5; x <= 5; x++) for (int y = 1; y <= 17; y++) for (int z = 0; z <= 5; z++) {
            boolean respaldo = z >= 4 && Math.abs(x) <= 4 - Math.max(0, y - 13), brazo = Math.abs(x) >= 4 && y <= 8, asiento = y <= 5 && Math.abs(x) < 4;
            if (!respaldo && !brazo && !asiento) continue;
            boolean pano = respaldo && z == 4 && Math.abs(x) <= 2 && y > 5 && y < 14 || asiento && y == 5;
            o.bloque(s.x + x, s.y + y, z0 + z, pano ? b(Blocks.PURPLE_WOOL) : y == 8 && brazo || y > 14 ? b(Blocks.GOLD_BLOCK) : b(Tema.azar(x, y, z, 293, 3) == 0 ? Registros.ORONEGRO.get() : Blocks.GILDED_BLACKSTONE));
        }
    }

    /** Sale de la duna con la palma abierta. */
    private static void mano(Obra o, int cx, int cy, int cz) {
        Block m = Blocks.POLISHED_BLACKSTONE;
        for (int y = 0; y <= 4; y++) for (int a = 0; a <= 1; a++) o.bloque(cx + a, cy + y, cz, b(m));
        for (int a = -1; a <= 2; a++) for (int y = 5; y <= 7; y++) o.bloque(cx + a, cy + y, cz, b(m));
        for (int f = -1; f <= 2; f++) for (int y = 8; y <= (f == -1 || f == 2 ? 9 : 10); y++) o.bloque(cx + f, cy + y, cz, b(y > 8 ? Blocks.GOLD_BLOCK : m));
        o.bloque(cx + 3, cy + 6, cz, b(m));
        o.bloque(cx + 3, cy + 7, cz, b(m));
        o.bloque(cx, cy + 6, cz - 1, b(Blocks.GOLD_BLOCK));
    }
}
