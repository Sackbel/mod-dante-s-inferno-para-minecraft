package com.nueveabismos.client;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.nueveabismos.NueveAbismos;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Vector3f;

/**
 * Dibuja todos los efectos del fotograma de una sola vez y con una sola textura.
 * Los colores van multiplicados por su opacidad: con el mismo ajuste, lo que brilla se suma al fondo y lo que mancha lo tapa.
 */
final class Pincel {
    private static final ResourceLocation HOJA = NueveAbismos.id("textures/entity/efectos.png");
    // Casillas de la textura, como en herramientas/efectos.py
    static final int BRILLO = 0, CHISPA = 1, DESTELLO = 2, GLINT = 3, ANIMA = 4, LLAMA = 8, HUMO = 12, GOTA = 16, CRUZ = 19, SALPICADURA = 20,
            ESQUIRLA = 24, CENIZA = 27, RAIZ = 28, MANO = 29, FILO = 30, BRASA = 31;
    static final int GRIETA = 0, SELLO = 1, FOSA = 2, QUEMADO = 3, CHARCO = 4, CIRCULO = 5;
    static final int ESTELA = 0, ONDA = 1, RAYOS = 2, RUNAS = 3;
    private static final float BORDE = 0.25F / 512;
    /** Más cerca de la cámara no se dibuja nada: taparía la pantalla y es lo que más cuesta a los gráficos integrados. */
    private static final float CERCA = 0.7F, CERCA_FIN = 1.7F;

    private static ShaderInstance sombreador;

    private final ByteBufferBuilder memoria = new ByteBufferBuilder(1 << 17);
    private BufferBuilder b;
    double cx, cy, cz;
    final Vector3f derecha = new Vector3f(), arriba = new Vector3f(), frente = new Vector3f();
    private float niebla0, niebla1;
    private float u0, v0, u1, v1;
    private int color;
    private int cuadros;

