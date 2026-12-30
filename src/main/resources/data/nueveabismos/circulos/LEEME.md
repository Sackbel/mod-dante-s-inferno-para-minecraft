# Cómo se escribe un círculo

Una carpeta por círculo. `circulo.txt` es el primero y dice qué otros se leen (`incluye temas.txt salas.txt zonas.txt`). El ejemplo completo es `feria/`, que es inventado.
Lo que cuelga de una línea va debajo, metido con espacios. `#` es un comentario. Si algo está mal, el error dice archivo y línea.
Se avanza hacia +Z y **+X queda a la izquierda**. Dentro de una sala todo se mide desde su centro; `giro` 0 mira a +Z, 90 a −X, −90 a +X.

**Para añadir uno:** la carpeta, su línea en `circulo/Circulos.java` (el primero es el nivel 11) y, si tiene algo propio, una clase como `circulo/Feria.java`.
**Para comprobarlo:** `python3 herramientas/probar.py PruebasCirculos` (15 s: lo levanta, lo anda, lo juega entero y vuelve a cada punto de control).
**Para verlo:** `/nivel 11`, `/zona n` y `/sala nombre x z giro` en un guion de `ver.py`; de modelo, `herramientas/tomas/circulo.txt`; los del primero, `nivel11a.txt` y `nivel11b.txt`. Una escena: `/solas` (se juegan solas), `/escena nombre` y `/salta paso`; de modelo, `escenas11a.txt`.

## circulo.txt

`altura y` (del suelo 0; el mundo va de 0 a 255) · `ambiente hondo|tarde|ocaso|noche|alba|sima|limbo|osario|archivo|huracan|palacio|grasa|comilona|tripas|bilis|oro|mina|empenos|ceca|tesoro|pantano|hundido|sentina|herejia|cereria|cripta|ceniza|sangre|bosque|remanso|tala|yermo|batalla|retirada|comedia|tramoya|funcion|nocturno|hogar|cimientos|gala|silencio|hielo|ventisca|vigilia|fondo|apagado` · `siguiente nivel` · `incluye archivos...`

## Temas y piezas

`tema nombre` lleva debajo las nueve partes, cada una con sus bloques: `suelo hondo muro pilar remate techo luz escalon baranda`.
`stone*4 gravel` reparte cuatro a uno, a manchas. Los bloques del mod llevan `na:` delante (`na:reja`); los estados, entre corchetes.

`pieza nombre`: atrezo dibujado. `letra m oak_planks` y luego `capa mm|m.` de abajo arriba, con las filas separadas por `|`. El punto no toca lo que haya.
Atrezo del mod: `na:anima`, `na:lapida` y `na:ataud` (con `facing` y `tipo` de 0 a 3), `na:ataudes`, `na:cajones`, `na:osario`, `na:balanza` y `na:papeles`.
`capa*3` repite; `bajo` sustituye el suelo.

## Salas

| Línea | Qué hace |
|---|---|
| `en x y z` | Centro; `y` es el suelo |
| `forma rectangular\|ochavada\|redonda\|irregular\|cruz ancho largo` | Medidas del centro al muro, de 4 a 60 |
| `tema t` · `muro 8` (0: abierta al vacío) · `techo` · `pilares 8` (cada cuánto; 0, ninguno) · `roto 3` (muros desiguales) · `hondo 3` (grosor) | |
| `pon pieza x z [giro 0-3] [alto]` · `esparce pieza cuántas [separación]` | El suelto respeta caminos y sitios que se usan |
| `tarima x z x z alto` · `foso x z x z hondo` | Con escalones: siempre se sube |
| `vacio x z x z` | Agujero al abismo |
| `bloques x y z x y z suelo` | A mano: una parte del tema o bloques |
| `altar x z` · `losa nombre x z` · `campana nombre x z` · `brasero nombre x z alto` · `raiz x z alto` · `palanca nombre x z [alto]` | |
| `compuerta nombre x z x z alto [tipo] [abierta]` | Una puerta dentro de la sala: para muros que se mueven |
| `adorno nombre` | Escrito en Java |

## Uniones: `union a b tipo`

- `pasillo` cerrado, `sendero` sobre el vacío, `puente NOMBRE` que aparece y desaparece, `raices` para balancearse y `caida x z` (agujero en el suelo de `a`, encima de `b`).
- Debajo: `por x z` (puntos de paso, medidos desde el origen del círculo), `ancho 5`, `alto 5`, `baranda`, `tema t`.
- `puerta nombre [reja|zarza|roca|ataudes|cajones] [principio|medio] [abierta]`. En una caída es una trampilla. Sin decir dónde, va al final.

## Zonas: `zona nombre [segundas]`

Cada una es un punto de control y se cumple línea a línea. `segundas`: ya llevan la segunda arma. Lo primero es `punto`; la última zona acaba en `salida`.
`ambiente x` cambia la luz solo en esa zona.

