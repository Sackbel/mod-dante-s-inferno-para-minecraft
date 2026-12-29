package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Barquero;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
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
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La entrada y el final del jefe del quinto círculo. */
final class EscenasBarquero {
    static final String FIN = "quinto.barquero.fin";
    /** Donde pisa quien le va en el hombro. */
    private static final int HOMBRO = 5;
    private static final double POPA = BarqueroQuinto.PUESTOS[BarqueroQuinto.POPA][1];

    private EscenasBarquero() {}

    /** El suelo que no se ve, en su hombro. Quien lleva la pelea lo recoge pase lo que pase. */
    static final class Andamio {
        private final List<BlockPos> puestos = new ArrayList<>();

        private void hombro(Circulo c) {
            Sala t = c.sala(BarqueroQuinto.SALA);
            for (int x = -4; x <= -2; x++) for (int z = -2; z <= 0; z++) {
                BlockPos p = new BlockPos(t.x + x, t.y + HOMBRO, t.z + (int) POPA + z);
                if (puestos.contains(p) || !c.obra().hay(p.getX(), p.getY(), p.getZ()).isAir()) continue;
                puestos.add(p);
                c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.BARRIER.defaultBlockState());
            }
        }

        void quitar(Circulo c) {
            if (puestos.isEmpty()) return;
            for (BlockPos p : puestos) c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            puestos.clear();
            double suelo = c.en(BarqueroQuinto.SALA, 0, 0, 0).y;
            for (var j : c.hermanos()) if (j.getY() > suelo + 3) {
                Vec3 p = c.en(BarqueroQuinto.SALA, -2, 0, POPA - 8);
                j.teleportTo(p.x, p.y, p.z);
                j.resetFallDistance();
            }
        }
    }

    private static void poner(Barquero g, Vec3 p) {
        g.setNoAi(true);
        g.setPos(p);
        g.setYRot(180);
        g.setYBodyRot(180);
        g.setYHeadRot(180);
    }

    private static void salpica(Marcha m, Vec3 p, float cuanto) { Efecto.en(m.mundo, Efecto.Clase.SALPICADURA, p, cuanto); }

    // --- La entrada ----------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Barquero g) {
        Plato s = new Plato(c, BarqueroQuinto.SALA, 0, 8), el = new Plato(c, BarqueroQuinto.SALA, 0, POPA);
        Vec3 arriba = el.p(0, 0, 0), abajo = el.p(0, -12, 0);
        Plano espaldas = s.entre(0.5, 2.4, -6, 0, 2.4, 12, 0.2, 2.1, -4.6, 0, 2.6, 16), dos = s.entre(0.4, 2, 4.4, 0, 1.4, 0, 0.1, 1.9, 3.8, 0, 1.4, 0), aDaniel = s.fijo(0.4, 1.6, 2.2, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.2, 1.2, 1.6, 0),
                pies = s.fijo(-2.6, 0.7, 1.6, -1, 0.3, 0), sale = el.entre(-4.6, 1.8, -13, 0, 1.4, 0, -3.4, 2, -14.4, 0, 5, 0), cara = el.entre(1.6, 5.4, -10, 0, 5.8, -1.4, 0.8, 5.6, -8.8, 0, 6, -1.4), entero = el.entre(0, 1.8, -17, 0, 4.4, 0, 0, 1.6, -15.4, 0, 4.8, 0);
        Predicate<Memoria> pregunto = d -> d.es(EscenasQuinto.PEAJE, EscenasQuinto.PREGUNTAR);
        Paso sube = Paso.toma(84).con(Vista.de(sale)).alEmpezar(m -> {
            poner(g, abajo);
            sonarles(m, SoundEvents.WARDEN_EMERGE, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.LADEO, arriba, 0.8F, 1, 60);
        });
        for (int t = 10; t <= 56; t++) {
            double k = Math.pow((t - 10) / 46.0, 0.7);
            sube.al(t, m -> g.setPos(abajo.lerp(arriba, k)));
        }
        for (int t = 8; t <= 54; t += 6) sube.al(t, m -> salpica(m, el.p(m.mundo.random.nextInt(5) - 2, -1, -1), 3));
        sube.al(58, m -> {
            // apoya las manos, y las tablas lo notan
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, el.p(0, 0, -4), 2.4F);
            sonarles(m, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.4F);
        });
        return Escena.de(BarqueroQuinto.PRESENTACION,
                toma(espaldas, 12, "sombrero.1.david").negro(12, 0).alEmpezar(m -> {
                    poner(g, abajo);
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, 16);
                }),
                toma(aDaniel, 6, "sombrero.2.daniel"),
                // prueba a ver
                Paso.toma(26).con(Vista.de(pies)).al(6, m -> pisa(m, s)).al(14, m -> pisa(m, s)),
                toma(dos, 14, "sombrero.3.barquero").alEmpezar(m -> {
                    sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.5F);
                    Efecto.en(m.mundo, Efecto.Clase.LADEO, arriba, -0.5F, 1, 30);
                }),
                sube,
                toma(cara, 14, "sombrero.4.barquero"),
                toma(aDaniel, 8, "sombrero.5.daniel"),
                toma(cara, 14, "sombrero.6.barquero"),
                toma(aDavid, 8, "sombrero.7.david"),
                toma(cara, 14, "sombrero.8.barquero"),
                toma(aDaniel, 6, "sombrero.9.daniel").cuando(pregunto),
                toma(cara, 16, "sombrero.10.barquero").cuando(pregunto),
                toma(aDavid, 10, "sombrero.11.david").cuando(pregunto),
                toma(cara, 16, "sombrero.12.barquero"),
                toma(aDaniel, 8, "sombrero.13.daniel"),
                toma(entero, 30, "sombrero.14.david").alEmpezar(m -> {
                    g.posar(Accion.CAMBIAR);
                    sonarles(m, SoundEvents.WARDEN_ROAR, 2, 0.5F);
                }),
                Paso.toma(6).con(Vista.de(entero)).alEmpezar(m -> {
                    poner(g, arriba);
                    g.setNoAi(false);
                }));
    }

    private static void pisa(Marcha m, Plato s) {
        Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(-1.2, 0, 0), 0.3F);
        sonarles(m, SoundEvents.WOOD_HIT, 1.6F, 0.7F);
    }

    // --- El final ------------------------------------------------------------------------------------------------------

    private static final int TROZOS = 9;
    private static final float GRUESO = 1.1F, TROZO = 2;

    static Escena fin(Circulo c, Barquero g, Andamio a) {
        Plato s = new Plato(c, BarqueroQuinto.SALA, 0, POPA);
        Vec3 suyo = s.p(0, 0, 0), eje = s.p(-1.4, 0, -18.5);
        Vista lejos = Vista.de(s.entre(-7, 2.6, -13, 0, 3.4, 0, -4.6, 3.2, -14, 0, 3.8, 0)), aRemo = Vista.de(s.fijo(-3.6, 2.3, -10.6, 0.6, 2.4, -4)), aDavidRemo = Vista.de(s.fijo(-1.2, 1.7, -8.6, 2.4, 1.7, -5.4)),
                aMano = Vista.de(s.fijo(-5, 1.7, -8.6, -0.8, 1.6, -4.4)), salta = Vista.de(s.fijo(-6.6, 3, -9, -1.6, 4, -1.6)), arriba = Vista.de(s.fijo(-5.6, 7.4, -5.6, -1.4, 5.8, -1)),
                pie = Vista.de(s.fijo(3.4, 1.4, -21.4, -0.8, 3.6, -14)), guia = Vista.de(s.entre(6.4, 3, -14, -0.6, 4.4, -4, 5.8, 3.6, -13, -0.4, 4.8, -3));
        Plano dos = s.fijo(0.3, 2, -3.6, 0, 1.35, -7.4), aDaniel = s.fijo(0.5, 1.6, -5.2, -1.1, 1.45, -7.4), aDavid = s.fijo(-0.5, 1.7, -5.2, 1.1, 1.6, -7.4), agua = s.entre(0.4, 2.4, -11, 0, 0.6, 2, 0.2, 2.8, -12, 0, 1, 4), ultimo = s.entre(0.7, 2.6, -11, 0, 1.7, -1.6, 0.4, 2.3, -9.8, 0, 1.6, -1.6);
        // cada botón, y lo que le sigue, han de poder empezar por su cuenta: si se falla uno, se vuelve a lo que hay tras el último acertado
        Display[] remo = new Display[2], palo = new Display[TROZOS];
        Consumer<Marcha> deRemo = m -> {
            poner(g, suyo);
            // el que se ve ya no es el suyo
            g.sinRemo(true);
            g.posar(Accion.DISPUTAR);
            for (int i = 0; i < 2; i++) if (remo[i] == null || remo[i].isRemoved())
                remo[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, s.p(0, 1.15, -5.9), Blocks.STRIPPED_DARK_OAK_WOOD.defaultBlockState(), new Vector3f(i == 0 ? -4.6F : 0, 0, -0.2F), new Vector3f(4.6F, 0.4F, 0.4F)), 9));
            m.colocar(SEPULTURERO, s.p(-1.7, 0, -6.7), s.p(-1.7, 0, 0));
            m.colocar(CAMPANERO, s.p(1.7, 0, -6.7), s.p(1.7, 0, 0));
            los(m, Movimiento.SUJETAR);
        }, sinRemo = m -> { for (Display d : remo) if (d != null) d.discard(); }, frente = m -> {
            sinRemo.accept(m);
            a.quitar(c);
            poner(g, suyo);
            m.colocar(SEPULTURERO, s.p(-1.7, 0, -5.8), suyo);
            m.colocar(CAMPANERO, s.p(1.9, 0, -6.6), suyo);
        }, encima = m -> {
            sinRemo.accept(m);
            poner(g, suyo.add(0, 0.6, 0));
            // derecho, que si no el hombro se le va de debajo
            g.posar(Accion.DISPUTAR);
            a.hombro(c);
            erguir(c, m, palo, eje);
            m.colocar(SEPULTURERO, s.p(-2.7, HOMBRO, -0.4), eje);
            m.colocar(CAMPANERO, s.p(-0.2, 0, -19.6), eje.add(0.6, 0, 1));
        };
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(46).negro(8, 0).con(lejos).alEmpezar(m -> {
            poner(g, suyo);
            g.posar(Accion.RENDIDO);
            m.colocar(SEPULTURERO, s.p(-1.8, 0, -6), suyo);
            m.colocar(CAMPANERO, s.p(1.8, 0, -6), suyo);
            sonarles(m, SoundEvents.WARDEN_HURT, 2, 0.4F);
        }));
        // 1. Le quedan fuerzas para un golpe de remo, y se agarran a él
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(aRemo).alEmpezar(deRemo));
        l.add(Paso.toma(22).con(aRemo).alEmpezar(deRemo.andThen(m -> {
            sonarles(m, SoundEvents.WOOD_BREAK, 2, 0.4F);
            salpica(m, s.p(0, -1, -2), 3);
        })));
        // 2. El mayor tira
        l.add(Paso.individual(CAMPANERO, Mando.machacar(Boton.ACCION, 16)).con(aDavidRemo).alEmpezar(deRemo));
        l.add(Paso.toma(26).con(aDavidRemo).alEmpezar(deRemo.andThen(m -> m.representar(CAMPANERO, Movimiento.TIRAR))).al(9, m -> {
            sonarles(m, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2, 0.6F);
            Efecto.en(m.mundo, Efecto.Clase.PIEDRA_ROTA, s.p(0, 1.3, -5.9), 1);
            g.posar(Accion.TAMBALEO);
            // se parte por la mitad
            Atrezo.mover(remo[0], new Vector3f(-5.4F, -1, -0.6F), new Quaternionf().rotateY(0.5F), new Vector3f(4.6F, 0.4F, 0.4F), 7);
            Atrezo.mover(remo[1], new Vector3f(0.8F, -1, 0.4F), new Quaternionf().rotateY(0.6F), new Vector3f(4.6F, 0.4F, 0.4F), 7);
        }));
        // 3. Se agarra a la borda, y el menor le corta los dedos
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(aMano).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.RENDIDO);
            sonarles(m, SoundEvents.WOOD_BREAK, 2, 0.6F);
        })));
        l.add(Paso.toma(22).con(aMano).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.RENDIDO);
            m.representar(SEPULTURERO, Movimiento.LIGERO4);
        })).al(7, m -> {
            Efecto.en(m.mundo, Efecto.Clase.SALPICADURA, s.p(-1.8, 0.8, -4), 2);
            Efecto.en(m.mundo, Efecto.Clase.CHOQUE, s.p(-1.8, 0.8, -4), 1.4F);
            sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 2, 0.5F);
            sonarles(m, SoundEvents.WARDEN_HURT, 2, 0.6F);
        }));
        // 4. Al hombro
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(salta).alEmpezar(frente.andThen(m -> g.posar(Accion.DISPUTAR))));
        l.add(Paso.toma(30).negro(0, 6).con(salta).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.DISPUTAR);
            m.representar(SEPULTURERO, Movimiento.ESQUIVA);
        })).al(9, m -> {
            g.setPos(suyo.add(0, 0.6, 0));
            a.hombro(c);
            m.colocar(SEPULTURERO, s.p(-2.7, HOMBRO, -0.4), eje);
            sonarles(m, SoundEvents.SLIME_ATTACK, 1.6F, 0.5F);
        }));
        // 5. El mayor, a la base del palo que queda en pie
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GOLPE)).negro(6, 0).con(pie).alEmpezar(encima.andThen(m -> inclinar(palo, 0, 0))));
        l.add(Paso.toma(40).con(pie).alEmpezar(encima.andThen(m -> {
            inclinar(palo, 0, 0);
            m.representar(CAMPANERO, Movimiento.BADAJO3);
        })).al(12, m -> {
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, eje, 1);
            sonarles(m, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2, 0.5F);
            sonarles(m, SoundEvents.BELL_BLOCK, 1, 0.6F);
            inclinar(palo, 14, 26);
        }));
        // 6. Y entre los dos, uno en cada punta, a donde lo quieren
        l.add(Paso.aLaVez(Mando.pulsar(Boton.GUARDIA)).con(guia).alEmpezar(encima.andThen(m -> {
            inclinar(palo, 14, 0);
            m.representar(SEPULTURERO, Movimiento.TIRAR);
            m.representar(CAMPANERO, Movimiento.EMPUJON);
        })));
        Paso cae = Paso.toma(66).negro(0, 8).con(guia).alEmpezar(encima.andThen(m -> {
            inclinar(palo, 14, 0);
            los(m, Movimiento.TIRAR);
        })).al(2, m -> inclinar(palo, 38, 9)).al(11, m -> inclinar(palo, 70, 7)).al(18, m -> {
            Efecto.en(m.mundo, Efecto.Clase.REVENTON, s.p(0, 6, -2), 3);
            Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, s.p(0, 5, -2), 1);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, -5), 2.4F);
            sonarles(m, SoundEvents.BELL_BLOCK, 3, 0.4F);
            sonarles(m, SoundEvents.ANVIL_LAND, 2, 0.4F);
            sonarles(m, SoundEvents.WARDEN_DEATH, 3, 0.4F);
            g.posar(Accion.TAMBALEO);
        }).al(30, m -> g.posar(Accion.RENDIDO));
        l.add(cae);
        // se va escurriendo, con la barbilla en la borda
        Consumer<Marcha> abajo = m -> {
            a.quitar(c);
            sinRemo.accept(m);
            for (Display d : palo) if (d != null) d.discard();
            los(m, Movimiento.NINGUNO);
            s.colocar(m, SEPULTURERO, -2.8, -6.6, 0, 0);
            s.colocar(m, CAMPANERO, 2.8, -6.6, 0, 0);
        };
        l.add(toma(ultimo, 30, "pasaje.1.barquero").negro(10, 0).alEmpezar(abajo.andThen(m -> {
            poner(g, s.p(0, -3.2, 0));
            g.posar(Accion.DISPUTAR);
        })));
        Paso hunde = Paso.toma(76).con(Vista.de(agua)).alEmpezar(m -> sonarles(m, SoundEvents.DROWNED_DEATH_WATER, 2, 0.4F));
        for (int t = 1; t <= 54; t++) {
            double k = Math.pow(t / 54.0, 1.5);
            hunde.al(t, m -> g.setPos(s.p(0, -3.2 - 10 * k, 0)));
        }
        for (int t = 6; t <= 60; t += 9) hunde.al(t, m -> salpica(m, s.p(m.mundo.random.nextInt(5) - 2, -1, 0), 2));
        l.add(hunde);
        l.add(toma(aDaniel, 10, "pasaje.2.daniel").alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, -7.4, 0.6, -6);
            s.colocar(m, CAMPANERO, 1.1, -7.4, -0.6, -6);
        }));
        l.add(toma(aDavid, 14, "pasaje.3.david"));
        l.add(toma(dos, 14, "pasaje.4.urraca"));
        l.add(toma(aDaniel, 8, "pasaje.5.daniel"));
        l.add(toma(aDavid, 8, "pasaje.6.david"));
        l.add(toma(aDaniel, 6, "pasaje.7.daniel"));
        l.add(toma(aDavid, 26, "pasaje.8.david").negro(0, 14));
        return new Escena(FIN, l);
    }

    /** El palo de la barca, de pie, a trozos. */
    private static void erguir(Circulo c, Marcha m, Display[] palo, Vec3 eje) {
        for (int i = 0; i < TROZOS; i++) if (palo[i] == null || palo[i].isRemoved())
            palo[i] = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, eje, (i % 4 == 3 ? Blocks.CHAIN : i % 2 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_LOG).defaultBlockState(), esquina(i), new Vector3f(GRUESO, TROZO, GRUESO)), 8));
    }

    private static Vector3f esquina(int i) { return new Vector3f(-GRUESO / 2, i * TROZO, -GRUESO / 2); }

    /** Hacia él, en grados desde la vertical. */
    private static void inclinar(Display[] palo, float grados, int ticks) {
        Quaternionf q = new Quaternionf().rotateX(grados * net.minecraft.util.Mth.DEG_TO_RAD);
        for (int i = 0; i < TROZOS; i++) if (palo[i] != null) Atrezo.mover(palo[i], q.transform(esquina(i)), q, new Vector3f(GRUESO, TROZO, GRUESO), ticks);
    }
}
