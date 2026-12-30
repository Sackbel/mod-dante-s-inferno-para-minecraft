package com.nueveabismos.client;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.entidad.FueraDeLaMano;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.network.chat.contents.KeybindResolver;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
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
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(Registros.OLVIDADO.get(), c -> new EnemigoRenderer<>(c, new OlvidadoModelo<>(c.getResourceManager()), 0.4F));
            e.registerEntityRenderer(Registros.LAPIDARIO.get(), c -> new EnemigoRenderer<>(c, new LapidarioModelo(c.getResourceManager()), 0.8F));
            e.registerEntityRenderer(Registros.RASTRERO.get(), c -> new EnemigoRenderer<>(c, new RastreroModelo(c.getResourceManager()), 0.45F));
            e.registerEntityRenderer(Registros.CANTERO.get(), c -> new EnemigoRenderer<>(c, new CanteroModelo(c.getResourceManager()), 0.45F));
            e.registerEntityRenderer(Registros.ESCRIBANO.get(), c -> new EnemigoRenderer<>(c, new EscribanoModelo(c.getResourceManager()), 0.45F));
            e.registerEntityRenderer(Registros.AMANTE.get(), c -> new EnemigoRenderer<>(c, new AmanteModelo(c.getResourceManager()), 0.35F));
            e.registerEntityRenderer(Registros.CELOSA.get(), c -> new EnemigoRenderer<>(c, new CelosaModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.LECHO.get(), c -> new EnemigoRenderer<>(c, new LechoModelo(c.getResourceManager()), 1.1F));
            e.registerEntityRenderer(Registros.BOCA.get(), c -> new EnemigoRenderer<>(c, new BocaModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.TRINCHANTE.get(), c -> new EnemigoRenderer<>(c, new TrinchanteModelo(c.getResourceManager()), 0.55F));
            e.registerEntityRenderer(Registros.CEBADO.get(), c -> new EnemigoRenderer<>(c, new CebadoModelo(c.getResourceManager()), 1.1F));
            e.registerEntityRenderer(Registros.ACUNADO.get(), c -> new EnemigoRenderer<>(c, new AcunadoModelo(c.getResourceManager()), 0.45F));
            e.registerEntityRenderer(Registros.TASADOR.get(), c -> new EnemigoRenderer<>(c, new TasadorModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.AHOGADO.get(), c -> new EnemigoRenderer<>(c, new FuriosoModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.ATIZADOR.get(), c -> new EnemigoRenderer<>(c, new AtizadorModelo(c.getResourceManager()), 0.7F));
            e.registerEntityRenderer(Registros.ANCLA.get(), c -> new EnemigoRenderer<>(c, new AnclaModelo(c.getResourceManager()), 1.1F));
            e.registerEntityRenderer(Registros.PREDICADOR.get(), c -> new EnemigoRenderer<>(c, new PredicadorModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.PENITENTE.get(), c -> new EnemigoRenderer<>(c, new PenitenteModelo(c.getResourceManager()), 0.7F));
            e.registerEntityRenderer(Registros.RELICARIO.get(), c -> new EnemigoRenderer<>(c, new RelicarioModelo(c.getResourceManager()), 1.1F));
            e.registerEntityRenderer(Registros.MESNADERO.get(), c -> new EnemigoRenderer<>(c, new MesnaderoModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.CENTAURO.get(), c -> new EnemigoRenderer<>(c, new CentauroModelo(c.getResourceManager()), 1.2F));
            e.registerEntityRenderer(Registros.ARBOL_VIVO.get(), c -> new EnemigoRenderer<>(c, new ArbolVivoModelo(c.getResourceManager()), 1.2F));
            e.registerEntityRenderer(Registros.IMPOSTOR.get(), c -> new EnemigoRenderer<>(c, new ImpostorModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.TRAMOYISTA.get(), c -> new EnemigoRenderer<>(c, new TramoyistaModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.TITIRITERO.get(), c -> new EnemigoRenderer<>(c, new TitiriteroModelo(c.getResourceManager()), 1.2F));
            e.registerEntityRenderer(Registros.GELIDO.get(), c -> new EnemigoRenderer<>(c, new GelidoModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.JUDAS.get(), c -> new EnemigoRenderer<>(c, new JudasModelo(c.getResourceManager()), 0.5F));
            e.registerEntityRenderer(Registros.TEMPANO.get(), c -> new EnemigoRenderer<>(c, new TempanoModelo(c.getResourceManager()), 1.2F));
            e.registerEntityRenderer(Registros.ARCA.get(), c -> new EnemigoRenderer<>(c, new ArcaModelo(c.getResourceManager()), 1.1F));
            e.registerEntityRenderer(Registros.CALDERILLA.get(), c -> new DisplayRenderer.BlockDisplayRenderer(c) {});
            e.registerEntityRenderer(Registros.PARTERA.get(), c -> new EnemigoRenderer<>(c, new ParteraModelo(c.getResourceManager()), 0.9F));
            e.registerEntityRenderer(Registros.ALGUACIL.get(), c -> new EnemigoRenderer<>(c, new AlguacilModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.PRETENDIENTE.get(), c -> new EnemigoRenderer<>(c, new PretendienteModelo(c.getResourceManager()), 0.7F));
            e.registerEntityRenderer(Registros.COLOSO.get(), c -> new EnemigoRenderer<>(c, new ColosoModelo(c.getResourceManager()), 2.6F));
            e.registerEntityRenderer(Registros.BARQUERO.get(), c -> new EnemigoRenderer<>(c, new BarqueroModelo(c.getResourceManager()), 0));
            e.registerEntityRenderer(Registros.CAIDO.get(), c -> new EnemigoRenderer<>(c, new CaidoModelo(c.getResourceManager()), 1.6F));
            e.registerEntityRenderer(Registros.SIERPE.get(), c -> new EnemigoRenderer<>(c, new SierpeModelo(c.getResourceManager()), 1.8F));
            e.registerEntityRenderer(Registros.PAPA.get(), c -> new EnemigoRenderer<>(c, new PapaModelo(c.getResourceManager()), 1.5F));
            e.registerEntityRenderer(Registros.GARGANTA.get(), c -> new EnemigoRenderer<>(c, new GargantaModelo(c.getResourceManager()), 1.8F));
            e.registerEntityRenderer(Registros.REINA.get(), c -> new EnemigoRenderer<>(c, new ReinaModelo(c.getResourceManager()), 0.9F));
            e.registerEntityRenderer(Registros.CONSORTE.get(), c -> new EnemigoRenderer<>(c, new ConsorteModelo(c.getResourceManager()), 0.8F));
            e.registerEntityRenderer(Registros.MAESTRESALA.get(), c -> new EnemigoRenderer<>(c, new MaestresalaModelo(c.getResourceManager()), 0.8F));
            e.registerEntityRenderer(Registros.TUERTO.get(), c -> new EnemigoRenderer<>(c, new TuertoModelo(c.getResourceManager()), 0.8F));
            e.registerEntityRenderer(Registros.INQUISIDOR.get(), c -> new EnemigoRenderer<>(c, new InquisidorModelo(c.getResourceManager()), 0.9F));
            e.registerEntityRenderer(Registros.MINOTAURO.get(), c -> new EnemigoRenderer<>(c, new MinotauroModelo(c.getResourceManager()), 1.2F));
            e.registerEntityRenderer(Registros.VERDUGO.get(), c -> new EnemigoRenderer<>(c, new VerdugoModelo(c.getResourceManager()), 1));
            e.registerEntityRenderer(Registros.ENCADENADO.get(), c -> new EnemigoRenderer<>(c, new EncadenadoModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.ALA.get(), c -> new EnemigoRenderer<>(c, new AlaModelo(c.getResourceManager()), 1.8F));
            e.registerEntityRenderer(Registros.COMICO.get(), c -> new EnemigoRenderer<>(c, new ComicoModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.MADRE.get(), c -> new EnemigoRenderer<>(c, new MadreModelo(c.getResourceManager()), 1));
            e.registerEntityRenderer(Registros.VOZ.get(), c -> new EnemigoRenderer<>(c, new VozModelo(c.getResourceManager()), 0.6F));
            e.registerEntityRenderer(Registros.VIEJOS.get(), c -> new EnemigoRenderer<>(c, new ViejosModelo(c.getResourceManager()), 1.3F));
            e.registerEntityRenderer(Registros.MANOJO.get(), c -> new EnemigoRenderer<>(c, new ManojoModelo(c.getResourceManager()), 2.2F));
            e.registerEntityRenderer(Registros.TOME.get(), c -> new EnemigoRenderer<>(c, new TomeModelo(c.getResourceManager()), 0.65F));
            e.registerEntityRenderer(Registros.YELMO.get(), c -> new EnemigoRenderer<>(c, new YelmoModelo<>(c.getResourceManager()), 0.65F));
            e.registerEntityRenderer(Registros.TENIA.get(), c -> new EnemigoRenderer<>(c, new TeniaModelo(c.getResourceManager()), 1));
            e.registerEntityRenderer(Registros.NOVIAS.get(), c -> new EnemigoRenderer<>(c, new NoviaModelo(c.getResourceManager()), 0.7F));
            e.registerEntityRenderer(Registros.JUEZ.get(), c -> new EnemigoRenderer<>(c, new JuezModelo(c.getResourceManager()), 2.6F));
            e.registerEntityRenderer(Registros.VECINO.get(), VecinoRenderer::new);
            e.registerEntityRenderer(Registros.FERETRO.get(), c -> new DisplayRenderer.BlockDisplayRenderer(c) {});
            e.registerEntityRenderer(Registros.PIEDRA.get(), PiedraRenderer::new);
            e.registerEntityRenderer(Registros.SEGADORA_LANZADA.get(), SegadoraLanzadaRenderer::new);
            e.registerEntityRenderer(Registros.FAROL_PUESTO.get(), FarolPuestoRenderer::new);
            e.registerEntityRenderer(Registros.PROYECTIL.get(), ProyectilRenderer::new);
        });
        modBus.addListener(HermanoRenderer::crear);
        modBus.addListener(Pincel::registrar);
        NeoForge.EVENT_BUS.addListener(HermanoRenderer::sustituir);
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerAboveAll(NueveAbismos.id("almas"), AlmasHud::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelowAll(NueveAbismos.id("avisos"), Avisos::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelowAll(NueveAbismos.id("combate"), Hud::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) ->
                e.registerBelow(VanillaGuiLayers.CHAT, NueveAbismos.id("interfaz"), Interfaz::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerBelow(VanillaGuiLayers.CHAT, NueveAbismos.id("creditos"), Creditos::dibujar));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(NueveAbismos.id("negro"), Interfaz::dibujarNegro));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(EscenaCliente.CAPA, EscenaCliente::dibujar));
        modBus.addListener((RegisterDimensionSpecialEffectsEvent e) ->
                e.register(NueveAbismos.id("abismo"), new Cielo()));
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            KeybindResolver.setKeyResolver(Mando::resolver);
            ItemBlockRenderTypes.setRenderLayer(Registros.RAIZ.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.ZARZA.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.REJA.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.PALANCA.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.PAPELES.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(Registros.PUENTE.get(), RenderType.translucent());
        }));
        modBus.addListener(Controles::registrarTeclas);
        Interfaz.registrar();
        Cielo.registrar();
        Hud.registrar();
        EscenaCliente.registrar();
        NeoForge.EVENT_BUS.addListener(Menus::abrir);
        NeoForge.EVENT_BUS.addListener(Menus::fondo);
        NeoForge.EVENT_BUS.addListener(Gancho::dibujar);
        AlmasHud.registrar();
        Efectos.registrar();
        Controles.registrarEventos();
        Rodaje.registrar();
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?, ?> e) -> Camara.despejar(e));
        NeoForge.EVENT_BUS.addListener((RenderLivingEvent.Post<?, ?> e) -> Indicadores.dibujar(e));
        // en primera persona la mano también queda vacía mientras el arma vuela o está en el suelo
        NeoForge.EVENT_BUS.addListener((RenderHandEvent e) -> {
            if (e.getHand() == InteractionHand.MAIN_HAND && FueraDeLaMano.es(Minecraft.getInstance().player)) {
                e.setCanceled(true);
            }
        });
    }
}
