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
| Sí (0.23.0) | Círculo 2: escenario y recorrido | Opus |
| Sí (0.24.0) | Círculo 2: enemigos y peleas | Opus |
| Sí (0.25.0) | Círculo 2: jefes menores | Opus |
| Sí (0.26.0) | Círculo 2: escenas y conversaciones | Opus |
| Sí (0.27.0) | Círculo 2: jefe | Opus |
| Sí | Círculo 3: repartirlo en piezas | Sonnet |
| Sí (0.28.0) | Círculo 3: escenario y recorrido, primera parte (zonas 1 a 3) | Opus |
| Sí (0.29.0) | Círculo 3: escenario y recorrido, segunda parte (zonas 4 a 8) | Opus |
| Sí (0.30.0) | Círculo 3: enemigos y peleas | Opus |
| Sí (0.31.0) | Círculo 3: jefes menores | Opus |
| Sí (0.32.0) | Círculo 3: escenas y conversaciones | Opus |
| | Círculo 3: jefe, primera parte: la Bestia (entidad, modelo con sus tres cabezas) y la fase 1, separados | Opus |
| | Círculo 3: jefe, segunda parte: fases 2 (juntos) y 3 (se comen entre ellas) | Opus |
| | Círculo 3: jefe, tercera parte: escena de botones y cierre de Hondovalle | Opus |
| | Añadir aquí las piezas del círculo 4, ajustadas a lo aprendido. Se repite al acabar cada círculo, hasta el 9 | Sonnet |
| | Voces, música y mejora de las escenas (fase 14): dividir en piezas | Opus |
| | Pulido final (fase 15): dividir en piezas y repasar «Por comprobar al final» | Opus |

## Notas para la siguiente

- Jefe del 3 partido en tres piezas (ver cola). Sitio: zona `corazon` en `tercero/zonas.txt` (hacia la línea 380, «JEFE»: hoy solo hay una `tarea golpe`). La pelea no existe: hará falta `Ganchos.accion` en `circulo/JefesTercero.java` y `entidad/Jefe` (no `JefeVarios`, salvo que las cabezas sean cuerpos). Registro, atributos y render: como `Tenia` en `Registros.java`, `Cliente.java`, `client/TeniaModelo.java`.