| Línea | Se cumple |
|---|---|
| `punto sala x z giro` | Al momento. A media zona, cambia adónde se vuelve al caer |
| `titulo t` · `hablar frases...` · `abrir puertas...` · `cerrar puertas...` | Al momento |
| `escuchar` · `pausa ticks` | Al callar las voces, o al pasar ese tiempo |
| `llegar sala [x z radio]` | Cuando están los dos |
| `pelea sala` | Al caer todos. Debajo, `oleada [dura] olvidado*3 lapidario@4,-2` y las reglas que haga falta, `java nombre datos...`. Con `!` (`olvidado!*2`), con doble firma: protegido hasta que lo hieren los dos |
| `tarea boton sala x z texto veces` | Cuando cada uno lo ha hecho esas veces. Botón: `accion`, `golpe`, `guardia` o `salto` |
| `pisar losa [losa]` | Con las dos a la vez |
| `tocar campana [mientras losa] [tiende puente ticks]` | Al tocarla. El puente se puede volver a tender el resto de la zona |
| `prender brasero-o-zarza` | Con una flecha |
| `tirar palanca` | Cuando Daniel tira de ella de lejos con la Segadora (16 bloques, a la vista). En las pistas, `%s` es la tecla |
| `cita escena sala x z [sola]` | Al acabar la escena. `sola`: empieza sin aviso. `aparte`: igual, y cada hermano la ve desde donde está (tras un `separados`) |
| `java nombre datos...` | Cuando lo diga la clase |
| `compania quien escena` | No es una orden: durante toda la zona, y desde que se vio esa escena, ese vecino va con ellos. En las peleas y separados se aparta |
| `java feretro sala x z sala x z` | Llevar un ataúd entre los dos de un sitio al otro, sin separarse |
| `java derrumbe sala` | El suelo de esa sala larga (sin muros) se cae detrás de ellos. Va antes de un punto nuevo |
| `separados` | Debajo, `sepulturero` y `campanero`, cada uno con su lista; se cumple cuando acaban los dos |

Reglas de pelea para cualquier círculo (`circulo/Reglas.java`): `java leccion [espera] golpe parry...` (consejos, `pista.leccion.*`), `java desprendimiento cada`
(caen piedras), `java llamado` (todos van a por uno, por turnos) y `java tapar cuántos x z x z` (ataúdes abiertos de los que salen Rastreros hasta que los tapan).
De `circulo/ReglasPalacio.java`: `java rafagas [campana]` (viento de lado que también arrastra a los enemigos), `java velados [radio]` (lejos del Farol casi no se los hiere:
solo en zonas con `farol`) y `java baile cada` (los dos en el aro de luz los embelesan; si no, los Amantes se desatan). Al `cerrar` la puerta de entrada, antes un `punto` dentro.

Enemigos: `olvidado`, `rastrero` y `cantero` (ligeros), `escribano` (élite), `lapidario` (pesado); del segundo, `amante` (ligero, mejor en número par), `celosa` (élite: cose a los
hermanos; hacen falta los dos) y `lecho` (pesado: agarra); del tercero, `boca` (ligera: come caídos y crece, si no la interrumpe un golpe fuerte),
`trinchante` (élite: arrastra con un garfio y lo parte el otro hermano) y `cebado` (pesado: por la espalda duele más; al morir se hincha y revienta, y se le puede empujar);
del cuarto, `acunado` (ligero: al caer suelta monedas, y otro que las recoja crece), `tasador` (élite: pone precio a un hermano, y solo el otro lo hiere bien) y `arca` (pesado:
cerrada no le duele; la abren un parry, los golpes fuertes o sus propios ataques, y se traga las monedas sueltas para curarse); del quinto, `furioso` (ligero: la ira le crece
si no lo golpean, y cualquier golpe se la quita), `atizador` (élite: su tambor los enfurece; se lo corta un golpe fuerte o la campanada) y `ancla` (pesado: lanza el ancla y queda atado;
si un hermano se planta encima no la arranca y se rinde. Al volver barre lo que haya entre los dos, también a los suyos: necesita sitio, de 5 a 12 bloques);
del sexto, `predicador` (ligero: su sermón cura a los demás; lo corta cualquier golpe; cuatro como mucho por oleada), `penitente` (élite: si acaba de azotarse, devuelve parte de lo que le pegan de
cara; a la espalda, no) y `relicario` (pesado: tres reliquias que rompen los hermanos por turnos; vacío le duele más, hasta que recoge los huesos. También los hace brotar bajo los pies de los dos);
del séptimo, `mesnadero` (ligero: un golpe fuerte lo pasa al bando de los hermanos un rato; si lo hieren, vuelve), `centauro` (élite: carga contra uno, y lo tumba el otro si le pega mientras corre; necesita sitio, nada de calles
de cinco) y `arbol` (pesado: la corteza para la mitad; a ratos llora: si nadie lo toca se abre y le duele más, y si le pegan se cura y se revuelve).

Del segundo círculo, fuera de las peleas: `java vendaval sala x z [campana]` (hay que llegar allí con ráfagas de lado) y
`java velado puente sala x z` (el puente solo existe junto al Farol; debajo, `abrir puente`). Una zona con `farol` da la segunda arma solo al Sepulturero.
`java figura quien sala x z giro` (alguien que ya está ahí al llegar; la escena siguiente lo aprovecha), `java bailan sala x z` y, en una pelea, `java avisa tick frase...`
(lo que grita la compañía desde el Farol: la primera en ese tick, y luego una por minuto).

