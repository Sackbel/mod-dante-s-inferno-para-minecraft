package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java sogas sala tapa fondo»: bajan los dos subidos a una tapa que cuelga de dos sogas, como se baja una caja. Cada uno suelta la suya, y solo baja si van a la par:
 * a quien se adelanta se le vuelve atrás. A ratos se traba una, y la destraba el otro. La tapa es la trampilla de una «caida» del adorno «brocal_helado»;
 * detrás, «abrir tapa sogas».
 */
public final class Sogas implements Ganchos.Accion {
    /** Dónde está la tapa en su sala, y a qué distancia de su centro cuelga cada soga. */
    static final int Z = 13, SOGA = 4;
    /** Bloques que baja cada vez, ticks que tarda en bajar uno y los que puede ir uno por delante. */
    public static final int TRAMO = 3, POR_BLOQUE = 5, ESPERA = 50;
    private static final float CERCA = 2.2F;
    private static final double SITIO = 2.6;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private final Map<Hermano, Integer> suelta = new EnumMap<>(Hermano.class);
    private final Map<Hermano, String> ofrecido = new EnumMap<>(Hermano.class);
    private Sala s;
    private Puerta tapa;
    private BlockState tabla;
    private int hondo, baja, meta, reloj, tramos, resbalones;
    /** De quién es la soga trabada, o null. */
    private Hermano trabada;

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.sala(d.get(0));
        tapa = c.obra().puertas.get(d.get(1));
        hondo = s.y - c.sala(d.get(2)).y - 1;
        tabla = tapa.bloque(false);
    }

    // --- Para las pruebas
    public int baja() { return baja; }
    public int hondo() { return hondo; }
    public int resbalones() { return resbalones; }
    public Hermano trabada() { return trabada; }
    public boolean moviendo() { return baja < meta; }
    public Vec3 sitio(Circulo c, Hermano h) { return c.en(s.id, h == Hermano.SEPULTURERO ? SITIO : -SITIO, -baja, Z); }
    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    private static Component texto(String t) { return Component.translatable("faena.nueveabismos.regla.sogas." + t); }

    private boolean subido(Circulo c, ServerPlayer j) {
        Vec3 p = c.en(s.id, 0, -baja, Z).subtract(j.position());
        return p.horizontalDistance() < 5 && Math.abs(p.y) < 4;
    }

    private void capa(Circulo c, int y, BlockState b) { for (long p : tapa.celdas) c.bloque(BlockPos.getX(p), s.y - y, BlockPos.getZ(p), b); }

    /** Los dos cabos, a esa altura: por encima de la tapa van quedando tendidos. */
    private void cabos(Circulo c, int y, BlockState b) { for (int l = -1; l <= 1; l += 2) c.bloque(s.x + l * SOGA, s.y - y, s.z + Z, b); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        // en cuanto ha empezado a bajar, nadie se queda ni arriba ni abajo
        if (baja > 0) for (ServerPlayer j : todos) if (!subido(c, j)) {
            Vec3 p = sitio(c, Hermano.de(j));
            j.teleportTo(p.x, p.y, p.z);
            j.resetFallDistance();
        }
        if (moviendo()) {
            if (reloj % POR_BLOQUE == 0) bajar(c, todos);
            return false;
        }
        if (baja >= hondo) return true;
        if (todos.size() < 2) return false;
        // el que se ha adelantado no aguanta solo
        for (Hermano h : DOS) if (suelta.containsKey(h) && reloj - suelta.get(h) > ESPERA) {
            suelta.remove(h);
            resbalones++;
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, -baja, Z), h == Hermano.SEPULTURERO ? 0.8F : -0.8F, 1, 16);
            Reglas.sonar(c, sitio(c, h), SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
            for (ServerPlayer j : todos) Reglas.decir(j, "regla.sogas.par");
        }
        ofrecer(c);
        return false;
    }

    private void bajar(Circulo c, List<ServerPlayer> todos) {
        // primero la de abajo: en ningún momento les falta el suelo
        capa(c, baja + 1, tabla);
        capa(c, baja, Blocks.AIR.defaultBlockState());
        cabos(c, baja, Blocks.CHAIN.defaultBlockState());
        baja++;
        for (ServerPlayer j : todos) j.resetFallDistance();
        Vec3 p = c.en(s.id, 0, -baja, Z);
        Reglas.sonar(c, p, baja % 2 == 0 ? SoundEvents.CHAIN_STEP : SoundEvents.WOOD_STEP, 1.4F, 0.5F);
        if (baja < hondo) return;
        c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 30, 3, 0.2, 3, 0.02);
        Reglas.sonar(c, p, SoundEvents.WOOD_PLACE, 2, 0.4F);
    }

    // --- Lo de cada uno --------------------------------------------------------------------------------------

    private void ofrecer(Circulo c) {
        for (Hermano h : DOS) {
            String que = trabada != null ? trabada == h ? null : "destraba " + baja : suelta.containsKey(h) ? null : "suelta " + baja;
            if (Objects.equals(que, ofrecido.get(h))) continue;
            ofrecido.put(h, que);
            if (que == null) c.dar(h, null);
            else if (trabada != null) c.dar(h, new Faena(sitio(c, trabada), CERCA, Boton.GOLPE, texto("destraba"), true, j -> destrabar(c, j)));
            else c.dar(h, new Faena(sitio(c, h), CERCA, Boton.ACCION, texto("suelta"), true, j -> soltar(c, j)));
        }
    }

    private void retirar(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        ofrecido.clear();
    }

    private void soltar(Circulo c, ServerPlayer j) {
        if (moviendo() || trabada != null || suelta.containsKey(Hermano.de(j)) || Caidos.caido(j)) return;
        suelta.put(Hermano.de(j), reloj);
        Combate.representar(j, Movimiento.TIRAR);
        Reglas.sonar(c, j.position(), SoundEvents.CHAIN_PLACE, 1.4F, 0.7F);
        if (suelta.size() < 2 || c.hermanos().stream().anyMatch(k -> !subido(c, k))) return;
        suelta.clear();
        tramos++;
        // a un tercio y a dos tercios, una se traba antes de moverse
        int tercio = (hondo + TRAMO - 1) / TRAMO / 3;
        if (tramos == tercio + 1 || tramos == tercio * 2 + 1) {
            trabada = tramos == tercio + 1 ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
            Efecto.en(c.mundo(), Efecto.Clase.LADEO, c.en(s.id, 0, -baja, Z), trabada == Hermano.SEPULTURERO ? -1 : 1, 1, 24);
            Reglas.sonar(c, sitio(c, trabada), SoundEvents.CHAIN_HIT, 2, 0.4F);
        } else meta = Math.min(hondo, baja + TRAMO);
        retirar(c);
    }

    private void destrabar(Circulo c, ServerPlayer j) {
        if (trabada == null || trabada == Hermano.de(j)) return;
        Reglas.sonar(c, sitio(c, trabada), SoundEvents.CHAIN_BREAK, 2, 0.8F);
        trabada = null;
        meta = Math.min(hondo, baja + TRAMO);
        retirar(c);
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (moviendo() || baja >= hondo) return "regla.sogas.baja";
        if (trabada != null) return trabada == h ? "regla.sogas.trabada" : "regla.sogas.destraba";
        return suelta.containsKey(h) ? "regla.sogas.espera" : suelta.containsKey(otro(h)) ? "regla.sogas.ahora" : baja == 0 ? "regla.sogas" : "regla.sogas.par";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return baja >= hondo ? null : sitio(c, trabada != null ? trabada : h); }

    @Override
    public void acabar(Circulo c) {
        retirar(c);
        if (baja == 0) return;
        // la tapa vuelve arriba; si ya han llegado, la quita «abrir», y las sogas quedan tendidas
        capa(c, baja, Blocks.AIR.defaultBlockState());
        for (int y = 1; y < baja; y++) cabos(c, y, Blocks.AIR.defaultBlockState());
        capa(c, 0, tabla);
        baja = meta = 0;
    }
}
