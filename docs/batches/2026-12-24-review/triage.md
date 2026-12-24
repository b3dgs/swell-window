# Triage of the review

What the orchestrator marked for this run, from the three files of findings. The owner asked to "fix everything with
recommended choice": a finding is left out only when it is large, or when it changes a rule the owner decided.

## The code (`findings/code.md`)

- F1: C01, C02, C04, C05, C06, C07, C08, C09, C12, C13, C14, C16, C17, C18, C19, C20, C22, C24, C25 (first half),
  C26 (after the others, behaviour unchanged).
- F3, since they change what a player meets and the design: C03, C10, C11, C15.
- F4: C21.
- Report only: C23 (little gain after C04), C27 (large, the start on both platforms).

## The pictures and the sounds (`findings/assets.md`)

- F2, by the generators alone: P02, P03 (the shapes), P04, P05, P06 (the shadows and the line of water), P08, P10,
  P13, P15, P16, P20 (the 12 files never loaded and the provenance), P22, S07, and the new sounds of S01 to S04. The
  foam of the sea keeps its look, as the owner asked ("foam is great").
- F3, with Java or the texts, after F1 and F2: P01 (only the two ends of a foam and the lone squares), P03 (the
  drawings laid by the code), P06 (the ring of the feet), P07, P12, P14, P19, S01, S02, S03, S04, S06.
- Questions for the owner: P09 (the boards in the front view), P11 (the leash seen), P17 (shadows that follow the
  hour), P21 (the icons made again), P18 and S05 (a balance to see and hear), the border tiles of P20.

## The game played (`findings/play.md`)

- F3a, what the game tells: P1, P2, P3, P4, P5, P6, P7, P8, P9, P10 (a session of less than a minute gives the day
  back), P12, R2 (the words), R3, R4 (the ring shows the open wave), and from the code C10 and C15, from the pictures
  P19 (the degree sign).
- F3b, the options and the aids: A1, A2, A3 (the volume, then the language), A4, A5, A6 (the mouse alone; the page of
  the keys is a question), P11, and from the pictures P07.
- F3c, the progress and the rest: M1 with M8 (and C03: the same finding), M2 with M3, M9 if time is left, C11, and
  from the pictures and the sounds P01, P03, P06, P12, P14, S01, S02, S03, S04, S06.
- Questions for the owner, recorded in `docs/game.md` by F3c: R6 (the pay), M4, M5, M6, M7, M10, M11, A6 (a page to
  change the keys), A7 (the rows on a phone, to measure on a device first).

## Carried from F1 and F2 to the polish

- F3a also takes what F1 had ready and could not finish without a playtest or a resource: C04 and C19 (commits
  `fdf8fdd` and `c3f860a` of the local branch `f1-held-c04-c19`, with the playtest edits its report gives), and C09
  (`GAMEPAD_B` on `quit` in `input/controls.json`).
- F3c takes `assets-fixed/for-f3.md`: the ten new sounds to load and play, the drawings of the wind and of the
  seaweed to lay, the ring of the feet, the colour of the stringer.
- F4: the names of the tuning classes split by F1 (C26) in `docs/game.md`; the step of `check-android.py` for C02 is
  a script, for the owner to ask.
