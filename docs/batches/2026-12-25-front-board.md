# Run: the board of the front view is the board taken

Mode: sequential
Branch: claude/dazzling-knuth-cz6ewi

State: merged with pull request 22 on 2026-12-25. Asked by the owner on 2026-12-25: "fix face view surfing board consistency (it is not the same board as in top view)". It answers the finding P09 of [the review](2026-12-24-review/findings/assets.md), left there as a question.

Orchestrator: merge each commit on claude/dazzling-knuth-cz6ewi, run the checks again, read what SonarCloud reports and fix it, send the owner pictures. One heavy command at a time on this machine, Gradle without its daemon, the emulator never during a build. Merge a pull request only on the owner's word.

Subagent header: You are a subagent of this run. You work unattended in your own worktree on claude/dazzling-knuth-cz6ewi. AGENTS.md is binding. Read only the files you need, edit only "Files you may edit", run the stated checks and the build of the changed modules (mvn -B -q verify), send long output to a file, commit as you go in English with the trailers given; subagents never push, the orchestrator does. A missing decision, value or engine capability stops that item and goes in the report: never work around the engine. Report in at most 40 lines: done, partial or gap for each item, commands with results, commit hash.

## What is built, and what is proposed

- Decided by the owner on 2026-12-25: in the front view the surfer rides the board taken to the session, the one seen from above.
- `PROPOSED`, behind the tuning classes: the length drawn of each board in the front view and how its bands, wood and stringer are drawn there.

## B1: the board of the front view
Model: Opus. Effort: high (the pictures of the front view drawn again by their generator, the board laid by code apart from the surfer, in every stance). Depends on: nothing.
Files you may edit: `game/src/main/java/**`, `game/src/test/java/**`, `game/src/main/resources/**`, `game/src/assets/**`, `scripts/test_generate_ui.py`, `editor/src/**`, `docs/game.md`, `website/src/**`, `docs/batches/2026-12-25-front-board/**`.

- In the front view the board has the shape, the length, the colour, the material (bands, wood, stringer) and the fins of the board taken, as the view from above shows it, in every stance of the ride and on the foam wave.
- The surfer keeps its suit, skin and hair; the dawn and dusk tint applies to the board as from above.
- The manual's pictures of the front view are taken again, and the design says what the front view draws.

Owns across systems: the front view of the surfer and its board, their pictures and generator.

Acceptance: `mvn -B -q clean verify`; the screen test at 1280x720; `-DskipTests package`, `check-assets.py --require-editor` and the playtests; every `scripts/test_*.py` and generator `--check`; `check-docs.py`, `check-website.py`; Android `assembleDebug lintDebug`; captures of three boards (short, funboard, long, of different colours and materials) from above and from the front in `docs/batches/2026-12-25-front-board/`.
