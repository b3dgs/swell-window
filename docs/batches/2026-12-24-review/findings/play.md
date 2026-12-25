# The game played: findings

Batch A2 of [the review run](../../2026-12-24-review.md), on 2026-12-24, at commit `ad1d43c`. Nothing was changed.

How it was played, and what "seen in" means below:

- **capture**: the whole game (`Play`) driven step by step in a window of 1280x720 with the light and the sky, in the six
  languages, in arcade and in real; or the desktop JAR under a display with its mouse and keys (new game, session, end,
  kill, continue in another language, exit).
- **robot**: `SurfRobot` and `SessionPlayer` of the tests, with other presses: never, late, another key, another pace.
  "The year" is every free day from the first one, day 123, to day 482 (108 days, 4 slots each, seed 11): an average
  player (two presses in three right), arcade, 7 minutes in the water, 1157 rides.
- **playtest**: the 13 scripts of the game pass. **test**: `HudTest`, `HudRideTest`, `FirstSessionTest`,
  `SessionPlayersTest` and `GearSeasonTest` pass.
- **code**: read, not seen on the screen.

Not played: a phone. Touch was driven by the code of the buttons and looked at in captures with them shown, never with
fingers. Sounds were not heard. Sizes on a phone are worked out for a 6.1 inch screen, 68 mm high in landscape.

A robot plays like nobody: it knows the best moment and steers simply. Its ride times tell what a wave gives, not what a
good player makes of it. Every number proposed here is `PROPOSED`.

## 1. Polish

### P1. The hint of the take-off shows the wrong key

- **Where**: in the water, from the first tap for a wave. `HudHint.TAKE_OFF` in
  `game/src/main/java/com/b3dgs/swellwindow/hud/HudHint.java`, drawn by `HudPainter.composeHint`.
- **What a player meets**: the panel shows the key **Space** beside "Keep tapping to paddle, then press in the green to stand
  up". Tapping is F. Who taps the key shown fails: a press of Space before the green is "too early" and loses the wave.
  Same text and same single key in the six languages, and one icon on a touch screen. The panel over the gauge already
  says "Stand up" while the thing to do is still to tap.
- **Seen in**: robot, first day, afternoon: tapping both F and Space, 27 waves tried, 0 taken; tapping F alone, 8 of 9.
  [Capture](../play/take-off-wrong-key.png).
- **Change**: two hints in place of one. Until the gauge runs: key F, "Keep tapping". When it runs: key Space, "Press in the
  green to stand up". The title of the gauge panel is "Paddle!" with the icon of the paddle until the cursor starts. As
  a net, ignore a press of `act` in the first quarter of the take-off gauge.
- **Size**: small.

### P2. The first session gives rides of two seconds

- **Where**: new game, day 123, slot Dawn, the one chosen by default (`Flow`, first slot of the day).
- **What a player meets**: every wave closes out. The first manoeuvre is offered one second after the take-off and the
  ride is over before its green. The two hints of the ride have 1 and 1.1 seconds to be read. The same day has a
  long wave in the afternoon.
- **Seen in**: robot, always right, 5 minutes a slot, median and longest ride: dawn 2.2 s and 7.8 s; morning 4.2 and 8.0;
  afternoon 8.1 and 20.8; evening 3.3 and 5.6. In 10 minutes at dawn: 17 rides, 15 closed out in 1.7 to 2.8 s; the two others were in
  the foam and lasted 8 and 9 s. [Capture](../play/first-ride-closed.png).
- **Change**: the calendar opens on the best slot still open of the day by its rating, the lighter wind when equal. On day
  123 it is the afternoon (four pips, 1 kn), against three pips at dawn. Keep the first day itself: it is well chosen.
  A test: from the default slot, the median ride of the robot is over 5 seconds.
- **Size**: small.

### P3. The first picture hides the player and says nothing

