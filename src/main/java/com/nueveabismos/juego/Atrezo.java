package com.nueveabismos.juego;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Objetos que se ven y se mueven sin ser bloques: una campana que se balancea, su soga... */
public final class Atrezo {
    private Atrezo() {}

    /** {@code esquina}: desde el punto de giro hasta la esquina inferior del bloque, ya a su tamaño. */
    public static Display bloque(ServerLevel mundo, Vec3 donde, BlockState s, Vector3f esquina, Vector3f talla) {
        CompoundTag t = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(s));
        return crear(EntityType.BLOCK_DISPLAY, mundo, donde, t, esquina, new Quaternionf(), talla);
    }

    public static Display objeto(ServerLevel mundo, Vec3 donde, ItemStack que, Quaternionf giro, float talla) {
        CompoundTag t = new CompoundTag();
        t.put("item", que.save(mundo.registryAccess()));
        return crear(EntityType.ITEM_DISPLAY, mundo, donde, t, new Vector3f(), giro, new Vector3f(talla));
    }

    public static Display letrero(ServerLevel mundo, Vec3 donde, Component texto, float giro, float talla, int color) {
        CompoundTag t = new CompoundTag();
        t.putString("text", Component.Serializer.toJson(texto.copy().withColor(color), mundo.registryAccess()));
        t.putInt("background", 0);
        t.putInt("line_width", 2000);
        CompoundTag luz = new CompoundTag();
        luz.putInt("block", 13);
        luz.putInt("sky", 0);
        t.put("brightness", luz);
        Display d = crear(EntityType.TEXT_DISPLAY, mundo, donde, t, new Vector3f(), new Quaternionf(), new Vector3f(talla));
        d.setYRot(giro);
        return d;
    }

    private static Display crear(EntityType<? extends Display> tipo, ServerLevel mundo, Vec3 donde, CompoundTag t, Vector3f mueve, Quaternionf giro, Vector3f talla) {
        Display d = tipo.create(mundo);
        d.moveTo(donde.x, donde.y, donde.z, 0, 0);
        t.put("transformation", transformacion(mueve, giro, talla));
        cambiar(d, t);
        mundo.addFreshEntity(d);
        return d;
    }

    /** Lo va a mover el servidor cada tick: que en pantalla vaya seguido. */
    public static Display deslizar(Display d, int ticks) {
        CompoundTag t = new CompoundTag();
        t.putInt("teleport_duration", ticks);
        cambiar(d, t);
        return d;
    }

    /** Se ve con esa luz, de 0 a 15, haya la que haya donde está. */
    public static Display alumbrar(Display d, int luz) {
        CompoundTag t = new CompoundTag(), b = new CompoundTag();
        b.putInt("block", luz);
        b.putInt("sky", 0);
        t.put("brightness", b);
        cambiar(d, t);
        return d;
    }

    /** Pasa a esa forma poco a poco. */
    public static void mover(Display d, Vector3f mueve, Quaternionf giro, Vector3f talla, int ticks) {
        CompoundTag t = new CompoundTag();
        t.put("transformation", transformacion(mueve, giro, talla));
        t.putInt("interpolation_duration", ticks);
        t.putInt("start_interpolation", 0);
        cambiar(d, t);
    }

    private static void cambiar(Display d, CompoundTag nuevo) {
        CompoundTag t = d.saveWithoutId(new CompoundTag());
        t.merge(nuevo);
        d.load(t);
    }

    private static CompoundTag transformacion(Vector3f m, Quaternionf q, Vector3f s) {
        CompoundTag t = new CompoundTag();
        t.put("translation", lista(m.x, m.y, m.z));
        t.put("left_rotation", lista(q.x, q.y, q.z, q.w));
        t.put("scale", lista(s.x, s.y, s.z));
        t.put("right_rotation", lista(0, 0, 0, 1));
        return t;
    }

    private static Tag lista(float... v) {
        ListTag l = new ListTag();
        for (float x : v) l.add(FloatTag.valueOf(x));
        return l;
    }
}
