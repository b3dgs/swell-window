# The review of the pictures and of the sounds

Batch A3 of [the review run](../../2026-12-24-review.md). Nothing was changed. Each finding stands on its own: where, what
shows it, the fix advised, who can do it and its size.

How it was looked at. The game was played headless by the robots of the tests on the renderer of the desktop, at 1280 by
720, and captured: the walk in the 8 directions, the paddle-out, the dive, rides from above and from the front on small and
big waves, the foam ride, the 9 boards, the 4 materials, the 6 colors, dawn, day, evening, rain, fog, haze, 25 knots of wind,
and the screens. Each loop was compared frame by frame. The sounds were measured, and two sessions of 100 and 130 seconds
mixed with the mixer of the engine. **No sound was heard**: there is no sound device. The Android shaders were not run.

"Generator" means that a change of a script under `game/src/assets` is enough; "Java" that the code that draws has to
change, so the fix belongs to F1 or F3, not to F2, whose files hold no Java.

## What is right, and needs nothing

- Every loop closes: the change from the last frame to the first is never more than 1.4 times the usual one but for the
  birds of the sea (40 pixels for 25), too small to see. The 32 frames of the two waters go round without a jump.
- The light comes from the top left in every sheet, in the 8 directions; the shadows of the gulls, wood, weed and of the
  ride fall to the right and down. The interface follows the same rule.
- The pictures are on whole pixels. The world is at 1 pixel on the sand, 2 in the water and in the front view, all of it
  together.
- The interface keeps its colors at dawn and in the evening: the light is only on the world.
- No sound has an offset, the four loops join without a click, and nothing clips: the loudest mix peaks at -3.6 dB.
- The provenance names every file and no missing one; the `--check` of the six generators passes.

## Water and waves

### P01 The foam of a wave starts and ends on a straight vertical cut

![Ends of the fronts, 4 times](../assets/wave-front-ends.png)

- Where: [WavePainter](../../../../game/src/main/java/com/b3dgs/swellwindow/waves/WavePainter.java), `renderCrest`, and
  `front_strip` of `generate-assets.py`.
- Seen: on every broken wave, twice or more in the picture at any time. The front goes from nothing to its whole thickness in
  one column of 4 pixels. Where a single column is broken it shows as a lone white square on the swell line (the first
  two at the top right). Beside the surfer, in the water, the end is a white block with a flat side (first row of the picture of P02).
  `renderCrest` gives a column with a side of 0 half of the size, so the end is never thin.
- Fix: Java, small. Bring the size down to 0 over the last 4 columns (the side as a factor, not `(1 + side) / 2`), and
  draw no run of fewer than 3 broken columns. Generator, small, with it: two short tips, left and right, torn, for the last 8 pixels.

### P02 The wake of the board is made of square stamps

![A start of a ride, 2 times](../assets/wake-pieces.png)

![The sheet, 3 times](../assets/wake-sheet.png)

- Where: `ride/wake.png`, `trail` of `generate-ride.py`.
- Seen: at the take-off a white rectangle hangs behind the board, then a square turned by 45 degrees. A new piece is a full
  block: `TRAIL_AGES` keeps at age 0 a film of 1.0 and edges of 0.8, and the piece fills its length and ends on a straight line.
  Each turn goes through directions 45 degrees apart, so the corners of the blocks show.
- Fix: generator, small. Round and tear the two ends (let the edges close over the last 3 pixels), lower the film of age 0 to
  0.6, make age 0 narrower than age 1, so the wake opens as it goes. Overlap the pieces by 3 pixels.

### P03 The wind is drawn as the same small worm, and its white caps as birds

![25 knots of wind, in the water](../assets/wind-strong.png)

- Where: `sprites/wind-streaks.png`, `wind_streak` and `wind_line`; `sprites/wind-caps.png`, `wind_cap`; of
  `generate-assets.py`. Seen on the desktop; Android draws the streaks by a shader.
