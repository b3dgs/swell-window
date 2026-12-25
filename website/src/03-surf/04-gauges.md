---
title: The gauges
description: Endurance, fast energy, breath, their white marks and the comfort bar.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# The gauges

They are in the upper left corner as soon as you are in the water.

<img src="/shots/gauges.png" alt="The gauges at the start: the endurance with a heart, the fast energy with a bolt, the breath with bubbles, and the comfort under them, all at their best">

| Gauge | Sign | What it is |
|---|---|---|
| Endurance | A heart, the thick bar | Your whole session. Empty, it is over |
| Fast energy | A bolt, the thin yellow bar | Sprint, wave, standing up, manoeuvres |
| Breath | Bubbles, the pale blue bar | What you have left after time in the foam |
| Comfort | A thermometer | Cold on the left, hot on the right |

## Endurance

It pays for almost everything: paddling, passing broken waves, tumbling, riding. It comes back when you rest: slowly
when you float, much faster on the sand.

- After a broken wave, what it cost flashes for a moment.
- When little is left, the bar turns **red**.

<img src="/shots/gauges-low.png" alt="Low endurance: the bar is red, and the part beyond the white mark is out of use">

## Fast energy

Each tap of the sprint takes some, and so do paddling for a wave, standing up and each [manoeuvre](./03-riding.md#the-manoeuvres).
The five small marks under the bar show how fast you tap.

<img src="/shots/gauges-sprint.png" alt="In a sprint: the bolt bar is half empty and the five marks are lit">

Empty, the bar turns red and the sprint does nothing for a few seconds. Paddle slowly or float: it soon comes back.
Under a manoeuvre that costs more than what is left, it turns red too.

<img src="/shots/gauges-out-of-breath.png" alt="No fast energy left: the bolt bar is red and nearly empty">

## Breath

The foam takes your breath: a missed duck dive, a missed take-off, a fall or a wave that closes out. A board thrown away
too, a little. A good duck dive keeps it. It comes back at the surface, faster when you rest.

| Breath bar | What it means |
|---|---|
| Pale blue | All is well |
| Orange | Getting short: dive under the waves, or rest out of the foam |
| Red, flashing | Danger: your endurance falls fast. Get out of the foam and float |

<img src="/shots/breath-danger.png" alt="Out of breath among the foam: the bubbles bar is red and a line tells to get out and float">

## The white marks

The heart and the bolt have a white mark: rest cannot fill the bar beyond it. The marks go down with time and effort, a little at
each stroke and more in a tumble, and they do not come up again before the next session. The dull part beyond the mark is
out of use. The breath has no mark.

So a session has a natural end. When the mark of the heart is low, it is time to pick your last wave.

## Comfort

The cursor should stay in the **green**. The temperature of the water and [your wetsuit](../02-prepare/02-equipment.md)
decide where it goes; paddling warms you, floating cools you.

| Cursor | What it does |
|---|---|
| In the green | Nothing: you are fine |
| In the blue, too cold | Your endurance drains, and rest does not bring it back |
| In the orange, too hot | Paddling costs more endurance |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Too cold: the cursor is in the blue end, which flashes"><figcaption>Too cold: get out, or keep paddling</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Too hot: the cursor is in the orange end, which flashes"><figcaption>Too hot: float for a while</figcaption></figure>
</div>

With the wetsuit advised, the cursor stays in the green whatever you do.

## Out of endurance

<img src="/shots/gauges-exhausted.png" alt="Out of endurance: the bar of the heart is empty">

Empty, you can no longer dive, sprint nor catch waves, and resting does not cancel it. Go back to the sand: the session ends
there. If you are too long on the way, it ends by itself.
