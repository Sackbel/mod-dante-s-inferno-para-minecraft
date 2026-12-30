package com.nueveabismos.circulo;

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
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Lo que el noveno círculo tiene en Java: el lago, lo que hay debajo y lo que asoma. */
final class Noveno {
    private Noveno() {}

    static void apuntar() {
        Ganchos.accion("quiebra", Quiebra::new);
        Ganchos.accion("arrastre", Arrastre::new);
        Ganchos.accion("espaldas", Espaldas::new);
        Alas.apuntar();
        Vigilia.apuntar();
        Ganchos.adorno("banquisa", Noveno::banquisa);
        Ganchos.adorno("orilla_helada", Noveno::orilla);
        Ganchos.adorno("hielo_fino", Noveno::hieloFino);
        Ganchos.adorno("desertores", Noveno::desertores);
        Ganchos.adorno("claro", Noveno::claro);
        Ganchos.adorno("emparedados", Noveno::emparedados);
        Ganchos.adorno("carambanos", Noveno::carambanos);
        Ganchos.adorno("nave_hielo", Noveno::nave);
        Ganchos.adorno("canal", Noveno::canal);
        Ganchos.adorno("jornadas", Noveno::jornadas);
        Ganchos.adorno("puerta_sola", Noveno::puertaSola);
        Ganchos.adorno("costillares", Noveno::costillas);
    }

    static BlockState yacente(Direction d, int tipo) { return Registros.YACENTE.get().de(d, tipo); }
    static BlockState helado(Direction d, int tipo) { return Registros.HELADO.get().de(d, tipo); }
    static BlockState desertor(Direction d, int tipo) { return Registros.DESERTOR.get().de(d, tipo); }
    static BlockState carambano(Direction d, int tipo) { return Registros.CARAMBANO.get().de(d, tipo); }
    static BlockState jornada(Direction d, int tipo) { return Registros.JORNADA.get().de(d, tipo); }
    static BlockState negro() { return b(Registros.HIELO_NEGRO.get()); }
    static BlockState firme() { return b(Registros.HIELO_FIRME.get()); }
    static BlockState transparente() { return b(Registros.HIELO_CLARO.get()); }
    static BlockState nieve() { return b(Registros.ESCARCHA.get()); }

    // --- Al raso --------------------------------------------------------------------------------------------

    private static boolean nevada(Sala s) { return s.tema.id().startsWith("nevada"); }

    private static int altura(Sala s, int x, int z, double d) {
        // crestas de placas montadas unas en otras: la de la orilla corta el paso, y otras, lejos, rompen el llano
        double cresta = Math.max(0, 2.4 - Math.abs(d - 15 - 4 * Math.sin(x * 0.09 + z * 0.05)));
        // junto al camino, nunca menos de dos: no se sube
        return Alas.monte(s, z) + 2 + Math.max(d < 3 ? 0 : -1, (int) Math.round((d < 3 ? azar(x / 2, z / 2, 910, 3) * 0.7 : 0) + cresta * (0.6 + azar(x / 3, z / 3, 911, 3) * 0.4) + (nevada(s) ? Math.min(5, d * 0.14) + Math.sin(x * 0.15) * 0.8 : 0)));
    }

