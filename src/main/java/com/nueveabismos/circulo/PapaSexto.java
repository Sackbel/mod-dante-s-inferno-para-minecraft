package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.Papa;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java papa»: el jefe del sexto círculo, en «altar_mayor».
 * Fase 1: prohíbe algo a su alrededor. A quien peca solo le duele; si pecan los dos a la vez, se le atraganta. Fase 2: es humo; David enciende un brasero con una
 * flecha y Daniel lleva hasta él un ánima con el Farol, y con eso le dan cuerpo. Fase 3: absuelve a uno y maldice al otro; solo el maldito le hace daño de verdad,
 * y al absuelto le toca ampararlo.
 */
final class PapaSexto extends JefesPrimero.Pelea<Papa> {
    static final String PRESENTACION = "sexto.papa", SALA = "altar_mayor";
    static final String[] BRASEROS = {"ascua_uno", "ascua_cuatro", "ascua_dos", "ascua_tres"};
    /** Lo que dura una prohibición y hasta dónde llega; lo que se espera al otro pecador; lo que arde un brasero; lo que aguanta con cuerpo, y cada cuánto cambia de opinión. */
    static final int VALE = 280, MARGEN = 28, ARDE = 380, CUERPO = 320, CAMBIO = 300;
    static final double CERCO = 8.5;
    static final int GOLPEAR = 0, CORRER = 1, CUBRIRSE = 2;
    private static final float[] CAMBIOS = {0.7F, 0.4F};
    private static final float ANIMA = 0.03F, RADIO_BRASA = 2;
    private static final int PRIMERO = 80, CADA = 260, RESPIRO = 30, AVISO_BRASA = 26, CADA_OLVIDADO = 170;
    private static final double LUZ = 7, PASO = 0.19, LLEGA = 3.2, NUBE = 0.085, AHOGA = 2.6, DENTRO = 22;

    private record Brasa(Vec3 p, int cae) {}
    private final List<Brasa> brasas = new ArrayList<>();
    private int enEscena, callado;

    PapaSexto() { super(Papa.class); }

