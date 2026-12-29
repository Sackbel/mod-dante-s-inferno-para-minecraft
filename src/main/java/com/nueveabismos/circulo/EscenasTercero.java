package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Maestresala;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del tercer círculo; los textos, en {@code tercero/textos.txt}. */
final class EscenasTercero {
    static final String PAN = "tercero.pan", COMER = "comer", DEJAR = "dejar", INES = "tercero.ines", NINA = "ines", NUEVE = "nueve", HAMBRE = "tercero.hambre";
    static final int ALMAS_PAN = 100;
    private static final String PREMIO = "tercero.pan.premio";

    private EscenasTercero() {}

    static void apuntar() {
        Ganchos.escena("tercero.llegada", EscenasTercero::llegada);
        Ganchos.escena("tercero.arco", EscenasTercero::arco);
        Ganchos.escena("tercero.maestresala", EscenasTercero::maestresala);
        Ganchos.escena(PAN, EscenasTercero::pan);
        Ganchos.escena("tercero.sancha", EscenasTercero::sancha);
        Ganchos.escena(INES, EscenasTercero::compuertas);
        Ganchos.escena(HAMBRE, EscenasTercero::hambre);
        Ganchos.escena(CierreTercero.ID, c -> new CierreTercero(c).escena());
        // «java pan»: lo que gana quien ha comido, una sola vez aunque haya que volver a este punto
        Ganchos.accion("pan", () -> EscenasSegundo.deUnaVez((c, d) -> {
            if (c.progreso().vista(PREMIO)) return;
            for (ServerPlayer j : c.hermanos()) if (c.progreso().es(PAN, Hermano.de(j), COMER)) {
                j.setHealth(j.getMaxHealth());
                Efecto.sobre(j, Efecto.Clase.CURA, 1);
                Almas.dar(j, ALMAS_PAN);
            }
            c.progreso().oir(PREMIO);
        }));
    }

