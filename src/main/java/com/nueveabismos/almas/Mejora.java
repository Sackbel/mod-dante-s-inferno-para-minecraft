package com.nueveabismos.almas;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.juego.Hermano;
import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

/** Mejoras que se compran con almas: cuatro por arma. Se guardan por su posición, así que las nuevas van siempre al final. */
public enum Mejora {
    /** El 4.º golpe lanza un filo de ánimas. */
    FILO(Arma.SEGADORA),
    /** El giro cargado da dos vueltas. */
    GIRO(Arma.SEGADORA),
    /** Al clavarse sujeta también a los cercanos. */
    RAICES(Arma.SEGADORA),
    /** Derrotar enemigos con ella cura y da Furia. */
    COSECHA(Arma.SEGADORA),
    /** La onda se repite y llega más lejos. */
    REPLICA(Arma.BADAJO),
    /** El enemigo bateado derriba a los que golpea. */
    ARROLLAR(Arma.BADAJO),
    /** Campanada más amplia, que aturde un momento a los ligeros. */
    ECO(Arma.BADAJO),
    /** Menos daño recibido durante los golpes pesados. */
    HIERRO(Arma.BADAJO),
    /** El final del combo lanza tres ánimas. */
    ENJAMBRE(Arma.FAROL),
    /** La marca dura más y salta a otro si el marcado muere. */
    CONTAGIO(Arma.FAROL),
    /** El anillo dura más y cura al herir. */
    VORAZ(Arma.FAROL),
    /** La luz del Farol en el suelo reduce el daño de los dos. */
    AMPARO(Arma.FAROL),
    /** El final del combo dispara tres flechas. */
    ANDANADA(Arma.ARCO),
    /** La explosión deja el suelo ardiendo. */
    RESCOLDO(Arma.ARCO),
    /** La flecha cargada gana daño por cada enemigo que atraviesa. */
    HILERA(Arma.ARCO),
    /** La lluvia dura más y frena. */
    TORMENTA(Arma.ARCO);

    public static final int POR_ARMA = 4;
    private static final int[] COSTES = {60, 90, 140, 200};
    private static final float DANO_POR_FORMA = 0.1F;
    private static final Mejora[] TODAS = values();

    public final Arma arma;

    Mejora(Arma arma) { this.arma = arma; }

    public static Mejora de(int orden) { return orden >= 0 && orden < TODAS.length ? TODAS[orden] : null; }
    /** La mejora número {@code i} (de 0 a 3) de un arma. */
    public static Mejora de(Arma a, int i) { return TODAS[a.ordinal() * POR_ARMA + i]; }

    public String clave() { return "mejora.nueveabismos." + name().toLowerCase(Locale.ROOT); }

    // --- Cuentas, iguales en el servidor y en la pantalla del altar -----------------------------

    public boolean en(int compradas) { return (compradas & 1 << ordinal()) != 0; }
    public static int cuantas(int compradas, Arma a) { return Integer.bitCount(compradas >> a.ordinal() * POR_ARMA & 15); }
    /** Forma del arma, de 1 a 3: cambia cada dos mejoras. */
    public static int forma(int compradas, Arma a) { return 1 + cuantas(compradas, a) / 2; }
    /** Almas que cuesta la siguiente mejora de un arma, o -1 si ya las tiene todas. */
    public static int coste(int compradas, Arma a) {
        int n = cuantas(compradas, a);
        return n < COSTES.length ? COSTES[n] : -1;
    }

    /** La forma va en el propio objeto: así la ven los dos en la mano, en la interfaz y al soltarlo. */
    public static void vestir(ItemStack objeto, int forma) {
        CustomModelData actual = objeto.get(DataComponents.CUSTOM_MODEL_DATA);
        if ((actual == null ? 1 : actual.value()) == forma) return;
        if (forma == 1) objeto.remove(DataComponents.CUSTOM_MODEL_DATA);
        else objeto.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(forma));
    }

    public static ItemStack muestra(Arma a, int forma) {
        ItemStack objeto = a.objeto().getDefaultInstance();
        vestir(objeto, forma);
        return objeto;
    }

    // --- Servidor ------------------------------------------------------------------------------

    public static int compradas(Player j) { return j.getData(Registros.MEJORAS); }
    public boolean la(Player j) { return en(compradas(j)); }
    public static int forma(Player j, Arma a) { return forma(compradas(j), a); }
    /** Multiplicador del daño según la forma del arma. */
    public static float fuerza(Player j, Arma a) { return a == null ? 1 : 1 + DANO_POR_FORMA * (forma(compradas(j), a) - 1); }

    private static boolean lleva(ServerPlayer j, Arma a) {
        Hermano h = Hermano.de(j);
        return h.arma == a || h.segunda == a && a != null && j.getData(Registros.SEGUNDA);
    }

    /** Si le alcanza para alguna mejora de las armas que ya tiene. */
    public static boolean alcanza(ServerPlayer j) {
        for (Arma a : Arma.values()) {
            int coste = coste(compradas(j), a);
            if (lleva(j, a) && coste > 0 && Almas.de(j) >= coste) return true;
        }
        return false;
    }

    /** Gasta las almas y aplica la mejora. No se puede deshacer. Quien llama comprueba que haya un altar cerca. */
    public boolean comprar(ServerPlayer j) {
        int antes = compradas(j), coste = coste(antes, arma);
        if (en(antes) || !lleva(j, arma) || Almas.de(j) < coste) return false;
        int ahora = antes | 1 << ordinal();
        j.setData(Registros.MEJORAS, ahora);
        Almas.dar(j, -coste);
        boolean cambia = forma(ahora, arma) > forma(antes, arma);
        j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, j.getX(), j.getY(0.6), j.getZ(), cambia ? 70 : 24, 0.4, 0.7, 0.4, cambia ? 0.12 : 0.04);
        j.level().playSound(null, j.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
        j.level().playSound(null, j.blockPosition(), cambia ? SoundEvents.TOTEM_USE : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, cambia ? 0.5F : 1.2F, cambia ? 1.2F : 0.7F);
        if (cambia) {
            Component aviso = Component.translatable("juego.nueveabismos.forma", arma.objeto().getDescription());
            for (ServerPlayer o : j.server.getPlayerList().getPlayers()) o.displayClientMessage(aviso, true);
        }
        return true;
    }
}
