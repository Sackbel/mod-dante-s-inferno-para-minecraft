package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.circulo.Automata;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Mapa;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** «Saltar al siguiente punto de control»: saca de cualquier atasco y no se pierde nada de la historia. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasSaltos {
    private static final int LISTO = 65, TOPE = 400_000, POR_ZONA = 60_000;

    private PruebasSaltos() {}

    /** Un círculo entero, saltando siempre o cada tanto, que lleva la cuenta de lo visto y lo oído. */
    private static final class Viaje {
        final GameTestHelper prueba;
        final List<ServerPlayer> dos;
        final String id;
        final Progreso p;
        final Circulo c;
        final Automata a;
        final Random azar;
        final Set<String> visto = new LinkedHashSet<>(), oido = new LinkedHashSet<>();
        int saltos, reloj, hasta, jugadas;

        Viaje(GameTestHelper prueba, List<ServerPlayer> dos, int nivel, Random azar, int voto) {
            this.prueba = prueba;
            this.dos = dos;
            this.azar = azar;
            id = Circulos.nombre(nivel);
            CompoundTag t = new CompoundTag();
            t.putInt("nivel", nivel);
            t.putInt("zona", 0);
            p = Progreso.leer(t);
            c = new Circulo(prueba.getLevel(), new BlockPos(60_000 + nivel * 1000, 0, 0), p, () -> dos, Circulos.obra(id));
            c.construir();
            Partida.usar(c);
            colocar();
            a = new Automata(c, dos);
            a.deDaniel = a.deDavid = voto;
        }

        String donde() { return id + ", zona " + p.zona() + ", salto " + saltos + ": "; }

        void colocar() {
            for (ServerPlayer j : dos) {
                Vec3 v = Automata.punto(c, j);
                j.moveTo(v.x, v.y, v.z, 0, 0);
                j.setOnGround(true);
            }
        }

        void saltar() {
            Mapa.Salto s = c.saltar(dos);
            saltos++;
            prueba.assertTrue(s == Mapa.Salto.LLEVAR, donde() + "se avanza, y sale " + s);
            prueba.assertTrue(!c.peleando() && c.enemigos().isEmpty(), donde() + "no queda pelea a medias");
            colocar();
            ServerLevel m = prueba.getLevel();
            for (ServerPlayer j : dos) {
                BlockPos q = j.blockPosition();
                prueba.assertFalse(m.getBlockState(q.below()).getCollisionShape(m, q.below()).isEmpty(), donde() + "hay suelo en " + q.subtract(c.origen()));
                prueba.assertTrue(m.getBlockState(q).getCollisionShape(m, q).isEmpty() && m.getBlockState(q.above()).getCollisionShape(m, q.above()).isEmpty(), donde() + "se cabe en " + q.subtract(c.origen()));
            }
            Vec3 cita = Automata.cita(c);
            if (cita != null) for (ServerPlayer j : dos) prueba.assertTrue(j.position().distanceTo(cita) < 2.5, donde() + "junto a la escena, a " + j.position().distanceTo(cita));
        }

        void escena() {
            visto.add(Escenas.marcha().escena.id());
            int n = Escenas.marcha().numero();
            jugadas++;
            for (ServerPlayer j : dos) {
                Escenas.latido(j);
                Escenas.votar(j, n, a.deDaniel);
                if (!Escenas.activa()) return;
                boolean pide = false;
                for (PaquetesEscena.Tecla k : Escenas.marcha().cuadro(Hermano.de(j)).teclas()) if (k.tuyo()) {
                    pide = true;
                    Escenas.pulsar(j, n, k.boton(), k.gesto() == Paso.Gesto.MANTENER || reloj % 2 == 0);
                    if (!Escenas.activa()) return;
                }
                if (!pide) Escenas.pulsar(j, n, Paso.Boton.ACCION, true);
                if (!Escenas.activa()) return;
            }
            Escenas.tick();
        }

        /** El jefe no se salta: se rinde, y acaba en su escena. */
        void jefe() {
            String sala = Automata.campo(c);
            int antes = jugadas;
            for (int i = 0; i < 30 + (azar == null ? 0 : azar.nextInt(300)); i++) pelear();
            if (!c.peleando()) return;
            prueba.assertTrue(c.saltar(dos) == Mapa.Salto.JEFE, donde() + "en " + sala + " no se salta al jefe");
            saltos++;
            int i = 0;
            for (; i < 40_000 && c.peleando(); i++) {
                if (Escenas.activa()) {
                    reloj++;
                    escena();
                    continue;
                }
                pelear();
                for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e.accion() == EnemigoAbismo.Accion.RENDIDO && !Escenas.activa()) {
                    if (i % 60 == 0 && c.peleando()) prueba.assertTrue(c.saltar(dos) == Mapa.Salto.JEFE, donde() + "se les acerca");
                    for (ServerPlayer j : dos) if (!Escenas.activa()) Escenas.pulsar(j, PaquetesEscena.Pulsa.CITA, Paso.Boton.ACCION, true);
                }
                if (i % 400 == 399 && c.peleando() && !Escenas.activa()) c.saltar(dos);
            }
            prueba.assertFalse(c.peleando(), donde() + "la pelea de " + sala + " se acaba: " + c.enemigos().stream().map(e -> e.getType().toShortString() + " " + e.getHealth() + " " + e.accion()).toList());
            prueba.assertTrue(jugadas > antes, donde() + "y con su escena, en " + sala);
        }

        void pelear() {
            if (Escenas.activa()) {
                escena();
                return;
            }
            for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (!e.isRemoved()) e.tick();
            for (ServerPlayer j : dos) j.setHealth(j.getMaxHealth());
            oir();
            c.tick();
        }

        void oir() { if (c.diciendo() != null) oido.add(c.diciendo()); }

        void jugar() {
            int nivel = p.nivel(), zona = -1, desde = 0;
            Set<String> escenas = new LinkedHashSet<>(), frases = new LinkedHashSet<>();
            for (int i = 0; i < TOPE && p.nivel() == nivel; i++, reloj++) {
                if (p.zona() != zona) {
                    prueba.assertTrue(zona < 0 || p.zona() == zona + 1, donde() + "de una en una");
                    zona = p.zona();
                    desde = i;
                    escenas.addAll(Automata.escenas(c));
                }
                prueba.assertTrue(i - desde < POR_ZONA, donde() + "no se acaba");
                frases.addAll(Automata.frases(c, azar == null));
                oir();
                if (Escenas.activa()) escena();
                else if (Automata.oyendo(c)) c.tick();
                else if (c.peleando() && Automata.enHistoria(c)) jefe();
                else if (c.peleando() || !Automata.enHistoria(c)) {
                    if (azar == null || hasta-- <= 0) {
                        saltar();
                        if (azar != null) hasta = azar.nextInt(500);
                    } else a.tick();
                } else a.tick();
            }
            prueba.assertTrue(p.nivel() != nivel, donde() + "se llega a la salida");
            escenas.removeAll(visto);
            prueba.assertTrue(escenas.isEmpty(), id + ": escenas perdidas: " + escenas);
            frases.removeAll(oido);
            prueba.assertTrue(frases.isEmpty(), id + ": frases perdidas: " + frases);
            com.mojang.logging.LogUtils.getLogger().info("SALTOS {}: {} saltos, {} escenas, {} frases, {} ticks", id, saltos, visto.size(), oido.size(), reloj);
        }
    }

    private static void dos(GameTestHelper prueba, java.util.function.Consumer<List<ServerPlayer>> que) {
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        prueba.runAfterDelay(LISTO, () -> {
            try {
                que.accept(List.of(el, otro));
            } finally {
                Escenas.cortar();
                Partida.usar(null);
            }
            fin(prueba, el, otro);
        });
    }

    private static void todos(GameTestHelper prueba, Random azar, int voto) {
        dos(prueba, dos -> {
            StringBuilder mal = new StringBuilder();
            for (int n : new java.util.TreeSet<>(Circulos.todos().keySet())) {
                Viaje v = null;
                try {
                    (v = new Viaje(prueba, dos, n, azar, voto)).jugar();
                } catch (net.minecraft.gametest.framework.GameTestAssertException e) {
                    mal.append(e.getMessage()).append(" | ");
                }
                Escenas.cortar();
                if (v != null) v.c.reiniciarZona();
            }
            prueba.assertTrue(mal.isEmpty(), mal.toString());
        });
    }

    @GameTest(template = "vacio", batch = "salto1", timeoutTicks = 400)
    public static void saltandoSiempreNoSePierdeNada(GameTestHelper prueba) { todos(prueba, null, 0); }

    @GameTest(template = "vacio", batch = "salto2", timeoutTicks = 400)
    public static void saltandoDeVezEnCuandoTampoco(GameTestHelper prueba) { todos(prueba, new Random(7), 1); }

    @BeforeBatch(batch = "salto1") public static void antes1(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "salto1") public static void tras1(ServerLevel n) { limpiar(n); }
    @BeforeBatch(batch = "salto2") public static void antes2(ServerLevel n) { limpiar(n); }
    @AfterBatch(batch = "salto2") public static void tras2(ServerLevel n) { limpiar(n); }

    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        Escenas.cortar();
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
    }
}
