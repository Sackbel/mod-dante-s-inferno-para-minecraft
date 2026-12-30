package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasCuarto.ines;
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
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tome;
import com.nueveabismos.entidad.Tome.Papel;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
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

/** ALTO: destripa la historia. La entrada y el final del jefe del séptimo círculo, y lo que se decide de él. */
final class EscenasTome {
    static final String FIN = "septimo.tome.fin", ID = "septimo.tome", LLEVAR = "llevar", REMATAR = "rematar", HABA = "septimo.haba", CONFESADA = "confesada", DESCUBIERTA = "descubierta";
    /** Lo que separa que se entere por otro. */
    static final int SEPARA = -12;

    private EscenasTome() {}

    // --- Lo que ha sido de él: para los círculos que vienen después ---------------------------------------------------

    private static final Predicate<Memoria> CON_ELLA = ines(EscenasTercero.NINA).or(ines(Paso.DESACUERDO));
    static final Predicate<Memoria> PERDONADO = CON_ELLA.and(d -> d.es(ID, LLEVAR)), ERRANTE = CON_ELLA.and(d -> d.es(ID, Paso.DESACUERDO)), PERDIDO = PERDONADO.or(ERRANTE).negate();
    private static final Predicate<Memoria> SABE = d -> Confesionario.dijo(d, SEPULTURERO);

    /** Al acabar la entrada ya no hay nada que esconder: queda apuntado cómo se supo. */
    static void seSabe(Circulo c) {
        var p = c.progreso();
        if (p.decision(HABA) != null) return;
        boolean dicho = SABE.test(p);
        p.anotar(Map.of(HABA, dicho ? CONFESADA : DESCUBIERTA), dicho ? 0 : SEPARA, null);
    }

    private static void poner(Tome g, Vec3 p, Vec3 mira) {
        g.setNoAi(true);
        g.setDeltaMovement(Vec3.ZERO);
        g.setPos(p);
        encarar(g, mira);
    }

    private static void encarar(Tome g, Vec3 mira) {
        float giro = Efecto.hacia(g.position(), mira);
        g.setYRot(giro);
        g.setYBodyRot(giro);
        g.setYHeadRot(giro);
    }

    /** Lo que pone en la tabla del fondo. */
    static void tabla(Circulo c) { c.utileria(Atrezo.letrero(c.mundo(), c.en(TomeSeptimo.SALA, 0, 4.9, 22.4), texto("septimo.tabla"), 180, 6, 0x1A100A)); }

    /** Otra vez a pelear. */
    static void soltar(Tome g) {
        g.sinEspada(false);
        g.setInvisible(false);
        g.setNoAi(false);
    }

    /** De un sitio a otro, andando. */
    private static Paso andar(Paso p, int desde, int dura, Tome g, Vec3 a, Vec3 b) {
        for (int i = 0; i <= dura; i++) {
            Vec3 q = a.lerp(b, i / (double) dura);
            boolean echa = i == 0;
            p.al(desde + i, m -> {
                if (echa) g.posar(Accion.NINGUNA);
                encarar(g, b.add(b.subtract(a)));
                g.setPos(q);
            });
        }
        return p;
    }

