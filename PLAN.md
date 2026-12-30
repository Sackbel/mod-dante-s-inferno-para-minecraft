# Plan de Nueve Abismos

Juego cooperativo para dos sobre Minecraft 1.21.1 (NeoForge), en LAN. Historia, personajes, armas,
enemigos y arte son **originales**, inspirados en la *Divina Comedia*. Otros juegos sirven solo como
referencia de ritmo y sensación: no se copian movimientos, personajes, diseños ni recursos.

## Forma de trabajo

- Antes de escribir código, explicar qué se va a hacer y pedir confirmación.
- Máxima calidad con los mínimos recursos: pruebas automáticas y una sola revisión visual corta por versión,
  con `herramientas/probar.py` y `herramientas/ver.py`.
- Cada versión se publica en `descargas/` (se reemplaza la anterior) y se sube a `main`.
- Debe ir fluido en un equipo con gráficos integrados.

## Juego 100 % lineal

El mod convierte Minecraft en otro juego: sin exploración, construcción, fabricación, inventario,
hambre, clima ni mundo abierto. Hay menú propio y un único camino de niveles hechos a mano, que se
avanza zona por zona. Los mundos normales no se tocan.

## Historia

**El usuario va a jugar y no quiere conocer la trama.** Todos los secretos, jefes, decisiones y finales están solo en
la carpeta `guion/`, que él no abre. Este archivo, el README, los mensajes de los commits y las respuestas del chat no
deben destripar nada. Si hay que aprobar un boceto, se enseña sin explicar qué papel tiene en la historia, y se avisa antes si
muestra un jefe o un personaje sorpresa.

Sinopsis aprobada:

> **Castilla, año 1212.** El Papa ha llamado a la cruzada y los hombres de Hondovalle han marchado a la guerra. Pocos
> volverán. En el pueblo quedan los viejos, las viudas, los niños y dos hermanos que viven de la muerte: David toca la
> campana por los difuntos y Daniel les cava la fosa. Se burlan de ella porque la conocen bien.
>
> Una noche, la campana suena sola. Por la mañana no queda un alma en Hondovalle, y no es una forma de hablar: los cuerpos
> siguen ahí, de pie, respirando y vacíos. En el cementerio, una fosa que Daniel no cavó baja más hondo que ninguna.
>
> Alguien vendió al pueblo entero, y el pacto tiene plazo. Con una guadaña, un badajo de hierro y más insolencia que fe, los
> hermanos bajan a reclamar lo suyo. Pero el infierno conoce a cada uno por su nombre, no les cuenta a los dos lo mismo y
> siempre cobra. En cada círculo tendrán que decidir a quién salvar, a quién creer y cuánto están dispuestos a callarle al otro.

- **David de la Campana**, 25 años: el Campanero. **Daniel de la Fosa**, 18 años: el Sepulturero.
- **Tono:** oscuro, con humor negro. Diálogos con un toque antiguo, fáciles de entender.
- **Decisiones:** muchas, con consecuencias permanentes y varios finales. Cambian la historia, no los mapas. Pueden poner en
  desacuerdo a los hermanos, pero nunca pelean entre ellos y los dos juegan hasta el final.
- **Cada jugador puede ver cosas distintas** en su pantalla.
- **Escenas de botones:** con los jefes, al bajarles la vida, los dos pulsan `E` para empezar y ven la misma escena. Unos botones
  son a la vez y otros individuales. Si fallan, reciben daño, el jefe recupera un poco de vida y hay que quitársela para repetir.
- **Prólogo jugable** en el pueblo, con animaciones en los momentos clave. **Nueva partida** empezará en él. Los dos niveles
  actuales son de prueba y desaparecen entonces.

## Fases

| Fase | Contenido | Estado |
|---|---|---|
| 0 | Base técnica | Hecha |
| 1 | Cámara y combate con la Segadora | Hecha (0.4.1) |
| 2 | Dos hermanos, cuatro armas y cooperación básica | Hecha (0.6.0) |
| 3 | Almas, mejora de habilidades y diseño final de las cuatro armas | Hecha (0.7.0) |
| 4 | Partidas y progreso: dificultad, borrar partidas, puntos de control, desconexiones, árbol de habilidades, magia y bendiciones | Hecha (0.9.0) |
| – | Guion completo de la historia | Hecho, en `guion/` |
| 5 | Diseño de hermanos, enemigos, efectos y peleas (primera entrega), prólogo, sistema de escenas y botones, y primer círculo, en varias entregas | En curso (0.18.0) |
| 6 a 13 | Círculos 2 a 9: una fase por círculo, cada una en varias entregas | Pendiente |
| 14 | Voces, música y mejora de las escenas | Pendiente |
| 15 | Pulido | Pendiente |

