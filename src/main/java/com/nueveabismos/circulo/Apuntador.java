package com.nueveabismos.circulo;

import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/**
 * «java apuntador sala»: alguien va dictando el papel de cada hermano, pero al oído del otro: cada uno lee y ve brillar lo que le toca hacer a su hermano, y se lo dice.
 * Cada cosa pide una función distinta de las armas. En el último verso les toca a los dos a la vez. Equivocarse o quedarse en blanco repite el verso.
 * La sala lleva una campana, un brasero, una puerta agrietada, una palanca y dos sitios más, con los nombres de aquí.
 */
public final class Apuntador implements Ganchos.Accion {
    /** Lo que se le puede pedir a cada uno. */
    public enum Papel {
        CAMPANA(Hermano.CAMPANERO), LLAMA(Hermano.CAMPANERO), BOMBO(Hermano.CAMPANERO), GARFIO(Hermano.SEPULTURERO), FAROL(Hermano.SEPULTURERO), SOGA(Hermano.SEPULTURERO);

        public final Hermano de;
        Papel(Hermano de) { this.de = de; }
        private String clave() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** Los nombres de lo que hay en la sala, y los dos sitios que no tienen: dónde se alza el Farol y dónde se corta la soga. */
    static final String TOQUE = "toque", CANDILEJA = "candileja", TAMBOR = "bombo", CABO = "cabo";
    static final int[] FAROLERO = {-10, 5}, AMARRE = {-6, 11};
    /** Cuántas cosas lleva cada verso; el último, de dos en dos. Ticks para cada una, y lo que hay que sostener el Farol. */
    public static final int[] VERSOS = {3, 4, 3};
    public static final int TIEMPO = 420, ALUMBRA = 16, RESPIRO = 24;
    /** Desde tantos fallos, cada uno lee también lo suyo. */
    public static final int PACIENCIA = 4;
    private static final double CERCA = 2.4;
    private static final float DANO = 2;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private Sala s;
    private final Map<Hermano, Papel> pide = new EnumMap<>(Hermano.class), antes = new EnumMap<>(Hermano.class);
    private int reloj, verso, van, queda, respiro = 40, luz, fallos, suelta, apaga;

    @Override
    public void empezar(Circulo c, List<String> d) { s = c.obra().salas.get(d.get(0)); }

