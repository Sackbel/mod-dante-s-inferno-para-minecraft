package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Minotauro;
import com.nueveabismos.entidad.Verdugo;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del séptimo círculo. */
final class JefesSeptimo {
    private static final Hermano[] DOS = {Hermano.SEPULTURERO, Hermano.CAMPANERO};

    private JefesSeptimo() {}

    static void apuntar() {
        Ganchos.accion("minotauro", Lidia::new);
        Ganchos.accion("verdugo", Acecho::new);
        Ganchos.accion("tome", TomeSeptimo::new);
    }

    private static Hermano hermanoDe(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }

    // --- El que embiste --------------------------------------------------------------------------------------

    /**
     * «java minotauro»: uno lo llama desde un escudo y se aparta; si no se lo lleva por delante, se clava, y el otro le arranca la chapa de la espalda. En la
     * segunda fase el primer escudo no lo para: hay que llamarlo enseguida desde el de enfrente, y por donde corre deja brasas.
     */
    static final class Lidia extends Pelea<Minotauro> {
        static final int PASE = 130, REPONE = 220, DESCANSA = 60, ENFRIA = 90;
        static final double QUEMA = 1.1;
        private static final int ESPERA = 160;
        private static final int[][] SITIOS = {{12, 8}, {-12, 8}, {12, -8}, {-12, -8}};

        private static final class Paves {
            BlockPos p;
            /** Su centro, y desde dónde se golpea: por el lado de la arena. */
            Vec3 centro, puesto;
            boolean enPie;
            int vuelve;
        }

        private record Brasa(Vec3 p, int hasta) {}

        private final List<Paves> paveses = new ArrayList<>();
        private final List<Brasa> brasas = new ArrayList<>();
        private Paves ofrecido, citado, corre;
        private ServerPlayer quien;
        private Hermano llama = Hermano.CAMPANERO;
        private int descansa = DESCANSA, ventana, espera;
        private boolean pase, castigo, chapa;

        Lidia() { super(Minotauro.class); }

        // --- Para las pruebas
        boolean pase() { return pase; }
        int brasas() { return brasas.size(); }
        long enteros() { return paveses.stream().filter(p -> p.enPie).count(); }

        @Override
        protected void presentar(Circulo c, List<ServerPlayer> todos) {
            for (int[] s : SITIOS) {
                Paves p = new Paves();
                p.p = new BlockPos(c.campo().x + s[0], c.campo().y + 1, c.campo().z + s[1]);
                p.centro = Vec3.atBottomCenterOf(p.p.offset(c.origen()));
                p.puesto = p.centro.add(0, 0, -Integer.signum(s[1]) * 1.6);
                paveses.add(p);
                alzar(c, p);
            }
        }

        /** Tres de ancho y rematado en punta. */
        private static void pintar(Circulo c, Paves p, BlockState b) {
            for (int x = -1; x <= 1; x++) for (int y = 0; y <= (x == 0 ? 2 : 1); y++) c.bloque(p.p.getX() + x, p.p.getY() + y, p.p.getZ(), b);
        }

        private void alzar(Circulo c, Paves p) {
            p.enPie = true;
            pintar(c, p, Registros.PAVES.get().defaultBlockState());
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, p.centro, 1);
            Reglas.sonar(c, p.centro, SoundEvents.WOOD_PLACE, 1.6F, 0.6F);
        }

        private void romper(Circulo c, Paves p) {
            p.enPie = false;
            p.vuelve = REPONE;
            pintar(c, p, Blocks.AIR.defaultBlockState());
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, p.centro.add(0, 1.2, 0), 1.5F);
            Reglas.sonar(c, p.centro, SoundEvents.SHIELD_BREAK, 2, 0.5F);
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            boolean dos = Reglas.enPie(todos);
            jefe.aSolas(!dos);
            for (Paves p : paveses) if (!p.enPie && --p.vuelve <= 0 && p != corre && todos.stream().noneMatch(j -> lejos(j.position(), p.centro) < 2.6) && lejos(jefe.position(), p.centro) > 3.4) alzar(c, p);
            quemar(c, todos);
            boolean llega = jefe.gastarLlegada();
            if (jefe.accion() == Accion.CAMBIAR || !dos) {
                dejar(c);
                if (reloj % 10 == 0 && !dos) for (ServerPlayer j : todos) pista(j, "minotauro.solo");
                return;
            }
            if (quien != null && !todos.contains(quien)) dejar(c);
            if (llega) topar(c, todos);
            else if ((corre != null || castigo) && jefe.accion() != Accion.CARGA) {
                // lo han parado a medio camino
                corre = null;
                castigo = false;
                descansa = DESCANSA;
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
            if (jefe.clavado() || jefe.abierto()) {
                ofrecerChapa(c, todos);
                return;
            }
            quitarChapa(c);
            if (corre != null || castigo) return;
            if (citado != null) {
                if (jefe.embestir(citado.centro)) {
                    corre = citado;
                    citado = null;
                } else if (++espera > ESPERA) dejar(c);
                return;
            }
            if (pase && --ventana <= 0) {
                // nadie se lo ha quitado de encima: se revuelve contra el primero
                if (!jefe.embestir(quien.position())) return;
                retirar(c);
                pase = false;
                castigo = true;
                for (ServerPlayer j : todos) pista(j, "minotauro.vuelve");
                return;
            }
            if (ofrecido != null || !pase && --descansa > 0) return;
            ofrecer(c);
        }

