package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Boca;
import com.nueveabismos.entidad.Cebado;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Garganta;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java gargantas»: el jefe del tercer círculo, tres cabezas con una sola vida.
 * Fase 1: se ha tragado a un hermano. El de fuera hace que una cabeza muerda el suelo y se atranque; entonces se hincha dentro su arteria, y el otro la
 * corta. Con las tres cortadas lo echa y se traga al que quedaba. Fase 2: una muerde, otra vomita y otra llama a un hermano; al que llama no puede
 * hacerle nada, y el otro ha de atragantarla. Fase 3: queda una, enorme, que se come lo que le pongan delante: conviene que sea un Cebado a punto de reventar.
 */
final class BestiaTercero extends JefesPrimero.Pelea<Garganta> {
    static final String PRESENTACION = "tercero.gargantas";
    static final int GOLPES = 4, ABIERTAS = 170, ATRAGANTADA = 200;
    /** Partes de su vida: cada arteria, lo que hay que hacerle a la garganta que llama, el atragantón y lo que gana comiendo sano. */
    static final float ARTERIA = 0.045F, AHOGO = 0.03F, ATRAGANTON = 0.05F, SACIA = 0.03F;
    /** Dónde está cada arteria, desde el centro del corazón. */
    static final double[][] ARTERIAS = {{0, 13}, {-13, 2}, {13, 2}};
    static final double ALCANZA = 2.8, TRAGA = 2.7;
    private static final float[] CAMBIOS = {0.7F, 0.42F};
    private static final double[][] PUESTOS = {{0, 6.5, 13}, {-13, 7, 6}, {13, 7, 6}}, ANCLAS = {{0, 27, 33}, {-23, 25, 20}, {23, 25, 20}};
    private static final int CADA = 78, GOTA = 105, CRIA = 220, CRIAS = 2, LLAMADA = 240, TIRA = 34;
    private static final float TIRON = 0.07F, RADIO_CHARCO = 1.9F, RADIO_GOTA = 1.8F;

    /** Algo que cae o que ya ha caído: quema a quien lo pise. */
    private record Mancha(Vec3 p, float radio, int cae, int seca) {}

    private final List<Garganta> cabezas = new ArrayList<>();
    private final List<Mancha> manchas = new ArrayList<>();
    private int pausa = 20, turno, ataque = CADA, enEscena;

    BestiaTercero() { super(Garganta.class); }

