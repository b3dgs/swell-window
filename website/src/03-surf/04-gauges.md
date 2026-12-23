---
title: The gauges
description: Endurance, breath, their white marks, and the comfort bar.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java -->

# The gauges

They are in the upper left corner as soon as you are in the water.

<img src="/shots/gauges.png" alt="The gauges at the start: the endurance with a heart, the breath with a bolt, and the comfort under them, all at their best">

| Gauge | Sign | What it is |
|---|---|---|
| Endurance | A heart, the thick bar | Your whole session. Empty, it is over |
| Breath | A bolt, the thin yellow bar | A few seconds of sprint |
| Comfort | A thermometer | Cold on the left, hot on the right |

## Endurance

It pays for almost everything: paddling, passing broken waves, tumbling, riding. It comes back when you rest: slowly
when you float, much faster on the sand.

- After a broken wave, what it cost flashes for a moment.
- When little is left, the bar turns **red**.

<img src="/shots/gauges-low.png" alt="Low endurance: the bar is red, and the part beyond the white mark is out of use">

## Breath

Each tap of the sprint takes some, and so does paddling for a wave. The five small marks under the bar show how fast you
tap.

<img src="/shots/gauges-sprint.png" alt="In a sprint: the breath is half empty and the five marks are lit">

Empty, the bar turns red and the sprint does nothing for a few seconds. Paddle slowly or float: it soon comes back.
Nothing else is lost.

<img src="/shots/gauges-out-of-breath.png" alt="Out of breath: the thin bar is red and nearly empty">

## The white marks

Each of the two bars has a white mark: rest cannot fill it beyond. The marks go down with time and effort, a little at
each stroke and more in a tumble, and they do not come up again before the next session. The dull part beyond the mark is
out of use.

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
