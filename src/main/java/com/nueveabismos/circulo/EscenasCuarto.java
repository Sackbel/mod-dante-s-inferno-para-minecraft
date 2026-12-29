package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasPrimero.DOS;
import static com.nueveabismos.circulo.EscenasPrimero.los;
import static com.nueveabismos.circulo.EscenasPrimero.motas;
import static com.nueveabismos.circulo.EscenasPrimero.negro;
import static com.nueveabismos.circulo.EscenasPrimero.sonarle;
import static com.nueveabismos.circulo.EscenasPrimero.sonarles;
import static com.nueveabismos.circulo.EscenasPrimero.texto;
import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;

import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tuerto;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Memoria;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Duda;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Paso.Opcion;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del cuarto círculo; los textos, en {@code cuarto/textos.txt}. */
final class EscenasCuarto {
    static final String EMPENO = "cuarto.empeno", VOZ = "voz", NADAR = "nadar", PADRE = "padre", GIL = "cuarto.gil", PAGAR = "pagar", QUITAR = "quitar",
            MONEDA = "cuarto.moneda", CONSERVADA = "conservada", GASTADA = "gastada", PRECIO = "cuarto.precio";
    /** Lo que pide Gil, entre los dos, y los que lleva encima. */
    static final int RESCATE = 300, DOCE = 12;
    private static final String COBRADO = "cuarto.deuda";

    private EscenasCuarto() {}

    static void apuntar() {
        Ganchos.escena("cuarto.llegada", EscenasCuarto::llegada);
        Ganchos.escena("cuarto.aduanero", EscenasCuarto::aduanero);
        Ganchos.escena("cuarto.puja", EscenasCuarto::puja);
        Ganchos.escena("cuarto.yunque", EscenasCuarto::yunque);
        Ganchos.escena(EMPENO, EscenasCuarto::empeno);
        Ganchos.escena(GIL, EscenasCuarto::trato);
        Ganchos.escena("cuarto.silbido", EscenasCuarto::silbido);
        Ganchos.escena("cuarto.muneca", EscenasCuarto::muneca);
        Ganchos.escena(PRECIO, EscenasCuarto::precio);
        Ganchos.escena(CierreCuarto.ID, c -> new CierreCuarto(c).escena());
        // «java deuda»: se cobra lo acordado, una sola vez aunque haya que volver a este punto
        Ganchos.accion("deuda", () -> EscenasSegundo.deUnaVez((c, d) -> {
            if (c.progreso().vista(COBRADO)) return;
            boolean paga = c.progreso().es(GIL, PAGAR), alcanza = alcanza(c);
            if (paga && alcanza) cobrar(c.hermanos());
            c.progreso().oir(COBRADO);
            c.progreso().anotar(Map.of(MONEDA, paga && !alcanza ? GASTADA : CONSERVADA), 0, null);
        }));
    }

    private static boolean alcanza(Circulo c) { return c.hermanos().stream().mapToInt(Almas::de).sum() >= RESCATE; }

    /** A medias; lo que no tenga uno lo pone el otro. */
    private static void cobrar(List<ServerPlayer> todos) {
        int falta = RESCATE;
        for (int vuelta = 0; vuelta < 2; vuelta++) for (ServerPlayer j : todos) {
            int pone = Math.min(falta, Math.min(Almas.de(j), vuelta == 0 ? RESCATE / 2 : RESCATE));
            if (pone > 0) Almas.dar(j, -pone);
            falta -= pone;
        }
    }

    // --- Ayudas ------------------------------------------------------------------------------------------

    /** Un enemigo que esta vez solo hace su papel. */
    static <T extends EnemigoAbismo> T actor(Circulo c, Marcha m, EntityType<T> tipo, Vec3 p, float giro) {
        T e = c.utileria(tipo.create(m.mundo));
        e.setNoAi(true);
        e.setInvulnerable(true);
        e.setSilent(true);
        e.moveTo(p.x, p.y, p.z, giro, 0);
        e.setYBodyRot(giro);
        e.setYHeadRot(giro);
        m.mundo.addFreshEntity(e);
        return e;
    }

    /** Un bloque de atrezo de ese tamaño, apoyado y centrado en ese punto. */
    static Display cosa(Circulo c, Marcha m, Vec3 p, BlockState s, float ancho, float alto, float hondo) {
        return c.utileria(Atrezo.bloque(m.mundo, p, s, new Vector3f(-ancho / 2, 0, -hondo / 2), new Vector3f(ancho, alto, hondo)));
    }

    static Display cosa(Circulo c, Marcha m, Vec3 p, Block b, float ancho, float alto, float hondo) { return cosa(c, m, p, b.defaultBlockState(), ancho, alto, hondo); }

    /** Un mostrador de lado a lado, con su balanza y sus papeles. */
    private static void mostrador(Circulo c, Marcha m, Plato s, double z) {
        for (int i = -1; i <= 1; i++) cosa(c, m, s.p(i * 1.2, 0, z), Registros.ORONEGRO.get(), 1.2F, 0.95F, 0.8F);
        cosa(c, m, s.p(0, 0.95, z), Blocks.GOLD_BLOCK, 3.8F, 0.08F, 0.95F);
        cosa(c, m, s.p(1.45, 1.03, z), Registros.BALANZA.get(), 0.7F, 0.7F, 0.7F);
        cosa(c, m, s.p(-1.45, 1.03, z), Registros.PAPELES.get(), 0.7F, 0.7F, 0.7F);
    }

