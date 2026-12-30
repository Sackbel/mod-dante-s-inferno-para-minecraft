package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Alguacil;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Jefe;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Partera;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** ALTO: destripa. Los jefes menores del primer círculo: lo que hacen a la sala y a los hermanos, sus fases y la escena que acaba con cada uno. */
final class JefesPrimero {
    /** Parte de la vida a la que cambian de fase, y aquella a la que se rinden. */
    static final float CAMBIA = 0.58F, SE_RINDE = 0.2F;

    private JefesPrimero() {}

    static void apuntar() {
        Ganchos.accion("partera", Nombres::new);
        Ganchos.accion("alguacil", Miradas::new);
        Ganchos.accion("juez", JuezPrimero::new);
    }

    /** Lo común: buscar al jefe, pasarlo de fase y citar a los dos cuando no puede más. */
    abstract static class Pelea<J extends Jefe> implements Ganchos.Accion {
        private final Class<J> clase;
        protected J jefe;
        protected int reloj;
        private boolean citada;
        /** La última fase cuya escena ya se ha preparado. */
        private int media;

        Pelea(Class<J> clase) { this.clase = clase; }

        protected boolean vale(J j) { return true; }
        /** Partes de la vida a las que pasa de una fase a otra, y aquella a la que se rinde. */
        protected float[] cambios() { return new float[] {CAMBIA}; }
        protected float seRinde() { return SE_RINDE; }
        /** Si de esa fase se pasa a la siguiente con una escena de botones: la da {@link #escena}. */
        protected boolean conEscena(int fase) { return false; }
        /** Lo primero, cuando ya ha salido del todo. */
        protected void presentar(Circulo c, List<ServerPlayer> todos) {}
        /** Tiempo que está hablando al empezar, si habla. */
        protected int habla() { return 0; }
        @Override public final boolean historia() { return true; }
        protected abstract void pelear(Circulo c, List<ServerPlayer> todos);
        protected abstract void rendido(Circulo c, List<ServerPlayer> todos);
        protected abstract Escena escena(Circulo c, J jefe);

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            float[] cambios = cambios();
            if (jefe != null && !jefe.isAlive()) return false;
            if (jefe == null) {
                for (EnemigoAbismo e : c.enemigos()) if (clase.isInstance(e) && vale(clase.cast(e))) jefe = clase.cast(e);
                if (jefe == null) return false;
                jefe.limitar(jefe.getMaxHealth() * cambios[0]);
            }
            if (jefe.surgiendo()) return false;
            if (reloj++ == 0) presentar(c, todos);
            // han pedido saltar: sin quitarles lo que dice ni la escena en la que cae
            if (c.rindiendo() && reloj > habla() && jefe.libre() && jefe.accion() != Accion.RENDIDO) jefe.setHealth(1);
            int f = jefe.fase();
            if (f <= cambios.length && conEscena(f)) {
                if (media < f && jefe.accion() != Accion.CAMBIAR) {
                    media = f;
                    J j = jefe;
                    c.cita(Cita.jefe(j, cambios[f - 1], () -> escena(c, j), () -> {
                        if (f < cambios.length) j.limitar(j.getMaxHealth() * cambios[f]);
                        j.cambiarDeFase();
                    }));
                }
            } else if (f <= cambios.length && jefe.libre() && jefe.getHealth() <= jefe.getMaxHealth() * cambios[f - 1] + 0.01F) {
                if (f < cambios.length) jefe.limitar(jefe.getMaxHealth() * cambios[f]);
                jefe.cambiarDeFase();
            }
            if (jefe.fase() > cambios.length && !citada && jefe.accion() != Accion.CAMBIAR) {
                citada = true;
                J j = jefe;
                c.cita(Cita.jefe(j, seRinde(), () -> escena(c, j), () -> {
                    List<ServerPlayer> dos = c.hermanos();
                    if (!dos.isEmpty()) j.vencer(dos.get(0));
                }));
            }
            if (jefe.accion() == Accion.RENDIDO) rendido(c, todos);
            else pelear(c, todos);
            return false;
        }
    }

    static void pista(ServerPlayer j, String clave) { if (!Caidos.caido(j)) Reglas.decir(j, "regla." + clave); }
    static ServerPlayer otro(List<ServerPlayer> todos, UUID quien) { return todos.stream().filter(j -> !j.getUUID().equals(quien)).findFirst().orElse(null); }

    // --- La Partera -------------------------------------------------------------------------------------

    /**
     * «java partera»: el nombre arrancado queda en una lápida, y solo puede romperla el hermano. Si tarda, de ella nace un Lapidario; si ya hay uno,
     * la piedra es para ella.
     */
    static final class Nombres extends Pelea<Partera> {
        static final int NACE = 260;
        private static final int GOLPES = 5, ENTRE = 9;
        private static final float CURA = 0.05F;

        private static final class Lapida {
            BlockPos p;
            Vec3 centro;
            UUID dueno;
            Hermano rompe;
            int edad, golpes, ultima = -ENTRE;
        }

        private final List<Lapida> lapidas = new ArrayList<>();

        Nombres() { super(Partera.class); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            for (ServerPlayer j : jefe.arrancados()) alzar(c, j, todos);
            for (Lapida l : List.copyOf(lapidas)) crecer(c, l, todos);
            if (jefe.gastarTemblor() || jefe.accion() == Accion.CAMBIAR && jefe.tiempoAccion() == 27) {
                for (ServerPlayer j : todos) if (!Caidos.caido(j)) Reglas.Desprendimiento.caer(c, Reglas.Desprendimiento.claro(c, j.position()));
            }
            if (jefe.lista() && lapidas.isEmpty() && Reglas.enPie(todos)) jefe.arrancar(todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
        }

        private void consejo(ServerPlayer j) {
            if (jefe.accion() == Accion.CONJURAR) {
                boolean yo = jefe.elegidos().contains(j);
                if (!jefe.elegidos().isEmpty()) pista(j, jefe.elegidos().size() > 1 ? "arrancar.dos" : yo ? "arrancar" : "arrancar.otro");
                return;
            }
            boolean mia = lapidas.stream().anyMatch(l -> l.dueno.equals(j.getUUID())), suya = lapidas.stream().anyMatch(l -> !l.dueno.equals(j.getUUID()));
            if (mia || suya) pista(j, mia && suya ? "sin_nombre.dos" : mia ? "sin_nombre" : "sin_nombre.otro");
        }

        private void alzar(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
            ServerPlayer hermano = otro(todos, j.getUUID());
            BlockPos p = hermano == null ? null : sitio(c, todos);
            if (p == null) return;
            Lapida l = new Lapida();
            l.p = p;
            l.centro = Vec3.atBottomCenterOf(p.offset(c.origen()));
            l.dueno = j.getUUID();
            l.rompe = Hermano.de(hermano);
            lapidas.add(l);
            jefe.quitarNombre(j);
            c.bloque(p.getX(), p.getY(), p.getZ(), Registros.LAPIDA.get().de(Direction.SOUTH, 0));
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, l.centro, 1);
            Efecto.de(j, Efecto.Clase.SIN_NOMBRE, l.centro, 0, 1, NACE);
            Reglas.sonar(c, l.centro, SoundEvents.DEEPSLATE_BREAK, 1.6F, 0.5F);
            Reglas.sonar(c, j.position(), SoundEvents.SOUL_ESCAPE.value(), 2, 0.6F);
            c.dar(l.rompe, new Faena(l.centro, 2.3F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.lapida"), true, x -> romper(c, l, x)));
        }

        /** Un claro ni pegado a ella ni a nadie, y lejos de la otra lápida. */
        private BlockPos sitio(Circulo c, List<ServerPlayer> todos) {
            BlockPos mejor = null;
            double nota = -1;
            for (long x : c.campo().claros) {
                BlockPos p = BlockPos.of(x);
                Vec3 v = Vec3.atBottomCenterOf(p.offset(c.origen()));
                double d = v.distanceTo(jefe.position());
                if (d < 7 || d > 12 || Math.abs(v.y - jefe.getY()) > 2 || todos.stream().anyMatch(j -> j.position().distanceTo(v) < 2)) continue;
                double n = c.azar().nextDouble() + (lapidas.isEmpty() ? 0 : Math.min(16, lapidas.get(0).centro.distanceTo(v)));
                if (n > nota) {
                    nota = n;
                    mejor = p;
                }
            }
            return mejor;
        }

        private void crecer(Circulo c, Lapida l, List<ServerPlayer> todos) {
            l.edad++;
            if (l.edad % 20 == 0) Reglas.sonar(c, l.centro, SoundEvents.WARDEN_HEARTBEAT, 1.4F, 0.6F + 0.8F * l.edad / NACE);
            if (l.edad < NACE) return;
            quitar(c, l);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, l.centro, 1);
            if (c.enemigos().stream().noneMatch(e -> e instanceof Lapidario)) {
                c.refuerzo(Registros.LAPIDARIO.get(), Vec3.atBottomCenterOf(l.p));
                Reglas.sonar(c, l.centro, SoundEvents.RAVAGER_ROAR, 1, 1.3F);
            } else {
                jefe.heal(jefe.getMaxHealth() * CURA);
                Efecto.sobre(jefe, Efecto.Clase.LUZ, 20);
            }
        }

        private void romper(Circulo c, Lapida l, ServerPlayer j) {
            if (!lapidas.contains(l) || l.edad - l.ultima < ENTRE || Caidos.caido(j)) return;
            l.ultima = l.edad;
            Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : l.golpes % 2 == 0 ? Movimiento.LIGERO1 : Movimiento.LIGERO2);
            Reglas.sonar(c, l.centro, SoundEvents.DEEPSLATE_HIT, 1.6F, 0.6F + 0.12F * l.golpes);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, l.centro.add(0, 0.5, 0), 0.5F);
            if (++l.golpes < GOLPES) return;
            quitar(c, l);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, l.centro, 1);
            Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, l.centro, 1);
            Reglas.sonar(c, l.centro, SoundEvents.DEEPSLATE_BREAK, 1.8F, 0.7F);
            Reglas.sonar(c, l.centro, SoundEvents.BELL_BLOCK, 1.2F, 1.4F);
        }

        /** Fuera la piedra, y el nombre vuelve con su dueño. */
        private void quitar(Circulo c, Lapida l) {
            lapidas.remove(l);
            c.bloque(l.p.getX(), l.p.getY(), l.p.getZ(), Blocks.AIR.defaultBlockState());
            c.dar(l.rompe, null);
            if (jefe != null) jefe.devolverNombre(l.dueno);
            for (ServerPlayer j : c.hermanos()) if (j.getUUID().equals(l.dueno)) Efecto.sobre(j, Efecto.Clase.SIN_NOMBRE, 0, 0, 0);
        }

        /** Sin ella, lo que ha tallado se deshace. */
        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            List.copyOf(lapidas).forEach(l -> quitar(c, l));
            if (!todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Lapidario && e.isAlive()) e.vencer(todos.get(0));
        }

        @Override public void acabar(Circulo c) { List.copyOf(lapidas).forEach(l -> quitar(c, l)); }

        @Override
        protected Escena escena(Circulo c, Partera jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(-3.6, 3.4, 5.6, 0, 1.6, 0.4, 3.2, 2.6, 5.2, 0, 1.7, 0.4)), brazo = Vista.de(f.fijo(-3, 2.3, 3.2, -0.6, 1.7, 0.6)),
                    alto = Vista.de(f.fijo(0.2, 1, 4.8, 0, 2.4, 0.3)), cara = Vista.de(f.fijo(0.7, 2.1, 3.4, 0, 2.3, 0));
            return Escena.de("primero.partera",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.7, 1.5)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    Paso.toma(16).con(lejos).alEmpezar(m -> f.los(m, Movimiento.CONJURO)).al(4, m -> f.queja(Accion.TAMBALEO, SoundEvents.RAVAGER_HURT, 0.6F)),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(brazo),
                    Paso.toma(16).con(brazo).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(7, m -> f.golpe(SoundEvents.CHAIN_BREAK, 0.6F)),
                    Paso.toma(24).con(brazo).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.RAVAGER_ROAR, 0.7F)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(brazo),
                    Paso.toma(16).con(alto).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.7F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 14)).con(alto),
                    Paso.cadaUno(Mando.pulsar(Boton.SALTO), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(20).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> f.golpe(SoundEvents.DEEPSLATE_BREAK, 0.5F)),
                    Lectura.toma(f.fijo(0.7, 2.1, 3.4, 0, 2.2, 0), 14, "partera.1.partera"));
        }
    }

    // --- El Alguacil -----------------------------------------------------------------------------------

    /** «java alguacil»: mira a uno y solo lo hiere el otro; cambia de vez en cuando. En la segunda fase son dos, uno para cada hermano. */
    static final class Miradas extends Pelea<Alguacil> {
        static final int CADA = 200, CADA_CAREO = 340;
        private Alguacil copia;
        private boolean pedida;
        private int turno, proximo;

        Miradas() { super(Alguacil.class); }

        @Override protected boolean vale(Alguacil a) { return !a.esCopia(); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            boolean dos = jefe.fase() > 1;
            if (dos && jefe.accion() != Accion.CAMBIAR) desdoblar(c);
            boolean quieto = jefe.accion() == Accion.NINGUNA && (copia == null || copia.accion() == Accion.NINGUNA || copia.surgiendo());
            // quien se desconecta y vuelve ya no es el mismo para él
            if (todos.size() > 1 && todos.stream().noneMatch(jefe::mira)) proximo = 0;
            if (--proximo <= 0 && quieto && Reglas.enPie(todos)) {
                proximo = dos ? CADA_CAREO : CADA;
                turno++;
                repartir(todos);
                for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.BELL_BLOCK, 1.2F, 0.8F);
            }
            if (reloj % 20 == 0) {
                mirar(jefe, todos);
                if (copia != null) mirar(copia, todos);
            }
            int va = (dos ? CADA_CAREO : CADA) - proximo;
            if (reloj % 10 == 0 && va < 110 && Reglas.enPie(todos)) {
                for (ServerPlayer j : todos) pista(j, copia != null ? "careo" : jefe.mira(j) ? jefe.abierto() ? "mirada.abierto" : "mirada" : "mirada.otro");
            }
        }

        private void repartir(List<ServerPlayer> todos) {
            jefe.acusar(todos.get(turno % todos.size()));
            if (copia != null) copia.acusar(todos.get((turno + 1) % todos.size()));
        }

        private static void mirar(Alguacil a, List<ServerPlayer> todos) {
            for (ServerPlayer j : todos) if (a.mira(j)) Efecto.sobre(a, Efecto.Clase.MIRADA, a.abierto() ? 0 : 1, j.getId(), 26);
        }

        /** Tras rendirse y rehacerse, vuelven a ser dos. */
        private void desdoblar(Circulo c) {
            if (copia != null && !copia.isAlive()) copia = null;
            if (copia != null) return;
            if (!pedida) {
                pedida = true;
                Vec3 lado = Vec3.directionFromRotation(0, jefe.getYRot() + 90).scale(4), p = Reglas.Desprendimiento.claro(c, jefe.position().add(lado));
                BlockPos o = c.origen();
                c.refuerzo(Registros.ALGUACIL.get(), p.subtract(o.getX(), o.getY(), o.getZ()));
                return;
            }
            for (EnemigoAbismo e : c.enemigos()) if (e instanceof Alguacil a && a != jefe && a.isAlive() && !a.esCopia()) {
                a.copiar(jefe);
                copia = a;
                pedida = false;
                proximo = 0;
            }
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Alguacil a && a != jefe && a.isAlive()) {
                a.copiar(jefe);
                a.desvanecer();
            }
            copia = null;
        }

        @Override
        protected Escena escena(Circulo c, Alguacil jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(4, 3.6, 5.4, 0, 1.8, 0.4, 0.4, 2.6, 6, 0, 1.9, 0.4)), izquierda = Vista.de(f.fijo(-3.2, 2.2, 3.4, 0.2, 2, 0.4)),
                    derecha = Vista.de(f.fijo(0.5, 1.1, 4.6, -0.2, 2.2, 0.4)), cara = Vista.de(f.fijo(0.3, 2.6, 2.6, 0, 2.7, 0));
            return Escena.de("primero.alguacil",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.4)),
                    Paso.toma(20).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.CHAIN_PLACE, 0.5F)),
                    Paso.cadaUno(Mando.pulsar(Boton.SALTO), Mando.pulsar(Boton.GUARDIA)).con(izquierda),
                    Paso.toma(16).con(izquierda).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.ESQUIVA);
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1.1F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.CAMPANERO, Mando.mantener(Boton.ACCION, 26)).con(derecha),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO)).al(7, m -> f.golpe(SoundEvents.CHAIN_BREAK, 0.8F)),
                    // la cara que lleva puesta sale de un tirón
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 14)).con(cara),
                    Paso.aLaVez(Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(18).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.GLASS_BREAK, 0.5F);
                        jefe.acusar(null);
                    }),
                    Lectura.toma(f.fijo(0.5, 2.2, 3.4, 0, 2.3, 0), 14, "alguacil.1.alguacil"));
        }

    }

    // --- Las escenas -----------------------------------------------------------------------------------

    /** Sitios y planos de una escena junto a un jefe: x a su izquierda, z hacia el centro de la sala, que es por donde se le ve. */
    static final class Foro {
        private final Circulo c;
        private final Jefe jefe;
        private final Vec3 o, frente, lado;
        private boolean firme;

        Foro(Circulo c, Jefe jefe) { this(c, jefe, null); }

        /** {@code hacia}: adónde mira él; con null, al centro de la sala. */
        Foro(Circulo c, Jefe jefe, Vec3 hacia) {
            this.c = c;
            this.jefe = jefe;
            o = jefe.position();
            Vec3 centro = Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen())), v = centro.subtract(o).multiply(1, 0, 1);
            frente = hacia != null ? hacia : v.length() < 2 ? new Vec3(0, 0, -1) : v.normalize();
            lado = new Vec3(frente.z, 0, -frente.x);
        }

        /** No se vuelve hacia nadie mientras dure: a los grandes se les nota mucho. La pelea lo suelta después con {@link #soltar}. */
        Foro firme() {
            firme = true;
            return this;
        }

        private void clavar() {
            if (!firme) return;
            jefe.setTarget(null);
            jefe.setNoAi(true);
            encarar(jefe);
        }

        static void soltar(Jefe jefe) { if (jefe.isNoAi()) jefe.setNoAi(false); }

        Vec3 p(double x, double y, double z) { return o.add(lado.scale(x)).add(frente.scale(z)).add(0, y, 0); }
        Plano fijo(double... d) { return Plano.fijo(p(d[0], d[1], d[2]), p(d[3], d[4], d[5])); }
        Plano entre(double... d) { return Plano.entre(p(d[0], d[1], d[2]), p(d[3], d[4], d[5]), p(d[6], d[7], d[8]), p(d[9], d[10], d[11])); }

        /** A cada lado de él, donde haya suelo. */
        void colocar(Marcha m, double x, double z) {
            m.colocar(Hermano.SEPULTURERO, Reglas.Desprendimiento.claro(c, p(-x, 0, z)), o);
            m.colocar(Hermano.CAMPANERO, Reglas.Desprendimiento.claro(c, p(x, 0, z)), o);
            encarar(jefe);
            clavar();
        }

        private void encarar(Jefe e) {
            float giro = Efecto.hacia(o, p(0, 0, 1));
            e.setYRot(giro);
            e.setYBodyRot(giro);
            e.setYHeadRot(giro);
        }

        /** A otro que también sale en la escena, donde haya suelo. */
        void poner(Jefe e, double x, double z) {
            Vec3 v = Reglas.Desprendimiento.claro(c, p(x, 0, z));
            e.teleportTo(v.x, v.y, v.z);
            encarar(e);
        }

        void los(Marcha m, Movimiento que) { for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) m.representar(h, que); }

        void queja(Accion a, SoundEvent s, float tono) {
            clavar();
            jefe.posar(a);
            Reglas.sonar(c, o, s, 1.4F, tono);
        }

        void golpe(SoundEvent s, float tono) {
            clavar();
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, p(0, 1.6, 0.6), 0.7F);
            Reglas.sonar(c, o, s, 1.6F, tono);
        }
    }
}
