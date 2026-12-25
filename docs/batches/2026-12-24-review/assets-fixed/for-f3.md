# What the Java has to do with the pictures and the sounds of F2

Batch F2 of [the review run](../../2026-12-24-review.md). Everything here is made and packaged, and the game runs without any
of these changes. The tests of the sizes and of the sums need [java-tests.patch](java-tests.patch).

## Sounds

The files are in `sounds/`, not loaded yet: `SoundName` needs a line for each. The gains are advised, with the master of
0.8. The level is the loudest 50 ms of the file with both, in dB, as in [the findings](../findings/assets.md). Nothing was heard.

| File | Length | Loop | Gain | Level | When |
|---|---|---|---|---|---|
| ride | 3.6 s | yes | 0.3 to 0.6 | -30 to -24 | on a wave, from slow to fast |
| carve | 0.62 s | no | 0.8 | -21 | each turn |
| splash-big | 1.2 s | no | 0.7 | -17 | a fall, an aerial that lands |
| leash-snap | 0.26 s | no | 0.8 | -18 | `GearEvent.LEASH_SNAPPED` |
| board-break | 0.55 s | no | 0.8 | -16 | `GearEvent.BOARD_BROKEN` |
| board-thrown | 0.7 s | no | 0.6 | -20 | the start of `SurferState.BAILING` |
| ui-move | 0.06 s | no | 0.8 | -27 | another line or button |
| ui-choose | 0.11 s | no | 0.8 | -25 | a choice |
| ui-refuse | 0.12 s | no | 0.8 | -25 | a refusal, too little money |
| ui-buy | 0.12 s | no | 0.8 | -26 | a purchase |

- S01: a `SoundLoop` on `ride` in `SoundRide`, its gain and its pitch from the speed (0.85 to 1.2), the pitch 0.7 on the
  foam. In the session on a big day the riding goes from -27.9 dB to -24.5 dB at a gain of 0.6, as loud as the tumble.
- S02: `carve` in place of `splash-small` in `tellManoeuvre`, at a pitch of 0.85 for a cutback; `splash-big` in `update`, where a
  ride ends in a tumble.
- S03: the group `UI` of the engine, in `Screens` and `Play`.
- S04: the end of the endurance has no sound of its own: `tick-miss` serves.
- S07: with three voices that differ, `LifeTuning.SOUND_CRIES` may go from 0.3 to 0.45.

Measured on the files, before and after: the length, the peak, the RMS (dB under full scale), the middle of the spectrum.

| File | Before | After |
|---|---|---|
| gull-2 | 1.15 s, -15.6, -30.6, 2971 Hz | 0.72 s, -16.7, -30.3, 1335 Hz |
| gull-3 | 1.28 s, -13.6, -30.2, 2591 Hz | 0.93 s, -12.7, -31.1, 3831 Hz |
| swash-2 | 1.70 s, -13.9, -31.3, 2202 Hz | 1.75 s, -13.2, -30.6, 1788 Hz |
| ride (new) | | 3.60 s, -7.4, -20.7, 1461 Hz |

The spectra of the gulls agreed by 0.98 to 0.995, now by less than 0.97; those of the two swashes by 0.997, now 0.986. The loop
of `ride` joins with a step of 1.2 times its usual one (1.0 for `tumble`); the other new files start and end on silence.

## Pictures

- P03: `sprites/wind-streaks.json` has three drawings of the short and of the long streak: `streak-2` and `streak-3` (the ones used
  now), `streak-4` and `streak-5`, `streak-6` and `streak-7`. In `WindSheets`: 7 sizes to find in place of 3, and for a size over 0
  the piece `size + 2 * drawing`, the drawing from 0 to 2 at random, the same for the life of a piece. The sizes of `getSize`
  stay 3.
- P06: the ring on the feet of a surfer who walks in water. Its shadow is in the cells of `walk`, so it shows on thin water too.
- P08: the stringer of fiber glass is cream in the water and tan in the shop. In `BoardPalette.of`, the case of the fiber glass:
  map `STRINGER` to `0xFFC4A674`. The key does not change.
- P10: nothing to do, the times come from the definitions. The stroke has 8 frames of 0.15 second, as long as before, so
  `SOUND_STROKE_SECONDS` is right.
- P15: `FrontBack.renderMist` fills the frame with `SKY_HIGH`, now a little bluer. For the fog of before, use the color
  `0xFFBCDFE0` or the first band of `SKY_LOW`. Seen in a capture: the fog is bluer, and still a fog.
- P16: `life/weed.json` has `wrack-1` to `wrack-6`. In `LifeSand`, `SHAPES` from 3 to 6, and never the same shape twice in a row.
