package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Madre;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Se mueve despacio y con cariño, hasta que golpea. La cara siempre igual. */
final class MadreModelo extends OlvidadoModelo<Madre> {
    /** Con el cazo, en 1.1 s (tick 22). */
    private static final AnimationDefinition CAZO = animar(2.2F, false,
            "torso", "0.5 -10 -28 0 | 0.98 -16 -40 0 | 1.1 30 24 0 | 1.5 28 28 0", "cabeza", "0.5 4 24 8 | 0.98 6 34 12 | 1.1 -16 -16 0 | 1.5 -14 -20 0",
            "brazoI", "0.5 -110 0 -30 | 0.98 -140 0 -40 | 1.1 -50 0 26 | 1.5 -40 0 34", "codoI", "0.5 -40 0 0 | 0.98 -56 0 0 | 1.1 24 0 0 | 1.5 20 0 0", "brazoD", "0.98 10 0 20 | 1.1 24 0 30 | 1.5 24 0 30",
            "musloI", "0.98 10 0 0 | 1.1 -24 0 0 | 1.5 -22 0 0", "piernaI", "1.1 20 0 0 | 1.5 18 0 0", "musloD", "1.1 14 0 0");
    /** El cazo en 1 s (tick 20) y la aguja de vuelta en 1.8 s (tick 36). */
    private static final AnimationDefinition DOS = animar(2.9F, false,
            "torso", "0.45 -6 -36 0 | 0.87 -8 -48 0 | 1 16 34 0 | 1.35 10 46 0 | 1.67 4 54 0 | 1.8 20 -38 0 | 2.25 18 -44 0", "cabeza", "0.87 0 40 0 | 1 -6 -26 0 | 1.67 0 -44 0 | 1.8 -8 30 0 | 2.25 -8 34 0",
            "brazoI", "0.45 -70 0 -50 | 0.87 -80 0 -66 | 1 -70 0 20 | 1.67 -20 0 10 | 1.8 20 0 -40", "codoI", "0.87 -30 0 0 | 1 20 0 0", "brazoD", "0.87 -20 0 20 | 1.35 -70 0 60 | 1.67 -84 0 74 | 1.8 -74 0 -16 | 2.25 -60 0 -34", "codoD", "1.67 -30 0 0 | 1.8 34 0 0 | 2.25 30 0 0",
            "musloI", "1 -20 0 0 | 1.8 12 0 0", "musloD", "1 12 0 0 | 1.8 -22 0 0 | 2.25 -20 0 0");
    /** Apunta con la aguja y la clava en 1.35 s (tick 27). */
    private static final AnimationDefinition AGUJA = animar(2.6F, false,
            "torso", "0.5 -8 44 0 | 1.2 -12 52 0 | 1.35 26 -34 0 | 1.9 24 -36 0", "cabeza", "0.5 6 -40 10 | 1.2 6 -48 14 | 1.35 -18 30 0 | 1.9 -18 32 0",
            "brazoD", "0.5 -70 0 34 | 1.2 -62 0 42 | 1.35 -92 0 2 | 1.9 -90 0 2", "codoD", "0.5 -80 0 0 | 1.2 -92 0 0 | 1.35 40 0 0 | 1.9 38 0 0", "aguja", "0.5 24 0 0 | 1.2 28 0 0 | 1.35 34 0 0 | 1.9 34 0 0",
            "brazoI", "0.5 -80 0 0 | 1.2 -88 0 4 | 1.35 24 0 -40 | 1.9 24 0 -40", "musloD", "1.35 -44 0 0 | 1.9 -42 0 0", "piernaD", "1.35 42 0 0 | 1.9 40 0 0", "musloI", "1.35 26 0 0 | 1.9 26 0 0");
    /** Los dos brazos arriba y al suelo en 2 s (tick 40): la rabieta de una mesa que se levanta. */
    private static final AnimationDefinition MESA = animar(3.4F, false,
            "torso", "0.7 -16 0 0 | 1.84 -30 0 0 | 2 48 0 0 | 2.7 44 0 0", "cabeza", "0.4 0 0 20 | 0.8 0 0 -20 | 1.2 0 0 20 | 1.84 -24 0 0 | 2 -20 0 0 | 2.7 -16 0 0",
            "brazoD", "0.7 -120 0 20 | 1.84 -148 0 14 | 2 -52 0 0 | 2.7 -50 0 0", "brazoI", "0.7 -120 0 -20 | 1.84 -148 0 -14 | 2 -52 0 0 | 2.7 -50 0 0", "codoD", "1.84 -24 0 0 | 2 30 0 0 | 2.7 26 0 0", "codoI", "1.84 -24 0 0 | 2 30 0 0 | 2.7 26 0 0",
            "musloD", "2 -36 0 6 | 2.7 -32 0 6", "piernaD", "2 46 0 0 | 2.7 40 0 0", "musloI", "2 -16 0 -6 | 2.7 -12 0 -6", "piernaI", "2 44 0 0 | 2.7 38 0 0");
    /** Cose en el aire, con la cabeza ladeada, y llama con la otra mano. */
    private static final AnimationDefinition COSER = animar(1.6F, true,
            "torso", "0 6 -8 0 | 0.8 8 8 0 | 1.6 6 -8 0", "cabeza", "0 8 -10 16 | 0.8 8 10 20 | 1.6 8 -10 16", "brazoD", "0 -34 0 -14 | 0.4 -44 0 16 | 0.8 -58 0 30 | 1.2 -26 0 6 | 1.6 -34 0 -14", "codoD", "0 -10 0 0 | 0.8 -40 0 0 | 1.6 -10 0 0",
            "brazoI", "0 -46 0 -10 | 0.8 -36 0 -10 | 1.6 -46 0 -10", "codoI", "0 34 0 0 | 0.8 -30 0 0 | 1.6 34 0 0");
    /** Abre los brazos durante 1.7 s (tick 34) y corre con ellos abiertos. */
    private static final AnimationDefinition ABRAZO = animar(4.4F, false,
            "torso", "0.5 -14 0 0 | 1.6 -18 0 0 | 1.75 26 0 0 | 4.2 26 0 0", "cabeza", "0.5 -6 0 14 | 1.6 -8 0 18 | 1.75 -24 0 0 | 4.2 -24 0 0", "brazoD", "0.5 -20 0 60 | 1.6 -34 0 84 | 1.75 -60 0 50 | 4.2 -60 0 50", "brazoI", "0.5 -14 0 -60 | 1.6 -28 0 -84 | 1.75 -54 0 -50 | 4.2 -54 0 -50",
            "codoD", "0.5 40 0 0 | 4.2 36 0 0", "codoI", "0.5 44 0 0 | 4.2 40 0 0", "musloD", "1.7 0 0 0 | 1.85 -40 0 0 | 2.05 34 0 0 | 2.25 -40 0 0 | 2.45 34 0 0 | 2.65 -40 0 0 | 2.85 34 0 0 | 3.05 -40 0 0 | 3.25 34 0 0 | 3.45 -40 0 0 | 3.65 34 0 0 | 3.85 -40 0 0 | 4.1 34 0 0",
            "musloI", "1.7 0 0 0 | 1.85 34 0 0 | 2.05 -40 0 0 | 2.25 34 0 0 | 2.45 -40 0 0 | 2.65 34 0 0 | 2.85 -40 0 0 | 3.05 34 0 0 | 3.25 -40 0 0 | 3.45 34 0 0 | 3.65 -40 0 0 | 3.85 34 0 0 | 4.1 -40 0 0");
    /** De rodillas, recogiéndose lo que se le sale. */
    private static final AnimationDefinition DESCOSIDA = animar(1.6F, true,
            "torso", "0 30 -6 0 | 0.8 36 6 0 | 1.6 30 -6 0", "cabeza", "0 18 0 -14 | 0.8 24 0 14 | 1.6 18 0 -14", "brazoD", "0 -14 0 -26 | 0.8 -22 0 -32 | 1.6 -14 0 -26", "codoD", "0 -14 0 0 | 0.8 -24 0 0 | 1.6 -14 0 0", "brazoI", "0 -16 0 26 | 0.8 -8 0 32 | 1.6 -16 0 26", "codoI", "0 -22 0 0 | 0.8 -12 0 0 | 1.6 -22 0 0",
            "musloD", "0 -46 0 6 | 1.6 -46 0 6", "piernaD", "0 78 0 0 | 1.6 78 0 0", "musloI", "0 -20 0 -6 | 1.6 -20 0 -6", "piernaI", "0 82 0 0 | 1.6 82 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 30 0 0 | 1.15 36 0 0 | 1.3 -22 0 0 | 1.9 -18 0 0", "cabeza", "0.3 20 0 24 | 0.55 20 0 -24 | 0.8 22 0 24 | 1.15 30 0 0 | 1.3 -26 0 0 | 1.9 -22 0 0",
            "brazoD", "0.5 -110 0 -20 | 1.15 -120 0 -26 | 1.3 -60 0 76 | 1.9 -56 0 70", "brazoI", "0.5 -110 0 20 | 1.15 -120 0 26 | 1.3 -60 0 -76 | 1.9 -56 0 -70", "codoD", "0.5 -60 0 0 | 1.15 -70 0 0 | 1.3 10 0 0", "codoI", "0.5 -60 0 0 | 1.15 -70 0 0 | 1.3 10 0 0");

