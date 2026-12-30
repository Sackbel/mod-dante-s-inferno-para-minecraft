package com.nueveabismos.client;

import com.nueveabismos.entidad.Caido;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.juego.Hermano;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Lo que asoma del último jefe: el nudo que clava un ala, o una cara. El gesto de cada cara no es el mismo en las dos pantallas. */
final class CaidoModelo extends EnemigoModelo<Caido> {
    private final ModelPart nudo, cana, luz, cabeza, cara, ojos, quijada;
    private final ModelPart[] gestos, plumas, delNudo;

    CaidoModelo(ResourceManager recursos) {
        super("caido", recursos);
        nudo = hueso("nudo");
        cana = hueso("cana");
        luz = hueso("luz");
        cabeza = hueso("cabezota");
        cara = hueso("cara");
        ojos = hueso("ojos");
        quijada = hueso("quijada");
        gestos = serie("gesto");
        delNudo = serie("plumaN");
        plumas = java.util.stream.IntStream.range(0, 9).mapToObj(i -> hueso("pluma" + i)).toArray(ModelPart[]::new);
        escala = 1.9F;
        hondo = 5;
    }

    @Override
    public void setupAnim(Caido e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        boolean esCara = e.papel() == Caido.Papel.CARA;
        nudo.visible = !esCara;
        cabeza.visible = esCara;
        float t = e.tiempoAccion() + edad - e.tickCount, v = edad + desfase(e);
        float golpe = e.sacudida.isStarted() ? Math.max(0, 1 - e.sacudida.getAccumulatedTime() / 300F) : 0;
        if (esCara) cara(e, t, v, golpe);
        else nudo(e, t, v, golpe);
    }

    private void nudo(Caido e, float t, float v, float golpe) {
        Accion a = e.accion();
        // mientras bate, el hueso tira de un lado a otro; al atacar, se encoge y salta
        float tira = e.cubierto(null) ? Mth.sin(v * 0.5F) * 9 : Mth.sin(v * 0.06F) * 2;
        if (e.estaAtacando()) tira += curva(t, 0, 0, e.ticksAviso(a) - 4, -22, e.ticksAviso(a), 20, e.ticksAviso(a) + 14, 0);
        cana.xRot = (tira + golpe * 5) * Mth.DEG_TO_RAD;
        cana.zRot = Mth.sin(v * 0.31F) * (e.cubierto(null) ? 5 : 1) * Mth.DEG_TO_RAD;
        for (int i = 0; i < delNudo.length; i++) delNudo[i].zRot += Mth.sin(v * (e.cubierto(null) ? 0.7F : 0.08F) + i) * (e.cubierto(null) ? 0.2F : 0.05F);
        // la luz sale por donde se va rajando
        float k = e.rajado();
        luz.visible = k > 0.02F;
        luz.xScale = luz.zScale = 0.86F + 0.22F * k + (k >= 1 ? Mth.sin(v * 0.6F) * 0.05F : 0);
        luz.yScale = 0.3F + 0.9F * k;
    }

    private void cara(Caido e, float t, float v, float golpe) {
        Accion a = e.accion();
        var yo = Minecraft.getInstance().player;
        int g = yo == null ? e.gesto() : e.visto(Hermano.de(yo));
        boolean sola = e.delatada() && e.gesto() == Caido.CALLA;
        for (int i = 0; i < gestos.length; i++) gestos[i].visible = i == g && !(sola && e.estaAtacando());
        float cae = 0, gira = 0, abre = 0, baja = 0, ladea = 0;
        switch (a) {
            case ATAQUE -> {
                cae = curva(t, 0, 0, 14, -24, 22, -28, 26, 30, 34, 26, 48, 0);
                abre = curva(t, 0, 0, 14, 40, 25, 52, 27, 0, 48, 0);
            }
            case ATAQUE_DOBLE -> {
                gira = curva(t, 0, 0, 16, -50, 20, -56, 26, 46, 36, 54, 40, 56, 47, -44, 66, 0);
                cae = curva(t, 0, 0, 16, 8, 50, 8, 66, 0);
                abre = 24;
            }
            case ATAQUE_IMPARABLE -> {
                baja = curva(t, 0, 0, 30, 15, 37, 16, 40, -5, 48, 0);
                abre = curva(t, 0, 0, 24, 46, 46, 50, 60, 0);
                ladea = t < 38 ? Mth.sin(t * 1.3F) * 2.5F : 0;
            }
            case TAMBALEO -> {
                cae = curva(t, 0, 0, 4, -30, 14, 0);
                abre = 34;
            }
            case CAMBIAR -> {
                cae = curva(t, 0, 0, 20, 20, 26, -26, 46, 0);
                abre = curva(t, 0, 0, 22, 0, 27, 54, 46, 0);
            }
            case RENDIDO -> {
                cae = 24;
                ladea = 9 + Mth.sin(v * 0.05F) * 2;
                abre = 12;
            }
            case ESCRIBIR -> {
                float f = Mth.clamp(t / Caido.HUNDE, 0, 1);
                baja = f * f * 52;
                ladea = f * 14;
            }
            default -> { }
        }
        // la que ríe tiembla y la que llora cabecea, pero solo para quien lo ve
        if (g == Caido.RIE) ladea += Mth.sin(v * 0.9F) * 2.4F * Math.max(0, Mth.sin(v * 0.07F));
        if (g == Caido.LLORA) cae += 7 + Mth.sin(v * 0.09F) * 5;
        cabeza.y += baja + Mth.sin(v * 0.06F) * 0.7F;
        cara.xRot = (cae - golpe * 7) * Mth.DEG_TO_RAD;
        cara.yRot = gira * Mth.DEG_TO_RAD;
        cara.zRot = ladea * Mth.DEG_TO_RAD;
        quijada.xRot = abre * Mth.DEG_TO_RAD;
        ojos.visible = sola;
        ojos.zScale = 1 + (e.estaAtacando() ? 0.8F : 0.2F * Mth.sin(v * 0.2F));
        for (int i = 0; i < plumas.length; i++) {
            plumas[i].xRot += Mth.sin(v * 0.07F + i) * 0.05F - cae * 0.004F;
            plumas[i].zRot += Mth.sin(v * 0.05F + i * 1.7F) * 0.04F;
        }
    }

    /** Pasa por esos valores, suavizando entre uno y otro: tick, valor, tick, valor... */
    private static float curva(float t, float... p) {
        if (t <= p[0]) return p[1];
        for (int i = 2; i < p.length; i += 2) if (t < p[i]) {
            float f = (t - p[i - 2]) / (p[i] - p[i - 2]);
            return Mth.lerp(f * f * (3 - 2 * f), p[i - 1], p[i + 1]);
        }
        return p[p.length - 1];
    }
}
