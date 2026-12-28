package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.Tema.Rol;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** ALTO: destripa la historia. Lo que el segundo círculo tiene en Java: sus decorados y sus mecánicas. */
final class Segundo {
    private Segundo() {}

    static void apuntar() {
        Ganchos.accion("vendaval", Vendaval::new);
        Ganchos.accion("velado", Velado::new);
        Ganchos.adorno("horizonte", Segundo::horizonte);
        Ganchos.adorno("calzada", Segundo::calzada);
        Ganchos.adorno("porton", Segundo::porton);
        Ganchos.adorno("enredaderas", Segundo::enredaderas);
        Ganchos.adorno("ventanales", Segundo::ventanales);
        Ganchos.adorno("rosetones", Segundo::rosetones);
        Ganchos.adorno("retratos", Segundo::retratos);
        Ganchos.adorno("capilla", Segundo::capilla);
        Ganchos.adorno("lamparas", Segundo::lamparas);
        Ganchos.adorno("cortinajes", Segundo::cortinajes);
        Ganchos.adorno("alfombra", Segundo::alfombra);
        Ganchos.adorno("regalos", Segundo::regalos);
        Ganchos.adorno("carnes", Segundo::carnes);
        Ganchos.adorno("puertas", Segundo::puertas);
        Ganchos.adorno("escalera", Segundo::escalera);
        Ganchos.adorno("novias", Segundo::novias);
        Ganchos.adorno("altar_nupcial", Segundo::altarNupcial);
        Ganchos.adorno("ojo", Segundo::ojo);
    }

    // --- Ayudas ----------------------------------------------------------------------------------

    private static int azar(int x, int z, int cual, int tope) { return Tema.azar(x, 0, z, cual, tope); }
    private static BlockState b(Block b) { return b.defaultBlockState(); }
    private static BlockState vela(int cuantas) { return b(Blocks.CANDLE).setValue(BlockStateProperties.CANDLES, cuantas).setValue(BlockStateProperties.LIT, true); }
    private static BlockState colgado() { return b(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true); }

    /** Solo donde no haya nada, para no tapar un paso. */
    private static void hueco(Obra o, int x, int y, int z, BlockState s) { if (o.hay(x, y, z).isAir()) o.bloque(x, y, z, s); }

