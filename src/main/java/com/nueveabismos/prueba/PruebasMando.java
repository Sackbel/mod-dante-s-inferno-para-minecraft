package com.nueveabismos.prueba;

import com.nueveabismos.NueveAbismos;
import com.nueveabismos.client.MandoEjes;
import com.nueveabismos.client.MandoEjes.Accion;
import com.nueveabismos.client.MandoEjes.Boton;
import java.util.EnumSet;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Las cuentas del mando. Leerlo de verdad solo se puede en un juego con ventana. */
@GameTestHolder(NueveAbismos.ID)
@PrefixGameTestTemplate(false)
public final class PruebasMando {
    private PruebasMando() {}

    @GameTest(template = "vacio", batch = "mando")
    public static void zonasMuertasDelMando(GameTestHelper prueba) {
        float[] s = new float[2];
        float quieto = MandoEjes.radial(0.12F, -0.12F, MandoEjes.IZQUIERDO_DENTRO, MandoEjes.FUERA, s);
        prueba.assertTrue(quieto == 0 && s[0] == 0 && s[1] == 0, "un stick que no llega a centrarse no mueve nada");
        float poco = MandoEjes.radial(0, -0.21F, MandoEjes.IZQUIERDO_DENTRO, MandoEjes.FUERA, s);
        prueba.assertTrue(poco > 0 && poco < 0.05F && s[1] < 0, "justo fuera de la zona muerta se anda muy despacio");
        float todo = MandoEjes.radial(1, 1, MandoEjes.IZQUIERDO_DENTRO, MandoEjes.FUERA, s);
        prueba.assertTrue(todo == 1 && Math.abs(s[0] - s[1]) < 1e-6 && Math.abs(Math.hypot(s[0], s[1]) - 1) < 1e-5, "en diagonal no se corre más");
        prueba.assertTrue(MandoEjes.radial(Float.NaN, 0, 0.2F, 0.95F, s) == 0, "una lectura rota no mueve");
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "mando")
    public static void gatillosDelMando(GameTestHelper prueba) {
        prueba.assertTrue(!MandoEjes.gatillo(false, -1) && !MandoEjes.gatillo(false, -0.5F), "suelto o rozado no cuenta");
        prueba.assertTrue(MandoEjes.gatillo(false, -0.2F), "a algo más de un tercio, apretado");
        prueba.assertTrue(MandoEjes.gatillo(true, -0.5F) && !MandoEjes.gatillo(true, -0.7F), "no parpadea al aflojar");
        prueba.succeed();
    }

    @GameTest(template = "vacio", batch = "mando")
    public static void cadaBotonDelMandoHaceLoSuyo(GameTestHelper prueba) {
        prueba.assertTrue(MandoEjes.accion(Boton.X, false, false) == Accion.LIGERO, "X, ligero");
        prueba.assertTrue(MandoEjes.accion(Boton.Y, false, false) == Accion.PESADO, "Y, pesado");
        prueba.assertTrue(MandoEjes.accion(Boton.LB, false, false) == Accion.GUARDIA, "LB, guardia");
        prueba.assertTrue(MandoEjes.accion(Boton.X, true, false) == Accion.HECHIZO1 && MandoEjes.accion(Boton.Y, true, false) == Accion.HECHIZO2, "con LT, hechizos");
        var normal = EnumSet.of(Accion.NADA);
        for (Boton b : Boton.values()) {
            Accion a = MandoEjes.accion(b, false, false);
            prueba.assertTrue(a == Accion.NADA || normal.add(a), "dos botones hacen lo mismo: " + a);
        }
        var opciones = EnumSet.noneOf(Accion.class);
        for (Boton b : new Boton[] {Boton.IZQUIERDA, Boton.ARRIBA, Boton.DERECHA, Boton.ABAJO}) opciones.add(MandoEjes.accion(b, false, true));
        prueba.assertTrue(opciones.equals(EnumSet.range(Accion.OPCION1, Accion.OPCION4)), "en una decisión, la cruceta elige entre cuatro");
        prueba.succeed();
    }
}
