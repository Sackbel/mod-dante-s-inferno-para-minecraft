package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.EnemigoAbismo;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Enemigo creado con herramientas/hermanos.js. Sus huesos son piezas normales de Minecraft, así que admiten sus animaciones;
 * lo propio son las caras giradas, las que brillan en la oscuridad y la ropa que se mueve con el cuerpo.
 */
abstract class EnemigoModelo<T extends EnemigoAbismo> extends HierarchicalModel<T> {
    protected static final float SUELO = 24;
    private static final int DATOS = 23;

    /** Caras de un hueso: la normal y cuatro vértices con su sitio en la textura. */
    private static final class Caras extends ModelPart.Cube {
        private final float[] caras;
        private final boolean brilla;

        Caras(float[] caras, boolean brilla) {
            super(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 1, 1, Set.of());
            this.caras = caras;
            this.brilla = brilla;
        }

        @Override
        public void compile(PoseStack.Pose pose, VertexConsumer v, int luz, int capa, int color) {
            Matrix4f m = pose.pose();
            Vector3f n = new Vector3f(0, 1, 0), p = new Vector3f();
            for (int i = 0; i < caras.length; i += DATOS) {
                if (!brilla) pose.normal().transform(n.set(caras[i], caras[i + 1], caras[i + 2]));
                for (int k = i + 3; k < i + DATOS; k += 5) {
                    m.transformPosition(p.set(caras[k], caras[k + 1], caras[k + 2]));
                    v.addVertex(p.x, p.y, p.z, color, caras[k + 3], caras[k + 4], capa, brilla ? LightTexture.FULL_BRIGHT : luz, n.x, n.y, n.z);
                }
            }
        }
    }

    /** Huesos cuyo paso de una animación a otra se suaviza. */
    private static final Set<String> ARTICULACIONES = Set.of("root", "cadera", "torso", "cabeza", "brazoD", "brazoI", "codoD", "codoI",
            "manoD", "manoI", "musloD", "musloI", "piernaD", "piernaI", "pieD", "pieI", "lapida", "quijada", "cola0", "cola1", "cola2",
            "tenia0", "tenia1", "tenia2", "tenia3", "tenia4", "tenia5", "tenia6", "cabezota", "anillo0", "anillo1", "anillo2", "anillo3", "anillo4", "anillo5", "anillo6", "cabezon", "ala2", "ala3", "ancaD", "ancaI", "corvaD", "corvaI");
    private static final int DATOS_HUESO = 6;

    /** Lo que se recuerda de cada enemigo entre fotogramas: su última postura y el vaivén de la ropa, que sigue al cuerpo con retraso. */
    private static final class Memoria {
        float[] antes, desde;
        int clave;
        float cambio, retenido, largo;
        float atras, atrasRapidez, lado, ladoRapidez, torsoX, torsoY, reloj = Float.NaN;
    }

    final ResourceLocation textura;
    private final ModelPart raiz;
    private final Map<String, ModelPart> huesos = new HashMap<>();
    private final Map<ModelPart, ModelPart> padres = new HashMap<>();
    private final List<ModelPart> todos = new ArrayList<>();
    private final Map<T, Memoria> memorias = new WeakHashMap<>();
    private final List<ModelPart> articulaciones = new ArrayList<>();
    /** Lo pone el renderer: está tan lejos que sobra el detalle. */
    boolean lejos;
    /** Bloques que se hunde al morir. */
    protected float hondo = 0.9F;
    /** Los gigantes se dibujan a la mitad. */
    protected float escala = 1;
    /** Cuánto se levanta la ropa hacia atrás y hacia un lado en este fotograma, en radianes. */
    protected float atras, lado;

