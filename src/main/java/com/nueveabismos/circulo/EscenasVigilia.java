package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasOctavo.CALLADA;
import static com.nueveabismos.circulo.EscenasOctavo.SE_QUEDO;
import static com.nueveabismos.circulo.EscenasOctavo.SIGUE;
import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa la historia. La escena grande del noveno círculo: la última hoguera, en dos partes, con un rato de juego en medio. Cada una enseña solo
 * lo que quede por decir en esa partida.
 */
final class EscenasVigilia {
    /** Por hermano: {@code confesar} o {@code callar}, para quien no lo hubiera dicho antes. Lo tiene en cuenta {@link Confesionario#dijo}. */
    static final String CONFESION = "noveno.confesion";
    /** Por hermano: {@code contar} o {@code callar} su media palabra, para quien se la hubiera guardado. */
    static final String NOMBRE = "noveno.nombre";
    /** Lo unidos que hay que estar para encontrar las palabras, y para decir lo último. */
    static final int PALABRAS = 40, UNIDOS = 70;
    private static final double LADO = 1.45, ATRAS = 1.9;
    /** Dónde se sienta quien los mira: más allá de David, donde no lo tapa el fuego. */
    private static final double MIRA_X = 3.4, MIRA_Z = 5.6;

    private final Circulo c;
    private final Plato s;
    private final List<Paso> l = new ArrayList<>();
    private final Plano lejos, corro, espaldas, llama, aDaniel, aDavid, dos;

    private EscenasVigilia(Circulo c) {
        this.c = c;
        // el fuego, en (0, 0); ellos, al otro lado, mirando hacia él
        s = new Plato(c, "vigilia", 0, 0);
        lejos = s.entre(2.2, 4.6, -9.5, 0, 1.6, 1, 1.7, 3.4, -7.2, 0, 1.2, 1);
        corro = s.entre(4, 1.9, -1.5, 0, 0.9, 1.4, 3.5, 1.7, -1.1, 0, 0.9, 1.4);
        espaldas = s.entre(0.5, 2, 5.6, 0, 0.8, 0, 0.3, 1.8, 4.8, 0, 0.8, 0);
        llama = s.entre(-2.9, 1.2, -0.9, 0, 0.9, 0.7, -2.6, 1.1, -0.8, 0, 0.9, 0.7);
        aDaniel = s.fijo(0.75, 1.3, 0.75, -LADO, 1.05, ATRAS);
        aDavid = s.fijo(-0.75, 1.35, 0.75, LADO, 1.15, ATRAS);
        dos = s.entre(0.2, 1.5, -1.9, 0, 1, ATRAS, 0.1, 1.45, -1.6, 0, 1, ATRAS);
    }

    static void apuntar() {
        Ganchos.escena("noveno.vigilia", c -> new EscenasVigilia(c).alCalor());
        Ganchos.escena("noveno.adioses", c -> new EscenasVigilia(c).adioses());
    }

    /** Si esa mitad del nombre la saben ya los dos: porque se contó en su día o porque se ha contado aquí. */
    static boolean compartio(Memoria p, Hermano h) { return antes(p, h) || p.es(NOMBRE, h, Paso.CONTAR); }
    private static boolean antes(Memoria p, Hermano h) { return p.es(h == SEPULTURERO ? EscenasSexto.LUZ : EscenasSeptimo.BEL, h, Paso.CONTAR); }

