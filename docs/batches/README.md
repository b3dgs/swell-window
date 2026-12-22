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
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q1 the surfer in eight directions | Opus, high | review | |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q2 the sounds of the beach | Opus, high | review | |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q3a the view | Opus, high | review | |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q3b eight directions and the edge of the water in the scene | Opus, high | review | |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q4 the sounds in the scene | Opus, high | review | |
| [`2026-12-22-polish`](2026-12-22-polish.md) | Q5 proof | Haiku, low | review | |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G1 the rules, headless | Opus, high | review | |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G2 the paddle-out in the scene | Opus, high | review | |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G2b the pace of the paddle-out | Opus, high | running | |
| [`2026-12-22-paddle-out`](2026-12-22-paddle-out.md) | G3 proof | Haiku, low | planned | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C1 the game in progress, headless | Opus, high | review | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C2 the images of the screens | Opus, high | review | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3a the screens, standalone | Opus, high | review | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3b the screens in the game | Opus, high | review | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C3c the units and the height of the tide | Opus, high | planned | |
| [`2026-12-22-calendar`](2026-12-22-calendar.md) | C4 proof | Haiku, low | planned | |
| [`2026-12-22-identity`](2026-12-22-identity.md) | I1 the images of the identity | Opus, high | review | |
| [`2026-12-22-identity`](2026-12-22-identity.md) | I2 the identity in the game | Opus, medium | running | |
| [`2026-12-22-shore`](2026-12-22-shore.md) | S1 the curved shore and the smooth depths | Opus, high | running | |
