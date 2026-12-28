package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Novia;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Muy erguida, con el ramo en las manos y el velo flotando: cada una con su tocado y su banda. */
final class NoviaModelo extends OlvidadoModelo<Novia> {
    /** De arriba abajo con las uñas en 1 s (tick 20). */
    private static final AnimationDefinition ARANAZO = AnimationDefinition.Builder.withLength(1.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -14, 24, 0), giro(0.9F, -20, 32, 0), giro(1, 28, -24, 0), giro(1.25F, 28, -28, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.9F, 12, -24, 14), giro(1, -18, 16, 0), giro(1.25F, -18, 18, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -120, 0, 24), giro(0.9F, -146, 0, 30), giro(1, -44, 0, -20), giro(1.25F, -34, 0, -24), giro(1.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.9F, -20, 0, 0), giro(1, 24, 0, 0), giro(1.25F, 20, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(0.9F, 34, 0, 0), giro(1, -20, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.9F, -10, 0, 0), giro(1, 24, 0, -26), giro(1.25F, 24, 0, -26), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(1, -28, 0, 0), giro(1.25F, -26, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(1, 16, 0, 0), giro(1.25F, 16, 0, 0), giro(1.9F, 0, 0, 0)))
            .build();

    /** Una mano en 0.8 s (tick 16) y la otra en 1.45 s (tick 29). */
    private static final AnimationDefinition ZARPAS = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -8, 30, 0), giro(0.7F, -10, 38, 0), giro(0.8F, 22, -26, 0), giro(1.05F, 10, -34, 0), giro(1.35F, 2, -42, 0), giro(1.45F, 28, 28, 0), giro(1.7F, 26, 32, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.7F, 8, -30, 0), giro(0.8F, -14, 20, 12), giro(1.35F, 0, 32, 0), giro(1.45F, -18, -20, -12), giro(1.7F, -16, -22, -10), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -60, 0, 44), giro(0.7F, -74, 0, 60), giro(0.8F, -66, 0, -20), giro(1.05F, -40, 0, -24), giro(1.45F, 24, 0, 20), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -24, 0, 0), giro(0.8F, 30, 0, 0), giro(1.45F, -20, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, 20, 0, -14), giro(1.05F, -60, 0, -50), giro(1.35F, -76, 0, -64), giro(1.45F, -66, 0, 20), giro(1.7F, -50, 0, 24), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.35F, -6, 0, 0), giro(1.45F, 50, 0, 0), giro(1.7F, 44, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.8F, -24, 0, 0), giro(1.45F, 14, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.8F, 14, 0, 0), giro(1.45F, -26, 0, 0), giro(1.7F, -24, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    /** Echa el cuerpo atrás y se desliza con las manos por delante (ticks 13 a 22). */
    private static final AnimationDefinition DESLIZAR = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -14, 0, 0), giro(0.6F, -18, 0, 0), giro(0.7F, 34, 0, 0), giro(1, 38, 0, 0), giro(1.1F, 22, -20, 0), giro(1.4F, 22, -22, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, 16, 0, 18), giro(0.7F, -34, 0, 0), giro(1.1F, -18, 14, 0), giro(1.4F, -18, 14, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -20, 0, 10), giro(0.6F, -10, 0, 20), giro(0.7F, -74, 0, 14), giro(1, -88, 0, 26), giro(1.1F, -60, 0, -22), giro(1.4F, -52, 0, -24), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -20, 0, -10), giro(0.6F, -10, 0, -20), giro(0.7F, -74, 0, -14), giro(1, -88, 0, -26), giro(1.1F, -60, 0, 22), giro(1.4F, -52, 0, 24), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -30, 0, 0), giro(0.7F, 30, 0, 0), giro(1.4F, 30, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -30, 0, 0), giro(0.7F, 30, 0, 0), giro(1.4F, 30, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.7F, 24, 0, 0), giro(1.1F, -30, 0, 0), giro(1.4F, -28, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.7F, -14, 0, 0), giro(1.1F, 18, 0, 0), giro(1.4F, 18, 0, 0), giro(2.2F, 0, 0, 0)))
            .build();

    /** Se recoge la falda y da una vuelta entera que acaba en 1.6 s (tick 32). */
    private static final AnimationDefinition VUELO = AnimationDefinition.Builder.withLength(2.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, 20, 24, 0), giro(1.3F, 28, 34, 0), giro(1.45F, -8, 0, 0), giro(1.6F, -14, 0, 0), giro(2, -10, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, 14, 0, 10), giro(1.3F, 18, 0, -10), giro(1.6F, -22, 0, 0), giro(2, -18, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -10, 0, -24), giro(1.3F, -14, 0, -30), giro(1.45F, 0, 0, 66), giro(1.6F, 4, 0, 80), giro(2, 2, 0, 74), giro(2.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -10, 0, 24), giro(1.3F, -14, 0, 30), giro(1.45F, 0, 0, -66), giro(1.6F, 4, 0, -80), giro(2, 2, 0, -74), giro(2.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.3F, -20, 0, 0), giro(1.45F, 40, 0, 0), giro(2, 40, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.3F, -20, 0, 0), giro(1.45F, 40, 0, 0), giro(2, 40, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon1", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, -38, 0, 0), giro(1.7F, -46, 0, 0), giro(2, -20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon2", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, -38, 0, 0), giro(1.7F, -46, 0, 0), giro(2, -20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon3", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, -38, 0, 0), giro(1.7F, -46, 0, 0), giro(2, -20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon4", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, 38, 0, 0), giro(1.7F, 46, 0, 0), giro(2, 20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon5", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, 38, 0, 0), giro(1.7F, 46, 0, 0), giro(2, 20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon6", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.45F, 38, 0, 0), giro(1.7F, 46, 0, 0), giro(2, 20, 0, 0), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon7", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.5F, 0, 0, 42), giro(1.7F, 0, 0, 46), giro(2, 0, 0, 18), giro(2.7F, 0, 0, 0)))
            .addAnimation("faldon8", rotar(giro(0, 0, 0, 0), giro(1.3F, 0, 0, 0), giro(1.5F, 0, 0, -42), giro(1.7F, 0, 0, -46), giro(2, 0, 0, -18), giro(2.7F, 0, 0, 0)))
            .build();

    /** Se tapa la cara, solloza y acaba en un grito. */
    private static final AnimationDefinition LLANTO = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, 26, 0, 0), giro(0.7F, 30, 0, 5), giro(1, 28, 0, -5), giro(1.3F, 32, 0, 5), giro(1.6F, 34, 0, 0), giro(1.75F, -30, 0, 0), giro(2.1F, -34, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 24, 0, 0), giro(0.7F, 26, 12, 0), giro(1, 26, -12, 0), giro(1.3F, 28, 12, 0), giro(1.6F, 30, 0, 0), giro(1.75F, -34, 0, 0), giro(2.1F, -38, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -74, 0, -16), giro(1.6F, -80, 0, -18), giro(1.75F, -30, 0, 54), giro(2.1F, -26, 0, 66), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -74, 0, 16), giro(1.6F, -80, 0, 18), giro(1.75F, -30, 0, -54), giro(2.1F, -26, 0, -66), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -40, 0, 0), giro(1.6F, -46, 0, 0), giro(1.75F, 46, 0, 0), giro(2.1F, 48, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -40, 0, 0), giro(1.6F, -46, 0, 0), giro(1.75F, 46, 0, 0), giro(2.1F, 48, 0, 0), giro(2.2F, 0, 0, 0)))
            .build();

    /** Coge impulso y lo lanza por alto en 1.2 s (tick 24). */
    private static final AnimationDefinition RAMO = AnimationDefinition.Builder.withLength(2)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, 6, 0, 0), giro(0.9F, 26, 0, 0), giro(1.2F, -24, 0, 0), giro(1.5F, -26, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 0, 0, 14), giro(0.9F, -6, 0, -10), giro(1.2F, -18, 0, 0), giro(1.5F, -20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, 0), giro(0.9F, 10, 0, 0), giro(1.2F, -126, 0, -6), giro(1.5F, -134, 0, -8), giro(2, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.9F, 10, 0, 0), giro(1.2F, 50, 0, 0), giro(1.5F, 50, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.9F, 8, 0, 16), giro(1.2F, -60, 0, 40), giro(1.5F, -60, 0, 40), giro(2, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.9F, -20, 0, 0), giro(1.2F, 0, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.9F, 34, 0, 0), giro(1.2F, 0, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.9F, -20, 0, 0), giro(1.2F, 0, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.9F, 34, 0, 0), giro(1.2F, 0, 0, 0), giro(2, 0, 0, 0)))
            .build();

    /** A manotazos por el ramo. */
    private static final AnimationDefinition RINA = AnimationDefinition.Builder.withLength(0.7F).looping()
            .addAnimation("torso", rotar(giro(0, 30, -22, 0), giro(0.18F, 34, 20, 0), giro(0.35F, 30, -16, 6), giro(0.53F, 34, 24, -6), giro(0.7F, 30, -22, 0)))
            .addAnimation("cabeza", rotar(giro(0, -14, 18, 10), giro(0.18F, -10, -20, -10), giro(0.35F, -16, 16, 8), giro(0.53F, -10, -18, -10), giro(0.7F, -14, 18, 10)))
            .addAnimation("brazoD", rotar(giro(0, -90, 0, 10), giro(0.18F, -30, 0, -20), giro(0.35F, -100, 0, 20), giro(0.53F, -34, 0, -14), giro(0.7F, -90, 0, 10)))
            .addAnimation("codoD", rotar(giro(0, 30, 0, 0), giro(0.7F, 30, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -34, 0, 16), giro(0.18F, -96, 0, -14), giro(0.35F, -30, 0, 18), giro(0.53F, -90, 0, -20), giro(0.7F, -34, 0, 16)))
            .addAnimation("codoI", rotar(giro(0, 30, 0, 0), giro(0.7F, 30, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, -16, 0, 6), giro(0.7F, -16, 0, 6)))
            .addAnimation("piernaD", rotar(giro(0, 26, 0, 0), giro(0.7F, 26, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, -16, 0, -6), giro(0.7F, -16, 0, -6)))
            .addAnimation("piernaI", rotar(giro(0, 26, 0, 0), giro(0.7F, 26, 0, 0)))
            .build();

    /** Se tira del velo y grita en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 30, 0, 0), giro(1.15F, 36, 0, 0), giro(1.3F, -26, 0, 0), giro(1.9F, -22, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 16, 30, 0), giro(0.6F, 16, -30, 0), giro(0.8F, 16, 30, 0), giro(1, 20, -30, 0), giro(1.15F, 24, 0, 0), giro(1.3F, -36, 0, 0), giro(1.9F, -32, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -120, 0, -14), giro(1.15F, -126, 0, -18), giro(1.3F, -30, 0, 70), giro(1.9F, -30, 0, 64), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -120, 0, 14), giro(1.15F, -126, 0, 18), giro(1.3F, -30, 0, -70), giro(1.9F, -30, 0, -64), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -40, 0, 0), giro(1.15F, -46, 0, 0), giro(1.3F, 40, 0, 0), giro(1.9F, 40, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -40, 0, 0), giro(1.15F, -46, 0, 0), giro(1.3F, 40, 0, 0), giro(1.9F, 40, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    private final ModelPart ramo;
    private final ModelPart[] velo, tocados, bandas;

    NoviaModelo(ResourceManager recursos) {
        super("novia", recursos);
        postura("torso", 2, 0, 0);
        postura("cabeza", 6, 0, -5);
        postura("brazoD", -20, 0, 6);
        postura("codoD", -62, 0, 0);
        postura("brazoI", -26, 0, -4);
        postura("codoI", -56, 0, 0);
        postura("musloD", 2, 0, 2);
        postura("piernaD", 4, 0, 0);
        postura("pieD", -6, 0, 0);
        postura("musloI", -4, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -2, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -11 : 14, 0, 0);
        postura("faldon7", 0, 0, 12);
        postura("faldon8", 0, 0, -12);
        hondo = 1.1F;
        ramo = hueso("ramo");
        velo = serie("velo");
        tocados = serie("tocado");
        bandas = serie("banda");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> ARANAZO;
            case ATAQUE_DOBLE -> ZARPAS;
            case ATAQUE_LARGO -> DESLIZAR;
            case ATAQUE_IMPARABLE -> VUELO;
            case CONJURAR -> LLANTO;
            case ESCRIBIR -> RAMO;
            case DISPUTAR -> RINA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Novia e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.6F, edad, giroCabeza, inclinacion);
        int cual = e.cual();
        for (int i = 0; i < tocados.length; i++) tocados[i].visible = i == cual;
        for (int i = 0; i < bandas.length; i++) bandas[i].visible = i == cual;
        ramo.visible = e.conRamo();
        if (e.isAlive() && e.accion() == Accion.ATAQUE_IMPARABLE) root().yRot += Mth.clamp((e.tiempoAccion() + edad - e.tickCount - 25) / 8, 0, 1) % 1 * Mth.TWO_PI;
        if (lejos) return;
        for (int i = 0; i < velo.length; i++) colgar(velo[i], 1, edad, i, 1);
    }
}
