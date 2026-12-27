package com.nueveabismos.client;

import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes.Fuerza;
import com.nueveabismos.entidad.EnemigoAbismo;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Cámara cercana y baja sobre el hombro derecho, que se abre o se cierra según la pelea. */
public final class Camara {
    private static final float CAMPO = 0.86F, RETRASO_MAXIMO = 0.45F;
    private static boolean encendida = true;
    private static float distancia = 2.3F, hombro = 0.8F, sacudida;
    private static Vec3 seguida;
    private static Vec3 retraso = Vec3.ZERO;
    private static long ultimoFotograma;
    private static int enemigosCerca;

    private Camara() {}

    public static boolean activa() {
        return encendida && Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK;
    }

    /** Desplazamiento respecto a la cámara centrada, sin contar las paredes. */
    public static Vec3 desplazamiento(Vec3 derecha) { return derecha.scale(hombro).add(0, -0.18, 0).add(retraso); }

    static void encender(boolean si) {
        encendida = si;
        seguida = null;
        Minecraft.getInstance().options.setCameraType(si ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
    }

    static void sacudir(Fuerza f) {
        sacudida = Math.max(sacudida, switch (f) {
            case LEVE -> 0.6F; case BLOQUEADO -> 0.9F; case FUERTE, PARRY -> 1.8F; case REMATE -> 2.8F; });
    }

    static void tick(LocalPlayer j) {
        if (j.tickCount % 10 == 0) {
            enemigosCerca = j.level().getEntitiesOfClass(EnemigoAbismo.class, j.getBoundingBox().inflate(8), EnemigoAbismo::isAlive).size();
        }
    }

    static void distancia(CalculateDetachedCameraDistanceEvent e) {
        if (activa() && !e.isCameraFlipped()) e.setDistance(distancia);
    }

    /** No dibuja al enemigo que queda pegado a la cámara: taparía toda la pantalla. */
    static void despejar(RenderLivingEvent.Pre<?, ?> e) {
        if (!activa() || !(e.getEntity() instanceof EnemigoAbismo o)) return;
        Vec3 c = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (o.getBoundingBox().inflate(0.75).contains(c)) e.setCanceled(true);
    }

    static void campo(ViewportEvent.ComputeFov e) {
        if (e.usedConfiguredFov() && activa()) e.setFOV(e.getFOV() * CAMPO);
    }

    static void angulos(ViewportEvent.ComputeCameraAngles e) {
        long ahora = System.nanoTime();
        float dt = Math.min(0.1F, (ahora - ultimoFotograma) / 1e9F);
        ultimoFotograma = ahora;
        if (Minecraft.getInstance().player instanceof LocalPlayer j) seguir(j, (float) e.getPartialTick(), dt);
        if (sacudida < 0.01F) return;
        // respeta el ajuste de accesibilidad "efectos de distorsión"
        float s = sacudida * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float t = (ahora / 1_000_000L % 100_000L) / 1000F;
        e.setPitch(e.getPitch() + s * Mth.sin(t * 71));
        e.setYaw(e.getYaw() + s * 0.7F * Mth.sin(t * 57 + 1));
        e.setRoll(e.getRoll() + s * 0.6F * Mth.sin(t * 63 + 2));
        sacudida *= (float) Math.exp(-9 * dt);
    }

    private static void seguir(LocalPlayer j, float parcial, float dt) {
        boolean remate = AnimacionJugador.movimiento(j) == Movimiento.REMATE;
        boolean fijado = Fijado.objetivo() != null;
        float d = remate ? 1.9F : enemigosCerca >= 3 ? 3.1F : fijado || enemigosCerca > 0 ? 2.65F : 2.3F;
        float h = remate ? 1.0F : fijado ? 0.95F : 0.8F;
        float k = 1 - (float) Math.exp(-4 * dt);
        distancia += (d - distancia) * k;
        hombro += (h - hombro) * k;
        Vec3 real = j.getEyePosition(parcial);
        if (seguida == null || seguida.distanceToSqr(real) > 16) seguida = real;
        seguida = seguida.lerp(real, 1 - Math.exp(-13 * dt));
        retraso = seguida.subtract(real);
        double largo = retraso.length();
        if (largo > RETRASO_MAXIMO) {
            retraso = retraso.scale(RETRASO_MAXIMO / largo);
            seguida = real.add(retraso);
        }
    }
}
