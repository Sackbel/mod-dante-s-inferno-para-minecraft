package com.nueveabismos.juego;

import static com.nueveabismos.escena.Lectura.en;
import static com.nueveabismos.escena.Lectura.toma;
import static com.nueveabismos.juego.Hermano.CAMPANERO;
import static com.nueveabismos.juego.Hermano.SEPULTURERO;
import static com.nueveabismos.juego.Prologo.gesto;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.escena.Voces;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Guion técnico de las escenas del prólogo. Los textos están en los archivos de idioma, bajo {@code dialogo}. */
final class EscenasPrologo {
    private static final double TX = Hondovalle.TX, TZ = Hondovalle.TZ, FX = Hondovalle.FX, FZ = Hondovalle.FZ;
    /** Tiempo a oscuras para que llegue el trozo de mundo al que se ha saltado. */
    private static final int CARGA = 34;
    private final Prologo m;
    private Display ataud;

    EscenasPrologo(Prologo m) { this.m = m; }

    private Vec3 p(double x, double y, double z) { return m.p(x, y, z); }
    private Plano fijo(double... c) { return Plano.fijo(p(c[0], c[1], c[2]), p(c[3], c[4], c[5])); }
    private Plano entre(double... c) { return Plano.entre(p(c[0], c[1], c[2]), p(c[3], c[4], c[5]), p(c[6], c[7], c[8]), p(c[9], c[10], c[11])); }

    /** Todo a oscuras: el fundido no llega a abrirse. */
    private static Paso negro(int ticks) { return Paso.toma(ticks).negro(ticks * 20, 0); }

    private void suena(double x, double y, double z, SoundEvent s, float volumen, float tono) { m.sonido(x, y, z, s, volumen, tono); }

    private void colocar(Marcha e, Hermano h, Vec3 donde, double miraX, double miraZ) { e.colocar(h, m.p(donde), p(miraX, donde.y, miraZ)); }

    // --- 1. Entierro ------------------------------------------------------------------------------

    /** A oscuras, pala y campana se turnan; la imagen se abre con los dos en su sitio. */
    Escena inicio() {
        return Escena.de("prologo.inicio",
                negro(150).con(Vista.VACIA.titulo(Component.translatable("nivel.nueveabismos.prologo")))
                        .al(20, e -> pala()).al(48, e -> toque()).al(80, e -> pala()).al(108, e -> toque()),
                Paso.toma(110).negro(30, 0).con(Vista.de(entre(-24, 9, 13, -8, 11, 8, -21.5, 6.8, 9.5, -14, 7, 5)))
                        .al(12, e -> gesto(e.jugador(SEPULTURERO), Movimiento.CAVAR)).al(19, e -> pala()).al(48, e -> gesto(e.jugador(CAMPANERO), Movimiento.TIRAR)).al(54, e -> toque())
                        .al(74, e -> gesto(e.jugador(SEPULTURERO), Movimiento.CAVAR)).al(81, e -> pala()),
                Paso.toma(80).negro(0, 10).con(Vista.de(entre(-1.5, 23.5, 16.5, 4.5, 21.6, 11.5, -2.5, 23, 13.5, 4.5, 21.8, 11.5)))
                        .al(10, e -> gesto(e.jugador(CAMPANERO), Movimiento.TIRAR)).al(16, e -> toque()));
    }

    private void pala() {
        m.sonarles(SoundEvents.SHOVEL_FLATTEN, 1, 0.7F);
        m.sonarles(SoundEvents.ROOTED_DIRT_BREAK, 1, 0.6F);
    }

    private void toque() {
        m.campanada(0.9F, true);
        m.ladear(-16, 6);
    }