## Fase 2: hermanos y armas

Cada jugador elige un hermano al empezar y no puede usar las armas del otro. Este reparto sustituye
a la idea anterior de seis armas: se descartan las Cadenas del Barquero y las Espinas Gemelas.

| | Primera arma (desde el inicio) | Segunda arma |
|---|---|---|
| **Sepulturero:** ágil, controla y protege | Segadora | Farol de Ánimas (círculo 2) |
| **Campanero:** fuerte, aturde y destruye | Badajo, martillo de campana | Arco de Ceniza (círculo 3) |

### En combate

Los controles son los mismos con todas las armas; solo `R` cambia. Las armas se eligen con `1` y `2`.

| Arma | Ligero y pesado | `R` |
|---|---|---|
| **Segadora:** guadaña larga de hueso y raíces, rápida | 4 golpes; pesados que derriban, barren o lanzan por el aire; giro cargado | Lanzarla: clava con raíces y vuelve |
| **Badajo:** pieza de hierro que golpeaba la campana del pueblo, usada como martillo a dos manos | 3 golpes lentos; el pesado crea una onda que rompe guardias, o un batazo tras el 2.º; el cargado salta y aplasta | Campanada: frena 4 s a los enemigos en 7 bloques (espera de 12 s) |
| **Farol:** farol de hierro con cadena corta y almas dentro | Una, una y dos ánimas que persiguen y marcan; el pesado lanza una grande que atraviesa; el cargado crea un anillo de ánimas a su alrededor | Dejarlo en el suelo: cura a los dos en su luz (espera larga) y él pelea con los puños |
| **Arco:** arco grande de madera quemada; crea sus flechas | Dos flechas rápidas y una doble; el pesado explota, más fuerte contra marcados; el cargado perfora toda la fila | Lluvia de ceniza sobre una zona |

Farol y Arco hacen menos daño de cerca. Combinaciones:

- **Segadora + Badajo:** uno lanza al enemigo por el aire y el otro lo batea contra los demás.
- **Farol + Arco:** las ánimas marcan a un enemigo y la flecha explota con más fuerza.
- **Pesados y jefes:** el Campanero abre la guardia, el Sepulturero ataca y el remate es entre los dos.

### Fuera del combate

| Arma | Al principio | Mejora |
|---|---|---|
| Segadora | Engancharse a raíces y balancearse | Tirar de palancas y objetos lejanos (círculo 4) |
| Badajo | Tocar campanas que mueven puentes y puertas | Derribar muros y columnas (círculo 5) |
| Farol | Revelar caminos invisibles mientras alumbra | Guiar almas que abren sellos (círculo 6) |
| Arco | Encender braseros lejanos y quemar zarzas | Crear plataformas de ceniza temporales (círculo 7, hecha en la 0.54.0) |

Los círculos 8 y 9 mezclan las ocho funciones.

### Entregas

- **0.5.0 (hecha):** menú y juego lineal, elegir hermano, Badajo, levantar al compañero, balanceo, campanas y primer nivel para dos.
- **0.6.0 (hecha):** Farol, Arco, sus funciones, ataques combinados y segundo nivel de prueba, donde se recogen las dos armas.

Los desbloqueos y mejoras por historia llegan al construir cada círculo.

## Fase 3: almas y mejoras

- Cada enemigo da su valor completo a los dos hermanos, lo derrote quien lo derrote; el remate también.
- Se gastaban en los **altares de ánimas**; desde la 0.9.0, en el árbol. Hay un altar al empezar cada nivel y otro antes de la pelea final.
- Cada hermano mejora solo sus armas, en el orden que quiera. En cada arma cuestan 60, 90, 140 y 200 almas. No se pueden deshacer.
- Con dos mejoras el arma pasa a su segunda forma y con cuatro a la tercera. Cada forma da un 10 % más de daño y la ven los dos.

