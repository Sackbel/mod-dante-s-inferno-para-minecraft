package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Diques.trazo;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** ALTO: destripa la historia. Los decorados del séptimo círculo de después del bosque: el sitio apartado, la tala y el campo de noche. */
final class Talas {
    private Talas() {}

    static void apuntar() {
        Ganchos.accion("flores", Flores::new);
        Ganchos.accion("tronzador", Tronzador::new);
        Ganchos.adorno("remanso", Talas::remanso);
        Ganchos.adorno("talado", Talas::talado);
        Ganchos.adorno("serreria", Talas::serreria);
        Ganchos.adorno("anillos_tajo", Talas::tajo);
        Ganchos.adorno("trinchera_humo", Talas::trinchera);
        Ganchos.adorno("yermo", Talas::yermo);
        Ganchos.adorno("fosa_comun", Talas::fosaComun);
        Ganchos.adorno("ladera", Talas::ladera);
    }

    private static BlockState tajadera(int x, int z, int tipo) { return Registros.TAJADERA.get().de(cualquiera(x, z), tipo); }
    private static BlockState fosal(Direction d, int tipo) { return Registros.FOSAL.get().de(d, tipo); }
    private static BlockState tumbado(Block que, Direction.Axis eje) { return b(que).trySetValue(BlockStateProperties.AXIS, eje); }
    private static boolean borde(Sala s, int x, int z) { return !(s.dentro(x + 1, z) && s.dentro(x - 1, z) && s.dentro(x, z + 1) && s.dentro(x, z - 1)); }

    private interface Suelo { void en(int x, int z, double borde); }