    Escena entierro() {
        Plano corro = entre(-24.5, 8.4, 11, -17, 5.6, 3, -23, 7.6, 10, -17, 5.6, 3), ellos = fijo(-18.6, 6.7, 3.6, -16.4, 6.4, 6.6), cura = fijo(-18.2, 6.8, 5.6, -21.4, 6.3, 4.4);
        return Escena.de("prologo.entierro",
                negro(CARGA).alEmpezar(this::reunir),
                Paso.toma(130).negro(16, 0).con(en(Vista.de(corro), 24, "entierro.1.beltran"))
                        .al(20, e -> Atrezo.mover(ataud, ATAUD.add(0, -1.05F, 0, new Vector3f()), new Quaternionf(), ATAUD_TALLA, 80)).al(30, e -> suena(TX + 1, 5, TZ, SoundEvents.LEASH_KNOT_PLACE, 1.4F, 0.6F)),
                toma(ellos, 14, "entierro.2.daniel", "entierro.3.david"),
                toma(cura, 10, "entierro.4.beltran"),
                toma(fijo(-19, 6.6, 4.4, -15.6, 6.6, 6.3), 10, "entierro.5.david"),
                toma(cura, 16, "entierro.6.beltran"),
                negro(30).alEmpezar(this::cubrir).al(6, e -> pala()).al(18, e -> pala()),
                Paso.toma(76).negro(14, 0).con(Vista.de(entre(-20.4, 6.1, 7.8, -17.6, 5.9, 5, -19.8, 5.9, 7, -17.6, 5.9, 4.8)))
                        .al(14, e -> gesto(e.jugador(SEPULTURERO), Movimiento.INCLINARSE)).al(44, e -> {
                            m.moneda(Prologo.CAMINO);
                            suena(TX + 1.5, 6, TZ + 0.5, SoundEvents.CHAIN_PLACE, 0.8F, 1.7F);
                        }),
                toma(fijo(-16.6, 6.3, 2.4, -17.4, 6.3, 5.6), 8, "entierro.7.daniel"),
                toma(fijo(-18.6, 6.7, 3.4, -16.4, 6.4, 6.6), 20, "entierro.8.david", "entierro.9.daniel"),
                Paso.toma(24).negro(0, 20));
    }

    private static final Vector3f ATAUD = new Vector3f(-1.15F, 0, -0.35F), ATAUD_TALLA = new Vector3f(2.3F, 0.55F, 0.7F);

    private void reunir(Marcha e) {
        m.tumba(2);
        colocar(e, SEPULTURERO, new Vec3(-17.5, 5, 6.3), -17.5, 3);
        colocar(e, CAMPANERO, new Vec3(-15.9, 5, 6.4), -17, 3);
        m.trasladar(Quien.BELTRAN, new Vec3(-21.3, 5, 4.5), -90, Postura.LEYENDO);
        Quien[] fila = {Quien.HOMBRE, Quien.MENCIA, Quien.GIL, Quien.SANCHA, Quien.NINO, Quien.NINA, Quien.MUJER};
        for (int i = 0; i < fila.length; i++) m.trasladar(fila[i], new Vec3(-21.2 + i * 1.15 - (i == 5 ? 0.3 : 0), 5, 0.7 + (i % 2) * 0.35), -20 + i * 7, Postura.DE_PIE);
        m.trasladar(Quien.INES, new Vec3(-13.7, 5, 3.4), 80, Postura.DE_PIE);
        m.trasladar(Quien.VIEJO1, new Vec3(-13.2, 5, 4.7), 92, Postura.DE_PIE);
        m.trasladar(Quien.VIEJO2, new Vec3(-13.3, 5, 6), 104, Postura.DE_PIE);
        m.trasladar(Quien.PERRO, new Vec3(-14.7, 5, 2.4), 50, Postura.SENTADO);
        ataud = m.objeto(Atrezo.bloque(m.mundo(), p(TX + 1.5, 4.6, TZ + 0.5), Blocks.DARK_OAK_PLANKS.defaultBlockState(), ATAUD, ATAUD_TALLA));
    }

