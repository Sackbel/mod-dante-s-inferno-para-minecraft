package com.nueveabismos.juego;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.Registros;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.Vecino;
import com.nueveabismos.entidad.Vecino.Postura;
import com.nueveabismos.entidad.Vecino.Quien;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso.Boton;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Lo que pasa antes del primer nivel. Aquí no se pelea. Las escenas están en {@link EscenasPrologo}. */
public final class Prologo extends Mapa {
    public static final int ENTIERRO = 0, CAMINO = 1, CASA = 2, NOCHE = 3, ALBA = 4, FOSA = 5;
    /** Paletadas y toques que hacen falta. */
    public static final int PALADAS = 12, TOQUES = 10;
    /** Tras una paletada, tiempo en que un toque va a compás. */
    private static final int COMPAS = 24, ENTRE_PALADAS = 20, ENTRE_TOQUES = 16;
    private static final double OIR = 10, JUNTOS = 18, VISTA = 100, LEJOS = 24;
    public static final float GRAVEDAD_CAIDA = 0.02F;
    private static final ResourceLocation CAIDA = NueveAbismos.id("caida");
    private static final Vec3 CAVADOR = new Vec3(-17.5, 5, 5.9), CAMPANERO = new Vec3(4.6, 20, 11.5);

    /** Un vecino y el sitio que le toca. Si su trozo del mundo se descarga, vuelve a aparecer en él. */
    static final class Puesto {
        final Quien quien;
        Vec3 donde;
        float giro;
        Postura postura;
        boolean vela;
        Vecino e;

        Puesto(Quien quien, Vec3 donde, float giro, Postura postura) {
            this.quien = quien;
            this.donde = donde;
            this.giro = giro;
            this.postura = postura;
        }
    }

    /** Conversación que salta al pasar. {@code quien}: el vecino que la tiene, o null. */
    private record Encuentro(String id, Vec3 donde, Quien quien, String... frases) {}

    final Hondovalle pueblo;
    private final Map<Quien, Puesto> puestos = new EnumMap<>(Quien.class);
    private final List<Entity> objetos = new ArrayList<>();
    Display campana, soga;
    private List<Encuentro> encuentros = List.of();
    /** Dónde es la conversación que suena, o null. */
    private Vec3 charla;
    private boolean presentado, armados, faenando;
    private int paladas, toques, ultimaPalada, ultimoToque, fallos, broma, mofa, corro;
    private Ambiente ambiente = Ambiente.TARDE;
    private final EscenasPrologo escenas;

    public Prologo(ServerLevel mundo, BlockPos origen, Progreso progreso, Supplier<List<ServerPlayer>> jugadores) {
        super(mundo, origen, progreso, jugadores);
        pueblo = new Hondovalle(mundo, origen);
        escenas = new EscenasPrologo(this);
    }

    // --- Datos del mapa ---------------------------------------------------------------------------

    @Override protected int inicio(int zona) { return 110; }
    @Override protected int ultima() { return FOSA; }
    @Override public boolean armados() { return false; }
    @Override public Ambiente ambiente() { return ambiente; }
    @Override protected boolean oleada(int numero) { return false; }
    @Override protected void peleaGanada(List<ServerPlayer> todos) {}

    @Override
    public ItemStack enMano(Hermano h) {
        if (armados) return h == Hermano.NINGUNO ? ItemStack.EMPTY : h.arma.objeto().getDefaultInstance();
        return zona() == ENTIERRO && h == Hermano.SEPULTURERO ? new ItemStack(Items.IRON_SHOVEL) : ItemStack.EMPTY;
    }

    @Override
    protected Vec3 puntoDeControl(ServerPlayer j) {
        int lado = Hermano.de(j) == Hermano.SEPULTURERO ? 1 : 0;
        return p(switch (zona()) {
            case ENTIERRO -> Hermano.de(j) == Hermano.CAMPANERO ? CAMPANERO : Hermano.de(j) == Hermano.SEPULTURERO ? CAVADOR : new Vec3(-12.5, 5, 9.5);
            case CAMINO -> new Vec3(-8, 5, 17.5 + lado * 1.5);
            case CASA -> new Vec3(5.6 + lado * 1.6, 1, 170.5);
            case NOCHE, ALBA -> new Vec3(lado == 1 ? 10.5 : 9.5, 1, 182.3);
            default -> new Vec3(-7, 5, 17.5 + lado * 1.5);
        });
    }

