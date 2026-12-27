package com.nueveabismos.client;

import com.nueveabismos.combate.Paquetes.Fuerza;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

public final class Camara {
    public static final float HOMBRO = 1.15F;
    private static final float DISTANCIA = 3.4F;
    private static boolean encendida = true;
    private static float sacudida;
    private static long ultimoFotograma;

    private Camara() {}

    public static boolean activa() {
        return encendida && Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
    }

    static void encender(boolean si) {
        encendida = si;
        Minecraft.getInstance().options.setCameraType(si ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
    }

    static void sacudir(Fuerza f) {
        sacudida = Math.max(sacudida, switch (f) {
            case LEVE -> 0.5F; case BLOQUEADO -> 0.9F; case FUERTE, PARRY -> 1.5F; case REMATE -> 2.4F; });
    }

    static void distancia(CalculateDetachedCameraDistanceEvent e) {
        if (activa() && !e.isCameraFlipped()) e.setDistance(DISTANCIA);
    }

    static void angulos(ViewportEvent.ComputeCameraAngles e) {
        long ahora = System.nanoTime();
        float dt = Math.min(0.1F, (ahora - ultimoFotograma) / 1e9F);
        ultimoFotograma = ahora;
        if (sacudida < 0.01F) return;
        // respeta el ajuste de accesibilidad "efectos de distorsión"
        float s = sacudida * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float t = (ahora / 1_000_000L % 100_000L) / 1000F;
        e.setPitch(e.getPitch() + s * Mth.sin(t * 71));
        e.setYaw(e.getYaw() + s * 0.7F * Mth.sin(t * 57 + 1));
        e.setRoll(e.getRoll() + s * 0.6F * Mth.sin(t * 63 + 2));
        sacudida *= (float) Math.exp(-9 * dt);
    }
}
