# Nueve Abismos

Mod cooperativo para dos jugadores en LAN: Minecraft 1.21.1, NeoForge, Java 21. Código, textos y commits en español.

## Cómo se avanza

Si el usuario escribe «Siguiente» o pide continuar, usar la skill `siguiente`: la cola está en `ESTADO.md`. Él no elige skills ni piezas.
No jugará hasta que el mod esté terminado: no pedirle que pruebe versiones. Lo que no se pueda comprobar aquí se apunta en `ESTADO.md`.

## Reglas

- **Sin destripes.** El usuario va a jugar. En el chat, los commits, el README, el plan y los nombres de rama no se cuenta nada de la
  historia: ni giros, ni jefes, ni nombres nuevos, ni imágenes. Si hay algo que decidir sobre ella, se pregunta sin revelarla.
- Antes de programar, explicar qué se va a hacer y pedir confirmación, salvo que ya haya dado permiso.
- **Permiso permanente del usuario (28-12-2026):** siempre que algo esté terminado, subirlo todo a `main` cuando convenga, sin pedirle autorización.
- Juego 100 % lineal y 100 % cooperativo. Todo funciona con dos jugadores, con retraso de red y si uno se desconecta.
- Fluido con gráficos integrados: como mucho 16 enemigos vivos del círculo 5 en adelante (8 en los cuatro primeros) y 2 pesados; nada de crear objetos al dibujar cada fotograma.
- Todo el arte y los textos son originales.

## Gastar poco

- Leer solo lo de la tarea. De `PLAN.md`, la sección que toque. Del guion, `guion/base.md`, `guion/tablas.md` y el archivo de esa parte; nunca la carpeta entera.
- Buscar con grep y leer trozos. No abrir los modelos `models/item/*.json` ni `lang/*.json`: los genera `herramientas/`, y se cambian allí.
- Pruebas: `python3 herramientas/probar.py [Clase o trozo de nombre]`. Mientras se trabaja, solo las que tocan; todas antes de publicar.
- Ver el juego: `python3 herramientas/ver.py <guion>` abre dos juegos conectados y junta sus fotos en `build/tomas/hoja.png` (cerca de 1 minuto).
  Mirar solo la hoja, no las fotos sueltas. Está todo explicado al principio del archivo.
- No volcar registros enteros: están en `build/pruebas.log` y `build/tomas/registro.log`; se buscan con grep.
- Una pieza por chat (escenario, enemigos, jefe, escenas o ajustes). Al acabarla, cerrar como dice la skill `siguiente`.

## Dónde está cada cosa (`src/main/java/com/nueveabismos/`)

- `juego/`: `Partida` (vida de la partida, equipo, puntos de control), `Mapa` (base de los niveles: zonas, oleadas, citas, salas), `Progreso` (lo que se guarda).
- `circulo/`: constructor de círculos (`Obra` levanta, `Recorrido` comprueba, `Circulo` lo juega). Se escriben en archivos: leer `data/nueveabismos/circulos/LEEME.md`.
- `combate/`: `Combate` (servidor), `Movimiento` (datos de cada golpe), `Paquetes` (red), `Efecto` (aviso de efectos), `Magia`, `Disparos`, `Caidos`.
- `entidad/`: `EnemigoAbismo` (base: acciones, aguante, turnos, parry) y una clase por enemigo.
- `escena/`: `Escena` y `Paso` (cómo se escribe), `Marcha` (servidor), `Cita` (el aviso), `Lectura` y `Voces` (conversaciones), `Faena` (tareas).
- `almas/`: almas, árbol, mejoras y bendiciones.
- `client/`: `Efectos`, `EscenaCliente`, `Controles`, `Menus`, `Interfaz`, `Hud`, `*Modelo` (poses de enemigos), `AnimacionJugador` y `Esqueleto` (poses de los hermanos).
- `prueba/`: pruebas automáticas; `EscenaPrueba` tiene las órdenes de prueba (`/nivel`, `/zona`, `/ver`, `/feria`...).

Las texturas, los modelos y los textos salen de `herramientas/`; el README dice qué hace cada programa.

## Trampas conocidas

- En las pruebas, el terreno lejano tarda en ponerse en marcha: esperar con `enMarcha` o dejar margen en `timeoutTicks`.
- Aquí no hay tarjeta gráfica ni sonido: los fotogramas por segundo solo sirven para comparar entre sí, y el sonido queda en `ESTADO.md` para comprobarlo al final.
