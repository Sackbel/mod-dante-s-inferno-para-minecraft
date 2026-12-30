package com.nueveabismos;

import com.mojang.serialization.Codec;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.entidad.Alguacil;
import com.nueveabismos.entidad.Amante;
import com.nueveabismos.entidad.Cantero;
import com.nueveabismos.entidad.Celosa;
import com.nueveabismos.entidad.Escribano;
import com.nueveabismos.entidad.Juez;
import com.nueveabismos.entidad.Lapidario;
import com.nueveabismos.entidad.Acunado;
import com.nueveabismos.entidad.Ancla;
import com.nueveabismos.entidad.Predicador;
import com.nueveabismos.entidad.Penitente;
import com.nueveabismos.entidad.Relicario;
import com.nueveabismos.entidad.Mesnadero;
import com.nueveabismos.entidad.Centauro;
import com.nueveabismos.entidad.ArbolVivo;
import com.nueveabismos.entidad.Ala;
import com.nueveabismos.entidad.Comico;
import com.nueveabismos.entidad.Encadenado;
import com.nueveabismos.entidad.Madre;
import com.nueveabismos.entidad.Impostor;
import com.nueveabismos.entidad.Tramoyista;
import com.nueveabismos.entidad.Titiritero;
import com.nueveabismos.entidad.Gelido;
import com.nueveabismos.entidad.Judas;
import com.nueveabismos.entidad.Tempano;
import com.nueveabismos.entidad.Arca;
import com.nueveabismos.entidad.Atizador;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.entidad.Caido;
import com.nueveabismos.entidad.Calderilla;
import com.nueveabismos.entidad.Tasador;
import com.nueveabismos.entidad.Boca;
import com.nueveabismos.entidad.Cebado;
import com.nueveabismos.entidad.Lecho;
import com.nueveabismos.entidad.Tenia;
import com.nueveabismos.entidad.Tuerto;
import com.nueveabismos.entidad.Viejos;
import com.nueveabismos.entidad.Manojo;
import com.nueveabismos.entidad.Inquisidor;
import com.nueveabismos.entidad.Minotauro;
import com.nueveabismos.entidad.Verdugo;
import com.nueveabismos.entidad.Voz;
import com.nueveabismos.entidad.Sierpe;
import com.nueveabismos.entidad.Tome;
import com.nueveabismos.entidad.Yelmo;
import com.nueveabismos.entidad.Trinchante;
import com.nueveabismos.entidad.Barquero;
import com.nueveabismos.entidad.Papa;
import com.nueveabismos.entidad.Coloso;
import com.nueveabismos.entidad.Consorte;
import com.nueveabismos.entidad.Garganta;
import com.nueveabismos.entidad.Inseparable;
import com.nueveabismos.entidad.Maestresala;
import com.nueveabismos.entidad.Novia;
import com.nueveabismos.entidad.Reina;
import com.nueveabismos.entidad.Partera;
import com.nueveabismos.entidad.Pretendiente;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.entidad.Rastrero;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.Proyectil;
import com.nueveabismos.entidad.SegadoraLanzada;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.juego.Altar;
import com.nueveabismos.juego.Brasero;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Estampa;
import com.nueveabismos.juego.Losa;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Display;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Registros {
    private static final DeferredRegister.Items OBJETOS = DeferredRegister.createItems(NueveAbismos.ID);
    private static final DeferredRegister.Blocks BLOQUES = DeferredRegister.createBlocks(NueveAbismos.ID);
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

    public static final DeferredHolder<EntityType<?>, EntityType<Rastrero>> RASTRERO =
            ENTIDADES.register("rastrero", () -> EntityType.Builder.of(Rastrero::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.8F).eyeHeight(0.5F).clientTrackingRange(8).build("rastrero"));

    public static final DeferredHolder<EntityType<?>, EntityType<Cantero>> CANTERO =
            ENTIDADES.register("cantero", () -> EntityType.Builder.of(Cantero::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("cantero"));

    public static final DeferredHolder<EntityType<?>, EntityType<Escribano>> ESCRIBANO =
            ENTIDADES.register("escribano", () -> EntityType.Builder.of(Escribano::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.35F).eyeHeight(2.05F).clientTrackingRange(8).build("escribano"));

    public static final DeferredHolder<EntityType<?>, EntityType<Amante>> AMANTE =
            ENTIDADES.register("amante", () -> EntityType.Builder.of(Amante::new, MobCategory.MONSTER)
                    .sized(0.7F, 2).eyeHeight(1.75F).clientTrackingRange(8).build("amante"));

    public static final DeferredHolder<EntityType<?>, EntityType<Celosa>> CELOSA =
            ENTIDADES.register("celosa", () -> EntityType.Builder.of(Celosa::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.5F).eyeHeight(2.2F).clientTrackingRange(8).build("celosa"));

    public static final DeferredHolder<EntityType<?>, EntityType<Lecho>> LECHO =
            ENTIDADES.register("lecho", () -> EntityType.Builder.of(Lecho::new, MobCategory.MONSTER)
                    .sized(1.7F, 1.9F).eyeHeight(1.4F).clientTrackingRange(8).build("lecho"));

    public static final DeferredHolder<EntityType<?>, EntityType<Boca>> BOCA =
            ENTIDADES.register("boca", () -> EntityType.Builder.of(Boca::new, MobCategory.MONSTER)
                    .sized(0.95F, 0.95F).eyeHeight(0.6F).clientTrackingRange(8).build("boca"));

    public static final DeferredHolder<EntityType<?>, EntityType<Trinchante>> TRINCHANTE =
            ENTIDADES.register("trinchante", () -> EntityType.Builder.of(Trinchante::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.6F).eyeHeight(2.3F).clientTrackingRange(8).build("trinchante"));

    public static final DeferredHolder<EntityType<?>, EntityType<Cebado>> CEBADO =
            ENTIDADES.register("cebado", () -> EntityType.Builder.of(Cebado::new, MobCategory.MONSTER)
                    .sized(1.8F, 2.6F).eyeHeight(2.2F).clientTrackingRange(8).build("cebado"));

    public static final DeferredHolder<EntityType<?>, EntityType<Acunado>> ACUNADO =
            ENTIDADES.register("acunado", () -> EntityType.Builder.of(Acunado::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("acunado"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tasador>> TASADOR =
            ENTIDADES.register("tasador", () -> EntityType.Builder.of(Tasador::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.6F).eyeHeight(2.3F).clientTrackingRange(8).build("tasador"));

    /** El Furioso; con ese nombre ya hay un bloque de adorno. */
    public static final DeferredHolder<EntityType<?>, EntityType<Furioso>> AHOGADO =
            ENTIDADES.register("furioso", () -> EntityType.Builder.of(Furioso::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.9F).eyeHeight(1.6F).clientTrackingRange(8).build("furioso"));

    public static final DeferredHolder<EntityType<?>, EntityType<Atizador>> ATIZADOR =
            ENTIDADES.register("atizador", () -> EntityType.Builder.of(Atizador::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.5F).eyeHeight(2.2F).clientTrackingRange(8).build("atizador"));

    public static final DeferredHolder<EntityType<?>, EntityType<Ancla>> ANCLA =
            ENTIDADES.register("ancla", () -> EntityType.Builder.of(Ancla::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.0F).eyeHeight(2.6F).clientTrackingRange(8).build("ancla"));

    public static final DeferredHolder<EntityType<?>, EntityType<Predicador>> PREDICADOR =
            ENTIDADES.register("predicador", () -> EntityType.Builder.of(Predicador::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.0F).eyeHeight(1.7F).clientTrackingRange(8).build("predicador"));

    public static final DeferredHolder<EntityType<?>, EntityType<Penitente>> PENITENTE =
            ENTIDADES.register("penitente", () -> EntityType.Builder.of(Penitente::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.4F).eyeHeight(2.1F).clientTrackingRange(8).build("penitente"));

    public static final DeferredHolder<EntityType<?>, EntityType<Relicario>> RELICARIO =
            ENTIDADES.register("relicario", () -> EntityType.Builder.of(Relicario::new, MobCategory.MONSTER)
                    .sized(1.5F, 3.0F).eyeHeight(2.6F).clientTrackingRange(8).build("relicario"));

    public static final DeferredHolder<EntityType<?>, EntityType<Mesnadero>> MESNADERO =
            ENTIDADES.register("mesnadero", () -> EntityType.Builder.of(Mesnadero::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("mesnadero"));

    public static final DeferredHolder<EntityType<?>, EntityType<Centauro>> CENTAURO =
            ENTIDADES.register("centauro", () -> EntityType.Builder.of(Centauro::new, MobCategory.MONSTER)
                    .sized(1.5F, 2.8F).eyeHeight(2.5F).clientTrackingRange(8).build("centauro"));

    public static final DeferredHolder<EntityType<?>, EntityType<ArbolVivo>> ARBOL_VIVO =
            ENTIDADES.register("arbol", () -> EntityType.Builder.of(ArbolVivo::new, MobCategory.MONSTER)
                    .sized(1.6F, 3.2F).eyeHeight(2.8F).clientTrackingRange(8).build("arbol"));

    public static final DeferredHolder<EntityType<?>, EntityType<Impostor>> IMPOSTOR =
            ENTIDADES.register("impostor", () -> EntityType.Builder.of(Impostor::new, MobCategory.MONSTER)
                    .sized(0.7F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("impostor"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tramoyista>> TRAMOYISTA =
            ENTIDADES.register("tramoyista", () -> EntityType.Builder.of(Tramoyista::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.6F).eyeHeight(2.2F).clientTrackingRange(8).build("tramoyista"));

    public static final DeferredHolder<EntityType<?>, EntityType<Titiritero>> TITIRITERO =
            ENTIDADES.register("titiritero", () -> EntityType.Builder.of(Titiritero::new, MobCategory.MONSTER)
                    .sized(1.7F, 3.4F).eyeHeight(3F).clientTrackingRange(8).build("titiritero"));

    public static final DeferredHolder<EntityType<?>, EntityType<Gelido>> GELIDO =
            ENTIDADES.register("gelido", () -> EntityType.Builder.of(Gelido::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.95F).eyeHeight(1.7F).clientTrackingRange(8).build("gelido"));

    public static final DeferredHolder<EntityType<?>, EntityType<Judas>> JUDAS =
            ENTIDADES.register("judas", () -> EntityType.Builder.of(Judas::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.1F).eyeHeight(1.85F).clientTrackingRange(8).build("judas"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tempano>> TEMPANO =
            ENTIDADES.register("tempano", () -> EntityType.Builder.of(Tempano::new, MobCategory.MONSTER)
                    .sized(1.7F, 3.1F).eyeHeight(2.7F).clientTrackingRange(8).build("tempano"));

    public static final DeferredHolder<EntityType<?>, EntityType<Arca>> ARCA =
            ENTIDADES.register("arca", () -> EntityType.Builder.of(Arca::new, MobCategory.MONSTER)
                    .sized(1.7F, 2.3F).eyeHeight(1.9F).clientTrackingRange(8).build("arca"));

    /** Monedas sueltas. No se guardan: son de una sola pelea. */
    public static final DeferredHolder<EntityType<?>, EntityType<Calderilla>> CALDERILLA =
            ENTIDADES.register("calderilla", () -> EntityType.Builder.<Calderilla>of(Calderilla::new, MobCategory.MISC)
                    .sized(0, 0).clientTrackingRange(6).updateInterval(2).noSave().noSummon().build("calderilla"));

    public static final DeferredHolder<EntityType<?>, EntityType<Partera>> PARTERA =
            ENTIDADES.register("partera", () -> EntityType.Builder.of(Partera::new, MobCategory.MONSTER)
                    .sized(1.4F, 2.9F).eyeHeight(2.4F).clientTrackingRange(8).build("partera"));

    public static final DeferredHolder<EntityType<?>, EntityType<Alguacil>> ALGUACIL =
            ENTIDADES.register("alguacil", () -> EntityType.Builder.of(Alguacil::new, MobCategory.MONSTER)
                    .sized(1, 3).eyeHeight(2.7F).clientTrackingRange(8).build("alguacil"));

    public static final DeferredHolder<EntityType<?>, EntityType<Pretendiente>> PRETENDIENTE =
            ENTIDADES.register("pretendiente", () -> EntityType.Builder.of(Pretendiente::new, MobCategory.MONSTER)
                    .sized(1.1F, 3.1F).eyeHeight(2.8F).clientTrackingRange(8).build("pretendiente"));

    public static final DeferredHolder<EntityType<?>, EntityType<Novia>> NOVIAS =
            ENTIDADES.register("novia", () -> EntityType.Builder.of(Novia::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.7F).eyeHeight(2.4F).clientTrackingRange(8).build("novia"));

    public static final DeferredHolder<EntityType<?>, EntityType<Maestresala>> MAESTRESALA =
            ENTIDADES.register("maestresala", () -> EntityType.Builder.of(Maestresala::new, MobCategory.MONSTER)
                    .sized(1.2F, 3.2F).eyeHeight(2.7F).clientTrackingRange(8).build("maestresala"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tuerto>> TUERTO =
            ENTIDADES.register("tuerto", () -> EntityType.Builder.of(Tuerto::new, MobCategory.MONSTER)
                    .sized(1.3F, 2.8F).eyeHeight(2.3F).clientTrackingRange(8).build("tuerto"));

    public static final DeferredHolder<EntityType<?>, EntityType<Yelmo>> YELMO =
            ENTIDADES.register("yelmo", () -> EntityType.Builder.of(Yelmo::new, MobCategory.MONSTER)
                    .sized(1.05F, 2.95F).eyeHeight(2.6F).clientTrackingRange(8).build("yelmo"));

    public static final DeferredHolder<EntityType<?>, EntityType<Inquisidor>> INQUISIDOR =
            ENTIDADES.register("inquisidor", () -> EntityType.Builder.of(Inquisidor::new, MobCategory.MONSTER)
                    .sized(1.3F, 3.5F).eyeHeight(3).clientTrackingRange(8).fireImmune().build("inquisidor"));

    public static final DeferredHolder<EntityType<?>, EntityType<Minotauro>> MINOTAURO =
            ENTIDADES.register("minotauro", () -> EntityType.Builder.of(Minotauro::new, MobCategory.MONSTER)
                    .sized(1.7F, 3.6F).eyeHeight(2.9F).clientTrackingRange(8).fireImmune().build("minotauro"));

    public static final DeferredHolder<EntityType<?>, EntityType<Verdugo>> VERDUGO =
            ENTIDADES.register("verdugo", () -> EntityType.Builder.of(Verdugo::new, MobCategory.MONSTER)
                    .sized(1.4F, 3.6F).eyeHeight(3.1F).clientTrackingRange(8).build("verdugo"));

    public static final DeferredHolder<EntityType<?>, EntityType<Encadenado>> ENCADENADO =
            ENTIDADES.register("encadenado", () -> EntityType.Builder.of(Encadenado::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.4F).eyeHeight(2.1F).clientTrackingRange(8).build("encadenado"));

    public static final DeferredHolder<EntityType<?>, EntityType<Ala>> ALA =
            ENTIDADES.register("ala", () -> EntityType.Builder.of(Ala::new, MobCategory.MONSTER)
                    .sized(2.4F, 4.2F).eyeHeight(2.2F).clientTrackingRange(8).build("ala"));

    public static final DeferredHolder<EntityType<?>, EntityType<Comico>> COMICO =
            ENTIDADES.register("comico", () -> EntityType.Builder.of(Comico::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.3F).eyeHeight(2).clientTrackingRange(8).build("comico"));

    public static final DeferredHolder<EntityType<?>, EntityType<Madre>> MADRE =
            ENTIDADES.register("madre", () -> EntityType.Builder.of(Madre::new, MobCategory.MONSTER)
                    .sized(1.4F, 3.5F).eyeHeight(3).clientTrackingRange(8).build("madre"));

    public static final DeferredHolder<EntityType<?>, EntityType<Voz>> VOZ =
            ENTIDADES.register("voz", () -> EntityType.Builder.of(Voz::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.7F).eyeHeight(2.4F).clientTrackingRange(8).build("voz"));

    public static final DeferredHolder<EntityType<?>, EntityType<Viejos>> VIEJOS =
            ENTIDADES.register("viejos", () -> EntityType.Builder.of(Viejos::new, MobCategory.MONSTER)
                    .sized(1.9F, 4.1F).eyeHeight(3.6F).clientTrackingRange(8).build("viejos"));

    public static final DeferredHolder<EntityType<?>, EntityType<Manojo>> MANOJO =
            ENTIDADES.register("manojo", () -> EntityType.Builder.of(Manojo::new, MobCategory.MONSTER)
                    .sized(2.8F, 5.2F).eyeHeight(4.8F).clientTrackingRange(8).build("manojo"));

    public static final DeferredHolder<EntityType<?>, EntityType<Tenia>> TENIA =
            ENTIDADES.register("tenia", () -> EntityType.Builder.of(Tenia::new, MobCategory.MONSTER)
                    .sized(1.4F, 4.2F).eyeHeight(3.4F).clientTrackingRange(8).build("tenia"));

    public static final DeferredHolder<EntityType<?>, EntityType<Reina>> REINA =
            ENTIDADES.register("reina", () -> EntityType.Builder.of(Reina::new, MobCategory.MONSTER)
                    .sized(1.1F, 3.3F).eyeHeight(2.95F).clientTrackingRange(8).build("reina"));

    public static final DeferredHolder<EntityType<?>, EntityType<Consorte>> CONSORTE =
            ENTIDADES.register("consorte", () -> EntityType.Builder.of(Consorte::new, MobCategory.MONSTER)
                    .sized(1.1F, 3.1F).eyeHeight(2.75F).clientTrackingRange(8).build("consorte"));

    public static final DeferredHolder<EntityType<?>, EntityType<Garganta>> GARGANTA =
            ENTIDADES.register("garganta", () -> EntityType.Builder.of(Garganta::new, MobCategory.MONSTER)
                    .sized(2.8F, 2.6F).eyeHeight(1.6F).clientTrackingRange(8).updateInterval(1).build("garganta"));

    public static final DeferredHolder<EntityType<?>, EntityType<Coloso>> COLOSO =
            ENTIDADES.register("coloso", () -> EntityType.Builder.of(Coloso::new, MobCategory.MONSTER)
                    .sized(4.8F, 6.4F).eyeHeight(5.6F).clientTrackingRange(10).updateInterval(1).build("coloso"));

    public static final DeferredHolder<EntityType<?>, EntityType<Barquero>> BARQUERO =
            ENTIDADES.register("barquero", () -> EntityType.Builder.of(Barquero::new, MobCategory.MONSTER)
                    .sized(5, 7).eyeHeight(6).clientTrackingRange(10).updateInterval(1).build("barquero"));

    public static final DeferredHolder<EntityType<?>, EntityType<Papa>> PAPA =
            ENTIDADES.register("papa", () -> EntityType.Builder.of(Papa::new, MobCategory.MONSTER)
                    .sized(2.2F, 5.2F).eyeHeight(4.5F).clientTrackingRange(10).fireImmune().build("papa"));

    public static final DeferredHolder<EntityType<?>, EntityType<Sierpe>> SIERPE =
            ENTIDADES.register("sierpe", () -> EntityType.Builder.of(Sierpe::new, MobCategory.MONSTER)
                    .sized(2.4F, 6.6F).eyeHeight(5.8F).clientTrackingRange(10).fireImmune().build("sierpe"));
    public static final DeferredHolder<EntityType<?>, EntityType<Caido>> CAIDO =
            ENTIDADES.register("caido", () -> EntityType.Builder.of(Caido::new, MobCategory.MONSTER)
                    .sized(2.8F, 5.2F).eyeHeight(4.2F).clientTrackingRange(10).fireImmune().build("caido"));
    public static final DeferredHolder<EntityType<?>, EntityType<Tome>> TOME =
            ENTIDADES.register("tome", () -> EntityType.Builder.of(Tome::new, MobCategory.MONSTER)
                    .sized(1.05F, 2.95F).eyeHeight(2.6F).clientTrackingRange(10).fireImmune().build("tome"));

    public static final DeferredHolder<EntityType<?>, EntityType<Juez>> JUEZ =
            ENTIDADES.register("juez", () -> EntityType.Builder.of(Juez::new, MobCategory.MONSTER)
                    .sized(4, 6).eyeHeight(5.2F).clientTrackingRange(10).build("juez"));

    public static final DeferredHolder<EntityType<?>, EntityType<Vecino>> VECINO =
            ENTIDADES.register("vecino", () -> EntityType.Builder.of(Vecino::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).eyeHeight(1.6F).noSave().noSummon().clientTrackingRange(8).updateInterval(2).build("vecino"));

    /** Un bloque que se lleva a pulso. No se guarda: quien lo saca lo vuelve a poner. */
    public static final DeferredHolder<EntityType<?>, EntityType<Display.BlockDisplay>> FERETRO =
            ENTIDADES.register("feretro", () -> EntityType.Builder.<Display.BlockDisplay>of(Display.BlockDisplay::new, MobCategory.MISC)
                    .sized(0, 0).clientTrackingRange(8).updateInterval(1).noSave().build("feretro"));

    public static final DeferredHolder<EntityType<?>, EntityType<Piedra>> PIEDRA =
            ENTIDADES.register("piedra", () -> EntityType.Builder.<Piedra>of(Piedra::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("piedra"));

    public static final DeferredHolder<EntityType<?>, EntityType<SegadoraLanzada>> SEGADORA_LANZADA =
            ENTIDADES.register("segadora_lanzada", () -> EntityType.Builder.<SegadoraLanzada>of(SegadoraLanzada::new, MobCategory.MISC)
                    .sized(0.6F, 0.6F).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("segadora_lanzada"));

    public static final DeferredHolder<EntityType<?>, EntityType<FarolPuesto>> FAROL_PUESTO =
            ENTIDADES.register("farol_puesto", () -> EntityType.Builder.<FarolPuesto>of(FarolPuesto::new, MobCategory.MISC)
                    .sized(0.6F, 0.9F).noSave().noSummon().clientTrackingRange(6).build("farol_puesto"));

    public static final DeferredHolder<EntityType<?>, EntityType<Proyectil>> PROYECTIL =
            ENTIDADES.register("proyectil", () -> EntityType.Builder.<Proyectil>of(Proyectil::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).noSave().noSummon().clientTrackingRange(6).updateInterval(1).build("proyectil"));

    // Piezas de los niveles: no tienen objeto, así que solo existen donde las pone el juego
    public static final DeferredBlock<Block> RAIZ = BLOQUES.registerBlock("raiz_colgante", Block::new,
            pieza(MapColor.WOOD).noCollission().noOcclusion().lightLevel(e -> 9));
    public static final DeferredBlock<Block> CAMPANA = BLOQUES.registerBlock("campana", Block::new,
            pieza(MapColor.GOLD).noOcclusion().lightLevel(e -> 7));
    public static final DeferredBlock<Losa> LOSA = BLOQUES.registerBlock("losa", Losa::new,
            pieza(MapColor.STONE).lightLevel(e -> e.getValue(Losa.PULSADA) ? 10 : 3));
    public static final DeferredBlock<Block> REJA = BLOQUES.registerBlock("reja", Block::new, pieza(MapColor.METAL).noOcclusion());
    public static final DeferredBlock<Block> PUENTE = BLOQUES.registerBlock("puente", Block::new,
            pieza(MapColor.COLOR_CYAN).noOcclusion().lightLevel(e -> 11));

    /** Un disparo de ceniza lo enciende. */
    public static final DeferredBlock<Brasero> BRASERO = BLOQUES.registerBlock("brasero", Brasero::new,
            pieza(MapColor.METAL).noOcclusion().lightLevel(e -> e.getValue(Brasero.ENCENDIDO) ? 15 : 2));
    /** Donde se compran las mejoras. */
    public static final DeferredBlock<Altar> ALTAR = BLOQUES.registerBlock("altar", Altar::new,
            pieza(MapColor.COLOR_CYAN).noOcclusion().lightLevel(e -> 13));
    /** Cierra el paso hasta que lo quema una flecha. */
    public static final DeferredBlock<Block> ZARZA = BLOQUES.registerBlock("zarza", Block::new, pieza(MapColor.PLANT).noOcclusion());

    /** Atrezo del primer círculo. Las ánimas de la cola se atraviesan. */
    public static final DeferredBlock<Estampa> ANIMA = BLOQUES.registerBlock("anima", p -> new Estampa(p, 16),
            pieza(MapColor.COLOR_LIGHT_GRAY).noCollission().noOcclusion());
    public static final DeferredBlock<Estampa> LAPIDA = BLOQUES.registerBlock("lapida", p -> new Estampa(p, 16, 10, 16, 16),
            pieza(MapColor.STONE).noOcclusion());
    /** De pie, cerrado y abierto; tumbado, cerrado y abierto. */
    public static final DeferredBlock<Estampa> ATAUD = BLOQUES.registerBlock("ataud", p -> new Estampa(p, 24, 24, 8, 8),
            pieza(MapColor.WOOD).noOcclusion());
    public static final DeferredBlock<Block> ATAUDES = BLOQUES.registerBlock("ataudes", Block::new, pieza(MapColor.WOOD));
    public static final DeferredBlock<Block> CAJONES = BLOQUES.registerBlock("cajones", Block::new, pieza(MapColor.WOOD));
    public static final DeferredBlock<Block> OSARIO = BLOQUES.registerBlock("osario", Block::new, pieza(MapColor.SAND));
    public static final DeferredBlock<Block> BALANZA = BLOQUES.registerBlock("balanza", Block::new,
            pieza(MapColor.GOLD).noCollission().noOcclusion());
    public static final DeferredBlock<Block> PAPELES = BLOQUES.registerBlock("papeles", Block::new,
            pieza(MapColor.SAND).noCollission().noOcclusion());

    /** Atrezo del segundo círculo. Las cortinas, los retratos y lo que hay en las mesas se atraviesan. */
    public static final DeferredBlock<Estampa> AMANTES = BLOQUES.registerBlock("amantes", p -> new Estampa(p, 24, 20, 8, 24),
            pieza(MapColor.STONE).noOcclusion());
    public static final DeferredBlock<Estampa> NOVIA = BLOQUES.registerBlock("novia", p -> new Estampa(p, 24, 24, 18, 24),
            pieza(MapColor.SNOW).noOcclusion());
    public static final DeferredBlock<Estampa> RETRATO = BLOQUES.registerBlock("retrato", p -> new Estampa(p, 16),
            pieza(MapColor.GOLD).noCollission().noOcclusion());
    public static final DeferredBlock<Estampa> CORTINA = BLOQUES.registerBlock("cortina", p -> new Estampa(p, 16),
            pieza(MapColor.COLOR_RED).noCollission().noOcclusion());
    public static final DeferredBlock<Estampa> BANQUETE = BLOQUES.registerBlock("banquete", p -> new Estampa(p, 8),
            pieza(MapColor.GOLD).noCollission().noOcclusion());
    public static final DeferredBlock<Block> CARNE = BLOQUES.registerBlock("carne", Block::new, pieza(MapColor.CRIMSON_HYPHAE).lightLevel(e -> 3));

    /** Atrezo del tercer círculo. En el lodo se anda más despacio; en la ciénaga, que cubre hasta la cintura, mucho más. */
    public static final DeferredBlock<Block> LODO = BLOQUES.registerBlock("lodo", Block::new, pieza(MapColor.TERRACOTTA_BROWN).speedFactor(0.6F).sound(SoundType.MUD));
    public static final DeferredBlock<Block> CIENAGA = BLOQUES.registerBlock("cienaga", Block::new,
            pieza(MapColor.TERRACOTTA_BROWN).noCollission().noOcclusion().speedFactor(0.1F).sound(SoundType.MUD));
    public static final DeferredBlock<Block> SEBO = BLOQUES.registerBlock("sebo", Block::new, pieza(MapColor.SAND).lightLevel(e -> 2).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<Block> LENGUA = BLOQUES.registerBlock("lengua", Block::new, pieza(MapColor.COLOR_PINK).sound(SoundType.SLIME_BLOCK));
    /** Sentados a la mesa: uno harto, otro en los huesos, otro dormido en el plato y una silla vacía. */
    public static final DeferredBlock<Estampa> COMENSAL = BLOQUES.registerBlock("comensal", p -> new Estampa(p, 24), pieza(MapColor.WOOD).noOcclusion());
    /** Lo que cuelga de los ganchos. */
    public static final DeferredBlock<Estampa> VIANDA = BLOQUES.registerBlock("vianda", p -> new Estampa(p, 16),
            pieza(MapColor.COLOR_RED).noCollission().noOcclusion());
    /** Con el arco tensado, con las manos vacías, de rodillas y hecho un montón. */
    public static final DeferredBlock<Estampa> ARQUERO = BLOQUES.registerBlock("arquero", p -> new Estampa(p, 24, 24, 18, 6),
            pieza(MapColor.COLOR_BLACK).noOcclusion());

    /** Por dentro: pared, tubos y dientes; la saliva, que solo estorba, y el ácido, que quema. */
    public static final DeferredBlock<Block> MUCOSA = BLOQUES.registerBlock("mucosa", Block::new, pieza(MapColor.CRIMSON_HYPHAE).lightLevel(e -> 2).sound(SoundType.SLIME_BLOCK));
    public static final DeferredBlock<Block> TRIPA = BLOQUES.registerBlock("tripa", Block::new, pieza(MapColor.COLOR_PINK).lightLevel(e -> 2).sound(SoundType.SLIME_BLOCK));
    /** Con la que se tapa una fuente. Solo se ve de atrezo. */
    public static final DeferredBlock<Block> CAMPANA_PLATA = BLOQUES.registerBlock("campana_plata", Block::new, pieza(MapColor.METAL).noCollission().noOcclusion());
    public static final DeferredBlock<Block> MUELA = BLOQUES.registerBlock("muela", Block::new, pieza(MapColor.SAND).sound(SoundType.BONE_BLOCK));
    public static final DeferredBlock<Block> SALIVA = BLOQUES.registerBlock("saliva", com.nueveabismos.juego.Liquido::new,
            pieza(MapColor.SAND).noCollission().noOcclusion().speedFactor(0.7F).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<com.nueveabismos.juego.Acido> ACIDO = BLOQUES.registerBlock("acido", com.nueveabismos.juego.Acido::new,
            pieza(MapColor.COLOR_LIGHT_GREEN).noCollission().noOcclusion().speedFactor(0.7F).lightLevel(e -> e.getValue(com.nueveabismos.juego.Acido.MAREA) ? 0 : 9).sound(SoundType.HONEY_BLOCK));
    /** Vecinos a medio deshacer: de pie, pegado a la pared, hundido hasta el pecho y dos abrazados. */
    public static final DeferredBlock<Estampa> DIGERIDO = BLOQUES.registerBlock("digerido", p -> new Estampa(p, 24, 24, 16, 14),
            pieza(MapColor.DIRT).noOcclusion());

    /** Atrezo del cuarto círculo: piedra con las cuentas grabadas, la veta de la que sale, montones de monedas y lo que se vende. */
    public static final DeferredBlock<Block> ORONEGRO = BLOQUES.registerBlock("oronegro", Block::new, pieza(MapColor.COLOR_BLACK).sound(SoundType.GILDED_BLACKSTONE));
    public static final DeferredBlock<Block> MENA = BLOQUES.registerBlock("mena", Block::new, pieza(MapColor.COLOR_BLACK).lightLevel(e -> 4).sound(SoundType.GILDED_BLACKSTONE));
    /** De un puñado a uno que llega a la cintura. */
    public static final DeferredBlock<Estampa> MONEDAS = BLOQUES.registerBlock("monedas", p -> new Estampa(p, 1, 5, 10, 18),
            pieza(MapColor.GOLD).noOcclusion().lightLevel(e -> 3).sound(SoundType.CHAIN));
    /** Frascos con algo que mira, una jaula ocupada, sacos y un cartel de precio. */
    public static final DeferredBlock<Estampa> GENERO = BLOQUES.registerBlock("genero", p -> new Estampa(p, 12, 18, 11, 24), pieza(MapColor.WOOD).noOcclusion());
    /** Los que pujan, sentados: con la paleta en alto, gordo, callado y el asiento vacío. */
    public static final DeferredBlock<Estampa> POSTOR = BLOQUES.registerBlock("postor", p -> new Estampa(p, 24), pieza(MapColor.COLOR_PURPLE).noOcclusion());
    /** Vacía, con mena, con monedas y con quien no pagó. */
    public static final DeferredBlock<Estampa> VAGONETA = BLOQUES.registerBlock("vagoneta", p -> new Estampa(p, 13, 17, 17, 19), pieza(MapColor.METAL).noOcclusion());
    /** Pico en alto, pico en la veta, empujando y rendido. */
    public static final DeferredBlock<Estampa> MINERO = BLOQUES.registerBlock("minero", p -> new Estampa(p, 24, 24, 24, 12), pieza(MapColor.COLOR_LIGHT_GRAY).noOcclusion());
    /** Paredes de cajones con su cerradura, el cuño que deja la misma cara en todo, y la prensa que lo golpea. */
    public static final DeferredBlock<Block> CAJETINES = BLOQUES.registerBlock("cajetines", Block::new, pieza(MapColor.COLOR_BLACK).sound(SoundType.GILDED_BLACKSTONE));
    public static final DeferredBlock<Block> CUNO = BLOQUES.registerBlock("cuno", Block::new, pieza(MapColor.GOLD).lightLevel(e -> 3).sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredBlock<Block> PRENSA = BLOQUES.registerBlock("prensa", Block::new, pieza(MapColor.METAL).noOcclusion().sound(SoundType.NETHERITE_BLOCK));
    /** Lo que alguien empeñó, en su urna: una casa, una cuna, dos junto a un río y una campana. */
    public static final DeferredBlock<Estampa> RECUERDO = BLOQUES.registerBlock("recuerdo", p -> new Estampa(p, 16), pieza(MapColor.GOLD).noOcclusion().lightLevel(e -> 9));
    /** Oro fundido. No sostiene a nadie: quien cae en él vuelve a su punto. */
    public static final DeferredBlock<Block> COLADA = BLOQUES.registerBlock("colada", com.nueveabismos.juego.Liquido::new,
            pieza(MapColor.GOLD).noCollission().noOcclusion().lightLevel(e -> 14).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<com.nueveabismos.juego.Palanca> PALANCA = BLOQUES.registerBlock("palanca", com.nueveabismos.juego.Palanca::new,
            pieza(MapColor.METAL).noOcclusion().lightLevel(e -> e.getValue(com.nueveabismos.juego.Palanca.TIRADA) ? 3 : 12));

    /** Atrezo del quinto círculo: agua negra, quieta o corriendo hacia -Z; no sostiene a nadie. */
    public static final DeferredBlock<Block> AGUANEGRA = BLOQUES.registerBlock("aguanegra", com.nueveabismos.juego.Liquido::new,
            pieza(MapColor.COLOR_BLACK).noCollission().noOcclusion().speedFactor(0.6F).sound(SoundType.MUD));
    public static final DeferredBlock<Block> CORRIENTE = BLOQUES.registerBlock("corriente", com.nueveabismos.juego.Liquido::new,
            pieza(MapColor.COLOR_BLACK).noCollission().noOcclusion().sound(SoundType.MUD));
    public static final DeferredBlock<Block> JUNCO = BLOQUES.registerBlock("junco", Block::new, pieza(MapColor.PLANT).noCollission().noOcclusion());
    public static final DeferredBlock<Block> ALGA = BLOQUES.registerBlock("alga", Block::new, pieza(MapColor.PLANT).noCollission().noOcclusion());
    /** Piedra partida que el Badajo echa abajo, y barro apretado del que asoman manos. */
    public static final DeferredBlock<Block> AGRIETADO = BLOQUES.registerBlock("agrietado", Block::new, pieza(MapColor.DEEPSLATE).lightLevel(e -> 7).sound(SoundType.DEEPSLATE_TILES));
    public static final DeferredBlock<Block> MANOS = BLOQUES.registerBlock("manos", Block::new, pieza(MapColor.COLOR_CYAN).sound(SoundType.MUD));
    /** Los que siguen peleándose: dos a brazo partido, uno con los puños en alto, unas manos que asoman y uno hundido que grita. */
    public static final DeferredBlock<Estampa> FURIOSO = BLOQUES.registerBlock("furioso", p -> new Estampa(p, 24, 24, 12, 14),
            pieza(MapColor.COLOR_CYAN).noCollission().noOcclusion());

    /** Atrezo del sexto círculo. El rescoldo arde a ratos y la llama solo se ve; el sello lo abren las ánimas. */
    public static final DeferredBlock<Block> RESCOLDO = BLOQUES.registerBlock("rescoldo", Block::new, pieza(MapColor.FIRE).lightLevel(e -> 5).sound(SoundType.DEEPSLATE_TILES));
    public static final DeferredBlock<Block> LLAMA = BLOQUES.registerBlock("llama", Block::new, pieza(MapColor.FIRE).noCollission().noOcclusion());
    public static final DeferredBlock<Block> SELLO = BLOQUES.registerBlock("sello", Block::new, pieza(MapColor.COLOR_CYAN).lightLevel(e -> 9).sound(SoundType.AMETHYST));
    public static final DeferredBlock<Block> CERA = BLOQUES.registerBlock("cera", Block::new, pieza(MapColor.SAND).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<Block> CERABLANDA = BLOQUES.registerBlock("cerablanda", Block::new, pieza(MapColor.SAND).speedFactor(0.6F).sound(SoundType.HONEY_BLOCK));
    /** Cirios grandes: uno solo, tres juntos, uno derretido y uno apagado. */
    public static final DeferredBlock<Estampa> CIRIO = BLOQUES.registerBlock("cirio", p -> new Estampa(p, 24, 24, 10, 20),
            pieza(MapColor.SAND).noOcclusion().lightLevel(e -> e.getValue(Estampa.TIPO) == 3 ? 0 : 13));
    /** Santos sin cara: uno que se la tapa, uno que reza, uno con un libro y uno que señala. */
    public static final DeferredBlock<Estampa> ESTATUA = BLOQUES.registerBlock("estatua", p -> new Estampa(p, 24), pieza(MapColor.STONE).noOcclusion());
    /** Un púlpito vacío, otro con quien predica, un atril y un reclinatorio. */
    public static final DeferredBlock<Estampa> PULPITO = BLOQUES.registerBlock("pulpito", p -> new Estampa(p, 24, 24, 18, 12), pieza(MapColor.WOOD).noOcclusion());
    /** Nichos de la cripta: calaveras, un amortajado, uno con vela y uno roto. */
    public static final DeferredBlock<Estampa> NICHO = BLOQUES.registerBlock("nicho", p -> new Estampa(p, 16),
            pieza(MapColor.STONE).noOcclusion().lightLevel(e -> e.getValue(Estampa.TIPO) == 2 ? 9 : 0));
    /** Confesionarios: callado, con alguien dentro, vacío y hundido. */
    public static final DeferredBlock<Estampa> CONFESIONARIO = BLOQUES.registerBlock("confesionario", p -> new Estampa(p, 24, 24, 24, 20),
            pieza(MapColor.WOOD).noOcclusion().lightLevel(e -> e.getValue(Estampa.TIPO) == 1 ? 9 : 0));
    /** Los tubos del órgano: seguidos, con boca, la punta y las calaveras de abajo. */
    public static final DeferredBlock<Estampa> TUBO = BLOQUES.registerBlock("tubo", p -> new Estampa(p, 16), pieza(MapColor.METAL).noOcclusion());
    /** Gente de ceniza: de rodillas sobre la espada, encapuchado, con estandarte y cantando. */
    public static final DeferredBlock<Estampa> CRUZADO = BLOQUES.registerBlock("cruzado", p -> new Estampa(p, 20, 20, 24, 24), pieza(MapColor.COLOR_GRAY).noOcclusion());

    /** Atrezo del séptimo círculo. Lo que hierve no sostiene a nadie; una flecha de ceniza lo cuaja un rato, y al rojo está a punto de ceder. */
    public static final DeferredBlock<Block> HIRVIENTE = BLOQUES.registerBlock("hirviente", com.nueveabismos.juego.Liquido::new,
            pieza(MapColor.COLOR_RED).noCollission().noOcclusion().lightLevel(e -> 7).sound(SoundType.HONEY_BLOCK));
    public static final DeferredBlock<Block> COSTRA = BLOQUES.registerBlock("costra", Block::new, pieza(MapColor.COLOR_GRAY).lightLevel(e -> 2).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> COSTRAVIVA = BLOQUES.registerBlock("costraviva", Block::new, pieza(MapColor.FIRE).lightLevel(e -> 9).sound(SoundType.BASALT));
    /** Escudos clavados unos sobre otros, corteza con cara y ramas trenzadas, que cierran el paso. */
    public static final DeferredBlock<Block> PAVES = BLOQUES.registerBlock("paves", Block::new, pieza(MapColor.WOOD).sound(SoundType.WOOD));
    public static final DeferredBlock<Block> CORTEZA = BLOQUES.registerBlock("corteza", Block::new, pieza(MapColor.TERRACOTTA_BROWN).sound(SoundType.WOOD));
    public static final DeferredBlock<Block> RAMA = BLOQUES.registerBlock("rama", Block::new, pieza(MapColor.WOOD).noOcclusion().sound(SoundType.WOOD));
    /** Lo que queda de una batalla: un escudo en pie, un haz de lanzas, un yelmo en una estaca y un montón de armas rotas. */
    public static final DeferredBlock<Estampa> PANOPLIA = BLOQUES.registerBlock("panoplia", p -> new Estampa(p, 24, 24, 24, 8), pieza(MapColor.METAL).noOcclusion());
    /** Árboles pequeños que fueron alguien: con los brazos en alto, encogido, vuelto de espaldas y partido. */
    public static final DeferredBlock<Estampa> ARBOLADO = BLOQUES.registerBlock("arbolado", p -> new Estampa(p, 24, 20, 24, 14), pieza(MapColor.WOOD).noOcclusion());

    /** Donde se tala lo que siente: madera cortada, y las herramientas de quien la corta (tajo, tronco encadenado, brazos y muela). */
    public static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> VETA = BLOQUES.registerBlock("veta", net.minecraft.world.level.block.RotatedPillarBlock::new, pieza(MapColor.WOOD).sound(SoundType.WOOD));
    public static final DeferredBlock<Estampa> TAJADERA = BLOQUES.registerBlock("tajadera", p -> new Estampa(p, 16, 24, 6, 16), pieza(MapColor.WOOD).noOcclusion());
    /** Sierra de dos, de tres bloques de largo: solo se ve, en manos de los hermanos. */
    public static final DeferredBlock<Estampa> SIERRA = BLOQUES.registerBlock("sierra", p -> new Estampa(p, 8), pieza(MapColor.METAL).noOcclusion().noCollission());
    /** Donde se entierra deprisa: cruz con un yelmo, bulto amortajado, tabla en blanco y pala en un montón de tierra. */
    public static final DeferredBlock<Estampa> FOSAL = BLOQUES.registerBlock("fosal", p -> new Estampa(p, 24, 6, 16, 10), pieza(MapColor.DIRT).noOcclusion());

    /** Los que siguen peleando: uno que huye, uno que carga, un arquero y un piquero tras su escudo. */
    public static final DeferredBlock<Estampa> BATALLADOR = BLOQUES.registerBlock("batallador", p -> new Estampa(p, 24), pieza(MapColor.TERRACOTTA_WHITE).noOcclusion());
    /** Lo que arrastra una batalla: un caballo suelto, otro caído, un carro volcado y un barril de flechas. */
    public static final DeferredBlock<Estampa> MONTURA = BLOQUES.registerBlock("montura", p -> new Estampa(p, 24, 8, 24, 14), pieza(MapColor.WOOD).noOcclusion());

    /** El teatro: telón de terciopelo, lona pintada vista por detrás y quien actúa (dos con ropa conocida, una de luto y otro sin cara). */
    public static final DeferredBlock<Block> TELON = BLOQUES.registerBlock("telon", Block::new, pieza(MapColor.COLOR_RED).sound(SoundType.WOOL));
    public static final DeferredBlock<Block> LONA = BLOQUES.registerBlock("lona", Block::new, pieza(MapColor.SAND).sound(SoundType.WOOL));
    public static final DeferredBlock<Estampa> COMEDIANTE = BLOQUES.registerBlock("comediante", p -> new Estampa(p, 24), pieza(MapColor.WOOD).noOcclusion());
    /** Lo que mueve un teatro: saco de arena con su soga, torno, candilejas y un montón de caretas. */
    public static final DeferredBlock<Estampa> TRAMOYA = BLOQUES.registerBlock("tramoya", p -> new Estampa(p, 16, 16, 9, 8),
            pieza(MapColor.WOOD).noOcclusion().lightLevel(e -> e.getValue(Estampa.TIPO) == 2 ? 13 : 0));
    /** Butacas: vacía, con alguien atento, con alguien que aplaude y rota. */
    public static final DeferredBlock<Estampa> BUTACA = BLOQUES.registerBlock("butaca", p -> new Estampa(p, 22, 24, 24, 12), pieza(MapColor.COLOR_RED).noOcclusion());
    /** Caras colgadas de la pared: la que ríe, la que llora, la roja y una sin nada. No estorban. */
    public static final DeferredBlock<Estampa> CARETA = BLOQUES.registerBlock("careta", p -> new Estampa(p, 16), pieza(MapColor.SNOW).noOcclusion().noCollission());
    /** Ropa colgada de su barra: un vestido, un jubón, un capote y un hábito con la capucha echada. */
    public static final DeferredBlock<Estampa> PERCHA = BLOQUES.registerBlock("percha", p -> new Estampa(p, 24), pieza(MapColor.COLOR_BLUE).sound(SoundType.WOOL).noOcclusion());
    /** Lo de una cocina: puchero, plato con pan, jarra y la cesta de la labor. */
    public static final DeferredBlock<Estampa> AJUAR = BLOQUES.registerBlock("ajuar", p -> new Estampa(p, 12, 2, 11, 8), pieza(MapColor.TERRACOTTA_BROWN).noOcclusion());
    /** Las sillas de una casa: una cualquiera, la de la toquilla, la de un niño y una caída. */
    public static final DeferredBlock<Estampa> SILLA = BLOQUES.registerBlock("silla", p -> new Estampa(p, 22, 22, 14, 11), pieza(MapColor.WOOD).noOcclusion());

    /** Lo de los músicos: atril con su partitura, contrabajo, timbal y serpentón apoyado en una silla. */
    public static final DeferredBlock<Estampa> INSTRUMENTO = BLOQUES.registerBlock("instrumento", p -> new Estampa(p, 22, 24, 14, 22), pieza(MapColor.COLOR_ORANGE).noOcclusion());

    /** El hielo: negro y macizo, con escarcha, firme, transparente, el que no aguanta a dos y ese mismo a punto de partirse. */
    public static final DeferredBlock<Block> HIELO_NEGRO = BLOQUES.registerBlock("hielo_negro", Block::new, pieza(MapColor.COLOR_BLACK).sound(SoundType.GLASS));
    public static final DeferredBlock<Block> ESCARCHA = BLOQUES.registerBlock("escarcha", Block::new, pieza(MapColor.SNOW).sound(SoundType.SNOW));
    public static final DeferredBlock<Block> HIELO_FIRME = BLOQUES.registerBlock("hielo_firme", Block::new, pieza(MapColor.ICE).sound(SoundType.GLASS));
    public static final DeferredBlock<Block> HIELO_CLARO = BLOQUES.registerBlock("hielo_claro", com.nueveabismos.juego.Liquido::new, pieza(MapColor.ICE).noOcclusion().sound(SoundType.GLASS));
    public static final DeferredBlock<Block> HIELO_FINO = BLOQUES.registerBlock("hielo_fino", com.nueveabismos.juego.Liquido::new, pieza(MapColor.ICE).noOcclusion().sound(SoundType.GLASS));
    public static final DeferredBlock<Block> HIELO_QUEBRADO = BLOQUES.registerBlock("hielo_quebrado", com.nueveabismos.juego.Liquido::new, pieza(MapColor.ICE).noOcclusion().sound(SoundType.GLASS));
    /** Quien está debajo, boca arriba: con las manos en el hielo, dormido, con el pelo suelto y de espaldas. */
    public static final DeferredBlock<Estampa> YACENTE = BLOQUES.registerBlock("yacente", p -> new Estampa(p, 16), pieza(MapColor.ICE).noOcclusion());
    /** Quien asoma: hasta el cuello, de cabeza, solo las manos y uno entero, de rodillas. */
    public static final DeferredBlock<Estampa> HELADO = BLOQUES.registerBlock("helado", p -> new Estampa(p, 9, 17, 12, 18), pieza(MapColor.ICE).noOcclusion());
    /** Los que echaron a correr: mirando atrás, con el pendón a rastras, tapándose la cara y ya en el suelo. */
    public static final DeferredBlock<Estampa> DESERTOR = BLOQUES.registerBlock("desertor", p -> new Estampa(p, 24, 24, 24, 6), pieza(MapColor.ICE).noOcclusion());
    /** Carámbanos: dos que cuelgan, uno clavado de abajo arriba y un trozo volcado. */
    public static final DeferredBlock<Estampa> CARAMBANO = BLOQUES.registerBlock("carambano", p -> new Estampa(p, 16, 16, 24, 10), pieza(MapColor.ICE).noOcclusion());
    /** A la vera del camino: una pala, un hito, una cruz y un farolillo. */
    public static final DeferredBlock<Estampa> JORNADA = BLOQUES.registerBlock("jornada", p -> new Estampa(p, 24, 22, 24, 18),
            pieza(MapColor.WOOD).noOcclusion().lightLevel(e -> e.getValue(Estampa.TIPO) == 3 ? 13 : 0));
    /** Lo primero que se ofreció: una gavilla y un cordero, los dos helados; el arado y una quijada. */
    public static final DeferredBlock<Estampa> OFRENDA = BLOQUES.registerBlock("ofrenda", p -> new Estampa(p, 20, 9, 12, 7), pieza(MapColor.ICE).noOcclusion());
    /** Plumas de hielo, grandes como hombres: clavada, caída, un montón y el cañón partido. */
    public static final DeferredBlock<Estampa> PLUMA = BLOQUES.registerBlock("pluma", p -> new Estampa(p, 24, 4, 7, 14), pieza(MapColor.ICE).noOcclusion());
    /** Lo de una noche al raso: un haz de leña, una manta tendida, un tocón para sentarse y el zurrón con lo que queda de pan. */
    public static final DeferredBlock<Estampa> VELADA = BLOQUES.registerBlock("velada", p -> new Estampa(p, 8, 2, 8, 9), pieza(MapColor.WOOD).noOcclusion().sound(SoundType.WOOD));

    /** Pieza de hierro que golpeaba la campana del pueblo, usada como martillo a dos manos. */
    public static final DeferredItem<SwordItem> BADAJO =
            OBJETOS.register("badajo", () -> new SwordItem(Tiers.IRON, arma("badajo", 7, -3.1F)));

    /** Guadaña de hueso y raíces: lenta, de gran alcance, y nunca se rompe. */
    public static final DeferredItem<SwordItem> SEGADORA =
            OBJETOS.register("segadora", () -> new SwordItem(Tiers.IRON, arma("segadora", 5, -2.8F)));

    /** Farol de hierro con cadena corta y almas dentro. */
    public static final DeferredItem<SwordItem> FAROL =
            OBJETOS.register("farol", () -> new SwordItem(Tiers.IRON, arma("farol", 3, -2.6F)));

    /** Arco grande de madera quemada que crea sus propias flechas. */
    public static final DeferredItem<SwordItem> ARCO =
            OBJETOS.register("arco", () -> new SwordItem(Tiers.IRON, arma("arco", 4, -2.6F)));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_OLVIDADO =
            OBJETOS.register("huevo_olvidado",
                    () -> new DeferredSpawnEggItem(OLVIDADO, 0x59636B, 0x8FE3D0, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_LAPIDARIO =
            OBJETOS.register("huevo_lapidario",
                    () -> new DeferredSpawnEggItem(LAPIDARIO, 0x3E3A36, 0xE09A3C, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_RASTRERO =
            OBJETOS.register("huevo_rastrero",
                    () -> new DeferredSpawnEggItem(RASTRERO, 0x7E8C8C, 0xC4BA9E, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_CANTERO =
            OBJETOS.register("huevo_cantero",
                    () -> new DeferredSpawnEggItem(CANTERO, 0x54382A, 0x8A8A84, new Item.Properties()));

    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ESCRIBANO =
            OBJETOS.register("huevo_escribano",
                    () -> new DeferredSpawnEggItem(ESCRIBANO, 0x2E2B3C, 0xD0BE94, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_AMANTE =
            OBJETOS.register("huevo_amante",
                    () -> new DeferredSpawnEggItem(AMANTE, 0xC4B0A6, 0xA44854, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_CELOSA =
            OBJETOS.register("huevo_celosa",
                    () -> new DeferredSpawnEggItem(CELOSA, 0x284A3E, 0xDEF078, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_LECHO =
            OBJETOS.register("huevo_lecho",
                    () -> new DeferredSpawnEggItem(LECHO, 0x4A2C20, 0x7A222E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_BOCA =
            OBJETOS.register("huevo_boca",
                    () -> new DeferredSpawnEggItem(BOCA, 0xB07062, 0xE2D4B0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_TRINCHANTE =
            OBJETOS.register("huevo_trinchante",
                    () -> new DeferredSpawnEggItem(TRINCHANTE, 0xBAAC8E, 0x6E2420, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_CEBADO =
            OBJETOS.register("huevo_cebado",
                    () -> new DeferredSpawnEggItem(CEBADO, 0xD49E88, 0xCEB884, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ACUNADO =
            OBJETOS.register("huevo_acunado",
                    () -> new DeferredSpawnEggItem(ACUNADO, 0xCC9E3E, 0x5C3630, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_TASADOR =
            OBJETOS.register("huevo_tasador",
                    () -> new DeferredSpawnEggItem(TASADOR, 0x223A34, 0xDCCCA2, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ARCA =
            OBJETOS.register("huevo_arca",
                    () -> new DeferredSpawnEggItem(ARCA, 0x603E24, 0xCC9E3E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_FURIOSO =
            OBJETOS.register("huevo_furioso",
                    () -> new DeferredSpawnEggItem(AHOGADO, 0x5E6E60, 0xFF5A32, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ATIZADOR =
            OBJETOS.register("huevo_atizador",
                    () -> new DeferredSpawnEggItem(ATIZADOR, 0xC8B48A, 0x5A2A24, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ANCLA =
            OBJETOS.register("huevo_ancla",
                    () -> new DeferredSpawnEggItem(ANCLA, 0x46524E, 0x7A4A2E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_PREDICADOR =
            OBJETOS.register("huevo_predicador",
                    () -> new DeferredSpawnEggItem(PREDICADOR, 0x4A3A34, 0xE6DCC0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_PENITENTE =
            OBJETOS.register("huevo_penitente",
                    () -> new DeferredSpawnEggItem(PENITENTE, 0xA88C74, 0x8E2A20, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_RELICARIO =
            OBJETOS.register("huevo_relicario",
                    () -> new DeferredSpawnEggItem(RELICARIO, 0xC89A3C, 0xD6CCB0, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_MESNADERO =
            OBJETOS.register("huevo_mesnadero",
                    () -> new DeferredSpawnEggItem(MESNADERO, 0x88261F, 0xCCC0A2, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_CENTAURO =
            OBJETOS.register("huevo_centauro",
                    () -> new DeferredSpawnEggItem(CENTAURO, 0x543F3A, 0x8E9094, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_ARBOL =
            OBJETOS.register("huevo_arbol",
                    () -> new DeferredSpawnEggItem(ARBOL_VIVO, 0x604C3E, 0x761E1E, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_IMPOSTOR =
            OBJETOS.register("huevo_impostor",
                    () -> new DeferredSpawnEggItem(IMPOSTOR, 0xB8946A, 0x74482C, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_TRAMOYISTA =
            OBJETOS.register("huevo_tramoyista",
                    () -> new DeferredSpawnEggItem(TRAMOYISTA, 0x2C282C, 0xFFC660, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_TITIRITERO =
            OBJETOS.register("huevo_titiritero",
                    () -> new DeferredSpawnEggItem(TITIRITERO, 0x8E1C24, 0xD6A846, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_GELIDO =
            OBJETOS.register("huevo_gelido",
                    () -> new DeferredSpawnEggItem(GELIDO, 0x96C2D8, 0x565C66, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_JUDAS =
            OBJETOS.register("huevo_judas",
                    () -> new DeferredSpawnEggItem(JUDAS, 0xBA923A, 0xE2ECF2, new Item.Properties()));
    public static final DeferredItem<DeferredSpawnEggItem> HUEVO_TEMPANO =
            OBJETOS.register("huevo_tempano",
                    () -> new DeferredSpawnEggItem(TEMPANO, 0x6292B2, 0xFFCE82, new Item.Properties()));

    /** Personaje de cada jugador. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Hermano>> HERMANO =
            DATOS.register("hermano", () -> AttachmentType.builder(() -> Hermano.NINGUNO)
                    .serialize(Hermano.CODEC).copyOnDeath()
                    // los jugadores de las pruebas no hablan este idioma
                    .sync((de, j) -> j.connection != null && j.connection.hasChannel(net.neoforged.neoforge.network.payload.SyncAttachmentsPayload.TYPE), ByteBufCodecs.VAR_INT.map(Hermano::de, Hermano::ordinal)).build());

    /** Si el jugador ya ha conseguido la segunda arma de su hermano. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SEGUNDA =
            DATOS.register("segunda_arma", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL).copyOnDeath().build());

    /** Almas de cada jugador. Se guardan con la partida y no se pierden al morir. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ALMAS =
            DATOS.register("almas", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT).copyOnDeath().build());

    /** Mejoras compradas, una por bit según {@link com.nueveabismos.almas.Mejora}. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MEJORAS =
            DATOS.register("mejoras", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT).copyOnDeath().build());

    /** Ramas, habilidades y hechizos equipados, según {@link com.nueveabismos.almas.Arbol}. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ARBOL =
            DATOS.register("arbol", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT).copyOnDeath().build());

    /** Bendición que lleva, contando desde 1, o 0 si no lleva ninguna. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> BENDICION =
            DATOS.register("bendicion", () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT).copyOnDeath().build());

    static {
        PESTANAS.register("principal", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.nueveabismos"))
                .icon(() -> SEGADORA.get().getDefaultInstance())
                .displayItems((parametros, salida) -> {
                    salida.accept(SEGADORA);
                    salida.accept(BADAJO);
                    salida.accept(FAROL);
                    salida.accept(ARCO);
                    salida.accept(HUEVO_OLVIDADO);
                    salida.accept(HUEVO_RASTRERO);
                    salida.accept(HUEVO_CANTERO);
                    salida.accept(HUEVO_ESCRIBANO);
                    salida.accept(HUEVO_AMANTE);
                    salida.accept(HUEVO_CELOSA);
                    salida.accept(HUEVO_LECHO);
                    salida.accept(HUEVO_BOCA);
                    salida.accept(HUEVO_TRINCHANTE);
                    salida.accept(HUEVO_CEBADO);
                    salida.accept(HUEVO_ACUNADO);
                    salida.accept(HUEVO_TASADOR);
                    salida.accept(HUEVO_ARCA);
                    salida.accept(HUEVO_FURIOSO);
                    salida.accept(HUEVO_ATIZADOR);
                    salida.accept(HUEVO_ANCLA);
                    salida.accept(HUEVO_PREDICADOR);
                    salida.accept(HUEVO_PENITENTE);
                    salida.accept(HUEVO_RELICARIO);
                    salida.accept(HUEVO_MESNADERO);
                    salida.accept(HUEVO_CENTAURO);
                    salida.accept(HUEVO_ARBOL);
                    salida.accept(HUEVO_IMPOSTOR);
                    salida.accept(HUEVO_TRAMOYISTA);
                    salida.accept(HUEVO_TITIRITERO);
                    salida.accept(HUEVO_GELIDO);
                    salida.accept(HUEVO_JUDAS);
                    salida.accept(HUEVO_TEMPANO);
                    salida.accept(HUEVO_LAPIDARIO);
                }).build());
    }

    private Registros() {}

    /** Los que pueden salir en una pelea. */
    public static boolean esEnemigo(EntityType<?> t) {
        return t == OLVIDADO.get() || t == RASTRERO.get() || t == CANTERO.get() || t == ESCRIBANO.get() || t == LAPIDARIO.get()
                || t == AMANTE.get() || t == CELOSA.get() || t == LECHO.get()
                || t == BOCA.get() || t == TRINCHANTE.get() || t == CEBADO.get()
                || t == ACUNADO.get() || t == TASADOR.get() || t == ARCA.get()
                || t == AHOGADO.get() || t == ATIZADOR.get() || t == ANCLA.get()
                || t == PREDICADOR.get() || t == PENITENTE.get() || t == RELICARIO.get()
                || t == MESNADERO.get() || t == CENTAURO.get() || t == ARBOL_VIVO.get()
                || t == IMPOSTOR.get() || t == TRAMOYISTA.get() || t == TITIRITERO.get()
                || t == GELIDO.get() || t == JUDAS.get() || t == TEMPANO.get()
                || t == PARTERA.get() || t == ALGUACIL.get() || t == JUEZ.get() || t == PRETENDIENTE.get() || t == NOVIAS.get()
                || t == MAESTRESALA.get() || t == TENIA.get() || t == TUERTO.get() || t == YELMO.get()
                || t == VIEJOS.get() || t == MANOJO.get() || t == INQUISIDOR.get() || t == MINOTAURO.get() || t == VERDUGO.get() || t == VOZ.get() || t == ENCADENADO.get() || t == ALA.get() || t == COMICO.get() || t == MADRE.get()
                || t == REINA.get() || t == CONSORTE.get() || t == GARGANTA.get() || t == COLOSO.get() || t == BARQUERO.get() || t == PAPA.get() || t == TOME.get() || t == SIERPE.get() || t == CAIDO.get();
    }

    private static BlockBehaviour.Properties pieza(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(-1, 3600000).noLootTable();
    }

    private static Item.Properties arma(String nombre, int dano, float ritmo) {
        return new Item.Properties().rarity(Rarity.RARE)
                .component(DataComponents.UNBREAKABLE, new Unbreakable(false))
                .attributes(SwordItem.createAttributes(Tiers.IRON, dano, ritmo)
                        .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                                new AttributeModifier(NueveAbismos.id("alcance_" + nombre), 1.0,
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        // sube bloques enteros sin saltar
                        .withModifierAdded(Attributes.STEP_HEIGHT,
                                new AttributeModifier(NueveAbismos.id("paso_" + nombre), 0.5,
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND));
    }

    static void registrar(IEventBus bus) {
        BLOQUES.register(bus);
        OBJETOS.register(bus);
        ENTIDADES.register(bus);
        PESTANAS.register(bus);
        DATOS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(OLVIDADO.get(), Olvidado.crearAtributos().build());
            e.put(RASTRERO.get(), Rastrero.crearAtributos().build());
            e.put(CANTERO.get(), Cantero.crearAtributos().build());
            e.put(ESCRIBANO.get(), Escribano.crearAtributos().build());
            e.put(AMANTE.get(), Amante.crearAtributos().build());
            e.put(CELOSA.get(), Celosa.crearAtributos().build());
            e.put(LECHO.get(), Lecho.crearAtributos().build());
            e.put(BOCA.get(), Boca.crearAtributos().build());
            e.put(TRINCHANTE.get(), Trinchante.crearAtributos().build());
            e.put(CEBADO.get(), Cebado.crearAtributos().build());
            e.put(ACUNADO.get(), Acunado.crearAtributos().build());
            e.put(TASADOR.get(), Tasador.crearAtributos().build());
            e.put(ARCA.get(), Arca.crearAtributos().build());
            e.put(AHOGADO.get(), Furioso.crearAtributos().build());
            e.put(ATIZADOR.get(), Atizador.crearAtributos().build());
            e.put(ANCLA.get(), Ancla.crearAtributos().build());
            e.put(PREDICADOR.get(), Predicador.crearAtributos().build());
            e.put(PENITENTE.get(), Penitente.crearAtributos().build());
            e.put(RELICARIO.get(), Relicario.crearAtributos().build());
            e.put(MESNADERO.get(), Mesnadero.crearAtributos().build());
            e.put(CENTAURO.get(), Centauro.crearAtributos().build());
            e.put(ARBOL_VIVO.get(), ArbolVivo.crearAtributos().build());
            e.put(IMPOSTOR.get(), Impostor.crearAtributos().build());
            e.put(TRAMOYISTA.get(), Tramoyista.crearAtributos().build());
            e.put(TITIRITERO.get(), Titiritero.crearAtributos().build());
            e.put(GELIDO.get(), Gelido.crearAtributos().build());
            e.put(JUDAS.get(), Judas.crearAtributos().build());
            e.put(TEMPANO.get(), Tempano.crearAtributos().build());
            e.put(VECINO.get(), Vecino.createMobAttributes().build());
            e.put(PARTERA.get(), Partera.crearAtributos().build());
            e.put(ALGUACIL.get(), Alguacil.crearAtributos().build());
            e.put(PRETENDIENTE.get(), Pretendiente.crearAtributos().build());
            e.put(NOVIAS.get(), Novia.crearAtributos().build());
            e.put(MAESTRESALA.get(), Maestresala.crearAtributos().build());
            e.put(TUERTO.get(), Tuerto.crearAtributos().build());
            e.put(INQUISIDOR.get(), Inquisidor.crearAtributos().build());
            e.put(MINOTAURO.get(), Minotauro.crearAtributos().build());
            e.put(VERDUGO.get(), Verdugo.crearAtributos().build());
            e.put(ENCADENADO.get(), Encadenado.crearAtributos().build());
            e.put(ALA.get(), Ala.crearAtributos().build());
            e.put(COMICO.get(), Comico.crearAtributos().build());
            e.put(MADRE.get(), Madre.crearAtributos().build());
            e.put(VOZ.get(), Voz.crearAtributos().build());
            e.put(VIEJOS.get(), Viejos.crearAtributos().build());
            e.put(MANOJO.get(), Manojo.crearAtributos().build());
            e.put(YELMO.get(), Yelmo.crearAtributos().build());
            e.put(SIERPE.get(), Sierpe.crearAtributos().build());
            e.put(CAIDO.get(), Caido.crearAtributos().build());
            e.put(TOME.get(), Tome.crearAtributos().build());
            e.put(TENIA.get(), Tenia.crearAtributos().build());
            e.put(REINA.get(), Inseparable.crearAtributos().build());
            e.put(CONSORTE.get(), Inseparable.crearAtributos().build());
            e.put(GARGANTA.get(), Garganta.crearAtributos().build());
            e.put(COLOSO.get(), Coloso.crearAtributos().build());
            e.put(BARQUERO.get(), Barquero.crearAtributos().build());
            e.put(PAPA.get(), Papa.crearAtributos().build());
            e.put(JUEZ.get(), Juez.crearAtributos().build());
            e.put(LAPIDARIO.get(), Lapidario.crearAtributos().build());
        });
    }
}
