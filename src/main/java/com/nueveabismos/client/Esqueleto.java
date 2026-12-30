package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.juego.Hermano;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Postura de un hermano. Parte de la pose de brazos y torso, y con ella calcula codos, rodillas, pies apoyados, la segunda
 * mano sobre el arma y el vaivén de la ropa. Cada jugador tiene el suyo, porque recuerda cómo estaba en el fotograma anterior.
 */
final class Esqueleto {
    /** Lo que hace falta saber en cada fotograma. */
    static final class Datos {
        Hermano hermano;
        /** Null si la mano está vacía. */
        Arma arma;
        Movimiento movimiento = Movimiento.NINGUNO;
        /** Tiempo del movimiento, edad en ticks, avance y fuerza del paso. */
        float t, edad, paso, fuerza;
        /** Adónde mira la cabeza respecto al cuerpo, en grados. */
        float mirarLado, mirarAbajo;
        /** Dirección en que se mueve, vista desde el cuerpo: x a su izquierda y z al frente. */
        float haciaX, haciaZ = 1, subida;
        /** Ojos: 0 parpadean, 1 cerrados, 2 abiertos. {@code sentado}: de 0, de pie, a 1. */
        int ojos;
        float sentado;
        boolean suelo = true, corre, agachado, pelea, caido;
        /** Brazo derecho, brazo izquierdo, torso (giro, inclinación) y filo, en radianes y con los signos del juego. */
        final float[] pose = new float[9];
    }

    // valores que persiguen a su objetivo para que nada salte
    private float alcanceD = 0.86F, alcanceI = 0.86F, muneca, agarre, avanzado, abierto, hundido, recogido, aire, marcha, giroX, giroZ = 1;
    private float asiento = -1;
    private float capa, capaRapidez, balanceo, balanceoRapidez;
    private float pelea;
    private float antes = Float.NaN;
    private final float[] ultima = new float[9];

    // objetivos del fotograma
    private float oAlcanceD, oAlcanceI, oMuneca, oAgarre, oAvanzado, oAbierto, oHundido, oRecogido;

    private final Vector3f hombro = new Vector3f(), mano = new Vector3f(), codo = new Vector3f(), hombroI = new Vector3f(), manoI = new Vector3f(),
            eje = new Vector3f(), v = new Vector3f(), w = new Vector3f(), polo = new Vector3f();
    private final Matrix3f ejes = new Matrix3f();
    private final Quaternionf giroMano = new Quaternionf(), giroManoI = new Quaternionf();

    // --- Pose sin ataque --------------------------------------------------------------------

