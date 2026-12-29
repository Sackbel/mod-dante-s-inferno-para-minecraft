package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nueveabismos.entidad.EnemigoAbismo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class EnemigoRenderer<T extends EnemigoAbismo, M extends EnemigoModelo<T>> extends MobRenderer<T, M> {
    /** La misma escala que Minecraft aplica a los jugadores, para conservar los tamaños de los bocetos. */
    private static final float ESCALA = 0.9375F;
    /** Más allá, la ropa y las cadenas no se mueven solas: no se aprecia y ahorra trabajo. */
    private static final double DETALLE = 22 * 22;
    /** Bloques que le faltan por salir de la tierra, o que ya se ha hundido en ella. */
    private float hundido;

    EnemigoRenderer(EntityRendererProvider.Context c, M modelo, float sombra) { super(c, modelo, sombra); }

    @Override
    public void render(T e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        if (e.oculto()) return;
        model.lejos = entityRenderDispatcher.distanceToSqr(e) > DETALLE;
        hundido = hundido(e, parcial);
        // Minecraft volcaría y teñiría de rojo al que muere; aquí tiene su propia caída
        int muerte = e.deathTime;
        e.deathTime = 0;
        try {
            super.render(e, giro, parcial, pose, buffer, luz);
        } finally {
            e.deathTime = muerte;
        }
    }

    private float hundido(T e, float parcial) {
        if (e.surgiendo()) {
            float falta = 1 - Mth.clamp((e.tiempoAccion() + parcial) / (EnemigoAbismo.TICKS_SURGIR - 4), 0, 1);
            return falta * falta * (e.getBbHeight() + 0.3F);
        }
        if (e.deathTime == 0) return 0;
        float t = Mth.clamp((e.deathTime + parcial) / e.ticksMuerte() * 2 - 1, 0, 1);
        return t * t * model.hondo;
    }

    @Override
    protected void scale(T e, PoseStack pose, float parcial) {
        float tiembla = e.retenido - e.tickCount - parcial;
        if (tiembla > 0) pose.translate(Mth.sin(tiembla * 7) * 0.035F, 0, 0);
        pose.translate(0, hundido, 0);
        // cada ligero tiene su propia estatura
        float k = e.esPesado() ? ESCALA : ESCALA * (0.96F + (e.getId() * 37 % 9) * 0.01F);
        k *= model.escala;
        pose.scale(k, k, k);
    }

    @Override protected float getShadowRadius(T e) { return e.oculto() ? 0 : super.getShadowRadius(e) * Math.max(0, 1 - hundido); }

    @Override public ResourceLocation getTextureLocation(T e) { return model.textura; }
}
