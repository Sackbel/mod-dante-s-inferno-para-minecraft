package com.nueveabismos.client;

import com.nueveabismos.entidad.Lapidario;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Mole encadenada a su lápida, que lleva por delante como un escudo. El giro de la lápida en las animaciones es respecto al
 * torso y no a la mano: así se controla hacia dónde mira aunque el brazo se doble.
 */
final class LapidarioModelo extends EnemigoModelo<Lapidario> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(5).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(2.5F, 3, 0, 0), giro(5, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(2.5F, -2, 4, 0), giro(5, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(2.5F, 0, 0, -4), giro(5, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, 0, 0, 0), giro(2.5F, -3, 0, 0), giro(5, 0, 0, 0)))
            .build();

    private static final AnimationDefinition CAMINAR = AnimationDefinition.Builder.withLength(1.4F).looping()
            .addAnimation("musloI", rotar(giro(0, 24, 0, 0), giro(0.35F, -10, 0, 0), giro(0.7F, -28, 0, 0), giro(1.05F, 0, 0, 0), giro(1.4F, 24, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 12, 0, 0), giro(0.35F, 40, 0, 0), giro(0.7F, 4, 0, 0), giro(1.05F, 4, 0, 0), giro(1.4F, 12, 0, 0)))
            .addAnimation("pieI", rotar(giro(0, 14, 0, 0), giro(0.35F, 0, 0, 0), giro(0.7F, -8, 0, 0), giro(1.05F, 0, 0, 0), giro(1.4F, 14, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, -28, 0, 0), giro(0.35F, 0, 0, 0), giro(0.7F, 24, 0, 0), giro(1.05F, -10, 0, 0), giro(1.4F, -28, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 4, 0, 0), giro(0.35F, 4, 0, 0), giro(0.7F, 12, 0, 0), giro(1.05F, 40, 0, 0), giro(1.4F, 4, 0, 0)))
            .addAnimation("pieD", rotar(giro(0, -8, 0, 0), giro(0.35F, 0, 0, 0), giro(0.7F, 14, 0, 0), giro(1.05F, 0, 0, 0), giro(1.4F, -8, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -20, 0, 0), giro(0.7F, 16, 0, 0), giro(1.4F, -20, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 5, 0, 5), giro(0.7F, 5, 0, -5), giro(1.4F, 5, 0, 5)))
            .addAnimation("lapida", rotar(giro(0, -5, 0, -4), giro(0.7F, -5, 0, 4), giro(1.4F, -5, 0, -4)))
            .addAnimation("cadera", mover(paso(0, 0, -0.9F, 0), paso(0.35F, 0, 0, 0), paso(0.7F, 0, -0.9F, 0), paso(1.05F, 0, 0, 0), paso(1.4F, 0, -0.9F, 0)))
            .build();

    private static final AnimationDefinition GUARDIA = AnimationDefinition.Builder.withLength(0.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.3F, 6, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.3F, -4, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -26, -56, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.3F, -24, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, 0, 0, 0), giro(0.3F, -4, 7, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.3F, -26, 28, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.3F, -55, 0, 0)))
            .build();

    // El barrido cae en 1.1 s (tick 22) y el aplastamiento en 1.5 s (tick 30), igual que en Lapidario.ticksAviso
    private static final AnimationDefinition BARRIDO = AnimationDefinition.Builder.withLength(2)
            .addAnimation("torso", rotar(giro(0, 6, 0, 0), giro(0.45F, -4, 48, 0), giro(0.95F, -6, 60, 0),
                    giro(1.1F, 14, -30, 0), giro(1.35F, 16, -56, 0), giro(2, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -4, 0, 0), giro(0.45F, 4, -40, 0), giro(0.95F, 4, -48, 0),
                    giro(1.1F, -10, 20, 0), giro(1.35F, -12, 40, 0), giro(2, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -26, -56, 0), giro(0.45F, -48, 34, 0), giro(0.95F, -52, 42, 0),
                    giro(1.1F, -66, -6, 0), giro(1.35F, -58, -26, 0), giro(2, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, -24, 0, 0), giro(0.45F, 4, 0, 0), giro(0.95F, 0, 0, 0),
                    giro(1.1F, 24, 0, 0), giro(1.35F, 20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, -4, 7, 0), giro(0.45F, -70, 7, 60), giro(0.95F, -72, 7, 68),
                    giro(1.1F, -72, 7, 88), giro(1.35F, -70, 7, 104), giro(2, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -26, 28, 0), giro(0.5F, 20, 0, -30), giro(1.1F, 30, 0, -45), giro(2, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -55, 0, 0), giro(0.5F, -20, 0, 0), giro(1.1F, -30, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.95F, 8, 0, 0), giro(1.1F, -20, 0, 0), giro(1.35F, -20, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(0.95F, 4, 0, 0), giro(1.1F, 16, 0, 0), giro(1.35F, 16, 0, 0), giro(2, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.95F, -8, 0, 0), giro(1.1F, 14, 0, 0), giro(1.35F, 14, 0, 0), giro(2, 0, 0, 0)))
            .build();

    private static final AnimationDefinition APLASTAMIENTO = AnimationDefinition.Builder.withLength(2.8F)
            .addAnimation("torso", rotar(giro(0, 6, 0, 0), giro(0.6F, -24, 8, 0), giro(1.35F, -30, 10, 0),
                    giro(1.5F, 48, 0, 0), giro(2.1F, 50, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, -4, 0, 0), giro(0.6F, 16, 0, 0), giro(1.35F, 20, 0, 0),
                    giro(1.5F, -34, 0, 0), giro(2.1F, -36, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -26, -56, 0), giro(0.6F, -134, -10, 0), giro(1.35F, -146, -10, 0),
                    giro(1.5F, -68, -18, 0), giro(2.1F, -66, -18, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, -24, 0, 0), giro(0.6F, 10, 0, 0), giro(1.35F, 4, 0, 0),
                    giro(1.5F, -8, 0, 0), giro(2.1F, -8, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, -4, 7, 0), giro(0.6F, -150, 7, 0), giro(1.35F, -176, 7, 0),
                    giro(1.5F, -134, 7, 0), giro(2.1F, -136, 7, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("lapida", mover(paso(0, 0, 0, 0), paso(1.4F, 0, 0, 0), paso(1.5F, 0, -16, 0), paso(2.1F, 0, -16, 0), paso(2.4F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -26, 28, 0), giro(0.6F, -134, 14, 0), giro(1.35F, -146, 14, 0),
                    giro(1.5F, -68, 22, 0), giro(2.1F, -66, 22, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -55, 0, 0), giro(0.6F, -14, 0, 0), giro(1.35F, -14, 0, 0),
                    giro(1.5F, -20, 0, 0), giro(2.1F, -20, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(1.35F, 6, 0, 0), giro(1.5F, -30, 0, 0), giro(2.1F, -30, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 0, 0, 0), giro(1.35F, 0, 0, 0), giro(1.5F, 46, 0, 0), giro(2.1F, 46, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("pieD", rotar(giro(0, 0, 0, 0), giro(1.35F, 0, 0, 0), giro(1.5F, -16, 0, 0), giro(2.1F, -16, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(1.35F, 6, 0, 0), giro(1.5F, -30, 0, 0), giro(2.1F, -30, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 0, 0, 0), giro(1.35F, 0, 0, 0), giro(1.5F, 46, 0, 0), giro(2.1F, 46, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("pieI", rotar(giro(0, 0, 0, 0), giro(1.35F, 0, 0, 0), giro(1.5F, -16, 0, 0), giro(2.1F, -16, 0, 0), giro(2.8F, 0, 0, 0)))
            .addAnimation("cadera", mover(paso(0, 0, 0, 0), paso(1.35F, 0, 0, 0), paso(1.5F, 0, -1.4F, 0), paso(2.1F, 0, -1.4F, 0), paso(2.8F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 6, 0, 0), giro(0.12F, -26, 22, 6), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -26, -56, 0), giro(0.14F, -30, 10, 40), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, -24, 0, 0), giro(0.14F, 0, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("lapida", rotar(giro(0, -4, 7, 0), giro(0.14F, -10, 45, 18), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -26, 28, 0), giro(0.14F, -50, 0, -50), giro(0.7F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -55, 0, 0), giro(0.14F, -20, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.15F, 18, 0, 0), giro(0.7F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -7, 6, 2), giro(0.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -10, -12, 6), giro(0.3F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("torso", rotar(giro(0, 30, -4, 0), giro(1, 35, 4, 0), giro(2, 30, -4, 0)))
            .addAnimation("cabeza", rotar(giro(0, 14, 0, -8), giro(1, 18, 0, 8), giro(2, 14, 0, -8)))
            .addAnimation("lapida", rotar(giro(0, -44, 0, 6), giro(1, -48, 0, 4), giro(2, -44, 0, 6)))
            .addAnimation("brazoD", rotar(giro(0, -34, 0, 0), giro(1, -38, 0, 0), giro(2, -34, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -22, 0, -8), giro(1, -28, 0, -4), giro(2, -22, 0, -8)))
            .addAnimation("musloD", rotar(giro(0, -30, 0, 0), giro(2, -30, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 46, 0, 0), giro(2, 46, 0, 0)))
            .addAnimation("pieD", rotar(giro(0, -16, 0, 0), giro(2, -16, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, -30, 0, 0), giro(2, -30, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 46, 0, 0), giro(2, 46, 0, 0)))
            .addAnimation("pieI", rotar(giro(0, -16, 0, 0), giro(2, -16, 0, 0)))
            .addAnimation("cadera", mover(paso(0, 0, -1.4F, 0), paso(2, 0, -1.4F, 0)))
            .build();

    private static final float[][] SUELAS = {{0, 2.2F, 3.4F}, {0, 2.2F, -7}};
    /** Esquinas de la lápida respecto a la mano, sin los adornos. */
    private static final float[][] ESQUINAS = {{-10, 19.3F, -9.6F}, {10, 19.3F, -9.6F}, {-10, 19.3F, -4}, {10, 19.3F, -4},
            {-9, -9, -8.8F}, {9, -9, -8.8F}, {-9, -9, -5}, {9, -9, -5}, {0, -11.6F, -8.8F}, {0, -11.6F, -5}};
    private static final float LARGO_ESLABON = 2.15F;

    private final ModelPart cadera, torso, cabeza, lapida, mano, cadenaI, anclaA, anclaB;
    private final ModelPart[] pies, llamas, tramos;

    LapidarioModelo(ResourceManager recursos) {
        super("lapidario", recursos);
        postura("torso", 9, 0, 0);
        postura("brazoD", -17, 0, 1);
        postura("codoD", -32, 0, 0);
        postura("lapida", -13, -7, 0);
        postura("brazoI", -13, 0, -9);
        postura("codoI", -20, 0, 6);
        postura("musloD", -9, 0, 5);
        postura("piernaD", 9, 0, -3);
        postura("musloI", 4, 0, -5);
        postura("piernaI", 4, 0, 3);
        postura("pieI", -8, 0, 2);
        cadera = hueso("cadera");
        pies = new ModelPart[] {hueso("pieD"), hueso("pieI")};
        torso = hueso("torso");
        cabeza = hueso("cabeza");
        lapida = hueso("lapida");
        mano = hueso("manoD");
        cadenaI = hueso("cadenaI");
        anclaA = hueso("anclaA");
        anclaB = hueso("anclaB");
        llamas = serie("llama");
        tramos = serie("tramo");
    }

    @Override
    public void setupAnim(Lapidario e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += giroCabeza * Mth.DEG_TO_RAD;
        cabeza.xRot += inclinacion * Mth.DEG_TO_RAD;
        animateWalk(CAMINAR, paso, fuerzaPaso, 1.5F, 2.5F);
        animate(e.reposo, REPOSO, edad);
        animate(e.guardia, GUARDIA, edad);
        animate(e.barrido, BARRIDO, edad);
        animate(e.aplastamiento, APLASTAMIENTO, edad);
        animate(e.sacudida, SACUDIDA, edad);
        animate(e.tambaleo, TAMBALEO, edad);
        animate(e.aturdido, ATURDIDO, edad);
        moverRopa(e, edad, fuerzaPaso);
        terminar(edad);
    }

    void terminar(float edad) {
        apoyar(cadera, pies, SUELAS);
        moverFaldones(edad);
        colocarLapida();
        Quaternionf vertical = new Quaternionf().rotationXYZ(atras * 0.5F + Mth.sin(edad * 0.09F) * 0.04F, 0, lado + Mth.sin(edad * 0.07F) * 0.03F);
        orientar(cadenaI, vertical);
        // las llamas siempre apuntan hacia arriba y tiemblan cada una a su ritmo
        for (int i = 0; i < llamas.length; i++) {
            float t = edad * (0.5F + i * 0.037F) + i * 2.1F;
            orientar(llamas[i], vertical.rotationXYZ(-atras * 0.9F + Mth.sin(t * 0.7F) * 0.1F, 0, -lado * 0.8F + Mth.sin(t) * 0.12F));
            llamas[i].yScale = 1 + Mth.sin(t * 1.3F) * 0.16F + Mth.sin(t * 2.9F) * 0.08F;
        }
        tenderCadena();
    }

    /**
     * Orienta la lápida respecto al torso. Su desplazamiento en las animaciones es vertical, y si se hunde en el suelo se
     * desliza por la mano hasta apoyarla.
     */
    private void colocarLapida() {
        Quaternionf q = lugar(torso).getNormalizedRotation(new Quaternionf()).rotateZYX(lapida.zRot, lapida.yRot, lapida.xRot);
        orientar(lapida, q);
        float baja = lapida.y - lapida.getInitialPose().y;
        lapida.y -= baja;
        Matrix4f m = lugar(lapida);
        Vector3f p = new Vector3f();
        float fondo = -100;
        for (float[] c : ESQUINAS) fondo = Math.max(fondo, m.transformPosition(p.set(c[0], c[1], c[2])).y);
        float sube = Math.max(0, fondo - SUELO), mueve = Math.min(baja, SUELO - fondo);
        if (sube == 0 && baja <= 0) return;
        lugar(mano).invert().transformDirection(p.set(0, baja > 0 ? mueve : -sube, 0));
        lapida.x += p.x;
        lapida.y += p.y;
        lapida.z += p.z;
    }

    /** Eslabones sueltos entre la lápida y la cintura: cuelgan en curva, y más cuanto más cerca están los extremos. */
    private void tenderCadena() {
        Vector3f a = lugar(anclaA).getTranslation(new Vector3f()), b = lugar(anclaB).getTranslation(new Vector3f()), d = b.sub(a, new Vector3f());
        float recto = d.length(), largo = tramos.length * LARGO_ESLABON, comba = Mth.sqrt(Math.max(0, largo * largo - recto * recto)) * 0.45F;
        Vector3f antes = new Vector3f(a), punto = new Vector3f(), hacia = new Vector3f(), e = new Vector3f();
        Quaternionf q = new Quaternionf();
        for (int i = 0; i < tramos.length; i++) {
            float t = (i + 1F) / tramos.length;
            a.fma(t, d, punto).y += comba * 4 * t * (1 - t);
            punto.y = Math.min(punto.y, SUELO - 0.6F);
            punto.sub(antes, hacia);
            ModelPart p = tramos[i];
            p.setPos((antes.x + punto.x) / 2, (antes.y + punto.y) / 2, (antes.z + punto.z) / 2);
            p.yScale = Math.max(0.5F, hacia.length() / LARGO_ESLABON);
            if (hacia.lengthSquared() > 1e-4F) q.rotationTo(new Vector3f(0, 1, 0), hacia.normalize()).getEulerAnglesZYX(e);
            p.setRotation(e.x, e.y, e.z);
            antes.set(punto);
        }
    }
}