    /** Quieto, andando y corriendo. Escribe la pose y sus objetivos. */
    void reposo(Datos d) {
        boolean david = d.hermano == Hermano.CAMPANERO;
        float f = d.fuerza, ciclo = d.paso * cadencia(d), respira = Mth.sin(d.edad * (david ? 0.075F : 0.11F));
        float vaiven = Mth.cos(ciclo) * f;
        float[] libre = new float[11], guardia = new float[11];
        // brazo derecho, brazo izquierdo, giro, inclinación, filo | alcance derecho, muñeca
        if (d.arma == null) {
            pon(libre, -vaiven * 34 - 4, 0, 6, vaiven * 34 - 4, 0, -6, 0, 0, 0, 0.88F, 0);
            pon(guardia, -78, -12, 6, -84, 14, -4, 14, 10, 0, 0.56F, 0);
        } else switch (d.arma) {
            case BADAJO -> {
                pon(libre, -42, -14, 0, vaiven * 26 - 6, 0, -9, -vaiven * 5, 1, 0, 0.72F, -100);
                pon(guardia, -52, -16, 4, -60, 24, 0, 24, 9, 0, 0.72F, 0);
            }
            case SEGADORA -> {
                float anda = Mth.clamp(f * 3, 0, 1);
                pon(libre, Mth.lerp(anda, -62, -44), Mth.lerp(anda, 18, -12), Mth.lerp(anda, 10, 0), vaiven * 32 - 4, 0, -6,
                        -vaiven * 7, 2, Mth.lerp(anda, -60, 150), Mth.lerp(anda, 0.92F, 0.72F), Mth.lerp(anda, -30, -96));
                pon(guardia, -30, -10, 6, -50, 24, 0, 30, 12, 70, 0.76F, 0);
            }
            case FAROL -> {
                pon(libre, -56 - vaiven * 6, 10, 8, vaiven * 32 - 4, 0, -6, -vaiven * 6, 2, 0, 0.84F, 0);
                pon(guardia, -76, 4, 6, -34, 12, -10, 16, 8, 0, 0.8F, 0);
            }
            case ARCO -> {
                pon(libre, -14 - vaiven * 12, 0, 9, vaiven * 26 - 6, 0, -8, -vaiven * 5, 1, 0, 0.9F, 0);
                pon(guardia, -58, -20, 6, -56, 30, 0, -22, 6, 0, 0.82F, 0);
            }
        }
        if (d.hermano == Hermano.SEPULTURERO && f < 0.1F) {
            // Daniel no se está quieto: cambia de postura y de vez en cuando se rasca la nuca
            float vuelta = d.edad % 260, r = suave((vuelta - 170) / 8) * suave((214 - vuelta) / 8);
            libre[3] = Mth.lerp(r, libre[3], -158 + Mth.sin(d.edad * 1.1F) * 7);
            libre[4] = Mth.lerp(r, libre[4], 22);
            libre[5] = Mth.lerp(r, libre[5], 16);
            libre[6] += Mth.sin(d.edad * 0.031F) * 6;
            libre[7] += Mth.sin(d.edad * 0.043F) * 2;
        }
        float p = suave(pelea);
        for (int i = 0; i < 9; i++) d.pose[i] = Mth.lerp(p, libre[i], guardia[i]) * Mth.DEG_TO_RAD;
        d.pose[0] += respira * 0.025F;
        d.pose[3] -= respira * 0.03F;
        d.pose[7] += respira * (david ? 0.022F : 0.015F) + (f * (david ? 7 : 11) * d.haciaZ + (d.corre ? 9 : 0)) * Mth.DEG_TO_RAD;
        oAlcanceD = Mth.lerp(p, libre[9], guardia[9]);
        oAlcanceI = Mth.lerp(p, 0.87F, d.arma == null ? 0.56F : 0.7F);
        oMuneca = Mth.lerp(p, libre[10], guardia[10]);
        oAgarre = dosManos(d.arma) ? p : 0;
        oAvanzado = Mth.lerp(p, david ? 0.4F : -0.9F, david ? 3 : 3.6F);
        oAbierto = Mth.lerp(p, david ? 0.9F : 0.4F, david ? 1.9F : 1.5F);
        oHundido = Mth.lerp(p, 0.35F, david ? 1.3F : 1.7F) + respira * 0.05F;
        oRecogido = 0;
        if (d.agachado) {
            d.pose[7] += 0.35F;
            oHundido += 2.6F;
        }
        if (d.caido) {
            for (int i = 0; i < 9; i++) d.pose[i] = 0;
            d.pose[0] = -2.7F;
            d.pose[2] = 0.3F;
            d.pose[3] = -0.25F;
            d.pose[5] = -0.35F;
            oAlcanceD = 0.8F;
            oMuneca = oAgarre = oAvanzado = oHundido = 0;
        }
    }

    private static void pon(float[] a, float... valores) { System.arraycopy(valores, 0, a, 0, valores.length); }

    private static boolean dosManos(Arma a) { return a == Arma.SEGADORA || a == Arma.BADAJO; }

    private static float cadencia(Datos d) { return d.hermano == Hermano.CAMPANERO ? 0.72F : 0.84F; }