    // --- Para las pruebas
    public int verso() { return verso; }
    public int van() { return van; }
    public int fallos() { return fallos; }
    public Papel pide(Hermano h) { return pide.get(h); }

    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    private BlockPos cosa(Circulo c, Papel p) {
        return switch (p) {
            case CAMPANA -> c.obra().campanas.get(TOQUE);
            case LLAMA -> c.obra().braseros.get(CANDILEJA);
            case BOMBO -> BlockPos.of(c.obra().puertas.get(TAMBOR).celdas.getLong(0));
            case GARFIO -> c.obra().palancas.get(CABO);
            case FAROL -> new BlockPos(s.x + FAROLERO[0], s.y + 1, s.z + FAROLERO[1]);
            case SOGA -> new BlockPos(s.x + AMARRE[0], s.y + 1, s.z + AMARRE[1]);
        };
    }
    public Vec3 donde(Circulo c, Papel p) { return Vec3.atBottomCenterOf(c.origen().offset(cosa(c, p))); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (reloj++ == 0) c.dar(Hermano.SEPULTURERO, new Faena(donde(c, Papel.SOGA), 2.6F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.apuntador"), false, j -> hecho(c, Papel.SOGA)));
        if (suelta > 0 && --suelta == 0) c.tirada(cosa(c, Papel.GARFIO), false);
        if (apaga > 0 && --apaga == 0) c.brasero(cosa(c, Papel.LLAMA), false);
        if (verso >= VERSOS.length) return suelta == 0 && apaga == 0;
        if (todos.size() < 2) return false;
        if (respiro > 0) {
            if (--respiro == 0) dictar(c);
            return false;
        }
        for (ServerPlayer j : todos) {
            Hermano h = Hermano.de(j);
            Papel suyo = pide.get(h), ajeno = pide.get(otro(h));
            // solo brilla para quien tiene que decirlo
            if (reloj % 6 == 0) {
                if (ajeno != null) brillar(c, j, ajeno);
                if (suyo != null && fallos >= PACIENCIA) brillar(c, j, suyo);
            }
            if (suyo != Papel.FAROL || h != Hermano.SEPULTURERO) continue;
            boolean alumbra = !Caidos.caido(j) && Arma.de(j) == Arma.FAROL && j.position().subtract(donde(c, Papel.FAROL)).horizontalDistance() < CERCA;
            luz = alumbra ? luz + 1 : 0;
            if (luz >= ALUMBRA) hecho(c, Papel.FAROL);
        }
        if (respiro == 0 && --queda <= 0) fallar(c, "blanco");
        else if (respiro == 0 && queda < 100 && queda % 20 == 0) Reglas.sonar(c, c.en(s.id, 0, 4, 0), SoundEvents.NOTE_BLOCK_HAT.value(), 2, 0.8F);
        return false;
    }

    private void brillar(Circulo c, ServerPlayer j, Papel p) {
        Vec3 v = donde(c, p);
        c.mundo().sendParticles(j, ParticleTypes.END_ROD, true, v.x, v.y + 1.2, v.z, 5, 0.7, 0.9, 0.7, 0.01);
    }

    /** Lo siguiente: por turnos sueltos o, en el último verso, uno para cada hermano. Nunca dos veces seguidas lo mismo. */
    private void dictar(Circulo c) {
        pide.clear();
        luz = 0;
        queda = TIEMPO;
        Hermano solo = c.azar().nextBoolean() ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
        for (Hermano h : DOS) {
            if (verso < VERSOS.length - 1 && h != solo) continue;
            List<Papel> l = new ArrayList<>();
            for (Papel p : Papel.values()) if (p.de == h && p != antes.get(h)) l.add(p);
            Papel p = l.get(c.azar().nextInt(l.size()));
            pide.put(h, p);
            antes.put(h, p);
        }
        for (ServerPlayer j : c.hermanos()) if (pide.containsKey(otro(Hermano.de(j))))
            j.playNotifySound(SoundEvents.VILLAGER_AMBIENT, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.6F);
    }

    /** Alguien ha hecho eso, le tocara o no. A quien no le tocaba nada, no se le tiene en cuenta. */
    private void hecho(Circulo c, Papel p) {
        if (verso >= VERSOS.length || respiro > 0 || !pide.containsKey(p.de)) return;
        if (pide.get(p.de) != p) {
            fallar(c, "mal");
            return;
        }
        pide.remove(p.de);
        Reglas.sonar(c, donde(c, p), SoundEvents.NOTE_BLOCK_HARP.value(), 2, 0.8F + van * 0.15F);
        if (!pide.isEmpty()) return;
        respiro = RESPIRO;
        if (++van < VERSOS[verso]) return;
        van = 0;
        verso++;
        Reglas.sonar(c, c.en(s.id, 0, 3, 0), SoundEvents.PLAYER_LEVELUP, 1.4F, 0.7F + verso * 0.15F);
        if (verso < VERSOS.length) for (ServerPlayer j : c.hermanos()) Reglas.decir(j, verso == VERSOS.length - 1 ? "regla.apuntador.ambos" : "regla.apuntador.otro");
    }

    private void fallar(Circulo c, String como) {
        fallos++;
        van = 0;
        respiro = 50;
        pide.clear();
        Reglas.sonar(c, c.en(s.id, 0, 4, 0), SoundEvents.WITCH_CELEBRATE, 1.8F, 0.6F);
        for (ServerPlayer j : c.hermanos()) {
            if (como.equals("mal")) Tren.herir(c, j, DANO);
            Efecto.de(j, Efecto.Clase.NEGRO, j.position(), 0, 0, 16);
            Reglas.decir(j, "regla.apuntador." + como);
        }
    }

    @Override public void campana(Circulo c, BlockPos p) { if (p.equals(cosa(c, Papel.CAMPANA))) hecho(c, Papel.CAMPANA); }
    @Override public void mazazo(Circulo c, BlockPos p) { if (c.obra().puertas.get(TAMBOR).celdas.contains(p.asLong())) hecho(c, Papel.BOMBO); }

    @Override
    public void flecha(Circulo c, BlockPos p) {
        if (!p.equals(cosa(c, Papel.LLAMA))) return;
        c.brasero(p, true);
        apaga = 40;
        hecho(c, Papel.LLAMA);
    }

    @Override
    public void palanca(Circulo c, BlockPos p) {
        if (!p.equals(cosa(c, Papel.GARFIO)) || suelta > 0) return;
        c.tirada(p, true);
        suelta = 30;
        hecho(c, Papel.GARFIO);
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (verso >= VERSOS.length) return null;
        Papel ajeno = pide.get(otro(h)), suyo = pide.get(h);
        if (ajeno != null) return "regla.apuntador.dile." + ajeno.clave();
        if (suyo != null) return fallos >= PACIENCIA ? "regla.apuntador.tuyo." + suyo.clave() : "regla.apuntador.pregunta";
        return "regla.apuntador";
    }

    @Override public Vec3 meta(Circulo c, Hermano h) { return pide.get(h) == null ? null : donde(c, pide.get(h)).multiply(1, 0, 1).add(0, c.en(s.id, 0, 0, 0).y, 0); }
    @Override public BlockPos toca(Circulo c) { return pide.get(Hermano.CAMPANERO) == Papel.CAMPANA ? cosa(c, Papel.CAMPANA) : null; }
    @Override public BlockPos pide(Circulo c) { return pide.get(Hermano.SEPULTURERO) == Papel.GARFIO ? cosa(c, Papel.GARFIO) : null; }
    @Override public BlockPos prende(Circulo c) { return pide.get(Hermano.CAMPANERO) == Papel.LLAMA ? cosa(c, Papel.LLAMA) : null; }
    @Override public BlockPos golpea(Circulo c) { return pide.get(Hermano.CAMPANERO) == Papel.BOMBO ? cosa(c, Papel.BOMBO) : null; }
    @Override public Arma empuna(Hermano h) { return h == Hermano.SEPULTURERO ? pide.get(h) == Papel.FAROL ? Arma.FAROL : Arma.SEGADORA : null; }

    @Override
    public void acabar(Circulo c) {
        c.dar(Hermano.SEPULTURERO, null);
        if (suelta > 0) c.tirada(cosa(c, Papel.GARFIO), false);
        if (apaga > 0) c.brasero(cosa(c, Papel.LLAMA), false);
        suelta = apaga = 0;
    }
}
