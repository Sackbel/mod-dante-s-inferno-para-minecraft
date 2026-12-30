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
import com.nueveabismos.entidad.Sierpe;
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
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La entrada y el final del jefe del octavo círculo. */
final class EscenasSierpe {
    static final String FIN = "octavo.sierpe.fin";
    /** Cómo se ha enterado Daniel de lo de enero. Después de esto lo sabe siempre. */
    static final String ENERO = "octavo.enero", SABIDA = "sabida", DESCUBIERTA = "descubierta";
    private static final Predicate<Memoria> SABE = EscenasOctavo::sabeQueMurio;

    private EscenasSierpe() {}

    static void seSabe(Circulo c) {
        var p = c.progreso();
        if (p.decision(ENERO) != null) return;
        boolean sabe = SABE.test(p);
        p.anotar(Map.of(ENERO, sabe ? SABIDA : DESCUBIERTA), sabe ? 0 : EscenasTome.SEPARA, null);
    }

    /** Mirando a los hermanos, que están hacia -Z. */
    private static void poner(Sierpe g, Vec3 p) {
        g.setNoAi(true);
        g.setDeltaMovement(Vec3.ZERO);
        g.setPos(p);
        g.setYRot(180);
        g.setYBodyRot(180);
        g.setYHeadRot(180);
    }

    /** Otra vez en su sitio, y a pelear. */
    static void soltar(Circulo c, Sierpe g) {
        poner(g, SierpeOctavo.en(c, 0, 0, 5));
        if (g.fase() > 2) g.cara(Sierpe.DOBLE);
        g.setNoAi(false);
    }

    private static Display careta(Circulo c, Vec3 p, float k) { return c.utileria(Atrezo.alumbrar(Gentio.figura(c, Registros.CARETA.get().de(Direction.NORTH, 0), p, k, 2), 12)); }

