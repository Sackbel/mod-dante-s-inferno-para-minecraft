package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Rastrero;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Medio cuerpo que avanza sobre los brazos, con los codos por encima de la espalda y el espinazo a rastras. Al inclinar el torso, + baja la cabeza. */
final class RastreroModelo extends EnemigoModelo<Rastrero> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(2.4F).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(1.2F, -4, 3, 2), giro(2.4F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 8, -8), giro(0.5F, -4, -10, 10), giro(1.2F, 4, -8, 6), giro(1.5F, -6, 12, -12), giro(2.4F, 0, 8, -8)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.8F, 14, 0, 0), giro(1, -10, 0, 0), giro(1.2F, 10, 0, 0), giro(2.4F, 0, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, -8, 0), giro(1.2F, 0, 8, 0), giro(2.4F, 0, -8, 0)))
            .addAnimation("cola1", rotar(giro(0, 0, 10, 0), giro(1.2F, 0, -10, 0), giro(2.4F, 0, 10, 0)))
            .build();

    /** Un brazo tira mientras el otro busca dónde agarrarse. */
    private static final AnimationDefinition ARRASTRARSE = AnimationDefinition.Builder.withLength(1).looping()
            .addAnimation("torso", rotar(giro(0, 0, -11, 7), giro(0.25F, -5, 0, 0), giro(0.5F, 0, 11, -7), giro(0.75F, -5, 0, 0), giro(1, 0, -11, 7)))
            .addAnimation("cabeza", rotar(giro(0, 0, 12, -8), giro(0.25F, 6, 0, 0), giro(0.5F, 0, -12, 8), giro(0.75F, 6, 0, 0), giro(1, 0, 12, -8)))
            .addAnimation("brazoD", rotar(giro(0, 6, -34, 0), giro(0.5F, 0, 32, 0), giro(0.7F, -26, 14, 0), giro(0.85F, -22, -20, 0), giro(1, 6, -34, 0)))
            .addAnimation("codoD", rotar(giro(0, -20, 0, 0), giro(0.5F, 6, 0, 0), giro(0.7F, -8, 0, 0), giro(0.85F, -30, 0, 0), giro(1, -20, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, -32, 0), giro(0.2F, -26, -14, 0), giro(0.35F, -22, 20, 0), giro(0.5F, 6, 34, 0), giro(1, 0, -32, 0)))
            .addAnimation("codoI", rotar(giro(0, 6, 0, 0), giro(0.2F, -8, 0, 0), giro(0.35F, -30, 0, 0), giro(0.5F, -20, 0, 0), giro(1, 6, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, 14, 0), giro(0.5F, 0, -14, 0), giro(1, 0, 14, 0)))
            .addAnimation("cola1", rotar(giro(0, 0, 0, 0), giro(0.25F, 0, 18, 0), giro(0.75F, 0, -18, 0), giro(1, 0, 0, 0)))
            .addAnimation("cola2", rotar(giro(0, 0, -20, 0), giro(0.5F, 0, 20, 0), giro(1, 0, -20, 0)))
            .build();

    // Se yergue y araña en 0.7 s (tick 14)
    private static final AnimationDefinition ARANAZO = AnimationDefinition.Builder.withLength(1.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -22, 20, 8), giro(0.6F, -28, 26, 10), giro(0.7F, 2, -22, -8), giro(0.95F, 4, -20, -6), giro(1.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, 20, -20, 0), giro(0.7F, -8, 14, 0), giro(1.35F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.6F, 22, 0, 0), giro(0.72F, -16, 0, 0), giro(1.35F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -46, 10, 0), giro(0.6F, -58, 18, 0), giro(0.7F, 20, -62, 0), giro(0.95F, 22, -58, 0), giro(1.35F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -66, 0, 0), giro(0.7F, -58, 0, 0), giro(0.95F, -50, 0, 0), giro(1.35F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.35F, 46, 6, 0), giro(0.6F, 56, 10, 0), giro(0.7F, 4, 0, 0), giro(1.35F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.35F, -24, 0, 0), giro(0.6F, -28, 0, 0), giro(0.7F, 0, 0, 0), giro(1.35F, 0, 0, 0)))
            .build();

    // Se encoge, salta en 0.5 s y cierra los brazos en 0.9 s (tick 18)
    private static final AnimationDefinition SALTO = AnimationDefinition.Builder.withLength(1.8F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.3F, 10, 0, 0), giro(0.48F, 14, 0, 0), giro(0.62F, -26, 0, 0), giro(0.8F, -18, 0, 0), giro(0.9F, 10, 0, 0), giro(1.2F, 8, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.48F, -18, 0, 0), giro(0.62F, 6, 0, 0), giro(0.9F, -16, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.48F, 10, 0, 0), giro(0.62F, 38, 0, 0), giro(0.86F, 40, 0, 0), giro(0.92F, -20, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.48F, -14, 34, 0), giro(0.62F, 12, -26, 0), giro(0.84F, 8, -20, 0), giro(0.92F, 16, -70, 0), giro(1.3F, 14, -62, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.48F, -14, -34, 0), giro(0.62F, 12, 26, 0), giro(0.84F, 8, 20, 0), giro(0.92F, 16, 70, 0), giro(1.3F, 14, 62, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.48F, 16, 0, 0), giro(0.62F, -88, 0, 0), giro(0.84F, -84, 0, 0), giro(0.92F, -56, 0, 0), giro(1.3F, -50, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.48F, 16, 0, 0), giro(0.62F, -88, 0, 0), giro(0.84F, -84, 0, 0), giro(0.92F, -56, 0, 0), giro(1.3F, -50, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, 0, 0), giro(0.62F, 20, 0, 0), giro(0.9F, -6, 0, 0), giro(1.8F, 0, 0, 0)))
            .addAnimation("cola1", rotar(giro(0, 0, 0, 0), giro(0.62F, 22, 0, 0), giro(0.95F, -8, 0, 0), giro(1.8F, 0, 0, 0)))
            .build();

    /** Abrazado a la pierna, tira y muerde. */
    private static final AnimationDefinition AGARRADO = AnimationDefinition.Builder.withLength(0.6F).looping()
            .addAnimation("torso", rotar(giro(0, -34, -8, 6), giro(0.3F, -26, 8, -6), giro(0.6F, -34, -8, 6)))
            .addAnimation("cabeza", rotar(giro(0, 12, 14, 0), giro(0.2F, 24, -10, 8), giro(0.4F, 6, -14, -8), giro(0.6F, 12, 14, 0)))
            .addAnimation("quijada", rotar(giro(0, 26, 0, 0), giro(0.15F, -20, 0, 0), giro(0.3F, 26, 0, 0), giro(0.45F, -20, 0, 0), giro(0.6F, 26, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 14, -62, 0), giro(0.3F, 20, -56, 0), giro(0.6F, 14, -62, 0)))
            .addAnimation("brazoI", rotar(giro(0, 20, 56, 0), giro(0.3F, 14, 62, 0), giro(0.6F, 20, 56, 0)))
            .addAnimation("codoD", rotar(giro(0, -64, 0, 0), giro(0.6F, -64, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -64, 0, 0), giro(0.6F, -64, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, 20, 0), giro(0.3F, 0, -20, 0), giro(0.6F, 0, 20, 0)))
            .addAnimation("cola2", rotar(giro(0, 0, -30, 0), giro(0.3F, 0, 30, 0), giro(0.6F, 0, -30, 0)))
            .build();

    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, -64, 0, 0), giro(0.4F, -50, 14, 8), giro(0.7F, -26, -12, -6), giro(0.95F, 8, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 10, 0, 0), giro(0.5F, 24, 16, 14), giro(0.8F, -10, -16, -14), giro(1.2F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.6F, 34, 0, 0), giro(1, 30, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -20, -30, 0), giro(0.3F, -44, 0, 0), giro(0.55F, 8, -10, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -40, 30, 0), giro(0.45F, -46, 0, 0), giro(0.75F, 8, 10, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, -70, 0, 0), giro(0.5F, -10, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -80, 0, 0), giro(0.7F, -10, 0, 0), giro(1.2F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -34, 20, 16), giro(0.4F, -14, 8, 6), giro(0.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.14F, -26, -20, 20), giro(0.7F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.14F, 30, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -40, 30, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -30, -30, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -50, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -40, 0, 0), giro(0.7F, 0, 0, 0)))
            .build();

    /** Desplomado sobre el pecho, con los brazos sin fuerza. */
    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("torso", rotar(giro(0, 5, -5, 3), giro(0.8F, 3, 5, -3), giro(1.6F, 5, -5, 3)))
            .addAnimation("cabeza", rotar(giro(0, 6, 0, -14), giro(0.8F, 9, 0, 14), giro(1.6F, 6, 0, -14)))
            .addAnimation("quijada", rotar(giro(0, 10, 0, 0), giro(1.6F, 10, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 34, 16, 0), giro(1.6F, 34, 16, 0)))
            .addAnimation("brazoI", rotar(giro(0, 34, -16, 0), giro(1.6F, 34, -16, 0)))
            .addAnimation("codoD", rotar(giro(0, -84, 0, 0), giro(1.6F, -84, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -84, 0, 0), giro(1.6F, -84, 0, 0)))
            .build();

    /** Panza arriba, dando manotazos, y se da la vuelta. */
    private static final AnimationDefinition DERRIBADO = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("root", rotar(giro(0, 0, 0, 60), giro(0.15F, 0, 0, 176), giro(0.95F, 0, 0, 176), giro(1.2F, 0, 0, 60), giro(1.4F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.25F, -30, 20, 0), giro(0.5F, 10, -20, 0), giro(0.75F, -30, 20, 0), giro(1, 10, -10, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.25F, 10, 20, 0), giro(0.5F, -30, -20, 0), giro(0.75F, 10, 20, 0), giro(1, -20, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -50, 0, 0), giro(0.6F, -10, 0, 0), giro(0.9F, -50, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.3F, -10, 0, 0), giro(0.6F, -50, 0, 0), giro(0.9F, -10, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, -20, 16, 0), giro(0.8F, -16, -16, 0), giro(1.4F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition LANZADO = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.2F, -30, 0, 50), giro(0.6F, -40, 0, 150)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.2F, -40, 30, 0), giro(0.6F, -30, 40, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.2F, -40, -30, 0), giro(0.6F, -30, -40, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -70, 0, 0), giro(0.6F, -50, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.3F, -60, 0, 0), giro(0.6F, -70, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, 0, 0), giro(0.3F, 26, 20, 0), giro(0.6F, 10, -20, 0)))
            .build();

    private static final AnimationDefinition ENRAIZADO = AnimationDefinition.Builder.withLength(0.7F).looping()
            .addAnimation("torso", rotar(giro(0, 4, -14, 8), giro(0.35F, 4, 14, -8), giro(0.7F, 4, -14, 8)))
            .addAnimation("cabeza", rotar(giro(0, -16, 16, 0), giro(0.35F, -10, -16, 0), giro(0.7F, -16, 16, 0)))
            .addAnimation("quijada", rotar(giro(0, 24, 0, 0), giro(0.35F, -10, 0, 0), giro(0.7F, 24, 0, 0)))
            .addAnimation("cola0", rotar(giro(0, 0, 18, 0), giro(0.35F, 0, -18, 0), giro(0.7F, 0, 18, 0)))
            .build();

    /** Se vuelca de lado, se encoge y se le cierra la boca. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.2F, -16, 0, 20), giro(0.45F, 0, 0, 150), giro(0.6F, 0, 0, 184), giro(0.75F, 0, 0, 176), giro(1.6F, 0, 0, 176)))
            .addAnimation("torso", rotar(giro(0, -40, 0, 0), giro(0.3F, -20, 10, 0), giro(0.7F, 0, 0, 0), giro(1.6F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -20, 0, 20), giro(0.6F, 10, 20, 0), giro(1.6F, 4, 28, 0)))
            .addAnimation("quijada", rotar(giro(0, 40, 0, 0), giro(0.6F, 36, 0, 0), giro(1, -18, 0, 0), giro(1.6F, -18, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 30, 0), giro(0.5F, -30, 0, 0), giro(1, 0, -30, 0), giro(1.6F, 4, -34, 0)))
            .addAnimation("brazoI", rotar(giro(0, -30, -30, 0), giro(0.5F, -20, 0, 0), giro(1.1F, 0, 34, 0), giro(1.6F, 4, 38, 0)))
            .addAnimation("codoD", rotar(giro(0, -60, 0, 0), giro(0.5F, -20, 0, 0), giro(1, 26, 0, 0), giro(1.6F, 30, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -50, 0, 0), giro(0.6F, -20, 0, 0), giro(1.1F, 30, 0, 0), giro(1.6F, 34, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -16, 16, 10), giro(0.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -10, -24, 16), giro(0.35F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.06F, 26, 0, 0), giro(0.35F, 0, 0, 0)))
            .build();

    /** La yema de los dedos, la palma y los puntos del cuerpo sobre los que puede descansar. */
    private static final float[][] MANO = {{0, 1.4F, -5}, {0, 1.4F, 0}}, CUERPO = {{0, 2.2F, 0}, {0, 2.2F, -11}, {0, -4.6F, 0}, {0, -4.6F, -9}},
            CADERA = {{0, 2.4F, 0}}, VERTEBRA = {{0, 0.9F, 5}};

    private final ModelPart cadera, torso, cabeza, luz;
    private final ModelPart[] manos, faldones, cola, pelvis;

    RastreroModelo(ResourceManager recursos) {
        super("rastrero", recursos);
        postura("torso", -3, 0, 0);
        postura("cabeza", -8, 0, 0);
        postura("quijada", 20, 0, 0);
        postura("brazoD", -110, 42, 0);
        postura("brazoI", -110, -42, 0);
        postura("codoD", 98, 0, 0);
        postura("codoI", 98, 0, 0);
        postura("manoD", 14, 0, 0);
        postura("manoI", 14, 0, 0);
        postura("cola0", -9, 0, 0);
        postura("cola1", -4, 0, 0);
        hondo = 0.6F;
        cadera = hueso("cadera");
        torso = hueso("torso");
        cabeza = hueso("cabeza");
        luz = hueso("luz");
        manos = new ModelPart[] {hueso("manoD"), hueso("manoI")};
        faldones = serie("faldon");
        cola = serie("cola");
        pelvis = new ModelPart[] {cadera};
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> ARANAZO;
            case ATAQUE_LARGO -> SALTO;
            case AGARRAR -> AGARRADO;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case DERRIBADO -> DERRIBADO;
            case LANZADO -> LANZADO;
            case ENRAIZADO -> ENRAIZADO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Rastrero e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -40, 20) * Mth.DEG_TO_RAD;
        float desfase = desfase(e);
        animateWalk(ARRASTRARSE, paso + desfase, fuerzaPaso, 1.9F, 2.5F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? MUERTE : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        boolean brusco = a == Accion.TAMBALEO || a == Accion.DERRIBADO || a == Accion.LANZADO || a == Accion.AGARRAR;
        fundir(e, edad, muerto ? -1 : a.ordinal(), brusco ? 1.5F : muerto ? 2.5F : 3);
        // panza arriba descansa sobre la espalda; aturdido, sobre el pecho; si no, sobre las manos
        if (muerto || a == Accion.DERRIBADO) apoyar(root(), new ModelPart[] {torso}, CUERPO);
        else if (a == Accion.ATURDIDO) apoyar(cadera, new ModelPart[] {torso}, CUERPO);
        else if (a == Accion.AGARRAR) apoyar(cadera, pelvis, CADERA);
        else if (a != Accion.LANZADO && e.onGround()) {
            apoyar(cadera, manos, MANO);
            cadera.y -= Math.max(0, hundido(pelvis, CADERA));
        }
        if (!lejos) {
            moverRopa(e, edad, fuerzaPaso);
            for (int i = 0; i < faldones.length; i++) faldones[i].zRot += (i == 0 ? 1 : -1) * (0.08F + Math.abs(lado) * 0.5F);
            for (int i = 0; i < cola.length; i++) cola[i].yRot += lado * (0.3F + i * 0.2F);
            // el espinazo se dobla contra el suelo en vez de atravesarlo
            if (e.onGround() && !muerto && a != Accion.DERRIBADO && a != Accion.SURGIR) for (ModelPart c : cola) {
                float bajo = hundido(new ModelPart[] {c}, VERTEBRA);
                if (bajo > 0) c.xRot += (float) Math.asin(Math.min(0.9F, bajo / 5));
            }
        }
        float k = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 900F) : 1 + Mth.sin(edad * 0.15F) * 0.05F;
        luz.xScale = luz.yScale = k;
    }
}
