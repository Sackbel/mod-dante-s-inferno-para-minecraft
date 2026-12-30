package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/**
 * Una cosa que pasa o que hay que hacer. Una zona es una lista de ellas, y se hacen por orden.
 * {@code donde}: suelo de ese sitio, relativo al origen. {@code n}: veces, ticks o radio, según el tipo.
 */
record Orden(Tipo tipo, Nodo nodo, Sala sala, BlockPos donde, String nombre, List<String> claves, int n, Boton boton,
             List<Oleada> oleadas, List<Orden> sepulturero, List<Orden> campanero, Map<Hermano, String> pistas, Condicion si) {
    enum Tipo { TITULO, HABLAR, ESCUCHAR, PAUSA, LLEGAR, ABRIR, CERRAR, PUNTO, PELEA, TAREA, PISAR, TOCAR, PRENDER, TIRAR, DERRIBAR, CITA, JAVA, SEPARADOS, SALIDA }

    /** {@code donde}: null si se busca sitio al salir. */
    record Grupo(EntityType<? extends EnemigoAbismo> tipo, int cuantos, BlockPos donde, boolean sellado) {}
    record Oleada(boolean dura, List<Grupo> grupos) {}

    static final int RADIO_TAREA = 2, RADIO_SALIDA = 3;
    /** De una cita: empieza sola y cada hermano la ve desde donde está. */
    static final int APARTE = 2;

    static List<Orden> leer(Obra o, List<Nodo> nodos, Hermano solo) {
        List<Orden> r = new ArrayList<>();
        for (Nodo n : nodos) r.add(leer(o, n, solo));
        return r;
    }

    private static Orden leer(Obra o, Nodo n, Hermano solo) {
        Tipo t;
        try {
            t = Tipo.valueOf(n.clave().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw n.fallo("no se entiende «" + n.clave() + "» en una zona: " + Arrays.toString(Tipo.values()).toLowerCase(Locale.ROOT));
        }
        if (solo != null && (t == Tipo.PELEA || t == Tipo.CITA || t == Tipo.SEPARADOS || t == Tipo.SALIDA || t == Tipo.TITULO))
            throw n.fallo("«" + n.clave() + "» es cosa de los dos: no puede ir en la parte de uno");
        Map<Hermano, String> pistas = new EnumMap<>(Hermano.class);
        List<Nodo> resto = new ArrayList<>();
        Condicion si = Condicion.SIEMPRE;
        for (Nodo h : n.hijos()) {
            if (h.clave().equals("si")) {
                // de lo demás depende el camino: saltárselo podría dejarlos encerrados
                if (t != Tipo.HABLAR && t != Tipo.PELEA) throw h.fallo("solo «hablar» y «pelea» pueden llevar «si»");
                si = Condicion.leer(h);
                continue;
            }
            if (!h.clave().equals("pista")) {
                resto.add(h);
                continue;
            }
            Hermano de = h.largo() > 2 ? hermano(h, 1) : null;
            String clave = texto(h, "pista", h.palabra(de == null ? 1 : 2, "pista"));
            h.sinHijos().hasta(de == null ? 2 : 3);
            if (de == null) for (Hermano x : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) pistas.put(x, clave);
            else pistas.put(de, clave);
        }
        if (t != Tipo.PELEA && t != Tipo.SEPARADOS && !resto.isEmpty()) throw resto.get(0).fallo("«" + n.clave() + "» solo lleva «pista» debajo");
        Sala sala = null;
        BlockPos donde = null;
        String nombre = null;
        List<String> claves = List.of();
        int num = 0;
        Boton boton = null;
        List<Oleada> oleadas = List.of();
        List<Orden> a = List.of(), b = List.of();
        switch (t) {
            case TITULO -> {
                nombre = texto(n, "nivel", n.palabra(1, "título"));
                texto(n, "nivel", nombre + ".sub");
                n.hasta(2);
            }
            case HABLAR -> {
                claves = n.desde(1);
                n.palabra(1, "frase");
                for (String c : claves) if (!Lectura.existe(c)) throw n.fallo("no existe el diálogo «" + c + "», o no se sabe quién lo dice");
            }
            case ESCUCHAR -> n.hasta(1);
            case PAUSA -> {
                num = n.numero(1, "ticks");
                n.hasta(2);
            }
            // llegar sala [x z radio]
            case LLEGAR -> {
                sala = o.sala(n, 1);
                if (n.largo() > 2) {
                    donde = suelo(o, sala, n, 2);
                    num = n.numero(4, "radio");
                }
                n.hasta(5);
            }
            case ABRIR, CERRAR -> {
                claves = n.desde(1);
                n.palabra(1, "puerta");
                for (String c : claves) Obra.buscar(o.puertas, n, c, "la puerta");
            }
            case PUNTO -> {
                sala = o.sala(n, 1);
                donde = suelo(o, sala, n, 2);
                num = n.numero(4, "giro", 0);
                n.hasta(5);
            }
            case PELEA -> {
                sala = o.sala(n, 1);
                n.hasta(2);
                oleadas = new ArrayList<>();
                claves = new ArrayList<>();
                for (Nodo h : resto) {
                    if (h.clave().equals("java")) {
                        Ganchos.accion(h, h.palabra(1, "nombre"));
                        h.sinHijos();
                        claves.add(String.join(" ", h.desde(1)));
                    } else if (h.clave().equals("oleada")) oleadas.add(oleada(o, sala, h.sinHijos()));
                    else throw h.fallo("en una pelea van «oleada», «java» y «pista»");
                }
                if (oleadas.isEmpty()) throw n.fallo("una pelea sin oleadas");
            }
            // tarea boton sala x z texto veces
            case TAREA -> {
                try {
                    boton = Boton.valueOf(n.palabra(1, "botón").toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) { throw n.fallo("no hay botón «" + n.palabras().get(1) + "»: accion, golpe, guardia o salto"); }
                sala = o.sala(n, 2);
                donde = suelo(o, sala, n, 3);
                nombre = texto(n, "faena", n.palabra(5, "texto"));
                num = n.numero(6, "veces");
                n.hasta(7);
                if (num < 1) throw n.fallo("al menos una vez");
            }
            case PISAR -> {
                claves = n.desde(1);
                n.palabra(1, "losa");
                for (String c : claves) Obra.buscar(o.losas, n, c, "la losa");
                if (claves.size() > (solo == null ? 2 : 1)) throw n.fallo("no hay hermanos para tantas losas a la vez");
            }
            // tocar campana [mientras losa] [tiende puente ticks]
            case TOCAR -> {
                nombre = n.palabra(1, "campana");
                Obra.buscar(o.campanas, n, nombre, "la campana");
                String losa = despues(n, "mientras"), puente = despues(n, "tiende");
                if (losa != null) Obra.buscar(o.losas, n, losa, "la losa");
                if (losa != null && solo != null) throw n.fallo("hacen falta los dos: uno en la losa y otro en la campana");
                if (puente != null) {
                    if (Obra.buscar(o.puertas, n, puente, "el puente").tipo != Puerta.Tipo.PUENTE) throw n.fallo("«" + puente + "» no es un puente");
                    num = n.numero(n.palabras().indexOf("tiende") + 2, "ticks");
                }
                claves = Arrays.asList(losa, puente);
                n.hasta(2 + (losa == null ? 0 : 2) + (puente == null ? 0 : 3));
            }
            case PRENDER -> {
                nombre = n.palabra(1, "brasero o zarza");
                n.hasta(2);
                if (!o.braseros.containsKey(nombre) && Obra.buscar(o.puertas, n, nombre, "el brasero o la zarza").tipo != Puerta.Tipo.ZARZA) throw n.fallo("«" + nombre + "» no arde");
            }
            case TIRAR -> {
                nombre = n.palabra(1, "palanca");
                n.hasta(2);
                Obra.buscar(o.palancas, n, nombre, "la palanca");
                if (solo == Hermano.CAMPANERO) throw n.fallo("solo la Segadora tira de las palancas");
            }
            // derribar columna-o-muro
            case DERRIBAR -> {
                nombre = n.palabra(1, "columna o muro");
                n.hasta(2);
                Puerta p = Obra.buscar(o.puertas, n, nombre, "la columna o el muro");
                if (!p.seDerriba()) throw n.fallo("«" + nombre + "» no se puede derribar");
                if (solo == Hermano.SEPULTURERO) throw n.fallo("solo el Badajo derriba");
                if (solo != null && p.columna != null && p.columna.argolla != null) throw n.fallo("con argolla hacen falta los dos");
            }
            // cita escena sala x z [sola|aparte]
            case CITA -> {
                nombre = n.palabra(1, "escena");
                Ganchos.escena(n, nombre);
                sala = o.sala(n, 2);
                donde = suelo(o, sala, n, 3);
                num = n.tiene("sola") ? 1 : n.tiene("aparte") ? APARTE : 0;
                n.hasta(num == 0 ? 5 : 6);
            }
            case JAVA -> {
                nombre = n.palabra(1, "nombre");
                Ganchos.accion(n, nombre);
                claves = n.desde(2);
            }
            case SEPARADOS -> {
                for (Nodo h : resto) {
                    Hermano de = hermano(h, 0);
                    h.hasta(1);
                    if (de == Hermano.SEPULTURERO) a = leer(o, h.hijos(), de);
                    else b = leer(o, h.hijos(), de);
                }
                if (a.isEmpty() || b.isEmpty()) throw n.fallo("separados, los dos tienen que tener algo que hacer");
            }
            case SALIDA -> {
                sala = o.sala(n, 1);
                donde = suelo(o, sala, n, 2);
                n.hasta(4);
            }
        }
        return new Orden(t, n, sala, donde, nombre, claves, num, boton, oleadas, a, b, pistas, si);
    }

    private static String despues(Nodo n, String palabra) {
        int i = n.palabras().indexOf(palabra);
        return i <= 0 ? null : n.palabra(i + 1, "lo que va tras «" + palabra + "»");
    }

    static Hermano hermano(Nodo n, int i) {
        return switch (n.palabras().get(i)) {
            case "sepulturero" -> Hermano.SEPULTURERO;
            case "campanero" -> Hermano.CAMPANERO;
            default -> throw n.fallo("aquí va «sepulturero» o «campanero», no «" + n.palabras().get(i) + "»");
        };
    }

    static String texto(Nodo n, String clase, String clave) {
        if (!Lectura.hay(clase + ".nueveabismos." + clave)) throw n.fallo("falta el texto «" + clase + "." + clave + "»");
        return clave;
    }

    /** Donde se pisa en ese sitio de la sala, aunque haya una tarima o un hoyo. */
    static BlockPos suelo(Obra o, Sala s, Nodo n, int i) {
        int x = s.x + n.numero(i, "x"), z = s.z + n.numero(i + 1, "z");
        if (!s.dentro(x, z)) throw n.fallo("ese sitio queda fuera de «" + s.id + "»");
        // de abajo arriba, y con sitio para la cabeza: del techo pueden colgar vigas y telas
        for (int y = s.bajo() + 1; y <= s.y + Math.max(4, s.muro) - 2; y++) {
            double a = Lienzo.alto(o.lienzo.en(x, y, z));
            if (a > 0 && a <= 1 && Lienzo.alto(o.lienzo.en(x, y + 1, z)) == 0 && Lienzo.alto(o.lienzo.en(x, y + 2, z)) == 0) return new BlockPos(x, y + 1, z);
        }
        throw n.fallo("ahí no hay suelo");
    }

    /** «oleada [dura] olvidado*3 lapidario@4,-2» */
    private static Oleada oleada(Obra o, Sala s, Nodo n) {
        boolean dura = n.palabra(1, "enemigo").equals("dura");
        List<Grupo> g = new ArrayList<>();
        for (String w : n.desde(dura ? 2 : 1)) {
            try {
                g.add(grupo(s, w));
            } catch (IllegalArgumentException e) {
                throw n.fallo(e.getMessage());
            }
        }
        if (g.isEmpty()) throw n.fallo("una oleada sin enemigos");
        if (s.claros.size() < 20) throw n.fallo("en «" + s.id + "» no queda suelo despejado para pelear");
        return new Oleada(dura, g);
    }

    /** «olvidado», «olvidado*3», «olvidado!*2» u «olvidado@4,-2» */
    static Grupo grupo(Sala s, String w) {
        var m = java.util.regex.Pattern.compile("([a-z_]+)(!)?(?:\\*(\\d+))?(?:@(-?\\d+),(-?\\d+))?").matcher(w);
        if (!m.matches()) throw new IllegalArgumentException("no se entiende «" + w + "»: olvidado, olvidado*3, olvidado!*2 u olvidado@4,-2");
        ResourceLocation id = com.nueveabismos.NueveAbismos.id(m.group(1));
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id) || !enemigo(id)) throw new IllegalArgumentException("no hay ningún enemigo «" + m.group(1) + "»");
        BlockPos donde = null;
        if (m.group(4) != null) {
            int x = s.x + Integer.parseInt(m.group(4)), z = s.z + Integer.parseInt(m.group(5));
            if (!s.claros.contains(BlockPos.asLong(x, s.y + 1, z))) throw new IllegalArgumentException("«" + w + "» no tiene sitio ahí");
            donde = new BlockPos(x, s.y + 1, z);
        }
        @SuppressWarnings("unchecked") var tipo = (EntityType<? extends EnemigoAbismo>) BuiltInRegistries.ENTITY_TYPE.get(id);
        return new Grupo(tipo, m.group(3) == null ? 1 : Integer.parseInt(m.group(3)), donde, m.group(2) != null);
    }

    /** Sus atributos dicen si es de los nuestros sin tener que crear uno. */
    private static boolean enemigo(ResourceLocation id) { return Registros.esEnemigo(BuiltInRegistries.ENTITY_TYPE.get(id)); }
}
