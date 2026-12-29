package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Tuerto;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

import static com.nueveabismos.client.ReinaModelo.animar;

/** ALTO: destripa. Encorvado sobre su cinturón, con la romana por delante. Las bolsas que le quedan son las que se ven. */
final class TuertoModelo extends OlvidadoModelo<Tuerto> {
    /** La pesa, de arriba abajo, en 1.05 s (tick 21). */
    private static final AnimationDefinition PESAR = animar(2, false,
            "torso", "0.45 -16 14 0 | 0.95 -22 20 0 | 1.05 30 -10 0 | 1.4 28 -12 0", "cabeza", "0.95 12 -16 0 | 1.05 -22 8 0 | 1.4 -20 10 0",
            "brazoD", "0.45 -84 0 8 | 0.95 -112 0 10 | 1.05 -18 0 -6 | 1.4 -14 0 -6", "codoD", "0.95 -6 0 0 | 1.05 50 0 0 | 1.4 48 0 0",
            "musloD", "0.95 10 0 0 | 1.05 -30 0 0 | 1.4 -28 0 0", "piernaD", "1.05 26 0 0 | 1.4 24 0 0", "musloI", "1.05 18 0 0 | 1.4 16 0 0");
    /** De un lado a otro: 0.85 s (tick 17) y 1.55 s (tick 31). */
    private static final AnimationDefinition BARRER = animar(2.4F, false,
            "torso", "0.4 -4 44 0 | 0.75 -6 58 0 | 0.85 14 -34 0 | 1.1 10 -46 0 | 1.45 4 -58 0 | 1.55 18 36 0 | 1.85 16 42 0",
            "cabeza", "0.75 0 -44 0 | 0.85 -10 26 0 | 1.45 0 44 0 | 1.55 -12 -26 0 | 1.85 -10 -30 0",
            "brazoD", "0.4 -10 0 40 | 0.75 -14 0 54 | 0.85 -20 0 -26 | 1.45 -26 0 -40 | 1.55 -20 0 40 | 1.85 -16 0 44", "codoD", "0.75 30 0 0 | 0.85 48 0 0 | 1.45 40 0 0 | 1.55 50 0 0 | 1.85 46 0 0",
            "brazoI", "0.75 20 0 -10 | 0.85 10 0 -44 | 1.55 24 0 -20 | 1.85 20 0 -20", "musloI", "0.85 -22 0 0 | 1.1 -12 0 0", "musloD", "1.55 -22 0 0 | 1.85 -18 0 0");
    /** El gancho sale en 1.3 s (tick 26). */
    private static final AnimationDefinition LANZAR = animar(2.3F, false,
            "torso", "0.5 -10 36 0 | 1.2 -16 48 0 | 1.3 26 -22 0 | 1.7 20 -16 0", "cabeza", "1.2 8 -38 0 | 1.3 -18 18 0 | 1.7 -14 12 0",
            "brazoD", "0.5 -60 0 34 | 0.8 -74 0 50 | 1.2 -84 0 46 | 1.3 -42 0 -12 | 1.7 -34 0 -8", "codoD", "1.2 -10 0 0 | 1.3 62 0 0 | 1.7 56 0 0",
            "musloD", "1.2 12 0 0 | 1.3 -28 0 0 | 1.7 -24 0 0", "piernaD", "1.3 22 0 0 | 1.7 20 0 0");
    /** A la redonda, y al suelo en 1.6 s (tick 32). */
    private static final AnimationDefinition REVOLVERSE = animar(2.8F, false,
            "torso", "0.4 -8 60 0 | 0.9 -12 -40 0 | 1.45 -24 20 0 | 1.6 40 0 0 | 2.1 36 0 0", "cabeza", "0.4 0 50 0 | 0.9 0 -50 0 | 1.45 14 0 0 | 1.6 -24 0 0 | 2.1 -20 0 0",
            "brazoD", "0.4 -20 0 60 | 0.9 -60 0 -30 | 1.45 -118 0 -8 | 1.6 -10 0 -8 | 2.1 -6 0 -8", "codoD", "1.45 0 0 0 | 1.6 46 0 0 | 2.1 44 0 0",
            "brazoI", "0.9 -30 0 -40 | 1.45 -96 0 10 | 1.6 0 0 10 | 2.1 0 0 8", "musloD", "1.6 -32 0 0 | 2.1 -30 0 0", "piernaD", "1.6 46 0 0 | 2.1 42 0 0", "musloI", "1.6 -32 0 0 | 2.1 -30 0 0", "piernaI", "1.6 46 0 0 | 2.1 42 0 0");
    /** Lee en voz alta y da una palmada en el libro. */
    private static final AnimationDefinition LEER = animar(1.6F, false,
            "torso", "0.3 6 -14 0 | 1.1 8 -14 0 | 1.3 -10 0 0", "cabeza", "0.3 18 26 0 | 0.6 22 32 0 | 0.9 20 22 0 | 1.1 22 28 0 | 1.3 -16 0 0",
            "brazoI", "0.3 -26 0 -14 | 1.1 -28 0 -14 | 1.3 -60 0 -6", "brazoD", "0.3 10 0 20 | 1.1 10 0 24 | 1.3 -60 0 40");
    /** La mano, al parche. */
    private static final AnimationDefinition PARCHE = animar(1.5F, false,
            "torso", "0.4 14 0 0 | 1 14 0 0", "cabeza", "0.35 24 14 0 | 0.6 26 -14 0 | 0.75 26 14 0 | 1 10 0 0",
            "brazoI", "0.35 -72 0 34 | 0.75 -76 0 20 | 1 -72 0 34", "codoI", "0.35 -52 0 0 | 1 -52 0 0", "brazoD", "0.4 16 0 18 | 1 16 0 18");
    private static final AnimationDefinition CAMBIAR = animar(2.3F, false,
            "torso", "0.5 30 0 0 | 1.15 36 0 0 | 1.3 -24 0 0 | 1.9 -18 0 0", "cabeza", "0.5 26 0 0 | 1.15 30 0 0 | 1.3 -24 0 0 | 1.9 -18 0 0",
            "brazoD", "0.5 -10 0 -20 | 1.15 0 0 -30 | 1.3 -70 0 70 | 1.9 -66 0 64", "brazoI", "0.5 -10 0 20 | 1.15 0 0 30 | 1.3 -60 0 -70 | 1.9 -56 0 -64",
            "codoD", "1.3 40 0 0 | 1.9 36 0 0", "codoI", "1.3 50 0 0 | 1.9 46 0 0");

