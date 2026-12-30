package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.ines;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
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
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Atrezo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. El principio y el fin del final de mentira; lo que hay en medio se juega ({@link Estreno}). */
final class EscenasEstreno {
    static final String SOL = "octavo.sol", DESGARRO = "octavo.desgarro";

    private EscenasEstreno() {}

    static void apuntar() {
        Ganchos.escena(SOL, EscenasEstreno::sol);
        Ganchos.escena(DESGARRO, EscenasEstreno::desgarro);
    }

    // --- 1. Al sol -------------------------------------------------------------------------------------------

    private static Escena sol(Circulo c) {
        // el portal queda detrás, en −Z; la calle baja por la izquierda, hacia (−6, 9)
        Plato s = new Plato(c, "atrio", 0, 0);
        Vec3 sitio = s.p(0, 0, 1.7);
        Plano salen = s.entre(0.6, 1.8, 3.6, 0, 1.7, -1, 0.2, 2, 4.4, 0, 1.6, -1), valle = s.entre(1.6, 3, -2.4, -3, 1.4, 12, 1, 3.6, -2.8, -5, 0, 20), aDaniel = s.fijo(0.4, 1.6, 1.6, -1.1, 1.45, -0.6), aDavid = s.fijo(-0.4, 1.7, 1.6, 1.1, 1.6, -0.6),
                corre = s.entre(1.4, 1.5, 0.6, -4, 0.9, 6, 1.4, 1.6, 0, -0.2, 0.9, 2), aInes = s.fijo(0.5, 1.35, -0.3, 0, 1, 1.7), abrazo = s.entre(-2.4, 1.9, 3.2, 0.2, 1.1, 0, -1.9, 1.8, 2.8, 0.2, 1.2, 0), dos = s.entre(0.2, 1.9, 3.2, 0, 1.5, -0.6, 0.1, 1.9, 2.7, 0, 1.5, -0.6);
        Predicate<Memoria> pierden = ines(EscenasTercero.NUEVE), entera = ines(EscenasTercero.NINA), sinCara = pierden.or(entera).negate();
        Vecino[] v = new Vecino[3];
        return Escena.de(SOL,
                Paso.toma(70).negro(24, 0).con(Vista.de(salen)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, -0.6, -1.1, 8);
                    s.colocar(m, CAMPANERO, 1.1, -0.6, 1.1, 8);
                    m.representar(SEPULTURERO, Movimiento.MANOS_VACIAS);
                    m.representar(CAMPANERO, Movimiento.MANOS_VACIAS);
                    // la de la niña y otros dos que suben la cuesta
                    v[0] = c.utileria(Compania.vecino(c, Quien.INES, s.p(-4.6, 0, 6.6), sitio, Postura.DE_PIE));
                    v[1] = c.utileria(Compania.vecino(c, Quien.HOMBRE, s.p(0.8, 0, 5.4), sitio, Postura.OFRECIENDO));
                    v[2] = c.utileria(Compania.vecino(c, Quien.MUJER, s.p(-4.8, 0, 3.2), sitio, Postura.OFRECIENDO));
                }).al(20, m -> repica(m, 0)).al(50, m -> repica(m, 2)),
                toma(aDaniel, 8, "alegria.1.daniel"),
                toma(aDavid, 14, "alegria.2.david"),
                Paso.toma(80).con(Vista.de(valle)).al(6, m -> repica(m, 4)).al(30, m -> repica(m, 2)).al(54, m -> repica(m, 0)),
                toma(aDaniel, 18, "alegria.3.daniel"),
                toma(corre, 20, "alegria.4.ines").alEmpezar(m -> v[0].andar(0.13, sitio)),

