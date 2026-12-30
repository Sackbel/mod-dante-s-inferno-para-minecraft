package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa la historia. «java publico sala»: una sala llena que solo mira a quien la entretiene. Un hermano actúa en su foco y el otro suelta a escondidas las
 * sogas de los lados. Repetir lo mismo aburre: hay que ir cambiando de golpe, salto, guardia y esquiva. Si se aburren, se vuelven hacia el que se cuela.
 * Luego se cambian los papeles, y al final saludan los dos a la vez.
 */
public final class Publico implements Ganchos.Accion {
    private enum Gesto { GOLPE, SALTO, GUARDIA, ESQUIVA }

    /** Tirones de cada soga y ticks entre uno y otro; lo que gusta algo nuevo y algo repetido; lo que se tolera entre los dos saludos. */
    public static final int TIRONES = 6, ENTRE = 9, NUEVO = 22, REPETIDO = 4, JUNTOS = 16, ESPERA = 12;
    /** Por debajo empiezan a volverse. */
    public static final int ABURRE = 45;
    private static final double GASTA = 0.42, FUERA = 1.3, TIRON = 2;
    private static final float FOCO = 3, DANO = 4;
    private static final int[] TABLAS = {0, 13};
    /** Las sogas de cada acto, para el que se cuela. */
    static final int[][][] SOGAS = {{{20, -4}, {-20, -16}}, {{-20, -4}, {20, -16}}};
    /** Las filas en las que se ponen de pie. */
    static final int[] FILAS = {-12, -4, 4}, SITIOS = {6, 9, 12, 15};
    private static final int VUELVE = 4;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private record Uno(Display d, Vec3 en) {}

    private final List<Uno> todos = new ArrayList<>();
    private final Map<Hermano, Gesto> hizo = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Integer> desde = new EnumMap<>(Hermano.class), saludo = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Double> alto = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Movimiento> movia = new EnumMap<>(Hermano.class);
    private Sala s;
    private int reloj, acto, soga, tirones, ultimo = -99, pillados;
    private double gusto = 100;
    private boolean sale;

    @Override
    public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    // --- Para las pruebas
    public int acto() { return acto; }
    public int soga() { return soga; }
    public int tirones() { return tirones; }
    public double gusto() { return gusto; }
    public int pillados() { return pillados; }
    public int cuantos() { return todos.size(); }
    public Hermano actor() { return acto == 0 ? Hermano.SEPULTURERO : acto == 1 ? Hermano.CAMPANERO : null; }
    public Vec3 tablas(Circulo c) { return c.en(s.id, TABLAS[0], 0, TABLAS[1]); }
    public Vec3 cabo(Circulo c) { return c.en(s.id, SOGAS[acto][soga][0], 0, SOGAS[acto][soga][1]); }
    private Vec3 marca(Circulo c, Hermano h) { return c.en(s.id, h == Hermano.SEPULTURERO ? -3 : 3, 0, TABLAS[1]); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> dos) {
        if (reloj++ == 0) llenar(c, dos);
        if (acto > SOGAS.length) return true;
        ServerPlayer actua = null, cuela = null;
        for (ServerPlayer j : dos) if (Hermano.de(j) == actor()) actua = j; else cuela = j;
        if (reloj % 5 == 0) mirar(c, dos, actua, cuela);
        if (dos.size() < 2) return false;
        if (acto == SOGAS.length) return saludar(c, dos);
        if (reloj % 4 == 0) for (ServerPlayer j : dos) foco(c, j, tablas(c), actor(), sale && dentro(c, actua), 24);
        Gesto g = gesto(actua);
        boolean esta = dentro(c, actua);
        // hasta que no sale a escena no hay prisa
        if (!sale) {
            if (!esta) return false;
            sale = true;
            ofrecer(c);
        }
        gusto -= esta ? GASTA : FUERA;
        if (esta && g != null) {
            boolean nuevo = g != hizo.put(actor(), g);
            gusto = Math.min(100, gusto + (nuevo ? NUEVO : REPETIDO));
            if (nuevo) {
                Reglas.sonar(c, c.en(s.id, 0, 1, -4), SoundEvents.VILLAGER_YES, 1.6F, 0.7F + c.azar().nextFloat() * 0.5F);
                Vec3 p = actua.position();
                c.mundo().sendParticles(ParticleTypes.CHERRY_LEAVES, p.x, p.y + 3, p.z, 6, 1.5, 0.4, 1.5, 0);
            }
        }
        if (gusto <= 0) pillar(c, dos, cuela);
        return false;
    }