- **Where**: the sand, from the start of every session.
- **What a player meets**: the surfer stands on the line of seaweed, 20 pixels wide, in the same dark tones. No text, no key, no
  arrow. Hints exist in the water only: after 15 seconds without a press, still nothing. A new player does not know who
  it is, that it walks with the arrows, nor that the sea is the way.
- **Seen in**: captures, [enlarged four times](../play/start-hidden.png) and [after 15 seconds](../play/start-no-hint.png).
- **Change**: (a) a hint on the sand, the first time in a game: the four arrows (or the finger) and "Walk to the sea. The dark
  water is a channel: its current helps you out."; (b) a ring or an arrow that pulses over the surfer for the first 3
  seconds of a session; (c) no seaweed nor wood within 12 meters of the start (`LifeSand`).
- **Size**: small.

### P4. A close-out is announced as "the next good wave"

- **Where**: the yellow ring of the lineup (`LineupSpot`) and the hint `hint.lineup`, "the next good wave peaks beside it".
- **What a player meets**: a ring without chevrons means a wave that closes out. The game knows it, the manual says it, the
  game never does: it calls it good and leads there. Then "The wave closed out" is written in green, as a
  success, over a fall, and nothing says what to do next time.
- **Seen in**: captures of the first day at dawn, ring without chevrons, then the rides of P2. In the year, 584 rides of 1157 end
  closed out.
- **Change**: the hint says "Chevrons: the side it opens to. None: it closes out." After the first ride closed out in
  less than 4 seconds, a hint: "This wave closes at once: wait for a ring with chevrons, or come back at another tide."
  "The wave closed out" in white, neither green nor red.
- **Size**: small.

### P5. Five pips for a day nobody can surf

- **Where**: calendar, rating of the slots and of the days (`Forecast.rate`).
- **What a player meets**: Saturday 4 December, dawn: 3.8 m, 12 s, offshore, **five pips of five**. The waves break at 4.8
  m, farther out than the surfer can go. The player learns it in the water, from "Too big for now", and the day is
  used. The quick session warns of the same thing before it starts.
- **Seen in**: [capture](../play/calendar-too-big.png). In the year: over 2.5 m at the break, 94 slots of 111 give no
  ride at all; from 2 to 2.5 m, 23 of 50. 23 of the 108 free days are too big in their four slots, 15 of the 26 of the winter.
- **Change**: a slot whose waves break out of reach (the rule of `QuickSession.isTooBig`, from the swell and the tide
  only, on a mean bank, so that the bank of the day stays unknown) shows a warning sign in place of its pips, and the
  line says "Too big for you: the waves break too far out." The day card the same. Going stays allowed. The rating of a
  slot from 2 m up goes down, to 2 pips at 2.5 m.
- **Size**: medium.

### P6. "Paddle now!" does not say to turn first

- **Where**: the lineup, the cue `cue.paddle`.
- **What a player meets**: the surfer that comes to the ring sits facing where it came from. At "Paddle now!" a tap
  of F is then a sprint, sideways or out to sea. The hint that says to turn to the beach shows for 8 seconds in a session.
- **Seen in**: robot, F alone at the cue: 4 waves paddled for in 29 calls; with Down held, 10 in 14.
- **Change**: at the cue, a tap of `paddle` without any move held turns the surfer to the beach and starts the
  take-off. A move toward the ocean still gives up. The cue shows its key as the hints do, each time.
- **Size**: small.

### P7. A surfer without a board is told to throw it

- **Where**: swimming after the board is lost or broken: `HudAction.of(Surfer)`, `result.thrown`.
- **What a player meets**: "Throw the board!", then "Board away!", then "Duck dive", with no board. And one loss is told twice at
  the same time by two panels, one over the other, in two wordings.
- **Seen in**: [capture](../play/no-board-throw.png) and [the two panels](../play/no-leash-twice.png).
- **Change**: without a board the gauge says "Dive!" and the results "Good!" or "Missed!". `gear-event.board-gone` says what
  happened only ("No leash: your board is gone."), the hint says what to do.
- **Size**: small.

### P8. The hint of the dive shows after a fall from a wave

