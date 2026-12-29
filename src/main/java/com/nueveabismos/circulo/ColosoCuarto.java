package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.Calderilla;
import com.nueveabismos.entidad.Coloso;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java coloso»: el jefe del cuarto círculo.
 * Fase 1: a golpes se le cae la costra, y sus Acuñados corren a devolvérsela; uno pega y el otro les corta el camino. Fase 2: bucea de una pesa a otra; David lo
 * clava con la campanada y Daniel le suelta la pesa encima. Fase 3: le hace una oferta a uno, que es el único que la ve; mientras tiene la mano tendida, el otro
 * puede hacerle daño de verdad. Aceptarla no sirve de nada.
 */
final class ColosoCuarto extends JefesPrimero.Pelea<Coloso> {
    static final String PRESENTACION = "cuarto.coloso", OFERTA = "cuarto.oferta", ACEPTADA = "aceptada";
    static final int DESNUDO = 190, APLASTADO = 210, OFRECE = 210;
    /** Partes de su vida: lo que le quita la pesa, lo que gana si aceptan, y lo que hay que quitarle para que retire la mano. */
    static final float PESA = 0.05F, RIE = 0.05F, DISGUSTO = 0.035F;
    static final String[] PALANCAS = {"techo_uno", "techo_dos", "techo_tres", "techo_cuatro"};
    /** Debajo de cada pesa, desde el centro de la sala. */
    static final double[][] PUESTOS = {{8, -6}, {-8, -6}, {8, 9}, {-8, 9}};
    static final double CENTRO = 7;
    private static final float[] CAMBIOS = {0.7F, 0.42F};
    private static final int CADA_ACUNADO = 110, ESTANCIA = 340, SUBE = 240, CADA_OFERTA = 300;
    private static final int CAE_PESA = 20, CAE_LINGOTE = 34;
    private static final float COLGADA = 13, RADIO_PESA = 3.2F;
    /** A qué distancia de su centro le entregan las monedas. */
    private static final double ENTREGA = 5.2;

    private static final class Pesa {
        final List<Display> trozos = new ArrayList<>();
        /** Ticks que lleva cayendo, o -1 si está colgada; y los que le faltan para volver a subir. */
        int cae = -1, vuelve;
        boolean lista() { return cae < 0 && vuelve == 0; }
    }

    private record Lingote(Display d, Vec3 p, int cuando) {}

    private final List<Lingote> lingotes = new ArrayList<>();
    private final Pesa[] pesas = new Pesa[4];
    private int acunado = 60, puesto = -1, estancia, enEscena;
    private boolean falladas;
    private final EscenasColoso.Andamio andamio = new EscenasColoso.Andamio();

