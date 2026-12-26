# The coast, its spots and who comes to them

Owner, 2026-12-26: "review the beach map to include a "center" spot (like the one close to the local city), and add few spot
around whose are less crowded; so increase the whole map area (and the idea is to prepare the game to add new spots,
chooseable from a map, but later)". Every value below is `PROPOSED`.

## The coast

One continuous coast of 17 banks of 375 m, 6375 m, where the beach had seven, 2625 m. The surfer walks (48 m/s) or paddles
all of it: from the town to a spot beside it in 40 seconds, to a far one in under a minute. The hint "The beach ends here" and
the current that brings back stay at the two ends of the coast only.

| Spot ([Spot](../../../../game/src/main/java/com/b3dgs/swellwindow/beach/Spot.java)) | Banks | From, to (m) | Fame | What shows it |
|---|---|---|---|---|
| `STREAM`, the stream | 2 | 0, 750 | 0.2 | bare dunes with fences, the stream at its end |
| `PINES`, the pines | 2 | 1125, 1875 | 0.4 | a wood of pines along the dune |
| `TOWN`, the town | 5 | 2250, 4125 | 1 | the sea front |
| `DUNES`, the dunes | 2 | 4500, 5250 | 0.4 | dunes with fences |
| `BUNKERS`, the bunkers | 2 | 5625, 6375 | 0.2 | dunes with fences, the bunkers at its start |

- Between two spots a [Landmark](../../../../game/src/main/java/com/b3dgs/swellwindow/beach/Landmark.java) takes one bank: the
  mouth of a stream, a groyne of rocks on each side of the town, the bunkers fallen from the dune. The bar in front of it is
  straight, so its waves close out: over a year of slots none of them opened (0 of 4548). It has no peak, and changes nothing on
  the banks beside it.
- A spot has the key of its name (`spot.town`), its banks, its stretch, its start and its fame: what a map of the spots needs.
- The town has the first five banks of the former beach and the dunes its last two, with the same days, so a game in progress
  keeps the banks it knows. The session starts in the middle of the town, where it did. A save tells no place, so its version
  does not change, and an older save starts at the town.
- The waves are followed on three banks on each side of the surfer only (`WAVE_UNITS`): a longer coast costs nothing more.

![The town](town-spot.png)
![The groyne between the pines and the town](between-groyne.png)
![The stream between the stream spot and the pines](between-stream.png)
![The bunkers](between-bunkers.png)
![A quiet spot, the pines](quiet-spot-pines.png)

### The sea front

The wall is 86 m from the shoreline (`CoastTuning.WALL`), beyond the highest tide of a year (76 m). From the sea:
the wall, the paving with lamps, benches, trees, bicycles, kiosks and steps, then the road. On the sand: rows of huts, two
posts of lifeguards, racks of boards, boats, and a way of planks from each steps. A session starts at the foot of the steps of
the middle, 16 m of sand free on each side. The flag of a post is green under 0.9 m of breaking height, yellow under 1.8 m, red
from there. The wall and all the things stop nobody: the surfer walks over them. At the highest spring tides the water comes
to the huts.

## Who comes

[CrowdRule](../../../../game/src/main/java/com/b3dgs/swellwindow/crowd/CrowdRule.java), its numbers in `CrowdTuning`. The same
game, spot and time always give the same crowd. Nobody is drawn yet.

Surfers, from 0 to 10, the player left out, are the product of:

| What | Values |
|---|---|
| Fame of the spot | 1 the town, 0.4 beside it, 0.2 at the ends |
| Season | winter 0.6, spring 0.85, summer 1, autumn 0.9 |
| Day | week end and holiday 1; July and August 0.9; work day 0.55, 0.8 from 17 h; the best waves make up for 60 % of what is missing |
| Hour | 0 before 5.5 h and from 21 h; 0.4 at 6.5 h, 0.95 at 10 h, 0.75 at 12.5 h, 1 at 16 h, 0.55 at 19.5 h |
| Height of the break | nobody under 0.4 m and over 4 m, all from 0.7 to 2.4 m |
| Quality of the best bank of the spot | 0.2 when the wind spoils it, 0.55 when clean but closed out, up to 1 from a rating of 0.65 |
| Luck of the day | a quarter more or less, and 0.7 surfer |

- Holidays: 1 January, 1 and 8 May, 14 July, 15 August, 1 and 11 November, 25 December.
- Mean skill, from 0 to 0.95: 0.3 at the town, up to 0.2 more at a quiet spot, 0.25 more on the best waves, 0.3 more from 0.9 to
  2.2 m, since the beginners stay on the sand. The surfers of the next batch are to be drawn around it.