Del tercer círculo: `java cienaga sala x z` (cruzar los dos sin quedarse en el `na:cienaga`: al que se hunde lo saca su hermano; en una pelea, sin datos),
`java cuchilla sala x z` (cruzar una sala mientras una hoja la corta de lado a lado; en una pelea, sin datos, y también corta a los enemigos) y `java arquero sala x z variante`. `na:lodo` frena al andar. Las puertas también
pueden ser de `sebo`, `dientes` o `carne`. La segunda arma de David llega con `segundas`. El adorno `valle` levanta el terreno de alrededor de una sala al raso.
`java puntal puerta sala x z sala x z` (uno la aguanta mientras pasa el otro, y al revés; detrás va `abrir puerta`), `java saliva sala meta x z [sala x z]...` (una riada que
persigue hacia +Z; los sitios del final son nervios que la paran a golpes) y `java marea sala x z` (ácido que sale de las charcas de `na:acido` y cubre el suelo llano: a salvo, un
bloque más alto; en una pelea, sin datos). Solo de pelea: `java cebo cada` (cae carne, y las `boca` van a comérsela), `java maestresala` y `java tenia`
(las dos peleas especiales, `circulo/JefesTercero.java`; la segunda lleva dos `tenia` en su oleada: una vida y dos cuerpos), y `java gargantas` (el jefe, `circulo/BestiaTercero.java`: tres `garganta`, y usa también la sala `corazon`). Bloques: `na:mucosa`, `na:tripa`, `na:muela`, `na:saliva` y `na:acido`. Adornos de `circulo/Entranas.java` que valen para cualquier
sala cerrada: `boveda`, `anillos`, `colmillos`, `tendones` y `babas`. La bóveda y las paredes ocupan sitio: en esas salas, `pon` en vez de `esparce`.

Del cuarto círculo: `java acarreo sala x z` (vagonetas que cruzan por los carriles del adorno `carriles`; si en la sala hay una palanca, las para un rato; en una pelea, sin datos)
y `java tren sala sala x z` (los lleva en marcha de una sala a otra; la vía la tiende el adorno `via` de la primera, que va la última del archivo, y su ruta está en `circulo/Tren.java`).
`java avenida sala x z` (dos canales con oro fundido detrás; Daniel y David se abren las esclusas por turnos; la sala lleva seis `compuerta` y tres `palanca` con los nombres y sitios de
`circulo/Avenida.java`, y detrás va `abrir` con las seis) y `java prensas sala x z` (tres filas de tres prensas: en cada golpe una se queda arriba; las bancadas, del adorno `prensas`; en una
pelea, sin datos). Puertas `tablero` (tablones que aparecen) para una `compuerta` y `oro` para una unión. Bloques: `na:oronegro`, `na:mena`, `na:colada` (no sostiene), y con `tipo`: `na:monedas`, `na:genero`, `na:postor`, `na:vagoneta`, `na:minero` y `na:recuerdo`; y `na:cajetines` y `na:cuno`.
Las dos peleas especiales, `java tuerto` y `java yelmo`, están en `circulo/JefesCuarto.java`; la segunda inclina el suelo (`Efecto.Clase.LADEO`, que ladea la cámara, y `Paquetes.Empuje`).
El jefe, `java coloso` (`circulo/ColosoCuarto.java`): sus tres reglas usan las palancas `techo_uno` a `techo_cuatro` de la sala `tesoro`.
`java deuda` (sin datos): cobra una sola vez lo acordado en la escena de antes (`circulo/EscenasCuarto.java`).
Solo de pelea: `java puja cada` (sale un lote y se lo lleva quien junte más gente encima: los dos hermanos ganan siempre; `circulo/Puja.java`). Las monedas del suelo son `entidad/Calderilla.java`.

