# Nueve Abismos

Mod cooperativo para dos jugadores de Minecraft Java 1.21.1 (NeoForge). Dos hermanos, un
sepulturero y un campanero, descienden por los nueve círculos del infierno. Es una obra
original inspirada en la *Divina Comedia*.

El plan completo está en [PLAN.md](PLAN.md). **La carpeta `guion/` destripa toda la historia: no la abras si vas a jugar.**
Tampoco mires los textos ni el código del prólogo.

## Contenido de la versión 0.75.0 (jefes menores del noveno círculo)

- **Dos combates especiales** en el noveno círculo, con personajes nuevos, animaciones propias y dos fases cada uno.
- **Cada uno con su regla, y siempre para dos:** en uno importa dónde se coloca cada hermano; en el otro, uno aguanta mientras el otro pega, y a ratos toca arrimarse.
- **Cada uno acaba con su propia escena de botones.**
- Todavía sin conversaciones ni el jefe en este círculo: llegan en las próximas versiones.

Lo de las versiones anteriores está en [CAMBIOS.md](CAMBIOS.md).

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
| Derribar lo agrietado (Badajo) | Tres golpes fuertes: el pesado, el cargado, el 3.º del combo o en carrera |
| Primer y segundo hechizo | `Q` / `F` |
| Furia de Ánimas | `G` con la barra llena |
| Árbol de habilidades | `Esc`; dentro, **Opciones** lleva a los ajustes, a salir y a saltar al siguiente punto de control |
| Correr / agacharse | `Shift` / `Ctrl` |
| Fijar o soltar enemigo | Clic con la rueda del ratón |
| Cambiar de enemigo fijado | Girar la rueda |
| Cambiar entre primera y tercera persona | `V` |

El Farol y el Arco apuntan solos al enemigo fijado; si no hay ninguno, disparan hacia donde mira la
cámara.

Sin enemigo fijado, el personaje corre hacia donde pulses y la cámara gira aparte.

Se pueden cambiar en Opciones > Ajustes > Controles > Nueve Abismos.

### Con mando

Basta con enchufarlo. Nombres de un mando de Xbox; entre paréntesis, PlayStation. No vibra.

| Acción | Botón |
|---|---|
| Moverse / correr | Stick izquierdo / pulsarlo (L3) |
| Cámara / fijar enemigo | Stick derecho / pulsarlo (R3); un golpe de stick a un lado cambia de enemigo |
| Ataque ligero | X (□) |
| Ataque pesado; mantenido, cargado | Y (△) |
| Guardia y parada | LB (L1) |
| Esquivar y voltereta; saltar fuera de pelea | A (✕) |
| Rematar, levantar al hermano (mantener), interactuar | B (○) |
| Especial del arma y enganche | RB (R1) |
| Hechizos | LT (L2) + X o Y |
| Agacharse | RT (R2), mantenido |
| Furia | L3 + R3 |
| Armas | Cruceta izquierda y derecha |
| Cambiar de cámara | Cruceta arriba |
| Pausa y árbol de habilidades | Start |

En las decisiones, la cruceta elige la opción. En los menús, el stick izquierdo mueve el cursor, A pulsa y B vuelve.

## Instalar (en las dos PC)

1. Abre Minecraft Java 1.21.1 una vez desde el launcher y ciérralo.
2. Descarga el instalador de NeoForge **21.1.269** (o una 21.1 posterior) desde
   <https://neoforged.net>, ábrelo y elige *Install client*.
3. Pulsa `Windows + R`, escribe `%appdata%\.minecraft` y entra en la carpeta `mods`
   (créala si no existe).
4. Borra el `.jar` de la versión anterior y copia ahí `nueveabismos-0.75.0.jar`.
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
python3 herramientas/probar.py                 # todas las pruebas, con un resumen corto
python3 herramientas/probar.py PruebasPeleas   # solo una clase, o las que lleven un trozo de nombre
python3 herramientas/ver.py herramientas/tomas/ejemplo.txt   # dos juegos conectados que siguen un guion y juntan sus fotos
./gradlew runClient           # cliente de prueba (Jugador1)
./gradlew runClient2          # segundo cliente (Jugador2)
```

Con `-Ppruebas`, los dos clientes tienen una escena inventada, ajena a la historia: `/feria toda`, `/feria botones`, `/feria jefe` y `/bajar`
(deja a los enemigos sin apenas vida). En el juego normal esas órdenes no existen.

Cómo se escribe un círculo: `src/main/resources/data/nueveabismos/circulos/LEEME.md`.

Las texturas, los modelos y los textos se generan con cinco programas (necesitan Pillow y NumPy):

```
python3 herramientas/arte.py src/main/resources    # todo menos las armas, los hermanos, los enemigos y los efectos
python3 herramientas/armas.py src/main/resources   # las cuatro armas, con sus tres formas
python3 herramientas/menu.py src/main/resources    # menú de inicio; necesita las armas ya hechas
python3 herramientas/interfaz.py src/main/resources   # árbol, altar e interfaz de combate
python3 herramientas/hojas.py                    # láminas que se leen en las escenas (destripa)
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
