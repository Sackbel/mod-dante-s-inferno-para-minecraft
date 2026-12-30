package com.nueveabismos.juego;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.FarolPuesto;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Nivel de prueba de las segundas armas: altares, sendero oculto, braseros y pelea final contra dos Lapidarios. */
public final class NivelDos extends Mapa {
    public static final int ARMAS = 0, SENDERO = 1, BRASEROS = 2, FINAL = 3, SUPERADO = 4;
    public static final int TICKS_BRASERO = 280;
    /** Hasta dónde alumbra el Farol lo que está oculto. */
    public static final double LUZ = 6.5;
    /** Lo oculto tarda un poco en desvanecerse, para que un paso en falso no sea el final. */
    private static final int TICKS_OCULTAR = 25;
    private static final int[] INICIO = {3, 45, 88, 116, 116};

    /** Se avanza hacia +Z, así que +X queda a la izquierda. */
    public static final BlockPos ALTAR_FAROL = new BlockPos(5, 1, 10), ALTAR_ARCO = new BlockPos(-5, 1, 10);
    /** Centro de cada plataforma de tres por tres del sendero. */
    public static final BlockPos[] PLATAFORMAS = {new BlockPos(0, 0, 59), new BlockPos(-3, 0, 63), new BlockPos(-1, 0, 67),
            new BlockPos(3, 0, 71), new BlockPos(4, 0, 75), new BlockPos(1, 0, 79), new BlockPos(0, 0, 82)};
    public static final BlockPos[] PEBETEROS = {new BlockPos(-9, 5, 93), new BlockPos(9, 5, 100), new BlockPos(-9, 5, 107)};
    private static final int[] ZARZAS = {-12, -2, 69, 12, 4, 69};

    public enum Paso implements Hueco {
        SALA(-2, 1, 17, 2, 4, 17), ARENA(-2, 1, 41, 2, 4, 41), PUERTA(-3, 1, 112, 3, 5, 112);
        private final int[] c;
        Paso(int... c) { this.c = c; }
        @Override public int[] c() { return c; }
    }

    private final int[] visible = new int[PLATAFORMAS.length], mostrado = new int[PEBETEROS.length], encendido = new int[PEBETEROS.length];
    private boolean presentado, salaAbierta;
    private ItemEntity farol, arco;

    public NivelDos(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores) {
        super(mundo, origen, progreso, jugadores);
    }

    @Override protected int inicio(int zona) { return INICIO[zona]; }
    @Override protected int ultima() { return SUPERADO; }
    @Override public boolean segundasArmas() { return zona() > ARMAS; }

    public boolean plataformaVisible(int i) { return visible[i] > 0; }
    public boolean encendido(int i) { return encendido[i] > 0; }
    public boolean hayZarzas() { return mundo.getBlockState(origen.offset(0, 1, ZARZAS[2])).is(Registros.ZARZA.get()); }

    // --- Avance ----------------------------------------------------------------------------

