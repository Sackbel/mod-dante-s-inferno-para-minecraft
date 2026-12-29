package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * «viaje sala», en una zona: esa sala parece ir en marcha, también mientras se pelea en ella. En realidad está quieta y es lo de alrededor lo que pasa
 * de largo, hacia -Z y a la misma velocidad que la textura de {@code na:corriente}. Cada cosa se mueve sola en el cliente: basta un aviso por segundo.
 */
final class Paisaje {
    /** Bloques por tick: tres puntos de textura. */
    static final double PASO = 3 / 16.0;
    private static final int LEJOS = 88, CUANTAS = 28, CADA = 20, DURA = 24, PACIENCIA = 400;
    /** Del suelo de la sala a la superficie del agua. */
    private static final double AGUA = -2.2;

    private record Pieza(BlockState b, float x, float y, float z, float ancho, float alto, float largo, float ladeo) {}

    static final class Cosa {
        final List<Pieza> piezas;
        final List<Display.BlockDisplay> partes = new ArrayList<>();
        double x, z, aparta;
        int reloj;
        Cosa(List<Pieza> piezas) { this.piezas = piezas; }
        /** La echan a un lado. */
        void apartar(int lado) { aparta = lado * 0.12; }
    }

    private final List<Cosa> cosas = new ArrayList<>();
    private Sala sala;
    private int reloj;

    void tick(Circulo c, Sala s) {
        if (s != sala) quitar();
        if (s == null) return;
        var azar = c.azar();
        if (sala == null) {
            sala = s;
            for (int i = 0; i < CUANTAS; i++) cualquiera(c, -LEJOS + 2.0 * LEJOS * i / CUANTAS);
        }
        reloj++;
        if (reloj % (int) (2 * LEJOS / PASO / CUANTAS) == 0) cualquiera(c, LEJOS);
        for (var i = cosas.iterator(); i.hasNext(); ) {
            Cosa q = i.next();
            q.z -= PASO;
            q.x += q.aparta;
            if (q.z < -LEJOS) {
                q.partes.forEach(Display::discard);
                i.remove();
            } else if (q.partes.isEmpty() || q.partes.get(0).isRemoved()) crear(c, q);
            else if (q.reloj++ % CADA == 1 || q.aparta != 0 && q.reloj % 5 == 0) mover(c, q);
        }
        if (reloj % 3 == 0) {
            // la estela, a los dos costados y por detrás
            var agua = new BlockParticleOption(ParticleTypes.BLOCK, Registros.AGUANEGRA.get().defaultBlockState());
            for (int l = -1; l <= 1; l += 2) {
                Vec3 p = c.en(s.id, l * (s.ancho + 0.6), AGUA + 0.3, s.largo - 5 - azar.nextInt(6));
                c.mundo().sendParticles(agua, p.x, p.y, p.z, 2, 0.2, 0.05, 0.8, 0.05);
                p = c.en(s.id, l * azar.nextInt(5), AGUA + 0.3, -s.largo - 1.5);
                c.mundo().sendParticles(ParticleTypes.SPLASH, p.x, p.y, p.z, 2, 0.8, 0, 0.4, 0);
            }
        }
        if (reloj % 46 == 0) Reglas.sonar(c, c.en(s.id, 0, 0, s.largo), SoundEvents.BOAT_PADDLE_WATER, 1.1F, 0.5F + azar.nextFloat() * 0.2F);
        if (reloj % 130 == 0) Reglas.sonar(c, c.en(s.id, 0, 0, 0), SoundEvents.WOOD_STEP, 1.2F, 0.4F);
    }

    private void mover(Circulo c, Cosa q) {
        Vec3 p = c.en(sala.id, q.x + q.aparta * 5, AGUA, q.z - PASO * DURA);
        for (var d : q.partes) d.setPos(p);
    }

    private void cualquiera(Circulo c, double z) {
        var azar = c.azar();
        int lado = azar.nextBoolean() ? 1 : -1;
        poner(c, forma(azar.nextInt(6), azar.nextInt(4), azar.nextFloat()), lado * (sala.ancho + 5 + azar.nextInt(28)), z);
    }

    /** Un peñasco que viene derecho por ese costado y que tarda en llegar los ticks que se tarda en andar {@code lejos}. */
    Cosa escollo(Circulo c, Sala s, int lado, double lejos) {
        if (sala == null) sala = s;
        BlockState r = Blocks.BLACKSTONE.defaultBlockState(), m = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
        return poner(c, List.of(new Pieza(r, -2, -1, -2, 4, 3.4F, 4, 6), new Pieza(m, -1.4F, 1.6F, -1.2F, 2.6F, 2.2F, 2.6F, -9), new Pieza(r, -0.6F, 3, -0.8F, 1.3F, 2.2F, 1.4F, 14),
                new Pieza(Registros.FURIOSO.get().de(lado > 0 ? Direction.EAST : Direction.WEST, 2), -lado * 2.4F - 0.5F, 0, -0.5F, 1.4F, 1.4F, 1.4F, 0)), lado * (s.ancho + 1.5), lejos);
    }

