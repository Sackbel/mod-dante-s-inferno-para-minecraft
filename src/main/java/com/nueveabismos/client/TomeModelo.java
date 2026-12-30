package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tome;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Pelea como el del yelmo, con un escudo de los dos bandos. Al final se le caen el escudo y las ganas. */
final class TomeModelo extends YelmoModelo<Tome> {
    /** Sentado, con los brazos en las rodillas y la cabeza baja. */
    private static final AnimationDefinition SENTADO = animar(4, true,
            "torso", "0 16 0 0 | 2 19 0 0 | 4 16 0 0", "cabeza", "0 10 0 0 | 1 12 4 3 | 2 10 0 0 | 3 12 -4 -3 | 4 10 0 0",
            "brazoD", "0 -6 0 6 | 4 -6 0 6", "codoD", "0 34 0 0 | 4 34 0 0", "espada", "0 90 0 0 | 4 90 0 0", "brazoI", "0 6 0 -8 | 4 6 0 -8", "codoI", "0 30 0 0 | 4 30 0 0", "escudo", "0 70 0 0 | 4 70 0 0",
            "musloD", "0 -92 0 8 | 4 -92 0 8", "piernaD", "0 82 0 0 | 4 82 0 0", "pieD", "0 12 0 0 | 4 12 0 0", "musloI", "0 -76 0 -8 | 4 -76 0 -8", "piernaI", "0 74 0 0 | 4 74 0 0", "pieI", "0 10 0 0 | 4 10 0 0");
    /** En pie, con la punta de la espada en el suelo y el escudo caído. */
    private static final AnimationDefinition HABLA = animar(4, true,
            "torso", "0 3 0 0 | 2 5 0 0 | 4 3 0 0", "cabeza", "0 2 -4 0 | 2 4 4 0 | 4 2 -4 0",
            "brazoD", "0 26 0 10 | 2 28 0 11 | 4 26 0 10", "codoD", "0 44 0 0 | 4 44 0 0", "espada", "0 110 0 0 | 4 110 0 0", "brazoI", "0 34 0 -10 | 2 36 0 -11 | 4 34 0 -10", "codoI", "0 50 0 0 | 4 50 0 0", "escudo", "0 80 0 0 | 4 80 0 0");
    /** Las dos manos a la cabeza, y arriba: en 1.3 s (tick 26) ya no lo lleva. */
    private static final AnimationDefinition DESCUBRIRSE = animar(2.8F, false,
            "torso", "0.5 6 0 0 | 1.1 10 0 0 | 1.4 -8 0 0 | 2.3 -2 0 0", "cabeza", "0.5 14 0 0 | 1.1 18 0 0 | 1.4 -8 8 0 | 2.3 2 0 0",
            "brazoI", "0.5 -84 0 26 | 1.1 -92 0 28 | 1.3 -118 0 20 | 1.7 -40 0 -26 | 2.3 -10 0 -10", "codoI", "0.5 -48 0 0 | 1.1 -54 0 0 | 1.3 -30 0 0 | 1.7 40 0 0 | 2.3 10 0 0",
            "brazoD", "0.5 20 0 10 | 1.7 24 0 14 | 2.3 10 0 6", "codoD", "0.5 40 0 0 | 2.3 20 0 0", "espada", "0.5 70 0 0 | 2.3 40 0 0");
    /** De rodillas, apoyado en la espada. */
    private static final AnimationDefinition AGOTADO = animar(2.4F, true,
            "torso", "0 30 0 0 | 1.2 38 0 0 | 2.4 30 0 0", "cabeza", "0 24 0 4 | 1.2 30 0 -4 | 2.4 24 0 4",
            "brazoD", "0 -26 0 0 | 1.2 -32 0 0 | 2.4 -26 0 0", "codoD", "0 10 0 0 | 2.4 10 0 0", "espada", "0 120 0 0 | 2.4 120 0 0", "brazoI", "0 30 0 -8 | 1.2 26 0 -10 | 2.4 30 0 -8", "codoI", "0 50 0 0 | 2.4 50 0 0",
            "musloD", "0 -26 0 6 | 2.4 -26 0 6", "piernaD", "0 98 0 0 | 2.4 98 0 0", "pieD", "0 30 0 0 | 2.4 30 0 0", "musloI", "0 -72 0 -6 | 2.4 -72 0 -6", "piernaI", "0 74 0 0 | 2.4 74 0 0");
    /** Da puñetazos a quien lo abraza, cada vez con menos fuerza: solo en la escena. */
    private static final AnimationDefinition FORCEJEO = animar(1.4F, true,
            "torso", "0 4 -10 3 | 0.7 8 10 -3 | 1.4 4 -10 3", "cabeza", "0 10 -14 0 | 0.7 16 14 0 | 1.4 10 -14 0",
            "brazoD", "0 -50 0 40 | 0.5 -72 0 50 | 0.7 -10 0 6 | 1.4 -50 0 40", "codoD", "0 -30 0 0 | 0.7 10 0 0 | 1.4 -30 0 0",
            "brazoI", "0 -4 0 -6 | 0.7 -46 0 -40 | 1.2 -70 0 -50 | 1.4 -4 0 -6", "codoI", "0 10 0 0 | 0.7 -30 0 0 | 1.4 10 0 0");
    /** Los brazos caídos, y la frente en el hombro de alguien. */
    private static final AnimationDefinition QUIETO = animar(4, true,
            "torso", "0 9 0 0 | 2 11 0 0 | 4 9 0 0", "cabeza", "0 22 6 8 | 2 25 6 9 | 4 22 6 8", "brazoD", "0 34 0 8 | 4 34 0 8", "codoD", "0 54 0 0 | 4 54 0 0", "brazoI", "0 34 0 -10 | 4 34 0 -10", "codoI", "0 58 0 0 | 4 58 0 0");

    /** Una rodilla en tierra, a la altura de una niña. */
    private static final AnimationDefinition ANTE_ELLA = animar(4, true,
            "torso", "0 8 0 0 | 2 10 0 0 | 4 8 0 0", "cabeza", "0 26 0 5 | 2 29 0 7 | 4 26 0 5",
            "brazoD", "0 -6 0 -4 | 2 -8 0 -4 | 4 -6 0 -4", "codoD", "0 24 0 0 | 4 24 0 0", "brazoI", "0 30 0 -8 | 4 30 0 -8", "codoI", "0 46 0 0 | 4 46 0 0",
            "musloD", "0 -10 0 6 | 4 -10 0 6", "piernaD", "0 92 0 0 | 4 92 0 0", "pieD", "0 30 0 0 | 4 30 0 0", "musloI", "0 -76 0 -6 | 4 -76 0 -6", "piernaI", "0 72 0 0 | 4 72 0 0");

    private final ModelPart yelmo, escudo, espada;
    private Tome.Papel papel = Tome.Papel.SENTADO;

    TomeModelo(ResourceManager recursos) {
        super("tome", recursos);
        yelmo = hueso("yelmo");
        escudo = hueso("escudo");
        espada = hueso("espada");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            // solo en las escenas
            case AGARRAR -> switch (papel) { case SENTADO -> SENTADO; case HABLA -> HABLA; case FORCEJEA -> FORCEJEO; case QUIETO -> QUIETO; case ANTE_ELLA -> ANTE_ELLA; };
            case ESCRIBIR -> DESCUBRIRSE;
            case DISPUTAR -> AGOTADO;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Tome e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        papel = e.papel();
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        yelmo.visible = !e.sinYelmo();
        escudo.visible = !e.sinEscudo();
        espada.visible = !e.sinEspada();
    }
}
