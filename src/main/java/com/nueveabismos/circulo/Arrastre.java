package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java arrastre sala»: tres bloques de hielo que hay que echar al canal para cruzarlo. Un golpe de David lanza uno, y no para hasta que topa con algo; Daniel lo frena
 * con la Segadora donde quiera. El que se queda pegado a un muro, sin sitio detrás para empujarlo, lo despega Daniel de un tirón.
 * Va por casillas de tres por tres. La sala, de 14 por 18, la prepara el adorno «canal»; detrás, «abrir tempanos puente_hielo».
 */
public final class Arrastre implements Ganchos.Accion {
    /** Casillas a cada lado, primera y última fila de tierra, filas de agua, lo que mide cada una y ticks por casilla. */
    static final int LADO = 4, FONDO = -3, ORILLA = 1, AGUA = 3, CASILLA = 3;
    public static final int PASO = 7, HUNDE = 16;
    /** Dónde empieza cada bloque y qué casillas estorban: columna y fila. */
    static final int[][] SALEN = {{-3, -2}, {3, -1}, {-2, 0}}, TOCONES = {{-2, -1}, {2, 0}, {-4, 1}, {4, -3}};
    private static final int ENTRE = 14;
    private static final double LEJOS = 40, TIRA = 11;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private static final class Bloque {
        int i, j, dx, dz, espera, hunde;
        Display hielo, preso;

        boolean va() { return dx != 0 || dz != 0; }
    }

    private final List<Bloque> bloques = new ArrayList<>();
    /** Los que ya hacen de puente. */
    private int puestos, reloj, tiron = -99;
    private Sala s;
    private boolean dado;

    @Override public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    // --- Para las pruebas
    public int puestos() { return puestos; }
    public int cuantos() { return bloques.size(); }
    public int[] casilla(int k) { return new int[] {bloques.get(k).i, bloques.get(k).j}; }
    public boolean va(int k) { return bloques.get(k).va(); }
    public static Vec3 centro(Circulo c, String sala, int i, int j) { return c.en(sala, i * CASILLA, 0, j * CASILLA); }

    private Vec3 centro(Circulo c, int i, int j) { return centro(c, s.id, i, j); }
    private static boolean tocon(int i, int j) {
        for (int[] t : TOCONES) if (t[0] == i && t[1] == j) return true;
        return false;
    }

    /** Ahí no cabe un bloque: muro, tocón, los dientes de la orilla, otro bloque o el final del puente. */
    private boolean tope(int i, int j) {
        if (Math.abs(i) > LADO || j < FONDO || tocon(i, j) || j > ORILLA && i != 0 || j > ORILLA + AGUA) return true;
        return bloques.stream().anyMatch(b -> b.hunde == 0 && b.i == i && b.j == j);
    }

    private boolean alguien(Circulo c, int i, int j) {
        Vec3 p = centro(c, i, j);
        return c.hermanos().stream().anyMatch(k -> Math.abs(k.getX() - p.x) < CASILLA / 2.0 + 0.3 && Math.abs(k.getZ() - p.z) < CASILLA / 2.0 + 0.3 && Math.abs(k.getY() - p.y) < 3);
    }

