package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Una multitud que solo se ve: corre hacia -z por una sala larga y se abre alrededor de los hermanos. Ni piensa ni choca, así que caben muchos.
 * Cada figura va sola en el cliente de un sitio al siguiente: basta un aviso cada {@link #PASO} ticks.
 */
final class Gentio {
    static final int TOPE = 36, PASO = 5;
    /** Lo cerca que pasan de un hermano, y desde dónde se empiezan a apartar. */
    private static final double HUECO = 1.7, MIRA = 7, PASADO = 16;

    private static final class Uno {
        final Display.BlockDisplay d;
        final double prisa;
        double x, z;
        int reloj;

        Uno(Display.BlockDisplay d, double x, double z, double prisa) {
            this.d = d;
            this.x = x;
            this.z = z;
            this.prisa = prisa;
        }
    }

    private final List<Uno> van = new ArrayList<>();
    private int reloj;

    int cuantos() { return van.size(); }

    /** {@code cada}: ticks entre uno y otro; 0, ya no sale nadie. {@code desde}: por dónde salen, en z de la sala. */
    void tick(Circulo c, Sala s, List<ServerPlayer> todos, int cada, double desde) {
        reloj++;
        if (cada > 0 && reloj % cada == 0 && van.size() < TOPE) salir(c, s, todos, desde);
        // los que ya han pasado de largo dejan sitio a otros
        double atras = s.largo;
        for (ServerPlayer j : todos) atras = Math.min(atras, j.getZ() - c.en(s.id, 0, 0, 0).z - PASADO);
        double fin = Math.max(-s.largo + 1, atras);
        for (var i = van.iterator(); i.hasNext(); ) {
            Uno u = i.next();
            if (u.d.isRemoved() || u.z < fin) {
                u.d.discard();
                i.remove();
                continue;
            }
            if (u.reloj++ % PASO != 0) continue;
            u.z -= u.prisa * PASO;
            esquivar(c, s, u, todos);
            // cada zancada, un bote
            Vec3 p = c.en(s.id, u.x, u.reloj / PASO % 2 * 0.16, u.z);
            u.d.setPos(p);
        }
    }

    private void salir(Circulo c, Sala s, List<ServerPlayer> todos, double desde) {
        var azar = c.azar();
        // la mayoría, por donde van ellos: es donde se la ve
        double x = (azar.nextDouble() * 2 - 1) * (s.ancho - 2.5);
        if (!todos.isEmpty() && azar.nextInt(3) > 0) x = Math.clamp(todos.get(azar.nextInt(todos.size())).getX() - c.en(s.id, 0, 0, 0).x + azar.nextDouble() * 16 - 8, -s.ancho + 2.5, s.ancho - 2.5);
        double z = Math.min(s.largo - 1, desde + azar.nextDouble() * 6);
        if (macizo(c, s, x, z)) return;
        Display.BlockDisplay d = figura(c, Registros.BATALLADOR.get().de(Direction.NORTH, azar.nextInt(5) == 0 ? 1 : 0), c.en(s.id, x, 0, z), 0.95F + azar.nextFloat() * 0.15F, PASO);
        van.add(new Uno(d, x, z, 0.3 + azar.nextDouble() * 0.12));
    }

    private static boolean macizo(Circulo c, Sala s, double x, double z) {
        return Lienzo.alto(c.obra().lienzo.en((int) Math.floor(s.x + 0.5 + x), s.y + 1, (int) Math.floor(s.z + 0.5 + z))) > 0;
    }

    /** Rodean lo que tengan delante, y a los hermanos les dejan sitio. */
    private void esquivar(Circulo c, Sala s, Uno u, List<ServerPlayer> todos) {
        Vec3 centro = c.en(s.id, 0, 0, 0);
        for (ServerPlayer j : todos) {
            double dx = u.x - (j.getX() - centro.x), dz = u.z - (j.getZ() - centro.z);
            if (dz < -1.5 || dz > MIRA || Math.abs(dx) > HUECO) continue;
            u.x += (dx >= 0 ? 1 : -1) * Math.min(1.2, HUECO + 0.2 - Math.abs(dx));
        }
        for (int k = 0; k <= 3; k++) if (macizo(c, s, u.x, u.z - k)) {
            u.x += macizo(c, s, u.x + 1.2, u.z - k) ? -1.2 : 1.2;
            break;
        }
        u.x = Math.clamp(u.x, -s.ancho + 1.5, s.ancho - 1.5);
    }

    void quitar() {
        van.forEach(u -> u.d.discard());
        van.clear();
    }

    /** Una figura con la luz del cielo, que se desliza de un sitio a otro en esos ticks. */
    static Display.BlockDisplay figura(Circulo c, BlockState que, Vec3 en, float talla, int ticks) { return figura(c, que, en, Vec3.ZERO, talla, talla, talla, ticks); }

    /** {@code aparte}: cuánto se separa del punto sobre el que gira. */
    static Display.BlockDisplay figura(Circulo c, BlockState que, Vec3 en, Vec3 aparte, float ancho, float alto, float fondo, int ticks) {
        Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag(), brillo = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(que));
        t.putInt("teleport_duration", ticks);
        brillo.putInt("block", 0);
        brillo.putInt("sky", 15);
        t.put("brightness", brillo);
        t.putFloat("width", aparte == Vec3.ZERO ? 2 : 4);
        t.putFloat("height", aparte == Vec3.ZERO ? 3 : 5);
        forma.put("translation", Feretro.lista((float) aparte.x - ancho / 2, (float) aparte.y, (float) aparte.z - fondo / 2));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(ancho, alto, fondo));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        d.load(d.saveWithoutId(new CompoundTag()).merge(t));
        d.setPos(en);
        d.setOldPosAndRot();
        c.mundo().addFreshEntity(d);
        return d;
    }
}
