---
title: Riding
description: Steering on the wave, the manoeuvres, the two views, and the ways a ride ends.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/ride/ManoeuvreSection.java -->

# Riding

You are on your feet, and the wave breaks behind you. One rule: **stay ahead of the foam, but not too far**.

<img src="/shots/ride-front.png" alt="A ride seen from the front: the foam comes from the right, the surfer runs to the left at the bottom of the wave">

Seen from the front, the ride starts with your [take-off](./02-catching-a-wave.md#_3-stand-up).

## Hold your line

| Move | What it does |
|---|---|
| Up and down, quickly | You pump: you gain speed and run ahead of the foam |
| Toward the foam | You slow down, and the foam catches up |
| Away from the foam | Nothing: only pumping makes you faster |
| Up | You climb to the lip, and lose speed |
| Down | You go down the wave, and gain speed |
| Nothing | You keep your height, and the wave holds you just ahead of the foam |

You never go backward by steering: slowing down is all you get. Only a **cutback** takes you back toward the foam.

The power is in the pocket, just ahead of the foam. Far on the shoulder the wave is flat: you slow down, and it leaves
without you.

### Pumping

Change from up to down and back about twice a second, over a good part of the wave. Each good push is heard, gives
speed and a run ahead of the foam, and costs a little of your fast energy. Pump to pass a section that breaks fast, or to
get room for a cutback, then let go: you come back to the foam. Pump all the time, and you end on the flat shoulder.

The speed you gain fades in a couple of seconds. In Arcade each push costs less, and the **Timing** option set to Wide makes
the rhythm easier. A ride on foam, or on a swell that has not broken, has no pumping.

## The manoeuvres

When the wave and your line allow one, its name and its gauge appear. Press <kbd>Space</kbd> in the green, or let it go:
nothing bad happens. A press just out of the green costs speed. Far out of it, you fall.

<div class="shots">
<figure><img src="/shots/bottom-turn.png" alt="A bottom turn, low on the wave"><figcaption><strong>Bottom turn</strong>: at the bottom of the wave, with some speed</figcaption></figure>
<figure><img src="/shots/cutback.png" alt="A cutback, far on the shoulder"><figcaption><strong>Cutback</strong>: far on the shoulder, to come back to the foam</figcaption></figure>
<figure><img src="/shots/carve.png" alt="A carve in the middle of the wave, with its spray"><figcaption><strong>Carve</strong>: in the middle of the wave, with much speed</figcaption></figure>
<figure><img src="/shots/snap.png" alt="A snap at the top of the wave, at dawn"><figcaption><strong>Snap</strong>: high on a steep wave</figcaption></figure>
</div>

The game never offers the same one twice in a row: change your line, go down, then up again.

Three more open as your [surf level](../02-prepare/03-character.md#the-level-and-the-endurance) rises: the **Floater**, then the **Tube**, then the **Aerial**.

The manoeuvres draw wide lines that you have time to watch. A cutback climbs to the lip, goes down back toward the foam, turns and leaves again with the wave. A longer board draws them narrower and finds them a little harder. In the foam, there are none.

Each manoeuvre takes **fast energy**, the bolt: the bottom turn the least, the aerial the most. With too little left, the turn is
still done but weaker: it goes less far and leaves you slower. When the ring of the bolt turns red under an offer, you cannot pay
it in full: let it go, it comes back.

<img src="/shots/manoeuvre-short.png" alt="A bottom turn offered while the ring of the bolt is red and empty">

## Two views

Press <kbd>V</kbd> in a ride to see it from above or from the front. It is the same ride, with the same keys: right is
right, up is the lip. The game keeps the view you used last. You can also choose it in the
[options](../01-start/02-menu-and-options.md#options).

<img src="/shots/ride-above.png" alt="The same ride from above: the surfer ahead of the foam, with the gauge of a cutback">

In the foam, the view from the front shows nothing of the wave but its white water.

## How a ride ends

**Closing out!** warns you that the wave is about to fall all at once ahead of you. Take what is left, or leave.

<img src="/shots/closing-out.png" alt="The warning Closing out under the surfer, high on the wave">

| The game says | What happened |
|---|---|
| Clean kick out | You left over the top: at the lip, away from the pocket, let go of up, then hold it again |
| The wave faded away | It reached deep water or the shore |
| The wave went on alone | You were too slow, or too far on the shoulder |
| The wave closed out | It fell all at once, with you in it |
| Caught by the foam | You were too slow for the foam: a fall |
| Fell on a manoeuvre | You pressed much too early or too late |
| Hit another surfer | You ran into the surfer who dropped in on you: a fall |
| The swell got too weak | A ride on a swell: there was no push left |
| The swell got too slow | A ride on a swell: it slowed down too much |
| Let go before it broke | A ride on a swell: it was about to break |

A line then gives the length, the time, the height of the wave and the number of manoeuvres. Paddle out again, or go
back to the sand.

A ride led into the rocks of a groyne ends without a fall.

<img src="/shots/ride-result.png" alt="The end of a ride: the wave closed out, 142 m in 17 s, wave 2.4 m, 3 manoeuvres">
