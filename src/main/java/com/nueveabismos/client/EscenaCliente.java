package com.nueveabismos.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.nueveabismos.NueveAbismos;
import com.nueveabismos.combate.Caidos;
import com.nueveabismos.combate.Paquetes.Fuerza;
import com.nueveabismos.escena.Marcha;
import com.nueveabismos.escena.PaquetesEscena;
import com.nueveabismos.escena.PaquetesEscena.Cuadro;
import com.nueveabismos.escena.PaquetesEscena.Duda;
import com.nueveabismos.escena.PaquetesEscena.Tecla;
import com.nueveabismos.escena.PaquetesEscena.Votos;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Gesto;
import com.nueveabismos.escena.Paso.Modo;
import com.nueveabismos.escena.Vista;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Las escenas en la pantalla de cada jugador: cámara, subtítulos, botones y decisiones. El servidor solo dice qué paso toca. */
public final class EscenaCliente implements PaquetesEscena.Receptor {
    static final ResourceLocation CAPA = NueveAbismos.id("escena");
    private static final int FRANJA = 118, VER_RESULTADO = 14, LENTO = 240;
    private static final int FONDO = 0xB8101418, NEGRO = 0xFF000000;

    private static Cuadro cuadro;
    private static PaquetesEscena.Aviso aviso;
    private static PaquetesEscena.Habla habla;
    private static PaquetesEscena.Tajo faena;
    private static int hablando;
    private static Votos votos;
    private static int t, resultado, latido;
    private static boolean bien, pausada, sujeto;
    private static float mio, suyo, mioVisto, suyoVisto, franja;
    private static CameraType camaraAntes;
    /** Dónde está la cámara; null si aún no la ha colocado ningún paso. */
    private static Vec3 ojo;
    private static float giro, inclinacion, campo = 1;

    private EscenaCliente() {}

    static void registrar() { PaquetesEscena.receptor = new EscenaCliente(); }

    static boolean activa() { return cuadro != null; }
    static int numero() { return cuadro == null ? 0 : cuadro.numero(); }
    /** Ticks de la toma en marcha, o -1. */
    static int llevaToma() { return cuadro == null ? -1 : t; }

    static void limpiar() {
        terminar();
        aviso = null;
        habla = null;
        faena = null;
        franja = hablando = 0;
    }

    // --- Mensajes del servidor -------------------------------------------------------------

    @Override
    public void cuadro(Cuadro p) {
        Minecraft mc = Minecraft.getInstance();
        if (cuadro == null) {
            camaraAntes = mc.options.getCameraType();
            mc.options.hideGui = false;
            Fijado.soltar();
            if (mc.screen instanceof ChatScreen || mc.screen instanceof Pantalla) mc.setScreen(null);
        }
        cuadro = p;
        votos = new Votos(p.numero(), Votos.NADA, Votos.NADA, false);
        t = 0;
        mio = suyo = mioVisto = suyoVisto = 0;
        sujeto = pausada = false;
        if (!p.teclas().isEmpty()) sonar(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.7F);
        else if (p.duda().isPresent()) sonar(SoundEvents.BELL_RESONATE, 0.9F, 0.5F);
    }

    @Override
    public void avance(PaquetesEscena.Avance p) {
        if (cuadro == null || p.numero() != cuadro.numero()) return;
        mio = p.mio();
        suyo = p.suyo();
    }

    @Override public void votos(Votos p) { if (cuadro != null && p.numero() == cuadro.numero()) votos = p; }

    @Override
    public void resultado(PaquetesEscena.Resultado p) {
        if (cuadro == null) return;
        bien = p.bien();
        resultado = VER_RESULTADO;
        if (bien) sonar(SoundEvents.BELL_BLOCK, 1.5F, 0.6F);
        else {
            sonar(SoundEvents.ANVIL_LAND, 0.6F, 0.6F);
            Camara.sacudir(Fuerza.REMATE);
        }
    }

    @Override public void pausa(boolean si) { pausada = si; }
    @Override public void fin() { terminar(); }
    @Override
    public void habla(PaquetesEscena.Habla p) {
        habla = p.ticks() > 0 ? p : null;
        hablando = p.ticks();
    }

