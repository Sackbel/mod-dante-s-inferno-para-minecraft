package com.nueveabismos.client;

import static com.nueveabismos.client.ReinaModelo.animar;

import com.nueveabismos.entidad.Ancla;
import com.nueveabismos.entidad.EnemigoAbismo.Accion;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Arrastra el ancla con el brazo grande. Al lanzarla, la que vuela y la cadena son huesos sueltos que se colocan en su sitio del mundo. */
final class AnclaModelo extends OlvidadoModelo<Ancla> {
    /** De un lado a otro a ras de suelo en 1.2 s (tick 24). */
    private static final AnimationDefinition BARRIDO = animar(2.2F, false,
            "torso", "0.5 6 40 0 | 1.06 8 56 0 | 1.2 16 -34 0 | 1.6 14 -44 0", "cabeza", "1.06 0 -40 0 | 1.2 -8 26 0 | 1.6 -6 32 0",
            "brazoD", "0.5 -20 0 60 | 1.06 -16 0 80 | 1.2 -60 0 -10 | 1.6 -50 0 -30", "codoD", "1.06 -20 0 0 | 1.2 20 0 0 | 1.6 10 0 0", "ancla", "1.06 -20 0 0 | 1.2 -50 0 0 | 1.6 -44 0 0",
            "brazoI", "1.06 -30 0 -20 | 1.2 20 0 -44 | 1.6 16 0 -40", "musloD", "1.06 10 0 0 | 1.2 -24 0 0 | 1.6 -22 0 0", "piernaD", "1.2 22 0 0 | 1.6 20 0 0", "musloI", "1.06 -12 0 0 | 1.2 16 0 0 | 1.6 14 0 0");
    /** La voltea dos veces por encima de la cabeza y la descarga en 1.7 s (tick 34). */
    private static final AnimationDefinition MOLINETE = animar(3.1F, false,
            "torso", "0.4 -6 20 0 | 0.7 -10 -14 0 | 1 -10 20 0 | 1.3 -14 -14 0 | 1.55 -28 10 0 | 1.7 44 0 0 | 2.4 38 0 0", "cabeza", "1.55 14 0 0 | 1.7 -30 0 0 | 2.4 -26 0 0",
            "brazoD", "0.3 -150 0 20 | 0.55 -170 0 50 | 0.8 -165 0 -20 | 1.05 -170 0 50 | 1.3 -165 0 -20 | 1.55 -188 0 14 | 1.7 -60 0 -8 | 2.4 -52 0 -8", "codoD", "0.4 -10 0 0 | 1.55 -30 0 0 | 1.7 26 0 0 | 2.4 22 0 0", "ancla", "0.4 -70 0 0 | 1.55 -60 0 0 | 1.7 -60 0 0 | 2.4 -56 0 0",
            "brazoI", "0.6 20 0 -50 | 1.3 24 0 -56 | 1.7 30 0 -30 | 2.4 26 0 -28", "musloD", "1.55 8 0 0 | 1.7 -50 0 6 | 2.4 -46 0 6", "piernaD", "1.7 60 0 0 | 2.4 54 0 0", "musloI", "1.55 -8 0 0 | 1.7 -12 0 0 | 2.4 -10 0 0", "piernaI", "1.7 56 0 0 | 2.4 50 0 0");
    /** Coge impulso hacia atrás y la suelta en 1.3 s (tick 26). */
    private static final AnimationDefinition LANZAR = animar(1.85F, false,
            "torso", "0.4 4 40 0 | 0.8 0 -10 0 | 1.15 -16 54 0 | 1.3 30 -40 0 | 1.6 28 -46 0", "cabeza", "0.4 0 -30 0 | 1.15 6 -44 0 | 1.3 -20 30 0 | 1.6 -18 34 0",
            "brazoD", "0.4 40 0 30 | 0.8 -40 0 20 | 1.15 60 0 50 | 1.3 -110 0 0 | 1.6 -84 0 -14", "codoD", "1.15 -10 0 0 | 1.3 30 0 0 | 1.6 24 0 0", "ancla", "1.15 -60 0 0 | 1.3 -40 0 0", "brazoI", "1.15 -50 0 -20 | 1.3 34 0 -40 | 1.6 30 0 -38",
            "musloD", "1.15 16 0 0 | 1.3 -34 0 0 | 1.6 -32 0 0", "piernaD", "1.3 30 0 0 | 1.6 28 0 0", "musloI", "1.15 -20 0 0 | 1.3 22 0 0 | 1.6 20 0 0");
    /** Echado hacia atrás, a tirones y con las dos manos. */
    private static final AnimationDefinition TIRAR = animar(1.2F, true,
            "torso", "0 6 -8 0 | 0.4 -34 -4 0 | 0.6 -30 -6 0 | 1.2 6 -8 0", "cabeza", "0 -6 0 0 | 0.4 24 0 6 | 1.2 -6 0 0", "brazoD", "0 -64 0 -16 | 0.4 -40 0 -14 | 0.6 -44 0 -14 | 1.2 -64 0 -16", "brazoI", "0 -70 0 26 | 0.4 -44 0 22 | 0.6 -48 0 22 | 1.2 -70 0 26",
            "codoD", "0 14 0 0 | 0.4 -40 0 0 | 0.6 -36 0 0 | 1.2 14 0 0", "codoI", "0 20 0 0 | 0.4 -40 0 0 | 0.6 -36 0 0 | 1.2 20 0 0", "musloD", "0 -26 0 6 | 0.4 -42 0 8 | 1.2 -26 0 6", "musloI", "0 -14 0 -6 | 0.4 -34 0 -8 | 1.2 -14 0 -6", "piernaD", "0 26 0 0 | 0.4 34 0 0 | 1.2 26 0 0", "piernaI", "0 20 0 0 | 0.4 44 0 0 | 1.2 20 0 0");
    /** El tirón que la arranca, en 0.8 s (tick 16), y se la trae hasta la mano en 1.35 s (tick 27). */
    private static final AnimationDefinition ARRANCAR = animar(1.95F, false,
            "torso", "0.4 24 -10 0 | 0.7 28 -14 0 | 0.85 -38 20 0 | 1.35 -24 34 0", "cabeza", "0.7 -22 0 0 | 0.85 26 0 0 | 1.35 12 -20 0", "brazoD", "0.4 -80 0 -14 | 0.7 -92 0 -14 | 0.85 -20 0 10 | 1.35 24 0 30", "brazoI", "0.4 -84 0 24 | 0.7 -96 0 24 | 0.85 -30 0 0 | 1.35 -10 0 -30",
            "codoD", "0.7 20 0 0 | 0.85 -60 0 0 | 1.35 -20 0 0", "codoI", "0.7 24 0 0 | 0.85 -56 0 0 | 1.35 -20 0 0", "musloD", "0.7 -36 0 0 | 0.85 14 0 0 | 1.35 12 0 0", "piernaD", "0.7 30 0 0 | 0.85 10 0 0", "musloI", "0.7 10 0 0 | 0.85 -40 0 0 | 1.35 -30 0 0", "piernaI", "0.85 34 0 0 | 1.35 26 0 0");