- **Where**: `HudHints.update`: any broken wave on the surfer starts `DIVE`, that of its own fall too.
- **What a player meets**: a take-off missed says "Breaking too big!", and at the same time "Broken wave! Press when the marker is
  in the green to dive under it", with no marker. The hint that matters, "It broke on you: wait a little farther out", came
  8 seconds later. The 8 seconds of the hint of the dive are used for nothing.
- **Seen in**: [capture](../play/fall-wrong-hint.png), first wave of the first afternoon, at 10.6 s, and 18.7 s for the other.
- **Change**: no hint of a pass while the surfer tumbles; `UNDER` and `BROKE` before `DIVE` and `BAIL` when no new
  wave comes within 5 seconds.
- **Size**: small.

### P9. The end of the endurance is not told for six seconds

- **Where**: `HudPainter.compose(HudCorner)`: the summary of a ride hides every hint.
- **What a player meets**: out of endurance at the end of a ride, the bar is empty and the panel shows the ride. "Exhausted! Go
  back to the sand" waits. The time to come back already runs, 30 seconds at least.
- **Seen in**: [capture](../play/exhausted-untold.png), endurance emptied by the test.
- **Change**: `EXHAUSTED`, `BROKEN` and `SWIM` go before the summary; the summary comes after, on the sand.
- **Size**: small.

### P10. Two seconds in the water use the day, and set a record

- **Where**: the end of a session (`PlaySession`, `Career.endSession`, `LogRecord`).
- **What a player meets**: a first wave taken on the head, Escape to look for help, "End it", and the free day of the week is
  gone. The log says "New record!" for 2 seconds in the water.
- **Seen in**: the desktop JAR, [capture](../play/session-two-seconds.png).
- **Change**: a session of less than one minute in the water and without a ride does not count: the slot is still open and no row is
  written. No record of time under one minute.
- **Size**: small. The rule "one session a day" is `PROPOSED`; this does not change it.

### P11. No pause by its name, and none when the window is left

- **Where**: a session.
- **What a player meets**: Escape stops the game, but asks "End the session?", which looks like leaving. There is no pause on
  the keys shown, no list of the keys, no way to the options. When another window takes the focus on desktop, the
  waves go on.
- **Seen in**: [capture](../play/pause-question.png); code: nothing in the game listens to the focus.
- **Change**: the same panel becomes "Pause": Keep surfing (first), Keys, Options, End the session; the last one keeps the
  line "You only surf once a day." The loss of the focus opens it.
- **Size**: medium (small without Options).

### P12. Small texts

All small, seen in captures of the menus in the six languages. No text is cut and none overflows.

- Degrees are written with "º" (the ordinal sign, underlined in the font) in place of "°": `format.degrees` in the six files,
  and one character in the font.
- French shop: the price goes alone to the next line as ": 550" ([capture](../play/shop-fr.png)). No line break before
  " :", " !" and " ?" in French.
- The icons over the columns of the calendar and of the log have a name only under the pointer: a player on the keys never
  reads them. Show the name of the columns in turn on the line, or a row of short names on the first day.
- At dawn some flecks of the foam of the edge take the color of the sand ([capture](../play/start-hidden.png), upper left): the light
  filter takes them for land. To see with the pictures (F2).
- "0 manoeuvres" after a ride in the foam, which allows none: leave the line out.

### What is good, and must stay

- The reasons of a take-off missed ("Too slow for it!", "Too flat here!", "Breaking too big!") are right and short.
- The gauge under the surfer never hides the wave. Good, early and late are told apart.
- The ride from the front is the best moment of the game: a cutback reads at once, "Closing out!" comes in time.
- The switch of the view on a touch screen waits one second after the take-off, so the last tap of the paddle does not flip it.
- Two presses from the menu to the water. The clock of the next day can be skipped. "New game" and "End" focus the safe button.
- The save: a game killed after a session comes back whole, in another language too.
- The wait is short: about 30 seconds between two waves at the lineup, 67 at most in ten minutes. A perfect player lasts 31
  minutes in arcade; an average one in real, on 1.6 to 1.9 m, is exhausted after 6 to 15 minutes (tables of `docs/game.md`).

