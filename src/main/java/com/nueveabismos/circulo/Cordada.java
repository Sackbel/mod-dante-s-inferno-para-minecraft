package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java cordada sala»: subir tres paredes que nadie salta. Uno pone las manos y el otro sube; desde arriba, le tira la cadena y lo iza. Se turnan. A ratos baja el
 * viento de un aletazo y se lleva a quien no se cubra; caer solo cuesta volver a subir. Las paredes son del adorno «sima_ala»; detrás, «abrir peldanos».
 */
public final class Cordada implements Ganchos.Accion {
    /** Dónde empieza cada pared (z), dónde se sube (x), lo que mide cada una y a qué altura está el fondo. */
    static final int[] PARED = {4, 9, 14}, EQUIS = {-5, 5, -3};
    static final int SALTO = 4, FONDO = -12;
    /** Ticks que se aguantan las manos puestas, lo que se perdona entre los dos al izar, y el viento. */
    public static final int MANOS = 120, JUNTOS = 40, CALMA = 170, AVISO = 36, SOPLO = 26;
    private static final int VUELO = 34;
    private static final float CERCA = 1.9F, FUERZA = 0.13F;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private record Vuelo(int pared, int desde) {}

    private final Map<Hermano, Vuelo> vuelan = new EnumMap<>(Hermano.class);
    private final Map<Hermano, Integer> agarrado = new EnumMap<>(Hermano.class), nivel = new EnumMap<>(Hermano.class);
    private final Map<Hermano, String> ofrecido = new EnumMap<>(Hermano.class);
    private Sala s;
    private int reloj, viento, manos = -1, izados, aupados;
    private Hermano pone;
    /** Quién no ha bajado aún al fondo. */
    private final java.util.Set<Hermano> fuera = java.util.EnumSet.noneOf(Hermano.class);

