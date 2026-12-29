package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Los decorados y mecánicas de la segunda mitad del sexto círculo: los confesionarios, las criptas, el coro y el altar mayor. */
final class Presbiterio {
    private Presbiterio() {}

    static void apuntar() {
        Ganchos.accion("candela", Candela::new);
        Ganchos.accion("celosias", Celosias::new);
        Ganchos.adorno("confesionarios", Presbiterio::confesionarios);
        Ganchos.adorno("mamparo", Presbiterio::mamparo);
        Ganchos.adorno("nichos", Presbiterio::nichos);
        Ganchos.adorno("arcos_bajos", Presbiterio::arcosBajos);
        Ganchos.adorno("columbario", Presbiterio::columbario);
        Ganchos.adorno("arbotantes", Presbiterio::arbotantes);
        Ganchos.adorno("silleria", Presbiterio::silleria);
        Ganchos.adorno("organo", Presbiterio::organo);
        Ganchos.adorno("feligreses", Presbiterio::feligreses);
        Ganchos.adorno("retablo", Presbiterio::retablo);
    }

    // --- Los confesionarios ------------------------------------------------------------------------------

    /** Confesionarios en fila contra los muros y, en islas, por la nave; al fondo, el grande, del que salen dos puertas. */
    private static void confesionarios(Obra o, Sala s) {
        Sexto.alfombra(o, s, b(Blocks.POLISHED_BLACKSTONE), b(Blocks.RED_NETHER_BRICKS));
        for (int z = -s.largo + 4; z <= s.largo - 6; z += 4) for (int l = -1; l <= 1; l += 2) {
            for (int fila = 0; fila < 2; fila++) {
                int x = s.x + l * (fila == 0 ? s.ancho - 2 : 7), pz = s.z + z + fila * 2;
                if (fila == 1 && Math.floorMod(z, 8) != 2 || !o.libre(s, x, pz, 0)) continue;
                int q = azar(x, pz, 420, 9), tipo = q < 7 ? 0 : q - 5;
                o.bloque(x, s.y + 1, pz, Registros.CONFESIONARIO.get().de(l > 0 ? Direction.WEST : Direction.EAST, tipo));
            }
        }
        // el grande: de muro a muro, con tejadillo, dos puertas y un paño labrado entre ellas
        int fz = s.z + s.largo + 1;
        for (int x = -12; x <= 12; x++) for (int y = 1; y <= 15 - Math.max(0, Math.abs(x) - 4) / 2; y++) {
            boolean puerta = Math.abs(Math.abs(x) - 7) <= 1 && y <= 5;
            if (puerta) continue;
            boolean poste = Math.abs(x) % 5 == 0 && Math.abs(x) != 5 || Math.abs(Math.abs(x) - 7) == 2, friso = y == 7 || y == 12;
            boolean celosia = Math.abs(x) <= 3 && y >= 2 && y <= 6;
            o.bloque(s.x + x, s.y + y, fz, celosia ? b(Blocks.DARK_OAK_TRAPDOOR) : b(friso ? Blocks.CHISELED_DEEPSLATE : poste ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
            if (celosia) o.bloque(s.x + x, s.y + y, fz + 1, b(Math.abs(x) == 3 ? Blocks.DARK_OAK_PLANKS : Blocks.BLACK_CONCRETE));
        }
        for (int l = -1; l <= 1; l += 2) {
            o.bloque(s.x + l * 7, s.y + 8, fz - 1, Registros.CORTINA.get().de(Direction.NORTH, 0));
            for (int k = -1; k <= 1; k += 2) o.bloque(s.x + l * 7 + k * 3, s.y + 1, fz - 2, Sexto.cirio(l * 7 + k, fz, 1));
            o.bloque(s.x + l * 2, s.y + 1, fz - 2, Registros.ESTATUA.get().de(Direction.NORTH, 0));
        }
    }

    /** Por dentro: dos mitades iguales con un tabique; lo que las une es la reja. */
    private static void mamparo(Obra o, Sala s) {
        for (int z = s.z - s.largo; z <= s.z + s.largo; z++) for (int y = 1; y <= s.muro; y++) {
            boolean hueco = z >= s.z + 3 && y <= 5;
            if (!hueco) o.bloque(s.x, s.y + y, z, b(Math.floorMod(z - s.z, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : y == 6 ? Blocks.CHISELED_DEEPSLATE : Blocks.DARK_OAK_PLANKS));
        }
        // el muro del fondo es también del pasillo de piedra: por dentro, madera
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int y = 1; y <= s.muro; y++)
            if (Math.abs(x - s.x) > 2 || y > 5) o.bloque(x, s.y + y, s.z + s.largo + 1, s.tema.en(Tema.Rol.MURO, x, s.y + y, s.z + s.largo + 1));
        // la rejilla por la que se habla, a la altura de quien se arrodilla
        for (int z = -1; z <= 1; z++) for (int y = 2; y <= 3; y++) o.bloque(s.x, s.y + y, s.z + z, b(Blocks.IRON_BARS));
        arrimados(o, s, (p, d) -> {
            if (p.getX() == s.x || !o.libreDePaso(p.getX(), s.y, p.getZ(), 0)) return;
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x;
            // simétrico: ninguno de los dos sabe en qué lado está
            if (Math.floorMod(a, 3) == 0) for (int y = 2; y <= 6; y++) hueco(o, p.getX(), s.y + y, p.getZ(), Registros.CORTINA.get().de(d.getOpposite(), 0));
        });
        for (int l = -1; l <= 1; l += 2) {
            for (int z = -1; z <= 1; z += 2) o.bloque(s.x + l, s.y + 1, s.z + z * 3, Sexto.cirio(z, 0, z > 0 ? 3 : 2));
            o.bloque(s.x + l, s.y + 1, s.z, Registros.PULPITO.get().de(l > 0 ? Direction.WEST : Direction.EAST, 3));
            o.bloque(s.x + l * 10, s.y + 1, s.z - 6, Registros.ESTATUA.get().de(l > 0 ? Direction.WEST : Direction.EAST, 0));
            for (int k = 0; k <= 2; k++) o.bloque(s.x + l * 6, s.y + s.muro - k, s.z, k == 2 ? colgado() : b(Blocks.CHAIN));
        }
    }

    // --- Las criptas ---------------------------------------------------------------------------------------

    /** Los muros, abiertos en nichos hasta donde se alcanza a ver. Vale para cualquier sala cerrada. */
    private static void nichos(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ(), a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 0) || Math.floorMod(a, 7) == 0) return;
            for (int y = 1; y < s.muro - 1; y++) {
                if (y % 5 == 0 || o.hay(x, s.y + y, z).isAir()) continue;
                int q = azar(x + y * 31, z, 421, 20);
                o.bloque(x, s.y + y, z, Registros.NICHO.get().de(d.getOpposite(), q < 9 ? 0 : q < 15 ? 1 : q < 17 ? 2 : 3));
            }
        });
    }

    /** Arcos bajos de lado a lado sobre pilares cortos, con calaveras en el arranque, y losas de sepultura en el suelo. */
    private static void arcosBajos(Obra o, Sala s) {
        for (int x = s.x - s.ancho + 1; x < s.x + s.ancho; x++) for (int z = s.z - s.largo + 1; z < s.z + s.largo; z++) {
            if (!s.dentro(x, z) || o.hay(x, s.y, z).is(Registros.LOSA.get()) || !o.hay(x, s.y + 1, z).isAir()) continue;
            int cx = Math.floorMod(x - s.x, 6), cz = Math.floorMod(z - s.z, 5);
            if ((cx == 1 || cx == 2) && cz < 3 && azar(Math.floorDiv(x - s.x, 6), Math.floorDiv(z - s.z, 5), 422, 3) == 0) o.bloque(x, s.y, z, b(cz == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF));
        }
        for (int z = s.z - s.largo + 5; z <= s.z + s.largo - 4; z += 9) {
            for (int x = -s.ancho; x <= s.ancho; x++) {
                if (!s.dentro(s.x + x, z)) continue;
                // dos arcos y un pilar entre cada par
                int en = Math.floorMod(x + 60, 12), k = Math.abs(en - 6), alto = s.muro - 1 - (k * k) / 9;
                for (int y = alto; y <= s.muro; y++) hueco(o, s.x + x, s.y + y, z, b(y == alto ? Blocks.CHISELED_TUFF_BRICKS : Blocks.TUFF_BRICKS));
                if (en != 0 || Math.abs(x) < 6 || !o.libre(s, s.x + x, z, 1)) continue;
                for (int y = 1; y < s.muro; y++) o.bloque(s.x + x, s.y + y, z, b(y == 3 || y == 1 ? Registros.OSARIO.get() : Blocks.POLISHED_TUFF));
                for (int l = -1; l <= 1; l += 2) hueco(o, s.x + x + l, s.y + 1, z, Sexto.cirio(x + l, z, azar(x + l, z, 423, 4)));
            }
            for (int k = 0; k <= 2; k++) hueco(o, s.x, s.y + s.muro - 1 - k, z, k == 2 ? colgado() : b(Blocks.CHAIN));
        }
    }

    /** Un pozo de nichos que sube hasta perderse, con cornisas, y una rueda de lámparas colgada en medio. */
    private static void columbario(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            if (!s.dentro(s.x + x, s.z + z)) continue;
            if ((Math.abs(d - 6) < 0.5 || Math.abs(d - 12) < 0.5) && o.hay(s.x + x, s.y + 1, s.z + z).isAir()) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.CHISELED_TUFF_BRICKS));
            // cornisas que asoman por encima de la cabeza
            if (d > s.ancho - 2) for (int y = 10; y < s.muro - 1; y += 10) hueco(o, s.x + x, s.y + y, s.z + z, b(d > s.ancho - 1 ? Blocks.TUFF_BRICKS : Blocks.TUFF_BRICK_SLAB));
        }
        int alto = s.y + 15;
        for (int i = 0; i < 40; i++) {
            double g = i * Math.PI / 20;
            int x = s.x + (int) Math.round(Math.cos(g) * 7), z = s.z + (int) Math.round(Math.sin(g) * 7);
            o.bloque(x, alto, z, b(Blocks.DARK_OAK_PLANKS));
            if (i % 5 == 0) {
                o.bloque(x, alto + 1, z, Sexto.cirio(x, z, 0));
                for (int y = alto - 1; y >= alto - 2; y--) o.bloque(x, y, z, y == alto - 2 ? colgado() : b(Blocks.CHAIN));
            }
            if (i % 10 == 0) for (int k = 1; k < 7; k++) o.bloque(s.x + (int) Math.round(Math.cos(g) * k), alto, s.z + (int) Math.round(Math.sin(g) * k), b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
        for (int y = alto; y <= s.y + s.muro; y++) o.bloque(s.x, y, s.z, b(Blocks.CHAIN));
        // montones de hueso contra el muro
        for (int i = 0; i < 14; i++) {
            double g = i * Math.PI / 7 + 0.2;
            int x = s.x + (int) Math.round(Math.cos(g) * 16), z = s.z + (int) Math.round(Math.sin(g) * 16);
            if (!o.libre(s, x, z, 1)) continue;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (Math.abs(a) + Math.abs(c) < 2 || azar(x + a, z + c, 424, 2) == 0) o.bloque(x + a, s.y + 1, z + c, b(Registros.OSARIO.get()));
            o.bloque(x, s.y + 2, z, i % 2 == 0 ? b(Registros.OSARIO.get()) : Sexto.cirio(x, z, 2));
        }
        // la losa lisa del muro, sin nombre: adonde lleva el ánima
        for (int z = -3; z <= 3; z++) for (int y = 1; y <= 7; y++) {
            boolean marco = Math.abs(z) == 3 || y == 7;
            o.bloque(s.x + s.ancho - 1, s.y + y, s.z + 6 + z, b(marco ? Blocks.CHISELED_DEEPSLATE : y < 7 && azar(z, y, 425, 9) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE));
            for (int x = s.ancho; x <= s.ancho + 1; x++) if (o.hay(s.x + x, s.y + y, s.z + 6 + z).isAir()) o.bloque(s.x + x, s.y + y, s.z + 6 + z, b(Blocks.DEEPSLATE_BRICKS));
        }
    }

    // --- El triforio -----------------------------------------------------------------------------------------

    /** Una galería rota sobre una nave sin fondo: pilares que suben de lo hondo, arcos entre ellos y, abajo, hileras de fuegos. */
    private static void arbotantes(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) {
            int x0 = s.x + l * (s.ancho + 8);
            for (int z = s.z - s.largo - 4; z <= s.z + s.largo + 4; z++) {
                int en = Math.floorMod(z - s.z + s.largo + 4, 12);
                if (en < 3) for (int a = 0; a < 3; a++) for (int y = -34; y <= 26; y++) {
                    if ((a + en) % 2 == 0 || y % 9 == 0) o.bloque(x0 + l * a, s.y + y, z, b(y % 9 == 0 ? Blocks.CHISELED_DEEPSLATE : a == 0 && en == 1 ? Blocks.POLISHED_BASALT : Blocks.DEEPSLATE_BRICKS));
                    else o.bloque(x0 + l * a, s.y + y, z, b(Blocks.POLISHED_BASALT));
                }
                // el arco apuntado que une cada dos, y el muro de encima con una ventana encendida
                double k = Math.abs(en - 7) / 5.0;
                int arco = 18 - (int) Math.round(k * k * 8);
                if (en >= 3) for (int y = arco; y <= 26; y++) {
                    boolean ventana = en >= 6 && en <= 8 && y >= 20 && y <= 24;
                    o.bloque(x0 + l, s.y + y, z, b(ventana ? Blocks.ORANGE_STAINED_GLASS : Blocks.DEEPSLATE_BRICKS));
                    if (ventana) o.bloque(x0 + l * 2, s.y + y, z, b(Blocks.SHROOMLIGHT));
                }
                // arbotantes de lado a lado, por encima de la galería
                if (en == 1) for (int x = 0; x <= s.ancho + 8; x++) {
                    int y = 24 - (int) Math.round(Math.pow(x / (double) (s.ancho + 8), 2) * 12);
                    for (int g = 0; g < 2; g++) hueco(o, s.x + l * x, s.y + y + g, z, b(Blocks.DEEPSLATE_BRICKS));
                }
            }
        }
        // los fuegos de abajo: no sostienen nada, así que quien cae sigue cayendo
        for (int x = s.x - s.ancho - 26; x <= s.x + s.ancho + 26; x += 5) for (int z = s.z - s.largo - 8; z <= s.z + s.largo + 8; z += 4)
            if (azar(x, z, 426, 5) > 0) hueco(o, x, s.y - 26 - azar(x, z, 427, 3), z, b(Registros.LLAMA.get()));
        // antepecho roto en los lados
        for (int z = s.z - s.largo; z <= s.z + s.largo; z++) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * s.ancho;
            if (o.hay(x, s.y, z).isAir() || !o.libreDePaso(x, s.y, z, 0) || azar(x, z, 428, 6) == 0) continue;
            hueco(o, x, s.y + 1, z, b(Blocks.DEEPSLATE_BRICK_WALL));
            if (Math.floorMod(z, 6) == 0) for (int y = 2; y <= 3; y++) hueco(o, x, s.y + y, z, y == 3 ? b(Blocks.LANTERN) : b(Blocks.DEEPSLATE_BRICK_WALL));
        }
    }

    // --- El coro ------------------------------------------------------------------------------------------------

    /** Dos gradas de sitiales a cada lado, con quien canta en ellos, y un facistol en medio. */
    private static void silleria(Obra o, Sala s) {
        for (int z = -s.largo + 7; z <= s.largo - 9; z++) for (int l = -1; l <= 1; l += 2) for (int fila = 0; fila < 2; fila++) {
            int x = s.x + l * (s.ancho - 6 + fila * 3), pz = s.z + z, alto = 1 + fila * 2;
            if (!s.dentro(x + l * 2, pz) || s.borde(x + l * 2, pz) > -1 || !o.libreDePaso(x, s.y, pz, 2)) continue;
            // la grada, el sitial y su respaldo
            for (int a = 0; a <= 2; a++) for (int y = 1; y <= alto; y++) o.bloque(x + l * a, s.y + y, pz, b(a == 0 && y == alto ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
            boolean brazo = Math.floorMod(z, 3) == 0;
            for (int y = 1; y <= (brazo ? 5 : 4) + fila; y++) o.bloque(x + l * 2, s.y + alto + y, pz, b(brazo ? Blocks.STRIPPED_DARK_OAK_LOG : y == 4 + fila ? Blocks.DARK_OAK_SLAB : Blocks.DARK_OAK_PLANKS));
            if (Math.floorMod(z, 3) == 1 && azar(x, pz, 429, 6) > 0) o.bloque(x + l, s.y + alto + 1, pz, Registros.CRUZADO.get().de(l > 0 ? Direction.WEST : Direction.EAST, 3));
            else if (Math.floorMod(z, 6) == 3) o.bloque(x, s.y + alto + 1, pz, Sexto.cirio(x, pz, 1));
        }
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++)
            if (Math.abs(Math.hypot(x, z) - 8) < 0.5 && s.dentro(s.x + x, s.z + z) && o.hay(s.x + x, s.y + 1, s.z + z).isAir()) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.POLISHED_BLACKSTONE));
    }

    /** El órgano, de lado a lado del fondo: se pasa por debajo. */
    private static void organo(Obra o, Sala s) {
        int fz = s.z + s.largo;
        for (int x = -13; x <= 13; x++) {
            int px = s.x + x, z = fz;
            while (z > s.z && s.borde(px, z) > -1) z--;
            boolean puerta = Math.abs(x) <= 4;
            // tres torres de tubos: la del medio, la más alta
            int alto = 14 + (int) Math.round(8 * Math.abs(Math.cos(x * Math.PI / 13))) - azar(x, 0, 430, 3), pie = puerta ? 8 : 5;
            for (int y = puerta ? 7 : 1; y < pie; y++) o.bloque(px, s.y + y, z, b(Math.floorMod(x, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS));
            o.bloque(px, s.y + pie, z, Registros.TUBO.get().de(Direction.NORTH, 3));
            for (int y = pie + 1; y <= alto; y++) o.bloque(px, s.y + y, z, Registros.TUBO.get().de(Direction.NORTH, y == alto ? 2 : y == pie + 2 ? 1 : 0));
            if (Math.abs(x) == 5) for (int y = 1; y <= alto + 2; y++) o.bloque(px, s.y + y, z, b(y > alto ? Blocks.DEEPSLATE_BRICK_WALL : Blocks.STRIPPED_DARK_OAK_LOG));
        }
        // los fuelles: dos cajas a los lados, de las que se tira con el pie
        for (int l = -1; l <= 1; l += 2) for (int y = 1; y <= 2; y++) for (int a = -1; a <= 1; a++)
            if (o.hay(s.x + l * 9 + a, s.y + y, s.z + 16).isAir()) o.bloque(s.x + l * 9 + a, s.y + y, s.z + 16, b(y == 1 ? Blocks.BARREL : Blocks.BROWN_WOOL));
    }

    // --- El altar mayor -------------------------------------------------------------------------------------------

    /** Filas de gente de ceniza, de rodillas hacia el altar, a los lados del paso. */
    private static void feligreses(Obra o, Sala s) {
        Sexto.alfombra(o, s, b(Blocks.POLISHED_BLACKSTONE), b(Blocks.RED_NETHER_BRICKS));
        // por fuera, lo que se ve al volverse desde el altar; y su vidrio por dentro
        Sexto.roseton(o, s, s.z + s.largo + 2, -1);
        Sexto.roseton(o, s, s.z + s.largo, 1);
        for (int z = -s.largo + 6; z <= s.largo - 6; z += 3) for (int l = -1; l <= 1; l += 2) for (int x = 5; x <= s.ancho - 3; x += 2) {
            int px = s.x + l * x, pz = s.z + z, q = azar(px, pz, 431, 12);
            if (Math.floorMod(x, 6) == 3 || !o.libre(s, px, pz, 0) || q == 0) continue;
            o.bloque(px, s.y + 1, pz, Registros.CRUZADO.get().de(Direction.SOUTH, q < 7 ? 0 : q < 11 ? 1 : 2));
        }
    }

    /** Gradas al fondo, el trono con su tiara, que es una chimenea, y costillas de bóveda alrededor de una plaza abierta. */
    private static void retablo(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double d = Math.hypot(x, z);
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            boolean cerco = Math.abs(d - 12) < 0.6 || Math.abs(d - 20) < 0.6 || d < 12 && (Math.abs(Math.abs(x) - Math.abs(z)) < 1);
            if (o.hay(px, s.y + 1, pz).isAir()) o.bloque(px, s.y, pz, cerco ? b(Blocks.POLISHED_BLACKSTONE) : Math.sin(px * 0.31) + Math.sin(pz * 0.23 + px * 0.11) > 1.1 + azar(px, pz, 432, 5) * 0.12 ? b(azar(px, pz, 436, 3) == 0 ? Blocks.GRAVEL : Blocks.TUFF) : o.hay(px, s.y, pz));
            // gradas de media luna que suben al trono
            double g = Math.hypot(x, z - s.largo);
            for (int y = 1; y <= 5; y++) if (g < 16 - y * 2 && z > s.largo - 15) o.bloque(px, s.y + y, pz, b(g > 15 - y * 2 ? Blocks.POLISHED_BLACKSTONE : Blocks.DEEPSLATE_TILES));
        }
        // el ábside: tras las gradas el muro no está roto, o se saldría por encima
        for (int x = -s.ancho - 2; x <= s.ancho + 2; x++) for (int z = s.largo - 18; z <= s.largo + 2; z++) {
            double f = s.borde(s.x + x, s.z + z);
            if (f > 0 && f <= 1.6) for (int y = 1; y <= 11 + azar(Math.floorDiv(x, 2), Math.floorDiv(z, 2), 435, 3); y++) o.bloque(s.x + x, s.y + y, s.z + z, s.tema.en(Tema.Rol.MURO, s.x + x, s.y + y, s.z + z));
        }
        int tz = s.z + s.largo - 3, ty = s.y + 5;
        for (int x = -3; x <= 3; x++) for (int y = 1; y <= 16; y++) {
            boolean brazo = Math.abs(x) == 3;
            if (brazo ? y <= 4 : y <= 13 - Math.abs(x)) o.bloque(s.x + x, ty + y, tz + 1, b(brazo || y == 13 - Math.abs(x) ? Blocks.CHISELED_DEEPSLATE : Math.floorMod(x + y, 4) == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS));
            if (brazo && y <= 3) for (int z = -1; z <= 0; z++) o.bloque(s.x + x, ty + y, tz + z, b(Blocks.POLISHED_BLACKSTONE));
            if (!brazo && y <= 2) o.bloque(s.x + x, ty + y, tz, b(y == 2 ? Blocks.POLISHED_BLACKSTONE_SLAB : Blocks.POLISHED_BLACKSTONE));
        }
        // la tiara: tres coronas de ladrillo, cada una más estrecha, y lumbre dentro
        for (int y = 13; y <= 32; y++) {
            double r = 3.4 - Math.max(0, y - 18) * 0.13 + (Math.floorMod(y - 14, 5) == 0 ? 0.9 : 0);
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z);
                if (d > r) continue;
                boolean corona = Math.floorMod(y - 14, 5) == 0, dentro = d < r - 1.3;
                if (dentro) {
                    if (y == 31) o.bloque(s.x + x, ty + y, tz + 2 + z, b(Registros.RESCOLDO.get()));
                    if (y == 32) o.bloque(s.x + x, ty + y, tz + 2 + z, b(Registros.LLAMA.get()));
                    continue;
                }
                boolean grieta = azar(x * 7 + y, z, 433, 7) == 0;
                o.bloque(s.x + x, ty + y, tz + 2 + z, b(corona ? Blocks.GILDED_BLACKSTONE : grieta ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BLACKSTONE_BRICKS));
            }
        }
        // costillas que se levantan del borde y no llegan a cerrarse
        for (int i = 0; i < 16; i++) {
            double g = (i + 0.5) * Math.PI / 8;
            if (Math.sin(g) < -0.95 || Math.sin(g) > 0.95) continue;
            int alto = 26 + azar(i, 3, 434, 12);
            for (int k = 0; k <= alto * 2; k++) {
                double t = k / 2.0, r = s.ancho + 3 - Math.pow(Math.max(0, t - 10) / 28, 2) * 16;
                int px = s.x + (int) Math.round(Math.cos(g) * r), pz = s.z + (int) Math.round(Math.sin(g) * r), py = s.y - 8 + (int) t;
                if (s.dentro(px, pz) && py < s.y + 8) continue;
                for (int a = 0; a <= 1; a++) for (int c = 0; c <= 1; c++) if (!enPaso(o, px + a, pz + c, py, s)) o.bloque(px + a, py, pz + c, b(k % 14 == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_BASALT));
            }
        }
        // quien se quedó de pie mirando, junto al muro
        for (int i = 0; i < 26; i++) {
            double g = i * Math.PI / 13;
            int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho - 4)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo - 4));
            if (Math.sin(g) > 0.75 || !o.libre(s, x, z, 0)) continue;
            BlockState q = i % 3 == 0 ? Sexto.cirio(x, z, 0) : Registros.CRUZADO.get().de(Direction.getNearest(s.x - x, 0, s.z - z), i % 3 == 1 ? 2 : 1);
            o.bloque(x, s.y + 1, z, q);
        }
    }

    private static boolean enPaso(Obra o, int x, int z, int y, Sala s) {
        if (y > s.y + 14) return false;
        for (Union u : o.uniones) if (u.tipo != Union.Tipo.CAIDA && u.cerca(x, z)[0] <= u.mitad() + 2) return true;
        return false;
    }
}
