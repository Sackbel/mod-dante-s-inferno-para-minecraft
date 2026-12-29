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
import com.nueveabismos.entidad.Coloso;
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
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. La entrada y el final del jefe del cuarto círculo. */
final class EscenasColoso {
    static final String FIN = "cuarto.coloso.fin";
    /** A qué altura se monta lo que hay dentro de él, y dónde pisan los que le van en los hombros. */
    private static final int DENTRO = 14, HOMBRO = 5;

    private EscenasColoso() {}

    /** Lo que se pone en la sala mientras dura la escena. Quien lleva la pelea lo recoge pase lo que pase. */
    static final class Andamio {
        private final List<BlockPos> puestos = new ArrayList<>();

        private void poner(Circulo c, int x, int alto, int z, BlockState s) {
            Sala t = c.obra().salas.get("tesoro");
            BlockPos p = new BlockPos(t.x + x, t.y + 1 + alto, t.z + (int) ColosoCuarto.CENTRO + z);
            // lo que ya estuviera ahí no se toca
            if (puestos.contains(p) || !c.obra().hay(p.getX(), p.getY(), p.getZ()).isAir()) return;
            puestos.add(p);
            c.bloque(p.getX(), p.getY(), p.getZ(), s);
        }

        void quitar(Circulo c) {
            if (puestos.isEmpty()) return;
            for (BlockPos p : puestos) c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            puestos.clear();
            double suelo = c.en("tesoro", 0, 0, 0).y;
            for (var j : c.hermanos()) if (j.getY() > suelo + 3) {
                Vec3 p = c.en("tesoro", j.getX() < c.en("tesoro", 0, 0, 0).x ? -2 : 2, 0, -4);
                j.teleportTo(p.x, p.y, p.z);
                j.resetFallDistance();
            }
        }

        private void hombros(Circulo c) { for (int x : new int[] {-4, -3, 2, 3}) for (int z = -2; z <= 0; z++) poner(c, x, HOMBRO - 1, z, Blocks.BARRIER.defaultBlockState()); }

        /** Una cueva de monedas, con la única que no es de oro al fondo. */
        private void cueva(Circulo c) {
            for (int x = -5; x <= 5; x++) for (int y = -1; y <= 5; y++) for (int z = -4; z <= 4; z++) {
                double r = Math.hypot(x / 4.6, (y - 1.4) / 3.6);
                if (r < 0.86 && z > -4 && z < 4 && y >= 0) continue;
                int t = Tema.azar(x, y, z, 295, 9);
                Block b = z == 4 && Math.abs(x) <= 1 && y == 2 && x == 0 ? Blocks.SHROOMLIGHT : t < 5 ? Blocks.GOLD_BLOCK : t < 8 ? Blocks.RAW_GOLD_BLOCK : Blocks.GILDED_BLACKSTONE;
                if (y == 5 && z == 0 && Math.abs(x) == 2) b = Blocks.SHROOMLIGHT;
                poner(c, x, DENTRO + y, z, b.defaultBlockState());
            }
            for (int[] p : new int[][] {{-3, 2}, {-3, 0}, {3, 2}, {3, -1}, {-2, 3}, {2, 3}}) poner(c, p[0], DENTRO, p[1], Registros.MONEDAS.get().de(Direction.from2DDataValue(p[0] + p[1] & 3), 2));
        }
    }

    private static void poner(Coloso g, Vec3 p) {
        g.setNoAi(true);
        g.setPos(p);
        g.setYRot(180);
        g.setYBodyRot(180);
        g.setYHeadRot(180);
    }

    private static void lluvia(Marcha m, Plato s, int cuantas) {
        for (int i = 0; i < cuantas; i++) Efecto.en(m.mundo, Efecto.Clase.ESCUPIDO, s.p(m.mundo.random.nextInt(7) - 3, 1 + m.mundo.random.nextInt(4), -1), m.mundo.random.nextInt(360), 1.4F, 0);
        sonarles(m, SoundEvents.CHAIN_FALL, 2, 0.5F + m.mundo.random.nextFloat() * 0.3F);
    }

