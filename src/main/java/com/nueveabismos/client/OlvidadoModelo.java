package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Figura encorvada, de cara cosida y brazos demasiado largos, con la luz escapándosele por las grietas del pecho. */
class OlvidadoModelo<T extends EnemigoAbismo> extends EnemigoModelo<T> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(2, 4, 0, 1.5F), giro(4, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, -6), giro(2, 5, 0, 6), giro(4, 0, 0, -6)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, -4), giro(2, 0, 0, -9), giro(4, 0, 0, -4)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 4), giro(2, 0, 0, 9), giro(4, 0, 0, 4)))
            .build();

    /** Arrastra un poco el pie derecho. */
    private static final AnimationDefinition CAMINAR = AnimationDefinition.Builder.withLength(1).looping()
            .addAnimation("musloI", rotar(giro(0, 30, 0, 0), giro(0.25F, -12, 0, 0), giro(0.5F, -32, 0, 0), giro(0.75F, -2, 0, 0), giro(1, 30, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 14, 0, 0), giro(0.25F, 46, 0, 0), giro(0.5F, 2, 0, 0), giro(0.75F, 6, 0, 0), giro(1, 14, 0, 0)))
            .addAnimation("pieI", rotar(giro(0, 22, 0, 0), giro(0.25F, 10, 0, 0), giro(0.5F, -14, 0, 0), giro(0.75F, 0, 0, 0), giro(1, 22, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, -24, 0, 0), giro(0.25F, 2, 0, 0), giro(0.5F, 32, 0, 0), giro(0.75F, 4, 0, 0), giro(1, -24, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 2, 0, 0), giro(0.25F, 4, 0, 0), giro(0.5F, 12, 0, 0), giro(0.75F, 24, 0, 0), giro(1, 2, 0, 0)))
            .addAnimation("pieD", rotar(giro(0, -8, 0, 0), giro(0.25F, 0, 0, 0), giro(0.5F, 30, 0, 0), giro(0.75F, 26, 0, 0), giro(1, -8, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -18, 0, 0), giro(0.5F, 18, 0, 0), giro(1, -18, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 18, 0, 0), giro(0.5F, -18, 0, 0), giro(1, 18, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 6, -5, 3), giro(0.5F, 6, 5, -3), giro(1, 6, -5, 3)))
            .addAnimation("cadera", mover(paso(0, 0, -0.7F, 0), paso(0.25F, 0, 0, 0), paso(0.5F, 0, -0.7F, 0), paso(0.75F, 0, 0, 0), paso(1, 0, -0.7F, 0)))
            .build();

    // El golpe cae en 0.85 s (tick 17), igual que en Olvidado.ticksAviso
    private static final AnimationDefinition ZARPAZO = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -22, 28, 0), giro(0.74F, -26, 34, 0),
                    giro(0.85F, 34, -22, 0), giro(1.1F, 34, -26, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -130, 0, 30), giro(0.74F, -150, 0, 34),
                    giro(0.85F, -35, 0, -20), giro(1.1F, -25, 0, -22), giro(1.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.6F, 30, 0, -20), giro(0.88F, -40, 0, -10), giro(1.5F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -50, 0, 0), giro(0.74F, -62, 0, 0), giro(0.85F, 22, 0, 0), giro(1.1F, 18, 0, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(0.6F, 35, 0, 0), giro(0.85F, -20, 0, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.6F, 14, 0, 0), giro(0.85F, -24, 0, 0), giro(1.1F, -24, 0, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.6F, 10, 0, 0), giro(0.85F, 18, 0, 0), giro(1.1F, 18, 0, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.85F, 16, 0, 0), giro(1.1F, 16, 0, 0), giro(1.5F, 0, 0, 0)))
            .build();

    // Derecha en 0.75 s (tick 15) e izquierda en 1.4 s (tick 28), igual que en Olvidado.DOBLE
    private static final AnimationDefinition DOBLE = AnimationDefinition.Builder.withLength(2.1F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.3F, -18, 32, 0), giro(0.64F, -24, 40, 0), giro(0.75F, 30, -24, 0),
                    giro(0.95F, 22, -36, 0), giro(1.29F, 2, -46, 0), giro(1.4F, 38, 26, 0), giro(1.65F, 36, 32, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.64F, 14, -26, 0), giro(0.75F, -14, 14, 0), giro(1.29F, 0, 30, 0), giro(1.4F, -18, -14, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -115, 0, 40), giro(0.64F, -140, 0, 48), giro(0.75F, -40, 0, -24),
                    giro(0.95F, -20, 0, -22), giro(1.4F, 38, 0, 24), giro(1.65F, 34, 0, 20), giro(2.1F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -45, 0, 0), giro(0.64F, -58, 0, 0), giro(0.75F, 22, 0, 0), giro(1, 14, 0, 0), giro(1.4F, -30, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.64F, 24, 0, -20), giro(0.8F, 20, 0, -34), giro(1.05F, -110, 0, -44), giro(1.29F, -138, 0, -50),
                    giro(1.4F, -40, 0, 24), giro(1.65F, -26, 0, 26), giro(2.1F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.8F, -30, 0, 0), giro(1.29F, -60, 0, 0), giro(1.4F, 18, 0, 0), giro(1.65F, 14, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.64F, 10, 0, 0), giro(0.75F, -24, 0, 0), giro(1.1F, -8, 0, 0), giro(1.4F, 18, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.75F, 18, 0, 0), giro(1.4F, 10, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.75F, 14, 0, 0), giro(1.1F, -6, 0, 0), giro(1.4F, -28, 0, 0), giro(1.65F, -26, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.75F, 6, 0, 0), giro(1.1F, 26, 0, 0), giro(1.4F, 20, 0, 0), giro(2.1F, 0, 0, 0)))
            .build();

    /** Se abre paso con las manos por delante y se sacude al terminar. */
    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, -6, 0, 0), giro(0.35F, -14, 10, 5), giro(0.6F, 34, -8, -4), giro(0.9F, 22, 4, 0), giro(1.05F, -12, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -26, 0, 0), giro(0.4F, -30, 12, 10), giro(0.7F, 26, -10, -8), giro(1, -22, 6, 10), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -165, 0, 10), giro(0.3F, -150, 0, 16), giro(0.5F, -70, 0, 34), giro(0.8F, -16, 0, 26), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -140, 0, -12), giro(0.2F, -170, 0, -8), giro(0.6F, -80, 0, -36), giro(0.9F, -10, 0, -24), giro(1.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 10, 0, 0), giro(0.3F, -40, 0, 0), giro(0.6F, 0, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -30, 0, 0), giro(0.25F, 10, 0, 0), giro(0.5F, -45, 0, 0), giro(0.8F, 0, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.6F, -52, 0, 0), giro(0.85F, -30, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.6F, 60, 0, 0), giro(0.85F, 34, 0, 0), giro(1.2F, 0, 0, 0)))
            .build();

    /** Se le va la fuerza, le fallan las piernas y cae de espaldas. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.22F, -8, 0, 0), giro(0.42F, -44, 0, 0), giro(0.58F, -88, 0, 0), giro(0.66F, -83, 0, 0), giro(0.76F, -88, 0, 0), giro(1.6F, -88, 0, 0)))
            .addAnimation("torso", rotar(giro(0, -26, 14, 6), giro(0.2F, -40, 18, 8), giro(0.58F, -10, 6, 0), giro(0.7F, -17, 0, 0), giro(1.6F, -17, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -24, 0, 12), giro(0.25F, -34, 14, 16), giro(0.58F, 18, 0, 0), giro(0.72F, -6, 24, 8), giro(1.6F, -4, 30, 10)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 50), giro(0.25F, -90, 0, 58), giro(0.58F, -50, 0, 78), giro(0.74F, 0, 0, 74), giro(1.6F, 0, 0, 70)))
            .addAnimation("brazoI", rotar(giro(0, -30, 0, -40), giro(0.25F, -70, 0, -62), giro(0.58F, -70, 0, -70), giro(0.78F, 0, 0, -58), giro(1.6F, 0, 0, -54)))
            .addAnimation("codoD", rotar(giro(0, -20, 0, 0), giro(0.58F, -40, 0, 0), giro(0.74F, 20, 0, 0), giro(1.6F, 20, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -20, 0, 0), giro(0.58F, -50, 0, 0), giro(0.78F, 14, 0, 0), giro(1.6F, 14, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.25F, -34, 0, 4), giro(0.5F, -46, 0, 6), giro(0.74F, -14, 0, 8), giro(1.6F, -14, 0, 8)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.25F, 52, 0, 0), giro(0.5F, 44, 0, 0), giro(0.74F, 22, 0, 0), giro(1.6F, 22, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.25F, -20, 0, -4), giro(0.5F, -26, 0, -8), giro(0.74F, 2, 0, -10), giro(1.6F, 2, 0, -10)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.25F, 38, 0, 0), giro(0.5F, 24, 0, 0), giro(0.74F, 4, 0, 0), giro(1.6F, 4, 0, 0)))
            .build();

    /** El que muere derribado o por el aire ya no se levanta. */
    private static final AnimationDefinition TENDIDO = AnimationDefinition.Builder.withLength(0.5F)
            .addAnimation("root", rotar(giro(0, -88, 0, 0), giro(0.5F, -88, 0, 0)))
            .addAnimation("torso", rotar(giro(0, -24, 0, 0), giro(0.5F, -17, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -20, 0, 0), giro(0.5F, -4, -26, -8)))
            .addAnimation("brazoD", rotar(giro(0, -30, 0, 80), giro(0.5F, 0, 0, 62)))
            .addAnimation("brazoI", rotar(giro(0, -30, 0, -80), giro(0.5F, 0, 0, -76)))
            .addAnimation("musloD", rotar(giro(0, -24, 0, 4), giro(0.5F, -10, 0, 8)))
            .addAnimation("piernaD", rotar(giro(0, 34, 0, 0), giro(0.5F, 18, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, -6), giro(0.5F, 2, 0, -12)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -20, 20, 6), giro(0.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -14, -26, 12), giro(0.35F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.06F, -18, 0, 30), giro(0.35F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.06F, -18, 0, -30), giro(0.35F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.06F, -25, 0, 0), giro(0.35F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.06F, -25, 0, 0), giro(0.35F, 0, 0, 0)))
            .build();

    // Se recoge, corre desde el tick 13 y golpea en el 20
    private static final AnimationDefinition EMBESTIDA = AnimationDefinition.Builder.withLength(1.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -30, 0, 0), giro(0.6F, -36, 0, 0),
                    giro(0.72F, 30, 0, 0), giro(0.9F, 34, 0, 0), giro(1, 54, 0, 0), giro(1.3F, 50, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, 45, 0, 40), giro(0.6F, 55, 0, 50),
                    giro(0.9F, 40, 0, 30), giro(1, -130, 0, -5), giro(1.3F, -120, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.35F, 45, 0, -40), giro(0.6F, 55, 0, -50),
                    giro(0.9F, 40, 0, -30), giro(1, -130, 0, 5), giro(1.3F, -120, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -45, 0, 0), giro(0.9F, -30, 0, 0), giro(1, 20, 0, 0), giro(1.3F, 16, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -45, 0, 0), giro(0.9F, -30, 0, 0), giro(1, 20, 0, 0), giro(1.3F, 16, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, 24, 0, 0), giro(0.9F, -30, 0, 0), giro(1.3F, -36, 0, 0), giro(1.9F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition DERRIBADO = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("root", rotar(giro(0, -40, 0, 0), giro(0.15F, -88, 0, 0), giro(0.95F, -88, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -60, 0, 60), giro(0.2F, 0, 0, 80), giro(0.95F, 0, 0, 70), giro(1.4F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -60, 0, -60), giro(0.2F, 0, 0, -80), giro(0.95F, 0, 0, -70), giro(1.4F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, -40, 0, 0), giro(0.25F, -14, 0, 0), giro(0.95F, -14, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 40, 0, 0), giro(0.25F, 24, 0, 0), giro(0.95F, 24, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.2F, -17, 0, 0), giro(0.95F, -17, 0, 0), giro(1.2F, 24, 0, 0), giro(1.4F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition LANZADO = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.2F, -45, 0, 0), giro(0.6F, -75, 0, 0)))
            .addAnimation("root", mover(paso(0, 0, 0, 0), paso(0.6F, 0, -12, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.2F, -110, 0, 50), giro(0.6F, -90, 0, 70)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.2F, -110, 0, -50), giro(0.6F, -90, 0, -70)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.3F, -46, 0, 6), giro(0.6F, -30, 0, 8)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.3F, 60, 0, 0), giro(0.6F, 34, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.3F, -20, 0, -6), giro(0.6F, -8, 0, -8)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.3F, 34, 0, 0), giro(0.6F, 20, 0, 0)))
            .build();

    private static final AnimationDefinition ENRAIZADO = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("torso", rotar(giro(0, 14, -14, 0), giro(0.4F, 20, 14, 4), giro(0.8F, 14, -14, 0)))
            .addAnimation("cabeza", rotar(giro(0, -20, 14, 0), giro(0.4F, -10, -14, 0), giro(0.8F, -20, 14, 0)))
            .addAnimation("brazoD", rotar(giro(0, 20, 0, 6), giro(0.4F, 30, 0, 14), giro(0.8F, 20, 0, 6)))
            .addAnimation("brazoI", rotar(giro(0, 30, 0, -14), giro(0.4F, 20, 0, -6), giro(0.8F, 30, 0, -14)))
            .addAnimation("codoD", rotar(giro(0, -40, 0, 0), giro(0.4F, -20, 0, 0), giro(0.8F, -40, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -20, 0, 0), giro(0.4F, -40, 0, 0), giro(0.8F, -20, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -38, 18, 8), giro(0.4F, -20, 8, 4), giro(0.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.15F, -25, 0, 14), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -50, 0, 60), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -50, 0, -60), giro(0.7F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.15F, 24, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -30, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -30, 0, 0), giro(0.7F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("torso", rotar(giro(0, 38, -6, 0), giro(0.8F, 44, 6, 0), giro(1.6F, 38, -6, 0)))
            .addAnimation("cabeza", rotar(giro(0, 22, 0, -10), giro(0.8F, 26, 0, 10), giro(1.6F, 22, 0, -10)))
            .addAnimation("brazoD", rotar(giro(0, -30, 0, 5), giro(0.8F, -24, 0, 9), giro(1.6F, -30, 0, 5)))
            .addAnimation("brazoI", rotar(giro(0, -24, 0, -9), giro(0.8F, -30, 0, -5), giro(1.6F, -24, 0, -9)))
            .addAnimation("musloD", rotar(giro(0, -20, 0, 0), giro(1.6F, -20, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 34, 0, 0), giro(1.6F, 34, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, -24, 0, 0), giro(1.6F, -24, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 40, 0, 0), giro(1.6F, 40, 0, 0)))
            .addAnimation("cadera", mover(paso(0, 0, -1, 0), paso(1.6F, 0, -1, 0)))
            .build();

    private static final float[][] SUELAS = {{0, 1.15F, 1.6F}, {0, 1.15F, -3.6F}}, CUERPO = {{0, 0, 3.6F}, {0, -9, 3.6F}, {0, 1, 0}};

    /** Por dónde toca el suelo tumbado; los más gruesos lo cambian. */
    protected float[][] cuerpo = CUERPO;
    private final ModelPart cadera, cabeza, luz;
    private final ModelPart[] capa, solapas, jirones, pies, apoyos;

    OlvidadoModelo(ResourceManager recursos) { this("olvidado", recursos); }

    /** Los que comparten su esqueleto parten de la misma postura y cambian lo que haga falta. */
    protected OlvidadoModelo(String nombre, ResourceManager recursos) {
        super(nombre, recursos);
        postura("torso", 17, 0, 0);
        postura("cabeza", -7, 0, -7);
        postura("brazoD", -22, 0, 9);
        postura("codoD", -26, 0, 0);
        postura("brazoI", -18, 0, -9);
        postura("codoI", -20, 0, 0);
        postura("musloD", -9, 0, 2);
        postura("piernaD", 14, 0, 0);
        postura("pieD", -5, 0, 0);
        postura("musloI", -3, 0, -2);
        postura("piernaI", 9, 0, 0);
        postura("pieI", -6, 0, 0);
        cadera = hueso("cadera");
        cabeza = hueso("cabeza");
        pies = new ModelPart[] {hueso("pieD"), hueso("pieI")};
        apoyos = new ModelPart[] {hueso("pieD"), hueso("pieI"), hueso("torso"), cabeza};
        luz = hueso("luz");
        solapas = serie("solapa");
        jirones = serie("jiron");
        capa = serie("capa");
    }

    /** Animación de lo que está haciendo, o null. */
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> ZARPAZO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_LARGO -> EMBESTIDA;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case DERRIBADO -> DERRIBADO;
            case LANZADO -> LANZADO;
            case ENRAIZADO -> ENRAIZADO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    /** Cómo muere, según esté ya por los suelos o no. */
    protected AnimationDefinition caida(boolean tumbado) { return tumbado ? TENDIDO : MUERTE; }

    @Override
    public void setupAnim(T e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += giroCabeza * Mth.DEG_TO_RAD;
        cabeza.xRot += inclinacion * Mth.DEG_TO_RAD;
        float desfase = desfase(e);
        animateWalk(CAMINAR, paso + desfase, fuerzaPaso, 1.5F, 2.5F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? caida(e.murioTumbado) : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        boolean brusco = a == Accion.TAMBALEO || a == Accion.DERRIBADO || a == Accion.LANZADO;
        fundir(e, edad, muerto ? -1 : a.ordinal(), brusco ? 1.5F : muerto ? 2.5F : 4);
        if (!lejos) moverRopa(e, edad, fuerzaPaso);
        terminar(edad, muerto || a == Accion.DERRIBADO, a == Accion.LANZADO);
        // la luz del pecho se apaga con él
        if (muerto) luz.xScale = luz.yScale = Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 900F);
    }

    void terminar(float edad, boolean tumbado, boolean enElAire) {
        // tumbado descansa sobre lo que tenga más abajo; de pie, sobre los pies
        if (tumbado) apoyar(root(), apoyos, cuerpo);
        else if (!enElAire) apoyar(cadera, pies, SUELAS);
        if (lejos) return;
        moverFaldones(edad);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 1);
        for (int i = 0; i < solapas.length; i++) colgar(solapas[i], -1, edad, 5 + i, 0.7F);
        // los jirones de los brazos caen casi a plomo
        for (ModelPart j : jirones) {
            j.xRot += Mth.clamp(-lugar(j).getNormalizedRotation(new Quaternionf()).getEulerAnglesZYX(new Vector3f()).x, 0, 2.2F);
            colgar(j, 1, edad, 8, 0.8F);
        }
        float latido = 1 + Mth.sin(edad * 0.11F) * 0.035F;
        luz.xScale = luz.yScale = latido;
    }
}
