package com.nueveabismos.circulo;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** De un punto de control al siguiente. */
final class Zona {
    /** Conversación que salta al pasar los dos cerca, sin parar a nadie. */
    record Charla(BlockPos donde, int radio, List<String> frases, List<Condicion> si) {}
    /** Quien va con ellos, y la escena desde la que lo hace. */
    record Compania(com.nueveabismos.entidad.Vecino.Quien quien, String desde) {}

    final Nodo nodo;
    final String id;
    final BlockPos punto;
    final int giro;
    /** Si a estas alturas ya deben llevar su segunda arma. */
    final boolean segundas;
    /** Daniel ya lleva el Farol, aunque su hermano no tenga aún su segunda arma. */
    boolean farol;
    final com.nueveabismos.juego.Ambiente ambiente;
    final List<Orden> ordenes;
    final List<Charla> charlas = new ArrayList<>();

    Compania compania;
    /** La sala que va en marcha durante toda la zona, o null. */
    Sala viaje;

    private Zona(Nodo nodo, BlockPos punto, int giro, boolean segundas, com.nueveabismos.juego.Ambiente ambiente, List<Orden> ordenes) {
        this.ambiente = ambiente;
        this.nodo = nodo;
        id = nodo.palabra(1, "nombre");
        this.punto = punto;
        this.giro = giro;
        this.segundas = segundas;
        this.ordenes = ordenes;
    }

    /** «zona nombre [segundas|farol]»; lo primero de debajo es siempre su punto de control. */
    static Zona leer(Obra o, Nodo n) {
        n.hasta(n.tiene("segundas") || n.tiene("farol") ? 3 : 2);
        List<Nodo> pasos = new ArrayList<>(n.hijos()), charlas = pasos.stream().filter(h -> h.clave().equals("charla")).toList();
        pasos.removeAll(charlas);
        var ambiente = o.ambiente;
        for (Nodo h : List.copyOf(pasos)) if (h.clave().equals("ambiente")) {
            ambiente = Obra.ambiente(h);
            pasos.remove(h);
        }
        Sala viaje = null;
        for (Nodo h : List.copyOf(pasos)) if (h.clave().equals("viaje")) {
            // viaje sala
            h.sinHijos().hasta(2);
            viaje = o.sala(h, 1);
            pasos.remove(h);
        }
        Compania compania = null;
        for (Nodo h : List.copyOf(pasos)) if (h.clave().equals("compania")) {
            // compania quien escena
            h.sinHijos().hasta(3);
            try {
                compania = new Compania(com.nueveabismos.entidad.Vecino.Quien.valueOf(h.palabra(1, "quién").toUpperCase(java.util.Locale.ROOT)), h.palabra(2, "desde qué escena"));
            } catch (IllegalArgumentException e) { throw h.fallo("no hay ningún vecino «" + h.palabras().get(1) + "»"); }
            pasos.remove(h);
        }
        List<Orden> l = Orden.leer(o, pasos, null);
        if (l.size() < 2 || l.get(0).tipo() != Orden.Tipo.PUNTO) throw n.fallo("una zona empieza por «punto» y sigue con lo que hay que hacer");
        Zona z = new Zona(n, l.get(0).donde(), l.get(0).n(), n.tiene("segundas"), ambiente, l.subList(1, l.size()));
        z.compania = compania;
        z.viaje = viaje;
        z.farol = n.tiene("farol");
        for (Nodo c : charlas) {
            // charla sala x z radio frases...
            Sala s = o.sala(c, 1);
            List<Condicion> si = new ArrayList<>();
            for (Nodo h : c.hijos()) {
                if (!h.clave().equals("si")) throw h.fallo("una charla solo lleva «si» debajo");
                si.add(Condicion.leer(h));
            }
            c.palabra(5, "frase");
            for (String f : c.desde(5)) if (!com.nueveabismos.escena.Lectura.existe(f)) throw c.fallo("no existe el diálogo «" + f + "»");
            z.charlas.add(new Charla(Orden.suelo(o, s, c, 2), c.numero(4, "radio"), c.desde(5), si));
        }
        return z;
    }
}
