package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Pretendiente;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. Demasiado alto y demasiado cortés: anda de puntillas, con el estuche por delante y la cabeza ladeada. */
final class PretendienteModelo extends OlvidadoModelo<Pretendiente> {
    /** De revés, con la mano bien abierta: en 1.05 s (tick 21). */
    private static final AnimationDefinition MANOTAZO = AnimationDefinition.Builder.withLength(2)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.45F, -8, 40, 0), giro(0.95F, -10, 50, 0), giro(1.05F, 20, -32, 0), giro(1.3F, 20, -40, 0), giro(2, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.95F, 4, -42, 8), giro(1.05F, -14, 24, -6), giro(1.3F, -14, 30, -6), giro(2, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.45F, -70, 0, 60), giro(0.95F, -84, 0, 78), giro(1.05F, -76, 0, -26), giro(1.3F, -60, 0, -40), giro(2, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.95F, -16, 0, 0), giro(1.05F, 26, 0, 0), giro(1.3F, 20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(0.95F, 30, 0, 0), giro(1.05F, -16, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.95F, -20, 0, -10), giro(1.05F, 24, 0, -34), giro(1.3F, 26, 0, -36), giro(2, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.95F, 10, 0, 0), giro(1.05F, -30, 0, 0), giro(1.3F, -28, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(1.05F, 24, 0, 0), giro(1.3F, 22, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(1.05F, 16, 0, 0), giro(1.3F, 16, 0, 0), giro(2, 0, 0, 0)))
            .build();

    /** De ida en 0.85 s (tick 17) y de vuelta en 1.55 s (tick 31). */
    private static final AnimationDefinition BOFETADAS = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -6, 32, 0), giro(0.75F, -8, 40, 0), giro(0.85F, 14, -30, 0), giro(1.1F, 6, -38, 0), giro(1.45F, 0, -46, 0), giro(1.55F, 18, 32, 0), giro(1.8F, 16, 36, 0), giro(2.4F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.75F, 2, -34, 12), giro(0.85F, -10, 22, -10), giro(1.45F, -2, 38, -14), giro(1.55F, -14, -24, 12), giro(1.8F, -12, -26, 10), giro(2.4F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -72, 0, 48), giro(0.75F, -86, 0, 66), giro(0.85F, -78, 0, -22), giro(1.1F, -50, 0, -26), giro(1.55F, 20, 0, 24), giro(2.4F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.75F, -20, 0, 0), giro(0.85F, 22, 0, 0), giro(1.55F, -20, 0, 0), giro(2.4F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.75F, 16, 0, -16), giro(1.1F, -60, 0, -54), giro(1.45F, -86, 0, -68), giro(1.55F, -78, 0, 22), giro(1.8F, -60, 0, 30), giro(2.4F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.1F, -20, 0, 0), giro(1.45F, -24, 0, 0), giro(1.55F, 22, 0, 0), giro(1.8F, 16, 0, 0), giro(2.4F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.85F, -22, 0, 0), giro(1.2F, -6, 0, 0), giro(1.55F, 14, 0, 0), giro(2.4F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.85F, 12, 0, 0), giro(1.2F, 0, 0, 0), giro(1.55F, -26, 0, 0), giro(1.8F, -24, 0, 0), giro(2.4F, 0, 0, 0)))
            .build();

    /** Se inclina muy cortés y desde ahí salta con los brazos abiertos (ticks 15 a 24). */
    private static final AnimationDefinition REVERENCIA = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.35F, 46, 0, 0), giro(0.68F, 52, 10, 0), giro(0.8F, -16, 0, 0), giro(1.05F, -10, 0, 0), giro(1.2F, 36, 0, 0), giro(1.5F, 34, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.35F, -10, 0, 14), giro(0.68F, -34, 0, 20), giro(0.8F, 10, 0, 0), giro(1.2F, -28, 0, 0), giro(1.5F, -26, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.35F, -60, 0, -30), giro(0.68F, -54, 0, -40), giro(0.8F, -60, 0, 70), giro(1.05F, -84, 0, 84), giro(1.2F, -76, 0, -16), giro(1.5F, -66, 0, -22), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.68F, -50, 0, 0), giro(0.8F, 10, 0, 0), giro(1.2F, -10, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.35F, 20, 0, -60), giro(0.68F, 24, 0, -66), giro(0.8F, -60, 0, -70), giro(1.05F, -84, 0, -84), giro(1.2F, -76, 0, 16), giro(1.5F, -66, 0, 22), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.68F, 10, 0, 0), giro(1.2F, -10, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.35F, -12, 0, 0), giro(0.68F, -30, 0, 0), giro(0.8F, 28, 0, 0), giro(1.2F, -34, 0, 0), giro(1.5F, -32, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.68F, 44, 0, 0), giro(0.8F, 16, 0, 0), giro(1.2F, 34, 0, 0), giro(1.5F, 32, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.68F, 18, 0, 0), giro(0.8F, -36, 0, 0), giro(1.2F, 18, 0, 0), giro(1.5F, 18, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.68F, 30, 0, 0), giro(0.8F, 24, 0, 0), giro(1.2F, 14, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    /** Abre los brazos cuanto dan y da una palmada que se nota en el suelo en 1.7 s (tick 34). */
    private static final AnimationDefinition PALMADA = AnimationDefinition.Builder.withLength(2.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, -14, 0, 0), giro(1.5F, -24, 0, 0), giro(1.7F, 34, 0, 0), giro(2.2F, 32, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.6F, -10, 0, 8), giro(1.5F, -6, 0, -8), giro(1.7F, -26, 0, 0), giro(2.2F, -24, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -86, 0, 62), giro(1.5F, -96, 0, 86), giro(1.7F, -62, 0, -20), giro(2.2F, -58, 0, -18), giro(2.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -86, 0, -62), giro(1.5F, -96, 0, -86), giro(1.7F, -62, 0, 20), giro(2.2F, -58, 0, 18), giro(2.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.5F, 16, 0, 0), giro(1.7F, 12, 0, 0), giro(2.2F, 12, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.5F, 16, 0, 0), giro(1.7F, 12, 0, 0), giro(2.2F, 12, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("otroD", rotar(giro(0, 0, 0, 0), giro(0.6F, -110, 0, 50), giro(1.5F, -124, 0, 70), giro(1.7F, -84, 0, -14), giro(2.2F, -78, 0, -12), giro(2.9F, 0, 0, 0)))
            .addAnimation("otroI", rotar(giro(0, 0, 0, 0), giro(0.6F, -110, 0, -50), giro(1.5F, -124, 0, -70), giro(1.7F, -84, 0, 14), giro(2.2F, -78, 0, 12), giro(2.9F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.6F, -6, 0, 6), giro(1.5F, -10, 0, 8), giro(1.7F, -34, 0, 8), giro(2.2F, -32, 0, 8), giro(2.9F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.6F, -6, 0, -6), giro(1.5F, -10, 0, -8), giro(1.7F, -34, 0, -8), giro(2.2F, -32, 0, -8), giro(2.9F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(1.5F, 14, 0, 0), giro(1.7F, 48, 0, 0), giro(2.2F, 46, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(1.5F, 14, 0, 0), giro(1.7F, 48, 0, 0), giro(2.2F, 46, 0, 0), giro(2.9F, 0, 0, 0)))
            .build();

    /** Rodilla en tierra, el estuche por delante, y con la otra mano recoge cadena. */
    private static final AnimationDefinition PEDIDA = AnimationDefinition.Builder.withLength(6.4F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, 10, 0, 0), giro(0.8F, -4, 0, 0), giro(3, -8, 0, 3), giro(6.2F, -12, 0, -3), giro(6.4F, -12, 0, -3)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.8F, -10, 0, 16), giro(2, -12, 0, -14), giro(3.4F, -12, 0, 16), giro(4.8F, -14, 0, -14), giro(6.4F, -14, 0, 14)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.6F, -60, 0, 20), giro(1, -74, 0, 10), giro(6.4F, -80, 0, 8)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1, -6, 0, 0), giro(6.4F, 4, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(1, -40, 0, -30), giro(2, -64, 0, 10), giro(2.3F, -20, 0, 0), giro(3.2F, -66, 0, 10), giro(3.5F, -22, 0, 0), giro(4.4F, -68, 0, 10), giro(4.7F, -24, 0, 0), giro(5.6F, -70, 0, 10), giro(6.4F, -30, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1, -60, 0, 0), giro(2, -4, 0, 0), giro(2.3F, -60, 0, 0), giro(3.2F, -4, 0, 0), giro(3.5F, -60, 0, 0), giro(4.4F, -4, 0, 0), giro(4.7F, -60, 0, 0), giro(5.6F, -4, 0, 0), giro(6.4F, -50, 0, 0)))
            .addAnimation("otroD", rotar(giro(0, 0, 0, 0), giro(1, -50, 0, 60), giro(6.4F, -60, 0, 70)))
            .addAnimation("otroI", rotar(giro(0, 0, 0, 0), giro(1, -50, 0, -60), giro(6.4F, -60, 0, -70)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.7F, -86, 0, 0), giro(6.4F, -86, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(0.7F, 88, 0, 0), giro(6.4F, 88, 0, 0)))
            .addAnimation("pieD", rotar(giro(0, 0, 0, 0), giro(0.7F, -4, 0, 0), giro(6.4F, -4, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.7F, 8, 0, 0), giro(6.4F, 8, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.7F, 82, 0, 0), giro(6.4F, 82, 0, 0)))
            .addAnimation("pieI", rotar(giro(0, 0, 0, 0), giro(0.7F, 40, 0, 0), giro(6.4F, 40, 0, 0)))
            .build();

    /** Se abraza, se rasga por los costados y saca los otros brazos en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 34, 0, 0), giro(1.15F, 44, 0, 0), giro(1.3F, -22, 0, 0), giro(1.9F, -18, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 20, 0, 10), giro(0.8F, 24, 0, -10), giro(1.15F, 26, 0, 10), giro(1.3F, -26, 0, 0), giro(1.9F, -22, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -50, 0, -30), giro(1.15F, -56, 0, -36), giro(1.3F, -40, 0, 76), giro(1.9F, -40, 0, 70), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -50, 0, 30), giro(1.15F, -56, 0, 36), giro(1.3F, -40, 0, -76), giro(1.9F, -40, 0, -70), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.15F, -60, 0, 0), giro(1.3F, 10, 0, 0), giro(1.9F, 8, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.15F, -60, 0, 0), giro(1.3F, 10, 0, 0), giro(1.9F, 8, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    private final ModelPart cinta, otroD, otroI;
    private final ModelPart[] anillos;

    PretendienteModelo(ResourceManager recursos) {
        super("pretendiente", recursos);
        postura("torso", 8, 0, 0);
        postura("cabeza", 4, 0, 10);
        postura("brazoD", -14, 0, 8);
        postura("codoD", -64, 0, 0);
        postura("brazoI", -26, 0, -6);
        postura("codoI", -58, 0, 0);
        postura("otroD", -30, 0, 34);
        postura("otrocodoD", -70, 0, 0);
        postura("otroI", -30, 0, -34);
        postura("otrocodoI", -70, 0, 0);
        postura("musloD", 2, 0, 2);
        postura("piernaD", 8, 0, 0);
        postura("pieD", -10, 0, 0);
        postura("musloI", -8, 0, -2);
        postura("piernaI", 10, 0, 0);
        postura("pieI", -2, 0, 0);
        hondo = 1.2F;
        cinta = hueso("cinta");
        otroD = hueso("otroD");
        otroI = hueso("otroI");
        anillos = serie("anillo");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MANOTAZO;
            case ATAQUE_DOBLE -> BOFETADAS;
            case ATAQUE_LARGO -> REVERENCIA;
            case ATAQUE_IMPARABLE -> PALMADA;
            case CONJURAR -> PEDIDA;
            case CAMBIAR -> CAMBIAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Pretendiente e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza, inclinacion);
        // los otros dos brazos no se ven hasta que los saca
        boolean saca = e.postura() == Accion.CAMBIAR;
        float k = e.fase() < 2 ? 0 : saca ? Mth.clamp((e.tiempoAccion() + edad - e.tickCount - 22) / 5, 0, 1) : 1;
        otroD.visible = otroI.visible = k > 0;
        otroD.xScale = otroD.yScale = otroD.zScale = otroI.xScale = otroI.yScale = otroI.zScale = Math.max(0.01F, k);
        otroD.zRot += Mth.sin(edad * 0.11F) * 0.09F;
        otroI.zRot -= Mth.sin(edad * 0.11F + 1) * 0.09F;
        // las sortijas que le quedan le dan vueltas alrededor
        int cuantas = !e.isAlive() || e.abierto() ? 0 : e.sortijas();
        for (int i = 0; i < anillos.length; i++) {
            ModelPart a = anillos[i];
            a.visible = i < cuantas;
            if (!a.visible) continue;
            float v = edad * 0.07F + i * Mth.TWO_PI / 3;
            a.yRot += v;
            a.y += Mth.sin(edad * 0.09F + i * 2) * 1.6F;
        }
        if (!lejos) colgar(cinta, 1, edad, 3, 0.9F);
    }
}
