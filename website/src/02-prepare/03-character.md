---
title: Your character
description: The surf level, the endurance and the form of your surfer, and what they change in the water.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/body/Character.java, game/src/main/java/com/b3dgs/swellwindow/body/Skill.java -->

# Your character

<img src="/shots/character.png" alt="The character: height, weight, the surf level with a mark for each manoeuvre to open, the endurance, the form today and whether the day is free">

| Line | What it changes |
|---|---|
| Height, Weight | Nothing in the water today |
| Surf level | The manoeuvres you are offered, and how easy they are |
| Endurance | How much endurance you have in a session |
| Form today | How full your endurance and your fast energy are when you enter the water |
| Today | Free day, on leave, work day, or blocked by an event |

## Keep your form

The form is the only line that moves from day to day. A session lowers it, the more it tired you. A day without surf
brings it back. Three long sessions in a row, and you start the fourth one with a part of your gauges already out of use.

::: tip
A flat day is a good day to rest.
:::

## Skills

Your surfer learns by doing, field by field. Each try raises its field, a missed one too but less. A field rises less as you
get better. A session is played with the skills you came with: what you learn counts from the next one. A quick session
teaches nothing.

<img src="/shots/skills.png" alt="The Skills panel: a cell for each field and for the surf level, with its value, what the session gave, its gauge and what it gives now">

| Skill | Raised by | What it gives as you master it |
|---|---|---|
| Take-off | Each wave you paddle for | A wider green that waits for the wave, less fast energy spent |
| Wave riding | Time on your feet, in the foam and on a swell too | More speed on the wave, faster to a side |
| Paddling | Time paddling, twice as much in a sprint | Faster, less endurance spent, a wave caught more easily |
| Duck dive | Each broken wave you meet | A wider green, a poor dive takes less breath |
| Endurance | Each effort | A larger reserve for the whole session |
| Breath | Time under the waves | More time in the foam before you are short of breath |
| Bottom turn, cutback, carve, snap | Each try | A wider green, a larger turn, less fast energy spent |
| Floater, tube, aerial | Each try, once open | The same |

Open the panel with **Skills**: on the Character tab, on the calendar after a session, and in the pause. The end of a session
names the skills that rose most. After 7 days without surfing, the skills fade slowly, never under those of a new game.

## The level and the endurance

Your surf level is drawn from your skills: your take-off, your wave riding and your two best turns. It opens the **Floater**
at 20%, the **Tube** at 30% and the **Aerial** at 50%. A mark on the gauge shows each one. Your endurance is what your
heart gauge holds: every effort in the water raises it. Both go down slowly without surfing.

## Money and leave

At the top right are your money and your days of leave. Each work day pays you, and the
[surf shop](./02-equipment.md) sells boards and all that goes with them. The days of leave free you from work, and you get ten again on 1 January.
