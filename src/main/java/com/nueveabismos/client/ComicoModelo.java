package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Comico;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Todo lo hace para el público: gestos anchos y pausas de más. */
final class ComicoModelo extends OlvidadoModelo<Comico> {
    /** Un tajo con vuelo en 0.95 s (tick 19). */
    private static final AnimationDefinition TAJO = animar(1.9F, false,
            "torso", "0.4 -12 34 0 | 0.82 -14 46 0 | 0.95 22 -34 0 | 1.3 18 -44 0", "cabeza", "0.4 -8 -26 0 | 0.82 -10 -36 0 | 0.95 -8 24 0 | 1.3 -14 34 0",
            "brazoD", "0.4 -120 0 50 | 0.82 -146 0 62 | 0.95 -60 0 -28 | 1.3 -40 0 -48", "codoD", "0.82 -40 0 0 | 0.95 30 0 0 | 1.3 24 0 0",
            "brazoI", "0.4 -30 0 -70 | 0.82 -40 0 -86 | 0.95 30 0 -50 | 1.3 30 0 -60", "musloD", "0.82 14 0 0 | 0.95 -30 0 0 | 1.3 -28 0 0", "piernaD", "0.95 24 0 0 | 1.3 22 0 0", "musloI", "0.82 -12 0 0 | 0.95 18 0 0");
    /** De ida en 0.8 s (tick 16) y de vuelta, con pirueta, en 1.45 s (tick 29). */
    private static final AnimationDefinition PIRUETA = animar(2.5F, false,
            "torso", "0.3 -6 40 0 | 0.68 -8 52 0 | 0.8 18 -36 0 | 1 4 -120 0 | 1.2 0 -240 0 | 1.45 18 -394 0 | 1.9 16 -400 0 | 2.49 0 -360 0", "cabeza", "0.68 0 -36 0 | 0.8 -8 20 0 | 1.45 -10 24 0",
            "brazoD", "0.3 -80 0 60 | 0.68 -90 0 80 | 0.8 -80 0 -20 | 1.2 -84 0 40 | 1.45 -84 0 -10 | 1.9 -60 0 -40", "codoD", "0.68 -30 0 0 | 0.8 36 0 0 | 1.45 40 0 0", "brazoI", "0.68 -20 0 -60 | 1.2 -60 0 -80 | 1.45 10 0 -80 | 1.9 20 0 -60",
            "musloI", "0.8 14 0 0 | 1.1 -40 0 0 | 1.45 12 0 0", "piernaI", "1.1 60 0 0 | 1.45 8 0 0", "musloD", "0.8 -20 0 0 | 1.45 -26 0 0", "piernaD", "0.8 16 0 0 | 1.45 22 0 0");
    /** Estocada a fondo en 1.3 s (tick 26). */
    private static final AnimationDefinition ESTOCADA = animar(2.4F, false,
            "torso", "0.4 -6 50 0 | 1.1 -10 56 0 | 1.3 26 -40 0 | 1.8 24 -42 0", "cabeza", "0.4 0 -44 0 | 1.1 2 -50 0 | 1.3 -20 34 0 | 1.8 -20 36 0",
            "brazoD", "0.4 -60 0 30 | 1.1 -50 0 40 | 1.3 -92 0 0 | 1.8 -90 0 0", "codoD", "0.4 -70 0 0 | 1.1 -84 0 0 | 1.3 48 0 0 | 1.8 46 0 0", "util", "1.1 20 0 0 | 1.3 40 0 0 | 1.8 38 0 0",
            "brazoI", "0.4 -130 0 -30 | 1.1 -140 0 -34 | 1.3 40 0 -70 | 1.8 40 0 -70", "codoI", "1.1 -50 0 0 | 1.3 0 0 0", "musloD", "1.1 8 0 0 | 1.3 -56 0 0 | 1.8 -54 0 0", "piernaD", "1.3 52 0 0 | 1.8 50 0 0", "musloI", "1.1 -20 0 0 | 1.3 34 0 0 | 1.8 34 0 0");
    /** La reverencia: brazos arriba, espera el aplauso, y abajo en 1.8 s (tick 36). */
    private static final AnimationDefinition REVERENCIA = animar(2.9F, false,
            "torso", "0.5 -18 0 0 | 1.6 -26 0 0 | 1.8 72 0 0 | 2.4 68 0 0", "cabeza", "0.5 -16 0 0 | 1.6 -22 0 0 | 1.8 10 0 0 | 2.4 8 0 0",
            "brazoD", "0.5 -140 0 50 | 1.6 -164 0 40 | 1.8 -20 0 76 | 2.4 -16 0 80", "brazoI", "0.5 -140 0 -50 | 1.6 -164 0 -40 | 1.8 -60 0 30 | 2.4 -60 0 34", "codoI", "1.8 -60 0 0 | 2.4 -60 0 0",
            "musloI", "1.8 26 0 0 | 2.4 24 0 0", "musloD", "1.8 -30 0 0 | 2.4 -28 0 0", "piernaI", "1.8 40 0 0 | 2.4 38 0 0", "piernaD", "1.8 14 0 0");
    /** Los que esperan su entrada: se señalan la cara que no tienen. */
    private static final AnimationDefinition ESPERA = animar(2.4F, true,
            "torso", "0 6 -10 0 | 1.2 8 10 0 | 2.4 6 -10 0", "cabeza", "0 4 -10 14 | 1.2 4 12 -14 | 2.4 4 -10 14", "brazoI", "0 -96 0 26 | 1.2 -104 0 30 | 2.4 -96 0 26", "codoI", "0 -76 0 0 | 1.2 -84 0 0 | 2.4 -76 0 0", "brazoD", "0 10 0 30 | 2.4 10 0 30");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.4 34 0 0 | 0.9 38 0 0 | 1.3 -26 0 0 | 1.9 -20 0 0", "cabeza", "0.4 20 30 0 | 0.6 20 -30 0 | 0.9 24 0 0 | 1.3 -30 0 0 | 1.5 -30 0 16 | 1.7 -30 0 -16 | 1.9 -26 0 0",
            "brazoD", "0.4 -80 0 -20 | 0.9 -90 0 -26 | 1.3 -110 0 80 | 1.9 -104 0 76", "brazoI", "0.4 -80 0 20 | 0.9 -90 0 26 | 1.3 -110 0 -80 | 1.9 -104 0 -76", "codoD", "0.9 -70 0 0 | 1.3 0 0 0", "codoI", "0.9 -70 0 0 | 1.3 0 0 0");

    private final ModelPart[][] papel;
    private final ModelPart careta, brillo, cabeza;

    ComicoModelo(ResourceManager recursos) {
        super("comico", recursos);
        postura("torso", 3, -14, 0);
        postura("cabeza", 0, 12, 4);
        postura("brazoD", -34, 0, 14);
        postura("codoD", -46, 0, 0);
        postura("util", 70, 0, 0);
        postura("brazoI", -8, 0, -40);
        postura("codoI", -70, 0, 0);
        postura("musloD", -10, 0, 5);
        postura("piernaD", 10, 0, 0);
        postura("pieD", 0, 0, 0);
        postura("musloI", 8, 0, -6);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -14, 0, 0);
        papel = new ModelPart[][] {{hueso("trajeA"), hueso("tocadoA")}, {hueso("trajeB"), hueso("tocadoB"), hueso("enaguaB")}, {hueso("trajeC"), hueso("tocadoC")}};
        careta = hueso("careta");
        brillo = hueso("brillo");
        cabeza = hueso("cabeza");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> TAJO;
            case ATAQUE_DOBLE -> PIRUETA;
            case ATAQUE_LARGO -> ESTOCADA;
            case ATAQUE_IMPARABLE -> REVERENCIA;
            case CONJURAR -> ESPERA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Comico e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        for (int i = 0; i < papel.length; i++) for (ModelPart p : papel[i]) p.visible = i == e.cual();
        careta.visible = e.conCareta();
        brillo.xScale = brillo.yScale = 1.2F + Mth.sin(edad * 0.3F) * 0.3F;
        // sin careta, la cabeza va buscando a quien la lleva
        if (!e.conCareta() && e.isAlive()) cabeza.zRot += Mth.sin(edad * 0.13F + e.getId()) * 0.16F;
    }
}
