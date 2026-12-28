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

/** Marcador de almas y vuelo de las que suelta cada enemigo hasta los dos hermanos. */
final class AlmasHud {
    private static final int VUELO = 22, TICKS_AVISO = 40, VERDE = 0xFF8FE3D0;
    private static final List<Vuelo> VUELOS = new ArrayList<>();
    private static int ganadas, aviso;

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
        PaquetesAlmas.alRecibirAltar = AltarAnimas::recibir;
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

    static void dibujar(GuiGraphics g, DeltaTracker tiempo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || mc.screen instanceof AltarAnimas) return;
        int y = 8;
        for (MarcadorAlmas.Entrada e : MarcadorAlmas.actual) {
            if (!e.id().equals(mc.player.getUUID())) continue;
            Component t = Component.translatable("hud.nueveabismos.almas", e.almas());
            fila(g, mc, t, y, VERDE);
            if (aviso > 0) g.drawString(mc.font, "+" + ganadas, 24 + mc.font.width(t), y + 3, Math.max(8, Math.min(255, aviso * 16)) << 24 | VERDE & 0xFFFFFF);
            y += 16;
        }
        for (MarcadorAlmas.Entrada e : MarcadorAlmas.actual) {
            if (e.id().equals(mc.player.getUUID())) continue;
            fila(g, mc, Component.literal(e.nombre() + ": " + e.almas()), y, 0xFFC9C2B2);
            y += 16;
        }
    }

    private static void fila(GuiGraphics g, Minecraft mc, Component texto, int y, int color) {
        g.fill(8, y, 18 + mc.font.width(texto), y + 14, 0x90101418);
        g.fill(8, y, 10, y + 14, color);
        g.drawString(mc.font, texto, 14, y + 3, color);
    }
}
