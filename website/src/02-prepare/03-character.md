---
title: Your character
description: The surf level, the endurance and the form of your surfer, and what they change in the water.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java -->

# Your character

<img src="/shots/character.png" alt="The character: height, weight, the surf level with a mark for each manoeuvre to open, the endurance, the form today and whether the day is free">

| Line | What it changes |
|---|---|
| Height, Weight | Nothing in the water today |
| Surf level | The manoeuvres you are offered, and how easy they are |
| Endurance | The size of your endurance bar |
| Form today | How full your endurance and your breath are when you enter the water |
| Today | Free day, on leave, work day, or blocked by an event |

## Keep your form

The form is the only line that moves from day to day. A session lowers it, the more it tired you. A day without surf
brings it back. Three long sessions in a row, and you start the fourth one with a part of your bars already out of use.

::: tip
A flat day is a good day to rest.
:::

## The level and the endurance

Your surf level rises with every wave you ride and every manoeuvre you do, and your endurance with the time you spend in the water. Only sessions that count give it, and both rise more slowly the higher they are. The screen says what comes next: the **Floater**, then the **Tube**, then the **Aerial** open in turn as your level rises. A mark on the gauge shows each one.

After 7 days without a session, both go down slowly, never under those of a new game. The screen says so.

## Money and leave

At the top right are your money and your days of leave. Each work day pays you, and the
[surf shop](./02-equipment.md) sells boards and all that goes with them. The days of leave free you from work, and you get ten again on 1 January.
