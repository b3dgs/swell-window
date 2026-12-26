---
title: La pantalla y los indicadores
description: "Los tiempos, la brújula, las condiciones y los cuatro indicadores redondos: resistencia, energía rápida, aliento y confort."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# La pantalla y los indicadores

Durante una sesión, la pantalla te dice la hora, el viento, las olas y cómo está tu cuerpo. La brújula, los tiempos y, en ordenador, las condiciones se ven también en la arena. Los indicadores aparecen en cuanto estás en el agua.

## Qué hay en cada sitio

<img src="/shots/interface.png" alt="La pantalla en el agua en ordenador: dos tiempos arriba a la izquierda, un consejo arriba, la brújula arriba a la derecha, cuatro indicadores redondos abajo a la izquierda y las condiciones abajo a la derecha (texto en inglés)">

| Sitio | Qué hay |
|---|---|
| Arriba a la izquierda | Dos tiempos |
| Arriba en el centro | Un consejo, o el resultado de tu última ola |
| Arriba a la derecha | La brújula. El botón de pausa está a su izquierda cuando se ve |
| Abajo a la izquierda | Los cuatro indicadores redondos |
| Bajo tu surfista | El indicador de una pulsación: pato, ponerse de pie, maniobra |
| Abajo a la derecha | En ordenador, las condiciones. En pantalla táctil, tus dos botones |
| A los lados | La dirección y la distancia de los otros picos |

En una pantalla táctil no está el panel de las condiciones: los dos botones ocupan su esquina.

<img src="/shots/interface-touch.png" alt="El mismo momento en una pantalla táctil: los dos botones grandes abajo a la derecha, en lugar de las condiciones (texto en inglés)">

## Los dos tiempos

- Arriba, con un reloj: la hora de tu aparato, en 24 horas. Sigue durante la pausa, para saber cuándo dejar de jugar.
- Debajo, con un cronómetro: cuánto llevas en esta sesión. Empieza en cero y se para durante la pausa.

## La brújula

La playa está en la costa oeste de Francia: el océano está al oeste, arriba de la pantalla, la duna al este, abajo, el norte a la derecha y el sur a la izquierda.

- La **flecha** va con el viento: apunta hacia donde va. Su cola está del lado de donde viene.
- Las **crestas** fuera de la esfera están del lado de donde vienen las olas, y avanzan con ellas.
- El **anillo** dice el lado del viento. No se enciende, y la flecha es tenue, cuando casi no hay viento.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="La brújula con un anillo verde abajo: el viento viene de tierra"><figcaption><strong>Verde</strong>: viento de tierra (offshore). El mejor</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="La brújula con un anillo amarillo a ambos lados: el viento sopla a lo largo de la playa"><figcaption><strong>Amarillo</strong>: de lado (cross-shore), a lo largo de la playa</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="La brújula con un anillo rojo arriba: el viento viene del océano"><figcaption><strong>Rojo</strong>: de mar (onshore), del océano</figcaption></figure>
</div>

## Las condiciones