| Arma | Mejoras |
|---|---|
| Segadora | Filo que vuela tras el 4.º golpe · giro cargado de dos vueltas · raíces que sujetan también a los cercanos · derrotar cura y da Furia |
| Badajo | La onda se repite y llega más lejos · el enemigo bateado derriba a los que golpea · campanada de 10 bloques que aturde un momento a los ligeros · menos daño recibido durante los golpes pesados |
| Farol | Tres ánimas al final del combo · la marca dura más y salta si el marcado muere · el anillo dura más y cura · su luz en el suelo reduce el daño que reciben los dos |
| Arco | Tres flechas al final del combo · la explosión deja el suelo ardiendo · la flecha cargada gana daño por enemigo atravesado · la lluvia dura más y frena |

Los modelos de las armas ya son los definitivos: tres formas por arma.

## Fase 4: partidas y progreso

Pedido por el usuario: árbol de habilidades, magia, dificultad y forma de borrar partidas. Se hizo en dos entregas.

### 0.8.0: partidas y dificultad (hecha)

- **Menú de inicio:** escena propia con los nueve círculos en profundidad y una señal de cada uno: balanzas y lápidas,
  amantes en el huracán, fauces, oro, barca y manos, sepulcros en llamas, árboles que sangran, máscaras y hielo.
  Todas las pantallas propias comparten la escena, la letra y los botones. Música: fase 14.
- **Partidas:** lista con nivel, zona, dificultad y fecha, y borrado con confirmación. Solo las del mod.
- **Dificultad:** Penitente, Descenso (la normal), Condena y Abismo. Se elige al crear la partida, vale para los dos y no
  se cambia después. Cambia vida, daño, espera entre ataques, atacantes a la vez y tiempo de rescate; la tabla está en
  el README. No toca el parry, los avisos, el círculo rojo ni las almas, y **ningún golpe mata de una vez a quien tiene
  la vida completa**: los enemigos nuevos deben respetarlo también en Abismo.
- **Puntos de control:** uno por zona, guardados en el momento de alcanzarlos y al comprar mejoras.
- **Desconexiones:** el que queda espera en el punto de control con la zona reiniciada; al volver el otro, cuenta de
  3 segundos. A solas solo se practica la arena, y solo hasta que los dos hermanos jueguen juntos por primera vez.

### 0.9.0: árbol, magia y bendiciones (hecha)

- **Sin experiencia ni niveles de combate:** todo se paga con almas y las mejoras de arma se compran en cualquier orden.
- **Magia:** dos hechizos equipados (`Q` y `F`), de cualquier rama. La barra se recupera sola y al golpear. Los dos
  hermanos pueden usar las dos ramas y cada uno compra las suyas. Los próximos círculos pueden añadir hechizos.
- **Ramas sacra e impía:** cuatro tipos de habilidad en cada una y tres niveles por tipo. Abrir cada nivel cuesta 150, 250
  y 350 almas por rama, y cada habilidad 80, 150 y 220. Cada una pide su nivel abierto y la anterior de su tipo. El detalle
  está en el README.
- **Coste completo por hermano:** 6.080 almas, de las que 980 son de las armas.
- **Árbol con `Esc`:** se compra en cualquier sitio fuera de las peleas; en ellas solo se consulta. La Furia pasa a la `G`.
- **Altares:** dejan de vender mejoras y dan bendiciones de un solo uso, una por hermano.
- **Interfaz nueva** de hierro y hueso, con el arma, las tres barras, los hechizos, la bendición y el hermano.
- **Regalo de 600 almas** por hermano en los niveles de prueba. **Se quita al hacer el primer círculo.**

### Almas por enemigo

Valen para todos los círculos y dificultades, y cada hermano recibe el valor completo.

| Ligero | Élite | Pesado | Jefe menor | Jefe del círculo | Remate |
|---|---|---|---|---|---|
| 5 | 10 | 20 | 50 | 100 | +2 |

## Tamaño de los círculos

- Cada círculo es **gigante**, con buena narrativa y muchos enemigos. El mínimo es **1 hora por círculo casi en speedrun**.
- Por eso cada círculo es una fase propia, dividida en varias entregas.
- **Estimación por círculo:** unas 20 peleas con 120 ligeros, 25 élites, 15 pesados, 2 jefes menores y el jefe: 163 enemigos
  y unas 1.430 almas con 40 remates. Si unas 400 van a bendiciones, el árbol se completa al final del círculo 6.
- Precios y almas se ajustan en el repaso del primer círculo, con recorridos automáticos.

## Fase 5: diseño y primer círculo

