package com.nueveabismos.prueba;

import static com.nueveabismos.escena.Paso.Boton.ACCION;
import static com.nueveabismos.escena.Paso.Boton.GOLPE;
import static com.nueveabismos.escena.Paso.Boton.GUARDIA;
import static com.nueveabismos.escena.Paso.Boton.SALTO;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Escena inventada para probar el sistema: una feria con una cabra. No tiene nada que ver con la historia.
 * Las órdenes solo existen si el juego se abre con {@code -Dnueveabismos.pruebas=true}.
 */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class EscenaPrueba {
    private EscenaPrueba() {}

    static Component c(String s) { return Component.literal(s); }

    /** @param o suelo ante los dos; miran hacia +Z */
    static List<Paso> botones(Vec3 o) {
        Plano ancho = Plano.entre(o.add(5, 3, -5), o.add(0, 1.2, 0), o.add(-4, 2, -4), o.add(0, 1.2, 1)), cerca = Plano.fijo(o.add(2.2, 1.7, 2.6), o.add(0, 1.2, 0));
        Vista v = Vista.de(cerca);
        return List.of(
                Paso.toma(70).negro(12, 0).con(
                        Vista.de(ancho).dice(5, 60, c("CABRA"), c("Solo a ti te digo que la noria está oxidada.")),
                        Vista.de(ancho).dice(5, 60, c("CABRA"), c("Solo a ti te digo que el churrero hace trampas con el peso de los churros y de las porras."))),
                Paso.aLaVez(Mando.pulsar(ACCION)).con(Vista.de(ancho)),
                Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(GOLPE)).con(v),
                Paso.individual(Hermano.CAMPANERO, Mando.pulsar(SALTO)).con(v),
                Paso.toma(20).con(v).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO1)),
                Paso.aLaVez(Mando.machacar(ACCION, 16)).con(v),
                Paso.individual(Hermano.CAMPANERO, Mando.pulsar(GUARDIA)).con(v),
                Paso.cadaUno(Mando.pulsar(GUARDIA), Mando.pulsar(GOLPE)).con(v),
                Paso.aLaVez(Mando.mantener(ACCION, 30)).con(Vista.de(ancho)));
    }

    static final Opcion NORIA = new Opcion("noria", c("Subir a la noria")), CHURROS = new Opcion("churros", c("Comer churros"));

    static List<Paso> decisiones(Vec3 o) {
        Vista v = Vista.de(Plano.fijo(o.add(4, 2.5, 4), o.add(0, 1.2, 0)));
        return List.of(
                Paso.acuerdo("prueba.plan", c("¿Qué hacen primero en la feria?"), NORIA, CHURROS).con(v),
                Paso.secreto("prueba.premio", "peluche", c("¿Qué premio quieren?"), new Opcion("peluche", c("El peluche")), new Opcion("globo", c("El globo"))).con(v),
                Paso.contar("prueba.visto", Map.of(Hermano.CAMPANERO, new Duda(c("Has visto a la cabra comerse la entrada."),
                        List.of(new Opcion(Paso.CONTAR, c("Contarlo")), new Opcion(Paso.CALLAR, c("Callarlo")), new Opcion(Paso.MENTIR, c("Decir que fue el viento")))))).con(v),
                Paso.turno("prueba.paga", Hermano.SEPULTURERO, "no", c("¿Pagas la ronda?"), new Opcion("si", c("Sí")), new Opcion("no", c("No"))).con(v),
                Paso.toma(50).con(v.dice(0, 50, c("CABRA"), c("Pues a la noria."))).cuando(m -> m.es("prueba.plan", "noria")),
                Paso.toma(50).con(v.dice(0, 50, c("CABRA"), c("Ni noria ni churros: a dormir."))).cuando(m -> m.es("prueba.plan", Paso.DESACUERDO)),
                Paso.toma(50).con(v.dice(0, 50, c("SEPULTURERO"), c("¿El viento? Qué raro."))).cuando(m -> m.es("prueba.visto", Hermano.CAMPANERO, Paso.MENTIR)),
                Paso.toma(40).negro(0, 20).con(v));
    }

    static Escena toda(Vec3 o) {
        List<Paso> p = new ArrayList<>(botones(o));
        p.addAll(decisiones(o));
        return new Escena("prueba.toda", p);
    }

    // --- Para probarla con dos juegos de verdad ------------------------------------------------

    private static final boolean ENCENDIDA = Boolean.getBoolean("nueveabismos.pruebas");
    private static final Progreso PROGRESO = new Progreso();
    private static Cita cita;
    private static EnemigoAbismo jefe;

    private static final java.util.Map<java.util.UUID, com.nueveabismos.entidad.EnemigoAbismo> MODELOS = new java.util.HashMap<>();

    @SubscribeEvent
    static void ordenes(RegisterCommandsEvent e) {
        if (!ENCENDIDA) return;
        e.getDispatcher().register(Commands.literal("feria").then(Commands.argument("que", StringArgumentType.word()).executes(x -> {
            ServerPlayer j = x.getSource().getPlayerOrException();
            Vec3 o = j.position();
            if (jefe != null) jefe.discard();
            jefe = null;
            if (cita != null) cita.cancelar();
            cita = null;
            switch (StringArgumentType.getString(x, "que")) {
                case "toda" -> cita = Cita.en(o.add(0, 1, 2), () -> toda(o), () -> LogUtils.getLogger().info("FERIA completa"));
                case "botones" -> cita = Cita.en(o.add(0, 1, 2), () -> new Escena("prueba.botones", botones(o)), () -> LogUtils.getLogger().info("FERIA completa"));
                case "jefe" -> {
                    jefe = Registros.LAPIDARIO.get().create(j.serverLevel());
                    jefe.moveTo(o.x, o.y, o.z + 5, 180, 0);
                    j.serverLevel().addFreshEntity(jefe);
                    jefe.surgir();
                    cita = Cita.jefe(jefe, 0.25F, () -> new Escena("prueba.jefe", botones(jefe.position().add(0, 0, -2))), () -> jefe.vencer(j));
                }
                default -> { }
            }
            return 1;
        })));
        e.getDispatcher().register(Commands.literal("zona").then(Commands.argument("n", IntegerArgumentType.integer(0, 40)).executes(x -> {
            Partida.irAZona(x.getSource().getServer(), IntegerArgumentType.getInteger(x, "n"));
            return 1;
        })));
        // «nivel n»: -1 es el prólogo, 99 el círculo inventado
        e.getDispatcher().register(Commands.literal("nivel").then(Commands.argument("n", IntegerArgumentType.integer(-1, 99)).executes(x -> {
            Partida.irANivel(x.getSource().getServer(), IntegerArgumentType.getInteger(x, "n"));
            return 1;
        })));
        // «ver x y z x y z»: cámara fija, en décimas y relativa al prólogo; «sitio x y z»: ir allí
        for (String que : new String[] {"ver", "sitio"}) e.getDispatcher().register(Commands.literal(que).then(Commands.argument("c", StringArgumentType.greedyString()).executes(x -> {
            ServerPlayer j = x.getSource().getPlayerOrException();
            double[] c = java.util.Arrays.stream(StringArgumentType.getString(x, "c").split(" ")).mapToDouble(v -> Double.parseDouble(v) / 10).toArray();
            Vec3 o = new Vec3(-1000, 64, 0);
            if (que.equals("sitio")) j.teleportTo(j.serverLevel(), o.x + c[0], o.y + c[1], o.z + c[2], c.length > 3 ? (float) c[3] * 10 : 0, 0);
            else if (c.length < 6) com.nueveabismos.combate.Paquetes.enviar(j, new com.nueveabismos.escena.PaquetesEscena.Fin());
            else com.nueveabismos.combate.Paquetes.enviar(j, new com.nueveabismos.escena.PaquetesEscena.Cuadro(-5, 0, Vista.de(Plano.fijo(o.add(c[0], c[1], c[2]), o.add(c[3], c[4], c[5]))), 0, 0, false, false, List.of(), java.util.Optional.empty()));
            return 1;
        })));
        // «sala nombre x z giro»: dentro de un círculo, a un sitio de una sala, medido desde su centro
        e.getDispatcher().register(Commands.literal("sala").then(Commands.argument("c", StringArgumentType.greedyString()).executes(x -> {
            String[] c = StringArgumentType.getString(x, "c").split(" ");
            if (Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n) {
                Vec3 p = n.en(c[0], Integer.parseInt(c[1]), c.length > 4 ? Integer.parseInt(c[4]) : 0, Integer.parseInt(c[2]));
                ServerPlayer j = x.getSource().getPlayerOrException();
                j.teleportTo(j.serverLevel(), p.x, p.y, p.z, c.length > 3 ? Float.parseFloat(c[3]) : 0, 0);
            }
            return 1;
        })));
        // «derriba nombre»: echa abajo ese muro o esa columna del círculo, sin más
        e.getDispatcher().register(Commands.literal("derriba").then(Commands.argument("que", StringArgumentType.word()).executes(x -> {
            if (Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n) n.derribar(StringArgumentType.getString(x, "que"), () -> {});
            return 1;
        })));
        // «abre nombre»: una puerta, un puente o un decorado; si ya estaba abierto, lo cierra
        e.getDispatcher().register(Commands.literal("abre").then(Commands.argument("que", StringArgumentType.word()).executes(x -> {
            String que = StringArgumentType.getString(x, "que");
            if (Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n) if (n.abierta(que)) n.cerrar(que); else n.abrir(que);
            return 1;
        })));
        // «pelea sala»: los dos a esa pelea del círculo, que empieza ya
        e.getDispatcher().register(Commands.literal("pelea").then(Commands.argument("sala", StringArgumentType.word()).executes(x -> {
            String s = StringArgumentType.getString(x, "sala");
            var server = x.getSource().getServer();
            if (!(Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n) || n.zonaDePelea(s) < 0) return 0;
            Partida.irAZona(server, n.zonaDePelea(s));
            if (Partida.nivel() instanceof com.nueveabismos.circulo.Circulo c) {
                c.saltarAPelea(s);
                for (ServerPlayer j : server.getPlayerList().getPlayers()) {
                    Vec3 p = c.en(com.nueveabismos.circulo.Automata.campo(c), Hermano.de(j) == Hermano.CAMPANERO ? 2 : -2, 0, -8);
                    j.teleportTo(j.serverLevel(), p.x, p.y, p.z, 0, 0);
                }
            }
            return 1;
        })));
        // «gesto enemigo accion»: uno quieto delante de ti, haciendo eso; «nada» para verlo en reposo; «minotauro abierto», de espaldas. Cada jugador tiene el suyo
        e.getDispatcher().register(Commands.literal("gesto").then(Commands.argument("quien", StringArgumentType.word()).then(Commands.argument("que", StringArgumentType.word()).executes(x -> {
            ServerPlayer j = x.getSource().getPlayerOrException();
            var antes = MODELOS.remove(j.getUUID());
            if (antes != null) antes.discard();
            var tipo = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("nueveabismos", StringArgumentType.getString(x, "quien")));
            if (!(tipo.create(j.serverLevel()) instanceof com.nueveabismos.entidad.EnemigoAbismo v)) return 0;
            v.goalSelector.removeAllGoals(g -> true);
            v.targetSelector.removeAllGoals(g -> true);
            v.moveTo(j.getX() - 2.2, j.getY(), j.getZ() + 4, 150, 0);
            v.yBodyRot = v.yHeadRot = 150;
            j.serverLevel().addFreshEntity(v);
            String que = StringArgumentType.getString(x, "que");
            v.setTarget(j);
            // cada vez, otro de los tres; el que espera, sin careta
            if (v instanceof com.nueveabismos.entidad.Comico k) {
                k.ser(j.serverLevel().random.nextInt(3));
                k.poner(!que.equals("conjurar"));
            }
            if (v instanceof com.nueveabismos.entidad.Encadenado k) k.ser(j.getId() % 2 == 0 != que.equals("nada"));
            if (v instanceof com.nueveabismos.entidad.Madre m && que.equals("escribir")) {
                m.descoser();
                m.setNoAi(true);
                MODELOS.put(j.getUUID(), v);
                return 1;
            }
            // de espaldas y con la chapa quitada
            if (que.equals("abierto") && v instanceof com.nueveabismos.entidad.Minotauro m) {
                v.setTarget(null);
                v.moveTo(v.getX(), v.getY(), v.getZ(), -30, 0);
                v.yBodyRot = v.yHeadRot = -30;
                m.abrir(400);
            } else if (que.equals("abierto")) {
                // los del noveno, por detrás o sin hielo
                if (v instanceof com.nueveabismos.entidad.Gelido g) g.partir(null);
                else {
                    v.setTarget(null);
                    v.moveTo(v.getX(), v.getY(), v.getZ(), -30, 0);
                    v.yBodyRot = v.yHeadRot = -30;
                    if (v instanceof com.nueveabismos.entidad.Tempano m) m.llamar(0);
                    else v.iniciar(com.nueveabismos.entidad.EnemigoAbismo.Accion.CONJURAR);
                }
            } else if (!que.equals("nada")) v.iniciar(com.nueveabismos.entidad.EnemigoAbismo.Accion.valueOf(que.toUpperCase(java.util.Locale.ROOT)));
            MODELOS.put(j.getUUID(), v);
            return 1;
        }))));
        // «escena nombre»: los dos a esa cita del círculo; con «solas» empieza ya
        e.getDispatcher().register(Commands.literal("escena").then(Commands.argument("nombre", StringArgumentType.word()).executes(x -> {
            String s = StringArgumentType.getString(x, "nombre");
            var server = x.getSource().getServer();
            if (Escenas.activa()) Escenas.cortar();
            hastaPaso = 0;
            if (!(Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n) || n.zonaDeCita(s) < 0) return 0;
            Partida.irAZona(server, n.zonaDeCita(s));
            if (Partida.nivel() instanceof com.nueveabismos.circulo.Circulo c) {
                Vec3 p = c.saltarACita(s);
                for (ServerPlayer j : server.getPlayerList().getPlayers()) j.teleportTo(j.serverLevel(), p.x + (Hermano.de(j) == Hermano.CAMPANERO ? -1 : 1), p.y, p.z, 0, 0);
            }
            return 1;
        })));
        // «salta n»: la escena en marcha pasa deprisa hasta su paso n
        e.getDispatcher().register(Commands.literal("salta").then(Commands.argument("n", IntegerArgumentType.integer(0, 199)).executes(x -> {
            hastaPaso = IntegerArgumentType.getInteger(x, "n");
            return 1;
        })));
        // «mecanica nombre»: en la zona de ahora, empieza ya esa mecánica de Java
        e.getDispatcher().register(Commands.literal("mecanica").then(Commands.argument("nombre", StringArgumentType.word()).executes(x ->
                Partida.nivel() instanceof com.nueveabismos.circulo.Circulo c && c.saltarAJava(StringArgumentType.getString(x, "nombre")) ? 1 : 0)));
        // «cuantas»: al registro, las entidades de cada tipo
        e.getDispatcher().register(Commands.literal("cuantas").executes(x -> {
            var hay = new java.util.TreeMap<String, Integer>();
            for (var o : x.getSource().getLevel().getAllEntities()) hay.merge(o.getType().toShortString() + (o instanceof net.minecraft.world.entity.item.ItemEntity i ? " " + i.getItem() : o instanceof net.minecraft.world.entity.Display d ? " " + d.blockPosition().toShortString() : ""), 1, Integer::sum);
            com.mojang.logging.LogUtils.getLogger().info("CUANTAS {}", hay);
            return 1;
        }));
        // «calle n v»: al punto n de la calle, mirando al siguiente o, a la vuelta (v = -1), al anterior
        e.getDispatcher().register(Commands.literal("calle").then(Commands.argument("c", StringArgumentType.greedyString()).executes(x -> {
            ServerPlayer j = x.getSource().getPlayerOrException();
            String[] c = StringArgumentType.getString(x, "c").split(" ");
            double[][] r = com.nueveabismos.juego.Hondovalle.CALLE;
            double[] a = r[Integer.parseInt(c[0])], b = r[Integer.parseInt(c[0]) + Integer.parseInt(c[1])];
            int bx = (int) Math.floor(-1000 + a[0]), bz = (int) Math.floor(a[1]);
            j.teleportTo(j.serverLevel(), -1000 + a[0], j.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz), a[1], (float) Math.toDegrees(Math.atan2(a[0] - b[0], b[1] - a[1])), 0);
            return 1;
        })));
        // «careta»: a quien la lleve se la quita el que lo escribe
        e.getDispatcher().register(Commands.literal("careta").executes(x -> {
            ServerPlayer j = x.getSource().getPlayerOrException();
            for (var v : j.serverLevel().getEntitiesOfClass(com.nueveabismos.entidad.Comico.class, j.getBoundingBox().inflate(50), k -> k.conCareta())) v.sufrirParry(j);
            return 1;
        }));
        // «solas»: las escenas se juegan solas, y a las preguntas se responde lo primero
        e.getDispatcher().register(Commands.literal("solas").executes(x -> {
            solas = true;
            return 1;
        }));
        // «decide tercero.ines nueve»: como si ya lo hubieran elegido, para ver qué cambia después
        e.getDispatcher().register(Commands.literal("decide").then(Commands.argument("que", StringArgumentType.greedyString()).executes(x -> {
            String[] c = StringArgumentType.getString(x, "que").split(" ");
            if (c.length != 2 || !(Partida.nivel() instanceof com.nueveabismos.circulo.Circulo n)) return 0;
            n.progreso().anotar(java.util.Map.of(c[0], c[1]), 0, null);
            return 1;
        })));
        // «inmunes»: nadie recibe daño, para ver una pelea entera sin jugarla
        e.getDispatcher().register(Commands.literal("inmunes").executes(x -> {
            for (ServerPlayer j : x.getSource().getServer().getPlayerList().getPlayers()) j.setInvulnerable(true);
            return 1;
        }));
        e.getDispatcher().register(Commands.literal("bajar").executes(x -> {
            for (EnemigoAbismo m : x.getSource().getLevel().getEntitiesOfClass(EnemigoAbismo.class, x.getSource().getPlayerOrException().getBoundingBox().inflate(30))) m.setHealth(1);
            return 1;
        }));
    }

    /** Va hasta el jefe rendido y juega su escena sin fallar, un segundo después de que se pida cada botón. */
    private static void solas(ServerLevel mundo, List<ServerPlayer> todos) {
        enPaso++;
        if (!Escenas.activa()) {
            if (enPaso % 20 != 0) return;
            for (ServerPlayer j : todos) Escenas.pulsar(j, com.nueveabismos.escena.PaquetesEscena.Pulsa.CITA, ACCION, true);
            for (ServerPlayer j : todos) for (EnemigoAbismo m : mundo.getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(40), m -> m.accion() == EnemigoAbismo.Accion.RENDIDO && !(m instanceof com.nueveabismos.entidad.JefeVarios v && v.esCopia()))) {
                j.teleportTo(mundo, m.getX() + (Hermano.de(j) == Hermano.CAMPANERO ? 1.5 : -1.5), m.getY(), m.getZ() - 1.5, 0, 0);
                Escenas.pulsar(j, com.nueveabismos.escena.PaquetesEscena.Pulsa.CITA, ACCION, true);
            }
            return;
        }
        if (enPaso < 20) return;
        for (ServerPlayer j : todos) {
            if (!Escenas.activa()) return;
            int n = Escenas.marcha().numero();
            if (enPaso >= (Escenas.marcha().indice() < hastaPaso ? 22 : 90) && Escenas.marcha().cuadro(Hermano.de(j)).duda().isPresent()) Escenas.votar(j, n, 0);
            if (!Escenas.activa()) return;
            for (var k : Escenas.marcha().cuadro(Hermano.de(j)).teclas()) if (k.tuyo()) {
                boolean abajo = k.gesto() == Paso.Gesto.MANTENER || enPaso % 2 == 0;
                if (Escenas.activa() && Escenas.marcha().numero() == n) Escenas.pulsar(j, n, k.boton(), abajo);
            }
        }
    }

    /** Los dos juegos de prueba entran sin cuenta. */
    @SubscribeEvent
    static void alAbrir(ServerStartedEvent e) { if (ENCENDIDA) e.getServer().setUsesAuthentication(false); }

    private static int visto = -1, enPaso, hastaPaso;
    private static boolean solas;

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        if (!ENCENDIDA) return;
        List<ServerPlayer> todos = e.getServer().getPlayerList().getPlayers().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).toList();
        if (cita != null) cita.tick(todos, PROGRESO, Partida.dificultad());
        if (solas) solas(e.getServer().overworld(), todos);
        for (int i = 0; i < 9 && Escenas.activa() && Escenas.marcha().indice() < hastaPaso && Escenas.marcha().cuadro(Hermano.SEPULTURERO).duda().isEmpty(); i++) {
            todos.forEach(Escenas::latido);
            Escenas.tick();
        }
        int ahora = Escenas.activa() ? Escenas.marcha().numero() : 0;
        if (ahora == visto) return;
        visto = ahora;
        enPaso = 0;
        LogUtils.getLogger().info("FERIA paso {} vida {} jefe {}", ahora == 0 ? "ninguno" : Escenas.marcha().indice(),
                todos.stream().map(j -> Math.round(j.getHealth())).toList(), jefe == null ? "-" : Math.round(jefe.getHealth()));
    }
}