    @Override
    protected float giroDeControl(ServerPlayer j) {
        return switch (zona()) {
            case ENTIERRO -> Hermano.de(j) == Hermano.CAMPANERO ? 90 : 180;
            case CAMINO -> -90;
            case CASA -> 0;
            case NOCHE, ALBA -> 180;
            default -> 90;
        };
    }

    Vec3 p(double x, double y, double z) { return local(x, y, z); }
    Vec3 p(Vec3 v) { return local(v.x, v.y, v.z); }
    ServerLevel mundo() { return mundo; }
    List<ServerPlayer> todos() { return jugadores.get(); }

    /** Sobre el suelo de esa columna. */
    private Vec3 en(double x, double z) { return new Vec3(x, pueblo.alto((int) Math.floor(x), (int) Math.floor(z)) + 1, z); }

    // --- Vecinos y objetos --------------------------------------------------------------------------

    private void puesto(Quien q, Vec3 donde, float giro, Postura postura) { puestos.put(q, new Puesto(q, donde, giro, postura)); }

    Puesto puesto(Quien q) { return puestos.get(q); }

    /** El vecino, aunque haya que volver a traerlo; null si en esta zona no sale. */
    public Vecino vecino(Quien q) {
        Puesto s = puestos.get(q);
        if (s == null) return null;
        if (s.e == null || s.e.isRemoved()) {
            s.e = Registros.VECINO.get().create(mundo);
            s.e.quien(q);
            Vec3 d = p(s.donde);
            s.e.moveTo(d.x, d.y, d.z, s.giro, 0);
            s.e.setYBodyRot(s.giro);
            s.e.setYHeadRot(s.giro);
            s.e.setNoGravity(true);
            mundo.addFreshEntity(s.e);
        }
        s.e.postura(s.postura);
        s.e.vela(s.vela);
        return s.e;
    }

    void posar(Quien q, Postura postura) {
        Puesto s = puestos.get(q);
        if (s == null) return;
        s.postura = postura;
        vecino(q);
    }

    void trasladar(Quien q, Vec3 donde, float giro, Postura postura) {
        Puesto s = puestos.get(q);
        if (s == null) puestos.put(q, s = new Puesto(q, donde, giro, postura));
        s.donde = donde;
        s.giro = giro;
        s.postura = postura;
        if (s.e != null) s.e.discard();
        vecino(q);
    }

    private void echarATodos() {
        for (Puesto s : puestos.values()) if (s.e != null) s.e.discard();
        puestos.clear();
        objetos.forEach(Entity::discard);
        objetos.clear();
        for (Display d : new Display[] {campana, soga}) if (d != null) d.discard();
        campana = soga = null;
    }

    /** Trae lo que esté cerca de alguien. */
    void asegurar() {
        List<ServerPlayer> todos = todos();
        for (Puesto s : puestos.values()) if (cerca(todos, p(s.donde), VISTA)) vecino(s.quien);
        if (cerca(todos, p(Hondovalle.CAMPANA), VISTA)) colgarCampana();
    }

    private static boolean cerca(List<ServerPlayer> todos, Vec3 p, double r) { return todos.stream().anyMatch(j -> j.position().distanceToSqr(p) < r * r); }

    <T extends Entity> T objeto(T e) {
        objetos.add(e);
        return e;
    }

    // --- Campana -----------------------------------------------------------------------------------

    private static final Vector3f CAMPANA_ESQUINA = new Vector3f(-0.85F, -1.6F, -0.85F), CAMPANA_TALLA = new Vector3f(1.7F),
            SOGA_ESQUINA = new Vector3f(-0.04F, -2.6F, -0.04F), SOGA_TALLA = new Vector3f(0.08F, 2.9F, 0.08F);

    private void colgarCampana() {
        if (campana == null || campana.isRemoved()) campana = Atrezo.bloque(mundo, p(Hondovalle.CAMPANA), Registros.CAMPANA.get().defaultBlockState(), CAMPANA_ESQUINA, CAMPANA_TALLA);
        if (soga == null || soga.isRemoved()) soga = Atrezo.bloque(mundo, p(Hondovalle.SOGA), Blocks.STRIPPED_OAK_WOOD.defaultBlockState(), SOGA_ESQUINA, SOGA_TALLA);
    }

