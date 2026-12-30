package com.nueveabismos.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Piezas sueltas de los efectos: gotas, chispas, llamas, humo... Un número fijo que se reutiliza, sin crear objetos al pelear. */
final class Motas {
    /** Brilla, se estira con la velocidad, mancha el suelo al caer, se balancea, rebota y se queda, siempre de pie, y cambia de dibujo. */
    private static final int LUZ = 1, ESTIRA = 2, MANCHA = 4, VAIVEN = 8, REPOSA = 16, DE_PIE = 32, FASES = 64;

    enum Mota {
        SANGRE(Pincel.GOTA, 3, 24, 40, 0.10F, 0.07F, 0xB01612, 0x7A0C0A, 1, ESTIRA | MANCHA, 0.055F, 0.97F),
        NIEBLA(Pincel.HUMO, 4, 6, 11, 0.16F, 0.46F, 0xA01410, 0x4A0806, 0.55F, 0, 0, 0.82F),
        CHISPA(Pincel.CHISPA, 1, 6, 14, 0.10F, 0.03F, 0xFFF3C4, 0xFF7A1E, 1, LUZ | ESTIRA, 0.035F, 0.90F),
        ANIMA(Pincel.ANIMA, 4, 24, 42, 0.17F, 0.24F, 0xC8FFF0, 0x3FBFA6, 0.85F, LUZ | VAIVEN | DE_PIE | FASES, -0.0025F, 0.93F),
        LLAMA_ALMA(Pincel.LLAMA, 4, 9, 18, 0.17F, 0.05F, 0xA8FFE8, 0x1E8F86, 0.9F, LUZ | DE_PIE | FASES, -0.003F, 0.92F),
        LLAMA(Pincel.LLAMA, 4, 9, 18, 0.19F, 0.05F, 0xFFD890, 0xE0400E, 0.95F, LUZ | DE_PIE | FASES, -0.004F, 0.92F),
        BRASA(Pincel.BRASA, 1, 18, 38, 0.045F, 0.015F, 0xFFC060, 0xD03008, 1, LUZ | VAIVEN, -0.0015F, 0.95F),
        CENIZA(Pincel.CENIZA, 1, 28, 54, 0.05F, 0.03F, 0xA8A098, 0x5A5450, 0.9F, VAIVEN, 0.0015F, 0.94F),
        HUMO(Pincel.HUMO, 4, 22, 38, 0.22F, 0.70F, 0x4A4442, 0x1C1A1C, 0.5F, 0, -0.0025F, 0.90F),
        POLVO(Pincel.HUMO, 4, 12, 22, 0.16F, 0.50F, 0x8A8480, 0x5C5856, 0.45F, 0, 0.001F, 0.84F),
        ESQUIRLA(Pincel.ESQUIRLA, 3, 24, 44, 0.085F, 0.06F, 0xB4B2B8, 0x86848C, 1, REPOSA, 0.05F, 0.97F),
        HIELO(Pincel.ESQUIRLA, 3, 24, 44, 0.10F, 0.06F, 0xE6F6FF, 0x7CB2D2, 1, REPOSA, 0.05F, 0.97F),
        RAIZ(Pincel.RAIZ, 1, 18, 32, 0.13F, 0.08F, 0xD0C09A, 0x8A7A58, 1, REPOSA, 0.04F, 0.95F),
        ORO(Pincel.GLINT, 1, 14, 28, 0.13F, 0.03F, 0xFFF0B8, 0xE8A83A, 1, LUZ, -0.001F, 0.93F),
        CURA(Pincel.CRUZ, 1, 20, 32, 0.075F, 0.05F, 0xFFF2C0, 0xD8B050, 0.9F, LUZ | DE_PIE, -0.002F, 0.93F),
        SOMBRA(Pincel.HUMO, 4, 16, 28, 0.24F, 0.42F, 0x3A0A0A, 0x080204, 0.6F, 0, -0.002F, 0.94F),
        ALIENTO(Pincel.HUMO, 4, 20, 34, 0.05F, 0.26F, 0xE8EEF2, 0xC8D2D8, 0.34F, 0, -0.0012F, 0.90F),
        LLUVIA(Pincel.CHISPA, 1, 9, 11, 0.05F, 0.05F, 0xB8CCE0, 0x8CA4BC, 0.42F, LUZ | ESTIRA, 0, 1),
        /** Rayas largas y finas que cruzan el plano. */
        VIENTO(Pincel.CHISPA, 1, 14, 20, 0.045F, 0.03F, 0xF0E4EA, 0xC8B4C0, 0.5F, LUZ | ESTIRA, 0, 1),
        MANO(Pincel.MANO, 1, 15, 24, 0.42F, 0.42F, 0xC07870, 0x501818, 1, DE_PIE, 0, 1),
        /** Lo que sale de un estómago. */
        BILIS(Pincel.HUMO, 4, 18, 32, 0.13F, 0.30F, 0xD8D45C, 0x70742A, 0.85F, 0, 0.022F, 0.95F),
        /** Rebota y se queda un rato en el suelo. */
        MONEDA(Pincel.ESQUIRLA, 3, 26, 46, 0.09F, 0.07F, 0xFFD870, 0xB07A28, 1, REPOSA, 0.045F, 0.97F),
        AGUA(Pincel.GOTA, 3, 16, 30, 0.085F, 0.055F, 0xA4BEBC, 0x46605E, 0.85F, ESTIRA, 0.055F, 0.97F),
        PETALO(Pincel.CENIZA, 1, 60, 110, 0.075F, 0.065F, 0xFFF4F2, 0xE8C8CC, 0.95F, VAIVEN, 0.0016F, 0.95F),
        /** Nieve que cruza de lado. */
        COPO(Pincel.BRASA, 1, 34, 60, 0.05F, 0.04F, 0xF4FAFF, 0xC8D8E6, 0.8F, LUZ | VAIVEN, 0.0008F, 0.99F);