    EnemigoModelo(String nombre, ResourceManager recursos) {
        textura = NueveAbismos.id("textures/entity/" + nombre + ".png");
        Map<String, ModelPart> hijosRaiz = new HashMap<>();
        raiz = new ModelPart(List.of(), hijosRaiz);
        huesos.put("root", raiz);
        todos.add(raiz);
        try (DataInputStream d = new DataInputStream(new BufferedInputStream(recursos.open(NueveAbismos.id("enemigos/" + nombre + ".bin"))))) {
            List<Map<String, ModelPart>> hijos = new ArrayList<>();
            List<ModelPart> piezas = new ArrayList<>();
            int cuantos = d.readShort();
            for (int i = 0; i < cuantos; i++) {
                String clave = new String(d.readNBytes(d.readShort()), StandardCharsets.ISO_8859_1);
                int padre = d.readShort();
                // la herramienta mide con y hacia arriba y el frente en +z; Minecraft, al revés y con los pies en y = 24
                float x = d.readFloat(), y = -d.readFloat(), z = -d.readFloat();
                List<ModelPart.Cube> caras = new ArrayList<>();
                for (boolean brilla : new boolean[] {false, true}) {
                    float[] c = leer(d);
                    if (c.length > 0) caras.add(new Caras(c, brilla));
                }
                Map<String, ModelPart> suyos = new HashMap<>();
                ModelPart p = new ModelPart(caras, suyos), arriba = padre < 0 ? raiz : piezas.get(padre);
                p.setInitialPose(PartPose.offset(x, padre < 0 ? 24 + y : y, z));
                p.resetPose();
                hijos.add(suyos);
                piezas.add(p);
                todos.add(p);
                huesos.put(clave, p);
                if (ARTICULACIONES.contains(clave)) articulaciones.add(p);
                padres.put(p, arriba);
                (padre < 0 ? hijosRaiz : hijos.get(padre)).put(clave, p);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static float[] leer(DataInputStream d) throws IOException {
        float[] c = new float[d.readShort() * DATOS];
        for (int i = 0; i < c.length; i++) c[i] = d.readFloat();
        for (int i = 0; i < c.length; i += DATOS) {
            c[i + 1] = -c[i + 1];
            c[i + 2] = -c[i + 2];
            for (int k = i + 3; k < i + DATOS; k += 5) {
                c[k] /= 16;
                c[k + 1] /= -16;
                c[k + 2] /= -16;
            }
        }
        return c;
    }

    // --- Huesos ------------------------------------------------------------------------------

    @Override public ModelPart root() { return raiz; }

    @Override public Optional<ModelPart> getAnyDescendantWithName(String nombre) { return Optional.ofNullable(huesos.get(nombre)); }

    protected ModelPart hueso(String nombre) {
        ModelPart p = huesos.get(nombre);
        if (p == null) throw new IllegalArgumentException("Falta el hueso " + nombre);
        return p;
    }

    /** Huesos cuyo nombre empieza así, en orden. */
    protected ModelPart[] serie(String prefijo) {
        return huesos.keySet().stream().filter(n -> n.startsWith(prefijo)).sorted().map(huesos::get).toArray(ModelPart[]::new);
    }

    /** Postura de partida de un hueso, en grados: las animaciones se suman a ella. */
    protected void postura(String nombre, float x, float y, float z) {
        ModelPart p = hueso(nombre);
        p.setInitialPose(PartPose.offsetAndRotation(p.x, p.y, p.z, x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD));
        p.resetPose();
    }

    protected void empezar() { todos.forEach(ModelPart::resetPose); }

    /** Dónde está un hueso respecto al cuerpo entero, en dieciseisavos de bloque. */
    protected Matrix4f lugar(ModelPart p) {
        Matrix4f m = p == raiz ? new Matrix4f() : lugar(padres.get(p));
        return m.translate(p.x, p.y, p.z).rotateZYX(p.zRot, p.yRot, p.xRot);
    }

    /** Giro que debe tener un hueso para quedar orientado así respecto al cuerpo, haga lo que haga su padre. */
    protected void orientar(ModelPart p, Quaternionf giro) {
        Vector3f e = lugar(padres.get(p)).getNormalizedRotation(new Quaternionf()).conjugate().mul(giro).getEulerAnglesZYX(new Vector3f());
        p.setRotation(e.x, e.y, e.z);
    }

    /** Sube o baja un hueso hasta que el punto más bajo de los indicados toque el suelo. Cada punto es {x, y, z} respecto al suyo. */
    protected void apoyar(ModelPart mueve, ModelPart[] de, float[][] puntos) { mueve.y -= hundido(de, puntos); }

    /** Cuánto baja del suelo el más bajo de esos puntos; negativo si no lo toca. */
    protected float hundido(ModelPart[] de, float[][] puntos) {
        float fondo = -100;
        Vector3f p = new Vector3f();
        for (ModelPart h : de) {
            Matrix4f m = lugar(h);
            for (float[] c : puntos) fondo = Math.max(fondo, m.transformPosition(p.set(c[0], c[1], c[2])).y);
        }
        return fondo - SUELO;
    }

    // --- Postura -----------------------------------------------------------------------------

    /** Cada enemigo respira y anda a su aire: si no, parecerían copias. */
    protected static float desfase(EnemigoAbismo e) { return e.getId() * 23 % 80; }

    /** Pasa de la postura que tenía a la de la animación nueva, y lo deja clavado un instante si acaba de recibir un golpe. */
    protected void fundir(T e, float edad, int clave, float largo) {
        Memoria v = memorias.computeIfAbsent(e, k -> new Memoria());
        if (v.antes == null) {
            v.antes = new float[articulaciones.size() * DATOS_HUESO];
            v.clave = clave;
            v.retenido = e.retenido;
        } else {
            if (v.retenido != e.retenido) {
                v.desde = v.antes.clone();
                v.cambio = v.retenido = e.retenido;
                v.largo = 2;
            }
            if (v.clave != clave) {
                if (edad >= v.retenido || v.desde == null) v.desde = v.antes.clone();
                v.clave = clave;
                v.cambio = Math.max(edad, v.retenido);
                v.largo = largo;
            }
            if (v.desde != null) {
                float t = (edad - v.cambio) / v.largo;
                if (t >= 1) v.desde = null;
                else {
                    t = Math.max(0, t);
                    t = t * t * (3 - 2 * t);
                    for (int i = 0, k = 0; i < articulaciones.size(); i++, k += DATOS_HUESO) {
                        ModelPart p = articulaciones.get(i);
                        p.x = Mth.lerp(t, v.desde[k], p.x);
                        p.y = Mth.lerp(t, v.desde[k + 1], p.y);
                        p.z = Mth.lerp(t, v.desde[k + 2], p.z);
                        p.xRot = Mth.lerp(t, v.desde[k + 3], p.xRot);
                        p.yRot = Mth.lerp(t, v.desde[k + 4], p.yRot);
                        p.zRot = Mth.lerp(t, v.desde[k + 5], p.zRot);
                    }
                }
            }
        }
        for (int i = 0, k = 0; i < articulaciones.size(); i++, k += DATOS_HUESO) {
            ModelPart p = articulaciones.get(i);
            v.antes[k] = p.x;
            v.antes[k + 1] = p.y;
            v.antes[k + 2] = p.z;
            v.antes[k + 3] = p.xRot;
            v.antes[k + 4] = p.yRot;
            v.antes[k + 5] = p.zRot;
        }
    }

    // --- Ropa --------------------------------------------------------------------------------

    protected void moverRopa(T e, float edad, float fuerzaPaso) {
        Memoria v = memorias.computeIfAbsent(e, k -> new Memoria());
        ModelPart torso = hueso("torso");
        float dt = edad - v.reloj;
        if (!(dt >= 0 && dt < 10)) {
            v.torsoX = torso.xRot;
            v.torsoY = torso.yRot;
            dt = 0;
        }
        v.reloj = edad;
        float giroX = torso.xRot - v.torsoX, giroY = torso.yRot - v.torsoY;
        v.torsoX = torso.xRot;
        v.torsoY = torso.yRot;
        v.atrasRapidez += Mth.clamp(giroX, -0.5F, 0.5F) * 0.55F;
        v.ladoRapidez -= Mth.clamp(giroY, -0.5F, 0.5F) * 0.45F;
        float objetivo = Math.min(1, fuerzaPaso) * 0.42F + (float) Mth.clamp(-e.getDeltaMovement().y * 1.2, 0, 1) * (e.onGround() ? 0 : 1);
        for (float queda = dt; queda > 0; queda -= 0.5F) {
            float h = Math.min(queda, 0.5F);
            v.atrasRapidez += ((objetivo - v.atras) * 0.12F - v.atrasRapidez * 0.28F) * h;
            v.ladoRapidez += (-v.lado * 0.12F - v.ladoRapidez * 0.24F) * h;
            v.atras += v.atrasRapidez * h;
            v.lado += v.ladoRapidez * h;
        }
        v.atras = Mth.clamp(v.atras, -0.25F, 1.1F);
        v.lado = Mth.clamp(v.lado, -0.8F, 0.8F);
        atras = v.atras;
        lado = v.lado;
    }

    /** @param haciaFuera 1 si cuelga por detrás y -1 si cuelga por delante: la ropa nunca se mete en el cuerpo */
    protected void colgar(ModelPart p, int haciaFuera, float edad, int i, float amplitud) {
        float brisa = Mth.sin(edad * 0.07F + i * 1.7F) * 0.035F + 0.035F;
        p.xRot += Math.max(0, atras * haciaFuera * (haciaFuera > 0 ? 1 : 0.6F) + brisa) * haciaFuera * amplitud;
        p.zRot += (lado + Mth.sin(edad * 0.053F + i * 2.3F) * 0.03F) * amplitud;
    }

    /** Los faldones 1 a 3 cuelgan por delante, 4 a 6 por detrás, y 7 y 8 a los lados. Las piernas los empujan. */
    protected void moverFaldones(float edad) {
        float d = hueso("musloD").xRot, i = hueso("musloI").xRot;
        for (int k = 1; k <= 6; k++) {
            ModelPart f = hueso("faldon" + k);
            boolean delante = k <= 3;
            int columna = (k - 1) % 3;
            float pierna = columna == 0 ? d : columna == 2 ? i : (d + i) / 2;
            f.xRot += delante ? Math.min(0, pierna * 0.85F) : Math.max(0, pierna * 0.85F);
            colgar(f, delante ? -1 : 1, edad, k, 0.8F);
        }
        hueso("faldon7").zRot += 0.05F + Math.max(0, lado) * 0.6F;
        hueso("faldon8").zRot -= 0.05F + Math.max(0, -lado) * 0.6F;
        hueso("faldon7").xRot += d * 0.5F;
        hueso("faldon8").xRot += i * 0.5F;
    }

    // --- Animaciones ---------------------------------------------------------------------------

    static Keyframe giro(float segundo, float x, float y, float z) {
        return new Keyframe(segundo, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    static Keyframe paso(float segundo, float x, float y, float z) {
        return new Keyframe(segundo, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    static AnimationChannel mover(Keyframe... cuadros) { return new AnimationChannel(AnimationChannel.Targets.POSITION, cuadros); }

    static AnimationChannel rotar(Keyframe... cuadros) { return new AnimationChannel(AnimationChannel.Targets.ROTATION, cuadros); }
}
