package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Ala;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Tres huesos, dieciocho plumas y seis patas que antes eran costillas. Las plumas van siempre un poco por detrás de lo que hace el hueso. */
final class AlaModelo extends EnemigoModelo<Ala> {
    /** Cómo va recogida: lo que hay que deshacer para tenderla recta. */
    private static final int PLIEGA1 = -30, PLIEGA2 = 74, PLIEGA3 = 72;

    private static final AnimationDefinition REPOSO = animar(5, true, "torso", "0 0 0 -2 | 2.5 5 0 3 | 5 0 0 -2", "ala2", "0 0 0 3 | 2.5 0 0 -5 | 5 0 0 3", "ala3", "0 0 0 -4 | 2.5 0 0 5 | 5 0 0 -4");
    /** A ras de suelo, de un lado al otro, en 1.3 s (tick 26). */
    private static final AnimationDefinition ALETAZO = animar(2.4F, false,
            "torso", "0.5 -10 40 20 | 1.1 30 78 30 | 1.3 74 -20 30 | 1.5 74 -62 30 | 1.9 50 -60 20", "ala2", "0.5 0 0 -30 | 1.1 0 0 -50 | 1.3 0 0 -62 | 1.6 0 0 -56", "ala3", "0.5 0 0 -40 | 1.1 0 0 -40 | 1.3 0 0 -66 | 1.6 0 0 -56");
    /** De ida en 1.2 s (tick 24) y de vuelta en 2.2 s (tick 44). */
    private static final AnimationDefinition DOS = animar(3.4F, false,
            "torso", "0.5 0 50 24 | 1 30 80 30 | 1.2 74 -20 30 | 1.45 70 -66 30 | 1.95 40 -84 30 | 2.2 74 20 30 | 2.45 72 62 30 | 2.8 40 50 20", "ala2", "1 0 0 -46 | 1.2 0 0 -62 | 1.95 0 0 -44 | 2.2 0 0 -62 | 2.8 0 0 -40", "ala3", "1 0 0 -40 | 1.2 0 0 -66 | 1.95 0 0 -36 | 2.2 0 0 -66 | 2.8 0 0 -40");
    /** Se encoge y lanza la punta en 1.5 s (tick 30). */
    private static final AnimationDefinition PUNTADA = animar(2.7F, false,
            "torso", "0.6 -30 0 -8 | 1.38 -38 0 -10 | 1.5 72 0 30 | 1.95 74 0 30", "ala2", "0.6 0 0 24 | 1.38 0 0 30 | 1.5 0 0 -70 | 1.95 0 0 -70", "ala3", "0.6 0 0 20 | 1.38 0 0 24 | 1.5 0 0 -70 | 1.95 0 0 -70");
    /** Una vuelta entera, que pasa por delante en 2 s (tick 40). */
    private static final AnimationDefinition VUELTA = animar(3.3F, false,
            "torso", "0.6 -14 -40 10 | 1.6 20 -80 30 | 1.8 72 -40 30 | 2 76 60 30 | 2.2 76 180 30 | 2.4 72 290 30 | 2.7 40 350 20 | 3.29 0 360 0", "ala2", "1.6 0 0 -40 | 1.8 0 0 -62 | 2.4 0 0 -62 | 2.8 0 0 -30", "ala3", "1.6 0 0 -40 | 1.8 0 0 -66 | 2.4 0 0 -66 | 2.8 0 0 -30");
    /** Se alza del todo y cae de punta en 2.2 s (tick 44). */
    private static final AnimationDefinition CAER = animar(4, false,
            "torso", "0.7 -14 0 20 | 1.4 -28 0 30 | 2 -34 0 30 | 2.2 97 0 30 | 3.99 97 0 30", "ala2", "0.7 0 0 -40 | 1.4 -8 0 -64 | 2 -12 0 -66 | 2.2 0 0 -74 | 3.99 0 0 -74", "ala3", "0.7 0 0 -44 | 1.4 -10 0 -60 | 2 -16 0 -64 | 2.2 0 0 -72 | 3.99 0 0 -72");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 20 0 -14 | 1.15 28 0 -18 | 1.3 -24 0 26 | 1.9 -20 0 24", "ala2", "1.15 0 0 26 | 1.3 0 0 -60 | 1.9 0 0 -54", "ala3", "1.15 0 0 24 | 1.3 0 0 -64 | 1.9 0 0 -58");
    /** Tirada de lado, abierta, sin fuerza para recogerse. */
    private static final AnimationDefinition ATURDIDA = animar(2, true,
            "torso", "0 88 34 28 | 1 91 38 28 | 2 88 34 28", "ala2", "0 5 0 -44 | 1 7 0 -48 | 2 5 0 -44", "ala3", "0 4 0 -34 | 1 1 0 -40 | 2 4 0 -34");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false, "torso", "0.12 -22 14 8 | 0.4 -12 6 4", "ala2", "0.14 0 0 -20", "ala3", "0.16 0 0 -26");
    private static final AnimationDefinition SACUDIDA = animar(0.35F, false, "torso", "0.05 -6 4 3", "ala2", "0.06 0 0 -6", "ala3", "0.07 0 0 -9");
    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, 60, 0, 0), giro(0.7F, 24, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("ala2", rotar(giro(0, 0, 0, -50), giro(0.8F, 0, 0, -40), giro(1.2F, 0, 0, 0)))
            .addAnimation("ala3", rotar(giro(0, 0, 0, -50), giro(0.8F, 0, 0, -50), giro(1.2F, 0, 0, 0)))
            .build();
    /** Quiere subir una vez más. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(4)
            .addAnimation("torso", rotar(giro(0, 88, 34, 28), giro(0.8F, -20, 0, 28), giro(1.4F, -26, 0, 30), giro(2, 60, 10, 30), giro(2.4F, 96, 14, 30), giro(4, 96, 14, 30)))
            .addAnimation("ala2", rotar(giro(0, 0, 0, -34), giro(0.8F, 0, 0, -66), giro(1.4F, 0, 0, -72), giro(2.4F, 0, 0, -30), giro(4, 0, 0, -20)))
            .addAnimation("ala3", rotar(giro(0, 0, 0, -30), giro(0.8F, 0, 0, -60), giro(1.4F, 0, 0, -70), giro(2.4F, 0, 0, -10), giro(4, 0, 0, 0)))
            .build();

    private final ModelPart torso, ala2, ala3, raiz, luz, base;
    private final ModelPart[] plumas, garras;

    AlaModelo(ResourceManager recursos) {
        super("ala", recursos);
        postura("torso", 4, 0, PLIEGA1);
        postura("ala2", 0, 0, PLIEGA2);
        postura("ala3", 0, 0, PLIEGA3);
        torso = hueso("torso");
        ala2 = hueso("ala2");
        ala3 = hueso("ala3");
        raiz = hueso("raiz");
        luz = hueso("luz");
        base = hueso("base");
        plumas = serie("pluma");
        garras = serie("garra");
        escala = 1.7F;
        hondo = 4;
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> ALETAZO;
            case ATAQUE_DOBLE -> DOS;
            case ATAQUE_LARGO -> PUNTADA;
            case ATAQUE_IMPARABLE -> VUELTA;
            case CARGA -> CAER;
            case CAMBIAR -> CAMBIAR;
            case ATURDIDO, REMATADO -> ATURDIDA;
            case TAMBALEO -> TAMBALEO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Ala e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        boolean clavada = !muerto && a == Accion.ESCRIBIR, bate = !muerto && a == Accion.DISPUTAR;
        if (!clavada && !bate) animate(e.reposo, REPOSO, edad);
        AnimationDefinition g = muerto ? MUERTE : gesto(a);
        if (g != null) animate(muerto ? e.muerte : e.gesto, g, edad);
        float t = e.tiempoAccion() + edad - e.tickCount;
        if (clavada) {
            // tira para soltarse; sujeta, tira más
            float tira = Mth.sin(edad * (e.sujeta() ? 0.9F : 0.45F)) * (e.sujeta() ? 2.4F : 1.2F);
            girar(torso, 97 - 3 + tira, tira, -PLIEGA1);
            girar(ala2, -tira, 0, -PLIEGA2 + tira * 1.6F);
            girar(ala3, 3 + tira, 0, -PLIEGA3);
        }
        if (bate) batir(t);
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal(), a == Accion.TAMBALEO || clavada ? 1.5F : 5);
        boolean expuesta = e.sujeta() || a == Accion.ATURDIDO;
        raiz.xScale = raiz.yScale = expuesta ? 1.25F + Mth.sin(edad * 0.5F) * 0.2F : 0.55F;
        float vida = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 2600F) : 1;
        raiz.zScale = luz.xScale = luz.yScale = vida;
        if (lejos) return;
        moverRopa(e, edad, fuerzaPaso);
        for (int i = 0; i < plumas.length; i++) {
            plumas[i].xRot += Mth.clamp(-atras * 0.5F, -0.5F, 0.4F) + Mth.sin(edad * 0.09F + i * 0.6F) * 0.05F;
            plumas[i].zRot += lado * 0.12F + Mth.sin(edad * 0.07F + i * 0.9F) * 0.035F + (bate ? Mth.sin(edad * 0.8F + i) * 0.04F : 0);
        }
        // anda a tirones, de dos en dos patas
        for (int i = 0; i < garras.length; i++) {
            float f = paso * 0.9F + i * Mth.PI * 2 / 3;
            garras[i].xRot -= Math.max(0, Mth.sin(f)) * 0.5F * fuerzaPaso;
            garras[i].yRot += Mth.cos(f) * 0.3F * fuerzaPaso;
        }
        base.y -= Math.abs(Mth.sin(paso * 0.9F)) * 1.6F * fuerzaPaso;
        base.zRot += Mth.sin(paso * 0.45F) * 0.06F * fuerzaPaso;
    }

    private static void girar(ModelPart p, float x, float y, float z) {
        p.xRot += x * Mth.DEG_TO_RAD;
        p.yRot += y * Mth.DEG_TO_RAD;
        p.zRot += z * Mth.DEG_TO_RAD;
    }

    /** Se abre, y desde ahí bate: despacio hacia atrás y de golpe hacia delante, justo cuando empuja el viento. */
    private void batir(float t) {
        float abre = Mth.clamp(t / 20, 0, 1), x = -24 * abre, f = t - Ala.PREVIO;
        abre = abre * abre * (3 - 2 * abre);
        if (f >= 0 && f < Ala.BATE * Ala.ALETAZOS) {
            f %= Ala.BATE;
            int ida = Ala.SOPLO - 7;
            x = f < ida ? Mth.lerp(f / ida, -10, -38) : f < Ala.SOPLO ? Mth.lerp((f - ida) / 7, -38, 48) : Mth.lerp((f - Ala.SOPLO) / (Ala.BATE - Ala.SOPLO), 48, -10);
        }
        girar(torso, x, 0, (-PLIEGA1 - 8) * abre);
        girar(ala2, x * 0.2F, 0, -56 * abre);
        girar(ala3, x * 0.3F, 0, -58 * abre);
    }
}