    /** Cambia de cara a la vista: se tapa y enseña otra. */
    private static Paso cambia(Paso p, Sierpe g, int cual) {
        return p.alEmpezar(m -> {
            g.posar(Accion.CONJURAR);
            sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F);
        }).al(13, m -> {
            g.cara(cual);
            sonarles(m, SoundEvents.SHIELD_BREAK, 0.9F, 1.5F);
        });
    }

    // --- La entrada ----------------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Sierpe g) {
        Plato s = new Plato(c, SierpeOctavo.SALA, 0, -10);
        Vec3 suyo = s.p(0, 0, 8);
        Plano solos = s.entre(0.4, 3.4, -9, 0, 1, 3, 0.2, 2.4, -5, 0, 0.9, 3), aLaCareta = s.entre(1.2, 1.4, 1, 0, 0.6, 3, 0.8, 1.2, 1.4, 0, 0.6, 3), aDaniel = s.fijo(0.4, 1.6, 2, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2, 1.2, 1.6, 0),
                sale = s.entre(0.8, 1.6, -5.4, 0, 1.4, 6, 0.5, 1.2, -6, 0, 5.4, 9), cara = s.entre(1.6, 5.9, 3, 0, 6.9, 10.6, 1.1, 6.1, 4, 0, 7, 10.6), deLado = s.entre(-5, 2.6, -2, 0, 3.6, 7, -4.2, 2.2, -2.6, 0, 4.2, 7), dos = s.entre(0.4, 2, 4, 0, 1.4, 0, 0.1, 1.9, 3.4, 0, 1.4, 0), cola = s.entre(6, 3, 0, 0, 0.8, 11, 7, 2.4, 2, 0, 0.8, 12);
        Predicate<Memoria> noSabe = SABE.negate();
        Display[] suelta = new Display[1];
        return Escena.de(SierpeOctavo.PRESENTACION,
                toma(solos, 20, "piel.1.nadie").negro(16, 0).alEmpezar(m -> {
                    poner(g, suyo.add(0, -16, 0));
                    g.cara(Sierpe.NINGUNA);
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, 8);
                    suelta[0] = careta(c, s.p(0, 0, 3), 1);
                    Efecto.en(m.mundo, Efecto.Clase.FOCO, s.p(0, 0.1, 3), 0, 1.6F, 200);
                    sonarles(m, SoundEvents.WOODEN_TRAPDOOR_OPEN, 1.4F, 0.4F);
                }),
                toma(aDaniel, 10, "piel.2.daniel"),
                toma(aDavid, 12, "piel.3.david"),
                Paso.toma(76).con(Vista.de(sale)).al(6, m -> {
                    sonarles(m, SoundEvents.WARDEN_DIG, 1.6F, 0.7F);
                    Efecto.en(m.mundo, Efecto.Clase.LADEO, suyo, 0, 1, 40);
                }).al(22, m -> {
                    if (suelta[0] != null) suelta[0].discard();
                    poner(g, suyo);
                    g.surgir();
                    Efecto.en(m.mundo, Efecto.Clase.TIERRA, suyo, 3);
                    Efecto.en(m.mundo, Efecto.Clase.PISOTON, suyo, 2);
                    sonarles(m, SoundEvents.WARDEN_ROAR, 1.6F, 0.8F);
                }),
                toma(cola, 14, "piel.4.nadie").alEmpezar(m -> poner(g, suyo)),
                cambia(toma(cara, 26, "piel.5.eco_urraca"), g, 1),
                cambia(toma(cara, 26, "piel.6.eco_ines"), g, 2),
                cambia(toma(cara, 26, "piel.7.eco_daniel"), g, Sierpe.DOBLE),
                // en guardia, las armas les taparían la cara
                toma(aDaniel, 8, "piel.8.daniel").alEmpezar(m -> los(m, Movimiento.MANOS_VACIAS)),
                toma(aDavid, 14, "piel.9.david"),
                // lo de enero: lo dice ella, con la voz de David
                toma(cara, 26, "piel.10.eco_david").alEmpezar(m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6F)),

                toma(aDaniel, 18, "piel.11.daniel").cuando(noSabe),
                toma(aDavid, 16, "piel.12.nadie").cuando(noSabe),
                toma(dos, 14, "piel.13.nadie").cuando(noSabe).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0);
                    m.representar(SEPULTURERO, Movimiento.INCLINARSE);
                }),
                toma(aDaniel, 22, "piel.14.daniel").cuando(noSabe).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.MANOS_VACIAS)),
                toma(aDavid, 14, "piel.15.david").cuando(noSabe),
                toma(aDaniel, 10, "piel.16.daniel").cuando(noSabe),
                toma(aDavid, 26, "piel.17.david").cuando(noSabe),
                toma(cara, 16, "piel.18.sierpe").cuando(noSabe),
                toma(aDaniel, 20, "piel.19.daniel").cuando(noSabe).alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, 0.6, 0, 8)),

                toma(aDaniel, 14, "piel.20.daniel").cuando(SABE),
                toma(cara, 18, "piel.21.nadie").cuando(SABE),
                toma(aDavid, 14, "piel.22.david").cuando(SABE),

                toma(cara, 14, "piel.23.sierpe").alEmpezar(m -> los(m, Movimiento.NINGUNO)),
                toma(deLado, 22, "piel.24.sierpe").negro(0, 8).alEmpezar(m -> {
                    g.posar(Accion.CAMBIAR);
                    sonarles(m, SoundEvents.WARDEN_ROAR, 1.6F, 0.6F);
                }).al(27, m -> Efecto.en(m.mundo, Efecto.Clase.PISOTON, suyo, 2.4F)),
                Paso.toma(10).negro(8, 0).con(Vista.de(s.fijo(0.4, 2.4, -8, 0, 3, 8))).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -2, -4, 0, 8);
                    s.colocar(m, CAMPANERO, 2, -4, 0, 8);
                    g.cara(Sierpe.NINGUNA);
                    g.posar(Accion.NINGUNA);
                    soltar(c, g);
                }));
    }

    // --- El final ----------------------------------------------------------------------------------------------------------

    /** Las que se le caen: sitio y vuelta. */
    private static final double[][] CAEN = {{-2.6, 1.4}, {2.4, 1.8}, {-1.4, 3}, {1.6, 3.6}, {-3.4, 3.8}, {3.6, 4.2}, {-0.6, 4.8}, {-2.2, 5.6}, {2.6, 5.8}, {0.8, 2.2}, {-4.4, 5.4}, {4.4, 2.6}};

    static Escena fin(Circulo c, Sierpe g) {
        // con la cabeza vencida: la careta le queda a la altura de las manos, sobre (0, 3.2, 2.4)
        Plato t = new Plato(c, SierpeOctavo.SALA, 0, -3);
        Vec3 suyo = t.p(0, 0, 8.4), frente = t.p(0, 3.1, 1.9), lleva = t.p(0, 0, 4.6);
        Vista lejos = Vista.de(t.entre(-6.4, 3.4, -3.4, 0, 2.6, 3.6, -5.6, 3.2, -3, 0, 2.7, 3.6)), manos = Vista.de(t.fijo(0.4, 2.7, -3.4, 0, 2.7, 2.4)), izquierda = Vista.de(t.fijo(-5, 2.4, -0.6, 0, 2.6, 2.8)), derecha = Vista.de(t.fijo(5, 2.4, -0.6, 0, 2.6, 2.8)),
                arranca = Vista.de(t.entre(1.2, 2.2, -4.4, 0, 2.7, 2.4, 0.6, 2.2, -4, 0, 2.8, 2.4));
        Plano aDaniel = t.fijo(1.1, 1.6, 2, -1.2, 1.5, 0), aDavid = t.fijo(-0.6, 1.7, 2.2, 1.2, 1.6, 0), dos = t.entre(0.4, 2, 3.9, 0, 1.4, 0, 0.1, 1.9, 3.3, 0, 1.4, 0), silla = t.entre(1.6, 2.4, 0.8, 0, 0.6, 4.6, 1, 1.6, 2, 0, 0.6, 4.6), entero = t.entre(-6, 4, -4, 0, 1, 5, -4.6, 3, -3, 0, 0.8, 5);
        // tras un fallo se vuelve a cualquiera de estos: cada uno pone todo lo que necesita
        Consumer<Marcha> base = m -> {
            poner(g, suyo);
            g.cara(Sierpe.DOBLE);
            if (g.accion() != Accion.RENDIDO) g.posar(Accion.RENDIDO);
            t.colocar(m, SEPULTURERO, -1.35, 0.5, 0, 3);
            t.colocar(m, CAMPANERO, 1.35, 0.5, 0, 3);
        }, cogida = base.andThen(m -> los(m, Movimiento.SUJETAR));
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(30).negro(8, 0).con(lejos).alEmpezar(base.andThen(m -> sonarles(m, SoundEvents.WARDEN_HURT, 1.6F, 0.7F))));
        // 1. Una careta cada uno
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(manos).alEmpezar(base));
        l.add(toma(t.fijo(0.4, 2.7, -3.4, 0, 2.7, 2.4), 8, "ruego.1.eco_david").alEmpezar(cogida.andThen(m -> sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.6F))));
        l.add(toma(t.fijo(0.4, 2.7, -3.4, 0, 2.7, 2.4), 8, "ruego.2.eco_daniel").alEmpezar(cogida));
        l.add(toma(aDaniel, 8, "ruego.3.daniel").alEmpezar(cogida));
        // 2 y 3. Cada pantalla enseña lo del otro: hay que decírselo
        l.add(cruce(80, Boton.GUARDIA, Boton.SALTO, manos, cogida));
        l.add(cede(c, g, t, izquierda, cogida, 0));
        l.add(cruce(100, Boton.SALTO, Boton.ACCION, izquierda, cogida));
        l.add(cede(c, g, t, derecha, cogida, 1));
        l.add(cruce(100, Boton.GOLPE, Boton.GUARDIA, derecha, cogida));
        l.add(cede(c, g, t, manos, cogida, 2));
        // 4. Daniel le abre la piel
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda).alEmpezar(base));
        l.add(Paso.toma(28).con(izquierda).alEmpezar(base.andThen(m -> m.representar(SEPULTURERO, Movimiento.LIGERO4))).al(7, m -> {
            Efecto.en(m.mundo, Efecto.Clase.CHOQUE, t.p(-0.4, 1.6, 2.6), 1.6F);
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, t.p(0, 1.6, 3), 1.8F);
            sonarles(m, SoundEvents.SHEEP_SHEAR, 2, 0.4F);
            sonarles(m, SoundEvents.WOOL_BREAK, 2, 0.4F);
        }));
        // 5. Y David hunde el Badajo
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(derecha).alEmpezar(base));
        l.add(Paso.toma(34).con(derecha).alEmpezar(base.andThen(m -> m.representar(CAMPANERO, Movimiento.BADAJO3))).al(12, m -> {
            Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, t.p(0, 0.2, 3), 1.4F);
            Efecto.en(m.mundo, Efecto.Clase.EXPLOSION, t.p(0, 1.8, 3.2), 1.6F);
            sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.4F);
            sonarles(m, SoundEvents.WARDEN_HURT, 2, 0.5F);
        }));
        // 6. La última
        l.add(Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(arranca).alEmpezar(cogida));
        Display[] ultima = new Display[1];
        l.add(Paso.toma(62).con(arranca).negro(0, 10).alEmpezar(cogida.andThen(m -> {
            g.cara(Sierpe.NINGUNA);
            ultima[0] = careta(c, frente, 1.6F);
            Atrezo.mover(ultima[0], new Vector3f(-0.8F, 4, -3), new Quaternionf().rotateX(1.4F), new Vector3f(1.6F), 14);
            sonarles(m, SoundEvents.SHIELD_BREAK, 2, 0.4F);
            sonarles(m, SoundEvents.LEASH_KNOT_BREAK, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, frente, 3);
        })).al(20, m -> {
            g.posar(Accion.TAMBALEO);
            sonarles(m, SoundEvents.WARDEN_DEATH, 2, 0.7F);
        }).al(34, m -> {
            for (int i = 0; i < 7; i++) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, suyo.add(m.mundo.random.nextInt(5) - 2, 1 + i * 0.8, -m.mundo.random.nextInt(5)), 1.2F);
            for (int i = 0; i < 5; i++) Efecto.en(m.mundo, Efecto.Clase.PIEDRA_ROTA, suyo.add(0, 0.6 + i, -i), 1.6F);
            sonarles(m, SoundEvents.WOOL_FALL, 2, 0.4F);
            esconder(g);
        }));
        // y dentro no había más que eso
        Consumer<Marcha> despues = m -> {
            esconder(g);
            if (ultima[0] != null) ultima[0].discard();
            los(m, Movimiento.NINGUNO);
            t.colocar(m, SEPULTURERO, -1.2, 0, 0, 5);
            t.colocar(m, CAMPANERO, 1.2, 0, 0, 5);
        };
        Paso llueven = Paso.toma(96).con(Vista.de(entero)).negro(14, 0).alEmpezar(despues.andThen(m -> plegable(c, m, lleva)));
        for (int i = 0; i < CAEN.length; i++) {
            int cual = i;
            Display[] d = new Display[1];
            llueven.al(4 + i * 5, m -> {
                d[0] = careta(c, t.p(CAEN[cual][0], 0, CAEN[cual][1]), 0.8F);
                Atrezo.mover(d[0], new Vector3f(-0.4F, 9, -0.4F), new Quaternionf(), new Vector3f(0.8F), 0);
            });
            llueven.al(7 + i * 5, m -> {
                Quaternionf r = new Quaternionf().rotateY(cual * 1.7F).rotateX((float) (cual % 3 == 0 ? Math.PI / 2 : -Math.PI / 2));
                Atrezo.mover(d[0], r.transform(new Vector3f(-0.4F, -0.4F, -0.4F)).add(0, 0.16F, 0), r, new Vector3f(0.8F), 12);
            });
            llueven.al(19 + i * 5, m -> sonarles(m, SoundEvents.BAMBOO_WOOD_HIT, 1, 0.6F + cual % 4 * 0.15F));
        }
        l.add(llueven);
        l.add(toma(silla, 24, "ruego.4.nadie"));
        l.add(toma(aDaniel, 14, "ruego.5.daniel").alEmpezar(m -> {
            t.colocar(m, SEPULTURERO, -0.9, 2.9, 0, 4.6);
            m.representar(SEPULTURERO, Movimiento.INCLINARSE);
        }).con(com.nueveabismos.escena.Lectura.en(Vista.de(t.fijo(1.9, 1.5, 3.2, -0.6, 1.1, 3.6)), 6, "ruego.5.daniel")));
        l.add(toma(aDavid, 12, "ruego.6.david").alEmpezar(m -> {
            t.colocar(m, SEPULTURERO, -1.2, 0, 0, 5);
            los(m, Movimiento.NINGUNO);
        }));
        l.add(toma(aDaniel, 16, "ruego.7.daniel"));
        l.add(toma(dos, 34, "ruego.8.nadie").negro(0, 16));
        return new Escena(FIN, l);
    }

    private static Paso cruce(int ticks, Boton daniel, Boton david, Vista v, Consumer<Marcha> antes) { return Paso.cadaUno(ticks, Mando.pulsar(daniel), Mando.pulsar(david)).cruzado().con(v).alEmpezar(antes); }

    /** Con cada acierto se le sueltan unas cuantas. */
    private static Paso cede(Circulo c, Sierpe g, Plato t, Vista v, Consumer<Marcha> antes, int cual) {
        return Paso.toma(22).con(v).alEmpezar(antes.andThen(m -> {
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, t.p(cual - 1, 2.8, 2.8), 1.6F);
            Efecto.en(m.mundo, Efecto.Clase.PIEDRA_ROTA, t.p(1 - cual, 2, 3.4), 1.2F);
            m.mundo.sendParticles(ParticleTypes.CLOUD, t.p(0, 2.4, 3).x, t.p(0, 2.4, 3).y, t.p(0, 2.4, 3).z, 10, 0.8, 0.6, 0.6, 0.05);
            sonarles(m, SoundEvents.LEASH_KNOT_BREAK, 2, 0.6F + cual * 0.15F);
            sonarles(m, SoundEvents.WARDEN_HURT, 1.4F, 0.8F + cual * 0.15F);
        }));
    }

    /** La de siempre: dos aspas, un asiento y un respaldo. */
    private static void plegable(Circulo c, Marcha m, Vec3 p) {
        for (int l = -1; l <= 1; l += 2) for (int k = -1; k <= 1; k += 2) tabla(c, m, p.add(l * 0.34, 0.36, 0), 0.08F, 0.96F, 0.08F, k * 0.72F);
        tabla(c, m, p.add(0, 0.72, 0), 0.8F, 0.08F, 0.7F, 0);
        for (int l = -1; l <= 1; l += 2) tabla(c, m, p.add(l * 0.34, 1.1, 0.35), 0.08F, 0.8F, 0.08F, 0.12F);
        tabla(c, m, p.add(0, 1.34, 0.39), 0.76F, 0.28F, 0.07F, 0.12F);
        Efecto.en(m.mundo, Efecto.Clase.FOCO, p.add(0, 0.1, 0), 0, 1.4F, 420);
    }

    private static void tabla(Circulo c, Marcha m, Vec3 p, float ancho, float alto, float hondo, float giro) {
        Vector3f talla = new Vector3f(ancho, alto, hondo);
        Display d = c.utileria(Atrezo.alumbrar(Atrezo.bloque(m.mundo, p, Blocks.DARK_OAK_PLANKS.defaultBlockState(), new Vector3f(-ancho / 2, -alto / 2, -hondo / 2), talla), 13));
        if (giro == 0) return;
        Quaternionf r = new Quaternionf().rotateX(giro);
        Atrezo.mover(d, r.transform(new Vector3f(-ancho / 2, -alto / 2, -hondo / 2)), r, talla, 0);
    }

    /** Ya no está; al acabar la escena se la quita de verdad. */
    private static void esconder(Sierpe g) { g.setPos(g.getX(), g.level().getMinBuildHeight() + 1, g.getZ()); }
}
