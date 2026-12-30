package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Mesnadero;
import com.nueveabismos.entidad.Tome;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java tome»: el jefe del séptimo círculo, en «fosa».
 * Fase 1: reta a uno, que ha de responderle tres golpes dentro del cerco; el otro no deja entrar a nadie. Fase 2: al otro lado de lo que hierve, tras once escudos;
 * se cruza por la ceniza, y los parten el Badajo de frente y quien llegue por la espalda. Fase 3: ya no se cubre; cada golpe le duele a él y, cuando cae de
 * rodillas, lo que lo acaba es que los dos se queden a su lado sin pegarle.
 */
final class TomeSeptimo extends JefesPrimero.Pelea<Tome> {
    static final String PRESENTACION = "septimo.haba.escena", SALA = "fosa";
    /** Golpes que hay que responderle, lo que dura el duelo y hasta dónde llega el cerco. */
    static final int TOQUES = 3, DUELO = 480;
    static final double CERCO = 6.5;
    /** Los que se levantan, y con cuántos escudos deja de estar tapado. */
    static final int ONCE = 11, TAPAN = 5;
    /** Lo que han de quedarse a su lado, y hasta dónde. */
    static final int CALMA = 45;
    static final double JUNTO = 2.9;
    static final float SOSIEGO = 0.075F;
    private static final float[] CAMBIOS = {0.7F, 0.4F};
    private static final int CADA_DUELO = 150, ABIERTO = 170, SE_CUELA = 45, FUERA = 70, CADA_LANZA = 190, AVISO_LANZA = 28, PUENTE = 200;
    private static final double ORILLA = 8, OTRA = 18.6, FILA = 19.6, RADIO_LANZA = 1.7;

    private record Lanza(Vec3 p, int cae) {}
    private boolean enEscena;
    private int callado, turnoVoz;

    TomeSeptimo() { super(Tome.class); }

