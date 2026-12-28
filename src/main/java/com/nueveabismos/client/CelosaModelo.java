package com.nueveabismos.client;

import com.nueveabismos.entidad.Celosa;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Tiesa y tranquila: la aguja cuelga de una mano y el ovillo descansa en la otra. Se inclina de golpe, como quien se asoma a una ventana. */
final class CelosaModelo extends OlvidadoModelo<Celosa> {
    /** Puntadas en el aire, cada vez más deprisa, y el tirón final en 2.5 s (tick 50). */
    private static final AnimationDefinition COSER = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -8, 14, 0), giro(1.2F, -10, -8, 0), giro(1.9F, -10, 14, 0), giro(2.3F, -20, 0, 0), giro(2.5F, 14, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, 14, -14, 12), giro(1.2F, 10, 10, -12), giro(1.9F, 14, -14, 14), giro(2.3F, -16, 0, 0), giro(2.5F, 6, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -70, 0, 30), giro(0.7F, -40, 0, -24), giro(1.1F, -84, 0, 34), giro(1.35F, -44, 0, -24), giro(1.65F, -90, 0, 36), giro(1.85F, -46, 0, -24),
                    giro(2.1F, -100, 0, 40), giro(2.3F, -110, 0, 50), giro(2.5F, -20, 0, 50)))
            .addAnimation("aguja", rotar(giro(0, 0, 0, 0), giro(0.4F, -60, 0, 0), giro(2.3F, -60, 0, 0), giro(2.5F, -30, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -34, 0, 0), giro(1.2F, -44, 0, -10), giro(2.3F, -60, 0, -20), giro(2.5F, 0, 0, -40)))
            .addAnimation("ovillo", rotar(giro(0, 0, 0, 0), giro(1, 220, 0, 0), giro(1.8F, 520, 0, 0), giro(2.5F, 1080, 0, 0)))
            .build();

    // Estocada a fondo en 0.9 s (tick 18)
    private static final AnimationDefinition ESTOCADA = AnimationDefinition.Builder.withLength(1.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -6, 38, 0), giro(0.8F, -8, 46, 0), giro(0.9F, 24, -34, 0), giro(1.15F, 24, -36, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.8F, 4, -40, 12), giro(0.9F, -16, 26, 0), giro(1.15F, -16, 28, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -10, 0, 20), giro(0.8F, 8, 0, 26), giro(0.9F, -70, 0, -10), giro(1.15F, -68, 0, -10), giro(1.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.8F, -60, 0, 0), giro(0.9F, 38, 0, 0), giro(1.15F, 38, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("aguja", rotar(giro(0, 0, 0, 0), giro(0.4F, -56, 0, 0), giro(0.9F, -70, 0, 0), giro(1.15F, -70, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.8F, -10, 0, 0), giro(0.9F, 50, 0, -30), giro(1.15F, 46, 0, -28), giro(1.7F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.9F, -34, 0, 0), giro(1.15F, -32, 0, 0), giro(1.7F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.9F, 22, 0, 0), giro(1.15F, 22, 0, 0), giro(1.7F, 0, 0, 0)))
            .build();

    // Dos puntadas, en 0.85 s y en 1.5 s (ticks 17 y 30)
    private static final AnimationDefinition PUNTADAS = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -10, 26, 0), giro(0.75F, -12, 32, 0), giro(0.85F, 26, -20, 0), giro(1.1F, 4, 24, 0), giro(1.4F, 0, 34, 0), giro(1.5F, 32, -30, 0), giro(1.75F, 30, -32, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.75F, 8, -26, 0), giro(0.85F, -16, 16, 14), giro(1.4F, 6, -28, 0), giro(1.5F, -20, 22, -14), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -80, 0, 30), giro(0.75F, -110, 0, 34), giro(0.85F, -36, 0, -14), giro(1.1F, -40, 0, 20), giro(1.4F, -6, 0, 30), giro(1.5F, -64, 0, -12), giro(1.75F, -62, 0, -12), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.75F, -40, 0, 0), giro(0.85F, 32, 0, 0), giro(1.4F, -50, 0, 0), giro(1.5F, 38, 0, 0), giro(1.75F, 38, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("aguja", rotar(giro(0, 0, 0, 0), giro(0.4F, -60, 0, 0), giro(1.75F, -70, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.85F, -18, 0, 0), giro(1.1F, -8, 0, 0), giro(1.5F, -32, 0, 0), giro(1.75F, -30, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    // Se encoge y recoge la hebra dando una vuelta entera, que acaba en 1.4 s (tick 28)
    private static final AnimationDefinition RECOGER = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 30, 20, 0), giro(1.05F, 36, 26, 0), giro(1.2F, -6, 0, 0), giro(1.4F, -14, 0, 0), giro(1.8F, -10, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 16, 0, 0), giro(1.05F, 20, 0, 10), giro(1.4F, -20, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -24, 0, -34), giro(1.05F, -28, 0, -40), giro(1.2F, 0, 0, 74), giro(1.4F, 6, 0, 82), giro(1.8F, 4, 0, 76), giro(2.5F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.05F, -20, 0, 0), giro(1.2F, 36, 0, 0), giro(1.8F, 36, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("aguja", rotar(giro(0, 0, 0, 0), giro(1.05F, -30, 0, 0), giro(1.2F, -70, 0, 0), giro(1.8F, -70, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(1.05F, -14, 0, 30), giro(1.2F, 20, 0, -60), giro(1.8F, 20, 0, -56), giro(2.5F, 0, 0, 0)))
            .build();

    private final ModelPart ovillo, llaves;
    private final ModelPart[] velo;

    CelosaModelo(ResourceManager recursos) {
        super("celosa", recursos);
        postura("torso", 3, 0, 0);
        postura("cabeza", 2, 0, -4);
        postura("brazoD", -34, 0, 12);
        postura("codoD", -38, 0, 0);
        postura("aguja", 70, 0, 0);
        postura("brazoI", -42, 0, -10);
        postura("codoI", -58, 0, 0);
        postura("musloD", 3, 0, 2);
        postura("piernaD", 4, 0, 0);
        postura("pieD", -7, 0, 0);
        postura("musloI", -5, 0, -2);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -1, 0, 0);
        // la falda va armada: no cae a plomo
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -11 : 14, 0, 0);
        postura("faldon7", 0, 0, 13);
        postura("faldon8", 0, 0, -13);
        hondo = 1.1F;
        ovillo = hueso("ovillo");
        llaves = hueso("llaves");
        velo = serie("velo");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case CONJURAR -> COSER;
            case ATAQUE -> ESTOCADA;
            case ATAQUE_DOBLE -> PUNTADAS;
            case ATAQUE_IMPARABLE -> RECOGER;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Celosa e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza, inclinacion);
        boolean vivo = !e.muerte.isStarted();
        if (vivo && e.accion() == Accion.ATAQUE_IMPARABLE) root().yRot += Mth.clamp((e.tiempoAccion() + edad - e.tickCount - 21) / 8, 0, 1) % 1 * Mth.TWO_PI;
        if (lejos) return;
        for (int i = 0; i < velo.length; i++) colgar(velo[i], 1, edad, i, 1);
        colgar(llaves, -1, edad, 3, 0.8F);
        ovillo.zRot += Mth.sin(edad * 0.08F) * 0.1F;
    }
}
