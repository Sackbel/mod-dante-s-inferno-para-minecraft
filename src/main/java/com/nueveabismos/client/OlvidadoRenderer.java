package com.nueveabismos.client;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.entidad.Olvidado;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

public class OlvidadoRenderer extends MobRenderer<Olvidado, OlvidadoModelo> {
    private static final ResourceLocation TEXTURA = NueveAbismos.id("textures/entity/olvidado.png");
    private static final RenderType BRILLO = RenderType.eyes(NueveAbismos.id("textures/entity/olvidado_brillo.png"));

    public OlvidadoRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new OlvidadoModelo(contexto.bakeLayer(OlvidadoModelo.CAPA)), 0.4F);
        addLayer(new EyesLayer<>(this) {
            @Override
            public RenderType renderType() { return BRILLO; }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(Olvidado entidad) { return TEXTURA; }
}
