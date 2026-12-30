package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java lumbre sala»: hacer una hoguera donde todo la apaga. Juntan cuatro haces de leña, David la prende con una flecha, y a partir de ahí uno sopla las brasas
 * mientras el otro se planta en guardia por donde venga el viento. Los sitios son del adorno «mano_helada»; detrás, «abrir hoguera».
 */
public final class Lumbre implements Ganchos.Accion {
    /** Dónde está cada haz: los dos primeros los recoge Daniel. Y hacia dónde queda en el montón. */
    static final int[][] HACES = {{11, -5}, {9, 9}, {-10, -7}, {-9, 9}};
    static final Direction[] LADOS = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};
    /** De dónde sopla cada vez: x, z. */
    private static final int[][] VIENTOS = {{-1, 0}, {1, 0}, {0, -1}};
    /** Fuerza de la llama: con la que prende, la que hay que darle y lo que gana al soplar; lo que tarda en poderse soplar otra vez. */
    public static final int EMPIEZA = 40, ENTERA = 100, SOPLIDO = 6, ENTRE = 14;
    /** Ticks sin viento, los que avisa y los que sopla; ráfagas que ha de aguantar. */
    public static final int CALMA = 70, AVISO = 40, SOPLA = 40, RAFAGAS = 3;
    private static final double TAPA = 2.4;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private final Map<Long, BlockState> antes = new LinkedHashMap<>();
    private final Map<Hermano, Integer> lleva = new EnumMap<>(Hermano.class), soplo = new EnumMap<>(Hermano.class);
    private final Map<Hermano, String> ofrecido = new EnumMap<>(Hermano.class);
    private final boolean[] cogido = new boolean[4];
    private Sala s;
    private int puestos, fuerza, reloj, viento, rafagas, apagones;

    static BlockPos haz(Sala s, int i) { return new BlockPos(s.x + HACES[i][0], s.y + 1, s.z + HACES[i][1]); }
    static BlockPos pila(Sala s, int i) { return new BlockPos(s.x + LADOS[i].getStepX(), s.y + 1, s.z + LADOS[i].getStepZ()); }

    @Override public void empezar(Circulo c, List<String> d) { s = c.sala(d.get(0)); }

    // --- Para las pruebas
    public int puestos() { return puestos; }
    public int fuerza() { return fuerza; }
    public int rafagas() { return rafagas; }
    public int apagones() { return apagones; }
    public boolean avisa() { return arde() && viento >= CALMA; }
    public boolean sopla() { return viento >= CALMA + AVISO; }
    public boolean arde() { return fuerza > 0; }
    /** Dónde hay que plantarse para parar esta ráfaga, y dónde se sopla. */
    public Vec3 abrigo(Circulo c) { int[] v = VIENTOS[rafagas % VIENTOS.length]; return c.en(s.id, v[0] * 3.4, 0, v[1] * 3.4); }
    public Vec3 fuelle(Circulo c) { return c.en(s.id, 1.6, 0, 2.2); }
    /** Uno en su sitio, en guardia. */
    public boolean tapado(Circulo c) { return c.hermanos().stream().anyMatch(j -> !Caidos.caido(j) && Combate.movimiento(j) == Movimiento.BLOQUEO && j.position().distanceTo(abrigo(c)) <= TAPA); }

    private void poner(Circulo c, BlockPos p, BlockState b) {
        antes.putIfAbsent(p.asLong(), c.obra().lienzo.en(p.asLong()));
        c.bloque(p.getX(), p.getY(), p.getZ(), b);
    }

    private static Component texto(String t) { return Component.translatable("faena.nueveabismos.regla.lumbre." + t); }
    private BlockPos centro() { return new BlockPos(s.x, s.y + 1, s.z); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (arde()) arder(c, todos);
        if (fuerza >= ENTERA && rafagas >= RAFAGAS) return true;
        ofrecer(c);
        return false;
    }

    // --- Leña ----------------------------------------------------------------------------------------------

    /** El haz que le toca, o -1. */
    private int suyo(Hermano h) {
        int desde = h == Hermano.SEPULTURERO ? 0 : 2;
        return !cogido[desde] ? desde : !cogido[desde + 1] ? desde + 1 : -1;
    }

    private void ofrecer(Circulo c) {
        for (Hermano h : DOS) {
            String que = lleva.containsKey(h) ? "deja" : puestos < 4 ? suyo(h) >= 0 ? "coge " + suyo(h) : null : arde() && fuerza < ENTERA ? "sopla" : null;
            if (java.util.Objects.equals(que, ofrecido.get(h))) continue;
            ofrecido.put(h, que);
            if (que == null) c.dar(h, null);
            else if (que.equals("deja")) c.dar(h, new Faena(c.en(s.id, 0, 0, 0), 3.4F, Boton.ACCION, texto("deja"), true, j -> dejar(c, j)));
            else if (que.equals("sopla")) c.dar(h, new Faena(c.en(s.id, 0, 0, 0), 3.4F, Boton.ACCION, texto("sopla"), true, j -> soplar(c, j)));
            else {
                int i = suyo(h);
                c.dar(h, new Faena(c.en(s.id, HACES[i][0], 0, HACES[i][1]), 2.4F, Boton.ACCION, texto("coge"), true, j -> coger(c, j, i)));
            }
        }
    }

    private void coger(Circulo c, ServerPlayer j, int i) {
        if (cogido[i] || lleva.containsKey(Hermano.de(j))) return;
        cogido[i] = true;
        lleva.put(Hermano.de(j), i);
        poner(c, haz(s, i), Blocks.AIR.defaultBlockState());
        Combate.representar(j, Movimiento.TIRAR);
        Reglas.sonar(c, j.position(), SoundEvents.WOOD_HIT, 1.2F, 0.8F);
    }

    private void dejar(Circulo c, ServerPlayer j) {
        Integer i = lleva.remove(Hermano.de(j));
        if (i == null) return;
        poner(c, pila(s, i), Vigilia.velada(LADOS[i], 0));
        if (++puestos == 4) poner(c, centro(), Vigilia.fuego(false));
        Combate.representar(j, Movimiento.TIRAR);
        Reglas.sonar(c, j.position(), SoundEvents.WOOD_PLACE, 1.4F, 0.7F + puestos * 0.06F);
    }

    // --- Fuego ---------------------------------------------------------------------------------------------

    @Override
    public void flecha(Circulo c, BlockPos p) {
        if (puestos < 4 || arde() || p.distManhattan(centro()) > 3) return;
        encender(c, EMPIEZA);
        Reglas.sonar(c, c.en(s.id, 0, 0, 0), SoundEvents.FIRECHARGE_USE, 1.6F, 0.8F);
    }

    private void encender(Circulo c, int cuanto) {
        boolean ardia = arde();
        fuerza = Math.clamp(cuanto, 0, ENTERA);
        if (ardia == arde()) return;
        viento = 0;
        poner(c, centro(), Vigilia.fuego(arde()));
    }

    private void soplar(Circulo c, ServerPlayer j) {
        Hermano h = Hermano.de(j);
        if (!arde() || reloj - soplo.getOrDefault(h, -99) < ENTRE || Caidos.caido(j)) return;
        soplo.put(h, reloj);
        encender(c, fuerza + SOPLIDO);
        Vec3 p = c.en(s.id, 0, 0, 0);
        c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.7, p.z, 14, 0.4, 0.3, 0.4, 0.04);
        Reglas.sonar(c, p, SoundEvents.BLAZE_SHOOT, 0.5F, 0.6F + fuerza * 0.006F);
    }

    private void arder(Circulo c, List<ServerPlayer> todos) {
        Vec3 p = c.en(s.id, 0, 0, 0);
        if (reloj % 3 == 0) c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.6 + fuerza * 0.008, p.z, 1 + fuerza / 16, 0.3, 0.1 + fuerza * 0.004, 0.3, 0.01);
        if (rafagas >= RAFAGAS || todos.size() < 2) return;
        viento++;
        if (viento < CALMA) return;
        int[] v = VIENTOS[rafagas % VIENTOS.length];
        if (viento == CALMA) {
            Reglas.sonar(c, abrigo(c), SoundEvents.ELYTRA_FLYING, 0.8F, 1.3F);
            for (ServerPlayer j : todos) Reglas.decir(j, "regla.lumbre.viento");
        }
        // la nieve cruza desde el lado que hay que tapar, y al que tapa se le para delante
        boolean tapado = tapado(c);
        for (int i = 0; i < (sopla() ? 6 : 2); i++) {
            double lado = c.azar().nextDouble() * 4 - 2, lejos = tapado ? 4 + c.azar().nextDouble() * 3 : c.azar().nextDouble() * 7;
            c.mundo().sendParticles(i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, p.x + v[0] * lejos + v[1] * lado, p.y + 0.3 + c.azar().nextDouble() * 1.8, p.z + v[1] * lejos + v[0] * lado, 0, -v[0], 0, -v[1], sopla() ? 0.7 : 0.25);
        }
        if (viento % 8 == 0) { Vec3 a = abrigo(c); c.mundo().sendParticles(ParticleTypes.END_ROD, a.x, a.y + 0.3, a.z, 3, 0.5, 0.1, 0.5, 0.01); }
        if (sopla() && !tapado) {
            encender(c, fuerza - 2);
            if (!arde()) {
                apagones++;
                Reglas.sonar(c, p, SoundEvents.FIRE_EXTINGUISH, 1.6F, 0.7F);
                for (ServerPlayer j : todos) Reglas.decir(j, "regla.lumbre.apagada");
                return;
            }
        }
        if (viento >= CALMA + AVISO + SOPLA) {
            viento = 0;
            rafagas++;
        }
    }

    // -------------------------------------------------------------------------------------------------------

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (lleva.containsKey(h)) return "regla.lumbre.deja";
        if (puestos < 4) return suyo(h) >= 0 ? "regla.lumbre" : "regla.lumbre.espera";
        if (!arde()) return h == Hermano.CAMPANERO ? "regla.lumbre.prende" : "regla.lumbre.prende.daniel";
        return avisa() && !tapado(c) ? "regla.lumbre.viento" : fuerza < ENTERA ? "regla.lumbre.sopla" : "regla.lumbre.aguanta";
    }

    @Override public BlockPos prende(Circulo c) { return puestos == 4 && !arde() ? centro() : null; }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (puestos < 4 && !lleva.containsKey(h) && suyo(h) >= 0) return c.en(s.id, HACES[suyo(h)][0] * 0.85, 0, HACES[suyo(h)][1] * 0.85);
        return h == Hermano.SEPULTURERO && avisa() ? abrigo(c) : fuelle(c);
    }

    @Override
    public void imitar(Circulo c, ServerPlayer j) {
        if (Hermano.de(j) == Hermano.SEPULTURERO && arde()) if (avisa() != (Combate.movimiento(j) == Movimiento.BLOQUEO)) Combate.recibir(j, new Paquetes.Accion(avisa() ? Paquetes.Tipo.BLOQUEO_INICIO : Paquetes.Tipo.BLOQUEO_FIN, 0, 0));
    }

    @Override
    public void acabar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        // la hoguera la deja puesta «abrir»
        antes.forEach((p, b) -> c.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), b));
        antes.clear();
    }
}