- `Crowd.isShow()`: three surfers or more, of a mean skill of 0.6, on waves of a quality of 0.5. It is 20 afternoons a year at
  the town: when a photographer comes.
- `CrowdRule.expect(forecast, spot)` and `CrowdLevel` (nobody, one or two, up to 5, up to 8, more) are what a calendar can show:
  from the forecast alone, since the banks are never forecast (REQ-10), and without the luck. No screen shows it yet.

Bathers, from 0 to 40, on the sand and in the water, at the town in June, July and August only: the product of the day (work day
of June 0.4, of the holidays 0.75), the hour (0.15 at 10 h, 0.35 at 12 h, 0.95 to 1 from 14 to 18 h, 0.45 at 18.5 h, 0.1 at 20 h),
the air (none at 17 °C, all at 23), the water (none at 15 °C, all at 19), the wind (all to 12 knots, none at 24) and the fog; none in
the rain. Their mean over a summer is 3 at 10 h, 8 at 12 h, 27 at 16 h, 9 at 19 h.

### Some dates

The game of the measures (`CAREER_SEED`), first year. In a cell: surfers (their mean skill) / bathers of the town; then the
surfers of two other spots at 15 h. The sea and the sky are those of the afternoon.

| Date | Break, wind, air/water | 7 h | 10.5 h | 15 h | 18.5 h | Pines | Stream |
|---|---|---|---|---|---|---|---|
| 15/1 work day | 3.6 m, 21 kn, 13/13 °C | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 0 | 0 |
| 15/4 work day | 2.0 m, 5 kn, 20/13 °C | 1 (0.32) / 0 | 1 (0.46) / 0 | 8 (0.83) / 0 | 8 (0.85) / 0 | 3 | 1 |
| 5/5 week end | 1.1 m, 1 kn, 21/15 °C | 3 (0.33) / 0 | 9 (0.57) / 0 | 6 (0.36) / 0 | 8 (0.55) / 0 | 2 | 1 |
| 2/6 week end | 1.9 m, 7 kn, 24/17 °C | 6 (0.83) / 0 | 6 (0.57) / 3 | 10 (0.76) / 15 | 6 (0.65) / 7 | 3 | 1 |
| 21/6 work day | 1.2 m, 8 kn, 26/19 °C | 3 (0.67) / 0 | 2 (0.46) / 2 | 1 (0.34) / 15 | 1 (0.31) / 7 | 1 | 0 |
| 15/7 week end | flat, 15 kn, 24/20 °C | 0 / 0 | 0 / 8 | 0 / 33 | 0 / 15 | 0 | 0 |
| 29/7 week end | 1.0 m, 5 kn, 26/21 °C | 3 (0.38) / 0 | 5 (0.37) / 5 | 4 (0.31) / 40 | 7 (0.56) / 19 | 2 | 0 |
| 15/8 holiday | 1.0 m, 9 kn, 23/22 °C | 3 (0.47) / 0 | 4 (0.32) / 6 | 1 (0.31) / 34 | 1 (0.30) / 15 | 0 | 1 |
| 20/9 work day | 1.9 m, 5 kn, 21/21 °C | 3 (0.78) / 0 | 6 (0.76) / 0 | 3 (0.57) / 0 | 3 (0.57) / 0 | 2 | 1 |
| 7/11 week end | 2.2 m, 9 kn, 16/19 °C | 5 (0.85) / 0 | 9 (0.85) / 0 | 9 (0.85) / 0 | 8 (0.84) / 0 | 4 | 1 |
| 25/12 week end | 1.0 m, 23 kn, 13/15 °C, rain | 0 / 0 | 0 / 0 | 0 / 0 | 0 / 0 | 1 | 0 |

Over the 360 afternoons (15 h) of that year, the number of days with 0, 1, 2 ... 10 surfers:

| Spot | 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Town | 148 | 73 | 58 | 32 | 15 | 12 | 7 | 7 | 5 | 1 | 2 |
| Dunes | 221 | 89 | 24 | 22 | 4 | 0 | 0 | 0 | 0 | 0 | 0 |
| Pines | 207 | 104 | 31 | 12 | 5 | 1 | 0 | 0 | 0 | 0 | 0 |
| Bunkers | 283 | 68 | 8 | 1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| Stream | 282 | 70 | 8 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |

## TO BE DEFINED

- The names of the spots (the six languages have proposals), and whether a name shows when the surfer comes to a spot.
- The number of surfers on an ordinary day: the town is empty on 148 afternoons of 360: 77 flat, 42 too big, 24 blown out by the wind.
- Whether the wall, the huts and the rocks should stop the surfer.
- When the map of the spots comes, whether a far spot takes time, money or energy to go to.
