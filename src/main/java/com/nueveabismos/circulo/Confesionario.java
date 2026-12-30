package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.RESPIRO;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.ticks;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * ALTO: destripa la historia. La escena grande del sexto círculo. Los dos responden a la vez, cada uno en su lado, y lo que dice uno se oye
 * en el otro como si fuera de un desconocido: así ninguno espera al otro ni sabe que está ahí hasta que cae la rejilla.
 */
final class Confesionario {
    static final String ID = "sexto.confesionario", CONFESION = "sexto.confesion", CORRESPONDE = "sexto.corresponde", SENTENCIA = "sexto.sentencia", CONDENAR = "condenar",
            /** Quién lo ha dicho: {@code dos}, {@code daniel}, {@code david} o {@code ninguno}. */
            VERDAD = "sexto.verdad";
    private static final String SILENCIO = "silencio", ABSOLVER = "absolver", SALA = "confesionario";
    /** De rodillas, y a la distancia a la que se quedan al levantarse. */
    private static final double CERCA = 1.9, DE_PIE = 2.1;

    private final Circulo c;
    private final Plato s;
    private final List<Paso> l = new ArrayList<>();
    private Display tela;
    private final List<Display> celosia = new ArrayList<>();
    /** La que ve Daniel, que hace lo que hace David, y al revés. */
    private Sombra veDaniel, veDavid;
    private Display papelDaniel, papelDavid;

    private Confesionario(Circulo c) {
        this.c = c;
        s = new Plato(c, SALA, 0, 0);
    }

    static void apuntar() {
        Ganchos.escena(ID, c -> new Confesionario(c).escena());
        // «java verdad»: lo que se sabe a partir de aquí, para preguntarlo de una vez
        Ganchos.accion("verdad", () -> EscenasSegundo.deUnaVez((c, d) -> {
            boolean el = dijo(c.progreso(), CAMPANERO), yo = dijo(c.progreso(), SEPULTURERO);
            c.progreso().anotar(Map.of(VERDAD, el && yo ? "dos" : yo ? "daniel" : el ? "david" : "ninguno"), 0, null);
        }));
    }

