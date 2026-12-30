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
import com.nueveabismos.escena.Marcha;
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
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el octavo círculo. Vuelven siempre los quince, y uno más si el cura se había escondido entre los disfraces. */
final class CierreOctavo {
    static final String ID = "octavo.cierre";
    static final int VUELVEN = 15;
    /** Los catorce que no son él. En la plaza ya no cabían: siguen calle abajo. */
    static final double[][] AHORA = {{2.4, 113}, {2.3, 114.8}, {-6.2, 113}, {6.2, 113}, {-3.7, 114.5}, {4.3, 114.1}, {-2, 113.1}, {0.5, 113.4}, {-4.7, 116.4}, {-7.3, 116.2}, {-5.3, 118.7}, {-7.9, 118.5}, {-6.3, 120.9}, {-8.8, 120.7}};
    static final double[] COJO = {-1.2, 115.2};
    private final Circulo c;
    private final Plato s;
    private final CierreSeptimo septimo;
    private final CierreCuarto antes;
    /** El cura no quiso saber nada en el sexto, y apareció aquí. */
    private final boolean escondido;
    private Display tabla;
    private final Display[] sogas = new Display[2];
    private final List<Vecino> todos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino cojo, cura;

    CierreOctavo(Circulo c) {
        this.c = c;
        s = new Plato(c, SierpeOctavo.SALA, 0, -3);
        septimo = new CierreSeptimo(c);
        antes = septimo.sexto().quinto().antes();
        escondido = c.progreso().es(EscenasSexto.BELTRAN, Paso.DESACUERDO);
    }

    /** Con los de las siete páginas anteriores. */
    int suma() { return VUELVEN + (escondido ? 1 : 0) + septimo.suma(); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        saleLaPagina(l);
        anochece(l);
        despues(l);
        return new Escena(ID, l);
    }

    /** Los de esta página cuando ya ha pasado: duermen todos. Al cura, si volvió aquí, hay que tumbarlo aparte: lo pone {@link CierreSexto#delSexto}. */
    List<Vecino> delOctavo() {
        List<Vecino> l = new ArrayList<>();
        for (int i = 0; i < AHORA.length; i++) l.add(vecino(i, Postura.TUMBADO));
        l.add(antes.vecino(Quien.HOMBRE, COJO[0], COJO[1], 185, Postura.TUMBADO));
        return l;
    }

    boolean curaAqui() { return escondido; }
    CierreSeptimo septimo() { return septimo; }

    private Vecino vecino(int i, Postura p) { return antes.vecino(i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 47 % 50 - 25, p); }

