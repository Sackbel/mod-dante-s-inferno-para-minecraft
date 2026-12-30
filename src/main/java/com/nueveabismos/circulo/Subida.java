package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. Por dónde se sube al pecho del último jefe: cuatro repisas de hueso y, de una a otra, unos peldaños que abre un hermano para los dos,
 * por turnos. Daniel tira de las raíces con la Segadora, David cuaja la sangre con una flecha, el Farol enseña lo que no se ve y la campana lo sostiene un rato.
 * Lo que se cierra solo deja de hacerlo cuando ya se ha pasado de ahí. Se pone y se quita entera; caerse solo cuesta volver a subir.
 */
final class Subida {
    /** Altura de cada repisa, dónde empieza y acaba (x), y el sitio de su costilla. */
    static final int[] ALTO = {4, 8, 12, 15};
    private static final int[][] LARGO = {{-10, -1}, {1, 10}, {-10, -1}, {-3, 5}};
    private static final double[][] COSTILLA = {{-7, 10}, {7, 10}, {-7.5, 10}, {1, 10}};
    /** Los peldaños que llevan a cada una: el primero, el más bajo; de cuál a cuál (x). */
    private static final int[][][] PELDANOS = {{{4, 5}, {2, 3}, {0, 1}}, {{-4, -3}, {-2, -1}, {0, 0}}, {{3, 4}, {1, 2}, {0, 0}}, {{-6, -5}, {-4, -4}}};
    private static final int DELANTE = 6, FONDO = 14, ANCHO = 9;
    /** Lo que aguantan la sangre cuajada y lo que sostiene la campana, cuánto antes avisan, y hasta dónde alumbra el Farol. */
    static final int CUAJADA = 240, TANIDO = 200, AVISO = 50, QUEDA = 30;
    private static final double LUZ = 7;
    private static final BlockPos ARGOLLA = new BlockPos(-6, 5, 6), CAMPANA = new BlockPos(-9, 14, 6);

    private final Map<BlockPos, BlockState> puestos = new HashMap<>();
    private final List<List<BlockPos>> pasos = new ArrayList<>();
    private boolean puesta;
    private int piso, queda;

    boolean puesta() { return puesta; }
    int piso() { return piso; }
    /** Si se puede pasar ya a la repisa que toca. */
    boolean abierta() { return queda != 0; }
    static Vec3 costilla(Circulo c, int k) { return CaidoNoveno.en(c, COSTILLA[k][0], ALTO[k], COSTILLA[k][1]); }
    /** Quién abre el paso a cada una. */
    static Hermano abre(int k) { return k % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO; }

    /** De la sala al plano del círculo. */
    private static BlockPos plano(Circulo c, int x, int y, int z) {
        Sala s = c.sala(CaidoNoveno.SALA);
        return new BlockPos(s.x + x, s.y + y, s.z + z);
    }
    private static BlockPos plano(Circulo c, BlockPos p) { return plano(c, p.getX(), p.getY(), p.getZ()); }

    /** En esa repisa, o en lo alto de sus peldaños. */
    static boolean en(Circulo c, ServerPlayer j, int k) {
        Vec3 v = j.position().subtract(CaidoNoveno.en(c, 0, 0, 0));
        return Math.abs(v.y - ALTO[k]) < 1.7 && v.z > DELANTE - 1.5 && v.x > LARGO[k][0] - 1 && v.x < LARGO[k][1] + 2;
    }

    // --- Poner y quitar ---------------------------------------------------------------------------------------------

    private void bloque(Circulo c, BlockPos p, BlockState s) { c.bloque(p.getX(), p.getY(), p.getZ(), s); }

    /** Donde no haya nada, y recordándolo para quitarlo. */
    private boolean poner(Circulo c, BlockPos p, BlockState s) {
        if (!puestos.containsKey(p) && !c.obra().hay(p.getX(), p.getY(), p.getZ()).isAir()) return false;
        puestos.put(p, s);
        bloque(c, p, s);
        return true;
    }

