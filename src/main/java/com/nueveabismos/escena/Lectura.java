package com.nueveabismos.escena;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * Diálogos de la historia. Una clave acaba en quien habla, como {@code cena.1.david}; acabada en {@code nadie}, no habla nadie.
 * Lo que dura cada frase sale de lo que se tarda en leerla.
 */
public final class Lectura {
    /** Silencio entre dos frases. */
    public static final int RESPIRO = 6;
    private static final String FRASE = "dialogo.nueveabismos.", VOZ = "voz.nueveabismos.";
    private static JsonObject textos;

    private Lectura() {}

    public static Component texto(String clave) { return Component.translatable(FRASE + clave); }

    public static String voz(String clave) { return clave.substring(clave.lastIndexOf('.') + 1); }

    public static Component quien(String clave) { return voz(clave).equals("nadie") ? Component.empty() : Component.translatable(VOZ + voz(clave)); }

    /** El servidor no traduce, pero los textos van en el mismo archivo: basta con contar sus letras. */
    private static synchronized JsonObject textos() {
        if (textos != null) return textos;
        try (var r = new InputStreamReader(Lectura.class.getResourceAsStream("/assets/nueveabismos/lang/es_es.json"), StandardCharsets.UTF_8)) {
            return textos = JsonParser.parseReader(r).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static boolean existe(String clave) {
        return textos().has(FRASE + clave) && (voz(clave).equals("nadie") || textos().has(VOZ + voz(clave)));
    }

    /** Si está ese texto, sea de lo que sea. */
    public static boolean hay(String clave) { return textos().has(clave); }

    public static int ticks(String clave) {
        if (!existe(clave)) throw new IllegalArgumentException("falta el diálogo " + clave);
        return Mth.clamp(20 + Math.round(textos().get(FRASE + clave).getAsString().length() * 1.2F), 34, 160);
    }

    /** Lo que dura decirlas todas seguidas. */
    public static int ticks(String... claves) {
        int t = 0;
        for (String c : claves) t += ticks(c) + RESPIRO;
        return t;
    }

    /** Vista con esas frases, una tras otra. */
    public static Vista en(Vista v, int desde, String... claves) {
        for (String c : claves) {
            v = v.dice(desde, ticks(c), quien(c), texto(c));
            desde += ticks(c) + RESPIRO;
        }
        return v;
    }

    /** Toma con un plano que dura lo que sus frases, más una pausa al final. */
    public static Paso toma(Vista.Plano plano, int pausa, String... claves) {
        return Paso.toma(ticks(claves) + pausa).con(en(Vista.de(plano), Math.min(pausa / 2, 8), claves));
    }

    public static List<String> todas() {
        List<String> r = new ArrayList<>();
        for (String k : textos().keySet()) if (k.startsWith(FRASE)) r.add(k.substring(FRASE.length()));
        return r;
    }
}
