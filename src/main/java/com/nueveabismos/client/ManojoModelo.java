package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Manojo;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Un montón de brazos sin piernas. Los dos grandes pegan; los pequeños buscan a quién agarrar, cada uno a su aire. */
final class ManojoModelo extends EnemigoModelo<Manojo> {
    private static final AnimationDefinition REPOSO = animar(5, true, "torso", "0 0 0 -2 | 2.5 4 0 2 | 5 0 0 -2", "cabeza", "0 0 -8 3 | 2.5 6 8 -3 | 5 0 -8 3",
            "brazoD", "0 0 0 0 | 2.5 -6 0 5 | 5 0 0 0", "brazoI", "0 -4 0 -5 | 2.5 0 0 0 | 5 -4 0 -5");
    /** De lado a lado en 1.2 s (tick 24). */
    private static final AnimationDefinition MANOTAZO = animar(2.3F, false,
            "torso", "0.5 -6 34 0 | 1.05 -10 46 0 | 1.2 18 -32 0 | 1.6 16 -42 0", "cabeza", "1.05 -10 -30 0 | 1.2 30 16 0 | 1.6 26 20 0",
            "brazoD", "0.5 -30 0 56 | 1.05 -34 0 76 | 1.2 -44 0 0 | 1.6 -34 0 -18", "codoD", "1.05 20 0 0 | 1.2 10 0 0", "manoD", "1.05 30 0 0 | 1.2 -20 0 0", "brazoI", "1.05 -10 0 -10 | 1.2 20 0 -30");
    /** Una en 1 s (tick 20) y la otra en 1.9 s (tick 38). */
    private static final AnimationDefinition DOS = animar(3, false,
            "torso", "0.85 -8 -38 0 | 1 18 26 0 | 1.3 6 36 0 | 1.75 -10 42 0 | 1.9 20 -28 0 | 2.3 18 -34 0", "cabeza", "0.85 -8 26 0 | 1 26 -14 0 | 1.75 -8 -28 0 | 1.9 28 14 0",
            "brazoI", "0.45 -30 0 -54 | 0.85 -34 0 -74 | 1 -44 0 0 | 1.4 -20 0 6", "brazoD", "1 10 0 20 | 1.4 -30 0 56 | 1.75 -34 0 76 | 1.9 -44 0 0 | 2.3 -34 0 -14", "codoI", "0.85 20 0 0 | 1 10 0 0", "codoD", "1.75 20 0 0 | 1.9 10 0 0");
    /** Las dos palmas al suelo en 1.8 s (tick 36). */
    private static final AnimationDefinition APLASTAR = animar(3.2F, false,
            "torso", "0.7 -12 0 0 | 1.6 -20 0 0 | 1.8 34 0 0 | 2.4 32 0 0", "cabeza", "1.6 -24 0 0 | 1.8 24 0 0 | 2.4 20 0 0",
            "brazoD", "0.7 -100 0 16 | 1.6 -140 0 20 | 1.8 -46 0 0 | 2.4 -44 0 0", "brazoI", "0.7 -100 0 -16 | 1.6 -140 0 -20 | 1.8 -46 0 0 | 2.4 -44 0 0",
            "manoD", "1.6 -50 0 0 | 1.8 -60 0 0 | 2.4 -56 0 0", "manoI", "1.6 -50 0 0 | 1.8 -60 0 0 | 2.4 -56 0 0");
    /** Mete las manos en el suelo y remueve: ticks 20, 34 y 48. */
    private static final AnimationDefinition REMOVER = animar(3.5F, false,
            "torso", "0.5 24 0 0 | 1 30 6 0 | 1.7 30 -6 0 | 2.4 30 6 0 | 3 16 0 0", "cabeza", "0.5 -30 0 0 | 1 -30 20 0 | 1.7 -30 -20 0 | 2.4 -30 20 0",
            "brazoD", "0.5 -14 0 6 | 1 -2 0 10 | 1.35 -14 0 6 | 1.7 -2 0 10 | 2.4 -4 0 8", "brazoI", "0.5 -14 0 -6 | 1 -4 0 -8 | 1.35 -2 0 -10 | 1.7 -14 0 -6 | 2.4 -2 0 -10", "codoD", "0.5 20 0 0 | 2.4 24 0 0", "codoI", "0.5 20 0 0 | 2.4 24 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 26 0 -5 | 1.1 32 0 5 | 1.3 -22 0 0 | 1.9 -18 0 3", "cabeza", "0.5 40 0 0 | 1.1 46 0 0 | 1.3 -26 0 0 | 1.6 -24 16 0 | 1.9 -24 -16 0",
            "brazoD", "0.5 -40 0 -20 | 1.1 -50 0 -26 | 1.3 -60 0 80 | 1.9 -56 0 72", "brazoI", "0.5 -40 0 20 | 1.1 -50 0 26 | 1.3 -60 0 -80 | 1.9 -56 0 -72");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -20 12 5 | 0.4 -12 6 3", "cabeza", "0.15 -24 0 14", "brazoD", "0.12 -30 0 50", "brazoI", "0.12 -30 0 -50");
    /** Varada: abierta de brazos y vencida hacia delante. */
    private static final AnimationDefinition ATURDIDO = animar(2, true, "torso", "0 34 -5 0 | 1 39 5 0 | 2 34 -5 0", "cabeza", "0 40 0 -14 | 1 46 0 14 | 2 40 0 -14",
            "brazoD", "0 -30 0 34 | 1 -26 0 38 | 2 -30 0 34", "brazoI", "0 -26 0 -38 | 1 -30 0 -34 | 2 -26 0 -38", "codoD", "0 20 0 0 | 2 20 0 0", "codoI", "0 20 0 0 | 2 20 0 0");
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -18, 0, 0), giro(1, 30, 8, 8), giro(1.6F, 70, 14, 14), giro(2.4F, 74, 14, 16)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, 0), giro(1, 30, 0, 14), giro(1.6F, 60, 0, 22), giro(2.4F, 60, 0, 22)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -130, 0, 20), giro(1.2F, -60, 0, 50), giro(1.8F, -60, 0, 40), giro(2.4F, -60, 0, 40)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -140, 0, -20), giro(1.2F, -70, 0, -50), giro(1.8F, -66, 0, -44), giro(2.4F, -66, 0, -44)))
            .build();
    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, 40, 0, 0), giro(0.7F, 20, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -150, 0, 10), giro(0.6F, -120, 0, 30), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -130, 0, -10), giro(0.6F, -130, 0, -30), giro(1.2F, 0, 0, 0)))
            .build();
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -7 5 2", "cabeza", "0.06 -12 -10 8");

    private final ModelPart cabeza, luz, ojos;
    private final ModelPart[] sueltas, capa, dedos, garrasD, garrasI;

    ManojoModelo(ResourceManager recursos) {
        super("manojo", recursos);
        postura("torso", 5, 0, 0);
        postura("cabeza", 4, 0, 0);
        postura("brazoD", -26, 0, 20);
        postura("codoD", -30, 0, 0);
        postura("brazoI", -26, 0, -20);
        postura("codoI", -30, 0, 0);
        cabeza = hueso("cabeza");
        luz = hueso("luz");
        ojos = hueso("ojos");
        sueltas = serie("suelta");
        capa = serie("capa");
        dedos = serie("dedo");
        garrasD = serie("garraD");
        garrasI = serie("garraI");
        escala = 2;
        hondo = 6.5F;
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MANOTAZO;
            case ATAQUE_DOBLE -> DOS;
            case ATAQUE_IMPARABLE -> APLASTAR;
            case ATAQUE_LARGO -> REMOVER;
            case CAMBIAR -> CAMBIAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Manojo e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -10, 40) * Mth.DEG_TO_RAD;
        animate(e.reposo, REPOSO, edad);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition g = muerto ? MUERTE : gesto(a);
        if (g != null) animate(muerto ? e.muerte : e.gesto, g, edad);
        float t = e.tiempoAccion() + edad - e.tickCount, hunde = 0;
        if (!muerto && a == Accion.CONJURAR) tender(t, edad);
        if (!muerto && a == Accion.ESCRIBIR) {
            hunde = Mth.clamp(t / Manojo.HUNDE, 0, 1);
            hueso("brazoD").xRot -= 2.2F * hunde;
            hueso("brazoI").xRot -= 2.2F * hunde;
        }
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal(), a == Accion.TAMBALEO ? 2 : 6);
        root().y += hunde * hunde * 50;
        boolean caida = muerto || a == Accion.ATURDIDO;
        // la palma se cierra si le duele, y tantea si busca
        for (int i = 0; i < dedos.length; i++) dedos[i].xRot += caida ? 0.75F : 0.1F + 0.14F * Mth.sin(edad * 0.09F + i * 0.8F);
        boolean tira = a == Accion.CONJURAR && t > Manojo.TIENDE;
        for (ModelPart[] l : new ModelPart[][] {garrasD, garrasI}) for (int i = 0; i < l.length; i++) l[i].xRot += tira ? -0.1F + 0.12F * Mth.sin(edad * 0.4F + i) : 0.18F + 0.1F * Mth.sin(edad * 0.1F + i);
        ojos.yScale = caida ? 0.35F : Mth.sin(edad * 0.05F) > 0.985F ? 0.1F : 1;
        luz.xScale = luz.yScale = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 1400F) : 1 + (caida ? 0.16F : 0.04F) * Mth.sin(edad * 0.3F);
        if (lejos) return;
        for (int i = 0; i < sueltas.length; i++) {
            float k = caida ? 0.4F : 1;
            sueltas[i].xRot += Mth.sin(edad * 0.08F + i * 1.7F) * 0.26F * k;
            sueltas[i].zRot += Mth.cos(edad * 0.065F + i * 2.3F) * 0.26F * k;
        }
        moverRopa(e, edad, 0);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 0.6F);
    }

    /** Un brazo a cada lado, con la palma en el suelo; mientras dura el pulso, forcejea. */
    private void tender(float t, float edad) {
        float k = Mth.clamp(t / Manojo.TIENDE, 0, 1), alza = Mth.sin(k * Mth.PI), tira = k >= 1 ? Mth.sin(edad * 0.5F) * 0.05F : 0;
        k = k * k * (3 - 2 * k);
        hueso("torso").xRot += (0.12F + tira) * k;
        hueso("cabeza").yRot += k * 0.5F * Mth.sin(edad * 0.12F);
        for (int l = -1; l <= 1; l += 2) {
            ModelPart b = hueso(l < 0 ? "brazoD" : "brazoI"), c = hueso(l < 0 ? "codoD" : "codoI"), m = hueso(l < 0 ? "manoD" : "manoI");
            b.xRot = Mth.lerp(k, b.xRot, -0.12F) - alza * 0.9F;
            b.zRot = Mth.lerp(k, b.zRot, -l * (0.92F + tira * l));
            c.xRot = Mth.lerp(k, c.xRot, -0.05F);
            m.zRot += -l * 0.5F * k;
            m.xRot -= 0.3F * k;
        }
    }
}
