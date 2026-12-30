package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Comico;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Madre;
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
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del octavo círculo. */
public final class JefesOctavo {
    private JefesOctavo() {}

    static void apuntar() {
        Ganchos.accion("comicos", Comedia::new);
        Ganchos.accion("madre", Cena::new);
        Ganchos.accion("sierpe", SierpeOctavo::new);
    }

    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }

    // --- Los tres de la careta --------------------------------------------------------------------------------

    /**
     * «java comicos» (con tres en la oleada): solo le duele al que lleva la careta. A golpes fuertes, o con un parry, se le escapa; sube, y cae lejos de quien se la ha
     * quitado: la tiene que coger el otro hermano. Si la coge, se vienen abajo los tres. En la segunda fase, dónde va a caer solo lo ve quien la ha hecho saltar.
     */
    public static final class Comedia extends Pelea<Comico> {
        static final int VUELO = 60, VUELO_A_CIEGAS = 90, CAE = 16;
        static final double COGE = 2.3;
        private static final double ALTO = 15;

        private final List<Comico> todos = new ArrayList<>();
        private final List<String> frases = new ArrayList<>();
        private Comico lleva;
        private ServerPlayer tira;
        private Vec3 desde, cae;
        private int vuelo, dura;
        private Display.BlockDisplay careta;

        Comedia() { super(Comico.class); }

        // --- Para las pruebas
        public Vec3 cae() { return cae; }

        @Override protected boolean vale(Comico v) { return !v.esCopia(); }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> hermanos) {
            if (todos.size() < Comico.CUANTOS) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Comico v && !todos.contains(v)) {
                v.ser(todos.size() % Comico.CUANTOS);
                if (!todos.isEmpty()) v.copiar(todos.get(0));
                todos.add(v);
            }
            return super.tick(c, hermanos);
        }

        @Override
        protected void presentar(Circulo c, List<ServerPlayer> hermanos) {
            entregar(todos.get(0));
            frases.addAll(List.of("comicos.1.barba", "comicos.2.gracioso"));
            String mencia = c.progreso().decision(EscenasSegundo.MENCIA), ines = c.progreso().decision(EscenasTercero.INES);
            if (EscenasSegundo.BAILE.equals(mencia)) frases.add("comicos.mencia.dama");
            // de esto no hacen chistes ni ellos
            if (EscenasTercero.NUEVE.equals(ines)) frases.add("comicos.ines.barba");
        }

        private void entregar(Comico v) {
            lleva = v;
            for (Comico o : todos) o.poner(o == v);
            if (v == null) return;
            v.playSound(SoundEvents.WITCH_CELEBRATE, 1.4F, v.tono());
            Efecto.sobre(v, Efecto.Clase.LUZ, 20);
        }

        @Override protected int habla() { return 21 + 90 * frases.size(); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> hermanos) {
            if (reloj > 20 && (reloj - 21) % 90 == 0 && (reloj - 21) / 90 < frases.size()) for (ServerPlayer j : hermanos) Voces.decir(j, frases.get((reloj - 21) / 90));
            for (Comico v : todos) {
                Foro.soltar(v);
                if (v == jefe || !v.isAlive()) continue;
                if (v.accion() == Accion.RENDIDO) v.rehacerse(0);
                if (v.fase() < jefe.fase() && v.libre()) v.cambiarDeFase();
            }
            boolean dos = Reglas.enPie(hermanos);
            for (Comico v : todos) v.arropar(dos);
            if (jefe.accion() == Accion.CAMBIAR || !dos) {
                if (careta != null) recoger(c);
                if (!dos && reloj % 10 == 0) for (ServerPlayer j : hermanos) pista(j, "comicos.solo");
                return;
            }
            if (careta != null) {
                volar(c, hermanos);
                return;
            }
            if (rotos()) {
                if (reloj % 10 == 0) for (ServerPlayer j : hermanos) pista(j, "comicos.rotos");
                return;
            }
            // al levantarse, la lleva otro
            if (lleva == null) entregar(todos.get(c.azar().nextInt(todos.size())));
            ServerPlayer j = lleva.gastarSuelta();
            if (j != null && hermanos.contains(j)) lanzar(c, hermanos, j);
            else if (reloj % 10 == 0 && reloj % 300 < 170) for (ServerPlayer x : hermanos) pista(x, "comicos.careta");
        }

        private boolean rotos() { return lleva == null && todos.stream().anyMatch(v -> v.isAlive() && (v.sePuedeRematar() || v.accion() == Accion.REMATADO)); }

        private void lanzar(Circulo c, List<ServerPlayer> hermanos, ServerPlayer j) {
            ServerPlayer coge = otro(hermanos, j.getUUID());
            if (coge == null) return;
            tira = j;
            cae = sitio(c, j, coge);
            desde = lleva.position().add(0, lleva.getBbHeight() - 0.4, 0);
            lleva.poner(false);
            vuelo = 0;
            dura = Math.round((jefe.fase() > 1 ? VUELO_A_CIEGAS : VUELO) * Math.max(1, jefe.dificultad().espera));
            careta = Gentio.figura(c, Registros.CARETA.get().de(Direction.SOUTH, 0), desde, 1.5F, 2);
            Reglas.sonar(c, desde, SoundEvents.SHIELD_BREAK, 1.2F, 1.4F);
            Reglas.sonar(c, desde, SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 0.6F);
            Efecto.sobre(coge, Efecto.Clase.LLAMADO, 0, 1, 40);
        }

        /** Lejos de quien la ha hecho saltar, y a unos pasos del otro: que tenga que correr, y que llegue. */
        private static Vec3 sitio(Circulo c, ServerPlayer j, ServerPlayer coge) {
            Vec3 mejor = coge.position();
            double nota = Double.MAX_VALUE;
            for (long l : c.campo().claros) {
                Vec3 p = Vec3.atBottomCenterOf(BlockPos.of(l).offset(c.origen()));
                if (Math.abs(p.y - coge.getY()) > 1.6) continue;
                double mal = Math.abs(lejos(p, coge.position()) - 7) + Math.max(0, 6 - lejos(p, j.position())) * 2 + c.azar().nextDouble() * 3;
                if (mal < nota) {
                    nota = mal;
                    mejor = p;
                }
            }
            return mejor;
        }

        private void volar(Circulo c, List<ServerPlayer> hermanos) {
            ServerPlayer coge = hermanos.contains(tira) ? otro(hermanos, tira.getUUID()) : null;
            if (coge == null) {
                recoger(c);
                return;
            }
            vuelo++;
            boolean privado = jefe.fase() > 1;
            Hermano h = Hermano.de(coge);
            if (vuelo % 4 == 1) for (ServerPlayer j : hermanos) if (!privado || j == tira)
                Paquetes.enviar(j, new Efecto(Efecto.Clase.FOCO, h == Hermano.SEPULTURERO ? 1 : 2, (float) cae.x, (float) cae.y + 0.1F, (float) cae.z, lejos(coge.position(), cae) <= COGE ? 1 : 0, (float) COGE, 8));
            // arriba se pierde entre las sogas; hasta el final no se ve por dónde baja
            Vec3 p = vuelo < 14 ? desde.add(0, ALTO * vuelo / 14, 0) : vuelo < dura - CAE ? new Vec3(privado ? desde.x : cae.x, desde.y + ALTO, privado ? desde.z : cae.z)
                    : new Vec3(cae.x, cae.y + 0.8 + ALTO * (dura - vuelo) / CAE, cae.z);
            careta.setPos(p);
            careta.setYRot(vuelo * 34);
            if (vuelo % 10 == 0) {
                Reglas.sonar(c, cae, SoundEvents.NOTE_BLOCK_HAT.value(), privado ? 0 : 1.6F, 0.6F + vuelo / (float) dura);
                for (ServerPlayer j : hermanos) pista(j, j == tira ? privado ? "comicos.guia" : "comicos.otro" : privado ? "comicos.pregunta" : "comicos.coge");
            }
            if (vuelo < dura) return;
            boolean bien = !Caidos.caido(coge) && lejos(coge.position(), cae) <= COGE && Math.abs(coge.getY() - cae.y) < 2.5;
            quitar();
            if (bien) {
                lleva = null;
                Combate.representar(coge, Movimiento.CONJURO);
                Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, cae.add(0, 1.4, 0), 1.2F);
                Reglas.sonar(c, cae, SoundEvents.GLASS_BREAK, 2, 0.6F);
                Reglas.sonar(c, cae, SoundEvents.BELL_BLOCK, 1.6F, 1.2F);
                todos.forEach(Comico::desplomarse);
                for (ServerPlayer j : hermanos) pista(j, "comicos.rotos");
            } else {
                // la coge el que tenga más cerca, y se ríen los tres
                Vec3 q = cae;
                Reglas.sonar(c, q, SoundEvents.WITCH_CELEBRATE, 2, 0.8F);
                entregar(todos.stream().filter(v -> v.isAlive() && v != lleva).min(Comparator.comparingDouble(v -> v.position().distanceToSqr(q))).orElse(jefe));
                jefe.heal(jefe.getMaxHealth() * 0.02F);
                todos.forEach(Comico::azuzar);
                for (ServerPlayer j : hermanos) pista(j, "comicos.mal");
            }
            cae = null;
        }

        private void quitar() {
            if (careta != null) careta.discard();
            careta = null;
            tira = null;
        }

        /** Se corta el vuelo: vuelve a quien la llevaba. */
        private void recoger(Circulo c) {
            quitar();
            cae = null;
            if (lleva != null && lleva.isAlive()) entregar(lleva);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> hermanos) {
            if (careta != null) recoger(c);
            for (Comico v : todos) {
                Foro.soltar(v);
                if (v != jefe && v.isAlive() && v.accion() != Accion.RENDIDO) v.rendir();
            }
        }

        @Override public void acabar(Circulo c) { quitar(); }

        @Override
        protected Escena escena(Circulo c, Comico jefe) {
            Foro f = new Foro(c, jefe).firme();
            List<Comico> otros = todos.stream().filter(v -> v != jefe && v.isAlive()).toList();
            Vista lejos = Vista.de(f.entre(-5, 3.4, 7.4, 0, 1.5, 0.6, -1, 2.6, 8, 0, 1.6, 0.6)), izquierda = Vista.de(f.fijo(-3, 2.2, 6.4, 0.2, 1.5, 0.6)),
                    derecha = Vista.de(f.fijo(3, 2.2, 6.4, -0.2, 1.5, 0.6)), cara = Vista.de(f.fijo(0.2, 1.9, 5.8, 0, 1.8, 0.2));
            return Escena.de("octavo.comicos",
                    Paso.toma(18).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 1.7, 2);
                        for (Comico v : todos) v.poner(v == jefe);
                        for (int i = 0; i < otros.size(); i++) {
                            f.poner(otros.get(i), i == 0 ? -2.8 : 2.8, -0.8);
                            otros.get(i).setNoAi(true);
                            otros.get(i).posar(Accion.CONJURAR);
                        }
                    }),
                    Paso.toma(22).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE_IMPARABLE, SoundEvents.WITCH_CELEBRATE, 0.7F)),
                    // uno por cada lado de la careta
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(cara),
                    Paso.toma(14).con(cara).alEmpezar(m -> {
                        f.los(m, Movimiento.SUJETAR);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(cara),
                    Paso.toma(16).con(cara).alEmpezar(m -> {
                        f.golpe(SoundEvents.SHIELD_BREAK, 0.8F);
                        for (Comico v : todos) v.poner(false);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    // los otros dos se la quieren quitar
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.mantener(Boton.GUARDIA, 20)).con(izquierda),
                    Paso.toma(20).con(izquierda).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO);
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                    }).al(8, m -> {
                        f.golpe(SoundEvents.BAMBOO_WOOD_BREAK, 0.6F);
                        for (Comico v : otros) v.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(26).con(derecha).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(12, m -> {
                        f.golpe(SoundEvents.GLASS_BREAK, 0.5F);
                        for (Comico v : todos) v.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(-1.6, 1.8, 7.2, 0, 1.4, 0), 12, "comicos.3.barba", "comicos.4.daniel", "comicos.5.gracioso"),
                    Lectura.toma(f.fijo(0, 2, 8, 0, 1.5, 1.6), 18, "comicos.6.david"));
        }
    }

    // --- La de la mesa puesta ---------------------------------------------------------------------------------

    /**
     * «java madre»: entera, casi nada le duele. Llama a uno a la mesa y un hilo tira de él hacia una silla: si aguanta con el hilo tirante, el otro lo corta desde la
     * silla y a ella se le sueltan las puntadas; si se sienta, hay que levantarlo. En la segunda fase también los cose juntos y corre a abrazarlos: si pasa por
     * en medio con el hilo tirante, tropieza. Decisión «octavo.cena/hermano»: quien se queda («quedarse») empieza ya sentado; si son los dos, con media vida.
     */
    public static final class Cena extends Pelea<Madre> {
        static final String CENA = "octavo.cena", QUEDARSE = "quedarse";
        public static final int LLAMA = 34, COSE = 44, TIRA = 340, SENTADO = 170, CORTES = 3;
        /** Con menos, el hilo está flojo; con más, tira de los dos. */
        static final double TIRANTE = 6, LARGO = 13;
        private static final int CADA = 190, PRIMERA = 90, TROPIEZOS = 3;
        private static final int[][] SITIOS = {{10, -5}, {-10, -5}, {9, -15}, {-9, -15}};

        private int turno, proxima = PRIMERA, llamada, tiempo, cortes, carrera, intentos;
        private boolean coser, sentado, cosidos;
        private ServerPlayer preso;
        private Vec3 silla;
        private Display.BlockDisplay mueble;

        Cena() { super(Madre.class); }

        // --- Para las pruebas
        public ServerPlayer preso() { return preso; }
        public Vec3 silla() { return silla; }
        public boolean sentado() { return sentado; }
        public boolean cosidos() { return cosidos; }

        @Override
        protected void presentar(Circulo c, List<ServerPlayer> todos) {
            List<ServerPlayer> cenan = todos.stream().filter(j -> c.progreso().es(CENA, Hermano.de(j), QUEDARSE)).toList();
            if (cenan.size() > 1) for (ServerPlayer j : cenan) j.setHealth(Math.min(j.getHealth(), j.getMaxHealth() / 2));
            else if (cenan.size() == 1 && Reglas.enPie(todos)) {
                atar(c, cenan.get(0));
                sentar(c, todos);
            }
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            String cenaron = todos.stream().allMatch(j -> c.progreso().es(CENA, Hermano.de(j), QUEDARSE)) ? "madre.6" : "madre.1";
            if (reloj == 21) for (ServerPlayer j : todos)
                Voces.decir(j, c.progreso().es(EscenasCuarto.EMPENO, Hermano.de(j), EscenasCuarto.VOZ) ? cenaron + ".quien" : cenaron + ".madre");
            boolean dos = Reglas.enPie(todos);
            jefe.arropar(dos);
            if (!dos || jefe.accion() == Accion.CAMBIAR || jefe.sePuedeRematar() || jefe.accion() == Accion.REMATADO || preso != null && !todos.contains(preso)) {
                dejar(c);
                if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!dos) pista(j, "madre.solo");
                return;
            }
            if (jefe.descosida()) {
                if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, "madre.descosida");
                return;
            }
            if (preso != null) {
                if (sentado) comer(c, todos);
                else tirar(c, todos);
            } else if (cosidos) enhebrados(c, todos);
            else if (llamada > 0) llamar(c, todos);
            else if (--proxima <= 0 && jefe.llamar()) {
                coser = jefe.fase() > 1 && turno % 2 == 0;
                llamada = coser ? COSE : LLAMA;
                Reglas.sonar(c, jefe.position(), SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 2, 0.5F);
                if (coser) for (ServerPlayer j : todos) Efecto.sobre(jefe, Efecto.Clase.HILO, 2, j.getId(), COSE);
                else Efecto.sobre(elegido(todos), Efecto.Clase.LLAMADO, 0, 1, LLAMA + 20);
            } else if (reloj % 10 == 0 && reloj % 260 < 130) for (ServerPlayer j : todos) pista(j, "madre.entera");
        }

        private ServerPlayer elegido(List<ServerPlayer> todos) { return todos.get(turno / (jefe.fase() > 1 ? 2 : 1) % todos.size()); }

        private void llamar(Circulo c, List<ServerPlayer> todos) {
            if (!jefe.llamando()) {
                // la han interrumpido
                llamada = 0;
                proxima = 60;
                Efecto.sobre(jefe, Efecto.Clase.HILO, 0, 0, 0);
                return;
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, coser ? "madre.cose" : j == elegido(todos) ? "madre.llama" : "madre.llama.otro");
            if (--llamada > 0) return;
            jefe.acabarLlamada();
            ServerPlayer j = elegido(todos);
            turno++;
            if (!coser) {
                atar(c, j);
                return;
            }
            Efecto.sobre(jefe, Efecto.Clase.HILO, 0, 0, 0);
            cosidos = true;
            carrera = 60;
            intentos = 0;
            for (ServerPlayer x : todos) Reglas.sonar(c, x.position(), SoundEvents.CROSSBOW_LOADING_END.value(), 1, 0.7F);
        }

        // --- La silla

        private void atar(Circulo c, ServerPlayer j) {
            Vec3 mejor = null;
            for (int[] s : SITIOS) {
                Vec3 p = Reglas.Desprendimiento.claro(c, Vec3.atBottomCenterOf(new BlockPos(c.campo().x + s[0], c.campo().y + 1, c.campo().z + s[1]).offset(c.origen())));
                if (mejor == null || Math.abs(lejos(p, j.position()) - 12) < Math.abs(lejos(mejor, j.position()) - 12)) mejor = p;
            }
            preso = j;
            silla = mejor;
            sentado = false;
            tiempo = cortes = 0;
            mueble = Gentio.figura(c, Registros.SILLA.get().de(Direction.NORTH, 0), silla, 1.7F, 2);
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, silla, 1.2F);
            Reglas.sonar(c, silla, SoundEvents.WOOD_PLACE, 2, 0.5F);
            Hermano libre = Hermano.de(j) == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO;
            c.dar(libre, new Faena(silla, 2.9F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.silla"), true, x -> cortar(c, x)));
        }

        private void tirar(Circulo c, List<ServerPlayer> todos) {
            tiempo++;
            // va a por el que está libre: que no lo tenga fácil para llegar
            jefe.atender(otro(todos, preso.getUUID()));
            Vec3 d = silla.subtract(preso.position()).multiply(1, 0, 1);
            double l = d.length();
            boolean tirante = l > TIRANTE;
            if (tiempo % 5 == 0) Efecto.sobre(preso, Efecto.Clase.HILO, tirante ? 1 : 0, mueble.getId(), 12);
            if (l < 1.4) {
                sentar(c, todos);
                return;
            }
            Vec3 v = d.normalize().scale(0.045 + 0.055 * Math.min(1, tiempo / 220.0));
            Paquetes.enviar(preso, new Paquetes.Empuje((float) v.x, (float) v.z));
            if (tiempo % 24 == 0) Reglas.sonar(c, silla, SoundEvents.TRIPWIRE_CLICK_ON, 1.6F, tirante ? 1.2F : 0.7F);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, j == preso ? "madre.aguanta" : tirante ? "madre.corta" : "madre.flojo");
            if (tiempo > TIRA) soltar(c);
        }

        private void sentar(Circulo c, List<ServerPlayer> todos) {
            sentado = true;
            tiempo = cortes = 0;
            preso.teleportTo(silla.x, silla.y, silla.z);
            Efecto.sobre(preso, Efecto.Clase.HILO, 0, 0, 0);
            Reglas.sonar(c, silla, SoundEvents.WOOD_HIT, 2, 0.5F);
            for (ServerPlayer j : todos) pista(j, j == preso ? "madre.sentado" : "madre.levanta");
        }

        private void comer(Circulo c, List<ServerPlayer> todos) {
            tiempo++;
            jefe.atender(otro(todos, preso.getUUID()));
            if (tiempo % 5 == 1) {
                preso.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 9, true, false, false));
                if (lejos(preso.position(), silla) > 0.8) preso.teleportTo(silla.x, silla.y, silla.z);
            }
            float dano = 2 * jefe.dificultad().dano;
            if (tiempo % 34 == 0) {
                Reglas.sonar(c, silla, SoundEvents.GENERIC_EAT, 1.6F, 0.7F);
                if (preso.getHealth() > dano + 1) preso.hurt(preso.damageSources().generic(), dano);
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, j == preso ? "madre.sentado" : "madre.levanta");
            if (tiempo < SENTADO) return;
            jefe.heal(jefe.getMaxHealth() * 0.03F);
            Efecto.sobre(jefe, Efecto.Clase.LUZ, 20);
            for (ServerPlayer j : todos) pista(j, "madre.postre");
            soltar(c);
        }

        private void cortar(Circulo c, ServerPlayer x) {
            if (preso == null || x == preso || Caidos.caido(x)) return;
            Combate.representar(x, Hermano.de(x) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
            if (sentado) {
                Reglas.sonar(c, silla, SoundEvents.WOOD_HIT, 1.8F, 0.7F + 0.2F * cortes);
                Efecto.en(c.mundo(), Efecto.Clase.TIERRA, silla, 0.8F);
                if (++cortes >= CORTES) soltar(c);
                return;
            }
            if (lejos(preso.position(), silla) <= TIRANTE) {
                Reglas.sonar(c, silla, SoundEvents.WOOL_HIT, 1.6F, 0.8F);
                pista(x, "madre.flojo");
                return;
            }
            Reglas.sonar(c, silla, SoundEvents.TRIPWIRE_DETACH, 2, 0.6F);
            soltar(c);
            jefe.descoser();
            for (ServerPlayer j : c.hermanos()) pista(j, "madre.descosida");
        }

        /** La silla se hace astillas, y cada uno por su lado. */
        private void soltar(Circulo c) {
            if (preso == null) return;
            Efecto.sobre(preso, Efecto.Clase.HILO, 0, 0, 0);
            preso.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            c.dar(Hermano.SEPULTURERO, null);
            c.dar(Hermano.CAMPANERO, null);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, silla.add(0, 0.8, 0), 0.8F);
            Reglas.sonar(c, silla, SoundEvents.WOOD_BREAK, 1.8F, 0.6F);
            if (mueble != null) mueble.discard();
            mueble = null;
            preso = null;
            silla = null;
            sentado = false;
            if (jefe != null) jefe.atender(null);
            proxima = CADA;
            if (jefe != null) proxima = Math.round(CADA * jefe.dificultad().espera);
        }

        // --- Cosidos el uno al otro

        private void enhebrados(Circulo c, List<ServerPlayer> todos) {
            ServerPlayer a = todos.get(0), b = todos.get(1);
            Vec3 d = b.position().subtract(a.position()).multiply(1, 0, 1);
            double l = d.length();
            boolean tirante = l > TIRANTE;
            if (reloj % 5 == 0) Efecto.sobre(a, Efecto.Clase.HILO, tirante ? 1 : 0, b.getId(), 12);
            if (l > LARGO) {
                Vec3 v = d.normalize().scale(0.07);
                Paquetes.enviar(a, new Paquetes.Empuje((float) v.x, (float) v.z));
                Paquetes.enviar(b, new Paquetes.Empuje((float) -v.x, (float) -v.z));
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, jefe.accion() == Accion.CARGA ? tirante ? "madre.quietos" : "madre.separense" : "madre.cosidos");
            if (jefe.accion() == Accion.CARGA) {
                if (jefe.corriendo() && tirante && !jefe.cogio() && cruza(a.position(), d, l)) {
                    descoserlos(c);
                    Reglas.sonar(c, jefe.position(), SoundEvents.TRIPWIRE_DETACH, 2, 0.5F);
                    Efecto.sobre(jefe, Efecto.Clase.PISOTON, 1.6F);
                    jefe.descoser();
                    for (ServerPlayer j : todos) pista(j, "madre.descosida");
                }
                return;
            }
            if (jefe.gastarPaso()) {
                for (ServerPlayer j : todos) pista(j, jefe.cogio() ? "madre.abrazo" : "madre.pasa");
                carrera = 80;
                if (++intentos >= TROPIEZOS) {
                    jefe.heal(jefe.getMaxHealth() * 0.03F);
                    descoserlos(c);
                }
                return;
            }
            if (--carrera <= 0 && jefe.abrazar(a.position().lerp(b.position(), 0.5))) for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, Madre.ARRANQUE);
        }

        /** Pasa sobre el hilo, y no por donde está ninguno de los dos. */
        private boolean cruza(Vec3 a, Vec3 d, double l) {
            Vec3 v = jefe.position().subtract(a);
            double k = (v.x * d.x + v.z * d.z) / (l * l);
            return k > 0.15 && k < 0.85 && Math.abs(v.x * d.z - v.z * d.x) / l < 1.1;
        }

        private void descoserlos(Circulo c) {
            if (!cosidos) return;
            cosidos = false;
            for (ServerPlayer j : c.hermanos()) Efecto.sobre(j, Efecto.Clase.HILO, 0, 0, 0);
            proxima = Math.round(CADA * jefe.dificultad().espera);
        }

        private void dejar(Circulo c) {
            soltar(c);
            descoserlos(c);
            if (llamada > 0) {
                llamada = 0;
                jefe.acabarLlamada();
                Efecto.sobre(jefe, Efecto.Clase.HILO, 0, 0, 0);
            }
            proxima = Math.max(proxima, 60);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            jefe.coserse();
            jefe.quitarCara(false);
            dejar(c);
        }

        @Override public void acabar(Circulo c) { if (jefe != null) dejar(c); }

        @Override
        protected Escena escena(Circulo c, Madre jefe) {
            Foro f = new Foro(c, jefe).firme();
            boolean recuerda = !c.progreso().es(EscenasCuarto.EMPENO, Hermano.CAMPANERO, EscenasCuarto.VOZ);
            Vista lejos = Vista.de(f.entre(5.4, 4, 7.4, 0, 2, 0.4, 1.4, 3, 8.6, 0, 2.2, 0.4)), izquierda = Vista.de(f.fijo(-3.4, 3, 6.8, 0.2, 2.2, 0.4)),
                    derecha = Vista.de(f.fijo(3.4, 3, 6.8, -0.2, 2.2, 0.4)), abajo = Vista.de(f.fijo(0.4, 1, 7, 0, 2.6, 0.2));
            return Escena.de("octavo.madre",
                    Paso.toma(18).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 2, 2.3);
                        jefe.quitarCara(false);
                    }),
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.CONJURAR, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 0.5F)),
                    // la aguja viene despacio: hay que pararla entre los dos
                    Paso.aLaVez(Mando.mantener(Boton.GUARDIA, 24)).con(abajo),
                    Paso.toma(16).con(abajo).alEmpezar(m -> {
                        f.los(m, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1.2F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.ACCION)).con(derecha),
                    Paso.toma(18).con(derecha).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.SUJETAR)).al(8, m -> f.golpe(SoundEvents.TRIPWIRE_DETACH, 0.6F)),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda),
                    Paso.toma(20).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(8, m -> {
                        f.golpe(SoundEvents.SHEEP_SHEAR, 0.5F);
                        jefe.posar(Accion.ESCRIBIR);
                    }),
                    // tiran del hilo que le sujeta la cara
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(abajo),
                    Paso.toma(34).con(abajo).alEmpezar(m -> f.los(m, Movimiento.SUJETAR)).al(10, m -> {
                        f.golpe(SoundEvents.SHEEP_SHEAR, 0.4F);
                        jefe.quitarCara(true);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.5, 2.2, 7, 0, 2.2, 0.6), 24, "madre.2.madre"),
                    Lectura.toma(f.fijo(0, 2, 8.2, 0, 1.6, 1.8), 24, "madre.3.daniel", recuerda ? "madre.4.david" : "madre.5.david"));
        }
    }
}
