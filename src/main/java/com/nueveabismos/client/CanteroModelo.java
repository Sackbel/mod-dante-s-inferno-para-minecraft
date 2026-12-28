package com.nueveabismos.client;

import com.nueveabismos.entidad.Cantero;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Carga a la espalda un cuévano de lápidas rotas, y las lanza con un brazo que ya es de piedra. */
final class CanteroModelo extends OlvidadoModelo<Cantero> {
    // Echa mano al cuévano, saca la piedra en 0.5 s y la suelta en 1.1 s (tick 22)
    private static final AnimationDefinition LANZAR = AnimationDefinition.Builder.withLength(2)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.3F, 12, 16, 0), giro(0.5F, 4, 26, 4), giro(0.8F, -22, 44, 4), giro(1, -26, 48, 4), giro(1.1F, 20, -22, -4),
                    giro(1.25F, 34, -36, -6), giro(1.5F, 28, -28, -4), giro(2, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.3F, 0, 14, 0), giro(0.8F, 14, -34, 0), giro(1, 16, -38, 0), giro(1.1F, -12, 14, 0), giro(1.5F, -16, 18, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.25F, -135, 0, 6), giro(0.45F, -160, 0, 0), giro(0.7F, -110, 0, 46), giro(1, -122, 0, 56), giro(1.1F, -78, 0, 0),
                    giro(1.25F, -14, 0, -26), giro(1.5F, -8, 0, -22), giro(2, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.25F, -70, 0, 0), giro(0.45F, -84, 0, 0), giro(0.7F, -44, 0, 0), giro(1, -52, 0, 0), giro(1.1F, 20, 0, 0), giro(1.5F, 24, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, -46, 0, -18), giro(1, -58, 0, -22), giro(1.1F, 10, 0, -26), giro(1.35F, 40, 0, -30), giro(2, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.8F, 16, 0, 0), giro(1, 18, 0, 0), giro(1.15F, 24, 0, 0), giro(1.5F, 20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(1, 8, 0, 0), giro(1.15F, 26, 0, 0), giro(1.5F, 20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.8F, -30, 0, 0), giro(1, -36, 0, 0), giro(1.1F, -26, 0, 0), giro(1.5F, -24, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.8F, 34, 0, 0), giro(1, 28, 0, 0), giro(1.1F, 16, 0, 0), giro(2, 0, 0, 0)))
            .build();

    // Empujón con los dos brazos en 0.8 s (tick 16)
    private static final AnimationDefinition APARTAR = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -20, 12, 0), giro(0.7F, -26, 14, 0), giro(0.8F, 24, -8, 0), giro(1.05F, 22, -6, 0), giro(1.6F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.7F, 16, -8, 0), giro(0.8F, -18, 4, 0), giro(1.6F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.7F, 34, 0, 16), giro(0.8F, -74, 0, -14), giro(1.05F, -70, 0, -12), giro(1.6F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, 30, 0, -16), giro(0.8F, -74, 0, 14), giro(1.05F, -70, 0, 12), giro(1.6F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -66, 0, 0), giro(0.8F, 24, 0, 0), giro(1.05F, 20, 0, 0), giro(1.6F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.7F, -60, 0, 0), giro(0.8F, 30, 0, 0), giro(1.05F, 26, 0, 0), giro(1.6F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.7F, 6, 0, 0), giro(0.8F, -22, 0, 0), giro(1.05F, -20, 0, 0), giro(1.6F, 0, 0, 0)))
            .build();

    private final ModelPart piedra, cesta;

    CanteroModelo(ResourceManager recursos) {
        super("cantero", recursos);
        postura("torso", 19, -4, 0);
        postura("cabeza", -12, 4, 0);
        postura("brazoD", -28, 0, 14);
        postura("codoD", -34, 0, 0);
        postura("brazoI", -26, 0, -10);
        postura("codoI", -42, 0, 0);
        postura("musloD", 7, 0, 3);
        postura("piernaD", 12, 0, 0);
        postura("pieD", -19, 0, 0);
        postura("musloI", -13, 0, -3);
        postura("piernaI", 20, 0, 0);
        postura("pieI", -7, 0, 0);
        piedra = hueso("piedra");
        cesta = hueso("cesta");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) { return a == Accion.ATAQUE_LARGO ? LANZAR : a == Accion.ATAQUE ? APARTAR : super.gesto(a); }

    @Override
    public void setupAnim(Cantero e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso, edad, giroCabeza, inclinacion);
        int t = e.tiempoAccion();
        piedra.visible = e.isAlive() && e.postura() == Accion.ATAQUE_LARGO && t >= 8 && t < Cantero.SUELTA;
        // las lápidas pesan: el cuévano se balancea al andar
        cesta.zRot += Mth.sin(paso * 1.5F) * 0.07F * Math.min(1, fuerzaPaso * 2);
        if (!lejos) cesta.xRot += atras * 0.12F;
    }
}
