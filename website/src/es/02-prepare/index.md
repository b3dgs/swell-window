---
title: El calendario
description: Las cuatro franjas del día, los iconos del calendario, los días de trabajo y las vacaciones.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/CalendarScreen.java -->

# El calendario

Todo empieza aquí: ¿hay un buen momento hoy, y estás libre?

<img src="/shots/calendar.png" alt="El calendario: la fecha y las mareas arriba, las cuatro franjas de hoy, los once días debajo y las condiciones en palabras">

## La línea de arriba

La fecha, las horas de la marea alta y de la marea baja, y el coeficiente: cuanto mayor es, más sube y baja el mar.

## Las cuatro franjas

Amanecer, Mañana, Tarde y Atardecer, con las mismas columnas. Señala el icono de una columna para leer su nombre.

| Columna | Cómo leerla |
|---|---|
| Altura del oleaje | Mar adentro. Las olas suelen ser más altas cuando rompen |
| Periodo | Los segundos entre dos olas. Un periodo largo da olas más potentes |
| Dirección | Una flecha: hacia dónde va el oleaje |
| Viento | Su fuerza, su dirección, su lado y su velocidad |
| Temperatura del aire y del agua | La del agua decide el traje |
| Marea | Creciente o menguante, y su altura |
| Sesión | Una tabla: puedes surfear. Una señal de prohibido: no puedes |
| Nota | De cero a cinco puntos amarillos, solo según el mar de fondo y el viento. En su lugar, una señal de aviso: las olas romperían fuera de tu alcance |

El dibujo pequeño del lado del viento es lo más importante:

- **Flecha blanca, hacia el mar**: el viento viene de tierra. Limpia las olas.
- **Flecha roja, hacia la arena**: viene del mar. Las estropea.
- **Flecha amarilla, de lado**: sopla de través. Un término medio.

::: warning La nota no conoce la arena
No dice nada de los bancos de arena. Una mala nota casi siempre es una mala sesión. Una buena nota es solo una promesa: lo
sabrás en la playa.
:::

El calendario se abre en la mejor franja del día que queda: primero una con olas a tu alcance, después la de más puntos y luego la de viento más flojo. Una señal de aviso en una franja o en un día significa **Demasiado grande para ti: las olas rompen muy lejos.** Puedes ir igualmente.

Encima de los días, una línea da las horas en que debería levantarse la brisa: **Brisa marina entre 10 y 13 h**, para el día que se muestra.

Debajo de los días, una línea cuenta la franja en palabras: el oleaje, el viento y el [cielo](../04-world/01-sky.md) si hay
niebla, bruma o lluvia. La línea siguiente recuerda la franja y el material, te pide revisar tu
[equipo](./02-equipment.md) cuando una pieza falta o está gastada, o dice por qué no puedes surfear.

## Días de trabajo y vacaciones

| Día | Cabecera | Qué significa |
|---|---|---|
| Día libre | Verde, una tabla | Puedes surfear |
| Día de trabajo | Roja, un maletín | Trabajas, y te pagan |
| Bloqueado | Una señal de prohibido | Un imprevisto te ocupa el día |

Trabajas de lunes a viernes. De vez en cuando, un imprevisto libera un día de trabajo o se lleva un día de tu fin de semana, y el calendario dice cuál: una comida familiar, un amigo que se muda, una fuga en casa o un resfriado bloquean el día; el trabajo cerrado, un apagón o tu jefe te regalan uno. Un día de trabajo, **Pedir vacaciones** lo libera al momento. Tienes diez días de vacaciones al año: el número está arriba a la derecha, junto a tu dinero.

<img src="/shots/calendar-work-day.png" alt="Un día de trabajo: los botones para pedir vacaciones y pasar al día siguiente, y la línea que dice que hoy trabajas">

Puedes surfear una vez al día. Después de la sesión, usa **Día siguiente**: un reloj recorre el día y la noche en dos
segundos, y luego llega el calendario del nuevo día. Pulsa <kbd>Espacio</kbd>, o toca la pantalla, para saltarlo.

<img src="/shots/clock.png" alt="El reloj de noche: sus agujas giran sobre la playa, la luna da la vuelta a su alrededor y la fecha está debajo">

Después de una sesión, el botón **Habilidades** del calendario muestra lo que has aprendido.
