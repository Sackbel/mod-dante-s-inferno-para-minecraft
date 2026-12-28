package com.nueveabismos.circulo;

import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Novia;
import com.nueveabismos.entidad.Pretendiente;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del segundo círculo. */
final class JefesSegundo {
    private JefesSegundo() {}

    static void apuntar() {
        Ganchos.accion("pretendiente", Sortijas::new);
        Ganchos.accion("novias", Plantadas::new);
        Ganchos.accion("reina", ReinaSegundo::new);
    }

    // --- El Pretendiente --------------------------------------------------------------------------------

    /**
     * «java pretendiente»: cada sortija que uno le tira ha de aplastarla el otro antes de que vuelva a su dedo; sin ninguna, se le puede herir de verdad.
     * En la segunda fase encadena a uno para casarse, y el otro tiene que cruzarse entre los dos.
     */
    static final class Sortijas extends Pelea<Pretendiente> {
        static final int VUELVE = 180;
        private static final float TIRON = 0.055F;
        private static final int CRUZA = 4;

        private static final class Sortija {
            Vec3 centro;
            Hermano aplasta;
            int edad;
        }

        private final List<Sortija> sueltas = new ArrayList<>();
        private ServerPlayer novio;
        private int cruzado, turno;

        Sortijas() { super(Pretendiente.class); }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            List<ServerPlayer> arrancan = jefe.arrancan();
            if (jefe.accion() == Accion.CAMBIAR) quitarTodas(c);
            else for (ServerPlayer j : arrancan) soltar(c, j, todos);
            for (Sortija s : List.copyOf(sueltas)) envejecer(c, s);
            if (jefe.sortijas() == 0 && sueltas.isEmpty() && jefe.libre() && !jefe.abierto()) jefe.desnudar();
            if (jefe.listo() && Reglas.enPie(todos)) jefe.pedir(todos.get(turno++ % todos.size()));
            pedida(c, todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j);
        }

        private void consejo(ServerPlayer j) {
            if (novio != null) pista(j, novio == j ? "pedida" : "pedida.otro");
            else if (sueltas.stream().anyMatch(s -> s.aplasta == Hermano.de(j))) pista(j, "sortija");
            else if (!sueltas.isEmpty()) pista(j, "sortija.otro");
            else if (jefe.abierto()) pista(j, "sortijas.sin");
            else if (reloj % 400 < 100) pista(j, "sortijas");
        }

