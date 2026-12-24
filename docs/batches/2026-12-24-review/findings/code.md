# Findings of the review of the code (batch A1)

Review of 2026-12-24, at commit ad1d43c. Nothing in the code was changed. Paths without a folder are under
`game/src/main/java/com/b3dgs/swellwindow/`. How sure:

- **proved**: seen in a scratch program run against the classes of the game (kept out of the repository);
- **read**: follows from the code cited, not run;
- **suspected**: likely, to confirm before a fix.

Times are from the cloud container, with two other reviews running, on a warm Java 21: good to compare, not to promise. The
start measures of `docs/game.md` put the Android emulator at 40 to 50 times the desktop for the images.

## High

### C01 The question that ends the session opens on "end" when a direction is held

- Where: `input/ScreenInput.java:52` (constructor), `:64` (`reset`), `:76` (`read`); used by `play/PlaySession.java:157`.
- What: a new `ScreenInput` knows no direction. A key held to walk is given to the new page as a fresh press, which moves the
  focus. On the question, "keep surfing" is on the left and "end" on the right.
- Scenario: walk to the right (Right or D held), press Escape, then Space. The focus is already on "end": the session ends.
  A day has one session, so the day is lost. `docs/game.md` (REQ-17) wants the question "on 'keep surfing' first".
- How sure: proved. With Right or D held the focus is `end` one step later and Space ends the session; with Left held it
  stays on `keep`. The existing `PlaySessionTest.testQuestion` lets the key go before Escape, so it misses this.
- The same happens on any screen that opens while a direction or the stick is held.
- Fix: in `ScreenInput`, remember at creation and at `reset()` which directions are held, and report each as not held until
  it has been let go once.
- Size: small.
- Test: `PlaySessionTest`, Right pressed for 30 steps, Escape without letting it go: the focus is `KEEP` after 60 steps; let
  go and pressed again it goes to `END`. `ScreenInputTest`, the same after `reset()`.

### C02 On Android, some changes of the device lose the session that is on

- Where: `android/src/main/AndroidManifest.xml:4`, `android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"`.
- What: Android creates an activity again for each kind of change that is not declared. `GameActivity.onDestroy` then clears
  the scenes, `onCreate` starts on the menu, and a session on its way is not saved (REQ-19).
- Scenario: during a session, plug in or pair a keyboard or a gamepad (`keyboard`, `navigation`), let the dark theme start at
  sunset (`uiMode`), unfold the device or resize the window (`smallestScreenSize`, `density`), change the size of the texts
  (`fontScale`). `docs/game.md` promises for the first one only that the touch buttons go away.
- How sure: read. It is the documented behavior of Android for a change that is not declared; the newest versions may
  spare some of these kinds. Not run: the emulator was not started.
- Fix: declare also `keyboard|navigation|touchscreen|uiMode|smallestScreenSize|density|fontScale|colorMode`. Leave
  `locale` and `layoutDirection` out: the texts are read once at the start, so a new language needs the new activity.
- Size: small.
- Test: in `scripts/check-android.py`, `adb shell cmd uimode night yes` with the game open, and the log shows no second
  creation of the activity; a script test that reads the attribute of the manifest.

### C03 The level never goes up: the floater, the tube and the aerial are never offered

- Where: `career/Career.java:395` (`endSession`) and `:419` (`nextDay`); `body/Character.java` has no method that changes
  `level` or `endurance`; `ride/ManoeuvreSection.java:39` asks `level >= manoeuvre.getLevel()`.
- What: a new game has the level 0.1 (`CAREER_LEVEL`) and the endurance 0.3 for ever. `MANOEUVRE_LEVELS` asks 0.2 for a
  floater, 0.3 for a tube and 0.5 for an aerial. Three manoeuvres of seven, with their pictures, texts, gauges and the
  whole tube of the front view, cannot be seen by any player. The character screen shows two gauges that never move.
- `docs/game.md` REQ-04 says, `PROPOSED`, that the level rises with waves and manoeuvres and the endurance with the time in
  the water, both fading without practice; the rates are `TO BE DEFINED`. Nothing in the document says that the rule is not
  there yet.
- How sure: proved. After 108 full sessions in a year of 30 waves and 60 manoeuvres each: level 0.1, endurance 0.3.
- Fix: a rule in `body/` with a tuning class of its own (`ProgressTuning`), applied by `Career.endSession` from the
  `LogCount` and by `Career.nextDay` for the fading. Proposal to challenge: 0.002 for a wave and 0.001 for a manoeuvre, times
  the part left to 1; 0.0005 of endurance for a minute in the water; 0.001 lost a day without a session. The save already
  holds both values, so its format does not change.
