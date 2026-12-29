package com.nueveabismos.circulo;

import static com.nueveabismos.circulo.Segundo.azar;
import static com.nueveabismos.circulo.Segundo.b;
import static com.nueveabismos.circulo.Segundo.colgado;
import static com.nueveabismos.circulo.Segundo.hueco;

import com.nueveabismos.Registros;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import com.nueveabismos.juego.Palanca;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/**
 * «java tren sala sala x z»: dos vagonetas enganchadas, una para cada hermano, bajan solas desde la primera sala hasta la segunda. Por el camino hay
 * agujas (Daniel tira de su palanca de lejos), rejas (David empuja a golpes) y vigas (se agacha cada uno). Si fallan en una aguja o una reja,
 * chocan, retroceden y lo vuelven a intentar. Los golpes duelen, pero no matan. La vía la tiende el adorno «via» de la primera sala.
 */
public final class Tren implements Ganchos.Accion {
    /** Tramos: hacia dónde, cuántas casillas y si baja. Con «!», lo que hay al llegar ahí. */
    private static final String[] RUTA = {"z12", "z14v", "z6", "x10", "!viga", "x8", "x10v", "x4", "!aguja", "z8", "!viga", "z8", "z10v", "z6", "x-14", "!reja", "x-10", "x-12v", "x-10", "!aguja",
        "z10", "!viga", "z24", "x14", "z14", "!reja", "z28"};
    /** Desde dónde se sale, medido desde el centro de la sala, y lo que hay que ver antes de cada cosa. */
    private static final int SALE = 8, VE = 15, MUERTA = 6;
    private static final double ENTRE = 5.2, NORMAL = 0.42, CUESTA = 0.62, DESPACIO = 0.25, ATRAS = -0.32, ALTO = 0.95;
    private static final float DANO = 4, TALLA = 1.5F;
    public static final int GOLPES = 4;
    private static final Set<Entity> VAGONES = Collections.newSetFromMap(new WeakHashMap<>());

    static { NeoForge.EVENT_BUS.addListener(Tren::bajarse); }

    enum Clase { VIGA, AGUJA, REJA }
    private record Casilla(int x, int y, int z, int dx, int dz, boolean cuesta) {}
    private record Cosa(Clase clase, int en) {}

    /** Por dónde va, y lo que hay en cada sitio. */
    static final class Trazado {
        final List<Casilla> via = new ArrayList<>();
        final List<Cosa> cosas = new ArrayList<>();

        Trazado(Sala s) {
            int x = s.x, y = s.y + 1, z = s.z + SALE;
            via.add(new Casilla(x, y, z, 0, 1, false));
            for (String t : RUTA) {
                if (t.startsWith("!")) {
                    cosas.add(new Cosa(Clase.valueOf(t.substring(1).toUpperCase(java.util.Locale.ROOT)), via.size() - 1));
                    continue;
                }
                boolean baja = t.endsWith("v");
                int n = Integer.parseInt(t.substring(1, t.length() - (baja ? 1 : 0))), lado = Integer.signum(n), dx = t.charAt(0) == 'x' ? lado : 0, dz = dx == 0 ? lado : 0;
                for (int i = 0; i < Math.abs(n); i++) via.add(new Casilla(x += dx, y -= baja ? 1 : 0, z += dz, dx, dz, baja));
            }
        }

        /** Al lado de la vía, un poco antes de la aguja y por fuera de la curva. */
        BlockPos palanca(Cosa c) {
            Casilla k = via.get(c.en - 3), sigue = via.get(c.en + 1);
            return new BlockPos(k.x + sigue.dx * 4, k.y + 1, k.z + sigue.dz * 4);
        }

        /** Centro de la vía a esa distancia. {@code recto}: la aguja en la que no se gira, o -1. */
        Vec3 punto(double s, int recto) {
            int i = Mth.floor(s);
            return centro(i, recto).lerp(centro(i + 1, recto), s - i);
        }

        private Vec3 centro(int i, int recto) {
            i = Mth.clamp(i, 0, via.size() - 1);
            if (recto >= 0 && i > recto) {
                Casilla c = via.get(recto);
                return new Vec3(c.x + 0.5 + c.dx * (i - recto), c.y, c.z + 0.5 + c.dz * (i - recto));
            }
            Casilla c = via.get(i);
            return new Vec3(c.x + 0.5, c.y + (c.cuesta ? 0.5 : 0), c.z + 0.5);
        }