    private final ModelPart pesa, parcheD, parcheI, libro;
    private final ModelPart[] bolsas, almas;

    TuertoModelo(ResourceManager recursos) {
        super("tuerto", recursos);
        postura("torso", 13, 0, 0);
        postura("cabeza", -9, 0, 3);
        postura("brazoD", -26, 0, 12);
        postura("codoD", -52, 0, 0);
        postura("romana", -104, 0, 0);
        postura("brazoI", -30, 0, -14);
        postura("codoI", -58, 0, 0);
        postura("musloD", -5, 0, 5);
        postura("piernaD", 9, 0, -3);
        postura("pieD", -4, 0, 0);
        postura("musloI", 2, 0, -5);
        postura("piernaI", 6, 0, 3);
        postura("pieI", -8, 0, 0);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, i <= 3 ? -7 : 9, 0, 0);
        postura("faldon7", 0, 0, 8);
        postura("faldon8", 0, 0, -8);
        hondo = 1.4F;
        pesa = hueso("pesa");
        parcheD = hueso("parcheD");
        parcheI = hueso("parcheI");
        libro = hueso("libro");
        bolsas = serie("bolsa");
        almas = serie("alma");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> PESAR;
            case ATAQUE_DOBLE -> BARRER;
            case ATAQUE_LARGO -> LANZAR;
            case ATAQUE_IMPARABLE -> REVOLVERSE;
            case CONJURAR -> LEER;
            case ESCRIBIR -> PARCHE;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Tuerto e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.85F, edad, giroCabeza * 0.7F, inclinacion * 0.5F);
        parcheI.visible = e.parcheIzquierdo();
        parcheD.visible = !parcheI.visible;
        for (int i = 0; i < bolsas.length; i++) bolsas[i].visible = i < e.bolsas();
        // la pesa siempre cuelga a plomo
        orientar(pesa, new Quaternionf().rotationXYZ(Mth.sin(edad * 0.09F) * 0.12F, 0, Mth.sin(edad * 0.07F) * 0.1F));
        if (e.accion() == Accion.CONJURAR) libro.xRot -= 0.3F;
        if (lejos) return;
        for (int i = 0; i < almas.length; i++) {
            almas[i].xRot += Mth.sin(edad * 0.1F + i * 1.9F) * 0.1F + fuerzaPaso * 0.2F * Mth.sin(paso + i);
            almas[i].y += Mth.sin(edad * 0.06F + i * 2.1F) * 0.12F;
        }
        for (int i = 0; i < bolsas.length; i++) bolsas[i].xRot += fuerzaPaso * 0.25F * Mth.sin(paso * 0.8F + i * 2);
    }
}
