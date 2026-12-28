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
| | Círculo 1: escenas y conversaciones | Opus |
| | Círculo 1: jefe | Opus |
| | Círculo 1: repaso (recorrido completo automático, dificultad, duración, fluidez) | Sonnet |
| | Añadir aquí las piezas del círculo 2, ajustadas a lo aprendido en el 1. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- El primer círculo es el nivel 11: `src/main/resources/data/nueveabismos/circulos/primero/` (destripa). Cómo se escribe: `circulos/LEEME.md`, al lado.
- En `primero/zonas.txt`, `# ESCENA` marca dónde van las citas y decisiones. Las `charla` están sin poner. Falta la `# PELEA` 20 (jefe).
- Escenas de ejemplo: `circulo/JefesPrimero.java` (`Foro` pone cámara y hermanos alrededor de un punto) y `juego/EscenasPrologo.java`. Los textos, en `primero/textos.txt`; después, `arte.py`.
- `arte.py` cambia sin querer texturas y `vacio.nbt`: pasarlo sobre una copia de `resources` y traer solo `lang/`.
- Para el jefe: heredar de `entidad/Jefe` (fases, barra de arriba) y seguir `Pelea` en `JefesPrimero.java` (cambio de fase y cita).
- Modelos nuevos: `hermanos.html` y `hermanos.js`, con `three@0.160` instalado fuera del repositorio.
- Para verlo: `herramientas/tomas/remates12.txt`; la orden `/solas` juega sola la escena de un jefe rendido, y `/bajar` le quita la vida.
- Las pruebas se pueden pasar en dos mitades a la vez, cada una en una copia de la carpeta.

## Por comprobar al final

El usuario jugará cuando el mod esté terminado, así que nadie lo prueba a mano entre medias.

- Fluidez en un PC con gráficos integrados. Aquí el prólogo va más lento que los niveles de prueba.
- Sonido de todo el juego: aquí no se oye.
- Dos PC de verdad en LAN.
- Duración del primer círculo jugando de verdad: debe pasar de 1 hora. Andando se recorren unos 2 km; el resto son peleas, escenas y tareas.
- Dificultad de las peleas y de las reglas nuevas jugando de verdad: aquí solo se comprueba que funcionan y se acaban.
- Vida, daño y tiempos de los dos combates especiales, y lo que cuesta su escena de botones con retraso de red de verdad.
