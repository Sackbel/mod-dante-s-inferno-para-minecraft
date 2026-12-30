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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el séptimo círculo. Vuelven siempre los diez; la última espera a uno que ya no viene. */
final class CierreSeptimo {
    static final String ID = "septimo.cierre";
    static final int VUELVEN = 10;
    /** Los nueve que no son ella. */
    static final double[][] AHORA = {{3.4, 94}, {7.6, 109.2}, {-7.2, 109.4}, {1.4, 110}, {6.6, 94.4}, {-6.4, 103}, {4, 109.8}, {7.4, 103.6}, {-4.4, 105.4}};
    /** La madre del molinero, donde empieza el camino. */
    static final double[] CATALINA = {1.6, 94};
    private final Circulo c;
    private final Plato s;
    private final CierreSexto sexto;
    private final CierreCuarto antes;
    private final Display[] mitades = new Display[2];
    private final List<Vecino> todos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino catalina;

    CierreSeptimo(Circulo c) {
        this.c = c;
        s = new Plato(c, TomeSeptimo.SALA, 0, -4);
        sexto = new CierreSexto(c);
        antes = sexto.quinto().antes();
    }

    /** Con los de las seis páginas anteriores. */
    int suma() { return VUELVEN + sexto.suma(); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        saleLaPagina(l);
        anochece(l);
        despues(l);
        return new Escena(ID, l);
    }

    /** Los de esta página cuando ya ha pasado: duermen todos. */
    List<Vecino> delSeptimo() {
        List<Vecino> l = new ArrayList<>();
        for (int i = 0; i < AHORA.length; i++) l.add(vecino(i, Postura.TUMBADO));
        l.add(antes.vecino(Quien.MUJER, CATALINA[0], CATALINA[1], 180, Postura.TUMBADO));
        return l;
    }

    CierreSexto sexto() { return sexto; }

    private Vecino vecino(int i, Postura p) { return antes.vecino(i % 2 == 0 ? Quien.MUJER : Quien.HOMBRE, AHORA[i][0], AHORA[i][1], 180 + i * 43 % 50 - 25, p); }

