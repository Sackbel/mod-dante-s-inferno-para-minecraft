package com.nueveabismos.juego;

import com.nueveabismos.Registros;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;

/**
 * Primer nivel: umbral, arena, abismo, puerta de los dos y pelea final, en línea recta hacia +Z sobre el vacío.
 * Las coordenadas son relativas al origen; se camina sobre y = 0.
 */
public class Nivel extends Mapa {
    public static final int ARENA = 0, ABISMO = 1, PUERTA = 2, FINAL = 3, SUPERADO = 4;
    public static final int TICKS_PUENTE = 300;
    private static final int[] INICIO = {3, 48, 79, 105, 105};

    public static final BlockPos CAMPANA_PUENTE = new BlockPos(10, 2, 54), CAMPANA_PUERTA = new BlockPos(8, 2, 96),
            LOSA_REJA = new BlockPos(-6, 1, 81), LOSA_PUERTA = new BlockPos(-8, 1, 96);
    public static final BlockPos[] RAICES = {new BlockPos(-6, 10, 62), new BlockPos(-6, 10, 71)};
    public enum Paso implements Hueco {
        UMBRAL(-2, 1, 17, 2, 4, 17), ARENA(-2, 1, 45, 2, 4, 45), CAMPANERO(5, 1, 50, 8, 4, 50), DOBLE(-3, 1, 101, 3, 5, 101);
        private final int[] c;
        Paso(int... c) { this.c = c; }
        @Override public int[] c() { return c; }
    }

    private static final int[] PUENTE = {5, 0, 57, 8, 0, 76};

    private int puente;
    private boolean rejaAbierta, umbralAbierto;

    public Nivel(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores) {
        super(mundo, origen, progreso, jugadores);
    }

    public boolean hayPuente() { return puente > 0; }

    @Override protected int inicio(int zona) { return INICIO[zona]; }
    @Override protected int ultima() { return SUPERADO; }

    // --- Avance ----------------------------------------------------------------------------

