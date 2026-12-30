package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Hondovalle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa la historia. «java estreno sala»: el final de mentira. Se pasea por el pueblo mientras suben los créditos y alguien lee un epílogo. Hay tres cosas
 * mal, que se pueden señalar; con las tres, los créditos corren más, como si a alguien le entrara prisa. Al llegar al último nombre todo se para, los vecinos se
 * vuelven y solo queda tocar la campana entre los dos. La sala es la plaza, y lo demás se mide como en el pueblo del prólogo.
 */
public final class Estreno implements Ganchos.Accion {
    /** Ticks que tarda en salir el último nombre, si no hay prisa; golpes de cada uno; y lo que corre cuando ya lo han visto todo. */
    public static final int DURA = 1800, GOLPES = 3;
    public static final float PRISA = 3;
    private static final int SILENCIO = 150, ENTRE = 9, COMPAS = 5;
    private static final double CERCA = 4.5;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    /** Algo que está mal: dónde (en el pueblo), desde qué distancia se nota, y lo que se dice. */
    private record Falta(double x, double z, float radio, String... dice) {}
    private static final Falta[] FALTAS = {
            new Falta(7.5, 24, 4.5F, "paseo.1.daniel", "paseo.2.david", "paseo.3.daniel", "paseo.4.david"),
            new Falta(7.6, 105.5, 3.2F, "paseo.5.daniel", "paseo.6.sancha", "paseo.7.david", "paseo.8.daniel"),
            new Falta(-4.6, 107, 3.4F, "paseo.9.david", "paseo.10.daniel", "paseo.11.david")};

    /** Lo que sale solo al pasar. */
    private record Encuentro(double x, double z, double radio, Predicate<Memoria> si, String... dice) {}
    private static final Encuentro[] ENCUENTROS = {
            new Encuentro(6, 53.5, 5, d -> true, "paseo.12.viejo1", "paseo.13.viejo2", "paseo.14.daniel"),
            new Encuentro(9, 70, 5, d -> true, "paseo.15.gil", "paseo.16.daniel"),
            new Encuentro(-2.5, 98.5, 6, d -> true, "paseo.17.david", "paseo.18.daniel"),
            new Encuentro(0, 104, 9, EscenasOctavo.SIGUE, "paseo.21.urraca")};

    /** El epílogo, y en qué momento toca cada frase. */
    private static final int[] LEE = {60, 420, 800, 1160, 1560};

    /** Una giga sin principio ni fin, en semitonos; −1, silencio. */
    private static final int[] GIGA = {
            13, -1, 17, 20, -1, 17, 18, -1, 15, 17, -1, 13, 15, -1, 18, 22, -1, 18, 20, -1, 17, 13, -1, -1,
            20, -1, 20, 22, -1, 20, 18, -1, 17, 15, -1, 18, 17, -1, 13, 15, -1, 12, 13, -1, 8, 13, -1, -1};
    private static final int[] BAJO = {1, 6, 8, 1, 6, 8, 8, 1, 1, 6, 8, 6, 1, 8, 8, 1};

    private Sala s;
    private int reloj, quieto = -1, ultimoPaso;
    private double va;
    private final boolean[] vistas = new boolean[FALTAS.length], pasados = new boolean[ENCUENTROS.length];
    private int leidas;
    private boolean prisa;
    private final List<Vecino> todos = new ArrayList<>();
    private final Map<Hermano, Integer> golpes = new EnumMap<>(Hermano.class), ultimo = new EnumMap<>(Hermano.class);
    private Vecino perro, ines;

    @Override
    public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    @Override public boolean historia() { return true; }

    // --- Para las pruebas
    public double va() { return va; }
    public int vistas() {
        int n = 0;
        for (boolean v : vistas) if (v) n++;
        return n;
    }
    public boolean parado() { return quieto >= 0; }
    public int golpes(Hermano h) { return golpes.getOrDefault(h, 0); }
    public List<Vecino> gente() { return todos; }

