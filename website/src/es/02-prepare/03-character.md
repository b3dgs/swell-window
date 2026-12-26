---
title: Tu personaje
description: El nivel de surf, la resistencia y la forma de tu surfista, y lo que cambian en el agua.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java, game/src/main/java/com/b3dgs/swellwindow/body/Skill.java -->

# Tu personaje

<img src="/shots/character.png" alt="El personaje: altura, peso, nivel de surf con una marca por cada maniobra por abrir, resistencia, forma de hoy y si el día es libre (texto en inglés)">

| Línea | Qué cambia |
|---|---|
| Altura, Peso | Nada en el agua por ahora |
| Nivel de surf | Las maniobras que se te ofrecen y lo fáciles que son |
| Resistencia | La resistencia que tienes en una sesión |
| Forma de hoy | Lo llenos que están tu resistencia y tu energía rápida al entrar en el agua |
| Hoy | Día libre, de vacaciones, día de trabajo o bloqueado por un imprevisto |

## Cuida tu forma

La forma es la única línea que cambia de un día a otro. Una sesión la baja, más cuanto más te ha cansado. Un día sin surf la
recupera. Tras tres sesiones largas seguidas, empiezas la cuarta con una parte de tus indicadores ya fuera de uso.

::: tip
Un día plano es un buen día para descansar.
:::

## Las habilidades

Tu surfista aprende haciendo, campo por campo. Cada intento sube su campo, aunque falle, pero menos. Un campo sube menos cuanto
mejor eres. Una sesión se juega con las habilidades con las que llegaste: lo que aprendes cuenta a partir de la siguiente.
Una sesión rápida no enseña nada.

<img src="/shots/skills.png" alt="El panel de habilidades: una casilla por campo y otra para el nivel, con su valor, lo que dio la sesión, su barra y lo que aporta (texto en inglés)">

| Habilidad | La sube | Lo que aporta al dominarla |
|---|---|---|
| Despegue | Cada ola que intentas | Un verde más ancho que espera la ola, menos energía rápida |
| Deslizamiento | El tiempo de pie, también en la espuma y en el oleaje | Más velocidad en la ola, más rápido hacia los lados |
| Remada | El tiempo remando, el doble al esprintar | Más rápido, menos resistencia, una ola más fácil de coger |
| Pato | Cada ola rota | Un verde más ancho, un pato flojo gasta menos aliento |
| Resistencia | Cada esfuerzo | Una reserva mayor para toda la sesión |
| Aliento | El tiempo bajo las olas | Más tiempo en la espuma antes de quedarte sin aliento |
| Bottom turn, cutback, carve, snap | Cada intento | Un verde más ancho, un giro mayor, menos energía rápida |
| Floater, tubo, aéreo | Cada intento, una vez abiertos | Lo mismo |

Abre el panel con **Habilidades**: en la pestaña Personaje, en el calendario tras una sesión y en la pausa. El final de una
sesión nombra las habilidades que más han subido. Tras 7 días sin surfear, bajan poco a poco, nunca por debajo de las de una
partida nueva.

## El nivel y la resistencia

Tu nivel de surf sale de tus habilidades: tu despegue, tu deslizamiento y tus dos mejores giros. Abre el **Floater** al 20%,
el **Tubo** al 30% y el **Aéreo** al 50%. Una marca en la barra muestra cada uno. Tu resistencia es lo que cabe en el indicador del
corazón: cada esfuerzo en el agua la aumenta. Las dos bajan poco a poco sin surfear.

## Dinero y vacaciones

Arriba a la derecha están tu dinero y tus días de vacaciones. Cada día de trabajo te pagan, y la
[tienda de surf](./02-equipment.md) vende tablas y todo lo que va con ellas. Las vacaciones te libran del trabajo, y vuelves a tener diez días el 1 de enero.