    // --- Para las pruebas
    Hermano retado() { return retado; }
    int toques() { return toques; }
    int escudos() { return (int) fila.keySet().stream().filter(Mesnadero::escudado).count(); }
    boolean tendido() { return tendido; }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.14F; }

    static Vec3 en(Circulo c, double x, double y, double z) { return c.en(SALA, x, y, z); }
    /** A qué altura de la sala está, a lo largo. */
    private static double z(Circulo c, Vec3 p) { return p.z - en(c, 0, 0, 0).z; }
    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        EscenasTome.tabla(c);
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Tome j = jefe;
        c.cita(Cita.en(new Plato(c, SALA, 0, -4).p(0, 0, 0), () -> EscenasTome.entrada(c, j), () -> EscenasTome.seSabe(c)).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (enEscena) {
            // han fallado un botón y se vuelve a pelear
            enEscena = false;
            c.recoger();
            if (jefe != null && jefe.isAlive()) EscenasTome.soltar(jefe);
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        jefe.sinYelmo(true);
        rescatar(c);
        if (jefe.accion() == Accion.CAMBIAR) {
            cambiar(c, todos);
            return;
        }
        switch (jefe.fase()) {
            case 1 -> duelo(c, todos);
            case 2 -> once(c, todos);
            default -> sinDefensa(c, todos);
        }
        if (reloj % 10 == 0 && reloj >= callado) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    private void decir(List<ServerPlayer> todos, String que) {
        for (ServerPlayer j : todos) pista(j, "tome." + que);
        callado = reloj + 50;
    }

    private static void voz(List<ServerPlayer> todos, String frase) { for (ServerPlayer j : todos) Voces.decir(j, frase); }

    /** Nunca mata a nadie él solo. */
    private void doler(ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().generic(), Math.min(dano * jefe.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    /** Lo que se ha ido a la zanja vuelve a la orilla: ahí abajo no se llega a nadie. */
    private void rescatar(Circulo c) {
        double suelo = en(c, 0, 0, 0).y;
        for (EnemigoAbismo e : c.enemigos()) if (e.isAlive() && e.getY() < suelo - 0.8) {
            double z = z(c, e.position());
            Vec3 o = en(c, 0, 0, z < 13 && !(jefe == e && jefe.fase() == 2) ? ORILLA - 1 : OTRA + 0.6);
            e.teleportTo(e.getX(), o.y, o.z);
            e.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void cambiar(Circulo c, List<ServerPlayer> todos) {
        int t = jefe.tiempoAccion();
        if (t <= 2) {
            soltarDuelo();
            despedir(c);
            jefe.guardar(false);
            jefe.cualquiera(false);
        }
        if (t == 6) voz(todos, jefe.fase() == 2 ? "once.1.tome" : "rabia.1.tome");
        if (t != 30) return;
        polvo(c, jefe.position());
        Vec3 p = jefe.fase() == 2 ? en(c, 0, 0, 22) : en(c, 0, 0, 4);
        if (jefe.fase() > 2) {
            tender(c, true);
            jefe.sinEscudo(true);
        }
        jefe.teleportTo(p.x, p.y, p.z);
        polvo(c, p);
        Reglas.sonar(c, p, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 2, 0.6F);
    }

    private static void polvo(Circulo c, Vec3 p) {
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, p, 1.6F);
        c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y + 1, p.z, 24, 0.5, 0.9, 0.5, 0.04);
    }

    // --- 1. Como en la era --------------------------------------------------------------------------------------

    private Hermano retado;
    private Vec3 centro;
    private int proximo = 60, queda, toques, fuera, veces;
    private final Map<EnemigoAbismo, Integer> colados = new HashMap<>();

    private void duelo(Circulo c, List<ServerPlayer> todos) {
        if (!Reglas.enPie(todos)) {
            // a uno solo no se le puede pedir lo de dos
            soltarDuelo();
            if (todos.size() < 2) jefe.abrir(20);
            return;
        }
        if (retado == null) {
            if (jefe.abierto()) return;
            if (proximo > 0) proximo--;
            else if (jefe.libre() && jefe.accion() == Accion.NINGUNA) retar(c, todos);
            return;
        }
        ServerPlayer el = todos.stream().filter(j -> Hermano.de(j) == retado).findFirst().orElseThrow(), hermano = otro(todos, el.getUUID());
        jefe.atender(el);
        if (reloj % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, centro, toques / (float) TOQUES, (float) CERCO, 9);
        // que no se lo lleven de paseo
        if (lejos(jefe.position(), centro) > CERCO) {
            Vec3 v = jefe.position().subtract(centro).multiply(1, 0, 1).normalize().scale(CERCO - 0.2);
            jefe.setPos(centro.x + v.x, jefe.getY(), centro.z + v.z);
        }
        int n = jefe.gastarRespuestas(el);
        if (n > 0 && dentro(el)) {
            toques = Math.min(TOQUES, toques + n);
            Reglas.sonar(c, el.position(), SoundEvents.BELL_BLOCK, 1.6F, 0.8F + toques * 0.2F);
            Efecto.sobre(el, Efecto.Clase.LUZ, 14);
        }
        if (toques >= TOQUES) {
            soltarDuelo();
            jefe.abrir(ABIERTO);
            Efecto.sobre(jefe, Efecto.Clase.NOMBRE_ROTO, 1.6F);
            voz(todos, "duelo.3.tome");
            decir(todos, "vencido");
            return;
        }
        intrusos(c, todos);
        fuera = dentro(el) ? 0 : fuera + 1;
        if (fuera >= FUERA || --queda <= 0) {
            boolean huye = fuera >= FUERA;
            soltarDuelo();
            jefe.heal(jefe.getMaxHealth() * 0.015F);
            decir(todos, huye ? "huye" : "tarde");
        } else if (dentro(hermano) && reloj % 20 == 0) {
            // el duelo es de dos
            Efecto.sobre(hermano, Efecto.Clase.LLAMADO, 0, 1, 20);
            pista(hermano, "tome.sobra");
            callado = reloj + 15;
            if (reloj % 60 == 0 && toques > 0) toques--;
        }
    }

    private boolean dentro(ServerPlayer j) { return lejos(j.position(), centro) <= CERCO && Math.abs(j.getY() - centro.y) < 3; }

    private void retar(Circulo c, List<ServerPlayer> todos) {
        // empieza por el que quiso ir delante
        boolean daniel = c.progreso().es(EscenasSeptimo.VISPERA, Hermano.SEPULTURERO, EscenasSeptimo.DELANTE) && !c.progreso().es(EscenasSeptimo.VISPERA, Hermano.CAMPANERO, EscenasSeptimo.DELANTE);
        retado = (veces++ % 2 == 0) == daniel ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
        Vec3 o = en(c, 0, 0, 0), p = jefe.position();
        // el cerco, entero en la orilla
        centro = new Vec3(Math.clamp(p.x, o.x - 14, o.x + 14), o.y, Math.clamp(p.z, o.z - 15, o.z + 1.5));
        queda = Math.round(DUELO * jefe.dificultad().espera);
        toques = fuera = 0;
        colados.clear();
        for (ServerPlayer j : todos) {
            jefe.gastarRespuestas(j);
            if (Hermano.de(j) == retado) Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, 40);
        }
        jefe.guardar(true);
        Reglas.sonar(c, p, SoundEvents.RAID_HORN.value(), 5, 1.4F);
        Efecto.en(c.mundo(), Efecto.Clase.CAMPANADA, centro, 1);
        voz(todos, retado == Hermano.CAMPANERO ? "duelo.1.tome" : "duelo.2.tome");
        int hay = (int) c.enemigos().stream().filter(e -> e instanceof Mesnadero && e.isAlive()).count();
        for (int i = hay; i < 3; i++) {
            double g = c.azar().nextDouble() * Math.PI * 2;
            Vec3 s = Reglas.Desprendimiento.claro(c, centro.add(Math.cos(g) * 11, 0, Math.sin(g) * 11));
            if (z(c, s) < ORILLA - 1) c.refuerzo(Registros.MESNADERO.get(), s.subtract(Vec3.atLowerCornerOf(c.origen())));
        }
    }

    /** Los de alrededor quieren meterse. El que lo consigue echa a perder un golpe ya respondido. */
    private void intrusos(Circulo c, List<ServerPlayer> todos) {
        for (EnemigoAbismo e : c.enemigos()) if (e instanceof Mesnadero m && m.isAlive() && !m.surgiendo() && !m.pasado()) {
            ServerPlayer el = todos.stream().filter(j -> Hermano.de(j) == retado).findFirst().orElseThrow();
            m.atender(el);
            if (lejos(m.position(), centro) > CERCO - 1) {
                colados.remove(m);
                continue;
            }
            if (colados.merge(m, 1, Integer::sum) < SE_CUELA) continue;
            colados.put(m, 0);
            if (toques > 0) toques--;
            Reglas.sonar(c, centro, SoundEvents.NOTE_BLOCK_BASS.value(), 2, 0.5F);
            decir(todos, "cuela");
        }
    }

    private void soltarDuelo() {
        if (retado == null) return;
        retado = null;
        toques = 0;
        colados.clear();
        proximo = CADA_DUELO;
        if (jefe == null) return;
        proximo = Math.round(CADA_DUELO * jefe.dificultad().espera);
        jefe.guardar(false);
        jefe.atender(null);
    }

    // --- 2. Los once -----------------------------------------------------------------------------------------------

    private final Map<Mesnadero, Integer> fila = new HashMap<>();
    private final Map<Mesnadero, Display> paveses = new HashMap<>();
    private final List<Lanza> lanzas = new ArrayList<>();
    private final List<BlockPos> tapados = new ArrayList<>();
    private Ceniza ceniza;
    private boolean pedidos, tendido, avisado;
    private int lanzar = 160, puente;

    static Vec3 puesto(Circulo c, int i) { return en(c, (i - ONCE / 2) * 1.9, 0, FILA); }

    private void once(Circulo c, List<ServerPlayer> todos) {
        if (!pedidos) {
            pedidos = true;
            for (int i = 0; i < ONCE; i++) c.refuerzo(Registros.MESNADERO.get(), puesto(c, i).subtract(Vec3.atLowerCornerOf(c.origen())));
        }
        formar(c, todos);
        int quedan = escudos();
        boolean tapado = fila.size() < ONCE && !avisado || quedan > TAPAN;
        if (!tapado && !avisado) {
            avisado = true;
            voz(todos, "once.2.tome");
            decir(todos, "destapado");
            Efecto.sobre(jefe, Efecto.Clase.HALO_ROTO, 1.6F);
        }
        jefe.guardar(tapado);
        jefe.cualquiera(!tapado);
        // no se mueve de su lado
        if (z(c, jefe.position()) < OTRA) jefe.setPos(jefe.getX(), jefe.getY(), en(c, 0, 0, OTRA).z);
        cruzar(c, todos);
        lanzas(c, todos);
    }

    private void formar(Circulo c, List<ServerPlayer> todos) {
        for (EnemigoAbismo e : c.enemigos()) if (e instanceof Mesnadero m && m.isAlive() && !fila.containsKey(m) && fila.size() < ONCE) {
            int i = fila.size();
            fila.put(m, i);
            m.escudar(true);
            paveses.put(m, Gentio.figura(c, Registros.PAVES.get().defaultBlockState(), puesto(c, i), new Vec3(0, 0.05, -0.8), 1.25F, 1.35F, 0.2F, 2));
        }
        boolean solo = !Reglas.enPie(todos);
        fila.forEach((m, i) -> {
            if (!m.isAlive() || !m.escudado()) {
                Display d = paveses.remove(m);
                if (d != null) {
                    Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, d.position().add(0, 1, -0.8), 1);
                    d.discard();
                    if (m.isAlive()) for (ServerPlayer j : todos) pista(j, "tome.partido");
                    callado = reloj + 25;
                }
                return;
            }
            m.ablandar(solo);
            Vec3 p = puesto(c, i);
            if (!m.surgiendo()) m.setPos(p.x, p.y, p.z);
            m.setYRot(180);
            m.setYBodyRot(180);
            if (!m.estaAtacando()) m.setYHeadRot(180);
        });
    }

    /** La ceniza de David y, si falta uno, los escudos de los caídos tendidos de lado a lado. */
    private void cruzar(Circulo c, List<ServerPlayer> todos) {
        if (!Reglas.enPie(todos)) {
            puente = PUENTE;
            tender(c, true);
        } else if (tendido && --puente <= 0 && todos.stream().noneMatch(j -> z(c, j.position()) > ORILLA && z(c, j.position()) < OTRA)) tender(c, false);
        if (tendido) return;
        if (ceniza == null) {
            ceniza = new Ceniza();
            ceniza.empezar(c, List.of(SALA));
        }
        ceniza.tick(c, todos);
    }

    @Override public void flecha(Circulo c, BlockPos p) { if (ceniza != null && !tendido) ceniza.flecha(c, p); }

    private void tender(Circulo c, boolean si) {
        if (si == tendido) return;
        tendido = si;
        if (ceniza != null) ceniza.acabar(c);
        ceniza = null;
        Sala s = c.sala(SALA);
        if (si) for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z + 5; z <= s.z + 21; z++) if (c.obra().lienzo.en(x, s.y - 1, z).is(Registros.HIRVIENTE.get())) tapados.add(new BlockPos(x, s.y - 1, z));
        for (BlockPos p : tapados) c.bloque(p.getX(), p.getY(), p.getZ(), (si ? Registros.PAVES : Registros.HIRVIENTE).get().defaultBlockState());
        if (!si) tapados.clear();
        if (si) Reglas.sonar(c, en(c, 0, 0, 13), SoundEvents.SHIELD_BLOCK, 3, 0.5F);
    }

    /** A una orden suya, los que aún tienen escudo tiran a donde estén los hermanos. */
    private void lanzas(Circulo c, List<ServerPlayer> todos) {
        if (jefe.gastarTajo()) {
            for (ServerPlayer j : todos) if (!Caidos.caido(j)) {
                Vec3 v = j.getDeltaMovement().multiply(1, 0, 1);
                apuntar(c, j.position());
                if (escudos() > 3) apuntar(c, j.position().add(v.lengthSqr() > 0.001 ? v.normalize().scale(4) : new Vec3(c.azar().nextInt(7) - 3, 0, 3)));
            }
            Reglas.sonar(c, jefe.position(), SoundEvents.TRIDENT_THROW.value(), 3, 0.6F);
        }
        if (lanzar > 0) lanzar--;
        else if (escudos() > 0 && jefe.libre() && !jefe.abierto() && jefe.cortar()) {
            lanzar = Math.round(CADA_LANZA * jefe.dificultad().espera);
            if (turnoVoz++ % 3 == 0) voz(todos, "once.3.tome");
        }
        for (Lanza l : List.copyOf(lanzas)) if (reloj >= l.cae) {
            lanzas.remove(l);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, l.p, 0.8F);
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, l.p, 0.8F);
            Reglas.sonar(c, l.p, SoundEvents.TRIDENT_HIT_GROUND, 1.8F, 0.6F);
            for (ServerPlayer j : todos) if (lejos(j.position(), l.p) < RADIO_LANZA && Math.abs(j.getY() - l.p.y) < 2.5 && !Combate.esquivando(j)) doler(j, 5.5F);
        }
    }

    private void apuntar(Circulo c, Vec3 p) {
        Vec3 s = new Vec3(p.x, en(c, 0, 0, 0).y, p.z);
        lanzas.add(new Lanza(s, reloj + AVISO_LANZA));
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, s, 0, (float) RADIO_LANZA, AVISO_LANZA);
    }

    // --- 3. Lo que ya no quiere ---------------------------------------------------------------------------------------

    private int calma;

    private void sinDefensa(Circulo c, List<ServerPlayer> todos) {
        if (jefe.gastarAzote() && jefe.deRodillas()) {
            calma = 0;
            jefe.heal(jefe.getMaxHealth() * 0.01F);
            jefe.enfurecer();
            decir(todos, "azote");
            return;
        }
        if (!jefe.deRodillas()) {
            calma = 0;
            return;
        }
        if (jefe.tiempoAccion() == 2) voz(todos, "sosiego." + (turnoVoz++ % 4 + 1) + ".tome");
        List<ServerPlayer> pie = todos.stream().filter(j -> !Caidos.caido(j)).toList();
        boolean todosAqui = !pie.isEmpty() && pie.stream().allMatch(j -> lejos(j.position(), jefe.position()) <= JUNTO && !Combate.movimiento(j).esAtaque());
        calma = todosAqui ? calma + 1 : Math.max(0, calma - 1);
        if (reloj % 4 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, jefe.position(), Math.min(1, calma / (float) CALMA), (float) JUNTO, 8);
        if (calma > 0 && calma % 12 == 0) Reglas.sonar(c, jefe.position(), SoundEvents.WARDEN_HEARTBEAT, 1.8F, 0.8F);
        if (calma < CALMA) return;
        calma = 0;
        Efecto.sobre(jefe, Efecto.Clase.LUZ, 34);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_RESONATE, 2, 0.8F);
        jefe.iniciar(Accion.NINGUNA);
        jefe.costar(SOSIEGO);
        for (ServerPlayer j : pie) j.heal(3);
        decir(todos, "sosiego");
    }

    // --- Lo que se dice --------------------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        String que = null;
        if (jefe.fase() == 1) {
            if (retado != null) que = Hermano.de(j) != retado ? "defiende" : dentro(j) ? "responde" : "entra";
            else if (jefe.abierto()) que = "abierto";
        } else if (jefe.fase() == 2) {
            boolean david = Hermano.de(j) == Hermano.CAMPANERO;
            if (jefe.abierto()) que = "abierto";
            else if (avisado) que = "destapado";
            else if (z(c, j.position()) > OTRA - 1.4) que = david ? "badajo" : "espalda";
            // la ceniza ya le dice a Daniel dónde asentarla
            else que = tendido ? "cruza" : david ? "ceniza" : "asienta";
        } else if (jefe.deRodillas()) que = lejos(j.position(), jefe.position()) <= JUNTO ? "quieto" : "acercate";
        else if (reloj % 200 < 110) que = "cansalo";
        if (que != null) pista(j, "tome." + que);
    }

    // --- Que no quede nada ---------------------------------------------------------------------------------------------------

    /** Los que haya de la pelea, menos él. */
    private void despedir(Circulo c) {
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e != jefe) {
            Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, e.position().add(0, 1, 0), 1);
            e.discard();
        }
        paveses.values().forEach(Display::discard);
        paveses.clear();
        fila.clear();
        lanzas.clear();
        if (ceniza != null) ceniza.acabar(c);
        ceniza = null;
    }

    private void limpiar(Circulo c) {
        soltarDuelo();
        despedir(c);
        if (jefe != null) {
            jefe.guardar(false);
            jefe.atender(null);
        }
    }

    @Override protected void rendido(Circulo c, List<ServerPlayer> todos) { limpiar(c); }

    @Override
    public void acabar(Circulo c) {
        limpiar(c);
        tender(c, false);
    }

    @Override
    protected Escena escena(Circulo c, Tome jefe) {
        enEscena = true;
        return EscenasTome.fin(c, jefe, () -> tender(c, false));
    }
}
