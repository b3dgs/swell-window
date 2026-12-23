---
title: Menú y opciones
description: Los botones del menú, las unidades, la vista del ride, las dos dificultades y el guardado.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Menú y opciones

<img src="/shots/menu.png" alt="El menú sobre la playa: Continuar, Nueva partida, Sesión rápida, Opciones, Salir">

| Botón | Qué hace |
|---|---|
| Continuar | Abre tu partida guardada en su calendario. Está gris cuando no hay ninguna |
| Nueva partida | Vuelve a empezar en el primer día. Si ya hay una partida, antes te pregunta, porque se perderá |
| Sesión rápida | Una sesión al momento, siempre en la misma playa, aparte de tu partida |
| Opciones | Las unidades, la vista del ride y la dificultad |
| Salir | Cierra el juego, igual que <kbd>Esc</kbd> aquí |

## Opciones

<img src="/shots/options.png" alt="Las opciones: viento, alturas, temperaturas, vista del ride, dificultad y un ejemplo en las unidades elegidas">

| Línea | Valores |
|---|---|
| Viento | Nudos, km/h, Beaufort |
| Alturas | Metros, Pies |
| Temperaturas | Celsius, Fahrenheit |
| Vista del ride | Desde arriba, De frente |
| Dificultad | Arcade, Real |

El primer valor de cada línea es el del principio. Una línea de abajo muestra un ejemplo en tus unidades. Tus elecciones
se conservan de una vez para otra.

## Arcade o Real

Las olas, el tiempo y el ritmo de los indicadores son los mismos. Lo que cambia es tu cuerpo:

| | Arcade | Real |
|---|---|---|
| Remada y esprint | Más rápidos | Más lentos |
| Resistencia y fuelle | Se gastan menos y vuelven antes | Se gastan más y vuelven más despacio |

Un jugador nuevo empieza en Arcade. La elección cuenta desde el principio de la siguiente sesión, y el diario recuerda
cuál jugaste.

## El guardado

Hay una sola partida en curso, que se guarda sola: tras una sesión, un cambio de día o de equipo, o unas vacaciones. No hay
botón de guardar. Una sesión a medias no se guarda: si cierras el juego en mitad de ella, vuelves al calendario del mismo
día, antes de empezarla.