    /** Esta es un tabardo: medio de cada bando, y los nombres van bordados por encima de la costura. */
    private void saleLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 1, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0), farol = s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6);
        l.add(Paso.toma(100).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            for (int i = 0; i < 2; i++) {
                Block b = i == 0 ? Blocks.RED_WOOL : Blocks.GRAY_WOOL;
                mitades[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), b.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 11));
            }
        }).al(2, m -> {
            // cada mitad estaba en un lado del campo
            mitad(0, -3.4F, -1.5F, -0.5F, 0);
            mitad(1, 3.4F, -1.5F, 0.5F, 0);
        }).al(14, m -> {
            mitad(0, -0.9F, 0, -0.1F, 34);
            mitad(1, 0.9F, 0, 0.1F, 34);
            sonarles(m, SoundEvents.WOOL_BREAK, 1.4F, 0.6F);
        }).al(56, m -> {
            mitad(0, 0, 0, 0, 14);
            mitad(1, 0, 0, 0, 14);
            sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.7F);
        }).al(74, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F)));
        Paso enciende = Paso.toma(100).con(Vista.de(nombres));
        for (int i = 0; i < 3; i++) {
            int fila = i;
            enciende.al(8 + i * 24, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 1.96 - fila * 0.38, 0.36), texto("septimo.pagina." + (fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, 0xFFEFC8));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
                sonarles(m, SoundEvents.WOOL_STEP, 1, 1.4F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, "retal.1.daniel", "retal.2.david"));
        l.add(toma(farol, 12, "retal.3.urraca").cuando(fue(EscenasSeptimo.LEONOR, EscenasSeptimo.SEGUIR)));
        l.add(toma(farol, 14, "retal.4.nadie").cuando(fue(EscenasSeptimo.LEONOR, EscenasSeptimo.SEGUIR).negate()));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    private void mitad(int i, float x, float y, float g, int ticks) {
        Quaternionf r = new Quaternionf().rotateZ(g);
        Atrezo.mover(mitades[i], r.transform(new Vector3f(i == 0 ? -1.6F : 0, -0.8F, 0)).add(x, y, 0), r, new Vector3f(1.6F, 1.6F, 0.02F), ticks);
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 42).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, CierreCuarto.q(-2.4, 1, 88), CierreCuarto.q(0, 1, 104));
            m.colocar(CAMPANERO, CierreCuarto.q(-3.6, 1, 88), CierreCuarto.q(0, 1, 104));
        }).al(24, m -> todos.addAll(antes.deLosDosPrimeros())).al(30, m -> todos.addAll(antes.delTercero())).al(36, m -> todos.addAll(antes.delCuarto())).al(42, m -> todos.addAll(sexto.quinto().delQuinto())).al(48, m -> todos.addAll(sexto.delSexto())).al(54, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(vecino(i, Postura.EN_VELA));
            catalina = antes.vecino(Quien.MUJER, CATALINA[0], CATALINA[1], 180, Postura.EN_VELA);
        }));
        Plano plaza = CierreCuarto.vista(2.5, 7.8, 87.6, 0, 1, 102, 0.5, 6.2, 89.6, 0, 1, 102.4), suelo = CierreCuarto.vista(7.6, 3.6, 91.4, 6.4, 1, 97.6, 6.4, 3.2, 92, 4.6, 1, 98), aElla = CierreCuarto.vista(3, 3.6, 90.6, 1.6, 2, 94, 2.5, 3.4, 91, 1.6, 1.6, 94);
        Paso cae = Paso.toma(90 + AHORA.length * 10).negro(30, 0).con(Vista.de(plaza));
        for (int k = 0; k < AHORA.length; k++) {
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
        Paso cuenta = Paso.toma(40 + AHORA.length * 9).con(Vista.de(suelo));
        for (int i = 0; i < AHORA.length; i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // la última mira al camino, como todas las tardes desde abril. Si él ha descansado, no le hace falta mirar más
        boolean descansa = EscenasTome.PERDONADO.test(c.progreso());
        Paso ultima = Paso.toma(180).negro(0, 24).con(Vista.de(aElla));
        if (descansa) EscenasCuarto.silba(ultima, 10, EscenasCuarto.BAJA);
        else ultima.al(24, m -> mirar(m, 150)).al(50, m -> mirar(m, 205)).al(76, m -> mirar(m, 180));
        l.add(ultima.al(descansa ? 74 : 104, m -> {
            catalina.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.5F);
        }).al(descansa ? 98 : 134, m -> {
            catalina.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.5F);
        }).al(150, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.45F)));
    }

    private void mirar(Marcha m, float giro) {
        catalina.setYRot(giro);
        catalina.setYBodyRot(giro);
        catalina.setYHeadRot(giro);
        sonarles(m, SoundEvents.WOOL_STEP, 0.5F, 0.8F);
    }

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }

    private void despues(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> descubierto = fue(EscenasTome.HABA, EscenasTome.DESCUBIERTA), dicho = descubierto.negate(), oculta = d -> !Confesionario.dijo(d, CAMPANERO);
        l.add(negro(CARGA).alEmpezar(m -> {
            todos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            catalina.discard();
            c.luz(null);
            c.levantarCerca(TomeSeptimo.SALA);
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, "retal.n" + suma() + ".david").negro(20, 0));
        l.add(toma(aDaniel, 8, "retal.5.daniel").cuando(EscenasTome.PERDONADO));
        l.add(toma(aDavid, 20, "retal.6.david").cuando(EscenasTome.PERDONADO));
        l.add(toma(aDaniel, 8, "retal.7.daniel").cuando(EscenasTome.ERRANTE));
        l.add(toma(aDavid, 20, "retal.8.david").cuando(EscenasTome.ERRANTE));
        l.add(toma(aDaniel, 8, "retal.9.daniel").cuando(EscenasTome.PERDIDO));
        l.add(toma(aDavid, 20, "retal.10.david").cuando(EscenasTome.PERDIDO));
        // lo de abril
        l.add(toma(aDavid, 8, "retal.11.david").cuando(descubierto));
        l.add(toma(aDaniel, 12, "retal.12.daniel").cuando(descubierto));
        l.add(toma(aDavid, 24, "retal.13.david").cuando(descubierto));
        l.add(toma(aDavid, 8, "retal.14.david").cuando(dicho));
        l.add(toma(aDaniel, 24, "retal.15.daniel").cuando(dicho));
        // y lo de enero, que sigue sin decirse
        l.add(toma(aDaniel, 10, "retal.16.daniel").cuando(oculta));
        l.add(toma(dos, 14, "retal.17.nadie").cuando(oculta));
        l.add(toma(aDavid, 20, "retal.18.david").cuando(oculta));
        l.add(toma(dos, 16, "retal.19.daniel"));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