    void poner(Circulo c) {
        if (puesta) return;
        puesta = true;
        piso = queda = 0;
        for (int k = 0; k < ALTO.length; k++) for (int x = LARGO[k][0]; x <= LARGO[k][1]; x++) for (int z = DELANTE; z <= FONDO; z++) {
            // el canto, mordido
            if (z == DELANTE && (x == LARGO[k][0] || x == LARGO[k][1])) continue;
            BlockState s = z == DELANTE ? Blocks.BONE_BLOCK.defaultBlockState() : Segundo.azar(x / 2, z / 2 + k * 9, 1160, 3) == 0 ? Blocks.BLACKSTONE.defaultBlockState() : Segundo.azar(x, z + k * 9, 1161, 5) == 0 ? Noveno.nieve() : Noveno.firme();
            poner(c, plano(c, x, ALTO[k], z), s);
        }
        for (int k = 0; k < ALTO.length; k++) {
            List<BlockPos> l = new ArrayList<>();
            int base = k == 0 ? 0 : ALTO[k - 1];
            for (int i = 0; i < PELDANOS[k].length; i++) for (int x = PELDANOS[k][i][0]; x <= PELDANOS[k][i][1]; x++) for (int z = DELANTE; z <= ANCHO; z++) l.add(plano(c, x, base + 1 + i, z));
            pasos.add(l);
        }
        preparar(c);
        Efecto.en(c.mundo(), Efecto.Clase.LADEO, CaidoNoveno.en(c, 0, 0, 0), 0, 1, 40);
        Reglas.sonar(c, CaidoNoveno.en(c, 0, 6, 8), SoundEvents.BONE_BLOCK_BREAK, 4, 0.3F);
        for (int k = 0; k < ALTO.length; k++) Efecto.en(c.mundo(), Efecto.Clase.HIELO_ROTO, CaidoNoveno.en(c, (LARGO[k][0] + LARGO[k][1]) / 2.0, ALTO[k], 9), 1.8F);
    }

    /** Con todo el camino hecho. */
    void entera(Circulo c) {
        poner(c);
        while (piso < ALTO.length) siguiente(c);
    }

    void quitar(Circulo c) {
        for (BlockPos p : puestos.keySet()) bloque(c, p, Blocks.AIR.defaultBlockState());
        puestos.clear();
        pasos.clear();
        puesta = false;
        piso = queda = 0;
    }

    /** Lo que hay que tocar para abrir el paso siguiente. */
    private void preparar(Circulo c) {
        queda = 0;
        switch (piso) {
            case 0 -> poner(c, plano(c, ARGOLLA), Registros.PALANCA.get().defaultBlockState());
            case 1 -> pintar(c, 1, Registros.HIRVIENTE.get().defaultBlockState());
            case 3 -> poner(c, plano(c, CAMPANA), Registros.CAMPANA.get().defaultBlockState());
            default -> { }
        }
    }

    private void pintar(Circulo c, int k, BlockState s) { for (BlockPos p : pasos.get(k)) poner(c, p, s); }

    /** Los peldaños cierran el hueco donde haya alguien: se le sube encima. */
    private void apartar(Circulo c, int k) {
        for (ServerPlayer j : c.hermanos()) {
            BlockPos pies = j.blockPosition().subtract(c.origen());
            int alto = Integer.MIN_VALUE;
            for (BlockPos p : pasos.get(k)) if (p.getX() == pies.getX() && p.getZ() == pies.getZ() && p.getY() >= pies.getY() && p.getY() <= pies.getY() + 1) alto = Math.max(alto, p.getY());
            if (alto > Integer.MIN_VALUE) j.teleportTo(j.getX(), c.origen().getY() + alto + 1, j.getZ());
        }
    }

    private void abrir(Circulo c, int ticks, BlockState s, net.minecraft.sounds.SoundEvent suena, float tono) {
        boolean ya = queda != 0;
        queda = ticks;
        pintar(c, piso, s);
        apartar(c, piso);
        if (ya) return;
        Vec3 v = Vec3.atCenterOf(pasos.get(piso).get(pasos.get(piso).size() / 2).offset(c.origen()));
        Reglas.sonar(c, v, suena, 2, tono);
        c.mundo().sendParticles(ParticleTypes.CLOUD, v.x, v.y, v.z, 26, 2, 0.8, 1.4, 0.03);
    }

    private void cerrar(Circulo c) {
        queda = 0;
        pintar(c, piso, (piso == 1 ? Registros.HIRVIENTE.get() : Blocks.AIR).defaultBlockState());
        Reglas.sonar(c, costilla(c, piso), piso == 1 ? SoundEvents.BASALT_BREAK : SoundEvents.BEACON_DEACTIVATE, 2, 0.6F);
    }

    // --- Lo que lo abre ------------------------------------------------------------------------------------------------