## 2. Accessibility

### A1. No option helps with timing

- **What a player meets**: the width of the green, in milliseconds, smallest, median and largest over five surfable
  slots, level 10%:

  | | Take-off | Bottom turn | Carve | Cutback | Snap | Duck dive |
  |---|---|---|---|---|---|---|
  | Funboard | 317, 485, 558 | 332, 488, 565 | 263, 419, 494 | 383, 460, 508 | 240, 243, 243 | 333, 468, 657 |
  | Longboard | 308, 492, 591 | 241, 406, 498 | 240, 337, 435 | 240, 371, 430 | none | 283, 477, 617 |

  The usual ones are fair: a press 200 ms late still takes the wave, 300 ms late never does. A player with a slow or an unsteady
  hand needs twice that. The difficulty Arcade changes energies and speed, not the gauges.
- **Seen in**: robot, widths read from the actions, and presses delayed by 100, 200, 300 and 400 ms.
- **Change**: an option "Timing": Normal (default), Wide (green twice as wide, cursor 1.5 times slower for the manoeuvres), and
  "Automatic" for the duck dive only. The rows of the log do not say it.
- **Size**: small (`TimedAction` has one place for both numbers).

### A2. The paddle needs fast repeated presses

- **What a player meets**: a wave asks 1.5 to 3 taps a second for about 4.5 seconds, 3 to 17 times in ten minutes; the full sprint
  asks 5 a second. Painful or impossible for some hands, and tiring for all on a touch screen.
- **Seen in**: robot, first afternoon, funboard: 1 tap a second takes 6 waves in 12, 1.5 takes 9 in 10, faster adds nothing.
- **Change**: an option "Paddle": Tap (default) or Hold, which counts as 4 presses a second. The design asks for repeated presses
  (`VALIDATED`): it stays the default, the option is an aid.
- **Size**: small.

### A3. No volume, no mute, no language

- **What a player meets**: the options have five lines, none for the sound ([capture](../play/options.png)). The language is the
  one of the system: no way to change it.
- **Change**: "Sound": 100% (default), 75, 50, 25, off. "Language": as the system (default), then the six, applied at once or at
  the next start. The page is full at seven lines: go to a pitch of 52 pixels, or two columns as the quick session has.
- **Size**: small for the sound, medium for the language.

### A4. The yellow ring is hard to see, and not yellow at dawn

- **What a player meets**: the one mark that leads the player is a line 2 pixels of the picture thick, 4 on the screen, drawn under the light of the hour.
  Contrast with the water: 1.4 in the day, 1.5 at dawn, where it is salmon, the color of the foam. 3 is the usual minimum for a sign.
  The hint calls it yellow.
- **Seen in**: [capture, dawn and day, four times](../play/ring-dawn-and-day.png); colors measured.
- **Change**: draw it over the light filter, with the interface, in the yellow of the gauges (FFCF4D) with a dark edge of one
  pixel (222C4E, 4.3 to 5.7 against the water), 3 pixels of the picture thick. Always full when the surfer is beyond the break.
- **Size**: small.

### A5. Red texts are too dark

- Contrast measured, 4.5 being the minimum for a text: red results on the blue panels ("Missed!", "Exhausted!") 2.7; orange warnings
  ("Throw the board!") 3.7; red prices in the shop 2.6; a button that is off 2.4. The others pass: white on blue over 8, ink on
  cream over 10, red on cream 4.5.
- **Change**: red on blue FFA8A0 (4.7), orange on blue FFB061 (4.8); a price too high keeps the ink, with a small
  sign beside it, which also takes away the only thing told by color alone.
- **Size**: small.

### A6. The keys cannot be changed, and the mouse alone cannot play