    /** Cada casilla de la sala que tenga suelo a su altura. */
    private static void suelo(Obra o, Sala s, Suelo que) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++)
            if (s.dentro(x, z) && Lienzo.alto(o.hay(x, s.y, z)) == 1) que.en(x, z, s.borde(x, z));
    }

    // --- El sitio apartado ------------------------------------------------------------------------------------

    /**
     * Un prado pálido que no se parece a nada de lo de alrededor. En medio, un árbol joven y entero, fuera de una tapia baja; al otro lado, un ciprés y una
     * lápida sin nombre a la que alguien le cambia las flores. No hay sangre, ni caras, ni nada que se queje.
     */
    private static void remanso(Obra o, Sala s) {
        int tapia = s.z + 12;
        suelo(o, s, (x, z, f) -> {
            double d = Math.hypot(x - s.x, z - s.z - 4);
            if (borde(s, x, z)) {
                if (!o.libreDePaso(x, s.y, z, 1)) return;
                // un seto en flor, tan alto como un hermano
                for (int y = 1; y <= 2 + azar(x, z, 600, 2); y++) hueco(o, x, s.y + y, z, hoja(azar(x + y, z, 601, 4) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES));
                return;
            }
            double senda = Math.abs(x - s.x + Math.sin((z - s.z) * 0.22) * 2.2 * Math.min(1, d / 8));
            if (senda < 1.5 && azar(x, z, 602, 5) > 0) {
                o.bloque(x, s.y, z, b(azar(x, z, 603, 3) == 0 ? Blocks.COARSE_DIRT : Blocks.PODZOL));
                return;
            }
            if (z == tapia || !o.hay(x, s.y + 1, z).isAir() || senda < 1.5) return;
            // más flores cuanto más cerca del árbol
            int q = azar(x, z, 604, 100), hasta = d < 7 ? 52 : d < 14 ? 26 : 13;
            if (q < hasta) o.bloque(x, s.y + 1, z, b(q % 5 == 0 ? Blocks.WHITE_TULIP : q % 5 == 1 ? Blocks.OXEYE_DAISY : q % 5 == 2 ? Blocks.LILY_OF_THE_VALLEY : Blocks.SHORT_GRASS));
        });
        // la tapia, que nunca pasa de los hombros, con su remate vencido y hiedra
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) {
            if (!s.dentro(x, tapia) || Math.abs(x - s.x) <= 2) continue;
            int alto = Math.abs(x - s.x) == 3 ? 4 : 2;
            for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, tapia, b(azar(x, y, 605, 3) == 0 ? Blocks.MOSSY_COBBLESTONE : azar(y, x, 606, 3) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.COBBLESTONE));
            if (alto == 4) o.bloque(x, s.y + 5, tapia, b(Blocks.LANTERN));
            else o.bloque(x, s.y + 3, tapia, b(azar(x, tapia, 607, 7) == 0 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.MOSSY_COBBLESTONE_SLAB));
        }
        // el árbol: delgado y derecho, con la copa clara
        int ax = s.x, az = s.z + 5;
        BlockState lisa = b(Blocks.STRIPPED_BIRCH_WOOD);
        trazo(o, ax, s.y + 1, az, ax + 0.6, s.y + 8, az + 0.3, 0.5, lisa);
        for (int i = 0; i < 6; i++) {
            double g = i * 1.047 + 0.4, l = 2.6 + i % 2;
            int y = s.y + 6 + i / 2;
            trazo(o, ax + 0.4, y, az, ax + Math.cos(g) * l, y + 2.2, az + Math.sin(g) * l, 0.45, lisa);
            copa(o, ax + (int) Math.round(Math.cos(g) * l), y + 3, az + (int) Math.round(Math.sin(g) * l), 2);
        }
        copa(o, ax + 1, s.y + 11, az, 2);
        for (int y = 2; y <= 5; y += 3) hueco(o, ax + 1, s.y + y, az - 1, b(Blocks.LIGHT).setValue(BlockStateProperties.LEVEL, 13));
        // al otro lado de la tapia
        int cx = s.x + 8, cz = s.z + 15;
        if (s.dentro(cx, cz)) {
            for (int y = 1; y <= 13; y++) {
                o.bloque(cx, s.y + y, cz, y < 13 ? b(Blocks.SPRUCE_LOG) : hoja(Blocks.SPRUCE_LEAVES));
                double r = y < 2 ? 0 : 1.6 * Math.sin(Math.PI * Math.min(1, (y + 2) / 15.0));
                for (int a = -1; a <= 1; a++) for (int k = -1; k <= 1; k++) if (Math.hypot(a, k) <= r) hueco(o, cx + a, s.y + y, cz + k, hoja(Blocks.SPRUCE_LEAVES));
            }
            int lx = s.x + 5;
            o.bloque(lx, s.y + 1, cz, Registros.LAPIDA.get().de(Direction.NORTH, 0));
            o.bloque(lx, s.y + 1, cz - 1, b(Blocks.WHITE_TULIP));
            o.bloque(lx - 1, s.y + 1, cz - 1, b(Blocks.LILY_OF_THE_VALLEY));
            o.bloque(lx + 1, s.y + 1, cz, Segundo.vela(2));
        }
    }

    private static BlockState hoja(Block que) { return b(que).setValue(BlockStateProperties.PERSISTENT, true); }

    private static void copa(Obra o, int x, int y, int z, int r) {
        for (int a = -r; a <= r; a++) for (int k = -1; k <= 1; k++) for (int c = -r; c <= r; c++)
            if (Math.hypot(Math.hypot(a, c), k * 1.5) <= r + 0.2 && Tema.azar(x + a, y + k, z + c, 608, 5) > 0) hueco(o, x + a, y + k, z + c, hoja(Blocks.CHERRY_LEAVES));
    }

    // --- Lo de alrededor -----------------------------------------------------------------------------------------

    /**
     * Terreno que sube despacio alrededor de una sala al raso: en la tala, un anfiteatro de tocones que llega hasta donde se ve; en el campo, filas de cruces.
     * Todo es bajo y sin calar, para que no pese.
     */
    private static void ladera(Obra o, Sala s) {
        int r = 36;
        boolean tala = s.z < o.salas.get("hondonada").z;
        int desde = tala ? o.salas.get("tala").z - 34 : o.salas.get("regreso").z - 20;
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            double d = Septimo.lejania(o, x, z);
            if (d < 1 || d > r || z <= desde) continue;
            int alto = altura(s, x, z, d);
            for (int y = alto - (d < 3 || z < desde + 3 ? 8 : 2); y <= alto; y++) hueco(o, x, y, z, b(y < alto ? Blocks.ROOTED_DIRT : azar(x, z, 610, tala ? 5 : 7) == 0 ? Blocks.PODZOL : azar(x, z, 611, 3) == 0 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT));
        }
        int cada = tala ? 8 : 6;
        for (int x = Math.ceilDiv(s.x - s.ancho - r + 4, cada) * cada; x <= s.x + s.ancho + r - 4; x += cada) for (int z = Math.ceilDiv(s.z - s.largo - r + 4, cada) * cada; z <= s.z + s.largo + r - 4; z += cada) {
            int px = x + azar(x, z, 612, tala ? 6 : 2) - 2, pz = z + azar(z, x, 613, tala ? 6 : 2) - 2, que = azar(px, pz, 614, 20);
            double d = Septimo.lejania(o, px, pz);
            if (d < 4 || d > r - 3 || z <= desde + 6) continue;
            int y = altura(s, px, pz, d);
            if (o.hay(px, y, pz).isAir() || !o.hay(px, y + 2, pz).isAir()) continue;
            if (tala) {
                if (que < 13) tocon(o, px, y, pz, 1 + azar(px, pz, 615, 2), 1 + azar(pz, px, 616, 3));
                else if (que < 16) tronco(o, px, y + 1, pz, 7 + azar(px, pz, 617, 6), que % 2 == 0);
                else if (que == 16 && d > 14) Septimo.arbol(o, px, y + 1, pz, 14 + azar(px, pz, 618, 6), 1.2);
            } else if (que < 13) o.bloque(px, y + 1, pz, fosal(Direction.NORTH, que < 9 ? 0 : que < 11 ? 2 : 3));
            else if (que < 15) lanzas(o, px, y, pz);
            else if (que == 15) estandarte(o, px, y, pz);
        }
    }

    private static int altura(Sala s, int x, int z, double d) { return s.y + 2 + (int) Math.round(Math.min(7, d * 0.2) + Math.sin(x * 0.17) * 0.8 + Math.sin(z * 0.13 + 1) * 0.8); }

    private static void tocon(Obra o, int x, int y, int z, int r, int alto) {
        for (int a = -r - 1; a <= r + 1; a++) for (int c = -r - 1; c <= r + 1; c++) {
            double d = Math.hypot(a, c);
            if (d > r + 0.4) {
                if (d < r + 1.3 && azar(x + a, z + c, 620, 3) == 0) hueco(o, x + a, y + 1, z + c, b(Registros.CORTEZA.get()));
                continue;
            }
            for (int k = 1; k <= alto; k++) o.bloque(x + a, y + k, z + c, b(k == alto ? Registros.VETA.get() : Registros.CORTEZA.get()));
        }
    }

    /** Un tronco en el suelo, con la cara del corte a la vista. */
    private static void tronco(Obra o, int x, int y, int z, int largo, boolean ancho) {
        for (int k = 0; k < largo; k++) for (int a = 0; a <= 1; a++) for (int h = 0; h <= 1; h++)
            hueco(o, ancho ? x + k : x + a, y + h, ancho ? z + a : z + k, b(Registros.CORTEZA.get()));
    }

    private static void lanzas(Obra o, int x, int y, int z) {
        for (int k = 0; k < 4; k++) {
            int px = x + azar(k, x, 621, 5) - 2, pz = z + azar(z, k, 622, 5) - 2;
            for (int h = 1; h <= 2 + azar(px, pz, 623, 3); h++) hueco(o, px, y + h, pz, b(Blocks.DARK_OAK_FENCE));
        }
    }

    /** Un asta con lo que queda de una bandera que ya no dice de quién era. */
    private static void estandarte(Obra o, int x, int y, int z) {
        for (int k = 1; k <= 8; k++) o.bloque(x, y + k, z, b(k < 8 ? Blocks.DARK_OAK_FENCE : Blocks.STRIPPED_DARK_OAK_LOG));
        for (int a = 1; a <= 4; a++) for (int k = 5; k <= 7; k++) if (Tema.azar(x + a, k, z, 624, 6) > a - (k - 5)) hueco(o, x + a, y + k, z, b(k == 6 ? Blocks.GRAY_WOOL : Blocks.LIGHT_GRAY_WOOL));
    }

    /** Una hoguera pequeña, que se ve de lejos. */
    private static void fuego(Obra o, int x, int y, int z) {
        o.bloque(x, y, z, b(Registros.RESCOLDO.get()));
        o.bloque(x, y + 1, z, b(Registros.LLAMA.get()));
    }

    // --- La tala ---------------------------------------------------------------------------------------------------

    /** El claro que ha dejado el verdugo: tocones que rezuman, pilas de troncos, y uno que todavía espera, encadenado. */
    private static void talado(Obra o, Sala s) {
        suelo(o, s, (x, z, f) -> {
            double m = Math.sin(x * 0.29 + s.z) + Math.sin(z * 0.33 - x * 0.12);
            if (m > 1.3) o.bloque(x, s.y, z, b(azar(x, z, 630, 3) == 0 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.PACKED_MUD));
            if (!borde(s, x, z) || !o.libreDePaso(x, s.y, z, 1)) return;
            // la leña, apilada a la redonda, con el corte hacia dentro
            Direction.Axis eje = Math.abs(x - s.x) * s.largo > Math.abs(z - s.z) * s.ancho ? Direction.Axis.X : Direction.Axis.Z;
            for (int y = 1; y <= 2 + azar(Math.floorDiv(x, 3), Math.floorDiv(z, 3), 631, 2); y++) o.bloque(x, s.y + y, z, tumbado(azar(x, z + y, 632, 4) == 0 ? Registros.CORTEZA.get() : Registros.VETA.get(), eje));
        });
        for (int i = 0, van = 0; i < 140 && van < 9; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 633, s.ancho * 2), z = s.z - s.largo + azar(s.x, i + s.z, 634, s.largo * 2), r = 1 + van % 2;
            // en el centro, sitio para pelear
            if (Math.hypot(x - s.x, z - s.z) < 9 || !o.libre(s, x, z, r + 1)) continue;
            for (int a = -r - 2; a <= r + 2; a++) for (int c = -r - 2; c <= r + 2; c++)
                if (Math.hypot(a, c) < r + 0.8 + azar(x + a, z + c, 635, 3) * 0.6 && Lienzo.alto(o.hay(x + a, s.y, z + c)) == 1) o.bloque(x + a, s.y, z + c, b(Blocks.RED_TERRACOTTA));
            tocon(o, x, s.y, z, r, 1);
            if (van % 3 == 0) o.bloque(x, s.y + 2, z, tajadera(x, z, 0));
            van++;
        }
        for (int i = 0, van = 0; i < 90 && van < 10; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 636, s.ancho * 2), z = s.z - s.largo + azar(s.x, i, 637, s.largo * 2);
            if (!o.libre(s, x, z, 1)) continue;
            if (van < 3) fuego(o, x, s.y, z);
            else o.bloque(x, s.y + 1, z, tajadera(x, z, van % 3 == 0 ? 3 : van % 3 == 1 ? 2 : 1));
            van++;
        }
        // el que espera, atado a cuatro estacas
        int x = s.x - 9, z = s.z + 8;
        Septimo.arbol(o, x, s.y + 1, z, 12, 1.1);
        for (int l = -1; l <= 1; l += 2) for (int k = -1; k <= 1; k += 2) {
            o.bloque(x + l * 4, s.y + 1, z + k * 4, b(Blocks.STRIPPED_DARK_OAK_LOG));
            for (int h = 1; h <= 3; h++) hueco(o, x + l * (4 - h), s.y + h + 1, z + k * (4 - h), tumbado(Blocks.CHAIN, Direction.Axis.X));
        }
    }

    /** Una nave de tablas mal clavadas: el carro con medio árbol, las ruedas dentadas en las paredes, los ganchos y, al fondo, el foso y el mástil seco. */
    private static void serreria(Obra o, Sala s) {
        int alto = s.muro;
        suelo(o, s, (x, z, f) -> {
            int px = x - s.x, pz = z - s.z;
            // serrín a montones contra las paredes, y el reguero que va al foso
            if (Math.abs(px) <= 1 && pz > -22 && pz < 8) o.bloque(x, s.y, z, b(azar(x, z, 640, 3) == 0 ? Blocks.BROWN_TERRACOTTA : Blocks.RED_TERRACOTTA));
            if (f > -2.5 && azar(Math.floorDiv(x, 2), Math.floorDiv(z, 2), 641, 3) == 0 && o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, b(azar(x, z, 642, 2) == 0 ? Blocks.BIRCH_SLAB : Blocks.SMOOTH_SANDSTONE_SLAB));
        });
        // rendijas en las paredes, por las que entra el resplandor de fuera, y tablas que faltan arriba
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 3; z <= s.largo - 3; z++) for (int y = 5; y <= alto - 4; y++)
            if (Math.floorMod(z, 7) > 4 && y % 6 != 5) o.bloque(s.x + l * (s.ancho + 1), s.y + y, s.z + z, b(Math.floorMod(z, 7) == 5 ? Blocks.DARK_OAK_FENCE : Blocks.ORANGE_STAINED_GLASS));
        // cerchas
        for (int z = -s.largo + 5; z <= s.largo - 4; z += 9) {
            for (int x = -s.ancho; x <= s.ancho; x++) o.bloque(s.x + x, s.y + alto - 3, s.z + z, tumbado(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
            for (int l = -1; l <= 1; l += 2) {
                trazo(o, s.x + l * s.ancho, s.y + alto - 8, s.z + z, s.x + l * (s.ancho - 5), s.y + alto - 3, s.z + z, 0.5, b(Blocks.STRIPPED_DARK_OAK_LOG));
                // de cada una cuelga alguien a medio desbastar, o un candil
                int x = s.x + l * (6 + azar(z, l, 643, 4));
                for (int y = alto - 4; y >= alto - 7; y--) o.bloque(x, s.y + y, s.z + z, b(Blocks.CHAIN));
                if (azar(l, z, 644, 3) == 0) o.bloque(x, s.y + alto - 8, s.z + z, colgado());
                else for (int k = 0; k <= 4; k++) o.bloque(x, s.y + alto - 8 - k, s.z + z, b(k == 4 ? Registros.VETA.get() : Registros.CORTEZA.get()));
                o.bloque(s.x + l * 3, s.y + alto - 4, s.z + z, colgado());
            }
        }
        // dos ruedas de sierra por pared, medio metidas en el suelo
        for (int l = -1; l <= 1; l += 2) for (int z = -14; z <= 0; z += 14) rueda(o, s.x + l * (s.ancho - 2), s.y + 2, s.z + z + l * 3, 5);
        // los carros en sus carriles, con el tronco puesto
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 9, z = s.z - 12 + l * 4;
            for (int k = -6; k <= 6; k++) {
                for (int a = -1; a <= 1; a += 2) hueco(o, x + a * 2, s.y + 1, z + k, b(Blocks.RAIL));
                for (int a = -1; a <= 1; a++) for (int h = 1; h <= 3; h++) o.bloque(x + a, s.y + h, z + k, h == 1 ? b(Blocks.DARK_OAK_PLANKS) : k > 3 ? b(Blocks.AIR) : tumbado(k == 3 || k == -6 ? Registros.VETA.get() : Registros.CORTEZA.get(), Direction.Axis.Z));
            }
            o.bloque(x, s.y + 4, z - 3, tajadera(x, z, 2));
        }
        // el borde del foso, lo que asoma de él y dos braseros que lo señalan
        for (int l = -1; l <= 1; l += 2) {
            fuego(o, s.x + l * 8, s.y, s.z + 4);
            fuego(o, s.x + l * 7, s.y, s.z + 21);
            for (int x = 4; x <= s.ancho - 1; x++) for (int z = 7; z <= 18; z += 11) if (azar(x * l, z, 645, 5) > 0 && Lienzo.alto(o.hay(s.x + x * l, s.y, s.z + z)) == 1) hueco(o, s.x + x * l, s.y + 1, s.z + z, b(Blocks.DARK_OAK_FENCE));
            for (int k = 0; k < 5; k++) {
                int x = s.x + l * (6 + k * 3), z = s.z + 10 + azar(k, l, 646, 6);
                trazo(o, x, s.y - 16, z, x + azar(l, k, 647, 5) - 2, s.y - 8 - azar(k, l, 648, 3), z, 0.8, b(Registros.CORTEZA.get()));
            }
        }
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = 8; z <= 17; z++) hueco(o, s.x + x, s.y - 16, s.z + z, b(Registros.HIRVIENTE.get()));
        // del mástil cuelgan sogas y hachas viejas; el tronco va aparte, en el archivo
        for (int l = -1; l <= 1; l += 2) for (int y = 8; y <= 11; y++) hueco(o, s.x + l * 2, s.y + y, s.z + 5, b(y == 8 ? Blocks.IRON_BARS : Blocks.CHAIN));
    }

    /** Disco de hierro de canto, a lo largo de la pared, con dientes y el eje. */
    private static void rueda(Obra o, int x, int y, int z, int r) {
        for (int a = -r - 1; a <= r + 1; a++) for (int c = -r - 1; c <= r + 1; c++) {
            double d = Math.hypot(a, c), g = Math.atan2(a, c);
            boolean diente = d > r && d <= r + 1.2 && Math.floorMod((int) Math.round(g * 12 / Math.PI), 3) == 0;
            if (y + a < y - 1 || d > r && !diente) continue;
            if (Lienzo.alto(o.hay(x, y + a, z + c)) == 0) o.bloque(x, y + a, z + c, b(d < 1.2 ? Blocks.DARK_OAK_LOG : d < 2 ? Blocks.POLISHED_DEEPSLATE : d > r - 1 ? Blocks.POLISHED_ANDESITE : Tema.azar(x, a, c, 650, 7) == 0 ? Blocks.BROWN_TERRACOTTA : Blocks.ANDESITE));
        }
    }

    /** El redondel es un solo tocón, inmenso: los anillos son el suelo. Alrededor, de pie sobre la corteza, los que tienen que mirar; y el hacha, clavada en el borde. */
    private static void tajo(Obra o, Sala s) {
        suelo(o, s, (x, z, f) -> {
            double dx = x - s.x, dz = z - s.z, g = Math.atan2(dz, dx), d = Math.hypot(dx, dz) + 0.8 * Math.sin(g * 3 + 1) + 0.4 * Math.sin(g * 7);
            boolean raja = false;
            for (int k = 0; k < 5; k++) raja |= Math.abs(Math.sin(g - k * 1.257 - Math.sin(d * 0.4) * 0.12)) * d < 0.7 && Math.cos(g - k * 1.257) > 0 && d > 3 + k;
            if (!o.hay(x, s.y + 1, z).isAir() && f < -3) return;
            o.bloque(x, s.y, z, b(raja ? azar(x, z, 660, 3) == 0 ? Blocks.BROWN_TERRACOTTA : Blocks.RED_TERRACOTTA : d < 1.6 ? Registros.VETA.get() : Math.floorMod((int) Math.round(d * 0.9), 3) == 0 ? Blocks.STRIPPED_DARK_OAK_WOOD : Math.floorMod((int) Math.round(d * 0.9), 6) < 3 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_WOOD));
            if (f > -1.6 && o.libreDePaso(x, s.y, z, 1)) for (int y = 1; y <= 2 + azar(x, z, 661, 2); y++) o.bloque(x, s.y + y, z, b(Registros.CORTEZA.get()));
        });
        int n = 16;
        for (int i = 0; i < n; i++) {
            double g = (i + 0.5) * Math.PI * 2 / n;
            int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho + 1)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo + 1));
            if (!o.libreDePaso(x, s.y, z, 3)) continue;
            int y = s.y + 1;
            while (Lienzo.alto(o.hay(x, y, z)) > 0) y++;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (Math.hypot(a, c) < 1.2) hueco(o, x + a, y - 1, z + c, b(Registros.CORTEZA.get()));
            o.bloque(x, y, z, i % 4 == 3 ? b(Registros.RESCOLDO.get()) : i % 4 == 1 ? Registros.TAJADERA.get().de(Direction.getNearest(s.x - x, 0, s.z - z), 1) : Registros.ARBOLADO.get().de(Direction.getNearest(s.x - x, 0, s.z - z), i % 3));
            if (i % 4 == 3) o.bloque(x, y + 1, z, b(Registros.LLAMA.get()));
            else if (i % 4 == 1) hueco(o, x, y - 1, z - 1, b(Blocks.SHROOMLIGHT));
        }
        // el hacha, tan grande que nadie podría levantarla
        int hx = s.x + s.ancho + 3, hz = s.z + 9;
        trazo(o, hx - 1, s.y + 4, hz, hx + 9, s.y + 34, hz + 4, 1.1, b(Blocks.STRIPPED_DARK_OAK_LOG));
        for (int a = -7; a <= 7; a++) for (int k = 0; k <= 12; k++) for (int c = 0; c <= 1; c++) {
            // el filo, abajo y en curva
            if (k < Math.abs(a) * Math.abs(a) / 12 || Math.abs(a) > 3 + (12 - k) * 0.45) continue;
            o.bloque(hx + k / 4 + c, s.y + 2 + k, hz + a, b(k - a * a / 12 < 2 ? Blocks.POLISHED_ANDESITE : Tema.azar(a, k, c, 662, 6) == 0 ? Blocks.RED_TERRACOTTA : Blocks.POLISHED_DEEPSLATE));
        }
    }

    // --- Después de la batalla -----------------------------------------------------------------------------------------

    /** Una zanja honda entre taludes, con puntales, escudos y humo: por aquí se entra a la batalla y se sale de ella. */
    private static void trinchera(Obra o, Sala s) {
        suelo(o, s, (x, z, f) -> {
            if (Math.abs(x - s.x) < 2 && azar(x, z, 670, 3) > 0) o.bloque(x, s.y, z, b(Blocks.SPRUCE_PLANKS));
            else if (azar(x, z, 671, 4) == 0) o.bloque(x, s.y, z, b(Blocks.PACKED_MUD));
        });
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 2; z <= s.largo - 2; z += 5) {
            int x = s.x + l * (s.ancho - 1);
            for (int y = 1; y <= s.muro - 1; y++) o.bloque(x, s.y + y, s.z + z, b(Blocks.STRIPPED_DARK_OAK_LOG));
            trazo(o, x, s.y + s.muro - 3, s.z + z, x - l * 3, s.y + s.muro, s.z + z, 0.4, b(Blocks.STRIPPED_DARK_OAK_LOG));
            hueco(o, x - l, s.y + 5, s.z + z, b(Blocks.SHROOMLIGHT));
            for (int k = 1; k <= 3; k++) for (int y = 1; y <= 3; y++) if (Tema.azar(x, y, z + k, 672, 4) > 0) o.bloque(s.x + l * s.ancho, s.y + y, s.z + z + k, b(Registros.PAVES.get()));
            if (o.libre(s, x - l * 2, s.z + z + 2, 0)) o.bloque(x - l * 2, s.y + 1, s.z + z + 2, Septimo.panoplia(x, z, Math.floorMod(z, 4)));
        }
    }

    /** El campo cuando ya no queda nadie en pie: filas de tierra removida, los que esperan turno y las fosas a medio abrir. */
    private static void yermo(Obra o, Sala s) {
        ribazo(o, s);
        // cuatro hileras a cada lado de la senda; ninguna tiene nombre
        for (int l = -1; l <= 1; l += 2) for (int fila = 0; fila < 4; fila++) for (int k = -4; k <= 4; k++) {
            int x = s.x + l * (5 + fila * 5), z = s.z + k * 5 + fila % 2 * 2, q = azar(x, z, 680, 9);
            if (!o.libre(s, x, z, 0)) continue;
            if (q < 6) {
                for (int c = 0; c <= 2; c++) if (Lienzo.alto(o.hay(x, s.y, z - c)) == 1) o.bloque(x, s.y, z - c, b(c == 0 ? Blocks.COARSE_DIRT : Blocks.ROOTED_DIRT));
                o.bloque(x, s.y + 1, z, fosal(Direction.NORTH, q < 4 ? 0 : 2));
                if (o.hay(x, s.y + 1, z - 1).isAir()) o.bloque(x, s.y + 1, z - 1, b(Blocks.MUD_BRICK_SLAB));
            } else if (q < 8) o.bloque(x, s.y + 1, z, fosal(cualquiera(x, z), 1));
            else o.bloque(x, s.y + 1, z, fosal(cualquiera(x, z), 3));
        }
        // el carro que los trae, vacío ya
        int cx = s.x - 17, cz = s.z - 6;
        for (int a = -2; a <= 2; a++) for (int c = -3; c <= 3; c++) {
            if (!s.dentro(cx + a, cz + c)) continue;
            o.bloque(cx + a, s.y + 2, cz + c, b(Blocks.SPRUCE_PLANKS));
            if (Math.abs(a) == 2) o.bloque(cx + a, s.y + 3, cz + c, b(Blocks.DARK_OAK_FENCE));
        }
        for (int l = -1; l <= 1; l += 2) for (int c = -2; c <= 2; c += 4) for (int h = 1; h <= 2; h++) if (s.dentro(cx + l * 3, cz + c)) o.bloque(cx + l * 3, s.y + h, cz + c, tumbado(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X));
        for (int[] p : new int[][] {{-4, -14}, {4, 0}, {-4, 13}}) if (o.libre(s, s.x + p[0], s.z + p[1], 0)) {
            for (int y = 1; y <= 3; y++) o.bloque(s.x + p[0], s.y + y, s.z + p[1], b(y < 3 ? Blocks.DARK_OAK_FENCE : Blocks.LANTERN));
        }
    }

    /** La orilla de tierra que rodea el campo, con lanzas rotas: más alta de lo que se salta. */
    private static void ribazo(Obra o, Sala s) {
        suelo(o, s, (x, z, f) -> {
            double m = Math.sin(x * 0.27 + s.z) + Math.sin(z * 0.31 - x * 0.14);
            if (m > 1.35) o.bloque(x, s.y, z, b(azar(x, z, 681, 4) == 0 ? Blocks.RED_TERRACOTTA : Blocks.BROWN_TERRACOTTA));
            if (!borde(s, x, z) || !o.libreDePaso(x, s.y, z, 1)) return;
            int q = azar(x, z, 682, 6);
            for (int y = 1; y <= 2; y++) o.bloque(x, s.y + y, z, b(y == 2 && q == 1 ? Registros.PAVES.get() : azar(x, z + y, 683, 3) == 0 ? Blocks.PACKED_MUD : Blocks.ROOTED_DIRT));
            if (q == 0) for (int y = 3; y <= 5; y++) o.bloque(x, s.y + y, z, b(Blocks.DARK_OAK_FENCE));
        });
    }

    /**
     * La fosa: el lado de acá, llano y vacío; de muro a muro, la zanja, con lo que hierve al fondo; y enfrente, el ribazo donde los echaron, con una tabla grande en
     * la que no pone nada.
     */
    private static void fosaComun(Obra o, Sala s) {
        ribazo(o, s);
        suelo(o, s, (x, z, f) -> {
            int pz = z - s.z;
            double orilla = 9 + Math.sin(x * 0.4) * 0.7, otra = 17 + Math.sin(x * 0.33 + 2) * 0.7;
            if (pz >= orilla && pz <= otra) {
                for (int y = -1; y <= s.hondo + 3; y++) o.lienzo.quitar(x, s.y - y, z);
                o.bloque(x, s.y - 1, z, b(Registros.HIRVIENTE.get()));
                return;
            }
            if (pz > orilla - 2 && pz < orilla) o.bloque(x, s.y, z, b(azar(x, z, 690, 3) == 0 ? Blocks.RED_TERRACOTTA : Blocks.PACKED_MUD));
            // los que ya están echados, en el lado de allá
            if (pz > otra + 1 && f < -2 && Math.abs(x - s.x) > 4 && azar(x, z, 691, 5) == 0 && o.hay(x, s.y + 1, z).isAir()) o.bloque(x, s.y + 1, z, fosal(cualquiera(x, z), 1));
        });
        // la tierra sacada, a los lados, con sus palas
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 2; k++) {
            int x = s.x + l * (19 - k * 2), z = s.z + 4 - k * 12;
            if (!o.libre(s, x, z, 1)) continue;
            o.bloque(x, s.y + 1, z, fosal(l > 0 ? Direction.WEST : Direction.EAST, 3));
            o.bloque(x, s.y + 1, z + 2, b(Registros.LLAMA.get()));
            o.bloque(x, s.y, z + 2, b(Registros.RESCOLDO.get()));
        }
        // la tabla
        int z = s.z + s.largo - 3;
        for (int l = -1; l <= 1; l += 2) for (int y = 1; y <= 9; y++) o.bloque(s.x + l * 7, s.y + y, z, b(Blocks.STRIPPED_DARK_OAK_LOG));
        for (int x = -8; x <= 8; x++) for (int y = 4; y <= 8; y++) if (Tema.azar(x, y, z, 692, 14) > 0) o.bloque(s.x + x, s.y + y, z - 1, tumbado(y % 2 == 0 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.STRIPPED_OAK_LOG, Direction.Axis.X));
        for (int l = -1; l <= 1; l += 2) o.bloque(s.x + l * 7, s.y + 10, z, b(Blocks.LANTERN));
    }
}
