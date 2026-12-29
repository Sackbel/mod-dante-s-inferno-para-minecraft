---
name: pieza
description: Cómo construir una pieza del mod (escenario, enemigo, jefe, escena o ajuste) con calidad de juego propio y poco gasto. Usar al empezar cualquier pieza nueva de Nueve Abismos.
---

# Construir una pieza

1. **Leer lo justo:** la sección del plan, `guion/base.md`, `guion/tablas.md` y el archivo de esa parte. Abrir `RECETAS.md`, partir de lo que indique y, si algo nuevo va a repetirse, dejarlo general y apuntarlo allí.
2. **Plan breve, sin destripes:** qué va a notar quien juegue, qué se reutiliza, qué es nuevo y qué riesgo tiene. Pedir confirmación si no hay permiso previo.
3. **Primero que se juegue, luego que luzca:** la versión más simple que funcione con dos jugadores; después animación, efectos, sonido y luz.
4. **Pruebas junto con el código,** en la clase `Pruebas*` que toque. Con `probar.py`, solo esas.
5. **Una hoja de fotos** con todo lo que haya que mirar, siguiendo la skill `revisar`. Corregir todo de una vez y repetirla como mucho otra vez.

## Listón de calidad

**Escenario:** se reconoce de un vistazo, no se parece al anterior y guía con luz y forma, sin carteles. Alterna pelea, calma, tarea en común y sorpresa.
Ninguna sala es un pasillo vacío ni una caja. Cuando los hermanos se separan, los dos tienen algo que hacer.

**Enemigo:** silueta propia y un papel que cambie cómo se pelea. Avisa antes de cada golpe, con pose y sonido. El rojo es solo para pesados, élites y jefes.
Tiene respuesta clara (parry, esquiva, interrumpir o ayudar al hermano) y combina bien con los que ya existen.

**Jefe:** al menos tres fases que cambien las reglas, no solo el daño. Obliga a cooperar. Cada muerte se entiende.
Entrada, cambios de fase y final con escena de botones.

**Escena:** empieza tarde y acaba pronto; cada línea suena a quien la dice. Humor negro sin romper lo serio. Español algo antiguo y fácil. Una acción
que hacer vale más que un párrafo. Subtítulos siempre.

**Golpes:** al acertar se nota en la pantalla, el sonido, el enemigo y el ritmo, todo a la vez.
