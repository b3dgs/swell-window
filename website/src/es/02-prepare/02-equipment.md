---
title: Equipo
description: Las tablas, los cuatro trajes, la tienda de surf y cuál llevar según la temperatura del agua.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java -->

# Equipo

<img src="/shots/equipment.png" alt="El equipo: nueve tablas, de las que una es tuya, cuatro trajes, de los que dos son tuyos, el consejo para el agua del día y el botón de la tienda de surf">

Lo que tienes lleva esquinas doradas, y lo que te llevas está marcado. Lo demás se ve pálido: lo vende la tienda
de surf.

## Tu tabla

Empiezas con una tabla, la **Funboard**. Rema más rápido que una tabla pequeña, y eso ayuda a salir y a coger olas. A cambio
flota más, así que el pato es más difícil: la parte verde del indicador es más pequeña. Las dos cosas están escritas debajo
de las tablas: *remada x1,18, esfuerzo del pato x1,50*.

Las demás tablas son la Shortboard, la Fish, la Híbrida, la Egg, la Longboard, la Gun, la Softboard y la Retro. Las vende
la tienda de surf. La Shortboard es la más lenta al remar y la más fácil de hundir bajo una ola; la Longboard es la más
rápida y la más difícil.

## Tus trajes

Empiezas con el 3/2 y el 4/3, y la tienda de surf vende los otros dos. Cuanto más fría está el agua, más grueso es el traje:

| Agua | Traje |
|---|---|
| 20º o más | 2/2 mm |
| De 16º a 20º | 3/2 mm |
| De 13º a 16º | 4/3 mm |
| Menos de 13º | 5/4 mm |

Cada nuevo día, el juego te prepara el adecuado, o el más cercano que tengas. Puedes elegir otro, y la pantalla te dice lo que cuesta:

<img src="/shots/suit-too-thin.png" alt="Un traje 2/2 para un agua a 14 grados: la pantalla avisa de que el frío te quitará resistencia">

- **Demasiado fino**: pasas frío. Tu resistencia se vacía y descansar ya no ayuda.
- **Demasiado grueso**: pasas calor al remar y cada brazada te cansa más.

En el agua, la [barra de confort](../03-surf/04-gauges.md#el-confort) muestra hacia qué lado vas.

## La tienda de surf

<img src="/shots/shop.png" alt="La tienda de surf: las tablas y los trajes con sus precios, una tabla elegida, su precio y el dinero que quedará, y el botón para comprar">

Pulsa **Tienda de surf** en el equipo.

1. Elige una tabla o un traje. La pantalla dice lo que vale en el agua, su precio y el dinero que te quedará.
2. Pulsa **Comprar**. Es tuyo para siempre y se guarda al momento. Una tabla nueva es la de tu próxima sesión.

Un precio en rojo supera tu dinero, que está arriba a la derecha: cada día de trabajo da 80. <kbd>Esc</kbd> vuelve al
equipo.
