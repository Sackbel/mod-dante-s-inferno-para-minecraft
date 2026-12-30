package com.nueveabismos.escena;

import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.escena.Escena.Final;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Gesto;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Modo;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Progreso;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Una escena en curso, en el servidor: qué paso toca, qué ha hecho cada uno y si se ha acertado. */
public final class Marcha implements Memoria {
    /** Ticks sin noticias de un cliente a partir de los que se le espera, y cada cuánto las manda. */
    public static final int SILENCIO = 40, LATIDO = 4;
    /** Con menos silencio aún puede ser un tirón: mientras tanto no se le da por fallado. */
    public static final int DUDA = 10;
    /** Diferencia entre los dos al pulsar a la vez, y tiempo de más para el retraso de la red. */
    public static final int MARGEN = 12;
    /** Lo que se le deja a uno solo antes de frenarlo, y cada cuánto. */
    private static final int SOLO = 14, PACIENCIA = 90;
    private static final int HOLGURA = 3, RETRASO_MAXIMO = 20;
    /** Lo que se ve el fallo antes de volver a la pelea y la elección antes de seguir. */
    public static final int VER_FALLO = 16, VER_ELECCION = 36, VER_ACUERDO = 16;
    public static final int MANTENER_SALTAR = 20;
    /** Daño de un fallo en la dificultad normal. Ni en Abismo mata a quien tiene toda la vida. */
    public static final float DANO_FALLO = 6;
    private static final double RADIO_QUIETOS = 96;

    private static final class Lado {
        final ServerPlayer j;
        int latido, cuenta, pulsado, voto, saltando;
        boolean abajo, hecho;

        Lado(ServerPlayer j) { this.j = j; }

        /** Ticks que tarda en llegarle algo y volver. */
        int red() { return Mth.clamp(Mth.ceil(j.connection.latency() / 50F), 0, RETRASO_MAXIMO); }

        void limpiar() {
            cuenta = saltando = 0;
            pulsado = voto = -1;
            abajo = hecho = false;
        }
    }

    private record Fin(ServerPlayer j, int tick) {}

    public final Escena escena;
    public final ServerLevel mundo;
    private final Map<Hermano, Lado> lados = new EnumMap<>(Hermano.class);
    private final Dificultad dificultad;
    private final Progreso progreso;
    private final Consumer<Final> alAcabar;
    private final Map<String, String> nuevas = new HashMap<>();
    private int vinculo;
    private final List<EnemigoAbismo> quietos = new ArrayList<>();
    private final List<Fin> gestos = new ArrayList<>();
    /** No se repite de una escena a otra: así nunca vale una pulsación atrasada. */
    private static int numero;
    /** Ticks que lleva uno solo manteniendo, y los que faltan para volver a reñirle. */
    private int solo, paciencia;
    private int indice, punto, t, reloj, cierre = -1;
    private boolean pausada, fallando, terminada;

    Marcha(Escena escena, int desde, ServerPlayer sepulturero, ServerPlayer campanero, Progreso progreso, Dificultad dificultad, Consumer<Final> alAcabar) {
        this.escena = escena;
        this.mundo = sepulturero.serverLevel();
        this.progreso = progreso;
        this.dificultad = dificultad;
        this.alAcabar = alAcabar;
        lados.put(Hermano.SEPULTURERO, new Lado(sepulturero));
        lados.put(Hermano.CAMPANERO, new Lado(campanero));
        indice = desde - 1;
        punto = desde;
    }

    void empezar() {
        for (Lado l : lados.values()) {
            Combate.detener(l.j);
            l.j.setDeltaMovement(Vec3.ZERO);
            l.j.hurtMarked = true;
        }
        var zona = lados.get(Hermano.SEPULTURERO).j.getBoundingBox().minmax(lados.get(Hermano.CAMPANERO).j.getBoundingBox()).inflate(RADIO_QUIETOS);
        mundo.getEntitiesOfClass(Piedra.class, zona).forEach(Piedra::discard);
        for (EnemigoAbismo e : mundo.getEntitiesOfClass(EnemigoAbismo.class, zona, EnemigoAbismo::isAlive)) {
            if (e.isNoAi()) continue;
            e.calmar();
            e.setNoAi(true);
            quietos.add(e);
        }
        siguiente();
    }

    // --- Para quien escribe las escenas -------------------------------------------------------

