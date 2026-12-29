package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;

import com.nueveabismos.Registros;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

/** ALTO: destripa la historia. Lo que el quinto círculo tiene en Java: sus decorados y sus mecánicas. */
final class Quinto {
    /** Altura del agua en todo el círculo: dos por debajo de las salas de la superficie. */
    static final int AGUA = -2;
    private static final int ORILLA = 46, MAR = 90;

    private Quinto() {}

    /** «java manos sala x z»: el agua de los charcos tiene quien agarre. */
    public static final class Manos extends Cienaga {
        @Override protected Block agua() { return Registros.AGUANEGRA.get(); }
        @Override protected String textos() { return "regla.manos"; }
    }

    static void apuntar() {
        Ganchos.accion("manos", Manos::new);
        Ganchos.accion("travesia", Travesia::new);
        Ganchos.accion("zarpar", Embarque::new);
        Ganchos.accion("sigilo", Sigilo::new);
        Ganchos.accion("estampida", Estampida::new);
        Ganchos.adorno("pueblo_hundido", PuebloHundido::poner);
        Ganchos.adorno("campana_ahogada", Quinto::campana);
        Ganchos.adorno("mar", Quinto::mar);
        Ganchos.adorno("pantano", Quinto::pantano);
        Ganchos.adorno("ribera", Quinto::orilla);
        Ganchos.adorno("charcos_negros", Quinto::charcos);
        Ganchos.adorno("embarcadero", Quinto::embarcadero);
        Ganchos.adorno("barca", Quinto::barca);
        Ganchos.adorno("brocal", Quinto::brocal);
        Ganchos.adorno("sepulcros", Quinto::sepulcros);
        Ganchos.adorno("filtraciones", Quinto::goteras);
        Ganchos.adorno("aljibe", Quinto::aljibe);
        Ganchos.adorno("escano", Quinto::escano);
        Diques.apuntar();
    }

    static BlockState barro(int x, int y, int z) {
        int n = Tema.azar(x, y, z, 320, 8);
        return b(n < 4 ? Blocks.SOUL_SOIL : n < 6 ? Blocks.MUDDY_MANGROVE_ROOTS : n < 7 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT);
    }

    static Direction cualquiera(int x, int z) { return Direction.from2DDataValue(azar(x, z, 321, 4)); }

    // --- El agua -----------------------------------------------------------------------------------------

    /** Si esa columna, a la altura del agua, es de alguna sala, de un camino cubierto o de un pozo. */
    private static boolean ocupada(Obra o, int x, int z, double margen) {
        for (Sala t : o.salas.values()) if (t.bajo() <= AGUA && t.alto() >= AGUA && t.borde(x, z) <= margen) return true;
        for (Union u : o.uniones) {
            if (u.tipo == Union.Tipo.CAIDA) {
                if (Math.hypot(x - u.caeX, z - u.caeZ) <= u.mitad() + 2) return true;
                continue;
            }
            // bajo un camino al raso también hay agua
            if (margen < 0 && u.tipo != Union.Tipo.PASILLO) continue;
            double[] c = u.cerca(x, z);
            double y = u.suelo(c[1]);
            if (c[0] <= u.mitad() + Math.max(1.7, margen) && y >= AGUA - u.alto - 3 && y <= AGUA + 4) return true;
        }
        return false;
    }

