#!/usr/bin/env python3
"""Generates the images of the ride of Swell Window: the surfer from the wait in the lineup to the fall, the wake of the
board, and the icons of the manoeuvres.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-ride.py                     write the game resources
    python3 -I game/src/assets/generate-ride.py --check             check them: same bytes twice, and as committed
    python3 -I game/src/assets/generate-ride.py --preview <folder>  write the review pictures: sheet, icons, on-wave
    python3 -I game/src/assets/generate-ride.py --output <folder>   write the outputs under another folder

Writes the files of ride/ with its provenance.json into game/src/main/resources/com/b3dgs/swellwindow/. Everything is
drawn here from fixed seeds: no font file, no third-party material, no generative model, so the images share the license
of the repository. The surfer, its board, its colors and the way they are lit are those of generate-assets.py, and the
icons are made as those of generate-ui.py: both are loaded from their paths, so a change there changes the ride too.

Layout of ride/surfer-ride.png, 23 columns by 8 rows of cells of 48 pixels, the pivot in the middle, transparent, the
surfer seen from straight above. A row a direction, in the order of Facing: right, up_right, up (the ocean), up_left,
left, down_left, down, down_right. In a row:
    columns  0 to  1  sit       2 frames  a loop: sitting on the tail of the board, the legs in the water, a slow bob
    columns  2 to  3  turn      2 frames  once: a hand sweeps the water, the nose comes round, then lying down
    columns  4 to  7  popup     4 frames  once: pushing on the hands, the feet coming under, the crouch, standing up
    columns  8 to  9  ride      2 frames  a loop: standing, the left foot forward, the knees bent, the arms out
    columns 10 to 11  low       2 frames  a loop: low on the board, a hand along the wave: a bottom turn, the tube
    columns 12 to 13  lean-in   2 frames  a loop: carving to the right of the way it goes, the side of the toes
    columns 14 to 15  lean-out  2 frames  a loop: carving to the left of the way it goes, the side of the heels
    columns 16 to 17  top       2 frames  once: the snap at the lip, the board across, then further round
    columns 18 to 19  air       2 frames  once: off the water, the shadow under
    columns 20 to 22  fall      3 frames  once: thrown off, the board flying away, the splash; tumble of
                                          sprites/surfer.png comes after it
On a wave that comes down the screen, a surfer who goes right turns to the crest with lean-out and to the shore with
lean-in; one who goes left does the opposite. A lean has the rail of its side in the water, a hand touching it, and the
spray on the other side. The snap turns the nose down the screen in every direction, so to the right of a surfer who
goes right and to the left of one who goes left, and throws its spray over the lip; to the right for up and down.
The middle of the board is a pixel behind the pivot, as in the poses lying of sprites/surfer.png, but sitting, where it
is in front, and falling. Everything is lit from the left of the screen: the game must not turn the cells.
What is under water, the shadows and the mist of the spray are translucent (SUNK_COLORS of generate-assets.py and
EXTRA_COLORS), everything else is opaque.
ride/surfer-ride.json is the sheet definition file of the engine (lionengine.sheet), its animations
<animation>_<direction> (lean-in_up_right).

Layout of ride/wake.png, 8 columns by 10 rows of cells of 32 pixels, the pivot in the middle, transparent:
    rows 0 to 7  the trail of the board, a row a direction in the same order, the way the board goes: columns 0 to 3 the
                 piece trail-1, 4 to 7 the piece trail-2, each 4 frames, from fresh to the last lines of foam
    row  8       the spray of a turn to the left and to the right of the screen, 4 frames each
    row  9       the same up and down
Any two pieces of a direction chain: the game lays them 16 pixels apart on the axis of a main direction, 12 pixels on
both axes of a diagonal, the first one 12 pixels behind the pivot of the surfer, the two pieces in turns, and lets each
one fade where it is. They never overlap, for their film is translucent. The spray leaves from a foot 8 pixels from the
pivot, on the side opposite to the one it is thrown to: place that foot on the rail.
ride/wake.json is its sheet definition: trail-1_<direction>, trail-2_<direction>, spray_<side>, played once.

ride/manoeuvres.png, 288 by 32: 9 icons of 32 pixels side by side, in the order of MANOEUVRES. ride/manoeuvres-16.png,
144 by 16: the same ones at 16 pixels. Their definitions, ride/manoeuvres.json and ride/manoeuvres-16.json, name each
cell as an animation of one frame: take-off, bottom-turn, cutback, carve, snap, floater, tube, aerial, kick-out.
"""
import argparse
import functools
import importlib.util
import math
from pathlib import Path
import sys
import tempfile

sys.dont_write_bytecode = True

try:
    import PIL
    from PIL import Image
except ImportError:
    sys.exit("Pillow is missing: python3 -m pip install pillow")

ROOT = Path(__file__).resolve().parents[3]
RESOURCES = ROOT / "game/src/main/resources/com/b3dgs/swellwindow"
SCRIPT = "game/src/assets/generate-ride.py"
FOLDER = "ride/"


def load(name):
    """Another generator of this folder, loaded as a module."""
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), ROOT / f"game/src/assets/{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


# The surfer, its board and the water; the canvas and the letters of the icons.
ASSETS, UI = load("generate-assets"), load("generate-ui")
CELL, PIVOT, DIRECTIONS, BARE = ASSETS.SURFER_CELL, ASSETS.PIVOT, ASSETS.DIRECTIONS, ASSETS.BARE
CLEAR = (0, 0, 0, 0)
# The translucent colors added to those of the surfer: the shadow on the water, the mist of the spray, the film of foam.
EXTRA_COLORS = {"a": (18, 64, 114, 110), "g": (224, 240, 241, 150), "G": (188, 223, 224, 110)}
COLORS = {**{letter: color + (255,) for letter, color in ASSETS.SURFER_COLORS.items()}, **ASSETS.SUNK_COLORS,
          **EXTRA_COLORS}
