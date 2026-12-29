package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Penitente;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Carga con el madero y arrastra el azote. Las llagas solo se le encienden cuando ha cumplido la penitencia. */
final class PenitenteModelo extends OlvidadoModelo<Penitente> {
    /** De fuera adentro en 1 s (tick 20). */
    private static final AnimationDefinition AZOTE = animar(1.9F, false,
            "torso", "0.4 -8 34 0 | 0.87 -12 46 0 | 1 20 -32 0 | 1.4 18 -38 0", "cabeza", "0.87 6 -36 0 | 1 -12 24 0 | 1.4 -10 28 0",
            "brazoD", "0.4 -80 0 40 | 0.87 -110 0 62 | 1 -44 0 -20 | 1.4 -36 0 -26", "codoD", "0.4 -30 0 0 | 0.87 -48 0 0 | 1 40 0 0 | 1.4 34 0 0", "azote", "0.87 -50 0 0 | 1 20 0 0 | 1.4 10 0 0",
            "brazoI", "0.87 -20 0 -16 | 1 24 0 -30 | 1.4 20 0 -28", "musloD", "0.87 10 0 0 | 1 -28 0 0 | 1.4 -26 0 0", "piernaD", "1 24 0 0 | 1.4 22 0 0", "musloI", "1 18 0 0 | 1.4 16 0 0");
    /** Ida en 0.8 s (tick 16) y vuelta en 1.55 s (tick 31). */
    private static final AnimationDefinition IDA_Y_VUELTA = animar(2.4F, false,
            "torso", "0.35 -6 30 0 | 0.68 -8 40 0 | 0.8 16 -30 0 | 1.1 8 -44 0 | 1.42 2 -50 0 | 1.55 14 34 0 | 1.9 12 40 0", "cabeza", "0.68 4 -30 0 | 0.8 -8 22 0 | 1.42 0 40 0 | 1.55 -8 -26 0 | 1.9 -8 -30 0",
            "brazoD", "0.35 -60 0 44 | 0.68 -80 0 60 | 0.8 -56 0 -18 | 1.1 -60 0 -36 | 1.42 -70 0 -48 | 1.55 -60 0 40 | 1.9 -48 0 50", "codoD", "0.68 -30 0 0 | 0.8 36 0 0 | 1.42 -20 0 0 | 1.55 44 0 0 | 1.9 38 0 0", "azote", "0.68 -40 0 0 | 0.8 16 0 0 | 1.42 -40 0 0 | 1.55 16 0 0 | 1.9 8 0 0",
            "brazoI", "0.8 16 0 -26 | 1.55 -16 0 -14 | 1.9 -12 0 -12", "musloD", "0.8 -24 0 0 | 1.55 8 0 0", "piernaD", "0.8 20 0 0 | 1.55 8 0 0", "musloI", "0.8 14 0 0 | 1.55 -24 0 0 | 1.9 -22 0 0", "piernaI", "1.55 20 0 0 | 1.9 18 0 0");
    /** Lo voltea sobre la cabeza y barre todo en redondo en 1.6 s (tick 32). */
    private static final AnimationDefinition REMOLINO = animar(2.9F, false,
            "torso", "0.4 -10 14 0 | 0.8 -12 -14 0 | 1.2 -12 16 0 | 1.46 -18 40 0 | 1.6 30 -40 0 | 2.2 26 -52 0", "cabeza", "0.4 -10 0 0 | 1.46 -4 -30 0 | 1.6 -18 26 0 | 2.2 -16 34 0",
            "brazoD", "0.3 -150 0 34 | 0.5 -170 0 -10 | 0.7 -150 0 -20 | 0.9 -150 0 40 | 1.1 -170 0 -10 | 1.3 -150 0 20 | 1.46 -140 0 60 | 1.6 -50 0 -24 | 2.2 -40 0 -34", "codoD", "0.4 10 0 0 | 1.46 -20 0 0 | 1.6 40 0 0 | 2.2 34 0 0", "azote", "0.4 -30 0 0 | 1.46 -40 0 0 | 1.6 10 0 0",
            "brazoI", "0.4 -20 0 -40 | 1.46 -30 0 -50 | 1.6 30 0 -60 | 2.2 26 0 -56", "musloD", "1.46 6 0 4 | 1.6 -40 0 8 | 2.2 -38 0 8", "piernaD", "1.6 46 0 0 | 2.2 44 0 0", "musloI", "1.6 -8 0 -8 | 2.2 -8 0 -8", "piernaI", "1.6 44 0 0 | 2.2 40 0 0");
    /** Se azota por encima del hombro en 0.8, 1.6 y 2.4 s (ticks 16, 32 y 48), cada vez más hundido; al acabar, se yergue. */
    private static final AnimationDefinition PENITENCIA = animar(2.9F, false,
            "torso", "0.4 16 10 0 | 0.72 10 14 0 | 0.8 34 -4 0 | 1.2 24 10 0 | 1.52 16 14 0 | 1.6 42 -4 0 | 2 30 10 0 | 2.32 20 14 0 | 2.4 50 -4 0 | 2.62 -26 0 0 | 2.75 -26 0 0", "cabeza", "0.72 10 0 0 | 0.8 -30 0 10 | 1.52 14 0 0 | 1.6 -34 0 -10 | 2.32 16 0 0 | 2.4 -40 0 0 | 2.62 -34 0 0 | 2.75 -34 0 0",
            "brazoD", "0.4 -80 0 30 | 0.72 -60 0 40 | 0.8 -168 0 -10 | 1 -160 0 -8 | 1.2 -90 0 30 | 1.52 -60 0 44 | 1.6 -172 0 -10 | 1.8 -164 0 -8 | 2 -90 0 30 | 2.32 -56 0 48 | 2.4 -178 0 -10 | 2.62 -120 0 50 | 2.75 -120 0 50",
            "codoD", "0.72 10 0 0 | 0.8 -66 0 0 | 1 -60 0 0 | 1.52 10 0 0 | 1.6 -70 0 0 | 1.8 -64 0 0 | 2.32 10 0 0 | 2.4 -74 0 0 | 2.62 0 0 0", "azote", "0.72 0 0 0 | 0.8 -120 0 0 | 1 -110 0 0 | 1.52 0 0 0 | 1.6 -120 0 0 | 1.8 -110 0 0 | 2.32 0 0 0 | 2.4 -120 0 0 | 2.62 -40 0 0",
            "brazoI", "0.4 -20 0 6 | 0.8 -40 0 10 | 1.6 -44 0 12 | 2.4 -48 0 14 | 2.62 -100 0 -50 | 2.75 -100 0 -50", "codoI", "0.8 -40 0 0 | 2.4 -50 0 0 | 2.62 0 0 0",
            "musloD", "0.4 -40 0 4 | 2.4 -50 0 4 | 2.62 -4 0 0", "piernaD", "0.4 60 0 0 | 2.4 74 0 0 | 2.62 6 0 0", "musloI", "0.4 -30 0 -4 | 2.4 -40 0 -4 | 2.62 -4 0 0", "piernaI", "0.4 64 0 0 | 2.4 76 0 0 | 2.62 6 0 0");

