package com.nueveabismos.circulo;

import com.nueveabismos.Registros;
import com.nueveabismos.circulo.EscenasPrimero.Plato;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import com.nueveabismos.entidad.Consorte;
import com.nueveabismos.entidad.EnemigoAbismo;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Inseparable;
import com.nueveabismos.entidad.Reina;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Faena;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.juego.Hermano;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static com.nueveabismos.circulo.JefesPrimero.otro;

/**
 * ALTO: destripa. «java reina»: el jefe del segundo círculo. El viento guarda a los dos hasta que los hermanos se lo quitan.
 * Fase 1: no pueden tocarse; cada hermano atrae a uno, y hay que juntarlos. Fase 2: ella se sube al aire y arranca dos pedazos de suelo, cada uno con
 * su campana: han de sonar casi a la vez. Fase 3: se lo pone encima y son tres iguales; uno señala con las ánimas cuál es, y el otro se lo arranca.
 */
final class ReinaSegundo extends JefesPrimero.Pelea<Reina> {
    static final int ABIERTO = 200;
    /** A esta distancia empiezan a deshacerse, y lo que tardan. */
    static final double JUNTA = 4.4;
    static final int JUNTOS = 6;
    /** Lo que espera una campana a la otra. */
    static final int ESPERA = 130;
    static final int ALTO = 4;
    private static final double HUYE = 8, SUJETA = 4.6, LEJOS = 18;
    private static final int SE_CANSA = 300, AVISO = 40, TIRON = 9, CONJURO = 130;
    private static final int DE_LADO = 13, VUELO = 5;
    private static final double RADIO = 3.3;
    private static final float SOPLO = 0.075F;
    private static final float[] CAMBIOS = {0.7F, 0.42F};
    static final String PRESENTACION = "segundo.huracan";

    private Consorte consorte;
    private final List<Reina> falsas = new ArrayList<>();
    private int turno, pausa = 30, junto, quieta;
    /** Copias que aún no han salido, y si ya se ha repetido. */
    private int faltan;
    private boolean abiertos, repetidas;

    ReinaSegundo() { super(Reina.class); }