    /** Agua negra hasta donde alcanza la vista. Alrededor de la sala que va en marcha, corriendo. */
    private static void mar(Obra o, Sala s) {
        boolean corre = o.uniones.stream().noneMatch(u -> u.a == s || u.b == s);
        int r = corre ? MAR : ORILLA + 18;
        BlockState a = b(corre ? Registros.CORRIENTE.get() : Registros.AGUANEGRA.get());
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            if (Math.hypot(Math.max(0, Math.abs(x - s.x) - s.ancho), Math.max(0, Math.abs(z - s.z) - s.largo)) > r) continue;
            if (o.hay(x, AGUA, z).isAir() && !ocupada(o, x, z, -99)) o.bloque(x, AGUA, z, a);
        }
    }

    /** Lo que asoma del agua alrededor: islotes con árboles muertos, juncos, tejados, ataúdes y los que siguen a golpes. */
    private static void pantano(Obra o, Sala s) {
        for (int i = 0; i < 130; i++) {
            double giro = azar(i, s.z, 322, 3600) * Math.PI / 1800, lejos = 5 + azar(s.z, i, 323, ORILLA);
            int x = s.x + (int) (Math.cos(giro) * (s.ancho + lejos)), z = s.z + (int) (Math.sin(giro) * (s.largo + lejos)), que = azar(x, z, 324, 20);
            int r = que < 6 ? 5 : que < 9 ? 7 : 3;
            if (ocupada(o, x, z, r + 1) || !o.hay(x, AGUA + 1, z).isAir() || !o.hay(x + r - 1, AGUA + 1, z).isAir() || !o.hay(x - r + 1, AGUA + 1, z).isAir()) continue;
            if (que < 6) {
                for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) {
                    double d = Math.hypot(a, c * 1.2) + azar(x + a, z + c, 325, 3) * 0.4;
                    if (d < 3.2) o.bloque(x + a, AGUA, z + c, barro(x + a, AGUA, z + c));
                    if (d < 1.6) o.bloque(x + a, AGUA + 1, z + c, barro(x + a, AGUA + 1, z + c));
                    if (d >= 1.6 && d < 4 && azar(x + a, z + c, 326, 3) == 0) hueco(o, x + a, AGUA + 1, z + c, b(Registros.JUNCO.get()));
                }
                arbolSeco(o, x, AGUA + 2, z, 6 + azar(x, z, 327, 7));
            } else if (que < 9) tejado(o, x, z);
            else if (que < 14) for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) { if (azar(x + a, z + c, 328, 3) == 0) hueco(o, x + a, AGUA + 1, z + c, b(Registros.JUNCO.get())); }
            else if (que < 16) o.bloque(x, AGUA + 1, z, Registros.ATAUD.get().de(cualquiera(x, z), 2 + i % 2));
            else o.bloque(x, AGUA + 1, z, Registros.FURIOSO.get().de(cualquiera(x, z), new int[] {0, 2, 2, 3}[que - 16]));
        }
    }

    /** El caballete de una casa que se ha tragado el agua, con su chimenea. */
    private static void tejado(Obra o, int x, int z) {
        boolean eje = azar(x, z, 329, 2) == 0;
        for (int k = -4; k <= 4; k++) for (int a = -3; a <= 3; a++) {
            int alto = 3 - Math.abs(a);
            for (int y = 0; y <= alto; y++) if (Tema.azar(x + a, y, z + k, 330, 9) > 0 || y < alto)
                o.bloque(x + (eje ? a : k), AGUA + y, z + (eje ? k : a), b(Math.abs(k) == 4 && y < alto ? Blocks.MUD_BRICKS : Tema.azar(a, y, k, 331, 4) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_PRISMARINE));
        }
        for (int y = 0; y <= 5; y++) o.bloque(x + (eje ? 1 : 2), AGUA + y, z + (eje ? 2 : 1), b(y == 5 ? Blocks.MOSSY_COBBLESTONE_WALL : Blocks.MOSSY_COBBLESTONE));
    }

    /** Tronco torcido, sin una hoja, con ramas que acaban en jirones. */
    static void arbolSeco(Obra o, int x, int y, int z, int alto) {
        double giro = azar(x, z, 332, 628) / 100.0, cae = 0.08 + azar(z, x, 333, 14) / 100.0;
        BlockState tronco = b(Blocks.DARK_OAK_WOOD), raiz = b(Blocks.MANGROVE_ROOTS);
        for (int l = 0; l < 4; l++) hueco(o, x + (l == 0 ? 1 : l == 1 ? -1 : 0), y, z + (l == 2 ? 1 : l == 3 ? -1 : 0), raiz);
        for (int k = 0; k <= alto; k++) {
            int px = x + (int) Math.round(Math.cos(giro) * k * cae), pz = z + (int) Math.round(Math.sin(giro) * k * cae);
            o.bloque(px, y + k, pz, tronco);
            if (k < 3 || k % 2 != alto % 2) continue;
            double g = giro + k * 2.1;
            int largo = 2 + (alto - k) / 3;
            for (int i = 1; i <= largo; i++) {
                int rx = px + (int) Math.round(Math.cos(g) * i), rz = pz + (int) Math.round(Math.sin(g) * i), ry = y + k + i / 2;
                hueco(o, rx, ry, rz, b(i == largo ? Blocks.DARK_OAK_FENCE : Blocks.DARK_OAK_WOOD));
                if (i >= largo - 1 && azar(rx, rz, 334, 2) == 0) for (int h = 1; h <= 1 + azar(rz, rx, 335, 3); h++) hueco(o, rx, ry - h, rz, b(Registros.ALGA.get()));
            }
        }
    }

    static void poste(Obra o, int x, int y, int z, int alto, int lado) {
        for (int k = 0; k <= alto; k++) o.bloque(x, y + k, z, b(k == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
        o.bloque(x + lado, y + alto, z, b(Blocks.DARK_OAK_FENCE));
        o.bloque(x + lado, y + alto - 1, z, colgado());
    }

    // --- La orilla ----------------------------------------------------------------------------------------

    /** Tierra que se deshace: juncos en el borde, árboles, ataúdes que ha devuelto el agua y postes que marcan el camino. */
    private static void orilla(Obra o, Sala s) {
        for (int x = s.x - s.ancho - 3; x <= s.x + s.ancho + 3; x++) for (int z = s.z - s.largo - 3; z <= s.z + s.largo + 3; z++) {
            double f = s.borde(x, z);
            boolean paso = !o.libreDePaso(x, s.y, z, 1);
            if (f > 0 && f <= 3 && !paso) {
                // el talud, con un ribete que no deja caerse
                o.bloque(x, s.y - (f > 1.6 ? 1 : 0), z, barro(x, s.y, z));
                if (f > 1.6) hueco(o, x, s.y, z, b(Registros.JUNCO.get()));
                else {
                    ribete(o, x, s.y, z);
                }
            } else if (f <= -1 && !paso && Lienzo.alto(o.hay(x, s.y, z)) == 1 && o.hay(x, s.y + 1, z).isAir()) {
                int q = azar(x, z, 338, 90);
                if (q < (f > -5 ? 24 : 1)) o.bloque(x, s.y + 1, z, b(Registros.JUNCO.get()));
                else if (q == 40 && f > -9) o.bloque(x, s.y + 1, z, Registros.LAPIDA.get().de(cualquiera(x, z), 1 + azar(z, x, 339, 3)));
            }
        }
        for (int i = 0; i < 40; i++) {
            int x = s.x - s.ancho + azar(i, s.x, 340, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 341, s.largo * 2);
            if (s.borde(x, z) > -3 || s.borde(x, z) < -11 || !o.libre(s, x, z, 2)) continue;
            if (i % 3 > 0) arbolSeco(o, x, s.y + 1, z, 7 + azar(x, z, 342, 7));
            else if (i % 2 == 0) for (int k = 0; k < 2; k++) o.bloque(x + k, s.y + 1, z, Registros.ATAUD.get().de(k == 0 ? Direction.WEST : Direction.NORTH, 2 + k));
            else {
                for (int k = 0; k < 3; k++) o.bloque(x, s.y + 1 + k, z, b(k == 2 ? Blocks.DARK_OAK_FENCE : Blocks.STRIPPED_DARK_OAK_LOG));
                o.bloque(x, s.y + 4, z, b(Blocks.SKELETON_SKULL));
            }
        }
        for (int z = -s.largo + 7; z < s.largo; z += 9) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * (6 + azar(z, l, 343, 2));
            if (o.libre(s, x, s.z + z, 1) && Math.floorMod(z / 9 + l, 2) == 0) poste(o, x, s.y + 1, s.z + z, 4, -l);
        }
    }

    /** Estacas que no se saltan y, a trechos, una maraña de raíces: por encima se ve el agua. */
    static void ribete(Obra o, int x, int y, int z) {
        boolean mata = Math.sin(x * 0.55) + Math.sin(z * 0.47) > 1.1;
        o.bloque(x, y + 1, z, b(mata ? Blocks.MANGROVE_ROOTS : Blocks.DARK_OAK_FENCE));
        if (mata) o.bloque(x, y + 2, z, b(Blocks.MANGROVE_ROOTS));
    }

    /** El vado: charcos de un bloque de hondo con manos dentro, y tablas o terrones a los que saltar de uno en otro. */
    private static void charcos(Obra o, Sala s) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = s.borde(x, z);
            if (f >= 0) {
                if (o.libreDePaso(x, s.y, z, 1)) {
                    ribete(o, x, s.y, z);
                }
                continue;
            }
            if (Math.abs(z - s.z) > s.largo - 4) continue;
            // terrones en damero: siempre hay uno a menos de cuatro pasos
            int fila = Math.floorDiv(z - s.z, 5), hz = Math.floorMod(z - s.z, 5) - 2, hx = Math.floorMod(x - s.x + (Math.floorMod(fila, 2) == 0 ? 0 : 5), 10) - 5;
            boolean seco = Math.hypot(hx, hz * 1.1) < 1.5 + azar(Math.floorDiv(x, 5), fila, 345, 3) * 0.35;
            if (seco) {
                if (Math.hypot(hx, hz) < 1 && azar(x, z, 346, 5) == 0 && o.libreDePaso(x, s.y, z, 2)) o.bloque(x, s.y + 1, z, Registros.LAPIDA.get().de(cualquiera(x, z), 3));
                continue;
            }
            o.bloque(x, s.y, z, b(Registros.AGUANEGRA.get()));
            o.bloque(x, s.y - 1, z, b(Blocks.SOUL_SOIL));
            hueco(o, x, s.y - 2, z, b(Blocks.SOUL_SOIL));
            int q = azar(x, z, 347, 34);
            if (q < 1) o.bloque(x, s.y + 1, z, Registros.FURIOSO.get().de(cualquiera(x, z), 2));
            else if (q < 4) o.bloque(x, s.y + 1, z, b(Registros.JUNCO.get()));
            else if (q == 5 && o.libreDePaso(x, s.y, z, 2)) o.bloque(x, s.y + 1, z, Registros.FURIOSO.get().de(cualquiera(x, z), 3));
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 5; z < s.largo - 3; z += 9) {
            int x = s.x + l * (s.ancho - 2);
            if (o.libreDePaso(x, s.y, s.z + z, 1)) poste(o, x, s.y + 1, s.z + z, 5, -l);
        }
    }

    /** Tablas sobre pilotes, una mesa con lo que han pagado otros y los que esperan sin tener con qué. */
    private static void embarcadero(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            boolean borde = Math.abs(x) == s.ancho || Math.abs(z) == s.largo;
            if (borde && o.libreDePaso(px, s.y, pz, 1)) {
                o.bloque(px, s.y + 1, pz, b(Math.floorMod(x + z, 6) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
                if (Math.floorMod(x + z, 6) == 0) o.bloque(px, s.y + 2, pz, Math.floorMod(x + z, 12) == 0 ? b(Blocks.LANTERN) : b(Blocks.DARK_OAK_FENCE));
            }
            if (Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0) for (int y = 1; y <= 5; y++) o.bloque(px, s.y - y, pz, b(Blocks.STRIPPED_DARK_OAK_LOG));
            if (!borde && azar(px, pz, 348, 60) == 0 && o.libre(s, px, pz, 0)) o.bloque(px, s.y + 1, pz, Registros.MONEDAS.get().de(cualquiera(px, pz), 0));
        }
        // la cola, a un lado: todos miran al agua
        for (int z = -s.largo + 3; z <= s.largo - 4; z += 2) {
            int x = s.x - s.ancho + 2 + azar(z, 3, 349, 2);
            if (o.libreDePaso(x, s.y, s.z + z, 0)) o.bloque(x, s.y + 1, s.z + z, Registros.ANIMA.get().de(Direction.SOUTH, azar(z, 5, 350, 4)));
        }
        int mx = s.x + s.ancho - 3, mz = s.z - 1;
        for (int k = -1; k <= 1; k++) o.bloque(mx, s.y + 1, mz + k, b(Blocks.DARK_OAK_SLAB).setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP));
        o.bloque(mx, s.y + 2, mz, Registros.MONEDAS.get().de(Direction.WEST, 1));
        o.bloque(mx, s.y + 2, mz + 1, vela(3));
        o.bloque(mx, s.y + 2, mz - 1, b(Registros.BALANZA.get()));
    }

    // --- La barca -----------------------------------------------------------------------------------------

    /** Medio ancho a esa altura de la eslora. */
    private static double manga(Sala s, int z) { return z > s.largo - 6 ? s.ancho - (z - s.largo + 6) * 0.5 : z < -s.largo + 3 ? s.ancho - 1 : s.ancho; }
    private static boolean abordo(Sala s, int x, int z) { return Math.abs(z) <= s.largo && Math.abs(x) <= manga(s, z); }

    /**
     * Una gabarra ancha, con la plancha a popa y a proa. Es la misma en todas las salas que la llevan, para poder pasar de una a otra; solo cambia qué
     * plancha está bajada, que es la que da a un camino.
     */
    private static void barca(Obra o, Sala s) {
        boolean popa = o.uniones.stream().anyMatch(u -> u.b == s), proa = o.uniones.stream().anyMatch(u -> u.a == s);
        BlockState casco = b(Blocks.STRIPPED_DARK_OAK_WOOD);
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            for (int y = -7; y <= 4; y++) o.lienzo.quitar(px, s.y + y, pz);
            if (!abordo(s, x, z)) continue;
            boolean borde = !abordo(s, x + 1, z) || !abordo(s, x - 1, z) || !abordo(s, x, z + 1) || !abordo(s, x, z - 1);
            int t = Tema.azar(x, 0, Math.floorDiv(z + (x & 1) * 2, 4), 351, 9);
            o.bloque(px, s.y, pz, b(t < 5 ? Blocks.DARK_OAK_PLANKS : t < 8 ? Blocks.SPRUCE_PLANKS : Blocks.MUDDY_MANGROVE_ROOTS));
            for (int y = 1; y <= 3; y++) if (borde || y == 3) o.bloque(px, s.y - y, pz, casco);
            if (!borde) continue;
            boolean plancha = Math.abs(x) <= 2 && Math.abs(z) == s.largo;
            if (plancha && (z < 0 ? popa : proa)) continue;
            // una sola valla: que se vea pasar lo de fuera
            boolean poste = Math.floorMod(z, 7) == 0;
            o.bloque(px, s.y, pz, casco);
            for (int y = 1; y <= (plancha || poste ? 2 : 1); y++) o.bloque(px, s.y + y, pz, b(plancha ? Blocks.DARK_OAK_PLANKS : poste ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
        }
        // el palo, la verga y lo que queda de la vela
        for (int y = 1; y <= 15; y++) o.bloque(s.x, s.y + y, s.z + 3, b(Blocks.STRIPPED_DARK_OAK_LOG));
        for (int x = -6; x <= 6; x++) {
            if (x != 0) o.bloque(s.x + x, s.y + 13, s.z + 3, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            int largo = 4 + azar(x, 7, 352, 4);
            for (int y = 1; y <= largo; y++) if (Tema.azar(x, y, 0, 353, 8) > 0) o.bloque(s.x + x, s.y + 13 - y, s.z + 4, b(Tema.azar(x, y, 1, 354, 4) == 0 ? Blocks.BLACK_WOOL : Blocks.GRAY_WOOL));
        }
        // el fanal de proa, el timón y los remos
        for (int l = -1; l <= 1; l += 2) {
            for (int y = 1; y <= 4; y++) o.bloque(s.x + l * 4, s.y + y, s.z + s.largo - 3, b(y == 1 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_FENCE));
            o.bloque(s.x + l * 4, s.y + 5, s.z + s.largo - 3, b(Blocks.LANTERN));
            for (int k = 0; k <= 4; k++) o.bloque(s.x + l * (s.ancho + k), s.y + (k < 1 ? 1 : -k / 2), s.z - 2, b(k == 4 ? Blocks.DARK_OAK_PLANKS : Blocks.STRIPPED_DARK_OAK_LOG).trySetValue(BlockStateProperties.AXIS, Direction.Axis.X));
            // lo que llevan: ataúdes de dos en dos, atados
            for (int z : new int[] {-10, -7, 1, 5}) {
                int px = s.x + l * (s.ancho - 1);
                o.bloque(px, s.y + 1, s.z + z, Registros.ATAUD.get().de(l < 0 ? Direction.EAST : Direction.WEST, 2));
                if (azar(z, l, 355, 2) == 0) o.bloque(px, s.y + 1, s.z + z + 1, b(Blocks.BARREL));
            }
        }
        o.bloque(s.x, s.y + 1, s.z - s.largo + 2, b(Blocks.STRIPPED_DARK_OAK_LOG));
        o.bloque(s.x, s.y + 2, s.z - s.largo + 2, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
        o.bloque(s.x, s.y + 2, s.z - s.largo + 3, b(Blocks.DARK_OAK_FENCE));
    }

    // --- Del agua al fondo ---------------------------------------------------------------------------------

    /** Cuatro postes, un tejadillo y un torno sobre el pozo. */
    private static void brocal(Obra o, Sala s) {
        for (Union u : o.uniones) if (u.tipo == Union.Tipo.CAIDA && u.a == s) {
            int r = u.ancho / 2 + 2;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                boolean poste = Math.abs(x) == r && Math.abs(z) == r;
                double d = Math.hypot(x, z);
                if (d > u.mitad() && d < u.mitad() + 1.4) o.bloque(u.caeX + x, s.y, u.caeZ + z, b(azar(x, z, 356, 3) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS));
                if (poste) for (int y = 1; y <= 6; y++) o.bloque(u.caeX + x, s.y + y, u.caeZ + z, b(y < 3 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STRIPPED_DARK_OAK_LOG));
                int sube = r + 1 - Math.abs(x);
                o.bloque(u.caeX + x, s.y + 6 + (sube + 1) / 2, u.caeZ + z, b(azar(x, z, 357, 4) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_PRISMARINE));
            }
            for (int z = -r; z <= r; z++) o.bloque(u.caeX, s.y + 6, u.caeZ + z, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, Direction.Axis.Z));
            for (int y = 3; y <= 5; y++) o.bloque(u.caeX, s.y + y, u.caeZ, y == 3 ? colgado() : b(Blocks.CHAIN));
        }
    }

    /** La campana ha bajado hasta el pie de la torre: se puede tocar desde el suelo. */
    private static void campana(Obra o, Sala s) {
        for (int y = 3; y <= 6; y++) o.bloque(s.x, s.y + y, s.z, b(Blocks.CHAIN));
        o.bloque(s.x, s.y + 2, s.z, b(Registros.CAMPANA.get()));
        o.campanas.put("ahogada", new net.minecraft.core.BlockPos(s.x, s.y + 2, s.z));
    }

    // --- Bajo la iglesia ------------------------------------------------------------------------------------

    /** Nichos hasta el techo, dos filas de sepulcros con quien duerme encima y agua en las juntas. */
    private static void sepulcros(Obra o, Sala s) {
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 3; z <= s.largo - 3; z += 5) {
            int x = s.x + l * 7, pz = s.z + z;
            if (!o.libre(s, x, pz, 1)) continue;
            for (int k = -1; k <= 1; k++) for (int a = 0; a <= 1; a++) o.bloque(x + a * l, s.y + 1, pz + k, b(azar(x + a, pz + k, 358, 4) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.POLISHED_ANDESITE));
            o.bloque(x, s.y + 2, pz, Registros.ATAUD.get().de(l < 0 ? Direction.EAST : Direction.WEST, azar(x, pz, 359, 3) == 0 ? 3 : 2));
            if (azar(x, pz, 360, 2) == 0) o.bloque(x + l, s.y + 2, pz - 1, vela(2).setValue(BlockStateProperties.LIT, true));
        }
        Segundo.arrimados(o, s, (p, d) -> {
            if (Math.floorMod(p.getX() + p.getZ(), 7) < 4) for (int y = 1; y <= s.muro - 4; y++) o.bloque(p.getX() + d.getOpposite().getStepX(), s.y + y, p.getZ() + d.getOpposite().getStepZ(), b(Registros.ATAUDES.get()));
        });
    }

    /** Raíces y agua que cuelgan del techo, y musgo donde caen. */
    private static void goteras(Obra o, Sala s) {
        for (int x = s.x - s.ancho + 1; x < s.x + s.ancho; x++) for (int z = s.z - s.largo + 1; z < s.z + s.largo; z++) {
            if (s.borde(x, z) > -1) continue;
            int q = azar(x, z, 361, 46), techo = s.y + s.muro - (s.borde(x, z) < -3 ? 0 : 1);
            if (q == 0) for (int k = 0; k < 2 + azar(z, x, 362, 4); k++) hueco(o, x, techo - k, z, b(Registros.ALGA.get()));
            else if (q == 1) for (int k = 0; k < 2; k++) hueco(o, x, techo - k, z, b(k == 0 ? Blocks.DARK_OAK_FENCE : Registros.ALGA.get()));
            if (q < 2 && o.libre(s, x, z, 0)) o.bloque(x, s.y, z, b(Blocks.MOSS_BLOCK));
        }
    }

    /** Una cisterna redonda: columnas que se pierden arriba y, en medio, el agua con lo que tiene dentro. */
    private static void aljibe(Obra o, Sala s) {
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double d = Math.hypot(x, z);
            int px = s.x + x, pz = s.z + z;
            if (d < 6) {
                o.bloque(px, s.y, pz, b(Registros.AGUANEGRA.get()));
                o.bloque(px, s.y - 1, pz, b(Blocks.PRISMARINE_BRICKS));
                o.bloque(px, s.y - 2, pz, b(Blocks.PRISMARINE_BRICKS));
                if (azar(px, pz, 363, 11) == 0) o.bloque(px, s.y + 1, pz, Registros.FURIOSO.get().de(cualquiera(px, pz), azar(pz, px, 364, 3) == 0 ? 3 : 2));
            } else if (d < 7.2) o.bloque(px, s.y, pz, b(Blocks.DARK_PRISMARINE));
        }
        for (int i = 0; i < 8; i++) {
            double g = (i + 0.5) * Math.PI / 4;
            int x = s.x + (int) Math.round(Math.cos(g) * 10), z = s.z + (int) Math.round(Math.sin(g) * 10);
            if (!o.libreDePaso(x, s.y, z, 1)) continue;
            for (int y = 1; y < s.muro + 1; y++) o.bloque(x, s.y + y, z, b(y == 1 || y == s.muro ? Blocks.CHISELED_STONE_BRICKS : y == 6 ? Blocks.SEA_LANTERN : Tema.azar(x, y, z, 365, 3) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.PRISMARINE_BRICKS));
        }
        // el chorro que lo llena, desde una boca del techo
        for (int y = 1; y <= s.muro; y++) o.bloque(s.x, s.y + y, s.z, b(Registros.AGUANEGRA.get()));
    }

    // --- El banco ---------------------------------------------------------------------------------------------

    /** Un banco de plaza para gigantes, con dos bastones apoyados y, detrás, la pizarra en la que se llevan la cuenta. */
    private static void escano(Obra o, Sala s) {
        int z = s.z + 13, y = s.y;
        BlockState tabla = b(Blocks.SPRUCE_PLANKS), hierro = b(Blocks.POLISHED_DEEPSLATE);
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 4; k++) for (int h = 1; h <= (k == 4 ? 13 : 4); h++) if (k == 0 || k == 4 || h == 4) o.bloque(s.x + l * 10, y + h, z + k, hierro);
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 4; k++) o.bloque(s.x + l * 10, y + 7, z + k, hierro);
        for (int l = -1; l <= 1; l += 2) for (int h = 5; h <= 6; h++) o.bloque(s.x + l * 10, y + h, z, hierro);
        for (int x = -11; x <= 11; x++) {
            // tres tablas de asiento y tres de respaldo, alguna partida
            for (int k = 0; k <= 4; k++) if (k != 1 && !(k == 0 && x > 5 && x < 9)) o.bloque(s.x + x, y + 5, z + k, tabla);
            for (int h : new int[] {8, 9, 11, 12}) if (!(h > 10 && x < -4 && x > -8)) o.bloque(s.x + x, y + h, z + 4, tabla);
        }
        for (int l = -1; l <= 1; l += 2) {
            int bx = s.x + l * 14;
            for (int h = 1; h <= 12; h++) o.bloque(bx - l * (h / 5), y + h, z + 1, b(Blocks.STRIPPED_DARK_OAK_WOOD));
            for (int k = 0; k <= 3; k++) o.bloque(bx - l * 2, y + 12 + (k == 1 || k == 2 ? 1 : 0), z + 1 - k, b(Blocks.STRIPPED_DARK_OAK_WOOD));
        }
        // dos columnas de rayas, de cinco en cinco, que siempre van iguales
        for (int x = -9; x <= 9; x++) for (int h = 0; h <= 9; h++) {
            boolean marco = Math.abs(x) == 9 || h == 0 || h == 9;
            int c = Math.abs(x);
            boolean raya = !marco && x != 0 && c >= 2 && (h % 4 != 0 && c % 2 == 0 || h % 4 == 2 && c <= 8);
            o.bloque(s.x + x, y + 14 + h, z + 5, b(marco ? Blocks.STRIPPED_DARK_OAK_WOOD : raya ? Blocks.BONE_BLOCK : x == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.BLACK_CONCRETE));
        }
        for (int l = -1; l <= 1; l += 2) for (int h = 1; h <= 14; h++) o.bloque(s.x + l * 8, y + h, z + 5, b(Blocks.STRIPPED_DARK_OAK_LOG));
        // faroles de plaza, del mismo tamaño que el banco
        for (int i = 0; i < 4; i++) {
            int x = s.x + (i % 2 == 0 ? 17 : -17), pz = s.z + (i < 2 ? -7 : 8);
            if (!o.libreDePaso(x, s.y, pz, 1)) continue;
            for (int h = 1; h <= 9; h++) o.bloque(x, y + h, pz, h == 1 ? hierro : b(Blocks.POLISHED_DEEPSLATE_WALL));
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) for (int h = 10; h <= 12; h++) o.bloque(x + a, y + h, pz + c, h == 12 ? hierro : a == 0 && c == 0 ? b(Blocks.SHROOMLIGHT) : a != 0 && c != 0 ? b(Blocks.POLISHED_DEEPSLATE_WALL) : b(Blocks.ORANGE_STAINED_GLASS));
        }
    }
}
