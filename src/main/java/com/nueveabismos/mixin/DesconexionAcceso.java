package com.nueveabismos.mixin;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** El motivo de la desconexión, para mostrarlo en la pantalla del mod. */
@Mixin(DisconnectedScreen.class)
public interface DesconexionAcceso {
    @Accessor("details") DisconnectionDetails nueveabismos$detalles();
}
