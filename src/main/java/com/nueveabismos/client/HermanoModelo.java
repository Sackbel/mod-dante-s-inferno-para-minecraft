package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.juego.Hermano;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Cuerpo de un hermano o de un vecino, creado con herramientas/hermanos.js. Mide en dieciseisavos de bloque, con los pies en y = 0 y el
 * frente hacia +z; cada hueso guarda dónde está en ese espacio. La postura la calcula {@link Esqueleto}.
 */
final class HermanoModelo extends PlayerModel<AbstractClientPlayer> {
    private static final int DATOS = 23;

    static final class Hueso {
        final Hueso padre;
        final Vector3f origen;
        final Matrix4f lugar = new Matrix4f();
        /** Por cara: la normal y cuatro vértices con su sitio en la textura. */
        private final float[] caras;
        boolean visible = true;

        Hueso(Hueso padre, Vector3f origen, float[] caras) {
            this.padre = padre;
            this.origen = origen;
            this.caras = caras;
        }

        /** Se coloca unido a su padre, sin giro propio. */
        Matrix4f seguir() { return lugar.set(padre.lugar).translate(origen); }
    }

    final Hermano hermano;
    final ResourceLocation textura;
    private final Map<String, Hueso> huesos = new HashMap<>();
    private final Hueso[] todos;

    HermanoModelo(Hermano h, ResourceManager recursos) { this("hermanos", h == Hermano.CAMPANERO ? "david" : "daniel", h, recursos); }

    HermanoModelo(String carpeta, String nombre, Hermano h, ResourceManager recursos) {
        super(LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot(), false);
        hermano = h;
        textura = NueveAbismos.id("textures/entity/" + nombre + ".png");
        try (DataInputStream d = new DataInputStream(new java.io.BufferedInputStream(recursos.open(NueveAbismos.id(carpeta + "/" + nombre + ".bin"))))) {
            todos = new Hueso[d.readShort()];
            for (int i = 0; i < todos.length; i++) {
                String clave = new String(d.readNBytes(d.readShort()), StandardCharsets.ISO_8859_1);
                int padre = d.readShort();
                Vector3f origen = new Vector3f(d.readFloat(), d.readFloat(), d.readFloat());
                float[] caras = new float[d.readShort() * DATOS];
                for (int k = 0; k < caras.length; k++) caras[k] = d.readFloat();
                todos[i] = new Hueso(padre < 0 ? null : todos[padre], origen, caras);
                huesos.put(clave, todos[i]);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Puede ser null: no todos los huesos los tienen los dos. */
    Hueso hueso(String nombre) { return huesos.get(nombre); }

    @Override
    public void setupAnim(AbstractClientPlayer j, float paso, float fuerza, float edad, float giro, float inclinacion) {
        AnimacionJugador.aplicar(j, this, paso, fuerza, edad, giro, inclinacion);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer v, int luz, int capa, int color) {
        PoseStack.Pose base = pose.last();
        Matrix4f raiz = new Matrix4f(base.pose()).translate(0, 1.5F, 0).rotateX((float) Math.PI).scale(1 / 16F), m = new Matrix4f();
        Matrix3f giro = new Matrix3f(base.normal()).rotateX((float) Math.PI), n = new Matrix3f(), aux = new Matrix3f();
        Vector3f p = new Vector3f(), q = new Vector3f();
        for (Hueso h : todos) {
            if (!h.visible) continue;
            raiz.mul(h.lugar, m);
            giro.mul(h.lugar.get3x3(aux), n);
            float[] c = h.caras;
            for (int i = 0; i < c.length; i += DATOS) {
                n.transform(q.set(c[i], c[i + 1], c[i + 2]));
                for (int k = i + 3; k < i + DATOS; k += 5) {
                    m.transformPosition(p.set(c[k], c[k + 1], c[k + 2]));
                    v.addVertex(p.x, p.y, p.z, color, c[k + 3], c[k + 4], capa, luz, q.x, q.y, q.z);
                }
            }
        }
    }

    /** El juego coloca el objeto a diez dieciseisavos del hombro: se compensa para que caiga dentro de la mano. */
    @Override
    public void translateToHand(HumanoidArm brazo, PoseStack pose) {
        boolean derecho = brazo == HumanoidArm.RIGHT;
        pose.translate(0, 1.5F, 0);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.scale(1 / 16F, 1 / 16F, 1 / 16F);
        pose.mulPose(hueso(derecho ? "manoD" : "manoI").lugar);
        pose.scale(16, 16, 16);
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.translate((derecho ? 1 : -1) / 16F, -10 / 16F, 2 / 16F);
    }
}
