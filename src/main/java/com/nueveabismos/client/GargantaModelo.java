package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Garganta;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * ALTO: destripa. La cabeza y veintidós trozos de cuello que se tienden en curva desde la nuca hasta un punto de la niebla, esté donde esté la cabeza.
 */
final class GargantaModelo extends EnemigoModelo<Garganta> {
    /** Lo que mide cada trozo antes de estirarlo. */
    private static final float TROZO = 13.6F, ESCALA = 0.9375F;

    private final ModelPart testa, quijada, fauce;
    private final ModelPart[] cuello, lengua, babas;
    private final Vector3f a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), d = new Vector3f(), antes = new Vector3f(), ahora = new Vector3f();

    GargantaModelo(ResourceManager recursos) {
        super("garganta", recursos);
        testa = hueso("cabezon");
        quijada = hueso("quijada");
        fauce = hueso("fauce");
        cuello = serie("cuello");
        lengua = serie("lengua");
        babas = serie("baba");
        hondo = 2.4F;
    }

    /** Pasa por esos valores, suavizando entre uno y otro: tick, valor, tick, valor... */
    private static float curva(float t, float... p) {
        if (t <= p[0]) return p[1];
        for (int i = 2; i < p.length; i += 2) if (t < p[i]) {
            float f = (t - p[i - 2]) / (p[i] - p[i - 2]);
            return Mth.lerp(f * f * (3 - 2 * f), p[i - 1], p[i + 1]);
        }
        return p[p.length - 1];
    }

    @Override
    public void setupAnim(Garganta e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        boolean muerta = e.muerte.isStarted();
        float parcial = edad - e.tickCount, v = edad + desfase(e), t = e.tiempoAccion() + parcial, tiembla = 0, baja = 14 + 5 * Mth.sin(v * 0.05F), lado = 6 * Mth.sin(v * 0.037F), ladea = 4 * Mth.sin(v * 0.043F),
                abre = 14 + 5 * Mth.sin(v * 0.09F), bulto = -9;
        Accion x = e.accion();
        if (muerta) {
            float k = Math.min(1, e.muerte.getAccumulatedTime() / 900F);
            baja = 14 * k;
            ladea = 62 * k * k;
            abre = 40;
            lado = 0;
        } else switch (x) {
            case ATAQUE, CARGA, AGARRAR -> {
                int cae = x == Accion.ATAQUE ? Garganta.MORDISCO : x == Accion.CARGA ? Garganta.GIGANTE : Garganta.TRAGO;
                baja = curva(t, 0, 14, cae * 0.5F, -8, cae - 8, 22, cae - 3, 74, cae + 5, 62, cae + 18, 12);
                abre = curva(t, 0, 14, cae * 0.5F, 58, cae - 2, 66, cae, -3, cae + 10, 0, cae + 20, 14);
                lado = 0;
                tiembla = t < cae - 7 ? t / cae : 0;
            }
            case ATAQUE_IMPARABLE -> {
                baja = curva(t, 0, 14, 30, 4, 60, 4, 72, 14);
                ladea = curva(t, 0, 0, 24, 48, 56, 48, 72, 0) * (e.getId() % 2 == 0 ? 1 : -1);
                abre = curva(t, 0, 14, 26, 62, 56, 62, 66, 10);
                lado = 0;
            }
            case ATAQUE_LARGO -> {
                baja = curva(t, 0, 14, 22, -34, 28, 34, 58, 30, 70, 14);
                abre = curva(t, 0, 14, 24, 4, 28, 60, 58, 54, 68, 14);
                lado = t > 28 && t < 58 ? Mth.sin((t - 28) * 0.21F) * 24 : 0;
                bulto = t < 30 ? 22 - t * 0.78F : t < 58 ? 8 - t * 0.9F % 9 : -9;
                tiembla = t < 28 ? t / 20 : 0.7F;
            }
            case CONJURAR, DISPUTAR -> {
                baja = curva(t, 0, 14, 14, -6);
                abre = curva(t, 0, 14, 16, 56) + 5 * Mth.sin(v * (x == Accion.DISPUTAR ? 0.4F : 0.16F));
                tiembla = x == Accion.DISPUTAR ? 0.8F : 0.2F;
                bulto = x == Accion.DISPUTAR ? t * 0.7F % 26 - 2 : -9;
                lado *= 0.5F;
            }
            case CAMBIAR -> {
                baja = curva(t, 0, 14, 12, 34, 24, -34, 40, -26, 46, 14);
                abre = curva(t, 0, 14, 14, 0, 26, 68, 40, 62, 46, 14);
                tiembla = curva(t, 0, 0, 20, 1.2F, 42, 1.4F, 46, 0);
            }
            case TAMBALEO -> {
                baja = curva(t, 0, 14, 4, -36, 20, 14);
                abre = curva(t, 0, 14, 4, 60, 20, 14);
                ladea = curva(t, 0, 0, 5, 24, 20, 0);
            }
            case ESCRIBIR -> {
                boolean abierta = e.abierta();
                baja = abierta ? 6 : 16 + 9 * Mth.sin(v * 0.5F) * Math.max(0, Mth.sin(v * 0.11F));
                abre = 12 + 10 * Mth.sin(v * 0.17F);
                lado = abierta ? 5 * Mth.sin(v * 0.06F) : 13 * Mth.sin(v * 0.42F) * Math.max(0, Mth.sin(v * 0.11F));
                ladea = 9 * Mth.sin(v * 0.09F);
            }
            case ATURDIDO, REMATADO -> {
                baja = 8;
                ladea = curva(t, 0, 0, 7, 34) + 3 * Mth.sin(v * 0.12F);
                abre = 36 + 6 * Mth.sin(v * 0.2F);
            }
            case RENDIDO -> {
                baja = 7;
                ladea = 7 + 2 * Mth.sin(v * 0.1F);
                abre = 24 + 5 * Mth.sin(v * 0.13F);
                lado = 0;
            }
            default -> { }
        }
        if (e.sacudida.isStarted()) {
            float s = 1 - e.sacudida.getAccumulatedTime() / 300F;
            if (s > 0) ladea += s * 9;
        }
        testa.xRot += (baja + Mth.sin(v * 2.1F) * 2.2F * tiembla) * Mth.DEG_TO_RAD;
        testa.yRot += (lado + Mth.sin(v * 2.7F) * 1.8F * tiembla) * Mth.DEG_TO_RAD;
        testa.zRot += ladea * Mth.DEG_TO_RAD;
        quijada.xRot += abre * Mth.DEG_TO_RAD;
        // al abrir mucho, también sube lo de arriba
        testa.xRot -= Math.max(0, abre - 20) * 0.35F * Mth.DEG_TO_RAD;
        fundir(e, edad, muerta ? -1 : x.ordinal(), x == Accion.TAMBALEO ? 2 : 5);
        for (int i = 0; i < lengua.length; i++) {
            lengua[i].xRot += (-0.12F + Mth.sin(v * 0.13F - i) * 0.12F) * Mth.clamp(abre / 40, 0, 1);
            lengua[i].yRot += Mth.sin(v * 0.09F - i * 0.9F) * 0.14F;
        }
        for (int i = 0; i < babas.length; i++) {
            babas[i].xRot -= testa.xRot;
            babas[i].zRot += Mth.sin(v * 0.08F + i * 2) * 0.12F - testa.zRot;
            babas[i].yScale = 0.7F + 0.5F * Mth.sin(v * 0.05F + i * 1.7F);
        }
        fauce.xScale = fauce.yScale = 0.9F + 0.08F * Mth.sin(v * 0.2F);
        tender(e, parcial, v, bulto);
    }

    /** De la nuca al ancla. Lo que sabe el cliente está en el mundo, y las piezas, giradas con el cuerpo: hay que pasarlo. */
    private void tender(Garganta e, float parcial, float v, float bulto) {
        Vec3 p = e.getPosition(parcial);
        float k = ESCALA * e.getScale(), giro = (Mth.rotLerp(parcial, e.yBodyRotO, e.yBodyRot) - 180) * Mth.DEG_TO_RAD;
        d.set((float) (e.ancla().x - p.x), (float) (e.ancla().y - p.y), (float) (e.ancla().z - p.z)).rotateY(giro).mul(-16 / k, -16 / k, 16 / k).add(0, 24.016F, 0);
        a.set(testa.x, testa.y, testa.z);
        float largo = a.distance(d);
        // sale hacia atrás, siguiendo a la cabeza, y arriba cuelga a plomo
        b.set(0, 0, 1).rotateX(testa.xRot * 0.7F).rotateY(testa.yRot).mul(largo * 0.34F).add(a);
        c.set(d).add(Mth.sin(v * 0.021F) * largo * 0.05F, largo * 0.42F, Mth.cos(v * 0.017F) * largo * 0.04F);
        int n = cuello.length;
        punto(0, antes);
        for (int i = 0; i < n; i++) {
            float f = (i + 1) / (float) n;
            punto(f, ahora);
            ahora.x += Mth.sin(v * 0.045F - i * 0.5F) * 5 * Mth.sin(f * Mth.PI);
            ModelPart h = cuello[i];
            float dx = ahora.x - antes.x, dy = ahora.y - antes.y, dz = ahora.z - antes.z, l = Math.max(0.01F, Mth.sqrt(dx * dx + dy * dy + dz * dz));
            h.x = (antes.x + ahora.x) / 2;
            h.y = (antes.y + ahora.y) / 2;
            h.z = (antes.z + ahora.z) / 2;
            h.xRot = -(float) Math.asin(dy / l);
            h.yRot = (float) Mth.atan2(dx, dz);
            h.zRot = 0;
            float g = i - bulto;
            h.xScale = h.yScale = 0.94F + f * 0.85F + 0.34F * (float) Math.exp(-g * g * 0.35F) + 0.02F * Mth.sin(v * 0.09F - i);
            h.zScale = l / TROZO * 1.06F;
            antes.set(ahora);
        }
    }

    private void punto(float t, Vector3f r) {
        float u = 1 - t, i = u * u * u, j = 3 * u * u * t, k = 3 * u * t * t, l = t * t * t;
        r.set(a.x * i + b.x * j + c.x * k + d.x * l, a.y * i + b.y * j + c.y * k + d.y * l, a.z * i + b.z * j + c.z * k + d.z * l);
    }
}