- **What a player meets**: `input/controls.json` is inside the game. With a mouse, holding the button leads the surfer, but
  nothing stands up nor paddles: no screen button with a keyboard plugged in. One hand on the keyboard works: arrows,
  Enter and right Control are side by side; the manual does not say it.
- **Change**: this run: the right button of the mouse for `act`, the wheel button for `paddle` (in the bindings), and
  the keys Enter and right Control told in the panel "Keys" of P11. Later: a page that changes the keys.
- **Size**: small, then large.

### A7. Targets and texts on a phone

- The text of 24 pixels is 2.3 mm high there, about 14 sp: right. The buttons in the water, 12.8 mm, are right too.
- The rows of the calendar are 43 pixels, 4 mm, under the 7 mm of a finger; the tabs of the shop and the arrows of the lines
  too. A miss there costs nothing, since a choice is never a purchase.
- **Change**: none in this run. Measure on a phone first.
- **Size**: medium.

### What is good, and must stay

- Almost nothing is told by color alone: the pace has its mark, the comfort its place, the work day its case, the result its word.
- No flash over 2 per second, nothing that covers the picture. The mists of a change of view are soft.
- Every sound that matters (tick, wave, dive) has its picture. Reduced motion is not needed yet; the only wide move is the zoom of
  0.8 second at the entry.

## 3. Realism

### R1. The surfer never gets better

See M1: a real beginner goes from the foam to the first turns in one season. Here session 70 is session 1.

### R2. A duck dive with a funboard or a longboard

- **What a surfer sees**: nobody pushes a board of 2.3 m or more under a wave. They roll over with it (the "turtle roll"), or let
  it go. The first board of the game duck dives waves of 1.8 m.
- **Change**: from the length of the funboard on (funboard, soft top, gun, longboard), the action is called "Turtle roll", with the same
  rules and the same picture of a surfer under the foam. In the six languages, the shop too ("Duck dive effort").
- **Size**: small for the words; medium with a drawing of its own.

### R3. No wax is worse than ice

- **What a player meets**: without wax the green is 36 to 89 ms wide, 2 to 5 frames of the game: nobody can aim at it, only luck gives
  it. The warning says "your feet will not grip". Real: slippery, yet a beginner still stands up in the foam.
- **Seen in**: robot and [capture](../play/no-wax-window.png).
- **Change**: `RIDE_GRIP_WINDOW` from 0.15 to 0.35 (about 85 to 200 ms): hard, possible. The wrong wax goes from 0.49 to 0.61.
- **Size**: small.

### R4. Half of the rides close out

- **What a surfer sees**: true to a beach break on an ordinary day, and the ride of 4.7 s in the median is too (5 to 10 s in
  real life). But a surfer sees the close-outs before paddling for them and lets them go; here the ring leads there (P4).
- **Seen in**: the year: ends CLOSED 584, CAUGHT 390, SHORE 129, BEHIND 35, FADED 19. A quarter of the rides under 2.7 s, a quarter over 8 s, the longest
  44 s. 51 slots of 211 under 2.5 m have a median under 3 s.
- **Change**: the ring goes to the wave that opens when there is one within 40 seconds, even a little smaller. Do not touch the banks.
- **Size**: medium.

### R5. Numbers far from the real ones

| What | Game | Real | Judgement |
|---|---|---|---|
| Paddling, sprint | 4.5 and 9 m/s | 1.2 and 2 m/s | Four times; the scale of the view (REQ-02). Keep |
| Speed on a wave of 1.5 m | 10 m/s | 7 to 11 | Right |
| Waves in a set, lull | 2 to 6, 3 to 10 min, ten times faster | 3 to 7, 5 to 15 min | Right |
| Tide | 12 h 25, 4.6 m, coefficients | the same on the Atlantic | Right |
| Water, by month | 12.4 (March) to 21.7 (August) | 12 to 22 in the south-west of France | Right |
| Wetsuits | 5/4 to 13, 4/3 to 16, 3/2 to 20 | the same, a hood under 12 | Right |
| Tropical wax | from 20 degrees | from 23 or 24 | A little early. Keep: the game has no warmer water |
| Prices | board 250 to 800, suit 120 to 320, leash 15 to 70, wax 5 | the same in euros | Right |
| Pay | 80 a work day, with nothing else to pay | about 80 after tax, most of it for the rent | Too rich: R6 |

