# Qué toca ahora

Sin destripes: este archivo se puede leer. Cada chat hace **una** pieza, la primera sin marcar, y actualiza esta lista.

Mensaje para cada chat nuevo, siempre igual:

```text
Siguiente. Tienes permiso para todo, incluido subirlo a main.
```

## Cola

| Hecha | Pieza | Modelo |
|---|---|---|
| Sí (0.17.0) | Constructor de círculos | Opus |
| Sí (0.18.0) | Círculo 1: escenario y recorrido | Opus |
| Sí (0.19.0) | Círculo 1: enemigos y peleas | Opus |
| Sí (0.20.0) | Círculo 1: los dos jefes menores (peleas 11 y 19) | Opus |
| Sí (0.21.0) | Círculo 1: escenas y conversaciones | Opus |
| Sí (0.22.0) | Círculo 1: jefe | Opus |
| Omitida | Círculo 1: repaso (recorrido completo automático, dificultad, duración, fluidez). Omitida a petición del usuario (28-12-2026) | Sonnet |
| | Añadir aquí las piezas del círculo 2, ajustadas a lo aprendido en el 1. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- El primer círculo es el nivel 11: `src/main/resources/data/nueveabismos/circulos/primero/` (destripa). Cómo se escribe: `circulos/LEEME.md`, al lado.
- Ya está entero: `PruebasRelato` y `PruebasCirculos` lo juegan zona a zona con `circulo/Automata`, que quita a los enemigos con `discard`.
- Para el repaso: la vida y el daño están en `crearAtributos` de cada enemigo; las reglas y tiempos de los jefes, en las constantes de `circulo/JefesPrimero` y de la otra clase de `circulo/` que hereda de su `Pelea`.
- Un jefe nuevo: heredar de `entidad/Jefe` y de `Pelea` en `JefesPrimero` (las fases que haga falta, entrada, cita y cámara con `Foro`). Los gigantes se dibujan a la mitad, con `escala` en su modelo.
- Los textos, en `primero/textos.txt`. `arte.py` cambia sin querer texturas y `vacio.nbt`: pasarlo sobre una copia de `resources` y traer solo `lang/`.
- Modelos nuevos: `hermanos.html` y `hermanos.js`, con `three@0.160` instalado fuera del repositorio. Al exportar cambia sin querer `escribano.png`: devolverlo.
- Para verlo: `/pelea sala`, `/solas`, `/bajar`, `/inmunes`, `/escena nombre` y `/salta paso`. En el guion, `toma 40` espera a otra toma. De modelo, `escenas11b.txt` y `remates20.txt`.
- Las pruebas se pueden pasar en dos mitades a la vez, cada una en una copia de la carpeta.

## Por comprobar al final

El usuario jugará cuando el mod esté terminado, así que nadie lo prueba a mano entre medias.

- El repaso del primer círculo se omitió: no hay recorrido automático completo de una sola vez, ni revisión de la curva de dificultad, la duración o la fluidez. Verlo en el pulido final.
- Fluidez en un PC con gráficos integrados. Aquí el prólogo va más lento que los niveles de prueba.
- Sonido de todo el juego: aquí no se oye.
- Dos PC de verdad en LAN.
- Duración del primer círculo jugando de verdad: debe pasar de 1 hora. Andando se recorren unos 2 km; el resto son peleas, escenas y tareas.
- Dificultad de las peleas y de las reglas nuevas jugando de verdad: aquí solo se comprueba que funcionan y se acaban.
- Vida, daño y tiempos de los dos combates especiales, y lo que cuesta su escena de botones con retraso de red de verdad.
- Ritmo de las escenas del primer círculo: si da tiempo a leer los subtítulos, y si las conversaciones del camino se cruzan con lo que haya que hacer.
- Una escena en la que cada pantalla enseña algo distinto: con dos PC de verdad, que acaben a la vez y que nadie vea lo del otro.
- El jefe del primer círculo: que dure de 5 a 8 minutos, que se entienda cada regla a la primera y que dé tiempo a llegar a todo con retraso de red.
