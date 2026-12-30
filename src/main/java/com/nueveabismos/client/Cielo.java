package com.nueveabismos.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Partida;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Cielo, niebla y color de la luz de cada {@link Ambiente}. En los abismos queda como siempre: niebla espesa y nada arriba. */
final class Cielo extends DimensionSpecialEffects {
    /**
     * {@code sol}: luz que llega a lo que está al raso; {@code sombra}: la que queda bajo techo; {@code fuego}: fuerza de velas y faroles.
     * {@code astro}: 1, sol; -1, luna; 0, nada. Su altura y su lado, en grados.
     */
    private record Luz(int sol, int sombra, float fuego, int niebla, float cerca, float lejos, int cenit, int medio, int resplandor, int astro, float altura, float lado, int estrellas) {}

    private static final Map<Ambiente, Luz> LUCES = new EnumMap<>(Map.of(
            Ambiente.TARDE, new Luz(0xF4DCB4, 0x4A4350, 0.95F, 0xD9B488, 34, 118, 0x5B7FA6, 0xB4B0A2, 0xFFC46A, 1, 17, 250, 0),
            Ambiente.OCASO, new Luz(0x9A6E6C, 0x302A38, 1.05F, 0x7A4E50, 26, 104, 0x2C2F54, 0x6E4A60, 0xFF7A3C, 1, 3, 262, 40),
            Ambiente.NOCHE, new Luz(0x3E4E74, 0x181C2A, 1.05F, 0x10162A, 20, 92, 0x070B1A, 0x0E1630, 0x5A70A0, -1, 42, 60, 170),
            Ambiente.ALBA, new Luz(0xA9B3BC, 0x3A3F48, 0.75F, 0xA9B0B4, 9, 58, 0x7C8A99, 0x9DA6AC, 0xD8C4B4, 0, 6, 84, 0),
            Ambiente.SIMA, new Luz(0x2A3238, 0x20262C, 1.1F, 0x06090C, 6, 62, 0x020304, 0x040608, 0x06090C, 0, 0, 0, 0),
            Ambiente.LIMBO, new Luz(0x9A9FA6, 0x2C2F36, 1.0F, 0x7C8086, 16, 104, 0x3A3D44, 0x5C6067, 0x7C8086, 0, 0, 0, 0),
            Ambiente.OSARIO, new Luz(0x56626C, 0x3C444C, 1.3F, 0x0C1216, 12, 76, 0x030506, 0x070A0C, 0x0C1216, 0, 0, 0, 0),
            Ambiente.ARCHIVO, new Luz(0x6A5C4E, 0x5C4E42, 1.35F, 0x1E1712, 16, 84, 0x0A0806, 0x130F0B, 0x1E1712, 0, 0, 0, 0),
            Ambiente.HURACAN, new Luz(0xA8939C, 0x46303A, 1.15F, 0x4A3440, 22, 112, 0x120A18, 0x3A2438, 0x9A5668, 0, 9, 180, 0),
            Ambiente.PALACIO, new Luz(0xA8939C, 0x5C4048, 1.3F, 0x2C1A22, 20, 100, 0x120A18, 0x3A2438, 0x9A5668, 0, 9, 180, 0)));
    static {
        LUCES.put(Ambiente.GRASA, new Luz(0xB49C6C, 0x443826, 1.15F, 0x6A5836, 16, 104, 0x2A2214, 0x54452A, 0xA08048, 0, 12, 0, 0));
        LUCES.put(Ambiente.COMILONA, new Luz(0xA88C62, 0x7C6450, 1.4F, 0x33201A, 22, 108, 0x140A08, 0x331A14, 0xB4683A, 0, 6, 0, 0));
        LUCES.put(Ambiente.BILIS, new Luz(0x9A9A5C, 0x6A6E46, 1.3F, 0x2C3214, 14, 96, 0x101406, 0x20260C, 0x6A7A22, 0, 6, 0, 0));
        LUCES.put(Ambiente.TRIPAS, new Luz(0x9A6A5C, 0x74504A, 1.35F, 0x32120F, 14, 92, 0x140506, 0x260C0C, 0x7A2E22, 0, 6, 0, 0));
        LUCES.put(Ambiente.ORO, new Luz(0xB08A5C, 0x4A3C3E, 1.25F, 0x3A2A20, 26, 116, 0x08060C, 0x241824, 0xD08A30, 0, 4, 0, 0));
        LUCES.put(Ambiente.MINA, new Luz(0x7C6C70, 0x64545A, 1.6F, 0x1E1512, 16, 100, 0x080506, 0x130D0D, 0x3A2410, 0, 4, 0, 0));
        LUCES.put(Ambiente.EMPENOS, new Luz(0x947A60, 0x766452, 1.5F, 0x1A1210, 22, 104, 0x080506, 0x140D0A, 0x3A2410, 0, 4, 0, 0));
        LUCES.put(Ambiente.CECA, new Luz(0xA0704E, 0x7C6054, 1.6F, 0x2A140C, 18, 100, 0x0A0504, 0x1C0D08, 0x6A3010, 0, 4, 0, 0));
        LUCES.put(Ambiente.PANTANO, new Luz(0xA2B0AA, 0x545F66, 1.4F, 0x2C393C, 18, 100, 0x070B0F, 0x1B2A30, 0x4C2A26, 0, 2, 0, 0));
        LUCES.put(Ambiente.SENTINA, new Luz(0x8A7A74, 0x6A5C5A, 1.4F, 0x1C1214, 14, 88, 0x080405, 0x180C0E, 0x5A2420, 0, 4, 0, 0));
        LUCES.put(Ambiente.HUNDIDO, new Luz(0x68A69C, 0x3E6266, 1.45F, 0x12363A, 10, 82, 0x3E9088, 0x1A5054, 0x12363A, 0, 90, 0, 0));
        LUCES.put(Ambiente.HEREJIA, new Luz(0xB48276, 0x967A7C, 1.55F, 0x361A1C, 20, 108, 0x07040A, 0x26101A, 0xC2481E, 0, 2, 0, 0));
        LUCES.put(Ambiente.SANGRE, new Luz(0xC08A78, 0x7C5A5C, 1.5F, 0x54201E, 24, 116, 0x140608, 0x4A1A1A, 0xE0642C, 0, 5, 0, 0));
        LUCES.put(Ambiente.BOSQUE, new Luz(0x8C9A8C, 0x5E6660, 1.45F, 0x28302C, 14, 88, 0x0A0E0E, 0x26302C, 0x6A5A48, 0, 6, 0, 0));
        LUCES.put(Ambiente.REMANSO, new Luz(0xC4C8C0, 0x6E7470, 1.05F, 0xA4ACA6, 14, 84, 0x7E8C94, 0xA0AAA8, 0xF0E0C8, 0, 10, 0, 0));
        LUCES.put(Ambiente.TALA, new Luz(0xC09468, 0x7C6654, 1.5F, 0x4A3220, 22, 112, 0x120C0A, 0x3E281A, 0xD07A30, 0, 5, 0, 0));
        LUCES.put(Ambiente.YERMO, new Luz(0x8A94AC, 0x545C70, 1.4F, 0x1E2432, 24, 120, 0x05070E, 0x161C2C, 0x8CA0C0, -1, 13, 0, 0));
        LUCES.put(Ambiente.BATALLA, new Luz(0xF0E0C0, 0x7C7470, 1.1F, 0xBCAE92, 26, 120, 0x5C7C98, 0xA0AEAC, 0xFFE0A0, 1, 20, 40, 0));
        LUCES.put(Ambiente.RETIRADA, new Luz(0xC8805C, 0x6C5252, 1.35F, 0x6E3A28, 18, 108, 0x1E1826, 0x6A3430, 0xFF7830, 1, 7, 0, 0));
        LUCES.put(Ambiente.COMEDIA, new Luz(0xFFF4DC, 0x6A6668, 0.9F, 0xBFDCEC, 40, 126, 0x3C86CC, 0x8EC2E8, 0xFFF0B8, 1, 52, 205, 0));
        LUCES.put(Ambiente.TRAMOYA, new Luz(0x948478, 0x6E625E, 1.55F, 0x1A1418, 18, 100, 0x060408, 0x120C10, 0x3C2A1C, 0, 5, 0, 0));
        LUCES.put(Ambiente.FUNCION, new Luz(0xBC9478, 0x806460, 1.55F, 0x2E1418, 22, 108, 0x0A0508, 0x260E14, 0xA04A28, 0, 6, 0, 0));
        LUCES.put(Ambiente.NOCTURNO, new Luz(0x8C98B8, 0x5C6480, 1.5F, 0x10162C, 22, 112, 0x060A1C, 0x101A38, 0x2C3C68, 0, 20, 0, 0));
        LUCES.put(Ambiente.HOGAR, new Luz(0xC8A078, 0x84705C, 1.55F, 0x2A1A10, 22, 108, 0x0A0604, 0x1C1008, 0xA0602C, 0, 6, 0, 0));
        LUCES.put(Ambiente.CIMIENTOS, new Luz(0x9C8890, 0x6A6070, 1.6F, 0x1C1220, 18, 96, 0x060409, 0x140C18, 0x583048, 0, 5, 0, 0));
        LUCES.put(Ambiente.GALA, new Luz(0xD0A47C, 0x8A6A5E, 1.6F, 0x34161A, 28, 124, 0x0C0508, 0x2C1014, 0xC0702C, 0, 6, 0, 0));
        LUCES.put(Ambiente.SILENCIO, new Luz(0x7C90AC, 0x4E5C72, 1.4F, 0x0A111C, 26, 124, 0x020408, 0x080E18, 0x22364C, 0, 3, 0, 0));
        LUCES.put(Ambiente.HIELO, new Luz(0x86B4C8, 0x5C8094, 1.35F, 0x102C3A, 24, 116, 0x04101A, 0x0E2836, 0x2E6E82, 0, 4, 0, 0));
        LUCES.put(Ambiente.VENTISCA, new Luz(0xA8B6C6, 0x66727F, 1.4F, 0x5C6878, 12, 84, 0x1C2430, 0x465262, 0x76869A, 0, 5, 0, 0));
        LUCES.put(Ambiente.VIGILIA, new Luz(0x74809C, 0x4C5468, 1.65F, 0x0C1018, 22, 104, 0x020307, 0x0A0D16, 0x3A2C28, 0, 3, 0, 0));
        LUCES.put(Ambiente.FONDO, new Luz(0x8298B0, 0x586A80, 1.5F, 0x0C1620, 30, 124, 0x020305, 0x0A121C, 0x2A3C50, 0, 4, 0, 0));
        LUCES.put(Ambiente.APAGADO, new Luz(0x566684, 0x3E4A60, 1.15F, 0x05080E, 12, 70, 0x010203, 0x04070C, 0x18222E, 0, 4, 0, 0));
        LUCES.put(Ambiente.CERERIA, new Luz(0xA88C64, 0x78664E, 1.45F, 0x2A2014, 18, 96, 0x0A0705, 0x1C140C, 0x8A6A30, 0, 4, 0, 0));
        LUCES.put(Ambiente.CRIPTA, new Luz(0x6C7688, 0x545C6C, 1.5F, 0x12151E, 14, 84, 0x040508, 0x0A0D14, 0x26303E, 0, 4, 0, 0));
        LUCES.put(Ambiente.CENIZA, new Luz(0xB09A92, 0x86787A, 1.5F, 0x3A2C2A, 24, 116, 0x0C090B, 0x2C1E1E, 0xE0662A, 0, 3, 0, 0));
        LUCES.put(Ambiente.TESORO, new Luz(0xB08C54, 0x7C6644, 1.5F, 0x2E2010, 30, 120, 0x0A0704, 0x1E1408, 0x8A5C18, 0, 4, 0, 0));
    }
    /** Entre los de un mismo círculo se pasa poco a poco, en estos ticks. */
    private static final int PASO = 60;
    private static Luz desde, mezclada;
    private static int pasando;
    private static final int LADOS = 24;
    /** Altura de cada franja del cielo, y cuánto tiene ya de cada color: del horizonte al medio y del medio a lo alto. */
    private static final float[] FRANJAS = {-24, 0, 7, 24, 52, 90}, MEZCLA = {0, 0, 0.35F, 1, 1.6F, 2};
    private static Ambiente actual = Ambiente.HONDO;