    void palanca(Circulo c, BlockPos p) {
        if (!puesta || piso != 0 || queda != 0 || !p.equals(plano(c, ARGOLLA))) return;
        c.tirada(p, true);
        abrir(c, -1, Blocks.MUDDY_MANGROVE_ROOTS.defaultBlockState(), SoundEvents.ROOTS_BREAK, 0.5F);
    }

    void flecha(Circulo c, BlockPos p) {
        if (!puesta || piso != 1 || queda < 0 || !pasos.get(1).contains(p)) return;
        abrir(c, CUAJADA, Registros.COSTRA.get().defaultBlockState(), SoundEvents.LAVA_EXTINGUISH, 0.7F);
    }

    void campana(Circulo c, BlockPos p) {
        if (!puesta || piso != 3 || queda < 0 || !p.equals(plano(c, CAMPANA))) return;
        abrir(c, TANIDO, Registros.PUENTE.get().defaultBlockState(), SoundEvents.BEACON_ACTIVATE, 0.8F);
    }

    /** Partida la costilla de una, el camino hasta ella ya no se cierra y se prepara el siguiente. */
    void siguiente(Circulo c) {
        if (!puesta || piso >= ALTO.length) return;
        BlockState firme = switch (piso) { case 0 -> Blocks.MUDDY_MANGROVE_ROOTS.defaultBlockState(); case 1 -> Registros.COSTRA.get().defaultBlockState(); default -> Registros.PUENTE.get().defaultBlockState(); };
        pintar(c, piso, firme);
        apartar(c, piso);
        if (piso == 0) bloque(c, plano(c, ARGOLLA), Blocks.AIR.defaultBlockState());
        if (++piso < ALTO.length) preparar(c);
    }

    void tick(Circulo c, List<ServerPlayer> todos, int reloj) {
        if (!puesta || piso >= ALTO.length || queda < 0) return;
        if (piso == 2 && alumbrada(c, todos)) abrir(c, QUEDA, Registros.PUENTE.get().defaultBlockState(), SoundEvents.SOUL_ESCAPE.value(), 0.8F);
        else if (queda > 0) {
            queda--;
            if (queda == 0) cerrar(c);
            else if (queda == AVISO && piso == 1) pintar(c, 1, Registros.COSTRAVIVA.get().defaultBlockState());
            if (queda > 0 && queda <= AVISO && queda % 12 == 0 && piso != 2) Reglas.sonar(c, costilla(c, piso), piso == 1 ? SoundEvents.BASALT_HIT : SoundEvents.BELL_BLOCK, 1.4F, 0.5F + 0.4F * queda / AVISO);
        }
        if (queda != 0 || reloj % 10 != 0) return;
        // se le señala a quien le toca
        BlockPos q = piso == 0 ? plano(c, ARGOLLA) : piso == 3 ? plano(c, CAMPANA) : pasos.get(piso).get(pasos.get(piso).size() / 2);
        Vec3 v = Vec3.atCenterOf(q.offset(c.origen()));
        for (ServerPlayer j : todos) if (Hermano.de(j) == abre(piso))
            c.mundo().sendParticles(j, piso == 2 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD, true, v.x, v.y + 0.6, v.z, piso == 2 ? 4 : 6, piso == 2 ? 1.4 : 0.4, 0.5, piso == 2 ? 1.2 : 0.4, 0.01);
    }

    private boolean alumbrada(Circulo c, List<ServerPlayer> todos) {
        Vec3 o = Vec3.atCenterOf(pasos.get(2).get(pasos.get(2).size() / 2).offset(c.origen()));
        for (ServerPlayer j : todos) if (Arma.de(j) == Arma.FAROL && !Caidos.caido(j) && !Combate.sinArma(j) && j.position().distanceTo(o) < LUZ) return true;
        return !c.mundo().getEntitiesOfClass(FarolPuesto.class, new AABB(o, o).inflate(LUZ)).isEmpty();
    }

    /** Las pistas de cada paso, para quien lo abre y para el que espera. */
    String pista(Hermano h) {
        if (piso >= ALTO.length) return null;
        if (queda != 0) return "sube";
        return "paso." + piso + (abre(piso) == h ? "" : ".otro");
    }

    // --- Para las pruebas
    BlockPos toca(Circulo c) { return piso == 0 ? plano(c, ARGOLLA) : piso == 3 ? plano(c, CAMPANA) : piso < ALTO.length ? pasos.get(piso).get(0) : null; }
    int cuantos() { return puestos.size(); }
}
