package com.nueveabismos.client;

import com.nueveabismos.almas.MarcadorAlmas;
import com.nueveabismos.almas.PaquetesAlmas;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Aviso de almas ganadas y vuelo de las que suelta cada enemigo hasta los dos hermanos. */
final class AlmasHud {
    private static final int VUELO = 22, TICKS_AVISO = 70;
    private static final List<Vuelo> VUELOS = new ArrayList<>();
    private static int ganadas, aviso;
    /** Lo que ha comprado el propio jugador, según el servidor. */
    static PaquetesAlmas.Estado estado = PaquetesAlmas.Estado.VACIO;

    /** Un alma: sale despedida hacia un lado y después corre hacia su dueño. */
    private static final class Vuelo {
        final Vec3 desde, lado;
        final int destino;
        int tiempo;

        Vuelo(Vec3 desde, Vec3 lado, int destino, int espera) {
            this.desde = desde;
            this.lado = lado;
            this.destino = destino;
            tiempo = -espera;
        }

        boolean avanzar(ClientLevel mundo) {
            if (++tiempo < 0) return false;
            Entity o = mundo.getEntity(destino);
            if (o == null) return true;
            float f = tiempo / (float) VUELO;
            Vec3 p = desde.lerp(o.position().add(0, 1.1, 0), f * f).add(lado.scale(Mth.sin(f * Mth.PI)));
            mundo.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 0, 0, 0);
            if (tiempo < VUELO) return false;
            mundo.addParticle(ParticleTypes.SOUL, p.x, p.y, p.z, 0, 0.05, 0);
            return true;
        }
    }

    private AlmasHud() {}

    static void registrar() {
        PaquetesAlmas.alRecibirCosecha = AlmasHud::cosecha;
        PaquetesAlmas.alRecibirEstado = AlmasHud::recibir;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            ClientLevel mundo = Minecraft.getInstance().level;
            if (mundo == null) return;
            if (aviso > 0) aviso--;
            VUELOS.removeIf(v -> v.avanzar(mundo));
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
            MarcadorAlmas.actual = List.of();
            VUELOS.clear();
            aviso = 0;
            estado = PaquetesAlmas.Estado.VACIO;
        });
    }

    private static void cosecha(PaquetesAlmas.Cosecha p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        var azar = mc.level.random;
        int cuantas = Mth.clamp(p.cantidad() / 3, 2, 10);
        for (int destino : p.destinos()) {
            for (int i = 0; i < cuantas; i++) {
                Vec3 lado = new Vec3(azar.nextGaussian(), 0.6 + azar.nextFloat(), azar.nextGaussian());
                VUELOS.add(new Vuelo(new Vec3(p.x(), p.y(), p.z()), lado, destino, i));
            }
            if (destino != mc.player.getId()) continue;
            ganadas = p.cantidad() + (aviso > 0 ? ganadas : 0);
            aviso = TICKS_AVISO;
            mc.player.playSound(SoundEvents.SOUL_ESCAPE.value(), 0.5F, 1.4F);
        }
    }

    static int propias() {
        Minecraft mc = Minecraft.getInstance();
        for (MarcadorAlmas.Entrada e : MarcadorAlmas.actual) if (mc.player != null && e.id().equals(mc.player.getUUID())) return e.almas();
        return 0;
    }

    private static void recibir(PaquetesAlmas.Estado p) {
        Minecraft mc = Minecraft.getInstance();
        estado = p;
        if (p.altar() && mc.screen == null) mc.setScreen(new PantallaAltar());
    }

    /** Solo asoma al ganarlas; el total está siempre en el árbol y en el altar. */
    static void dibujar(GuiGraphics g, DeltaTracker tiempo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || aviso <= 0 || mc.screen instanceof Pantalla) return;
        float k = g.guiHeight() / 1080F;
        Component total = Component.literal(String.valueOf(propias()));
        Lamina.opacidad = Math.min(1, aviso / 15F);
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        float x = g.guiWidth() / k - 70 - Lamina.ancho(total, 40);
        Lamina.precio(g, propias(), x, 80, 40, Lamina.VERDE);
        Lamina.texto(g, Component.literal("+" + ganadas), x + 25, 116, 26, Lamina.VERDE);
        Lamina.opacidad = 1;
        g.pose().popPose();
    }
}
