package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Noveno.carambano;
import static com.nueveabismos.circulo.Noveno.desertor;
import static com.nueveabismos.circulo.Noveno.firme;
import static com.nueveabismos.circulo.Noveno.helado;
import static com.nueveabismos.circulo.Noveno.jornada;
import static com.nueveabismos.circulo.Noveno.negro;
import static com.nueveabismos.circulo.Noveno.nieve;
import static com.nueveabismos.circulo.Noveno.transparente;
import static com.nueveabismos.circulo.Noveno.yacente;
import static com.nueveabismos.circulo.Quinto.cualquiera;
import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.caja;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. La segunda parte del noveno círculo: el campo de los dos hermanos, el espejo y la subida por el ala. */
final class Alas {
    private Alas() {}

    static void apuntar() {
        Ganchos.accion("grilletes", Grilletes::new);
        Ganchos.accion("reflejo", Reflejo::new);
        Ganchos.accion("cordada", Cordada::new);
        Ganchos.adorno("surcos", Alas::surcos);
        Ganchos.adorno("era_quijada", Alas::era);
        Ganchos.adorno("azogue", Alas::azogue);
        Ganchos.adorno("dos_lunas", Alas::lunas);
        Ganchos.adorno("plumas", Alas::plumas);
        Ganchos.adorno("sima_ala", Alas::sima);
        Ganchos.adorno("cornisa_ala", Alas::cornisa);
        Ganchos.adorno("percha_ala", Alas::percha);
    }