    ColosoCuarto() { super(Coloso.class); }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.17F; }

    private static Vec3 local(Circulo c, double x, double y, double z) { return c.en("tesoro", x, y, z); }
    private static Vec3 suelto(Circulo c, Vec3 p) { return p.subtract(Vec3.atLowerCornerOf(c.origen())); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Coloso j = jefe;
        c.cita(Cita.en(new Plato(c, "tesoro", 0, -14).p(0, 0, 0), () -> EscenasColoso.entrada(c, j), () -> {}).sinAviso());
    }

    /** Hasta que cuelguen las pesas, no hay de qué tirar. */
    @Override public void empezar(Circulo c, List<String> datos) { for (int i = 0; i < 4; i++) c.tirada(palanca(c, i), true); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        andamio.quitar(c);
        if (enEscena > 0) {
            // han fallado un botón y se vuelve a pelear
            enEscena = 0;
            c.recoger();
            if (jefe != null) {
                jefe.setNoAi(false);
                Vec3 p = local(c, 0, 0, CENTRO);
                jefe.setPos(p);
            }
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        lingotes(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        if (jefe.gastarTos()) for (ServerPlayer j : todos) if (!Caidos.caido(j)) lingote(c, Reglas.Desprendimiento.claro(c, j.position()));
        pesas(c, todos);
        if (jefe.accion() == Accion.CAMBIAR) {
            if (jefe.tiempoAccion() <= 2) {
                retirar(c);
                if (jefe.fase() == 3) descolgar(c);
            }
            jefe.gastarSueltas();
            oferta = 80;
            estancia = 0;
            puesto = -1;
            return;
        }
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            retirar(c);
            jefe.abrir(20);
            for (ServerPlayer j : todos) if (reloj % 10 == 0) pista(j, "coloso.abierto");
            return;
        }
        soltar(c, todos);
        acunados(c, todos);
        switch (jefe.fase()) {
            case 1 -> { }
            case 2 -> bajoLasPesas(c, todos);
            default -> tratos(c, todos);
        }
        if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    // --- Lo que cae del techo -------------------------------------------------------------------------------

    private static Display bloque(Circulo c, Vec3 p, Block b, float ancho, float alto, float sobre) {
        return c.utileria(Atrezo.bloque(c.mundo(), p, b.defaultBlockState(), new Vector3f(-ancho / 2, sobre, -ancho / 2), new Vector3f(ancho, alto, ancho)));
    }

    private void lingote(Circulo c, Vec3 p) {
        if (p == null) return;
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, p, 0, 2.2F, CAE_LINGOTE);
        lingotes.add(new Lingote(bloque(c, p, Blocks.GOLD_BLOCK, 1.1F, 0.7F, 18), p, reloj + CAE_LINGOTE));
    }

    private void lingotes(Circulo c) {
        for (Lingote l : List.copyOf(lingotes)) {
            // se crea quieto en lo alto, y un instante después ya cae
            if (l.cuando - reloj == CAE_LINGOTE - 2) Atrezo.mover(l.d, new Vector3f(-0.55F, 0, -0.55F), new Quaternionf(), new Vector3f(1.1F, 0.7F, 1.1F), CAE_LINGOTE - 3);
            if (l.cuando > reloj) continue;
            Reglas.Desprendimiento.golpear(c, l.p);
            Reglas.sonar(c, l.p, SoundEvents.CHAIN_FALL, 1.4F, 0.7F);
            l.d.discard();
            lingotes.remove(l);
        }
    }

    // --- 1. Las monedas ------------------------------------------------------------------------------------------

    /** Lo que se le cae sale despedido lejos de quien le pega: recogerlo es cosa del otro. */
    private void soltar(Circulo c, List<ServerPlayer> todos) {
        int n = jefe.gastarSueltas();
        for (int i = 0; i < n; i++) {
            Vec3 v = jefe.ultimo() == null ? new Vec3(0, 0, -1) : jefe.ultimo().position().subtract(jefe.position()).multiply(1, 0, 1).normalize();
            double a = Math.atan2(v.z, v.x) + (c.azar().nextBoolean() ? 1 : -1) * (1.1 + c.azar().nextDouble() * 0.9), d = 9 + c.azar().nextDouble() * 3;
            Vec3 p = Reglas.Desprendimiento.claro(c, jefe.position().add(Math.cos(a) * d, 0, Math.sin(a) * d));
            Calderilla.soltar(c.mundo(), p.add(0, 0.6, 0), 1);
        }
        if (jefe.gastarPelado()) {
            jefe.desnudar(DESNUDO);
            if (oferta < 60) oferta = 60;
        }
    }

    private int cuantos() { return jefe.fase() == 1 ? 3 : 2; }

    private void acunados(Circulo c, List<ServerPlayer> todos) {
        List<Acunado> l = c.enemigos().stream().filter(e -> e instanceof Acunado && e.isAlive()).map(e -> (Acunado) e).toList();
        if (l.size() < cuantos() && Reglas.enPie(todos) && --acunado <= 0) {
            acunado = Math.round(CADA_ACUNADO * jefe.dificultad().espera);
            double a = c.azar().nextDouble() * Math.PI * 2;
            c.refuerzo(Registros.ACUNADO.get(), suelto(c, Reglas.Desprendimiento.claro(c, local(c, Math.cos(a) * 17, 0, Math.sin(a) * 17))));
        }
        boolean cobra = jefe.fase() != 2 && !jefe.abierto() && jefe.costra() < (jefe.fase() == 1 ? Coloso.COSTRA_MAXIMA : 4) && jefe.accion() != Accion.CONJURAR;
        for (Acunado x : l) {
            if (!cobra || x.fortuna() == 0) {
                x.pujar(null);
                continue;
            }
            Vec3 v = x.position().subtract(jefe.position()).multiply(1, 0, 1);
            x.pujar(jefe.position().add(v.normalize().scale(ENTREGA - 1.4)));
            if (v.length() > ENTREGA || x.accion() != Accion.NINGUNA) continue;
            Efecto.sobre(x, Efecto.Clase.ESCUPIDO, Efecto.hacia(x.position(), jefe.position()), 1, 0);
            jefe.cobrar(x.vaciar());
            x.pujar(null);
        }
    }

    // --- 2. Las pesas ------------------------------------------------------------------------------------------------

    private void colgar(Circulo c) {
        for (int i = 0; i < 4; i++) {
            Pesa p = pesas[i] = new Pesa();
            Vec3 o = local(c, PUESTOS[i][0], 0, PUESTOS[i][1]);
            p.trozos.add(bloque(c, o, Blocks.GOLD_BLOCK, 3.6F, 1.6F, COLGADA));
            p.trozos.add(bloque(c, o, Registros.ORONEGRO.get(), 2.6F, 1.2F, COLGADA + 1.6F));
            p.trozos.add(bloque(c, o, Blocks.CHAIN, 1.6F, 9, COLGADA + 2.8F));
            c.tirada(palanca(c, i), false);
            Reglas.sonar(c, o, SoundEvents.CHAIN_PLACE, 2, 0.5F);
        }
    }

    private static BlockPos palanca(Circulo c, int i) { return c.obra().palancas.get(PALANCAS[i]); }

    private static final float[][] FORMAS = {{3.6F, 1.6F, 0}, {2.6F, 1.2F, 1.6F}, {1.6F, 9, 2.8F}};

    private static void mover(Pesa p, float alto, int ticks) {
        for (int k = 0; k < p.trozos.size(); k++) {
            float[] f = FORMAS[k];
            Atrezo.mover(p.trozos.get(k), new Vector3f(-f[0] / 2, alto + f[2], -f[0] / 2), new Quaternionf(), new Vector3f(f[0], f[1], f[0]), ticks);
        }
    }

    private void pesas(Circulo c, List<ServerPlayer> todos) {
        for (int i = 0; i < 4; i++) {
            Pesa p = pesas[i];
            if (p == null) continue;
            if (p.cae >= 0) {
                p.cae++;
                if (p.cae == 6) mover(p, 0, CAE_PESA - 6);
                if (p.cae >= CAE_PESA) aterrizar(c, i, todos);
            } else if (p.vuelve > 0 && --p.vuelve == 40) {
                mover(p, COLGADA, 38);
                Reglas.sonar(c, local(c, PUESTOS[i][0], 0, PUESTOS[i][1]), SoundEvents.CHAIN_PLACE, 2, 0.6F);
            } else if (p.vuelve == 0 && p.cae == -1 && !Combate.tirable(c.mundo().getBlockState(palanca(c, i).offset(c.origen())))) c.tirada(palanca(c, i), false);
        }
    }

    @Override
    public void palanca(Circulo c, BlockPos b) {
        for (int i = 0; i < 4; i++) {
            Pesa p = pesas[i];
            if (p == null || !p.lista() || !b.equals(palanca(c, i))) continue;
            c.tirada(b, true);
            p.cae = 0;
            // que no se suelte mientras le viene encima
            if (i == puesto && jefe != null && jefe.clavado()) jefe.clavar(CAE_PESA + 10);
            mover(p, COLGADA - 1.2F, 5);
            Vec3 o = local(c, PUESTOS[i][0], 0, PUESTOS[i][1]);
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, o, 0, RADIO_PESA, CAE_PESA);
            Reglas.sonar(c, o, SoundEvents.CHAIN_BREAK, 2.4F, 0.4F);
            // si nada lo sujeta, la ve venir
            if (i == puesto && jefe != null && !jefe.clavado() && !jefe.abierto() && jefe.libre()) {
                jefe.iniciar(Accion.NINGUNA);
                irse(c, i);
                falladas = true;
            }
        }
    }

    /** La palanca de encima, cuando ya está clavado. */
    @Override public BlockPos pide(Circulo c) { return puesto >= 0 && pesas[puesto] != null && pesas[puesto].lista() && jefe.clavado() ? palanca(c, puesto) : null; }

    private void aterrizar(Circulo c, int i, List<ServerPlayer> todos) {
        Pesa p = pesas[i];
        p.cae = -1;
        p.vuelve = SUBE;
        Vec3 o = local(c, PUESTOS[i][0], 0, PUESTOS[i][1]);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, o, 2.6F);
        Reglas.sonar(c, o, SoundEvents.ANVIL_LAND, 3, 0.4F);
        Reglas.sonar(c, o, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.6F);
        boolean lleno = i == puesto && jefe.clavado() && !jefe.buceando();
        if (lleno) {
            // se queda encima de él un momento, y vuelve a subir
            mover(p, 5.4F, 1);
            p.vuelve = 70;
            ServerPlayer j = todos.stream().filter(x -> Hermano.de(x) == Hermano.SEPULTURERO).findFirst().orElse(todos.isEmpty() ? null : todos.get(0));
            jefe.setHealth(jefe.getHealth() - jefe.getMaxHealth() * PESA);
            if (j != null) jefe.setLastHurtByPlayer(j);
            jefe.desnudar(APLASTADO);
            Efecto.sobre(jefe, Efecto.Clase.REVENTON, 4);
            Reglas.sonar(c, o, SoundEvents.WARDEN_DEATH, 2, 0.5F);
            falladas = false;
            estancia = ESTANCIA;
            return;
        }
        for (ServerPlayer j : todos)
            if (!Caidos.caido(j) && !Combate.esquivando(j) && j.position().subtract(o).horizontalDistance() < RADIO_PESA) j.hurt(j.damageSources().generic(), 7 * jefe.dificultad().dano);
    }

    private void bajoLasPesas(Circulo c, List<ServerPlayer> todos) {
        if (pesas[0] == null) colgar(c);
        if (puesto >= 0 && jefe.clavado() && pesas[puesto].lista() && reloj % 8 == 0) c.destello(palanca(c, puesto));
        if (jefe.clavado() || jefe.abierto() || jefe.accion() != Accion.NINGUNA || !Reglas.enPie(todos)) return;
        if (--estancia <= 0) irse(c, puesto);
    }

    /** A otra pesa que esté colgada. */
    private void irse(Circulo c, int menos) {
        List<Integer> l = new ArrayList<>();
        for (int i = 0; i < 4; i++) if (i != menos && pesas[i] != null && pesas[i].lista()) l.add(i);
        if (l.isEmpty()) return;
        // la primera, siempre la misma: la que se ve al entrar
        int i = menos < 0 ? l.get(0) : l.get(c.azar().nextInt(l.size()));
        if (!jefe.bucear(local(c, PUESTOS[i][0], 0, PUESTOS[i][1]))) return;
        puesto = i;
        estancia = Math.round(ESTANCIA * jefe.dificultad().espera);
    }

    private void descolgar(Circulo c) {
        for (int i = 0; i < 4; i++) {
            if (pesas[i] == null) continue;
            pesas[i].trozos.forEach(Entity::discard);
            pesas[i] = null;
            // sin pesa, no hay de qué tirar
            c.tirada(palanca(c, i), true);
        }
        puesto = -1;
    }

    // --- 3. La oferta --------------------------------------------------------------------------------------------------

    private int oferta = 80, turno;
    private UUID tentado;
    private boolean enCentro;
    private boolean avisados;

    private void tratos(Circulo c, List<ServerPlayer> todos) {
        jefe.tope(4);
        if (!enCentro) {
            Vec3 p = local(c, 0, 0, CENTRO);
            if (jefe.position().distanceTo(p) < 1) enCentro = true;
            else if (jefe.accion() == Accion.NINGUNA && !jefe.bucear(p)) jefe.setPos(p);
            return;
        }
        if (tentado != null) {
            tentar(c, todos);
            return;
        }
        if (jefe.abierto() || !Reglas.enPie(todos) || --oferta > 0) return;
        ServerPlayer j = todos.stream().filter(x -> Hermano.de(x) == (turno % 2 == 0 ? Hermano.CAMPANERO : Hermano.SEPULTURERO)).findFirst().orElse(todos.get(turno % 2));
        if (!jefe.ofrecer(j)) return;
        tentado = j.getUUID();
        // desde donde esté: la oferta le llega igual
        c.dar(Hermano.de(j), new Faena(jefe.position(), 60, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.coloso." + oferta(c, Hermano.de(j))), true, x -> aceptar(c, x)));
    }

    /** Primero, su hermano; luego, lo que empeñó; y al final, irse. */
    private String oferta(Circulo c, Hermano h) {
        String que = c.progreso().decision(Memoria.clave(EscenasCuarto.EMPENO, h));
        return switch (turno / 2 % 3) { case 0 -> "libre"; case 1 -> que == null ? "volver" : que; default -> "volver"; };
    }

    private void tentar(Circulo c, List<ServerPlayer> todos) {
        if (!Reglas.enPie(todos) || !jefe.ofreciendo() || todos.stream().noneMatch(j -> j.getUUID().equals(tentado))) {
            retirar(c);
            return;
        }
        if (jefe.disgusto() >= DISGUSTO) {
            retirar(c);
            jefe.desnudar(DESNUDO);
            Reglas.sonar(c, jefe.position(), SoundEvents.WARDEN_HURT, 2, 0.6F);
            return;
        }
        if (jefe.tiempoAccion() < OFRECE) return;
        // no le gusta que lo hagan esperar
        retirar(c);
        jefe.iniciar(Accion.ATAQUE_IMPARABLE);
    }

    private void aceptar(Circulo c, ServerPlayer j) {
        if (tentado == null || !j.getUUID().equals(tentado) || !jefe.ofreciendo()) return;
        c.progreso().anotar(Map.of(Memoria.clave(OFERTA, Hermano.de(j)), ACEPTADA), 0, null);
        avisados = true;
        retirar(c);
        jefe.heal(jefe.getMaxHealth() * RIE);
        Efecto.sobre(jefe, Efecto.Clase.LUZ, 40);
        List<ServerPlayer> todos = c.hermanos();
        for (ServerPlayer x : todos) {
            Reglas.sonar(c, x.position(), SoundEvents.WITCH_CELEBRATE, 2, 0.4F);
            pista(x, x == j ? "coloso.engano" : "coloso.engano.otro");
        }
        callado = reloj + 70;
        jefe.iniciar(Accion.ATAQUE_IMPARABLE);
    }

    private int callado;

    private void retirar(Circulo c) {
        if (tentado == null) return;
        tentado = null;
        for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) c.dar(h, null);
        if (jefe != null) jefe.retirar();
        turno++;
        oferta = Math.round(CADA_OFERTA * (jefe == null ? 1 : jefe.dificultad().espera));
    }

    // --- Lo que se dice --------------------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        if (reloj < callado) return;
        String que = null;
        if (jefe.abierto()) que = "abierto";
        else if (jefe.accion() == Accion.CARGA) que = "ola";
        else if (jefe.fase() == 2) {
            boolean david = Hermano.de(j) == Hermano.CAMPANERO;
            if (jefe.buceando() || puesto < 0) que = falladas ? "escapa" : "bucea";
            else if (jefe.clavado()) que = david ? "clavado" : "palanca";
            else que = david ? "campana" : "campana.otro";
        } else if (tentado != null) {
            if (!j.getUUID().equals(tentado)) que = "oferta";
            else if (avisados) que = "tentado";
        } else if (jefe.costra() > 0) {
            boolean corren = c.enemigos().stream().anyMatch(e -> e instanceof Acunado a && a.fortuna() > 0);
            que = corren ? "corren" : j == jefe.ultimo() || jefe.costra() == Coloso.COSTRA_MAXIMA ? "pega" : "corta";
        }
        if (que == null) return;
        if (que.equals("campana") || que.equals("palanca")) Reglas.decir(j, "regla.coloso." + que, Component.keybind("key.nueveabismos.especial"));
        else pista(j, "coloso." + que);
    }

    // --- Que no quede nada -------------------------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        retirar(c);
        descolgar(c);
        lingotes.forEach(l -> l.d.discard());
        lingotes.clear();
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Acunado) e.discard();
        c.mundo().getEntitiesOfClass(Calderilla.class, new net.minecraft.world.phys.AABB(local(c, 0, 0, 0), local(c, 0, 0, 0)).inflate(40)).forEach(Entity::discard);
    }

    @Override protected void rendido(Circulo c, List<ServerPlayer> todos) { limpiar(c); }

    @Override
    public void acabar(Circulo c) {
        andamio.quitar(c);
        limpiar(c);
    }

    @Override
    protected Escena escena(Circulo c, Coloso jefe) {
        enEscena = 1;
        return EscenasColoso.fin(c, jefe, andamio);
    }

    // para las pruebas
    int puesto() { return puesto; }
    UUID tentado() { return tentado; }
}
