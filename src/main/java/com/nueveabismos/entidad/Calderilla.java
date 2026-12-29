package com.nueveabismos.entidad;

import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Monedas por el suelo. Se las queda el primero que llega: a un hermano le basta con pisarlas; un Acuñado tiene que agacharse, y se hace más rico. */
public class Calderilla extends Display.BlockDisplay {
    public static final int DURA = 400, TOPE = 3, ALMAS = 2;
    /** Un instante para que se vea caer antes de que nadie la coja. */
    private static final int CAE = 12;
    private static final double ALCANCE = 1.15, OLFATO = 13;

    private int monto = 1, edad;

    public Calderilla(EntityType<? extends Calderilla> tipo, Level nivel) { super(tipo, nivel); }

    /** Donde haya suelo debajo; sobre el vacío se pierden, y devuelve null. */
    public static Calderilla soltar(ServerLevel n, Vec3 desde, int monto) {
        Vec3 p = desde;
        AABB punto = AABB.ofSize(p, 0.2, 0.05, 0.2);
        for (int i = 0; n.noCollision(punto.move(0, -0.1, 0)); i++) {
            if (i >= 60) return null;
            punto = punto.move(0, -0.1, 0);
            p = p.add(0, -0.1, 0);
        }
        Calderilla c = Registros.CALDERILLA.get().create(n);
        c.monto = Math.clamp(monto, 1, TOPE);
        CompoundTag t = new CompoundTag(), forma = new CompoundTag();
        float k = 0.7F + 0.15F * c.monto;
        t.put("block_state", NbtUtils.writeBlockState(Registros.MONEDAS.get().de(Direction.NORTH, c.monto - 1)));
        forma.put("translation", lista(-k / 2, 0, -k / 2));
        forma.put("left_rotation", lista(0, 0, 0, 1));
        forma.put("scale", lista(k, k, k));
        forma.put("right_rotation", lista(0, 0, 0, 1));
        t.put("transformation", forma);
        c.load(c.saveWithoutId(new CompoundTag()).merge(t));
        c.moveTo(p.x, p.y, p.z, n.random.nextInt(360), 0);
        n.addFreshEntity(c);
        n.playSound(null, p.x, p.y, p.z, SoundEvents.CHAIN_FALL, SoundSource.HOSTILE, 1.2F, 1.7F);
        Efecto.en(n, Efecto.Clase.LUZ, p.add(0, 0.4, 0), 8 + 4 * c.monto);
        return c;
    }

    private static ListTag lista(float... v) {
        ListTag l = new ListTag();
        for (float f : v) l.add(FloatTag.valueOf(f));
        return l;
    }

    public int monto() { return monto; }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel n) || isRemoved()) return;
        // sin nadie que la quiera, no se queda estorbando
        if (++edad > DURA || edad % 40 == 0 && n.getEntitiesOfClass(EnemigoAbismo.class, cerca(40), EnemigoAbismo::isAlive).isEmpty()) {
            discard();
            return;
        }
        if (edad < CAE) return;
        for (ServerPlayer j : n.players()) if (!j.isSpectator() && j.isAlive() && !Caidos.caido(j) && junto(j.position())) {
            Almas.repartir(j, this, ALMAS * monto);
            n.playSound(null, getX(), getY(), getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1, 0.8F);
            n.playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1, 1.8F);
            discard();
            return;
        }
        if (edad % 10 == 0) n.getEntitiesOfClass(Acunado.class, cerca(OLFATO), Acunado::codicioso).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).ifPresent(a -> a.codiciar(this));
    }

    private AABB cerca(double r) { return new AABB(position(), position()).inflate(r, 5, r); }

    private boolean junto(Vec3 p) { return p.subtract(position()).horizontalDistance() < ALCANCE && Math.abs(p.y - getY()) < 1.6; }

    /** Las que hay sueltas alrededor. */
    static List<Calderilla> sueltas(EnemigoAbismo e, double r) {
        return e.level().getEntitiesOfClass(Calderilla.class, e.getBoundingBox().inflate(r, 4, r), c -> !c.isRemoved() && c.edad >= CAE);
    }
}