    /** Se han ido todos. */
    private void cubrir(Marcha e) {
        ataud.discard();
        m.tumba(3);
        double[][] lejos = {{-7, 19}, {-6.2, 18}, {-8, 18.2}};
        Quien[] rezagados = {Quien.VIEJO1, Quien.VIEJO2, Quien.BELTRAN};
        for (Quien q : Quien.values()) if (m.puesto(q) != null) m.trasladar(q, new Vec3(12, 5, 24), -90, Postura.DE_PIE);
        for (int i = 0; i < lejos.length; i++) m.trasladar(rezagados[i], new Vec3(lejos[i][0], 5, lejos[i][1]), -90, Postura.DE_PIE);
    }

    // --- 2. La casa ---------------------------------------------------------------------------------

    Escena cena() {
        Vec3 david = Hondovalle.SILLA_DAVID, daniel = Hondovalle.SILLA_DANIEL;
        Plano mesa = entre(2.6, 3.6, 182.4, 7, 2.5, 179.5, 3, 3.3, 181.8, 7, 2.5, 179.5), aDaniel = fijo(7.9, 2.9, 178.3, 6.5, 2.25, 181.5), aDavid = fijo(5.6, 2.9, 180.8, 7.5, 2.25, 177.5);
        Plano camas = fijo(12.2, 3.2, 180.8, 10.5, 1.8, 185), cerca = entre(12.3, 3.2, 182.6, 10.9, 1.9, 185.2, 12.2, 3, 183.1, 10.9, 1.9, 185.2);
        return Escena.de("prologo.cena",
                negro(CARGA).alEmpezar(e -> {
                    colocar(e, CAMPANERO, david, 6.5, 181);
                    colocar(e, SEPULTURERO, daniel, 6.8, 178);
                    for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.SENTADO);
                    m.objeto(Atrezo.objeto(m.mundo(), p(5.4, 2.03, 179.6), new ItemStack(Items.BREAD), new Quaternionf().rotateX((float) Math.PI / 2), 0.55F));
                    for (double[] c : new double[][] {{7.5, 179.2}, {6.6, 179.85}}) m.objeto(Atrezo.objeto(m.mundo(), p(c[0], 2.12, c[1]), new ItemStack(Items.BOWL), new Quaternionf().rotateX(0.9F), 0.4F));
                }),
                toma(mesa, 30, "cena.1.daniel").negro(16, 0),
                toma(aDavid, 16, "cena.2.david"),
                toma(aDaniel, 8, "cena.3.daniel"),
                toma(aDavid, 8, "cena.4.david"),
                toma(aDaniel, 8, "cena.5.daniel"),
                toma(aDavid, 8, "cena.6.david"),
                Paso.cadaUno(Mando.pulsar(Boton.GOLPE), Mando.pulsar(Boton.GOLPE)).libre().carrera("prologo.friega").con(Vista.de(fijo(3.3, 3.6, 180.7, 7, 2.45, 179.4))),
                Paso.toma(14).con(Vista.de(fijo(3.3, 3.6, 180.7, 7, 2.45, 179.4))).alEmpezar(e -> {
                    suena(6, 2, 179, SoundEvents.WOOD_HIT, 2, 0.6F);
                    suena(6, 2, 179, SoundEvents.WOOD_PLACE, 1.6F, 0.7F);
                }),
                toma(aDaniel, 8, "cena.7.daniel").cuando(d -> d.es("prologo.friega", "sepulturero")),
                toma(aDavid, 12, "cena.8.david").cuando(d -> d.es("prologo.friega", "sepulturero")),
                toma(aDavid, 8, "cena.9.david").cuando(d -> d.es("prologo.friega", "campanero")),
                toma(aDaniel, 12, "cena.10.daniel").cuando(d -> d.es("prologo.friega", "campanero")),
                Paso.toma(24).negro(0, 20).con(Vista.de(fijo(3, 3.3, 181.8, 7, 2.5, 179.5))),
                negro(24).alEmpezar(e -> {
                    e.colocar(SEPULTURERO, m.p(Hondovalle.CAMA_DANIEL), p(11.5, 1.5, 180));
                    gesto(e.jugador(SEPULTURERO), Movimiento.DESPIERTO);
                    e.colocar(CAMPANERO, p(10.15, 1, 184.7), p(11.6, 1, 185.2));
                    gesto(e.jugador(CAMPANERO), Movimiento.NINGUNO);
                }),
                toma(camas, 24, "arropar.1.david", "arropar.2.daniel").negro(14, 0),
                Paso.individual(CAMPANERO, Mando.mantener(Boton.ACCION, 26)).libre().con(Vista.de(camas)),
                Paso.toma(44).con(Vista.de(camas)).alEmpezar(e -> {
                    gesto(e.jugador(CAMPANERO), Movimiento.INCLINARSE);
                    gesto(e.jugador(SEPULTURERO), Movimiento.DORMIDO);
                    suena(11, 1, 185, SoundEvents.WOOL_PLACE, 1, 0.8F);
                }),
                // la mano junto a la boca, sin una palabra
                Paso.toma(80).con(Vista.de(cerca)).alEmpezar(e -> gesto(e.jugador(CAMPANERO), Movimiento.INCLINARSE)),
                toma(fijo(11.6, 2.5, 183.2, 10, 2.5, 184.9), 12, "arropar.3.david"),
                toma(cerca, 30, "arropar.4.daniel"),
                Paso.toma(30).negro(0, 26).con(Vista.de(cerca)));
    }

    // --- 3. La noche -----------------------------------------------------------------------------------

    Escena noche() {
        Plano dos = entre(10, 4.6, 181.4, 10, 1.4, 185, 10, 4, 182.2, 10, 1.4, 185), daniel = fijo(10.8, 3.2, 184.2, 11.5, 1.8, 185.4), david = fijo(9.2, 3.2, 184.2, 8.5, 1.8, 185.4);
        int[] c = Hondovalle.CUARTO;
        double bx = (c[0] + c[3]) / 2.0 + 0.5, by = c[1] + 6.5, bz = (c[2] + c[5]) / 2.0 + 0.5;
        return Escena.de("prologo.noche",
                negro(60).alEmpezar(e -> {
                    acostar(e);
                    for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.DORMIDO);
                }),
                Paso.toma(110).negro(40, 0).con(Vista.de(dos)).al(80, e -> m.campanada(0.8F, true)).al(90, e -> {
                    for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.DESPIERTO);
                }),
                toma(daniel, 24, "campana.1.daniel"),
                toma(david, 16, "campana.2.david"),
                Paso.toma(60).con(Vista.de(david)).al(20, e -> m.campanada(0.8F, true)),
                toma(daniel, 50, "campana.3.daniel"),
                negro(CARGA + 16).alEmpezar(e -> {
                    // hay que estar cerca para que la torre exista; se espera dentro, donde nadie los ve
                    colocar(e, SEPULTURERO, new Vec3(13, 5, 0), 14, 5);
                    colocar(e, CAMPANERO, new Vec3(15, 5, 0), 14, 5);
                    m.ladear(0, 1);
                }),
                Paso.toma(170).negro(20, 0).con(Vista.de(entre(-15, 19, 22.5, 4.4, 22.8, 11.5, -3.6, 23.6, 16, 4.4, 22.8, 11.5)))
                        .al(24, e -> doblar()).al(32, e -> m.ladear(9, 9)).al(44, e -> m.ladear(0, 8))
                        .al(84, e -> doblar()).al(92, e -> m.ladear(9, 9)).al(104, e -> m.ladear(0, 8))
                        .al(140, e -> doblar()).al(148, e -> m.ladear(9, 9)).al(160, e -> m.ladear(0, 8)),
                Paso.toma(80).negro(0, 14).con(Vista.de(fijo(6.4, 21.9, 13.5, 3.4, 22.1, 11.4))).al(20, e -> doblar()).al(28, e -> m.ladear(9, 9)).al(40, e -> m.ladear(0, 8)),
                negro(CARGA + 10).alEmpezar(this::acostar).al(20, e -> m.asegurar()),
                Paso.toma(120).negro(16, 0).con(Vista.de(entre(14.2, 3.6, 102.6, 17.8, 1.8, 105.8, 13.6, 3.4, 103.4, 17.6, 2, 105.6)))
                        .al(18, e -> m.campanada(0.6F, true)).al(38, e -> levantar(Quien.SANCHA)).al(46, e -> levantar(Quien.NINO)).al(50, e -> levantar(Quien.NINA)),
                Paso.toma(90).negro(0, 16).con(Vista.de(fijo(0.8, 2.7, 143.3, 4.1, 2.3, 145.6))).al(10, e -> m.campanada(0.6F, true)).al(26, e -> levantar(Quien.MENCIA)),
                negro(CARGA).alEmpezar(e -> {
                    acostar(e);
                    for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.DESPIERTO);
                    m.objeto(Atrezo.bloque(m.mundo(), p(bx, by, bz), Registros.CAMPANA.get().defaultBlockState(), new Vector3f(-1.5F, -3, -1.5F), new Vector3f(3)));
                    // el badajo: vástago y maza
                    var hierro = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                    m.objeto(Atrezo.bloque(m.mundo(), p(bx, by, bz), hierro, new Vector3f(-0.16F, -4.6F, -0.16F), new Vector3f(0.32F, 2.6F, 0.32F)));
                    m.objeto(Atrezo.bloque(m.mundo(), p(bx, by, bz), hierro, new Vector3f(-0.52F, -5.4F, -0.52F), new Vector3f(1.04F, 0.9F, 1.04F)));
                    rayas(0);
                }),
                // cada uno ve lo suyo, y dura lo mismo para los dos
                Paso.toma(100).negro(14, 0).con(Vista.de(entre(11.6, 3.8, 180, 9, 1.1, 182, 11.2, 3.5, 180.3, 9, 1.1, 182)),
                                Vista.de(entre(bx, by - 5, bz - 4.2, bx, by - 4.2, bz, bx, by - 5, bz - 2.6, bx, by - 4.8, bz)))
                        .al(24, e -> {
                            rayas(1);
                            letras(bx, by - 5.12, bz - 0.56);
                            Voces.decir(e.jugador(SEPULTURERO), "vision.1.nadie");
                            e.jugador(SEPULTURERO).playNotifySound(SoundEvents.ROOTED_DIRT_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.5F);
                            e.jugador(CAMPANERO).playNotifySound(SoundEvents.SOUL_ESCAPE.value(), net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.5F);
                        }).al(60, e -> {
                            rayas(2);
                            if (palabra != null) palabra.discard();
                        }),
                negro(40));
    }

    private void acostar(Marcha e) {
        e.colocar(CAMPANERO, m.p(Hondovalle.CAMA_DAVID), p(8.5, 1.5, 180));
        e.colocar(SEPULTURERO, m.p(Hondovalle.CAMA_DANIEL), p(11.5, 1.5, 180));
        for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.DESPIERTO);
    }

    private void doblar() {
        m.campanada(1, true);
        m.ladear(-16, 7);
    }

    /** Se pone de pie sin despertarse, junto a la cama. */
    private void levantar(Quien q) { m.posar(q, Postura.EN_VELA); }

    private Display palabra;
    private final Display[] borde = new Display[4];

    private void letras(double x, double y, double z) {
        palabra = m.objeto(Atrezo.letrero(m.mundo(), p(x, y, z), Component.translatable("escena.nueveabismos.badajo"), 180, 1.1F, 0xD8B060));
    }

    /** El borde de una fosa sobre el suelo de tierra. 0: aún nada; 1: se dibuja; 2: se borra. */
    private void rayas(int que) {
        double[][] r = {{7.6, 181.4, 2.4, 0}, {10, 181.4, 0, 1.2}, {10, 182.6, -2.4, 0}, {7.6, 182.6, 0, -1.2}};
        for (int i = 0; i < r.length; i++) {
            float dx = (float) r[i][2], dz = (float) r[i][3];
            if (que == 0) borde[i] = m.objeto(Atrezo.bloque(m.mundo(), p(r[i][0], 1.005, r[i][1]), Blocks.BLACK_CONCRETE.defaultBlockState(), new Vector3f(), new Vector3f(0.001F)));
            else if (borde[i] != null) {
                Vector3f talla = que == 1 ? new Vector3f(dx == 0 ? 0.07F : dx, 0.012F, dz == 0 ? 0.07F : dz) : new Vector3f(dx == 0 ? 0.07F : dx, 0.0001F, dz == 0 ? 0.07F : dz).mul(0.001F);
                Atrezo.mover(borde[i], new Vector3f(), new Quaternionf(), talla, que == 1 ? 30 : 16);
            }
        }
    }

    // --- 4. La fosa --------------------------------------------------------------------------------------

    Escena fosa() {
        Vec3 junto = new Vec3(FX + 3.9, 5, FZ + 0.4), otro = new Vec3(FX + 3.9, 5, FZ + 1.8);
        Plano hoyo = entre(FX + 6.5, 9, FZ + 6, FX + 1.5, 4.6, FZ + 1, FX + 4.6, 8.2, FZ + 3.6, FX + 1.5, 4, FZ + 1), losa = fijo(FX + 2.6, 6.2, FZ + 1.1, FX - 0.5, 5.8, FZ + 1);
        Plano aDavid = fijo(FX + 1.6, 6.7, FZ + 1.9, junto.x, 6.55, junto.z), aDaniel = fijo(FX + 1.6, 6.5, FZ + 0.3, otro.x, 6.45, otro.z), ambos = fijo(FX + 0.6, 6.4, FZ + 3.4, junto.x, 6.3, FZ + 1.1);
        return Escena.de("prologo.fosa",
                negro(20).alEmpezar(e -> {
                    colocar(e, CAMPANERO, junto, FX, FZ + 1);
                    colocar(e, SEPULTURERO, otro, FX, FZ + 1);
                }),
                Paso.toma(90).negro(16, 0).con(Vista.de(hoyo)),
                Paso.toma(50).con(Vista.de(losa)),
                toma(aDavid, 14, "fosa.1.david"),
                toma(aDaniel, 26, "fosa.2.daniel"),
                Paso.toma(110).con(Vista.de(entre(FX + 3.2, 6.6, FZ + 1, FX + 1.3, 2, FZ + 1, FX + 2.4, 5.2, FZ + 1, FX + 1.4, 0, FZ + 1)))
                        .al(10, e -> rezo(1)).al(24, e -> rezo(1.4F)).al(36, e -> rezo(1.8F)).al(48, e -> rezo(2.2F)).al(58, e -> rezo(2.6F)).al(68, e -> rezo(3)).al(78, e -> rezo(3)).al(88, e -> rezo(3)).al(98, e -> rezo(3)),
                toma(aDaniel, 12, "fosa.3.daniel"),
                toma(aDavid, 16, "fosa.4.david").al(40, e -> rezo(1)),
                negro(50).alEmpezar(e -> {
                    m.armar();
                    colocar(e, CAMPANERO, new Vec3(FX + 9, 5, FZ + 3.4), FX + 3, FZ + 1.4);
                }).al(8, e -> suena(4, 22, 11, SoundEvents.ANVIL_LAND, 6, 0.4F)).al(22, e -> suena(4, 22, 11, SoundEvents.CHAIN_BREAK, 6, 0.5F)).al(30, e -> suena(4, 20, 11, SoundEvents.BELL_BLOCK, 5, 0.4F)),
                Paso.toma(60).negro(16, 0).con(Vista.de(entre(FX + 6.4, 5.5, FZ + 4.4, FX + 9, 6.2, FZ + 3.4, FX + 6.2, 5.7, FZ + 4.6, FX + 9, 6.4, FZ + 3.4))),
                Paso.toma(6).con(Vista.de(ambos)).alEmpezar(e -> {
                    colocar(e, CAMPANERO, junto, FX, FZ + 1);
                    colocar(e, SEPULTURERO, otro, junto.x, junto.z);
                }),
                toma(ambos, 14, "fosa.5.daniel", "fosa.6.david"),
                toma(aDavid, 12, "fosa.7.david"),
                toma(aDaniel, 24, "fosa.8.daniel").al(20, e -> rezo(1)),
                Paso.aLaVez(Mando.mantener(Boton.ACCION, 40)).libre().siUnoSolo(this::frenar)
                        .con(Vista.de(entre(FX - 2.6, 7.8, FZ + 4.8, FX + 2.8, 5.4, FZ + 1, FX - 1.4, 7, FZ + 3.8, FX + 2.8, 5.6, FZ + 1))).alEmpezar(e -> colocar(e, SEPULTURERO, otro, FX, FZ + 1)),
                Paso.toma(16).negro(0, 6).con(Vista.de(fijo(FX - 1.4, 7, FZ + 3.8, FX + 2.4, 4.6, FZ + 1))).alEmpezar(e -> {
                    colocar(e, CAMPANERO, new Vec3(FX + 1.9, 4.4, FZ + 0.45), FX, FZ + 0.45);
                    colocar(e, SEPULTURERO, new Vec3(FX + 1.7, 4.4, FZ + 1.5), FX, FZ + 1.5);
                    for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) gesto(e.jugador(h), Movimiento.CAER);
                }),
                negro(CARGA + 10).alEmpezar(e -> {
                    m.ambiente(Ambiente.SIMA);
                    sostener(e);
                }).al(CARGA, this::sostener),
                Paso.toma(120).negro(16, 0).con(Vista.de(tras(0.9, 5.6, 2.2, 0.9, -3, -0.6, -2.4, 3.6, 2.8, 0.9, 0.4, -0.2))),
                Paso.toma(110).negro(0, 24).con(Vista.de(tras(3.4, -4.6, 2.6, 0.9, 1.4, 0, 2.6, -6, 1.6, 0.9, 2, 0)).titulo(Component.translatable("escena.nueveabismos.titulo"))),
                negro(20));
    }

    /** Plano que cae con ellos. */
    private Plano tras(double... c) {
        int quien = m.todos().stream().filter(j -> Hermano.de(j) == SEPULTURERO).findFirst().map(ServerPlayer::getId).orElse(-1);
        return Plano.entre(new Vec3(c[0], c[1], c[2]), new Vec3(c[3], c[4], c[5]), new Vec3(c[6], c[7], c[8]), new Vec3(c[9], c[10], c[11])).con(quien);
    }

    private void rezo(float volumen) { m.murmullo(p(FX + 1.5, 2, FZ + 1), volumen); }

    /** Uno solo no salta: el otro lo agarra del cuello. */
    private void frenar(Marcha e, Hermano quien) {
        Hermano otro = quien == SEPULTURERO ? CAMPANERO : SEPULTURERO;
        ServerPlayer a = e.jugador(quien), b = e.jugador(otro);
        e.colocar(otro, b.position(), a.position());
        e.representar(otro, Movimiento.SUJETAR);
        suena(FX + 3.9, 6, FZ + 1, SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.8F);
        String frase = quien == SEPULTURERO ? "solo.1.david" : "solo.2.daniel";
        Voces.decir(a, frase);
        Voces.decir(b, frase);
    }

    /** Arriba del todo. Se repite al acabar el negro, porque mientras tanto ya van cayendo. */
    private void sostener(Marcha e) {
        int[] s = Hondovalle.SIMA;
        colocar(e, CAMPANERO, new Vec3(s[0] + 1.6, Hondovalle.SIMA_ALTA, s[1] + 0.5), s[0], s[1] - 4);
        colocar(e, SEPULTURERO, new Vec3(s[0] - 0.2, Hondovalle.SIMA_ALTA, s[1] + 0.9), s[0] + 1, s[1] - 4);
        for (Hermano h : new Hermano[] {CAMPANERO, SEPULTURERO}) {
            Prologo.caer(e.jugador(h));
            gesto(e.jugador(h), Movimiento.CAER);
        }
    }
}
