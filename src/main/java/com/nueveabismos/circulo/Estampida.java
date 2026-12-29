package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java estampida sala x z campana desde x,z x,z! ...»: una huida por ese camino (medido desde la sala {@code desde}) con una multitud de Furiosos detrás,
 * delante y a los lados: se levantan los que había de adorno. No se acaban nunca. En los puntos con «!» el paso está atrancado y hay que apartarlo a empujones,
 * uno mientras el otro lo cubre o los dos a la vez. Al llegar atan entre los dos la campana, y cuando el campanero la toca se hunden todos.
 */
public final class Estampida implements Ganchos.Accion {
    /** Vivos a la vez: solo aquí se pasa del tope de las peleas, porque son ligeros y caen de dos golpes. */
    public static final int TOPE = 24;
    public static final int CADA = 7, EMPUJONES = 10, NUDOS = 4;
    /** Los que dan almas: huir da lo que una pelea, y quedarse a matar no da más. */
    public static final int CON_ALMAS = 24;
    private static final int ARRANCAN = 50, OLA = 60, ENTRE_TOQUES = 5, ANCHO = 9;
    private static final double DETRAS = 11, DELANTE = 15, REZAGADO = 30, CERCA = 5.5, RADIO_TRABA = 3.4, RAPIDEZ = 3.2;
    private static final float VIDA = 0.4F;

    private record Traba(double s, Vec3 donde, List<BlockPos> bloques) {}

    private Ruta ruta;
    private Vec3 meta;
    private BlockPos campana;
    private final List<Traba> trabas = new ArrayList<>();
    private final List<Furioso> horda = new ArrayList<>();
    /** Los de adorno a los lados del camino, y los que ya se han levantado. */
    private final Map<BlockPos, BlockState> quietos = new LinkedHashMap<>(), levantados = new LinkedHashMap<>();
    private final Map<Hermano, Integer> nudos = new EnumMap<>(Hermano.class), ultimo = new EnumMap<>(Hermano.class);
    private int reloj, traba, empujones, salidos, ola = -1;
    private double punto;
    private boolean atada, ganada;