- Seen: for one direction of the wind there is one drawing for each of 2 lengths, an S of 16 to 26 pixels. It is
  laid 60 times and more in the view, all alike and parallel: hair or worms, not wind. The caps have 2 drawings, long and thin across
  the swell, with a white hard edge.
- Fix: generator, small: nearly straight streaks (`swing` 1.7 to 0.6, `wave` 0.2 to 0.08), broken in 2 or 3 dashes, fainter at the ends;
  caps wider along the crest and lower, with a ragged back. Java, small: 3 drawings for each length, taken at random.

### P04 The water repeats every 32 pixels

![Deep water, 3 times, at the bottom](../assets/repetition.png)

- Where: `tiles/beach.png`, `deep_water`, `shallow_water` and `splash` of `generate-assets.py`; 4 drawings of each.
- Measure: in the deep water, the picture moved by 32, 64, 96 or 128 pixels looks like itself by 0.27 to 0.34, by 8, 16, 24, 40
  or 48 pixels by 0.00 to 0.16. Seen: the same light mark comes back on one line every 32 pixels, in rows. In the splash, one star of
  foam comes 3 times side by side (the middle of the first picture of P01).
- Fix: generator, medium. 8 drawings for the two waters and the splash in place of 4, and at most one bright mark in each,
  never on the same row in two of them. The room is there (P20). `BeachTiles` reads the drawings of a terrain from the
  tileset: check that it takes 8.

### P05 A diver under the foam is drawn over it at the first frame

![The start of a duck dive, 2 times](../assets/dive-over-foam.png)

- Where: `sprites/board-*.png`, frame 0 of `dive`; the order of `FirstScene.renderBeach`.
- Seen: the nose under water, blue, lies on the white front; the ring of foam of the shortboard crosses the deck of a
  longboard (also in frames 2 and 3 of the picture of P06). Lasts 0.15 second, on each duck dive.
- Fix: generator, medium: the ring for the length of each board, in the sheet of the board and not in the one of the surfer, and
  open where the deck goes through.

## The surfer and its board

### P06 No shadow and no contact on the sand, in the shallows and when it paddles

![Walk on the sand, 3 times](../assets/walk-no-shadow.png)

![From the shallows to the board, 2 times](../assets/wade-and-enter.png)

![Every pose with a longboard](../assets/poses-longboard.png)

- Where: `sprites/surfer.png` and `sprites/board-*.png`: `standing` and `place_board` of `generate-assets.py`.
- Seen: wood, weed and gulls have a shadow on the sand, the surfer and its board have none: they float over the beach. In
  water to the knees the feet are drawn over the water, dry, with no ring, up to the first frame on the board. Lying,
  the board has neither shade nor line of water, then a shadow comes at the take-off.
- Fix: generator, medium. On `stand` and `walk`: the shadow of `generate-life.py`, the same color, 2 pixels right and
  down, for the body, and one of 3 pixels for the board carried. On `float`, `paddle` and `sit`: one row of darker water along the right
  and the lower side of the board, and two pixels of foam at the tail when it paddles. Java, small: a ring on the feet
  while the surfer walks in water deeper than its ankles.

### P07 At dawn and in the evening all the boards and suits become one color

![The 6 colors at dawn, in the morning and in the evening, with a yellow suit](../assets/light-boards-suit.png)

- Where: [LightGrade](../../../../game/src/main/java/com/b3dgs/swellwindow/light/LightGrade.java) and `shaders/light.frag`.
- Measure: from a red to a green board, 178 in the morning, 31 at dawn, 28 in the evening (distance of the colors, on 255 for
  each part). Red, green and yellow are browns. A yellow suit goes to the color of the skin: the surfer looks naked. The
  color bought in the shop is not seen in two slots out of four.
- Cause: each color goes to one of two ramps by its brightness alone, with a strength of 0.92 to 0.98.
- Fix: Java and shader, medium, with the test that compares both. Keep a part of the own hue for what is colored and is neither sand
  nor water: strength times (1 - 0.45 x how far the color is from the ramp of the sand or of the water as drawn). Or draw the player
  after the light, with half of its strength, as the veils of the sky. The sand, the sea and the foam must not change:
  the owner chose them on 2026-12-24.

