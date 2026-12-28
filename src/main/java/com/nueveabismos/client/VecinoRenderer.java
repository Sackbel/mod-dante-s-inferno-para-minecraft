package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.juego.Hermano;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** La gente del pueblo usa el mismo esqueleto que los hermanos, así que anda, se sienta y respira como ellos. */
final class VecinoRenderer extends EntityRenderer<Vecino> {
    private static final float ESCALA = 0.9375F;

    private static final class Cuerpo {
        final Esqueleto esqueleto = new Esqueleto();
        final Esqueleto.Datos datos = new Esqueleto.Datos();
        float tumbado = -1;
        float antes;
    }

    private final Map<Quien, HermanoModelo> modelos = new EnumMap<>(Quien.class);
    private final Map<Vecino, Cuerpo> cuerpos = new WeakHashMap<>();

    VecinoRenderer(EntityRendererProvider.Context c) {
        super(c);
        for (Quien q : Quien.values()) modelos.put(q, new HermanoModelo(q == Quien.DAVID || q == Quien.DANIEL ? "hermanos" : "vecinos", q == Quien.MARIDO ? "hombre" : q.name().toLowerCase(Locale.ROOT), Hermano.NINGUNO, c.getResourceManager()));
        shadowRadius = 0.4F;
    }

    @Override public ResourceLocation getTextureLocation(Vecino e) { return modelos.get(e.quien()).textura; }

