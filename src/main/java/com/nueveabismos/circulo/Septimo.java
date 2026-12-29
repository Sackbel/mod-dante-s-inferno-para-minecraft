package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Diques.trazo;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.fuera;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Lo que el séptimo círculo tiene en Java: sus decorados y sus mecánicas. */
final class Septimo {
    /** Lo que mide cada lado de los cuadros con que se dibujan el laberinto y las calles. */
    private static final int CUADRO = 2;

    private Septimo() {}

    static void apuntar() {
        Ganchos.accion("ceniza", Ceniza::new);
        Ganchos.accion("embestida", Embestida::new);
        Ganchos.accion("pendon", Pendon::new);
        Ganchos.accion("ramas", Ramas::new);
        Ganchos.adorno("rio", Septimo::rio);
        Ganchos.adorno("playa", Septimo::playa);
        Ganchos.adorno("hervor", Septimo::hervor);
        Ganchos.adorno("torre_varada", Septimo::torreVarada);
        Ganchos.adorno("calles", Septimo::calles);
        Ganchos.adorno("laberinto", Septimo::laberinto);
        Ganchos.adorno("coso", Septimo::coso);
        Ganchos.adorno("espesor", Septimo::espesor);
        Ganchos.adorno("arboleda", Septimo::arboleda);
        Ganchos.adorno("barranco", Septimo::barranco);
        Ganchos.adorno("tocon", Septimo::tocon);
        Talas.apuntar();
        Huestes.apuntar();
    }

    static BlockState panoplia(int x, int z, int tipo) { return Registros.PANOPLIA.get().de(cualquiera(x, z), tipo); }
    static BlockState arbolado(int x, int z, int tipo) { return Registros.ARBOLADO.get().de(cualquiera(x, z), tipo); }

    // --- El río ------------------------------------------------------------------------------------------

