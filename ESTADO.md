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
| | Círculo 1: enemigos y peleas | Opus |
| | Círculo 1: escenas y conversaciones | Opus |
| | Círculo 1: jefe | Opus |
| | Círculo 1: repaso (recorrido completo automático, dificultad, duración, fluidez) | Sonnet |
| | Añadir aquí las piezas del círculo 2, ajustadas a lo aprendido en el 1. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- El primer círculo es el nivel 11: `src/main/resources/data/nueveabismos/circulos/primero/` (destripa). Cómo se escribe: `circulos/LEEME.md`, al lado.
- Peleas: en `primero/zonas.txt`, cada línea `# PELEA n: sala` va donde está; se cambia por `pelea sala` y sus oleadas, y se quita la `pausa 20` de encima.
  Las puertas ya se cierran antes y se abren después. Cuántos enemigos: «Tamaño de los círculos» en `PLAN.md`.
- `# ESCENA` marca igual dónde van las citas y decisiones. Las `charla` están sin poner.
- Sus decorados y mecánicas están en `circulo/Primero.java` y en las clases que apunta.
- El prólogo aún lleva al nivel 0, y el 11 también acaba ahí. Al tener peleas, cambiar `Prologo.java` (`cambiarNivel(0)`) para que pase al 11
  y quitar el regalo de almas de `Partida.regalar`.
- Para verlo: `herramientas/tomas/nivel11a.txt`, `nivel11b.txt` y `nivel11c.txt`; tardan casi 2 minutos cada uno, así que en segundo plano.

## Por comprobar al final

El usuario jugará cuando el mod esté terminado, así que nadie lo prueba a mano entre medias.

- Fluidez en un PC con gráficos integrados. Aquí el prólogo va más lento que los niveles de prueba.
- Sonido de todo el juego: aquí no se oye.
- Dos PC de verdad en LAN.
- Duración del primer círculo jugando de verdad: debe pasar de 1 hora. Andando se recorren unos 2 km; el resto son peleas, escenas y tareas.
