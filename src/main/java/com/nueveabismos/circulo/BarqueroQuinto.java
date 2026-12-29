package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Barquero;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Furioso;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Voces;
import com.nueveabismos.juego.Atrezo;
import com.nueveabismos.juego.Hermano;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.nueveabismos.circulo.JefesPrimero.otro;
import static com.nueveabismos.circulo.JefesPrimero.pista;

/**
 * ALTO: destripa. «java barquero»: el jefe del quinto círculo, en la sala «quilla» y bajo ella, en «hondon».
 * Fase 1: se apoya en una borda y el casco se vence hacia él; solo si un hermano hace contrapeso al otro lado tiene que agarrarse y dejar de cubrirse. Fase 2: el
 * agua cubre las tablas y de ella salen manos; David parte la base de un mástil y Daniel se lo echa encima, y el mástil caído es además suelo seco. Fase 3: busca a
 * un hermano por debajo del casco y lo mete en el fondo; el otro tiene doce segundos para hacerle soltar.
 */
final class BarqueroQuinto extends JefesPrimero.Pelea<Barquero> {
    static final String PRESENTACION = "quinto.barquero", SALA = "quilla", HONDON = "hondon";
    /** Por dónde asoma: a los lados y, el último, a popa. */
    static final double[][] PUESTOS = {{22, 2}, {-22, 2}, {0, 28}};
    static final String[] MASTILES = {"mastil_uno", "mastil_dos", "mastil_tres"};
    static final int POPA = 2;
    static final int VUELCO = 150, PRESO = 240, FORCEJEOS = 10;
    static final double CONTRAPESO = 8;
    /** Partes de su vida: lo que le quita un mástil, lo que aguanta en un lado, lo que hay que hacerle para que suelte, y lo que gana si no. */
    static final float MASTIL = 0.07F, SE_CANSA = 0.09F, SUELTA = 0.034F, GANA = 0.03F;
    private static final float[] CAMBIOS = {0.7F, 0.42F};
    private static final int ESTANCIA = 460, CADA_FURIOSO = 130, SUBE = 70, CADA_GARRA = 230, ENTRE = 5, FIJA = 9;
    private static final double GARRA = 2.4;

    private final EscenasBarquero.Andamio andamio = new EscenasBarquero.Andamio();
    private int enEscena, puesto = POPA, estancia, furioso = 90;
    private float alLlegar;