    /** {@code grados}: cuánto se ladea; la soga baja lo mismo que sube el otro lado. */
    void ladear(float grados, int ticks) {
        colgarCampana();
        Quaternionf q = new Quaternionf().rotateZ((float) Math.toRadians(grados));
        Atrezo.mover(campana, q.transform(new Vector3f(CAMPANA_ESQUINA)), q, CAMPANA_TALLA, ticks);
        Atrezo.mover(soga, new Vector3f(SOGA_ESQUINA).add(0, grados / 40F, 0), new Quaternionf(), SOGA_TALLA, ticks);
    }

    /** {@code dentro}: la oye cada uno a su lado, esté donde esté. */
    void campanada(float volumen, boolean dentro) {
        Vec3 c = p(Hondovalle.CAMPANA);
        if (!dentro) {
            mundo.playSound(null, c.x, c.y, c.z, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, volumen * 4, 0.55F);
            mundo.playSound(null, c.x, c.y, c.z, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, volumen * 3, 0.75F);
        } else {
            sonarles(SoundEvents.BELL_BLOCK, volumen, 0.5F);
            sonarles(SoundEvents.BELL_RESONATE, volumen * 0.8F, 0.7F);
        }
    }

    void sonarles(SoundEvent s, float volumen, float tono) {
        for (ServerPlayer j : todos()) j.playNotifySound(s, SoundSource.BLOCKS, volumen, tono);
    }

    // --- Zonas -------------------------------------------------------------------------------------

    @Override
    public void construir() {
        pueblo.construir();
        reiniciarZona();
    }

    /** Se pasa a la parte siguiente sin mover a nadie de donde está. */
    void pasar(int zona) {
        progreso.avanzar(zona);
        reiniciarZona();
        Partida.guardar(true);
    }

    @Override
    public void reiniciarZona() {
        limpiarPelea();
        echarATodos();
        presentado = armados = faenando = false;
        paladas = toques = fallos = broma = mofa = 0;
        ultimaPalada = ultimoToque = -100;
        encuentros = List.of();
        charla = null;
        for (ServerPlayer j : todos()) {
            soltarCaida(j);
            gesto(j, Movimiento.NINGUNO);
        }
        int z = zona();
        ambiente = z <= CAMINO ? Ambiente.TARDE : z == CASA ? Ambiente.OCASO : z == NOCHE ? Ambiente.NOCHE : Ambiente.ALBA;
        pueblo.entrada(z == ENTIERRO);
        pueblo.fosa(z >= ALBA);
        pueblo.hogarAbierto(z >= ALBA);
        switch (z) {
            case ENTIERRO -> puesto(Quien.PERRO, new Vec3(-13.6, 5, 6.5), 110, Postura.SENTADO);
            case CAMINO, CASA -> diario();
            case NOCHE -> dormidos();
            default -> enVela();
        }
        tumba(z == ENTIERRO ? 0 : 3);
        cruz();
        moneda(z);
        asegurar();
    }

    private final List<Display> montones = new ArrayList<>();

    /** La fosa a mano y la tierra que ha salido de ella, a un lado o ya encima. */
    void tumba(int honda) {
        pueblo.tumba(honda);
        montones.forEach(Entity::discard);
        montones.clear();
        double x = Hondovalle.TX + 1.5, z = Hondovalle.TZ + 0.5;
        if (honda == 3) {
            monton(x, z, 2.9F, 0.34F, 1.06F);
            monton(x + 0.05, z, 2.3F, 0.56F, 0.66F);
        } else if (honda > 0) {
            monton(x, z - 1.5, 2.6F, 0.22F * honda, 1.3F);
            monton(x + 0.2, z - 1.6, 1.7F, 0.42F * honda, 0.8F);
        }
    }

    private void monton(double x, double z, float largo, float alto, float ancho) {
        montones.add(objeto(Atrezo.bloque(mundo, p(x, 5, z), Blocks.COARSE_DIRT.defaultBlockState(), new Vector3f(-largo / 2, 0, -ancho / 2), new Vector3f(largo, alto, ancho))));
    }

    /** A la cabecera de la tumba nueva. */
    private void cruz() {
        Vec3 c = p(Hondovalle.TX - 0.35, 5, Hondovalle.TZ + 0.5);
        var madera = Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState();
        objeto(Atrezo.bloque(mundo, c, madera, new Vector3f(-0.07F, -0.3F, -0.07F), new Vector3f(0.14F, 1.75F, 0.14F)));
        objeto(Atrezo.bloque(mundo, c, madera, new Vector3f(-0.06F, 0.92F, -0.42F), new Vector3f(0.12F, 0.13F, 0.84F)));
    }

