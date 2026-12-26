---
title: The screen and the gauges
description: "The times, the compass, the conditions and the four round gauges: endurance, fast energy, breath and comfort."
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/hud/HudPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudRingPainter.java, game/src/main/java/com/b3dgs/swellwindow/hud/HudCompass.java -->

# The screen and the gauges

During a session, the screen tells you the time, the wind, the waves and the state of your body. The compass, the times and, on a computer, the conditions show on the sand too. The gauges show as soon as you are in the water.

## What is where

<img src="/shots/interface.png" alt="The screen in the water on a computer: two times at the top left, a hint at the top, the compass at the top right, four round gauges at the bottom left and the conditions at the bottom right">

| Place | What is there |
|---|---|
| Top left | Two times |
| Top centre | A hint, or the result of your last ride |
| Top right | The compass. The pause button is on its left when it shows |
| Bottom left | The four round gauges |
| Under your surfer | The gauge of a press: dive, stand up, manoeuvre |
| Bottom right | On a computer, the conditions. On a touch screen, your two buttons |
| Sides | The way and the distance to the other peaks |

On a touch screen there is no panel of the conditions: the two buttons take its corner.

<img src="/shots/interface-touch.png" alt="The same moment on a touch screen: the two large buttons at the bottom right, in place of the conditions">

## The two times

- On top, with a clock: the time of your device, on 24 hours. It goes on during the pause, so you know when to stop playing.
- Under it, with a stopwatch: how long you have been in this session. It starts at zero and stops during the pause.

## The compass

The beach is on the west coast of France: the ocean is to the west, at the top of the screen, the dune to the east, at the bottom, north is to the right and south to the left.

- The **arrow** goes with the wind: it points to where the wind is going. Its tail is on the side the wind comes from.
- The **crests** outside the dial are on the side the waves come from, and move with them.
- The **ring** tells the side of the wind. It is not lit, and the arrow is faint, when there is hardly any wind.

<div class="shots">
<figure><img src="/shots/compass-offshore.png" alt="The compass with a green ring at the bottom: the wind comes from the land"><figcaption><strong>Green</strong>: offshore, from the land. The best</figcaption></figure>
<figure><img src="/shots/compass-cross-shore.png" alt="The compass with a yellow ring on both sides: the wind blows along the beach"><figcaption><strong>Yellow</strong>: cross-shore, along the beach</figcaption></figure>
<figure><img src="/shots/compass-onshore.png" alt="The compass with a red ring at the top: the wind comes from the ocean"><figcaption><strong>Red</strong>: onshore, from the ocean</figcaption></figure>
</div>

## The conditions

On a computer, the panel at the bottom right gives the strength of the wind, the height of the waves, the tide with an arrow that says whether it rises or falls, and the period of the swell. It uses the [units of the options](../01-start/02-menu-and-options.md#options). The waves are often taller where they break. On a phone, look at the [calendar](../02-prepare/01-forecast.md) before you leave.

## The gauges

Four round gauges are at the bottom left. Each ring fills clockwise around its sign. A warning sign at the bottom of a ring asks for your attention.

<img src="/shots/gauges.png" alt="The four round gauges at their best: a heart for the endurance, a bolt for the fast energy, bubbles for the breath and a thermometer for the comfort">

| Gauge | Sign | What it is |
|---|---|---|
| Endurance | A heart | Your whole session. Empty, it is over |
| Fast energy | A bolt, a yellow ring | Sprint, wave, standing up, manoeuvres |
| Breath | Bubbles, a pale blue ring | What you have left after time in the foam |
| Comfort | A thermometer | Cold in the blue, hot in the orange, well in the green |

## Endurance

It pays for almost everything: paddling, passing broken waves, tumbling, riding. It comes back when you rest: slowly
when you float, much faster on the sand.

- After a broken wave, what it cost flashes for a moment.
- When little is left, the ring turns **red** and shows the warning sign.

<img src="/shots/gauges-low.png" alt="Low endurance: the ring of the heart is red, with a warning sign, and the part beyond the white notch is out of use">

## Fast energy

Each tap of the sprint takes some, and so do paddling for a wave, standing up and each [manoeuvre](./03-riding.md#the-manoeuvres).
While you paddle, five small marks inside the ring show how fast you tap.

<img src="/shots/gauges-sprint.png" alt="In a sprint: the five marks inside the ring of the bolt are lit">

Empty, the ring turns red and the sprint does nothing for a few seconds. Paddle slowly or float: it soon comes back.
Under a manoeuvre that costs more than what is left, it turns red too.

<img src="/shots/gauges-out-of-breath.png" alt="No fast energy left: the ring of the bolt is empty and red">

## Breath

The foam takes your breath: a missed duck dive, a missed take-off, a fall or a wave that closes out. A board thrown away
too, a little. A good duck dive keeps it. It comes back at the surface, faster when you rest.

| Breath ring | What it means |
|---|---|
| Pale blue | All is well |
| Orange | Getting short: dive under the waves, or rest out of the foam |
| Red, flashing | Danger: your endurance falls fast. Get out of the foam and float |

<img src="/shots/breath-danger.png" alt="Out of breath among the foam: the ring of the bubbles is red and a line tells to get out and float">

## The white notches

The heart and the bolt have a white notch: rest cannot fill the ring beyond it. The notches go down with time and effort,
a little at each stroke and more in a tumble, and they do not come up again before the next session. The dull part beyond
the notch is out of use. The breath has no notch.

So a session has a natural end. When the notch of the heart is low, it is time to pick your last wave.

## Comfort

The cursor should stay in the **green**, at the top of the ring. The temperature of the water and
[your wetsuit](../02-prepare/02-equipment.md) decide where it goes; paddling warms you, floating cools you.

| Cursor | What it does |
|---|---|
| In the green | Nothing: you are fine |
| In the blue, too cold | Your endurance drains, and rest does not bring it back |
| In the orange, too hot | Paddling costs more endurance |

<div class="shots">
<figure><img src="/shots/gauges-cold.png" alt="Too cold: the cursor is at the blue end of the ring, with a warning sign"><figcaption>Too cold: get out, or keep paddling</figcaption></figure>
<figure><img src="/shots/gauges-hot.png" alt="Too hot: the cursor is at the orange end of the ring, with a warning sign"><figcaption>Too hot: float for a while</figcaption></figure>
</div>

With the wetsuit advised, the cursor stays in the green whatever you do.

## Out of endurance

<img src="/shots/gauges-exhausted.png" alt="Out of endurance: the ring of the heart is empty">

Empty, you can no longer dive, sprint nor catch waves, and resting does not cancel it. Go back to the sand: the session ends
there. If you are too long on the way, it ends by itself.