                // según lo que pasara con ella
                toma(aDavid, 8, "alegria.5.david").cuando(entera).alEmpezar(m -> quieta(v, sitio, s)),
                toma(aInes, 14, "alegria.6.ines").cuando(entera),
                toma(aDaniel, 26, "alegria.7.daniel").cuando(pierden).alEmpezar(m -> quieta(v, sitio, s)),
                toma(aInes, 20, "alegria.8.ines").cuando(pierden),
                toma(aInes, 14, "alegria.9.ines").cuando(pierden),
                toma(aDavid, 12, "alegria.10.david").cuando(sinCara).alEmpezar(m -> quieta(v, sitio, s)),
                toma(aInes, 14, "alegria.11.ines").cuando(sinCara),

                toma(aDavid, 10, "alegria.12.david"),
                toma(aInes, 10, "alegria.13.ines"),
                toma(aDavid, 34, "alegria.14.david"),
                toma(aInes, 14, "alegria.15.ines"),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(abrazo)).alEmpezar(m -> {
                    s.colocar(m, CAMPANERO, 0.5, 0, 0, 0);
                    s.colocar(m, SEPULTURERO, -1.3, 0.2, -1.6, 1.4);
                    los(m, Movimiento.ABRAZAR);
                    poner(v[0], s.p(-0.05, 0, 0), s.p(0.5, 0, 0));
                    poner(v[1], s.p(-1.65, 0, 1), s.p(-1.3, 0, 0.2));
                    poner(v[2], s.p(1.7, 0, 0.9), s.p(0.5, 0, 0));
                    sonarles(m, SoundEvents.VILLAGER_CELEBRATE, 0.8F, 1.1F);
                }),
                Paso.toma(56).con(Vista.de(abrazo)).al(10, m -> repica(m, 4)).al(34, m -> repica(m, 5)),
                toma(dos, 12, "alegria.16.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, -0.6, -1.1, 8);
                    s.colocar(m, CAMPANERO, 1.1, -0.6, 1.1, 8);
                    los(m, Movimiento.MANOS_VACIAS);
                    poner(v[0], s.p(-0.4, 0, 4.6), s.p(-6, 0, 9));
                    poner(v[1], s.p(0.6, 0, 5.4), s.p(0, 0, 0));
                    poner(v[2], s.p(-4.4, 0, 3), s.p(0, 0, 0));
                }),
                toma(aDavid, 20, "alegria.17.david"),
                Paso.toma(40).negro(0, 14).con(Vista.de(valle)).alEmpezar(m -> v[0].andar(0.16, s.p(-6, 0, 8.6))));
    }

    private static void poner(Vecino v, Vec3 donde, Vec3 mira) {
        v.andar(0.1);
        v.setPos(donde);
        v.encarar(mira);
    }

    private static void quieta(Vecino[] v, Vec3 sitio, Plato s) { poner(v[0], sitio, s.p(0, 0, -0.6)); }

    private static void repica(Marcha m, int nota) { sonarles(m, SoundEvents.BELL_BLOCK, 0.7F, (float) Math.pow(2, nota / 12.0)); }

    // --- 2. Es tela ------------------------------------------------------------------------------------------

    /** El corro, medido desde la campana. Al oeste queda el pozo. */
    private static final double[][] CORRO = {{-3.4, 1.2}, {-3.9, 2.8}, {-2.5, 4.3}, {-1.1, 5.4}, {1.3, 4.9}, {2.7, 4.2}, {3.8, 3}, {4, 1.4}, {-2.2, 6.5}, {0.4, 6.7}, {2.5, 6.2}};
    private static final Quien[] CARAS = {Quien.HOMBRE, Quien.BELTRAN, Quien.MUJER, Quien.SANCHA, Quien.MENCIA, Quien.GIL, Quien.MUJER, Quien.HOMBRE, Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE};

    private static Escena desgarro(Circulo c) {
        // la campana del concejo, en (0, 0); ellos, delante
        Plato s = new Plato(c, "villa", 5, -5);
        Plano corro = s.entre(4.8, 3.6, -1.8, -0.4, 1, 3.4, 4.2, 3.2, -1.4, -0.4, 1.1, 3.4), aDaniel = s.fijo(0.3, 1.65, 0.75, -1, 1.45, 2.4), aDavid = s.fijo(-0.3, 1.75, 0.75, 1, 1.6, 2.4), aInes = s.entre(0, 1.4, 2.4, 0, 0.95, 4.2, 0, 1.3, 2.8, 0, 1, 4.2),
                golpe = s.entre(0, 3.1, 5.4, 0, 1, 0, 0, 2.9, 5, 0, 1.1, 0), cielo = s.entre(0, 2.8, 3.2, -3, 9, 20, 0, 2.8, 3.2, 1, 18, 30), sol = s.entre(0, 2, 2, 7, 21, 25, 0, 3, 4, 7, 21, 25), suelo = s.entre(4.8, 3.6, -1.8, -0.4, 0.7, 3.4, 4.2, 3.2, -1.4, -0.4, 0.6, 3.6);
        List<Vecino> gente = new ArrayList<>();
        List<Display> munecos = new ArrayList<>();
        Vecino[] nina = new Vecino[1];
        return Escena.de(DESGARRO,
                toma(corro, 16, "desgarro.1.hondovalle").alEmpezar(m -> {
                    // los que ya estaban por aquí, cada uno en su sitio del corro
                    c.adoptar(Vecino.class).forEach(Vecino::discard);
                    s.colocar(m, SEPULTURERO, -1, 2.4, -1, 8);
                    s.colocar(m, CAMPANERO, 1, 2.4, 1, 8);
                    los(m, Movimiento.NINGUNO);
                    for (int i = 0; i < CORRO.length; i++) gente.add(c.utileria(Compania.vecino(c, CARAS[i], s.p(CORRO[i][0], 0, CORRO[i][1]), s.p(0, 0, 2), Postura.DE_PIE)));
                    nina[0] = c.utileria(Compania.vecino(c, Quien.INES, s.p(0, 0, 4.2), s.p(0, 0, 0), Postura.DE_PIE));
                    gente.add(nina[0]);
                }),
                toma(aDaniel, 8, "desgarro.2.daniel").alEmpezar(m -> deCara(m, s)),
                toma(aDavid, 14, "desgarro.3.david"),
                toma(aInes, 24, "desgarro.4.ines"),
                toma(aDavid, 14, "desgarro.5.david"),
                toma(aDaniel, 12, "desgarro.6.daniel"),
                toma(aDavid, 26, "desgarro.7.david"),
                toma(corro, 16, "desgarro.8.hondovalle"),
                toma(aDaniel, 10, "desgarro.9.daniel").alEmpezar(m -> deCara(m, s)),
                Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).libre().con(Vista.de(golpe)).alEmpezar(m -> aLaCampana(m, s)),
                Paso.toma(34).con(Vista.de(golpe)).alEmpezar(m -> {
                    aLaCampana(m, s);
                    m.representar(SEPULTURERO, Movimiento.PESADO);
                    m.representar(CAMPANERO, Movimiento.BADAJO3);
                }).al(11, m -> {
                    // esta vez, sí
                    sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.5F);
                    sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.6F);
                    Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, s.p(0, 0, 0), 0, 6, 0);
                }).al(28, m -> sonarles(m, SoundEvents.SHEEP_SHEAR, 2, 0.5F)),
                Paso.toma(96).con(Vista.de(cielo)).al(16, m -> {
                    sonarles(m, SoundEvents.SHEEP_SHEAR, 2, 0.4F);
                    sonarles(m, SoundEvents.WOOL_BREAK, 2, 0.4F);
                }).al(26, m -> {
                    c.abrir("cielo");
                    c.luz(Ambiente.TRAMOYA);
                    sonarles(m, SoundEvents.WOOL_BREAK, 2, 0.3F);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 2, 0.4F);
                    sonarles(m, SoundEvents.WOODEN_TRAPDOOR_OPEN, 2, 0.4F);
                }).al(40, m -> sonarles(m, SoundEvents.CHAIN_FALL, 2, 0.5F)).al(58, m -> sonarles(m, SoundEvents.WOOL_FALL, 2, 0.4F)),
                Paso.toma(64).con(Vista.de(sol)).al(6, m -> sonarles(m, SoundEvents.CHAIN_PLACE, 1.6F, 0.5F)).al(30, m -> sonarles(m, SoundEvents.CHAIN_PLACE, 1.4F, 0.4F)),
                toma(aDaniel, 20, "desgarro.10.daniel").alEmpezar(m -> deCara(m, s)),
                // a todos les cortan el hilo, de uno en uno
                caen(c, s, suelo, gente, munecos),
                toma(aDavid, 24, "desgarro.11.david"),
                toma(golpe, 14, "desgarro.12.urraca").cuando(EscenasOctavo.SIGUE),
                toma(aDaniel, 26, "desgarro.13.daniel"),
                toma(suelo, 20, "desgarro.14.apuntador").negro(0, 10).al(18, m -> {
                    for (Display d : munecos) if (!d.isRemoved()) Atrezo.mover(d, new Vector3f(-0.525F, 0, -0.525F), new Quaternionf(), new Vector3f(1.05F), 9);
                    sonarles(m, SoundEvents.BAMBOO_WOOD_BREAK, 2, 0.5F);
                }),
                Paso.toma(10).con(Vista.de(suelo)).negro(200, 0).alEmpezar(m -> munecos.forEach(Display::discard)));
    }

    private static void deCara(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1, 2.4, 0, 0);
        s.colocar(m, CAMPANERO, 1, 2.4, 0, 0);
        los(m, Movimiento.NINGUNO);
    }

    private static void aLaCampana(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -0.9, 1.7, 0, 0);
        s.colocar(m, CAMPANERO, 0.9, 1.7, 0, 0);
        los(m, Movimiento.NINGUNO);
    }

    private static Paso caen(Circulo c, Plato s, Plano suelo, List<Vecino> gente, List<Display> munecos) {
        Paso p = Paso.toma(40 + (CORRO.length + 1) * 7 + 30).con(Vista.de(suelo));
        for (int i = 0; i <= CORRO.length; i++) {
            int cual = i;
            p.al(16 + i * 7, m -> {
                Vecino v = gente.get(cual);
                Display d = c.utileria(Atrezo.alumbrar(Gentio.figura(c, Octavo.comediante(Direction.NORTH, cual % 4), v.position(), v.quien() == Quien.INES ? 0.7F : 1.05F, 0), 11));
                v.discard();
                munecos.add(d);
                Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, v.position().add(0, 1.7, 0), 0.6F);
                sonarles(m, SoundEvents.LEASH_KNOT_BREAK, 1, 0.8F + cual * 0.05F);
            });
            p.al(20 + i * 7, m -> tumbar(munecos.get(cual), cual));
            p.al(26 + i * 7, m -> {
                sonarles(m, SoundEvents.BAMBOO_WOOD_HIT, 1.4F, 0.5F + cual % 3 * 0.1F);
                Vec3 q = munecos.get(cual).position();
                m.mundo.sendParticles(ParticleTypes.POOF, q.x, q.y + 0.2, q.z, 4, 0.4, 0.05, 0.4, 0.01);
            });
        }
        return p;
    }

    /** De espaldas, y cada uno hacia un lado. */
    private static void tumbar(Display d, int cual) {
        float g = (cual * 137 % 360) * (float) Math.PI / 180, k = cual == CORRO.length ? 0.7F : 1.05F;
        Quaternionf q = new Quaternionf().rotateY(g).rotateX((float) Math.PI / 2);
        // el eje, en los talones y pegado al suelo
        Atrezo.mover(d, q.transform(new Vector3f(-k / 2, -k * 0.2F, -k * 0.7F)).add(0, 0.05F, 0), q, new Vector3f(k), 6);
    }
}