        final int dibujo, variantes, vida, vidaMas, color0, color1, rasgos;
        final float t0, t1, alfa, gravedad, roce;

        Mota(int dibujo, int variantes, int vida, int vidaHasta, float t0, float t1, int color0, int color1, float alfa, int rasgos, float gravedad, float roce) {
            this.dibujo = dibujo;
            this.variantes = variantes;
            this.vida = vida;
            vidaMas = vidaHasta - vida + 1;
            this.t0 = t0;
            this.t1 = t1;
            this.color0 = color0;
            this.color1 = color1;
            this.alfa = alfa;
            this.rasgos = rasgos;
            this.gravedad = gravedad;
            this.roce = roce;
        }

        boolean es(int rasgo) { return (rasgos & rasgo) != 0; }
    }

    static final int TOPE = 1100;
    private static final Mota[] CLASE = new Mota[TOPE];
    private static final double[] X = new double[TOPE], Y = new double[TOPE], Z = new double[TOPE], PX = new double[TOPE], PY = new double[TOPE], PZ = new double[TOPE];
    private static final float[] VX = new float[TOPE], VY = new float[TOPE], VZ = new float[TOPE], ESCALA = new float[TOPE], GIRO = new float[TOPE], RUEDA = new float[TOPE], CLARO = new float[TOPE];
    private static final int[] EDAD = new int[TOPE], VIDA = new int[TOPE], SEMILLA = new int[TOPE];
    private static int cuantas;
    static final RandomSource AZAR = RandomSource.create();
    private static final BlockPos.MutableBlockPos SITIO = new BlockPos.MutableBlockPos();

    private Motas() {}

    static int cuantas() { return cuantas; }

    static void limpiar() { cuantas = 0; }

