# Qué copiar para cada pieza

Sin destripes. Ir directo a estos archivos en vez de explorar. Rutas desde `src/main/java/com/nueveabismos/`; el tercer y el cuarto círculo son el modelo.

| Pieza | Partir de | Ya sirve tal cual |
|---|---|---|
| Escenario | `src/main/resources/data/nueveabismos/circulos/cuarto/`, `circulo/Cuarto.java` | órdenes y reglas de `data/nueveabismos/circulos/LEEME.md` |
| Mecánica nueva | `circulo/Acarreo.java`, `circulo/Puja.java`; de coordinarse, `circulo/Travesia.java`; algo que se pasan de mano en mano, `circulo/Candela.java`; suelo que uno crea y el otro asienta, `circulo/Ceniza.java`; algo que hay que esquivar a tiempo, `circulo/Embestida.java`; premiar la calma en vez del golpe, `circulo/Ramas.java`; que cada uno vea lo del otro y se lo diga, `circulo/Flores.java`; hacer algo por turnos, `circulo/Tronzador.java`; que uno trabaje mientras el otro lo cubre, `circulo/Saetas.java`; ir juntos o que se los lleven, `circulo/Retirada.java`; una multitud que solo se ve, `circulo/Gentio.java`; una sala en marcha, `viaje` (`circulo/Paisaje.java`); algo que se derriba, `circulo/Columna.java`; un tramo por un camino, de sigilo, con multitud o guiando a alguien (`circulo/Guia.java`), `circulo/Sigilo.java`, `circulo/Estampida.java` y `circulo/Ruta.java` | `circulo/Reglas.java`, `circulo/ReglasPalacio.java` |
| Enemigo | `entidad/Tasador.java`, `entidad/Acunado.java`; con algo que se suelta del cuerpo y queda en el mundo, `entidad/Ancla.java` y `client/AnclaModelo.java`; con algo que solo puede hacer uno de los dos, por turnos, `entidad/Relicario.java`; que cambia de bando, `entidad/Mesnadero.java`; de cuatro patas y que carga en línea, `entidad/Centauro.java` y `client/CentauroModelo.java` | `entidad/EnemigoAbismo.java` |
| Jefes menores | `circulo/JefesCuarto.java`; uno muy grande, `circulo/JefesQuinto.java` (`Foro.firme`); de varios cuerpos o con algo que solo sabe uno de los dos, `circulo/JefesSexto.java`; que embiste a donde lo llaman, o que se fija en quién hace ruido y quién se mueve, `circulo/JefesSeptimo.java` | `entidad/Jefe.java`, `entidad/JefeVarios.java`, `Pelea` en `circulo/JefesPrimero.java` |
| Escenas | `circulo/EscenasTercero.java`, `circulo/EscenasQuinto.java` y `circulo/EscenasSexto.java` (cada uno en un sitio, `aparte`); en el mismo sitio, pero uno ve y oye otra cosa, `EscenasSeptimo.bel`; con muchas preguntas y varios finales, `circulo/Confesionario.java`; el cierre, `circulo/CierreSeptimo.java` (los de antes se los dan `CierreCuarto`, `CierreQuinto` y `CierreSexto`); soltar las armas y abrazar a alguien, `Movimiento.MANOS_VACIAS` y `ABRAZAR` | `escena/Escena.java`, `escena/Paso.java` |
| Jefe | `circulo/ColosoCuarto.java`, `circulo/EscenasColoso.java`; de varios cuerpos, `circulo/BestiaTercero.java`; que cambia la sala en plena pelea, `circulo/BarqueroQuinto.java`; que mira lo que hacen los hermanos (golpear, correr, cubrirse) o trata distinto a cada uno, `circulo/PapaSexto.java`; que reta a uno solo, se tapa tras una fila de los suyos o se vence dejando de pegarle, el del séptimo (su clase, en `circulos/LEEME.md`) | `entidad/Jefe.java` |
| Pruebas | la clase `prueba/Pruebas*` de lo mismo, copiando el caso más parecido | |
| Fotos | un guion parecido de `herramientas/` | `herramientas/ver.py` |

## Al construir algo que vaya a repetirse

Hacerlo general (con sus datos en el archivo del círculo, no fijos en Java) y añadir aquí una línea.