    /** Alrededor de una sala al raso: el lago, que no se acaba, con placas levantadas, agujas lejanas y gente que asoma. Todo bajo y macizo, para que no pese. */
    private static void banquisa(Obra o, Sala s) {
        int r = 34;
        boolean nevada = nevada(s);
        for (int x = s.x - s.ancho - r; x <= s.x + s.ancho + r; x++) for (int z = s.z - s.largo - r; z <= s.z + s.largo + r; z++) {
            double d = Septimo.lejania(o, x, z);
            if (d < 1 || d > r || techado(o, x, z) || Alas.ajeno(s, z)) continue;
            int alto = altura(s, x, z, d);
            for (int y = alto - (d < 3 ? 7 : Alas.enCuesta(s) ? 4 : 2); y <= alto; y++) hueco(o, x, y, z, y == alto && (nevada ? azar(x, z, 912, 9) != 0 : azar(x / 3, z / 4, 913, 5) == 0 || d < 3 && azar(x, z, 914, 3) == 0) ? nieve() : d < 3 && azar(x, z, 915, 3) == 0 ? firme() : negro());
        }
        int cada = 7;
        for (int x = Math.ceilDiv(s.x - s.ancho - r + 4, cada) * cada; x <= s.x + s.ancho + r - 4; x += cada) for (int z = Math.ceilDiv(s.z - s.largo - r + 4, cada) * cada; z <= s.z + s.largo + r - 4; z += cada) {
            int px = x + azar(x, z, 916, 5) - 2, pz = z + azar(z, x, 917, 5) - 2, que = azar(px, pz, 918, 20);
            double d = Septimo.lejania(o, px, pz);
            if (d < 3 || d > r - 3 || techado(o, px, pz) || Alas.ajeno(s, pz)) continue;
            int y = altura(s, px, pz, d);
            if (o.hay(px, y, pz).isAir() || !o.hay(px, y + 1, pz).isAir()) continue;
            if (nevada) {
                if (que < 5) o.bloque(px, y + 1, pz, jornada(cualquiera(px, pz), 2));
                else if (que < 8) o.bloque(px, y + 1, pz, helado(cualquiera(px, pz), que - 5));
                else if (que < 11) aguja(o, px, y, pz, 3 + azar(px, pz, 919, 4));
            } else if (que < 8) o.bloque(px, y + 1, pz, helado(cualquiera(px, pz), new int[] {0, 0, 0, 1, 2, 2, 3, 0}[que]));
            else if (que < 11) o.bloque(px, y + 1, pz, carambano(cualquiera(px, pz), 2 + que % 2));
            else if (que < 14 && d > 10) aguja(o, px, y, pz, 5 + azar(px, pz, 920, 9));
        }
    }

    /** Bajo un sitio cerrado o junto a él: ahí no llega el lago. */
    private static boolean techado(Obra o, int x, int z) {
        for (Sala t : o.salas.values()) if (t.muro > 0 && t.borde(x, z) < 5) return true;
        return false;
    }

    /** Una losa de hielo clavada de punta: ancha abajo, y arriba se queda en un filo hacia un lado. */
    static void aguja(Obra o, int x, int y, int z, int alto) {
        boolean enX = azar(x, z, 921, 2) == 0;
        int hacia = azar(z, x, 922, 2) * 2 - 1, ancho = 1 + alto / 4;
        for (int a = -ancho; a <= ancho; a++) {
            // un canto cae a plomo y el otro en cuesta
            int sube = (int) Math.round(alto * (1 - (hacia * a + ancho) / (2.0 * ancho + 1)));
            for (int k = 0; k <= sube; k++) for (int g = 0; g <= (k < alto / 3 ? 1 : 0); g++) hueco(o, x + (enX ? a : g), y + k, z + (enX ? g : a), k == sube ? nieve() : firme());
        }
    }

    // --- 1. El silencio ---------------------------------------------------------------------------------------

