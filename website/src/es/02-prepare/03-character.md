---
title: Tu personaje
description: El nivel de surf, la resistencia y la forma de tu surfista, y lo que cambian en el agua.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java -->

# Tu personaje

<img src="/shots/character.png" alt="El personaje: altura, peso, nivel de surf con una marca por cada maniobra por abrir, resistencia, forma de hoy y si el día es libre (texto en inglés)">

| Línea | Qué cambia |
|---|---|
| Altura, Peso | Nada en el agua por ahora |
| Nivel de surf | Las maniobras que se te ofrecen y lo fáciles que son |
| Resistencia | El tamaño de tu barra de resistencia |
| Forma de hoy | Lo llenos que están tu resistencia y tu fuelle al entrar en el agua |
| Hoy | Día libre, de vacaciones, día de trabajo o bloqueado por un imprevisto |

## Cuida tu forma

La forma es la única línea que cambia de un día a otro. Una sesión la baja, más cuanto más te ha cansado. Un día sin surf la
recupera. Tras tres sesiones largas seguidas, empiezas la cuarta con una parte de tus barras ya fuera de uso.

::: tip
Un día plano es un buen día para descansar.
:::

## El nivel y la resistencia

Tu nivel de surf sube con cada ola que surfeas y cada maniobra que haces, y tu resistencia con el tiempo en el agua. Solo cuentan las sesiones que cuentan, y suben más despacio cuanto más altos están. La pantalla dice lo que viene: el **Floater**, el **Tubo** y el **Aéreo** se abren por turno al subir tu nivel. Una marca en la barra muestra cada uno.

Tras 7 días sin sesión, los dos bajan poco a poco, nunca por debajo de los de una partida nueva. La pantalla lo dice.

## Dinero y vacaciones

Arriba a la derecha están tu dinero y tus días de vacaciones. Cada día de trabajo te pagan, y la
[tienda de surf](./02-equipment.md) vende tablas y todo lo que va con ellas. Las vacaciones te libran del trabajo, y vuelves a tener diez días el 1 de enero.
