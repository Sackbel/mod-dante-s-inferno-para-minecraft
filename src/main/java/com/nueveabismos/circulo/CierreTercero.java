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
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La página recobrada y el pueblo al anochecer, al acabar el tercer círculo. */
final class CierreTercero {
    static final String ID = "tercero.cierre";
    /** Los de las dos páginas anteriores, que siguen tumbados. */
    static final double[][] ANTES = {{-3.4, 101}, {-1.9, 99.4}, {3.2, 101.4}, {4.6, 99.8}, {2.1, 98.6}, {-5, 99}, {-4.6, 103.4}, {5.6, 103.2}, {0.4, 107.4},
            {-6.6, 101.2}, {-3.2, 97.2}, {-0.2, 97.4}, {0.9, 100.2}, {3.8, 97.2}, {6.4, 98.4}, {6.9, 101.2}, {-1.6, 103}, {2.2, 104}, {3.9, 104.8}, {-6.2, 105}, {-2.2, 105.2}, {6.6, 105.4}};
    /** Los de esta. Los seis primeros ya no contestaban; los ocho siguientes estaban con Sancha. */
    static final double[][] AHORA = {{-7.8, 98.6}, {-1.2, 101.4}, {2.7, 100}, {8, 99.8}, {-3.3, 104}, {5.2, 101.6}, {-5.6, 97}, {-0.4, 105.4}, {2.3, 106.2}, {8.6, 102.2}, {-4.9, 101.8}, {4.6, 98.4}, {-7.8, 106}, {5.4, 105.8}};
    private static final int DENTRO = 6, ULTIMOS = 10;
    static final double[] SANCHA = {-2.4, 100.6}, INES = {1.4, 102.6};
    private final Circulo c;
    private final Plato s;
    private final boolean nina, nueve, faltaba, cogida;
    private Display pagina, vela;
    private final List<Vecino> viejos = new ArrayList<>(), nuevos = new ArrayList<>();
    private Vecino sancha, ines;

    CierreTercero(Circulo c) {
        this.c = c;
        s = new Plato(c, "lomo", 0, 0);
        nina = c.progreso().es(EscenasTercero.INES, EscenasTercero.NINA);
        nueve = c.progreso().es(EscenasTercero.INES, EscenasTercero.NUEVE);
        // Daniel pudo quitarle la vela al irse del pueblo
        cogida = "cogida".equals(c.progreso().decision("prologo.vela"));
        faltaba = c.progreso().es(EscenasSegundo.MENCIA, EscenasSegundo.BAILE);
    }

    /** Si está en la página: a los que se tragó no los devuelve. */
    static boolean vuelve(int i, boolean nina, boolean nueve) { return i < DENTRO || nueve || !nina && i < ULTIMOS; }
    private boolean vuelve(int i) { return vuelve(i, nina, nueve); }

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

    private String fila(int i) {
        return "tercero.pagina." + switch (i) {
            case 1 -> nueve ? "1.falta" : "1";
            case 2 -> nina ? "2.falta" : "2";
            case 3 -> nina ? "vacia" : "3";
            default -> nueve ? "4" : "vacia";
        };
    }

