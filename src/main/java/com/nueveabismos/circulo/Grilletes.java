package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java grilletes sala poste valla [poste valla]...»: los hermanos van encadenados. No pueden separarse más de lo que da la cadena, y con ella tumban los postes: uno
 * por cada lado, tirantes, y a aguantar los tirones. Cada poste es una columna «serrada» que cae hacia la valla y la abre. Detrás, «abrir» con todos.
 * Sin datos, en una pelea: solo la cadena.
 */
public final class Grilletes implements Ganchos.Accion {
    /** Lo que da de sí, lo que hay que abrirla para que tire, y ticks que aguanta cada poste. */
    public static final double LARGO = 8, TIRANTE = 5.4;
    public static final int[] AGUANTA = {60, 90, 120};
    /** Cada cuánto da un tirón el poste, y lo que dura. */
    private static final int CADA = 34, TIRON = 9, CAE = 27;
    private static final float FUERZA = 0.055F;
    /** Lo que el poste estorba a la cadena, y lo lejos que alcanza a tirar de quien se pasa: más allá, es que se ha caído al vacío. */
    private static final double GRUESO = 1.9, PERDIDO = 20;

    private final List<String> postes = new ArrayList<>(), vallas = new ArrayList<>();
    private Sala s;
    private int van, reloj, cayendo = -1;
    private double fuerza;
    private boolean abraza, tensa;

    @Override
    public void empezar(Circulo c, List<String> d) {
        if (d.isEmpty()) return;
        s = c.obra().salas.get(d.get(0));
        for (int i = 1; i + 1 < d.size(); i += 2) {
            postes.add(d.get(i));
            vallas.add(d.get(i + 1));
        }
        if (postes.size() > AGUANTA.length) throw new IllegalArgumentException("como mucho, " + AGUANTA.length + " postes");
    }

    // --- Para las pruebas
    public int van() { return van; }
    public double fuerza() { return fuerza; }
    public boolean tensa() { return tensa; }
    public Vec3 poste(Circulo c, int i) { return Vec3.atBottomCenterOf(c.origen().offset(c.obra().puertas.get(postes.get(i)).columna.base)); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (cayendo >= 0 && ++cayendo == CAE) c.abrir(vallas.get(van));
        if (cayendo > CAE + 10) {
            cayendo = -1;
            van++;
            fuerza = 0;
        }
        if (!postes.isEmpty() && van >= postes.size()) return true;
        abraza = tensa = false;
        if (todos.size() < 2) return false;
        ServerPlayer a = todos.get(0), b = todos.get(1);
        Vec3 v = b.position().subtract(a.position()).multiply(1, 0, 1);
        double lejos = v.length();
        boolean enPie = !Caidos.caido(a) && !Caidos.caido(b);
        if (lejos > LARGO && lejos < PERDIDO && enPie) {
            float f = (float) Math.min(0.3, 0.06 + (lejos - LARGO) * 0.12);
            Vec3 u = v.scale(f / lejos);
            Paquetes.enviar(a, new Paquetes.Empuje((float) u.x, (float) u.z));
            Paquetes.enviar(b, new Paquetes.Empuje((float) -u.x, (float) -u.z));
            if (reloj % 8 == 0) Reglas.sonar(c, a.position().add(v.scale(0.5)), SoundEvents.CHAIN_HIT, 1.2F, 0.7F);
        }
        if (cayendo < 0 && enPie && !postes.isEmpty()) tirar(c, a, b, v, lejos);
        if (reloj % 5 == 0) Efecto.sobre(a, Efecto.Clase.HILO, tensa || lejos > LARGO - 0.3 ? 5 : 4, b.getId(), 12);
        if (reloj % 14 == 0 && lejos > 1 && lejos < PERDIDO) Reglas.sonar(c, a.position(), SoundEvents.CHAIN_STEP, 0.4F, 0.8F);
        return false;
    }

    private void tirar(Circulo c, ServerPlayer a, ServerPlayer b, Vec3 v, double lejos) {
        Vec3 p = poste(c, van), q = p.subtract(a.position());
        double t = lejos < 0.1 ? 0 : (q.x * v.x + q.z * v.z) / (lejos * lejos);
        abraza = t > 0.15 && t < 0.85 && q.subtract(v.scale(t)).horizontalDistance() < GRUESO && Math.abs(a.getY() - p.y) < 3 && Math.abs(b.getY() - p.y) < 3;
        tensa = abraza && lejos >= TIRANTE && lejos < PERDIDO;
        if (!tensa) {
            fuerza = Math.max(0, fuerza - 0.5);
            return;
        }
        fuerza++;
        // el poste no cede sin más: tira de los dos hacia sí
        if (reloj % CADA < TIRON) for (ServerPlayer j : List.of(a, b)) {
            Vec3 u = p.subtract(j.position()).multiply(1, 0, 1).normalize().scale(FUERZA);
            Paquetes.enviar(j, new Paquetes.Empuje((float) u.x, (float) u.z));
        }
        if (reloj % CADA == 0 || reloj % 9 == 0) {
            boolean golpe = reloj % CADA == 0;
            Reglas.sonar(c, p, golpe ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.CHAIN_HIT, 1.4F, (golpe ? 0.5F : 0.6F) + 0.4F * (float) (fuerza / AGUANTA[van]));
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_WOOD.defaultBlockState()), p.x, p.y + 1.1, p.z, golpe ? 18 : 6, 1.1, 0.2, 1.1, 0.05);
        }
        if (fuerza < AGUANTA[van]) return;
        cayendo = 0;
        Reglas.sonar(c, p, SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
        c.derribar(postes.get(van), () -> {});
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (postes.isEmpty()) return null;
        return cayendo >= 0 ? "regla.grilletes.cae" : tensa ? "regla.grilletes.aguanta" : abraza ? "regla.grilletes.tira" : "regla.grilletes";
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (postes.isEmpty() || van >= postes.size()) return null;
        return poste(c, van).add(h == Hermano.SEPULTURERO ? 3.4 : -3.4, 0, -0.4);
    }

    @Override
    public void acabar(Circulo c) {
        for (ServerPlayer j : c.hermanos()) Efecto.sobre(j, Efecto.Clase.HILO, 0, 0, 0);
        if (van >= postes.size()) return;
        // a medias, vuelve a estar todo en pie
        for (String p : postes) if (c.abierta(p)) c.cerrar(p);
        for (String p : vallas) if (c.abierta(p)) c.cerrar(p);
    }
}
