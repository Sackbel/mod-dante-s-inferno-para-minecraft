package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «java bastidor cada», en una pelea: se levanta un decorado con un foco delante. Al hermano que se planta en la luz lo quieren todos; el otro le da un golpe
 * fuerte al decorado y se lo echa encima a ellos. Quien siga debajo, también se lo lleva. Si nadie lo tira, se retira y se crecen.
 */
public final class Bastidor implements Ganchos.Accion {
    public static final int PRIMERA = 130, DURA = 380, CRUJE = 16, CAE = 9;
    /** Lo que alcanza al caer: de largo, a cada lado; y dónde está el foco. */
    public static final double LARGO = 4.9, MEDIO = 2.4, FOCO = 2.9;
    private static final int SUBE = 16, TENDIDO = 24;
    private static final double MANO = 3.1;
    private static final float RADIO = 1.9F, DANO = 28, AGUANTE = 36, DANO_SUYO = 6;

    private int cada, reloj, proximo = PRIMERA, vida, golpe;
    /** Tick en que se rompió, o -1. */
    private int roto = -1;
    private Vec3 pie, hacia;
    private float giro;
    private ServerPlayer cebo, quien;
    private final List<Display.BlockDisplay> piezas = new ArrayList<>();

    @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

    // --- Para las pruebas
    public Vec3 pie() { return pie; }
    public Vec3 foco() { return pie.add(hacia.scale(FOCO)); }
    public ServerPlayer cebo() { return cebo; }
    public boolean cediendo() { return roto >= 0; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        if (pie == null) {
            if (reloj < proximo) return false;
            // sin los dos en pie, sin enemigos o sin sitio, no sale
            if (!Reglas.enPie(todos) || c.enemigos().stream().noneMatch(EnemigoAbismo::isAlive) || !elegir(c, todos)) {
                proximo = reloj + 40;
                return false;
            }
            levantar(c);
        }
        vida++;
        if (roto >= 0) {
            ceder(c, todos);
            return false;
        }
        Vec3 f = foco();
        cebo = todos.stream().filter(j -> !Caidos.caido(j) && j.position().subtract(f).horizontalDistance() <= RADIO && Math.abs(j.getY() - f.y) < 2)
                .min(Comparator.comparingDouble(j -> j.distanceToSqr(f))).orElse(null);
        // también a los que van saliendo; con otro hermano en pie que lo tire
        for (EnemigoAbismo e : c.enemigos()) e.atender(cebo != null && Reglas.enPie(todos) ? cebo : null);
        if (vida % 4 == 1) for (ServerPlayer j : todos)
            Paquetes.enviar(j, new Efecto(Efecto.Clase.FOCO, Hermano.de(j) == Hermano.SEPULTURERO ? 1 : 2, (float) f.x, (float) f.y + 0.1F, (float) f.z, cebo != null ? 1 : 0, RADIO, 8));
        if (vida % 20 == 0) for (ServerPlayer j : todos) Reglas.decir(j, cebo == null ? "regla.bastidor" : j == cebo ? "regla.bastidor.cebo" : "regla.bastidor.tira");
        float sube = Math.min(1, vida / (float) SUBE);
        inclinar(-86 * (1 - sube) * (1 - sube));
        if (vida > SUBE) for (ServerPlayer j : todos) if (j != cebo && leDa(j)) {
            romper(c, j);
            return false;
        }
        if (vida > DURA) retirar(c, todos);
        return false;
    }

    /** Un golpe fuerte a mano, en el tick en que acierta, desde donde no le caerá encima. */
    private boolean leDa(ServerPlayer j) {
        Movimiento m = Combate.movimiento(j);
        Vec3 d = j.position().subtract(pie);
        boolean cerca = !Caidos.caido(j) && d.horizontalDistance() <= MANO && Math.abs(d.y) < 2.5 && d.dot(hacia) < 0.6;
        if (!cerca || !m.esAtaque() || !m.esFuerte()) {
            if (j == quien) quien = null;
            return false;
        }
        if (j != quien) {
            quien = j;
            golpe = 0;
        }
        return ++golpe >= m.golpe;
    }

