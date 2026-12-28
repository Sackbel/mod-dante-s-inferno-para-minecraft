package com.nueveabismos.client;

import com.nueveabismos.entidad.Alguacil;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.juego.Hermano;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Muy tieso, con la vara siempre a plomo, y la cara de aquel a quien mira. */
final class AlguacilModelo extends OlvidadoModelo<Alguacil> {
    /** Barre con la vara en 1 s (tick 20). */
    private static final AnimationDefinition BARRIDO = AnimationDefinition.Builder.withLength(1.9F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.4F, -4, 44, 0), giro(0.86F, -8, 54, 0), giro(1.0F, 14, -34, 0), giro(1.25F, 14, -46, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.4F, 0, -38, 0), giro(0.86F, 2, -46, 0), giro(1.0F, -8, 26, 0), giro(1.25F, -8, 34, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.4F, -30, 0, 50), giro(0.86F, -32, 0, 64), giro(1.0F, -46, 0, -10), giro(1.25F, -40, 0, -22), giro(1.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.4F, 36, 0, 0), giro(0.86F, 38, 0, 0), giro(1.0F, 58, 0, 0), giro(1.25F, 54, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.86F, -34, 0, -10), giro(1.0F, 20, 0, -34), giro(1.25F, 24, 0, -36), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(0.86F, 10, 0, 0), giro(1.0F, -24, 0, 0), giro(1.25F, -24, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.0F, 20, 0, 0), giro(1.25F, 20, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.0F, 16, 0, 0), giro(1.25F, 16, 0, 0), giro(1.9F, 0, 0, 0)))
            .build();

    /** Dos estocadas: en 0.8 s (tick 16) y en 1.5 s (tick 30). */
    private static final AnimationDefinition DOBLE = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.3F, -8, 30, 0), giro(0.7F, -10, 38, 0), giro(0.8F, 18, -28, 0), giro(1.0F, 14, -20, 0), giro(1.4F, -12, 40, 0), giro(1.5F, 24, -34, 0), giro(1.75F, 22, -34, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.7F, 6, -30, 0), giro(0.8F, -10, 22, 0), giro(1.4F, 8, -34, 0), giro(1.5F, -14, 26, 0), giro(1.75F, -12, 26, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.3F, 20, 0, 20), giro(0.7F, 28, 0, 24), giro(0.8F, -56, 0, -6), giro(1.0F, -40, 0, 0), giro(1.4F, 32, 0, 26), giro(1.5F, -60, 0, -8), giro(1.75F, -56, 0, -8), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.3F, -14, 0, 0), giro(0.7F, -20, 0, 0), giro(0.8F, 62, 0, 0), giro(1.0F, 40, 0, 0), giro(1.4F, -24, 0, 0), giro(1.5F, 64, 0, 0), giro(1.75F, 60, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0F, 0, 0, 0), giro(0.7F, 60, 0, 0), giro(0.8F, 10, 0, 0), giro(1.4F, 64, 0, 0), giro(1.5F, 8, 0, 0), giro(1.75F, 8, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.7F, -30, 0, 0), giro(0.8F, 34, 0, -20), giro(1.4F, -34, 0, 0), giro(1.5F, 38, 0, -22), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(0.7F, 10, 0, 0), giro(0.8F, -24, 0, 0), giro(1.4F, 4, 0, 0), giro(1.5F, -32, 0, 0), giro(1.75F, -32, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(0.8F, 16, 0, 0), giro(1.4F, 6, 0, 0), giro(1.5F, 26, 0, 0), giro(1.75F, 26, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(0.8F, 14, 0, 0), giro(1.5F, 18, 0, 0), giro(1.75F, 18, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    /** Se recoge, se echa encima desde el tick 17 y clava la vara en el 24. */
    private static final AnimationDefinition PRENDER = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.5F, -16, 20, 0), giro(0.82F, -20, 26, 0), giro(0.95F, 34, 10, 0), giro(1.1F, 36, 6, 0), giro(1.2F, 26, -34, 0), giro(1.5F, 24, -34, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.82F, 14, -20, 0), giro(0.95F, -26, -8, 0), giro(1.2F, -18, 26, 0), giro(1.5F, -16, 26, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.5F, 20, 0, 14), giro(0.82F, 28, 0, 18), giro(1.1F, 24, 0, 14), giro(1.2F, -60, 0, -8), giro(1.5F, -56, 0, -8), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.82F, -14, 0, 0), giro(1.1F, -10, 0, 0), giro(1.2F, 62, 0, 0), giro(1.5F, 58, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0F, 0, 0, 0), giro(0.5F, 60, 0, 0), giro(1.1F, 62, 0, 0), giro(1.2F, 8, 0, 0), giro(1.5F, 8, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.82F, -50, 0, -10), giro(0.95F, -80, 0, 4), giro(1.1F, -84, 0, 4), giro(1.2F, 30, 0, -24), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(0.82F, -16, 0, 0), giro(0.95F, 20, 0, 0), giro(1.05F, -30, 0, 0), giro(1.2F, -34, 0, 0), giro(1.5F, -32, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(0.82F, 30, 0, 0), giro(1.05F, 16, 0, 0), giro(1.2F, 28, 0, 0), giro(1.5F, 26, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(0.82F, -16, 0, 0), giro(0.95F, -36, 0, 0), giro(1.05F, 24, 0, 0), giro(1.2F, 20, 0, 0), giro(1.5F, 20, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(0.82F, 30, 0, 0), giro(0.95F, 20, 0, 0), giro(1.2F, 10, 0, 0), giro(2.2F, 0, 0, 0)))
            .build();

    /** Alza la vara con las dos manos y la clava en el suelo en 1.6 s (tick 32). */
    private static final AnimationDefinition SENTENCIA = AnimationDefinition.Builder.withLength(2.8F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.6F, -12, 0, 0), giro(1.42F, -20, 0, 0), giro(1.6F, 38, 0, 0), giro(2.1F, 36, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.6F, -8, 0, 0), giro(1.42F, -4, 0, 0), giro(1.6F, -26, 0, 0), giro(2.1F, -24, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.6F, -92, 0, -12), giro(1.42F, -108, 0, -14), giro(1.6F, -20, 0, -10), giro(2.1F, -18, 0, -10), giro(2.8F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.6F, 64, 0, 0), giro(1.42F, 60, 0, 0), giro(1.6F, 10, 0, 0), giro(2.1F, 10, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0F, 0, 0, 0), giro(0.6F, 60, 0, 0), giro(1.42F, 66, 0, 0), giro(1.6F, 0, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.6F, -120, 0, 18), giro(1.42F, -138, 0, 20), giro(1.6F, -50, 0, 26), giro(2.1F, -46, 0, 24), giro(2.8F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(1.42F, -6, 0, 0), giro(1.6F, -30, 0, 0), giro(2.1F, -30, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(1.6F, -44, 0, 0), giro(2.1F, -42, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.6F, 56, 0, 0), giro(2.1F, 52, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.6F, -18, 0, 0), giro(2.1F, -16, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(1.6F, 58, 0, 0), giro(2.1F, 54, 0, 0), giro(2.8F, 0, 0, 0)))
            .build();

    /** Se lleva la mano a la cara, se la arranca y toca en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.5F, 20, -14, 8), giro(1.1F, 30, 14, -8), giro(1.3F, -22, 0, 0), giro(1.9F, -18, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.3F, 10, 40, 20), giro(0.6F, 10, -40, -20), giro(0.9F, 10, 40, 20), giro(1.15F, 20, -30, -10), giro(1.3F, -30, 0, 0), giro(1.9F, -26, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.5F, -120, 0, 20), giro(1.1F, -128, 0, 24), giro(1.3F, -20, 0, -80), giro(1.9F, -24, 0, -74), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(0.5F, -70, 0, 0), giro(1.1F, -76, 0, 0), giro(1.3F, 10, 0, 0), giro(1.9F, 8, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(1.1F, -20, 0, 0), giro(1.3F, -60, 0, 40), giro(1.9F, -56, 0, 38), giro(2.3F, 0, 0, 0)))
            .build();

    private final ModelPart farolillo, llama, cinta, llaves, grilletes, daniel, david;

    AlguacilModelo(ResourceManager recursos) {
        super("alguacil", recursos);
        postura("torso", 3, 0, 0);
        postura("cabeza", -2, 0, 0);
        postura("brazoD", -20, 0, 10);
        postura("codoD", -68, 0, 0);
        postura("brazoI", -8, 0, -8);
        postura("codoI", -26, 0, 0);
        postura("musloD", 4, 0, 2);
        postura("piernaD", 4, 0, 0);
        postura("pieD", -8, 0, 0);
        postura("musloI", -5, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -1, 0, 0);
        farolillo = hueso("farolillo");
        llama = hueso("llama");
        cinta = hueso("cinta");
        llaves = hueso("llaves");
        grilletes = hueso("grilletes");
        daniel = hueso("caraDaniel");
        david = hueso("caraDavid");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_LARGO -> PRENDER;
            case ATAQUE_IMPARABLE -> SENTENCIA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Alguacil e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        // mientras cambia de fase no lleva ninguna
        boolean puesta = e.isAlive() && e.postura() != Accion.CAMBIAR;
        daniel.visible = puesta && e.cara() == Hermano.SEPULTURERO;
        david.visible = puesta && e.cara() == Hermano.CAMPANERO;
        float k = !e.isAlive() ? 0.01F : e.abierto() ? 0.55F + 0.25F * Mth.sin(edad * 1.7F) : 1 + 0.08F * Mth.sin(edad * 0.4F);
        llama.xScale = llama.yScale = llama.zScale = k;
        if (lejos) return;
        farolillo.xRot += Mth.sin(edad * 0.09F) * 0.05F;
        colgar(cinta, 1, edad, 3, 0.8F);
        colgar(llaves, -1, edad, 4, 0.9F);
        colgar(grilletes, -1, edad, 5, 0.9F);
    }
}