    // --- 1. Blando -------------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "ribera", 0, -9);
        Plano caen = s.entre(-3.8, 1.1, 4.6, 0, 0.5, 0, -3, 1.5, 3.8, 0, 0.9, 0), arriba = s.entre(0.4, 1.6, -4.4, 0, 6, 6, 0.2, 2.3, -4, 0, 2.6, 12), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0),
                dos = s.fijo(0, 2.1, 3.9, 0, 1.2, -0.2), valle = s.entre(0, 2.6, -5, 0, 2, 8, 0, 3.4, -4.4, 0, 2.6, 14);
        Predicate<Memoria> unida = d -> d.es(EscenasReina.ID, EscenasReina.UNIDA), rematada = d -> d.es(EscenasReina.ID, EscenasReina.REMATADA), rota = d -> d.es(EscenasReina.ID, Paso.DESACUERDO);
        return Escena.de("tercero.llegada",
                negro(44).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 6);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 6);
                    los(m, Movimiento.DORMIDO);
                }).al(24, m -> chapotea(m, s.p(-1.2, 0.2, 0), 0.6F)).al(34, m -> chapotea(m, s.p(1.2, 0.2, 0), 0.45F)),
                Paso.toma(80).negro(30, 0).con(Vista.de(caen)).al(34, m -> m.representar(SEPULTURERO, Movimiento.DESPIERTO)).al(50, m -> m.representar(CAMPANERO, Movimiento.DESPIERTO)),
                toma(caen, 8, "lodo.1.daniel", "lodo.2.david"),
                toma(dos, 14, "lodo.3.daniel", "lodo.4.urraca").alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0.6, 2);
                    s.colocar(m, CAMPANERO, 1.2, 0, -0.6, 2);
                }),
                toma(arriba, 10, "lodo.5.david"),
                toma(aDaniel, 10, "lodo.6.daniel").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.DAR)),
                toma(arriba, 16, "lodo.7.urraca"),
                toma(aDaniel, 8, "lodo.8.daniel"),
                toma(dos, 22, "lodo.9.urraca"),
                // lo que cada uno se ha traído del viento
                toma(aDaniel, 8, "lodo.10.daniel").cuando(unida),
                toma(aDavid, 18, "lodo.11.david").cuando(unida),
                toma(aDaniel, 8, "lodo.12.daniel").cuando(rematada),
                toma(aDavid, 18, "lodo.13.david").cuando(rematada),
                toma(aDaniel, 8, "lodo.14.daniel").cuando(rota),
                toma(aDavid, 18, "lodo.15.david").cuando(rota),
                toma(valle, 22, "lodo.16.david").negro(0, 12).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                }));
    }

    private static void chapotea(Marcha m, Vec3 p, float tono) {
        sonarles(m, SoundEvents.SLIME_BLOCK_BREAK, 1.6F, tono);
        sonarles(m, SoundEvents.PLAYER_BIG_FALL, 0.8F, tono);
        Efecto.en(m.mundo, Efecto.Clase.TIERRA, p, 0.8F);
    }

    // --- 2. El arco ------------------------------------------------------------------------------------

    private static Escena arco(Circulo c) {
        Plato s = new Plato(c, "arbol", 0, -8);
        Vec3 el = s.p(0, 0, 0), mano = s.p(-0.1, 1.2, -0.95);
        Plano todos = s.entre(-0.4, 2.7, -5.6, 0, 1.1, -0.4, -0.3, 2.4, -4.8, 0, 1.15, -0.4), aEl = s.entre(-0.3, 1.6, -3.3, 0, 1.2, 0, -0.2, 1.5, -2.7, 0, 1.25, 0), aDaniel = s.fijo(0.2, 1.6, -0.6, -1.9, 1.4, -1.9), aDavid = s.fijo(-1.5, 1.7, -0.5, 0.3, 1.5, -1.7),
                dedos = s.entre(1.6, 1.7, -0.9, 0, 1.3, -0.6, 1.3, 1.6, -0.8, 0, 1.3, -0.6);
        Display[] arco = new Display[1];
        return Escena.de("tercero.arco",
                toma(todos, 14, "arco.1.daniel").negro(12, 0).alEmpezar(m -> {
                    Tercero.arquero(c, el, 0);
                    s.colocar(m, SEPULTURERO, -1.9, -1.9, 0, 0);
                    s.colocar(m, CAMPANERO, 1.8, -2, 0, 0);
                }),
                toma(aEl, 14, "arco.2.urraca"),
                toma(aDaniel, 4, "arco.3.daniel"),
                toma(aEl, 18, "arco.4.urraca"),
                toma(dedos, 12, "arco.5.david").alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 0.1, -1.5, 0, 0);
                    m.representar(CAMPANERO, Movimiento.DAR);
                }),
                // dedo a dedo
                Paso.individual(CAMPANERO, Mando.mantener(Boton.ACCION, 34)).libre().con(Vista.de(dedos)).alEmpezar(m -> m.representar(CAMPANERO, Movimiento.SUJETAR)),
                Paso.toma(34).con(Vista.de(dedos)).al(1, m -> {
                    Tercero.arquero(c, el, 1);
                    arco[0] = c.utileria(Atrezo.objeto(m.mundo, mano, new ItemStack(Registros.ARCO.get()), new Quaternionf().rotateY(0.5F), 1));
                    sonarles(m, SoundEvents.CROSSBOW_LOADING_END.value(), 1.2F, 0.6F);
                    m.representar(CAMPANERO, Movimiento.DAR);
                }),
                // por fin puede dejarlo
                Paso.toma(76).con(Vista.de(aEl)).alEmpezar(m -> {
                    m.representar(CAMPANERO, Movimiento.NINGUNO);
                    // se lo guarda él
                    arco[0].discard();
                    s.colocar(m, CAMPANERO, 1.8, -2, 0, 0);
                }).al(16, m -> {
                    Tercero.arquero(c, el, 2);
                    ceniza(m, el.add(0, 1, 0), 24);
                    sonarles(m, SoundEvents.BASALT_BREAK, 1.2F, 0.5F);
                }).al(48, m -> {
                    Tercero.arquero(c, el, 3);
                    ceniza(m, el.add(0, 0.7, 0), 50);
                    Efecto.en(m.mundo, Efecto.Clase.ANIMAS, el.add(0, 0.8, 0), 1);
                    sonarles(m, SoundEvents.SAND_FALL, 1.6F, 0.6F);
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.2F, 0.8F);
                }),
                toma(todos, 18, "arco.6.urraca"),
                toma(aDaniel, 8, "arco.7.daniel"),
                toma(aDavid, 10, "arco.8.david").alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 0.3, -1.7, -1.9, -1.9);
                }),
                toma(aDaniel, 10, "arco.9.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.9, -1.9, 0.3, -1.7)),
                toma(aDavid, 24, "arco.10.david").negro(0, 12));
    }

    private static void ceniza(Marcha m, Vec3 p, int cuanta) { for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, p, cuanta, 0.4, 0.5, 0.02); }

    // --- 3. Los estaban esperando ------------------------------------------------------------------------

    private static Escena maestresala(Circulo c) {
        Plato s = new Plato(c, "comedor", 0, -21);
        Vec3 el = s.p(0, 0, 0.4);
        Plano entrada = s.entre(0, 3.3, -7.6, 0, 1.8, 0.4, 0, 3, -6.4, 0, 1.9, 0.4), aEl = s.entre(1.3, 1.5, -3, 0, 2.1, 0.4, 0.9, 1.5, -2.6, 0, 2.2, 0.4), cerca = s.entre(1.6, 2.9, -2, 0.1, 2.6, 0.4, 1.4, 2.8, -1.7, 0.1, 2.6, 0.4),
                aDaniel = s.fijo(0.4, 1.5, -1.9, -1.1, 1.45, -4), aDavid = s.fijo(-0.4, 1.6, -1.9, 1.1, 1.6, -4);
        Maestresala[] v = new Maestresala[1];
        return Escena.de("tercero.maestresala",
                toma(entrada, 12, "mesa.1.maestresala").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, -4, 0, 0.4);
                    s.colocar(m, CAMPANERO, 1.1, -4, 0, 0.4);
                    v[0] = c.utileria(Registros.MAESTRESALA.get().create(m.mundo));
                    v[0].setNoAi(true);
                    v[0].setInvulnerable(true);
                    v[0].moveTo(el.x, el.y, el.z, 180, 0);
                    v[0].setYBodyRot(180);
                    v[0].setYHeadRot(180);
                    m.mundo.addFreshEntity(v[0]);
                }),
                toma(aDaniel, 6, "mesa.2.daniel"),
                toma(aEl, 12, "mesa.3.maestresala"),
                toma(aDaniel, 16, "mesa.4.daniel"),
                toma(cerca, 12, "mesa.5.maestresala"),
                toma(aDavid, 8, "mesa.6.david"),
                toma(aEl, 14, "mesa.7.maestresala"),
                toma(aDaniel, 10, "mesa.8.urraca"),
                toma(aEl, 8, "mesa.9.maestresala").alEmpezar(m -> v[0].posar(Accion.CONJURAR)),
                // una reverencia, y ya no está
                Paso.toma(60).negro(0, 12).con(Vista.de(entrada)).al(2, m -> v[0].posar(Accion.ESCRIBIR)));
    }

    // --- 4. Lo único limpio ------------------------------------------------------------------------------

    private static Escena pan(Circulo c) {
        Plato s = new Plato(c, "panera", 0, -2);
        Plano todos = s.entre(-4.2, 2.7, -4.8, 0, 1.2, 1, -3.6, 2.4, -4.2, 0, 1.2, 0.8), hogazas = s.entre(0, 2.4, -0.8, 0, 1.6, 1.8, 0, 2.2, -0.4, 0, 1.6, 1.8), aDaniel = s.fijo(0.2, 1.6, 0.7, -1.1, 1.45, -1.2), aDavid = s.fijo(-0.2, 1.7, 0.7, 1.1, 1.6, -1.2),
                dos = s.fijo(0, 2.4, 2.5, 0, 1.3, -1.3);
        Predicate<Memoria> daniel = d -> d.es(PAN, SEPULTURERO, COMER), david = d -> d.es(PAN, CAMPANERO, COMER), ninguno = d -> !daniel.test(d) && !david.test(d), ambos = daniel.and(david),
                soloDaniel = daniel.and(david.negate()), soloDavid = david.and(daniel.negate());
        Display[] h = new Display[2];
        Paso comen = Paso.toma(56).con(Vista.de(dos)).cuando(ninguno.negate());
        for (int i = 0; i < 2; i++) {
            int cual = i;
            comen.al(4, m -> {
                if (!m.es(PAN, DOS[cual], COMER)) return;
                h[cual].discard();
                m.representar(DOS[cual], Movimiento.DAR);
            });
            for (int t = 14; t < 50; t += 9) comen.al(t, m -> {
                if (!m.es(PAN, DOS[cual], COMER)) return;
                sonarles(m, SoundEvents.GENERIC_EAT, 0.9F, 0.75F + cual * 0.2F);
                for (Hermano x : DOS) motas(m, x, ParticleTypes.SOUL, m.jugador(DOS[cual]).position().add(0, 1.5, 0), 2, 0.12, 0.08, 0.02);
            });
            comen.al(50, m -> { if (m.es(PAN, DOS[cual], COMER)) sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1, 1.3F); });
        }
        return Escena.de(PAN,
                toma(todos, 14, "pan.1.daniel", "pan.2.david").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, -1.2, 0, 4);
                    s.colocar(m, CAMPANERO, 1.1, -1.2, 0, 4);
                    for (int i = 0; i < 2; i++) h[i] = c.utileria(Atrezo.objeto(m.mundo, s.p(i == 0 ? -0.7 : 0.7, 1.75, 1.6), new ItemStack(Items.BREAD), new Quaternionf().rotateY(i == 0 ? 0.3F : -0.3F), 0.9F));
                }),
                toma(aDaniel, 10, "pan.3.daniel"),
                toma(hogazas, 14, "pan.4.urraca"),
                Paso.toma(44).con(Vista.de(hogazas)).al(12, m -> {
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.7F);
                    for (Hermano x : DOS) motas(m, x, ParticleTypes.SOUL, s.p(0, 1.8, 1.5), 3, 0.5, 0.1, 0.02);
                }),
                toma(aDaniel, 8, "pan.5.daniel"),
                toma(aDavid, 8, "pan.6.david"),
                toma(hogazas, 14, "pan.7.urraca"),
                Paso.secreto(PAN, DEJAR, texto(PAN), new Opcion(COMER, texto("tercero.pan.comer")), new Opcion(DEJAR, texto("tercero.pan.dejar"))).con(Vista.de(hogazas)),
                comen,
                toma(aDaniel, 8, "pan.8.daniel").cuando(ninguno),
                toma(aDavid, 14, "pan.9.david").cuando(ninguno),
                toma(dos, 18, "pan.10.urraca").cuando(ninguno).al(4, m -> sonarles(m, SoundEvents.RAVAGER_AMBIENT, 0.5F, 1.5F)),
                toma(aDavid, 4, "pan.11.david").cuando(soloDaniel).alEmpezar(m -> mirarse(m, s)),
                toma(aDaniel, 14, "pan.12.daniel").cuando(soloDaniel),
                toma(aDavid, 18, "pan.13.david").cuando(soloDaniel),
                toma(aDaniel, 4, "pan.14.daniel").cuando(soloDavid).alEmpezar(m -> mirarse(m, s)),
                toma(aDavid, 8, "pan.15.david").cuando(soloDavid),
                toma(aDaniel, 20, "pan.16.daniel").cuando(soloDavid),
                toma(aDaniel, 8, "pan.17.daniel").cuando(ambos),
                toma(aDavid, 14, "pan.18.david").cuando(ambos),
                toma(dos, 22, "pan.19.urraca").cuando(ambos),
                Paso.toma(24).negro(0, 14).con(Vista.de(todos)));
    }

    private static void mirarse(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.1, -1.2, 1.1, -1);
        s.colocar(m, CAMPANERO, 1.1, -1.2, -1.1, -1);
    }

    // --- 5. En la ermita ---------------------------------------------------------------------------------

    /** Los que van con Sancha, los pequeños primero. */
    private static final Quien[] SUYOS = {Quien.NINO, Quien.NINA, Quien.MUJER, Quien.HOMBRE, Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE, Quien.MUJER};

    private static Vecino vecino(Circulo c, Quien quien, Vec3 p, Vec3 mira) { return c.utileria(Compania.vecino(c, quien, p, mira, Postura.DE_PIE)); }

    private static Escena sancha(Circulo c) {
        Plato s = new Plato(c, "ermita", 0, 11);
        Plano todos = s.entre(-3.4, 2.7, -4.8, 0.2, 1.1, 2, -2.8, 2.4, -4, 0.2, 1.1, 2), aSancha = s.fijo(-0.3, 1.65, -0.8, 0.6, 1.4, 1.9), aInes = s.entre(0.4, 1.2, -0.6, -0.8, 0.85, 1.6, 0.2, 1.1, -0.2, -0.8, 0.9, 1.6),
                aDaniel = s.fijo(0, 1.6, 1.2, -1.2, 1.4, -0.9), aDavid = s.fijo(-0.1, 1.7, 1.2, 1.2, 1.55, -0.9), fondo = s.entre(0, 2, -4.6, 0, 1.6, 6, 0, 1.9, -3.4, 0, 1.6, 6);
        var p = c.progreso();
        // quién comió se sabe desde hace rato: aquí ya no cambia
        boolean daniel = p.es(PAN, SEPULTURERO, COMER), david = p.es(PAN, CAMPANERO, COMER);
        String vela = p.decision("prologo.vela");
        double[][] sitio = {{1.5, 2.9}, {0.4, 3.1}, {-3.2, 4.3}, {-2, 5}, {-0.7, 5.3}, {0.8, 5.2}, {2.1, 5}, {3.3, 4.4}};
        List<Vecino> gente = new ArrayList<>();
        Vecino[] v = new Vecino[2];
        List<Paso> l = new ArrayList<>();
        l.add(toma(todos, 14, "horno.1.sancha").negro(14, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, -0.9, 0, 2);
            s.colocar(m, CAMPANERO, 1.2, -0.9, 0, 2);
            v[0] = vecino(c, Quien.SANCHA, s.p(0.6, 0, 1.9), s.p(0, 0, -1));
            v[0].mirar(m.jugador(SEPULTURERO));
            v[1] = vecino(c, Quien.INES, s.p(-0.8, 0, 1.6), s.p(0, 0, -1));
            v[1].vela(!"cogida".equals(vela));
            v[1].mirar(m.jugador(CAMPANERO));
            for (int i = 0; i < SUYOS.length; i++) gente.add(vecino(c, SUYOS[i], s.p(sitio[i][0], 0, sitio[i][1]), s.p(0, 0, -1)));
        }));
        l.add(toma(aDaniel, 6, "horno.2.daniel"));
        l.add(toma(aSancha, 14, "horno.3.sancha"));
        l.add(toma(aDavid, 4, "horno.4.david").alEmpezar(m -> v[0].mirar(m.jugador(CAMPANERO))));
        l.add(toma(fondo, 18, "horno.5.sancha"));
        l.add(toma(aInes, 10, "horno.6.ines"));
        l.add(toma(aDavid, 10, "horno.7.david"));
        if (vela != null) l.add(toma(aInes, 14, vela.equals("cogida") ? "horno.8.ines" : "horno.9.ines").alEmpezar(m -> v[1].mirar(m.jugador(SEPULTURERO))));
        l.add(toma(aInes, 10, "horno.10.ines").alEmpezar(m -> v[1].mirar(m.jugador(CAMPANERO))));
        l.add(toma(aDavid, 8, "horno.11.david"));
        // uno de los dos mira al suelo
        l.add(toma(aInes, 22, "horno.12.ines").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, -0.9, -3, 0.4)));
        if (daniel || david) {
            l.add(toma(aSancha, 12, daniel && david ? "horno.14.sancha" : "horno.13.sancha").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, -0.9, 0, 2)));
            l.add(toma(daniel && david ? todos : daniel ? aDaniel : aDavid, 12, daniel && david ? "horno.17.losdos" : daniel ? "horno.15.daniel" : "horno.16.david"));
            l.add(toma(aSancha, 24, "horno.18.sancha"));
        } else {
            l.add(toma(aSancha, 10, "horno.19.sancha").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, -0.9, 0, 2)));
            l.add(toma(aSancha, 14, "horno.20.sancha"));
        }
        l.add(toma(aInes, 6, "horno.21.ines").alEmpezar(m -> retumba(m, s.p(0, 0, 3), 0.5F)));
        l.add(toma(aSancha, 0, "horno.22.sancha").alEmpezar(m -> {
            retumba(m, s.p(0, 0, 3), 0.8F);
            v[0].encarar(s.p(0, 0, 6));
        }));
        // el suelo se los traga
        Paso cae = Paso.toma(64).con(Vista.de(fondo)).alEmpezar(m -> {
            retumba(m, s.p(0, 0, 4), 1.2F);
            sonarles(m, SoundEvents.WARDEN_AMBIENT, 1.4F, 0.4F);
            gente.add(v[0]);
            gente.add(v[1]);
            for (Vecino g : gente) g.andar(0.07, g.position().add(0, -3.4, 0.4));
        });
        for (int t = 2; t < 50; t += 4) cae.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.ITEM_SLIME, s.p(0, 0.2, 3.8), 14, 2, 0.1, 0.05); });
        l.add(cae.al(52, m -> {
            gente.forEach(Vecino::discard);
            retumba(m, s.p(0, 0, 4), 1);
            sonarles(m, SoundEvents.PLAYER_BURP, 1.6F, 0.4F);
        }));
        l.add(toma(aDaniel, 8, "horno.23.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -0.8, 0.2, 0, 4)));
        l.add(toma(fondo, 10, "horno.24.urraca"));
        l.add(toma(fondo, 14, "horno.25.david").negro(0, 12));
        return new Escena("tercero.sancha", l);
    }

    private static void retumba(Marcha m, Vec3 p, float fuerza) {
        Efecto.en(m.mundo, Efecto.Clase.PISOTON, p, fuerza);
        sonarles(m, SoundEvents.RAVAGER_ROAR, fuerza, 0.4F);
        sonarles(m, SoundEvents.SLIME_BLOCK_BREAK, 1.4F, 0.4F);
    }

    // --- 6. Dos bocas --------------------------------------------------------------------------------------

    /** El labio de arriba de una compuerta, que baja entre los hermanos y quien está detrás. */
    private static final class Labio {
        private static final int TIRAS = 6;
        private static final double ABIERTA = 4.6;
        private final List<Display> carne = new ArrayList<>(), dientes = new ArrayList<>();

        void poner(Circulo c, Marcha m, Vec3 centro) {
            BlockState[] que = {Registros.CARNE.get().defaultBlockState(), Registros.MUCOSA.get().defaultBlockState()};
            for (int i = 0; i < TIRAS; i++) {
                Vec3 p = centro.add(0, 0, (i - TIRAS / 2.0 + 0.5) * 2);
                // ya arriba: si se levantara después de salir, con retraso de red se vería cerrada
                float y = alto(i, ABIERTA);
                carne.add(c.utileria(Atrezo.bloque(m.mundo, p, que[i % 2], new Vector3f(-0.6F, y, -1), new Vector3f(1.2F, 7, 2))));
                dientes.add(c.utileria(Atrezo.bloque(m.mundo, p, Blocks.BONE_BLOCK.defaultBlockState(), new Vector3f(-0.3F, y - 0.55F, -0.3F), new Vector3f(0.6F))));
            }
        }

        private static float alto(int i, double alto) { return (float) alto + (alto > 0.5 ? (i * 5 % 3) * 0.16F : 0); }

        void bajar(double alto, int ticks) {
            for (int i = 0; i < carne.size(); i++) {
                float y = alto(i, alto);
                Atrezo.mover(carne.get(i), new Vector3f(-0.6F, y, -1), new Quaternionf(), new Vector3f(1.2F, 7, 2), ticks);
                Atrezo.mover(dientes.get(i), new Vector3f(-0.3F, y - 0.55F, -0.3F), new Quaternionf(), new Vector3f(0.6F, 0.6F, 0.6F), ticks);
            }
        }
    }

    private static void cierra(Marcha m, Labio l, Vec3 p) {
        l.bajar(0, 5);
        Efecto.en(m.mundo, Efecto.Clase.PISOTON, p, 1.2F);
        sonarles(m, SoundEvents.SLIME_BLOCK_BREAK, 2, 0.4F);
        sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 1.6F, 0.5F);
    }

    private static final double[][] TRAS = {{-17.2, -1.1}, {-17.3, 1.7}, {-18.6, -1.8}, {-18.5, -3.4}, {-18.7, 0.2}, {-18.7, 1.9}, {-18.3, 4}, {-17.6, 5}};
    private static final double[][] FUERA = {{-9.4, -1.2}, {-9.2, 1.5}, {-10.6, -2.4}, {-11.2, 2.8}, {-11.6, -3.2}, {-11.9, 0.9}, {-12.4, 3.6}, {-12.6, -1.4}};

    private static Escena compuertas(Circulo c) {
        Plato s = new Plato(c, "compuertas", 0, 0);
        Vec3 ella = s.p(11.4, 0, 0), luz = s.p(10.5, 1, 0.1), bocaIzquierda = s.p(15.2, 0, 0), bocaDerecha = s.p(-15.2, 0, 0);
        Plano aInes = s.entre(11, 1.4, 1.4, 17.3, 0.9, 0, 12, 1.3, 1, 17.3, 0.9, 0), aSancha = s.entre(-11, 2, 0.5, -17.4, 1.2, 0.2, -12, 1.8, 0.4, -17.4, 1.2, 0.2), dos = s.entre(0, 2.1, -4.6, 0, 1.4, 0, 0, 1.9, -4, 0, 1.4, 0),
                aDaniel = s.fijo(3, 1.5, -1.1, 0.9, 1.45, 0), aDavid = s.fijo(-3, 1.6, -1.1, -0.9, 1.6, 0), sujetanIzquierda = s.entre(8.6, 2.2, -4, 14.6, 1.4, 0, 9.4, 2, -3.6, 14.6, 1.4, 0), sujetanDerecha = s.entre(-8.6, 2.2, -4, -14.6, 1.4, 0, -9.4, 2, -3.6, -14.6, 1.4, 0);
        Plano ellaCerca = s.entre(9.6, 1.3, 1, 11.4, 0.95, 0, 9.9, 1.25, 0.8, 11.4, 0.95, 0), davidAlli = s.fijo(11.6, 1.6, 0.8, 9.8, 1.6, -1.6), alFarol = s.entre(11.8, 1.5, 1.8, 10.5, 1.1, 0.1, 11.3, 1.35, 1.3, 10.5, 1.1, 0.1),
                fuera = s.entre(-5.4, 2.2, -4.2, -10.4, 1.1, 0.4, -6, 2, -3.6, -10.4, 1.1, 0.4), sanchaCerca = s.fijo(-6.9, 1.6, 0.9, -8.6, 1.4, 0), davidAqui = s.fijo(-8.4, 1.7, 1, -6.6, 1.6, -0.6);
        // desde lejos: cerrada, una boca es más que una pared
        Plano cierraIzquierda = s.entre(5.6, 2.9, 1.6, 15, 2, 0, 5, 2.9, 1.6, 15, 2, 0), cierraDerecha = s.entre(-5.6, 2.9, 1.6, -15, 2, 0, -5, 2.9, 1.6, -15, 2, 0);
        Predicate<Memoria> nina = d -> d.es(INES, NINA), nueve = d -> d.es(INES, NUEVE), partidos = d -> d.es(INES, Paso.DESACUERDO), conElla = nina.or(partidos);
        Labio izquierda = new Labio(), derecha = new Labio();
        List<Vecino> suyos = new ArrayList<>();
        Vecino[] v = new Vecino[2];
        Display[] farol = new Display[1];
        List<Paso> l = new ArrayList<>();
        l.add(toma(aInes, 10, "dosbocas.1.ines").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 0.9, 0, 9, 0);
            s.colocar(m, CAMPANERO, -0.9, 0, -9, 0);
            v[0] = vecino(c, Quien.INES, s.p(17.3, 0, 0), s.p(0, 0, 0));
            v[0].mirar(m.jugador(SEPULTURERO));
            v[1] = vecino(c, Quien.SANCHA, s.p(-17.1, 0, 0.4), s.p(0, 0, 0));
            v[1].mirar(m.jugador(CAMPANERO));
            for (int i = 0; i < SUYOS.length; i++) suyos.add(vecino(c, SUYOS[i], s.p(TRAS[i][0], 0, TRAS[i][1]), s.p(0, 0, 0)));
            izquierda.poner(c, m, bocaIzquierda);
            derecha.poner(c, m, bocaDerecha);
        }).al(8, m -> {
            izquierda.bajar(2.9, 360);
            derecha.bajar(2.9, 360);
        }));
        l.add(toma(aDaniel, 12, "dosbocas.2.daniel"));
        l.add(toma(aSancha, 6, "dosbocas.3.sancha").alEmpezar(m -> retumba(m, bocaDerecha, 0.5F)));
        l.add(toma(aDavid, 4, "dosbocas.4.david"));
        l.add(toma(aSancha, 10, "dosbocas.5.sancha"));
        l.add(toma(dos, 14, "dosbocas.6.daniel", "dosbocas.7.david").alEmpezar(m -> retumba(m, s.p(0, 0, 3), 0.5F)));
        l.add(toma(aInes, 14, "dosbocas.8.ines"));
        l.add(Paso.acuerdo(INES, texto(INES), new Opcion(NINA, texto("tercero.ines.ines")), new Opcion(NUEVE, texto("tercero.ines.nueve"))).con(Vista.de(dos)));

        // la niña
        l.add(sujetan(s, 1, sujetanIzquierda, izquierda).cuando(nina));
        l.add(toma(aSancha, 14, "dosbocas.9.sancha").cuando(nina).alEmpezar(m -> {
            sale(v[0], ella, s.p(0, 0, 0));
            derecha.bajar(1.75, Lectura.ticks("dosbocas.9.sancha") + 10);
        }));
        l.add(pierden(derecha, bocaDerecha, cierraDerecha, suyos, 0, v, 1).cuando(nina));
        l.add(toma(ellaCerca, 14, "dosbocas.10.ines").cuando(nina).alEmpezar(m -> {
            conLaNina(m, s, v[0], ella);
            izquierda.bajar(0, 30);
        }));
        l.add(toma(davidAlli, 12, "dosbocas.11.david").cuando(nina));
        l.add(toma(ellaCerca, 20, "dosbocas.12.ines").cuando(nina));

        // los nueve
        l.add(sujetan(s, -1, sujetanDerecha, derecha).cuando(nueve));
        l.add(toma(aInes, 20, "dosbocas.13.ines").cuando(nueve).alEmpezar(m -> {
            sale(v[1], s.p(-8.6, 0, 0), s.p(0, 0, 0));
            for (int i = 0; i < SUYOS.length; i++) sale(suyos.get(i), s.p(FUERA[i][0], 0, FUERA[i][1]), s.p(0, 0, 0));
            izquierda.bajar(1.35, Lectura.ticks("dosbocas.13.ines") + 14);
        }));
        l.add(pierden(izquierda, bocaIzquierda, cierraIzquierda, List.of(), 0, v, 0).cuando(nueve));
        l.add(toma(sanchaCerca, 12, "dosbocas.14.sancha").cuando(nueve).alEmpezar(m -> {
            conSancha(m, s, v[1], suyos, SUYOS.length);
            derecha.bajar(0, 30);
        }));
        l.add(toma(davidAqui, 10, "dosbocas.15.david").cuando(nueve));
        l.add(toma(sanchaCerca, 24, "dosbocas.16.sancha").cuando(nueve));
        l.add(duermen(toma(fuera, 40, "dosbocas.17.daniel"), Lectura.ticks("dosbocas.17.daniel"), suyos, SUYOS.length, v).cuando(nueve));
        l.add(toma(dos, 30, "dosbocas.18.urraca").cuando(nueve).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 0.9, 0, 9, 0);
            s.colocar(m, CAMPANERO, -0.9, 0, 0, -6);
        }));

        // cada uno a la suya
        l.add(toma(dos, 0, "dosbocas.19.daniel", "dosbocas.20.david").cuando(partidos));
        l.add(Paso.cadaUno(Mando.mantener(Boton.ACCION, 40), Mando.mantener(Boton.ACCION, 40)).libre().con(Vista.de(sujetanIzquierda), Vista.de(sujetanDerecha)).cuando(partidos).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 13.9, 0, 18, 0);
            s.colocar(m, CAMPANERO, -13.9, 0, -18, 0);
            los(m, Movimiento.SUJETAR);
            izquierda.bajar(2, 8);
            derecha.bajar(2, 8);
        }));
        l.add(toma(sujetanDerecha, 20, "dosbocas.21.sancha").cuando(partidos).alEmpezar(m -> {
            sale(v[0], ella, s.p(0, 0, 0));
            sale(v[1], s.p(-8.6, 0, 0), s.p(0, 0, 0));
            for (int i = 0; i < SALVAN; i++) sale(suyos.get(i), s.p(FUERA[i][0], 0, FUERA[i][1]), s.p(0, 0, 0));
            m.representar(CAMPANERO, Movimiento.SUJETAR);
        }).al(30, m -> m.representar(CAMPANERO, Movimiento.SUJETAR)));
        l.add(pierden(derecha, bocaDerecha, cierraDerecha, suyos, SALVAN, v, -1).cuando(partidos).al(2, m -> izquierda.bajar(0, 20)));
        l.add(toma(davidAqui, 8, "dosbocas.22.david").cuando(partidos).alEmpezar(m -> conSancha(m, s, v[1], suyos, SALVAN)));
        l.add(duermen(toma(sanchaCerca, 40, "dosbocas.23.sancha"), Lectura.ticks("dosbocas.23.sancha") + 6, suyos, SALVAN, v).cuando(partidos));
        l.add(toma(alLado(s), 8, "dosbocas.24.daniel").cuando(partidos).alEmpezar(m -> conLaNina(m, s, v[0], ella)));
        l.add(toma(ellaCerca, 26, "dosbocas.25.ines").cuando(partidos));
        l.add(toma(ellaCerca, 24, "dosbocas.26.ines").cuando(partidos));

        // al farol
        l.add(toma(alFarol, 6, "dosbocas.27.daniel").cuando(conElla).alEmpezar(m -> {
            farol[0] = c.utileria(Atrezo.bloque(m.mundo, luz, Blocks.SOUL_LANTERN.defaultBlockState(), new Vector3f(-0.4F, -0.2F, -0.4F), new Vector3f(0.8F)));
            m.representar(SEPULTURERO, Movimiento.DAR);
        }));
        l.add(entra(v, ella, luz, Paso.toma(56).con(Vista.de(alFarol))).cuando(conElla));
        l.add(toma(alFarol, 6, "dosbocas.28.ines").cuando(conElla).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.DAR)));
        l.add(toma(alFarol, 26, "dosbocas.29.urraca").cuando(conElla));
        l.add(Paso.toma(24).negro(0, 14).alEmpezar(m -> {
            if (farol[0] != null) farol[0].discard();
        }).al(20, m -> {
            s.colocar(m, SEPULTURERO, -1, 2, -1, 9);
            s.colocar(m, CAMPANERO, 1, 2, 1, 9);
        }));
        return new Escena(INES, l);
    }

    /** Los que saca David cuando está solo, además de Sancha. */
    private static final int SALVAN = 4;

    private static Plano alLado(Plato s) { return s.fijo(12.2, 1.6, 1.4, 9.9, 1.3, 0); }

    private static void sale(Vecino v, Vec3 donde, Vec3 mira) {
        // por debajo del labio y en línea recta
        v.encarar(mira);
        v.andar(0.14, donde);
    }

    private static void quieto(Vecino v, Vec3 donde, Vec3 mira) {
        v.andar(0.14);
        v.setPos(donde);
        v.encarar(mira);
    }

    /** Los dos debajo de la misma compuerta. */
    private static Paso sujetan(Plato s, int lado, Plano plano, Labio labio) {
        return Paso.aLaVez(Mando.mantener(Boton.ACCION, 40)).libre().con(Vista.de(plano)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 13.9 * lado, 1.6, 18 * lado, 1.6);
            s.colocar(m, CAMPANERO, 13.9 * lado, -1.6, 18 * lado, -1.6);
            los(m, Movimiento.SUJETAR);
            labio.bajar(2.1, 8);
            retumba(m, s.p(15 * lado, 0, 0), 0.8F);
        });
    }

    /** La otra se cierra del todo, y los que quedaban detrás ya no están. {@code cual}: además, ese; -1, nadie más. */
    private static Paso pierden(Labio labio, Vec3 boca, Plano plano, List<Vecino> suyos, int desde, Vecino[] v, int cual) {
        return Paso.toma(58).con(Vista.de(plano)).al(4, m -> cierra(m, labio, boca)).al(14, m -> {
            for (int i = desde; i < suyos.size(); i++) suyos.get(i).discard();
            if (cual >= 0) v[cual].discard();
        }).al(30, m -> sonarles(m, SoundEvents.PLAYER_BURP, 0.8F, 0.4F));
    }

    private static void conLaNina(Marcha m, Plato s, Vecino ella, Vec3 donde) {
        s.colocar(m, SEPULTURERO, 9.8, 0, 11.4, 0);
        s.colocar(m, CAMPANERO, 9.8, -1.6, 11.4, 0);
        quieto(ella, donde, s.p(9.8, 0, 0));
        ella.mirar(m.jugador(SEPULTURERO));
    }

    private static void conSancha(Marcha m, Plato s, Vecino sancha, List<Vecino> suyos, int cuantos) {
        s.colocar(m, CAMPANERO, -6.6, -0.6, -8.6, 0);
        // si está en la otra punta, allí sigue
        if (cuantos == SUYOS.length) s.colocar(m, SEPULTURERO, -6.8, 1.3, -8.6, 0);
        quieto(sancha, s.p(-8.6, 0, 0), s.p(-6.6, 0, -0.6));
        sancha.mirar(m.jugador(CAMPANERO));
        for (int i = 0; i < cuantos; i++) quieto(suyos.get(i), s.p(FUERA[i][0], 0, FUERA[i][1]), s.p(-6.6, 0, 0));
    }

    /** Uno a uno, se vuelven a casa. */
    private static Paso duermen(Paso p, int desde, List<Vecino> suyos, int cuantos, Vecino[] v) {
        for (int i = 0; i <= cuantos; i++) {
            int cual = i;
            p.al(desde + i * 3, m -> {
                Vecino g = cual < cuantos ? suyos.get(cual) : v[1];
                for (double h = 0.3; h < 1.8; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, g.position().add(0, h, 0), 0.7F);
                sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1, 0.9F + cual * 0.05F);
                g.discard();
            });
        }
        return p;
    }

    private static Paso entra(Vecino[] v, Vec3 ella, Vec3 luz, Paso p) {
        p.al(6, m -> {
            sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 1.4F);
            for (double h = 0.2; h < 1.2; h += 0.3) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, ella.add(0, h, 0), 0.6F);
            v[0].discard();
        });
        for (int t = 7; t < 38; t++) {
            double k = (t - 7) / 31.0;
            p.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL_FIRE_FLAME, ella.add(0, 0.7, 0).lerp(luz, k).add(0, Math.sin(k * Math.PI) * 0.6, Math.sin(k * 14) * 0.2), 3, 0.05, 0.05, 0.01); });
        }
        return p.al(38, m -> {
            Efecto.en(m.mundo, Efecto.Clase.LUZ, luz, 3);
            sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 1.5F);
        });
    }

    // --- 7. En ayunas --------------------------------------------------------------------------------------

    /** Uno habla con quien solo él ve. El otro, a unos pasos y de espaldas, habla con quien lleva en el Farol. Las dos pantallas duran lo mismo. */
    private static Escena hambre(Circulo c) {
        Plato s = new Plato(c, "nido", 0, 4);
        Vec3 alli = s.p(-7, 0, 7.4), llama = s.p(8, 0.4, -4.1);
        Plano aNadie = s.entre(-6, 1.7, 2.6, -7, 1.2, 7.4, -6.3, 1.6, 3.8, -7, 1.2, 7.4), contraEl = s.entre(-8.4, 1.5, 6.2, -7, 1.5, 3.4, -8.1, 1.55, 5.7, -7, 1.55, 3.4), bajo = s.entre(-4.6, 0.8, 5.4, -7, 1.1, 7.2, -5, 0.7, 5.1, -7, 1.1, 7.2);
        Plano junto = s.entre(9.8, 1.3, -5.2, 8, 0.8, -3, 9.4, 1.2, -5, 8, 0.8, -3), farolillo = s.entre(8.7, 1, -2.6, 8, 0.5, -4.1, 8.4, 0.9, -2.9, 8, 0.5, -4.1), cara = s.fijo(7, 0.9, -4.6, 8, 0.95, -2.6), lejos = s.entre(9.4, 1.7, -4.2, -7, 1.5, 3.4, 9, 1.7, -3.9, -7, 1.5, 3.4);
        Plano dos = s.fijo(-3.4, 2.1, -3.4, -4.4, 1.3, 1), aDaniel = s.fijo(-5.6, 1.6, 2.1, -3.6, 1.45, 0.8), aDavid = s.fijo(-3.6, 1.7, 1.8, -5.2, 1.6, 0);
        String destino = c.progreso().decision(INES);
        String[][] otras = NUEVE.equals(destino) ? new String[][] {{"ayunas.16.daniel", "ayunas.17.urraca"}, {"ayunas.18.daniel", "ayunas.19.urraca"}, {"ayunas.20.daniel"}, {"ayunas.21.urraca"}}
                : Paso.DESACUERDO.equals(destino) ? new String[][] {{"ayunas.8.ines", "ayunas.9.daniel", "ayunas.10.urraca"}, {"ayunas.13.ines"}, {"ayunas.14.daniel"}, {"ayunas.15.ines"}}
                : new String[][] {{"ayunas.8.ines", "ayunas.9.daniel", "ayunas.10.urraca"}, {"ayunas.11.ines"}, {"ayunas.12.daniel"}, {}};
        Display[] farol = new Display[1];
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(44).negro(14, 0).con(Vista.de(farolillo), Vista.de(contraEl)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 8, -2.6, 8, -6);
            m.representar(SEPULTURERO, Movimiento.SENTADO);
            s.colocar(m, CAMPANERO, -7, 3.4, -7, 8);
            farol[0] = c.utileria(Atrezo.bloque(m.mundo, llama, Blocks.SOUL_LANTERN.defaultBlockState(), new Vector3f(-0.4F, -0.4F, -0.4F), new Vector3f(0.8F)));
        }).al(30, m -> {
            sonarle(m, CAMPANERO, SoundEvents.WOODEN_TRAPDOOR_OPEN, 0.9F, 0.8F);
            EscenasSegundo.notario(c, m, CAMPANERO, alli, 0);
        }));
        l.add(aparte(farolillo, aNadie, otras[0], "ayunas.1.notario", "ayunas.2.david"));
        l.add(aparte(junto, bajo, otras[1], "ayunas.3.notario"));
        l.add(aparte(cara, contraEl, otras[2], "ayunas.4.david", "ayunas.5.notario"));
        l.add(aparte(farolillo, aNadie, otras[3], "ayunas.6.david", "ayunas.7.notario"));
        l.add(aparte(lejos, bajo, new String[] {"ayunas.22.daniel", "ayunas.23.urraca"}));
        l.add(Paso.toma(34).con(Vista.de(dos)).alEmpezar(m -> {
            c.mundo().getEntitiesOfClass(Vecino.class, new AABB(alli, alli).inflate(3), v -> v.quien() == Quien.NADIE).forEach(Vecino::discard);
            c.mundo().getEntitiesOfClass(Display.class, new AABB(alli, alli).inflate(4)).forEach(Display::discard);
            farol[0].discard();
            m.representar(SEPULTURERO, Movimiento.NINGUNO);
            s.colocar(m, SEPULTURERO, -3.6, 0.8, -5.2, 0);
            s.colocar(m, CAMPANERO, -5.2, 0, -3.6, 0.8);
        }));
        // según lo que él contestó cuando le tocaba
        Predicate<Memoria> dijo = d -> d.es(EscenasSegundo.SILLA, SEPULTURERO, Paso.CONTAR), mintio = d -> d.es(EscenasSegundo.SILLA, SEPULTURERO, Paso.MENTIR);
        l.add(toma(aDaniel, 12, "ayunas.24.daniel").cuando(dijo));
        l.add(toma(aDaniel, 12, "ayunas.26.daniel").cuando(mintio));
        l.add(toma(aDaniel, 12, "ayunas.25.daniel").cuando(d -> !dijo.test(d) && !mintio.test(d)));
        String[] que = {Paso.CONFESAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
        List<Opcion> opciones = new ArrayList<>();
        for (String q : que) opciones.add(new Opcion(q, texto(HAMBRE + "." + q)));
        l.add(Paso.contar(HAMBRE, Map.of(CAMPANERO, new Duda(texto(HAMBRE), opciones))).con(Vista.de(dos)));
        String[][] dice = {{"ayunas.27.david", "ayunas.28.daniel", "ayunas.29.david", "ayunas.30.daniel", "ayunas.31.david", "ayunas.32.daniel", "ayunas.33.daniel"},
                {"ayunas.35.david", "ayunas.36.daniel", "ayunas.37.david"}, {"ayunas.38.david", "ayunas.39.daniel"}, {"ayunas.40.david", "ayunas.41.daniel"}};
        for (int i = 0; i < que.length; i++) {
            String q = que[i];
            for (int k = 0; k < dice[i].length; k++) {
                // lo que no llega a decir se nota en lo que tarda
                int pausa = dice[i][k].equals("ayunas.32.daniel") ? 40 : k == dice[i].length - 1 ? 24 : 10;
                l.add(toma(dice[i][k].endsWith("david") ? aDavid : aDaniel, pausa, dice[i][k]).cuando(d -> d.es(HAMBRE, CAMPANERO, q)));
            }
        }
        l.add(toma(dos, 24, "ayunas.34.urraca").cuando(d -> d.es(HAMBRE, CAMPANERO, Paso.CONFESAR)));
        l.add(Paso.toma(24).negro(0, 14).con(Vista.de(dos)));
        return new Escena(HAMBRE, l);
    }

    private static Paso aparte(Plano deDaniel, Plano deDavid, String[] daniel, String... david) {
        int t = Math.max(Lectura.ticks(daniel), Lectura.ticks(david)) + 18;
        return Paso.toma(t).con(en(Vista.de(deDaniel), 8, daniel), en(Vista.de(deDavid), 8, david));
    }
}
