package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tuerto;
import com.nueveabismos.entidad.Yelmo;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del cuarto círculo. */
final class JefesCuarto {
    private JefesCuarto() {}

    static void apuntar() {
        Ganchos.accion("tuerto", Cuentas::new);
        Ganchos.accion("yelmo", Tirantes::new);
        Ganchos.accion("coloso", ColosoCuarto::new);
    }

    private static double lejos(Entity e, Vec3 p) { return e.position().subtract(p).horizontalDistance(); }

    /** Nunca mata a nadie él solo. */
    private static void doler(EnemigoAbismo autor, ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(autor.damageSources().mobAttack(autor), Math.min(dano * autor.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    // --- Gil el Tuerto ------------------------------------------------------------------------------------

    /**
     * «java tuerto»: atiende a uno, y el otro le quita las bolsas por el lado del parche; quien roba pasa a ser el atendido. En la segunda fase cambia el parche
     * de ojo, llama a sus Acuñados y reclama deudas: cada hermano ve en qué ventanilla ha de pagar el otro, y han de pagar los dos a la vez.
     */
    static final class Cuentas extends Pelea<Tuerto> {
        static final int TIRONES = 3, VENCE = 340, PAGAN = 24;
        private static final int ENTRE = 6, CADA = 280, CADA_PARCHE = 330, CADA_ACUNADO = 300, ACUNADOS = 2, PRIMER_COBRO = 170, CADA_COBRO = 640;
        private static final double ALCANZA = 3.6;
        private static final float RADIO = 2;

        private int atento, turno, hurto, ultimo, sinRobar;
        private int parche = CADA_PARCHE, acunado = 120, cobro = PRIMER_COBRO, queda;
        private Vec3 robando;
        private final List<Vec3> ventanillas = new ArrayList<>();
        private final List<Display> puestos = new ArrayList<>();
        /** En cuál paga cada uno, en el orden de la lista de hermanos, y cuánto lleva cada uno en la que no es. */
        private final int[] suya = new int[2], error = new int[2];
        private int pagando;

        Cuentas() { super(Tuerto.class); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            if (jefe.accion() == Accion.CAMBIAR) recogerTodo(c);
            if (jefe.bolsas() == 0 && jefe.accion() == Accion.NINGUNA) jefe.llenar();
            repartir(todos);
            if (!ventanillas.isEmpty()) cobrar(c, todos);
            else robar(c, todos);
            if (jefe.fase() > 1) segunda(c, todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(todos, j);
        }

        private void repartir(List<ServerPlayer> todos) {
            if (!Reglas.enPie(todos)) {
                jefe.atender(null);
                return;
            }
            if (++turno >= CADA && hurto == 0) atender(1 - atento);
            jefe.atender(todos.get(atento));
        }

        private void atender(int cual) {
            atento = cual;
            turno = 0;
        }

        private void consejo(List<ServerPlayer> todos, ServerPlayer j) {
            if (!ventanillas.isEmpty()) pista(j, "tuerto.deuda");
            else if (jefe.bolsas() == 0) pista(j, "tuerto.arruinado");
            else if (Reglas.enPie(todos) && reloj % 300 < 200) pista(j, todos.indexOf(j) == atento ? "tuerto.entretener" : "tuerto.robar");
        }

        // --- Las bolsas

        private void robar(Circulo c, List<ServerPlayer> todos) {
            ServerPlayer j = Reglas.enPie(todos) ? todos.get(1 - atento) : null;
            boolean puede = j != null && jefe.bolsas() > 0 && jefe.libre() && lejos(j, jefe.position()) < ALCANZA && jefe.ciegoPara(j);
            if (!puede) {
                // si se vuelve hacia él, hay que empezar otra vez
                if (robando != null && ++sinRobar > 8) soltar(c, todos);
                return;
            }
            sinRobar = 0;
            if (robando != null && robando.distanceTo(jefe.position()) < 0.6) return;
            robando = jefe.position();
            c.dar(Hermano.de(j), new Faena(robando, (float) ALCANZA + 0.4F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.bolsa"), true, x -> tironear(c, todos, x)));
        }

        private void tironear(Circulo c, List<ServerPlayer> todos, ServerPlayer j) {
            if (robando == null || Caidos.caido(j) || reloj - ultimo < ENTRE || !jefe.ciegoPara(j)) return;
            ultimo = reloj;
            Reglas.sonar(c, jefe.position(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.9F + 0.2F * hurto);
            Efecto.en(c.mundo(), Efecto.Clase.LUZ, jefe.position().add(0, 1.1, 0), 5);
            if (++hurto < TIRONES) return;
            soltar(c, todos);
            jefe.perderBolsa();
            atender(1 - atento);
        }

        private void soltar(Circulo c, List<ServerPlayer> todos) {
            if (robando != null) for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) c.dar(h, null);
            robando = null;
            hurto = sinRobar = 0;
        }

        // --- La segunda fase

        private void segunda(Circulo c, List<ServerPlayer> todos) {
            if (!Reglas.enPie(todos)) return;
            if (parche > 0) parche--;
            if (acunado > 0) acunado--;
            if (jefe.gastarLectura()) {
                abrirVentanillas(c, todos);
                return;
            }
            if (!ventanillas.isEmpty()) return;
            if (cobro > 0) cobro--;
            if (acunado == 0) {
                acunado = Math.round(CADA_ACUNADO * jefe.dificultad().espera);
                if (acunados(c) < ACUNADOS) c.refuerzo(Registros.ACUNADO.get(), Reglas.Desprendimiento.claro(c, jefe.position().add(c.azar().nextInt(13) - 6, 0, c.azar().nextInt(13) - 6)).subtract(Vec3.atLowerCornerOf(c.origen())));
            }
            if (hurto > 0 || jefe.bolsas() == 0) return;
            if (cobro == 0) {
                if (jefe.reclamar()) cobro = Math.round(CADA_COBRO * jefe.dificultad().espera);
            } else if (parche == 0 && jefe.cambiarParche()) parche = CADA_PARCHE;
        }

        private static int acunados(Circulo c) { return (int) c.enemigos().stream().filter(e -> e instanceof Acunado && e.isAlive()).count(); }

        private void abrirVentanillas(Circulo c, List<ServerPlayer> todos) {
            soltar(c, todos);
            Vec3 centro = Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen()));
            for (int i = 0; i < 4; i++) {
                double a = Math.PI / 4 + i * Math.PI / 2;
                Vec3 u = new Vec3(Math.cos(a), 0, Math.sin(a)), p = Reglas.Desprendimiento.claro(c, centro.add(u.scale(10)));
                ventanillas.add(p);
                puestos.add(c.utileria(Atrezo.bloque(c.mundo(), p.add(u.scale(1.5)), Registros.BALANZA.get().defaultBlockState(), new Vector3f(-0.8F, 0, -0.8F), new Vector3f(1.6F))));
                Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 0.6F);
                Reglas.sonar(c, p, SoundEvents.CHAIN_FALL, 1.6F, 1 + 0.1F * i);
            }
            suya[0] = c.azar().nextInt(4);
            suya[1] = (suya[0] + 1 + c.azar().nextInt(3)) % 4;
            error[0] = error[1] = pagando = 0;
            queda = VENCE;
            // cada uno ve solo la del otro: han de decírselo
            for (int i = 0; i < 2 && i < todos.size(); i++) senalar(todos.get(i), ventanillas.get(suya[1 - i]), VENCE);
        }

        private static void senalar(ServerPlayer j, Vec3 p, int ticks) { Paquetes.enviar(j, new Efecto(Efecto.Clase.SALIDA, -1, (float) p.x, (float) p.y, (float) p.z, 0, 1, ticks)); }

        /** Para las pruebas: dónde paga ese hermano. */
        Vec3 ventanilla(int cual) { return ventanillas.isEmpty() ? null : ventanillas.get(suya[cual]); }

        private void cobrar(Circulo c, List<ServerPlayer> todos) {
            if (!Reglas.enPie(todos)) {
                cerrarVentanillas(todos);
                return;
            }
            queda--;
            boolean[] en = new boolean[2];
            for (int i = 0; i < 2; i++) {
                ServerPlayer j = todos.get(i);
                en[i] = lejos(j, ventanillas.get(suya[i])) < RADIO;
                boolean mal = !en[i] && ventanillas.stream().anyMatch(p -> lejos(j, p) < RADIO);
                error[i] = mal ? error[i] + 1 : 0;
                if (error[i] < PAGAN) continue;
                // esa no era: le cobran igual
                error[i] = -PAGAN;
                doler(jefe, j, 4);
                j.knockback(0.7, ventanillaDe(j).x - j.getX(), ventanillaDe(j).z - j.getZ());
                j.hurtMarked = true;
                Reglas.sonar(c, j.position(), SoundEvents.VILLAGER_NO, 1.6F, 0.6F);
                pista(j, "tuerto.otra");
            }
            pagando = en[0] && en[1] ? pagando + 1 : 0;
            if (queda % 5 == 0) for (int i = 0; i < 4; i++) {
                boolean alguien = i == suya[0] && en[0] || i == suya[1] && en[1];
                Efecto.en(c.mundo(), Efecto.Clase.PLATO, ventanillas.get(i), alguien ? Math.max(0.15F, pagando / (float) PAGAN) : 0, RADIO, 14);
            }
            if (pagando % 6 == 5) for (int i = 0; i < 2; i++) Reglas.sonar(c, ventanillas.get(suya[i]), SoundEvents.CHAIN_PLACE, 1.4F, 1 + pagando * 0.02F);
            if (queda < 100 && queda % 20 == 0) for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.6F);
            if (pagando >= PAGAN) {
                cerrarVentanillas(todos);
                for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 20);
                Reglas.sonar(c, jefe.position(), SoundEvents.VILLAGER_HURT, 2, 0.5F);
                jefe.arruinar();
            } else if (queda <= 0) {
                cerrarVentanillas(todos);
                for (ServerPlayer j : todos) {
                    doler(jefe, j, 6);
                    Efecto.sobre(j, Efecto.Clase.NOMBRE_ROTO, 1);
                }
                jefe.heal(jefe.getMaxHealth() * 0.04F);
                Efecto.sobre(jefe, Efecto.Clase.LUZ, 16);
                Reglas.sonar(c, jefe.position(), SoundEvents.VILLAGER_YES, 2, 0.6F);
            }
        }

        private Vec3 ventanillaDe(ServerPlayer j) { return ventanillas.stream().min(java.util.Comparator.comparingDouble(p -> lejos(j, p))).orElse(j.position()); }

        private void cerrarVentanillas(List<ServerPlayer> todos) {
            if (ventanillas.isEmpty()) return;
            for (ServerPlayer j : todos) for (int i = 0; i < 2; i++) senalar(j, ventanillas.get(suya[i]), 0);
            puestos.forEach(Entity::discard);
            puestos.clear();
            ventanillas.clear();
        }

        private void recogerTodo(Circulo c) {
            soltar(c, List.of());
            cerrarVentanillas(c.hermanos());
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            recogerTodo(c);
            jefe.atender(null);
            if (!todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Acunado && e.isAlive()) e.vencer(todos.get(0));
        }

        @Override public void acabar(Circulo c) { recogerTodo(c); }

        @Override
        protected Escena escena(Circulo c, Tuerto jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(-4.4, 3, 5.6, 0, 1.6, 0.2, -1.6, 2.4, 6.2, 0, 1.6, 0.2)), izquierda = Vista.de(f.fijo(-3.4, 2, 3.4, 0.2, 1.6, 0.5)),
                    derecha = Vista.de(f.fijo(3.4, 1.6, 3.6, -0.2, 1.7, 0.5)), abajo = Vista.de(f.fijo(-1.2, 0.8, 3.8, 0, 1.6, 0.3)), cara = Vista.de(f.fijo(0.7, 2.4, 2.9, 0, 2.1, 0.1));
            return Escena.de("cuarto.tuerto",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.5)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // aún le queda la romana
                    Paso.toma(22).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.VILLAGER_NO, 0.5F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.9F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izquierda),
                    Paso.toma(16).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.ESQUIVA)).al(8, m -> f.golpe(SoundEvents.CHAIN_BREAK, 1.1F)),
                    // uno de cada lado, tirando del cinturón
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(abajo),
                    Paso.toma(20).con(abajo).alEmpezar(m -> {
                        f.los(m, Movimiento.TIRAR);
                        f.queja(Accion.CAMBIAR, SoundEvents.VILLAGER_HURT, 0.6F);
                    }).al(10, m -> {
                        f.golpe(SoundEvents.CHAIN_FALL, 0.8F);
                        Efecto.sobre(jefe, Efecto.Clase.LUZ, 40);
                    }),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(22).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.7F);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0.9, 1.7, 3.6, 0, 1.9, 0.2), 14, "tuerto.1.gil", "tuerto.2.daniel").alEmpezar(m -> jefe.posar(Accion.NINGUNA)));
        }
    }

    // --- El Caballero del Yelmo Cerrado -------------------------------------------------------------------

    /**
     * «java yelmo»: va a por David, y solo Daniel le abre la guardia. En la segunda fase corta los tirantes: el suelo se vence hacia ese lado y los arrastra hasta
     * que alguien vuelve a tensar el cable; mientras, va a por quien tira.
     */
    static final class Tirantes extends Pelea<Yelmo> {
        static final int TIRONES = 9, AGUANTA = 400;
        private static final int ENTRE = 7, PRIMERO = 110, CADA = 430, CON_DANIEL = 150;
        private static final float EMPUJA = 0.026F, ALTO = 5;

        private int corte = PRIMERO, lado, queda, tirones, conDaniel;
        private final int[] ultimo = new int[2];
        private boolean estabaAbierto;
        private ServerPlayer tira;
        private Vec3 cabo, puesto;
        private Display cable;

        Tirantes() { super(Yelmo.class); }

        @Override protected float[] cambios() { return new float[] {0.74F}; }
        /** Se va mucho antes de caer. */
        @Override protected float seRinde() { return 0.46F; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            if (jefe.accion() == Accion.CAMBIAR) enderezar(c, todos);
            ServerPlayer david = todos.stream().filter(j -> Hermano.de(j) == Hermano.CAMPANERO && !Caidos.caido(j)).findFirst().orElse(null);
            ServerPlayer daniel = david == null ? null : otro(todos, david.getUUID());
            if (daniel != null && Caidos.caido(daniel)) daniel = null;
            // al volver a cubrirse, un rato con quien lo ha descubierto
            if (estabaAbierto && !jefe.abierto()) conDaniel = CON_DANIEL;
            estabaAbierto = jefe.abierto();
            if (conDaniel > 0) conDaniel--;
            if (tira != null && (Caidos.caido(tira) || !todos.contains(tira))) tira = null;
            jefe.atender(daniel == null || david == null ? null : lado != 0 && tira != null ? tira : conDaniel > 0 ? daniel : david);
            if (lado != 0) inclinado(c, todos);
            else if (david != null && jefe.libre() && conDaniel == 0) {
                if (jefe.fase() > 1 && Reglas.enPie(todos) && corte > 0) corte--;
                if (jefe.fase() > 1 && corte == 0) {
                    if (jefe.cortar()) corte = Math.round(CADA * jefe.dificultad().espera);
                } else if (reloj % 10 == 0) jefe.retar(david);
            }
            if (jefe.gastarTajo() && lado == 0) vencerse(c, todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
        }

        private void consejo(ServerPlayer j) {
            boolean david = Hermano.de(j) == Hermano.CAMPANERO;
            if (lado != 0) pista(j, tira != null && tira != j ? "yelmo.cubre" : "yelmo.cable");
            else if (jefe.accion() == Accion.CARGA) pista(j, david ? "yelmo.reto" : "yelmo.reto.otro");
            else if (jefe.abierto()) pista(j, "yelmo.abierto");
            else if (reloj % 300 < 170) pista(j, david ? "yelmo.david" : "yelmo.daniel");
        }

        // --- El tirante

        private void vencerse(Circulo c, List<ServerPlayer> todos) {
            Vec3 centro = Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen()));
            lado = jefe.getX() >= centro.x ? 1 : -1;
            queda = AGUANTA;
            tirones = 0;
            ultimo[0] = ultimo[1] = -ENTRE;
            tira = null;
            // el cabo suelto queda lejos de él
            double z = jefe.getZ() > centro.z ? -9 : 9;
            cabo = Reglas.Desprendimiento.claro(c, centro.add(lado * 6.5, 0, z));
            Vec3 alto = new Vec3(centro.x + lado * (c.campo().ancho - 0.6), cabo.y + 0.4, cabo.z);
            cable = c.utileria(Atrezo.bloque(c.mundo(), alto, Blocks.CHAIN.defaultBlockState(), new Vector3f(-0.9F, 0, -0.9F), new Vector3f(1.8F, ALTO, 1.8F)));
            for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO})
                c.dar(h, new Faena(cabo, 2.6F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.cable"), true, j -> tirar(c, todos, j)));
            for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.WOOD_BREAK, 2, 0.5F);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, jefe.position(), 1.3F);
        }

        private void tirar(Circulo c, List<ServerPlayer> todos, ServerPlayer j) {
            int i = Hermano.de(j) == Hermano.CAMPANERO ? 1 : 0;
            if (lado == 0 || Caidos.caido(j) || reloj - ultimo[i] < ENTRE) return;
            ultimo[i] = reloj;
            tira = j;
            Reglas.sonar(c, cabo, SoundEvents.CHAIN_PLACE, 1.8F, 0.6F + 0.08F * tirones);
            if (++tirones < TIRONES) return;
            Reglas.sonar(c, cabo, SoundEvents.ANVIL_PLACE, 1.6F, 0.8F);
            enderezar(c, todos);
            // el cable, al tensarse, le cruza la espalda
            if (!jefe.libre()) return;
            Efecto.sobre(jefe, Efecto.Clase.CHOQUE, jefe.getYRot(), 1.6F, 0);
            Reglas.sonar(c, jefe.position(), SoundEvents.CHAIN_BREAK, 2, 1.4F);
            jefe.abrir();
            jefe.perderAguante(50, false);
        }

        private void inclinado(Circulo c, List<ServerPlayer> todos) {
            queda--;
            if (queda % 20 == 0) {
                Efecto.en(c.mundo(), Efecto.Clase.LADEO, cabo, lado, 1, 30);
                Reglas.sonar(c, cabo, SoundEvents.CHAIN_STEP, 2, 0.5F);
            }
            if (queda % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, cabo, tirones / (float) TIRONES, 2.2F, 12);
            for (ServerPlayer j : todos) if (!Caidos.caido(j)) Paquetes.enviar(j, new Paquetes.Empuje(lado * EMPUJA, 0));
            if (queda > 0 && Reglas.enPie(todos)) return;
            boolean tarde = queda <= 0;
            Vec3 p = cabo;
            enderezar(c, todos);
            if (!tarde) return;
            // da un bandazo él solo
            for (ServerPlayer j : todos) doler(jefe, j, 5);
            jefe.heal(jefe.getMaxHealth() * 0.02F);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1.4F);
            Reglas.sonar(c, p, SoundEvents.ANVIL_DESTROY, 2, 0.5F);
        }

        private void enderezar(Circulo c, List<ServerPlayer> todos) {
            if (lado == 0) return;
            lado = 0;
            tira = null;
            for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) c.dar(h, null);
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, cabo, 0, 0, 1);
            if (cable != null) cable.discard();
            cable = null;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            enderezar(c, todos);
            jefe.atender(null);
            // si se cortó la escena con él ya en el aire
            if (puesto != null && !Escenas.activa()) volver();
        }

        @Override public void acabar(Circulo c) { enderezar(c, c.hermanos()); }

        private void volver() {
            jefe.setNoGravity(false);
            jefe.setInvisible(false);
            jefe.teleportTo(puesto.x, puesto.y, puesto.z);
            puesto = null;
        }

        /** Se deja caer por encima del pretil, sin darles la espalda. */
        private Paso saltar(Circulo c, Paso toma) {
            int dura = 22;
            toma.alEmpezar(m -> {
                puesto = jefe.position();
                jefe.setNoGravity(true);
                jefe.posar(Accion.NINGUNA);
            });
            for (int i = 1; i <= dura; i++) {
                float k = i / (float) dura;
                toma.al(8 + i, m -> {
                    if (puesto == null) return;
                    double centro = c.campo().x + c.origen().getX() + 0.5, l = puesto.x >= centro ? 1 : -1, x = puesto.x + (centro + l * (c.campo().ancho + 6) - puesto.x) * k;
                    jefe.teleportTo(x, puesto.y + 9 * k - 15 * k * k, puesto.z);
                    if (k >= 1) jefe.setInvisible(true);
                });
            }
            return toma.al(9, m -> Reglas.sonar(c, jefe.position(), SoundEvents.ARMOR_EQUIP_IRON.value(), 2, 0.7F));
        }

        @Override
        protected Escena escena(Circulo c, Yelmo jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(4.4, 3, 5.8, 0, 1.8, 0.2, 1.8, 2.4, 6.4, 0, 1.8, 0.2)), izquierda = Vista.de(f.fijo(-3.4, 2.1, 3.6, 0.2, 1.8, 0.5)),
                    derecha = Vista.de(f.fijo(3.4, 1.7, 3.6, -0.2, 1.9, 0.5)), abajo = Vista.de(f.fijo(0.6, 0.8, 4, 0, 2, 0.3)), cara = Vista.de(f.fijo(0.7, 2.7, 3, 0, 2.5, 0.1));
            return Escena.de("cuarto.yelmo",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.6)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    Paso.toma(20).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.6F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(izquierda),
                    Paso.toma(16).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(7, m -> f.golpe(SoundEvents.SHIELD_BREAK, 0.8F)),
                    // hoja contra hoja, los dos contra él
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 18)).con(abajo),
                    Paso.toma(16).con(abajo).alEmpezar(m -> f.los(m, Movimiento.EMPUJON)).al(6, m -> {
                        f.golpe(SoundEvents.ANVIL_LAND, 0.7F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.cadaUno(Mando.pulsar(Boton.SALTO), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(20).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.BELL_BLOCK, 0.6F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Lectura.toma(f.fijo(0.5, 2.6, 2.8, 0, 2.5, 0), 26, "yelmo.1.david").alEmpezar(m -> jefe.posar(Accion.NINGUNA)),
                    saltar(c, Paso.toma(46).con(Vista.de(f.fijo(-1.6, 3.2, 7, 0, 1.6, 0)))),
                    Lectura.toma(f.fijo(0, 2.2, -1.2, 0, 1.3, 2.4), 16, "yelmo.2.daniel", "yelmo.3.david"));
        }
    }
}