### P08 The stringer and the marks of a board differ from the shop to the water

![Shop above, water under](../assets/boards-shop-and-water.png)

- Where: `ui/boards.png` (`generate-ui.py`) and `sprites/board-*.png` (`place_board`, `board_letter` of `generate-assets.py`).
- Seen: in fiber glass, the thin stringer is tan in the shop on the shortboard, the hybrid and the funboard, white on the fish and the gun,
  and the egg has none; in the water it is cream, 2 pixels wide and on all of them, the egg too. The white nose of the shortboard is
  2 pixels in the water. On the longboard the stringer fills the space between the two bands.
- Fix: generator, small. A stringer of 1 pixel in the color of the shop, only on the boards that show one there, and the nose of the shortboard 4 pixels long.

### P09 The front view shows one board, whatever the one taken

![A yellow suit and a blue longboard of wood on the left](../assets/front-variants.png)

- Where: `ride/front-surfer*.png`, `front_surfer` of `generate-ride.py`.
- Seen: a longboard of 45 pixels from above is the shortboard from the front, in its color, without its bands or its wood. The design
  says so on purpose. The colors of the suit, the skin and the hair are the same in both views.
- Fix: generator and Java, large: a sheet for a short, a middle and a long board. A question for the owner.

### P10 Few frames where the player looks most

- Where: the timing of `sprites/surfer.json`, `sprites/rider.json` and `ride/front-*.json`.
- Measure: the paddle has 4 frames of 0.3 second, the walk 4 of 0.12, each stance of a ride 2 of 0.15 to 0.25; the sea behind the
  front view has 2 frames of 0.6 second and the flat water 4 of 0.3, while the water from above now has 32 of 0.1.
- Fix: generator, medium: 8 frames for the paddle; 12 frames of 0.1 second for `sea`, `flat` and `trough` of
  `front-water`, by `ripple` of `generate-assets.py`. Both only add frames, the Java reads the time from the sheets.

### P11 The leash is never seen

- Where: no sheet has it, though it is bought, wears and snaps (REQ-11).
- Fix: generator, medium: in `bail` and `fall` only, a dark line from the foot to the tail. Report only.

## The front view

### P12 The trail of a turn looks like a ladder, and is cut straight at its end

![Details, 3 times: trail at the lower left, dark wedges at the top](../assets/front-details.png)

- Where: [FrontTrail](../../../../game/src/main/java/com/b3dgs/swellwindow/front/FrontTrail.java), `renderColumn`; `wall_trail` of
  `generate-ride.py`.
- Seen: at each cutback and snap. Where the board goes straight up or down, a slice of 8 pixels is laid again every 3 rows:
  once the trail is old and thin it shows as the steps of a ladder. Where the board turned back, the trail ends on a
  vertical line of 32 pixels.
- Fix: Java, small: for a steep part take the slices of the first age only and let them go sooner (half of the time), and lay
  the last 2 columns of a turn 4 and 8 pixels shorter.

### P13 Dark blue wedges hang in the face of a hollow wave

- Where: `ride/front-face.png`, `face` of `generate-ride.py`, `FACES["hollow"]`, then `steep`. Shown at the top of the picture of P12.
- Seen: on a wave of more than 2 meters. The teeth of the tone `b` start at a depth of 168 less 52 and go over the shade laid on the foot of
  the wall: their tips stay as triangles without a base.
- Fix: generator, small. The last limit from 168 to 215 for `hollow`, from 196 to 225 for `steep`, so that the dark foot comes from the
  shade alone.

### P14 The flat water breaks along vertical lines

- Where: [FrontFace](../../../../game/src/main/java/com/b3dgs/swellwindow/front/FrontFace.java), `renderFlat`.
- Measure: in one picture, 27 to 32% of the rows change at the columns 223, 555, 983 and 1119, and 2% at the others. The water is
  laid from the foot of the wave at each column, so all its rows step by 2 pixels where that foot does.