    private static void monedas(Marcha m, float tono) {
        sonarles(m, SoundEvents.CHAIN_FALL, 1, tono);
        sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, tono + 0.3F);
    }

    static Predicate<Memoria> ines(String que) { return d -> d.es(EscenasTercero.INES, que); }

    // --- 1. El muelle ------------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "muelle", 0, -14);
        Plano ciudad = s.entre(0.6, 2, -5.4, 0, 3, 8, 0.3, 4.4, -6.4, 0, 6, 20), dos = s.entre(0.5, 2, 4.4, 0, 1.3, 0, 0.2, 1.9, 3.7, 0, 1.3, 0), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0),
                cola = s.entre(1.6, 2.4, 1, 7, 1, 10, 1, 2.8, 2, 7, 1, 14);
        Predicate<Memoria> nina = ines(EscenasTercero.NINA), nueve = ines(EscenasTercero.NUEVE), partidos = ines(Paso.DESACUERDO);
        return Escena.de("cuarto.llegada",
                negro(44).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                    sonarles(m, SoundEvents.BOAT_PADDLE_WATER, 1.2F, 0.5F);
                }).al(16, m -> sonarles(m, SoundEvents.BOAT_PADDLE_WATER, 1.2F, 0.45F)).al(34, m -> {
                    // atraca la barca
                    sonarles(m, SoundEvents.WOOD_FALL, 1.6F, 0.5F);
                    monedas(m, 0.6F);
                }),
                Paso.toma(76).negro(30, 0).con(Vista.de(ciudad)).al(40, m -> sonarles(m, SoundEvents.BELL_BLOCK, 0.4F, 1.6F)),
                toma(aDaniel, 8, "muelle.1.daniel"),
                toma(dos, 12, "muelle.2.urraca"),
                toma(aDavid, 10, "muelle.3.david"),
                toma(ciudad, 14, "muelle.4.urraca"),
                toma(aDaniel, 8, "muelle.5.daniel"),
                toma(dos, 14, "muelle.6.urraca"),
                // con quién bajan, y con quién no
                toma(dos, 6, "muelle.7.ines").cuando(nina),
                toma(aDaniel, 14, "muelle.8.daniel").cuando(nina),
                toma(aDaniel, 10, "muelle.9.daniel").cuando(nueve),
                toma(aDavid, 20, "muelle.10.david").cuando(nueve),
                toma(dos, 10, "muelle.11.ines").cuando(partidos),
                toma(aDavid, 14, "muelle.12.david").cuando(partidos),
                toma(cola, 14, "muelle.13.david", "muelle.14.daniel").negro(0, 12));
    }

    // --- 2. Algo que declarar -------------------------------------------------------------------------------

    private static Escena aduanero(Circulo c) {
        Plato s = new Plato(c, "aduana", 0, -14);
        Vec3 el = s.p(0, 0, 2.9);
        Plano todos = s.entre(0.5, 2.8, -5.2, 0, 1.5, 1.6, 0.2, 2.6, -4.4, 0, 1.55, 1.6), aEl = s.entre(0.2, 1.7, -1.1, 0, 1.85, 2.9, 0.1, 1.7, -0.6, 0, 1.9, 2.9), aDaniel = s.fijo(0.3, 1.6, 0.7, -1.1, 1.45, -1.3), aDavid = s.fijo(-0.3, 1.7, 0.7, 1.1, 1.6, -1.3),
                dos = s.fijo(0, 2, 1.2, 0, 1.45, -1.3), manos = s.entre(-0.4, 1.9, 0.6, 0, 1.2, 2, -0.2, 1.8, 0.8, 0, 1.2, 2);
        boolean farol = c.progreso().es(EscenasTercero.INES, EscenasTercero.NINA) || c.progreso().es(EscenasTercero.INES, Paso.DESACUERDO);
        EnemigoAbismo[] v = new EnemigoAbismo[1];
        List<Paso> l = new ArrayList<>();
        l.add(toma(todos, 12, "aduana.1.aduanero").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, -1.3, 0, 2.9);
            s.colocar(m, CAMPANERO, 1.1, -1.3, 0, 2.9);
            v[0] = actor(c, m, Registros.ESCRIBANO.get(), el, 180);
            mostrador(c, m, s, 1.9);
            sonarles(m, SoundEvents.NOTE_BLOCK_BELL.value(), 1, 1.2F);
        }));
        l.add(toma(aDavid, 6, "aduana.2.david"));
        l.add(toma(dos, 10, "aduana.3.urraca"));
        if (farol) {
            l.add(toma(aEl, 8, "aduana.4.aduanero"));
            l.add(toma(aDaniel, 4, "aduana.5.daniel"));
            l.add(toma(aEl, 12, "aduana.6.aduanero"));
        }
        // a uno lo apunta sin preguntarle
        l.add(sella(toma(manos, 26, "aduana.7.aduanero"), Lectura.ticks("aduana.7.aduanero") + 8));
        l.add(toma(aDaniel, 6, "aduana.8.daniel"));
        l.add(toma(aEl, 8, "aduana.9.aduanero"));
        l.add(toma(aDavid, 16, "aduana.10.david").alEmpezar(m -> s.colocar(m, CAMPANERO, 1.1, -1.3, -1.1, -1)));
        l.add(toma(aEl, 10, "aduana.11.aduanero").alEmpezar(m -> {
            s.colocar(m, CAMPANERO, 1.1, -1.3, 0, 2.9);
            sonarles(m, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.7F);
        }));
        l.add(toma(aDavid, 6, "aduana.12.david"));
        l.add(toma(aEl, 14, "aduana.13.aduanero"));
        // y el que tiene prisa ahora es el otro
        l.add(toma(aDaniel, 4, "aduana.14.daniel"));
        l.add(toma(dos, 14, "aduana.15.david").alEmpezar(m -> s.colocar(m, CAMPANERO, 1.1, -1.3, -1.1, -1)));
        l.add(toma(todos, 22, "aduana.16.aduanero").negro(0, 10).alEmpezar(m -> sonarles(m, SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, 0.6F)));
        return new Escena("cuarto.aduanero", l);
    }

    private static Paso sella(Paso p, int cuando) {
        return p.al(cuando, m -> {
            sonarles(m, SoundEvents.ANVIL_PLACE, 0.6F, 1.4F);
            sonarles(m, SoundEvents.BOOK_PUT, 1.6F, 0.6F);
        });
    }

    // --- 3. Dos lotes ----------------------------------------------------------------------------------------

    private static Escena puja(Circulo c) {
        Plato s = new Plato(c, "subasta", 0, 0);
        // la tarima levanta uno
        Vec3 arriba = s.p(-0.9, 1, 0), otro = s.p(0.9, 1, 0), frente = s.p(0, 1, 9);
        Plano martillo = s.entre(4, 3, 7, -2, 15, -6, 3.4, 2.8, 6, -2, 15.5, -7), desdeArriba = s.entre(-1, 13, -9, 0, 1, 0, -0.6, 10, -7, 0, 1.4, 0), aDaniel = s.fijo(0.6, 2.6, 1.9, -0.9, 2.45, 0), aDavidAbajo = s.fijo(0.2, 1.9, -1.9, 1.4, 1.5, -4.4),
                aDavid = s.fijo(0.2, 2.7, 2.1, 0.9, 2.6, 0), dos = s.entre(0.3, 2.8, 3.8, 0, 2.3, 0, 0.1, 2.7, 3.2, 0, 2.35, 0), postores = s.entre(2, 3.6, 2, 15, 3, 6, 2, 3.8, 1, 14, 3, 10);
        return Escena.de("cuarto.puja",
                toma(martillo, 10, "puja.1.martillo").negro(12, 0).alEmpezar(m -> {
                    m.colocar(SEPULTURERO, arriba, s.p(-0.9, 1, 9));
                    s.colocar(m, CAMPANERO, 1.4, -4.4, 0, 0);
                    mazazo(m);
                }),
                toma(aDaniel, 10, "puja.2.daniel"),
                toma(desdeArriba, 10, "puja.3.martillo"),
                toma(aDaniel, 4, "puja.4.daniel"),
                // el de la campana no se ha reído
                Paso.toma(34).con(Vista.de(aDavidAbajo)),
                toma(postores, 10, "puja.5.martillo").alEmpezar(m -> alzan(m)).al(24, m -> alzan(m)).al(46, m -> alzan(m)),
                toma(aDavidAbajo, 8, "puja.6.david"),
                toma(martillo, 4, "puja.7.martillo"),
                toma(aDavidAbajo, 8, "puja.8.david"),
                toma(martillo, 6, "puja.9.martillo"),
                toma(aDavid, 18, "puja.10.david").alEmpezar(m -> {
                    m.colocar(CAMPANERO, otro, s.p(0.9, 1, 9));
                    sonarles(m, SoundEvents.WOOD_STEP, 1.6F, 0.6F);
                }),
                toma(martillo, 10, "puja.11.martillo").alEmpezar(m -> mazazo(m)),
                toma(aDaniel, 4, "puja.12.daniel"),
                toma(dos, 4, "puja.13.urraca"),
                toma(aDaniel, 6, "puja.14.daniel"),
                toma(aDavid, 8, "puja.15.david").alEmpezar(m -> m.colocar(CAMPANERO, otro, arriba)),
                toma(aDaniel, 20, "puja.16.daniel").alEmpezar(m -> m.colocar(SEPULTURERO, arriba, otro)),
                toma(desdeArriba, 16, "puja.17.martillo").negro(0, 10).alEmpezar(m -> {
                    m.colocar(SEPULTURERO, arriba, frente);
                    m.colocar(CAMPANERO, otro, frente);
                    mazazo(m);
                }).al(26, m -> mazazo(m)));
    }

    private static void mazazo(Marcha m) {
        sonarles(m, SoundEvents.WOOD_PLACE, 2, 0.5F);
        sonarles(m, SoundEvents.ANVIL_LAND, 0.4F, 0.6F);
    }

    private static void alzan(Marcha m) {
        sonarles(m, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.7F);
        sonarles(m, SoundEvents.NOTE_BLOCK_HAT.value(), 1.4F, 0.8F);
    }

    // --- 4. En la fragua ----------------------------------------------------------------------------------------

    private static Escena yunque(Circulo c) {
        // el origen es el yunque
        Plato s = new Plato(c, "brocal", -8, 0);
        Plano todos = s.entre(3.6, 2.3, 3.4, -0.6, 1.1, -0.4, 3, 2.1, 2.9, -0.6, 1.1, -0.4), aDaniel = s.fijo(1, 1.55, 0.2, -0.2, 1.4, -1.7), aDavid = s.fijo(0.7, 1.65, -0.4, -0.2, 1.55, 1.7), hoja = s.entre(1.7, 2, 1.1, -0.2, 1, -0.3, 1.3, 1.8, 0.9, -0.3, 1, -0.3);
        return Escena.de("cuarto.yunque",
                toma(todos, 10, "yunque.1.daniel").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -0.2, -1.7, 0, 0);
                    s.colocar(m, CAMPANERO, -0.2, 1.7, 0, 0);
                    sonarles(m, SoundEvents.FIRE_AMBIENT, 1.6F, 0.7F);
                }),
                toma(aDavid, 8, "yunque.2.david"),
                toma(aDaniel, 8, "yunque.3.daniel"),
                toma(aDavid, 4, "yunque.4.david"),
                toma(aDaniel, 12, "yunque.5.daniel").alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.DAR)),
                Paso.toma(34).con(Vista.de(hoja)).al(4, m -> {
                    c.utileria(Atrezo.objeto(m.mundo, s.p(0, 1.08, 0), new net.minecraft.world.item.ItemStack(Registros.SEGADORA.get()), new Quaternionf().rotateX(-(float) Math.PI / 2), 1.2F));
                    sonarles(m, SoundEvents.ANVIL_PLACE, 0.7F, 1.5F);
                }).al(8, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.LAVA, s.p(-1.8, 1, -2), 6, 0.3, 0.2, 0.1); }),
                toma(todos, 4, "yunque.6.urraca"),
                toma(aDavid, 6, "yunque.7.david"),
                toma(todos, 12, "yunque.8.urraca"),
                toma(aDavid, 14, "yunque.9.david").negro(0, 12));
    }

    // --- 5. Lo que cada uno deja ---------------------------------------------------------------------------------

    /** La variante de la urna en que se guarda cada cosa. */
    private static int urna(String que) { return VOZ.equals(que) ? 3 : NADAR.equals(que) ? 2 : 0; }

    private static Escena empeno(Circulo c) {
        Plato s = new Plato(c, "recuerdos", 0, 2);
        Vec3 el = s.p(0, 0, 3);
        Plano todos = s.entre(-3.6, 2.9, -4.8, 0, 1.3, 1.4, -3, 2.6, -4, 0, 1.3, 1.4), aEl = s.entre(0.2, 1.8, -1, 0, 2, 3, 0.1, 1.8, -0.6, 0, 2.05, 3), urnas = s.entre(3.4, 3, -3.2, 6, 2.2, 4, 3, 3, -2.2, 6, 2.2, 8), aDaniel = s.fijo(0.3, 1.6, 0.7, -1.1, 1.45, -1.3),
                aDavid = s.fijo(-0.3, 1.7, 0.7, 1.1, 1.6, -1.3), dos = s.entre(0, 2.1, 1.2, 0, 1.45, -1.3, 0, 2, 0.9, 0, 1.45, -1.3), mesa = s.entre(0, 2.1, -0.2, 0, 1.3, 2, 0, 1.9, 0.2, 0, 1.35, 2);
        Predicate<Memoria> mismo = d -> d.decision(EMPENO, SEPULTURERO) != null && d.es(EMPENO, SEPULTURERO, d.decision(EMPENO, CAMPANERO)), distinto = mismo.negate();
        Display[] u = new Display[2];
        String[] claves = {VOZ, NADAR, PADRE};
        List<Opcion> deDaniel = new ArrayList<>(), deDavid = new ArrayList<>();
        for (String k : claves) {
            deDaniel.add(new Opcion(k, texto(EMPENO + "." + k + (k.equals(NADAR) ? ".daniel" : ""))));
            deDavid.add(new Opcion(k, texto(EMPENO + "." + k + (k.equals(NADAR) ? ".david" : ""))));
        }
        List<Paso> l = new ArrayList<>();
        l.add(toma(todos, 14, "empeno.1.prestamista").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, -1.3, 0, 3);
            s.colocar(m, CAMPANERO, 1.1, -1.3, 0, 3);
            actor(c, m, Registros.TASADOR.get(), el, 180);
            mostrador(c, m, s, 1.9);
        }));
        l.add(toma(aDaniel, 6, "empeno.2.daniel"));
        l.add(toma(urnas, 22, "empeno.3.prestamista").alEmpezar(m -> sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 0.6F)));
        l.add(toma(aDavid, 6, "empeno.4.david"));
        l.add(toma(aEl, 12, "empeno.5.prestamista"));
        l.add(toma(dos, 6, "empeno.6.urraca"));
        l.add(toma(aEl, 10, "empeno.7.prestamista"));
        l.add(toma(aDaniel, 6, "empeno.8.daniel"));
        l.add(toma(aEl, 20, "empeno.9.prestamista"));
        l.add(toma(mesa, 8, "empeno.10.prestamista"));
        l.add(Paso.secreto(EMPENO, PADRE, Map.of(SEPULTURERO, new Duda(texto(EMPENO), deDaniel), CAMPANERO, new Duda(texto(EMPENO), deDavid))).distintos().con(Vista.de(mesa)));
        // sale de cada uno, y se queda en su urna
        Paso sale = toma(mesa, 30, "empeno.11.prestamista").alEmpezar(m -> sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.6F));
        for (int i = 0; i < 2; i++) {
            int cual = i;
            Vec3 de = s.p(i == 0 ? -1.1 : 1.1, 1.6, -1.2), a = s.p(i == 0 ? -0.5 : 0.5, 1.4, 1.9);
            for (int t = 2; t < 30; t++) {
                double k = (t - 2) / 28.0;
                sale.al(t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL_FIRE_FLAME, de.lerp(a, k).add(0, Math.sin(k * Math.PI) * 0.5, 0), 2, 0.05, 0.05, 0.01); });
            }
            sale.al(30, m -> {
                u[cual] = cosa(c, m, a.add(0, -0.36, 0), Registros.RECUERDO.get().de(Direction.NORTH, urna(m.decision(EMPENO, DOS[cual]))), 0.75F, 0.75F, 0.75F);
                Efecto.en(m.mundo, Efecto.Clase.LUZ, a, 6);
                sonarles(m, SoundEvents.LANTERN_PLACE, 1.4F, 0.7F + cual * 0.2F);
            });
        }
        l.add(sale.al(Lectura.ticks("empeno.11.prestamista") + 14, m -> {
            for (Display d : u) if (d != null) d.discard();
            sonarles(m, SoundEvents.CHEST_CLOSE, 1.4F, 0.6F);
        }));
        // el que lo ha perdido pregunta; el otro aún lo tiene
        String[][] suyo = {{"empeno.18.daniel", "empeno.19.david"}, {"empeno.20.daniel", "empeno.21.david"}, {"empeno.22.daniel", "empeno.23.david"}},
                del = {{"empeno.12.david", "empeno.13.daniel"}, {"empeno.14.david", "empeno.15.daniel"}, {"empeno.16.david", "empeno.17.daniel"}};
        for (int i = 0; i < 3; i++) {
            String k = claves[i];
            Predicate<Memoria> si = distinto.and(d -> d.es(EMPENO, CAMPANERO, k));
            l.add(toma(aDavid, 14, del[i][0]).cuando(si).alEmpezar(m -> mirarse(m, s)));
            l.add(toma(aDaniel, 22, del[i][1]).cuando(si));
        }
        for (int i = 0; i < 3; i++) {
            String k = claves[i];
            Predicate<Memoria> si = distinto.and(d -> d.es(EMPENO, SEPULTURERO, k));
            l.add(toma(aDaniel, 14, suyo[i][0]).cuando(si));
            l.add(toma(aDavid, 24, suyo[i][1]).cuando(si));
        }
        // o ya no lo tiene nadie
        l.add(toma(aEl, 14, "empeno.24.prestamista").cuando(mismo));
        l.add(toma(aDavid, 6, "empeno.25.david").cuando(mismo).alEmpezar(m -> mirarse(m, s)));
        l.add(toma(aDaniel, 8, "empeno.26.daniel").cuando(mismo));
        l.add(toma(aDavid, 20, "empeno.27.david").cuando(mismo));
        String[] olvida = {"empeno.28.urraca", "empeno.29.urraca", "empeno.30.urraca"};
        for (int i = 0; i < 3; i++) {
            String k = claves[i];
            l.add(toma(dos, 26, olvida[i]).cuando(mismo.and(d -> d.es(EMPENO, CAMPANERO, k))));
        }
        l.add(toma(todos, 18, "empeno.31.prestamista").negro(0, 12));
        return new Escena(EMPENO, l);
    }

    private static void mirarse(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.1, -1.3, 1.1, -1);
        s.colocar(m, CAMPANERO, 1.1, -1.3, -1.1, -1);
    }

    // --- 6. Doce en el cinturón -------------------------------------------------------------------------------------

    private static Escena trato(Circulo c) {
        Plato s = new Plato(c, "tasacion", 0, 0);
        Vec3 el = s.p(0, 0, 1.8);
        Plano todos = s.entre(0.5, 2.8, -5.8, 0, 1.6, 1, 0.2, 2.6, -5, 0, 1.6, 1), aEl = s.entre(0.2, 1.8, -1.6, 0, 1.9, 1.8, 0.1, 1.8, -1.2, 0, 1.95, 1.8), cinturon = s.entre(-0.5, 1.3, -0.9, 0, 0.95, 1.8, -0.3, 1.25, -0.5, 0, 0.95, 1.8), aDaniel = s.fijo(0.4, 1.6, 0.4, -1.2, 1.45, -1.4),
                aDavid = s.fijo(-0.4, 1.7, 0.4, 1.2, 1.6, -1.4), dos = s.fijo(0, 2, 1, 0, 1.45, -1.4), suben = s.entre(0, 1.2, -5.4, 0, 1.6, 1.4, 0, 1, -5.8, 0, 4.4, 1.4);
        boolean alcanza = alcanza(c);
        Predicate<Memoria> paga = d -> d.es(GIL, PAGAR), quita = d -> d.es(GIL, QUITAR), rinen = d -> d.es(GIL, Paso.DESACUERDO);
        Tuerto[] g = new Tuerto[1];
        List<Paso> l = new ArrayList<>();
        l.add(toma(todos, 14, "trato.1.gil").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, -1.4, 0, 1.8);
            s.colocar(m, CAMPANERO, 1.2, -1.4, 0, 1.8);
            g[0] = actor(c, m, Registros.TUERTO.get(), el, 180);
        }));
        l.add(toma(aDaniel, 6, "trato.2.daniel"));
        l.add(toma(aEl, 12, "trato.3.gil"));
        l.add(toma(aDavid, 6, "trato.4.david"));
        l.add(toma(aEl, 12, "trato.5.gil"));
        l.add(toma(aDaniel, 6, "trato.6.daniel"));
        l.add(toma(cinturon, 14, "trato.7.gil").al(6, m -> tintinea(m, 1.2F)));
        l.add(toma(aEl, 10, "trato.8.gil"));
        if (!alcanza) {
            l.add(toma(aDaniel, 8, "trato.9.daniel"));
            l.add(toma(dos, 12, "trato.10.urraca"));
        }
        l.add(Paso.acuerdo(GIL, texto(GIL), new Opcion(PAGAR, texto(alcanza ? "cuarto.gil.pagar" : "cuarto.gil.moneda")), new Opcion(QUITAR, texto("cuarto.gil.quitar"))).con(Vista.de(cinturon)));

        // pagar
        if (alcanza) {
            l.add(toma(aEl, 8, "trato.11.gil").cuando(paga));
            l.add(toma(aDavid, 14, "trato.12.david").cuando(paga).alEmpezar(m -> {
                los(m, Movimiento.DAR);
                sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.8F);
            }));
            l.add(toma(aEl, 16, "trato.13.gil").cuando(paga));
        } else {
            l.add(toma(aEl, 8, "trato.14.gil").cuando(paga).alEmpezar(m -> {
                m.representar(SEPULTURERO, Movimiento.DAR);
                monedas(m, 1.4F);
            }));
            l.add(toma(dos, 14, "trato.15.urraca").cuando(paga));
            l.add(toma(aEl, 14, "trato.16.gil").cuando(paga));
        }
        l.add(salen(Paso.toma(96).con(Vista.de(suben)), s, DOCE, 0).cuando(paga));
        l.add(toma(aEl, 8, "trato.19.gil").cuando(paga));
        l.add(toma(aDaniel, 14, "trato.20.daniel").cuando(paga));
        // él, el último
        l.add(Paso.toma(50).con(Vista.de(todos)).cuando(paga).al(10, m -> {
            for (double h = 0.4; h < 2.6; h += 0.5) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, el.add(0, h, 0), 1);
            sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.6F);
            g[0].discard();
        }));
        if (!alcanza) {
            l.add(toma(aDaniel, 8, "trato.17.daniel").cuando(paga));
            l.add(toma(dos, 24, "trato.18.urraca").cuando(paga));
        }

        // quitárselo
        l.add(Paso.toma(12).con(Vista.de(todos)).cuando(quita).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.4, 0.9, 0, 1.8);
            s.colocar(m, CAMPANERO, 1.4, 0.9, 0, 1.8);
        }));
        l.add(Paso.aLaVez(Mando.mantener(Boton.ACCION, 34)).libre().con(Vista.de(todos)).cuando(quita).alEmpezar(m -> los(m, Movimiento.SUJETAR)));
        l.add(toma(aEl, 0, "trato.21.gil").cuando(quita).alEmpezar(m -> los(m, Movimiento.TIRAR)));
        l.add(salen(Paso.toma(96).con(Vista.de(suben)), s, 9, 3).cuando(quita).alEmpezar(m -> estalla(m, g[0])));
        l.add(toma(aDaniel, 10, "trato.22.daniel").cuando(quita).alEmpezar(m -> frente(m, s)));
        l.add(toma(aDavid, 16, "trato.23.david").cuando(quita));
        l.add(toma(aDaniel, 8, "trato.24.daniel").cuando(quita));
        l.add(toma(aDavid, 26, "trato.25.david").cuando(quita));

        // cada uno a lo suyo, y decide él
        l.add(toma(dos, 0, "trato.26.daniel", "trato.27.david").cuando(rinen).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, -1.4, 1.2, -1.2);
            s.colocar(m, CAMPANERO, 1.2, -1.4, -1.2, -1.2);
        }));
        l.add(toma(aEl, 6, "trato.28.gil").cuando(rinen).al(20, m -> g[0].posar(Accion.TAMBALEO)));
        l.add(salen(Paso.toma(96).con(Vista.de(suben)), s, 7, 5).cuando(rinen).alEmpezar(m -> {
            frente(m, s);
            estalla(m, g[0]);
        }));
        l.add(toma(aDaniel, 12, "trato.29.daniel").cuando(rinen));
        l.add(toma(aDavid, 26, "trato.30.david").cuando(rinen));
        l.add(Paso.toma(20).negro(0, 12).con(Vista.de(todos)).alEmpezar(m -> frente(m, s)));
        return new Escena(GIL, l);
    }

    private static void frente(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.2, -1.4, 0, 6);
        s.colocar(m, CAMPANERO, 1.2, -1.4, 0, 6);
    }

    private static void tintinea(Marcha m, float tono) { for (int i = 0; i < 3; i++) sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, tono + i * 0.2F); }

    private static void estalla(Marcha m, Tuerto g) {
        for (double h = 0.4; h < 2.4; h += 0.6) Efecto.en(m.mundo, Efecto.Clase.ANIMA_ROTA, g.position().add(0, h, 0), 1);
        sonarles(m, SoundEvents.GLASS_BREAK, 2, 0.8F);
        sonarles(m, SoundEvents.VILLAGER_DEATH, 1.4F, 0.6F);
        g.discard();
    }

    /** Los del cinturón, uno a uno: los que suben y los que se rompen. */
    private static Paso salen(Paso p, Plato s, int suben, int rotos) {
        for (int i = 0; i < suben + rotos; i++) {
            int cual = i;
            // los rotos, salteados
            boolean roto = rotos > 0 && i % 2 == 1 && i / 2 < rotos;
            double g = Math.PI * 2 * i / (suben + rotos);
            Vec3 de = s.p(Math.cos(g) * 0.5, 0.9, 1.6 + Math.sin(g) * 0.5);
            for (int t = 0; t < (roto ? 8 : 30); t += 2) {
                double k = t / 30.0;
                p.al(2 + i * 5 + t, m -> { for (Hermano h : DOS) motas(m, h, ParticleTypes.SOUL_FIRE_FLAME, de.add(Math.cos(g + k * 4) * k * 1.6, k * 5, Math.sin(g + k * 4) * k * 1.6), 2, 0.05, 0.08, 0.01); });
            }
            p.al(2 + i * 5 + (roto ? 8 : 0), m -> {
                if (roto) {
                    Efecto.en(m.mundo, Efecto.Clase.ANIMA_ROTA, de.add(0, 0.8, 0), 0.6F);
                    sonarles(m, SoundEvents.GLASS_BREAK, 1.4F, 1.2F);
                } else sonarles(m, SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.7F + cual * 0.08F);
            });
        }
        return p;
    }

    // --- 7. Una tonada de molino ------------------------------------------------------------------------------------------

    /** Semitonos de la tonada; la segunda mitad sube. */
    static final int[] BAJA = {8, 12, 15, 12, 10, 8, 10}, SUBE = {8, 12, 15, 17, 20, 17, 15};

    static void silba(Paso p, int desde, int[] notas) {
        for (int i = 0; i < notas.length; i++) {
            float tono = (float) Math.pow(2, (notas[i] - 12) / 12.0);
            p.al(desde + i * 7 + (i > 3 ? 4 : 0), m -> sonarles(m, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.7F, tono));
        }
    }

    private static Escena silbido(Circulo c) {
        Plato s = new Plato(c, "pasarela", 0, -16);
        // donde empieza la pelea
        Vec3 el = s.p(0, 0, 20);
        Plano espaldas = s.entre(0.5, 2.2, -4.2, 0, 1.6, 16, 0, 2.1, -3.4, 0, 1.6, 16).campo(0.6F), aEl = s.entre(1.6, 1.5, 15, 0, 1.5, 20, 1, 1.5, 16.2, 0, 1.55, 20), yelmo = s.entre(0.5, 1.7, 17.2, 0, 1.75, 20, 0.35, 1.7, 17.8, 0, 1.78, 20),
                aDaniel = s.fijo(0.4, 1.6, 2, -1.1, 1.45, 0), aDavid = s.fijo(-0.4, 1.7, 2, 1.1, 1.6, 0), cara = s.entre(0.2, 1.75, 1.7, 1.1, 1.62, 0, 0.5, 1.72, 1.3, 1.1, 1.64, 0), dos = s.fijo(0, 2.1, 3.4, 0, 1.4, 0);
        Vecino[] v = new Vecino[1];
        Predicate<Memoria> nina = ines(EscenasTercero.NINA), partidos = ines(Paso.DESACUERDO), sin = nina.or(partidos).negate();
        Paso primero = Paso.toma(74).negro(14, 0).con(Vista.de(espaldas)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, 9);
            s.colocar(m, CAMPANERO, 1.1, 0, 1.1, 9);
            v[0] = c.utileria(Compania.vecino(c, Quien.CABALLERO, el, el.add(0, 0, 4), Postura.DE_PIE));
        }), otraVez = Paso.toma(60).con(Vista.de(aEl)), sigue = toma(dos, 30, "silbido.5.ines").cuando(partidos);
        silba(primero, 12, BAJA);
        silba(otraVez, 0, BAJA);
        silba(sigue, 26, SUBE);
        return Escena.de("cuarto.silbido",
                primero,
                // uno de los dos se ha quedado quieto
                Paso.toma(40).con(Vista.de(cara)),
                toma(aDaniel, 8, "silbido.1.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, 0.4)),
                otraVez,
                toma(cara, 20, "silbido.2.david"),
                toma(dos, 8, "silbido.3.ines").cuando(nina),
                toma(aDavid, 18, "silbido.4.david").cuando(nina),
                sigue,
                toma(aDaniel, 6, "silbido.6.daniel").cuando(partidos),
                toma(dos, 16, "silbido.7.ines").cuando(partidos),
                toma(dos, 16, "silbido.8.urraca").cuando(sin),
                // se calla a mitad de una nota, y se vuelve
                Paso.toma(56).con(Vista.de(yelmo)).al(2, m -> sonarles(m, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.7F, 1.2F)).al(16, m -> {
                    v[0].encarar(m.jugador(CAMPANERO).position());
                    sonarles(m, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.6F);
                }),
                toma(aDaniel, 8, "silbido.9.daniel", "silbido.10.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, 9)),
                toma(aDavid, 18, "silbido.11.david").negro(0, 10));
    }

    // --- 8. Lo que se le cayó ------------------------------------------------------------------------------------------------

    /** Una muñeca de trapo, tumbada: cabeza, trenzas, cuerpo, brazos y piernas. */
    private static List<Display> trapo(Circulo c, Marcha m, Vec3 p) {
        List<Display> l = new ArrayList<>();
        l.add(cosa(c, m, p.add(0, 0, 0.3), Blocks.WHITE_WOOL, 0.22F, 0.16F, 0.2F));
        l.add(cosa(c, m, p.add(0, 0.01, 0.42), Blocks.BROWN_WOOL, 0.26F, 0.17F, 0.08F));
        for (int i = -1; i <= 1; i += 2) {
            l.add(cosa(c, m, p.add(i * 0.15, 0, 0.3), Blocks.BROWN_WOOL, 0.07F, 0.09F, 0.24F));
            l.add(cosa(c, m, p.add(i * 0.17, 0, 0.1), Blocks.WHITE_WOOL, 0.2F, 0.07F, 0.07F));
            l.add(cosa(c, m, p.add(i * 0.06, 0, -0.3), Blocks.WHITE_WOOL, 0.07F, 0.07F, 0.22F));
            // dos botones por ojos
            l.add(cosa(c, m, p.add(i * 0.05, 0.155, 0.31), Blocks.BLACK_WOOL, 0.04F, 0.02F, 0.04F));
        }
        l.add(cosa(c, m, p.add(0, 0, -0.03), Blocks.RED_WOOL, 0.24F, 0.13F, 0.38F));
        return l;
    }

    private static Escena muneca(Circulo c) {
        Plato s = new Plato(c, "pasarela", 0, 6);
        Vec3 ella = s.p(0, 0, 0.9), luz = s.p(-0.7, 1, 0.5);
        Plano todos = s.entre(3.2, 2.5, -3.6, 0, 0.7, 0.4, 2.6, 2.2, -3, 0, 0.7, 0.5), suelo = s.entre(0.5, 1.2, -0.5, 0, 0.1, 0.95, 0.35, 0.9, 0, 0, 0.1, 0.95), aDaniel = s.fijo(0.4, 1.6, 1.8, -1, 1.45, -0.4), aDavid = s.fijo(-0.4, 1.7, 1.8, 1, 1.6, -0.4),
                dos = s.fijo(0, 1.9, 3, 0, 1.3, -0.4), puente = s.entre(0, 4, 11, 0, -1, 23, 0, 4.6, 12.5, 0, -1.5, 24), alFarol = s.entre(0.4, 1.5, 2, -0.7, 1.1, 0.4, 0.1, 1.4, 1.6, -0.7, 1.1, 0.4);
        Predicate<Memoria> nina = ines(EscenasTercero.NINA), partidos = ines(Paso.DESACUERDO), con = nina.or(partidos), sin = con.negate();
        List<Display> trapo = new ArrayList<>(), farol = new ArrayList<>();
        return Escena.de("cuarto.muneca",
                toma(todos, 12, "muneca.1.daniel").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1, -0.4, 0, 0.9);
                    s.colocar(m, CAMPANERO, 1, -0.4, 0, 0.9);
                    trapo.addAll(trapo(c, m, ella));
                }),
                toma(suelo, 16, "muneca.2.david"),
                toma(aDaniel, 12, "muneca.3.daniel"),
                toma(aDavid, 16, "muneca.4.david"),
                Paso.toma(16).con(Vista.de(alFarol)).cuando(con).alEmpezar(m -> {
                    farol.add(c.utileria(Atrezo.bloque(m.mundo, luz, Blocks.SOUL_LANTERN.defaultBlockState(), new Vector3f(-0.4F, -0.2F, -0.4F), new Vector3f(0.8F))));
                }),
                toma(alFarol, 16, "muneca.5.ines").cuando(nina),
                toma(aDaniel, 12, "muneca.6.daniel").cuando(nina),
                toma(alFarol, 16, "muneca.7.ines").cuando(partidos),
                toma(aDaniel, 14, "muneca.8.daniel").cuando(partidos),
                toma(aDavid, 10, "muneca.9.david").cuando(sin),
                toma(aDaniel, 14, "muneca.10.daniel").cuando(sin),
                // la recoge él
                Paso.individual(SEPULTURERO, Mando.pulsar(Boton.ACCION)).libre().con(Vista.de(suelo)).alEmpezar(m -> s.colocar(m, SEPULTURERO, -0.6, 0, 0, 0.9)),
                Paso.toma(40).con(Vista.de(todos)).alEmpezar(m -> m.representar(SEPULTURERO, Movimiento.DAR)).al(10, m -> {
                    trapo.forEach(Display::discard);
                    sonarles(m, SoundEvents.WOOL_HIT, 1.2F, 1);
                    Efecto.en(m.mundo, Efecto.Clase.ANIMAS, ella.add(0, 0.3, 0), 0.4F);
                }),
                toma(puente, 10, "muneca.11.david").alEmpezar(m -> farol.forEach(Display::discard)),
                toma(dos, 20, "muneca.12.urraca").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1, -0.4, 0, 6)),
                toma(aDavid, 12, "muneca.13.david").negro(0, 12).alEmpezar(m -> s.colocar(m, CAMPANERO, 1, -0.4, 0, 6)));
    }

    // --- 9. La lista de precios --------------------------------------------------------------------------------------------------

    /** Uno habla con quien solo él ve. El otro, mientras, encuentra algo que no piensa enseñarle. Las dos pantallas duran lo mismo. */
    private static Escena precio(Circulo c) {
        Plato s = new Plato(c, "boveda", 0, 2);
        Vec3 alli = s.p(-8, 0, 4.4), libro = s.p(8, 0, 2.2);
        Plano aNadie = s.entre(-7, 1.7, -0.4, -8, 1.2, 4.4, -7.3, 1.6, 0.8, -8, 1.2, 4.4), contraEl = s.entre(-9.4, 1.5, 3.2, -8, 1.45, 0.4, -9.1, 1.5, 2.7, -8, 1.45, 0.4), bajo = s.entre(-5.6, 0.8, 2.4, -8, 1.1, 4.2, -6, 0.7, 2.1, -8, 1.1, 4.2);
        Plano leyendo = s.entre(6.2, 2, -2.2, 8, 1.3, 1.4, 6.5, 1.9, -1.7, 8, 1.3, 1.4), hoja = s.entre(8.4, 2.2, 1, 8, 1.1, 2.2, 8.2, 1.9, 1.3, 8, 1.1, 2.2), cara = s.entre(8.7, 1.5, 3, 8, 1.6, 0.4, 8.5, 1.55, 2.6, 8, 1.62, 0.4), lejos = s.entre(9.4, 1.9, -1.4, -8, 1.4, 0.4, 9, 1.9, -1.2, -8, 1.4, 0.4);
        Plano dos = s.fijo(0, 2, -4.4, 0, 1.4, 0), aDaniel = s.fijo(0.5, 1.6, 1.6, -1, 1.45, 0), aDavid = s.fijo(-0.5, 1.7, 1.6, 1, 1.6, 0);
        List<Paso> l = new ArrayList<>();
        l.add(Paso.toma(44).negro(14, 0).con(Vista.de(contraEl), Vista.de(leyendo)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -8, 0.4, -8, 5);
            s.colocar(m, CAMPANERO, 8, 0.4, 8, 5);
            cosa(c, m, libro, Registros.ORONEGRO.get(), 0.9F, 1, 0.9F);
            cosa(c, m, libro.add(0, 1, 0), Registros.PAPELES.get(), 0.9F, 0.9F, 0.9F);
        }).al(30, m -> {
            sonarle(m, SEPULTURERO, SoundEvents.WOODEN_TRAPDOOR_OPEN, 0.9F, 0.8F);
            EscenasSegundo.notario(c, m, SEPULTURERO, alli, 0);
        }));
        l.add(aparte(aNadie, leyendo, new String[] {"tablilla.1.notario"}, "tablilla.2.david").al(10, m -> hojea(m)));
        l.add(aparte(bajo, hoja, new String[] {"tablilla.3.notario", "tablilla.4.nadie"}, "tablilla.5.nadie", "tablilla.6.david").al(6, m -> hojea(m)));
        l.add(aparte(aNadie, cara, new String[] {"tablilla.7.notario"}, "tablilla.8.nadie", "tablilla.9.david").al(20, m -> sonarle(m, CAMPANERO, SoundEvents.BOOK_PAGE_TURN, 1.6F, 0.5F)));
        l.add(aparte(contraEl, cara, new String[] {"tablilla.10.daniel", "tablilla.11.notario"}, "tablilla.12.david"));
        l.add(aparte(bajo, lejos, new String[] {"tablilla.13.daniel", "tablilla.14.notario"}, "tablilla.15.david"));
        l.add(Paso.toma(34).con(Vista.de(dos)).alEmpezar(m -> {
            c.mundo().getEntitiesOfClass(Vecino.class, new AABB(alli, alli).inflate(3), v -> v.quien() == Quien.NADIE).forEach(Vecino::discard);
            c.mundo().getEntitiesOfClass(Display.class, new AABB(alli, alli).inflate(4)).forEach(Display::discard);
            s.colocar(m, SEPULTURERO, -1, 0, 1, 0);
            s.colocar(m, CAMPANERO, 1, 0, -1, 0);
        }));
        // ya le habló de él, o no
        Predicate<Memoria> firmo = d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.CONFESAR), sabe = firmo.or(d -> d.es(EscenasTercero.HAMBRE, CAMPANERO, Paso.CONTAR));
        l.add(toma(aDavid, 12, "tablilla.16.david").cuando(sabe.negate()));
        l.add(toma(aDavid, 12, "tablilla.17.david").cuando(sabe));
        String[] que = {Paso.CONFESAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR};
        List<Opcion> opciones = new ArrayList<>();
        for (String q : que) opciones.add(new Opcion(q, texto(PRECIO + "." + q)));
        l.add(Paso.contar(PRECIO, Map.of(SEPULTURERO, new Duda(texto(PRECIO), opciones))).con(Vista.de(dos)));
        Predicate<Memoria> confiesa = d -> d.es(PRECIO, SEPULTURERO, Paso.CONFESAR), losDos = confiesa.and(firmo), solo = confiesa.and(firmo.negate());
        l.add(toma(aDaniel, 12, "tablilla.18.daniel").cuando(losDos));
        l.add(toma(aDaniel, 12, "tablilla.19.daniel").cuando(solo));
        l.add(toma(aDavid, 8, "tablilla.23.david").cuando(solo));
        l.add(toma(aDaniel, 8, "tablilla.24.daniel").cuando(solo));
        l.add(toma(aDaniel, 20, "tablilla.20.daniel").cuando(confiesa));
        // no le sale nada
        l.add(toma(aDavid, 40, "tablilla.21.david").cuando(losDos));
        l.add(toma(dos, 26, "tablilla.22.urraca").cuando(losDos));
        l.add(toma(aDavid, 26, "tablilla.25.david").cuando(solo));
        String[][] dice = {{"tablilla.26.daniel", "tablilla.27.david", "tablilla.28.daniel", "tablilla.29.david"}, {"tablilla.30.daniel", "tablilla.31.david"}, {"tablilla.32.daniel", "tablilla.33.david", "tablilla.34.daniel"}};
        for (int i = 0; i < dice.length; i++) {
            String q = que[i + 1];
            for (int k = 0; k < dice[i].length; k++) l.add(toma(dice[i][k].endsWith("david") ? aDavid : aDaniel, k == dice[i].length - 1 ? 24 : 10, dice[i][k]).cuando(d -> d.es(PRECIO, SEPULTURERO, q)));
        }
        l.add(Paso.toma(24).negro(0, 14).con(Vista.de(dos)));
        return new Escena(PRECIO, l);
    }

    private static void hojea(Marcha m) { sonarle(m, CAMPANERO, SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.9F); }

    /** A la vez, y con lo mismo de largo, una pantalla para cada uno. */
    static Paso aparte(Plano deDaniel, Plano deDavid, String[] daniel, String... david) {
        int t = Math.max(Lectura.ticks(daniel), Lectura.ticks(david)) + 18;
        return Paso.toma(t).con(en(Vista.de(deDaniel), 8, daniel), en(Vista.de(deDavid), 8, david));
    }
}
