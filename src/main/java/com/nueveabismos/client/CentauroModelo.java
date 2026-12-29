package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Centauro;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Jinete y montura en una pieza: las manos usan los huesos de las piernas de los demás, y las patas de atrás se mueven aquí. */
final class CentauroModelo extends OlvidadoModelo<Centauro> {
    /** Recoge la lanza y la clava en 1 s (tick 20). */
    private static final AnimationDefinition LANZADA = animar(1.9F, false,
            "torso", "0.4 -8 30 0 | 0.87 -10 42 0 | 1 22 -24 0 | 1.35 20 -26 0", "cabeza", "0.87 6 -34 0 | 1 -14 20 0 | 1.35 -12 22 0",
            "brazoD", "0.4 40 0 24 | 0.87 56 0 30 | 1 -58 0 4 | 1.35 -52 0 4", "codoD", "0.4 -30 0 0 | 0.87 -44 0 0 | 1 44 0 0 | 1.35 40 0 0", "lanza", "0.4 66 0 0 | 0.87 66 0 0 | 1 52 0 0 | 1.35 50 0 0",
            "brazoI", "0.87 -20 0 0 | 1 24 0 -20 | 1.35 20 0 -18", "cadera", "0.87 -5 0 0 | 1 6 0 0 | 1.35 5 0 0",
            "musloD", "0.87 12 0 0 | 1 -30 0 0 | 1.35 -28 0 0", "piernaD", "1 20 0 0 | 1.35 18 0 0", "ancaD", "0.87 6 0 0 | 1 12 0 0 | 1.35 12 0 0", "ancaI", "0.87 6 0 0 | 1 16 0 0 | 1.35 16 0 0");
    /** Se levanta sobre las patas y cae con las manos en 1.4 s (tick 28). */
    private static final AnimationDefinition ENCABRITADO = animar(2.5F, false,
            "cadera", "0.25 6 0 0 | 0.7 -38 0 0 | 1.26 -46 0 0 | 1.4 9 0 0 | 1.8 7 0 0", "torso", "0.25 6 0 0 | 0.7 26 0 0 | 1.26 20 0 0 | 1.4 24 0 0 | 1.8 20 0 0", "cabeza", "0.7 12 0 0 | 1.26 26 0 0 | 1.4 -18 0 0 | 1.8 -14 0 0",
            "musloD", "0.25 8 0 0 | 0.7 -44 0 0 | 0.95 -20 0 0 | 1.26 -70 0 0 | 1.4 -14 0 0 | 1.8 -14 0 0", "piernaD", "0.7 100 0 0 | 0.95 60 0 0 | 1.26 70 0 0 | 1.4 10 0 0 | 1.8 10 0 0", "musloI", "0.25 8 0 0 | 0.7 -20 0 0 | 0.95 -50 0 0 | 1.26 -56 0 0 | 1.4 -4 0 0", "piernaI", "0.7 70 0 0 | 0.95 100 0 0 | 1.26 60 0 0 | 1.4 6 0 0",
            "ancaD", "0.25 -6 0 0 | 0.7 26 0 0 | 1.26 30 0 0 | 1.4 -8 0 0", "ancaI", "0.25 -6 0 0 | 0.7 18 0 0 | 1.26 20 0 0 | 1.4 -4 0 0", "corvaD", "0.7 10 0 0 | 1.26 14 0 0 | 1.4 0 0 0", "corvaI", "0.7 18 0 0 | 1.26 24 0 0 | 1.4 0 0 0",
            "brazoD", "0.7 -110 0 30 | 1.26 -130 0 36 | 1.4 -20 0 20 | 1.8 -16 0 18", "brazoI", "0.7 -50 0 -40 | 1.26 -60 0 -46 | 1.4 0 0 -20");
    /** Escarba tres veces, baja la lanza y arranca en 1.4 s (tick 28); el galope se hace aparte. */
    private static final AnimationDefinition CARGA = animar(3.1F, false,
            "torso", "0.4 -6 0 0 | 1 14 -10 0 | 1.4 30 -14 0 | 3.1 30 -14 0", "cabeza", "0.4 8 0 0 | 1 -8 10 0 | 1.4 -22 14 0 | 3.1 -22 14 0",
            "brazoD", "0.4 -30 0 20 | 1 10 0 18 | 1.4 20 0 14 | 3.1 20 0 14", "codoD", "1 -6 0 0 | 1.4 -4 0 0 | 3.1 -4 0 0", "lanza", "0.4 0 0 0 | 1 34 0 0 | 1.4 34 0 0 | 3.1 34 0 0",
            "brazoI", "1 -10 0 6 | 1.4 -14 0 10 | 3.1 -14 0 10", "cadera", "0.4 -4 0 0 | 1 5 0 0 | 1.25 -9 0 0 | 1.4 0 0 0 | 3.1 0 0 0",
            "musloD", "0.15 -46 0 0 | 0.35 16 0 0 | 0.5 -46 0 0 | 0.7 16 0 0 | 0.85 -46 0 0 | 1.05 16 0 0 | 1.25 -30 0 0 | 1.4 0 0 0", "piernaD", "0.15 70 0 0 | 0.35 4 0 0 | 0.5 70 0 0 | 0.7 4 0 0 | 0.85 70 0 0 | 1.05 4 0 0 | 1.25 60 0 0 | 1.4 0 0 0",
            "ancaD", "1.05 -10 0 0 | 1.25 14 0 0 | 1.4 0 0 0", "ancaI", "1.05 -14 0 0 | 1.25 14 0 0 | 1.4 0 0 0");
    /** Sale del suelo encabritado. */
    private static final AnimationDefinition SURGIR = animar(1.2F, false,
            "cadera", "0 -34 0 0 | 0.5 -40 0 0 | 0.8 8 0 0 | 1 3 0 0", "torso", "0 30 0 0 | 0.5 10 0 0 | 0.8 24 0 0", "cabeza", "0 20 0 0 | 0.5 -26 0 0 | 0.8 10 0 0", "brazoD", "0 -40 0 20 | 0.5 -120 0 34 | 0.9 -20 0 10", "brazoI", "0 -40 0 -10 | 0.5 -50 0 -40",
            "musloD", "0 -40 0 0 | 0.5 -60 0 0 | 0.8 -10 0 0", "piernaD", "0 90 0 0 | 0.5 80 0 0 | 0.8 10 0 0", "musloI", "0 -20 0 0 | 0.5 -44 0 0 | 0.8 -4 0 0", "piernaI", "0 70 0 0 | 0.5 96 0 0 | 0.8 6 0 0", "ancaD", "0 24 0 0 | 0.5 26 0 0 | 0.8 -6 0 0", "ancaI", "0 16 0 0 | 0.5 18 0 0 | 0.8 -4 0 0");
    /** Se le doblan las manos y queda de rodillas. */
    private static final AnimationDefinition ATURDIDO = animar(1.6F, true,
            "cadera", "0 20 0 0 | 0.8 22 0 0 | 1.6 20 0 0", "torso", "0 24 -6 0 | 0.8 30 6 0 | 1.6 24 -6 0", "cabeza", "0 24 0 -10 | 0.8 28 0 10 | 1.6 24 0 -10", "brazoD", "0 -10 0 6 | 0.8 -4 0 10 | 1.6 -10 0 6", "brazoI", "0 -4 0 -10 | 0.8 -10 0 -6 | 1.6 -4 0 -10", "lanza", "0 40 0 0 | 1.6 40 0 0",
            "musloD", "0 -62 0 4 | 1.6 -62 0 4", "piernaD", "0 124 0 0 | 1.6 124 0 0", "musloI", "0 -48 0 -4 | 1.6 -48 0 -4", "piernaI", "0 116 0 0 | 1.6 116 0 0", "ancaD", "0 -22 0 0 | 1.6 -22 0 0", "ancaI", "0 -16 0 0 | 1.6 -16 0 0");
    private static final AnimationDefinition TAMBALEO = animar(0.7F, false,
            "cadera", "0.12 -8 0 5 | 0.4 -3 0 -2", "torso", "0.12 -28 16 8 | 0.4 -14 8 4", "cabeza", "0.15 -22 0 14", "brazoD", "0.12 -40 0 50", "brazoI", "0.12 -40 0 -50", "musloD", "0.15 -30 0 8", "piernaD", "0.15 50 0 0", "musloI", "0.15 14 0 -8", "ancaD", "0.15 16 0 6", "ancaI", "0.15 -14 0 -6");
    private static final String TUMBADO_TORSO = "0.2 8 0 -26 | 0.95 10 0 -22", PATAS = " 0.2 -10 0 14 | 0.5 -34 0 10 | 0.75 -6 0 12 | 0.95 -30 0 8";
    /** Se le va el cuerpo de lado y patalea hasta ponerse en pie. */
    private static final AnimationDefinition DERRIBADO = animar(1.4F, false,
            "root", "0.12 0 0 50 | 0.2 0 0 88 | 0.95 0 0 86", "torso", TUMBADO_TORSO, "cabeza", "0.2 -10 0 -16 | 0.95 10 0 -20", "brazoD", "0.2 -90 0 60 | 0.95 -40 0 40", "brazoI", "0.2 -60 0 -70 | 0.95 -40 0 -50",
            "musloD", PATAS, "piernaD", "0.2 30 0 0 | 0.5 70 0 0 | 0.95 50 0 0", "musloI", "0.2 -30 0 0 | 0.5 -4 0 0 | 0.75 -34 0 0 | 0.95 -10 0 0", "piernaI", "0.2 60 0 0 | 0.5 24 0 0 | 0.95 40 0 0",
            "ancaD", "0.2 20 0 14 | 0.5 -10 0 10 | 0.95 16 0 8", "ancaI", "0.2 -10 0 0 | 0.5 20 0 0 | 0.95 -4 0 0");
    /** Se encabrita una última vez y se desploma de costado. */
    private static final AnimationDefinition MUERTE = animar(1.6F, false,
            "root", "0.4 0 0 6 | 0.62 0 0 60 | 0.72 0 0 88 | 0.8 0 0 84 | 0.88 0 0 88 | 1.6 0 0 88", "cadera", "0.3 -26 0 0 | 0.5 -20 0 0 | 0.72 0 0 0", "torso", "0.3 -10 14 0 | 0.72 10 0 -30 | 0.88 6 0 -18 | 1.6 6 0 -18", "cabeza", "0.3 -30 0 12 | 0.72 0 0 20 | 0.9 6 0 -24 | 1.6 6 0 -24",
            "brazoD", "0.3 -100 0 50 | 0.72 -70 0 70 | 0.9 -30 0 30 | 1.6 -30 0 30", "brazoI", "0.3 -60 0 -60 | 0.72 -80 0 -60 | 0.95 -20 0 -30 | 1.6 -20 0 -30",
            "musloD", "0.3 -40 0 0 | 0.72 -20 0 12 | 1.6 -14 0 8", "piernaD", "0.3 80 0 0 | 0.72 40 0 0 | 1.6 34 0 0", "musloI", "0.3 -24 0 0 | 0.72 -40 0 0 | 1.6 -28 0 0", "piernaI", "0.3 60 0 0 | 0.72 60 0 0 | 1.6 52 0 0",
            "ancaD", "0.3 14 0 0 | 0.72 20 0 12 | 1.6 14 0 8", "ancaI", "0.3 10 0 0 | 0.72 -10 0 0 | 1.6 -4 0 0");
    private static final AnimationDefinition TENDIDO = animar(0.5F, false,
            "root", "0 0 0 88 | 0.5 0 0 88", "torso", "0 10 0 -24 | 0.5 6 0 -18", "cabeza", "0 -10 0 -10 | 0.5 6 0 -24", "brazoD", "0 -60 0 50 | 0.5 -30 0 30", "brazoI", "0 -50 0 -60 | 0.5 -20 0 -30",
            "musloD", "0 -30 0 10 | 0.5 -14 0 8", "piernaD", "0 60 0 0 | 0.5 34 0 0", "musloI", "0 -34 0 0 | 0.5 -28 0 0", "piernaI", "0 56 0 0 | 0.5 52 0 0", "ancaD", "0 18 0 8 | 0.5 14 0 8", "ancaI", "0 -4 0 0 | 0.5 -4 0 0");

