package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Voz;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Muy tiesos, con el cantoral en la mano. El que canta abre la boca hasta donde no se puede; el que calla se la tapa. */
final class VozModelo extends OlvidadoModelo<Voz> {
    /** Con el libro, de arriba abajo, en 1 s (tick 20). */
    private static final AnimationDefinition LIBRAZO = animar(1.9F, false,
            "torso", "0.4 -12 -24 0 | 0.87 -18 -32 0 | 1 28 22 0 | 1.35 26 26 0", "cabeza", "0.87 16 24 0 | 1 -6 -16 0 | 1.35 -4 -18 0",
            "brazoI", "0.4 -90 0 -24 | 0.87 -120 0 -30 | 1 -26 0 18 | 1.35 -20 0 20", "codoI", "0.87 -10 0 0 | 1 36 0 0 | 1.35 32 0 0", "brazoD", "0.87 10 0 16 | 1 34 0 24 | 1.35 30 0 22", "musloI", "0.87 8 0 0 | 1 -26 0 0 | 1.35 -24 0 0", "musloD", "1 16 0 0 | 1.35 14 0 0");
    /** Una manga en 0.85 s (tick 17) y la otra en 1.5 s (tick 30). */
    private static final AnimationDefinition MANGAS = animar(2.4F, false,
            "torso", "0.35 -4 32 0 | 0.74 -6 40 0 | 0.85 16 -28 0 | 1.38 2 -42 0 | 1.5 18 28 0 | 1.8 16 32 0", "cabeza", "0.74 4 -30 0 | 0.85 0 20 0 | 1.38 4 32 0 | 1.5 0 -20 0 | 1.8 0 -24 0",
            "brazoD", "0.35 -40 0 50 | 0.74 -50 0 66 | 0.85 -40 0 -16 | 1.2 -10 0 -10", "codoD", "0.74 10 0 0 | 0.85 30 0 0 | 1.2 0 0 0", "brazoI", "0.85 0 0 -20 | 1.38 -50 0 -66 | 1.5 -40 0 18 | 1.8 -34 0 20", "codoI", "1.38 10 0 0 | 1.5 34 0 0 | 1.8 30 0 0");
    /** Toma aire y lo suelta en 1.3 s (tick 26). */
    private static final AnimationDefinition NOTA = animar(2.3F, false,
            "torso", "0.5 -14 0 0 | 1.17 -24 0 0 | 1.3 20 0 0 | 1.8 16 0 0", "cabeza", "0.5 -10 0 0 | 1.17 -26 0 0 | 1.3 10 0 0 | 1.8 8 0 0",
            "brazoD", "0.5 0 0 30 | 1.17 10 0 50 | 1.3 40 0 44 | 1.8 36 0 40", "brazoI", "0.5 0 0 -30 | 1.17 10 0 -50 | 1.3 40 0 -44 | 1.8 36 0 -40", "musloD", "1.3 -20 0 0 | 1.8 -18 0 0");
    /** Los brazos en cruz y el agudo que parte el suelo, en 1.7 s (tick 34). */
    private static final AnimationDefinition AGUDO = animar(2.8F, false,
            "torso", "0.7 22 0 0 | 1.5 30 0 0 | 1.7 -20 0 0 | 2.2 -16 0 0", "cabeza", "0.7 26 0 0 | 1.5 32 0 0 | 1.7 -30 0 0 | 2.2 -26 0 0",
            "brazoD", "0.7 -10 0 -20 | 1.5 -14 0 -26 | 1.7 -30 0 80 | 2.2 -28 0 74", "brazoI", "0.7 -10 0 20 | 1.5 -14 0 26 | 1.7 -30 0 -80 | 2.2 -28 0 -74", "codoD", "1.5 -20 0 0 | 1.7 40 0 0 | 2.2 36 0 0", "codoI", "1.5 -20 0 0 | 1.7 40 0 0 | 2.2 36 0 0");
    private static final AnimationDefinition CANTO = animar(2.4F, true,
            "torso", "0 -6 -5 0 | 1.2 -9 5 0 | 2.4 -6 -5 0", "cabeza", "0 -10 -6 0 | 0.6 -14 0 3 | 1.2 -10 6 0 | 1.8 -14 0 -3 | 2.4 -10 -6 0",
            "brazoD", "0 -34 0 34 | 1.2 -42 0 44 | 2.4 -34 0 34", "codoD", "0 20 0 0 | 2.4 20 0 0", "brazoI", "0 -14 0 6 | 1.2 -18 0 4 | 2.4 -14 0 6");
    /** Encogido, con las dos manos sobre la boca. */
    private static final AnimationDefinition CALLADO = animar(2, true,
            "torso", "0 20 0 0 | 1 23 0 0 | 2 20 0 0", "cabeza", "0 26 -5 0 | 1 28 5 0 | 2 26 -5 0", "brazoD", "0 -44 0 -26 | 2 -44 0 -26", "codoD", "0 -62 0 0 | 2 -62 0 0", "brazoI", "0 -44 0 26 | 2 -44 0 26", "codoI", "0 -62 0 0 | 2 -62 0 0",
            "musloD", "0 -22 0 3 | 2 -22 0 3", "piernaD", "0 34 0 0 | 2 34 0 0", "musloI", "0 -22 0 -3 | 2 -22 0 -3", "piernaI", "0 34 0 0 | 2 34 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 26 0 0 | 1.15 32 0 0 | 1.3 -22 0 0 | 1.9 -18 0 0", "cabeza", "0.5 24 20 0 | 0.8 24 -20 0 | 1.15 28 0 0 | 1.3 -30 0 0 | 1.9 -26 0 0",
            "brazoD", "0.5 -100 0 -10 | 1.15 -106 0 -14 | 1.3 -40 0 66 | 1.9 -36 0 60", "brazoI", "0.5 -100 0 10 | 1.15 -106 0 14 | 1.3 -40 0 -66 | 1.9 -36 0 -60");
    /** Cada uno, de su talla: el más grave es el más alto. */
    private static final float[] TALLA = {1.12F, 1.03F, 0.98F, 0.88F};