    /** Un punto del pueblo, medido como en el prólogo. */
    private Vec3 en(Circulo c, double x, double z) { return c.en(s.id, x - 0.5, Hondovalle.loma(z), z - PuebloPintado.PLAZA - 0.5); }
    private Vec3 campana(Circulo c) { return c.en(s.id, 5, 0, -3); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> dos) {
        if (reloj++ == 0) poblar(c);
        if (parado()) return despues(c, dos);
        jugar(c);
        musica(dos);
        // en la torre toca alguien, y él está aquí abajo
        if (reloj % 46 == 1) c.mundo().playSound(null, en(c, 4.5, 11.5).x, en(c, 4.5, 11.5).y + 20, en(c, 4.5, 11.5).z, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 6, 0.8F);
        // y rezan todos con la misma voz
        if (reloj % 34 == 7) Reglas.sonar(c, en(c, -7, 107), SoundEvents.VILLAGER_AMBIENT, 0.5F, 0.55F);
        va = Math.min(DURA, va + (prisa ? PRISA : 1));
        if (reloj % 10 == 1) rodar(dos);
        if (reloj % 5 == 0) {
            ofrecer(c, dos);
            if (c.callados()) hablar(c, dos);
        }
        if (va >= DURA) parar(c, dos);
        return false;
    }

    private void rodar(List<ServerPlayer> dos) {
        for (ServerPlayer j : dos) Paquetes.enviar(j, new Efecto(Efecto.Clase.CREDITOS, -1, (float) j.getX(), (float) j.getY(), (float) j.getZ(), (float) va, parado() ? 0 : prisa ? PRISA : 1, DURA));
    }

    // --- La gente --------------------------------------------------------------------------------------------

    private Vecino poner(Circulo c, Quien q, double x, double z, double miraX, double miraZ, Postura p) {
        Vecino v = c.utileria(Compania.vecino(c, q, en(c, x, z), en(c, miraX, miraZ), p));
        todos.add(v);
        return v;
    }

    private void poblar(Circulo c) {
        // la calle
        poner(c, Quien.HOMBRE, 5.6, 32.5, 9, 30, Postura.OFRECIENDO);
        poner(c, Quien.MUJER, 5.8, 44, 2, 46, Postura.TRABAJANDO);
        double banco = 0.5;
        for (int i = 0; i < 2; i++) {
            Vecino v = poner(c, i == 0 ? Quien.VIEJO1 : Quien.VIEJO2, 7.5, i == 0 ? 53.5 : 54.5, 0, i == 0 ? 53.5 : 54.5, Postura.SENTADO);
            v.setPos(v.position().add(0, banco - 0.42, 0));
            v.setOldPosAndRot();
        }
        poner(c, Quien.GIL, 11.4, 70, 0, 70, Postura.OFRECIENDO);
        poner(c, Quien.MUJER, 5.4, 79, 9, 77, Postura.OFRECIENDO);
        // la plaza: la tahona, con los dos hijos iguales
        poner(c, Quien.SANCHA, 12.7, 105.5, 0, 105.5, Postura.OFRECIENDO);
        poner(c, Quien.NINO, 8.7, 104.6, 0, 104.6, Postura.DE_PIE);
        poner(c, Quien.NINO, 8.7, 106.4, 0, 106.4, Postura.DE_PIE);
        // los que rezan
        poner(c, Quien.BELTRAN, -8.2, 107, 0, 107, Postura.LEYENDO);
        double[][] rezan = {{-5.6, 105.2}, {-5, 106.4}, {-5, 107.8}, {-5.6, 109}};
        for (int i = 0; i < rezan.length; i++) poner(c, i % 2 == 0 ? Quien.MUJER : Quien.HOMBRE, rezan[i][0], rezan[i][1], -8.2, 107, Postura.OFRECIENDO);
        // la que baila
        Vecino m = poner(c, Quien.MENCIA, -3, 98.4, 0, 98.4, Postura.BAILANDO);
        m.bailar(en(c, -3, 98.4), 0, 0.5);
        poner(c, Quien.HOMBRE, 2.6, 96.4, 3.8, 97, Postura.DE_PIE);
        poner(c, Quien.MUJER, 3.8, 97, 2.6, 96.4, Postura.DE_PIE);
        poner(c, Quien.HOMBRE, 2.4, 111, 3.8, 111.6, Postura.DE_PIE);
        poner(c, Quien.MUJER, 3.8, 111.6, 2.4, 111, Postura.OFRECIENDO);
        ines = poner(c, Quien.INES, 2.2, 101.4, 0, 90, Postura.DE_PIE);
        perro = poner(c, Quien.PERRO, 0, 109, 5, 109, Postura.DE_PIE);
    }