### Primera entrega: diseño

Va después del guion, que define cómo son los personajes, y antes de construir el primer círculo, para que todos los
círculos nazcan con el estilo definitivo. Se enseñan bocetos y se aprueban antes de programar.

- **Los dos hermanos (hecho en la 0.10.0):** aspecto y animaciones propios, según los bocetos aprobados de `bocetos/`. Daniel va sin capucha en las escenas y fuera de las peleas, y con ella puesta al pelear.
- **Olvidado y Lapidario (hecho en la 0.11.0):** modelos y animaciones finales, según los bocetos aprobados de `bocetos/`.
- **Efectos propios (hecho en la 0.12.0):** hechizos, golpes, sangre y almas, en lugar de las partículas de Minecraft. Para que vayan fluidos
  con gráficos integrados se dibujan de una sola vez, con un tope de piezas que baja si el equipo va justo.
- **Peleas: ritmo y animaciones (hecho en la 0.13.0):** reparto entre los hermanos, turnos sin golpes pegados, oleadas encadenadas con un
  tope de 8 enemigos vivos y 2 pesados, zarpazo doble, carga, entrada desde la tierra y muertes propias. Valen para todos los círculos.
- **Peleas: tres enemigos nuevos del primer círculo (hecho en la 0.14.0):** Rastrero (agarra y el hermano libera), Cantero (pedradas que
  se devuelven con un parry) y Escribano (élite que refuerza a otro si no se le interrumpe). Nadie ataca en rojo a un jugador agarrado.
- **Sistema de escenas, botones y decisiones (hecho en la 0.15.0):** paquete `escena`. El servidor lleva la escena paso a paso (`Marcha`) y cada
  cliente dibuja la suya (`EscenaCliente`); cada pantalla recibe solo lo que debe ver. `Cita` es el aviso, en un sitio o junto a un jefe,
  y `Mapa.citar` lo pone en un nivel. Los botones dependen de la dificultad; el tiempo de las decisiones, no.
  Margen para pulsar a la vez: 0,6 s o más, sin contar el retraso de la red. Lo decidido se guarda al acabar la escena o al fallar un botón,
  y no se vuelve a preguntar. Probado con dos juegos conectados, con retraso, tirones y cortes a mitad.
- **Prólogo (hecho en la 0.16.0):** clases `Prologo` (zonas y avance), `EscenasPrologo` (guion técnico) y `Hondovalle` (escenario). Es el nivel -1, para que las
  partidas viejas sigan donde estaban. Cada zona es un punto de control. `Ambiente` y `Cielo` dan a cada momento su luz; `Lectura` y `Voces`
  llevan los diálogos, `Faena` las tareas de cada hermano y `Vecino` a la gente, que no se guarda: se vuelve a crear al abrir la partida.
  Los textos están en `dialogo.nueveabismos.*`; tanto esos archivos como esas clases destripan la historia.

### Entregas siguientes

1. **Constructor de círculos (hecho en la 0.17.0).** Paquete `circulo`; cómo se usa está en `data/nueveabismos/circulos/LEEME.md`.
   - Los archivos describen salas, uniones, atrezo y zonas. `Obra` los lee y levanta el círculo en memoria (`Lienzo`), `Recorrido` lo anda para comprobar que
     nadie se queda atrapado y `Circulo`, que hereda de `Mapa`, lo pasa al mundo poco a poco y lleva las zonas.
   - Lo único de cada círculo (mecánicas propias, jefe, momentos clave) sigue siendo Java, enganchado por nombre con `Ganchos`.
   - `PruebasCirculos` vale para cualquiera que se añada: se anda, se juega entero y se vuelve a cada punto de control.
2. **Primer círculo**, en varias entregas: escenario y recorrido (hecho en la 0.18.0); peleas (hecho en la 0.19.0: 124 ligeros,
   22 élites y 15 pesados, sin contar jefes menores); jefes menores (hecho en la 0.20.0); escenas y conversaciones (hecho en la 0.21.0); jefe (hecho en la 0.22.0); repaso. El orden y lo hecho están en [ESTADO.md](ESTADO.md).

Cada fase incluye los textos y las escenas de su círculo. Los enemigos y el jefe de cada círculo se diseñan en la fase de ese círculo.

## Fase 6: segundo círculo

