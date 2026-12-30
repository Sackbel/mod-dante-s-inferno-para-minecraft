package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Inquisidor;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.entidad.Voz;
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
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del sexto círculo. */
final class JefesSexto {
    private static final Hermano[] DOS = {Hermano.SEPULTURERO, Hermano.CAMPANERO};

    private JefesSexto() {}

    static void apuntar() {
        Ganchos.accion("inquisidor", Interrogatorio::new);
        Ganchos.accion("voces", Coral::new);
        Ganchos.accion("papa", PapaSexto::new);
    }

    private static double lejos(Entity e, Vec3 p) { return e.position().subtract(p).horizontalDistance(); }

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

    // --- El que pregunta ------------------------------------------------------------------------------------

    /**
     * «java inquisidor»: señala a uno y no lo suelta. Ese tiene que llevarlo hasta un cirio, y el otro, encenderlo: solo junto a la llama no se le cierran las
     * heridas. En la segunda fase vuelca cera sobre el señalado, y su hermano lo saca a golpes del molde antes de que cuaje.
     */
    static final class Interrogatorio extends Pelea<Inquisidor> {
        static final double ALUMBRA = 5.5;
        static final int ARDE = 200, DESCANSA = 70, CUAJA = 220, HACEN_FALTA = 12;
        private static final int GOLPE = 3, FORCEJEOS = 6, ENTRE = 6, INSISTE = 560, PRIMERO = 90, CADA = 420, AVISO_GOTA = 24;
        private static final float RADIO_GOTA = 1.9F;
        private static final int[][] SITIOS = {{8, 7}, {-8, 7}, {8, -7}, {-8, -7}};
        private static final String[] PREGUNTAS = {"interroga.1.inquisidor", "interroga.2.inquisidor"};

        private record Gota(Vec3 p, int cae) {}

        private final List<BlockPos> cirios = new ArrayList<>();
        private final List<Vec3> pies = new ArrayList<>();
        private final List<Gota> gotas = new ArrayList<>();
        private ServerPlayer senalado, preso;
        private int turno, desde, encendido = -1, ultimo = -1, arde, descansa = DESCANSA, ofrecido = -1;
        private Hermano enciende;
        private int vuelca = PRIMERO, cuaja, fuerza, forcejeos, golpeado, forcejeado;
        private Display molde;

        Interrogatorio() { super(Inquisidor.class); }

        // --- Para las pruebas
        ServerPlayer senalado() { return senalado; }
        ServerPlayer preso() { return preso; }
        int encendido() { return encendido; }

        @Override
        protected void presentar(Circulo c, List<ServerPlayer> todos) {
            for (int[] s : SITIOS) {
                BlockPos p = new BlockPos(c.campo().x + s[0], c.campo().y + 1, c.campo().z + s[1]);
                cirios.add(p);
                pies.add(Vec3.atBottomCenterOf(p.offset(c.origen())));
                c.bloque(p.getX(), p.getY(), p.getZ(), Registros.CIRIO.get().de(Direction.NORTH, 3));
                Efecto.en(c.mundo(), Efecto.Clase.TIERRA, pies.get(pies.size() - 1), 0.8F);
            }
        }

        @Override protected int habla() { return 21 + 80 * PREGUNTAS.length; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            if (reloj > 20 && (reloj - 21) % 80 == 0 && (reloj - 21) / 80 < PREGUNTAS.length) for (ServerPlayer j : todos) Voces.decir(j, PREGUNTAS[(reloj - 21) / 80]);
            caerGotas(c, todos);
            if (jefe.accion() == Accion.CAMBIAR) soltarPreso(c);
            boolean dos = Reglas.enPie(todos);
            if (!dos) {
                // sin su hermano no hay reparto que valga: el que queda, enciende
                soltarPreso(c);
                senalar(null);
            } else if (senalado == null || !todos.contains(senalado) || reloj - desde > INSISTE && preso == null && encendido < 0) senalar(todos.get(turno++ % todos.size()));
            llama(c, todos);
            ServerPlayer v = jefe.gastarVaciado();
            if (v != null && dos && preso == null) vaciar(c, v);
            if (preso != null) {
                cuajar(c, todos);
                return;
            }
            if (jefe.gastarGota()) for (ServerPlayer j : todos) if (jefe.fase() > 1 || j == jefe.getTarget()) soltarGota(c, j);
            if (dos && jefe.fase() > 1) {
                if (vuelca > 0) vuelca--;
                if (vuelca == 0 && jefe.volcar(senalado)) {
                    vuelca = Math.round(CADA * jefe.dificultad().espera);
                    for (ServerPlayer j : todos) pista(j, j == senalado ? "inquisidor.vuelca" : "inquisidor.vuelca.otro");
                }
            }
            if (reloj % 10 == 0 && jefe.accion() != Accion.CONJURAR) for (ServerPlayer j : todos) consejo(j);
        }