    static void soltar(ClientLevel mundo, Mota m, double x, double y, double z, double vx, double vy, double vz, float escala) {
        if (cuantas >= TOPE) return;
        int i = cuantas++;
        CLASE[i] = m;
        X[i] = PX[i] = x;
        Y[i] = PY[i] = y;
        Z[i] = PZ[i] = z;
        VX[i] = (float) vx;
        VY[i] = (float) vy;
        VZ[i] = (float) vz;
        ESCALA[i] = escala * (0.75F + 0.5F * AZAR.nextFloat());
        GIRO[i] = m.es(DE_PIE) ? 0 : AZAR.nextFloat() * Mth.TWO_PI;
        RUEDA[i] = m.es(REPOSA) ? (AZAR.nextFloat() - 0.5F) * 0.9F : m.es(LUZ) ? 0 : (AZAR.nextFloat() - 0.5F) * 0.12F;
        CLARO[i] = m.es(LUZ) ? 1 : claridad(mundo, x, y, z);
        EDAD[i] = 0;
        VIDA[i] = m.vida + AZAR.nextInt(m.vidaMas);
        SEMILLA[i] = AZAR.nextInt(1024);
    }

    /** Luz del sitio, para que la sangre y el humo no brillen en la oscuridad. */
    static float claridad(ClientLevel mundo, double x, double y, double z) {
        SITIO.set(x, y, z);
        int luz = Math.max(mundo.getBrightness(LightLayer.BLOCK, SITIO), mundo.getBrightness(LightLayer.SKY, SITIO) - mundo.getSkyDarken());
        return 0.12F + 0.88F * LightTexture.getBrightness(mundo.dimensionType(), luz);
    }

    /** Altura del suelo bajo ese punto, o NaN si no hay en los bloques que se pide mirar. */
    static double suelo(ClientLevel mundo, double x, double y, double z, int hondo) {
        int alto = Mth.floor(y);
        for (int i = 0; i <= hondo; i++) {
            SITIO.set(Mth.floor(x), alto - i, Mth.floor(z));
            VoxelShape forma = mundo.getBlockState(SITIO).getCollisionShape(mundo, SITIO);
            if (forma.isEmpty()) continue;
            double cima = alto - i + forma.max(Direction.Axis.Y);
            if (cima <= y + 0.01) return cima;
        }
        return Double.NaN;
    }

    static void tick(ClientLevel mundo) {
        for (int i = 0; i < cuantas; i++) {
            if (++EDAD[i] >= VIDA[i]) {
                quitar(i--);
                continue;
            }
            Mota m = CLASE[i];
            PX[i] = X[i];
            PY[i] = Y[i];
            PZ[i] = Z[i];
            if (VX[i] == 0 && VY[i] == 0 && VZ[i] == 0 && m.es(REPOSA) && EDAD[i] > 3) {
                RUEDA[i] = 0;
                continue;
            }
            VX[i] *= m.roce;
            VZ[i] *= m.roce;
            VY[i] = VY[i] * m.roce - m.gravedad;
            X[i] += VX[i];
            Y[i] += VY[i];
            Z[i] += VZ[i];
            if (m.es(VAIVEN)) {
                X[i] += Mth.sin((EDAD[i] + SEMILLA[i]) * 0.23F) * 0.012;
                Z[i] += Mth.cos((EDAD[i] + SEMILLA[i]) * 0.19F) * 0.012;
            }
            GIRO[i] += RUEDA[i];
            if ((m.rasgos & (MANCHA | REPOSA)) != 0 && VY[i] < 0) caer(mundo, i, m);
        }
    }

    private static void caer(ClientLevel mundo, int i, Mota m) {
        SITIO.set(X[i], Y[i], Z[i]);
        var estado = mundo.getBlockState(SITIO);
        if (estado.isAir()) return;
        VoxelShape forma = estado.getCollisionShape(mundo, SITIO);
        if (forma.isEmpty()) return;
        double cima = SITIO.getY() + forma.max(Direction.Axis.Y);
        // si venía de más arriba ha dado en el suelo; si no, en una pared
        if (Y[i] > cima || PY[i] < cima - 0.05) {
            if (Y[i] <= cima) VX[i] = VZ[i] = 0;
            return;
        }
        if (m.es(MANCHA)) {
            Efectos.salpicar(X[i], cima, Z[i], ESCALA[i], CLARO[i]);
            EDAD[i] = VIDA[i];
            return;
        }
        Y[i] = cima + 0.03;
        boolean bota = VY[i] < -0.12F;
        VX[i] *= bota ? 0.5F : 0;
        VZ[i] *= bota ? 0.5F : 0;
        VY[i] *= bota ? -0.35F : 0;
    }