    private static final float BLOQUE = 16 / 0.9375F, ESLABON = 12.8F;

    private final ModelPart mano, enMano, suelta;
    private final ModelPart[] cadena;

    AnclaModelo(ResourceManager recursos) {
        super("ancla", recursos);
        postura("torso", 15, 0, 0);
        postura("cabeza", -8, 0, 4);
        postura("brazoD", 10, 0, 10);
        postura("codoD", -16, 0, 0);
        postura("ancla", 58, 0, 0);
        postura("brazoI", -14, 0, -13);
        postura("codoI", -26, 0, 0);
        postura("musloD", -6, 0, 5);
        postura("piernaD", 11, 0, 0);
        postura("pieD", -5, 0, 0);
        postura("musloI", 4, 0, -5);
        postura("piernaI", 6, 0, 0);
        postura("pieI", -10, 0, 0);
        hondo = 1.7F;
        mano = hueso("manoD");
        enMano = hueso("ancla");
        suelta = hueso("clavada");
        cadena = serie("eslabon");
    }

    @Override
    protected AnimationDefinition gesto(Accion a) {
        return switch (a) {
            case ATAQUE -> BARRIDO;
            case ATAQUE_IMPARABLE -> MOLINETE;
            case CARGA -> LANZAR;
            case CONJURAR -> TIRAR;
            case ATAQUE_LARGO -> ARRANCAR;
            default -> super.gesto(a);
        };
    }