        private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }

        /** El escudo que tenga más lejos: que coja carrera. */
        private void ofrecer(Circulo c) {
            Paves mejor = null;
            for (Paves p : paveses) if (p.enPie && (mejor == null || lejos(jefe.position(), p.centro) > lejos(jefe.position(), mejor.centro))) mejor = p;
            if (mejor == null) return;
            ofrecido = mejor;
            Paves p = mejor;
            c.dar(llama, new Faena(p.puesto, 2.4F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.citar"), true, j -> citar(c, p, j)));
        }

        private void retirar(Circulo c) {
            if (ofrecido != null) c.dar(llama, null);
            ofrecido = null;
        }

        private void citar(Circulo c, Paves p, ServerPlayer j) {
            if (ofrecido != p || Caidos.caido(j)) return;
            retirar(c);
            citado = p;
            quien = j;
            espera = 0;
            llama = hermanoDe(llama);
            Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
            Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, 60);
            Reglas.sonar(c, p.centro, SoundEvents.SHIELD_BLOCK, 2, 0.5F);
            Reglas.sonar(c, p.centro, SoundEvents.BELL_BLOCK, 1.4F, 0.7F);
        }

        private void topar(Circulo c, List<ServerPlayer> todos) {
            boolean dio = jefe.alcanzo();
            Paves p = corre;
            corre = null;
            descansa = Math.round(DESCANSA * jefe.dificultad().espera);
            if (p == null) {
                castigo = false;
                return;
            }
            romper(c, p);
            if (dio) {
                pase = false;
                for (ServerPlayer j : todos) pista(j, "minotauro.mal");
            } else if (jefe.fase() > 1 && !pase) {
                pase = true;
                ventana = Math.round(PASE * jefe.dificultad().espera);
                ofrecer(c);
            } else {
                pase = false;
                jefe.clavarse();
            }
        }

        private void ofrecerChapa(Circulo c, List<ServerPlayer> todos) {
            if (chapa || jefe.abierto() || quien == null) {
                if (jefe.abierto()) quitarChapa(c);
                return;
            }
            ServerPlayer j = otro(todos, quien.getUUID());
            if (j == null) return;
            chapa = true;
            c.dar(Hermano.de(j), new Faena(jefe.position(), 3.4F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.chapa"), true, x -> {
                if (!jefe.clavado() || jefe.abierto() || Caidos.caido(x)) return;
                Combate.representar(x, Hermano.de(x) == Hermano.CAMPANERO ? Movimiento.BADAJO3 : Movimiento.PESADO);
                jefe.abrir(Minotauro.SIN_CHAPA);
                quitarChapa(c);
                for (ServerPlayer y : c.hermanos()) pista(y, "minotauro.abierto");
            }));
        }

        private void quitarChapa(Circulo c) {
            if (chapa && quien != null) c.dar(hermanoDe(Hermano.de(quien)), null);
            chapa = false;
        }

        private void quemar(Circulo c, List<ServerPlayer> todos) {
            if (jefe.fase() > 1 && jefe.corriendo() && reloj % 4 == 0) {
                Vec3 p = new Vec3(jefe.getX(), paveses.get(0).centro.y, jefe.getZ());
                brasas.add(new Brasa(p, reloj + ENFRIA));
                Efecto.en(c.mundo(), Efecto.Clase.RESCOLDO, p, 0, (float) QUEMA * 0.8F, ENFRIA);
            }
            brasas.removeIf(b -> reloj >= b.hasta);
            if (reloj % 16 == 0) for (ServerPlayer j : todos) if (!Caidos.caido(j) && brasas.stream().anyMatch(b -> reloj > b.hasta - ENFRIA + 14 && lejos(j.position(), b.p) < QUEMA && Math.abs(j.getY() - b.p.y) < 0.6))
                j.hurt(jefe.damageSources().mobAttack(jefe), 3 * jefe.dificultad().dano);
        }

        private void consejo(ServerPlayer j) {
            boolean suyo = j == quien;
            if (jefe.abierto() || jefe.sePuedeRematar()) pista(j, "minotauro.abierto");
            else if (jefe.clavado()) pista(j, suyo ? "minotauro.clavado" : "minotauro.chapa");
            else if (corre != null || citado != null) pista(j, suyo ? "minotauro.aparta" : "minotauro.prepara");
            else if (castigo) pista(j, "minotauro.vuelve");
            else if (ofrecido != null) {
                boolean yo = Hermano.de(j) == llama;
                pista(j, pase ? yo ? "minotauro.pase" : "minotauro.pase.otro" : yo ? "minotauro.llama" : "minotauro.espera");
            } else if (reloj % 200 < 100) pista(j, "minotauro.hierro");
        }

        private void dejar(Circulo c) {
            retirar(c);
            quitarChapa(c);
            citado = corre = null;
            pase = castigo = false;
            quien = null;
            descansa = DESCANSA;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            jefe.cerrar();
            dejar(c);
            brasas.clear();
        }

        @Override
        public void acabar(Circulo c) {
            dejar(c);
            brasas.clear();
            for (Paves p : paveses) if (p.enPie) pintar(c, p, Blocks.AIR.defaultBlockState());
            paveses.clear();
        }

        @Override
        protected Escena escena(Circulo c, Minotauro jefe) {
            Foro f = new Foro(c, jefe).firme();
            Vista lejos = Vista.de(f.entre(-5.4, 4, 7.6, 0, 2, 0.4, -1.6, 3, 8.6, 0, 2.2, 0.4)), izquierda = Vista.de(f.fijo(-3.2, 2.9, 7, 0.2, 2.2, 0.4)),
                    derecha = Vista.de(f.fijo(3.2, 2.7, 7, -0.2, 2.2, 0.4)), abajo = Vista.de(f.fijo(0.4, 0.8, 7, 0, 2.6, 0.2));
            return Escena.de("septimo.minotauro",
                    Paso.toma(16).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 2.1, 2.3)),
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.RAVAGER_ROAR, 0.7F)),
                    // cada uno, a un cuerno
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(abajo),
                    Paso.toma(16).con(abajo).alEmpezar(m -> {
                        f.los(m, Movimiento.SUJETAR);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(abajo),
                    Paso.toma(14).con(abajo).alEmpezar(m -> {
                        f.golpe(SoundEvents.ANVIL_BREAK, 0.6F);
                        jefe.posar(Accion.ESCRIBIR);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izquierda),
                    Paso.toma(18).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.PESADO)).al(10, m -> {
                        f.golpe(SoundEvents.CHAIN_BREAK, 0.6F);
                        jefe.abrir(600);
                    }),
                    Paso.individual(Hermano.CAMPANERO, Mando.mantener(Boton.GOLPE, 24)).con(derecha),
                    Paso.toma(26).con(derecha).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.5F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.6, 1, 6.2, 0, 2.1, 0.6), 12, "minotauro.1.minotauro", "minotauro.2.daniel", "minotauro.3.minotauro"),
                    Lectura.toma(f.fijo(0, 2, 8, 0, 1.6, 1.8), 18, "minotauro.4.david"));
        }
    }

    // --- El que escucha --------------------------------------------------------------------------------------

    /**
     * «java verdugo»: no ve, y va a por el que oye. A ese le para los golpes: el que le hace daño es el otro, hasta que también hace demasiado ruido. En la
     * segunda fase se para a escuchar: si no se mueve ninguno de los dos, baja el hacha. Las ramas respetadas («septimo.ramas») disimulan un poco los pasos.
     */
    static final class Acecho extends Pelea<Verdugo> {
        static final int CADA = 330, PRIMERA = 70;
        static final double SE_NOTA = 0.8, CON_HOJAS = 1.7;
        private static final String[] FRASES = {"acecha.1.verdugo", "acecha.2.verdugo"};

        private final Map<Hermano, Vec3> antes = new EnumMap<>(Hermano.class);
        private final Map<Hermano, Double> andado = new EnumMap<>(Hermano.class);
        private int turno, proxima = PRIMERA;
        private boolean escuchaba;

        Acecho() { super(Verdugo.class); }

        @Override protected int habla() { return 21 + 80 * FRASES.length; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            if (reloj > 20 && (reloj - 21) % 80 == 0 && (reloj - 21) / 80 < FRASES.length) for (ServerPlayer j : todos) Voces.decir(j, FRASES[(reloj - 21) / 80]);
            boolean dos = Reglas.enPie(todos);
            if (!dos) jefe.oir(null);
            else if (jefe.oido() == null || !todos.contains(jefe.oido())) jefe.oir(todos.get(turno++ % todos.size()));
            if (jefe.gastarCambio()) {
                ServerPlayer j = jefe.oido();
                Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, 70);
                j.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2, 1.2F);
            }
            boolean escucha = jefe.escuchando();
            if (escucha) escuchar(c, todos);
            else if (escuchaba) {
                for (ServerPlayer j : todos) pista(j, jefe.confiado() ? "verdugo.confiado" : "verdugo.mal");
                andado.clear();
                antes.clear();
            }
            escuchaba = escucha;
            if (jefe.fase() > 1 && jefe.accion() != Accion.CAMBIAR && !escucha && !jefe.confiado()) {
                if (proxima > 0) proxima--;
                if (proxima == 0 && jefe.escuchar()) proxima = Math.round(CADA * jefe.dificultad().espera);
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j, dos);
        }

        private void escuchar(Circulo c, List<ServerPlayer> todos) {
            double margen = "respetadas".equals(c.progreso().decision("septimo.ramas")) ? CON_HOJAS : SE_NOTA;
            for (ServerPlayer j : todos) {
                Hermano h = Hermano.de(j);
                Vec3 p = antes.put(h, j.position());
                // en el suelo ya no puede hacer otra cosa que quejarse
                if (p == null || !jefe.atento() || Caidos.caido(j)) continue;
                if (andado.merge(h, j.position().subtract(p).horizontalDistance(), Double::sum) > margen) jefe.delatar(j);
            }
            if (reloj % 12 == 0) Efecto.sobre(jefe, Efecto.Clase.TANIDO, 0.8F);
        }

        private void consejo(ServerPlayer j, boolean dos) {
            if (jefe.accion() == Accion.CAMBIAR) return;
            if (jefe.confiado() || jefe.sePuedeRematar()) pista(j, "verdugo.confiado");
            else if (jefe.escuchando()) pista(j, jefe.atento() ? "verdugo.quieto" : "verdugo.para");
            else if (!dos) pista(j, "verdugo.solo");
            else if (jefe.accion() == Accion.ATAQUE_LARGO) pista(j, "verdugo.raja");
            else if (jefe.oido() == j) pista(j, "verdugo.oido");
            else pista(j, jefe.ruido(j) > Verdugo.SE_OYE * 0.6F ? "verdugo.casi" : "verdugo.otro");
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            jefe.oir(null);
            escuchaba = false;
        }

        @Override public void acabar(Circulo c) { if (jefe != null) jefe.oir(null); }

        @Override
        protected Escena escena(Circulo c, Verdugo jefe) {
            Foro f = new Foro(c, jefe).firme();
            Vista lejos = Vista.de(f.entre(5.2, 4, 7, 0, 2, 0.4, 1.4, 3, 8.2, 0, 2.2, 0.4)), izquierda = Vista.de(f.fijo(-3.4, 3, 6.2, 0.2, 2.1, 0.4)),
                    derecha = Vista.de(f.fijo(3.4, 3.1, 6.2, -0.2, 2.1, 0.4)), abajo = Vista.de(f.fijo(-0.6, 0.9, 6.4, 0, 2.4, 0.2));
            return Escena.de("septimo.verdugo",
                    Paso.toma(16).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 2, 2)),
                    // uno hace ruido para que el otro no se oiga
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(24).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO1);
                        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.8F);
                        f.queja(Accion.ATAQUE, SoundEvents.WARDEN_LISTENING_ANGRY, 0.8F);
                    }),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.mantener(Boton.GUARDIA, 22)).con(izquierda),
                    Paso.toma(18).con(izquierda).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO);
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        jefe.posar(Accion.TAMBALEO);
                    }).al(7, m -> f.golpe(SoundEvents.WOOD_BREAK, 0.6F)),
                    // el hacha se le queda en el tocón, y se la sujetan entre los dos
                    Paso.toma(22).con(abajo).alEmpezar(m -> f.queja(Accion.ATAQUE_IMPARABLE, SoundEvents.WARDEN_AGITATED, 0.6F)),
                    Paso.aLaVez(Mando.pulsar(Boton.SALTO)).con(abajo),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(abajo),
                    Paso.toma(24).con(abajo).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.WOOD_BREAK, 0.4F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.7, 2.4, 5.6, 0, 2.5, 0.2), 12, "verdugo.1.verdugo", "verdugo.2.daniel", "verdugo.3.verdugo"),
                    Lectura.toma(f.fijo(0, 2, 7.6, 0, 1.6, 1.6), 18, "verdugo.4.david"));
        }
    }
}
