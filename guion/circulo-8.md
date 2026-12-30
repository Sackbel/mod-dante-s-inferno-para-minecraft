> **ALTO: este archivo destripa la historia.** Si vas a jugar, ciérralo.

# 12. Octavo círculo: Fraude

**Noche 8.** Un teatro sin fondo. Cada escenario imita un círculo anterior y está mal hecho. **Tema:** no saber quién es quién. **Tono:** risueño y siniestro.
Mezcla las ocho funciones de las armas.

**Enemigos:** Impostores (ligeros; copian a los hermanos con algún error), Tramoyistas (élites que cambian el decorado en plena pelea) y Titiriteros (pesados
que devuelven a la pelea a los vencidos mientras cuelguen de sus hilos). **Jefes menores:** la Compañía y la Madre. **Jefe:** la Serpiente de Máscaras.

## Recorrido

| Zona | Qué ocurre | Peleas |
|---|---|---|
| 1. La salida | **Falso final** | 1 |
| 2. Bastidores | El teatro por detrás; los falsos vecinos | 3 |
| 3. La Compañía | Representan el viaje de los jugadores, con sus decisiones reales. Jefe menor | 3 |
| 4. Los dos camerinos | Separados, cada uno con un hermano falso | 4 |
| 5. La casa | La Madre, jefe menor | 3 |
| 6. El foso | Todas las funciones de las armas | 3 |
| 7. El patio de butacas | Público de Impostores. Altar | 2 |
| 8. El escenario | Jefe | 1 |

## Escenas

### El falso final `[Ambos]`

*Al caer al octavo círculo encuentran una puerta con sol. Salen a Hondovalle. Todos despiertan. Suena música alegre, los vecinos los abrazan. Una voz lee un epílogo.
**Empiezan los créditos**, que imitan los del juego.*

Se puede caminar por el pueblo mientras pasan los nombres. Tres cosas están mal: la campana suena con David al lado, Sancha tiene los dos hijos del mismo tamaño y a
nadie se le mueven los labios cuando reza. Tras un minuto y medio aparece en los créditos:

> *Y con la colaboración de:* **NADIE**

`[A la vez]` **Los dos golpean la campana.** El cielo se rasga: es tela.

> **DANIEL:** Ya decía yo que me alegraba demasiado.

### La Compañía

Actores con máscaras de los hermanos repiten las decisiones de la partida y se burlan. Si Mencía se quedó bailando, la bailan. Si dejaron caer a Inés, la escena dura
más y no hay chiste. La obra acaba en el punto exacto en que están los jugadores, y los actores se vuelven a mirarlos.

### Los dos camerinos

*Se separan.* «No te mueras.» «Tú primero.» *Cada uno se reúne enseguida con su hermano… que es un Impostor guiado por el juego.* Pelea bien, bromea y, al rato,
pregunta por el secreto: *«¿Qué es lo que no me has contado?»*

Lo que se le conteste **se oye en el camerino del otro**. Se descubre al falso de una forma: decirle «No te mueras». Contesta:

> **FALSO HERMANO:** Nunca.

Si alguien tarda, el falso ataca por la espalda (daño, sin otra consecuencia). El reencuentro exige la prueba:

> **DAVID:** No te mueras.
> **DANIEL:** Tú primero.
> **DAVID:** Gracias a Dios.
> **DANIEL:** A Dios no lo he visto en ocho pisos.

### La casa: la Madre

*La cocina de casa, con cuatro sillas ocupadas. **Elvira** canta su tonada mientras remienda.*

> **ELVIRA:** Llegáis tarde. Se enfría la cena.

Quien empeñó la voz de su madre **no la reconoce** y ve desde el principio la máscara. Es la primera vez que aquella pérdida sirve de algo. El otro no quiere verla.

**Decisión 8.1, Secreto:** quedarse a cenar o levantarse de la mesa.

- **Ambos se levantan:** pelea normal. +3.
- **Uno se queda:** el otro empieza solo el combate y debe sacarlo de la silla.
- **Ambos se quedan:** cenan. Es una escena de un minuto, preciosa. La pelea empieza con media vida.

Al vencerla, la máscara cae sin cara debajo.

> **DANIEL:** ¿Se parecía?
> **DAVID:** *(si aún la recuerda)* Cantaba peor.

## Jefe: la Serpiente de Máscaras

