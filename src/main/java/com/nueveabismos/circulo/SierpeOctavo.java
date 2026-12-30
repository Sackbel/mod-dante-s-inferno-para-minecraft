package com.nueveabismos.circulo;

import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Sierpe;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java sierpe»: el jefe del octavo círculo, en «escenario».
 * Fase 1: se pone la cara de un jefe anterior y hace lo suyo; después la careta queda floja, y se la arrancan pegándole los dos casi a la vez. Fase 2: todo el tablado
 * se hunde menos un sitio para cada uno; cada pantalla enseña bien el del hermano y mal el propio, así que hay que decírselo. Fase 3: lleva la cara de los dos; solo
 * se olvida de uno mientras le habla el otro, y se turnan.
 */
final class SierpeOctavo extends JefesPrimero.Pelea<Sierpe> {
    static final String PRESENTACION = "octavo.sierpe", SALA = "escenario";
    static final int JUEZ = 0, REINA = 1, PERRO = 2, COLOSO = 3, BARQUERO = 4, PAPA = 5, TOME = 6;
    /** En qué orden se las pone: de lo que se ve venir a lo que hay que entender. */
    static final int[] ORDEN = {JUEZ, COLOSO, REINA, TOME, PAPA, BARQUERO, PERRO};
    /** Lo que dura floja la careta, y cuánto puede pasar entre el golpe de uno y el del otro. */
    static final int FLOJA = 200, ENTRE = 40;
    /** Lo que tarda en hundirse el tablado, lo que han de quedarse en su sitio, y lo que abarca. */
    static final int PLAZO = 200, QUIETOS = 24;
    static final double SITIO = 2.4;
    /** Hasta dónde oye a quien le habla. */
    static final double OYE = 8;
    private static final float[] CAMBIOS = {0.68F, 0.38F};
    private static final int PRIMERA = 50, RESPIRO = 110, DESNUDA = 150, CADA_MENTIRA = 130, SE_CREE = 170, PACIENCIA = 2, SITIOS = 7;
    private static final double CORRO = 9.5, JUNTOS = 3, CERCA = 6.5;
    private static final float ANILLO = 0.6F, LARGO = 22;

    private record Golpe(Vec3 p, int cae, float radio, float dano) {}
    private final List<Golpe> golpes = new ArrayList<>();
    private boolean enEscena;
    private int callado;

    SierpeOctavo() { super(Sierpe.class); }