# What a shadow makes of the deck.
SHADED = {"c": "C", "w": "W", "W": "W", "C": "C", "k": "k"}

# --------------------------------------------------------------------------------------------------------- rider


class Rider(ASSETS.Figure):
    """The surfer of generate-assets.py with what a ride needs more: a body seen from the side it turns to, its shadow,
    a rail in the water and the spray."""

    def __init__(self, forward):
        super().__init__(forward)
        self.under, self.height = None, 0

    def torso(self, middle, halves, top, axis):
        """The body in its wetsuit, from the chest to the back, the way the chest is turned to."""
        self.shade(self.profile(halves, middle, top, axis), "Nnd")

    def rise(self, height):
        """What is drawn from here on is above the water: it casts a shadow on what is before."""
        self.land()
        self.under, self.cells, self.height = self.cells, {}, height

    def land(self):
        """Puts what is above the water over its shadow, that falls away from the light."""
        if self.under is None:
            return
        above, self.cells, self.under = self.cells, self.under, None
        right, down = (round(-part * self.height) for part in ASSETS.LIGHT)
        for x, y in above:
            if above[x, y] in "fFg":
                continue
            place = x + right, y + down
            self.cells[place] = SHADED.get(self.cells.get(place), "a")
        self.cells.update(above)

    def dip(self, middle, axis, side, limit):
        """The rail on a side of a line along the board is in the water."""
        length = math.sqrt(axis[0] ** 2 + axis[1] ** 2)
        for place, color in self.cells.items():
            x, y = self.seen(*place)
            if ((x - middle[0]) * axis[1] - (y - middle[1]) * axis[0]) / length * side > limit:
                self.cells[place] = ASSETS.SUNK.get(color, color)

    def sunk(self, joints):
        """A limb that hangs in the water."""
        cells, self.cells = self.cells, {}
        self.limb(joints, BARE)
        self.cells = {**{place: "u" for place in self.cells}, **cells}

    def fan(self, rail, way, reach, seed):
        """A fan of spray thrown from a line, the rail: white at its foot, then streaks and mist, then drops. The first
        place of the rail throws it the farthest."""
        rng, own, self.cells = ASSETS.Rng(seed), self.cells, {}
        (x, y), (to_x, to_y) = rail
        streaks, whole, mist = 8, [], []
        for index in range(streaks):
            part = index / (streaks - 1)
            foot = x + (to_x - x) * part, y + (to_y - y) * part
            ahead, up = way[0] + (to_x - x) * (part - 0.3) * 0.06, way[1] + (to_y - y) * (part - 0.3) * 0.06
            length = math.sqrt(ahead * ahead + up * up)
            ahead, up = ahead / length, up / length
            far = reach * (1 - 0.55 * part) * (0.72 + 0.28 * ((index + seed) % 2)) + rng.between(-1, 1)
            while max(abs(part + 0.5) for part in self.turned(foot[0] + ahead * far, foot[1] + up * far)) > PIVOT - 2.5:
                far -= 0.5
            start, middle, end = self.path([(foot[0] + ahead * far * at, foot[1] + up * far * at)
                                            for at in (0, 0.5, 0.75)])
            whole.append((start, middle))
            mist.append((middle, end))
            self.dots([(foot[0] + ahead * far * at, foot[1] + up * far * at) for at in (0.85, 1.0)])
        for place in ASSETS.around(mist, 1.1):
            self.cells.setdefault(place, "g")
        self.shade(ASSETS.around(whole, 1.1), "ffF")
        self.cells.update(own)

    def dots(self, places, color="f"):
        """Drops, a pixel each."""
        for place in self.path(places):
            self.cells.setdefault(place, color)

    def burst(self, seed, ways, far, sizes, drops):
        """The heaps of white water of a splash."""
        rng = ASSETS.Rng(seed)
        self.foam(rng, 0, [self.turned(*way) for way in ways], far, sizes)
        self.drops(rng, drops)


# --------------------------------------------------------------------------------------------------------- poses

# The body seen from above when its chest is turned to the side of the board: half widths from the chest to the
# back; crouched, it is shorter across and deeper.
SIDE, CROUCH, BALL = (4, 6, 7, 7, 7, 6, 4), (3, 5, 6, 6, 6, 6, 5, 5, 3), (3, 5, 6, 6, 6, 6, 5, 4)
# The way the chest of a surfer with the left foot forward is turned: to the right, open to the front.
OPEN = (4, 3)


def limbs(*joints, bare=BARE):
    """Limbs from joint to joint."""
    return tuple(("limb", places, bare) for places in joints)


def astride(nose, ring, left, right, *water, axis=(0, 1)):
    """Sitting on the tail: the board in front, its tail under, the legs in the water on both sides, the hands on it."""
    return (("ring", (0, -2), *ring), *water, ("board", (0, nose), axis, ASSETS.BOARD), ("sink", -5, -1),
            ("sunk", ((-6.5, 2.5), (-11.5, 0.5), (-11.5, -6.5))), ("sunk", ((6.5, 2.5), (11.5, 0.5), (11.5, -6.5))),
            *limbs(((-3.5, -1.5), (-9.5, 2.5)), ((3.5, -1.5), (9.5, 2.5)), bare=0.0),
            ("torso", (0, 0), (5, 7, 7, 7, 6, 5), 3, (0, 1)), *limbs(left, right),
            ("zip", (-0.5, -1.5), (-0.5, -2.5)), ("head", (0, 2)))


# A regular stance: the left foot forward, the feet across the board, the knees bent over the toes.
FEET = (((-2.5, 2.5), (2.5, 5.5), (0.5, 9.5)), ((-2.5, -3.5), (2.5, -7.5), (0.5, -11.5)))
# The arms of that stance: out over the nose and over the tail, and a little lower.
OUT = (((0.5, 4.5), (5.5, 8.5), (10.5, 12.5)), ((-2.5, -5.5), (-7.5, -8.5), (-11.5, -12.5)))
LOWER = (((0.5, 4.5), (6.5, 7.5), (11.5, 10.5)), ((-2.5, -5.5), (-8.5, -6.5), (-12.5, -10.5)))