- Size: medium, with the measures of the paces that change (`SessionPlayersTest`, `GearSeasonTest`).
- Test: `CareerTest`, a scripted year makes the level pass 0.2 then 0.3 and stay under 1; 60 days without a session lower
  it; `ManoeuvreTest`, a career so trained is offered a floater. The rates are a decision of the owner: the values go in the
  run as `PROPOSED`, or the finding goes to him as a question.

## Medium

### C04 All the waves are worked out again each second because the wind moved by nothing

- Where: `surfer/SlotWaves.java:152`, `Double.compare(depthFactor, lastFactor) != 0`.
- What: the wind of the rules changes a little at each look, once a second, so the factor is never equal to the last one.
  `WaveField.settle` then takes again the travel times of 938 columns and the breaks of each wave, and `RidePeel` opens
  them all again. The tide next to it has a threshold (`VIEW_WAVE_TIDE_STEP`), the wind has none.
- Cost, proved: 297 settles in 300 seconds of the quick session; 3.1 ms for the field and 1.6 ms for the peel, with
  200 kB of garbage, in one step, where a usual step of the waves takes 0.004 ms. On a phone it is a hitch each second.
- Fix: keep the factor of the last settle and compare with it, with a threshold of 0.002 in `Tuning`. Measured over four
  slots of 600 seconds: 669 settles become 141, those of the tide, with 0.001 as with 0.005.
- Size: small.
- Test: `SlotWavesTest` (or `LineupTest`), 300 seconds of the quick session settle fewer than 100 times, and the break line
  stays within 0.1 meter of the one of the exact factor.

### C05 The search of the next broken wave allocates 70 kB at each step in the water

- Where: `paddle/RideFoam.java:39` and `:50`, called by `paddle/PaddleMeeting.java:52` up to some 25 times a step;
  `ride/RideWave.java:56`.
- What: each call makes a stream, and for each wave a `RideWave` that works out `WaveFace.of(wind)` again (four sines and
  cosines). The wind of a `RideFoam` never changes.
- Cost, proved: 70 kB and 0.04 to 0.25 ms a step with 12 waves in the sea, so 4 MB of garbage a second while paddling. The
  drop of frames on Android is suspected, not measured.
- Fix: work out the `WaveFace` once in `RideFoam`, keep one `RideWave` for each `Breaker` as long as it is in the field
  (`IdentityHashMap`, cleaned with `getBreakers()`), and loop without a stream. The results are the same numbers.
- Size: small.
- Test: the existing `PaddleMeetingTest`, `SurferRidesTest` and `ScenePaddleTest` unchanged; a test that two calls in a row
  give the same `RideWave`.

### C06 A surfer that swims without its board is asked to throw it

- Where: `waves/PaddleWave.java:100` (`isTooStrong`), `paddle/PaddlePass.java:85`, `gear/GearTuning.java:263`
  (`SWIM_DIVE` 0.7), `hud/action/HudAction.java:82`.
- What: a factor under 1 does not raise the highest wave to dive under. So from 2 meters, or 1.4 when tired, the swimmer
  gets the orange gauge "Throw the board!", the two seconds and the half cost of a board thrown away, with no board.
- Scenario: a leash that snaps or no leash, a tumble, then the next strong wave: this is when it happens most.
  `docs/game.md` REQ-11 says that the swimmer passes under the waves more easily.
- How sure: proved for the rule (2.1 meters, rested, is too strong for the swimmer); read for what the interface shows.
- Fix: a wave is never too strong without a board. Give `PaddleInput` or the pass that knowledge (`hasBoard`) and use the
  gauge of the dive, whose difficulty stays the one of the wave.
- Size: small.
- Test: `SurferGearTest`, without its board, a wave of 2.5 meters: `isWaveTooStrong()` is false and a press at the best
  moment gives `DIVING`.

### C07 The pictures of the interface are loaded a second time for each session

- Where: `hud/Hud.java:83` makes its own `ScreenArt`; `play/Play.java:263` calls it although `Screens` keeps one for the
  whole game (`screen/Screens.java:224`), which `PlaySession` already gets at `play/Play.java:267`.
- What: the font, eight sheets, ten frames and the title of the menu are read and decoded again at the start of each
  session, and are in the memory twice while it lasts.
