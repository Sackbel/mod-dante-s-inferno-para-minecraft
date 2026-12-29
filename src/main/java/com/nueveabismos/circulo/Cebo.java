package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.Boca;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.Vec3;

/** «java cebo cada», en una pelea: cae carne del techo, que hiere a quien pille debajo. La Boca más cercana deja a los hermanos y va a comérsela. */
public final class Cebo implements Ganchos.Accion {
    public static final int PRIMERA = 80;
    private static final int TOPE = 3, DURA = 400, CAE = 8;
    private static final double ALTO = 14, OLFATO = 18;

    private static final class Trozo {
        Vec3 p;
        Display.BlockDisplay carne;
        Boca quien;
        int edad;
        boolean gastado;
    }

    private final List<Trozo> trozos = new ArrayList<>();
    private int cada, reloj, turno;

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    public int cuantos() { return trozos.size(); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        int t = reloj++ - PRIMERA;
        if (t >= 0 && t < 180 && t % 20 == 0) for (ServerPlayer j : todos) Reglas.decir(j, "regla.cebo");
        if (t >= 0 && t % cada == 0 && trozos.size() < TOPE && !todos.isEmpty() && !c.enemigos().isEmpty()) {
            // a unos pasos de uno de los dos, por turnos
            double a = c.azar().nextDouble() * Math.PI * 2;
            soltar(c, Reglas.Desprendimiento.claro(c, todos.get(turno++ % todos.size()).position().add(Math.cos(a) * 5, 0, Math.sin(a) * 5)));
        }
        for (Trozo k : trozos) mover(c, k);
        trozos.removeIf(k -> {
            if (!k.gastado) return false;
            k.carne.discard();
            return true;
        });
        return false;
    }

    private void soltar(Circulo c, Vec3 p) {
        Trozo k = new Trozo();
        k.p = p;
        k.carne = Registros.FERETRO.get().create(c.mundo());
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(Registros.VIANDA.get().defaultBlockState()));
        t.putInt("teleport_duration", 1);
        forma.put("translation", Feretro.lista(-0.6F, 0, -0.6F));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(1.2F, 1.2F, 1.2F));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        t.put("transformation", forma);
        k.carne.load(k.carne.saveWithoutId(new CompoundTag()).merge(t));
        k.carne.moveTo(p.x, p.y + ALTO, p.z, c.azar().nextInt(360), 0);
        c.mundo().addFreshEntity(k.carne);
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, p, 0, 2.2F, Reglas.Desprendimiento.AVISO);
        trozos.add(k);
    }

    private static void mover(Circulo c, Trozo k) {
        int falta = Reglas.Desprendimiento.AVISO - ++k.edad;
        if (falta >= 0 && falta < CAE) k.carne.moveTo(k.p.x, k.p.y + ALTO * falta / CAE, k.p.z, k.carne.getYRot(), 0);
        if (falta == 0) {
            Reglas.Desprendimiento.golpear(c, k.p);
            Reglas.sonar(c, k.p, SoundEvents.SLIME_BLOCK_FALL, 1.6F, 0.5F);
        }
        if (falta >= 0 || k.gastado) return;
        if (k.edad > DURA) k.gastado = true;
        else if (k.edad % 10 == 0 && (k.quien == null || !k.quien.isAlive())) {
            k.quien = c.mundo().getEntitiesOfClass(Boca.class, new net.minecraft.world.phys.AABB(k.p, k.p).inflate(OLFATO, 5, OLFATO), Boca::conHambre)
                    .stream().min(Comparator.comparingDouble(b -> b.distanceToSqr(k.p))).orElse(null);
            if (k.quien != null) k.quien.ofrecer(k.p, () -> k.gastado = true);
        }
    }

    @Override
    public void acabar(Circulo c) {
        trozos.forEach(k -> k.carne.discard());
        trozos.clear();
    }
}