def upright(arms, *water, feet=FEET, body=SIDE, at=(-1, 0), chest=OPEN, head=(1, 1), height=3):
    """Standing on the board, along the way it goes: the arms, the water, the feet, then the body, crouched or not."""
    return (*water, ("board", (0, -1), (0, 1), ASSETS.BOARD), ("rise", height), *limbs(*feet),
            ("torso", at, body, 3, chest), *limbs(*arms), ("head", head))


def leaning(side, body, head, front, behind, *water):
    """Carving to a side: that rail in the water, the body over it, the spray of the other side behind."""
    board = (-side, -1)
    return (*water, ("board", board, (0, 1), ASSETS.BOARD), ("dip", board, (0, 1), side, 3.5),
            ("rise", 2), *limbs(((3 * side, 5.5), (-1.5 * side, 7.5)), ((3 * side, -5.5), (-1.5 * side, -8.5))),
            ("torso", body, SIDE, 3, OPEN), *limbs(front, behind), ("head", head))


def carving(side, step):
    """The two frames of a turn, the hand of the inside touching the water, then drawing a line in it."""
    front = ((side * 4 + 0.5, 4.5), (side * 5 + 0.5, 10.5), (side * 2 + 0.5, 15.5 - step))
    if side > 0:
        behind = ((3.5, -4.5), (9.5, -7.5), (14.5, -6.5 - step))
    else:
        behind = ((-5.5, -4.5), (-10.5, -6.5), (-15.5, -5.5 - step))
    trace = ("line", ((side * 16.5, -7.5), (side * 17.5, -11.5 - 2 * step), (side * 16.5, -14.5 - 2 * step)))
    return leaning(side, (3 * side, 0), (5 * side, 1), front, behind,
                   ("fan", ((-side * 6.5, -13.5), (-side * 8.5, -0.5 + 2 * step)), (-side, -0.4 - 0.4 * step), 15,
                    20 + 7 * step + side),
                   trace)


POSES = {
    "sit-up": astride(6, (15, 12, ".ff...ff..ff"), ((-6.5, 0.5), (-7.5, 4.5), (-3.5, 6.5)),
                      ((6.5, 0.5), (7.5, 4.5), (3.5, 6.5))),
    "sit-down": astride(5, (17, 14, "f..ff..ff..f"), ((-6.5, 0.5), (-8.5, 3.5), (-4.5, 6.5)),
                        ((6.5, 0.5), (8.5, 3.5), (4.5, 6.5))),
    # A hand sweeps the water to bring the nose round, then the chest is down and the other hand pulls.
    "swing": astride(5, (17, 14, ".........ff."), ((-6.5, 0.5), (-10.5, 5.5), (-14.5, 9.5)),
                     ((6.5, 0.5), (7.5, 4.5), (3.5, 6.5)),
                     ("line", ((-17.5, 11.5), (-19.5, 5.5), (-18.5, -1.5), (-14.5, -7.5))),
                     ("line", ((-15.5, 2.5), (-15.5, -1.5)), "F"), axis=(-1, 5)),
    "settle": ASSETS.lying(((-5.5, 0.5), (-10.5, 3.5), (-15.5, 2.5)), ASSETS.mirrored(ASSETS.GRIP),
                           ("line", ((-15.5, 7.5), (-18.5, 4.5), (-18.5, -2.5), (-15.5, -8.5), (-10.5, -12.5))),
                           ("line", ((-15.5, -2.5), (-13.5, -6.5)), "F"), feet=(3.5, 3.5)),
    "press": (("ring", (0, -1), 15, 20, "....ff..ff.."), ("board", (0, -1), (0, 1), ASSETS.BOARD),
              *limbs(((-2.5, -5.5), (-3.5, -15.5)), ((2.5, -5.5), (3.5, -15.5))), ("rise", 2),
              *limbs(((-5.5, 1.5), (-9.5, -1.5), (-6.5, 1.5)), ((5.5, 1.5), (9.5, -1.5), (6.5, 1.5)), bare=1.0),
              ("back", (6, 7, 7, 6, 6, 5, 5, 4), 4, (0, 1)), ("zip", (-0.5, -0.5), (-0.5, -4.5)), ("head", (0, 6))),
    "tuck": (("line", ((-8.5, -10.5), (-10.5, -17.5))), ("line", ((8.5, -10.5), (10.5, -17.5))),
             ("board", (0, -1), (0, 1), ASSETS.BOARD), ("rise", 2),
             *limbs(((-3.5, -5.5), (-5.5, 0.5)), ((-1.5, -7.5), (2.5, -11.5))),
             ("torso", (0, -2), (5, 6, 6, 6, 6, 5, 5, 4), 4, (1, 5)),
             *limbs(((-5.5, 0.5), (-7.5, 3.5), (-6.5, 7.5)), ((5.5, 0.5), (8.5, 3.5), (6.5, 7.5))),
             ("zip", (-0.5, -2.5), (-1.5, -5.5)), ("head", (0, 5))),
    "crouch": upright((((0.5, 4.5), (6.5, 5.5), (7.5, 9.5)), ((-1.5, -5.5), (3.5, -8.5), (8.5, -6.5))),
                      ("line", ((-8.5, -11.5), (-11.5, -19.5))), ("line", ((8.5, -11.5), (11.5, -19.5))),
                      body=CROUCH, head=(3, 3), height=2),
    "stand-up": upright((((0.5, 4.5), (7.5, 6.5), (13.5, 7.5)), ((-3.5, -5.5), (-9.5, -4.5), (-14.5, -7.5))),
                        ("line", ((-7.5, -13.5), (-10.5, -20.5))), ("line", ((7.5, -13.5), (10.5, -20.5))),
                        body=BALL, head=(2, 2)),
    "trim-1": upright(OUT, ("line", ((-7.5, -12.5), (-9.5, -18.5))), ("line", ((6.5, -13.5), (8.5, -18.5)))),
    "trim-2": upright(LOWER, ("line", ((-6.5, -14.5), (-9.5, -20.5))), ("line", ((7.5, -11.5), (9.5, -17.5))),
                      ("dots", ((9.5, 3.5), (-9.5, 1.5)))),
}
POSES["low-1"] = upright((((1.5, 4.5), (5.5, 9.5), (4.5, 15.5)), ((-3.5, -4.5), (-9.5, -4.5), (-13.5, -2.5))),
                         ("line", ((-15.5, -4.5), (-16.5, -9.5), (-15.5, -13.5))),
                         ("line", ((7.5, -11.5), (9.5, -17.5))), body=CROUCH, at=(0, -1), head=(3, 5), height=2)