    @Override public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    // --- Para las pruebas
    public int nivel(Hermano h) { return nivel.getOrDefault(h, 0); }
    public boolean manos() { return manos >= 0; }
    public int izados() { return izados; }
    public int aupados() { return aupados; }
    public boolean sopla() { return viento >= CALMA + AVISO; }
    /** Quién pone las manos en esa pared. */
    public static Hermano fuerte(int pared) { return pared % 2 == 0 ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    public Vec3 pie(Circulo c, int i) { return c.en(s.id, EQUIS[i], FONDO + SALTO * i, PARED[i] - 1.4); }
    public Vec3 borde(Circulo c, int i) { return c.en(s.id, EQUIS[i], FONDO + SALTO * (i + 1), PARED[i] + 1.4); }

    /** En qué escalón está: 0, en el fondo o antes; 3, ya arriba. En el aire no cambia. */
    private int medir(Circulo c, ServerPlayer j) {
        double z = j.getZ() - c.en(s.id, 0, 0, 0).z, y = j.getY() - c.en(s.id, 0, 0, 0).y;
        if (z < PARED[0] - 0.5) return 0;
        return Math.clamp((int) Math.floor((y - FONDO + 0.6) / SALTO), 0, 3);
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        for (ServerPlayer j : todos) {
            Hermano h = Hermano.de(j);
            volar(c, j, h);
            if (!vuelan.containsKey(h)) nivel.put(h, medir(c, j));
            if (nivel(h) == 0 && j.getY() > c.en(s.id, 0, FONDO + 5, 0).y) fuera.add(h); else fuera.remove(h);
        }
        if (todos.size() < 2) return false;
        if (vuelan.isEmpty() && DOS.stream().allMatch(h -> nivel(h) == 3)) return true;
        if (manos >= 0) {
            ServerPlayer j = todos.stream().filter(q -> Hermano.de(q) == pone).findFirst().orElse(null);
            // se cansa, se aparta o lo tumban
            if (--manos < 0 || j == null || Caidos.caido(j) || nivel(pone) > 2 || j.position().distanceTo(pie(c, nivel(pone))) > CERCA + 0.8) soltar(c, j);
        }
        soplar(c, todos);
        ofrecer(c);
        return false;
    }

    // --- Subir -------------------------------------------------------------------------------------------

    private void ofrecer(Circulo c) {
        int a = nivel(Hermano.SEPULTURERO), b = nivel(Hermano.CAMPANERO), bajo = Math.min(a, b);
        String[] que = new String[2];
        if (!vuelan.isEmpty() || bajo > 2) que[0] = que[1] = null;
        else if (a == b) {
            Hermano f = fuerte(bajo);
            que[DOS.indexOf(f)] = manos >= 0 ? null : "manos " + bajo;
            que[1 - DOS.indexOf(f)] = manos >= 0 ? "sube " + bajo : null;
        } else if (Math.abs(a - b) == 1) {
            que[0] = (a > b ? "tira " : "agarra ") + bajo;
            que[1] = (b > a ? "tira " : "agarra ") + bajo;
        }
        for (int i = 0; i < 2; i++) {
            Hermano h = DOS.get(i);
            if (java.util.Objects.equals(que[i], ofrecido.get(h))) continue;
            ofrecido.put(h, que[i]);
            if (que[i] == null) {
                c.dar(h, null);
                continue;
            }
            String t = que[i].split(" ")[0];
            Vec3 p = t.equals("tira") ? borde(c, bajo) : pie(c, bajo);
            c.dar(h, new Faena(p, CERCA, t.equals("sube") ? Boton.SALTO : Boton.ACCION, Component.translatable("faena.nueveabismos.regla.cordada." + t), true, j -> pulsar(c, j, t, bajo)));
        }
    }

    private void pulsar(Circulo c, ServerPlayer j, String que, int pared) {
        Hermano h = Hermano.de(j);
        if (vuelan.containsKey(h)) return;
        switch (que) {
            case "manos" -> {
                manos = MANOS;
                pone = h;
                Combate.representar(j, Movimiento.DE_RODILLAS);
                Reglas.sonar(c, j.position(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.7F);
            }
            case "sube" -> {
                if (manos < 0) return;
                aupados++;
                lanzar(c, j, pared);
                for (ServerPlayer q : c.hermanos()) if (Hermano.de(q) == pone) soltar(c, q);
            }
            default -> {
                agarrado.put(h, reloj);
                Reglas.sonar(c, j.position(), SoundEvents.CHAIN_PLACE, 1.2F, que.equals("tira") ? 0.7F : 1);
                ServerPlayer abajo = null, arriba = null;
                for (ServerPlayer q : c.hermanos()) if (nivel(Hermano.de(q)) == pared) abajo = q; else arriba = q;
                if (abajo == null || arriba == null) return;
                Efecto.hasta(arriba, Efecto.Clase.CADENA, abajo.position().add(0, 1.4, 0), que.equals("tira") ? -1 : abajo.getId(), 22);
                for (Hermano x : DOS) if (reloj - agarrado.getOrDefault(x, -999) > JUNTOS) return;
                agarrado.clear();
                izados++;
                Efecto.hasta(arriba, Efecto.Clase.CADENA, abajo.position(), abajo.getId(), VUELO);
                Combate.representar(arriba, Movimiento.TIRAR);
                lanzar(c, abajo, pared);
            }
        }
    }

    private void soltar(Circulo c, ServerPlayer j) {
        manos = -1;
        pone = null;
        if (j != null) Combate.representar(j, Movimiento.NINGUNO);
    }

    private void lanzar(Circulo c, ServerPlayer j, int pared) {
        vuelan.put(Hermano.de(j), new Vuelo(pared, reloj));
        j.setDeltaMovement(0, 0.9, 0);
        j.hurtMarked = true;
        Vec3 p = j.position();
        c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.2, p.z, 10, 0.4, 0.1, 0.4, 0.02);
        Reglas.sonar(c, p, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.6F);
    }

    /** Sube a plomo y, por encima del borde, se le lleva adentro. Si con el retraso no llega, se le pone arriba. */
    private void volar(Circulo c, ServerPlayer j, Hermano h) {
        Vuelo v = vuelan.get(h);
        if (v == null) return;
        Vec3 b = borde(c, v.pared);
        int t = reloj - v.desde;
        boolean pasa = j.getY() > b.y - 0.4;
        if (pasa && j.getZ() < b.z) Paquetes.enviar(j, new Paquetes.Empuje(0, 0.09F));
        boolean llega = t > 6 && j.onGround() && j.getY() > b.y - 0.2;
        if (!llega && t < VUELO) return;
        if (!llega) j.teleportTo(b.x, b.y, b.z);
        vuelan.remove(h);
        nivel.put(h, v.pared + 1);
        Reglas.sonar(c, b, SoundEvents.SNOW_STEP, 1.6F, 0.7F);
    }

    // --- El aletazo --------------------------------------------------------------------------------------

    private void soplar(Circulo c, List<ServerPlayer> todos) {
        // abajo del todo no llega, y a nadie se lo lleva en el aire
        if (todos.stream().noneMatch(j -> alcanza(j)) && viento < CALMA) return;
        viento++;
        if (viento == CALMA) for (ServerPlayer j : todos) {
            c.mundo().playSound(null, j.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, net.minecraft.sounds.SoundSource.WEATHER, 2.4F, 0.5F);
            Reglas.decir(j, "regla.cordada.viento");
        }
        if (viento < CALMA) return;
        boolean fuerte = viento >= CALMA + AVISO;
        for (ServerPlayer j : todos) {
            if (!alcanza(j)) continue;
            Vec3 p = j.position();
            for (int i = 0; i < (fuerte ? 5 : 1); i++)
                c.mundo().sendParticles(j, fuerte && i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, false, p.x + c.azar().nextDouble() * 6 - 3, p.y + 0.4 + c.azar().nextDouble() * 2.4, p.z + 3 + i, 0, 0, -0.2, -1, fuerte ? 0.8 : 0.25);
            if (fuerte && !vuelan.containsKey(Hermano.de(j)) && !sujeto(j)) Paquetes.enviar(j, new Paquetes.Empuje(0, -FUERZA));
        }
        if (viento >= CALMA + AVISO + SOPLO) viento = 0;
    }

    private boolean alcanza(ServerPlayer j) { return nivel(Hermano.de(j)) > 0 && !Caidos.caido(j); }
    /** Cubierto, o de rodillas con las manos puestas. */
    public boolean sujeto(ServerPlayer j) { return Combate.movimiento(j) == Movimiento.BLOQUEO || manos >= 0 && Hermano.de(j) == pone; }

    // -----------------------------------------------------------------------------------------------------

    @Override
    public String aviso(Circulo c, Hermano h) {
        int yo = nivel(h), el = nivel(otro(h));
        if (viento >= CALMA && yo > 0) return "regla.cordada.viento";
        if (fuera.contains(h)) return "regla.cordada.fondo";
        if (yo == 3 && el == 3 || vuelan.containsKey(h)) return null;
        if (yo == el) return manos >= 0 ? pone == h ? "regla.cordada.aguanta" : "regla.cordada.sube" : fuerte(yo) == h ? "regla.cordada.manos" : "regla.cordada.espera";
        if (Math.abs(yo - el) > 1) return yo > el ? "regla.cordada.baja" : "regla.cordada.espera.abajo";
        return yo > el ? "regla.cordada.tira" : "regla.cordada.agarra";
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        int yo = nivel(h), el = nivel(otro(h));
        if (vuelan.containsKey(h)) return borde(c, vuelan.get(h).pared);
        if (vuelan.containsKey(otro(h)) || yo == 3 && el == 3) return null;
        return yo > el ? borde(c, el) : pie(c, yo);
    }

    @Override
    public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        if (pone != null) for (ServerPlayer j : c.hermanos()) if (Hermano.de(j) == pone) Combate.representar(j, Movimiento.NINGUNO);
    }
}
