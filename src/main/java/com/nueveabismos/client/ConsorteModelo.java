package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Consorte;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Anda como si cada pierna fuera de uno, con los trozos que le sobran dándole vueltas. */
final class ConsorteModelo extends OlvidadoModelo<Consorte> {
    /** De arriba abajo con el brazo de hierro en 1.1 s (tick 22). */
    private static final AnimationDefinition MAZA = animar(2.1F, false,
            "torso", "0.5 -16 22 0 | 1 -22 28 0 | 1.1 34 -20 0 | 1.45 36 -24 0",
            "cabeza", "1 14 -20 -12 | 1.1 -20 14 8 | 1.45 -20 16 10",
            "brazoD", "0.5 -110 0 14 | 1 -156 0 20 | 1.1 -30 0 -14 | 1.45 -20 0 -18",
            "codoD", "1 -40 0 0 | 1.1 24 0 0 | 1.45 20 0 0",
            "brazoI", "1 -24 0 0 | 1.1 30 0 -20 | 1.45 30 0 -20",
            "musloD", "1 -10 0 0 | 1.1 -30 0 0 | 1.45 -28 0 0", "musloI", "1 10 0 0 | 1.1 20 0 0 | 1.45 20 0 0");
    /** Dos manotazos sueltos, con el cuerpo detrás: 0.85 s (tick 17) y 1.5 s (tick 30). */
    private static final AnimationDefinition MANOTAZOS = animar(2.5F, false,
            "torso", "0.4 4 36 0 | 0.75 4 46 0 | 0.85 18 -30 6 | 1.1 12 -40 4 | 1.4 8 -50 0 | 1.5 22 34 -6 | 1.8 22 40 -6",
            "cabeza", "0.75 0 -38 0 | 0.85 -8 26 14 | 1.4 0 40 0 | 1.5 -12 -28 -14 | 1.8 -12 -30 -14",
            "brazoD", "0.4 -54 0 56 | 0.75 -64 0 76 | 0.85 -80 0 -20 | 1.1 -60 0 -30 | 1.5 20 0 30",
            "codoD", "0.75 20 0 0 | 0.85 36 0 0 | 1.5 -10 0 0",
            "brazoI", "0.75 20 0 -20 | 1.1 -50 0 -60 | 1.4 -64 0 -80 | 1.5 -84 0 20 | 1.8 -64 0 30",
            "codoI", "1.4 20 0 0 | 1.5 50 0 0 | 1.8 46 0 0",
            "musloD", "0.85 -26 0 0 | 1.5 16 0 0", "musloI", "0.85 14 0 0 | 1.5 -28 0 0 | 1.8 -26 0 0");
    /** Abre los brazos, echa a correr en 1.3 s (tick 26) y los cierra al llegar. */
    private static final AnimationDefinition CARRERA = animar(3.3F, false,
            "torso", "0.6 -18 0 0 | 1.2 -22 0 0 | 1.35 30 0 0 | 2.1 34 0 0 | 2.3 20 0 0 | 2.8 26 0 0",
            "cabeza", "0.6 -10 0 14 | 1.2 -14 0 -14 | 1.35 -34 0 0 | 2.1 -36 0 0 | 2.8 10 0 10",
            "brazoD", "0.6 -40 0 70 | 1.2 -46 0 84 | 1.35 -74 0 46 | 2.1 -80 0 40 | 2.25 -74 0 -26 | 2.8 -66 0 -26",
            "brazoI", "0.6 -40 0 -70 | 1.2 -46 0 -84 | 1.35 -74 0 -46 | 2.1 -80 0 -40 | 2.25 -74 0 26 | 2.8 -66 0 26",
            "codoD", "1.2 30 0 0 | 2.1 30 0 0 | 2.25 -30 0 0 | 2.8 -30 0 0", "codoI", "1.2 30 0 0 | 2.1 30 0 0 | 2.25 -30 0 0 | 2.8 -30 0 0",
            "musloD", "1.2 -20 0 0 | 1.4 40 0 0 | 1.6 -50 0 0 | 1.8 40 0 0 | 2 -50 0 0 | 2.2 20 0 0 | 2.8 12 0 0",
            "piernaD", "1.4 40 0 0 | 1.6 20 0 0 | 1.8 50 0 0 | 2 20 0 0 | 2.2 10 0 0",
            "musloI", "1.2 16 0 0 | 1.4 -50 0 0 | 1.6 40 0 0 | 1.8 -50 0 0 | 2 40 0 0 | 2.2 -30 0 0 | 2.8 -20 0 0",
            "piernaI", "1.4 20 0 0 | 1.6 50 0 0 | 1.8 20 0 0 | 2 50 0 0 | 2.2 20 0 0");
    /** Los abre del todo y aprieta en 1.6 s (tick 32). */
    private static final AnimationDefinition APRETON = animar(2.9F, false,
            "torso", "0.6 -14 0 0 | 1.45 -26 0 0 | 1.6 26 0 0 | 2.3 32 0 0",
            "cabeza", "1.45 -20 0 20 | 1.6 20 0 -10 | 2.3 24 0 -14",
            "brazoD", "0.6 -60 0 80 | 1.45 -66 0 100 | 1.6 -76 0 -28 | 2.3 -78 0 -34", "brazoI", "0.6 -60 0 -80 | 1.45 -66 0 -100 | 1.6 -76 0 28 | 2.3 -78 0 34",
            "codoD", "1.45 40 0 0 | 1.6 -34 0 0 | 2.3 -40 0 0", "codoI", "1.45 40 0 0 | 1.6 -34 0 0 | 2.3 -40 0 0",
            "musloD", "1.6 -22 0 0 | 2.3 -20 0 0", "musloI", "1.6 16 0 0 | 2.3 14 0 0");
    /** Con los brazos abiertos, sin saber para qué. */
    private static final AnimationDefinition ESPERA = animar(3, true,
            "torso", "0 -10 0 0 | 1.5 -6 0 4 | 3 -10 0 0", "cabeza", "0 6 0 16 | 1.5 8 0 -10 | 3 6 0 16",
            "brazoD", "0 -44 0 34 | 1.5 -50 0 28 | 3 -44 0 34", "brazoI", "0 -44 0 -34 | 1.5 -50 0 -28 | 3 -44 0 -34", "codoD", "0 16 0 0 | 3 16 0 0", "codoI", "0 16 0 0 | 3 16 0 0");
    /** Se deshace y se vuelve a juntar (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.3 20 20 0 | 0.6 20 -20 0 | 0.9 26 20 0 | 1.2 30 0 0 | 1.3 -24 0 0 | 1.9 -20 0 0",
            "cabeza", "0.3 0 40 20 | 0.6 0 -40 -20 | 0.9 0 40 20 | 1.3 -30 0 0 | 1.9 -26 0 0",
            "brazoD", "0.3 -30 0 40 | 0.6 20 0 60 | 1.2 -40 0 -20 | 1.3 -10 0 86 | 1.9 -10 0 80", "brazoI", "0.3 20 0 -60 | 0.6 -30 0 -40 | 1.2 -40 0 20 | 1.3 -10 0 -86 | 1.9 -10 0 -80");

    private final ModelPart[] trozos;

    ConsorteModelo(ResourceManager recursos) {
        super("consorte", recursos);
        postura("torso", 9, 0, 3);
        postura("cabeza", 6, 0, 10);
        postura("brazoD", -20, 0, 10);
        postura("codoD", -22, 0, 0);
        postura("brazoI", -30, 0, -8);
        postura("codoI", -30, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -8 : 8, 0, 0);
        postura("faldon7", 0, 0, 9);
        postura("faldon8", 0, 0, -9);
        hondo = 1.1F;
        trozos = serie("trozo");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MAZA;
            case ATAQUE_DOBLE -> MANOTAZOS;
            case CARGA -> CARRERA;
            case ATAQUE_IMPARABLE -> APRETON;
            case AGARRAR -> ESPERA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Consorte e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        // sin viento que los lleve, los trozos sueltos caen
        float brio = !e.isAlive() || e.abierto() ? 0.2F : 1;
        for (int i = 0; i < trozos.length; i++) {
            float a = edad * (0.05F + i * 0.006F) + i * 1.05F;
            trozos[i].x = Mth.cos(a) * (9.5F + i % 3 * 1.6F);
            trozos[i].z = Mth.sin(a) * (9.5F + i % 3 * 1.6F);
            trozos[i].y += Mth.sin(edad * 0.08F + i) * 1.6F + (1 - brio) * 14;
            trozos[i].yRot += edad * 0.07F * brio;
            trozos[i].xRot += edad * 0.04F * brio;
        }
    }
}
