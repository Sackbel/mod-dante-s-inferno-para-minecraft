package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.arrimados;
import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;
import static com.nueveabismos.circulo.Segundo.vela;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.Tema.Rol;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** ALTO: destripa la historia. Decorados de la segunda mitad del tercer círculo, la de dentro. */
final class Entranas {
    private Entranas() {}

    static void apuntar() {
        Ganchos.accion("puntal", Puntal::new);
        Ganchos.accion("marea", Marea::new);
        Ganchos.accion("saliva", Saliva::new);
        Ganchos.adorno("fauces", Entranas::fauces);
        Ganchos.adorno("boveda", (o, s) -> boveda(o, s, 5, 1, Blocks.PINK_TERRACOTTA));
        Ganchos.adorno("anillos", (o, s) -> boveda(o, s, 6, 1, Blocks.BONE_BLOCK));
        Ganchos.adorno("colmillos", Entranas::colmillos);
        Ganchos.adorno("tendones", Entranas::tendones);
        Ganchos.adorno("babas", Entranas::babas);
        Ganchos.adorno("muelas", Entranas::muelas);
        Ganchos.adorno("campanilla", Entranas::campanilla);
        Ganchos.adorno("nervio_uno", (o, s) -> nervio(o, s, 8, 8));
        Ganchos.adorno("nervio_dos", (o, s) -> nervio(o, s, -8, 6));
        Ganchos.adorno("orilla", Entranas::orilla);
        Ganchos.adorno("pueblo", Entranas::pueblo);
        Ganchos.adorno("ermita", Entranas::ermita);
        Ganchos.adorno("tripas", Entranas::tripas);
        Ganchos.adorno("compuertas", Entranas::compuertas);
        Ganchos.adorno("nido", Entranas::nido);
        Ganchos.adorno("corazon", Entranas::corazon);
        Ganchos.adorno("cuellos", Entranas::cuellos);
    }

    private static BlockState mucosa() { return b(Registros.MUCOSA.get()); }
    private static BlockState carne() { return b(Registros.CARNE.get()); }
    private static BlockState tripa() { return b(Registros.TRIPA.get()); }
    private static BlockState acido() { return b(Registros.ACIDO.get()); }
    private static BlockState piel(int x, int y, int z) { return Tema.azar(x, y, z, 170, 4) == 0 ? carne() : mucosa(); }
    private static BlockState digerido(Direction d, int tipo) { return Registros.DIGERIDO.get().de(d, tipo); }

    // --- Por fuera ----------------------------------------------------------------------------------

    /** Lo que hay tras los dientes: el surco de la lengua por el que se anda y un paladar que se va cerrando sobre la entrada. */
    private static void fauces(Obra o, Sala s) {
        Union u = o.uniones.stream().filter(v -> v.b == s).findFirst().orElseThrow();
        int z0 = u.a.z + u.a.largo + 36, z1 = s.z - s.largo - 1, alto0 = u.a.y + 53, alto1 = s.y + s.muro + 2;
        for (int z = z0 - 14; z <= z1 + 4; z++) {
            double t = Mth.clamp((z - z0) / (double) (z1 - z0), 0, 1), w = Mth.lerp(t, 54, s.ancho + 3), cima = Mth.lerp(t, alto0, alto1);
            for (int dx = (int) -w - 3; dx <= w + 3; dx++) {
                int x = s.x + dx;
                double[] c = u.cerca(x, z);
                double d = c[0] - u.mitad(), suelo = Math.floor(u.suelo(c[1]));
                if (d >= 1.7) {
                    // surco: los lados suben de golpe, para que no se pueda salir del camino, y luego se comban
                    int alto = (int) (suelo + 2 + Math.min(d * 0.45, 7) + Math.sin(x * 0.4) * 0.8 + Math.sin(z * 0.5 + x * 0.1) * 0.8);
                    for (int y = alto - 4; y <= alto; y++) if (o.hay(x, y, z).isAir()) Tercero.lejos(o, x, y, z, b(Tema.azar(x, y, z, 171, 7) == 0 ? Registros.CARNE.get() : Registros.LENGUA.get()));
                }
                if (z < z0 || s.borde(x, z) <= 1.6) continue;
                double a = techo(dx, w, suelo, cima), e = techo(Math.abs(dx) + 1, w, suelo, cima);
                // pliegues de lado a lado
                int pliegue = Math.floorMod(z, 5) == 0 ? 2 : 0;
                for (int y = (int) Math.min(a, e) - pliegue; y <= a + 3; y++) if (o.hay(x, y, z).isAir()) Tercero.lejos(o, x, y, z, pliegue > 0 && y < a ? b(Blocks.PINK_TERRACOTTA) : piel(x, y, z));
            }
        }
    }

