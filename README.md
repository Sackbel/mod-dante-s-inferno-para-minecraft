# Nueve Abismos

Mod cooperativo para dos jugadores de Minecraft Java 1.21.1 (NeoForge). Dos hermanos, un
sepulturero y una campanera, descienden por los nueve círculos del infierno. Es una obra
original inspirada en la *Divina Comedia*.

## Contenido de la versión 0.1.0 (fase 0)

- **Segadora:** guadaña de hueso y raíces, irrompible y con un bloque extra de alcance.
- **Olvidado:** enemigo básico del Limbo, con animaciones de reposo, caminata y ataque.
- **Almas:** cada Olvidado da 10 almas a quien lo derrota. Se conservan al morir y al guardar.
- **Marcador:** cada jugador ve sus almas y las de su compañero.

## Instalar (en las dos PC)

1. Abre Minecraft Java 1.21.1 una vez desde el launcher y ciérralo.
2. Descarga el instalador de NeoForge **21.1.269** (o una 21.1 posterior) desde
   <https://neoforged.net>, ábrelo y elige *Install client*.
3. Pulsa `Windows + R`, escribe `%appdata%\.minecraft` y entra en la carpeta `mods`
   (créala si no existe).
4. Copia ahí `nueveabismos-0.1.0.jar`.
5. En el launcher, elige el perfil de NeoForge y pulsa Jugar.

## Jugar en LAN

1. Las dos PC deben estar en la misma red y tener el mismo `.jar`.
2. Jugador 1: crea un mundo en creativo, pulsa `Esc` > **Abrir en LAN** y permite el acceso
   si el firewall de Windows lo pregunta.
3. Jugador 2: **Multijugador** y espera a que aparezca la partida.

Los objetos están en la pestaña **Nueve Abismos** del inventario creativo. Los Olvidados
todavía no aparecen solos: usa su huevo. Para que ataquen, pasa a supervivencia con
`/gamemode survival` y una dificultad distinta de pacífico.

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
