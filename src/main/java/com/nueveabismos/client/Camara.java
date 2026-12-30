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
    private static final float GRADOS = 7;
    private static float ladeo, quedaLadeo, ladeado;
    private static float distancia = 2.3F, hombro = 0.8F, sacudida;
    private static Vec3 seguida, anterior;
    private static Vec3 retraso = Vec3.ZERO;
    private static long ultimoFotograma;
    private static int enemigosCerca;
    /** Hacia dónde iba lo que lo lleva, para girar con ello; NaN si va a pie. */
    private static float rumbo = Float.NaN, cuesta;

    /** Cámara independiente del cuerpo: solo en tercera persona y con el arma en la mano. */
    private static boolean libre;
    private static float giro, inclinacion, dicho;

    private Camara() {}

    public static boolean libre() { return libre; }

    /** Al volver de una escena, la vista queda detrás del personaje. */
    static void mirarComo(LocalPlayer j) {
        giro = j.getYRot();
        inclinacion = 0;
        seguida = null;
    }

    /** Para las fotos: a donde diga el guion, vaya suelta o no. */
    static void mirar(float hacia, float baja) {
        giro = hacia;
        inclinacion = baja;
    }

    static float giro(LocalPlayer j) { return libre ? giro : j.getYRot(); }

    static float inclinacion(LocalPlayer j) { return libre ? inclinacion : j.getXRot(); }

    public static void girar(double x, double y) {
        if (EscenaCliente.activa()) return;
        giro += (float) x * 0.15F;
        inclinacion = Mth.clamp(inclinacion + (float) y * 0.15F, -75, 75);
    }

    /** Al entrar o salir del modo libre, cámara y cuerpo se igualan para que la vista no salte. */
    static void actualizarModo(LocalPlayer j) {
        boolean ahora = activa() && j.isAlive() && Controles.enPersonaje(j)
                && Minecraft.getInstance().getCameraEntity() == j;
        if (ahora && !libre) {
            giro = j.getYRot();
            inclinacion = j.getXRot();
        } else if (!ahora && libre) {
            j.setYRot(giro);
            j.setXRot(inclinacion);
            j.yRotO = giro;
            j.xRotO = inclinacion;
        }
        libre = ahora;
        if (libre) j.setXRot(inclinacion);
        // el servidor solo sabe cómo está el cuerpo: que sepa también qué se ve
        float ve = giro(j);
        if (j.tickCount % 4 != 0 || !Interfaz.enPartida() || Math.abs(Mth.wrapDegrees(ve - dicho)) < 2 && j.tickCount % 40 != 0) return;
        dicho = ve;
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.nueveabismos.combate.Paquetes.Vista(ve));
    }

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

    /** El suelo se vence hacia +x (1) o hacia -x (-1) durante esos segundos; con 0, se endereza. */
    static void ladear(float lado, float segundos) {
        ladeo = lado;
        quedaLadeo = segundos;
    }

    static void sacudir(Fuerza f) {
        sacudida = Math.max(sacudida, switch (f) {
            case LEVE -> 0.6F; case BLOQUEADO -> 0.9F; case FUERTE, PARRY -> 1.8F; case REMATE -> 2.8F; case COMBINADO -> 3.6F; });
    }

    static void tick(LocalPlayer j) {
        // tras un teletransporte la vista toma la dirección de llegada
        if (libre && anterior != null && anterior.distanceToSqr(j.position()) > 64) {
            giro = j.getYRot();
            inclinacion = j.getXRot();
        }
        anterior = j.position();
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
        if (e.usedConfiguredFov() && (activa() || EscenaCliente.activa())) e.setFOV(e.getFOV() * CAMPO * EscenaCliente.campo());
    }

    static void angulos(ViewportEvent.ComputeCameraAngles e) {
        long ahora = System.nanoTime();
        float dt = Math.min(0.1F, (ahora - ultimoFotograma) / 1e9F);
        ultimoFotograma = ahora;
        if (Minecraft.getInstance().player instanceof LocalPlayer j) seguir(j, (float) e.getPartialTick(), dt);
        if (EscenaCliente.conCamara()) {
            e.setYaw(EscenaCliente.giro());
            e.setPitch(EscenaCliente.inclinacion());
        } else if (libre) {
            e.setYaw(giro);
            e.setPitch(inclinacion);
        }
        // el suelo inclinado se nota según hacia dónde se mire
        float hacia = quedaLadeo > 0 ? ladeo : 0;
        quedaLadeo -= dt;
        ladeado += (hacia - ladeado) * Math.min(1, dt * 2.5F);
        if (Math.abs(ladeado) > 0.005F && !EscenaCliente.conCamara()) {
            float g = e.getYaw() * Mth.DEG_TO_RAD, k = ladeado * GRADOS * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
            e.setRoll(e.getRoll() + k * Mth.cos(g));
            e.setPitch(e.getPitch() - k * 0.5F * Mth.sin(g));
        }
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
        // en marcha, la vista toma las curvas con él
        float antes = rumbo;
        rumbo = j.getVehicle() == null ? Float.NaN : j.getVehicle().getViewYRot(parcial);
        // y se empina con las cuestas, para no meterse bajo la vía
        float previa = cuesta;
        cuesta = j.getVehicle() == null ? 0 : j.getVehicle().getViewXRot(parcial);
        inclinacion = Mth.clamp(inclinacion + cuesta - previa, -75, 75);
        if (!Float.isNaN(antes) && !Float.isNaN(rumbo)) {
            float d = Mth.wrapDegrees(rumbo - antes);
            giro += d;
            j.setYRot(j.getYRot() + d);
            j.yRotO += d;
        }
        float d = remate ? 1.9F : j.isPassenger() ? 3.6F : enemigosCerca >= 3 ? 3.1F : fijado || enemigosCerca > 0 ? 2.65F : 2.3F;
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
