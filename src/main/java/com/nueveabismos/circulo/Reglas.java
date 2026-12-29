package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.almas.Almas;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.Olvidado;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Lo que cambia las reglas de una pelea, para cualquier círculo. Van debajo de «pelea», con «java nombre datos...»; se pueden juntar varias. */
final class Reglas {
    private static final Hermano[] DOS = {Hermano.SEPULTURERO, Hermano.CAMPANERO};

    private Reglas() {}

    static void apuntar() {
        Ganchos.accion("leccion", Leccion::new);
        Ganchos.accion("desprendimiento", Desprendimiento::new);
        Ganchos.accion("llamado", Llamado::new);
        Ganchos.accion("tapar", Tapar::new);
        Ganchos.accion("cebo", Cebo::new);
        Ganchos.accion("puja", Puja::new);
        Ganchos.accion("rina", Rina::new);
        Ganchos.accion("culpa", Culpa::new);
        ReglasPalacio.apuntar();
    }

    /** Todas las de esa pelea, como si fueran una. */
    static Ganchos.Accion juntas(Circulo c, Orden o) {
        List<Ganchos.Accion> todas = new ArrayList<>();
        for (String r : o.claves()) {
            List<String> d = List.of(r.split(" "));
            Ganchos.Accion a = Ganchos.accion(o.nodo(), d.get(0)).get();
            a.empezar(c, d.subList(1, d.size()));
            todas.add(a);
        }
        return new Ganchos.Accion() {
            @Override
            public boolean tick(Circulo c, List<ServerPlayer> dos) {
                todas.forEach(a -> a.tick(c, dos));
                return false;
            }
            @Override public <A extends Ganchos.Accion> A busca(Class<A> cual) { return todas.stream().filter(cual::isInstance).map(cual::cast).findFirst().orElse(null); }
            @Override public void campana(Circulo c, BlockPos p) { todas.forEach(a -> a.campana(c, p)); }
            @Override public void palanca(Circulo c, BlockPos p) { todas.forEach(a -> a.palanca(c, p)); }
            @Override public void flecha(Circulo c, BlockPos p) { todas.forEach(a -> a.flecha(c, p)); }
            @Override public void mazazo(Circulo c, BlockPos p) { todas.forEach(a -> a.mazazo(c, p)); }
            @Override public int queda() { return todas.stream().mapToInt(Ganchos.Accion::queda).max().orElse(0); }
            @Override public BlockPos pide(Circulo c) { return todas.stream().map(a -> a.pide(c)).filter(java.util.Objects::nonNull).findFirst().orElse(null); }
            @Override public void acabar(Circulo c) { todas.forEach(a -> a.acabar(c)); }
        };
    }

    static void decir(ServerPlayer j, String clave, Object... con) { j.displayClientMessage(Component.translatable("pista.nueveabismos." + clave, con), true); }
    static void sonar(Circulo c, Vec3 p, SoundEvent s, float volumen, float tono) { c.mundo().playSound(null, p.x, p.y, p.z, s, SoundSource.BLOCKS, volumen, tono); }
    static boolean enPie(List<ServerPlayer> todos) { return todos.size() >= 2 && todos.stream().noneMatch(Caidos::caido); }

    /** «java leccion [espera] golpe parry...»: consejos uno tras otro. El de rematar sale solo cuando hay a quién. */
    static final class Leccion implements Ganchos.Accion {
        private static final int CADA = 110, ALCANCE = 7;
        private static final Map<String, String[]> TECLAS = Map.of(
                "golpe", new String[] {"key.attack"}, "parry", new String[] {"key.use"}, "esquivar", new String[] {"key.nueveabismos.esquiva"},
                "fijar", new String[] {"key.nueveabismos.fijar"}, "especial", new String[] {"key.nueveabismos.especial", "key.nueveabismos.furia"},
                "lapidario", new String[] {"key.use", "key.attack"}, "rojo", new String[] {"key.nueveabismos.esquiva"},
                "remate", new String[] {"key.nueveabismos.rematar"});
        private List<String> consejos = List.of();
        private int reloj;

