package com.nueveabismos.circulo;

import com.nueveabismos.combate.Efecto;
import com.nueveabismos.escena.Escena;
import com.nueveabismos.escena.Lectura;
import com.nueveabismos.escena.Paso;
import com.nueveabismos.escena.Paso.Boton;
import com.nueveabismos.escena.Paso.Mando;
import com.nueveabismos.escena.Vista;
import com.nueveabismos.escena.Vista.Plano;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Lo que el círculo inventado tiene en Java: un ejemplo de cada gancho. */
final class Feria {
    private Feria() {}

    static void apuntar() {
        Ganchos.escena("feria.brindis", c -> {
            Vec3 o = c.en("noria", 0, 0, 0);
            Plano p = Plano.fijo(o.add(5, 3, -6), o.add(0, 1.2, 0));
            return Escena.de("feria.brindis", Lectura.toma(p, 20, "feria.4.feriante"), Paso.aLaVez(Mando.pulsar(Boton.ACCION)).con(Vista.de(p)));
        });
        Ganchos.accion("contar", Contar::new);
        Ganchos.accion("confeti", () -> new Ganchos.Accion() {
            private int t;

            @Override
            public boolean tick(Circulo c, List<ServerPlayer> todos) {
                if (++t % 80 == 0) Efecto.en(c.mundo(), Efecto.Clase.LUZ, c.en("pozo", 0, 2, 0), 20);
                return false;
            }
        });
        // cuerdas de banderines de lado a lado
        Ganchos.adorno("banderines", (o, s) -> {
            for (int z = -8; z <= 8; z += 8) for (int x = -s.ancho; x <= s.ancho; x++) {
                int y = s.y + 7 - (int) Math.round(Math.cos(x * Math.PI / 2 / s.ancho) * 2);
                if (s.borde(s.x + x, s.z + z) <= 0) o.bloque(s.x + x, y, s.z + z, (Math.floorMod(x, 4) < 2 ? Blocks.RED_WOOL : Blocks.WHITE_WOOL).defaultBlockState());
            }
        });
    }

    private static final class Contar implements Ganchos.Accion {
        private int queda;
        @Override public void empezar(Circulo c, List<String> datos) { queda = Integer.parseInt(datos.get(0)); }
        @Override public boolean tick(Circulo c, List<ServerPlayer> todos) { return --queda <= 0; }
    }
}
