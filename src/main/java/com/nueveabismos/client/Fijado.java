package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

/** Enemigo fijado: la mirada lo sigue hasta soltarlo, matarlo o alejarse. */
public final class Fijado {
    private static final double ALCANCE = 18, SOLTAR = 24;
    private static LivingEntity objetivo;
    private static int sinVerlo;
    private static long ultimoFotograma;

    private Fijado() {}

    static LivingEntity objetivo() { return objetivo; }

    static void soltar() { objetivo = null; }

    static void alternar(LocalPlayer j) {
        if (objetivo != null) objetivo = null;
        else fijar(candidatos(j, o -> Math.abs(angulo(j, o)) < 60).stream()
                .min(Comparator.comparingDouble(o -> Math.abs(angulo(j, o)) + j.distanceTo(o) * 2)).orElse(null));
    }

    /** Enemigo más cercano dentro de un cono alrededor de un rumbo, o null. */
    static LivingEntity haciaRumbo(LocalPlayer j, float rumbo, double alcance, float cono) {
        return candidatos(j, o -> j.distanceTo(o) < alcance && Math.abs(Mth.wrapDegrees(rumboHacia(j, o) - rumbo)) <= cono).stream()
                .min(Comparator.comparingDouble(j::distanceToSqr)).orElse(null);
    }

    /** @param sentido 1 busca hacia la derecha, -1 hacia la izquierda */
    static void cambiar(LocalPlayer j, int sentido) {
        List<LivingEntity> otros = candidatos(j, o -> o != objetivo);
        if (otros.isEmpty()) return;
        fijar(otros.stream().min(Comparator.comparingDouble(o -> Mth.positiveModulo(angulo(j, o) * sentido, 360F))).get());
    }

    private static void fijar(LivingEntity o) {
        objetivo = o;
        sinVerlo = 0;
    }

    private static List<LivingEntity> candidatos(LocalPlayer j, Predicate<LivingEntity> filtro) {
        return j.level().getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(ALCANCE),
                o -> o instanceof Enemy && o.isAlive() && !(o instanceof EnemigoAbismo a && a.oculto()) && j.distanceTo(o) <= ALCANCE && filtro.test(o) && j.hasLineOfSight(o));
    }

    private static float rumboHacia(LocalPlayer j, LivingEntity o) {
        return (float) (Mth.atan2(o.getZ() - j.getZ(), o.getX() - j.getX()) * Mth.RAD_TO_DEG) - 90;
    }

    /** Ángulo respecto a la cámara, que es lo que ve el jugador. */
    private static float angulo(LocalPlayer j, LivingEntity o) { return Mth.wrapDegrees(rumboHacia(j, o) - Camara.giro(j)); }

    static void tick(LocalPlayer j) {
        if (objetivo == null) return;
        if (!objetivo.isAlive() || objetivo.isRemoved()) {
            fijar(candidatos(j, o -> o != objetivo && j.distanceTo(o) < 10).stream()
                    .min(Comparator.comparingDouble(j::distanceToSqr)).orElse(null));
        } else if (objetivo instanceof EnemigoAbismo a && a.oculto()) soltar();
        else {
            sinVerlo = j.hasLineOfSight(objetivo) ? 0 : sinVerlo + 1;
            if (sinVerlo > 40 || j.distanceTo(objetivo) > SOLTAR || j.level() != objetivo.level()) soltar();
        }
    }

    /** Por fotograma y no por tick, para que el giro sea fluido. */
    static void fotograma(LocalPlayer j, float parcial) {
        long ahora = System.nanoTime();
        float dt = Math.min(0.1F, (ahora - ultimoFotograma) / 1e9F);
        ultimoFotograma = ahora;
        if (objetivo == null || Minecraft.getInstance().screen != null) return;
        Vec3 d = objetivo.getPosition(parcial).add(0, objetivo.getBbHeight() * 0.6, 0).subtract(j.getEyePosition(parcial));
        float giro = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
        float inclinacion = Mth.clamp((float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG) + 6, -40, 40);
        float k = 1 - (float) Math.exp(-14 * dt);
        float cy = Mth.wrapDegrees(giro - j.getYRot()) * k, cx = (inclinacion - j.getXRot()) * k;
        j.setYRot(j.getYRot() + cy);
        j.yRotO += cy;
        j.setXRot(j.getXRot() + cx);
        j.xRotO += cx;
        if (Camara.libre()) {
            Camara.girar(Mth.wrapDegrees(giro - Camara.giro(j)) * k / 0.15, (inclinacion - Camara.inclinacion(j)) * k / 0.15);
        }
    }
}
