# Qué copiar para cada pieza

Sin destripes. Ir directo a estos archivos en vez de explorar. Rutas desde `src/main/java/com/nueveabismos/`; el tercer y el cuarto círculo son el modelo.

| Pieza | Partir de | Ya sirve tal cual |
|---|---|---|
| Escenario | `src/main/resources/data/nueveabismos/circulos/cuarto/`, `circulo/Cuarto.java` | órdenes y reglas de `data/nueveabismos/circulos/LEEME.md` |
| Mecánica nueva | `circulo/Acarreo.java`, `circulo/Puja.java` | `circulo/Reglas.java`, `circulo/ReglasPalacio.java` |
| Enemigo | `entidad/Tasador.java`, `entidad/Acunado.java` | `entidad/EnemigoAbismo.java` |
| Jefes menores | `circulo/JefesCuarto.java` | `entidad/Jefe.java`, `entidad/JefeVarios.java`, `Pelea` en `circulo/JefesPrimero.java` |
| Escenas | `circulo/EscenasTercero.java`, `circulo/CierreTercero.java` | `escena/Escena.java`, `escena/Paso.java` |
| Jefe | `circulo/BestiaTercero.java`, `circulo/EscenasBestia.java` | `entidad/Jefe.java` |
| Pruebas | la clase `prueba/Pruebas*` de lo mismo, copiando el caso más parecido | |
| Fotos | un guion parecido de `herramientas/` | `herramientas/ver.py` |

## Al construir algo que vaya a repetirse

Hacerlo general (con sus datos en el archivo del círculo, no fijos en Java) y añadir aquí una línea.