    private static void caja(Obra o, int x0, int y0, int z0, int x1, int y1, int z1, BlockState... s) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) o.bloque(x, y, z, s[Tema.azar(x, y, z, 42, s.length)]);
    }

    /** Cada casilla de dentro que toca un muro, con el lado del muro. */
    private static void arrimados(Obra o, Sala s, BiConsumer<BlockPos, Direction> que) {
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++) {
            if (s.borde(x, z) > 0) continue;
            for (Direction d : Direction.Plane.HORIZONTAL) {
                if (s.borde(x + d.getStepX(), z + d.getStepZ()) <= 0 || o.hay(x + d.getStepX(), s.y + 1, z + d.getStepZ()).isAir()) continue;
                que.accept(new BlockPos(x, s.y, z), d);
                break;
            }
        }
    }

    /** Lejos de todas las salas y de los caminos, para que nada de lo de fuera se meta donde se anda. */
    private static boolean fuera(Obra o, int x, int z, int margen) {
        for (Sala t : o.salas.values()) if (t.borde(x, z) < margen) return false;
        for (Union u : o.uniones) if (u.tipo != Union.Tipo.CAIDA && u.cerca(x, z)[0] < u.mitad() + margen) return false;
        return true;
    }

    // --- Lo de fuera -------------------------------------------------------------------------------

    /** Torres desmochadas, arcos sueltos y trozos de casa que el viento se lleva: lo que se ve más allá de los muros. */
    private static void horizonte(Obra o, Sala s) {
        Tema t = o.temas.get("calzada"), torre = o.temas.get("torre");
        int puestas = 0;
        for (int i = 0; i < 60 && puestas < 7; i++) {
            double giro = azar(s.x + i, s.z, 70, 360) * Math.PI / 180, lejos = Math.max(s.ancho, s.largo) + 22 + azar(s.z + i, s.x, 71, 26);
            int x = s.x + (int) (Math.cos(giro) * lejos), z = s.z + (int) (Math.sin(giro) * lejos), r = 3 + azar(x, z, 72, 3);
            if (!fuera(o, x, z, r + 9)) continue;
            puestas++;
            int cima = s.y + 8 + azar(x, z, 73, 26);
            Tema m = azar(x, z, 74, 2) == 0 ? t : torre;
            for (int y = s.y - 26; y <= cima; y++) for (int a = -r; a <= r; a++) for (int c = -r; c <= r; c++) {
                double d = Math.hypot(a, c);
                if (d > r + 0.3 || d < r - 1.1) continue;
                // arriba está rota a mordiscos, y tiene ventanas con alguna luz
                if (y > cima - 6 && Tema.azar(x + a, y / 2, z + c, 75, 6) < y - (cima - 6)) continue;
                boolean ventana = Math.floorMod(y - s.y, 7) < 3 && (a == 0 || c == 0);
                if (!ventana) o.bloque(x + a, y, z + c, m.en(Rol.MURO, x + a, y, z + c));
                else if (Math.floorMod(y - s.y, 7) == 0 && azar(x + a + y, z + c, 76, 3) == 0) o.bloque(x + a, y, z + c, b(Blocks.SHROOMLIGHT));
            }
        }
        // cascotes en el aire, en remolino
        for (int i = 0; i < 26; i++) {
            double giro = i * 0.62, lejos = Math.max(s.ancho, s.largo) + 12 + i % 9 * 3;
            int x = s.x + (int) (Math.cos(giro) * lejos), z = s.z + (int) (Math.sin(giro) * lejos), y = s.y + 5 + i * 5 % 29;
            if (!fuera(o, x, z, 7)) continue;
            int cual = azar(x, z, 77, 4);
            if (cual == 0) {
                // una cama volando
                caja(o, x, y, z, x + 1, y, z + 3, b(Blocks.RED_WOOL));
                caja(o, x, y, z, x + 1, y, z, b(Blocks.WHITE_WOOL));
                for (int a = 0; a <= 1; a++) { o.bloque(x + a, y - 1, z, b(Blocks.DARK_OAK_FENCE)); o.bloque(x + a, y - 1, z + 3, b(Blocks.DARK_OAK_FENCE)); }
            } else if (cual == 1) {
                // un arco arrancado
                for (int k = 0; k < 5; k++) { o.bloque(x - 2, y + k, z, t.en(Rol.PILAR, x, y + k, z)); o.bloque(x + 2, y + k - (k > 2 ? 1 : 0), z, t.en(Rol.PILAR, x, y, z)); }
                for (int a = -2; a <= 1; a++) o.bloque(x + a, y + 5, z, t.en(Rol.MURO, x + a, y, z));
            } else {
                int r = 1 + cual % 2;
                for (int a = -r - 1; a <= r + 1; a++) for (int c = -r; c <= r; c++) for (int k = -r; k <= 0; k++)
                    if (Math.abs(a) + Math.abs(c) - k <= r + 1) o.bloque(x + a, y + k, z + c, (k == 0 ? b(Blocks.DARK_OAK_PLANKS) : t.en(Rol.HONDO, x + a, y + k, z + c)));
                if (cual == 3) o.bloque(x, y + 1, z, vela(2));
            }
        }
    }

    /** La calzada: pretiles rotos, faroles torcidos y parejas de piedra a los lados. */
    private static void calzada(Obra o, Sala s) {
        for (int z = -s.largo + 4; z < s.largo - 3; z += 8) for (int lado = -1; lado <= 1; lado += 2) {
            int x = s.x + lado * 7, pz = s.z + z;
            if (!o.libre(s, x, pz, 1)) continue;
            if (Math.floorMod(z, 16) < 8) {
                o.bloque(x, s.y + 1, pz, b(Blocks.CHISELED_STONE_BRICKS));
                o.bloque(x, s.y + 2, pz, Registros.AMANTES.get().de(lado > 0 ? Direction.WEST : Direction.EAST, azar(x, pz, 78, 2)));
            } else {
                for (int y = 1; y <= 4; y++) o.bloque(x, s.y + y, pz, b(Blocks.STONE_BRICK_WALL));
                o.bloque(x - lado, s.y + 4, pz, b(Blocks.STONE_BRICK_WALL));
                o.bloque(x - lado, s.y + 3, pz, colgado());
            }
        }
        // el adoquinado del medio, que dice por dónde
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -2; x <= 2; x++)
            if (s.borde(s.x + x, s.z + z) <= 0) o.bloque(s.x + x, s.y, s.z + z, b(Math.abs(x) == 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS : azar(x, z, 79, 5) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.SMOOTH_STONE));
    }

    /** Dos colosos fundidos en un abrazo, con la carne asomando por las grietas. */
    private static void porton(Obra o, Sala s) {
        int cz = s.z + 9;
        BlockState[] piedra = {b(Blocks.CALCITE), b(Blocks.DIORITE), b(Blocks.CALCITE)};
        BlockState[] sombra = {b(Blocks.POLISHED_DEEPSLATE), b(Blocks.DEEPSLATE_TILES), b(Blocks.POLISHED_DEEPSLATE)};
        caja(o, s.x - 7, s.y + 1, cz - 2, s.x + 7, s.y + 1, cz + 3, b(Blocks.POLISHED_TUFF));
        for (int lado = -1; lado <= 1; lado += 2) {
            // uno claro y otro oscuro, para que se lean como dos: piernas, un torso que se vence hacia el otro y la cabeza gacha
            BlockState[] de = lado < 0 ? piedra : sombra;
            int alto = lado < 0 ? 0 : -1;
            for (int y = 2; y <= 8; y++) for (int a = 0; a <= 1; a++) for (int c = -1; c <= 1; c += 2)
                o.bloque(s.x + lado * (6 - y / 4 + a), s.y + y, cz + c, de[Tema.azar(a, y, c, 81, 3)]);
            for (int y = 9; y <= 13 + alto; y++) {
                int cx = s.x + lado * Math.max(1, 5 - (y - 5) / 2), r = y < 11 ? 1 : 2;
                for (int a = 0; a <= 1; a++) for (int c = -r; c <= r; c++)
                    o.bloque(cx + lado * a, s.y + y, cz + c, Tema.azar(cx + a, y, cz + c, 80, 14) == 0 ? b(Registros.CARNE.get()) : de[Tema.azar(cx + a, y, cz + c, 81, 3)]);
            }
            o.bloque(s.x + lado, s.y + 14 + alto, cz, de[0]);
            // las cabezas se tocan por la frente y no tienen cara
            for (int y = 15; y <= 17; y++) for (int a = 0; a <= 2; a++) for (int c = -1; c <= 1; c++) {
                if (y != 16 && (c != 0 && a != 1)) continue;
                o.bloque(s.x + lado * (a + (lado < 0 ? 0 : 1)), s.y + y + alto, cz + c, de[0]);
            }
        }
        // los brazos, que rodean al otro y acaban en una mano de carne
        for (int k = 0; k <= 9; k++) {
            o.bloque(s.x - 5 + k, s.y + 12 - k / 3, cz - 3, k > 7 ? b(Registros.CARNE.get()) : piedra[0]);
            o.bloque(s.x + 5 - k, s.y + 9 + k / 4, cz + 3, k > 7 ? b(Registros.CARNE.get()) : sombra[0]);
        }
        for (int x = -6; x <= 6; x += 3) if (o.hay(s.x + x, s.y + 2, cz - 2).isAir()) o.bloque(s.x + x, s.y + 2, cz - 2, vela(4));
    }

    private static void enredaderas(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int largo = azar(p.getX(), p.getZ(), 82, 9) - 3;
            for (int k = 0; k < largo; k++) hueco(o, p.getX(), s.y + s.muro - 2 - k, p.getZ(), k < largo - 2 ? b(Blocks.MANGROVE_ROOTS) : b(Blocks.HANGING_ROOTS));
        });
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            int px = s.x + x, pz = s.z + z, t = azar(px, pz, 83, 70);
            if (t < 3 && o.libre(s, px, pz, 0)) o.bloque(px, s.y + 1, pz, b(t == 0 ? Blocks.DEAD_BUSH : t == 1 ? Blocks.WITHER_ROSE : Blocks.MOSS_CARPET));
        }
    }

    // --- Dentro del palacio ------------------------------------------------------------------------

    /** Ventanas altas, rotas, por las que asoma la tormenta. */
    private static void ventanales(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() - s.z : p.getX() - s.x, fase = Math.floorMod(a, 8);
            if (fase < 1 || fase > 3) return;
            int alto = s.muro - 3 - (fase == 2 ? 0 : 1);
            for (int y = 3; y <= alto; y++) {
                for (int k = 1; k <= 2; k++) o.bloque(p.getX() + d.getStepX() * k, s.y + y, p.getZ() + d.getStepZ() * k, b(Blocks.AIR));
                if (azar(p.getX() + y, p.getZ(), 84, 5) > 1) o.bloque(p.getX() + d.getStepX(), s.y + y, p.getZ() + d.getStepZ(), b(Blocks.IRON_BARS));
            }
            o.bloque(p.getX() + d.getStepX(), s.y + 2, p.getZ() + d.getStepZ(), b(Blocks.CHISELED_STONE_BRICKS));
        });
    }

    /** Un rosetón rojo y morado al fondo de la sala. */
    private static void rosetones(Obra o, Sala s) {
        int cy = s.y + s.muro - 7;
        for (int dz = -1; dz <= 1; dz += 2) for (int a = -5; a <= 5; a++) for (int c = -5; c <= 5; c++) {
            double d = Math.hypot(a, c);
            if (d > 5.3) continue;
            int x = s.x + a, z = s.z;
            while (s.borde(x, z) <= 0) z += dz;
            boolean radio = a == 0 || c == 0 || Math.abs(a) == Math.abs(c);
            Block v = d < 1.5 ? Blocks.PINK_STAINED_GLASS : d > 4.4 ? Blocks.POLISHED_BLACKSTONE : radio ? Blocks.BLACK_STAINED_GLASS : d < 3 ? Blocks.RED_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS;
            o.bloque(x, cy + c, z, b(v));
            if (d <= 4.4) o.bloque(x, cy + c, z + dz, b(d < 3 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.AIR));
        }
    }

    private static void retratos(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int a = d.getAxis() == Direction.Axis.X ? p.getZ() : p.getX();
            if (Math.floorMod(a, 4) != 0) return;
            for (int y = 3; y <= Math.min(s.muro - 3, 5); y += 2)
                if (azar(a, y, 85, 4) > 0 && o.hay(p.getX(), s.y + y, p.getZ()).isAir() && !o.hay(p.getX() + d.getStepX(), s.y + y, p.getZ() + d.getStepZ()).isAir())
                    o.bloque(p.getX(), s.y + y, p.getZ(), Registros.RETRATO.get().de(d.getOpposite(), azar(a, y + p.getZ(), 86, 4)));
        });
    }

    /** Bancos a los dos lados, invitados que no se levantan, y el pasillo rojo hasta el altar. */
    private static void capilla(Obra o, Sala s) {
        alfombra(o, s);
        BlockState banco = b(Blocks.DARK_OAK_STAIRS).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        for (int z = -s.largo + 10; z <= s.largo - 12; z += 4) for (int x = -s.ancho + 3; x <= s.ancho - 3; x++) {
            if (Math.abs(x) < 4 || !o.libre(s, s.x + x, s.z + z, 0)) continue;
            o.bloque(s.x + x, s.y + 1, s.z + z, banco);
            // en algunos hay alguien esperando
            if (azar(x, z, 87, 9) == 0) o.bloque(s.x + x, s.y + 1, s.z + z + 1, Registros.NOVIA.get().de(Direction.SOUTH, azar(x, z, 88, 2) * 2));
        }
        int fondo = s.z + s.largo - 6;
        caja(o, s.x - 6, s.y + 1, fondo, s.x + 6, s.y + 1, fondo + 2, b(Blocks.SMOOTH_QUARTZ));
        o.bloque(s.x, s.y + 2, fondo + 1, b(Blocks.CHISELED_QUARTZ_BLOCK));
        o.bloque(s.x, s.y + 3, fondo + 1, Registros.AMANTES.get().de(Direction.NORTH, 0));
        for (int x = -5; x <= 5; x += 2) if (x != 0) {
            for (int y = 2; y <= 3 + Math.abs(x) % 3; y++) o.bloque(s.x + x, s.y + y, fondo + 1, b(Blocks.END_ROD));
            o.bloque(s.x + x, s.y + 2, fondo, vela(1 + azar(x, 0, 89, 4)));
        }
    }

    private static void lamparas(Obra o, Sala s) {
        if (!s.techo || s.muro < 9) return;
        for (int z = -s.largo + 7; z <= s.largo - 6; z += 10) for (int x = -s.ancho / 2; x <= s.ancho / 2; x += Math.max(1, s.ancho / 2 * 2)) {
            int px = s.x + (s.ancho < 10 ? 0 : x), pz = s.z + z, y = s.y + s.muro - 4;
            if (s.borde(px, pz) > -3) continue;
            for (int k = y + 1; k < s.y + s.muro; k++) o.bloque(px, k, pz, b(Blocks.CHAIN));
            o.bloque(px, y, pz, b(Blocks.DARK_OAK_FENCE));
            for (Direction d : Direction.Plane.HORIZONTAL) {
                o.bloque(px + d.getStepX(), y, pz + d.getStepZ(), b(Blocks.DARK_OAK_FENCE));
                o.bloque(px + d.getStepX() * 2, y, pz + d.getStepZ() * 2, b(Blocks.DARK_OAK_FENCE));
                o.bloque(px + d.getStepX() * 2, y + 1, pz + d.getStepZ() * 2, vela(3));
            }
            o.bloque(px, y - 1, pz, colgado());
        }
    }

    /** Paños colgados de lado a lado, a distintas alturas; por el medio se abre paso. */
    private static void cortinajes(Obra o, Sala s) {
        for (int z = -s.largo + 6; z <= s.largo - 5; z += 6) {
            int fila = Math.floorDiv(z, 6), color = Math.floorMod(fila, 3) == 0 ? 1 : 0, abertura = azar(fila, s.x, 90, 7) - 3;
            for (int x = -s.ancho; x <= s.ancho; x++) {
                int px = s.x + x, pz = s.z + z;
                if (s.borde(px, pz) > 0) continue;
                int techo = s.y + Math.max(7, Math.min(s.muro, 11)) - 1, desde = Math.abs(x - abertura);
                if (!s.techo) o.bloque(px, techo + 1, pz, b(Blocks.DARK_OAK_FENCE));
                // una cenefa a todo lo ancho y, de ella, pocos paños: recogidos en medio y sueltos a los lados
                int paño = Math.floorMod(x + fila * 3, 6), bajo;
                if (desde < 4) bajo = techo - (desde < 2 ? 0 : 1);
                else if (paño < 2) bajo = s.y + 2 + azar(px, pz, 91, 2);
                else bajo = techo - 1 - (paño == 3 || paño == 4 ? 0 : 1);
                for (int y = techo; y >= bajo; y--) hueco(o, px, y, pz, Registros.CORTINA.get().de(Direction.NORTH, y == bajo ? color + 2 : color));
            }
        }
    }

    private static void alfombra(Obra o, Sala s) {
        for (int z = -s.largo; z <= s.largo; z++) for (int x = -2; x <= 2; x++)
            if (s.borde(s.x + x, s.z + z) <= 0) o.bloque(s.x + x, s.y, s.z + z, b(Math.abs(x) == 2 ? Blocks.GILDED_BLACKSTONE : azar(x, z, 92, 9) == 0 ? Blocks.RED_CONCRETE_POWDER : Blocks.RED_WOOL));
    }

    /** Montones de regalos que nadie abrió, y anillos colgando del techo. */
    private static void regalos(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int t = azar(p.getX(), p.getZ(), 93, 9);
            if (t > 3 || !o.libre(s, p.getX(), p.getZ(), 0) && !o.libreDePaso(p.getX(), s.y, p.getZ(), 2)) return;
            if (!o.libreDePaso(p.getX(), s.y, p.getZ(), 2) || !o.hay(p.getX(), s.y + 1, p.getZ()).isAir()) return;
            Block[] que = {Blocks.GOLD_BLOCK, Blocks.RED_WOOL, Blocks.GILDED_BLACKSTONE, Blocks.BARREL};
            for (int y = 1; y <= 1 + t % 3; y++) o.bloque(p.getX(), s.y + y, p.getZ(), b(que[azar(p.getX() + y, p.getZ(), 94, 4)]));
            o.bloque(p.getX(), s.y + 2 + t % 3, p.getZ(), t == 0 ? b(Blocks.FLOWER_POT) : vela(1 + t));
        });
        for (int i = 0; i < 6; i++) {
            int x = s.x - s.ancho + 5 + azar(i, s.x, 95, s.ancho * 2 - 9), z = s.z - s.largo + 5 + azar(i, s.z, 96, s.largo * 2 - 9);
            if (s.borde(x, z) > -4) continue;
            int y = s.y + s.muro - 4;
            for (int k = y + 2; k < s.y + s.muro; k++) o.bloque(x, k, z, b(Blocks.CHAIN));
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (Math.abs(a) + Math.abs(c) == 1) o.bloque(x + a, y, z + c, b(Blocks.GOLD_BLOCK));
            o.bloque(x, y + 1, z, b(Blocks.CHAIN));
        }
    }

    /** Venas que trepan por las paredes y se meten por el suelo. */
    private static void carnes(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            int x = p.getX() + d.getStepX(), z = p.getZ() + d.getStepZ();
            for (int y = 1; y < s.muro; y++)
                if (Tema.azar(x / 2, y / 2, z / 2, 97, 6) == 0 && !o.hay(x, s.y + y, z).isAir()) o.bloque(x, s.y + y, z, b(Registros.CARNE.get()));
            // una vena que sale al suelo
            if (azar(x, z, 98, 11) != 0) return;
            int px = p.getX(), pz = p.getZ();
            for (int k = 0; k < 7 && s.borde(px, pz) <= 0; k++) {
                if (!o.hay(px, s.y, pz).isAir()) o.bloque(px, s.y, pz, b(Registros.CARNE.get()));
                Direction g = azar(px, pz, 99, 3) == 0 ? d.getClockWise() : d.getOpposite();
                px += g.getStepX();
                pz += g.getStepZ();
            }
        });
    }

    /** Un pasillo de puertas cerradas, con luz por debajo de algunas. */
    private static void puertas(Obra o, Sala s) {
        arrimados(o, s, (p, d) -> {
            if (d.getAxis() != Direction.Axis.X || Math.floorMod(p.getZ() - s.z, 5) != 2) return;
            int x = p.getX() + d.getStepX(), z = p.getZ();
            BlockState puerta = b(Blocks.DARK_OAK_DOOR).setValue(BlockStateProperties.HORIZONTAL_FACING, d);
            o.bloque(x, s.y + 1, z, puerta);
            o.bloque(x, s.y + 2, z, puerta.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
            o.bloque(x, s.y + 3, z, b(Blocks.STRIPPED_DARK_OAK_LOG));
            if (azar(z, x, 100, 2) == 0 && o.hay(p.getX(), s.y + 1, z).isAir()) o.bloque(p.getX(), s.y + 1, z, vela(1));
        });
    }

    /** La torre reventada: paredes que se quedan a medias y peldaños que ya no llevan a ninguna parte. */
    private static void escalera(Obra o, Sala s) {
        for (int i = 0; i < 46; i++) {
            double giro = i * 0.36;
            int x = s.x + (int) Math.round(Math.cos(giro) * (s.ancho + 5)), z = s.z + (int) Math.round(Math.sin(giro) * (s.largo + 5)), y = s.y - 8 + i * 3 / 4;
            if (!fuera(o, x, z, 2) && s.borde(x, z) < 3) continue;
            boolean libre = true;
            for (Union u : o.uniones) libre &= u.cerca(x, z)[0] > u.mitad() + 2;
            if (!libre || i % 11 > 7) continue;
            for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) o.bloque(x + a, y, z + c, b(Blocks.DEEPSLATE_TILES));
            if (i % 4 == 0) { o.bloque(x, y + 1, z, b(Blocks.DEEPSLATE_BRICK_WALL)); o.bloque(x, y + 2, z, b(Blocks.SOUL_LANTERN)); }
        }
        if (s.muro > 10) arrimados(o, s, (p, d) -> {
            int a = p.getX() + p.getZ();
            if (Math.floorMod(a, 3) == 0) for (int y = 3; y < s.muro - 4; y += 6)
                if (o.hay(p.getX(), s.y + y, p.getZ()).isAir()) o.bloque(p.getX(), s.y + y, p.getZ(), b(Blocks.DEEPSLATE_BRICK_SLAB));
        });
    }

    /** Maniquíes vestidas de boda, en filas, todas mirando a quien entra. */
    private static void novias(Obra o, Sala s) {
        for (int x = -s.ancho + 3; x <= s.ancho - 3; x += 4) for (int z = -s.largo + 4; z <= s.largo - 4; z += 5) {
            int px = s.x + x, pz = s.z + z + azar(x, z, 101, 2);
            if (Math.abs(x) < 4 || !o.libre(s, px, pz, 0)) continue;
            o.bloque(px, s.y + 1, pz, Registros.NOVIA.get().de(Direction.SOUTH, azar(px, pz, 102, 4)));
        }
        for (int i = 0; i < 40; i++) {
            int x = s.x - s.ancho + 2 + azar(i, s.x, 103, s.ancho * 2 - 3), z = s.z - s.largo + 2 + azar(i, s.z, 104, s.largo * 2 - 3);
            hueco(o, x, s.y + s.muro - 1, z, b(Blocks.COBWEB));
        }
    }

    /** Tres tronos bajo tres arcos, al fondo del salón. */
    private static void altarNupcial(Obra o, Sala s) {
        int fondo = s.z + s.largo - 6;
        for (int x = -10; x <= 10; x++) for (int z = -1; z <= 2; z++) o.bloque(s.x + x, s.y + 1, fondo + z, b(z == -1 ? Blocks.SMOOTH_QUARTZ_SLAB : Blocks.SMOOTH_QUARTZ));
        for (int cx = -7; cx <= 7; cx += 7) {
            int x = s.x + cx;
            for (int y = 2; y <= 8; y++) { o.bloque(x - 2, s.y + y, fondo + 2, b(Blocks.QUARTZ_PILLAR)); o.bloque(x + 2, s.y + y, fondo + 2, b(Blocks.QUARTZ_PILLAR)); }
            for (int a = -1; a <= 1; a++) o.bloque(x + a, s.y + 9, fondo + 2, b(Blocks.CHISELED_QUARTZ_BLOCK));
            for (int a = -1; a <= 1; a++) for (int y = 2; y <= 7; y++) o.bloque(x + a, s.y + y, fondo + 2, Registros.CORTINA.get().de(Direction.NORTH, y == 2 ? 3 : 1));
            o.bloque(x, s.y + 2, fondo + 1, b(Blocks.QUARTZ_STAIRS).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
            o.bloque(x - 1, s.y + 2, fondo, vela(4));
            o.bloque(x + 1, s.y + 2, fondo, vela(4));
        }
        alfombra(o, s);
    }

    /** El ojo de la tormenta: un suelo de anillos, columnas partidas y las parejas que miran desde el borde. */
    private static void ojo(Obra o, Sala s) {
        for (int x = -s.ancho; x <= s.ancho; x++) for (int z = -s.largo; z <= s.largo; z++) {
            if (s.borde(s.x + x, s.z + z) > 0) continue;
            double d = Math.hypot(x, z);
            int anillo = (int) d;
            if (anillo == 7 || anillo == 8) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.RED_NETHER_BRICKS));
            else if (anillo == 17 || anillo == 24) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.GILDED_BLACKSTONE));
            else if (anillo > 8 && anillo < 17 && (Math.abs(x) <= 0 || Math.abs(z) <= 0 || Math.abs(x) == Math.abs(z))) o.bloque(s.x + x, s.y, s.z + z, b(Blocks.POLISHED_BLACKSTONE));
        }
        for (int i = 0; i < 16; i++) {
            double giro = (i + 0.5) * Math.PI / 8;
            int x = s.x + (int) Math.round(Math.cos(giro) * (s.ancho - 3)), z = s.z + (int) Math.round(Math.sin(giro) * (s.largo - 3));
            if (!o.libreDePaso(x, s.y, z, 2)) continue;
            int alto = 3 + azar(x, z, 105, 9);
            for (int y = 1; y <= alto; y++) o.bloque(x, s.y + y, z, b(Blocks.QUARTZ_PILLAR));
            if (i % 2 == 0) o.bloque(x, s.y + alto + 1, z, Registros.AMANTES.get().de(Direction.fromYRot(Math.toDegrees(giro) + 90), azar(x, z, 106, 2)));
            else o.bloque(x, s.y + alto + 1, z, b(Blocks.SOUL_LANTERN));
        }
    }
}