        private void soltar(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
            ServerPlayer hermano = otro(todos, j.getUUID());
            if (hermano == null || jefe.sortijas() == 0) return;
            Hermano h = Hermano.de(hermano);
            if (sueltas.stream().anyMatch(s -> s.aplasta == h)) return;
            Vec3 p = sitio(c);
            if (p == null) return;
            Sortija s = new Sortija();
            s.centro = p;
            s.aplasta = h;
            sueltas.add(s);
            jefe.ponerSortijas(jefe.sortijas() - 1);
            Efecto.en(c.mundo(), Efecto.Clase.SORTIJA, p, 0, 1, VUELVE);
            Reglas.sonar(c, jefe.position(), SoundEvents.ANVIL_LAND, 0.7F, 1.7F);
            Reglas.sonar(c, p, SoundEvents.AMETHYST_BLOCK_CHIME, 2, 1.3F);
            c.dar(h, new Faena(p, 2.2F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.sortija"), true, x -> aplastar(c, s, x)));
        }

        /** Un claro ni pegado a él ni lejos, y apartado de la otra que haya. */
        private Vec3 sitio(Circulo c) {
            Vec3 mejor = null;
            double nota = -1;
            for (long l : c.campo().claros) {
                Vec3 v = Vec3.atBottomCenterOf(BlockPos.of(l).offset(c.origen()));
                double d = v.distanceTo(jefe.position());
                if (d < 4.5 || d > 8.5 || Math.abs(v.y - jefe.getY()) > 2) continue;
                double n = c.azar().nextDouble() * 3 + (sueltas.isEmpty() ? 0 : Math.min(8, sueltas.get(0).centro.distanceTo(v)));
                if (n > nota) {
                    nota = n;
                    mejor = v;
                }
            }
            return mejor;
        }

        private void envejecer(Circulo c, Sortija s) {
            if (++s.edad % 20 == 0) Reglas.sonar(c, s.centro, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8F + s.edad / (float) VUELVE);
            if (s.edad < VUELVE) return;
            quitar(c, s);
            jefe.ponerSortijas(jefe.sortijas() + 1);
            Reglas.sonar(c, jefe.position(), SoundEvents.ARMOR_EQUIP_GOLD.value(), 1.6F, 1);
        }

        private void aplastar(Circulo c, Sortija s, ServerPlayer j) {
            if (!sueltas.contains(s) || Caidos.caido(j)) return;
            Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
            quitar(c, s);
            Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, s.centro, 1);
            Reglas.sonar(c, s.centro, SoundEvents.ANVIL_DESTROY, 1, 1.5F);
            Reglas.sonar(c, jefe.position(), SoundEvents.WANDERING_TRADER_HURT, 1.6F, 0.5F);
        }

        private void quitar(Circulo c, Sortija s) {
            sueltas.remove(s);
            c.dar(s.aplasta, null);
            Efecto.en(c.mundo(), Efecto.Clase.SORTIJA, s.centro, 0, 0, 0);
        }

        private void quitarTodas(Circulo c) { List.copyOf(sueltas).forEach(s -> quitar(c, s)); }

        private void pedida(Circulo c, List<ServerPlayer> todos) {
            if (jefe.gastarCompromiso()) {
                quitarTodas(c);
                jefe.casarse();
            }
            ServerPlayer j = jefe.novio();
            if (j != novio) {
                if (novio != null) Efecto.sobre(novio, Efecto.Clase.HILO, 0, 0, 0);
                novio = j;
                cruzado = 0;
            }
            if (j == null) return;
            if (jefe.tiempoAccion() % 5 == 0) Efecto.sobre(j, Efecto.Clase.HILO, 3, jefe.getId(), 12);
            if (jefe.tiempoAccion() < 12) return;
            Vec3 v = jefe.position().subtract(j.position()).multiply(1, 0, 1);
            double largo = v.length();
            if (largo > 0.1) {
                Vec3 u = v.scale(TIRON / largo);
                Paquetes.enviar(j, new Paquetes.Empuje((float) u.x, (float) u.z));
            }
            ServerPlayer h = otro(todos, j.getUUID());
            cruzado = h != null && !Caidos.caido(h) && enMedio(j.position(), jefe.position(), h.position()) ? cruzado + 1 : 0;
            if (cruzado < CRUZA) return;
            jefe.rechazar();
            jefe.ponerSortijas(jefe.sortijas() - 1);
            Efecto.sobre(j, Efecto.Clase.HILO, 0, 0, 0);
            novio = null;
            Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, h.position().add(0, 1, 0), 1);
        }

        /** Si {@code h} pisa la cadena que va de uno a otro. */
        static boolean enMedio(Vec3 a, Vec3 b, Vec3 h) {
            double dx = b.x - a.x, dz = b.z - a.z, l = dx * dx + dz * dz;
            if (l < 0.5) return false;
            double t = ((h.x - a.x) * dx + (h.z - a.z) * dz) / l;
            return t > 0.12 && t < 0.88 && Math.hypot(a.x + dx * t - h.x, a.z + dz * t - h.z) < 1.2 && Math.abs(h.y - a.y) < 3;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) { acabar(c); }

        @Override
        public void acabar(Circulo c) {
            quitarTodas(c);
            if (novio != null) Efecto.sobre(novio, Efecto.Clase.HILO, 0, 0, 0);
            novio = null;
        }