    private Cosa poner(Circulo c, List<Pieza> piezas, double x, double z) {
        Cosa q = new Cosa(piezas);
        q.x = x;
        q.z = z;
        cosas.add(q);
        crear(c, q);
        return q;
    }

    /** Recién llegados, ese trozo de mundo puede no estar aún en marcha: lo que se crea ahí no se ve nunca. Se espera, sin dejar de avanzar. */
    private void crear(Circulo c, Cosa q) {
        Vec3 sitio = c.en(sala.id, q.x, AGUA, q.z);
        if (reloj < PACIENCIA && !c.mundo().isPositionEntityTicking(net.minecraft.core.BlockPos.containing(sitio))) return;
        q.partes.clear();
        q.reloj = 0;
        for (Pieza p : q.piezas) {
            Display.BlockDisplay d = Registros.FERETRO.get().create(c.mundo());
            CompoundTag n = new CompoundTag(), forma = new CompoundTag();
            n.put("block_state", NbtUtils.writeBlockState(p.b));
            n.putInt("teleport_duration", DURA);
            n.putFloat("view_range", 2.5F);
            float a = p.ladeo * Mth.DEG_TO_RAD / 2;
            forma.put("translation", Feretro.lista(p.x, p.y, p.z));
            forma.put("left_rotation", Feretro.lista(0, 0, Mth.sin(a), Mth.cos(a)));
            forma.put("scale", Feretro.lista(p.ancho, p.alto, p.largo));
            forma.put("right_rotation", Feretro.lista(0, 0, 0, 1));
            n.put("transformation", forma);
            d.load(d.saveWithoutId(new CompoundTag()).merge(n));
            d.setPos(sitio);
            d.setOldPosAndRot();
            c.mundo().addFreshEntity(d);
            q.partes.add(d);
        }
    }

    private static List<Pieza> forma(int cual, int giro, float k) {
        BlockState tronco = Blocks.DARK_OAK_WOOD.defaultBlockState(), teja = Blocks.DARK_PRISMARINE.defaultBlockState(), piedra = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        Direction d = Direction.from2DDataValue(giro);
        float alto = 6 + k * 6, cae = (k - 0.5F) * 24;
        return switch (cual) {
            // un árbol muerto, con sus ramas
            case 0, 1 -> List.of(new Pieza(tronco, -0.5F, -1, -0.5F, 1, alto, 1, cae * 0.4F), new Pieza(tronco, 0, alto * 0.55F, -0.2F, 3.4F, 0.45F, 0.45F, 34),
                    new Pieza(tronco, -0.2F, alto * 0.7F, -0.2F, 0.4F, 3, 0.4F, 52), new Pieza(tronco, -0.2F, alto * 0.35F, 0, 0.4F, 2.4F, 0.4F, -48));
            // lo que asoma de una casa
            case 2 -> List.of(new Pieza(teja, -3.2F, -1, -3, 6.4F, 1.6F, 6, cae * 0.3F), new Pieza(teja, -2, 0.5F, -3, 4, 1.4F, 6, cae * 0.3F), new Pieza(teja, -0.8F, 1.8F, -3, 1.6F, 1.1F, 6, cae * 0.3F),
                    new Pieza(piedra, 1, 0, 0.6F, 1, 4.2F, 1, cae * 0.3F));
            // un poste con su farol
            case 3 -> List.of(new Pieza(tronco, -0.15F, -1, -0.15F, 0.3F, 5.4F, 0.3F, cae * 0.5F), new Pieza(tronco, 0, 4, -0.1F, 1.1F, 0.2F, 0.2F, 0),
                    new Pieza(Blocks.LANTERN.defaultBlockState(), 0.5F, 3, -0.5F, 1, 1, 1, 0));
            // un ataúd a la deriva, y uno que todavía lo empuja
            case 4 -> List.of(new Pieza(Registros.ATAUD.get().de(d, 2 + giro % 2), -0.7F, -0.2F, -0.7F, 1.4F, 1.4F, 1.4F, cae * 0.4F), new Pieza(Registros.FURIOSO.get().de(d, 3), 0.9F, -0.3F, -0.5F, 1.2F, 1.2F, 1.2F, 0));
            // los que siguen a lo suyo
            default -> List.of(new Pieza(Registros.FURIOSO.get().de(d, giro % 2 == 0 ? 0 : 3), -0.7F, -0.9F, -0.7F, 1.4F, 1.4F, 1.4F, 0), new Pieza(Registros.FURIOSO.get().de(d.getOpposite(), 2), 1, -0.2F, 0.6F, 1.3F, 1.3F, 1.3F, 0));
        };
    }

    void quitar() {
        for (Cosa q : cosas) q.partes.forEach(Display::discard);
        cosas.clear();
        sala = null;
        reloj = 0;
    }
}
