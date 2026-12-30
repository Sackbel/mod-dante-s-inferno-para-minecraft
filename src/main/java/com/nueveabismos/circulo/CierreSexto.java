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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el sexto círculo. El último de la página es el cura, y solo vuelve si lo perdonaron. */
final class CierreSexto {
    static final String ID = "sexto.cierre";
    /** Los doce que no son el cura. */
    static final double[][] AHORA = {{-3.6, 111.8}, {4, 111.8}, {2.6, 92.4}, {1, 111.8}, {-3.8, 92.4}, {5.4, 93}, {-5.6, 110.2}, {6.2, 110.4}, {-10, 105.2}, {0.2, 92.4}, {-1.4, 111.2}, {-3.2, 109.6}};
    static final double[] BELTRAN = {-4, 107.4};
    private final Circulo c;
    private final Plato s;
    private final CierreQuinto quinto;
    private final CierreCuarto antes;
    private final boolean perdonado;
    private Display pagina;
    private final List<Vecino> todos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino cura;

    CierreSexto(Circulo c) {
        this.c = c;
        s = new Plato(c, PapaSexto.SALA, 0, 0);
        quinto = new CierreQuinto(c);
        antes = quinto.antes();
        perdonado = c.progreso().es(EscenasSexto.BELTRAN, EscenasSexto.PERDONAR);
    }

    int vuelven() { return perdonado ? 13 : 12; }
    /** Con los de las cinco páginas anteriores. */
    int suma() { return vuelven() + quinto.suma(); }

    Escena escena() {
        List<Paso> l = new ArrayList<>();
        saleLaPagina(l);
        anochece(l);
        despues(l);
        return new Escena(ID, l);
    }

    /** Los de esta página cuando ya ha pasado; al cura, si no lo perdonaron, se lo ve de pie. */
    List<Vecino> delSexto() {
        List<Vecino> l = new ArrayList<>();
        for (int i = 0; i < AHORA.length; i++) l.add(antes.vecino(i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 41 % 50 - 25, Postura.TUMBADO));
        l.add(antes.vecino(Quien.BELTRAN, BELTRAN[0], BELTRAN[1], 177, perdonado ? Postura.TUMBADO : Postura.EN_VELA));
        return l;
    }

    CierreQuinto quinto() { return quinto; }

