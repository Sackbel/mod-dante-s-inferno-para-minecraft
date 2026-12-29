package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.EscenasCuarto.actor;
import static com.nueveabismos.circulo.EscenasCuarto.aparte;
import static com.nueveabismos.circulo.EscenasCuarto.cosa;
import static com.nueveabismos.circulo.EscenasCuarto.ines;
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
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.entidad.Viejos;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** ALTO: destripa la historia. Guion técnico de las escenas del quinto círculo; los textos, en {@code quinto/textos.txt}. */
final class EscenasQuinto {
    static final String PEAJE = "quinto.peaje", PREGUNTAR = "preguntar", DEJARLO = "dejarlo", APUESTA = "quinto.apuesta", PRIMERO = "primero", SEGUNDO = "segundo", NINGUNO = "ninguno",
            FRASE = "quinto.frase", CALMA = "calma", DUELE = "duele", CUANTOS = "quinto.calma", CABALLERO = "quinto.caballero", SITIO = "quinto.sitio";
    private static final String HAMBRE = EscenasTercero.HAMBRE, PRECIO = EscenasCuarto.PRECIO;

    private EscenasQuinto() {}

    static void apuntar() {
        Ganchos.escena("quinto.llegada", EscenasQuinto::llegada);
        Ganchos.escena(CierreQuinto.ID, c -> new CierreQuinto(c).escena());
        Ganchos.escena(PEAJE, EscenasQuinto::peaje);
        Ganchos.escena("quinto.casa", EscenasQuinto::casa);
        Ganchos.escena(APUESTA, EscenasQuinto::apuesta);
        Ganchos.escena("quinto.reproche", EscenasQuinto::reproche);
        Ganchos.escena("quinto.cadena", EscenasQuinto::cadena);
        Ganchos.escena("quinto.discusion", EscenasQuinto::discusion);
        Ganchos.escena("quinto.reja", EscenasQuinto::reja);
        Ganchos.escena(CABALLERO, EscenasQuinto::reencuentro);
        // «java calma»: cuántos han dicho lo que calma, para preguntarlo de una vez
        Ganchos.accion("calma", () -> EscenasSegundo.deUnaVez((c, d) -> {
            int n = 0;
            for (Hermano h : DOS) if (c.progreso().es(FRASE, h, CALMA)) n++;
            c.progreso().anotar(Map.of(CUANTOS, n == 2 ? "dos" : n == 1 ? "uno" : NINGUNO), 0, null);
        }));
    }

    private static final Predicate<Memoria> CON_ELLA = ines(EscenasTercero.NINA).or(ines(Paso.DESACUERDO)), SIN_ELLA = CON_ELLA.negate();

    private static Predicate<Memoria> dice(String id, Hermano h, String que) { return d -> d.es(id, h, que); }
    private static Predicate<Memoria> fue(String id, String que) { return d -> d.es(id, que); }

    private static void trueno(Marcha m, float tono) { sonarles(m, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.5F, tono); }

    // --- 1. La orilla ----------------------------------------------------------------------------------------