    BarqueroQuinto() { super(Barquero.class); }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.17F; }

    /** Mientras no ceda la base, no hay de qué tirar. */
    @Override public void empezar(Circulo c, List<String> datos) { argollas(c, -1); }

    private void argollas(Circulo c, int suelta) {
        for (int i = 0; i < 3; i++) if (!tumbado(c, i)) c.tirada(c.obra().puertas.get(MASTILES[i]).columna.argolla, i != suelta);
    }

    private static Vec3 en(Circulo c, double x, double y, double z) { return c.en(SALA, x, y, z); }
    private static Vec3 sitio(Circulo c, int i) { return en(c, PUESTOS[i][0], 0, PUESTOS[i][1]); }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Barquero j = jefe;
        c.cita(Cita.en(new Plato(c, SALA, 0, -14).p(0, 0, 0), () -> EscenasBarquero.entrada(c, j), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        andamio.quitar(c);
        if (enEscena > 0) {
            // han fallado un botón y se vuelve a pelear
            enEscena = 0;
            c.recoger();
            if (jefe != null) {
                jefe.setNoAi(false);
                jefe.sinRemo(false);
                jefe.setPos(sitio(c, POPA));
            }
        }
        if (jefe == null) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Barquero b) {
            // la oleada lo saca en la cubierta: su sitio está fuera de ella
            b.setPos(sitio(c, POPA));
            b.setYRot(180);
            b.setYBodyRot(180);
            b.setYHeadRot(180);
        }
        if (jefe != null && !jefe.isAlive()) limpiar(c, todos);
        marea(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        if (jefe.accion() == Accion.CAMBIAR) {
            if (jefe.tiempoAccion() <= 2) {
                sacar(c, todos, false);
                enderezar(c);
                if (cayendo == 0) argollas(c, -1);
                cede = 0;
                estancia = 0;
                proxima = 90;
                manos.acabar(c);
                subir = jefe.fase() == 2;
                if (subir) manos.empezar(c, List.of());
            }
            return;
        }
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            sacar(c, todos, false);
            manos.acabar(c);
            jefe.abrir(20);
            for (ServerPlayer j : todos) if (reloj % 10 == 0) pista(j, "barquero.abierto");
            return;
        }
        // una escena lo devuelve a popa a medio viaje: antes de nada, a su sitio
        if (!jefe.buceando() && jefe.position().distanceTo(sitio(c, puesto)) > 1.5) {
            irse(c, puesto);
            return;
        }
        switch (jefe.fase()) {
            case 1 -> inclinado(c, todos);
            case 2 -> anegado(c, todos);
            default -> hondura(c, todos);
        }
        if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    /** A otro sitio por debajo del casco. Devuelve si ha podido. */
    private boolean irse(Circulo c, int i) {
        if (i == puesto && jefe.position().distanceTo(sitio(c, i)) < 1 || !jefe.bucear(sitio(c, i))) return false;
        puesto = i;
        estancia = Math.round(ESTANCIA * jefe.dificultad().espera);
        alLlegar = jefe.getHealth();
        return true;
    }

    /** Suben por donde se les diga, y nunca más de esos. */
    private void traer(Circulo c, int tope, Vec3 p) {
        if (furioso > 0) furioso--;
        if (furioso > 0 || !jefe.libre()) return;
        furioso = Math.round(CADA_FURIOSO * jefe.dificultad().espera);
        if (c.enemigos().stream().filter(e -> e instanceof Furioso && e.isAlive()).count() >= tope) return;
        c.refuerzo(Registros.AHOGADO.get(), Reglas.Desprendimiento.claro(c, p).subtract(Vec3.atLowerCornerOf(c.origen())));
    }

    private double azar(Circulo c, double r) { return (c.azar().nextDouble() * 2 - 1) * r; }

    // --- 1. El peso -------------------------------------------------------------------------------------------

    private int vence;
    private boolean contrapesado;

    /** 1 si está en la borda de +x, -1 en la otra, 0 a popa. */
    private int lado() { return puesto == 0 ? 1 : puesto == 1 ? -1 : 0; }
    private double fuera(Circulo c, ServerPlayer j) { return (en(c, 0, 0, 0).x - j.getX()) * lado(); }

    private void inclinado(Circulo c, List<ServerPlayer> todos) {
        if (puesto == POPA) {
            irse(c, 0);
            return;
        }
        if (jefe.buceando()) {
            jefe.cubrir(true);
            vence = 0;
            return;
        }
        contrapesado = todos.stream().anyMatch(j -> !Caidos.caido(j) && fuera(c, j) > CONTRAPESO);
        jefe.cubrir(!contrapesado);
        if (reloj % 10 == 0) Efecto.en(c.mundo(), Efecto.Clase.LADEO, en(c, 0, 0, 0), lado() * (contrapesado ? 0.3F : 0.45F + 0.55F * vence / VUELCO), 1, 16);
        // a quien hace contrapeso no le falta compañía
        traer(c, 3, en(c, -lado() * 14, 0, azar(c, 14)));
        if (!Reglas.enPie(todos) || jefe.accion() == Accion.CAMBIAR) return;
        if (contrapesado) vence = Math.max(0, vence - 4);
        else if (!jefe.abierto() && ++vence >= VUELCO) {
            volcar(c, todos);
            return;
        }
        if (vence > 40) {
            for (ServerPlayer j : todos) if (!Caidos.caido(j)) Paquetes.enviar(j, new Paquetes.Empuje(lado() * 0.03F * vence / VUELCO, 0));
            if (vence % 20 == 0) Reglas.sonar(c, en(c, 0, 0, 0), SoundEvents.WOOD_BREAK, 2, 0.4F + 0.3F * vence / VUELCO);
        }
        // cambia de borda, y con ella, quién pega y quién sostiene
        if (--estancia <= 0 || alLlegar - jefe.getHealth() > jefe.getMaxHealth() * SE_CANSA) irse(c, 1 - puesto);
    }

    /** El casco se vence del todo y una ola lo cruza de lado a lado. */
    private void volcar(Circulo c, List<ServerPlayer> todos) {
        vence = 0;
        for (double z = -16; z <= 20; z += 6) Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, en(c, lado() * 12, 0, z), 3);
        Efecto.en(c.mundo(), Efecto.Clase.LADEO, en(c, 0, 0, 0), lado() * 1.6F, 1, 24);
        for (ServerPlayer j : todos) {
            Reglas.sonar(c, j.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.4F);
            doler(j, 7);
            j.knockback(1.4, -lado(), 0);
            j.hurtMarked = true;
            pista(j, "barquero.vuelco");
        }
        jefe.heal(jefe.getMaxHealth() * 0.02F);
        callado = reloj + 50;
    }

    /** Nunca mata a nadie él solo. */
    private void doler(ServerPlayer j, float dano) {
        if (Caidos.caido(j)) return;
        j.invulnerableTime = 0;
        j.hurt(jefe.damageSources().mobAttack(jefe), Math.min(dano * jefe.dificultad().dano, Math.max(0, j.getHealth() - 1)));
    }

    private void enderezar(Circulo c) {
        vence = 0;
        contrapesado = false;
        Efecto.en(c.mundo(), Efecto.Clase.LADEO, en(c, 0, 0, 0), 0, 0, 1);
    }

    // --- 2. El agua y los mástiles ----------------------------------------------------------------------------------

    private final Quinto.Manos manos = new Quinto.Manos();
    /** De la borda hacia dentro: por ese orden entra, y por el contrario se va. */
    private LongArrayList tablas;
    private int mojadas;
    private boolean subir;
    private int golpes, cede, cayendo;

    private static final BlockState AGUA = Registros.AGUANEGRA.get().defaultBlockState();

    @Override public int queda() { return cede; }

    private void marea(Circulo c) {
        if (tablas == null) {
            if (!subir) return;
            medir(c);
        }
        int cuantas = Math.max(1, tablas.size() / SUBE);
        for (int i = 0; i < cuantas && subir && mojadas < tablas.size(); i++) mojar(c, tablas.getLong(mojadas++));
        for (int i = 0; i < cuantas && !subir && mojadas > 0; i++) secar(c, tablas.getLong(--mojadas));
        if (mojadas > 0 && mojadas < tablas.size() && reloj % 10 == 0) for (ServerPlayer j : c.hermanos()) Reglas.sonar(c, j.position(), SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 1.6F, 0.5F);
    }

    private void medir(Circulo c) {
        Sala s = c.sala(SALA);
        List<Long> l = new ArrayList<>();
        for (int x = s.x - s.ancho; x <= s.x + s.ancho; x++) for (int z = s.z - s.largo; z <= s.z + s.largo; z++)
            if (s.dentro(x, z) && Lienzo.alto(c.obra().hay(x, s.y, z)) == 1 && c.obra().hay(x, s.y + 1, z).isAir()) l.add(BlockPos.asLong(x, s.y + 1, z));
        l.sort(java.util.Comparator.comparingDouble(p -> -s.borde(BlockPos.getX(p), BlockPos.getZ(p))));
        tablas = new LongArrayList(l);
    }

    private static void mojar(Circulo c, long p) { if (c.obra().lienzo.en(p).isAir()) c.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), AGUA); }
    private static void secar(Circulo c, long p) { if (c.obra().lienzo.en(p).is(Registros.AGUANEGRA.get())) c.bloque(BlockPos.getX(p), BlockPos.getY(p), BlockPos.getZ(p), Blocks.AIR.defaultBlockState()); }

    private boolean tumbado(Circulo c, int i) { return c.abierta(MASTILES[i]); }

    private void anegado(Circulo c, List<ServerPlayer> todos) {
        manos.tick(c, todos);
        // con suelo seco delante ya no puede esconderse de ellos
        jefe.cubrir(!tumbado(c, puesto));
        if (cayendo > 0) {
            cayendo--;
            return;
        }
        ceder(c, todos);
        if (jefe.buceando()) return;
        traer(c, 2, en(c, azar(c, 16), 0, azar(c, 18)));
        if (cede > 0 || jefe.abierto() || !jefe.libre() || !Reglas.enPie(todos)) return;
        if (--estancia <= 0) irse(c, otroMastil(c));
    }

    /** Primero, delante de los que siguen en pie; el primero de todos, siempre el mismo. */
    private int otroMastil(Circulo c) {
        List<Integer> pie = new ArrayList<>(), l = new ArrayList<>();
        for (int i = 0; i < 3; i++) if (i != puesto) {
            l.add(i);
            if (!tumbado(c, i)) pie.add(i);
        }
        List<Integer> de = pie.isEmpty() ? l : pie;
        return de.get(c.azar().nextInt(de.size()));
    }

    @Override
    public void mazazo(Circulo c, BlockPos p) {
        if (jefe == null || jefe.fase() != 2 || cede > 0 || cayendo > 0) return;
        for (int i = 0; i < 3; i++) {
            Puerta q = c.obra().puertas.get(MASTILES[i]);
            if (tumbado(c, i) || !q.celdas.contains(p.asLong())) continue;
            if (i != puesto || jefe.buceando()) {
                for (ServerPlayer j : c.hermanos()) pista(j, "barquero.nadie");
                callado = reloj + 40;
                return;
            }
            // mientras le dan, no se mueve de ahí
            estancia = Math.max(estancia, 120);
            if (++golpes < Circulo.MAZAZOS) return;
            golpes = 0;
            cede = Circulo.CEDE;
            argollas(c, i);
            return;
        }
    }

    private void ceder(Circulo c, List<ServerPlayer> todos) {
        if (cede == 0) return;
        Columna m = c.obra().puertas.get(MASTILES[puesto]).columna;
        if (cede % 8 == 1) c.destello(m.argolla);
        if (cede % 14 == 0) {
            Vec3 v = Vec3.atBottomCenterOf(m.base.offset(c.origen()));
            c.mundo().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Registros.AGRIETADO.get().defaultBlockState()), v.x, v.y + 1, v.z, 12, 1.3, 0.8, 1.3, 0.05);
            Reglas.sonar(c, v, SoundEvents.WOOD_BREAK, 1.8F, 0.5F + 0.4F * cede / Circulo.CEDE);
        }
        if (--cede > 0) return;
        argollas(c, -1);
        for (ServerPlayer j : todos) Reglas.decir(j, "regla.derribar.asienta");
    }

    @Override
    public void palanca(Circulo c, BlockPos p) {
        if (jefe == null || jefe.fase() != 2) return;
        for (int i = 0; i < 3; i++) {
            if (tumbado(c, i) || !p.equals(c.obra().puertas.get(MASTILES[i]).columna.argolla)) continue;
            if (cede == 0 || i != puesto) {
                for (ServerPlayer j : c.hermanos()) Reglas.decir(j, "regla.derribar.aguanta");
                return;
            }
            cede = 0;
            cayendo = Columna.DURA + 6;
            int cual = i;
            c.derribar(MASTILES[i], () -> encima(c, cual));
        }
    }

    @Override public BlockPos pide(Circulo c) { return cede > 0 ? c.obra().puertas.get(MASTILES[puesto]).columna.argolla : null; }

    private void encima(Circulo c, int i) {
        // el hueco que deja también se llena
        if (subir && tablas != null) c.obra().puertas.get(MASTILES[i]).columna.pie.keySet().forEach(p -> { if (BlockPos.getY(p) == c.sala(SALA).y + 1) {
            if (!tablas.contains((long) p)) tablas.add(mojadas++, (long) p);
            mojar(c, p);
        } });
        cayendo = 0;
        if (jefe == null || !jefe.isAlive() || jefe.fase() != 2 || i != puesto || jefe.buceando()) return;
        ServerPlayer j = c.hermanos().stream().filter(x -> Hermano.de(x) == Hermano.SEPULTURERO).findFirst().orElse(null);
        jefe.setHealth(jefe.getHealth() - jefe.getMaxHealth() * MASTIL);
        if (j != null) jefe.setLastHurtByPlayer(j);
        jefe.descubrir(210);
        estancia = 300;
        Efecto.sobre(jefe, Efecto.Clase.SALPICADURA, 4);
        Efecto.sobre(jefe, Efecto.Clase.PISOTON, 2.6F);
        Reglas.sonar(c, jefe.position(), SoundEvents.ANVIL_LAND, 2, 0.4F);
    }

    // --- 3. El fondo ------------------------------------------------------------------------------------------------------

    private int proxima = 90, turno, queda, forcejeos, ultimo;
    private UUID presa;
    private boolean dentro;
    private Vec3 garra;
    private final List<Display> dedos = new ArrayList<>();

    private ServerPlayer presa(List<ServerPlayer> todos) { return presa == null ? null : todos.stream().filter(j -> j.getUUID().equals(presa)).findFirst().orElse(null); }

    private void hondura(Circulo c, List<ServerPlayer> todos) {
        jefe.cubrir(true);
        if (jefe.buceando()) return;
        if (puesto != POPA) {
            irse(c, POPA);
            return;
        }
        ServerPlayer j = presa(todos);
        if (presa != null) {
            if (j == null || !Reglas.enPie(todos) || !jefe.agarrando()) sacar(c, todos, false);
            else if (dentro) sumergido(c, todos, j);
            else buscar(c, todos, j);
            return;
        }
        traer(c, 2, en(c, azar(c, 16), 0, azar(c, 16)));
        if (!Reglas.enPie(todos) || jefe.abierto() || --proxima > 0) return;
        ServerPlayer quien = todos.stream().filter(x -> Hermano.de(x) == (turno % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO)).findFirst().orElse(todos.get(turno % 2));
        if (jefe.buscar()) presa = quien.getUUID();
    }

    /** La mano va por debajo, siguiéndolo; un poco antes de salir ya no cambia de sitio. */
    private void buscar(Circulo c, List<ServerPlayer> todos, ServerPlayer j) {
        int t = jefe.tiempoAccion();
        // de la primera no se libra nadie: así se aprende lo que viene después
        boolean segura = turno == 0;
        if (garra == null || t <= Barquero.CIERRA - FIJA || segura) garra = new Vec3(j.getX(), en(c, 0, 0, 0).y, j.getZ());
        if (t % 5 == 1) {
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, garra, 0, (float) GARRA, 6);
            Reglas.sonar(c, garra, SoundEvents.WOOD_HIT, 1.6F, 0.5F + 0.4F * t / Barquero.CIERRA);
        }
        if (t < Barquero.CIERRA) return;
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, garra, 1.4F);
        Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, garra, 2.4F);
        Reglas.sonar(c, garra, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2, 0.5F);
        if (segura || j.position().subtract(garra).horizontalDistance() < GARRA && !Combate.esquivando(j)) {
            hundir(c, j);
            return;
        }
        // se le queda atrancada en las tablas
        presa = null;
        garra = null;
        turno++;
        proxima = Math.round(CADA_GARRA * jefe.dificultad().espera);
        jefe.descubrir(110);
        for (ServerPlayer x : todos) pista(x, "barquero.atrancada");
        callado = reloj + 50;
    }

    private void hundir(Circulo c, ServerPlayer j) {
        dentro = true;
        garra = null;
        queda = PRESO;
        forcejeos = 0;
        ultimo = reloj;
        c.levantarCerca(HONDON);
        Vec3 p = c.en(HONDON, 0, 0.1, -6);
        j.stopRiding();
        j.teleportTo(c.mundo(), p.x, p.y, p.z, 0, 0);
        j.resetFallDistance();
        Combate.detener(j);
        Combate.proteger(j, PRESO);
        j.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 26, 0, false, false));
        Reglas.sonar(c, p, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.4F);
        BlockState piel = Blocks.PRISMARINE.defaultBlockState();
        // cuatro dedos por delante y el pulgar por la espalda
        for (int i = 0; i < 4; i++) for (int l = 0; l < 2; l++) dedo(c, p, piel, (l == 0 ? 0.75F : -1.25F), 0.15F + i * 0.34F, -0.5F, 0.5F, 0.28F, 1.2F);
        dedo(c, p, piel, -0.9F, 0.1F, -1.3F, 1.8F, 1.4F, 0.7F);
        dedo(c, p, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), -1.1F, -1, -4.6F, 2.2F, 1.9F, 3.4F);
        c.dar(Hermano.de(j), new Faena(p, 4, Boton.ACCION, Component.translatable("faena.nueveabismos.regla.barquero.forcejear"), false, x -> forcejear(c, x)));
        String quien = Hermano.de(j) == Hermano.SEPULTURERO ? "daniel" : "david";
        Voces.decir(j, "fondo." + quien + "." + (turno / 2 % 2 + 1) + ".barquero");
    }

    private void dedo(Circulo c, Vec3 p, BlockState s, float x, float y, float z, float a, float b, float d) {
        dedos.add(c.utileria(Atrezo.alumbrar(Atrezo.bloque(c.mundo(), p.add(0, 1, 0), s, new Vector3f(x, y - 1, z), new Vector3f(a, b, d)), 8)));
    }

    private void forcejear(Circulo c, ServerPlayer j) {
        if (!dentro || !j.getUUID().equals(presa) || reloj - ultimo < ENTRE || forcejeos >= FORCEJEOS) return;
        ultimo = reloj;
        forcejeos++;
        Reglas.sonar(c, j.position(), SoundEvents.SLIME_SQUISH, 1.2F, 0.6F + 0.05F * forcejeos);
        float k = 1 + 0.03F * (forcejeos % 2);
        for (Display d : dedos) if (forcejeos % 2 == 0) d.teleportTo(d.getX() + 0.02 * k, d.getY(), d.getZ()); else d.teleportTo(d.getX() - 0.02 * k, d.getY(), d.getZ());
    }

    /** Cuanto más forcejea el de abajo, menos tiene que pegar el de arriba. */
    float haceFalta() { return SUELTA * (1 - 0.045F * forcejeos); }

    private void sumergido(Circulo c, List<ServerPlayer> todos, ServerPlayer j) {
        queda--;
        Vec3 p = c.en(HONDON, 0, 0.1, -6);
        j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 7, true, false, false));
        if (j.position().distanceTo(p) > 1.6) j.teleportTo(p.x, p.y, p.z);
        if (queda % 6 == 0) c.mundo().sendParticles(j, ParticleTypes.BUBBLE_POP, true, j.getX(), j.getY() + 1.7, j.getZ(), 6, 0.3, 0.4, 0.3, 0.05);
        if (queda % (queda < 80 ? 10 : 20) == 0) {
            Reglas.sonar(c, p, SoundEvents.WARDEN_HEARTBEAT, 2, 1.4F - 0.7F * queda / PRESO);
            Reglas.sonar(c, jefe.position(), SoundEvents.WARDEN_HEARTBEAT, 2, 1.4F - 0.7F * queda / PRESO);
        }
        if (queda % 5 == 0) Efecto.en(c.mundo(), Efecto.Clase.PLATO, jefe.position().add(0, 0, -4.4), Math.min(1, jefe.sufrido() / haceFalta()), 2.4F, 12);
        if (jefe.sufrido() >= haceFalta()) {
            sacar(c, todos, true);
            jefe.descubrir(180);
            for (ServerPlayer x : todos) Efecto.sobre(x, Efecto.Clase.LUZ, 20);
            return;
        }
        if (queda > 0) return;
        sacar(c, todos, true);
        Combate.proteger(j, 0);
        doler(j, 10);
        jefe.heal(jefe.getMaxHealth() * GANA);
        for (ServerPlayer x : todos) pista(x, "barquero.tarde");
        callado = reloj + 50;
    }

    /** Lo devuelve a cubierta, junto a su hermano, esté como esté. */
    private void sacar(Circulo c, List<ServerPlayer> todos, boolean seguro) {
        if (presa == null) return;
        ServerPlayer j = presa(todos);
        ServerPlayer arriba = j == null ? null : otro(todos, presa);
        boolean estaba = dentro;
        presa = null;
        garra = null;
        dentro = false;
        turno++;
        proxima = jefe == null ? 0 : Math.round(CADA_GARRA * jefe.dificultad().espera);
        dedos.forEach(Display::discard);
        dedos.clear();
        for (Hermano h : EscenasPrimero.DOS) if (estaba) c.dar(h, null);
        if (jefe != null && jefe.agarrando()) jefe.iniciar(Accion.NINGUNA);
        if (j == null || !estaba) return;
        j.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        Vec3 p = Reglas.Desprendimiento.claro(c, arriba == null ? en(c, 0, 0, 8) : arriba.position().add(1.6, 0, -1));
        j.teleportTo(c.mundo(), p.x, p.y, p.z, 0, 0);
        j.resetFallDistance();
        Efecto.en(c.mundo(), Efecto.Clase.SALPICADURA, p, 3);
        Reglas.sonar(c, p, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 0.8F);
        if (!Caidos.caido(j)) Combate.proteger(j, 30);
    }

    // --- Lo que se dice ------------------------------------------------------------------------------------------------------

    private int callado;

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        if (reloj < callado) return;
        boolean david = Hermano.de(j) == Hermano.CAMPANERO;
        String que = null;
        if (jefe.buceando()) que = "bucea";
        else if (jefe.abierto()) que = "abierto";
        else if (jefe.fase() == 1 && lado() != 0) {
            ServerPlayer o = otro(todos, j.getUUID());
            boolean yo = fuera(c, j) > CONTRAPESO;
            if (contrapesado) que = yo ? o != null && fuera(c, o) > CONTRAPESO ? "sobran" : "aguanta" : "pega";
            // va el que esté más lejos de él
            else que = o == null || fuera(c, j) >= fuera(c, o) ? "contrapeso" : "contrapeso.otro";
        } else if (jefe.fase() == 2) {
            // si algo lo tiene sujeto, eso es lo primero
            if (manos.preso(Hermano.de(j)) || otro(todos, j.getUUID()) instanceof ServerPlayer o && manos.preso(Hermano.de(o))) return;
            if (cede > 0) que = david ? "aparta" : "tira";
            else if (!tumbado(c, puesto)) que = david ? "mastil" : "mastil.otro";
            else que = "seco";
        } else if (presa != null) {
            boolean yo = j.getUUID().equals(presa);
            que = dentro ? yo ? "preso" : "suelta" : yo ? turno == 0 ? "garra.primera" : "garra" : "garra.otro";
        }
        if (que == null) return;
        if (que.equals("tira")) Reglas.decir(j, "regla.barquero." + que, Component.keybind("key.nueveabismos.especial"));
        else pista(j, "barquero." + que);
    }

    // --- Que no quede nada ------------------------------------------------------------------------------------------------------

    private void limpiar(Circulo c, List<ServerPlayer> todos) {
        sacar(c, todos, false);
        manos.acabar(c);
        subir = false;
        if (tablas != null) while (mojadas > 0) secar(c, tablas.getLong(--mojadas));
        cede = 0;
        for (EnemigoAbismo e : List.copyOf(c.enemigos())) if (e instanceof Furioso) e.discard();
    }

    @Override
    protected void rendido(Circulo c, List<ServerPlayer> todos) {
        limpiar(c, todos);
        jefe.setPos(sitio(c, POPA));
    }

    @Override
    public void acabar(Circulo c) {
        andamio.quitar(c);
        limpiar(c, c.hermanos());
        enderezar(c);
    }

    @Override
    protected Escena escena(Circulo c, Barquero jefe) {
        enEscena = 1;
        return EscenasBarquero.fin(c, jefe, andamio);
    }
}