    /** El perro da siempre la misma vuelta, y la niña lo sigue a la misma distancia. */
    private void jugar(Circulo c) {
        if (perro.andando() && ines.andando()) return;
        double[][] vuelta = {{3.6, 100.2}, {4.6, 104}, {3.4, 107.8}, {0, 109}, {-3.2, 107.2}, {-3.4, 102.6}, {-0.6, 100.4}};
        Vec3[] p = new Vec3[vuelta.length];
        for (int i = 0; i < p.length; i++) p[i] = en(c, vuelta[i][0], vuelta[i][1]);
        if (!perro.andando()) perro.andar(0.16, p);
        if (!ines.andando() && reloj > 24) ines.andar(0.16, p);
    }

    private void musica(List<ServerPlayer> dos) {
        if (reloj % COMPAS != 0) return;
        int n = reloj / COMPAS, nota = GIGA[n % GIGA.length];
        // hacia el final se va desafinando, casi sin que se note
        int falla = va > DURA * 0.55 && n % 7 == 3 ? 1 : 0;
        for (ServerPlayer j : dos) {
            if (nota >= 0) tocar(j, SoundEvents.NOTE_BLOCK_FLUTE, 0.45F, nota + falla);
            if (n % 3 == 0) tocar(j, SoundEvents.NOTE_BLOCK_GUITAR, 0.4F, BAJO[n / 3 % BAJO.length]);
            if (n % 6 == 0) tocar(j, SoundEvents.NOTE_BLOCK_BIT, 0.12F, BAJO[n / 3 % BAJO.length] + 12);
        }
    }

    private static void tocar(ServerPlayer j, Holder<SoundEvent> s, float volumen, int nota) { j.playNotifySound(s.value(), SoundSource.RECORDS, volumen, (float) Math.pow(2, (nota - 12) / 12.0)); }

    // --- Lo que está mal -------------------------------------------------------------------------------------

    /** A cada uno, lo que tenga más a mano. No se señala: hay que darse cuenta. */
    private void ofrecer(Circulo c, List<ServerPlayer> dos) {
        for (ServerPlayer j : dos) {
            int cual = -1;
            for (int i = 0; i < FALTAS.length; i++) if (!vistas[i] && j.position().distanceTo(en(c, FALTAS[i].x, FALTAS[i].z)) <= FALTAS[i].radio + 1) cual = i;
            Faena f = c.faena(Hermano.de(j));
            if (cual < 0) {
                if (f != null) c.dar(Hermano.de(j), null);
                continue;
            }
            Vec3 p = en(c, FALTAS[cual].x, FALTAS[cual].z);
            int esta = cual;
            if (f == null || !f.donde().equals(p)) c.dar(Hermano.de(j), new Faena(p, FALTAS[cual].radio, Boton.ACCION, Component.translatable("faena.nueveabismos.octavo.algo"), false, q -> senalar(c, esta)));
        }
    }

    private void senalar(Circulo c, int cual) {
        if (vistas[cual] || parado()) return;
        vistas[cual] = true;
        for (Hermano h : DOS) c.dar(h, null);
        c.hablar(FALTAS[cual].dice);
        if (vistas() < FALTAS.length) return;
        c.hablar("paseo.19.daniel", "paseo.20.david");
        prisa = true;
    }

    /** Alguien a quien se pasa cerca o, si no hay nadie, la voz del epílogo. */
    private void hablar(Circulo c, List<ServerPlayer> dos) {
        for (int i = 0; i < ENCUENTROS.length; i++) {
            Encuentro e = ENCUENTROS[i];
            if (pasados[i] || !e.si.test(c.progreso()) || dos.stream().noneMatch(j -> j.position().distanceTo(en(c, e.x, e.z)) <= e.radio)) continue;
            pasados[i] = true;
            c.hablar(e.dice);
            return;
        }
        // si se ha quedado atrás, la que toca ahora
        int toca = 0;
        while (toca < LEE.length && LEE[toca] <= va) toca++;
        if (toca <= leidas) return;
        leidas = toca;
        c.hablar("epilogo." + toca + ".nadie");
    }

    // --- Y con la colaboración de ----------------------------------------------------------------------------

