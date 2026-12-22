# Brief: Swell Window, foundation run

To paste in Claude Code, opened on the repository `swell-window`: a fresh copy of the LionEngine game starter of b3dgs, with
`swell-window-game-design.md` committed at its root.

---

This repository is a fresh copy of the LionEngine game starter. Turn it into the game **Swell Window**, a 2D
top-down surf simulation for desktop and Android. The design is in `swell-window-game-design.md` at the root: read
it first, by section.

## What I want from this run

1. **Identity.** Run
   `python3 -I scripts/rename-project.py swell-window com.b3dgs.swellwindow "Swell Window" --repository b3dgs/swell-window`
   and leave the build and every check of the README passing.
2. **Design in its place.** Merge `swell-window-game-design.md` into `docs/game.md`: its sections replace
   "REQ-01 Initial scene" and "Starting a new game"; keep "Update rate", "First scene check", "Strings", "Assets"
   and "Editor"; merge the two "TO BE DEFINED" lists; keep every status word as written. Then delete the root
   copy.
3. **Asset pipeline** (REQ-20). A deterministic generator under `game/src/assets/` (Python 3 with Pillow, fixed
   seeds, no generative model), in the manner of the engine showcases. First outputs: the bitmap font for the
   characters of `Strings.FONT_CHARACTERS`, a beach tileset on a 16 by 16 grid (dry sand, wet sand, shallow
   water, deep water, foam) and a placeholder surfer. A provenance entry for each, and a check that a second run
   gives identical files.
4. **Simulation core, headless** (REQ-05 to REQ-10). Plain Java in `game`, no rendering, randomness from the
   seeded source of the engine: calendar, weather and swell generator, tide, waves on the bank, sandbanks,
   forecast. Each requirement has its "Check" line: write those tests. Keep every `PROPOSED` number in one place
   I can tune.
5. **First scene.** Replace the black screen with the top-down beach of the current day: sand at the bottom, sea
   above, swell lines coming in, foam where they break, the waterline at the tide level. No input beyond
   quitting. Update `first-scene-check.json`, and its two readers if its fields cannot express the new scene.

Stop there. No menu, no character and no session gameplay in this run.

## What must not change

- The build, the workflows, the checks and the engine contract of `AGENTS.md`. If the plan needs an engine newer
  than the pinned revision, propose the pin change as its own batch.
- The six languages of the strings, the provenance of every asset, the headless test of every game rule.
- The statuses of the design. A `PROPOSED` item may be implemented behind tunable values, never recorded as
  decided. A `TO BE DEFINED` item is a question to me, not a choice to make.
- A capability the engine lacks is an engine change request, not a workaround.

## What a good result looks like

- `mvn clean verify`, `python3 -I scripts/check-docs.py` and `python3 -I scripts/check-assets.py` pass; the
  Android build compiles.
- Two generations of a year from one seed are equal. Over a simulated year the forecast error grows with the lead
  time, and the tide forecast has none.
- A storm sequence straightens the bars; a calm sequence welds them to the beach.
- The desktop JAR shows the beach with moving swell lines; the pull request holds a screen capture.

## How to proceed

- Plan before any change. Use the `project-orchestration` skill: write `docs/batches/<date>-foundation.md` from
  the run template, one batch per item above unless a better split appears, models routed as in
  `docs/agent-workflow.md`, one branch and one pull request.
- Your first answer is the plan only: the batches, the owner decisions you rely on, the proposals you add, and
  your questions, asked together. Wait for my go before implementing.
- I expect questions at least on: world scale and zoom (REQ-02), the 16 or 32 pixel grid, and the number of
  sessions a day (REQ-05).
- Show me the first scene before anything else is started.