    private void caeLaPagina(List<Paso> l) {
        Plano arriba = s.entre(0, 1.8, -5.4, 0, 1, 0.4, 0, 2.1, -4.6, 0, 1.7, 0.4), nombres = s.entre(0, 2, -2.9, 0, 1.7, 0.4, 0, 2, -2.5, 0, 1.7, 0.4), dos = s.fijo(0, 2.2, -4.8, 0, 1.5, 0);
        // esta sale del suelo, de entre las babas, y se va secando
        l.add(Paso.toma(96).negro(14, 0).con(Vista.de(arriba)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -2.2, -0.6, 0, 0.4);
            s.colocar(m, CAMPANERO, 2.2, -0.6, 0, 0.4);
            pagina = c.utileria(Atrezo.bloque(m.mundo, s.p(0, 1.7, 0.4), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
        }).al(2, m -> pagina(0, -3, 0.5F, 0)).al(14, m -> {
            Efecto.en(m.mundo, Efecto.Clase.REVENTON, s.p(0, 0, 0.4), 1.6F);
            sonarles(m, SoundEvents.PLAYER_BURP, 1.6F, 0.4F);
            pagina(0.2F, -0.6F, 0.35F, 16);
        }).al(40, m -> {
            sonarles(m, SoundEvents.SLIME_SQUISH, 1.2F, 0.7F);
            pagina(0, 0, 0, 30);
        }).al(70, m -> sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.4F)));
        Paso enciende = Paso.toma(120).con(Vista.de(nombres));
        for (int i = 0; i < 4; i++) {
            int fila = i;
            boolean vacia = fila(i + 1).endsWith("vacia");
            enciende.al(8 + i * 22, m -> {
                c.utileria(Atrezo.letrero(m.mundo, s.p(0, 2.04 - fila * 0.33, 0.36), texto(fila(fila + 1)).copy().withStyle(e -> e.withFont(NueveAbismos.id("interfaz"))), 180, 0.15F, vacia ? 0x6A5A48 : 0x9A1C08));
                sonarles(m, vacia ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.7F + fila * 0.12F);
            });
        }
        l.add(enciende);
        l.add(toma(dos, 12, nina ? new String[] {"recuento.1.daniel", "recuento.2.david"} : nueve ? new String[] {"recuento.1.daniel", "recuento.3.david", "recuento.4.daniel"} : new String[] {"recuento.1.daniel", "recuento.5.david", "recuento.6.daniel"}));
        l.add(toma(s.fijo(-1, 1.5, -2.6, -2.2, 1.2, -0.6), 10, "recuento.7.urraca"));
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
        }).al(24, m -> {
            for (int i = 0; i < ANTES.length; i++) viejos.add(vecino(i % 3 == 1 ? Quien.HOMBRE : Quien.MUJER, ANTES[i][0], ANTES[i][1], 180 + i * 23 % 40 - 20, Postura.TUMBADO));
            Vecino mencia = vecino(Quien.MENCIA, 0.1, 102, 180, faltaba ? Postura.EN_VELA : Postura.TUMBADO);
            if (faltaba) mencia.bailar(q(0.1, 1, 102), 0, 0);
            viejos.add(mencia);
        }).al(32, m -> {
            for (int i = 0; i < AHORA.length; i++) nuevos.add(vecino(i % 3 == 1 ? Quien.MUJER : i % 2 == 0 ? Quien.HOMBRE : Quien.MUJER, AHORA[i][0], AHORA[i][1], 180 + i * 29 % 50 - 25, Postura.EN_VELA));
            sancha = vecino(Quien.SANCHA, SANCHA[0], SANCHA[1], 180, Postura.EN_VELA);
            ines = vecino(Quien.INES, INES[0], INES[1], 180, Postura.EN_VELA);
            ines.vela(!cogida);
            Quien[] otros = {Quien.GIL, Quien.VIEJO1, Quien.VIEJO2, Quien.BELTRAN};
            double[][] quedan = {{-8.2, 103.6}, {4.6, 107}, {8, 107}, {-4, 107.4}};
            for (int i = 0; i < otros.length; i++) viejos.add(vecino(otros[i], quedan[i][0], quedan[i][1], 180 + i * 17 % 30 - 15, Postura.EN_VELA));
        }));
        Plano plaza = vista(-1.5, 6.6, 89.5, 0, 1.2, 101, 0.5, 4.8, 92, 0, 1.1, 101.4), suelo = vista(-6.4, 4, 93.2, -1.6, 1, 100.4, -5.4, 3.6, 93.8, -1, 1.1, 100.4), panadera = vista(-3.8, 1.9, 97.6, -2.4, 1.6, 100.6, -3.5, 1.8, 98, -2.4, 1.5, 100.6),
                ella = vista(2, 2.9, 100.7, 1.4, 1.3, 102.7, 1.8, 2.5, 101, 1.4, 1.1, 102.6);
        List<Integer> caen = new ArrayList<>();
        for (int i = 0; i < AHORA.length; i++) if (vuelve(i)) caen.add(i);
        // primero se sientan; luego, uno tras otro, se vencen hacia un lado
        Paso cae = Paso.toma(80 + caen.size() * 9).negro(30, 0).con(Vista.de(plaza));
        for (int k = 0; k < caen.size(); k++) {
            int cual = caen.get(k), n = k;
            cae.al(30 + k * 9, m -> {
                nuevos.get(cual).postura(Postura.SENTADO);
                sonarles(m, SoundEvents.WOOL_STEP, 1, 0.6F + n * 0.02F);
            });
            cae.al(54 + k * 9, m -> {
                nuevos.get(cual).postura(Postura.TUMBADO);
                sonarles(m, SoundEvents.WOOL_FALL, 1, 0.6F + n * 0.02F);
            });
        }
        l.add(cae);
        Paso cuenta = Paso.toma(40 + caen.size() * 9).con(Vista.de(suelo));
        for (int i = 0; i < caen.size(); i++) cuenta.al(6 + i * 9, m -> sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F));
        l.add(cuenta);
        // la del horno
        l.add(Paso.toma(70).con(Vista.de(panadera)).al(24, m -> {
            if (nina) return;
            sancha.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.6F);
        }).al(48, m -> {
            if (nina) return;
            sancha.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.PARROT_AMBIENT, 0.8F, 0.5F);
        }));
        // y la de la vela
        l.add(Paso.toma(130).negro(0, 24).con(Vista.de(ella)).al(30, m -> {
            if (nueve) {
                if (cogida) return;
                ines.vela(false);
                vela = c.utileria(Atrezo.bloque(m.mundo, q(INES[0], 1, INES[1] - 0.45), Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, false), new Vector3f(-0.5F, 0.7F, -0.5F), new Vector3f(1)));
                return;
            }
            ines.postura(Postura.SENTADO);
            sonarles(m, SoundEvents.WOOL_STEP, 1.2F, 0.8F);
        }).al(32, m -> {
            if (!nueve || cogida) return;
            Quaternionf r = new Quaternionf().rotateX(-(float) Math.PI / 2);
            Atrezo.mover(vela, r.transform(new Vector3f(-0.5F, 0, -0.5F)).add(0, 0.06F, 0), r, new Vector3f(1), 6);
        }).al(38, m -> { if (nueve && !cogida) sonarles(m, SoundEvents.CANDLE_FALL, 2, 0.8F); }).al(58, m -> {
            if (nueve) return;
            if (cogida) return;
            ines.vela(false);
            sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 2, 0.8F);
        }).al(74, m -> {
            if (nueve) return;
            ines.postura(Postura.TUMBADO);
            sonarles(m, SoundEvents.WOOL_FALL, 1.2F, 0.8F);
        }).al(96, m -> { if (!nueve) sonarles(m, SoundEvents.PARROT_AMBIENT, 0.6F, 0.45F); }));
    }

    private void vuelven(List<Paso> l) {
        Plano dos = s.entre(0.4, 2.1, -4.8, 0, 1.3, 0, 0, 1.9, -4.2, 0, 1.3, 0), aDaniel = s.fijo(0.3, 1.6, -1.7, -1.1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, -1.7, 1.1, 1.6, 0), farol = s.fijo(-0.4, 1.1, -1.4, -1.2, 0.9, 0);
        Predicate<Memoria> confesado = d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.CONFESAR), contado = d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.CONTAR), mentido = d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.MENTIR),
                callado = d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.CALLAR);
        l.add(negro(CARGA).alEmpezar(m -> {
            viejos.forEach(Vecino::discard);
            nuevos.forEach(Vecino::discard);
            sancha.discard();
            ines.discard();
            if (vela != null) vela.discard();
            c.luz(null);
            c.levantarCerca("lomo");
            s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, -0.4);
            s.colocar(m, CAMPANERO, 1.1, 0, -1.1, -0.4);
        }));
        // los de las tres páginas
        l.add(toma(dos, 14, "recuento." + (nina ? 8 : nueve ? 10 : 12) + (faltaba ? "b" : "a") + ".david").negro(20, 0));
        if (nina) {
            l.add(toma(farol, 0, "recuento.14.ines"));
            l.add(toma(aDaniel, 0, "recuento.15.daniel"));
            l.add(toma(farol, 18, "recuento.16.ines"));
        } else if (nueve) {
            l.add(toma(aDaniel, 0, cogida ? "recuento.32.daniel" : "recuento.17.daniel"));
            l.add(toma(aDavid, 0, "recuento.18.david"));
            l.add(toma(aDaniel, 20, cogida ? "recuento.33.daniel" : "recuento.19.daniel"));
        } else {
            l.add(toma(farol, 0, "recuento.20.ines"));
            l.add(toma(aDaniel, 18, "recuento.21.daniel"));
        }
        l.add(toma(aDaniel, 0, "recuento.22.daniel").cuando(confesado));
        l.add(toma(aDavid, 16, "recuento.23.david").cuando(confesado));
        l.add(toma(aDavid, 0, "recuento.24.david").cuando(contado));
        l.add(toma(aDaniel, 16, "recuento.25.daniel").cuando(contado));
        l.add(toma(aDaniel, 0, "recuento.26.daniel").cuando(callado));
        l.add(toma(aDavid, 16, "recuento.27.david").cuando(callado));
        l.add(toma(aDaniel, 0, "recuento.28.daniel").cuando(mentido));
        l.add(toma(aDavid, 0, "recuento.29.david").cuando(mentido));
        l.add(toma(aDaniel, 16, "recuento.30.daniel").cuando(mentido));
        l.add(toma(dos, 14, "recuento.31.urraca"));
        l.add(Paso.toma(30).negro(0, 16).con(Vista.de(s.entre(0, 2.2, -5, 0, 1, 8, 0, 2.4, -4, 0, 0, 8))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 1, 0, 8);
            s.colocar(m, CAMPANERO, 1.1, 1, 0, 8);
        }));
    }
}