- Fix: Java, small. Lay `FLAT` from one row for the whole width, under `TROUGH`, which alone follows the foot.

### P15 The sky has two tones, a ruled edge and 4 clouds

- Where: `sky` and `cloud` of `generate-ride.py`, `ride/front-water.png`. Shown in the picture of P09.
- Seen: the high sky is one flat pale green over half of the picture, then one step to the pale horizon. The clouds have one
  shape, a foot of dashes all alike, and 4 cells. In the rain in the evening the foam and the sky are nearly the same tan.
- Fix: generator, small: two more bands with torn edges between both tones, bluer at the top; clouds of 2 or 3 sizes with a shade under
  them of 2 to 4 rows. The evening in the rain: report only, it is the light the owner chose.

## The sand and what lies on it

### P16 The line of seaweed is three pieces in a row

- Where: `life/weed.png`, `wrack-1` to `wrack-3` of `generate-life.py`. Shown in the picture of P04, 3 times.
- Seen: the same piece with its red spot 4 times in 5, side by side, each 32 pixels.
- Fix: generator, small: the red spot in one piece out of three only, and a lower contrast of its color. With Java, small: 6 pieces, never the same
  one twice in a row.

### P17 The shadows do not follow the hour

- Where: the shadows are in the cells of `generate-life.py` and `generate-ride.py`, 1 to 3 pixels long at any hour.
- Fix: large (a layer of shadow for each sheet, longer at dawn to one side and in the evening to the other). Report only.

### P18 The haze takes the contrast of the player too

- Where: `AirVeil` and `AirMist`, over the whole world. Measure: the surfer on the sand against the sand, 4.2 to 1 under a clear sky, 3.1 to 1
  under the haze of a quick session (0.7). At a strength of 1 it is a pale ghost at the bottom of the picture.
- Fix: Java, small, with the choice of P07: draw the player after the veils of the land, or hold the haze of the land at 0.7. Report only.

## The interface

### P19 The degree sign is the ordinal sign

![The calendar, 2 times](../assets/degree-sign.png)

- Where: `format.degrees` of the 6 languages writes `º`, a small o over a line; the font has no `°`
  (`Strings` and `font_characters` of `generate-assets.py`).
- Seen: each temperature of the calendar, the equipment and the quick session reads as "16 with an underlined o".
- Fix: small. Draw `°` in the font, add it to the characters of `Strings`, and write it in the 6 files.

### P21 and P22 Icons at another pixel size than their panels

- P21. Where: `ui/icons-32.png`, `ui/boards.png`, `ui/gear.png`, `ui/clock.png` and `identity/title.png`.
  ![The gauges, 3 times](../assets/hud-pixels.png)
- Measure: the text, the frames and the bars are on 2 by 2 pixels; these icons are on single pixels, beside them, on every
  screen. In the water they are over a world of 2 by 2 pixels too. The icons are good and tell more at this size.
- Fix: for the 3 icons of the gauges only, `icons-16` drawn twice as large: Java, small. For all of them: large, and the
  icons would lose their details. Report only.
- P22. In the same picture, the thermometer and its drop are blue on the blue panel, and their outline is as dark as it. Fix: generator
  (`generate-ui.py`), small: a pale outline of 1 pixel, or the drop in the turquoise of the endurance.

## What is packaged and not used

### P20 Files no code loads, and a sheet with a tenth of it used

- `ride/surfer-ride.png`, `ride/surfer-ride-board.png`, `ride/surfer-ride-suit.png`, `ride/surfer-ride.json`; in `life/`,
  `wind-streaks`, `wind-caps`, `wind-spray` and `air-sand`, each `.png` and `.json`: 12 files, 170,878 bytes.