        private void consejo(ServerPlayer j) {
            if (jefe.accion() == Accion.CAMBIAR) return;
            if (jefe.blando() || jefe.sePuedeRematar()) pista(j, "inquisidor.blando");
            else if (senalado == null) pista(j, "inquisidor.solo");
            else if (encendido >= 0) pista(j, j == senalado ? "inquisidor.trae" : "inquisidor.trae.otro");
            else if (j == senalado) pista(j, "inquisidor.senalado");
            else pista(j, descansa > 0 ? "inquisidor.cierra" : "inquisidor.enciende");
        }

        private void senalar(ServerPlayer j) {
            if (senalado == j) return;
            senalado = j;
            desde = reloj;
            jefe.atender(j);
            if (j == null) return;
            Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, 70);
            j.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.2F, 0.6F);
        }

        // --- La llama

        private void llama(Circulo c, List<ServerPlayer> todos) {
            if (encendido >= 0) {
                Vec3 p = pies.get(encendido);
                if (reloj % 5 == 0) c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y + 1.8, p.z, 3, 0.15, 0.25, 0.15, 0.01);
                // hasta dónde llega el calor
                if (reloj % 10 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, p, arde / (float) ARDE, (float) ALUMBRA, 14);
                if (lejos(jefe, p) < ALUMBRA && jefe.accion() != Accion.CAMBIAR) jefe.ablandar(24);
                if (--arde > 0) return;
                apagar(c);
                // y ahora, a por el otro
                if (Reglas.enPie(todos)) senalar(todos.get(turno++ % todos.size()));
                return;
            }
            if (descansa > 0) descansa--;
            if (descansa > 0 || preso != null) return;
            ServerPlayer j = todos.stream().filter(x -> x != senalado && !Caidos.caido(x)).findFirst().orElse(null);
            if (j == null) {
                retirar(c);
                return;
            }
            if (ofrecido >= 0 && enciende == Hermano.de(j)) {
                if (reloj % 10 == 0) c.mundo().sendParticles(ParticleTypes.END_ROD, pies.get(ofrecido).x, pies.get(ofrecido).y + 3, pies.get(ofrecido).z, 4, 0.15, 0.8, 0.15, 0.01);
                return;
            }
            retirar(c);
            // ni el de antes ni el que tenga él al lado: hay que traerlo
            int mejor = -1;
            for (int i = 0; i < pies.size(); i++) if (i != ultimo && (mejor < 0 || lejos(jefe, pies.get(i)) > lejos(jefe, pies.get(mejor)))) mejor = i;
            ofrecido = mejor;
            enciende = Hermano.de(j);
            c.dar(enciende, new Faena(pies.get(mejor), 2.6F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.encender"), true, x -> encender(c, x)));
        }

        private void retirar(Circulo c) {
            if (ofrecido >= 0) c.dar(enciende, null);
            ofrecido = -1;
        }

        private void encender(Circulo c, ServerPlayer j) {
            if (ofrecido < 0 || encendido >= 0 || Caidos.caido(j)) return;
            encendido = ofrecido;
            retirar(c);
            arde = ARDE;
            pintar(c, encendido, 0);
            Combate.representar(j, Movimiento.CONJURO);
            Efecto.en(c.mundo(), Efecto.Clase.FUEGO, pies.get(encendido).add(0, 1.6, 0), 0.8F);
            Reglas.sonar(c, pies.get(encendido), SoundEvents.FIRECHARGE_USE, 1.6F, 1.2F);
        }

        private void apagar(Circulo c) {
            if (encendido < 0) return;
            pintar(c, encendido, 3);
            Vec3 p = pies.get(encendido);
            c.mundo().sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 1.8, p.z, 10, 0.15, 0.3, 0.15, 0.02);
            Reglas.sonar(c, p, SoundEvents.FIRE_EXTINGUISH, 1.4F, 0.8F);
            ultimo = encendido;
            encendido = -1;
            descansa = Math.round(DESCANSA * jefe.dificultad().espera);
        }

        private void pintar(Circulo c, int i, int tipo) {
            BlockPos p = cirios.get(i);
            c.bloque(p.getX(), p.getY(), p.getZ(), Registros.CIRIO.get().de(Direction.NORTH, tipo));
        }

        // --- Lo que salpica

        private void soltarGota(Circulo c, ServerPlayer j) {
            Vec3 p = new Vec3(j.getX(), pies.get(0).y, j.getZ());
            gotas.add(new Gota(p, reloj + AVISO_GOTA));
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, p, 0, RADIO_GOTA, AVISO_GOTA);
        }

        private void caerGotas(Circulo c, List<ServerPlayer> todos) {
            for (Gota g : List.copyOf(gotas)) if (reloj >= g.cae) {
                gotas.remove(g);
                Efecto.en(c.mundo(), Efecto.Clase.FUEGO, g.p.add(0, 0.3, 0), 0.7F);
                Efecto.en(c.mundo(), Efecto.Clase.CHARCO, g.p, 0, RADIO_GOTA * 0.8F, 30);
                Reglas.sonar(c, g.p, SoundEvents.HONEY_BLOCK_BREAK, 1.8F, 0.6F);
                for (ServerPlayer j : todos) if (lejos(j, g.p) < RADIO_GOTA && Math.abs(j.getY() - g.p.y) < 2.5 && !Caidos.caido(j) && !Combate.esquivando(j))
                    j.hurt(jefe.damageSources().mobAttack(jefe), 6 * jefe.dificultad().dano);
            }
        }

        // --- El molde

        private void vaciar(Circulo c, ServerPlayer j) {
            apagar(c);
            retirar(c);
            preso = j;
            cuaja = CUAJA;
            fuerza = forcejeos = 0;
            golpeado = forcejeado = reloj;
            Rastrero.sujetar(j);
            ServerPlayer hermano = otro(c.hermanos(), j.getUUID());
            // le llega al pecho: que pueda ver, y que se le vea
            molde = c.utileria(Atrezo.alumbrar(Atrezo.bloque(c.mundo(), j.position(), Registros.CERA.get().defaultBlockState(), new Vector3f(-0.55F, 0, -0.55F), new Vector3f(1.1F, 1.35F, 1.1F)), 12));
            Reglas.sonar(c, j.position(), SoundEvents.HONEY_BLOCK_PLACE, 2, 0.5F);
            jefe.atender(hermano);
            c.dar(Hermano.de(j), new Faena(j.position(), 3, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.forcejear"), false, x -> {
                if (preso != x || reloj - forcejeado < ENTRE) return;
                forcejeado = reloj;
                if (forcejeos++ < FORCEJEOS) resquebrajar(c, 1);
            }));
            if (hermano != null) c.dar(Hermano.de(hermano), new Faena(j.position(), 2.8F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.molde"), true, x -> {
                if (preso == null || x == preso || Caidos.caido(x) || reloj - golpeado < ENTRE + 3) return;
                golpeado = reloj;
                Combate.representar(x, Hermano.de(x) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
                resquebrajar(c, GOLPE);
            }));
        }

        private void resquebrajar(Circulo c, int cuanto) {
            fuerza += cuanto;
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, preso.position().add(0, 0.9, 0), 0.4F + cuanto * 0.1F);
            Reglas.sonar(c, preso.position(), SoundEvents.CALCITE_BREAK, 1.6F, 0.6F + 0.05F * fuerza);
        }

        private void cuajar(Circulo c, List<ServerPlayer> todos) {
            // dentro no le hace falta que además le peguen
            Combate.proteger(preso, 4);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, j == preso ? "inquisidor.preso" : "inquisidor.saca");
            if (cuaja % 20 == 0) Reglas.sonar(c, preso.position(), SoundEvents.WARDEN_HEARTBEAT, 1.4F, 1.4F - 0.8F * cuaja / CUAJA);
            if (fuerza >= HACEN_FALTA) {
                ServerPlayer j = preso;
                soltarPreso(c);
                Combate.proteger(j, 20);
                Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, j.position().add(0, 1, 0), 1.4F);
                Efecto.sobre(j, Efecto.Clase.LUZ, 20);
                Reglas.sonar(c, j.position(), SoundEvents.BELL_BLOCK, 1.6F, 1.2F);
                // aún quemaba: lo que salta le cae a él
                if (jefe.accion() != Accion.CAMBIAR) jefe.ablandar(110);
                for (ServerPlayer x : todos) pista(x, "inquisidor.roto");
            } else if (--cuaja <= 0) {
                ServerPlayer j = preso;
                soltarPreso(c);
                Combate.proteger(j, 0);
                doler(jefe, j, 9);
                Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, j.position().add(0, 1, 0), 1.4F);
                Reglas.sonar(c, j.position(), SoundEvents.GLASS_BREAK, 1.6F, 0.5F);
                jefe.heal(jefe.getMaxHealth() * 0.02F);
            }
        }

        private void soltarPreso(Circulo c) {
            if (preso == null) return;
            Rastrero.soltar(preso);
            for (Hermano h : DOS) c.dar(h, null);
            preso = null;
            if (molde != null) molde.discard();
            molde = null;
            descansa = DESCANSA;
            // le ha costado: la siguiente, al otro
            senalado = null;
            jefe.atender(null);
        }

        private void recoger(Circulo c) {
            soltarPreso(c);
            retirar(c);
            if (jefe != null) {
                apagar(c);
                jefe.atender(null);
            }
            gotas.clear();
            senalado = null;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            recoger(c);
        }

        @Override
        public void acabar(Circulo c) {
            recoger(c);
            for (BlockPos p : cirios) c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            cirios.clear();
        }

        @Override
        protected Escena escena(Circulo c, Inquisidor jefe) {
            Foro f = new Foro(c, jefe).firme();
            Vista lejos = Vista.de(f.entre(-5, 3.8, 6.4, 0, 1.9, 0.2, -1.6, 3, 7.2, 0, 2, 0.2)), izquierda = Vista.de(f.fijo(-4.2, 2.4, 3.8, 0.2, 2, 0.4)),
                    derecha = Vista.de(f.fijo(4.2, 2, 4, -0.2, 2, 0.4)), abajo = Vista.de(f.fijo(-1, 0.9, 5.6, 0, 2.2, 0.2)), cara = Vista.de(f.fijo(0.7, 2.7, 4, 0, 2.7, 0.1));
            return Escena.de("sexto.inquisidor",
                    Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.9)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.EVOKER_PREPARE_ATTACK, 0.6F)),
                    // el hierro va a por David, y Daniel se lo quita de la mano
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.7F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda),
                    Paso.toma(18).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO)).al(7, m -> f.golpe(SoundEvents.HONEY_BLOCK_BREAK, 0.6F)),
                    // uno le sujeta los brazos y otro le arrima la llama
                    Paso.cadaUno(Mando.mantener(Boton.ACCION, 26), Mando.machacar(Boton.ACCION, 14)).con(abajo),
                    Paso.toma(22).con(abajo).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.CONJURO);
                        m.representar(Hermano.CAMPANERO, Movimiento.SUJETAR);
                    }).al(8, m -> {
                        jefe.ablandar(400);
                        jefe.posar(Accion.ATURDIDO);
                        f.golpe(SoundEvents.FIRECHARGE_USE, 0.6F);
                    }),
                    Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(24).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.6F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.5, 2.1, 4.6, 0, 2.6, 0.1), 14, "inquisidor.1.inquisidor", "inquisidor.2.david", "inquisidor.3.inquisidor").alEmpezar(m -> jefe.posar(Accion.NINGUNA)),
                    Lectura.toma(f.fijo(0, 1.9, 6.8, 0, 1.5, 1.4), 12, "inquisidor.4.daniel"));
        }
    }

    // --- Los que cantan --------------------------------------------------------------------------------------

    /**
     * «java voces»: cantan por turnos y hay que callarlos en ese mismo orden, sin que ninguno de los dos calle a dos seguidos. En la segunda fase cada hermano solo
     * oye la mitad, y los que oye uno los tiene que callar el otro: no queda más remedio que decírselo.
     */
    static final class Coral extends Pelea<Voz> {
        static final int COMPAS = 18, REPITE = 130, PLAZO = 620, PERDONA = 12;
        private static final int PRIMERA = 90, CADA = 300, CAE = 90;

        private final List<Voz> todas = new ArrayList<>(), orden = new ArrayList<>();
        /** Quién calla cada una, por su sitio en el orden. */
        private final List<Hermano> toca = new ArrayList<>();
        private int proxima = PRIMERA, van, compas, queda, acierto, piezas;
        private boolean canta;

        Coral() { super(Voz.class); }

        // --- Para las pruebas
        boolean canta() { return canta; }
        Voz siguiente() { return van < orden.size() ? orden.get(van) : null; }
        Hermano leToca() { return van < toca.size() ? toca.get(van) : null; }
        int van() { return van; }

        @Override protected boolean vale(Voz v) { return !v.esCopia(); }
        @Override protected float seRinde() { return 0.18F; }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (todas.size() < Voz.CUANTAS) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Voz v && !todas.contains(v)) {
                v.ser(todas.size() % Voz.CUANTAS);
                if (!todas.isEmpty()) v.copiar(todas.get(0));
                todas.add(v);
            }
            return super.tick(c, todos);
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            for (Voz v : todas) {
                Foro.soltar(v);
                if (v == jefe || !v.isAlive()) continue;
                if (v.accion() == Accion.RENDIDO) v.rehacerse(0);
                if (v.fase() < jefe.fase() && v.libre()) v.cambiarDeFase();
            }
            boolean dos = Reglas.enPie(todos);
            // con uno en el suelo no hay quien siga el orden: que el otro pueda defenderse
            if (reloj % 10 == 0) for (Voz v : todas) v.arropar(dos);
            if (canta) {
                if (dos && jefe.accion() != Accion.CAMBIAR) cantar(c, todos);
                else dejar();
                return;
            }
            if (proxima > 0) proxima--;
            if (proxima == 0) {
                if (!dos) dejar();
                else if (todas.size() == Voz.CUANTAS && reunir()) arrancar(c, todos);
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) {
                if (todas.stream().anyMatch(Voz::sePuedeRematar)) pista(j, "voces.rotas");
                else if (dos && reloj % 300 < 150) pista(j, "voces.arropadas");
            }
        }

        // --- La pieza

        /** Según van acabando lo que hacían, se callan y esperan a los demás: si no, siempre habría alguno ocupado. */
        private boolean reunir() {
            boolean listas = true;
            for (Voz v : todas) {
                if (v.callada()) continue;
                if (v.libre() && !v.estaAtacando()) v.iniciar(Accion.ESCRIBIR);
                else listas = false;
            }
            return listas;
        }

        private void arrancar(Circulo c, List<ServerPlayer> todos) {
            canta = true;
            van = 0;
            compas = 0;
            queda = Math.round(PLAZO * jefe.dificultad().espera);
            acierto = -PERDONA;
            orden.clear();
            toca.clear();
            List<Voz> mezcla = new ArrayList<>(todas);
            for (int i = mezcla.size() - 1; i > 0; i--) Collections.swap(mezcla, i, c.azar().nextInt(i + 1));
            // la primera vez faltará una: así se aprende con tres
            int n = jefe.fase() > 1 ? Voz.CUANTAS : Voz.CUANTAS - 1;
            for (int i = 0; i < mezcla.size(); i++) {
                Voz v = mezcla.get(i);
                if (i < n) {
                    v.cantar();
                    orden.add(v);
                    toca.add(DOS[(i + piezas) % 2]);
                } else v.callar();
            }
            piezas++;
            for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.BELL_RESONATE, 1.6F, 0.7F);
        }

        private void cantar(Circulo c, List<ServerPlayer> todos) {
            // el que se haya salido (un remate a medias, un empujón) vuelve a su sitio
            for (int i = van; i < orden.size(); i++) if (!orden.get(i).cantando()) orden.get(i).cantar();
            boolean privado = jefe.fase() > 1;
            int faltan = orden.size() - van, t = compas++;
            if (t % COMPAS == 0 && t / COMPAS < faltan) for (ServerPlayer j : todos) entonar(j, van + t / COMPAS, privado);
            if (t >= Math.max(REPITE, faltan * COMPAS + 40)) compas = 0;
            // que no puedan pensárselo parados
            if (queda % CAE == CAE / 2) Reglas.Desprendimiento.caer(c, Reglas.Desprendimiento.claro(c, todos.get(queda / CAE % todos.size()).position()));
            escuchar(c, todos);
            if (!canta) return;
            boolean suena = compas <= faltan * COMPAS;
            if (reloj % 10 == 0) for (ServerPlayer j : todos) {
                boolean yo = Hermano.de(j) == toca.get(van);
                if (privado) {
                    if (yo) pista(j, "voces.pregunta");
                    else Reglas.decir(j, "regla.voces.dile", nombre(orden.get(van)));
                } else pista(j, suena ? "voces.escucha" : yo ? "voces.tu" : "voces.espera");
            }
            if (--queda <= 0) fallar(c, todos, null);
        }

        private static Component nombre(Voz v) { return Component.translatable("pista.nueveabismos.voces.nombre." + v.cual()); }

        /** En la segunda fase, lo que canta la que le toca a uno solo lo oye y lo ve su hermano. */
        private void entonar(ServerPlayer j, int i, boolean privado) {
            if (privado && Hermano.de(j) == toca.get(i)) return;
            Voz v = orden.get(i);
            Paquetes.enviar(j, new Efecto(Efecto.Clase.LLAMADO, v.getId(), (float) v.getX(), (float) v.getY(), (float) v.getZ(), 0, 1, COMPAS + 6));
            Paquetes.enviar(j, new Efecto(Efecto.Clase.LUZ, v.getId(), (float) v.getX(), (float) v.getY(), (float) v.getZ(), 0, 30, 0));
            j.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.HOSTILE, 2, v.tono());
            j.playNotifySound(SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 2, v.tono());
        }

        private void escuchar(Circulo c, List<ServerPlayer> todos) {
            Voz buena = orden.get(van);
            ServerPlayer bien = null, mal = null, repite = null;
            for (int i = van; i < orden.size(); i++) {
                ServerPlayer j = orden.get(i).gastarToque();
                if (j == null) continue;
                if (orden.get(i) != buena) mal = j;
                else if (Hermano.de(j) == toca.get(van)) bien = j;
                else repite = j;
            }
            // un barrido que además da en la que toca, vale
            if (bien != null) {
                buena.callar();
                van++;
                acierto = reloj;
                compas = 0;
                Reglas.sonar(c, buena.position(), SoundEvents.NOTE_BLOCK_CHIME.value(), 2, 0.7F + 0.15F * van);
                Efecto.sobre(bien, Efecto.Clase.LUZ, 12);
                if (van >= orden.size()) quebrar(c, todos);
            } else if (repite != null) {
                pista(repite, "voces.repite");
                apartar(repite, buena.position(), 0.7);
            } else if (mal != null && reloj - acierto > PERDONA) fallar(c, todos, mal);
        }

        /** Desafinan todos a la vez, que es lo peor que saben hacer. Con {@code quien}, por haberse equivocado; sin él, por tardar. */
        private void fallar(Circulo c, List<ServerPlayer> todos, ServerPlayer quien) {
            for (Voz v : todas) {
                Reglas.sonar(c, v.position(), SoundEvents.GHAST_SCREAM, 1.2F, v.tono());
                Efecto.sobre(v, Efecto.Clase.PISOTON, 1.2F);
            }
            for (ServerPlayer j : todos) {
                doler(jefe, j, quien == null ? 7 : j == quien ? 5 : 2);
                apartar(j, (quien == null ? jefe : orden.get(van)).position(), 0.9);
                pista(j, quien == null ? "voces.tarde" : "voces.mal");
            }
            if (quien == null) {
                jefe.heal(jefe.getMaxHealth() * 0.03F);
                dejar();
                return;
            }
            // desde el principio, pero con el mismo orden
            van = 0;
            compas = 0;
            acierto = reloj;
            for (Voz v : orden) v.cantar();
        }

        private void quebrar(Circulo c, List<ServerPlayer> todos) {
            dejar();
            Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.5F);
            for (Voz v : todas) v.quebrar();
            for (ServerPlayer j : todos) {
                Efecto.sobre(j, Efecto.Clase.LUZ, 20);
                pista(j, "voces.rotas");
            }
        }

        private void dejar() {
            canta = false;
            proxima = Math.round(CADA * jefe.dificultad().espera);
            for (Voz v : todas) if (v.isAlive() && (v.cantando() || v.callada())) v.iniciar(Accion.NINGUNA);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            dejar();
            for (Voz v : todas) {
                Foro.soltar(v);
                if (v != jefe && v.isAlive() && v.accion() != Accion.RENDIDO) v.rendir();
            }
        }

        @Override
        protected Escena escena(Circulo c, Voz jefe) {
            Foro f = new Foro(c, jefe).firme();
            List<Voz> otras = todas.stream().filter(v -> v != jefe && v.isAlive()).toList();
            Vista lejos = Vista.de(f.entre(-5, 4, 7.4, 0, 1.7, -0.4, -1, 3, 8.2, 0, 1.8, -0.4)), una = Vista.de(f.fijo(-6, 2.3, 3, -2.6, 1.7, 0.2)),
                    dos = Vista.de(f.fijo(6, 2.3, 3, 2.6, 1.7, 0.2)), medio = Vista.de(f.fijo(-0.6, 1.1, 5.4, 0, 2.2, 0)), cara = Vista.de(f.fijo(0.8, 2.3, 3.6, 0, 2.3, 0));
            return Escena.de("sexto.voces",
                    Paso.toma(16).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 1.7, 2.4);
                        double[][] sitios = {{-2.8, -0.2}, {2.8, -0.2}, {0, -2.4}};
                        for (int i = 0; i < otras.size(); i++) {
                            otras.get(i).setTarget(null);
                            otras.get(i).setNoAi(true);
                            f.poner(otras.get(i), sitios[i][0], sitios[i][1]);
                            otras.get(i).posar(Accion.CONJURAR);
                        }
                        jefe.posar(Accion.CONJURAR);
                    }),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // uno a uno, y de grave a agudo
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(una),
                    Paso.toma(16).con(una).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO)).al(7, m -> callar(f, otras, 0)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(dos),
                    Paso.toma(18).con(dos).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(11, m -> callar(f, otras, 1)),
                    Paso.aLaVez(Mando.mantener(Boton.GUARDIA, 26)).con(medio),
                    Paso.toma(18).con(medio).alEmpezar(m -> f.los(m, Movimiento.PARRY)).al(6, m -> callar(f, otras, 2)),
                    // y la última, tapándole la boca entre los dos
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(cara),
                    Paso.cadaUno(Mando.pulsar(Boton.SALTO), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(26).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.GLASS_BREAK, 0.5F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.2, 1.9, 7.4, 0, 1.6, 2), 26, "voces.1.daniel", "voces.2.david", "voces.3.daniel"));
        }

        private static void callar(Foro f, List<Voz> otras, int i) {
            f.golpe(SoundEvents.GLASS_BREAK, 0.6F + 0.15F * i);
            if (i < otras.size()) otras.get(i).posar(Accion.ESCRIBIR);
        }

        @Override public void acabar(Circulo c) { if (jefe != null) dejar(); }
    }
}
