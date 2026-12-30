package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.Registros;
import com.nueveabismos.client.Motas.Mota;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.juego.Ambiente;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Partera;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.entidad.Proyectil;
import com.nueveabismos.entidad.SegadoraLanzada;
import com.nueveabismos.juego.Brasero;
import com.nueveabismos.juego.Partida;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/**
 * Efectos propios del juego: sangre, golpes, hechizos y almas, en lugar de las partículas de Minecraft.
 * El servidor solo dice qué ha pasado; aquí se decide cómo se ve. {@link Motas} lleva las piezas sueltas, {@link Trazo} las formas y {@link Pincel} las dibuja.
 */
public final class Efectos {
    private static final int VERDE = 0x8FF5DE, VERDE_HONDO = 0x2FA892, BRONCE = 0xFFB650, ORO = 0xFFDC8A, FUEGO = 0xFF8A2E, SANGRE = 0xE02A1E, BLANCO = 0xFFFFFF;
    private static final int TOPE_TRAZOS = 160, TOPE_SANGRE = 90, VIDA_SANGRE = 260;

    private static final List<Trazo> TRAZOS = new ArrayList<>();
    /** La sangre del suelo va aparte: al llegar al tope se borra la más vieja. */
    private static final ArrayDeque<Trazo.Mancha> CHARCOS = new ArrayDeque<>();
    private static final Map<Integer, Rastro> RASTROS = new HashMap<>();
    private static final Map<Integer, Tajo> TAJOS = new HashMap<>();
    private static final Pincel PINCEL = new Pincel();
    private static final RandomSource AZAR = Motas.AZAR;
    private static ClientLevel mundo;
    private static int reloj;
    /** Parte de las piezas que se crean: baja con el ajuste de partículas y si el equipo va justo. */
    private static float calidad = 1, fluidez = 1;
    /** Cuadros del último fotograma y milisegundos que costó prepararlos. */
    static int cuadros;
    static float coste;

    private Efectos() {}

    static void registrar() {
        Efecto.alRecibir = Efectos::recibir;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
        NeoForge.EVENT_BUS.addListener(Efectos::dibujar);
    }

    private static void limpiar() {
        Motas.limpiar();
        TRAZOS.clear();
        CHARCOS.clear();
        RASTROS.clear();
        TAJOS.clear();
    }

    // --- Emisión ---------------------------------------------------------------------------

    private static float azar(float a) { return (AZAR.nextFloat() - 0.5F) * 2 * a; }

    /** Cuántas piezas salen de las previstas. */
    private static int n(float previstas) { return (int) (previstas * calidad + AZAR.nextFloat()); }

    private static void mota(Mota m, double x, double y, double z, double vx, double vy, double vz, float escala) { Motas.soltar(mundo, m, x, y, z, vx, vy, vz, escala); }

    /** Repartidas por una caja, con velocidad en cualquier dirección. */
    private static void nube(Mota m, float cuantas, Vec3 c, float ancho, float alto, float fuerza, float sube, float escala) {
        for (int i = n(cuantas); i > 0; i--) mota(m, c.x + azar(ancho), c.y + azar(alto), c.z + azar(ancho), azar(fuerza), azar(fuerza) + sube, azar(fuerza), escala);
    }

    /** Salen de un punto hacia fuera, todas con una fuerza parecida. */
    private static void estallar(Mota m, float cuantas, Vec3 c, float fuerza, float sube, float escala) {
        for (int i = n(cuantas); i > 0; i--) {
            float a = AZAR.nextFloat() * Mth.TWO_PI, h = azar(1), r = Mth.sqrt(1 - h * h), v = fuerza * (0.45F + 0.55F * AZAR.nextFloat());
            mota(m, c.x, c.y, c.z, Mth.cos(a) * r * v, h * v + sube, Mth.sin(a) * r * v, escala);
        }
    }

    private static void trazo(Trazo t) { if (TRAZOS.size() < TOPE_TRAZOS || t.clase != null) TRAZOS.add(t); }

    private static double suelo(Vec3 p) {
        double y = Motas.suelo(mundo, p.x, p.y + 0.4, p.z, 3);
        // cada mancha un poco por encima de la anterior, para que no parpadeen entre ellas ni con el suelo
        return (Double.isNaN(y) ? p.y : y) + 0.012 + (reloj * 7 % 16) * 0.0008;
    }

    private static Trazo.Mancha mancha(Vec3 p, int vida, int dibujo, float radio, int color, float alfa, float brota, boolean luz) {
        double y = suelo(p);
        var m = new Trazo.Mancha(p.x, y, p.z, vida, dibujo, true, radio, AZAR.nextFloat() * Mth.TWO_PI, color, luz ? 1 : Motas.claridad(mundo, p.x, y + 0.1, p.z), alfa, brota, luz);
        trazo(m);
        return m;
    }

    /** Una gota ha llegado al suelo. */
    static void salpicar(double x, double y, double z, float escala, float claro) { charco(x, y, z, Pincel.SALPICADURA + AZAR.nextInt(4), false, 0.17F * escala, claro, 0); }

    private static void charco(double x, double y, double z, int dibujo, boolean grande, float radio, float claro, float brota) {
        // en el borde de una losa se encoge para no quedar colgando
        while (radio > 0.08F && !(apoyado(x - radio, y, z - radio) && apoyado(x + radio, y, z - radio) && apoyado(x - radio, y, z + radio) && apoyado(x + radio, y, z + radio))) radio *= 0.7F;
        if (CHARCOS.size() >= TOPE_SANGRE) CHARCOS.removeFirst();
        CHARCOS.addLast(new Trazo.Mancha(x, y + 0.006 + AZAR.nextFloat() * 0.006, z, VIDA_SANGRE + AZAR.nextInt(80), dibujo, grande, radio, AZAR.nextFloat() * Mth.TWO_PI, 0x9A6060, claro, 0.92F, brota, false));
    }

    private static boolean apoyado(double x, double y, double z) {
        double s = Motas.suelo(mundo, x, y + 0.05, z, 1);
        return Math.abs(s - y) < 0.02;
    }

    /** @param fuerza 1 en un golpe normal */
    private static void sangrar(Vec3 c, float giro, float fuerza) {
        float a = giro * Mth.DEG_TO_RAD, dx = -Mth.sin(a), dz = Mth.cos(a);
        for (int i = n(7 * fuerza); i > 0; i--) {
            float v = (0.10F + 0.20F * AZAR.nextFloat()) * (0.7F + 0.3F * fuerza);
            mota(Mota.SANGRE, c.x + azar(0.12F), c.y + azar(0.2F), c.z + azar(0.12F), dx * v + azar(0.09F), 0.06 + AZAR.nextFloat() * 0.20, dz * v + azar(0.09F), 0.7F + 0.25F * fuerza);
        }
        for (int i = n(1 + fuerza); i > 0; i--) mota(Mota.NIEBLA, c.x + azar(0.1F), c.y + azar(0.15F), c.z + azar(0.1F), dx * 0.10 + azar(0.03F), 0.02, dz * 0.10 + azar(0.03F), 0.7F + 0.3F * fuerza);
    }

    private static void chispas(Vec3 c, float giro, float cuantas, float fuerza) {
        float a = giro * Mth.DEG_TO_RAD, dx = -Mth.sin(a), dz = Mth.cos(a);
        for (int i = n(cuantas); i > 0; i--) mota(Mota.CHISPA, c.x, c.y, c.z, dx * fuerza * 0.5F + azar(fuerza), azar(fuerza) + fuerza * 0.35F, dz * fuerza * 0.5F + azar(fuerza), 1);
    }

    // --- Golpes ----------------------------------------------------------------------------

