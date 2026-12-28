package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Consorte;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Inseparable;
import com.nueveabismos.entidad.Reina;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La entrada y el final del jefe del segundo círculo. */
final class EscenasReina {
    static final String ID = "segundo.reina", UNIDA = "unida", REMATADA = "rematada";
    /** Lo alto que sube la pelea del final. */
    private static final int ALTO = 4;

    private EscenasReina() {}

    /** Donde se ponen de pie cuando están en el aire; lo quita quien lleva la pelea. */
    interface Posadero { void poner(Vec3 p); }

    private static void encarar(Inseparable e, Vec3 a) {
        float g = Efecto.hacia(e.position(), a);
        e.setYRot(g);
        e.setYBodyRot(g);
        e.setYHeadRot(g);
    }

    private static void poner(Inseparable e, Vec3 p, Vec3 mira) {
        e.teleportTo(p.x, p.y, p.z);
        e.setDeltaMovement(Vec3.ZERO);
        encarar(e, mira);
    }

    /** Lo lleva de un sitio a otro mientras dura el paso. */
    private static Paso llevar(Paso p, int desde, int hasta, Supplier<? extends Inseparable> quien, Vec3 a, Vec3 b) {
        for (int t = desde; t <= hasta; t++) {
            double k = (t - desde) / (double) (hasta - desde), s = k * k * (3 - 2 * k);
            p.al(t, m -> { if (quien.get() != null) quien.get().setPos(a.lerp(b, s)); });
        }
        return p;
    }

