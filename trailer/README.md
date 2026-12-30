# The trailer

The trailer of Swell Window is made of the game itself: takes played by script and recorded frame by frame at the
logical size of the game (1280 by 720, 60 frames a second), a music composed for it, and an edit that lays the takes
on the beats of the music. Nothing is drawn nor filmed by hand, so a fix is a line changed and a build.

```text
trailer/
  takes.json        the takes: the session (hour, sky, board, swell, wind...), the script played, the steps recorded
  edit.json         the trailer shot by shot, for scripts/trailer.py of the engine
  music/compose.py  the music, note by note; writes music/music.wav and music/cues.json (the times of the bars)
  music/music.flac  the music as composed, without loss
  src/trailer/      the rig: the game stepped without a window, each step given to the TakeRecorder of the engine
  tools/shoot.py    records takes (or scouts them: marks only, no picture)
  tools/frames.py, review.py, sheet.py, rides.py   look at takes and marks
  tools/catalogue.py  writes TAKES.md: every take, what it holds, the shots that use it, the spares
  clips/            the recorded takes, made by shoot.py: the video and the sound are not committed, the marks are
  scout/            marks and pictures of the scouting runs (not committed)
  out/              the trailer (not committed)
```

## What it needs

The game built once (`mvn -B -q -DskipTests package` at the root, with the engine installed as the README of the
repository says), ffmpeg, FluidSynth with the FluidR3 GM sound font (`fluidsynth`, `fluid-soundfont-gm`), and Python 3
with numpy, scipy and Pillow.

## A take

A take is a session of the game played by the rig, always the same for the same line of `takes.json`: the game is
stepped at 1/60 s with a fixed seed, the robot of the tests of the game surfs, and the steps `from`..`to` are recorded.

```sh
python3 trailer/tools/shoot.py ride-day-front          # record one take again (only when its line changed)
python3 trailer/tools/shoot.py 'look-*' --force        # record a family again
python3 trailer/tools/shoot.py --all --jobs 3          # record all that changed
python3 trailer/tools/shoot.py ride-day-front --scout  # play it without picture: scout/<id>.tsv, its marks
```

Each take leaves `clips/<id>.mkv` (lossless), `clips/<id>.wav` (the sound of the game) and `clips/<id>.tsv`:
the step of each ride, manoeuvre, wave passed, cry of another surfer, view and screen. Those steps are
what `edit.json` points at.

To find a new moment: add a take with a long window, scout it, read its marks (`tools/rides.py scout/<id>.tsv`),
then set `from` and `to` around the moment and record. `tools/frames.py out.png <take>:<step>...` shows chosen steps
of recorded takes on one sheet, `tools/review.py out.png <seconds> <take>...` a take every few seconds.

The arguments of a take (`args`) are those of a quick session: `slot` (DAWN, MORNING, AFTERNOON, EVENING), `hour`
(moves the clock of the session to another light: 6.0 dawn, 7.0 sunrise, 9.5 to 16 day, 17.5 gold, 18.5 copper,
19.5 dusk), `sky` (CLEAR, FOG, HAZE_SEA, HAZE_LAND, HAZE_BOTH, RAIN_LIGHT, RAIN_STEADY), `board`, `level`, `height`,
`period`, `direction`, `wind`, `windfrom` (180: from the land), `tide`, `water`, `rideview` (ABOVE or FRONT),
`difficulty`, `hints` (off: no help text). A take with `"scenario": "menu"` starts at the menu, with a career of
`career` sessions already surfed.

The words of a script: `play:N` the robot surfs N steps, `foam:N:x` and `swell:N:x` it rides the foam or the swell,
`move:x:y:N` holds a direction, `view` `far` `near` pulse those actions with the next step, `w:N` waits, a key name
(`UP DOWN LEFT RIGHT ENTER ESCAPE SPACE`) presses it, `c:<id>` clicks the area of a screen (`areas` writes the ids of
the screen shown to the marks), `snap:name` saves a picture, `mark:name` writes a mark.

## The music

`python3 trailer/music/compose.py` writes the music again (20 seconds), as `music/music.wav`; `music/music.flac` is
that file, kept so that the trailer is built without FluidSynth. The sections, chords, notes and levels are
plain lists at the top of the file; `music/cues.json` gives the edit the length of a beat (34 frames) and the bars of
the sections: dawn, walk, build, ride, trouble, days, home, ring.

## The edit

`edit.json` is the edit list of `scripts/trailer.py` of the engine, which draws the trailer: its keys are described at
the top of that script, and the order of the work in `docs/trailer.md` of the engine. The shots are placed on the bars
of the music (`"at": "b21+4"`), so the cuts stay on the music whatever is changed. `step` is the step of the take where
a shot starts; `hit` with `hit_at` instead puts a step of the marks (a manoeuvre, a fall) on a time of the trailer.

The engine is the checkout the build of the game uses (`../lionengine` next to the repository by default):

```sh
ffmpeg -i trailer/music/music.flac trailer/music/music.wav   # once, or compose.py: the tool reads a WAV file
python3 -I ../lionengine/scripts/trailer.py trailer/edit.json --plan                  # the shots with their times
python3 -I ../lionengine/scripts/trailer.py trailer/edit.json trailer/out/sheet.png --proof   # one picture per shot
python3 -I ../lionengine/scripts/trailer.py trailer/edit.json trailer/out --stills 9.9,b21    # pictures at these times
python3 -I ../lionengine/scripts/trailer.py trailer/edit.json trailer/out/part.mp4 --from 28 --to 40   # a part
python3 -I ../lionengine/scripts/trailer.py trailer/edit.json trailer/out/swell-window-trailer.mp4     # all of it
```

The tool mixes the music and the sound of the takes, and brings the whole to the loudness and the ceiling of `sound`
in `edit.json`.

## Common fixes

| To change | Do |
|-----------|----|
| The words of a caption, the length or the order of shots | `edit.json`, then build |
| The moment of a shot | its `step` or `hit` in `edit.json` (steps of the marks), then build |
| The light, the sky, the board or the swell of a shot | the `args` of its take in `takes.json`, scout, record, build |
| A screen of the game that changed | record its take again (`prepare`, `quick-setup`, `sumup`, `options`, `menu-title`) |
| The game changed its rules | build the game, `shoot.py --all --force`, check the steps of `edit.json` against the marks |
| A note, a chord, a level of the music | `music/compose.py`, run it, build |