    // --- La entrada ----------------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Tome g) {
        Plato s = new Plato(c, TomeSeptimo.SALA, 0, -1);
        Vec3 borde = s.p(0, 0, 8.2), agua = s.p(0, 0, 20), dePie = s.p(0, 0, 4.6), aqui = s.p(0, 0, 0);
        Plano espaldas = s.entre(0.6, 2.4, -5, 0, 1.4, 8, 0.3, 2.1, -3, 0, 1.4, 8), deLado = s.entre(-4.2, 1.6, 7.4, 0, 1.3, 8.2, -3.2, 1.6, 7.6, 0, 1.4, 8.2), aEl = s.entre(0.9, 2.3, 1.6, 0, 2.35, 4.6, 0.7, 2.35, 2.1, 0, 2.4, 4.6), cerca = s.entre(0.3, 2.5, 2.5, 0, 2.5, 4.6, 0.2, 2.5, 2.9, 0, 2.5, 4.6),
                aDaniel = s.fijo(0.4, 1.6, 2, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2, 1.2, 1.6, 0), dos = s.entre(0.4, 2, 3.6, 0, 1.4, 0, 0.1, 1.9, 3, 0, 1.4, 0), todos = s.entre(-5, 2.6, -1.6, 0, 1.6, 2.4, -4.2, 2.4, -1, 0, 1.6, 2.4), tabla = s.entre(0, 3, 9, 0, 6.5, 24, 0, 3.4, 11, 0, 6.6, 24);
        Predicate<Memoria> noSabe = SABE.negate();
        Display[] monton = new Display[1];
        Paso silba = Paso.toma(80).negro(16, 0).con(Vista.de(espaldas)).alEmpezar(m -> {
            g.sinYelmo(false);
            poner(g, borde, agua);
            g.papel(Papel.SENTADO);
            monton[0] = cosa(c, m, borde.add(0, 0, -0.35), Blocks.PACKED_MUD, 1.5F, 0.56F, 0.9F);
            s.colocar(m, SEPULTURERO, -1.2, 0, 0, 8);
            s.colocar(m, CAMPANERO, 1.2, 0, 0, 8);
        });
        EscenasCuarto.silba(silba, 18, EscenasCuarto.BAJA);
        return Escena.de(TomeSeptimo.PRESENTACION,
                silba,
                toma(deLado, 14, "negra.1.tome"),
                toma(aDavid, 10, "negra.2.david"),
                // se levanta, y se lo quita
                Paso.toma(70).con(Vista.de(aEl)).alEmpezar(m -> {
                    poner(g, dePie, aqui);
                    g.posar(Accion.ESCRIBIR);
                    sonarles(m, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.6F);
                }).al(12, m -> sonarles(m, SoundEvents.CHAIN_STEP, 1.6F, 0.5F)).al(Tome.DESCUBRE, m -> {
                    g.sinYelmo(true);
                    sonarles(m, SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.5F);
                    m.mundo.sendParticles(ParticleTypes.WHITE_ASH, g.getX(), g.getY() + 2.7, g.getZ(), 40, 0.3, 0.3, 0.3, 0);
                }).al(40, m -> sonarles(m, SoundEvents.ANVIL_LAND, 0.7F, 1.4F)),
                toma(cerca, 16, "negra.3.tome").alEmpezar(m -> {
                    g.sinYelmo(true);
                    poner(g, dePie, aqui);
                    g.papel(Papel.HABLA);
                }),
                toma(aDaniel, 12, "negra.4.nadie").cuando(CON_ELLA).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.SUJETAR)),
                toma(tabla, 14, "negra.5.tome").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.NINGUNO)),
                toma(cerca, 10, "negra.6.tome"),
                toma(cerca, 24, "negra.7.tome"),

                toma(aDaniel, 8, "negra.8.daniel").cuando(SABE).alEmpezar(m -> s.colocar(m, SEPULTURERO, -0.9, 1.1, 0, 4.6)),
                toma(todos, 12, "negra.9.daniel").cuando(SABE),
                toma(cerca, 14, "negra.10.tome").cuando(SABE),
                toma(aDavid, 14, "negra.11.david").cuando(SABE),

                toma(aDavid, 14, "negra.12.david").cuando(noSabe),
                toma(dos, 14, "negra.13.nadie").cuando(noSabe).alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, 0, -1.2, 0)),
                toma(aDavid, 16, "negra.14.david").cuando(noSabe),
                toma(aDaniel, 22, "negra.15.daniel").cuando(noSabe),
                toma(aEl, 14, "negra.16.nadie").cuando(noSabe).alEmpezar(m -> s.colocar(m, CAMPANERO, 1.2, 0, 0, 5)).al(8, m -> sonarles(m, SoundEvents.ARMOR_EQUIP_IRON.value(), 1.6F, 0.9F)).al(20, m -> sonarles(m, SoundEvents.ARMOR_EQUIP_IRON.value(), 1.6F, 0.9F))
                        .al(32, m -> sonarles(m, SoundEvents.ARMOR_EQUIP_IRON.value(), 1.6F, 0.8F)),

                toma(cerca, 24, "negra.17.tome"),
                toma(aEl, 12, "negra.18.tome"),
                toma(aDavid, 6, "negra.19.david"),
                toma(cerca, 16, "negra.20.tome"),
                toma(todos, 20, "negra.21.tome").negro(0, 8).alEmpezar(m -> {
                    g.posar(Accion.CAMBIAR);
                    sonarles(m, SoundEvents.TRIDENT_RETURN, 1.6F, 0.6F);
                }),
                Paso.toma(10).negro(8, 0).con(Vista.de(s.fijo(0.4, 2.2, -7, 0, 1.8, 6))).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -2, -4, 0, 4);
                    s.colocar(m, CAMPANERO, 2, -4, 0, 4);
                    if (monton[0] != null) monton[0].discard();
                    g.posar(Accion.NINGUNA);
                    g.setNoAi(false);
                }));
    }

    // --- El final --------------------------------------------------------------------------------------------------------

    static Escena fin(Circulo c, Tome g, Runnable destapar) {
        Plato t = new Plato(c, TomeSeptimo.SALA, 0, -2);
        Vec3 suyo = t.p(0, 0, 3), hacia = t.p(0, 0, 0);
        Vista lejos = Vista.de(t.entre(-4.6, 2.6, -1.6, 0, 1.6, 2.4, -3.8, 2.4, -1, 0, 1.7, 2.4)), derecha = Vista.de(t.fijo(3.6, 2.1, 0.2, 0, 1.8, 2.6)), izquierda = Vista.de(t.fijo(-3.6, 2.2, 0.4, 0.2, 1.9, 2.8)), suelta = Vista.de(t.fijo(0.2, 0.9, -2.6, 0, 1.5, 2)),
                abrazo = Vista.de(t.entre(-3.4, 2.4, 0.6, 0, 1.9, 2.8, -2.4, 2.2, 1, 0, 1.9, 2.8));
        Plano cara = t.entre(0.5, 2.4, 0.8, 0, 2.45, 3, 0.4, 2.4, 1.1, 0, 2.5, 3), junto = t.entre(-2.6, 2.3, 0.9, 0, 2, 2.8, -2.2, 2.2, 1.1, 0, 2, 2.8), aDaniel = t.fijo(0.3, 1.6, 2.2, -1.3, 1.45, 0.2), aDavid = t.fijo(-0.3, 1.7, 2.2, 1.3, 1.6, 0.2), dos = t.entre(0.3, 2, 4, 0, 1.4, 0.2, 0.1, 1.9, 3.4, 0, 1.4, 0.2),
                ella = t.entre(-2.4, 1.3, 1, 0.1, 1.2, 2.4, -2, 1.3, 1.2, 0.1, 1.2, 2.4), aElla = t.fijo(0.9, 1.4, 2.7, 0, 0.95, 1.5), zanja = t.entre(-2.6, 2.4, 3.4, 0, 0.8, 11, -2.2, 2.6, 4.4, 0, 0.2, 12), tumba = t.entre(3.3, 1.8, 4.6, 0, 0.8, 3.4, 2.8, 1.6, 4.5, 0, 0.8, 3.5), campo = t.entre(-1, 2.2, -4, 6, 1.6, 8, -1, 2.4, -4.6, 14, 1.6, 10);
        // se puede volver a cualquiera de estos pasos tras un fallo: cada uno pone todo lo que necesita
        Display[] armas = new Display[2];
        Consumer<Marcha> base = m -> {
            g.sinYelmo(true);
            g.sinEscudo(true);
            poner(g, suyo, hacia);
        }, frente = base.andThen(m -> {
            t.colocar(m, SEPULTURERO, -1.3, 1.2, 0, 3);
            t.colocar(m, CAMPANERO, 1.3, 1.2, 0, 3);
        }), delante = base.andThen(m -> {
            t.colocar(m, SEPULTURERO, -1.3, 0.6, 0, 3);
            t.colocar(m, CAMPANERO, -0.3, 1.5, 0, 3);
        }), sinBadajo = frente.andThen(m -> {
            m.representar(CAMPANERO, Movimiento.MANOS_VACIAS);
            tirada(c, m, armas, 1, t.p(1.9, 0.09, 0.9));
        }), sinNada = sinBadajo.andThen(m -> {
            m.representar(SEPULTURERO, Movimiento.MANOS_VACIAS);
            tirada(c, m, armas, 0, t.p(-1.9, 0.09, 0.9));
        }), abrazados = sinNada.andThen(m -> {
            t.colocar(m, SEPULTURERO, -0.72, 2.45, 0.2, 3.1);
            t.colocar(m, CAMPANERO, 0.72, 2.45, -0.2, 3.1);
            los(m, Movimiento.ABRAZAR);
            g.sinEspada(true);
        });
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(24).negro(8, 0).con(lejos).alEmpezar(frente.andThen(m -> {
            destapar.run();
            g.sinEspada(false);
            g.posar(Accion.ATAQUE_IMPARABLE);
        })));
        // 1. Le traban la espada
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos).alEmpezar(frente));
        l.add(Paso.toma(26).con(lejos).alEmpezar(frente.andThen(m -> los(m, Movimiento.PARRY))).al(3, m -> {
            g.posar(Accion.TAMBALEO);
            Efecto.en(m.mundo, Efecto.Clase.CHOQUE, t.p(0, 1.9, 2.1), 1.4F);
            sonarles(m, SoundEvents.ANVIL_LAND, 1.6F, 1.1F);
        }));
        l.add(toma(cara, 8, "abrazo.1.tome").alEmpezar(frente.andThen(m -> g.papel(Papel.HABLA))));
        // 2. El que iba para su hermano
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(izquierda).alEmpezar(frente.andThen(m -> g.posar(Accion.ATAQUE))));
        l.add(Paso.toma(34).con(izquierda).alEmpezar(delante.andThen(m -> g.posar(Accion.ATAQUE))).al(18, m -> {
            Efecto.sobre(m.jugador(CAMPANERO), Efecto.Clase.SANGRE, 180, 1.6F, 0);
            m.representar(CAMPANERO, Movimiento.INCLINARSE);
            sonarles(m, SoundEvents.PLAYER_ATTACK_CRIT, 1.6F, 0.6F);
            sonarles(m, SoundEvents.PLAYER_HURT, 1.4F, 0.7F);
        }));
        l.add(toma(t.fijo(-2.8, 1.75, 2.7, -1.3, 1.5, 1.2), 6, "abrazo.2.daniel").alEmpezar(frente));
        // 3. El brazo
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(derecha).alEmpezar(frente.andThen(m -> g.posar(Accion.ATAQUE_IMPARABLE))));
        l.add(Paso.toma(24).con(derecha).alEmpezar(frente.andThen(m -> m.representar(SEPULTURERO, Movimiento.LIGERO4))).al(7, m -> {
            g.posar(Accion.TAMBALEO);
            Efecto.en(m.mundo, Efecto.Clase.CHOQUE, t.p(-0.4, 2, 2.6), 1.2F);
            sonarles(m, SoundEvents.CHAIN_BREAK, 1.6F, 0.7F);
        }));
        l.add(toma(cara, 14, "abrazo.3.tome").alEmpezar(frente.andThen(m -> g.papel(Papel.HABLA))));
        // 4 y 5. Las armas, al suelo
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.ACCION)).con(suelta).alEmpezar(frente));
        l.add(Paso.toma(34).con(suelta).alEmpezar(sinBadajo).al(4, m -> {
            sonarles(m, SoundEvents.ANVIL_LAND, 1.4F, 0.5F);
            sonarles(m, SoundEvents.BELL_BLOCK, 1, 0.5F);
        }));
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.ACCION)).con(suelta).alEmpezar(sinBadajo));
        l.add(Paso.toma(34).con(suelta).alEmpezar(sinNada).al(4, m -> sonarles(m, SoundEvents.TRIDENT_HIT_GROUND, 1.6F, 0.6F)));
        // 6. Hasta que deja de golpear
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 34)).con(abrazo).alEmpezar(abrazados.andThen(m -> g.papel(Papel.FORCEJEA))));
        Paso cede = toma(junto, 20, "abrazo.4.tome", "abrazo.5.david").alEmpezar(abrazados.andThen(m -> g.papel(Papel.FORCEJEA)));
        for (int i = 0; i < 4; i++) {
            float k = 1.3F - i * 0.3F;
            cede.al(6 + i * 16, m -> sonarles(m, SoundEvents.PLAYER_ATTACK_WEAK, k, 0.6F));
        }
        l.add(cede);
        l.add(Paso.toma(50).con(Vista.de(junto)).alEmpezar(abrazados.andThen(m -> g.papel(Papel.QUIETO))));
        l.add(toma(junto, 16, "abrazo.6.tome"));
        l.add(toma(junto, 30, "abrazo.7.daniel").negro(0, 12));

        Consumer<Marcha> despues = base.andThen(m -> {
            g.sinEspada(true);
            g.papel(Papel.HABLA);
            t.colocar(m, SEPULTURERO, -1.3, 0.2, 0, 3);
            t.colocar(m, CAMPANERO, 1.3, 0.2, 0, 3);
            los(m, Movimiento.MANOS_VACIAS);
        });
        decidir(c, l, g, t, despues, armas, new Plano[] {cara, aDaniel, aDavid, dos, ella, aElla, zanja, tumba, campo});
        return new Escena(FIN, l);
    }

    private static void tirada(Circulo c, Marcha m, Display[] armas, int i, Vec3 p) {
        if (armas[i] != null && !armas[i].isRemoved()) return;
        armas[i] = c.utileria(Atrezo.objeto(m.mundo, p, (i == 0 ? Registros.SEGADORA : Registros.BADAJO).get().getDefaultInstance(), new Quaternionf().rotateY(i == 0 ? 0.5F : -0.7F).rotateX(-(float) Math.PI / 2), 1.2F));
    }

    private static void decidir(Circulo c, List<Paso> l, Tome g, Plato t, Consumer<Marcha> despues, Display[] armas, Plano[] v) {
        Plano cara = v[0], aDaniel = v[1], aDavid = v[2], dos = v[3], ella = v[4], aElla = v[5], zanja = v[6], tumba = v[7], campo = v[8];
        Vec3 suyo = t.p(0, 0, 3), nina = t.p(0, 0, 1.5);
        Predicate<Memoria> sin = CON_ELLA.negate(), entera = PERDONADO.and(ines(EscenasTercero.NINA)), sinCara = PERDONADO.and(ines(Paso.DESACUERDO)), mata = CON_ELLA.and(d -> d.es(ID, REMATAR));
        Vecino[] inesita = new Vecino[1];
        l.add(toma(cara, 12, "molinera.1.tome").negro(14, 0).cuando(CON_ELLA).alEmpezar(despues));
        l.add(toma(aDaniel, 12, "molinera.2.daniel").cuando(CON_ELLA));
        l.add(toma(cara, 12, "molinera.3.tome").negro(14, 0).cuando(sin).alEmpezar(despues));
        l.add(toma(aDaniel, 14, "molinera.4.daniel").cuando(sin));
        l.add(Paso.acuerdo(ID, texto(ID), new Opcion(LLEVAR, texto(ID + "." + LLEVAR)), new Opcion(REMATAR, texto(ID + "." + REMATAR))).con(Vista.de(dos)));

        // Sin nadie a quien volver, da igual lo que digan
        l.add(toma(aDavid, 8, "molinera.5.david").cuando(sin));
        l.add(toma(cara, 20, "molinera.6.tome").cuando(sin));
        l.add(andar(Paso.toma(86).con(Vista.de(zanja)).cuando(sin), 4, 58, g, suyo, t.p(0, 0, 11.4)).al(66, m -> {
            Efecto.en(m.mundo, Efecto.Clase.SALPICADURA, t.p(0, 0, 12), 2.4F);
            sonarles(m, SoundEvents.LAVA_EXTINGUISH, 2, 0.5F);
            esconder(g);
        }));
        l.add(toma(zanja, 20, "molinera.7.nadie").cuando(sin));
        l.add(toma(aDaniel, 36, "molinera.8.daniel").cuando(sin).negro(0, 16).alEmpezar(m -> los(m, Movimiento.MANOS_VACIAS)));

        // Ante su hija
        l.add(Paso.toma(64).con(Vista.de(ella)).cuando(PERDONADO).al(8, m -> {
            inesita[0] = c.utileria(Compania.vecino(c, Quien.INES, nina, suyo, Postura.DE_PIE));
            EscenasSeptimo.animas(m, nina, 1.2F);
        }).al(34, m -> g.papel(Papel.ANTE_ELLA)));
        l.add(toma(aElla, 12, "molinera.9.ines").cuando(entera));
        l.add(toma(ella, 16, "molinera.10.tome").cuando(entera));
        l.add(toma(aElla, 10, "molinera.11.ines").cuando(entera));
        l.add(toma(ella, 26, "molinera.12.tome").cuando(entera));
        l.add(toma(aElla, 20, "molinera.13.ines").cuando(entera));
        l.add(toma(aElla, 14, "molinera.14.ines").cuando(sinCara));
        l.add(toma(aDavid, 14, "molinera.15.david").cuando(sinCara));
        l.add(toma(aElla, 12, "molinera.16.ines").cuando(sinCara));
        l.add(toma(ella, 26, "molinera.17.tome").cuando(sinCara));
        l.add(toma(aElla, 20, "molinera.18.ines").cuando(sinCara));
        // y se va durmiendo mientras ella le silba lo suyo
        Paso silba = Paso.toma(110).con(Vista.de(ella)).cuando(PERDONADO).negro(0, 24);
        EscenasCuarto.silba(silba, 6, EscenasCuarto.BAJA);
        for (int i = 0; i < 8; i++) silba.al(62 + i * 5, m -> Efecto.en(m.mundo, Efecto.Clase.ANIMAS, suyo.add(0, 0.6 + m.mundo.random.nextDouble() * 1.6, 0), 0.8F));
        l.add(silba);
        l.add(toma(tumba, 14, "molinera.19.nadie").cuando(PERDONADO).negro(20, 0).alEmpezar(m -> {
            esconder(g);
            if (inesita[0] != null) inesita[0].discard();
            cosa(c, m, t.p(0, 0, 4), Registros.FOSAL.get().de(Direction.NORTH, 0), 1.3F, 1.3F, 1.3F);
            t.colocar(m, SEPULTURERO, -0.8, 2.6, 0, 4);
            t.colocar(m, CAMPANERO, 0.9, 2.6, 0, 4);
            m.representar(SEPULTURERO, Movimiento.ABRAZAR);
            sonarles(m, SoundEvents.AXE_STRIP, 0.8F, 0.8F);
        }));
        Paso toques = toma(tumba, 24, "molinera.20.nadie").cuando(PERDONADO).alEmpezar(m -> {
            m.representar(SEPULTURERO, Movimiento.MANOS_VACIAS);
            m.representar(CAMPANERO, Movimiento.ABRAZAR);
        });
        for (int i = 0; i < 3; i++) toques.al(12 + i * 20, m -> sonarles(m, SoundEvents.ANVIL_LAND, 0.9F, 0.7F));
        l.add(toques);
        Consumer<Marcha> aparte = m -> {
            t.colocar(m, SEPULTURERO, -1.3, 0.2, -0.4, 3);
            t.colocar(m, CAMPANERO, 1.3, 0.2, 0.4, 3);
            los(m, Movimiento.MANOS_VACIAS);
        };
        l.add(toma(aDaniel, 8, "molinera.21.daniel").cuando(PERDONADO).alEmpezar(aparte));
        l.add(toma(aDavid, 36, "molinera.22.david").cuando(PERDONADO).negro(0, 16));

        // Rematarlo
        l.add(toma(cara, 18, "molinera.23.tome").cuando(mata));
        l.add(Paso.toma(56).cuando(mata).alEmpezar(m -> {
            t.colocar(m, SEPULTURERO, -1.1, 1.3, 0, 3);
            t.colocar(m, CAMPANERO, 1.1, 1.3, 0, 3);
            // las recogen del suelo
            for (Display d : armas) if (d != null) d.discard();
            m.representar(SEPULTURERO, Movimiento.PESADO);
            m.representar(CAMPANERO, Movimiento.BADAJO3);
        }).con(Vista.de(t.entre(-3.6, 1.7, -0.4, 0, 1.6, 2.8, -3.2, 1.9, -0.8, 0, 1, 2.8))).al(12, m -> {
            Efecto.en(m.mundo, Efecto.Clase.NOMBRE_ROTO, suyo.add(0, 2, 0), 2);
            sonarles(m, SoundEvents.BELL_BLOCK, 2, 0.4F);
            g.posar(Accion.DISPUTAR);
        }).al(34, m -> {
            esconder(g);
            cosa(c, m, t.p(0, 0, 3), Registros.FOSAL.get().de(Direction.NORTH, 0), 1.1F, 0.9F, 1.1F);
            m.mundo.sendParticles(ParticleTypes.WHITE_ASH, suyo.x, suyo.y + 1, suyo.z, 70, 0.5, 0.9, 0.5, 0);
            sonarles(m, SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.4F);
        }));
        l.add(toma(tumba, 18, "molinera.24.nadie").cuando(mata).alEmpezar(aparte.andThen(m -> los(m, Movimiento.NINGUNO))));
        l.add(toma(dos, 14, "molinera.25.ines").cuando(mata));
        l.add(toma(aDaniel, 36, "molinera.26.daniel").cuando(mata).negro(0, 16));

        // Cada uno una cosa: se va él solo
        l.add(toma(aDaniel, 1, "molinera.27.daniel").cuando(ERRANTE));
        l.add(toma(aDavid, 12, "molinera.28.david").cuando(ERRANTE));
        l.add(toma(cara, 18, "molinera.29.tome").cuando(ERRANTE));
        Paso seVa = andar(Paso.toma(120).con(Vista.de(campo)).cuando(ERRANTE), 4, 110, g, suyo, t.p(16, 0, 5));
        EscenasCuarto.silba(seVa, 40, EscenasCuarto.BAJA);
        l.add(seVa);
        l.add(toma(dos, 14, "molinera.30.daniel").cuando(ERRANTE).alEmpezar(m -> esconder(g)));
        l.add(toma(aDavid, 36, "molinera.31.david").cuando(ERRANTE).negro(0, 16));
    }

    /** Ya no está; al acabar la escena se le quita de verdad. */
    private static void esconder(Tome g) { g.setPos(g.getX(), g.getY() - 14, g.getZ()); }
}