    private static Escena llegada(Circulo c) {
        Plato s = new Plato(c, "orilla", 0, -14);
        Plano lejos = s.entre(0.6, 2, -5.4, 0, 2.2, 8, 0.3, 3.6, -6.4, 0, 3.4, 20), dos = s.entre(0.5, 2, 4.4, 0, 1.3, 0, 0.2, 1.9, 3.7, 0, 1.3, 0), aDaniel = s.fijo(0.4, 1.6, 2.1, -1.2, 1.4, 0), aDavid = s.fijo(-0.4, 1.7, 2.1, 1.2, 1.55, 0),
                ellos = s.entre(-1.4, 2.2, 2.6, -4.4, 0.9, 6.4, -1.9, 2, 3.2, -4.4, 0.9, 6.4);
        return Escena.de("quinto.llegada",
                negro(44).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                    // dos que riñen, de piedra, a un lado del camino
                    cosa(c, m, s.p(-4.9, 0, 6.4), Registros.FURIOSO.get().de(net.minecraft.core.Direction.WEST, 0), 1, 1, 1);
                    cosa(c, m, s.p(-3.9, 0, 6.4), Registros.FURIOSO.get().de(net.minecraft.core.Direction.EAST, 0), 1, 1, 1);
                    trueno(m, 0.6F);
                }).al(30, m -> sonarles(m, SoundEvents.PLAYER_SPLASH, 1.2F, 0.5F)),
                Paso.toma(70).negro(30, 0).con(Vista.de(lejos)).al(34, m -> trueno(m, 0.8F)),
                toma(aDaniel, 8, "lodazal.1.daniel"),
                toma(dos, 12, "lodazal.2.urraca"),
                toma(aDavid, 10, "lodazal.3.david"),
                toma(lejos, 14, "lodazal.4.urraca").al(20, m -> trueno(m, 0.5F)),
                toma(ellos, 8, "lodazal.5.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -4.4, 6.4);
                    s.colocar(m, CAMPANERO, 1.2, 0, -4.4, 6.4);
                }),
                toma(dos, 14, "lodazal.6.urraca"),
                toma(ellos, 6, "lodazal.7.ines").cuando(CON_ELLA),
                toma(aDavid, 6, "lodazal.8.david").cuando(CON_ELLA),
                toma(ellos, 16, "lodazal.9.ines").cuando(CON_ELLA),
                toma(ellos, 6, "lodazal.10.urraca").cuando(SIN_ELLA),
                toma(aDaniel, 6, "lodazal.11.daniel").cuando(SIN_ELLA),
                toma(ellos, 16, "lodazal.12.urraca").cuando(SIN_ELLA),
                toma(aDavid, 10, "lodazal.13.david").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                }),
                toma(aDaniel, 24, "lodazal.14.daniel").negro(0, 12));
    }

    // --- 2. El que está debajo ----------------------------------------------------------------------------------

    /** Una mano del tamaño de un carro que sale del agua, con la palma hacia arriba. Los dedos miran a -X. */
    private static final class Mano {
        private static final BlockState[] PIEL = {Blocks.PRISMARINE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.PRISMARINE.defaultBlockState()};
        private static final float LARGO = 1.05F, GRUESO = 0.5F;
        private final List<Display> partes = new ArrayList<>();

        /** Empieza hundida. {@code p}: el centro de la palma cuando está arriba. */
        Mano(Circulo c, Marcha m, Vec3 p) {
            for (int i = 0; i < 12; i++) partes.add(Atrezo.alumbrar(c.utileria(Atrezo.bloque(m.mundo, p, i == 11 ? Blocks.DARK_PRISMARINE.defaultBlockState() : PIEL[i % 3], new Vector3f(0, -60, 0), new Vector3f(0.01F))), 9));
            posar(5.5, 0.15, 0);
        }

        /** {@code baja}: cuánto está hundida; {@code cierra}: lo que doblan los dedos, en radianes por falange. */
        void posar(double baja, double cierra, int ticks) {
            float y = (float) -baja;
            caja(0, -1.1F, y - 0.4F, -1.25F, new Quaternionf(), 2.2F, 0.7F, 2.5F, ticks);
            caja(1, 0.35F, y - 5.6F, -0.75F, new Quaternionf(), 1.4F, 5.5F, 1.5F, ticks);
            for (int i = 0; i < 4; i++) {
                float z = -0.93F + i * 0.62F, a = (float) cierra * (i == 1 || i == 2 ? 0.9F : 1);
                Quaternionf uno = new Quaternionf().rotateZ(-a), otro = new Quaternionf().rotateZ(-2.2F * a);
                dedo(2 + i, -1.05F, y, z, uno, i == 0 ? 0.85F : LARGO, ticks);
                Vector3f punta = uno.transform(new Vector3f(-(i == 0 ? 0.85F : LARGO), 0, 0)).add(-1.05F, y, z);
                dedo(6 + i, punta.x, punta.y, punta.z, otro, LARGO * 0.75F, ticks);
            }
            // el pulgar, de lado
            Quaternionf g = new Quaternionf().rotateY(-1.1F).rotateZ((float) -cierra * 0.8F);
            dedo(10, -0.1F, y, -1.15F, g, 1.2F, ticks);
            // la sombra de un corte en la palma
            caja(11, -0.7F, y + 0.31F, -0.7F, new Quaternionf().rotateY(0.2F), 1.4F, 0.01F, 0.12F, ticks);
        }

        private void dedo(int cual, float x, float y, float z, Quaternionf giro, float largo, int ticks) {
            Vector3f e = giro.transform(new Vector3f(-largo, -GRUESO / 2, -GRUESO / 2)).add(x, y, z);
            caja(cual, e.x, e.y, e.z, giro, largo, GRUESO, GRUESO, ticks);
        }

        private void caja(int cual, float x, float y, float z, Quaternionf giro, float a, float b, float c, int ticks) {
            Atrezo.mover(partes.get(cual), new Vector3f(x, y, z), giro, new Vector3f(a, b, c), ticks);
        }
    }

    private static Escena peaje(Circulo c) {
        Plato s = new Plato(c, "amarrada", 0, -4);
        Vec3 palma = s.p(8.6, 2.5, 0), chorro = s.p(9, 0, 0);
        Plano barca = s.entre(-3.4, 3.2, -5.4, 3, 1.4, 0, -2.6, 3, -4.6, 3.2, 1.4, 0), aMano = s.entre(5, 4.5, -3, 8, 2.2, 0, 5.4, 4.2, -2.5, 8, 2.3, 0), aDaniel = s.fijo(5.6, 1.7, -0.3, 3.4, 1.45, -1.2), aDavid = s.fijo(5.6, 1.8, 0.3, 3.4, 1.6, 1.2),
                dos = s.fijo(6.1, 2, 0, 3.4, 1.4, 0), sale = s.entre(3, 4, -5.6, 7, 1.2, 0, 3.4, 4.2, -5, 7, 1.8, 0), dinero = s.entre(5.3, 3.7, -1.2, 7.7, 2.6, 0, 5.8, 3.5, -0.9, 7.8, 2.7, 0),
                solo = s.fijo(-3.4, 1.8, 2.6, -5.4, 1.4, 1.2), agua = s.entre(-9, 3.6, 3, -6, 0.2, 1, -8.8, 3.3, 2.6, -6, 0.2, 1), fuera = s.entre(-9.2, 1.9, -1, -5.4, 1.4, 1.2, -8.7, 1.8, -0.6, -5.4, 1.4, 1.2);
        Predicate<Memoria> pregunta = fue(PEAJE, PREGUNTAR), calla = fue(PEAJE, DEJARLO);
        Mano[] mano = new Mano[1];
        List<Display> dinerillo = new ArrayList<>();
        return Escena.de(PEAJE,
                toma(barca, 8, "peaje.1.david").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 3.4, -1.2, 3.4, 8);
                    s.colocar(m, CAMPANERO, 3.4, 1.2, 3.4, 8);
                    mano[0] = new Mano(c, m, palma);
                }),
                // la voz sale de las tablas
                toma(barca, 10, "peaje.2.barquero").alEmpezar(m -> {
                    los(m, Movimiento.SUJETAR);
                    sonarles(m, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.8F, 0.4F);
                    Efecto.en(m.mundo, Efecto.Clase.LADEO, s.p(0, 0, 0), 1, 0.5F, 20);
                }),
                toma(aDaniel, 6, "peaje.3.daniel"),
                Paso.toma(62).con(Vista.de(sale)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 3.4, -1.2, 8, -0.4);
                    s.colocar(m, CAMPANERO, 3.4, 1.2, 8, 0.4);
                }).al(4, m -> {
                    mano[0].posar(0, 0.12, 38);
                    sonarles(m, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.4F, 0.5F);
                }).al(10, m -> salpica(m, chorro)).al(18, m -> salpica(m, chorro)).al(28, m -> salpica(m, chorro)),
                toma(aMano, 14, "peaje.4.barquero"),
                toma(aMano, 6, "peaje.5.barquero"),
                toma(aDaniel, 6, "peaje.6.daniel"),
                toma(aMano, 10, "peaje.7.barquero"),
                toma(aMano, 8, "peaje.8.barquero").al(20, m -> mano[0].posar(-0.15, 0.3, 10)).al(34, m -> mano[0].posar(0, 0.12, 10)),
                toma(aDaniel, 6, "peaje.9.daniel"),
                toma(aDavid, 12, "peaje.10.david").alEmpezar(m -> s.colocar(m, CAMPANERO, 3.4, 1.2, 3.4, -1.2)),
                // uno se va a la otra borda; el otro paga
                aparte(solo, aMano, new String[] {"peaje.18.urraca"}, "peaje.11.barquero", "peaje.12.david").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -5.4, 1.2, -12, 1.2);
                    s.colocar(m, CAMPANERO, 3.9, 0, 8, 0);
                }),
                aparte(agua, dinero, new String[] {"peaje.19.daniel", "peaje.20.urraca"}, "peaje.13.barquero", "peaje.14.david", "peaje.15.nadie").al(Lectura.ticks("peaje.13.barquero") + 14, m -> {
                    m.representar(CAMPANERO, Movimiento.DAR);
                    for (int i = 0; i < 2; i++) dinerillo.add(Atrezo.alumbrar(c.utileria(Atrezo.objeto(m.mundo, s.p(8 + i * 0.5, 2.86, -0.25 + i * 0.5), new ItemStack(Items.GOLD_NUGGET), new Quaternionf().rotateX(-(float) Math.PI / 2), 0.7F)), 15));
                    sonarle(m, CAMPANERO, SoundEvents.CHAIN_PLACE, 1.2F, 1.8F);
                }),
                aparte(fuera, aDavid, new String[] {"peaje.21.daniel", "peaje.22.urraca"}, "peaje.16.barquero", "peaje.17.david").al(16, m -> {
                    mano[0].posar(0, 1.0, 16);
                    sonarle(m, CAMPANERO, SoundEvents.GRINDSTONE_USE, 0.6F, 0.5F);
                }).al(30, m -> dinerillo.forEach(Display::discard)),
                Paso.toma(24).con(Vista.de(dos)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 3.2, -1.2, 3.4, 1.2);
                    s.colocar(m, CAMPANERO, 3.4, 1.2, 3.2, -1.2);
                    dinerillo.forEach(Display::discard);
                }),
                Paso.turno(PEAJE, SEPULTURERO, DEJARLO, texto(PEAJE), new Opcion(PREGUNTAR, texto(PEAJE + "." + PREGUNTAR)), new Opcion(DEJARLO, texto(PEAJE + "." + DEJARLO))).con(Vista.de(dos)),
                toma(aDaniel, 8, "peaje.23.daniel").cuando(pregunta),
                toma(aDavid, 10, "peaje.24.david").cuando(pregunta),
                toma(aDaniel, 8, "peaje.25.daniel").cuando(pregunta),
                toma(aDavid, 20, "peaje.26.david").cuando(pregunta),
                toma(aDaniel, 10, "peaje.27.daniel").cuando(calla),
                toma(aDavid, 16, "peaje.28.david").cuando(calla),
                toma(sale, 12, "peaje.29.barquero"),
                Paso.toma(50).negro(0, 12).con(Vista.de(sale)).alEmpezar(m -> {
                    mano[0].posar(5.5, 0.6, 40);
                    sonarles(m, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.2F, 0.4F);
                }).al(14, m -> salpica(m, chorro)).al(24, m -> salpica(m, chorro)));
    }

    private static void salpica(Marcha m, Vec3 p) { for (Hermano h : DOS) motas(m, h, ParticleTypes.SPLASH, p.add(0, -0.4, 0), 40, 1.4, 0.3, 0.2); }

    // --- 3. En casa ------------------------------------------------------------------------------------------------

    /** Un pie derecho con muescas: las de ocho años y, muy por encima, una más. */
    private static void jamba(Circulo c, Marcha m, Vec3 p) {
        cosa(c, m, p, Blocks.STRIPPED_SPRUCE_LOG, 0.5F, 2.6F, 0.5F);
        for (int i = 0; i < 6; i++) cosa(c, m, p.add(i % 2 * 0.06, 0.85 + i * 0.13, 0.26), Blocks.DARK_OAK_PLANKS, 0.26F, 0.025F, 0.03F);
        cosa(c, m, p.add(0, 1.78, 0.26), Blocks.RED_TERRACOTTA, 0.46F, 0.035F, 0.03F);
    }

    private static Escena casa(Circulo c) {
        Plato s = new Plato(c, "casa", 0, 0);
        Vec3 poste = s.p(-1.2, 0, -2.4);
        Plano todos = s.entre(1.8, 2.3, 1.6, -1.2, 1.2, -1.8, 1.4, 2.1, 1.3, -1.2, 1.2, -1.8), aDaniel = s.fijo(-0.7, 1.65, -2.2, -2.1, 1.45, -1), aDavid = s.fijo(0.3, 1.75, -2.2, -0.1, 1.6, -0.6), muescas = s.entre(-1.5, 1.4, -0.95, -1.2, 1.2, -2.2, -1.4, 1.35, -1.15, -1.2, 1.2, -2.2),
                enero = s.entre(-1.5, 1.7, -0.9, -1.2, 1.72, -2.2, -1.4, 1.75, -1.2, -1.2, 1.76, -2.2), manzana = s.fijo(-0.7, 1.8, -3.1, 1, 1.2, -2.1);
        return Escena.de("quinto.casa",
                toma(todos, 10, "raya.1.daniel").negro(14, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -2.1, -1, -1.2, -2.4);
                    s.colocar(m, CAMPANERO, -0.1, -0.6, -1.2, -2.4);
                    jamba(c, m, poste);
                }),
                toma(aDavid, 10, "raya.2.david"),
                toma(muescas, 12, "raya.3.daniel"),
                toma(aDavid, 10, "raya.4.david"),
                toma(enero, 12, "raya.5.daniel").alEmpezar(m -> sonarles(m, SoundEvents.BELL_RESONATE, 0.4F, 0.6F)),
                toma(aDavid, 12, "raya.6.david"),
                toma(aDaniel, 8, "raya.7.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -2.1, -1, -0.1, -0.6)),
                toma(aDavid, 10, "raya.8.david"),
                toma(aDaniel, 10, "raya.9.daniel"),
                toma(aDavid, 26, "raya.10.david"),
                toma(aDaniel, 8, "raya.11.daniel").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, 0.6, -1.6, 1.6, -2.8);
                    c.utileria(Atrezo.alumbrar(Atrezo.objeto(m.mundo, s.p(0.9, 1.25, -2.2), new ItemStack(Items.APPLE), new Quaternionf(), 0.5F), 12));
                    m.representar(SEPULTURERO, Movimiento.DAR);
                }).con(en(Vista.de(manzana), 6, "raya.11.daniel")),
                toma(aDavid, 8, "raya.12.david"),
                toma(todos, 18, "raya.13.daniel").negro(0, 10));
    }

    // --- 4. Dos gallinas ---------------------------------------------------------------------------------------------

    private static Escena apuesta(Circulo c) {
        Plato s = new Plato(c, "banco", 0, 0);
        Vec3 ellos = s.p(0, 0, 4);
        Plano todos = s.entre(-5.6, 4, -4.6, 0, 2, 2.6, -4.4, 3.6, -4, 0, 2, 2.8), caras = s.entre(0.6, 3.3, -2.4, 0, 2.9, 4, 0.2, 3.2, -1.8, 0, 2.9, 4), uno = s.fijo(-2.6, 3, 0.2, 0, 2.9, 4), otro = s.fijo(2.6, 3, 0.2, 0, 2.9, 4),
                aDaniel = s.fijo(-0.2, 1.7, 0.9, -1.3, 1.45, -1.2), aDavid = s.fijo(0.2, 1.8, 0.9, 1.3, 1.6, -1.2), dos = s.fijo(0, 2, 2, 0, 1.4, -1.2);
        Predicate<Memoria> primero = fue(APUESTA, PRIMERO), segundo = fue(APUESTA, SEGUNDO), ninguno = fue(APUESTA, NINGUNO);
        Viejos[] v = new Viejos[1];
        return Escena.de(APUESTA,
                toma(todos, 8, "arbitro.1.viejo1").negro(12, 0).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.3, -1.2, 0, 4);
                    s.colocar(m, CAMPANERO, 1.3, -1.2, 0, 4);
                    v[0] = actor(c, m, Registros.VIEJOS.get(), ellos, 180);
                    sonarles(m, SoundEvents.VILLAGER_AMBIENT, 1.4F, 0.6F);
                }),
                toma(caras, 6, "arbitro.2.viejo2"),
                toma(uno, 8, "arbitro.3.viejo1").alEmpezar(m -> sonarles(m, SoundEvents.VILLAGER_YES, 1.4F, 0.6F)),
                toma(aDaniel, 10, "arbitro.4.daniel"),
                toma(caras, 12, "arbitro.5.viejo2"),
                toma(uno, 4, "arbitro.6.viejo1"),
                toma(otro, 10, "arbitro.7.viejo2").alEmpezar(m -> {
                    v[0].posar(Accion.TAMBALEO);
                    sonarles(m, SoundEvents.VILLAGER_NO, 1.4F, 0.6F);
                }),
                toma(aDaniel, 4, "arbitro.8.daniel").alEmpezar(m -> {
                    v[0].posar(Accion.NINGUNA);
                    s.colocar(m, SEPULTURERO, -1.3, -1.2, 1.3, -1);
                }),
                toma(aDavid, 12, "arbitro.9.david").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.3, -1.2, 0, 4)),
                Paso.turno(APUESTA, SEPULTURERO, NINGUNO, texto(APUESTA), new Opcion(PRIMERO, texto(APUESTA + "." + PRIMERO)), new Opcion(SEGUNDO, texto(APUESTA + "." + SEGUNDO)), new Opcion(NINGUNO, texto(APUESTA + "." + NINGUNO))).con(Vista.de(caras)),
                toma(aDaniel, 8, "arbitro.10.daniel").cuando(primero),
                toma(uno, 4, "arbitro.11.viejo1").cuando(primero).alEmpezar(m -> sonarles(m, SoundEvents.VILLAGER_CELEBRATE, 1.4F, 0.6F)),
                toma(otro, 14, "arbitro.12.viejo2").cuando(primero).alEmpezar(m -> sonarles(m, SoundEvents.VILLAGER_NO, 1.4F, 0.55F)),
                toma(aDaniel, 8, "arbitro.13.daniel").cuando(segundo),
                toma(otro, 4, "arbitro.14.viejo2").cuando(segundo).alEmpezar(m -> sonarles(m, SoundEvents.VILLAGER_CELEBRATE, 1.4F, 0.55F)),
                toma(uno, 14, "arbitro.15.viejo1").cuando(segundo).alEmpezar(m -> sonarles(m, SoundEvents.VILLAGER_NO, 1.4F, 0.6F)),
                toma(aDaniel, 14, "arbitro.16.daniel").cuando(ninguno),
                toma(caras, 16, "arbitro.17.viejo1").cuando(ninguno),
                toma(otro, 10, "arbitro.18.viejo2").cuando(ninguno),
                toma(uno, 18, "arbitro.19.viejo1").cuando(ninguno),
                Paso.toma(56).con(Vista.de(todos)).al(10, m -> {
                    for (double h = 0.4; h < 4; h += 0.6) for (int l = -1; l <= 1; l += 2) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, ellos.add(l * 0.7, h, 0), 1);
                    sonarles(m, SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.7F);
                    v[0].discard();
                }).al(34, m -> sonarles(m, SoundEvents.CHICKEN_AMBIENT, 0.8F, 0.9F)),
                toma(aDavid, 8, "arbitro.20.david").alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.3, -1.2, 1.3, -1);
                    s.colocar(m, CAMPANERO, 1.3, -1.2, -1.3, -1);
                }),
                toma(aDaniel, 28, "arbitro.21.daniel").negro(0, 12));
    }

    // --- 5. Con el agua a la cintura -------------------------------------------------------------------------------------

    /** Una réplica: elige uno entre dos maneras de decirlo, y ninguna es buena. */
    private static void replica(List<Paso> l, String id, Hermano quien, Plano mientras, Plano plano, int pausa, String a, String b) {
        l.add(Paso.turno(id, quien, "a", texto(id), new Opcion("a", texto(id + ".a")), new Opcion("b", texto(id + ".b"))).con(Vista.de(mientras)));
        l.add(toma(plano, pausa, a).cuando(fue(id, "a")));
        l.add(toma(plano, pausa, b).cuando(fue(id, "b")));
    }

    private static Escena reproche(Circulo c) {
        Plato s = new Plato(c, "brazo", 0, -13);
        Plano todos = s.entre(-4.6, 2.6, -3, 0, 1.5, 0.6, -4, 2.5, -2.4, 0, 1.5, 0.6), aDaniel = s.fijo(1.5, 1.85, 0.5, 0, 1.5, -1.1), aDavid = s.fijo(-1.4, 1.9, -0.5, 0, 1.6, 1.3), dos = s.entre(3.6, 2.2, 0, 0, 0.9, 0.1, 3.2, 2.1, 0, 0, 0.9, 0.1);
        List<Paso> l = new ArrayList<>();
        l.add(toma(todos, 8, "reproche.1.david").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, 0, -1.1, 0, 6);
            s.colocar(m, CAMPANERO, 0, 1.3, 0, 8);
            sonarles(m, SoundEvents.PLAYER_SPLASH, 0.7F, 0.6F);
        }));
        l.add(toma(aDaniel, 10, "reproche.2.daniel"));
        replica(l, "quinto.tono1", SEPULTURERO, dos, aDaniel, 10, "reproche.3.daniel", "reproche.4.daniel");
        l.add(Paso.toma(20).con(Vista.de(aDavid)).alEmpezar(m -> {
            s.colocar(m, CAMPANERO, 0, 1.3, 0, -1.1);
            sonarles(m, SoundEvents.PLAYER_SPLASH, 0.7F, 0.6F);
        }));
        replica(l, "quinto.tono2", CAMPANERO, dos, aDavid, 14, "reproche.5.david", "reproche.6.david");
        l.add(toma(todos, 14, "reproche.7.urraca").negro(0, 8).al(10, m -> {
            s.colocar(m, SEPULTURERO, 0, -1.1, 0, 8);
            s.colocar(m, CAMPANERO, 0, 1.3, 0, 8);
        }));
        return new Escena("quinto.reproche", l);
    }

    private static Escena cadena(Circulo c) {
        // justo debajo de los que tiran de la cadena
        Plato s = new Plato(c, "brazo", 0, 0);
        Plano brazos = s.entre(1.2, 2, -13, 0, 8, 0, 0.6, 1.9, -11.6, 0, 9, 0), aDaniel = s.fijo(-0.2, 1.85, 1.9, -1.2, 1.5, 0), aDavid = s.fijo(0.2, 1.95, 1.9, 1.2, 1.6, 0), dos = s.entre(0, 2.2, 4.4, 0, 0.9, 0, 0, 2.1, 3.6, 0, 0.9, 0), mano = s.fijo(-1.8, 1.9, -1.5, 0.4, 1.5, 0),
                bajo = s.entre(0, 1.6, 3.4, 0, 3, 0, 0, 1.4, 3, 0, 6, 0);
        List<Paso> l = new ArrayList<>();
        l.add(toma(brazos, 14, "cadena.1.david").negro(12, 0).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
            s.colocar(m, CAMPANERO, 1.2, 0, -1.2, 0);
            sonarles(m, SoundEvents.CHAIN_STEP, 2, 0.4F);
        }).al(24, m -> sonarles(m, SoundEvents.CHAIN_STEP, 2, 0.5F)));
        l.add(toma(aDaniel, 6, "cadena.2.daniel"));
        l.add(toma(mano, 12, "cadena.3.david").alEmpezar(m -> m.representar(CAMPANERO, Movimiento.DAR)));
        replica(l, "quinto.tono3", SEPULTURERO, dos, aDaniel, 8, "cadena.4.daniel", "cadena.5.daniel");
        l.add(Paso.toma(26).con(Vista.de(bajo)).alEmpezar(m -> {
            s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0);
            sonarles(m, SoundEvents.CHAIN_BREAK, 2, 0.4F);
        }));
        replica(l, "quinto.tono4", CAMPANERO, dos, aDavid, 16, "cadena.6.david", "cadena.7.david");
        l.add(toma(aDaniel, 10, "cadena.8.daniel"));
        l.add(toma(aDavid, 20, "cadena.9.david").negro(0, 10).al(24, m -> {
            // se da la vuelta y echa a andar
            s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 9);
            sonarles(m, SoundEvents.PLAYER_SPLASH, 0.8F, 0.6F);
        }));
        return new Escena("quinto.cadena", l);
    }

    private static Escena discusion(Circulo c) {
        Plato s = new Plato(c, "horca", 0, -11);
        Plano todos = s.entre(0.6, 2.4, -5.4, 0, 2.4, 6, 0.3, 2.2, -4.6, 0, 3, 10), aDaniel = s.fijo(-0.1, 1.65, 1.3, -1.2, 1.45, 0), aDavid = s.fijo(0.1, 1.75, 1.3, 1.2, 1.6, 0), dos = s.entre(0, 2, -4.2, 0, 1.4, 0, 0, 1.9, -3.2, 0, 1.45, 0),
                piedra = s.entre(0, 2.4, 6.6, 0, 7, 20, 0, 2.2, 8, 0, 8, 20), suelo = s.entre(-2.4, 1.7, 1.9, 0, 0.5, 0, -2.1, 1.5, 1.7, 0, 0.5, 0);
        Predicate<Memoria> calmaEl = dice(FRASE, CAMPANERO, CALMA), calmaYo = dice(FRASE, SEPULTURERO, CALMA), dueleEl = calmaEl.negate(), dueleYo = calmaYo.negate(), ambos = calmaEl.and(calmaYo), ninguno = dueleEl.and(dueleYo), caeEl = calmaEl.and(dueleYo), caeYo = calmaYo.and(dueleEl);
        Duda deDavid = new Duda(texto(FRASE + ".david"), List.of(new Opcion(CALMA, texto(FRASE + ".calma.david")), new Opcion(DUELE, texto(FRASE + ".duele.david")))),
                deDaniel = new Duda(texto(FRASE + ".daniel"), List.of(new Opcion(CALMA, texto(FRASE + ".calma.daniel")), new Opcion(DUELE, texto(FRASE + ".duele.daniel"))));
        return Escena.de("quinto.discusion",
                toma(dos, 16, "filo.1.daniel").negro(12, 0).alEmpezar(m -> {
                    enfrente(m, s);
                    trueno(m, 0.6F);
                }),
                Paso.secreto(FRASE, DUELE, Map.of(SEPULTURERO, deDaniel, CAMPANERO, deDavid)).pesa(d -> ambos.test(d) ? 6 : ninguno.test(d) ? -8 : -4).con(Vista.de(dos)),
                toma(aDavid, 18, "filo.2.david").cuando(calmaEl),
                toma(aDavid, 18, "filo.3.david").cuando(dueleEl),
                toma(aDaniel, 20, "filo.4.daniel").cuando(calmaYo),
                toma(aDaniel, 16, "filo.5.daniel").cuando(dueleYo),
                // esa palabra los hiela a los dos, y ninguno sabe por qué al otro también
                toma(dos, 20, "filo.6.urraca").cuando(dueleYo).alEmpezar(m -> {
                    sonarles(m, SoundEvents.BELL_RESONATE, 1, 0.5F);
                    sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.6F);
                    for (Hermano h : DOS) motas(m, h, ParticleTypes.WHITE_ASH, s.p(0, 1.4, 0), 40, 1.6, 0.8, 0.02);
                }),
                // la tierra se abre igual
                Paso.toma(56).con(Vista.de(piedra)).alEmpezar(m -> {
                    trueno(m, 0.5F);
                    sonarles(m, SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
                    Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 6), 1);
                }).al(18, m -> sonarles(m, SoundEvents.DEEPSLATE_BREAK, 2, 0.5F)).al(30, m -> Efecto.en(m.mundo, Efecto.Clase.PISOTON, s.p(0, 0, 14), 1)),
                toma(aDavid, 10, "filo.7.david").cuando(ambos),
                toma(aDaniel, 24, "filo.8.daniel").cuando(ambos),
                toma(aDavid, 12, "filo.9.david").cuando(ninguno).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.2, 0, -5, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 5, 8);
                }),
                toma(aDaniel, 34, "filo.10.daniel").cuando(ninguno),
                // al que ha tendido la mano se lo traga el agua, y el otro lo busca
                chapuzon(s, "filo.11.daniel", CAMPANERO, SEPULTURERO).cuando(caeEl),
                rescate(s, suelo, CAMPANERO, SEPULTURERO).cuando(caeEl),
                fuera(s, aDaniel, 8, "filo.12.daniel").cuando(caeEl),
                toma(aDavid, 24, "filo.13.david").cuando(caeEl),
                chapuzon(s, "filo.14.david", SEPULTURERO, CAMPANERO).cuando(caeYo),
                rescate(s, suelo, SEPULTURERO, CAMPANERO).cuando(caeYo),
                toma(suelo, 16, "filo.15.david").cuando(caeYo),
                fuera(s, aDaniel, 8, "filo.16.daniel").cuando(caeYo),
                toma(aDavid, 24, "filo.17.david").cuando(caeYo),
                Paso.toma(30).negro(0, 10).con(Vista.de(todos)).alEmpezar(m -> {
                    los(m, Movimiento.NINGUNO);
                    s.colocar(m, SEPULTURERO, -1.2, 0, -1.2, 8);
                    s.colocar(m, CAMPANERO, 1.2, 0, 1.2, 8);
                }));
    }

    private static void enfrente(Marcha m, Plato s) {
        s.colocar(m, SEPULTURERO, -1.2, 0, 1.2, 0);
        s.colocar(m, CAMPANERO, 1.2, 0, -1.2, 0);
    }

    /** Todo negro: el agua, y uno que llama. */
    private static Paso chapuzon(Plato s, String llama, Hermano cae, Hermano busca) {
        int t = Lectura.ticks(llama) + 50;
        Paso p = Paso.toma(t).negro(t * 20, 0).con(en(Vista.VACIA, 24, llama)).alEmpezar(m -> sonarles(m, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.6F, 0.5F));
        for (int k = 12; k < t; k += 12) p.al(k, m -> sonarles(m, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 2, 0.5F));
        return p.al(t - 6, m -> {
            sonarles(m, SoundEvents.PLAYER_SPLASH, 1.2F, 0.6F);
            tender(m, s, cae, busca);
        });
    }

    private static void tender(Marcha m, Plato s, Hermano cae, Hermano busca) {
        s.colocar(m, cae, 0, 0, 0, 6);
        s.colocar(m, busca, 1.3, 0.2, 0, 0.2);
        m.representar(cae, Movimiento.DORMIDO);
    }

    private static Paso rescate(Plato s, Plano p, Hermano cae, Hermano busca) {
        return Paso.individual(busca, Mando.mantener(Boton.ACCION, 34)).libre().con(Vista.de(p)).alEmpezar(m -> {
            tender(m, s, cae, busca);
            m.representar(busca, Movimiento.SUJETAR);
            for (Hermano h : DOS) motas(m, h, ParticleTypes.SPLASH, s.p(0, 0.4, 0), 40, 0.7, 0.2, 0.1);
        });
    }

    private static Paso fuera(Plato s, Plano p, int pausa, String frase) {
        return toma(p, pausa, frase).alEmpezar(m -> {
            los(m, Movimiento.NINGUNO);
            enfrente(m, s);
            sonarles(m, SoundEvents.PLAYER_SPLASH, 0.8F, 0.9F);
        });
    }

    // --- 6. Cada uno en su lado ---------------------------------------------------------------------------------------------

    /** Uno, con quien está tras la reja; el otro, con quien ha sacado de la nasa. A la vez, y ninguno sabe lo del otro. */
    private static Escena reja(Circulo c) {
        Plato d = new Plato(c, "locutorio", 0, 0), n = new Plato(c, "nasas", 0, 0);
        Vec3 el = d.p(-8, 0.5, 0), ahogado = n.p(1.3, 0.5, 2.4);
        // se mira a este lado de la reja: apuntando al otro, la cámara la cruza
        Plano entra = d.entre(1.4, 2.2, -3.4, -5.2, 1.5, 0, 0.4, 2, -2.6, -5.2, 1.5, 0), aEl = d.entre(-3.9, 1.7, 1.7, -5.3, 1.65, 1.12, -4.3, 1.7, 1.5, -5.3, 1.65, 1.1), aDavid = d.fijo(-5.2, 1.75, -0.6, -3.6, 1.6, 0), desdeAlli = d.entre(-9.4, 2, 1.7, -6.9, 1.78, 0.97, -9.1, 1.95, 1.4, -6.9, 1.77, 0.84),
                dePie = d.entre(-4.1, 1.7, 1.7, -5.2, 1.7, 1.08, -4.3, 1.7, 1.4, -5.2, 1.72, 0.95);
        Plano llega = n.entre(-3.4, 2.4, -2, 0.4, 1.1, 2, -2.8, 2.2, -1.4, 0.4, 1.1, 2), aEse = n.entre(0.9, 1.7, -0.4, 1.3, 1.25, 2.4, 0.9, 1.6, 0, 1.3, 1.25, 2.4), aDaniel = n.fijo(0.5, 1.6, 2.1, -0.8, 1.5, 0.7), aparta = n.fijo(-2.2, 1.7, 0.9, -0.8, 1.5, 0.7);
        Vecino[] v = new Vecino[2];
        Paso silba = aparte(aEse, desdeAlli, new String[] {"nasa.7.nadie", "nasa.8.ahogado"}, "reja.7.caballero", "reja.8.david");
        for (int i = 0; i < 3; i++) {
            float tono = (float) Math.pow(2, (EscenasCuarto.BAJA[i] - 12) / 12.0);
            silba.al(10 + i * 8, m -> sonarle(m, SEPULTURERO, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.6F, tono));
        }
        Paso seVa = Paso.toma(70).negro(0, 12).con(Vista.de(entra), Vista.de(entra));
        seVa.con(Vista.de(llega), Vista.de(entra)).al(4, m -> {
            for (double h = 0.3; h < 1.8; h += 0.4) Efecto.en(m.mundo, Efecto.Clase.ANIMAS, ahogado.add(0, h, 0), 0.8F);
            sonarle(m, SEPULTURERO, SoundEvents.SOUL_ESCAPE.value(), 1.4F, 0.8F);
            v[1].discard();
            v[0].andar(0.09, d.p(-7, 0, -4), d.p(-8.6, 0, -8));
        });
        for (int i = 0; i < EscenasCuarto.BAJA.length; i++) {
            float tono = (float) Math.pow(2, (EscenasCuarto.BAJA[i] - 12) / 12.0);
            seVa.al(10 + i * 7, m -> sonarle(m, CAMPANERO, SoundEvents.NOTE_BLOCK_FLUTE.value(), 0.6F, tono));
        }
        return Escena.de("quinto.reja",
                Paso.toma(50).negro(12, 0).con(Vista.de(llega), Vista.de(entra)).alEmpezar(m -> {
                    d.colocar(m, CAMPANERO, -3.6, 0, -8, 0);
                    n.colocar(m, SEPULTURERO, -0.8, 0.7, 1.3, 2.4);
                    cosa(c, m, n.p(1.3, 0, 2.4), Blocks.BARREL, 0.8F, 0.5F, 0.8F);
                    v[0] = c.utileria(Compania.vecino(c, Quien.CABALLERO, el, d.p(0, 0, 0), Postura.SENTADO)).soloPara(m.jugador(CAMPANERO));
                    v[1] = c.utileria(Compania.vecino(c, Quien.HOMBRE, ahogado, n.p(-0.8, 0, 0.7), Postura.SENTADO)).soloPara(m.jugador(SEPULTURERO));
                    sonarle(m, CAMPANERO, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.6F);
                    sonarle(m, SEPULTURERO, SoundEvents.PLAYER_SPLASH, 1, 0.8F);
                }),
                aparte(aEse, aEl, new String[] {"nasa.1.ahogado", "nasa.2.daniel"}, "reja.1.caballero", "reja.2.david"),
                aparte(aEse, dePie, new String[] {"nasa.3.ahogado"}, "reja.3.caballero").alEmpezar(m -> {
                    v[0].setPos(d.p(-7.1, 0, 0));
                    v[0].postura(Postura.DE_PIE);
                    sonarle(m, CAMPANERO, SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.6F, 0.5F);
                }),
                aparte(aDaniel, aDavid, new String[] {"nasa.4.daniel"}, "reja.4.david"),
                aparte(aEse, dePie, new String[] {"nasa.5.ahogado"}, "reja.5.caballero"),
                aparte(aDaniel, aDavid, new String[] {"nasa.6.daniel"}, "reja.6.david"),
                silba,
                aparte(aparta, dePie, new String[] {"nasa.9.daniel", "nasa.10.ahogado", "nasa.11.daniel"}, "reja.9.caballero").alEmpezar(m -> n.colocar(m, SEPULTURERO, -0.8, 0.7, -6, 1)),
                seVa);
    }

    // --- 7. Media manzana ------------------------------------------------------------------------------------------------------

    private static Escena reencuentro(Circulo c) {
        Plato s = new Plato(c, "rompeolas", 0, -2);
        Plano todos = s.entre(-0.6, 2.6, -6, 0, 1.4, 0, -0.3, 2.3, -5, 0, 1.4, 0), aDaniel = s.fijo(0.2, 1.65, -1.6, -1.1, 1.45, 0), aDavid = s.fijo(-0.2, 1.75, -1.6, 1.1, 1.6, 0), fruta = s.fijo(0, 1.8, -1.7, 0, 1.15, 0.2), mar = s.entre(0.4, 2, -4.6, 0, 1.6, 6, 0.2, 2.2, -5.4, 0, 1.8, 6);
        boolean firmoEl = c.progreso().es(HAMBRE, CAMPANERO, Paso.CONFESAR), firmoYo = c.progreso().es(PRECIO, SEPULTURERO, Paso.CONFESAR);
        Predicate<Memoria> confiesa = dice(CABALLERO, CAMPANERO, Paso.CONFESAR), cuenta = dice(CABALLERO, CAMPANERO, Paso.CONTAR), lo = confiesa.or(cuenta), calla = dice(CABALLERO, CAMPANERO, Paso.CALLAR), miente = dice(CABALLERO, CAMPANERO, Paso.MENTIR);
        Predicate<Memoria> suyo = lo.and(dice(SITIO, SEPULTURERO, Paso.CONFESAR)), otra = lo.and(dice(SITIO, SEPULTURERO, Paso.CONTAR)), nada = lo.and(dice(SITIO, SEPULTURERO, Paso.CALLAR)), tambien = d -> firmoEl || confiesa.test(d);
        List<Opcion> deDavid = new ArrayList<>(), deDaniel = new ArrayList<>();
        // lo que ya se confesó una vez no se confiesa dos
        for (String q : firmoEl ? List.of(Paso.CONTAR, Paso.CALLAR, Paso.MENTIR) : List.of(Paso.CONFESAR, Paso.CONTAR, Paso.CALLAR, Paso.MENTIR)) deDavid.add(new Opcion(q, texto(CABALLERO + "." + q)));
        for (String q : List.of(firmoYo ? Paso.CONTAR : Paso.CONFESAR, Paso.CALLAR)) deDaniel.add(new Opcion(q, texto(SITIO + "." + q)));
        Display[] f = new Display[2];
        return Escena.de(CABALLERO,
                Paso.toma(46).negro(14, 0).con(Vista.de(mar)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, -8);
                    s.colocar(m, CAMPANERO, 1.1, 0, 1.1, -8);
                }),
                toma(aDavid, 12, "manzana.1.david"),
                toma(aDaniel, 12, "manzana.2.daniel").alEmpezar(m -> enfrente(m, s, 1.1)),
                Paso.toma(40).con(Vista.de(fruta)).alEmpezar(m -> {
                    m.representar(SEPULTURERO, Movimiento.DAR);
                    f[0] = pedazo(c, m, s.p(0, 1.15, 0), 0.42F);
                }).al(18, m -> {
                    f[0].discard();
                    for (int i = 0; i < 2; i++) f[i] = pedazo(c, m, s.p(i == 0 ? -0.2 : 0.2, 1.15, 0), 0.28F);
                    sonarles(m, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.6F);
                    sonarles(m, SoundEvents.GENERIC_EAT, 0.8F, 1);
                }),
                toma(fruta, 6, "manzana.3.david"),
                toma(aDaniel, 6, "manzana.4.daniel"),
                toma(aDavid, 14, "manzana.5.david").alEmpezar(m -> {
                    los(m, Movimiento.DAR);
                    for (Display x : f) if (x != null) x.discard();
                }),
                // se comen en silencio, mirando el agua
                Paso.toma(64).con(Vista.de(mar)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, -8);
                    s.colocar(m, CAMPANERO, 1.1, 0, 1.1, -8);
                }).al(8, m -> muerde(m)).al(22, m -> muerde(m)).al(38, m -> muerde(m)),
                toma(mar, 6, "manzana.6.ines").cuando(CON_ELLA),
                toma(todos, 8, "manzana.7.urraca").cuando(CON_ELLA),
                toma(todos, 20, "manzana.8.ines").cuando(CON_ELLA),
                toma(todos, 20, "manzana.9.urraca").cuando(SIN_ELLA),
                toma(aDaniel, 12, "manzana.10.daniel").alEmpezar(m -> s.colocar(m, SEPULTURERO, -1.1, 0, 1.1, 0)),
                Paso.contar(CABALLERO, Map.of(CAMPANERO, new Duda(texto(CABALLERO), deDavid))).con(Vista.de(todos)),
                toma(aDavid, 14, "manzana.11.david").cuando(cuenta).alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDavid, 8, "manzana.12.david").cuando(confiesa).alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDavid, 24, "manzana.13.david").cuando(confiesa),
                Paso.toma(34).con(Vista.de(aDaniel)).cuando(lo).alEmpezar(m -> sonarles(m, SoundEvents.CANDLE_EXTINGUISH, 1, 0.7F)),
                toma(aDaniel, 12, "manzana.14.urraca").cuando(lo),
                Paso.contar(SITIO, Map.of(SEPULTURERO, new Duda(texto(SITIO), deDaniel))).cuando(lo).con(Vista.de(todos)),
                toma(aDaniel, 16, "manzana.15.daniel").cuando(suyo.and(tambien)),
                toma(aDaniel, 16, "manzana.16.daniel").cuando(suyo.and(tambien.negate())),
                toma(aDaniel, 14, "manzana.17.daniel").cuando(otra),
                toma(aDavid, 10, "manzana.18.david").cuando(suyo.or(otra)),
                toma(aDaniel, 18, "manzana.19.daniel").cuando(suyo.or(otra)),
                toma(aDavid, 24, "manzana.20.david").cuando(suyo.or(otra)),
                toma(aDaniel, 12, "manzana.21.daniel").cuando(nada),
                toma(aDavid, 14, "manzana.22.david").cuando(nada),
                toma(aDaniel, 22, "manzana.23.daniel").cuando(nada),
                toma(aDavid, 8, "manzana.24.david").cuando(calla).alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDaniel, 6, "manzana.25.daniel").cuando(calla),
                toma(aDavid, 6, "manzana.26.david").cuando(calla),
                toma(aDaniel, 24, "manzana.27.daniel").cuando(calla),
                toma(aDavid, 8, "manzana.28.david").cuando(miente).alEmpezar(m -> enfrente(m, s, 1.1)),
                toma(aDaniel, 14, "manzana.29.daniel").cuando(miente),
                toma(aDavid, 26, "manzana.30.david").cuando(miente),
                Paso.toma(36).negro(0, 14).con(Vista.de(mar)).alEmpezar(m -> {
                    s.colocar(m, SEPULTURERO, -1.1, 0, -1.1, 8);
                    s.colocar(m, CAMPANERO, 1.1, 0, 1.1, 8);
                }));
    }

    private static void enfrente(Marcha m, Plato s, double a) {
        s.colocar(m, SEPULTURERO, -a, 0, a, 0);
        s.colocar(m, CAMPANERO, a, 0, -a, 0);
    }

    private static Display pedazo(Circulo c, Marcha m, Vec3 p, float talla) { return c.utileria(Atrezo.alumbrar(Atrezo.objeto(m.mundo, p, new ItemStack(Items.APPLE), new Quaternionf(), talla), 12)); }

    private static void muerde(Marcha m) { sonarles(m, SoundEvents.GENERIC_EAT, 0.6F, 0.9F); }
}