    // --- Para las pruebas
    boolean floja() { return floja > 0; }
    boolean actua() { return quedaCara > 0; }
    Vec3 bueno(Hermano h) { return buenos.get(h); }
    Vec3 falso(Hermano h) { return falsos.get(h); }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.14F; }

    static Vec3 en(Circulo c, double x, double y, double z) { return c.en(SALA, x, y, z); }
    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Sierpe j = jefe;
        c.cita(Cita.en(new Plato(c, SALA, 0, -10).p(0, 0, 0), () -> EscenasSierpe.entrada(c, j), () -> EscenasSierpe.seSabe(c)).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (enEscena) {
            // han fallado un botón y se vuelve a pelear
            enEscena = false;
            c.recoger();
            if (jefe != null && jefe.isAlive()) EscenasSierpe.soltar(c, jefe);
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        caer(c, todos);
        if (jefe.accion() == Accion.CAMBIAR) {
            cambiar(c, todos);
            return;
        }
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            limpiar(c);
            jefe.abrir(20);
            for (ServerPlayer j : todos) if (reloj % 10 == 0) pista(j, "sierpe.abierta");
            return;
        }
        switch (jefe.fase()) {
            case 1 -> caretas(c, todos);
            case 2 -> mentiras(c, todos);
            default -> dosCaras(c, todos);
        }
        if (reloj % 10 == 0 && reloj >= callado) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(j);
    }

    private void cambiar(Circulo c, List<ServerPlayer> todos) {
        int t = jefe.tiempoAccion();
        if (t <= 2) limpiar(c);
        if (t == 16) jefe.cara(jefe.fase() == 2 ? c.azar().nextInt(Sierpe.CARAS) : Sierpe.DOBLE);
        if (t == 6) for (ServerPlayer j : todos) Voces.decir(j, jefe.fase() == 2 ? "careta.8.sierpe" : "careta.9.sierpe");
    }

    private void decir(List<ServerPlayer> todos, String que) {
        for (ServerPlayer j : todos) pista(j, "sierpe." + que);
        callado = reloj + 50;
    }

    /** Nunca mata a nadie él solo. */
    private void doler(ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().generic(), Math.min(dano * jefe.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    // --- Lo que cae ---------------------------------------------------------------------------------------------------

    private void apuntar(Circulo c, Vec3 p, int tarda, float radio, float dano) {
        Vec3 o = en(c, 0, 0, 0), s = new Vec3(Math.clamp(p.x, o.x - 20, o.x + 20), o.y, Math.clamp(p.z, o.z - 24, o.z + 24));
        golpes.add(new Golpe(s, reloj + tarda, radio, dano));
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, s, 0, radio, tarda);
    }

    private void caer(Circulo c, List<ServerPlayer> todos) {
        for (Golpe g : List.copyOf(golpes)) if (reloj >= g.cae) {
            golpes.remove(g);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, g.p, g.radio * 0.6F);
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, g.p, g.radio * 0.6F);
            Reglas.sonar(c, g.p, g.radio > 2 ? SoundEvents.ANVIL_LAND : SoundEvents.TRIDENT_HIT_GROUND, 1.4F, 0.5F);
            for (ServerPlayer j : todos) if (lejos(j.position(), g.p) < g.radio && Math.abs(j.getY() - g.p.y) < 2.5 && !Combate.esquivando(j)) doler(j, g.dano);
        }
    }

    // --- 1. Todas sus caras ---------------------------------------------------------------------------------------------

    private int turno, proxima = PRIMERA, quedaCara, floja, tCara;
    private Vec3 centro;
    private final Set<UUID> pillados = new HashSet<>();
    private final Map<UUID, Movimiento> antes = new java.util.HashMap<>();

    private void caretas(Circulo c, List<ServerPlayer> todos) {
        boolean dos = Reglas.enPie(todos);
        jefe.cubrir(dos);
        jefe.aflojar(floja > 0);
        if (quedaCara > 0) {
            actuar(c, todos);
            if (--quedaCara > 0) return;
            jefe.plantarse(false);
            floja = FLOJA;
            jefe.aflojar(true);
            jefe.olvidarGolpes();
            Reglas.sonar(c, jefe.position(), SoundEvents.SHIELD_BREAK, 1.4F, 1.5F);
            decir(todos, "floja");
            return;
        }
        if (floja > 0) {
            if (jefe.abierto() && jefe.cara() == Sierpe.NINGUNA) {
                floja = 0;
                return;
            }
            if (dos && todos.stream().allMatch(j -> jefe.desdeQueLePego(j) <= ENTRE)) arrancar(c, todos);
            else if (--floja <= 0) {
                jefe.heal(jefe.getMaxHealth() * 0.01F);
                proxima = 30;
                decir(todos, "tarde");
            }
            return;
        }
        if (jefe.gastarPuesta()) {
            imitar(c, todos);
            return;
        }
        if (jefe.abierto()) return;
        if (proxima > 0) proxima--;
        else if (dos && jefe.libre()) jefe.ponerse(ORDEN[turno % ORDEN.length]);
    }

    private void arrancar(Circulo c, List<ServerPlayer> todos) {
        floja = 0;
        proxima = Math.round(RESPIRO * jefe.dificultad().espera);
        jefe.descubrir(DESNUDA);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.8F);
        for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 16);
        decir(todos, "abierta");
    }

    private void imitar(Circulo c, List<ServerPlayer> todos) {
        int cual = ORDEN[turno++ % ORDEN.length];
        tCara = 0;
        pillados.clear();
        antes.clear();
        Vec3 p = jefe.position();
        centro = new Vec3(p.x, en(c, 0, 0, 0).y, p.z);
        quedaCara = switch (cual) { case JUEZ -> 90; case REINA -> 100; case PERRO -> 72; case COLOSO -> 88; case BARQUERO -> 72; case PAPA -> 100; default -> 84; };
        jefe.cara(cual);
        jefe.plantarse(true);
        jefe.contenerse(quedaCara + 14);
        for (ServerPlayer j : todos) {
            antes.put(j.getUUID(), Combate.movimiento(j));
            Voces.decir(j, "careta." + (cual + 1) + ".sierpe");
        }
        Efecto.en(c.mundo(), Efecto.Clase.CAMPANADA, centro, 1);
        decir(todos, "cara." + cual);
    }

    /** Lo de cada una, en corto: quien la conoció ya sabe qué hacer. */
    private void actuar(Circulo c, List<ServerPlayer> todos) {
        int t = ++tCara, cual = jefe.cara();
        jefe.contenerse(12);
        switch (cual) {
            // el mazo busca a cada uno: tres veces
            case JUEZ -> { if (t % 26 == 4 && t < 60) for (ServerPlayer j : todos) if (!Caidos.caido(j)) apuntar(c, j.position(), 26, 2.6F, 6); }
            // sopla: a quien va solo se lo lleva
            case REINA -> {
                if (t < 22) {
                    if (t % 7 == 0) Reglas.sonar(c, centro, SoundEvents.PHANTOM_FLAP, 2, 0.5F);
                    return;
                }
                boolean juntos = Reglas.enPie(todos) && lejos(todos.get(0).position(), todos.get(1).position()) <= JUNTOS;
                if (t % 10 == 2) Reglas.sonar(c, centro, SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.4F, 0.6F);
                for (ServerPlayer j : todos) if (!Caidos.caido(j)) {
                    Vec3 v = j.position().subtract(centro).multiply(1, 0, 1).normalize();
                    c.mundo().sendParticles(ParticleTypes.CLOUD, j.getX() - v.x, j.getY() + 1, j.getZ() - v.z, 1, 0.4, 0.5, 0.4, 0.1);
                    if (juntos) continue;
                    j.push(v.x * 0.17, 0, v.z * 0.17);
                    j.hurtMarked = true;
                    if (t % 20 == 0) doler(j, 1.6F);
                }
            }
            // tres bocados en fila hacia cada uno
            case PERRO -> {
                if (t == 4 || t == 30) for (ServerPlayer j : todos) if (!Caidos.caido(j)) {
                    Vec3 v = j.position().subtract(centro).multiply(1, 0, 1).normalize();
                    for (int i = 0; i < 5; i++) apuntar(c, centro.add(v.scale(3.4 + i * 3.4)), 20 + i * 4, 1.9F, 6);
                }
            }
            // dos anillos de monedas: se saltan
            case COLOSO -> {
                anillo(c, todos, t - 14);
                anillo(c, todos, t - 48);
            }
            // sube el agua: solo se libra quien esté pegado a ella
            case BARQUERO -> {
                if (t < 56) {
                    if (t % 4 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, centro, t / 56F, (float) CERCA, 7);
                    if (t % 9 == 0) Reglas.sonar(c, centro, SoundEvents.BUCKET_FILL, 2, 0.4F + t * 0.008F);
                } else if (t == 56) {
                    for (int i = 0; i < 10; i++) {
                        double g = i * Math.PI / 5;
                        Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, centro.add(Math.cos(g) * 10.5, 0.2, Math.sin(g) * 10.5), 2.6F);
                    }
                    Reglas.sonar(c, centro, SoundEvents.GENERIC_SPLASH, 3, 0.5F);
                    for (ServerPlayer j : todos) if (lejos(j.position(), centro) > CERCA + 0.3) doler(j, 8);
                }
            }
            // prohíbe pegar: a quien pega, le arde
            case PAPA -> {
                if (t % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, centro, 1 - t / 100F, 8.5F, 8);
                for (ServerPlayer j : todos) {
                    Movimiento m = Combate.movimiento(j), a = antes.put(j.getUUID(), m);
                    if (t < 16 || !m.esAtaque() || m == a || Caidos.caido(j)) continue;
                    doler(j, 4);
                    jefe.heal(jefe.getMaxHealth() * 0.004F);
                    Efecto.sobre(j, Efecto.Clase.FUEGO, 1);
                    Reglas.sonar(c, j.position(), SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
                }
            }
            // lanzas donde están y donde van a estar
            default -> {
                if (t % 18 == 4 && t < 62) for (ServerPlayer j : todos) if (!Caidos.caido(j)) {
                    Vec3 v = j.getDeltaMovement().multiply(1, 0, 1);
                    apuntar(c, j.position(), 22, 1.6F, 5);
                    apuntar(c, j.position().add(v.lengthSqr() > 0.001 ? v.normalize().scale(4) : new Vec3(c.azar().nextInt(7) - 3, 0, 3.2)), 22, 1.6F, 5);
                }
            }
        }
    }

    private void anillo(Circulo c, List<ServerPlayer> todos, int t) {
        if (t == 0) {
            pillados.clear();
            Efecto.en(c.mundo(), Efecto.Clase.OLA, centro, 1, ANILLO, Math.round(LARGO / ANILLO));
            Reglas.sonar(c, centro, SoundEvents.CHAIN_FALL, 2, 0.5F);
        }
        float r = t * ANILLO;
        if (r < 2.4F || r > LARGO) return;
        for (ServerPlayer j : todos) if (Math.abs(lejos(j.position(), centro) - r) < 0.7 && pillados.add(j.getUUID()) && j.getY() - centro.y < 0.45 && !Combate.esquivando(j)) doler(j, 6);
    }

    // --- 2. Lo que enseña cada pantalla ------------------------------------------------------------------------------------

    private final Map<Hermano, Vec3> buenos = new EnumMap<>(Hermano.class), falsos = new EnumMap<>(Hermano.class);
    private int hunde, plazo, quietos, fallos, espera = 30;

    private void mentiras(Circulo c, List<ServerPlayer> todos) {
        boolean dos = Reglas.enPie(todos);
        jefe.cubrir(dos);
        if (hunde > 0) {
            if (!dos) {
                // con uno en el suelo no se puede: que lo levanten
                deshacer();
                espera = CADA_MENTIRA;
                return;
            }
            hundir(c, todos);
            return;
        }
        if (jefe.gastarPuesta()) {
            repartir(c);
            decir(todos, "miente");
            return;
        }
        if (jefe.abierto()) return;
        if (espera > 0) espera--;
        else if (dos && jefe.libre()) jefe.ponerse((jefe.cara() + 1 + c.azar().nextInt(3)) % Sierpe.CARAS);
    }

    /** Un sitio bueno para cada uno y otro de mentira, los cuatro distintos. */
    private void repartir(Circulo c) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < SITIOS; i++) l.add(i);
        java.util.Collections.shuffle(l, new java.util.Random(c.azar().nextLong()));
        double g = c.azar().nextDouble() * Math.PI;
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = g + l.get(i) * Math.PI * 2 / SITIOS;
            p[i] = en(c, Math.cos(a) * CORRO, 0, Math.sin(a) * CORRO);
        }
        buenos.put(Hermano.SEPULTURERO, p[0]);
        buenos.put(Hermano.CAMPANERO, p[1]);
        falsos.put(Hermano.SEPULTURERO, p[2]);
        falsos.put(Hermano.CAMPANERO, p[3]);
        Vec3 o = en(c, 0, 0, 0);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, jefe.position(), 2);
        jefe.teleportTo(o.x, o.y, o.z);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, o, 2.4F);
        jefe.plantarse(true);
        hunde = plazo = Math.round(PLAZO * Math.max(1, jefe.dificultad().espera));
        quietos = 0;
    }

    private void foco(ServerPlayer ve, Hermano de, Vec3 p, boolean lleno) {
        Paquetes.enviar(ve, new Efecto(Efecto.Clase.FOCO, de == Hermano.SEPULTURERO ? 1 : 2, (float) p.x, (float) p.y + 0.1F, (float) p.z, lleno ? 1 : 0, (float) SITIO, 8));
    }

    private boolean acierta(ServerPlayer j) { return lejos(j.position(), buenos.get(Hermano.de(j))) <= SITIO && Math.abs(j.getY() - buenos.get(Hermano.de(j)).y) < 2.5; }

    private void hundir(Circulo c, List<ServerPlayer> todos) {
        jefe.contenerse(12);
        Vec3 o = en(c, 0, 0, 0);
        boolean bien = todos.stream().allMatch(this::acierta);
        if (hunde % 4 == 0) for (ServerPlayer j : todos) {
            Hermano yo = Hermano.de(j), el = Hermano.de(otro(todos, j.getUUID()));
            foco(j, el, buenos.get(el), bien);
            // de tanto repetir la mentira ya no cuela: el suyo deja de verse, y solo queda preguntar
            if (fallos < PACIENCIA || bien) foco(j, yo, bien ? buenos.get(yo) : falsos.get(yo), bien);
        }
        if (hunde % 20 == 0) Reglas.sonar(c, o, SoundEvents.WOODEN_TRAPDOOR_OPEN, 2, 0.5F + 0.7F * (1 - hunde / (float) plazo));
        if (hunde < 60 && hunde % 6 == 0) for (int i = 0; i < 3; i++) {
            Vec3 p = o.add(c.azar().nextInt(29) - 14, 0.1, c.azar().nextInt(29) - 14);
            c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 4, 0.8, 0.1, 0.8, 0.02);
        }
        quietos = bien ? quietos + 1 : 0;
        if (quietos >= QUIETOS) {
            deshacer();
            fallos = 0;
            espera = Math.round(CADA_MENTIRA * jefe.dificultad().espera);
            jefe.descubrir(SE_CREE);
            for (ServerPlayer j : todos) Efecto.sobre(j, Efecto.Clase.LUZ, 20);
            Reglas.sonar(c, o, SoundEvents.BELL_BLOCK, 2, 0.8F);
            decir(todos, "acierto");
            return;
        }
        if (--hunde > 0) return;
        for (int i = 0; i < 9; i++) {
            double g = i * Math.PI * 2 / 9;
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, o.add(Math.cos(g) * (5 + i % 3 * 4), 0.1, Math.sin(g) * (5 + i % 3 * 4)), 2);
        }
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, o, 3);
        Reglas.sonar(c, o, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.6F);
        for (ServerPlayer j : todos) if (!acierta(j)) {
            doler(j, 9);
            j.push(0, 0.7, 0);
            j.hurtMarked = true;
        }
        deshacer();
        fallos++;
        espera = Math.round(CADA_MENTIRA * jefe.dificultad().espera);
        jefe.heal(jefe.getMaxHealth() * 0.01F);
        decir(todos, "hundido");
    }

    private void deshacer() {
        hunde = 0;
        buenos.clear();
        falsos.clear();
        if (jefe != null) jefe.plantarse(false);
    }

    // --- 3. La cara de los dos ------------------------------------------------------------------------------------------------

    private Hermano ultimo;
    private ServerPlayer habla;
    private int descansa = 40, frase;

    private void dosCaras(Circulo c, List<ServerPlayer> todos) {
        boolean dos = Reglas.enPie(todos);
        jefe.cara(Sierpe.DOBLE);
        jefe.cubrir(dos);
        if (habla != null) {
            boolean sigue = dos && todos.contains(habla) && lejos(habla.position(), jefe.position()) <= OYE + 1.5 && !(jefe.escuchando() && Combate.movimiento(habla).esAtaque());
            if (sigue && (jefe.escuchando() || jefe.accion() == Accion.ATAQUE)) {
                if (jefe.escuchando() && reloj % 8 == 0) {
                    Efecto.sobre(habla, Efecto.Clase.LLAMADO, 0, 1, 10);
                    c.mundo().sendParticles(ParticleTypes.NOTE, habla.getX(), habla.getY() + 2.2, habla.getZ(), 1, 0.2, 0.1, 0.2, 1);
                }
                return;
            }
            if (!sigue) decir(todos, "corta");
            enmudecer(c);
            return;
        }
        if (descansa > 0) descansa--;
        for (ServerPlayer j : todos) {
            Hermano h = Hermano.de(j);
            // a quien acaba de hablarle ya no lo escucha: ahora le toca al otro
            boolean toca = dos && descansa == 0 && h != ultimo && jefe.libre() && !jefe.abierto();
            if (!toca) c.dar(h, null);
            else if (reloj % 5 == 0 || c.faena(h) == null)
                c.dar(h, new Faena(jefe.position().add(0, 3, 0), (float) OYE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.sierpe." + (h == Hermano.SEPULTURERO ? "daniel" : "david")), false, x -> hablarle(c, x)));
        }
    }

    private void hablarle(Circulo c, ServerPlayer j) {
        if (habla != null || jefe == null || !jefe.libre() || jefe.abierto() || Caidos.caido(j) || jefe.fase() < 3) return;
        habla = j;
        ultimo = Hermano.de(j);
        for (Hermano h : EscenasPrimero.DOS) c.dar(h, null);
        jefe.escuchar(j);
        String clave = "labia." + (frase / 2 % 4 + 1) + (ultimo == Hermano.SEPULTURERO ? ".daniel" : ".david");
        frase++;
        List<ServerPlayer> todos = c.hermanos();
        for (ServerPlayer x : todos) {
            Voces.decir(x, clave);
            pista(x, x == j ? "sierpe.hablas" : "sierpe.pega");
        }
        callado = reloj + 40;
    }

    private void enmudecer(Circulo c) {
        habla = null;
        descansa = 50;
        for (Hermano h : EscenasPrimero.DOS) c.dar(h, null);
        if (jefe != null) jefe.callar();
    }

    // --- Lo que se dice ----------------------------------------------------------------------------------------------------

    private void consejo(ServerPlayer j) {
        String que = null;
        boolean daniel = Hermano.de(j) == Hermano.SEPULTURERO;
        if (habla != null) que = j == habla ? jefe.escuchando() ? "hablas" : "muerde" : "pega";
        else if (jefe.abierto()) que = "abierta";
        else if (jefe.fase() == 1) {
            if (quedaCara > 0) que = "cara." + jefe.cara();
            else if (floja > 0) que = "floja";
        } else if (jefe.fase() == 2) {
            if (hunde > 0) que = (fallos < PACIENCIA ? "dile." : "pregunta.") + (daniel ? "daniel" : "david");
        } else if (descansa == 0) que = Hermano.de(j) == ultimo ? "espera" : "habla";
        if (que != null) pista(j, "sierpe." + que);
    }

    // --- Que no quede nada ---------------------------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        golpes.clear();
        quedaCara = floja = 0;
        if (jefe != null) jefe.aflojar(false);
        proxima = PRIMERA;
        deshacer();
        espera = 30;
        if (habla != null || jefe != null && jefe.fase() > 2) enmudecer(c);
        if (jefe != null) jefe.gastarPuesta();
    }

    @Override
    protected void rendido(Circulo c, List<ServerPlayer> todos) {
        limpiar(c);
        jefe.callar();
    }

    @Override public void acabar(Circulo c) {
        limpiar(c);
        for (Hermano h : EscenasPrimero.DOS) c.dar(h, null);
    }

    @Override
    protected Escena escena(Circulo c, Sierpe jefe) {
        enEscena = true;
        return EscenasSierpe.fin(c, jefe);
    }
}