    /** Esta es de ceniza: se junta sola en el aire, y los nombres son lo que aún arde. */
    private void saleLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 1, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0), farol = s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6);
        Paso junta = Paso.toma(96).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            pagina = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.BLACK_CONCRETE_POWDER.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 6));
        }).al(34, m -> {
            pagina(0.1F, 0.06F, 34);
            sonarles(m, SoundEvents.SAND_FALL, 2, 0.5F);
        }).al(70, m -> {
            pagina(0, 1, 16);
            sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.5F);
        });
        for (int t = 6; t <= 66; t += 4) {
            double r = 2.4 - t * 0.034;
            int k = t;
            junta.al(t, m -> {
                var p = s.p(Math.cos(k * 0.5) * r, 0.4 + k * 0.02, 0.4 + Math.sin(k * 0.5) * r * 0.4);
                m.mundo.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 5, 0.3, 0.15, 0.2, 0.01);
                m.mundo.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0.3, 0.15, 0.2, 0.01);
            });
        }
        l.add(junta);
        Paso enciende = Paso.toma(100).con(Vista.de(nombres));
        for (int i = 0; i < 3; i++) {
            int fila = i;
            enciende.al(8 + i * 24, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 1.96 - fila * 0.38, 0.36), texto("sexto.pagina." + (fila + 1) + (fila == 2 && !perdonado ? ".sin" : "")).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, 0xFF9A48));
                sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
                sonarles(m, SoundEvents.FIRECHARGE_USE, 0.4F, 1.6F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, "tizne.1.daniel", "tizne.2.david"));
        l.add(toma(dos, 10, "tizne.3.daniel"));
        l.add(toma(farol, 10, perdonado ? "tizne.4.urraca" : "tizne.5.urraca"));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 24)).libre().con(Vista.de(nombres)));
        l.add(Paso.toma(20).negro(0, 16).con(Vista.de(nombres)).alEmpezar(m -> {
            los(m, Movimiento.DAR);
            sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 0.3), 3);
        }));
    }

    /** Se abre a lo ancho, como un papel que se quema al revés. */
    private void pagina(float g, float abierta, int ticks) {
        Quaternionf r = new Quaternionf().rotateZ(g);
        Atrezo.mover(pagina, r.transform(new Vector3f(-1.6F, -0.8F * abierta, 0)), r, new Vector3f(3.2F, 1.6F * abierta, 0.02F), ticks);
    }

    private void anochece(List<Paso> l) {
        l.add(negro(CARGA + 36).alEmpezar(m -> {
            c.luz(Ambiente.OCASO);
            Hondovalle.otraVez(m.mundo);
            m.colocar(SEPULTURERO, CierreCuarto.q(-2.4, 1, 88), CierreCuarto.q(0, 1, 104));
            m.colocar(CAMPANERO, CierreCuarto.q(-3.6, 1, 88), CierreCuarto.q(0, 1, 104));
        }).al(24, m -> todos.addAll(antes.deLosDosPrimeros())).al(30, m -> todos.addAll(antes.delTercero())).al(36, m -> todos.addAll(antes.delCuarto())).al(42, m -> todos.addAll(quinto.delQuinto())).al(48, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(antes.vecino(i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 41 % 50 - 25, Postura.EN_VELA));
            cura = antes.vecino(Quien.BELTRAN, BELTRAN[0], BELTRAN[1], 177, Postura.EN_VELA);
        }));
        Plano plaza = CierreCuarto.vista(2.5, 7.8, 87.6, 0, 1, 102, 0.5, 6.2, 89.6, 0, 1, 102.4), suelo = CierreCuarto.vista(7.6, 3.6, 91.4, 6.4, 1, 97.6, 6.4, 3.2, 92, 4.6, 1, 98), aCura = CierreCuarto.vista(-2.2, 2.6, 104.6, -4, 2, 107.4, -2.8, 2.4, 105, -4, 1.5, 107.4);
        Paso cae = Paso.toma(90 + AHORA.length * 9).negro(30, 0).con(Vista.de(plaza));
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
        Paso cuenta = Paso.toma(40 + AHORA.length * 9).con(Vista.de(suelo));
        for (int i = 0; i < AHORA.length; i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // el último. Antes de sentarse mira a un lado y a otro, por si queda alguien a quien cobrarle
        l.add(Paso.toma(170).negro(0, 24).con(Vista.de(aCura)).al(28, m -> mirar(m, 120)).al(52, m -> mirar(m, 235)).al(78, m -> mirar(m, 177)).al(92, m -> {
            if (!perdonado) return;
            cura.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.5F);
        }).al(118, m -> {
            if (perdonado) {
                cura.postura(Postura.TUMBADO);
                sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.5F);
            } else sonarles(m, SoundEvents.PARROT_FLY, 1, 0.5F); // el cuervo no lo cuenta
        }).al(136, m -> { if (perdonado) sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.45F); }));
    }

    private void mirar(com.nueveabismos.escena.Marcha m, float giro) {
        if (!perdonado) return;
        cura.setYRot(giro);
        cura.setYBodyRot(giro);
        cura.setYHeadRot(giro);
        sonarles(m, SoundEvents.WOOL_STEP, 0.5F, 0.8F);
    }

    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }

    private void despues(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0);
        Predicate<Memoria> perdona = fue(EscenasSexto.BELTRAN, EscenasSexto.PERDONAR), deja = fue(EscenasSexto.BELTRAN, EscenasSexto.DEJAR), huye = perdona.or(deja).negate();
        Predicate<Memoria> saben = fue(Confesionario.VERDAD, "dos"), hablaDaniel = fue(Confesionario.VERDAD, "daniel"), hablaDavid = fue(Confesionario.VERDAD, "david"), callan = saben.or(hablaDaniel).or(hablaDavid).negate();
        l.add(negro(CARGA).alEmpezar(m -> {
            todos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            cura.discard();
            c.luz(null);
            c.levantarCerca(PapaSexto.SALA);
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        l.add(toma(dos, 14, "tizne.n" + suma() + ".david").negro(20, 0));
        l.add(toma(aDaniel, 8, "tizne.6.daniel").cuando(perdona));
        l.add(toma(aDavid, 18, "tizne.7.david").cuando(perdona));
        l.add(toma(aDaniel, 8, "tizne.8.daniel").cuando(deja));
        l.add(toma(aDavid, 18, "tizne.9.david").cuando(deja));
        l.add(toma(aDaniel, 8, "tizne.10.daniel").cuando(huye));
        l.add(toma(aDavid, 18, "tizne.11.david").cuando(huye));
        // y lo que se dijeron, o no, de rodillas
        l.add(toma(aDavid, 8, "tizne.12.david").cuando(saben));
        l.add(toma(aDaniel, 8, "tizne.13.daniel").cuando(saben));
        l.add(toma(dos, 20, "tizne.14.urraca").cuando(saben));
        l.add(toma(aDaniel, 8, "tizne.15.daniel").cuando(hablaDaniel));
        l.add(toma(aDavid, 24, "tizne.16.david").cuando(hablaDaniel));
        l.add(toma(aDavid, 8, "tizne.17.david").cuando(hablaDavid));
        l.add(toma(aDaniel, 24, "tizne.18.daniel").cuando(hablaDavid));
        l.add(toma(aDaniel, 8, "tizne.19.daniel").cuando(callan));
        l.add(toma(aDavid, 6, "tizne.20.david").cuando(callan));
        l.add(toma(aDaniel, 20, "tizne.21.daniel").cuando(callan));
        l.add(toma(dos, 14, "tizne.22.urraca"));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
