package com.nueveabismos.prueba;

import static com.nueveabismos.escena.Paso.Boton.ACCION;
import static com.nueveabismos.escena.Paso.Boton.GOLPE;
import static com.nueveabismos.escena.Paso.Boton.GUARDIA;
import static com.nueveabismos.escena.Paso.Boton.SALTO;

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
        e.getDispatcher().register(Commands.literal("bajar").executes(x -> {
            for (EnemigoAbismo m : x.getSource().getLevel().getEntitiesOfClass(EnemigoAbismo.class, x.getSource().getPlayerOrException().getBoundingBox().inflate(30))) m.setHealth(1);
            return 1;
        }));
    }

    /** Los dos juegos de prueba entran sin cuenta. */
    @SubscribeEvent
    static void alAbrir(ServerStartedEvent e) { if (ENCENDIDA) e.getServer().setUsesAuthentication(false); }

    private static int visto = -1;

    @SubscribeEvent
    static void tick(ServerTickEvent.Post e) {
        if (!ENCENDIDA) return;
        List<ServerPlayer> todos = e.getServer().getPlayerList().getPlayers().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).toList();
        if (cita != null) cita.tick(todos, PROGRESO, Partida.dificultad());
        int ahora = Escenas.activa() ? Escenas.marcha().numero() : 0;
        if (ahora == visto) return;
        visto = ahora;
        LogUtils.getLogger().info("FERIA paso {} vida {} jefe {}", ahora == 0 ? "ninguno" : Escenas.marcha().indice(),
                todos.stream().map(j -> Math.round(j.getHealth())).toList(), jefe == null ? "-" : Math.round(jefe.getHealth()));
    }
}
