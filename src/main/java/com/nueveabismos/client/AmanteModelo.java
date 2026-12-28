package com.nueveabismos.client;

import com.nueveabismos.entidad.Amante;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** No pisa: flota de puntillas, con un brazo tendido a quien ya no lleva, y el viento le echa siempre atrás el pelo y las cintas. */
final class AmanteModelo extends OlvidadoModelo<Amante> {
    // Bofetada del revés en 0.8 s (tick 16)
    private static final AnimationDefinition REVES = AnimationDefinition.Builder.withLength(1.45F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -8, -40, -8), giro(0.7F, -10, -50, -10), giro(0.8F, 14, 44, 8), giro(1.05F, 12, 52, 10), giro(1.45F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.7F, 6, 40, 8), giro(0.8F, -8, -26, -6), giro(1.45F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -50, 0, -30), giro(0.7F, -58, 0, -44), giro(0.8F, -50, 0, 60), giro(1.05F, -40, 0, 78), giro(1.45F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -50, 0, 0), giro(0.8F, 34, 0, 0), giro(1.05F, 34, 0, 0), giro(1.45F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, 10, 0, 10), giro(0.8F, 50, 0, -20), giro(1.45F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.7F, 14, 0, 0), giro(0.8F, -24, 0, 0), giro(1.45F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.7F, -14, 0, 0), giro(0.8F, 26, 0, 0), giro(1.45F, 0, 0, 0)))
            .build();

    // La vuelta la da el cuerpo entero (girar); los brazos se abren en el tick 16 y en el 29
    private static final AnimationDefinition VALS = AnimationDefinition.Builder.withLength(2.1F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, 14, 0, 0), giro(0.7F, 16, 0, 0), giro(0.8F, -12, 0, 8), giro(1.15F, -4, 0, 0), giro(1.45F, -14, 0, -8), giro(2.1F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 14, 0, 0), giro(0.8F, -16, 0, 12), giro(1.45F, -16, 0, -12), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, -24), giro(0.7F, -34, 0, -28), giro(0.8F, 26, 0, 62), giro(1.15F, 10, 0, 44), giro(1.45F, 30, 0, 68), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -10, 0, 70), giro(0.7F, -14, 0, 74), giro(0.8F, 34, 0, -20), giro(1.15F, 20, 0, 0), giro(1.45F, 34, 0, -24), giro(2.1F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -50, 0, 0), giro(0.8F, 44, 0, 0), giro(1.45F, 46, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.7F, -70, 0, 0), giro(0.8F, 26, 0, 0), giro(1.45F, 26, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.8F, 40, 0, 10), giro(1.45F, 44, 0, 12), giro(2.1F, 0, 0, 0)))
            .build();

    // Se recoge como una racha y sale desde el tick 16; llega con las dos manos en 1.1 s (tick 22)
    private static final AnimationDefinition CRUCE = AnimationDefinition.Builder.withLength(1.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, 0), giro(0.75F, -36, 0, 0), giro(0.85F, 56, 0, 0), giro(1.1F, 62, 0, 0), giro(1.35F, 44, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.75F, 20, 0, 0), giro(0.85F, -50, 0, 0), giro(1.35F, -40, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.75F, 50, 0, 30), giro(0.95F, 40, 0, 20), giro(1.1F, -110, 0, -6), giro(1.35F, -96, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.75F, 50, 0, 10), giro(0.95F, 40, 0, 20), giro(1.1F, -110, 0, 50), giro(1.35F, -96, 0, 44), giro(1.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.95F, -30, 0, 0), giro(1.1F, 40, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.75F, -30, 0, 0), giro(0.85F, 60, 0, 0), giro(1.1F, 62, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.75F, -44, 0, 0), giro(0.85F, 44, 0, 0), giro(1.1F, 50, 0, 0), giro(1.9F, 0, 0, 0)))
            .build();

    private final ModelPart cadera, cabeza;
    private final ModelPart[] pelo;

    AmanteModelo(ResourceManager recursos) {
        super("amante", recursos);
        postura("torso", -4, 0, -4);
        postura("cabeza", -6, 0, 8);
        postura("brazoD", -46, 0, 24);
        postura("codoD", -46, 0, 0);
        postura("brazoI", -34, 0, -52);
        postura("codoI", -26, 0, 0);
        postura("musloD", -12, 0, 2);
        postura("piernaD", 20, 0, 0);
        postura("pieD", 50, 0, 0);
        postura("musloI", 10, 0, -2);
        postura("piernaI", 28, 0, 0);
        postura("pieI", 54, 0, 0);
        int[] vuelo = {38, 50, 46, 36};
        for (int i = 0; i < 4; i++) postura("capa" + i, vuelo[i], 0, 9 - i * 6);
        for (int i = 0; i < 3; i++) postura("pelo" + i, 50 + (i % 2) * 14, 0, 9 - i * 9);
        for (int i = 4; i <= 6; i++) postura("faldon" + i, 20, 0, 0);
        hondo = 1;
        cadera = hueso("cadera");
        cabeza = hueso("cabeza");
        pelo = serie("pelo");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> REVES;
            case ATAQUE_DOBLE -> VALS;
            case ATAQUE_LARGO -> CRUCE;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Amante e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        // deslizándose apenas mueve las piernas
        super.setupAnim(e, paso, fuerzaPaso * 0.25F, edad, giroCabeza, inclinacion);
        boolean vivo = !e.muerte.isStarted();
        if (vivo && e.accion() == Accion.ATAQUE_DOBLE) root().yRot += vuelta(e.tiempoAccion() + edad - e.tickCount) * Mth.TWO_PI;
        if (vivo && e.enDuelo()) {
            cabeza.zRot += Mth.sin(edad * 1.9F) * 0.22F;
            cabeza.xRot += Mth.sin(edad * 2.7F) * 0.14F;
        }
        if (lejos) return;
        for (int i = 0; i < pelo.length; i++) {
            pelo[i].xRot += Mth.sin(edad * 0.22F + i * 1.4F) * 0.16F;
            pelo[i].zRot += Mth.sin(edad * 0.17F + i * 2.1F) * 0.12F;
        }
    }

    /** Media vuelta para coger impulso, y una entera antes de cada golpe. */
    private static float vuelta(float t) {
        float f = t < 9 ? 0 : t < 17 ? (t - 9) / 8 : t < 22 ? 1 : t < 30 ? 1 + (t - 22) / 8 : 2;
        return f % 1;
    }

    @Override
    void terminar(float edad, boolean tumbado, boolean enElAire) {
        super.terminar(edad, tumbado, enElAire);
        if (!tumbado && !enElAire) cadera.y -= 2.2F + Mth.sin(edad * 0.12F) * 1.1F;
    }
}