    /** A oscuras, y de pronto está llena. */
    private void llenar(Circulo c, List<ServerPlayer> dos) {
        for (ServerPlayer j : dos) Efecto.de(j, Efecto.Clase.NEGRO, j.position(), 0, 0, 30);
        for (int z : FILAS) for (int x : SITIOS) for (int l = -1; l <= 1; l += 2) {
            Vec3 p = c.en(s.id, l * x, 0, z + 1);
            Display d = Gentio.figura(c, Registros.COMEDIANTE.get().de(Direction.NORTH, Math.floorMod(x + z / 4 + (l > 0 ? 1 : 0), 4)), p, 1.05F, 5);
            com.nueveabismos.juego.Atrezo.alumbrar(d, 11);
            todos.add(new Uno(d, p));
        }
        Reglas.sonar(c, c.en(s.id, 0, 2, 0), SoundEvents.WOOL_PLACE, 3, 0.5F);
        Reglas.sonar(c, c.en(s.id, 0, 2, 0), SoundEvents.VILLAGER_AMBIENT, 3, 0.5F);
    }

    /** Todos miran al que actúa; según se aburren, se van volviendo hacia el otro. */
    private void mirar(Circulo c, List<ServerPlayer> dos, ServerPlayer actua, ServerPlayer cuela) {
        double vueltos = sale && gusto < ABURRE ? (ABURRE - gusto) / ABURRE : 0;
        for (int i = 0; i < todos.size(); i++) {
            Uno u = todos.get(i);
            boolean harto = Math.floorMod(i * 7, todos.size()) < vueltos * todos.size();
            ServerPlayer a = harto ? cuela : actua;
            Vec3 p = a == null || !harto && !dentro(c, a) ? tablas(c) : a.position();
            // el modelo mira a -z
            u.d.setYRot((float) Math.toDegrees(Math.atan2(p.z - u.en.z, p.x - u.en.x)) + 90);
        }
    }

    private boolean dentro(Circulo c, ServerPlayer j) { return j != null && !Caidos.caido(j) && j.position().subtract(tablas(c)).horizontalDistance() <= FOCO; }

    private static void foco(Circulo c, ServerPlayer j, Vec3 p, Hermano de, boolean lleno, int ticks) {
        Paquetes.enviar(j, new Efecto(Efecto.Clase.FOCO, de == Hermano.SEPULTURERO ? 1 : 2, (float) p.x, (float) p.y + 0.1F, (float) p.z, lleno ? 1 : 0, FOCO, ticks));
    }

    /** Lo que empieza a hacer en este tick, si es algo que se vea desde las butacas. */
    private Gesto gesto(ServerPlayer j) {
        Hermano h = Hermano.de(j);
        Movimiento m = Combate.movimiento(j), antes = movia.put(h, m);
        double y = j.getY(), previo = alto.getOrDefault(h, y);
        alto.put(h, y);
        Gesto g = null;
        if (m != antes && m == Movimiento.BLOQUEO) g = Gesto.GUARDIA;
        else if (m != antes && (m == Movimiento.ESQUIVA || m == Movimiento.PASO)) g = Gesto.ESQUIVA;
        else if (m != antes && m != Movimiento.NINGUNO && m != Movimiento.CARGANDO && m != Movimiento.PARRY) g = Gesto.GOLPE;
        else if (y > previo + 0.15 && !j.onGround()) g = Gesto.SALTO;
        if (g == null || reloj - desde.getOrDefault(h, -99) < ESPERA) return null;
        desde.put(h, reloj);
        return g;
    }

