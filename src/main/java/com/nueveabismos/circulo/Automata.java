package com.nueveabismos.circulo;

import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.escena.Escenas;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.juego.Hermano;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Juega cualquier círculo sin manos: lleva a cada hermano a donde le toca y hace lo que se le pide. Solo para las pruebas. */
public final class Automata {
    private final Circulo c;
    private final List<ServerPlayer> todos;
    private int reloj, pulsado = -9;
    /** Enemigos que han salido, y los más que ha habido a la vez. */
    public int enemigos, vivos;
    /** Lo que responden Daniel y David a cada pregunta. */
    public int deDaniel, deDavid;
    /** Se salta las escenas que ya se han visto. */
    public boolean salta = true;

    public Automata(Circulo c, List<ServerPlayer> todos) {
        this.c = c;
        this.todos = todos;
    }

    /** La sala en la que se pelea. */
    public static String campo(Circulo c) { return c.campo().id; }
    /** Cae una piedra ahí, ya mismo. */
    public static void piedra(Circulo c, Vec3 p) { Reglas.Desprendimiento.golpear(c, p); }

    /** Detrás de cada resto de la calle por la que se va en sigilo, del lado contrario al que miran. */
    public static List<Vec3> refugios(Circulo c) {
        Sala p = c.sala("plaza");
        List<Vec3> l = new java.util.ArrayList<>();
        for (int[] q : PuebloHundido.COBIJOS) if (q[0] > PuebloHundido.PLAZA) {
            int x = (int) Math.floor(PuebloHundido.calle(q[0]) + q[1] * 1.9);
            l.add(c.en("plaza", PuebloHundido.x(p, x) - p.x, 0, PuebloHundido.z(p, q[0] - 2) - p.z));
        }
        return l;
    }

    /** De dónde tira la Segadora para tumbar ese mástil, y lo que le queda a la base del que está cediendo. */
    public static BlockPos argolla(Circulo c, String cual) { return c.obra().puertas.get(cual).columna.argolla; }
    public static int cedeElMastil(Circulo c) { return c.palancaDeJava(Hermano.SEPULTURERO) == null ? 0 : c.palancaQueda(); }

    /** En la última pelea del sexto: qué brasero toca, dónde está cada uno, adónde hay que llevar el ánima, por dónde va, y a quién ha maldecido. */
    public static int brasero(Circulo c) { return c.mecanica(PapaSexto.class).elegido(); }
    public static BlockPos brasero(Circulo c, int i) { return c.obra().braseros.get(PapaSexto.BRASEROS[i]); }
    public static Vec3 alPie(Circulo c, int i) { return PapaSexto.pie(c, i); }
    public static Vec3 anima(Circulo c) { return c.mecanica(PapaSexto.class).anima(); }
    public static Hermano maldito(Circulo c) { return c.mecanica(PapaSexto.class).maldito(); }

    /** En la última pelea del séptimo: a quién ha retado, cuántos golpes le han respondido, cuántos escudos quedan en la fila, y si hacen de puente. */
    public static Hermano retado(Circulo c) { return c.mecanica(TomeSeptimo.class).retado(); }
    public static int toques(Circulo c) { return c.mecanica(TomeSeptimo.class).toques(); }
    public static int escudos(Circulo c) { return c.mecanica(TomeSeptimo.class).escudos(); }
    public static boolean tendido(Circulo c) { return c.mecanica(TomeSeptimo.class).tendido(); }

    /** En la última pelea del octavo: si la careta está floja, si aún hace lo de su cara, el sitio bueno y el falso de cada uno, y a quién acaba de oír. */
    public static boolean floja(Circulo c) { return c.mecanica(SierpeOctavo.class).floja(); }
    public static boolean actua(Circulo c) { return c.mecanica(SierpeOctavo.class).actua(); }
    public static Vec3 bueno(Circulo c, Hermano h) { return c.mecanica(SierpeOctavo.class).bueno(h); }
    public static Vec3 falso(Circulo c, Hermano h) { return c.mecanica(SierpeOctavo.class).falso(h); }

