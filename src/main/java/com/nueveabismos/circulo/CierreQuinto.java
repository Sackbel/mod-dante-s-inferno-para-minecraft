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
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el quinto círculo. Aquí vuelven siempre los once. */
final class CierreQuinto {
    static final String ID = "quinto.cierre";
    static final int VUELVEN = 11;
    /** Los nueve que no son los del banco. */
    static final double[][] AHORA = {{-10.2, 98.4}, {10.2, 100.6}, {-10.2, 102.4}, {10.2, 106.4}, {0.4, 95.4}, {-7.2, 95.2}, {4.6, 95.6}, {-0.2, 109.2}, {10.2, 98.4}};
    static final double[][] BANCO = {{-1.8, 94.5}, {-0.8, 94.5}};
    private final Circulo c;
    private final Plato s;
    private final CierreCuarto antes;
    private Display lona;
    private final List<Vecino> todos = new ArrayList<>(), nuevos = new ArrayList<>(), banco = new ArrayList<>();

    CierreQuinto(Circulo c) {
        this.c = c;
        s = new Plato(c, BarqueroQuinto.SALA, 0, 0);
        antes = new CierreCuarto(c);
    }

    /** Con los de las cuatro páginas anteriores. */
    int suma() { return VUELVEN + antes.suma(); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        saleLaPagina(l);
        anochece(l);
        despues(l);
        return new Escena(ID, l);
    }

