package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * «java sigilo sala x z desde x z [x z]...»: llegar los dos a ese sitio pasando entre parejas de Furiosos que riñen (sus sitios, medidos desde la sala
 * {@code desde}). Mientras riñen solo notan a quien corre cerca o los roza. Cada tanto se callan todos a la vez y miran hacia donde empezó el camino: hay
 * que tener algo de por medio. A quien ven, van a por él, y el ruido trae a más. Si cada hermano golpea a uno de una pareja, caen los dos sin ruido.
 */
public final class Sigilo implements Ganchos.Accion {
    public static final int CALMA = 130, AVISO = 28, SILENCIO = 56, VENTANA = 30;
    /** Lo que tardan en verlo a uno del todo, y en olvidarlo; cada cuánto acude otra pareja al ruido. */
    public static final int TARDA = 24, OLVIDA = 50, ACUDEN = 170;
    public static final double VISTA = 18, VISTA_AGACHADO = 11;
    private static final double RADIO = 5, CARRERA = 7, PASO = 2.2, ROCE = 1.2, OIDO = 18, LEJOS = 40;
    private static final float CONO = 75;

    /** Dos que riñen, o lo que quede de ellos. */
    private static final class Pareja {
        final Furioso a, b;
        int ventana;
        Pareja(Furioso a, Furioso b) { this.a = a; this.b = b; }
        List<Furioso> dos() { return List.of(a, b); }
        boolean entera() { return a.isAlive() && b.isAlive() && !a.isRemoved() && !b.isRemoved(); }
        Set<Hermano> metidos() {
            Set<Hermano> m = EnumSet.noneOf(Hermano.class);
            m.addAll(a.metidos());
            m.addAll(b.metidos());
            return m;
        }
    }

    private Vec3 meta;
    private float mira;
    private final List<Pareja> parejas = new ArrayList<>();
    private final List<Furioso> sueltos = new ArrayList<>();
    private final Map<Hermano, Float> vistos = new EnumMap<>(Hermano.class);
    private int reloj, proximo = CALMA + 50, ruido;