Entregas: escenario y recorrido (hecho en la 0.23.0), enemigos y peleas (hecho en la 0.24.0), jefes menores (hecho en la 0.25.0), escenas y conversaciones (hecho en la 0.26.0), y jefe (hecho en la 0.27.0).
A petición del usuario, la ambientación manda: salas con detalle que dan ganas de mirar.

## Fase 7: tercer círculo

Entregas: escenario y recorrido en dos partes (hechas en la 0.28.0 y la 0.29.0), enemigos y peleas (hecho en la 0.30.0), jefes menores (hecho en la 0.31.0), escenas y conversaciones (hecho en la 0.32.0), y jefe (hecho en la 0.33.0).

## Fase 8: cuarto círculo

Entregas: escenario y recorrido en dos partes (hechas en la 0.34.0 y la 0.35.0), enemigos y peleas (hecho en la 0.36.0), jefes menores (hecho en la 0.37.0), escenas y conversaciones (hecho en la 0.38.0), y jefe (hecho en la 0.39.0).

## Fase 9: quinto círculo

Entregas: escenario y recorrido en dos partes (hechas en la 0.40.0 y la 0.41.0), enemigos y peleas (hecha en la 0.42.0), sigilo y huida (hecha en la 0.43.0), jefes menores (hecho en la 0.44.0), escenas y conversaciones (hechas en la 0.45.0), y jefe (hecho en la 0.46.0).

## Fase 10: sexto círculo

Entregas: escenario y recorrido en dos partes (hechas en la 0.47.0 y la 0.48.0), enemigos y peleas (hecha en la 0.49.0), jefes menores (hecho en la 0.50.0), escenas y conversaciones (hechas en la 0.51.0), la escena grande de la zona 5 (hecha en la 0.52.0), y jefe (hecho en la 0.53.0).

## Fase 11: séptimo círculo

Entregas: escenario y recorrido en tres partes (hechas en la 0.54.0, la 0.55.0 y la 0.56.0), enemigos y peleas (hecha en la 0.57.0), jefes menores (hecho en la 0.58.0), escenas y conversaciones (hecho en la 0.59.0), y jefe (hecho en la 0.60.0).

## Fase 12: octavo círculo

Entregas: escenario y recorrido en tres partes (la primera, hecha en la 0.61.0; la segunda, en la 0.62.0; la tercera, en la 0.63.0), enemigos y peleas (hecha en la 0.64.0), jefes menores (hecho en la 0.65.0), escenas y conversaciones (hecho en la 0.66.0), la escena grande de la zona 1 (hecha en la 0.67.0), y jefe (hecho en la 0.68.0).

## Fase 13: noveno círculo

Entregas: escenario y recorrido en tres partes (la primera, hecha en la 0.69.0; la segunda, en la 0.71.0; la tercera, en la 0.72.0), enemigos y peleas (hecha en la 0.73.0), jefes menores (hecho en la 0.75.0), escenas y conversaciones (hecho en la 0.76.0), la escena grande de la zona 7 (hecha en la 0.77.0), jefe en dos partes (hecho en la 0.78.0 y la 0.79.0), y desenlace en tres.

## Reglas cooperativas

- El juego es 100 % cooperativo: no se puede avanzar solo.
- Si uno cae, el otro tiene un tiempo para levantarlo (20 segundos en la dificultad normal). Si caen los dos, vuelven al punto de control.
- Las puertas importantes necesitan a ambos.
- Las almas son para los dos: cada uno recibe el valor completo.
- Si uno se desconecta, el otro espera en el punto de control.
- Cuando se separan, los dos tienen siempre algo que hacer.

## Combate: decisiones tomadas

- El círculo rojo es solo para enemigos pesados, élites y jefes; nunca para los pequeños.
- Ventana de parry de 0,20 s. No bajar de 0,15 s por el retraso de la LAN.
- La Furia de Ánimas se carga despacio (un tercio del ritmo de la 0.4.0).
- Fijar enemigo con el clic de la rueda.

## Círculos

Limbo, Lujuria, Gula, Avaricia, Ira, Herejía, Violencia, Fraude y Traición. Sus enemigos, jefes y recorridos están en `guion/`.

El Lapidario es el primer enemigo pesado. Aspecto de los dos:

- **Olvidado:** mortaja hecha jirones, cara lisa y cosida, luz escapando por las grietas del pecho.
- **Lapidario:** encadenado a su lápida, con musgo, velas derretidas en los hombros y el nombre
  arrancado a golpes.