    private static final float[][] CASCOS = {{0, 1.2F, 2}, {0, 1.2F, -2}}, COSTADO = {{5.6F, 0, 0}, {-5.6F, 0, 0}, {5.6F, -3, 0}, {-5.6F, -3, 0}};

    private final ModelPart cadera, ancaD, ancaI, corvaD, corvaI, musloD, musloI, piernaD, piernaI, cola, flamula;
    private final ModelPart[] crines, apoyos, costado;
    /** Del fotograma en curso, para {@link #terminar}. */
    private float zancada, fuerza, corre;

    CentauroModelo(ResourceManager recursos) {
        super("centauro", recursos);
        postura("torso", 4, 0, 0);
        postura("cabeza", 2, 0, 0);
        postura("brazoD", 2, 0, 14);
        postura("codoD", -62, 0, 0);
        postura("lanza", -4, 0, 0);
        postura("brazoI", -20, 0, -14);
        postura("codoI", -60, 0, 0);
        postura("musloD", -3, 0, 1);
        postura("piernaD", 4, 0, 0);
        postura("pieD", 0, 0, 0);
        postura("musloI", 2, 0, -1);
        postura("piernaI", 0, 0, 0);
        postura("pieI", 0, 0, 0);
        postura("ancaD", -4, 0, 1);
        postura("corvaD", 6, 0, 0);
        postura("ancaI", 4, 0, -1);
        postura("corvaI", 0, 0, 0);
        postura("cola", 16, 0, 0);
        hondo = 1.4F;
        cadera = hueso("cadera");
        ancaD = hueso("ancaD");
        ancaI = hueso("ancaI");
        corvaD = hueso("corvaD");
        corvaI = hueso("corvaI");
        musloD = hueso("musloD");
        musloI = hueso("musloI");
        piernaD = hueso("piernaD");
        piernaI = hueso("piernaI");
        cola = hueso("cola");
        flamula = hueso("flamula");
        crines = serie("crin");
        // de rodillas descansa en las cañas
        apoyos = new ModelPart[] {hueso("pieD"), hueso("pieI"), hueso("cascoD"), hueso("cascoI"), piernaD, piernaI};
        costado = new ModelPart[] {cadera, ancaD, ancaI};
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> LANZADA;
            case ATAQUE_IMPARABLE -> ENCABRITADO;
            case CARGA -> CARGA;
            case SURGIR -> SURGIR;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case TAMBALEO -> TAMBALEO;
            case DERRIBADO, LANZADO -> DERRIBADO;
            default -> super.gesto(a);
        };
    }

    @Override protected AnimationDefinition caida(boolean tumbado) { return tumbado ? TENDIDO : MUERTE; }

    @Override
    public void setupAnim(Centauro e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        float t = e.tiempoAccion() + edad - e.tickCount;
        corre = e.isAlive() && e.corriendo() ? Mth.clamp((t - Centauro.ARRANQUE) / 4, 0, 1) : 0;
        fuerzaPaso *= 1 - corre;
        zancada = (paso + desfase(e)) * 0.075F * Mth.TWO_PI;
        fuerza = Math.min(fuerzaPaso * 2.5F, 1);
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
    }

    @Override
    void terminar(float edad, boolean tumbado, boolean enElAire) {
        if (corre > 0) {
            // al galope van a pares: las manos se recogen mientras las patas empujan
            float k = edad * 0.62F, m = Mth.sin(k), p = Mth.sin(k - 0.5F), a = Mth.sin(k + 2.6F), b = Mth.sin(k + 2.1F);
            musloD.xRot += m * 0.85F * corre;
            musloI.xRot += p * 0.85F * corre;
            piernaD.xRot += Math.max(0, Mth.cos(k + 2.6F)) * 1.3F * corre;
            piernaI.xRot += Math.max(0, Mth.cos(k + 2.1F)) * 1.3F * corre;
            ancaD.xRot += a * 0.75F * corre;
            ancaI.xRot += b * 0.75F * corre;
            corvaD.xRot -= Math.max(0, Mth.cos(k + 5.2F)) * 0.9F * corre;
            corvaI.xRot -= Math.max(0, Mth.cos(k + 4.7F)) * 0.9F * corre;
            cadera.xRot += Mth.sin(k + 0.6F) * 0.12F * corre;
        } else if (fuerza > 0.01F && !tumbado) {
            // al trote, cada pata acompaña a la mano del otro lado
            float s = Mth.cos(zancada);
            ancaD.xRot += s * 0.45F * fuerza;
            ancaI.xRot -= s * 0.45F * fuerza;
            corvaD.xRot -= Math.max(0, -Mth.sin(zancada)) * 0.6F * fuerza;
            corvaI.xRot -= Math.max(0, Mth.sin(zancada)) * 0.6F * fuerza;
        }
        if (tumbado) apoyar(root(), costado, COSTADO);
        else if (corre == 0) apoyar(cadera, apoyos, CASCOS);
        else cadera.y -= 1.5F * corre + Mth.sin(edad * 0.62F + 1.2F) * 1.6F * corre;
        if (lejos) return;
        moverFaldones(edad);
        cola.xRot += Math.max(0, atras) * 0.9F + corre * 0.8F;
        cola.zRot += lado * 0.6F + Mth.sin(edad * 0.09F) * 0.12F;
        flamula.yRot += Mth.sin(edad * 0.3F) * 0.2F;
        for (int i = 0; i < 3; i++) colgar(hueso(CAPAS[i]), 1, edad, i, 1);
        for (int i = 0; i < crines.length; i++) colgar(crines[i], 1, edad, i, 0.8F);
    }

    private static final String[] CAPAS = {"capa0", "capa1", "capa2"};
}