    @Override
    protected void avanzarZona(List<ServerPlayer> todos) {
        switch (zona()) {
            case ARMAS -> armas(todos);
            case SENDERO -> {
                for (int i = 0; i < PLATAFORMAS.length; i++) revelar(i, alumbrado(todos, PLATAFORMAS[i]));
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 85 && j.getY() >= origen.getY())) avanzar(BRASEROS, todos, "braseros");
            }
            case BRASEROS -> braseros(todos);
            case FINAL -> {
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 119)) empezarPelea(Paso.PUERTA);
            }
            default -> salida(todos, 143.5, 0);
        }
    }

    /** Cada hermano recoge la suya en su altar; con las dos se abre la sala. */
    private void armas(List<ServerPlayer> todos) {
        if (!presentado) {
            presentado = true;
            titulo(todos, "armas");
        }
        farol = altar(todos, farol, ALTAR_FAROL, Hermano.SEPULTURERO);
        arco = altar(todos, arco, ALTAR_ARCO, Hermano.CAMPANERO);
        if (!juntos(todos) || !todos.stream().allMatch(j -> j.getData(Registros.SEGUNDA))) return;
        if (!salaAbierta) {
            salaAbierta = true;
            abrir(Paso.SALA);
        }
        if (todos.stream().allMatch(j -> z(j) > 20)) empezarPelea(Paso.SALA);
    }

    private ItemEntity altar(List<ServerPlayer> todos, ItemEntity muestra, BlockPos p, Hermano h) {
        Vec3 c = local(p.getX() + 0.5, 1.6, p.getZ() + 0.5);
        for (ServerPlayer j : todos) {
            if (Hermano.de(j) != h || j.getData(Registros.SEGUNDA) || j.distanceToSqr(c) > 5) continue;
            j.setData(Registros.SEGUNDA, true);
            Partida.equipar(j);
            Efecto.en(mundo, Efecto.Clase.LUZ, c.add(0, 0.6, 0), 40);
            sonido(p.getX(), 1, p.getZ(), SoundEvents.TOTEM_USE, 0.6F, 1.3F);
            j.displayClientMessage(Component.translatable("juego.nueveabismos.arma", h.segunda.objeto().getDescription()), true);
        }
        boolean falta = todos.stream().noneMatch(j -> Hermano.de(j) == h && j.getData(Registros.SEGUNDA));
        if (!falta) {
            if (muestra != null) muestra.discard();
            return null;
        }
        if (muestra != null && muestra.isAlive()) return muestra;
        ItemEntity nueva = new ItemEntity(mundo, c.x, c.y, c.z, h.segunda.objeto().getDefaultInstance(), 0, 0, 0);
        nueva.setNoGravity(true);
        nueva.setNeverPickUp();
        nueva.setUnlimitedLifetime();
        mundo.addFreshEntity(nueva);
        return nueva;
    }

    /** Alumbra el Farol en la mano, también si se acaba de dejar en el suelo. */
    private boolean alumbrado(List<ServerPlayer> todos, BlockPos p) {
        Vec3 c = local(p.getX() + 0.5, 1, p.getZ() + 0.5);
        if (todos.stream().anyMatch(j -> Arma.de(j) == Arma.FAROL && cerca(j.position(), c))) return true;
        return !mundo.getEntitiesOfClass(FarolPuesto.class, new AABB(c, c).inflate(LUZ, 5, LUZ), f -> cerca(f.position(), c)).isEmpty();
    }

    private static boolean cerca(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance() <= LUZ && Math.abs(a.y - b.y) < 5; }

    private void revelar(int i, boolean luz) {
        boolean antes = visible[i] > 0;
        visible[i] = luz ? TICKS_OCULTAR : Math.max(0, visible[i] - 1);
        if (antes == visible[i] > 0) return;
        plataforma(i, visible[i] > 0);
        BlockPos p = PLATAFORMAS[i];
        if (visible[i] > 0) sonido(p.getX(), 0, p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.7F + i * 0.08F);
    }

    private void plataforma(int i, boolean si) {
        BlockPos p = PLATAFORMAS[i];
        caja(p.getX() - 1, 0, p.getZ() - 1, p.getX() + 1, 0, p.getZ() + 1, (si ? Registros.PUENTE.get() : Blocks.AIR).defaultBlockState());
    }

    private void braseros(List<ServerPlayer> todos) {
        int ardiendo = 0;
        for (int i = 0; i < PEBETEROS.length; i++) {
            BlockPos p = PEBETEROS[i];
            if (alumbrado(todos, new BlockPos(p.getX(), 0, p.getZ()))) mostrado[i] = TICKS_OCULTAR;
            else if (mostrado[i] > 0) mostrado[i]--;
            if (encendido[i] > 0 && --encendido[i] == 0) sonido(p.getX(), p.getY(), p.getZ(), SoundEvents.FIRE_EXTINGUISH, 1.5F, 0.7F);
            if (encendido[i] > 0) ardiendo++;
            brasero(i);
        }
        if (ardiendo < PEBETEROS.length || !juntos(todos)) return;
        abrir(Paso.PUERTA);
        avanzar(FINAL, todos, "final2");
    }

    /** Solo se ve a la luz del Farol o mientras arde. */
    private void brasero(int i) {
        BlockState s = encendido[i] > 0 || mostrado[i] > 0
                ? Registros.BRASERO.get().defaultBlockState().setValue(Brasero.ENCENDIDO, encendido[i] > 0) : Blocks.AIR.defaultBlockState();
        if (mundo.getBlockState(origen.offset(PEBETEROS[i])) != s) mundo.setBlock(origen.offset(PEBETEROS[i]), s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    @Override
    public void flecha(BlockPos p) {
        if (zona() == BRASEROS) {
            for (int i = 0; i < PEBETEROS.length; i++) {
                if (!p.equals(PEBETEROS[i])) continue;
                encendido[i] = TICKS_BRASERO;
                Efecto.en(mundo, Efecto.Clase.BRASERO, local(p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5), 0, 1, TICKS_BRASERO);
                brasero(i);
                sonido(p.getX(), p.getY(), p.getZ(), SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
            }
        } else if (zona() == SENDERO && p.getZ() == ZARZAS[2] && hayZarzas()) {
            rellenar(ZARZAS, Blocks.AIR.defaultBlockState());
            Vec3 c = local(0.5, 1.5, ZARZAS[2] + 0.5);
            Efecto.en(mundo, Efecto.Clase.INCENDIO, c, 6);
            sonido(0, 1, ZARZAS[2], SoundEvents.FIRECHARGE_USE, 2, 0.6F);
        }
    }

    // --- Peleas ----------------------------------------------------------------------------

    @Override protected boolean oleadaDura(int numero) { return zona() != ARMAS && numero == 2; }

    @Override
    protected boolean oleada(int numero) {
        if (numero > 2) return false;
        if (zona() == ARMAS) {
            aparecer(Registros.OLVIDADO.get(), 33, numero);
            aparecer(numero == 1 ? Registros.RASTRERO.get() : Registros.CANTERO.get(), numero == 1 ? 31 : 36, 2);
        } else if (numero == 1) {
            aparecer(Registros.OLVIDADO.get(), 131, 3);
            aparecer(Registros.ESCRIBANO.get(), 135, 1);
        } else {
            aparecer(Registros.LAPIDARIO.get(), 134, 2);
            aparecer(Registros.RASTRERO.get(), 128, 1);
            aparecer(Registros.ESCRIBANO.get(), 137, 1);
        }
        return true;
    }

    @Override
    protected void peleaGanada(List<ServerPlayer> todos) {
        if (zona() == ARMAS) {
            abrir(Paso.SALA);
            abrir(Paso.ARENA);
            avanzar(SENDERO, todos, "sendero");
        } else {
            abrir(Paso.PUERTA);
            avanzar(SUPERADO, todos, "superado2");
        }
    }

    @Override
    public void reiniciarZona() {
        limpiarPelea();
        presentado = salaAbierta = false;
        poner(Paso.SALA, zona() > ARMAS);
        poner(Paso.ARENA, zona() > ARMAS);
        poner(Paso.PUERTA, zona() > BRASEROS);
        for (int i = 0; i < PLATAFORMAS.length; i++) {
            // superado el sendero, queda a la vista
            visible[i] = 0;
            plataforma(i, zona() > SENDERO);
        }
        rellenar(ZARZAS, (zona() > SENDERO ? Blocks.AIR : Registros.ZARZA.get()).defaultBlockState());
        for (int i = 0; i < PEBETEROS.length; i++) {
            mostrado[i] = encendido[i] = 0;
            brasero(i);
        }
    }

    // --- Textos ----------------------------------------------------------------------------

    @Override
    protected Component pista(ServerPlayer j, List<ServerPlayer> todos) {
        boolean campanero = Hermano.de(j) == Hermano.CAMPANERO;
        if (zona() < SUPERADO && !juntos(todos)) return texto("solo");
        if (zona() > ARMAS && zona() < FINAL && Arma.de(j) != Hermano.de(j).segunda) {
            return Component.translatable("pista.nueveabismos.cambiar", Component.keybind("key.hotbar.2"), Hermano.de(j).segunda.objeto().getDescription());
        }
        return texto(switch (zona()) {
            case ARMAS -> !j.getData(Registros.SEGUNDA) ? (campanero ? "altar_arco" : "altar_farol")
                    : !salaAbierta || z(j) > 17 && todos.stream().anyMatch(o -> z(o) <= 20) ? "espera" : null;
            case SENDERO -> z(j) > 85 ? "espera" : campanero ? (hayZarzas() ? "zarzas" : "sigue_luz") : "alumbra";
            case BRASEROS -> campanero ? "enciende" : "busca";
            case FINAL -> null;
            default -> "salida";
        });
    }

    // --- Construcción ----------------------------------------------------------------------

    @Override
    public void construir() {
        azar.setSeed(21);
        sala(0, 17, 9, 8);
        sala(17, 41, 13, 8);
        sala(41, 57, 13, 7);
        sala(84, 112, 13, 9);
        sala(112, 146, 15, 9);
        for (int z : new int[] {17, 41, 112, 146}) muro(z, z == 17 ? 13 : 15);
        // el abismo queda abierto por los dos lados
        caja(-12, 1, 57, 12, 9, 57, Blocks.AIR.defaultBlockState());
        caja(-12, 1, 84, 12, 9, 84, Blocks.AIR.defaultBlockState());
        for (BlockPos p : new BlockPos[] {ALTAR_FAROL, ALTAR_ARCO}) {
            caja(p.getX() - 1, 0, p.getZ() - 1, p.getX() + 1, 0, p.getZ() + 1, Blocks.CRYING_OBSIDIAN.defaultBlockState());
            bloque(p.getX(), 0, p.getZ(), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            for (int s = -2; s <= 2; s += 4) {
                bloque(p.getX() + s, 1, p.getZ() + 2, Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState());
                bloque(p.getX() + s, 2, p.getZ() + 2, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
            }
        }
        for (BlockPos p : PEBETEROS) {
            for (int y = 1; y < p.getY(); y++) bloque(p.getX(), y, p.getZ(), Blocks.BASALT.defaultBlockState());
            bloque(p.getX(), p.getY() - 1, p.getZ(), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
        }
        altar(6, 5);
        altar(7, 116);
        // luz de salida
        caja(-1, 0, 142, 2, 0, 145, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int[] t : new int[][] {{-9, 25}, {9, 25}, {-9, 36}, {9, 36}, {-8, 49}, {8, 49}, {5, 90}, {-5, 100}, {5, 108}, {-11, 122}, {11, 122}, {-11, 138}, {11, 138}}) tumba(t[0], t[1]);
        reiniciarZona();
    }
}
