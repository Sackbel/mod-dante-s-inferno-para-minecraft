# Nueve Abismos

Mod cooperativo para dos jugadores de Minecraft Java 1.21.1 (NeoForge). Dos hermanos, un
sepulturero y una campanera, descienden por los nueve círculos del infierno. Es una obra
original inspirada en la *Divina Comedia*.

El plan completo está en [PLAN.md](PLAN.md).

## Contenido de la versión 0.5.0 (fase 2)

- **Juego lineal:** menú propio y un solo camino. No hay inventario, construcción, hambre, clima ni
  mundo abierto. Los mundos normales de Minecraft no se tocan, pero tampoco se ven con el mod
  puesto: para jugarlos, usa un perfil sin él.
- **Dos hermanos:** cada jugador elige uno al empezar y solo puede usar su arma.
- **Segadora (Sepulturero):** guadaña rápida. Combo de 4 golpes, pesados que derriban, barren o
  lanzan por el aire, giro cargado y lanzamiento.
- **Badajo (Campanera):** martillo lento y demoledor. Combo de 3 golpes, onda que rompe guardias,
  batazo que estrella a unos enemigos contra otros y salto cargado.
- **Campanada:** frena durante 4 segundos a los enemigos cercanos. Se recarga en 12.
- **Caídas:** quien se queda sin vida cae durante 20 segundos y el otro puede levantarlo. Si caen
  los dos o se acaba el tiempo, vuelven al último punto de control.
- **Primer nivel:** arena, abismo (él se balancea en las raíces, ella tiende un puente con la
  campana), puerta que necesita a los dos y pelea final. Cada zona es un punto de control.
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
  se puede rematar. El remate cura 2 corazones y da 5 almas extra.
- **Almas:** 10 por Olvidado y 40 por Lapidario para quien los derrota. Se conservan al morir y al guardar.

## Controles

| Acción | Tecla |
|---|---|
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
| Levantar al hermano caído | Mantener `E` a su lado 3 segundos; un golpe lo interrumpe |
| Pesados del combo (Segadora) | Mantener clic tras el 2.º golpe (barrido) o el 3.º (ascendente, lanza por el aire) |
| Batazo (Badajo) | Mantener clic tras el 2.º golpe |
| Final lento (Segadora) | Pausa breve tras el 2.º o 3.er golpe y clic izquierdo |
| Empujón | Clic izquierdo con la guardia alta; rompe la guardia del Lapidario |
| Especial de la Segadora | `R`: lanzarla o recuperarla; mientras tanto se pelea con los puños |
| Especial del Badajo | `R`: campanada |
| Balancearse (Segadora) | `R` mirando a una raíz, teclas de movimiento para impulsarse y `Espacio` para soltarse |
| Tocar una campana (Badajo) | Golpearla |
| Furia de Ánimas | `Q` con la barra llena |
| Correr / agacharse | `Shift` / `Ctrl` |
| Fijar o soltar enemigo | Clic con la rueda del ratón |
| Cambiar de enemigo fijado | Girar la rueda |
| Cambiar entre primera y tercera persona | `V` |

Sin enemigo fijado, el personaje corre hacia donde pulses y la cámara gira aparte.

Se pueden cambiar en Opciones > Controles > Nueve Abismos.

## Instalar (en las dos PC)

1. Abre Minecraft Java 1.21.1 una vez desde el launcher y ciérralo.
2. Descarga el instalador de NeoForge **21.1.269** (o una 21.1 posterior) desde
   <https://neoforged.net>, ábrelo y elige *Install client*.
3. Pulsa `Windows + R`, escribe `%appdata%\.minecraft` y entra en la carpeta `mods`
   (créala si no existe).
4. Borra el `.jar` de la versión anterior y copia ahí `nueveabismos-0.5.0.jar`.
5. En el launcher, elige el perfil de NeoForge y pulsa Jugar.

## Jugar en LAN

1. Las dos PC deben estar en la misma red y tener el mismo `.jar`.
2. Jugador 1: **Nueva partida** (o **Continuar**). La partida se abre sola en la red local; permite
   el acceso si el firewall de Windows lo pregunta.
3. Jugador 2: **Unirse al compañero** y espera a que aparezca la partida.

La arena se puede jugar a solas para practicar. A partir del abismo hacen falta los dos.

## Desarrollo

Requiere Java 21.

```
./gradlew build               # crea build/libs/nueveabismos-<versión>.jar
./gradlew runGameTestServer   # pruebas automáticas
./gradlew runClient           # cliente de prueba (Jugador1)
./gradlew runClient2          # segundo cliente (Jugador2)
```

Las texturas y los modelos de objeto se generan con `herramientas/arte.py` (necesita Pillow):
`python3 herramientas/arte.py src/main/resources`
