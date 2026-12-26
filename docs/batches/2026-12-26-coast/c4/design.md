# The bathers of the town and the photographers

Owner, 2026-12-26: "when sessions are nice with skilled surfers, add photographer on the beach taking photo of them (just there
as misc objects)"; "on "center" spot, add also random bathers (only during summer), crowed at usual time (14h-18h), less on
morning and after 18h". Every value below is `PROPOSED`; the numbers are in
[LifePeopleTuning](../../../../game/src/main/java/com/b3dgs/swellwindow/life/LifePeopleTuning.java). The two are things of the
life of the beach (REQ-12): they stop nobody, have no sound, and change nothing of the waves, of the energy nor of a ride.

## The bathers

[CrowdRule](../../../../game/src/main/java/com/b3dgs/swellwindow/crowd/CrowdRule.java) says how many there are, from 0 to 40, at
the town in June, July and August. The hour is asked again every 5 minutes of the clock of the session, so they come through the
morning and leave after 18 h, one after another, by the planks at 240 m on each side of the start.

- They settle by groups of one or two adults, each on a towel, with up to two children in about two groups of five; two groups
  of three have a parasol. A day always has the same groups at the same places alongshore, those close to the middle and to the
  lifeguards first.
- Where: up to 312 m on each side of the middle of the town, on the sand between 54 m from the shoreline on the land side and the
  water, never within 48 m of the start of a session, nor on the planks, nor on the post of the lifeguards.
- The tide: a group stays 8 m away from the water (21 m with children, who dig ahead of the towels). When the water comes the
  group goes back, and leaves when there is no sand left. At the highest tides nobody is there: 19 of 89 summer afternoons.
- What they do: lie on the back or on the front, sit, read, dig a castle, walk, wade and swim. About a quarter of the adults and
  half of the children are in the water when a session starts; they stay there from 25 to 70 seconds.
- In the water: the feet in it, up to 7 m from its edge, anywhere but within 24 m of the start. Only the adults of the side of
  the lifeguards swim, within 65 m of the flag and 21 m of the edge. Under the red flag (1.8 m of breaking height) nobody swims.
- The surfer walks through them, drawn over them. They are drawn over the foam that reaches them.
- The gulls: none stands within 22 m of a bather when a slot starts, and a bather that comes within 11 m makes them fly.

![A summer afternoon](summer-afternoon.png)
![A summer morning](summer-morning.png)
![A winter day](winter-day.png)
![Bathers in the shallow water, from the sea](bathers-in-the-water.png)

## The photographers

A photographer is on the sand of a spot, any of the five, when `Crowd.isShow()` says the session is worth it: three surfers or
more, of a mean skill of 0.6, on waves of a quality of 0.5. In three of ten of these sessions there are two of them.

- It stands 35 m beside the start of the spot, 18 m from the water, behind a long lens on its tripod, its bag beside it. It
  follows the sea slowly, takes one to three pictures in a row every 2.5 to 8 seconds, a small glint and a camera that jumps
  back, and sometimes looks over its camera.
- It comes on its feet when the session becomes worth it, and then stays until the end of the slot. It goes back when the water
  is 6 m away, and leaves when there is no sand.
- How often: over the first year of the game of the measures, the town has one at the start of 68 slots of 1440, on 53 days of
  360: one day in seven, and more for who picks the good days, as the calendar lets a player do. What makes it
  rarer or more common is `SHOW_SURFERS`, `SHOW_SKILL` and `SHOW_QUALITY` of
  [CrowdTuning](../../../../game/src/main/java/com/b3dgs/swellwindow/crowd/CrowdTuning.java).

![A photographer at the town](photographer.png)
![A photographer takes a picture, from the sea](photographer-shot.png)

## Cost

One sheet for all the bathers and their things, one for the photographers. The town with 36 bathers in the view, on the machine
of the batch: a step takes 8.0 to 10.4 µs in place of 6.2 to 7.3, a frame 140 to 143 µs in place of 134 to 137, with 80 drawings more
than 1482.

## TO BE DEFINED

- If the bathers and the photographers have a sound: voices, children, the click of a camera.
- If a picture of the surfer's own ride by the photographer is ever given to the player.
- If something should show at the highest tides, when the sand of the town is under the water.