### R6. Money piles up

- **What a player meets**: 500 on day one, 11780 seven months later without buying anything, for a shop whose dearest board costs
  1360. A careful year costs 8 to 19% of the pay (`GearSeasonTest`). After two months the price of a piece is no choice any
  more.
- **Seen in**: [capture](../play/calendar-too-big.png), upper right corner.
- **Change**: a question for the owner: the pay is what is left after the bills, 25 a work day (6000 a year, for 1550 to 3580
  of wear). One number, `CAREER_PAY`, with its test.
- **Size**: small, but it changes the balance.

### What is good, and must stay

- The forecast that slips, the wind from the land at dawn and from the sea in the afternoon, the banks that are not forecast, the
  channels in the bays, the drift that carries the surfer (6 meters in 20 seconds on the first day), a flat summer.
- 64 of the 108 free days of the year can be surfed, never more than 4 free days in a row without a wave.
- The boards differ as they should: the longboard takes everything and turns wide.

## 4. Missing features

| Id | What | Promised or expected | Cost | This run? |
|---|---|---|---|---|
| M1 | Level and endurance that rise | REQ-04, `PROPOSED` | Small to medium | Yes |
| M2 | Repair of a board, of fins, of a suit | REQ-11, `TO BE DEFINED` | Small | Yes |
| M3 | Resale | REQ-11, "Buying and selling" is `VALIDATED` | Small | Yes, with M2 |
| M4 | Hood, gloves, booties | REQ-11, `VALIDATED`; the numbers are not | Medium: a kind of piece, its shelf, its pictures | No |
| M5 | Front view of the beach before the session | REQ-02 and REQ-03, `VALIDATED` | Large | No |
| M6 | Choice of a beach | REQ-03, `VALIDATED` | Large | No |
| M7 | Other surfers and priority | REQ-15, `TO BE DEFINED` | Large | No |
| M8 | Aerials, tubes, floaters | REQ-15: drawn, coded, never offered | None once M1 is there | With M1 |
| M9 | Events of the calendar with a name | REQ-04, `TO BE DEFINED` | Small, texts in six languages | If time is left |
| M10 | Gamepad on desktop | REQ-16, `PROPOSED` | Waits for the engine or for the owner | No |
| M11 | Music | Expected | Medium | No |

### M1. Level and endurance that rise

- **What a player meets**: the tab Character shows "Surf level 10%" and "Endurance 30%" as gauges to fill. They never move
  (`Character` has no method that changes them). So the floater (level 0.2), the tube (0.3) and the aerial (0.5) **cannot be done by
  anyone**, in a game or in a quick session: 874 manoeuvres in the year, none of these three. The manual says so; the game does not.
- **Change**: at the end of a session (`Career.endSession`, which has the counts):
  - level: + 0.0006 x (1 - level) for a wave ridden, + 0.0004 x (1 - level) for a manoeuvre done;
  - endurance: + 0.001 x (1 - endurance) for a minute in the water;
  - after 7 days without a session, both lose 0.001 a day, never under the ones of the start.
  - With 12 waves and 9 manoeuvres a session: the floater after about 11 sessions, the tube after about 24, the aerial after about
    55, close to one year. Endurance goes from 30 to about 60% in 60 sessions of 10 minutes.
  - The summary of the session shows what rose, and a line when a manoeuvre opens ("You can now try the floater"). The quick
    session gets a line "Level" (10, 30, 60%), so that every manoeuvre can be tried.
- The save holds both values already: no new version. The table of `GearSeasonTest` and those of the pace are measured with the first
  level and stay true for a start.
- **Size**: medium with its texts; small for the rule alone.

### M2 and M3. Repair and resale