- Proof: the only paths given to a loader in `game/src/main/java` are `sprites/rider` (`RidePainter`), `sprites/wind-*`
  (`WindSheets`) and `sprites/wind-sand` (`AirSheets`). A search of each name in the sources of the game, desktop, Android and editor
  finds no other; only `generate-ride.py`, `generate-life.py`, `test_generate_ride.py` and `test_generate_life.py` have them.
- Fix: generator, small: stop to write them, with their provenance, but keep the functions `generate-assets.py` loads from
  `generate-ride.py`. `scripts/test_generate_life.py` has to follow and is **not** in the files of F2: add it.
- `tiles/beach.png`: about 300 of its 3,072 cells are the plain tiles the game draws; the rest are borders for a map of cells,
  that no map uses. 12.6 MB in memory; the design gives 63 ms to read it on the desktop, 3 s on the emulator. Fix: generator, medium: one frame
  for each border tile in place of 8 to 24. `TerrainTest` and the editor read the rules, so the tiles stay.
- Provenance: `sprites/rider*`, `sprites/board*` are drawn by functions of `generate-ride.py` and outlines of `generate-ui.py`, loaded by
  `generate-assets.py`; their entries name the last one only. Fix: small, in `provenance_of`.

## Sounds

The level is the loudest 50 ms of the file with the gain of the game and the master of 0.8, in dB, close to the player.

| Sound | Length | Level | Sound | Length | Level |
|---|---|---|---|---|---|
| wave-large | 4.5 s | -13 | board | 0.65 s | -18 |
| wave-medium | 3 s | -16 | dive | 1.2 s | -20 |
| wave-small | 2 s | -20 | tumble (loop) | 2.2 s | -17 |
| sea (loop) | 9.5 s | -30 at most | paddle-1, 2 | 0.5 s | -28 |
| rain (loop) | 5 s | -36 at most | tick-good, tick-miss | 0.2 s | -22, -19 |
| wind (loop) | 7.5 s | -35 at most | splash-small | 0.8 s | -32 |
| swash-1, 2 | 1.6 s | -28 | gull-1 to 3, gull-flight | 1.2 s, 1.5 s | -39, -34 |
| step-sand, step-wet | 0.2 s | -29, -24 | wade-1, 2 | 0.45 s | -25 |

### S01 A ride is the quietest part of a session

- Measure: 130 seconds mixed on a big day: paddling -27.9 dB, on the wave -31.2 and -29.8, in the tumble -20.8. On the wave only
  the sea plays, and a wave far away.
- Fix: a loop `ride.wav` of 3 to 4 seconds, water that hisses under the board, louder and higher with the speed; the foam ride with a lower one, or the
  tumble at 0.3. Generator (`generate-sounds.py`), small; Java, small (`SoundName`, `SoundRide`, with `SoundLoop`). The design says it is missing.

### S02 Every manoeuvre has the same sound, under its tick

- Where: `SoundRide.tellManoeuvre`: `tick-good` and `splash-small` for all of them, the splash of a dolphin, 10 dB under the tick. A fall
  has this splash too, then the tumble.
- Fix: generator, small: `carve.wav`, 0.6 second of white spray that rises then falls, at -22 dB, and `splash-big.wav` for a fall and the landing of an
  aerial. Java, small: the first for the turns, longer and lower for a cutback by the pitch.

### S03 The interface is silent

- Where: only the package `sound` uses the audio of the engine; no screen, button, purchase or refusal has a sound.
- Fix: generator, small: `ui-move`, `ui-choose`, `ui-refuse`, `ui-buy`, under 0.12 second, at -26 dB, made with the `pluck` of the ticks. Java,
  medium: the group `UI` of the engine, in `Screens` and `Play`.

### S04 Things seen or told without any sound

- The leash that snaps, the board that breaks, the board thrown away (`BAILING`), the end of the endurance. Now a tick at most.
- Fix: generator, small (`snap.wav`, a dry crack of 0.25 second; the board thrown with `board` at a lower pitch); Java, small, from the events of the equipment.

### S05 A storm sounds as a calm day