POSES["low-2"] = upright((((1.5, 4.5), (6.5, 8.5), (6.5, 14.5)), ((-3.5, -4.5), (-9.5, -5.5), (-13.5, -3.5))),
                         ("line", ((-15.5, -5.5), (-17.5, -10.5), (-16.5, -15.5))),
                         ("line", ((6.5, -13.5), (8.5, -19.5))), body=CROUCH, at=(0, -1), head=(3, 4), height=2)
POSES.update({f"{name}-{step + 1}": carving(side, step) for name, side in (("in", 1), ("out", -1)) for step in (0, 1)})


def snapping(side, step):
    """The snap: the board across, its tail sliding out and throwing the water of the lip, the body wound the other
    way."""
    front = ((0.5, 4.5), (6.5, 8.5 - 3 * step), (12.5, 8.5 - 4 * step))
    behind = ((-2.5, -5.5), (-8.5, -6.5 + 2 * step), (-13.5, -4.5 + 4 * step))
    spray = ("fan", ((-side * 2.5, -16.5), (-side * 8.5, -4.5)), (-side, -0.5 + 0.7 * step), 19 - 2 * step,
             40 + 5 * step + side)
    return (spray, ("board", (0, -1), (0, 1), ASSETS.BOARD), ("dip", (0, -1), (0, 1), -side, 4.5), ("rise", 2),
            *limbs(*FEET),
            ("torso", (side - 1, 0), CROUCH, 3, (4, 3 - 4 * step)), *limbs(front, behind),
            ("head", (side + 1, 1 - step)))


def flying(axis, front, behind, head, drops):
    """Off the water: the board and the body over their shadow, a hand on the rail, water falling off the tail."""
    return (("rise", 8), ("board", (0, -1), axis, ASSETS.BOARD), *limbs(*FEET), ("torso", (-1, 0), CROUCH, 3, OPEN),
            *limbs(front, behind), ("head", head), ("land",), ("dots", drops))


# How far the board is from the way of the surfer in a snap: ahead, aside.
ACROSS = ((0.75, 0.66), (0.17, 0.985))
POSES.update({f"snap-{name}-{step + 1}": snapping(side, step) for name, side in (("right", 1), ("left", -1))
              for step in (0, 1)})
POSES |= {
    "air-1": flying((0, 1), ((1.5, 4.5), (8.5, 6.5), (8.5, 0.5)), ((-2.5, -5.5), (-8.5, -7.5), (-13.5, -5.5)), (2, 2),
                    ((-3.5, -19.5), (2.5, -20.5), (6.5, -17.5), (-7.5, -16.5), (0.5, -22.5))),
    "air-2": flying((-1, 4), ((1.5, 4.5), (8.5, 4.5), (7.5, -1.5)), ((-2.5, -5.5), (-8.5, -4.5), (-12.5, 0.5)), (2, 1),
                    ((-1.5, -21.5), (5.5, -19.5), (9.5, -20.5), (-6.5, -18.5), (2.5, -23.5))),
    "thrown": (("fan", ((-8.5, -12.5), (-8.5, 4.5)), (-1, -0.2), 11, 61),
               ("board", (-3, -3), (1, 3), ASSETS.TILTED), ("rise", 4),
               *limbs(((2.5, -3.5), (-1.5, -7.5), (-5.5, -5.5)), ((4.5, -4.5), (5.5, -10.5), (1.5, -14.5))),
               ("torso", (4, 2), SIDE, 3, (1, 2)),
               *limbs(((-1.5, 4.5), (-5.5, 9.5), (-3.5, 14.5)), ((8.5, 0.5), (14.5, 2.5), (17.5, 6.5))),
               ("head", (6, 6))),
    "flung": (("line", ((-3.5, -4.5), (-8.5, 0.5), (-13.5, 0.5), (-17.5, -2.5)), "k"), ("rise", 5),
              ("board", (-6, -8), (3, -2), ASSETS.HALF_OPEN), ("land",), ("rise", 5),
              *limbs(((3.5, 1.5), (-2.5, 0.5), (-3.5, -4.5)), ((6.5, -0.5), (7.5, -6.5), (12.5, -9.5))),
              ("torso", (6, 5), ASSETS.LYING_BACK[:9], 3, (1, 1)),
              *limbs(((3.5, 8.5), (-0.5, 13.5), (1.5, 18.5)), ((9.5, 3.5), (15.5, 3.5), (18.5, 7.5))),
              ("head", (10, 9))),
    "splash": (("burst", 70, ASSETS.RIM, 12, (3, 5), 60), ("burst", 72, ASSETS.RIM[::3], 5, (4, 6), 0),
               ("board", (-7, -7), (3, -2), ASSETS.HALF_OPEN),
               *limbs(((5.5, 1.5), (13.5, -4.5)), ((3.5, 7.5), (0.5, 15.5))),
               ("torso", (5, 4), ASSETS.LYING_BACK[:7], 3, (1, 1)), *limbs(((9.5, 3.5), (15.5, 5.5))), ("head", (9, 8)),
               ("burst", 71, ((-2, 1), (0, -2), (-1, 2), (2, -1), (-1, -2), (1, -2)), 8, (2, 3), 0)),
}