Del quinto círculo: `viaje sala` en una zona (no es una orden, como `compania`): esa sala parece ir en marcha hacia +Z durante toda la zona, también en las peleas
(`circulo/Paisaje.java` mueve lo de alrededor; la sala va sola, sin uniones, con los adornos `barca` y `mar`). `java travesia sala remar escollo fuga...`: lo que hay que hacer por el camino,
en ese orden y repetible. `java zarpar sala sala x z`: a negro y a otra sala igual, cada uno en su sitio (`Efecto.Clase.NEGRO`). `java manos sala x z`: como `cienaga`, en charcos de `na:aguanegra`.
`na:aguanegra` y `na:corriente` (la que corre) no sostienen: sin fondo debajo devuelven al punto; con un suelo a un bloque, se vadean. También `na:junco`, `na:alga` y `na:furioso` (`tipo` 0 a 3).
Lo que el Badajo echa abajo con tres golpes fuertes, de `na:agrietado`: en una unión, `puerta nombre muro medio`; en una sala, `compuerta nombre x z x z alto muro` o `columna nombre x z giro alto [argolla] [encima] [serrada]`,
que cae hacia el giro (0 a +Z, 90 a −X, −90 a +X) y deja suelo donde no lo había; con `encima`, cae sobre suelo firme y queda un bloque más alta. En las zonas, `derribar nombre` (con argolla hacen falta los dos: cuando la base cede, Daniel tira con la Segadora; separados, solo
sirve sin argolla y para el campanero). Al empezar una zona posterior ya está en el suelo. `Obra.embalsar(nombre, celdas)`, desde un adorno: agua honda que `abrir nombre` vacía a la vista. Una acción de Java se entera
de esos golpes con `Accion.mazazo`. El adorno `cercado` pone al borde una valla del estilo del tema y deja libres los caminos. `na:manos`: barro con manos, de adorno.
`java sigilo sala x z desde x z [x z]...` (pasar entre parejas de `furioso` que riñen, medidas desde la sala `desde`, de la primera a la última según se avanza: cada tanto se callan y miran hacia
donde empezó el camino; hacen falta restos de dos de alto tras los que ponerse, a más de dos bloques y medio de cualquier pareja; `circulo/Sigilo.java`) y `java estampida sala x z campana desde x,z x,z! ...` (huir por esos
puntos con una multitud detrás, hasta atar y tocar esa campana; «!»: paso atrancado; se levantan los `na:furioso` de adorno a los lados; `circulo/Estampida.java`). Los dos miden el suelo con `circulo/Ruta.java`.
Lo que una acción quiera que se lea en cada momento, con `Accion.aviso`: sale en el acto y manda sobre la pista del archivo.
Solo de pelea: `java rina cada` (dos `furioso` se pelean entre sí: si se meten los dos hermanos, los tumban; `circulo/Rina.java`). En una sala en marcha, las oleadas suben por la borda.
Las dos peleas especiales, `java viejos` (en `banco`) y `java manojo` (en `fosa`), están en `circulo/JefesQuinto.java`. Van tras otra pelea en la misma sala, con un `punto` en medio; para verlas,
`/pelea viejos` y `/pelea manojo`: esa orden admite también el nombre de una regla de Java.
El jefe, `java barquero` (`circulo/BarqueroQuinto.java`): en la sala `quilla`, con sus tres `mastil_*`, y debajo la sala `hondon`, a la que no llega ningún camino. Asoma por los huecos del adorno `volcada`.
Un enemigo que baje más de nueve bloques bajo la sala se da por caído al abismo (`Circulo.seCae`).
`java calma` (sin datos): resume en una sola decisión lo que cada uno contestó en la escena de antes (`circulo/EscenasQuinto.java`).
Del sexto círculo: `java guia sala x z sala x z [sala x z]... [filas]` (el Farol guía ánimas hasta un sello: lo primero es el sello y lo demás, dónde espera cada una; siguen los pasos de la luz si va en la mano o en
el suelo, a menos de 7 bloques y sin correr, y a oscuras se vuelven; sirve también en la parte del sepulturero de un `separados`. Detrás, `abrir` con la puerta de tipo `sello`; `circulo/Guia.java`),
`java filas sala x z [campana]` (hileras de rescoldo que arden por turnos; la campana las ahoga un rato; las pinta el adorno `filas`, con la sala de 25 o más de largo; en una pelea, sin datos; con `filas` al final de `guia`,
las dos a la vez, y el fuego espanta a las ánimas; `circulo/Filas.java`) y `java rostros sala x z` (las `na:estatua` de la sala se vuelven según quién pase; `circulo/Rostros.java`). Puertas `sello` para una unión y `cera` para una `compuerta`.
Bloques: `na:rescoldo`, `na:llama` (solo se ve: ni quema ni alumbra), `na:sello`, `na:cera`, `na:cerablanda` (frena) y, con `tipo`, `na:cirio`, `na:estatua` y `na:pulpito`. Para verlo: `nivel16a.txt` a `c`.
`java candela sala x z sala x z...` (llevar una llama en la mano de un cirio a otro, en ese orden: aguanta 64 ticks en cada mano, así que se la pasan con la tecla; si se apaga, se vuelve al último encendido. En cada sitio,
`pon hachero x z`, y entre uno y otro de 22 a 36 bloques; `circulo/Candela.java`) y `java celosias sala x z` (los `na:confesionario` de la sala se encienden al pasar; `circulo/Celosias.java`). Puerta `madera` para una unión.
Bloques con `tipo`: `na:nicho`, `na:confesionario`, `na:tubo` (órgano) y `na:cruzado` (gente de ceniza). Adornos de `circulo/Presbiterio.java` para cualquier sala cerrada: `nichos` y `arcos_bajos`. `fachada` pone torres y rosetón por fuera. Para verlo: `nivel16d.txt` a `f`.
Los nombres de adornos, acciones y escenas son de todos los círculos: si uno se repite, el juego lo dice al arrancar. En un `suelo`, nada de `mud`: es más bajo y deja la sala sin sitio para pelear ni atrezo.
Solo de pelea: `java culpa cada` (a un hermano le cae encima; si el otro se le arrima un par de segundos, tumba a los enemigos de alrededor, y si no, le duele; `circulo/Culpa.java`). `java filas`, sin datos, también vale dentro de una pelea en `ardientes`.
Las dos peleas especiales, `java inquisidor` (en `tribunal`: pone y quita sus cuatro cirios, a 8 y 7 del centro) y `java voces` (en `coro`: cuatro `voz`, la primera es la de verdad), están en `circulo/JefesSexto.java`. Para verlas, `/pelea inquisidor` y `/pelea voces`.
El jefe, `java papa` (`circulo/PapaSexto.java`): en la sala `altar_mayor`, con sus cuatro braseros `ascua_*` (los enciende y apaga él: no usarlos en otra orden). Su entrada y su final suben a las gradas del adorno `retablo`.
Para verlo: `/pelea altar_mayor`, `tomas/peleas36.txt`, `peleas36b.txt` (gestos), `escenas36a.txt` (entrada), `escenas36b.txt` (final) y `cierre36.txt`. Una acción de Java se entera de las flechas de ceniza con `Accion.flecha`, y las pruebas llegan a ella con `Circulo.mecanica(Clase)`.
Del séptimo círculo: `java ceniza sala x z [borbotones]` (la mejora del Arco: cruzar el `na:hirviente` de esa sala; donde cae una flecha se cuaja una plancha de `na:costra` de cinco de ancho que dura 170 ticks, tres a la vez,
y el sepulturero la asienta de un golpe y gana 220 más; al rojo, `na:costraviva`, está a punto de ceder; con `borbotones`, revientan las que nadie asienta; vale en la parte del campanero de un `separados` y, sin datos, en una pelea; `circulo/Ceniza.java`).
La sala la prepara el adorno `hervor` (río de orilla a orilla, un bloque por debajo del suelo, y un islote si mide más de 20 de largo), que crea la puerta `cuajo_SALA`: detrás de la orden, `abrir cuajo_SALA`. De otra forma, `Obra.cuajar(nombre, celdas)`. `na:hirviente` no sostiene: devuelve al punto.
`java embestida sala x z` (algo recorre de punta a punta la calle en la que esté un hermano; avisa 48 ticks antes; las tres calles y sus huecos, del adorno `calles`, para una sala de 26 por 30; en una pelea, sin datos, y arrolla a los enemigos; `circulo/Embestida.java`) y
`java ramas puerta puerta...` (se apartan solas si los dos se quedan quietos delante; a golpes también ceden, y queda en la decisión `septimo.ramas`: `cortadas` o `respetadas`; detrás, `abrir` con las mismas; `circulo/Ramas.java`). Puerta `rama` para una unión.
Bloques: `na:paves` (escudos), `na:corteza`, `na:rama` y, con `tipo`, `na:panoplia` y `na:arbolado`. Adornos: `rio` (alrededor), `playa`, `arboleda` y `espesor` (terreno y árboles de alrededor). El plano del laberinto está dibujado en `circulo/Septimo.java`. Para verlo: `nivel17a.txt` a `e`.
`java flores sala x z sala x z...` (lo primero, donde se dejan; lo demás, una flor para Daniel y otra para David, por turnos: cada uno solo ve brillar las del otro; `circulo/Flores.java`) y
`java tronzador columna sala x z` (la sierra de dos: tiran por turnos, uno a cada lado, y a compás corta el doble; `circulo/Tronzador.java`). La columna se escribe en ese mismo sitio con `serrada` al final: es de madera, no la derriba el Badajo y cae de puente; detrás, `abrir columna`.
`zarpar` sirve también sin barca: entonces no suena a agua. Bloques: `na:veta` (madera cortada, con `axis`), `na:sierra` y, con `tipo`, `na:tajadera` y `na:fosal`. Adorno `ladera`: terreno bajo que sube alrededor de una sala al raso, de tocones o de cruces. Todo en `circulo/Talas.java`. Para verlo: `nivel17f.txt` a `h`.
`java saetas sala x z [puerta puerta...]` (tiran por turnos desde los dos lados: tapa algo macizo por ese lado, la guardia propia o la de un hermano a menos de 2,6 bloques; las puertas son `compuerta` de lado a lado que apartan
a golpes el sepulturero y el campanero, una cada uno; detrás, `abrir` con las mismas; en una pelea, sin datos, y también hiere a los enemigos; `circulo/Saetas.java`) y `java retirada sala x z` (una multitud corre hacia -Z por una sala larga:
arrastra a quien va solo, y se abre si van a menos de 2,4 bloques o hay algo macizo delante; en cada oleada, un caballo que hay que esquivar; en una pelea, sin datos; `circulo/Retirada.java`). La gente es `circulo/Gentio.java`: figuras que solo se ven, 36 como mucho.
Puerta `fila` (gente hombro con hombro) para una `compuerta` de un bloque de alto. Bloques con `tipo`: `na:batallador` y `na:montura`. Piezas `mantelete` (tapa por los lados) y `parapeto` (tapa por delante). Adorno `huestes`: las dos laderas con sus ejércitos, solo entre las salas de `Huestes.SALAS`.
Todo en `circulo/Huestes.java`. Para verlo: `nivel17i.txt` a `l`.
Solo de pelea: `java pendon cada` (sale un pendón que se cae: uno lo sostiene sin pegar y todos van a por él, y el otro lo defiende; si aguanta, tumba a los de alrededor y los cura; si no, se crecen; `circulo/Pendon.java`).
Las dos peleas especiales, `java minotauro` (en `coso`: pone y quita sus cuatro escudos, a 12 y 8 del centro) y `java verdugo` (en `tajo`), están en `circulo/JefesSeptimo.java`. Para verlas, `/pelea minotauro` y `/pelea verdugo`.
El jefe, `java tome` (`circulo/TomeSeptimo.java`): en la sala `fosa`, con la zanja de `na:hirviente` del adorno `fosa_comun`, que la pelea cruza con `Ceniza` y a veces tapa entera con `na:paves` (y destapa al acabar).
Un `mesnadero` con `escudar(true)` se queda clavado en su puesto y solo cede al Badajo o por la espalda. Para verlo: `/pelea fosa`, `tomas/peleas37.txt`, `escenas37a.txt` (entrada), `escenas37b.txt` y `c` (final) y `cierre37.txt`.
`java descansa sala` (tras la escena del sitio apartado: deja allí a quien se quede, según lo decidido; `circulo/EscenasSeptimo.java`). Para verlo: `escenas17a.txt` a `d`.
Del octavo círculo: `java contrapeso sala x z` (dos pasarelas que cuelgan de la misma soga: si uno le saca más de cinco bloques al otro, o van los dos por la misma, se vencen y vuelven al último descanso; cada telón se levanta con el torno
de la pasarela de enfrente; todo lo pone el adorno `pasarelas`, para una sala de 12 por 26 sin muro; detrás, `abrir contrapeso_0 contrapeso_1 contrapeso_2 contrapeso_3`; `circulo/Contrapeso.java`),
`java comediantes sala x z x,z x,z...` (muñecos que solo andan si ninguno de los dos los tiene en pantalla; lo primero es el telón que uno desata mientras el otro vigila, y lo demás, dónde espera cada muñeco; detrás, `abrir` la puerta;
`circulo/Comediantes.java`) y `java focos sala decorado decorado decorado` (cada hermano sigue su foco, que solo anda con los dos dentro; en el último acto cada uno ve solo el del otro; los caminos están en `circulo/Focos.java`).
Un decorado de quita y pon es una puerta más: `Obra.decorado(nombre, celdas)` desde un adorno, y `abrir` y `cerrar` en las zonas (los que comparten sitio, cerrar uno antes de abrir otro). Puerta `telon`, para una unión o una `compuerta`.
Bloques: `na:telon`, `na:lona` y, con `tipo`, `na:comediante`, `na:tramoya` (saco, torno, candilejas y caretas), `na:butaca` y `na:careta` (de pared). Adornos para cualquier sala cerrada: `peine` (varas, telas y sogas) y `caretas`. El pueblo del
prólogo, del derecho, lo levanta `pueblo_pintado` (`circulo/PuebloPintado.java`). Hacia dónde mira la cámara de cada uno: `Paquetes.vista`. Una luz que se mueve: `Efecto.Clase.FOCO`. Todo en `circulo/Octavo.java`. Para verlo: `nivel18a.txt` a `c`, y `/abre nombre` (puertas y decorados).
`java dobles sala` (tras un cristal, cuatro que se parecen al hermano: solo uno copia lo que hace de verdad, y cada uno ha de señalar al suyo; tres rondas; la sala, de 14 por 18, la parte el adorno `espejos`, con cuatro `compuerta`
de los tipos `cristal` y `telon`: los sitios, en `tramo4.txt`; detrás, `abrir` con las cuatro; `circulo/Dobles.java`) y `java faltas sala` (tres cosas de una sala con el adorno `cocina`, de 8 por 7, dejan de estar como en la primera; solo cuenta si las
señalan los dos; `circulo/Faltas.java`; qué puede cambiar, en `Cocina.cosas`). Puerta `cristal`: no se ve (es una barrera), así que pide marco. Bloques con `tipo`: `na:percha` (ropa colgada), `na:ajuar` (puchero, plato, jarra y cesta) y `na:silla`.
Adornos de `circulo/Vestuario.java` y `circulo/Cocina.java`. Para quitar algo con «abrir», `Obra.decorado` con aire en esas casillas (`olla`, `camerino_uno`). Para verlo: `nivel18d.txt` a `f`.
`java apuntador sala` (a cada uno se le dicta lo que le toca hacer al otro: tocar, encender, golpear, tirar, alumbrar o cortar; tres versos, el último de dos en dos; la sala lleva la `campana toque`, el `brasero candileja`, la `compuerta bombo ... muro`,
la `palanca cabo` y el adorno `concha`, en los sitios de `tramo6.txt`; detrás, `abrir` la puerta; `circulo/Apuntador.java`) y `java publico sala` (24 figuras miran al que actúa en el foco, y el otro suelta sogas a escondidas; repetir gesto aburre;
dos actos con los papeles cambiados y un saludo a la vez; los sitios, en `circulo/Publico.java`, y las filas, del adorno `patio`). El adorno `tintes` prepara una sala cerrada de 14 por 22 para `java ceniza`, con su puerta `cuajo_SALA`.
Una acción que pida una flecha o un golpe del Badajo lo dice con `Accion.prende` y `Accion.golpea`, para las pruebas. Bloque con `tipo`: `na:instrumento` (atril, contrabajo, timbal y serpentón). Adornos de `circulo/Foso.java`. Para verlo: `nivel18g.txt` a `i`.
Solo de pelea: `java bastidor cada` (se levanta un decorado con un foco delante: al que se planta en la luz lo quieren todos, y el otro tira el decorado encima de ellos de un golpe fuerte; pide un hueco de 5 por 8; `circulo/Bastidor.java`).
En la parte de uno de un `separados`, donde no cabe una `pelea`: `java asalto sala z0 z1 [izquierda|derecha] olvidado*3 [/ impostor*2 ...]` (una pelea para él solo, por tandas, entre esas alturas de la sala y, si está partida a lo largo, en esa mitad: la izquierda es +X; siete vivos como mucho; `circulo/Asalto.java`).
Enemigos del octavo: `impostor` (ligero: copia a un hermano, y los golpes de ese casi no le entran; uno fuerte del otro, o un parry, le quita la careta), `tramoyista` (élite: tira de un cabo, cambia de sitio a los hermanos y les suelta sacos; se corta a golpes)
y `titiritero` (pesado: levanta a los ligeros que caen de un golpe flojo, y mientras cuelgue alguno le duele la mitad; no más de uno por oleada con muchos ligeros). Para verlos: `peleas18.txt` a `peleas18c.txt`.
Jefes menores del octavo (`circulo/JefesOctavo.java`): `java comicos` con tres `comico` (una vida y una careta para los tres: solo le duele al que la lleva; uno se la quita con golpes fuertes o un parry y la coge al caer el otro;
en la segunda fase, solo quien la quita ve dónde cae) y `java madre` con una `madre` (casi no le duele hasta que se le sueltan las puntadas: uno aguanta el tirón de una silla y el otro corta el hilo; en la segunda fase los cose juntos y tropieza si pasa por en medio
con el hilo tirante). Un tirón a un jugador: `Paquetes.Empuje` cada tick. Para verlos: `peleas28.txt` a `peleas28c.txt`.
`java estreno sala` (el pueblo entero, con su gente, mientras suben unos nombres por la pantalla; tres cosas escondidas, que se señalan sin aviso; al parar, los dos golpean la campana; solo vale para esa sala; `circulo/Estreno.java`).
Escenas del noveno: `circulo/EscenasNoveno.java`; `java martin sala` deja a alguien en su sitio, o no, según lo decidido. Un personaje hundido en el suelo se enciende bien si le asoman los ojos. La de la hoguera, en `circulo/EscenasVigilia.java`. Para verlas: `escenas19a.txt` a `d`.
Escenas del octavo: `circulo/EscenasOctavo.java` y `circulo/EscenasEstreno.java`. Un golpe dentro de una escena que duele y nunca mata: `Marcha.herir`. Para verlas: `escenas18a.txt` a `d`.
Del noveno círculo: `java quiebra sala x z` (cruzar `na:hielo_fino`: cruje y se parte si los dos van a menos de seis bloques o si uno se queda parado; lo que no es ese bloque es firme, y el hueco se vuelve a helar; el lago con sus
rodales, del adorno `hielo_fino`; entre un rodal y otro, un `punto`; `circulo/Quiebra.java`) y `java arrastre sala` (tres bloques que hay que echar al agua: David los lanza de un golpe y resbalan hasta topar, y Daniel los frena o los despega de un muro;
casillas de tres por tres, sala de 14 por 18 con el adorno `canal`; detrás, `abrir tempanos puente_hielo`; `circulo/Arrastre.java`). Puerta `hielo` para una unión o una `compuerta`: se ve a través.
Bloques: `na:hielo_negro`, `na:hielo_firme`, `na:escarcha`, `na:hielo_claro` (se ve lo de debajo), `na:hielo_fino`, `na:hielo_quebrado` y, con `tipo`, `na:yacente` (tumbado bajo el suelo), `na:helado`, `na:desertor`, `na:carambano` y `na:jornada` (pala, hito, cruz y farolillo).
Adornos: `banquisa` (el lago o la nieve de alrededor de una sala al raso; nevado si el tema se llama `nevada`) y, para salas cerradas, `emparedados` (gente en las paredes) y `carambanos`. `claro` deja el suelo cubierto y cuatro decorados, `escarcha_0` a `escarcha_3`, que lo limpian por aros.
Nieve que cruza: `ParticleTypes.SNOWFLAKE`. En un `llegar`, el sitio no puede caer en la línea de una `compuerta`. Todo en `circulo/Noveno.java`. Para verlo: `nivel19a.txt` a `c`.
`java grilletes sala poste valla [poste valla]...` (encadenados: no pueden separarse más de ocho bloques, y con la cadena tirante, uno a cada lado, tumban los postes, que son `columna ... encima serrada`; la valla es un decorado que se abre a cinco
bloques detrás de cada poste; detrás, `abrir` con todos; en una pelea, sin datos: solo la cadena; `circulo/Grilletes.java`), `java reflejo sala` (cinco marcas a cada lado de un hielo transparente, a las que hay que llegar a la vez; uno hace gestos y el otro
los repite en orden; sala de 14 por 24 con el adorno `azogue`; `circulo/Reflejo.java`) y `java cordada sala` (tres paredes de cuatro bloques: uno pone las manos y sube el otro, que desde arriba lo iza; un aletazo se lleva a quien no se cubra; la sala, con el adorno
`sima_ala`; detrás, `abrir peldanos`; `circulo/Cordada.java`). Un gesto que pida una acción y no sea ir a un sitio ni pulsar: `Accion.imitar`, para las pruebas. La cadena de hierro es `Efecto.Clase.HILO` con giro 4 (floja) o 5 (tensa).
Bloques con `tipo`: `na:ofrenda` (gavilla, cordero, arado y quijada) y `na:pluma` (clavada, caída, montón y cañón). Un tema cuyo nombre empiece por `nevada` nieva el terreno de alrededor. Todo en `circulo/Alas.java`; `plumon` levanta una pluma de cualquier altura.
`java lumbre sala` (cuatro haces que llevar a un montón, David lo prende con una flecha y, mientras uno sopla, el otro para el viento en guardia, cada vez por un lado; si se apaga, otra flecha; sala con el adorno `mano_helada`;
detrás, `abrir hoguera`; `circulo/Lumbre.java`) y `java sogas sala tapa fondo` (los dos en una tapa que baja de verdad, bloque a bloque: sueltan soga a la par, y si una se traba la golpea el otro; `tapa` es la puerta `madera` de una `caida 0 13` de 9 de ancho,
y la sala lleva el adorno `brocal_helado`; detrás, `abrir tapa sogas`; `circulo/Sogas.java`). Bloque con `tipo`: `na:velada` (leña, manta, tocón y zurrón). Adornos y decorados del final (`resto_0` a `7`, `pecho`, `ala_0_i` a `ala_2_d`), en `circulo/Vigilia.java`.
Para verlo: `nivel19d.txt` a `h`; en `/sala nombre x z giro alto`, lo último es opcional y sirve para lo que está más bajo o más alto que su sala.
Solo de pelea: `java espaldas cada` (se levanta una ventisca: espalda con espalda, mirando cada uno a su lado, no les entra nada y la rechazan sobre los enemigos; si no, los hiela a los dos; `circulo/Espaldas.java`).
Enemigos del noveno: `gelido` (ligero: el hielo para casi todo hasta que lo parte un golpe fuerte o un parry, y salta el de los que estén a menos de tres bloques; si nadie lo toca, se le rehace), `judas` (élite: dos veces, al ir perdiendo, se arrodilla
ante quien le pega; de frente no sirve y lo apuñala por detrás; por la espalda, el otro lo deja aturdido) y `tempano` (pesado: tres presos, a la espalda y a los lados; un golpe fuerte por el lado en el que llaman saca a uno, y cada uno menos le duele más todo;
también resbala en línea recta y parte el hielo de los suyos). Para verlos: `peleas19.txt` y `peleas19b.txt`; `/gesto x abierto` los enseña por detrás o sin hielo.
Jefes menores del noveno (`circulo/JefesNoveno.java`): `java encadenados` con dos `encadenado`, junto a `java grilletes` (una vida para los dos; de pie casi no les duele: uno arroja al otro y, con su cadena tendida, los hermanos cruzan la suya, tirante, y se caen;
en la segunda fase corren con ella entre ambos, y se para juntos y en guardia) y `java ala` con una `ala` (se alza y se clava: uno sujeta la punta pulsando y el otro le pega en la raíz; en la segunda fase bate tres veces, y solo se está a salvo tras la pluma que suelta).
Para verlos: `peleas29.txt` a `peleas29c.txt`. El jefe, `java caido` con un `caido` en `fosa` (`circulo/CaidoNoveno.java`; saca él los otros dos cuerpos; lo que hace cada fase, al principio de la clase): `peleas39.txt`, `39b`, `39c` y `escenas39a.txt` a `c`. El camino por el que se le sube, `circulo/Subida.java`.
Un sonido en un sitio y para uno solo: `CaidoNoveno.soloPara`. Un actor más grande que los de su clase: el atributo `SCALE` (`EscenasCaido`). Un jefe con golpes largos ha de dejarlos si ya le toca cambiar de fase (`cambia`): si no, al curarse se le pasa.
Dentro del juego no se dibuja ninguna partícula de Minecraft que no esté en `Efectos.sustituir`: antes de usar una, mirar ahí. Para señalar un sitio a uno solo, `Efecto.Clase.SALIDA` con `Paquetes.enviar`.