    static BlockState ofrenda(Direction d, int tipo) { return Registros.OFRENDA.get().de(d, tipo); }
    static BlockState pluma(Direction d, int tipo) { return Registros.PLUMA.get().de(d, tipo); }
    private static BlockState hueso() { return b(Blocks.BONE_BLOCK); }
    private static BlockState tronco(Direction.Axis eje) { return Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eje); }

    // --- El monte ------------------------------------------------------------------------------------------

    /** Las dos salas en las que el terreno de alrededor va cuesta arriba. */
    static boolean enCuesta(Sala s) { return s.id.equals("plumas") || s.id.equals("barranca"); }
    /** Cada una pone el terreno de su mitad, para que no se monten. */
    static boolean ajeno(Sala s, int z) {
        if (!enCuesta(s)) return false;
        return s.id.equals("plumas") ? z > s.z + s.largo + 9 : z <= s.z - s.largo - 9 || z > s.z + s.largo + 12;
    }
    /** El suelo de alrededor a esa altura del camino: entre las dos salas sube con él. */
    static int monte(Sala s, int z) {
        if (!enCuesta(s)) return s.y;
        double t = s.id.equals("plumas") ? (z - s.z - s.largo) / 18.0 : 1 + (z - s.z + s.largo) / 18.0;
        return s.y + (int) Math.round(8 * (s.id.equals("plumas") ? Math.clamp(t, 0, 1) : Math.clamp(t, 0, 1) - 1));
    }

    // --- 4. Los dos hermanos ---------------------------------------------------------------------------------

    /** Dónde está cada poste (z), y a cuántos bloques de él, la valla que abre al caer. */
    private static final int[] POSTES = {-14, 0, 14};
    private static final int VALLA = 5;

    /** Un campo arado que se heló: a un lado, gavillas; al otro, el rebaño. Tres setos de hielo lo cortan de parte a parte. */
    private static void surcos(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            int surco = Math.floorMod(x + (int) Math.round(Math.sin(z * 0.12) * 1.5), 4);
            if (Math.abs(x) > 2 && surco < 2) o.bloque(px, s.y, pz, surco == 0 ? negro() : azar(x, z, 1000, 3) == 0 ? b(Blocks.GRAVEL) : b(Blocks.COARSE_DIRT));
        }
        for (int i = 0; i < POSTES.length; i++) {
            Map<Long, BlockState> cae = new LinkedHashMap<>();
            // sigue por la ladera, cada vez más alto: no se rodea
            for (int x = -s.ancho - 13; x <= s.ancho + 13; x++) {
                int z = s.z + POSTES[i] + VALLA, px = s.x + x;
                double sale = Math.max(0, s.borde(px, z));
                int alto = 3 + azar(x, i, 1001, 2) + (int) Math.min(5, sale * 1.5);
                boolean medio = Math.abs(x) <= 2;
                for (int y = 1; y <= alto; y++) {
                    o.bloque(px, s.y + y, z, y == alto ? carambano(cualquiera(px, z), 2) : medio || azar(x, y, 1002 + i, 3) == 0 ? transparente() : firme());
                    if (medio) cae.put(BlockPos.asLong(px, s.y + y, z), b(Blocks.AIR));
                }
            }
            o.decorado("valla_" + i, cae);
        }
        // dos altares de piedras sin labrar: uno todavía humea, y el otro nunca prendió
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 13, z = s.z - 6;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) for (int y = 1; y <= 2; y++) if (y == 1 || a != 0 || c != 0 || l > 0) o.bloque(x + a, s.y + y, z + c, b(azar(a, c + y * 3, 1005, 3) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE));
            if (l < 0) o.bloque(x, s.y + 2, z, b(Blocks.SOUL_CAMPFIRE));
            o.bloque(x, s.y + 3, z, l > 0 ? ofrenda(Direction.WEST, 0) : ofrenda(Direction.EAST, 1));
        }
        for (int z = -s.largo + 5; z <= s.largo - 5; z += 3) for (int l = -1; l <= 1; l += 2) for (int f = 8; f <= 16; f += 4) {
            int x = s.x + l * f + azar(z, f, 1006, 2), pz = s.z + z, que = azar(x, pz, 1007, 7);
            if (que > 3 || !o.libre(s, x, pz, 0)) continue;
            o.bloque(x, s.y + 1, pz, l > 0 ? ofrenda(cualquiera(x, pz), 0) : ofrenda(cualquiera(x, pz), que == 3 ? 3 : 1));
        }
        for (int[] p : new int[][] {{9, 21}, {-10, 7}}) if (o.libre(s, s.x + p[0], s.z + p[1], 0)) o.bloque(s.x + p[0], s.y + 1, s.z + p[1], ofrenda(Direction.NORTH, 2));
    }

    /** Una era redonda, de trillar, dentro de una quijada tumbada: los dientes la rodean. En medio, la argolla de la que salen dos cadenas. */
    private static void era(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double r = Math.hypot(x, z);
            if (r < 15.5) o.bloque(s.x + x, s.y, s.z + z, r > 14.3 ? b(Blocks.POLISHED_DEEPSLATE) : r < 2.6 ? b(Blocks.CHISELED_DEEPSLATE) : Math.floorMod((int) Math.round(r), 4) == 0 ? b(Blocks.POLISHED_DEEPSLATE) : azar(x, z, 1010, 11) == 0 ? nieve() : azar(x, z, 1011, 4) == 0 ? b(Blocks.COBBLED_DEEPSLATE) : b(Blocks.DEEPSLATE_TILES));
        }
        // las dos ramas del hueso, abiertas por delante; detrás se juntan, por encima del paso
        for (int k = 0; k <= 160; k++) for (int l = -1; l <= 1; l += 2) {
            double t = k / 160.0, g = Math.PI * (0.62 - t * 1.05), x = l * Math.cos(g) * 18.4, z = -Math.sin(g) * 18.4;
            int px = s.x + (int) Math.round(x), pz = s.z + (int) Math.round(z), sube = (int) Math.round(Math.pow(t, 6) * 4);
            if (t > 0.985 || Math.abs(x) < 4) continue;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (Math.abs(a) + Math.abs(c) < 2 && s.dentro(px + a, pz + c) && o.libreDePaso(px + a, s.y, pz + c, 0)) for (int y = 1; y <= 2 + sube; y++) o.bloque(px + a, s.y + y, pz + c, hueso());
            if (k % 13 == 6 && t < 0.9) {
                // cada diente se curva hacia dentro y se afila: muelas anchas al fondo y colmillos delante
                int alto = 5 + (int) (t * 7) + k % 2;
                for (int y = 1; y <= alto; y++) {
                    double f = y / (double) alto, m = 0.93 - f * f * 0.1;
                    int dx = s.x + (int) Math.round(x * m), dz = s.z + (int) Math.round(z * m), g2 = f < 0.45 ? 1 : 0;
                    for (int a = 0; a <= g2; a++) for (int c = 0; c <= g2; c++) if (o.libreDePaso(dx + a, s.y, dz + c, 0)) o.bloque(dx + a, s.y + y, dz + c, f < 0.3 ? firme() : nieve());
                }
            }
        }
        // los eslabones, medio hundidos, hacia cada lado
        for (int l = -1; l <= 1; l += 2) for (int k = 2; k < 14; k++) o.bloque(s.x + l * k, s.y, s.z + (int) Math.round(Math.sin(k * 0.7 * l) * 1.2), b(k % 2 == 0 ? Blocks.NETHERITE_BLOCK : Blocks.POLISHED_BLACKSTONE));
    }

    // --- 5. El espejo ------------------------------------------------------------------------------------------

    /** La sala partida por un espejo que se ve a través, igual a los dos lados: lo que hay en uno está también en el otro. */
    private static void azogue(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (!s.dentro(s.x + x, s.z + z)) continue;
            int a = Math.abs(x);
            o.bloque(s.x + x, s.y, s.z + z, a == 1 || a == s.ancho - 1 || Math.floorMod(z, 6) == 1 ? b(Blocks.POLISHED_DEEPSLATE) : (a + Math.floorMod(z, 6)) % 5 == 0 ? firme() : negro());
        }
        for (int z = -16; z <= 16; z++) for (int y = 1; y < s.muro; y++) {
            boolean marco = Math.floorMod(z, 6) == 4 || y == 1 && Math.floorMod(z, 6) > 5 || y == 9 || Math.abs(z) == 16;
            o.bloque(s.x, s.y + y, s.z + z, marco ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : y > 9 ? firme() : transparente());
        }
        // las marcas, con su cerco, a los dos lados
        for (int[] m : Reflejo.MARCAS) for (int l = -1; l <= 1; l += 2) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            double r = Math.hypot(x, z);
            if (r < 2.4) o.bloque(s.x + l * m[0] + x, s.y, s.z + m[1] + z, r > 1.5 ? b(Blocks.CHISELED_DEEPSLATE) : r < 0.5 ? b(Blocks.SEA_LANTERN) : nieve());
        }
        // espejos de cuerpo entero en las paredes; dentro de algunos, quien se quedó mirando
        arrimados(o, s, (p, d) -> {
            int v = Math.floorMod(p.getZ() - s.z, 6), x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            if (d.getAxis() == Direction.Axis.Z || !o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) return;
            for (int y = 1; y <= 7; y++) {
                boolean luna = v > 0 && v < 4 && y > 1 && y < 7;
                o.bloque(x, s.y + y, z, luna ? transparente() : v > 4 || y == 7 ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : b(Blocks.POLISHED_BLACKSTONE));
                if (!luna) continue;
                int fx = x + d.getStepX();
                o.bloque(fx, s.y + y, z, y == 2 && v == 2 ? helado(d.getOpposite(), 3) : b(Blocks.AIR));
                o.bloque(fx + d.getStepX(), s.y + y, z, y == 6 && v == 2 ? b(Blocks.SEA_LANTERN) : negro());
            }
        });
        // carámbanos en pareja, también del derecho y del revés
        for (int i = 0; i < 26; i++) {
            int x = 2 + azar(i, 3, 1020, s.ancho - 3), z = s.z - s.largo + 2 + azar(i, 4, 1021, s.largo * 2 - 4), y = s.y + s.muro - 1;
            for (int l = -1; l <= 1; l += 2) {
                hueco(o, s.x + l * x, y, z, firme());
                hueco(o, s.x + l * x, y - 1, z, carambano(Direction.NORTH, i % 2));
            }
        }
    }

    /** Una sala redonda con dos lunas enfrentadas: en cada una, detrás del hielo, alguien que no es quien la mira. */
    private static void lunas(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double r = Math.hypot(x, z);
            if (r > s.ancho - 0.5) continue;
            o.bloque(s.x + x, s.y, s.z + z, r > 14 ? negro() : r > 13 ? b(Blocks.POLISHED_DEEPSLATE) : Math.abs(x) < 1 ? b(Blocks.POLISHED_BLACKSTONE) : negro());
            // dos medias lunas claras en el suelo, con la luz por debajo
            if (r < 9 && Math.hypot(Math.abs(x) - 12, z) > 8.6 && x != 0) {
                o.bloque(s.x + x, s.y, s.z + z, transparente());
                o.bloque(s.x + x, s.y - 1, s.z + z, azar(x, z, 1030, 9) == 0 ? b(Blocks.SEA_LANTERN) : firme());
            }
        }
        for (int l = -1; l <= 1; l += 2) for (int z = -6; z <= 6; z++) for (int y = 1; y <= 13; y++) {
            double r = Math.hypot(z, (y - 7) * 0.95);
            if (r > 6.4) continue;
            int x = s.x + l * 13;
            boolean marco = r > 5.4 || y == 1;
            o.bloque(x, s.y + y, s.z + z, marco ? b(y % 3 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS) : transparente());
            if (s.dentro(x + l, s.z + z)) o.bloque(x + l, s.y + y, s.z + z, marco ? negro() : b(Blocks.AIR));
            hueco(o, x + l * 2, s.y + y, s.z + z, marco || r < 4 ? negro() : b(Blocks.SEA_LANTERN));
        }
        // a un lado, uno que se hiela; al otro, uno al que ya le ha llegado
        for (int l = -1; l <= 1; l += 2) {
            int x = s.x + l * 14;
            o.bloque(x, s.y + 1, s.z, firme());
            o.bloque(x, s.y + 2, s.z, l < 0 ? helado(Direction.EAST, 3) : desertor(Direction.WEST, 2));
            if (l > 0) o.bloque(x, s.y + 1, s.z - 2, jornada(Direction.WEST, 0));
        }
    }

    // --- 6. El viento de las alas ------------------------------------------------------------------------------

    /** Una pluma grande como una torre: el cañón, y a los lados las barbas, que se estrechan hacia la punta. {@code enX}: hacia dónde da la cara. */
    private static void plumon(Obra o, int x, int y, int z, int alto, boolean enX, double vence) {
        int medio = Math.max(2, (int) Math.round(alto * 0.14));
        for (int k = -2; k <= alto; k++) {
            double t = Math.max(0, k) / (double) alto;
            int c = (int) Math.round(vence * t * t * alto);
            for (int a = -medio - 1; a <= medio; a++) {
                BlockState que = barba(k - Math.abs(a) * 0.9, alto - 1.6 * Math.abs(a), a, medio, alto);
                if (que != null) hueco(o, x + (enX ? 0 : a) + (enX ? c : 0), y + k, z + (enX ? a : 0) + (enX ? 0 : c), que);
            }
        }
    }

    /** Lo que hay a ese lado del cañón, o null: las barbas nacen de él y suben en diagonal, un lado más ancho que el otro; {@code k}, a qué altura nacen. */
    private static BlockState barba(double k, double hasta, int a, int medio, int alto) {
        if (a == 0) return firme();
        double t = k / alto;
        if (t < 0.2 || k > hasta || Math.abs(a) > (a < 0 ? medio + 1 : medio) * Math.min(1, (t - 0.2) * 5 + 0.3) * Math.min(1, (1.02 - t) * 3.2)) return null;
        return Math.floorMod((int) Math.floor(k), 6) == 0 ? firme() : nieve();
    }

    /** Lo que se le cayó al ala: plumas clavadas de punta alrededor, unas derechas y otras vencidas; el centro, libre. */
    private static void plumas(Obra o, Sala s) {
        int[][] p = {{17, -9, 19}, {-18, -4, 23}, {15, 9, 14}, {-14, 13, 17}, {-13, -15, 12}, {9, 20, 21}, {-8, 21, 12}, {28, 2, 30}, {-30, 10, 34}, {25, 22, 26}, {-26, -16, 22}};
        for (int i = 0; i < p.length; i++) {
            int x = s.x + p[i][0], z = s.z + p[i][1], y = s.y + 1;
            if (!o.libreDePaso(x, s.y, z, 3)) continue;
            while (!o.hay(x, y, z).isAir() && y < s.y + 12) y++;
            plumon(o, x, y, z, p[i][2], i % 2 == 0, (i % 3 == 0 ? -0.22 : i % 3 == 1 ? 0.12 : 0.26));
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (a != 0 || c != 0) hueco(o, x + a, y, z + c, azar(a, c + i, 1040, 2) == 0 ? nieve() : b(Blocks.SNOW));
        }
        sembrar(o, s, 26, 11);
    }

    /** Plumas del tamaño de un hombre, donde quepan, a más de {@code libre} del centro. */
    private static void sembrar(Obra o, Sala s, int cuantas, double libre) {
        for (int k = 0; k < cuantas; k++) {
            double g = k * 2.399, r = libre + (s.ancho - libre - 2) * azar(k, 1, 1041, 100) / 100.0;
            int x = s.x + (int) Math.round(Math.cos(g) * r), z = s.z + (int) Math.round(Math.sin(g) * r * s.largo / s.ancho), que = azar(k, 2, 1042, 9);
            if (o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, que == 8 ? helado(cualquiera(x, z), 2) : pluma(cualquiera(x, z), que % 4));
        }
    }

    /** De z a z, el fondo de cada tramo de la sima. */
    private static int suelo(int z) {
        if (z < -14 || z >= Cordada.PARED[2]) return 0;
        if (z < Cordada.FONDO + 9) return Math.max(Cordada.FONDO, -(z + 15));
        for (int i = 2; i > 0; i--) if (z >= Cordada.PARED[i - 1]) return Cordada.FONDO + Cordada.SALTO * i;
        return Cordada.FONDO;
    }

    /** La raja que el ala abrió al caer: se baja por los cascotes y se sube por tres paredes. Abajo hay luz, y gente en el hielo. */
    private static void sima(Obra o, Sala s) {
        int lado = 11, hondo = Cordada.FONDO - 3;
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (!s.dentro(s.x + x, s.z + z) || z < -15 || z > 17) continue;
            int orilla = lado + azar(x > 0 ? 1 : 0, Math.floorDiv(z, 3), 1050, 2);
            boolean dentro = Math.abs(x) < orilla;
            int alto = dentro ? suelo(z) : 0;
            for (int y = hondo; y <= 0; y++) {
                boolean borde = !dentro || z >= Cordada.PARED[0];
                BlockState que = y > alto ? b(Blocks.AIR) : y == alto ? alto == Cordada.FONDO ? azar(x, z, 1051, 4) == 0 ? transparente() : negro() : nieve()
                        : borde && y > alto - 6 && Math.sin(x * 0.8 + z * 0.8 + y * 0.5) > 0.72 ? transparente() : azar(x + y * 7, z, 1052, 3) == 0 ? firme() : negro();
                o.bloque(s.x + x, s.y + y, s.z + z, que);
            }
            if (dentro && alto == Cordada.FONDO) o.bloque(s.x + x, s.y + alto - 1, s.z + z, azar(x, z, 1053, 5) == 0 ? b(Blocks.SEA_LANTERN) : negro());
        }
        // el sitio de cada subida se ve de lejos: la pared, rayada de arriba abajo, y un farolillo al lado
        for (int i = 0; i < 3; i++) {
            int x = s.x + Cordada.EQUIS[i], z = s.z + Cordada.PARED[i], y = s.y + Cordada.FONDO + Cordada.SALTO * i;
            for (int a = -1; a <= 1; a++) for (int k = 1; k <= Cordada.SALTO; k++) o.bloque(x + a, y + k, z, k == Cordada.SALTO ? nieve() : a == 0 ? b(Blocks.PACKED_ICE) : firme());
            o.bloque(x + 3, y + 1, z - 1, jornada(Direction.NORTH, 3));
        }
        // gente en las paredes y cascotes en la bajada, sin cerrar el paso
        for (int k = 0; k < 14; k++) {
            int l = k % 2 * 2 - 1, z = -12 + k * 2, x = s.x + l * (lado - 1), y = s.y + suelo(z);
            if (!o.hay(x, y + 1, s.z + z).isAir()) continue;
            o.bloque(x, y + 1, s.z + z, k % 3 == 0 ? helado(l > 0 ? Direction.WEST : Direction.EAST, k % 4) : k % 3 == 1 ? carambano(Direction.NORTH, 2) : pluma(cualquiera(x, z), k % 4));
        }
        Map<Long, BlockState> sube = new LinkedHashMap<>();
        for (int i = 0; i < 3; i++) for (int k = 0; k < Cordada.SALTO - 1; k++) for (int y = 1; y <= k + 1; y++) {
            int x = s.x + (i == 1 ? -5 + k : 5 - k), z = s.z + Cordada.PARED[i] - 1;
            sube.put(BlockPos.asLong(x, s.y + Cordada.FONDO + Cordada.SALTO * i + y, z), y == k + 1 ? nieve() : firme());
        }
        o.decorado("peldanos", sube);
    }

    /** Por dónde va el camino, de lado a lado. */
    private static double curva(int z) { return Math.sin(z * 0.13) * 4.2; }

    /** El filo del ala: un camino estrecho sobre el vacío, con el hueso por encima y las plumas colgando. Cada poco, dos barbas hacen de abrigo. */
    private static void cornisa(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            boolean boca = Math.abs(z) > s.largo - 6 && Math.abs(x) < 5;
            if (Math.abs(x - curva(z)) > 4.6 + azar(x, z, 1060, 2) * 0.6 && !boca) for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(px, s.y - y, pz);
            else if (Math.abs(x - curva(z)) < 0.8) o.bloque(px, s.y, pz, hueso());
        }
        for (int z = -26; z <= 26; z += 13) {
            int c = (int) Math.round(curva(z));
            for (int l = -1; l <= 1; l += 2) for (int d = -2; d <= 2; d++) for (int y = 1; y <= 4 - Math.abs(d) / 2; y++) {
                int px = s.x + c + l * 2, pz = s.z + z + d;
                o.bloque(px, s.y + y, pz, y == 4 || azar(z + d, y, 1061, 3) == 0 ? nieve() : d == 0 ? firme() : transparente());
            }
        }
        // el hueso del ala, que pasa por encima y se va quebrando
        for (int z = -s.largo - 4; z <= s.largo + 6; z++) {
            double t = (z + s.largo) / (2.0 * s.largo), x = 8 + Math.sin(t * Math.PI) * 5, y = 15 + Math.sin(t * Math.PI * 1.4) * 5;
            int g = t > 0.46 && t < 0.52 ? 0 : 1;
            for (int a = -g - 1; a <= g + 1; a++) for (int c = -g - 1; c <= g + 1; c++) if (Math.abs(a) + Math.abs(c) <= g + 1) hueco(o, s.x + (int) Math.round(x) + a, s.y + (int) Math.round(y) + c, s.z + z, a + c == 0 ? firme() : hueso());
            if (Math.floorMod(z, 7) == 0) {
                // las plumas cuelgan por fuera, hacia el vacío
                int largo = 18 + azar(z, 1, 1062, 9), px = s.x + (int) Math.round(x) + 1;
                for (int k = 0; k <= largo; k++) for (int a = -4; a <= 3; a++) {
                    BlockState que = barba(k - Math.abs(a) * 0.9, largo - 1.6 * Math.abs(a), a, 3, largo);
                    if (que != null) hueco(o, px + (int) (k * 0.25), s.y + (int) Math.round(y) - 1 - k, s.z + z + a, que);
                }
            }
        }
    }

    /** Donde el ala se arranca del cuerpo: un ruedo entre plumas que se abren como los rayos de una rueda, y el muñón al fondo. */
    private static void percha(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            double r = Math.hypot(x, z), g = Math.atan2(z, x);
            if (!s.dentro(s.x + x, s.z + z)) continue;
            if (r > 4 && Math.abs(Math.sin(g * 8)) < 1.4 / r) o.bloque(s.x + x, s.y, s.z + z, hueso());
            else if (r > 16 && azar(x, z, 1070, 4) == 0) o.bloque(s.x + x, s.y, s.z + z, negro());
        }
        for (int k = 0; k < 16; k++) {
            double g = Math.PI * 2 * k / 16;
            int x = s.x + (int) Math.round(Math.cos(g) * (s.ancho + 1)), z = s.z + (int) Math.round(Math.sin(g) * (s.largo + 1));
            // por delante y por detrás hay paso
            if (Math.abs(x - s.x) < 7) continue;
            boolean enX = Math.abs(Math.cos(g)) > 0.7;
            plumon(o, x, s.y - 3, z, 17 + azar(k, 3, 1071, 8), enX, 0.2 * (enX ? Math.signum(Math.cos(g)) : Math.signum(Math.sin(g))));
        }
        // el muñón: dos huesos partidos que se cruzan sobre la salida
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 34; k++) {
            int x = s.x + l * (13 - k / 2), y = s.y + 1 + (int) Math.round(k * 0.62), z = s.z + s.largo - 3 - k / 9;
            for (int a = 0; a <= 1; a++) for (int c = 0; c <= 1; c++) if (o.libreDePaso(x + a, s.y, z + c, 0) || y > s.y + 6) hueco(o, x + a, y, z + c, k % 9 == 8 ? firme() : hueso());
        }
        sembrar(o, s, 18, 17);
    }
}