    Cielo() { super(Float.NaN, true, SkyType.NONE, false, false); }

    static void registrar() {
        Paquetes.alRecibirCielo = p -> {
            boolean antes = actual == Ambiente.HONDO;
            Ambiente nuevo = Ambiente.de(p.ambiente());
            boolean suave = nuevo != actual && nuevo.ordinal() >= Ambiente.SIMA.ordinal() && actual.ordinal() >= Ambiente.SIMA.ordinal();
            desde = suave ? luz() : null;
            mezclada = desde;
            pasando = 0;
            actual = nuevo;
            // en los abismos las caras de los bloques se sombrean de otra manera
            if (antes != (actual == Ambiente.HONDO)) Minecraft.getInstance().levelRenderer.allChanged();
            if (callado()) Minecraft.getInstance().getMusicManager().stopPlaying();
        };
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            actual = Ambiente.HONDO;
            desde = mezclada = null;
        });
        bus.addListener((ClientTickEvent.Post e) -> {
            if (actual == Ambiente.GRASA && activo() && !Minecraft.getInstance().isPaused()) gotas();
            if ((actual == Ambiente.REMANSO || actual == Ambiente.TALA || actual == Ambiente.BATALLA || actual == Ambiente.RETIRADA) && activo() && !Minecraft.getInstance().isPaused()) posan(actual != Ambiente.REMANSO);
            if (actual == Ambiente.VENTISCA && activo() && !Minecraft.getInstance().isPaused()) copos();
            if (desde == null) return;
            if (++pasando >= PASO) desde = mezclada = null;
            else mezclada = entre(desde, LUCES.get(actual), pasando / (float) PASO);
        });
        bus.addListener((ViewportEvent.ComputeFogColor e) -> {
            if (!activo()) return;
            int c = luz().niebla;
            e.setRed((c >> 16 & 255) / 255F);
            e.setGreen((c >> 8 & 255) / 255F);
            e.setBlue((c & 255) / 255F);
        });
        bus.addListener((ViewportEvent.RenderFog e) -> {
            if (!activo() || e.getMode() == FogRenderer.FogMode.FOG_SKY) return;
            float lejos = Math.min(luz().lejos, Minecraft.getInstance().gameRenderer.getRenderDistance());
            e.setNearPlaneDistance(Math.min(luz().cerca, lejos * 0.5F));
            e.setFarPlaneDistance(lejos);
            e.setCanceled(true);
        });
        bus.addListener((SelectMusicEvent e) -> { if (activo() && callado()) e.setMusic(null); });
    }

    static Ambiente actual() { return actual; }

    private static boolean callado() { return actual == Ambiente.NOCHE || actual == Ambiente.ALBA || actual.ordinal() >= Ambiente.SIMA.ordinal(); }

    private static boolean activo() {
        ClientLevel m = Minecraft.getInstance().level;
        return actual != Ambiente.HONDO && m != null && Partida.es(m);
    }

    private static Luz luz() { return mezclada != null ? mezclada : LUCES.get(actual); }

    private static Luz entre(Luz a, Luz b, float k) {
        return new Luz(mezcla(a.sol, b.sol, k), mezcla(a.sombra, b.sombra, k), Mth.lerp(k, a.fuego, b.fuego), mezcla(a.niebla, b.niebla, k), Mth.lerp(k, a.cerca, b.cerca), Mth.lerp(k, a.lejos, b.lejos),
                mezcla(a.cenit, b.cenit, k), mezcla(a.medio, b.medio, k), mezcla(a.resplandor, b.resplandor, k), b.astro, b.altura, b.lado, b.estrellas);
    }

    @Override public Vec3 getBrightnessDependentFogColor(Vec3 color, float brillo) { return color; }
    @Override public boolean isFoggyAt(int x, int z) { return actual == Ambiente.HONDO; }
    @Override public boolean constantAmbientLight() { return actual == Ambiente.HONDO; }

    // --- Luz ------------------------------------------------------------------------------------

    @Override
    public void adjustLightmapColors(ClientLevel mundo, float parcial, float oscuro, float temblor, float cielo, int bloque, int alto, Vector3f color) {
        if (actual == Ambiente.HONDO) {
            // allí abajo no hay cielo, aunque nada lo tape
            float b = LightTexture.getBrightness(mundo.dimensionType(), bloque) * temblor;
            float base = LightTexture.getBrightness(mundo.dimensionType(), 0) * (oscuro * 0.95F + 0.05F);
            color.set(b, b * ((b * 0.6F + 0.4F) * 0.6F + 0.4F), b * (b * b * 0.6F + 0.4F))
                    .add(Mth.lerp(0.35F, oscuro, 1) * base, Mth.lerp(0.35F, oscuro, 1) * base, base).lerp(new Vector3f(0.75F), 0.04F);
            return;
        }
        Luz l = luz();
        float raso = (float) Math.pow(alto / 15F, 1.5), x = bloque / 15F, b = x / (4 - 3 * x) * (temblor / 1.5F) * l.fuego * (1 - 0.6F * raso * claridad(l.sol));
        color.set(canal(l, 16, raso) + b, canal(l, 8, raso) + b * (0.52F + 0.3F * b), canal(l, 0, raso) + b * (0.2F + 0.3F * b * b));
    }

    private static float claridad(int c) { return ((c >> 16 & 255) + (c >> 8 & 255) + (c & 255)) / 765F; }

    private static float canal(Luz l, int d, float raso) { return Mth.lerp(raso, (l.sombra >> d & 255) / 255F, (l.sol >> d & 255) / 255F); }

    // --- Cielo -----------------------------------------------------------------------------------

    @Override
    public boolean renderSky(ClientLevel mundo, int ticks, float parcial, Matrix4f vista, Camera camara, Matrix4f proyeccion, boolean niebla, Runnable ponerNiebla) {
        if (actual == Ambiente.HONDO) return false;
        Luz l = luz();
        PoseStack pose = new PoseStack();
        pose.mulPose(vista);
        Matrix4f m = pose.last().pose();
        FogRenderer.setupNoFog();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableCull();
        BufferBuilder t = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Vector3f astro = direccion(l.altura, l.lado);
        for (int f = 0; f < FRANJAS.length - 1; f++) for (int i = 0; i < LADOS; i++) {
            punto(t, m, l, astro, f, i);
            punto(t, m, l, astro, f, i + 1);
            punto(t, m, l, astro, f + 1, i + 1);
            punto(t, m, l, astro, f + 1, i);
        }
        BufferUploader.drawWithShader(t.buildOrThrow());
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        if (actual == Ambiente.HURACAN || actual == Ambiente.PALACIO) tormenta(m, ticks + parcial);
        if (actual == Ambiente.GRASA || actual == Ambiente.COMILONA) nubarrones(m, ticks + parcial);
        if (actual == Ambiente.PANTANO) borrasca(m, ticks + parcial);
        if (actual == Ambiente.HUNDIDO) superficie(m, ticks + parcial);
        if (actual == Ambiente.HEREJIA || actual == Ambiente.CENIZA) boveda(m, ticks + parcial);
        if (actual == Ambiente.ORO) ciudad(m, ticks + parcial);
        if (actual == Ambiente.SANGRE) humareda(m, ticks + parcial);
        if (actual == Ambiente.BOSQUE) ramaje(m, ticks + parcial);
        if (actual == Ambiente.SILENCIO) alas(m, ticks + parcial);
        if (actual == Ambiente.COMEDIA) nubes(m, ticks + parcial);
        if (actual == Ambiente.TRAMOYA || actual == Ambiente.FUNCION || actual == Ambiente.CIMIENTOS) sogas(m, ticks + parcial);
        if (l.estrellas > 0 || l.astro != 0) {
            t = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            Random azar = new Random(9);
            for (int i = 0; i < l.estrellas; i++) {
                float alto = 12 + azar.nextFloat() * 74, giro = azar.nextFloat() * 360, talla = 0.16F + azar.nextFloat() * 0.26F;
                float late = 0.55F + 0.45F * Mth.sin((ticks + parcial) * 0.05F + i * 2.1F);
                mancha(t, m, direccion(alto, giro), talla, (int) (150 * late) << 24 | 0xDCE6FF);
            }
            if (l.astro != 0) {
                int c = l.astro > 0 ? 0xFFE9B8 : 0xC8D4EC;
                for (int i = 4; i > 0; i--) mancha(t, m, astro, (l.astro > 0 ? 4 : 2.4F) + i * i * (l.astro > 0 ? 1.3F : 0.8F), 0x16000000 | c);
                mancha(t, m, astro, l.astro > 0 ? 4.4F : 3, 0xF0000000 | c);
            }
            BufferUploader.drawWithShader(t.buildOrThrow());
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        ponerNiebla.run();
        return true;
    }

    /** Jirones que giran alrededor, más deprisa cuanto más bajos, con cascotes dentro, y de vez en cuando un relámpago. */
    private static void tormenta(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(31);
        // el relámpago: cada tanto, dos fogonazos seguidos
        float ciclo = t % 230, luz = ciclo < 4 ? 1 - ciclo / 4 : ciclo > 7 && ciclo < 13 ? (13 - ciclo) / 6 : 0;
        float donde = (int) (t / 230) * 97 % 360;
        for (int i = 0; i < 90; i++) {
            float alto = -6 + azar.nextFloat() * azar.nextFloat() * 70, largo = 18 + azar.nextFloat() * 40, grueso = 0.6F + azar.nextFloat() * 3.4F;
            float giro = azar.nextFloat() * 360 + t * (0.5F - alto / 190) * (0.6F + azar.nextFloat() * 0.6F);
            float cerca = luz * Math.max(0, Mth.cos((giro - donde) * Mth.DEG_TO_RAD));
            int color = mezcla(azar.nextBoolean() ? 0x6E4258 : 0x8A5A70, 0xE8DCFF, cerca), alfa = 26 + azar.nextInt(30) + (int) (cerca * 90);
            for (int k = 0; k < 6; k++) {
                float a = giro + largo * k / 6, z = giro + largo * (k + 1) / 6;
                // se afina por las puntas y sube un poco al girar
                float ga = grueso * Mth.sin((float) Math.PI * k / 6), gz = grueso * Mth.sin((float) Math.PI * (k + 1) / 6);
                vertice(b, m, alto + k * 0.5F - ga, a, alfa << 24 | color);
                vertice(b, m, alto + (k + 1) * 0.5F - gz, z, alfa << 24 | color);
                vertice(b, m, alto + (k + 1) * 0.5F + gz, z, alfa << 24 | color);
                vertice(b, m, alto + k * 0.5F + ga, a, alfa << 24 | color);
            }
        }
        for (int i = 0; i < 70; i++) {
            float alto = azar.nextFloat() * 40 - 4, giro = azar.nextFloat() * 360 + t * (0.7F + azar.nextFloat() * 0.8F);
            mancha(b, m, direccion(alto + Mth.sin(t * 0.03F + i) * 2, giro % 360), 0.25F + azar.nextFloat() * 0.5F, 0x50000000 | 0xD8A8B0);
        }
        if (luz > 0) for (int i = 4; i > 0; i--) mancha(b, m, direccion(18, donde), i * i * 1.6F, (int) (luz * 34) << 24 | 0xD0C4FF);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Goterones de grasa alrededor de quien mira, solo donde no hay techo. */
    private static void gotas() {
        Minecraft mc = Minecraft.getInstance();
        Vec3 p = mc.gameRenderer.getMainCamera().getPosition();
        int cuantas = switch (mc.options.particles().get()) { case ALL -> 9; case DECREASED -> 4; case MINIMAL -> 1; };
        var azar = mc.level.random;
        for (int i = 0; i < cuantas; i++) {
            double x = p.x + (azar.nextDouble() - 0.5) * 30, z = p.z + (azar.nextDouble() - 0.5) * 30, y = p.y + 5 + azar.nextDouble() * 7;
            if (mc.level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) > y) continue;
            var g = mc.particleEngine.createParticle(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, x, y, z, 0, 0, 0);
            if (g == null) continue;
            float k = 0.8F + azar.nextFloat() * 0.2F;
            g.setColor(0.86F * k, 0.68F * k, 0.3F * k);
            g.scale(1.2F + azar.nextFloat() * 0.9F);
        }
    }

    /** Pétalos blancos que caen sin viento, o serrín que no acaba de posarse. */
    private static void posan(boolean serrin) {
        Minecraft mc = Minecraft.getInstance();
        Vec3 p = mc.gameRenderer.getMainCamera().getPosition();
        int uno = switch (mc.options.particles().get()) { case ALL -> 2; case DECREASED -> 5; case MINIMAL -> 14; };
        var azar = mc.level.random;
        if (azar.nextInt(uno) != 0) return;
        double x = p.x + (azar.nextDouble() - 0.5) * 34, z = p.z + (azar.nextDouble() - 0.5) * 34, y = p.y + 2 + azar.nextDouble() * 7;
        // el mod las cambia por las suyas
        mc.particleEngine.createParticle(serrin ? net.minecraft.core.particles.ParticleTypes.WHITE_ASH : net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, x, y, z, 0, 0, 0);
    }

    /** Copos que cruzan de lado. */
    private static void copos() {
        Minecraft mc = Minecraft.getInstance();
        Vec3 p = mc.gameRenderer.getMainCamera().getPosition();
        int cuantos = switch (mc.options.particles().get()) { case ALL -> 4; case DECREASED -> 2; case MINIMAL -> 1; };
        var azar = mc.level.random;
        for (int i = 0; i < cuantos; i++) {
            double x = p.x + 6 + (azar.nextDouble() - 0.5) * 30, z = p.z + (azar.nextDouble() - 0.5) * 30, y = p.y + azar.nextDouble() * 7;
            mc.particleEngine.createParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, x, y, z, -0.16 - azar.nextDouble() * 0.1, -0.03, 0.02);
        }
    }

    /** Muy lejos, siempre del mismo lado: algo inmenso que apenas se distingue de la noche y que respira. */
    private static void alas(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float late = 0.75F + 0.25F * Mth.sin(t * 0.012F);
        for (int i = 5; i > 0; i--) mancha(b, m, direccion(5, 0), i * 7, (int) (7 * late) << 24 | 0x3E6A88);
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k < 3; k++) {
            float abre = 14 + k * 13 + Mth.sin(t * 0.012F + k) * 1.2F, alto = 30 - k * 9;
            for (int i = 0; i < 9; i++) {
                float a = i / 9F, z = (i + 1) / 9F;
                int c = (int) ((20 - i) * late) << 24 | 0x5C86A4;
                // el hueso sube y se abre; de él cuelga lo que queda de cada ala, a jirones
                float sa = Mth.sin(a * 2.3F) * alto, sz = Mth.sin(z * 2.3F) * alto, cae = (3 + i % 3 * 2.4F) * (1 - a * 0.5F);
                vertice(b, m, sa, l * (3 + a * abre), c);
                vertice(b, m, sz, l * (3 + z * abre), c);
                vertice(b, m, sz - cae, l * (3 + z * abre), 0x5C86A4);
                vertice(b, m, sa - cae, l * (3 + a * abre), 0x5C86A4);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Panzas de nube, bajas y pesadas, que pasan despacio por encima. */
    private static void nubarrones(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(17);
        for (int i = 0; i < 60; i++) {
            float alto = 14 + azar.nextFloat() * 66, giro = azar.nextFloat() * 360 + t * 0.02F * (0.5F + azar.nextFloat()), talla = 7 + azar.nextFloat() * 13;
            int color = azar.nextBoolean() ? 0x7A6034 : 0x5E3A2C;
            for (int k = 3; k > 0; k--) mancha(b, m, direccion(Math.min(84, alto + Mth.sin(t * 0.01F + i) * 1.5F), giro % 360), talla * k / 3, 9 << 24 | color);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Nubes negras muy bajas y rayos que caen lejos sin que llegue a llover nunca. */
    private static void borrasca(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int vez = (int) (t / 170);
        float ciclo = t % 170, luz = ciclo < 5 ? 1 - ciclo / 5 : ciclo > 8 && ciclo < 16 ? (16 - ciclo) / 8 : 0, donde = vez * 137 % 360;
        Random azar = new Random(71);
        for (int i = 0; i < 64; i++) {
            float alto = 10 + azar.nextFloat() * 66, giro = azar.nextFloat() * 360 + t * 0.03F * (0.4F + azar.nextFloat()), talla = 7 + azar.nextFloat() * 14;
            float cerca = luz * Math.max(0, Mth.cos((giro - donde) * Mth.DEG_TO_RAD));
            int color = mezcla(azar.nextInt(4) == 0 ? 0x6A2C26 : 0x35505A, 0xC8E0E8, cerca);
            for (int k = 3; k > 0; k--) mancha(b, m, direccion(Math.min(84, alto), giro % 360), talla * k / 3, 8 + (int) (cerca * 26) << 24 | color);
        }
        if (luz > 0) {
            // el rayo: quiebros hacia abajo, y alguna rama
            Random r = new Random(vez * 31L + 7);
            for (int rama = 0; rama < 3; rama++) {
                float alto = 40 - rama * 11, giro = donde + (rama == 0 ? 0 : r.nextFloat() * 8 - 4);
                while (alto > (rama == 0 ? -4 : 6)) {
                    float baja = alto - 2 - r.nextFloat() * 3, gira = giro + r.nextFloat() * 5 - 2.5F, g = (rama == 0 ? 0.34F : 0.16F) * (0.4F + luz);
                    int c = (int) (230 * luz) << 24 | 0xDDF0FF;
                    vertice(b, m, alto, giro - g, c);
                    vertice(b, m, alto, giro + g, c);
                    vertice(b, m, baja, gira + g, c);
                    vertice(b, m, baja, gira - g, c);
                    alto = baja;
                    giro = gira;
                }
            }
            for (int i = 3; i > 0; i--) mancha(b, m, direccion(12, donde), i * i * 2.4F, (int) (luz * 26) << 24 | 0xB8D8E8);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** La superficie vista desde abajo: una claridad que se mueve, y los rayos de luz que bajan de ella. */
    private static void superficie(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(83);
        for (int i = 0; i < 46; i++) {
            float alto = 46 + azar.nextFloat() * 40, giro = azar.nextFloat() * 360, late = 0.5F + 0.5F * Mth.sin(t * 0.03F * (0.6F + azar.nextFloat()) + i * 1.9F);
            mancha(b, m, direccion(alto + 2 * Mth.sin(t * 0.013F + i), giro), 2 + azar.nextFloat() * 6, (int) (7 + 24 * late) << 24 | 0x9CE8D8);
        }
        for (int i = 0; i < 9; i++) {
            float giro = i * 40 + 6 * Mth.sin(t * 0.004F + i * 2), g = 2 + i % 3 * 1.6F;
            int alfa = (int) (16 + 10 * Mth.sin(t * 0.02F + i * 1.3F)), arriba = alfa << 24 | 0x8AD8CC, abajo = 0x8AD8CC;
            vertice(b, m, 60, giro - g * 0.6F, arriba);
            vertice(b, m, 60, giro + g * 0.6F, arriba);
            vertice(b, m, 2, giro + 8 + g, abajo);
            vertice(b, m, 2, giro + 8 - g, abajo);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Una ciudad que sube por la bóveda, de la que solo se ven las ventanas, y el resplandor de abajo. */
    private static void ciudad(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(53);
        for (int torre = 0; torre < 34; torre++) {
            float giro = azar.nextFloat() * 360, ancho = 2 + azar.nextFloat() * 4, cima = 8 + azar.nextFloat() * azar.nextFloat() * 50;
            for (int i = 0; i < 9; i++) {
                float late = 0.6F + 0.4F * Mth.sin(t * 0.012F + torre * 3 + i * 1.7F);
                mancha(b, m, direccion(1 + azar.nextFloat() * cima, giro + (azar.nextInt(3) - 1) * ancho * 0.5F), 0.22F + azar.nextFloat() * 0.2F, (int) (130 * late) << 24 | (azar.nextInt(5) == 0 ? 0xFFE6A0 : 0xE09A3C));
            }
        }
        for (int i = 0; i < 12; i++) mancha(b, m, direccion(-8, i * 30), 22, 0x0EC07820);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Columnas de humo de una batalla que no se acaba, con el resplandor debajo y, a ratos, una lluvia de flechas encendidas. */
    private static void humareda(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(71);
        for (int i = 0; i < 13; i++) {
            float giro = i * 27.7F + azar.nextFloat() * 14, cima = 20 + azar.nextFloat() * 26, vence = 5 + azar.nextFloat() * 12;
            for (int k = 0; k < 15; k++) {
                float s = (k + t * 0.007F * (1 + i % 3 * 0.3F)) % 15 / 15, alto = -2 + cima * s, borra = Mth.sin(s * Mth.PI);
                mancha(b, m, direccion(alto, giro + vence * s * s + (k * 7 % 5 - 2) * (0.5F + 1.6F * s)), 1.2F + 4.5F * s, (int) (13 * borra) << 24 | (s < 0.3F ? 0xD0582A : 0x8A4A44));
            }
            float late = 0.7F + 0.3F * Mth.sin(t * 0.07F + i * 1.9F);
            mancha(b, m, direccion(-1, giro), 5, (int) (44 * late) << 24 | 0xF07830);
        }
        // una andanada que sube, dobla y cae
        float vuelo = t % 260 / 110;
        if (vuelo < 1) for (int i = 0; i < 26; i++) {
            float s = Mth.clamp(vuelo * 1.25F - azar.nextFloat() * 0.25F, 0, 1);
            if (s > 0 && s < 1) mancha(b, m, direccion(2 + Mth.sin(s * Mth.PI) * (16 + i % 5), 150 + (int) (t / 260) % 4 * 85 + 40 * s + i % 9 * 1.4F), 0.24F, 0xC0FFB050);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Ramas sin hojas que se cruzan por encima, con un resplandor enfermo detrás. */
    private static void ramaje(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(73);
        for (int i = 0; i < 34; i++) {
            float giro = i * 10.6F + azar.nextFloat() * 6, alto = -4, ancho = 0.9F + azar.nextFloat() * 1.1F, tuerce = (azar.nextFloat() - 0.5F) * 9;
            for (int k = 0; k < 9; k++) {
                float sube = alto + 7.5F, otro = giro + tuerce + (azar.nextFloat() - 0.5F) * 9 + 0.25F * Mth.sin(t * 0.02F + i + k);
                float ga = ancho / Math.max(0.2F, Mth.cos(alto * Mth.DEG_TO_RAD)), gz = ancho * 0.84F / Math.max(0.2F, Mth.cos(sube * Mth.DEG_TO_RAD));
                int c = 58 - k * 4 << 24 | 0x6C7A6A;
                vertice(b, m, alto, giro - ga, c);
                vertice(b, m, alto, giro + ga, c);
                vertice(b, m, sube, otro + gz, c);
                vertice(b, m, sube, otro - gz, c);
                alto = sube;
                giro = otro;
                ancho *= 0.84F;
            }
        }
        for (int i = 0; i < 12; i++) mancha(b, m, direccion(-6, i * 30), 22, 0x0E6A7A5C);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Nervios de una bóveda inmensa que se juntan en lo alto, y las hileras de fuegos que se pierden a lo lejos. */
    private static void boveda(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 16; i++) {
            float giro = i * 22.5F + 11;
            for (int k = 0; k < 9; k++) {
                float a = k * 9.4F, z = a + 9.4F, ga = (1.7F - k * 0.05F) / Math.max(0.12F, Mth.cos(a * Mth.DEG_TO_RAD)), gz = (1.65F - k * 0.05F) / Math.max(0.12F, Mth.cos(z * Mth.DEG_TO_RAD));
                int abajo = 60 - k * 4 << 24 | 0x8A4634, arriba = 56 - k * 4 << 24 | 0x8A4634;
                vertice(b, m, a, giro - ga, abajo);
                vertice(b, m, a, giro + ga, abajo);
                vertice(b, m, z, giro + gz, arriba);
                vertice(b, m, z, giro - gz, arriba);
            }
        }
        Random azar = new Random(61);
        for (int i = 0; i < 150; i++) {
            float late = 0.6F + 0.4F * Mth.sin(t * 0.09F * (0.6F + azar.nextFloat()) + i * 1.7F), alto = -5 + azar.nextFloat() * azar.nextFloat() * 9;
            mancha(b, m, direccion(alto, azar.nextFloat() * 360), 0.25F + azar.nextFloat() * 0.45F, (int) (150 * late) << 24 | (azar.nextInt(4) == 0 ? 0xFFD27A : 0xF0702A));
        }
        for (int i = 0; i < 12; i++) mancha(b, m, direccion(-7, i * 30), 22, 0x10C04A1C);
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Nubes todas iguales y a la misma distancia, que pasan demasiado despacio. */
    private static void nubes(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 12; i++) {
            float giro = i * 30 + t * 0.006F, alto = 17 + i % 3 * 9;
            for (int k = 0; k < 7; k++) mancha(b, m, direccion(alto + (k % 2 == 0 ? 0 : 1.7F), giro + (k - 3) * 2.5F), 2.6F + 1.1F * Mth.sin(k * 0.52F), 0x34FFFFFF);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    /** Sogas que bajan de donde no se ve, vigas cruzadas y algún candil muy arriba. */
    private static void sogas(Matrix4f m, float t) {
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Random azar = new Random(81);
        for (int i = 0; i < 46; i++) {
            float giro = i * 7.8F + azar.nextFloat() * 5, baja = 8 + azar.nextFloat() * 30, ancho = 0.12F + azar.nextFloat() * 0.16F, mece = 0.5F * Mth.sin(t * 0.012F + i * 1.7F);
            int c = 0x30B08A5C;
            vertice(b, m, baja, giro - ancho + mece, c);
            vertice(b, m, baja, giro + ancho + mece, c);
            vertice(b, m, 74, giro + ancho * 3, 0x00B08A5C);
            vertice(b, m, 74, giro - ancho * 3, 0x00B08A5C);
            if (i % 3 == 0) mancha(b, m, direccion(baja - 0.8F, giro + mece), 0.9F, 0x2CB89468);
            if (i % 7 == 0) for (int k = 3; k > 0; k--) mancha(b, m, direccion(baja + 14, giro + 3), 0.3F + k * k * 0.5F, 0x1CFFB860);
        }
        for (int k = 0; k < 5; k++) for (int i = 0; i < 24; i++) {
            float alto = 38 + k * 9;
            vertice(b, m, alto, i * 15, 0x1C8A6A4C);
            vertice(b, m, alto, i * 15 + 15, 0x1C8A6A4C);
            vertice(b, m, alto + 0.9F, i * 15 + 15, 0x1C8A6A4C);
            vertice(b, m, alto + 0.9F, i * 15, 0x1C8A6A4C);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    private static void vertice(BufferBuilder b, Matrix4f m, float alto, float lado, int color) {
        Vector3f d = direccion(alto, lado);
        b.addVertex(m, d.x * 98, d.y * 98, d.z * 98).setColor(color);
    }

    private static Vector3f direccion(float alto, float lado) {
        float a = alto * Mth.DEG_TO_RAD, g = lado * Mth.DEG_TO_RAD;
        return new Vector3f(Mth.cos(a) * Mth.sin(g), Mth.sin(a), Mth.cos(a) * Mth.cos(g));
    }

    private static void punto(BufferBuilder t, Matrix4f m, Luz l, Vector3f astro, int f, int i) {
        Vector3f d = direccion(FRANJAS[f], i * 360F / LADOS);
        float k = MEZCLA[f], cerca = (float) Math.pow(Math.max(0, d.dot(astro)), 5) * (f == 0 ? 0.4F : 0.75F);
        int c = k <= 1 ? mezcla(l.niebla, l.medio, k) : mezcla(l.medio, l.cenit, k - 1);
        c = mezcla(c, l.resplandor, cerca);
        t.addVertex(m, d.x * 100, d.y * 100, d.z * 100).setColor(0xFF000000 | c);
    }

    private static void mancha(BufferBuilder t, Matrix4f m, Vector3f d, float talla, int color) {
        Vector3f lado = new Vector3f(d).cross(0, 1, 0).normalize(talla), alto = new Vector3f(lado).cross(d).normalize(talla);
        for (int i = 0; i < 4; i++) {
            float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1;
            t.addVertex(m, d.x * 99 + lado.x * a + alto.x * b, d.y * 99 + lado.y * a + alto.y * b, d.z * 99 + lado.z * a + alto.z * b).setColor(color);
        }
    }

    private static int mezcla(int a, int b, float k) {
        k = Mth.clamp(k, 0, 1);
        int r = 0;
        for (int d = 0; d <= 16; d += 8) r |= Math.round(Mth.lerp(k, a >> d & 255, b >> d & 255)) << d;
        return r;
    }
}