    @Override
    public void empezar(Circulo c, List<String> d) {
        meta = c.en(d.get(0), Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        Sala desde = c.sala(d.get(3));
        List<double[]> sitios = new ArrayList<>();
        for (int i = 4; i + 1 < d.size(); i += 2) sitios.add(new double[] {desde.x + 0.5 + Double.parseDouble(d.get(i)), desde.z + 0.5 + Double.parseDouble(d.get(i + 1))});
        Ruta r = new Ruta(c.obra(), desde, sitios);
        // hacia el primero, que es por donde se llega
        mira = r.giro(r.largo() / 2) + 180;
        for (double[] s : sitios) {
            c.levantarEn(s[0], s[1]);
            Furioso a = uno(c, r, s[0], s[1]), b = uno(c, r, s[0] + 1, s[1]);
            a.renir(b);
            b.renir(a);
            parejas.add(new Pareja(a, b));
        }
    }

    private static Furioso uno(Circulo c, Ruta r, double x, double z) {
        Integer y = r.pie(x, z);
        if (y == null) throw new IllegalStateException("sigilo: no se cabe en " + x + " " + z);
        Furioso f = Registros.AHOGADO.get().create(c.mundo());
        f.ajustar(c.progreso().dificultad());
        f.moveTo(c.origen().getX() + x, c.origen().getY() + y, c.origen().getZ() + z, 0, 0);
        f.setPersistenceRequired();
        c.mundo().addFreshEntity(f);
        return f;
    }

    /** En silencio, mirando. */
    public boolean callados() { return reloj >= proximo + AVISO; }
    public boolean avisando() { return reloj >= proximo && !callados(); }
    public int parejas() { return parejas.size(); }
    public List<Furioso> pareja(int i) { return parejas.get(i).dos(); }
    public List<Furioso> sueltos() { return sueltos; }
    /** De 0 a 1, cuánto lo han visto ya. */
    public float visto(Hermano h) { return vistos.getOrDefault(h, 0F); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        turnos(c, todos);
        golpeados(todos);
        for (ServerPlayer j : todos) vigilar(c, j);
        sueltos.removeIf(f -> {
            if (f.isAlive() && todos.stream().allMatch(j -> j.distanceTo(f) > LEJOS)) f.discard();
            return !f.isAlive() || f.isRemoved();
        });
        if (sueltos.isEmpty()) ruido = 0;
        else if (++ruido >= ACUDEN) {
            ruido = 0;
            Furioso f = sueltos.get(0);
            parejas.stream().filter(p -> p.a.distanceTo(f) < OIDO).min(Comparator.comparingDouble(p -> p.a.distanceToSqr(f))).ifPresent(p -> soltar(p, null));
        }
        if (!sueltos.isEmpty() || todos.size() < 2 || !todos.stream().allMatch(j -> !Caidos.caido(j) && j.position().distanceTo(meta) <= RADIO)) return false;
        // los que quedan siguen a lo suyo hasta que alguien los necesite
        for (Pareja p : parejas) for (Furioso f : p.dos()) {
            f.otear(null);
            c.utileria(f);
        }
        parejas.clear();
        return true;
    }

    private void turnos(Circulo c, List<ServerPlayer> todos) {
        if (reloj == proximo) for (ServerPlayer j : todos) {
            Reglas.sonar(c, j.position(), SoundEvents.BELL_RESONATE, 1.4F, 0.5F);
            Reglas.sonar(c, j.position(), SoundEvents.WARDEN_NEARBY_CLOSE, 1.2F, 0.7F);
        }
        if (reloj == proximo + AVISO) for (Pareja p : parejas) for (Furioso f : p.dos()) f.otear(mira);
        if (reloj < proximo + AVISO + SILENCIO) return;
        for (Pareja p : parejas) for (Furioso f : p.dos()) f.otear(null);
        proximo = reloj + CALMA + c.azar().nextInt(40);
    }

    private void golpeados(List<ServerPlayer> todos) {
        for (Pareja p : List.copyOf(parejas)) {
            Set<Hermano> m = p.metidos();
            ServerPlayer quien = todos.stream().filter(j -> m.contains(Hermano.de(j))).findFirst().orElse(null);
            if (m.size() > 1) {
                parejas.remove(p);
                for (Furioso f : p.dos()) if (f.isAlive()) {
                    f.renir(null);
                    f.vencer(quien);
                }
                for (ServerPlayer j : todos) Reglas.decir(j, "regla.sigilo.limpio");
            } else if (!p.entera() || !m.isEmpty() && ++p.ventana > VENTANA) soltar(p, quien);
        }
    }

    /** Dejan la riña y van a por los hermanos. */
    private void soltar(Pareja p, ServerPlayer contra) {
        parejas.remove(p);
        for (Furioso f : p.dos()) {
            if (!f.isAlive() || f.isRemoved()) continue;
            f.otear(null);
            f.renir(null);
            f.enfurecer(2);
            if (contra != null && f.canAttack(contra)) f.setTarget(contra);
            sueltos.add(f);
        }
    }

    private void vigilar(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        float v = visto(h);
        Pareja quien = Caidos.caido(j) ? null : parejas.stream().filter(p -> p.dos().stream().anyMatch(f -> nota(f, j))).min(Comparator.comparingDouble(p -> p.a.distanceToSqr(j))).orElse(null);
        if (quien == null) {
            vistos.put(h, Math.max(0, v - 1F / OLVIDA));
            return;
        }
        v += (j.isShiftKeyDown() ? 0.6F : 1F) / TARDA;
        if (reloj % 6 == 0) {
            Efecto.sobre(quien.a, Efecto.Clase.LAZO, 0, j.getId(), 10);
            Reglas.sonar(c, j.position(), SoundEvents.WARDEN_HEARTBEAT, 1.4F, 0.8F + v * 0.6F);
        }
        if (v < 1) {
            vistos.put(h, v);
            return;
        }
        vistos.put(h, 0F);
        Reglas.sonar(c, quien.a.position(), SoundEvents.DROWNED_HURT_WATER, 2, 0.5F);
        soltar(quien, j);
    }

    /** Si ese se da cuenta de que hay alguien. */
    private boolean nota(Furioso f, ServerPlayer j) {
        double d = f.distanceTo(j);
        if (!callados()) return d < (j.isShiftKeyDown() ? ROCE : j.isSprinting() ? CARRERA : PASO);
        if (d > (j.isShiftKeyDown() ? VISTA_AGACHADO : VISTA)) return false;
        float hacia = Efecto.hacia(f.position(), j.position());
        return Math.abs(Mth.wrapDegrees(hacia - mira)) < CONO && f.hasLineOfSight(j);
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (!sueltos.isEmpty()) return "regla.sigilo.vistos";
        if (visto(h) > 0.15F) return "regla.sigilo.ojo";
        return callados() ? "regla.sigilo.quietos" : avisando() ? "regla.sigilo.callan" : null;
    }

    @Override
    public void acabar(Circulo c) {
        for (Pareja p : parejas) p.dos().forEach(Furioso::discard);
        sueltos.forEach(Furioso::discard);
        parejas.clear();
        sueltos.clear();
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