    // --- Ataques ----------------------------------------------------------------------------

    /** Lo que las poses no dicen de cada movimiento: cuánto se estiran los brazos, cómo se plantan los pies y la muñeca. */
    void ataque(Datos d, float giroAlGolpear) {
        Movimiento m = d.movimiento;
        float t = d.t + 0.8F, g = Math.max(1, m.golpe);
        float toma = suave(t / (g * 0.6F)), golpe = suave((t - g * 0.55F) / (g * 0.45F)), vuelta = suave((t - Math.max(g + 2, m.enlace - 3)) / 6);
        boolean fuerte = m.esFuerte() || m == Movimiento.CAMPANADA || m == Movimiento.REMATE;
        float inclinado = Math.max(0, d.pose[7]);
        oAlcanceD = m.esAtaque() ? Mth.lerp(vuelta, Mth.lerp(golpe, Mth.lerp(toma, 0.8F, 0.7F), 0.98F), 0.82F) : 0.8F;
        oAlcanceI = oAlcanceD;
        oMuneca = 0;
        oAgarre = dosManos(d.arma) ? 1 : 0;
        // al terminar de girar queda delante la pierna contraria al brazo que ha barrido
        float lado = giroAlGolpear > 0 ? -1 : 1;
        oAvanzado = m.esAtaque() ? lado * Mth.lerp(vuelta, Mth.lerp(golpe, 1, fuerte ? 5.4F : 4), 2.5F) : 2.5F;
        oAbierto = fuerte ? 2.4F : 1.6F;
        oHundido = 1.3F + toma * (1 - golpe) * (fuerte ? 1.3F : 0.6F) + inclinado * golpe * 3.6F;
        oRecogido = 0;
        switch (m) {
            case PUNO1, PUNO3 -> { oAlcanceD = Mth.lerp(vuelta, Mth.lerp(golpe, 0.5F, 1), 0.6F); oAlcanceI = 0.52F; oAgarre = 0; }
            case PUNO2 -> { oAlcanceI = Mth.lerp(vuelta, Mth.lerp(golpe, 0.5F, 1), 0.6F); oAlcanceD = 0.52F; oAgarre = 0; }
            case PUNO_FUERTE -> oAgarre = 0;
            case LANZAR, ATRAPAR -> { oAgarre = 0; oAlcanceI = 0.8F; }
            case CONJURO -> { oAgarre = 0; oAlcanceD = 0.8F; oAlcanceI = Mth.lerp(suave((t - 4) / 4), 0.6F, 1); }
            case FURIA -> { oAgarre = 0; oAlcanceD = oAlcanceI = Mth.lerp(suave((t - 4) / 3), 0.6F, 0.98F); oAbierto = 3; }
            case ARCO1, ARCO2, ARCO3, ARCO_PESADO, ARCO_CARGADO, LLUVIA -> {
                oAlcanceD = 0.97F;
                oAlcanceI = t < g ? Mth.lerp(toma, 0.9F, 0.46F) : 0.86F;
                oAvanzado = -4;
            }
            case ARCO_CERCA -> oAlcanceI = 0.7F;
            case CARGANDO -> {
                oAlcanceD = d.arma == Arma.ARCO ? 0.97F : 0.72F;
                oAlcanceI = d.arma == Arma.ARCO ? Mth.lerp(suave(t / 10), 0.9F, 0.44F) : 0.7F;
                oAvanzado = d.arma == Arma.ARCO ? -4 : 3.5F;
                oAbierto = 2.6F;
                oHundido = 2.4F + Mth.sin(d.edad * 1.9F) * 0.12F;
            }
            case BLOQUEO -> { oAlcanceD = oAlcanceI = 0.68F; oHundido = 2; oAbierto = 2.2F; }
            case PARRY -> { oAlcanceD = 0.92F; oAlcanceI = 0.8F; oAvanzado = 5; }
            case FAROL_DEJAR -> { oAlcanceD = 0.98F; oHundido = 1 + 3.5F * suave(t / 7) * (1 - suave((t - 12) / 6)); oAvanzado = 5; }
            case REMATE -> { oAlcanceD = oAlcanceI = Mth.lerp(suave((t - 14) / 5), 0.72F, 0.98F); oAvanzado = Mth.lerp(suave((t - 14) / 5), 1, 6); }
            case PASO -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.7F; oAvanzado = 4.5F; oAbierto = 3; oHundido = 2.6F; }
            case ESQUIVA -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.62F; oRecogido = 1 - suave((t - 7) / 3); oHundido = 1.5F; }
            case LEVANTAR -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.95F; oAvanzado = 5.5F; oHundido = 5.2F; oAbierto = 1.5F; }
            case CAVAR -> { oAgarre = 0; oAlcanceD = 0.86F; oAlcanceI = 0.94F; oHundido = 2.4F + 1.8F * golpeLento(t, 5, 12); oAvanzado = 3; }
            case TIRAR -> { oAgarre = 0; oAlcanceD = oAlcanceI = Mth.lerp(golpeLento(t, 4, 10), 0.98F, 0.6F); oHundido = 0.6F + 2.6F * golpeLento(t, 4, 10); oAbierto = 1.8F; }
            case DAR -> { oAgarre = 0; oAlcanceI = 0.84F; oAlcanceD = Mth.lerp(golpeLento(t, 8, 22), 0.8F, 0.98F); oHundido = 1; oAvanzado = 2; }
            case INCLINARSE -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.9F; oHundido = 0.4F + 3 * golpeLento(t, 12, 56); oAvanzado = 2.5F; }
            case SUJETAR -> { oAgarre = 0; oAlcanceI = 0.8F; oAlcanceD = 1; oAvanzado = -4; oAbierto = 2; }
            case DE_RODILLAS -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.8F; oHundido = 6; oAvanzado = 2.5F; }
            case MANOS_VACIAS -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.95F; }
            case ABRAZAR -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.9F; oAvanzado = 2.5F; }
            case SENTADO, A_LA_MESA, DORMIDO, DESPIERTO -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.76F; oHundido = 0; oAvanzado = 0; oAbierto = 0.6F; }
            case CAER -> { oAgarre = 0; oAlcanceD = oAlcanceI = 0.9F; oAbierto = 3; oRecogido = 0.35F; }
            case BALANCEO -> { oAgarre = 0; oAlcanceD = oAlcanceI = 1; oRecogido = 0.25F; }
            case BADAJO_CARGADO -> { oRecogido = 0.7F * suave((t - 3) / 3) * (1 - suave((t - 10) / 3)); oAbierto = 3; }
            default -> { }
        }
        // en los golpes de arriba abajo el arma llega hasta el suelo
        Float caida = switch (m) {
            case BADAJO3, BADAJO_CORRIENDO, ONDA, BADAJO_CARGADO -> 15F;
            case LIGERO4, PESADO, FINAL_LENTO -> 6F;
            case REMATE -> dosManos(d.arma) ? 6F : null;
            default -> null;
        };
        if (caida != null) {
            float abajo = suave((t - g + 3) / 3) * (1 - vuelta);
            oMuneca = (caida - d.pose[0] * Mth.RAD_TO_DEG) * abajo * (d.pose[0] > -1.6F ? 1 : 0);
        }
    }

    /** Sube hasta {@code a} y empieza a bajar en {@code b}. */
    private static float golpeLento(float t, float a, float b) { return suave(t / a) * (1 - suave((t - b) / (a + 2))); }

    // --- Cálculo ----------------------------------------------------------------------------

    void resolver(Datos d, HermanoModelo m) {
        float dt = Float.isNaN(antes) || d.edad < antes || d.edad - antes > 20 ? 20 : d.edad - antes;
        antes = d.edad;
        boolean david = d.hermano == Hermano.CAMPANERO, accion = d.movimiento != Movimiento.NINGUNO;
        System.arraycopy(d.pose, 0, ultima, 0, 9);
        pelea = Mth.clamp(pelea + (d.pelea || accion && d.movimiento.dePelea() ? dt / 5 : -dt / 14), 0, 1);
        float rapido = 1 - (float) Math.exp(-dt / 0.75F), medio = 1 - (float) Math.exp(-dt / 1.8F);
        alcanceD += (oAlcanceD - alcanceD) * rapido;
        alcanceI += (oAlcanceI - alcanceI) * rapido;
        muneca += (oMuneca * Mth.DEG_TO_RAD - muneca) * (accion ? rapido : medio);
        agarre += (oAgarre - agarre) * medio;
        avanzado += (oAvanzado - avanzado) * (accion ? rapido : medio);
        abierto += (oAbierto - abierto) * medio;
        hundido += (oHundido - hundido) * rapido;
        recogido += (oRecogido - recogido) * rapido;
        asiento = asiento < 0 ? d.sentado : asiento + (d.sentado - asiento) * medio;
        aire += ((d.suelo || d.caido ? 0 : 1) - aire) * medio;
        marcha += (d.fuerza - marcha) * rapido;
        giroX += (d.haciaX - giroX) * medio;
        giroZ += (d.haciaZ - giroZ) * medio;
        muelles(d, dt);

        float ciclo = d.paso * cadencia(d), anda = d.caido ? 0 : marcha * (accion ? 0.75F : 1) * (1 - aire);
        float giro = -d.pose[6], inclina = d.pose[7];
        float bote = anda * (0.8F + (david ? 0.75F : 0.5F) * Mth.cos(ciclo * 2));

        // cadera y torso
        HermanoModelo.Hueso cadera = m.hueso("cadera"), torso = m.hueso("torso"), cabeza = m.hueso("cabeza");
        cadera.lugar.translation(0, cadera.origen.y - hundido - bote - asiento * (cadera.origen.y - 3.6F), -5 * Mth.sin(inclina) * (1 - recogido))
                .rotateY(giro * 0.45F).rotateX(inclina * 0.4F).rotateZ(Mth.sin(ciclo) * anda * (david ? 0.05F : 0.03F));
        cadera.lugar.transformPosition(v.set(torso.origen));
        torso.lugar.translation(v).rotateY(giro).rotateX(inclina).rotateZ(-Mth.sin(ciclo) * anda * 0.03F);
        torso.lugar.transformPosition(v.set(cabeza.origen));
        cabeza.lugar.translation(v).rotateY(-d.mirarLado * Mth.DEG_TO_RAD).rotateX(d.mirarAbajo * Mth.DEG_TO_RAD * 0.8F + inclina * 0.3F);
        if (d.caido) cabeza.lugar.rotateX(-0.5F).rotateY(0.5F);

        // piernas
        for (int s = -1; s <= 1; s += 2) {
            String k = s < 0 ? "D" : "I";
            HermanoModelo.Hueso muslo = m.hueso("muslo" + k), pierna = m.hueso("pierna" + k), pie = m.hueso("pie" + k);
            cadera.lugar.transformPosition(hombro.set(muslo.origen));
            float alza = -pierna.origen.y - pie.origen.y, tobillo = 1.9F;
            float fase = s < 0 ? ciclo : ciclo + Mth.PI, largo = (david ? 7 : 6.6F) * anda, sube = Math.max(0, Mth.sin(fase)) * (d.corre ? 5 : 3.4F) * anda;
            float x = s * (Math.abs(muslo.origen.x) + 0.2F + abierto * (1 - anda * 0.7F)), z = s * avanzado * (1 - anda * 0.6F);
            mano.set(x - Mth.cos(fase) * largo * giroX, tobillo + sube, z - Mth.cos(fase) * largo * giroZ);
            float punta = 0;
            // sentado, los pies cuelgan por debajo del asiento
            mano.y -= 7.6F * asiento;
            mano.z = Mth.lerp(asiento, mano.z, 7 + s * 0.6F);
            if (aire > 0.01F) {
                // en el aire una rodilla sube y la otra pierna se queda atrás
                mano.lerp(v.set(x * 0.8F, hombro.y - alza * (s < 0 ? 0.72F : 0.93F), s < 0 ? 2.5F : -3), aire);
                punta = 0.45F * aire;
            }
            if (recogido > 0.01F) {
                mano.lerp(v.set(x * 0.9F, hombro.y - alza * 0.55F, 3 + s), recogido);
                punta += 0.4F * recogido;
            }
            // el talón se levanta cuando el pie queda atrás
            punta += Mth.clamp((-mano.z - 3) * 0.09F, 0, 0.6F) * (1 - aire) * (1 - asiento);
            mano.y += Mth.sin(Math.min(punta, 0.6F)) * 2.2F * (1 - aire) * (1 - recogido);
            polo.set(s * (0.12F + abierto * 0.09F), 0, 1).rotateY(giro * 0.3F);
            doblar(hombro, mano, -pierna.origen.y, -pie.origen.y, polo);
            v.set(1, 0, -s * 0.12F).rotateY(giro * 0.35F);
            alinear(muslo.lugar, hombro, codo, v);
            alinear(pierna.lugar, codo, mano, v);
            pie.lugar.translation(mano).rotateY(s * (0.1F + abierto * 0.09F) * (1 - anda * 0.6F) + giro * 0.2F).rotateX(punta);
        }

        // brazo derecho: la pose dice hacia dónde y el alcance, a qué distancia del hombro queda la mano
        HermanoModelo.Hueso bD = m.hueso("brazoD"), cD = m.hueso("codoD"), mD = m.hueso("manoD"), bI = m.hueso("brazoI"), cI = m.hueso("codoI"), mI = m.hueso("manoI");
        float arriba = -cD.origen.y, abajo = -mD.origen.y, total = arriba + abajo;
        torso.lugar.transformPosition(hombro.set(bD.origen));
        torso.lugar.transformPosition(hombroI.set(bI.origen));
        giroMano.rotationZYX(-d.pose[2], -d.pose[1] + giro, d.pose[0]);
        giroMano.transform(mano.set(0, -total * alcanceD, 0)).add(hombro);
        giroMano.rotateX(muneca);
        // el Farol cuelga: no puede hundirse en el suelo
        if (d.arma == Arma.FAROL && d.suelo) mano.y = Math.max(mano.y, 15.5F);
        giroManoI.rotationZYX(-d.pose[5], -d.pose[4] + giro, d.pose[3]);
        giroManoI.transform(manoI.set(0, -total * alcanceI, 0)).add(hombroI);
        if (agarre > 0.01F) {
            // con las dos manos, el arma se sostiene ante el pecho y la izquierda se cierra más arriba en el mango
            torso.lugar.transformDirection(v.set(bI.origen.x * 0.8F, 2, 1.5F)).mul(agarre);
            mano.add(v);
            giroMano.transform(eje.set(0, 0, 1));
            for (int i = 0; i < 2; i++) {
                asidero(w);
                float falta = w.distance(hombroI) - total * 0.97F;
                if (falta <= 0) break;
                mano.add(v.set(hombroI).sub(w).normalize(Math.min(falta, 4) * agarre));
            }
            asidero(w);
            float llega = agarre * (1 - suave((w.distance(hombroI) - total) / 5));
            manoI.lerp(w, llega);
            giroManoI.slerp(giroMano, llega);
        }
        torso.lugar.transformDirection(polo.set(-0.7F, -0.75F, -0.55F));
        brazo(bD, cD, mD, hombro, mano, arriba, abajo, giroMano);
        torso.lugar.transformDirection(polo.set(0.7F, -0.75F, -0.55F));
        brazo(bI, cI, mI, hombroI, manoI, arriba, abajo, giroManoI);
        ropa(d, m, inclina, ciclo, anda);
        cara(d, m);
    }

    /** Punto del mango más cómodo para la mano izquierda, por encima de la derecha. */
    private void asidero(Vector3f r) {
        float k = Mth.clamp(v.set(hombroI).sub(mano).dot(eje), 4, 9);
        r.set(eje).mul(k).add(mano);
    }

    private void brazo(HermanoModelo.Hueso brazo, HermanoModelo.Hueso ante, HermanoModelo.Hueso palma, Vector3f desde, Vector3f hasta, float a, float b, Quaternionf giro) {
        doblar(desde, hasta, a, b, polo);
        giro.transform(v.set(1, 0, 0));
        alinear(brazo.lugar, desde, codo, v);
        alinear(ante.lugar, codo, hasta, v);
        palma.lugar.translation(hasta).rotate(giro);
    }

    /** Deja en {@code codo} la articulación entre dos huesos de largo a y b. Si no llegan, acerca el extremo. */
    private void doblar(Vector3f desde, Vector3f hasta, float a, float b, Vector3f hacia) {
        w.set(hasta).sub(desde);
        float largo = w.length(), l = Mth.clamp(largo, Math.abs(a - b) + 0.6F, (a + b) * 0.998F);
        w.div(Math.max(largo, 1e-3F));
        hasta.set(w).mul(l).add(desde);
        float x = (a * a - b * b + l * l) / (2 * l), y = Mth.sqrt(Math.max(0, a * a - x * x));
        codo.set(hacia).sub(v.set(w).mul(hacia.dot(w)));
        if (codo.lengthSquared() < 1e-4F) codo.set(0, 0, 1);
        codo.normalize(y).add(v.set(w).mul(x)).add(desde);
    }

    /** Hueso que cuelga de {@code desde} y apunta a {@code hasta}, con su lado hacia {@code lado}. */
    private void alinear(Matrix4f r, Vector3f desde, Vector3f hasta, Vector3f lado) {
        ejes.m10 = desde.x - hasta.x;
        ejes.m11 = desde.y - hasta.y;
        ejes.m12 = desde.z - hasta.z;
        Vector3f y = new Vector3f(ejes.m10, ejes.m11, ejes.m12).normalize(), x = new Vector3f(y).mul(-lado.dot(y)).add(lado);
        if (x.lengthSquared() < 1e-3F) x.set(1, 0, 0).sub(new Vector3f(y).mul(y.x));
        x.normalize();
        Vector3f z = new Vector3f(x).cross(y);
        r.set(ejes.set(x, y, z)).setTranslation(desde);
    }

    // --- Ropa y cara --------------------------------------------------------------------------

    private void muelles(Datos d, float dt) {
        float viento = d.fuerza * (0.3F + 0.35F * Math.max(0, d.haciaZ)) + (d.corre ? 0.25F : 0) + Mth.clamp(-d.subida * 1.6F, -0.2F, 1);
        if (d.movimiento.esAtaque()) viento += 0.35F * Mth.sin(Mth.clamp(d.t / Math.max(1, d.movimiento.duracion), 0, 1) * Mth.PI);
        for (float queda = Math.min(dt, 10); queda > 0; queda -= 0.5F) {
            float h = Math.min(queda, 0.5F);
            capaRapidez += ((viento - capa) * 0.12F - capaRapidez * 0.28F) * h;
            capa += capaRapidez * h;
            balanceoRapidez += ((d.fuerza * 0.25F - balanceo) * 0.3F - balanceoRapidez * 0.14F) * h;
            balanceo += balanceoRapidez * h;
        }
    }

    private void ropa(Datos d, HermanoModelo m, float inclina, float ciclo, float anda) {
        // cuánto adelanta cada muslo respecto a la cadera: empuja la tela que tiene delante o detrás
        float pD = muslo(m, "musloD", inclina), pI = muslo(m, "musloI", inclina), brisa = Mth.sin(d.edad * 0.09F) * 0.02F;
        for (int i = 1; i <= 6; i++) {
            HermanoModelo.Hueso f = m.hueso("faldon" + i);
            if (f == null) continue;
            float lado = f.origen.x, p = Math.abs(lado) < 1 ? 0 : lado < 0 ? pD : pI;
            boolean costado = Math.abs(f.origen.z) < 1;
            if (costado) f.seguir().rotateZ(lado < 0 ? -abierto * 0.05F : abierto * 0.05F).rotateX(-p * 0.45F + brisa);
            else if (f.origen.z > 0) f.seguir().rotateX(-Math.max(p, 0) * 0.85F + brisa);
            else f.seguir().rotateX(Math.max(Math.max(Math.abs(lado) < 1 ? Math.max(-pD, -pI) : -p, 0) * 0.85F, capa * 0.4F) + brisa);
        }
        seguir(m, "delantal", -Math.max(0, Math.max(pD, pI)) * 0.8F, 0);
        seguir(m, "soga", Mth.sin(ciclo) * anda * 0.25F - inclina * 0.4F + brisa, -balanceo * 0.4F);
        seguir(m, "campanilla", -Math.max(0, pI) * 0.5F + Mth.sin(ciclo * 2) * anda * 0.2F, balanceo * 0.8F);
        seguir(m, "bolsa", -Math.max(0, pD) * 0.7F + Mth.sin(ciclo * 2 + 1) * anda * 0.12F, 0);
        for (int i = 0; i < 4; i++) {
            seguir(m, "capa" + i, Math.max(0, -inclina * 0.8F) + Math.max(-0.05F, capa) * (0.85F + i % 3 * 0.12F)
                    + Mth.sin(d.edad * 0.35F + i * 1.7F) * (0.015F + capa * 0.07F), Mth.sin(d.edad * 0.21F + i) * capa * 0.05F);
        }
        for (String n : new String[] {"hombrera", "capuchaBaja"}) seguir(m, n, 0, 0);
        for (String n : new String[] {"pelo", "capucha", "parpados"}) seguir(m, n, 0, 0);
    }

    private static void seguir(HermanoModelo m, String nombre, float x, float z) {
        HermanoModelo.Hueso h = m.hueso(nombre);
        if (h != null) h.seguir().rotateX(x).rotateZ(z);
    }

    private float muslo(HermanoModelo m, String nombre, float inclina) {
        m.hueso(nombre).lugar.transformDirection(v.set(0, -1, 0));
        return (float) Mth.atan2(v.z, -v.y) + inclina * 0.4F;
    }

    private void cara(Datos d, HermanoModelo m) {
        m.hueso("parpados").visible = d.ojos == 1 || d.ojos == 0 && (d.caido || d.edad % (d.hermano == Hermano.CAMPANERO ? 91 : 67) < 2.5F);
        if (m.hueso("capucha") == null) return;
        // Daniel se cubre para pelear
        boolean cubierto = pelea > 0.5F || d.caido;
        m.hueso("capucha").visible = cubierto;
        m.hueso("pelo").visible = m.hueso("capuchaBaja").visible = !cubierto;
    }

    /** Orienta el filo. El Farol, en cambio, cuelga recto de la mano. */
    void girarArma(Arma arma, PoseStack pose) {
        if (arma == Arma.FAROL) pose.mulPose(Axis.XP.rotation(Mth.HALF_PI + ultima[0] + muneca));
        else if (ultima[8] != 0) pose.mulPose(Axis.YP.rotation(ultima[8]));
    }

    static float suave(float f) {
        f = Mth.clamp(f, 0, 1);
        return f * f * (3 - 2 * f);
    }
}
