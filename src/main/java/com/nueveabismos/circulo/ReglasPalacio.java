package com.nueveabismos.circulo;

import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Amante;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.FarolPuesto;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Las reglas de pelea que trae el segundo círculo. Valen para cualquiera. */
final class ReglasPalacio {
    private ReglasPalacio() {}

    static void apuntar() {
        Ganchos.accion("rafagas", Rafagas::new);
        Ganchos.accion("velados", Velados::new);
        Ganchos.accion("baile", Baile::new);
    }

    /**
     * «java rafagas [campana]»: cada poco sopla fuerte desde un lado, y avisa antes. Arrastra a quien no tenga nada macizo a barlovento, también a
     * los enemigos; no puede con los pesados ni con los Amantes. Si se toca la campana, amaina un rato.
     */
    static final class Rafagas implements Ganchos.Accion {
        static final int CALMA = 130, AVISO = 26, RAFAGA = 40, AMAINA = 180;
        private static final float FUERZA = 0.085F;
        private static final double FUERZA_ENEMIGO = 0.07;
        private static final int[][] LADOS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        private BlockPos campana;
        private int reloj, quieto, lado;

        @Override
        public void empezar(Circulo c, List<String> datos) {
            if (!datos.isEmpty()) {
                campana = c.obra().campanas.get(datos.get(0));
                if (campana == null) throw new IllegalStateException("no hay ninguna campana «" + datos.get(0) + "»");
            }
            lado = c.azar().nextInt(4);
        }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (quieto > 0) {
                quieto--;
                return false;
            }
            int t = reloj++ % (CALMA + AVISO + RAFAGA);
            if (t < CALMA) return false;
            boolean sopla = t >= CALMA + AVISO;
            if (t == CALMA) {
                // nunca dos veces seguidas del mismo lado
                lado = (lado + 1 + c.azar().nextInt(3)) % 4;
                for (ServerPlayer j : todos) {
                    Reglas.sonar(c, j.position(), SoundEvents.ELYTRA_FLYING, 0.5F, 1.4F);
                    Reglas.decir(j, campana == null ? "regla.rafagas" : "regla.rafagas.campana");
                }
            }
            int dx = LADOS[lado][0], dz = LADOS[lado][1];
            for (ServerPlayer j : todos) {
                // las motas cruzan hacia donde va a empujar
                Vec3 p = j.position();
                for (int i = 0; i < (sopla ? 4 : 1); i++) {
                    double ancho = c.azar().nextDouble() * 6 - 3;
                    c.mundo().sendParticles(j, ParticleTypes.CLOUD, false, p.x + dx * (3 + i) + dz * ancho, p.y + 0.4 + c.azar().nextDouble() * 2, p.z + dz * (3 + i) + dx * ancho, 0, -dx, 0, -dz, sopla ? 0.8 : 0.25);
                }
                if (!sopla || Caidos.caido(j) || Vendaval.resguardado(c, j.blockPosition(), dx, dz)) continue;
                Paquetes.enviar(j, new Paquetes.Empuje(-dx * FUERZA, -dz * FUERZA));
                if (t % 10 == 0) Reglas.sonar(c, p, SoundEvents.PHANTOM_FLAP, 0.7F, 0.5F);
            }
            if (sopla) for (EnemigoAbismo e : c.enemigos()) if (!(e instanceof Amante) && !Vendaval.resguardado(c, e.blockPosition(), dx, dz)) e.ventear(-dx * FUERZA_ENEMIGO, -dz * FUERZA_ENEMIGO);
            return false;
        }