    /** Sigue sobre la tumba desde que se deja. */
    void moneda(int zona) {
        if (zona == ENTIERRO) return;
        objeto(Atrezo.objeto(mundo, p(-17.45, 5.58, 4.5), new ItemStack(Items.GOLD_NUGGET), new Quaternionf().rotateX((float) Math.PI / 2), 0.4F));
    }

    private void diario() {
        puesto(Quien.BELTRAN, new Vec3(10.5, 5, 17.3), 180, Postura.TRABAJANDO);
        double banco = pueblo.alto(6, 54) + 1.5;
        puesto(Quien.VIEJO1, new Vec3(7.5, banco, 53.5), 90, Postura.SENTADO);
        puesto(Quien.VIEJO2, new Vec3(7.5, banco, 54.5), 90, Postura.SENTADO);
        puesto(Quien.GIL, en(11.4, 70), 90, Postura.DE_PIE);
        puesto(Quien.SANCHA, new Vec3(12.7, 1, 105.5), 90, Postura.OFRECIENDO);
        puesto(Quien.NINO, new Vec3(3, 1, 104), 0, Postura.DE_PIE);
        puesto(Quien.NINA, new Vec3(-3, 1, 103), 0, Postura.DE_PIE);
        puesto(Quien.PERRO, new Vec3(1, 1, 108), 0, Postura.DE_PIE);
        puesto(Quien.HOMBRE, new Vec3(-7, 1, 109.5), 60, Postura.TRABAJANDO);
        puesto(Quien.MUJER, new Vec3(-7.5, 1, 98), 100, Postura.TRABAJANDO);
        puesto(Quien.INES, new Vec3(-11.6, 1, 127.5), 90, Postura.DE_PIE);
        puestos.get(Quien.INES).vela = true;
        puesto(Quien.MENCIA, Hondovalle.MENCIA, 90, Postura.TRABAJANDO);
        encuentros = List.of(
                new Encuentro("beltran", new Vec3(8, 5, 20), Quien.BELTRAN, "beltran.1.daniel", "beltran.2.beltran", "beltran.3.david", "beltran.4.beltran"),
                new Encuentro("viejos", en(5, 52), Quien.VIEJO1, "viejos.1.viejo1", "viejos.2.viejo2", "viejos.3.viejo1", "viejos.4.daniel", "viejos.5.viejo2"),
                new Encuentro("gil", en(9, 69), Quien.GIL, "gil.1.gil", "gil.2.david", "gil.3.gil", "gil.4.daniel", "gil.5.gil"),
                new Encuentro("sancha", new Vec3(8, 1, 104), Quien.SANCHA, "sancha.1.sancha", "sancha.2.daniel", "sancha.3.sancha", "sancha.4.nino", "sancha.5.david", "sancha.6.sancha"),
                new Encuentro("ines", new Vec3(-10, 1, 126), Quien.INES, "ines.1.ines", "ines.2.daniel", "ines.3.ines", "ines.4.daniel", "ines.5.ines", "ines.6.ines", "ines.7.david", "ines.8.ines"),
                new Encuentro("mencia", new Vec3(-4, 1, 144), Quien.MENCIA, "mencia.1.daniel", "mencia.2.david", "mencia.3.mencia", "mencia.4.david"));
    }

    private void dormidos() {
        puesto(Quien.SANCHA, new Vec3(17.1, 1.57, 103.5), 90, Postura.TUMBADO);
        puesto(Quien.NINO, new Vec3(17.1, 1.57, 105.5), 90, Postura.TUMBADO);
        puesto(Quien.NINA, new Vec3(17.1, 1.57, 107.5), 90, Postura.TUMBADO);
        puesto(Quien.MENCIA, new Vec3(4.1, 1.57, 145.5), 90, Postura.TUMBADO);
    }