- Cost, proved: 58 to 84 ms each time on the desktop once warm. By the ratio above, seconds on the emulator, while the
  picture is dark.
- Fix: `Hud.create(ScreenArt)`, called with `screens.getArt()`; the interface closes only what it made. The constructor for
  the tests keeps its own art.
- Size: small.
- Test: `PlayTest`, the number of textures alive in the recording backend grows by none of `ui/` when a session starts.

### C08 The beach loads all its pictures again at each start and end of a session

- Where: `scene/FirstScene.java:158` makes an `ImageCache` for each scene, and `play/Play.java:219` (`change`) closes the old
  beach before it opens the new one, so nothing is shared.
- What: the tiles (2048 by 1408 pixels), the waves, the surfer, the boards, the life and the air are decoded again although
  the same are needed at once. `surfer/view/BoardSprite.java:132` also bakes the same board twice, for the two painters.
- Cost, proved: 98 to 110 ms for a warm desktop, then 34 to 45 ms for the first picture. `docs/game.md` measures the tiles
  alone at 63 ms and at 3 seconds on the emulator.
- Fix: one `ImageCache` given by `Play` to its beaches, with a handle of the common sheets held by `Play` until it closes. The
  cache of the engine shares an image as long as a handle is alive, so the scenes do not change otherwise.
- Size: medium (the constructors of `FirstScene` and its tests).
- Test: `PlayTest`, a session started and ended creates no texture as large as the tiles a second time, and closing the game
  leaves none alive.

### C09 A gamepad has no way back

- Where: `game/src/main/resources/com/b3dgs/swellwindow/input/controls.json`, action `quit`: `KEY_ESCAPE` and `KEY_BACK`.
- What: on Android, the only launcher with gamepads, a player with one can walk, surf and choose, but cannot ask for the end
  of a session, nor leave the options or the shop by a button. Out of the water the button of the corner needs a finger or a
  mouse. The README says "not bound", so it is known, not decided.
