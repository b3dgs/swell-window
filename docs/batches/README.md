# Orchestration runs

One file per orchestration run, written from [the run template](../templates/orchestration-run.md) and named after the run (`<date>-<topic>.md`). Check it before starting batches in parallel:

```sh
python3 -I scripts/dispatch-check.py docs/batches/<run>.md
```

Add a row when a run starts and update its state when each batch is merged. States: planned, running, review, merged, dropped.

| Run | Batch | Model | State | Pull request |
|---|---|---|---|---|
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F0 starter in place | Sonnet, low | review | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F1 identity | Sonnet, medium | running | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F2 design in its place | Sonnet, medium | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F3 asset pipeline | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F4 simulation base, calendar and tide | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F5 weather and swell | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F6 waves on the bank and sandbanks | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F7 forecast | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F8 first scene | Opus, high | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
| [`2026-12-22-foundation`](2026-12-22-foundation.md) | F9 proof | Haiku, low | planned | [#1](https://github.com/b3dgs/swell-window/pull/1) |
