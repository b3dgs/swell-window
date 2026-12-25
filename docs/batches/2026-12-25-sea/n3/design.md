# N3: the take-off seen from the front, for the design

What `docs/game.md` must say of it, to put in the part on the ride seen from the front (REQ-15). Asked by the owner on
2026-12-25: "increase the front view detail: include take off animation once succeeded and continue surfing as already
done". The values are `PROPOSED`.

## What is shown

When a take-off succeeds and the view from the front is chosen, the picture shows the take-off, then the ride goes on
as before. It is the same on the face of a wave, in the foam and on a swell that does not break, to both sides, on the
board taken and in the color of the wetsuit. It lasts 1.25 seconds (`FrontTuning.POPUP_SECONDS`, 0.5 before), in 25
frames of 0.05 second, 3 steps of the game each (4 frames of 0.12 second before).

| Time in the ride | Frames | What the surfer does |
| --- | --- | --- |
| 0 to 0.6 s | 0 to 11 | It lies on the board and paddles, an arm then the other, 0.5 s for a turn of both; its feet beat |
| 0.6 to 0.75 s | 12 to 14 | Its hands go flat on the deck, beside the chest |
| 0.75 to 0.85 s | 15 and 16 | Its arms push the chest up |
| 0.85 to 1.05 s | 17 to 20 | Its hips go up, its feet come under it, the front one between the hands |
| 1.05 to 1.25 s | 21 to 24 | It is low on its feet, its arms open, then it stands as in trim |

- The mist of the change of view covers the first 0.15 s and clears until 0.3 s. The arm on the side of the camera
  makes its whole stroke from 0.25 to 0.5 s, so at least one stroke is seen whole.
- The hands open the water beside the board. The nose goes down the wave as the board takes speed, then comes back
  level. The tail throws a spray from 0.9 s to the end, the highest at 1.05 s.
- The rules do not know it: the ride runs from its first step, as before. The player steers under the take-off, and a
  manoeuvre or the end of the ride cuts it. The first manoeuvre is offered after 1 s at the earliest.
- The frame shown is the one of the time of the ride, so a view started in the middle of a take-off shows its middle.
- In the foam and on a swell, the surfer keeps its side until it stands, then turns to the side asked.
- The surfer is always a regular one, its left foot in front, as in all the frames: there is no goofy surfer in the
  game. Going right it shows its chest once up, going left its back.

## The pictures

`generate-ride.py` draws the frames between eight key poses (`RISE`) and the way of a hand in a stroke (`STROKE_WAY`),
for the surfer, its wetsuit and the nine boards. `front-surfer.png` has 17 columns and 6 rows (15 and 4 before), each
`front-board-<shape>.png` 14 columns and 9 rows (6 before).

- [Shortboard on a face](take-off-shortboard.png)
- [Longboard on a face](take-off-longboard.png)
- [Funboard in the foam, to the right](take-off-foam.png)
- [Longboard on a swell](take-off-swell.png)
- [A whole frame, at 0.67 s](take-off-frame.png)

## To confirm by the owner

- The 1.25 s: longer shows more strokes, but the ride is steered under it.
