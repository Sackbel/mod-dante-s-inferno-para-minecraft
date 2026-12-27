package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.Lapidario;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class LapidarioRenderer extends MobRenderer<Lapidario, LapidarioModelo> {
    private static final ResourceLocation TEXTURA = NueveAbismos.id("textures/entity/lapidario.png");
    private static final RenderType BRILLO = RenderType.eyes(NueveAbismos.id("textures/entity/lapidario_brillo.png"));

    public LapidarioRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new LapidarioModelo(contexto.bakeLayer(LapidarioModelo.CAPA)), 0.8F);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() { return BRILLO; }
        });
    }

    @Override
    protected void scale(Lapidario e, PoseStack pose, float parcial) { pose.scale(1.2F, 1.2F, 1.2F); }

    @Override
    public ResourceLocation getTextureLocation(Lapidario entidad) { return TEXTURA; }
}