    /** De pie donde los pilló la noche, cada uno vuelto hacia la iglesia. */
    private void enVela() {
        puesto(Quien.BELTRAN, new Vec3(10.5, 5, 19), 150, Postura.EN_VELA);
        double banco = pueblo.alto(6, 54) + 1;
        puesto(Quien.VIEJO1, new Vec3(6.3, banco, 53), 170, Postura.EN_VELA);
        puesto(Quien.VIEJO2, new Vec3(6.2, banco, 54.6), 176, Postura.EN_VELA);
        puesto(Quien.GIL, en(9.6, 71.5), 165, Postura.EN_VELA);
        puesto(Quien.SANCHA, new Vec3(5.2, 1, 104.6), 172, Postura.EN_VELA);
        puesto(Quien.NINO, new Vec3(6.6, 1, 105.6), 172, Postura.EN_VELA);
        puesto(Quien.NINA, new Vec3(4.3, 1, 106.1), 172, Postura.EN_VELA);
        puesto(Quien.PERRO, new Vec3(-3, 1, 100), 180, Postura.EN_VELA);
        puesto(Quien.HOMBRE, new Vec3(-6.4, 1, 107.5), 178, Postura.EN_VELA);
        puesto(Quien.MUJER, new Vec3(-5.6, 1, 97), 170, Postura.EN_VELA);
        puesto(Quien.INES, new Vec3(-10.8, 1, 126.6), 185, Postura.EN_VELA);
        puestos.get(Quien.INES).vela = progreso.decision("prologo.vela") == null;
        puesto(Quien.MENCIA, new Vec3(-3.7, 1, 144.6), 190, Postura.EN_VELA);
        if (zona() != ALBA) return;
        encuentros = List.of(
                new Encuentro("alba", new Vec3(9.5, 1, 181), null, "alba.1.daniel", "alba.2.david", "alba.3.daniel", "alba.4.david"),
                new Encuentro("alba.mencia", new Vec3(-3, 1, 148), null, "calle.1.daniel", "calle.2.david", "calle.3.daniel"),
                new Encuentro("alba.ines", new Vec3(-10, 1, 129), null, "inesalba.1.david"),
                new Encuentro("alba.sancha", new Vec3(4, 1, 108), null, "plaza.1.daniel", "plaza.2.daniel", "plaza.3.david", "plaza.4.daniel", "plaza.5.david"),
                new Encuentro("alba.viejos", en(5, 56), null, "banco.1.daniel", "banco.2.david"));
    }

    // --- Avance ------------------------------------------------------------------------------------

    @Override
    protected void avanzarZona(List<ServerPlayer> todos) {
        if (reloj % 20 == 0) asegurar();
        if (zona() >= ALBA) todos.forEach(this::sacar);
        if (!juntos(todos)) return;
        switch (zona()) {
            case ENTIERRO -> entierro();
            case CAMINO -> {
                corretear();
                atender(todos);
                conversar(todos);
                if (voces.calladas() && todos.stream().allMatch(j -> z(j) > 166)) pasar(CASA);
            }
            case CASA -> {
                atender(todos);
                if (presentado) return;
                presentado = true;
                citar(Cita.en(p(6.5, 1.6, 172.5), escenas::cena, () -> pasar(NOCHE)));
            }
            case NOCHE -> {
                if (presentado) return;
                presentado = true;
                citar(Cita.en(p(9.5, 1, 182), escenas::noche, () -> {
                    pasar(ALBA);
                    for (ServerPlayer j : todos()) j.teleportTo(mundo, puntoDeControl(j).x, puntoDeControl(j).y, puntoDeControl(j).z, 180, 0);
                }).sinAviso());
            }
            case ALBA -> {
                conversar(todos);
                vela();
                rezar(0.12F);
                if (voces.calladas() && todos.stream().allMatch(j -> j.getX() < origen.getX() - 5 && z(j) < 23)) alaFosa();
            }
            default -> {
                rezar(0.3F);
                if (presentado) return;
                presentado = true;
                citar(Cita.en(p(Hondovalle.FX + 1.5, 5.4, Hondovalle.FZ + 1), escenas::fosa, this::bajar));
            }
        }
    }