    @Override
    public void setupAnim(Ancla e, float paso, float fuerzaPaso, float edad, float giroCabeza, float inclinacion) {
        super.setupAnim(e, paso, fuerzaPaso * 0.8F, edad, giroCabeza, inclinacion);
        Vec3 donde = e.clavada();
        boolean fuera = donde != null;
        enMano.visible = !fuera;
        suelta.visible = fuera;
        for (ModelPart c : cadena) c.visible = fuera;
        if (!fuera) return;

        // del mundo al modelo, que mira hacia -z con la y hacia abajo
        float parcial = edad - e.tickCount, giro = (180 - Mth.rotLerp(parcial, e.yBodyRotO, e.yBodyRot)) * Mth.DEG_TO_RAD, s = Mth.sin(giro), c = Mth.cos(giro);
        Vec3 d = donde.subtract(e.getPosition(parcial));
        Vector3f fin = new Vector3f((float) -(d.x * c - d.z * s), (float) -d.y, (float) (d.x * s + d.z * c)).mul(BLOQUE).add(0, SUELO, 0);
        Vector3f asa = lugar(mano).transformPosition(new Vector3f(0, 4.6F, 0));

        // en el aire describe un arco; de vuelta viene a ras de suelo
        float t = e.tiempoAccion() + parcial, ida = 1, vuelta = 0;
        if (e.accion() == Accion.CARGA) ida = Mth.clamp((t - Ancla.SUELTA) / (Ancla.CAE - Ancla.SUELTA), 0, 1);
        if (e.accion() == Accion.ATAQUE_LARGO) vuelta = Mth.clamp((t - Ancla.VUELVE) / (Ancla.LLEGA - Ancla.VUELVE), 0, 1);
        float haciaElla = (float) Mth.atan2(fin.x - asa.x, fin.z - asa.z), clava = ida * (1 - Math.min(1, vuelta * 5));
        // clavada, las uñas quedan bajo tierra y la caña se inclina hacia quien tira
        Vector3f punta = new Vector3f(fin).add(-Mth.sin(haciaElla) * 6 * clava, -17 * clava - 4 * (1 - clava), -Mth.cos(haciaElla) * 6 * clava);
        if (ida < 1) {
            asa.lerp(punta, ida, punta);
            punta.y -= Mth.sin(ida * Mth.PI) * 26;
        } else if (vuelta > 0) punta.lerp(new Vector3f(asa.x, SUELO - 6, asa.z), vuelta);
        float tiembla = e.tirando() ? Mth.sin(edad * 1.9F) * 0.03F : 0;
        suelta.setPos(punta.x, punta.y, punta.z);
        suelta.setRotation(ida < 1 ? -1.5F + ida * 1.8F : Mth.lerp(clava, 1.5F, 0.32F) + tiembla, haciaElla, 0);

        // la cadena: tirante mientras tira y con comba el resto
        float comba = e.tirando() || vuelta > 0 ? 1.5F : 10, largo = asa.distance(punta), estira = Math.max(0.12F, largo / cadena.length / ESLABON) * 1.06F;
        for (int i = 0; i < cadena.length; i++) {
            float f0 = i / (float) cadena.length, f1 = (i + 1) / (float) cadena.length;
            float x0 = Mth.lerp(f0, asa.x, punta.x), y0 = Mth.lerp(f0, asa.y, punta.y) + comba * 4 * f0 * (1 - f0), z0 = Mth.lerp(f0, asa.z, punta.z);
            float x1 = Mth.lerp(f1, asa.x, punta.x), y1 = Mth.lerp(f1, asa.y, punta.y) + comba * 4 * f1 * (1 - f1), z1 = Mth.lerp(f1, asa.z, punta.z);
            ModelPart q = cadena[i];
            q.setPos((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2);
            q.setRotation((float) -Mth.atan2(y1 - y0, Mth.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0))), (float) Mth.atan2(x1 - x0, z1 - z0), 0);
            q.zScale = estira;
        }
    }
}