Un cuerpo larguísimo cubierto con las caras de todos los que han aparecido.

> **SERPIENTE:** *(con la voz de Urraca)* ¿Quién miente aquí? *(con la de Inés)* ¿Tú? *(con la de Daniel)* ¿O tú?

**Si David no ha confesado:** lo dice ella. −12.

> **SERPIENTE:** *(con la voz de David)* «Te moriste, Daniel. En enero. Y me dio vergüenza decírtelo.»
> **DANIEL:** *(se toca el pecho)* …¿David?

**Si David confesó:** la Serpiente lo intenta y Daniel la interrumpe:

> **DANIEL:** Eso ya lo sé. ¿Tienes algo nuevo o solo repites?

- **Fase 1:** cada máscara trae un ataque de un jefe anterior.
- **Fase 2, pantallas que mienten:** cada jugador ve algunos avisos cambiados y el otro ve los correctos. **Hay que avisarse en voz alta.** El dorado del parry nunca miente.
- **Fase 3:** lleva las caras de los dos. Se protege cuando le habla uno; el otro ataca.

**Escena de botones:**

1. `[A la vez]` `E`: agarran una máscara cada uno.
2. `[Cada uno el suyo]` Cada pantalla enseña **el botón del otro**. Tienen que decírselo en voz alta. Margen de 4 segundos.
3. `[Cada uno el suyo]` Otra vez, con dos botones y 5 segundos.
4. `[Individual]` Daniel, clic izquierdo: abre la piel.
5. `[Individual]` David, clic izquierdo: hunde el Badajo.
6. `[A la vez]` machacar `E`: le arrancan la última máscara.

*Debajo está la silla plegable, vacía.*

---

## Cómo ha quedado

- **Peleas hechas (0.64.0), diecisiete:** `villa`, `bajotablas` (dos), `almacen`, `ensayo`, `corral`, una para cada hermano en `tocador_uno` y `tocador_dos` y otra en `vestuario_uno` y `vestuario_dos`, `guardarropa`, `calleja`, `remedos`, `concha`, `orquesta` y `patio` (dos).
  Con los dos jefes menores y el jefe suman las veinte.
- **Enemigos:** `Impostor`, `Tramoyista` y `Titiritero`; regla de pelea `java bastidor cada` (`circulo/Bastidor.java`), que sirve para los jefes. En los tramos separados, los impostores copian al hermano que no está.
- **Jefes menores hechos (0.65.0):** La Compañía (`Comico`, tres cuerpos) y La Madre (`Madre`), en `circulo/JefesOctavo.java`. Sus escenas de botones, `octavo.comicos` y `octavo.madre`, no guardan decisiones.
  La Compañía se burla de Mencía si bailaron con ella, y dice que ha quitado la escena de la niña si la dejaron. A quien empeñó la voz en el 4, La Madre le habla como una desconocida; si fue David, al final no sabe si se parecía.
  La cena empieza ella sola al llegar a la mesa; falta la decisión `octavo.cena` (`quedarse` o levantarse), que la pelea ya lee: si se queda uno, empieza sentado; si se quedan los dos, con media vida.

## Decisiones guardadas (hechas en la 0.66.0)

- **Escenas,** en `circulo/EscenasOctavo.java`: `vecinos` (los muñecos del almacén; el de Daniel está tumbado en una caja), `comedia` (la Compañía representa sus decisiones), `falso` (los dos tocadores, a la vez), `reencuentro`, `cena` (8.1) y `cartel`
  (el del descanso que estaba en blanco). La charla `carton.*`, al acabar en `bajotablas`, ya cuenta con que arriba olía a pan.
- **`octavo.secreto/sepulturero` y `/campanero`:** `contar` (+4) o `callar` (−2), lo que se le dice al falso y **el otro oye tras el espejo**. Daniel cuenta que tiene frío desde enero. David cuenta lo de enero si aún no lo había dicho; si ya lo dijo, que teme
  volver solo.
- **Daniel sabe que se murió** si se cumple `EscenasOctavo.sabeQueMurio(memoria)`: lo dijo David en el confesionario o lo ha oído aquí. **Lo mira la entrada del jefe:** si es falso, lo dice la Serpiente y resta 12; si es cierto, Daniel la interrumpe.
  Oído aquí no cuenta como confesar en voz propia para los finales (se lo decía a un muñeco): en la vigilia del 9 aún puede decírselo de cara.
