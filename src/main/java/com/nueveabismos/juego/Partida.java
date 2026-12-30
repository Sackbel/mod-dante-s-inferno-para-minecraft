package com.nueveabismos.juego;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.almas.Arbol;
import com.nueveabismos.almas.Mejora;
import com.nueveabismos.circulo.Circulo;
import com.nueveabismos.circulo.Circulos;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Magia;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Escenas;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Reglas del juego lineal. Solo rigen en las partidas creadas desde el menú del mod, que se reconocen
 * por su tipo de dimensión; cualquier otro mundo conserva las reglas normales de Minecraft.
 */
@EventBusSubscriber(modid = NueveAbismos.ID)
public final class Partida {
    public static final ResourceKey<DimensionType> DIMENSION = ResourceKey.create(Registries.DIMENSION_TYPE, NueveAbismos.id("abismo"));
    public static final ResourceKey<WorldPreset> MUNDO = ResourceKey.create(Registries.WORLD_PRESET, NueveAbismos.id("descenso"));
    private static final BlockPos ORIGEN = new BlockPos(0, 64, 0);
    /** Cada nivel se construye en su propio sitio: así no hay que borrar el anterior. */
    private static final int SEPARACION = 1000;
    private static final int JUGADORES = 2;

    private static final ResourceLocation ESCALON = NueveAbismos.id("escalon");

    private static Mapa nivel;
    private static Encuentro encuentro = new Encuentro();
    /** Dificultad de la partida que se está creando desde el menú, o null si se abre una que ya existía. */
    public static Dificultad nueva;
    private static boolean porGuardar, avisarGuardado;

    private Partida() {}

    public static boolean es(Level mundo) { return mundo.dimensionTypeRegistration().is(DIMENSION); }

