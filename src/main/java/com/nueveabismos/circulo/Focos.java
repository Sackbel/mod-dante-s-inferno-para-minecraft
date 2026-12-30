package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java focos sala decorado decorado...»: un foco para cada hermano, que solo anda mientras los dos están dentro del suyo. En cada acto se levanta un decorado y
 * los focos hacen otro camino; en el último, cada uno solo ve el de su hermano y se tienen que guiar. Quien se sale mucho rato, repite el tramo.
 * Los decorados los levanta un adorno con {@link Obra#decorado}; al acabar quedan todos recogidos.
 */
public final class Focos implements Ganchos.Accion {
    /** Lo que abarca un foco, los ticks que se perdona estar fuera, los del cambio de decorado, y hasta que uno ve también el suyo. */
    public static final float RADIO = 2.4F;
    public static final int PERDONA = 60, CAMBIO = 50, PACIENCIA = 500;
    private static final double PRISA = 0.085;
    private static final int CADA = 4;
    /** Un camino por acto: x y z del de Daniel y del de David, por tramos que duran lo mismo para los dos. */
    private static final double[][][] CAMINOS = {
            {{6, -4, -6, -4}, {6, 6, -6, 6}, {12, 9, -12, 9}, {4, 11, -4, 11}},
            {{4, 11, -4, 11}, {-5, 6, 5, 6}, {-12, 8, 12, 8}, {-7, -5, 7, -5}, {0, 4, 13, 2}},
            {{0, 4, 13, 2}, {10, 9, 4, -4}, {3, 11, -8, 0}, {-9, 6, -3, 11}, {-3, 9, 3, 9}}};

    private Sala s;
    private List<String> actos;
    private int reloj, acto, tramo, cambio = CAMBIO, fuera, repes, lento;
    private double va;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        actos = d.subList(1, d.size());
        if (actos.size() != CAMINOS.length) throw new IllegalArgumentException("los focos piden " + CAMINOS.length + " decorados");
    }

    // --- Para las pruebas
    public int acto() { return acto; }
    public int tramo() { return tramo; }
    public int repes() { return repes; }
    public boolean cambiando() { return cambio > 0; }
    /** En el último, cada uno solo ve el del otro, hasta que lleva mucho perdido. */
    public boolean ve(Hermano quien, Hermano de) { return quien != de || acto < CAMINOS.length - 1 || lento > PACIENCIA; }

    private double[] punto(int i) { return CAMINOS[acto][i]; }
    private double largo() {
        double[] a = punto(tramo), b = punto(tramo + 1);
        return Math.max(Math.hypot(b[0] - a[0], b[1] - a[1]), Math.hypot(b[2] - a[2], b[3] - a[3]));
    }

    public Vec3 foco(Circulo c, Hermano h) {
        int k = h == Hermano.SEPULTURERO ? 0 : 2;
        double[] a = punto(tramo), b = tramo + 1 < CAMINOS[acto].length ? punto(tramo + 1) : a;
        double t = a == b ? 0 : Math.min(1, va / largo()), x = a[k] + (b[k] - a[k]) * t, z = a[k + 1] + (b[k + 1] - a[k + 1]) * t;
        // sobre el tablado, un bloque más alto
        int px = (int) Math.floor(s.x + 0.5 + x), pz = (int) Math.floor(s.z + 0.5 + z);
        return c.en(s.id, x, Lienzo.alto(c.obra().lienzo.en(px, s.y + 1, pz)) == 1 ? 1 : 0, z);
    }

    private static boolean dentro(ServerPlayer j, Vec3 p) { return j.position().subtract(p).horizontalDistance() <= RADIO && !Caidos.caido(j); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (acto >= CAMINOS.length) return true;
        if (cambio > 0) {
            if (--cambio == CAMBIO / 2) {
                actos.forEach(c::cerrar);
                c.abrir(actos.get(acto));
            }
            return false;
        }
        boolean ambos = todos.size() >= 2 && todos.stream().allMatch(j -> dentro(j, foco(c, Hermano.de(j))));
        if (reloj % CADA == 0) for (ServerPlayer j : todos) for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) {
            boolean lleno = todos.stream().anyMatch(o -> Hermano.de(o) == h && dentro(o, foco(c, h)));
            mandar(c, j, h, ve(Hermano.de(j), h) ? 24 : 0, lleno);
        }
        if (!ambos) {
            lento++;
            // la primera vez hay que llegar hasta él: no corre prisa
            if ((va > 0 || tramo > 0) && todos.size() >= 2 && ++fuera >= PERDONA) {
                fuera = 0;
                repes++;
                if (va == 0) tramo--;
                va = 0;
                Reglas.sonar(c, c.en(s.id, 0, 1, 0), SoundEvents.VILLAGER_NO, 2, 0.7F);
                for (ServerPlayer j : todos) Reglas.decir(j, "regla.focos.mal");
            }
            return false;
        }
        fuera = 0;
        lento = Math.max(0, lento - 4);
        va += PRISA;
        if (va < largo()) return false;
        va = 0;
        tramo++;
        Reglas.sonar(c, c.en(s.id, 0, 1, 0), SoundEvents.NOTE_BLOCK_HARP.value(), 1.6F, 0.7F + tramo * 0.15F);
        if (tramo + 1 < CAMINOS[acto].length) return false;
        for (ServerPlayer j : todos) for (Hermano h : Hermano.values()) if (h != Hermano.NINGUNO) mandar(c, j, h, 0, false);
        Reglas.sonar(c, c.en(s.id, 0, 1, 0), SoundEvents.PLAYER_LEVELUP, 1.2F, 0.6F);
        acto++;
        tramo = lento = 0;
        cambio = CAMBIO;
        if (acto == CAMINOS.length) actos.forEach(c::cerrar);
        return false;
    }

    private void mandar(Circulo c, ServerPlayer j, Hermano h, int ticks, boolean lleno) {
        Vec3 p = foco(c, h);
        Paquetes.enviar(j, new Efecto(Efecto.Clase.FOCO, h == Hermano.SEPULTURERO ? 1 : 2, (float) p.x, (float) p.y + 0.1F, (float) p.z, lleno ? 1 : 0, RADIO, ticks));
    }

    @Override public String aviso(Circulo c, Hermano h) {
        if (cambio > 0 || acto >= CAMINOS.length) return "regla.focos.cambio";
        return ve(h, h) ? h == Hermano.SEPULTURERO ? "regla.focos.daniel" : "regla.focos.david" : "regla.focos.guia";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return acto >= CAMINOS.length || cambio > 0 ? null : foco(c, h); }

    @Override public void acabar(Circulo c) {
        // acabado el último acto ya están apagados
        if (acto < CAMINOS.length) for (ServerPlayer j : c.hermanos()) for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) mandar(c, j, h, 0, false);
    }
}