Debajo de cualquiera, `pista clave` o `pista campanero clave`: lo que se lee mientras no se cumple. `charla sala x z radio frases...` salta una vez al pasar los dos cerca.
Si empieza una pelea se corta, y después se retoma con su muletilla (`dialogo.retomar.quien`).

Debajo de `pelea`, `hablar` o `charla`, `si` pone una condición (varias: todas): `si decisión respuesta [respuesta]`, `si visto escena`, `si vinculo 55` (al menos) o
`si vinculo -47` (como mucho). En una pregunta de acuerdo, no entenderse deja `desacuerdo`; en las de contar, la decisión es `id/sepulturero` o `id/campanero`.

El jefe, `java sierpe` (`circulo/SierpeOctavo.java`), en `escenario`: entidad `Sierpe`, escenas en `circulo/EscenasSierpe.java`. Fase 1, siete caretas (`ORDEN`), cada una con un ataque corto (`actuar`); luego queda floja (`FLOJA`) y se la
quitan pegándole los dos con menos de `ENTRE` ticks. Fase 2, `repartir`: un sitio bueno y otro falso por hermano; `foco` manda a cada pantalla el propio falso y el ajeno verdadero. Fase 3, `hablarle`: quien le habla la distrae y el otro le hace daño, por turnos.

