package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * «java avenida sala x z»: dos canales en paralelo, uno para cada hermano, y detrás de los dos viene el oro fundido. Van por turnos: Daniel tira de una
 * palanca y abre la esclusa de David; David corre a su rueda, la gira y abre la de Daniel; y así tres veces. A quien alcanza lo quema, sin matarlo, y
 * los arrastra a los dos al principio de ese tramo. En el archivo, detrás va «abrir» con las seis esclusas.
 */
public final class Avenida implements Ganchos.Accion {
    /** Ticks por fila, los de antes de la primera, los de gracia tras cada arrastre y las vueltas de cada rueda. */
    public static final int RITMO = 13, SALE = 70, GRACIA = 60, VUELTAS = 5;
    /** Por orden: la que abre Daniel y la que abre David, tres veces. */
    static final String[] ESCLUSAS = {"esclusa_uno", "esclusa_dos", "esclusa_tres", "esclusa_cuatro", "esclusa_cinco", "esclusa_seis"}, PALANCAS = {"tiro_uno", "tiro_dos", "tiro_tres"};
    /** Medidos desde el centro de la sala: dónde está cada rueda y dónde empieza cada tramo. */
    static final int[] RUEDAS = {-14, 7, 28}, TRAMOS = {-35, -12, 9};
    /** El canal va de aquí hasta aquí, y ocupa estas columnas a cada lado. */
    static final int DESDE = -32, HASTA = 32, DENTRO = 4, FUERA = 8, MEDIO = 6;
    private static final int VENTAJA = 9;
    private static final double RADIO = 4;
    private static final float DANO = 5, ALCANCE = 2.8F;

    private Sala s;
    private Vec3 meta;
    private int turno, vueltas, frente, reloj, espera = SALE;
    private final List<BlockPos> puestas = new ArrayList<>();

    @Override
    public void empezar(Circulo c, List<String> d) {
        s = c.obra().salas.get(d.get(0));
        meta = c.en(s.id, Double.parseDouble(d.get(1)), 0, Double.parseDouble(d.get(2)));
        frente = DESDE - VENTAJA;
        for (String e : ESCLUSAS) c.cerrar(e);
        for (String p : PALANCAS) c.tirada(c.obra().palancas.get(p), false);
    }

    /** Cuántas esclusas han abierto. */
    public int abiertas() { return turno; }
    /** Primera fila que aún no ha mojado, medida desde el centro de la sala. */
    public int frente() { return frente; }