    @Override protected boolean vale(Reina r) { return !r.esCopia(); }
    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.2F; }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || consorte == null || c.progreso().vista(PRESENTACION)) return;
        Reina r = jefe;
        Consorte k = consorte;
        c.cita(Cita.en(new Plato(c, "ojo", 0, 0).p(0, 0, 0), () -> EscenasReina.entrada(c, r, k), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        bajar(c);
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        if (jefe != null && consorte == null && jefe.fase() < 3) for (EnemigoAbismo e : c.enemigos()) if (e instanceof Consorte k) {
            consorte = k;
            k.igualar(jefe);
        }
        if (jefe != null) recoger(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        if (consorte != null && consorte.isAlive()) {
            if (consorte.accion() == Accion.RENDIDO) consorte.rehacerse(0);
            if (consorte.fase() < jefe.fase() && consorte.libre()) consorte.cambiarDeFase();
        }
        falsas.removeIf(f -> !f.isAlive());
        if (jefe.accion() == Accion.CAMBIAR) {
            limpiar(c);
            pausa = 30;
            if (jefe.fase() == 3 && jefe.tiempoAccion() >= 26) vestirse();
            return;
        }
        if (jefe.fase() == 3) vestirse();
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            limpiar(c);
            abrir(20);
            return;
        }
        if (abiertos && !jefe.abierto()) {
            abiertos = false;
            turno++;
            pausa = 40;
            quieta = SE_CANSA;
        }
        switch (jefe.fase()) {
            case 1 -> separados(c, todos);
            case 2 -> enElAire(c, todos);
            default -> repetida(c, todos);
        }
        if (reloj % 10 == 0) for (ServerPlayer j : todos) if (!Caidos.caido(j)) consejo(c, j, todos);
    }

    /** Sin viento que los guarde, los dos a la vez. */
    private void desatar(Circulo c) {
        jefe.vencerGuardia(ABIERTO);
        if (consorte != null) consorte.vencerGuardia(ABIERTO);
        abiertos = true;
        Efecto.sobre(jefe, Efecto.Clase.NOMBRE_ROTO, 2);
        Reglas.sonar(c, jefe.position(), SoundEvents.GLASS_BREAK, 2, 0.5F);
        Reglas.sonar(c, jefe.position(), SoundEvents.GHAST_HURT, 2, 0.6F);
    }

    private void abrir(int ticks) {
        jefe.abrir(ticks);
        if (consorte != null) consorte.abrir(ticks);
    }

    // --- 1. No pueden tocarse --------------------------------------------------------------------------------

    private void separados(Circulo c, List<ServerPlayer> todos) {
        if (consorte == null || !consorte.isAlive()) {
            // sin él no hay regla que valga
            abrir(20);
            return;
        }
        ServerPlayer suyo = todos.get(turno % todos.size());
        jefe.atender(suyo);
        consorte.atender(otro(todos, suyo.getUUID()));
        if (abiertos) return;
        if (reloj % 5 == 0) Efecto.sobre(consorte, Efecto.Clase.HILO, 3, jefe.getId(), 12);
        double d = consorte.position().subtract(jefe.position()).horizontalDistance();
        if (pausa > 0) pausa--;
        junto = d < JUNTA && pausa == 0 ? junto + 1 : 0;
        if (d < HUYE && reloj % 12 == 0) {
            // cuanto más cerca, más se le va él por los aires
            Reglas.sonar(c, consorte.position(), SoundEvents.SKELETON_AMBIENT, 1.4F, 0.5F + (float) (HUYE - d) * 0.1F);
            for (ServerPlayer j : todos) c.mundo().sendParticles(j, ParticleTypes.WHITE_ASH, false, consorte.getX(), consorte.getY() + 1.6, consorte.getZ(), 14, 0.5, 0.8, 0.5, 0.05);
        }
        if (junto >= JUNTOS) {
            juntar(c, todos);
            return;
        }
        quieta++;
        if (!Reglas.enPie(todos)) return;
        boolean sujeta = todos.stream().anyMatch(j -> j.distanceTo(jefe) < SUJETA);
        if ((quieta >= SE_CANSA || d < HUYE && !sujeta) && jefe.deslizar(lejos(c, consorte.position()))) quieta = 0;
    }

    private void juntar(Circulo c, List<ServerPlayer> todos) {
        junto = 0;
        Vec3 medio = jefe.position().lerp(consorte.position(), 0.5);
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, medio, 2.2F);
        rafaga(c, medio, todos, 7, 0.9);
        desatar(c);
    }

    /** El claro más apartado de ahí, sin asomarse al borde. */
    private Vec3 lejos(Circulo c, Vec3 de) {
        Sala s = c.campo();
        Vec3 mejor = jefe.position();
        double nota = -1;
        for (int k = 0; k < 60; k++) {
            BlockPos p = BlockPos.of(s.claros.getLong(c.azar().nextInt(s.claros.size())));
            if (s.borde(p.getX(), p.getZ()) > -28 + LEJOS) continue;
            Vec3 v = Vec3.atBottomCenterOf(p.offset(c.origen()));
            double n = Math.min(22, v.distanceTo(de)) + c.azar().nextDouble() * 4;
            if (n > nota) {
                nota = n;
                mejor = v;
            }
        }
        return mejor;
    }

    /** Aparta a los hermanos que estén cerca, sin herirlos. */
    private static void rafaga(Circulo c, Vec3 p, List<ServerPlayer> todos, double radio, double fuerza) {
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI / 14;
            c.mundo().sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.5 + i % 4 * 0.5, p.z, 0, Math.cos(a), 0.05, Math.sin(a), 0.7);
        }
        Reglas.sonar(c, p, SoundEvents.ENDER_DRAGON_FLAP, 2, 0.5F);
        for (ServerPlayer j : todos) if (!Caidos.caido(j) && j.position().distanceTo(p) < radio) {
            j.knockback(fuerza, p.x - j.getX(), p.z - j.getZ());
            j.hurtMarked = true;
        }
    }

    // --- 2. Dos pedazos de suelo -----------------------------------------------------------------------------

    /** Un pedazo de suelo arrancado, con su campana encima. */
    private final class Isla {
        final Hermano toca;
        final BlockPos centro;
        /** Como estaba todo antes de tocarlo. */
        final Map<BlockPos, BlockState> antes = new LinkedHashMap<>();
        int alto;
        boolean sonada;

        Isla(Circulo c, int lado, Hermano toca) {
            this.toca = toca;
            Sala s = c.campo();
            centro = new BlockPos(s.x + lado * DE_LADO, s.y, s.z);
        }

        private void poner(Circulo c, BlockPos p, BlockState que) {
            BlockState hay = c.mundo().getBlockState(p.offset(c.origen()));
            if (hay == que) return;
            antes.putIfAbsent(p, hay);
            c.bloque(p.getX(), p.getY(), p.getZ(), que);
        }

        Vec3 arriba(Circulo c) { return Vec3.atBottomCenterOf(centro.above(alto + 1).offset(c.origen())); }

        boolean encima(Circulo c, Vec3 p) { return arriba(c).subtract(p).horizontalDistance() < RADIO + 0.6; }

        /** Sube o baja un tirón, y con él quien esté encima o debajo. */
        void mover(Circulo c, int nuevo, List<ServerPlayer> todos) {
            Vec3 a = arriba(c);
            List<LivingEntity> gente = new ArrayList<>(todos);
            if (consorte != null) gente.add(consorte);
            for (LivingEntity e : gente) {
                if (e.distanceToSqr(a) > 100 || !encima(c, e.position()) || e.getY() > a.y + 1) continue;
                double y = a.y + nuevo - alto;
                // bajando, solo se lleva a quien la isla vaya a pillar
                if (nuevo < alto && e.getY() < y - 0.1 && nuevo >= ALTO) continue;
                if (e instanceof ServerPlayer j) j.connection.teleport(j.getX(), y, j.getZ(), j.getYRot(), j.getXRot(), EnumSet.of(RelativeMovement.X, RelativeMovement.Z, RelativeMovement.X_ROT, RelativeMovement.Y_ROT));
                else e.teleportTo(e.getX(), y, e.getZ());
                e.resetFallDistance();
            }
            alto = nuevo;
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z);
                if (d > RADIO) continue;
                BlockPos p = centro.offset(x, 0, z);
                BlockState suelo = antes.getOrDefault(p, c.mundo().getBlockState(p.offset(c.origen())));
                for (int y = 0; y <= ALTO + 1; y++) {
                    boolean cuelga = y > 0 && (y == alto - 1 && d < 2.4 || y == alto - 2 && d < 1.2);
                    BlockState que = y == alto ? suelo : y == 0 || cuelga ? Blocks.TUFF.defaultBlockState() : y == alto + 1 && d == 0 && alto > 0 ? Blocks.BELL.defaultBlockState() : Blocks.AIR.defaultBlockState();
                    poner(c, p.above(y), que);
                }
            }
            Efecto.en(c.mundo(), Efecto.Clase.TIERRA, Vec3.atBottomCenterOf(centro.above().offset(c.origen())), 3);
            Reglas.sonar(c, arriba(c), SoundEvents.DEEPSLATE_BREAK, 1.6F, 0.5F + nuevo * 0.06F);
        }

        /** Piedras sueltas por las que subir, de una en una. */
        void escalones(Circulo c) {
            int lado = Integer.signum(centro.getX() - c.campo().x);
            for (int h = 1; h < ALTO; h++) for (int x = 0; x < 2; x++) for (int z = 0; z < 2; z++)
                poner(c, new BlockPos(centro.getX() - lado * (6 - x), centro.getY() + h, centro.getZ() - 1 - (ALTO - 1 - h) * 3 + z), Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
            // y una raíz, para quien prefiera columpiarse
            BlockPos r = new BlockPos(centro.getX() - lado * 6, centro.getY() + 11, centro.getZ() + 4);
            poner(c, r, Registros.RAIZ.get().defaultBlockState());
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) poner(c, r.offset(x, 1, z), Blocks.TUFF.defaultBlockState());
        }

        void restaurar(Circulo c) {
            antes.forEach((p, s) -> c.bloque(p.getX(), p.getY(), p.getZ(), s));
            antes.clear();
            alto = 0;
        }
    }

    private final List<Isla> islas = new ArrayList<>();
    private int subida, conjuro, soplo, espera;
    private boolean bajan;
    private Vec3 viento = Vec3.ZERO;

    private void enElAire(Circulo c, List<ServerPlayer> todos) {
        jefe.atender(null);
        if (consorte != null) consorte.atender(null);
        if (soplo > 0) soplar(c, todos);
        if (islas.isEmpty()) {
            if (abiertos || --pausa > 0 || !Reglas.enPie(todos)) return;
            levantarse(c);
            return;
        }
        subida++;
        if (bajan) {
            if (subida % TIRON != 0) return;
            boolean queda = false;
            for (Isla i : islas) {
                if (i.alto > 0) i.mover(c, i.alto - 1, todos);
                queda |= i.alto > 0;
            }
            if (!queda) quitarIslas(c);
            return;
        }
        if (subida <= AVISO) return;
        if (islas.get(0).alto < ALTO) {
            if (subida % TIRON == 0) for (Isla i : islas) i.mover(c, i.alto + 1, todos);
            if (islas.get(0).alto == ALTO) for (Isla i : islas) {
                i.escalones(c);
                repicar(c, i);
            }
            return;
        }
        if (espera > 0 && --espera == 0) for (Isla i : islas) if (i.sonada) {
            i.sonada = false;
            Reglas.sonar(c, i.arriba(c), SoundEvents.BEACON_DEACTIVATE, 1.6F, 1.4F);
            repicar(c, i);
        }
        if (espera > 0 && espera % 13 == 0) for (Isla i : islas) if (i.sonada) {
            Efecto.en(c.mundo(), Efecto.Clase.LUZ, i.arriba(c).add(0, 0.6, 0), 8);
            Reglas.sonar(c, i.arriba(c), SoundEvents.NOTE_BLOCK_BELL.value(), 1.4F, 1.6F - espera * 0.006F);
        }
        if (++conjuro % CONJURO == 0 && Reglas.enPie(todos)) jefe.conjurar();
        if (jefe.gastarConjuro()) mandar(c, todos);
    }

    private void levantarse(Circulo c) {
        Sala s = c.campo();
        jefe.volar(Vec3.atBottomCenterOf(new BlockPos(s.x, s.y + 1 + VUELO, s.z + 4).offset(c.origen())));
        for (int i = 0; i < 2; i++) {
            Isla k = new Isla(c, i * 2 - 1, (i + turno) % 2 == 0 ? Hermano.SEPULTURERO : Hermano.CAMPANERO);
            islas.add(k);
            Efecto.en(c.mundo(), Efecto.Clase.SOMBRA, k.arriba(c), 0, (float) RADIO, AVISO);
        }
        subida = conjuro = espera = 0;
        bajan = false;
        Reglas.sonar(c, jefe.position(), SoundEvents.GHAST_WARN, 2, 0.5F);
        Reglas.sonar(c, jefe.position(), SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
    }

    private void repicar(Circulo c, Isla i) {
        c.dar(i.toca, new Faena(i.arriba(c).add(0, 0.2, 0), 2.6F, Boton.GOLPE, Component.translatable("faena.nueveabismos.regla.reina.campana"), true, j -> tocar(c, i, j)));
    }

    private void tocar(Circulo c, Isla i, ServerPlayer j) {
        if (i.sonada || bajan || Caidos.caido(j)) return;
        i.sonada = true;
        c.dar(i.toca, null);
        Combate.representar(j, Hermano.de(j) == Hermano.CAMPANERO ? Movimiento.BADAJO1 : Movimiento.LIGERO1);
        Efecto.en(c.mundo(), Efecto.Clase.CAMPANADA, i.arriba(c), 1);
        Reglas.sonar(c, i.arriba(c), SoundEvents.BELL_BLOCK, 3, i.centro.getX() < c.campo().x ? 0.7F : 0.9F);
        if (islas.stream().allMatch(k -> k.sonada)) derribar(c);
        else if (espera == 0) espera = Math.round(ESPERA * jefe.dificultad().espera);
    }

    /** Las dos a la vez: se para el viento y ella se viene abajo. */
    private void derribar(Circulo c) {
        espera = soplo = 0;
        jefe.bajar();
        bajan = true;
        subida = 0;
        desatar(c);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_RESONATE, 3, 0.6F);
        for (Isla i : islas) c.dar(i.toca, null);
    }

    /** Un pedazo de torre a cada uno, o un soplo que los saca de donde estén. */
    private void mandar(Circulo c, List<ServerPlayer> todos) {
        if (conjuro / CONJURO % 2 == 1) {
            for (ServerPlayer j : todos) if (!Caidos.caido(j)) Reglas.Desprendimiento.caer(c, suelo(c, j));
            return;
        }
        soplo = 46;
        double a = c.azar().nextInt(8) * Math.PI / 4;
        viento = new Vec3(Math.cos(a), 0, Math.sin(a));
        for (ServerPlayer j : todos) Reglas.sonar(c, j.position(), SoundEvents.ELYTRA_FLYING, 0.5F, 1.4F);
    }

    private Vec3 suelo(Circulo c, ServerPlayer j) {
        for (Isla i : islas) if (i.alto > 0 && i.encima(c, j.position()) && j.getY() > i.arriba(c).y - 0.6) return new Vec3(j.getX(), i.arriba(c).y, j.getZ());
        return Reglas.Desprendimiento.claro(c, j.position());
    }

    private void soplar(Circulo c, List<ServerPlayer> todos) {
        boolean sopla = --soplo < 24;
        for (ServerPlayer j : todos) {
            Vec3 p = j.position();
            for (int i = 0; i < (sopla ? 4 : 1); i++) {
                double ancho = c.azar().nextDouble() * 6 - 3;
                c.mundo().sendParticles(j, ParticleTypes.CLOUD, false, p.x - viento.x * (3 + i) + viento.z * ancho, p.y + 0.4 + c.azar().nextDouble() * 2, p.z - viento.z * (3 + i) + viento.x * ancho, 0, viento.x, 0, viento.z, sopla ? 0.8 : 0.25);
            }
            // bien plantado y cubierto, no se lo lleva
            Movimiento m = Combate.movimiento(j);
            if (!sopla || Caidos.caido(j) || m == Movimiento.BLOQUEO || m == Movimiento.PARRY) continue;
            Paquetes.enviar(j, new Paquetes.Empuje((float) viento.x * SOPLO, (float) viento.z * SOPLO));
            if (soplo % 8 == 0) Reglas.sonar(c, p, SoundEvents.PHANTOM_FLAP, 0.7F, 0.5F);
        }
    }

    private void quitarIslas(Circulo c) {
        for (Isla i : islas) {
            i.restaurar(c);
            c.dar(i.toca, null);
        }
        islas.clear();
        soplo = espera = 0;
        bajan = false;
    }

    // --- 3. Lo lleva puesto ----------------------------------------------------------------------------------

    private void vestirse() {
        if (jefe.vestida()) return;
        jefe.vestir(true);
        if (consorte == null || !consorte.isAlive()) return;
        for (double k = 0; k <= 1; k += 0.1) {
            Vec3 p = consorte.position().lerp(jefe.position(), k);
            Efecto.en((net.minecraft.server.level.ServerLevel) jefe.level(), Efecto.Clase.ANIMAS, p.add(0, 1.6, 0), 1);
        }
        consorte.desvanecer();
        consorte = null;
    }

    private void repetida(Circulo c, List<ServerPlayer> todos) {
        if (abiertos) return;
        if (!repetidas) {
            if (pausa > 0) {
                if (Reglas.enPie(todos) && --pausa == 0) {
                    faltan = 2;
                    Vec3 aqui = jefe.position().subtract(c.origen().getX(), c.origen().getY(), c.origen().getZ());
                    for (int i = 0; i < 2; i++) c.refuerzo(Registros.REINA.get(), aqui);
                }
            } else if (faltan == 0 && falsas.size() == 2 && jefe.libre()) repetirse(c);
            return;
        }
        for (Reina f : List.copyOf(falsas)) if (f.marcado()) reventar(c, f, todos);
        if (jefe.marcado() && reloj % 20 == 0) {
            Efecto.sobre(jefe, Efecto.Clase.LUZ, 14);
            Reglas.sonar(c, jefe.position(), SoundEvents.WARDEN_HEARTBEAT, 2, 1.2F);
        }
        if (!jefe.gastarDesgarro()) return;
        jefe.gastarMarca();
        for (Reina f : List.copyOf(falsas)) f.desvanecer();
        falsas.clear();
        repetidas = false;
        desatar(c);
    }

    /** Los refuerzos salen de uno en uno: cuando están los dos, se repite. */
    private void recoger(Circulo c) {
        for (EnemigoAbismo e : c.enemigos()) if (e instanceof Reina r && r != jefe && r.isAlive() && !falsas.contains(r)) {
            r.igualar(jefe);
            if (faltan <= 0) {
                r.desvanecer();
                continue;
            }
            faltan--;
            falsas.add(r);
        }
    }

    private void repetirse(Circulo c) {
        Sala s = c.campo();
        double giro = c.azar().nextDouble() * Math.PI * 2;
        int suya = c.azar().nextInt(3), n = 0;
        for (int i = 0; i < 3; i++) {
            double a = giro + i * Math.PI * 2 / 3;
            Vec3 p = new Vec3(s.x + 0.5 + Math.cos(a) * 9, s.y + 1, s.z + 0.5 + Math.sin(a) * 9).add(c.origen().getX(), c.origen().getY(), c.origen().getZ());
            Reina r = i == suya ? jefe : falsas.get(n++);
            r.teleportTo(p.x, p.y, p.z);
            // que salgan las tres a la vez y del mismo modo
            r.surgir();
            Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1.2F);
        }
        Reglas.sonar(c, jefe.position(), SoundEvents.ILLUSIONER_MIRROR_MOVE, 2, 0.6F);
        repetidas = true;
    }

    /** No era ella. */
    private void reventar(Circulo c, Reina f, List<ServerPlayer> todos) {
        f.gastarMarca();
        rafaga(c, f.position(), todos, 5, 1);
        falsas.remove(f);
        f.desvanecer();
    }

    // --- Lo que se dice --------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        String que = null;
        if (jefe.abierto()) que = "abierto";
        else switch (jefe.fase()) {
            case 1 -> {
                if (consorte == null) return;
                boolean cerca = consorte.distanceTo(jefe) < HUYE + 2;
                que = j == todos.get(turno % todos.size()) ? cerca ? "sujeta" : "ella" : cerca ? "casi" : "el";
            }
            case 2 -> {
                if (islas.isEmpty() || bajan) return;
                Isla mia = islas.stream().filter(i -> i.toca == Hermano.de(j)).findFirst().orElseThrow();
                que = islas.get(0).alto < ALTO ? "arranca" : soplo > 0 ? "soplo" : espera > 0 ? mia.sonada ? "suena" : "corre" : "campanas";
            }
            default -> {
                if (!repetidas) return;
                que = jefe.marcado() ? jefe.marcadoPor() == j ? "marcada" : "arranca_lo" : Hermano.de(j) == Hermano.SEPULTURERO ? "cual" : "cual.otro";
            }
        }
        JefesPrimero.pista(j, "reina." + que);
    }

    // --- Que no quede nada -----------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        quitarIslas(c);
        jefe.bajar();
        for (Reina f : falsas) if (f.isAlive()) f.desvanecer();
        falsas.clear();
        faltan = 0;
        repetidas = false;
        junto = 0;
        jefe.atender(null);
        if (consorte != null) consorte.atender(null);
        abiertos = false;
    }

    @Override protected void rendido(Circulo c, List<ServerPlayer> todos) { limpiar(c); }
    @Override public void acabar(Circulo c) {
        bajar(c);
        if (jefe != null) limpiar(c);
        else quitarIslas(c);
    }
    @Override protected Escena escena(Circulo c, Reina jefe) {
        enEscena = true;
        // en el aire pisan algo que no se ve
        return EscenasReina.fin(c, jefe, p -> {
            BlockPos b = BlockPos.containing(p).below().subtract(c.origen());
            if (posaderos.contains(b) || !c.mundo().getBlockState(b.offset(c.origen())).isAir()) return;
            posaderos.add(b);
            c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.BARRIER.defaultBlockState());
        });
    }

    private boolean enEscena;
    private final List<BlockPos> posaderos = new ArrayList<>();

    private void bajar(Circulo c) {
        if (enEscena) {
            enEscena = false;
            // han fallado un botón: se vuelve a pelear, y no puede quedar nada en el aire
            if (jefe != null && jefe.isAlive()) {
                c.recoger();
                jefe.setPos(jefe.getX(), c.campo().y + c.origen().getY() + 1, jefe.getZ());
            }
        }
        if (posaderos.isEmpty()) return;
        for (BlockPos b : posaderos) c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.AIR.defaultBlockState());
        posaderos.clear();
        double y = c.campo().y + c.origen().getY() + 1;
        for (ServerPlayer j : c.hermanos()) if (j.getY() > y + 2) {
            Vec3 suelo = Reglas.Desprendimiento.claro(c, j.position());
            j.teleportTo(suelo.x, suelo.y, suelo.z);
            j.resetFallDistance();
        }
    }


    // para las pruebas
    int altura() { return islas.isEmpty() ? 0 : islas.get(0).alto; }
    static List<Inseparable> cuerpos(Circulo c) { return c.enemigos().stream().filter(e -> e instanceof Inseparable).map(e -> (Inseparable) e).toList(); }
}
