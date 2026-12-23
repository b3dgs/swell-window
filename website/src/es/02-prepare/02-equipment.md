---
title: Equipo
description: Las tablas, los cuatro trajes y cuál llevar según la temperatura del agua.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java -->

# Equipo

<img src="/shots/equipment.png" alt="El equipo: nueve tablas, de las que una es tuya, cuatro trajes y el consejo para el agua del día">

Lo que tienes lleva esquinas doradas, y lo que te llevas está marcado. Lo demás se ve pálido: está para mirarlo, todavía no
para usarlo.

## Tu tabla

Tienes una tabla, la **Funboard**. Rema más rápido que una tabla pequeña, y eso ayuda a salir y a coger olas. A cambio
flota más, así que el pato es más difícil: la parte verde del indicador es más pequeña. Las dos cosas están escritas debajo
de las tablas: *remada x1,18, esfuerzo del pato x1,50*.

Las demás tablas de la imagen son la Shortboard, la Fish, la Híbrida, la Egg, la Longboard, la Gun, la Softboard y la
Retro. Hoy no hay tienda en el juego, así que no puedes conseguirlas.

## Tus trajes

Tienes los cuatro. Cuanto más fría está el agua, más grueso es el traje:

| Agua | Traje |
|---|---|
| 20º o más | 2/2 mm |
| De 16º a 20º | 3/2 mm |
| De 13º a 16º | 4/3 mm |
| Menos de 13º | 5/4 mm |

Cada nuevo día, el juego te prepara el adecuado. Puedes elegir otro, y la pantalla te dice lo que cuesta:

<img src="/shots/suit-too-thin.png" alt="Un traje 2/2 para un agua a 14 grados: la pantalla avisa de que el frío te quitará resistencia">

- **Demasiado fino**: pasas frío. Tu resistencia se vacía y descansar ya no ayuda.
- **Demasiado grueso**: pasas calor al remar y cada brazada te cansa más.

En el agua, la [barra de confort](../03-surf/04-gauges.md#el-confort) muestra hacia qué lado vas.