    /** La última ocupa su sitio. */
    private static void quitar(int i) {
        int u = --cuantas;
        CLASE[i] = CLASE[u];
        X[i] = X[u];
        Y[i] = Y[u];
        Z[i] = Z[u];
        PX[i] = PX[u];
        PY[i] = PY[u];
        PZ[i] = PZ[u];
        VX[i] = VX[u];
        VY[i] = VY[u];
        VZ[i] = VZ[u];
        ESCALA[i] = ESCALA[u];
        GIRO[i] = GIRO[u];
        RUEDA[i] = RUEDA[u];
        CLARO[i] = CLARO[u];
        EDAD[i] = EDAD[u];
        VIDA[i] = VIDA[u];
        SEMILLA[i] = SEMILLA[u];
    }

    static void pintar(Pincel p, float parcial) {
        for (int i = 0; i < cuantas; i++) {
            if (EDAD[i] >= VIDA[i]) continue;
            Mota m = CLASE[i];
            float x = (float) (Mth.lerp(parcial, PX[i], X[i]) - p.cx), y = (float) (Mth.lerp(parcial, PY[i], Y[i]) - p.cy), z = (float) (Mth.lerp(parcial, PZ[i], Z[i]) - p.cz);
            float f = Math.min(1, (EDAD[i] + parcial) / VIDA[i]);
            float t = Mth.lerp(f, m.t0, m.t1) * ESCALA[i];
            float alfa = m.alfa * p.visible(x, y, z, t) * Math.min(1, (1 - f) * 2.5F);
            if (alfa < 0.02F) continue;
            float c = CLARO[i];
            p.color(mezcla(m.color0, m.color1, f, 16) * c, mezcla(m.color0, m.color1, f, 8) * c, mezcla(m.color0, m.color1, f, 0) * c, alfa, m.es(LUZ));
            p.casilla(m.dibujo + (m.variantes == 1 ? 0 : (m.es(FASES) ? SEMILLA[i] + EDAD[i] / 3 : SEMILLA[i]) % m.variantes));
            if (m == Mota.MANO) {
                // asoma, se agita y se hunde
                float h = t * Mth.sin(f * Mth.PI);
                float s = Mth.sin((EDAD[i] + parcial) * 0.5F + SEMILLA[i]) * 0.18F;
                p.eje(x, y + h * 0.9F, z, p.derecha.x * t, 0, p.derecha.z * t, p.derecha.x * s * t, h, p.derecha.z * s * t);
            } else if (m.es(ESTIRA)) estirar(p, i, x, y, z, t);
            else p.cara(x, y, z, t, t, GIRO[i] + RUEDA[i] * parcial);
        }
    }

    private static void estirar(Pincel p, int i, float x, float y, float z, float t) {
        float v = Mth.sqrt(VX[i] * VX[i] + VY[i] * VY[i] + VZ[i] * VZ[i]);
        if (v < 1e-3F) {
            p.cara(x, y, z, t, t, 0);
            return;
        }
        float bx = VX[i] / v, by = VY[i] / v, bz = VZ[i] / v;
        float ax = by * z - bz * y, ay = bz * x - bx * z, az = bx * y - by * x;
        float n = Mth.sqrt(ax * ax + ay * ay + az * az);
        if (n < 1e-4F) return;
        n = t / n;
        float h = t * (1 + v * (CLASE[i] == Mota.VIENTO ? 26 : 5));
        p.eje(x, y, z, ax * n, ay * n, az * n, bx * h, by * h, bz * h);
    }

    private static float mezcla(int a, int b, float f, int bits) { return Mth.lerp(f, a >> bits & 255, b >> bits & 255) / 255F; }
}
