package com.nueveabismos.client;

import com.nueveabismos.entidad.Olvidado;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Figura encorvada, de cara cosida y brazos demasiado largos, con la luz escapándosele por las grietas del pecho. */
final class OlvidadoModelo extends EnemigoModelo<Olvidado> {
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

    private final ModelPart cadera, cabeza, luz, solapaD, solapaI, jironD, jironI;
    private final ModelPart[] capa, pies, apoyos;

    OlvidadoModelo(ResourceManager recursos) {
        super("olvidado", recursos);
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
        solapaD = hueso("solapaD");
        solapaI = hueso("solapaI");
        jironD = hueso("jironD");
        jironI = hueso("jironI");
        capa = serie("capa");
    }

    @Override
    public void setupAnim(Olvidado e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += giroCabeza * Mth.DEG_TO_RAD;
        cabeza.xRot += inclinacion * Mth.DEG_TO_RAD;
        animateWalk(CAMINAR, paso, fuerzaPaso, 1.5F, 2.5F);
        animate(e.reposo, REPOSO, edad);
        animate(e.zarpazo, ZARPAZO, edad);
        animate(e.embestida, EMBESTIDA, edad);
        animate(e.sacudida, SACUDIDA, edad);
        animate(e.tambaleo, TAMBALEO, edad);
        animate(e.aturdido, ATURDIDO, edad);
        animate(e.derribado, DERRIBADO, edad);
        animate(e.lanzado, LANZADO, edad);
        animate(e.enraizado, ENRAIZADO, edad);
        moverRopa(e, edad, fuerzaPaso);
        terminar(edad, e.derribado.isStarted(), e.lanzado.isStarted());
    }

    void terminar(float edad, boolean tumbado, boolean enElAire) {
        // tumbado descansa sobre lo que tenga más abajo; de pie, sobre los pies
        if (tumbado) apoyar(root(), apoyos, CUERPO);
        else if (!enElAire) apoyar(cadera, pies, SUELAS);
        moverFaldones(edad);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 1);
        colgar(solapaD, -1, edad, 5, 0.7F);
        colgar(solapaI, -1, edad, 6, 0.7F);
        // los jirones de los brazos caen casi a plomo
        for (ModelPart j : new ModelPart[] {jironD, jironI}) {
            j.xRot += Mth.clamp(-lugar(j).getNormalizedRotation(new Quaternionf()).getEulerAnglesZYX(new Vector3f()).x, 0, 2.2F);
            colgar(j, 1, edad, 8, 0.8F);
        }
        float latido = 1 + Mth.sin(edad * 0.11F) * 0.035F;
        luz.xScale = luz.yScale = latido;
    }
}
