package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.CARGA;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hondovalle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el segundo círculo. */
final class CierreSegundo {
    static final String ID = "segundo.cierre";
    private static final double[][] ANTES = {{-3.4, 101}, {-1.9, 99.4}, {3.2, 101.4}, {4.6, 99.8}, {2.1, 98.6}, {-5, 99}, {-4.6, 103.4}, {5.6, 103.2}, {0.4, 107.4}},
            AHORA = {{-6.6, 101.2}, {-3.2, 97.2}, {-0.2, 97.4}, {0.9, 100.2}, {3.8, 97.2}, {6.4, 98.4}, {6.9, 101.2}, {-1.6, 103}, {2.2, 104}, {3.9, 104.8}, {-6.2, 105}, {-2.2, 105.2}, {6.6, 105.4}};
    private static final Quien[] DELANTE = {Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE, Quien.MUJER, Quien.MUJER, Quien.HOMBRE, Quien.HOMBRE, Quien.MUJER, Quien.HOMBRE};
    private final Circulo c;
    private final Plato s;
    /** El valor queda decidido antes de esta escena. */
    private final boolean falta;
    private Display pagina;
    private final List<Vecino> viejos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino mencia;

    CierreSegundo(Circulo c) {
        this.c = c;
        s = new Plato(c, "ojo", 0, 2);
        falta = c.progreso().es(EscenasSegundo.MENCIA, EscenasSegundo.BAILE);
    }

