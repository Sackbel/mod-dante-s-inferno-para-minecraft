> **ALTO: este archivo destripa la historia.** Si vas a jugar, ciérralo.

# 8. Cuarto círculo: Avaricia

**Noche 4.** Una ciudad mercado tallada en oro negro. Todo tiene precio y todo está empeñado. **Tema:** qué vale una persona. **Tono:** ruidoso,
cómico, cruel.

**Enemigos:** Acuñados (ligeros con la cara estampada; al morir sueltan monedas que otros recogen para fortalecerse), Tasadores (élites que
ponen precio a un hermano: hasta que caen, los golpes a él duelen más) y Arcas (pesados con cofres por torso). **Jefes menores:** Gil el Tuerto
y el Caballero del Yelmo Cerrado. **Jefe:** el Coloso de Monedas.

**Mejora de la Segadora:** tirar de palancas y objetos lejanos.

## Recorrido

| Zona | Qué ocurre | Peleas |
|---|---|---|
| 1. La aduana | Hay que declarar lo que se trae | 2 |
| 2. El mercado de almas | Subastas; se camina entre puestos | 2 |
| 3. Las minas | La Segadora mejora; vagonetas y palancas | 3 |
| 4. La casa de empeños | Los recuerdos. Gil el Tuerto, jefe menor | 3 |
| 5. Los acueductos de oro fundido | Avance contrarreloj, por turnos de palancas | 3 |
| 6. La ceca | Prensas que acuñan almas; el Caballero, jefe menor | 3 |
| 7. La bóveda | Altar; lista de precios | 3 |
| 8. El tesoro | Jefe | 1 |

## Escenas

### La aduana

> **ADUANERO:** ¿Algo que declarar?
> **DAVID:** Un hermano, dos armas y una vieja.
> **URRACA:** ¡Antigüedad, si no os importa!
> **ADUANERO:** *(mira a Daniel)* Este ya pagó la entrada. Pasad.

### Decisión 4.1, Secreto: la casa de empeños

Para seguir hay que empeñar **un recuerdo**. Se lo queda el prestamista y no vuelve. Cada uno elige el suyo sin ver el del otro.

| | Opción A | Opción B | Opción C |
|---|---|---|---|
| **David** | La voz de su madre | El día que enseñó a Daniel a nadar | La cara de su padre |
| **Daniel** | La voz de su madre | El día que aprendió a nadar | La cara de su padre |

- Lo empeñado **cambia diálogos hasta el final**. Quien da la voz de la madre no reconoce su tonada en el círculo 8. Quien da la cara del padre no lo
  reconoce en el 9 y debe decírselo el otro.
- Si los dos eligen el mismo, **deja de existir para siempre**: ya nadie lo recuerda. Vale como no coincidir.
- Si eligen el de nadar, el otro cuenta la historia más adelante al que la ha perdido.

### El Caballero, primer combate

*Silba una tonada mientras espera. David se queda quieto.*

> **DANIEL:** ¿Qué pasa?
> **DAVID:** Esa canción… Es de molineros. La sabe todo el mundo.

Pelea contra David con preferencia. Conoce sus golpes: **para el tercero del combo del Badajo**. Daniel tiene que abrirle la guardia. A media vida
corta el puente y se va. En el suelo queda una muñeca de trapo. Es de Inés. Si va en el Farol, dice bajito: «Esa es mía».

### Decisión 4.2, Acuerdo: la deuda de Gil

Gil lleva doce almas del pueblo en su cinturón, y las vende. Vencido, ofrece un trato.

- **Pagar:** 300 almas entre los dos (150 cada uno). Libera a todas, él incluido, y Gil aparece en el epílogo.
- **Quitárselas:** gratis. Gil se rompe con ellas: se pierden tres.
- **Desacuerdo:** discuten, Gil corta el cinturón y se pierden cinco.

Si no tienen almas suficientes, paga Urraca su única moneda y faltará en el entierro. *«Bah. Falsa sería.»*

### Visión de Nadie `[Solo Daniel]`

*Le enseña una tablilla de precios. «David de la Campana: un amigo.»*

> **NADIE:** No fue caro. He visto a reyes cambiar a un hermano por un caballo.
> **DANIEL:** Yo no sabía que sería él.
> **NADIE:** No preguntasteis. Lo hicisteis muy bien.

**Decisión 4.3, Contar.** Primera ocasión en que Daniel puede **confesar el pacto**. Si lo hace, dice que firmó, sin decir quién pagó: «Lo hice por ti y no
quiero que me lo agradezcas». David, si ya había confesado, se queda mudo. Desde aquí **es posible que los jugadores descubran que son dos**.

## Jefe: el Coloso de Monedas

Una montaña de monedas con la cara del último rey que la miró. Crece con lo que recoge.

- **Fase 1:** cada golpe suelta monedas; los Acuñados se las devuelven. Uno pega y otro corta el camino.
- **Fase 2:** la Segadora arranca las palancas del techo mientras David lo clava en el sitio con la campanada.
- **Fase 3:** ofrece comprar. Aparece en pantalla, en mitad de la pelea: *«Te doy a tu hermano libre. Pulsa `E`.»* **Solo lo ve uno de los dos.** Si lo pulsa,
  no ocurre nada, salvo que el Coloso se ríe y recupera un 5 %. El otro ve por qué.

**Escena de botones:**

1. `[A la vez]` `E`: cada uno entra por un ojo.
2. `[Individual]` David, machacar `E`: aparta las monedas que lo entierran.
3. `[Individual]` Daniel, clic izquierdo: engancha la primera moneda, la única de cobre.
4. `[Individual]` David, `Espacio`: salta sobre la mano que baja.
5. `[Individual]` Daniel, `Espacio`: esquiva la otra.
6. `[A la vez]` clic izquierdo: golpean y arrancan la moneda. Todo se derrumba.

La moneda de cobre es la primera que alguien aceptó por otra persona.

---

## Decisiones guardadas (hechas en la 0.38.0)

- `cuarto.empeno/sepulturero` y `/campanero`: `voz`, `nadar` o `padre`. Si coinciden, ese recuerdo ya no lo tiene nadie, ni Urraca.
- `cuarto.gil`: `pagar`, `quitar` o `desacuerdo`. Para el cierre: de los doce de la página vuelven 12, 9 o 7.
- `cuarto.moneda`: `conservada` o `gastada` (si no llegaban a 300 almas entre los dos).
- `cuarto.precio/sepulturero`: `confesar`, `contar`, `callar` o `mentir`. Se recuerda en las conversaciones al entrar en el tesoro.
- La muñeca la recoge Daniel siempre; si Inés va en el Farol, es suya otra vez.
- Mientras Daniel habla con Nadie, David arranca de la lista «Daniel de la Fosa: pagado en enero» y se guarda la hoja. Daniel sabe que esconde un papel solo si calló.

## Cuentas del cierre y del jefe (hechas en la 0.39.0)

- Vuelven 12 (`pagar`, con Gil), 9 (`quitar`) o 7 (`desacuerdo`). Con los de antes (30, 38 o 35, uno menos si `segundo.mencia` es `baile`): de 36 a 50. La cuenta la dice `CierreCuarto.suma()`.
- `cuarto.oferta/sepulturero` y `/campanero`: `aceptada` si ese hermano le cogió la mano al Coloso; si no, no existe. Le ofrece primero a su hermano libre, luego lo que empeñó y después volver a casa.
- La moneda de cobre se la guarda Daniel para enterrarla. Está sin usar: puede volver en el 9.

---
