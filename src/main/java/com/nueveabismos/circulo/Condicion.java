package com.nueveabismos.circulo;

import com.nueveabismos.juego.Progreso;
import java.util.List;

/**
 * Lo que tiene que haber pasado antes: «si decisión opción [opción]», «si visto escena», o «si vinculo 57», a partir de ahí, y con
 * menos delante, como mucho.
 */
record Condicion(String que, List<String> valores) {
    static final Condicion SIEMPRE = new Condicion("", List.of());

    static Condicion leer(Nodo n) {
        n.sinHijos().palabra(2, "con qué se compara");
        Condicion c = new Condicion(n.palabra(1, "decisión"), n.desde(2));
        if (c.que.equals("vinculo")) {
            n.numero(2, "vínculo");
            n.hasta(3);
        }
        return c;
    }

    boolean vale(Progreso p) {
        return switch (que) {
            case "" -> true;
            case "visto" -> valores.stream().allMatch(p::vista);
            case "vinculo" -> {
                int v = Integer.parseInt(valores.get(0));
                yield v < 0 ? p.vinculo() <= -v : p.vinculo() >= v;
            }
            // sin decidir todavía, no vale ninguna
            default -> p.decision(que) != null && valores.contains(p.decision(que));
        };
    }
}