    @Override public void faena(PaquetesEscena.Tajo p) { faena = p.abierta() ? p : null; }
    @Override public void aviso(PaquetesEscena.Aviso p) { aviso = p.abierto() ? p : null; }

    private static void terminar() {
        if (cuadro == null) return;
        cuadro = null;
        pausada = sujeto = false;
        ojo = null;
        campo = 1;
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(camaraAntes);
        if (mc.player != null) Camara.mirarComo(mc.player);
    }

    private static void sonar(SoundEvent s, float tono, float volumen) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, tono, volumen)); }

    // --- Teclas ----------------------------------------------------------------------------

    private static KeyMapping tecla(Boton b) {
        var o = Minecraft.getInstance().options;
        return switch (b) { case ACCION -> Controles.REMATAR; case GOLPE -> o.keyAttack; case GUARDIA -> o.keyUse; case SALTO -> Controles.ESQUIVAR; };
    }

    private static Tecla propia() {
        for (Tecla k : cuadro.teclas()) if (k.tuyo()) return k;
        return null;
    }

    private static boolean aTiempo() { return !pausada && (cuadro.ticks() == 0 || t <= cuadro.ticks()); }

    private static void enviar(Boton b, boolean abajo) { PacketDistributor.sendToServer(new PaquetesEscena.Pulsa(cuadro.numero(), b, abajo)); }

    /** Devuelve si la pulsación era para la escena o para su aviso. */
    static boolean pulsado(InputConstants.Key k, int accion) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer j = mc.player;
        if (j == null || mc.screen != null) return cuadro != null;
        if (cuadro == null) {
            if (accion == GLFW.GLFW_PRESS && aMano(j) && tecla(faena.boton()).isActiveAndMatches(k)) {
                vaciar(mc.options.keyInventory);
                PacketDistributor.sendToServer(new PaquetesEscena.Pulsa(PaquetesEscena.Pulsa.CITA, faena.boton(), true));
                return true;
            }
            if (accion != GLFW.GLFW_PRESS || !alcanza(j) || !Controles.REMATAR.isActiveAndMatches(k) || Caidos.cercano(j) != null) return false;
            vaciar(mc.options.keyInventory);
            PacketDistributor.sendToServer(new PaquetesEscena.Pulsa(PaquetesEscena.Pulsa.CITA, Boton.ACCION, true));
            return true;
        }
        // nada de lo que se pulse aquí debe llegar al juego
        vaciar(mc.options.keyInventory);
        vaciar(mc.options.keyDrop);
        vaciar(mc.options.keySwapOffhand);
        for (KeyMapping h : mc.options.keyHotbarSlots) vaciar(h);
        if (accion == GLFW.GLFW_REPEAT || !aTiempo()) return true;
        boolean abajo = accion == GLFW.GLFW_PRESS;
        Tecla mia = propia();
        if (mia != null && mia.gesto() != Gesto.MANTENER) for (Boton b : Boton.values()) {
            if (tecla(b).isActiveAndMatches(k)) {
                enviar(b, abajo);
                if (abajo && b == mia.boton() && mia.gesto() == Gesto.MACHACAR) mio = Math.min(1, mio + 1F / mia.meta());
                break;
            }
        }
        if (abajo && cuadro.duda().isPresent()) {
            for (int i = 0; i < Math.min(cuadro.duda().get().opciones().size(), mc.options.keyHotbarSlots.length); i++) {
                if (!mc.options.keyHotbarSlots[i].isActiveAndMatches(k)) continue;
                PacketDistributor.sendToServer(new PaquetesEscena.Vota(cuadro.numero(), i));
                sonar(SoundEvents.UI_BUTTON_CLICK.value(), 1.1F, 0.4F);
            }
        }
        return true;
    }

    private static void vaciar(KeyMapping k) { while (k.consumeClick()) { } }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (resultado > 0) resultado--;
        if (hablando > 0 && --hablando == 0) habla = null;
        if (cuadro == null) return;
        if (!pausada) t++;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (++latido >= Marcha.LATIDO) {
            latido = 0;
            PacketDistributor.sendToServer(new PaquetesEscena.Latido());
        }
        // mantener se mira en cada tick: vale también si ya venía pulsado de antes
        Tecla mia = propia();
        Boton b = mia != null && mia.gesto() == Gesto.MANTENER ? mia.boton() : cuadro.saltable() ? Boton.ACCION : null;
        if (b == null) return;
        boolean abajo = mc.screen == null && tecla(b).isDown() && aTiempo();
        if (abajo != sujeto) {
            sujeto = abajo;
            enviar(b, abajo);
        }
    }

    // --- Cámara ----------------------------------------------------------------------------

    /** Coloca la cámara para este fotograma. Devuelve null si manda la de siempre. */
    public static Vec3 camara(float parcial) {
        if (cuadro == null) return null;
        Minecraft mc = Minecraft.getInstance();
        Vista.Plano p = cuadro.vista().plano().orElse(null);
        if (p == null || mc.level == null) return ojo;
        Vec3 base = Vec3.ZERO;
        if (p.entidad() >= 0) {
            Entity e = mc.level.getEntity(p.entidad());
            if (e == null) return ojo;
            base = e.getPosition(parcial);
        }
        float x = Mth.clamp((t + (pausada ? 0 : parcial)) / (cuadro.ticks() > 0 ? cuadro.ticks() : LENTO), 0, 1);
        x = x * x * (3 - 2 * x);
        Vec3 mira = base.add(p.mira().lerp(p.miraFin(), x));
        ojo = sinParedes(mc, mira, base.add(p.ojo().lerp(p.ojoFin(), x)));
        Vec3 d = mira.subtract(ojo);
        giro = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
        inclinacion = (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        campo = p.campo();
        return ojo;
    }

    /** Si un muro tapa lo que hay que mirar, la cámara se acerca hasta quedar delante de él. */
    private static Vec3 sinParedes(Minecraft mc, Vec3 mira, Vec3 desde) {
        var choque = mc.level.clip(new ClipContext(mira, desde, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (choque.getType() == HitResult.Type.MISS || choque.isInside()) return desde;
        double lejos = Math.max(0.5, choque.getLocation().distanceTo(mira) - 0.35);
        return mira.add(desde.subtract(mira).normalize().scale(lejos));
    }

    /** Hay opciones en pantalla que elegir. */
    static boolean decidiendo() { return cuadro != null && cuadro.duda().isPresent() && !cuadro.duda().get().opciones().isEmpty(); }

    static boolean conCamara() { return cuadro != null && ojo != null; }
    static float giro() { return giro; }
    static float inclinacion() { return inclinacion; }
    static float campo() { return campo; }

    // --- Dibujo ----------------------------------------------------------------------------

    /** Durante una escena solo quedan ella y el chat. */
    static boolean oculta(ResourceLocation capa) { return cuadro != null && !capa.equals(CAPA) && !capa.equals(VanillaGuiLayers.CHAT); }

    static void dibujar(GuiGraphics g, DeltaTracker reloj) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || cuadro == null && franja < 0.01F && aviso == null && resultado == 0 && habla == null && faena == null) return;
        float parcial = reloj.getGameTimeDeltaPartialTick(true), dt = Math.min(1, reloj.getRealtimeDeltaTicks() * 0.35F);
        franja = Mth.lerp(dt, franja, cuadro != null ? 1 : 0);
        float k = Math.min(g.guiHeight() / 1080F, g.guiWidth() / 1500F), w = g.guiWidth() / k, h = g.guiHeight() / k;
        Lamina.opacidad = 1;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        if (cuadro != null) {
            mioVisto = Mth.lerp(Math.min(1, dt * 1.6F), mioVisto, mio);
            suyoVisto = Mth.lerp(Math.min(1, dt * 1.6F), suyoVisto, suyo);
            cuadro.vista().imagen().ifPresent(i -> Lamina.imagen(g, i, 0, 0, w, h, 0, 0, 1, 1, -1));
            fundido(g, w, h, parcial);
            cuadro.vista().titulo().ifPresent(l -> letrero(g, l, w, h, parcial));
        }
        if (resultado > 0) {
            int a = Math.round(0x78 * (resultado - parcial) / VER_RESULTADO);
            if (a > 0) velo(g, w, h, a << 24 | (bien ? 0xE9BE68 : 0xB0201A));
        }
        if (franja > 0.01F) {
            Lamina.rect(g, 0, 0, w + 1, FRANJA * franja, NEGRO);
            Lamina.rect(g, 0, h - FRANJA * franja, w + 1, FRANJA * franja + 1, NEGRO);
        }
        if (habla != null && !mc.options.hideGui) subtitulo(g, habla.quien(), habla.texto(), w, h);
        if (cuadro != null) {
            if (habla == null) subtitulos(g, w, h);
            if (pausada) {
                Lamina.rect(g, 0, h / 2 - 60, w + 1, 120, FONDO);
                Lamina.centrado(g, Component.translatable("hud.nueveabismos.esperando"), w / 2, h / 2 + 12, 40, Lamina.ORO);
            } else {
                if (!cuadro.teclas().isEmpty()) botones(g, w / 2, h * 0.6F, parcial);
                cuadro.duda().ifPresent(d -> decision(g, d, w, h, parcial));
                if (cuadro.saltable()) saltar(g, w, h);
            }
        }
        g.pose().popPose();
        if (cuadro == null && mc.screen == null && !mc.options.hideGui && !Caidos.caido(mc.player)) {
            if (aviso != null) cita(g, mc, k);
            else if (faena != null) faena(g, mc, k);
        }
        g.flush();
    }

    private static void velo(GuiGraphics g, float w, float h, int color) {
        int nada = color & 0xFFFFFF, x = Mth.ceil(w), y = Mth.ceil(h);
        g.fillGradient(0, 0, x, y / 3, color, nada);
        g.fillGradient(0, y - y / 3, x, y, nada, color);
    }

    private static void fundido(GuiGraphics g, float w, float h, float parcial) {
        float ahora = t + parcial, negro = 0;
        if (cuadro.aparece() > 0) negro = 1 - ahora / cuadro.aparece();
        if (cuadro.desvanece() > 0) negro = Math.max(negro, 1 - (cuadro.ticks() - ahora) / cuadro.desvanece());
        int a = Math.round(255 * Mth.clamp(negro, 0, 1));
        if (a > 0) Lamina.rect(g, 0, 0, w + 1, h + 1, a << 24);
    }

    private static void subtitulos(GuiGraphics g, float w, float h) {
        for (Vista.Linea l : cuadro.vista().lineas()) {
            if (t < l.desde() || t >= l.desde() + l.ticks()) continue;
            subtitulo(g, l.quien(), l.texto(), w, h);
            return;
        }
    }

    private static void subtitulo(GuiGraphics g, Component quien, Component texto, float w, float h) {
        boolean nadie = quien.getString().isEmpty();
        float maximo = Math.min(w - 160, 1250), alto = Lamina.altoParrafo(texto, 34, maximo), y = h - FRANJA - 34 - alto;
        Fondo.horizontal(g, w / 2 - 760, y - (nadie ? 20 : 62), w / 2, h - FRANJA - 12, 0x00101418, FONDO);
        Fondo.horizontal(g, w / 2, y - (nadie ? 20 : 62), w / 2 + 760, h - FRANJA - 12, FONDO, 0x00101418);
        if (!nadie) Lamina.centrado(g, quien, w / 2, y - 20, 27, Lamina.ORO);
        Lamina.parrafo(g, texto, w / 2, y + 26, 34, maximo, true, Lamina.HUESO);
    }

    /** Se enciende despacio, con el espacio entre sus filetes abriéndose. */
    private static void letrero(GuiGraphics g, Component texto, float w, float h, float parcial) {
        float p = Mth.clamp((t + parcial - 10) / 50, 0, 1), a = p * p * (3 - 2 * p);
        int alfa = Math.round(255 * a) << 24;
        if (a < 0.03F) return;
        float talla = Math.min(150, 150 * (w - 160) / Math.max(1, Lamina.ancho(texto, 150))), medio = Lamina.ancho(texto, talla) / 2 * (0.4F + 0.6F * a);
        Lamina.centrado(g, texto, w / 2 + 5, h / 2 + talla * 0.36F + 6, talla, alfa & 0xC0000000);
        Lamina.centrado(g, texto, w / 2, h / 2 + talla * 0.36F, talla, alfa | Lamina.ORO & 0xFFFFFF);
        Lamina.filete(g, w / 2 - medio, w / 2 + medio, h / 2 - talla * 0.72F, alfa | Lamina.ORO & 0xFFFFFF);
        Lamina.filete(g, w / 2 - medio, w / 2 + medio, h / 2 + talla * 0.78F, alfa | Lamina.ORO & 0xFFFFFF);
    }

    // --- Botones ---------------------------------------------------------------------------

    private static void botones(GuiGraphics g, float x, float y, float parcial) {
        Tecla mia = propia();
        boolean una = cuadro.teclas().size() == 1;
        for (Tecla k : cuadro.teclas()) {
            // el propio va en el centro; el del hermano, más pequeño, a su lado
            boolean grande = k.tuyo() || una;
            pastilla(g, k, grande ? x : x + 300, grande ? y : y + 30, grande ? 1 : 0.62F, k.tuyo() ? mioVisto : suyoVisto, k.tuyo() ? mio : suyo, parcial);
        }
        if (mia == null) return;
        Component que = cuadro.juntos() ? t("juntos." + mia.gesto().name().toLowerCase(java.util.Locale.ROOT)) : t(mia.gesto().name().toLowerCase(java.util.Locale.ROOT));
        rotulo(g, que, x, y - 118, 34, suyo >= 1 && mio < 1 && cuadro.juntos() ? Lamina.IMPIA : Lamina.HUESO);
    }

    private static void pastilla(GuiGraphics g, Tecla k, float x, float y, float e, float visto, float hecho, float parcial) {
        boolean listo = hecho >= 1;
        float falta = cuadro.ticks() == 0 ? 1 : Mth.clamp(1 - (t + parcial) / cuadro.ticks(), 0, 1), r = 70 * e;
        boolean prisa = falta < 0.35F && !listo;
        float latir = k.gesto() == Gesto.MACHACAR && !listo ? 1 + 0.08F * Mth.sin((t + parcial) * 1.6F) : 1;
        Fondo.sector(g, x, y, r + 14 * e, 1, 0xC0101418);
        if (cuadro.ticks() > 0 && !listo) Fondo.sector(g, x, y, r + 10 * e, falta, prisa ? 0xFFE2553F : k.tuyo() ? 0xFFE9BE68 : 0xFF7D7468);
        if (listo) Fondo.sector(g, x, y, r + 10 * e, 1, 0xFF8FE3D0);
        Fondo.sector(g, x, y, r, 1, 0xFF1A1D20);
        // lo que se lleva machacado o mantenido llena el fondo
        if (k.gesto() != Gesto.PULSAR && visto > 0.01F) Fondo.sector(g, x, y, r - 4 * e, visto, 0xB03FBFA8);
        int color = listo ? Lamina.VERDE : k.tuyo() ? Lamina.HUESO : Lamina.GRIS;
        if (k.oculto()) Lamina.centrado(g, Component.literal("?"), x, y + 22 * e, 64 * e, color);
        else simbolo(g, k.boton(), x, y, e * latir, color);
        rotulo(g, k.oculto() ? t("oculto") : k.tuyo() ? t("tu") : Component.translatable(k.quien().clave()), x, y + r + 48 * e, k.tuyo() ? 24 : 26, k.tuyo() ? Lamina.ORO : Lamina.GRIS);
    }

    private static void rotulo(GuiGraphics g, Component t, float x, float y, float talla, int color) {
        float a = Lamina.ancho(t, talla);
        Lamina.rect(g, x - a / 2 - 14, y - talla, a + 28, talla * 1.4F, 0x90101418);
        Lamina.centrado(g, t, x, y, talla, color);
    }

    /** La tecla que tenga puesta el jugador, o un ratón con el botón encendido. */
    private static void simbolo(GuiGraphics g, Boton b, float x, float y, float e, int color) {
        KeyMapping m = tecla(b);
        InputConstants.Key k = m.getKey();
        if (!Mando.usando() && k.getType() == InputConstants.Type.MOUSE && k.getValue() <= 1) {
            float w = 30 * e, h = 44 * e;
            Lamina.rect(g, x - w - 3 * e, y - h - 3 * e, 2 * w + 6 * e, 2 * h + 6 * e, color);
            Lamina.rect(g, x - w, y - h, 2 * w, 2 * h, 0xFF1A1D20);
            Lamina.rect(g, k.getValue() == 0 ? x - w : x + 2 * e, y - h, w - 2 * e, h * 0.9F, color);
            Lamina.rect(g, x - w, y - h * 0.1F, 2 * w, 3 * e, color);
            return;
        }
        Component nombre = Mando.nombre(m);
        float talla = 64 * e, a = Lamina.ancho(nombre, talla), cabe = 118 * e;
        if (a > cabe) talla *= cabe / a;
        Lamina.centrado(g, nombre, x, y + talla * 0.34F, talla, color);
    }

    // --- Decisiones ------------------------------------------------------------------------

    private static void decision(GuiGraphics g, Duda d, float w, float h, float parcial) {
        int n = d.opciones().size();
        float ancho = Math.min(w - 120, 1100), fila = 78, alto = 130 + Math.max(1, n) * fila, y = h - FRANJA - 80 - alto;
        Lamina.rect(g, w / 2 - ancho / 2, y, ancho, alto, 0xD0101418);
        Lamina.filete(g, w / 2 - ancho / 2, w / 2 + ancho / 2, y, Lamina.ORO);
        Lamina.filete(g, w / 2 - ancho / 2, w / 2 + ancho / 2, y + alto, Lamina.ORO);
        float talla = Math.min(38, 38 * (ancho - 80) / Math.max(1, Lamina.ancho(d.pregunta(), 38)));
        Lamina.centrado(g, d.pregunta(), w / 2, y + 60, talla, Lamina.ORO);
        if (cuadro.ticks() > 0) {
            float falta = Mth.clamp(1 - (t + parcial) / cuadro.ticks(), 0, 1), largo = (ancho - 80) * falta;
            Lamina.rect(g, w / 2 - largo / 2, y + 82, largo, 5, falta < 0.25F ? Lamina.IMPIA : Lamina.GRIS);
        }
        if (n == 0) {
            Lamina.centrado(g, t("decide_otro"), w / 2, y + 150, 30, Lamina.GRIS);
            return;
        }
        for (int i = 0; i < n; i++) {
            float fy = y + 140 + i * fila;
            boolean mia = votos.mio() == i, suya = votos.suyo() == i;
            if (mia || suya) Lamina.rect(g, w / 2 - ancho / 2 + 30, fy - 36, ancho - 60, fila - 14, mia && suya ? 0x608FE3D0 : mia ? 0x50E9BE68 : 0x30B9AD97);
            Lamina.tecla(g, Mando.nombre(Minecraft.getInstance().options.keyHotbarSlots[i]), w / 2 - ancho / 2 + 70, fy - 4, mia ? Lamina.ORO : Lamina.HUESO);
            Lamina.ajustado(g, d.opciones().get(i), w / 2 - ancho / 2 + 115, fy + 6, 31, ancho - 380, votos.mio() >= 0 && !mia && !suya ? Lamina.APAGADO : Lamina.HUESO);
            if (mia || suya) {
                Component quien = mia && suya ? t("ambos") : mia ? t("tu") : t("hermano");
                Lamina.texto(g, quien, w / 2 + ancho / 2 - 50 - Lamina.ancho(quien, 25), fy + 5, 25, mia && suya ? Lamina.VERDE : mia ? Lamina.ORO : Lamina.GRIS);
            }
        }
        Component pie = votos.cerrado() ? null : switch (d.modo()) {
            case ACUERDO -> t(votos.mio() >= 0 && votos.suyo() >= 0 ? "acuerdo.distinto" : "acuerdo");
            case SECRETO -> t(votos.suyo() == Votos.OCULTO ? "secreto.ya" : "secreto");
            case TURNO -> t("turno");
            case CONTAR -> t(votos.mio() >= 0 ? "contar.ya" : "contar");
            case A_CIEGAS -> votos.mio() >= 0 ? t("contar.ya") : null;
        };
        if (pie != null) rotulo(g, pie, w / 2, y + alto + 44, 25, d.modo() == Modo.ACUERDO && votos.mio() >= 0 && votos.suyo() >= 0 ? Lamina.IMPIA : Lamina.GRIS);
    }

    private static void saltar(GuiGraphics g, float w, float h) {
        Component que = Component.translatable("escena.nueveabismos.saltar", Mando.nombre(Controles.REMATAR));
        float a = Lamina.ancho(que, 24), x = w - 60 - a;
        Lamina.texto(g, que, x, 66, 24, sujeto ? Lamina.HUESO : Lamina.APAGADO);
        Lamina.rect(g, x, 80, a * mioVisto, 4, Lamina.ORO);
        Lamina.rect(g, x, 88, a * suyoVisto, 4, Lamina.VERDE);
    }

    // --- Aviso -----------------------------------------------------------------------------

    private static boolean alcanza(LocalPlayer j) {
        return aviso != null && !Caidos.caido(j) && j.position().subtract(aviso.donde()).horizontalDistance() <= aviso.radio();
    }

    private static boolean aMano(LocalPlayer j) {
        return faena != null && !Caidos.caido(j) && j.position().subtract(faena.donde()).horizontalDistance() <= faena.radio();
    }

    /** Un botón pequeño sobre lo que se puede hacer. De lejos, solo si está marcado. */
    private static void faena(GuiGraphics g, Minecraft mc, float k) {
        boolean cerca = aMano(mc.player);
        if (!cerca && !faena.marcada()) return;
        float[] p = Avisos.proyectar(g, faena.donde());
        if (p == null || p[0] < 0 || p[1] < 0 || p[0] > g.guiWidth() || p[1] > g.guiHeight()) {
            if (!cerca) Avisos.flecha(g, mc, faena.donde(), Lamina.ORO);
            if (!cerca) return;
            p = new float[] {g.guiWidth() / 2F, g.guiHeight() * 0.55F};
        }
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        float x = p[0] / k, y = Mth.clamp(p[1] / k, 150, g.guiHeight() / k - 330), r = cerca ? 40 : 22;
        Fondo.sector(g, x, y, r + 5, 1, cerca ? 0xC0E9BE68 : 0x70B9AD97);
        Fondo.sector(g, x, y, r, 1, 0xE0101418);
        if (cerca) {
            simbolo(g, faena.boton(), x, y, 0.58F, Lamina.HUESO);
            rotulo(g, faena.texto(), x, y + 80, 25, Lamina.HUESO);
        }
        g.pose().popPose();
    }

    private static void cita(GuiGraphics g, Minecraft mc, float k) {
        LocalPlayer j = mc.player;
        boolean cerca = alcanza(j);
        float[] p = Avisos.proyectar(g, aviso.donde());
        if (p == null || p[0] < 0 || p[1] < 0 || p[0] > g.guiWidth() || p[1] > g.guiHeight()) {
            Avisos.flecha(g, mc, aviso.donde(), Lamina.ORO);
            if (!cerca) return;
            // justo debajo y fuera de la vista: el aviso sale en el centro
            p = new float[] {g.guiWidth() / 2F, g.guiHeight() * 0.4F};
        }
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        float x = p[0] / k, y = Math.max(150, p[1] / k);
        Fondo.sector(g, x, y, 54 + 4 * Mth.sin(j.tickCount * 0.25F), 1, aviso.yo() ? 0xD03FBFA8 : cerca ? 0xD0E9BE68 : 0x90B9AD97);
        Fondo.sector(g, x, y, 46, 1, 0xF0101418);
        simbolo(g, Boton.ACCION, x, y, 0.72F, cerca ? Lamina.HUESO : Lamina.GRIS);
        boolean caido = mc.level.players().stream().anyMatch(o -> o != j && Caidos.caido(o));
        Component que = caido ? t("aviso.caido") : aviso.yo() ? t("aviso.falta") : aviso.otro() ? t("aviso.te_esperan") : cerca ? t("aviso") : t("aviso.acercate");
        rotulo(g, que, x, y + 96, 27, aviso.yo() ? Lamina.VERDE : aviso.otro() ? Lamina.ORO : Lamina.HUESO);
        g.pose().popPose();
    }

    private static Component t(String clave) { return Component.translatable("escena.nueveabismos." + clave); }
}
