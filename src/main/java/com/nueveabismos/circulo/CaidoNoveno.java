package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Caido;
import com.nueveabismos.entidad.Caido.Papel;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java caido»: el último jefe, en «fosa».
 * Fase 1: dos pares de alas, un ala para cada hermano. Mientras bate la de uno no se le puede hacer nada, y si él para el viento en guardia, el otro hiere bien la
 * suya; las dos han de partirse casi a la vez. Fase 2: tres caras salen del hielo; solo ataca la que calla, David distingue a la que llora y Daniel a la que ríe:
 * tienen que decírselo para saber cuál es la otra. Al llegar a la mitad, la escena en la que arrancan la última ala.
 * Fase 3: le suben por el cuerpo ({@link Subida}) y en cada repisa parten una costilla, que solo cede con los dos allí; él late, y tira a quien no se cubra.
 * Fase 4: abajo y a oscuras, sin segundas armas, magia ni Furia, contra sus dos manos: van cerradas, y se abren con un parry. Al final, la escena en la que lo sacan.
 */
final class CaidoNoveno extends JefesPrimero.Pelea<Caido> {
    static final String PRESENTACION = "noveno.caido", SALA = "fosa", ULTIMA = "ala_2_i";
    /** Dónde está el nudo de cada par de alas, desde el centro de la sala. */
    static final double NUDO_X = 21.5;
    static final double[] NUDO_Z = {-15, -7};
    /** El viento: calma, aviso y lo que sopla. Y lo que espera un ala partida a la otra. */
    static final int CALMA = 80, AVISO = 30, SOPLA = 70, ESPERA = 180;
    static final double ABRIGO = 8;
    /** Lo que se tienen para decidir cuál calla, lo que dura al descubierto y lo que dura su enfado. */
    static final int DUDA = 280, ABIERTA = 190, ENFADO = 150, ENTRE = 34;
    private static final double CORRO = 7.5, CENTRO = -12;
    private static final float[] CAMBIOS = {1 - Caido.NUDO * 4, 0.5F, 0.5F - Caido.NUDO * 4};
    static final float FINAL = 0.05F;
    /** El latido: cada cuánto, con cuánto aviso y cuánto empuja. Y cada cuánto se cambian de presa las manos. */
    static final int LATE = 210, AVISA = 36, EMPUJA = 24, RELEVO = 420;
    private static final float FUERZA = 0.13F;

    enum Ronda { NADA, DUDA, ABIERTA, ENFADO }

    private record Golpe(Vec3 p, int cae, float radio, float dano) {}
    private final List<Golpe> golpes = new ArrayList<>();
    private final Caido[] copias = new Caido[2];
    private final EscenasCaido.Andamio andamio = new EscenasCaido.Andamio();
    private Vecino dentro;
    private final Subida subida = new Subida();
    private boolean enEscena, puestos, rendida;
    private int pedidas, callado, plumas = 90;

    CaidoNoveno() { super(Caido.class); }

    // --- Para las pruebas
    int par() { return par; }
    /** El lado que bate ahora, 1 el de +X, o 0 si está en calma. */
    int sopla() { return enRafaga() ? lado : 0; }
    Ronda ronda() { return ronda; }
    Caido callada() { return callada; }
    Caido nudo(int l) { return l > 0 ? jefe : copias[0]; }
    Subida subida() { return subida; }
    boolean late() { return latido >= LATE + AVISA; }
    Caido[] caras() { return new Caido[] {jefe, copias[0], copias[1]}; }

