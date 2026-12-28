# Nueve Abismos

Mod cooperativo para dos jugadores de Minecraft Java 1.21.1 (NeoForge). Dos hermanos, un
sepulturero y un campanero, descienden por los nueve círculos del infierno. Es una obra
original inspirada en la *Divina Comedia*.

El plan completo está en [PLAN.md](PLAN.md). **`GUION.md` destripa toda la historia: no lo abras si vas a jugar.**
Tampoco mires los textos ni el código del prólogo.

## Contenido de la versión 0.16.0 (fase 5, prólogo)

- **Prólogo completo:** las partidas nuevas empiezan aquí. Es un tramo de historia, sin combates, para jugarlo con calma: se camina, se
  escucha y se hacen cosas entre los dos. Hacen falta los dos desde el primer momento.
- **Un lugar nuevo**, con su propia luz y su gente, muy distinto de los niveles de prueba.
- **Conversaciones al pasar:** saltan solas cuando los dos están cerca. Si se alejan, se cortan; no hay prisa.
- **Tareas:** cuando a un hermano le toca hacer algo, ve la tecla sobre ello.
- **Las partidas anteriores no cambian:** siguen en el nivel donde estaban. Para ver el prólogo hay que empezar una nueva.
- Al terminarlo se pasa, de momento, a los dos niveles de prueba.

### De la 0.15.0

- **Escenas para los dos:** cuando aparece el aviso, los dos se acercan y pulsan `E`. Ven la misma escena, con la cámara, las franjas
  negras y los textos de cada pantalla. Mientras dura no hay control, los enemigos esperan y nada de fuera hiere.
  Si uno está caído, hay que levantarlo antes. Una escena ya vista se salta si los dos mantienen `E`.
- **Botones:** a la vez, de uno solo o cada uno el suyo; de pulsar, mantener o machacar. Salen las teclas que tenga puestas cada jugador.
- **Fallar hiere a los dos.** No tumba a quien tiene toda la vida, pero sí puede tumbar a quien iba mal. Con un jefe, además, este recupera algo
  de vida: hay que volver a quitársela para que reaparezca el aviso, y se sigue desde el último botón superado.
- **Decisiones:** entre los dos, de uno solo o sin ver lo que elige el otro, siempre con límite de tiempo. Solo cuentan cuando
  quedan guardadas para los dos.
- **Cosas distintas para cada uno:** una pantalla puede enseñar textos e imágenes que la otra no recibe.
- **Desconexiones:** si la red da un tirón, la escena espera y nadie falla por ello. Si uno se va, se corta, el otro recupera el control y
  la escena empieza de nuevo cuando vuelva.

### De la 0.14.0

- **Rastrero:** media alma que se arrastra deprisa y salta a tus piernas. Si te **agarra**, no puedes andar, saltar ni esquivar
  y te muerde: tu hermano te lo quita de un golpe; solo, aguanta un par de segundos o pégale para acortarlo. Un parry, la guardia o
  una esquiva a tiempo evitan el agarre. Mientras te sujeta, nadie te lanza un golpe rojo.
- **Cantero:** se queda lejos y lanza pedazos de lápida. El anillo va en la propia **piedra**: un parry se la devuelve, y duele
  más que un golpe normal; si te apartas, pasa de largo. De cerca solo sabe empujar. El Arco y la Segadora lanzada llegan bien hasta él.
- **Escribano:** élite que escribe en el aire el nombre de otro enemigo. Si termina, ese enemigo queda rodeado de letras verdes durante
  10 segundos: recibe la mitad de daño, va más deprisa y los golpes fuertes no le cortan los ataques. Cualquier golpe fuerte
  **interrumpe** la escritura, y al morir él se borran sus nombres.
- Los tres salen ya en las peleas de los dos niveles de prueba.

### De la 0.13.0


- **Peleas con más ritmo:** los enemigos se reparten entre los dos hermanos, esperan su turno en corro y sus golpes nunca llegan
  pegados: siempre hay al menos medio segundo entre los de dos enemigos distintos. La oleada siguiente entra cuando quedan uno o dos;
  antes de la más dura hay un respiro. Nunca hay más de 8 enemigos vivos a la vez, ni más de 2 pesados.
