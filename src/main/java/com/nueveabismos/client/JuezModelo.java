package com.nueveabismos.client;

import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import com.nueveabismos.entidad.Juez;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/** ALTO: destripa. Un torso sentado sobre ataúdes: no tiene piernas, así que todo lo dicen los brazos. Las balanzas cuelgan siempre a plomo. */
final class JuezModelo extends EnemigoModelo<Juez> {
    private static final AnimationDefinition REPOSO = AnimationDefinition.Builder.withLength(5).looping()
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(2.5F, 3, 0, 0.8F), giro(5, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, -2), giro(2.5F, 3, 0, 3), giro(5, 0, 0, -2)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(2.5F, -3, 0, 3), giro(5, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(2.5F, -4, 0, -3), giro(5, 0, 0, 0)))
            .build();

    /** De lado a lado con el mazo, en 1.2 s (tick 24). */
    private static final AnimationDefinition BARRIDO = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, -4, 32, 0), giro(1.05F, -8, 42, 0), giro(1.2F, 20, -28, 0), giro(1.5F, 20, -38, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.05F, 4, -34, 0), giro(1.2F, -10, 18, 0), giro(1.5F, -10, 24, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -24, 0, 54), giro(1.05F, -26, 0, 72), giro(1.2F, -36, 0, 4), giro(1.5F, -30, 0, -14), giro(2.2F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.05F, 20, 0, 0), giro(1.2F, 44, 0, 0), giro(1.5F, 40, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(1.05F, 20, 0, 0), giro(1.2F, 44, 0, 0), giro(1.5F, 44, 0, 0), giro(2.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(1.05F, -14, 0, -14), giro(1.2F, 22, 0, -30), giro(2.2F, 0, 0, 0)))
            .build();

    /** Con la balanza en 0.9 s (tick 18) y con el mazo en 1.8 s (tick 36). */
    private static final AnimationDefinition DOBLE = AnimationDefinition.Builder.withLength(2.9F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.78F, -8, -38, 0), giro(0.9F, 20, 26, 0), giro(1.2F, 8, 36, 0), giro(1.66F, -10, 42, 0), giro(1.8F, 24, -26, 0), giro(2.1F, 22, -32, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.78F, 4, 30, 0), giro(0.9F, -12, -18, 0), giro(1.66F, 4, -34, 0), giro(1.8F, -14, 16, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, -50), giro(0.78F, -30, 0, -66), giro(0.9F, -40, 0, 4), giro(1.2F, -30, 0, 8), giro(1.8F, 16, 0, -20), giro(2.9F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.78F, 10, 0, 0), giro(0.9F, 40, 0, 0), giro(1.2F, 36, 0, 0), giro(1.8F, 0, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.9F, 14, 0, 26), giro(1.3F, -70, 0, 50), giro(1.66F, -96, 0, 56), giro(1.8F, -26, 0, -4), giro(2.1F, -22, 0, -10), giro(2.9F, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.66F, -14, 0, 0), giro(1.8F, 44, 0, 0), giro(2.1F, 42, 0, 0), giro(2.9F, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(1.66F, 0, 0, 0), giro(1.8F, 40, 0, 0), giro(2.1F, 40, 0, 0), giro(2.9F, 0, 0, 0)))
            .build();

    /** Los dos brazos arriba y abajo de golpe, en 1.7 s (tick 34). */
    private static final AnimationDefinition SUELO = AnimationDefinition.Builder.withLength(3)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.7F, -14, 0, 0), giro(1.52F, -22, 0, 0), giro(1.7F, 40, 0, 0), giro(2.2F, 38, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.52F, -12, 0, 0), giro(1.7F, -30, 0, 0), giro(2.2F, -28, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.7F, -90, 0, 20), giro(1.52F, -122, 0, 24), giro(1.7F, -28, 0, 14), giro(2.2F, -26, 0, 14), giro(3, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.7F, -90, 0, -20), giro(1.52F, -122, 0, -24), giro(1.7F, -28, 0, -14), giro(2.2F, -26, 0, -14), giro(3, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.52F, 14, 0, 0), giro(1.7F, 44, 0, 0), giro(2.2F, 42, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(1.52F, 14, 0, 0), giro(1.7F, 44, 0, 0), giro(2.2F, 42, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(1.52F, -10, 0, 0), giro(1.7F, 40, 0, 0), giro(2.2F, 40, 0, 0), giro(3, 0, 0, 0)))
            .build();

    /** El mazo, por encima de la cabeza y al frente, en 1.7 s (tick 34). */
    private static final AnimationDefinition GRIETA = AnimationDefinition.Builder.withLength(3)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.6F, -10, 20, 0), giro(1.52F, -18, 26, 0), giro(1.7F, 44, -12, 0), giro(2.2F, 42, -12, 0), giro(3, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(1.52F, 0, -22, 0), giro(1.7F, -34, 10, 0), giro(2.2F, -32, 10, 0), giro(3, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.6F, -104, 0, 10), giro(1.52F, -134, 0, 8), giro(1.7F, -34, 0, 0), giro(2.2F, -32, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(1.52F, -6, 0, 0), giro(1.7F, 46, 0, 0), giro(2.2F, 44, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(1.52F, -20, 0, 0), giro(1.7F, 46, 0, 0), giro(2.2F, 46, 0, 0), giro(3, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(1.52F, -20, 0, -16), giro(1.7F, 26, 0, -34), giro(2.2F, 24, 0, -32), giro(3, 0, 0, 0)))
            .build();

    /** Abre los brazos y sacude lo que cuelga de ellos: ticks 14, 24 y 34. */
    private static final AnimationDefinition LLUVIA = AnimationDefinition.Builder.withLength(2.5F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, -12, 0, 0), giro(0.7F, -8, 0, 5), giro(1.2F, -8, 0, -5), giro(1.7F, -8, 0, 5), giro(2.5F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, -20, 0, 0), giro(1.7F, -18, 0, 0), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.5F, -30, 0, 84), giro(0.7F, -26, 0, 60), giro(0.95F, -30, 0, 88), giro(1.2F, -26, 0, 60), giro(1.45F, -30, 0, 88), giro(1.7F, -26, 0, 60), giro(2.5F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -30, 0, -84), giro(0.7F, -26, 0, -60), giro(0.95F, -30, 0, -88), giro(1.2F, -26, 0, -60), giro(1.45F, -30, 0, -88), giro(1.7F, -26, 0, -60), giro(2.5F, 0, 0, 0)))
            .build();

    /** Señala a uno con la balanza mientras alza el mazo muy despacio; cae en 3.5 s (tick 70). */
    private static final AnimationDefinition SENTENCIA = AnimationDefinition.Builder.withLength(4.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.8F, -4, 14, 0), giro(3.3F, -20, 26, 0), giro(3.5F, 46, -14, 0), giro(4, 44, -14, 0), giro(4.3F, 30, -8, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.8F, 0, -12, 10), giro(2, 0, -18, -10), giro(3.3F, 6, -24, 0), giro(3.5F, -34, 12, 0), giro(4.3F, -24, 8, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(1, -60, 0, 24), giro(2.4F, -112, 0, 18), giro(3.3F, -138, 0, 8), giro(3.5F, -34, 0, 0), giro(4.3F, -26, 0, 0)))
            .addAnimation("codoD", rotar(giro(0, 0, 0, 0), giro(3.3F, -8, 0, 0), giro(3.5F, 48, 0, 0), giro(4.3F, 40, 0, 0)))
            .addAnimation("manoD", rotar(giro(0, 0, 0, 0), giro(3.3F, -24, 0, 0), giro(3.5F, 46, 0, 0), giro(4.3F, 40, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.8F, -46, 0, 6), giro(3.3F, -50, 0, 8), giro(3.5F, 24, 0, -30), giro(4.3F, 16, 0, -20)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.8F, 44, 0, 0), giro(3.3F, 46, 0, 0), giro(3.5F, 0, 0, 0), giro(4.3F, 0, 0, 0)))
            .build();

    /** Se lleva la mano a la cara y tira en 1.3 s (tick 26). */
    private static final AnimationDefinition CAMBIAR = AnimationDefinition.Builder.withLength(2.3F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.5F, 22, 0, -5), giro(1.1F, 28, 0, 5), giro(1.3F, -24, 0, 0), giro(1.9F, -20, 0, 3), giro(2.3F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.5F, 14, 10, 8), giro(1.1F, 18, -10, -8), giro(1.3F, -30, 0, 0), giro(1.6F, -28, 14, 0), giro(1.9F, -28, -14, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -66, 0, 26), giro(1.1F, -72, 0, 30), giro(1.3F, -30, 0, -80), giro(1.9F, -30, 0, -72), giro(2.3F, 0, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 0, 0, 0), giro(0.5F, -56, 0, 0), giro(1.1F, -62, 0, 0), giro(1.3F, 20, 0, 0), giro(1.9F, 16, 0, 0), giro(2.3F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(1.1F, -10, 0, 6), giro(1.3F, -40, 0, 74), giro(1.9F, -38, 0, 66), giro(2.3F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition TAMBALEO = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.12F, -22, 12, 5), giro(0.4F, -14, 6, 3), giro(0.7F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.15F, -20, 0, 12), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.12F, -34, 0, 56), giro(0.7F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.12F, -34, 0, -56), giro(0.7F, 0, 0, 0)))
            .build();

    /** Con la guardia abierta pelea vencido hacia delante; sin fuerzas, se apoya en las manos. */
    private static final AnimationDefinition ATURDIDO = AnimationDefinition.Builder.withLength(2).looping()
            .addAnimation("torso", rotar(giro(0, 34, -5, 0), giro(1, 39, 5, 0), giro(2, 34, -5, 0)))
            .addAnimation("cabeza", rotar(giro(0, 18, 0, -10), giro(1, 22, 0, 10), giro(2, 18, 0, -10)))
            .addAnimation("brazoD", rotar(giro(0, -14, 0, 8), giro(1, -10, 0, 11), giro(2, -14, 0, 8)))
            .addAnimation("brazoI", rotar(giro(0, -10, 0, -11), giro(1, -14, 0, -8), giro(2, -10, 0, -11)))
            .addAnimation("codoD", rotar(giro(0, 34, 0, 0), giro(2, 34, 0, 0)))
            .addAnimation("codoI", rotar(giro(0, 34, 0, 0), giro(2, 34, 0, 0)))
            .build();

    /** Alza los brazos hacia lo que le cae encima y se vence de lado. */
    private static final AnimationDefinition MUERTE = AnimationDefinition.Builder.withLength(2.2F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.4F, -16, 0, 0), giro(0.9F, 26, 8, 8), giro(1.5F, 58, 14, 16), giro(2.2F, 62, 14, 18)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.4F, -30, 0, 0), giro(0.9F, 20, 0, 14), giro(1.5F, 34, 0, 26), giro(2.2F, 34, 0, 26)))
            .addAnimation("brazoD", rotar(giro(0, 0, 0, 0), giro(0.4F, -110, 0, 20), giro(0.9F, -50, 0, 40), giro(1.5F, -10, 0, 24), giro(2.2F, -8, 0, 24)))
            .addAnimation("brazoI", rotar(giro(0, 0, 0, 0), giro(0.4F, -120, 0, -20), giro(0.9F, -60, 0, -40), giro(1.5F, -10, 0, -40), giro(2.2F, -8, 0, -40)))
            .build();

    private static final AnimationDefinition SURGIR = AnimationDefinition.Builder.withLength(1.2F)
            .addAnimation("torso", rotar(giro(0, 44, 0, 0), giro(0.7F, 30, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 26, 0, 0), giro(0.8F, 20, 0, 0), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoD", rotar(giro(0, -40, 0, 30), giro(0.7F, -30, 0, 30), giro(1.2F, 0, 0, 0)))
            .addAnimation("brazoI", rotar(giro(0, -40, 0, -30), giro(0.7F, -30, 0, -30), giro(1.2F, 0, 0, 0)))
            .build();

    private static final AnimationDefinition SACUDIDA = AnimationDefinition.Builder.withLength(0.35F)
            .addAnimation("torso", rotar(giro(0, 0, 0, 0), giro(0.05F, -7, 5, 2), giro(0.35F, 0, 0, 0)))
            .addAnimation("cabeza", rotar(giro(0, 0, 0, 0), giro(0.06F, -9, -10, 6), giro(0.35F, 0, 0, 0)))
            .build();

    private final ModelPart cabeza, venda, nombres, fiel, balanza, luz;
    private final ModelPart[] platos, capa, cabos;
    private final Quaternionf plomo = new Quaternionf();

    JuezModelo(ResourceManager recursos) {
        super("juez", recursos);
        postura("torso", 4, 0, 0);
        postura("cabeza", 4, 0, 0);
        postura("brazoD", -30, 0, 16);
        postura("codoD", -46, 0, 0);
        postura("brazoI", -34, 0, -16);
        postura("codoI", -50, 0, 0);
        cabeza = hueso("cabeza");
        venda = hueso("venda");
        nombres = hueso("nombres");
        fiel = hueso("fiel");
        balanza = hueso("balanza");
        luz = hueso("luz");
        platos = serie("plato");
        capa = serie("capa");
        cabos = serie("cabo");
        escala = 2;
        hondo = 7.5F;
    }

    private static AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_DOBLE -> DOBLE;
            case ATAQUE_IMPARABLE -> SUELO;
            case CARGA -> GRIETA;
            case ATAQUE_LARGO -> LLUVIA;
            case CONJURAR -> SENTENCIA;
            case CAMBIAR -> CAMBIAR;
            case TAMBALEO -> TAMBALEO;
            case ATURDIDO, REMATADO -> ATURDIDO;
            case SURGIR -> SURGIR;
            default -> null;
        };
    }

    @Override
    public void setupAnim(Juez e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        empezar();
        cabeza.yRot += Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot += Mth.clamp(inclinacion, -20, 30) * Mth.DEG_TO_RAD;
        animate(e.reposo, REPOSO, edad);
        boolean muerto = e.muerte.isStarted();
        Accion a = e.postura() == Accion.REMATADO ? Accion.ATURDIDO : e.postura();
        AnimationDefinition g = muerto ? MUERTE : gesto(a);
        if (g != null) animate(muerto ? e.muerte : e.gesto, g, edad);
        else if (e.abierto()) {
            // sin guardia: los brazos caídos y el pecho al aire
            hueso("torso").xRot += 0.28F;
            hueso("brazoD").zRot += 0.5F;
            hueso("brazoI").zRot -= 0.5F;
            hueso("codoD").xRot += 0.6F;
            hueso("codoI").xRot += 0.6F;
        }
        animate(e.sacudida, SACUDIDA, edad);
        fundir(e, edad, muerto ? -1 : a.ordinal() + (e.abierto() ? 100 : 0), a == Accion.TAMBALEO ? 2 : 6);
        // en la última fase ya no lleva la venda: se la arranca a mitad del gesto
        boolean sinVenda = e.fase() > 2 && (a != Accion.CAMBIAR || e.tiempoAccion() >= 24);
        venda.visible = !sinVenda;
        nombres.visible = sinVenda;
        float late = 1 + 0.05F * Mth.sin(edad * 0.3F);
        nombres.xScale = late;
        // el fiel cae hacia un lado y hacia el otro; con la guardia abierta, a la par
        fiel.zRot += e.abierto() ? 0 : 0.16F * Mth.sin(edad * 0.035F);
        float vaiven = Mth.sin(edad * 0.09F) * 0.05F;
        balanza.setRotation(0, 0, 0);
        orientar(balanza, plomo.rotationXYZ(vaiven, 0, vaiven));
        for (int i = 0; i < platos.length; i++) orientar(platos[i], plomo.rotationXYZ(Mth.sin(edad * 0.08F + i * 1.9F) * 0.09F, 0, Mth.sin(edad * 0.07F + i * 1.3F) * 0.09F));
        luz.xScale = luz.yScale = muerto ? Math.max(0.01F, 1 - e.muerte.getAccumulatedTime() / 1400F) : late;
        if (lejos) return;
        moverRopa(e, edad, 0);
        for (int i = 0; i < capa.length; i++) colgar(capa[i], 1, edad, i, 0.5F);
        for (int i = 0; i < cabos.length; i++) colgar(cabos[i], 1, edad, i + 7, 0.7F);
    }
}