    private static Vec3 q(double x, double y, double z) {
        var o = Hondovalle.sitio();
        return new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z);
    }
    private static Plano vista(double... d) { return Plano.entre(q(d[0], d[1], d[2]), q(d[3], d[4], d[5]), q(d[6], d[7], d[8]), q(d[9], d[10], d[11])); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        caeLaPagina(l);
        anochece(l);
        vuelven(l);
        return new Escena(ID, l);
    }

    private void caeLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 6, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0);
        // esta no cae: la trae el viento dando vueltas
        l.add(Paso.toma(100).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            pagina = c.utileria(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
        }).al(2, m -> pagina(4, 7, 2.4F, 0)).al(6, m -> pagina(-3.4F, 5, -1.6F, 24)).al(30, m -> pagina(2, 2.6F, 1.1F, 24)).al(54, m -> {
            pagina(0, 0, 0, 24);
            sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F);
        }));
        Paso enciende = Paso.toma(116).con(Vista.de(nombres));
        for (int i = 0; i < 4; i++) {
            int fila = i;
            enciende.al(8 + i * 22, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 2.04 - fila * 0.33, 0.36), texto("segundo.pagina." + (fila + 1) + (fila == 3 && falta ? ".falta" : "")).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, 0x9A1C08));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, falta ? new String[] {"cierre.1.daniel", "cierre.3.david", "cierre.4.daniel"} : new String[] {"cierre.1.daniel", "cierre.2.david"}));
        l.add(toma(s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6), 10, "cierre.5.urraca"));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    private void pagina(float x, float y, float g, int ticks) {
        Quaternionf r = new Quaternionf().rotateZ(g);
        Atrezo.mover(pagina, r.transform(new Vector3f(-1.2F, -0.75F, 0)).add(x, y, 0), r, new Vector3f(2.4F, 1.5F, 0.02F), ticks);
    }

    private Vecino vecino(Quien quien, double x, double z, float giro, Postura p) {
        Vec3 v = q(x, 1, z);
        return c.utileria(Compania.vecino(c, quien, v, v.add(Vec3.directionFromRotation(0, giro)), p));
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 20).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, q(-2.4, 1, 88), q(0, 1, 104));
            m.colocar(CAMPANERO, q(-3.6, 1, 88), q(0, 1, 104));
        }).al(30, m -> {
            // los de la primera página siguen donde se tumbaron
            for (int i = 0; i < ANTES.length; i++) viejos.add(vecino(DELANTE[i], ANTES[i][0], ANTES[i][1], 180 + i * 23 % 40 - 20, Postura.TUMBADO));
            for (int i = 0; i < AHORA.length; i++) nuevos.add(vecino(i % 3 == 1 ? Quien.HOMBRE : i % 2 == 0 ? Quien.MUJER : Quien.HOMBRE, AHORA[i][0], AHORA[i][1], 180 + i * 29 % 50 - 25, Postura.EN_VELA));
            mencia = vecino(Quien.MENCIA, 0.1, 102, 180, Postura.EN_VELA);
            // la que se quedó bailando baila sola
            if (falta) mencia.bailar(q(0.1, 1, 102), 0, 0);
            Quien[] otros = {Quien.INES, Quien.SANCHA, Quien.GIL, Quien.VIEJO1, Quien.VIEJO2, Quien.BELTRAN};
            double[][] quedan = {{1.4, 102.6}, {8.4, 104}, {-8.2, 103.6}, {4.6, 107}, {8, 107}, {-4, 107.4}};
            for (int i = 0; i < otros.length; i++) viejos.add(vecino(otros[i], quedan[i][0], quedan[i][1], 180 + i * 17 % 30 - 15, Postura.EN_VELA));
        }));
        Plano plaza = vista(1.5, 6.6, 89.5, 0, 1.2, 101, -0.5, 4.6, 92, 0, 1.1, 101.4), suelo = vista(6, 2.4, 93.6, 1.4, 1, 100, 5, 2.1, 94, 0.8, 1.1, 100), ella = vista(-1.6, 1.8, 99, 0.2, 1.6, 102.1, -1.2, 1.7, 99.6, 0.2, 1.6, 102.1);
        Paso cae = Paso.toma(190).negro(30, 0).con(Vista.de(plaza));
        for (int i = 0; i < AHORA.length; i++) {
            int cual = i;
            cae.al(40 + i * 10, m -> {
                nuevos.get(cual).postura(Postura.TUMBADO);
                sonarles(m, SoundEvents.WOOL_FALL, 1, 0.6F + cual * 0.02F);
            });
        }
        l.add(cae);
        Paso cuenta = Paso.toma(134).con(Vista.de(suelo));
        for (int i = 0; i < AHORA.length; i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // la última
        l.add(Paso.toma(110).negro(0, 24).con(Vista.de(ella)).al(26, m -> {
            if (falta) {
                for (float t : new float[] {0.8F, 1, 1.2F}) sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1, t);
                return;
            }
            mencia.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.6F);
        }).al(56, m -> { if (!falta) sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F); }));
    }

    private void vuelven(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> unida = d -> d.es(EscenasReina.ID, EscenasReina.UNIDA), rematada = d -> d.es(EscenasReina.ID, EscenasReina.REMATADA), rota = d -> d.es(EscenasReina.ID, Paso.DESACUERDO),
                contado = d -> d.es(EscenasSegundo.SILLA, SEPULTURERO, Paso.CONTAR), callado = d -> d.es(EscenasSegundo.SILLA, SEPULTURERO, Paso.CALLAR), mentido = d -> d.es(EscenasSegundo.SILLA, SEPULTURERO, Paso.MENTIR);
        l.add(negro(CARGA).alEmpezar(m -> {
            viejos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            mencia.discard();
            // si se fueron juntos, aquí ya no sopla
            c.luz(m.es(EscenasReina.ID, EscenasReina.UNIDA) ? Ambiente.LIMBO : null);
            c.levantarCerca("ojo");
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, falta ? "cierre.7.david" : "cierre.6.david").negro(20, 0));
        l.add(toma(dos, 16, "cierre.8.daniel", "cierre.9.david"));
        l.add(toma(aDaniel, 12, "cierre.10.urraca").cuando(unida));
        l.add(toma(aDaniel, 12, "cierre.11.urraca").cuando(rematada));
        l.add(toma(aDaniel, 12, "cierre.12.daniel").cuando(rota).alEmpezar(m -> sonarles(m, SoundEvents.GHAST_SCREAM, 0.25F, 0.5F)));
        l.add(toma(aDavid, 0, "cierre.13.david").cuando(contado));
        l.add(toma(aDaniel, 0, "cierre.14.daniel").cuando(contado));
        l.add(toma(aDavid, 14, "cierre.15.david").cuando(contado));
        l.add(toma(aDaniel, 0, "cierre.16.daniel").cuando(callado));
        l.add(toma(aDavid, 0, "cierre.17.david").cuando(callado));
        l.add(toma(aDaniel, 16, "cierre.18.daniel").cuando(callado));
        l.add(toma(aDavid, 0, "cierre.19.david").cuando(mentido));
        l.add(toma(aDaniel, 16, "cierre.20.daniel").cuando(mentido));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