    @Override
    protected void avanzarZona(List<ServerPlayer> todos) {
        if (puente > 0 && --puente <= 60) {
            if (puente == 0) quitarPuente();
            else if (puente % 15 == 0) sonido(PUENTE[0], 1, 66, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.6F);
        }
        switch (zona()) {
            case ARENA -> {
                if (!umbralAbierto) {
                    umbralAbierto = true;
                    abrir(Paso.UMBRAL);
                    titulo(todos, "umbral");
                }
                if (todos.stream().allMatch(j -> z(j) > 21)) empezarPelea(Paso.UMBRAL);
            }
            case ABISMO -> {
                if (!rejaAbierta && pisada(todos, LOSA_REJA)) {
                    rejaAbierta = true;
                    abrir(Paso.CAMPANERO);
                }
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 77 && j.getY() >= origen.getY())) avanzar(PUERTA, todos, "puerta");
            }
            case PUERTA -> pisada(todos, LOSA_PUERTA);
            case FINAL -> {
                if (juntos(todos) && todos.stream().allMatch(j -> z(j) > 108)) empezarPelea(Paso.DOBLE);
            }
            default -> salida(todos, 130.5, 1);
        }
    }

    /** La campana del puente lo tiende un rato; la de la puerta solo sirve si el otro pisa la losa a la vez. */
    @Override
    public void campana(BlockPos p) {
        if (p.equals(CAMPANA_PUENTE) && zona() == ABISMO) {
            puente = TICKS_PUENTE;
            rellenar(PUENTE, Registros.PUENTE.get().defaultBlockState());
            sonido(6, 1, 58, SoundEvents.BEACON_ACTIVATE, 1.5F, 0.8F);
        } else if (p.equals(CAMPANA_PUERTA) && zona() == PUERTA && pisada(jugadores.get(), LOSA_PUERTA)) {
            abrir(Paso.DOBLE);
            avanzar(FINAL, jugadores.get(), "final");
        }
    }

    // --- Peleas ----------------------------------------------------------------------------

    @Override protected boolean oleadaDura(int numero) { return zona() == FINAL && numero == 2; }

    @Override
    protected boolean oleada(int numero) {
        if (numero > 2) return false;
        if (zona() == ARENA) {
            aparecer(Registros.OLVIDADO.get(), numero == 1 ? 32 : 37, numero == 1 ? 3 : 2);
            if (numero == 2) aparecer(Registros.RASTRERO.get(), 34, 2);
        } else {
            aparecer(Registros.LAPIDARIO.get(), 122, 1);
            if (numero == 1) aparecer(Registros.OLVIDADO.get(), 118, 1);
            else aparecer(Registros.RASTRERO.get(), 116, 2);
            aparecer(Registros.CANTERO.get(), 125, numero);
        }
        return true;
    }

    @Override
    protected void peleaGanada(List<ServerPlayer> todos) {
        if (zona() == ARENA) {
            abrir(Paso.UMBRAL);
            abrir(Paso.ARENA);
            avanzar(ABISMO, todos, "abismo");
        } else {
            abrir(Paso.DOBLE);
            avanzar(SUPERADO, todos, "superado");
        }
    }

    // --- Final y reinicio ------------------------------------------------------------------

    @Override
    public void reiniciarZona() {
        limpiarPelea();
        rejaAbierta = umbralAbierto = false;
        quitarPuente();
        poner(Paso.UMBRAL, zona() > ARENA);
        poner(Paso.ARENA, zona() > ARENA);
        poner(Paso.CAMPANERO, zona() > ABISMO);
        poner(Paso.DOBLE, zona() > PUERTA);
    }

    // --- Textos ----------------------------------------------------------------------------

    @Override
    protected Component pista(ServerPlayer j, List<ServerPlayer> todos) {
        boolean campanero = Hermano.de(j) == Hermano.CAMPANERO;
        String pista = switch (zona()) {
            case ARENA -> z(j) > 17 && !todos.stream().allMatch(o -> z(o) > 21) ? "espera" : null;
            case ABISMO -> !juntos(todos) ? "solo" : z(j) > 76 ? (campanero || rejaAbierta ? "espera" : "losa")
                    : !campanero ? "raiz" : !rejaAbierta ? "reja" : hayPuente() ? "cruza" : "campana";
            case PUERTA -> !juntos(todos) ? "solo" : campanero ? "campana_puerta" : "losa_puerta";
            case FINAL -> juntos(todos) ? null : "solo";
            default -> "salida";
        };
        return "raiz".equals(pista) ? Component.translatable("pista.nueveabismos.raiz", Component.keybind("key.nueveabismos.especial")) : texto(pista);
    }

    // --- Construcción ----------------------------------------------------------------------

    private void quitarPuente() {
        puente = 0;
        rellenar(PUENTE, Blocks.AIR.defaultBlockState());
    }

    @Override
    public void construir() {
        azar.setSeed(9);
        sala(0, 17, 7, 7);
        sala(17, 45, 13, 8);
        sala(45, 56, 13, 7);
        sala(76, 101, 13, 8);
        sala(101, 133, 15, 9);
        for (int z : new int[] {17, 45, 101, 133}) muro(z, z == 17 ? 13 : 15);
        // el abismo queda abierto por los dos lados
        caja(-12, 1, 56, 12, 9, 56, Blocks.AIR.defaultBlockState());
        caja(-12, 1, 76, 12, 9, 76, Blocks.AIR.defaultBlockState());
        // recinto de la campana, solo para el Campanero
        for (int z = 50; z <= 56; z++) for (int y = 1; y <= 5; y++) bloque(1, y, z, piedra());
        for (int x = 1; x <= 12; x++) for (int y = 1; y <= 5; y++) bloque(x, y, 50, piedra());
        colgarCampana(CAMPANA_PUENTE);
        colgarCampana(CAMPANA_PUERTA);
        losa(LOSA_REJA);
        losa(LOSA_PUERTA);
        for (BlockPos r : RAICES) {
            for (int x = -2; x <= 2; x++) for (int y = 1; y <= 4; y++) for (int z = -2; z <= 2; z++) {
                if (x * x + z * z + (y - 2) * (y - 2) * 2 <= 5) bloque(r.getX() + x, r.getY() + y, r.getZ() + z, y == 1 ? Blocks.MANGROVE_ROOTS.defaultBlockState() : suelo());
            }
            bloque(r.getX(), r.getY(), r.getZ(), Registros.RAIZ.get().defaultBlockState());
        }
        altar(4, 5);
        altar(7, 105);
        // luz de salida
        caja(-1, 0, 129, 2, 0, 132, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int[] t : new int[][] {{-5, 9}, {5, 9}, {-9, 27}, {9, 27}, {-9, 37}, {9, 37}, {-9, 90}, {9, 90}, {-11, 112}, {11, 112}, {-11, 124}, {11, 124}}) tumba(t[0], t[1]);
        reiniciarZona();
    }

    private void colgarCampana(BlockPos p) {
        for (int lado = -2; lado <= 2; lado += 4) for (int y = 1; y <= 4; y++) bloque(p.getX() + lado, y, p.getZ(), Blocks.BASALT.defaultBlockState());
        for (int x = -2; x <= 2; x++) bloque(p.getX() + x, 5, p.getZ(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        for (int y = p.getY() + 1; y <= 4; y++) bloque(p.getX(), y, p.getZ(), Blocks.CHAIN.defaultBlockState());
        bloque(p.getX(), p.getY(), p.getZ(), Registros.CAMPANA.get().defaultBlockState());
    }
}