- **Ataques nuevos:** el Olvidado encadena un **zarpazo doble**, con dos anillos seguidos; un parry al primero corta el segundo. El
  Lapidario **carga** con la lápida por delante: es roja, no puede girar y, si choca contra un muro, se queda aturdido.
- **Animaciones nuevas:** salen de la tierra, caen y se hunden en ella con su propia muerte, acusan los golpes fuertes y
  pasan de un gesto a otro sin saltos.

- **David y Daniel:** cada jugador ve a los dos hermanos con su propio aspecto en lugar del personaje de Minecraft, también
  al elegirlos. El tamaño para los golpes no cambia.
- **Animaciones nuevas:** codos y rodillas, pies apoyados, las dos manos en las armas grandes y ropa que se mueve con el
  cuerpo. David es pesado y firme; Daniel, ligero e inquieto, y se pone la capucha al pelear. Los tiempos del combate son los mismos.
- **Olvidado y Lapidario:** aspecto definitivo y animaciones nuevas, con codos, rodillas y pies apoyados. La mortaja, los harapos
  y las cadenas se mueven, las velas tiemblan y la luz de los dos se ve en la oscuridad. Sus ataques, tiempos y tamaño para los golpes
  son los mismos.
- **Efectos propios:** hechizos, golpes, sangre, fuego y almas ya no usan las partículas de Minecraft. Las armas dejan estela,
  la sangre salpica y mancha el suelo un rato, las grietas y quemaduras se quedan, y las almas vuelan hacia quien las gana.
- **Efectos fluidos:** se dibujan todos de una vez y con un tope. Si el juego va justo, salen menos piezas; también se pueden bajar en
  Opciones > Vídeo > Partículas. Los círculos de peligro y los hechizos que duran se ven siempre.
- **Juego lineal:** menú propio y un solo camino. No hay inventario, construcción, hambre, clima ni
  mundo abierto. Los mundos normales de Minecraft no se tocan, pero tampoco se ven con el mod
  puesto: para jugarlos, usa un perfil sin él.
- **Menú de inicio:** el pozo de los nueve círculos, con señales de cada uno, y los dos hermanos ante él.
  **Continuar** abre la última partida y **Partidas** las muestra todas, con su nivel, zona, dificultad y fecha.
- **Borrar partidas:** desde la lista y con confirmación. Es definitivo y solo afecta a las del mod.
- **Dificultad:** se elige al crear la partida, vale para los dos y no cambia después. No altera el parry, los
  avisos, el círculo rojo ni las almas. Las partidas de versiones anteriores quedan en Descenso.

  | | Penitente | Descenso | Condena | Abismo |
  |---|---|---|---|---|
  | Vida de los enemigos | ×0,75 | ×1 | ×1,3 | ×1,6 |
  | Daño de los enemigos | ×0,6 | ×1 | ×1,4 | ×1,75 |
  | Espera entre ataques | ×1,4 | ×1 | ×0,75 | ×0,55 |
  | Atacan a la vez a un hermano | 1 | 2 | 3 | 3 |
  | Tiempo para levantar al hermano | 30 s | 20 s | 15 s | 10 s |
  | Tiempo para responder a un botón | ×1,5 | ×1 | ×0,8 | ×0,65 |
  | Cuánto hay que machacar o mantener | ×0,6 | ×1 | ×1,25 | ×1,5 |
  | Daño al fallar un botón | ×0,6 | ×1 | ×1,4 | ×1,75 |
  | Vida que recupera el jefe si fallan | 5 % | 8 % | 10 % | 12 % |
- **Puntos de control:** la partida se guarda al llegar a cada uno y al comprar algo.
- **Desconexiones:** si uno se va, la zona se reinicia y el otro lo espera en el punto de control, sin enemigos. Al
  volver, siguen tras una cuenta de 3 segundos. Un corte brusco de la red puede tardar unos 30 segundos en notarse.
- **Dos hermanos:** cada jugador elige uno al empezar y solo puede usar sus dos armas. La segunda se
  recoge al empezar el segundo nivel.