    // --- La entrada ----------------------------------------------------------------------------------------------

    static Escena entrada(Circulo c, Coloso g) {
        Plato s = new Plato(c, "tesoro", 0, -14), el = new Plato(c, "tesoro", 0, ColosoCuarto.CENTRO);
        Vec3 arriba = el.p(0, 0, 0), abajo = el.p(0, -9, 0);
        Plano espaldas = s.entre(0.4, 2.4, -6, 0, 3, 12, 0.2, 2.2, -4.6, 0, 3.4, 16), dos = s.entre(0.4, 2, 4.4, 0, 1.4, 0, 0.1, 1.9, 3.8, 0, 1.4, 0), aDaniel = s.fijo(0.4, 1.6, 2.2, -1.2, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2.2, 1.2, 1.6, 0),
                sale = el.entre(-3.6, 1.6, -13, 0, 2, 0, -2.6, 2.2, -14, 0, 5, 0), cara = el.entre(1.2, 5, -8.6, 0, 5.6, -0.6, 0.6, 5.2, -7.4, 0, 5.8, -0.6), entero = el.entre(0, 1.6, -16.5, 0, 4.4, 0, 0, 1.4, -15, 0, 4.8, 0);
        Predicate<Memoria> sabe = d -> d.es(EscenasCuarto.PRECIO, SEPULTURERO, Paso.CONTAR) || d.es(EscenasCuarto.PRECIO, SEPULTURERO, Paso.CONFESAR);
        Paso sube = Paso.toma(74).con(Vista.de(sale)).alEmpezar(m -> {
            poner(g, abajo);
            sonarles(m, SoundEvents.WARDEN_EMERGE, 2, 0.6F);
        });
        for (int t = 8; t <= 48; t++) {
            double k = Math.pow((t - 8) / 40.0, 0.7);
            sube.al(t, m -> g.setPos(abajo.lerp(arriba, k)));
        }
        for (int t = 10; t <= 46; t += 6) sube.al(t, m -> {
            lluvia(m, el, 2);
            Efecto.en(m.mundo, Efecto.Clase.TIERRA, arriba, 2);
        });
        sube.al(50, m -> {
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, arriba, 2.4F);
            sonarles(m, SoundEvents.ANVIL_LAND, 1.6F, 0.4F);
        });
        return Escena.de(ColosoCuarto.PRESENTACION,
                toma(espaldas, 18, "coloso.1.daniel").negro(12, 0).alEmpezar(m -> {
                    poner(g, abajo);
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, 16);
                }),
                toma(dos, 10, "coloso.2.urraca"),
                // lo que pisan se ha movido
                toma(aDavid, 16, "coloso.3.david").al(4, m -> {
                    sonarles(m, SoundEvents.CHAIN_FALL, 1.4F, 0.6F);
                    Efecto.en(m.mundo, Efecto.Clase.OLA, arriba, 0, 0.6F, 20);
                }),
                sube,
                toma(cara, 22, "coloso.4.coloso"),
                toma(aDaniel, 10, "coloso.5.daniel"),
                toma(cara, 16, "coloso.6.coloso"),
                toma(aDavid, 12, "coloso.7.david").cuando(sabe),
                // a uno le cuesta más que al otro contestar
                Paso.toma(26).con(Vista.de(aDaniel)).cuando(sabe.negate()).alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0)),
                toma(aDavid, 12, "coloso.8.david").cuando(sabe.negate()).alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.2, 0, 0, 16)),
                toma(cara, 16, "coloso.9.coloso"),
                toma(aDaniel, 10, "coloso.10.daniel"),
                toma(cara, 14, "coloso.11.coloso"),
                toma(entero, 30, "coloso.12.coloso").alEmpezar(m -> {
                    g.posar(Accion.CAMBIAR);
                    sonarles(m, SoundEvents.WARDEN_ROAR, 2, 0.6F);
                }),
                Paso.toma(6).con(Vista.de(entero)).alEmpezar(m -> {
                    poner(g, arriba);
                    g.setNoAi(false);
                }));
    }

    // --- El final ------------------------------------------------------------------------------------------------------

    static Escena fin(Circulo c, Coloso g, Andamio a) {
        Plato s = new Plato(c, "tesoro", 0, ColosoCuarto.CENTRO);
        Vec3 suyo = s.p(0, 0, 0), moneda = s.p(0, DENTRO + 1.4, 2.6);
        Vista lejos = Vista.de(s.entre(-6, 2.6, -12, 0, 3.6, 0, 5, 3.4, -12, 0, 4, 0)), cara = Vista.de(s.fijo(0.5, 6.4, -8.2, 0, 5.4, -0.5)),
                aMontones = Vista.de(s.fijo(-1.4, DENTRO + 2, -2.4, 1.6, DENTRO + 1, 0.6)), alFondo = Vista.de(s.fijo(0.9, DENTRO + 2.1, -2.6, -0.5, DENTRO + 1.2, 2)),
                baja = Vista.de(s.fijo(-6.4, 2.4, -7.2, 0.4, 2.6, -2.6)), otra = Vista.de(s.fijo(6.4, 2.2, -7.2, -0.4, 2.6, -2.6)), tiran = Vista.de(s.entre(0.4, 2.6, -13, 0, 2.8, -1.4, 0.2, 2.9, -11.8, 0, 3, -1.4));
        Plano dos = s.fijo(0.3, 2.1, -12, 0, 1.3, -8), aDaniel = s.fijo(0.5, 1.6, -10.2, -1.1, 1.45, -8), aDavid = s.fijo(-0.5, 1.7, -10.2, 1.1, 1.6, -8), palma = s.entre(0.3, 2, -10.6, 0, 1.25, -8.6, 0.2, 1.8, -10.1, 0, 1.25, -8.6), monton = s.entre(-5, 3.4, -13, 0, 1, 0, -4, 3, -12, 0, 1, 0);
        // cada botón, y lo que le sigue, han de poder empezar por su cuenta: si se falla uno, se vuelve a lo que hay tras el último acertado
        Display[] cobre = new Display[1], tapa = new Display[4];
        Consumer<Marcha> hombros = m -> {
            poner(g, suyo);
            a.hombros(c);
            m.colocar(SEPULTURERO, s.p(-2.7, HOMBRO, -0.8), s.p(0, HOMBRO, -0.8));
            m.colocar(CAMPANERO, s.p(2.7, HOMBRO, -0.8), s.p(0, HOMBRO, -0.8));
        }, cueva = m -> {
            poner(g, suyo);
            a.cueva(c);
            if (cobre[0] == null || cobre[0].isRemoved()) cobre[0] = c.utileria(Atrezo.bloque(m.mundo, moneda, Blocks.COPPER_BLOCK.defaultBlockState(), new Vector3f(-0.35F, 0, -0.05F), new Vector3f(0.7F, 0.7F, 0.1F)));
            m.colocar(SEPULTURERO, s.p(-1.1, DENTRO, 0.2), moneda.add(0, -1.4, 0));
            m.colocar(CAMPANERO, s.p(1.6, DENTRO, 0.6), moneda.add(0, -1.4, 0));
        }, frente = m -> {
            a.quitar(c);
            poner(g, suyo);
            m.colocar(SEPULTURERO, s.p(-1.6, 0, -6.4), suyo);
            m.colocar(CAMPANERO, s.p(1.6, 0, -6.4), suyo);
        };
        Consumer<Marcha> tapado = m -> {
            for (int i = 0; i < 4; i++) if (tapa[i] == null || tapa[i].isRemoved()) {
                double g2 = i * Math.PI / 2 + 0.6;
                tapa[i] = EscenasCuarto.cosa(c, m, s.p(1.6 + Math.cos(g2) * 0.7, DENTRO - 0.05, 0.6 + Math.sin(g2) * 0.7), Registros.MONEDAS.get().de(Direction.NORTH, 2), 1.3F, 1.5F, 1.3F);
            }
        };
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(46).negro(8, 0).con(lejos).alEmpezar(m -> {
            poner(g, suyo);
            g.desnudar(400);
            g.posar(Accion.RENDIDO);
            m.colocar(SEPULTURERO, s.p(-1.8, 0, -5.4), suyo);
            m.colocar(CAMPANERO, s.p(1.8, 0, -5.4), suyo);
            sonarles(m, SoundEvents.WARDEN_HURT, 2, 0.4F);
        }));
        // 1. Cada uno por un ojo
        l.add(Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(cara).alEmpezar(hombros.andThen(m -> g.posar(Accion.NINGUNA))));
        l.add(Paso.toma(26).negro(0, 10).con(cara).alEmpezar(hombros.andThen(m -> {
            los(m, Movimiento.ESQUIVA);
            g.posar(Accion.TAMBALEO);
            sonarles(m, SoundEvents.WARDEN_ROAR, 1.6F, 0.7F);
        })).al(8, m -> {
            m.colocar(SEPULTURERO, s.p(-1.2, HOMBRO, -1.4), s.p(0, HOMBRO, 0));
            m.colocar(CAMPANERO, s.p(1.4, HOMBRO, -1.4), s.p(0, HOMBRO, 0));
            lluvia(m, s, 2);
        }));
        // 2. Al mayor lo entierran
        l.add(Paso.individual(CAMPANERO, Mando.machacar(Boton.ACCION, 16)).negro(10, 0).con(aMontones).alEmpezar(cueva.andThen(tapado).andThen(m -> {
            m.representar(CAMPANERO, Movimiento.LEVANTAR);
            sonarles(m, SoundEvents.CHAIN_FALL, 2, 0.4F);
        })));
        l.add(Paso.toma(22).con(aMontones).alEmpezar(cueva.andThen(m -> {
            for (Display d : tapa) if (d != null) d.discard();
            m.representar(CAMPANERO, Movimiento.EMPUJON);
            Efecto.en(m.mundo, Efecto.Clase.ESCUPIDO, s.p(1.6, DENTRO, 0.6), 160, 1.6F, 0);
            sonarles(m, SoundEvents.CHAIN_BREAK, 2, 0.7F);
        })));
        // 3. El menor engancha la primera
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(alFondo).alEmpezar(cueva.andThen(m -> sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6F, 0.5F))));
        l.add(Paso.toma(34).negro(0, 8).con(alFondo).alEmpezar(cueva.andThen(m -> m.representar(SEPULTURERO, Movimiento.TIRAR))).al(6, m -> {
            sonarles(m, SoundEvents.CHAIN_PLACE, 2, 0.8F);
            Efecto.en(m.mundo, Efecto.Clase.LUZ, moneda, 16);
            Atrezo.mover(cobre[0], new Vector3f(-0.35F, 0.1F, -0.6F), new Quaternionf().rotateZ(0.4F), new Vector3f(0.7F, 0.7F, 0.1F), 10);
        }).al(18, m -> sonarles(m, SoundEvents.WARDEN_ROAR, 2, 0.5F)));
        // 4 y 5. Salen por el pecho, y las manos bajan a buscarlos
        l.add(Paso.individual(CAMPANERO, Mando.pulsar(Boton.SALTO)).negro(6, 0).con(baja).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.ATAQUE_DOBLE);
            lluvia(m, s, 2);
        })));
        l.add(Paso.toma(20).con(baja).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.ATAQUE_DOBLE);
            m.representar(CAMPANERO, Movimiento.ESQUIVA);
        })).al(7, m -> {
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(1.6, 0, -5), 1.6F);
            sonarles(m, SoundEvents.ANVIL_LAND, 2, 0.4F);
        }));
        l.add(Paso.individual(SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(otra).alEmpezar(frente.andThen(m -> g.posar(Accion.ATAQUE))));
        l.add(Paso.toma(22).con(otra).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.ATAQUE_IMPARABLE);
            m.representar(SEPULTURERO, Movimiento.ESQUIVA);
        })).al(7, m -> {
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(-1.6, 0, -5), 1.6F);
            sonarles(m, SoundEvents.ANVIL_LAND, 2, 0.5F);
        }));
        // 6. Los dos de la misma cadena
        l.add(Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).con(tiran).alEmpezar(frente.andThen(m -> {
            g.posar(Accion.DISPUTAR);
            los(m, Movimiento.SUJETAR);
            sonarles(m, SoundEvents.CHAIN_PLACE, 2, 0.5F);
        })));
        Paso cae = Paso.toma(84).con(tiran).alEmpezar(frente.andThen(m -> {
            los(m, Movimiento.TIRAR);
            g.posar(Accion.CAMBIAR);
        })).al(8, m -> {
            Efecto.en(m.mundo, Efecto.Clase.REVENTON, s.p(0, 3.4, -1.4), 4);
            Efecto.en(m.mundo, Efecto.Clase.CAMPANADA, s.p(0, 3, -1.4), 1);
            sonarles(m, SoundEvents.BELL_BLOCK, 3, 0.4F);
            sonarles(m, SoundEvents.GLASS_BREAK, 2, 0.4F);
        }).al(26, m -> {
            g.posar(Accion.RENDIDO);
            sonarles(m, SoundEvents.WARDEN_DEATH, 3, 0.5F);
        });
        for (int t = 14; t <= 72; t += 5) cae.al(t, m -> lluvia(m, s, 4));
        // se deshace desde abajo
        for (int t = 30; t <= 70; t++) {
            double k = Math.pow((t - 30) / 40.0, 1.8);
            cae.al(t, m -> g.setPos(suyo.add(0, -8.5 * k, 0)));
        }
        l.add(cae.al(56, m -> {
            for (int i = 0; i < 7; i++) {
                double q = i * 2.4, r = i == 0 ? 0 : 2.2;
                EscenasCuarto.cosa(c, m, s.p(Math.cos(q) * r, -0.02, Math.sin(q) * r), Registros.MONEDAS.get().de(Direction.from2DDataValue(i & 3), 2), i == 0 ? 4 : 2.6F, i == 0 ? 3 : 1.7F, i == 0 ? 4 : 2.6F);
            }
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, suyo, 3);
            sonarles(m, SoundEvents.GENERIC_EXPLODE.value(), 2, 0.4F);
        }).negro(0, 10));
        // lo que se han llevado
        l.add(Paso.toma(60).negro(12, 0).con(Vista.de(monton)).alEmpezar(m -> {
            a.quitar(c);
            los(m, Movimiento.NINGUNO);
            g.setPos(suyo.add(0, -8.5, 0));
            s.colocar(m, SEPULTURERO, -1.1, -8, -0.2, -10);
            s.colocar(m, CAMPANERO, 1.1, -8, 0.2, -10);
            c.utileria(Atrezo.bloque(m.mundo, s.p(0, 1.05, -8.6), Blocks.COPPER_BLOCK.defaultBlockState(), new Vector3f(-0.13F, 0, -0.02F), new Vector3f(0.26F, 0.26F, 0.04F)));
        }).al(20, m -> sonarles(m, SoundEvents.CHAIN_STEP, 1, 0.8F)).al(44, m -> sonarles(m, SoundEvents.CHAIN_STEP, 0.8F, 1)));
        l.add(toma(aDaniel, 10, "coloso.13.daniel"));
        l.add(toma(aDavid, 10, "coloso.14.david"));
        l.add(toma(palma, 14, "coloso.15.urraca"));
        l.add(toma(aDaniel, 8, "coloso.16.daniel"));
        l.add(toma(aDavid, 14, "coloso.17.david"));
        l.add(toma(dos, 30, "coloso.18.daniel").negro(0, 14));
        return new Escena(FIN, l);
    }
}
