package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Balanceo;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Paquetes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Balanceo con la Segadora: busca raíces, mueve al jugador como un péndulo y dibuja la cuerda. */
final class Gancho {
    private static final Map<Integer, BlockPos> CUERDAS = new HashMap<>();
    private static final float CONO = 50;
    private static BlockPos cercana;
    private static double largo;
    private static Vec3 anterior, inercia;
    private static int ticks;

    private Gancho() {}

    static void limpiar() {
        CUERDAS.clear();
        cercana = null;
        anterior = null;
    }

    static boolean colgado(Player j) { return CUERDAS.containsKey(j.getId()); }

    /** Raíz a la que se engancharía ahora mismo, o null. */
    static BlockPos cercana() { return cercana; }
    /** Lo que alcanzaría es una palanca, y no una raíz. */
    static boolean palanca() { return cercana != null && Combate.tirable(Minecraft.getInstance().level.getBlockState(cercana)); }

    static void recibir(Paquetes.Gancho p) {
        Minecraft mc = Minecraft.getInstance();
        if (p.raiz().isEmpty()) {
            CUERDAS.remove(p.entidad());
            return;
        }
        CUERDAS.put(p.entidad(), p.raiz().get());
        if (mc.player == null || mc.player.getId() != p.entidad()) return;
        Vec3 mano = mano(mc.player), raiz = p.raiz().get().getCenter();
        boolean encadenado = anterior != null;
        largo = Balanceo.largo(mano, raiz);
        inercia = encadenado ? inercia : mc.player.getDeltaMovement().multiply(1, 0, 1).add(Balanceo.impulsoInicial(mano, raiz));
        anterior = null;
        ticks = 0;
    }

    private static Vec3 mano(Player j) { return j.position().add(0, Balanceo.MANO, 0); }

    static void tick(LocalPlayer j, float direccion) {
        cercana = j.tickCount % 4 == 0 ? buscar(j) : cercana;
        BlockPos raiz = CUERDAS.get(j.getId());
        if (raiz == null) {
            anterior = null;
            return;
        }
        Vec3 mano = mano(j);
        // se parte de lo que se movió de verdad: así las paredes frenan el péndulo
        Vec3 previa = anterior == null ? inercia : mano.subtract(anterior);
        Vec3 empuje = Float.isNaN(direccion) ? Vec3.ZERO : Vec3.directionFromRotation(0, Camara.giro(j) + direccion);
        inercia = Balanceo.paso(mano, previa, raiz.getCenter(), largo, empuje);
        anterior = mano;
        j.setDeltaMovement(inercia);
        if (++ticks > 10 && j.onGround()) soltar(j, false);
    }

    static void soltar(LocalPlayer j, boolean impulso) {
        if (CUERDAS.remove(j.getId()) == null) return;
        if (impulso && inercia != null) j.setDeltaMovement(Balanceo.alSoltar(inercia));
        anterior = null;
        Controles.enviar(j, Paquetes.Tipo.SOLTAR, 0);
    }

    private static BlockPos buscar(LocalPlayer j) {
        if (Arma.de(j) != Arma.SEGADORA) return null;
        int r = (int) Combate.ALCANCE_PALANCA;
        BlockPos actual = CUERDAS.get(j.getId()), mejor = null;
        double nota = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(j.blockPosition().offset(-r, -5, -r), j.blockPosition().offset(r, r, r))) {
            var s = j.level().getBlockState(p);
            boolean palanca = Combate.tirable(s);
            if (!palanca && (!s.is(Registros.RAIZ.get()) || p.getY() <= j.getBlockY()) || p.equals(actual)) continue;
            Vec3 d = p.getCenter().subtract(j.getEyePosition());
            float giro = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
            float desvio = Math.abs(Mth.wrapDegrees(giro - Camara.giro(j)));
            if (d.length() > (palanca ? Combate.ALCANCE_PALANCA : Combate.ALCANCE_RAIZ) || desvio > CONO || palanca && !seVe(j, p)) continue;
            if (d.length() + desvio * 0.1 < nota) {
                nota = d.length() + desvio * 0.1;
                mejor = p.immutable();
            }
        }
        return mejor;
    }

    /** De los ojos a la argolla, sin pared por medio. */
    private static boolean seVe(LocalPlayer j, BlockPos p) {
        var h = j.level().clip(new net.minecraft.world.level.ClipContext(j.getEyePosition(), p.getCenter().add(0, 0.8, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, j));
        return h.getType() == net.minecraft.world.phys.HitResult.Type.MISS || h.getBlockPos().distSqr(p) <= 2;
    }

    /** Cuerda de raíces desde la mano hasta el anclaje. */
    static void dibujar(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || CUERDAS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        float parcial = e.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 c = e.getCamera().getPosition();
        var buffer = mc.renderBuffers().bufferSource();
        PoseStack pose = e.getPoseStack();
        for (var cuerda : CUERDAS.entrySet()) {
            if (!(mc.level.getEntity(cuerda.getKey()) instanceof Player j)) continue;
            Vec3 a = j.getPosition(parcial).add(0, Balanceo.MANO + 0.35, 0).subtract(c), b = cuerda.getValue().getCenter().subtract(c);
            Vec3 eje = b.subtract(a), lado = eje.cross(a.add(b).scale(0.5)).normalize().scale(0.05);
            Matrix4f m = pose.last().pose();
            VertexConsumer v = buffer.getBuffer(RenderType.leash());
            for (int i = 0; i <= 20; i++) {
                Vec3 p = a.add(eje.scale(i / 20.0)).add(lado.scale(Mth.sin(i * 1.7F)));
                float t = i % 2 == 0 ? 0.75F : 1;
                for (int s = -1; s <= 1; s += 2) {
                    v.addVertex(m, (float) (p.x + lado.x * s), (float) (p.y + lado.y * s), (float) (p.z + lado.z * s))
                            .setColor(0.42F * t, 0.62F * t, 0.5F * t, 1).setLight(LightTexture.FULL_BRIGHT);
                }
            }
            buffer.endBatch(RenderType.leash());
        }
    }

}
