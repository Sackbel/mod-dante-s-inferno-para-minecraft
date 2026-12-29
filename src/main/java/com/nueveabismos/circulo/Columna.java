package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.Tema.Rol;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Palanca;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Una columna que el Badajo echa abajo. Cae hacia donde dice el archivo y, donde no había suelo, lo deja: por eso «abierta» es tumbada.
 * «encima»: cae sobre suelo firme y se queda en él, un bloque más alta.
 * Con argolla no basta el Badajo: mientras la base cede, Daniel tiene que tirar de ella.
 */
final class Columna {
    /** Pies de quien la golpea por su base: el centro de abajo. */
    final BlockPos base;
    final int dx, dz, alto;
    /** Donde tira la Segadora, o null. */
    final BlockPos argolla;
    /** Cómo está de pie, el suelo que deja al caer y lo que había ahí antes. */
    final Map<Long, BlockState> pie = new LinkedHashMap<>(), tendida = new LinkedHashMap<>(), antes = new LinkedHashMap<>();
    private final Tema tema;
    private final boolean encima, serrada;

    Columna(Tema tema, int x, int y, int z, int giro, int alto, boolean conArgolla, boolean encima, boolean serrada) {
        this.encima = encima;
        this.serrada = serrada;
        this.tema = tema;
        this.alto = alto;
        base = new BlockPos(x, y + 1, z);
        dx = giro == 90 ? -1 : giro == -90 ? 1 : 0;
        dz = giro == 0 ? 1 : giro == 180 ? -1 : 0;
        for (int k = 1; k <= alto; k++) for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) pie.put(BlockPos.asLong(x + a, y + k, z + c), fila(k, x + a, y + k, z + c));
        // la argolla va en una ménsula, por el lado al que cae
        int h = Math.min(5, alto - 1);
        argolla = conArgolla ? new BlockPos(x + dx * 2, y + h, z + dz * 2) : null;
        if (conArgolla) {
            pie.put(argolla.below().asLong(), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            pie.put(argolla.asLong(), Registros.PALANCA.get().defaultBlockState().setValue(Palanca.TIRADA, false));
        }
    }

    /** Agrietada por abajo, que es por donde se parte. */
    private BlockState fila(int k, int x, int y, int z) {
        if (k <= 2 && !serrada) return Registros.AGRIETADO.get().defaultBlockState();
        return tema.en(k == 3 || k >= alto - 1 ? Rol.REMATE : Rol.PILAR, x, y, z);
    }

    private BlockState astilla() { return serrada ? tema.en(Rol.PILAR, base.getX(), base.getY(), base.getZ()) : Registros.AGRIETADO.get().defaultBlockState(); }
    private net.minecraft.sounds.SoundEvent cruje() { return serrada ? SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR : SoundEvents.DEEPSLATE_BREAK; }

    /** Con todo lo demás ya puesto, dónde hará falta suelo. */
    void medir(Lienzo l) {
        int y = base.getY() - 1;
        for (int k = 2; k <= alto + 1; k++) for (int a = -1; a <= 1; a++) {
            int x = base.getX() + dx * k + dz * a, z = base.getZ() + dz * k + dx * a;
            if (encima) {
                long p = BlockPos.asLong(x, y + 1, z);
                if (Lienzo.alto(l.en(x, y, z)) != 1 || Lienzo.alto(l.en(p)) > 0) continue;
                antes.put(p, l.en(p));
                tendida.put(p, tema.en(Rol.PILAR, x, y + 1, z));
                continue;
            }
            if (Lienzo.alto(l.en(x, y, z)) > 0) continue;
            for (int h = 0; h <= 1; h++) {
                long p = BlockPos.asLong(x, y - h, z);
                // el agua que se vacía es de otro
                if (Lienzo.alto(l.en(p)) > 0 || l.profundas.contains(p)) continue;
                antes.put(p, l.en(p));
                tendida.put(p, tema.en(Rol.PILAR, x, y - h, z));
            }
        }
    }

    // --- La caída ----------------------------------------------------------------------------

    /** Ángulo, en grados, y ticks que tarda en llegar a él desde el anterior: cada vez más deprisa. */
    private static final int[][] CAE = {{6, 9}, {20, 6}, {46, 5}, {90, 5}};
    static final int DURA = 32;
    private static final int GOLPE = 26, ASIENTA = 5;
    private static final float DANO = 5, DANO_ENEMIGO = 40, AGUANTE = 60;