        BlockState rail(int i, boolean gira) {
            Casilla c = via.get(i), d = i + 1 < via.size() ? via.get(i + 1) : c;
            RailShape f;
            if (c.cuesta) f = c.dx > 0 ? RailShape.ASCENDING_WEST : c.dx < 0 ? RailShape.ASCENDING_EAST : c.dz > 0 ? RailShape.ASCENDING_NORTH : RailShape.ASCENDING_SOUTH;
            else if (!gira || c.dx == d.dx && c.dz == d.dz) f = c.dx != 0 ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
            else {
                boolean sur = d.dz > 0 || c.dz < 0, este = d.dx > 0 || c.dx < 0;
                f = sur ? este ? RailShape.SOUTH_EAST : RailShape.SOUTH_WEST : este ? RailShape.NORTH_EAST : RailShape.NORTH_WEST;
            }
            return b(Blocks.RAIL).setValue(BlockStateProperties.RAIL_SHAPE, f);
        }
    }

    // --- La vía --------------------------------------------------------------------------------------

    /** Adorno «via»: hace sitio, y pone vía, caballetes, faroles, vigas, rejas y palancas. */
    static void via(Obra o, Sala s) {
        Trazado t = new Trazado(s);
        for (Casilla c : t.via) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 4; y++) o.bloque(c.x + x, c.y + y, c.z + z, b(Blocks.AIR));
        for (int i = 0; i < t.via.size(); i++) {
            Casilla c = t.via.get(i);
            boolean lado = c.dx != 0;
            for (int l = -1; l <= 1; l++) o.bloque(c.x + (lado ? 0 : l), c.y - 1, c.z + (lado ? l : 0), b(l == 0 || i % 2 == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS));
            if (i % 6 == 3) caballete(o, c, i);
        }
        // lo último, para que nada lo pise
        for (int i = 0; i < t.via.size(); i++) {
            Casilla c = t.via.get(i);
            o.bloque(c.x, c.y, c.z, t.rail(i, true));
        }
        int n = 0;
        for (Cosa q : t.cosas) {
            Casilla c = t.via.get(q.en);
            switch (q.clase) {
                case VIGA -> {
                    for (int l = -2; l <= 2; l++) {
                        int x = c.x + (c.dx != 0 ? 0 : l), z = c.z + (c.dx != 0 ? l : 0);
                        if (Math.abs(l) == 2) for (int y = -1; y <= 3; y++) o.bloque(x, c.y + y, z, b(Blocks.STRIPPED_DARK_OAK_LOG));
                        else {
                            o.bloque(x, c.y + 2, z, b(Blocks.DARK_OAK_SLAB).setValue(BlockStateProperties.SLAB_TYPE, SlabType.TOP));
                            o.bloque(x, c.y + 3, z, b(l == 0 ? Blocks.SHROOMLIGHT : Blocks.STRIPPED_DARK_OAK_WOOD));
                        }
                    }
                }
                case REJA -> reja(c, (p, d) -> o.bloque(p.getX(), p.getY(), p.getZ(), d));
                case AGUJA -> {
                    o.bloque(c.x, c.y, c.z, t.rail(q.en, false));
                    for (int k = 1; k <= MUERTA; k++) {
                        int x = c.x + c.dx * k, z = c.z + c.dz * k;
                        for (int l = -1; l <= 1; l++) for (int y = -1; y <= 3; y++) o.bloque(x + (c.dx != 0 ? 0 : l), c.y + y, z + (c.dx != 0 ? l : 0), y < 0 ? b(Blocks.SPRUCE_PLANKS) : b(Blocks.AIR));
                        o.bloque(x, c.y, z, b(Blocks.RAIL).setValue(BlockStateProperties.RAIL_SHAPE, c.dx != 0 ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH));
                    }
                    // el tope: roca con algo escrito en oro
                    for (int l = -2; l <= 2; l++) for (int y = -2; y <= 4; y++) for (int k = 1; k <= 2; k++)
                        o.bloque(c.x + c.dx * (MUERTA + k) + (c.dx != 0 ? 0 : l), c.y + y, c.z + c.dz * (MUERTA + k) + (c.dx != 0 ? l : 0), b(Tema.azar(l, y, k, 200, 3) == 0 ? Registros.MENA.get() : Blocks.BLACKSTONE));
                    BlockPos p = t.palanca(q);
                    for (int y = 1; y <= 9; y++) o.bloque(p.getX(), p.getY() - y, p.getZ(), b(y == 1 ? Registros.ORONEGRO.get() : Blocks.DARK_OAK_LOG));
                    for (int l = -1; l <= 1; l++) for (int k = -1; k <= 1; k++) if (l != 0 || k != 0) o.bloque(p.getX() + l, p.getY() - 1, p.getZ() + k, b(Blocks.POLISHED_BLACKSTONE));
                    o.bloque(p.getX(), p.getY(), p.getZ(), b(Registros.PALANCA.get()));
                    o.palancas.put("aguja_" + ++n, p);
                }
            }
        }
        caverna(o, s, t);
    }

    private interface Pone { void en(BlockPos p, BlockState s); }

    private static void reja(Casilla c, Pone que) {
        for (int l = -1; l <= 1; l++) for (int y = 0; y <= 2; y++) if (l != 0 || y != 0) que.en(new BlockPos(c.x + (c.dx != 0 ? 0 : l), c.y + y, c.z + (c.dx != 0 ? l : 0)), b(Registros.REJA.get()));
        for (int l = -2; l <= 2; l++) for (int y = 0; y <= 3; y++) if (Math.abs(l) == 2 || y == 3) que.en(new BlockPos(c.x + (c.dx != 0 ? 0 : l), c.y + y, c.z + (c.dx != 0 ? l : 0)), b(Registros.ORONEGRO.get()));
    }

    private static void caballete(Obra o, Casilla c, int i) {
        for (int l = -1; l <= 1; l += 2) {
            int x = c.x + (c.dx != 0 ? 0 : l), z = c.z + (c.dx != 0 ? l : 0);
            for (int y = 2; y <= 13 + azar(x, z, 201, 5); y++) hueco(o, x, c.y - y, z, b(Blocks.DARK_OAK_LOG));
        }
        for (int y = 5; y <= 13; y += 4) hueco(o, c.x, c.y - y, c.z, b(Blocks.STRIPPED_DARK_OAK_LOG).setValue(BlockStateProperties.AXIS, c.dx != 0 ? Direction.Axis.Z : Direction.Axis.X));
        if (i % 12 != 3) return;
        // un farol de un brazo, siempre del mismo lado
        int x = c.x + (c.dx != 0 ? 0 : 2), z = c.z + (c.dx != 0 ? 2 : 0);
        for (int y = -1; y <= 3; y++) hueco(o, x, c.y + y, z, b(y < 0 ? Blocks.DARK_OAK_PLANKS : Blocks.DARK_OAK_FENCE));
        hueco(o, x, c.y + 4, z, b(Blocks.SHROOMLIGHT));
    }

    /** Lo que se ve al pasar: columnas de roca con vetas, puentes por los que va gente cargada y cadenas que bajan de arriba. */
    private static void caverna(Obra o, Sala s, Trazado t) {
        int puestas = 0;
        for (int i = 0; i < 400 && puestas < 30; i++) {
            int x = s.x - 62 + azar(i, 1, 202, 125), z = s.z + 26 + azar(i, 2, 203, 135), r = 3 + azar(i, 3, 204, 5);
            double cerca = 99;
            int alto = s.y;
            for (Casilla c : t.via) {
                double d = Math.hypot(c.x - x, c.z - z);
                if (d < cerca) { cerca = d; alto = c.y; }
            }
            if (cerca < r + 5 || cerca > 34 || !Segundo.fuera(o, x, z, r + 5)) continue;
            puestas++;
            int cima = alto + 6 + azar(i, 4, 205, 26), pie = alto - 26;
            boolean techo = azar(i, 5, 206, 3) == 0;
            for (int y = pie; y <= cima; y++) {
                double g = r * (techo ? 0.55 + 0.45 * Math.abs(2.0 * (y - pie) / (cima - pie) - 1) : 1 - 0.7 * (y - pie) / (double) (cima - pie)) + Math.sin(y * 0.7 + i) * 0.5;
                for (int a = -r - 1; a <= r + 1; a++) for (int c = -r - 1; c <= r + 1; c++) {
                    double d = Math.hypot(a, c);
                    if (d > g || d < g - 1.8) continue;
                    double veta = Math.sin((a + c) * 0.5 + y * 0.33 + i);
                    hueco(o, x + a, y, z + c, b(veta > 0.86 ? Registros.MENA.get() : Tema.azar(x + a, y, z + c, 207, 4) == 0 ? Blocks.BLACKSTONE : Blocks.BASALT));
                }
            }
            // en la cara que da a la vía, una repisa con alguien picando
            if (i % 2 == 0) {
                Casilla v = t.via.get(0);
                for (Casilla c : t.via) if (Math.hypot(c.x - x, c.z - z) < Math.hypot(v.x - x, v.z - z)) v = c;
                double giro = Math.atan2(v.z - z, v.x - x);
                int px = x + (int) Math.round(Math.cos(giro) * (r + 1)), pz = z + (int) Math.round(Math.sin(giro) * (r + 1));
                for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) o.bloque(px + a, alto, pz + c, b(Blocks.DARK_OAK_PLANKS));
                Direction d = Direction.getNearest(x - px, 0, z - pz);
                for (int y = 1; y <= 3; y++) o.bloque(px, alto + y, pz, b(Blocks.AIR));
                o.bloque(px, alto + 1, pz, Registros.MINERO.get().de(d, azar(i, 6, 208, 3)));
                o.bloque(px + d.getClockWise().getStepX(), alto + 1, pz + d.getClockWise().getStepZ(), b(Blocks.LANTERN));
            }
        }
    }

    // --- El viaje -------------------------------------------------------------------------------------

    private Trazado t;
    private Vec3 llegada;
    private String destino;
    private final Display.BlockDisplay[] vagon = new Display.BlockDisplay[2];
    private double s, v;
    private int reloj, siguiente, golpes, espera;
    private boolean avisada, retrocede, girada;
    private final Set<Hermano> agachados = EnumSet.noneOf(Hermano.class);

    @Override
    public void empezar(Circulo c, List<String> d) {
        t = new Trazado(c.obra().salas.get(d.get(0)));
        destino = d.get(1);
        llegada = c.en(destino, Double.parseDouble(d.get(2)), 0, Double.parseDouble(d.get(3)));
        s = ENTRE + 0.5;
        for (Cosa q : t.cosas) {
            Casilla k = t.via.get(q.en);
            if (q.clase == Clase.AGUJA) mover(c, q, false);
            else if (q.clase == Clase.REJA) reja(k, (p, b) -> c.bloque(p.getX(), p.getY(), p.getZ(), b));
        }
    }

    private void mover(Circulo c, Cosa q, boolean si) {
        Casilla k = t.via.get(q.en);
        c.tirada(t.palanca(q), si);
        c.bloque(k.x, k.y, k.z, t.rail(q.en, si));
    }

    private static void bajarse(EntityMountEvent e) {
        if (e.isDismounting() && VAGONES.contains(e.getEntityBeingMounted()) && e.getEntityMounting() instanceof ServerPlayer j && j.isAlive() && !j.hasDisconnected()) e.setCanceled(true);
    }

    private Cosa cosa() { return siguiente < t.cosas.size() ? t.cosas.get(siguiente) : null; }
    /** Por dónde va la primera, y si ahora mismo van hacia atrás tras un choque. */
    public double recorrido() { return s; }
    public boolean retrocede() { return retrocede; }
    public int superadas() { return siguiente; }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        reloj++;
        subir(c, todos);
        if (espera > 0) {
            espera--;
            colocar(c, todos);
            return false;
        }
        Cosa q = cosa();
        double falta = q == null ? 99 : q.en - s;
        if (retrocede) {
            v = Math.max(ATRAS, v - 0.03);
            if (falta >= VE + 2) {
                retrocede = false;
                v = 0;
                golpes = 0;
                avisada = false;
                espera = 10;
            }
        } else {
            Casilla k = t.via.get(Mth.clamp(Mth.floor(s), 0, t.via.size() - 1));
            double hasta = q != null && q.clase == Clase.AGUJA && !girada && falta < VE + 2 ? DESPACIO : k.cuesta ? CUESTA : NORMAL;
            v += Mth.clamp(hasta - v, -0.03, 0.015);
            if (q != null) pasar(c, todos, q, falta);
        }
        s += v;
        colocar(c, todos);
        ruido(c);
        if (s < t.via.size() - 3) return false;
        for (int i = 0; i < 2; i++) quitar(i);
        c.puntoEn(llegada, 0);
        for (ServerPlayer j : todos) {
            double lado = Hermano.de(j) == Hermano.SEPULTURERO ? 0.9 : -0.9;
            j.teleportTo(c.mundo(), llegada.x + lado, llegada.y, llegada.z, 0, 0);
        }
        return true;
    }

    /** Lo que tienen delante: se avisa, se espera a que cumplan y se mira si lo han hecho. */
    private void pasar(Circulo c, List<ServerPlayer> todos, Cosa q, double falta) {
        Casilla k = t.via.get(q.en);
        Vec3 donde = Vec3.atBottomCenterOf(c.origen().offset(k.x, k.y, k.z)), alto = donde.add(0, 2.4, 0);
        if (falta < VE && !avisada) {
            avisada = true;
            agachados.clear();
            for (ServerPlayer j : todos) {
                Hermano h = Hermano.de(j);
                String que = q.clase.name().toLowerCase(java.util.Locale.ROOT);
                if (q.clase != Clase.VIGA && (q.clase == Clase.AGUJA) != (h == Hermano.SEPULTURERO)) que += ".otro";
                Reglas.decir(j, "regla.tren." + que, Component.keybind("key.nueveabismos.especial"));
                Reglas.sonar(c, j.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1.2F, 0.7F);
                if (q.clase == Clase.VIGA) c.dar(h, new Faena(alto, 40, Boton.SALTO, Component.translatable("faena.nueveabismos.regla.tren.viga"), true, x -> {
                    agachados.add(h);
                    c.dar(h, null);
                    Reglas.sonar(c, x.position(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.8F);
                }));
                if (q.clase == Clase.REJA && h == Hermano.CAMPANERO) c.dar(h, new Faena(alto, 40, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.tren.reja"), true, x -> {
                    if (++golpes >= GOLPES) c.dar(h, null);
                    Reglas.sonar(c, x.position(), SoundEvents.ANVIL_PLACE, 0.8F, 0.6F + golpes * 0.15F);
                }));
            }
        }
        if (q.clase == Clase.AGUJA && !girada && reloj % 6 == 0) c.destello(t.palanca(q));
        double borde = switch (q.clase) { case AGUJA -> girada ? 0 : -MUERTA + 1.2; case REJA -> 1.4; case VIGA -> 0; };
        if (falta > borde) return;
        switch (q.clase) {
            case VIGA -> {
                for (ServerPlayer j : todos) if (!agachados.contains(Hermano.de(j))) {
                    herir(c, j, DANO - 1);
                    Reglas.sonar(c, j.position(), SoundEvents.WOOD_BREAK, 1.5F, 0.6F);
                }
                seguir(c);
            }
            case AGUJA -> { if (girada) seguir(c); else chocar(c, todos, donde.add(k.dx * (MUERTA + 1), 1, k.dz * (MUERTA + 1))); }
            case REJA -> {
                if (golpes < GOLPES) {
                    chocar(c, todos, donde.add(0, 1, 0));
                    return;
                }
                reja(k, (p, e) -> { if (!e.is(Registros.ORONEGRO.get())) c.bloque(p.getX(), p.getY(), p.getZ(), b(Blocks.AIR)); });
                c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b(Registros.REJA.get())), donde.x, donde.y + 1.2, donde.z, 60, 0.8, 0.8, 0.8, 0.3);
                Efecto.en(c.mundo(), Efecto.Clase.PISOTON, donde, 1);
                Reglas.sonar(c, donde, SoundEvents.IRON_GOLEM_DAMAGE, 2, 0.5F);
                seguir(c);
            }
        }
    }

    private void seguir(Circulo c) {
        siguiente++;
        golpes = 0;
        avisada = girada = false;
        soltarFaenas(c);
    }

    private static void soltarFaenas(Circulo c) { for (Hermano h : List.of(Hermano.SEPULTURERO, Hermano.CAMPANERO)) c.dar(h, null); }

    private void chocar(Circulo c, List<ServerPlayer> todos, Vec3 donde) {
        for (ServerPlayer j : todos) herir(c, j, DANO);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, donde.add(0, -1, 0), 1);
        c.mundo().sendParticles(ParticleTypes.LAVA, donde.x, donde.y, donde.z, 12, 0.6, 0.4, 0.6, 0);
        Reglas.sonar(c, donde, SoundEvents.ANVIL_LAND, 1.6F, 0.4F);
        retrocede = true;
        v = 0;
        espera = 14;
        soltarFaenas(c);
    }

    /** Un golpe del camino nunca deja a nadie en el suelo: desde ahí no podrían levantarlo. */
    private static void herir(Circulo c, ServerPlayer j, float cuanto) {
        float d = Math.min(cuanto * c.progreso().dificultad().dano, j.getHealth() - 4);
        if (d <= 0) return;
        j.invulnerableTime = 0;
        j.hurt(j.damageSources().generic(), d);
    }

    @Override
    public void palanca(Circulo c, BlockPos p) {
        Cosa q = cosa();
        if (q == null || q.clase != Clase.AGUJA || retrocede || !p.equals(t.palanca(q)) || s > q.en - 0.5) return;
        girada = true;
        mover(c, q, true);
    }

    @Override public BlockPos pide(Circulo c) {
        Cosa q = cosa();
        return q != null && q.clase == Clase.AGUJA && !girada && avisada ? t.palanca(q) : null;
    }

    private void subir(Circulo c, List<ServerPlayer> todos) {
        for (ServerPlayer j : todos) {
            int i = Hermano.de(j) == Hermano.SEPULTURERO ? 0 : 1;
            // si uno se desconecta, el juego se lleva también su vagoneta
            if (vagon[i] == null || vagon[i].isRemoved()) {
                vagon[i] = crear(c);
                poner(c, i);
                c.mundo().addFreshEntity(vagon[i]);
                VAGONES.add(vagon[i]);
            }
            if (j.getVehicle() != vagon[i]) {
                j.teleportTo(c.mundo(), vagon[i].getX(), vagon[i].getY(), vagon[i].getZ(), vagon[i].getYRot(), 5);
                j.startRiding(vagon[i], true);
            }
        }
    }

    private static Display.BlockDisplay crear(Circulo c) {
        Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
        CompoundTag n = new CompoundTag(), forma = new CompoundTag();
        n.put("block_state", NbtUtils.writeBlockState(Registros.VAGONETA.get().de(Direction.SOUTH, 0)));
        n.putInt("teleport_duration", 2);
        n.putFloat("width", 4);
        n.putFloat("height", 3);
        forma.put("translation", Feretro.lista(-TALLA / 2, (float) -ALTO + 0.08F, -TALLA / 2));
        forma.put("left_rotation", Feretro.lista(0, 0, 0, 1));
        forma.put("scale", Feretro.lista(TALLA, TALLA * 0.8F, TALLA));
        forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
        n.put("transformation", forma);
        d.load(d.saveWithoutId(new CompoundTag()).merge(n));
        return d;
    }

    private void poner(Circulo c, int i) {
        double donde = s - i * ENTRE;
        Cosa q = cosa();
        // en la aguja sin cambiar se sigue recto
        int recto = q != null && q.clase == Clase.AGUJA && !girada ? q.en : -1;
        Vec3 a = t.punto(donde - 0.6, recto), z = t.punto(donde + 0.6, recto), p = a.add(z).scale(0.5), d = z.subtract(a);
        BlockPos o = c.origen();
        float giro = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), cae = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        double bache = espera > 0 || Math.abs(v) < 0.05 ? 0 : 0.025 * Math.sin(reloj * 1.9 + i * 2);
        vagon[i].moveTo(o.getX() + p.x, o.getY() + p.y + ALTO + bache, o.getZ() + p.z, giro, cae);
    }

    private void colocar(Circulo c, List<ServerPlayer> todos) {
        for (int i = 0; i < 2; i++) if (vagon[i] != null && !vagon[i].isRemoved()) poner(c, i);
        for (ServerPlayer j : todos) if (j.getVehicle() != null) {
            j.getVehicle().positionRider(j);
            j.fallDistance = 0;
        }
    }

    private void ruido(Circulo c) {
        if (vagon[0] == null || Math.abs(v) < 0.05) return;
        Vec3 p = vagon[0].position();
        if (reloj % Math.max(3, (int) (2.2 / Math.abs(v))) == 0) Reglas.sonar(c, p, SoundEvents.NETHERITE_BLOCK_STEP, 1.1F, 0.6F + (float) Math.abs(v) * 0.5F);
        if (v > NORMAL + 0.05 || retrocede) c.mundo().sendParticles(ParticleTypes.WAX_ON, p.x, p.y - 0.7, p.z, 3, 0.5, 0.05, 0.5, 2);
    }

    private void quitar(int i) {
        if (vagon[i] == null) return;
        VAGONES.remove(vagon[i]);
        vagon[i].ejectPassengers();
        vagon[i].discard();
        vagon[i] = null;
    }

    @Override public boolean lleva() { return true; }

    @Override
    public void acabar(Circulo c) {
        for (int i = 0; i < 2; i++) quitar(i);
        soltarFaenas(c);
    }
}
