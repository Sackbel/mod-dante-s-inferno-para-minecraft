---
name: siguiente
description: Hace la próxima pieza de la cola de ESTADO.md y dice al usuario cuándo abrir otro chat y con qué modelo. Usar cuando el usuario escriba «Siguiente», pida continuar con el mod o pregunte qué toca ahora.
---

# Siguiente pieza

El usuario no elige skills ni piezas: lo lleva todo esta. Siempre manda el mismo mensaje.

1. Leer `ESTADO.md` y tomar la primera pieza sin marcar. Si hay notas para ella, tenerlas en cuenta. Una sola pieza por chat.
2. Si es demasiado grande para un chat, partirla en la cola y hacer solo la primera parte.
3. Hacerla con la skill `pieza`, y comprobar cómo se ve con `revisar`. El plan es breve y sin destripes; se pide confirmación
   solo si el mensaje del usuario no da ya permiso.
4. Antes de publicar, actualizar `ESTADO.md`: marcar la pieza, dejar en «Notas para la siguiente» lo que ahorre volver a investigar (como mucho
   10 líneas, borrando lo que ya no sirva) y pasar a «Por comprobar al final» lo que aquí no se pueda comprobar. Sin destripes.
5. Publicar con la skill `publicar`. Se sube a `main` sin preguntar: hay permiso permanente, y los chats nuevos parten de ahí.
6. Siempre que la pieza quede publicada en `main`, crear el chat siguiente con `create_session` (repositorio `sackbel/mod-dante-s-inferno-para-minecraft`, modelo de la siguiente fila de la cola, prompt exacto: `Siguiente. Tienes permiso para todo, incluido subirlo a main.`, y como entorno el llamado «Nueve Abismos», cuyo `environment_id` da `list_environments`). Si la pieza no quedó publicada, no crear nada: decirlo y dejar la pieza sin marcar.
7. Acabar siempre con este cierre, y nada más sobre los pasos siguientes:

   > **Chat siguiente abierto** con **<modelo de la próxima pieza>**: sigue solo. (Si no se pudo abrir, decirlo y dar el mensaje de ESTADO.md para pegarlo a mano.)

Si el usuario pregunta algo suelto, contestar sin empezar una pieza. Si algo queda a medias, decirlo y dejar la pieza sin marcar, con lo que falta en las notas.
