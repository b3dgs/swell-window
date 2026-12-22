# Composing the ride seen from the front

For the batch R3. The pieces are the files `ride/front-*`, written by `game/src/assets/generate-ride.py`; its docstring
gives their cells. The class `View` of that script composes a still view from them: it is the reference of every number
below, and `python3 -I game/src/assets/generate-ride.py --preview-front <folder>` writes the pictures of this folder.

## The frame

640 by 360 pixels, drawn twice as large. The camera is low, on the side of the shore, and follows the surfer. The
horizon is on row 214, the trough on row 298, and both stay. The surfer stays near column 340. What moves is the wave:
its foam comes closer or goes away, and its water slides under the board.

- Along the wave: 32 pixels a meter, the size of the surfer.
- Up the wave: the wall is `40 + 64 * height` pixels, at most 232, so taller than true, as from above.

| Wave | Wall | Lip on row | Surfer and board against it |
| --- | --- | --- | --- |
| 0.8 m | 91 | 207 | a half |
| 1.5 m | 136 | 162 | a third |
| 2 m | 168 | 130 | a quarter |
| 3 m and more | 232 | 66 | a fifth |

The HUD covers the top corners: a wave of 3 m passes under it.

## The shape of the wave

At a column, `ahead` is its distance to the edge of the foam, in pixels, positive on the open side.

- The wall keeps `1 - 0.62 * smooth((ahead - 50) / 430)` of its height ahead, and `1 - 0.36 * smooth(-ahead / 210)`
  behind. This slope is what tells the lip from a horizon: never draw it level.
- `RideWave.getBreakIn(x)` can replace the distance: 0 seconds is `ahead = 0`, `RIDE_SHOULDER_SECONDS` the far end. A
  section that closes then stays high by itself.
- Smooth these heights over time, and keep the wall of the wave steady in a ride: a wall that changes height each frame
  shakes.

## The layers, back to front

`_side` is the way the surfer goes on the screen: `right` for `PeelSide.LEFT`, `left` for `PeelSide.RIGHT`. The numbers
are for `right`. For `left`, place everything at `640 - x - width` and read the columns of the cells from their right.

| Layer | Piece | Place | Slides with the surfer |
| --- | --- | --- | --- |
| Sky | `front-water` `sky-high`, then `sky-low` | `sky-low` ends on row 214 | no |
| Clouds | `cloud-1` to `cloud-4` | anywhere over row 160 | a hundredth, or the wind |
| Far sea | `sea` | row 214 | a twentieth |
| Wall | `front-face` `soft`, `steep` or `hollow` | from the lip down to the trough | all |
| Shade of the foot | `shade`, its lower 55 % of the wall, at most 64 rows | ends on the trough | all |
| Flat water | `trough`, then `flat` 64 rows lower | from the trough | all |
| Inside of a tube | `front-tube-W` `back` | the row 16 on the lip | no, it stays with the foam |
| Lip | `front-lip` | the row 16 on the lip | see below |
| Trail | `front-spray` `trail` | the row 48 where the board passed | all |
| Foam | `front-foam` | see below | all |
| Ball of foam | `ball` | 66 pixels behind the board, in a tube | no |
| Spray | `spray` | its foot on the tail of the board | all, from its start |
| Surfer | `front-surfer` | the pivot on the wall | no |
| Curtain of a tube | `front-tube-W` `curtain` | the row 16 on the lip | no, it stays with the foam |

Lay the pieces that follow the lip or the trough by columns of 2 pixels, and draw at once the neighbors at the same
height, as `WavePainter` does. The first column read is `(x + scroll) mod width`, with `scroll` the way of the surfer
along the wave in pixels. The lines of the wall lean, so sliding it also draws the water up. A little more slide, 20 to
40 pixels a second, keeps the water rising when the surfer goes back toward the foam.

