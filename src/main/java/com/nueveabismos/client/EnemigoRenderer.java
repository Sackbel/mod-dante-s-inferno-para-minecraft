package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.entidad.EnemigoAbismo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

final class EnemigoRenderer<T extends EnemigoAbismo, M extends EnemigoModelo<T>> extends MobRenderer<T, M> {
    /** La misma escala que Minecraft aplica a los jugadores, para conservar los tamaños de los bocetos. */
    private static final float ESCALA = 0.9375F;

    EnemigoRenderer(EntityRendererProvider.Context c, M modelo, float sombra) { super(c, modelo, sombra); }

    @Override protected void scale(T e, PoseStack pose, float parcial) { pose.scale(ESCALA, ESCALA, ESCALA); }

    @Override public ResourceLocation getTextureLocation(T e) { return model.textura; }
}
