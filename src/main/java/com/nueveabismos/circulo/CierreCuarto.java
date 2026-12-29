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

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el cuarto círculo. */
final class CierreCuarto {
    static final String ID = "cuarto.cierre";
    /** Los once de esta página que no son Gil. De los que se rompieron, los últimos. */
    private static final double[][] AHORA = {{9, 96.5}, {6.5, 96.2}, {-9, 100.9}, {1.8, 96.3}, {-4.2, 95.2}, {9, 104.6}, {-1.8, 107.8}, {6.4, 107.9}, {-6.4, 107.8}, {2.9, 108}, {-8.8, 107.9}};
    private static final double[] GIL = {-8.2, 103.6};
    private final Circulo c;
    private final Plato s;
    private final boolean nina, nueve, faltaba, cogida, paga;
    /** Cuántos vuelven de esta página, contando a Gil si se le pagó. */
    private final int vuelven;
    private Display pagina;
    private final List<Vecino> todos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino gil;

    CierreCuarto(Circulo c) {
        this.c = c;
        s = new Plato(c, "tesoro", 0, 0);
        var p = c.progreso();
        nina = p.es(EscenasTercero.INES, EscenasTercero.NINA);
        nueve = p.es(EscenasTercero.INES, EscenasTercero.NUEVE);
        cogida = "cogida".equals(p.decision("prologo.vela"));
        faltaba = p.es(EscenasSegundo.MENCIA, EscenasSegundo.BAILE);
        paga = p.es(EscenasCuarto.GIL, EscenasCuarto.PAGAR);
        vuelven = paga ? 12 : p.es(EscenasCuarto.GIL, EscenasCuarto.QUITAR) ? 9 : 7;
    }

    /** Con los de las tres páginas anteriores. */
    int suma() { return vuelven + (nina ? 30 : nueve ? 38 : 35) - (faltaba ? 1 : 0); }

    static Vec3 q(double x, double y, double z) {
        var o = Hondovalle.sitio();
        return new Vec3(o.getX() + x, o.getY() + y, o.getZ() + z);
    }
    static Plano vista(double... d) { return Plano.entre(q(d[0], d[1], d[2]), q(d[3], d[4], d[5]), q(d[6], d[7], d[8]), q(d[9], d[10], d[11])); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        saleLaPagina(l);
        anochece(l);
        despues(l);
        return new Escena(ID, l);
    }

    private String fila(int i) { return "cuarto.pagina." + (i == 1 ? "1" : i + "." + vuelven); }

