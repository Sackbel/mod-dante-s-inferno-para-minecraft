package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Piedra;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Anillo que marca el momento del parry, marca del enemigo fijado y flechas de ataques fuera de pantalla.
 * Se dibujan en la interfaz, proyectando la posición, para que el personaje nunca los tape.
 */
final class Avisos {
    private static final int BLANCO = 0xFFF4F1E6, ROJO = 0xFFFF3B2E, DORADO = 0xFFFFC23D, AMBAR = 0xFFFFB02E, SOMBRA = 0x90101418;
    /** Radio interior de la banda fija y su grosor, en bloques. El grosor equivale a la ventana de parry. */
    private static final float INTERIOR = 0.17F, BANDA = 0.1F, CERCA_DE_LA_CAMARA = 1.6F;
    private static final Matrix4f VISTA = new Matrix4f();
    private static Vec3 camara = Vec3.ZERO;

    private Avisos() {}

    static void capturar(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        VISTA.set(e.getProjectionMatrix()).mul(e.getModelViewMatrix());
        camara = e.getCamera().getPosition();
    }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || !Combate.armado(mc.player)) return;
        float parcial = reloj.getGameTimeDeltaPartialTick(true);
        LivingEntity fijado = Fijado.objetivo();
        for (EnemigoAbismo e : mc.level.getEntitiesOfClass(EnemigoAbismo.class, mc.player.getBoundingBox().inflate(16),
                e -> e.isAlive() && e.estaAtacando())) {
            float falta = e.proximoGolpe() - e.tiempoAccion() - parcial;
            if (falta <= 0) continue;
            float[] p = proyectar(g, altura(e, parcial));
            if (p == null || p[0] < 0 || p[1] < 0 || p[0] > g.guiWidth() || p[1] > g.guiHeight()) {
                flecha(g, mc, e, e.atacaImparable() ? ROJO : BLANCO);
                continue;
            }
            // pegado a la cámara el enemigo no se dibuja: la flecha indica de dónde viene
            if (p[3] < CERCA_DE_LA_CAMARA) {
                flecha(g, mc, e, e.atacaImparable() ? ROJO : BLANCO);
                if (e.atacaImparable()) continue;
            }
            anillo(g, p, falta, e.atacaImparable());
            if (e == fijado) fijado = null;
        }
        // las pedradas avisan ellas mismas: el anillo se cierra al llegar
        for (Piedra o : mc.level.getEntitiesOfClass(Piedra.class, mc.player.getBoundingBox().inflate(20))) {
            float falta = o.llegada(mc.player, parcial);
            if (falta <= 0) continue;
            float[] p = proyectar(g, o.getPosition(parcial));
            if (p == null || p[0] < 0 || p[1] < 0 || p[0] > g.guiWidth() || p[1] > g.guiHeight()) flecha(g, mc, o, BLANCO);
            else anillo(g, p, falta, false);
        }
        if (fijado != null && fijado.isAlive()) {
            float[] p = proyectar(g, altura(fijado, parcial));
            if (p != null) {
                corona(g, p[0], p[1], 0, 5, 4, SOMBRA);
                corona(g, p[0], p[1], 0, 3.2F, 4, AMBAR);
            }
        }
        g.flush();
    }

    private static void anillo(GuiGraphics g, float[] p, float falta, boolean imparable) {
        float bloque = p[2], x = p[0], y = p[1];
        boolean ahora = !imparable && falta <= Combate.VENTANA_PARRY;
        if (!imparable) {
            corona(g, x, y, INTERIOR * bloque, (INTERIOR + BANDA) * bloque, 36, ahora ? 0x90FFC23D : 0x60F4F1E6);
        }
        float r = (INTERIOR + BANDA * falta / Combate.VENTANA_PARRY) * bloque;
        float grosor = Math.max(1, bloque * 0.03F);
        corona(g, x, y, r - grosor - 0.7F, r + grosor + 0.7F, 36, SOMBRA);
        corona(g, x, y, r - grosor, r + grosor, 36, imparable ? ROJO : ahora ? DORADO : BLANCO);
    }

    /** Flecha alrededor del centro: arriba es delante, abajo es detrás. */
    static void flecha(GuiGraphics g, Minecraft mc, Entity e, int color) { flecha(g, mc, e.position(), color); }

    static void flecha(GuiGraphics g, Minecraft mc, Vec3 p, int color) {
        double dx = p.x - mc.player.getX(), dz = p.z - mc.player.getZ();
        float a = ((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - mc.gameRenderer.getMainCamera().getYRot()) * Mth.DEG_TO_RAD;
        float sx = Mth.sin(a), sy = -Mth.cos(a), r = g.guiHeight() * 0.34F;
        float x = g.guiWidth() / 2F + sx * r, y = g.guiHeight() / 2F + sy * r;
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        for (int capa = 0; capa < 2; capa++) {
            float t = capa == 0 ? 19 : 15;
            // en sentido antihorario: la interfaz descarta las caras del revés
            cuad(g, v, x + sx * t, y + sy * t, x + sy * t - sx * t * 0.6F, y - sx * t - sy * t * 0.6F, x, y,
                    x - sy * t - sx * t * 0.6F, y + sx * t - sy * t * 0.6F, capa == 0 ? SOMBRA : color);
        }
    }

    private static Vec3 altura(LivingEntity e, float parcial) { return e.getPosition(parcial).add(0, e.getBbHeight() * 0.66, 0); }

    /** Centro en pantalla (x, y), píxeles por bloque a esa distancia y distancia a la cámara; null si queda detrás. */
    static float[] proyectar(GuiGraphics g, Vec3 punto) {
        Vec3 o = punto.subtract(camara);
        Vector4f v = VISTA.transform(new Vector4f((float) o.x, (float) o.y, (float) o.z, 1));
        if (v.w <= 0.05F) return null;
        float escala = Mth.clamp(g.guiHeight() / 2F * Math.abs(VISTA.getRowColumn(1, 1)) / v.w, 38, 130);
        return new float[] {(v.x / v.w + 1) / 2 * g.guiWidth(), (1 - v.y / v.w) / 2 * g.guiHeight(), escala, v.w};
    }

    private static void corona(GuiGraphics g, float x, float y, float r0, float r1, int lados, int color) {
        VertexConsumer v = g.bufferSource().getBuffer(RenderType.gui());
        r0 = Math.max(0, r0);
        for (int i = 0; i < lados; i++) {
            float a = Mth.TWO_PI * i / lados, b = Mth.TWO_PI * (i + 1) / lados;
            float ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b), sb = Mth.sin(b);
            cuad(g, v, x + ca * r1, y + sa * r1, x + ca * r0, y + sa * r0, x + cb * r0, y + sb * r0, x + cb * r1, y + sb * r1, color);
        }
    }

    private static void cuad(GuiGraphics g, VertexConsumer v, float ax, float ay, float bx, float by, float cx, float cy,
                             float dx, float dy, int color) {
        Matrix4f m = g.pose().last().pose();
        v.addVertex(m, ax, ay, 0).setColor(color);
        v.addVertex(m, bx, by, 0).setColor(color);
        v.addVertex(m, cx, cy, 0).setColor(color);
        v.addVertex(m, dx, dy, 0).setColor(color);
    }
}
