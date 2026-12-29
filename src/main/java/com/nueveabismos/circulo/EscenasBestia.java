package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Garganta;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa la historia. La entrada y el final del jefe del tercer círculo. */
final class EscenasBestia {
    static final String FIN = "tercero.gargantas.fin";

    private EscenasBestia() {}

    private static void poner(Garganta g, Vec3 p, Vec3 mira) {
        g.setNoAi(true);
        g.setPos(p);
        float giro = Efecto.hacia(p, mira);
        g.setYRot(giro);
        g.setYBodyRot(giro);
        g.setYHeadRot(giro);
    }

    /** Lo lleva de un sitio a otro mientras dura el paso. */
    private static Paso llevar(Paso p, int desde, int hasta, Garganta g, Vec3 a, Vec3 b, double prisa) {
        for (int t = desde; t <= hasta; t++) {
            double k = Math.pow((t - desde) / (double) (hasta - desde), prisa);
            p.al(t, m -> g.setPos(a.lerp(b, k)));
        }
        return p;
    }

    // --- La entrada ------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, List<Garganta> tres) {
        Plato s = new Plato(c, "lomo", 0, 0);
        Garganta medio = tres.get(0), izq = tres.get(1), der = tres.get(2);
        Vec3 ellos = s.p(0, 0, -12);
        Vec3[] arriba = {s.p(0, 20, 16), s.p(-11, 21, 9), s.p(11, 21, 9)}, abajo = {s.p(0, 4.6, 3), s.p(-7.5, 4.4, -1), s.p(7.5, 4.4, -1)};
        Plano espaldas = s.entre(0, 1.6, -18, 0, 5, 0, 0, 2.2, -16.6, 0, 5.4, 0), dos = s.fijo(0, 1.7, -8.6, 0, 1.4, -12), aDaniel = s.fijo(0.4, 1.5, -9.8, -1.2, 1.45, -12), aDavid = s.fijo(-0.4, 1.6, -9.8, 1.2, 1.6, -12),
                aIzq = s.entre(-3, 2.6, -8, -7.5, 5.4, -1, -3.8, 3, -7, -7.5, 5.4, -1), aMedio = s.entre(0, 2, -6.4, 0, 6, 3, 0, 2.4, -4.6, 0, 6, 3);
        Predicate<Memoria> ines = d -> d.es(EscenasTercero.INES, EscenasTercero.NINA), nueve = d -> d.es(EscenasTercero.INES, EscenasTercero.NUEVE), rota = d -> !ines.test(d) && !nueve.test(d);
        List<Paso> l = new ArrayList<>();
        Paso baja = Paso.toma(96).negro(16, 0).con(Vista.de(espaldas)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, -12, 0, 6);
            s.colocar(m, CAMPANERO, 1.2, -12, 0, 6);
            for (int i = 0; i < 3; i++) poner(tres.get(i), arriba[i], ellos);
            sonarles(m, SoundEvents.RAVAGER_AMBIENT, 1.4F, 0.3F);
        });
        // una detrás de otra
        for (int i = 0; i < 3; i++) {
            int cual = i;
            llevar(baja, 10 + i * 16, 52 + i * 16, tres.get(i), arriba[i], abajo[i], 0.6);
            baja.al(30 + i * 16, m -> sonarles(m, SoundEvents.RAVAGER_ROAR, 1.2F, 0.35F + cual * 0.06F));
        }
        l.add(baja);
        l.add(toma(aDavid, 0, "gargantas.1.david"));
        l.add(toma(aDaniel, 14, "gargantas.2.daniel"));
        l.add(toma(aIzq, 12, "gargantas.3.sancha").cuando(ines).alEmpezar(m -> izq.posar(Accion.CONJURAR)));
        l.add(toma(aDaniel, 14, "gargantas.4.daniel").cuando(ines));
        l.add(toma(aIzq, 16, "gargantas.5.ines").cuando(nueve).alEmpezar(m -> izq.posar(Accion.CONJURAR)));
        l.add(toma(aDaniel, 24, "gargantas.6.daniel").cuando(nueve));
        l.add(toma(aIzq, 12, "gargantas.7.cuatro").cuando(rota).alEmpezar(m -> izq.posar(Accion.CONJURAR)));
        l.add(toma(aDaniel, 18, "gargantas.8.daniel").cuando(rota));
        l.add(toma(aMedio, 14, "gargantas.9.eco").alEmpezar(m -> {
            izq.posar(Accion.NINGUNA);
            medio.posar(Accion.CONJURAR);
        }));
        l.add(toma(dos, 14, "gargantas.10.daniel", "gargantas.11.david").alEmpezar(m -> medio.posar(Accion.NINGUNA)));
        l.add(llevar(Paso.toma(46).negro(0, 8).con(Vista.de(s.entre(3.4, 1.5, -15.4, 0.6, 2.6, -6, 2.6, 1.5, -14.6, 0.6, 2, -8))).alEmpezar(m -> {
            s.colocar(m, CAMPANERO, 1.2, -12, 0, 6);
            medio.posar(Accion.DISPUTAR);
            for (Garganta g : List.of(medio, izq, der)) g.playSound(SoundEvents.RAVAGER_ROAR, 2.4F, 0.4F);
        }), 18, 40, medio, abajo[0], s.p(1.2, 0.6, -10.4), 2.4).al(38, m -> sonarles(m, SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.4F)));
        // la pelea sigue donde lo ha dejado la escena
        l.add(Paso.toma(6).negro(120, 0).con(Vista.de(dos)).alEmpezar(m -> tres.forEach(g -> {
            g.posar(Accion.NINGUNA);
            g.setNoAi(false);
        })));
        return new Escena(BestiaTercero.PRESENTACION, l);
    }

    // --- El final --------------------------------------------------------------------------------------------

    /** Babas y aliento que salen de la boca. */
    private static Paso aliento(Paso p, Plato s, int ticks, boolean chupa) {
        for (int t = 2; t < ticks; t += 6) p.al(t, m -> {
            Vec3 b = s.p(0, 1.6, 1.6), v = s.p(0, 1.6, -3).subtract(b).normalize();
            for (int i = 0; i < 6; i++) {
                double x = m.mundo.random.nextDouble() * 2.4 - 1.2, y = m.mundo.random.nextDouble() * 1.4 - 0.5;
                Vec3 q = b.add(x, y, 0).add(chupa ? v.scale(4) : Vec3.ZERO);
                m.mundo.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, q.x, q.y, q.z, 0, chupa ? -v.x : v.x, 0.05, chupa ? -v.z : v.z, 0.12);
            }
        });
        return p;
    }

    static Escena fin(Circulo c, Garganta g) {
        Plato s = new Plato(c, "lomo", 0, 0);
        Vec3 suya = s.p(0, 0, 3), frente = s.p(0, 0, -9);
        Vista delante = Vista.de(s.entre(-5.2, 2.2, -5.4, 0, 1.7, 0.6, -4.4, 2, -5, 0, 1.7, 0.8)), lado = Vista.de(s.fijo(-6.4, 1.9, -1.6, 0, 1.7, 1)), dentro = Vista.de(s.fijo(0.5, 1.5, -2.6, 0, 1.5, 3)), siega = Vista.de(s.fijo(-1.5, 1.8, -1.7, 0.2, 1.3, 2.2)),
                solo = Vista.de(s.fijo(4.6, 1.7, -3.6, 0.9, 1.7, 0.4)), fuera = Vista.de(s.fijo(3.4, 1.8, -4.4, 0, 1.4, 0.6)), alta = Vista.de(s.entre(-4, 4.4, -5, 0, 1.6, 1, -3.4, 4.8, -4.4, 0, 1.8, 1)),
                lejos = Vista.de(s.entre(0, 2.4, -11, 0, 3, 3, 0, 3, -13, 0, 3, 3));
        Plano dos = s.fijo(0, 1.7, -7.8, 0, 1.4, -4.2), aDaniel = s.fijo(0.4, 1.5, -6.4, -1.2, 1.45, -4.2), aDavid = s.fijo(-0.4, 1.6, -6.4, 1.2, 1.6, -4.2);
        // cada botón ha de poder empezar por su cuenta: si se falla uno, se vuelve justo a él
        Consumer<Marcha> boca = m -> {
            poner(g, suya, frente);
            g.posar(Accion.CONJURAR);
            s.colocar(m, SEPULTURERO, -1.7, -0.7, 0, 1);
            s.colocar(m, CAMPANERO, 1.7, -0.7, 0, 1);
        }, trance = m -> {
            poner(g, suya, frente);
            g.posar(Accion.CONJURAR);
            s.colocar(m, SEPULTURERO, 0, 1.6, 0, 6);
            s.colocar(m, CAMPANERO, 0.9, -0.8, 0, 2);
        };
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(50).negro(8, 0).con(lejos).alEmpezar(m -> {
            poner(g, suya, frente);
            g.posar(Accion.RENDIDO);
            s.colocar(m, SEPULTURERO, -1.6, -5, 0, 3);
            s.colocar(m, CAMPANERO, 1.6, -5, 0, 3);
            sonarles(m, SoundEvents.RAVAGER_HURT, 2, 0.35F);
        }).al(34, m -> {
            g.posar(Accion.CONJURAR);
            sonarles(m, SoundEvents.RAVAGER_ROAR, 2, 0.4F);
        }));
        // 1 y 2. La mandíbula, entre los dos
        l.add(aliento(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(delante).alEmpezar(boca), s, 60, true));
        l.add(Paso.toma(20).con(delante).alEmpezar(boca.andThen(m -> {
            los(m, Movimiento.LEVANTAR);
            sonarles(m, SoundEvents.BONE_BLOCK_HIT, 2, 0.5F);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 0.4), 1);
        })));
        l.add(aliento(Paso.aLaVez(Mando.machacar(Boton.ACCION, 14)).con(lado).alEmpezar(boca.andThen(m -> los(m, Movimiento.LEVANTAR))), s, 100, false));
        l.add(Paso.toma(22).con(lado).alEmpezar(m -> {
            sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 2, 0.4F);
            sonarles(m, SoundEvents.RAVAGER_STUNNED, 2, 0.4F);
        }));
        // 3. El menor entra por la lengua
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(dentro).alEmpezar(boca.andThen(m -> {
            s.colocar(m, SEPULTURERO, 0, -2.6, 0, 6);
            m.representar(CAMPANERO, Movimiento.LEVANTAR);
        })));
        Paso corre = Paso.toma(20).con(dentro).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.ESQUIVA));
        for (int t = 1; t <= 12; t++) {
            double z = -2.6 + t * 0.35;
            corre.al(t, m -> s.colocar(m, SEPULTURERO, 0, z, 0, 6));
        }
        l.add(corre.al(6, m -> sonarles(m, SoundEvents.SLIME_BLOCK_STEP, 2, 0.6F)).al(14, m -> sonarles(m, SoundEvents.SLIME_BLOCK_FALL, 2, 0.5F)));
        // 4. El mayor aguanta solo
        l.add(aliento(Paso.individual(CAMPANERO, Mando.machacar(Boton.ACCION, 16)).con(solo).alEmpezar(trance.andThen(m -> {
            m.representar(CAMPANERO, Movimiento.LEVANTAR);
            sonarles(m, SoundEvents.RAVAGER_ROAR, 2, 0.35F);
        })), s, 100, false));
        // 5. Y el otro siega
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(siega).alEmpezar(trance.andThen(m -> m.representar(CAMPANERO, Movimiento.LEVANTAR))));
        l.add(Paso.toma(34).con(siega).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.CARGADO)).al(9, m -> {
            Efecto.en(m.mundo, Efecto.Clase.REVENTON, s.p(0, 0.6, 2.8), 2.4F);
            sonarles(m, SoundEvents.SLIME_BLOCK_BREAK, 2, 0.4F);
            sonarles(m, SoundEvents.RAVAGER_DEATH, 2, 0.5F);
        }).al(20, m -> {
            Efecto.en(m.mundo, Efecto.Clase.SANGRE, s.p(0, 1.6, 2.4), 3);
            sonarles(m, SoundEvents.RAVAGER_ROAR, 2, 0.5F);
        }));
        // 6. Se cierra, y lo saca del brazo
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(fuera).alEmpezar(trance.andThen(m -> {
            m.representar(CAMPANERO, Movimiento.LEVANTAR);
            sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 2, 0.6F);
        })));
        l.add(Paso.toma(34).con(fuera).alEmpezar(m -> {
            m.representar(CAMPANERO, Movimiento.ATRAPAR);
            m.representar(SEPULTURERO, Movimiento.CAER);
            sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2, 0.6F);
        }).al(6, m -> s.colocar(m, SEPULTURERO, -0.5, -0.6, 0, 3)).al(10, m -> {
            s.colocar(m, SEPULTURERO, -1.3, -2.4, 0, 3);
            s.colocar(m, CAMPANERO, 0.9, -1.8, 0, 3);
            g.posar(Accion.RENDIDO);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 0.4), 2);
            sonarles(m, SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.3F);
            los(m, Movimiento.NINGUNO);
        }));
        // 7. El Badajo clava la Segadora hasta el fondo
        Consumer<Marcha> encima = m -> {
            poner(g, suya, frente);
            g.posar(Accion.RENDIDO);
            s.colocar(m, SEPULTURERO, -0.9, -1, 0, 1.6);
            s.colocar(m, CAMPANERO, 0.9, -1.2, 0, 1.6);
        };
        l.add(Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).con(alta).alEmpezar(encima));
        l.add(Paso.toma(70).con(alta).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.PESADO)).al(10, m -> {
            Efecto.en(m.mundo, Efecto.Clase.SANGRE, s.p(-0.3, 1.8, 0.8), 2);
            sonarles(m, SoundEvents.TRIDENT_HIT_GROUND, 2, 0.6F);
        }).al(14, m -> m.representar(CAMPANERO, Movimiento.BADAJO3)).al(25, m -> {
            Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, s.p(0, 1.8, 0.8), 1);
            Efecto.en(m.mundo, Efecto.Clase.REVENTON, s.p(0, 1.2, 1.4), 5);
            sonarles(m, SoundEvents.BELL_BLOCK, 3, 0.4F);
            sonarles(m, SoundEvents.RAVAGER_DEATH, 3, 0.3F);
        }).al(48, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.5F)).negro(0, 10));
        l.add(Paso.toma(40).negro(12, 0).con(lejos).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -0.9, -4.2, 0, -9);
            s.colocar(m, CAMPANERO, 0.9, -4.2, 0, -9);
            los(m, Movimiento.SENTADO);
        }).al(24, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 1.4F, 0.4F)));
        // se levantan antes de hablar: sentados, las armas les tapan la cara
        l.add(toma(aDavid, 8, "gargantas.12.david").alEmpezar(m -> {
            los(m, Movimiento.NINGUNO);
            s.colocar(m, SEPULTURERO, -1.2, -4.2, 0, -9);
            s.colocar(m, CAMPANERO, 1.2, -4.2, 0, -9);
        }));
        l.add(toma(aDaniel, 8, "gargantas.13.daniel"));
        l.add(toma(aDavid, 8, "gargantas.14.david"));
        l.add(toma(dos, 30, "gargantas.15.daniel").negro(0, 14));
        return new Escena(FIN, l);
    }
}