    /** Esta es un trozo de la vela, y sube del agua empapada. */
    private void saleLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 1, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0), farol = s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6);
        l.add(Paso.toma(96).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            lona = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.WHITE_WOOL.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 12));
        }).al(2, m -> lona(0, -3, 0.3F, 0)).al(14, m -> {
            Efecto.en(m.mundo, Efecto.Clase.SALPICADURA, s.p(0, 0, 0.4), 3);
            sonarles(m, SoundEvents.PLAYER_SPLASH, 1.6F, 0.6F);
            lona(-0.2F, -0.5F, 0.2F, 18);
        }).al(42, m -> {
            sonarles(m, SoundEvents.WOOL_BREAK, 1.4F, 0.5F);
            lona(0, 0, 0, 28);
        }).al(70, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.4F)));
        Paso enciende = Paso.toma(100).con(Vista.de(nombres));
        for (int i = 0; i < 3; i++) {
            int fila = i;
            enciende.al(8 + i * 24, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 1.96 - fila * 0.38, 0.36), texto("quinto.pagina." + (fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, 0x1C3A44));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, "lona.1.daniel", "lona.2.david"));
        l.add(toma(farol, 10, "lona.3.urraca"));
        l.add(toma(dos, 10, "lona.4.daniel"));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    private void lona(float x, float y, float g, int ticks) {
        Quaternionf r = new Quaternionf().rotateZ(g);
        Atrezo.mover(lona, r.transform(new Vector3f(-1.6F, -0.8F, 0)).add(x, y, 0), r, new Vector3f(3.2F, 1.6F, 0.02F), ticks);
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 30).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, CierreCuarto.q(-2.4, 1, 88), CierreCuarto.q(0, 1, 104));
            m.colocar(CAMPANERO, CierreCuarto.q(-3.6, 1, 88), CierreCuarto.q(0, 1, 104));
        }).al(24, m -> todos.addAll(antes.deLosDosPrimeros())).al(30, m -> todos.addAll(antes.delTercero())).al(36, m -> todos.addAll(antes.delCuarto())).al(42, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(antes.vecino(i % 2 == 0 ? Quien.MUJER : Quien.HOMBRE, AHORA[i][0], AHORA[i][1], 180 + i * 37 % 50 - 25, Postura.EN_VELA));
            for (int i = 0; i < 2; i++) banco.add(antes.vecino(i == 0 ? Quien.VIEJO1 : Quien.VIEJO2, BANCO[i][0], BANCO[i][1], i == 0 ? 165 : 195, Postura.EN_VELA));
            todos.add(antes.vecino(Quien.BELTRAN, -4, 107.4, 177, Postura.EN_VELA));
        }));
        Plano plaza = CierreCuarto.vista(2.5, 7.4, 88.6, 0, 1, 102, 0.5, 5.8, 90.6, 0, 1, 102.4), suelo = CierreCuarto.vista(7.6, 3.6, 91.4, 6.4, 1, 97.6, 6.4, 3.2, 92, 4.6, 1, 98),
                aEllos = CierreCuarto.vista(-2.6, 3.4, 91.2, -1.3, 2, 94.5, -2, 3.2, 91.8, -1.3, 1.6, 94.5);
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
        // quedan dos de pie, y ninguno quiere ser el segundo
        l.add(Paso.toma(180).negro(0, 24).con(Vista.de(aEllos)).al(30, m -> amago(m, 0)).al(52, m -> amago(m, 1)).al(84, m -> ambos(m, Postura.SENTADO)).al(112, m -> ambos(m, Postura.TUMBADO))
                // el cuervo tampoco sabe a cuál contar antes
                .al(134, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F)).al(135, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.53F)));
    }

    /** Se vuelve a mirar si el otro ya se ha sentado. */
    private void amago(com.nueveabismos.escena.Marcha m, int i) {
        Vecino v = banco.get(i);
        float giro = i == 0 ? -90 : 90;
        v.setYRot(giro);
        v.setYBodyRot(giro);
        v.setYHeadRot(giro);
        sonarles(m, i == 0 ? SoundEvents.VILLAGER_AMBIENT : SoundEvents.VILLAGER_NO, 0.7F, 0.6F - i * 0.05F);
    }

    private void ambos(com.nueveabismos.escena.Marcha m, Postura p) {
        banco.forEach(v -> v.postura(p));
        sonarles(m, p == Postura.SENTADO ? SoundEvents.WOOL_STEP : SoundEvents.WOOL_FALL, 1.2F, 0.6F);
    }

    /** Los de esta página cuando ya ha pasado: aquí duermen todos. */
    List<Vecino> delQuinto() {
        List<Vecino> l = new ArrayList<>();
        for (int i = 0; i < AHORA.length; i++) l.add(antes.vecino(i % 2 == 0 ? Quien.MUJER : Quien.HOMBRE, AHORA[i][0], AHORA[i][1], 180 + i * 37 % 50 - 25, Postura.TUMBADO));
        for (int i = 0; i < 2; i++) l.add(antes.vecino(i == 0 ? Quien.VIEJO1 : Quien.VIEJO2, BANCO[i][0], BANCO[i][1], i == 0 ? 165 : 195, Postura.TUMBADO));
        return l;
    }

    CierreCuarto antes() { return antes; }

    private static Predicate<Memoria> fue(String id, String... que) {
        return d -> {
            for (String q : que) if (d.es(id, q)) return true;
            return false;
        };
    }

    private void despues(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> primero = fue(EscenasQuinto.APUESTA, EscenasQuinto.PRIMERO), segundo = fue(EscenasQuinto.APUESTA, EscenasQuinto.SEGUNDO), nada = primero.or(segundo).negate();
        Predicate<Memoria> calman = fue(EscenasQuinto.CUANTOS, "dos"), uno = fue(EscenasQuinto.CUANTOS, "uno"), hieren = calman.or(uno).negate();
        Predicate<Memoria> lo = d -> d.es(EscenasQuinto.CABALLERO, CAMPANERO, Paso.CONTAR) || d.es(EscenasQuinto.CABALLERO, CAMPANERO, Paso.CONFESAR), responde = lo.and(d -> !d.es(EscenasQuinto.SITIO, SEPULTURERO, Paso.CALLAR)), calla = lo.and(responde.negate()), oculta = lo.negate();
        l.add(negro(CARGA).alEmpezar(m -> {
            todos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            banco.forEach(Vecino::discard);
            c.luz(null);
            c.levantarCerca(BarqueroQuinto.SALA);
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, "lona.n" + suma() + ".david").negro(20, 0));
        l.add(toma(aDaniel, 8, "lona.5.daniel").cuando(primero));
        l.add(toma(aDaniel, 8, "lona.6.daniel").cuando(segundo));
        l.add(toma(aDaniel, 8, "lona.7.daniel").cuando(nada));
        l.add(toma(aDavid, 18, "lona.8.david"));
        // lo que se dijeron con el agua a la cintura
        l.add(toma(aDavid, 8, "lona.9.david").cuando(calman));
        l.add(toma(aDaniel, 20, "lona.10.daniel").cuando(calman));
        l.add(toma(aDaniel, 8, "lona.11.daniel").cuando(uno));
        l.add(toma(aDavid, 20, "lona.12.david").cuando(uno));
        l.add(toma(aDaniel, 24, "lona.13.daniel").cuando(hieren));
        l.add(toma(aDavid, 22, "lona.14.david").cuando(hieren));
        // y lo del otro lado de la reja
        l.add(toma(aDavid, 8, "lona.15.david").cuando(responde));
        l.add(toma(aDaniel, 20, "lona.16.daniel").cuando(responde));
        l.add(toma(aDaniel, 6, "lona.17.daniel").cuando(calla));
        l.add(toma(aDavid, 6, "lona.18.david").cuando(calla));
        l.add(toma(aDaniel, 20, "lona.19.daniel").cuando(calla));
        l.add(toma(aDavid, 14, "lona.20.david").cuando(oculta));
        l.add(toma(aDaniel, 6, "lona.21.daniel").cuando(oculta));
        l.add(toma(aDavid, 20, "lona.22.david").cuando(oculta));
        l.add(toma(dos, 14, "lona.23.urraca"));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
