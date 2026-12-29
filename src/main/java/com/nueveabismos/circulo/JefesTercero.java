package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Boca;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Maestresala;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.entidad.Tenia;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del tercer círculo. */
final class JefesTercero {
    private JefesTercero() {}

    static void apuntar() {
        Ganchos.accion("maestresala", Servicio::new);
        Ganchos.accion("tenia", Puntas::new);
        Ganchos.accion("gargantas", BestiaTercero::new);
    }

    private static void sinFaenas(Circulo c) {
        c.dar(Hermano.SEPULTURERO, null);
        c.dar(Hermano.CAMPANERO, null);
    }

    /** Alguien encerrado en algún sitio: ni se mueve de ahí ni lo atacan. Los golpes de fuera y sus empujones cuentan juntos. */
    private static final class Encierro {
        static final int ENTRE = 7, PRISA = 3;
        final ServerPlayer quien;
        final int hacenFalta;
        int edad, ultimo = -ENTRE, ultimoSuyo = -ENTRE;
        float golpes;

        Encierro(ServerPlayer quien, int hacenFalta) {
            this.quien = quien;
            this.hacenFalta = hacenFalta;
        }

        void quieto(Vec3 donde) { if (quien.position().distanceTo(donde) > 0.5) quien.teleportTo(donde.x, donde.y, donde.z); }

        boolean golpe(ServerPlayer j) {
            boolean suyo = j == quien;
            if (Caidos.caido(j) || edad - (suyo ? ultimoSuyo : ultimo) < (suyo ? PRISA : ENTRE)) return false;
            if (suyo) ultimoSuyo = edad;
            else ultimo = edad;
            golpes += suyo ? 0.2F : 1;
            return true;
        }

        boolean abierto() { return golpes >= hacenFalta - 0.01F; }
        /** Nunca lo mata a él solo por esperar. */
        void doler(EnemigoAbismo autor, float dano) {
            quien.invulnerableTime = 0;
            quien.hurt(autor.damageSources().mobAttack(autor), Math.min(dano * autor.dificultad().dano, Math.max(0, quien.getHealth() - 1)));
        }
    }

    // --- El Maestresala -----------------------------------------------------------------------------------

    /**
     * «java maestresala»: la campana de plata busca a un hermano y cae donde lo alcanza. Si le cae al jefe, lo deja vendido; si le cae a un hermano, el otro ha de
     * sacarlo. En la segunda fase se esconde bajo una de tres: cada hermano huele cuál de las otras dos no es, y han de destapar la buena juntos.
     */
    static final class Servicio extends Pelea<Maestresala> {
        static final int SIGUE = 66, FIJA = 18, ASA = 190, BUSCAN = 380, JUNTOS = 24;
        private static final int PRIMERA = 110, CADA = 270, PRIMER_PLATO = 60, CADA_PLATO = 760;
        private static final float RAPIDEZ = 0.17F, ALTO = 6.5F, TALLA = 2.7F, PILLA_JEFE = 2.3F, PILLA = 1.6F, ALCANZA = 2.6F;

        private record Fuente(Vec3 donde, Display campana) {}

        private ServerPlayer senalado;
        private Vec3 cae;
        private Display campana;
        private int edad, proxima = PRIMERA, plato = PRIMER_PLATO, turno, enSuelo;
        private Encierro preso;
        private final List<Fuente> fuentes = new ArrayList<>();
        private final int[] cuenta = new int[3];
        private int buena, buscan;