    /** Sangre que hierve hasta donde alcanza la vista, un bloque por debajo del suelo, con lo que se ha ido hundiendo en ella. */
    private static void rio(Obra o, Sala s) {
        int r = 44, y = s.y - 1;
        BlockState a = b(Registros.HIRVIENTE.get());
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            if (Math.hypot(Math.max(0, Math.abs(x - s.x) - s.ancho), Math.max(0, Math.abs(z - s.z) - s.largo)) > r || otraAltura(o, s, x, z)) continue;
            hueco(o, x, y, z, a);
        }
        for (int i = 0; i < 46; i++) {
            double giro = azar(i, s.z, 500, 3600) * Math.PI / 1800, lejos = 8 + azar(s.z, i, 501, 32);
            int x = s.x + (int) (Math.cos(giro) * (s.ancho + lejos)), z = s.z + (int) (Math.sin(giro) * (s.largo + lejos)), que = azar(x, z, 502, 12);
            if (!fuera(o, x, z, 8) || !o.hay(x, y + 1, z).isAir() || !o.hay(x, y, z).is(Registros.HIRVIENTE.get())) continue;
            if (que < 4) penasco(o, x, y, z, 2 + azar(z, x, 503, 3));
            else if (que < 6) barca(o, x, y, z);
            else if (que < 7) torre(o, x, y - 3, z, 13 + azar(x, z, 504, 6), azar(z, x, 505, 2) == 0 ? 1 : -1);
            else for (int k = 0; k < 7; k++) {
                // lanzas que asoman, cada una vencida hacia un lado
                int px = x + azar(k, x, 506, 7) - 3, pz = z + azar(z, k, 507, 7) - 3, alto = 2 + azar(px, pz, 508, 4);
                trazo(o, px, y, pz, px + azar(pz, px, 509, 3) - 1, y + alto, pz, 0.45, b(Blocks.STRIPPED_DARK_OAK_LOG));
            }
        }
    }

    /** Donde empieza la cuesta que sale de aquí ya no llega el río. */
    private static boolean otraAltura(Obra o, Sala s, int x, int z) {
        for (Sala t : o.salas.values()) if (t.y != s.y && t.borde(x, z) < 5) return true;
        return false;
    }

    private static void penasco(Obra o, int x, int y, int z, int r) {
        for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
            int alto = (int) ((r - Math.hypot(a, c)) * 1.6) + azar(x + a, z + c, 510, 2);
            if (Math.hypot(a, c) <= r) for (int k = 0; k <= alto; k++) o.bloque(x + a, y + k, z + c, b(Tema.azar(x + a, k, z + c, 511, 4) == 0 ? Blocks.MAGMA_BLOCK : Tema.azar(a, k, c, 512, 2) == 0 ? Blocks.BLACKSTONE : Blocks.BASALT));
        }
    }

    /** Una barca de proa a medio hundir, con los remos y los escudos todavía en la borda. */
    private static void barca(Obra o, int x, int y, int z) {
        for (int k = -5; k <= 5; k++) {
            int m = Math.abs(k) > 4 ? 0 : Math.abs(k) > 2 ? 1 : 2, sube = Math.max(0, k + 2) / 2;
            for (int a = -m; a <= m; a++) {
                o.bloque(x + a, y + sube, z + k, b(Blocks.DARK_OAK_PLANKS));
                if (Math.abs(a) == m) o.bloque(x + a, y + sube + 1, z + k, b(Math.floorMod(k, 2) == 0 && m > 0 ? Registros.PAVES.get() : Blocks.DARK_OAK_PLANKS));
            }
        }
        for (int k = 0; k <= 7; k++) o.bloque(x, y + 1 + k, z, b(Blocks.STRIPPED_DARK_OAK_LOG));
        for (int a = -2; a <= 2; a++) for (int k = 4; k <= 7; k++) if (Tema.azar(x + a, k, z, 513, 3) > 0) hueco(o, x + a, y + k, z + 1, b(k % 2 == 0 ? Blocks.RED_WOOL : Blocks.BROWN_WOOL));
    }

    /** Torre de asalto que se quedó a medio camino, vencida hacia un lado. */
    static void torre(Obra o, int x, int y, int z, int alto, int lado) {
        for (int k = 0; k <= alto; k++) {
            int cx = x + lado * k / 5;
            for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) {
                boolean poste = Math.abs(a) == 3 && Math.abs(c) == 3, cara = Math.abs(a) == 3 || Math.abs(c) == 3, piso = k % 5 == 0;
                if (k > alto - 4 && Tema.azar(x + a, k / 2, z + c, 514, 5) < k - alto + 4) continue;
                if (poste) o.bloque(cx + a, y + k, z + c, b(Blocks.STRIPPED_DARK_OAK_LOG));
                else if (cara && (piso || k % 5 < 3 && Tema.azar(a, k, z + c, 515, 6) > 0)) o.bloque(cx + a, y + k, z + c, b(piso ? Blocks.DARK_OAK_PLANKS : c == -3 ? Registros.PAVES.get() : Blocks.SPRUCE_PLANKS));
                else if (piso && Tema.azar(x + a, k, z + c, 516, 5) > 0) o.bloque(cx + a, y + k, z + c, b(Blocks.SPRUCE_PLANKS));
            }
            if (k == 6) o.bloque(cx, y + k, z, b(Blocks.SHROOMLIGHT));
        }
    }

    private static void torreVarada(Obra o, Sala s) {
        int x = s.x + s.ancho + 9, z = s.z + 4;
        if (fuera(o, x, z, 5)) torre(o, x, s.y - 3, z, 26, -1);
        // el ariete que se quedó a este lado
        int bx = s.x - s.ancho + 9, bz = s.z + 3;
        if (!o.libre(s, bx, bz, 3)) return;
        for (int k = -3; k <= 3; k++) o.bloque(bx, s.y + 3, bz + k, b(k == 3 ? Blocks.IRON_BLOCK : Blocks.STRIPPED_SPRUCE_LOG).trySetValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, Direction.Axis.Z));
        for (int l = -1; l <= 1; l += 2) for (int k = -2; k <= 2; k += 4) {
            for (int y = 1; y <= 5; y++) o.bloque(bx + l * 2, s.y + y, bz + k, b(y == 1 ? Blocks.DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
            o.bloque(bx + l, s.y + 5, bz + k, b(Blocks.DARK_OAK_PLANKS));
            o.bloque(bx, s.y + 5, bz + k, b(Blocks.DARK_OAK_PLANKS));
            o.bloque(bx, s.y + 4, bz + k, b(Blocks.CHAIN));
        }
    }

    /** Orilla de batalla: estacas afiladas en el borde, un camino pisado por miles, manchas y lo que se les cayó. */
    private static void playa(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0 || Lienzo.alto(o.hay(x, s.y, z)) != 1) continue;
            double m = Math.sin(x * 0.31 + s.z) + Math.sin(z * 0.27 - x * 0.13) + Math.sin((x + z) * 0.19);
            if (m > 1.35) o.bloque(x, s.y, z, b(azar(x, z, 517, 3) == 0 ? Blocks.RED_TERRACOTTA : Blocks.RED_CONCRETE_POWDER));
            else if (Math.abs(x - s.x + Math.sin(z * 0.2) * 2) < 2.6 && azar(x, z, 518, 3) > 0) o.bloque(x, s.y, z, b(Blocks.BROWN_TERRACOTTA));
            boolean borde = !(s.dentro(x + 1, z) && s.dentro(x - 1, z) && s.dentro(x, z + 1) && s.dentro(x, z - 1));
            if (!o.libreDePaso(x, s.y, z, 1) || !o.hay(x, s.y + 1, z).isAir()) continue;
            if (borde) {
                // empalizada: troncos a distinta altura, con huecos por los que se ve el río
                int q = azar(x, z, 519, 7);
                for (int y = 1; y <= 1 + q % 3; y++) o.bloque(x, s.y + y, z, b(q == 6 ? Blocks.DARK_OAK_FENCE : Blocks.STRIPPED_SPRUCE_LOG));
                if (q < 5) o.bloque(x, s.y + 2 + q % 3, z, b(Blocks.DARK_OAK_FENCE));
            } else if (f < -3 && azar(x, z, 520, 46) == 0 && o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, panoplia(x, z, azar(z, x, 521, 8) < 3 ? 1 : azar(z, x, 521, 8) < 5 ? 2 : azar(z, x, 521, 8) < 7 ? 3 : 0));
        }
        // hogueras de quien esperaba para cruzar
        for (int i = 0, van = 0; i < 40 && van < 3; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 522, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 523, s.largo * 2);
            if (!o.libre(s, x, z, 2)) continue;
            van++;
            o.bloque(x, s.y + 1, z, b(Registros.LLAMA.get()));
            o.bloque(x, s.y, z, b(Registros.RESCOLDO.get()));
            for (Direction d : Direction.Plane.HORIZONTAL) o.bloque(x + d.getStepX(), s.y + 1, z + d.getStepZ(), b(Blocks.DARK_OAK_SLAB));
            o.bloque(x + 2, s.y + 1, z + 1, panoplia(x, z, 2));
        }
    }

    /** La sala entera es río salvo las dos orillas y, si es larga, un islote; debajo queda dibujado el paso que se cuaja al cruzar. */
    private static void hervor(Obra o, Sala s) {
        LongArrayList paso = new LongArrayList();
        boolean larga = s.largo > 20;
        int orilla = s.largo - 6;
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            if (!s.dentro(x, z)) continue;
            double lejos = Math.abs(z - s.z) - orilla - Math.sin(x * 0.5) * 0.8;
            boolean isla = larga && Math.hypot(x - s.x - 5, z - s.z) < 3.9 + azar(x, z, 524, 2) * 0.4;
            if (lejos > 0 || isla) {
                if (azar(x, z, 525, 4) == 0) o.bloque(x, s.y, z, b(Blocks.RED_TERRACOTTA));
                continue;
            }
            for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(x, s.y - y, z);
            o.bloque(x, s.y - 1, z, b(Registros.HIRVIENTE.get()));
            if (Math.abs(x - s.x) <= 2) paso.add(BlockPos.asLong(x, s.y - 1, z));
        }
        o.cuajar("cuajo_" + s.id, paso);
        // mojones a los lados, lejos de donde se tira: de un vistazo se ve lo que falta
        for (int l = -1; l <= 1; l += 2) for (int z = -orilla + 4; z <= orilla - 4; z += 9) {
            int x = s.x + l * (s.ancho - 2) + azar(z, l, 526, 2);
            if (s.dentro(x, s.z + z) && o.hay(x, s.y, s.z + z).isAir()) penasco(o, x, s.y - 1, s.z + z, 2);
        }
        for (int l = -1; l <= 1; l += 2) for (int k = -1; k <= 1; k += 2) {
            int x = s.x + l * 6, z = s.z + k * (s.largo - 3);
            if (!o.libreDePaso(x, s.y, z, 0) || !s.dentro(x, z)) continue;
            for (int y = 1; y <= 4; y++) o.bloque(x, s.y + y, z, b(y == 4 ? Blocks.SHROOMLIGHT : Blocks.POLISHED_BASALT));
            o.bloque(x, s.y + 5, z, b(Registros.LLAMA.get()));
        }
    }

    // --- Los escudos ----------------------------------------------------------------------------------------

    /** Muro de escudos clavados unos sobre otros, con las lanzas que asoman por encima. */
    private static void muro(Obra o, Sala s, int x, int z, int alto) { muro(o, s, x, z, alto, true); }

    private static void muro(Obra o, Sala s, int x, int z, int alto, boolean lanzas) {
        if (!s.dentro(x, z)) return;
        for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, z, b(y == 4 && azar(x, z, 530, 9) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Registros.PAVES.get()));
        int q = lanzas ? azar(x, z, 531, 9) : 9;
        if (q < 3) for (int y = 1; y <= 1 + q; y++) o.bloque(x, s.y + alto + y, z, b(Blocks.DARK_OAK_FENCE));
        else if (q == 4) o.bloque(x, s.y + alto + 1, z, b(Registros.PAVES.get()));
    }

    /**
     * Tres calles rectas de punta a punta entre bloques macizos, unidas por travesías. Cada calle está atrancada en un sitio distinto, así que hay que
     * ir cambiando de una a otra, y entre travesía y travesía hay huecos para apartarse.
     */
    private static void calles(Obra o, Sala s) {
        int[] travesias = {-24, -8, 8, 24};
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int cerca = 99;
            for (int c : Embestida.CALLES) cerca = Math.min(cerca, Math.abs(x - c));
            boolean cruza = false, nicho = false;
            for (int t : travesias) cruza |= Math.abs(z - t) <= 2;
            for (int t : travesias) nicho |= Math.abs(z - t - 8) <= 1 && cerca <= Embestida.MEDIA + 3;
            // de la última calle hacia fuera no hay travesía: solo el hueco
            if (Math.abs(x) > 20) cruza = false;
            if (cerca <= Embestida.MEDIA || cruza || nicho || Math.abs(z) > s.largo - 3) continue;
            muro(o, s, s.x + x, s.z + z, 6);
        }
        // las trancas: de un muro al otro, a la altura del pecho y sin sitio por donde pasar
        for (int[] t : new int[][] {{0, -16}, {18, 0}, {-18, 0}, {0, 16}, {18, 17}}) for (int a = -Embestida.MEDIA; a <= Embestida.MEDIA; a++) for (int k = 0; k <= 1; k++) {
            int x = s.x + t[0] + a, z = s.z + t[1] + k;
            for (int y = 1; y <= 2 + azar(x, z, 532, 2); y++) o.bloque(x, s.y + y, z, b(azar(x, z + y, 533, 3) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Registros.PAVES.get()));
            o.bloque(x, s.y + 4, z, b(Blocks.DARK_OAK_FENCE));
        }
        surcos(o, s);
        luces(o, s, travesias);
    }

    /** Las marcas de lo que pasa por ahí: tierra levantada en medio de cada calle, y a los lados los que no se apartaron. */
    private static void surcos(Obra o, Sala s) {
        for (int c : Embestida.CALLES) for (int z = -s.largo; z <= s.largo; z++) for (int l = -1; l <= 1; l++) {
            int x = s.x + c + l;
            if (s.dentro(x, s.z + z) && o.hay(x, s.y + 1, s.z + z).isAir()) o.bloque(x, s.y, s.z + z, b(l != 0 && azar(x, z, 534, 5) == 0 ? Blocks.RED_CONCRETE_POWDER : l == 0 ? Blocks.COARSE_DIRT : Blocks.GRAVEL));
        }
    }

    private static void luces(Obra o, Sala s, int[] travesias) {
        for (int t : travesias) for (int x = -9; x <= 9; x += 18) {
            o.bloque(s.x + x, s.y + 4, s.z + t - 3, b(Blocks.SHROOMLIGHT));
            hueco(o, s.x + x, s.y + 1, s.z + t + 2, panoplia(x, t, Math.floorMod(t / 8 + x, 4)));
        }
        for (int c : Embestida.CALLES) for (int t : travesias) for (int l = -1; l <= 1; l += 2) {
            // al fondo de cada hueco, algo a lo que arrimarse, y una luz que dice que ahí se cabe
            int x = s.x + c + l * (Embestida.MEDIA + 4), z = s.z + t + 8;
            if (s.dentro(x, z) && !o.hay(x, s.y + 1, z).isAir()) o.bloque(x, s.y + 3, z, b(Blocks.SHROOMLIGHT));
        }
    }

    /**
     * El laberinto de los dos lados, en cuadros de dos bloques: «#» muro, «=» celosía de lanzas por la que se ven, «.» paso. La primera fila es la del fondo.
     * La izquierda del dibujo es la de Daniel. Las puertas van en el archivo de la sala.
     */
    private static final String[] PLANO = {
            ".........................",
            ".........................",
            ".........................",
            "####..#############..####",
            "#..#..#.....=.....#..#..#",
            "#..#..#..#..=..#..#..#..#",
            "#........#..=..#........#",
            "######...#..=..#...######",
            "#..........#=#..........#",
            "#.######..#####..######.#",
            "#.#....#...#=#...#....#.#",
            "#.#..#.###########.#..#.#",
            "#....#......=......#....#",
            "####.###..#####..###.####",
            "#.......#...=...#.......#",
            "#..###..#.#.=.#.#..###..#",
            "#..#....#.#.=.#.#....#..#",
            "#..#..###.#####.###..#..#",
            "#..#........=........#..#",
            "#..#######..=..#######..#",
            "#...........=...........#",
            "####..#############..####",
            ".........................",
            ".........................",
            "........................."};

    private static void laberinto(Obra o, Sala s) {
        int medio = PLANO.length / 2;
        for (int f = 0; f < PLANO.length; f++) for (int k = 0; k < PLANO[f].length(); k++) {
            char q = PLANO[f].charAt(k);
            if (q == '.') continue;
            for (int a = 0; a < CUADRO; a++) for (int c = 0; c < CUADRO; c++) {
                int x = s.x + (12 - k) * CUADRO + a, z = s.z + (medio - f) * CUADRO + c;
                if (!s.dentro(x, z)) continue;
                // donde hay que ver lo que asoma por encima, sin lanzas
                if (q == '#') muro(o, s, x, z, 6, f != 3 && f != 9);
                else if (a == 0) for (int y = 1; y <= 6; y++) o.bloque(x, s.y + y, z, b(y == 1 || y == 6 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 3; z <= s.largo - 3; z += s.largo * 2 - 6) {
            int x = s.x + l * 14;
            if (o.libre(s, x, s.z + z, 0)) {
                o.bloque(x, s.y + 1, s.z + z, b(Registros.RESCOLDO.get()));
                o.bloque(x, s.y + 2, s.z + z, b(Registros.LLAMA.get()));
            }
        }
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z, q = azar(px, pz, 535, 40);
            if (!s.dentro(px, pz) || !o.hay(px, s.y + 1, pz).isAir()) continue;
            if (q < 5) o.bloque(px, s.y, pz, b(Blocks.RED_CONCRETE_POWDER));
            else if (q == 7 && !o.hay(px, s.y + 5, pz + 1).isAir() && Math.floorMod(x + z, 3) == 0) o.bloque(px, s.y + 5, pz, b(Blocks.SHROOMLIGHT));
        }
    }

    /** Un redondel de arena pisada: gradas de escudos, los que ya entraron y, al fondo, un arco con dos cuernos. */
    private static void coso(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz) || !o.hay(px, s.y + 1, pz).isAir()) continue;
            double d = Math.hypot(x, z), g = Math.atan2(z, x);
            // surcos en espiral, de quien lleva una eternidad dando vueltas
            boolean surco = Math.floorMod((int) Math.round(d * 1.2 - g * 2.4), 6) == 0;
            o.bloque(px, s.y, pz, b(surco ? Blocks.COARSE_DIRT : azar(px, pz, 536, 11) == 0 ? Blocks.RED_CONCRETE_POWDER : azar(px, pz, 537, 3) == 0 ? Blocks.PACKED_MUD : Blocks.BROWN_CONCRETE_POWDER));
            double f = s.borde(px, pz);
            if (f > -3 && o.libreDePaso(px, s.y, pz, 1)) {
                for (int y = 1; y <= (f > -1.2 ? 3 : 1); y++) o.bloque(px, s.y + y, pz, b(Registros.PAVES.get()));
                if (f > -1.2 && azar(px, pz, 538, 5) == 0) o.bloque(px, s.y + 4, pz, panoplia(px, pz, azar(pz, px, 539, 3)));
            }
        }
        int z = s.z + s.largo + 1;
        for (int l = -1; l <= 1; l += 2) {
            for (int y = 1; y <= s.muro + 2; y++) for (int a = 4; a <= 6; a++) o.bloque(s.x + l * a, s.y + y, z, b(a == 5 ? Registros.PAVES.get() : Blocks.STRIPPED_DARK_OAK_LOG));
            // los cuernos, de hueso, que casi se cierran
            trazo(o, s.x + l * 5, s.y + s.muro + 2, z, s.x + l * 13, s.y + s.muro + 7, z - 1, 1.7, b(Blocks.BONE_BLOCK));
            trazo(o, s.x + l * 13, s.y + s.muro + 7, z - 1, s.x + l * 14, s.y + s.muro + 15, z - 3, 1.2, b(Blocks.BONE_BLOCK));
            trazo(o, s.x + l * 14, s.y + s.muro + 15, z - 3, s.x + l * 9, s.y + s.muro + 21, z - 4, 0.7, b(Blocks.BONE_BLOCK));
            for (int k = 0; k < 5; k++) {
                double g = (k + 0.5) * Math.PI / 5 - Math.PI / 2;
                int px = s.x + l * (int) Math.round(Math.cos(g) * (s.ancho - 5)), pz = s.z + (int) Math.round(Math.sin(g) * (s.largo - 5));
                if (!o.libre(s, px, pz, 0)) continue;
                o.bloque(px, s.y + 1, pz, b(k % 2 == 0 ? Registros.RESCOLDO.get() : Blocks.BONE_BLOCK));
                o.bloque(px, s.y + 2, pz, k % 2 == 0 ? b(Registros.LLAMA.get()) : b(Blocks.SKELETON_SKULL));
            }
        }
        for (int x = -4; x <= 4; x++) o.bloque(s.x + x, s.y + s.muro + 2, z, b(Math.abs(x) == 4 ? Blocks.STRIPPED_DARK_OAK_LOG : Registros.PAVES.get()));
        for (int x = -3; x <= 3; x += 3) o.bloque(s.x + x, s.y + s.muro + 1, z, colgado());
    }

    // --- El bosque ----------------------------------------------------------------------------------------------

    /** Un árbol de verdad: raíces que agarran, tronco retorcido con caras, y ramas que son brazos y acaban en dedos. */
    static void arbol(Obra o, int x, int y, int z, int alto, double grueso) {
        BlockState c = b(Registros.CORTEZA.get());
        double giro = azar(x, z, 540, 628) / 100.0, cae = 0.10 + azar(z, x, 541, 12) / 100.0;
        double tx = x + Math.cos(giro) * alto * cae, tz = z + Math.sin(giro) * alto * cae;
        trazo(o, x, y - 1, z, tx, y + alto, tz, grueso, c);
        for (int i = 0; i < 5; i++) {
            double g = giro + i * 1.257;
            trazo(o, x + Math.cos(g) * grueso * 0.6, y + 1.4, z + Math.sin(g) * grueso * 0.6, x + Math.cos(g) * (grueso + 1.5), y - 1, z + Math.sin(g) * (grueso + 1.5), 0.6, c);
        }
        int n = 4 + alto / 7;
        for (int i = 0; i < n; i++) {
            double t = 0.5 + 0.5 * (i + 1) / n, g = giro + i * 2.4, largo = 4 + (1.25 - t) * alto * 0.5;
            double ax = x + (tx - x) * t, ay = y + alto * t, az = z + (tz - z) * t, bx = ax + Math.cos(g) * largo * 0.6, by = ay + 1.5, bz = az + Math.sin(g) * largo * 0.6;
            double fx = ax + Math.cos(g + 0.3) * largo, fy = by + 2.5 + i % 2, fz = az + Math.sin(g + 0.3) * largo;
            trazo(o, ax, ay, az, bx, by, bz, grueso > 1.4 ? 0.95 : 0.6, c);
            trazo(o, bx, by, bz, fx, fy, fz, 0.6, c);
            // la mano abierta
            for (int d = -1; d <= 1; d++) trazo(o, fx, fy, fz, fx + Math.cos(g + d * 0.7) * 2.4, fy + 2 - Math.abs(d), fz + Math.sin(g + d * 0.7) * 2.4, 0.45, c);
        }
    }

    /** Terreno alrededor de lo que se anda, más alto de lo que se salta, cuajado de árboles. Donde pasa el barranco se corta. */
    private static void espesor(Obra o, Sala s) {
        int r = 34;
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            double d = lejania(o, x, z);
            if (d < 1.7 || d > r || z < o.salas.get("linde").z - 17 || corte(o, x, z)) continue;
            // donde empieza la tala se acaba el bosque, cortado a pico
            int fin = o.salas.get("tala").z - 34;
            if (z > fin) continue;
            int alto = s.y + (int) Math.round(5 + Math.min(2, d * 0.1) + Math.sin(x * 0.21) * 0.7 + Math.sin(z * 0.17 + 1) * 0.7 + azar(Math.floorDiv(x, 2), Math.floorDiv(z, 2), 559, 3) * 0.6);
            for (int y = alto - (d < 4 || z > fin - 2 || corte(o, x, z - 2) || corte(o, x, z + 2) ? 9 : 2); y <= alto; y++) hueco(o, x, y, z, b(y == alto ? azar(x, z, 542, 3) == 0 ? Blocks.COARSE_DIRT : Blocks.PODZOL
                    : Math.sin(x * 0.7 + z * 0.9 + y * 0.35) > 0.55 ? Registros.CORTEZA.get() : Tema.azar(x, y, z, 560, 3) == 0 ? Blocks.MUDDY_MANGROVE_ROOTS : Blocks.ROOTED_DIRT));
            if (d < 4 && azar(x, z, 543, 7) == 0) hueco(o, x, alto + 1, z, b(Registros.RAMA.get()));
        }
        // la misma cuadrícula para todas las salas: lo que comparten dos no se planta dos veces
        int cada = 12;
        for (int x = Math.ceilDiv(s.x - s.ancho - r + 3, cada) * cada; x <= s.x + s.ancho + r - 3; x += cada) for (int z = Math.ceilDiv(s.z - s.largo - r + 3, cada) * cada; z <= s.z + s.largo + r - 3; z += cada) {
            int px = x + azar(x, z, 544, 5) - 2, pz = z + azar(z, x, 545, 5) - 2;
            if (lejania(o, px, pz) < 5 || corte(o, px, pz) || z < o.salas.get("linde").z - 12 || z > o.salas.get("tala").z - 37) continue;
            for (int y = s.y + 11; y >= s.y; y--) if (o.hay(px, y, pz).is(Blocks.PODZOL) || o.hay(px, y, pz).is(Blocks.COARSE_DIRT)) {
                arbol(o, px, y + 1, pz, 13 + azar(px, pz, 546, 12), 1.1 + azar(pz, px, 547, 8) * 0.1);
                break;
            }
        }
    }

    static double lejania(Obra o, int x, int z) {
        double d = 99;
        for (Sala t : o.salas.values()) d = Math.min(d, t.borde(x, z));
        for (Union u : o.uniones) if (u.tipo != Union.Tipo.RAICES) d = Math.min(d, u.cerca(x, z)[0] - u.mitad());
        return d;
    }

    /** El cauce que corta el bosque de lado a lado: entre la espesura y el umbral. */
    private static boolean corte(Obra o, int x, int z) {
        Sala a = o.salas.get("espesura"), c = o.salas.get("umbral");
        // por donde se cruza colgado de las raíces, hasta el mismo borde
        if (z > a.z && z < c.z && Math.abs(x) < 11 && lejania(o, x, z) > 1.6) return true;
        double curva = Math.sin(x * 0.09) * 1.5;
        return z > a.z + a.largo + 1 + curva && z < c.z - c.largo - 1 + curva;
    }

    /** La sangre que baja por el cauce, al pie de lo que cruza cada uno. */
    private static void barranco(Obra o, Sala s) {
        int y = s.y - 1;
        for (int x = s.x - 74; x <= s.x + 86; x++) for (int z = o.salas.get("espesura").z; z <= o.salas.get("umbral").z; z++)
            if (corte(o, x, z)) hueco(o, x, y, z, b(Registros.HIRVIENTE.get()));
        for (int i = 0; i < 16; i++) {
            int x = s.x - 70 + i * 9, z = (o.salas.get("espesura").z + o.salas.get("umbral").z) / 2 + azar(i, x, 548, 19) - 8;
            if (corte(o, x - 3, z) && corte(o, x + 3, z) && Math.abs(x) > 12 && lejania(o, x, z) > 5) penasco(o, x, y, z, 2 + azar(x, z, 549, 2));
        }
    }

    /** Dentro: árboles grandes hacia los bordes, los pequeños que miran el paso, raíces por el suelo y una bóveda de ramas. */
    private static void arboleda(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f > 0 || Lienzo.alto(o.hay(x, s.y, z)) != 1 || !o.hay(x, s.y + 1, z).isAir()) continue;
            double m = Math.abs(Math.sin(x * 0.23 + Math.sin(z * 0.19) * 1.7 + s.z));
            if (m < 0.09) o.bloque(x, s.y, z, b(Registros.CORTEZA.get()));
            else if (m < 0.2 && azar(x, z, 550, 3) == 0) o.bloque(x, s.y, z, b(Blocks.RED_TERRACOTTA));
            if (f > -1.2 && o.libreDePaso(x, s.y, z, 1)) {
                // maleza en el borde: no se cae nadie, pero se ve el bosque
                o.bloque(x, s.y + 1, z, b(azar(x, z, 551, 3) == 0 ? Blocks.MANGROVE_ROOTS : Registros.RAMA.get()));
                o.bloque(x, s.y + 2, z, b(Registros.RAMA.get()));
                if (azar(x, z, 552, 3) == 0) o.bloque(x, s.y + 3, z, b(Registros.RAMA.get()));
            }
        }
        for (int i = 0, van = 0; i < 90 && van < 5; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 553, s.ancho * 2), z = s.z - s.largo + azar(s.x, i + s.z, 554, s.largo * 2);
            if (s.borde(x, z) < -s.ancho * 0.55 || !o.libre(s, x, z, 3)) continue;
            arbol(o, x, s.y + 1, z, 15 + azar(x, z, 555, 8), 1.5);
            van++;
        }
        for (int i = 0, van = 0; i < 160 && van < 11; i++) {
            int x = s.x - s.ancho + azar(i, s.x + s.z, 556, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 557, s.largo * 2);
            if (s.borde(x, z) > -3 || !o.libre(s, x, z, 1)) continue;
            // vueltos hacia el medio, por donde se pasa
            o.bloque(x, s.y + 1, z, Registros.ARBOLADO.get().de(Direction.getNearest(s.x - x, 0, s.z - z), van % 4));
            if (van % 4 == 1) o.bloque(x + 1, s.y, z, b(Blocks.SHROOMLIGHT));
            van++;
        }
    }

    /** En medio, uno viejo con una rama partida que no deja de sangrar. */
    private static void tocon(Obra o, Sala s) {
        int x = s.x, z = s.z + 7;
        arbol(o, x, s.y + 1, z, 19, 2.3);
        trazo(o, x, s.y + 4, z - 1, x - 3, s.y + 5, z - 4, 0.8, b(Registros.CORTEZA.get()));
        o.bloque(x - 3, s.y + 5, z - 4, b(Blocks.RED_TERRACOTTA));
        for (int a = -4; a <= 0; a++) for (int c = -6; c <= -2; c++)
            if (Math.hypot(a + 2, c + 4) < 2.4 && Lienzo.alto(o.hay(x + a, s.y, z + c)) == 1) o.bloque(x + a, s.y, z + c, b(azar(a, c, 558, 3) == 0 ? Blocks.RED_TERRACOTTA : Blocks.RED_CONCRETE));
        for (int y = 1; y <= 3; y += 2) hueco(o, x - 3, s.y + y, z - 4, b(Blocks.RED_STAINED_GLASS_PANE));
    }
}