    private void ofrecer(Circulo c) {
        Hermano h = actor() == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO;
        c.dar(h, new Faena(cabo(c), 2.6F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.publico"), true, j -> tirar(c)));
    }

    private void tirar(Circulo c) {
        if (acto >= SOGAS.length || !sale || reloj - ultimo < ENTRE) return;
        ultimo = reloj;
        // cada tirón cruje
        gusto = Math.max(1, gusto - TIRON);
        Vec3 p = cabo(c);
        Reglas.sonar(c, p, SoundEvents.LEASH_KNOT_BREAK, 1.4F, 0.6F + tirones * 0.08F);
        if (++tirones < TIRONES) return;
        tirones = 0;
        Reglas.sonar(c, p, SoundEvents.WOOL_BREAK, 2, 0.6F);
        c.mundo().sendParticles(ParticleTypes.POOF, p.x, p.y + 1, p.z, 16, 0.6, 1, 0.6, 0.02);
        for (Hermano h : DOS) c.dar(h, null);
        if (++soga < SOGAS[acto].length) {
            ofrecer(c);
            return;
        }
        soga = 0;
        acto++;
        sale = false;
        gusto = 100;
        for (ServerPlayer j : c.hermanos()) {
            foco(c, j, tablas(c), Hermano.SEPULTURERO, false, 0);
            foco(c, j, tablas(c), Hermano.CAMPANERO, false, 0);
            Reglas.decir(j, acto == SOGAS.length ? "regla.publico.fin" : "regla.publico.cambio");
        }
        Reglas.sonar(c, tablas(c), SoundEvents.PLAYER_LEVELUP, 1.4F, 0.8F);
        if (acto == SOGAS.length) for (Hermano h : DOS) c.dar(h, new Faena(marca(c, h), 2.2F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.publico.saludo"), true, j -> {
            saludo.put(h, reloj);
            Reglas.sonar(c, j.position(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.8F);
        }));
    }

    /** Los dos a la vez: uno solo no vale, por mucho que se incline. */
    private boolean saludar(Circulo c, List<ServerPlayer> dos) {
        if (reloj % 4 == 0) for (ServerPlayer j : dos) for (Hermano h : DOS) foco(c, j, marca(c, h), h, reloj - saludo.getOrDefault(h, -99) < JUNTOS, 24);
        if (saludo.size() < 2 || DOS.stream().anyMatch(h -> reloj - saludo.get(h) > JUNTOS)) return false;
        acto++;
        for (Hermano h : DOS) c.dar(h, null);
        for (ServerPlayer j : dos) Efecto.de(j, Efecto.Clase.NEGRO, j.position(), 0, 0, 24);
        Reglas.sonar(c, tablas(c), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 2, 0.7F);
        Reglas.sonar(c, c.en(s.id, 0, 2, 0), SoundEvents.VILLAGER_CELEBRATE, 3, 0.7F);
        return true;
    }

    private void pillar(Circulo c, List<ServerPlayer> dos, ServerPlayer cuela) {
        pillados++;
        tirones = 0;
        gusto = 80;
        hizo.clear();
        Tren.herir(c, cuela, DANO);
        Vec3 p = cuela.position();
        c.mundo().sendParticles(ParticleTypes.POOF, p.x, p.y + 1.4, p.z, 24, 0.5, 0.6, 0.5, 0.05);
        Reglas.sonar(c, p, SoundEvents.SLIME_BLOCK_BREAK, 1.8F, 0.7F);
        Reglas.sonar(c, c.en(s.id, 0, 2, 0), SoundEvents.WITCH_CELEBRATE, 3, 0.6F);
        for (ServerPlayer j : dos) Reglas.decir(j, j == cuela ? "regla.publico.visto" : "regla.publico.mal");
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (acto > SOGAS.length) return null;
        if (acto == SOGAS.length) return saludo.getOrDefault(h, -99) > reloj - JUNTOS ? "regla.publico.espera" : "regla.publico.saludo";
        if (h == actor()) return !sale ? "regla.publico.sal" : gusto < ABURRE ? "regla.publico.aburre" : "regla.publico.actua";
        return !sale ? "regla.publico.aguarda" : gusto < ABURRE ? "regla.publico.miran" : "regla.publico.cuela";
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (acto > SOGAS.length) return null;
        return acto == SOGAS.length ? marca(c, h) : h == actor() ? tablas(c) : sale ? cabo(c) : null;
    }

    @Override
    public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        for (ServerPlayer j : c.hermanos()) for (Hermano h : DOS) foco(c, j, tablas(c), h, false, 0);
        todos.forEach(u -> u.d.discard());
        todos.clear();
    }
}
