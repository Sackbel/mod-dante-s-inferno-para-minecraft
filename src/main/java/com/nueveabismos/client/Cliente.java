package com.nueveabismos.client;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.almas.MarcadorAlmas;
import com.nueveabismos.entidad.FueraDeLaMano;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = NueveAbismos.ID, dist = Dist.CLIENT)
public final class Cliente {
    public Cliente(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> {
            e.registerLayerDefinition(OlvidadoModelo.CAPA, OlvidadoModelo::crear);
            e.registerLayerDefinition(LapidarioModelo.CAPA, LapidarioModelo::crear);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(Registros.OLVIDADO.get(), OlvidadoRenderer::new);
            e.registerEntityRenderer(Registros.LAPIDARIO.get(), LapidarioRenderer::new);
            e.registerEntityRenderer(Registros.SEGADORA_LANZADA.get(), SegadoraLanzadaRenderer::new);
            e.registerEntityRenderer(Registros.FAROL_PUESTO.get(), FarolPuestoRenderer::new);
            e.registerEntityRenderer(Registros.PROYECTIL.get(), ProyectilRenderer::new);
        });
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerAboveAll(NueveAbismos.id("almas"), Cliente::dibujarAlmas));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelowAll(NueveAbismos.id("avisos"), Avisos::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelowAll(NueveAbismos.id("furia"), FuriaHud::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelow(VanillaGuiLayers.CHAT, NueveAbismos.id("interfaz"), Interfaz::dibujar));
        modBus.addListener((RegisterDimensionSpecialEffectsEvent e) ->
                e.register(NueveAbismos.id("abismo"), new DimensionSpecialEffects.NetherEffects()));
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(Registros.RAIZ.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.ZARZA.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.REJA.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.PUENTE.get(), RenderType.translucent());
        }));
        modBus.addListener(Controles::registrarTeclas);
        Interfaz.registrar();
        NeoForge.EVENT_BUS.addListener(Menus::abrir);
        NeoForge.EVENT_BUS.addListener(Gancho::dibujar);
        Controles.registrarEventos();
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?, ?> e) -> Camara.despejar(e));
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Post<?, ?> e) -> Indicadores.dibujar(e));
        // en primera persona la mano también queda vacía mientras el arma vuela o está en el suelo
        NeoForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (e.getHand() == InteractionHand.MAIN_HAND && FueraDeLaMano.es(Minecraft.getInstance().player)) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
                MarcadorAlmas.actual = List.of());
    }

    private static void dibujarAlmas(GuiGraphics g, DeltaTracker tiempo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;
        int y = 8;
        for (MarcadorAlmas.Entrada e : MarcadorAlmas.actual) {
            if (e.id().equals(mc.player.getUUID())) {
                fila(g, mc, Component.translatable("hud.nueveabismos.almas", e.almas()), y, 0xFF8FE3D0);
                y += 16;
            }
        }
        for (MarcadorAlmas.Entrada e : MarcadorAlmas.actual) {
            if (!e.id().equals(mc.player.getUUID())) {
                fila(g, mc, Component.literal(e.nombre() + ": " + e.almas()), y, 0xFFC9C2B2);
                y += 16;
            }
        }
    }

    private static void fila(GuiGraphics g, Minecraft mc, Component texto, int y, int color) {
        g.fill(8, y, 18 + mc.font.width(texto), y + 14, 0x90101418);
        g.fill(8, y, 10, y + 14, color);
        g.drawString(mc.font, texto, 14, y + 3, color);
    }
}