        @Override
        public void campana(Circulo c, BlockPos p) {
            if (!p.equals(campana)) return;
            quieto = AMAINA;
            reloj = 0;
        }
    }

    /**
     * «java velados [radio]»: lejos del Farol, los enemigos son casi aire. El que lo lleva los alumbra y su hermano les pega; lo alumbrado tarda un
     * poco en borrarse. Si quien lleva el Farol no está en pie, se dejan ver: nadie se queda peleando con el aire.
     */
    static final class Velados implements Ganchos.Accion {
        private static final int QUEDA = 40;
        private final Map<Integer, Integer> visto = new HashMap<>();
        private double radio = 7;
        private int reloj;

        @Override public void empezar(Circulo c, List<String> datos) { if (!datos.isEmpty()) radio = Double.parseDouble(datos.get(0)); }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (++reloj % 5 != 0) return false;
            ServerPlayer farolero = null;
            for (ServerPlayer j : todos) if (Hermano.de(j) == Hermano.SEPULTURERO && !Caidos.caido(j)) farolero = j;
            List<Vec3> luces = new ArrayList<>();
            if (farolero != null) {
                if (Arma.de(farolero) == Arma.FAROL) luces.add(farolero.position());
                for (FarolPuesto f : c.mundo().getEntitiesOfClass(FarolPuesto.class, new AABB(farolero.blockPosition()).inflate(40))) luces.add(f.position());
            }
            for (EnemigoAbismo e : c.enemigos()) {
                boolean luz = farolero == null;
                for (Vec3 v : luces) luz |= v.distanceToSqr(e.position()) < radio * radio;
                if (luz) visto.put(e.getId(), reloj);
                boolean velo = reloj - visto.getOrDefault(e.getId(), -QUEDA) >= QUEDA;
                if (e.velado() && !velo) {
                    c.mundo().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 10, 0.3, 0.5, 0.3, 0.02);
                    Reglas.sonar(c, e.position(), SoundEvents.SOUL_ESCAPE.value(), 1, 1.2F);
                }
                // se repite: el juego borra lo invisible cada vez que recuenta los efectos
                e.velar(velo);
                // un rastro de humo: se intuye por dónde vienen
                if (velo) c.mundo().sendParticles(ParticleTypes.SMOKE, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ(), 4, 0.25, e.getBbHeight() * 0.25, 0.25, 0.005);
            }
            if (reloj % 20 == 0 && reloj >= 40 && reloj <= 260) for (ServerPlayer j : todos) Reglas.decir(j, j == farolero ? "regla.velados" : "regla.velados.otro");
            return false;
        }

        @Override public void acabar(Circulo c) { c.enemigos().forEach(e -> e.velar(false)); }
    }

    /**
     * «java baile cada»: suena un vals y un aro de luz pide pareja. Si los dos hermanos aguantan dentro a la vez, todos se paran a mirarlos; si nadie
     * sale a bailar, los Amantes se desatan.
     */
    static final class Baile implements Ganchos.Accion {
        static final int PRIMERO = 110, DURA = 170, AGUANTAR = 20, EMBELESO = 90;
        static final float RADIO = 2.3F;
        private static final double LEJOS = 9;
        /** Vals propio, a seis ticks por tiempo: cada compás, un bajo y dos golpes, con la melodía encima. En semitonos desde el fa sostenido. */
        private static final int[] MELODIA = {13, -9, 12, 10, -9, 8, 6, -9, 5, 6, 8, 10, 15, -9, 13, 12, -9, 10, 8, 10, 12, 13, -9, -9}, BAJO = {1, 6, 3, 8, 1, 6, 3, 1};
        private int cada, reloj, juntos;
        private Vec3 sitio;
        private int queda;

        @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

        Vec3 sitio() { return sitio; }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            int t = ++reloj - PRIMERO;
            if (sitio == null) {
                if (t < 0 || t % cada != 0 || !Reglas.enPie(todos) || c.enemigos().isEmpty()) return false;
                sitio = elegir(c, todos.get(0).position().lerp(todos.get(1).position(), 0.5));
                queda = DURA;
                juntos = 0;
            }
            queda--;
            boolean dentro = todos.size() >= 2;
            for (ServerPlayer j : todos) dentro &= !Caidos.caido(j) && j.position().subtract(sitio).horizontalDistance() <= RADIO && Math.abs(j.getY() - sitio.y) < 2;
            juntos = dentro ? juntos + 1 : Math.max(0, juntos - 2);
            if (queda % 4 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, sitio, juntos / (float) AGUANTAR, RADIO, 12);
            if ((DURA - queda) % 6 == 1) nota(c, (DURA - queda) / 6);
            if (queda % 20 == 0) for (ServerPlayer j : todos) Reglas.decir(j, "regla.baile");
            if (juntos >= AGUANTAR) {
                c.enemigos().forEach(e -> e.embelesar(EMBELESO));
                Efecto.en(c.mundo(), Efecto.Clase.LUZ, sitio.add(0, 0.8, 0), 14);
                Reglas.sonar(c, sitio, SoundEvents.PLAYER_LEVELUP, 1, 1.4F);
                for (ServerPlayer j : todos) Reglas.decir(j, "regla.baile.bien");
                sitio = null;
            } else if (queda <= 0) {
                for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Amante a && !a.surgiendo()) a.enloquecer();
                Reglas.sonar(c, sitio, SoundEvents.GLASS_BREAK, 1.4F, 0.5F);
                sitio = null;
            }
            return false;
        }

        /** Despejado alrededor y ni encima de ellos ni en la otra punta. */
        private static Vec3 elegir(Circulo c, Vec3 desde) {
            Vec3 mejor = null;
            double cuanto = Double.MAX_VALUE;
            for (long l : c.campo().claros) {
                BlockPos p = BlockPos.of(l);
                boolean libre = true;
                for (int x = -2; x <= 2 && libre; x++) for (int z = -2; z <= 2; z++) libre &= c.campo().claros.contains(p.offset(x, 0, z).asLong());
                if (!libre) continue;
                Vec3 q = Vec3.atBottomCenterOf(p.offset(c.origen()));
                double mal = Math.abs(q.distanceTo(desde) - LEJOS) + c.azar().nextDouble() * 4;
                if (mal >= cuanto) continue;
                cuanto = mal;
                mejor = q;
            }
            return mejor != null ? mejor : desde;
        }

        private void nota(Circulo c, int n) {
            int m = MELODIA[n % MELODIA.length], b = BAJO[n / 3 % BAJO.length];
            if (m != -9) Reglas.sonar(c, sitio, SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, tono(m));
            Reglas.sonar(c, sitio, (n % 3 == 0 ? SoundEvents.NOTE_BLOCK_BASS : SoundEvents.NOTE_BLOCK_HARP).value(), 1.1F, tono(n % 3 == 0 ? b : b + 7));
        }

        private static float tono(int semitonos) { return (float) Math.pow(2, (semitonos - 12) / 12.0); }
    }
}