    /** Por donde se llega: guijarros helados, una escalera que ya no baja de ningún sitio y las últimas huellas. */
    private static void orilla(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (s.borde(s.x + x, s.z + z) > 0) continue;
            if (z + Math.sin(x * 0.4) * 2 < -4) o.bloque(s.x + x, s.y, s.z + z, b(azar(x, z, 930, 3) == 0 ? Blocks.COBBLED_DEEPSLATE : azar(x, z, 931, 3) == 0 ? Blocks.GRAVEL : Blocks.DEEPSLATE));
        }
        // la escalera, rota por los dos lados: no se sube
        for (int k = 2; k < 9; k++) for (int x = 9; x <= 12; x++) {
            int px = s.x + x, pz = s.z - 7 - k;
            if (k == 8 && x % 2 == 0) continue;
            caja(o, px, s.y + 1, pz, px, s.y + 1 + k, pz, b(Blocks.DEEPSLATE_BRICKS), b(Blocks.CRACKED_DEEPSLATE_BRICKS));
        }
        for (int[] p : new int[][] {{-10, -6, 0}, {-12, 3, 2}, {11, 4, 0}, {8, 11, 1}, {-7, 12, 3}}) if (o.libre(s, s.x + p[0], s.z + p[1], 0)) o.bloque(s.x + p[0], s.y + 1, s.z + p[1], helado(Direction.SOUTH, p[2]));
        for (int l = -1; l <= 1; l += 2) if (o.libre(s, s.x + l * 6, s.z + 8, 0)) o.bloque(s.x + l * 6, s.y + 1, s.z + 8, carambano(Direction.NORTH, 2));
    }

    /** Dónde se pisa firme en medio del lago: x, z y radio. Y dónde no hay ni hielo: x, z, ancho y largo. */
    private static final int[][] ISLAS = {{9, -11, 5}, {-9, 13, 5}}, CLAROS = {{-9, -19, 5, 5}, {-13, -4, 6, 5}, {10, 3, 8, 4}, {-17, 8, 4, 5}, {8, 21, 6, 4}, {15, -22, 4, 5}};

    /** El lago entero: hielo que no aguanta a los dos, agua debajo y sin fondo; dos rodales firmes y las dos orillas. */
    private static void hieloFino(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz) || Math.abs(z) > s.largo - 9 - Math.sin(x * 0.5) * 0.8) continue;
            boolean isla = false, agua = false;
            for (int[] i : ISLAS) isla |= Math.hypot(x - i[0], z - i[1]) < i[2] + 0.4;
            for (int[] i : CLAROS) agua |= Math.pow((x - i[0]) / (double) i[2], 2) + Math.pow((z - i[1]) / (double) i[3], 2) < 1 + 0.16 * Math.sin(x * 1.3 + z);
            if (isla) {
                o.bloque(px, s.y, pz, nieve());
                continue;
            }
            for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(px, s.y - y, pz);
            o.bloque(px, s.y - 1, pz, b(Registros.AGUANEGRA.get()));
            if (!agua) o.bloque(px, s.y, pz, b(Registros.HIELO_FINO.get()));
        }
        for (int[] i : ISLAS) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + i[0] + l * (i[2] - 1), z = s.z + i[1];
            o.bloque(x, s.y + 1, z, l * i[0] > 0 ? jornada(l > 0 ? Direction.WEST : Direction.EAST, 3) : helado(cualquiera(x, z), 2));
        }
    }

    /** Un ejército que echó a correr y no llegó: todos hacia fuera, menos los que miran atrás. */
    private static void desertores(Obra o, Sala s) {
        for (int k = 0; k < 46; k++) {
            double g = k * 2.399, r = s.ancho * (0.66 + 0.3 * azar(k, 1, 940, 100) / 100.0);
            int x = s.x + (int) Math.round(Math.cos(g) * r), z = s.z + (int) Math.round(Math.sin(g) * r);
            if (!o.libre(s, x, z, 0) || !o.hay(x + 1, s.y + 1, z).isAir() || !o.hay(x - 1, s.y + 1, z).isAir() || !o.hay(x, s.y + 1, z + 1).isAir() || !o.hay(x, s.y + 1, z - 1).isAir()) continue;
            Direction fuera = Direction.getNearest(Math.cos(g), 0, Math.sin(g));
            int que = azar(k, 2, 941, 10);
            o.bloque(x, s.y + 1, z, desertor(fuera, que < 5 ? 0 : que < 7 ? 1 : que < 8 ? 2 : 3));
        }
        // lo que tiraron: en el centro, medio enterrado
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) if (Math.hypot(x, z) < 6.5 + azar(x, z, 942, 3) * 0.5 && s.dentro(s.x + x, s.z + z)) o.bloque(s.x + x, s.y, s.z + z, azar(x, z, 943, 4) == 0 ? nieve() : firme());
    }

    // --- 2. El hielo claro --------------------------------------------------------------------------------------

    /** Aros de escarcha que se van yendo: debajo, el hielo es claro. */
    static final int AROS = 4;

    /** El suelo se limpia por aros: debajo hay luz, y una multitud boca arriba. */
    private static void claro(Obra o, Sala s) {
        @SuppressWarnings("unchecked") Map<Long, BlockState>[] aros = new Map[AROS];
        for (int i = 0; i < AROS; i++) aros[i] = new LinkedHashMap<>();
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z;
            double r = Math.hypot(x, z);
            if (r > s.ancho - 1.5) continue;
            o.bloque(px, s.y, pz, nieve());
            o.bloque(px, s.y - 1, pz, b(Blocks.AIR));
            o.bloque(px, s.y - 2, pz, azar(x, z, 950, 21) == 0 ? b(Blocks.SEA_LANTERN) : negro());
            aros[Math.min(AROS - 1, (int) (r / (s.ancho - 1.5) * AROS))].put(BlockPos.asLong(px, s.y, pz), transparente());
        }
        // cada uno ocupa algo más de dos bloques: en filas, con la cabeza hacia el centro
        for (int a = 3; a < s.ancho - 3; a += 3) {
            int n = Math.max(4, (int) (a * 2.4));
            for (int k = 0; k < n; k++) {
                double g = Math.PI * 2 * k / n + a;
                int x = s.x + (int) Math.round(Math.cos(g) * a), z = s.z + (int) Math.round(Math.sin(g) * a);
                int que = azar(x, z, 952, 10);
                if (que == 9 || !o.hay(x, s.y - 1, z).isAir()) continue;
                o.bloque(x, s.y - 1, z, yacente(Direction.getNearest(-Math.cos(g), 0, -Math.sin(g)), que < 4 ? 0 : que < 6 ? 1 : que < 8 ? 2 : 3));
            }
        }
        for (int i = 0; i < AROS; i++) o.decorado("escarcha_" + i, aros[i]);
    }

    /** Paredes por las que se ve: vanos de hielo claro con alguien de pie dentro y una luz detrás. */
    private static void emparedados(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int v = Math.floorMod(s.vuelta(p.getX(), p.getZ()), 6), x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            if (v > 2 || !o.libreDePaso(p.getX(), s.y, p.getZ(), 2)) return;
            int alto = Math.min(5, s.muro - 3);
            for (int y = 1; y <= alto; y++) if (o.hay(x, s.y + y, z).canOcclude()) {
                o.bloque(x, s.y + y, z, transparente());
                int fx = x + d.getStepX(), fz = z + d.getStepZ();
                o.bloque(fx, s.y + y, fz, y == 1 && v == 1 ? helado(d.getOpposite(), 3) : y == 3 && v == 1 ? yacente(d.getOpposite(), 0) : b(Blocks.AIR));
                o.bloque(fx + d.getStepX(), s.y + y, fz + d.getStepZ(), y == alto && v == 1 ? b(Blocks.SEA_LANTERN) : negro());
                if (v != 1) for (int l = -1; l <= 1; l += 2) hueco(o, fx + d.getStepZ() * l, s.y + y, fz + d.getStepX() * l, negro());
            }
        });
    }

    /** Techo de puntas, más largas hacia las paredes. */
    private static void carambanos(Obra o, Sala s) {
        for (int i = 0; i < s.ancho * s.largo / 5; i++) {
            int x = s.x - s.ancho + azar(i, s.z, 960, s.ancho * 2), z = s.z - s.largo + azar(s.z, i, 961, s.largo * 2), alto = s.y + s.muro - 1;
            if (s.borde(x, z) > -1 || !o.hay(x, alto, z).isAir()) continue;
            int cuelga = Math.max(0, Math.min(s.muro - 8, azar(x, z, 962, 3) + (s.borde(x, z) > -5 ? 2 : 0)));
            for (int k = 0; k < cuelga; k++) hueco(o, x, alto - k, z, k == 0 && i % 5 == 0 ? b(Blocks.SEA_LANTERN) : firme());
            hueco(o, x, alto - cuelga, z, carambano(cualquiera(x, z), azar(x, z, 963, 2)));
        }
    }

    /** Una nave partida en dos por un muro que se ve a través: cada hermano por su lado, sin perderse de vista. */
    private static void nave(Obra o, Sala s) {
        for (int z = -s.largo + 10; z <= s.largo - 10; z++) for (int y = 1; y < s.muro; y++) {
            boolean nervio = Math.floorMod(z, 7) == 0;
            o.bloque(s.x, s.y + y, s.z + z, y > 6 + (nervio ? 0 : 2 - Math.abs(Math.floorMod(z, 7) - 3) / 2) || nervio ? firme() : transparente());
        }
        // columnas que se abren arriba, con alguien dentro de cada una
        for (int l = -1; l <= 1; l += 2) for (int z = -s.largo + 6; z <= s.largo - 6; z += 8) {
            int px = s.x + l * 10, pz = s.z + z;
            if (!o.libreDePaso(px, s.y, pz, 1)) continue;
            for (int y = 1; y < s.muro; y++) {
                int g = y > s.muro - 4 ? 2 + (y - s.muro + 3) : 1;
                for (int a = -g; a <= g; a++) for (int c = -g; c <= g; c++) {
                    if (Math.abs(a) + Math.abs(c) > g + 1) continue;
                    boolean dentro = a == 0 && c == 0;
                    if (y > 4) hueco(o, px + a, s.y + y, pz + c, dentro && y == 5 ? b(Blocks.SEA_LANTERN) : firme());
                    else if (dentro) o.bloque(px, s.y + y, pz, y == 1 ? helado(Direction.getNearest(-l, 0, 0), 3) : y == 3 ? yacente(Direction.NORTH, 2) : b(Blocks.AIR));
                    else o.bloque(px + a, s.y + y, pz + c, Math.abs(a) + Math.abs(c) == 2 ? firme() : transparente());
                }
            }
        }
        // el suelo, a franjas, con el reflejo de las columnas
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) if (s.dentro(s.x + x, s.z + z) && Math.floorMod(z, 8) == 0 && o.hay(s.x + x, s.y, s.z + z).canOcclude()) o.bloque(s.x + x, s.y, s.z + z, firme());
    }

    /** La sala de los bloques: casillas pulidas, tocones, el canal con sus dientes y los tres bloques en su sitio. */
    private static void canal(Obra o, Sala s) {
        int m = Arrastre.CASILLA, borde = Arrastre.LADO * m + 1;
        Map<Long, BlockState> puente = new LinkedHashMap<>(), nada = new LinkedHashMap<>();
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z, i = Math.floorDiv(x + 1, m), j = Math.floorDiv(z + 1, m);
            if (!s.dentro(px, pz)) continue;
            if (j > Arrastre.ORILLA && j <= Arrastre.ORILLA + Arrastre.AGUA) {
                for (int y = 0; y <= s.hondo + 3; y++) o.lienzo.quitar(px, s.y - y, pz);
                o.bloque(px, s.y - 1, pz, b(Registros.AGUANEGRA.get()));
                if (i == 0) puente.put(BlockPos.asLong(px, s.y, pz), firme());
            } else if (Math.abs(x) <= borde && j >= Arrastre.FONDO && j <= Arrastre.ORILLA) o.bloque(px, s.y, pz, Math.floorMod(i + j, 2) == 0 ? firme() : negro());
        }
        // los dientes: dejan pasar solo por el medio
        int dz = s.z + (Arrastre.ORILLA + 1) * m - 1;
        for (int x = -s.ancho; x <= s.ancho; x++) if (Math.abs(x) > 1 && s.dentro(s.x + x, dz)) {
            o.bloque(s.x + x, s.y, dz, firme());
            for (int y = 1; y <= 1 + azar(x, 3, 970, 2); y++) o.bloque(s.x + x, s.y + y, dz, y == 1 ? firme() : carambano(cualquiera(x, y), 2));
        }
        for (int[] t : Arrastre.TOCONES) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= 2 + azar(t[0] + x, t[1] + z, 971, 2); y++) o.bloque(s.x + t[0] * m + x, s.y + y, s.z + t[1] * m + z, y == 1 ? negro() : firme());
        for (int[] t : Arrastre.SALEN) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= m; y++) {
            int px = s.x + t[0] * m + x, pz = s.z + t[1] * m + z;
            boolean dentro = x == 0 && z == 0;
            o.bloque(px, s.y + y, pz, !dentro ? transparente() : y == 1 ? helado(Direction.NORTH, 3) : y == 3 ? transparente() : b(Blocks.AIR));
            nada.put(BlockPos.asLong(px, s.y + y, pz), b(Blocks.AIR));
        }
        o.decorado("puente_hielo", puente);
        o.decorado("tempanos", nada);
    }

    // --- 3. Tres días -------------------------------------------------------------------------------------------

    /** El camino, hundido en la nieve: dos roderas que se tuercen, hitos con su raya, cruces y farolillos. */
    private static void jornadas(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -s.ancho; x <= s.ancho; x++) {
            int px = s.x + x, pz = s.z + z;
            if (!s.dentro(px, pz)) continue;
            double v = x - rodera(z);
            if (Math.abs(Math.abs(v) - 1.5) < 0.6 || Math.abs(v) < 2.6 && azar(x, z, 980, 6) == 0) o.bloque(px, s.y, pz, azar(x, z, 981, 3) == 0 ? b(Blocks.GRAVEL) : negro());
        }
        for (int z = -s.largo + 5; z <= s.largo - 5; z += 6) for (int l = -1; l <= 1; l += 2) {
            int x = s.x + (int) Math.round(rodera(z)) + l * (5 + azar(z, l, 982, 3)), pz = s.z + z;
            if (!o.libre(s, x, pz, 0)) continue;
            int que = azar(x, pz, 983, 7);
            o.bloque(x, s.y + 1, pz, que < 2 ? jornada(l > 0 ? Direction.WEST : Direction.EAST, 3) : que < 4 ? jornada(cualquiera(x, pz), 2) : que == 4 ? jornada(Direction.NORTH, 1) : que == 5 ? desertor(Direction.SOUTH, 2) : helado(cualquiera(x, pz), 2));
        }
    }

    private static double rodera(int z) { return Math.sin(z * 0.11) * 5; }

    /** Una puerta con su marco y su farol, sin casa: al otro lado no hay nada. Delante, quien no llegó a llamar. */
    private static void puertaSola(Obra o, Sala s) {
        int z = s.z + 7;
        for (int x = -2; x <= 2; x++) for (int y = 1; y <= 4; y++) {
            boolean marco = Math.abs(x) == 2 || y == 4;
            if (marco) o.bloque(s.x + x, s.y + y, z, b(y == 4 ? Blocks.DARK_OAK_PLANKS : Blocks.STRIPPED_DARK_OAK_LOG));
            else if (x != 0 || y > 0) o.bloque(s.x + x, s.y + y, z, b(Math.abs(x) == 1 ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS));
        }
        for (int x = -3; x <= 3; x++) hueco(o, s.x + x, s.y + 5, z, x % 3 == 0 ? nieve() : b(Blocks.DARK_OAK_SLAB));
        o.bloque(s.x + 3, s.y + 1, z - 1, jornada(Direction.NORTH, 3));
        // luz por debajo de la puerta
        for (int x = -1; x <= 1; x++) o.bloque(s.x + x, s.y, z, b(Blocks.SHROOMLIGHT));
        // quien está ahí hundido es un personaje («java martin»): esto solo impide pisarlo, y se quita si lo sacan
        o.bloque(s.x, s.y + 1, s.z + 2, b(Blocks.BARRIER));
        o.decorado("hoyo", new LinkedHashMap<>(Map.of(BlockPos.asLong(s.x, s.y + 1, s.z + 2), b(Blocks.AIR), BlockPos.asLong(s.x, s.y, s.z + 2), negro())));
        o.bloque(s.x - 3, s.y + 1, s.z + 3, jornada(Direction.NORTH, 0));
        for (int k = 0; k < 9; k++) {
            double g = 0.5 + k * 0.62;
            int x = s.x + (int) Math.round(Math.cos(g) * 10.5), pz = s.z + (int) Math.round(Math.sin(g) * 10.5);
            if (o.libre(s, x, pz, 0)) o.bloque(x, s.y + 1, pz, jornada(Direction.getNearest(-Math.cos(g), 0, -Math.sin(g)), 2));
        }
    }

    /** Arcos de hielo que salen de un lado y se cierran por encima, como los huesos de algo que estuviera tendido ahí. */
    private static void costillas(Obra o, Sala s) {
        // la grieta que cruza el suelo de punta a punta: se pisa, y la luz sale de abajo
        for (int z = -s.largo + 2; z <= s.largo - 2; z++) {
            int x = s.x + (int) Math.round(Math.sin(z * 0.35) * 2.4 + Math.sin(z * 0.9) * 1.3), g = Math.abs(z) < 9 ? 1 : 0;
            for (int a = -g; a <= g + 1; a++) {
                o.bloque(x + a, s.y, s.z + z, a == -g && g > 0 ? negro() : transparente());
                o.bloque(x + a, s.y - 1, s.z + z, b(Blocks.SEA_LANTERN));
            }
        }
        for (int k = 0; k < 5; k++) for (int l = -1; l <= 1; l += 2) {
            int z = s.z - s.largo + 7 + k * 6;
            double ancho = s.ancho + 3 - Math.abs(k - 2) * 1.6;
            for (int i = 0; i <= 60; i++) {
                double a = i / 60.0 * Math.PI * 0.46, x = Math.cos(a) * ancho, y = Math.sin(a) * 17;
                int g = i < 22 ? 1 : 0;
                for (int p = -g; p <= g; p++) for (int q = -g; q <= 0; q++) {
                    int px = s.x + (int) Math.round(l * x) + p, py = s.y + 1 + (int) Math.round(y) + q, pz = z + (int) Math.round(i * 0.05);
                    if (!s.dentro(px, pz) || y > 5 || o.libre(s, px, pz, 0)) hueco(o, px, py, pz, i % 9 == 4 ? nieve() : firme());
                }
                if (i % 11 == 8 && i > 22) hueco(o, s.x + (int) Math.round(l * x), s.y + (int) Math.round(y), z + (int) Math.round(i * 0.05), carambano(Direction.NORTH, 0));
            }
        }
    }
}