    @Override
    public void render(Vecino e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        HermanoModelo m = modelos.get(e.quien());
        Cuerpo c = cuerpos.computeIfAbsent(e, k -> new Cuerpo());
        float edad = e.tickCount + parcial, cuerpo = Mth.rotLerp(parcial, e.yRotO, e.getYRot());
        shadowRadius = 0.4F * e.quien().escala;
        float quiere = e.postura() == Postura.TUMBADO || e.postura() == Postura.CAYENDO ? 1 : 0, dt = Mth.clamp(edad - c.antes, 0, 5);
        c.antes = edad;
        // al levantarse de la cama se ve el movimiento entero
        c.tumbado = c.tumbado < 0 ? quiere : Mth.approach(c.tumbado, quiere, dt / 26F);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - cuerpo));
        tumbar(pose, Esqueleto.suave(c.tumbado));
        float k = ESCALA * e.quien().escala;
        pose.scale(-k, -k, k);
        pose.translate(0, -1.501F, 0);
        if (e.quien() == Quien.PERRO) posarPerro(m, e, edad, parcial);
        else posar(c, m, e, edad, parcial, cuerpo);
        boolean trasluce = e.quien() == Quien.MARIDO;
        m.renderToBuffer(pose, buffer.getBuffer(trasluce ? RenderType.entityTranslucent(m.textura) : RenderType.entityCutoutNoCull(m.textura)), trasluce ? Math.max(luz, 0xA0) : luz, OverlayTexture.NO_OVERLAY, trasluce ? 0x90B8D0E8 : -1);
        pose.popPose();
    }

    /** Echa hacia atrás el cuerpo hasta dejarlo boca arriba, con los pies donde estaban. */
    static void tumbar(PoseStack pose, float cuanto) {
        if (cuanto <= 0) return;
        pose.translate(0, 0.2F * cuanto, 0);
        pose.mulPose(Axis.XP.rotationDegrees(90 * cuanto));
    }

    private static void posar(Cuerpo c, HermanoModelo m, Vecino e, float edad, float parcial, float cuerpo) {
        Esqueleto.Datos d = c.datos;
        // cada uno respira a su aire
        float suyo = edad + e.quien().ordinal() * 37;
        d.hermano = Hermano.NINGUNO;
        d.edad = suyo;
        d.paso = e.walkAnimation.position(parcial);
        d.fuerza = Math.min(1, e.walkAnimation.speed(parcial));
        d.mirarLado = Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(parcial, e.yHeadRotO, e.yHeadRot) - cuerpo), -80, 80);
        d.mirarAbajo = Mth.lerp(parcial, e.xRotO, e.getXRot());
        Postura p = e.postura();
        d.ojos = p == Postura.EN_VELA ? 2 : p == Postura.TUMBADO ? 1 : 0;
        d.sentado = p == Postura.SENTADO ? 1 : 0;
        c.esqueleto.reposo(d);
        float r = Mth.sin(suyo * 0.09F);
        switch (p) {
            case SENTADO -> brazos(d, -46, 8, -46, 0, 4);
            case TUMBADO -> brazos(d, -30, 26, -30, 0, 0);
            // los brazos caídos, la cabeza un poco atrás y un balanceo apenas visible
            case EN_VELA -> {
                brazos(d, e.vela() ? -68 : -2, 0, -2, Mth.sin(suyo * 0.035F) * 1.6F, -2 + r * 1.2F);
                d.mirarLado = 0;
                d.mirarAbajo = -9;
            }
            case LEYENDO -> {
                brazos(d, -62 + r, 26, -62 - r, 0, 6);
                d.mirarAbajo += 14;
            }
            case OFRECIENDO -> brazos(d, -58 + r * 2, 14, -58 - r * 2, 0, 5);
            case TRABAJANDO -> {
                float t = Mth.sin(suyo * 0.22F);
                brazos(d, -62 + t * 16, 12, -58 - t * 12, t * 5, 12);
                d.mirarAbajo += 18;
            }
            // cogidos: una mano en alto, a un lado, y la otra a la espalda del otro
            case BAILANDO -> {
                boolean ella = e.quien() != Quien.MARIDO;
                angulos(d, ella ? -34 : -52, ella ? 0 : -24, ella ? 72 : 4, ella ? -52 : -34, ella ? 24 : 0, ella ? -4 : -72, 0, 2);
                d.mirarLado = 0;
                d.mirarAbajo = ella ? -8 : 12;
            }
            case SENALANDO -> angulos(d, -90, 4, 0, -6, 0, -10, -12, 2);
            case CAYENDO -> angulos(d, -24, 0, 78, -24, 0, -78, 0, 0);
            default -> { if (e.vela()) d.pose[0] = -58 * Mth.DEG_TO_RAD; }
        }
        HermanoModelo.Hueso vela = m.hueso("vela"), baston = m.hueso("baston"), silla = m.hueso("silla"), espada = m.hueso("espada");
        if (vela != null) vela.visible = e.vela();
        if (baston != null) baston.visible = p != Postura.TUMBADO;
        if (silla != null) {
            silla.visible = p == Postura.SENTADO;
            silla.lugar.identity();
        }
        c.esqueleto.resolver(d, m);
        if (vela != null) vela.seguir().rotateX(-Mth.HALF_PI * 0.35F);
        // en alto, sigue al brazo; si no, la lleva baja
        if (espada != null) espada.seguir().rotateX(p == Postura.SENALANDO ? Mth.HALF_PI : 0.42F);
        if (baston != null) {
            // siempre a plomo
            baston.seguir();
            org.joml.Vector3f v = baston.lugar.getTranslation(new org.joml.Vector3f());
            baston.lugar.translation(v).rotateX(-Mth.HALF_PI + 0.12F).translate(0, 0, -1.5F);
        }
    }

    private static void brazos(Esqueleto.Datos d, float derecho, float dentro, float izquierdo, float giro, float inclina) {
        float[] p = {derecho, -dentro, 4, izquierdo, dentro, -4, giro, inclina, 0};
        for (int i = 0; i < p.length; i++) d.pose[i] = p[i] * Mth.DEG_TO_RAD;
    }

    private static void angulos(Esqueleto.Datos d, float... p) {
        for (int i = 0; i < p.length; i++) d.pose[i] = p[i] * Mth.DEG_TO_RAD;
        d.pose[8] = 0;
    }

    private static void posarPerro(HermanoModelo m, Vecino e, float edad, float parcial) {
        float paso = e.walkAnimation.position(parcial), f = Math.min(1, e.walkAnimation.speed(parcial));
        boolean sentado = e.postura() == Postura.SENTADO, vela = e.postura() == Postura.EN_VELA;
        HermanoModelo.Hueso c = m.hueso("cuerpo");
        c.lugar.translation(0, c.origen.y - (sentado ? 1.4F : 0), 0).rotateX(sentado ? -0.45F : 0);
        m.hueso("cabeza").seguir().rotateY(-Mth.wrapDegrees(Mth.rotLerp(parcial, e.yHeadRotO, e.yHeadRot) - e.getYRot()) * Mth.DEG_TO_RAD * 0.8F).rotateX(sentado ? 0.4F : 0.05F * Mth.sin(edad * 0.1F));
        m.hueso("cola").seguir().rotateY(vela ? 0 : Mth.sin(edad * 0.5F) * 0.5F);
        for (String k : new String[] {"pataAD", "pataAI", "pataTD", "pataTI"}) {
            HermanoModelo.Hueso h = m.hueso(k);
            float fase = k.equals("pataAD") || k.equals("pataTI") ? 0 : Mth.PI;
            h.lugar.translation(h.origen).rotateX(sentado && k.startsWith("pataT") ? -1.3F : Mth.cos(paso * 1.1F + fase) * 0.7F * f);
            if (sentado && k.startsWith("pataT")) h.lugar.translate(0, 0.6F, 0);
        }
    }
}
