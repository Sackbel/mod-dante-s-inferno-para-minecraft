package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * «java contrapeso sala x z»: dos pasarelas que cuelgan de la misma soga, una por hermano. Si uno se adelanta demasiado, o van los dos por la misma, se vencen y
 * los devuelven al último descanso. Cada telón que corta una se levanta con el torno de la otra. Las levanta el adorno «pasarelas»; detrás, «abrir» con los telones.
 */
public final class Contrapeso implements Ganchos.Accion {
    /** Del centro de la sala al de cada pasarela, lo que mide a cada lado y dónde empieza y acaba lo que cuelga. */
    static final int LADO = 6, MITAD = 1, PUNTA = 19;
    /** Qué lado corta cada telón (1, hacia +x) y a qué altura del camino. */
    static final int[][] TELONES = {{1, -11}, {-1, -4}, {1, 5}, {-1, 12}};
    /** Donde se paran a respirar: a ellos se vuelve. */
    static final int[] DESCANSOS = {-20, -7, 2, 9};
    /** Bloques que puede sacarle uno al otro, ticks hasta que se vencen y tirones de cada torno. */
    public static final int MARGEN = 5, AGUANTA = 44, TIRONES = 4;
    private static final int ENTRE = 5;
    private static final float DANO = 3;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private Sala s;
    private Vec3 meta;
    private int reloj, vence, vuelcos, tirones, ultimo = -9;
    private final java.util.Map<Hermano, Integer> ofrecido = new java.util.EnumMap<>(Hermano.class);
    private final Display[] sacos = new Display[2];

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
    }

    static String telon(int i) { return "contrapeso_" + i; }
    public int vuelcos() { return vuelcos; }
    public boolean cruje() { return vence > 0; }
    /** El telón que toca, o 4 si ya no queda ninguno. */
    public int cual(Circulo c) {
        int i = 0;
        while (i < TELONES.length && c.abierta(telon(i))) i++;
        return i;
    }

    private Vec3 local(Circulo c, ServerPlayer j) { return j.position().subtract(c.en(s.id, 0, 0, 0)); }
    /** En qué pasarela está: 1, -1 o 0 si pisa firme. */
    private int pasarela(Circulo c, ServerPlayer j) {
        Vec3 p = local(c, j);
        return Math.abs(p.z) >= PUNTA || Math.abs(Math.abs(p.x) - LADO) > MITAD + 2 || Math.abs(p.y) > 6 ? 0 : p.x > 0 ? 1 : -1;
    }
    private double camino(Circulo c, ServerPlayer j) { return Math.clamp(local(c, j).z, -PUNTA, PUNTA); }
    /** Quien trabaja en ese telón es el que va por la otra. */
    public Vec3 torno(Circulo c, int i) { return c.en(s.id, -TELONES[i][0] * LADO, 0, TELONES[i][1] - 2); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (cual(c) == TELONES.length && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= 4)) return true;
        ofrecer(c, todos);
        if (todos.size() < 2) return false;
        ServerPlayer a = todos.get(0), b = todos.get(1);
        int pa = pasarela(c, a), pb = pasarela(c, b);
        double lleva = camino(c, a) - camino(c, b);
        boolean mal = (pa != 0 || pb != 0) && (Math.abs(lleva) > MARGEN || pa == pb) && todos.stream().noneMatch(Caidos::caido);
        vence = mal ? vence + 1 : Math.max(0, vence - 3);
        // se vence la de quien va delante; si van juntos, la suya
        int cae = pa == pb ? pa : lleva > 0 ? pa != 0 ? pa : -pb : pb != 0 ? pb : -pa;
        colgar(c, Math.max(camino(c, a), camino(c, b)), cae * vence / (double) AGUANTA);
        if (mal && vence % 8 == 1) {
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, 0, 0), cae * (0.25F + vence / (float) AGUANTA), 1, 14);
            Reglas.sonar(c, a.position().lerp(b.position(), 0.5), SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.6F, 0.5F + vence * 0.012F);
        }
        if (vence >= AGUANTA) volcar(c, todos, cae);
        return false;
    }

    private void volcar(Circulo c, List<ServerPlayer> todos, int lado) {
        vence = 0;
        vuelcos++;
        double atras = PUNTA;
        for (ServerPlayer j : todos) atras = Math.min(atras, camino(c, j));
        int z = DESCANSOS[0];
        for (int d : DESCANSOS) if (d <= atras) z = d;
        Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, 0, 0), lado * 1.6F, 1, 20);
        for (ServerPlayer j : todos) {
            Tren.herir(c, j, DANO);
            Vec3 p = c.en(s.id, lado(Hermano.de(j)) * LADO, 0, z);
            Efecto.de(j, Efecto.Clase.NEGRO, p, 0, 0, 16);
            j.teleportTo(c.mundo(), p.x, p.y, p.z, 0, 0);
            Reglas.decir(j, "regla.contrapeso.mal");
        }
        Reglas.sonar(c, c.en(s.id, 0, 0, z), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6F, 0.6F);
        for (Hermano h : DOS) c.puntoEn(h, c.en(s.id, lado(h) * LADO, 0, z), 0);
    }

    static int lado(Hermano h) { return h == Hermano.SEPULTURERO ? 1 : -1; }

    /** Cuando los dos han pasado un descanso, a él se vuelve; y el torno se ofrece a quien vaya por su lado. */
    private void ofrecer(Circulo c, List<ServerPlayer> todos) {
        int i = cual(c);
        if (reloj % 5 == 0 && todos.size() >= 2 && todos.stream().allMatch(j -> pasarela(c, j) != 0)) for (int d : DESCANSOS)
            if (todos.stream().allMatch(j -> Math.abs(camino(c, j) - d) < 1.5)) for (Hermano h : DOS) c.puntoEn(h, c.en(s.id, lado(h) * LADO, 0, d), 0);
        for (Hermano h : DOS) {
            ServerPlayer j = todos.stream().filter(o -> Hermano.de(o) == h).findFirst().orElse(null);
            int va = j == null ? 0 : pasarela(c, j);
            boolean suyo = i < TELONES.length && (va == 0 ? lado(h) : va) == -TELONES[i][0];
            // solo al cambiar: cada aviso es un mensaje
            if (java.util.Objects.equals(ofrecido.put(h, suyo ? i : -1), suyo ? i : -1)) continue;
            if (!suyo) c.dar(h, null);
            else c.dar(h, new Faena(torno(c, i), 2.2F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.contrapeso"), true, o -> tirar(c, i)));
        }
    }

    private void tirar(Circulo c, int i) {
        if (cual(c) != i || reloj - ultimo < ENTRE) return;
        ultimo = reloj;
        Reglas.sonar(c, torno(c, i), SoundEvents.CHAIN_PLACE, 1.4F, 0.6F + tirones * 0.1F);
        if (++tirones < TIRONES) return;
        tirones = 0;
        c.abrir(telon(i));
    }

    /** Dos sacos por delante de los hermanos: el que baja dice de qué lado se vence. */
    private void colgar(Circulo c, double z, double ladeo) {
        if (reloj % 4 != 1) return;
        for (int k = 0; k < 2; k++) {
            int l = k == 0 ? 1 : -1;
            Vec3 p = c.en(s.id, l * 2, 2.6 - l * ladeo * 2.2, Math.min(PUNTA, z + 6));
            if (sacos[k] == null || sacos[k].isRemoved()) sacos[k] = Gentio.figura(c, Registros.TRAMOYA.get().de(Direction.NORTH, 0), p, 1.2F, 4);
            else sacos[k].setPos(p);
        }
    }

    @Override public String aviso(Circulo c, Hermano h) {
        if (vence > 0) return "regla.contrapeso.cruje";
        if (cual(c) == TELONES.length) return "regla.contrapeso.fin";
        var f = c.faena(h);
        return f != null ? "regla.contrapeso.torno" : "regla.contrapeso";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) {
        int i = cual(c);
        return i == TELONES.length ? meta : c.en(s.id, lado(h) * LADO, 0, TELONES[i][1] - 2);
    }

    @Override public void acabar(Circulo c) {
        ofrecido.clear();
        for (Hermano h : DOS) c.dar(h, null);
        for (int k = 0; k < 2; k++) if (sacos[k] != null) {
            sacos[k].discard();
            sacos[k] = null;
        }
    }
}