    static void impacto(Paquetes.Impacto p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != mundo || !(mundo.getEntity(p.jugador()) instanceof Player j) || !(mundo.getEntity(p.otro()) instanceof LivingEntity o) || o == j) return;
        float giro = Efecto.hacia(j.position(), o.position()), a = giro * Mth.DEG_TO_RAD;
        Vec3 c = o.position().add(Mth.sin(a) * o.getBbWidth() * 0.4, o.getBbHeight() * 0.62, -Mth.cos(a) * o.getBbWidth() * 0.4);
        switch (p.fuerza()) {
            case LEVE, FUERTE -> {
                boolean fuerte = p.fuerza() == Paquetes.Fuerza.FUERTE;
                Arma arma = Arma.de(j);
                if (o instanceof EnemigoAbismo l && (l instanceof Lapidario || l instanceof Partera || l.cubierto(j))) {
                    nube(Mota.ESQUIRLA, fuerte ? 7 : 4, c, 0.15F, 0.2F, 0.12F, 0.08F, 1);
                    if (l.cubierto(j)) {
                        chispas(c, giro + 180, 8, 0.2F);
                        nube(Mota.POLVO, 2, c, 0.1F, 0.1F, 0.03F, 0, 0.8F);
                        return;
                    }
                }
                sangrar(c, giro, fuerte ? 2.1F : 1.1F);
                trazo(new Trazo.Fogonazo(c, fuerte ? 5 : 4, fuerte ? 0.75F : 0.45F, arma == Arma.FAROL ? VERDE : arma == Arma.SEGADORA ? 0xD8FFF4 : BRONCE));
                if (arma == Arma.FAROL) estallar(Mota.LLAMA_ALMA, fuerte ? 10 : 5, c, 0.10F, 0.02F, 1);
                else if (arma == Arma.ARCO) estallar(Mota.BRASA, fuerte ? 12 : 6, c, 0.14F, 0.03F, 1.2F);
                else if (fuerte) chispas(c, giro, 6, 0.24F);
            }
            case PARRY -> {
                Vec3 f = c.lerp(j.getEyePosition().add(0, -0.25, 0), 0.5);
                trazo(new Trazo.Fogonazo(f, 6, 1.15F, ORO));
                chispas(f, giro + 90, 12, 0.34F);
                chispas(f, giro - 90, 12, 0.34F);
                trazo(new Trazo.Aro(new Vec3(f.x, j.getY() + 0.05, f.z), 9, Pincel.ONDA, 4, 0.2F, 1.9F, 0.6F, 0, ORO, 0.8F, true));
            }
            case BLOQUEADO -> {
                Vec3 f = c.lerp(j.getEyePosition().add(0, -0.25, 0), 0.6);
                trazo(new Trazo.Fogonazo(f, 4, 0.4F, BRONCE));
                chispas(f, giro + 180, 9, 0.2F);
            }
            case REMATE -> {
                sangrar(c, giro, 4.5F);
                sangrar(c, giro + 180, 1.5F);
                trazo(new Trazo.Fogonazo(c, 8, 1.6F, VERDE));
                estallar(Mota.LLAMA_ALMA, 26, c, 0.22F, 0.04F, 1.3F);
                estallar(Mota.ANIMA, 6, c, 0.12F, 0.05F, 1);
                trazo(new Trazo.Aro(new Vec3(o.getX(), suelo(o.position()), o.getZ()), 14, Pincel.ONDA, 4, 0.3F, 3.2F, 1.0F, 0, VERDE, 0.9F, true));
                double y = Motas.suelo(mundo, o.getX(), o.getY() + 0.3, o.getZ(), 2);
                if (!Double.isNaN(y)) charco(o.getX(), y, o.getZ(), Pincel.CHARCO, true, 0.55F + 0.35F * o.getBbWidth(), Motas.claridad(mundo, o.getX(), y + 0.1, o.getZ()), 24);
            }
            case COMBINADO -> {
                trazo(new Trazo.Fogonazo(c, 9, 2.1F, ORO));
                estallar(Mota.ORO, 26, c, 0.30F, 0.04F, 1.4F);
                chispas(c, giro, 18, 0.45F);
                Vec3 s = new Vec3(o.getX(), suelo(o.position()), o.getZ());
                trazo(new Trazo.Aro(s, 14, Pincel.ONDA, 4, 0.3F, 4, 1.1F, 0, ORO, 1, true));
                trazo(new Trazo.Aro(s, 12, Pincel.RAYOS, 3, 0.5F, 1.6F, 0, 2.4F, ORO, 0.6F, true));
            }
        }
    }

    // --- Lo que dice el servidor -----------------------------------------------------------

    static void recibir(Efecto e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mundo != mc.level) {
            limpiar();
            mundo = mc.level;
        }
        Entity quien = mundo.getEntity(e.entidad());
        Vec3 p = new Vec3(e.x(), e.y(), e.z()), medio = quien == null ? p.add(0, 1, 0) : quien.position().add(0, quien.getBbHeight() * 0.55, 0);
        float f = e.fuerza();
        if (e.clase().dura) {
            durar(e, quien, p, f);
            return;
        }
        switch (e.clase()) {
            case SANGRE -> sangrar(medio, e.giro(), f);
            case CHOQUE -> {
                sangrar(medio, e.giro(), f);
                nube(Mota.POLVO, 5, medio, 0.3F, 0.4F, 0.06F, 0.01F, 1.1F);
                trazo(new Trazo.Fogonazo(medio, 4, 0.7F, BRONCE));
            }
            case ANIMAS -> {
                nube(Mota.ANIMA, f, p, 0.3F, 0.5F, 0.03F, 0.03F, 1);
                nube(Mota.LLAMA_ALMA, f * 1.2F, p, 0.3F, 0.5F, 0.03F, 0.02F, 1);
            }
            case ESTALLIDO -> {
                estallar(Mota.LLAMA_ALMA, f, medio, 0.17F, 0.03F, 1.3F);
                nube(Mota.ANIMA, f * 0.16F, medio, 0.4F, 0.6F, 0.05F, 0.05F, 1.1F);
                trazo(new Trazo.Fogonazo(medio, 7, 0.6F + f * 0.016F, VERDE));
                trazo(new Trazo.Aro(new Vec3(p.x, suelo(p), p.z), 16, Pincel.ONDA, 4, 0.3F, 1.4F + f * 0.03F, 0.9F, 0, VERDE, 0.9F, true));
            }
            case LUZ -> {
                estallar(Mota.ORO, f, p, 0.16F, 0.02F, 1.2F);
                trazo(new Trazo.Fogonazo(p, 7, 0.5F + f * 0.015F, ORO));
            }
            case CURA -> curar(quien == null ? p : quien.position(), 3 * f);
            case FUEGO -> {
                estallar(Mota.LLAMA, 14 * f, p, 0.09F, 0.05F, 1.5F);
                estallar(Mota.BRASA, 10 * f, p, 0.12F, 0.06F, 1.2F);
                nube(Mota.HUMO, 2 * f, p, 0.2F, 0.2F, 0.02F, 0.04F, 1);
                trazo(new Trazo.Fogonazo(p, 6, 1, FUEGO));
            }
            case INCENDIO -> {
                nube(Mota.LLAMA, 150, p, f, 1.6F, 0.04F, 0.05F, 2.6F);
                nube(Mota.BRASA, 90, p, f, 1.6F, 0.06F, 0.06F, 1.6F);
                nube(Mota.HUMO, 36, p, f, 1.6F, 0.03F, 0.05F, 2);
                nube(Mota.CENIZA, 40, p, f, 1.8F, 0.05F, 0.03F, 1.4F);
            }
            case ANIMA_ROTA -> {
                estallar(Mota.LLAMA_ALMA, 8, p, 0.09F, 0.02F, 1);
                trazo(new Trazo.Fogonazo(p, 5, 0.6F, VERDE));
            }
            case FLECHA_ROTA -> {
                estallar(Mota.BRASA, 7, p, 0.11F, 0.03F, 1.1F);
                nube(Mota.CENIZA, 5, p, 0.05F, 0.05F, 0.05F, 0.02F, 1);
                nube(Mota.POLVO, 2, p, 0.05F, 0.05F, 0.02F, 0.01F, 0.8F);
            }
            case EXPLOSION, EXPLOSION_MARCADA -> explotar(p, f, e.clase() == Efecto.Clase.EXPLOSION_MARCADA);
            case CAMPANADA -> {
                Vec3 s = new Vec3(p.x, suelo(p), p.z);
                for (int i = 0; i < 3; i++) trazo(new Trazo.Aro(s, 16, Pincel.ONDA, 6, 0.4F, f, 1.5F, 0, BRONCE, 0.95F - 0.2F * i, true).tras(i * 4));
                trazo(new Trazo.Aro(s, 13, Pincel.RAYOS, 4, 0.5F, f * 0.9F, 0, 1.5F, BRONCE, 0.5F, true));
                trazo(new Trazo.Fogonazo(medio, 7, 1.5F, BRONCE));
                nube(Mota.POLVO, 14, s.add(0, 0.1, 0), f * 0.5F, 0.05F, 0.05F, 0.02F, 1.2F);
                nube(Mota.ORO, 16, s.add(0, 0.4, 0), f * 0.6F, 0.3F, 0.02F, 0.05F, 1);
            }
            case TANIDO -> {
                double alto = quien == null ? 2 : quien.getBbHeight();
                for (int i = 0; i < 2; i++) trazo(new Trazo.Aro(p.add(0, alto + 0.12, 0), 14, Pincel.ONDA, 3, 0.15F, 0.75F, 0.3F, 0, BRONCE, 1, true).tras(4 + i * 6));
                nube(Mota.ORO, 4, p.add(0, alto, 0), 0.3F, 0.1F, 0.03F, 0.03F, 1);
            }
            case MAZAZO -> mazazo(p, e.giro(), f, e.ticks());
            case PISOTON -> {
                Vec3 s = new Vec3(p.x, suelo(p), p.z);
                mancha(p, 150, Pincel.GRIETA, 1.9F * f, BLANCO, 0.9F, 3, false);
                trazo(new Trazo.Aro(s, 12, Pincel.ONDA, 4, 0.4F, 3 * f, 1, 0, 0xB0A498, 0.7F, false));
                nube(Mota.POLVO, 16, s.add(0, 0.2, 0), 1.3F, 0.1F, 0.08F, 0.04F, 1.7F);
                nube(Mota.ESQUIRLA, 20, s.add(0, 0.1, 0), 1.2F, 0.05F, 0.10F, 0.24F, 1.25F);
            }
            case TIERRA -> {
                mancha(p, 130, Pincel.GRIETA, 1.1F * f, BLANCO, 0.9F, 5, false);
                nube(Mota.POLVO, 7 * f, p.add(0, 0.15, 0), 0.4F * f, 0.05F, 0.05F, 0.05F, 1.4F);
                nube(Mota.ESQUIRLA, 8 * f, p.add(0, 0.1, 0), 0.35F * f, 0.05F, 0.06F, 0.2F, 1.1F);
                trazo(new Trazo.Aro(new Vec3(p.x, suelo(p), p.z), 18, Pincel.ONDA, 4, 0.2F, 1.5F * f, 0.7F, 0, VERDE, 0.7F, true));
            }
            case SALPICADURA -> {
                Vec3 s = new Vec3(p.x, suelo(p), p.z);
                nube(Mota.AGUA, 22 * f, s.add(0, 0.2, 0), 0.4F * f, 0.1F, 0.08F, 0.24F, 1.2F);
                nube(Mota.ALIENTO, 3 * f, s.add(0, 0.3, 0), 0.4F * f, 0.1F, 0.04F, 0.03F, 1.8F);
                trazo(new Trazo.Aro(s, 14, Pincel.ONDA, 4, 0.2F, 1.5F * f, 0.6F, 0, 0x8FB0AC, 0.6F, false));
            }
            case REDOBLE -> {
                Vec3 s = new Vec3(p.x, suelo(p), p.z);
                for (int i = 0; i < 2; i++) trazo(new Trazo.Aro(s, 13, Pincel.ONDA, 6, 0.6F, f, 1.3F, 0, 0xFF5A32, 0.8F - 0.3F * i, true).tras(i * 3));
                trazo(new Trazo.Aro(p.add(0, 1.4, 0), 9, Pincel.ONDA, 4, 0.5F, 2.4F, 0.5F, 0, 0xFF5A32, 0.9F, true));
            }
            case IRA -> {
                if (f < 0.5F) {
                    nube(Mota.ALIENTO, 9, medio, 0.35F, 0.5F, 0.03F, 0.05F, 2.2F);
                    return;
                }
                nube(Mota.BRASA, 5 * f, medio, 0.35F, 0.5F, 0.03F, 0.04F, 1.1F);
                nube(Mota.ALIENTO, 3 * f, medio.add(0, 0.5, 0), 0.3F, 0.3F, 0.02F, 0.05F, 1.8F);
                if (f > 1.5F) trazo(new Trazo.Fogonazo(medio, 6, 0.35F * f, 0xFF5A32));
            }
            case RAICES -> {
                nube(Mota.RAIZ, 7 * f, p.add(0, 0.2, 0), 0.35F, 0.15F, 0.05F, 0.10F, 1);
                nube(Mota.LLAMA_ALMA, 2 * f, p.add(0, 0.3, 0), 0.35F, 0.2F, 0.01F, 0.02F, 0.8F);
            }
            case PLEGARIA -> {
                if (quien != null) trazo(new Plegaria(quien));
            }
            case HALO_ROTO -> {
                estallar(Mota.ORO, 40, medio, 0.26F, 0.03F, 1.5F);
                chispas(medio, 0, 16, 0.34F);
                trazo(new Trazo.Fogonazo(medio, 8, 1.6F, ORO));
                trazo(new Trazo.Aro(medio, 11, Pincel.RUNAS, 2, 0.75F, 2.8F, 0.2F, 0.35F, ORO, 1, true));
            }
            case LAMENTO -> lamento(p, e.giro(), f);
            case PIEDRA_ROTA -> {
                estallar(Mota.ESQUIRLA, 14, p, 0.16F, 0.10F, 1.1F);
                nube(Mota.POLVO, 5, p, 0.2F, 0.2F, 0.05F, 0.02F, 1.2F);
                estallar(Mota.LLAMA_ALMA, 5, p, 0.09F, 0.02F, 0.9F);
                trazo(new Trazo.Fogonazo(p, 4, 0.5F, 0xD8E8E0));
            }
            case HIELO_ROTO -> {
                estallar(Mota.HIELO, Math.round(18 * f), p, 0.18F, 0.12F, 1 + 0.3F * f);
                nube(Mota.ALIENTO, Math.round(3 * f), p, 0.3F * f, 0.4F, 0.05F, 0.02F, 1.6F);
                trazo(new Trazo.Fogonazo(p, 4, 0.7F * f, 0xD6F2FF));
            }
            case NOMBRE_ROTO -> {
                estallar(Mota.LLAMA_ALMA, 22, medio, 0.2F, 0.03F, 1.2F);
                trazo(new Trazo.Fogonazo(medio, 6, 1.1F, VERDE));
                trazo(new Trazo.Aro(medio, 10, Pincel.RUNAS, 2, 0.6F, 2.2F, 0.2F, 0.3F, VERDE, 1, true));
            }
            case REVENTON -> {
                Vec3 s = new Vec3(p.x, suelo(p), p.z);
                trazo(new Trazo.Fogonazo(medio, 6, f * 0.7F, 0xFFE8B0));
                estallar(Mota.SANGRE, 60, medio, 0.42F, 0.12F, 1.6F);
                estallar(Mota.BILIS, 40, medio, 0.36F, 0.14F, 1.5F);
                nube(Mota.NIEBLA, 16, medio, f * 0.35F, 0.6F, 0.06F, 0.02F, 2.4F);
                estallar(Mota.LLAMA_ALMA, 16, medio, 0.2F, 0.05F, 1.4F);
                trazo(new Trazo.Aro(s, 13, Pincel.ONDA, 5, 0.5F, f * 1.05F, 1.3F, 0, 0xD8C060, 0.95F, true));
                mancha(p, 200, Pincel.CHARCO, f * 0.62F, 0x9A6040, 0.9F, 4, false);
            }
            case ESCUPIDO -> {
                float a = e.giro() * Mth.DEG_TO_RAD, vx = -Mth.sin(a), vz = Mth.cos(a);
                Vec3 b = p.add(vx * 1.1, 1.9, vz * 1.1);
                trazo(new Trazo.Fogonazo(b, 6, 1.3F, ORO));
                for (int i = n(80); i > 0; i--) {
                    float g = a + azar(0.48F), v = f * (0.03F + 0.05F * AZAR.nextFloat());
                    mota(i % 3 == 0 ? Mota.ORO : Mota.MONEDA, b.x, b.y + azar(0.2F), b.z, -Mth.sin(g) * v, 0.02 + AZAR.nextFloat() * 0.1, Mth.cos(g) * v, 1.2F);
                }
                trazo(new Trazo.Aro(new Vec3(p.x, suelo(p), p.z), 11, Pincel.ONDA, 4, 0.6F, f, 0.5F, 0, ORO, 0.7F, true).hacia(e.giro(), 56));
            }
            case VOMITO -> {
                float a = e.giro() * Mth.DEG_TO_RAD, vx = -Mth.sin(a), vz = Mth.cos(a);
                Vec3 b = p.add(vx * 1.1, 2, vz * 1.1);
                for (int i = n(70); i > 0; i--) {
                    float g = a + azar(0.5F), v = f * (0.025F + 0.05F * AZAR.nextFloat());
                    mota(Mota.BILIS, b.x, b.y + azar(0.15F), b.z, -Mth.sin(g) * v, 0.02 + AZAR.nextFloat() * 0.06, Mth.cos(g) * v, 1.3F);
                }
                for (int i = 1; i <= 3; i++) mancha(p.add(vx * f * i * 0.27, 0, vz * f * i * 0.27), 110, Pincel.CHARCO, 0.5F + i * 0.4F, 0x8A8C38, 0.8F, 6 + i * 2, false);
            }
            default -> {}
        }
    }

    private static void curar(Vec3 pies, float cuantas) {
        for (int i = n(cuantas); i > 0; i--) {
            float a = AZAR.nextFloat() * Mth.TWO_PI, r = 0.35F + 0.25F * AZAR.nextFloat();
            mota(Mota.CURA, pies.x + Mth.cos(a) * r, pies.y + 0.5 + AZAR.nextFloat(), pies.z + Mth.sin(a) * r, 0, 0.035 + AZAR.nextFloat() * 0.02, 0, 1);
        }
        nube(Mota.ORO, cuantas, pies.add(0, 1, 0), 0.4F, 0.6F, 0.01F, 0.03F, 0.9F);
    }

    private static void explotar(Vec3 p, float radio, boolean marcada) {
        trazo(new Trazo.Fogonazo(p, 7, radio * 0.95F, FUEGO));
        estallar(Mota.LLAMA, marcada ? 44 : 22, p, 0.075F * radio, 0.03F, marcada ? 2.6F : 1.9F);
        estallar(Mota.BRASA, marcada ? 34 : 18, p, 0.11F * radio, 0.05F, 1.6F);
        chispas(p, 0, marcada ? 20 : 10, 0.15F * radio);
        nube(Mota.HUMO, marcada ? 14 : 8, p, radio * 0.35F, 0.3F, 0.04F, 0.04F, 1.6F);
        Vec3 s = new Vec3(p.x, suelo(p), p.z);
        if (p.y - s.y < 2.5) {
            mancha(p, 140, Pincel.QUEMADO, radio * 0.62F, BLANCO, 0.9F, 2, false);
            trazo(new Trazo.Aro(s, 11, Pincel.ONDA, 4, 0.3F, radio * 1.15F, 1.1F, 0, FUEGO, 1, true));
        }
        if (!marcada) return;
        estallar(Mota.LLAMA_ALMA, 30, p, 0.30F, 0.03F, 1.6F);
        estallar(Mota.ANIMA, 7, p, 0.14F, 0.05F, 1.2F);
        trazo(new Trazo.Aro(s, 15, Pincel.ONDA, 4, 0.3F, radio * 1.4F, 1.4F, 0, VERDE, 1, true).tras(2));
    }

    /** El suelo se parte: alrededor, o en una línea que avanza. */
    private static void mazazo(Vec3 p, float giro, float alcance, int arco) {
        Vec3 s = new Vec3(p.x, suelo(p), p.z);
        if (arco >= 360) {
            mancha(p, 170, Pincel.GRIETA, alcance * 0.62F, BLANCO, 0.95F, 3, false);
            trazo(new Trazo.Aro(s, 14, Pincel.ONDA, 6, 0.6F, alcance * 1.05F, 1.5F, 0, BRONCE, 0.9F, true));
            trazo(new Trazo.Aro(s, 12, Pincel.ONDA, 6, 0.6F, alcance, 0.3F, 1, 0x9A9088, 0.5F, false));
            for (int i = n(26); i > 0; i--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI, r = 0.8F + AZAR.nextFloat() * (alcance - 1);
                levantar(p.x + Mth.cos(a) * r, s.y, p.z + Mth.sin(a) * r, Mth.cos(a) * 0.08F, Mth.sin(a) * 0.08F);
            }
            return;
        }
        trazo(new Surco(s, giro, alcance));
    }

    private static void levantar(double x, double y, double z, float vx, float vz) {
        mota(Mota.ESQUIRLA, x, y + 0.08, z, vx + azar(0.05F), 0.14 + AZAR.nextFloat() * 0.16, vz + azar(0.05F), 1.1F);
        mota(Mota.POLVO, x, y + 0.15, z, vx * 0.6F, 0.03, vz * 0.6F, 1.5F);
    }

    private static void lamento(Vec3 p, float giro, float alcance) {
        Vec3 c = p.add(0, 1.15, 0);
        for (int i = 0; i < 4; i++) {
            trazo(new Trazo.Aro(c.add(0, -0.45, 0), 9, Pincel.ONDA, 4, 0.5F, alcance, 0.25F, 1.1F, i % 2 == 0 ? SANGRE : 0xFF6A50, 0.95F - 0.15F * i, true).hacia(giro, 110).tras(i * 2));
        }
        trazo(new Trazo.Aro(new Vec3(p.x, suelo(p), p.z), 11, Pincel.ONDA, 4, 0.4F, alcance, 1.6F, 0, 0x8A1010, 0.8F, false).hacia(giro, 120));
        for (int i = n(16); i > 0; i--) {
            float a = (giro + azar(50)) * Mth.DEG_TO_RAD, v = alcance * (0.05F + 0.05F * AZAR.nextFloat());
            mota(i % 3 == 0 ? Mota.ANIMA : Mota.NIEBLA, c.x - Mth.sin(a) * 0.8, c.y + azar(0.35F), c.z + Mth.cos(a) * 0.8, -Mth.sin(a) * v, azar(0.02F), Mth.cos(a) * v, i % 3 == 0 ? 1.5F : 1.3F);
        }
    }

    // --- Efectos que duran -----------------------------------------------------------------

    private static void durar(Efecto e, Entity quien, Vec3 p, float f) {
        if (e.ticks() <= 0) {
            for (Trazo t : TRAZOS) if (t.clase == e.clase() && t.dueno == e.entidad()) t.cesar();
            return;
        }
        Trazo nuevo = switch (e.clase()) {
            case HALO -> quien == null ? null : new Halo(quien, e.ticks());
            case ANILLO -> quien == null ? null : new Anillo(quien, e.ticks(), f);
            case FURIA -> quien == null ? null : new Furia(quien, e.ticks());
            case ESCRITURA -> quien == null || !(mundo.getEntity((int) f) instanceof LivingEntity a) ? null : new Escritura(quien, a, e.ticks());
            case NOMBRE -> {
                int firmas = Math.round(e.giro());
                Trazo igual = null;
                // la doble firma la repite el servidor: la que ya se ve solo se alarga
                if (firmas > 0) for (Trazo t : TRAZOS) if (t instanceof Nombre v && v.quien == quien && v.firmas == firmas) igual = v;
                if (igual != null) igual.vida = igual.edad + e.ticks();
                yield quien == null || igual != null ? null : new Nombre(quien, e.ticks(), f, firmas);
            }
            case LLAMADO -> quien == null ? null : new Llamado(quien, e.ticks());
            case PRECIO -> {
                // el servidor lo repite: el que ya se ve solo se alarga; al ponerle precio, el de antes se va
                boolean puesto = e.giro() > 1.5F;
                Precio igual = null;
                for (Trazo t : TRAZOS) if (t instanceof Precio v && v.quien == quien && v.vida - v.edad > 6) {
                    if (v.puesto == puesto) igual = v;
                    else v.cesar();
                }
                if (igual != null) igual.vida = igual.edad + e.ticks();
                yield quien == null || igual != null ? null : new Precio(quien, e.ticks(), puesto);
            }
            case ARRANCAR -> quien == null || !(mundo.getEntity((int) f) instanceof LivingEntity a) ? null : new Arranque(quien, a, null, e.ticks());
            case MIRADA -> {
                // el servidor la repite: la que ya se ve solo se alarga
                Mirada igual = null;
                for (Trazo t : TRAZOS) if (t instanceof Mirada v && v.quien == quien && v.visto.getId() == (int) f) igual = v;
                if (igual != null) {
                    igual.vida = igual.edad + e.ticks();
                    igual.firme = e.giro() > 0;
                }
                yield quien == null || igual != null || !(mundo.getEntity((int) f) instanceof Player a) ? null : new Mirada(quien, a, e.ticks(), e.giro() > 0);
            }
            case SIN_NOMBRE -> quien == null ? null : new Arranque(quien, null, p, e.ticks());
            case LAZO, HILO -> {
                // el servidor los repite: el que ya se ve solo se alarga
                Hebra igual = null;
                for (Trazo t : TRAZOS) if (t instanceof Hebra v && v.clase == e.clase() && v.quien == quien && v.a.getId() == (int) f && !v.cesando()) igual = v;
                if (igual != null) {
                    igual.vida = igual.edad + e.ticks();
                    igual.modo = Math.round(e.giro());
                }
                yield quien == null || igual != null || !(mundo.getEntity((int) f) instanceof LivingEntity a) ? null : new Hebra(quien, a, e.ticks(), e.clase() == Efecto.Clase.LAZO, Math.round(e.giro()));
            }
            case SORTIJA -> {
                if (e.ticks() > 0) yield new Sortija(p, e.ticks());
                for (Trazo t : TRAZOS) if (t instanceof Sortija && Math.abs(t.x - p.x) + Math.abs(t.z - p.z) < 0.1) t.cesar();
                yield null;
            }
            case DESPECHO, RAMO -> {
                Cuenta igual = null;
                for (Trazo t : TRAZOS) if (t instanceof Cuenta v && v.clase == e.clase() && v.quien == quien && v.vida - v.edad > 2) igual = v;
                if (igual != null) {
                    igual.vida = igual.edad + e.ticks();
                    igual.queda = e.giro();
                    igual.lleno = f;
                }
                yield quien == null || igual != null ? null : new Cuenta(quien, e.ticks(), e.clase() == Efecto.Clase.RAMO, e.giro(), f);
            }
            case DUELO -> quien == null ? null : new Duelo(quien, e.ticks(), f);
            case HINCHADO -> quien == null ? null : new Hinchado(quien, e.ticks(), f);
            case CADENA -> {
                // solo tiene una
                TRAZOS.removeIf(t -> t instanceof Cadena && t.dueno == e.entidad());
                yield quien == null ? null : new Cadena(quien, f < 0 ? null : mundo.getEntity((int) f), p, e.ticks());
            }
            case PESO -> quien == null ? null : new Peso(quien, e.ticks());
            case SENTENCIA -> quien == null ? null : new Sentencia(quien, e.ticks(), f);
            case PLATO -> {
                for (Trazo t : TRAZOS) {
                    if (!(t instanceof Plato v) || t.x != p.x || t.z != p.z) continue;
                    t.vida = t.edad + e.ticks();
                    v.lleno = e.giro();
                    yield null;
                }
                yield new Plato(p, e.ticks(), f, e.giro());
            }
            case HEDOR -> {
                if (e.ticks() > 0) yield new Hedor(p, e.ticks());
                for (Trazo t : TRAZOS) if (t instanceof Hedor) t.cesar();
                yield null;
            }
            case LADEO -> {
                Camara.ladear(e.giro(), e.ticks() / 20F);
                yield null;
            }
            case NEGRO -> {
                Interfaz.oscurecer(e.ticks());
                yield null;
            }
            case CREDITOS -> {
                Creditos.poner(e.giro(), e.fuerza(), e.ticks());
                yield null;
            }
            case SOMBRA -> new Sombra(new Vec3(p.x, suelo(p), p.z), e.ticks(), f);
            case OLA -> new Ola(new Vec3(p.x, suelo(p), p.z), e.ticks(), f, e.giro() > 0);
            case SAETAS -> new Saetas(new Vec3(p.x, suelo(p), p.z), e.ticks(), f, e.giro());
            case CHARCO -> new Charco(new Vec3(p.x, suelo(p), p.z), e.ticks(), f);
            case FOSA -> new Fosa(new Vec3(p.x, suelo(p), p.z), e.ticks(), f);
            case LLUVIA -> new Lluvia(new Vec3(p.x, suelo(p), p.z), e.ticks(), f);
            case RESCOLDO -> new Rescoldo(new Vec3(p.x, suelo(p), p.z), e.ticks(), f);
            case BRASERO -> new Fuego(p, e.ticks());
            case FOCO -> {
                for (Trazo t : TRAZOS) {
                    if (!(t instanceof Foco v) || t.dueno != e.entidad()) continue;
                    if (e.ticks() == 0) t.cesar();
                    else v.ir(new Vec3(p.x, suelo(p), p.z), e.ticks(), e.giro() > 0);
                    yield null;
                }
                yield e.ticks() == 0 ? null : new Foco(new Vec3(p.x, suelo(p), p.z), e.ticks(), f, e.entidad() == 1);
            }
            case SALIDA -> {
                // el servidor la repite: la que ya se ve solo se alarga
                for (Trazo t : TRAZOS) {
                    if (!(t instanceof Salida) || t.x != p.x || t.z != p.z) continue;
                    t.vida = t.edad + e.ticks();
                    yield null;
                }
                yield new Salida(new Vec3(p.x, p.y, p.z), e.ticks());
            }
            default -> null;
        };
        if (nuevo == null) return;
        nuevo.clase = e.clase();
        nuevo.dueno = e.entidad();
        // el que se repite sustituye al anterior: el mismo dueño, o el mismo sitio si no se mueve
        TRAZOS.removeIf(t -> t.clase == nuevo.clase && (nuevo instanceof Trazo.Pegado ? t.dueno == nuevo.dueno : t.x == nuevo.x && t.z == nuevo.z));
        trazo(nuevo);
    }

    /** Punto que sigue al cuerpo entre un tick y otro, relativo a la cámara. */
    private static Vec3 cuerpo(Entity e, Pincel p, float t) {
        Vec3 v = e.getPosition(t - (int) Math.floor(t));
        return new Vec3(v.x - p.cx, v.y - p.cy, v.z - p.cz);
    }

    /** Ánima con cola, en un punto ya relativo a la cámara. */
    private static void anima(Pincel p, float x, float y, float z, float r, int fase, float alfa) {
        float a = alfa * p.visible(x, y, z, r);
        if (a < 0.02F) return;
        p.color(VERDE_HONDO, a * 0.65F, true);
        p.casilla(Pincel.BRILLO);
        p.cara(x, y, z, r * 2, r * 2, 0);
        p.color(VERDE, a, true);
        p.casilla(Pincel.ANIMA + Math.floorMod(fase, 4));
        p.cara(x, y + r * 0.2F, z, r, r * 1.15F, 0);
    }

    /** Cinta de tramos que mira a la cámara, de la cabeza a la cola. {@code puntos}: x, y, z relativos a la cámara. */
    private static void cinta(Pincel p, float[] puntos, int cuantos, float ancho, int color, float alfa, boolean luz) {
        float ox = 0, oy = 0, oz = 0;
        int tinta = 0;
        for (int i = 0; i < cuantos; i++) {
            int k = i * 3, a = Math.max(0, i - 1) * 3, b = Math.min(cuantos - 1, i + 1) * 3;
            float x = puntos[k], y = puntos[k + 1], z = puntos[k + 2];
            float dx = puntos[a] - puntos[b], dy = puntos[a + 1] - puntos[b + 1], dz = puntos[a + 2] - puntos[b + 2];
            float sx = dy * z - dz * y, sy = dz * x - dx * z, sz = dx * y - dy * x, l = Mth.sqrt(sx * sx + sy * sy + sz * sz);
            float f = i / (cuantos - 1F), w = l < 1e-5F ? 0 : ancho * (1 - 0.75F * f) / l;
            sx *= w;
            sy *= w;
            sz *= w;
            int t = p.tinta(color, alfa * p.visible(x, y, z, 0), luz);
            if (i > 0) {
                float g = (i - 1) / (cuantos - 1F);
                // dos mitades: el brillo queda en el centro y se apaga hacia los bordes
                p.banda(Pincel.ESTELA, g, f);
                float qx = puntos[a], qy = puntos[a + 1], qz = puntos[a + 2];
                p.tramo(qx, qy, qz, qx + ox, qy + oy, qz + oz, tinta, x, y, z, x + sx, y + sy, z + sz, t);
                p.tramo(qx, qy, qz, qx - ox, qy - oy, qz - oz, tinta, x, y, z, x - sx, y - sy, z - sz, t);
            }
            ox = sx;
            oy = sy;
            oz = sz;
            tinta = t;
        }
    }

    private static final float[] PUNTOS = new float[3 * 16];

    /** Sello, columna de luz y cruces que suben. */
    private static final class Plegaria extends Trazo.Pegado {
        Plegaria(Entity quien) { super(quien, 38); }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad < 26) curar(quien.position(), 0.9F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, a = presencia(t), abre = Math.min(1, t / 6);
            p.color(ORO, a * p.visible(x, y, z, 1.4F), true);
            p.mancha(Pincel.SELLO);
            p.suelo(x, y + 0.03F, z, 1.35F * (0.5F + 0.5F * abre), t * 0.035F);
            p.aro(Pincel.RAYOS, x, y, z, 0.85F, 3.4F * abre, 1, 0.02F, t * 0.02F, Mth.TWO_PI, 2, ORO, a * 0.65F, true);
            p.aro(Pincel.RAYOS, x, y, z, 0.55F, 2.6F * abre, 0.65F, 0.02F, -t * 0.03F, Mth.TWO_PI, 2, BLANCO, a * 0.35F, true);
        }
    }

    /** Aro de cruces que gira en torno al pecho. */
    private static final class Halo extends Trazo.Pegado {
        Halo(Entity quien, int vida) { super(quien, vida); }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 6 == 0) nube(Mota.ORO, 1, quien.position().add(0, 1.1, 0), 0.6F, 0.4F, 0, 0.012F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y + 1.12F + 0.05F * Mth.sin(t * 0.12F), z = (float) c.z;
            float a = presencia(t) * (vida - t < 40 ? 0.65F + 0.35F * Mth.sin(t * 0.7F) : 1);
            p.aro(Pincel.RUNAS, x, y, z, 0.80F, -0.11F, 0.80F, 0.11F, t * 0.09F, Mth.TWO_PI, 2, ORO, a * 0.95F, true);
            p.aro(Pincel.ONDA, x, y, z, 0.55F, 0, 0.84F, 0, -t * 0.05F, Mth.TWO_PI, 2, ORO, a * 0.4F, true);
        }
    }

    /** Las letras rodean poco a poco a quien va a reforzar, unidas por un hilo a la pluma: se ve a quién, y cuánto falta. */
    private static final class Escritura extends Trazo.Pegado {
        private final LivingEntity aliado;
        private final int largo;

        Escritura(Entity quien, LivingEntity aliado, int vida) {
            super(quien, vida);
            this.aliado = aliado;
            largo = vida;
        }

        private Vec3 pluma() {
            float a = quien.getYRot() * Mth.DEG_TO_RAD;
            return new Vec3(-Mth.sin(a) * 0.9 - Mth.cos(a) * 0.35 + Mth.sin(edad * 0.9F) * 0.12, quien.getBbHeight() * 0.72 + Mth.cos(edad * 0.6F) * 0.12, Mth.cos(a) * 0.9 - Mth.sin(a) * 0.35);
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (!aliado.isAlive()) cesar();
            else nube(Mota.LLAMA_ALMA, 1.2F, quien.position().add(pluma()), 0.05F, 0.05F, 0.015F, 0.01F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t), hecho = Math.min(1, t / largo);
            Vec3 c = cuerpo(aliado, p, t), d = cuerpo(quien, p, t).add(pluma());
            float r = aliado.getBbWidth() * 0.75F + 0.35F, y = (float) c.y + aliado.getBbHeight() * 0.55F;
            p.aro(Pincel.RUNAS, (float) c.x, y, (float) c.z, r, -0.16F, r, 0.16F, t * 0.05F, Mth.TWO_PI * hecho, 2, VERDE, a, true);
            // la palabra a medio escribir, delante de la pluma
            p.aro(Pincel.RUNAS, (float) d.x, (float) d.y, (float) d.z, 0.34F, -0.10F, 0.34F, 0.10F, -t * 0.12F, Mth.TWO_PI * hecho, 1, VERDE, a * 0.9F, true);
            Vec3 fin = new Vec3(c.x, y, c.z);
            for (int i = 0; i < 12; i++) {
                float f = i / 11F;
                Vec3 q = d.lerp(fin, f);
                PUNTOS[i * 3] = (float) q.x;
                PUNTOS[i * 3 + 1] = (float) q.y + Mth.sin(f * Mth.PI) * 0.5F + Mth.sin(f * 14 - t * 0.5F) * 0.05F;
                PUNTOS[i * 3 + 2] = (float) q.z;
            }
            cinta(p, PUNTOS, 12, 0.05F + 0.05F * hecho, VERDE, a * (0.35F + 0.4F * hecho), true);
        }
    }

    /** Un nombre escrito alrededor del cuerpo: mientras se vea, ese enemigo aguanta el doble. */
    private static final class Nombre extends Trazo.Pegado {
        private final float radio;
        /** 0, de Escribano; 1, con doble firma; 2, con una ya puesta. */
        private final int firmas;

        Nombre(Entity quien, int vida, float ancho, int firmas) {
            super(quien, vida);
            this.firmas = firmas;
            radio = ancho * 0.75F + 0.35F;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 5 == 0) nube(firmas > 0 ? Mota.ORO : Mota.LLAMA_ALMA, 1, quien.position().add(0, quien.getBbHeight() * 0.5, 0), radio * 0.7F, quien.getBbHeight() * 0.3F, 0, 0.02F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, a = presencia(t) * (firmas == 0 && vida - t < 40 ? 0.6F + 0.4F * Mth.sin(t * 0.7F) : 1);
            if (firmas > 0) {
                // dos renglones que giran al revés: cada hermano borra uno
                float alto = quien.getBbHeight();
                p.aro(Pincel.RUNAS, x, y + alto * 0.7F, z, radio, -0.17F, radio, 0.17F, t * 0.05F, Mth.TWO_PI, 2, ORO, a, true);
                if (firmas == 1) p.aro(Pincel.RUNAS, x, y + alto * 0.35F, z, radio * 1.1F, -0.17F, radio * 1.1F, 0.17F, -t * 0.05F, Mth.TWO_PI, 2, BRONCE, a, true);
                p.aro(Pincel.ONDA, x, y + 0.04F, z, radio - 0.1F, 0, radio + 0.3F, 0, -t * 0.04F, Mth.TWO_PI, 3, BRONCE, a * 0.7F, true);
                return;
            }
            p.aro(Pincel.RUNAS, x, y + quien.getBbHeight() * 0.55F, z, radio, -0.16F, radio, 0.16F, t * 0.05F, Mth.TWO_PI, 2, VERDE, a * 0.95F, true);
            p.aro(Pincel.ONDA, x, y + 0.04F, z, radio - 0.1F, 0, radio + 0.3F, 0, -t * 0.04F, Mth.TWO_PI, 3, VERDE_HONDO, a * 0.7F, true);
        }
    }

    /** Le ha tocado el turno: una luz de ventanilla lo sigue a todas partes. */
    /** Primero, un aro que se cierra sobre él como una lente; luego, tres etiquetas que le dan vueltas y el oro que se le escapa. */
    private static final class Precio extends Trazo.Pegado {
        final boolean puesto;
        private final int largo;

        Precio(Entity quien, int vida, boolean puesto) {
            super(quien, vida);
            this.puesto = puesto;
            largo = vida;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (puesto && edad % 5 == 0) nube(Mota.ORO, 1, quien.position().add(0, 1.2, 0), 0.4F, 0.6F, 0.01F, 0.02F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, a = presencia(t);
            if (!puesto) {
                float k = Mth.clamp(t / largo, 0, 1), r = Mth.lerp(k * k, 2.6F, 0.7F);
                p.aro(Pincel.ONDA, x, y + 0.05F, z, r - 0.25F, 0, r, 0, t * 0.05F, Mth.TWO_PI, 4, VERDE, a, true);
                p.aro(Pincel.RUNAS, x, y + 1.1F, z, r * 0.8F, -0.16F, r * 0.8F, 0.16F, -t * 0.08F, Mth.TWO_PI, 3, VERDE, a * 0.8F, true);
                return;
            }
            p.aro(Pincel.ONDA, x, y + 0.04F, z, 0.8F, 0, 1.1F, 0, t * 0.04F, Mth.TWO_PI, 4, 0xFF6A40, a * 0.9F, true);
            for (int i = 0; i < 3; i++) {
                float g = t * 0.05F + i * Mth.TWO_PI / 3, ex = x + Mth.cos(g) * 0.62F, ez = z + Mth.sin(g) * 0.62F, ey = y + 2.35F + 0.06F * Mth.sin(t * 0.13F + i * 2);
                // un sello de oro, con su sombra detrás para que se lea sobre cualquier fondo
                p.casilla(Pincel.BRILLO);
                p.color(0x2A1408, a * 0.8F, false);
                p.cara(ex, ey, ez, 0.3F, 0.3F, 0);
                p.mancha(Pincel.SELLO);
                p.color(0xFFC040, a, true);
                p.cara(ex, ey, ez, 0.22F, 0.22F, 0.3F * Mth.sin(t * 0.1F + i));
                p.casilla(Pincel.GLINT);
                p.color(0xFFC850, a, true);
                p.cara(ex + 0.1F, ey + 0.12F, ez, 0.11F, 0.11F, t * 0.06F + i);
            }
        }
    }

    private static final class Llamado extends Trazo.Pegado {
        Llamado(Entity quien, int vida) { super(quien, vida); }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 6 == 0) nube(Mota.ORO, 1, quien.position().add(0, 2.4, 0), 0.4F, 0.2F, 0, -0.02F, 0.9F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, a = presencia(t);
            p.aro(Pincel.RAYOS, x, y + 0.03F, z, 1.05F, 0, 0.75F, 3.4F, t * 0.02F, Mth.TWO_PI, 2, ORO, a * 0.35F, true);
            p.aro(Pincel.ONDA, x, y + 0.04F, z, 0.9F, 0, 1.25F, 0, -t * 0.05F, Mth.TWO_PI, 4, ORO, a, true);
        }
    }

    /**
     * Las letras del nombre de un hermano, que se le van por un hilo: hacia quien se lo arranca, cada vez con menos letras alrededor,
     * o hacia la lápida donde ha quedado escrito, que se va llenando.
     */
    private static final class Arranque extends Trazo.Pegado {
        private final LivingEntity ladrona;
        private final Vec3 lapida;
        private final int largo;

        Arranque(Entity quien, LivingEntity ladrona, Vec3 lapida, int vida) {
            super(quien, vida);
            this.ladrona = ladrona;
            this.lapida = lapida;
            largo = vida;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (ladrona != null && !ladrona.isAlive()) cesar();
            Vec3 de = quien.position().add(0, 1.1, 0), a = ladrona != null ? ladrona.position().add(0, ladrona.getBbHeight() * 0.7, 0) : lapida.add(0, 1.2, 0), v = a.subtract(de).scale(0.05);
            for (int i = n(ladrona != null ? 1.4F : 0.35F); i > 0; i--) mota(Mota.LLAMA_ALMA, de.x + azar(0.3F), de.y + azar(0.5F), de.z + azar(0.3F), v.x, v.y, v.z, 0.9F);
            if (lapida != null && edad % 4 == 0) nube(Mota.ANIMA, 1, a, 0.4F, 0.5F, 0.01F, 0.02F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t), hecho = Math.min(1, t / largo);
            Vec3 c = cuerpo(quien, p, t), d = ladrona != null ? cuerpo(ladrona, p, t).add(0, ladrona.getBbHeight() * 0.7, 0) : new Vec3(lapida.x - p.cx, lapida.y + 1.2 - p.cy, lapida.z - p.cz);
            if (ladrona != null) p.aro(Pincel.RUNAS, (float) c.x, (float) c.y + 1.1F, (float) c.z, 0.75F, -0.16F, 0.75F, 0.16F, -t * 0.09F, Mth.TWO_PI * (1 - hecho), 2, VERDE, a, true);
            else {
                // cuanto más lleno el renglón, menos le falta para echar a andar
                p.aro(Pincel.RUNAS, (float) d.x, (float) d.y + 0.2F, (float) d.z, 1.0F, -0.2F, 1.0F, 0.2F, t * 0.06F, Mth.TWO_PI * Math.max(0.06F, hecho), 2, hecho > 0.7F ? ORO : VERDE, a, true);
                p.aro(Pincel.RAYOS, (float) d.x, (float) d.y - 1.17F, (float) d.z, 1.1F, 0, 0.7F, 4.5F, t * 0.02F, Mth.TWO_PI, 2, VERDE, a * 0.45F, true);
                p.aro(Pincel.ONDA, (float) c.x, (float) c.y + 0.04F, (float) c.z, 0.5F, 0, 0.85F, 0, -t * 0.06F, Mth.TWO_PI, 3, VERDE_HONDO, a * 0.8F, true);
            }
            for (int i = 0; i < 12; i++) {
                float f = i / 11F;
                PUNTOS[i * 3] = (float) Mth.lerp(f, c.x, d.x);
                PUNTOS[i * 3 + 1] = (float) Mth.lerp(f, c.y + 1.1, d.y) + Mth.sin(f * Mth.PI) * 0.5F + Mth.sin(f * 14 - t * 0.5F) * 0.06F;
                PUNTOS[i * 3 + 2] = (float) Mth.lerp(f, c.z, d.z);
            }
            cinta(p, PUNTOS, 12, ladrona != null ? 0.06F + 0.06F * hecho : 0.05F, VERDE, a * (ladrona != null ? 0.45F + 0.4F * hecho : 0.4F), true);
        }
    }

    /** Un haz de farol, del que mira al mirado, y el cerco a sus pies. Del color del hermano; pálido y roto mientras está abierto. */
    private static final class Mirada extends Trazo.Pegado {
        private final Player visto;
        private final int color;
        private boolean firme;

        Mirada(Entity quien, Player visto, int vida, boolean firme) {
            super(quien, vida);
            this.visto = visto;
            this.firme = firme;
            color = com.nueveabismos.juego.Hermano.de(visto) == com.nueveabismos.juego.Hermano.CAMPANERO ? BRONCE : VERDE;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t) * (firme ? 1 : 0.25F + 0.15F * Mth.sin(t * 1.3F));
            Vec3 c = cuerpo(quien, p, t), d = cuerpo(visto, p, t);
            float alto = quien.getBbHeight();
            for (int i = 0; i < 10; i++) {
                float f = i / 9F;
                PUNTOS[i * 3] = (float) Mth.lerp(f, c.x, d.x);
                PUNTOS[i * 3 + 1] = (float) Mth.lerp(f, c.y + alto * 0.9, d.y + 1.2);
                PUNTOS[i * 3 + 2] = (float) Mth.lerp(f, c.z, d.z);
            }
            cinta(p, PUNTOS, 10, 0.16F, color, a * 0.22F, true);
            cinta(p, PUNTOS, 10, 0.04F, color, a * 0.7F, true);
            p.aro(Pincel.ONDA, (float) d.x, (float) d.y + 0.05F, (float) d.z, 0.55F, 0, 1.05F, 0, t * 0.05F, Mth.TWO_PI, 3, color, a * 0.85F, true);
            // sobre él, el mismo color: a quién no debe esperar
            p.aro(Pincel.RUNAS, (float) c.x, (float) c.y + alto + 0.35F, (float) c.z, 0.55F, -0.13F, 0.55F, 0.13F, t * 0.05F, Mth.TWO_PI, 2, color, a * 0.95F, true);
        }
    }

    /** Lo que une a dos: la gasa entre los que bailan, o la hebra roja que cose a los hermanos, floja cuando están cerca y vibrante cuando tira. */
    private static final class Hebra extends Trazo.Pegado {
        final LivingEntity a;
        private final boolean gasa;
        private final int largo;
        int modo;

        Hebra(Entity quien, LivingEntity a, int vida, boolean gasa, int modo) {
            super(quien, vida);
            this.a = a;
            this.gasa = gasa;
            this.modo = modo;
            largo = vida;
        }

        boolean cesando() { return vida - edad < 3; }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (!a.isAlive()) cesar();
            else if (modo == 1 && edad % 2 == 0) nube(Mota.ORO, 1, quien.position().lerp(a.position(), quien.level().random.nextFloat()).add(0, 1.1, 0), 0.05F, 0.05F, 0.05F, 0.02F, 0.6F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t), d = cuerpo(a, p, t);
            float lejos = (float) c.distanceTo(d), a1 = presencia(t), hasta = modo == 2 ? Math.min(1, t / largo) : 1;
            float comba = gasa ? -0.35F : modo == 1 || modo == 3 ? 0 : -Math.max(0, 6.5F - lejos) * 0.16F, y0 = gasa || modo != 2 ? 1.15F : quien.getBbHeight() * 0.6F;
            if (modo >= 4) {
                hierro(p, c, d, lejos, a1, t);
                return;
            }
            int color = gasa ? 0xF2C8D0 : modo == 3 ? ORO : modo == 1 ? 0xFF5A50 : 0xD8303C;
            for (int i = 0; i < 14; i++) {
                float f = i / 13F * hasta;
                PUNTOS[i * 3] = (float) Mth.lerp(f, c.x, d.x) + (gasa ? Mth.sin(f * 9 + t * 0.2F) * 0.08F : 0);
                PUNTOS[i * 3 + 1] = (float) Mth.lerp(f, c.y + y0, d.y + 1.15) + Mth.sin(f * Mth.PI) * comba + (modo == 1 ? Mth.sin(f * 40 + t * 2.6F) * 0.05F : 0);
                PUNTOS[i * 3 + 2] = (float) Mth.lerp(f, c.z, d.z) + (gasa ? Mth.cos(f * 7 + t * 0.16F) * 0.08F : 0);
            }
            if (gasa) {
                cinta(p, PUNTOS, 14, 0.13F, color, a1 * 0.3F, true);
                return;
            }
            cinta(p, PUNTOS, 14, modo == 1 ? 0.2F : 0.12F, color, a1 * 0.3F, true);
            cinta(p, PUNTOS, 14, 0.05F, color, a1, false);
            if (modo == 2) return;
            // eslabones que corren hacia quien tira de ella
            if (modo == 3) for (int i = 0; i < 9; i++) {
                float f = 1 - (i + t * 0.12F) % 9 / 9;
                p.aro(Pincel.ONDA, (float) Mth.lerp(f, c.x, d.x), (float) Mth.lerp(f, c.y, d.y) + 1.15F, (float) Mth.lerp(f, c.z, d.z), 0.22F, -0.04F, 0.22F, 0.04F, t * 0.1F, Mth.TWO_PI, 1, ORO, a1, true);
            }
            for (Vec3 v : new Vec3[] {c, d}) p.aro(Pincel.ONDA, (float) v.x, (float) v.y + 1.12F, (float) v.z, 0.42F, -0.05F, 0.42F, 0.05F, t * 0.08F, Mth.TWO_PI, 2, color, a1, true);
        }

        /** Grilletes: una cadena que arrastra por el suelo si van cerca y se tensa según se separan. */
        private void hierro(Pincel p, Vec3 c, Vec3 d, float lejos, float a1, float t) {
            boolean tensa = modo == 5;
            float cae = tensa ? 0 : Math.min(0.95F, Math.max(0, 7.5F - lejos) * 0.28F), tiembla = tensa ? 0.03F : 0;
            for (int i = 0; i < 14; i++) {
                float f = i / 13F;
                PUNTOS[i * 3] = (float) Mth.lerp(f, c.x, d.x);
                PUNTOS[i * 3 + 1] = hierroY(f, c, d, cae) + Mth.sin(f * 40 + t * 2.6F) * tiembla;
                PUNTOS[i * 3 + 2] = (float) Mth.lerp(f, c.z, d.z);
            }
            if (tensa) cinta(p, PUNTOS, 14, 0.26F, 0xBFE4FF, a1 * 0.3F, true);
            cinta(p, PUNTOS, 14, 0.13F, 0x20242A, a1 * 0.9F, false);
            cinta(p, PUNTOS, 14, 0.06F, 0xA8B4BE, a1, false);
            int n = Math.min(26, (int) (lejos / 0.38F));
            for (int i = 1; i < n; i++) {
                float f = i / (float) n, r = i % 2 == 0 ? 0.14F : 0.09F;
                p.aro(Pincel.ONDA, (float) Mth.lerp(f, c.x, d.x), hierroY(f, c, d, cae), (float) Mth.lerp(f, c.z, d.z), r, -0.05F, r, 0.05F, 0, Mth.TWO_PI, 1, tensa ? 0xD4ECFA : 0x8C98A2, a1, false);
            }
        }

        private static float hierroY(float f, Vec3 c, Vec3 d, float cae) { return (float) Mth.lerp(f, c.y, d.y) + 1.05F - Mth.sin(f * Mth.PI) * cae; }
    }

    /** Sale disparada, y sigue al enganchado o se recoge si no ha cogido nada. */
    private static final class Cadena extends Trazo.Pegado {
        private final Entity presa;
        private final Vec3 punta;

        Cadena(Entity quien, Entity presa, Vec3 punta, int vida) {
            super(quien, vida);
            this.presa = presa;
            this.punta = punta;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            boolean viva = presa != null && !presa.isRemoved();
            Vec3 d = viva ? cuerpo(presa, p, t) : null;
            float giro = quien.getYRot() * Mth.DEG_TO_RAD, x0 = (float) c.x - Mth.sin(giro) * 0.8F + Mth.cos(giro) * 0.4F, y0 = (float) c.y + 1.7F, z0 = (float) c.z + Mth.cos(giro) * 0.8F + Mth.sin(giro) * 0.4F;
            float x1 = viva ? (float) d.x : (float) (punta.x - p.cx), y1 = viva ? (float) d.y + 1.05F : (float) (punta.y - p.cy), z1 = viva ? (float) d.z : (float) (punta.z - p.cz);
            float sale = Mth.clamp(Math.min(t / 3, (vida - t) / 5), 0, 1);
            for (int i = 0; i < 14; i++) {
                float f = i / 13F * sale;
                PUNTOS[i * 3] = Mth.lerp(f, x0, x1);
                PUNTOS[i * 3 + 1] = Mth.lerp(f, y0, y1) - Mth.sin(f * Mth.PI) * (viva ? 0.08F : 0.3F);
                PUNTOS[i * 3 + 2] = Mth.lerp(f, z0, z1);
            }
            cinta(p, PUNTOS, 14, 0.13F, 0x2A2420, 0.9F, false);
            cinta(p, PUNTOS, 14, 0.07F, 0xB8A898, 1, false);
            float lejos = Mth.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0));
            int eslabones = Math.min(28, (int) (lejos * sale / 0.38F));
            for (int i = 1; i <= eslabones; i++) {
                float f = i * 0.38F / Math.max(0.4F, lejos), y = Mth.lerp(f, y0, y1) - Mth.sin(f * Mth.PI) * (viva ? 0.08F : 0.3F);
                float r = i % 2 == 0 ? 0.13F : 0.08F;
                p.aro(Pincel.ONDA, Mth.lerp(f, x0, x1), y, Mth.lerp(f, z0, z1), r, -0.05F, r, 0.05F, 0, Mth.TWO_PI, 1, 0x8C7C70, 1, false);
            }
            p.color(0xE8E0D8, sale, false);
            p.casilla(Pincel.GLINT);
            p.cara(Mth.lerp(sale, x0, x1), Mth.lerp(sale, y0, y1), Mth.lerp(sale, z0, z1), 0.3F, 0.3F, t * 0.4F);
        }
    }

    /** Hasta dónde llegará cuando reviente; el aro de dentro crece hasta juntarse con el de fuera. */
    private static final class Hinchado extends Trazo.Pegado {
        private final float radio;
        private final int largo;

        Hinchado(Entity quien, int vida, float radio) {
            super(quien, vida);
            this.radio = radio;
            largo = vida;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 3 == 0) nube(Mota.BILIS, 1 + 3F * edad / largo, quien.position().add(0, 1.6, 0), 0.9F, 0.7F, 0.08F, 0.05F, 0.9F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y + 0.05F, z = (float) c.z, k = Mth.clamp(t / largo, 0, 1), a = Math.min(1, t / 4), late = 0.7F + 0.3F * Mth.sin(t * (0.4F + k));
            p.color(0x5A1008, a * (0.25F + 0.35F * k), false);
            p.mancha(Pincel.QUEMADO);
            p.suelo(x, y, z, radio * 1.05F, 0);
            p.aro(Pincel.ONDA, x, y + 0.01F, z, radio - 0.35F, 0, radio, 0, 0, Mth.TWO_PI, 6, 0xFF4A30, a * late, true);
            p.aro(Pincel.ONDA, x, y + 0.02F, z, Math.max(0, radio * k - 0.4F), 0, radio * k, 0, 0, Mth.TWO_PI, 6, 0xFFA040, a * 0.8F, true);
        }
    }

    /** Se le escapa el viento a borbotones: a quién conviene acabar cuanto antes. */
    private static final class Duelo extends Trazo.Pegado {
        private final float radio;

        Duelo(Entity quien, int vida, float ancho) {
            super(quien, vida);
            radio = ancho * 0.6F + 0.4F;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 2 == 0) nube(Mota.LLAMA_ALMA, 1, quien.position().add(0, quien.getBbHeight() * 0.5, 0), radio * 0.7F, 0.6F, 0.02F, 0.06F, 0.9F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, a = presencia(t);
            for (int i = 0; i < 3; i++) p.aro(Pincel.ONDA, x, y + 0.3F + i * 0.65F, z, radio * (1.1F - i * 0.18F), -0.14F, radio * (1.3F - i * 0.18F), 0.14F, t * (0.3F + i * 0.06F), Mth.TWO_PI, 2, 0xF0708A, a * 0.75F, true);
        }
    }

    /** Un lastre que cuelga sobre él, y la cadena que se lo ata al cuello. */
    private static final class Peso extends Trazo.Pegado {
        Peso(Entity quien, int vida) { super(quien, vida); }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad % 5 == 0) nube(Mota.POLVO, 1, quien.position().add(0, 0.1, 0), 0.4F, 0.05F, 0.02F, 0, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t), baja = 0.06F * Mth.sin(t * 0.12F);
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z;
            p.aro(Pincel.ONDA, x, y + 0.04F, z, 0.7F, 0, 1.0F, 0, 0, Mth.TWO_PI, 4, BRONCE, a * 0.8F, true);
            for (int i = 0; i < 3; i++) p.aro(Pincel.RUNAS, x, y + 2.35F + i * 0.26F + baja, z, 0.62F - i * 0.16F, -0.1F, 0.62F - i * 0.16F, 0.1F, t * (i % 2 == 0 ? 0.03F : -0.03F), Mth.TWO_PI, 2, BRONCE, a * 0.9F, true);
        }
    }

    /** El mazo va a caer sobre él: el aro grande no se mueve y es donde lo cubre su hermano; el que se cierra dice cuándo. */
    private static final class Sentencia extends Trazo.Pegado {
        private final float radio;
        private final int largo;

        Sentencia(Entity quien, int vida, float radio) {
            super(quien, vida);
            this.radio = radio;
            largo = vida;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t), k = Mth.clamp(t / largo, 0, 1), cierra = radio * (1 - k);
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z;
            p.aro(Pincel.ONDA, x, y + 0.05F, z, radio - 0.35F, 0, radio, 0, t * 0.03F, Mth.TWO_PI, 6, ORO, a, true);
            p.aro(Pincel.ONDA, x, y + 0.06F, z, cierra, 0, cierra + 0.3F, 0, 0, Mth.TWO_PI, 4, SANGRE, a * 0.95F, true);
            p.aro(Pincel.RAYOS, x, y + 0.03F, z, 0.4F, 0, 0.3F, 5F, -t * 0.03F, Mth.TWO_PI, 2, SANGRE, a * (0.2F + 0.4F * k), true);
        }
    }

    /** Se ve desde toda la sala. Se va llenando mientras los dos platos están a la par. */
    private static final class Plato extends Trazo {
        private final float radio;
        float lleno;

        Plato(Vec3 c, int vida, float radio, float lleno) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
            this.lleno = lleno;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t) * p.visible(px, py, pz, radio);
            p.aro(Pincel.ONDA, px, py + 0.06F, pz, radio - 0.35F, 0, radio, 0, -t * 0.03F, Mth.TWO_PI, 6, ORO, a, true);
            p.aro(Pincel.RAYOS, px, py + 0.05F, pz, radio * 0.9F, 0, radio * 0.6F, 6, t * 0.015F, Mth.TWO_PI, 3, ORO, a * 0.4F, true);
            if (lleno > 0) p.aro(Pincel.RUNAS, px, py + 0.8F, pz, radio, -0.3F, radio, 0.3F, t * 0.04F, Mth.TWO_PI * lleno, 3, VERDE, a, true);
        }
    }

    /** Un anillo que baila en el suelo, como una moneda antes de pararse. */
    private static final class Sortija extends Trazo {
        Sortija(Vec3 c, int vida) { super(c.x, c.y, c.z, vida); }

        @Override void tick(ClientLevel m) { if (edad % 5 == 0) nube(Mota.ORO, 1, new Vec3(x, y + 0.5, z), 0.4F, 0.4F, 0.01F, 0.03F, 0.8F); }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t) * p.visible(px, py, pz, 1.5F), sube = 0.35F + 0.12F * Mth.sin(t * 0.5F);
            p.aro(Pincel.ONDA, px, py + sube, pz, 0.6F, -0.14F, 0.6F, 0.14F, t * 0.3F, Mth.TWO_PI, 1, ORO, a, false);
            p.aro(Pincel.ONDA, px, py + sube, pz, 0.68F, -0.05F, 0.68F, 0.05F, -t * 0.3F, Mth.TWO_PI, 2, BLANCO, a * 0.7F, true);
            p.aro(Pincel.RAYOS, px, py + 0.05F, pz, 0.7F, 0, 0.45F, 3.5F, t * 0.03F, Mth.TWO_PI, 2, ORO, a * 0.5F, true);
            // se va cerrando: cuando llegue al centro, vuelve a su dedo
            float r = 0.7F + 1.6F * Math.max(0, 1 - t / vida);
            p.aro(Pincel.ONDA, px, py + 0.05F, pz, r - 0.16F, 0, r, 0, 0, Mth.TWO_PI, 4, ORO, a * 0.9F, true);
        }
    }

    /** Un arco que se vacía sobre alguien: la paciencia de una novia o, si es el ramo, lo que tarda en pinchar a quien lo lleva. */
    private static final class Cuenta extends Trazo.Pegado {
        private final boolean ramo;
        float queda, lleno;

        Cuenta(Entity quien, int vida, boolean ramo, float queda, float lleno) {
            super(quien, vida);
            this.ramo = ramo;
            this.queda = queda;
            this.lleno = lleno;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (ramo && edad % 3 == 0) nube(Mota.ANIMA, 1, quien.position().add(0, 2.4, 0), 0.3F, 0.2F, 0.01F, 0.01F, 0.5F);
            else if (!ramo && queda < 0.35F && edad % 2 == 0) nube(Mota.SOMBRA, 1, quien.position().add(0, quien.getBbHeight(), 0), 0.3F, 0.2F, 0.02F, 0.03F, 0.7F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t);
            Vec3 c = cuerpo(quien, p, t);
            int color = queda < 0.35F ? (int) t / 4 % 2 == 0 ? 0xFF5A70 : BLANCO : 0xFFA8C0;
            float y = (float) c.y + (ramo ? 0.06F : quien.getBbHeight() + 0.45F);
            if (ramo) {
                p.aro(Pincel.ONDA, (float) c.x, y, (float) c.z, 0.75F, 0, 1.05F, 0, t * 0.02F, Mth.TWO_PI * queda, 3, color, a, true);
                if (lleno > 0) p.aro(Pincel.RUNAS, (float) c.x, (float) c.y + 2.95F, (float) c.z, 0.5F, -0.12F, 0.5F, 0.12F, t * 0.05F, Mth.TWO_PI * lleno, 2, VERDE, a, true);
            } else p.aro(Pincel.ONDA, (float) c.x, y, (float) c.z, 0.6F, -0.09F, 0.6F, 0.09F, t * 0.03F, Mth.TWO_PI * Math.max(0.04F, queda), 3, color, a, true);
        }
    }

    /** Algo va a caer aquí: la sombra se cierra según se acerca. Clara y no roja, que es el color de los golpes que no se paran. */
    /** Lo que ha vomitado: el borde claro dice hasta dónde quema. */
    private static final class Charco extends Trazo {
        private final float radio, giro = AZAR.nextFloat() * Mth.TWO_PI;

        Charco(Vec3 c, int vida, float radio) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
        }

        @Override
        void tick(ClientLevel m) {
            if (edad == 1) estallar(Mota.BILIS, 16, new Vec3(x, y + 0.2, z), 0.2F, 0.1F, 1.3F);
            if (edad % 7 != 0) return;
            float a = AZAR.nextFloat() * Mth.TWO_PI, r = radio * 0.8F * Mth.sqrt(AZAR.nextFloat());
            mota(Mota.BILIS, x + Mth.cos(a) * r, y + 0.05, z + Mth.sin(a) * r, 0, 0.05, 0, 0.9F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = Math.min(1, t / 3) * Mth.clamp((vida - t) / 14, 0, 1) * p.visible(px, py, pz, radio), r = radio * (0.6F + 0.4F * Math.min(1, t / 5));
            p.color(0x8A8C38, a * 0.9F, false);
            p.mancha(Pincel.CHARCO);
            p.suelo(px, py, pz, r * 1.15F, giro);
            p.aro(Pincel.ONDA, px, py + 0.01F, pz, r - 0.22F, 0, r, 0, 0, Mth.TWO_PI, 4, 0xD8E070, a * (0.55F + 0.2F * Mth.sin(t * 0.3F)), false);
        }
    }

    /** La cresta de una ola de oro: se ve venir de lejos y dice dónde hay que saltar. */
    private static final class Ola extends Trazo {
        private final float prisa;
        private final boolean hiere;

        Ola(Vec3 c, int vida, float prisa, boolean hiere) {
            super(c.x, c.y, c.z, vida);
            this.prisa = prisa;
            this.hiere = hiere;
        }

        @Override
        void tick(ClientLevel m) {
            float r = edad * prisa + (hiere ? 0 : 1);
            for (int i = hiere ? 16 : 3; i > 0; i--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI;
                mota(i % 3 == 0 ? Mota.ORO : Mota.MONEDA, x + Mth.cos(a) * r, y + 0.2, z + Mth.sin(a) * r, Mth.cos(a) * prisa * 0.25, 0.12 + AZAR.nextFloat() * 0.12, Mth.sin(a) * prisa * 0.25, 1.3F);
            }
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float r = t * prisa + (hiere ? 0 : 1), a = Mth.clamp((vida - t) / 6, 0, 1) * p.visible(px, py, pz, r);
            if (!hiere) a *= 0.5F;
            // el talud, la cresta y la espuma que deja detrás
            p.aro(Pincel.ONDA, px, py + 0.02F, pz, Math.max(0, r - 1.6F), 0, r, hiere ? 0.95F : 0.2F, 0, Mth.TWO_PI, 6, 0xB8842C, a * 0.8F, false);
            p.aro(Pincel.ONDA, px, py + 0.02F, pz, r, hiere ? 0.95F : 0.2F, r + 0.3F, 0, 0, Mth.TWO_PI, 6, 0xFFE090, a, false);
        }
    }

    private static final class Sombra extends Trazo {
        private final float radio;

        Sombra(Vec3 c, int vida, float radio) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
        }

        @Override
        void tick(ClientLevel m) {
            float a = AZAR.nextFloat() * Mth.TWO_PI, r = radio * Mth.sqrt(AZAR.nextFloat());
            if (edad % 3 == 0) mota(Mota.POLVO, x + Mth.cos(a) * r, y + 3, z + Mth.sin(a) * r, 0, -0.06, 0, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float k = Mth.clamp(t / vida, 0, 1), a = Math.min(1, t / 4) * p.visible(px, py, pz, radio);
            p.color(0x100C10, a * (0.35F + 0.5F * k), false);
            p.mancha(Pincel.QUEMADO);
            p.suelo(px, py, pz, radio * 1.1F, 0);
            p.aro(Pincel.ONDA, px, py + 0.01F, pz, radio - 0.3F, 0, radio, 0, 0, Mth.TWO_PI, 4, 0xE8E0D0, a, false);
            float cierra = radio * (1 - k);
            p.aro(Pincel.ONDA, px, py + 0.02F, pz, cierra, 0, cierra + 0.25F, 0, 0, Mth.TWO_PI, 4, 0xE8E0D0, a * 0.8F, false);
        }
    }

    /** Un vapor verde que solo ve quien lo huele. */
    private static final class Hedor extends Trazo {
        Hedor(Vec3 c, int vida) { super(c.x, c.y, c.z, vida); }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t) * p.visible(px, py, pz, 2);
            for (int h = 0; h < 5; h++) {
                float g = h * Mth.TWO_PI / 5 + t * 0.01F, x0 = px + Mth.cos(g) * 1.3F, z0 = pz + Mth.sin(g) * 1.3F;
                for (int i = 0; i < 10; i++) {
                    float f = i / 9F, onda = t * 0.12F - i * 0.7F + h;
                    PUNTOS[i * 3] = x0 + Mth.sin(onda) * 0.28F * f;
                    PUNTOS[i * 3 + 1] = py + 0.3F + f * 3.6F;
                    PUNTOS[i * 3 + 2] = z0 + Mth.cos(onda) * 0.28F * f;
                }
                cinta(p, PUNTOS, 10, 0.16F, 0x7E9A2C, a * 0.8F, false);
                cinta(p, PUNTOS, 10, 0.07F, 0xC8E060, a * 0.8F, true);
            }
        }
    }

    /** Cinco ánimas dando vueltas alrededor. */
    private static final class Anillo extends Trazo.Pegado {
        private final float radio;

        Anillo(Entity quien, int vida, float radio) {
            super(quien, vida);
            this.radio = radio;
        }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            float a = edad * 0.22F + Mth.TWO_PI * AZAR.nextInt(5) / 5, r = radio * 0.72F;
            nube(Mota.LLAMA_ALMA, 1, quien.position().add(Mth.cos(a) * r, 1, Mth.sin(a) * r), 0.08F, 0.12F, 0.01F, 0.01F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float x = (float) c.x, y = (float) c.y, z = (float) c.z, v = presencia(t), r = radio * 0.72F * Math.min(1, 0.3F + t / 8);
            p.aro(Pincel.ONDA, x, y + 0.04F, z, radio - 0.9F, 0, radio, 0, t * 0.1F, Mth.TWO_PI, 4, VERDE_HONDO, v * 0.7F, true);
            for (int i = 0; i < 5; i++) {
                for (int k = 0; k < 9; k++) {
                    float a = (t - k * 0.55F) * 0.22F + Mth.TWO_PI * i / 5;
                    PUNTOS[k * 3] = x + Mth.cos(a) * r;
                    PUNTOS[k * 3 + 1] = y + 1 + 0.25F * Mth.sin(a * 2);
                    PUNTOS[k * 3 + 2] = z + Mth.sin(a) * r;
                }
                cinta(p, PUNTOS, 9, 0.17F, VERDE, v * 0.85F, true);
                anima(p, PUNTOS[0], PUNTOS[1], PUNTOS[2], 0.27F, edad / 3 + i, v);
            }
        }
    }

    /** Llamas de alma que trepan por el cuerpo. */
    private static final class Furia extends Trazo.Pegado {
        Furia(Entity quien, int vida) { super(quien, vida); }

        @Override
        void tick(ClientLevel m) {
            super.tick(m);
            if (edad == 1) recibir(new Efecto(Efecto.Clase.ESTALLIDO, dueno, (float) x, (float) y, (float) z, 0, 46, 0));
            for (int i = n(1.6F); i > 0; i--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI;
                mota(Mota.LLAMA_ALMA, x + Mth.cos(a) * 0.38, y + AZAR.nextFloat() * 1.5, z + Mth.sin(a) * 0.38, 0, 0.045, 0, 1.15F);
            }
            if (edad % 9 == 0) nube(Mota.ANIMA, 1, quien.position().add(0, 0.9, 0), 0.45F, 0.5F, 0.02F, 0.04F, 0.8F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Vec3 c = cuerpo(quien, p, t);
            float a = presencia(t) * (0.75F + 0.25F * Mth.sin(t * 0.35F));
            p.aro(Pincel.ONDA, (float) c.x, (float) c.y + 0.03F, (float) c.z, 0.25F, 0, 0.95F, 0, t * 0.08F, Mth.TWO_PI, 3, VERDE, a * 0.8F, true);
        }
    }

    /** Agujero con labios de brasa del que asoman manos. */
    private static final class Fosa extends Trazo {
        private final float radio;

        Fosa(Vec3 c, int vida, float radio) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
        }

        private void dentro(Mota m, float parte, float sube, float escala) {
            float a = AZAR.nextFloat() * Mth.TWO_PI, r = radio * parte * Mth.sqrt(AZAR.nextFloat());
            mota(m, x + Mth.cos(a) * r, y + 0.03, z + Mth.sin(a) * r, 0, sube, 0, escala);
        }

        @Override
        void tick(ClientLevel m) {
            if (vida - edad < 12) return;
            if (edad > 4 && edad % 2 == 0) for (int i = n(0.5F + radio * 0.16F); i > 0; i--) dentro(Mota.MANO, 0.78F, 0, 1.1F);
            for (int i = n(0.8F); i > 0; i--) dentro(Mota.SOMBRA, 0.9F, 0.035F, 1.4F);
            for (int i = n(0.5F); i > 0; i--) dentro(Mota.BRASA, 0.95F, 0.05F, 1.2F);
            if (edad % 14 == 0) for (int i = n(1); i > 0; i--) dentro(Mota.ANIMA, 0.6F, 0.05F, 1.1F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = Mth.clamp((vida - t) / 8, 0, 1) * p.visible(px, py, pz, radio), abre = Math.min(1, t / 7);
            abre = abre * (2 - abre) * Mth.clamp((vida - t) / 6, 0.2F, 1);
            p.color(BLANCO, a, false);
            p.mancha(Pincel.FOSA);
            p.suelo(px, py, pz, radio * 1.16F * abre, t * 0.012F);
            p.aro(Pincel.ONDA, px, py + 0.01F, pz, radio * 0.72F * abre, 0, radio * 1.02F * abre, 0, -t * 0.03F, Mth.TWO_PI, 4, SANGRE, a * (0.6F + 0.3F * Mth.sin(t * 0.3F)), true);
        }
    }

    /** Brasas que caen sobre un círculo. */
    private static final class Lluvia extends Trazo {
        private static final int TRAZAS = 14;
        private final float radio;

        Lluvia(Vec3 c, int vida, float radio) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
        }

        /** Cada traza cae una y otra vez, siempre en un sitio distinto. */
        private static float azarDe(int i, int vuelta, int que) {
            float s = Mth.sin(i * 12.99F + vuelta * 78.23F + que * 37.7F) * 437.58F;
            return s - Mth.floor(s);
        }

        @Override
        void tick(ClientLevel m) {
            if (vida - edad < 8) return;
            for (int k = n(1.7F); k > 0; k--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI, r = radio * Mth.sqrt(AZAR.nextFloat());
                double bx = x + Mth.cos(a) * r, bz = z + Mth.sin(a) * r;
                mota(Mota.LLAMA, bx, y + 0.12, bz, 0, 0.02, 0, 0.9F);
                mota(Mota.BRASA, bx, y + 0.1, bz, azar(0.05F), 0.07, azar(0.05F), 1);
            }
            for (int k = n(0.7F); k > 0; k--) mota(Mota.CENIZA, x + azar(radio), y + 2.5 + azar(1.5F), z + azar(radio), 0, -0.05, 0, 1.4F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float v = presencia(t), a = v * p.visible(px, py, pz, radio);
            p.color(BLANCO, a * 0.8F, false);
            p.mancha(Pincel.QUEMADO);
            p.suelo(px, py, pz, radio * 1.05F, x == 0 ? 0 : (float) x);
            p.aro(Pincel.ONDA, px, py + 0.01F, pz, radio - 0.55F, 0, radio, 0, t * 0.02F, Mth.TWO_PI, 6, FUEGO, v * 0.9F, true);
            p.casilla(Pincel.CHISPA);
            for (int i = 0; i < TRAZAS; i++) {
                float vuelo = t / 7 + i / (float) TRAZAS;
                int vuelta = Mth.floor(vuelo);
                float f = vuelo - vuelta, g = azarDe(i, vuelta, 0) * Mth.TWO_PI, r = radio * Mth.sqrt(azarDe(i, vuelta, 1));
                float gx = px + Mth.cos(g) * r + (1 - f) * 0.9F, gy = py + 0.3F + (1 - f) * 5.2F, gz = pz + Mth.sin(g) * r;
                p.color(FUEGO, v * Math.min(1, f * 4) * p.visible(gx, gy, gz, 0.3F), true);
                // la punta del dibujo va por delante: cae algo inclinada
                float lx = p.derecha.x * 0.10F, lz = p.derecha.z * 0.10F;
                p.eje(gx, gy, gz, lx, 0, lz, -0.075F, -0.42F, 0);
            }
        }
    }

    /** Flechas que salen todas de un lado, suben, caen seguidas y se quedan clavadas un rato. */
    private static final class Saetas extends Trazo {
        private static final int CUANTAS = 120, SIGUEN = 42, CLAVADAS = 40;
        private static final float LEJOS = 46, SUBE = 17;
        private final int tarda;
        private final float radio, lado;

        Saetas(Vec3 c, int tarda, float radio, float lado) {
            super(c.x, c.y, c.z, tarda + SIGUEN + CLAVADAS);
            this.tarda = tarda;
            this.radio = radio;
            this.lado = lado;
        }

        @Override
        void tick(ClientLevel m) {
            if (edad > tarda && edad < tarda + SIGUEN && edad % 2 == 0) mota(Mota.POLVO, x + azar(radio), y + 0.1, z + azar(radio), 0, 0.02, 0, 0.7F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            p.casilla(Pincel.CHISPA);
            for (int i = 0; i < CUANTAS; i++) {
                float sale = i * SIGUEN / (float) CUANTAS, f = (t - sale) / tarda;
                if (f <= 0) continue;
                float g = Lluvia.azarDe(i, 3, 0) * Mth.TWO_PI, r = radio * Mth.sqrt(Lluvia.azarDe(i, 3, 1));
                float gx = px + Mth.cos(g) * r, gz = pz + Mth.sin(g) * r, gy = py + 0.35F, ex = -lado * 0.5F, ey = -0.85F, a = Math.min(1, (vida - t) / 12);
                if (f < 1) {
                    float q = 1 - f;
                    gx += lado * LEJOS * q;
                    gy += 4 * SUBE * f * q + 5 * q;
                    // la punta va hacia donde vuela
                    float vy = 4 * SUBE * (1 - 2 * f) - 5, l = Mth.sqrt(LEJOS * LEJOS + vy * vy);
                    ex = -lado * LEJOS / l;
                    ey = vy / l;
                }
                p.color(f < 1 ? 0xF0DCB4 : 0xA8927A, a * p.visible(gx, gy, gz, 0.3F), false);
                p.eje(gx, gy, gz, p.derecha.x * 0.12F, 0, p.derecha.z * 0.12F, ex * 0.85F, ey * 0.85F, 0);
            }
        }
    }

    /** Suelo ardiendo. */
    private static final class Rescoldo extends Trazo {
        private final float radio;

        Rescoldo(Vec3 c, int vida, float radio) {
            super(c.x, c.y, c.z, vida);
            this.radio = radio;
        }

        @Override
        void tick(ClientLevel m) {
            if (vida - edad < 6) return;
            for (int k = n(2.6F); k > 0; k--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI, r = radio * Mth.sqrt(AZAR.nextFloat());
                mota(AZAR.nextInt(4) == 0 ? Mota.BRASA : Mota.LLAMA, x + Mth.cos(a) * r, y + 0.16, z + Mth.sin(a) * r, 0, 0.03, 0, 1.35F);
            }
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            p.color(BLANCO, presencia(t) * p.visible(px, py, pz, radio), false);
            p.mancha(Pincel.QUEMADO);
            p.suelo(px, py, pz, radio * 1.1F, (float) z);
            p.aro(Pincel.ONDA, px, py + 0.01F, pz, radio - 0.5F, 0, radio, 0, -t * 0.02F, Mth.TWO_PI, 4, FUEGO, presencia(t) * 0.55F, true);
        }
    }

    /** Brasero encendido: las llamas menguan y se ve cuánto le queda. */
    private static final class Fuego extends Trazo {
        Fuego(Vec3 c, int vida) { super(c.x, c.y, c.z, vida); }

        @Override
        void tick(ClientLevel m) {
            var s = m.getBlockState(BlockPos.containing(x, y - 0.6, z));
            if (edad > 10 && !(s.is(Registros.BRASERO.get()) && s.getValue(Brasero.ENCENDIDO))) {
                vida = 0;
                return;
            }
            float queda = 1 - edad / (float) vida;
            nube(Mota.LLAMA, 0.5F + 1.6F * queda, new Vec3(x, y, z), 0.24F, 0.08F, 0.01F, 0.035F, 1 + 1.3F * queda);
            if (edad % 5 == 0) nube(Mota.BRASA, 1, new Vec3(x, y, z), 0.2F, 0.1F, 0.03F, 0.06F, 1.2F);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float r = 0.5F + 0.7F * (1 - t / vida);
            p.color(FUEGO, 0.55F * p.visible(px, py, pz, r) * (0.9F + 0.1F * Mth.sin(t * 0.9F)), true);
            p.casilla(Pincel.BRILLO);
            p.cara(px, py + 0.15F, pz, r, r, 0);
        }
    }

    /** Columna de luz del final de un nivel. */
    private static final class Salida extends Trazo {
        Salida(Vec3 c, int vida) { super(c.x, c.y, c.z, vida); }

        @Override
        void tick(ClientLevel m) { if (edad % 3 == 0) nube(Mota.ORO, 1, new Vec3(x, y + 1.2, z), 1, 1.1F, 0.004F, 0.03F, 1.2F); }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t), s = 0.88F + 0.12F * Mth.sin(t * 0.08F);
            p.aro(Pincel.RAYOS, px, py, pz, 1.3F, 6, 1.45F, 0.02F, t * 0.008F, Mth.TWO_PI, 2, ORO, a * 0.55F * s, true);
            p.aro(Pincel.RAYOS, px, py, pz, 0.8F, 4.6F, 0.9F, 0.02F, -t * 0.012F, Mth.TWO_PI, 2, BLANCO, a * 0.35F * s, true);
            p.color(ORO, a * 0.8F * p.visible(px, py, pz, 1.8F), true);
            p.mancha(Pincel.SELLO);
            p.suelo(px, py + 0.03F, pz, 1.8F, t * 0.01F);
        }
    }

    /** Un cono de luz que baja de muy arriba y sigue a quien le toca: frío el de Daniel, dorado el de David. */
    private static final class Foco extends Trazo {
        private static final float ALTO = 13;
        private final float r;
        private final int color;
        private double desdeX, desdeY, desdeZ, vaX, vaY, vaZ;
        private int movido;
        private boolean lleno;

        Foco(Vec3 c, int vida, float r, boolean frio) {
            super(c.x, c.y, c.z, vida);
            this.r = r;
            color = frio ? 0x9AD4FF : ORO;
            desdeX = vaX = c.x;
            desdeY = vaY = c.y;
            desdeZ = vaZ = c.z;
        }

        void ir(Vec3 a, int ticks, boolean lleno) {
            desdeX = x;
            desdeY = y;
            desdeZ = z;
            vaX = a.x;
            vaY = a.y;
            vaZ = a.z;
            movido = edad;
            vida = edad + ticks;
            this.lleno = lleno;
        }

        @Override
        void tick(ClientLevel m) {
            double k = Mth.clamp((edad - movido + 1) / 5.0, 0, 1);
            x = Mth.lerp(k, desdeX, vaX);
            y = Mth.lerp(k, desdeY, vaY);
            z = Mth.lerp(k, desdeZ, vaZ);
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float a = presencia(t) * (lleno ? 1 : 0.6F + 0.25F * Mth.sin(t * 0.4F));
            p.aro(Pincel.RAYOS, px, py, pz, 0.35F, ALTO, r, 0.02F, t * 0.004F, Mth.TWO_PI, 3, color, a * 0.5F, true);
            p.aro(Pincel.RAYOS, px, py, pz, 0.2F, ALTO, r * 0.6F, 0.02F, -t * 0.006F, Mth.TWO_PI, 2, BLANCO, a * 0.25F, true);
            p.aro(Pincel.ONDA, px, py + 0.04F, pz, r * 0.82F, 0, r, 0, 0, Mth.TWO_PI, 3, color, a * 0.9F, true);
            p.color(color, a * 0.55F * p.visible(px, py, pz, r), true);
            p.casilla(Pincel.BRILLO);
            p.suelo(px, py + 0.03F, pz, r * 1.35F, 0);
        }
    }

    /** Grieta que corre hacia delante. */
    private static final class Surco extends Trazo {
        private static final float PASO = 0.95F;
        private final float giro, alcance;
        private float r = 0.9F;

        Surco(Vec3 c, float giro, float alcance) {
            super(c.x, c.y, c.z, 20);
            this.giro = giro;
            this.alcance = alcance;
        }

        @Override
        void tick(ClientLevel m) {
            if (r > alcance) {
                vida = 0;
                return;
            }
            float a = giro * Mth.DEG_TO_RAD, dx = -Mth.sin(a), dz = Mth.cos(a);
            Vec3 q = new Vec3(x + dx * r, y, z + dz * r);
            float ancho = 0.75F + 0.12F * r;
            mancha(q, 150, Pincel.GRIETA, ancho, BLANCO, 0.95F, 2, false);
            trazo(new Trazo.Aro(q, 7, Pincel.ONDA, 3, 0.2F, ancho * 1.25F, 0.6F, 0, BRONCE, 0.75F, true));
            for (int i = n(5); i > 0; i--) levantar(q.x + azar(ancho * 0.6F), y, q.z + azar(ancho * 0.6F), dx * 0.10F, dz * 0.10F);
            r += PASO;
        }

        @Override void pintar(Pincel p, float t, float px, float py, float pz) {}
    }

    /** Alma que sale despedida hacia un lado y después corre hacia su dueño. */
    static final class Vuelo extends Trazo {
        private static final int VUELO = 22;
        private final Vec3 lado;
        private final int destino;

        private Vuelo(Vec3 desde, Vec3 lado, int destino, int espera) {
            super(desde.x, desde.y, desde.z, VUELO);
            this.lado = lado;
            this.destino = destino;
            edad = -espera;
        }

        @Override
        void tick(ClientLevel m) {
            Entity o = m.getEntity(destino);
            if (o == null) vida = 0;
            else if (edad == vida - 1) {
                Vec3 pecho = o.position().add(0, 1.1, 0);
                estallar(Mota.LLAMA_ALMA, 2, pecho, 0.05F, 0.03F, 0.8F);
                nube(Mota.ORO, 1, pecho, 0.2F, 0.2F, 0.02F, 0.03F, 0.8F);
            }
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            Entity o = mundo.getEntity(destino);
            if (o == null) return;
            Vec3 c = cuerpo(o, p, t).add(0, 1.1, 0);
            for (int k = 0; k < 9; k++) {
                float f = Math.max(0, t - k * 0.5F) / VUELO, g = f * f, h = Mth.sin(f * Mth.PI);
                PUNTOS[k * 3] = (float) (Mth.lerp(g, px, c.x) + lado.x * h);
                PUNTOS[k * 3 + 1] = (float) (Mth.lerp(g, py, c.y) + lado.y * h);
                PUNTOS[k * 3 + 2] = (float) (Mth.lerp(g, pz, c.z) + lado.z * h);
            }
            cinta(p, PUNTOS, 9, 0.10F, VERDE, 0.9F, true);
            anima(p, PUNTOS[0], PUNTOS[1], PUNTOS[2], 0.17F, edad / 3 + destino, 1);
        }
    }

    static void volar(Vec3 desde, Vec3 lado, int destino, int espera) { if (mundo != null) trazo(new Vuelo(desde, lado, destino, espera)); }

    // --- Rastros de lo que vuela -----------------------------------------------------------

    /** Últimas posiciones de algo que vuela, la más nueva primero. */
    private static final class Rastro {
        static final int LARGO = 9;
        final double[] xyz = new double[LARGO * 3];
        final Entity quien;
        int cuantos, apaga;

        Rastro(Entity quien) { this.quien = quien; }

        boolean tick() {
            if (quien.isRemoved()) return ++apaga > 5;
            System.arraycopy(xyz, 0, xyz, 3, (LARGO - 1) * 3);
            xyz[0] = quien.getX();
            xyz[1] = quien.getY() + quien.getBbHeight() / 2;
            xyz[2] = quien.getZ();
            cuantos = Math.min(LARGO, cuantos + 1);
            return false;
        }

        void pintar(Pincel p, float parcial) {
            int desde = quien.isRemoved() ? apaga : 1;
            int k = 0;
            if (!quien.isRemoved()) {
                Vec3 v = quien.getPosition(parcial);
                k = punto(p, 0, v.x, v.y + quien.getBbHeight() / 2, v.z);
            }
            for (int i = desde; i < cuantos; i++) k = punto(p, k, xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
            float ancho = 0.12F, alfa = 0.8F;
            int color = VERDE;
            if (quien instanceof Proyectil o) {
                switch (o.clase()) {
                    case ANIMA -> ancho = 0.17F;
                    case ANIMA_GRANDE -> ancho = 0.42F;
                    case FILO -> ancho = 0.5F;
                    case FLECHA -> {
                        ancho = 0.06F;
                        color = 0xFFC080;
                    }
                    case EXPLOSIVA -> {
                        ancho = 0.15F;
                        color = FUEGO;
                    }
                    case PERFORANTE -> {
                        ancho = 0.2F;
                        color = 0xFFD890;
                    }
                }
            } else if (quien instanceof SegadoraLanzada) ancho = 0.45F;
            if (k > 1) cinta(p, PUNTOS, k, ancho, color, alfa * (1 - apaga / 6F), true);
        }

        private int punto(Pincel p, int k, double x, double y, double z) {
            PUNTOS[k * 3] = (float) (x - p.cx);
            PUNTOS[k * 3 + 1] = (float) (y - p.cy);
            PUNTOS[k * 3 + 2] = (float) (z - p.cz);
            return k + 1;
        }
    }

    private static void seguir(Entity e) {
        if (e instanceof Proyectil o) {
            RASTROS.computeIfAbsent(e.getId(), i -> new Rastro(e));
            Vec3 c = e.position().add(0, e.getBbHeight() / 2, 0);
            switch (o.clase()) {
                case ANIMA -> nube(Mota.LLAMA_ALMA, 0.5F, c, 0.08F, 0.08F, 0.01F, 0, 0.8F);
                case ANIMA_GRANDE -> nube(Mota.LLAMA_ALMA, 2.2F, c, 0.4F, 0.4F, 0.02F, 0.01F, 1.3F);
                case EXPLOSIVA, PERFORANTE -> nube(Mota.LLAMA, 1.6F, c, 0.06F, 0.06F, 0.02F, 0, 0.9F);
                case FLECHA -> nube(Mota.BRASA, 1, c, 0.04F, 0.04F, 0.01F, 0, 0.9F);
                default -> {}
            }
        } else if (e instanceof Piedra) {
            nube(Mota.POLVO, 0.5F, e.position(), 0.1F, 0.1F, 0.01F, 0, 0.7F);
            nube(Mota.LLAMA_ALMA, 0.9F, e.position(), 0.12F, 0.12F, 0.01F, 0, 0.8F);
        } else if (e instanceof SegadoraLanzada s && s.estado() != SegadoraLanzada.CLAVADA) RASTROS.computeIfAbsent(e.getId(), i -> new Rastro(e));
        else if (e instanceof FarolPuesto) {
            for (int i = n(0.9F); i > 0; i--) {
                float a = AZAR.nextFloat() * Mth.TWO_PI, r = FarolPuesto.RADIO * (0.4F + 0.6F * Mth.sqrt(AZAR.nextFloat()));
                mota(AZAR.nextInt(5) == 0 ? Mota.ANIMA : Mota.LLAMA_ALMA, e.getX() + Mth.cos(a) * r, e.getY() + 0.1, e.getZ() + Mth.sin(a) * r, 0, 0.03, 0, 0.9F);
            }
        } else if (e instanceof EnemigoAbismo x && (x.surgiendo() || x.deathTime > x.ticksMuerte() / 2)) {
            // la tierra se abre para dejarlos salir y para tragárselos
            float r = x.getBbWidth() * 0.6F;
            nube(Mota.POLVO, 0.5F, x.position().add(0, 0.1, 0), r, 0.05F, 0.03F, 0.03F, 1.1F);
            if (x.surgiendo()) nube(Mota.ESQUIRLA, 0.6F, x.position().add(0, 0.05, 0), r, 0.02F, 0.05F, 0.14F, 0.9F);
            else nube(Mota.LLAMA_ALMA, 0.8F, x.position().add(0, 0.25, 0), r, 0.1F, 0.01F, 0.05F, 1);
        } else if (e instanceof EnemigoAbismo x && x.marcado() && x.isAlive() && x.tickCount % 3 == 0) {
            mota(Mota.LLAMA_ALMA, x.getRandomX(0.6), x.getY(0.2 + AZAR.nextFloat() * 0.7), x.getRandomZ(0.6), 0, 0.03, 0, 1);
        }
    }

    private static void pintarEntidad(Pincel p, Entity e, float parcial) {
        Vec3 v = e.getPosition(parcial);
        float x = (float) (v.x - p.cx), y = (float) (v.y - p.cy), z = (float) (v.z - p.cz), t = e.tickCount + parcial;
        if (e instanceof FarolPuesto) {
            float a = Math.min(1, t / 6) * Mth.clamp((FarolPuesto.DURACION - t) / 10, 0.3F, 1) * p.visible(x, y, z, FarolPuesto.RADIO);
            p.color(VERDE, a * 0.75F, true);
            p.mancha(Pincel.CIRCULO);
            p.suelo(x, y + 0.03F, z, FarolPuesto.RADIO * 1.05F * Math.min(1, 0.4F + t / 10), t * 0.01F);
            p.color(VERDE_HONDO, a * 0.7F, true);
            p.casilla(Pincel.BRILLO);
            p.cara(x, y + 0.6F, z, 1.3F, 1.3F, 0);
        } else if (e instanceof Proyectil o) {
            y += e.getBbHeight() / 2;
            switch (o.clase()) {
                case ANIMA -> anima(p, x, y, z, 0.30F, e.tickCount / 2, 1);
                case ANIMA_GRANDE -> anima(p, x, y, z, 0.72F * (1 + 0.08F * Mth.sin(t * 0.9F)), e.tickCount / 2, 1);
                case FILO -> {
                    // tumbado y algo ladeado, con el corte por delante
                    float g = Mth.rotLerp(parcial, e.yRotO, e.getYRot()) * Mth.DEG_TO_RAD, s = Mth.sin(g), c = Mth.cos(g);
                    p.color(VERDE, p.visible(x, y, z, 1), true);
                    p.casilla(Pincel.FILO);
                    p.eje(x, y, z, -c * 1.3F, 0.4F, -s * 1.3F, -s * 1.1F, 0, c * 1.1F);
                    p.eje(x, y + 0.03F, z, -c * 1.05F, 0.32F, -s * 1.05F, -s * 0.85F, 0, c * 0.85F);
                }
                default -> {
                    float r = o.clase() == Proyectil.Clase.FLECHA ? 0.16F : 0.42F;
                    p.color(FUEGO, p.visible(x, y, z, r), true);
                    p.casilla(Pincel.BRILLO);
                    p.cara(x, y, z, r, r, 0);
                }
            }
        }
    }

    // --- Estela de las armas ---------------------------------------------------------------

    /** Camino del filo durante un golpe: dos bordes por muestra, y cuándo se tomó. */
    private static final class Tajo {
        static final int MUESTRAS = 40;
        static final float DURA = 3.6F;
        final double[] xyz = new double[MUESTRAS * 6];
        final float[] cuando = new float[MUESTRAS];
        int cuantas, color;

        void tomar(double ax, double ay, double az, double bx, double by, double bz, float ahora) {
            if (cuantas > 0 && ahora - cuando[0] < 0.12F) return;
            int n = Math.min(cuantas, MUESTRAS - 1);
            System.arraycopy(xyz, 0, xyz, 6, n * 6);
            System.arraycopy(cuando, 0, cuando, 1, n);
            xyz[0] = ax;
            xyz[1] = ay;
            xyz[2] = az;
            xyz[3] = bx;
            xyz[4] = by;
            xyz[5] = bz;
            cuando[0] = ahora;
            cuantas = n + 1;
        }

        /** Curva suave por las muestras: a pocos fotogramas el arco sigue siendo redondo. */
        private float en(int i, float f, int k) {
            double a = xyz[Math.max(0, i - 1) * 6 + k], b = xyz[i * 6 + k], c = xyz[Math.min(cuantas - 1, i + 1) * 6 + k], d = xyz[Math.min(cuantas - 1, i + 2) * 6 + k];
            // relativo a b: así las cuentas no pierden precisión lejos del origen
            a -= b;
            c -= b;
            d -= b;
            return (float) (0.5 * ((c - a) * f + (2 * a + 4 * c - d) * f * f + (-a - 3 * c + d) * f * f * f));
        }

        /** Cuanto más ha corrido la punta entre dos muestras, en más tramos se parte la curva. */
        private int pasos(int i) {
            double x = xyz[i * 6 + 3] - xyz[i * 6 + 9], y = xyz[i * 6 + 4] - xyz[i * 6 + 10], z = xyz[i * 6 + 5] - xyz[i * 6 + 11];
            return Mth.clamp((int) (Math.sqrt(x * x + y * y + z * z) / 0.22) + 1, 1, 8);
        }

        void pintar(Pincel p, float ahora) {
            while (cuantas > 0 && ahora - cuando[cuantas - 1] > DURA + 1) cuantas--;
            float[] antes = new float[6], este = new float[6];
            float uAntes = 0;
            int tAntes = 0;
            for (int i = 0; i < cuantas - 1; i++) {
                // un hueco grande separa dos golpes distintos
                boolean corte = cuando[i] - cuando[i + 1] > 2.5F;
                int pasos = corte ? 0 : pasos(i);
                for (int s = i == 0 || uAntes < 0 ? 0 : 1; s <= pasos; s++) {
                    float f = s / (float) Math.max(1, pasos), u = (ahora - Mth.lerp(f, cuando[i], cuando[i + 1])) / DURA;
                    for (int k = 0; k < 6; k++) este[k] = (float) (xyz[i * 6 + k] - (k % 3 == 0 ? p.cx : k % 3 == 1 ? p.cy : p.cz)) + en(i, f, k);
                    int t = p.tinta(color, 0.9F * p.visible(este[3], este[4], este[5], 0), true);
                    if (s > 0 && u < 1) {
                        p.banda(Pincel.ESTELA, Mth.clamp(uAntes, 0, 1), Mth.clamp(u, 0, 1));
                        p.tramo(antes[3], antes[4], antes[5], antes[0], antes[1], antes[2], tAntes, este[3], este[4], este[5], este[0], este[1], este[2], t);
                    }
                    System.arraycopy(este, 0, antes, 0, 6);
                    uAntes = u;
                    tAntes = t;
                }
                if (corte) uAntes = -1;
            }
        }
    }

    private static boolean deja(Movimiento m, float t) {
        if (m == Movimiento.REMATE) return t > m.golpe - 3 && t < m.golpe + 2;
        if (m.alcance <= 0 || m.esPuno() || m == Movimiento.EMPUJON) return false;
        return m == Movimiento.CARGADO || m == Movimiento.CARGADO2 ? t > 3 && t < 14 : t > m.golpe - 2.6F && t < m.golpe + 2.2F;
    }

    /** Se llama al dibujar el arma en la mano: anota por dónde pasa su filo. */
    public static void filo(Player j, ItemStack objeto, PoseStack pose) {
        Arma arma = Arma.de(objeto);
        Minecraft mc = Minecraft.getInstance();
        if (arma == null || mundo == null || j.level() != mundo) return;
        float parcial = mc.getTimer().getGameTimeDeltaPartialTick(true);
        if (!deja(AnimacionJugador.movimiento(j), AnimacionJugador.tiempo(j, j.tickCount + parcial))) return;
        Tajo tajo = TAJOS.computeIfAbsent(j.getId(), i -> new Tajo());
        tajo.color = arma == Arma.BADAJO ? BRONCE : arma == Arma.ARCO ? FUEGO : VERDE;
        pose.pushPose();
        ItemTransform vista = mc.getItemRenderer().getModel(objeto, mundo, j, j.getId()).getTransforms().getTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        vista.apply(false, pose);
        pose.translate(-0.5F, -0.5F, -0.5F);
        // base y punta de la parte que corta, en píxeles del modelo
        Vector3f a = new Vector3f(8, arma == Arma.FAROL ? 2 : 10, 8).div(16), b = (switch (arma) {
            case SEGADORA -> new Vector3f(3, 29, 8);
            case BADAJO -> new Vector3f(8, 31, 8);
            case FAROL -> new Vector3f(8, -10, 8);
            case ARCO -> new Vector3f(13, 29, 8);
        }).div(16);
        pose.last().pose().transformPosition(a);
        pose.last().pose().transformPosition(b);
        pose.popPose();
        Vec3 c = mc.gameRenderer.getMainCamera().getPosition();
        tajo.tomar(a.x + c.x, a.y + c.y, a.z + c.z, b.x + c.x, b.y + c.y, b.z + c.z, reloj + parcial);
    }

    /** En primera persona no se ve el cuerpo: el golpe deja su arco delante de los ojos. */
    private static final class Arco extends Trazo {
        private final Vec3 frente, lado;
        private final float radio, abre;
        private final int color;

        Arco(Player j, Movimiento m, int color, int espera) {
            super(j.getX(), j.getEyeY() - 0.35, j.getZ(), 5);
            boolean vertical = m.arco <= 100;
            frente = Vec3.directionFromRotation(0, j.getYRot());
            boolean zurdo = m == Movimiento.LIGERO2 || m == Movimiento.BADAJO2;
            lado = vertical ? new Vec3(-frente.z * 0.45, 0.9, frente.x * 0.45) : new Vec3(-frente.z, -0.25, frente.x).scale(zurdo ? -1 : 1);
            if (vertical) {
                // a un lado de los ojos: visto justo de canto no se vería
                x -= frente.z * 0.4;
                z += frente.x * 0.4;
            }
            // por delante de quien recibe el golpe, para que no lo tape
            radio = 1.75F;
            abre = vertical ? 1.9F : 2.3F;
            this.color = color;
            edad = -espera;
        }

        @Override
        void pintar(Pincel p, float t, float px, float py, float pz) {
            float cabeza = Math.min(1, t / 2.2F), alfa = 1 - Math.max(0, t - 2) / 3;
            int n = 14;
            for (int i = 0; i < n; i++) {
                float u0 = i / (float) n, u1 = (i + 1) / (float) n;
                p.banda(Pincel.ESTELA, u0, u1);
                float a0 = abre * (0.5F - cabeza * (1 - u0)), a1 = abre * (0.5F - cabeza * (1 - u1));
                int tinta = p.tinta(color, alfa * 0.6F, true);
                Vec3 q0 = frente.scale(Mth.cos(a0)).add(lado.scale(Mth.sin(a0))), q1 = frente.scale(Mth.cos(a1)).add(lado.scale(Mth.sin(a1)));
                float r = radio, d = radio * 0.68F;
                p.tramo((float) (px + q0.x * r), (float) (py + q0.y * r), (float) (pz + q0.z * r), (float) (px + q0.x * d), (float) (py + q0.y * d), (float) (pz + q0.z * d), tinta,
                        (float) (px + q1.x * r), (float) (py + q1.y * r), (float) (pz + q1.z * r), (float) (px + q1.x * d), (float) (py + q1.y * d), (float) (pz + q1.z * d), tinta);
            }
        }
    }

    /** El jugador empieza un movimiento. */
    static void alMoverse(Player j, Movimiento m, float rapidez) {
        Arma arma = Arma.de(j);
        if (arma == null || mundo == null || !deja(m, m.golpe) || j != Minecraft.getInstance().player || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        trazo(new Arco(j, m, arma == Arma.BADAJO ? BRONCE : arma == Arma.ARCO ? FUEGO : VERDE, Math.max(0, Math.round((m.golpe - 2) / rapidez))));
    }

    // --- Partículas de Minecraft -----------------------------------------------------------

    /** Dentro del juego ninguna se dibuja: las que tienen equivalente propio lo usan. Devuelve si la ha sustituido. */
    public static boolean sustituir(ParticleOptions que, double x, double y, double z, double vx, double vy, double vz) {
        ClientLevel m = Minecraft.getInstance().level;
        if (m == null || !Partida.es(m)) return false;
        if (m != mundo) return true;
        ParticleType<?> t = que.getType();
        if (t == ParticleTypes.SOUL_FIRE_FLAME) mota(Mota.LLAMA_ALMA, x, y, z, vx, vy, vz, 0.8F);
        else if (t == ParticleTypes.SOUL) mota(Mota.ANIMA, x, y, z, vx, vy, vz, 0.8F);
        else if (t == ParticleTypes.FLAME || t == ParticleTypes.SMALL_FLAME) mota(Mota.LLAMA, x, y, z, vx, vy, vz, 0.8F);
        else if (t == ParticleTypes.SMOKE || t == ParticleTypes.LARGE_SMOKE) mota(Mota.HUMO, x, y, z, vx, vy, vz, 0.5F);
        else if (t == ParticleTypes.ASH || t == ParticleTypes.WHITE_ASH) mota(Mota.CENIZA, x, y, z, azar(0.02F), -0.02, azar(0.02F), 0.8F);
        // solo las piden las escenas
        else if (t == ParticleTypes.CLOUD && vx * vx + vz * vz > 0.1) mota(Mota.VIENTO, x, y, z, vx, vy, vz, 1);
        else if (t == ParticleTypes.CLOUD) mota(Mota.ALIENTO, x, y, z, 0, 0.004, 0.02, 1);
        else if (t == ParticleTypes.CHERRY_LEAVES) mota(Mota.PETALO, x, y, z, vx + azar(0.02F), vy - 0.01, vz + azar(0.02F), 1);
        else if (t == ParticleTypes.SNOWFLAKE) mota(Mota.COPO, x, y, z, vx, vy, vz, 1);
        else if (t == ParticleTypes.END_ROD) mota(Mota.ORO, x, y, z, vx, vy, vz, 1);
        else if (t == ParticleTypes.FALLING_WATER) mota(Mota.LLUVIA, x, y, z, 0.03, -0.85, 0, 1);
        // un cuerpo que se deshace
        else if (t == ParticleTypes.POOF) mota(AZAR.nextInt(3) == 0 ? Mota.LLAMA_ALMA : AZAR.nextBoolean() ? Mota.CENIZA : Mota.POLVO, x, y, z, vx, 0.02 + vy, vz, 1.2F);
        // pasos al correr y caídas
        else if (t == ParticleTypes.BLOCK && AZAR.nextInt(3) == 0) mota(Mota.POLVO, x, y + 0.05, z, azar(0.02F), 0.015, azar(0.02F), 0.6F);
        return true;
    }

    // --- Tick y dibujo ---------------------------------------------------------------------

    /** Vaho del amanecer. */
    private static void aliento(Entity e) {
        if (!(e instanceof Vecino || e instanceof Player j && Hermano.de(j) == Hermano.CAMPANERO) || mc().player.distanceToSqr(e) > 900) return;
        float giro = e.getYHeadRot() * Mth.DEG_TO_RAD;
        double x = -Mth.sin(giro), z = Mth.cos(giro);
        mota(Mota.ALIENTO, e.getX() + x * 0.36, e.getEyeY() - 0.12, e.getZ() + z * 0.36, x * 0.022, 0.004, z * 0.022, 1);
    }

    private static Minecraft mc() { return Minecraft.getInstance(); }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != mundo) {
            limpiar();
            mundo = mc.level;
        }
        if (mundo == null || mc.isPaused()) return;
        reloj++;
        if (reloj % 20 == 0) {
            // con el equipo justo salen menos piezas; al desahogarse, vuelven
            float parte = mc.getFps() / (float) Mth.clamp(mc.options.framerateLimit().get(), 20, 60);
            fluidez = Mth.clamp(fluidez + (parte < 0.66F ? -0.15F : parte > 0.9F ? 0.05F : 0), 0.4F, 1);
            ParticleStatus ajuste = mc.options.particles().get();
            calidad = fluidez * (ajuste == ParticleStatus.MINIMAL ? 0.35F : ajuste == ParticleStatus.DECREASED ? 0.65F : 1);
        }
        Motas.tick(mundo);
        for (int i = 0; i < TRAZOS.size(); i++) {
            Trazo t = TRAZOS.get(i);
            if (++t.edad >= 0) t.tick(mundo);
        }
        TRAZOS.removeIf(t -> t.edad >= t.vida);
        for (Trazo.Mancha m : CHARCOS) m.edad++;
        while (!CHARCOS.isEmpty() && CHARCOS.peekFirst().edad >= CHARCOS.peekFirst().vida) CHARCOS.removeFirst();
        boolean frio = Cielo.actual() == Ambiente.ALBA || Cielo.actual() == Ambiente.SILENCIO || Cielo.actual() == Ambiente.HIELO || Cielo.actual() == Ambiente.VENTISCA || Cielo.actual() == Ambiente.VIGILIA || Cielo.actual() == Ambiente.FONDO || Cielo.actual() == Ambiente.APAGADO;
        for (Entity e : mundo.entitiesForRendering()) {
            seguir(e);
            if (frio && (reloj + e.getId() * 17) % 58 < 5) aliento(e);
        }
        for (Iterator<Rastro> i = RASTROS.values().iterator(); i.hasNext();) if (i.next().tick()) i.remove();
    }

    private static void dibujar(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || mundo == null || Minecraft.getInstance().level != mundo) return;
        long antes = System.nanoTime();
        float parcial = e.getPartialTick().getGameTimeDeltaPartialTick(true);
        Pincel p = PINCEL;
        p.empezar(e.getCamera());
        for (Trazo t : CHARCOS) pintar(p, t, parcial);
        // lo que tapa va antes que lo que brilla
        for (Trazo t : TRAZOS) if (t instanceof Trazo.Mancha || t instanceof Fosa) pintar(p, t, parcial);
        for (Trazo t : TRAZOS) if (!(t instanceof Trazo.Mancha || t instanceof Fosa)) pintar(p, t, parcial);
        for (Rastro r : RASTROS.values()) r.pintar(p, parcial);
        for (Entity o : mundo.entitiesForRendering()) if (o instanceof Proyectil || o instanceof FarolPuesto) pintarEntidad(p, o, parcial);
        for (Tajo t : TAJOS.values()) t.pintar(p, reloj + parcial);
        Motas.pintar(p, parcial);
        cuadros = p.terminar();
        coste += ((System.nanoTime() - antes) / 1e6F - coste) * 0.1F;
    }

    private static void pintar(Pincel p, Trazo t, float parcial) {
        if (t.edad < 0 || t.edad >= t.vida) return;
        t.pintar(p, t.edad + parcial, (float) (t.x - p.cx), (float) (t.y - p.cy), (float) (t.z - p.cz));
    }
}