        @Override
        public void empezar(Circulo c, List<String> datos) {
            boolean espera = datos.get(0).matches("\\d+");
            reloj = -(espera ? Integer.parseInt(datos.get(0)) : 30);
            consejos = espera ? datos.subList(1, datos.size()) : datos;
        }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (++reloj % 20 != 0) return false;
            for (ServerPlayer j : todos) {
                if (Caidos.caido(j)) continue;
                if (c.enemigos().stream().anyMatch(e -> e.sePuedeRematar() && e.distanceTo(j) < ALCANCE)) decir(j, "remate");
                else if (reloj >= 0 && reloj / CADA < consejos.size()) decir(j, consejos.get(reloj / CADA));
            }
            return false;
        }

        private static void decir(ServerPlayer j, String cual) {
            String[] t = TECLAS.getOrDefault(cual, new String[0]);
            Object[] con = new Object[t.length];
            for (int i = 0; i < t.length; i++) con[i] = Component.keybind(t[i]);
            Reglas.decir(j, "leccion." + cual, con);
        }
    }

    /** «java desprendimiento cada»: caen piedras donde se pelea. Avisan en el suelo y hieren a cualquiera, también a los enemigos. */
    static final class Desprendimiento implements Ganchos.Accion {
        static final int AVISO = 34;
        private static final double ALTO = 17;
        private static final float RADIO = 2.2F, DANO = 5, DANO_ENEMIGO = 16, AGUANTE = 20;
        private int cada, reloj;

        @Override public void empezar(Circulo c, List<String> datos) { cada = Integer.parseInt(datos.get(0)); }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            if (++reloj < 60) return false;
            if (reloj < 240 && reloj % 20 == 0) for (ServerPlayer j : todos) decir(j, "regla.desprendimiento");
            if (reloj % cada != 0 || c.enemigos().isEmpty()) return false;
            // una junto a un hermano, por turnos, y otra sobre los enemigos
            ServerPlayer j = todos.get(reloj / cada % todos.size());
            if (!Caidos.caido(j)) caer(c, claro(c, j.position()));
            caer(c, claro(c, c.enemigos().get(c.azar().nextInt(c.enemigos().size())).position()));
            return false;
        }

        /** El suelo despejado de la sala más cercano a ese punto. */
        static Vec3 claro(Circulo c, Vec3 p) {
            Vec3 mejor = null;
            for (long l : c.campo().claros) {
                Vec3 q = Vec3.atBottomCenterOf(BlockPos.of(l).offset(c.origen()));
                if (mejor == null || q.distanceToSqr(p) < mejor.distanceToSqr(p)) mejor = q;
            }
            return mejor;
        }

        static void caer(Circulo c, Vec3 suelo) {
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, suelo, 0, RADIO, AVISO);
            sonar(c, suelo, SoundEvents.POINTED_DRIPSTONE_LAND, 1.4F, 0.5F);
            Piedra.soltar(c.mundo(), suelo, ALTO, AVISO, p -> golpear(c, p));
        }

        static void golpear(Circulo c, Vec3 p) {
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 0.9F);
            sonar(c, p, SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 0.8F);
            // las almas de quien muera debajo son para los dos, como siempre
            List<ServerPlayer> todos = c.hermanos();
            for (ServerPlayer j : todos) {
                if (cerca(j.position(), p) && !Caidos.caido(j) && !Combate.esquivando(j)) j.hurt(j.damageSources().generic(), DANO * c.progreso().dificultad().dano);
            }
            if (todos.isEmpty()) return;
            for (EnemigoAbismo e : c.mundo().getEntitiesOfClass(EnemigoAbismo.class, new AABB(p, p).inflate(RADIO + 1), e -> e.isAlive() && cerca(e.position(), p))) {
                e.invulnerableTime = 0;
                if (!e.hurt(e.damageSources().playerAttack(todos.get(0)), DANO_ENEMIGO) || !e.isAlive()) continue;
                e.perderAguante(AGUANTE, true);
                e.derribar();
            }
        }

        private static boolean cerca(Vec3 a, Vec3 p) { return a.subtract(p).horizontalDistance() < RADIO + 0.2 && Math.abs(a.y - p.y) < 3; }
    }

    /** «java llamado»: suena un timbre y llaman a uno. Todos van a por él un rato; mientras, su hermano les pega por la espalda y les duele más. */
    static final class Llamado implements Ganchos.Accion {
        static final int PRIMERA = 140, DURA = 170, CADA = 400;
        private int reloj, turno;
        private ServerPlayer quien;

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            int t = ++reloj - PRIMERA;
            if (quien != null && (t % CADA >= DURA || !enPie(todos) || !todos.contains(quien))) soltar(c);
            if (t >= 0 && t % CADA == 0 && enPie(todos) && c.enemigos().size() > 1) {
                quien = todos.get(turno++ % todos.size());
                Efecto.sobre(quien, Efecto.Clase.LLAMADO, 0, 1, DURA);
                for (ServerPlayer j : todos) sonar(c, j.position(), SoundEvents.BELL_BLOCK, 1.4F, 1.7F);
            }
            if (quien == null) return false;
            c.enemigos().forEach(e -> e.atender(quien));
            if (t % 20 == 0) for (ServerPlayer j : todos) decir(j, j == quien ? "regla.llamado" : "regla.llamado.otro");
            return false;
        }

        private void soltar(Circulo c) {
            if (quien == null) return;
            Efecto.sobre(quien, Efecto.Clase.LLAMADO, 0, 0, 0);
            c.enemigos().forEach(e -> e.atender(null));
            quien = null;
        }

        @Override public void acabar(Circulo c) { soltar(c); }
    }

    /**
     * «java tapar cuántos x z x z...»: ataúdes abiertos de los que van saliendo enemigos, hasta esos por cada uno. Uno los tapa y el otro lo cubre.
     * Las almas de los que se quedan dentro no se pierden: así nunca conviene dejarlos abiertos.
     */
    static final class Tapar implements Ganchos.Accion {
        private static final int CADA = 130, GOLPES = 6, ENTRE = 4, SITIO = 6;

        private static final class Caja {
            BlockPos p;
            Vec3 centro;
            int quedan, golpes;
            boolean abierta = true;
        }

        private final List<Caja> cajas = new ArrayList<>();
        private final Map<Hermano, Caja> suya = new EnumMap<>(Hermano.class);
        private final Map<Hermano, Integer> ultima = new EnumMap<>(Hermano.class);
        private int reloj;

        @Override
        public void empezar(Circulo c, List<String> d) {
            Sala s = c.campo();
            for (int i = 1; i + 1 < d.size(); i += 2) {
                Caja k = new Caja();
                k.p = new BlockPos(s.x + Integer.parseInt(d.get(i)), s.y + 1, s.z + Integer.parseInt(d.get(i + 1)));
                if (!s.claros.contains(k.p.asLong())) throw new IllegalStateException("en «" + s.id + "» no cabe un ataúd en " + d.get(i) + " " + d.get(i + 1));
                k.centro = Vec3.atBottomCenterOf(k.p.offset(c.origen()));
                k.quedan = Integer.parseInt(d.get(0));
                poner(c, k, 3);
                cajas.add(k);
            }
        }

        private static void poner(Circulo c, Caja k, int tipo) { c.bloque(k.p.getX(), k.p.getY(), k.p.getZ(), Registros.ATAUD.get().de(Direction.NORTH, tipo)); }

        @Override
        public boolean tick(Circulo c, List<ServerPlayer> todos) {
            reloj++;
            if (reloj % 25 == 0) for (Caja k : cajas) if (k.abierta) Efecto.en(c.mundo(), Efecto.Clase.ANIMAS, k.centro.add(0, 0.6, 0), 3);
            if (reloj % 5 == 0) for (ServerPlayer j : todos) ofrecer(c, j, todos);
            if (reloj % 20 == 0 && reloj <= 160 && cajas.stream().anyMatch(k -> k.abierta)) for (ServerPlayer j : todos) decir(j, "regla.tapar");
            // de uno en uno, y solo si no están ya desbordados
            if (reloj % (CADA / cajas.size()) != 0 || reloj < CADA) return false;
            Caja k = cajas.get(reloj / (CADA / cajas.size()) % cajas.size());
            if (!k.abierta || k.quedan == 0 || c.enemigos().size() >= SITIO || c.enemigos().isEmpty()) return false;
            k.quedan--;
            c.refuerzo(Registros.RASTRERO.get(), alLado(c, k));
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, k.centro, 1);
            sonar(c, k.centro, SoundEvents.BARREL_OPEN, 1.5F, 0.5F);
            // vacío, ya no hace falta taparlo
            if (k.quedan == 0) cerrar(c, k);
            return false;
        }

        private void ofrecer(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
            Hermano h = Hermano.de(j);
            Caja mejor = null;
            // la misma tecla levanta al hermano y remata: eso va antes
            boolean otraCosa = todos.stream().anyMatch(Caidos::caido) || c.enemigos().stream().anyMatch(e -> (e.sePuedeRematar() || e.admiteOtroRemate()) && e.distanceTo(j) < Combate.ALCANCE_REMATE);
            if (!otraCosa) for (Caja k : cajas) if (k.abierta && (mejor == null || k.centro.distanceToSqr(j.position()) < mejor.centro.distanceToSqr(j.position()))) mejor = k;
            if (suya.get(h) == mejor) return;
            suya.put(h, mejor);
            Caja k = mejor;
            c.dar(h, k == null ? null : new Faena(k.centro, 2.4F, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.tapar"), true, x -> empujar(c, k, h, x)));
        }

        private void empujar(Circulo c, Caja k, Hermano h, ServerPlayer j) {
            if (!k.abierta || reloj - ultima.getOrDefault(h, -ENTRE) < ENTRE) return;
            ultima.put(h, reloj);
            sonar(c, k.centro, SoundEvents.WOOD_HIT, 1.2F, 0.5F + 0.08F * ++k.golpes);
            if (k.golpes < GOLPES) return;
            Almas.repartir(j, j, k.quedan * Olvidado.ALMAS);
            Efecto.en(c.mundo(), Efecto.Clase.LUZ, k.centro.add(0, 0.6, 0), 14);
            cerrar(c, k);
        }

        private void cerrar(Circulo c, Caja k) {
            k.abierta = false;
            poner(c, k, 2);
            sonar(c, k.centro, SoundEvents.BARREL_CLOSE, 1.6F, 0.5F);
        }

        private static Vec3 alLado(Circulo c, Caja k) {
            Vec3 mejor = null;
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                BlockPos p = k.p.offset(x, 0, z);
                if (Math.max(Math.abs(x), Math.abs(z)) < 2 || !c.campo().claros.contains(p.asLong())) continue;
                Vec3 v = new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
                if (mejor == null || c.azar().nextInt(3) == 0) mejor = v;
            }
            return mejor != null ? mejor : new Vec3(k.p.getX() + 0.5, k.p.getY() + 1, k.p.getZ() + 0.5);
        }

        @Override
        public void acabar(Circulo c) {
            for (Hermano h : DOS) c.dar(h, null);
            // al ganar se quedan ahí, tapados; si se reinicia la zona, se retiran
            for (Caja k : cajas) if (c.peleando()) c.bloque(k.p.getX(), k.p.getY(), k.p.getZ(), Blocks.AIR.defaultBlockState()); else poner(c, k, 2);
        }
    }
}