    @Override
    public void empezar(Circulo c, List<String> d) {
        Obra o = c.obra();
        meta = c.en(d.get(0), Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        campana = o.campanas.get(d.get(3));
        Sala desde = c.sala(d.get(4));
        List<double[]> puntos = new ArrayList<>();
        List<Integer> atrancados = new ArrayList<>();
        for (String s : d.subList(5, d.size())) {
            if (s.endsWith("!")) atrancados.add(puntos.size());
            String[] p = s.replace("!", "").split(",");
            puntos.add(new double[] {desde.x + 0.5 + Double.parseDouble(p[0]), desde.z + 0.5 + Double.parseDouble(p[1])});
        }
        ruta = new Ruta(o, desde, puntos);
        for (int i : atrancados) atrancar(c, ruta.andado(i));
        for (double s = 0; s < ruta.largo(); s++) {
            double[] p = ruta.en(s, 0);
            for (int x = -ANCHO; x <= ANCHO; x++) for (int y = -1; y <= 6; y++) {
                BlockPos q = new BlockPos(Mth.floor(p[0]) + x, desde.y + y, Mth.floor(p[1]));
                BlockState b = o.lienzo.en(q.getX(), q.getY(), q.getZ());
                if (b.is(Registros.FURIOSO.get())) quietos.put(q, b);
            }
        }
        // los que seguían riñendo por el camino son los primeros
        for (Furioso f : c.adoptar(Furioso.class)) {
            f.renir(null);
            f.enfurecer(2);
            f.enHorda(VIDA, salidos++ < CON_ALMAS);
            horda.add(f);
        }
        for (ServerPlayer j : c.hermanos()) {
            Reglas.sonar(c, j.position(), SoundEvents.BELL_RESONATE, 2, 0.5F);
            Reglas.sonar(c, j.position(), SoundEvents.WARDEN_ROAR, 1.6F, 0.6F);
        }
    }

    /** Lo que sobró de alguna casa, de lado a lado de la calle y más alto de lo que se salta. */
    private void atrancar(Circulo c, double s) {
        double[] p = ruta.en(s, 0);
        int x = Mth.floor(p[0]), z = Mth.floor(p[1]);
        Integer y = ruta.pie(x, z);
        if (y == null) throw new IllegalStateException("estampida: no se puede atrancar en " + x + " " + z);
        List<BlockPos> l = new ArrayList<>();
        for (int lado = -1; lado <= 1; lado += 2) for (int k = lado < 0 ? 1 : 0; k <= 6; k++) {
            int px = x + lado * k;
            if (Lienzo.alto(c.obra().lienzo.en(px, y, z)) > 0) break;
            for (int a = 0; a < 3; a++) if (c.obra().lienzo.en(px, y + a, z).isAir()) l.add(new BlockPos(px, y + a, z));
        }
        for (BlockPos q : l) c.bloque(q.getX(), q.getY(), q.getZ(), switch (Tema.azar(q.getX(), q.getY(), q.getZ(), 377, 6)) {
            case 0, 1 -> Registros.CAJONES.get().defaultBlockState();
            case 2 -> Registros.ATAUDES.get().defaultBlockState();
            case 3 -> Blocks.BARREL.defaultBlockState();
            case 4 -> Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState();
            default -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
        });
        // se empuja desde el lado por el que se llega
        Vec3 pie = ruta.pisar(s - 1.6);
        trabas.add(new Traba(s, pie.add(Vec3.atLowerCornerOf(c.origen())), l));
    }

    public List<Furioso> horda() { return horda; }
    public int trabas() { return trabas.size(); }
    public int apartadas() { return traba; }
    public boolean atada() { return atada; }
    public int quietos() { return quietos.size(); }
    /** Los bloques que atrancan el paso ahora. */
    public List<BlockPos> atranca() { return traba < trabas.size() ? trabas.get(traba).bloques : List.of(); }

    private double andado(Circulo c, ServerPlayer j) { return ruta.donde(j.getX() - c.origen().getX(), j.getZ() - c.origen().getZ()); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        horda.removeIf(f -> !f.isAlive() || f.isRemoved());
        if (ola >= 0) return hundir(c, todos);
        double menos = Double.MAX_VALUE, mas = 0;
        for (ServerPlayer j : todos) {
            double s = andado(c, j);
            menos = Math.min(menos, s);
            mas = Math.max(mas, s);
        }
        if (reloj == 1 || menos > punto + 15) {
            // quien se caiga o se desconecte vuelve a donde van, no al principio
            punto = menos;
            Vec3 p = ruta.pisar(punto);
            if (p != null && reloj > 1) c.puntoEn(p.add(Vec3.atLowerCornerOf(c.origen())), ruta.giro(punto));
        }
        double atras = menos;
        horda.removeIf(f -> {
            double s = ruta.donde(f.getX() - c.origen().getX(), f.getZ() - c.origen().getZ());
            boolean si = s < atras - REZAGADO || todos.stream().allMatch(j -> j.distanceTo(f) > REZAGADO + 10);
            if (si) f.discard();
            return si;
        });
        if (reloj > ARRANCAN && reloj % CADA == 0 && horda.size() < TOPE) sacar(c, todos, menos, mas);
        // saben adónde van aunque no los vean
        if (reloj % 10 == 0) for (Furioso f : horda) if (f.getTarget() == null) todos.stream().filter(f::canAttack).min(java.util.Comparator.comparingDouble(f::distanceToSqr)).ifPresent(f::setTarget);
        if (reloj % 30 == 0) for (ServerPlayer j : todos) {
            Reglas.sonar(c, j.position(), SoundEvents.WARDEN_HEARTBEAT, 1.6F, 1);
            if (reloj % 120 == 0) Reglas.sonar(c, j.position(), SoundEvents.DROWNED_AMBIENT_WATER, 2, 0.5F);
        }
        faenas(c);
        return false;
    }

    /** Uno más: casi siempre por detrás; delante, solo donde ya se puede pasar. */
    private void sacar(Circulo c, List<ServerPlayer> todos, double menos, double mas) {
        var azar = c.azar();
        double tope = traba < trabas.size() ? trabas.get(traba).s - 2 : ruta.largo() - 4;
        for (int vez = 0; vez < 8; vez++) {
            boolean delante = azar.nextInt(5) < 2;
            double s = delante ? mas + DELANTE + azar.nextDouble() * 5 : menos - DETRAS - azar.nextDouble() * 5;
            // al principio no hay nada detrás, y al final nada delante
            if (s < 0) s = mas + DELANTE;
            if (s > tope) s = menos - DETRAS;
            if (s < 0) continue;
            double[] p = ruta.en(s, azar.nextDouble() * 4.4 - 2.2);
            Integer y = ruta.pie(p[0], p[1]);
            Vec3 medio = ruta.pisar(s);
            // ni encima de los restos ni de una tapia
            if (y == null || medio == null || Math.abs(y - medio.y) > 1) continue;
            Vec3 v = new Vec3(Mth.floor(p[0]) + 0.5, y, Mth.floor(p[1]) + 0.5).add(Vec3.atLowerCornerOf(c.origen()));
            if (todos.stream().anyMatch(j -> j.position().distanceTo(v) < CERCA)) continue;
            levantar(c, BlockPos.containing(p[0], y, p[1]));
            Furioso f = Registros.AHOGADO.get().create(c.mundo());
            f.ajustar(c.progreso().dificultad());
            f.enHorda(VIDA, salidos++ < CON_ALMAS);
            f.moveTo(v.x, v.y, v.z, ruta.giro(s) + (delante ? 180 : 0), 0);
            f.setPersistenceRequired();
            c.mundo().addFreshEntity(f);
            f.surgir();
            horda.add(f);
            return;
        }
    }

    /** El de adorno que haya más cerca deja su sitio: es el que sale. */
    private void levantar(Circulo c, BlockPos cerca) {
        BlockPos q = quietos.keySet().stream().filter(b -> b.distSqr(cerca) < ANCHO * ANCHO).min(java.util.Comparator.comparingDouble(b -> b.distSqr(cerca))).orElse(null);
        if (q != null) quitar(c, q);
    }

    private void quitar(Circulo c, BlockPos q) {
        levantados.put(q, quietos.remove(q));
        c.bloque(q.getX(), q.getY(), q.getZ(), Blocks.AIR.defaultBlockState());
        Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, Vec3.atBottomCenterOf(c.origen().offset(q)), 0.8F);
    }