    /** La que está cayendo: hasta que toca suelo no es bloque, sino figura. */
    static final class Caida {
        final Puerta puerta;
        private final Columna c;
        private final List<Display> trozos = new ArrayList<>();
        private int reloj;

        Caida(Circulo n, Puerta p) {
            puerta = p;
            c = p.columna;
            Vec3 eje = eje(n);
            for (int k = 1; k <= c.alto; k++) trozos.add(Atrezo.bloque(n.mundo(), eje, c.fila(k, c.base.getX(), c.base.getY() + k - 1, c.base.getZ()), esquina(k), new Vector3f(3, 1, 3)));
            c.pie.keySet().forEach(q -> n.bloque(BlockPos.getX(q), BlockPos.getY(q), BlockPos.getZ(q), Blocks.AIR.defaultBlockState()));
            Reglas.sonar(n, eje, c.cruje(), 2, 0.5F);
            Reglas.sonar(n, eje, SoundEvents.WARDEN_AGITATED, 0.8F, 0.5F);
        }

        /** El borde de la base, a ras de suelo, sobre el que gira. */
        private Vec3 eje(Circulo n) { return Vec3.atBottomCenterOf(n.origen().offset(c.base)).add(c.dx * 1.5, 0, c.dz * 1.5); }
        private Vector3f esquina(int k) { return new Vector3f(-1.5F - c.dx * 1.5F, k - 1, -1.5F - c.dz * 1.5F); }

        /** Devuelve si ya está en el suelo. */
        boolean tick(Circulo n) {
            int t = 1;
            for (int[] f : CAE) {
                if (reloj == t) girar(f[0], f[1], 0);
                t += f[1];
            }
            if (reloj == GOLPE) golpear(n);
            // encaja en el hueco, para que se ande a ras de suelo
            if (reloj == GOLPE + 1 && !c.tendida.isEmpty()) girar(90, ASIENTA, c.encima ? -1.95F : -2.95F);
            return reloj++ >= DURA;
        }

        private void girar(int grados, int ticks, float baja) {
            float a = grados * Mth.DEG_TO_RAD;
            Quaternionf q = new Quaternionf().rotationAxis(a, c.dz, 0, -c.dx);
            for (int k = 1; k <= trozos.size(); k++) Atrezo.mover(trozos.get(k - 1), q.transform(esquina(k)).add(0, baja, 0), q, new Vector3f(3, 1, 3), ticks);
        }

        private void golpear(Circulo n) {
            Vec3 e = eje(n), d = new Vec3(c.dx, 0, c.dz);
            for (int k = 2; k <= c.alto; k += 4) {
                Vec3 p = e.add(d.scale(k));
                Efecto.en(n.mundo(), Efecto.Clase.PISOTON, p, 1.2F);
                n.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, c.astilla()), p.x, p.y + 0.4, p.z, 26, 1.4, 0.4, 1.4, 0.2);
            }
            Vec3 m = e.add(d.scale(c.alto / 2.0));
            Reglas.sonar(n, m, SoundEvents.GENERIC_EXPLODE.value(), 1.6F, 0.55F);
            Reglas.sonar(n, m, c.cruje(), 2, 0.4F);
            // a quien pilla debajo: a los hermanos los magulla; a los demás los aplasta
            for (ServerPlayer j : n.hermanos()) if (debajo(j.position().subtract(e)) && !Caidos.caido(j)) Tren.herir(n, j, DANO);
            if (n.hermanos().isEmpty()) return;
            for (EnemigoAbismo x : n.mundo().getEntitiesOfClass(EnemigoAbismo.class, new AABB(m, m).inflate(c.alto), x -> x.isAlive() && debajo(x.position().subtract(e)))) {
                x.invulnerableTime = 0;
                if (!x.hurt(x.damageSources().playerAttack(n.hermanos().get(0)), DANO_ENEMIGO) || !x.isAlive()) continue;
                x.perderAguante(AGUANTE, true);
                x.derribar();
            }
        }

        private boolean debajo(Vec3 v) {
            double a = v.x * c.dx + v.z * c.dz, l = Math.abs(v.x * c.dz + v.z * c.dx);
            return a > -0.5 && a < c.alto + 0.5 && l < 2 && Math.abs(v.y) < 3;
        }

        void quitar() { trozos.forEach(Display::discard); }
    }
}