    /** Lo que choca de cada bloque; lo que se ve es una figura que se desliza. */
    private void macizo(Circulo c, int i, int j, boolean si) {
        BlockState b = (si ? Blocks.BARRIER : Blocks.AIR).defaultBlockState();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= CASILLA; y++) c.bloque(s.x + i * CASILLA + x, s.y + y, s.z + j * CASILLA + z, b);
    }

    private void sacar(Circulo c) {
        c.abrir("tempanos");
        for (int k = 0; k < SALEN.length; k++) {
            Bloque b = new Bloque();
            b.i = SALEN[k][0];
            b.j = SALEN[k][1];
            Vec3 p = centro(c, b.i, b.j);
            b.hielo = Gentio.figura(c, Registros.HIELO_CLARO.get().defaultBlockState(), p, 2.98F, PASO);
            b.preso = Gentio.figura(c, Registros.HELADO.get().de(Direction.NORTH, 3), p.add(0, 0.2, 0), 1.9F, PASO);
            bloques.add(b);
            macizo(c, b.i, b.j, true);
        }
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (reloj++ == 0) sacar(c);
        for (Bloque b : List.copyOf(bloques)) {
            if (b.hunde > 0) hundir(c, b);
            else if (b.va() && --b.espera <= 0) avanzar(c, b);
        }
        if (puestos >= AGUA) return true;
        ofrecer(c, todos);
        return false;
    }

    private void avanzar(Circulo c, Bloque b) {
        int i = b.i + b.dx, j = b.j + b.dz;
        if (tope(i, j) || alguien(c, i, j)) {
            parar(c, b);
            return;
        }
        macizo(c, b.i, b.j, false);
        b.i = i;
        b.j = j;
        b.espera = PASO;
        Vec3 p = centro(c, i, j);
        b.hielo.setPos(p);
        b.preso.setPos(p.add(0, 0.2, 0));
        Reglas.sonar(c, p, SoundEvents.GRINDSTONE_USE, 0.7F, 0.5F);
        c.mundo().sendParticles(ParticleTypes.CLOUD, p.x - b.dx, p.y + 0.1, p.z - b.dz, 5, 0.8, 0.05, 0.8, 0.01);
        // al agua, si todavía no hay otro debajo
        if (j > ORILLA + puestos) b.hunde = HUNDE + PASO;
        else macizo(c, i, j, true);
    }

    private void hundir(Circulo c, Bloque b) {
        b.hunde--;
        Vec3 p = centro(c, b.i, b.j);
        if (b.hunde == HUNDE) {
            b.hielo.setPos(p.add(0, -CASILLA, 0));
            b.preso.setPos(p.add(0, 0.2 - CASILLA, 0));
            Reglas.sonar(c, p, SoundEvents.GENERIC_SPLASH, 2, 0.5F);
            c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.2, p.z, 24, 1.6, 0.3, 1.6, 0.03);
        }
        if (b.hunde > 1) return;
        b.hielo.discard();
        b.preso.discard();
        bloques.remove(b);
        suelo(c, puestos, Registros.HIELO_FIRME.get().defaultBlockState());
        puestos++;
        Reglas.sonar(c, p, SoundEvents.GLASS_PLACE, 2, 0.5F);
    }

    private void suelo(Circulo c, int fila, BlockState b) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) c.bloque(s.x + x, s.y, s.z + (ORILLA + 1 + fila) * CASILLA + z, b);
    }

    private void parar(Circulo c, Bloque b) {
        b.dx = b.dz = 0;
        Vec3 p = centro(c, b.i, b.j);
        Reglas.sonar(c, p, SoundEvents.GLASS_HIT, 1.8F, 0.5F);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.HIELO_CLARO.get().defaultBlockState()), p.x, p.y + 0.4, p.z, 14, 1.4, 0.3, 1.4, 0.05);
    }

    // --- Lo que puede hacer cada uno ------------------------------------------------------------------

    /** Hacia dónde sale si le pegan desde ahí: al lado contrario. */
    private int[] desde(Circulo c, Bloque b, ServerPlayer j) {
        Vec3 p = centro(c, b.i, b.j).subtract(j.position());
        return Math.abs(p.x) > Math.abs(p.z) ? new int[] {Mth.sign(p.x), 0} : new int[] {0, Mth.sign(p.z)};
    }

    /** Solo se tira de uno que nadie puede empujar hacia ahí, porque detrás no hay sitio. */
    private boolean despega(Circulo c, Bloque b, ServerPlayer j) {
        int[] d = desde(c, b, j);
        return b.hunde == 0 && !b.va() && tope(b.i + d[0], b.j + d[1]) && !tope(b.i - d[0], b.j - d[1]) && b.j - d[1] <= ORILLA && centro(c, b.i, b.j).distanceTo(j.position()) < TIRA;
    }

    private void ofrecer(Circulo c, List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            Hermano h = Hermano.de(j);
            if (h == Hermano.CAMPANERO) {
                Bloque b = bloques.stream().filter(k -> k.hunde == 0 && !k.va()).min(Comparator.comparingDouble(k -> centro(c, k.i, k.j).distanceToSqr(j.position()))).orElse(null);
                c.dar(h, b == null ? null : new Faena(centro(c, b.i, b.j), 3.6F, Boton.GOLPE, texto("empuja"), true, q -> empujar(c, b, q)));
            } else if (h == Hermano.SEPULTURERO) {
                Bloque va = bloques.stream().filter(k -> k.hunde == 0 && k.va() && k.j <= ORILLA).findFirst().orElse(null);
                Bloque pegado = va != null ? null : bloques.stream().filter(k -> despega(c, k, j)).min(Comparator.comparingDouble(k -> centro(c, k.i, k.j).distanceToSqr(j.position()))).orElse(null);
                if (va != null) c.dar(h, new Faena(centro(c, va.i, va.j), (float) LEJOS, Boton.ACCION, texto("frena"), true, q -> frenar(c, va)));
                else c.dar(h, pegado == null ? null : new Faena(centro(c, pegado.i, pegado.j), (float) TIRA, Boton.ACCION, texto("despega"), true, q -> despegar(c, pegado, q)));
            }
        }
    }

    private static Component texto(String s) { return Component.translatable("faena.nueveabismos.regla.arrastre." + s); }

    private void empujar(Circulo c, Bloque b, ServerPlayer j) {
        if (b.va() || b.hunde > 0) return;
        int[] d = desde(c, b, j);
        Reglas.sonar(c, centro(c, b.i, b.j), SoundEvents.GLASS_HIT, 1.8F, 0.7F);
        if (tope(b.i + d[0], b.j + d[1])) {
            Reglas.decir(j, "regla.arrastre.tope");
            return;
        }
        b.dx = d[0];
        b.dz = d[1];
        b.espera = 1;
        dado = true;
    }

    private void frenar(Circulo c, Bloque b) { if (b.va() && b.hunde == 0) parar(c, b); }

    private void despegar(Circulo c, Bloque b, ServerPlayer j) {
        if (reloj - tiron < ENTRE || !despega(c, b, j)) return;
        int[] d = desde(c, b, j);
        if (alguien(c, b.i - d[0], b.j - d[1])) {
            Reglas.decir(j, "regla.arrastre.aparta");
            return;
        }
        tiron = reloj;
        b.dx = -d[0];
        b.dz = -d[1];
        avanzar(c, b);
        b.dx = b.dz = 0;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (h == Hermano.CAMPANERO) return dado ? "regla.arrastre.david" : "regla.arrastre";
        return bloques.stream().anyMatch(Bloque::va) ? "regla.arrastre.frena" : dado ? "regla.arrastre.daniel" : "regla.arrastre";
    }

    /** David, detrás del que toca, para llevarlo primero a la columna del medio y luego al agua; Daniel, a un lado. */
    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (h != Hermano.CAMPANERO) return c.en(s.id, 0, 0, -s.largo + 4);
        Bloque b = bloques.stream().filter(k -> k.hunde == 0).findFirst().orElse(null);
        if (b == null) return c.en(s.id, 3, 0, -s.largo + 4);
        int dx = -Integer.signum(b.i);
        return centro(c, b.i, b.j).add(-dx * 2.4, 0, dx == 0 ? -2.4 : 0);
    }

    @Override
    public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        for (Bloque b : bloques) {
            if (b.hunde == 0) macizo(c, b.i, b.j, false);
            b.hielo.discard();
            b.preso.discard();
        }
        bloques.clear();
        // el puente lo deja puesto «abrir»: si no se ha acabado, vuelve a ser agua
        for (int k = 0; k < puestos; k++) suelo(c, k, Blocks.AIR.defaultBlockState());
        if (puestos < AGUA) c.cerrar("tempanos");
        puestos = reloj = 0;
    }
}
