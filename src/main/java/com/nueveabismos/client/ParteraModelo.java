package com.nueveabismos.client;

import com.nueveabismos.entidad.Partera;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Enorme y vencida bajo las lápidas que carga; la maza cae como caen las de los canteros, desde muy arriba. */
final class ParteraModelo extends OlvidadoModelo<Partera> {
    /** De lado a lado, en 1.2 s (tick 24). */
    private static final AnimationDefinition MAZAZO = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.5F, -14, 34, 0), giro(1.05F, -20, 42, 0), giro(1.2F, 34, -26, 0), giro(1.5F, 34, -32, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.5F, 8, -28, 0), giro(1.05F, 10, -34, 0), giro(1.2F, -20, 16, 0), giro(1.5F, -20, 20, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.5F, -96, 0, 42), giro(1.05F, -116, 0, 50), giro(1.2F, -34, 0, -22), giro(1.5F, -26, 0, -26), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.5F, -20, 0, 0), giro(1.05F, -30, 0, 0), giro(1.2F, 34, 0, 0), giro(1.5F, 32, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(1.05F, -20, 0, -10), giro(1.2F, 30, 0, -24), giro(1.5F, 28, 0, -22), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(1.05F, 14, 0, 0), giro(1.2F, -26, 0, 0), giro(1.5F, -26, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.05F, 8, 0, 0), giro(1.2F, 24, 0, 0), giro(1.5F, 24, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.05F, -14, 0, 0), giro(1.2F, 16, 0, 0), giro(1.5F, 16, 0, 0), giro(2.2F, 0, 0, 0)))
            .build();

    /** El cincel en 0.9 s (tick 18) y la maza en 1.7 s (tick 34). */
    private static final AnimationDefinition DOBLE = AnimationDefinition.Builder.withLength(2.7F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.4F, -10, -34, 0), giro(0.78F, -12, -42, 0), giro(0.9F, 18, 30, 0), giro(1.1F, 10, 40, 0), giro(1.56F, -18, 46, 0), giro(1.7F, 36, -26, 0), giro(2F, 34, -32, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.78F, 8, 34, 0), giro(0.9F, -12, -20, 0), giro(1.56F, 8, -38, 0), giro(1.7F, -22, 14, 0), giro(2F, -20, 18, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.4F, -30, 0, -26), giro(0.78F, -26, 0, -34), giro(0.9F, -62, 0, 16), giro(1.1F, -56, 0, 18), giro(1.56F, -10, 0, -10), giro(1.7F, 26, 0, -24), giro(2F, 24, 0, -22), giro(2.7F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(0.78F, -52, 0, 0), giro(0.9F, 50, 0, 0), giro(1.1F, 46, 0, 0), giro(1.56F, 0, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.78F, 20, 0, 20), giro(1.1F, -70, 0, 36), giro(1.56F, -118, 0, 48), giro(1.7F, -32, 0, -20), giro(2F, -26, 0, -24), giro(2.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.78F, -10, 0, 0), giro(1.56F, -30, 0, 0), giro(1.7F, 34, 0, 0), giro(2F, 32, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(0.78F, 8, 0, 0), giro(0.9F, -26, 0, 0), giro(1.3F, -10, 0, 0), giro(1.7F, 16, 0, 0), giro(2F, 16, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(0.9F, 22, 0, 0), giro(1.7F, 6, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(0.9F, 14, 0, 0), giro(1.56F, 8, 0, 0), giro(1.7F, -26, 0, 0), giro(2F, -26, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(0.9F, 4, 0, 0), giro(1.7F, 24, 0, 0), giro(2F, 24, 0, 0), giro(2.7F, 0, 0, 0)))
            .build();

    /** Con las dos manos, contra el suelo, en 1.7 s (tick 34). */
    private static final AnimationDefinition SUELO = AnimationDefinition.Builder.withLength(3.0F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.7F, -22, 0, 0), giro(1.5F, -30, 0, 0), giro(1.7F, 56, 0, 0), giro(2.2F, 54, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.7F, -10, 0, 0), giro(1.5F, -14, 0, 0), giro(1.7F, -34, 0, 0), giro(2.2F, -30, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.7F, -120, 0, -14), giro(1.5F, -146, 0, -16), giro(1.7F, -40, 0, -18), giro(2.2F, -36, 0, -18), giro(3.0F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.7F, -130, 0, 16), giro(1.5F, -150, 0, 18), giro(1.7F, -46, 0, 22), giro(2.2F, -42, 0, 20), giro(3.0F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(0.7F, -6, 0, 0), giro(1.5F, -16, 0, 0), giro(1.7F, 36, 0, 0), giro(2.2F, 34, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(0.7F, -6, 0, 0), giro(1.5F, -16, 0, 0), giro(1.7F, 32, 0, 0), giro(2.2F, 30, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0F, 0, 0, 0), giro(1.5F, -10, 0, 0), giro(1.7F, 26, 0, 0), giro(2.2F, 26, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(1.5F, 4, 0, 0), giro(1.7F, -40, 0, 0), giro(2.2F, -38, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.7F, 52, 0, 0), giro(2.2F, 48, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.5F, 4, 0, 0), giro(1.7F, -26, 0, 0), giro(2.2F, -24, 0, 0), giro(3.0F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(1.7F, 54, 0, 0), giro(2.2F, 50, 0, 0), giro(3.0F, 0, 0, 0)))
            .build();

    /** Tiende el cincel hacia uno y le saca el nombre a tirones, en 3.2 s (tick 64). */
    private static final AnimationDefinition ARRANCAR = AnimationDefinition.Builder.withLength(3.2F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.4F, 14, -20, 0), giro(0.9F, -4, -10, 3), giro(1.3F, -2, -16, -3), giro(1.8F, -14, -6, 3), giro(2.3F, -12, -12, -3), giro(2.8F, -26, 0, 0), giro(3.05F, -34, 4, 0), giro(3.2F, 16, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.4F, -16, 14, 0), giro(1.3F, -6, 10, 8), giro(2.3F, 4, 6, -8), giro(3.05F, 16, 0, 0), giro(3.2F, -10, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(0.4F, -62, 0, 14), giro(0.9F, -46, 0, -4), giro(1.3F, -54, 0, 8), giro(1.8F, -34, 0, -10), giro(2.3F, -44, 0, 4), giro(2.8F, -18, 0, -18), giro(3.05F, -8, 0, -26), giro(3.2F, -60, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(0.4F, 48, 0, 0), giro(0.9F, 14, 0, 0), giro(1.3F, 26, 0, 0), giro(1.8F, -8, 0, 0), giro(2.3F, 6, 0, 0), giro(3.05F, -40, 0, 0), giro(3.2F, 30, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(0.6F, -60, 0, 26), giro(1.8F, -80, 0, 32), giro(3.05F, -120, 0, 36), giro(3.2F, -20, 0, -10)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(1.8F, -16, 0, 0), giro(3.05F, -24, 0, 0), giro(3.2F, 30, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(1.8F, 14, 0, 0), giro(3.2F, 20, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.8F, 14, 0, 0), giro(3.2F, 18, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.8F, -20, 0, 0), giro(3.2F, -24, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(1.8F, 18, 0, 0), giro(3.2F, 16, 0, 0)))
            .build();

    /** Se encoge y ruge en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0F, 0, 0, 0), giro(0.5F, 30, 0, -6), giro(1.1F, 36, 0, 6), giro(1.3F, -30, 0, 0), giro(1.9F, -26, 0, 4), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0F, 0, 0, 0), giro(0.5F, 20, 0, 8), giro(1.1F, 24, 0, -8), giro(1.3F, -40, 0, 0), giro(1.6F, -36, 12, 0), giro(1.9F, -36, -12, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0F, 0, 0, 0), giro(1.1F, -30, 0, -10), giro(1.3F, -20, 0, 66), giro(1.9F, -24, 0, 60), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0F, 0, 0, 0), giro(1.1F, -30, 0, 10), giro(1.3F, -20, 0, -66), giro(1.9F, -24, 0, -60), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0F, 0, 0, 0), giro(1.1F, -40, 0, 0), giro(1.3F, 20, 0, 0), giro(1.9F, 16, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0F, 0, 0, 0), giro(1.1F, -40, 0, 0), giro(1.3F, 20, 0, 0), giro(1.9F, 16, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0F, 0, 0, 0), giro(1.1F, -24, 0, 0), giro(1.3F, -8, 0, 8), giro(1.9F, -8, 0, 8), giro(2.3F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0F, 0, 0, 0), giro(1.1F, 40, 0, 0), giro(1.3F, 12, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0F, 0, 0, 0), giro(1.1F, -24, 0, 0), giro(1.3F, -8, 0, -8), giro(1.9F, -8, 0, -8), giro(2.3F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0F, 0, 0, 0), giro(1.1F, 40, 0, 0), giro(1.3F, 12, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    private final ModelPart nido, mandil, soga;

    ParteraModelo(ResourceManager recursos) {
        super("partera", recursos);
        postura("torso", 15, 0, 0);
        postura("cabeza", -11, 0, 0);
        postura("brazoD", -28, 0, 9);
        postura("codoD", -42, 0, 0);
        postura("brazoI", -23, 0, -9);
        postura("codoI", -42, 0, 0);
        postura("musloD", -6, 0, 4);
        postura("piernaD", 8, 0, -2);
        postura("pieD", -2, 0, -2);
        postura("musloI", 5, 0, -4);
        postura("piernaI", 4, 0, 2);
        postura("pieI", -9, 0, 2);
        nido = hueso("nido");
        mandil = hueso("mandil");
        soga = hueso("soga");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MAZAZO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_IMPARABLE -> SUELO;
            case CONJURAR -> ARRANCAR;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Partera e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        // las piedras pesan y se balancean al andar
        nido.zRot += Mth.sin(paso * 1.2F) * 0.06F * Math.min(1, fuerzaPaso * 2);
        if (lejos) return;
        colgar(mandil, 1, edad, 3, 0.5F);
        colgar(soga, -1, edad, 4, 0.8F);
    }
}