    @Override protected boolean vale(Caido j) { return !j.esCopia(); }
    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return FINAL; }
    @Override protected boolean conEscena(int fase) { return fase == 2; }

    static Vec3 en(Circulo c, double x, double y, double z) { return c.en(SALA, x, y, z); }
    private static double lejos(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }
    private static String ala(int i, int l) { return "ala_" + i + (l > 0 ? "_i" : "_d"); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        c.cita(Cita.en(new Plato(c, SALA, 0, -16).p(0, 0, 0), () -> EscenasCaido.entrada(c), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (enEscena) {
            enEscena = false;
            andamio.quitar(c);
            c.recoger();
            // si han fallado un botón se vuelve a pelear: el ala, otra vez arriba, o ellos otra vez abajo
            if (jefe != null && jefe.isAlive()) {
                if (jefe.fase() <= 2) c.cerrar(ULTIMA);
                if (jefe.fase() == 4) {
                    subida.quitar(c);
                    c.cerrar("pecho");
                    abajo(c, todos);
                }
            }
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        // a la última escena también se llega a oscuras
        if (jefe != null && jefe.isAlive() && jefe.fase() == 4 && c.aPelo()) c.luz(Ambiente.APAGADO);
        if (jefe != null && !jefe.isAlive()) return super.tick(c, todos);
        if (dentro == null || dentro.isRemoved()) dentro = EscenasCaido.sentado(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        rendida = false;
        caer(c, todos);
        if (jefe.accion() == Accion.CAMBIAR) {
            cambiar(c, todos);
            return;
        }
        if (!reunidos(c, jefe.fase() == 2 ? 2 : 1)) return;
        switch (jefe.fase()) {
            case 1 -> alas(c, todos);
            case 2 -> caras(c, todos);
            case 3 -> costillas(c, todos);
            default -> manos(c, todos);
        }
        if (reloj % 10 == 0 && reloj >= callado) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    /** Los demás cuerpos: salen escondidos, y cada fase los coloca. */
    private boolean reunidos(Circulo c, int cuantos) {
        for (int i = 0; i < cuantos; i++) if (copias[i] == null || !copias[i].isAlive()) {
            copias[i] = null;
            for (EnemigoAbismo e : c.enemigos()) if (e instanceof Caido x && x != jefe && !x.esCopia() && x.isAlive()) {
                x.copiar(jefe);
                x.ser(Papel.NADA, 180);
                copias[i] = x;
                pedidas--;
                break;
            }
            if (copias[i] == null) {
                if (pedidas <= 0) {
                    pedidas = 1;
                    c.refuerzo(Registros.CAIDO.get(), en(c, 0, 0, CENTRO).subtract(Vec3.atLowerCornerOf(c.origen())));
                }
                return false;
            }
        }
        return true;
    }

    private void cambiar(Circulo c, List<ServerPlayer> todos) {
        int t = jefe.tiempoAccion();
        if (t <= 2) {
            // la última costilla se parte justo al cambiar
            if (jefe.fase() == 4 && subida.puesta() && subida.piso() < Subida.ALTO.length) romper(c, todos, subida.piso());
            // las que queden, si se han saltado la pelea
            for (int i = 0; i < 2; i++) for (int l = -1; l <= 1; l += 2) if (!c.abierta(ala(i, l))) c.abrir(ala(i, l));
            for (Caido x : caras()) if (x != null) x.ser(Papel.NADA, 180);
            golpes.clear();
            pasar(Ronda.NADA);
            tarda = 60;
        }
        if (t == 8) for (ServerPlayer j : todos) Voces.decir(j, jefe.fase() == 2 ? "corazon.20.primero" : jefe.fase() == 3 ? "corazon.21.primero" : "corazon.30.primero");
        if (jefe.fase() == 3 && t == 20) subida.poner(c);
        if (jefe.fase() == 4 && t == 34) apagar(c, todos);
        if (t == 26) Efecto.en(c.mundo(), Efecto.Clase.LADEO, en(c, 0, 0, 0), 0, 1, 40);
    }

    private void decir(List<ServerPlayer> todos, String que) {
        for (ServerPlayer j : todos) pista(j, "caido." + que);
        callado = reloj + 50;
    }

    private void doler(ServerPlayer j, float dano) {
        if (Caidos.caido(j) || Combate.esquivando(j)) return;
        j.hurt(j.damageSources().mobAttack(jefe), dano * jefe.dificultad().dano);
    }

    // --- Lo que cae -------------------------------------------------------------------------------------------------------

    private void apuntar(Circulo c, Vec3 p, int tarda, float radio, float dano) {
        // sobre lo que pisa: puede estar en una repisa
        Vec3 s = new Vec3(p.x, p.y, p.z);
        golpes.add(new Golpe(s, reloj + tarda, radio, dano));
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, s, 0, radio, tarda);
    }

    private void caer(Circulo c, List<ServerPlayer> todos) {
        for (Golpe g : List.copyOf(golpes)) if (reloj >= g.cae) {
            golpes.remove(g);
            Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, g.p.add(0, 0.4, 0), g.radio * 0.6F);
            Reglas.sonar(c, g.p, SoundEvents.TRIDENT_HIT_GROUND, 1.4F, 0.6F);
            for (ServerPlayer j : todos) if (lejos(j.position(), g.p) < g.radio && Math.abs(j.getY() - g.p.y) < 2.5) doler(j, g.dano);
        }
    }

    private void plumas(Circulo c, List<ServerPlayer> todos, int cada) {
        if (--plumas > 0) return;
        plumas = Math.round(cada * jefe.dificultad().espera);
        double suelo = en(c, 0, 0, 0).y;
        for (ServerPlayer j : todos) {
            Vec3 p = j.position();
            // a quien va por el aire se le apunta al hielo, o a nada si está más arriba
            if (!Caidos.caido(j) && (j.onGround() || p.y < suelo + 2)) apuntar(c, j.onGround() ? p : new Vec3(p.x, suelo, p.z), 30, 2.1F, 5.5F);
        }
    }

    // --- 1. Las alas ---------------------------------------------------------------------------------------------------------

    private int par, viento, lado = 1, espera;

    boolean enRafaga() { return puestos && viento >= CALMA + AVISO; }
    private float suelo() { return jefe.getMaxHealth() * (1 - Caido.NUDO * 2 * (par + 1)); }

    private void colocarNudos(Circulo c) {
        puestos = true;
        viento = 0;
        espera = 0;
        for (int l = -1; l <= 1; l += 2) {
            Caido x = nudo(l);
            Vec3 p = en(c, NUDO_X * l, 0, NUDO_Z[par]);
            x.ser(Papel.NUDO, l > 0 ? 90 : -90);
            x.teleportTo(p.x, p.y, p.z);
            x.atacar(true);
            x.contenerse(50);
            x.surgir();
        }
        jefe.limitar(suelo());
    }

    private void alas(Circulo c, List<ServerPlayer> todos) {
        // ya no quedan: está a punto de cambiar de fase
        if (par > 1) return;
        if (!puestos) colocarNudos(c);
        jefe.limitar(suelo());
        boolean dos = Reglas.enPie(todos);
        Caido a = nudo(1), b = nudo(-1);
        // saltada, o con las dos rajadas del todo
        if (jefe.getHealth() <= suelo() + 0.01F || a.rajado() >= 1 && b.rajado() >= 1) {
            partir(c, todos);
            return;
        }
        if (!dos) {
            // a uno solo no se le puede pedir lo de dos: se quedan heladas hasta que esté el otro
            viento = 0;
            espera = 0;
            for (Caido x : new Caido[] {a, b}) {
                x.tapar(true);
                x.ventaja(false);
            }
            return;
        }
        viento++;
        if (viento >= CALMA + AVISO + SOPLA) {
            viento = 0;
            lado = -lado;
        }
        soplar(c, todos);
        plumas(c, todos, 130);
        // una ya está; si la otra tarda, se vuelve a helar
        if (a.rajado() >= 1 || b.rajado() >= 1) {
            if (espera++ == 0) Reglas.sonar(c, en(c, 0, 4, NUDO_Z[par]), SoundEvents.BELL_BLOCK, 4, 0.7F);
            Caido x = a.rajado() >= 1 ? a : b;
            if (espera % 20 == 0) Reglas.sonar(c, x.position(), SoundEvents.GLASS_STEP, 3, 0.6F + espera * 0.004F);
            if (espera >= ESPERA) {
                x.rajar(0.4F);
                jefe.heal(jefe.getMaxHealth() * Caido.NUDO * 0.6F);
                Efecto.sobre(x, Efecto.Clase.HIELO_ROTO, 1.6F);
                Reglas.sonar(c, x.position(), SoundEvents.PLAYER_HURT_FREEZE, 3, 0.5F);
                espera = 0;
                decir(todos, "helada");
            }
        }
    }

    /** Quien está en el lado que bate, en guardia y junto a su ala: a él no lo mueve, y no llega al otro. */
    ServerPlayer aguanta(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) if (!Caidos.caido(j) && Combate.movimiento(j) == Movimiento.BLOQUEO && lejos(j.position(), nudo(lado).position()) <= ABRIGO) return j;
        return null;
    }

    private void soplar(Circulo c, List<ServerPlayer> todos) {
        Caido bate = nudo(lado), otra = nudo(-lado);
        boolean avisa = viento >= CALMA, sopla = enRafaga();
        ServerPlayer para = sopla ? aguanta(todos) : null;
        bate.tapar(sopla);
        otra.tapar(sopla && para == null);
        otra.ventaja(para != null);
        if (!avisa) return;
        bate.contenerse(20);
        Vec3 o = bate.position();
        if (viento == CALMA) {
            Reglas.sonar(c, o, SoundEvents.ENDER_DRAGON_FLAP, 4, 0.4F);
            Efecto.en(c.mundo(), Efecto.Clase.SALIDA, o.add(-lado * 4, 0, 0), 0, 1, AVISO);
        }
        if (sopla && viento % 18 == 0) Reglas.sonar(c, o, SoundEvents.ENDER_DRAGON_FLAP, 3, 0.5F);
        double medio = en(c, 0, 0, 0).x;
        for (ServerPlayer j : todos) {
            boolean suyo = (j.getX() - medio) * lado > 0;
            Vec3 p = j.position();
            for (int i = 0; i < (sopla ? 4 : 1); i++) c.mundo().sendParticles(j, i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, false,
                    p.x + lado * (2 + c.azar().nextDouble() * 5), p.y + 0.3 + c.azar().nextDouble() * 2.6, p.z + c.azar().nextDouble() * 8 - 4, 0, -lado, 0, 0, sopla ? 0.8 : 0.3);
            // al otro lado llega lo que no haya parado su hermano
            if (!sopla || Caidos.caido(j) || j == para || !suyo && para != null) continue;
            boolean firme = Combate.movimiento(j) == Movimiento.BLOQUEO;
            Paquetes.enviar(j, new Paquetes.Empuje(-lado * (firme ? 0.01F : 0.05F), 0));
        }
        if (para != null && viento % 14 == 0) Efecto.sobre(otra, Efecto.Clase.LUZ, 10);
    }

    private void partir(Circulo c, List<ServerPlayer> todos) {
        jefe.setHealth(suelo());
        for (int l = -1; l <= 1; l += 2) {
            Vec3 p = nudo(l).position();
            c.abrir(ala(par, l));
            nudo(l).ser(Papel.NADA, 180);
            for (int i = 0; i < 4; i++) Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, p.add(c.azar().nextInt(7) - 3, 1 + i * 3, c.azar().nextInt(7) - 3), 1.8F);
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 2.4F);
            Reglas.sonar(c, p, SoundEvents.GLASS_BREAK, 4, 0.4F);
            Reglas.sonar(c, p, SoundEvents.BONE_BLOCK_BREAK, 4, 0.3F);
        }
        Reglas.sonar(c, en(c, 0, 20, 19), SoundEvents.WARDEN_HURT, 4, 0.4F);
        par++;
        puestos = false;
        if (par > 1) return;
        decir(todos, "partida");
        for (ServerPlayer j : todos) Voces.decir(j, "corazon.19.primero");
    }

    // --- 2. Las tres caras -------------------------------------------------------------------------------------------------------

    private Ronda ronda = Ronda.NADA;
    private int t, tarda = 60;
    private Caido callada;

    private void pasar(Ronda r) {
        ronda = r;
        t = 0;
    }

    private void caras(Circulo c, List<ServerPlayer> todos) {
        t++;
        switch (ronda) {
            case NADA -> { if (t >= tarda && Reglas.enPie(todos)) sacar(c, todos); }
            case DUDA -> dudar(c, todos);
            case ABIERTA, ENFADO -> {
                plumas(c, todos, 170);
                if (t < (ronda == Ronda.ABIERTA ? ABIERTA : ENFADO) || callada.accion() != Accion.NINGUNA) return;
                callada.hundirse();
                tarda = ENTRE;
                pasar(Ronda.NADA);
            }
        }
    }

    private void sacar(Circulo c, List<ServerPlayer> todos) {
        List<Integer> gestos = new ArrayList<>(List.of(Caido.CALLA, Caido.LLORA, Caido.RIE));
        double g = c.azar().nextDouble() * Math.PI * 2;
        Vec3 o = en(c, 0, 0, CENTRO);
        for (Caido x : caras()) {
            Vec3 p = o.add(Math.cos(g) * CORRO, 0, Math.sin(g) * CORRO);
            // todas miran al medio, que es donde los pillan
            x.ser(Papel.CARA, Efecto.hacia(p, o));
            x.teleportTo(p.x, p.y, p.z);
            x.gesto(gestos.remove(c.azar().nextInt(gestos.size())));
            x.fingir(true);
            x.surgir();
            if (x.gesto() == Caido.CALLA) callada = x;
            g += Math.PI * 2 / 3;
            Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, p, 2);
        }
        Reglas.sonar(c, o, SoundEvents.WARDEN_EMERGE, 2, 0.7F);
        pasar(Ronda.DUDA);
    }

    /** Desde donde está la cara, y para uno solo. */
    private static void soloPara(ServerPlayer j, Vec3 p, SoundEvent s, float tono) {
        j.connection.send(new ClientboundSoundPacket(Holder.direct(s), SoundSource.HOSTILE, p.x, p.y + 3, p.z, 2, tono, j.getRandom().nextLong()));
    }

    private void dudar(Circulo c, List<ServerPlayer> todos) {
        if (!Reglas.enPie(todos)) for (Caido x : caras()) x.delatar();
        if (t % 34 == 10) for (ServerPlayer j : todos) for (Caido x : caras()) {
            int v = x.visto(Hermano.de(j));
            if (v != Caido.CALLA) soloPara(j, x.position(), v == Caido.LLORA ? SoundEvents.GHAST_AMBIENT : SoundEvents.WITCH_CELEBRATE, v == Caido.LLORA ? 0.6F : 0.5F);
        }
        if (t > 40) plumas(c, todos, 55);
        for (Caido x : caras()) {
            ServerPlayer j = x.gastarTocada();
            if (j == null || t < EnemigoAbismo.TICKS_SURGIR) continue;
            if (x == callada) acertar(c, todos);
            else fallar(c, todos, x, j);
            return;
        }
        if (t >= DUDA) fallar(c, todos, null, null);
    }

    private void destapar(boolean tapada) {
        for (Caido x : caras()) if (x != callada) x.hundirse();
        callada.fingir(false);
        callada.delatar();
        callada.tapar(tapada);
        callada.andar(true);
        callada.atacar(true);
    }

    private void acertar(Circulo c, List<ServerPlayer> todos) {
        destapar(false);
        callada.iniciar(Accion.TAMBALEO);
        callada.contenerse(45);
        Efecto.sobre(callada, Efecto.Clase.NOMBRE_ROTO, 2);
        Reglas.sonar(c, callada.position(), SoundEvents.BELL_BLOCK, 3, 0.8F);
        Reglas.sonar(c, callada.position(), SoundEvents.SHIELD_BREAK, 2, 0.5F);
        decir(todos, "acierto");
        pasar(Ronda.ABIERTA);
    }

    /** La que calla habla: va a por quien se ha equivocado, y mientras está así apenas le duele. */
    private void fallar(Circulo c, List<ServerPlayer> todos, Caido cual, ServerPlayer j) {
        if (cual != null) Reglas.sonar(c, cual.position(), cual.gesto() == Caido.RIE ? SoundEvents.WITCH_CELEBRATE : SoundEvents.GHAST_SCREAM, 2, 0.5F);
        destapar(true);
        ServerPlayer presa = j != null ? j : todos.isEmpty() ? null : todos.get(c.azar().nextInt(todos.size()));
        if (presa != null) {
            callada.setTarget(presa);
            for (int i = 0; i < 3; i++) apuntar(c, presa.position().lerp(callada.position(), i * 0.3), 34 + i * 5, 2.4F, 6);
        }
        callada.iniciar(Accion.ATAQUE_IMPARABLE);
        jefe.heal(jefe.getMaxHealth() * 0.01F);
        decir(todos, cual == null ? "tarde" : "fallo");
        pasar(Ronda.ENFADO);
    }

    // --- 3. Por su cuerpo arriba --------------------------------------------------------------------------------------------------

    private int latido, latidos, clavado = -1;
    private boolean juntos;

    private float queda(int k) { return jefe.getMaxHealth() * (CAMBIOS[1] - Caido.NUDO * (k + 1)); }

    private void costillas(Circulo c, List<ServerPlayer> todos) {
        int k = subida.piso();
        // ya no quedan: está a punto de cambiar de fase
        if (k >= Subida.ALTO.length) return;
        subida.poner(c);
        jefe.limitar(queda(k));
        if (clavado != k) {
            clavado = k;
            Vec3 p = Subida.costilla(c, k);
            copias[0].ser(Papel.NADA, 180);
            jefe.ser(Papel.COSTILLA, 180);
            jefe.teleportTo(p.x, p.y, p.z);
            jefe.atacar(true);
            jefe.contenerse(60);
            jefe.surgir();
        }
        subida.tick(c, todos, reloj);
        // saltada, o partida del todo
        if (jefe.getHealth() <= queda(k) + 0.01F || jefe.rajado() >= 1) {
            romper(c, todos, k);
            return;
        }
        juntos = Reglas.enPie(todos) && todos.stream().allMatch(j -> Subida.en(c, j, k));
        jefe.tapar(!juntos);
        plumas(c, todos, 150);
        latir(c, todos);
    }

    private void romper(Circulo c, List<ServerPlayer> todos, int k) {
        jefe.setHealth(queda(k));
        Vec3 p = jefe.position();
        jefe.ser(Papel.NADA, 180);
        for (int i = 0; i < 3; i++) Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, p.add(0, 1 + i * 1.6, 0), 1.6F);
        Reglas.sonar(c, p, SoundEvents.BONE_BLOCK_BREAK, 4, 0.4F);
        Reglas.sonar(c, en(c, 0, 20, 19), SoundEvents.WARDEN_HURT, 4, 0.4F);
        subida.siguiente(c);
        latido = 0;
        if (k + 1 >= Subida.ALTO.length) return;
        decir(todos, "costilla");
        for (ServerPlayer j : todos) Voces.decir(j, "corazon." + (27 + k) + ".primero");
    }

    /** El corazón le late, y a quien esté subido lo echa abajo si no se cubre. Cada vez, pide perdón. */
    private void latir(Circulo c, List<ServerPlayer> todos) {
        double suelo = en(c, 0, 2, 0).y;
        // abajo no llega: no empieza si no hay nadie subido
        if (latido < LATE && todos.stream().noneMatch(j -> j.getY() > suelo && !Caidos.caido(j))) return;
        latido++;
        if (latido == LATE) {
            Vec3 o = en(c, 0, 14, 12);
            Reglas.sonar(c, o, SoundEvents.WARDEN_HEARTBEAT, 4, 0.5F);
            for (ServerPlayer j : todos) Voces.decir(j, "corazon." + (22 + latidos % 5) + ".primero");
            latidos++;
        }
        if (latido == LATE + AVISA / 2) Reglas.sonar(c, en(c, 0, 14, 12), SoundEvents.WARDEN_HEARTBEAT, 4, 0.7F);
        if (latido == LATE + AVISA) {
            Reglas.sonar(c, en(c, 0, 14, 12), SoundEvents.WARDEN_SONIC_BOOM, 1.6F, 0.5F);
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, en(c, 0, 0, 0), 0, 1, EMPUJA);
        }
        if (latido < LATE) return;
        for (ServerPlayer j : todos) {
            if (j.getY() <= suelo || Caidos.caido(j)) continue;
            Vec3 p = j.position();
            for (int i = 0; i < (late() ? 4 : 1); i++) c.mundo().sendParticles(j, i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE, false,
                    p.x + c.azar().nextDouble() * 6 - 3, p.y + 0.4 + c.azar().nextDouble() * 2.4, p.z + 3, 0, 0, 0, -1, late() ? 0.8 : 0.2);
            if (late() && Combate.movimiento(j) != Movimiento.BLOQUEO) Paquetes.enviar(j, new Paquetes.Empuje(0, -FUERZA));
        }
        if (latido >= LATE + AVISA + EMPUJA) latido = 0;
    }

    private void subiendo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        int k = subida.piso();
        if (k >= Subida.ALTO.length || !subida.puesta()) return;
        String que;
        if (!Reglas.enPie(todos)) que = "solo.subida";
        else if (latido >= LATE && j.getY() > en(c, 0, 2, 0).y) que = "latido";
        else if (juntos) que = "parte";
        else if (Subida.en(c, j, k)) que = "espera.arriba";
        else que = subida.pista(Hermano.de(j));
        Reglas.decir(j, "regla.caido." + que, Component.keybind("key.nueveabismos.especial"));
    }

    // --- 4. Las manos ----------------------------------------------------------------------------------------------------------------

    private boolean sacadas, aLaVez;
    private int relevo, apagado;

    /** Se los sacude, y con lo poco que alumbraba se apaga todo lo demás. */
    private void apagar(Circulo c, List<ServerPlayer> todos) {
        subida.quitar(c);
        c.abrir("brazos");
        c.aPelo(true);
        c.luz(Ambiente.APAGADO);
        apagado = reloj;
        sacadas = false;
        for (ServerPlayer j : todos) j.playNotifySound(SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2, 0.5F);
        Reglas.sonar(c, en(c, 0, 10, 10), SoundEvents.BONE_BLOCK_BREAK, 4, 0.3F);
        for (int l = -1; l <= 1; l += 2) Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, en(c, 22.5 * l, 0, 13), 3);
    }

    /** Tras fallar arriba: los dos, otra vez en el hielo. */
    private void abajo(Circulo c, List<ServerPlayer> todos) {
        rendida = false;
        sacadas = false;
        for (ServerPlayer j : todos) if (j.getY() > en(c, 0, 2, 0).y) {
            Vec3 p = en(c, Hermano.de(j) == Hermano.SEPULTURERO ? -1.2 : 1.2, 0, -18);
            j.teleportTo(p.x, p.y, p.z);
        }
    }

    private void manos(Circulo c, List<ServerPlayer> todos) {
        // si se ha saltado el cambio
        if (!c.aPelo()) apagar(c, todos);
        int t = reloj - apagado;
        if (t == 50) for (ServerPlayer j : todos) Voces.decir(j, "corazon.31.daniel");
        if (t == 105) for (ServerPlayer j : todos) Voces.decir(j, "corazon.32.david");
        if (t == 170) for (ServerPlayer j : todos) Voces.decir(j, "corazon.33.primero");
        Caido[] dos = {jefe, copias[0]};
        if (!sacadas) {
            sacadas = true;
            relevo = 0;
            for (int i = 0; i < 2; i++) {
                Vec3 p = en(c, i == 0 ? 6 : -6, 0, -9);
                dos[i].ser(Papel.MANO, 180);
                dos[i].teleportTo(p.x, p.y, p.z);
                dos[i].atacar(true);
                dos[i].andar(true);
                dos[i].contenerse(50 + i * 25);
                dos[i].surgir();
            }
        }
        // cada una va a por uno, y de vez en cuando se los cambian
        if (++relevo >= RELEVO * 2) relevo = 0;
        for (int i = 0; i < 2; i++) {
            ServerPlayer presa = null;
            int cual = i ^ relevo / RELEVO;
            for (ServerPlayer j : todos) if (!Caidos.caido(j) && (presa == null || (Hermano.de(j) == Hermano.SEPULTURERO ? 0 : 1) == cual)) presa = j;
            if (presa != null && dos[i].getTarget() != presa) dos[i].setTarget(presa);
        }
        boolean ambas = dos[0].palmaArriba() && dos[1].palmaArriba();
        if (ambas && !aLaVez) {
            for (Caido x : dos) x.prorrogar(50);
            Reglas.sonar(c, dos[0].position(), SoundEvents.BELL_BLOCK, 3, 0.8F);
            decir(todos, "ambas");
        }
        aLaVez = ambas;
    }

    private String deManos(ServerPlayer j, boolean dos) {
        Caido a = null;
        for (Caido x : new Caido[] {jefe, copias[0]}) if (x.palmaArriba() && (a == null || x.parador() != j)) a = x;
        if (a == null) return dos ? "mano" : "solo.mano";
        return a.parador() == j ? "mano.mia" : "mano.tuya";
    }

    // --- Lo que se dice --------------------------------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        String que = null;
        boolean dos = Reglas.enPie(todos), david = Hermano.de(j) == Hermano.CAMPANERO;
        if (jefe.fase() == 1) {
            if (!puestos) return;
            int mio = j.getX() > (nudo(1).getX() + nudo(-1).getX()) / 2 ? 1 : -1;
            boolean juntos = dos && todos.stream().allMatch(x -> (x.getX() - (nudo(1).getX() + nudo(-1).getX()) / 2) * mio > 0);
            if (!dos) que = "solo";
            else if (viento >= CALMA && mio == lado && !juntos) que = "guardia";
            else if (juntos) que = "repartirse";
            else if (nudo(mio).rajado() >= 1) que = "espera";
            else if (nudo(-mio).rajado() >= 1) que = "corre";
            else if (enRafaga()) que = nudo(mio).cubierto(j) ? "hielo" : "ahora";
            else que = "alas";
        } else if (jefe.fase() == 3) {
            subiendo(c, j, todos);
            return;
        } else if (jefe.fase() == 4) que = deManos(j, dos);
        else switch (ronda) {
            case DUDA -> que = !dos ? "solo.caras" : david ? "llora" : "rie";
            case ABIERTA -> que = "abierta";
            case ENFADO -> que = "enfado";
            default -> { }
        }
        if (que != null) pista(j, "caido." + que);
    }

    // --- Que no quede nada ----------------------------------------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        golpes.clear();
        subida.quitar(c);
        if (c.aPelo()) {
            c.aPelo(false);
            c.luz(null);
        }
        if (dentro != null) dentro.discard();
        // también el que saliera tarde, cuando ya no hay de quién ser copia
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Caido && e != jefe) e.discard();
    }

    /** Espera en medio: a la mitad, con la cara que calla; al final, con las manos abiertas. */
    @Override
    protected void rendido(Circulo c, List<ServerPlayer> todos) {
        if (rendida) return;
        rendida = true;
        golpes.clear();
        for (Caido x : copias) if (x != null) x.ser(Papel.NADA, 180);
        if (jefe.fase() == 4) {
            for (int i = 0; i < 2; i++) {
                Caido x = i == 0 ? jefe : copias[0];
                if (x == null) continue;
                Vec3 p = en(c, i == 0 ? 2 : -2.4, 0, -6);
                x.ser(Papel.MANO, 180);
                x.delatar();
                x.teleportTo(p.x, p.y, p.z);
            }
            return;
        }
        jefe.ser(Papel.CARA, 180);
        jefe.gesto(Caido.CALLA);
        jefe.delatar();
        Vec3 p = en(c, 0, 0, -6);
        jefe.teleportTo(p.x, p.y, p.z);
        Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, p, 2);
        tarda = 40;
        pasar(Ronda.NADA);
    }

    @Override
    public void acabar(Circulo c) {
        andamio.quitar(c);
        limpiar(c);
    }

    @Override public void palanca(Circulo c, BlockPos p) { subida.palanca(c, p); }
    @Override public void flecha(Circulo c, BlockPos p) { subida.flecha(c, p); }
    @Override public void campana(Circulo c, BlockPos p) { subida.campana(c, p); }

    @Override
    protected Escena escena(Circulo c, Caido jefe) {
        enEscena = true;
        if (jefe.fase() == 4) return EscenasCaido.laMano(c, jefe, copias[0], dentro, subida);
        return EscenasCaido.ultimaAla(c, jefe, andamio);
    }
}