    static void registrar(RegisterShadersEvent e) {
        try {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), NueveAbismos.id("efectos"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> sombreador = s);
        } catch (IOException x) {
            throw new UncheckedIOException(x);
        }
    }

    void empezar(Camera c) {
        cx = c.getPosition().x;
        cy = c.getPosition().y;
        cz = c.getPosition().z;
        derecha.set(c.getLeftVector()).negate();
        arriba.set(c.getUpVector());
        frente.set(c.getLookVector());
        niebla0 = RenderSystem.getShaderFogStart();
        niebla1 = Math.max(niebla0 + 0.01F, RenderSystem.getShaderFogEnd());
        b = new BufferBuilder(memoria, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        cuadros = 0;
    }

    /** Devuelve cuántos cuadros ha dibujado. */
    int terminar() {
        MeshData malla = b.build();
        b = null;
        if (malla == null) return 0;
        RenderSystem.setShader(() -> sombreador);
        RenderSystem.setShaderTexture(0, HOJA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ZERO, DestFactor.ONE);
        BufferUploader.drawWithShader(malla);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        return cuadros;
    }

    /** Cuánto se ve algo a esa posición, relativa a la cámara: nada detrás, pegado a ella o más allá de la niebla. */
    float visible(float x, float y, float z, float radio) {
        float fondo = x * frente.x + y * frente.y + z * frente.z;
        if (fondo < -radio) return 0;
        float d = Mth.sqrt(x * x + y * y + z * z);
        return Mth.clamp((d + radio * 0.5F - CERCA) / (CERCA_FIN - CERCA), 0, 1) * lejos(d);
    }

    private float lejos(float d) { return Mth.clamp((niebla1 - d) / (niebla1 - niebla0), 0, 1); }

    void casilla(int n) { zona(n % 8 * 64, n / 8 * 64, 64, 64); }

    /** Dibujos grandes del suelo. */
    void mancha(int n) { zona(n % 4 * 128, 256 + n / 4 * 128, 128, 128); }

    /** Parte de una banda, de 0 a 1 a lo largo. */
    void banda(int n, float desde, float hasta) {
        zona(256, 384 + n * 32, 256, 32);
        float a = u0, largo = u1 - u0;
        u0 = a + largo * desde;
        u1 = a + largo * hasta;
    }

    private void zona(float x, float y, float w, float h) {
        u0 = x / 512 + BORDE;
        v0 = y / 512 + BORDE;
        u1 = (x + w) / 512 - BORDE;
        v1 = (y + h) / 512 - BORDE;
    }

    /** @param luz si brilla: se suma a lo que haya detrás en vez de taparlo */
    void color(int rgb, float alfa, boolean luz) { color((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, alfa, luz); }

    void color(float r, float g, float a, float alfa, boolean luz) {
        float k = Mth.clamp(alfa, 0, 1) * 255;
        color = (luz ? 0 : (int) k) << 24 | (int) (Math.min(1, r) * k) << 16 | (int) (Math.min(1, g) * k) << 8 | (int) (Math.min(1, a) * k);
    }

    private void punto(float x, float y, float z, float u, float v) { b.addVertex(x, y, z).setUv(u, v).setColor(color); }

    /** Cuadro mirando a la cámara, girado {@code giro} radianes. Posición relativa a la cámara; {@code w, h}: medio ancho y medio alto. */
    void cara(float x, float y, float z, float w, float h, float giro) {
        float s = Mth.sin(giro), c = Mth.cos(giro);
        eje(x, y, z, (derecha.x * c + arriba.x * s) * w, (derecha.y * c + arriba.y * s) * w, (derecha.z * c + arriba.z * s) * w,
                (arriba.x * c - derecha.x * s) * h, (arriba.y * c - derecha.y * s) * h, (arriba.z * c - derecha.z * s) * h);
    }

    /** Cuadro con sus dos semiejes: hacia la derecha y hacia lo alto del dibujo. */
    void eje(float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz) {
        cuadros++;
        punto(x - ax - bx, y - ay - by, z - az - bz, u0, v1);
        punto(x + ax - bx, y + ay - by, z + az - bz, u1, v1);
        punto(x + ax + bx, y + ay + by, z + az + bz, u1, v0);
        punto(x - ax + bx, y - ay + by, z - az + bz, u0, v0);
    }

    /** Tumbado en el suelo. */
    void suelo(float x, float y, float z, float r, float giro) {
        float s = Mth.sin(giro) * r, c = Mth.cos(giro) * r;
        eje(x, y, z, c, 0, s, s, 0, -c);
    }

    /** Tramo de cinta entre dos bordes; cada extremo con su opacidad ya puesta en {@code color0} y {@code color1}. */
    void tramo(float ax, float ay, float az, float bx, float by, float bz, int color0,
               float cx, float cy, float cz, float dx, float dy, float dz, int color1) {
        cuadros++;
        color = color0;
        punto(ax, ay, az, u0, v0);
        punto(bx, by, bz, u0, v1);
        color = color1;
        punto(dx, dy, dz, u1, v1);
        punto(cx, cy, cz, u1, v0);
    }

    /** El color actual, para {@link #tramo}. */
    int tinta(int rgb, float alfa, boolean luz) {
        color(rgb, alfa, luz);
        return color;
    }

    /**
     * Aro o arco horizontal. El frente del dibujo queda en {@code r1, y1} y la cola en {@code r0, y0}: con alturas iguales es un anillo en el suelo;
     * con radios iguales, una banda de pie.
     * @param giro centro del arco, en radianes, como el de una entidad
     * @param repite veces que se repite la banda en la vuelta entera
     */
    void aro(int banda, float x, float y, float z, float r0, float y0, float r1, float y1, float giro, float arco, int repite, int rgb, float alfa, boolean luz) {
        int n = Math.max(4, Math.round(36 * arco / Mth.TWO_PI));
        n = Math.max(repite, n / repite * repite);
        int trozos = n / repite;
        float medio = arco < 6.2F ? 1 : 0;
        for (int i = 0; i < n; i++) {
            float f0 = i / (float) n, f1 = (i + 1) / (float) n;
            float a0 = giro + (f0 - 0.5F) * arco, a1 = giro + (f1 - 0.5F) * arco;
            float s0 = -Mth.sin(a0), c0 = Mth.cos(a0), s1 = -Mth.sin(a1), c1 = Mth.cos(a1);
            float px = x + s0 * r1, pz = z + c0 * r1, qx = x + s1 * r1, qz = z + c1 * r1;
            banda(banda, (i % trozos) / (float) trozos, (i % trozos + 1) / (float) trozos);
            // los arcos se apagan hacia los extremos
            float e0 = medio == 0 ? 1 : Mth.clamp((0.5F - Math.abs(f0 - 0.5F)) * 5, 0, 1), e1 = medio == 0 ? 1 : Mth.clamp((0.5F - Math.abs(f1 - 0.5F)) * 5, 0, 1);
            int t0 = tinta(rgb, alfa * e0 * visible(px, y + y1, pz, 0), luz), t1 = tinta(rgb, alfa * e1 * visible(qx, y + y1, qz, 0), luz);
            tramo(px, y + y1, pz, x + s0 * r0, y + y0, z + c0 * r0, t0, qx, y + y1, qz, x + s1 * r0, y + y0, z + c1 * r0, t1);
        }
    }
}