# The animations: their poses, the seconds of a frame, and how they play.
ANIMATIONS = {
    "sit": (("sit-up", "sit-down"), 0.8, "loop"),
    "turn": (("swing", "settle"), 0.2, "once"),
    "popup": (("press", "tuck", "crouch", "stand-up"), 0.1, "once"),
    "ride": (("trim-1", "trim-2"), 0.25, "loop"),
    "low": (("low-1", "low-2"), 0.25, "loop"),
    "lean-in": (("in-1", "in-2"), 0.15, "loop"),
    "lean-out": (("out-1", "out-2"), 0.15, "loop"),
    "top": (("snap-1", "snap-2"), 0.15, "once"),
    "air": (("air-1", "air-2"), 0.2, "once"),
    "fall": (("thrown", "flung", "splash"), 0.12, "once"),
}


def draw(pose, direction):
    """The pixels of a pose in a direction. The snap turns the nose down the screen, away from the lip."""
    ahead, up = DIRECTIONS[direction]
    if pose.startswith("snap-"):
        side = 1 if ahead > 0 or not ahead and up > 0 else -1
        along, aside = ACROSS[int(pose[-1]) - 1]
        ahead, up = ahead * along + up * aside * side, up * along - ahead * aside * side
        pose = f"snap-{'right' if side > 0 else 'left'}-{pose[-1]}"
    rider = Rider((ahead, up))
    for kind, *values in POSES[pose]:
        getattr(rider, kind)(*values)
    rider.land()
    return rider.cells


# ---------------------------------------------------------------------------------------------------------- wake

# The sheet of the wake: a row a direction, the four ages of its two pieces of trail; under them the spray.
WAKE_CELL, WAKE_PIVOT, AGES, PIECES, FADE_SECONDS = 32, 16, 4, 2, 0.35
SPRAY_SECONDS = 0.08
# The sides a spray is thrown to, x to the right and y down.
SIDES = {"left": (-1, 0), "right": (1, 0), "up": (0, -1), "down": (0, 1)}
# At each age: how far the two edges of the trail are from its middle, how wide they are, the part of them that is left,
# the part of the film between them, and the part of the lace over it.
TRAIL_AGES = ((4.0, 1.7, 0.8, 1.0, 0.8), (5.0, 1.3, 0.55, 0.75, 0.55), (6.5, 0.9, 0.35, 0.4, 0.4),
              (8.0, 0.7, 0.15, 0.0, 0.2))


def trail_length(direction):
    """The pixels from a piece of the trail to the next one, on the axes that the direction has: 16, or 12 on both."""
    return 12 if all(DIRECTIONS[direction]) else 16


def grid(rng, columns, rows):
    """A smooth field of numbers from 0 to 1 over a piece of trail, the same at both ends of all of them so that any two
    pieces chain."""
    ends = ASSETS.Rng(310 + columns)
    knots = [[(ends if column == 0 else rng).between(0, 100) / 100 for column in range(columns)]
             for _ in range(rows + 1)]
    knots = [[*row, row[0]] for row in knots]

    def at(along, across):
        x, y = min(max(along, 0.0), 0.9999) * columns, min(max(across, 0.0), 0.9999) * rows
        left, top = int(x), int(y)
        right, down = ASSETS.smooth(x - left), ASSETS.smooth(y - top)
        high, low = (row[left] + (row[left + 1] - row[left]) * right for row in (knots[top], knots[top + 1]))
        return high + (low - high) * down
    return at


def trail(direction, piece, age):
    """A piece of the trail of the board, for its direction and at an age: two edges of foam, a film with a lace
    between. It fills the length of a step and nothing past it, so the pieces laid a step apart touch and never
    overlap."""
    ahead, up = DIRECTIONS[direction]
    step, far = trail_length(direction), 2 if ahead and up else 1
    half, wide, edges, film, lace = TRAIL_AGES[age]
    rng = ASSETS.Rng(305 + piece)
    bend, tear, holes = grid(rng, 3, 1), grid(rng, 6, 1), grid(rng, 5, 5)
    cells = {}
    for x in range(-WAKE_PIVOT, WAKE_PIVOT):
        for y in range(-WAKE_PIVOT, WAKE_PIVOT):
            # counted on the axes of the direction, from the pivot, so that the pixels between two steps are not lost
            along = sum(part if way > 0 else -1 - part for part, way in ((x, ahead), (y, -up)) if way) + far * step // 2
            if not 0 <= along < far * step:
                continue
            part = (along + 0.5) / (far * step)
            across = (x + 0.5) * up + (y + 0.5) * ahead
            side = 0 if across < 0 else 1
            edge = abs(across) - half - (bend(part, side) - 0.5) * 4
            if abs(edge) < wide and tear(part, side) < 0.2 + edges:
                cells[x, y] = "f" if edge * (1 if across * up + ahead * across < 0 else -1) > -0.3 or age < 1 else "F"
            elif edge < 0:
                hole = holes(part, (across / half + 1) / 2)
                if abs(hole - 0.5) < 0.18 * lace:
                    cells[x, y] = "f" if age < 2 else "F"
                elif hole < film:
                    cells[x, y] = "g" if age < 1 else "G"
    return cells


# The spray at each age: the heaps of white water from the foot to the end, how far and how large, then the reach of the
# mist and how many drops there are.
SPRAY_AGES = ((((0, 2.6), (3, 2.2)), 6, 6), (((0, 2.4), (6, 2.6), (11, 1.8)), 15, 14), (((9, 1.2), (14, 1.6)), 18, 22),
              ((), 0, 26))