        Servicio() { super(Maestresala.class); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            if (jefe.accion() == Accion.CAMBIAR) recogerMesa(c);
            if (!fuentes.isEmpty()) {
                buscar(c, todos);
            } else if (jefe.oculto()) servir(c, todos);
            else {
                campanada(c, todos);
                if (preso != null) encerrado(c, todos);
                else if (senalado == null && enSuelo == 0 && Reglas.enPie(todos)) {
                    if (jefe.fase() > 1 && plato > 0) plato--;
                    if (proxima > 0) proxima--;
                    if (jefe.fase() > 1 && plato <= 0) {
                        if (jefe.servirse()) plato = Math.round(CADA_PLATO * jefe.dificultad().espera);
                    } else if (proxima <= 0 && jefe.tocar()) proxima = Math.round(CADA * jefe.dificultad().espera);
                }
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
        }

        private void consejo(ServerPlayer j) {
            if (!fuentes.isEmpty()) pista(j, "fuentes");
            else if (preso != null) pista(j, preso.quien == j ? "campana.preso" : "campana.fuera");
            else if (senalado != null) pista(j, senalado == j ? "campana" : "campana.otro");
            else if (reloj % 400 < 100) pista(j, "bandeja");
        }

        // --- La campana

        private Display poner(Circulo c, Vec3 p) {
            float t = TALLA;
            return c.utileria(Atrezo.deslizar(Atrezo.bloque(c.mundo(), p, Registros.CAMPANA_PLATA.get().defaultBlockState(), new Vector3f(-t / 2, 0, -t / 2), new Vector3f(t)), 2));
        }

        private void campanada(Circulo c, List<ServerPlayer> todos) {
            if (jefe.gastarToque() && senalado == null && preso == null && Reglas.enPie(todos)) {
                senalado = todos.get(turno++ % todos.size());
                edad = 0;
                quitarCampana();
                cae = jefe.position();
                campana = poner(c, cae.add(0, ALTO, 0));
                Efecto.sobre(senalado, Efecto.Clase.LLAMADO, 0, 1, SIGUE);
            }
            if (enSuelo > 0 && --enSuelo == 0) quitarCampana();
            if (senalado == null) return;
            edad++;
            if (edad < SIGUE) {
                if (!todos.contains(senalado) || Caidos.caido(senalado)) {
                    dejarla();
                    return;
                }
                // corre algo menos que ellos: se la puede llevar adonde convenga
                Vec3 v = senalado.position().subtract(cae);
                double d = v.multiply(1, 0, 1).length();
                Vec3 u = d < 0.05 ? Vec3.ZERO : v.multiply(1, 0, 1).scale(Math.min(1, (d > 6 ? RAPIDEZ * 2.4 : RAPIDEZ) / d));
                cae = new Vec3(cae.x + u.x, senalado.getY(), cae.z + u.z);
                campana.setPos(cae.add(0, ALTO, 0));
                if (edad % 6 == 0) Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, cae, 0, PILLA, 9);
                if (edad % 11 == 0) Reglas.sonar(c, cae, SoundEvents.CHAIN_STEP, 1.4F, 0.7F + edad * 0.008F);
                return;
            }
            if (edad == SIGUE) {
                Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, cae, 0, PILLA + 0.3F, FIJA);
                Reglas.sonar(c, cae, SoundEvents.CHAIN_BREAK, 2, 1.3F);
            }
            float k = (edad - SIGUE) / (float) FIJA;
            campana.setPos(cae.add(0, ALTO * (1 - k * k * k), 0));
            if (edad < SIGUE + FIJA) return;
            senalado = null;
            Reglas.sonar(c, cae, SoundEvents.ANVIL_LAND, 1.8F, 0.6F);
            Reglas.sonar(c, cae, SoundEvents.BELL_BLOCK, 2, 1.2F);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, cae, 0.9F);
            if (jefe.libre() && lejos(jefe, cae) < PILLA_JEFE) {
                quitarCampana();
                Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, cae.add(0, 1, 0), 1.4F);
                Reglas.sonar(c, cae, SoundEvents.ANVIL_DESTROY, 1.4F, 0.8F);
                jefe.tragarseLaCampana();
                return;
            }
            ServerPlayer j = todos.stream().filter(x -> !Caidos.caido(x) && !Combate.esquivando(x) && lejos(x, cae) < PILLA && Math.abs(x.getY() - cae.y) < 2.5 && !Rastrero.sujeto(x))
                    .min(Comparator.comparingDouble(x -> lejos(x, cae))).orElse(null);
            if (j == null || todos.size() < 2) enSuelo = 40;
            else encerrar(c, j, todos);
        }

        private static double lejos(Entity e, Vec3 p) { return e.position().subtract(p).horizontalDistance(); }

        private void encerrar(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
            preso = new Encierro(j, 4);
            Rastrero.sujetar(j);
            preso.quieto(cae);
            preso.doler(jefe, 3);
            Encierro e = preso;
            ServerPlayer h = otro(todos, j.getUUID());
            c.dar(Hermano.de(h), new Faena(cae, ALCANZA, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.campana"), true, x -> golpear(c, e, x)));
            c.dar(Hermano.de(j), new Faena(cae, ALCANZA, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.empujar"), true, x -> golpear(c, e, x)));
        }

        private void golpear(Circulo c, Encierro e, ServerPlayer j) {
            if (e != preso || !e.golpe(j)) return;
            if (j != e.quien) Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : (int) e.golpes % 2 == 0 ? Movimiento.LIGERO1 : Movimiento.LIGERO2);
            Reglas.sonar(c, cae, SoundEvents.ANVIL_LAND, j == e.quien ? 0.5F : 1.2F, 1.1F + 0.1F * e.golpes);
        }

        private void encerrado(Circulo c, List<ServerPlayer> todos) {
            ServerPlayer j = preso.quien, h = otro(todos, j.getUUID());
            preso.edad++;
            if (h == null || !todos.contains(j) || Caidos.caido(j) || Caidos.caido(h)) {
                liberar(c);
                return;
            }
            preso.quieto(cae);
            jefe.atender(h);
            // tiembla con cada empujón
            campana.setPos(cae.add(0, preso.edad - Math.max(preso.ultimo, preso.ultimoSuyo) < 3 ? 0.18 : 0, 0));
            if (preso.edad % 45 == 0) {
                preso.doler(jefe, 2);
                Reglas.sonar(c, cae, SoundEvents.FIRE_EXTINGUISH, 1, 0.6F);
            }
            if (preso.abierto()) {
                Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, cae.add(0, 1, 0), 1.2F);
                Reglas.sonar(c, cae, SoundEvents.ANVIL_DESTROY, 1.4F, 1.2F);
                liberar(c);
            } else if (preso.edad >= ASA) {
                preso.doler(jefe, 7);
                jefe.heal(jefe.getMaxHealth() * 0.04F);
                Efecto.sobre(jefe, Efecto.Clase.LUZ, 16);
                Reglas.sonar(c, cae, SoundEvents.PLAYER_BURP, 1.6F, 0.5F);
                liberar(c);
            }
        }

        private void liberar(Circulo c) {
            Rastrero.soltar(preso.quien);
            preso = null;
            jefe.atender(null);
            sinFaenas(c);
            quitarCampana();
        }

        private void quitarCampana() {
            if (campana != null) campana.discard();
            campana = null;
            enSuelo = 0;
        }

        private void dejarla() {
            if (senalado != null) Efecto.sobre(senalado, Efecto.Clase.LLAMADO, 0, 0, 0);
            senalado = null;
            quitarCampana();
        }

        // --- Tres fuentes

        private void servir(Circulo c, List<ServerPlayer> todos) {
            quitarCampana();
            Vec3 centro = Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen()));
            double g = c.azar().nextDouble() * Mth.TWO_PI;
            for (int i = 0; i < 3; i++) {
                double a = g + i * Mth.TWO_PI / 3;
                Vec3 p = Reglas.Desprendimiento.claro(c, centro.add(Math.cos(a) * 8, 0, Math.sin(a) * 8));
                fuentes.add(new Fuente(p, poner(c, p)));
                cuenta[i] = 0;
                Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 0.7F);
                Reglas.sonar(c, p, SoundEvents.ANVIL_LAND, 1.4F, 1.1F + 0.15F * i);
            }
            buena = c.azar().nextInt(3);
            buscan = 0;
            // cada uno huele una de las malas: solo contándoselo saben cuál queda
            int primera = c.azar().nextInt(2);
            for (int i = 0; i < todos.size() && i < 2; i++) {
                Vec3 p = fuentes.get(mala((primera + i) % 2)).donde();
                Paquetes.enviar(todos.get(i), new Efecto(Efecto.Clase.HEDOR, -1, (float) p.x, (float) p.y, (float) p.z, i, 1, BUSCAN));
            }
        }

        /** Cuál es la primera o la segunda de las que no son. */
        private int mala(int n) { return (buena + 1 + n) % 3; }
        /** Para las pruebas. */
        Vec3 fuente(boolean laBuena) { return fuentes.isEmpty() ? null : fuentes.get(laBuena ? buena : mala(0)).donde(); }
        Vec3 dondeCae() { return senalado == null ? null : cae; }

        private void buscar(Circulo c, List<ServerPlayer> todos) {
            buscan++;
            if (!Reglas.enPie(todos)) {
                descubrir(c, false, 0);
                return;
            }
            for (int i = 0; i < 3; i++) {
                Fuente f = fuentes.get(i);
                long cerca = todos.stream().filter(j -> lejos(j, f.donde()) < ALCANZA).count();
                cuenta[i] = cerca >= 2 ? cuenta[i] + 1 : 0;
                if (buscan % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, f.donde(), cuenta[i] / (float) JUNTOS, ALCANZA, 14);
                if (cuenta[i] > 0) f.campana().setPos(f.donde().add(0, 0.25 * cuenta[i] / JUNTOS, 0));
                if (cuenta[i] % 6 == 5) Reglas.sonar(c, f.donde(), SoundEvents.CHAIN_PLACE, 1.4F, 0.8F + cuenta[i] * 0.02F);
                if (cuenta[i] < JUNTOS) continue;
                if (i == buena) {
                    descubrir(c, true, 0);
                    return;
                }
                // la que no era: lo que llevaba dentro les salta a la cara
                Vec3 p = f.donde();
                Efecto.en(c.mundo(), Efecto.Clase.REVENTON, p, 3);
                Reglas.sonar(c, p, SoundEvents.SLIME_BLOCK_BREAK, 2, 0.5F);
                for (ServerPlayer j : todos) if (lejos(j, p) < ALCANZA) {
                    j.hurt(jefe.damageSources().mobAttack(jefe), 5 * jefe.dificultad().dano);
                    j.knockback(0.8, p.x - j.getX(), p.z - j.getZ());
                    j.hurtMarked = true;
                }
                descubrir(c, false, 0.03F);
                for (int n = 0; n < 2; n++) if (bocas(c) < 3) c.refuerzo(Registros.BOCA.get(), Reglas.Desprendimiento.claro(c, p.add(n * 2 - 1, 0, 0)).subtract(Vec3.atLowerCornerOf(c.origen())));
                return;
            }
            if (buscan == BUSCAN - 80) for (Fuente f : fuentes) Reglas.sonar(c, f.donde(), SoundEvents.WITCH_CELEBRATE, 1, 0.6F);
            if (buscan >= BUSCAN) descubrir(c, false, 0.05F);
        }

        private void descubrir(Circulo c, boolean pillado, float cura) {
            Vec3 p = fuentes.get(buena).donde();
            quitarFuentes(c);
            jefe.salir(p, pillado);
            Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, p.add(0, 1, 0), 1.4F);
            Reglas.sonar(c, p, pillado ? SoundEvents.ANVIL_DESTROY : SoundEvents.BELL_BLOCK, 1.6F, 0.8F);
            if (cura <= 0) return;
            jefe.heal(jefe.getMaxHealth() * cura);
            Efecto.sobre(jefe, Efecto.Clase.LUZ, 16);
        }

        private void quitarFuentes(Circulo c) {
            fuentes.forEach(f -> f.campana().discard());
            if (!fuentes.isEmpty()) Efecto.en(c.mundo(), Efecto.Clase.HEDOR, fuentes.get(0).donde(), 0, 0, 0);
            fuentes.clear();
        }

        private void recogerMesa(Circulo c) {
            if (preso != null) liberar(c);
            dejarla();
            quitarFuentes(c);
        }

        @Override protected void rendido(Circulo c, List<ServerPlayer> todos) {
            recogerMesa(c);
            despedir(c, todos);
        }

        @Override public void acabar(Circulo c) { recogerMesa(c); }

        @Override
        protected Escena escena(Circulo c, Maestresala jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(4.2, 3, 5.8, 0, 1.8, 0.2, 1.4, 2.4, 6.4, 0, 1.9, 0.2)), izquierda = Vista.de(f.fijo(-3.4, 2.2, 3.6, 0.2, 2, 0.5)),
                    derecha = Vista.de(f.fijo(3.4, 1.7, 3.8, -0.2, 2, 0.5)), alto = Vista.de(f.fijo(-0.9, 4, 3.9, 0, 2.3, 0.2)), cara = Vista.de(f.fijo(0.6, 3, 3, 0, 3, 0));
            return Escena.de("tercero.maestresala",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.6)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // aún pretende servirlos
                    Paso.toma(22).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.WANDERING_TRADER_NO, 0.5F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1.2F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda),
                    Paso.toma(16).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(7, m -> f.golpe(SoundEvents.CHAIN_BREAK, 1.2F)),
                    // entre los dos le tiran de la fuente
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(alto),
                    Paso.toma(20).con(alto).alEmpezar(m -> f.los(m, Movimiento.CONJURO)).al(8, m -> f.queja(Accion.CAMBIAR, SoundEvents.WANDERING_TRADER_HURT, 0.6F)).al(14, m -> f.golpe(SoundEvents.ANVIL_DESTROY, 1.3F)),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.SALTO)).con(cara),
                    Paso.toma(20).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.6F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Lectura.toma(f.fijo(0.6, 3, 3.2, 0, 2.9, 0), 14, "maestresala.1.maestresala", "maestresala.2.daniel"));
        }
    }

    private static int bocas(Circulo c) { return (int) c.enemigos().stream().filter(e -> e instanceof Boca && e.isAlive()).count(); }

    /** Sin él, los que quedaban se van con él. */
    private static void despedir(Circulo c, List<ServerPlayer> todos) {
        if (!todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Boca && e.isAlive()) e.vencer(todos.get(0));
    }

    // --- La Tenia Coronada --------------------------------------------------------------------------------

    /**
     * «java tenia»: una punta para cada hermano. La que se cansa queda floja mientras tenga a alguien encima; con las dos flojas, tiran a la vez y la sacan.
     * En la segunda fase se traga a uno, y hay que hacérselo escupir por la otra punta.
     */
    static final class Puntas extends Pelea<Tenia> {
        static final int TIRONES = 9, DIGIERE = 190;
        private static final int PRIMER_TRAGO = 120, CADA_TRAGO = 460, CADA_CRIA = 260, CRIAS = 3, HUESOS = 18;
        private static final double ENCIMA = 4.2, TIRA = 4.6;

        private final int[] tirones = new int[2];
        private Tenia cola;
        private boolean tirando, cruzados;
        private Encierro preso;
        private int proximoTrago = PRIMER_TRAGO, cria = CADA_CRIA, reparto;
        private final List<Display> cuerpo = new ArrayList<>();

        Puntas() { super(Tenia.class); }

        @Override protected boolean vale(Tenia t) { return !t.esCopia(); }
        @Override protected float seRinde() { return 0.18F; }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (cola == null) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Tenia t && jefe != null && t != jefe) {
                t.copiar(jefe);
                cola = t;
            }
            return super.tick(c, todos);
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            if (cola == null || !cola.isAlive()) return;
            if (cola.accion() == Accion.RENDIDO) cola.rehacerse(0);
            if (cola.fase() < jefe.fase() && cola.libre()) cola.cambiarDeFase();
            if (jefe.accion() == Accion.CAMBIAR) {
                if (preso != null) escupir(c, false);
                noTirar(c);
                proximoTrago = PRIMER_TRAGO;
            }
            repartir(todos);
            for (Tenia t : List.of(jefe, cola)) {
                if (t.pideSitio()) t.brotar(sitio(c, t));
                if (t.floja() && todos.stream().anyMatch(j -> !Caidos.caido(j) && lejos(j, t) < ENCIMA)) t.sujeta();
            }
            tirar(c, todos);
            tender(c);
            if (jefe.fase() > 1) {
                tragar(c, todos);
                if (Reglas.enPie(todos) && preso == null && --cria <= 0) {
                    cria = Math.round(CADA_CRIA * jefe.dificultad().espera);
                    if (bocas(c) < CRIAS) nacer(c, todos);
                }
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
        }

        private static double lejos(Entity a, Entity b) { return a.position().subtract(b.position()).horizontalDistance(); }

        /** A cada uno le toca una punta, y de vez en cuando se las cambian. */
        private void repartir(List<ServerPlayer> todos) {
            if (++reparto % 520 == 0) cruzados = !cruzados;
            if (reparto % 10 != 0 || todos.size() < 2) return;
            for (int i = 0; i < 2; i++) {
                Tenia t = i == 0 ? jefe : cola;
                ServerPlayer j = todos.get(cruzados ? 1 - i : i);
                if (preso != null || Caidos.caido(j)) j = otro(todos, preso != null ? preso.quien.getUUID() : j.getUUID());
                if (j != null && t.canAttack(j) && t.getTarget() != j && !t.estaAtacando()) t.setTarget(j);
            }
        }

        /** Debajo de quien le toque, pero no pegada a la otra punta. */
        private Vec3 sitio(Circulo c, Tenia t) {
            Tenia otra = t == jefe ? cola : jefe;
            Vec3 p = t.getTarget() == null ? t.position() : t.getTarget().position(), mejor = null;
            double nota = 1e9;
            for (long l : c.campo().claros) {
                Vec3 v = Vec3.atBottomCenterOf(BlockPos.of(l).offset(c.origen()));
                double n = v.distanceToSqr(p) + (v.distanceTo(otra.position()) < 6 ? 400 : 0);
                if (n >= nota) continue;
                nota = n;
                mejor = v;
            }
            return mejor == null ? p : mejor;
        }

        private void consejo(ServerPlayer j) {
            if (preso != null) pista(j, preso.quien == j ? "trago.dentro" : "trago.fuera");
            else if (jefe.fuera() || cola.fuera()) pista(j, "tenia.fuera");
            else if (tirando) pista(j, "tenia.tirar");
            else if (jefe.accion() == Accion.CONJURAR) pista(j, "trago");
            else if (jefe.floja() || cola.floja()) pista(j, lejos(j, jefe.floja() ? jefe : cola) < ENCIMA + 1 ? "tenia.sujeta" : "tenia.otra");
            else if (reloj % 400 < 100) pista(j, "tenia");
        }

        // --- Sacarla

        private void tirar(Circulo c, List<ServerPlayer> todos) {
            boolean dos = jefe.floja() && cola.floja() && Reglas.enPie(todos);
            if (tirando && !dos) noTirar(c);
            if (!dos) return;
            if (!tirando) {
                tirando = true;
                ServerPlayer a = todos.get(0), b = todos.get(1);
                boolean derecho = lejos(a, jefe) + lejos(b, cola) <= lejos(a, cola) + lejos(b, jefe);
                for (int i = 0; i < 2; i++) {
                    int punta = i;
                    Tenia t = i == 0 ? jefe : cola;
                    tirones[i] = 0;
                    c.dar(Hermano.de((i == 0) == derecho ? a : b), new Faena(t.position(), (float) TIRA, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.tirar"), true, j -> {
                        if (!tirando || Caidos.caido(j)) return;
                        tirones[punta]++;
                        if (tirones[punta] % 2 == 1) Reglas.sonar(c, t.position(), SoundEvents.SLIME_BLOCK_STEP, 1.6F, 0.5F + 0.06F * Math.min(TIRONES, tirones[punta]));
                    }));
                }
            }
            if (reloj % 5 == 0) for (int i = 0; i < 2; i++) Efecto.en(c.mundo(), Efecto.Clase.PLATO, (i == 0 ? jefe : cola).position(), Math.min(1, tirones[i] / (float) TIRONES), 2.4F, 12);
            if (tirones[0] < TIRONES || tirones[1] < TIRONES) return;
            noTirar(c);
            jefe.sacar();
            cola.sacar();
            Reglas.sonar(c, jefe.position().lerp(cola.position(), 0.5), SoundEvents.SLIME_BLOCK_BREAK, 2.4F, 0.4F);
            Reglas.sonar(c, jefe.position(), SoundEvents.GENERIC_EXPLODE.value(), 1, 0.6F);
        }

        private void noTirar(Circulo c) {
            if (tirando) sinFaenas(c);
            tirando = false;
        }

        /** Todo lo que había bajo tierra, de una punta a la otra. */
        private void tender(Circulo c) {
            boolean fuera = jefe.fuera() && cola.fuera();
            if (!fuera) {
                recogerCuerpo();
                return;
            }
            if (!cuerpo.isEmpty()) return;
            Vec3 a = jefe.position(), b = cola.position(), d = b.subtract(a), lado = new Vec3(-d.z, 0, d.x).normalize();
            double largo = d.horizontalDistance();
            int n = Math.min(HUESOS, Math.max(3, (int) (largo / 1.1)));
            Vec3 antes = a;
            for (int i = 1; i <= n; i++) {
                double f = i / (double) n;
                Vec3 p = a.lerp(b, f).add(lado.scale(Math.sin(f * Math.PI * 3) * Math.min(1.4, largo * 0.1)));
                Vec3 medio = antes.lerp(p, 0.5), v = p.subtract(antes);
                Quaternionf giro = new Quaternionf().rotationY((float) Math.atan2(v.x, v.z));
                for (int k = 0; k < 2; k++) {
                    // cada anillo, con su reborde
                    float w = k == 0 ? 1.05F : 1.28F, h = k == 0 ? 0.8F : 0.95F, l = k == 0 ? (float) v.length() + 0.12F : 0.3F;
                    Block de = k == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.MUSHROOM_STEM;
                    Vector3f esquina = new Vector3f(-w / 2, 0, -l / 2).rotate(giro);
                    Display x = c.utileria(Atrezo.bloque(c.mundo(), medio, de.defaultBlockState(), new Vector3f(esquina).sub(0, 1.2F, 0), new Vector3f(w, h, l)));
                    Atrezo.mover(x, esquina, giro, new Vector3f(w, h, l), 5);
                    cuerpo.add(x);
                }
                if (i % 3 == 0) Efecto.en(c.mundo(), Efecto.Clase.TIERRA, medio, 1);
                antes = p;
            }
        }

        private void recogerCuerpo() {
            cuerpo.forEach(Entity::discard);
            cuerpo.clear();
        }

        // --- El trago

        private void tragar(Circulo c, List<ServerPlayer> todos) {
            if (preso == null && jefe.trago() != null) {
                ServerPlayer j = jefe.trago(), h = otro(todos, j.getUUID());
                noTirar(c);
                if (h == null) {
                    jefe.escupir();
                    return;
                }
                preso = new Encierro(j, 5);
                Encierro e = preso;
                j.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, DIGIERE + 20, 0, false, false, false));
                j.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, DIGIERE + 20, 0, false, false, false));
                c.dar(Hermano.de(j), new Faena(jefe.position(), 3, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.revolverse"), true, x -> golpear(c, e, x)));
                proximoTrago = Math.round(CADA_TRAGO * jefe.dificultad().espera);
            }
            if (preso == null) {
                if (!Reglas.enPie(todos) || tirando || jefe.floja() || jefe.fuera()) return;
                if (proximoTrago > 0) proximoTrago--;
                else if (jefe.getTarget() != null && lejos(jefe.getTarget(), jefe) < 4.4) jefe.abrirLaBoca();
                return;
            }
            ServerPlayer j = preso.quien, h = otro(todos, j.getUUID());
            preso.edad++;
            if (jefe.trago() != j || h == null || Caidos.caido(h) || !todos.contains(j)) {
                escupir(c, false);
                return;
            }
            // la otra punta puede haberse movido: la tarea va con ella, y espera a que salga
            Faena f = c.faena(Hermano.de(h));
            if (cola.oculto()) {
                if (f != null) c.dar(Hermano.de(h), null);
            } else if (f == null || f.donde().distanceTo(cola.position()) > 0.5) {
                Encierro e = preso;
                c.dar(Hermano.de(h), new Faena(cola.position(), 3.6F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.punta"), true, x -> golpear(c, e, x)));
            }
            preso.quieto(jefe.position());
            if (preso.edad % 45 == 0) {
                preso.doler(jefe, 2);
                Reglas.sonar(c, jefe.position(), SoundEvents.PLAYER_BURP, 1.2F, 0.5F);
            }
            if (preso.abierto()) escupir(c, true);
            else if (preso.edad >= DIGIERE) {
                preso.doler(jefe, 7);
                jefe.heal(jefe.getMaxHealth() * 0.04F);
                Efecto.sobre(jefe, Efecto.Clase.LUZ, 16);
                escupir(c, false);
            }
        }

        private void golpear(Circulo c, Encierro e, ServerPlayer j) {
            if (e != preso || !e.golpe(j)) return;
            if (j != e.quien) Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, cola.position().add(0, 1.4, 0), 0.5F);
            Reglas.sonar(c, (j == e.quien ? jefe : cola).position(), SoundEvents.SLIME_BLOCK_HIT, 1.8F, 0.6F + 0.08F * e.golpes);
        }

        /** {@code porLaOtra}: sale por la otra punta, y del disgusto las dos se quedan flojas. */
        private void escupir(Circulo c, boolean porLaOtra) {
            ServerPlayer j = preso.quien;
            preso = null;
            sinFaenas(c);
            jefe.escupir();
            j.removeEffect(MobEffects.BLINDNESS);
            j.removeEffect(MobEffects.INVISIBILITY);
            if (Caidos.caido(j) || !j.isAlive()) return;
            Tenia por = porLaOtra ? cola : jefe;
            Vec3 p = Reglas.Desprendimiento.claro(c, por.position().add(Vec3.directionFromRotation(0, por.getYRot()).scale(2.4)));
            j.teleportTo(p.x, p.y, p.z);
            Efecto.en(c.mundo(), Efecto.Clase.REVENTON, p, 2);
            Reglas.sonar(c, p, SoundEvents.PLAYER_BURP, 2, 0.8F);
            if (!porLaOtra) return;
            jefe.ablandar();
            cola.ablandar();
        }

        // --- La puesta

        private void nacer(Circulo c, List<ServerPlayer> todos) {
            Vec3 mejor = null;
            double nota = -1;
            for (long l : c.campo().claros) {
                Vec3 v = Vec3.atBottomCenterOf(BlockPos.of(l).offset(c.origen()));
                double n = todos.stream().mapToDouble(j -> j.position().distanceTo(v)).min().orElse(0) + c.azar().nextDouble() * 4;
                if (n <= nota) continue;
                nota = n;
                mejor = v;
            }
            if (mejor == null) return;
            c.refuerzo(Registros.BOCA.get(), mejor.subtract(Vec3.atLowerCornerOf(c.origen())));
            Reglas.sonar(c, mejor, SoundEvents.TURTLE_EGG_HATCH, 2, 0.6F);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            acabar(c);
            despedir(c, todos);
            if (cola != null && cola.isAlive() && cola.accion() != Accion.RENDIDO) cola.rendir();
        }

        @Override
        public void acabar(Circulo c) {
            if (preso != null) escupir(c, false);
            noTirar(c);
            recogerCuerpo();
        }

        @Override
        protected Escena escena(Circulo c, Tenia jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(-5.4, 3.4, 7.4, 0, 2.2, 0.4, 1, 2.8, 8.4, 0, 2.4, 0.4)), izquierda = Vista.de(f.fijo(-4.4, 2, 4.6, 0, 2.6, 0.6)),
                    derecha = Vista.de(f.fijo(4.6, 2.6, 4.2, 0, 2.6, 0.6)), abajo = Vista.de(f.fijo(0.4, 0.7, 5.6, 0, 3.4, 0.2)), cara = Vista.de(f.fijo(1.2, 3.8, 4.4, 0, 3.2, 0.6));
            return Escena.de("tercero.tenia",
                    Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 1.8, 2.2);
                        if (cola != null && cola.isAlive()) f.poner(cola, 5, -3);
                    }),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // la cabeza se echa atrás para tragárselos a los dos
                    Paso.toma(26).con(abajo).alEmpezar(m -> f.queja(Accion.CONJURAR, SoundEvents.HOGLIN_ANGRY, 0.5F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.mantener(Boton.GUARDIA, 24)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.8F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izquierda),
                    Paso.toma(18).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO)).al(8, m -> f.golpe(SoundEvents.SLIME_BLOCK_BREAK, 0.6F)),
                    // y ahora tiran los dos, hasta que no queda más que sacar
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(lejos),
                    Paso.toma(24).con(lejos).alEmpezar(m -> {
                        f.los(m, Movimiento.CONJURO);
                        f.queja(Accion.CAMBIAR, SoundEvents.HOGLIN_HURT, 0.4F);
                    }),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(22).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.ANVIL_DESTROY, 0.6F);
                        jefe.posar(Accion.ESCRIBIR);
                    }),
                    Lectura.toma(f.fijo(1.6, 2.6, 5.4, 0, 1.8, 0.6), 14, "tenia.1.daniel", "tenia.2.david"));
        }
    }
}
