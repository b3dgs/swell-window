---
title: Equipo
description: "La tabla, sus quillas, el invento, la cera, el traje y la funda: qué llevar, qué se gasta, el inventario y la tienda de surf."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/EquipmentScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/InventoryScreen.java, game/src/main/java/com/b3dgs/swellwindow/screen/ShopScreen.java, game/src/main/java/com/b3dgs/swellwindow/gear/GearTuning.java -->

# Equipo

La pestaña **Equipo** tiene tres hojas: lo que llevas a la **Próxima sesión**, el **Inventario** de todo lo que tienes y la
**Tienda de surf**.

## Lo que llevas

<img src="/shots/equipment.png" alt="La hoja de la próxima sesión: una línea para la tabla, las quillas, el invento, la cera, el traje y la funda, lo que cambia la tabla, y que todo es adecuado para el agua">

Cada línea es una elección entre lo que tienes: las flechas pasan de una pieza a la siguiente. Lo que eliges se queda de una
sesión a otra. A la derecha, la pantalla dice lo que la pieza cambia en el agua: *remada x1,18* es más rápido que *x1,00*.

| Pieza | Lo que hace | Sin ella |
|---|---|---|
| Tabla | Rema y gira más o menos, y se hunde más o menos fácil bajo una ola | No hay sesión |
| Quillas | Sujetan la tabla en la ola y la hacen girar | La tabla apenas mantiene su línea |
| Invento | Mantiene la tabla contigo cuando te caes | Cada caída lleva la tabla a la orilla: nada para recuperarla |
| Cera | Mantiene tus pies en la tabla | Tus pies no agarran: la parte verde de los indicadores es mucho más pequeña |
| Traje | Te mantiene caliente | Nunca: siempre llevas uno |
| Funda | Se lleva casi todos los golpes del camino a la playa | La tabla se gasta un poco por el camino |

Empiezas con la **Funboard**, tres quillas, un invento estándar, dos pastillas de cera y dos trajes. La Shortboard es la tabla
más lenta al remar y la más fácil de hundir bajo una ola; la Longboard es la más rápida y la más difícil.

### Corta o larga

Cada tabla muestra su longitud real en el agua: de la Fish, la más corta, a la Longboard, mucho más larga. Tu surfista se tumba con los pies en la cola.

<img src="/shots/boards-paddling.png" alt="Las nueve tablas con un surfista tumbado en cada una, de la más corta a la izquierda a la longboard a la derecha">

|  | Tabla corta | Tabla larga |
|---|---|---|
| Coger una ola | Hay que pulsar más rápido, en una ola más empinada | Más fácil y antes |
| Pasar una ola rota | Un pato, fácil | A partir de la funboard, una tortuga: difícil y solo bajo olas más pequeñas |
| Giros y maniobras | Rápidos y amplios | Lentos, más estrechos y un poco más difíciles |

### Las quillas

| Quillas | En una ola |
|---|---|
| Una quilla | Una línea estable, lenta al girar |
| Dos quillas | Giran rápido, agarran menos en olas grandes |
| Tres quillas | Sirven para todo |
| Cuatro quillas | Las más rápidas y las que más agarran, algo más lentas al girar |

### Lo que no es adecuado

<img src="/shots/suit-too-thin.png" alt="Los avisos de la pantalla: un traje demasiado fino y sin invento, para un agua a 14 grados">

Una señal aparece en la línea de una pieza que falta, que está gastada o que está hecha para otra agua, y la pantalla dice lo
que te cuesta. Puedes ir a surfear igualmente, salvo si no te queda ninguna tabla. La línea de abajo de las otras pestañas
dice entonces *Revisa tu equipo.*

## Para el agua del día

| Agua | Traje |
|---|---|
| 20º o más | 2/2 mm |
| De 16º a 20º | 3/2 mm |
| De 13º a 16º | 4/3 mm |
| Menos de 13º | 5/4 mm |

| Agua | Cera |
|---|---|
| Menos de 14º | Cera de agua fría |
| De 13º a 18º | Cera de agua fresca |
| De 17º a 21º | Cera de agua templada |
| 20º o más | Cera tropical |

- **Traje demasiado fino**: pasas frío. Tu resistencia se vacía y descansar ya no ayuda.
- **Traje demasiado grueso**: pasas calor al remar y cada brazada te cansa más.
- **Cera equivocada**: tus pies agarran menos, cuanto más lejos está el agua de la suya.

En el agua, el [indicador de confort](../03-surf/04-gauges.md#el-confort) muestra hacia qué lado vas.

## Lo que se gasta

La barra de una pieza es su estado: llena cuando es nueva.

| Pieza | Lo que la gasta | Al final |
|---|---|---|
| Tabla | Las caídas en olas grandes y donde hay poca agua | Más lenta, luego rota: se acabó la sesión |
| Quillas | Las caídas, sobre todo en la arena | Se pierde una quilla, luego otra |
| Invento | Las caídas | Se rompe, y la tabla se va a la orilla |
| Cera | Cada sesión en el agua | Se acaba |
| Traje | El tiempo en el agua | Deja pasar el frío |

En una sesión, una línea dice lo que le pasa a tu equipo, y la imagen lo sigue: un surfista que ha perdido la tabla nada sin
ella. La tabla muestra su forma, su longitud, su color y su material; el traje y las quillas tienen los colores que has elegido.

## El inventario

<img src="/shots/inventory.png" alt="El inventario: una casilla por pieza, una marca en lo que va a la próxima sesión, el estado de la soft top elegida y los botones de reparar y vender (texto en inglés)">

Hay una casilla para cada pieza que tienes; las iguales comparten casilla, con su número. Lo que va a la próxima sesión está
marcado. Pulsa una casilla para saber lo que vale la pieza, luego **Llevar** o **Dejar**. Pulsar la casilla otra vez hace lo
mismo.

**Reparar** devuelve al 90 % una tabla o un neopreno por debajo del 90 %, por la mitad del precio de lo recuperado. El invento, una quilla perdida o la parafina gastada no se reparan. **Vender** paga el 40 % del precio de una pieza, multiplicado por su estado; la tienda pregunta antes. No puedes vender tu última tabla ni tu último neopreno.

## La tienda de surf

<img src="/shots/shop.png" alt="La tienda, en la estantería de las tablas: nueve tablas con sus precios, una señal en las que superan tu dinero, cuatro materiales, seis colores y lo que cambia la tabla (texto en inglés)">

1. Elige una sección, luego una pieza, su material y su color. La pantalla dice lo que cambia en el agua, su precio y el dinero
   que te quedará.
2. Pulsa **Comprar**. Se guarda al momento y va a tu próxima sesión, salvo un traje o una cera para otra agua.

Puedes comprar la misma pieza varias veces: ten algunas pastillas de cera de reserva.

| Material | Tablas y quillas |
|---|---|
| Plástico | El más barato y el más lento; una tabla se daña menos, pero una quilla se pierde más fácilmente |
| Fibra de vidrio | El habitual |
| Madera | Algo más rápida en una ola, más lenta al girar |
| Fibra de carbono | El más caro: rápido y ágil, y sus quillas son las más difíciles de perder |

El color solo cambia el aspecto. Un precio con una señal de aviso supera tu dinero, que está arriba a la derecha: cada día de trabajo paga 80. <kbd>Esc</kbd> vuelve a la próxima sesión.