    public ServerPlayer jugador(Hermano h) { return lados.get(h).j; }
    public int indice() { return indice; }
    public int numero() { return numero; }
    public boolean pausada() { return pausada; }

    /** Pone a un hermano en su sitio, mirando a un punto. */
    public void colocar(Hermano h, Vec3 donde, Vec3 mira) {
        ServerPlayer j = jugador(h);
        float giro = (float) (Mth.atan2(mira.z - donde.z, mira.x - donde.x) * Mth.RAD_TO_DEG) - 90;
        j.teleportTo(mundo, donde.x, donde.y, donde.z, giro, 0);
        j.setYBodyRot(giro);
        j.setYHeadRot(giro);
        j.resetFallDistance();
    }

    /** Un golpe que forma parte de la historia: duele, pero nunca acaba con nadie. */
    public void herir(Hermano h, float dano) {
        float d = Math.min(dano * dificultad.dano, jugador(h).getHealth() - 2);
        if (d > 0) Escenas.castigar(jugador(h), d);
    }

    /** Hace el movimiento sin golpear a nadie. */
    public void representar(Hermano h, Movimiento m) {
        gestos.removeIf(f -> f.j == jugador(h));
        Combate.representar(jugador(h), m);
        gestos.add(new Fin(jugador(h), reloj + m.duracion));
    }

    @Override
    public String decision(String id) { return nuevas.containsKey(id) ? nuevas.get(id) : progreso.decision(id); }

    @Override
    public int vinculo() { return Math.clamp(progreso.vinculo() + vinculo, 0, 100); }

    // --- Avance ----------------------------------------------------------------------------

    private void siguiente() {
        do indice++; while (indice < escena.pasos().size() && sobra(escena.pasos().get(indice)));
        if (indice >= escena.pasos().size()) {
            acabar(Final.COMPLETA);
            return;
        }
        paso().alEmpezar.accept(this);
        if (!terminada) presentar();
    }

    /** No toca, o ya se decidió otra vez que se vio: las decisiones no se repiten. */
    private boolean sobra(Paso p) { return !p.cuando.test(this) || p.pregunta != null && decidida(p.pregunta); }

    private boolean decidida(Paso.Pregunta q) {
        return q.modo() == Modo.ACUERDO || q.modo() == Modo.TURNO ? decision(q.id()) != null
                : q.dudas().keySet().stream().allMatch(h -> decision(q.id(), h) != null);
    }

    private Paso paso() { return escena.pasos().get(indice); }

    private void presentar() {
        numero++;
        t = 0;
        cierre = -1;
        solo = paciencia = 0;
        lados.values().forEach(Lado::limpiar);
        for (Hermano h : lados.keySet()) enviar(h, cuadro(h));
    }

    private void enviar(Hermano h, CustomPacketPayload p) { Paquetes.enviar(jugador(h), p); }

    /** Solo lleva lo que esa pantalla puede saber. */
    public PaquetesEscena.Cuadro cuadro(Hermano h) {
        Paso p = paso();
        List<PaquetesEscena.Tecla> teclas = new ArrayList<>();
        p.mandos.forEach((quien, m) -> teclas.add(new PaquetesEscena.Tecla(quien, quien == h, m.boton(), m.gesto(), meta(m), p.cruzado && quien == h)));
        Optional<PaquetesEscena.Duda> duda = Optional.empty();
        if (p.pregunta != null && p.pregunta.dudas().containsKey(h)) {
            Paso.Duda d = p.pregunta.dudas().get(h);
            duda = Optional.of(new PaquetesEscena.Duda(p.pregunta.modo(), d.pregunta(), d.opciones().stream().map(Opcion::texto).toList()));
        }
        return new PaquetesEscena.Cuadro(numero, ventana(), p.vistas.getOrDefault(h, Vista.VACIA), p.aparece, p.desvanece, saltable(), p.juntos, teclas, duda);
    }

    private boolean saltable() { return paso().esToma() && (progreso.vista(escena.id()) || indice < Escenas.vistoHasta(escena.id())); }

