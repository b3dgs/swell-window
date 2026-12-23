---
title: Menu and options
description: The buttons of the menu, the units, the view of the ride, the two difficulties, and the save.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json -->

# Menu and options

<img src="/shots/menu.png" alt="The menu over the beach: Continue, New game, Quick session, Options, Exit">

| Button | What it does |
|---|---|
| Continue | Opens your saved game on its calendar. It is grey when there is none |
| New game | Starts again on the first day. If a game exists, a question comes first, since it will be lost |
| Quick session | One session at once, always on the same beach, outside of your game |
| Options | The units, the view of the ride and the difficulty |
| Exit | Leaves the game, as <kbd>Escape</kbd> does here |

## Options

<img src="/shots/options.png" alt="The options: wind, heights, temperatures, ride view, difficulty, and an example in the units chosen">

| Line | Choices |
|---|---|
| Wind | Knots, km/h, Beaufort |
| Heights | Meters, Feet |
| Temperatures | Celsius, Fahrenheit |
| Ride view | From above, From the front |
| Difficulty | Arcade, Real |

The first choice of each line is the one you start with. A line at the bottom shows an example in your units. Your
choices are kept from one run to the next.

## Arcade or Real

The waves, the weather and the timing are the same. What changes is your body:

| | Arcade | Real |
|---|---|---|
| Paddling and sprint | Faster | Slower |
| Endurance and breath | Cost less, come back faster | Cost more, come back slower |

A new player starts in Arcade. The choice counts from the start of the next session, and the log remembers which one you
played.

## The save

There is one game in progress, saved by itself: after a session, after a change of day, of gear or of leave. There is no
save button. A session you are playing is not saved: if you close the game in the middle, you come back to the calendar
of the same day, before it.
