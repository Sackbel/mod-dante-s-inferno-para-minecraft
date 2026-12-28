package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Llevar un ataúd a hombros entre los dos: «java feretro sala x z sala x z», de dónde y adónde. Cada uno lo agarra por un lado; si se separan
 * demasiado o cae uno, se suelta y se queda donde esté. Pesa: se anda despacio.
 */
final class Feretro implements Ganchos.Accion {
    /** Lo que se pueden separar mientras lo llevan, y desde dónde se agarra y se deja. */
    private static final double SUELTA = 5, DEJA = 2.6;
    private static final float ALCANCE = 2.8F;

    private Vec3 sitio, meta;
    private float giro;
    private Display.BlockDisplay caja;
    private final Set<Hermano> agarrado = EnumSet.noneOf(Hermano.class);
    private int reloj;

    @Override
    public void empezar(Circulo c, List<String> d) {
        sitio = suelo(c, d, 0);
        meta = suelo(c, d, 3);
        giro = haciaMeta();
        sacar(c);
        ofrecer(c);
    }

    private static Vec3 suelo(Circulo c, List<String> d, int i) { return c.en(d.get(i), Integer.parseInt(d.get(i + 1)), 0, Integer.parseInt(d.get(i + 2))); }

    private float haciaMeta() { return (float) (Mth.atan2(-(meta.x - sitio.x), meta.z - sitio.z) * Mth.RAD_TO_DEG); }

    private void sacar(Circulo c) {
        caja = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(Registros.ATAUD.get().de(Direction.NORTH, 2)));
        t.putInt("teleport_duration", 2);
        CompoundTag forma = new CompoundTag();
        forma.put("translation", lista(-0.5F, 0, -0.5F));
        forma.put("left_rotation", lista(0, 0, 0, 1));
        forma.put("scale", lista(1, 1, 1));
        forma.put("right_rotation", lista(0, 0, 0, 1));
        t.put("transformation", forma);
        CompoundTag todo = caja.saveWithoutId(new CompoundTag());
        caja.load(todo.merge(t));
        mover(sitio);
        c.mundo().addFreshEntity(caja);
    }

    private static net.minecraft.nbt.ListTag lista(float... v) {
        var l = new net.minecraft.nbt.ListTag();
        for (float x : v) l.add(net.minecraft.nbt.FloatTag.valueOf(x));
        return l;
    }

    private void mover(Vec3 p) { caja.moveTo(p.x, p.y, p.z, giro, 0); }

    /** A quien no lo tenga agarrado se le ofrece. */
    private void ofrecer(Circulo c) {
        for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO})
            c.dar(h, agarrado.contains(h) ? null : new Faena(sitio, ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.primero.agarrar"), true, j -> {
                if (!agarrado.add(h)) return;
                sonar(c, SoundEvents.WOOD_HIT, 0.6F);
                ofrecer(c);
            }));
    }

    private void sonar(Circulo c, net.minecraft.sounds.SoundEvent s, float tono) { c.mundo().playSound(null, sitio.x, sitio.y, sitio.z, s, SoundSource.BLOCKS, 1.4F, tono); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (reloj % 20 == 1) Efecto.en(c.mundo(), Efecto.Clase.SALIDA, meta, 0, 1, 30);
        if (agarrado.isEmpty()) return false;
        // quien lo agarra y se va, lo suelta
        boolean suelto = false;
        for (ServerPlayer j : todos) if (agarrado.contains(Hermano.de(j)) && (Caidos.caido(j) || j.position().distanceTo(sitio) > SUELTA)) suelto = true;
        if (todos.size() < 2 || suelto) {
            soltar(c);
            return false;
        }
        if (agarrado.size() < 2) return false;
        ServerPlayer a = todos.get(0), b = todos.get(1);
        for (ServerPlayer j : todos) j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 1, true, false, false));
        Vec3 va = a.position(), vb = b.position(), medio = va.add(vb).scale(0.5);
        if (va.distanceTo(vb) > SUELTA) {
            soltar(c);
            return false;
        }
        // solo se orienta con ellos si uno va a cada lado; pegados, sigue como iba
        if (va.subtract(vb).horizontalDistance() > 1) {
            float g = (float) (Mth.atan2(-(vb.x - va.x), vb.z - va.z) * Mth.RAD_TO_DEG);
            // el ataúd es igual de un lado que del otro: el giro más corto
            float d = Mth.wrapDegrees(g - giro);
            if (Math.abs(d) > 90) d = Mth.wrapDegrees(d + 180);
            giro = Mth.wrapDegrees(giro + Mth.clamp(d, -9, 9));
        }
        if (medio.distanceTo(sitio) > 0.01 && reloj % 14 == 0) sonar(c, SoundEvents.WOOD_STEP, 0.5F);
        sitio = new Vec3(medio.x, Math.min(va.y, vb.y), medio.z);
        mover(sitio.add(0, 0.85, 0));
        return sitio.distanceTo(meta) <= DEJA && dejar(c);
    }

    private void soltar(Circulo c) {
        agarrado.clear();
        // por si alguno estaba en el aire
        for (int i = 0; i < 6 && c.mundo().getBlockState(BlockPos.containing(sitio.x, sitio.y - 0.1, sitio.z)).getCollisionShape(c.mundo(), BlockPos.containing(sitio)).isEmpty(); i++)
            sitio = new Vec3(sitio.x, Math.ceil(sitio.y) - 1, sitio.z);
        mover(sitio);
        sonar(c, SoundEvents.ANVIL_LAND, 0.5F);
        ofrecer(c);
    }

    private boolean dejar(Circulo c) {
        BlockState s = Registros.ATAUD.get().de(Direction.fromYRot(giro), 2);
        BlockPos p = BlockPos.containing(meta).subtract(c.origen());
        if (c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) c.bloque(p.getX(), p.getY(), p.getZ(), s);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, meta, 10);
        sonar(c, SoundEvents.ANVIL_LAND, 0.4F);
        return true;
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) { return agarrado.size() < 2 ? sitio : sitio.add(meta.subtract(sitio).normalize().scale(Math.min(1, meta.distanceTo(sitio)))); }

    @Override
    public void acabar(Circulo c) {
        if (caja != null) caja.discard();
        caja = null;
        for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) c.dar(h, null);
    }
}
