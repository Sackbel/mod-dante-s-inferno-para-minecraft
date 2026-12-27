package com.nueveabismos;

import com.mojang.serialization.Codec;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.SegadoraLanzada;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Registros {
    private static final DeferredRegister.Items OBJETOS = DeferredRegister.createItems(NueveAbismos.ID);
    private static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(Registries.ENTITY_TYPE, NueveAbismos.ID);
    private static final DeferredRegister<CreativeModeTab> PESTANAS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NueveAbismos.ID);
    private static final DeferredRegister<AttachmentType<?>> DATOS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NueveAbismos.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Olvidado>> OLVIDADO =
            ENTIDADES.register("olvidado", () -> EntityType.Builder.of(Olvidado::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("olvidado"));

    public static final DeferredHolder<EntityType<?>, EntityType<Lapidario>> LAPIDARIO =
            ENTIDADES.register("lapidario", () -> EntityType.Builder.of(Lapidario::new, MobCategory.MONSTER)
                    .sized(1.3F, 2.7F).eyeHeight(2.3F).clientTrackingRange(8).build("lapidario"));

    public static final DeferredHolder<EntityType<?>, EntityType<SegadoraLanzada>> SEGADORA_LANZADA =
            ENTIDADES.register("segadora_lanzada", () -> EntityType.Builder.<SegadoraLanzada>of(SegadoraLanzada::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("segadora_lanzada"));

    /** Guadaña de hueso y raíces: lenta, de gran alcance, y nunca se rompe. */
    public static final DeferredItem<SwordItem> SEGADORA =
            OBJETOS.register("segadora", () -> new SwordItem(Tiers.IRON, new Item.Properties()
                    .rarity(Rarity.RARE)
                    .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                    .attributes(SwordItem.createAttributes(Tiers.IRON, 5, -2.8F)
                            .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                                    new AttributeModifier(NueveAbismos.id("alcance_segadora"), 1.0,
                                            AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.MAINHAND)
                            // sube bloques enteros sin saltar
                            .withModifierAdded(Attributes.STEP_HEIGHT,
                                    new AttributeModifier(NueveAbismos.id("paso_segadora"), 0.5,
                                            AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.MAINHAND))));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_OLVIDADO =
            OBJETOS.register("huevo_olvidado",
                    () -> new DeferredSpawnEggItem(OLVIDADO, 0x59636B, 0x8FE3D0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_LAPIDARIO =
            OBJETOS.register("huevo_lapidario",
                    () -> new DeferredSpawnEggItem(LAPIDARIO, 0x3E3A36, 0xE09A3C, new Item.Properties()));

    /** Almas de cada jugador. Se guardan con la partida y no se pierden al morir. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ALMAS =
            DATOS.register("almas", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT).copyOnDeath().build());

    static {
        PESTANAS.register("principal", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.nueveabismos"))
                .icon(() -> SEGADORA.get().getDefaultInstance())
                .displayItems((parametros, salida) -> {
                    salida.accept(SEGADORA);
                    salida.accept(HUEVO_OLVIDADO);
                    salida.accept(HUEVO_LAPIDARIO);
                }).build());
    }

    private Registros() {}

    static void registrar(IEventBus bus) {
        OBJETOS.register(bus);
        ENTIDADES.register(bus);
        PESTANAS.register(bus);
        DATOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(OLVIDADO.get(), Olvidado.crearAtributos().build());
            e.put(LAPIDARIO.get(), Lapidario.crearAtributos().build());
        });
    }
}