    private void parar(Circulo c, List<ServerPlayer> dos) {
        quieto = 0;
        for (Hermano h : DOS) c.dar(h, null);
        rodar(dos);
        for (Vecino v : todos) {
            v.andar(0.1);
            if (v.postura() == Postura.BAILANDO) v.bailar(null, 0, 0);
            if (v.postura() != Postura.SENTADO) v.postura(Postura.DE_PIE);
        }
        for (ServerPlayer j : dos) {
            j.playNotifySound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.RECORDS, 1, 0.5F);
            j.playNotifySound(SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.BLOCKS, 0.8F, 0.5F);
        }
        c.hablar("paseo.22.daniel", "paseo.23.david", "paseo.24.daniel", "paseo.25.david");
    }

    private boolean despues(Circulo c, List<ServerPlayer> dos) {
        quieto++;
        if (reloj % 10 == 1) rodar(dos);
        // todos a una, hacia el que tengan más cerca
        if (quieto > 14 && quieto % 3 == 0) for (Vecino v : todos) {
            ServerPlayer a = null;
            for (ServerPlayer j : dos) if (a == null || j.distanceToSqr(v) < a.distanceToSqr(v)) a = j;
            if (a == null || v.andando()) continue;
            v.mirar(a);
            if (v.postura() != Postura.SENTADO) v.encarar(a.position());
        }
        if (quieto == 14) for (ServerPlayer j : dos) j.playNotifySound(SoundEvents.WOOL_STEP, SoundSource.BLOCKS, 2, 0.5F);
        if (quieto < SILENCIO) return false;
        if (quieto % 5 == 0) for (Hermano h : DOS) if (c.faena(h) == null && golpes(h) < GOLPES)
            c.dar(h, new Faena(campana(c), 2.8F, Boton.GOLPE, Component.translatable("faena.nueveabismos.octavo.campana"), true, j -> golpear(c, j)));
        int van = Math.min(golpes(DOS.get(0)), golpes(DOS.get(1)));
        if (van > ultimoPaso) {
            ultimoPaso = van;
            acercarse(c);
            if (van == 1) c.hablar("paseo.26.daniel", "paseo.27.hondovalle");
            if (van == 2) c.hablar("paseo.28.hondovalle");
        }
        return van >= GOLPES && c.callados() && reloj - Math.max(ultimo.get(DOS.get(0)), ultimo.get(DOS.get(1))) > 16;
    }

    /** No suena a bronce. */
    private void golpear(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        if (golpes(h) >= GOLPES || reloj - ultimo.getOrDefault(h, -99) < ENTRE) return;
        ultimo.put(h, reloj);
        golpes.merge(h, 1, Integer::sum);
        Vec3 p = c.en(s.id, 5, 1.6, -5);
        Reglas.sonar(c, p, SoundEvents.WOOD_HIT, 2, 0.5F);
        Reglas.sonar(c, p, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 1.6F, 0.6F + 0.1F * golpes(h));
        c.mundo().sendParticles(ParticleTypes.POOF, p.x, p.y, p.z, 5, 0.3, 0.3, 0.3, 0.01);
        if (golpes(h) >= GOLPES) c.dar(h, null);
    }

    /** Un paso todos, por cada golpe de los dos: cierran el corro sin llegar a tocarlos. */
    private void acercarse(Circulo c) {
        Vec3 a = campana(c);
        for (Vecino v : todos) {
            Vec3 d = v.position().subtract(a);
            double lejos = d.horizontalDistance();
            if (v.postura() == Postura.SENTADO || lejos > 22 || v.quien() == Quien.SANCHA) continue;
            double queda = Math.max(CERCA + todos.indexOf(v) % 3 * 0.9, lejos * 0.72);
            if (queda < lejos) v.andar(0.2, new Vec3(a.x + d.x / lejos * queda, v.getY(), a.z + d.z / lejos * queda));
        }
        Reglas.sonar(c, a, SoundEvents.WOOL_STEP, 2, 0.6F);
        Reglas.sonar(c, a, SoundEvents.BAMBOO_WOOD_STEP, 1.6F, 0.6F);
    }

    @Override
    public String aviso(Circulo c, Hermano h) { return !parado() ? va < 110 ? "octavo.villa" : null : quieto < SILENCIO ? null : golpes(h) >= GOLPES ? "octavo.campana.espera" : "octavo.campana"; }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (parado()) return campana(c);
        for (int i = 0; i < FALTAS.length; i++) if (!vistas[i]) return en(c, FALTAS[i].x, FALTAS[i].z);
        return campana(c);
    }

    @Override
    public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        for (ServerPlayer j : c.hermanos()) Paquetes.enviar(j, new Efecto(Efecto.Clase.CREDITOS, -1, (float) j.getX(), (float) j.getY(), (float) j.getZ(), 0, 0, 0));
    }
}
