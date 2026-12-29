package com.nueveabismos.client;

import com.nueveabismos.entidad.Coloso;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

/** ALTO: destripa. De la cintura para abajo es un montón; lo demás, un tronco, una cara y dos brazos muy largos que casi siempre se apoyan en él. */
final class ColosoModelo extends EnemigoModelo<Coloso> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(6).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(3, 4, 0, 1), giro(6, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 2), giro(3, 4, 0, -2), giro(6, 0, 0, 2)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(3, -4, 0, 3), giro(6, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(3, -3, 0, -4), giro(6, 0, 0, 0)))
            .build();

    /** La mano abierta, a ras de suelo, de derecha a izquierda, en 1.2 s (tick 24). */
    private static final AnimationDefinition BARRIDO = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, 6, 34, 8), giro(1.05F, 10, 46, 12), giro(1.2F, 30, -20, -6), giro(1.5F, 28, -44, -10), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.05F, -4, -36, 0), giro(1.2F, -20, 14, 0), giro(1.5F, -18, 30, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -10, 0, 64), giro(1.05F, 4, 0, 80), giro(1.2F, -54, 0, 26), giro(1.5F, -58, 0, -20), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.05F, 26, 0, 0), giro(1.2F, 34, 0, 0), giro(1.5F, 14, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(1.05F, 0, 0, -40), giro(1.2F, 0, 0, 34), giro(1.5F, 0, 0, 30), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(1.05F, -10, 0, -8), giro(1.2F, 24, 0, -34), giro(2.3F, 0, 0, 0)))
            .build();

    /** Un puño y luego el otro: ticks 18 y 36. */
    private static final AnimationDefinition DOBLE = AnimationDefinition.Builder.withLength(3)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.76F, -14, -16, -8), giro(0.9F, 32, 14, 6), giro(1.2F, 26, 12, 4), giro(1.66F, -14, 16, 8), giro(1.8F, 34, -14, -6), giro(2.2F, 30, -12, -4), giro(3, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.76F, 6, 10, 0), giro(0.9F, -24, -8, 0), giro(1.66F, 6, -10, 0), giro(1.8F, -26, 8, 0), giro(3, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -100, 0, -20), giro(0.76F, -134, 0, -16), giro(0.9F, -52, 0, 4), giro(1.2F, -48, 0, 4), giro(1.8F, 0, 0, -16), giro(3, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.76F, -30, 0, 0), giro(0.9F, 40, 0, 0), giro(1.2F, 36, 0, 0), giro(1.8F, 0, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.9F, 4, 0, 16), giro(1.3F, -100, 0, 20), giro(1.66F, -134, 0, 16), giro(1.8F, -52, 0, -4), giro(2.2F, -48, 0, -4), giro(3, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.9F, 0, 0, 0), giro(1.66F, -30, 0, 0), giro(1.8F, 40, 0, 0), giro(2.2F, 36, 0, 0), giro(3, 0, 0, 0)))
            .build();

    /** Junta las manos por encima de la corona y las deja caer, en 1.7 s (tick 34). */
    private static final AnimationDefinition MAZA = AnimationDefinition.Builder.withLength(3.1F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.8F, -14, 0, 0), giro(1.52F, -24, 0, 0), giro(1.7F, 44, 0, 0), giro(2.3F, 40, 0, 0), giro(3.1F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.52F, 14, 0, 0), giro(1.7F, -34, 0, 0), giro(2.3F, -30, 0, 0), giro(3.1F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.8F, -130, 0, -8), giro(1.52F, -158, 0, -18), giro(1.7F, -56, 0, -18), giro(2.3F, -52, 0, -16), giro(3.1F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.8F, -130, 0, 8), giro(1.52F, -158, 0, 18), giro(1.7F, -56, 0, 18), giro(2.3F, -52, 0, 16), giro(3.1F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.52F, -20, 0, 0), giro(1.7F, 40, 0, 0), giro(2.3F, 38, 0, 0), giro(3.1F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.52F, -20, 0, 0), giro(1.7F, 40, 0, 0), giro(2.3F, 38, 0, 0), giro(3.1F, 0, 0, 0)))
            .build();

    /** Hunde los brazos a los lados, se encoge y empuja hacia fuera todo lo que tiene debajo, en 1.7 s (tick 34). */
    private static final AnimationDefinition OLA = AnimationDefinition.Builder.withLength(3.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.7F, 34, 0, 0), giro(1.5F, 42, 0, 0), giro(1.7F, -20, 0, 0), giro(2.3F, -14, 0, 0), giro(3.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.5F, 16, 0, 0), giro(1.7F, -26, 0, 0), giro(2.3F, -20, 0, 0), giro(3.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -40, 0, -10), giro(1.5F, -48, 0, -22), giro(1.7F, -20, 0, 84), giro(2.3F, -14, 0, 76), giro(3.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, -40, 0, 10), giro(1.5F, -48, 0, 22), giro(1.7F, -20, 0, -84), giro(2.3F, -14, 0, -76), giro(3.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.5F, 10, 0, 0), giro(1.7F, 40, 0, 0), giro(3.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.5F, 10, 0, 0), giro(1.7F, 40, 0, 0), giro(3.3F, 0, 0, 0)))
            .build();

    /** Tres toses hacia el techo: ticks 14, 24 y 34. */
    private static final AnimationDefinition TOS = AnimationDefinition.Builder.withLength(2.6F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 18, 0, 0), giro(0.7F, -20, 0, 4), giro(1, 4, 0, 0), giro(1.2F, -20, 0, -4), giro(1.5F, 4, 0, 0), giro(1.7F, -22, 0, 3), giro(2.6F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 14, 0, 0), giro(0.7F, -42, 0, 0), giro(1, -14, 0, 0), giro(1.2F, -42, 0, 0), giro(1.5F, -14, 0, 0), giro(1.7F, -44, 0, 0), giro(2.6F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(0.6F, 4, 0, 0), giro(0.7F, 34, 0, 0), giro(1, 10, 0, 0), giro(1.2F, 34, 0, 0), giro(1.5F, 10, 0, 0), giro(1.7F, 36, 0, 0), giro(2.6F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -50, 0, -24), giro(1.7F, -46, 0, -22), giro(2.6F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -70, 0, 0), giro(1.7F, -66, 0, 0), giro(2.6F, 0, 0, 0)))
            .build();

    /** Se echa encima, a brazadas, lo que tiene alrededor. */
    private static final AnimationDefinition RECOGE = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 34, 10, 0), giro(1, -6, 0, 0), giro(1.5F, 34, -10, 0), giro(2, -8, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 10, 0, 0), giro(1, -14, 0, 0), giro(1.5F, 10, 0, 0), giro(2, -16, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -40, 0, 56), giro(0.9F, -64, 0, -26), giro(1.4F, -40, 0, 56), giro(1.9F, -70, 0, -28), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -40, 0, -56), giro(0.9F, -64, 0, 26), giro(1.4F, -40, 0, -56), giro(1.9F, -70, 0, 28), giro(2.5F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.4F, 30, 0, 0), giro(0.9F, -66, 0, 0), giro(1.4F, 30, 0, 0), giro(1.9F, -70, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.4F, 30, 0, 0), giro(0.9F, -66, 0, 0), giro(1.4F, 30, 0, 0), giro(1.9F, -70, 0, 0), giro(2.5F, 0, 0, 0)))
            .build();

    /** Se inclina, muy amable, con la palma hacia arriba y la otra mano en el pecho. */
    private static final AnimationDefinition OFRECE = AnimationDefinition.Builder.withLength(3).looping()
            .addAnimation("torso", rotar(giro(0, 24, -6, 3), giro(1.5F, 28, -4, 4), giro(3, 24, -6, 3)))
            .addAnimation("cabeza", rotar(giro(0, -8, 6, 12), giro(1.5F, -4, 4, 15), giro(3, -8, 6, 12)))
            .addAnimation("quijada", rotar(giro(0, 6, 0, 0), giro(0.4F, 14, 0, 0), giro(0.8F, 4, 0, 0), giro(1.3F, 16, 0, 0), giro(1.8F, 5, 0, 0), giro(2.4F, 13, 0, 0), giro(3, 6, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -44, 0, 14), giro(1.5F, -48, 0, 12), giro(3, -44, 0, 14)))
            .addAnimation("codoD", rotar(giro(0, 2, 0, 0), giro(3, 2, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, -20, 0, 74), giro(3, -20, 0, 74)))
            .addAnimation("brazoI", rotar(giro(0, -34, 0, 20), giro(3, -34, 0, 20)))
            .addAnimation("codoI", rotar(giro(0, -84, 0, 0), giro(3, -84, 0, 0)))
            .build();

    /** Se palpa el pecho, no le salen las cuentas, y brama en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 26, 0, -5), giro(1.1F, 32, 0, 5), giro(1.3F, -26, 0, 0), giro(1.9F, -22, 0, 3), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 24, 12, 0), giro(1.1F, 26, -12, 0), giro(1.3F, -34, 0, 0), giro(1.6F, -30, 12, 0), giro(1.9F, -30, -12, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("quijada", rotar(giro(0, 0, 0, 0), giro(1.1F, 0, 0, 0), giro(1.3F, 40, 0, 0), giro(1.9F, 36, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -44, 0, -16), giro(1.1F, -40, 0, -22), giro(1.3F, -50, 0, 84), giro(1.9F, -46, 0, 76), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -40, 0, 22), giro(1.1F, -44, 0, 16), giro(1.3F, -50, 0, -84), giro(1.9F, -46, 0, -76), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -74, 0, 0), giro(1.1F, -78, 0, 0), giro(1.3F, 0, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -78, 0, 0), giro(1.1F, -74, 0, 0), giro(1.3F, 0, 0, 0), giro(2.3F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -24, 10, 6), giro(0.4F, -14, 6, 3), giro(0.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.15F, -24, 0, 14), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -40, 0, 60), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -40, 0, -60), giro(0.7F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("torso", rotar(giro(0, 40, -4, 0), giro(1, 45, 4, 0), giro(2, 40, -4, 0)))
            .addAnimation("cabeza", rotar(giro(0, 16, 0, -10), giro(1, 20, 0, 10), giro(2, 16, 0, -10)))
            .addAnimation("quijada", rotar(giro(0, 14, 0, 0), giro(1, 20, 0, 0), giro(2, 14, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -42, 0, 12), giro(1, -46, 0, 14), giro(2, -42, 0, 12)))
            .addAnimation("brazoI", rotar(giro(0, -46, 0, -14), giro(1, -42, 0, -12), giro(2, -46, 0, -14)))
            .build();

    /** Se deshace: los brazos caen y la cabeza se vence. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(2.4F)
            .addAnimation("torso", rotar(giro(0, 40, 0, 0), giro(0.5F, -20, 0, 0), giro(1.1F, 20, 6, 8), giro(1.8F, 66, 10, 14), giro(2.4F, 72, 10, 16)))
            .addAnimation("cabeza", rotar(giro(0, 16, 0, 0), giro(0.5F, -36, 0, 0), giro(1.1F, 16, 0, 12), giro(1.8F, 40, 0, 26), giro(2.4F, 44, 0, 28)))
            .addAnimation("quijada", rotar(giro(0, 14, 0, 0), giro(0.5F, 44, 0, 0), giro(2.4F, 40, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 12), giro(0.5F, -120, 0, 30), giro(1.2F, -40, 0, 50), giro(2.4F, -20, 0, 40)))
            .addAnimation("brazoI", rotar(giro(0, -40, 0, -12), giro(0.5F, -120, 0, -30), giro(1.2F, -40, 0, -50), giro(2.4F, -20, 0, -40)))
            .build();

    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, 50, 0, 0), giro(0.7F, 30, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 26, 0, 0), giro(0.8F, 20, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -140, 0, 20), giro(0.7F, -90, 0, 30), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -140, 0, -20), giro(0.7F, -90, 0, -30), giro(1.2F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -6, 4, 2), giro(0.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -8, -8, 6), giro(0.35F, 0, 0, 0)))
            .build();

    /** Lo que baja al hundirse, en dieciseisavos del modelo. */
    private static final float ALTO = 76;

    private final ModelPart cabeza, torso, monton, cadera, cobre;
    private final ModelPart[] costra, capa, dedosD, dedosI;

    ColosoModelo(ResourceManager recursos) {
        super("coloso", recursos);
        postura("torso", 8, 0, 0);
        postura("cabeza", -4, 0, 0);
        postura("brazoD", -30, 0, 14);
        postura("codoD", -14, 0, 0);
        postura("brazoI", -26, 0, -16);
        postura("codoI", -18, 0, 0);
        cabeza = hueso("cabeza");
        torso = hueso("torso");
        monton = hueso("monton");
        cadera = hueso("cadera");
        cobre = hueso("cobre");
        costra = serie("costra");
        capa = serie("capa");
        dedosD = serie("dedoD");
        dedosI = serie("dedoI");
        escala = 2;
        hondo = 8;
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_IMPARABLE -> MAZA;
            case CARGA -> OLA;
            case ATAQUE_LARGO -> TOS;
            case CONJURAR -> RECOGE;
            case DISPUTAR -> OFRECE;
            case CAMBIAR -> CAMBIAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Coloso e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -20, 30) * Mth.DEG_TO_RAD;
        animate(e.reposo, REPOSO, edad);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition g = muerto ? MUERTE : gesto(a);
        if (g != null) animate(muerto ? e.muerte : e.gesto, g, edad);
        else if (e.abierto()) {
            // sin costra: el pecho al aire y los brazos caídos
            torso.xRot -= 0.2F;
            hueso("brazoD").zRot += 0.5F;
            hueso("brazoI").zRot -= 0.5F;
        }
        if (e.clavado() && !muerto) {
            // forcejea por hundirse, y no puede
            torso.zRot += Mth.sin(edad * 0.9F) * 0.05F;
            torso.xRot += 0.12F + Mth.sin(edad * 0.7F) * 0.04F;
            monton.xScale = monton.zScale = 0.94F;
        }
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal() + (e.abierto() ? 100 : 0), a == Accion.TAMBALEO ? 2 : 6);
        // los dedos se abren para ofrecer, y si no van medio cerrados
        float abre = a == Accion.DISPUTAR || a == Accion.CARGA ? 0 : 0.35F;
        for (int i = 0; i < dedosD.length; i++) {
            dedosD[i].zRot -= abre + 0.05F * Mth.sin(edad * 0.1F + i);
            dedosI[i].zRot += 0.35F + 0.05F * Mth.sin(edad * 0.11F + i);
        }
        int placas = muerto ? 0 : e.costra();
        for (int i = 0; i < costra.length; i++) costra[i].visible = i < placas;
        cobre.xScale = cobre.yScale = 1 + 0.06F * Mth.sin(edad * 0.3F);
        cobre.visible = !muerto || e.muerte.getAccumulatedTime() < 900;
        // crece con lo que recoge
        float k = 0.92F + 0.013F * placas;
        torso.xScale = torso.yScale = torso.zScale = k;
        float baja = baja(e, edad - e.tickCount);
        monton.y += baja;
        cadera.y += baja;
        if (lejos) return;
        moverRopa(e, edad, 0);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 0.4F);
    }

    /** Al bucear se hunde entero, y sale de golpe. */
    private static float baja(Coloso e, float parcial) {
        if (!e.buceando()) return 0;
        float t = e.tiempoAccion() + parcial, f = t < Coloso.HUNDE ? t / Coloso.HUNDE : 1 - Mth.clamp((t - Coloso.HUNDE - e.viaje()) / 8, 0, 1);
        return ALTO * f * f;
    }
}
