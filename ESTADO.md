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
| | Círculo 1: escenario y recorrido | Opus |
| | Círculo 1: enemigos y peleas | Opus |
| | Círculo 1: escenas y conversaciones | Opus |
| | Círculo 1: jefe | Opus |
| | Círculo 1: repaso (recorrido completo automático, dificultad, duración, fluidez) | Sonnet |
| | Añadir aquí las piezas del círculo 2, ajustadas a lo aprendido en el 1. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- Cómo se escribe un círculo: `src/main/resources/data/nueveabismos/circulos/LEEME.md`. Ejemplo completo, en `feria/` al lado.
- El primer círculo es el nivel 11: su carpeta y una línea en `circulo/Circulos.java`. `NivelDos` acaba hoy en el nivel 0; el prólogo debe pasar al 11 cuando esté.
- En la pieza de escenario basta con salas, uniones y zonas con `llegar`; las peleas y las `cita` se añaden en las piezas siguientes.
- Los archivos de los círculos de verdad destripan la historia, sobre todo `textos.txt`: aviso en la primera línea.
- Un círculo dura 1 hora como mínimo: conviene partirlo en varios archivos de salas, uno por tramo.

## Por comprobar al final

El usuario jugará cuando el mod esté terminado, así que nadie lo prueba a mano entre medias.

- Fluidez en un PC con gráficos integrados. Aquí el prólogo va más lento que los niveles de prueba.
- Sonido de todo el juego: aquí no se oye.
- Dos PC de verdad en LAN.