def spray(side, age):
    """The spray of a turn, thrown to a side of the screen from a foot 8 pixels on the other side of the pivot: it
    bursts, opens, breaks, and falls in drops."""
    right, down = SIDES[side]
    rng, figure, whole = ASSETS.Rng(400), Rider((0.0, 1.0)), []
    heaps, mist, drops = SPRAY_AGES[age]

    def at(far, aside):
        spread = aside * (3.5 + 0.45 * far)
        far = far * (1 - 0.25 * aside * aside) - 8
        return math.floor(right * far - down * spread), math.floor(down * far + right * spread)
    if mist:
        for index in range(9):
            aside = index / 4 - 1
            streak = at(1 if age < 2 else 9, aside), at(mist - 5 * (index % 2), aside)
            figure.cells.update(dict.fromkeys(ASSETS.around([streak], 0.8), "g"))
    for far, size in heaps:
        for index in range(6):
            place = at(far + rng.between(-2, 2), (index + rng.between(0, 10) / 10) / 3 - 1)
            whole.append(ASSETS.around([(place, place)], size * rng.between(6, 10) / 10))
    figure.shade(set().union(*whole), "ffF")
    for _ in range(drops):
        aside = rng.between(-10, 10) / 10
        figure.cells.setdefault(at(rng.between(6 * age, 8 + 5 * age), aside), "f" if rng.between(0, 3) else "F")
    return figure.cells


def wake_cells():
    """Every cell of the wake by the name of its animation: its frames."""
    cells = {f"trail-{piece + 1}_{direction}": [trail(direction, piece, age) for age in range(AGES)]
             for direction in DIRECTIONS for piece in range(PIECES)}
    cells.update({f"spray_{side}": [spray(side, age) for age in range(AGES)] for side in SIDES})
    return cells


# --------------------------------------------------------------------------------------------------------- icons

# The manoeuvres, 14 by 14 pixels in the letters of the icons of generate-ui.py; the outline is added around them.
MANOEUVRES = {
    "take-off": """
......yy......
.....yyyy.....
....yyyyyy....
...yyyyyyyy...
.....yyyy.....
.....yyyy.....
.....yyyy.....
..............
.rrrrrrrrrrrr.
rrwwwwwwwwwwrr
.RRRRRRRRRRRR.
.uu..uuuu..uu.
uTTuuTTTTuuTTu
TTTTTTTTTTTTTT
""",
    "bottom-turn": """
wwwwwwwwwwwwww
wwwvwwwwwyywww
uuuuuuuuyyyyuu
uyyuuuuyyyyyyu
uyyuTTTTTyyTTT
TyyTTTTTTyyTTT
TyyTTTTTTyyTTT
TyyTTTTTTyyTTT
TyyyTTTTyyyTTT
ttyyyttyyyyttt
tttyyyyyyytttt
ttttyyyyyttttt
bbbbbbbbbbbbbb
bbBBbbbbBBbbbb
""",
    "cutback": """
.ww....y......
wwww..yy......
wwww.yyyyyyy..
vwwwyyyyyyyyy.
wwww.yyyyyyyyy
wwvw..yy...yyy
wwwww..y...yyy
wvwww......yyy
wwwwww....yyyy
wwvwwwyyyyyyy.
TwwwwTyyyyyyTT
TTTTTTTTTTTTTT
tttTTTttttTTtt
tttttttttttttt
""",
    "carve": """
.........rrrr.
........rrwwr.
.w.....rrwwrr.
...w..rrwwrrR.
w.w.wrrwwrrR..
.wwwrrwwrrR...
w.wwrwwrrR....
wwwwrwrrRuu...
.wwwwrrRuTTTu.
wwwvwwRuTTTTTT
.wwwwwwwuTTttT
wwvwwwwwwuTttt
uuwwvwwuTTTttt
TTTTTTTTtttttt
""",
    "snap": """
......rr......
yy....rr....yy
yyy..rrrr..yyy
.yyy.rwwr.yyy.
..yy.rwwr.yy..
.....rwwr.....
.....rwwr.....
www..rwwr..www
wwwwwrwwrwwwww
vwwwwwwwwwwwwv
uvvwwwwwwwwvvu
TuuuuvwwvuuuuT
TTTTTuuuuTTTTT
tttttttttttttt
""",
    "floater": """
.........y....
..yyyyyyyyy...
.........y....
r............r
rrwwwwwwwwwwrr
.RRRRRRRRRRRR.
..............
..www.www.ww..
.wwwwwwwwwwwww
wwwvwwwwvwwwww
wwwwwwvwwwwvww
vwvwwwwwwvwwwv
TTuuTTuuTTuuTT
tttttttttttttt
""",
    "tube": """
....wwwwwww...
..wwwwwwwwwww.
.wwwuuuuuuuwww
.wwuTTTTTTTuuw
wwuTDDhhDTTTuu
ww.DDDhhDDTTTu
.w.DDDiiDDDTTT
.w.DiKKKKiDTTT
...DDDKKDDDTTT
.w.DDKKKKDDTTt
wwwrrrrrrrrTtt
wwwwwDDDDTTttt
vwwwwwttttttbb
bbbbbbbbbbbbbb
""",
    "aerial": """
.......rrrr...
.....rrrwwrr..
...rrrwwwrrR..
..rrwwwrrrR...
.rrwwrrrRR....
.rrrrRR....yy.
..RRR.....yyyy
.........yyyyy
..w..w.....yy.
.....w.....yy.
w.www.w....yy.
wwwwvwww......
wwwwwwwwwwwwu.
uuuuuTTuuuuTTT
""",
    "kick-out": """
.........y....
.........yy...
...yyyyyyyyy..
..yyyyyyyyyyy.
.yyyyyyyyyyy..
.yyy.....yy...
.yy......y....
.yy...........
.yy.wwwww.....
.yywwwwwwww...
.yywwuuuuwwww.
.yywuTTTTuuwww
uTTTTTttTTTTuu
tttttttttttttt
""",
}
ICON_SIZES, ICON_COLUMNS = (32, 16), 9


def icon(name, size):
    """The icon of a manoeuvre at a size, made as those of generate-ui.py: twice as large for 32, then the outline."""
    rows = MANOEUVRES[name].split()
    canvas = UI.Canvas(len(rows[0]), len(rows))
    canvas.stamp(rows, 0, 0)
    if size == 32:
        canvas = canvas.smoothed()
    border, whole = size // 16, UI.Canvas(size, size)
    whole.paste(canvas, border, border)
    for _ in range(border):
        whole.outline()
    return whole