- Measure: with 28 knots, the strongest rain and a swell of 2.2 meters, the mix is at -23 to -32 dB by 5 seconds; at 5 knots with 1.1
  meters, -26 to -35. The wind and the rain at their most are 5 dB under the sea.
- Fix: Java, small: `SOUND_WIND` 0.32 to 0.55 and `SOUND_RAIN` 0.4 to 0.6. The design keeps both under the sea: a question of taste for the ear of the
  owner. Report only.

### S06 The tumble stops at once

- Where: `SoundSurfer.roll` calls `audio.stop`. Measure: from -23 to -29 dB in 5 ms in the rain and the wind, which cover a part of it; a calm day was not
  measured. The loop is also 2.2 seconds, heard 3 times in a tumble of 7.
- Fix: Java, small: fade it over 0.4 second as the sea does.

### S07 The three gulls are one gull

- Measure: their spectra agree by 0.98 to 0.995; so do the two swashes (0.997). At -39 dB a cry is under the sea by 9 dB, though much higher.
- Fix: generator, small: `gull-2` a fourth lower and shorter, `gull-3` a series of 5 short cries. `SOUND_CRIES` 0.3 to 0.45: Java, small.

## Sorted by what a player sees first

| Id | Finding | Kind | Size |
|---|---|---|---|
| P01 | The foam of a wave starts and ends on a vertical cut, lone squares | Java, generator | small |
| P06 | No shadow of the surfer on the sand, no contact with the water | generator, Java | medium |
| P04 | The water and the splash repeat every 32 pixels | generator | medium |
| P03 | The wind is one worm laid 60 times, the caps look like birds | generator, Java | small |
| P02 | The wake is made of squares | generator | small |
| P07 | Boards, suits and skin are one color at dawn and in the evening | Java, shader | medium |
| S01 | A ride has no sound of its own | generator, Java | small |
| P12 | Front view: the trail is a ladder, cut at its end | Java | small |
| P13 | Front view: dark wedges in a hollow face | generator | small |
| P19 | The degree sign is an ordinal sign | generator, texts | small |
| S03 | The interface is silent | generator, Java | medium |
| S02 | One sound for all the manoeuvres | generator, Java | small |
| P10 | 4 frames for the paddle, 2 to 4 for the water of the front view | generator | medium |
| P14 | Front view: vertical breaks in the flat water | Java | small |
| P16 | The seaweed line repeats one piece | generator | small |
| P08 | The stringers differ from the shop to the water | generator | small |
| P05 | The ring of the dive crosses a long board | generator | medium |
| P15 | Front view: a sky of two tones, clouds alike | generator | small |
| S04 | Leash, broken board, board thrown: no sound | generator, Java | small |
| S06 | The tumble stops at once | Java | small |
| P22 | The thermometer is blue on blue | generator | small |
| S07 | The gulls are alike | generator | small |
| P20 | 12 files never loaded, a tile sheet a tenth used | generator | small, medium |
| P18 | The haze takes the contrast of the player | Java | small |
| S05 | A storm is not louder than a calm day | Java | small |
| P21 | Icons on single pixels beside 2 by 2 frames | Java, generator | large |
| P09 | One board in the front view | generator, Java | large |
| P11 | The leash is never seen | generator | medium |
| P17 | The shadows do not follow the hour | all | large |

## Recommended for this run

- By the generators alone (F2): P02, P03 (the shapes), P04, P05, P06 (the shadows and the line of water), P08, P10, P13, P15, P16, P20 (the 12 files and the
  provenance), P22, S07, and the new sounds of S01 to S04.
- With Java or the texts (F1 or F3): P01, P03 (3 drawings), P06 (the ring of the feet), P07, P12, P14, P19, S01, S02, S03, S04, S06. The new
  sounds of F2 are loaded only once `SoundName` has them: without that change they would be packaged and not used.

## Report only

- P09, P11, P17, P21: large, or a choice of the design; questions for the owner.
- P18, S05: a balance the owner has to see and hear.
- P20, the border tiles: worth it only if the time of the start matters on a phone, not measured yet.