    // --- La entrada ------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Reina r, Consorte k) {
        Plato s = new Plato(c, "ojo", 0, 0);
        Vec3 ella = s.p(-4.6, 0, 6), el = s.p(5, 0, 6);
        Plano cara = s.entre(-3.4, 3, 1.9, -4.6, 2.55, 6, -3.7, 2.9, 2.5, -4.6, 2.6, 6), suyo = s.entre(3.2, 2, 1.6, 5, 1.9, 6, 3.8, 1.9, 2.2, 5, 2, 6),
                aDaniel = s.fijo(0.6, 1.5, -2.1, -1, 1.45, -4), aDavid = s.fijo(-0.4, 1.6, -2.1, 1, 1.6, -4), hilo = s.entre(0, 1.4, 1.2, 0, 1.6, 8, 0, 2, -0.6, 0, 2, 8);
        Paso abre = Paso.toma(74).negro(14, 0).con(Vista.de(s.entre(0, 1.2, -11, 0, 3.4, 6, 0, 2, -8.4, 0, 2.2, 6))).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1, -4, 0, 6);
            s.colocar(m, CAMPANERO, 1, -4, 0, 6);
            poner(r, ella, s.p(0, 0, -4));
            poner(k, el, ella);
            sonarles(m, SoundEvents.GHAST_AMBIENT, 1.4F, 0.5F);
        });
        Paso ata = Paso.toma(46).con(Vista.de(hilo)).alEmpezar(m -> sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.6F));
        for (int t = 1; t < 46; t += 5) ata.al(t, m -> Efecto.sobre(k, Efecto.Clase.HILO, 3, r.getId(), 12));
        return Escena.de(ReinaSegundo.PRESENTACION,
                abre,
                toma(cara, 10, "huracan.1.reina"),
                toma(aDaniel, 6, "huracan.2.daniel"),
                toma(suyo, 14, "huracan.3.reina").alEmpezar(m -> k.posar(Accion.AGARRAR)).al(40, m -> sonarles(m, SoundEvents.SKELETON_STEP, 1.4F, 0.5F)),
                toma(aDaniel, 6, "huracan.4.daniel"),
                toma(suyo, 16, "huracan.5.reina").al(20, m -> {
                    for (Hermano h : EscenasPrimero.DOS) EscenasPrimero.motas(m, h, ParticleTypes.WHITE_ASH, el.add(-0.6, 1.4, 0), 12, 0.3, 0.3, 0.02);
                    sonarles(m, SoundEvents.SKELETON_AMBIENT, 1, 0.5F);
                }),
                ata,
                toma(cara, 10, "huracan.6.reina"),
                toma(aDavid, 26, "huracan.7.david").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1, -4, 1, -3.8)),
                toma(cara, 12, "huracan.8.reina").al(16, m -> r.posar(Accion.CONJURAR)).negro(0, 6).al(30, m -> {
                    k.posar(Accion.NINGUNA);
                    sonarles(m, SoundEvents.GHAST_SCREAM, 1.6F, 0.6F);
                }));
    }

    // --- El final --------------------------------------------------------------------------------------------

    /** Lo que da vueltas alrededor mientras sopla. */
    private static final class Torbellino {
        private static final Block[] QUE = {Blocks.QUARTZ_PILLAR, Blocks.CHISELED_QUARTZ_BLOCK, Blocks.POLISHED_BLACKSTONE, Blocks.QUARTZ_BRICKS, Blocks.PURPLE_STAINED_GLASS, Blocks.CALCITE};
        private final Circulo c;
        private final Plato s;
        private final List<Display> todo = new ArrayList<>();
        private float vuelta, prisa = 0.075F;

        Torbellino(Circulo c, Plato s) {
            this.c = c;
            this.s = s;
        }

        private Vec3 sitio(int i) {
            double a = vuelta + i * 2.4, lejos = 7 + i * 5 % 7;
            return s.p(Math.cos(a) * lejos, 1.5 + i * 3 % 8 + Math.sin(a * 2) * 0.5, 3 + Math.sin(a) * lejos);
        }

        void empezar(Marcha m) {
            for (int i = 0; i < 12; i++) {
                float k = 0.7F + i * 7 % 5 * 0.25F;
                Display d = c.utileria(Atrezo.deslizar(Atrezo.bloque(m.mundo, sitio(i), QUE[i % QUE.length].defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 3));
                Quaternionf q = new Quaternionf().rotateXYZ(i, i * 2, i * 0.7F);
                Atrezo.mover(d, q.transform(new Vector3f(-k / 2, -k, -k / 2)), q, new Vector3f(k, k * (1 + i % 3), k), 1);
                todo.add(d);
            }
        }

        void girar(Marcha m) {
            // tras un fallo se sigue por la mitad, y hay que volver a levantarlo
            if (todo.isEmpty()) empezar(m);
            vuelta += prisa;
            for (int i = 0; i < todo.size(); i++) {
                Vec3 p = sitio(i);
                todo.get(i).setPos(p.x, p.y, p.z);
            }
        }

        /** Se viene todo abajo. */
        void caer() {
            for (Display d : todo) d.setPos(d.getX(), s.p(0, 0, 0).y - 9, d.getZ());
            todo.clear();
        }

        Paso en(Paso p, int ticks) {
            for (int t = 1; t < ticks; t += 2) p.al(t, this::girar);
            return p;
        }
    }

    static Escena fin(Circulo c, Reina r, Posadero posa) {
        Plato s = new Plato(c, "ojo", 0, 0);
        Torbellino v = new Torbellino(c, s);
        Consorte[] el = new Consorte[1];
        Display[] cosa = new Display[2];
        Vec3 bajo = s.p(0, 0, 3), alta = s.p(0, ALTO + 0.4, 3), suelo = s.p(-2.8, 0, 3), lejos = s.p(4.6, 0, 3.4);
        Vista sube = Vista.de(s.entre(-6.5, 1.4, -8, 0, 3, 3, -4.5, 2, -9, 0, 5.4, 3)), izq = Vista.de(s.fijo(-7, ALTO + 2.4, -4.6, -0.6, ALTO + 1.6, 1.4)), der = Vista.de(s.fijo(7, ALTO + 2, -4.4, 0.6, ALTO + 2, 1.4)),
                cara = Vista.de(s.fijo(0.4, ALTO + 2.7, -4.2, 0, ALTO + 2.2, 3)), abajo = Vista.de(s.entre(0.4, 2.6, -6.6, 0.4, 1.4, 3, 0.4, 2.2, -5.4, 0.4, 1.4, 3));
        Plano aElla = s.fijo(-1.9, 1.7, -0.4, -2.8, 1.5, 3), aEl = s.fijo(3, 2, -0.4, 4.6, 1.9, 3.4), aDaniel = s.fijo(0.5, 1.5, -1.4, -1, 1.45, -3.2), aDavid = s.fijo(-0.4, 1.6, -1.4, 1, 1.6, -3.2),
                dos = s.fijo(0, 1.9, -1, 0, 1.4, -3.6), medio = s.entre(0.4, 1.9, -1.6, 0, 1.7, 3, 0.2, 1.8, -0.9, 0, 1.8, 3);
        java.util.function.Consumer<Marcha> arriba = m -> {
            enElAire(c, s, posa, m, SEPULTURERO, -2.6, -0.6);
            enElAire(c, s, posa, m, CAMPANERO, 2.6, -0.6);
            poner(r, alta, s.p(0, 0, -4));
        };
        Predicate<Memoria> unida = d -> d.es(ID, UNIDA), rematada = d -> d.es(ID, REMATADA), rota = d -> d.es(ID, Paso.DESACUERDO);

        List<Paso> l = new ArrayList<>();
        l.add(llevar(v.en(Paso.toma(46).negro(6, 0).con(sube).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.8, -3, 0, 3);
            s.colocar(m, CAMPANERO, 1.8, -3, 0, 3);
            poner(r, bajo, s.p(0, 0, -4));
            r.posar(Accion.CONJURAR);
            sonarles(m, SoundEvents.GHAST_WARN, 1.8F, 0.5F);
        }), 46), 4, 40, () -> r, bajo, alta));
        // 1. Los dos saltan al ojo
        l.add(v.en(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(sube).alEmpezar(m -> poner(r, alta, s.p(0, 0, -4))), 60));
        l.add(v.en(Paso.toma(26).negro(4, 0).con(izq).alEmpezar(arriba.andThen(m -> {
            los(m, Movimiento.BALANCEO);
            sonarles(m, SoundEvents.PHANTOM_SWOOP, 1.6F, 0.6F);
            cosa[0] = columna(c, m, s.p(-13, ALTO + 1, -1.4));
        })).al(8, m -> cosa[0].setPos(s.p(-7.4, ALTO + 1, -1))), 26));
        // 2. Una torre que da vueltas
        l.add(v.en(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izq).alEmpezar(arriba), 60));
        l.add(v.en(Paso.toma(22).con(izq).alEmpezar(m -> {
            m.representar(SEPULTURERO, Movimiento.ESQUIVA);
            if (cosa[0] == null) cosa[0] = columna(c, m, s.p(-7.4, ALTO + 1, -1));
            cosa[0].setPos(s.p(3, ALTO + 2, -5));
            sonarles(m, SoundEvents.ENDER_DRAGON_FLAP, 1.8F, 0.5F);
        }).al(8, m -> cosa[0].setPos(s.p(13, ALTO, -3))), 22));
        // 3. Una campana que cae
        l.add(v.en(Paso.toma(16).con(der).alEmpezar(arriba.andThen(m -> {
            if (cosa[0] != null) cosa[0].discard();
            cosa[1] = c.utileria(Atrezo.deslizar(Atrezo.bloque(m.mundo, s.p(1.9, ALTO + 13, 1.2), Blocks.BELL.defaultBlockState(), new Vector3f(-1.1F, 0, -1.1F), new Vector3f(2.2F)), 14));
            sonarles(m, SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
        })).al(2, m -> cosa[1].setPos(s.p(1.9, ALTO + 1.6, 1.2))), 16));
        l.add(v.en(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(der).alEmpezar(arriba), 60));
        l.add(Paso.toma(26).con(der).alEmpezar(m -> m.representar(CAMPANERO, Movimiento.BADAJO3)).al(10, m -> {
            // y se para el viento, lo que dura un tañido
            Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, s.p(1.9, ALTO + 2, 1.2), 1);
            sonarles(m, SoundEvents.BELL_BLOCK, 3, 0.5F);
            sonarles(m, SoundEvents.BELL_RESONATE, 3, 0.5F);
            r.posar(Accion.TAMBALEO);
        }).al(20, m -> { if (cosa[1] != null) cosa[1].setPos(s.p(1.9, -9, 1.2)); }));
        // 4. El mayor se va detrás de la campana, y lo coge su hermano
        l.add(v.en(Paso.toma(14).con(izq).alEmpezar(m -> {
            enElAire(c, s, posa, m, CAMPANERO, -0.7, -1.2);
            m.representar(CAMPANERO, Movimiento.CAER);
            sonarles(m, SoundEvents.ELYTRA_FLYING, 0.6F, 1.3F);
        }), 14));
        l.add(v.en(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GUARDIA)).con(izq).alEmpezar(arriba.andThen(m -> {
            enElAire(c, s, posa, m, CAMPANERO, -0.7, -1.2);
            m.representar(CAMPANERO, Movimiento.CAER);
        })), 60));
        l.add(v.en(Paso.toma(20).con(izq).alEmpezar(m -> {
            m.representar(SEPULTURERO, Movimiento.ATRAPAR);
            m.representar(CAMPANERO, Movimiento.NINGUNO);
            sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2, 0.7F);
        }), 20));
        // 5. Con el impulso, el mayor lo lanza hacia ella
        l.add(v.en(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(der).alEmpezar(m -> {
            poner(r, alta, s.p(0, 0, -4));
            enElAire(c, s, posa, m, CAMPANERO, 1.4, -1);
            enElAire(c, s, posa, m, SEPULTURERO, 0.2, -1.4);
        }), 60));
        l.add(v.en(Paso.toma(20).con(der).alEmpezar(m -> {
            m.representar(CAMPANERO, Movimiento.LANZAR);
            m.representar(SEPULTURERO, Movimiento.BALANCEO);
            sonarles(m, SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.7F);
        }).al(8, m -> enElAire(c, s, posa, m, SEPULTURERO, -0.9, 1)), 20));
        // 6. Se lo arrancan
        l.add(v.en(Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.machacar(Boton.ACCION, 14)).con(cara).alEmpezar(m -> {
            poner(r, alta, s.p(0, 0, -4));
            enElAire(c, s, posa, m, SEPULTURERO, -0.9, 1);
            enElAire(c, s, posa, m, CAMPANERO, 1, 1);
        }), 60));
        l.add(llevar(Paso.toma(44).con(cara).alEmpezar(m -> {
            m.representar(SEPULTURERO, Movimiento.PESADO);
            m.representar(CAMPANERO, Movimiento.DAR);
        }).al(12, m -> {
            r.vestir(false);
            r.posar(Accion.TAMBALEO);
            el[0] = c.utileria(Registros.CONSORTE.get().create(m.mundo));
            el[0].figurar();
            poner(el[0], alta.add(1, 0, 0.6), s.p(9, 0, 3));
            m.mundo.addFreshEntity(el[0]);
            Efecto.sobre(r, Efecto.Clase.NOMBRE_ROTO, 2);
            sonarles(m, SoundEvents.GLASS_BREAK, 2, 0.5F);
            sonarles(m, SoundEvents.GHAST_SCREAM, 1.6F, 0.7F);
        }).negro(0, 10), 14, 42, () -> el[0], alta.add(1, 0, 0.6), lejos));
        // En el suelo otra vez, cada uno en su lado
        l.add(Paso.toma(40).negro(12, 0).con(abajo).alEmpezar(m -> {
            v.caer();
            s.colocar(m, SEPULTURERO, -1, -3.2, 0, 3);
            s.colocar(m, CAMPANERO, 1, -3.2, 0, 3);
            los(m, Movimiento.NINGUNO);
            poner(r, suelo, lejos);
            r.posar(Accion.RENDIDO);
            poner(el[0], lejos, suelo);
            el[0].posar(Accion.AGARRAR);
        }));
        l.add(toma(aElla, 12, "huracan.9.reina"));
        l.add(toma(aDaniel, 8, "huracan.10.urraca"));
        l.add(toma(aElla, 14, "huracan.11.reina"));
        l.add(Paso.acuerdo(ID, texto("segundo.reina"), new Opcion(UNIDA, texto("segundo.reina.dejar")), new Opcion(REMATADA, texto("segundo.reina.rematar"))).con(abajo));

        // Dejarla
        Vec3 aqui = s.p(-0.42, 0, 3), alla = s.p(0.5, 0, 3);
        l.add(llevar(llevar(Paso.toma(78).con(abajo).cuando(unida).alEmpezar(m -> r.posar(Accion.NINGUNA)), 6, 74, () -> r, suelo, aqui), 10, 74, () -> el[0], lejos, alla)
                .al(4, m -> encarar(r, lejos)).al(66, m -> r.posar(Accion.AGARRAR)));
        l.add(toma(medio, 20, "huracan.12.reina").cuando(unida));
        Paso seVan = Paso.toma(90).con(Vista.de(medio)).cuando(unida);
        for (int t = 2; t < 50; t += 4) {
            double h = t / 16D;
            seVan.al(t, m -> Efecto.en(m.mundo, Efecto.Clase.ANIMAS, s.p(0, h, 3), 1));
        }
        l.add(seVan.al(50, m -> {
            irse(r, s);
            el[0].discard();
            Efecto.en(m.mundo, Efecto.Clase.LUZ, s.p(0, 1.6, 3), 30);
            sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 2, 0.5F);
            // por primera vez, ni un soplo
            c.luz(Ambiente.LIMBO);
        }));
        l.add(toma(dos, 30, "huracan.13.daniel", "huracan.14.david", "huracan.15.daniel").cuando(unida).negro(0, 14));

        // Rematarla
        l.add(toma(aElla, 6, "huracan.16.reina").cuando(rematada));
        l.add(Paso.toma(34).con(Vista.de(s.fijo(-6.2, 1.8, -0.6, -2.6, 1.3, 2.4))).cuando(rematada).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -3.4, 0.8, -2.8, 3);
            s.colocar(m, CAMPANERO, -1.6, 0.9, -2.8, 3);
        }).al(8, m -> {
            m.representar(SEPULTURERO, Movimiento.PESADO);
            m.representar(CAMPANERO, Movimiento.BADAJO3);
        }).al(20, m -> {
            Efecto.en(m.mundo, Efecto.Clase.PIEDRA_ROTA, suelo.add(0, 1.5, 0), 1);
            sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.5F);
            r.posar(Accion.REMATADO);
        }));
        // él sigue andando hacia ella, y llega tarde
        l.add(llevar(Paso.toma(96).con(abajo).cuando(rematada).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1, -3.2, -2.8, 3);
            s.colocar(m, CAMPANERO, 1, -3.2, -2.8, 3);
        }), 6, 70, () -> el[0], lejos, suelo.add(1.4, 0, 0)).al(74, m -> {
            deshacerse(m, el[0]);
            sonarles(m, SoundEvents.SKELETON_DEATH, 1.2F, 0.5F);
        }));
        l.add(toma(aDavid, 10, "huracan.17.david").cuando(rematada));
        l.add(toma(aDaniel, 24, "huracan.18.daniel").cuando(rematada).negro(0, 14));

        // Ni una cosa ni la otra
        l.add(toma(dos, 0, "huracan.19.daniel", "huracan.20.david").cuando(rota).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1, -3.2, 1, -3.4);
            s.colocar(m, CAMPANERO, 1, -3.2, -1, -3.4);
        }));
        l.add(llevar(llevar(Paso.toma(70).con(Vista.de(medio)).cuando(rota).alEmpezar(m -> r.posar(Accion.NINGUNA)), 2, 44, () -> r, suelo, s.p(-0.9, 0, 3)), 2, 44, () -> el[0], lejos, s.p(0.8, 0, 3))
                .al(1, m -> encarar(r, lejos)).al(38, m -> r.posar(Accion.AGARRAR)).al(44, m -> {
                    deshacerse(m, el[0]);
                    sonarles(m, SoundEvents.SKELETON_DEATH, 1.4F, 0.4F);
                }));
        l.add(toma(s.entre(0.4, 1.7, -0.6, -0.9, 2.3, 3, 0.2, 2, 0.4, -0.9, 2.6, 3), 30, "huracan.21.reina").cuando(rota).alEmpezar(m -> {
            r.posar(Accion.CONJURAR);
            sonarles(m, SoundEvents.GHAST_SCREAM, 2, 0.5F);
        }).al(24, m -> sonarles(m, SoundEvents.GHAST_SCREAM, 2, 0.4F)).al(50, m -> {
            irse(r, s);
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, s.p(-0.9, 1.4, 3), 2);
            sonarles(m, SoundEvents.ELYTRA_FLYING, 0.8F, 1.6F);
        }));
        l.add(toma(dos, 24, "huracan.22.daniel", "huracan.23.urraca").cuando(rota).negro(0, 14));
        return new Escena("segundo.reina.fin", l);
    }

    private static void enElAire(Circulo c, Plato s, Posadero posa, Marcha m, Hermano h, double x, double z) {
        Vec3 p = s.p(x, ALTO, z);
        posa.poner(p);
        m.colocar(h, p, s.p(0, 0, 3));
    }

    private static Display columna(Circulo c, Marcha m, Vec3 p) {
        Display d = c.utileria(Atrezo.deslizar(Atrezo.bloque(m.mundo, p, Blocks.QUARTZ_PILLAR.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)), 9));
        Quaternionf q = new Quaternionf().rotateXYZ(0.5F, 0.4F, 0.9F);
        Atrezo.mover(d, q.transform(new Vector3f(-1, -4, -1)), q, new Vector3f(2, 8, 2), 1);
        return d;
    }

    private static void deshacerse(Marcha m, Consorte k) {
        for (double h = 0.3; h < 2.8; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMA_ROTA, k.position().add(0, h, 0), 1);
        k.discard();
    }

    /** Fuera de la vista hasta que acabe la escena, y sin caída que ver después. */
    private static void irse(Reina r, Plato s) {
        r.deshacer();
        Vec3 p = s.p(0, 40, 3);
        r.teleportTo(p.x, p.y, p.z);
    }
}