En ordenador, el panel de abajo a la derecha da la fuerza del viento, la altura de las olas, la marea con una flecha que dice si sube o baja, y el periodo del oleaje. Usa las [unidades de las opciones](../01-start/02-menu-and-options.md#options). Las olas suelen ser más altas donde rompen. En un teléfono, mira el [calendario](../02-prepare/01-forecast.md) antes de salir.

## Los indicadores

Cuatro indicadores redondos están abajo a la izquierda. Cada anillo se llena en el sentido de las agujas alrededor de su signo. Una señal de aviso al pie de un anillo pide tu atención.

<img src="/shots/gauges.png" alt="Los cuatro indicadores redondos al máximo: un corazón para la resistencia, un rayo para la energía rápida, burbujas para el aliento y un termómetro para el confort">

| Indicador | Signo | Qué es |
|---|---|---|
| Resistencia | Un corazón | Toda tu sesión. Vacío, se acabó |
| Energía rápida | Un rayo, un anillo amarillo | Sprint, ola, ponerse de pie, maniobras |
| Aliento | Burbujas, un anillo azul claro | Lo que te queda tras un rato en la espuma |
| Confort | Un termómetro | Frío en el azul, calor en el naranja, bien en el verde |

## La resistencia

Paga casi todo: remar, pasar las espumas, los revolcones, surfear. Vuelve cuando descansas: despacio
cuando flotas, mucho más deprisa en la arena.

- Después de una ola rota, lo que te costó parpadea un instante.
- Cuando queda poca, el anillo se pone **rojo** y muestra la señal de aviso.

<img src="/shots/gauges-low.png" alt="Poca resistencia: el anillo del corazón está rojo, con una señal de aviso, y la parte más allá de la muesca blanca está fuera de uso">

## La energía rápida

Cada toque del sprint gasta un poco, y también remar para coger una ola, ponerte de pie y cada [maniobra](./03-riding.md#las-maniobras).
Mientras remas, cinco pequeñas marcas dentro del anillo muestran lo rápido que pulsas.

<img src="/shots/gauges-sprint.png" alt="En un sprint: las cinco marcas dentro del anillo del rayo están encendidas">

Vacío, el anillo se pone rojo y el sprint no hace nada durante unos segundos. Rema despacio o flota: vuelve pronto.
Bajo una maniobra que cuesta más de lo que queda, también se pone rojo.

<img src="/shots/gauges-out-of-breath.png" alt="Sin energía rápida: el anillo del rayo está vacío y rojo">

## El aliento

La espuma te quita el aliento: un pato fallado, un take-off fallado, una caída o una ola que cierra. Soltar la tabla también,
un poco. Un buen pato lo conserva. Vuelve en la superficie, más rápido en reposo.

| Anillo del aliento | Qué significa |
|---|---|
| Azul claro | Todo va bien |
| Naranja | Se acorta: pasa por debajo de las olas, o descansa fuera de la espuma |
| Rojo, parpadeando | Peligro: tu resistencia cae deprisa. Sal de la espuma y flota |

<img src="/shots/breath-danger.png" alt="Sin aliento en la espuma: el anillo de las burbujas está rojo y una línea dice que salgas y flotes (texto en inglés)">

## Las muescas blancas

El corazón y el rayo tienen una muesca blanca: el descanso no llena el anillo más allá. Las muescas bajan con el tiempo y
el esfuerzo, un poco en cada brazada y más en un revolcón, y no vuelven a subir antes de la siguiente sesión. La parte
apagada más allá de la muesca está fuera de uso. El aliento no tiene muesca.

Así, una sesión tiene un final natural. Cuando la muesca del corazón está baja, es hora de elegir tu última ola.

## El confort

El cursor debe quedarse en el **verde**, arriba del anillo. La temperatura del agua y
[tu traje](../02-prepare/02-equipment.md) deciden adónde va; remar te calienta, flotar te enfría.

| Cursor | Qué hace |
|---|---|
| En el verde | Nada: estás bien |
| En el azul, demasiado frío | Tu resistencia se vacía, y el descanso no la devuelve |
| En el naranja, demasiado calor | Remar cuesta más resistencia |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Demasiado frío: el cursor está en el extremo azul del anillo, con una señal de aviso"><figcaption>Demasiado frío: sal, o sigue remando</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Demasiado calor: el cursor está en el extremo naranja del anillo, con una señal de aviso"><figcaption>Demasiado calor: flota un rato</figcaption></figure>
</div>

Con el traje recomendado, el cursor se queda en el verde hagas lo que hagas.

## Sin resistencia

<img src="/shots/gauges-exhausted.png" alt="Sin resistencia: el anillo del corazón está vacío">

Vacío, ya no puedes hacer el pato, ni esprintar, ni coger olas, y descansar no lo cambia. Vuelve a la arena: allí termina la
sesión. Si tardas demasiado, termina sola.
