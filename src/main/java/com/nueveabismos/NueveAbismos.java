package com.nueveabismos;

import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Paquetes;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(NueveAbismos.ID)
public final class NueveAbismos {
    public static final String ID = "nueveabismos";

    public NueveAbismos(IEventBus modBus) {
        Registros.registrar(modBus);
        modBus.addListener(Almas::registrarPaquetes);
        modBus.addListener(Paquetes::registrar);
    }

    public static ResourceLocation id(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(ID, ruta);
    }
}
