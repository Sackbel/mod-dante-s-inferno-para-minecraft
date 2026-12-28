package com.nueveabismos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nueveabismos.combate.Arma;
import com.nueveabismos.combate.Movimiento;
import com.nueveabismos.combate.Paquetes;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Poses del jugador por fotogramas clave, mezcladas con la animación normal del juego. */
public final class AnimacionJugador {
    private static final float MEZCLA = 1.5F;
    private static final int N = 9;
    private static final Map<Integer, Anim> ACTIVAS = new HashMap<>();
    private static final EnumMap<Movimiento, float[][]> CLAVES = new EnumMap<>(Movimiento.class);

    private static final class Anim {
        Movimiento movimiento = Movimiento.NINGUNO;
        float rapidez = 1, inicio, angulo, pausaDesde = -1, pausa;
        /** Pose mostrada en el último fotograma y pose de la que parte la mezcla. */
        final float[] ultima = new float[N];
        float[] origen;

        float tiempo(float edad) {
            if (pausaDesde >= 0) {
                if (edad < pausaDesde + pausa) return Math.max(0, pausaDesde - inicio) * rapidez;
                inicio += pausa;
                pausaDesde = -1;
            }
            return Math.max(0, edad - inicio) * rapidez;
        }
    }

    // tick | brazo derecho x,y,z | brazo izquierdo x,y,z | torso giro, inclinación | giro del filo
    static {
        CLAVES.put(Movimiento.LIGERO1, new float[][] {
                {0, -30, 0, 28, -42, 22, 0, 52, 2, 90}, {1.5F, -26, 0, 38, -45, 25, 0, 68, 2, 90},
                {3.4F, -12, 0, 2, -42, 20, 0, -52, 16, 90}, {6, -14, 0, 0, -40, 15, 0, -64, 12, 90},
                {11, -20, 0, 0, -20, 5, 0, -25, 3, 45}});
        CLAVES.put(Movimiento.LIGERO2, new float[][] {
                {0, -18, 0, 0, -45, 15, 0, -60, 8, -90}, {1.5F, -20, 0, 0, -45, 15, 0, -72, 8, -90},
                {3.4F, -12, 0, 10, -42, 20, 0, 50, 16, -90}, {6, -16, 0, 22, -42, 20, 0, 66, 12, -90},
                {11, -22, 0, 5, -20, 5, 0, 25, 3, -45}});
        CLAVES.put(Movimiento.LIGERO3, new float[][] {
                {0, -80, 0, 40, -60, 25, 0, 50, -4, 60}, {2, -125, 0, 48, -80, 30, 0, 72, -10, 55},
                {4.4F, -30, 0, -8, -45, 20, 0, -56, 24, 70}, {8, -20, 0, -10, -35, 15, 0, -66, 20, 70},
                {13, -20, 0, 0, -20, 5, 0, -25, 4, 35}});
        CLAVES.put(Movimiento.LIGERO4, new float[][] {
                {0, -90, 0, 5, -90, 25, 0, -10, -5, 0}, {4.5F, -186, 0, 8, -174, 22, 0, 8, -22, 0},
                {7.3F, -40, 0, 0, -44, 28, 0, 0, 32, 0}, {13, -30, 0, 0, -34, 28, 0, 0, 34, 0},
                {20, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.CORRIENDO, new float[][] {
                {0, -20, 0, 30, -40, 25, 0, 50, 14, 90}, {3, -14, 0, 44, -45, 28, 0, 82, 22, 90},
                {5.4F, -22, 0, 0, -45, 20, 0, -60, 26, 90}, {10, -30, 0, -6, -40, 15, 0, -78, 20, 90},
                {17, -20, 0, 0, -15, 0, 0, -15, 3, 45}});
        CLAVES.put(Movimiento.CONTRAATAQUE, new float[][] {
                {0, -100, 0, 45, -70, 25, 0, 60, -8, 80}, {2, -70, 0, 50, -60, 28, 0, 84, 2, 90},
                {4.4F, -12, 0, -4, -42, 20, 0, -66, 28, 90}, {10, -14, 0, -8, -36, 15, 0, -80, 26, 90},
                {18, -20, 0, 0, -15, 0, 0, -10, 4, 45}});
        CLAVES.put(Movimiento.PESADO, new float[][] {
                {0, -80, 0, 15, -80, 25, 0, 20, -5, 0}, {6.5F, -192, 0, 14, -176, 20, 0, 30, -24, 0},
                {9.3F, -38, 0, -4, -42, 28, 0, -12, 34, 0}, {15, -26, 0, -4, -30, 28, 0, -14, 36, 0},
                {21, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.FINAL_LENTO, new float[][] {
                {0, -60, 0, 30, -70, 25, 0, 50, 0, 40}, {7, -198, 0, 16, -182, 20, 0, 48, -28, 0},
                {10.3F, -30, 0, -6, -36, 28, 0, -20, 40, 0}, {17, -24, 0, -6, -30, 28, 0, -24, 42, 0},
                {24, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.BARRIDO, new float[][] {
                {0, -20, 0, 10, -42, 20, 0, 40, 8, 90}, {5, -10, 0, 50, -48, 28, 0, 96, 14, 90},
                {7.4F, -14, 0, 0, -44, 20, 0, -50, 22, 90}, {12, -16, 0, -10, -38, 15, 0, -92, 18, 90},
                {20, -20, 0, 0, -15, 0, 0, -10, 3, 45}});
        CLAVES.put(Movimiento.ASCENDENTE, new float[][] {
                {0, -20, 0, 0, -40, 20, 0, -30, 20, 180}, {5, 25, 0, 10, -30, 25, 0, 40, 38, 180},
                {7.4F, -110, 0, 5, -100, 25, 0, -10, 0, 180}, {12, -175, 0, 0, -150, 20, 0, -24, -20, 180},
                {21, -20, 0, 0, -10, 0, 0, 0, 0, 0}});
        CLAVES.put(Movimiento.EMPUJON, new float[][] {
                {0, -78, -35, -20, -82, 38, 0, 10, 8, 90}, {1.5F, -50, -30, -10, -50, 38, 0, 22, -6, 90},
                {3.3F, -92, -28, -10, -94, 30, 0, -14, 26, 90}, {7, -90, -28, -10, -90, 30, 0, -10, 22, 90},
                {12, -40, 0, 0, -30, 10, 0, 0, 4, 60}});
        CLAVES.put(Movimiento.LANZAR, new float[][] {
                {0, -70, 0, 20, -50, 0, 0, 30, 0, 45}, {3.5F, -190, 0, 30, -80, 0, 0, 58, -14, 90},
                {5.4F, -70, 0, -5, 10, 0, 0, -40, 26, 90}, {9, -40, 0, -10, 20, 0, 0, -46, 22, 90},
                {13, -10, 0, 0, 0, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.ATRAPAR, new float[][] {
                {0, -95, 0, 10, -10, 0, 0, -20, 0, 0}, {2, -100, 0, 35, -10, 0, 0, 34, -8, 60}, {8, -20, 0, 0, -10, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.PUNO1, new float[][] {
                {0, -60, 0, 10, -70, 0, 0, 24, 4, 0}, {1.3F, -40, 0, 20, -75, 0, 0, 40, 4, 0},
                {3.3F, -92, -6, 0, -50, 0, -10, -46, 14, 0}, {9, -40, 0, 0, -50, 0, 0, -10, 4, 0}});
        CLAVES.put(Movimiento.PUNO2, new float[][] {
                {0, -70, 0, 0, -60, 0, -10, -24, 4, 0}, {1.3F, -75, 0, 0, -40, 0, -20, -44, 4, 0},
                {3.3F, -50, 0, 10, -92, 6, 0, 46, 14, 0}, {9, -50, 0, 0, -40, 0, 0, 10, 4, 0}});
        CLAVES.put(Movimiento.PUNO3, new float[][] {
                {0, -50, 0, 10, -70, 0, 0, 20, 10, 0}, {2.6F, 20, 0, 10, -70, 0, 0, 46, 26, 0},
                {5.3F, -135, 0, 0, -40, 0, -10, -34, -8, 0}, {9, -150, 0, 0, -30, 0, -10, -36, -12, 0},
                {14, -20, 0, 0, -20, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.PUNO_FUERTE, new float[][] {
                {0, -80, 0, 15, -80, 0, -15, 10, -4, 0}, {4.8F, -180, 0, 14, -180, 0, -14, 0, -26, 0},
                {7.3F, -55, -14, 0, -55, 14, 0, 0, 38, 0}, {12, -45, -14, 0, -45, 14, 0, 0, 38, 0},
                {18, -10, 0, 0, -10, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.FURIA, new float[][] {
                {0, -30, 0, 10, -30, 0, -10, 0, 14, 0}, {4, -50, 0, 0, -50, 0, 0, 0, 34, 0},
                {7, -30, 0, 85, -30, 0, -85, 0, -24, 0}, {12, -34, 0, 80, -34, 0, -80, 0, -22, 0},
                {16, -20, 0, 5, -10, 0, -5, 0, 0, 0}});
        CLAVES.put(Movimiento.CARGANDO, new float[][] {
                {0, -40, 0, 20, -40, 20, 0, 30, 4, 90}, {12, -48, 0, 42, -55, 30, 0, 74, 16, 90},
                {60, -50, 0, 46, -55, 30, 0, 80, 18, 90}});
        CLAVES.put(Movimiento.CARGADO, new float[][] {
                {0, -48, 0, 42, -55, 30, 0, 70, 14, 90}, {4, -16, 0, 25, -50, 20, 0, 20, 12, 90},
                {14, -14, 0, 10, -50, 15, 0, -30, 12, 90}, {24, -22, 0, 0, -15, 0, 0, 0, 2, 45}});
        CLAVES.put(Movimiento.CARGADO2, new float[][] {
                {0, -14, 0, 10, -50, 15, 0, -30, 12, 90}, {5, -14, 0, 20, -50, 18, 0, 10, 14, 90},
                {12, -14, 0, 6, -48, 15, 0, -40, 12, 90}, {22, -22, 0, 0, -15, 0, 0, 0, 2, 45}});
        CLAVES.put(Movimiento.PASO, new float[][] {
                {0, -30, 0, 15, -30, 10, -10, 0, 10, 0}, {2, -42, 0, 25, -40, 15, -25, 0, 20, 30}, {7, -22, 0, 5, -10, 0, -5, 0, 4, 0}});
        CLAVES.put(Movimiento.ESQUIVA, new float[][] {
                {0, -30, 0, 10, -30, 0, -10, 0, 10, 0}, {3, -75, 0, 0, -75, 0, 0, 0, 34, 0},
                {7, -70, 0, 0, -70, 0, 0, 0, 34, 0}, {11, -20, 0, 5, -10, 0, -5, 0, 6, 0}});
        CLAVES.put(Movimiento.BLOQUEO, new float[][] {
                {0, -60, -20, -10, -60, 25, 0, 0, 4, 90}, {2, -78, -35, -20, -82, 38, 0, 10, 8, 90}});
        CLAVES.put(Movimiento.PARRY, new float[][] {
                {0, -78, -35, -20, -82, 38, 0, 10, 8, 90}, {2, -110, 20, 40, -70, 20, 0, 48, -6, 90},
                {9, -45, 0, 15, -30, 10, 0, 20, 0, 60}});
        CLAVES.put(Movimiento.REMATE, new float[][] {
                {0, -60, 0, 10, -60, 25, 0, 20, 4, 0}, {7, -100, 0, 25, -100, 25, 0, 34, -4, 0},
                {15, -188, 0, 10, -180, 18, 0, 10, -20, 0}, {19, -35, 0, 0, -38, 28, 0, 0, 34, 0},
                {27, -30, 0, 0, -34, 28, 0, 0, 34, 0}, {34, -20, 0, 0, -10, 0, 0, 0, 0, 0}});
    }

    static {
        // el arma baja a un lado, la mano libre se alza y se abre
        CLAVES.put(Movimiento.CONJURO, new float[][] {
                {0, -20, 0, 14, -40, 0, -10, 10, 6, 0}, {5, -10, 0, 34, -70, 0, 20, 34, 14, 30},
                {8.3F, -14, 0, 30, -128, 0, -16, -22, -8, 30}, {13, -14, 0, 26, -120, 0, -18, -18, -6, 30}, {20, -20, 0, 0, -10, 0, 0, 0, 0, 0}});
    }

    // El Badajo pesa: más recogida atrás, el torso acompaña y la vuelta es lenta
    static {
        CLAVES.put(Movimiento.BADAJO1, new float[][] {
                {0, -40, 0, 30, -60, 24, 0, 55, 0, 90}, {3, -34, 0, 48, -62, 30, 0, 92, -4, 90},
                {5.4F, -24, 0, 0, -50, 22, 0, -48, 24, 90}, {9, -20, 0, -6, -46, 18, 0, -80, 20, 90},
                {16, -30, 0, 0, -30, 10, 0, -30, 6, 45}});
        CLAVES.put(Movimiento.BADAJO2, new float[][] {
                {0, -24, 0, 0, -50, 18, 0, -76, 14, -90}, {3, -30, 0, -8, -54, 20, 0, -96, 4, -90},
                {5.4F, -22, 0, 12, -50, 24, 0, 48, 24, -90}, {9, -24, 0, 26, -50, 24, 0, 80, 18, -90},
                {16, -30, 0, 8, -30, 10, 0, 30, 6, -45}});
        CLAVES.put(Movimiento.BADAJO3, new float[][] {
                {0, -90, 0, 14, -90, 25, 0, 24, 0, 0}, {8, -204, 0, 12, -190, 20, 0, 18, -32, 0},
                {11.3F, -30, 0, 0, -36, 28, 0, 0, 44, 0}, {19, -26, 0, 0, -32, 28, 0, 0, 46, 0},
                {27, -30, 0, 0, -20, 8, 0, 0, 6, 0}});
        CLAVES.put(Movimiento.BADAJO_CORRIENDO, new float[][] {
                {0, -60, 0, 20, -70, 24, 0, 30, 10, 0}, {5, -196, 0, 14, -184, 20, 0, 34, -22, 0},
                {8.3F, -28, 0, 0, -36, 28, 0, -10, 44, 0}, {15, -24, 0, 0, -32, 28, 0, -10, 46, 0},
                {23, -30, 0, 0, -20, 8, 0, 0, 6, 0}});
        CLAVES.put(Movimiento.BADAJO_CONTRA, new float[][] {
                {0, -90, 0, 45, -76, 25, 0, 60, -8, 80}, {3.5F, -60, 0, 54, -64, 30, 0, 98, 0, 90},
                {6.4F, -26, 0, -4, -48, 22, 0, -64, 32, 90}, {13, -22, 0, -10, -42, 18, 0, -90, 28, 90},
                {23, -30, 0, 0, -20, 8, 0, -10, 6, 45}});
        CLAVES.put(Movimiento.ONDA, new float[][] {
                {0, -60, 0, 24, -80, 25, 0, 40, 4, 0}, {8, -210, 0, 16, -194, 20, 0, 40, -36, 0},
                {11.3F, -24, 0, 0, -30, 28, 0, -8, 52, 0}, {20, -22, 0, 0, -28, 28, 0, -8, 52, 0},
                {27, -30, 0, 0, -20, 8, 0, 0, 6, 0}});
        CLAVES.put(Movimiento.BATAZO, new float[][] {
                {0, -30, 0, 26, -56, 26, 0, 70, 8, 90}, {6.5F, -44, 0, 60, -70, 34, 0, 118, 4, 90},
                {9.4F, -48, 0, 4, -62, 24, 0, -40, 14, 90}, {15, -70, 0, -14, -56, 16, 0, -104, 4, 90},
                {24, -30, 0, 0, -20, 8, 0, -10, 6, 45}});
        CLAVES.put(Movimiento.BADAJO_CARGADO, new float[][] {
                {0, -50, 0, 40, -60, 30, 0, 60, 16, 60}, {5, -170, 0, 10, -164, 22, 0, 10, -16, 0},
                {10, -208, 0, 10, -196, 20, 0, 0, -36, 0}, {13.3F, -20, 0, 0, -26, 28, 0, 0, 56, 0},
                {23, -20, 0, 0, -26, 28, 0, 0, 56, 0}, {31, -30, 0, 0, -20, 8, 0, 0, 6, 0}});
        CLAVES.put(Movimiento.CAMPANADA, new float[][] {
                {0, -50, 0, 14, -60, 22, 0, 16, 8, 0}, {5, -165, 0, 10, -165, 14, 0, 0, -18, 0},
                {8, -176, 0, 10, -172, 14, 0, 0, -24, 0}, {10.4F, -86, 0, 0, -90, 24, 0, 0, 18, 0},
                {12, -100, 0, 0, -100, 24, 0, 0, 10, 0}, {14, -88, 0, 0, -92, 24, 0, 0, 16, 0},
                {19, -92, 0, 0, -94, 24, 0, 0, 12, 0}, {26, -30, 0, 0, -20, 8, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.LEVANTAR, new float[][] {
                {0, -40, 0, 0, -40, 0, 0, 0, 30, 0}, {5, -52, -16, 0, -52, 16, 0, 0, 58, 0},
                {30, -60, -20, 0, -46, 20, 0, 8, 62, 0}, {60, -52, -16, 0, -58, 16, 0, -8, 56, 0}});
        CLAVES.put(Movimiento.BALANCEO, new float[][] {
                {0, -120, 0, 0, -60, 0, 0, 0, 4, 0}, {3, -178, 0, 6, -168, 10, 0, 0, 6, 0}, {4, -178, 0, 6, -168, 10, 0, 0, 6, 0}});
    }

    // El Farol se tiende hacia el enemigo; el Arco se sostiene al frente y la otra mano tensa la cuerda
    static {
        CLAVES.put(Movimiento.FAROL1, new float[][] {
                {0, -50, 0, 15, -20, 0, -5, 20, 0, 0}, {2, -30, 0, 34, -30, 0, -10, 40, -4, 0},
                {4.2F, -98, 0, -6, -10, 0, -14, -34, 12, 0}, {8, -92, 0, -4, -10, 0, -10, -30, 10, 0}, {12, -50, 0, 6, -10, 0, 0, -8, 2, 0}});
        CLAVES.put(Movimiento.FAROL2, new float[][] {
                {0, -70, 0, -10, -20, 0, -5, -30, 2, 0}, {2, -60, -30, -16, -30, 0, -10, -48, -2, 0},
                {4.2F, -98, 10, 14, -10, 0, -14, 28, 12, 0}, {8, -92, 8, 10, -10, 0, -10, 24, 10, 0}, {12, -50, 0, 6, -10, 0, 0, 6, 2, 0}});
        CLAVES.put(Movimiento.FAROL3, new float[][] {
                {0, -70, 0, 10, -60, 0, -10, 10, 0, 0}, {3.5F, -150, 0, 20, -120, 0, -20, 16, -16, 0},
                {6.3F, -84, 0, 0, -84, 0, 0, 0, 24, 0}, {12, -80, 0, 0, -70, 0, 0, 0, 20, 0}, {18, -50, 0, 6, -10, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.FAROL_PESADO, new float[][] {
                {0, -50, 0, 15, -40, 0, -5, 20, 6, 0}, {8, -20, 0, 40, -70, 30, 0, 66, 4, 0},
                {11.3F, -104, 0, -4, -20, 0, -20, -40, 22, 0}, {19, -98, 0, -4, -20, 0, -16, -44, 20, 0}, {26, -50, 0, 6, -10, 0, 0, -6, 2, 0}});
        CLAVES.put(Movimiento.FAROL_CARGADO, new float[][] {
                {0, -60, 0, 20, -50, 0, -20, 10, 10, 0}, {7, -40, 0, 10, -40, 0, -10, 0, 30, 0},
                {10.3F, -176, 0, 14, -150, 0, -30, 0, -16, 0}, {18, -172, 0, 12, -140, 0, -30, 0, -14, 0}, {26, -50, 0, 6, -10, 0, 0, 0, 2, 0}});
        CLAVES.put(Movimiento.FAROL_DEJAR, new float[][] {
                {0, -60, 0, 0, -20, 0, 0, 0, 14, 0}, {7, -52, -8, 0, -40, 0, 0, 0, 56, 0}, {10, -48, -8, 0, -40, 0, 0, 0, 60, 0}, {18, -20, 0, 0, -10, 0, 0, 0, 4, 0}});
        CLAVES.put(Movimiento.FAROL_CERCA, new float[][] {
                {0, -40, 0, 30, -30, 0, -5, 40, 2, 0}, {2, -50, 0, 50, -34, 0, -8, 64, 0, 0},
                {4.4F, -76, 0, -6, -20, 0, -14, -50, 18, 0}, {8, -70, 0, -10, -16, 0, -10, -58, 14, 0}, {14, -50, 0, 6, -10, 0, 0, -6, 2, 0}});
        CLAVES.put(Movimiento.ARCO1, new float[][] {
                {0, -84, -10, 0, -84, 40, 0, -20, 2, 0}, {3.6F, -90, -40, 0, -88, 6, 0, -46, 2, 0},
                {4.4F, -92, -42, 0, -84, -34, 0, -48, 0, 0}, {8, -88, -36, 0, -60, -20, 0, -40, 2, 0}, {13, -60, -10, 0, -40, 10, 0, -14, 2, 0}});
        CLAVES.put(Movimiento.ARCO2, CLAVES.get(Movimiento.ARCO1));
        CLAVES.put(Movimiento.ARCO3, new float[][] {
                {0, -84, -20, 10, -84, 36, 0, -30, 0, 0}, {6.4F, -90, -44, 26, -88, 0, 0, -56, -6, 0},
                {7.4F, -94, -46, 26, -80, -44, 0, -60, -8, 0}, {13, -86, -36, 14, -60, -20, 0, -44, 0, 0}, {19, -60, -10, 0, -40, 10, 0, -14, 2, 0}});
        CLAVES.put(Movimiento.ARCO_PESADO, new float[][] {
                {0, -70, -10, 0, -70, 36, 0, -20, 8, 0}, {10, -98, -44, 0, -96, -4, 0, -58, -12, 0},
                {12.3F, -88, -48, 0, -70, -60, 0, -66, 6, 0}, {20, -84, -40, 0, -60, -30, 0, -54, 6, 0}, {27, -60, -10, 0, -40, 10, 0, -14, 2, 0}});
        CLAVES.put(Movimiento.ARCO_CARGADO, new float[][] {
                {0, -90, -44, 0, -90, -2, 0, -58, -4, 0}, {4, -90, -44, 0, -90, -6, 0, -60, -6, 0},
                {5.4F, -84, -50, 0, -64, -70, 0, -72, 8, 0}, {16, -84, -42, 0, -56, -40, 0, -60, 6, 0}, {24, -60, -10, 0, -40, 10, 0, -14, 2, 0}});
        CLAVES.put(Movimiento.LLUVIA, new float[][] {
                {0, -80, -10, 0, -80, 36, 0, -20, 0, 0}, {9, -150, -40, 0, -146, -4, 0, -50, -24, 0},
                {11.3F, -156, -44, 0, -120, -50, 0, -56, -28, 0}, {19, -140, -36, 0, -80, -20, 0, -44, -18, 0}, {27, -60, -10, 0, -40, 10, 0, -14, 2, 0}});
        CLAVES.put(Movimiento.ARCO_CERCA, new float[][] {
                {0, -60, 0, 30, -60, 20, 0, 40, 2, 90}, {2, -56, 0, 46, -60, 24, 0, 66, 0, 90},
                {4.4F, -40, 0, 0, -50, 20, 0, -48, 18, 90}, {8, -36, 0, -8, -44, 16, 0, -58, 14, 90}, {14, -50, 0, 0, -30, 10, 0, -10, 2, 30}});
    }

    /** Mientras se carga, el Arco se tensa y el Farol se alza. */
    private static final float[][] TENSAR = {
            {0, -80, -10, 0, -80, 38, 0, -20, 2, 0}, {12, -90, -44, 0, -90, -2, 0, -58, -4, 0}, {60, -90, -44, 0, -90, -4, 0, -60, -5, 0}};
    private static final float[][] ALZAR = {
            {0, -60, 0, 10, -30, 0, -10, 10, 4, 0}, {12, -110, 0, 20, -70, 0, -20, 20, 14, 0}, {60, -114, 0, 20, -74, 0, -20, 22, 16, 0}};

    private static float[][] claves(Player j, Movimiento m) {
        Arma a = m == Movimiento.CARGANDO ? Arma.de(j) : null;
        return a == Arma.ARCO ? TENSAR : a == Arma.FAROL ? ALZAR : CLAVES.get(m);
    }

    private AnimacionJugador() {}

    static void iniciar(Player j, Movimiento m, float angulo, float rapidez) {
        Anim a = ACTIVAS.computeIfAbsent(j.getId(), i -> new Anim());
        a.movimiento = m;
        a.angulo = angulo;
        a.rapidez = rapidez;
        a.inicio = j.tickCount;
        a.pausaDesde = -1;
        a.origen = a.ultima.clone();
    }

    /** Congela la animación un instante al golpear, para que se note el peso. */
    static void pausar(Player j, Paquetes.Fuerza fuerza, float parcial) {
        Anim a = ACTIVAS.get(j.getId());
        if (a == null || a.pausaDesde >= 0) return;
        a.pausaDesde = j.tickCount + parcial;
        a.pausa = switch (fuerza) { case LEVE -> 1.6F; case BLOQUEADO -> 1; case FUERTE -> 3; case PARRY -> 3; case REMATE -> 4.5F; case COMBINADO -> 5; };
    }

    static Movimiento movimiento(Player j) {
        Anim a = ACTIVAS.get(j.getId());
        return a == null ? Movimiento.NINGUNO : a.movimiento;
    }

    static float tiempo(Player j) {
        Anim a = ACTIVAS.get(j.getId());
        return a == null ? 0 : a.tiempo(j.tickCount);
    }

    static void limpiar() { ACTIVAS.clear(); }

    public static void aplicar(Player j, PlayerModel<?> m, float edad) {
        Anim a = ACTIVAS.computeIfAbsent(j.getId(), i -> new Anim());
        float[] normal = {m.rightArm.xRot, m.rightArm.yRot, m.rightArm.zRot, m.leftArm.xRot, m.leftArm.yRot,
                m.leftArm.zRot, m.body.yRot, m.body.xRot, 0};
        // el juego no restaura esta coordenada por su cuenta
        m.rightLeg.x = -1.9F;
        m.leftLeg.x = 1.9F;
        float t = a.tiempo(edad);
        float[] pose = normal;
        if (a.movimiento != Movimiento.NINGUNO) {
            pose = muestrear(claves(j, a.movimiento), t);
        } else if (a.origen == null || t >= MEZCLA * 3) {
            a.origen = null;
            System.arraycopy(normal, 0, a.ultima, 0, N);
            return;
        }
        float mezcla = a.origen == null ? 1 : suave(t / (a.movimiento == Movimiento.NINGUNO ? MEZCLA * 3 : MEZCLA));
        for (int i = 0; i < N; i++) {
            a.ultima[i] = a.origen == null ? pose[i] : Mth.lerp(mezcla, a.origen[i], pose[i]);
        }
        float[] p = a.ultima;
        float giro = p[6];
        m.rightArm.setRotation(p[0], p[1] + giro, p[2]);
        m.leftArm.setRotation(p[3], p[4] + giro, p[5]);
        m.body.yRot = giro;
        m.body.xRot = p[7];
        m.rightArm.z = Mth.sin(giro) * 5;
        m.rightArm.x = -Mth.cos(giro) * 5;
        m.leftArm.z = -Mth.sin(giro) * 5;
        m.leftArm.x = Mth.cos(giro) * 5;
        // las piernas siguen a la cadera, que se desplaza cuando el torso se inclina y gira a la vez
        float hundir = 12 * Mth.sin(p[7]);
        float cx = hundir * Mth.sin(giro), cz = hundir * Mth.cos(giro);
        m.rightLeg.x = -1.9F + cx;
        m.leftLeg.x = 1.9F + cx;
        m.rightLeg.z = m.leftLeg.z = cz;
        m.rightLeg.y = m.leftLeg.y = 12 * Mth.cos(p[7]) + 0.7F;
        if (a.movimiento == Movimiento.ESQUIVA) {
            m.rightLeg.xRot = -1.1F;
            m.leftLeg.xRot = -0.8F;
        } else if (a.movimiento == Movimiento.BALANCEO) {
            float vaiven = Mth.sin(edad * 0.18F) * 0.2F;
            m.rightLeg.xRot = 0.25F + vaiven;
            m.leftLeg.xRot = -0.15F + vaiven;
        } else if (a.movimiento == Movimiento.LEVANTAR) {
            m.rightLeg.xRot = 0.5F;
            m.leftLeg.xRot = -0.9F;
        } else if (a.movimiento.esAtaque() && j.walkAnimation.speed() < 0.3F) {
            m.rightLeg.xRot = 0.35F;
            m.leftLeg.xRot = -0.35F;
        }
        m.jacket.copyFrom(m.body);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightPants.copyFrom(m.rightLeg);
        m.leftPants.copyFrom(m.leftLeg);
    }

    private static float[] muestrear(float[][] c, float t) {
        int i = 1;
        while (i < c.length - 1 && t > c[i][0]) i++;
        float f = suave((t - c[i - 1][0]) / (c[i][0] - c[i - 1][0]));
        float[] r = new float[N];
        for (int k = 0; k < N; k++) r[k] = Mth.lerp(f, c[i - 1][k + 1], c[i][k + 1]) * Mth.DEG_TO_RAD;
        return r;
    }

    private static float suave(float f) {
        f = Mth.clamp(f, 0, 1);
        return f * f * (3 - 2 * f);
    }

    /** Voltereta de la esquiva y giro completo del ataque cargado. */
    public static void girarCuerpo(Player j, PoseStack pose, float edad) {
        Anim a = ACTIVAS.get(j.getId());
        if (a == null) return;
        float t = a.tiempo(edad);
        if (a.movimiento == Movimiento.PASO) {
            pose.mulPose(Axis.YP.rotationDegrees(-a.angulo));
            pose.mulPose(Axis.XP.rotationDegrees(-15 * Mth.sin(Mth.clamp(t / 7, 0, 1) * Mth.PI)));
            pose.mulPose(Axis.YP.rotationDegrees(a.angulo));
        } else if (a.movimiento == Movimiento.ESQUIVA) {
            float f = suave(t / 9);
            float centro = 0.75F;
            pose.translate(0, centro - 0.35F * Mth.sin(f * Mth.PI), 0);
            pose.mulPose(Axis.YP.rotationDegrees(-a.angulo));
            pose.mulPose(Axis.XP.rotationDegrees(-360 * f));
            pose.mulPose(Axis.YP.rotationDegrees(a.angulo));
            pose.translate(0, -centro, 0);
        } else if (a.movimiento == Movimiento.BADAJO_CARGADO) {
            // salta antes de aplastar
            pose.translate(0, 1.1F * Mth.sin(Mth.clamp((t - 3) / 10, 0, 1) * Mth.PI), 0);
        } else if (a.movimiento == Movimiento.CARGADO) {
            pose.mulPose(Axis.YP.rotationDegrees(360 * suave((t - 3) / 11)));
        } else if (a.movimiento == Movimiento.CARGADO2) {
            pose.mulPose(Axis.YP.rotationDegrees(360 * suave(t / 11)));
        }
    }

    public static void girarArma(Player j, PoseStack pose) {
        Anim a = ACTIVAS.get(j.getId());
        if (a != null && Arma.de(j) == Arma.FAROL) {
            // cuelga de la mano: compensa la inclinación del brazo y del torso
            pose.mulPose(Axis.XP.rotation(Mth.HALF_PI + a.ultima[0]));
        } else if (a != null && a.ultima[8] != 0) pose.mulPose(Axis.YP.rotation(a.ultima[8]));
    }
}