    /** Tiempo para responder, según la dificultad; 0 si no hay límite. */
    public int ventana() {
        Paso p = paso();
        if (p.libre) return 0;
        if (p.mandos.isEmpty()) return p.ticks;
        int mayor = 0;
        for (Mando m : p.mandos.values()) mayor = Math.max(mayor, switch (m.gesto()) {
            // machacar pide más pulsaciones en el mismo tiempo: acortarlo además lo haría imposible
            case MACHACAR -> p.ticks;
            case MANTENER -> Math.round(p.ticks * dificultad.respuesta) + meta(m);
            case PULSAR -> Math.round(p.ticks * dificultad.respuesta);
        });
        return mayor;
    }

    public int meta(Mando m) { return m.gesto() == Gesto.PULSAR ? 1 : Math.max(1, Math.round(m.cantidad() * dificultad.esfuerzo)); }

    private int margen() { return Math.max(MARGEN, Math.round(MARGEN * dificultad.respuesta)); }

    void tick() {
        reloj++;
        gestos.removeIf(f -> {
            if (reloj < f.tick) return false;
            Combate.representar(f.j, Movimiento.NINGUNO);
            return true;
        });
        if (fallando) {
            if (++t >= VER_FALLO) acabar(Final.FALLADA);
            return;
        }
        boolean calla = lados.values().stream().anyMatch(l -> reloj - l.latido > SILENCIO);
        if (calla != pausada) {
            pausada = calla;
            for (Hermano h : lados.keySet()) enviar(h, new PaquetesEscena.Pausa(calla));
            // nadie pierde por un tirón: el paso empieza otra vez
            if (!calla) presentar();
        }
        if (pausada) return;
        t++;
        Escenas.visto(escena.id(), indice);
        Paso p = paso();
        Consumer<Marcha> ahora = p.momentos.get(t);
        if (ahora != null) ahora.accept(this);
        if (terminada) return;
        if (p.pregunta != null) decidir(p);
        else if (!p.mandos.isEmpty()) botones(p);
        else tomar(p);
    }

    private void tomar(Paso p) {
        if (t >= p.ticks) {
            siguiente();
            return;
        }
        if (!saltable()) return;
        boolean todos = true;
        for (Lado l : lados.values()) {
            l.saltando = l.abajo ? l.saltando + 1 : 0;
            todos &= l.saltando >= MANTENER_SALTAR;
        }
        if (t % 4 == 0) avances();
        if (todos) saltar();
    }

    /** Hasta el próximo botón o decisión. */
    private void saltar() {
        // lo que se mueve o cambia de sitio debe quedar como si se hubiera visto
        paso().momentos.forEach((cuando, c) -> { if (cuando > t) c.accept(this); });
        while (indice + 1 < escena.pasos().size() && escena.pasos().get(indice + 1).esToma()) {
            indice++;
            if (paso().cuando.test(this)) {
                paso().alEmpezar.accept(this);
                paso().momentos.values().forEach(c -> c.accept(this));
            }
            if (terminada) return;
        }
        siguiente();
    }

    // --- Botones ---------------------------------------------------------------------------

    void latido(ServerPlayer j) { for (Lado l : lados.values()) if (l.j == j) l.latido = reloj; }

    void pulsar(ServerPlayer j, int numero, Boton b, boolean abajo) {
        Hermano h = Hermano.de(j);
        Lado l = lados.get(h);
        if (l == null || l.j != j || numero != Marcha.numero || pausada || fallando) return;
        l.latido = reloj;
        Paso p = paso();
        if (p.esToma()) {
            if (b == Boton.ACCION) l.abajo = abajo;
            return;
        }
        Mando m = p.mandos.get(h);
        if (m == null || l.hecho || !p.libre && t > ventana() + HOLGURA + l.red()) return;
        if (m.boton() != b) {
            if (p.cruzado && abajo) fallar();
            return;
        }
        if (abajo && l.abajo) return;
        l.abajo = abajo;
        if (m.gesto() == Gesto.MANTENER) {
            if (!abajo) l.cuenta = 0;
        } else if (abajo) {
            // cuándo lo pulsó de verdad, sin el viaje por la red
            if (l.pulsado < 0) l.pulsado = Math.max(0, t - l.red());
            l.hecho = ++l.cuenta >= meta(m);
        }
        avances();
    }