- **`octavo.falso/hermano`:** `pasar`, `ceder` o `prueba` («No te mueras»; solo esta lo descubre sin puñalada). En la comedia ya se oye la respuesta falsa, «Nunca»: es la pista.
- **`octavo.cena/hermano`:** `quedarse` o `levantarse`. Si cenan los dos, La Madre cuenta lo del gallo que tocó a misa. Hay un cuarto plato, para el padre: «Vendrá más tarde». Sirve para Martín, en el 9.
- **El cartel:** «El entierro. Comedia en nueve actos», con David, Daniel y Urraca (vacante, si se quedó con Leonor), el difunto en blanco y «Autor: Nadie». Es el plan entero, a la vista. No nombrarlo más hasta el 9.
- **Fray Beltrán,** con `sexto.beltran` = `desacuerdo`, estaba escondido en el armario del guardarropa y se ha ido a dormir: **en el cierre entra en la cuenta** (uno más). Con `dejar`, no.
- «EL APUNTADOR» susurra en las peleas y, al acabar en la concha, dice que quien dicta es «Nadie». Puede volver en la pelea con la Serpiente.

## El falso final, como ha quedado (0.67.0)

- **Tres partes:** `octavo.sol` (salen al sol; Inés los recibe, y lo que se dicen depende de `tercero.ines`), el paseo (`java estreno`) y `octavo.desgarro` (la campana y la tela). No guarda decisiones.
- **El epílogo lo lee Nadie y no miente:** todas sus frases empiezan por su nombre («Nadie había barrido la plaza»). Conviene recordarlo en el 9.
- **Lo que está mal:** la campana suena con David abajo, los dos hijos de Sancha son iguales y a los que rezan no se les mueven los labios. Con las tres, los créditos corren el triple.
  Sin señalar: Mencía baila con nadie, los viejos han empatado, a nadie le debe nadie nada, y en los créditos hay despistes.
- **Inés dice que su padre está en el molino.** David le pide perdón antes de tocar, sabiendo que no es ella. No volver a usarla de cebo con la Serpiente más que con la voz.
- Los vecinos hablan a coro como «HONDOVALLE»: «Quedaos a cenar» anticipa a La Madre. «El Apuntador» se oye aquí por primera vez.
- Urraca, si sigue: a ella no la ha abrazado nadie, porque no fue vendida.

## La Serpiente y el cierre, como han quedado (0.68.0)

- **Entrada** (`octavo.sierpe`): una careta en el suelo que «se parece» a Daniel. Imita a Urraca, a Inés y a Daniel (salen como «¿URRACA?», «¿INÉS?»...) y, con la voz de David, dice lo de enero.
- **`octavo.enero`:** `sabida` (Daniel ya lo sabía y la interrumpe) o `descubierta` (lo dice ella, −12; David: «También es por eso», por el frío). **Desde aquí Daniel lo sabe siempre.** Con lo de la haba, en el 9 ya no queda ningún secreto de los pactos entre
  ellos, salvo lo que no se hayan dicho en voz propia: para eso, `Confesionario.dijo`.
- **Pelea:** la careta de cada jefe anterior, con su ataque; las luces que mienten (azul, Daniel; dorada, David); y la cara de los dos, que escucha a uno mientras el otro pega. A David, en broma, le toca decirle «No te mueras»: no sabe contestar.
- **Final** (`octavo.sierpe.fin`): dentro no hay más que una silla plegable, caliente. «¿De quién será?» «De nadie.» Los dos la conocen y ninguno lo dice. Sirve para el 9: quien se sentaba ahí acaba de irse.
- **Cierre** (`circulo/CierreOctavo.java`, `octavo.cierre`): la página es la tabla del reparto. Quince almas siempre, y fray Beltrán si estaba escondido (`sexto.beltran` = `desacuerdo`): la suma va de 84 a 99. El último es Lope el Cojo, que finge dormirse, se
  incorpora y se vuelve a acostar: nunca fue cojo.
- Si lo de enero se descubrió, hablan de ello: «Me lo tenías que haber dicho tú». «Cada mañana iba a decírtelo. Y te veía levantarte.» Al acabar, David nota frío por primera vez: «¿Ahora lo notas tú también?» Es la puerta del 9.