    private int tramo() { return Math.min(turno / 2, TRAMOS.length - 1); }
    private Vec3 inicio(Circulo c, Hermano h) { return c.en(s.id, h == Hermano.SEPULTURERO ? MEDIO : -MEDIO, 0, TRAMOS[tramo()]); }
    private Vec3 rueda(Circulo c) { return c.en(s.id, -MEDIO + 1, 0, RUEDAS[turno / 2]); }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> suyos) {
        List<ServerPlayer> todos = c.hermanos();
        if (reloj++ == 0) avisar(c);
        boolean acabado = turno == ESCLUSAS.length;
        if (acabado && todos.size() >= 2 && todos.stream().allMatch(j -> j.position().distanceTo(meta) <= RADIO)) return true;
        if (!acabado && turno % 2 == 0 && reloj % 8 == 1) c.destello(pide(c));
        // que se siga sabiendo qué toca, sin tapar lo demás
        if (reloj % 90 == 0) decir(c);
        if (espera > 0) {
            if (--espera == 40) for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.WARDEN_AGITATED, 1.2F, 0.5F);
            return false;
        }
        if (reloj % 5 == 0) hervir(c);
        if (reloj % RITMO == 0 && frente <= HASTA) avanzar(c);
        double borde = c.en(s.id, 0, 0, frente).z - 0.5;
        for (ServerPlayer j : todos) if (frente <= HASTA && j.getZ() < borde && j.getZ() > c.en(s.id, 0, 0, -s.largo).z - 2 && Math.abs(j.getY() - meta.y) < 5) {
            arrastrar(c, todos, j);
            break;
        }
        return false;
    }

    private void avanzar(Circulo c) {
        if (frente >= DESDE) for (int l = -1; l <= 1; l += 2) for (int x = DENTRO; x <= FUERA; x++) {
            BlockPos p = new BlockPos(s.x + l * x, s.y + 1, s.z + frente);
            if (!c.obra().lienzo.en(p.getX(), p.getY(), p.getZ()).isAir()) continue;
            c.bloque(p.getX(), p.getY(), p.getZ(), Registros.COLADA.get().defaultBlockState());
            puestas.add(p);
        }
        frente++;
    }

    private void hervir(Circulo c) {
        if (frente < DESDE) return;
        for (int l = -1; l <= 1; l += 2) {
            Vec3 p = c.en(s.id, l * MEDIO, 0.9, Math.min(frente, HASTA));
            c.mundo().sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 3, 1.4, 0.1, 0.3, 0);
            c.mundo().sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 5, 1.6, 0.1, 0.4, 0.02);
            if (reloj % 20 == 0) Reglas.sonar(c, p, SoundEvents.LAVA_AMBIENT, 2, 0.6F);
        }
    }

    /** El oro se retira al principio del tramo y los deja allí a los dos: nadie se queda solo ni en el suelo. */
    private void arrastrar(Circulo c, List<ServerPlayer> todos, ServerPlayer quemado) {
        turno = tramo() * 2;
        vueltas = 0;
        soltar(c);
        frente = Math.min(frente, TRAMOS[tramo()] - VENTAJA);
        secar(c, frente);
        espera = GRACIA;
        c.cerrar(ESCLUSAS[turno]);
        c.cerrar(ESCLUSAS[turno + 1]);
        c.tirada(c.obra().palancas.get(PALANCAS[turno / 2]), false);
        Tren.herir(c, quemado, DANO);
        for (ServerPlayer j : todos) {
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, j.position(), 0.6F);
            Vec3 p = inicio(c, Hermano.de(j));
            j.stopRiding();
            j.teleportTo(c.mundo(), p.x, p.y, p.z, 0, 0);
            Reglas.sonar(c, p, SoundEvents.LAVA_EXTINGUISH, 1.4F, 0.5F);
            Reglas.decir(j, "regla.avenida.otra");
        }
        preparar(c);
    }

    /** Lo que toca ahora: la faena de David y adónde se vuelve si uno se cae. */
    private void preparar(Circulo c) {
        for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.puntoEn(h, inicio(c, h), 0);
        if (turno % 2 == 1) c.dar(Hermano.CAMPANERO, new Faena(rueda(c), ALCANCE, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.avenida"), true, j -> girar(c, j)));
    }

    private void avisar(Circulo c) {
        preparar(c);
        decir(c);
    }

    private void decir(Circulo c) {
        String que = turno == ESCLUSAS.length ? "sal" : turno % 2 == 0 ? "tira" : "gira";
        for (ServerPlayer j : c.hermanos()) {
            boolean el = Hermano.de(j) == Hermano.SEPULTURERO;
            Reglas.decir(j, "regla.avenida." + que + (el || que.equals("sal") ? "" : ".otro"), Component.keybind("key.nueveabismos.especial"));
        }
    }

    private void girar(Circulo c, ServerPlayer j) {
        if (turno % 2 != 1) return;
        Reglas.sonar(c, j.position(), SoundEvents.CHAIN_PLACE, 1.4F, 0.5F + 0.12F * vueltas);
        if (++vueltas >= VUELTAS) abrir(c);
    }

    private void abrir(Circulo c) {
        c.abrir(ESCLUSAS[turno++]);
        vueltas = 0;
        soltar(c);
        avisar(c);
    }

    @Override
    public void palanca(Circulo c, BlockPos p) {
        if (!p.equals(pide(c))) return;
        c.tirada(p, true);
        abrir(c);
    }

    @Override public BlockPos pide(Circulo c) { return turno < ESCLUSAS.length && turno % 2 == 0 ? c.obra().palancas.get(PALANCAS[turno / 2]) : null; }

    /** Quita el oro desde esa fila en adelante. */
    private void secar(Circulo c, int desde) {
        puestas.removeIf(p -> {
            if (p.getZ() - s.z < desde) return false;
            c.bloque(p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
            return true;
        });
    }

    private static void soltar(Circulo c) { c.dar(Hermano.CAMPANERO, null); }

    @Override
    public void acabar(Circulo c) {
        secar(c, -1000);
        soltar(c);
    }

    @Override
    public Vec3 meta(Circulo c, Hermano h) {
        if (turno == ESCLUSAS.length) return meta;
        return h == Hermano.CAMPANERO && turno % 2 == 1 ? rueda(c) : inicio(c, h);
    }
}