    private void botones(Paso p) {
        boolean todos = true, alguno = false;
        boolean sujetan = !p.juntos || lados.values().stream().allMatch(l -> l.abajo);
        for (var e : p.mandos.entrySet()) {
            Lado l = lados.get(e.getKey());
            if (e.getValue().gesto() == Gesto.MANTENER && l.abajo && sujetan && !l.hecho) l.hecho = ++l.cuenta >= meta(e.getValue());
            todos &= l.hecho;
            alguno |= l.hecho;
        }
        if (t % 4 == 0) avances();
        if (p.alIntentarSolo != null) intentarSolo(p);
        if (p.carrera != null && alguno) {
            // al que va por detrás en la red se le espera un poco: puede que haya pulsado antes
            int primero = lados.values().stream().filter(l -> l.pulsado >= 0).mapToInt(l -> l.pulsado).min().orElse(t);
            if (!todos && t < primero + MARGEN) return;
            Lado a = lados.get(Hermano.SEPULTURERO), b = lados.get(Hermano.CAMPANERO);
            nuevas.put(p.carrera, (b.pulsado < 0 || a.pulsado >= 0 && a.pulsado < b.pulsado ? Hermano.SEPULTURERO : Hermano.CAMPANERO).name().toLowerCase(java.util.Locale.ROOT));
            acertar();
            return;
        }
        boolean casados = p.juntos && p.mandos.values().iterator().next().gesto() == Gesto.PULSAR && !p.libre;
        if (todos) {
            Lado a = lados.get(Hermano.SEPULTURERO), b = lados.get(Hermano.CAMPANERO);
            if (casados && Math.abs(a.pulsado - b.pulsado) > margen()) fallar();
            else acertar();
            return;
        }
        if (p.libre) return;
        for (Hermano h : p.mandos.keySet()) {
            Lado l = lados.get(h);
            if (l.hecho || reloj - l.latido > DUDA) continue;
            int limite = ventana();
            if (casados && alguno) limite = Math.min(limite, otro(h).pulsado + margen());
            if (t > limite + HOLGURA + l.red()) {
                fallar();
                return;
            }
        }
    }

    private void intentarSolo(Paso p) {
        Lado a = lados.get(Hermano.SEPULTURERO), b = lados.get(Hermano.CAMPANERO);
        if (paciencia > 0) paciencia--;
        solo = a.abajo != b.abajo ? solo + 1 : 0;
        if (solo < SOLO || paciencia > 0) return;
        paciencia = PACIENCIA;
        p.alIntentarSolo.accept(this, a.abajo ? Hermano.SEPULTURERO : Hermano.CAMPANERO);
    }

    private Lado otro(Hermano h) { return lados.get(h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO); }

    private void avances() {
        Paso p = paso();
        for (Hermano h : lados.keySet()) enviar(h, new PaquetesEscena.Avance(numero, parte(p, h, lados.get(h)), parte(p, h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO, otro(h))));
    }

    private float parte(Paso p, Hermano h, Lado l) {
        if (p.esToma()) return Math.min(1, l.saltando / (float) MANTENER_SALTAR);
        Mando m = p.mandos.get(h);
        return m == null ? 0 : l.hecho ? 1 : Math.min(1, l.cuenta / (float) meta(m));
    }

    private void acertar() {
        avances();
        for (Hermano h : lados.keySet()) enviar(h, new PaquetesEscena.Resultado(numero, true));
        punto = indice + 1;
        siguiente();
    }

    private void fallar() {
        fallando = true;
        t = 0;
        for (Hermano h : lados.keySet()) enviar(h, new PaquetesEscena.Resultado(numero, false));
        for (Lado l : lados.values()) Escenas.castigar(l.j, DANO_FALLO * dificultad.dano);
    }

    // --- Decisiones ------------------------------------------------------------------------

    void votar(ServerPlayer j, int numero, int opcion) {
        Hermano h = Hermano.de(j);
        Lado l = lados.get(h);
        if (l == null || l.j != j || numero != Marcha.numero || pausada || fallando || cierre >= 0) return;
        l.latido = reloj;
        Paso p = paso();
        if (p.pregunta == null || !p.pregunta.dudas().containsKey(h) || opcion < 0 || opcion >= p.pregunta.dudas().get(h).opciones().size()) return;
        // solo en un acuerdo se puede cambiar de idea, mientras no coincidan
        if (l.voto >= 0 && p.pregunta.modo() != Modo.ACUERDO) return;
        l.voto = opcion;
        votos(false);
    }