    private void romper(Circulo c, ServerPlayer j) {
        quien = j;
        roto = 0;
        Vec3 medio = pie.add(hacia.scale(LARGO / 2));
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, medio, 0, (float) LARGO / 2, CRUJE + CAE);
        Efecto.en(c.mundo(), Efecto.Clase.CHOQUE, pie.add(0, 1.2, 0), giro, 1.4F, 0);
        Reglas.sonar(c, pie, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.8F);
        for (ServerPlayer o : c.hermanos()) if (debajo(o.position())) Reglas.decir(o, "regla.bastidor.fuera");
    }

    /** Cruje, se vence y cae; un rato después se hace polvo. */
    private void ceder(Circulo c, List<ServerPlayer> todos) {
        roto++;
        if (roto <= CRUJE) {
            inclinar((float) Math.sin(roto * 1.9) * 2.5F + roto * 0.4F);
            if (roto % 6 == 2) Reglas.sonar(c, pie, SoundEvents.WOOD_HIT, 1.6F, 0.4F);
            return;
        }
        float k = Math.min(1, (roto - CRUJE) / (float) CAE);
        inclinar(6 + 82 * k * k);
        if (roto == CRUJE + CAE) aplastar(c, todos);
        if (roto < CRUJE + CAE + TENDIDO) return;
        for (int i = 1; i <= 2; i++) Efecto.en(c.mundo(), Efecto.Clase.TIERRA, pie.add(hacia.scale(LARGO * i / 3)), 1.6F);
        quitar(c);
    }

    private boolean debajo(Vec3 p) {
        Vec3 d = p.subtract(pie);
        double largo = d.x * hacia.x + d.z * hacia.z, lado = Math.abs(d.x * hacia.z - d.z * hacia.x);
        return largo > 0.1 && largo < LARGO && lado < MEDIO && Math.abs(d.y) < 2.5;
    }

    private void aplastar(Circulo c, List<ServerPlayer> todos) {
        Vec3 medio = pie.add(hacia.scale(LARGO / 2));
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, medio, 2);
        Reglas.sonar(c, medio, SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 0.7F);
        Reglas.sonar(c, medio, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6F, 0.5F);
        int n = 0;
        ServerPlayer j = quien != null && !quien.isRemoved() ? quien : todos.get(0);
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e.isAlive() && !e.surgiendo() && debajo(e.position())) {
            n++;
            Combate.golpeDevuelto(j, e, DANO, AGUANTE);
            if (e.isAlive()) e.derribar();
        }
        for (ServerPlayer o : todos) {
            if (debajo(o.position()) && !Caidos.caido(o) && !Combate.esquivando(o)) o.hurt(o.damageSources().generic(), DANO_SUYO * c.progreso().dificultad().dano);
            Reglas.decir(o, n > 0 ? "regla.bastidor.bien" : "regla.bastidor.nadie");
        }
        c.enemigos().forEach(e -> e.atender(null));
    }

    private void retirar(Circulo c, List<ServerPlayer> todos) {
        Reglas.sonar(c, pie, SoundEvents.PISTON_CONTRACT, 1.6F, 0.5F);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, pie, 1.6F);
        for (EnemigoAbismo e : c.enemigos()) if (e.isAlive()) e.azuzar();
        for (ServerPlayer o : todos) Reglas.decir(o, "regla.bastidor.mal");
        quitar(c);
    }

    // --- El decorado ------------------------------------------------------------------------------

    /** Un sitio con suelo despejado por delante y por detrás, a unos pasos de los dos. */
    private boolean elegir(Circulo c, List<ServerPlayer> todos) {
        Vec3 desde = todos.get(0).position().lerp(todos.get(1).position(), 0.5);
        var claros = c.campo().claros;
        double cuanto = Double.MAX_VALUE;
        Vec3 mejor = null, rumbo = null;
        for (long l : claros) {
            BlockPos p = BlockPos.of(l);
            Vec3 q = Vec3.atBottomCenterOf(p.offset(c.origen()));
            double mal = Math.abs(q.distanceTo(desde) - 6) + c.azar().nextDouble() * 3;
            // mejor donde lo vean salir
            for (ServerPlayer j : todos) if (q.subtract(j.position()).normalize().dot(Vec3.directionFromRotation(0, j.getYRot())) < 0.6) mal += 4;
            if (mal >= cuanto) continue;
            int d = c.azar().nextInt(4), dx = d == 0 ? 1 : d == 1 ? -1 : 0, dz = d == 2 ? 1 : d == 3 ? -1 : 0;
            boolean libre = true;
            for (int k = -2; k <= 5 && libre; k++) for (int a = -2; a <= 2 && libre; a++) libre = claros.contains(p.offset(dx * k + dz * a, 0, dz * k + dx * a).asLong());
            if (!libre) continue;
            cuanto = mal;
            mejor = q;
            rumbo = new Vec3(dx, 0, dz);
        }
        if (mejor == null) return false;
        pie = mejor;
        hacia = rumbo;
        giro = (float) Math.toDegrees(Math.atan2(-hacia.x, hacia.z));
        return true;
    }

    /** Una casa pintada en una lona, con su bastidor. Todas las piezas giran sobre el pie: así cae entera. */
    private void levantar(Circulo c) {
        vida = 0;
        roto = -1;
        quien = null;
        BlockState palo = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
        pieza(c, Registros.LONA.get().defaultBlockState(), 0, 0.1, 0, 4.2F, 3.4F, 0.1F);
        for (int l = -1; l <= 1; l += 2) pieza(c, palo, l * 2.15, 0, 0, 0.2F, 3.7F, 0.2F);
        pieza(c, palo, 0, 3.5, 0, 4.5F, 0.2F, 0.2F);
        pieza(c, palo, 0, 1.7, -0.12, 4.2F, 0.16F, 0.12F);
        // la casa, por delante
        pieza(c, Blocks.TERRACOTTA.defaultBlockState(), 0, 0.2, 0.08, 3, 2.1F, 0.08F);
        pieza(c, Blocks.RED_TERRACOTTA.defaultBlockState(), 0, 2.3, 0.1, 3.5F, 0.45F, 0.1F);
        pieza(c, Blocks.RED_TERRACOTTA.defaultBlockState(), 0, 2.75, 0.1, 2.3F, 0.45F, 0.1F);
        pieza(c, Blocks.DARK_OAK_PLANKS.defaultBlockState(), 0, 0.2, 0.14, 0.8F, 1.4F, 0.08F);
        for (int l = -1; l <= 1; l += 2) pieza(c, Blocks.OCHRE_FROGLIGHT.defaultBlockState(), l * 1, 1.1, 0.14, 0.5F, 0.6F, 0.08F);
        inclinar(-86);
        Efecto.en(c.mundo(), Efecto.Clase.LUZ, foco().add(0, 2, 0), 24);
        Efecto.en(c.mundo(), Efecto.Clase.TIERRA, pie, 1.6F);
        Reglas.sonar(c, pie, SoundEvents.PISTON_EXTEND, 1.8F, 0.5F);
        Reglas.sonar(c, pie, SoundEvents.CHAIN_PLACE, 1.8F, 0.6F);
    }

    private void pieza(Circulo c, BlockState que, double lado, double alto, double delante, float ancho, float largo, float fondo) {
        piezas.add(Gentio.figura(c, que, pie, new Vec3(lado, alto, delante), ancho, largo, fondo, 2));
    }

    private void inclinar(float grados) {
        for (Display.BlockDisplay d : piezas) {
            d.setXRot(grados);
            d.setYRot(giro);
        }
    }

    private void quitar(Circulo c) {
        if (pie != null) c.enemigos().forEach(e -> e.atender(null));
        pie = null;
        cebo = quien = null;
        roto = -1;
        proximo = reloj + cada;
        piezas.forEach(Display.BlockDisplay::discard);
        piezas.clear();
    }

    @Override public void acabar(Circulo c) { quitar(c); }
}