    // --- Para las pruebas
    int mandato() { return mandato; }
    int elegido() { return elegido; }
    Vec3 anima() { return anima; }
    Hermano maldito() { return maldito; }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.16F; }

    private static Vec3 en(Circulo c, double x, double y, double z) { return c.en(SALA, x, y, z); }
    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Papa j = jefe;
        c.cita(Cita.en(new Plato(c, SALA, 0, -8).p(0, 0, 0), () -> EscenasPapa.entrada(c, j), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (enEscena > 0) {
            // han fallado un botón y se vuelve a pelear, abajo
            enEscena = 0;
            c.recoger();
            if (jefe != null && jefe.isAlive()) EscenasPapa.bajar(c, jefe);
            for (ServerPlayer j : c.hermanos()) if (j.getY() > en(c, 0, 0, 0).y + 0.8) {
                Vec3 p = en(c, Hermano.de(j) == Hermano.SEPULTURERO ? -2 : 2, 0, 0);
                j.teleportTo(p.x, p.y, p.z);
                j.resetFallDistance();
            }
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        caerBrasas(c, todos);
        if (jefe.gastarBrasas()) for (ServerPlayer j : todos) if (!Caidos.caido(j)) escupir(c, j.position());
        if (jefe.accion() == Accion.CAMBIAR) {
            if (jefe.tiempoAccion() <= 2) limpiar(c);
            return;
        }
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            limpiar(c);
            if (jefe.deshecho()) jefe.cuajar(suelo(c, jefe.position()), 20);
            jefe.abrir(20);
            for (ServerPlayer j : todos) if (reloj % 10 == 0) pista(j, "papa.abierto");
            return;
        }
        switch (jefe.fase()) {
            case 1 -> sermon(c, todos);
            case 2 -> humo(c, todos);
            default -> juicio(c, todos);
        }
        if (reloj % 10 == 0 && reloj >= callado) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(j);
    }

    private static Vec3 suelo(Circulo c, Vec3 p) { return Reglas.Desprendimiento.claro(c, p); }

    private void decir(List<ServerPlayer> todos, String que) {
        for (ServerPlayer j : todos) pista(j, "papa." + que);
        callado = reloj + 50;
    }

    /** Nunca mata a nadie él solo. Sin autor: ni la guardia ni un parry valen contra esto. */
    private void doler(ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().generic(), Math.min(dano * jefe.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    // --- Lo que escupe la chimenea ------------------------------------------------------------------------------

    private void escupir(Circulo c, Vec3 p) {
        Vec3 s = new Vec3(p.x, en(c, 0, 0, 0).y, p.z);
        brasas.add(new Brasa(s, reloj + AVISO_BRASA));
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, s, 0, RADIO_BRASA, AVISO_BRASA);
    }

    private void caerBrasas(Circulo c, List<ServerPlayer> todos) {
        for (Brasa b : List.copyOf(brasas)) if (reloj >= b.cae) {
            brasas.remove(b);
            Efecto.en(c.mundo(), Efecto.Clase.FUEGO, b.p.add(0, 0.3, 0), 1);
            Efecto.en(c.mundo(), Efecto.Clase.RESCOLDO, b.p, 0, RADIO_BRASA * 0.8F, 40);
            Reglas.sonar(c, b.p, SoundEvents.FIRECHARGE_USE, 1.4F, 0.7F);
            for (ServerPlayer j : todos) if (lejos(j.position(), b.p) < RADIO_BRASA && Math.abs(j.getY() - b.p.y) < 2.5 && !Caidos.caido(j) && !Combate.esquivando(j)) jefe.castigar(j, 6 * jefe.dificultad().dano);
        }
    }

    // --- 1. Lo que está prohibido ---------------------------------------------------------------------------------

    private static final class Pecado {
        /** Cuándo pecó por última vez, desde cuándo espera al otro, y hasta cuándo no se le tiene en cuenta. */
        int ultimo = -1000, desde = -1, libre;
        Movimiento antes = Movimiento.NINGUNO;
    }

    private final Map<Hermano, Pecado> pecados = new EnumMap<>(Hermano.class);
    private int mandato = -1, proximo = PRIMERO, turno, queda;
    private Vec3 centro;

    private Pecado de(ServerPlayer j) { return pecados.computeIfAbsent(Hermano.de(j), h -> new Pecado()); }
    private boolean dentro(ServerPlayer j) { return lejos(j.position(), centro) < CERCO && Math.abs(j.getY() - centro.y) < 4; }

    private void sermon(Circulo c, List<ServerPlayer> todos) {
        if (mandato < 0) {
            if (jefe.gastarDictado()) dictar(c, todos);
            else if (proximo > 0) proximo--;
            else if (Reglas.enPie(todos) && !jefe.abierto()) jefe.predicar();
            return;
        }
        if (jefe.abierto()) {
            // lo han aturdido mientras predicaba: nadie le hace ya caso
            callar();
            return;
        }
        if (reloj % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, centro, queda / (float) VALE, (float) CERCO, 9);
        for (ServerPlayer j : todos) mirar(c, j, todos);
        if (mandato < 0 || --queda > 0) return;
        for (ServerPlayer j : todos) if (dentro(j)) doler(j, 7);
        Efecto.en(c.mundo(), Efecto.Clase.INCENDIO, centro, 3);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, centro, 2.4F);
        Reglas.sonar(c, centro, SoundEvents.GENERIC_EXPLODE.value(), 1.4F, 0.6F);
        jefe.heal(jefe.getMaxHealth() * 0.02F);
        callar();
        decir(todos, "tarde");
    }

    private void dictar(Circulo c, List<ServerPlayer> todos) {
        mandato = turno++ % 3;
        centro = new Vec3(jefe.getX(), en(c, 0, 0, 0).y, jefe.getZ());
        queda = VALE;
        pecados.clear();
        jefe.cubrir(true);
        jefe.plantarse(true);
        Efecto.en(c.mundo(), Efecto.Clase.CAMPANADA, centro, 1);
        for (ServerPlayer j : todos) {
            // lo que ya estuviera haciendo no cuenta
            de(j).antes = Combate.movimiento(j);
            de(j).libre = reloj + 16;
            Voces.decir(j, "sermon." + (mandato + 1) + ".papa");
        }
    }

    private boolean peca(ServerPlayer j) {
        Pecado p = de(j);
        Movimiento m = Combate.movimiento(j), antes = p.antes;
        p.antes = m;
        if (Caidos.caido(j) || !dentro(j)) return false;
        return switch (mandato) {
            case GOLPEAR -> m.esAtaque() && m != antes;
            case CORRER -> j.isSprinting();
            default -> m == Movimiento.BLOQUEO || m == Movimiento.PARRY;
        };
    }

    private void mirar(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        Pecado p = de(j);
        ServerPlayer o = otro(todos, j.getUUID());
        if (peca(j) && reloj >= p.libre) {
            p.ultimo = reloj;
            if (o != null && reloj - de(o).ultimo <= MARGEN) {
                atragantar(c, todos);
                return;
            }
            if (p.desde < 0) {
                p.desde = reloj;
                if (o != null) {
                    Efecto.sobre(o, Efecto.Clase.LLAMADO, 0, 1, MARGEN);
                    pista(o, "papa.ahora");
                    callado = reloj + MARGEN;
                }
            }
        }
        if (p.desde < 0 || reloj - p.desde < MARGEN) return;
        p.desde = -1;
        p.libre = reloj + RESPIRO;
        doler(j, 5);
        Efecto.sobre(j, Efecto.Clase.FUEGO, 1);
        Reglas.sonar(c, j.position(), SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
        jefe.heal(jefe.getMaxHealth() * 0.005F);
        decir(todos, "solo");
    }

    private void atragantar(Circulo c, List<ServerPlayer> todos) {
        callar();
        jefe.descubrir(150);
        Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, jefe.position().add(0, 4.4, 0), 2);
        Reglas.sonar(c, jefe.position(), SoundEvents.GLASS_BREAK, 2, 0.5F);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.6F);
        for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 20);
        decir(todos, "roto");
    }

    private void callar() {
        mandato = -1;
        proximo = jefe == null ? CADA : Math.round(CADA * jefe.dificultad().espera);
        pecados.clear();
        if (jefe == null) return;
        jefe.gastarDictado();
        jefe.cubrir(false);
        jefe.plantarse(false);
    }

    // --- 2. El humo, la lumbre y el ánima ------------------------------------------------------------------------

    private int elegido, arde, cuerpo, sola, olvidado = 60;
    private Vec3 anima;
    private Display figura;

    private static BlockPos brasero(Circulo c, int i) { return c.obra().braseros.get(BRASEROS[i]); }
    /** Lo que hay al pie de ese brasero, hacia dentro; y enfrente, donde espera el ánima. */
    static Vec3 pie(Circulo c, int i) {
        BlockPos p = brasero(c, i);
        Sala s = c.sala(SALA);
        return en(c, (p.getX() - s.x) * 0.8, 0, (p.getZ() - s.z) * 0.8);
    }
    static Vec3 casa(Circulo c, int i) {
        BlockPos p = brasero(c, i);
        Sala s = c.sala(SALA);
        return en(c, (s.x - p.getX()) * 0.75, 0, (s.z - p.getZ()) * 0.75);
    }

    private void humo(Circulo c, List<ServerPlayer> todos) {
        if (!jefe.deshecho()) {
            if (cuerpo > 0) cuerpo--;
            if (cuerpo == 0 && jefe.libre() && !jefe.estaAtacando() && !jefe.abierto()) jefe.deshacer();
            return;
        }
        if (jefe.getHealth() <= jefe.getMaxHealth() * CAMBIOS[1] + 0.01F) {
            // algo que ya le ardía ha acabado con lo que le quedaba: que pueda pasar a lo siguiente
            jefe.cuajar(suelo(c, jefe.position()), 0);
            cuerpo = CUERPO;
            return;
        }
        if (jefe.oculto()) nube(c, todos);
        if (olvidado > 0) olvidado--;
        else if (Reglas.enPie(todos)) {
            olvidado = Math.round(CADA_OLVIDADO * jefe.dificultad().espera);
            if (c.enemigos().stream().filter(e -> e instanceof Olvidado && e.isAlive()).count() < 3)
                c.refuerzo(Registros.OLVIDADO.get(), suelo(c, en(c, c.azar().nextInt(29) - 14, 0, c.azar().nextInt(25) - 16)).subtract(Vec3.atLowerCornerOf(c.origen())));
        }
        BlockPos b = brasero(c, elegido);
        if (arde > 0) {
            if (reloj % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, pie(c, elegido), arde / (float) ARDE, (float) LLEGA, 9);
            if (--arde == 0) {
                c.brasero(b, false);
                Reglas.sonar(c, pie(c, elegido), SoundEvents.FIRE_EXTINGUISH, 1.8F, 0.7F);
                decir(todos, "apagado");
            }
        } else if (reloj % 8 == 0) {
            Vec3 v = Vec3.atBottomCenterOf(b.offset(c.origen()));
            c.mundo().sendParticles(ParticleTypes.END_ROD, v.x, v.y + 2.4, v.z, 5, 0.15, 1.1, 0.15, 0.01);
        }
        guiar(c, todos);
    }

    /** Va a por el que tenga más cerca, más despacio que cualquiera de los dos. */
    private void nube(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = todos.stream().filter(x -> !Caidos.caido(x)).min(java.util.Comparator.comparingDouble(x -> lejos(x.position(), jefe.position()))).orElse(null);
        Vec3 p = jefe.position(), o = en(c, 0, 0, 0);
        if (j != null) {
            Vec3 v = j.position().subtract(p).multiply(1, 0, 1);
            if (v.length() > 0.4) p = p.add(v.normalize().scale(NUBE));
        }
        Vec3 r = p.subtract(o).multiply(1, 0, 1);
        if (r.length() > DENTRO) r = r.normalize().scale(DENTRO);
        jefe.setPos(o.x + r.x, o.y, o.z + Math.min(r.z, 12));
        if (reloj % 2 == 0) {
            c.mundo().sendParticles(ParticleTypes.LARGE_SMOKE, jefe.getX(), jefe.getY() + 1.4, jefe.getZ(), 12, 1.1, 1, 1.1, 0.01);
            c.mundo().sendParticles(ParticleTypes.FLAME, jefe.getX(), jefe.getY() + 1.6, jefe.getZ(), 2, 0.8, 0.9, 0.8, 0.01);
        }
        if (reloj % 20 != 0) return;
        Reglas.sonar(c, jefe.position(), SoundEvents.FIRE_AMBIENT, 2, 0.5F);
        for (ServerPlayer x : todos) if (lejos(x.position(), jefe.position()) < AHOGA && !Combate.esquivando(x)) doler(x, 3);
    }

    private void guiar(Circulo c, List<ServerPlayer> todos) {
        if (figura == null || figura.isRemoved()) {
            anima = casa(c, elegido);
            sola = 0;
            figura = Guia.figura(c, Registros.ANIMA.get().de(Direction.NORTH, elegido % 3), anima, 0.9F);
            Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, anima, 1);
        }
        Vec3 luz = null;
        List<Vec3> luces = new ArrayList<>();
        for (ServerPlayer j : todos) if (Arma.de(j) == Arma.FAROL && !Caidos.caido(j)) luces.add(j.position());
        for (FarolPuesto f : c.mundo().getEntitiesOfClass(FarolPuesto.class, new AABB(anima, anima).inflate(LUZ))) luces.add(f.position());
        for (Vec3 l : luces) if (lejos(l, anima) <= LUZ && (luz == null || lejos(l, anima) < lejos(luz, anima))) luz = l;
        if (luz != null) {
            if (sola != 0) Reglas.sonar(c, anima, SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 1.2F, 0.7F);
            sola = 0;
            Vec3 v = luz.subtract(anima).multiply(1, 0, 1);
            if (v.length() > 1.8) anima = anima.add(v.normalize().scale(PASO));
        } else if (lejos(anima, casa(c, elegido)) > 0.2 && ++sola >= Guia.SOLA) volver(c);
        else if (sola == 0) sola = 1;
        if (jefe.oculto() && lejos(jefe.position(), anima) < AHOGA * 0.8) {
            Reglas.sonar(c, anima, SoundEvents.ALLAY_HURT, 1.6F, 0.6F);
            volver(c);
            decir(todos, "ahogada");
        }
        figura.moveTo(anima.x, anima.y + 0.12 + 0.1 * Math.sin(reloj * 0.12), anima.z, 0, 0);
        if (reloj % 6 == 0) c.mundo().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, anima.x, anima.y + 1.1, anima.z, 2, 0.25, 0.5, 0.25, 0.005);
        if (luz == null && reloj % 10 == 0) c.mundo().sendParticles(ParticleTypes.END_ROD, anima.x, anima.y + 2.4, anima.z, 3, 0.1, 0.9, 0.1, 0.01);
        if (arde > 0 && lejos(anima, pie(c, elegido)) < LLEGA) encarnar(c, todos);
    }

    private void volver(Circulo c) {
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, anima, 0.6F);
        anima = casa(c, elegido);
        sola = 1;
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, anima, 0.6F);
    }

    /** El ánima sube con el humo, y él se encuentra con un cuerpo que no quería. */
    private void encarnar(Circulo c, List<ServerPlayer> todos) {
        Vec3 p = pie(c, elegido), o = en(c, 0, 0, 0);
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, anima, 2);
        Reglas.sonar(c, p, SoundEvents.SOUL_ESCAPE.value(), 3, 0.7F);
        Reglas.sonar(c, p, SoundEvents.BEACON_POWER_SELECT, 1.6F, 0.7F);
        c.brasero(brasero(c, elegido), false);
        soltarAnima();
        arde = 0;
        cuerpo = CUERPO;
        elegido = (elegido + 1) % BRASEROS.length;
        jefe.setHealth(jefe.getHealth() - jefe.getMaxHealth() * ANIMA);
        jefe.cuajar(suelo(c, o.add(p.subtract(o).scale(0.65))), 130);
        for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 20);
        decir(todos, "cuerpo");
    }

    @Override
    public void flecha(Circulo c, BlockPos p) {
        if (jefe == null || jefe.fase() != 2 || !jefe.deshecho() || arde > 0) return;
        for (int i = 0; i < BRASEROS.length; i++) if (p.equals(brasero(c, i))) {
            if (i != elegido) {
                for (ServerPlayer j : c.hermanos()) if (Hermano.de(j) == Hermano.CAMPANERO) pista(j, "papa.ese_no");
                callado = reloj + 40;
                return;
            }
            arde = Math.round(ARDE * jefe.dificultad().espera);
            c.brasero(p, true);
            Vec3 v = Vec3.atBottomCenterOf(p.offset(c.origen()));
            Efecto.en(c.mundo(), Efecto.Clase.FUEGO, v.add(0, 1, 0), 1.4F);
            Reglas.sonar(c, v, SoundEvents.FIRECHARGE_USE, 1.8F, 0.8F);
        }
    }

    private void soltarAnima() {
        if (figura != null) figura.discard();
        figura = null;
    }

    // --- 3. El absuelto y el maldito -----------------------------------------------------------------------------------

    private int opinion, veces;
    private Hermano maldito;

    private void juicio(Circulo c, List<ServerPlayer> todos) {
        if (!Reglas.enPie(todos)) {
            // el que queda, que pueda levantarlo
            perdonar();
            return;
        }
        if (maldito != null && --opinion > 0) {
            if (opinion == 40) for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.BELL_RESONATE, 1.6F, 0.6F);
            ServerPlayer bueno = todos.stream().filter(j -> Hermano.de(j) != maldito).findFirst().orElseThrow();
            if (reloj % 4 == 0) c.mundo().sendParticles(ParticleTypes.END_ROD, bueno.getX(), bueno.getY() + 2.3, bueno.getZ(), 2, 0.3, 0.05, 0.3, 0.005);
            return;
        }
        if (jefe.accion() != Accion.NINGUNA && maldito != null && opinion > -60) return;
        opinion = CAMBIO;
        maldito = veces++ % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
        ServerPlayer malo = todos.stream().filter(j -> Hermano.de(j) == maldito).findFirst().orElseThrow(), bueno = otro(todos, malo.getUUID());
        jefe.juzgar(bueno, malo);
        Efecto.sobre(bueno, Efecto.Clase.SENTENCIA, 0, 0, 0);
        Efecto.sobre(malo, Efecto.Clase.SENTENCIA, 0, (float) Papa.AMPARA, CAMBIO + 20);
        Efecto.sobre(bueno, Efecto.Clase.LUZ, 30);
        Efecto.sobre(malo, Efecto.Clase.FUEGO, 1);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.5F);
        Voces.decir(bueno, "absuelve.1.papa");
        Voces.decir(malo, "maldice.1.papa");
    }

    private void perdonar() {
        if (jefe != null) jefe.juzgar(null, null);
        maldito = null;
        opinion = 0;
    }

    // --- Lo que se dice ----------------------------------------------------------------------------------------------------

    private void consejo(ServerPlayer j) {
        boolean david = Hermano.de(j) == Hermano.CAMPANERO;
        String que = null;
        if (jefe.fase() == 2 && jefe.deshecho()) {
            if (david) que = arde > 0 ? "distrae" : "enciende";
            else que = sola > 0 ? "anima" : arde > 0 ? "llevala" : "espera";
        } else if (jefe.abierto()) que = "abierto";
        else if (jefe.fase() == 1) {
            if (mandato >= 0) que = !dentro(j) ? "entra" : "prohibe." + mandato;
            else if (jefe.accion() == Accion.CONJURAR) que = "predica";
        } else if (maldito != null) que = Hermano.de(j) == maldito ? "maldito" : "absuelto";
        if (que != null) pista(j, "papa." + que);
    }

    // --- Que no quede nada -----------------------------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        callar();
        perdonar();
        for (ServerPlayer j : c.hermanos()) Efecto.sobre(j, Efecto.Clase.SENTENCIA, 0, 0, 0);
        soltarAnima();
        if (arde > 0) c.brasero(brasero(c, elegido), false);
        arde = cuerpo = 0;
        brasas.clear();
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Olvidado) e.discard();
    }

    @Override protected void rendido(Circulo c, List<ServerPlayer> todos) { limpiar(c); }
    @Override public void acabar(Circulo c) { limpiar(c); }

    @Override
    protected Escena escena(Circulo c, Papa jefe) {
        enEscena = 1;
        return EscenasPapa.fin(c, jefe);
    }
}