    private boolean seguido(Hermano h) {
        Integer u = ultimo.get(h);
        if (u != null && reloj - u < ENTRE_TOQUES) return true;
        ultimo.put(h, reloj);
        return false;
    }

    private void faenas(Circulo c) {
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) {
            if (c.faena(h) != null) continue;
            if (traba < trabas.size()) c.dar(h, new Faena(trabas.get(traba).donde, (float) RADIO_TRABA, Boton.ACCION, Component.translatable("faena.nueveabismos.quinto.traba"), true, j -> empujar(c, h)));
            else if (nudos.getOrDefault(h, 0) < NUDOS) c.dar(h, new Faena(meta, Orden.RADIO_TAREA, Boton.ACCION, Component.translatable("faena.nueveabismos.quinto.atar"), true, j -> atar(c, h)));
        }
    }

    private void empujar(Circulo c, Hermano h) {
        if (traba >= trabas.size() || seguido(h)) return;
        Traba t = trabas.get(traba);
        BlockPos q = t.bloques.get(c.azar().nextInt(t.bloques.size()));
        polvo(c, q, 6);
        Reglas.sonar(c, t.donde, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.9F, 0.6F + 0.06F * empujones);
        if (++empujones < EMPUJONES) return;
        empujones = 0;
        traba++;
        for (BlockPos b : t.bloques) {
            c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.AIR.defaultBlockState());
            polvo(c, b, 5);
        }
        Reglas.sonar(c, t.donde, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6F, 0.6F);
        soltar(c);
    }

    private static void polvo(Circulo c, BlockPos q, int cuanto) {
        Vec3 v = Vec3.atCenterOf(c.origen().offset(q));
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), v.x, v.y, v.z, cuanto, 0.4, 0.4, 0.4, 0.15);
    }

    private void atar(Circulo c, Hermano h) {
        if (seguido(h)) return;
        int n = nudos.merge(h, 1, Integer::sum);
        Reglas.sonar(c, meta, SoundEvents.CHAIN_PLACE, 1.2F, 0.7F + 0.12F * n);
        if (n < NUDOS) return;
        c.dar(h, null);
        atada = nudos.size() > 1 && nudos.values().stream().allMatch(k -> k >= NUDOS);
    }

    private static void soltar(Circulo c) { for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.dar(h, null); }

    @Override
    public void campana(Circulo c, BlockPos p) {
        if (!atada || ola >= 0 || !p.equals(campana)) return;
        ola = 0;
        ganada = true;
        Vec3 v = Vec3.atBottomCenterOf(c.origen().offset(p));
        Efecto.en(c.mundo(), Efecto.Clase.CAMPANADA, v, 16);
        for (ServerPlayer j : c.hermanos()) {
            Reglas.sonar(c, j.position(), SoundEvents.BELL_BLOCK, 3, 0.5F);
            Reglas.sonar(c, j.position(), SoundEvents.BELL_RESONATE, 3, 0.5F);
        }
    }

    /** El tañido sale de la torre calle abajo, y por donde pasa no queda nadie. */
    private boolean hundir(Circulo c, List<ServerPlayer> todos) {
        double hasta = ++ola * RAPIDEZ;
        Vec3 v = Vec3.atBottomCenterOf(campana);
        ServerPlayer quien = todos.isEmpty() ? null : todos.get(0);
        for (Furioso f : horda) {
            if (f.position().subtract(Vec3.atLowerCornerOf(c.origen())).distanceTo(v) > hasta && ola < OLA) continue;
            Efecto.sobre(f, Efecto.Clase.SALPICADURA, 1.2F);
            // el que aún estaba saliendo no llega a salir
            if (f.surgiendo() || quien == null) f.discard();
            else f.vencer(quien);
        }
        for (BlockPos q : List.copyOf(quietos.keySet())) if (Math.sqrt(q.distToCenterSqr(v)) <= hasta || ola >= OLA) quitar(c, q);
        return ola >= OLA;
    }

    @Override public BlockPos toca(Circulo c) { return atada && ola < 0 ? campana : null; }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (ola >= 0) return null;
        if (traba < trabas.size()) return empujones > 0 ? "regla.estampida.empuja" : null;
        if (atada) return h == Hermano.CAMPANERO ? "regla.estampida.toca" : "regla.estampida.cubre";
        return nudos.getOrDefault(h, 0) >= NUDOS ? "regla.estampida.espera" : "quinto.atar";
    }

    @Override
    public void acabar(Circulo c) {
        soltar(c);
        horda.forEach(Furioso::discard);
        horda.clear();
        if (ganada) return;
        levantados.forEach((q, b) -> c.bloque(q.getX(), q.getY(), q.getZ(), b));
        for (int i = traba; i < trabas.size(); i++) for (BlockPos b : trabas.get(i).bloques) c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.AIR.defaultBlockState());
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return traba < trabas.size() ? trabas.get(traba).donde : meta; }
}
