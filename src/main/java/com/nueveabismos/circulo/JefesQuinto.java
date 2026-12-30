package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.entidad.Manojo;
import com.nueveabismos.entidad.Viejos;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del quinto círculo. */
final class JefesQuinto {
    private static final Hermano[] DOS = {Hermano.SEPULTURERO, Hermano.CAMPANERO};

    private JefesQuinto() {}

    static void apuntar() {
        Ganchos.accion("viejos", Tablas::new);
        Ganchos.accion("manojo", Oleaje::new);
        Ganchos.accion("barquero", BarqueroQuinto::new);
    }

    private static double lejos(Entity e, Vec3 p) { return e.position().subtract(p).horizontalDistance(); }
    private static Vec3 centro(Circulo c) { return Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen())); }
    private static Vec3 local(Circulo c, Vec3 p) { return p.subtract(Vec3.atLowerCornerOf(c.origen())); }
    private static void sinFaenas(Circulo c) { for (Hermano h : DOS) c.dar(h, null); }

    /** Nunca mata a nadie él solo. */
    private static void doler(EnemigoAbismo autor, ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(autor.damageSources().mobAttack(autor), Math.min(dano * autor.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    private static void apartar(ServerPlayer j, Vec3 de, double fuerza) {
        j.knockback(fuerza, de.x - j.getX(), de.z - j.getZ());
        j.hurtMarked = true;
    }

    // --- Los viejos del banco -----------------------------------------------------------------------------

    /**
     * «java viejos»: hay que pegarles los dos por igual hasta dejarlos en tablas; si uno se adelanta, dejan de sentir sus golpes y acaban yendo a por él. En la
     * segunda fase sientan a uno en medio: él forcejea, y su hermano hace callar al que grita, que cambia de lado.
     */
    static final class Tablas extends Pelea<Viejos> {
        static final int AGUANTA = 240, HACEN_FALTA = 14, FORCEJEOS = 6;
        private static final int TOQUE = 2, TURNO = 56, ENTRE = 5, PRIMERO = 110, CADA = 440;
        private static final String[] PORFIA = {"tablas.1.viejo1", "tablas.2.viejo2", "tablas.3.viejo1"};

        private int invita = PRIMERO, turno, queda, forcejeos, toques, ultimo, lado, cual;
        private ServerPlayer preso;

        Tablas() { super(Viejos.class); }

        @Override protected int habla() { return 21 + 70 * PORFIA.length; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            if (reloj > 20 && (reloj - 21) % 70 == 0 && (reloj - 21) / 70 < PORFIA.length) for (ServerPlayer j : todos) Voces.decir(j, PORFIA[(reloj - 21) / 70]);
            if (preso != null || jefe.sentado() != null) {
                tertulia(c, todos);
                return;
            }
            if (jefe.gastarEmpate()) {
                Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 1.6F, 0.8F);
                for (ServerPlayer j : todos) pista(j, "viejos.tablas");
                return;
            }
            int harto = jefe.gastarHarto();
            if (harto != 0) for (ServerPlayer j : todos) if (Hermano.de(j) == (harto > 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO) && !Caidos.caido(j)) {
                jefe.embestir(j);
                pista(j, "viejos.harto");
            }
            if (jefe.fase() > 1 && Reglas.enPie(todos)) {
                if (invita > 0) invita--;
                if (invita == 0) {
                    // por turnos, y a quien tenga cerca
                    ServerPlayer j = todos.get(cual % todos.size());
                    if (lejos(j, jefe.position()) < 9 && jefe.invitar(j)) {
                        cual++;
                        invita = Math.round(CADA * jefe.dificultad().espera);
                        for (ServerPlayer x : todos) pista(x, x == j ? "viejos.invita" : "viejos.invita.otro");
                    }
                }
            }
            if (reloj % 10 == 0 && jefe.accion() != Accion.CONJURAR && jefe.accion() != Accion.CARGA && jefe.accion() != Accion.TAMBALEO && Reglas.enPie(todos)) for (ServerPlayer j : todos) {
                if (jefe.sobra(j)) pista(j, "viejos.sobra");
                else if (jefe.sobra(otro(todos, j.getUUID()))) pista(j, "viejos.falta");
                else if (reloj % 300 < 170) pista(j, "viejos.igual");
            }
        }

        // --- Uno en medio

        private void tertulia(Circulo c, List<ServerPlayer> todos) {
            if (preso == null) {
                preso = jefe.sentado();
                queda = AGUANTA;
                forcejeos = toques = turno = 0;
                ultimo = reloj;
                lado = c.azar().nextBoolean() ? 1 : -1;
                jefe.gastarToque();
                c.dar(Hermano.de(preso), new Faena(preso.position(), 3, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.forcejear"), false, j -> forcejear(c, j)));
            }
            ServerPlayer libre = otro(todos, preso.getUUID());
            // lo han soltado ya por otra cosa, o no queda nadie que lo saque
            if (jefe.sentado() != preso || libre == null || Caidos.caido(libre)) {
                acabarTertulia(c);
                return;
            }
            if (turno++ % TURNO == 0) gritar();
            if (turno % 14 == 0) Efecto.en(c.mundo(), Efecto.Clase.IRA, boca(), 2);
            int t = jefe.gastarToque();
            if (t > 0) {
                toques++;
                Efecto.en(c.mundo(), Efecto.Clase.LUZ, boca(), 14);
                Reglas.sonar(c, jefe.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 2, 0.8F + 0.1F * toques);
                if (toques % 2 == 0) {
                    turno = 1;
                    gritar();
                }
            } else if (t < 0) pista(libre, "viejos.no_grita");
            if (reloj % 10 == 0) {
                pista(preso, "viejos.preso");
                if (t >= 0) pista(libre, jefe.lado(libre) == lado ? "viejos.grita" : "viejos.rodea");
            }
            if (Math.min(forcejeos, FORCEJEOS) + toques * TOQUE >= HACEN_FALTA) {
                ServerPlayer j = preso;
                acabarTertulia(c);
                apartar(j, jefe.position(), 0.8);
                Combate.proteger(j, 20);
                Efecto.sobre(jefe, Efecto.Clase.HALO_ROTO, 1.4F);
                Reglas.sonar(c, jefe.position(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6F, 0.7F);
                jefe.iniciar(Accion.TAMBALEO);
                jefe.perderAguante(85, false);
                for (ServerPlayer x : todos) pista(x, "viejos.suelto");
            } else if (--queda <= 0) {
                // se dan un cabezazo, y él está en medio
                ServerPlayer j = preso;
                acabarTertulia(c);
                doler(jefe, j, 9);
                apartar(j, jefe.position(), 1.1);
                Efecto.sobre(j, Efecto.Clase.CHOQUE, j.getYRot(), 1.4F, 0);
                Reglas.sonar(c, jefe.position(), SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
                jefe.heal(jefe.getMaxHealth() * 0.02F);
            }
        }

        private void gritar() {
            lado = -lado;
            jefe.hablar(lado);
        }

        private Vec3 boca() { return jefe.position().add(Vec3.directionFromRotation(0, jefe.yBodyRot - 90 * lado).scale(0.8)).add(0, 3.6, 0); }

        private void forcejear(Circulo c, ServerPlayer j) {
            if (reloj - ultimo < ENTRE || j != preso) return;
            ultimo = reloj;
            if (++forcejeos <= FORCEJEOS) Reglas.sonar(c, j.position(), SoundEvents.LADDER_STEP, 1.6F, 0.7F + 0.08F * forcejeos);
        }

        private void acabarTertulia(Circulo c) {
            jefe.soltar();
            if (preso != null) sinFaenas(c);
            preso = null;
            jefe.saldar();
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            acabarTertulia(c);
        }

        @Override public void acabar(Circulo c) { if (jefe != null) acabarTertulia(c); }

        @Override
        protected Escena escena(Circulo c, Viejos jefe) {
            Foro f = new Foro(c, jefe).firme();
            Vista lejos = Vista.de(f.entre(-6, 4.2, 7.6, 0, 2.2, 0.2, -2.4, 3.4, 8.4, 0, 2.2, 0.2)), izquierda = Vista.de(f.fijo(-5, 2.6, 4.6, 0.3, 2.3, 0.5)),
                    derecha = Vista.de(f.fijo(5, 2.2, 4.8, -0.3, 2.4, 0.5)), abajo = Vista.de(f.fijo(-1.4, 0.9, 6.6, 0, 2.5, 0.3)), caras = Vista.de(f.fijo(0.8, 3.7, 6.2, 0, 3.1, 0.1));
            return Escena.de("quinto.viejos",
                    Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 2.2, 2.2)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE_DOBLE, SoundEvents.VILLAGER_NO, 0.5F)),
                    // cada bastón, para uno, y a la vez
                    Paso.aLaVez(Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        f.los(m, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.8F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda),
                    Paso.toma(15).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(7, m -> f.golpe(SoundEvents.VILLAGER_HURT, 0.8F)),
                    // y otro igual, que si no protestan
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(18).con(derecha).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(11, m -> f.golpe(SoundEvents.VILLAGER_HURT, 0.55F)),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(abajo),
                    Paso.toma(20).con(abajo).alEmpezar(m -> f.los(m, Movimiento.EMPUJON)).al(6, m -> {
                        f.golpe(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.6F);
                        jefe.posar(Accion.CAMBIAR);
                    }),
                    Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).con(caras),
                    Paso.toma(24).con(caras).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.7F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.5, 3.4, 6, 0, 3, 0.1), 14, "tablas.4.viejo1", "tablas.5.viejo2", "tablas.6.viejo1").alEmpezar(m -> jefe.posar(Accion.NINGUNA)),
                    Lectura.toma(f.fijo(0, 1.9, 7.4, 0, 1.6, 1.6), 12, "tablas.7.daniel", "tablas.8.david"));
        }
    }

    // --- La marea de manos --------------------------------------------------------------------------------

    /**
     * «java manojo»: se hunde y cruza la sala hecha una ola. A quien pilla solo lo arrastra; si pilla a los dos juntos, rompe contra ellos y se queda varada. En la
     * segunda fase la ola viene dos veces, de dos lados, y entre una y otra tiende una mano a cada hermano: hay que tirar a la vez.
     */
    static final class Oleaje extends Pelea<Manojo> {
        static final double JUNTOS = 3, PRISA = 0.5;
        static final int CRECE = 40, PULSO = 320, TIRONES = 9, VENTANA = 10;
        private static final int PRIMERA = 150, CADA = 330, ENTRE = 4, AVISO = 26, CADA_FURIOSO = 420, FURIOSOS = 2, FILAS = 2;
        private static final float ANCHO = 3.4F, RADIO = 1.9F;
        /** Lo que se ve cuelga de un punto por encima del suelo: si estuviera dentro, saldría a oscuras. */
        private static final float ALZA = 3.6F;

        private static final class Brote {
            Vec3 p;
            int t;
            Display mano;
        }

        /** Hacia dónde va, por dónde va, y lo que lleva creciendo. */
        private Vec3 rumbo;
        private double avance;
        private int creciendo, olas, aguantadas;
        private final boolean[] pasada = new boolean[2];
        private final List<Display> cresta = new ArrayList<>();
        private int proxima = PRIMERA, furioso = 200;
        private boolean tocaPulso = true, vara;
        /** De qué lado vino la primera de dos, o null. */
        private Boolean ultimoEnX;

        private final List<Brote> brotes = new ArrayList<>();
        private int queda, tirones;
        private final int[] tiron = new int[2];
        private boolean pulso;

        Oleaje() { super(Manojo.class); }

        private double alcance(Circulo c) { return Math.min(c.campo().ancho, c.campo().largo) - 1.5; }
        private Vec3 casa(Circulo c) { return Reglas.Desprendimiento.claro(c, centro(c).add(0, 0, -2)); }
        /** Para las pruebas. */
        boolean enOla() { return rumbo != null; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            if (jefe.accion() == Accion.CAMBIAR) recogerTodo(c);
            crecerBrotes(c, todos);
            if (vara && jefe.accion() == Accion.NINGUNA) {
                vara = false;
                jefe.varar();
            }
            if (jefe.gastarPulso()) empezarPulso(c, todos);
            if (pulso) {
                pulsear(c, todos);
                return;
            }
            if (rumbo != null) {
                mover(c, todos);
                return;
            }
            if (jefe.oculto()) {
                nacer(c);
                return;
            }
            if (jefe.gastarBrote()) for (ServerPlayer j : todos) if (jefe.fase() > 1 || j == jefe.getTarget()) brotar(c, j.position());
            if (jefe.fase() > 1) traer(c);
            if (!Reglas.enPie(todos)) return;
            if (proxima > 0 && jefe.libre()) proxima--;
            if (proxima == 0) {
                boolean si;
                if (jefe.fase() > 1 && tocaPulso) {
                    Float giro = hueco(c);
                    // donde no caben las dos manos, otra ola: así vuelve a su sitio
                    si = giro == null ? jefe.hundirse() : jefe.tender(giro);
                } else si = jefe.hundirse();
                if (si) {
                    tocaPulso = jefe.accion() != Accion.CONJURAR;
                    proxima = Math.round(CADA * jefe.dificultad().espera);
                }
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) {
                if (jefe.accion() == Accion.ESCRIBIR) pista(j, "manojo.junten");
                else if (jefe.sePuedeRematar()) pista(j, "manojo.varada");
                else if (jefe.accion() != Accion.CONJURAR && reloj % 300 < 150) pista(j, "manojo.entera");
            }
        }

        private void traer(Circulo c) {
            if (furioso > 0) furioso--;
            if (furioso > 0 || !jefe.libre()) return;
            furioso = Math.round(CADA_FURIOSO * jefe.dificultad().espera);
            if (c.enemigos().stream().filter(e -> e instanceof Furioso && e.isAlive()).count() < FURIOSOS)
                c.refuerzo(Registros.AHOGADO.get(), local(c, Reglas.Desprendimiento.claro(c, centro(c).add(c.azar().nextInt(21) - 10, 0, c.azar().nextInt(21) - 10))));
        }

        // --- La ola

        private void nacer(Circulo c) {
            if (olas == 0) {
                olas = jefe.fase() > 1 ? 2 : 1;
                aguantadas = 0;
            }
            // viene de donde estaba ella, que es adonde miran; la segunda, siempre de otro lado
            Vec3 v = Vec3.ZERO;
            for (ServerPlayer j : c.hermanos()) v = v.add(j.position().subtract(jefe.position()).multiply(1, 0, 1).normalize());
            boolean enX = ultimoEnX != null ? !ultimoEnX : Math.abs(v.x) > Math.abs(v.z);
            ultimoEnX = olas > 1 ? enX : null;
            int s = (enX ? v.x : v.z) >= 0 ? 1 : -1;
            rumbo = enX ? new Vec3(s, 0, 0) : new Vec3(0, 0, s);
            avance = -alcance(c);
            creciendo = CRECE;
            pasada[0] = pasada[1] = false;
            BlockState piel = Registros.MANOS.get().defaultBlockState();
            int n = laterales(c);
            for (int f = 0; f < FILAS; f++) for (int i = 0; i < n; i++) {
                float largo = f == 0 ? 1.5F : 2, alto = f == 0 ? 1.7F : 3.1F;
                Vector3f talla = enX ? new Vector3f(largo, alto, ANCHO) : new Vector3f(ANCHO, alto, largo);
                cresta.add(c.utileria(Atrezo.alumbrar(Atrezo.deslizar(Atrezo.bloque(c.mundo(), sitio(c, f, i, n), piel, new Vector3f(-talla.x / 2, -ALZA, -talla.z / 2), talla), 3), 15)));
            }
            // los que se ha ido llevando, en lo alto
            for (int i = 0; i < n; i++) cresta.add(c.utileria(Atrezo.alumbrar(Atrezo.deslizar(Atrezo.bloque(c.mundo(), sitio(c, FILAS, i, n), Registros.FURIOSO.get().de(net.minecraft.core.Direction.getNearest(rumbo.x, 0, rumbo.z), i % 3),
                    new Vector3f(-0.8F, 1.9F - ALZA, -0.8F), new Vector3f(1.6F)), 3), 15)));
            for (ServerPlayer j : c.hermanos()) Reglas.sonar(c, j.position(), SoundEvents.WARDEN_ROAR, 1.2F, 0.5F);
        }

        private int laterales(Circulo c) { return (int) Math.ceil(alcance(c) * 2 / (ANCHO - 0.4)); }

        /** Cada trozo sube y baja a su aire, y los que quedarían dentro del muro no asoman. */
        private Vec3 sitio(Circulo c, int fila, int i, int n) {
            double a = (i - (n - 1) / 2.0) * (ANCHO - 0.4), r = alcance(c), cuerda = Math.sqrt(Math.max(0, r * r - avance * avance));
            double sube = Math.abs(a) > cuerda + 1.5 ? -4 : -0.5 - 3.2 * creciendo / CRECE + 0.35 * Math.sin(reloj * 0.3 + i * 1.7 + fila);
            Vec3 lado = new Vec3(-rumbo.z, 0, rumbo.x);
            return centro(c).add(rumbo.scale(avance - Math.min(fila, 1) * 1.5)).add(lado.scale(a)).add(0, ALZA + sube, 0);
        }

        private void mover(Circulo c, List<ServerPlayer> todos) {
            if (creciendo > 0) creciendo--;
            else avance += PRISA;
            int n = laterales(c);
            if (reloj % 2 == 0) for (int k = 0; k < cresta.size(); k++) {
                Vec3 p = sitio(c, k / n, k % n, n);
                cresta.get(k).teleportTo(p.x, p.y, p.z);
            }
            if (reloj % 4 == 0) for (int k = 0; k < 3; k++) {
                Vec3 p = sitio(c, 0, c.azar().nextInt(n), n);
                if (p.y > centro(c).y + 1) Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, new Vec3(p.x, centro(c).y, p.z).add(rumbo), 1.6F);
            }
            if (reloj % 8 == 0) Reglas.sonar(c, centro(c).add(rumbo.scale(avance)), SoundEvents.DROWNED_AMBIENT_WATER, 2.4F, 0.4F);
            boolean juntos = Reglas.enPie(todos) && lejos(todos.get(0), todos.get(1).position()) < JUNTOS;
            if (reloj % 8 == 0) for (ServerPlayer j : todos) {
                pista(j, juntos ? "manojo.aguanten" : "manojo.junten");
                if (juntos && !pasada[0]) Efecto.sobre(j, Efecto.Clase.LUZ, 3);
            }
            for (int i = 0; i < todos.size() && i < 2; i++) {
                ServerPlayer j = todos.get(i);
                if (pasada[i] || j.position().subtract(centro(c)).dot(rumbo) > avance + 0.8) continue;
                if (juntos && !pasada[1 - i]) {
                    romper(c, todos);
                    return;
                }
                pasada[i] = true;
                if (Caidos.caido(j) || Combate.esquivando(j)) continue;
                j.hurt(jefe.damageSources().mobAttack(jefe), 8 * jefe.dificultad().dano);
                apartar(j, j.position().subtract(rumbo), 1.5);
                pista(j, "manojo.solo");
            }
            if (avance > alcance(c)) pasar(c, todos);
        }

        /** Se han agarrado el uno al otro, y no hay mano que los suelte. */
        private void romper(Circulo c, List<ServerPlayer> todos) {
            aguantadas++;
            for (ServerPlayer j : todos) {
                Combate.representar(j, Movimiento.SUJETAR);
                Efecto.sobre(j, Efecto.Clase.LUZ, 24);
                Efecto.sobre(j, Efecto.Clase.SALPICADURA, 2);
                pista(j, olas > 1 ? "manojo.otra" : "manojo.rota");
            }
            Reglas.sonar(c, todos.get(0).position(), SoundEvents.GENERIC_EXPLODE.value(), 1, 0.7F);
            Reglas.sonar(c, todos.get(0).position(), SoundEvents.BELL_BLOCK, 1.6F, 0.6F);
            pasar(c, todos);
        }

        private void pasar(Circulo c, List<ServerPlayer> todos) {
            int van = jefe.fase() > 1 ? 2 : 1;
            deshacer();
            if (--olas > 0) return;
            vara = aguantadas >= van;
            Vec3 p = casa(c);
            if (vara && !todos.isEmpty()) {
                // varada a sus pies, del lado del centro
                Vec3 q = todos.get(0).position(), v = centro(c).subtract(q).multiply(1, 0, 1);
                p = Reglas.Desprendimiento.claro(c, v.length() < 5 ? q.add(4, 0, 0) : q.add(v.normalize().scale(4)));
            }
            ultimoEnX = null;
            jefe.salir(p);
        }

        private void deshacer() {
            for (Display d : cresta) {
                if (d.getId() % 5 == 0) Efecto.en((ServerLevel) d.level(), Efecto.Clase.SALPICADURA, d.position().add(0, 0.6 - ALZA, 0), 1.2F);
                d.discard();
            }
            cresta.clear();
            rumbo = null;
        }

        // --- Las manos que salen del suelo

        private void brotar(Circulo c, Vec3 p) {
            Brote b = new Brote();
            b.p = new Vec3(p.x, centro(c).y, p.z);
            brotes.add(b);
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, b.p, 0, RADIO, AVISO);
            Reglas.sonar(c, b.p, SoundEvents.MUD_BREAK, 1.6F, 0.6F);
        }

        private void crecerBrotes(Circulo c, List<ServerPlayer> todos) {
            for (Brote b : List.copyOf(brotes)) {
                if (++b.t == AVISO) {
                    b.mano = c.utileria(Atrezo.alumbrar(Atrezo.deslizar(Atrezo.bloque(c.mundo(), b.p.add(0, ALZA - 2.6, 0), Registros.MANOS.get().defaultBlockState(), new Vector3f(-0.55F, -ALZA, -0.55F), new Vector3f(1.1F, 2.6F, 1.1F)), 2), 15));
                    Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, b.p, 1.5F);
                    Efecto.en(c.mundo(), Efecto.Clase.TIERRA, b.p, 0.8F);
                    Reglas.sonar(c, b.p, SoundEvents.DROWNED_HURT_WATER, 1.6F, 0.5F);
                    for (ServerPlayer j : todos) if (lejos(j, b.p) < RADIO && Math.abs(j.getY() - b.p.y) < 2.5 && !Caidos.caido(j) && !Combate.esquivando(j))
                        j.hurt(jefe.damageSources().mobAttack(jefe), 6 * jefe.dificultad().dano);
                } else if (b.t == AVISO + 1) b.mano.teleportTo(b.p.x, b.p.y + ALZA, b.p.z);
                else if (b.t == AVISO + 16) b.mano.teleportTo(b.p.x, b.p.y + ALZA - 3, b.p.z);
                else if (b.t > AVISO + 20) {
                    b.mano.discard();
                    brotes.remove(b);
                }
            }
        }

        // --- El pulso

        /** Un giro en el que las dos palmas caigan en suelo firme, o null. */
        private Float hueco(Circulo c) {
            for (float g : new float[] {180, 0, 90, -90}) {
                boolean cabe = true;
                for (int l = -1; l <= 1; l += 2) {
                    Vec3 p = jefe.position().add(Vec3.directionFromRotation(0, g - 90 * l).scale(Manojo.PALMA));
                    cabe &= Reglas.Desprendimiento.claro(c, p).distanceTo(p) < 1.2;
                }
                if (cabe) return g;
            }
            return null;
        }

        private void empezarPulso(Circulo c, List<ServerPlayer> todos) {
            if (!Reglas.enPie(todos)) {
                jefe.iniciar(Accion.NINGUNA);
                return;
            }
            pulso = true;
            queda = PULSO;
            tirones = 0;
            tiron[0] = tiron[1] = -99;
            Vec3 a = jefe.palma(1), b = jefe.palma(-1);
            // a cada uno, la que le pille mejor
            boolean cruzados = lejos(todos.get(0), a) + lejos(todos.get(1), b) > lejos(todos.get(0), b) + lejos(todos.get(1), a);
            for (int i = 0; i < 2; i++) {
                int yo = i;
                Vec3 p = (i == 0) != cruzados ? a : b;
                c.dar(Hermano.de(todos.get(i)), new Faena(p, 2.6F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.pulso"), true, j -> tirar(c, p, yo, j)));
            }
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, a, 1);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, b, 1);
        }

        private void tirar(Circulo c, Vec3 p, int yo, ServerPlayer j) {
            if (!pulso || Caidos.caido(j) || reloj - tiron[yo] < ENTRE) return;
            tiron[yo] = reloj;
            Combate.representar(j, Movimiento.TIRAR);
            Reglas.sonar(c, p, SoundEvents.SLIME_SQUISH, 1.4F, 0.6F);
            if (reloj - tiron[1 - yo] > VENTANA) return;
            // cada tirón vale una sola vez
            tiron[1 - yo] = -99;
            tirones++;
            Reglas.sonar(c, jefe.position(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2, 0.6F + 0.08F * tirones);
            Efecto.sobre(jefe, Efecto.Clase.SALPICADURA, 1 + tirones * 0.1F);
        }

        private void pulsear(Circulo c, List<ServerPlayer> todos) {
            if (jefe.accion() != Accion.CONJURAR || !Reglas.enPie(todos)) {
                soltarPulso(c);
                if (jefe.accion() == Accion.CONJURAR) jefe.iniciar(Accion.NINGUNA);
                return;
            }
            queda--;
            if (queda % 5 == 0) for (int l = -1; l <= 1; l += 2) Efecto.en(c.mundo(), Efecto.Clase.PLATO, jefe.palma(l), tirones / (float) TIRONES, 2.2F, 12);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) {
                Faena f = c.faena(Hermano.de(j));
                pista(j, f != null && !f.alcanza(j) ? "manojo.mano" : reloj - Math.max(tiron[0], tiron[1]) < 20 && tirones == 0 ? "manojo.alavez" : "manojo.tira");
            }
            // que no estén parados
            if (queda % 80 == 40) brotar(c, todos.get(queda / 80 % 2).position());
            if (tirones >= TIRONES) {
                soltarPulso(c);
                for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 20);
                Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 1.8F, 0.6F);
                jefe.varar();
            } else if (queda <= 0) {
                soltarPulso(c);
                for (ServerPlayer j : todos) {
                    doler(jefe, j, 7);
                    apartar(j, jefe.position(), 1.2);
                    pista(j, "manojo.pierden");
                }
                jefe.heal(jefe.getMaxHealth() * 0.03F);
                jefe.iniciar(Accion.NINGUNA);
            }
        }

        private void soltarPulso(Circulo c) {
            if (pulso) sinFaenas(c);
            pulso = false;
        }

        private void recogerTodo(Circulo c) {
            soltarPulso(c);
            deshacer();
            for (Brote b : brotes) if (b.mano != null) b.mano.discard();
            brotes.clear();
            olas = 0;
            ultimoEnX = null;
            vara = false;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            recogerTodo(c);
            if (!todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Furioso && e.isAlive()) e.vencer(todos.get(0));
        }

        @Override public void acabar(Circulo c) { recogerTodo(c); }

        @Override
        protected Escena escena(Circulo c, Manojo jefe) {
            // vuelve a su sitio con la pantalla en negro: allí no estorban ni el muro ni la columna
            Vec3 casa = casa(c);
            jefe.teleportTo(casa.x, casa.y, casa.z);
            Foro f = new Foro(c, jefe, new Vec3(0, 0, -1)).firme();
            Vista lejos = Vista.de(f.entre(5.6, 4.2, 10, 0, 2.6, 0.8, 1.8, 3.4, 11, 0, 2.6, 0.8)), izquierda = Vista.de(f.fijo(-4.6, 2.4, 8.4, 0, 2.2, 1.6)),
                    derecha = Vista.de(f.fijo(4.6, 2.2, 8.4, 0, 2.2, 1.6)), abajo = Vista.de(f.fijo(-2.4, 1, 9, 0, 2.8, 0.8)), palma = Vista.de(f.fijo(1.4, 3.8, 8.6, 0, 4, 0.2));
            return Escena.de("quinto.manojo",
                    Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 0.9, 4.4)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    Paso.toma(28).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.WARDEN_ROAR, 0.6F)),
                    // una se lleva a Daniel, y otra a David
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izquierda),
                    Paso.toma(14).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.ESQUIVA)).al(6, m -> f.golpe(SoundEvents.DROWNED_HURT_WATER, 0.6F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.6F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    // tiran de ellos todas a la vez, y ellos, el uno del otro
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(abajo),
                    Paso.toma(20).con(abajo).alEmpezar(m -> f.los(m, Movimiento.TIRAR)).al(9, m -> {
                        f.golpe(SoundEvents.SLIME_BLOCK_BREAK, 0.5F);
                        jefe.posar(Accion.ATURDIDO);
                    }),
                    Paso.cadaUno(Mando.pulsar(Boton.SALTO), Mando.pulsar(Boton.GOLPE)).con(palma),
                    Paso.toma(24).con(palma).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.5F);
                        Efecto.sobre(jefe, Efecto.Clase.NOMBRE_ROTO, 1.8F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.3, 1.8, 8.2, 0, 1.6, 3.4), 16, "manojo.1.daniel", "manojo.2.david", "manojo.3.daniel"));
        }
    }
}
