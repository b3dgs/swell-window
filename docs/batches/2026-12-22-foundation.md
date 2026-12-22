# Run: foundation

Mode: parallel (max 3)
Branch: claude/dazzling-knuth-cz6ewi

State: every batch done and in review in pull request 1 since 2026-12-22 (the owner's go: "Start as recommended", compatible batches in parallel, and initiative while away). See "Result" at the end. Brief: `swell-window-first-brief.md`. Design: `swell-window-game-design.md`, then `docs/game.md` once F2 is merged.

Orchestrator: when every batch passes its checks, merge their commits on claude/dazzling-knuth-cz6ewi, run `python3 -I scripts/check-sonar.py` and fix what it reports, then push it and update the one pull request, ready for review. After F8, show the owner the first scene (desktop and Android captures) and start nothing else.

Subagent header: You are a subagent of this run. You work unattended in your own worktree on claude/dazzling-knuth-cz6ewi. AGENTS.md is binding. Read only the files you need, edit only "Files you may edit", run the stated checks and the build of the changed modules (mvn -B -q verify), send long output to a file, commit in English with the trailers given; subagents never push, the orchestrator does. Report in at most 30 lines: per item done, partial or gap, commands with results, commit hash. Statuses of the design are the owner's: implement a `PROPOSED` item behind a value of `Tuning`, never write it as decided; a `TO BE DEFINED` item, a missing number or a capability the engine lacks stops the item and goes in the report.

## Facts checked before the plan (2026-12-21, cloud container)

- This repository holds only `README.md`, the brief and the design: it is not yet a copy of the LionEngine game starter (the template repository of b3dgs, named in the commit "Import the LionEngine game starter"; `scripts/test_rename_project.py` refuses its name in the files of a renamed game). F0 brings the starter in.
- Starter read at `2ea1505f970d00667b20a31b66705ced444b7fc2` (engine pin `0d18d72c8d171c3c5c31cdc26ac4d3ae43a58366`). The pinned engine installs from sources in 3 min 19 s.
- Unchanged starter: `mvn -B -q clean verify`, `check-docs.py`, `check-assets.py` pass.
- Starter renamed in a scratch copy with the command of the brief (42 files changed, 8 package folders moved): `mvn -B -q clean verify`, `check-docs.py`, `check-assets.py --require-editor`, the seven `scripts/test_*.py`, the screen test under Xvfb and `./android/gradlew -p android assembleDebug lintDebug` pass.
- After the rename the rows of `docs/batches/README.md` link the starter's runs to pull requests 6 and 8 of `b3dgs/swell-window`, which are not theirs.
- SonarCloud has no project `b3dgs_swell-window` (the API answers 404): `check-sonar.py` was expected to be blocked. Tried after F1 all the same: the scanner created the project `b3dgs_swell-window` on SonarCloud with the token of the session (an empty main branch named `master`) and the check ended with "No issue beyond those of main". The owner still links it to GitHub and sets `SONAR_TOKEN` for the workflow.
- `build.yml` lists the script tests one by one and installs Pillow only in the emulator job: a generator check runs in CI only with a workflow change.
- No newer engine revision is needed for this plan.

## Shared signatures (one Java package, `com.b3dgs.swellwindow`, as AGENTS.md "Layout and style")

- `Tuning`: every `PROPOSED` number of the design and every number this run adds, one constant each, grouped by requirement, with its unit and its source ("design" or "added by the foundation run") in the Javadoc. No other class holds a tunable literal.
- `Calendar`, `Season`, `Slot`: a date is a day index from 0 and a slot; a time is seconds from the start of day 0.
- `WaveMath`: the pure relations (wavelength, power, group speed, breaking height and depth, Iribarren number and breaker class, peel speed) and the classes of period and wind.
- `Tide`: level and coefficient at a time, high and low waters of a day, all closed forms.
- `Weather`: the generator of a year from a seed; `Conditions` per day and slot (swell height, period, direction; wind direction, strength; air and water temperature).
- `Beach`, `Bank`: the row of bank units and its daily step; `BreakReport` for a wave on a bank at a tide level; `WaveSets` for the sets of a session; rip and drift.
- `Forecast`: the forecast of a day and slot made on an earlier day, and its rating.
- Units and axes: meters, seconds, degrees Celsius, knots, degrees; `x` alongshore, `y` cross-shore and positive toward the ocean, origin on the shoreline at mean sea level; a level or a depth is relative to mean sea level, so the water over a bar is its depth plus the tide level, and the waterline moves landward as the tide rises. A direction is where the swell or the wind comes from, in degrees from the normal to the beach.
- Randomness: `RandomSource` of the engine only, one stream per use (weather, banks, sets, forecast errors), each seeded from the game seed; `StrictMath` for the transcendental functions so that desktop and Android give the same year.

## F0: starter in place
Model: Sonnet. Effort: low (a copy, docs/agent-workflow.md "Model routing"). Depends on: nothing.
Files you may edit: `**` (the tree of the starter; the brief, the design and this folder stay).

- Extract the tree of the starter at its revision `2ea1505f970d00667b20a31b66705ced444b7fc2` at the root (`git archive`), as one commit that names the source revision. Keep `swell-window-first-brief.md`, `swell-window-game-design.md` and `docs/batches/2026-12-22-foundation.md`; the starter's `README.md` replaces the two-line one.
- `bash scripts/install-engine.sh`.

Owns across systems: none.

Acceptance: `mvn -B -q clean verify`, `python3 -I scripts/check-docs.py` and `python3 -I scripts/check-assets.py` end OK on the unrenamed tree.

## F1: identity
Model: Sonnet. Effort: medium (a script, then the checks of the README). Depends on: F0.
Files you may edit: `**` (the rename moves packages in every module).

- Run `python3 -I scripts/rename-project.py swell-window com.b3dgs.swellwindow "Swell Window" --repository b3dgs/swell-window`.
- `README.md`: title and first paragraph for Swell Window (a 2D top-down surf simulation for desktop and Android); every build section stays. `pom.xml`: the description.
- `docs/batches/README.md`: remove the rows of the starter's runs and `docs/batches/engine-pack-editor.md` (answer 9), add the rows of this run.

Owns across systems: none.

Acceptance: `mvn -B -q clean verify`; `python3 -I scripts/check-docs.py`; `mvn -q -DskipTests package` then `python3 -I scripts/check-assets.py --require-editor`; each `scripts/test_*.py`; `xvfb-run -a mvn -B -q -DscreenTest=true verify`; `./android/gradlew -p android assembleDebug lintDebug`; `python3 -I scripts/dispatch-check.py docs/batches/2026-12-22-foundation.md`.

## F2: design in its place
Model: Sonnet. Effort: medium (a merge where every status word must survive). Depends on: F1.
Files you may edit: `docs/game.md`, `swell-window-game-design.md`.

- Merge `swell-window-game-design.md` into `docs/game.md`: its introduction and sections REQ-01 to REQ-20, "Order of work" and "References" replace "REQ-01 Initial scene" and "Starting a new game"; "Update rate", "First scene check", "Strings", "Assets" and "Editor" stay as they are; the two "TO BE DEFINED" lists become one.
- The display facts of the old REQ-01 that the tests still check (the window covers the display at its current mode, no video mode switch, Android hides the system bars and resumes, the window title is the localized title) move to "First scene check", without a status word.
- Delete `swell-window-game-design.md`.

Owns across systems: none.

Acceptance: `python3 -I scripts/check-docs.py` ends OK; each section REQ-01 to REQ-20 of the root copy (read from git) is found unchanged in `docs/game.md`; the counts of `VALIDATED`, `PROPOSED` and `TO BE DEFINED` in `docs/game.md` are those of the root copy plus those of the kept sections.

## F3: asset pipeline (REQ-20)
Model: Opus. Effort: high (pixel art drawn by code is a design job). Depends on: F1.
Files you may edit: `game/src/assets/**`, `game/src/main/resources/**`, `scripts/test_generate_assets.py`, `docs/batches/2026-12-22-foundation/**`.

- `game/src/assets/generate-assets.py`, run from the root with `python3 -I`, in the manner of `lionengine-showcase/src/assets/generate-assets.py` of the engine checkout (read that one file): everything drawn in the script, its own integer generator with fixed seeds (not `random`), no font file, no third-party image, no generative model.
- F3d (owner, 2026-12-22: nice transitions between dune, sand, wet sand, water splash, water and deep water): `tiles/beach.png` holds the six terrains and their borders for any outline, with the tileset file `tiles/beach.json` and the auto-tiling rules `tiles/beach-terrains.json` of the engine; the foam of breaking waves stays its own material.
- Outputs under `game/src/main/resources/com/b3dgs/swellwindow/`: `fonts/font.png`, one cell per character of `Strings.FONT_CHARACTERS` in its order, 16 cells a row, white on transparent (accents composed over the base letters); `tiles/beach.png`, 32 by 32 cells since the owner's choice of the grid (16 by 16 in the first pass), rows dry sand, wet sand, shallow water, deep water, foam, four variants each; `sprites/surfer.png`, a placeholder seen from above, six cells in a row, 32 by 32 each (owner, 2026-12-22: walking on the beach is the player with the board under the arm, in the water the prone pose, and an animation between the two): walking, lowering the board, wading, jumping on, lying, prone; played forward it is the entry into the water, backward the exit. The cell size is one parameter (answer 3).
- The script writes the `provenance.json` of each folder: source "generated", tools Python, the Pillow version and the script, no generative model.
- `--check`: generates twice in a temporary folder, fails unless both runs give identical bytes and the pixels equal those of the committed files. `scripts/test_generate_assets.py` runs it.

Owns across systems: the order of the font cells against `Strings.FONT_CHARACTERS` (the script reads the constant from `Strings.java`).

Acceptance: `python3 -I game/src/assets/generate-assets.py --check` and `python3 -I scripts/test_generate_assets.py` end OK; `python3 -I scripts/check-assets.py --require-editor` ends OK; a second run leaves `git status` clean.

## F4: simulation base, calendar and tide (REQ-05, REQ-07, relations of REQ-06)
Model: Opus. Effort: high (new game rules and the signatures the next batches build on). Depends on: F1.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`.

- `Tuning`, `Calendar`, `Season`, `Slot`, `WaveMath` (wavelength, power, group speed, period and wind classes), `Tide`, as "Shared signatures".
- Numbers the design does not state (hours of the four slots, season of month 1, tide range in meters for a coefficient) are added to `Tuning` as `PROPOSED` and listed in the report.

Owns across systems: none.

Acceptance: `mvn -B -q -pl game -am verify`. Tests: `L0 = 1.56 T^2` and `P = 0.5 H0^2 T` on a table, a 14 s swell carries twice the power of a 7 s one; period and wind classes at their bounds; tide level and coefficient at given times equal the closed form, high water 12 h 25 min apart, about 50 min later each day, coefficient within 20 to 120 over 14.8 days and larger at the equinoxes; calendar arithmetic over a year.

## F5: weather and swell (REQ-06)
Model: Opus. Effort: high (a seeded generator whose statistics are tested). Depends on: F4.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`.

- `Weather` and `Conditions`: swell events by season (arrival of the long periods first, build, peak, fade, overlap), synoptic wind and thermal cycle, wind sea, water and air temperature.
- The seasonal law and the bounds of its statistics are added to `Tuning` as `PROPOSED` and listed in the report.

Owns across systems: none.

Acceptance: `mvn -B -q -pl game -am verify`. Tests: two generations of a year from one seed are equal, value for value; two seeds differ; per season, the mean height, the mean period and the number of events stay within the bounds of `Tuning` over 20 seeds; the period of an event falls while its height fades; water temperature near 12 at the end of winter and 22 at the end of summer.

## F6: waves on the bank and sandbanks (REQ-08, REQ-09)
Model: Opus. Effort: high (two rules that meet: the bank decides how the wave breaks). Depends on: F5.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`.

- `WaveMath`: breaking height and depth, Iribarren number and breaker class, peel speed. `BreakReport`: where a wave breaks at a tide level (shore break, on the bar, at once in shallow water), the surfable tide window of a bank, open or close-out, the effect of the wind on the face. `WaveSets`.
- `Beach` and `Bank`: the hidden state and its daily step (reset, build, weld, drift), rip against the hour of the tide and the surf, longshore drift.

Owns across systems: the wave on the bank at a tide level (weather, tide and bank together), tested here.

Acceptance: `mvn -B -q -pl game -am verify`. Tests: tables for `Hb`, the break position against the tide, the breaker class and the peel speed; sets of 2 to 6 waves, lulls of 3 to 10 minutes, the largest wave at 1.3 to 1.5 times, over many draws; a storm sequence moves the bars offshore and brings their shape toward 0; a calm sequence welds them; two runs from one seed are equal; the rip is strongest in the first three hours of the rising tide and the last three of the falling tide, and grows with the surf; over a simulated year the mean shape is highest in spring and autumn.

## F7: forecast (REQ-10)
Model: Opus. Effort: high (errors that must converge as the day approaches). Depends on: F6.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`.

- `Forecast`: per day and slot, the true value plus a seeded error that is a sum of one term per remaining day of lead, so that the spread grows with the lead and each new day removes a term. Tide exact. Banks absent. Rating from the forecast values only.

Owns across systems: none.

Acceptance: `mvn -B -q -pl game -am verify`. Tests over a simulated year: the mean error of height, arrival and wind class grows with the lead time and stays within the proposal of the design (5 %, 15 %, 30 %; one slot, one day; nine and six in ten); the tide error is zero at every lead; the forecasts of one day converge to its conditions; ground swells err less than wind swells; the same seed gives the same forecasts in any order of the questions.

## F8: first scene
Model: Opus. Effort: high (rendering on both launchers, and the check both read). Depends on: F2, F3, F7.
Files you may edit: `game/src/main/java/**`, `game/src/test/**`, `game/src/main/resources/**`, `game/src/assets/**`, `scripts/test_generate_assets.py`, `editor/src/**`, `desktop/src/**`, `android/src/**`, `scripts/check-android.py`, `docs/game.md`, `docs/batches/2026-12-22-foundation/**`.

Done in two steps by one agent, the first shown to the owner before the second.

- Step 1, the beach: the logical frame and the view of `Tuning` (frame 1280 by 720, decided by the owner on 2026-12-22 with the 32 pixel grid; 2 pixels per meter, so a cell is 16 m and the view 640 by 360 m, `PROPOSED`). `FirstScene` draws the beach of the day and slot of `Tuning` from above with the engine tile map and the terrains of F3d (dune, dry sand, wet sand, splash, water, deep water), each cell taking its terrain from `Beach.depth`, the tide level and the sand wetted since the last high water; the map follows the tide. `first-scene-check.json` version 2, named `beach`: regions of the logical frame (a band of sand at the bottom, a band of sea at the top), each with `color`, `tolerance`, `coverage` and `most`; `DesktopTest` and `scripts/check-android.py` find the logical frame in the capture and read the regions. "First scene check" of `docs/game.md` describes it.
- Step 2, the waves: the swell lines of the sets coming in as darker lines that bend with the depth, foam where and while each wave breaks on the banks and the shore, drawn at the pixel over the map (its own generated image, not a terrain). Waves at real speed, lulls, tide and wind ten times faster (REQ-05); the scene runs on from slot to slot and day to day. The state changes in `update` only. No input: the system closes the game.
- Playtest: the hook adds the probes `tide`, `swell-lines` and `breaking`; `playtests/first-scene.json` expects a swell line and a breaking wave at least once and a tide level that changed.
- Tests: the font sheet has a cell per character of `Strings.FONT_CHARACTERS`; the terrain of a cell against the depth and the tide; the frames at two times differ; a flat day and a low and a high tide draw without error.

Owns across systems: the simulation drawn (tide level to waterline, break position to foam); the check read by the desktop test and the Android script.

Acceptance: `mvn -B -q clean verify`; `xvfb-run -a mvn -B -q -DscreenTest=true verify` at 1280x800 and at 1280x720; `./android/gradlew -p android assembleDebug lintDebug`; `python3 scripts/check-android.py` on the emulator `api26`, or the reason it could not run; `python3 -I scripts/check-assets.py --require-editor`. Screenshots in `docs/batches/2026-12-22-foundation/`, named in the report: desktop at both sizes, Android on launch and after resume, the game having the one display mode `FULL_WINDOW`.

## F9: proof
Model: Haiku. Effort: low (running checks and a sweep of stale mentions). Depends on: F8.
Files you may edit: `README.md`, `docs/batches/README.md`, `docs/game.md`.

- `README.md`: the sentences on the black screen describe the beach scene; the generator command joins the quick start. `docs/game.md`: "Strings" and "Assets" name the generated font and the generator; each requirement whose numbers are in `Tuning` links to it. `docs/batches/README.md`: the states of this run.
- Run every check of the final pass and report each command with its last line.

Owns across systems: none.

Acceptance: `mvn -B verify`, `python3 -I scripts/check-docs.py`, `python3 -I scripts/check-assets.py --require-editor`, each `scripts/test_*.py`, `python3 -I game/src/assets/generate-assets.py --check` end OK; no "black screen" left outside the history of the runs.

## Owner's go and what it settles

The owner answered the questions of the plan with "Start as recommended" (2026-12-22). A recommendation followed this way is a working hypothesis of this run: it stays `PROPOSED` or `TO BE DEFINED` in the design, behind a value of `Tuning` where it is a number.

1. Starter: the tree of the starter at `2ea1505` as one commit (F0, done by the orchestrator).
2. Scale and zoom: prototype with three levels, each drawn at its own size on the grid of the game: the beach walk and the water later (16 and 8 pixels per meter on the 32 pixel grid, where a cell is 2 m on the sand), 1 pixel per meter for the overview of this first scene. "World scale and zoom" stays `TO BE DEFINED`.
3. Grid: decided by the owner on 2026-12-22 after the drawing test of F3: 32 by 32. F3c writes the 32 pixel tiles and surfer into the resources; the 16 pixel version stays drawable as the record of the test.
4. Sessions a day: no recommendation was given; stays `TO BE DEFINED`. The core advances by slot.
5. Other aspect ratios: black bars (`ScalingPolicy.FIT`), `PROPOSED`. The logical frame itself was decided by the owner on 2026-12-22: 1280 by 720.
6. Font: 5 by 7 glyphs in cells of 8 by 12, white, `PROPOSED`.
7. Generator check in CI: no recommendation was given, so no workflow changes; the check stays local and is asked again in the pull request.
8. SonarCloud: no recommendation was given; `check-sonar.py` is tried once and reported as blocked if the project is still missing.
9. Starter run records: removed by F1, as the plan says.
10. The brief at the root: no recommendation was given; it stays, and is asked again at the end.

## Result

Every batch reported and its commit is on the branch; the report of each is in the pull request. Batches added on the owner's messages during the run: F3b (the walking pose of the surfer and its entry into the water), F3c (the 32 pixel grid), F3d (the terrains and their transitions), and the frame of 1280 by 720.

- Checks on the head of the branch: `mvn -B -q clean verify` (the simulation, the scene and the launchers), the screen test under Xvfb at 1280x800, 1280x720 and the default size, `check-assets.py --require-editor`, `generate-assets.py --check`, `check-docs.py`, the eight `scripts/test_*.py`, `dispatch-check.py` on this file, the Android `assembleDebug lintDebug` and `check-apk.py`, `check-android.py` on the emulator `api26` (launch and resume), `check-sonar.py` (no issue beyond those of main).
- Outside the declared files, done by the orchestrator: the three build files that declare `lionengine-tilemap` and `lionengine-test-support` (the tile map of the terrains), and the tile count of the beach tileset in the editor launcher.
- Left to the owner: the scale of the view from above (2 pixels per meter, `PROPOSED`); sessions a day; the played length of a session; the reading of the forecast error; the generator check in the build workflow; the findings of SonarCloud's automatic analysis on the starter's own scripts and Android files; the brief at the root.
- Not done: no menu, no character on screen and no session play, as the brief asks; the README section "Make it your own" and the five shared skills still speak for the starter.
