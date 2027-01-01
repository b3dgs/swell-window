<h1 align="center"><img src="docs/images/title.png" alt="Swell Window" width="444"></h1>

[![Build](https://img.shields.io/github/actions/workflow/status/b3dgs/swell-window/build.yml?branch=main&label=build&logo=github)](https://github.com/b3dgs/swell-window/actions/workflows/build.yml?query=branch%3Amain)
[![Version](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fb3dgs%2Fswell-window%2Fmain%2Fpom.xml&query=%2F*%5Blocal-name%28%29%3D%27project%27%5D%2F*%5Blocal-name%28%29%3D%27version%27%5D&label=version&color=yellow)](https://github.com/b3dgs/swell-window/releases)
[![Java](https://img.shields.io/badge/Java-21%2B-orange?logo=openjdk&logoColor=white)](#quick-start)
[![Platforms](https://img.shields.io/badge/platforms-Windows%20%7C%20Linux%20%7C%20macOS%20%7C%20Android%20%7C%20Web-blue)](#layout)
[![License](https://img.shields.io/github/license/b3dgs/swell-window)](LICENSE)

[![Quality gate](https://img.shields.io/sonar/quality_gate/b3dgs_swell-window?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/summary/overall?id=b3dgs_swell-window)
[![Coverage](https://img.shields.io/sonar/coverage/b3dgs_swell-window?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/component_measures?id=b3dgs_swell-window&metric=coverage)
[![Tests](https://img.shields.io/sonar/tests/b3dgs_swell-window?server=https%3A%2F%2Fsonarcloud.io&logo=sonarqubecloud)](https://sonarcloud.io/component_measures?id=b3dgs_swell-window&metric=tests)

**[Play in your browser](https://b3dgs.github.io/swell-window/play/)**: nothing to install ([what to know](https://b3dgs.github.io/swell-window/06-play/)).

Swell Window is a 2D top-down surf simulation for desktop, Android and web browsers, built
on the LionEngine game starter: one Java 21 game loop, three launchers. The
game opens on a menu over the live beach of a seeded day, seen from above: dune
and sand at the bottom, the sea at the top with animated water, swell lines
coming in and breaking waves, in a logical frame of 1280 by 720 scaled into the
display. The scene shows the light of the hour (eight of them, from dawn to
dusk, dawn and evening far from the day), the wind on the sea, the sky of the slot (fog, hazes over the sea or the land, rain, sand
that flies in a strong wind), gulls, birds, dolphins, driftwood and seaweed, and
plays sounds; it runs without a sound device. The beach is a coast of
6.4 km on the west coast of France, with a town in the middle, its promenade, huts and lifeguard posts, four quieter
spots, other surfers in the water, bathers in summer and photographers on good days. Desktop opens a borderless AWT window on the
primary monitor. Android uses OpenGL ES 2 and the current activity bounds,
hides system bars and handles pause and resume through LionEngine.

## Play

**The [player's manual](https://b3dgs.github.io/swell-window/)** explains the game with pictures, in its six languages
(its pages are in [website/src](website/src)).

The menu offers Continue, New game, Quick session, Options and Exit. New game opens
the preparation, with the tabs Character (which opens the skills), Calendar, Equipment and Log; Go surfing
plays the beach of the day and the slot chosen. A session ends on the player's
word (Escape or the button beside the compass open the pause, which holds "End the session"), when the surfer walks
off the beach to the dune (or walks into the wall of the sea front in town), or when the endurance is spent. A sum-up then counts the waves, the longest ride, the
manoeuvres and the experience gained. A session of less than a minute in the water
without a ride gives the day back. The game in progress is saved in `career.json`, beside
`settings.json` in the user data folder on desktop and the files folder on
Android; Continue resumes it after a restart.

The tab Equipment has three sheets. Next session chooses the board, its fins, the
leash, the wax, the wetsuit and the cover to take, the last ones first, and warns of
what is missing or worn. The inventory has a box for each piece owned, where a board or a wetsuit can be
repaired and a piece sold (never the last board or the last suit). The surf shop
sells every kind of piece, in its materials and colors, for the money of the work
days. The board, the wetsuit and the fins show their colors in a session. Next day shows a clock that turns
through the day and the night in about two seconds; a press skips it.

Quick session plays outside of the game in progress, in the conditions the player
sets: the time, the sky, the tide, the water, the board, the level (10, 30, 50 or
70%), the swell and the wind.
Random draws them all; without any change it is the fine morning of the menu.

In a session, walk on the sand and enter the sea, then paddle out. The huts, the boats, the racks, the signs, the
fences, the bunkers, the groynes, the pines and the wall stand in the way (the steps cross it), as do bathers under
their parasols and the photographer; a surfer slides round them, and surfers slide round one another. On the sand,
V or the eye button shows the whole spot from behind the beach, far out to sea, while time runs: the swell, where it
breaks, the wind, the tide and the sky. A wave that has
not broken lifts the board on its crest and lets it down in its trough, for the eye only. A broken wave
opens a timed gauge; the board is thrown when the wave is too big. Beyond the
break the surfer sits, and a mark shows the peak. The wheel rolled toward oneself, C or two fingers brought closer
look out to sea from twice as far for a few seconds, to see the sets come. Paddle toward the shore for a
wave and take off at the gauge; when a press in the green fails, the gauge says
why. On the wave, the surfer stays just ahead of the foam by itself. The arrows
take it up to the lip or down toward the shore, and quick turns up and down give
speed; the action key takes a manoeuvre when one is offered. The move toward the
foam slows the surfer down and never takes it backward: only a cutback turns it
back toward the foam. V switches the ride between the
view from above and the view from the front. The mouse pointer is hidden while a
session plays.

A wave already broken can be ridden too, as a beginner does, when its foam is not
above 1.2 meters: inside of the break, turn to the shore, press the paddle as the
foam comes and take off at the gauge. The ride goes straight to the shore, with a
move to the left or to the right and no manoeuvre.

A longboard or a soft top, which float enough, also take a swell that does not break yet: a glide to the left or to
the right without manoeuvre, that ends by itself. Another board lets it pass under. A take-off that succeeds is seen
in the view from the front, from the last strokes to the surfer on its feet.

Each wave is heard from where it breaks, the surfer being the ear: louder near, on the left or the right, duller
behind, with the rolling foam too. Headphones or two speakers help to hear a set come.

The sea is wide: the coast has five spots (the stream, the pines, the town, where a session starts, the dunes and the
bunkers) and a lineup far out, past which a current brings the surfer back. Every bank whose waves open is marked,
from the sand too, and panels at the edge give the way to the other peaks.

Up to ten other surfers share a spot, more on weekends, holidays and good days. The deepest has the wave: a red arrow
says whose it is. They may drop in on you and remember what you take from them; bubbles show what they think.

A session shows the time of the device and the time spent in the session at the top left, a compass at the top right
(letters, wind arrow, wave crests and a ring green offshore, yellow cross-shore, red onshore), four round gauges at
the bottom left in the water and, on a computer, the wind, the wave height, the tide and the period at the bottom
right.

The nine boards are drawn at their length, from the Fish to the Longboard. A
longer board catches a wave more easily, is harder to push under one (from the
funboard up, a turtle roll takes the place of the duck dive) and turns less, with
narrower manoeuvres.

Thirteen skills (take-off, wave riding, paddling, duck dive, endurance, breath and
the seven manoeuvres) rise with each try, a missed one too, and change how the
surfer plays; the surf level drawn from them opens the floater, the tube and the
aerial. They fade slowly after 7 days without surfing. The Skills panel is opened
from the Character tab, the calendar after a session and the pause.

The surfer has two energies, each with a mark that shows how far it can fill now
and that goes down through the session. The fast energy (the bolt) pays for the
sprint, the paddle for a wave, the take-off and the manoeuvres, which are weaker
without enough of it. The endurance (the heart) pays for everything else and
comes back at rest. The breath (the bubbles) is taken by the foam, kept by a good
duck dive and comes back at the surface; when it is very short the endurance
falls fast. The fourth gauge, comfort, follows the temperature of the water and
the wetsuit: too cold or too hot costs endurance.

The sky of the slot (fog, hazes, rain) and the light of the hour are seen and
heard only: they change no rule of the session. The calendar says the sky of the
slot chosen in words.

Options set, in two columns, the sound (100, 75, 50, 25% or off), the language
(as the system, or one of the six), the view of the ride, the timing (Normal,
Wide, or wide with the duck dive done by itself), the paddle (Tap or Hold), the
difficulty (arcade, the one of a new player, where energies cost less and come
back faster and the surfer paddles faster, or real) and the units of the wind
(knots, km/h, Beaufort), of the heights (meters, feet) and of the temperature.
They are kept between runs.

| Action | Keyboard | Mouse | Gamepad | Touch |
|---|---|---|---|---|
| Walk, steer | Arrow keys or WASD | Left button, held | D-pad or left stick | A thumb that slides, anywhere |
| Act: gauge, take off, manoeuvre | Space or Enter | Right button | A | On-screen button in the water |
| Paddle, sprint, catch a wave or its foam (tap fast) | F or Right Ctrl | Wheel button | X | On-screen button in the water |
| View from above or front | V | Wheel button, in a ride | Y | Button of the paddle, in a ride |
| Look far out / come back | C / X, or numpad - / + | Wheel toward you / away | Left / right shoulder | Two fingers closer / apart |
| See the spot from the sand / come back | V or C | Wheel button, or wheel toward you (away to come back) | Y or left shoulder | Eye button beside the pause |
| Back, pause | Escape (Android Back) | Button beside the compass | B | Android Back |

The pause (Keep surfing, Skills, Keys, Options, End the session) also opens by itself when
the window loses the focus or the application goes to the background.

The actions and their keys are in
[controls.json](game/src/main/resources/com/b3dgs/swellwindow/input/controls.json).
The desktop launcher opens no gamepad, so the gamepad bindings do not act there yet.

## Quick start

The memory the game takes on each platform, and the least a device needs: [memory use](docs/memory.md).

Install a JDK 21 or 25 and Maven 3.9. Run commands from this repository.
Both builds use LionEngine 11.0.0-SNAPSHOT from the local Maven repository.
The script installs the whole engine from the revision pinned in
[engine.env](scripts/engine.env): it clones or updates the checkout in the
sibling directory `../lionengine` (or the directory given as argument) and
skips the installation when the installed engine is already the pinned one.
It never moves a checkout that is on a branch or holds changed files, where
somebody works: give it another folder then (`bash scripts/install-engine.sh .engine`).

```sh
bash scripts/install-engine.sh
mvn clean verify
java -jar desktop/target/swell-window.jar
mvn -q -DskipTests package           # builds the editor launcher as well
java -jar editor/target/swell-window-editor.jar validate game/src/main/resources
java -jar editor/target/swell-window-editor.jar pack game/src/main/resources/com/b3dgs/swellwindow game/src/main/resources/com/b3dgs/swellwindow game/src/assets/packing/beach.json game/src/assets/packing/front.json game/src/assets/packing/ui.json   # packs the sheets again, after a change of their images
python3 -I scripts/check-assets.py   # checks the game assets
python3 -I game/src/assets/generate-assets.py --check   # the generated assets are reproducible (Python 3 with Pillow)
python3 -I game/src/assets/generate-sounds.py --check   # the generated sounds are reproducible (Python 3 alone)
python3 -I game/src/assets/generate-music.py --check   # the music is reproducible (needs numpy, scipy, FluidSynth, its sound font and ffmpeg: by hand only)
python3 -I game/src/assets/generate-ui.py --check   # the generated interface images are reproducible (Python 3 with Pillow)
python3 -I game/src/assets/generate-identity.py --check   # the title, the badge and the icons are reproducible (Python 3 with Pillow)
python3 -I game/src/assets/generate-ride.py --check   # the ride from above and from the front are reproducible (Python 3 with Pillow)
python3 -I game/src/assets/generate-life.py --check   # the gulls, birds, dolphin, driftwood, seaweed, wind, rain and sand pieces are reproducible (Python 3 with Pillow)
python3 -I game/src/assets/generate-lookout.py --check   # the pictures of the lookout are reproducible (Python 3 with Pillow)
python3 -I scripts/check-sonar.py    # SonarCloud check before the first push of a pull request (AGENTS.md)
```

[scripts/setup-session.sh](scripts/setup-session.sh) is the SessionStart hook of cloud sessions: it prepares the JDK, the proxy and the pinned engine.

Once the engine publishes its snapshots, the same build resolves them from
Central's snapshot repository and the install step becomes optional.

## Layout

| Path | Content |
|---|---|
| [pom.xml](pom.xml) | Maven aggregator, child of [b3dgs-parent](https://github.com/b3dgs/b3dgs-parent) |
| [.mvn/maven.config](.mvn/maven.config) | Maven options of every run: 8 tries of a download instead of 3, Maven Central answering 429 to the CI at times (`aether.connector.http.retryHandler.count` is the name Maven 3.9 reads, `aether.transport.http.retryHandler.count` the one of Maven 4) |
| [game](game) | `swell-window-game`: shared game logic and its headless tests, in the packages listed in [the design](docs/game.md#packages) |
| [game/src/assets](game/src/assets) | Deterministic generators of the images, the tileset, the sounds, the music, the interface images, the title, badge and icons, the ride, the life of the beach and the lookout: `generate-assets.py`, `generate-sounds.py`, `generate-music.py` (numpy, scipy, FluidSynth and ffmpeg, so its test measures the committed file), `generate-ui.py`, `generate-identity.py`, `generate-ride.py`, `generate-life.py`, `generate-lookout.py` (Python 3, with Pillow for the images); each has a test in [scripts](scripts); `packing/` lists the sheets packed in each atlas |
| [desktop](desktop) | `swell-window-desktop`: desktop launcher, over the AWT one of the engine, its display test and the executable JAR |
| [android](android) | Gradle application: Android launcher, over the one of the engine, compiled with the sources of `game` |
| [web](web) | Gradle application: the game in a web page, WebAssembly with a JavaScript build for older browsers, compiled with the sources of `game` by [TeaVM](https://teavm.org) |
| [editor](editor) | `swell-window-editor`: editor launcher of the game data (validate, serve, playtest), never shipped |
| [trailer](trailer/README.md) | The trailer of the game: the rig that records takes of the game played without a window (the `TakeRecorder` of the engine), the list of takes, the edit list drawn by `scripts/trailer.py` of the engine, and the music. The videos are made again, never committed |
| [website](website/AGENTS.md) | The player's manual, a static site (VitePress) built apart from the game, which does not need it |
| [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md) | LionEngine agent pack of the pinned revision: what a coding agent reads to use the engine API |

Checkstyle runs in every build with the [b3dgs-buildtools](https://github.com/b3dgs/b3dgs-buildtools)
rules and license header: in the Maven `validate` phase for `game`, `desktop` and
`editor`, and before the Gradle build for `android` and `web`. A violation fails the build.

[.mcp.json](.mcp.json) starts the editor agent server (`serve`), which needs the editor jar built first.

## Engine agent pack

Coding agents learn the engine API from the copy of the engine's
`docs/agent-pack` in [.claude/skills/lionengine](.claude/skills/lionengine/SKILL.md),
not from an engine checkout. It lists the tasks with their module, types and
example, the notes of each area and the public signatures of every module.
The copy belongs to the revision pinned in
[engine.env](scripts/engine.env). After changing that revision, refresh the copy. The script downloads only the pack, or reads it
from a checkout at the pinned revision with `--engine`.

```sh
python3 -I scripts/engine-pack.py
python3 -I scripts/engine-pack.py --check --engine ../lionengine
```

The documentation check compares the recorded revision with the pin, and the
build compares every file with the engine it installs.

## Android

Install Android SDK Platform 37.2, Build Tools 36.0.0 and platform-tools.
Set ANDROID_HOME or use android/local.properties. Connect an API 26+ device
or emulator. The engine's Java modules come from the local Maven repository
as above. Its Android launcher and frontends are source modules of the engine's
Gradle build, so the checkout made by `scripts/install-engine.sh` is needed as well. Only their Java and
icon resources are imported. The game has no network or storage permissions.

```sh
./android/gradlew -p android assembleDebug lintDebug
adb install -r android/build/outputs/apk/debug/swell-window-debug.apk
adb shell am start -n com.b3dgs.swellwindow/.android.GameActivity
```

Use android/gradlew.bat on Windows. Set `-PengineDir=/absolute/path/to/lionengine`
to change the checkout.

## Web

The page needs the checkout made by `scripts/install-engine.sh`, as Android does, and no other tool than the JDK.

```sh
./web/gradlew -p web webPage
python3 -m http.server 8080 -d web/build/web   # then open http://localhost:8080
python3 -I scripts/check-web.py                # runs the page in Chrome: it starts, draws and raises no error
```

The folder `web/build/web` is the whole game: any static server gives it, a file opened from the disk does not work.
The browser keeps the options and the saves, for its address. The sound starts at the first key or press, and the full screen is
the one of the browser. `?build=js` or `?build=wasm` chooses the build. The page is checked in Chrome
only: Safari, a phone and a gamepad are not tried. The website holds the game of main, at [b3dgs.github.io/swell-window/play/](https://b3dgs.github.io/swell-window/play/)
([website.yml](.github/workflows/website.yml)).

## Verify the initial scene

Run the game with `java -jar desktop/target/swell-window.jar`. Move the surfer
with the arrow keys or WASD; the mouse held on a place, or a thumb that slides anywhere, leads it. The scene plays sounds
(sea, waves, rain, wind, steps, strokes) and runs without a sound device. Escape goes back
from a screen, leaves the game from the menu as its Exit button does, and pauses a session, whose pause ends it.

The first scene check is [first-scene-check.json](game/src/test/resources/first-scene-check.json).
- Run `xvfb-run -a mvn -DscreenTest=true verify` on Linux.
  This checks window bounds, the regions of the first scene check (the road of
  the town at the bottom, sand over it, sea at the top, the share of water in the frame) and shutdown
  on an isolated screen.
- With Python 3, Pillow, adb and a dedicated unlocked emulator, run
  `python3 scripts/check-android.py` after assembling. It installs the APK
  and checks the focused display on launch and after returning from Home.
- [GitHub Actions](.github/workflows/build.yml) runs one of two builds, or none. The engine is
  installed once per run and cached by its revision. A pull request that changes only
  documents ([no-build-paths.txt](.github/no-build-paths.txt): what no build step reads)
  starts **no build**: [docs-check.yml](.github/workflows/docs-check.yml) checks it, as it
  checks every pull request. The **short** build, for every other pull request and for
  main after a merge, runs on Linux with JDK 21: compilation, checkstyle,
  headless tests, data checks, the Android compilation and the web page run in Chrome. Both builds send the
  [SonarCloud analysis](https://sonarcloud.io/summary/overall?id=b3dgs_swell-window)
  from Linux with JDK 21 when the secret `SONAR_TOKEN` is available (not for
  pull requests from forks): a failed quality gate fails the build. The **long** build
  adds JDK 25 on Linux, Windows with JDK 21, the screen test, Android lint and the
  emulator check, and packages the Windows and Linux applications with their own
  minimal Java 25 runtime ([package-desktop.py](scripts/package-desktop.py)) and the Android APK
  and bundle (the debug APK is for testing only) and the web page, in the jobs that built them;
  [check-apk.py](scripts/check-apk.py) refuses a package that holds a file that is
  not shipped. The job `generators` runs the tests of the asset generators
  (`scripts/test_generate_*.py`, with Pillow) in the long build and in a short one
  that changes a generator or its test. The long build runs when a path of
  [long-build-paths.txt](.github/long-build-paths.txt) changes, when the pull
  request has the label `full-build`, by hand, for a tag, and daily when main
  changed more than documents since the last long build. macOS is on demand only: run the build
  workflow by hand with the `macos` input now and then, for example before a
  release (its hosted runners are often unavailable). Its application and disk image
  come from the workflow [mac-run.yml](.github/workflows/mac-run.yml), by hand too. The `required` check passes when the
  planned build passed. Require the checks `required` and `docs` on main; the packaging of the
  applications and the APK is in the long build, not in separate workflows.

## Make it your own

1. Run `python3 -I scripts/rename-project.py <name> <package> "<Title>" [--repository OWNER/REPO]`
   (for example `stellar-rush com.example.stellar "Stellar Rush"`). It renames the Maven
   coordinates, modules and JARs, Java packages and source paths, Gradle namespace, application
   ID and root project, manifest label, strings title, workflows, badges and the SonarCloud
   organization and project key (`OWNER` and `OWNER_REPO`, as SonarCloud names an imported
   repository). Replace the icon by hand: `desktop/src/main/package/icon.png` (Linux),
   `icon.ico` (Windows) and `icon.icns` (macOS) for the desktop application, each with its provenance entry, and the
   `android:icon` of the manifest for Android.
2. Describe the first scene in [docs/game.md](docs/game.md). Edit
   [FirstScene.java](game/src/main/java/com/b3dgs/swellwindow/scene/FirstScene.java) to update state
   and draw;
   [Game.java](game/src/main/java/com/b3dgs/swellwindow/Game.java) holds the update rate, and
   the options and the scene the launchers of the engine take: window, storage, gamepads. Keep what only one platform needs in
   [Desktop](desktop/src/main/java/com/b3dgs/swellwindow/desktop/Desktop.java) and
   [GameActivity](android/src/main/java/com/b3dgs/swellwindow/android/GameActivity.java).
3. Adapt [AGENTS.md](AGENTS.md), module guidance and the six shared skills.
   Keep the lionengine skill as copied: it is the engine's own description.
   Replace the first scene check game/src/test/resources/first-scene-check.json (see docs/game.md).
   Review the [GPL license](LICENSE) before distributing a derivative.

## The player's manual

The manual is in [website](website/AGENTS.md): Markdown pages, English first and a folder for each other language of the
game. Node.js 22 builds it.

```sh
python3 -I scripts/check-website.py   # pages, links, pictures and translations
cd website && npm ci && npm run build && npm run test:smoke
```

[website.yml](.github/workflows/website.yml) checks and builds it on a pull request that changes it, and deploys it to
GitHub Pages from main. The owner enables it once: Settings, Pages, source "GitHub Actions".

## Optional workflows

The macOS run and the desktop startup benchmark are manual diagnostics. The macOS run builds and tests the game on a Mac
with Apple silicon and on an Intel one, makes its application and its disk image with their own Java 25 runtime, starts
each launcher and saves a screenshot of it. A hosted Mac has no graphics card: OpenGL runs there on the software
renderer of macOS, so the run says nothing about the speed or the drivers of a real Mac. Nothing is signed.
The benchmark measures time until AWT reports a visible window, sampled at
100 ms intervals. The agent decision packet workflow
produces a review artifact without publishing a site or posting to an issue.

Once the checks `required` and `docs` pass, the merge workflow squash-merges a
same-repository `codex/`, `claude/` or `packet/` branch targeting main, opened by
an account of its list. A pull request of anyone else, of a fork or a draft is
never merged by itself. A repository admin can also start the workflow by hand;
branch updates are manual. The repository must allow workflow writes and squash
merges.
