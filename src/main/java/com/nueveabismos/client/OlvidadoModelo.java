package com.nueveabismos.client;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.Olvidado;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Figura encorvada y sin rostro, con brazos largos y un hueco luminoso en el pecho. */
public class OlvidadoModelo extends HierarchicalModel<Olvidado> {
    public static final ModelLayerLocation CAPA = new ModelLayerLocation(NueveAbismos.id("olvidado"), "main");

    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(2, 4, 0, 1.5F), giro(4, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, -6), giro(2, 5, 0, 6), giro(4, 0, 0, -6)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, -4), giro(2, 0, 0, -9), giro(4, 0, 0, -4)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 4), giro(2, 0, 0, 9), giro(4, 0, 0, 4)))
            .build();

    private static final AnimationDefinition CAMINAR = AnimationDefinition.Builder.withLength(1).looping()
            .addAnimation("pierna_izq", rotar(giro(0, 35, 0, 0), giro(0.5F, -35, 0, 0), giro(1, 35, 0, 0)))
            .addAnimation("pierna_der", rotar(giro(0, -35, 0, 0), giro(0.5F, 35, 0, 0), giro(1, -35, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -18, 0, 0), giro(0.5F, 18, 0, 0), giro(1, -18, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 18, 0, 0), giro(0.5F, -18, 0, 0), giro(1, 18, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 6, -5, 0), giro(0.5F, 6, 5, 0), giro(1, 6, -5, 0)))
            .build();

    // El golpe cae en 0.85 s (tick 17), igual que en Olvidado.ticksAviso
    private static final AnimationDefinition ZARPAZO = AnimationDefinition.Builder.withLength(1.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -22, 28, 0), giro(0.74F, -26, 34, 0),
                    giro(0.85F, 34, -22, 0), giro(1.1F, 34, -26, 0), giro(1.5F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.35F, -130, 0, 30), giro(0.74F, -150, 0, 34),
                    giro(0.85F, -35, 0, -20), giro(1.1F, -25, 0, -22), giro(1.5F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.6F, 30, 0, -20), giro(0.88F, -40, 0, -10), giro(1.5F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -20, 20, 6), giro(0.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -14, -26, 12), giro(0.35F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.06F, -18, 0, 30), giro(0.35F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.06F, -18, 0, -30), giro(0.35F, 0, 0, 0)))
            .build();

    // Se recoge, corre desde el tick 13 y golpea en el 20
    private static final AnimationDefinition EMBESTIDA = AnimationDefinition.Builder.withLength(1.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, -30, 0, 0), giro(0.6F, -36, 0, 0),
                    giro(0.72F, 30, 0, 0), giro(0.9F, 34, 0, 0), giro(1, 54, 0, 0), giro(1.3F, 50, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.35F, 45, 0, 40), giro(0.6F, 55, 0, 50),
                    giro(0.9F, 40, 0, 30), giro(1, -130, 0, -5), giro(1.3F, -120, 0, 0), giro(1.9F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.35F, 45, 0, -40), giro(0.6F, 55, 0, -50),
                    giro(0.9F, 40, 0, -30), giro(1, -130, 0, 5), giro(1.3F, -120, 0, 0), giro(1.9F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition DERRIBADO = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("root", rotar(giro(0, -40, 0, 0), giro(0.15F, -88, 0, 0), giro(0.95F, -88, 0, 0), giro(1.4F, 0, 0, 0)))
            .addAnimation("root", mover(paso(0, 0, -8, 0), paso(0.15F, 0, -21, 0), paso(0.95F, 0, -21, 0), paso(1.4F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, -60, 0, 60), giro(0.2F, 0, 0, 80), giro(0.95F, 0, 0, 70), giro(1.4F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -60, 0, -60), giro(0.2F, 0, 0, -80), giro(0.95F, 0, 0, -70), giro(1.4F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition LANZADO = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("root", rotar(giro(0, 0, 0, 0), giro(0.2F, -45, 0, 0), giro(0.6F, -75, 0, 0)))
            .addAnimation("root", mover(paso(0, 0, 0, 0), paso(0.6F, 0, -12, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.2F, -110, 0, 50), giro(0.6F, -90, 0, 70)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.2F, -110, 0, -50), giro(0.6F, -90, 0, -70)))
            .build();

    private static final AnimationDefinition ENRAIZADO = AnimationDefinition.Builder.withLength(0.8F).looping()
            .addAnimation("torso", rotar(giro(0, 14, -14, 0), giro(0.4F, 20, 14, 4), giro(0.8F, 14, -14, 0)))
            .addAnimation("cabeza", rotar(giro(0, -20, 14, 0), giro(0.4F, -10, -14, 0), giro(0.8F, -20, 14, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 20, 0, 6), giro(0.4F, 30, 0, 14), giro(0.8F, 20, 0, 6)))
            .addAnimation("brazo_izq", rotar(giro(0, 30, 0, -14), giro(0.4F, 20, 0, -6), giro(0.8F, 30, 0, -14)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -38, 18, 8), giro(0.4F, -20, 8, 4), giro(0.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.15F, -25, 0, 14), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.12F, -50, 0, 60), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.12F, -50, 0, -60), giro(0.7F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(1.6F).looping()
            .addAnimation("torso", rotar(giro(0, 38, -6, 0), giro(0.8F, 44, 6, 0), giro(1.6F, 38, -6, 0)))
            .addAnimation("cabeza", rotar(giro(0, 22, 0, -10), giro(0.8F, 26, 0, 10), giro(1.6F, 22, 0, -10)))
            .addAnimation("brazo_der", rotar(giro(0, -30, 0, 5), giro(0.8F, -24, 0, 9), giro(1.6F, -30, 0, 5)))
            .addAnimation("brazo_izq", rotar(giro(0, -24, 0, -9), giro(0.8F, -30, 0, -5), giro(1.6F, -24, 0, -9)))
            .build();

    private final ModelPart raiz;
    private final ModelPart cabeza;

    public OlvidadoModelo(ModelPart raiz) {
        this.raiz = raiz;
        this.cabeza = raiz.getChild("torso").getChild("cabeza");
    }

    static Keyframe giro(float segundo, float x, float y, float z) {
        return new Keyframe(segundo, KeyframeAnimations.degreeVec(x, y, z), AnimationChannel.Interpolations.CATMULLROM);
    }

    private static Keyframe paso(float segundo, float x, float y, float z) {
        return new Keyframe(segundo, KeyframeAnimations.posVec(x, y, z), AnimationChannel.Interpolations.LINEAR);
    }

    private static AnimationChannel mover(Keyframe... cuadros) {
        return new AnimationChannel(AnimationChannel.Targets.POSITION, cuadros);
    }

    static AnimationChannel rotar(Keyframe... cuadros) {
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, cuadros);
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition torso = raiz.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 16).addBox(-4, -12, -2, 8, 12, 4),
                PartPose.offsetAndRotation(0, 10, 0, 0.22F, 0, 0));
        torso.addOrReplaceChild("cabeza", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -8, -3.5F, 7, 8, 7)
                        .texOffs(28, 0).addBox(-3.5F, -8, -3.5F, 7, 8, 7, new CubeDeformation(0.7F)),
                PartPose.offset(0, -12, -1));
        torso.addOrReplaceChild("brazo_izq",
                CubeListBuilder.create().texOffs(24, 16).addBox(-1, -1, -1.5F, 3, 16, 3),
                PartPose.offsetAndRotation(4.5F, -10.5F, 0, -0.3F, 0, 0));
        torso.addOrReplaceChild("brazo_der",
                CubeListBuilder.create().texOffs(36, 16).addBox(-2, -1, -1.5F, 3, 16, 3),
                PartPose.offsetAndRotation(-4.5F, -10.5F, 0, -0.3F, 0, 0));
        raiz.addOrReplaceChild("falda",
                CubeListBuilder.create().texOffs(0, 36).addBox(-4.5F, 0, -2.5F, 9, 9, 5), PartPose.offset(0, 9.5F, 0));
        raiz.addOrReplaceChild("pierna_izq",
                CubeListBuilder.create().texOffs(28, 36).addBox(-1.5F, 0, -1, 3, 9, 2), PartPose.offset(2.2F, 15, 0));
        raiz.addOrReplaceChild("pierna_der",
                CubeListBuilder.create().texOffs(40, 36).addBox(-1.5F, 0, -1, 3, 9, 2), PartPose.offset(-2.2F, 15, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    public ModelPart root() { return raiz; }

    @Override
    public void setupAnim(Olvidado e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        cabeza.yRot = giroCabeza * ((float) Math.PI / 180F);
        cabeza.xRot = inclinacion * ((float) Math.PI / 180F) - 0.22F;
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
    }
}