- **Segadora (Sepulturero):** guadaña rápida. Combo de 4 golpes, pesados que derriban, barren o
  lanzan por el aire, giro cargado y lanzamiento.
- **Badajo (Campanero):** martillo lento y demoledor. Combo de 3 golpes, onda que rompe guardias,
  batazo que estrella a unos enemigos contra otros y salto cargado.
- **Campanada:** frena durante 4 segundos a los enemigos cercanos. Se recarga en 12.
- **Farol de Ánimas (Sepulturero):** lanza ánimas que persiguen y marcan a los enemigos durante 6
  segundos. El pesado lanza una grande que atraviesa y el cargado crea un anillo a su alrededor.
  Puesto en el suelo, cura a los dos hasta 5 corazones durante 8 segundos. Se recarga en 30.
- **Arco de Ceniza (Campanero):** dos flechas rápidas y una doble. El pesado explota, el cargado
  perfora toda la fila y la lluvia de ceniza cubre una zona durante 4 segundos. Se recarga en 20.
- **Ataques combinados:** dan más Furia a los dos y un aviso en pantalla dice cuándo se pueden hacer.
  - *Batear:* la Segadora lanza a un enemigo ligero por el aire y el Badajo lo estrella contra los demás.
  - *Estallido:* el Farol marca y la flecha explosiva del Arco hace un 60 % más de daño.
  - *Remate doble:* con un enemigo pesado aturdido, los dos pulsan `E` casi a la vez. Cura a ambos.
- **Caídas:** quien se queda sin vida cae durante un tiempo, según la dificultad, y el otro puede levantarlo. Si caen
  los dos o se acaba el tiempo, vuelven al último punto de control.
- **Primer nivel:** arena, abismo (el Sepulturero se balancea en las raíces, el Campanero tiende un puente con la
  campana), puerta que necesita a los dos y pelea final. Cada zona es un punto de control.
- **Segundo nivel:** sala de las armas, sendero que solo se ve con el Farol, zarzas y braseros para
  el Arco, y pelea final contra dos Lapidarios y un Escribano. Se llega por la luz del final del primero.
- Los dos niveles son **de prueba**: los sustituirán los círculos de la historia.
- **Cámara** en tercera persona sobre el hombro.
- **Olvidado:** un anillo se cierra sobre su luz antes de cada ataque. **Blanco:** se puede
  bloquear; cuando el anillo entra en la banda y se vuelve **dorado**, es el momento del parry.
  **Rojo:** atraviesa la guardia, hay que esquivarlo. Solo lo usan los enemigos pesados y los jefes.
- **Lapidario:** enemigo pesado que se cubre con su lápida. El empujón, el ataque cargado, la onda
  del Badajo o un parry le abren la guardia.
- **Reacciones:** según el golpe, los enemigos ligeros se desplazan, caen o salen por el aire;
  si chocan con una pared u otro enemigo reciben daño extra.
- **Segadora lanzada:** clava e inmoviliza a un enemigo ligero hasta que la llamas de vuelta.
- **Furia de Ánimas:** se llena peleando; durante 8 segundos golpeas más rápido y fuerte y recuperas vida.
- **Flechas:** avisan de los ataques que vienen de fuera de la pantalla.
- **Aguante:** cada golpe vacía la barra amarilla. Al agotarse, el enemigo queda aturdido y
  se puede rematar. El remate cura 2 corazones y da 2 almas extra.
- **Almas:** 5 por Olvidado, Rastrero o Cantero, 10 por Escribano, 20 por Lapidario y 2 más por remate, **para cada hermano**, lo derrote quien lo derrote.
  Se conservan al morir y al guardar. Mientras los niveles sean de prueba, cada hermano recibe **600 de regalo**, una vez.
