# Orchestration runs

One file per orchestration run, written from [the run template](../templates/orchestration-run.md) and named after the run (`<date>-<topic>.md`). Check it before starting batches in parallel:

```sh
python3 -I scripts/dispatch-check.py docs/batches/<run>.md
```

Add a row when a run starts and update its state when each batch is merged. States: planned, running, review, merged, dropped.

| Run | Batch | Model | State | Pull request |
|---|---|---|---|---|
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F0 starter in place | Sonnet, low | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F1 identity | Sonnet, medium | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F2 design in its place | Sonnet, medium | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F3 asset pipeline | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F4 simulation base, calendar and tide | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F5 weather and swell | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F6 waves on the bank and sandbanks | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F7 forecast | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F8 first scene | Opus, high | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F9 proof | Haiku, low | merged | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q1 the surfer in eight directions | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q2 the sounds of the beach | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q3a the view | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q3b eight directions and the edge of the water in the scene | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q4 the sounds in the scene | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q5 proof | Haiku, low | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G1 the rules, headless | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G2 the paddle-out in the scene | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G2b the pace of the paddle-out | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G2c the first session of a new player | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G3 proof | Haiku, low | dropped | done by P1 of the log run, [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C1 the game in progress, headless | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C2 the images of the screens | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3a the screens, standalone | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3b the screens in the game | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3c the units and the height of the tide | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C4 proof | Haiku, low | dropped | done by P1 of the log run, [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-identity`](2026-12-22-identity.md) | I1 the images of the identity | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-identity`](2026-12-22-identity.md) | I2 the identity in the game | Opus, medium | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-shore`](2026-12-22-shore.md) | S1 the curved shore and the smooth depths | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-shore`](2026-12-22-shore.md) | S2 the first frame of the beach | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-ride`](2026-12-22-ride.md) | R1 the lineup, the take-off and the ride, headless | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-ride`](2026-12-22-ride.md) | R1b the images of the ride, from above | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-ride`](2026-12-22-ride.md) | R3a the images of the ride seen from the front | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-ride`](2026-12-22-ride.md) | R2 the lineup, the take-off and the ride in the scene | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-ride`](2026-12-22-ride.md) | R3 the ride seen from the front, a trial | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-life`](2026-12-22-life.md) | A1 the life of the beach, images and sounds | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-life`](2026-12-22-life.md) | A2 the life of the beach in the scene | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-life`](2026-12-22-life.md) | A3 the light of the hour and the wind on the sea | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-log`](2026-12-22-log.md) | L1 the session log and the save | Opus, high | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-22-log`](2026-12-22-log.md) | P1 proof | Haiku, low | merged | [#3](https://github.com/b3dgs/swell-window/pull/3) |
| [`2026-12-23-energy`](2026-12-23-energy.md) | E1 the two energies, the difficulty and the exit of the menu | Opus, high | merged | [#4](https://github.com/b3dgs/swell-window/pull/4) |
| [`2026-12-23-air`](2026-12-23-air.md) | W1 the sky of the slot and its ambiance | Opus, high | merged | [#5](https://github.com/b3dgs/swell-window/pull/5) |
| [`2026-12-23-packages`](2026-12-23-packages.md) | K1 the packages of the game | Opus, high | merged | [#10](https://github.com/b3dgs/swell-window/pull/10) |
| [`2026-12-23-manual`](2026-12-23-manual.md) | M1 the manual | Opus, high | merged | [#13](https://github.com/b3dgs/swell-window/pull/13) |
| [`2026-12-23-play`](2026-12-23-play.md) | N1 what goes wrong in a session | Opus, high | merged | [#16](https://github.com/b3dgs/swell-window/pull/16) |
| [`2026-12-23-play`](2026-12-23-play.md) | N2 the day that passes, the quick session and the shop | Opus, high | merged | [#16](https://github.com/b3dgs/swell-window/pull/16) |
| [`2026-12-24-gear`](2026-12-24-gear.md) | G1 the rules of the equipment | Opus, high | merged | [#18](https://github.com/b3dgs/swell-window/pull/18) |
| [`2026-12-24-gear`](2026-12-24-gear.md) | G2 the inventory, the preparation and the shop | Opus, high | merged | [#18](https://github.com/b3dgs/swell-window/pull/18) |
| [`2026-12-24-feel`](2026-12-24-feel.md) | W1 wider manoeuvres and the foam wave | Opus, high | merged | [#19](https://github.com/b3dgs/swell-window/pull/19) |
| [`2026-12-24-feel`](2026-12-24-feel.md) | W2 the board under the surfer, the copper light and smoother water | Opus, high | merged | [#19](https://github.com/b3dgs/swell-window/pull/19) |
| [`2026-12-24-feel`](2026-12-24-feel.md) | W3 the manual and the proof | Sonnet, medium | merged | [#19](https://github.com/b3dgs/swell-window/pull/19) |
| [`2026-12-24-review`](2026-12-24-review.md) | A1 the review of the code | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | A2 the review of the game played | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | A3 the review of the pictures and of the sounds | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F1 the fixes of the code | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F2 the fixes of the pictures and of the sounds | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F3a what the game tells, and the first session | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F3b the options and the aids | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F3c the progress of the surfer, repair and resale, the sounds and the last pictures | Opus, high | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-24-review`](2026-12-24-review.md) | F4 the manual and the proof | Sonnet, medium | merged | [#20](https://github.com/b3dgs/swell-window/pull/20) |
| [`2026-12-25-front-board`](2026-12-25-front-board.md) | B1 the board of the front view | Opus, high | merged | [#22](https://github.com/b3dgs/swell-window/pull/22) |
| [`2026-12-25-sea`](2026-12-25-sea.md) | N1 a wider sea, several marked peaks and the unbroken swell | Opus, high | merged | [#23](https://github.com/b3dgs/swell-window/pull/23) |
| [`2026-12-25-sea`](2026-12-25-sea.md) | N2 the breath and the cost of a manoeuvre | Opus, high | merged | [#23](https://github.com/b3dgs/swell-window/pull/23) |
| [`2026-12-25-sea`](2026-12-25-sea.md) | N3 the take-off seen from the front | Opus, high | merged | [#23](https://github.com/b3dgs/swell-window/pull/23) |
| [`2026-12-25-sea`](2026-12-25-sea.md) | N4 skills by field and their panel | Opus, high | merged | [#23](https://github.com/b3dgs/swell-window/pull/23) |
| [`2026-12-25-sea`](2026-12-25-sea.md) | N5 the manual | Sonnet, medium | merged | [#23](https://github.com/b3dgs/swell-window/pull/23) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C1 the clock, the way out by the dune and the sum-up of a session | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C2 a larger coast, the town spot and the quieter spots around it | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C3 the other surfers, the priority and the grudges | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C4 the photographer and the bathers | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C5 the manual | Sonnet, medium | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C6 proposals for the interface of a session, with a compass | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-coast`](2026-12-26-coast.md) | C7 the interface of a session as the owner chose it, with its compass | Opus, high | merged | [#24](https://github.com/b3dgs/swell-window/pull/24) |
| [`2026-12-26-far`](2026-12-26-far.md) | L1 the ride held by its pocket, slowed less, and sped up by pumping | Opus, high | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L2 the swell under the board, and what stands in the way | Opus, high | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L3 the pictures of the interface drawn pixel by pixel | Opus, high | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L4 the waves seen from farther with the wheel, and heard where they break | Opus, high | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L5 the lookout, the spot seen from the beach | Opus, high | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L6 the manual of the ride, the swell, the obstacles, the interface, the far view and the sounds | Sonnet, medium | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
| [`2026-12-26-far`](2026-12-26-far.md) | L7 the manual of the lookout | Sonnet, medium | merged | [#25](https://github.com/b3dgs/swell-window/pull/25) |