- **What a player meets**: a board at 35% paddles about 10% less and nothing can be done but to buy another. An old piece stays in the
  inventory for ever.
- **Change**: in the inventory, two buttons for the piece chosen. "Repair" (a board or a suit under 95%): to 90%, for half of the part
  lost of its price; not a leash, nor fins that were lost. "Sell": 40% of the price times its state, with a question first; never the last
  board nor the last suit.
- **Size**: small each; the layout of the row of buttons needs care in German and in Portuguese.

## The findings, by severity

| Id | Finding | Size |
|---|---|---|
| P1 | The hint of the take-off shows Space for the taps: 27 waves of 27 lost by who follows it | Small |
| P5 | Five pips for days too big to surf, 15 of the 26 free days of the winter | Medium |
| P2 | First session: rides of 2 seconds in the slot chosen by default, 8 in the afternoon | Small |
| M1, M8 | Level and endurance never rise, three manoeuvres of seven can never be done | Medium |
| P3 | The player is hidden in the seaweed at the start, and nothing says what to do | Small |
| P6 | "Paddle now!" does nothing for a surfer who faces the wrong way: 4 waves of 29 | Small |
| A2 | The paddle needs fast repeated presses, without another way | Small |
| A1 | No aid for the timing: 240 to 570 ms, the same in arcade | Small |
| P4 | A wave that closes out is called the next good wave, and its end is green | Small |
| A4 | The ring has a contrast of 1.4, and is not yellow at dawn | Small |
| A3 | No volume, no mute, no choice of the language | Small, medium |
| R3 | Without wax, a window of 36 to 89 ms that nobody can aim at | Small |
| P11 | No pause by its name, none when the focus is lost | Medium |
| P7 | "Throw the board!" to a surfer without a board; one loss told twice | Small |
| P8 | The hint of the dive during a fall from a wave | Small |
| P9 | "Exhausted!" hidden for 6 seconds by the summary of a ride | Small |
| A5 | Red and orange texts under the contrast needed | Small |
| P10 | Two seconds in the water use the day and set a record | Small |
| A6 | The mouse alone cannot play, the keys cannot be changed | Small, large |
| R6 | Money piles up: nothing is a choice after two months | Small |
| M2, M3 | No repair, no resale | Small |
| R2 | A duck dive with a board that cannot | Small |
| R4 | The ring leads to close-outs when an open wave comes after | Medium |
| P12 | Degrees, French line break, names of the columns, "0 manoeuvres" | Small |
| M9 | Events without a name | Small |
| A7 | Rows of 4 mm on a phone | Medium |
| M4 to M7, M10, M11 | Hood and gloves, front view of the beach, beaches, other surfers, gamepad, music | Medium to large |

## Recommended for this run

In this order: P1, P2, P3, P6, P4, P5, P7, P8, P9, P10, A4, A5, A1, A2, A3 (the sound, then the language), R3, P11, M1 with M8, M2 with M3, A6 (the
mouse only), R2 (the words), P12.

What to check after them: a new player who presses only what the hints show takes a wave in the first session; the robot of P2 from
the default slot; the seven manoeuvres seen in one quick session at level 60%; no text cut in the six languages
(`getCut` of the tests).

## Questions for the owner

1. R6: is the pay what is left after the bills? Proposed: 25 a work day in place of 80.
2. M1: the pace of the level. Proposed: the floater after about 11 sessions, the tube 24, the aerial 55.
3. P10: does a session of less than one minute give the day back? Proposed: yes.
4. R4: does the ring choose the open wave, or show the next one whatever it does? Proposed: the open one.
5. M4: hood, gloves and booties: what they cost in timing. Proposed: a hood takes one step of cold away and nothing else.
6. M5, M6, M7: the front view of the beach, several beaches, other surfers: which one first?
7. M10: the gamepad on desktop waits for a warning of Java 25 at the start: accept it, or wait for the engine?
8. M11: music, or only the sea?
9. A6: a page to change the keys?