    private final ModelPart luz;
    private final ModelPart[] ramales;

    PenitenteModelo(ResourceManager recursos) {
        super("penitente", recursos);
        postura("torso", 16, 0, 0);
        postura("cabeza", 6, 0, 6);
        postura("brazoD", -10, 0, 14);
        postura("codoD", -24, 0, 0);
        postura("azote", 14, 0, 0);
        postura("brazoI", -14, 0, -16);
        postura("codoI", -26, 0, 0);
        postura("musloD", -8, 0, 3);
        postura("piernaD", 13, 0, 0);
        postura("pieD", -5, 0, 0);
        postura("musloI", 3, 0, -3);
        postura("piernaI", 8, 0, 0);
        postura("pieI", -11, 0, 0);
        hondo = 1.1F;
        luz = hueso("luz");
        ramales = serie("ramal");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> AZOTE;
            case ATAQUE_DOBLE -> IDA_Y_VUELTA;
            case ATAQUE_IMPARABLE -> REMOLINO;
            case CONJURAR -> PENITENCIA;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Penitente e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.85F, edad, giroCabeza, inclinacion);
        float t = e.tiempoAccion() + edad - e.tickCount;
        // mientras se azota, cada golpe le abre una llaga
        int abiertas = 0;
        if (e.azotandose()) for (int g : Penitente.LATIGAZOS) if (t >= g) abiertas++;
        luz.visible = e.isAlive() && (e.mortificado() || abiertas > 0);
        float k = e.mortificado() ? 1.05F + Mth.sin(edad * 0.35F) * 0.05F : 0.55F + 0.15F * abiertas;
        luz.xScale = luz.yScale = k;
        luz.zScale = 1.04F;
        if (lejos) return;
        Accion a = e.accion();
        // en reposo cuelgan; al golpear, la mano manda y las puntas llegan tarde
        if (a == Accion.NINGUNA || !e.isAlive()) for (int i = 0; i < ramales.length; i++) colgar(ramales[i], 1, edad, i, 0.7F);
        else for (int i = 0; i < ramales.length; i++) ramales[i].zRot += Mth.sin(edad * 1.1F + i * 2) * 0.22F;
    }
}