    private final ModelPart mascara, descosido, luz;

    MadreModelo(ResourceManager recursos) {
        super("madre", recursos);
        postura("torso", 6, 0, 0);
        postura("cabeza", 4, 0, 6);
        postura("brazoD", -30, 0, 12);
        postura("codoD", -52, 0, 0);
        postura("aguja", 70, 0, 0);
        postura("brazoI", -36, 0, -12);
        postura("codoI", -56, 0, 0);
        postura("cazo", 60, 0, 0);
        postura("musloD", -6, 0, 3);
        postura("piernaD", 10, 0, 0);
        postura("pieD", -4, 0, 0);
        postura("musloI", 4, 0, -3);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -10, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -7 : 7, 0, 0);
        postura("faldon7", 0, 0, 7);
        postura("faldon8", 0, 0, -7);
        hondo = 3;
        mascara = hueso("mascara");
        descosido = hueso("descosido");
        luz = hueso("luz");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> CAZO;
            case ATAQUE_DOBLE -> DOS;
            case ATAQUE_LARGO -> AGUJA;
            case ATAQUE_IMPARABLE -> MESA;
            case CONJURAR -> COSER;
            case CARGA -> ABRAZO;
            case ESCRIBIR -> DESCOSIDA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Madre e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.7F, edad, giroCabeza, inclinacion);
        mascara.visible = !e.sinCara();
        boolean suelta = e.descosida();
        descosido.visible = suelta || e.sinCara();
        // en la segunda fase la cara ya no le ajusta; con las puntadas sueltas, le cuelga
        if (suelta) {
            mascara.xRot -= 0.28F + Mth.sin(edad * 0.3F) * 0.06F;
            descosido.xScale = 1 + Mth.sin(edad * 0.4F) * 0.12F;
        } else if (e.fase() > 1) mascara.zRot += 0.12F;
        if (e.isAlive()) luz.xScale = luz.yScale = suelta ? 1.4F : 0.9F;
    }
}