The lip starts 6 pixels ahead of the edge of the foam. First comes `soft` or `throw`, for 32 pixels on a steep wave, 64
on a soft one and 128 on a hollow one; then the piece `-end`, 128 pixels; then `crest`, that slides with the wall. The
two first ones stay with the foam. `soft` goes on a soft or steep wall, `throw` on a hollow one.

The foam, from its edge back:

1. Rows of 4 pixels, the row read being `(row - 298) mod 128`: `edge_side` with its column 64 on the edge, then `body`
   behind it. The edge at a height `h`, 0 at the trough and 1 at the lip, is ahead by `34 h² + 16 max(0, 1 - 5 h) - 6`
   pixels, and on a soft wave by `26 - 90 (1 - h)^1.4`: the foam spills from the lip.
2. `top` by columns, its row 60 on the lip, over the broken part.
3. `ball` at the corner of the edge and the trough, then `foot` by columns, its row 64 on the trough.

A section that closes ahead: the same foam again from the other end of the frame, with the edge of the other side.

## The surfer

Its column stays; the edge of the foam is at `column - 32 * getFoamDistance(most)`, so let `most` be 14 meters. In the
pocket, 1 to 3 meters ahead, the edge is 30 to 100 pixels behind the pivot. The board is 62 pixels long: under 1 meter
its tail is in the foam, which is right for a surfer about to be caught.

The row of the pivot goes from 9 over the trough (`getHeight()` 0) to 3 under the lip (1). In the air add 90 pixels a
unit over 1. An aerial goes to 1.6: when the head would leave the frame, over a wall of 200 and more, move the whole view
down by up to 30 pixels; 66 rows of `flat` are under the frame for that.

| State or manoeuvre | Animation |
| --- | --- |
| The first 0.5 second after the take-off | `popup` |
| No manoeuvre, `getClimb()` near 0 | `trim` |
| Going down | `pump` |
| Going up | `climb` |
| `BOTTOM_TURN` | `bottom-turn`, over `getProgress()` |
| `CUTBACK` | `cutback`, over `getProgress()`; its second frame goes back to the foam |
| `CARVE`, `SNAP` | `top-turn`, over `getProgress()`, with `spray`; higher on the wall for the snap |
| `FLOATER` | `floater`, on the lip, over the foam |
| `TUBE` | `tube`, between the two layers of `front-tube-W` |
| `AERIAL` | `air`, over `getProgress()`, with `spray` at its start |
| A fall | `fall`, then the view from above with `tumble` |

Pick the frame of a manoeuvre from `getProgress()` and not from the durations of the sheet: the rules own the time. Keep
an animation at least 0.15 second, or `trim`, `pump` and `climb` flicker.

A tube needs a wall of 104, 136, 168, 200 or 232 pixels: round the height of a hollow wave to a half meter for the whole
ride. The edge of the foam is on the column `W // 8 * 3` of its cells; the wall loses 5 % of its height at the foam and
slopes 70 pixels later. In it draw the wall of foam up to `edge - 0.1 W - 14`, straight. Open the tube behind the surfer:
bring both layers from the foam to it in 0.3 second rather than showing them at once.

The trail keeps the heights of the last 1.2 second, a column each; when two neighbors are more than 3 rows apart, repeat
the piece between them. Its four frames are its ages.

## What the view cannot show yet

- The size of the wave in one glance, as only the wall and the surfer tell it: nobody else is in the water.
- The wind on the face (`quality()`): there is no piece for bumps, nor for the spray an offshore wind takes off the lip.
- The place on the beach, the other waves, and what comes behind: the sea behind the wave is the same everywhere.
- The surfer waiting, paddling and the first second of the take-off: the view starts with `popup`.
- Turning halfway: the figure goes to the right or to the left, with no frame between them outside `cutback`.
- Other boards and suits, a surfer with the right foot forward, and the hour of the day but by a tint.
- The opening and the end of a tube, that have no frames of their own.