- How sure: read. Whether the system turns the button B into Back when the game does not take it is not verified.
- Fix: bind `quit` to the gamepad B, or to Start if B has to stay free in the water; README, `docs/game.md` ("First scene
  check") and the manual follow.
- Size: small. The name of the button is to be read in the area `060-input.md` of the engine pack.
- Test: `ControlsTest`, the button gives `QUIT`; `PlaySessionTest`, it opens the question.

### C10 What the forecast says of the sea breeze is never shown

- Where: `forecast/BreezeWindow.java:36` and `FORECAST_BREEZE_*` in `common/Tuning.java:1023`: only their tests use them.
- What: REQ-10 says "the hour the sea breeze starts is never certain", and the rule draws an earliest and a latest hour for
  it. No screen reads it: the player is never told when the wind turns, the reason to choose the dawn.
- How sure: proved by a search of all the uses.
- Fix: in the calendar, on the line of the day chosen, "sea breeze between 11 and 14 h", in six languages; or remove the
  class, its numbers and its test, and say so in the document.
- Size: small to remove, medium to show (place in the line, texts, tests of the calendar).
- Test: `CalendarScreenTest`, a warm day tells the two hours of `BreezeWindow.of`, a winter day tells nothing.

### C11 Every new game is the same one

- Where: `flow/Flow.java:369`, `new Career(Tuning.CAREER_SEED)`.
- What: the swells, the wind, the banks, the events and the forecast of the year are those of the game before, day for day. A
  player who starts again knows which days are good. The Javadoc calls it a working value, `docs/game.md` does not list it
  under `TO BE DEFINED`.
- How sure: read.
- Fix: a seed from the clock, as `Stage.enter` gives to the quick session, but the first day (`CAREER_START_DAY`, day 123)
  was chosen for the seed 11: it has to be looked for in the year of the new seed (four slots from 0.9 to 1.55 meters, light
  wind), which `Forecast` and `BreakReport` can do.
- Size: medium. A decision of the owner.
- Test: `FlowTest`, two new games have two seeds; over 200 seeds the first day found keeps the bounds of the document.

## Low

### C12 "Foam too big!" comes back by itself in the next slot

- Where: `surfer/Surfer.java:874` (`isFoamRefused`), field `refused` at `:114`, never put back when the clock of a slot starts
  again (`chase`, `:283`, puts back the rest).
- Scenario: a foam refused 15 minutes after the start of a slot, a session that goes on in the next slot (a slot lasts 18 to
  22 minutes): 15 minutes later the warning shows for 2 seconds, with no foam.
- How sure: proved: refused at 3.3 seconds, told again from 3.3 to 5.3 seconds of the next slot without any press.
- Fix: put `refused` back to minus infinity where `input.played() < played`.
- Size: small. Test: `SurferRidesTest`, the scenario above.

### C13 Without any endurance left in its mark, a surfer that rests is never exhausted

- Where: `body/EnergyTank.java:90` (`wear`): the level goes down to the mark, and `empty` is only set by `spend`.
- Scenario: a very long session in the real difficulty, whose mark reaches 0 while the surfer floats: the bar is empty and the
  session does not end until it paddles.
- How sure: proved on the tank: mark 0, level 0, `isExhausted()` false.
- Fix: set `empty` in `wear` too when the level is 0. Size: small.
- Test: `EnergyTest`, floating until the mark is 0 exhausts.

### C14 The sounds in a loop go on while the question is asked

- Where: `play/PlaySession.java:111`: the scene waits, so its sounds are not updated; `sound/SoundSurfer.java:180` starts the
  tumble as a loop that only an update stops.
- Scenario: Escape in a tumble: the rumble of the wave stays at its level as long as the question is open. The sea, the wind
  and the rain do too, which is fine.
- How sure: read. Fix: a `pause()` of `SoundObserver`, called when the question opens, that stops the tumble; the next
  update has to start it again if the surfer still tumbles. Size: small.
- Test: `SoundSceneTest`, no voice of the tumble after `pause()`.

### C15 Walking gives no endurance back, standing gives 4 points a second

- Where: `body/Energy.java:158`: only `STANDING` counts, while the burst beside it takes `isOnFeet()`. REQ-17 says "4 on the
  feet".
- Scenario: a tired surfer who walks along the beach to another peak recovers nothing on the way, without any hint.
- How sure: read; which of the two is meant is not written. Recommended: half of it while walking, or the word "standing" in
  the document. Size: small. Test: `EnergyTest`.

### C16 The piece that takes the place of a broken board is the next one of the list, not the nearest

- Where: `gear/Gear.java:406` (`getOrder`) compares the ranks in the enumeration. The boards are listed shortboard, fish,
  hybrid, funboard, egg, longboard, gun, soft top, retro: no order of size. REQ-11 says "the nearest piece left of its kind".
- Scenario: a longboard breaks, a gun and a soft top are owned: the gun is taken, a board for 3 meters.
- How sure: read. Fix: for the boards, compare `getPaddle()`, which goes with the length. Size: small.
- Test: `GearTest`, that scenario gives the soft top.

### C17 The same pieces are dressed again at each step in the water

- Where: `gear/GearUse.java:116` (`soak`) makes a new `GearSet` at each step for the wear of the suit; so
  `scene/Player.java:139` (`dress`) finds another set each time, and makes the look of the two painters and of the front
  view again.
- How sure: read; the cost is about 1 kB a step, no more.
- Fix: count the seconds in `GearUse` and wear the suit once a second and in `getSet()`; or compare the looks in `dress`.
  Size: small. Test: `GearUseTest`, the same state after 600 seconds as now; ten steps keep the same set.

### C18 The next version of the settings will forget the difficulty

- Where: `settings/Settings.java:279`, `version >= VERSION`, where the view of the ride has its own `RIDE_VIEW_VERSION`.
- What: right today. Once `VERSION` is 4, a file of version 3 is read as if it had no difficulty, and then refused by
  `checkAllRead()`: the player loses all the settings.
- How sure: read. Fix: `DIFFICULTY_VERSION = 3`. Size: small. Needed before any new option.
- Test: `SettingsTest`, a file of each older version, written as a text in the test.

### C19 After a session, "Next day" has the focus

- Where: `screen/CalendarScreen.java:147` gives the slot chosen, which is not there once the session is done, so
  `screen/PreparationScreen.java:193` gives `NEXT_DAY`.
- Scenario: a player who still taps the button of the timed press when the calendar appears lets the day pass, and never
  reads the summary of the session.
- How sure: proved for the focus. Fix: the focus on the tab of the calendar when `Career.isSessionDone()`. Size: small. Test:
  `CalendarScreenTest`. To weigh with the findings of A2.

### C20 The beach stops during each passage to the dark

- Where: `play/Play.java:150`: while `leaving`, neither the beach nor the session is updated.
- What: for 0.35 second the sea and the surfer stand still under the fade, then the sound is cut at once by
  `SoundScene.close`. How sure: read. Fix: update the beach behind the menu while leaving. A session that is over must not
  go on, its row of the log is written. Size: small. Test: `PlayTest`, the steps of the beach grow while leaving the menu.

### C21 The README and the design do not agree on the touch

- Where: `README.md`, table of the actions, says "Option" for the view on a touch screen; the game gives the button of the
  paddle in a ride (`scene/FrontInput.java:84`), as `docs/game.md` says. How sure: read. Size: small. For F4.

## Readability and dead code

Each keeps the behavior: the tests stay as they are.

### C22 Code of the game that only the tests use

- `life/LifeDolphins.java:211` `getMost`: nobody uses it, not even a test. Delete it.
- `scene/FrontInput.java:71`: the act and the paddle it puts in its answer are never read; `Player.update` reads them itself.
  Return the move only.
- `paddle/PaddleSession.java`: the foam from before `RidePeel`, kept for 12 uses in the tests. It breaks waves elsewhere than
  the game does. Move it to the tests.
- `ride/Ride.java:277` `getFoamDistance`, `gear/Gear.java:243` `suitFor`, `Wave.isInSet`, `Career.getAgenda`,
  `RATING_POOR`, `RATING_GOOD`, `STATS_*`, `FORECAST_HEIGHT_TYPICAL`, `FORECAST_WIND_RIGHT`: bounds of tests in the
  shipped classes. Move them beside their tests.
- How sure: proved by a search of all the uses. Size: small.

### C23 `BreakReport` is worked out whole for three of its twelve values

- Where: `lineup/LineupPeak.java:71` reads the zone, the depth and the type; the face, the window, the angle and the rating
  are made for each peak of each wave at each settle, and ten times a second for the lineup.
- How sure: read. Fix: make `rating` and `window` methods worked out when asked. Size: small, after C04 the gain is little.

### C24 The same small formulas are written several times

- A color between two others: `air/AirVeil.java:247`, `surfer/view/BoardPalette.java:140`, `ui/DayClock.java:216`.
- A place across the shore to a row of pixels: `shore/ShoreLines.java:126`, `wind/WindCrests.java:212`,
  `waves/WavePainter.java:379`, `life/LifeWindow.java:79`, `air/AirVeil.java:148`, `life/LifeSand.java:205`, and its
  opposite in `WindPainter`, `AirRain` and `AirSand`. A mistake in one of them moves one layer against the others.
- The middle of a slot: `screen/calendar/CalendarScreenSlots.java:145` for `Weather.middle`.
- A part between two bounds: `wind/WindBreeze.java:69` for `SkyRule.part`.
- Fix: `Curve.mixColor`, a small `ViewScale` in `common` with `toRow` and `toPlace`, and the existing methods. Size: small.

### C25 The clock of a slot that starts again is watched in three places of `Surfer`

- Where: `surfer/Surfer.java:283` (`chase`) and `:433` (`go`, twice), each with its own `input.played() < played`; C12 is the
  one that was forgotten. The class has 948 lines and holds the broken waves it passes in five fields (`pass`, `lastPass`,
  `met`, `ready`, `played`).
- Fix: first, one method `startSlot()` called at the top of `update` when the clock goes back, that puts all of it back
  (this fixes C12). Then, if there is time, a `SurferPasses` for these fields and `meet`, `pay` and `endPass`, as
  `SurferRides` has the rides. Size: small, then medium.

### C26 The classes at the largest size the build allows

- `common/Tuning.java` (1693 lines) mixes the rules with the numbers of the view, of the sounds, of the interface and of the
  screens; eleven packages already have a tuning class of their own. Move `SOUND_*`, `HUD_*` and `SCREEN_*` to classes of
  their packages; `docs/game.md` ("Tuning") follows. Size: medium, mechanical, many files touched.
- `hud/HudPainter.java` (639 lines) paints three canvases: the corner can be a class of its own. Size: small.
- Both change much and mend nothing: not while other fixes are in the same files.

### C27 The launchers do by hand what the engine now does

- Where: `Game.java:112`, `Session.java`, `sound/SoundOutput.java`, `android/.../GameActivity.java`, `Desktop.java`; the
  null stores of `settings/Settings.java:97` and `save/SaveSlot.java:84`.
- What: at the pinned revision the engine has `AwtLauncher`, `GameActivity` and `SaveStore.openOrOff` (pack, areas 010 and
  040). They would replace most of these classes. A store that is off could also tell the player that nothing is saved:
  today only the log says it.
- How sure: read in the pack. Size: large, it touches the start of both platforms. Not in this run.

## Looked at, without a finding

- The saved game: versions 1 and 2 keep all they had, their sessions count as real ones, their pieces come back new; a file
  that is damaged, or whose values are out of bounds, falls back on `career.json.bak` (proved for four kinds of damage). Ten
  years of play are well under the 16 MB limit: 524 sessions make 312 kB, written in 46 ms cold.
- What stays from a session to the next: no static value changes, each session has its own scene, surfer, tally and hints.
  The sounds are all stopped and released before the next scene. The mark of a new game is not touched by a quick session.
- Java beyond Android API 26: every call to `java.*` in the last debug package, built before this review, was compared with
  the API levels of the SDK. `Math.ceilDiv`, `Stream.toList`, `Optional.stream` and `ifPresentOrElse` are replaced by the
  build; no call of the game is left over 26.
- The front view is updated in each ride even when it is not shown: 0.01 ms and 0.9 kB a step. Worth it for the switch.
- The banks are moved from day 0 at each session: 8 ms at day 123, 38 ms at day 1200. The calendar takes 1.3 ms.
- Each `Tuning` value is read by the game but those of C10 and C22; no wrong unit was found.

Not reviewed: the shaders against their Java twins (a test compares their numbers), the generators and the scripts, the
workflows, and what a real phone does (no run on a device or on the emulator).

## Table

| Id | Finding | Severity | Size | Sure |
|---|---|---|---|---|
| C01 | The question opens on "end" when a direction is held | High | Small | Proved |
| C02 | Android creates the activity again and loses the session | High | Small | Read |
| C03 | The level never goes up: three manoeuvres never offered | High | Medium | Proved |
| C04 | All the waves settled again each second | Medium | Small | Proved |
| C05 | 70 kB allocated at each step in the water | Medium | Small | Proved |
| C06 | A swimmer is asked to throw a board it does not have | Medium | Small | Proved |
| C07 | The pictures of the interface loaded twice | Medium | Small | Proved |
| C08 | The pictures of the beach loaded again at each session | Medium | Medium | Proved |
| C09 | No way back with a gamepad | Medium | Small | Read |
| C10 | The hours of the sea breeze never shown | Medium | Small or medium | Proved |
| C11 | Every new game is the same one | Medium | Medium | Read |
| C12 | "Foam too big!" again in the next slot | Low | Small | Proved |
| C13 | No exhaustion at rest with a mark of 0 | Low | Small | Proved |
| C14 | The tumble is heard while the question is asked | Low | Small | Read |
| C15 | Walking gives no endurance back | Low | Small | Read |
| C16 | The board that replaces a broken one is not the nearest | Low | Small | Read |
| C17 | The surfer dressed again at each step | Low | Small | Read |
| C18 | The next version of the settings loses them | Low | Small | Read |
| C19 | "Next day" has the focus after a session | Low | Small | Proved |
| C20 | The beach stops during a fade | Low | Small | Read |
| C21 | README and design differ on the touch | Low | Small | Read |
| C22 | Code only the tests use | Low | Small | Proved |
| C23 | A report worked out for three values | Low | Small | Read |
| C24 | Formulas written several times | Low | Small | Read |
| C25 | The start of a slot watched in several places | Low | Small, medium | Read |
| C26 | Two classes at the largest size | Low | Medium | Read |
| C27 | Launchers wired by hand | Low | Large | Read |

## Recommended for this run

- C01, C02, C06, C12, C13, C14, C16, C18: defects a player meets, or will meet with the next option, each small, with a test.
- C04, C05, C07, C17: small, no change of a rule, and the best gain for a phone.
- C08: medium, the longest wait of the game on Android; after C07, which touches the same place.
- C09: small, once the button is chosen; B is the usual one.
- C22, C24 and the first half of C25: small, and they prevent the next C12.
- C03 with proposed rates, in F3 rather than F1, since it changes the pace of the game and its document. It gives back three
  manoeuvres already drawn, so it is worth more than any new feature.

## Report only

- C10 and C11: they need a word of the owner, what the calendar tells and whether each game has its own year.
- C15: the rule and the document differ, and only the owner knows which one is meant.
- C19 and C20: matters of feel, to weigh with the findings of A2; both are cheap if A2 agrees.
- C21: for F4, with the rest of the documentation.
- C23: little gain once C04 is done.
- C26: a large move of code while other batches change the same files.
- C27: large, and it touches the start on both platforms; a run of its own.
