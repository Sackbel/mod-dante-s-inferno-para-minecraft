package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * «java guia sala x z sala x z [sala x z]... [filas]»: el Farol guía ánimas hasta un sello. Lo primero es el sello; lo demás, dónde espera cada una.
 * Siguen los pasos de la luz, más despacio que quien corre: si se queda atrás, se para, y al rato vuelve a su sitio. Con «filas», en la sala del sello
 * arde el suelo por turnos ({@link Filas}) y las llamas las espantan. Debajo va «abrir sello».
 */
public final class Guia implements Ganchos.Accion {
    public static final double LUZ = 7;
    /** Lo que espera a oscuras antes de volverse, y lo que tarda el sello en ceder. */
    public static final int SOLA = 120, CEDE = 30;
    private static final double PASO = 0.19, JUNTO = 2.2, LLEGA = 2.6;

    private static final class Anima {
        final Vec3 casa;
        Vec3 en;
        final ArrayDeque<Vec3> pasos = new ArrayDeque<>();
        boolean sigue, dentro;
        int sola;
        Display.BlockDisplay figura;

        Anima(Vec3 casa) { this.casa = en = casa; }
    }

    private final List<Anima> animas = new ArrayList<>();
    private Vec3 sello;
    private Filas filas;
    private int reloj, cede;

    @Override
    public void empezar(Circulo c, List<String> d) {
        int n = d.size() / 3;
        for (int i = 0; i < n; i++) {
            Vec3 p = c.en(d.get(i * 3), Double.parseDouble(d.get(i * 3 + 1)), 0, Double.parseDouble(d.get(i * 3 + 2)));
            if (i == 0) sello = p;
            else animas.add(new Anima(p));
        }
        if (d.get(d.size() - 1).equals("filas")) {
            filas = new Filas();
            filas.empezar(c, c.obra().salas.get(d.get(0)));
        }
        for (int i = 0; i < animas.size(); i++) sacar(c, animas.get(i), i);
    }

