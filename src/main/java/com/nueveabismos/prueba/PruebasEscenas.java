package com.nueveabismos.prueba;

import static com.nueveabismos.escena.Paso.Boton.ACCION;
import static com.nueveabismos.escena.Paso.Boton.GOLPE;
import static com.nueveabismos.escena.Paso.Boton.GUARDIA;
import static com.nueveabismos.escena.Paso.Boton.SALTO;
import static com.nueveabismos.prueba.EscenaPrueba.c;
import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Escena.Final;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Progreso;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Escenas, botones y decisiones. El tiempo de cada escena se adelanta a mano, así que cada prueba acaba en un instante. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasEscenas {
    /** Hasta entonces, quien acaba de entrar no recibe daño. */
    private static final int LISTO = 65;

    private PruebasEscenas() {}

    /** Los dos hermanos, una partida vacía y lo que va acabando. */
    private static final class Mesa {
        final GameTestHelper prueba;
        final ServerPlayer el, otro;
        Progreso progreso = new Progreso();
        Dificultad dificultad = Dificultad.DESCENSO;
        final List<Final> finales = new ArrayList<>();
        boolean calla;

        Mesa(GameTestHelper prueba) {
            this.prueba = prueba;
            el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5);
            otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        }

        List<ServerPlayer> todos() { return List.of(el, otro); }

        void empezar(Paso... pasos) { empezar(0, Escena.de("mesa", pasos)); }

        void empezar(int desde, Escena e) {
            prueba.assertTrue(Escenas.iniciar(e, desde, todos(), progreso, dificultad, finales::add), "empieza");
        }

        void pasar(int ticks) {
            for (int i = 0; i < ticks; i++) {
                Escenas.latido(el);
                if (!calla) Escenas.latido(otro);
                Escenas.tick();
            }
        }

        int numero() { return Escenas.marcha().numero(); }
        void abajo(ServerPlayer j, Boton b) { Escenas.pulsar(j, numero(), b, true); }
        void arriba(ServerPlayer j, Boton b) { if (Escenas.activa()) Escenas.pulsar(j, numero(), b, false); }

        void toque(ServerPlayer j, Boton b) {
            int n = numero();
            Escenas.pulsar(j, n, b, true);
            Escenas.pulsar(j, n, b, false);
        }

        void votar(ServerPlayer j, int opcion) { Escenas.votar(j, numero(), opcion); }

        /** Lo último que ha pasado, o null si la escena sigue. */
        Final ultimo() { return Escenas.activa() || finales.isEmpty() ? null : finales.get(finales.size() - 1); }

        void acaba(Final f, String que) { prueba.assertValueEqual(ultimo(), f, que); }

        void curar() { for (ServerPlayer j : todos()) j.setHealth(j.getMaxHealth()); }
    }

    private static void mesa(GameTestHelper prueba, Consumer<Mesa> que) {
        Mesa m = new Mesa(prueba);
        prueba.runAfterDelay(LISTO, () -> {
            try {
                que.accept(m);
            } finally { Escenas.cortar(); }
            fin(prueba, m.el, m.otro);
        });
    }

    // --- Empezar ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "escena1", timeoutTicks = 200)
    public static void losDosPulsanParaEmpezar(GameTestHelper prueba) {
        mesa(prueba, m -> {
            Vec3 sitio = m.el.position();
            Cita cita = Cita.en(sitio, () -> Escena.de("mesa", Paso.toma(10)), () -> m.finales.add(Final.COMPLETA));
            Runnable tick = () -> cita.tick(m.todos(), m.progreso, m.dificultad);
            cita.tick(List.of(m.el), m.progreso, m.dificultad);
            prueba.assertFalse(cita.estaAbierta(), "a solas no hay aviso");
            tick.run();
            prueba.assertTrue(cita.estaAbierta(), "con los dos, sí");
            Escenas.pulsar(m.el, PaquetesEscena.Pulsa.CITA, ACCION, true);
            tick.run();
            prueba.assertFalse(Escenas.activa(), "con uno no basta");
            // el que se aleja deja de estar listo
            m.el.setPos(sitio.add(Cita.RADIO + 2, 0, 0));
            tick.run();
            Escenas.pulsar(m.otro, PaquetesEscena.Pulsa.CITA, ACCION, true);
            m.el.setPos(sitio);
            tick.run();
            prueba.assertFalse(Escenas.activa(), "tiene que volver a pulsar");
            Escenas.pulsar(m.el, PaquetesEscena.Pulsa.CITA, ACCION, true);
            tick.run();
            prueba.assertTrue(Escenas.activa() && Escenas.en(m.el) && Escenas.en(m.otro) && !cita.estaAbierta(), "los dos empiezan a la vez");
            m.pasar(10);
            prueba.assertTrue(cita.acabada() && m.finales.size() == 1 && m.progreso.vista("mesa"), "acaba una vez y queda vista");
        });
    }

    @GameTest(template = "vacio", batch = "escena2", timeoutTicks = 200)
    public static void conUnHermanoCaidoNoEmpieza(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.otro.hurt(m.otro.damageSources().generic(), 100);
            prueba.assertTrue(Caidos.caido(m.otro), "ha caído");
            prueba.assertFalse(Escenas.iniciar(Escena.de("mesa", Paso.toma(5)), 0, m.todos(), m.progreso, m.dificultad, m.finales::add), "no empieza");
            Caidos.ponerEnPie(m.otro);
        });
    }

    @GameTest(template = "vacio", batch = "escena3", timeoutTicks = 200)
    public static void enLaEscenaNadieHiereYLosEnemigosEsperan(GameTestHelper prueba) {
        EnemigoAbismo e = prueba.spawn(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 4.5));
        mesa(prueba, m -> {
            e.iniciar(Accion.ATAQUE);
            m.curar();
            m.empezar(Paso.toma(10));
            prueba.assertTrue(e.isNoAi() && e.accion() == Accion.NINGUNA, "deja el golpe a medias");
            m.el.hurt(e.damageSources().mobAttack(e), 5);
            m.el.hurt(e.damageSources().generic(), 5);
            prueba.assertValueEqual(m.el.getHealth(), m.el.getMaxHealth(), "nada hiere");
            m.pasar(10);
            m.acaba(Final.COMPLETA, "acaba sola");
            prueba.assertFalse(e.isNoAi(), "y vuelve a pelear");
            e.discard();
        });
    }

    // --- Botones ---------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "escena4", timeoutTicks = 200)
    public static void aLaVezTieneMargenYFallarHaceDano(GameTestHelper prueba) {
        mesa(prueba, m -> {
            Paso p = Paso.aLaVez(Mando.pulsar(ACCION));
            m.empezar(p);
            m.pasar(5);
            m.toque(m.el, ACCION);
            m.pasar(Marcha.MARGEN);
            m.toque(m.otro, ACCION);
            m.pasar(1);
            m.acaba(Final.COMPLETA, "dentro del margen");
            m.curar();
            m.empezar(p);
            m.toque(m.el, ACCION);
            m.pasar(Marcha.MARGEN + 6);
            prueba.assertValueEqual(m.el.getMaxHealth() - m.el.getHealth(), Marcha.DANO_FALLO, "hiere a uno");
            prueba.assertValueEqual(m.otro.getMaxHealth() - m.otro.getHealth(), Marcha.DANO_FALLO, "y al otro, una sola vez");
            m.pasar(Marcha.VER_FALLO);
            m.acaba(Final.FALLADA, "fuera del margen");
            m.curar();
            m.empezar(p);
            m.pasar(Paso.VENTANA);
            prueba.assertTrue(Escenas.activa() && m.el.getHealth() == m.el.getMaxHealth(), "aún hay tiempo");
            m.pasar(5 + Marcha.VER_FALLO);
            m.acaba(Final.FALLADA, "nadie pulsa");
        });
    }

    @GameTest(template = "vacio", batch = "escena5", timeoutTicks = 200)
    public static void elIndividualSoloLoRespondeSuDueno(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.empezar(Paso.individual(Hermano.CAMPANERO, Mando.pulsar(SALTO)), Paso.cadaUno(Mando.pulsar(GUARDIA), Mando.pulsar(GOLPE)));
            m.toque(m.el, SALTO);
            m.toque(m.otro, GOLPE);
            m.pasar(3);
            prueba.assertValueEqual(Escenas.marcha().indice(), 0, "ni el otro hermano ni otro botón cuentan");
            int viejo = m.numero();
            m.toque(m.otro, SALTO);
            m.pasar(1);
            prueba.assertValueEqual(Escenas.marcha().indice(), 1, "él sí");
            Escenas.pulsar(m.otro, viejo, GOLPE, true);
            m.toque(m.el, GUARDIA);
            m.pasar(20);
            prueba.assertTrue(Escenas.activa(), "una pulsación atrasada no vale, y cada uno lleva su tiempo");
            m.toque(m.otro, GOLPE);
            m.pasar(1);
            m.acaba(Final.COMPLETA, "cada uno el suyo");
        });
    }

    @GameTest(template = "vacio", batch = "escena6", timeoutTicks = 200)
    public static void losBotonesSiguenLaDificultad(GameTestHelper prueba) {
        mesa(prueba, m -> {
            int antesVeces = 0, antesSujetar = 0, antesVentana = 1000;
            for (Dificultad d : Dificultad.values()) {
                m.dificultad = d;
                m.curar();
                m.empezar(Paso.aLaVez(Mando.machacar(ACCION, 20)), Paso.individual(Hermano.SEPULTURERO, Mando.mantener(GOLPE, 30)),
                        Paso.individual(Hermano.CAMPANERO, Mando.pulsar(SALTO)));
                int veces = Escenas.marcha().meta(Mando.machacar(ACCION, 20));
                prueba.assertTrue(veces > antesVeces, "hay que machacar más en " + d);
                prueba.assertTrue(veces * 20F / Escenas.marcha().ventana() <= 6.01F, "y sigue siendo posible: " + veces);
                antesVeces = veces;
                for (int i = 0; i < veces - 1; i++) for (ServerPlayer j : m.todos()) m.toque(j, ACCION);
                m.pasar(2);
                prueba.assertValueEqual(Escenas.marcha().indice(), 0, "falta una");
                for (ServerPlayer j : m.todos()) m.toque(j, ACCION);
                m.pasar(1);
                int sujetar = Escenas.marcha().meta(Mando.mantener(GOLPE, 30));
                prueba.assertTrue(sujetar > antesSujetar && Escenas.marcha().ventana() >= sujetar + 20, "mantener más, pero siempre cabe");
                antesSujetar = sujetar;
                m.abajo(m.el, GOLPE);
                m.pasar(15);
                m.arriba(m.el, GOLPE);
                m.abajo(m.el, GOLPE);
                m.pasar(sujetar - 1);
                prueba.assertValueEqual(Escenas.marcha().indice(), 1, "soltar antes de tiempo lo vacía");
                m.pasar(1);
                prueba.assertValueEqual(Escenas.marcha().indice(), 2, "superado");
                prueba.assertTrue(Escenas.marcha().ventana() < antesVentana && Escenas.marcha().ventana() >= 20, "menos tiempo para responder en " + d);
                antesVentana = Escenas.marcha().ventana();
                m.pasar(antesVentana + 5);
                float dano = m.el.getMaxHealth() - m.el.getHealth();
                prueba.assertTrue(Math.abs(dano - Marcha.DANO_FALLO * d.dano) < 0.01F && !Caidos.caido(m.el), "daño del fallo en " + d + ": " + dano);
                m.pasar(Marcha.VER_FALLO);
                m.acaba(Final.FALLADA, "sin responder");
            }
        });
    }

    @GameTest(template = "vacio", batch = "escena7", timeoutTicks = 200)
    public static void mantenerLosDosYSinLimite(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.empezar(Paso.aLaVez(Mando.mantener(ACCION, 20)).libre());
            m.abajo(m.el, ACCION);
            m.pasar(400);
            prueba.assertTrue(Escenas.activa() && m.el.getHealth() == m.el.getMaxHealth(), "uno solo no puede, pero tampoco falla");
            m.abajo(m.otro, ACCION);
            m.pasar(20);
            m.acaba(Final.COMPLETA, "los dos, sí");
        });
    }

    @GameTest(template = "vacio", batch = "escena8", timeoutTicks = 200)
    public static void enElCruzadoCadaUnoVeElBotonDelOtro(GameTestHelper prueba) {
        mesa(prueba, m -> {
            Paso p = Paso.cadaUno(Mando.pulsar(GUARDIA), Mando.pulsar(SALTO)).cruzado();
            m.empezar(p);
            PaquetesEscena.Cuadro suyo = copia(prueba, Escenas.marcha().cuadro(Hermano.SEPULTURERO));
            for (PaquetesEscena.Tecla k : suyo.teclas()) {
                prueba.assertValueEqual(k.oculto(), k.tuyo(), "el propio va oculto");
                prueba.assertTrue(k.tuyo() ? k.boton() != GUARDIA : k.boton() == SALTO, "y no viaja en el mensaje");
            }
            m.toque(m.el, GUARDIA);
            m.toque(m.otro, SALTO);
            m.pasar(1);
            m.acaba(Final.COMPLETA, "acertado");
            m.empezar(p);
            m.toque(m.el, GOLPE);
            m.pasar(Marcha.VER_FALLO);
            m.acaba(Final.FALLADA, "probar al azar es fallar");
        });
    }

    @GameTest(template = "vacio", batch = "escena9", timeoutTicks = 200)
    public static void quienIbaMalheridoCaeYSeLePuedeLevantar(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.el.setHealth(3);
            m.empezar(Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(ACCION)));
            m.pasar(Paso.VENTANA + 5 + Marcha.VER_FALLO);
            m.acaba(Final.FALLADA, "falla");
            prueba.assertTrue(Caidos.caido(m.el) && !Caidos.caido(m.otro), "cae solo quien iba mal");
            Caidos.ponerEnPie(m.el);
        });
    }

    // --- Jefes -----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "escena10", timeoutTicks = 300)
    public static void siFallanHayQueVolverABajarleVidaAlJefe(GameTestHelper prueba) {
        EnemigoAbismo jefe = prueba.spawn(Registros.LAPIDARIO.get(), new Vec3(2.5, 2, 4));
        jefe.setNoAi(true);
        mesa(prueba, m -> {
            boolean[] vencido = {false};
            float tope = jefe.getMaxHealth(), limite = tope * 0.25F;
            Escena e = Escena.de("mesa.jefe", Paso.toma(5), Paso.aLaVez(Mando.pulsar(ACCION)), Paso.toma(5), Paso.individual(Hermano.CAMPANERO, Mando.pulsar(GOLPE)));
            Cita cita = Cita.jefe(jefe, 0.25F, () -> e, () -> {
                vencido[0] = true;
                jefe.vencer(m.el);
            });
            Runnable tick = () -> cita.tick(m.todos(), m.progreso, m.dificultad);
            Runnable pulsan = () -> { for (ServerPlayer j : m.todos()) Escenas.pulsar(j, PaquetesEscena.Pulsa.CITA, ACCION, true); };
            tick.run();
            prueba.assertFalse(cita.estaAbierta(), "con vida no hay aviso");
            jefe.hurt(m.el.damageSources().playerAttack(m.el), tope * 5);
            prueba.assertTrue(jefe.isAlive() && jefe.getHealth() == limite, "no muere antes de la escena: " + jefe.getHealth());
            tick.run();
            prueba.assertTrue(cita.estaAbierta() && jefe.accion() == Accion.RENDIDO, "se rinde y sale el aviso");
            pulsan.run();
            tick.run();
            m.pasar(5);
            for (ServerPlayer j : m.todos()) m.toque(j, ACCION);
            m.pasar(1 + 5 + Paso.VENTANA + 5 + Marcha.VER_FALLO);
            prueba.assertFalse(Escenas.activa(), "ha fallado el segundo botón");
            prueba.assertTrue(Math.abs(jefe.getHealth() - limite - tope * 0.08F) < 0.01F, "recupera un 8 %: " + jefe.getHealth());
            for (int i = 0; i < 60; i++) tick.run();
            prueba.assertTrue(!cita.estaAbierta() && jefe.accion() == Accion.NINGUNA, "sin quitársela no vuelve el aviso");
            jefe.invulnerableTime = 0;
            jefe.hurt(m.el.damageSources().playerAttack(m.el), tope);
            tick.run();
            prueba.assertTrue(cita.estaAbierta(), "al bajársela, reaparece");
            m.curar();
            pulsan.run();
            tick.run();
            prueba.assertValueEqual(Escenas.marcha().indice(), 2, "sigue tras el último botón superado");
            m.pasar(5);
            int almas = Almas.de(m.el), suyas = Almas.de(m.otro);
            m.toque(m.otro, GOLPE);
            m.pasar(1);
            prueba.assertTrue(vencido[0] && !jefe.isAlive() && cita.acabada(), "cae");
            prueba.assertTrue(Almas.de(m.el) - almas == jefe.almas() && Almas.de(m.otro) - suyas == jefe.almas(), "con almas para los dos");
            jefe.discard();
        });
    }

    // --- Decisiones ------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "escena11", timeoutTicks = 200)
    public static void lasDecisionesSeGuardanYNoSeRepiten(GameTestHelper prueba) {
        mesa(prueba, m -> {
            Escena e = new Escena("mesa.feria", EscenaPrueba.decisiones(m.el.position()));
            m.empezar(0, e);
            m.votar(m.el, 0);
            m.votar(m.otro, 1);
            m.pasar(50);
            prueba.assertValueEqual(Escenas.marcha().indice(), 0, "sin acuerdo se sigue hablando");
            m.votar(m.otro, 0);
            m.pasar(2 + Marcha.VER_ACUERDO);
            prueba.assertValueEqual(Escenas.marcha().indice(), 1, "de acuerdo");
            m.votar(m.el, 1);
            m.votar(m.el, 0);
            m.votar(m.otro, 0);
            m.pasar(2 + Marcha.VER_ELECCION);
            prueba.assertValueEqual(Escenas.marcha().indice(), 2, "el secreto se cierra con los dos");
            m.votar(m.el, 0);
            m.votar(m.otro, 7);
            m.pasar(5);
            prueba.assertValueEqual(Escenas.marcha().indice(), 2, "quien no tiene nada que contar no vota");
            m.votar(m.otro, 2);
            m.pasar(2 + Marcha.VER_ACUERDO);
            m.votar(m.otro, 0);
            prueba.assertTrue(m.progreso.decision("prueba.plan") == null, "nada se guarda hasta el final");
            m.pasar(Paso.DECIDIR + 10 + Marcha.VER_ELECCION);
            prueba.assertValueEqual(Escenas.marcha().indice(), 4, "se acabó el turno; la escena sigue por la noria");
            m.pasar(50);
            prueba.assertValueEqual(Escenas.marcha().indice(), 6, "se salta el desacuerdo y sale la mentira");
            m.pasar(90);
            m.acaba(Final.COMPLETA, "fin");
            Progreso p = Progreso.leer(m.progreso.save(new CompoundTag(), prueba.getLevel().registryAccess()));
            prueba.assertTrue(p.es("prueba.plan", "noria") && p.es("prueba.paga", "no") && p.es("prueba.visto", Hermano.CAMPANERO, Paso.MENTIR)
                    && p.decision("prueba.visto", Hermano.SEPULTURERO) == null, "ida y vuelta al disco");
            prueba.assertTrue(p.es("prueba.premio", Hermano.SEPULTURERO, "globo") && p.es("prueba.premio", Hermano.CAMPANERO, "peluche"), "el secreto no se cambia");
            prueba.assertTrue(p.vinculo() == 50 + 3 - 4 - 3 && p.vista("mesa.feria"), "y lo demás: " + p.vinculo());
            m.empezar(0, e);
            prueba.assertValueEqual(Escenas.marcha().indice(), 4, "lo decidido no se vuelve a preguntar");
        });
    }

    @GameTest(template = "vacio", batch = "escena12", timeoutTicks = 200)
    public static void sinAcuerdoOcurreLaTerceraOpcion(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.empezar(Paso.acuerdo("a", c("?"), EscenaPrueba.NORIA, EscenaPrueba.CHURROS), Paso.acuerdo("b", c("?"), EscenaPrueba.NORIA, EscenaPrueba.CHURROS));
            m.votar(m.el, 0);
            m.votar(m.otro, 1);
            m.pasar(Paso.DECIDIR + 5 + Marcha.VER_ELECCION);
            m.votar(m.el, 0);
            m.pasar(Paso.DECIDIR + 5 + Marcha.VER_ELECCION);
            m.acaba(Final.COMPLETA, "fin");
            prueba.assertTrue(m.progreso.es("a", Paso.DESACUERDO) && m.progreso.es("b", Paso.DESACUERDO), "ni con opciones distintas ni con uno callado");
        });
    }

    // --- Lo que ve cada uno ------------------------------------------------------------------

    private static byte[] bytes(GameTestHelper prueba, PaquetesEscena.Cuadro p) {
        var b = new RegistryFriendlyByteBuf(Unpooled.buffer(), prueba.getLevel().registryAccess());
        PaquetesEscena.Cuadro.CODEC.encode(b, p);
        byte[] r = new byte[b.readableBytes()];
        b.readBytes(r);
        return r;
    }

    private static PaquetesEscena.Cuadro copia(GameTestHelper prueba, PaquetesEscena.Cuadro p) {
        return PaquetesEscena.Cuadro.CODEC.decode(new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes(prueba, p)), prueba.getLevel().registryAccess()));
    }

    @GameTest(template = "vacio", batch = "escena13", timeoutTicks = 200)
    public static void loPrivadoSoloViajaASuPantalla(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.empezar(Paso.toma(30).con(Vista.VACIA.dice(0, 20, c("CABRA"), c("PARAUNO")).imagen(NueveAbismos.id("una")), Vista.VACIA.dice(0, 20, c("CABRA"), c("PARAOTRO"))),
                    EscenaPrueba.decisiones(m.el.position()).get(2));
            for (int i = 0; i < 2; i++) {
                PaquetesEscena.Cuadro uno = Escenas.marcha().cuadro(Hermano.SEPULTURERO), otro = Escenas.marcha().cuadro(Hermano.CAMPANERO);
                String a = new String(bytes(prueba, uno), StandardCharsets.UTF_8), b = new String(bytes(prueba, otro), StandardCharsets.UTF_8);
                prueba.assertValueEqual(copia(prueba, uno), uno, "ida y vuelta por la red");
                prueba.assertValueEqual(copia(prueba, otro), otro, "ida y vuelta por la red");
                prueba.assertValueEqual(uno.ticks(), otro.ticks(), "duran lo mismo");
                if (i == 0) prueba.assertTrue(a.contains("PARAUNO") && !a.contains("PARAOTRO") && b.contains("PARAOTRO") && !b.contains("PARAUNO") && !b.contains("una"), "cada uno lo suyo");
                else prueba.assertTrue(uno.duda().isEmpty() && !a.contains("entrada") && b.contains("entrada"), "ni la pregunta");
                m.pasar(30);
            }
        });
    }

    // --- Cortes ----------------------------------------------------------------------------

    @GameTest(template = "vacio", batch = "escena14", timeoutTicks = 200)
    public static void siUnoSeVaEnCualquierPasoNoQuedaNadaAMedias(GameTestHelper prueba) {
        EnemigoAbismo e = prueba.spawn(Registros.OLVIDADO.get(), new Vec3(2.5, 2, 4.5));
        mesa(prueba, m -> {
            Escena toda = EscenaPrueba.toda(m.el.position());
            for (int i = 0; i < toda.pasos().size(); i++) {
                m.empezar(i, toda);
                m.pasar(4);
                if (Escenas.marcha().cuadro(Hermano.SEPULTURERO).duda().isPresent()) m.votar(m.el, 0);
                // es lo que hace el juego en cuanto alguien se desconecta
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(m.otro));
                m.acaba(Final.CORTADA, "se corta en el paso " + i);
                prueba.assertTrue(!Escenas.en(m.el) && !e.isNoAi(), "el que queda recupera el control");
            }
            prueba.assertTrue(m.progreso.decision("prueba.plan") == null && !m.progreso.vista("prueba.toda") && m.progreso.vinculo() == 50, "sin decisiones a medias");
            e.discard();
        });
    }

    @GameTest(template = "vacio", batch = "escena15", timeoutTicks = 200)
    public static void unTironDeLaRedNoHaceFallar(GameTestHelper prueba) {
        mesa(prueba, m -> {
            m.empezar(Paso.toma(3), Paso.individual(Hermano.CAMPANERO, Mando.machacar(ACCION, 10)));
            m.pasar(4);
            m.toque(m.otro, ACCION);
            m.calla = true;
            m.pasar(Marcha.SILENCIO + 300);
            prueba.assertTrue(Escenas.activa() && Escenas.marcha().pausada() && m.otro.getHealth() == m.otro.getMaxHealth(), "se le espera");
            m.calla = false;
            m.pasar(2);
            prueba.assertTrue(!Escenas.marcha().pausada() && Escenas.marcha().indice() == 1, "y sigue en el mismo paso");
            for (int i = 0; i < 10; i++) m.toque(m.otro, ACCION);
            m.pasar(1);
            m.acaba(Final.COMPLETA, "con todo su tiempo");
            // un tirón corto, justo cuando se acababa el tiempo: la pulsación llega tarde, pero vale empezar otra vez
            m.empezar(Paso.aLaVez(Mando.pulsar(ACCION)));
            m.pasar(20);
            m.calla = true;
            m.toque(m.el, ACCION);
            m.pasar(Marcha.SILENCIO + 1);
            prueba.assertTrue(Escenas.marcha().pausada() && m.el.getHealth() == m.el.getMaxHealth(), "no se falla por la red");
        });
    }

    @GameTest(template = "vacio", batch = "escena16", timeoutTicks = 200)
    public static void loYaVistoSeSaltaEntreLosDos(GameTestHelper prueba) {
        mesa(prueba, m -> {
            Escena e = Escena.de("mesa.larga", Paso.toma(200), Paso.toma(200), Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(ACCION)), Paso.toma(30));
            m.empezar(0, e);
            for (ServerPlayer j : m.todos()) m.abajo(j, ACCION);
            m.pasar(60);
            prueba.assertValueEqual(Escenas.marcha().indice(), 0, "la primera vez no se salta");
            m.pasar(341);
            m.toque(m.el, ACCION);
            m.pasar(31);
            m.acaba(Final.COMPLETA, "vista entera");
            m.empezar(0, e);
            m.abajo(m.el, ACCION);
            m.pasar(60);
            prueba.assertValueEqual(Escenas.marcha().indice(), 0, "uno solo no puede saltarla");
            m.abajo(m.otro, ACCION);
            m.pasar(Marcha.MANTENER_SALTAR);
            prueba.assertValueEqual(Escenas.marcha().indice(), 2, "los dos, hasta el siguiente botón");
        });
    }
}