    /** En la última pelea del noveno: qué par de alas toca, qué lado bate, el nudo de un lado, las tres caras, la que calla y en qué están. */
    public static int par(Circulo c) { return c.mecanica(CaidoNoveno.class).par(); }
    public static int sopla(Circulo c) { return c.mecanica(CaidoNoveno.class).sopla(); }
    public static com.nueveabismos.entidad.Caido nudo(Circulo c, int lado) { return c.mecanica(CaidoNoveno.class).nudo(lado); }
    public static com.nueveabismos.entidad.Caido[] caras(Circulo c) { return c.mecanica(CaidoNoveno.class).caras(); }
    public static com.nueveabismos.entidad.Caido callada(Circulo c) { return c.mecanica(CaidoNoveno.class).callada(); }
    /** Al subirle por el cuerpo: si está puesto el camino, qué costilla toca, si hay paso, qué hay que tocar, dónde está, y si le está latiendo. */
    public static boolean subida(Circulo c) { return c.mecanica(CaidoNoveno.class).subida().puesta(); }
    public static int costilla(Circulo c) { return c.mecanica(CaidoNoveno.class).subida().piso(); }
    public static boolean paso(Circulo c) { return c.mecanica(CaidoNoveno.class).subida().abierta(); }
    public static BlockPos pasoQueToca(Circulo c) { return c.mecanica(CaidoNoveno.class).subida().toca(c); }
    public static Vec3 repisa(Circulo c, int k) { return Subida.costilla(c, k).add(0, 0, -2); }
    public static boolean late(Circulo c) { return c.mecanica(CaidoNoveno.class).late(); }
    public static String ronda(Circulo c) { return c.mecanica(CaidoNoveno.class).ronda().name(); }

    /** Alguien toca esa campana. */
    public static void campana(Circulo c, String cual) { c.campana(c.obra().campanas.get(cual)); }

    /** Para probar los saltos: si aún se están diciendo lo saltado, si lo siguiente hay que verlo, dónde es la cita, y lo que no se puede perder de la zona. */
    public static boolean oyendo(Circulo c) { return c.oyendo(); }
    public static Vec3 punto(Circulo c, ServerPlayer j) { return c.puntoDeControl(j); }
    public static boolean enHistoria(Circulo c) { return c.enHistoria(); }
    public static Vec3 cita(Circulo c) {
        Orden o = c.pendiente(Hermano.SEPULTURERO);
        return o == null || o.tipo() != Orden.Tipo.CITA || o.n() == Orden.APARTE ? null : Vec3.atBottomCenterOf(c.origen().offset(o.donde()));
    }
    public static List<String> frases(Circulo c, boolean charlas) { return c.frases(charlas); }
    public static List<String> escenas(Circulo c) { return c.escenas(); }

    /** Un tick de partida. */
    public void tick() {
        reloj++;
        if (Escenas.activa()) {
            escena();
            return;
        }
        pulsado = -9;
        if (c.peleando()) {
            vivos = Math.max(vivos, c.enemigos().size());
            if (reloj % 30 == 0) for (EnemigoAbismo e : List.copyOf(c.enemigos())) {
                enemigos++;
                e.discard();
            }
        } else for (ServerPlayer j : todos) obrar(j);
        c.tick();
    }

    private void escena() {
        int n = Escenas.marcha().numero();
        for (ServerPlayer j : todos) {
            Escenas.latido(j);
            if (n != pulsado) Escenas.votar(j, n, Hermano.de(j) == Hermano.SEPULTURERO ? deDaniel : deDavid);
            if (n != pulsado && Escenas.activa() && (salta || !Escenas.marcha().cuadro(Hermano.de(j)).teclas().isEmpty())) Escenas.pulsar(j, n, boton(j), true);
        }
        pulsado = n;
        Escenas.tick();
    }

    /** El que se le pide; mientras solo mira, el de saltar. */
    private static Boton boton(ServerPlayer j) {
        for (var k : Escenas.marcha().cuadro(Hermano.de(j)).teclas()) if (k.tuyo()) return k.boton();
        return Boton.ACCION;
    }

