package com.nueveabismos.circulo;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

/** Los bloques con que se levanta una parte de un círculo, cada uno para lo suyo. */
record Tema(String id, Map<Rol, Mezcla> roles) {
    enum Rol { SUELO, HONDO, MURO, PILAR, REMATE, TECHO, LUZ, ESCALON, BARANDA;
        static Rol de(String s) { return Arrays.stream(values()).filter(r -> r.clave().equals(s)).findFirst().orElse(null); }
        String clave() { return name().toLowerCase(Locale.ROOT); }
    }

    /** Bloques que se reparten a manchas, unos más que otros. */
    record Mezcla(BlockState[] bloques, int[] hasta) {
        static Mezcla leer(Nodo n, List<String> palabras) {
            if (palabras.isEmpty()) throw n.fallo("falta algún bloque");
            BlockState[] b = new BlockState[palabras.size()];
            int[] h = new int[b.length];
            int suma = 0;
            for (int i = 0; i < b.length; i++) {
                String[] p = palabras.get(i).split("\\*");
                b[i] = bloque(n, p[0]);
                try {
                    h[i] = suma += p.length > 1 ? Integer.parseInt(p[1]) : 1;
                } catch (NumberFormatException e) { throw n.fallo("«" + palabras.get(i) + "»: tras el asterisco va un número"); }
            }
            return new Mezcla(b, h);
        }

        BlockState en(int x, int y, int z) {
            if (bloques.length == 1) return bloques[0];
            // manchas de unos tres bloques con el borde deshecho
            int t = azar(Math.floorDiv(x + azar(x, y, z, 1, 3), 3), Math.floorDiv(y + azar(x, y, z, 2, 3), 3), Math.floorDiv(z + azar(x, y, z, 3, 3), 3), 4, hasta[hasta.length - 1]);
            int i = 0;
            while (hasta[i] <= t) i++;
            return bloques[i];
        }
    }

    /** Siempre el mismo número para el mismo sitio. */
    static int azar(int x, int y, int z, int cual, int tope) {
        long h = x * 73428767L ^ y * 912931L ^ z * 42317861L ^ cual * 6542989L;
        h = (h ^ h >>> 21) * 0x9E3779B97F4A7C15L;
        h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
        return (int) Math.floorMod(h ^ h >>> 32, (long) tope);
    }

    static BlockState bloque(Nodo n, String s) {
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s.startsWith("na:") ? "nueveabismos:" + s.substring(3) : s, false).blockState();
        } catch (CommandSyntaxException e) { throw n.fallo("no existe el bloque «" + s + "»"); }
    }

    static Tema leer(Nodo n) {
        Map<Rol, Mezcla> r = new EnumMap<>(Rol.class);
        for (Nodo h : n.hijos()) {
            Rol rol = Rol.de(h.clave());
            if (rol == null) throw h.fallo("«" + h.clave() + "» no es parte de un tema: " + Arrays.stream(Rol.values()).map(Rol::clave).toList());
            r.put(rol, Mezcla.leer(h, h.sinHijos().desde(1)));
        }
        for (Rol rol : Rol.values()) if (!r.containsKey(rol)) throw n.fallo("al tema «" + n.palabra(1, "nombre") + "» le falta «" + rol.clave() + "»");
        return new Tema(n.palabra(1, "nombre"), r);
    }

    BlockState en(Rol r, int x, int y, int z) { return roles.get(r).en(x, y, z); }
}