    /** Esta es la tabla del reparto: baja del telar colgada de dos sogas. */
    private void saleLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 2.6, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0), farol = s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6);
        l.add(Paso.toma(96).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            tabla = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.BIRCH_PLANKS.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 12));
            for (int i = 0; i < 2; i++) sogas[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.STRIPPED_OAK_WOOD.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 10));
        }).al(2, m -> bajar(7, 0, 0)).al(12, m -> {
            bajar(0.25F, 0.05F, 40);
            sonarles(m, SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
        }).al(28, m -> sonarles(m, SoundEvents.CHAIN_PLACE, 1.6F, 0.5F)).al(44, m -> sonarles(m, SoundEvents.CHAIN_PLACE, 1.6F, 0.6F)).al(54, m -> {
            bajar(0, 0, 14);
            sonarles(m, SoundEvents.WOOD_PLACE, 1.6F, 0.6F);
        }));
        int filas = escondido ? 4 : 3;
        Paso enciende = Paso.toma(28 + filas * 24).con(Vista.de(nombres));
        for (int i = 0; i < filas; i++) {
            int fila = i;
            enciende.al(8 + i * 24, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 2.04 - fila * 0.34, 0.36), texto("octavo.pagina." + (fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.13F, 0x4A1408));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, "reparto.1.daniel", "reparto.2.david"));
        l.add(toma(farol, 12, "reparto.3.urraca").cuando(EscenasOctavo.SIGUE));
        l.add(toma(farol, 14, "reparto.4.nadie").cuando(EscenasOctavo.SIGUE.negate()));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    private void bajar(float y, float g, int ticks) {
        Quaternionf r = new Quaternionf().rotateZ(g);
        Atrezo.mover(tabla, r.transform(new Vector3f(-1.6F, -0.8F, 0)).add(0, y, 0), r, new Vector3f(3.2F, 1.6F, 0.04F), ticks);
        for (int i = 0; i < 2; i++) Atrezo.mover(sogas[i], new Vector3f(i == 0 ? -1.3F : 1.25F, 0.8F + y, 0), new Quaternionf(), new Vector3f(0.05F, 14, 0.05F), ticks);
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 48).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, CierreCuarto.q(-2.4, 1, 88), CierreCuarto.q(0, 1, 104));
            m.colocar(CAMPANERO, CierreCuarto.q(-3.6, 1, 88), CierreCuarto.q(0, 1, 104));
        }).al(24, m -> todos.addAll(antes.deLosDosPrimeros())).al(30, m -> todos.addAll(antes.delTercero())).al(36, m -> todos.addAll(antes.delCuarto())).al(42, m -> todos.addAll(septimo.sexto().quinto().delQuinto())).al(48, m -> {
            todos.addAll(septimo.sexto().delSexto());
            for (Vecino v : todos) if (v.quien() == Quien.BELTRAN) cura = v;
        }).al(54, m -> todos.addAll(septimo.delSeptimo())).al(60, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(vecino(i, Postura.EN_VELA));
            cojo = antes.vecino(Quien.HOMBRE, COJO[0], COJO[1], 185, Postura.EN_VELA);
        }));
        Plano calle = CierreCuarto.vista(4.6, 7.4, 105.4, -2.6, 1, 115.6, 3.2, 6, 107, -3.4, 1, 116.2), plaza = CierreCuarto.vista(2.5, 7.8, 87.6, 0, 1, 102, 0.5, 6.8, 89, 0, 1, 103), aEl = CierreCuarto.vista(-0.2, 3.1, 111.7, -1.2, 1.8, 115.2, -0.5, 2.9, 112.3, -1.2, 1.4, 115.2), aCura = CierreCuarto.vista(-3.6, 3.4, 103.9, -4, 1.9, 107.4, -3.8, 3.1, 104.5, -4, 1.4, 107.4);
        Paso cae = Paso.toma(90 + AHORA.length * 9).negro(30, 0).con(Vista.de(calle));
        for (int k = 0; k < AHORA.length; k++) {
            int cual = k;
            cae.al(34 + k * 9, m -> {
                nuevos.get(cual).postura(Postura.SENTADO);
                sonarles(m, SoundEvents.WOOL_STEP, 1, 0.6F + cual * 0.02F);
            });
            cae.al(58 + k * 9, m -> {
                nuevos.get(cual).postura(Postura.TUMBADO);
                sonarles(m, SoundEvents.WOOL_FALL, 1, 0.6F + cual * 0.02F);
            });
        }
        l.add(cae);
        Paso cuenta = Paso.toma(40 + AHORA.length * 9).con(Vista.de(plaza));
        for (int i = 0; i < AHORA.length; i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // el último hace como que duerme, se vuelve a sentar por si lo mira alguien, y entonces sí
        l.add(Paso.toma(170).negro(0, escondido ? 0 : 24).con(Vista.de(aEl)).al(16, m -> cojo(m, Postura.TUMBADO)).al(56, m -> cojo(m, Postura.SENTADO)).al(76, m -> mirar(m, cojo, 130)).al(94, m -> mirar(m, cojo, 230)).al(116, m -> cojo(m, Postura.TUMBADO))
                .al(146, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.45F)));
        // y el cura, que esta vez no mira si hay a quien cobrar
        if (escondido) l.add(Paso.toma(110).negro(0, 24).con(Vista.de(aCura)).al(26, m -> {
            cura.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.5F);
        }).al(54, m -> {
            cura.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.5F);
        }).al(80, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.45F)));
    }

    private void cojo(Marcha m, Postura p) {
        cojo.postura(p);
        sonarles(m, p == Postura.TUMBADO ? SoundEvents.WOOL_FALL : SoundEvents.WOOL_STEP, 1.2F, 0.5F);
    }

    private static void mirar(Marcha m, Vecino v, float giro) {
        v.setYRot(giro);
        v.setYBodyRot(giro);
        v.setYHeadRot(giro);
        sonarles(m, SoundEvents.WOOL_STEP, 0.5F, 0.8F);
    }

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }

    private void despues(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> descubierta = fue(EscenasSierpe.ENERO, EscenasSierpe.DESCUBIERTA), sabida = descubierta.negate();
        l.add(negro(CARGA).alEmpezar(m -> {
            todos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            cojo.discard();
            c.luz(null);
            c.levantarCerca(SierpeOctavo.SALA);
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, "reparto.n" + suma() + ".david").negro(20, 0));
        l.add(toma(aDaniel, 8, "reparto.5.daniel"));
        l.add(toma(aDavid, 20, "reparto.6.david"));
        l.add(toma(aDaniel, 8, "reparto.7.daniel").cuando(fue(EscenasSexto.BELTRAN, Paso.DESACUERDO)));
        l.add(toma(aDavid, 20, "reparto.8.david").cuando(fue(EscenasSexto.BELTRAN, Paso.DESACUERDO)));
        // lo de enero, ya sin público
        l.add(toma(aDaniel, 10, "reparto.9.daniel").cuando(descubierta));
        l.add(toma(aDavid, 16, "reparto.10.david").cuando(descubierta));
        l.add(toma(aDaniel, 14, "reparto.11.daniel").cuando(descubierta));
        l.add(toma(aDavid, 18, "reparto.12.david").cuando(descubierta));
        l.add(toma(aDaniel, 10, "reparto.13.daniel").cuando(descubierta));
        l.add(toma(aDavid, 12, "reparto.14.david").cuando(descubierta));
        l.add(toma(dos, 26, "reparto.15.nadie").cuando(descubierta));
        l.add(toma(aDaniel, 8, "reparto.16.daniel").cuando(sabida));
        l.add(toma(aDavid, 10, "reparto.17.david").cuando(sabida));
        l.add(toma(aDaniel, 20, "reparto.18.daniel").cuando(sabida));
        l.add(toma(aDavid, 12, "reparto.19.david"));
        l.add(toma(aDaniel, 18, "reparto.20.daniel"));
        l.add(toma(dos, 16, "reparto.21.daniel"));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