    private static double techo(double dx, double w, double suelo, double cima) { return suelo - 2 + (cima - suelo + 2) * Math.sqrt(Math.max(0, 1 - dx * dx / (w * w))); }

    // --- Lo común a todas las salas de dentro ----------------------------------------------------------

    /** Hasta dónde queda hueco sobre el suelo a esa distancia del muro: así ninguna sala parece una caja. */
    private static int hueca(Sala s, double dentro) {
        double r = Math.min(s.ancho, s.largo) * 0.75, k = 1 - Math.min(1, dentro / r);
        return 7 + (int) Math.round((s.muro - 8) * Math.sqrt(1 - k * k));
    }

    /** Por ahí se cae desde la sala de arriba. */
    private static boolean pozo(Obra o, Sala s, int x, int z) {
        for (Union u : o.uniones) if (u.tipo == Union.Tipo.CAIDA && u.b == s && Math.hypot(x - u.caeX, z - u.caeZ) <= u.mitad() + 0.5) return true;
        return false;
    }

    private static void boveda(Obra o, Sala s, int cada, int saliente, Block nervadura) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            double f = -s.borde(x, z);
            if (f < 0 || pozo(o, s, x, z)) continue;
            int h = hueca(s, f);
            boolean anillo = Math.floorMod(z + (int) (Math.sin(x * 0.3) * 1.5), cada) == 0;
            for (int y = h; y <= s.muro; y++) hueco(o, x, s.y + y, z, s.tema.en(Rol.TECHO, x, s.y + y, z));
            if (anillo && h > 7) for (int k = 1; k <= saliente; k++) hueco(o, x, s.y + h - k, z, b(nervadura));
            // el suelo se levanta en pliegues hacia la pared: de uno en uno, que se suba andando
            if (f < Math.min(s.ancho, s.largo) * 0.2 + Math.sin(x * 0.4 + z * 0.3) && o.libreDePaso(x, s.y, z, 3) && Lienzo.alto(o.hay(x, s.y, z)) == 1)
                for (int y = 1; y <= (f < 2 + Math.sin(x * 0.7 - z * 0.5) ? 2 : 1); y++) hueco(o, x, s.y + y, z, s.tema.en(Rol.SUELO, x, s.y + y, z));
            if (!anillo && h > 8 && azar(x, z, 172, 70) == 0) o.bloque(x, s.y + h, z, b(Blocks.SHROOMLIGHT));
        }
        // el nervio baja por la pared, con luces entre uno y otro para que se lea por dónde se va
        arrimados(o, s, (p, d) -> {
            int x = p.getX(), z = p.getZ();
            boolean anillo = Math.floorMod(z, cada) == 0;
            if (!o.libreDePaso(x, s.y, z, 1)) return;
            if (anillo) for (int y = 1; y < 7; y++) hueco(o, x, s.y + y, z, b(nervadura));
            else if (Math.floorMod(z, cada * 2) == cada / 2) o.bloque(x + d.getStepX(), s.y + 3, z + d.getStepZ(), b(Blocks.SHROOMLIGHT));
        });
    }

    /** Columnas de carne tensa del suelo al techo, anchas por los dos cabos: parten la vista de la sala y dan dónde resguardarse. */
    private static void tendones(Obra o, Sala s) {
        int n = Math.max(4, (s.ancho + s.largo) / 6), puestos = 0;
        for (int i = 0; i < n * 5 && puestos < n; i++) {
            double g = i * 2.4 + s.z, r = 0.45 + azar(i, s.z, 196, 30) / 100.0;
            int cx = s.x + (int) (Math.cos(g) * s.ancho * r), cz = s.z + (int) (Math.sin(g) * s.largo * r);
            // entre las dos bocas no se cruza nada: desde el medio se tienen que ver las dos
            if (!o.libre(s, cx, cz, 2) || s.id.equals("compuertas") && Math.abs(cz - s.z) < 7) continue;
            puestos++;
            int alto = hueca(s, -s.borde(cx, cz));
            for (int y = 1; y <= alto + 1; y++) {
                double cabo = Math.max(0, 1 - Math.min(y - 1, alto - y) / 3.0), gordo = 0.8 + cabo * 1.5;
                int x = cx + (int) Math.round(Math.sin(y * 0.3 + i) * 0.7);
                for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) if (Math.hypot(a, c) <= gordo)
                    hueco(o, x + a, s.y + y, cz + c, y == 4 && a == 0 && c == -1 ? b(Blocks.SHROOMLIGHT) : cabo > 0 ? s.tema.en(Rol.MURO, x + a, s.y + y, cz + c) : Tema.azar(x + a, y, cz + c, 197, 3) == 0 ? b(Blocks.WHITE_TERRACOTTA) : tripa());
            }
        }
    }

    /** Lo que parecen estalagmitas. */
    private static void colmillos(Obra o, Sala s) {
        int puestos = 0;
        for (int i = 0; i < 120 && puestos < 16; i++) {
            int x = s.x - s.ancho + 3 + azar(i, s.x, 198, s.ancho * 2 - 5), z = s.z - s.largo + 3 + azar(i, s.z, 199, s.largo * 2 - 5), r = 1 + i % 2;
            if (!o.libre(s, x, z, r)) continue;
            puestos++;
            int alto = 3 + r * 2 + azar(x, z, 200, 3), techo = s.y + hueca(s, -s.borde(x, z));
            for (int k = 0; k < alto; k++) for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) if (Math.hypot(a, c) <= r * (1 - k / (double) alto) + 0.2) {
                BlockState t = b(k > alto / 2 ? Registros.MUELA.get() : k == 0 ? Registros.MUCOSA.get() : Blocks.DRIPSTONE_BLOCK);
                hueco(o, x + a, s.y + 1 + k, z + c, t);
                hueco(o, x + a, techo - k, z + c, t);
            }
        }
        // el resplandor del fondo, por donde se sigue
        for (int l = -1; l <= 1; l += 2) for (int y = 1; y <= 3; y++) hueco(o, s.x + l * 6, s.y + y, s.z + s.largo - 5, b(y == 3 ? Blocks.OCHRE_FROGLIGHT : Blocks.DRIPSTONE_BLOCK));
    }

    /** Hilos de baba que cuelgan del techo sin llegar a la cabeza, y algún charco debajo. */
    private static void babas(Obra o, Sala s) {
        int n = s.ancho * s.largo / 22;
        for (int i = 0; i < n; i++) {
            int x = s.x - s.ancho + 2 + azar(i, s.z, 173, s.ancho * 2 - 3), z = s.z - s.largo + 2 + azar(i, s.x + s.z, 174, s.largo * 2 - 3), y = s.y + 4;
            if (s.borde(x, z) > -2 || pozo(o, s, x, z)) continue;
            while (y < s.y + s.muro && o.hay(x, y, z).isAir()) y++;
            for (int k = 1; k <= 2 + azar(x, z, 175, 7) && y - k > s.y + 4; k++) hueco(o, x, y - k, z, b(Registros.SALIVA.get()));
        }
    }

    private static void bulto(Obra o, int x, int y, int z, double rx, double ry, double rz, BlockState... s) {
        for (int a = -(int) rx; a <= rx; a++) for (int k = -(int) ry; k <= ry; k++) for (int c = -(int) rz; c <= rz; c++)
            if (a * a / (rx * rx) + k * k / (ry * ry) + c * c / (rz * rz) <= 1) hueco(o, x + a, y + k, z + c, s[Tema.azar(x + a, y + k, z + c, 176, s.length)]);
    }

    /** Un cordón macizo que va de punto en punto; solo ocupa lo que esté vacío y no baja de esa altura. */
    private static void cordon(Obra o, double[] p, double[] q, double comba, double r, int minimo, BlockState... s) {
        double l = Math.sqrt(Math.pow(p[0] - q[0], 2) + Math.pow(p[1] - q[1], 2) + Math.pow(p[2] - q[2], 2));
        for (double k = 0; k <= l; k += 0.7) {
            double t = k / l, x = Mth.lerp(t, p[0], q[0]), y = Mth.lerp(t, p[1], q[1]) + Math.sin(Math.PI * t) * comba, z = Mth.lerp(t, p[2], q[2]);
            int m = Mth.ceil(r);
            for (int a = -m; a <= m; a++) for (int e = -m; e <= m; e++) for (int c = -m; c <= m; c++) if (a * a + e * e + c * c <= r * r + 0.3 && y + e > minimo)
                hueco(o, Mth.floor(x) + a, Mth.floor(y) + e, Mth.floor(z) + c, s[Math.floorMod((int) (k / 2), s.length)]);
        }
    }

    // --- La cueva ------------------------------------------------------------------------------------

    /** Dos filas de muelas, abajo y arriba, con el paso por medio. */
    private static void muelas(Obra o, Sala s) {
        boveda(o, s, 5, 1, Blocks.PINK_TERRACOTTA);
        for (int z = -s.largo + 3; z <= s.largo - 5; z += 7) for (int l = -1; l <= 1; l += 2) {
            int x0 = s.x + l * (s.ancho - 5) - 2, z0 = s.z + z, falta = azar(z, l, 177, 5);
            for (int a = 0; a < 5; a++) for (int c = 0; c < 5; c++) {
                int x = x0 + a, pz = z0 + c;
                if (s.borde(x, pz) > 0 || !o.libreDePaso(x, s.y, pz, 1)) continue;
                boolean canto = (a == 0 || a == 4) && (c == 0 || c == 4), centro = a == 2 && c == 2;
                if (falta != 0) for (int y = 1; y <= (centro ? 2 : canto ? 4 : 3); y++) hueco(o, x, s.y + y, pz, b(Registros.MUELA.get()));
                // una picada por dentro
                else o.bloque(x, s.y, pz, b(Blocks.BLACK_TERRACOTTA));
                for (int y = s.y + s.muro - 1; y > s.y + (canto ? 5 : 6); y--) hueco(o, x, y, pz, b(Registros.MUELA.get()));
            }
        }
    }

    /** Cuelga del techo en mitad de la sala, con las amígdalas a los lados. */
    private static void campanilla(Obra o, Sala s) {
        int y0 = s.y + s.muro;
        for (int k = 0; k <= 15; k++) {
            double r = k < 9 ? 2.6 - k * 0.14 : 1.4 + 2.2 * Math.sin((k - 8) / 7.5 * Math.PI);
            int cx = s.x + (int) Math.round(Math.sin(k * 0.2) * 1.2);
            for (int a = -4; a <= 4; a++) for (int c = -4; c <= 4; c++) if (Math.hypot(a, c) <= r) hueco(o, cx + a, y0 - k, s.z + c, b(Tema.azar(a, k, c, 178, 6) == 0 ? Blocks.PINK_TERRACOTTA : Registros.MUCOSA.get()));
        }
        for (int l = -1; l <= 1; l += 2) {
            bulto(o, s.x + l * 15, s.y + 4, s.z + 5, 4.5, 6, 4.5, mucosa(), carne(), b(Blocks.PINK_TERRACOTTA));
            for (int i = 0; i < 5; i++) o.bloque(s.x + l * 11 + (i % 2) * l, s.y + 2 + i, s.z + 3 + i, b(i % 2 == 0 ? Blocks.SHROOMLIGHT : Blocks.YELLOW_TERRACOTTA));
        }
        // el borde del agujero
        for (int a = -6; a <= 6; a++) for (int c = -6; c <= 6; c++) {
            double d = Math.hypot(a, c);
            if (d > 3.6 && d < 5.2 && Lienzo.alto(o.hay(s.x + a, s.y, s.z + 9 + c)) == 1) o.bloque(s.x + a, s.y, s.z + 9 + c, carne());
        }
    }

    // --- La garganta -----------------------------------------------------------------------------------

    private static void nervio(Obra o, Sala s, int x, int z) {
        for (int y = 1; y < 9; y++) {
            int a = s.x + x + (int) Math.signum(x) * (y > 4 ? 1 : 0);
            o.bloque(a, s.y + y, s.z + z, b(y == 2 || y == 3 ? Blocks.SHROOMLIGHT : Blocks.QUARTZ_BRICKS));
        }
        for (int i = -1; i <= 1; i += 2) o.bloque(s.x + x, s.y + 1, s.z + z + i, b(Blocks.QUARTZ_BRICKS));
    }

    // --- El estómago -------------------------------------------------------------------------------------

    /** Charcas de ácido: un hoyo de un bloque, del que se sale andando. */
    private static void charcas(Obra o, Sala s, double umbral) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            if (s.borde(x, z) > -1.5 || !o.libreDePaso(x, s.y, z, 2) || Lienzo.alto(o.hay(x, s.y, z)) != 1 || !o.hay(x, s.y + 1, z).isAir()) continue;
            double m = Math.sin(x * 0.29 + s.z) + Math.sin(z * 0.24 + s.x * 0.5) + Math.sin((x - z) * 0.17);
            if (m > umbral) {
                o.bloque(x, s.y, z, acido());
                for (int k = 1; k <= 2; k++) o.bloque(x, s.y - k, z, b(Blocks.YELLOW_TERRACOTTA));
            } else if (m > umbral - 0.3) o.bloque(x, s.y, z, b(Blocks.LIME_TERRACOTTA));
        }
    }

    private static void orilla(Obra o, Sala s) {
        boveda(o, s, 7, 1, Registros.TRIPA.get());
        charcas(o, s, 0.9);
    }

    /** Dónde está cada casa, medida desde el centro de la plaza, y por dónde se entra. */
    private static final int[][] CASAS = {{-20, -13, 0}, {19, -15, 1}, {-22, 3, 0}, {22, 1, 1}, {-17, 18, 0}, {18, 17, 1}};
    /** Lo que sobresale un bloque: tejados caídos, carros y losas. De uno a otro hay unos pocos pasos. */
    private static final int[][] ALTOS = {{0, -19}, {7, -12}, {-7, -10}, {1, -4}, {-10, 2}, {10, 5}, {0, 10}, {8, 15}, {-6, 18}};

    /** Medio pueblo tragado entero: las casas, el pozo y la torre, todo a medio deshacer. */
    private static void pueblo(Obra o, Sala s) {
        boveda(o, s, 9, 2, Registros.TRIPA.get());
        BlockState tabla = b(Blocks.SPRUCE_PLANKS), teja = b(Blocks.BRICKS), piedra = b(Blocks.MOSSY_COBBLESTONE);
        for (int i = 0; i < ALTOS.length; i++) {
            int cx = s.x + ALTOS[i][0], cz = s.z + ALTOS[i][1];
            for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) {
                boolean dentro = i % 3 == 0 ? Math.abs(a) <= 2 && Math.abs(c) <= 2 : Math.hypot(a, c) <= 2.7;
                if (dentro) o.bloque(cx + a, s.y + 1, cz + c, i % 3 == 0 ? (a == 0 ? b(Blocks.STRIPPED_SPRUCE_LOG) : tabla) : i % 3 == 1 ? teja : piedra);
            }
            // una vela dice que ahí se está a salvo
            o.bloque(cx + 2, s.y + 2, cz, vela(4));
        }
        for (int[] c : CASAS) casa(o, s, s.x + c[0], s.z + c[1], c[2] == 0 ? 1 : -1);
        torre(o, s, s.x - 12, s.z - 23);
        charcas(o, s, 0.95);
        // los vecinos, donde los pilló; los de la pared ya son pared
        arrimados(o, s, (p, d) -> {
            if (azar(p.getX(), p.getZ(), 179, 6) == 0 && o.libreDePaso(p.getX(), s.y, p.getZ(), 2) && o.hay(p.getX(), s.y + 1, p.getZ()).isAir() && Lienzo.alto(o.hay(p.getX(), s.y, p.getZ())) == 1)
                o.bloque(p.getX(), s.y + 1, p.getZ(), digerido(d.getOpposite(), 1));
        });
    }

    /** {@code hacia}: el lado de la puerta, que da a la plaza. */
    private static void casa(Obra o, Sala s, int cx, int cz, int hacia) {
        int w = 4, l = 4, alto = 5;
        for (int a = -w; a <= w; a++) for (int c = -l; c <= l; c++) {
            int x = cx + a, z = cz + c;
            if (s.borde(x, z) > -0.5) continue;
            boolean muro = Math.abs(a) == w || Math.abs(c) == l, esquina = Math.abs(a) == w && Math.abs(c) == l;
            // cuanto más lejos de la plaza, más comida está
            int queda = alto - Math.max(0, azar(x / 2, z / 2, 180, 4) - (a * hacia > 0 ? 2 : 0));
            if (muro) {
                boolean puerta = a * hacia == w && Math.abs(c) <= 1;
                for (int y = 1; y <= queda; y++) if (!puerta || y > 3) {
                    boolean ventana = !esquina && y == 3 && Math.floorMod(a + c, 4) == 2;
                    if (!ventana) hueco(o, x, s.y + y, z, esquina ? b(Blocks.STRIPPED_SPRUCE_LOG) : Tema.azar(x, y, z, 181, 5) == 0 ? mucosa() : b(y == 1 ? Blocks.MOSSY_COBBLESTONE : Tema.azar(x, y, z, 182, 3) == 0 ? Blocks.YELLOW_TERRACOTTA : Blocks.WHITE_TERRACOTTA));
                }
            }
            // el tejado, a dos aguas y vencido por el fondo
            int cumbre = s.y + alto + 1 + (l - Math.abs(c)) / 2 - (a * hacia < -1 ? 1 : 0);
            if (azar(x, z, 183, 5) > (a * hacia < 0 ? 1 : 0)) hueco(o, x, cumbre, z, b(Tema.azar(x, 0, z, 184, 4) == 0 ? Blocks.SPRUCE_PLANKS : Blocks.BRICKS));
        }
        hueco(o, cx, s.y + alto, cz, colgado());
        o.bloque(cx - hacia * 2, s.y + 1, cz + 2, digerido(hacia > 0 ? Direction.EAST : Direction.WEST, azar(cx, cz, 185, 2) == 0 ? 3 : 0));
        hueco(o, cx - hacia * 2, s.y + 1, cz - 2, b(Blocks.BARREL));
        // lo que gotea de arriba se la va comiendo
        for (int k = 0; k < 4; k++) hueco(o, cx - hacia * w, s.y + 6 + k, cz + 1, b(Registros.SALIVA.get()));
    }

    /** La torre de la iglesia, sin campana, torcida y con media escalera de caracol al aire. */
    private static void torre(Obra o, Sala s, int cx, int cz) {
        for (int y = 1; y <= 19; y++) {
            int tx = cx + y / 6, tz = cz + y / 9;
            for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) {
                if (Math.max(Math.abs(a), Math.abs(c)) != 3) continue;
                boolean vano = y >= 14 && y <= 17 && (Math.abs(a) <= 1 || Math.abs(c) <= 1);
                if (vano || y > 17 && azar(a, c, 186, 3) == 0) continue;
                int t = Tema.azar(tx + a, y, tz + c, 187, 6);
                if (y > 3 && t == 0 && a > 0) continue;
                hueco(o, tx + a, s.y + y, tz + c, t == 1 ? mucosa() : b(t < 4 ? Blocks.CRACKED_STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS));
            }
        }
        // solo queda la melena de la campana
        for (int a = -2; a <= 2; a++) hueco(o, cx + 2 + a, s.y + 17, cz + 1, b(Blocks.STRIPPED_SPRUCE_LOG));
        for (int k = 16; k > 13; k--) hueco(o, cx + 2, s.y + k, cz + 1, b(Blocks.CHAIN));
    }

    /** La nave, con las paredes a medio tragar, vidrieras de bilis y velas que alguien mantiene encendidas. */
    private static void ermita(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x, x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 1)) return;
            if (d.getAxis() == Direction.Axis.X && Math.floorMod(a, 8) <= 1) for (int y = 4; y <= 8; y++) o.bloque(x, s.y + y, z, b(y % 2 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.VERDANT_FROGLIGHT));
            else if (azar(p.getX(), p.getZ(), 188, 7) == 0) o.bloque(p.getX(), s.y + 1, p.getZ(), azar(p.getX(), p.getZ(), 189, 2) == 0 ? digerido(d.getOpposite(), 1) : vela(3));
        });
        for (int z = -s.largo + 4; z < s.largo; z += 6) for (int x = -s.ancho; x <= s.ancho; x++) {
            int y = s.y + s.muro - 3 - Math.abs(x) / 5;
            hueco(o, s.x + x, y, s.z + z, b(Blocks.STRIPPED_SPRUCE_LOG));
            if (Math.abs(x) == 6) {
                hueco(o, s.x + x, y - 1, s.z + z, b(Blocks.CHAIN));
                hueco(o, s.x + x, y - 2, s.z + z, colgado());
            }
        }
        // una tripa ha entrado por el techo
        cordon(o, new double[] {s.x - s.ancho, s.y + 10, s.z - 4}, new double[] {s.x + s.ancho, s.y + 12, s.z + 8}, -3, 1.4, s.y + 6, tripa(), tripa(), carne());
        for (int x = -3; x <= 3; x++) if (Math.abs(x) > 1) for (int y = 1; y <= 2; y++) o.bloque(s.x + x, s.y + y, s.z + 13, b(y == 1 ? Blocks.CHISELED_STONE_BRICKS : Blocks.CANDLE).trySetValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, true));
    }

    // --- El laberinto -------------------------------------------------------------------------------------

    /** Tubos que suben y bajan pegados a la pared, unos sobre otros. */
    private static void tripas(Obra o, Sala s) {
        boveda(o, s, 4, 1, Registros.TRIPA.get());
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            for (int i = 0; i < 3; i++) {
                int y = 2 + i * 2 + (int) Math.round(Math.sin(a * 0.45 + i * 2.1) * 1.4);
                if (y < 1 || !o.libreDePaso(p.getX(), s.y, p.getZ(), y > 5 ? 0 : 1)) continue;
                hueco(o, p.getX(), s.y + y, p.getZ(), i == 1 ? carne() : tripa());
            }
        });
    }

    /** A cada lado, una compuerta cerrada como un puño, con luz detrás. */
    private static void compuertas(Obra o, Sala s) {
        boveda(o, s, 6, 1, Blocks.BONE_BLOCK);
        for (int l = -1; l <= 1; l += 2) for (int z = -6; z <= 6; z++) for (int y = 0; y <= 10; y++) {
            double d = Math.hypot(z, y - 4.5);
            if (d > 6.2) continue;
            int x = s.x + l * (s.ancho + 1), a = (int) Math.floor(Math.atan2(y - 4.5, z) * 4 + d * 0.5);
            BlockState t = d > 4.8 ? tripa() : d < 0.9 ? b(Blocks.SHROOMLIGHT) : Math.floorMod(a, 3) == 0 ? carne() : mucosa();
            o.bloque(x, s.y + y, s.z + z, t);
            if (d > 4.8 && y > 0) o.bloque(x - l, s.y + y, s.z + z, t);
        }
        for (int l = -1; l <= 1; l += 2) for (int i = 0; i < 4; i++) {
            int x = s.x + l * (s.ancho - 3 - i % 2), z = s.z + (i < 2 ? -1 : 1) * (7 + i % 2 * 2);
            if (o.libre(s, x, z, 0)) o.bloque(x, s.y + 1, z, digerido(l > 0 ? Direction.WEST : Direction.EAST, i % 3 == 0 ? 2 : 0));
        }
    }

    /** Agujeros en la pared y, entrando y saliendo de ellos, un solo cuerpo muy largo. */
    private static void nido(Obra o, Sala s) {
        boveda(o, s, 7, 1, Registros.TRIPA.get());
        int n = 8;
        double[][] bocas = new double[n][];
        for (int i = 0; i < n; i++) {
            double g = (i + 0.5) * Math.PI * 2 / n;
            bocas[i] = new double[] {s.x + Math.cos(g) * (s.ancho - 0.5), s.y + (i % 2 == 0 ? 5 : 10), s.z + Math.sin(g) * (s.largo - 0.5)};
            for (int a = -4; a <= 4; a++) for (int y = -4; y <= 4; y++) for (int c = -4; c <= 4; c++) {
                double d = Math.sqrt(a * a + y * y + c * c);
                int x = Mth.floor(bocas[i][0]) + a, py = (int) bocas[i][1] + y, z = Mth.floor(bocas[i][2]) + c;
                if (d > 3.6 || py <= s.y || s.borde(x, z) < -0.5 || s.borde(x, z) > 1.6 || o.hay(x, py, z).isAir()) continue;
                o.bloque(x, py, z, b(d < 2.4 ? Blocks.BLACK_CONCRETE : Blocks.RED_NETHER_BRICKS));
            }
        }
        // el cuerpo, a anillos, por encima de las cabezas
        BlockState clara = b(Blocks.SMOOTH_SANDSTONE), oscura = b(Blocks.CUT_SANDSTONE);
        for (int i = 1; i < n; i += 2) cordon(o, bocas[i], bocas[(i + 2) % n], 2.5, 1.5, s.y + 7, clara, clara, oscura);
        // la puesta, contra la pared
        for (int i = 0; i < 26; i++) {
            double g = azar(i, 1, 190, 360) * Math.PI / 180;
            int r = s.ancho - 3 - azar(i, 2, 191, 3), x = s.x + (int) (Math.cos(g) * r), z = s.z + (int) (Math.sin(g) * r);
            if (o.libre(s, x, z, 1)) bulto(o, x, s.y + 1, z, 1.3, 1 + azar(i, 3, 192, 2) * 0.9, 1.3, b(Blocks.PEARLESCENT_FROGLIGHT), b(Blocks.WHITE_TERRACOTTA), b(Blocks.WHITE_TERRACOTTA));
        }
    }

    // --- El corazón y los cuellos ----------------------------------------------------------------------------

    /** Colgado de sus venas en mitad de la sala, por encima de donde se pelea. */
    private static void corazon(Obra o, Sala s) {
        boveda(o, s, 6, 2, Blocks.BONE_BLOCK);
        int y = s.y + 14;
        BlockState rojo = b(Blocks.RED_NETHER_BRICKS), oscuro = b(Blocks.CRIMSON_HYPHAE);
        for (int a = -7; a <= 7; a++) for (int k = -7; k <= 8; k++) for (int c = -6; c <= 6; c++) {
            // dos lóbulos arriba y una punta abajo, algo torcida
            double ancho = k > 2 ? Math.min(Math.hypot(a - 3, k - 3), Math.hypot(a + 3, k - 3)) / 4.4 : Math.hypot(a - k * 0.2, 0) / Math.max(0.6, 6.6 + k * 0.75);
            double d = Math.hypot(ancho, c / (k > 2 ? 4.6 : Math.max(0.8, 5.4 + k * 0.6)));
            if (d > 1) continue;
            int t = Tema.azar(s.x + a, y + k, s.z + c, 193, 12);
            hueco(o, s.x + a, y + k, s.z + c, d < 0.72 ? b(Blocks.SHROOMLIGHT) : t < 2 ? b(Blocks.SHROOMLIGHT) : t < 5 ? rojo : t < 9 ? carne() : mucosa());
        }
        for (int i = 0; i < 9; i++) {
            double g = i * Math.PI * 2 / 9 + 0.2;
            cordon(o, new double[] {s.x + Math.cos(g) * 3, y + (i % 3) * 3 - 1, s.z + Math.sin(g) * 3}, new double[] {s.x + Math.cos(g) * s.ancho, s.y + 9 + i % 3 * 4, s.z + Math.sin(g) * s.largo},
                    -1.5, i % 3 == 0 ? 1.3 : 0.6, s.y + 6, i % 2 == 0 ? rojo : oscuro, carne());
        }
        // la arteria del fondo, que baja hasta el suelo a los dos lados de la salida
        for (int l = -1; l <= 1; l += 2) cordon(o, new double[] {s.x + l * 5, s.y + 1, s.z + s.largo - 3}, new double[] {s.x + l * 2, y + 6, s.z + 3}, 2, 1.2, s.y, rojo, carne());
        // venas en el suelo, hacia el centro
        for (int i = 0; i < 12; i++) for (int k = 4; k < s.ancho; k++) {
            double g = i * Math.PI / 6 + Math.sin(k * 0.3 + i) * 0.16;
            int x = s.x + (int) (Math.cos(g) * k), z = s.z + (int) (Math.sin(g) * k);
            if (s.borde(x, z) < 0 && Lienzo.alto(o.hay(x, s.y, z)) == 1) o.bloque(x, s.y, z, k % 5 == 0 ? b(Blocks.SHROOMLIGHT) : rojo);
        }
    }

    /** Tres columnas de carne que salen del suelo, se arquean sobre el lomo y se pierden arriba, en la niebla. */
    private static void cuellos(Obra o, Sala s) {
        for (int i = -1; i <= 1; i++) {
            double x = s.x + i * 27, y = s.y - 6, z = s.z + (i == 0 ? s.largo + 14 : 16), g = 0;
            for (int k = 0; k < 78; k++) {
                double r = 6.2 - k * 0.028 + (k % 6 == 0 ? 0.7 : 0);
                int m = Mth.ceil(r);
                for (int a = -m; a <= m; a++) for (int c = -m; c <= m; c++) {
                    double d = Math.hypot(a, c);
                    if (d > r || d < r - 2) continue;
                    int bx = Mth.floor(x) + a, by = Mth.floor(y), bz = Mth.floor(z) + c;
                    // el espinazo por detrás, las costuras por delante
                    boolean espina = c > r * 0.55 && Math.abs(a) < 2, costura = c < -r * 0.7 && k % 3 == 0 && Math.abs(a) < 3;
                    Tercero.lejos(o, bx, by, bz, espina ? b(Blocks.BONE_BLOCK) : costura ? b(Blocks.BLACK_WOOL) : Tema.azar(bx, by, bz, 194, 5) < 2 ? mucosa() : Tema.azar(bx, by, bz, 195, 9) == 0 ? tripa() : carne());
                }
                g = Math.sin(k * 0.05) * 0.5;
                x += -i * g * 0.8 + Math.sin(k * 0.12 + i) * 0.25;
                z -= g;
                y += 1;
            }
        }
        // los tendones que los sujetan al lomo
        for (int i = -1; i <= 1; i += 2) for (int k = 0; k < 14; k++) for (int q = 0; q < 2; q++)
            Tercero.lejos(o, s.x + i * (34 + k / 2), s.y + 16 - k, s.z + 6 + q + k / 3, b(Blocks.BONE_BLOCK));
    }
}