    private final ModelPart quijada, garganta, luz, libro;
    private final ModelPart[] tocados;

    VozModelo(ResourceManager recursos) {
        super("voz", recursos);
        postura("torso", 1, 0, 0);
        postura("cabeza", -4, 0, 0);
        postura("brazoD", -34, 0, 8);
        postura("codoD", -48, 0, 0);
        postura("brazoI", -34, 0, -4);
        postura("codoI", -52, 0, 0);
        postura("libro", 86, 0, 0);
        postura("musloD", -4, 0, 2);
        postura("piernaD", 7, 0, 0);
        postura("pieD", -3, 0, 0);
        postura("musloI", 2, 0, -2);
        postura("piernaI", 5, 0, 0);
        postura("pieI", -7, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -7 : 8, 0, 0);
        postura("faldon7", 0, 0, 8);
        postura("faldon8", 0, 0, -8);
        hondo = 1.2F;
        quijada = hueso("quijada");
        garganta = hueso("garganta");
        luz = hueso("luz");
        libro = hueso("libro");
        tocados = serie("tocado");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> LIBRAZO;
            case ATAQUE_DOBLE -> MANGAS;
            case ATAQUE_LARGO -> NOTA;
            case ATAQUE_IMPARABLE -> AGUDO;
            case CONJURAR -> CANTO;
            case ESCRIBIR -> CALLADO;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Voz e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.6F, edad, giroCabeza, inclinacion);
        float k = TALLA[e.cual() % TALLA.length];
        root().xScale = root().yScale = root().zScale = k;
        root().y += SUELO * (1 - k);
        for (int i = 0; i < tocados.length; i++) tocados[i].visible = i == e.cual();
        Accion a = e.accion();
        libro.visible = a != Accion.ESCRIBIR && a != Accion.ATURDIDO && a != Accion.RENDIDO && a != Accion.REMATADO;
        float abre = !e.isAlive() ? 0.5F : switch (a) {
            case CONJURAR -> 0.62F + 0.12F * Mth.sin(edad * 0.5F + e.cual() * 1.6F);
            case ESCRIBIR -> -0.42F;
            case ATAQUE_LARGO, ATAQUE_IMPARABLE, CAMBIAR -> 0.7F;
            case ATURDIDO, RENDIDO, REMATADO -> 0.15F;
            default -> 0.05F + 0.05F * Mth.sin(edad * 0.1F + e.getId());
        };
        quijada.xRot += abre;
        boolean suena = e.isAlive() && abre > 0.4F;
        garganta.visible = suena || abre > 0 && a == Accion.NINGUNA;
        garganta.yScale = suena ? 1 + 0.15F * Mth.sin(edad * 0.8F) : 0.5F;
        if (e.isAlive()) luz.xScale = luz.yScale = suena ? 1.2F + 0.15F * Mth.sin(edad * 0.8F) : a == Accion.ESCRIBIR ? 0.01F : 0.7F;
    }
}
