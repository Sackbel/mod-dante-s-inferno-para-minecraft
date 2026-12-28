---
name: revisar
description: Revisión visual del mod con dos juegos conectados y una sola hoja de fotos. Usar para comprobar cómo se ve un escenario, enemigo, escena, menú o efecto.
---

# Revisar cómo se ve

1. Escribir un guion en `herramientas/tomas/` a partir de `ejemplo.txt`. Las órdenes se explican al principio de `herramientas/ver.py`; las del juego, en
   `prueba/EscenaPrueba.java`. Si enseña algo de la historia, llamarlo de forma neutra y no contarlo en el chat.
2. Todo lo que haya que ver, en un solo guion: de 3 a 8 fotos. Para una animación, varias seguidas con `espera 3`.
3. `python3 herramientas/ver.py <guion>` y mirar **solo** `build/tomas/hoja.png`. Abrir una foto suelta únicamente si un detalle no se distingue.
4. Comprobar, en las dos pantallas:
   - ¿Se entiende adónde ir y qué pasa? ¿Se distinguen los hermanos y los enemigos del fondo?
   - ¿Hay textos cortados, montados o sin traducir? ¿Algo flota, atraviesa o parpadea?
   - ¿Ven los dos lo que deben, y nada que sea solo del otro?
   - ¿Bajan los fotogramas por segundo frente al guion `ejemplo.txt` en esta misma máquina?
5. Apuntar todos los fallos, corregirlos juntos y hacer una segunda hoja. Si hiciera falta una tercera, decir por qué.

No enseñar la hoja al usuario si tiene algo de la historia.
