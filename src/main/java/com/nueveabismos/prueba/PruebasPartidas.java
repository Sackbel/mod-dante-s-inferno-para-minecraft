package com.nueveabismos.prueba;

import static com.nueveabismos.prueba.PruebasFase2.fin;
import static com.nueveabismos.prueba.PruebasFase2.ir;
import static com.nueveabismos.prueba.PruebasFase2.jugador;

import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Dificultad;
import com.nueveabismos.juego.Encuentro;
import com.nueveabismos.juego.Encuentro.Paso;
import com.nueveabismos.juego.Guardadas;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Nivel;
import com.nueveabismos.juego.Partida;
import com.nueveabismos.juego.Progreso;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Dificultad, guardado y borrado de partidas, y desconexiones. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasPartidas {
    private static final int VIDA_JUGADOR = 20;
    private static final List<ChunkPos> CARGADOS = new ArrayList<>();

    private PruebasPartidas() {}

    // --- Dificultad ------------------------------------------------------------------------

    private static EnemigoAbismo crear(GameTestHelper prueba, EntityType<? extends EnemigoAbismo> tipo, Dificultad d) {
        EnemigoAbismo e = tipo.create(prueba.getLevel());
        e.ajustar(d);
        return e;
    }

    @GameTest(template = "vacio")
    public static void laDificultadCambiaVidaYDano(GameTestHelper prueba) {
        for (Dificultad d : Dificultad.values()) {
            EnemigoAbismo o = crear(prueba, Registros.OLVIDADO.get(), d);
            prueba.assertValueEqual(o.getMaxHealth(), 40 * d.vida, "vida en " + d);
            prueba.assertValueEqual(o.getHealth(), o.getMaxHealth(), "nace entero en " + d);
            prueba.assertTrue(Math.abs(o.getAttributeValue(Attributes.ATTACK_DAMAGE) - 4 * d.dano) < 0.001, "daño en " + d);
            prueba.assertValueEqual(o.almas(), com.nueveabismos.entidad.Olvidado.ALMAS, "las almas no cambian en " + d);
            // el golpe más fuerte que existe, el aplastamiento, multiplica por 1,6
            double peor = crear(prueba, Registros.LAPIDARIO.get(), d).getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.6;
            prueba.assertTrue(peor < VIDA_JUGADOR, "ningún golpe mata de una vez en " + d + ": " + peor);
        }
        prueba.assertTrue(Dificultad.DESCENSO.vida == 1 && Dificultad.DESCENSO.dano == 1 && Dificultad.DESCENSO.espera == 1
                && Dificultad.DESCENSO.atacantes == 2 && Dificultad.DESCENSO.rescate == 400, "la normal es la de siempre");
        prueba.assertTrue(Combate.VENTANA_PARRY >= 3, "el parry no baja de 0,15 s");
        prueba.succeed();
    }

    /** Nivel de prueba en marcha, con la partida apuntando a él. */
    private static Nivel empezar(GameTestHelper prueba, Progreso p, int desplazado) {
        BlockPos cero = prueba.absolutePos(BlockPos.ZERO);
        var lista = prueba.getLevel().getServer().getPlayerList();
        Nivel n = new Nivel(prueba.getLevel(), new BlockPos(cero.getX() + desplazado, 100, cero.getZ()), p,
                () -> lista.getPlayers().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).toList());
        n.construir();
        // sin esto los jugadores simulados no avanzarían allí
        for (int z = 0; z <= 3; z++) for (int x = -1; x <= 1; x++) CARGADOS.add(new ChunkPos((cero.getX() + desplazado >> 4) + x, (cero.getZ() >> 4) + z));
        for (ChunkPos c : CARGADOS) prueba.getLevel().setChunkForced(c.x, c.z, true);
        Partida.usar(n);
        return n;
    }

    /** Quita lo que haya dejado una prueba fallida, para que un fallo no arrastre a otras. */
    private static void limpiar(ServerLevel nivel) {
        Partida.usar(null);
        for (ServerPlayer j : List.copyOf(nivel.getServer().getPlayerList().getPlayers())) nivel.getServer().getPlayerList().remove(j);
        for (ChunkPos c : CARGADOS) nivel.setChunkForced(c.x, c.z, false);
        CARGADOS.clear();
    }

    @BeforeBatch(batch = "dificultad")
    public static void antesDeDificultad(ServerLevel nivel) { limpiar(nivel); }

    @BeforeBatch(batch = "desconexion")
    public static void antesDeDesconexion(ServerLevel nivel) { limpiar(nivel); }

    @AfterBatch(batch = "dificultad")
    public static void trasDificultad(ServerLevel nivel) { limpiar(nivel); }

    @AfterBatch(batch = "desconexion")
    public static void trasDesconexion(ServerLevel nivel) { limpiar(nivel); }

    @GameTest(template = "vacio", batch = "dificultad", timeoutTicks = 400)
    public static void elRescateYLasOleadasSiguenLaDificultad(GameTestHelper prueba) {
        Progreso p = new Progreso();
        p.dificultad(Dificultad.ABISMO);
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        Nivel n = empezar(prueba, p, 3000);
        BlockPos o = BlockPos.containing(n.puntoDeControl(0)).offset(0, -1, -3);
        prueba.assertValueEqual(Partida.dificultad(), Dificultad.ABISMO, "la partida la conoce");
        prueba.runAfterDelay(5, () -> {
            ir(el, o, 0, 25);
            ir(otro, o, 1, 25);
        });
        prueba.runAfterDelay(60, () -> {
            prueba.assertTrue(n.peleando() && !n.enemigos().isEmpty(), "hay pelea");
            for (EnemigoAbismo e : n.enemigos()) {
                prueba.assertValueEqual(e.dificultad(), Dificultad.ABISMO, "cada enemigo la recibe");
                e.setNoAi(true);
            }
        });
        prueba.runAfterDelay(100, () -> el.hurt(el.damageSources().generic(), 100));
        prueba.runAfterDelay(100 + Dificultad.ABISMO.rescate - 15, () -> prueba.assertTrue(Caidos.caido(el), "aún se le puede levantar"));
        prueba.runAfterDelay(100 + Dificultad.ABISMO.rescate + 5, () -> {
            prueba.assertFalse(Caidos.caido(el), "a los 10 s se acaba");
            Partida.usar(null);
            fin(prueba, el, otro);
        });
    }

    // --- Desconexiones ---------------------------------------------------------------------

    @GameTest(template = "vacio")
    public static void elEncuentroEsperaYCuenta(GameTestHelper prueba) {
        Encuentro e = new Encuentro();
        prueba.assertValueEqual(e.avanzar(false, 1), Paso.JUGAR, "antes de juntarse se puede practicar a solas");
        prueba.assertValueEqual(e.avanzar(true, 2), Paso.JUGAR, "los dos juegan");
        prueba.assertValueEqual(e.avanzar(true, 1), Paso.SEPARAR, "uno se va");
        prueba.assertValueEqual(e.avanzar(true, 1), Paso.ESPERAR, "el otro espera");
        prueba.assertValueEqual(e.avanzar(true, 2), Paso.REUNIR, "vuelve");
        for (int i = 1; i < Encuentro.CUENTA; i++) prueba.assertValueEqual(e.avanzar(true, 2), Paso.CONTAR, "cuenta atrás " + i);
        prueba.assertValueEqual(e.avanzar(true, 2), Paso.JUGAR, "y siguen");
        e.avanzar(true, 1);
        e.avanzar(true, 2);
        prueba.assertValueEqual(e.avanzar(true, 1), Paso.SEPARAR, "si se va durante la cuenta, se vuelve a esperar");
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "desconexion", timeoutTicks = 300)
    public static void siUnoSeVaElOtroEsperaEnElPuntoDeControl(GameTestHelper prueba) {
        Progreso p = new Progreso();
        ServerPlayer el = jugador(prueba, Hermano.SEPULTURERO, 1.5, 2.5), otro = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        ServerPlayer[] regreso = new ServerPlayer[1];
        Nivel n = empezar(prueba, p, 4000);
        BlockPos o = BlockPos.containing(n.puntoDeControl(0)).offset(0, -1, -3);
        prueba.runAfterDelay(5, () -> {
            prueba.assertTrue(p.juntos(), "ya han jugado juntos");
            ir(el, o, 0, 25);
            ir(otro, o, 1, 25);
        });
        prueba.runAfterDelay(35, () -> {
            prueba.assertTrue(n.peleando(), "en plena pelea");
            el.setHealth(3);
            prueba.getLevel().getServer().getPlayerList().remove(otro);
        });
        prueba.runAfterDelay(40, () -> {
            prueba.assertValueEqual(Partida.espera(), -1, "espera");
            prueba.assertTrue(!n.peleando() && n.enemigos().isEmpty(), "sin enemigos");
            prueba.assertTrue(el.position().distanceTo(n.puntoDeControl(-1)) < 1, "en el punto de control: " + el.position());
            prueba.assertValueEqual(el.getHealth(), el.getMaxHealth(), "y curado");
            ir(el, o, 0, 25);
        });
        prueba.runAfterDelay(60, () -> {
            prueba.assertFalse(n.peleando(), "a solas no empieza nada");
            regreso[0] = jugador(prueba, Hermano.CAMPANERO, 3, 2.5);
        });
        prueba.runAfterDelay(70, () -> {
            prueba.assertTrue(Partida.espera() > 0, "cuenta atrás");
            prueba.assertTrue(el.position().distanceTo(n.puntoDeControl(-1)) < 1 && regreso[0].position().distanceTo(n.puntoDeControl(1)) < 1, "los dos juntos en el punto");
        });
        prueba.runAfterDelay(65 + Encuentro.CUENTA, () -> {
            prueba.assertValueEqual(Partida.espera(), 0, "se reanuda");
            ir(el, o, 0, 25);
            ir(regreso[0], o, 1, 25);
        });
        prueba.runAfterDelay(75 + Encuentro.CUENTA, () -> {
            prueba.assertTrue(n.peleando(), "la zona vuelve a empezar");
            n.reiniciarZona();
            Partida.usar(null);
            fin(prueba, el, regreso[0]);
        });
    }

    // --- Partidas guardadas ----------------------------------------------------------------

    @GameTest(template = "vacio")
    public static void elProgresoSeGuardaYLasPartidasViejasValen(GameTestHelper prueba) {
        CompoundTag vieja = new CompoundTag();
        vieja.putInt("nivel", 1);
        vieja.putInt("zona", 2);
        Progreso p = Progreso.leer(vieja);
        prueba.assertTrue(p.nivel() == 1 && p.zona() == 2 && p.dificultad() == Dificultad.DESCENSO && p.juntos(), "una partida de la 0.7.0 sigue donde estaba");
        p.dificultad(Dificultad.CONDENA);
        prueba.assertTrue(p.isDirty(), "queda pendiente de escribir");
        Progreso q = Progreso.leer(p.save(new CompoundTag(), prueba.getLevel().registryAccess()));
        prueba.assertTrue(q.nivel() == 1 && q.zona() == 2 && q.dificultad() == Dificultad.CONDENA && q.juntos(), "ida y vuelta");
        prueba.assertFalse(Progreso.leer(new CompoundTag()).juntos(), "una nueva se puede practicar a solas");
        CompoundTag acabada = new CompoundTag();
        acabada.putInt("pendiente", 98);
        Progreso r = Progreso.leer(acabada);
        prueba.assertTrue(r.nivel() == 0 && r.save(new CompoundTag(), prueba.getLevel().registryAccess()).getInt("pendiente") == 98, "lo que aún no está hecho se recuerda");
        acabada.putInt("pendiente", Circulos.BASE + 2);
        acabada.putInt("zona", 3);
        r = Progreso.leer(acabada);
        prueba.assertTrue(r.nivel() == Circulos.BASE + 2 && r.zona() == 0, "cuando ya está, se sigue por ahí");
        prueba.succeed();
    }

    private static void mundo(Path base, String nombre, CompoundTag progreso) throws IOException {
        Files.createDirectories(base.resolve(nombre).resolve("data"));
        Files.writeString(base.resolve(nombre).resolve("level.dat"), "x");
        if (progreso == null) return;
        CompoundTag raiz = new CompoundTag();
        raiz.put("data", progreso);
        NbtIo.writeCompressed(raiz, base.resolve(nombre).resolve("data").resolve("nueveabismos_progreso.dat"));
    }

    @GameTest(template = "vacio")
    public static void soloSeVenYSeBorranLasPartidasDelMod(GameTestHelper prueba) throws IOException {
        Path base = Files.createTempDirectory("nueveabismos_prueba");
        CompoundTag datos = new CompoundTag();
        datos.putInt("nivel", 1);
        datos.putInt("zona", 2);
        datos.putInt("dificultad", 3);
        mundo(base, "nueveabismos_1", datos);
        mundo(base, "nueveabismos_2", null);
        mundo(base, "Mi casa", null);
        mundo(base, "nueveabismos_copia", null);
        Files.writeString(base.resolve("nueveabismos_2/data/nueveabismos_progreso.dat"), "dañado");
        List<Guardadas.Partida> lista = Guardadas.listar(base);
        prueba.assertValueEqual(lista.size(), 2, "solo las del mod, aunque una esté dañada");
        Guardadas.Partida una = lista.stream().filter(p -> p.numero() == 1).findFirst().orElseThrow();
        prueba.assertTrue(una.progreso().nivel() == 1 && una.progreso().zona() == 2 && una.progreso().dificultad() == Dificultad.ABISMO, "con su progreso");
        prueba.assertValueEqual(Guardadas.libre(base), "nueveabismos_3", "la siguiente");

        LevelStorageSource mundos = LevelStorageSource.createDefault(base);
        for (String ajena : List.of("Mi casa", "nueveabismos_copia", "../nueveabismos_1", "nueveabismos_1/data")) {
            try {
                Guardadas.borrar(mundos, ajena);
                prueba.fail("no debe borrar " + ajena);
            } catch (IOException esperado) {
                prueba.assertTrue(esperado.getMessage().contains(ajena), "se niega por el nombre");
            }
        }
        try (var abierta = mundos.createAccess("nueveabismos_1")) {
            boolean borrada = true;
            try { Guardadas.borrar(mundos, "nueveabismos_1"); } catch (IOException esperado) { borrada = false; }
            prueba.assertFalse(borrada, "una partida abierta no se borra");
        }
        Guardadas.borrar(mundos, "nueveabismos_1");
        prueba.assertFalse(Files.exists(base.resolve("nueveabismos_1")), "borrada");
        prueba.assertTrue(Files.exists(base.resolve("Mi casa/level.dat")) && Files.exists(base.resolve("nueveabismos_2/level.dat")), "las demás siguen");
        prueba.assertValueEqual(Guardadas.libre(base), "nueveabismos_1", "y su número queda libre");
        prueba.succeed();
    }
}
