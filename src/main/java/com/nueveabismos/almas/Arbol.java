package com.nueveabismos.almas;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.juego.Partida;
import java.util.Locale;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * Ramas sacra e impía. Se paga por abrir cada nivel de una rama y por cada habilidad; cada una pide la anterior de su tipo.
 * Todo cabe en un entero: dos bits por habilidad, dos por rama y cuatro por hueco de hechizo.
 */
public final class Arbol {
    public static final int NIVELES = 3, HUECOS = 2;
    private static final int[] COSTE_NIVEL = {150, 250, 350}, COSTE_DON = {80, 150, 220};
    private static final int BITS_RAMA = 16, BITS_HUECO = 20;
    /** Puntos de vida (dos por corazón) que suma cada nivel de Vida, acumulados. */
    private static final int[] VIDA = {0, 3, 6, 10};
    private static final ResourceLocation MODIFICADOR = NueveAbismos.id("vida");

    public enum Rama {
        SACRA, IMPIA;
        public String clave() { return "rama.nueveabismos." + name().toLowerCase(Locale.ROOT); }
    }

    /** Se guardan por su posición. Los hechizos se equipan; los demás actúan siempre. */
    public enum Don {
        PLEGARIA(Rama.SACRA, true), HALO(Rama.SACRA, true), VIDA(Rama.SACRA, false), MAGIA(Rama.SACRA, false),
        LAMENTO(Rama.IMPIA, true), FOSA(Rama.IMPIA, true), FUERZA(Rama.IMPIA, false), FURIA(Rama.IMPIA, false);

        private static final Don[] TODOS = values();
        public final Rama rama;
        public final boolean hechizo;

        Don(Rama rama, boolean hechizo) {
            this.rama = rama;
            this.hechizo = hechizo;
        }

        public static Don de(int i) { return i >= 0 && i < TODOS.length ? TODOS[i] : null; }
        public String clave() { return "don.nueveabismos." + name().toLowerCase(Locale.ROOT); }

        /** Nivel comprado, de 0 a 3. */
        public int en(int arbol) { return arbol >> ordinal() * 2 & 3; }
        public int en(Player j) { return en(de(j)); }
        private static int de(Player j) { return j.getData(Registros.ARBOL); }
    }

    private Arbol() {}

    // --- Cuentas, iguales en el servidor y en la pantalla ---------------------------------------

    /** Niveles abiertos de una rama, de 0 a 3. */
    public static int abierto(int arbol, Rama r) { return arbol >> BITS_RAMA + r.ordinal() * 2 & 3; }
    /** Almas por abrir el nivel siguiente al dado, o -1 si no hay más. */
    public static int costeNivel(int abierto) { return abierto < NIVELES ? COSTE_NIVEL[abierto] : -1; }
    public static int costeDon(int nivel) { return nivel < NIVELES ? COSTE_DON[nivel] : -1; }
    /** Si se puede comprar ya el nivel siguiente de esa habilidad, almas aparte. */
    public static boolean disponible(int arbol, Don d) { return d.en(arbol) < abierto(arbol, d.rama); }

    public static Don equipado(int arbol, int hueco) { return Don.de((arbol >> BITS_HUECO + hueco * 4 & 15) - 1); }

    private static int conHueco(int arbol, int hueco, Don d) {
        int bit = BITS_HUECO + hueco * 4;
        return arbol & ~(15 << bit) | (d == null ? 0 : d.ordinal() + 1) << bit;
    }

    // --- Servidor ------------------------------------------------------------------------------

    public static int de(Player j) { return j.getData(Registros.ARBOL); }
    public static Don equipado(Player j, int hueco) { return equipado(de(j), hueco); }

    public static boolean abrir(ServerPlayer j, Rama r) {
        int antes = de(j), coste = costeNivel(abierto(antes, r));
        if (coste < 0 || Almas.de(j) < coste) return false;
        j.setData(Registros.ARBOL, antes + (1 << BITS_RAMA + r.ordinal() * 2));
        Almas.dar(j, -coste);
        celebrar(j, true);
        return true;
    }

    public static boolean comprar(ServerPlayer j, Don d) {
        int antes = de(j), nivel = d.en(antes), coste = costeDon(nivel);
        if (!disponible(antes, d) || Almas.de(j) < coste) return false;
        int ahora = antes + (1 << d.ordinal() * 2);
        // el primer nivel de un hechizo ocupa el primer hueco libre
        if (nivel == 0 && d.hechizo) {
            for (int h = 0; h < HUECOS; h++) {
                if (equipado(ahora, h) != null) continue;
                ahora = conHueco(ahora, h, d);
                break;
            }
        }
        j.setData(Registros.ARBOL, ahora);
        Almas.dar(j, -coste);
        aplicar(j);
        if (d == Don.VIDA) j.heal(VIDA[nivel + 1] - VIDA[nivel]);
        celebrar(j, false);
        return true;
    }

    /** Si ya estaba en el otro hueco, los dos se intercambian. */
    public static boolean equipar(ServerPlayer j, int hueco, Don d) {
        int a = de(j);
        if (hueco < 0 || hueco >= HUECOS || d == null || !d.hechizo || d.en(a) == 0 || equipado(a, hueco) == d) return false;
        int otro = 1 - hueco;
        if (equipado(a, otro) == d) a = conHueco(a, otro, equipado(a, hueco));
        j.setData(Registros.ARBOL, conHueco(a, hueco, d));
        return true;
    }

    /** Pone la vida máxima que le corresponde. No hace nada si ya la tiene. */
    public static void aplicar(ServerPlayer j) {
        var vida = j.getAttribute(Attributes.MAX_HEALTH);
        int suma = VIDA[Don.VIDA.en(j)];
        AttributeModifier hay = vida.getModifier(MODIFICADOR);
        if ((hay == null ? 0 : hay.amount()) == suma) return;
        vida.removeModifier(MODIFICADOR);
        if (suma > 0) vida.addTransientModifier(new AttributeModifier(MODIFICADOR, suma, AttributeModifier.Operation.ADD_VALUE));
        if (j.getHealth() > j.getMaxHealth()) j.setHealth(j.getMaxHealth());
    }

    /** Multiplicador del daño de armas y hechizos. */
    public static float fuerza(Player j) { return 1 + 0.05F * Don.FUERZA.en(j); }
    /** Multiplicador de la carga de la Furia. */
    public static float ritmoFuria(Player j) { return 1 + 0.1F * Don.FURIA.en(j); }

    static void celebrar(ServerPlayer j, boolean mucho) {
        j.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, j.getX(), j.getY(0.6), j.getZ(), mucho ? 70 : 24, 0.4, 0.7, 0.4, mucho ? 0.12 : 0.04);
        j.level().playSound(null, j.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
        j.level().playSound(null, j.blockPosition(), mucho ? SoundEvents.TOTEM_USE : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, mucho ? 0.5F : 1.2F, mucho ? 1.2F : 0.7F);
    }

    /** Pone al día la pantalla y la interfaz de su dueño. */
    public static void informar(ServerPlayer j, boolean abrirAltar) {
        Bendicion b = Bendicion.de(j);
        Paquetes.enviar(j, new PaquetesAlmas.Estado(Mejora.compradas(j), de(j), b == null ? -1 : b.ordinal(), Partida.puedeComprar(j), abrirAltar));
    }
}