    // --- Ayudas ----------------------------------------------------------------------------------------------

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }
    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }

    private void di(Predicate<Memoria> si, Plano p, int pausa, String clave) { l.add(toma(p, pausa, clave).cuando(si)); }

    /** Cada frase, con la cara de quien la dice. */
    private void hablan(Predicate<Memoria> si, int alFinal, String... claves) {
        for (int i = 0; i < claves.length; i++) {
            String k = claves[i];
            di(si, k.endsWith("daniel") ? aDaniel : k.endsWith("david") ? aDavid : dos, i == claves.length - 1 ? alFinal : 10, k);
        }
    }

    private void sentar(Marcha m) {
        c.abrir("hoguera");
        for (Hermano h : DOS) {
            double x = h == SEPULTURERO ? -LADO : LADO;
            cosa(c, m, s.p(x, 0, ATRAS + 0.1), Blocks.STRIPPED_DARK_OAK_WOOD, 0.8F, 0.42F, 0.6F);
            m.colocar(h, s.p(x, 0.02, ATRAS), s.p(0, 0, 0));
            m.representar(h, Movimiento.A_LA_MESA);
        }
        sonarles(m, SoundEvents.WOOD_PLACE, 0.8F, 0.6F);
    }

    private void levantar(Marcha m) {
        los(m, Movimiento.NINGUNO);
        s.colocar(m, SEPULTURERO, -LADO, ATRAS + 1, 0, 0);
        s.colocar(m, CAMPANERO, LADO, ATRAS + 1, 0, 0);
    }

    /** El fuego se encoge: chispas que caen en vez de subir. */
    private void seAgacha(Marcha m) {
        Vec3 p = s.p(0, 1.1, 0);
        m.mundo.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 24, 0.3, 0.2, 0.3, 0.01);
        sonarles(m, SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.5F);
        sonarles(m, SoundEvents.BELL_RESONATE, 0.8F, 0.5F);
    }

    private static Paso arde(Paso p) { return p.al(4, m -> sonarles(m, SoundEvents.CAMPFIRE_CRACKLE, 1.6F, 0.8F)).al(40, m -> sonarles(m, SoundEvents.CAMPFIRE_CRACKLE, 1.4F, 0.9F)); }

    /**
     * Le pregunta a quien le falte por decir algo; a los dos a la vez, si les falta a los dos. {@code falta} no puede cambiar con lo que se conteste.
     */
    private void preguntar(String id, String si, Predicate<Memoria> puede, Map<Hermano, Predicate<Memoria>> falta) {
        Map<Hermano, Duda> todas = new EnumMap<>(Hermano.class);
        for (Hermano h : DOS) {
            String quien = h == SEPULTURERO ? ".daniel" : ".david";
            todas.put(h, new Duda(texto(id + quien), List.of(new Opcion(si, texto(id + "." + si)), new Opcion(Paso.CALLAR, texto(id + "." + Paso.CALLAR)))));
        }
        Predicate<Memoria> a = falta.get(SEPULTURERO), b = falta.get(CAMPANERO);
        Vista daniel = Vista.de(aDaniel), david = Vista.de(aDavid);
        l.add(Paso.contar(id, todas).con(david, daniel).cuando(puede.and(a).and(b)));
        l.add(Paso.contar(id, Map.of(SEPULTURERO, todas.get(SEPULTURERO))).con(david, daniel).cuando(puede.and(a).and(b.negate())));
        l.add(Paso.contar(id, Map.of(CAMPANERO, todas.get(CAMPANERO))).con(david, daniel).cuando(puede.and(b).and(a.negate())));
    }

    // --- 1. Al calor -----------------------------------------------------------------------------------------

    private Escena alCalor() {
        l.add(arde(Paso.toma(80).negro(20, 0).con(Vista.de(lejos)).alEmpezar(this::sentar)));
        l.add(arde(toma(llama, 20, "brasas.1.nadie")));
        hablan(d -> true, 14, "brasas.2.david", "brasas.3.daniel", "brasas.4.david", "brasas.5.daniel");
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 30)).libre().con(Vista.de(corro)));
        elRio();
        loQueNoSeDijo();
        l.add(toma(corro, 24, "brasas.60.david").negro(0, 12));
        l.add(Paso.toma(6).negro(2, 0).con(Vista.de(corro)).alEmpezar(this::levantar));
        return new Escena("noveno.vigilia", l);
    }

    /** Quien conserva aquella tarde se la cuenta al que la empeñó. */
    private void elRio() {
        Predicate<Memoria> a = dice(EscenasCuarto.EMPENO, SEPULTURERO, EscenasCuarto.NADAR), b = dice(EscenasCuarto.EMPENO, CAMPANERO, EscenasCuarto.NADAR);
        hablan(a.and(b.negate()), 26, "brasas.10.david", "brasas.11.daniel", "brasas.12.david", "brasas.13.daniel", "brasas.14.david", "brasas.15.daniel");
        hablan(b.and(a.negate()), 26, "brasas.16.daniel", "brasas.17.david", "brasas.18.daniel", "brasas.19.david", "brasas.20.daniel", "brasas.21.david");
        hablan(a.and(b), 26, "brasas.22.daniel", "brasas.23.david", "brasas.24.daniel", "brasas.25.david");
    }

    private void loQueNoSeDijo() {
        Predicate<Memoria> a = d -> !Confesionario.dijoAqui(d, SEPULTURERO), b = d -> !Confesionario.dijoAqui(d, CAMPANERO), alguno = a.or(b);
        l.add(arde(toma(espaldas, 20, "brasas.30.nadie")).cuando(alguno));
        preguntar(CONFESION, Paso.CONFESAR, d -> d.vinculo() >= PALABRAS, Map.of(SEPULTURERO, a, CAMPANERO, b));
        hablan(dice(CONFESION, SEPULTURERO, Paso.CONFESAR), 30, "brasas.31.daniel", "brasas.32.david", "brasas.33.daniel", "brasas.34.david");
        hablan(dice(CONFESION, CAMPANERO, Paso.CONFESAR), 30, "brasas.35.david", "brasas.36.daniel", "brasas.37.david", "brasas.38.daniel", "brasas.39.david");
        hablan(dice(CONFESION, SEPULTURERO, Paso.CALLAR), 20, "brasas.40.daniel", "brasas.41.david", "brasas.42.nadie");
        hablan(dice(CONFESION, CAMPANERO, Paso.CALLAR), 20, "brasas.43.david", "brasas.44.daniel", "brasas.45.nadie");
        // sin decidir: no les ha salido
        di(a.and(d -> d.decision(CONFESION, SEPULTURERO) == null), aDaniel, 24, "brasas.46.nadie");
        di(b.and(d -> d.decision(CONFESION, CAMPANERO) == null), aDavid, 24, "brasas.47.nadie");
        hablan(alguno.negate(), 24, "brasas.48.daniel", "brasas.49.david", "brasas.50.daniel");
    }

    // --- 2. Los adioses --------------------------------------------------------------------------------------

    private Escena adioses() {
        l.add(arde(Paso.toma(60).negro(16, 0).con(Vista.de(corro)).alEmpezar(this::sentar)));
        medioNombre();
        seDespiden();
        alSalir();
        return new Escena("noveno.adioses", l);
    }

    private void medioNombre() {
        Predicate<Memoria> a = d -> !antes(d, SEPULTURERO), b = d -> !antes(d, CAMPANERO);
        Predicate<Memoria> luz = d -> compartio(d, SEPULTURERO), bel = d -> compartio(d, CAMPANERO), ahora = a.or(b).and(luz).and(bel);
        preguntar(NOMBRE, Paso.CONTAR, d -> true, Map.of(SEPULTURERO, a, CAMPANERO, b));
        hablan(dice(NOMBRE, SEPULTURERO, Paso.CONTAR), 14, "vela_final.1.daniel", "vela_final.2.daniel");
        hablan(dice(NOMBRE, SEPULTURERO, Paso.CONTAR).and(bel.negate()), 24, "vela_final.3.david", "vela_final.4.daniel", "vela_final.5.nadie");
        hablan(dice(NOMBRE, CAMPANERO, Paso.CONTAR), 14, "vela_final.6.david", "vela_final.7.daniel", "vela_final.8.david");
        hablan(dice(NOMBRE, CAMPANERO, Paso.CONTAR).and(luz.negate()), 24, "vela_final.9.david", "vela_final.10.daniel", "vela_final.11.nadie");
        // si a los dos les da por callar, cada uno se queda con lo suyo
        di(dice(NOMBRE, SEPULTURERO, Paso.CALLAR).and(bel.negate()), aDaniel, 20, "vela_final.12.nadie");
        di(dice(NOMBRE, CAMPANERO, Paso.CALLAR).and(luz.negate()), aDavid, 20, "vela_final.13.nadie");
        hablan(ahora, 10, "vela_final.14.daniel", "vela_final.15.david");
        l.add(toma(llama, 34, "vela_final.16.nadie").cuando(ahora).alEmpezar(this::seAgacha));
        Predicate<Memoria> yaEstaba = a.or(b).negate();
        hablan(yaEstaba, 6, "vela_final.17.daniel", "vela_final.18.david", "vela_final.19.daniel");
        l.add(toma(llama, 34, "vela_final.20.nadie").cuando(yaEstaba).alEmpezar(this::seAgacha));
    }

    private void seDespiden() {
        Predicate<Memoria> rodrigo = fue(EscenasPrimero.RODRIGO, EscenasPrimero.LIBRE), ines = fue("tercero.ines", EscenasTercero.NINA).or(fue("tercero.ines", Paso.DESACUERDO));
        Paso copla = toma(lejos, 20, "vela_final.30.nadie").cuando(rodrigo);
        for (int i = 0; i < EscenasNoveno.COPLA.length; i++) {
            float tono = (float) Math.pow(2, (EscenasNoveno.COPLA[i] - 12) / 12.0);
            copla.al(6 + i * 8, m -> sonarles(m, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.25F, tono));
        }
        l.add(copla);
        hablan(rodrigo, 20, "vela_final.31.daniel");

        Paso tonada = toma(espaldas, 24, "vela_final.32.nadie").cuando(EscenasTome.PERDONADO), otraVez = toma(aDavid, 40, "vela_final.35.nadie").cuando(EscenasTome.PERDONADO);
        EscenasCuarto.silba(tonada, 6, EscenasCuarto.BAJA);
        EscenasCuarto.silba(otraVez, 10, EscenasCuarto.SUBE);
        l.add(tonada);
        hablan(EscenasTome.PERDONADO, 20, "vela_final.33.david", "vela_final.34.daniel");
        l.add(otraVez);

        for (String k : List.of("vela_final.36.ines", "vela_final.37.david", "vela_final.38.ines", "vela_final.39.daniel", "vela_final.40.ines")) {
            Paso p = toma(k.endsWith("daniel") ? aDaniel : k.endsWith("david") ? aDavid : corro, k.endsWith("40.ines") ? 26 : 10, k).cuando(ines);
            l.add(k.endsWith("ines") ? p.alEmpezar(this::alumbra) : p);
        }

        Predicate<Memoria> ella = SIGUE.or(CALLADA);
        for (String k : List.of("vela_final.41.urraca", "vela_final.42.urraca", "vela_final.43.daniel", "vela_final.44.urraca", "vela_final.45.david", "vela_final.46.urraca")) {
            Paso p = toma(k.endsWith("daniel") ? aDaniel : k.endsWith("david") ? aDavid : corro, k.endsWith("46.urraca") ? 30 : 12, k).cuando(ella);
            l.add(k.endsWith("urraca") ? p.alEmpezar(this::alumbra) : p);
        }
        hablan(SE_QUEDO, 24, "vela_final.47.daniel", "vela_final.48.david");
    }

    /** Quien habla desde el Farol lo aviva un poco. */
    private void alumbra(Marcha m) { Efecto.en(m.mundo, Efecto.Clase.ANIMAS, s.p(-LADO - 0.7, 0.5, ATRAS), 0.5F); }

    private void alSalir() {
        l.add(arde(toma(dos, 10, "vela_final.50.daniel")));
        hablan(d -> true, 30, "vela_final.51.david", "vela_final.52.daniel", "vela_final.53.daniel");
        Predicate<Memoria> unidos = d -> d.vinculo() >= UNIDOS;
        hablan(unidos, 34, "vela_final.54.david", "vela_final.55.daniel", "vela_final.56.daniel");
        l.add(toma(corro, 24, "vela_final.57.nadie").negro(0, 24));

        // quien los mira dormir
        Plano desde = s.entre(0.9, 1.7, -4.6, 0, 1.2, 5, 0.3, 1.6, -3.6, 0, 1.2, 6);
        l.add(Paso.toma(110).negro(40, 16).con(Vista.de(desde)).alEmpezar(m -> {
            for (Hermano h : DOS) EscenasSegundo.notario(c, m, h, s.p(MIRA_X, 0, MIRA_Z), 0);
            sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 0.8F, 0.5F);
        }));
        l.add(toma(aDavid, 8, "vela_final.58.david").negro(14, 0).alEmpezar(m -> {
            Vec3 p = s.p(MIRA_X, 0, MIRA_Z);
            c.mundo().getEntitiesOfClass(Vecino.class, new AABB(p, p).inflate(2), v -> v.quien() == Vecino.Quien.NADIE).forEach(Vecino::discard);
            c.mundo().getEntitiesOfClass(Display.class, new AABB(p, p).inflate(2)).forEach(Display::discard);
        }));
        hablan(d -> true, 20, "vela_final.59.daniel", "vela_final.60.david");
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).libre().con(Vista.de(corro)));
        l.add(toma(corro, 24, "vela_final.61.david").negro(0, 12).alEmpezar(this::levantar));
    }
}
