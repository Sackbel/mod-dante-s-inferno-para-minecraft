package com.nueveabismos.circulo;

import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java saetas sala x z [puerta puerta...]»: llegar los dos allí mientras tiran, por turnos, desde los dos lados. Se avisa con un cuerno y se ven venir.
 * Está a cubierto quien tenga algo macizo por ese lado, quien levante la guardia y quien se arrime a un hermano que la levanta. Las puertas son estacadas:
 * una la aparta el sepulturero y la siguiente el campanero, y quien trabaja no puede cubrirse. Detrás, «abrir» con las mismas. Sin datos, en una pelea.
 */
public final class Saetas implements Ganchos.Accion {
    public static final int CADA = 150, AVISO = 46, LLUEVEN = 42, GOLPES = 8;
    /** Hasta dónde tapa la guardia de un hermano. */
    public static final double ARRIMA = 2.6;
    private static final int ENTRE = 14, ENTRE_TOQUES = 5;
    private static final double LLEGA = 4;
    private static final float DANO = 3, DANO_ENEMIGO = 7, REPARTE = 9, ALCANCE = 3.2F;

    private Sala s;
    private Vec3 meta;
    private List<String> puertas = List.of();
    private int reloj = CADA - 70, lado = -1, cual, golpes, ultimo = -99;
    private final Set<Hermano> alRaso = EnumSet.noneOf(Hermano.class);

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = d.isEmpty() ? c.campo() : c.sala(d.get(0));
        if (d.size() > 2) {
            meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
            puertas = List.copyOf(d.subList(3, d.size()));
        }
        ofrecer(c);
    }

    // --- Para las pruebas
    /** De qué lado vienen: 1, desde +x. */
    public int lado() { return lado; }
    public int cual() { return cual; }
    public boolean avisa() { return reloj < AVISO; }
    public boolean llueven() { return reloj >= AVISO && reloj < AVISO + LLUEVEN; }
    /** A quién le toca la estacada de ahora, o null si no queda ninguna. */
    public Hermano turno() { return cual >= puertas.size() ? null : cual % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO; }

    private Vec3 puesto(Circulo c) {
        var l = c.obra().puertas.get(puertas.get(cual)).celdas;
        double x = 0, z = 1e9;
        for (long p : l) {
            x += BlockPos.getX(p);
            z = Math.min(z, BlockPos.getZ(p));
        }
        BlockPos o = c.origen();
        return new Vec3(o.getX() + Math.floor(x / l.size()) + 0.5, o.getY() + s.y + 1, o.getZ() + z - 0.7);
    }

    private void ofrecer(Circulo c) {
        Hermano h = turno();
        if (h != null) c.dar(h, new Faena(puesto(c), ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.saetas"), true, j -> apartar(c, h)));
    }

    private void apartar(Circulo c, Hermano h) {
        if (turno() != h || reloj - ultimo >= 0 && reloj - ultimo < ENTRE_TOQUES) return;
        ultimo = reloj;
        Vec3 p = puesto(c);
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), p.x, p.y + 1, p.z + 0.7, 8, 1.2, 0.5, 0.2, 0.05);
        Reglas.sonar(c, p, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.9F, 0.6F + 0.05F * golpes);
        if (++golpes < GOLPES) return;
        golpes = 0;
        c.dar(h, null);
        c.abrir(puertas.get(cual++));
        Reglas.sonar(c, p, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.7F);
        ofrecer(c);
    }

    private boolean guardia(ServerPlayer j) { return !Caidos.caido(j) && Combate.movimiento(j) == Movimiento.BLOQUEO; }

    public boolean cubierto(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        if (Vendaval.resguardado(c, j.blockPosition(), lado, 0)) return true;
        for (ServerPlayer o : todos) if (guardia(o) && (o == j || o.position().distanceTo(j.position()) <= ARRIMA)) return true;
        return false;
    }

    private boolean enCampo(Circulo c, Vec3 v) {
        Vec3 p = v.subtract(Vec3.atLowerCornerOf(c.origen()));
        return s.borde((int) Math.floor(p.x), (int) Math.floor(p.z)) < 1;
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (meta != null && cual >= puertas.size() && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= LLEGA)) return true;
        alRaso.clear();
        if (++reloj >= CADA) {
            reloj = 0;
            ultimo = -99;
            lado = -lado;
            soltar(c, todos);
        }
        if (reloj >= AVISO + LLUEVEN) return false;
        for (ServerPlayer j : todos) if (!cubierto(c, j, todos)) alRaso.add(Hermano.de(j));
        if (reloj < AVISO) return false;
        int t = reloj - AVISO;
        if (t % 5 == 0) for (ServerPlayer j : todos) if (enCampo(c, j.position())) Reglas.sonar(c, j.position().add(c.azar().nextInt(9) - 4, 0, c.azar().nextInt(9) - 4), SoundEvents.ARROW_HIT, 0.9F, 0.7F + c.azar().nextFloat() * 0.4F);
        if (t % ENTRE != 4) return false;
        for (ServerPlayer j : todos) {
            if (!enCampo(c, j.position()) || Caidos.caido(j)) continue;
            if (!alRaso.contains(Hermano.de(j))) {
                if (guardia(j)) Reglas.sonar(c, j.position(), SoundEvents.SHIELD_BLOCK, 1, 0.8F + c.azar().nextFloat() * 0.3F);
            } else if (!Combate.esquivando(j) && j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano)) {
                Efecto.sobre(j, Efecto.Clase.SANGRE, lado > 0 ? 90 : -90, 0.7F, 0);
                // quien trabaja al raso pierde lo que llevaba
                if (Hermano.de(j) == turno()) golpes = Math.max(0, golpes - 2);
            }
        }
        // a los enemigos también les caen
        if (meta == null && !todos.isEmpty()) for (EnemigoAbismo e : List.copyOf(c.enemigos()))
            if (e.isAlive() && c.azar().nextInt(3) == 0 && !Vendaval.resguardado(c, e.blockPosition(), lado, 0)) e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO);
        return false;
    }

    /** Suena el cuerno de ese lado y salen todas a la vez: tardan en llegar lo que dura el aviso. */
    private void soltar(Circulo c, List<ServerPlayer> todos) {
        Vec3 antes = null;
        for (ServerPlayer j : todos) {
            Vec3 p = j.position();
            if (!enCampo(c, p)) continue;
            Reglas.sonar(c, p.add(lado * 14, 4, 0), SoundEvents.RAID_HORN.value(), 5, lado > 0 ? 0.8F : 1);
            Reglas.sonar(c, p.add(lado * 9, 3, 0), SoundEvents.CROSSBOW_SHOOT, 2, 0.5F);
            // juntos les basta con una bandada
            if (antes != null && antes.distanceTo(p) < 9) continue;
            Efecto.en(c.mundo(), Efecto.Clase.SAETAS, p.add(0, 0.2, 1), lado, REPARTE, AVISO);
            antes = p;
        }
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (alRaso.contains(h)) return h == turno() ? "regla.saetas.cubrete" : lado > 0 ? "regla.saetas.izquierda" : "regla.saetas.derecha";
        Hermano t = turno();
        return t == null ? null : t == h ? "regla.saetas.aparta" : "regla.saetas.cubre";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return turno() != null ? puesto(c) : meta; }
    @Override public void acabar(Circulo c) { for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.dar(h, null); }
}