    private void obrar(ServerPlayer j) {
        Orden o = c.pendiente(Hermano.de(j));
        if (o == null) return;
        switch (o.tipo()) {
            case LLEGAR -> llevar(j, o.donde() != null ? o.donde() : BlockPos.of(o.sala().claros.getLong(o.sala().claros.size() / 2)));
            case TAREA -> {
                llevar(j, o.donde());
                var f = c.faena(Hermano.de(j));
                if (f != null && f.alcanza(j)) f.alPulsar().accept(j);
            }
            case PISAR -> { if (o.claves().size() == 1 || Hermano.de(j) == Hermano.SEPULTURERO) llevar(j, c.obra().losas.get(o.claves().get(0))); else llevar(j, c.obra().losas.get(o.claves().get(1))); }
            case TOCAR -> {
                BlockPos p = c.obra().campanas.get(o.nombre());
                if (Hermano.de(j) == Hermano.CAMPANERO) {
                    llevar(j, p.below());
                    c.campana(p);
                } else if (o.claves().get(0) != null) llevar(j, c.obra().losas.get(o.claves().get(0)));
            }
            case PRENDER -> {
                if (Hermano.de(j) != Hermano.CAMPANERO) return;
                BlockPos p = c.obra().braseros.get(o.nombre());
                c.flecha(p != null ? p : BlockPos.of(c.obra().puertas.get(o.nombre()).celdas.getLong(0)));
            }
            case TIRAR -> { if (Hermano.de(j) == Hermano.SEPULTURERO) c.palanca(c.obra().palancas.get(o.nombre())); }
            case DERRIBAR -> {
                Puerta p = c.obra().puertas.get(o.nombre());
                if (Hermano.de(j) == Hermano.CAMPANERO) {
                    llevar(j, p.columna != null ? p.columna.base.offset(-p.columna.dx * 3, 0, -p.columna.dz * 3) : BlockPos.of(p.celdas.getLong(0)).north(2));
                    c.mazazo(p.columna != null ? p.columna.base : BlockPos.of(p.celdas.getLong(0)));
                } else if (p.columna != null && p.columna.argolla != null) c.palanca(p.columna.argolla);
            }
            case CITA -> {
                if (o.n() != Orden.APARTE) llevar(j, o.donde());
                Escenas.pulsar(j, PaquetesEscena.Pulsa.CITA, Boton.ACCION, true);
            }
            case JAVA -> {
                var arma = c.armaDeJava(Hermano.de(j));
                if (arma != null) empunar(j, arma);
                Vec3 m = c.metaDeJava(Hermano.de(j));
                BlockPos tira = c.palancaDeJava(Hermano.de(j));
                BlockPos toca = c.campanaDeJava(Hermano.de(j));
                if (toca != null && Hermano.de(j) == Hermano.CAMPANERO) c.campana(toca);
                if (tira != null && Hermano.de(j) == Hermano.SEPULTURERO) c.palanca(tira);
                c.imitarDeJava(j);
                if (reloj % 30 == 0) for (EnemigoAbismo e : List.copyOf(c.enemigosDeJava(Hermano.de(j)))) {
                    enemigos++;
                    e.discard();
                }
                if (m != null) {
                    j.moveTo(m.x, m.y, m.z, 0, 0);
                    j.setOnGround(true);
                }
                var f = c.faena(Hermano.de(j));
                if (f != null && f.alcanza(j)) f.alPulsar().accept(j);
            }
            case SALIDA -> llevar(j, o.donde());
            default -> { }
        }
    }

    private static void empunar(ServerPlayer j, com.nueveabismos.combate.Arma a) {
        if (com.nueveabismos.combate.Arma.de(j) != a) j.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, a.objeto().getDefaultInstance());
    }

    private void llevar(ServerPlayer j, BlockPos p) {
        Vec3 v = Vec3.atBottomCenterOf(c.origen().offset(p));
        j.moveTo(v.x, v.y, v.z, 0, 0);
    }
}
