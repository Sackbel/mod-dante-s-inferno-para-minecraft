package com.nueveabismos.circulo;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Combate;
import com.nueveabismos.combate.Efecto;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Juez;
import com.nueveabismos.entidad.Piedra;
import com.nueveabismos.escena.Cita;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import com.nueveabismos.juego.Hermano;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * ALTO: destripa. «java juez»: el jefe del primer círculo. Solo se le hiere de verdad con la guardia abierta, y se la abren entre los dos.
 * Fase 1: caen dos platos y hay que estar a la vez uno en cada uno. Fase 2: uno carga con un peso que lo deja lento, y su hermano ha de pararle el mazo.
 * Fase 3: una cosa y la otra, por turnos, y los platos con el peso encima.
 */
final class JuezPrimero extends JefesPrimero.Pelea<Juez> {
    /** Lo que han de aguantar a la par, y lo que tardan los platos en hundirse si no suben. */
    static final int EQUILIBRIO = 30, HUNDE = 560;
    static final int ABIERTO = 200, CARGA = 130, PAUSA = 90;
    /** Hasta dónde llega a cubrirlo su hermano. */
    static final double CUBRE = 3;
    private static final double RADIO_PLATO = 2;
    private static final float DANO_MAZO = 10;
    private static final float[] CAMBIOS = {0.72F, 0.48F};
    private static final String PRESENTACION = "primero.juez";
    private static final ResourceLocation PESO = NueveAbismos.id("peso");

    /** Centros de los dos platos, relativos al círculo. */
    private final List<BlockPos> platos = new ArrayList<>(), posaderos = new ArrayList<>();
    /** Ticks que les quedan en el aire; después, los que llevan en el suelo. */
    private int caen, puestos, par, pausa = 60, ciclo, hasta;
    private ServerPlayer cargado;

    JuezPrimero() { super(Juez.class); }

    @Override protected float[] cambios() { return CAMBIOS; }
    @Override protected float seRinde() { return 0.25F; }

    @Override
    protected void presentar(Circulo c, List<ServerPlayer> todos) {
        if (todos.size() < 2 || c.progreso().vista(PRESENTACION)) return;
        Juez j = jefe;
        c.cita(Cita.en(j.position(), () -> entrada(c, j), () -> {}).sinAviso());
    }

    @Override
    public boolean tick(Circulo c, List<ServerPlayer> todos) {
        bajar(c);
        if (jefe != null && !jefe.isAlive()) limpiar(c);
        return super.tick(c, todos);
    }

    @Override
    protected void pelear(Circulo c, List<ServerPlayer> todos) {
        if (jefe.gastarLluvia()) for (ServerPlayer j : todos) if (!Caidos.caido(j)) Reglas.Desprendimiento.caer(c, Reglas.Desprendimiento.claro(c, j.position()));
        if (jefe.accion() == Accion.CAMBIAR) {
            limpiar(c);
            pausa = 40;
            return;
        }
        if (cargado != null && (!todos.contains(cargado) || !Reglas.enPie(todos))) aligerar();
        if (todos.size() < 2) {
            // a uno solo no se le puede pedir lo de dos
            limpiar(c);
            jefe.abrir(20);
            return;
        }
        if (jefe.gastarSentencia()) fallar(c, todos);
        if (!platos.isEmpty()) pesar(c, todos);
        else if (cargado != null) acechar();
        else if (jefe.abierto()) pausa = Math.max(pausa, 30);
        else if (--pausa <= 0 && Reglas.enPie(todos) && jefe.accion() != Accion.ATURDIDO) provocar(c, todos);
        if (reloj % 10 == 0) for (ServerPlayer j : todos) consejo(c, j, todos);
    }

    private void provocar(Circulo c, List<ServerPlayer> todos) {
        int fase = jefe.fase();
        if (fase > 1) cargar(todos.get(ciclo / (fase > 2 ? 2 : 1) % todos.size()));
        if (fase == 1 || fase > 2 && ciclo % 2 == 0) soltarPlatos(c);
        ciclo++;
    }