    /** Exploración, hambre, regeneración, clima y criaturas quedan fuera del juego. */
    public static GameRules reglas() {
        GameRules r = new GameRules();
        for (var clave : List.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING,
                GameRules.RULE_NATURAL_REGENERATION, GameRules.RULE_ANNOUNCE_ADVANCEMENTS, GameRules.RULE_DO_TRADER_SPAWNING,
                GameRules.RULE_DO_PATROL_SPAWNING, GameRules.RULE_DOINSOMNIA, GameRules.RULE_SHOWDEATHMESSAGES,
                GameRules.RULE_MOBGRIEFING, GameRules.RULE_DOFIRETICK, GameRules.RULE_DOMOBLOOT)) {
            r.getRule(clave).set(false, null);
        }
        r.getRule(GameRules.RULE_KEEPINVENTORY).set(true, null);
        r.getRule(GameRules.RULE_DO_IMMEDIATE_RESPAWN).set(true, null);
        r.getRule(GameRules.RULE_SPAWN_RADIUS).set(0, null);
        return r;
    }

    // --- Vida de la partida ----------------------------------------------------------------

    @SubscribeEvent
    static void alArrancar(ServerStartedEvent evento) {
        MinecraftServer s = evento.getServer();
        ServerLevel mundo = s.overworld();
        if (!es(mundo)) return;
        // evita el aviso de "mundo experimental" cada vez que se continúa la partida
        if (s.getWorldData() instanceof PrimaryLevelData datos) datos.withConfirmedWarning(true);
        s.setDifficultyLocked(true);
        if (nueva != null) {
            Progreso.de(mundo).dificultad(nueva);
            Progreso.de(mundo).cambiarNivel(Progreso.PROLOGO);
        }
        nueva = null;
        encuentro = new Encuentro();
        porGuardar = avisarGuardado = false;
        ultimoSalto = -ENTRE_SALTOS;
        abrirNivel(mundo);
    }

    static BlockPos origen(int nivel) { return ORIGEN.east(SEPARACION * nivel); }

    private static void abrirNivel(ServerLevel mundo) {
        MinecraftServer s = mundo.getServer();
        Progreso p = Progreso.de(mundo);
        BlockPos origen = origen(p.nivel());
        nivel = switch (p.nivel()) {
            case Progreso.PROLOGO -> new Prologo(mundo, origen, p, () -> activos(s));
            case 0 -> new Nivel(mundo, origen, p, () -> activos(s));
            case 1 -> new NivelDos(mundo, origen, p, () -> activos(s));
            default -> new Circulo(mundo, origen, p, () -> activos(s), Circulos.obra(Circulos.nombre(p.nivel())));
        };
        nivel.construir();
        mundo.setDefaultSpawnPos(BlockPos.containing(nivel.puntoDeControl(0)), 0);
    }

    @SubscribeEvent
    static void alParar(ServerStoppedEvent evento) { usar(null); }

    /** Nivel en marcha, o null si no lo hay. Las pruebas ponen aquí el suyo. */
    public static void usar(Mapa mapa) {
        nivel = mapa;
        encuentro = new Encuentro();
        porGuardar = false;
        ultimoSalto = -ENTRE_SALTOS;
    }

    /** El que está en marcha, o null. */
    public static Mapa nivel() { return nivel; }

    public static Dificultad dificultad() { return nivel == null ? Dificultad.DESCENSO : nivel.progreso.dificultad(); }
    /** -1 si falta un hermano, ticks de la cuenta atrás tras su regreso, o 0 si se juega. */
    public static int espera() { return encuentro.estado(); }

    /** Jugadores que ya han elegido hermano. */
    private static List<ServerPlayer> activos(MinecraftServer s) {
        return s.getPlayerList().getPlayers().stream().filter(j -> Hermano.de(j) != Hermano.NINGUNO).toList();
    }

    @SubscribeEvent
    static void alAvanzar(ServerTickEvent.Post evento) {
        if (nivel == null) return;
        MinecraftServer s = evento.getServer();
        for (ServerPlayer j : List.copyOf(s.getPlayerList().getPlayers())) {
            if (Hermano.de(j) != Hermano.NINGUNO && nivel.segundaDe(Hermano.de(j))) j.setData(Registros.SEGUNDA, true);
            equipar(j);
            j.getFoodData().setFoodLevel(20);
            if (Hermano.de(j) == Hermano.NINGUNO && s.getTickCount() % 20 == 0) pedirEleccion(j);
            if (nivel.fuera(j) && !Escenas.en(j)) {
                Combate.detener(j);
                colocar(j);
                j.hurt(j.damageSources().fall(), 4);
            }
        }
        if (nivel.ambiente() != cielo) {
            cielo = nivel.ambiente();
            for (ServerPlayer j : s.getPlayerList().getPlayers()) Paquetes.enviar(j, new Paquetes.Cielo(cielo.ordinal()));
        }
        List<ServerPlayer> dos = activos(s);
        if (dos.size() >= JUGADORES && !nivel.progreso.juntos()) {
            nivel.progreso.juntar();
            guardar(false);
        }
        switch (encuentro.avanzar(nivel.progreso.juntos(), dos.size())) {
            case JUGAR -> {
                if (cuenta) difundirEspera(s);
                cuenta = false;
                nivel.tick();
            }
            case SEPARAR -> {
                cuenta = false;
                alPunto(s);
                difundirEspera(s);
                guardar(false);
            }
            case REUNIR -> {
                cuenta = true;
                alPunto(s);
                difundirEspera(s);
            }
            default -> { if (s.getTickCount() % 20 == 0) difundirEspera(s); }
        }
        if (porGuardar) guardarAhora(s);
    }

    private static boolean cuenta;
    /** El último que se ha enviado. */
    private static Ambiente cielo = Ambiente.HONDO;

    private static void difundirEspera(MinecraftServer s) {
        for (ServerPlayer j : s.getPlayerList().getPlayers()) informar(j);
    }

    private static void informar(ServerPlayer j) { Paquetes.enviar(j, new Paquetes.Reglas(dificultad().ordinal(), espera())); }

    /** Se escribe al final del tick, cuando todo lo del punto de control ya ha cambiado. */
    public static void guardar(boolean avisar) {
        porGuardar = true;
        avisarGuardado |= avisar;
    }

    private static void guardarAhora(MinecraftServer s) {
        boolean bien = s.saveEverything(true, false, true);
        if (bien && avisarGuardado) for (ServerPlayer j : s.getPlayerList().getPlayers()) Paquetes.enviar(j, new Paquetes.Guardado());
        porGuardar = avisarGuardado = false;
    }

    @SubscribeEvent
    static void alEntrar(PlayerEvent.PlayerLoggedInEvent evento) {
        if (nivel == null || !(evento.getEntity() instanceof ServerPlayer j)) return;
        List<ServerPlayer> otros = j.server.getPlayerList().getPlayers().stream().filter(o -> o != j).toList();
        if (otros.size() >= JUGADORES) {
            j.connection.disconnect(Component.translatable("juego.nueveabismos.completa"));
            return;
        }
        // si alguien ya ocupa su hermano, vuelve a elegir
        if (otros.stream().anyMatch(o -> Hermano.de(o) == Hermano.de(j))) j.setData(Registros.HERMANO, Hermano.NINGUNO);
        j.setGameMode(GameType.ADVENTURE);
        equipar(j);
        j.setHealth(j.getMaxHealth());
        Paquetes.enviar(j, new Paquetes.Cielo(nivel.ambiente().ordinal()));
        colocar(j);
        informar(j);
        if (Hermano.de(j) == Hermano.NINGUNO) pedirEleccion(j);
    }

    /** Con una pelea en marcha se llega junto al hermano; si no, al punto de control. */
    private static void colocar(ServerPlayer j) {
        Vec3 p = nivel.puntoDeControl(j);
        if (nivel.peleando()) {
            for (ServerPlayer o : activos(j.server)) if (o != j && nivel.enFirme(o)) p = o.position();
        }
        mover(j, p, nivel.giroDeControl(j));
    }

    private static void mover(ServerPlayer j, Vec3 p, float giro) {
        j.teleportTo((ServerLevel) j.level(), p.x, p.y, p.z, giro, 0);
        j.setDeltaMovement(Vec3.ZERO);
        j.hurtMarked = true;
        j.resetFallDistance();
    }

    /** Los dos vuelven al último punto de control, curados. */
    public static void volverAlPunto(MinecraftServer s) {
        alPunto(s);
        if (nivel != null) for (ServerPlayer j : s.getPlayerList().getPlayers()) j.displayClientMessage(Component.translatable("juego.nueveabismos.volver"), true);
    }

    /** Solo para las pruebas. */
    public static void irAZona(MinecraftServer s, int zona) {
        nivel.progreso.avanzar(zona);
        alPunto(s);
    }

    /** Solo para las pruebas: a un nivel, desde su principio. */
    public static void irANivel(MinecraftServer s, int cual) {
        Escenas.cortar();
        nivel.progreso.cambiarNivel(cual);
        siguienteNivel(activos(s));
    }

    private static final int ENTRE_SALTOS = 60;
    private static int ultimoSalto = -ENTRE_SALTOS;

    /** Uno de los dos lo ha pedido en el menú, porque se han atascado. Nunca se salta nada que haya que ver u oír. */
    public static void saltar(ServerPlayer j) {
        MinecraftServer s = j.server;
        List<ServerPlayer> dos = activos(s);
        if (nivel == null || !dos.contains(j)) return;
        if (dos.size() < JUGADORES || espera() != 0) {
            avisarSalto(List.of(j), "solo");
            return;
        }
        if (Escenas.activa()) {
            avisarSalto(List.of(j), "escena");
            return;
        }
        // si lo piden los dos a la vez, vale por uno
        if (s.getTickCount() - ultimoSalto < ENTRE_SALTOS) return;
        Mapa.Salto que = nivel.saltar(dos);
        if (que == Mapa.Salto.NADA || que == Mapa.Salto.OIR) {
            avisarSalto(List.of(j), que == Mapa.Salto.OIR ? "oir" : "nada");
            return;
        }
        ultimoSalto = s.getTickCount();
        for (ServerPlayer o : dos) {
            Combate.detener(o);
            Caidos.ponerEnPie(o);
            o.setHealth(o.getMaxHealth());
            if (que == Mapa.Salto.LLEVAR) colocar(o);
        }
        avisarSalto(dos, que == Mapa.Salto.JEFE ? "jefe" : "hecho");
    }

    private static void avisarSalto(List<ServerPlayer> a, String que) {
        for (ServerPlayer j : a) j.displayClientMessage(Component.translatable("juego.nueveabismos.salto." + que), true);
    }

    private static void alPunto(MinecraftServer s) {
        Escenas.cortar();
        List<ServerPlayer> todos = List.copyOf(s.getPlayerList().getPlayers());
        for (ServerPlayer j : todos) {
            Combate.detener(j);
            Caidos.ponerEnPie(j);
            j.setHealth(j.getMaxHealth());
            Magia.restaurar(j);
            if (nivel == null) mover(j, s.overworld().getSharedSpawnPos().getBottomCenter(), 0);
        }
        if (nivel == null) return;
        nivel.reiniciarZona();
        todos.forEach(Partida::colocar);
    }

    /** El progreso ya apunta al nivel siguiente: se construye y se lleva allí a los dos. */
    static void siguienteNivel(List<ServerPlayer> jugadores) {
        if (nivel == null || jugadores.isEmpty()) return;
        abrirNivel(jugadores.get(0).server.overworld());
        for (ServerPlayer j : jugadores) {
            Combate.detener(j);
            j.setHealth(j.getMaxHealth());
            colocar(j);
        }
    }

    // --- Elección y equipo -----------------------------------------------------------------

    private static Hermano ocupado(ServerPlayer j) {
        for (ServerPlayer o : j.server.getPlayerList().getPlayers()) if (o != j && Hermano.de(o) != Hermano.NINGUNO) return Hermano.de(o);
        return Hermano.NINGUNO;
    }

    private static void pedirEleccion(ServerPlayer j) { Paquetes.enviar(j, new Paquetes.Elegir(ocupado(j).ordinal())); }

    /** Devuelve si la elección es válida: no se puede repetir hermano ni cambiarlo después. */
    public static boolean elegir(ServerPlayer j, Hermano h) {
        if (h == Hermano.NINGUNO || Hermano.de(j) != Hermano.NINGUNO || ocupado(j) == h) return false;
        j.setData(Registros.HERMANO, h);
        equipar(j);
        if (nivel != null) colocar(j);
        for (ServerPlayer o : j.server.getPlayerList().getPlayers()) if (Hermano.de(o) == Hermano.NINGUNO && nivel != null) pedirEleccion(o);
        return true;
    }

    /** El inventario no existe como tal: solo las armas propias, en los dos primeros huecos, y una en la mano. */
    public static void equipar(ServerPlayer j) {
        Arbol.aplicar(j);
        Inventory inv = j.getInventory();
        Hermano h = Hermano.de(j);
        boolean armados = nivel == null || nivel.armados(), dos = j.getData(Registros.SEGUNDA) && !aPelo();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            Arma a = !armados ? null : i == 0 ? h.arma : i == 1 && dos ? h.segunda : null;
            if (a != null && !inv.getItem(i).is(a.objeto())) inv.setItem(i, a.objeto().getDefaultInstance());
            else if (a == null) {
                ItemStack otra = i == 0 && !armados ? nivel.enMano(h) : ItemStack.EMPTY;
                if (!ItemStack.isSameItem(inv.getItem(i), otra)) inv.setItem(i, otra);
            }
            if (a != null) Mejora.vestir(inv.getItem(i), Mejora.forma(j, a));
        }
        // con un arma en la mano ya se suben los escalones; sin ella hay que darlo aparte
        var escalon = j.getAttribute(Attributes.STEP_HEIGHT);
        if (armados) escalon.removeModifier(ESCALON);
        else if (!escalon.hasModifier(ESCALON)) escalon.addTransientModifier(new AttributeModifier(ESCALON, 0.5, AttributeModifier.Operation.ADD_VALUE));
        if (inv.selected > (h.segunda != null && dos ? 1 : 0)) {
            inv.selected = 0;
            j.connection.send(new ClientboundSetCarriedItemPacket(0));
        }
    }

    /** Solo quedan las primeras armas. */
    public static boolean aPelo() { return nivel != null && nivel.aPelo(); }

    public static boolean peleando() { return nivel != null && nivel.peleando(); }

    /** Puede gastar almas en el árbol: está en pie y sin pelea. */
    public static boolean puedeComprar(ServerPlayer j) { return nivel != null && !Caidos.caido(j) && !nivel.peleando() && !Escenas.activa(); }

    /** Puede ofrecer almas: está junto a un altar, en pie y sin pelea. */
    public static boolean enAltar(ServerPlayer j) { return nivel != null && !Caidos.caido(j) && !Escenas.activa() && nivel.enAltar(j); }

    @SubscribeEvent
    static void alTirar(ItemTossEvent evento) { if (es(evento.getPlayer().level())) evento.setCanceled(true); }

    @SubscribeEvent
    static void alCaer(LivingFallEvent evento) {
        if (evento.getEntity() instanceof Player j && es(j.level())) evento.setCanceled(true);
    }

    /** Cada zona crea sus enemigos y objetos: los que quedaron guardados de otra sesión sobran. */
    @SubscribeEvent
    static void alAparecer(EntityJoinLevelEvent evento) {
        if (!es(evento.getLevel())) return;
        boolean objeto = evento.getEntity() instanceof ItemEntity;
        // al rehacer los campos del pueblo, el trigo viejo se soltaría por el suelo
        if (objeto && nivel instanceof Prologo
                || evento.loadedFromDisk() && (objeto || evento.getEntity() instanceof EnemigoAbismo || evento.getEntity() instanceof Display)) evento.setCanceled(true);
    }

    // --- Fuego ------------------------------------------------------------------------------

    /** Bloques que prende una flecha de ceniza. */
    public static boolean prende(BlockState s) {
        return s.is(Registros.ZARZA.get()) || s.is(Registros.BRASERO.get());
    }

    public static void flechazo(ServerPlayer j, BlockPos p) {
        Efecto.en(j.serverLevel(), Efecto.Clase.FUEGO, p.getCenter().add(0, 0.1, 0), 1);
        if (nivel != null) nivel.flechazo(p);
    }

    public static void tirar(ServerPlayer j, BlockPos p) {
        j.level().playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1.6F, 0.6F);
        j.level().playSound(null, p, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 2, 0.5F);
        if (nivel != null) nivel.tirar(p);
    }

    public static void faena(ServerPlayer j, com.nueveabismos.escena.Paso.Boton b) { if (nivel != null && !Escenas.activa()) nivel.faena(j, b); }

    // --- Campanas --------------------------------------------------------------------------

    /** Un golpe fuerte del Badajo en lo agrietado que tenga delante: solo en lo más cercano, y una vez. */
    public static void golpearGrietas(ServerPlayer j, float radio, float arco) {
        BlockPos centro = j.blockPosition(), mejor = null;
        double cerca = radio * radio;
        int r = Mth.ceil(radio);
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-r, -1, -r), centro.offset(r, 2, r))) {
            if (!j.level().getBlockState(p).is(Registros.AGRIETADO.get())) continue;
            double dx = p.getX() + 0.5 - j.getX(), dz = p.getZ() + 0.5 - j.getZ(), d = dx * dx + dz * dz;
            float giro = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - j.getYRot());
            if (d > cerca || d > 2 && Math.abs(giro) > arco / 2) continue;
            cerca = d;
            mejor = p.immutable();
        }
        if (mejor == null) return;
        Vec3 v = mejor.getCenter();
        j.serverLevel().sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, Registros.AGRIETADO.get().defaultBlockState()), v.x, v.y, v.z, 40, 0.7, 0.8, 0.7, 0.15);
        j.level().playSound(null, mejor, SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 2, 0.6F);
        if (nivel != null) nivel.romper(mejor);
    }

    /** El Badajo hace sonar las campanas a su alcance. */
    public static void golpearCampanas(ServerPlayer j, float radio, float arco) {
        BlockPos centro = j.blockPosition();
        int r = Mth.ceil(radio);
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-r, -1, -r), centro.offset(r, 4, r))) {
            if (!j.level().getBlockState(p).is(Registros.CAMPANA.get())) continue;
            double dx = p.getX() + 0.5 - j.getX(), dz = p.getZ() + 0.5 - j.getZ();
            float giro = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - j.getYRot());
            if (dx * dx + dz * dz > radio * radio || Math.abs(giro) > arco / 2) continue;
            j.level().playSound(null, p, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.5F, 0.55F);
            j.level().playSound(null, p, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.5F, 0.8F);
            Efecto.en(j.serverLevel(), Efecto.Clase.LUZ, p.getCenter(), 24);
            if (nivel != null) nivel.sonar(p.immutable());
        }
    }
}
