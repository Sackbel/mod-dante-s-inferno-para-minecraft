package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del segundo círculo; los textos, en {@code segundo/textos.txt}. */
final class EscenasSegundo {
    static final String MENCIA = "segundo.mencia", VERDAD = "verdad", BAILE = "baile", SILLA = "segundo.silla";
    private static final BlockParticleOption HARINA = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.WHITE_CONCRETE_POWDER.defaultBlockState());

    private EscenasSegundo() {}

    static void apuntar() {
        Ganchos.escena("segundo.llegada", EscenasSegundo::llegada);
        Ganchos.escena("segundo.farol", EscenasSegundo::farol);
        Ganchos.escena("segundo.caballero", EscenasSegundo::caballero);
        Ganchos.escena(MENCIA, EscenasSegundo::mencia);
        Ganchos.escena(SILLA, EscenasSegundo::silla);
        Ganchos.escena(CierreSegundo.ID, c -> new CierreSegundo(c).escena());
        // «java figura quien sala x z giro»: alguien que ya está ahí, a la vista, cuando llegan a la escena siguiente
        Ganchos.accion("figura", () -> deUnaVez((c, d) -> {
            Vec3 p = c.en(d.get(1), Integer.parseInt(d.get(2)), 0, Integer.parseInt(d.get(3)));
            c.utileria(Compania.vecino(c, Quien.valueOf(d.get(0).toUpperCase(Locale.ROOT)), p, p.add(Vec3.directionFromRotation(0, Integer.parseInt(d.get(4)))), Postura.DE_PIE));
        }));
        // «java bailan sala x z»: Mencía y el suyo dan vueltas por la sala hasta la escena
        Ganchos.accion("bailan", () -> deUnaVez((c, d) -> bailan(c, c.en(d.get(0), Integer.parseInt(d.get(1)), 0, Integer.parseInt(d.get(2))), 1.3)));
        // «java avisa tick frase...»: lo que grita Urraca desde el Farol en una pelea
        Ganchos.accion("avisa", Aviso::new);
    }

    interface Hecho { void hacer(Circulo c, List<String> datos); }

    static Ganchos.Accion deUnaVez(Hecho h) {
        return new Ganchos.Accion() {
            @Override public void empezar(Circulo c, List<String> datos) { h.hacer(c, datos); }
            @Override public boolean tick(Circulo c, List<ServerPlayer> todos) { return true; }
            @Override public boolean alInstante() { return true; }
        };
    }

    private static final class Aviso implements Ganchos.Accion {
        private List<String> datos = List.of();
        private int reloj;
        @Override
        public void empezar(Circulo c, List<String> d) {
            datos = d;
            for (int i = 1; i < d.size(); i++) if (!Lectura.existe(d.get(i))) throw new IllegalArgumentException("no existe el diálogo «" + d.get(i) + "»");
        }
        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            int t = ++reloj - Integer.parseInt(datos.get(0));
            // una por minuto, si la pelea se alarga
            if (t >= 0 && t % 1200 == 0 && t / 1200 + 1 < datos.size()) for (ServerPlayer j : todos) Voces.decir(j, datos.get(t / 1200 + 1));
            return false;
        }
    }

    // --- Ayudas ------------------------------------------------------------------------------------

    /** El que puso el archivo antes de la escena o, si se entra directamente en ella, uno nuevo. */
    static Vecino hallar(Circulo c, Quien quien, Vec3 p, Vec3 mira) {
        for (Vecino v : c.mundo().getEntitiesOfClass(Vecino.class, new AABB(p, p).inflate(6), v -> v.quien() == quien && !v.isRemoved())) return v;
        return c.utileria(Compania.vecino(c, quien, p, mira, Postura.DE_PIE));
    }

    private static void bailan(Circulo c, Vec3 p, double deriva) {
        hallar(c, Quien.MENCIA, p, p.add(1, 0, 0)).bailar(p, 0, deriva);
        hallar(c, Quien.MARIDO, p, p.add(-1, 0, 0)).bailar(p, Math.PI, deriva);
    }

    /** El viento cruza el plano, de lado. */
    private static void sopla(Marcha m, Vec3 p, double prisa) {
        for (Hermano h : DOS) sopla(m, h, p, prisa);
    }

    private static void sopla(Marcha m, Hermano h, Vec3 p, double prisa) {
        var r = m.mundo.random;
        for (int i = 0; i < 4; i++)
            m.mundo.sendParticles(m.jugador(h), ParticleTypes.CLOUD, true, p.x + 4 + r.nextDouble() * 5, p.y + r.nextDouble() * 3.6, p.z + r.nextDouble() * 11 - 5.5, 0, -1, r.nextDouble() * 0.16 - 0.04, 0.1, prisa);
    }

    private static Paso conViento(Paso p, int ticks, int cada, Vec3 donde) {
        for (int t = 1; t < ticks; t += cada) p.al(t, m -> sopla(m, donde, 0.7));
        return p;
    }

    /** Una toma hablada con el viento de fondo. */
    private static Paso ventosa(Plano plano, Vec3 donde, int pausa, String... frases) { return conViento(toma(plano, pausa, frases), Lectura.ticks(frases) + pausa, 3, donde); }

    private static void rafaga(Marcha m) {
        sonarles(m, SoundEvents.ELYTRA_FLYING, 0.5F, 1.3F);
        sonarles(m, SoundEvents.PHANTOM_FLAP, 1, 0.5F);
    }

    // --- 1. La calzada -------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "arribada", 0, -8);
        Vec3 aqui = s.p(0, 0, 0);
        Plano caen = s.entre(-4.6, 1.2, 5.4, 0, 2.4, 0, -3.6, 1.6, 4.4, 0, 1.2, 0), lejos = s.entre(0.4, 2.4, -5, 0, 2.6, 6, 0.2, 3.2, -4.4, 0, 3.6, 12), aDaniel = s.fijo(0.4, 1.65, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.75, 2.1, 1.2, 1.55, 0),
                aElla = s.fijo(0.5, 1.6, 1.1, 0, 1.35, -1.5), dos = s.fijo(0, 2.1, 3.9, 0, 1.3, -0.4);
        Predicate<Memoria> el = d -> d.es("primero.firma", CAMPANERO, Paso.CONTAR), yo = d -> d.es("primero.firma", SEPULTURERO, Paso.CONTAR);
        Vecino[] ella = new Vecino[1];
        return Escena.de("segundo.llegada",
                negro(44).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 6);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 6);
                    los(m, Movimiento.DORMIDO);
                    ella[0] = c.compania().poner(c, Quien.URRACA, s.p(0, 0, -1.5), s.p(0, 0, 6), Postura.DE_PIE);
                    rafaga(m);
                }).al(30, m -> sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.2F, 0.6F)).al(36, m -> sonarles(m, SoundEvents.PLAYER_BIG_FALL, 1.2F, 0.5F)),
                conViento(Paso.toma(80).negro(30, 0).con(Vista.de(caen)), 80, 2, aqui).al(36, m -> m.representar(SEPULTURERO, Movimiento.DESPIERTO)).al(48, m -> m.representar(CAMPANERO, Movimiento.DESPIERTO)),
                ventosa(lejos, aqui, 16, "calzada.1.daniel", "calzada.2.urraca").alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    rafaga(m);
                }),
                ventosa(aDavid, aqui, 8, "calzada.3.david"),
                ventosa(aElla, aqui, 14, "calzada.4.urraca").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, 0, -1.5);
                    s.colocar(m, CAMPANERO, 1.2, 0, 0, -1.5);
                    ella[0].mirar(m.jugador(CAMPANERO));
                }),
                ventosa(dos, aqui, 18, "calzada.5.daniel", "calzada.6.urraca").alEmpezar(m -> ella[0].mirar(m.jugador(SEPULTURERO))),
                // lo que cada uno empezó a decir y no acabó
                toma(aDaniel, 8, "calzada.7.daniel").cuando(el).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0.8);
                    s.colocar(m, CAMPANERO, 1.2, 0, -1.2, 0.8);
                }),
                toma(aDavid, 16, "calzada.8.david").cuando(el),
                toma(aDavid, 8, "calzada.9.david").cuando(yo),
                toma(aDaniel, 16, "calzada.10.daniel").cuando(yo),
                toma(dos, 16, "calzada.11.david", "calzada.12.daniel").cuando(d -> !el.test(d) && !yo.test(d)),
                ventosa(aElla, aqui, 12, "calzada.13.urraca"),
                conViento(Paso.toma(40).negro(0, 12).con(Vista.de(lejos)), 40, 2, aqui).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                    rafaga(m);
                }));
    }

    // --- 2. El Farol -----------------------------------------------------------------------------------

    private static Escena farol(Circulo c) {
        Plato s = new Plato(c, "sacristia", 0, 0);
        Vec3 ella = s.p(1.6, 0, 0.6), luz = s.p(-0.45, 1.15, 0.75);
        Plano todos = s.entre(2.9, 2.3, 4.6, 0.2, 1.1, -0.2, 2.5, 2.1, 4, 0.2, 1.15, -0.1), aElla = s.fijo(-0.6, 1.65, -1.2, 1.6, 1.5, 0.6), manos = s.entre(-0.2, 1.5, -0.8, 1.6, 1.3, 0.6, 0.2, 1.45, -0.5, 1.6, 1.35, 0.6),
                aDaniel = s.fijo(1.1, 1.5, 0.9, -1.1, 1.4, 0.4), aDavid = s.fijo(1.2, 1.65, 0.7, 0.2, 1.55, -1.7), alFarol = s.entre(0.8, 1.6, 2.6, -0.5, 1.2, 0.6, 0.3, 1.45, 1.9, -0.5, 1.2, 0.7);
        BlockPos colgado = BlockPos.containing(s.p(0, 2.2, 4));
        Display[] f = new Display[1];
        return Escena.de("segundo.farol",
                toma(todos, 16, "farol.1.urraca").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0.4, 1.6, 0.6);
                    s.colocar(m, CAMPANERO, 0.2, -1.7, 1.6, 0.6);
                    if (m.mundo.getBlockState(colgado).is(Blocks.SOUL_LANTERN)) m.mundo.setBlock(colgado, Blocks.AIR.defaultBlockState(), 2);
                    c.compania().poner(c, Quien.URRACA, ella, s.p(-1.1, 0, 0.4), Postura.OFRECIENDO).mirar(m.jugador(SEPULTURERO));
                    f[0] = c.utileria(Atrezo.bloque(m.mundo, luz, Blocks.SOUL_LANTERN.defaultBlockState(), new Vector3f(-0.4F, -0.2F, -0.4F), new Vector3f(0.8F)));
                    m.representar(SEPULTURERO, Movimiento.DAR);
                    rafaga(m);
                }),
                toma(aDavid, 8, "farol.2.david"),
                deshilachada(toma(manos, 14, "farol.3.urraca"), Lectura.ticks("farol.3.urraca") + 14, ella),
                toma(aDaniel, 10, "farol.4.daniel").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.DAR)).al(34, m -> m.representar(SEPULTURERO, Movimiento.DAR)),
                deshilachada(toma(aElla, 12, "farol.5.urraca"), Lectura.ticks("farol.5.urraca") + 12, ella),
                toma(aDavid, 6, "farol.6.david"),
                deshilachada(toma(aElla, 10, "farol.7.urraca"), Lectura.ticks("farol.7.urraca") + 10, ella).alEmpezar(m -> c.compania().quien().mirar(m.jugador(CAMPANERO))),
                entra(c, Paso.toma(64).con(Vista.de(todos)), ella, luz),
                toma(alFarol, 24, "farol.8.urraca").al(6, m -> Efecto.en(m.mundo, Efecto.Clase.ANIMAS, luz, 0.5F)),
                toma(aDaniel, 8, "farol.9.daniel"),
                toma(alFarol, 20, "farol.10.urraca").negro(0, 12).al(Lectura.ticks("farol.10.urraca"), m -> {
                    m.representar(SEPULTURERO, Movimiento.DAR);
                    sonarles(m, SoundEvents.LANTERN_PLACE, 1, 0.8F);
                    Efecto.en(m.mundo, Efecto.Clase.LUZ, luz, 2);
                }));
    }

    /** El viento se la va llevando hilo a hilo. */
    private static Paso deshilachada(Paso p, int ticks, Vec3 ella) {
        for (int t = 2; t < ticks; t += 4) p.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL, ella.add(0.3, 1, 0), 2, 0.25, 0.4, 0.03); });
        return p;
    }

    /** Se deshace del todo, y lo que queda de ella cruza hasta el farol. */
    private static Paso entra(Circulo c, Paso p, Vec3 ella, Vec3 luz) {
        p.al(8, m -> {
            sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.9F);
            for (double h = 0.3; h < 1.9; h += 0.4) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, ella.add(0, h, 0), 0.8F);
            c.compania().quitar();
        });
        for (int t = 9; t < 44; t++) {
            double k = (t - 9) / 35.0;
            p.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL_FIRE_FLAME, ella.add(0, 1.1, 0).lerp(luz, k).add(0, Math.sin(k * Math.PI) * 0.7, 0), 5, 0.09, 0.09, 0.01); });
        }
        return p.al(44, m -> {
            Efecto.en(m.mundo, Efecto.Clase.LUZ, luz, 4);
            sonarles(m, SoundEvents.BELL_RESONATE, 1, 1.4F);
            sonarles(m, SoundEvents.LANTERN_PLACE, 1.4F, 0.6F);
        });
    }

    // --- 3. Al otro lado ---------------------------------------------------------------------------------

    private static Escena caballero(Circulo c) {
        Plato s = new Plato(c, "balcon", 0, 6), e = new Plato(c, "mirador", 0, -11);
        Vec3 el = e.p(0, 0, 0);
        Plano espaldas = s.entre(0.4, 2.3, -4.4, 0, 1.8, 12, 0, 2.3, -3.8, 0, 1.8, 12).campo(0.5F), aEl = e.entre(0.9, 1.9, -5.6, 0, 1.3, 0, 0.6, 1.7, -4.2, 0, 1.4, 0), yelmo = e.entre(-0.5, 1.6, -2.7, 0, 1.75, 0, -0.35, 1.65, -2.2, 0, 1.78, 0),
                aDaniel = s.fijo(0.5, 1.55, 1.9, -1, 1.45, 0), aDavid = s.fijo(-0.3, 1.7, 1.9, 1, 1.6, 0), cae = e.entre(6, 1.5, -7, 0, 0.9, -1, 6, 0, -7, 0, -5, -3), cara = s.entre(0, 1.75, 1.7, 1, 1.6, 0, 0.3, 1.72, 1.4, 1, 1.62, 0);
        Vecino[] v = new Vecino[1];
        return Escena.de("segundo.caballero",
                conViento(toma(espaldas, 24, "yelmo.1.daniel"), 60, 3, s.p(0, 0, 4)).negro(12, 0).alEmpezar(m -> {
                    c.luz(Ambiente.HURACAN);
                    s.colocar(m, SEPULTURERO, -1, 0, -1, 9);
                    s.colocar(m, CAMPANERO, 1, 0, 1, 9);
                    v[0] = hallar(c, Quien.CABALLERO, el, el.add(0, 0, -1));
                }),
                Paso.toma(56).con(Vista.de(aEl)).alEmpezar(m -> harina(m, el)).al(20, m -> harina(m, el)).al(40, m -> harina(m, el)),
                toma(aDaniel, 12, "yelmo.2.urraca"),
                // sin una palabra: la espada, despacio, hasta uno de los dos
                Paso.toma(66).con(Vista.de(yelmo)).al(14, m -> {
                    v[0].postura(Postura.SENALANDO);
                    v[0].encarar(m.jugador(CAMPANERO).position());
                    harina(m, el);
                    sonarles(m, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.6F);
                    sonarles(m, SoundEvents.GRINDSTONE_USE, 0.5F, 0.5F);
                }),
                toma(aDaniel, 10, "yelmo.3.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1, 0, 1, 0.6)),
                Paso.toma(46).con(Vista.de(cara)),
                // y se deja caer de espaldas
                Paso.toma(74).con(Vista.de(cae)).alEmpezar(m -> {
                    v[0].encarar(el.add(0, 0, 1));
                    v[0].postura(Postura.DE_PIE);
                }).al(12, m -> {
                    v[0].postura(Postura.CAYENDO);
                    harina(m, el);
                }).al(24, m -> {
                    v[0].andar(0.55, el.add(0, -0.3, -3.4), el.add(0, -34, -6));
                    rafaga(m);
                    harina(m, el);
                }),
                toma(aDaniel, 6, "yelmo.4.daniel"),
                toma(aDavid, 10, "yelmo.5.david"),
                toma(aDaniel, 24, "yelmo.6.daniel").negro(0, 12));
    }

    private static void harina(Marcha m, Vec3 p) { for (Hermano h : DOS) motas(m, h, HARINA, p.add(0, 0.9, 0), 14, 0.3, 0.4, 0); }

    // --- 4. Dos platos -------------------------------------------------------------------------------------

    private static Escena mencia(Circulo c) {
        Plato s = new Plato(c, "comedor", 0, -2);
        Vec3 pista = s.p(0, 0, 0);
        Plano todos = s.entre(5.2, 2.5, -4.6, 0, 1.1, -1, 4.8, 2.3, -4.2, 0, 1.1, -0.9), aEllos = s.entre(2.5, 1.75, -2.9, 0, 1.3, 0, 1.9, 1.7, -3, 0, 1.35, 0), mesa = s.entre(2.6, 2, 3.4, 0.2, 1.1, 5.6, 1.8, 1.9, 3, 0, 1.1, 5.8),
                aDaniel = s.fijo(0.6, 1.5, -1.7, -1, 1.45, -3.6), aDavid = s.fijo(-0.4, 1.6, -1.7, 1, 1.6, -3.6), manos = s.fijo(1.3, 1.5, -1.5, 0, 1.35, 0), dos = s.fijo(0, 1.9, -1.2, 0, 1.4, -3.8);
        Predicate<Memoria> verdad = d -> d.es(MENCIA, VERDAD), baile = d -> d.es(MENCIA, BAILE);
        Vecino[] v = new Vecino[2];
        return Escena.de(MENCIA,
                toma(todos, 20, "platos.1.mencia").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1, -3.6, 0, 0);
                    s.colocar(m, CAMPANERO, 1, -3.6, 0, 0);
                    bailan(c, pista, 0);
                    v[0] = hallar(c, Quien.MENCIA, pista, pista);
                    v[1] = hallar(c, Quien.MARIDO, pista, pista);
                    vals(m, 0);
                }),
                toma(aDaniel, 8, "platos.2.daniel"),
                toma(mesa, 14, "platos.3.mencia").alEmpezar(m -> vals(m, 1)),
                toma(aDaniel, 12, "platos.4.urraca"),
                toma(aEllos, 16, "platos.5.mencia").alEmpezar(m -> vals(m, 2)),
                borrandose(toma(manos, 14, "platos.6.daniel"), Lectura.ticks("platos.6.daniel") + 14, pista),
                // decide el mayor; el pequeño solo puede mirar
                Paso.turno(MENCIA, CAMPANERO, BAILE, texto("segundo.mencia"), new Opcion(VERDAD, texto("segundo.mencia.verdad")), new Opcion(BAILE, texto("segundo.mencia.baile"))).con(Vista.de(aEllos)),
                toma(aDavid, 14, "platos.7.david").cuando(verdad),
                toma(aEllos, 24, "platos.8.mencia").cuando(verdad).alEmpezar(m -> {
                    v[0].bailar(null, 0, 0);
                    v[0].setPos(pista.add(0.45, 0, 0));
                    v[0].encarar(m.jugador(CAMPANERO).position());
                    v[1].bailar(null, 0, 0);
                    v[1].setPos(pista.add(-0.55, 0, 0.2));
                    v[1].encarar(v[0].position());
                    v[1].postura(Postura.OFRECIENDO);
                }),
                toma(s.fijo(0.9, 1.6, -1.9, 0.45, 1.45, 0), 18, "platos.9.mencia").cuando(verdad),
                toma(aDavid, 16, "platos.10.david").cuando(verdad),
                Paso.toma(56).con(Vista.de(todos)).cuando(verdad).al(14, m -> {
                    v[0].discard();
                    for (double h = 0.4; h < 2; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, pista.add(0.45, h, 0), 1);
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 1.2F);
                }),
                toma(aEllos, 16, "platos.11.daniel").cuando(verdad).negro(0, 8).al(20, m -> {
                    v[1].encarar(m.jugador(CAMPANERO).position());
                    sonarles(m, SoundEvents.WANDERING_TRADER_HURT, 1.4F, 0.4F);
                }),
                toma(aDavid, 14, "platos.12.david").cuando(baile),
                toma(aEllos, 16, "platos.13.mencia").cuando(baile).alEmpezar(m -> vals(m, 0)),
                // siguen dando vueltas hasta que ya no están
                Paso.toma(90).con(Vista.de(todos)).cuando(baile).al(6, m -> vals(m, 2)).al(50, m -> {
                    v[0].discard();
                    v[1].discard();
                    for (double h = 0.4; h < 2; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMA_ROTA, pista.add(0, h, 0), 1);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 2, 0.6F);
                    sonarles(m, SoundEvents.PHANTOM_FLAP, 1, 0.4F);
                }),
                toma(dos, 14, "platos.14.daniel").cuando(baile).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1, -3.6, 1, -3.4);
                    s.colocar(m, CAMPANERO, 1, -3.6, 0.4, 0);
                }),
                toma(aDavid, 26, "platos.15.david").cuando(baile).negro(0, 10));
    }

    private static Paso borrandose(Paso p, int ticks, Vec3 donde) {
        for (int t = 2; t < ticks; t += 5) p.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, donde.add(0, 1.3, 0), 6, 0.35, 0.3, 0.02); });
        return p;
    }

    /** Un compás de caja de música. */
    private static void vals(Marcha m, int cual) {
        float[][] n = {{0.8F, 1, 1.2F}, {0.75F, 0.95F, 1.2F}, {0.7F, 0.9F, 1.06F}};
        for (float t : n[cual]) sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, t);
    }

    // --- 5. Una silla en el viento ------------------------------------------------------------------------------

    /** Uno habla con quien solo él ve; el otro, mientras, lo ve hablar con el aire. Las dos pantallas duran lo mismo. */
    private static Escena silla(Circulo c) {
        Plato s = new Plato(c, "rellano_tres", 0, -1);
        Vec3 aqui = s.p(0, 0, 0), alli = s.p(0, 1.6, 4.6);
        Plano aNadie = s.entre(-1, 1.7, -0.6, 0, 2.3, 4.6, -0.7, 1.75, 0.4, 0, 2.4, 4.6), contraEl = s.entre(1.7, 3, 4, 0, 1.4, 0, 1.3, 2.7, 3.4, 0, 1.45, 0), desdeAbajo = s.entre(-2.2, 0.9, 1.6, 0.2, 2.4, 4.6, -1.6, 0.8, 1.9, 0.1, 2.4, 4.6);
        Plano solo = s.entre(1.6, 2, -5.6, 0, 1.5, 0.4, 1.4, 1.9, -4.8, 0, 1.5, 0.6), aDavid = s.fijo(1.6, 1.7, -2.3, 3.2, 1.6, -4.2), suelo = s.entre(-4.4, 4.6, 1.4, 0, 0.3, 2.4, -3.6, 4.2, 1.2, 0, 0.3, 2.6), espalda = s.entre(0.8, 1.7, -2.6, 0, 1.6, 0.6, 0.5, 1.7, -2, 0, 1.6, 0.6),
                juntos = s.fijo(-2.6, 2.1, 1.9, 0, 1.3, -0.4), aEl = s.fijo(0.6, 1.6, 1.5, -0.5, 1.45, 0), aOtro = s.fijo(-0.6, 1.7, 1.3, 0.8, 1.6, -0.4);
        List<Paso> l = new ArrayList<>();
        l.add(conViento(Paso.toma(50).negro(12, 0).con(Vista.de(juntos)), 50, 2, aqui).alEmpezar(m -> {
            c.luz(Ambiente.HURACAN);
            s.colocar(m, SEPULTURERO, 0, 0, 0, 6);
            s.colocar(m, CAMPANERO, 3.2, -4.2, 0, 0);
            rafaga(m);
        }).al(40, m -> {
            // para uno, el viento se calla de golpe
            sonarle(m, SEPULTURERO, SoundEvents.WOODEN_TRAPDOOR_OPEN, 0.9F, 0.8F);
            notario(c, m, SEPULTURERO, alli, 1.6);
        }));
        l.add(privada(aqui, aNadie, solo, List.of("silla.1.notario"), List.of("silla.2.david", "silla.3.urraca")));
        l.add(privada(aqui, contraEl, aDavid, List.of("silla.4.daniel", "silla.5.notario"), List.of("silla.6.david", "silla.7.urraca")));
        l.add(privada(aqui, desdeAbajo, espalda, List.of("silla.8.notario", "silla.9.daniel"), List.of("silla.10.david", "silla.11.nadie")));
        l.add(privada(aqui, aNadie, suelo, List.of("silla.12.notario", "silla.13.daniel"), List.of("silla.14.david")));
        l.add(privada(aqui, desdeAbajo, solo, List.of("silla.15.notario"), List.of("silla.16.david")));
        // vuelve todo el viento de una vez, y hay que agarrarse
        l.add(conViento(Paso.toma(24).con(Vista.de(juntos)), 24, 1, aqui).alEmpezar(m -> {
            c.mundo().getEntitiesOfClass(Vecino.class, new AABB(alli, alli).inflate(3), v -> v.quien() == Quien.NADIE).forEach(Vecino::discard);
            c.mundo().getEntitiesOfClass(Display.class, new AABB(alli, alli).inflate(4)).forEach(Display::discard);
            s.colocar(m, SEPULTURERO, -0.5, 0, 0.8, -0.4);
            s.colocar(m, CAMPANERO, 0.8, -0.4, -0.5, 0);
            rafaga(m);
            Efecto.en(m.mundo, Efecto.Clase.PISOTON, aqui, 1);
        }));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 30)).libre().con(Vista.de(juntos)).alEmpezar(m -> los(m, Movimiento.SUJETAR)));
        l.add(toma(aOtro, 12, "silla.17.david"));
        l.add(Paso.contar(SILLA, Map.of(SEPULTURERO, new Duda(texto("segundo.silla"), List.of(new Opcion(Paso.CONTAR, texto("segundo.silla.si")), new Opcion(Paso.CALLAR, texto("segundo.silla.no")), new Opcion(Paso.MENTIR, texto("segundo.silla.miente")))))).con(Vista.de(juntos)));
        String[][] dice = {{"silla.18.daniel", "silla.19.david"}, {"silla.21.daniel", "silla.22.david"}, {"silla.23.daniel", "silla.24.david"}};
        String[] que = {Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
        for (int i = 0; i < 3; i++) {
            String q = que[i];
            l.add(toma(aEl, 10, dice[i][0]).cuando(d -> d.es(SILLA, SEPULTURERO, q)));
            // a uno le contesta demasiado deprisa
            l.add(toma(aOtro, i == 0 ? 0 : 22, dice[i][1]).cuando(d -> d.es(SILLA, SEPULTURERO, q)));
        }
        l.add(toma(aEl, 24, "silla.20.daniel").cuando(d -> d.es(SILLA, SEPULTURERO, Paso.CONTAR)));
        l.add(conViento(Paso.toma(30).negro(0, 14).con(Vista.de(juntos)), 30, 2, aqui));
        return new Escena(SILLA, l);
    }

    private static Paso privada(Vec3 aqui, Plano suyo, Plano otro, List<String> suyas, List<String> otras) {
        String[] a = suyas.toArray(String[]::new), b = otras.toArray(String[]::new);
        int t = Math.max(Lectura.ticks(a), Lectura.ticks(b)) + 16;
        Paso p = Paso.toma(t).con(en(Vista.de(suyo), 8, a), en(Vista.de(otro), 8, b));
        for (int k = 1; k < t; k += 2) p.al(k, m -> sopla(m, CAMPANERO, aqui, 0.8));
        for (int k = 20; k < t; k += 60) p.al(k, m -> sonarle(m, CAMPANERO, SoundEvents.PHANTOM_FLAP, 0.8F, 0.5F));
        return p;
    }

    /** Sentado a esa altura sobre el suelo: a él solo lo ve uno. La sombra, demasiado grande, sí cae en el suelo de los dos. */
    static void notario(Circulo c, Marcha m, Hermano quien, Vec3 p, double alto) {
        c.utileria(Compania.vecino(c, Quien.NADIE, p, p.add(0, 0, -1), Postura.SENTADO)).soloPara(m.jugador(quien)).mirar(m.jugador(quien));
        for (int i = 0; i < 6; i++) {
            Display ala = c.utileria(Atrezo.bloque(m.mundo, new Vec3(p.x, p.y - alto + 0.005 + i * 0.002, p.z - 1), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
            Quaternionf r = new Quaternionf().rotateY((float) Math.toRadians(i < 3 ? 28 + i * 30 : -28 - (i - 3) * 30));
            Atrezo.mover(ala, r.transform(new Vector3f(-0.18F, 0, 0)), r, new Vector3f(0.36F, 0.002F, 2.8F - i % 3 * 0.4F), 60);
        }
    }
}
