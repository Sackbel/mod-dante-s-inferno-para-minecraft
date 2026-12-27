package com.nueveabismos.client;

import static com.nueveabismos.client.OlvidadoModelo.giro;
import static com.nueveabismos.client.OlvidadoModelo.rotar;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.Lapidario;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Mole encorvada que arrastra su lápida con el brazo derecho. */
public class LapidarioModelo extends HierarchicalModel<Lapidario> {
    public static final ModelLayerLocation CAPA = new ModelLayerLocation(NueveAbismos.id("lapidario"), "main");

    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(5).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(2.5F, 4, 0, 0), giro(5, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, -3), giro(2.5F, 0, 0, -8), giro(5, 0, 0, -3)))
            .build();

    private static final AnimationDefinition CAMINAR = AnimationDefinition.Builder.withLength(1.4F).looping()
            .addAnimation("pierna_izq", rotar(giro(0, 28, 0, 0), giro(0.7F, -28, 0, 0), giro(1.4F, 28, 0, 0)))
            .addAnimation("pierna_der", rotar(giro(0, -28, 0, 0), giro(0.7F, 28, 0, 0), giro(1.4F, -28, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -18, 0, 0), giro(0.7F, 18, 0, 0), giro(1.4F, -18, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 5, 0, 5), giro(0.7F, 5, 0, -5), giro(1.4F, 5, 0, 5)))
            .build();

    private static final AnimationDefinition GUARDIA = AnimationDefinition.Builder.withLength(0.3F)
            .addAnimation("brazo_der", rotar(giro(0, 0, 0, 0), giro(0.3F, -75, -22, 0)))
            .addAnimation("lapida", rotar(giro(0, 0, 0, 0), giro(0.3F, 6, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, 0, 0, 0), giro(0.3F, -55, 25, 0)))
            .build();

    // El barrido cae en 1.1 s (tick 22) y el aplastamiento en 1.5 s (tick 30), igual que en Lapidario.ticksAviso
    private static final AnimationDefinition BARRIDO = AnimationDefinition.Builder.withLength(2)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.45F, -4, 48, 0), giro(0.95F, -6, 60, 0),
                    giro(1.1F, 14, -30, 0), giro(1.35F, 16, -56, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, -75, -22, 0), giro(0.45F, -60, 30, 25), giro(0.95F, -62, 40, 30),
                    giro(1.1F, -78, -10, 0), giro(1.35F, -70, -30, 0), giro(2, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, 6, 0, 0), giro(0.45F, -50, 0, 0), giro(1.35F, -50, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -55, 25, 0), giro(0.5F, 20, 0, -30), giro(1.1F, 30, 0, -45), giro(2, 0, 0, 0)))
            .build();

    private static final AnimationDefinition APLASTAMIENTO = AnimationDefinition.Builder.withLength(2.8F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, -24, 8, 0), giro(1.35F, -30, 10, 0),
                    giro(1.5F, 44, 0, 0), giro(2.1F, 46, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, -75, -22, 0), giro(0.6F, -165, -12, 0), giro(1.35F, -178, -12, 0),
                    giro(1.5F, -80, -12, 0), giro(2.1F, -78, -12, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, 6, 0, 0), giro(0.6F, -55, 0, 0), giro(2.1F, -55, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -55, 25, 0), giro(0.6F, -165, 14, 0), giro(1.35F, -178, 14, 0),
                    giro(1.5F, -80, 14, 0), giro(2.1F, -78, 14, 0), giro(2.8F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -26, 22, 6), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazo_der", rotar(giro(0, -75, -22, 0), giro(0.14F, -50, 0, 60), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -55, 25, 0), giro(0.14F, -50, 0, -50), giro(0.7F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -7, 6, 2), giro(0.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -10, -12, 6), giro(0.3F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("torso", rotar(giro(0, 34, -4, 0), giro(1, 40, 4, 0), giro(2, 34, -4, 0)))
            .addAnimation("cabeza", rotar(giro(0, 20, 0, -8), giro(1, 24, 0, 8), giro(2, 20, 0, -8)))
            .addAnimation("brazo_der", rotar(giro(0, -40, 0, 0), giro(1, -46, 0, 0), giro(2, -40, 0, 0)))
            .addAnimation("brazo_izq", rotar(giro(0, -30, 0, -8), giro(1, -36, 0, -4), giro(2, -30, 0, -8)))
            .build();

    private final ModelPart raiz, cabeza;

    public LapidarioModelo(ModelPart raiz) {
        this.raiz = raiz;
        this.cabeza = raiz.getChild("torso").getChild("cabeza");
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition torso = raiz.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 0).addBox(-8, -18, -4.5F, 16, 18, 9),
                PartPose.offsetAndRotation(0, 14, 0, 0.2F, 0, 0));
        torso.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(52, 0).addBox(-4, -7, -7, 8, 8, 8),
                PartPose.offset(0, -16, -3));
        PartDefinition brazo = torso.addOrReplaceChild("brazo_der",
                CubeListBuilder.create().texOffs(0, 28).addBox(-5, -2, -3, 6, 18, 6),
                PartPose.offsetAndRotation(-9, -15, 0, -0.1F, 0, 0));
        brazo.addOrReplaceChild("lapida", CubeListBuilder.create()
                        .texOffs(52, 20).addBox(-6, -6, -1.5F, 14, 24, 3)
                        .texOffs(52, 48).addBox(-4, -8, -1.5F, 10, 2, 3),
                PartPose.offsetAndRotation(-2, 15, 0, 1.13F, 0, 0));
        torso.addOrReplaceChild("brazo_izq", CubeListBuilder.create()
                        .texOffs(24, 28).addBox(-1, -2, -3, 6, 18, 6)
                        .texOffs(52, 54).addBox(-2, -4, -4, 8, 5, 8),
                PartPose.offsetAndRotation(9, -15, 0, -0.1F, 0, 0));
        raiz.addOrReplaceChild("pierna_izq", CubeListBuilder.create().texOffs(24, 54).addBox(-3, 0, -3, 6, 11, 6), PartPose.offset(4, 13, 0));
        raiz.addOrReplaceChild("pierna_der", CubeListBuilder.create().texOffs(0, 54).addBox(-3, 0, -3, 6, 11, 6), PartPose.offset(-4, 13, 0));
        return LayerDefinition.create(malla, 128, 128);
    }

    @Override
    public ModelPart root() { return raiz; }

    @Override
    public void setupAnim(Lapidario e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        cabeza.yRot = giroCabeza * ((float) Math.PI / 180F);
        cabeza.xRot = inclinacion * ((float) Math.PI / 180F) - 0.2F;
        animateWalk(CAMINAR, paso, fuerzaPaso, 1.5F, 2.5F);
        animate(e.reposo, REPOSO, edad);
        animate(e.guardia, GUARDIA, edad);
        animate(e.barrido, BARRIDO, edad);
        animate(e.aplastamiento, APLASTAMIENTO, edad);
        animate(e.sacudida, SACUDIDA, edad);
        animate(e.tambaleo, TAMBALEO, edad);
        animate(e.aturdido, ATURDIDO, edad);
    }
}
