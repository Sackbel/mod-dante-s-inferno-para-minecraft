package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Viejos;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Dos cabezas que no se miran más que para llevarse la contraria. La que se cree por delante se yergue; la otra rezonga. */
final class ViejosModelo extends OlvidadoModelo<Viejos> {
    /** El bastón de uno, de arriba abajo, en 1.1 s (tick 22). */
    private static final AnimationDefinition BASTONAZO = animar(2.1F, false,
            "torso", "0.5 -14 16 0 | 0.98 -20 22 0 | 1.1 28 -12 0 | 1.5 26 -14 0",
            "brazoD", "0.5 -80 0 10 | 0.98 -112 0 12 | 1.1 -12 0 -6 | 1.5 -8 0 -6", "codoD", "0.98 -20 0 0 | 1.1 44 0 0 | 1.5 42 0 0", "manoD", "0.98 -30 0 0 | 1.1 24 0 0 | 1.5 22 0 0",
            "musloD", "0.98 10 0 0 | 1.1 -28 0 0 | 1.5 -26 0 0", "piernaD", "1.1 26 0 0 | 1.5 24 0 0", "musloI", "1.1 16 0 0 | 1.5 14 0 0");
    /** Primero uno, 0.9 s (tick 18), y luego el otro, que no va a ser menos: 1.65 s (tick 33). */
    private static final AnimationDefinition PORFIA = animar(2.6F, false,
            "torso", "0.4 -4 36 0 | 0.8 -6 48 0 | 0.9 14 -30 0 | 1.2 6 -40 0 | 1.55 -4 -50 0 | 1.65 16 32 0 | 2 14 38 0",
            "brazoD", "0.4 -20 0 50 | 0.8 -26 0 66 | 0.9 -30 0 -20 | 1.2 -16 0 -14 | 1.65 16 0 16 | 2 12 0 14", "codoD", "0.8 30 0 0 | 0.9 50 0 0 | 1.65 0 0 0", "manoD", "0.8 40 0 0 | 0.9 50 0 0 | 1.3 10 0 0",
            "brazoI", "0.8 14 0 -16 | 1.2 -20 0 -50 | 1.55 -26 0 -66 | 1.65 -30 0 20 | 2 -24 0 22", "codoI", "1.2 30 0 0 | 1.55 40 0 0 | 1.65 54 0 0 | 2 50 0 0", "manoI", "1.2 30 0 0 | 1.55 40 0 0 | 1.65 50 0 0 | 2 44 0 0",
            "musloI", "0.9 -20 0 0 | 1.3 -8 0 0", "musloD", "1.65 -22 0 0 | 2 -18 0 0");
    /** Los dos bastones arriba y sentada de golpe, en 1.7 s (tick 34). */
    private static final AnimationDefinition SENTADA = animar(3, false,
            "torso", "0.6 -10 0 0 | 1.5 -20 0 0 | 1.7 22 0 0 | 2.3 18 0 0",
            "brazoD", "0.6 -70 0 30 | 1.5 -120 0 34 | 1.7 -10 0 30 | 2.3 -8 0 26", "brazoI", "0.6 -70 0 -30 | 1.5 -120 0 -34 | 1.7 -10 0 -30 | 2.3 -8 0 -26",
            "codoD", "1.5 20 0 0 | 1.7 30 0 0 | 2.3 26 0 0", "codoI", "1.5 20 0 0 | 1.7 30 0 0 | 2.3 26 0 0",
            "musloD", "0.6 -20 0 0 | 1.5 8 0 0 | 1.7 -76 0 6 | 2.3 -72 0 6", "piernaD", "0.6 34 0 0 | 1.5 0 0 0 | 1.7 82 0 0 | 2.3 78 0 0",
            "musloI", "0.6 -20 0 0 | 1.5 8 0 0 | 1.7 -76 0 -6 | 2.3 -72 0 -6", "piernaI", "0.6 34 0 0 | 1.5 0 0 0 | 1.7 82 0 0 | 2.3 78 0 0");
    /** Se agachan, y desde 1.5 s (tick 30) van de espaldas a todo, con el banco por delante. */
    private static final AnimationDefinition EMBESTIR = animar(3.6F, false,
            "torso", "0.5 -16 0 0 | 1.4 -24 0 0 | 1.6 46 0 4 | 2.4 48 0 -4 | 2.7 10 0 0", "brazoD", "0.5 -30 0 20 | 1.4 10 0 36 | 1.6 40 0 40 | 2.4 40 0 34", "brazoI", "0.5 -30 0 -20 | 1.4 10 0 -36 | 1.6 40 0 -40 | 2.4 40 0 -34",
            "musloD", "1.4 -10 0 0 | 1.6 -40 0 0 | 1.8 34 0 0 | 2 -40 0 0 | 2.2 34 0 0 | 2.4 -40 0 0", "piernaD", "1.6 20 0 0 | 1.8 40 0 0 | 2 20 0 0 | 2.2 40 0 0 | 2.4 20 0 0",
            "musloI", "1.4 -10 0 0 | 1.6 34 0 0 | 1.8 -40 0 0 | 2 34 0 0 | 2.2 -40 0 0 | 2.4 34 0 0", "piernaI", "1.6 40 0 0 | 1.8 20 0 0 | 2 40 0 0 | 2.2 20 0 0 | 2.4 40 0 0");
    /** Abren los brazos y los cierran sobre su invitado en 1.7 s (tick 34); al aire, se caen sentados. */
    private static final AnimationDefinition INVITAR = animar(3.1F, false,
            "torso", "0.5 -8 0 0 | 1.4 -14 0 0 | 1.7 26 0 0 | 2.5 20 0 0",
            "brazoD", "0.5 -30 0 60 | 1.4 -36 0 78 | 1.7 -56 0 -20 | 2.5 -30 0 0", "brazoI", "0.5 -30 0 -60 | 1.4 -36 0 -78 | 1.7 -56 0 20 | 2.5 -30 0 0", "codoD", "1.4 30 0 0 | 1.7 10 0 0", "codoI", "1.4 30 0 0 | 1.7 10 0 0",
            "musloD", "1.6 0 0 0 | 1.9 -70 0 6 | 2.6 -60 0 6", "piernaD", "1.6 0 0 0 | 1.9 78 0 0 | 2.6 66 0 0", "musloI", "1.6 0 0 0 | 1.9 -70 0 -6 | 2.6 -60 0 -6", "piernaI", "1.6 0 0 0 | 1.9 78 0 0 | 2.6 66 0 0");
    /** Sentados, con él en medio. */
    private static final AnimationDefinition TERTULIA = animar(2, true,
            "torso", "0 6 -4 0 | 1 10 4 0 | 2 6 -4 0", "brazoD", "0 -44 0 -14 | 1 -50 0 -18 | 2 -44 0 -14", "brazoI", "0 -50 0 18 | 1 -44 0 14 | 2 -50 0 18",
            "musloD", "0 -74 0 10 | 2 -74 0 10", "piernaD", "0 80 0 0 | 2 80 0 0", "musloI", "0 -74 0 -10 | 2 -74 0 -10", "piernaI", "0 80 0 0 | 2 80 0 0");
    /** Se dan de bastonazos el uno al otro y luego se vuelven hacia ellos, en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.3 10 20 6 | 0.6 10 -20 -6 | 0.9 14 14 6 | 1.15 24 0 0 | 1.3 -22 0 0 | 1.9 -16 0 0",
            "brazoD", "0.3 -110 0 -20 | 0.6 -60 0 10 | 0.9 -116 0 -24 | 1.15 -30 0 20 | 1.3 -70 0 74 | 1.9 -66 0 66", "brazoI", "0.3 -60 0 -10 | 0.6 -110 0 20 | 0.9 -60 0 -10 | 1.15 -30 0 -20 | 1.3 -70 0 -74 | 1.9 -66 0 -66");

    private final ModelPart cabeza, otra, quijada, quijadaB, banco;

    ViejosModelo(ResourceManager recursos) {
        super("viejos", recursos);
        postura("torso", 12, 0, 0);
        postura("cabeza", -8, -6, 5);
        postura("otra", -8, 6, -5);
        postura("brazoD", -40, 0, 14);
        postura("codoD", -40, 0, 0);
        postura("brazoI", -32, 0, -14);
        postura("codoI", -50, 0, 0);
        postura("musloD", -8, 0, 5);
        postura("piernaD", 14, 0, -3);
        postura("pieD", -6, 0, 0);
        postura("musloI", 2, 0, -5);
        postura("piernaI", 8, 0, 3);
        postura("pieI", -10, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -6 : 7, 0, 0);
        hondo = 5;
        escala = 1.55F;
        cabeza = hueso("cabeza");
        otra = hueso("otra");
        quijada = hueso("quijada");
        quijadaB = hueso("quijadaB");
        banco = hueso("banco");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BASTONAZO;
            case ATAQUE_DOBLE -> PORFIA;
            case ATAQUE_IMPARABLE -> SENTADA;
            case CARGA -> EMBESTIR;
            case CONJURAR -> INVITAR;
            case AGARRAR -> TERTULIA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Viejos e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza * 0.5F, inclinacion * 0.4F);
        float s = e.saldo(), giro = Mth.clamp(giroCabeza, -40, 40) * 0.5F * Mth.DEG_TO_RAD;
        boolean mudo = e.postura() == Accion.ATURDIDO || e.postura() == Accion.REMATADO || e.muerte.isStarted();
        otra.yRot += giro;
        if (mudo) {
            otra.xRot += 0.4F;
            otra.zRot -= Mth.sin(edad * 0.2F) * 0.18F;
            quijada.xRot = quijadaB.xRot = 0.5F;
        } else {
            // se turnan para llevarse la contraria; con alguien en medio, solo grita uno
            int habla = e.habla();
            float turno = Mth.sin(edad * 0.045F + e.getId());
            boolean uno = habla < 0 || habla == 0 && turno > 0.15F, dos = habla > 0 || habla == 0 && turno < -0.15F;
            hablar(cabeza, quijada, uno, habla != 0, -1, edad);
            hablar(otra, quijadaB, dos, habla != 0, 1, edad + 13);
            // la de quien más golpes ha llevado, encogida; la otra, mirando por encima
            cabeza.xRot += s * 0.35F;
            otra.xRot -= s * 0.35F;
            cabeza.y += Math.max(0, s) * 1.6F;
            otra.y += Math.max(0, -s) * 1.6F;
        }
        banco.xRot += Mth.sin(paso * 0.9F) * 0.09F * fuerzaPaso;
        banco.zRot += Mth.sin(paso * 0.45F) * 0.05F * fuerzaPaso;
    }

    /** {@code lado}: hacia dónde queda el otro. */
    private static void hablar(ModelPart c, ModelPart q, boolean si, boolean grita, int lado, float edad) {
        if (!si) {
            q.xRot = 0.05F;
            c.yRot -= grita ? lado * 0.35F : 0;
            return;
        }
        q.xRot = 0.15F + Math.abs(Mth.sin(edad * 0.7F)) * (grita ? 0.6F : 0.35F);
        c.yRot += lado * (grita ? 0.1F : 0.4F);
        c.xRot += Mth.sin(edad * 0.7F) * (grita ? 0.14F : 0.06F);
        if (grita) c.y -= 2;
    }
}
