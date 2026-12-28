package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Escribano;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Alto, con hábito de tinta, un pliego clavado en la cara y una pluma tan larga como su brazo. */
final class EscribanoModelo extends OlvidadoModelo<Escribano> {
    /** Levanta el libro y traza las letras delante de él. */
    private static final AnimationDefinition ESCRIBIR = AnimationDefinition.Builder.withLength(3)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -12, -8, 0), giro(1.2F, -10, 6, 0), giro(2, -12, -6, 0), giro(2.7F, -18, 0, 0), giro(2.9F, 6, 0, 0), giro(3, 6, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 14, 10, 8), giro(1.2F, 10, -10, -8), giro(2, 14, 10, 8), giro(2.7F, -14, 0, 0), giro(3, 4, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -52, 0, 10), giro(0.6F, -38, 0, -20), giro(0.9F, -58, 0, 16), giro(1.2F, -40, 0, -22), giro(1.5F, -62, 0, 14),
                    giro(1.8F, -42, 0, -20), giro(2.1F, -62, 0, 18), giro(2.4F, -44, 0, -16), giro(2.7F, -96, 0, 26), giro(2.9F, -34, 0, -10), giro(3, -34, 0, -10)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.3F, 22, 0, 0), giro(0.6F, 4, 0, 0), giro(0.9F, 28, 0, 0), giro(1.2F, 6, 0, 0), giro(1.5F, 28, 0, 0), giro(1.8F, 6, 0, 0),
                    giro(2.1F, 30, 0, 0), giro(2.4F, 8, 0, 0), giro(2.7F, 0, 0, 0), giro(2.9F, 46, 0, 0), giro(3, 46, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -18, 0, -8), giro(1.6F, -22, 0, -12), giro(2.7F, -30, 0, -18), giro(3, -10, 0, -6)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -8, 0, 0), giro(2.7F, -14, 0, 0), giro(3, 0, 0, 0)))
            .build();

    // Estocada con la pluma en 0.9 s (tick 18)
    private static final AnimationDefinition ESTOCADA = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -14, 34, 0), giro(0.8F, -18, 42, 0), giro(0.9F, 26, -30, 0), giro(1.15F, 24, -34, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.8F, 10, -34, 0), giro(0.9F, -14, 22, 0), giro(1.15F, -14, 24, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -60, 0, 40), giro(0.8F, -78, 0, 54), giro(0.9F, -44, 0, -12), giro(1.15F, -38, 0, -18), giro(1.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.8F, -34, 0, 0), giro(0.9F, 56, 0, 0), giro(1.15F, 52, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.8F, -10, 0, -8), giro(0.9F, 44, 0, -24), giro(1.15F, 40, 0, -22), giro(1.7F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.8F, 12, 0, 0), giro(0.9F, -30, 0, 0), giro(1.15F, -28, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.9F, 24, 0, 0), giro(1.15F, 22, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.9F, 18, 0, 0), giro(1.15F, 18, 0, 0), giro(1.7F, 0, 0, 0)))
            .build();

    // Alza el libro con las dos manos y lo cierra contra el suelo en 1.4 s (tick 28)
    private static final AnimationDefinition CERRAR = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, -22, 0, 0), giro(1.25F, -30, 0, 0), giro(1.4F, 58, 0, 0), giro(1.8F, 54, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, -14, 0, 0), giro(1.25F, -18, 0, 0), giro(1.4F, -26, 0, 0), giro(1.8F, -22, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -96, 0, -16), giro(1.25F, -112, 0, -14), giro(1.4F, -28, 0, -22), giro(1.8F, -24, 0, -20), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -112, 0, 14), giro(1.25F, -130, 0, 12), giro(1.4F, -44, 0, 18), giro(1.8F, -40, 0, 16), giro(2.5F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.6F, 20, 0, 0), giro(1.25F, 10, 0, 0), giro(1.4F, 48, 0, 0), giro(1.8F, 46, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.6F, 24, 0, 0), giro(1.25F, 14, 0, 0), giro(1.4F, 50, 0, 0), giro(1.8F, 46, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(1.4F, -44, 0, 0), giro(1.8F, -42, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(1.4F, 58, 0, 0), giro(1.8F, 54, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(1.4F, -20, 0, 0), giro(1.8F, -18, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(1.4F, 60, 0, 0), giro(1.8F, 56, 0, 0), giro(2.5F, 0, 0, 0)))
            .build();

    private final ModelPart pliego, tintero, punta;

    EscribanoModelo(ResourceManager recursos) {
        super("escribano", recursos);
        postura("torso", 8, 3, 0);
        postura("cabeza", -2, 0, -3);
        postura("brazoD", -42, 0, 14);
        postura("codoD", -62, 0, 0);
        postura("brazoI", -36, 0, -6);
        postura("codoI", -60, 0, 0);
        postura("musloD", 4, 0, 2);
        postura("piernaD", 4, 0, 0);
        postura("pieD", -8, 0, 0);
        postura("musloI", -6, 0, -2);
        postura("piernaI", 8, 0, 0);
        postura("pieI", -2, 0, 0);
        hondo = 1.1F;
        pliego = hueso("pliego");
        tintero = hueso("tintero");
        punta = hueso("punta");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ESCRIBIR -> ESCRIBIR;
            case ATAQUE -> ESTOCADA;
            case ATAQUE_IMPARABLE -> CERRAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Escribano e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        float k = !e.isAlive() ? 0.01F : e.postura() == Accion.ESCRIBIR ? 1.7F + Mth.sin(edad * 1.3F) * 0.4F : 1;
        punta.xScale = punta.yScale = punta.zScale = k;
        if (lejos) return;
        colgar(pliego, -1, edad, 3, 0.45F);
        colgar(tintero, -1, edad, 4, 0.7F);
    }
}