    // --- Los platos ----------------------------------------------------------------------------------------

    private void soltarPlatos(Circulo c) {
        List<BlockPos> sitios = new ArrayList<>();
        LongArrayList claros = c.campo().claros;
        for (int k = 0; k < 400 && sitios.size() < 60; k++) {
            BlockPos p = BlockPos.of(claros.getLong(c.azar().nextInt(claros.size())));
            double d = Vec3.atBottomCenterOf(p.offset(c.origen())).distanceTo(jefe.position());
            if (d > 8.5 && d < 15 && c.obra().losas.values().stream().allMatch(l -> l.distSqr(p) > 16)) sitios.add(p);
        }
        if (sitios.size() < 2) return;
        // uno a cada lado: ninguno puede estar en los dos
        BlockPos a = sitios.get(0), b = sitios.get(1);
        for (BlockPos p : sitios) if (Math.abs(p.distSqr(a) - 196) < Math.abs(b.distSqr(a) - 196)) b = p;
        platos.add(a);
        platos.add(b);
        caen = Reglas.Desprendimiento.AVISO;
        puestos = par = 0;
        for (BlockPos p : platos) Reglas.Desprendimiento.caer(c, centro(c, p));
        Reglas.sonar(c, jefe.position(), SoundEvents.CHAIN_BREAK, 2, 0.5F);
    }

    private static Vec3 centro(Circulo c, BlockPos p) { return Vec3.atBottomCenterOf(p.offset(c.origen())); }

