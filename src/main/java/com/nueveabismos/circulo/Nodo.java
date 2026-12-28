package com.nueveabismos.circulo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Una línea de un archivo de círculo y las que lleva debajo, más metidas hacia dentro. Lo que sigue a «#» es un comentario. */
public record Nodo(String archivo, int linea, List<String> palabras, List<Nodo> hijos) {
    /** Fallo en un archivo: siempre dice dónde. */
    public static final class Fallo extends RuntimeException {
        Fallo(String donde, String que) { super(donde + ": " + que); }
    }

    public Fallo fallo(String que) { return new Fallo(archivo + ":" + linea, que); }

    public static List<Nodo> leer(String archivo, String texto) {
        List<Nodo> raices = new ArrayList<>();
        Deque<Nodo> abiertos = new ArrayDeque<>();
        Deque<Integer> margenes = new ArrayDeque<>();
        int n = 0;
        for (String l : texto.split("\n", -1)) {
            n++;
            int c = l.indexOf('#');
            if (c >= 0) l = l.substring(0, c);
            if (l.isBlank()) continue;
            if (l.indexOf('\t') >= 0) throw new Fallo(archivo + ":" + n, "hay un tabulador: solo espacios");
            int margen = l.length() - l.stripLeading().length();
            while (!margenes.isEmpty() && margenes.peek() >= margen) {
                margenes.pop();
                abiertos.pop();
            }
            Nodo nodo = new Nodo(archivo, n, List.of(l.strip().split("\\s+")), new ArrayList<>());
            if (abiertos.isEmpty() && margen > 0) throw nodo.fallo("esta línea no cuelga de ninguna");
            (abiertos.isEmpty() ? raices : abiertos.peek().hijos).add(nodo);
            abiertos.push(nodo);
            margenes.push(margen);
        }
        return raices;
    }

    public String clave() { return palabras.get(0); }
    public int largo() { return palabras.size(); }

    public String palabra(int i, String que) {
        if (i >= palabras.size()) throw fallo("a «" + clave() + "» le falta " + que);
        return palabras.get(i);
    }

    public int numero(int i, String que) {
        String s = palabra(i, que);
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) { throw fallo(que + " debe ser un número entero, no «" + s + "»"); }
    }

    public int numero(int i, String que, int siFalta) { return i < palabras.size() ? numero(i, que) : siFalta; }

    public boolean tiene(String palabra) { return palabras.indexOf(palabra) > 0; }

    /** El número que sigue a esa palabra, en cualquier sitio de la línea. */
    public int tras(String palabra, int siFalta) {
        int i = palabras.indexOf(palabra);
        return i <= 0 ? siFalta : numero(i + 1, palabra);
    }

    public List<String> desde(int i) { return palabras.subList(Math.min(i, palabras.size()), palabras.size()); }

    /** Todo lo que haya de sobra es casi siempre una errata. */
    public void hasta(int palabras) { if (largo() > palabras) throw fallo("sobra «" + this.palabras.get(palabras) + "»"); }
    public Nodo sinHijos() {
        if (!hijos.isEmpty()) throw hijos.get(0).fallo("«" + clave() + "» no lleva nada debajo");
        return this;
    }
}