        @Override
        protected Escena escena(Circulo c, Pretendiente jefe) {
            Foro f = new Foro(c, jefe);
            Vista lejos = Vista.de(f.entre(-4, 3, 5.6, 0, 1.8, 0.4, -0.6, 2.4, 6.2, 0, 1.9, 0.4)), izquierda = Vista.de(f.fijo(-3.2, 2.4, 3.6, 0.2, 2, 0.5)),
                    derecha = Vista.de(f.fijo(3.2, 1.6, 3.8, -0.2, 2, 0.5)), manos = Vista.de(f.fijo(0.4, 1.1, 4.4, 0, 2.2, 0.4)), cara = Vista.de(f.fijo(0.8, 2.5, 3.3, 0, 2.6, 0));
            return Escena.de("segundo.pretendiente",
                    Paso.toma(12).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 1.5)),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // abre todos los brazos para abrazarlos a los dos
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE_IMPARABLE, SoundEvents.VINDICATOR_CELEBRATE, 0.6F)),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.SALTO)).con(izquierda),
                    Paso.toma(14).con(izquierda).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.ESQUIVA)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(derecha),
                    Paso.toma(16).con(derecha).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1.1F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    // un anillo detrás de otro
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(manos),
                    Paso.toma(18).con(manos).alEmpezar(m -> f.golpe(SoundEvents.CHAIN_BREAK, 1.4F)).al(6, m -> f.golpe(SoundEvents.CHAIN_BREAK, 1.2F))
                            .al(12, m -> f.queja(Accion.TAMBALEO, SoundEvents.WANDERING_TRADER_HURT, 0.5F)),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.GOLPE)).con(cara),
                    Paso.toma(20).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> f.golpe(SoundEvents.ANVIL_DESTROY, 0.7F)),
                    Lectura.toma(f.fijo(0.8, 2.4, 3.6, 0, 2.4, 0), 14, "pretendiente.1.pretendiente"));
        }
    }

    // --- Las Tres Novias --------------------------------------------------------------------------------

    /**
     * «java novias»: tres cuerpos y una vida. A la que no le hagan caso se le acaba la paciencia y llora, y eso lo pagan los dos. En la segunda fase
     * tiran el ramo: van las tres a por quien lo lleve, y hay que pasárselo hasta que se deshaga y se peleen por él.
     */
    static final class Plantadas extends Pelea<Novia> {
        static final int PACIENCIA = 240, PACIENCIA_RAMO = 300, PINCHA = 280, MINIMO = 130, PASES = 3;
        private static final int PRIMERO = 160, CADA = 380;
        private static final double PASA = 2.4, SEPARA = 6;
        private static final float DANO_RAMO = 6, APURO = 0.35F;

        private final List<Novia> todas = new ArrayList<>();
        private ServerPlayer lleva;
        private Entity ramo;
        private int proximo = PRIMERO, queda, pases, suelo;
        private boolean separados, turno;

        Plantadas() { super(Novia.class); }

        @Override protected boolean vale(Novia n) { return !n.esCopia(); }
        @Override protected float seRinde() { return 0.18F; }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            // salen una tras otra: la primera es la de verdad, y desde que asoman ya se sabe quién es quién
            if (todas.size() < 3) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Novia n && !todas.contains(n)) {
                n.ser(todas.size() % 3);
                if (!todas.isEmpty()) n.copiar(todas.get(0));
                todas.add(n);
            }
            return super.tick(c, todos);
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            for (Novia n : todas) {
                if (n == jefe || !n.isAlive()) continue;
                if (n.accion() == Accion.RENDIDO) n.rehacerse(0);
                if (n.fase() < jefe.fase() && n.libre()) n.cambiarDeFase();
            }
            if (jefe.accion() == Accion.CAMBIAR) quitarRamo();
            boolean llora = todas.stream().anyMatch(n -> n.accion() == Accion.CONJURAR);
            if (lleva == null && suelo == 0) for (Novia n : todas) llora |= esperar(n, llora, todos);
            if (jefe.fase() > 1) ramo(c, todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(j, llora);
        }

        private int paciencia() { return Math.round((jefe.fase() > 1 ? PACIENCIA_RAMO : PACIENCIA) * jefe.dificultad().espera); }

        /** Si se ha puesto a llorar. */
        private boolean esperar(Novia n, boolean llora, List<ServerPlayer> todos) {
            if (!n.isAlive() || n.surgiendo() || n.accion() == Accion.CAMBIAR || n.accion() == Accion.CONJURAR) return false;
            // si uno está en el suelo, bastante tiene el otro
            if (n.sola() < paciencia() && Reglas.enPie(todos)) n.esperar();
            if (reloj % 8 == 0) Efecto.sobre(n, Efecto.Clase.DESPECHO, Math.max(0, 1 - n.sola() / (float) paciencia()), 0, 14);
            return !llora && n.sola() >= paciencia() && n.plantar();
        }

        private void consejo(ServerPlayer j, boolean llora) {
            if (lleva != null) pista(j, lleva == j ? "ramo" : "ramo.otro");
            else if (suelo > 0) pista(j, "ramo.suelo");
            else if (llora) pista(j, "llanto");
            else if (todas.stream().anyMatch(n -> n.sola() > paciencia() * (1 - APURO))) pista(j, "plantada");
        }

        // --- El ramo

        private void ramo(Circulo c, List<ServerPlayer> todos) {
            for (Novia n : todas) if (n.gastarRamo() && lleva == null && suelo == 0 && Reglas.enPie(todos)) {
                lleva = todos.get((turno ? 1 : 0) % todos.size());
                turno = !turno;
                pases = 0;
                queda = PINCHA;
                separados = false;
                ramo = c.utileria(Atrezo.deslizar(Atrezo.bloque(c.mundo(), sobre(lleva), Blocks.FLOWERING_AZALEA.defaultBlockState(), new Vector3f(-0.3F, 0, -0.3F), new Vector3f(0.6F)), 2));
                todas.forEach(Novia::atendida);
            }
            if (suelo > 0) {
                if (--suelo == 0) quitarRamo();
                return;
            }
            if (lleva == null) {
                if (proximo > 0) proximo--;
                else if (Reglas.enPie(todos)) for (Novia n : todas) if (n.isAlive() && n.tirar()) {
                    proximo = Math.round(CADA * jefe.dificultad().espera);
                    break;
                }
                return;
            }
            if (!todos.contains(lleva) || !Reglas.enPie(todos)) {
                quitarRamo();
                return;
            }
            for (Novia n : todas) n.atender(lleva);
            ramo.setPos(sobre(lleva));
            queda--;
            if (queda % 5 == 0) Efecto.sobre(lleva, Efecto.Clase.RAMO, Mth.clamp(queda / (float) PINCHA, 0, 1), pases / (float) PASES, 10);
            if (queda < 80 && queda % 10 == 0) Reglas.sonar(c, lleva.position(), SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 1.6F - queda * 0.008F);
            ServerPlayer h = otro(todos, lleva.getUUID());
            double d = h == null ? 99 : h.distanceTo(lleva);
            if (d > SEPARA) separados = true;
            if (separados && d < PASA) pasar(c, h);
            else if (queda <= 0) pinchar(c);
        }

        private static Vec3 sobre(ServerPlayer j) { return j.position().add(0, 2.35, 0); }

        private void pasar(Circulo c, ServerPlayer h) {
            separados = false;
            pases++;
            Efecto.sobre(lleva, Efecto.Clase.RAMO, 0, 0, 0);
            Reglas.sonar(c, h.position(), SoundEvents.FLOWERING_AZALEA_PLACE, 1.8F, 1.2F);
            Reglas.sonar(c, h.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, 0.7F + 0.25F * pases);
            if (pases < PASES) {
                lleva = h;
                queda = Math.max(queda, MINIMO);
                return;
            }
            // ya no aguanta más manos: al suelo, y que se arreglen entre ellas
            Vec3 p = Reglas.Desprendimiento.claro(c, h.position().lerp(lleva.position(), 0.5));
            soltar();
            suelo = Novia.TICKS_DISPUTA;
            ramo.setPos(p.add(0, 0.05, 0));
            todas.forEach(n -> n.disputar(p));
            Reglas.sonar(c, p, SoundEvents.CAT_HISS, 2, 0.5F);
            Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, p, 1);
        }

        private void pinchar(Circulo c) {
            ServerPlayer j = lleva;
            quitarRamo();
            j.hurt(jefe.damageSources().mobAttack(jefe), DANO_RAMO * jefe.dificultad().dano);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, sobre(j), 0.8F);
            Reglas.sonar(c, j.position(), SoundEvents.SWEET_BERRY_BUSH_BREAK, 2, 0.6F);
            Reglas.sonar(c, j.position(), SoundEvents.VEX_CHARGE, 1.4F, 0.6F);
        }

        private void soltar() {
            if (lleva != null) Efecto.sobre(lleva, Efecto.Clase.RAMO, 0, 0, 0);
            lleva = null;
            todas.forEach(n -> n.atender(null));
        }

        private void quitarRamo() {
            soltar();
            suelo = 0;
            if (ramo != null) ramo.discard();
            ramo = null;
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            quitarRamo();
            for (Novia n : todas) if (n != jefe && n.isAlive() && n.accion() != Accion.RENDIDO) n.rendir();
        }

        @Override public void acabar(Circulo c) { quitarRamo(); }

        @Override
        protected Escena escena(Circulo c, Novia jefe) {
            Foro f = new Foro(c, jefe);
            List<Novia> damas = todas.stream().filter(n -> n != jefe && n.isAlive()).toList();
            Vista lejos = Vista.de(f.entre(-4.4, 3.6, 6.2, 0, 1.6, 0, 0, 2.6, 7, 0, 1.7, 0)), una = Vista.de(f.fijo(-5.6, 2.3, 2.2, -2.2, 1.6, 0.6)),
                    otra = Vista.de(f.fijo(5.6, 2.3, 2.2, 2.2, 1.6, 0.6)), medio = Vista.de(f.fijo(0.2, 1.3, 4.6, 0, 2, 0.2)), cara = Vista.de(f.fijo(0.7, 2.2, 3.3, 0, 2.1, 0));
            return Escena.de("segundo.novias",
                    Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 1.6, 2);
                        for (int i = 0; i < damas.size(); i++) f.poner(damas.get(i), i == 0 ? -2.6 : 2.6, -0.4);
                    }),
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                    // la de cada lado va a por el que tiene más cerca
                    Paso.toma(16).con(una).alEmpezar(m -> gesto(damas, 0, Accion.ATAQUE)),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(una),
                    Paso.toma(16).con(una).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.BARRIDO)).al(7, m -> {
                        f.golpe(SoundEvents.GLASS_BREAK, 0.8F);
                        gesto(damas, 0, Accion.ATURDIDO);
                    }),
                    Paso.toma(16).con(otra).alEmpezar(m -> gesto(damas, 1, Accion.ATAQUE)),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(otra),
                    Paso.toma(16).con(otra).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 1.2F);
                        gesto(damas, 1, Accion.ATURDIDO);
                    }),
                    Paso.toma(20).con(medio).alEmpezar(m -> f.queja(Accion.CONJURAR, SoundEvents.GHAST_WARN, 0.7F)),
                    Paso.aLaVez(Mando.mantener(Boton.ACCION, 30)).con(medio),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.SALTO)).con(cara),
                    Paso.toma(20).con(cara).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                    }).al(12, m -> {
                        f.golpe(SoundEvents.GLASS_BREAK, 0.5F);
                        jefe.posar(Accion.ATURDIDO);
                    }),
                    Lectura.toma(f.entre(0.7, 2.2, 3.6, 0, 2, 0, 0.2, 2.8, 6.4, 0, 1.6, 0), 14, "novias.1.novias"));
        }

        private static void gesto(List<Novia> damas, int cual, Accion a) { if (cual < damas.size()) damas.get(cual).posar(a); }
    }
}
