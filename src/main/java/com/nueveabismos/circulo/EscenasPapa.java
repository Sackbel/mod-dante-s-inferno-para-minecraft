package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Papa;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Atrezo;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La entrada y el final del jefe del sexto círculo. */
final class EscenasPapa {
    static final String FIN = "sexto.papa.fin";
    /** Lo alto de las gradas, delante del trono: a cinco del suelo. */
    private static final double TRONO = 25, ALTO = 5;

    private EscenasPapa() {}

    private static void poner(Papa g, Vec3 p) {
        g.setNoAi(true);
        g.setPos(p);
        g.setYRot(180);
        g.setYBodyRot(180);
        g.setYHeadRot(180);
    }

    /** Otra vez en la sala, y a pelear. */
    static void bajar(Circulo c, Papa g) {
        poner(g, c.en(PapaSexto.SALA, 0, 0, 7));
        g.sinTiara(false);
        g.setNoAi(false);
    }

    private static void humea(Marcha m, Vec3 p, int cuanto) {
        m.mundo.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, cuanto, 0.8, 0.6, 0.8, 0.02);
        m.mundo.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, cuanto / 3, 0.6, 0.5, 0.6, 0.02);
    }

    // --- La entrada ----------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Papa g) {
        Plato s = new Plato(c, PapaSexto.SALA, 0, 4), el = new Plato(c, PapaSexto.SALA, 0, TRONO);
        Vec3 trono = el.p(0, ALTO, 0);
        Plano espaldas = s.entre(0.6, 2.4, -7, 0, 5, 14, 0.2, 2, -5, 0, 6.5, 18), aDaniel = s.fijo(1, 1.6, 1.8, -1.2, 1.5, 0), aDavid = s.fijo(-0.4, 1.7, 2.2, 1.2, 1.6, 0), dos = s.entre(0.4, 2, 4.4, 0, 1.4, 0, 0.1, 1.9, 3.8, 0, 1.4, 0),
                cara = el.entre(1.8, 9.6, -8, 0, 9.6, 0, 1.2, 9.4, -7, 0, 9.8, 0), entero = el.entre(0, 1.4, -15, 0, 8.6, 0, 0, 1.2, -13.4, 0, 9.4, 0), manto = el.entre(-3.2, 6.8, -5, 0, 6.6, 0, -2.6, 6.4, -4.4, 0, 6.2, 0);
        Predicate<Memoria> saben = d -> d.es(Confesionario.VERDAD, "dos"), callan = d -> d.es(Confesionario.VERDAD, "ninguno"), uno = saben.or(callan).negate();
        return Escena.de(PapaSexto.PRESENTACION,
                toma(espaldas, 20, "pontifice.1.papa").negro(14, 0).alEmpezar(m -> {
                    poner(g, trono);
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, 16);
                    sonarles(m, SoundEvents.BELL_RESONATE, 2, 0.5F);
                }),
                toma(aDaniel, 6, "pontifice.2.daniel"),
                toma(dos, 10, "pontifice.3.urraca"),
                toma(cara, 14, "pontifice.4.papa").alEmpezar(m -> humea(m, trono.add(0, 8, 0), 14)),
                toma(aDavid, 8, "pontifice.5.david"),
                // lo que lleva puesto los mira
                toma(manto, 20, "pontifice.6.papa").alEmpezar(m -> sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 3, 0.5F)),
                toma(aDaniel, 8, "pontifice.7.daniel"),
                toma(cara, 16, "pontifice.8.papa"),
                toma(cara, 14, "pontifice.9.papa").cuando(saben),
                toma(aDavid, 8, "pontifice.10.david").cuando(saben),
                toma(cara, 14, "pontifice.11.papa").cuando(callan),
                toma(aDaniel, 8, "pontifice.12.daniel").cuando(callan),
                toma(cara, 14, "pontifice.13.papa").cuando(uno),
                toma(aDavid, 8, "pontifice.14.david").cuando(uno),
                toma(entero, 12, "pontifice.15.papa").alEmpezar(m -> {
                    g.posar(Accion.CAMBIAR);
                    sonarles(m, SoundEvents.WITHER_SPAWN, 1, 0.6F);
                }).al(26, m -> humea(m, trono.add(0, 8, 0), 30)),
                toma(dos, 10, "pontifice.16.david"),
                Paso.toma(8).negro(0, 8).con(Vista.de(dos)),
                Paso.toma(10).negro(10, 0).con(Vista.de(s.fijo(0.4, 2.2, -6, 0, 2.6, 6))).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -2, -8, 0, 4);
                    s.colocar(m, CAMPANERO, 2, -8, 0, 4);
                    bajar(c, g);
                }));
    }

    // --- El final ------------------------------------------------------------------------------------------------------

    private static final double[][] LLAMAS = {{-4.4, 1, 17.2}, {4.4, 1, 17.2}, {-3.9, 2, 19}, {3.9, 2, 19}, {-3.6, 3, 21}, {3.6, 3, 21}, {-3.4, 4, 23}, {3.4, 4, 23}, {-5.6, 1, 17.8}, {5.6, 1, 17.8}};

    /** El montón, y lo que queda de las tres coronas: sitio, tamaño y cuánto está volcado. */
    private static final float[][] RESTOS = {{0, 0, 2.6F, 0.35F, 1.9F, 0}, {-0.2F, 0.3F, 1.6F, 0.35F, 1.2F, 0}, {0.1F, 0.6F, 0.8F, 0.3F, 0.6F, 0}, {1.1F, 0.1F, 0.9F, 0.2F, 0.9F, 0.5F}, {-1.5F, 0.1F, 0.7F, 0.2F, 0.7F, -0.4F}, {0.3F, 0.7F, 0.6F, 0.18F, 0.6F, 0.7F}};

    static Escena fin(Circulo c, Papa g) {
        Plato t = new Plato(c, PapaSexto.SALA, 0, 0);
        Vec3 suyo = t.p(0, ALTO, TRONO), boca = t.p(0, ALTO + 4.1, TRONO - 1.6);
        Vista abajo = Vista.de(t.entre(0.8, 2.6, 8, 0, 6.5, 24, 0.4, 2.8, 9, 0, 7, 24)), sube = Vista.de(t.entre(-6.4, 3.4, 13.6, 0, 3.6, 19, -6, 4.4, 15, 0, 5.4, 21)), aBaculo = Vista.de(t.fijo(-5.4, 7.2, 19.4, 0.2, 7.4, 23.8)), aTiara = Vista.de(t.fijo(4.8, 9.4, 18.6, 0, 10, 25)),
                manos = Vista.de(t.entre(0.4, 7.4, 17.4, 0, 7.8, 24, 0.2, 7.6, 18, 0, 8, 24)), aBoca = Vista.de(t.fijo(3.4, 8.2, 19.6, 0, 8, 23.6)), salta = Vista.de(t.entre(0.6, 2, 9.4, 0, 6, 24, 0.6, 2, 8.4, 0, 6.4, 24));
        Plano dos = t.fijo(0.3, 2, 13.6, 0, 1.35, 9.8), aDaniel = t.fijo(1, 1.6, 11.7, -1.1, 1.5, 9.8), aDavid = t.fijo(-0.5, 1.7, 12, 1.1, 1.6, 9.8), monton = t.entre(1.4, 7, 19.6, 0, 5.4, 25, 1, 6.6, 20.6, 0, 5.2, 25);
        // cada botón, y lo que le sigue, han de poder empezar por su cuenta: si se falla uno, se vuelve a lo que hay tras el último acertado
        Display[] fuego = new Display[LLAMAS.length], farol = new Display[1], restos = new Display[RESTOS.length];
        Consumer<Marcha> arde = m -> {
            poner(g, suyo);
            for (int i = 0; i < LLAMAS.length; i++) if (fuego[i] == null || fuego[i].isRemoved()) {
                double[] l = LLAMAS[i];
                float a = 1.3F + i % 3 * 0.3F;
                fuego[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, t.p(l[0], l[1], l[2]), Registros.LLAMA.get().defaultBlockState(), new Vector3f(-a / 2, 0, -a / 2), new Vector3f(a, a, a)), 15));
            }
        }, alPie = arde.andThen(m -> {
            m.colocar(SEPULTURERO, t.p(-1.7, 0, 13.4), suyo);
            m.colocar(CAMPANERO, t.p(1.7, 0, 13.4), suyo);
        }), arriba = arde.andThen(m -> {
            m.colocar(SEPULTURERO, t.p(-1.6, ALTO - 1, 22.9), suyo);
            m.colocar(CAMPANERO, t.p(1.6, ALTO - 1, 22.9), suyo);
        }), roto = arriba.andThen(m -> {
            g.sinTiara(true);
            g.posar(Accion.DISPUTAR);
        });
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(44).negro(8, 0).con(abajo).alEmpezar(alPie.andThen(m -> {
            g.sinTiara(false);
            g.posar(Accion.CONJURAR);
            sonarles(m, SoundEvents.FIRECHARGE_USE, 2, 0.5F);
        })));
        // 1. Gradas arriba, entre llamas
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(abajo).alEmpezar(alPie));
        l.add(Paso.toma(34).con(sube).alEmpezar(arde.andThen(m -> {
            m.colocar(SEPULTURERO, t.p(-1.7, 1, 16.8), suyo);
            m.colocar(CAMPANERO, t.p(1.7, 1, 16.8), suyo);
            los(m, Movimiento.ESQUIVA);
            sonarles(m, SoundEvents.FIRE_AMBIENT, 2, 0.8F);
        })).al(13, m -> {
            m.colocar(SEPULTURERO, t.p(-1.7, 3, 20.8), suyo);
            m.colocar(CAMPANERO, t.p(1.7, 3, 20.8), suyo);
            los(m, Movimiento.ESQUIVA);
            sonarles(m, SoundEvents.FIRECHARGE_USE, 1.4F, 0.8F);
        }));
        l.add(toma(t.entre(1.6, 9.4, 18, 0, 9.6, 25, 1.2, 9.2, 18.6, 0, 9.8, 25), 8, "tiro.1.papa").alEmpezar(arriba.andThen(m -> g.posar(Accion.CONJURAR))));
        l.add(toma(t.fijo(3.7, ALTO + 0.9, 21.9, 1.5, ALTO + 0.6, 23), 8, "tiro.2.david").alEmpezar(arriba));
        // 2. El báculo, a la guadaña
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GUARDIA)).con(aBaculo).alEmpezar(arriba.andThen(m -> g.posar(Accion.ATAQUE))));
        l.add(Paso.toma(22).con(aBaculo).alEmpezar(arriba.andThen(m -> m.representar(SEPULTURERO, Movimiento.PARRY))).al(3, m -> {
            g.posar(Accion.TAMBALEO);
            Efecto.en(m.mundo, Efecto.Clase.CHOQUE, t.p(-0.8, ALTO + 1.8, 23), 1.4F);
            sonarles(m, SoundEvents.ANVIL_LAND, 1.4F, 1.2F);
        }));
        // 3. La tiara, al badajo
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(aTiara).alEmpezar(arriba.andThen(m -> g.posar(Accion.RENDIDO))));
        l.add(Paso.toma(32).con(aTiara).alEmpezar(arriba.andThen(m -> {
            g.posar(Accion.RENDIDO);
            m.representar(CAMPANERO, Movimiento.BADAJO3);
        })).al(12, m -> {
            g.sinTiara(true);
            g.posar(Accion.TAMBALEO);
            Efecto.en(m.mundo, Efecto.Clase.PIEDRA_ROTA, t.p(0, ALTO + 5, 23.6), 3);
            Efecto.en(m.mundo, Efecto.Clase.EXPLOSION, t.p(0, ALTO + 5, 23.6), 2);
            humea(m, t.p(0, ALTO + 5.6, 24), 40);
            sonarles(m, SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
            sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.5F);
        }));
        // 4. Uno las manos y otro la boca
        l.add(Paso.cadaUno(Mando.machacar(Boton.ACCION, 14), Mando.machacar(Boton.GOLPE, 14)).con(manos).alEmpezar(roto.andThen(m -> los(m, Movimiento.SUJETAR))));
        l.add(Paso.toma(20).con(manos).alEmpezar(roto.andThen(m -> {
            los(m, Movimiento.SUJETAR);
            sonarles(m, SoundEvents.EVOKER_HURT, 2, 0.4F);
            humea(m, boca, 20);
        })));
        // 5. Y dentro, el Farol
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.ACCION)).con(aBoca).alEmpezar(roto));
        l.add(Paso.toma(34).con(aBoca).alEmpezar(roto.andThen(m -> {
            m.representar(SEPULTURERO, Movimiento.DAR);
            m.representar(CAMPANERO, Movimiento.SUJETAR);
            farol[0] = c.utileria(Atrezo.alumbrar(Atrezo.objeto(m.mundo, t.p(-1.1, ALTO + 1, 23.3), Registros.FAROL.get().getDefaultInstance(), new Quaternionf(), 0.9F), 15));
        })).al(3, m -> Atrezo.mover(farol[0], new Vector3f(1.1F, 3, 0), new Quaternionf().rotateY(1.6F), new Vector3f(0.9F), 14)).al(20, m -> {
            Efecto.en(m.mundo, Efecto.Clase.LUZ, boca, 40);
            Efecto.en(m.mundo, Efecto.Clase.ANIMAS, boca, 2);
            sonarles(m, SoundEvents.BEACON_ACTIVATE, 2, 0.8F);
            g.posar(Accion.CAMBIAR);
        }));
        // 6. Y fuera, que arde
        l.add(Paso.aLaVez(Mando.pulsar(Boton.SALTO)).con(salta).alEmpezar(roto.andThen(m -> g.posar(Accion.DISPUTAR))));
        l.add(Paso.toma(56).negro(0, 10).con(salta).alEmpezar(roto.andThen(m -> {
            g.posar(Accion.DISPUTAR);
            los(m, Movimiento.ESQUIVA);
        })).al(8, m -> {
            Efecto.en(m.mundo, Efecto.Clase.EXPLOSION, suyo.add(0, 3, 0), 5);
            Efecto.en(m.mundo, Efecto.Clase.INCENDIO, suyo.add(0, 1, 0), 5);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, suyo, 3);
            for (int i = 0; i < 6; i++) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, suyo.add(m.mundo.random.nextInt(5) - 2, 2 + i * 0.8, -1), 1.4F);
            sonarles(m, SoundEvents.GENERIC_EXPLODE.value(), 2, 0.5F);
            sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 3, 0.5F);
            g.deshacer();
            m.colocar(SEPULTURERO, t.p(-1.8, 0, 13), t.p(-1.8, 0, 0));
            m.colocar(CAMPANERO, t.p(1.8, 0, 13), t.p(1.8, 0, 0));
            los(m, Movimiento.ESQUIVA);
        }).al(24, m -> humea(m, suyo.add(0, 1, 0), 40)));
        // y no queda más que lo que llevaba puesto
        Consumer<Marcha> despues = m -> {
            for (Display d : fuego) if (d != null) d.discard();
            if (farol[0] != null) farol[0].discard();
            los(m, Movimiento.NINGUNO);
            poner(g, suyo);
            if (!g.deshecho()) g.deshacer();
            for (int i = 0; i < RESTOS.length; i++) if (restos[i] == null || restos[i].isRemoved()) {
                float[] x = RESTOS[i];
                restos[i] = c.utileria(Atrezo.bloque(m.mundo, suyo.add(x[0], x[1], -0.6 - i % 3 * 0.3), (i < 3 ? Blocks.GRAY_CONCRETE_POWDER : Blocks.GILDED_BLACKSTONE).defaultBlockState(), new Vector3f(-x[2] / 2, 0, -x[4] / 2), new Vector3f(x[2], x[3], x[4])));
                if (x[5] != 0) Atrezo.mover(restos[i], new Vector3f(-x[2] / 2, 0, -x[4] / 2), new Quaternionf().rotateZ(x[5]), new Vector3f(x[2], x[3], x[4]), 0);
                Atrezo.alumbrar(restos[i], 9);
            }
            m.colocar(SEPULTURERO, t.p(-1.1, 0, 9.8), t.p(0.6, 0, 11));
            m.colocar(CAMPANERO, t.p(1.1, 0, 9.8), t.p(-0.6, 0, 11));
        };
        l.add(toma(monton, 26, "tiro.3.papa").negro(12, 0).alEmpezar(despues.andThen(m -> sonarles(m, SoundEvents.FIRE_EXTINGUISH, 2, 0.4F))).al(2, m -> humea(m, suyo.add(0, 0.4, 0), 20)).al(30, m -> humea(m, suyo.add(0, 0.4, 0), 12)));
        l.add(toma(aDaniel, 12, "tiro.4.daniel"));
        l.add(toma(dos, 14, "tiro.5.urraca"));
        l.add(toma(aDaniel, 8, "tiro.6.daniel"));
        l.add(toma(aDavid, 26, "tiro.7.david").negro(0, 14));
        return new Escena(FIN, l);
    }
}