    /** Si ese hermano ha contado toda su verdad en voz propia: aquí, antes o después de saber a quién, o junto a la última hoguera. */
    static boolean dijo(Memoria p, Hermano h) { return dijoAqui(p, h) || p.es(EscenasVigilia.CONFESION, h, Paso.CONFESAR); }
    static boolean dijoAqui(Memoria p, Hermano h) { return p.es(CONFESION, h, Paso.CONFESAR) || p.es(CORRESPONDE, h, Paso.CONFESAR); }

    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }

    // --- La rejilla ------------------------------------------------------------------------------------------

    private void barrotes(boolean puestos) {
        Sala t = c.sala(SALA);
        BlockState b = puestos ? Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.SOUTH, true) : Blocks.AIR.defaultBlockState();
        for (int z = -1; z <= 1; z++) for (int y = 2; y <= 3; y++) c.bloque(t.x, t.y + y, t.z + z, b);
    }

    /** Un encapuchado recortado contra la tela. {@code lado}: 1, el de Daniel; -1, el de David. */
    private final class Sombra {
        /** Dónde está el centro (z, alto), cuánto mide y cuánto se gira cada pieza: la cabeza, casi redonda, con el pico de la capucha; el cuello, los hombros, el cuerpo y el brazo. */
        private static final float[][] PIEZAS = {{0, 2.02F, 0.46F, 0.46F, 0}, {0, 2.02F, 0.46F, 0.46F, 30}, {0, 2.02F, 0.46F, 0.46F, 60}, {0.03F, 2.24F, 0.26F, 0.26F, 45},
                {0, 1.72F, 0.42F, 0.4F, 0}, {-0.29F, 1.5F, 0.72F, 0.36F, -28}, {0.29F, 1.5F, 0.72F, 0.36F, 28}, {0, 1.22F, 1.24F, 0.44F, 0}, {0.5F, 1.4F, 0.15F, 0.56F, 0}};
        private static final int CABEZA = 5, BRAZO = 8;
        private final Display[] trozos = new Display[PIEZAS.length];
        private final int lado;

        Sombra(Marcha m, int lado) {
            this.lado = lado;
            for (int i = 0; i < trozos.length; i++) trozos[i] = Atrezo.alumbrar(c.utileria(Atrezo.bloque(m.mundo, s.p(0, 0, 0), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F))), 0);
            poner(0, 0, 0, 0);
        }

        /** {@code baja}: cuánto inclina la cabeza; {@code corre}: cuánto se mece; {@code brazo}: de 0, recogido, a 1, en alto. */
        void poner(float baja, float corre, float brazo, int ticks) {
            for (int i = 0; i < trozos.length; i++) {
                float[] p = PIEZAS[i];
                float z = p[0] + (i < CABEZA ? corre : corre * 0.4F), y = p[1] - (i < CABEZA ? baja : baja * 0.2F), giro = p[4];
                if (i == BRAZO) {
                    z += 0.24F * brazo;
                    y += 0.55F * brazo;
                }
                Quaternionf q = new Quaternionf().rotateX((float) Math.toRadians(giro));
                Vector3f t = new Vector3f(0.004F, p[3], p[2]), centro = q.transform(new Vector3f(t).mul(0.5F));
                Atrezo.mover(trozos[i], new Vector3f(lado * (0.02F + i * 0.001F), y, z).sub(centro), q, t, ticks);
            }
        }

        void irse() { for (Display d : trozos) d.discard(); }
    }

    private void montar(Marcha m) {
        barrotes(true);
        tela = Atrezo.alumbrar(cosa(c, m, s.p(0, 1, 0), Blocks.YELLOW_TERRACOTTA, 0.02F, 2, 3), 15);
        celosia.clear();
        // los barrotes de verdad quedan dentro de la tela: lo que se ve por delante es esta celosía
        for (int k = -1; k <= 1; k += 2) {
            for (int i = -3; i <= 3; i++) celosia.add(cosa(c, m, s.p(k * 0.07, 1, i * 0.43), Blocks.DARK_OAK_PLANKS, 0.04F, 2, 0.05F));
            for (int i = 0; i <= 4; i++) celosia.add(cosa(c, m, s.p(k * 0.07, 1.05 + i * 0.46, 0), Blocks.DARK_OAK_PLANKS, 0.035F, 0.05F, 3));
        }
        veDaniel = new Sombra(m, 1);
        veDavid = new Sombra(m, -1);
        arrodillar(m);
    }

    private void arrodillar(Marcha m) {
        s.colocar(m, SEPULTURERO, CERCA, 0, 0, 0);
        s.colocar(m, CAMPANERO, -CERCA, 0, 0, 0);
        los(m, Movimiento.DE_RODILLAS);
    }

    private void caer(Marcha m) {
        barrotes(false);
        celosia.forEach(Display::discard);
        veDaniel.irse();
        veDavid.irse();
        Atrezo.mover(tela, new Vector3f(-0.01F, -0.95F, -1.5F), new Quaternionf(), new Vector3f(0.02F, 0.06F, 3), 14);
        sonarles(m, SoundEvents.CHAIN_BREAK, 1.8F, 0.5F);
        sonarles(m, SoundEvents.IRON_DOOR_CLOSE, 1.6F, 0.5F);
        for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, s.p(0, 1.6, 0), 60, 0.5, 0.6, 0.02);
    }

    private void dePie(Marcha m) {
        los(m, Movimiento.NINGUNO);
        s.colocar(m, SEPULTURERO, DE_PIE, 0, 0, 0);
        s.colocar(m, CAMPANERO, -DE_PIE, 0, 0, 0);
    }

    // --- Cada uno, con quien cree que tiene delante -----------------------------------------------------------------

    /** El mismo plano, visto desde el lado de cada uno. */
    private record Par(Plano daniel, Plano david) {}

    private Par par(double... d) {
        double[] e = d.clone();
        for (int i = 0; i < e.length; i += 3) e[i] = -e[i];
        return d.length == 6 ? new Par(s.fijo(d), s.fijo(e)) : new Par(s.entre(d), s.entre(e));
    }

    private Paso igual(Par p, int pausa, String... claves) {
        return Paso.toma(ticks(claves) + pausa).con(en(Vista.de(p.daniel), 8, claves), en(Vista.de(p.david), 8, claves));
    }

    /** Lo propio, con su nombre, y después lo del otro, dicho por una sombra. */
    private static Vista oye(Plano p, String[] suyo, String[] ajeno) {
        Vista v = en(Vista.de(p), 8, suyo);
        int t = 8 + ticks(suyo);
        for (String k : ajeno) {
            v = v.dice(t, ticks(k), Lectura.voz(k).equals("nadie") ? Component.empty() : Lectura.quien("x.sombra"), Lectura.texto(k));
            t += ticks(k) + RESPIRO;
        }
        return v;
    }

    private static Duda duda(String id, String... claves) {
        List<Opcion> o = new ArrayList<>();
        for (String k : claves) o.add(new Opcion(k, texto(k.equals(SILENCIO) && id.startsWith("sexto.culpa") ? "sexto.culpa." + SILENCIO : id + "." + k)));
        return new Duda(texto(id), o);
    }

    /** Qué hace la sombra mientras habla quien está detrás. */
    private interface Gesto { void hacer(Paso p, int desde, java.util.function.Supplier<Sombra> quien, String que); }

    /** Los dos responden a la misma pregunta y después se oyen. {@code frases}: por opción, los números de lo que dicen; vacío, si se callan. */
    private void cruce(String id, String porDefecto, ToIntFunction<Memoria> pesa, Par pregunta, Par habla, String familia, String[] claves, int[][] frases, Gesto gesto) {
        Duda d = duda(id, claves);
        Paso q = Paso.aCiegas(id, porDefecto, Map.of(SEPULTURERO, d, CAMPANERO, d)).con(Vista.de(pregunta.daniel), Vista.de(pregunta.david)).alEmpezar(this::arrodillar);
        l.add(pesa == null ? q : q.pesa(pesa));
        for (int i = 0; i < claves.length; i++) for (int j = 0; j < claves.length; j++) {
            String[] yo = lineas(familia, frases[i], "daniel"), el = lineas(familia, frases[j], "david"), miCalla = {"callo.1.nadie"}, suCalla = {"callo.2.nadie"};
            String[] aqui = yo.length == 0 ? miCalla : yo, alli = el.length == 0 ? miCalla : el, aquiSeOye = el.length == 0 ? suCalla : el, alliSeOye = yo.length == 0 ? suCalla : yo;
            int t = 22 + Math.max(ticks(aqui) + ticks(aquiSeOye), ticks(alli) + ticks(alliSeOye));
            Paso p = Paso.toma(t).con(oye(habla.daniel, aqui, aquiSeOye), oye(habla.david, alli, alliSeOye)).cuando(dice(id, SEPULTURERO, claves[i]).and(dice(id, CAMPANERO, claves[j]))).alEmpezar(this::arrodillar);
            gesto.hacer(p, 8 + ticks(aqui), () -> veDaniel, claves[j]);
            gesto.hacer(p, 8 + ticks(alli), () -> veDavid, claves[i]);
            l.add(p);
        }
    }

    private static String[] lineas(String familia, int[] n, String quien) {
        String[] r = new String[n.length];
        for (int i = 0; i < n.length; i++) r[i] = familia + "." + n[i] + "." + quien;
        return r;
    }

    /** Se acerca a la rejilla y baja la cabeza. */
    private static void confiesa(Paso p, int t, java.util.function.Supplier<Sombra> quien, String que) {
        p.al(t, m -> quien.get().poner(que.equals(SILENCIO) || que.equals(Paso.CALLAR) ? 0.05F : 0.22F, que.equals("chiste") ? 0.14F : -0.08F, 0, 20));
    }

    private static void responde(Paso p, int t, java.util.function.Supplier<Sombra> quien, String que) {
        switch (que) {
            case "reir" -> { for (int i = 0; i < 6; i++) {
                float a = i % 2 == 0 ? 0.1F : 0;
                p.al(t + i * 5, m -> quien.get().poner(a, 0, 0, 4));
            } }
            // la mano, en alto y de lado a lado
            case ABSOLVER -> {
                p.al(t, m -> quien.get().poner(0.08F, 0, 1, 12));
                p.al(t + 16, m -> quien.get().poner(0.08F, -0.12F, 0.6F, 10));
                p.al(t + 30, m -> quien.get().poner(0.08F, 0.12F, 0.8F, 10));
            }
            case CONDENAR, "noperdon" -> {
                for (int i = 0; i < 4; i++) {
                    float a = i % 2 == 0 ? 0.2F : -0.2F;
                    p.al(t + i * 9, m -> quien.get().poner(0, a, 0, 8));
                }
            }
            default -> p.al(t, m -> quien.get().poner(0, -0.12F, 0, 16));
        }
    }

    // --- La escena -----------------------------------------------------------------------------------------------

    private Escena escena() {
        aOscuras();
        Predicate<Memoria> yo = dice(CONFESION, SEPULTURERO, Paso.CONFESAR), el = dice(CONFESION, CAMPANERO, Paso.CONFESAR);
        Predicate<Memoria> soloYo = yo.and(el.negate()), soloEl = el.and(yo.negate()), nada = yo.or(el).negate();
        seVen(yo.and(el), soloYo, soloEl, nada);
        loCuentan(yo, el, soloYo, soloEl);
        losPapeles(d -> dijo(d, SEPULTURERO) && dijo(d, CAMPANERO));
        // y si no ha hablado ninguno, cada uno ve algo detrás del otro
        nada(nada);
        l.add(Paso.toma(30).negro(0, 14).con(Vista.VACIA).alEmpezar(this::dePie));
        return new Escena(ID, l);
    }

    private void aOscuras() {
        Par entra = par(5.6, 2.9, 3, 0.4, 1.7, 0, 4.4, 2.4, 2.2, 0.4, 1.8, 0), reja = par(3.6, 2.2, 1.7, 0.3, 1.95, 0, 3.1, 2.1, 1.4, 0.3, 1.95, 0), cerca = par(1.6, 2.05, 0.6, 0.2, 1.9, 0, 1.3, 2, 0.5, 0.2, 1.9, 0), cara = par(0.6, 1.8, -0.9, CERCA, 1.35, 0),
                // con lo que hay que mirar arriba: abajo va lo que se elige
                eligeCara = par(0.3, 1.8, -1, CERCA, 0.85, 0), eligeReja = par(2.9, 2, 0.9, 0.2, 1.3, 0);
        String[] callan = {"culpa", "chiste", SILENCIO};
        l.add(negro(36).alEmpezar(this::montar).al(10, m -> sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.5F)));
        l.add(igual(entra, 16, "celda.1.reja").negro(24, 0));
        l.add(igual(reja, 10, "celda.2.reja"));
        l.add(igual(cerca, 14, "celda.3.reja"));
        l.add(igual(cara, 6, "celda.4.reja").alEmpezar(this::arrodillar));
        cruce("sexto.culpa1", SILENCIO, null, eligeCara, reja, "culpa", callan, new int[][] {{1}, {2}, {}}, Confesionario::confiesa);
        cruce("sexto.oido1", SILENCIO, null, eligeReja, reja, "oido", new String[] {"reir", "preguntar", SILENCIO}, new int[][] {{1}, {2}, {}}, Confesionario::responde);
        l.add(igual(cara, 8, "celda.5.reja").alEmpezar(this::arrodillar));
        cruce("sexto.culpa2", SILENCIO, null, eligeCara, cerca, "culpa", new String[] {"firme", "menti", SILENCIO}, new int[][] {{3}, {4}, {}}, Confesionario::confiesa);
        cruce("sexto.oido2", "porque", null, eligeReja, reja, "oido", new String[] {"porque", "aquien", "noperdon"}, new int[][] {{3}, {4}, {5}}, Confesionario::responde);
        l.add(igual(cara, 14, "celda.6.reja").alEmpezar(m -> {
            arrodillar(m);
            sonarles(m, SoundEvents.BELL_RESONATE, 0.8F, 0.5F);
        }));
        cruce(CONFESION, Paso.CALLAR, d -> suma(d, CONFESION, Paso.CONFESAR, 12) + suma(d, CONFESION, Paso.CALLAR, -2), eligeCara, cerca, "culpa", new String[] {Paso.CONFESAR, Paso.CALLAR}, new int[][] {{5, 6}, {7}}, Confesionario::confiesa);
        cruce(SENTENCIA, ABSOLVER, d -> suma(d, SENTENCIA, CONDENAR, -4), eligeReja, cerca, "oido", new String[] {ABSOLVER, CONDENAR}, new int[][] {{6}, {7}}, Confesionario::responde);
        l.add(igual(reja, 26, "celda.7.reja").alEmpezar(this::arrodillar));
    }

    private static int suma(Memoria d, String id, String que, int cuanto) {
        int n = 0;
        for (Hermano h : DOS) if (d.es(id, h, que)) n += cuanto;
        return n;
    }

    // de aquí en adelante se ven, a través del hueco
    private Plano aDaniel() { return s.fijo(-0.7, 1.85, 0.5, DE_PIE, 1.5, 0); }
    private Plano aDavid() { return s.fijo(0.7, 1.9, 0.5, -DE_PIE, 1.6, 0); }
    private Plano hombro() { return s.entre(4.3, 2.3, 1.4, -0.6, 1.6, -0.1, 3.8, 2.2, 1.2, -0.6, 1.6, -0.1); }

    private void di(Predicate<Memoria> si, int pausa, String clave) { l.add(frase(si, pausa, clave)); }

    private Paso frase(Predicate<Memoria> si, int pausa, String clave) {
        String v = Lectura.voz(clave);
        return toma(v.equals("daniel") ? aDaniel() : v.equals("david") ? aDavid() : hombro(), pausa, clave).cuando(si);
    }

    private void seVen(Predicate<Memoria> ambos, Predicate<Memoria> soloYo, Predicate<Memoria> soloEl, Predicate<Memoria> nada) {
        Par cae = par(3.4, 2.1, 1.1, 0.2, 1.8, 0, 2.7, 2, 0.8, 0.2, 1.8, 0);
        l.add(Paso.toma(56).con(Vista.de(cae.daniel), Vista.de(cae.david)).alEmpezar(this::caer).al(12, this::dePie));
        // cada pantalla enseña al otro
        l.add(Paso.toma(ticks("caras.1.nadie") + 34).con(en(Vista.de(aDavid()), 14, "caras.1.nadie"), en(Vista.de(aDaniel()), 14, "caras.1.nadie")).alEmpezar(m -> sonarles(m, SoundEvents.BELL_RESONATE, 1.2F, 0.5F)));
        di(ambos, 12, "caras.2.david");
        di(ambos, 10, "caras.3.daniel");
        di(soloYo, 14, "caras.4.david");
        di(soloYo, 16, "caras.5.daniel");
        di(soloEl, 14, "caras.6.daniel");
        di(soloEl, 16, "caras.7.david");
        Predicate<Memoria> algo = nada.negate(), yoCondeno = dice(SENTENCIA, SEPULTURERO, CONDENAR), elCondena = dice(SENTENCIA, CAMPANERO, CONDENAR);
        Predicate<Memoria> meCondena = algo.and(elCondena).and(yoCondeno.negate()), loCondeno = algo.and(yoCondeno).and(elCondena.negate()), losDos = algo.and(yoCondeno).and(elCondena), perdonan = algo.and(yoCondeno.or(elCondena).negate());
        di(meCondena, 8, "caras.8.daniel");
        di(meCondena, 8, "caras.9.david");
        di(meCondena, 18, "caras.10.daniel");
        di(loCondeno, 8, "caras.11.david");
        di(loCondeno, 8, "caras.12.daniel");
        di(loCondeno, 18, "caras.13.david");
        di(losDos, 8, "caras.14.david");
        di(losDos, 14, "caras.15.daniel");
        di(perdonan, 8, "caras.16.daniel");
        di(perdonan, 6, "caras.17.david");
        di(perdonan, 16, "caras.18.daniel");
        di(ambos, 16, "caras.19.nadie");
        l.add(frase(ambos, 34, "caras.20.nadie").al(4, m -> sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.2F, 0.5F)));
    }

    private void loCuentan(Predicate<Memoria> yo, Predicate<Memoria> el, Predicate<Memoria> soloYo, Predicate<Memoria> soloEl) {
        di(el, 12, "verdad.1.daniel");
        enero(el);
        l.add(corresponde(SEPULTURERO, aDaniel(), aDavid()).cuando(soloEl));
        Predicate<Memoria> tambienYo = soloEl.and(dice(CORRESPONDE, SEPULTURERO, Paso.CONFESAR)), yoNo = soloEl.and(dice(CORRESPONDE, SEPULTURERO, Paso.CALLAR));
        di(tambienYo, 14, "verdad.10.daniel");
        di(yoNo, 8, "verdad.11.daniel");
        di(yoNo, 8, "verdad.12.david");
        di(yoNo, 14, "verdad.13.daniel");
        di(yoNo, 40, "verdad.14.david");

        Predicate<Memoria> habas = yo.or(tambienYo);
        di(habas, 12, "verdad.6.daniel");
        di(habas, 22, "verdad.7.daniel");
        // se deja caer; solo se le ve desde su lado
        l.add(toma(s.entre(-4.3, 1.7, -1.7, -DE_PIE, 0.8, 0, -3.9, 1.6, -1.5, -DE_PIE, 0.8, 0), 60, "verdad.8.david").cuando(habas).alEmpezar(m -> {
            m.representar(CAMPANERO, Movimiento.SENTADO);
            sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.5F);
        }));
        l.add(Paso.toma(24).con(Vista.de(hombro())).cuando(habas).alEmpezar(this::dePie));

        l.add(corresponde(CAMPANERO, aDavid(), aDaniel()).cuando(soloYo));
        Predicate<Memoria> tambienEl = soloYo.and(dice(CORRESPONDE, CAMPANERO, Paso.CONFESAR)), elNo = soloYo.and(dice(CORRESPONDE, CAMPANERO, Paso.CALLAR));
        di(tambienEl, 16, "verdad.9.david");
        enero(tambienEl);
        di(elNo, 8, "verdad.15.daniel");
        di(elNo, 14, "verdad.16.david");
        di(elNo, 40, "verdad.17.daniel");
    }

    private void enero(Predicate<Memoria> si) {
        di(si, 12, "verdad.2.david");
        di(si, 16, "verdad.3.david");
        l.add(Paso.toma(46).con(Vista.de(aDaniel())).cuando(si).al(6, m -> sonarles(m, SoundEvents.BELL_RESONATE, 1, 0.5F)));
        di(si, 14, "verdad.4.daniel");
        di(si, 26, "verdad.5.david");
    }

    /** El que falta, sabiéndolo ya todo del otro. Mientras lo piensa, el otro le ve la cara. */
    private Paso corresponde(Hermano h, Plano suyo, Plano delOtro) {
        String quien = h == SEPULTURERO ? "daniel" : "david";
        Duda d = new Duda(texto(CORRESPONDE + "." + quien), List.of(new Opcion(Paso.CONFESAR, texto(CORRESPONDE + "." + Paso.CONFESAR)), new Opcion(Paso.CALLAR, texto(CORRESPONDE + "." + Paso.CALLAR))));
        Vista mira = Vista.de(delOtro), espera = Vista.de(suyo);
        return Paso.aCiegas(CORRESPONDE, Paso.CALLAR, Map.of(h, d)).con(h == SEPULTURERO ? mira : espera, h == SEPULTURERO ? espera : mira).pesa(p -> p.es(CORRESPONDE, h, Paso.CONFESAR) ? 12 : -5);
    }

    // --- Los dos papeles --------------------------------------------------------------------------------------------

    /** Una hoja de cara a los dos lados. {@code a}: dónde está; {@code b}: hacia qué lado del centro. */
    private void hoja(Display d, double a, double alto, double b, float giro, float talla, int ticks) {
        Quaternionf q = new Quaternionf().rotateY((float) Math.toRadians(giro)).rotateX((float) Math.toRadians(giro * 0.4F));
        Vector3f t = new Vector3f(0.03F, talla, talla * 0.72F), centro = q.transform(new Vector3f(t).mul(0.5F));
        Atrezo.mover(d, new Vector3f((float) a, (float) alto, (float) b).sub(centro), q, t, ticks);
    }

    private Display papel(Marcha m, double a, Block b) {
        Display d = Atrezo.alumbrar(c.utileria(Atrezo.bloque(m.mundo, s.p(0, 0, 0), b.defaultBlockState(), new Vector3f(), new Vector3f(0.001F))), 14);
        hoja(d, a, 1.3, 0, 70, 0.02F, 0);
        return d;
    }

    private void losPapeles(Predicate<Memoria> dos) {
        Plano aire = s.entre(3.5, 2.1, 1.3, 0, 1.95, 0, 1.6, 2, 0.6, 0, 1.95, 0);
        l.add(toma(aire, 40, "papeles.1.nadie").cuando(dos).alEmpezar(m -> {
            dePie(m);
            papelDaniel = papel(m, 1.5, Blocks.SMOOTH_SANDSTONE);
            papelDavid = papel(m, -1.5, Blocks.SMOOTH_SANDSTONE);
            sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.6F);
        }).al(3, m -> {
            hoja(papelDaniel, 1, 2.1, 0.7, -50, 0.8F, 26);
            hoja(papelDavid, -1, 1.8, -0.7, 60, 0.8F, 26);
        }).al(32, m -> {
            hoja(papelDaniel, 0, 1.95, 0.29, 0, 0.8F, 24);
            hoja(papelDavid, 0, 1.95, -0.29, 0, 0.8F, 24);
            sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F);
        }).al(58, m -> {
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.95, 0), 1.6F);
        }));
        l.add(Paso.toma(ticks("papeles.2.nadie", "papeles.3.nadie") + 30).con(en(Vista.de(aire).imagen(EscenasPrimero.lamina("lamina5")), 14, "papeles.2.nadie", "papeles.3.nadie")).negro(8, 8).cuando(dos)
                .alEmpezar(m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.2F, 0.6F)));
        l.add(frase(dos, 10, "papeles.4.david").alEmpezar(m -> {
            for (Display d : new Display[] {papelDaniel, papelDavid}) if (d != null) d.discard();
            for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, s.p(0, 1.9, 0), 50, 0.3, 0.4, 0.02);
        }));
        di(dos, 14, "papeles.5.daniel");
        di(dos, 10, "papeles.6.david");
        // y al decirlo, lo oyen
        l.add(frase(dos, 44, "papeles.7.daniel").al(20, m -> {
            sonarles(m, SoundEvents.BELL_RESONATE, 1.6F, 0.5F);
            sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.5F);
        }));
        di(dos, 24, "papeles.8.david");
        di(dos, 6, "papeles.9.daniel");
        di(dos, 16, "papeles.10.david");
        // la mano, por el hueco
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 34)).libre().con(Vista.de(hombro())).cuando(dos).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 1.8, 0, 0, 0);
            s.colocar(m, CAMPANERO, -1.8, 0, 0, 0);
            los(m, Movimiento.SUJETAR);
        }));
        l.add(frase(dos, 10, "papeles.11.david").alEmpezar(this::dePie));
        di(dos, 34, "papeles.12.daniel");
    }

    // --- Y si no --------------------------------------------------------------------------------------------------------

    private void nada(Predicate<Memoria> nada) {
        di(nada, 8, "nada.1.david");
        di(nada, 8, "nada.2.daniel");
        di(nada, 30, "nada.3.david");
        Vecino[] v = new Vecino[2];
        // detrás de David lo ve Daniel; detrás de Daniel, David
        Plano aEl = s.entre(1.5, 1.95, 0.35, -5, 1.6, -0.9, 0.4, 1.9, 0.2, -5, 1.6, -0.9), aMi = s.entre(-1.5, 1.95, -0.35, 5, 1.6, 0.9, -0.4, 1.9, -0.2, 5, 1.6, 0.9);
        Paso p = Paso.toma(ticks("nada.4.nadie") + 80).con(en(Vista.de(aEl), 24, "nada.4.nadie"), en(Vista.de(aMi), 24, "nada.4.nadie")).cuando(nada).alEmpezar(m -> {
            v[0] = c.utileria(Compania.vecino(c, Quien.NADIE, s.p(-5, 0, -2.1), s.p(0, 0, 0), Postura.OFRECIENDO)).soloPara(m.jugador(SEPULTURERO));
            v[1] = c.utileria(Compania.vecino(c, Quien.NADIE, s.p(5, 0, 2.1), s.p(0, 0, 0), Postura.OFRECIENDO)).soloPara(m.jugador(CAMPANERO));
        });
        for (int i = 0; i < 5; i++) {
            p.al(18 + i * 26, m -> {
                for (Vecino x : v) x.postura(Postura.TRABAJANDO);
                for (Hermano h : DOS) sonarle(m, h, SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.6F, 0.7F);
            });
            p.al(28 + i * 26, m -> { for (Vecino x : v) x.postura(Postura.OFRECIENDO); });
        }
        l.add(p);
        l.add(Paso.toma(20).con(Vista.de(hombro())).cuando(nada).alEmpezar(m -> {
            for (Vecino x : v) if (x != null) x.discard();
            sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.5F);
        }));
    }
}
