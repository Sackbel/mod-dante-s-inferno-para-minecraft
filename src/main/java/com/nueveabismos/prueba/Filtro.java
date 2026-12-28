package com.nueveabismos.prueba;

import com.mojang.logging.LogUtils;
import com.nueveabismos.NueveAbismos;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestRegistry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Con -Psolo=PruebasPeleas,cargafrena solo se pasan las pruebas de esas clases o con ese trozo de nombre. */
@EventBusSubscriber(modid = NueveAbismos.ID)
final class Filtro {
    private static final String SOLO = System.getProperty("nueveabismos.solo", "");

    private Filtro() {}

    /** Las órdenes se registran después de reunir las pruebas y antes de que el servidor copie la lista. */
    @SubscribeEvent
    static void reducir(RegisterCommandsEvent e) {
        if (SOLO.isBlank()) return;
        Set<String> nombres = new HashSet<>(), trozos = new HashSet<>();
        for (String s : SOLO.split(",")) {
            try {
                for (Method m : Class.forName("com.nueveabismos.prueba." + s).getDeclaredMethods()) nombres.add(m.getName().toLowerCase(Locale.ROOT));
            } catch (ClassNotFoundException | NoClassDefFoundError x) {
                trozos.add(s.toLowerCase(Locale.ROOT));
            }
        }
        GameTestRegistry.getAllTestFunctions().removeIf(t -> !nombres.contains(t.testName()) && trozos.stream().noneMatch(t.testName()::contains));
        LogUtils.getLogger().info("FILTRO {} pruebas", GameTestRegistry.getAllTestFunctions().size());
    }
}