- **Árbol de habilidades:** se abre con `Esc` y se compra en cualquier sitio, salvo en plena pelea. Nada se puede deshacer.
  - *Ramas:* cada una tiene tres niveles, que se abren en orden por 150, 250 y 350 almas. Las habilidades de cada
    nivel cuestan 80, 150 y 220, y piden la anterior de su mismo tipo.

    | Sacra | | Impía | |
    |---|---|---|---|
    | **Plegaria** (hechizo) | Cura a los dos; después también protege y levanta al caído | **Lamento** (hechizo) | Onda que hiere y empuja; después llega más lejos y abre guardias |
    | **Halo** (hechizo) | Absorbe el próximo golpe; después cubre al hermano y derriba al romperse | **Fosa** (hechizo) | Charco que hiere y frena; después crece y te cura |
    | **Vida** | +1,5, +1,5 y +2 corazones | **Fuerza** | +5 % de daño por nivel |
    | **Magia** | Barra un 15 % mayor por nivel | **Furia** | Se carga un 10 % más rápido por nivel |
  - *Armas:* cada una tiene cuatro mejoras, que cuestan 60, 90, 140 y 200 almas en el orden que quieras.
- **Magia:** se llevan dos hechizos, de la rama que quieras. Cada uno gasta parte de la barra azul, que se recupera sola
  y más deprisa al golpear. Para cambiarlos, elige un hechizo en el árbol y pulsa uno de los dos huecos del centro.
- **Altares de ánimas:** ofrecen **bendiciones**. Se lleva una como mucho y se gasta con un solo uso. Las tres últimas
  duran hasta ganar la pelea, aunque haya que repetirla.

  | Bendición | Almas | Efecto |
  |---|---|---|
  | Segundo aliento | 200 | La próxima vez que caigas, te levantas solo con media vida |
  | Mano tendida | 120 | La próxima vez que tu hermano caiga, lo levantas al tocarlo |
  | Manto | 100 | 25 % menos de daño en la próxima pelea |
  | Cáliz | 100 | La magia se recupera el doble de rápido en la próxima pelea |
  | Ira guardada | 80 | Empiezas la próxima pelea con la Furia llena |
- **Interfaz:** arma, vida, magia, Furia, hechizos y bendición abajo a la izquierda, y el hermano arriba. Se atenúa sin
  pelea. Un hechizo apagado se está recargando o le falta magia.
- **Formas:** con dos mejoras el arma cambia de aspecto y con cuatro vuelve a cambiar. Cada forma da un 10 %
  más de daño.

## Controles

| Acción | Tecla |
|---|---|
| Elegir arma | `1` / `2`, también en mitad de un combo |
| Golpe ligero y combo | Clic izquierdo |
| Ataque pesado | Mantener clic izquierdo (encadena tras el ligero) y soltar |
| Ataque cargado | Mantener más tiempo, hasta el sonido, y soltar |
| Guardia | Mantener clic derecho |
| Parry | Clic derecho con el anillo dorado |
| Contraataque | Clic izquierdo tras un parry |
| Paso lateral / voltereta | `Espacio` una / dos veces, si hay pelea |
| Saltar | `Espacio`, si no la hay |
| Ataque en carrera | Clic izquierdo corriendo o al salir de la voltereta |
| Rematar a un enemigo aturdido | `E` cerca de él |
| Usar un altar de ánimas | `E` a su lado, sin pelea |
| Levantar al hermano caído | Mantener `E` a su lado 3 segundos; un golpe lo interrumpe |
| Pesados del combo (Segadora) | Mantener clic tras el 2.º golpe (barrido) o el 3.º (ascendente, lanza por el aire) |
| Batazo (Badajo) | Mantener clic tras el 2.º golpe |
| Final lento (Segadora) | Pausa breve tras el 2.º o 3.er golpe y clic izquierdo |
| Empujón | Clic izquierdo con la guardia alta; rompe la guardia del Lapidario |
| Especial de la Segadora | `R`: lanzarla o recuperarla; mientras tanto se pelea con los puños |
| Especial del Badajo | `R`: campanada |
| Especial del Farol | `R`: dejarlo en el suelo; mientras tanto se pelea con los puños |
| Especial del Arco | `R`: lluvia de ceniza |
| Balancearse (Segadora) | `R` mirando a una raíz, teclas de movimiento para impulsarse y `Espacio` para soltarse |
| Tocar una campana (Badajo) | Golpearla |
| Primer y segundo hechizo | `Q` / `F` |
| Furia de Ánimas | `G` con la barra llena |
| Árbol de habilidades | `Esc`; dentro, **Opciones** lleva a los ajustes y a salir |
| Correr / agacharse | `Shift` / `Ctrl` |
| Fijar o soltar enemigo | Clic con la rueda del ratón |
| Cambiar de enemigo fijado | Girar la rueda |
| Cambiar entre primera y tercera persona | `V` |

