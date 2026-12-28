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
| | Círculo 1: los dos jefes menores (peleas 11 y 19) | Opus |
| | Círculo 1: escenas y conversaciones | Opus |
| | Círculo 1: jefe | Opus |
| | Círculo 1: repaso (recorrido completo automático, dificultad, duración, fluidez) | Sonnet |
| | Añadir aquí las piezas del círculo 2, ajustadas a lo aprendido en el 1. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- El primer círculo es el nivel 11: `src/main/resources/data/nueveabismos/circulos/primero/` (destripa). Cómo se escribe: `circulos/LEEME.md`, al lado.
- Faltan en `primero/zonas.txt` las `# PELEA` 11 y 19 (jefes menores) y la 20 (jefe). Se cambian por `pelea sala` con sus oleadas, y se quita la `pausa 20` de encima.
- Reglas de pelea que ya hay, para combinar con ellos: `circulo/Reglas.java`. Las de un solo combate van en `Primero.java`, con `Ganchos.accion`.
- Un jefe se rinde y se remata con `EnemigoAbismo.limitar`, `rendir`, `vencer` y `Cita.jefe`; ejemplo en `prueba/EscenaPrueba.java` (`/feria jefe`).
- Modelo de enemigo: `herramientas/hermanos.html`, `Registros`, una clase en `entidad/` y su `*Modelo` en `client/`.
- `# ESCENA` marca dónde van las citas y decisiones. Las `charla` están sin poner. El 11 acaba en el nivel 0, de prueba, hasta que haya círculo 2.
- Para verlo: `herramientas/tomas/peleas11.txt` (minuto y medio); la orden `/pelea sala` lleva a los dos a una pelea y la empieza.
- Las pruebas se pueden pasar en dos mitades a la vez, cada una en una copia de la carpeta.

## Por comprobar al final

El usuario jugará cuando el mod esté terminado, así que nadie lo prueba a mano entre medias.

- Fluidez en un PC con gráficos integrados. Aquí el prólogo va más lento que los niveles de prueba.
- Sonido de todo el juego: aquí no se oye.
- Dos PC de verdad en LAN.
- Duración del primer círculo jugando de verdad: debe pasar de 1 hora. Andando se recorren unos 2 km; el resto son peleas, escenas y tareas.
- Dificultad de las peleas y de las reglas nuevas jugando de verdad: aquí solo se comprueba que funcionan y se acaban.
