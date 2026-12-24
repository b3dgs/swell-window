# What the design says of the board, the light and the water

Written by the batch W2 of [the feel run](../../2026-12-24-feel.md), to fold into [the design](../../../game.md). Every
number is `PROPOSED`; what the owner asked on 2026-12-24 is `VALIDATED`.

## REQ-11, and "First scene check", the drawing of the player

- The board and the surfer are two drawings (`VALIDATED`, owner, 2026-12-24). From above, the board shows its shape, its
  length, its color and its material, on the water, on a wave and in the white water. On the sand it is on its edge
  against the hip, so only its length, its color and its material show.
- The surfer who lies has its toes at the tail of its board, whatever its length (`VALIDATED`, owner, 2026-12-24): a longer
  board goes farther ahead of it. So it is on its feet, nearer to the tail of a longboard. Sitting, it holds a long board
  nearer to its middle.
- All the boards are at one scale, 16 pixels for a meter, the one of the body that lies. Their lengths are those of the
  shop, in [BoardTuning](../../../../game/src/main/java/com/b3dgs/swellwindow/surfer/view/BoardTuning.java), which the
  generator of the pictures reads. Their width is larger than true, as the body is.

| Board | Length | Pixels of the picture | Pixels of the screen, in the water |
|---|---|---|---|
| Fish | 1.68 m | 27 | 54 |
| Shortboard | 1.83 m | 29 | 58 |
| Hybrid | 1.91 m | 31 | 62 |
| Retro | 2.01 m | 32 | 64 |
| Egg | 2.08 m | 33 | 66 |
| Funboard | 2.29 m | 37 | 74 |
| Soft top | 2.44 m | 39 | 78 |
| Gun | 2.54 m | 41 | 82 |
| Longboard | 2.79 m | 45 | 90 |

- Materials: fiber glass is painted whole, with a cream stringer; plastic is painted and dotted, without a stringer; wood
  and carbon fiber show, between edges and bands in the color of the board. The bands are those of the shop, a pattern for
  each shape. The board before had one length, 31 pixels, for all.
- [BoardSprite](../../../../game/src/main/java/com/b3dgs/swellwindow/surfer/view/BoardSprite.java) loads the sheet of the
  shape taken only, and gives it its colors once
  ([BoardPalette](../../../../game/src/main/java/com/b3dgs/swellwindow/surfer/view/BoardPalette.java)). It is drawn under
  the surfer, but in the tumble and in the splash of a fall, where what shows of it goes over.
- The ride seen from the front does not change: its board has one length.

## "First scene check", the light of the hour

Replaces "Light" in the list of the light and of the wind:

- The dawn and the evening are far from the day, and from each other (`VALIDATED`, owner, 2026-12-24), from the first second
  of their slot. The dawn starts with rose sand under a pale lilac sea; an hour later the sand is copper and the sea rose;
  at its end the light is gold, and only goes to the one of the day between the slots. The evening starts deep gold and
  copper, sea and sand, then burnt orange, then red copper; it ends violet, with the last orange on the foam. The deep
  water goes from indigo at dawn to violet in the evening. The morning and the afternoon are the colors as drawn, untouched.
- Rain, fog and hazes lie over that light, colored by half, as before: each sky keeps the three hours apart.

| Light | Hour | Strength before | Strength | Shallow water before | Shallow water | Sand before | Sand |
|---|---|---|---|---|---|---|---|
| Dawn | 6:00 | 0.86 | 0.94 | 7C86A6 | 9A88AE | B47668 | D07C74 |
| Sunrise | 7:00 | 0.78 | 0.92 | 86A0BE | BE8AA6 | C0845C | D8844E |
| Early | 8:00 | 0.23 | 0.66 | 86A0BE | 88A0D0 | C0845C | D8985A |
| Gold | 17:30 | 0.62 | 0.92 | 74A0B8 | C87470 | C48650 | C46A2A |
| Low sun | 18:00 | 0.74 | 0.94 | A088B0 | BE6664 | C07844 | BA5422 |
| Copper | 18:30 | 0.84 | 0.96 | D0746C | B04C5C | BA6638 | A84022 |
| Dusk | 19:30 | 0.92 | 0.98 | 98547A | 7C3C6C | 9A483A | 763034 |

The colors are those of the middle of each ramp; the dark and the bright ones are in
[LightTuning](../../../../game/src/main/java/com/b3dgs/swellwindow/light/LightTuning.java).

## "First scene check", the water and the wind

- The ripples of the two waters go on in 32 frames of 0.1 second in place of 8 of 0.4, for the same 3.2 seconds: each
  one drifts down by a part of a pixel in a frame, and comes and goes little by little. The clock of the tiles has 96 steps
  of 0.1 second. The splash, whose foam does not change, keeps its 8 drawings of 1.2 seconds; so do the edge of the water
  and the foam of the waves (`VALIDATED`, owner, 2026-12-24: "foam is great").
- The painted limits follow: 32 frames for the passage to the deep water. The first drawing of a part of the beach, with
  one frame, stays until the part is painted whole, for 0.4 second at most.
- A piece of the wind lives as long as before, in more frames: the streaks 12 in place of 3, the white caps 14 in place of
  4, the spray 10 in place of 4, the wisps of sand 12 in place of 3. They are in `sprites/wind-*.png`. The shader of the
  streaks opens and breaks them without a jump too.

## Assets

- `sprites/surfer.png` is the surfer without its board, `sprites/rider.png` the same on a wave, each with the layer `-suit`.
  `sprites/board-<shape>.png` has a board in all its poses, `sprites/board.json` the cell for each frame of the surfer.
  `surfer-board.png` and `surfer-swim.png` are gone. The poses of the ride stay in `generate-ride.py`, which
  `generate-assets.py` loads, as it loads the outlines of the boards from `generate-ui.py`.
- The images of `tiles/` and `sprites/` have a palette, a byte a pixel in the file: smaller, and twice as fast to read.
- The border tiles of the water keep the frames they had; no map of the game uses them.
