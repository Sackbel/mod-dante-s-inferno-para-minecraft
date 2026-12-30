package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.JefesPrimero.Foro;
import com.nueveabismos.circulo.JefesPrimero.Pelea;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Ala;
import com.nueveabismos.entidad.Encadenado;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Jefe;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.pista;

/** ALTO: destripa. Los jefes menores del noveno círculo. */
public final class JefesNoveno {
    private JefesNoveno() {}

    static void apuntar() {
        Ganchos.accion("encadenados", Cadena::new);
        Ganchos.accion("ala", Vuelo::new);
        Ganchos.accion("caido", CaidoNoveno::new);
    }

    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }
    private static Vec3 llano(Vec3 v) { return v.multiply(1, 0, 1); }

    /** Ya le toca cambiar de fase: que deje lo que tenga a medias, o al curarse se le pasaría. */
    private static boolean cambia(Jefe e) { return e.fase() == 1 && e.getHealth() <= e.getMaxHealth() * JefesPrimero.CAMBIA + 0.01F; }

    private static void doler(EnemigoAbismo e, ServerPlayer j, float dano) {
        j.hurt(j.damageSources().mobAttack(e), dano * e.dificultad().dano);
    }

    // --- Los dos hermanos -------------------------------------------------------------------------------------

    /**
     * «java encadenados» (con dos en la oleada y, si se quiere, «java grilletes»): de pie apenas les duele nada. Uno voltea al otro por la cadena y se lo arroja a
     * un hermano; mientras la cadena está tendida, los hermanos cruzan la suya por encima, tirante, uno a cada lado, y al trabarse se caen los dos. En la segunda
     * fase también corren con la cadena entre ambos para llevárselos: los paran juntos y en guardia, o la esquivan.
     */
    public static final class Cadena extends Pelea<Encadenado> {
        public enum Estado { NADA, VOLTEA, VUELA, TENDIDO, RECOGE, SIEGA }

        static final int VOLTEA = 46, FIJA = 16, VUELA = 10, TENDIDO = 150, TENDIDO_LUEGO = 115, RECOGE = 12, CORRE = 44;
        public static final int TRABA = 26;
        /** Lo que han de abrirse los hermanos, lo cerca que han de estar para pararla y hasta dónde llega la cadena. */
        public static final double TIRANTE = 5, JUNTOS = 2.8;
        private static final double LARGO = 9.5, MEDIA = 4.4, PASO = 0.5, GRUESO = 0.95;
        private static final int CADA = 150, PRIMERA = 70;

        private final List<Encadenado> dos = new ArrayList<>();
        private final Set<UUID> segados = new HashSet<>();
        private Estado estado = Estado.NADA;
        private Encadenado lanza, va;
        private ServerPlayer blanco;
        private Vec3 desde, cae, rumbo;
        private double giro, radio, trabada;
        private int t, turno, proxima = PRIMERA;

        Cadena() { super(Encadenado.class); }

        // --- Para las pruebas
        public Estado estado() { return estado; }
        public Encadenado lanza() { return lanza; }
        public Encadenado arrojado() { return va; }
        public double trabada() { return trabada; }

        @Override protected boolean vale(Encadenado e) { return !e.esCopia(); }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (dos.size() < 2) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Encadenado x && !dos.contains(x) && dos.size() < 2) {
                x.ser(!dos.isEmpty());
                if (!dos.isEmpty()) x.copiar(dos.get(0));
                dos.add(x);
            }
            return super.tick(c, todos);
        }

        @Override protected int habla() { return 21 + 90 * 2; }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            if (reloj == 21 || reloj == 111) for (ServerPlayer j : todos) Voces.decir(j, reloj == 21 ? "encadenados.1.mayor" : "encadenados.2.menor");
            if (dos.size() < 2 || dos.stream().anyMatch(e -> !e.isAlive() || e.isRemoved())) return;
            Encadenado otro = dos.get(1);
            for (Encadenado e : dos) Foro.soltar(e);
            if (otro.accion() == Accion.RENDIDO) otro.rehacerse(0);
            if (otro.fase() < jefe.fase() && otro.libre()) otro.cambiarDeFase();
            boolean enPie = Reglas.enPie(todos);
            for (Encadenado e : dos) e.arropar(enPie);
            boolean cruza = estado == Estado.TENDIDO && enPie && cruzan(todos);
            if (reloj % 5 == 0) Efecto.sobre(jefe, Efecto.Clase.HILO, estado == Estado.NADA || estado == Estado.TENDIDO && !cruza ? 4 : 5, otro.getId(), 12);
            if (!enPie || cambia(jefe) || dos.stream().anyMatch(e -> e.accion() == Accion.CAMBIAR || e.surgiendo())) {
                dejar(c);
                if (!enPie && reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, "encadenados.solo");
                return;
            }
            if (dos.stream().anyMatch(e -> e.sePuedeRematar() || e.accion() == Accion.REMATADO)) {
                dejar(c);
                if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, "encadenados.caidos");
                return;
            }
            t++;
            switch (estado) {
                case NADA -> esperar(c, todos);
                case VOLTEA -> voltear(c, todos);
                case VUELA -> volar(c, todos);
                case TENDIDO -> tender(c, todos, cruza);
                case RECOGE -> recoger(c, todos);
                case SIEGA -> segar(c, todos);
            }
        }

        private void pasar(Estado e) {
            estado = e;
            t = 0;
        }

        private void esperar(Circulo c, List<ServerPlayer> todos) {
            // no se separan más de lo que da la cadena
            Vec3 v = llano(dos.get(1).position().subtract(jefe.position()));
            if (v.length() > LARGO) {
                Vec3 u = v.normalize().scale(0.16);
                jefe.setDeltaMovement(jefe.getDeltaMovement().add(u));
                dos.get(1).setDeltaMovement(dos.get(1).getDeltaMovement().subtract(u));
            }
            if (reloj % 10 == 0 && proxima > 40) for (ServerPlayer j : todos) pista(j, "encadenados.enteros");
            if (--proxima > 0) return;
            for (Encadenado e : dos) e.esperar(20);
            if (dos.stream().anyMatch(e -> e.accion() != Accion.NINGUNA)) return;
            turno++;
            if (jefe.fase() > 1 && turno % 2 == 0) {
                empezarSiega(c, todos);
                return;
            }
            // en la primera fase siempre arroja el mismo; después, también el otro
            boolean alReves = jefe.fase() > 1 && turno % 4 == 1;
            lanza = dos.get(alReves ? 1 : 0);
            va = dos.get(alReves ? 0 : 1);
            blanco = todos.get(turno % todos.size());
            lanza.iniciar(Accion.CONJURAR);
            va.iniciar(Accion.AGARRAR);
            Vec3 d = llano(va.position().subtract(lanza.position()));
            giro = Math.atan2(d.z, d.x);
            radio = Math.max(1.5, d.length());
            Efecto.sobre(blanco, Efecto.Clase.LLAMADO, 0, 1, VOLTEA + VUELA);
            Reglas.sonar(c, lanza.position(), SoundEvents.CHAIN_PLACE, 2, 0.5F);
            pasar(Estado.VOLTEA);
        }

        // --- Arrojarlo

        private void sostener() {
            if (lanza.accion() != Accion.CONJURAR) lanza.iniciar(Accion.CONJURAR);
            lanza.setDeltaMovement(0, Math.min(0, lanza.getDeltaMovement().y), 0);
        }

        private void llevar(Vec3 p, Accion como) {
            if (va.accion() != como) va.iniciar(como);
            va.setDeltaMovement(Vec3.ZERO);
            va.fallDistance = 0;
            va.setPos(p.x, p.y, p.z);
        }

        private void voltear(Circulo c, List<ServerPlayer> todos) {
            if (!todos.contains(blanco)) {
                dejar(c);
                return;
            }
            sostener();
            radio += (3.1 - radio) * 0.14;
            giro += 0.16 + 0.3 * t / VOLTEA;
            Vec3 o = lanza.position();
            llevar(o.add(Math.cos(giro) * radio, Math.min(1, t / 16.0) * 1.3, Math.sin(giro) * radio), Accion.AGARRAR);
            if (t % 9 == 0) Reglas.sonar(c, o, SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.4F + 0.5F * t / VOLTEA);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, j == blanco ? "encadenados.aparta" : "encadenados.aparta.otro");
            if (t < VOLTEA - FIJA) lanza.encarar(blanco.position());
            if (t == VOLTEA - FIJA) {
                Vec3 d = llano(blanco.position().subtract(o));
                double l = Math.clamp(d.length(), 6.5, LARGO);
                cae = Reglas.Desprendimiento.claro(c, o.add((d.length() < 0.5 ? Vec3.directionFromRotation(0, lanza.getYRot()) : d.normalize()).scale(l)));
                Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, cae, 0, 2.6F, FIJA + VUELA);
            }
            if (t < VOLTEA) return;
            desde = va.position();
            Reglas.sonar(c, o, SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.5F);
            pasar(Estado.VUELA);
        }

        private void volar(Circulo c, List<ServerPlayer> todos) {
            sostener();
            double k = t / (double) VUELA;
            llevar(desde.lerp(cae, k).add(0, Math.sin(k * Math.PI) * 1.6, 0), Accion.AGARRAR);
            if (t < VUELA) return;
            for (ServerPlayer j : todos) if (lejos(j.position(), cae) < 2.6 && Math.abs(j.getY() - cae.y) < 2.5 && !Caidos.caido(j) && !Combate.esquivando(j)) {
                doler(va, j, 9);
                j.knockback(0.9, cae.x - j.getX(), cae.z - j.getZ());
                j.hurtMarked = true;
            }
            va.encarar(lanza.position());
            va.iniciar(Accion.ESCRIBIR);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, cae, 1.3F);
            Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, cae.add(0, 0.5, 0), 0.8F);
            Reglas.sonar(c, cae, SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.7F);
            trabada = 0;
            pasar(Estado.TENDIDO);
        }

        /** Las dos cadenas hacen una cruz, y la de los hermanos está tirante. */
        private boolean cruzan(List<ServerPlayer> todos) {
            Vec3 a = todos.get(0).position(), b = todos.get(1).position(), r = llano(b.subtract(a)), p = lanza.position(), s = llano(va.position().subtract(p)), w = llano(p.subtract(a));
            double n = r.x * s.z - r.z * s.x;
            if (r.length() < TIRANTE || r.length() > 14 || Math.abs(n) < 0.35 * r.length() * s.length() || Math.abs(a.y - p.y) > 2.5 || Math.abs(b.y - p.y) > 2.5) return false;
            double suya = (w.x * s.z - w.z * s.x) / n, de = (w.x * r.z - w.z * r.x) / n;
            return suya > 0.12 && suya < 0.88 && de > 0.1 && de < 0.92;
        }

        private void tender(Circulo c, List<ServerPlayer> todos, boolean cruza) {
            sostener();
            llevar(cae, Accion.ESCRIBIR);
            trabada = cruza ? trabada + 1 : Math.max(0, trabada - 0.5);
            Vec3 medio = lanza.position().lerp(cae, 0.5);
            if (cruza && t % 7 == 0) {
                Reglas.sonar(c, medio, SoundEvents.CHAIN_HIT, 1.6F, 0.6F + 0.7F * (float) trabada / TRABA);
                Efecto.en(c.mundo(), Efecto.Clase.LUZ, medio.add(0, 1, 0), 8);
            }
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, cruza ? "encadenados.tira" : lejos(todos.get(0).position(), todos.get(1).position()) < TIRANTE ? "encadenados.cruza.abran" : "encadenados.cruza");
            if (trabada >= TRABA) {
                Reglas.sonar(c, medio, SoundEvents.CHAIN_BREAK, 2, 0.5F);
                Reglas.sonar(c, medio, SoundEvents.BELL_BLOCK, 1.6F, 0.9F);
                Efecto.en(c.mundo(), Efecto.Clase.NOMBRE_ROTO, medio.add(0, 1, 0), 1.2F);
                caerse(todos);
                return;
            }
            if (t < Math.round((jefe.fase() > 1 ? TENDIDO_LUEGO : TENDIDO) * Math.max(1, jefe.dificultad().espera))) return;
            desde = cae;
            segados.clear();
            for (ServerPlayer j : todos) pista(j, "encadenados.recoge");
            Reglas.sonar(c, lanza.position(), SoundEvents.CHAIN_PLACE, 2, 0.4F);
            pasar(Estado.RECOGE);
        }

        /** Se lo trae de un tirón, y se lleva por delante a quien esté en la línea. */
        private void recoger(Circulo c, List<ServerPlayer> todos) {
            sostener();
            Vec3 o = lanza.position(), hasta = o.add(llano(desde.subtract(o)).normalize().scale(1.8));
            llevar(desde.lerp(hasta, t / (double) RECOGE).add(0, 0.2, 0), Accion.AGARRAR);
            for (ServerPlayer j : todos) if (!segados.contains(j.getUUID()) && lejos(j.position(), va.position()) < 1.4 && !Caidos.caido(j) && !Combate.esquivando(j)) {
                segados.add(j.getUUID());
                doler(va, j, 6);
            }
            if (t < RECOGE) return;
            jefe.heal(jefe.getMaxHealth() * 0.02F);
            acabarlo(c, false);
            for (Encadenado e : dos) e.azuzar();
        }

        private void caerse(List<ServerPlayer> todos) {
            for (Encadenado e : dos) e.desplomarse();
            for (ServerPlayer j : todos) pista(j, "encadenados.caidos");
            lanza = va = null;
            proxima = Math.round(CADA * jefe.dificultad().espera);
            pasar(Estado.NADA);
        }

        // --- Correr con la cadena

        private Vec3 puesto(Circulo c, Vec3 centro, int lado) {
            Vec3 l = new Vec3(rumbo.z, 0, -rumbo.x).scale(MEDIA * lado);
            return Reglas.Desprendimiento.claro(c, centro.subtract(rumbo.scale(9)).add(l));
        }

        private void apuntar(List<ServerPlayer> todos) {
            Vec3 v = llano(medio(todos).subtract(entre()));
            if (v.length() > 1) rumbo = v.normalize();
        }

        private static Vec3 medio(List<ServerPlayer> todos) { return todos.get(0).position().lerp(todos.get(1).position(), 0.5); }
        private Vec3 entre() { return dos.get(0).position().lerp(dos.get(1).position(), 0.5); }

        private void empezarSiega(Circulo c, List<ServerPlayer> todos) {
            rumbo = new Vec3(0, 0, 1);
            apuntar(todos);
            segados.clear();
            for (Encadenado e : dos) e.iniciar(Accion.CARGA);
            Reglas.sonar(c, entre(), SoundEvents.RAVAGER_ROAR, 1.6F, 0.5F);
            for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, Encadenado.ARRANQUE);
            pasar(Estado.SIEGA);
        }

        private void segar(Circulo c, List<ServerPlayer> todos) {
            boolean corre = t >= Encadenado.ARRANQUE;
            if (dos.stream().anyMatch(e -> e.accion() != Accion.CARGA)) {
                acabarlo(c, false);
                return;
            }
            Vec3 centro = medio(todos);
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, lejos(todos.get(0).position(), todos.get(1).position()) > JUNTOS ? "encadenados.siega" : "encadenados.siega.juntos");
            if (!corre) {
                // cada uno a su punta, sin cruzarse; los últimos ticks ya no apuntan
                if (t % 8 == 0) Reglas.sonar(c, entre(), SoundEvents.CHAIN_HIT, 1.8F, 0.5F);
                if (t > Encadenado.ARRANQUE - 12) {
                    for (Encadenado e : dos) {
                        e.setDeltaMovement(e.getDeltaMovement().multiply(0.4, 1, 0.4));
                        e.encarar(e.position().add(rumbo));
                    }
                    return;
                }
                apuntar(todos);
                Vec3 u = puesto(c, centro, 1), v = puesto(c, centro, -1);
                boolean cambia = lejos(dos.get(0).position(), u) + lejos(dos.get(1).position(), v) > lejos(dos.get(0).position(), v) + lejos(dos.get(1).position(), u);
                ir(dos.get(0), cambia ? v : u, 0.55);
                ir(dos.get(1), cambia ? u : v, 0.55);
                return;
            }
            for (Encadenado e : dos) {
                e.encarar(e.position().add(rumbo));
                e.setDeltaMovement(rumbo.x * PASO, e.getDeltaMovement().y, rumbo.z * PASO);
            }
            if (t % 5 == 0) Reglas.sonar(c, entre(), SoundEvents.CHAIN_STEP, 2, 0.7F);
            boolean toca = todos.stream().anyMatch(this::enLaCadena);
            if (toca && segados.isEmpty() && lejos(todos.get(0).position(), todos.get(1).position()) <= JUNTOS && todos.stream().allMatch(j -> Combate.movimiento(j) == Movimiento.BLOQUEO)) {
                Reglas.sonar(c, centro, SoundEvents.ANVIL_LAND, 1.8F, 0.6F);
                Reglas.sonar(c, centro, SoundEvents.BELL_BLOCK, 1.6F, 0.8F);
                Efecto.en(c.mundo(), Efecto.Clase.LUZ, centro.add(0, 1, 0), 40);
                for (ServerPlayer j : todos) Combate.proteger(j, 10);
                // la inercia los junta delante de ellos
                for (Encadenado e : dos) {
                    e.desplomarse();
                    Vec3 v = llano(centro.add(rumbo.scale(1.5)).subtract(e.position())).scale(0.16);
                    e.setDeltaMovement(v.x, 0.1, v.z);
                }
                caerse(todos);
                return;
            }
            for (ServerPlayer j : todos) if (enLaCadena(j) && !segados.contains(j.getUUID()) && !Caidos.caido(j) && !Combate.esquivando(j)) {
                segados.add(j.getUUID());
                doler(jefe, j, 9);
                j.knockback(1.2, -rumbo.x, -rumbo.z);
                j.hurtMarked = true;
            }
            if (t < Encadenado.ARRANQUE + CORRE && !dos.stream().allMatch(e -> e.horizontalCollision)) return;
            for (ServerPlayer j : todos) pista(j, segados.isEmpty() ? "encadenados.siega.pasa" : "encadenados.siega.mal");
            acabarlo(c, false);
        }

        private static void ir(Encadenado e, Vec3 donde, double paso) {
            Vec3 v = llano(donde.subtract(e.position()));
            if (v.length() < 0.4) return;
            e.encarar(donde);
            Vec3 u = v.normalize().scale(Math.min(paso, v.length()));
            e.setDeltaMovement(u.x, e.getDeltaMovement().y, u.z);
        }

        private boolean enLaCadena(ServerPlayer j) {
            Vec3 a = dos.get(0).position(), s = llano(dos.get(1).position().subtract(a)), w = llano(j.position().subtract(a));
            double l = s.length(), k = l < 0.1 ? 0 : (w.x * s.x + w.z * s.z) / (l * l);
            return Math.abs(j.getY() - a.y) < 1.6 && w.subtract(s.scale(Math.clamp(k, 0, 1))).length() < GRUESO;
        }

        /** Cada uno a lo suyo; si alguno estaba en el aire, al suelo. */
        private void acabarlo(Circulo c, boolean asentar) {
            if (asentar && va != null && (estado == Estado.VOLTEA || estado == Estado.VUELA || estado == Estado.RECOGE)) {
                Vec3 p = Reglas.Desprendimiento.claro(c, va.position());
                va.teleportTo(p.x, p.y, p.z);
            }
            for (Encadenado e : dos) {
                e.setDeltaMovement(e.getDeltaMovement().multiply(0.2, 1, 0.2));
                if (e.isAlive() && e.ocupado()) e.iniciar(Accion.NINGUNA);
            }
            lanza = va = null;
            trabada = 0;
            proxima = Math.round(CADA * jefe.dificultad().espera);
            pasar(Estado.NADA);
        }

        private void dejar(Circulo c) {
            if (estado != Estado.NADA) acabarlo(c, true);
            proxima = Math.max(proxima, 60);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            dejar(c);
            for (Encadenado e : dos) {
                Foro.soltar(e);
                if (e != jefe && e.isAlive() && e.accion() != Accion.RENDIDO) e.rendir();
            }
            if (reloj % 5 == 0 && dos.size() > 1) Efecto.sobre(jefe, Efecto.Clase.HILO, 4, dos.get(1).getId(), 12);
        }

        @Override public void acabar(Circulo c) { for (Encadenado e : dos) if (!e.isRemoved()) Efecto.sobre(e, Efecto.Clase.HILO, 0, 0, 0); }

        @Override
        protected Escena escena(Circulo c, Encadenado jefe) {
            // en medio de la sala: contra el borde no caben los cuatro
            Vec3 medio = Reglas.Desprendimiento.claro(c, Vec3.atBottomCenterOf(new BlockPos(c.campo().x, c.campo().y + 1, c.campo().z).offset(c.origen())));
            jefe.teleportTo(medio.x, medio.y, medio.z);
            Foro f = new Foro(c, jefe).firme();
            Encadenado menor = dos.stream().filter(e -> e != jefe && e.isAlive()).findFirst().orElse(null);
            Vista lejos = Vista.de(f.entre(-5, 3.2, 8, 0.8, 1.4, 0.4, -1, 2.4, 8.4, 0.8, 1.5, 0.4)), izquierda = Vista.de(f.fijo(-2.8, 2.1, 6.6, 0.4, 1.5, 0.4)),
                    derecha = Vista.de(f.fijo(4, 2.1, 6.4, 0.6, 1.4, 0.4)), cerca = Vista.de(f.fijo(0.8, 1.7, 6.2, 0.8, 1.5, 0.2));
            return Escena.de("noveno.encadenados",
                    Paso.toma(18).negro(6, 0).con(lejos).alEmpezar(m -> {
                        f.colocar(m, 2.4, 2.2);
                        jefe.ser(false);
                        if (menor == null) return;
                        f.poner(menor, 1.8, -0.6);
                        menor.setNoAi(true);
                        menor.posar(Accion.RENDIDO);
                        Efecto.sobre(jefe, Efecto.Clase.HILO, 4, menor.getId(), 1200);
                    }),
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.ATAQUE_IMPARABLE, SoundEvents.RAVAGER_ROAR, 0.6F)),
                    // el golpe de aquel día: esta vez hay quien lo pare
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(izquierda),
                    Paso.toma(18).con(izquierda).alEmpezar(m -> {
                        m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                        f.golpe(SoundEvents.ANVIL_LAND, 0.8F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(18).con(derecha).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(8, m -> {
                        f.golpe(SoundEvents.BONE_BLOCK_BREAK, 0.6F);
                        jefe.posar(Accion.TAMBALEO);
                    }),
                    // entre los dos, la cadena
                    Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(cerca),
                    Paso.toma(14).con(cerca).alEmpezar(m -> {
                        f.los(m, Movimiento.SUJETAR);
                        f.queja(Accion.CONJURAR, SoundEvents.CHAIN_PLACE, 0.6F);
                    }),
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 20)).con(cerca),
                    Paso.toma(36).con(cerca).alEmpezar(m -> f.los(m, Movimiento.SUJETAR)).al(8, m -> {
                        f.golpe(SoundEvents.CHAIN_BREAK, 0.5F);
                        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 1.6F, 0.7F);
                        Efecto.sobre(jefe, Efecto.Clase.HILO, 0, 0, 0);
                        jefe.posar(Accion.RENDIDO);
                        if (menor != null) menor.posar(Accion.NINGUNA);
                    }),
                    Lectura.toma(f.fijo(-1, 1.8, 6.8, 0.6, 1.4, 0), 16, "encadenados.3.mayor", "encadenados.4.menor"),
                    Lectura.toma(f.fijo(0.8, 1.9, 7.8, 0.6, 1.4, 1.2), 20, "encadenados.5.daniel", "encadenados.6.david"));
        }
    }

    // --- El ala -----------------------------------------------------------------------------------------------

    /**
     * «java ala»: tapada con sus plumas, apenas le duele. Se alza sobre uno y deja caer la punta, que se clava: uno la sujeta pulsando sin parar, y mientras, el otro le
     * pega en la raíz. En la segunda fase suelta además una pluma y bate tres veces: solo la pluma corta el viento, y caben los dos si se arriman.
     */
    public static final class Vuelo extends Pelea<Ala> {
        public enum Estado { NADA, SE_ALZA, CLAVADA, VENDAVAL }

        /** Lo que dura cada pulsación, lo que aguanta clavada sin nadie, y lo que se la puede tener sujeta. */
        public static final int AGARRE = 24;
        static final int SUELTA = 75, TIENE = 210, TIRA = 50, TIRON = 6;
        public static final double ALCANCE = 3.2, ABRIGO = 1.35;
        private static final double PLUMA = 7;
        private static final int CADA = 130, PRIMERA = 60;

        private Estado estado = Estado.NADA;
        private int t, turno, proxima = PRIMERA, agarre, libre, tenida;
        private ServerPlayer quien;
        private boolean ofrecida, alguna, fallo;
        private Vec3 pluma;
        private Display.BlockDisplay clavada;

        Vuelo() { super(Ala.class); }

        // --- Para las pruebas
        public Estado estado() { return estado; }
        public ServerPlayer quien() { return quien; }
        public Vec3 pluma() { return pluma; }

        private void pasar(Estado e) {
            estado = e;
            t = 0;
        }

        @Override
        protected void pelear(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            boolean dos = Reglas.enPie(todos);
            jefe.arropar(dos);
            if (!dos || cambia(jefe) || jefe.accion() == Accion.CAMBIAR || jefe.sePuedeRematar() || jefe.accion() == Accion.REMATADO) {
                dejar(c);
                if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!dos) pista(j, "ala.solo"); else if (jefe.sePuedeRematar()) pista(j, "ala.rendida");
                return;
            }
            t++;
            switch (estado) {
                case NADA -> esperar(c, todos);
                case SE_ALZA -> alzar(c, todos);
                case CLAVADA -> clavar(c, todos);
                case VENDAVAL -> soplar(c, todos);
            }
        }

        private void esperar(Circulo c, List<ServerPlayer> todos) {
            if (reloj % 10 == 0 && proxima > 30) for (ServerPlayer j : todos) pista(j, "ala.tapada");
            if (--proxima > 0 || jefe.accion() != Accion.NINGUNA) return;
            if (jefe.fase() > 1 && turno % 2 == 1) {
                if (!jefe.batir()) return;
                turno++;
                Vec3 o = jefe.position(), v = llano(todos.get(0).position().lerp(todos.get(1).position(), 0.5).subtract(o));
                pluma = Reglas.Desprendimiento.claro(c, o.add((v.length() < 1 ? Vec3.directionFromRotation(0, jefe.getYRot()) : v.normalize()).scale(PLUMA)));
                clavada = Gentio.figura(c, Alas.pluma(Direction.NORTH, 0), pluma, 1.9F, 2);
                Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, pluma.add(0, 0.5, 0), 0.8F);
                Reglas.sonar(c, pluma, SoundEvents.TRIDENT_HIT_GROUND, 2, 0.5F);
                fallo = false;
                pasar(Estado.VENDAVAL);
                return;
            }
            ServerPlayer j = todos.get(turno / (jefe.fase() > 1 ? 2 : 1) % todos.size());
            if (lejos(j.position(), jefe.position()) > 14 || !jefe.alzarse(j)) return;
            turno++;
            jefe.atender(j);
            Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, Ala.CAE);
            for (ServerPlayer x : todos) pista(x, x == j ? "ala.cae" : "ala.cae.otro");
            pasar(Estado.SE_ALZA);
        }

        private void alzar(Circulo c, List<ServerPlayer> todos) {
            if (jefe.clavada()) {
                quien = null;
                libre = tenida = agarre = 0;
                alguna = ofrecida = false;
                jefe.atender(null);
                pasar(Estado.CLAVADA);
                return;
            }
            if (jefe.accion() != Accion.CARGA) {
                dejar(c);
                return;
            }
            if (jefe.tiempoAccion() == Ala.APUNTA + 1) Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, jefe.punta(), 0, 2, Ala.CAE - Ala.APUNTA);
        }

        // --- Sujetarla

        private void ofrecer(Circulo c) {
            if (ofrecida) return;
            ofrecida = true;
            for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO))
                c.dar(h, quien != null && Hermano.de(quien) != h ? null : new Faena(jefe.punta(), (float) ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.ala"), true, x -> sujetar(c, x)));
        }

        private void retirar(Circulo c) {
            for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.dar(h, null);
            ofrecida = false;
        }

        private void sujetar(Circulo c, ServerPlayer j) {
            if (estado != Estado.CLAVADA || Caidos.caido(j) || quien != null && quien != j) return;
            agarre = AGARRE;
            Reglas.sonar(c, jefe.punta(), SoundEvents.BONE_BLOCK_HIT, 1.2F, 0.6F + (tenida % 40) * 0.01F);
            Combate.representar(j, Movimiento.SUJETAR);
            if (quien == j) return;
            quien = j;
            alguna = true;
            ofrecida = false;
            jefe.sujetar(true);
            Reglas.sonar(c, jefe.position(), SoundEvents.PHANTOM_HURT, 2, 0.4F);
            Efecto.sobre(jefe, Efecto.Clase.LUZ, 24);
        }

        private void clavar(Circulo c, List<ServerPlayer> todos) {
            if (!jefe.clavada()) {
                dejar(c);
                return;
            }
            ofrecer(c);
            Vec3 p = jefe.punta();
            if (quien != null) {
                tenida++;
                if (--agarre <= 0 || !todos.contains(quien) || Caidos.caido(quien) || lejos(quien.position(), p) > ALCANCE + 0.8) {
                    quien = null;
                    ofrecida = false;
                    // le queda un momento para volver a cogerla
                    libre = Math.max(libre, SUELTA - 35);
                    jefe.sujetar(false);
                } else if (tenida % TIRA < TIRON && tenida > TIRA) {
                    Vec3 u = llano(quien.position().subtract(jefe.position())).normalize().scale(0.15);
                    Paquetes.enviar(quien, new Paquetes.Empuje((float) u.x, (float) u.z));
                    if (tenida % TIRA == 0) Reglas.sonar(c, p, SoundEvents.PHANTOM_BITE, 2, 0.5F);
                }
            } else libre++;
            if (reloj % 10 == 0) for (ServerPlayer j : todos) pista(j, quien == null ? "ala.sujeta" : j == quien ? "ala.aguanta" : "ala.raiz");
            if (libre < SUELTA && tenida < TIENE) return;
            boolean bien = alguna;
            retirar(c);
            quien = null;
            jefe.soltarse();
            Reglas.sonar(c, p, SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.6F);
            Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, p.add(0, 0.4, 0), 0.8F);
            if (!bien) {
                jefe.heal(jefe.getMaxHealth() * 0.02F);
                for (ServerPlayer j : todos) pista(j, "ala.nadie");
            }
            proxima = Math.round(CADA * jefe.dificultad().espera);
            pasar(Estado.NADA);
        }

        // --- El vendaval

        /** Detrás de la pluma, mirando desde el ala, y arrimado a ella. */
        public boolean abrigado(ServerPlayer j) {
            if (pluma == null) return false;
            Vec3 o = jefe.position(), u = llano(pluma.subtract(o)), v = llano(j.position().subtract(o));
            double l = u.length(), largo = (v.x * u.x + v.z * u.z) / l, lado = Math.abs(v.x * u.z - v.z * u.x) / l;
            return largo > l && largo < l + 3.6 && lado < ABRIGO;
        }

        private void soplar(Circulo c, List<ServerPlayer> todos) {
            if (!jefe.batiendo()) {
                dejar(c);
                return;
            }
            int f = t - Ala.PREVIO, vez = Math.floorDiv(f, Ala.BATE), en = Math.floorMod(f, Ala.BATE);
            boolean sopla = f >= 0;
            Vec3 o = jefe.position();
            if (t % 10 == 1) Efecto.en(c.mundo(), Efecto.Clase.SALIDA, pluma.add(llano(pluma.subtract(o)).normalize().scale(1.4)), 0, 1, 12);
            for (ServerPlayer j : todos) {
                boolean tapado = abrigado(j);
                Vec3 u = llano(j.position().subtract(o)).normalize(), p = j.position();
                if (sopla || t % 2 == 0) for (int i = 0; i < (sopla ? 4 : 1); i++) {
                    double atras = 2 + c.azar().nextDouble() * 5, lado = c.azar().nextDouble() * 8 - 4;
                    c.mundo().sendParticles(j, i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, false, p.x - u.x * atras - u.z * lado, p.y + 0.3 + c.azar().nextDouble() * 2.4, p.z - u.z * atras + u.x * lado, 0, u.x, 0, u.z, sopla ? 0.8 : 0.3);
                }
                if (reloj % 10 == 0) pista(j, tapado ? "ala.abrigo" : "ala.viento");
                if (!sopla || tapado || Caidos.caido(j)) continue;
                double k = en > Ala.SOPLO - 4 && en < Ala.SOPLO + 8 ? 0.13 : 0.045;
                Paquetes.enviar(j, new Paquetes.Empuje((float) (u.x * k), (float) (u.z * k)));
                if (en != Ala.SOPLO) continue;
                fallo = true;
                if (Combate.esquivando(j)) continue;
                doler(jefe, j, 5);
                j.knockback(1.2, -u.x, -u.z);
                j.hurtMarked = true;
            }
            if (sopla && en == Ala.SOPLO - 8) Reglas.sonar(c, o, SoundEvents.ENDER_DRAGON_FLAP, 2, 0.5F);
            if (sopla && en == Ala.SOPLO) {
                Efecto.sobre(jefe, Efecto.Clase.PISOTON, 1.4F);
                Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, pluma.add(0, 1, 0), 0.5F);
                Reglas.sonar(c, pluma, SoundEvents.WOOL_BREAK, 2, 0.5F);
            }
            if (vez < Ala.ALETAZOS) return;
            soltarPluma(c);
            if (!fallo) {
                jefe.desplomarse();
                Reglas.sonar(c, o, SoundEvents.BELL_BLOCK, 1.6F, 0.8F);
                for (ServerPlayer j : todos) pista(j, "ala.rendida");
            } else {
                jefe.soltarse();
                jefe.heal(jefe.getMaxHealth() * 0.02F);
                for (ServerPlayer j : todos) pista(j, "ala.mal");
            }
            proxima = Math.round(CADA * jefe.dificultad().espera);
            pasar(Estado.NADA);
        }

        private void soltarPluma(Circulo c) {
            if (clavada != null) clavada.discard();
            if (pluma != null) Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, pluma.add(0, 1, 0), 0.9F);
            clavada = null;
            pluma = null;
        }

        private void dejar(Circulo c) {
            jefe.atender(null);
            if (estado != Estado.NADA) {
                retirar(c);
                soltarPluma(c);
                quien = null;
                jefe.soltarse();
                pasar(Estado.NADA);
            }
            proxima = Math.max(proxima, 50);
        }

        @Override
        protected void rendido(Circulo c, List<ServerPlayer> todos) {
            Foro.soltar(jefe);
            dejar(c);
        }

        @Override
        public void acabar(Circulo c) {
            retirar(c);
            soltarPluma(c);
        }

        @Override
        protected Escena escena(Circulo c, Ala jefe) {
            Foro f = new Foro(c, jefe).firme();
            Vista lejos = Vista.de(f.entre(-8, 4.4, 12.6, 0, 3, 0, -4, 3.2, 13.6, 0, 3.2, 0)), izquierda = Vista.de(f.fijo(-5.6, 2.8, 11.4, 0, 2, 3)), derecha = Vista.de(f.fijo(5.6, 2.8, 9.4, 0, 1.8, 1)), raiz = Vista.de(f.fijo(-1, 2.2, 8.4, 0, 1.6, 0.6));
            return Escena.de("noveno.ala",
                    Paso.toma(18).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 1.8, 5.4)),
                    // quiere irse volando: lo que levanta es viento
                    Paso.toma(24).con(lejos).alEmpezar(m -> f.queja(Accion.DISPUTAR, SoundEvents.PHANTOM_AMBIENT, 0.4F)),
                    Paso.aLaVez(Mando.mantener(Boton.GUARDIA, 26)).con(lejos),
                    Paso.toma(20).con(izquierda).alEmpezar(m -> {
                        f.los(m, Movimiento.PARRY);
                        f.queja(Accion.ESCRIBIR, SoundEvents.GENERIC_EXPLODE.value(), 0.7F);
                    }),
                    Paso.individual(Hermano.SEPULTURERO, Mando.mantener(Boton.ACCION, 20)).con(izquierda),
                    Paso.toma(12).con(izquierda).alEmpezar(m -> {
                        m.representar(Hermano.SEPULTURERO, Movimiento.SUJETAR);
                        jefe.sujetar(true);
                    }),
                    Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GOLPE)).con(derecha),
                    Paso.toma(20).con(derecha).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(12, m -> f.golpe(SoundEvents.BONE_BLOCK_BREAK, 0.4F)),
                    Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.SALTO)).con(derecha),
                    Paso.toma(18).con(raiz).alEmpezar(m -> {
                        f.colocar(m, 1.7, 2.8);
                        m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4);
                        m.representar(Hermano.CAMPANERO, Movimiento.BADAJO1);
                    }).al(8, m -> f.golpe(SoundEvents.SHEEP_SHEAR, 0.4F)),
                    // y lo que queda, a tirones
                    Paso.aLaVez(Mando.machacar(Boton.ACCION, 20)).con(raiz),
                    Paso.toma(34).con(raiz).alEmpezar(m -> f.los(m, Movimiento.SUJETAR)).al(10, m -> {
                        f.golpe(SoundEvents.BONE_BLOCK_BREAK, 0.3F);
                        Reglas.sonar(c, jefe.position(), SoundEvents.PHANTOM_DEATH, 2, 0.4F);
                        jefe.sujetar(false);
                        jefe.posar(Accion.RENDIDO);
                    }),
                    Lectura.toma(f.fijo(0, 2.2, 9, 0, 1.6, 2.6), 20, "ala.1.daniel", "ala.2.david", "ala.3.daniel"));
        }
    }
}
