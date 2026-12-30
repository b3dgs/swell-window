---
title: Menu and options
description: The buttons of the menu, the units, the view of the ride, the two difficulties, and the save.
---

<!-- Sources: docs/game.md, game/src/main/resources/com/b3dgs/swellwindow/strings/en.json, game/src/main/java/com/b3dgs/swellwindow/screen/QuickScreen.java, game/src/main/java/com/b3dgs/swellwindow/sound/SoundMusic.java -->

# Menu and options

<img src="/shots/menu.png" alt="The menu over the beach: Continue, New game, Quick session, Options, Exit">

| Button | What it does |
|---|---|
| Continue | Opens your saved game on its calendar. It is grey when there is none |
| New game | Starts again on the first day. If a game exists, a question comes first, since it will be lost |
| Quick session | One session at once, outside of your game, in the conditions you set |
| Options | The sound, the language, the view of the ride, the timing, the paddle, the difficulty and the units |
| Exit | Leaves the game, as <kbd>Escape</kbd> does here |

## The quick session

<img src="/shots/quick-session.png" alt="The quick session: a line each for the time, the sky, the tide, the water, the board, the level, the swell and the wind, and the buttons Menu, Default, Random and Go surfing">

Set the session you want, then press **Go surfing**. The first choices are a fine morning, good for practice: press at once
to play it.

| Line | Choices |
|---|---|
| Time | Dawn, Morning, Afternoon, Evening |
| Sky | Clear, fog, haze or rain |
| Tide | High, falling, low or rising |
| Water | From 12º to 22º. The right wetsuit comes with it |
| Board | Any of the nine |
| Level | 10, 30, 50 or 70%: every skill at that level; from 50%, every manoeuvre can be tried |
| Swell | Its height, its period and its direction |
| Wind | Its speed and its direction |

**Random** draws every line, with waves you can always reach. **Default** goes back to the first choices. When your swell
would break farther out than you can go, a line in red says so: lower the height, or take a higher tide.

The quick session counts in no game: no log, no money, no tired day after it. Your choices stay until you close the game.

Nothing you do in a quick session is learned: your skills do not change.

## Options

<img src="/shots/options.png" alt="The options in two columns: sound, language, ride view, timing and paddling, then difficulty, wind, heights, temperatures and an example">

| Line | Choices |
|---|---|
| Sound | 100, 75, 50, 25%, off |
| Language | As the system, then English, Français, Español, Deutsch, Português, Italiano |
| Ride view | From above, From the front |
| Timing | Normal, Wide, Wide, dives by itself |
| Paddling | Tap, Hold |
| Difficulty | Arcade, Real |
| Wind | Knots, km/h, Beaufort |
| Heights | Meters, Feet |
| Temperatures | Celsius, Fahrenheit |

The first choice of each line is the one you start with. A line at the bottom shows an example in your units. Your choices are kept from one run to the next.

**Sound** sets everything you hear: the music of the menu and of the screens, and the sounds of the beach. The music stops when a session starts: on the beach and in the water, the pause included, you only hear the place. It comes back with the sum-up of the session.

With **Wide**, the green of the gauges is twice as wide, and the marker is slower for the take-off and the manoeuvres. **Wide, dives by itself** adds that you dive under a broken wave without pressing, not as well as with a good press; a wave too strong still needs your press to throw the board. With **Hold**, you keep the paddle down instead of tapping.

## Arcade or Real

The waves, the weather and the timing are the same. What changes is your body:

| | Arcade | Real |
|---|---|---|
| Paddling and sprint | Faster | Slower |
| Endurance, fast energy and breath | Cost less, come back faster | Cost more, come back slower |

A new player starts in Arcade. The choice counts from the start of the next session, and the log remembers which one you
played.

## The save

There is one game in progress, saved by itself: after a session, after a change of day, of gear or of leave. There is no
save button. A session you are playing is not saved: if you close the game in the middle, you come back to the calendar
of the same day, before it.