    @Override protected boolean vale(Garganta g) { return !g.esCopia(); }
    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.17F; }

    private static Vec3 local(Circulo c, double x, double y, double z) { return c.en("lomo", x, y, z); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        List<Garganta> tres = List.copyOf(cabezas);
        c.cita(Cita.en(new Plato(c, "lomo", 0, 0).p(0, 0, 0), () -> EscenasBestia.entrada(c, tres), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        if (enEscena > 0) {
            // han fallado un botón y se vuelve a pelear
            enEscena = 0;
            c.recoger();
            for (Garganta g : cabezas) g.setNoAi(false);
        }
        if (cabezas.isEmpty()) {
            // las tres salen a la vez de la niebla: hasta que no están, no empieza nada
            List<Garganta> l = c.enemigos().stream().filter(e -> e instanceof Garganta).map(e -> (Garganta) e).toList();
            for (int i = 0; i < l.size(); i++) if (!sitio(c, l.get(i), i)) return false;
            if (l.size() < 3) return false;
            cabezas.addAll(l);
            for (int i = 1; i < 3; i++) l.get(i).copiar(l.get(0));
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c, todos);
        secar(c, todos);
        return super.tick(c, todos);
    }

    private static boolean sitio(Circulo c, Garganta g, int i) {
        double[] p = PUESTOS[i], a = ANCLAS[i];
        g.situar(local(c, p[0], p[1], p[2]), local(c, a[0], a[1], a[2]), local(c, 0, 0, 0).y);
        return true;
    }

    private List<Garganta> vivas() { return cabezas.stream().filter(Garganta::isAlive).toList(); }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        for (Garganta g : cabezas) if (g != jefe && g.isAlive() && g.accion() == Accion.RENDIDO) g.rehacerse(0);
        if (jefe.accion() == Accion.CAMBIAR) {
            cambiar(c, todos);
            return;
        }
        if (jefe.fase() == 3) devorar(c);
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            limpiar(c, todos);
            for (Garganta g : vivas()) g.abrir(20);
            for (ServerPlayer j : todos) if (reloj % 10 == 0) pista(j, "gargantas.abiertas");
            return;
        }
        switch (jefe.fase()) {
            case 1 -> separados(c, todos);
            case 2 -> juntos(c, todos);
            default -> una(c, todos);
        }
        if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    private void cambiar(Circulo c, List<ServerPlayer> todos) {
        if (jefe.tiempoAccion() <= 2) {
            limpiar(c, todos);
            for (Garganta g : vivas()) if (g != jefe) g.posar(Accion.TAMBALEO);
        }
        pausa = 40;
        ataque = 50;
        turno = 0;
        if (jefe.fase() == 3 && jefe.tiempoAccion() >= 26) devorar(c);
    }

    /** Se come a las otras dos y se queda con lo suyo. */
    private void devorar(Circulo c) {
        if (jefe.enorme()) return;
        for (Garganta g : cabezas) if (g != jefe && g.isAlive()) g.desvanecer();
        cabezas.removeIf(g -> g != jefe);
        jefe.crecer();
        jefe.situar(local(c, 0, 8, 13), local(c, 0, 28, 33), local(c, 0, 0, 0).y);
    }

    // --- Lo que ensucian ------------------------------------------------------------------------------------

    private void escupitajo(Circulo c, Vec3 p, float radio, int tarda, int dura) {
        Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, p, 0, radio, tarda);
        manchas.add(new Mancha(p, radio, reloj + tarda, reloj + tarda + dura));
    }

    private void secar(Circulo c, List<ServerPlayer> todos) {
        if (jefe == null) return;
        manchas.removeIf(m -> m.seca <= reloj);
        for (Mancha m : manchas) {
            if (reloj < m.cae) continue;
            boolean cae = reloj == m.cae;
            if (cae) {
                if (m.seca - m.cae > 4) Efecto.en(c.mundo(), Efecto.Clase.CHARCO, m.p, 0, m.radio, m.seca - m.cae);
                else Efecto.en(c.mundo(), Efecto.Clase.PISOTON, m.p, 0.6F);
                Reglas.sonar(c, m.p, SoundEvents.SLIME_SQUISH, 1.6F, 0.5F);
            }
            if (!cae && (reloj - m.cae) % 12 != 0) continue;
            for (ServerPlayer j : todos) if (!Caidos.caido(j) && !Combate.esquivando(j) && Math.abs(j.getY() - m.p.y) < 1.2 && j.position().subtract(m.p).horizontalDistance() < m.radio)
                j.hurt(j.damageSources().generic(), (cae ? 5 : 2.2F) * jefe.dificultad().dano);
        }
    }

    /** Va soltando mientras mueve la cabeza de lado a lado. */
    private void chorrear(Circulo c) {
        for (Garganta g : cabezas) {
            int t = g.tiempoAccion();
            if (g.accion() != Accion.ATAQUE_LARGO || t < Garganta.ARCADA || t > Garganta.FIN_ARCADA || t % 5 != 0 || g.getTarget() == null) continue;
            Vec3 a = g.getTarget().position(), v = a.subtract(g.position()).multiply(1, 0, 1).normalize(), lado = new Vec3(-v.z, 0, v.x);
            double k = (t - Garganta.ARCADA) / 5.0 - 3;
            Vec3 p = Reglas.Desprendimiento.claro(c, a.add(lado.scale(k * 1.9)).add(v.scale(c.azar().nextDouble() * 3 - 1.5)));
            escupitajo(c, p, RADIO_CHARCO, 17, 130);
            Vec3 b = g.position().add(0, 1, 0);
            for (double f = 0; f < 1; f += 0.12) {
                Vec3 q = b.lerp(p, f).add(0, Math.sin(f * Math.PI) * 1.4, 0);
                c.mundo().sendParticles(ParticleTypes.ITEM_SLIME, q.x, q.y, q.z, 3, 0.2, 0.2, 0.2, 0.02);
            }
        }
    }

    // --- 1. Uno dentro y otro fuera -----------------------------------------------------------------------------

    private UUID dentro;
    private Hermano toca = Hermano.CAMPANERO;
    private Garganta traga;
    private final int[] golpes = new int[3];
    private int hinchada = -1, gota, cria;

    private ServerPlayer preso(List<ServerPlayer> todos) { return dentro == null ? null : todos.stream().filter(j -> j.getUUID().equals(dentro)).findFirst().orElse(null); }
    static Vec3 arteria(Circulo c, int i) { return c.en("corazon", ARTERIAS[i][0], 0, ARTERIAS[i][1]); }
    boolean cortada(int i) { return golpes[i] >= GOLPES; }

    private void separados(Circulo c, List<ServerPlayer> todos) {
        chorrear(c);
        ServerPlayer preso = preso(todos);
        if (dentro != null && (preso == null || !Reglas.enPie(todos))) {
            // si cae uno, el otro tiene que poder llegar hasta él
            escupir(c, todos);
            pausa = 60;
            return;
        }
        if (!Reglas.enPie(todos)) return;
        if (preso == null) {
            tragarse(c, todos);
            return;
        }
        ServerPlayer fuera = otro(todos, dentro);
        // si algo lo ha sacado de allí, no se le puede pedir que corte
        if (preso.position().distanceTo(c.en("corazon", 0, 0, 0)) > 40) {
            escupir(c, todos);
            pausa = 60;
            return;
        }
        turnarse(c, fuera, i -> !cortada(i));
        arterias(c, preso);
        porDentro(c, preso);
        if (cortada(0) && cortada(1) && cortada(2)) {
            escupir(c, todos);
            toca = toca == Hermano.CAMPANERO ? Hermano.SEPULTURERO : Hermano.CAMPANERO;
            pausa = 130;
            for (Garganta g : cabezas) g.abrir(110);
        }
    }

    private void tragarse(Circulo c, List<ServerPlayer> todos) {
        if (traga == null) {
            if (--pausa > 0) return;
            ServerPlayer j = todos.stream().filter(x -> Hermano.de(x) == toca).findFirst().orElse(todos.get(0));
            traga = cabezas.get(turno++ % 3);
            if (!traga.ociosa()) traga = cabezas.stream().filter(Garganta::ociosa).findFirst().orElse(null);
            if (traga != null) traga.tragar(j);
            return;
        }
        if (traga.gastarTrago() && traga.getTarget() instanceof ServerPlayer j && !Caidos.caido(j)) meter(c, j);
        else if (traga.accion() == Accion.AGARRAR) return;
        traga = null;
    }

    private void meter(Circulo c, ServerPlayer j) {
        dentro = j.getUUID();
        for (int i = 0; i < 3; i++) golpes[i] = 0;
        hinchada = -1;
        gota = GOTA;
        cria = 60;
        ataque = 60;
        c.levantarCerca("corazon");
        Vec3 p = c.en("corazon", 0, 0.1, -4);
        j.teleportTo(c.mundo(), p.x, p.y, p.z, 0, 0);
        j.resetFallDistance();
        Combate.proteger(j, 30);
        j.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
        Reglas.sonar(c, p, SoundEvents.SLIME_BLOCK_FALL, 2, 0.4F);
        Reglas.sonar(c, p, SoundEvents.WARDEN_HEARTBEAT, 2, 0.6F);
    }

    /** Lo echa junto a su hermano, esté como esté. */
    private void escupir(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = preso(todos);
        boolean habia = dentro != null;
        ServerPlayer fuera = habia ? otro(todos, dentro) : null;
        dentro = null;
        traga = null;
        soltarArteria(c);
        for (EnemigoAbismo e : c.enemigos()) if (e instanceof Boca) e.discard();
        if (j == null) return;
        Vec3 p = Reglas.Desprendimiento.claro(c, fuera == null ? local(c, 0, 0, -6) : fuera.position().add(1.4, 0, 0));
        j.teleportTo(c.mundo(), p.x, p.y, p.z, 180, 0);
        j.resetFallDistance();
        Efecto.en(c.mundo(), Efecto.Clase.REVENTON, p, 2);
        Reglas.sonar(c, p, SoundEvents.PLAYER_BURP, 2.4F, 0.4F);
        if (!Caidos.caido(j)) Combate.proteger(j, 30);
    }

    /** Muerden por turnos, y de vez en cuando otra vomita o barre. */
    private void turnarse(Circulo c, ServerPlayer j, java.util.function.IntPredicate prefiere) {
        // con una por el suelo, las demás esperan un poco más
        boolean alguna = cabezas.stream().anyMatch(Garganta::caida);
        if (Caidos.caido(j) || alguna && reloj % 2 == 0 || --ataque > 0) return;
        List<Integer> libres = new ArrayList<>();
        for (int i = 0; i < 3; i++) if (cabezas.get(i).ociosa()) libres.add(i);
        if (libres.isEmpty() || cabezas.stream().anyMatch(Garganta::estaAtacando)) return;
        turno++;
        ataque = Math.round(CADA * jefe.dificultad().espera);
        List<Integer> mejores = libres.stream().filter(prefiere::test).toList();
        int i = (mejores.isEmpty() ? libres : mejores).get(turno % (mejores.isEmpty() ? libres : mejores).size());
        Garganta g = cabezas.get(i);
        if (turno % 4 == 3 || mejores.isEmpty()) g.vomitar(j);
        else if (turno % 6 == 5) g.barrer(j);
        else g.morder(j);
    }

    private void arterias(Circulo c, ServerPlayer preso) {
        if (hinchada >= 0) {
            Garganta suya = cabezas.get(hinchada);
            Vec3 p = arteria(c, hinchada);
            if (cortada(hinchada) || !suya.caida()) soltarArteria(c);
            else {
                if (preso.position().distanceTo(p) < ALCANZA + 1.5) suya.sujeta();
                if (reloj % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, p, golpes[hinchada] / (float) GOLPES, 2.2F, 12);
                if (reloj % 12 == 0) {
                    Reglas.sonar(c, p, SoundEvents.WARDEN_HEARTBEAT, 2, 1.2F);
                    c.mundo().sendParticles(ParticleTypes.CRIMSON_SPORE, p.x, p.y + 2, p.z, 30, 0.6, 2, 0.6, 0.02);
                }
            }
        }
        if (hinchada >= 0) return;
        for (int i = 0; i < 3; i++) if (cabezas.get(i).caida() && !cortada(i)) {
            int cual = i;
            hinchada = i;
            Vec3 p = arteria(c, i);
            Efecto.en(c.mundo(), Efecto.Clase.LUZ, p.add(0, 1.6, 0), 24);
            Reglas.sonar(c, p, SoundEvents.SLIME_SQUISH, 2, 0.4F);
            c.dar(Hermano.de(preso), new Faena(p, (float) ALCANZA, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.gargantas.arteria"), true, j -> cortar(c, cual, j)));
            return;
        }
    }

    private int ultimo;

    private void cortar(Circulo c, int i, ServerPlayer j) {
        if (hinchada != i || cortada(i) || Caidos.caido(j) || reloj - ultimo < 7) return;
        ultimo = reloj;
        golpes[i]++;
        Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
        Vec3 p = arteria(c, i);
        Efecto.en(c.mundo(), Efecto.Clase.SANGRE, p.add(0, 1.2, 0), 2);
        Reglas.sonar(c, p, SoundEvents.SLIME_BLOCK_BREAK, 2, 0.5F + golpes[i] * 0.1F);
        if (!cortada(i)) return;
        Efecto.en(c.mundo(), Efecto.Clase.REVENTON, p, 3.4F);
        Reglas.sonar(c, p, SoundEvents.RAVAGER_HURT, 2, 0.4F);
        soltarArteria(c);
        Garganta g = cabezas.get(i);
        doler(j, ARTERIA);
        Efecto.sobre(g, Efecto.Clase.REVENTON, 2.6F);
        g.abrir(110);
        g.playSound(SoundEvents.RAVAGER_DEATH, 2.4F, 0.5F);
    }

    /** Le duele a ella entera, no a la cabeza que toque. */
    private void doler(ServerPlayer j, float parte) {
        jefe.setHealth(jefe.getHealth() - jefe.getMaxHealth() * parte);
        jefe.setLastHurtByPlayer(j);
    }

    private void soltarArteria(Circulo c) {
        if (hinchada < 0) return;
        hinchada = -1;
        c.dar(Hermano.SEPULTURERO, null);
        c.dar(Hermano.CAMPANERO, null);
    }

    /** El corazón suda ácido, y algo se cría ahí. */
    private void porDentro(Circulo c, ServerPlayer j) {
        if (--gota <= 0) {
            gota = Math.round(GOTA * jefe.dificultad().espera);
            Vec3 p = j.position();
            double suelo = c.en("corazon", 0, 0, 0).y;
            escupitajo(c, new Vec3(p.x, suelo, p.z), RADIO_GOTA, 30, 40);
            double a = c.azar().nextDouble() * Math.PI * 2;
            escupitajo(c, new Vec3(p.x + Math.cos(a) * 3.4, suelo, p.z + Math.sin(a) * 3.4), RADIO_GOTA, 38, 40);
        }
        if (--cria > 0) return;
        cria = Math.round(CRIA * jefe.dificultad().espera);
        if (c.enemigos().stream().filter(e -> e instanceof Boca).count() >= CRIAS) return;
        double a = c.azar().nextDouble() * Math.PI * 2;
        Sitio s = new Sitio(c.en("corazon", Math.cos(a) * 9, 0, Math.sin(a) * 9));
        c.refuerzo(Registros.BOCA.get(), s.local(c));
        Reglas.sonar(c, s.p, SoundEvents.TURTLE_EGG_HATCH, 2, 0.6F);
    }

    private record Sitio(Vec3 p) {
        Vec3 local(Circulo c) { return p.subtract(Vec3.atLowerCornerOf(c.origen())); }
    }

    // --- 2. Cada una a lo suyo ---------------------------------------------------------------------------------

    private Garganta llama;
    private UUID llamado;

    private void juntos(Circulo c, List<ServerPlayer> todos) {
        chorrear(c);
        if (llama != null) {
            llamar(c, todos);
            return;
        }
        if (cabezas.stream().anyMatch(Garganta::abierta) || !Reglas.enPie(todos)) return;
        if (--pausa > 0) return;
        Garganta g = cabezas.get(turno % 3);
        if (!g.ociosa()) return;
        ServerPlayer j = todos.get(turno % 2);
        llama = g;
        llamado = j.getUUID();
        double[] p = PUESTOS[turno % 3];
        g.llamar(j, local(c, p[0] * 0.72, 0.5, p[2] * 0.72));
        Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 1, LLAMADA);
        ataque = 60;
    }

    private void llamar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = todos.stream().filter(x -> x.getUUID().equals(llamado)).findFirst().orElse(null);
        ServerPlayer libre = j == null ? null : otro(todos, llamado);
        int t = llama.tiempoAccion();
        if (llama.ahogo() >= AHOGO) {
            Garganta g = llama;
            callar(todos);
            for (Garganta x : cabezas) x.abrir(ABIERTAS);
            Efecto.sobre(g, Efecto.Clase.REVENTON, 3);
            Reglas.sonar(c, g.position(), SoundEvents.RAVAGER_DEATH, 2.4F, 0.4F);
            pausa = 50;
            turno++;
            return;
        }
        if (j == null || !Reglas.enPie(todos) || llama.accion() != Accion.CONJURAR || t > LLAMADA) {
            if (llama.accion() == Accion.CONJURAR) llama.posar(Accion.NINGUNA);
            callar(todos);
            pausa = 60;
            turno++;
            return;
        }
        if (t > TIRA && tirar(c, j, llama, t)) {
            morder(c, j, llama);
            llama.posar(Accion.NINGUNA);
            callar(todos);
            pausa = 60;
            turno++;
            return;
        }
        // las otras dos van a por quien puede hacerle daño
        if (--ataque > 0) return;
        ataque = Math.round(62 * jefe.dificultad().espera);
        int cual = turno % 3;
        Garganta muerde = cabezas.get((cual + 1) % 3), vomita = cabezas.get((cual + 2) % 3);
        boolean toca = t / 62 % 2 == 0;
        if (toca && muerde.ociosa()) muerde.morder(libre);
        else if (vomita.ociosa()) vomita.vomitar(libre);
    }

    /** Hacia la boca, salvo que se plante. Devuelve si ya ha llegado. */
    private boolean tirar(Circulo c, ServerPlayer j, Garganta g, int t) {
        Vec3 v = g.position().subtract(j.position()).multiply(1, 0, 1);
        double d = v.length();
        if (Caidos.caido(j)) return false;
        v = v.normalize();
        Vec3 p = j.position();
        if (t % 2 == 0) c.mundo().sendParticles(ParticleTypes.SCULK_SOUL, p.x + v.x, p.y + 1, p.z + v.z, 0, v.x, 0.05, v.z, 0.35);
        Movimiento m = Combate.movimiento(j);
        if (m == Movimiento.BLOQUEO || m == Movimiento.PARRY) return false;
        // de lejos tira más: no vale irse a la otra punta
        float f = TIRON * (float) Math.min(1.25, 0.6 + d / 24);
        Paquetes.enviar(j, new Paquetes.Empuje((float) v.x * f, (float) v.z * f));
        return d < TRAGA + (g.enorme() ? 0.8 : 0);
    }

    private void morder(Circulo c, ServerPlayer j, Garganta g) {
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().generic(), 9 * jefe.dificultad().dano);
        j.knockback(1.6, g.getX() - j.getX(), g.getZ() - j.getZ());
        j.hurtMarked = true;
        Reglas.sonar(c, g.position(), SoundEvents.EVOKER_FANGS_ATTACK, 2.4F, 0.5F);
        Efecto.sobre(g, Efecto.Clase.PISOTON, 1.6F);
    }

    private void callar(List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) if (j.getUUID().equals(llamado)) Efecto.sobre(j, Efecto.Clase.LLAMADO, 0, 0, 0);
        llama = null;
        llamado = null;
    }

    // --- 3. La que queda ---------------------------------------------------------------------------------------

    private Cebado cebado;
    private int hambre = 60, senalado;

    private void una(Circulo c, List<ServerPlayer> todos) {
        chorrear(c);
        if (cebado != null && !cebado.isAlive()) {
            cebado = null;
            hambre = 100;
        }
        if (cebado == null) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Cebado x && x.isAlive()) {
            cebado = x;
            x.mecha(130);
        }
        if (jefe.gastarMordisco()) comer(c, todos);
        if (!Reglas.enPie(todos) || jefe.caida()) return;
        ServerPlayer j = todos.get(senalado % 2);
        if (cebado == null && --hambre == 0) {
            Vec3 p = Reglas.Desprendimiento.claro(c, local(c, c.azar().nextInt(20) - 10, 0, -12));
            c.refuerzo(Registros.CEBADO.get(), new Sitio(p).local(c));
        }
        if (jefe.accion() == Accion.DISPUTAR) {
            int t = jefe.tiempoAccion();
            for (ServerPlayer x : todos) if (t > TIRA && tirar(c, x, jefe, t)) {
                morder(c, x, jefe);
                jefe.posar(Accion.NINGUNA);
                return;
            }
            if (jefe.ahogo() >= AHOGO) jefe.abrir(90);
            else if (t > 150 || cebado != null && cebado.hinchado()) jefe.posar(Accion.NINGUNA);
            return;
        }
        if (cebado != null) {
            cebado.atender(otro(todos, j.getUUID()));
            if (cebado.hinchado()) {
                // lo huele, y ya no espera
                if (jefe.ociosa()) jefe.morderGrande(j);
                return;
            }
            // que no la pille a medias cuando esté a punto
            if (cebado.getHealth() < cebado.getMaxHealth() * 0.3F && ataque < 30) ataque = 30;
        }
        if (--ataque > 0 || !jefe.ociosa()) return;
        ataque = Math.round(CADA * 0.8F * jefe.dificultad().espera);
        ServerPlayer x = todos.get(turno % 2);
        switch (turno++ % 5) {
            case 0, 3 -> jefe.morder(x);
            case 1 -> jefe.barrer(x);
            case 2 -> jefe.vomitar(x);
            default -> jefe.aspirar(x, local(c, 0, 0.5, 9));
        }
        if (turno % 5 == 0) senalado++;
    }

    /** Lo que hubiera donde ha cerrado la boca. */
    private void comer(Circulo c, List<ServerPlayer> todos) {
        Cebado x = cebado;
        senalado++;
        if (x == null || !x.isAlive() || x.position().subtract(jefe.position()).horizontalDistance() > 4.6) return;
        ServerPlayer j = todos.get(0);
        boolean maduro = x.hinchado();
        Efecto.sobre(jefe, Efecto.Clase.REVENTON, maduro ? 5 : 2);
        Reglas.sonar(c, jefe.position(), SoundEvents.GENERIC_EAT, 2.4F, 0.4F);
        if (!maduro) {
            x.discard();
            jefe.heal(jefe.getMaxHealth() * SACIA);
            Reglas.sonar(c, jefe.position(), SoundEvents.PLAYER_BURP, 2.4F, 0.3F);
            return;
        }
        x.vencer(j);
        Reglas.sonar(c, jefe.position(), SoundEvents.GENERIC_EXPLODE.value(), 2, 0.6F);
        Reglas.sonar(c, jefe.position(), SoundEvents.RAVAGER_DEATH, 2.4F, 0.35F);
        doler(j, ATRAGANTON);
        jefe.abrir(ATRAGANTADA);
        ataque = 40;
    }

    // --- Lo que se dice ------------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        String que = null;
        switch (jefe.fase()) {
            case 1 -> {
                if (traga != null) que = traga.getTarget() == j ? "traga" : null;
                else if (dentro == null) que = cabezas.stream().anyMatch(Garganta::abierta) ? "abiertas" : null;
                else if (j.getUUID().equals(dentro)) que = hinchada >= 0 ? "arteria" : "dentro";
                else que = hinchada >= 0 ? "clavada" : cabezas.stream().anyMatch(Garganta::caida) ? "abiertas" : "fuera";
            }
            case 2 -> que = cabezas.stream().anyMatch(Garganta::abierta) ? "abiertas" : llama == null ? null : j.getUUID().equals(llamado) ? "llama" : "llama.otro";
            default -> {
                if (jefe.abierta()) que = "abiertas";
                else if (jefe.accion() == Accion.DISPUTAR) que = "aspira";
                else if (cebado != null) que = (cebado.hinchado() ? "reviente" : "cebar") + (todos.get(senalado % 2) == j ? "" : ".otro");
            }
        }
        if (que != null) pista(j, "gargantas." + que);
    }

    // --- Que no quede nada ---------------------------------------------------------------------------------------

    private void limpiar(Circulo c, List<ServerPlayer> todos) {
        if (dentro != null) escupir(c, todos);
        soltarArteria(c);
        if (llama != null && llama.isAlive() && llama.accion() == Accion.CONJURAR) llama.posar(Accion.NINGUNA);
        callar(todos);
        traga = null;
        for (EnemigoAbismo e : c.enemigos()) if (e instanceof Boca || e instanceof Cebado) e.discard();
        cebado = null;
        hambre = 60;
        if (manchas.isEmpty()) return;
        manchas.clear();
        Efecto.en(c.mundo(), Efecto.Clase.CHARCO, local(c, 0, 0, 0), 0);
    }

    @Override
    protected void rendido(Circulo c, List<ServerPlayer> todos) {
        limpiar(c, todos);
        for (Garganta g : vivas()) if (g != jefe) g.desvanecer();
    }

    @Override
    public void acabar(Circulo c) {
        if (jefe != null) limpiar(c, c.hermanos());
        else soltarArteria(c);
    }

    @Override
    protected Escena escena(Circulo c, Garganta jefe) {
        enEscena = 1;
        return EscenasBestia.fin(c, jefe);
    }

    // para las pruebas
    UUID preso() { return dentro; }
    int hinchada() { return hinchada; }
    Garganta llamando() { return llama; }
    static List<Garganta> cabezas(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Garganta).map(e -> (Garganta) e).toList(); }
}