    private static void poner(Circulo c, BlockPos p, boolean si) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            Block b = !si ? Blocks.AIR : x == 0 && z == 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER_SLAB : Blocks.WAXED_CUT_COPPER_SLAB;
            c.bloque(p.getX() + x, p.getY(), p.getZ() + z, b.defaultBlockState());
        }
    }

    private boolean encima(Circulo c, ServerPlayer j, BlockPos p) {
        Vec3 v = j.position().subtract(centro(c, p));
        return !Caidos.caido(j) && v.horizontalDistance() < RADIO_PLATO && Math.abs(v.y) < 1.6;
    }

    private void pesar(Circulo c, List<ServerPlayer> todos) {
        if (caen > 0) {
            if (--caen > 0) return;
            for (BlockPos p : platos) {
                poner(c, p, true);
                // que a nadie se le quede dentro de los pies
                for (ServerPlayer j : todos) if (encima(c, j, p)) j.teleportTo(j.getX(), centro(c, p).y + 0.55, j.getZ());
                Reglas.sonar(c, centro(c, p), SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
            }
        }
        boolean a = todos.stream().anyMatch(j -> encima(c, j, platos.get(0))), b = todos.stream().anyMatch(j -> encima(c, j, platos.get(1)));
        par = a && b ? par + 1 : Math.max(0, par - 1);
        if (puestos++ % 5 == 0) for (BlockPos p : platos) Efecto.en(c.mundo(), Efecto.Clase.PLATO, centro(c, p).add(0, 0.5, 0), par / (float) EQUILIBRIO, (float) RADIO_PLATO, 14);
        if (a && b && par % 8 == 0) for (BlockPos p : platos) Reglas.sonar(c, centro(c, p), SoundEvents.CHAIN_PLACE, 1.4F, 0.6F + 0.8F * par / EQUILIBRIO);
        if (par >= EQUILIBRIO) {
            quitarPlatos(c);
            abrir(c);
        } else if (puestos >= HUNDE) {
            quitarPlatos(c);
            aligerar();
            pausa = PAUSA;
        }
    }

    private void quitarPlatos(Circulo c) {
        for (BlockPos p : platos) {
            if (caen > 0) continue;
            poner(c, p, false);
            Efecto.en(c.mundo(), Efecto.Clase.PIEDRA_ROTA, centro(c, p), 1);
        }
        platos.clear();
        caen = 0;
    }

    private void abrir(Circulo c) {
        aligerar();
        jefe.vencerGuardia(ABIERTO);
        pausa = PAUSA;
        Efecto.sobre(jefe, Efecto.Clase.NOMBRE_ROTO, 2);
        Reglas.sonar(c, jefe.position(), SoundEvents.BELL_BLOCK, 2, 0.7F);
        Reglas.sonar(c, jefe.position(), SoundEvents.SHIELD_BREAK, 2, 0.5F);
    }

    // --- El peso y el mazo -----------------------------------------------------------------------------------

    private void cargar(ServerPlayer j) {
        cargado = j;
        hasta = CARGA;
        jefe.atender(j);
        j.getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(new AttributeModifier(PESO, -0.45, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        Efecto.sobre(j, Efecto.Clase.PESO, 0, 1, HUNDE + CARGA);
        j.level().playSound(null, j.blockPosition(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1, 0.5F);
    }

    private void aligerar() {
        if (cargado == null) return;
        cargado.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(PESO);
        for (Efecto.Clase k : new Efecto.Clase[] {Efecto.Clase.PESO, Efecto.Clase.SENTENCIA}) Efecto.sobre(cargado, k, 0, 0, 0);
        if (jefe != null) jefe.atender(null);
        cargado = null;
    }

    static boolean cargado(ServerPlayer j) { return j.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(PESO); }

    private void acechar() {
        if (jefe.condenado() != null) return;
        if (--hasta > 0 || !jefe.sentenciar(cargado)) return;
        // si algo se la corta, vuelve a intentarlo enseguida
        hasta = 20;
        Efecto.sobre(cargado, Efecto.Clase.SENTENCIA, 0, (float) CUBRE, Juez.TICKS_SENTENCIA);
    }

    /** Cae el mazo. */
    private void fallar(Circulo c, List<ServerPlayer> todos) {
        ServerPlayer j = cargado, h = j == null ? null : JefesPrimero.otro(todos, j.getUUID());
        if (h == null) return;
        Efecto.en(c.mundo(), Efecto.Clase.PISOTON, j.position(), 1.4F);
        if (cubre(h, j)) {
            Combate.representar(h, Movimiento.PARRY);
            Reglas.sonar(c, h.position(), SoundEvents.ANVIL_LAND, 1.6F, 1.2F);
            Efecto.sobre(h, Efecto.Clase.LUZ, 20);
            abrir(c);
            return;
        }
        // sin autor: ni se para ni se esquiva, solo lo evita su hermano
        j.hurt(j.damageSources().generic(), DANO_MAZO * c.progreso().dificultad().dano);
        aligerar();
        pausa = PAUSA;
    }

    private static boolean cubre(ServerPlayer h, ServerPlayer j) {
        Movimiento m = Combate.movimiento(h);
        return !Caidos.caido(h) && h.distanceTo(j) <= CUBRE && (m == Movimiento.BLOQUEO || m == Movimiento.PARRY);
    }

    // --- Lo que se dice --------------------------------------------------------------------------------------

    private void consejo(Circulo c, ServerPlayer j, List<ServerPlayer> todos) {
        if (Caidos.caido(j)) return;
        if (jefe.condenado() != null && cargado != null) {
            if (j == cargado) decir(j, "mazo");
            else Reglas.decir(j, "regla.juez.mazo.otro", Component.keybind("key.use"));
        } else if (caen > 0) decir(j, "caen");
        else if (!platos.isEmpty()) {
            boolean yo = platos.stream().anyMatch(p -> encima(c, j, p)), otro = platos.stream().anyMatch(p -> todos.stream().anyMatch(h -> h != j && encima(c, h, p)));
            decir(j, par > 0 && yo && otro ? "par" : yo ? "falta" : otro ? "ve" : "platos");
        } else if (cargado != null) decir(j, j == cargado ? "peso" : "peso.otro");
        else if (jefe.abierto()) decir(j, "abierto");
        else if (jefe.fase() == 1 && ciclo == 0) decir(j, "cerrado");
    }

    private static void decir(ServerPlayer j, String que) { JefesPrimero.pista(j, "juez." + que); }

    // --- Que no quede nada -----------------------------------------------------------------------------------

    private void limpiar(Circulo c) {
        quitarPlatos(c);
        aligerar();
    }

    @Override protected void rendido(Circulo c, List<ServerPlayer> todos) { limpiar(c); }

    @Override
    public void acabar(Circulo c) {
        bajar(c);
        limpiar(c);
    }

    // --- Escenas ---------------------------------------------------------------------------------------------

    /** Durante la escena van subidos a sus hombros: esto es lo que pisan. */
    private void subir(Circulo c, JefesPrimero.Foro f, Marcha m) {
        for (Hermano h : new Hermano[] {Hermano.SEPULTURERO, Hermano.CAMPANERO}) {
            Vec3 p = f.p(h == Hermano.SEPULTURERO ? -2.7 : 2.7, 0, 1.2);
            BlockPos b = BlockPos.containing(p.x, jefe.getY() + 4, p.z).subtract(c.origen());
            if (!posaderos.contains(b)) {
                posaderos.add(b);
                c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.BARRIER.defaultBlockState());
            }
            m.colocar(h, centro(c, b.above()), f.p(0, 5, 1.4));
        }
    }

    private void bajar(Circulo c) {
        if (posaderos.isEmpty()) return;
        for (BlockPos b : posaderos) c.bloque(b.getX(), b.getY(), b.getZ(), Blocks.AIR.defaultBlockState());
        posaderos.clear();
        for (ServerPlayer j : c.hermanos()) if (jefe != null && j.getY() > jefe.getY() + 2 && j.distanceTo(jefe) < 12) {
            Vec3 frente = Vec3.directionFromRotation(0, jefe.getYRot()), suelo = Reglas.Desprendimiento.claro(c, j.position().add(frente.scale(3.5)));
            j.teleportTo(suelo.x, suelo.y, suelo.z);
            j.resetFallDistance();
        }
    }

    private static Escena entrada(Circulo c, Juez jefe) {
        JefesPrimero.Foro f = new JefesPrimero.Foro(c, jefe);
        Plano cara = f.fijo(1.6, 5.2, 7.4, 0, 5.4, 0.5), cerca = f.fijo(-0.8, 5.4, 5, 0, 5.8, 0.4), daniel = f.fijo(-0.6, 1.9, 6.6, -1.5, 1.45, 9), david = f.fijo(0.6, 2, 6.6, 1.5, 1.6, 9);
        return Escena.de(PRESENTACION,
                Paso.toma(56).negro(10, 0).con(Vista.de(f.entre(0, 1.1, 14, 0, 2.4, 0, 0, 1.6, 12.5, 0, 4.4, 0))).alEmpezar(m -> f.colocar(m, 1.5, 9)).al(12, m -> Reglas.sonar(c, jefe.position(), SoundEvents.CHAIN_PLACE, 2, 0.4F)),
                Lectura.toma(cara, 10, "tribunal.1.juez"),
                Lectura.toma(daniel, 8, "tribunal.2.daniel"),
                Lectura.toma(cara, 10, "tribunal.3.juez"),
                Lectura.toma(david, 8, "tribunal.4.david"),
                Lectura.toma(cerca, 10, "tribunal.5.juez"),
                Lectura.toma(david, 8, "tribunal.6.david"),
                Lectura.toma(cerca, 14, "tribunal.7.juez"),
                Lectura.toma(f.entre(0, 1.5, 12.5, 0, 4.4, 0, 0, 1.3, 14, 0, 4.2, 0), 26, "tribunal.8.juez").alEmpezar(m -> f.queja(Accion.ATAQUE_IMPARABLE, SoundEvents.WARDEN_ROAR, 0.6F)));
    }

    @Override
    protected Escena escena(Circulo c, Juez jefe) {
        JefesPrimero.Foro f = new JefesPrimero.Foro(c, jefe);
        Vista lejos = Vista.de(f.entre(-5, 2.4, 11, 0, 3.2, 0, 4, 3.4, 11, 0, 4, 0)), alto = Vista.de(f.fijo(4.6, 7.2, 8.4, 0, 5, 0.6)), bajo = Vista.de(f.fijo(-4.6, 4.2, 8.2, 0, 5.2, 0.6)), cara = Vista.de(f.fijo(0.4, 6.4, 7.6, 0, 5.8, 0));
        java.util.function.Consumer<Marcha> arriba = m -> subir(c, f, m);
        return Escena.de("primero.juez.fin",
                Paso.toma(14).negro(6, 0).con(lejos).alEmpezar(m -> f.colocar(m, 2.6, 5)),
                // 1. Suben cada uno por un brazo
                Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(lejos),
                Paso.toma(24).negro(5, 0).con(alto).alEmpezar(arriba.andThen(m -> f.queja(Accion.TAMBALEO, SoundEvents.WARDEN_HURT, 0.5F))),
                // 2. La cadena mayor
                Paso.individual(Hermano.SEPULTURERO, Mando.pulsar(Boton.GOLPE)).con(bajo).alEmpezar(arriba),
                Paso.toma(18).con(bajo).alEmpezar(m -> m.representar(Hermano.SEPULTURERO, Movimiento.LIGERO4)).al(7, m -> f.golpe(SoundEvents.CHAIN_PLACE, 0.5F)),
                // 3. El plato se hunde
                Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.SALTO)).con(alto).alEmpezar(arriba),
                Paso.toma(20).con(alto).alEmpezar(m -> m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3)).al(10, m -> {
                    f.golpe(SoundEvents.ANVIL_LAND, 0.5F);
                    jefe.posar(Accion.TAMBALEO);
                }),
                // 4. Cada cadena, hacia un lado
                Paso.aLaVez(Mando.machacar(Boton.ACCION, 16)).con(cara).alEmpezar(arriba),
                Paso.toma(22).con(bajo).alEmpezar(m -> f.queja(Accion.ATAQUE, SoundEvents.WARDEN_ROAR, 0.6F)),
                // 5. El mazo iba para su hermano
                Paso.individual(Hermano.CAMPANERO, Mando.pulsar(Boton.GUARDIA)).con(bajo).alEmpezar(arriba),
                Paso.toma(18).con(alto).alEmpezar(m -> {
                    m.representar(Hermano.CAMPANERO, Movimiento.PARRY);
                    f.golpe(SoundEvents.ANVIL_LAND, 0.8F);
                    jefe.posar(Accion.TAMBALEO);
                }),
                // 6. Parten el fiel
                Paso.cadaUno(Mando.pulsar(Boton.GUARDIA), Mando.pulsar(Boton.GOLPE)).con(cara).alEmpezar(arriba),
                Paso.toma(24).con(cara).alEmpezar(m -> {
                    m.representar(Hermano.SEPULTURERO, Movimiento.PESADO);
                    m.representar(Hermano.CAMPANERO, Movimiento.BADAJO3);
                }).al(12, m -> {
                    f.golpe(SoundEvents.BELL_BLOCK, 0.5F);
                    f.golpe(SoundEvents.GLASS_BREAK, 0.5F);
                    jefe.posar(Accion.ATURDIDO);
                }),
                Lectura.toma(f.fijo(1.4, 2.2, 9.5, 0, 4, 0), 24, "tribunal.9.juez").alEmpezar(m -> f.colocar(m, 2.8, 8)).al(20, m -> escombros(c, f, 0)).al(50, m -> escombros(c, f, 3)).al(74, m -> escombros(c, f, 6)));
    }

    /** El techo se le viene encima. Solo se ve: lo remata el final de la escena. */
    private static void escombros(Circulo c, JefesPrimero.Foro f, int vuelta) {
        for (int i = 0; i < 4; i++) Piedra.soltar(c.mundo(), f.p(Math.sin(i * 1.7 + vuelta) * 3, 0, Math.cos(i * 2.3 + vuelta) * 2.4), 16, 22 + i * 3, p -> Efecto.en(c.mundo(), Efecto.Clase.PISOTON, p, 1.2F));
        Reglas.sonar(c, f.p(0, 6, 0), SoundEvents.DEEPSLATE_BREAK, 2, 0.4F);
    }
}
