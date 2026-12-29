package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Estampa;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java candela sala x z sala x z...»: llevar una llama en la mano de un cirio a otro, en ese orden; del primero se toma. Quema: nadie la aguanta
 * mucho rato, así que por el camino se la pasan. Si se apaga, se vuelve a por ella al último cirio encendido. En cada sitio hay un {@code na:cirio}.
 */
public final class Candela implements Ganchos.Accion {
    /** Lo que se aguanta en una mano, cuándo avisa y lo que tarda esa mano en poder cogerla otra vez. */
    public static final int AGUANTA = 64, AVISO = 24, ENFRIA = 16;
    private static final double LLEGA = 2.8, MOVIDA = 0.4;
    private static final float TOMA = 2.4F, RELEVO = 3.2F, DANO = 2;
    private static final List<Hermano> DOS = List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO);

    private final List<BlockPos> cirios = new ArrayList<>();
    private final List<Vec3> pies = new ArrayList<>();
    private int prendidos = 1, queda, desde, reloj, apagadas;
    private Hermano lleva;
    private boolean ofrecida;
    private Vec3 relevo;
    private Display.BlockDisplay llama;

    @Override
    public void empezar(Circulo c, List<String> d) {
        for (int i = 0; i + 2 < d.size(); i += 3) {
            Sala s = c.sala(d.get(i));
            int x = s.x + Integer.parseInt(d.get(i + 1)), z = s.z + Integer.parseInt(d.get(i + 2)), y = s.y + 1;
            while (y < s.y + 5 && !c.obra().lienzo.en(x, y, z).is(Registros.CIRIO.get())) y++;
            if (y == s.y + 5) throw new IllegalStateException("no hay ningún cirio en «" + s.id + "» " + d.get(i + 1) + " " + d.get(i + 2));
            cirios.add(new BlockPos(x, y, z));
            pies.add(c.en(s.id, x - s.x, 0, z - s.z));
            pintar(c, i / 3, i == 0);
        }
    }

    // --- Para las pruebas
    public int prendidos() { return prendidos; }
    public int cuantos() { return cirios.size(); }
    public Hermano portador() { return lleva; }
    public int apagadas() { return apagadas; }
    public Vec3 pie(int i) { return pies.get(i); }
    public boolean arde(Circulo c, int i) { return c.obra().lienzo.en(cirios.get(i).asLong()).getValue(Estampa.TIPO) == 0; }

    private void pintar(Circulo c, int i, boolean arde) {
        BlockPos p = cirios.get(i);
        BlockState s = c.obra().lienzo.en(p.asLong()).setValue(Estampa.TIPO, arde ? 0 : 3);
        c.bloque(p.getX(), p.getY(), p.getZ(), s);
    }

    private static Hermano otro(Hermano h) { return h == Hermano.SEPULTURERO ? Hermano.CAMPANERO : Hermano.SEPULTURERO; }
    private static Component texto(String s) { return Component.translatable("faena.nueveabismos.regla.candela." + s); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (prendidos >= cirios.size()) return true;
        if (lleva == null) {
            if (!ofrecida) for (Hermano h : DOS) c.dar(h, new Faena(pies.get(prendidos - 1), TOMA, Boton.ACCION, texto("tomar"), true, j -> tomar(c, h, j)));
            ofrecida = true;
            guiar(c);
            return false;
        }
        ServerPlayer j = todos.stream().filter(k -> Hermano.de(k) == lleva).findFirst().orElse(null);
        if (j == null || Caidos.caido(j)) {
            apagar(c, j);
            return false;
        }
        mover(c, j);
        guiar(c);
        if (j.position().distanceTo(pies.get(prendidos)) <= LLEGA) {
            prender(c);
            return prendidos >= cirios.size();
        }
        if (--queda <= 0) {
            j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano);
            apagar(c, j);
            return false;
        }
        if (queda <= AVISO && queda % 6 == 0) Reglas.sonar(c, j.position(), SoundEvents.FIRE_EXTINGUISH, 0.5F, 1.6F);
        // el relevo va con quien la lleva
        if (reloj - desde >= ENFRIA && (relevo == null || relevo.distanceTo(j.position()) > MOVIDA)) {
            Hermano h = otro(lleva);
            relevo = j.position();
            c.dar(h, new Faena(relevo, RELEVO, Boton.ACCION, texto("relevo"), true, k -> tomar(c, h, k)));
        }
        return false;
    }

    private void tomar(Circulo c, Hermano h, ServerPlayer j) {
        if (h == lleva || prendidos >= cirios.size() || Caidos.caido(j) || lleva != null && reloj - desde < ENFRIA) return;
        lleva = h;
        queda = AGUANTA;
        desde = reloj;
        soltarFaenas(c);
        mover(c, j);
        Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, j.position().add(0, 0.6, 0), 0.5F);
        Reglas.sonar(c, j.position(), SoundEvents.FIRECHARGE_USE, 0.8F, 1.4F);
    }

    private void soltarFaenas(Circulo c) {
        for (Hermano h : DOS) c.dar(h, null);
        ofrecida = false;
        relevo = null;
    }

    private void mover(Circulo c, ServerPlayer j) {
        Vec3 v = j.position().add(0, 1.25, 0);
        if (llama == null) llama = Guia.figura(c, Registros.LLAMA.get().defaultBlockState(), v, 0.55F);
        llama.moveTo(v.x, v.y, v.z, 0, 0);
        // mengua según se acaba
        if (reloj % 2 == 0) c.mundo().sendParticles(ParticleTypes.FLAME, v.x, v.y + 0.3, v.z, 1 + queda / 24, 0.12, 0.15, 0.12, 0.01);
        if (queda <= AVISO) c.mundo().sendParticles(ParticleTypes.SMOKE, v.x, v.y + 0.5, v.z, 3, 0.1, 0.1, 0.1, 0.02);
    }

    /** Al cirio que toca se lo distingue de lejos. */
    private void guiar(Circulo c) {
        if (reloj % 10 != 0) return;
        Vec3 p = pies.get(lleva == null ? prendidos - 1 : prendidos);
        c.mundo().sendParticles(ParticleTypes.END_ROD, p.x, p.y + 4, p.z, 4, 0.15, 1.2, 0.15, 0.01);
    }

    private void prender(Circulo c) {
        pintar(c, prendidos, true);
        Vec3 p = pies.get(prendidos++);
        queda = AGUANTA;
        c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y + 2.5, p.z, 30, 0.3, 0.5, 0.3, 0.05);
        Reglas.sonar(c, p, SoundEvents.BELL_BLOCK, 1.4F, 0.7F + 0.12F * prendidos);
        if (prendidos >= cirios.size()) quitar(c);
    }

    private void apagar(Circulo c, ServerPlayer j) {
        apagadas++;
        if (j != null) Reglas.sonar(c, j.position(), SoundEvents.FIRE_EXTINGUISH, 1.2F, 0.7F);
        for (ServerPlayer k : c.hermanos()) Reglas.decir(k, "regla.candela.apagada");
        quitar(c);
    }

    private void quitar(Circulo c) {
        lleva = null;
        soltarFaenas(c);
        if (llama != null) llama.discard();
        llama = null;
    }

    @Override
    public String aviso(Circulo c, Hermano h) {
        if (lleva == null) return "regla.candela";
        if (h == lleva) return queda <= AVISO ? "regla.candela.quema" : "regla.candela.lleva";
        return "regla.candela.releva";
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (prendidos >= cirios.size()) return null;
        return pies.get(lleva == null ? prendidos - 1 : prendidos).add(0, 0, -1.4);
    }

    @Override public void acabar(Circulo c) { quitar(c); }
}