    private void votos(boolean revelar) {
        Modo m = paso().pregunta.modo();
        for (Hermano h : lados.keySet()) {
            int suyo = otro(h).voto;
            // de lo secreto solo se dice que ya ha elegido; de lo que se calla, ni eso
            if (m == Modo.CONTAR || m == Modo.A_CIEGAS || m == Modo.TURNO) suyo = PaquetesEscena.Votos.NADA;
            else if (m == Modo.SECRETO && !revelar && suyo >= 0) suyo = PaquetesEscena.Votos.OCULTO;
            enviar(h, new PaquetesEscena.Votos(numero, lados.get(h).voto, suyo, revelar));
        }
    }

    private boolean vota(Paso.Pregunta q, Hermano h) { return q.dudas().containsKey(h) && !q.dudas().get(h).opciones().isEmpty(); }

    private void decidir(Paso p) {
        Paso.Pregunta q = p.pregunta;
        if (cierre >= 0) {
            if (--cierre < 0) siguiente();
            return;
        }
        boolean todos = true;
        for (var e : lados.entrySet()) if (vota(q, e.getKey())) todos &= e.getValue().voto >= 0;
        Lado a = lados.get(Hermano.SEPULTURERO), b = lados.get(Hermano.CAMPANERO);
        boolean tarde = !p.libre && t > p.ticks + HOLGURA + Math.max(a.red(), b.red());
        if (!tarde && (!todos || q.modo() == Modo.ACUERDO && a.voto != b.voto)) return;
        boolean iguales = a.voto >= 0 && a.voto == b.voto;
        switch (q.modo()) {
            case ACUERDO -> {
                nuevas.put(q.id(), iguales ? q.dudas().get(Hermano.SEPULTURERO).opciones().get(a.voto).clave() : q.porDefecto());
                vinculo += iguales ? 3 : -4;
            }
            case TURNO -> lados.forEach((h, l) -> { if (vota(q, h)) nuevas.put(q.id(), elegida(q, h, l)); });
            case SECRETO -> {
                lados.forEach((h, l) -> nuevas.put(Memoria.clave(q.id(), h), elegida(q, h, l)));
                vinculo += p.pesa != null ? p.pesa.applyAsInt(this) : es(q.id(), Hermano.SEPULTURERO, decision(q.id(), Hermano.CAMPANERO)) != p.distintos ? 3 : -4;
            }
            case CONTAR -> lados.forEach((h, l) -> {
                if (!vota(q, h)) return;
                String que = elegida(q, h, l);
                nuevas.put(Memoria.clave(q.id(), h), que);
                vinculo += switch (que) { case Paso.CONFESAR -> 12; case Paso.CONTAR -> 4; case Paso.CALLAR -> -2; case Paso.MENTIR -> -3; default -> 0; };
            });
            case A_CIEGAS -> {
                lados.forEach((h, l) -> { if (vota(q, h)) nuevas.put(Memoria.clave(q.id(), h), elegida(q, h, l)); });
                if (p.pesa != null) vinculo += p.pesa.applyAsInt(this);
            }
        }
        votos(q.modo() != Modo.CONTAR && q.modo() != Modo.A_CIEGAS);
        cierre = q.modo() == Modo.SECRETO || tarde ? VER_ELECCION : VER_ACUERDO;
    }

    private static String elegida(Paso.Pregunta q, Hermano h, Lado l) { return l.voto < 0 ? q.porDefecto() : q.dudas().get(h).opciones().get(l.voto).clave(); }

    // --- Final -----------------------------------------------------------------------------

    /** Por dónde seguir tras un fallo. */
    public int punto() { return punto; }

    void acabar(Final f) {
        if (terminada) return;
        terminada = true;
        Escenas.soltar(this);
        for (EnemigoAbismo e : quietos) if (!e.isRemoved()) e.setNoAi(false);
        for (Fin g : gestos) Combate.representar(g.j, Movimiento.NINGUNO);
        for (Hermano h : lados.keySet()) enviar(h, new PaquetesEscena.Fin());
        // lo decidido se guarda de una vez y para los dos; si alguien se ha ido, no cuenta
        if (f != Final.CORTADA) progreso.anotar(nuevas, vinculo, f == Final.COMPLETA ? escena.id() : null);
        if (f == Final.COMPLETA) for (Lado l : lados.values()) Combate.proteger(l.j, 20);
        alAcabar.accept(f);
    }
}
