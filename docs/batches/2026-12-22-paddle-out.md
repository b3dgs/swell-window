# Run: the paddle-out

Mode: parallel (max 2)
Branch: claude/dazzling-knuth-cz6ewi

State: running (G2c, the first session of a new player); the other batches are done and in review in pull request 3, and its proof was done by the batch P1 of the log run. Asked by the owner on 2026-12-22: "Paddle-out". Design: REQ-13 (paddling out through the impact zone), REQ-16 (timed actions and paddling) and REQ-17 (energy) of `docs/game.md`.

Orchestrator: when every batch passes its checks, merge their commits on claude/dazzling-knuth-cz6ewi, run `python3 -I scripts/check-sonar.py` and fix what it reports, then push it to the open pull request. Send the owner pictures as each batch lands. Merge only on the owner's word.

Subagent header: You are a subagent of this run. You work unattended in your own worktree on claude/dazzling-knuth-cz6ewi. AGENTS.md is binding. Read only the files you need, edit only "Files you may edit", run the stated checks and the build of the changed modules (mvn -B -q verify), send long output to a file, commit in English with the trailers given; subagents never push, the orchestrator does. Report in at most 30 lines: per item done, partial or gap, commands with results, commit hash. Statuses of the design are the owner's: a number is a value of `Tuning`, `PROPOSED`; a missing decision, value or engine capability stops the item and goes in the report.

## What is built, and what is proposed

- `VALIDATED` in the design and built as written: each broken wave has to be passed, by a duck dive (a timed action) or, when the wave is too strong, by throwing the board away (always passes; costs time, ground and energy); a failed pass pushes the surfer back; a gauge shows the best moment, a press inside the window succeeds, the better the more centered, the speed of the gauge and the width of the window depend on the difficulty; fast paddling is played by rapid repeated presses; the session ends when the energy of the surfer runs out.
- `PROPOSED` by the design and built behind `Tuning`: three actions in all (move, act, paddle); the difficulty from the size and power of the wave and from fatigue (the board, the gear and the technical level come with the equipment and the character); the energy spent by paddling, more when sprinting and against a current, by passing waves and by wipe-outs, coming back slowly while waiting.
- Added by this run, `PROPOSED`: which wave is "too strong" for a duck dive; one press of `act` both dives and, on a wave too strong, throws the board; the keys and buttons of `act` and `paddle`; an exhausted surfer cannot dive nor sprint and must rest on the sand, until the calendar gives the session an end.

## G1: the rules, headless
Model: Opus. Effort: high (new game rules that meet the waves of the simulation). Depends on: nothing.
Files you may edit: `game/src/main/java/com/b3dgs/swellwindow/Surfer.java`, `game/src/main/java/com/b3dgs/swellwindow/SurferState.java`, `game/src/main/java/com/b3dgs/swellwindow/SurferWater.java`, `game/src/main/java/com/b3dgs/swellwindow/SurferSea.java`, `game/src/main/java/com/b3dgs/swellwindow/Paddle*.java`, `game/src/main/java/com/b3dgs/swellwindow/Timed*.java`, `game/src/main/java/com/b3dgs/swellwindow/Energy*.java`, `game/src/main/java/com/b3dgs/swellwindow/Tuning.java`, `game/src/test/java/com/b3dgs/swellwindow/Surfer*Test.java`, `game/src/test/java/com/b3dgs/swellwindow/Paddle*Test.java`, `game/src/test/java/com/b3dgs/swellwindow/Timed*Test.java`, `game/src/test/java/com/b3dgs/swellwindow/Energy*Test.java`.

- The timed action on a controllable clock; the broken waves reaching the surfer, from the waves of the session and the beach; the duck dive, the thrown board and the failed pass; the sprint from the press rate; the energy.

Owns across systems: the wave of the simulation meeting the surfer (the same break line and foam end as the drawing).

Acceptance: `mvn -B -q -pl game -am verify`. Tests: the gauge on a controllable clock; the paddling speed from the press rate; a recorded input sequence replays to the same result (the three checks of REQ-16); a dive in the window passes, outside it or without a press the surfer is pushed back; a wave too strong is passed only by throwing the board; the energy by cause, its return at rest, exhaustion.

## G2: the paddle-out in the scene
Model: Opus. Effort: high (input, interface and scene together, on both launchers). Depends on: G1.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`, `game/src/main/resources/**`, `game/src/assets/generate-ui.py`, `scripts/test_generate_ui.py`, `editor/src/**`, `desktop/src/**`, `android/src/**`, `docs/game.md`, `docs/batches/2026-12-22-paddle-out/**`.

- The actions `act` and `paddle` on keys, gamepad and touch; the gauge and the energy on the interface layer, with the first texts of the game in its six languages; the dive, the tumble and the swim beside the board drawn and heard; the playtest of a paddle-out.

Owns across systems: the foam front drawn where the rule pushes the surfer; the sound and the pose of each pass.

Acceptance: `mvn -B -q clean verify`; the screen test; the playtests; Android `assembleDebug lintDebug` and `check-android.py` on the emulator; captures and an animation of a paddle-out with a passed wave and a failed one.

## G2b: the pace of the paddle-out
Model: Opus. Effort: high (a balance of speeds measured over many simulated days). Depends on: G2.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`, `game/src/main/resources/com/b3dgs/swellwindow/playtests/**`, `game/src/assets/generate-assets.py`, `scripts/test_generate_assets.py`, `game/src/main/resources/com/b3dgs/swellwindow/sprites/**`, `docs/game.md`, `docs/batches/2026-12-22-paddle-out/**`.

- The surfer paddles about five times faster than a broken wave travels, so a straight paddle-out meets one wave or none and a tumble costs time more than ground. Measure, over many days and sizes, how long the way out takes and how many waves it meets for a range of paddle speeds, then set the speeds so that the waves matter, `PROPOSED`.
- With it: the board's paddle factor and the suit's cost reach the rules, as the equipment screen says; the first day of a new game and the default slot are chosen by measure; the time an exhausted surfer has to come back follows the new speed.

Owns across systems: the time to the lineup and the waves met on the way, by size of day.

Acceptance: `mvn -B -q clean verify`; the playtests; a table of the measures before and after.

## G2c: the first session of a new player
Model: Opus. Effort: high (a balance measured over simulated beginners, and the tests pinned to the first day). Depends on: G2b.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`, `game/src/main/resources/com/b3dgs/swellwindow/playtests/**`, `docs/game.md`, `docs/batches/2026-12-22-paddle-out/**`.

- Driven by hand on the first day of a new game, a player who misses the first two waves is out of energy in a minute, and the day has one session. Choose by measure a first day, a slot offered first and, if needed, a cost of the tumble on small and medium waves, so that a beginner gets beyond the break and has energy left to try a wave, `PROPOSED`.

Owns across systems: the first day of a new game, and what a missed wave costs.

Acceptance: `mvn -B -q clean verify`; the playtests; a table of beginners before and after.

## G3: proof
Model: Haiku. Effort: low (running checks and a sweep of stale mentions). Depends on: G2b.
Files you may edit: `README.md`, `docs/batches/README.md`.

- `README.md` names the controls; `docs/batches/README.md` the states of this run. Run every check of the final pass and report each command with its last line.

Owns across systems: none.

Acceptance: `mvn -B verify`, `check-docs.py`, `check-assets.py --require-editor`, both generator checks, each `scripts/test_*.py` end OK.