## Escenas

Se escriben en Java, en una clase como `circulo/JefesPrimero.java` o `JefesSegundo.java`, y se apuntan con `Ganchos.escena`. Lo que saquen al mundo va con `Circulo.utileria(...)`, que lo recoge al acabar
o si se corta; `luz(...)` cambia la luz mientras dure. Al viajar lejos, esperar unos 30 ticks a oscuras antes de crear a nadie: ese trozo de mundo aún no está en marcha.
Escenas de camino con conversación, elecciones y viento: `circulo/EscenasSegundo.java`. Para verlas, `/solas`, `/escena id` y `/salta n`: `tomas/escenas11*.txt`, `escenas12*.txt` y `escenas13*.txt`
(cortos, y con `espera` tras cada `foto`, o el segundo juego se queda atrás). Con conversaciones que cambian según lo decidido antes y con un enemigo de actor: `circulo/EscenasTercero.java`.
Ahí se apunta también `java pan` (sin datos): el premio de quien come, una sola vez. Quien aparece a solas a uno de los dos: `EscenasSegundo.notario`.
En `Paso.contar`, `CONFESAR` une más que `CONTAR`. Un objeto que se mueve ha de crearse ya en su sitio de salida: si se coloca un tick después, con retraso de red se ve saltar.
Si entre la cámara y lo que mira hay algo macizo (una reja también), la cámara lo cruza: para mirar a través, el punto de mira va a este lado.
En `Paso.secreto(...).pesa(...)`, lo que une o separa según lo elegido. Réplicas a elegir en una discusión: `EscenasQuinto.replica`.
Lo que solo deba ver uno: `Vecino.soloPara` y una `Vista` para cada hermano, con lo mismo de largo. Láminas a pantalla completa: `herramientas/hojas.py`.
Una `java figura` que una escena posterior deba mover desde otro sitio: `EscenasSegundo.hallar`. Letras de luz en un muro y un objeto que gira: `EscenasSexto.Letras` y `Santo`.

## Textos

En `textos.txt`, `clave = español | inglés`; `herramientas/arte.py` los lleva a los idiomas (después, descartar los cambios de `textures/` y `vacio.nbt`, que solo son ruido).
Clases: `nivel.x` y `nivel.x.sub` (títulos), `pista.x`, `faena.x`, `dialogo.x.quien`, `voz.quien`, `escena.x` (preguntas y respuestas), y `zona.11.0`, `zona.11.1`... (para el menú).

## Lo que caza el comprobador

Salas montadas, cuestas imposibles, sitios a los que no se llega, puertas que se cierran entre el punto de control y lo que toca, hoyos sin salida y atajos por los que un hermano
se quedaría solo. No cuenta con los saltos, así que es algo más estricto que el juego. Arreglo habitual: un `punto` nuevo antes de cerrar, o una puerta en el atajo.
