package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Lecho;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** Una cama sobre cuatro brazos. Anda como una bestia cansada y la boca se le abre entre el colchón y las tablas. */
final class LechoModelo extends EnemigoModelo<Lecho> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(4).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(1, 1.5F, 0, 1), giro(2, 0, 0, 0), giro(3, -1.5F, 0, -1), giro(4, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(1.4F, 7, 0, 0), giro(2.4F, 0, 0, 0), giro(4, 0, 0, 0)))
            .build();

    /** Va en diagonal: mano derecha de delante con la izquierda de detrás. */
    private static final AnimationDefinition CAMINAR = AnimationDefinition.Builder.withLength(1.4F).looping()
            .addAnimation("brazoD", rotar(giro(0, 24, 0, 0), giro(0.35F, -8, 0, 0), giro(0.7F, -30, 0, 0), giro(1.05F, -4, 0, 0), giro(1.4F, 24, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, -8, 0, 0), giro(0.35F, -44, 0, 0), giro(0.7F, -2, 0, 0), giro(1.05F, 0, 0, 0), giro(1.4F, -8, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 22, 0, 0), giro(0.35F, -6, 0, 0), giro(0.7F, -26, 0, 0), giro(1.05F, -4, 0, 0), giro(1.4F, 22, 0, 0)))
            .addAnimation("piernaI", rotar(giro(0, 6, 0, 0), giro(0.35F, 40, 0, 0), giro(0.7F, 4, 0, 0), giro(1.05F, 0, 0, 0), giro(1.4F, 6, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -30, 0, 0), giro(0.35F, -4, 0, 0), giro(0.7F, 24, 0, 0), giro(1.05F, -8, 0, 0), giro(1.4F, -30, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, -2, 0, 0), giro(0.35F, 0, 0, 0), giro(0.7F, -8, 0, 0), giro(1.05F, -44, 0, 0), giro(1.4F, -2, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, -26, 0, 0), giro(0.35F, -4, 0, 0), giro(0.7F, 22, 0, 0), giro(1.05F, -6, 0, 0), giro(1.4F, -26, 0, 0)))
            .addAnimation("piernaD", rotar(giro(0, 4, 0, 0), giro(0.35F, 0, 0, 0), giro(0.7F, 6, 0, 0), giro(1.05F, 40, 0, 0), giro(1.4F, 4, 0, 0)))
            .addAnimation("torso", rotar(giro(0, 0, -3, 4), giro(0.35F, 3, 0, 0), giro(0.7F, 0, 3, -4), giro(1.05F, 3, 0, 0), giro(1.4F, 0, -3, 4)))
            .build();

    // Se vence a un lado y descarga la mano en 1.1 s (tick 22)
    private static final AnimationDefinition MANOTAZO = AnimationDefinition.Builder.withLength(2.1F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, -14, 12, -12), giro(0.95F, -17, 15, -14), giro(1.1F, 13, -14, 8), giro(1.4F, 12, -15, 8), giro(2.1F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.95F, 24, 0, 0), giro(1.1F, -8, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -96, 0, 26), giro(0.95F, -112, 0, 30), giro(1.1F, -52, 0, -30), giro(1.4F, -48, 0, -34), giro(2.1F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -40, 0, 0), giro(0.95F, -50, 0, 0), giro(1.1F, 16, 0, 0), giro(1.4F, 14, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(0.95F, 40, 0, 0), giro(1.1F, 30, 0, 0), giro(2.1F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.95F, 10, 0, 0), giro(1.1F, 22, 0, 0), giro(1.4F, 22, 0, 0), giro(2.1F, 0, 0, 0)))
            .build();

    // Se encabrita sobre los brazos de atrás y se deja caer en 1.6 s (tick 32); no se levanta hasta 3.1 s
    private static final AnimationDefinition DESPLOME = AnimationDefinition.Builder.withLength(3.6F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, 8, 0, 0), giro(0.95F, -40, 0, 0), giro(1.45F, -46, 0, 0), giro(1.6F, 3, 0, 0), giro(1.72F, -4, 0, 0), giro(1.85F, 1, 0, 0), giro(3, 1, 0, 0), giro(3.6F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.95F, 30, 0, 0), giro(1.45F, 34, 0, 0), giro(1.6F, -12, 0, 0), giro(3, -12, 0, 0), giro(3.6F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.95F, -80, 0, 30), giro(1.45F, -90, 0, 36), giro(1.6F, -20, 0, 62), giro(3, -14, 0, 60), giro(3.6F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.95F, -80, 0, -30), giro(1.45F, -90, 0, -36), giro(1.6F, -20, 0, -62), giro(3, -14, 0, -60), giro(3.6F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.45F, -30, 0, 0), giro(1.6F, 0, 0, 0), giro(3.6F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.45F, -30, 0, 0), giro(1.6F, 0, 0, 0), giro(3.6F, 0, 0, 0)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(1.45F, 14, 0, 0), giro(1.6F, 10, 0, 62), giro(3, 10, 0, 60), giro(3.6F, 0, 0, 0)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(1.45F, 14, 0, 0), giro(1.6F, 10, 0, -62), giro(3, 10, 0, -60), giro(3.6F, 0, 0, 0)))
            .build();

    // Traga aire y suelta la sábana en 1.4 s (tick 28)
    private static final AnimationDefinition SABANA = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, -12, 0, 0), giro(1.25F, -17, 0, 0), giro(1.4F, 12, 0, 0), giro(1.8F, 10, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.6F, 24, 0, 0), giro(1.25F, 34, 0, 0), giro(1.4F, 22, 0, 0), giro(1.8F, 18, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("lengua", rotar(giro(0, 0, 0, 0), giro(0.6F, -30, 0, 0), giro(1.25F, -44, 0, 0), giro(1.4F, -36, 0, 0), giro(1.8F, -28, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("lengua2", rotar(giro(0, 0, 0, 0), giro(0.6F, 40, 0, 0), giro(1.25F, 70, 0, 0), giro(1.4F, -56, 0, 0), giro(1.8F, -50, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(1.25F, 10, 0, 0), giro(1.4F, -18, 0, 0), giro(1.8F, -16, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(1.25F, 10, 0, 0), giro(1.4F, -18, 0, 0), giro(1.8F, -16, 0, 0), giro(2.5F, 0, 0, 0)))
            .build();

    /** Con alguien entre las sábanas: tira hacia sí y mastica. */
    private static final AnimationDefinition ARROPAR = AnimationDefinition.Builder.withLength(0.7F).looping()
            .addAnimation("torso", rotar(giro(0, 9, -3, 2), giro(0.35F, 13, 3, -2), giro(0.7F, 9, -3, 2)))
            .addAnimation("quijada", rotar(giro(0, 26, 0, 0), giro(0.35F, 6, 0, 0), giro(0.7F, 26, 0, 0)))
            .addAnimation("lengua", rotar(giro(0, -30, 0, 0), giro(0.35F, -20, 6, 0), giro(0.7F, -30, 0, 0)))
            .addAnimation("lengua2", rotar(giro(0, -60, 0, 0), giro(0.35F, -74, 0, 0), giro(0.7F, -60, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -30, 0, -20), giro(0.35F, -36, 0, -24), giro(0.7F, -30, 0, -20)))
            .addAnimation("brazoI", rotar(giro(0, -36, 0, 24), giro(0.35F, -30, 0, 20), giro(0.7F, -36, 0, 24)))
            .build();

    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, -30, 0, 8), giro(0.4F, -34, 0, -8), giro(0.8F, -14, 0, 5), giro(1.2F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 30, 0, 0), giro(0.8F, 30, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -120, 0, 20), giro(0.35F, -90, 0, 30), giro(0.7F, -30, 0, 10), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -100, 0, -20), giro(0.5F, -100, 0, -30), giro(0.9F, -20, 0, -10), giro(1.2F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.14F, -16, 6, 9), giro(0.4F, -6, 3, 4), giro(0.7F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.14F, 34, 0, 0), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.14F, -40, 0, 16), giro(0.7F, 0, 0, 0)))
            .build();

    /** Los brazos de delante no aguantan: hinca la boca en el suelo. */
    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(1.8F).looping()
            .addAnimation("torso", rotar(giro(0, 17, 0, 3), giro(0.9F, 19, 0, -3), giro(1.8F, 17, 0, 3)))
            .addAnimation("quijada", rotar(giro(0, -10, 0, 0), giro(0.9F, 2, 0, 0), giro(1.8F, -10, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 46), giro(1.8F, -40, 0, 46)))
            .addAnimation("brazoI", rotar(giro(0, -40, 0, -46), giro(1.8F, -40, 0, -46)))
            .build();

    /** Se le doblan los cuatro brazos y se queda en lo que era: un mueble roto. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, -18, 0, 8), giro(0.35F, -28, 0, 14), giro(0.7F, 6, 0, -4), giro(0.85F, -2, 0, 5), giro(1.05F, 1, 0, 3), giro(2.5F, 1, 0, 3)))
            .addAnimation("quijada", rotar(giro(0, 30, 0, 0), giro(0.5F, 36, 0, 0), giro(0.75F, -12, 0, 0), giro(2.5F, -12, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 20), giro(0.35F, -70, 0, 40), giro(0.75F, -10, 0, 62), giro(2.5F, 0, 0, 60)))
            .addAnimation("brazoI", rotar(giro(0, -40, 0, -20), giro(0.35F, -90, 0, -40), giro(0.8F, -20, 0, -62), giro(2.5F, -10, 0, -60)))
            .addAnimation("musloD", rotar(giro(0, 0, 0, 0), giro(0.35F, 10, 0, 20), giro(0.7F, 20, 0, 62), giro(2.5F, 20, 0, 60)))
            .addAnimation("musloI", rotar(giro(0, 0, 0, 0), giro(0.4F, 10, 0, -10), giro(0.7F, 10, 0, -62), giro(2.5F, 10, 0, -60)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -4, 3, 3), giro(0.35F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.06F, 14, 0, 0), giro(0.35F, 0, 0, 0)))
            .build();

    private static final float[][] APOYOS = {{0, 1.55F, 0}, {0, 1.55F, -4}}, TABLAS = {{0, 2.4F, -15}, {0, 2.4F, 15}, {11, 2.4F, 0}, {-11, 2.4F, 0}};

    private final ModelPart cadera, lengua, luz;
    private final ModelPart[] manos, torso, cortinas, faldones, dedos;

    LechoModelo(ResourceManager recursos) {
        super("lecho", recursos);
        for (String b : new String[] {"brazo", "muslo"}) {
            postura(b + "D", 0, 0, 28);
            postura(b + "I", 0, 0, -28);
        }
        for (String c : new String[] {"codo", "pierna"}) {
            postura(c + "D", 0, 0, -28);
            postura(c + "I", 0, 0, 28);
        }
        postura("quijada", 10, 0, 0);
        postura("lengua", 14, 0, 0);
        postura("lengua2", 58, 0, 0);
        postura("dedos0", 24, 0, 28);
        postura("dedos1", 28, 0, -34);
        postura("dedos2", -28, 0, -6);
        for (int i = 1; i <= 6; i++) postura("faldon" + i, 0, 0, i <= 3 ? 5 : -5);
        hondo = 1.3F;
        cadera = hueso("cadera");
        lengua = hueso("lengua");
        luz = hueso("luz");
        torso = new ModelPart[] {hueso("torso")};
        manos = new ModelPart[] {hueso("manoD"), hueso("manoI"), hueso("pieD"), hueso("pieI")};
        cortinas = serie("cortina");
        faldones = serie("faldon");
        dedos = serie("dedos");
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> MANOTAZO;
            case ATAQUE_IMPARABLE -> DESPLOME;
            case ATAQUE_LARGO -> SABANA;
            case AGARRAR -> ARROPAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Lecho e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        float desfase = desfase(e);
        animateWalk(CAMINAR, paso + desfase, fuerzaPaso, 1.3F, 2.8F);
        animate(e.reposo, REPOSO, edad + desfase);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition gesto = muerto ? MUERTE : gesto(a);
        if (gesto != null) animate(muerto ? e.muerte : e.gesto, gesto, edad);
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal(), a == Accion.TAMBALEO || a == Accion.AGARRAR ? 2 : 5);
        // descansa sobre lo que tenga más abajo: las manos o las tablas
        cadera.y -= Math.max(hundido(manos, APOYOS), hundido(torso, TABLAS));
        // la sábana llega hasta donde llega el golpe
        float t = e.tiempoAccion() + edad - e.tickCount;
        lengua.zScale = muerto ? 1 : a == Accion.AGARRAR ? 1.7F : a == Accion.ATAQUE_LARGO ? 1 + 3.6F * Mth.clamp(Math.min((t - 25) / 3, (36 - t) / 6), 0, 1) : 1;
        float k = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 1100F) : 1 + (Mth.sin(edad * 0.2F) > 0.6F ? 0.12F : 0);
        luz.xScale = luz.yScale = k;
        if (lejos) return;
        moverRopa(e, edad, fuerzaPaso);
        for (int i = 0; i < cortinas.length; i++) {
            cortinas[i].xRot += atras * 0.5F + Mth.sin(edad * 0.06F + i * 1.9F) * 0.06F;
            cortinas[i].zRot += lado * 0.5F + Mth.sin(edad * 0.05F + i * 2.3F) * 0.05F;
        }
        for (int i = 0; i < faldones.length; i++) faldones[i].zRot += (i < 3 ? 1 : -1) * (0.03F + Math.abs(lado) * 0.4F + Mth.sin(edad * 0.08F + i) * 0.03F);
        if (!muerto) for (int i = 0; i < dedos.length; i++) {
            dedos[i].xRot += Mth.sin(edad * 0.09F + i * 2.2F) * 0.3F;
            dedos[i].zRot += Mth.cos(edad * 0.07F + i * 1.7F) * 0.2F;
        }
    }
}
