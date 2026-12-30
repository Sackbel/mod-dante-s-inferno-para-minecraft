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
import com.nueveabismos.entidad.Ala;
import com.nueveabismos.entidad.Caido;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa la historia. La entrada del último jefe, la escena de la mitad, en la que le arrancan la última ala, y la del final, en la que lo sacan. */
final class EscenasCaido {
    static final String MITAD = "noveno.caido.mitad", FIN = "noveno.caido.mano";
    /** Cuánto mayor es esta que la que ya vencieron. */
    private static final double TALLA = 1.6;

    private EscenasCaido() {}

    /** Donde está sentado, tras el hielo del pecho. */
    static Vec3 silla(Circulo c) { return CaidoNoveno.en(c, 0, Vigilia.HUECO + 0.6, Vigilia.CUERPO - 3); }

    static Vecino sentado(Circulo c) {
        Vec3 p = silla(c);
        return c.utileria(Compania.vecino(c, Vecino.Quien.NADIE, p, p.add(0, 0, -1), Vecino.Postura.SENTADO));
    }

    /** Lo que pisa en el aire quien va subido al ala. Quien lleva la pelea lo quita pase lo que pase. */
    static final class Andamio {
        private final List<BlockPos> puestos = new ArrayList<>();

        private void poner(Circulo c, Vec3 p) {
            BlockPos o = BlockPos.containing(p).subtract(c.origen()).below();
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                BlockPos b = o.offset(x, 0, z);
                if (puestos.contains(b) || !c.obra().hay(b.getX(), b.getY(), b.getZ()).isAir()) continue;
                puestos.add(b);
                c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.BARRIER.defaultBlockState());
            }
        }

        void quitar(Circulo c) {
            for (BlockPos p : puestos) c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            puestos.clear();
        }
    }

    // --- La entrada ----------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c) {
        Plato s = new Plato(c, CaidoNoveno.SALA, 0, -16);
        Plano entero = s.entre(0.4, 1.7, -5, 0, 7, 14, 0.2, 2.6, -8, 0, 20, 32), dentro = s.entre(2.2, 17.4, 20, 0, 16.9, 31, 1.5, 17.2, 22.5, 0, 16.9, 31), cerca = s.fijo(1, 17.1, 25.4, 0, 16.6, 31), dos = s.entre(0.5, 2, 4.4, 0, 1.4, 0, 0.2, 1.9, 3.6, 0, 1.4, 0),
                aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.6, 0), cara = s.entre(-6, 26, 12, 0, 36, 32, 5, 27, 11, 0, 36.5, 32), lejos = s.entre(0, 9, -10, 0, 17, 32, 0, 5, -7, 0, 15, 32);
        return Escena.de(CaidoNoveno.PRESENTACION,
                Paso.toma(110).negro(20, 0).con(Vista.de(entero)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, 16);
                }).al(40, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.4F)).al(76, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.4F)),
                Paso.toma(70).con(Vista.de(cara)).al(12, m -> sonarles(m, SoundEvents.WARDEN_AMBIENT, 1.4F, 0.4F)),
                toma(dentro, 24, "corazon.1.primero"),
                toma(aDavid, 14, "corazon.2.david").alEmpezar(m -> los(m, Movimiento.MANOS_VACIAS)),
                toma(cerca, 20, "corazon.3.primero", "corazon.4.primero"),
                toma(cerca, 18, "corazon.5.primero", "corazon.6.primero"),
                toma(lejos, 40, "corazon.7.primero"),
                toma(cerca, 16, "corazon.8.primero"),
                toma(aDaniel, 24, "corazon.9.daniel"),
                toma(cerca, 24, "corazon.10.primero"),
                // ninguno de los dos contesta
                Paso.toma(44).con(Vista.de(dos)),
                toma(cerca, 16, "corazon.11.primero"),
                toma(lejos, 30, "corazon.12.primero").alEmpezar(m -> los(m, Movimiento.NINGUNO)).al(20, m -> {
                    sonarles(m, SoundEvents.WARDEN_ROAR, 2, 0.4F);
                    Efecto.en(m.mundo, Efecto.Clase.LADEO, s.p(0, 0, 0), 0, 1, 40);
                }));
    }

    // --- La última ala ---------------------------------------------------------------------------------------------

    /** Se clava a su derecha, tendida delante de ellos: la punta les queda en medio. */
    static Escena ultimaAla(Circulo c, Caido g, Andamio a) {
        Plato s = new Plato(c, CaidoNoveno.SALA, 0, -12);
        Vec3 punta = s.p(1.5, 0, 1.4), raiz = s.p(1.5 + Ala.PUNTA * TALLA, 0, 1.4), arriba = s.p(-2, 9, 1);
        Vista lejos = Vista.de(s.entre(-7, 1.8, -8, 6, 6, 2, -6, 2.4, -9, 4, 3, 2)), aLaPunta = Vista.de(s.fijo(-2.6, 2.2, -3.4, 3, 0.9, 1.2)), alHueso = Vista.de(s.fijo(0.6, 2.4, -5.4, 5.6, 1.3, 1)),
                enLoAlto = Vista.de(s.fijo(-6, 10.8, -4, 0, 9.8, 1)), desdeAbajo = Vista.de(s.fijo(-2.8, 0.9, -3.4, -0.2, 2.2, 0.4)), tiran = Vista.de(s.entre(-4.6, 2.2, -5.4, 2, 1.6, 1, -5.2, 2.6, -6.2, 3, 2.2, 1));
        Plano arrancada = s.entre(0.6, 2, -8, 0, 12, 31, 0.4, 2.4, -9, 0, 20, 31), cerca = s.fijo(1, 17.1, 21.4, 0, 16.6, 27), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.6, 0), dos = s.entre(0.5, 2, 4.4, 0, 1.4, 0, 0.2, 1.9, 3.8, 0, 1.4, 0);
        Ala[] ala = new Ala[1];
        // cada paso puede ser el primero, si se ha fallado el anterior: coloca todo lo que necesita
        Consumer<Marcha> monta = m -> {
            a.quitar(c);
            g.ser(Caido.Papel.NADA, 180);
            if (!c.abierta(CaidoNoveno.ULTIMA)) c.abrir(CaidoNoveno.ULTIMA);
            if (ala[0] != null && !ala[0].isRemoved()) return;
            ala[0] = EscenasCuarto.actor(c, m, Registros.ALA.get(), raiz, 90);
            ala[0].getAttribute(Attributes.SCALE).setBaseValue(TALLA);
            ala[0].posar(Accion.ESCRIBIR);
        };
        Consumer<Marcha> agarran = monta.andThen(m -> {
            m.colocar(SEPULTURERO, s.p(0.6, 0, -0.4), punta);
            m.colocar(CAMPANERO, s.p(4.4, 0, -0.9), s.p(4.6, 0, 1.4));
        });
        Consumer<Marcha> tendida = m -> { if (ala[0].accion() != Accion.ESCRIBIR) ala[0].posar(Accion.ESCRIBIR); };
        Consumer<Marcha> seLoLleva = monta.andThen(m -> {
            if (ala[0].accion() != Accion.DISPUTAR) ala[0].posar(Accion.DISPUTAR);
            a.poner(c, arriba);
            m.colocar(SEPULTURERO, arriba, s.p(6, 9, 1));
            m.colocar(CAMPANERO, s.p(-0.2, 0, 0.4), s.p(4, 0, 1));
        });
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(52).negro(8, 0).con(lejos).alEmpezar(monta.andThen(m -> {
            m.colocar(SEPULTURERO, s.p(-2, 0, -1.4), punta);
            m.colocar(CAMPANERO, s.p(0.2, 0, -2.2), punta);
            ala[0].posar(Accion.CARGA);
            sonarles(m, SoundEvents.PHANTOM_AMBIENT, 2, 0.4F);
        })).al(Ala.CAE, m -> {
            ala[0].posar(Accion.ESCRIBIR);
            Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, punta, 2);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, punta, 2);
            sonarles(m, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.5F);
        }));
        // 1. La cogen
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(aLaPunta).alEmpezar(agarran.andThen(tendida)));
        l.add(Paso.toma(22).con(aLaPunta).alEmpezar(agarran.andThen(tendida).andThen(m -> {
            los(m, Movimiento.SUJETAR);
            ala[0].sujetar(true);
            sonarles(m, SoundEvents.PHANTOM_HURT, 2, 0.4F);
        })));
        // 2. David parte el hueso
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(alHueso).alEmpezar(agarran.andThen(tendida)));
        l.add(Paso.toma(30).con(alHueso).alEmpezar(agarran.andThen(tendida).andThen(m -> m.representar(CAMPANERO, Movimiento.BADAJO3))).al(12, m -> {
            Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, s.p(4.8, 1, 1.4), 1.6F);
            sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 2, 0.3F);
        }).al(20, m -> {
            ala[0].posar(Accion.DISPUTAR);
            sonarles(m, SoundEvents.ENDER_DRAGON_FLAP, 2, 0.5F);
        }));
        // 3. Lo que queda sube con Daniel encima, y salta
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(enLoAlto).alEmpezar(seLoLleva));
        l.add(Paso.toma(9).con(enLoAlto).alEmpezar(seLoLleva.andThen(m -> {
            m.representar(SEPULTURERO, Movimiento.ESQUIVA);
            sonarles(m, SoundEvents.ENDER_DRAGON_FLAP, 2, 0.7F);
        })));
        // 4. Y David lo coge
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(desdeAbajo).alEmpezar(seLoLleva));
        l.add(Paso.toma(34).con(desdeAbajo).alEmpezar(seLoLleva.andThen(m -> {
            a.quitar(c);
            m.colocar(SEPULTURERO, s.p(-0.7, 3.2, 0.2), s.p(4, 3, 1));
            m.representar(CAMPANERO, Movimiento.LEVANTAR);
        })).al(8, m -> sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.4F, 0.7F)));
        // 5. La arrancan
        l.add(Paso.aLaVez(Mando.machacar(Boton.ACCION, 22)).con(tiran).alEmpezar(agarran.andThen(tendida).andThen(m -> {
            los(m, Movimiento.SUJETAR);
            ala[0].sujetar(true);
        })));
        Paso cae = Paso.toma(70).con(tiran).alEmpezar(agarran.andThen(tendida).andThen(m -> los(m, Movimiento.TIRAR))).al(10, m -> {
            sonarles(m, SoundEvents.BONE_BLOCK_BREAK, 2.4F, 0.3F);
            sonarles(m, SoundEvents.PHANTOM_DEATH, 2, 0.4F);
            ala[0].sujetar(false);
            ala[0].posar(Accion.RENDIDO);
        }).al(34, m -> sonarles(m, SoundEvents.WARDEN_HURT, 2.4F, 0.4F));
        for (int t = 10; t <= 58; t += 8) {
            double x = t * 0.16;
            cae.al(t, m -> Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, s.p(1.5 + x, 0.6, 1.4), 1.4F));
        }
        l.add(cae.negro(0, 10));
        // y él, desde dentro, da las gracias
        l.add(toma(arrancada, 20, "corazon.13.primero").negro(10, 0).alEmpezar(monta.andThen(m -> {
            ala[0].discard();
            los(m, Movimiento.NINGUNO);
            s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16);
            s.colocar(m, CAMPANERO, 1.2, 0, 0, 16);
        })));
        l.add(toma(aDaniel, 10, "corazon.14.daniel").alEmpezar(m -> los(m, Movimiento.MANOS_VACIAS)));
        l.add(toma(aDavid, 12, "corazon.15.david"));
        l.add(toma(cerca, 24, "corazon.16.primero"));
        l.add(Paso.toma(36).con(Vista.de(dos)));
        l.add(toma(cerca, 26, "corazon.17.primero", "corazon.18.primero").negro(0, 10));
        return new Escena(MITAD, l);
    }

    // --- La mano -----------------------------------------------------------------------------------------------------

    /** Otra vez arriba: apartan sus dos manos, abren el pecho y le tienden la suya. El último botón no es un golpe. */
    static Escena laMano(Circulo c, Caido g, Caido otra, Vecino dentro, Subida subida) {
        Plato s = new Plato(c, CaidoNoveno.SALA, 0, 8);
        double y = Subida.ALTO[3];
        Vec3 alPecho = s.p(0, y, 8);
        Vista lejos = Vista.de(s.entre(-13, y + 1, -13, 0, y + 1, 4, -8, y + 2, -11, 0, y + 1.6, 4)), dos = Vista.de(s.entre(0.4, y + 2.6, -6.4, 0, y + 1.6, 5, 0.2, y + 2.4, -5.6, 0, y + 1.6, 5)),
                laSuya = Vista.de(s.fijo(3.4, y + 2.6, -5, -4, y + 1.6, 1.4)), laOtra = Vista.de(s.fijo(-3.4, y + 2.6, -5, 4.6, y + 1.6, 1.4)), alHielo = Vista.de(s.entre(-2.6, y + 2.4, -3.6, 0, y + 1.8, 5, -2.2, y + 2.2, -2.6, 0, y + 1.8, 5)),
                tienden = Vista.de(s.entre(0, y + 2.3, 0, 0, y + 1.3, 5.4, 0, y + 2.1, 0.7, 0, y + 1.3, 5.4));
        Plano cerca = s.fijo(0.7, y + 1.7, 4.4, 0, y + 1.1, 8), aDaniel = s.fijo(0.5, y + 1.7, 5, -1.1, y + 1.45, 2.9), aDavid = s.fijo(-0.5, y + 1.8, 5, 1.1, y + 1.6, 2.9), fuera = s.entre(0, y + 2, 0.4, 0, y + 1.4, 5, 0, y + 1.9, -0.2, 0, y + 1.4, 5), silla = s.entre(0, y + 2, 4, 0, y + 0.8, 8, 0, y + 1.8, 4.8, 0, y + 0.8, 8);
        Caido[] mano = new Caido[2];
        // cada paso puede ser el primero, si se ha fallado el anterior: coloca todo lo que necesita
        Consumer<Marcha> monta = m -> {
            subida.entera(c);
            g.ser(Caido.Papel.NADA, 180);
            if (otra != null) otra.ser(Caido.Papel.NADA, 180);
            for (int i = 0; i < 2; i++) if (mano[i] == null || mano[i].isRemoved()) {
                float giro = i == 0 ? -90 : 90;
                mano[i] = EscenasCuarto.actor(c, m, Registros.CAIDO.get(), s.p(i == 0 ? -6.2 : 8.2, y - 3, 1), giro);
                mano[i].setNoGravity(true);
                mano[i].ser(Caido.Papel.MANO, giro);
            }
        };
        Consumer<Marcha> enLaRepisa = monta.andThen(m -> {
            m.colocar(SEPULTURERO, s.p(-1.1, y, 1), alPecho);
            m.colocar(CAMPANERO, s.p(1.4, y, 1), alPecho);
        });
        Consumer<Marcha> abierto = monta.andThen(m -> {
            for (Caido x : mano) x.delatar();
            if (!c.abierta("pecho")) c.abrir("pecho");
            m.colocar(SEPULTURERO, s.p(-1.1, y, 2.9), alPecho);
            m.colocar(CAMPANERO, s.p(1.1, y, 2.9), alPecho);
        });
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(60).negro(8, 0).con(lejos).alEmpezar(enLaRepisa).al(6, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.5F)).al(36, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6F)));
        l.add(toma(s.fijo(0.4, y + 2.6, -5.2, 0.2, y + 1.6, 3), 10, "corazon.34.david").alEmpezar(enLaRepisa));
        // 1. Se plantan delante
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(dos).alEmpezar(enLaRepisa));
        // 2 y 3. Cada uno para una de sus manos
        for (int i = 0; i < 2; i++) {
            int k = i;
            Vista v = i == 0 ? laSuya : laOtra;
            Vec3 hacia = s.p(i == 0 ? -6 : 8, y, 1);
            var quien = i == 0 ? SEPULTURERO : CAMPANERO;
            Consumer<Marcha> encara = enLaRepisa.andThen(m -> m.colocar(quien, s.p(k == 0 ? -1.4 : 1.8, y, 1), hacia));
            l.add(Paso.individual(quien, Mando.pulsar(Boton.GUARDIA)).con(v).alEmpezar(encara.andThen(m -> {
                mano[k].posar(Accion.ATAQUE_IMPARABLE);
                sonarles(m, SoundEvents.WARDEN_ROAR, 1.4F, 0.5F);
            })));
            l.add(Paso.toma(26).con(v).alEmpezar(encara.andThen(m -> {
                m.representar(quien, Movimiento.PARRY);
                mano[k].posar(Accion.TAMBALEO);
                mano[k].delatar();
                Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, s.p(k == 0 ? -3.4 : 4, y + 1.6, 1), 1.4F);
                sonarles(m, SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
            })));
        }
        l.add(toma(s.fijo(0.3, y + 2.4, -3.4, 0, y + 1.7, 8), 12, "corazon.35.primero").alEmpezar(enLaRepisa));
        // 4. Abren el pecho
        l.add(Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.SALTO)).con(alHielo).alEmpezar(enLaRepisa.andThen(m -> {
            for (Caido x : mano) x.delatar();
        })));
        l.add(Paso.toma(46).con(alHielo).alEmpezar(enLaRepisa.andThen(m -> {
            m.representar(SEPULTURERO, Movimiento.PESADO);
            m.representar(CAMPANERO, Movimiento.BADAJO3);
        })).al(12, m -> {
            c.abrir("pecho");
            for (int i = 0; i < 3; i++) Efecto.en(m.mundo, Efecto.Clase.HIELO_ROTO, s.p(i * 1.6 - 1.6, y + 1 + i % 2 * 2, 4.6), 1.8F);
            sonarles(m, SoundEvents.GLASS_BREAK, 2.4F, 0.4F);
            sonarles(m, SoundEvents.WARDEN_HURT, 2, 0.4F);
        }));
        l.add(toma(cerca, 30, "corazon.36.primero").alEmpezar(abierto.andThen(m -> los(m, Movimiento.MANOS_VACIAS))));
        l.add(toma(aDaniel, 12, "corazon.37.daniel"));
        l.add(toma(cerca, 16, "corazon.38.primero"));
        l.add(toma(aDavid, 14, "corazon.39.david"));
        // 5. Le tienden la mano, y lo sacan
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 44)).con(tienden).alEmpezar(abierto.andThen(m -> {
            los(m, Movimiento.DAR);
            if (dentro == null) return;
            dentro.setPos(s.p(0, y, 5.4));
            dentro.encarar(s.p(0, y, 0));
            dentro.postura(Vecino.Postura.OFRECIENDO);
        })));
        l.add(Paso.toma(60).con(Vista.de(fuera)).alEmpezar(abierto.andThen(m -> {
            los(m, Movimiento.MANOS_VACIAS);
            if (dentro == null) return;
            dentro.postura(Vecino.Postura.DE_PIE);
            dentro.andar(0.05, s.p(0, y, 3.4));
        })).al(8, m -> sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.5F)));
        l.add(toma(fuera, 26, "corazon.40.primero"));
        // la silla, vacía, y un último latido
        l.add(Paso.toma(80).con(Vista.de(silla)).al(20, m -> sonarles(m, SoundEvents.WARDEN_HEARTBEAT, 1.6F, 0.4F)).al(24, m -> {
            for (Caido x : mano) x.hundirse();
        }).negro(0, 24));
        return new Escena(FIN, l);
    }
}