- Círculo 3: diseño en `guion/circulo-3.md` (destripa). Modelos para copiar: `circulos/segundo/`, `circulo/Segundo.java`, `EscenasSegundo`, `CierreSegundo`, `ReinaSegundo`. Cómo se escribe: `circulos/LEEME.md`.
- El recorrido del 3 está entero: `circulos/tercero/` y `circulo/Tercero.java` (nivel 13, 12 zonas). Lo hecho en Java está en las clases que nombra `LEEME.md`, en «Del tercer círculo».
- En `tercero/zonas.txt` solo queda el «JEFE», cuya sala ya está despejada. Las escenas del camino están en `circulo/EscenasTercero.java`. Las 18 peleas están hechas; las dos especiales, en `circulo/JefesTercero.java` (allí también `Encierro`, para dejar preso a un hermano sin matarlo).
- Los enemigos y las reglas de pelea del 3 están en `LEEME.md`; sirven de refuerzos para los jefes.
- Una pista de pelea no debe pasar de unas 78 letras: más larga se sale de la pantalla.
- Las demás mecánicas, las puertas y los adornos nuevos, también en `LEEME.md`. El adorno `valle` no pone nada donde se anda. No usar calabazas encendidas: fallan al levantar el mundo.
- Del círculo 2 quedan guardadas decisiones que los siguientes han de recordar: `segundo.mencia`, `segundo.silla/sepulturero` y `segundo.reina` (`unida`, `rematada` o `desacuerdo`). Las del 3, al final de `guion/circulo-3.md`. Las cuentas de cada cierre siguen las del anterior.
- La ambientación es lo que más le importa al usuario: detalle en cada sala, y admite horror y temas adultos (sin desnudos ni escenas sexuales).
- Un jefe hereda de `entidad/Jefe` y de `Pelea` (`circulo/JefesPrimero`); si son varios cuerpos con una vida, de `JefeVarios`. Los refuerzos salen uno tras otro, no a la vez (`recoger` en `ReinaSegundo`).
- Tras fallar un botón, la escena se vuelve a crear y sigue por ese paso: cada paso con botones ha de colocar todo lo que necesita, y la pelea ha de llamar a `c.recoger()`. Prueba modelo: `fallarUnBotonDelFinalNoDejaNadaEnElAire`.
- Un personaje nuevo: `herramientas/hermanos.html` y `hermanos.js` (necesita `three@0.160` en una copia aparte). Las animaciones se escriben más corto con `ReinaModelo.animar`.
- `arte.py` cambia sin querer texturas y `vacio.nbt`: pasarlo sobre una copia de `resources` y traer solo `lang/` y lo nuevo.
- Para verlo: `/nivel 12` (o 13), `/zona n`, `/sala`, `/pelea sala`, `/gesto enemigo accion`, `/bajar`, `/solas`, `/escena id`. `/salta n` acelera hasta el paso n y sigue puesto: quitarlo con `/salta 0`, o fallan los botones. Con `/inmunes`, los enemigos no ven a los jugadores: para verlos atacar, no usarlo. Guiones: `peleas13.txt`, `peleas23.txt`, `escenas27.txt`, `cierre27.txt`, de `escenas13a.txt` a `escenas13e.txt` y de `nivel13a.txt` a `nivel13i.txt`. No cortar `ver.py` con `timeout`: deja los juegos abiertos. `pulsa` ya vale también para tareas y citas.
- Tras una escena hay un segundo de protección que a los jugadores de prueba no se les pasa: `Combate.proteger(j, 0)`. Una cita que empieza sola espera a que la sala esté cargada (`Cita.cargado`).
- Si Maven Central responde 429, un `init.d` de Gradle que apunte a `maven-central.storage-download.googleapis.com/maven2/`.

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
- El segundo círculo: que las ráfagas empujen lo justo con retraso de red de verdad, que no se pueda saltar el paso del Farol y que la tormenta no cueste fluidez.
- Las peleas del segundo círculo: dificultad, que a oscuras se intuya lo justo a los enemigos, que dé tiempo a llegar al aro de luz y que agarres e hilos se sientan bien con retraso de red.
- Las escenas del segundo círculo: si da tiempo a leer, si las conversaciones se cruzan con las tareas, y la escena con una pantalla distinta para cada uno, en dos PC de verdad.
- Los dos combates especiales del segundo círculo: vida, tiempos de cada regla, que se entiendan a la primera y que cruzarse a tiempo salga bien con retraso de red.
- El jefe del segundo círculo: que dure de 5 a 8 minutos, que cada regla se entienda a la primera, que dé tiempo a coordinarse con retraso de red y que las escenas de botones salgan bien en dos PC de verdad.
- El tercer círculo, primera mitad: que el lodo frene lo justo, que se pueda cruzar el barro hondo sin agobio con retraso de red, que dé tiempo a apartarse de la trampa y que la lluvia no cueste fluidez.
- El tercer círculo, segunda mitad: con retraso de red, que se pueda aguantar la puerta por turnos, que dé tiempo a escapar en la huida cuesta abajo y a ponerse a salvo del peligro que sube y baja. Y que ese peligro no cueste fluidez.
- Las peleas del tercer círculo: dificultad, que dé tiempo a ayudar al hermano y a interrumpir a los enemigos con retraso de red, y que los peligros del sitio no agobien en mitad del combate.
- Los dos combates especiales del tercer círculo: vida, tiempos de cada regla, que se entiendan a la primera, que dé tiempo a coordinarse con retraso de red y que lo que solo ve uno no lo vea el otro.
- Las escenas del tercer círculo: si da tiempo a leer, si las conversaciones se cruzan con las tareas y las peleas, y la escena con una pantalla distinta para cada uno, en dos PC de verdad.
- Al salir de la partida con la máquina muy cargada, alguna vez el juego se queda cerrando el mundo sin acabar (visto aquí con dos parejas de juegos a la vez; es la descarga de trozos lejanos de Minecraft). Ver si pasa en un PC normal.