    // --- Para las pruebas
    public int cuantas() { return animas.size(); }
    public int dentro() { return (int) animas.stream().filter(a -> a.dentro).count(); }
    public boolean sigue(int i) { return animas.get(i).sigue; }
    public Vec3 donde(int i) { return animas.get(i).en; }
    public Vec3 casa(int i) { return animas.get(i).casa; }
    public Vec3 sello() { return sello; }
    public Filas filas() { return filas; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        // separados, solo se cuenta con el suyo; el fuego es de los dos
        if (filas != null) filas.tick(c, c.hermanos());
        List<Vec3> luces = new ArrayList<>();
        for (ServerPlayer j : todos) if (Arma.de(j) == Arma.FAROL && !Caidos.caido(j)) luces.add(j.position());
        for (FarolPuesto f : c.mundo().getEntitiesOfClass(FarolPuesto.class, new AABB(sello, sello).inflate(90))) luces.add(f.position());
        int cola = 0;
        for (Anima a : animas) {
            if (a.dentro) continue;
            Vec3 luz = null;
            for (Vec3 l : luces) if (Math.abs(l.y - a.en.y) < 5 && l.distanceTo(a.en) <= LUZ && (luz == null || l.distanceTo(a.en) < luz.distanceTo(a.en))) luz = l;
            boolean antes = a.sigue;
            a.sigue = luz != null;
            if (luz == null) esperar(c, a, antes);
            else seguir(c, a, luz, antes, JUNTO + 1.3 * cola++);
            if (filas != null && filas.quema(c, a.en)) {
                Reglas.sonar(c, a.en, SoundEvents.FIRE_EXTINGUISH, 1.2F, 1.2F);
                for (ServerPlayer j : c.hermanos()) Reglas.decir(j, "regla.guia.quemada");
                volver(c, a);
            } else if (a.sigue && a.en.distanceTo(sello) <= LLEGA) {
                a.dentro = true;
                a.figura.discard();
                Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, sello, 1);
                Reglas.sonar(c, sello, SoundEvents.BEACON_POWER_SELECT, 1.4F, 0.8F + 0.2F * dentro());
                continue;
            }
            a.figura.moveTo(a.en.x, a.en.y + 0.12 + 0.1 * Math.sin(reloj * 0.12 + a.casa.x), a.en.z, 0, 0);
            if (reloj % 6 == 0) c.mundo().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, a.en.x, a.en.y + 1.1, a.en.z, a.sigue ? 2 : 1, 0.25, 0.5, 0.25, 0.005);
            // a la que espera se la ve desde lejos
            if (!a.sigue && reloj % 10 == 0) c.mundo().sendParticles(ParticleTypes.END_ROD, a.en.x, a.en.y + 2.4, a.en.z, 2, 0.1, 0.8, 0.1, 0.01);
        }
        if (dentro() < animas.size()) {
            if (reloj % 12 == 0) c.mundo().sendParticles(ParticleTypes.ENCHANT, sello.x, sello.y + 1.6, sello.z, 10, 1.2, 0.8, 0.6, 0.2);
            return false;
        }
        if (cede++ == 0) Reglas.sonar(c, sello, SoundEvents.SOUL_ESCAPE.value(), 2, 0.6F);
        return cede >= CEDE;
    }

    private void seguir(Circulo c, Anima a, Vec3 luz, boolean antes, double junto) {
        a.sola = 0;
        if (!antes) {
            a.pasos.clear();
            Reglas.sonar(c, a.en, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1.2F, 0.7F);
        }
        if (a.pasos.isEmpty() || a.pasos.peekLast().distanceTo(luz) > 0.7) a.pasos.add(luz);
        if (luz.distanceTo(a.en) <= junto) return;
        double queda = PASO;
        while (queda > 0 && !a.pasos.isEmpty()) {
            Vec3 v = a.pasos.peek().subtract(a.en);
            double l = v.length();
            if (l <= queda) {
                a.en = a.pasos.poll();
                queda -= l;
            } else {
                a.en = a.en.add(v.scale(queda / l));
                queda = 0;
            }
        }
    }

    private void esperar(Circulo c, Anima a, boolean antes) {
        a.pasos.clear();
        if (a.en.distanceTo(a.casa) < 0.1) return;
        if (antes) Reglas.sonar(c, a.en, SoundEvents.ALLAY_HURT, 0.8F, 0.6F);
        if (++a.sola >= SOLA) volver(c, a);
    }

    private void volver(Circulo c, Anima a) {
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, a.en, 0.6F);
        a.en = a.casa;
        a.sigue = false;
        a.sola = 0;
        a.pasos.clear();
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, a.en, 0.6F);
    }

    private void sacar(Circulo c, Anima a, int i) {
        a.figura = figura(c, Registros.ANIMA.get().de(Direction.NORTH, i % 3), a.en, 0.9F);
    }

    /** Un bloque suelto, con luz propia, que se mueve sin tirones. */
    static Display.BlockDisplay figura(Circulo c, net.minecraft.world.level.block.state.BlockState que, Vec3 en, float talla) {
        Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(que));
        t.putInt("teleport_duration", 3);
        // luz propia: que se la distinga en lo más oscuro
        CompoundTag brillo = new CompoundTag();
        brillo.putInt("block", 15);
        brillo.putInt("sky", 15);
        t.put("brightness", brillo);
        t.putFloat("width", 2);
        t.putFloat("height", 3);
        forma.put("translation", Feretro.lista(-talla / 2, 0, -talla / 2));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(talla, talla, talla));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        d.load(d.saveWithoutId(new CompoundTag()).merge(t));
        d.moveTo(en.x, en.y, en.z, 0, 0);
        c.mundo().addFreshEntity(d);
        return d;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (dentro() == animas.size()) return null;
        if (h == Hermano.CAMPANERO) return filas == null ? "regla.guia.otro" : filas.ahogadas() ? "regla.filas.ahogadas" : filas.sirve() ? "regla.filas.otro" : "regla.filas.rearma";
        boolean sigue = false, sola = false;
        for (Anima a : animas) {
            sigue |= a.sigue && !a.dentro;
            sola |= a.sola > 0 && !a.dentro;
        }
        return sigue ? filas == null ? "regla.guia.sigue" : "regla.guia.fuego" : sola ? "regla.guia.sola" : "regla.guia";
    }

    @Override public void campana(Circulo c, BlockPos p) { if (filas != null) filas.campana(c, p); }
    @Override public BlockPos toca(Circulo c) { return filas == null ? null : filas.toca(c); }
    @Override public Arma empuna(Hermano h) { return h == Hermano.SEPULTURERO ? Arma.FAROL : null; }

    /** A por la que falte y, con ella detrás, unos pasos hacia el sello; con el fuego suelto, quieto. */
    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (h == Hermano.CAMPANERO) return null;
        for (Anima a : animas) if (!a.dentro) {
            if (filas != null && !filas.ahogadas()) return a.en;
            Vec3 v = sello.subtract(a.en);
            return !a.sigue || v.length() < 3 ? a.sigue ? sello : a.en : a.en.add(v.normalize().scale(3));
        }
        return sello;
    }

    @Override
    public void acabar(Circulo c) {
        for (Anima a : animas) if (a.figura != null) a.figura.discard();
        if (filas != null) filas.acabar(c);
    }
}