El Farol y el Arco apuntan solos al enemigo fijado; si no hay ninguno, disparan hacia donde mira la
cámara.

Sin enemigo fijado, el personaje corre hacia donde pulses y la cámara gira aparte.

Se pueden cambiar en Opciones > Ajustes > Controles > Nueve Abismos.

## Instalar (en las dos PC)

1. Abre Minecraft Java 1.21.1 una vez desde el launcher y ciérralo.
2. Descarga el instalador de NeoForge **21.1.269** (o una 21.1 posterior) desde
   <https://neoforged.net>, ábrelo y elige *Install client*.
3. Pulsa `Windows + R`, escribe `%appdata%\.minecraft` y entra en la carpeta `mods`
   (créala si no existe).
4. Borra el `.jar` de la versión anterior y copia ahí `nueveabismos-0.16.0.jar`.
5. En el launcher, elige el perfil de NeoForge y pulsa Jugar.

## Jugar en LAN

1. Las dos PC deben estar en la misma red y tener el mismo `.jar`.
2. Jugador 1: **Nueva partida** y la dificultad (o **Continuar**). La partida se abre sola en la red local; permite
   el acceso si el firewall de Windows lo pregunta.
3. Jugador 2: **Unirse al compañero** y espera a que aparezca la partida.
4. Si se corta la conexión del jugador 2: **Volver a entrar**. Si se cerró la partida, el jugador 1 debe abrirla antes.

El prólogo no empieza hasta que han entrado los dos y cada uno ha elegido hermano.

## Desarrollo

Requiere Java 21.

```
./gradlew build               # crea build/libs/nueveabismos-<versión>.jar
./gradlew runGameTestServer   # pruebas automáticas
./gradlew runClient           # cliente de prueba (Jugador1)
./gradlew runClient2          # segundo cliente (Jugador2)
```

Con `-Ppruebas`, los dos clientes tienen una escena inventada, ajena a la historia: `/feria toda`, `/feria botones`, `/feria jefe` y `/bajar`
(deja a los enemigos sin apenas vida). En el juego normal esas órdenes no existen.

Las texturas, los modelos y los textos se generan con cinco programas (necesitan Pillow y NumPy):

```
python3 herramientas/arte.py src/main/resources    # todo menos las armas, los hermanos, los enemigos y los efectos
python3 herramientas/armas.py src/main/resources   # las cuatro armas, con sus tres formas
python3 herramientas/menu.py src/main/resources    # menú de inicio; necesita las armas ya hechas
python3 herramientas/interfaz.py src/main/resources   # árbol, altar e interfaz de combate
python3 herramientas/efectos.py src/main/resources   # la textura de todos los efectos
```

`interfaz.py` imprime la posición de cada pieza: si cambia alguna, hay que copiarlas a `client/Pieza.java`.

Los dos hermanos y los enemigos (forma, huesos y textura) salen de `herramientas/hermanos.html` con Node, Playwright y three.js 0.160:

```
node herramientas/hermanos.js src/main/resources <node_modules con three> [carpeta para los bocetos [cuáles, separados por comas]]
```

Si se dice cuáles, solo dibuja esos bocetos y no toca el juego.

Las poses de los hermanos están en `client/AnimacionJugador.java` (brazos y torso) y `client/Esqueleto.java` (resto del cuerpo). Las de los enemigos, en `client/*Modelo.java`, una clase por enemigo;
lo que comparten, en `client/EnemigoModelo.java`.

Los efectos están en `client/Efectos.java` (cómo se ve cada uno), `client/Motas.java` (piezas sueltas), `client/Trazo.java` (formas) y
`client/Pincel.java` (dibujo). El servidor solo avisa de qué ha pasado, con `combate/Efecto.java`.

La letra de los menús es Cinzel, de The Cinzel Project Authors, con licencia SIL Open Font License 1.1
(`src/main/resources/assets/nueveabismos/font/licencia_cinzel.txt`).