# ------------------------------------------------------------------------------------------------------- outputs

SHEETS = ("surfer-ride", "wake", "manoeuvres", "manoeuvres-16")
PROVENANCE = FOLDER + "provenance.json"
OUTPUTS = tuple(FOLDER + name + kind for name in SHEETS for kind in (".png", ".json"))


def rider_cells():
    """The frames of the surfer by the name of their animation, by rows of the sheet."""
    return {f"{name}_{direction}": [draw(pose, direction) for pose in poses]
            for direction in DIRECTIONS for name, (poses, _, _) in ANIMATIONS.items()}


def assembled(frames, size, columns, what):
    """A sheet: the cells of each animation one after the other, their pivot in the middle."""
    cells = [(name, cell) for name, some in frames.items() for cell in some]
    image = Image.new("RGBA", (columns * size, -(-len(cells) // columns) * size), CLEAR)
    for index, (name, cell) in enumerate(cells):
        left, top = index % columns * size, index // columns * size
        for (x, y), letter in cell.items():
            if not (-size // 2 <= x < size // 2 and -size // 2 <= y < size // 2):
                raise ValueError(f"the {what} leaves its cell in {name}, at {x}, {y}")
            image.putpixel((left + size // 2 + x, top + size // 2 + y), COLORS[letter])
    return image


@functools.cache
def picture(name):
    """The image of a sheet."""
    if name == "surfer-ride":
        return assembled(rider_cells(), CELL, sum(len(poses) for poses, _, _ in ANIMATIONS.values()), "surfer")
    if name == "wake":
        return assembled(wake_cells(), WAKE_CELL, PIECES * AGES, "wake")
    size = 16 if name.endswith("-16") else 32
    sheet = UI.Canvas(len(MANOEUVRES) * size, size)
    for index, manoeuvre in enumerate(MANOEUVRES):
        sheet.paste(icon(manoeuvre, size), index * size, 0)
    return sheet.image()


@functools.cache
def played(name):
    """The animations of a sheet, in the order of its cells: their frames, the seconds of a frame, how they play."""
    if name == "surfer-ride":
        return {f"{animation}_{direction}": (len(poses), seconds, loop) for direction in DIRECTIONS
                for animation, (poses, seconds, loop) in ANIMATIONS.items()}
    if name == "wake":
        return {animation: (AGES, SPRAY_SECONDS if animation.startswith("spray") else FADE_SECONDS, "once")
                for animation in wake_cells()}
    return {manoeuvre: (1, 1, "once") for manoeuvre in MANOEUVRES}


def definition(name):
    """The sheet definition file of the engine: the grid, the pivot, the animations."""
    animations, first = {}, 0
    for animation, (count, seconds, loop) in played(name).items():
        animations[animation] = {"frames": list(range(first, first + count)), "frameDuration": seconds, "loop": loop}
        first += count
    size = {"surfer-ride": CELL, "wake": WAKE_CELL, "manoeuvres": 32, "manoeuvres-16": 16}[name]
    pivot = {} if name.startswith("manoeuvres") else {"pivotX": size // 2, "pivotY": size // 2}
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": f"{FOLDER}{name}.png", "cellWidth": size, "cellHeight": size,
            "columns": picture(name).width // size, "rows": picture(name).height // size, **pivot,
            "animations": animations}


def write(folder):
    """Writes every output under a folder, with its provenance."""
    files = {}
    for name in SHEETS:
        ASSETS.save(picture(name), folder / f"{FOLDER}{name}.png")
        (folder / f"{FOLDER}{name}.json").write_bytes(ASSETS.json_bytes(definition(name)))
        for kind, tools in ((".png", ["Python 3", f"Pillow {PIL.__version__}", SCRIPT]),
                            (".json", ["Python 3", SCRIPT])):
            files[name + kind] = {"author": "Byron 3D Games Studio", "source": "generated",
                                  "license": "GPL-3.0-or-later", "tools": tools, "comment": "No generative model."}
    (folder / PROVENANCE).write_bytes(ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first)
        picture.cache_clear()
        write(second)
        for output in (*OUTPUTS, PROVENANCE):
            if (first / output).read_bytes() != (second / output).read_bytes():
                found.append(f"{output}: two runs differ")
            if not (committed / output).is_file():
                found.append(f"{output}: not committed, run {SCRIPT}")
                continue
            read = ASSETS.decoded if output.endswith(".png") else Path.read_bytes
            if read(first / output) != read(committed / output):
                found.append(f"{output}: the committed file is not the one of {SCRIPT} with Pillow {PIL.__version__}")
    known = {FOLDER + path.name for path in (committed / FOLDER).glob("*")}
    return found + [f"{output}: not an output of {SCRIPT}" for output in sorted(known - {*OUTPUTS, PROVENANCE})]


# ------------------------------------------------------------------------------------------------------- preview

SEA, SAND, NAVY = ((*color, 255) for color in (ASSETS.PALETTES["shallow-water"][0], ASSETS.PALETTES["dry-sand"][0],
                                               ASSETS.PALETTES["deep-water"][1]))
CAPTURE = ROOT / "docs/batches/2026-12-22-paddle-out/captures/gauge-dive.png"
# The riders laid on the capture, at its size: the animation, the direction, the frame, the place of the pivot, then the
# steps of trail behind and the spray, if any.
ON_WAVE = (
    ("ride", "left", 0, (180, 420), 7, None), ("low", "down_left", 0, (330, 440), 0, None),
    ("ride", "right", 0, (1010, 400), 8, None), ("lean-out", "up_right", 1, (1180, 410), 5, None),
    ("lean-in", "down_right", 0, (960, 230), 5, None), ("top", "right", 0, (1100, 372), 0, "up"),
    ("top", "left", 1, (390, 370), 0, None), ("air", "right", 0, (820, 330), 0, None),
    ("air", "left", 1, (270, 250), 0, None), ("fall", "left", 1, (120, 250), 0, None),
    ("fall", "right", 0, (560, 230), 0, None), ("fall", "right", 2, (690, 230), 0, None),
    ("sit", "up", 0, (420, 570), 0, None), ("sit", "right", 1, (540, 580), 0, None),
    ("turn", "down_left", 0, (660, 575), 0, None), ("turn", "down", 1, (770, 580), 0, None),
    ("popup", "down", 0, (870, 575), 0, None), ("popup", "down", 1, (960, 575), 0, None),
    ("popup", "down", 2, (1050, 575), 0, None), ("popup", "down", 3, (1140, 575), 0, None),
    ("ride", "down_right", 0, (100, 640), 5, None), ("ride", "up", 1, (1230, 610), 3, None),
)


def label(image, text, place, scale=1):
    """Writes a line in the font of the game."""
    for index, character in enumerate(text):
        for x, y in ASSETS.glyph(character) or ():
            left, top = place[0] + scale * (index * ASSETS.FONT_WIDTH + x), place[1] + scale * y
            image.paste((*ASSETS.SURFER_COLORS["d"], 255), (left, top, left + scale, top + scale))


def frame(sheet, animation, rank):
    """A cell of a sheet by its animation."""
    content = definition(sheet)
    index, size, columns = content["animations"][animation]["frames"][rank], content["cellWidth"], content["columns"]
    left, top = index % columns * size, index // columns * size
    return picture(sheet).crop((left, top, left + size, top + size))


def preview_sheet():
    """The surfer in every direction, 3 times larger, then the wake as the game lays it, and its spray."""
    source, left, top = picture("surfer-ride"), 100, 40
    whole = Image.new("RGBA", (source.width * 3 + left, source.height * 3 + top + 420), SEA)
    whole.alpha_composite(source.resize((source.width * 3, source.height * 3), Image.Resampling.NEAREST), (left, top))
    place = left
    for name, (poses, _, _) in ANIMATIONS.items():
        label(whole, name, (place + 6, 10), 2)
        whole.paste((*ASSETS.PALETTES["shallow-water"][1], 255), (place, 0, place + 1, top + source.height * 3))
        place += 3 * CELL * len(poses)
    for row, direction in enumerate(DIRECTIONS):
        label(whole, direction, (6, top + row * 3 * CELL + 66))
    wake = Image.new("RGBA", (whole.width // 3, 136), CLEAR)
    for index, (direction, (ahead, up)) in enumerate(DIRECTIONS.items()):
        place = 80 + index * 130 + round(40 * ahead), 50 - round(30 * up)
        lay(wake, direction, place, 5)
        wake.alpha_composite(frame("surfer-ride", f"ride_{direction}", 0), (place[0] - PIVOT, place[1] - PIVOT))
    for index, (side, age) in enumerate((side, age) for side in SIDES for age in range(AGES)):
        wake.alpha_composite(frame("wake", f"spray_{side}", age), (index * 44 + index // AGES * 24 + 180, 104))
    whole.alpha_composite(wake.resize((wake.width * 3, wake.height * 3), Image.Resampling.NEAREST),
                          (0, top + source.height * 3))
    return whole


def lay(image, direction, place, steps):
    """Lays the trail of a board whose pivot is at a place, the oldest pieces the farthest."""
    ahead, up = DIRECTIONS[direction]
    x, y, step = (ahead > 0) - (ahead < 0), (up < 0) - (up > 0), trail_length(direction)
    for index in range(steps):
        far = 12 + step * index
        image.alpha_composite(frame("wake", f"trail-{index % PIECES + 1}_{direction}", min(index // 2, AGES - 1)),
                              (place[0] - x * far - WAKE_PIVOT, place[1] - y * far - WAKE_PIVOT))


def preview_icons():
    """The icons, 4 times and 1 time, at both sizes, on sand and on navy."""
    whole = Image.new("RGBA", (len(MANOEUVRES) * 140, 520), SAND)
    whole.paste(NAVY, (0, 260, whole.width, 520))
    for index, name in enumerate(MANOEUVRES):
        large, small = (frame(sheet, name, 0) for sheet in ("manoeuvres", "manoeuvres-16"))
        label(whole, name, (index * 140 + 6, 8))
        for top in (24, 284):
            whole.alpha_composite(large.resize((128, 128), Image.Resampling.NEAREST), (index * 140 + 6, top))
            whole.alpha_composite(large, (index * 140 + 6, top + 140))
            whole.alpha_composite(small, (index * 140 + 46, top + 156))
            whole.alpha_composite(small.resize((64, 64), Image.Resampling.NEAREST), (index * 140 + 70, top + 140))
    return whole


def preview_on_wave():
    """The poses on a capture of the game, twice as large as drawn, as the game shows them in the water."""
    with Image.open(CAPTURE) as capture:
        whole = capture.convert("RGBA")
    layer = Image.new("RGBA", (whole.width // 2, whole.height // 2), CLEAR)
    for name, direction, rank, (x, y), steps, side in ON_WAVE:
        place = x // 2, y // 2
        lay(layer, direction, place, steps)
        if side:
            layer.alpha_composite(frame("wake", f"spray_{side}", 1), (place[0] - 24, place[1] - 36))
        layer.alpha_composite(frame("surfer-ride", f"{name}_{direction}", rank), (place[0] - PIVOT, place[1] - PIVOT))
    whole.alpha_composite(layer.resize(whole.size, Image.Resampling.NEAREST))
    return whole


def main(arguments):
    """Runs the command line."""
    parser = argparse.ArgumentParser(description="Generate the images of the ride.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources of the game")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write the review pictures only")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(OUTPUTS) + 1} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        for name, drawing in (("sheet", preview_sheet), ("icons", preview_icons), ("on-wave", preview_on_wave)):
            ASSETS.save(drawing().convert("RGB"), options.preview / f"{name}.png")
        return 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
