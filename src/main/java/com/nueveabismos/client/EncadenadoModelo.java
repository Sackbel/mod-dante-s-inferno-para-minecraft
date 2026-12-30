package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Encadenado;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Los dos comparten esqueleto y no se parecen en nada: uno pega con todo el cuerpo y al otro lo mueve la cadena. */
final class EncadenadoModelo extends OlvidadoModelo<Encadenado> {
    /** De arriba abajo en 1 s (tick 20). */
    private static final AnimationDefinition MAZAZO = animar(2, false,
            "torso", "0.45 -18 30 0 | 0.87 -24 40 0 | 1 34 -24 0 | 1.4 32 -28 0", "cabeza", "0.87 14 -28 0 | 1 -18 14 0 | 1.4 -16 16 0",
            "brazoD", "0.45 -120 0 30 | 0.87 -150 0 36 | 1 -36 0 -16 | 1.4 -26 0 -20", "codoD", "0.87 -56 0 0 | 1 26 0 0 | 1.4 22 0 0", "brazoI", "0.87 26 0 -30 | 1 -30 0 -20",
            "musloD", "0.87 14 0 0 | 1 -28 0 0 | 1.4 -26 0 0", "piernaD", "1 26 0 0 | 1.4 22 0 0", "musloI", "1 18 0 0 | 1.4 18 0 0");
    /** De ida en 0.85 s (tick 17) y de revés en 1.55 s (tick 31). */
    private static final AnimationDefinition DOS = animar(2.6F, false,
            "torso", "0.35 -6 40 0 | 0.72 -8 52 0 | 0.85 20 -34 0 | 1.1 10 -48 0 | 1.42 0 -58 0 | 1.55 22 36 0 | 1.95 20 42 0", "cabeza", "0.72 0 -38 0 | 0.85 -8 20 0 | 1.42 0 40 0 | 1.55 -10 -24 0",
            "brazoD", "0.35 -70 0 60 | 0.72 -80 0 78 | 0.85 -76 0 -18 | 1.42 -80 0 -40 | 1.55 -76 0 50 | 1.95 -56 0 64", "codoD", "0.72 -34 0 0 | 0.85 34 0 0 | 1.42 -50 0 0 | 1.55 30 0 0 | 1.95 26 0 0", "brazoI", "0.72 -20 0 -50 | 0.85 24 0 -50 | 1.55 -30 0 -20",
            "musloD", "0.85 -22 0 0 | 1.55 12 0 0", "musloI", "0.85 14 0 0 | 1.55 -26 0 0 | 1.95 -24 0 0", "piernaI", "1.55 22 0 0 | 1.95 20 0 0");
    /** Corre y cae sobre él en 1.35 s (tick 27). */
    private static final AnimationDefinition SALTO = animar(2.5F, false,
            "torso", "0.5 -20 20 0 | 0.95 10 24 0 | 1.22 -26 20 0 | 1.35 44 -14 0 | 1.9 40 -16 0", "cabeza", "0.5 10 -14 0 | 1.35 -30 8 0 | 1.9 -28 8 0",
            "brazoD", "0.5 -100 0 26 | 1.22 -156 0 22 | 1.35 -46 0 -6 | 1.9 -40 0 -6", "codoD", "1.22 -46 0 0 | 1.35 30 0 0 | 1.9 26 0 0", "brazoI", "0.5 -60 0 -30 | 1.22 -120 0 -20 | 1.35 -40 0 6 | 1.9 -36 0 6",
            "musloD", "0.95 -40 0 0 | 1.15 20 0 0 | 1.35 -48 0 0 | 1.9 -46 0 0", "piernaD", "0.95 40 0 0 | 1.35 50 0 0 | 1.9 48 0 0", "musloI", "0.95 24 0 0 | 1.15 -30 0 0 | 1.35 28 0 0 | 1.9 28 0 0");
    /** Las dos manos en la quijada, y al suelo en 1.9 s (tick 38). */
    private static final AnimationDefinition AQUEL_DIA = animar(3.1F, false,
            "torso", "0.7 -20 0 0 | 1.75 -32 0 0 | 1.9 56 0 0 | 2.5 52 0 0", "cabeza", "0.7 20 0 0 | 1.75 26 0 0 | 1.9 -26 0 0 | 2.5 -20 0 0",
            "brazoD", "0.7 -130 0 -8 | 1.75 -160 0 -12 | 1.9 -44 0 -14 | 2.5 -40 0 -14", "brazoI", "0.7 -130 0 12 | 1.75 -160 0 16 | 1.9 -44 0 18 | 2.5 -40 0 18", "codoD", "1.75 -50 0 0 | 1.9 24 0 0 | 2.5 20 0 0", "codoI", "1.75 -50 0 0 | 1.9 20 0 0 | 2.5 18 0 0",
            "musloD", "1.9 -40 0 6 | 2.5 -38 0 6", "piernaD", "1.9 56 0 0 | 2.5 52 0 0", "musloI", "1.9 -20 0 -6 | 2.5 -18 0 -6", "piernaI", "1.9 52 0 0 | 2.5 48 0 0");
    /** Tira de la cadena con las dos manos, echado hacia atrás. */
    private static final AnimationDefinition TIRAR = animar(1, true,
            "torso", "0 -20 -10 0 | 0.5 -30 -4 0 | 1 -20 -10 0", "cabeza", "0 16 8 0 | 0.5 22 0 0 | 1 16 8 0", "brazoD", "0 -66 0 -16 | 0.5 -46 0 -16 | 1 -66 0 -16", "codoD", "0 -20 0 0 | 0.5 -60 0 0 | 1 -20 0 0",
            "brazoI", "0 -46 0 16 | 0.5 -66 0 16 | 1 -46 0 16", "codoI", "0 -60 0 0 | 0.5 -20 0 0 | 1 -60 0 0", "musloD", "0 -34 0 4 | 1 -34 0 4", "piernaD", "0 40 0 0 | 1 40 0 0", "musloI", "0 14 0 -4 | 1 14 0 -4", "piernaI", "0 20 0 0 | 1 20 0 0");
    /** Al final de la cadena no decide nada. */
    private static final AnimationDefinition VOLAR = animar(0.6F, true,
            "root", "0 -70 0 0 | 0.6 -70 0 0", "torso", "0 -20 -12 6 | 0.3 -10 12 -6 | 0.6 -20 -12 6", "cabeza", "0 -30 20 0 | 0.3 -20 -20 0 | 0.6 -30 20 0", "brazoD", "0 -150 0 40 | 0.3 -120 0 60 | 0.6 -150 0 40", "brazoI", "0 -120 0 -60 | 0.3 -150 0 -40 | 0.6 -120 0 -60",
            "musloD", "0 -20 0 8 | 0.3 20 0 8 | 0.6 -20 0 8", "musloI", "0 20 0 -8 | 0.3 -20 0 -8 | 0.6 20 0 -8", "piernaD", "0 30 0 0 | 0.6 30 0 0", "piernaI", "0 40 0 0 | 0.6 40 0 0");
    /** Boca arriba, donde haya caído. */
    private static final AnimationDefinition YACER = animar(2, true,
            "root", "0 -88 0 0 | 2 -88 0 0", "torso", "0 -15 0 0 | 1 -18 0 0 | 2 -15 0 0", "cabeza", "0 -6 24 0 | 1 -10 18 0 | 2 -6 24 0", "brazoD", "0 0 0 74 | 1 -6 0 70 | 2 0 0 74", "brazoI", "0 0 0 -60 | 1 -4 0 -64 | 2 0 0 -60", "codoD", "0 20 0 0 | 2 20 0 0", "codoI", "0 14 0 0 | 2 14 0 0",
            "musloD", "0 -12 0 8 | 2 -12 0 8", "piernaD", "0 20 0 0 | 2 20 0 0", "musloI", "0 2 0 -10 | 2 2 0 -10");
    /** Corre tirando, con la cadena a un lado. */
    private static final AnimationDefinition CORRER = animar(0.6F, true,
            "torso", "0 24 -8 0 | 0.3 28 8 0 | 0.6 24 -8 0", "cabeza", "0 -22 0 0 | 0.6 -22 0 0", "brazoD", "0 -10 0 70 | 0.3 -18 0 76 | 0.6 -10 0 70", "brazoI", "0 -18 0 -76 | 0.3 -10 0 -70 | 0.6 -18 0 -76", "codoD", "0 40 0 0 | 0.6 40 0 0", "codoI", "0 40 0 0 | 0.6 40 0 0",
            "musloD", "0 -44 0 0 | 0.3 36 0 0 | 0.6 -44 0 0", "piernaD", "0 20 0 0 | 0.15 10 0 0 | 0.45 66 0 0 | 0.6 20 0 0", "musloI", "0 36 0 0 | 0.3 -44 0 0 | 0.6 36 0 0", "piernaI", "0 30 0 0 | 0.15 66 0 0 | 0.45 10 0 0 | 0.6 30 0 0");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 30 -10 0 | 1.15 38 10 0 | 1.3 -26 0 0 | 1.9 -22 0 0", "cabeza", "0.5 26 0 -10 | 1.15 30 0 10 | 1.3 -28 0 0 | 1.9 -24 0 0", "brazoD", "0.5 -60 0 -24 | 1.15 -70 0 -30 | 1.3 -70 0 74 | 1.9 -64 0 70",
            "brazoI", "0.5 -60 0 24 | 1.15 -70 0 30 | 1.3 -70 0 -74 | 1.9 -64 0 -70", "codoD", "1.15 -70 0 0 | 1.3 0 0 0", "codoI", "1.15 -70 0 0 | 1.3 0 0 0");

    private final ModelPart[] suyo, delOtro;
    private final ModelPart marca, cabeza;
    private boolean tendido;

    EncadenadoModelo(ResourceManager recursos) {
        super("encadenado", recursos);
        postura("torso", 8, 0, 0);
        postura("cabeza", -2, 0, 3);
        postura("brazoD", -28, 0, 12);
        postura("codoD", -40, 0, 0);
        postura("quijada", 60, 0, 0);
        postura("cayado", 64, 0, 0);
        postura("brazoI", -14, 0, -12);
        postura("codoI", -34, 0, 0);
        postura("musloD", -10, 0, 4);
        postura("piernaD", 14, 0, 0);
        postura("musloI", 4, 0, -4);
        postura("piernaI", 8, 0, 0);
        suyo = partes("A");
        delOtro = partes("B");
        marca = hueso("marca");
        cabeza = hueso("cabeza");
    }

    /** Lo que lleva cada uno: huesos sin giro propio, acabados en A o en B. */
    private ModelPart[] partes(String de) {
        String[] n = {"talle", "cara", "mangaD", "mangaI", "punoD", "punoI", "palmaD", "palmaI", "canillaD", "canillaI", "telaF0", "telaF1", "telaF2", "telaF3", "telaF4", "telaF5", "telaL0", "telaL1"};
        ModelPart[] l = new ModelPart[n.length];
        for (int i = 0; i < n.length; i++) l[i] = hueso(n[i] + de);
        return l;
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MAZAZO;
            case ATAQUE_DOBLE -> DOS;
            case ATAQUE_LARGO -> SALTO;
            case ATAQUE_IMPARABLE -> AQUEL_DIA;
            case CONJURAR -> TIRAR;
            case AGARRAR -> VOLAR;
            case ESCRIBIR -> YACER;
            case CARGA -> CORRER;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    void terminar(float edad, boolean tumbado, boolean enElAire) { super.terminar(edad, tumbado || tendido, enElAire); }

    @Override
    public void setupAnim(Encadenado e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        tendido = e.isAlive() && (e.accion() == Accion.ESCRIBIR || e.accion() == Accion.AGARRAR);
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        for (ModelPart p : suyo) p.visible = !e.muerto();
        for (ModelPart p : delOtro) p.visible = e.muerto();
        marca.xScale = marca.yScale = 1 + Mth.sin(edad * 0.18F) * 0.14F + (e.fase() > 1 ? 0.35F : 0);
        // al muerto no se le tiene la cabeza
        if (e.muerto() && e.isAlive()) cabeza.zRot -= 0.2F + Mth.sin(edad * 0.07F) * 0.06F;
    }
}
