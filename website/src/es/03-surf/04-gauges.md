---
title: Los indicadores
description: La resistencia, la energía rápida, el aliento, sus marcas blancas y la barra de confort.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# Los indicadores

Están arriba a la izquierda en cuanto entras en el agua.

<img src="/shots/gauges.png" alt="Los indicadores al principio: la resistencia con un corazón, la energía rápida con un rayo, el aliento con burbujas y el confort debajo, todos al máximo">

| Indicador | Signo | Qué es |
|---|---|---|
| Resistencia | Un corazón, la barra gruesa | Toda tu sesión. Vacía, se acabó |
| Energía rápida | Un rayo, la barra fina amarilla | Esprint, ola, ponerte de pie, maniobras |
| Aliento | Burbujas, la barra azul claro | Lo que te queda tras estar en la espuma |
| Confort | Un termómetro | Frío a la izquierda, calor a la derecha |

## La resistencia

Paga casi todo: remar, pasar las olas rotas, los revolcones, surfear. Vuelve cuando descansas: despacio si flotas, mucho más
rápido en la arena.

- Tras una ola rota, lo que te ha costado parpadea un momento.
- Cuando queda poca, la barra se pone **roja**.

<img src="/shots/gauges-low.png" alt="Poca resistencia: la barra está roja, y la parte más allá de la marca blanca está fuera de uso">

## La energía rápida

Cada pulsación del esprint gasta un poco, igual que remar para una ola, ponerte de pie y cada [maniobra](./03-riding.md#las-maniobras).
Las cinco marcas pequeñas bajo la barra muestran lo rápido que pulsas.

<img src="/shots/gauges-sprint.png" alt="En pleno esprint: la barra del rayo está medio vacía y las cinco marcas están encendidas">

Vacía, la barra se pone roja y el esprint no hace nada durante unos segundos. Rema despacio o flota: vuelve pronto. También se
pone roja bajo una maniobra que cuesta más de lo que queda.

<img src="/shots/gauges-out-of-breath.png" alt="Sin energía rápida: la barra del rayo está roja y casi vacía">

## El aliento

La espuma te quita el aliento: un pato fallado, un despegue fallado, una caída o una ola que se cierra. Soltar la tabla también,
un poco. Un buen pato lo conserva. Vuelve en la superficie, antes en reposo.

| Barra del aliento | Qué significa |
|---|---|
| Azul claro | Todo va bien |
| Naranja | Baja: bucea bajo las olas o descansa fuera de la espuma |
| Roja, parpadeando | Peligro: tu resistencia cae deprisa. Sal de la espuma y flota |

<img src="/shots/breath-danger.png" alt="Sin aliento entre la espuma: la barra de burbujas está roja y una línea dice que salgas y flotes (texto en inglés)">

## Las marcas blancas

El corazón y el rayo tienen una marca blanca: el descanso no llena la barra más allá. Las marcas bajan con el tiempo y el
esfuerzo, un poco en cada brazada y más en un revolcón, y no vuelven a subir hasta la siguiente sesión. La parte apagada
después de la marca está fuera de uso. El aliento no tiene marca.

Así, una sesión tiene un final natural. Cuando la marca del corazón está baja, es hora de elegir tu última ola.

## El confort

El cursor debe quedarse en el **verde**. La temperatura del agua y [tu traje](../02-prepare/02-equipment.md) deciden adónde
va; remar te calienta, flotar te enfría.

| Cursor | Qué hace |
|---|---|
| En el verde | Nada: estás bien |
| En el azul, demasiado frío | Tu resistencia se vacía y descansar no la recupera |
| En el naranja, demasiado calor | Remar gasta más resistencia |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Demasiado frío: el cursor está en el extremo azul, que parpadea"><figcaption>Demasiado frío: sal del agua, o sigue remando</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Demasiado calor: el cursor está en el extremo naranja, que parpadea"><figcaption>Demasiado calor: flota un rato</figcaption></figure>
</div>

Con el traje aconsejado, el cursor se queda en el verde hagas lo que hagas.

## Sin resistencia

<img src="/shots/gauges-exhausted.png" alt="Sin resistencia: la barra del corazón está vacía">

Vacía, ya no puedes hacer el pato, ni esprintar, ni coger olas, y descansar no lo cambia. Vuelve a la arena: allí termina la
sesión. Si tardas demasiado, termina sola.