    /** Aquí todo es historia: se va de una conversación a otra y de ahí a la escena, sin perder ninguna. */
    @Override
    public Salto saltar(List<ServerPlayer> todos) {
        switch (zona()) {
            case ENTIERRO -> {
                if (!faenando) return Salto.NADA;
                // el trabajo, por hecho; lo que se dicen mientras y la escena vienen solos
                paladas = PALADAS;
                toques = TOQUES;
                for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) faena(h, null);
                tumba(2);
                return Salto.HECHO;
            }
            case CAMINO, ALBA -> {
                if (!voces.calladas()) return Salto.OIR;
                for (Encuentro e : encuentros) {
                    if (progreso.decision("prologo.oido." + e.id) != null) continue;
                    juntoA(todos, p(e.donde));
                    return Salto.HECHO;
                }
                if (zona() == CAMINO) pasar(CASA);
                else alaFosa();
                return Salto.LLEVAR;
            }
            case CASA -> { return Salto.LLEVAR; }
            case NOCHE -> { return Salto.NADA; }
            default -> {
                juntoA(todos, p(Hondovalle.FX + 4.2, Hondovalle.CERRO + 1, Hondovalle.FZ + 1));
                return Salto.HECHO;
            }
        }
    }

    private void juntoA(List<ServerPlayer> todos, Vec3 v) {
        for (ServerPlayer j : todos) {
            Vec3 lado = v.add(0, 0, Hermano.de(j) == Hermano.SEPULTURERO ? 0.7 : -0.7);
            boolean cabe = mundo.noCollision(j.getDimensions(j.getPose()).makeBoundingBox(lado)) && !mundo.getBlockState(BlockPos.containing(lado).below()).isAir();
            Vec3 a = cabe ? lado : v;
            j.teleportTo(mundo, a.x, a.y, a.z, j.getYRot(), 0);
            j.setDeltaMovement(Vec3.ZERO);
            j.resetFallDistance();
        }
    }

    private void alaFosa() {
        if (progreso.decision("prologo.vela") == null) progreso.anotar(Map.of("prologo.vela", "dejada"), 0, null);
        pasar(FOSA);
    }

    // --- El entierro: cavar y tocar ------------------------------------------------------------------

    private void entierro() {
        if (!presentado) {
            presentado = true;
            citar(Cita.en(p(CAVADOR), escenas::inicio, () -> faenando = true).sinAviso());
            return;
        }
        if (!faenando) return;
        if (faena(Hermano.SEPULTURERO) == null && paladas < PALADAS) {
            faena(Hermano.SEPULTURERO, new Faena(p(Hondovalle.TX + 1.5, 5.3, Hondovalle.TZ + 0.5), 3.2F, Boton.GOLPE, Component.translatable("faena.nueveabismos.cavar"), true, this::cavar));
        }
        if (faena(Hermano.CAMPANERO) == null && toques < TOQUES) {
            faena(Hermano.CAMPANERO, new Faena(p(3.55, 21.4, 11.5), 4, Boton.GOLPE, Component.translatable("faena.nueveabismos.tocar"), true, this::tocar));
        }
        if (reloj == ultimaPalada + 7) {
            sonido(Hondovalle.TX + 1, 5, Hondovalle.TZ, SoundEvents.ROOTED_DIRT_BREAK, 2.5F, 0.6F);
            sonido(Hondovalle.TX + 1, 5, Hondovalle.TZ, SoundEvents.SHOVEL_FLATTEN, 2, 0.7F);
            Vec3 c = p(Hondovalle.TX + 1.5, 5, Hondovalle.TZ + 0.5);
            mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), c.x, c.y, c.z, 14, 0.5, 0.2, 0.2, 0.1);
            if (paladas == PALADAS / 3) tumba(1);
            if (paladas == PALADAS - 2) tumba(2);
        }
        if (reloj == ultimaPalada + 16) sonido(Hondovalle.TX + 1, 5, Hondovalle.TZ - 1, SoundEvents.GRAVEL_FALL, 1.6F, 0.7F);
        if (reloj == ultimoToque + 6) {
            campanada(1, false);
            ladear(-16, 6);
        }
        if (reloj == ultimoToque + 13) ladear(9, 7);
        if (reloj == ultimoToque + 21) ladear(0, 8);
        // la conversación avanza con el trabajo; si falla el compás, además se burlan
        if (voces.calladas()) {
            if (broma == 0 && toques >= 3) decir("cava.1.daniel", "cava.2.david", "cava.3.daniel", "cava.4.david");
            else if (broma == 1 && fallos >= 3) decir("mofa.1.daniel", "mofa.2.david");
            else if (broma == 2 && fallos >= 6) decir("mofa.3.daniel", "mofa.4.david");
        }
        if (paladas < PALADAS || toques < TOQUES || broma == 0 || !voces.calladas() || reloj < Math.max(ultimaPalada, ultimoToque) + 30) return;
        faenando = false;
        citar(Cita.en(p(CAVADOR), escenas::entierro, () -> pasar(CAMINO)).sinAviso());
    }

    private void decir(String... frases) {
        broma++;
        voces.decir(q -> {}, frases);
    }

    private void cavar(ServerPlayer j) {
        if (reloj < ultimaPalada + ENTRE_PALADAS) return;
        ultimaPalada = reloj;
        gesto(j, Movimiento.CAVAR);
        if (++paladas >= PALADAS) faena(Hermano.SEPULTURERO, null);
    }

    private void tocar(ServerPlayer j) {
        if (reloj < ultimoToque + ENTRE_TOQUES) return;
        ultimoToque = reloj;
        gesto(j, Movimiento.TIRAR);
        if (reloj > ultimaPalada + COMPAS) fallos++;
        if (++toques >= TOQUES) faena(Hermano.CAMPANERO, null);
    }

    /** Al jugador también se le manda: aquí nadie adelanta el gesto en su pantalla. */
    static void gesto(ServerPlayer j, Movimiento m) { Combate.representar(j, m); }

    public int paladas() { return paladas; }
    public int toques() { return toques; }
    public int fallos() { return fallos; }

    // --- La calle ------------------------------------------------------------------------------------

    /** De una en una: si se alejan, la que queda atrás se corta y suena la de aquí. */
    private void conversar(List<ServerPlayer> todos) {
        if (!voces.calladas()) {
            if (charla == null || todos.stream().anyMatch(j -> j.position().distanceTo(p(charla)) < LEJOS)) return;
            voces.callar(todos);
        }
        charla = null;
        for (Encuentro e : encuentros) {
            String clave = "prologo.oido." + e.id;
            if (progreso.decision(clave) != null) continue;
            Vec3 c = p(e.donde);
            if (!cerca(todos, c, OIR) || !todos.stream().allMatch(j -> j.position().distanceTo(c) < JUNTOS)) continue;
            progreso.anotar(Map.of(clave, "si"), 0, null);
            charla = e.donde;
            voces.decir(this::hablar, e.frases);
            return;
        }
    }

    /** Quien habla se nota: la cabeza se vuelve y, si es un vecino, deja lo que hacía. */
    private void hablar(String voz) {
        for (Quien q : Quien.values()) {
            if (!q.name().equalsIgnoreCase(voz) || zona() != CAMINO) continue;
            Vecino v = vecino(q);
            if (v == null) continue;
            if (v.postura() == Postura.TRABAJANDO) posar(q, Postura.DE_PIE);
            mundo.playSound(null, v.getX(), v.getEyeY(), v.getZ(), SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 0.35F, q.escala < 0.8F ? 1.6F : q == Quien.SANCHA || q == Quien.MENCIA ? 1.15F : 0.75F);
        }
    }

    /** Miran a quien pasa. */
    private void atender(List<ServerPlayer> todos) {
        if (reloj % 5 != 0) return;
        for (Puesto s : puestos.values()) {
            if (s.e == null || s.e.isRemoved()) continue;
            ServerPlayer c = null;
            for (ServerPlayer j : todos) if (j.distanceToSqr(s.e) < 81 && (c == null || j.distanceToSqr(s.e) < c.distanceToSqr(s.e))) c = j;
            // los viejos solo se miran entre ellos hasta que alguien se mete
            Entity mira = c == null && s.quien == Quien.VIEJO1 ? vecino(Quien.VIEJO2) : c == null && s.quien == Quien.VIEJO2 ? vecino(Quien.VIEJO1) : c;
            s.e.mirar(s.postura == Postura.TRABAJANDO && s.quien != Quien.MENCIA ? null : mira);
        }
    }

    /** Los niños y el perro dan vueltas al pozo. */
    private void corretear() {
        if (reloj % 10 != 0) return;
        Quien[] corren = {Quien.NINO, Quien.NINA, Quien.PERRO};
        for (int i = 0; i < corren.length; i++) {
            Puesto s = puestos.get(corren[i]);
            if (s == null || s.e == null || s.e.isRemoved() || s.e.andando()) continue;
            Vec3[] vuelta = new Vec3[12];
            double desde = Math.atan2(s.e.getZ() - p(0, 0, 104.5).z, s.e.getX() - p(0.5, 0, 0).x), r = 3 + i * 0.7;
            for (int k = 0; k < vuelta.length; k++) {
                double a = desde + (k + 1) * Math.PI / 6;
                vuelta[k] = p(0.5 + Math.cos(a) * r, 1, 104.5 + Math.sin(a) * r);
            }
            if (++corro % 5 != 0) s.e.andar(0.15 + i * 0.012, vuelta);
        }
    }

    // --- El alba --------------------------------------------------------------------------------------

    /** No se señala: quien pase de largo no sabrá que podía. */
    private void vela() {
        Puesto i = puestos.get(Quien.INES);
        if (!i.vela) return;
        if (faena(Hermano.SEPULTURERO) == null) {
            faena(Hermano.SEPULTURERO, new Faena(p(i.donde).add(0, 0.9, 0), 2.2F, Boton.ACCION, Component.translatable("faena.nueveabismos.vela"), false, this::cogerVela));
        }
        if (reloj % 26 == 0 && i.e != null) mundo.sendParticles(ParticleTypes.SMALL_FLAME, i.e.getX(), i.e.getY() + 0.8, i.e.getZ() - 0.35, 1, 0.01, 0.02, 0.01, 0);
    }

    private void cogerVela(ServerPlayer j) {
        progreso.anotar(Map.of("prologo.vela", "cogida"), 0, null);
        faena(Hermano.SEPULTURERO, null);
        gesto(j, Movimiento.DAR);
        puestos.get(Quien.INES).vela = false;
        vecino(Quien.INES);
        mundo.playSound(null, j.blockPosition(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.PLAYERS, 1, 1);
        voces.callar(todos());
        charla = null;
        voces.decir(q -> {}, "vela.1.daniel", "vela.2.david", "vela.3.daniel");
    }

    /** El murmullo que sube de la tierra, más claro cuanto más cerca. */
    void rezar(float volumen) {
        if (reloj % 14 != 0) return;
        Vec3 c = p(Hondovalle.FX + 1.5, 0, Hondovalle.FZ + 1);
        murmullo(c, volumen * 6);
    }

    void murmullo(Vec3 c, float volumen) {
        mundo.playSound(null, c.x, c.y, c.z, SoundEvents.VILLAGER_AMBIENT, SoundSource.AMBIENT, volumen, 0.5F + azar.nextFloat() * 0.14F);
        if (azar.nextInt(3) == 0) mundo.playSound(null, c.x, c.y, c.z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.AMBIENT, volumen * 0.7F, 0.5F);
    }

    /** Quien se cae en la fosa antes de tiempo vuelve al borde: desde dentro no se puede salir. */
    private void sacar(ServerPlayer j) {
        double x = j.getX() - origen.getX(), y = j.getY() - origen.getY(), z = z(j);
        if (y > Hondovalle.CERRO + 0.4 || x < Hondovalle.FX || x > Hondovalle.FX + 3 || z < Hondovalle.FZ || z > Hondovalle.FZ + 2) return;
        Vec3 borde = p(Hondovalle.FX + 4.2, Hondovalle.CERRO + 1, Hondovalle.FZ + 1);
        j.teleportTo(mundo, borde.x, borde.y, borde.z, 90, 0);
        j.resetFallDistance();
    }

    // --- La caída -------------------------------------------------------------------------------------

    void armar() { armados = true; }
    void ambiente(Ambiente a) { ambiente = a; }

    static void caer(ServerPlayer j) {
        var g = j.getAttribute(Attributes.GRAVITY);
        g.removeModifier(CAIDA);
        g.addTransientModifier(new AttributeModifier(CAIDA, GRAVEDAD_CAIDA - g.getBaseValue(), AttributeModifier.Operation.ADD_VALUE));
        j.setDeltaMovement(Vec3.ZERO);
        j.hurtMarked = true;
    }

    static void soltarCaida(ServerPlayer j) {
        j.getAttribute(Attributes.GRAVITY).removeModifier(CAIDA);
        j.resetFallDistance();
    }

    private void bajar() {
        List<ServerPlayer> todos = todos();
        todos.forEach(Prologo::soltarCaida);
        limpiarPelea();
        echarATodos();
        progreso.cambiarNivel(com.nueveabismos.circulo.Circulos.BASE + 1);
        Partida.siguienteNivel(todos);
        Partida.guardar(true);
    }

    // --- Textos ---------------------------------------------------------------------------------------

    @Override
    protected Component pista(ServerPlayer j, List<ServerPlayer> todos) {
        if (!juntos(todos)) return texto("solo");
        return zona() == CAMINO && z(j) > 166 && todos.stream().anyMatch(o -> z(o) <= 160) ? texto("espera") : null;
    }

    /** Todas las frases que se oyen fuera de las escenas; las pruebas miran que existan. */
    public static List<String> frases() {
        return List.of("cava.1.daniel", "cava.2.david", "cava.3.daniel", "cava.4.david", "mofa.1.daniel", "mofa.2.david", "mofa.3.daniel", "mofa.4.david");
    }

    public int encuentros() { return encuentros.size(); }
    public boolean frasesEscritas() { return encuentros.stream().allMatch(e -> List.of(e.frases).stream().allMatch(Lectura::existe)); }
}
