# Plan de Nueve Abismos

Juego cooperativo para dos sobre Minecraft 1.21.1 (NeoForge), en LAN. Historia, personajes, armas,
enemigos y arte son **originales**, inspirados en la *Divina Comedia*. Otros juegos sirven solo como
referencia de ritmo y sensación: no se copian movimientos, personajes, diseños ni recursos.

## Forma de trabajo

- Antes de escribir código, explicar qué se va a hacer y pedir confirmación.
- Máxima calidad con los mínimos recursos: pruebas automáticas y una sola revisión visual corta por versión.
- Cada versión se publica en `descargas/` (se reemplaza la anterior) y se sube a `main`.
- Debe ir fluido en un equipo con gráficos integrados.

## Juego 100 % lineal

El mod convierte Minecraft en otro juego: sin exploración, construcción, fabricación, inventario,
hambre, clima ni mundo abierto. Hay menú propio y un único camino de niveles hechos a mano, que se
avanza zona por zona. Los mundos normales no se tocan.

## Historia

Dos hermanos, ambos hombres, un sepulturero y un campanero, descienden para recuperar las almas de su pueblo,
vendidas en un pacto que uno de los dos oculta.

El guion completo se escribe **antes de la fase 5**: Claude propone y el usuario corrige. Los mapas se
construyen a partir de él. La fase 14 queda para escenas, voces, textos y música.

Los dos niveles actuales son de prueba. Cuando exista el primer círculo, **Nueva partida** empezará en él.

## Fases

| Fase | Contenido | Estado |
|---|---|---|
| 0 | Base técnica | Hecha |
| 1 | Cámara y combate con la Segadora | Hecha (0.4.1) |
| 2 | Dos hermanos, cuatro armas y cooperación básica | Hecha (0.6.0) |
| 3 | Almas, mejora de habilidades y diseño final de las cuatro armas | Hecha (0.7.0) |
| 4 | Partidas y progreso: dificultad, borrar partidas, puntos de control, desconexiones, árbol de habilidades, magia y bendiciones | Hecha (0.9.0) |
| – | Guion completo de la historia | Pendiente, antes de la 5 |
| 5 | Diseño de hermanos, enemigos, efectos y peleas (primera entrega) y primer círculo, en varias entregas | Pendiente |
| 6 a 13 | Círculos 2 a 9: una fase por círculo, cada una en varias entregas | Pendiente |
| 14 | Escenas, voces, textos y música | Pendiente |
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
| Arco | Encender braseros lejanos y quemar zarzas | Crear plataformas de ceniza temporales (círculo 7) |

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
  Todas las pantallas propias comparten la escena, la letra y los botones. Música y detalles de la historia: fase 14.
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
- Precios y almas se ajustan al jugar el primer círculo de verdad.

## Fase 5: diseño y primer círculo

### Primera entrega: diseño

Va después del guion, que define cómo son los personajes, y antes de construir el primer círculo, para que todos los
círculos nazcan con el estilo definitivo. Se enseñan bocetos y se aprueban antes de programar.

- **Los dos hermanos:** aspecto propio para cada uno; ahora usan el personaje normal de Minecraft.
- **Olvidado y Lapidario:** modelos finales, según la descripción del final de este plan.
- **Efectos propios:** hechizos, golpes, sangre y almas, en lugar de las partículas de Minecraft. Deben ir fluidos con
  gráficos integrados.
- **Peleas:** animaciones, ritmo y variedad de enemigos.

### Entregas siguientes

Construir el primer círculo con ese aspecto. Los enemigos y el jefe de cada círculo se diseñan en la fase de ese círculo.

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

| Círculo | Enemigos | Jefe |
|---|---|---|
| 1. Limbo | Olvidados | Juez de las mil balanzas |
| 2. Lujuria | Amantes de viento | Reina del Huracán |
| 3. Gula | Bocas reptantes | Bestia de tres gargantas |
| 4. Avaricia | Acuñados | Coloso de Monedas |
| 5. Ira | Ahogados furiosos | Barquero Hundido |
| 6. Herejía | Predicadores sin rostro | Papa de Ceniza |
| 7. Violencia | Centauros y árboles vivos | Minotauro de Hierro |
| 8. Fraude | Impostores | Serpiente de Máscaras |
| 9. Traición | Caballeros de hielo | El Primer Caído |

El Lapidario es el primer enemigo pesado. Los modelos actuales son borradores jugables:

- **Olvidado final:** mortaja hecha jirones, cara lisa y cosida, luz escapando por las grietas del pecho.
- **Lapidario final:** encadenado a su lápida, con musgo, velas derretidas en los hombros y el nombre
  arrancado a golpes.
