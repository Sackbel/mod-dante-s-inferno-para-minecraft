package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

/**
 * «java cienaga sala x z»: hay que cruzar los dos hasta allí sin quedarse demasiado en el barro hondo. A quien se hunde lo saca su hermano de unos
 * tirones; solo también se puede, pero cuesta mucho más. Dentro de una pelea va sin datos: dura lo que ella.
 */
public class Cienaga implements Ganchos.Accion {
    /** Ticks seguidos en el barro hasta quedarse clavado, y los que tarda en volver a agarrar tras salir. */
    public static final int AGUANTA = 60;
    static final int LIBRE = 90, TIRONES = 3, SOLO = 12;
    private static final double RADIO = 4;

    private static final class Pie {
        int hundido, libre, tirones, propios;
        boolean preso;
    }

    private final Map<Hermano, Pie> pies = new EnumMap<>(Hermano.class);
    private Vec3 meta;

    @Override
    public void empezar(Circulo c, List<String> datos) {
        if (datos.size() > 2) meta = c.en(datos.get(0), Double.parseDouble(datos.get(1)), 0, Double.parseDouble(datos.get(2)));
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) pies.put(h, new Pie());
    }

    /** En qué se hunden, y cómo se llama lo que lo cuenta: así sirve para otras aguas. */
    protected net.minecraft.world.level.block.Block agua() { return Registros.CIENAGA.get(); }
    protected String textos() { return "regla.cienaga"; }

    public boolean preso(Hermano h) { return pies.get(h).preso; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            Pie p = pies.get(Hermano.de(j));
            if (p != null) pisar(c, j, p, todos);
        }
        return meta != null && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO);
    }

    private void pisar(Circulo c, ServerPlayer j, Pie p, List<ServerPlayer> todos) {
        boolean dentro = c.mundo().getBlockState(j.blockPosition()).is(agua());
        if (p.libre > 0) p.libre--;
        if (p.preso) {
            // si cae o vuelve al punto de control, ya no está ahí
            if (!dentro || Caidos.caido(j)) soltar(c, j, p, false);
            else {
                j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 7, true, false, false));
                if (j.tickCount % 12 == 0) salpicar(c, j, 4);
            }
            return;
        }
        if (!dentro) p.hundido = Math.max(0, p.hundido - 4);
        else if (p.libre == 0 && !Caidos.caido(j) && ++p.hundido >= AGUANTA) apresar(c, j, p, todos);
        else if (p.hundido % 15 == 1) {
            salpicar(c, j, 3);
            Reglas.sonar(c, j.position(), SoundEvents.MUD_STEP, 0.9F, 1.1F - 0.6F * p.hundido / AGUANTA);
        }
    }

    private void apresar(Circulo c, ServerPlayer j, Pie p, List<ServerPlayer> todos) {
        p.preso = true;
        p.tirones = p.propios = 0;
        Hermano suyo = Hermano.de(j);
        salpicar(c, j, 24);
        Reglas.sonar(c, j.position(), SoundEvents.MUD_BREAK, 1.6F, 0.5F);
        c.dar(suyo, new Faena(j.position(), 3, Boton.ACCION, Component.translatable("faena.nueveabismos." + textos()), false, q -> tirar(c, j, p, false)));
        for (ServerPlayer o : todos) {
            if (o == j) Reglas.decir(j, textos());
            else {
                Reglas.decir(o, textos() + ".otro");
                // si él también está clavado, cada uno a lo suyo
                if (!pies.get(Hermano.de(o)).preso)
                    c.dar(Hermano.de(o), new Faena(j.position(), 4, Boton.ACCION, Component.translatable("faena.nueveabismos." + textos() + ".otro"), true, q -> tirar(c, j, p, true)));
            }
        }
    }

    private void tirar(Circulo c, ServerPlayer j, Pie p, boolean hermano) {
        if (!p.preso) return;
        salpicar(c, j, 6);
        Reglas.sonar(c, j.position(), SoundEvents.HONEY_BLOCK_SLIDE, 1.2F, 0.8F);
        if (hermano ? ++p.tirones >= TIRONES : ++p.propios >= SOLO) soltar(c, j, p, true);
    }

    private void soltar(Circulo c, ServerPlayer j, Pie p, boolean suena) {
        p.preso = false;
        p.hundido = 0;
        p.libre = LIBRE;
        j.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (suena) {
            salpicar(c, j, 30);
            Reglas.sonar(c, j.position(), SoundEvents.SLIME_BLOCK_BREAK, 1.6F, 0.6F);
        }
        Hermano suyo = Hermano.de(j);
        c.dar(suyo, null);
        // el otro puede seguir clavado con su propia faena
        for (var e : pies.entrySet()) if (e.getKey() != suyo && !e.getValue().preso) c.dar(e.getKey(), null);
    }

    private void salpicar(Circulo c, ServerPlayer j, int cuanto) {
        c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, agua().defaultBlockState()), j.getX(), j.getY() + 0.95, j.getZ(), cuanto, 0.4, 0.1, 0.4, 0.1);
    }

    @Override
    public void acabar(Circulo c) {
        for (ServerPlayer j : c.hermanos()) j.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        for (Hermano h : pies.keySet()) c.dar(h, null);
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return meta; }
}