    /** Esta es una plancha de oro batido: los nombres se leen donde no brilla. */
    private void saleLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 1, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0), farol = s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6);
        l.add(Paso.toma(96).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            pagina = c.utileria(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.GOLD_BLOCK.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
        }).al(2, m -> pagina(0, -3, -1.2F, 0)).al(14, m -> {
            Efecto.en(m.mundo, Efecto.Clase.ESCUPIDO, s.p(0, 0, 0.4), 180, 1.4F, 0);
            sonarles(m, SoundEvents.CHAIN_FALL, 1.6F, 0.6F);
            pagina(0.3F, -0.5F, -0.4F, 16);
        }).al(40, m -> {
            sonarles(m, SoundEvents.ANVIL_PLACE, 0.6F, 1.6F);
            pagina(0, 0, 0, 30);
        }).al(70, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F)));
        Paso enciende = Paso.toma(100).con(Vista.de(nombres));
        for (int i = 0; i < 3; i++) {
            int fila = i;
            enciende.al(8 + i * 24, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 1.96 - fila * 0.38, 0.36), texto(fila(fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, 0x4A1408));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, paga ? new String[] {"liquidacion.1.daniel", "liquidacion.2.david"} : new String[] {"liquidacion.1.daniel", vuelven == 9 ? "liquidacion.3.david" : "liquidacion.4.david", "liquidacion.5.daniel"}));
        l.add(toma(farol, 10, "liquidacion.6.urraca"));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    private void pagina(float x, float y, float g, int ticks) {
        Quaternionf r = new Quaternionf().rotateX(g);
        Atrezo.mover(pagina, r.transform(new Vector3f(-1.5F, -0.75F, 0)).add(x, y, 0), r, new Vector3f(3, 1.5F, 0.02F), ticks);
    }

    Vecino vecino(Quien quien, double x, double z, float giro, Postura p) {
        Vec3 v = q(x, 1, z);
        return c.utileria(Compania.vecino(c, quien, v, v.add(Vec3.directionFromRotation(0, giro)), p));
    }

    // los de cada página, como quedaron: también para los cierres que vienen después

    List<Vecino> deLosDosPrimeros() {
        List<Vecino> l = new ArrayList<>();
        double[][] a = CierreTercero.ANTES;
        for (int i = 0; i < a.length; i++) l.add(vecino(i % 3 == 1 ? Quien.HOMBRE : Quien.MUJER, a[i][0], a[i][1], 180 + i * 23 % 40 - 20, Postura.TUMBADO));
        Vecino mencia = vecino(Quien.MENCIA, 0.1, 102, 180, faltaba ? Postura.EN_VELA : Postura.TUMBADO);
        if (faltaba) mencia.bailar(q(0.1, 1, 102), 0, 0);
        l.add(mencia);
        return l;
    }

    List<Vecino> delTercero() {
        List<Vecino> l = new ArrayList<>();
        double[][] a = CierreTercero.AHORA;
        for (int i = 0; i < a.length; i++) l.add(vecino(i % 3 == 1 ? Quien.MUJER : i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, a[i][0], a[i][1], 180 + i * 29 % 50 - 25, CierreTercero.vuelve(i, nina, nueve) ? Postura.TUMBADO : Postura.EN_VELA));
        l.add(vecino(Quien.SANCHA, CierreTercero.SANCHA[0], CierreTercero.SANCHA[1], 180, nina ? Postura.EN_VELA : Postura.TUMBADO));
        Vecino ines = vecino(Quien.INES, CierreTercero.INES[0], CierreTercero.INES[1], 180, nueve ? Postura.EN_VELA : Postura.TUMBADO);
        ines.vela(false);
        l.add(ines);
        return l;
    }

    /** Los de esta página cuando ya ha pasado. */
    List<Vecino> delCuarto() {
        List<Vecino> l = new ArrayList<>();
        int caen = paga ? AHORA.length : vuelven;
        for (int i = 0; i < AHORA.length; i++) l.add(vecino(i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 31 % 50 - 25, i < caen ? Postura.TUMBADO : Postura.EN_VELA));
        l.add(vecino(Quien.GIL, GIL[0], GIL[1], 180, paga ? Postura.TUMBADO : Postura.EN_VELA));
        return l;
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 24).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, q(-2.4, 1, 88), q(0, 1, 104));
            m.colocar(CAMPANERO, q(-3.6, 1, 88), q(0, 1, 104));
        }).al(24, m -> {
            todos.addAll(deLosDosPrimeros());
        }).al(32, m -> {
            todos.addAll(delTercero());
        }).al(38, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(vecino(i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 31 % 50 - 25, Postura.EN_VELA));
            gil = vecino(Quien.GIL, GIL[0], GIL[1], 180, Postura.EN_VELA);
            Quien[] otros = {Quien.VIEJO1, Quien.VIEJO2, Quien.BELTRAN};
            double[][] quedan = {{4.6, 107}, {8, 107}, {-4, 107.4}};
            for (int i = 0; i < otros.length; i++) todos.add(vecino(otros[i], quedan[i][0], quedan[i][1], 180 + i * 17 % 30 - 15, Postura.EN_VELA));
        }));
        Plano plaza = vista(2.5, 7.4, 88.6, 0, 1, 102, 0.5, 5.8, 90.6, 0, 1, 102.4), suelo = vista(7.6, 3.6, 91.4, 6.4, 1, 97.6, 6.4, 3.2, 92, 4.6, 1, 98), aGil = vista(-5.6, 2.3, 99.6, -8.2, 1.7, 103.6, -6.2, 2.1, 100.8, -8.2, 1.5, 103.6), mano = vista(-7, 1.9, 101.6, -8.2, 1.3, 103.6, -7.4, 1.8, 102, -8.2, 1.3, 103.6);
        int caen = paga ? 11 : vuelven;
        Paso cae = Paso.toma(90 + caen * 10).negro(30, 0).con(Vista.de(plaza));
        for (int k = 0; k < caen; k++) {
            int cual = k;
            cae.al(34 + k * 10, m -> {
                nuevos.get(cual).postura(Postura.SENTADO);
                sonarles(m, SoundEvents.WOOL_STEP, 1, 0.6F + cual * 0.02F);
            });
            cae.al(58 + k * 10, m -> {
                nuevos.get(cual).postura(Postura.TUMBADO);
                sonarles(m, SoundEvents.WOOL_FALL, 1, 0.6F + cual * 0.02F);
            });
        }
        l.add(cae);
        Paso cuenta = Paso.toma(40 + vuelven * 9).con(Vista.de(suelo));
        for (int i = 0; i < vuelven; i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // el que siempre cobraba
        l.add(Paso.toma(76).con(Vista.de(aGil)).al(26, m -> {
            if (paga) return;
            // el cuervo no lo cuenta
            sonarles(m, SoundEvents.PARROT_FLY, 1, 0.5F);
        }));
        l.add(Paso.toma(120).negro(0, 24).con(Vista.de(mano)).al(24, m -> {
            if (!paga) return;
            gil.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.6F);
        }).al(40, m -> {
            if (!paga) return;
            // se le cae una moneda de la mano, y no la recoge
            sonarles(m, SoundEvents.CHAIN_STEP, 1.6F, 1.8F);
        }).al(66, m -> {
            if (!paga) return;
            gil.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.6F);
        }).al(86, m -> { if (paga) sonarles(m, SoundEvents.PARROT_AMBIENT, 0.6F, 0.45F); }));
    }

    private static Predicate<Memoria> precio(String que) { return d -> d.es(EscenasCuarto.PRECIO, SEPULTURERO, que); }

    private void despues(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> deDaniel = d -> d.es(ColosoCuarto.OFERTA, SEPULTURERO, ColosoCuarto.ACEPTADA), deDavid = d -> d.es(ColosoCuarto.OFERTA, CAMPANERO, ColosoCuarto.ACEPTADA), gastada = d -> d.es(EscenasCuarto.MONEDA, EscenasCuarto.GASTADA);
        l.add(negro(CARGA).alEmpezar(m -> {
            todos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            gil.discard();
            c.luz(null);
            c.levantarCerca("tesoro");
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, "liquidacion.n" + suma() + ".david").negro(20, 0));
        if (paga) {
            l.add(toma(aDaniel, 0, "liquidacion.7.daniel"));
            l.add(toma(aDavid, 18, "liquidacion.8.david"));
        } else {
            l.add(toma(aDaniel, 0, "liquidacion.9.daniel"));
            l.add(toma(aDavid, 0, "liquidacion.10.david"));
            l.add(toma(aDaniel, 20, "liquidacion.11.daniel"));
        }
        // quien quiso comprar al otro
        l.add(toma(aDavid, 0, "liquidacion.12.david").cuando(deDaniel));
        l.add(toma(aDaniel, 16, "liquidacion.13.daniel").cuando(deDaniel));
        l.add(toma(aDaniel, 0, "liquidacion.14.daniel").cuando(deDavid));
        l.add(toma(aDavid, 16, "liquidacion.15.david").cuando(deDavid));
        // y lo que uno de los dos firmó
        l.add(toma(aDavid, 0, "liquidacion.16.david").cuando(precio(Paso.CONFESAR)));
        l.add(toma(aDaniel, 18, "liquidacion.17.daniel").cuando(precio(Paso.CONFESAR)));
        l.add(toma(aDavid, 0, "liquidacion.18.david").cuando(precio(Paso.CONTAR)));
        l.add(toma(aDaniel, 18, "liquidacion.19.daniel").cuando(precio(Paso.CONTAR)));
        l.add(toma(aDaniel, 0, "liquidacion.20.daniel").cuando(precio(Paso.CALLAR)));
        l.add(toma(aDavid, 18, "liquidacion.21.david").cuando(precio(Paso.CALLAR)));
        l.add(toma(aDaniel, 0, "liquidacion.22.daniel").cuando(precio(Paso.MENTIR)));
        l.add(toma(aDavid, 18, "liquidacion.23.david").cuando(precio(Paso.MENTIR)));
        l.add(toma(dos, 14, "liquidacion.24.urraca").cuando(gastada));
        l.add(toma(dos, 14, "liquidacion.25.urraca").cuando(gastada.negate()));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
