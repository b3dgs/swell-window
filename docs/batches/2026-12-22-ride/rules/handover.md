# Hand-over of the ride rules

For the batches R2 (scene, from above) and R3 (view from the front). All the classes are in `com.b3dgs.swellwindow`,
without any display. The numbers are in `RideTuning`.

## First: make the waves peel

Nothing opens without it. In `SlotWaves`:

1. Keep one `RidePeel`, and call `peel.follow(field, conditions.wind())` at the end of `enter` and of `follow`, after
   `field.advance`. It writes the break times in the `Breaker` of the field, so `WavePainter`, the sounds and the ride
   show the same foam. It does nothing for a wave already done.
2. Replace `PaddleSession.of(...)` by `new RideFoam(field, conditions.wind())` for the broken waves the surfer passes.
   `PaddleSession` finds the break without the peel: its foam would take the surfer where none is drawn.

This changes the sea seen from the sand and the paddle-out: the shoulder and the channel side stay open longer. The
tests that count waves or passes on a day may need another day or count.

Cost for 9 waves, on the shared machine: 2 ms after each `WaveField.settle`, which takes 12 ms itself and can run each
second when the wind changes; nothing in the other steps.

## The calls, in order

Update the waves first in each step, then the surfer.

1. Waiting, for a surfer afloat: `Lineup.next(field, wind, x, y)`, or with a lowest height. The `LineupReading` gives the
   wave, its `peak()` (place, side, open or not), `along()` and `across()`, `moveX()` and `moveY()` to the right place,
   `getAlignment()`, `seconds()` before the crest comes, and `getStartIn(rider)`, the time left before the best moment to
   paddle.
2. Paddling for it: when `reading.isNear()` and the player moves toward the shore, create
   `new TakeOff(reading.wave(), new Rider(level, board, fatigue), x, y)`, and `update(step, new RideInput(moveX, moveY,
   act, paddle))` in each step in place of the update of `Surfer`. Its place is the one of the surfer. Show `getGauge()`
   and `getPace()`.
3. Its `getState()`: `RIDING` gives `getRide(moveX)`, the side asked or 0 for the open one. `BEHIND` and `ABANDONED` give
   the surfer back afloat at the same place. `FALLEN` gives `getFall()`.
4. Riding: `ride.update(step, input)` until `isOver()`.
5. The end: `getRecord()` for the log, and `getFall()` when the surfer is in the foam; else it is afloat at the place of
   the ride, or on its feet if the water is shallow.

Energy: spend `takeEnergy()` of the take-off and of the ride in each step. The one of a fall is not in it.

A fall: `RideFall.foam()` is the `PaddleWave` whose front is on the surfer. Start with it the tumble of a failed pass
(`SurferState.TUMBLING`, `PaddleResult`), which carries it to the shore. `RideFall.energy()` replaces the energy of the
result, do not spend both: it is half for a wave that closed out (`gentle()`). `PaddlePass` has no way in for a wave
already there: it needs one.

Keep the wave ridden from being met again: `foam().crossing()` is its number in `Surfer.met`; without a fall,
`getWave().getBreaker().getWave().played()`.

`Ride` does not keep the surfer within the ends of the beach: use `Surfer.limitAlong` on its place.

## What the views read

Both: `getWave().getBreaker()` (the wave drawn), `getSide()`, `getOffer()` with `getGauge()`, `getManoeuvre()` with
`getProgress()`, `getSpeed()` (over the ground, meters per second), `getTime()`, `isClosing()` for a warning.

- From above: `getX()`, `getY()` in meters, `getFacing()`. The face is drawn longer than true
  (`RideWave.getFaceLength()`), so a snap or a bottom turn shows. The place slides from the one of the take-off to the
  one on the face in the first 0.6 seconds.
- From the front: `getHeight()` (0 at the bottom, 1 at the lip, over 1 in the air), `getClimb()`, `getHeading()` (1 with the
  peel, negative back toward the foam), `getFoamDistance(most)` for the foam behind, `getFace()` for the height,
  the steepness, the hollow and the quality of the face, and `RideWave.getBreakIn(x)` at each place along the crest for
  the lip ahead: broken when it is not over 0. Seen from the shore, a ride to the left of the surfer goes to the right
  of the picture.

## To know

- The technical level of a new game is 0.1 and nothing raises it yet: no floater, tube nor aerial is offered before
  `MANOEUVRE_LEVELS` or the level changes.
- `RideRobot` (tests) shows a whole session in the order above. `RideSea` gives a sea that opens or closes for tests.
