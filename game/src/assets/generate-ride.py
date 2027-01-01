#!/usr/bin/env python3
"""Generates the images of the ride of Swell Window: the wake of the board, the marks of the lineup, the icons of the
manoeuvres, and the ride seen from the front. The poses of the surfer seen from above, from the wait in the lineup to the
fall, are described here too: generate-assets.py draws them.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-ride.py                     write the game resources
    python3 -I game/src/assets/generate-ride.py --check             check them: same bytes twice, and as committed
    python3 -I game/src/assets/generate-ride.py --preview <folder>  write the review pictures: sheet, icons, on-wave
    python3 -I game/src/assets/generate-ride.py --preview-front <folder>
                                                                    the same of the view from the front: mocks, sheet
    python3 -I game/src/assets/generate-ride.py --output <folder>   write the outputs under another folder

Writes the files of ride/ with its provenance.json into game/src/main/resources/com/b3dgs/swellwindow/. Everything is
drawn here from fixed seeds: no font file, no third-party material, no generative model, so the images share the license
of the repository. The surfer, its board, its colors and the way they are lit are those of generate-assets.py, and the
icons are made as those of generate-ui.py: both are loaded from their paths, so a change there changes the ride too.

The poses (POSES, ANIMATIONS) are those of sprites/rider.png, 23 columns by 8 rows of cells of 48 pixels, the surfer seen
from straight above. A row a direction, in the order of Facing: right, up_right, up (the ocean), up_left, left, down_left,
down, down_right. In a row:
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
Layout of ride/wake.png, 8 columns by 10 rows of cells of 32 pixels, the pivot in the middle, transparent:
    rows 0 to 7  the trail of the board, a row a direction in the same order, the way the board goes: columns 0 to 3 the
                 piece trail-1, 4 to 7 the piece trail-2, each 4 frames, from fresh to the last lines of foam
    row  8       the spray of a turn to the left and to the right of the screen, 4 frames each
    row  9       the same up and down
Any two pieces of a direction chain: the game lays them 16 pixels apart on the axis of a main direction, 12 pixels on
both axes of a diagonal, the first one 12 pixels behind the pivot of the surfer, the two pieces in turns, and lets each
one fade where it is. Both ends of a piece have the same round and torn line (trail_end), so they never overlap, for their
film is translucent, and the end of the trail is no straight cut. The spray leaves from a foot 8 pixels from the
pivot, on the side opposite to the one it is thrown to: place that foot on the rail.
ride/wake.json is its sheet definition: trail-1_<direction>, trail-2_<direction>, spray_<side>, played once.

ride/lineup.png, 4 columns by 3 rows of cells of 32 pixels, the pivot in the middle, transparent: the marks on the water
of the place to wait for a wave, flat, yellow in a dark edge. Loops of 4 frames: spot, a ring in
four parts that beats and turns; peel_left and peel_right, two chevrons that run the way the wave will peel on the
screen, to lay beside the ring. ride/lineup.json is its sheet definition.

ride/bubble.png, 4 columns by 6 rows of cells of 96 pixels, transparent: what a surfer lets the others know, in a bubble
whose tail ends 3 pixels over the pivot, in the middle: over a head. Loops of 4 frames, without any letter: grumble, a
storm cloud; swear, a torn bubble of signs; rage, a larger one with a skull and lightning; sorry, a face that sweats;
thanks, a hand that greets; and first, the arrow over the surfer the next wave belongs to. ride/bubble.json is its sheet
definition.

ride/manoeuvres.png, 288 by 32: 9 icons of 32 pixels side by side, in the order of MANOEUVRES. ride/manoeuvres-16.png,
144 by 16: the same ones at 16 pixels. Their definitions, ride/manoeuvres.json and ride/manoeuvres-16.json, name each
cell as an animation of one frame: take-off, bottom-turn, cutback, carve, snap, floater, tube, aerial, kick-out.

The ride seen from the front, the camera on the side of the shore, facing the wave: the files ride/front-*. The frame is
640 by 360 pixels, drawn twice as large, as the game does in the water. Every definition names its cells, and
<name>_right and <name>_left are for the way the surfer goes on the screen, the foam behind: the game never mirrors a
cell. Every piece of the wave joins itself along it, so the game lays it by columns of 2 pixels, each at the height of
the lip or of the trough there, and scrolls it by the column it starts from. The class View composes a still view that
way: it is the reference of the layers, of their places and of the heights.
    front-surfer  cells of 96, the pivot in the middle of the deck, at 48, 64: popup 25 frames, the
                  take-off from the last strokes to the feet, trim 2, pump 2, climb 2, bottom-turn 3, top-turn 3, cutback 3, floater 2, tube 2, air 3, fall 4, to the right then to the left.
                  Going right a regular surfer shows the chest, its back to the wave; going left it shows its back.
                  It has no board here; front-surfer-suit is the layer of its wetsuit, in the same cells
    front-board-<shape>
                  a sheet for each board of the shop, cells of 124 by 100, the pivot at 62, 67 on the one of the surfer:
                  what shows of the board in each frame of the surfer, to lay over it with its shadow on the water, so
                  the feet, the hands and the foam that hide it are left out. front-board.json is the definition of all of
                  them, with the animations of the surfer, then bottom-turn-fins-1 to bottom-turn-fins-4, where one to
                  four fins show. The outlines are those of the shop, the lengths those of BoardTuning.java at the pixels
                  of a meter of FrontTuning.java: 59 pixels for a shortboard, 89 for a longboard, twice those from above.
                  The colors are the keys of the boards of generate-assets.py, that the game changes for those of the
                  color and of the material, and one for the fins
    front-face    cells of 256 by 240, from the lip down: the wall of water, soft, steep or hollow
    front-lip     cells of 128 by 48, the lip on the row 16, 4 frames: crest, not broken yet; soft, that crumbles, and
                  throw, that falls forward, each with the piece -end that ends it, to lay after it
    front-foam    cells of 128, 4 frames: body, the wall of white water, that joins itself on both axes; edge, that runs
                  after the surfer, the middle of the cell on the line, to lay by rows, joins itself up and down; top
                  and foot, the middle row on the line of the top of the foam and on the trough
    front-water   cells of 256 by 64: sky-high to repeat over sky-low, that lightens by bands to the horizon; cloud-1 to
                  cloud-4; sea, the horizon in its first row, 12 frames; trough then flat, the water in front, 12
                  frames; shade, the foot of the wave, its last row on the trough, 4 frames
    front-spray   cells of 96, 4 frames: ball, the ball of foam; spray, played once, its foot 12 pixels from the bottom
                  and from the side that is ahead; trail, the ages of the trail of the board, around the row 48
    front-tube-W  the tube of a wall of W pixels, 4 frames: back, under the surfer, and curtain, over it; the lip on the
                  row 16, the edge of the foam on the column tube_left(W)
Their colors are those of FRONT_COLORS, from the palettes above and the two of the sky, and the translucent ones of
EXTRA_COLORS.
"""
import argparse
import functools
import importlib.util
import math
from pathlib import Path
import re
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
SCRIPT, UI_SCRIPT = "game/src/assets/generate-ride.py", "game/src/assets/generate-ui.py"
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
EXTRA_COLORS = {"a": ASSETS.GROUND_COLORS["a"], "g": (224, 240, 241, 150), "G": (188, 223, 224, 110)}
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


# ---------------------------------------------------------------------------------------------------------- wake

# The sheet of the wake: a row a direction, the four ages of its two pieces of trail; under them the spray.
WAKE_CELL, WAKE_PIVOT, AGES, PIECES, FADE_SECONDS = 32, 16, 4, 2, 0.35
SPRAY_SECONDS = 0.08
# The sides a spray is thrown to, x to the right and y down.
SIDES = {"left": (-1, 0), "right": (1, 0), "up": (0, -1), "down": (0, 1)}
# At each age: how far the two edges of the trail are from its middle, how wide they are, the part of them that is left,
# the part of the film between them, and the part of the lace over it. The trail opens as it goes.
TRAIL_AGES = ((2.8, 1.4, 0.75, 0.6, 0.8), (4.6, 1.3, 0.55, 0.6, 0.55), (6.4, 0.9, 0.35, 0.4, 0.4),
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


def trail_end(across):
    """How far ahead of its end a piece of the trail starts, at a distance from its middle: its end is round and torn, and
    the piece laid behind goes on up to there."""
    torn = (0, 1, 0, 2, 0, 1, 1, 0, 2, 1)[math.floor(across) % 10] * min(1.0, abs(across) / 3)
    return min(5.0, 4.5 * (abs(across) / 4.5) ** 1.2 + torn)


def trail(direction, piece, age):
    """A piece of the trail of the board, for its direction and at an age: two edges of foam, a film with a lace
    between. It is as long as a step, both its ends on the same curve, so the pieces laid a step apart touch and never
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
            across = (x + 0.5) * up + (y + 0.5) * ahead
            end = trail_end(across) * (math.sqrt(2) if far > 1 else 1)
            if not end <= along < far * step + end:
                continue
            part = (along + 0.5) / (far * step) % 1.0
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


# -------------------------------------------------------------------------------------------------------- lineup

# The marks of the lineup: the radius of the ring at each age, the turn of its parts in degrees, the seconds of a frame.
SPOT_RADII, SPOT_TURN, SPOT_OPEN, LINEUP_SECONDS = (10.4, 11.3, 12.0, 11.3), 22.5, 0.7, 0.2
# Half of the width of the ring: 3 pixels, the least a sign is seen at from afar.
SPOT_WIDE = 1.55


def flat_mark(places):
    """A mark on the water: its pixels in a dark edge, a pixel all around, that tells it from any water and any foam."""
    around = {(x + dx, y + dy) for x, y in places for dx in (-1, 0, 1) for dy in (-1, 0, 1)}
    return {**dict.fromkeys(around, UI.INK), **dict.fromkeys(places, "y")}


def spot(age):
    """The ring of the place to wait, in four parts."""
    places = set()
    for x in range(-WAKE_PIVOT, WAKE_PIVOT):
        for y in range(-WAKE_PIVOT, WAKE_PIVOT):
            far, angle = math.hypot(x + 0.5, y + 0.5), math.degrees(math.atan2(y + 0.5, x + 0.5))
            if abs(far - SPOT_RADII[age]) < SPOT_WIDE and math.cos(math.radians(4 * (angle - age * SPOT_TURN))) < SPOT_OPEN:
                places.add((x, y))
    return flat_mark(places)


def peel(way, age):
    """Two chevrons that run to a side of the screen, a pixel and a half each age."""
    places = set()
    for tip in (-1, 5):
        for aside in range(-4, 5):
            for wide in range(2):
                ahead = tip + 3 * age // 2 - abs(aside) - wide
                places.add((ahead if way > 0 else -1 - ahead, aside))
    return flat_mark(places)


def lineup_cells():
    """Every cell of the lineup by the name of its animation: its frames."""
    return {"spot": [spot(age) for age in range(AGES)],
            **{f"peel_{side}": [peel(SIDES[side][0], age) for age in range(AGES)] for side in ("left", "right")}}


# ------------------------------------------------------------------------------------------------------- bubbles

# What a surfer lets the others know, drawn: no letter of any language. The signs, a letter of COLORS a pixel.
SIGNS = {
    "hash": """
...cc..cc
...cc..cc
.cccccccc
.cccccccc
..cc..cc.
.cccccccc
cccccccc.
.cc..cc..
.cc..cc..
""",
    "star": """
...cc...
c..cc..c
.cccccc.
..cccc..
.cccccc.
c..cc..c
...cc...
""",
    "bang": """
.ccc
.ccc
.ccc
.cc.
.cc.
.cc.
.c..
....
cc..
cc..
""",
    "skull": """
..kkkkkkk..
.kwwwwwwwk.
kwwwwwwwwwk
kwkkwwwkkwk
kwkkwwwkkwk
kwwwwkwwwwk
.kwwwwwwwk.
..kwkwkwk..
..kwkwkwk..
...kkkkk...
""",
    "bolt": """
....kkkk
...kyyk.
..kyyk..
.kyyykk.
kkkyyyk.
..kyyk..
.kyyk...
.kyk....
.kk.....
""",
    "spiral": """
..kkkkkk..
.kk....kk.
kk..kk..kk
kk.k..k.kk
kk.k.kk.kk
kk.kk..kk.
.kk...kk..
..kkkkk...
""",
    "storm": """
....nnnn.....
..nnNNNNnnn..
.nNNNNNNNNNn.
nNNNNNNNNNNNn
nNNNNNNNNNNNn
.nnnnnnnnnnn.
....kyyk.....
...kyyk......
..kkyyyk.....
....kyk......
....kk.......
""",
    "sweat": """
..kkkkkk....
.kyyyyyyk..n
kyyyyyyyyknN
kykyyyykyknN
kyyyyyyyykn.
kyyykkyyyk..
kyykyykyyk..
.kyyyyyyk...
..kkkkkk....
""",
    "drop": """
..n..
..n..
.nNn.
nNNNn
nNNNn
.nnn.
""",
    "smile": """
..kkkkkk..
.kyyyyyyk.
kyyyyyyyyk
kykyyyykyk
kykyyyykyk
kyyyyyyyyk
kykyyyykyk
kyykkkkyyk
.kyyyyyyk.
..kkkkkk..
""",
    "shaka": """
..........kk
.kk......ksk
kssk....kssk
.kssk.kkssk.
..ksskssssk.
..kssssssk..
..ksssssSk..
...kssSSk...
...kNNNNk...
...kkkkkk...
""",
    "note": """
...nnnnn
...nnnnn
...n...n
...n...n
.nnn.nnn
nnnnnnnn
.nn..nn.
""",
}
# The middle of a bubble over the end of its tail, and half of its size.
BUBBLE_CELL, BUBBLE_HIGH, BUBBLE_SECONDS = 96, 26, 0.12
# Each bubble: the signs in it from the left, half of its width and of its height, the letter of the line within its
# edge, and if it is torn as a shout is.
BUBBLES = {
    "grumble": (("spiral", "storm"), 22, 13, "F", False),
    "swear": (("hash", "star", "bang", "spiral"), 33, 13, "y", True),
    "rage": (("skull", "hash", "bolt", "star", "bang"), 40, 16, "c", True),
    "sorry": (("sweat", "drop"), 18, 12, "F", False),
    "thanks": (("shaka", "smile", "note"), 27, 12, "F", False),
}


def bubble_places(wide, high, torn, age):
    """The pixels of a bubble: an oval, with the points of a shout when it is torn, and its tail down to the pivot."""
    places = set()
    for x in range(-BUBBLE_CELL // 2 + 2, BUBBLE_CELL // 2 - 2):
        for y in range(-BUBBLE_CELL // 2 + 2, -3):
            across, down = (x + 0.5) / wide, (y + 0.5 + BUBBLE_HIGH) / high
            most = 1.0
            if torn:
                turn = math.atan2(down, across) / math.tau * 14 + age * 0.5
                most = 0.93 + 0.3 * abs(2 * (turn % 1) - 1)
            # nearer to a box than an oval is, for the signs in the corners
            if (abs(across) ** 2.6 + abs(down) ** 2.6) ** (1 / 2.6) <= most:
                places.add((x, y))
            elif -BUBBLE_HIGH < y and -(-3 - y) / 3 - 1 <= x + y / 4 <= (-3 - y) / 4:
                places.add((x, y))
    return places


def grown(places):
    """Some places and all those that touch them."""
    return {(x + dx, y + dy) for x, y in places for dx in (-1, 0, 1) for dy in (-1, 0, 1)}


def bubble(name, age):
    """A bubble at an age: its edge, the line within, and its signs that hop one after the other."""
    signs, wide, high, line, torn = BUBBLES[name]
    places = bubble_places(wide, high, torn, age)
    core = {place for place in places if grown({place}) <= places}
    cells = {**dict.fromkeys(grown(places), "k"), **dict.fromkeys(places, line), **dict.fromkeys(core, "f")}
    rows = [SIGNS[sign].split() for sign in signs]
    left = -(sum(len(sign[0]) for sign in rows) + 2 * (len(rows) - 1)) // 2
    for rank, sign in enumerate(rows):
        hop = (0, -1, 0, 1)[(age + rank) % AGES] if torn else (0, -1, -1, 0)[(age + rank) % AGES]
        top = -BUBBLE_HIGH - len(sign) // 2 + hop
        for y, row in enumerate(sign):
            for x, letter in enumerate(row):
                if letter != ".":
                    cells[left + x, top + y] = letter
        left += len(sign[0]) + 2
    return cells


def first_mark(age):
    """The arrow over the surfer the next wave belongs to: it points down to it, and hops."""
    places, hop = set(), (-1, 1, 2, 0)[age]
    for y in range(6):
        places |= {(x, y - 9 + hop) for x in range(-7 + y, 7 - y)}
    for y in range(5):
        places |= {(x, y - 14 + hop) for x in range(-3, 3)}
    return {**dict.fromkeys(grown(places), "k"), **dict.fromkeys(places, "c")}


def bubble_cells():
    """Every cell of the bubbles by the name of its animation: its frames."""
    return {**{name: [bubble(name, age) for age in range(AGES)] for name in BUBBLES},
            "first": [first_mark(age) for age in range(AGES)]}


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
..............
uuuuuuuuuuuuuu
TTTTTTTTTTTTTT
""",
    "bottom-turn": """
wwwwwwwwwwwwww
wwwwwwwwwwwwww
uuuuuuuuuyyuuu
uyyuuuuuyyyyuu
TyyTTTTyyyyyyT
TyyTTTTTTyyTTT
TyyTTTTTTyyTTT
TyyTTTTTTyyTTT
TyyyTTTTyyyTTT
ttyyyyyyyytttt
tttyyyyyyttttt
tttttttttttttt
bbbbbbbbbbbbbb
bbbbbbbbbbbbbb
""",
    "cutback": """
.....y........
www.yy........
wwwyyyyyyyy...
wwwyyyyyyyyy..
www.yy....yyy.
wwww.y.....yyy
wwwww.......yy
wwwwww......yy
wwwwwww....yyy
wwwwwwww.yyyy.
wwwwwwww.yyy..
uuuuuuuu......
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "carve": """
..........rrr.
.........rrwrr
.ww.....rrwwrr
.ww....rrwwrr.
......rrwwrr..
.....rrwwrR...
ww..rrwwrR....
www.rrwrR.....
wwww.rrR......
wwwww....uuuu.
wwwwwwwwuuTTTu
uuuwwwuuTTTTTT
TTTuuuTTTTTTTT
tttttttttttttt
""",
    "snap": """
......rr......
.....rrrr.....
yy...rwwr...yy
yyy..rwwr..yyy
.yyy.rwwr.yyy.
..yy.rwwr.yy..
.....rwwr.....
.....rwwr.....
www..rwwr..www
wwww.rRRr.wwww
wwwww....wwwww
uuwwwwwwwwwwuu
TTuuuuuuuuuuTT
tttttttttttttt
""",
    "floater": """
..........y...
..........yy..
..yyyyyyyyyyy.
..........yy..
..........y...
..............
.rrrrrrrrrrrr.
rrwwwwwwwwwwrr
.RRRRRRRRRRRR.
..............
wwwwwwwwwwwwww
uuuuuuuuuuuuuu
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "tube": """
....wwwwwww...
..wwwwwwwwwww.
.wwwuuuuuuwwww
.wwuTTTTTTuuww
wwuTDDhhDTTuuw
wwuDDDhhDDTTuu
wwuDDDrrDDDTTu
wwuDDrrrrDDTTT
wwuDDDrrDDDTTT
wwuDDrDDrDDTTT
wwwyyyyyyyyTTt
wwwwwDDDDTTTtt
wwwwwwtttttttt
bbbbbbbbbbbbbb
""",
    "aerial": """
.........rrrr.
.......rrrwwrr
.....rrrwwwrrr
...rrrwwwrrRR.
..rrwwwrrRR...
..rrrrrRR.....
...RRRR...yy..
.........yyyy.
........yyyyyy
..........yy..
..........yy..
ww........yy..
wwww..........
uuuuuuuuuuuuuu
""",
    "kick-out": """
..........y...
..........yy..
...yyyyyyyyyy.
..yyyyyyyyyyyy
.yyy......yy..
.yy.......y...
.yy...........
.yy...wwwww...
.yy..wwwwwww..
.yy.wwwuuuwww.
.yy.wwuTTTuwww
....wwuTTTTuuu
TTTTTTTTTTTTTT
tttttttttttttt
""",
}
ICON_SIZES, ICON_COLUMNS = (32, 16), 9


def icon(name, size):
    """The icon of a manoeuvre at a size, made as those of generate-ui.py: the outline, then twice as large for 32."""
    rows = MANOEUVRES[name].split()
    canvas = UI.Canvas(len(rows[0]) + 2, len(rows) + 2)
    canvas.stamp(rows, 1, 1)
    canvas.outline()
    return canvas.doubled() if size == 32 else canvas


# ----------------------------------------------------------------------------------------------- front: the plates

# The high sky, bluer than the shades of the foam, and the band between them near the horizon.
SKY_COLORS = ((168, 211, 223), (206, 232, 233))
# The colors of the wave seen from the front, all of the palettes of the game but the last ones, translucent: the shadow
# on the water, the mist, the film of foam.
FRONT_COLORS = {
    "D": ASSETS.PALETTES["deep-water"][2], "b": ASSETS.PALETTES["deep-water"][1],
    "q": ASSETS.PALETTES["deep-water"][0], "B": ASSETS.PALETTES["deep-water"][3],
    "i": ASSETS.PALETTES["deep-water"][4], "o": UI.EXTRA_COLORS["a"], "t": ASSETS.PALETTES["shallow-water"][1],
    "z": ASSETS.PALETTES["shallow-water"][0], "T": ASSETS.PALETTES["shallow-water"][2],
    "u": ASSETS.PALETTES["shallow-water"][3], "f": ASSETS.FOAM_COLORS[0],
    "e": ASSETS.FOAM_COLORS[1], "F": ASSETS.FOAM_COLORS[2], "1": SKY_COLORS[0], "2": SKY_COLORS[1],
}
FRONT_COLORS = {**{letter: (*color, 255) for letter, color in FRONT_COLORS.items()}, **EXTRA_COLORS}
# The two ways the surfer goes on the screen, the foam behind.
FRONT_SIDES, FRONT_AGES = ("right", "left"), 4
# The light on the white water, from the left and above, toward the camera.
FRONT_LIGHT = (-0.42, -0.70, 0.58)


class Plate:
    """A cell of the wave: a letter of FRONT_COLORS a pixel, a space where it is transparent."""

    def __init__(self, width, height, letter=" "):
        self.width, self.height = width, height
        self.rows = [[letter] * width for _ in range(height)]

    def put(self, x, y, letter):
        """Colors a pixel, nothing outside."""
        if 0 <= x < self.width and 0 <= y < self.height:
            self.rows[y][x] = letter

    def under(self, x, y, letter):
        """Colors a pixel that has no color yet."""
        if 0 <= x < self.width and 0 <= y < self.height and self.rows[y][x] == " ":
            self.rows[y][x] = letter

    def mirrored(self):
        """The same cell the other way."""
        other = Plate(self.width, self.height)
        other.rows = [row[::-1] for row in self.rows]
        return other

    def bytes(self):
        """Its pixels."""
        table = {letter: bytes(color) for letter, color in FRONT_COLORS.items()} | {" ": bytes(CLEAR)}
        return b"".join(table[letter] for row in self.rows for letter in row)


def wavy(seed, length, step):
    """Smooth numbers from 0 to 1 along a length, the end joining the start."""
    rng, count = ASSETS.Rng(seed), length // step
    knots = [rng.between(0, 1000) / 1000 for _ in range(count)]
    return [knots[x // step] + (knots[(x // step + 1) % count] - knots[x // step]) * ASSETS.smooth(x % step / step)
            for x in range(length)]


def cloth(seed, width, height, across, down):
    """The same over an area, joining on both axes: rows of numbers."""
    lines = [wavy(seed + 31 * row, width, across) for row in range(height // down)]
    rows = []
    for y in range(height):
        one, other, part = lines[y // down], lines[(y // down + 1) % len(lines)], ASSETS.smooth(y % down / down)
        rows.append([first + (second - first) * part for first, second in zip(one, other)])
    return rows


def heap(plate, lumps, billows=()):
    """White water: lumps (x, y, radius, how far to the front) that ride on billows, the same larger: each lit from the
    left and above, with a crease where one is in front of another."""
    width, height = plate.width, plate.height
    wide, small = relief(billows, width, height), relief(lumps, width, height)
    for (x, y), (far, right, down, out) in small.items():
        light = right * FRONT_LIGHT[0] + down * FRONT_LIGHT[1] + out * FRONT_LIGHT[2]
        if (x, y) in wide:
            _, right, down, out = wide[x, y]
            light = 0.6 * light + 0.6 * (right * FRONT_LIGHT[0] + down * FRONT_LIGHT[1] + out * FRONT_LIGHT[2])
        tone = 0 if light > 0.26 else 1 if light > -0.02 else 2
        above = small.get((x, y - 1))
        if tone and above and above[0] > far + 3.5:
            tone = 2
        plate.rows[y][x] = "feF"[tone]


def relief(lumps, width, height):
    """The lump in front at each pixel: how far to the front it is there, and the way it faces."""
    depth = {}
    for x, y, radius, front in lumps:
        reach = math.ceil(radius)
        for dy in range(-reach, reach + 1):
            for dx in range(-reach, reach + 1):
                left = radius * radius - dx * dx - dy * dy
                column, row = x + dx, y + dy
                if left <= 0 or not (0 <= column < width and 0 <= row < height):
                    continue
                out = math.sqrt(left)
                if (column, row) not in depth or depth[column, row][0] < front + out:
                    depth[column, row] = front + out, dx / radius, dy / radius, out / radius
    return depth


def drops(plate, seed, count, box, letters="ffeF"):
    """Drops in a box, given by its left, its top, its right and its bottom."""
    rng = ASSETS.Rng(seed)
    for _ in range(count):
        x, y, letter = rng.between(box[0], box[2]), rng.between(box[1], box[3]), rng.pick(letters)
        plate.under(x, y, letter)
        if rng.between(0, 3) == 0:
            plate.under(x + 1, y, letter)


# ------------------------------------------------------------------------------------------------- front: the face

FACE_WIDTH, FACE_HEIGHT = 256, 240
# Each wave: how far the lines of the water lean over the height of the lean, that height, the depths under the lip
# where the tones change, how far the teeth of a tone go into the next one, the tones, and the streaks of light. The
# darkest tone, at the foot of the wave, comes from the shade alone (foot).
FACES = {
    "soft": (96, 150, (4, 16, 46, 118), 26, "uTzto", 20),
    "steep": (120, 236, (5, 22, 62, 138), 44, "uTzto", 30),
    "hollow": (92, 236, (4, 14, 40, 92), 52, "uTzto", 40),
}

# The tone next to each one of the wall, for its streaks.
LIGHTER = dict(zip("botzTu", "otzTuu"))
DARKER = dict(zip("botzTu", "bbotzT"))


def face(name):
    """The wall of water under the lip, from the lip down, for a surfer who goes right: the water comes from ahead at
    the foot and is drawn up and back toward the foam. It joins itself along the wave."""
    lean, over, depths, teeth, tones, streaks = FACES[name]
    seed = 500 + 40 * list(FACES).index(name)
    plate = Plate(FACE_WIDTH, FACE_HEIGHT)
    fine, wide = wavy(seed, FACE_WIDTH, 8), wavy(seed + 1, FACE_WIDTH, 32)
    slow = cloth(seed + 2, FACE_WIDTH, FACE_HEIGHT, 16, 40)
    shift = [round(lean * (min(y, over) / over) ** 2 + max(0, y - over) * 2 * lean / over) for y in range(FACE_HEIGHT)]
    for y in range(FACE_HEIGHT):
        row, bend = plate.rows[y], shift[y]
        reach = teeth * min(1.0, (y + 6) / 60)
        for x in range(FACE_WIDTH):
            line = (x - bend) % FACE_WIDTH
            depth = y + reach * (0.9 * fine[line] + 0.8 * wide[line] + 0.8 * slow[y][line] - 1.25)
            row[x] = tones[sum(depth >= limit for limit in depths)]
    rng = ASSETS.Rng(seed + 9)
    for index in range(streaks):
        line = index * FACE_WIDTH // streaks + rng.between(-3, 3)
        start = rng.between(2, FACE_HEIGHT * 3 // 4)
        length = rng.between(24, 70)
        broad = 2 if rng.between(0, 2) == 0 else 1
        changed = DARKER if rng.between(0, 3) == 0 else LIGHTER
        for y in range(start, min(FACE_HEIGHT, start + length)):
            part = (y - start) / length
            thick = broad if 0.2 < part < 0.75 else 1
            if (part < 0.12 or part > 0.88) and y % 3 == 0:
                continue
            for x in range(thick):
                column = (line + x + shift[y]) % FACE_WIDTH
                plate.rows[y][column] = changed[plate.rows[y][column]]
    return plate


FOOT_WIDTH, STRIP_HEIGHT = 256, 64


def foot(age):
    """The dark foot of the wave over the face, its last row the trough: teeth of the shade that go up, then the line
    where the flat water starts to rise."""
    plate = Plate(FOOT_WIDTH, STRIP_HEIGHT)
    fine, wide, last = wavy(610, FOOT_WIDTH, 8), wavy(611, FOOT_WIDTH, 32), wavy(612 + age, FOOT_WIDTH, 16)
    for x in range(FOOT_WIDTH):
        for y in range(STRIP_HEIGHT):
            up = STRIP_HEIGHT - 1 - y
            line = (x - round(up * 0.9)) % FOOT_WIDTH
            tooth = fine[line] * 14 + wide[line] * 14
            if up < 2 + 3 * last[x]:
                plate.rows[y][x] = "t" if up < 1 + 2 * last[x] else "o"
            elif up < 8 + 0.6 * tooth:
                plate.rows[y][x] = "b"
            elif up < 18 + 1.3 * tooth:
                plate.rows[y][x] = "o"
    return plate


# --------------------------------------------------------------------------------------------- front: sky and flat

def sky(high):
    """The sky: the high one, then above the horizon three bands that lighten, their edges torn as thin clouds."""
    plate = Plate(FOOT_WIDTH, STRIP_HEIGHT, "1")
    for rank, (letter, start) in enumerate(() if high else (("F", 6), ("2", 26), ("e", 44))):
        edge, torn = wavy(620 + 3 * rank, FOOT_WIDTH, 32), wavy(621 + 3 * rank, FOOT_WIDTH, 16)
        apart, hole = wavy(622 + 3 * rank, FOOT_WIDTH, 32), wavy(630 + rank, FOOT_WIDTH, 16)
        for x in range(FOOT_WIDTH):
            limit = start + round(3 * edge[x]) // 2 * 2
            for y in range(limit, STRIP_HEIGHT):
                plate.rows[y][x] = letter
            # a strip of the band over its edge, and one of the band above under it
            if torn[x] > 0.62:
                plate.rows[limit - 4 - round(2 * apart[x])][x] = plate.rows[limit - 3 - round(2 * apart[x])][x] = letter
            if hole[x] > 0.66:
                plate.rows[limit + 3][x] = "1F2"[rank]
    return plate


# The clouds of each cell, large ones, middle ones and scraps: the left, the row of the foot, the length, the height.
CLOUDS = (((14, 52, 92, 24), (150, 38, 28, 5)), ((40, 30, 58, 13), (124, 44, 22, 4), (178, 26, 34, 7)),
          ((30, 56, 140, 30), (196, 34, 24, 5)), ((22, 24, 30, 6), (84, 46, 72, 17), (180, 34, 20, 4)))


def cloud(which):
    """A few flat clouds: heaps of several sizes, the light on their top, their foot in the shade."""
    plate, rng = Plate(FOOT_WIDTH, STRIP_HEIGHT), ASSETS.Rng(630 + which)
    for left, foot_y, length, tall in CLOUDS[which]:
        under, x = wavy(640 + left, FOOT_WIDTH, 8), left
        while x < left + length:
            part = (x - left) / length
            high = tall * (1 - (2 * part - 1) ** 2) ** 0.8 * rng.between(65, 100) / 100 + 2
            wide = rng.between(4, 7) + tall // 5
            for column in range(x - wide, x + wide + 1):
                reach = high * math.sqrt(max(0.0, 1 - ((column - x) / (wide + 0.5)) ** 2))
                for y in range(foot_y - round(reach), foot_y):
                    plate.put(column, y, "f")
            x += rng.between(3, 5 + tall // 4)
        # two rows of shade under a scrap, up to four and a half under a large one, more of it away from the light
        for x in range(max(0, left - 14), min(FOOT_WIDTH, left + length + 14)):
            whole = sum(plate.rows[y][x] == "f" for y in range(foot_y - tall - 3, foot_y))
            shade = min(whole, round(1 + tall / 12 + (0.8 + tall / 14) * under[x] + 1.2 * (x - left) / length))
            for up in range(1, shade + 1):
                plate.rows[foot_y - up][x] = "e"
    return plate


# The frames of the water around the wave, a loop of 1.2 seconds, as smooth as the one of the sea seen from above.
SMOOTH_AGES, SMOOTH_SECONDS = 12, 0.1


def sway(age, phase):
    """A number from -1 to 1 that comes and goes once in the loop of the water, from a phase from 0 to 1."""
    return math.sin(math.tau * (age / SMOOTH_AGES + phase))


def glint(rng, age, length):
    """How a ripple of a length is at an age: its first pixel and its length. Most of them sway and breathe a little, the
    others open, then close."""
    phase, lives = rng.between(0, 99) / 100, rng.between(0, 2) == 0
    if lives:
        whole = round(length * max(0.0, 0.3 + 0.9 * sway(age, phase)))
        return (length - whole) // 2, whole
    return round(1.6 * sway(age, phase)), length + round(1.4 * sway(age, phase + 0.3))


def offing(age):
    """The sea behind the wave: the horizon in its first row, then the swell far away, darker and in thin lines."""
    plate = Plate(FOOT_WIDTH, STRIP_HEIGHT, "q")
    rng = ASSETS.Rng(640)
    for x in range(FOOT_WIDTH):
        plate.rows[0][x] = "i"
        plate.rows[1][x] = "B"
    for _ in range(90):
        x, y = rng.between(0, FOOT_WIDTH - 1), rng.between(3, STRIP_HEIGHT - 1)
        length, letter = 3 + y // 5 + rng.between(0, 6), rng.pick("bbbBBi" if y > 8 else "BBb")
        first, length = glint(rng, age, length)
        for step in range(length):
            plate.rows[y][(x + first + step) % FOOT_WIDTH] = letter
    return plate


def flat(kind, age):
    """The flat water before the wave: the trough, that has the shade of the wall and its reflection, then the water
    nearer, its ripples longer and wider."""
    plate = Plate(FOOT_WIDTH, STRIP_HEIGHT, "z")
    rng = ASSETS.Rng(650 if kind == "trough" else 660)
    if kind == "trough":
        shade = wavy(651, FOOT_WIDTH, 16)
        for y in range(STRIP_HEIGHT):
            # the lines of the shade do not go all together
            slide = round(2 + 2 * sway(age, y * 0.13))
            for x in range(FOOT_WIDTH):
                deep = y + 5 * shade[(x + (y // 2) * 37 + slide) % FOOT_WIDTH] - 2
                if deep < 3 or deep < 26 and y % 2 == 0 and shade[(x * 2 + y * 23) % FOOT_WIDTH] > 0.25 + deep / 40:
                    plate.rows[y][x] = "t"
    for _ in range(56 if kind == "trough" else 44):
        near = STRIP_HEIGHT if kind != "trough" else 0
        y = rng.between(4, STRIP_HEIGHT - 3)
        depth = (near + y) / 128
        x, length = rng.between(0, FOOT_WIDTH - 1), round(4 + 16 * depth) + rng.between(0, 6)
        letter = rng.pick("tttTTu")
        first, length = glint(rng, age, length)
        for step in range(length):
            bend = 1 if length // 3 < step < 2 * length // 3 else 0
            plate.rows[y + bend][(x + first + step) % FOOT_WIDTH] = letter
            if depth > 0.55 and length // 4 < step < length // 2:
                plate.rows[y + bend + 1][(x + first + step) % FOOT_WIDTH] = letter
    return plate


# -------------------------------------------------------------------------------------------------- front: the lip

LIP_WIDTH, LIP_HEIGHT, LIP_LINE = 128, 48, 16


def crest(age):
    """The top of the wave where it is not broken yet: a line of light on a thin dark back, and a few drops the wind
    takes."""
    plate = Plate(LIP_WIDTH, LIP_HEIGHT)
    high, glint = wavy(700, LIP_WIDTH, 16), wavy(701 + age, LIP_WIDTH, 8)
    for x in range(LIP_WIDTH):
        top = LIP_LINE - (1 if high[x] > 0.5 else 0)
        plate.put(x, top, "t")
        plate.put(x, top + 1, "u" if glint[x] < 0.55 else "f")
        plate.put(x, top + 2, "u" if glint[x] > 0.35 else "T")
        if glint[x] > 0.8:
            plate.put(x, top, "f")
    drops(plate, 705 + age, 5, (0, LIP_LINE - 6, LIP_WIDTH - 1, LIP_LINE - 2))
    return plate


def fringe(x, wide, end):
    """How much of a lip is left at a column of it: all of it, or less and less in the piece that ends it."""
    return 1.0 - 0.92 * ASSETS.smooth(x / (wide - 1)) if end else 1.0


def lip_soft(age, end):
    """The lip of a mushy wave: it crumbles, lumps of white water that tumble a little down the face."""
    plate = Plate(LIP_WIDTH, LIP_HEIGHT)
    rng, lumps = ASSETS.Rng(710), []
    for index in range(76):
        ridge = index < 26
        x = index * LIP_WIDTH // 26 if ridge else rng.between(0, LIP_WIDTH - 1)
        down = 0.05 * rng.between(0, 3) if ridge else rng.between(0, 100) ** 2 / 10000
        size, phase = rng.between(26, 50) / 10, (age + index) % FRONT_AGES
        for shift in (-LIP_WIDTH, 0, LIP_WIDTH):
            if not -8 < x + shift < LIP_WIDTH + 8 or end and shift > 0:
                continue
            # what goes out on a side comes back on the other; the piece that ends the lip begins as the lip does
            left = fringe(max(0, x + shift), LIP_WIDTH, end)
            if index % 7 < 8 * left:
                lumps.append((x + shift, round(LIP_LINE + 1 + down * 16 * left + (0, 1, 2, 1)[phase]),
                              size * (0.45 + 0.55 * left) + (0, 0.5, 0, -0.5)[phase], 6 * down))
    shadow(plate, lumps)
    heap(plate, lumps)
    last = LIP_WIDTH // (2 if end else 1) - 1
    drops(plate, 715 + age, 10 if end else 18, (0, LIP_LINE - 8, last, LIP_LINE - 1))
    drops(plate, 725 + age, 10 if end else 22, (0, LIP_LINE + 12, last, LIP_LINE + 24), "fue")
    return plate


def shadow(plate, lumps, right=2, down=4):
    """The shadow of white water on the wall under it."""
    for x, y, radius, _ in lumps:
        reach = math.ceil(radius)
        for dy in range(-reach, reach + 1):
            for dx in range(-reach, reach + 1):
                if dx * dx + dy * dy < radius * radius:
                    plate.put(x + dx + right, y + dy + down, "a")


def lip_throw(age, end):
    """The lip of a hollow wave: a sheet thrown forward over the face, white on its edge, with fingers of water that
    fall from it and its shade under."""
    plate = Plate(LIP_WIDTH, LIP_HEIGHT)
    edge, fine = wavy(730, LIP_WIDTH, 16), wavy(731, 64, 8) * 2
    # what falls comes back each 64 pixels after the 4 frames: what stays, over the whole cell, hides it
    rough, slow = wavy(732, LIP_WIDTH, 16), wavy(733, LIP_WIDTH, 8)
    for x in range(LIP_WIDTH):
        left = fringe(x, LIP_WIDTH, end)
        top = LIP_LINE - round(3 * left)
        tall = 3 + (10 + 5 * edge[x]) * left
        finger = max(0.0, fine[(x + 16 * age) % LIP_WIDTH] - 0.55) * (6 + 34 * rough[x]) * left
        bottom = round(top + tall + finger)
        for y in range(bottom + 1, bottom + 2 + round(9 * left)):
            plate.put(x, y, "a")
        for y in range(top, bottom + 1):
            part = (y - top) / max(1, bottom - top)
            streak = 0.5 * fine[(x + y + 16 * age) % LIP_WIDTH] + 0.5 * slow[(x + 2 * y) % LIP_WIDTH]
            if part < 0.22 or 0.62 <= part and y < bottom - 1:
                letter = "f"
            elif part < 0.62:
                letter = "T" if streak > 0.6 else "u" if streak > 0.38 else "e"
            else:
                letter = "F"
            plate.put(x, y, letter)
        if left > 0.3 and fine[(x * 3 + 16 * age) % LIP_WIDTH] > 0.7:
            plate.put(x, top - 1, "f")
    last = LIP_WIDTH // (2 if end else 1) - 1
    drops(plate, 735 + age, 8 if end else 16, (0, LIP_LINE - 11, last, LIP_LINE - 4))
    drops(plate, 745 + age, 8 if end else 20, (0, LIP_LINE + 16, last, LIP_LINE + 30), "ffe")
    return plate


# ------------------------------------------------------------------------------------------------- front: the foam

FOAM_CELL = 128


def churn(age):
    """The lumps of the white water over a cell, that join on both axes: each turns around its place."""
    rng, lumps, across, down = ASSETS.Rng(800), [], 128 / 11, 8
    for row in range(FOAM_CELL // down):
        for column in range(11):
            x = round((column + row % 2 / 2) * across) + rng.between(-4, 4)
            y = row * down + rng.between(-3, 3)
            phase = (age + row * 3 + column) % FRONT_AGES
            size = rng.between(34, 64) if rng.between(0, 2) else rng.between(64, 96)
            lumps.append((x + (0, 1, 0, -1)[phase], y + (-1, 0, 1, 0)[phase],
                          size / 10 + (0, 0.6, 0, -0.6)[phase], rng.between(0, 4)))
    return lumps


def billows(age):
    """The large masses that the lumps ride on, over a cell, that join on both axes."""
    rng, some = ASSETS.Rng(805), []
    for row in range(4):
        for column in range(3):
            x, y = round((column + row % 2 / 2) * FOAM_CELL / 3), row * 32
            beat = (0, 1, 2, 1)[(age + row + column) % FRONT_AGES]
            some.append((x + rng.between(-7, 7), y + rng.between(-6, 6) + beat, rng.between(24, 34), rng.between(0, 9)))
    return some


def everywhere(lumps, width=FOAM_CELL, height=FOAM_CELL):
    """Lumps of a cell with those of the cells around that reach into it."""
    return [(x + across, y + down, radius, front) for x, y, radius, front in lumps
            for across in (-width, 0, width) for down in (-height, 0, height)
            if -radius < x + across < width + radius and -radius < y + down < height + radius]


def lace(plate, seed, chance, letters="uT", rows=None):
    """Holes in the white water where the water shows, in short dashes."""
    rng = ASSETS.Rng(seed)
    for _ in range(chance):
        x, y, long = rng.between(0, plate.width - 1), rng.between(*(rows or (0, plate.height - 1))), rng.between(2, 6)
        letter = rng.pick(letters)
        for step in range(long):
            if plate.rows[y][(x + step) % plate.width] in "eF":
                plate.rows[y][(x + step) % plate.width] = letter


def foam_body(age):
    """The broken wave: a wall of white water. It joins itself on both axes."""
    plate = Plate(FOAM_CELL, FOAM_CELL, "F")
    heap(plate, everywhere(churn(age)), billows=everywhere(billows(age)))
    lace(plate, 810, 60)
    return plate


# How far the edge of the foam goes past the middle of its cell, at each lump down.
FOAM_BUMPS = (4, 10, 2, -4, 6, 12, 3, -6)


def foam_edge(age, side):
    """The edge of the broken part that runs after the surfer: lumps that roll out of the wall, their shadow on the
    face, drops thrown ahead. Behind it is the wall of foam_body at the same place; it joins itself up and down."""
    plate = Plate(FOAM_CELL, FOAM_CELL)
    way = 1 if side == "right" else -1
    half, rng = FOAM_CELL // 2, ASSETS.Rng(820)
    kept = [lump for lump in everywhere(churn(age)) if (lump[0] - half) * way < -2]
    for index in range(FOAM_CELL // 8):
        bump = FOAM_BUMPS[(index // 2 + age * 2) % len(FOAM_BUMPS)] if index % 2 else FOAM_BUMPS[(index + 3) % 8] // 2
        y, radius = index * 8 + rng.between(-2, 2), rng.between(60, 95) / 10
        ahead, small = bump + rng.between(6, 11), rng.between(18, 42) / 10
        for down in (-FOAM_CELL, 0, FOAM_CELL):
            kept.append((half + way * (bump - 2), y + down, radius, 7))
            kept.append((half + way * ahead, y + 3 + down, small, 9))
    shadow(plate, [lump for lump in kept if (lump[0] - half) * way > -8], 5 * way if way > 0 else -2, 4)
    heap(plate, kept, billows=[lump for lump in everywhere(billows(age)) if (lump[0] - half) * way < 4])
    for y in range(FOAM_CELL):
        for x in range(half - 6) if way > 0 else range(half + 6, FOAM_CELL):
            if plate.rows[y][x] in " a":
                plate.rows[y][x] = "F"
    for index in range(26):
        x, y = half + way * rng.between(16, 40), rng.between(0, FOAM_CELL - 1)
        plate.under(x, (y + 32 * age) % FOAM_CELL, "f")
        if index % 3 == 0:
            plate.under(x + 1, (y + 32 * age) % FOAM_CELL, "f")
    return plate


def foam_top(age):
    """The top of the broken part, over the wall: a line of lumps and the spray over them. Its line is in the middle of
    the cell, under it the wall of foam_body."""
    plate = Plate(FOAM_CELL, FOAM_CELL)
    half, rng = FOAM_CELL // 2, ASSETS.Rng(830)
    lumps = [lump for lump in everywhere(churn(age)) if lump[1] > half + 4]
    for index in range(FOAM_CELL // 8):
        x, high, radius = index * 8 + rng.between(-2, 2), rng.between(-4, 7), rng.between(50, 100) / 10
        beat = (0, 2, 3, 1)[(age + index) % FRONT_AGES]
        for across in (-FOAM_CELL, 0, FOAM_CELL):
            lumps.append((x + across, half + high - beat, radius, -2))
            if index % 3 == 0:
                lumps.append((x + 4 + across, half - 8 - 2 * beat, radius * 0.45, -4))
    heap(plate, lumps, billows=[lump for lump in everywhere(billows(age)) if lump[1] > half])
    for y in range(half + 8, FOAM_CELL):
        for x in range(FOAM_CELL):
            plate.under(x, y, "F")
    drops(plate, 835 + age, 46, (0, half - 26, FOAM_CELL - 1, half - 4))
    drops(plate, 845 + age, 14, (0, half - 40, FOAM_CELL - 1, half - 20))
    return plate


def foam_foot(age):
    """The foot of the broken part on the flat water: lumps that roll over their shadow, then lines of foam. Its line is
    in the middle of the cell, over it the wall of foam_body."""
    plate = Plate(FOAM_CELL, FOAM_CELL)
    half, rng = FOAM_CELL // 2, ASSETS.Rng(850)
    lumps = [lump for lump in everywhere(churn(age)) if lump[1] < half - 4]
    for index in range(FOAM_CELL // 8):
        x, low, radius = index * 8 + rng.between(-2, 2), rng.between(-5, 3), rng.between(50, 95) / 10
        beat = (0, 1, 2, 1)[(age + index) % FRONT_AGES]
        for across in (-FOAM_CELL, 0, FOAM_CELL):
            lumps.append((x + across, half + low + beat, radius, 6))
    shadow(plate, lumps, 1, 5)
    heap(plate, lumps, billows=[lump for lump in everywhere(billows(age)) if lump[1] < half])
    for y in range(half - 4):
        for x in range(FOAM_CELL):
            if plate.rows[y][x] in " a":
                plate.rows[y][x] = "F"
    for _ in range(26):
        x, y, long = rng.between(0, FOAM_CELL - 1), rng.between(half + 12, half + 30), rng.between(5, 16)
        for step in range(long):
            column = (x + step + (0, 1, 2, 1)[age]) % FOAM_CELL
            if plate.rows[y][column] in " a":
                plate.rows[y][column] = "f" if y < half + 22 else "g"
    return plate


# ------------------------------------------------------------------------------------------------- front: the tube

TUBE_LINE = 16
# The heights of the wall a tube is drawn for: waves of 1, 1.5, 2, 2.5 and 3 meters.
TUBE_WALLS = (104, 136, 168, 200, 232)


# The oval of the opening, in parts of the wall: its middle, then half its size.
TUBE_OVAL = (0.52, 0.56, 0.62, 0.44)


def tube_left(wall):
    """The column of a cell of the tube that is on the edge of the foam."""
    return wall // 8 * 3


def tube_cell(wall):
    """The width and the height of a cell of the tube."""
    return wall // 16 * 26, wall + 24


def tube_place(x, y, wall):
    """Where a pixel is in the opening of a tube: from its middle, 1 on its edge, across and down."""
    left, top, wide, tall = TUBE_OVAL
    return ((x + 0.5 - tube_left(wall)) / wall - left) / wide, ((y + 0.5 - TUBE_LINE) / wall - top) / tall


def twist(across, down):
    """A number that grows with the turn around the middle, from 0 to 256, without any trigonometry."""
    part = down / (abs(across) + abs(down) + 1e-9)
    return round(64 * (part + 1 if across < 0 else 3 - part)) % 256


def tube_back(wall, age):
    """The inside of the tube, under the surfer: the wall that turns over, arc after arc from the dark at the side of
    the foam to the light of the open face; its roof and its floor stay in the shade longer."""
    plate = Plate(*tube_cell(wall))
    ripple, slow, drift = wavy(900, 256, 8), wavy(901, 256, 32), wavy(902, 64, 16) * 4
    for y in range(TUBE_LINE, TUBE_LINE + wall):
        for x in range(plate.width):
            across, down = tube_place(x, y, wall)
            if across * across + down * down > 1.06 and across < 0.1:
                continue
            arc = across - (0.62 if down < 0 else 0.42) * down * down + 1.5 * max(0.0, across - 0.7) ** 2
            tooth = 0.30 * slow[(y * 3 + 200) % 256] + 0.16 * ripple[(y * 2) % 256]
            deep = arc + tooth * (0.5 + 0.5 * ASSETS.smooth(arc + 1)) + (0, 0.02, 0.04, 0.02)[age]
            index = sum(deep >= limit for limit in (-0.62, -0.18, 0.42, 0.95))
            if index > 1 and down + 0.10 * slow[(x * 2) % 256] > 0.86:
                index = 1 if down > 0.93 else 2
            line, seen = ripple[round(arc * 150 + 512) % 256], drift[(y * 2 + round(arc * 60) + 512 + 16 * age) % 256]
            if index < 4 and line > 0.68 and seen > 0.45:
                index += 1
            if index < 4:
                plate.rows[y][x] = "Dbot"[index]
    return plate


def tube_front(wall, age):
    """The curtain of the tube, over the surfer: the lip thrown ahead that falls between the foam and the opening, with
    its white edge, its fingers, and the splash at its foot."""
    plate = Plate(*tube_cell(wall))
    ripple, edge = wavy(910, 256, 8), wavy(911, 256, 16)
    # what falls comes back at the same place after the 4 frames
    drip, tear = wavy(912, 64, 8) * 4, wavy(913, 64, 16) * 4
    scale = wall / 184
    for x in range(plate.width):
        for y in range(TUBE_LINE - 3, TUBE_LINE + wall):
            across, down = tube_place(x, y, wall)
            turn = twist(across, down) if across < 0 else round(128 + 70 * across) % 256
            finger = max(0.0, drip[(turn * 2 + 16 * age) % 256] - 0.5)
            torn = 5 * scale * (0.6 * edge[turn * 2 % 256] + 0.4 * tear[(turn + 16 * age) % 256] + finger)
            if across > 0:
                # over the opening the lip gets thinner ahead
                left = 1 - ASSETS.smooth(across / 1.25)
                top, low = TUBE_LINE - 3 * left, TUBE_LINE + 1 + (TUBE_OVAL[1] - TUBE_OVAL[3]) * wall * left
                rest = low + torn * left - 4 * scale * left - y
                if y < top or across > 1.25:
                    continue
            else:
                top = TUBE_LINE - 3
                rest = (math.sqrt(across * across + down * down) - 1) * TUBE_OVAL[3] * wall + torn - 4 * scale
                # its other side is torn, over the foam
                shreds = 16 * edge[y * 2 % 256] + 16 * tear[(y + 16 * age) % 256]
                if x < tube_left(wall) - 0.10 * wall - shreds * scale - 8:
                    continue
            if rest < 0:
                continue
            line = ripple[round(rest * 9 / scale + 8 * edge[turn]) % 256]
            broken = tear[(turn + round(rest * 3) + 16 * age) % 256]
            if rest < 1.5:
                letter = "F"
            elif rest < 5 * scale + 4 * edge[turn] or y - top < 3 or across < 0 and rest > (
                    20 + 26 * edge[(turn * 3) % 256]) * scale:
                letter = "f"
            else:
                letter = ("T" if broken > 0.3 else "u") if line > 0.60 else "u" if line > 0.36 else "e"
            plate.rows[y][x] = letter
    splash(plate, tube_left(wall) - 0.2 * wall, tube_left(wall) + 0.36 * wall, TUBE_LINE + wall, scale, age)
    return plate


def splash(plate, first, last, low, scale, age):
    """The white water where the curtain falls on the flat, higher at its end on the side of the foam."""
    rng, lumps = ASSETS.Rng(920), []
    for index in range(44):
        part = index / 43
        high = (1 - part) ** 1.3 * 26 * scale
        x, y = first + (last - first) * part + rng.between(-3, 3), low - rng.between(0, 100) / 100 * high
        beat = (0, 1, 2, 1)[(age + index) % FRONT_AGES]
        size = 2.4 + (1 - part) * rng.between(20, 52) / 10
        lumps.append((round(x), round(y - beat), size * (0.6 + 0.4 * scale), y / 8))
    heap(plate, lumps, billows=[(round(first + 14 * scale), low, 30 * scale, 0)])
    rng = ASSETS.Rng(925 + age)
    for _ in range(26):
        x = rng.between(round(first), round(last) + 14)
        high = 34 * scale * (1 - (x - first) / (last + 15 - first))
        plate.put(x, low - 6 - rng.between(0, round(high)), rng.pick("ffe"))


# The cells of what is thrown: the ball of foam, the spray, the trail.
SPRAY_CELL = 96


def ball(age, side):
    """The ball of white water that rolls at the foot of the foam, and behind the surfer in the tube, its tail
    behind."""
    plate = Plate(SPRAY_CELL, SPRAY_CELL)
    half, way, rng = SPRAY_CELL // 2, 1 if side == "right" else -1, ASSETS.Rng(930)
    lumps = []
    for index in range(46):
        x = rng.between(-34, 15)
        tall = 15 * math.sqrt(max(0.0, 1 - (x / 16) ** 2)) if x > 0 else 15 + x * 0.36
        y, beat = tall * rng.between(-100, 80) / 100, (age + index) % FRONT_AGES
        lumps.append((half + way * (x + (0, 1, 2, 1)[beat]), round(half + 4 + y + (0, -1, 0, 1)[beat]),
                      rng.between(28, 66) / 10, y / 5 + 4))
    shadow(plate, lumps, 2, 3)
    heap(plate, lumps, billows=[(half - 3 * way, half + 3, 18, 0), (half - 22 * way, half + 6, 14, 0)])
    rng = ASSETS.Rng(940 + age)
    for _ in range(34):
        x, y = rng.between(4, 32), rng.between(-26, 14)
        plate.under(half + way * x, half + y, rng.pick("ffe"))
    return plate


# The spray of a turn at each age: how far its rays start and end, how thick they are, and the drops.
FRONT_SPRAYS = ((0, 30, 3.4, 10), (4, 68, 2.6, 24), (36, 82, 1.2, 44), (62, 88, 0.0, 50))


def turn_spray(age, side):
    """The spray of a turn at the lip or of the rail, thrown up and back from a foot 12 pixels from the corner of the
    cell that is ahead, at the bottom: it bursts, opens as a fan, breaks, and falls in drops."""
    plate = Plate(SPRAY_CELL, SPRAY_CELL)
    way, rng = 1 if side == "right" else -1, ASSETS.Rng(960)
    foot = (SPRAY_CELL - 13 if way > 0 else 12), SPRAY_CELL - 13
    near, end, thick, count = FRONT_SPRAYS[age]
    rays = []
    for index in range(21):
        part = index / 20
        ahead, up = -1 + 1.15 * part, 0.42 + 0.62 * part
        long = math.sqrt(ahead * ahead + up * up)
        far = end * (0.62 + 0.38 * (index * 7 % 5) / 4)

        def at(reach, ahead=ahead / long, up=up / long):
            sag = 12 * (reach / 80) ** 2 * (1 + age / 3)
            return round(foot[0] + way * ahead * reach), round(foot[1] - up * reach + sag)
        rays.append((at(near), at((near + far) / 2), at(far)))
        for _ in range(count // 5):
            x, y = at(far + rng.between(-6, 9))
            plate.put(x + rng.between(-2, 2), y + rng.between(-2, 3), rng.pick("ffe"))
    if thick:
        mist = [pair for ray in rays for pair in zip(ray, ray[1:])]
        mist += [(one[1], other[1]) for one, other in zip(rays, rays[1:])]
        feet, ends = [ray[:2] for ray in rays], [ray[1:] for ray in rays]
        for reach, letter, parts in ((thick + 0.8, "g", mist), (thick, "e", feet), (thick - 0.6, "f", feet),
                                     (0.8 if age < 2 else 0.6, "f", ends)):
            for x, y in ASSETS.around(parts, reach):
                plate.put(x, y, letter)
    return plate


# The trail on the wall at each age: how far its edges are from its middle, how wide they are, what is left of them and
# of the film between them.
FRONT_TRAILS = ((3.0, 2.6, 1.0, 1.3), (4.5, 2.2, 0.85, 1.0), (6.5, 1.6, 0.6, 0.6), (8.5, 1.0, 0.35, 0.15))


def wall_trail(age, side):
    """The trail of the board on the wall, around the middle row of its cell. It joins itself, and is laid column by
    column where the board passed; the wall draws it up and out."""
    plate = Plate(SPRAY_CELL, SPRAY_CELL)
    half, wide, left, film = FRONT_TRAILS[age]
    bend = [wavy(970 + low, SPRAY_CELL, 8) for low in (0, 1)]
    tear = [wavy(972 + low, SPRAY_CELL, 4) for low in (0, 1)]
    holes = cloth(975, SPRAY_CELL, 32, 8, 4)
    for x in range(SPRAY_CELL):
        for y in range(-16, 16):
            low = 0 if y < 0 else 1
            edge = abs(y + 0.5) - half - (bend[low][x] - 0.5) * 3
            if abs(edge) < wide and tear[low][x] < 0.15 + left:
                plate.put(x, SPRAY_CELL // 2 + y, "f" if edge < 0.4 else "e")
            elif edge < 0 and holes[y + 16][x] < 0.75 * film:
                plate.put(x, SPRAY_CELL // 2 + y, "f" if holes[y + 16][x] < 0.3 * film else "g")
    return plate if side == "right" else plate.mirrored()


# ----------------------------------------------------------------------------------------------- front: the surfer

# The cell of the surfer seen from the front, and its pivot, the middle of the deck.
FRONT_CELL, FRONT_PIVOT = 96, (48, 64)
# The light on the surfer: from the left, above, and the side of the camera.
BODY_LIGHT = (-0.62, 0.52, 0.59)
# The lengths of the body in pixels: the thigh and the shin, the arm and the forearm, the head from the neck; then how far
# from its middle the water goes along a board, and its thickness.
LEG, ARM, HEAD_UP, BOARD_WIDE, BOARD_THICK = 12.5, 9.0, 7.5, 7.2, 1.7
# The tones of each material: in the light, else, away from it.
STUFFS = {"suit": "Nnd", "skin": "ssS", "hair": "Hhh", "zip": "yyy", "eye": "kkk"}
# The places of the fins by their number: how far ahead of the feet, and aside.
FIN_PLACES = {0: (), 1: ((-25.5, 0),), 2: ((-21.5, -4.5), (-21.5, 4.5)), 3: ((-21.5, -4.5), (-21.5, 4.5), (-25.5, 0)),
              4: ((-19.5, -4.8), (-19.5, 4.8), (-24.5, -3.2), (-24.5, 3.2))}
# The boards seen from the front are to the scale of the wave along it, the pixels of a meter of FrontTuning.java: twice
# the one of the boards seen from above. The tail is at the toes of the surfer that lies, at the same place whatever the
# length, so a longer board goes farther ahead, as it does from above.
FRONT_TUNING = ROOT / "game/src/main/java/com/b3dgs/swellwindow/front/FrontTuning.java"
FRONT_TAIL = -29.5


def sized(vector, length=1.0):
    """A vector with a length."""
    long = math.sqrt(sum(part * part for part in vector)) or 1.0
    return tuple(part * length / long for part in vector)


def added(one, other, times=1.0):
    """A point moved along a vector."""
    return tuple(first + second * times for first, second in zip(one, other))


def dot(one, other):
    """How much two vectors go the same way."""
    return sum(first * second for first, second in zip(one, other))


def cross(one, other):
    """The vector across two others."""
    return (one[1] * other[2] - one[2] * other[1], one[2] * other[0] - one[0] * other[2],
            one[0] * other[1] - one[1] * other[0])


@functools.cache
def front_scale():
    """The pixels of a meter in the view from the front, from FrontTuning.java."""
    found = re.search(r"\bdouble METER = ([0-9.]+);", FRONT_TUNING.read_text(encoding="utf-8"))
    if not found:
        sys.exit(f"METER not found in {FRONT_TUNING}")
    return float(found.group(1))


def front_length(name):
    """The length of a board seen from the front, in pixels."""
    return math.floor(front_scale() * ASSETS.board_meters(name) + 0.5)


def bent(root, end, length, hint):
    """The joint in the middle of a limb of two equal parts, that bends to a side, and its end, brought back when it is
    too far."""
    way = added(end, root, -1)
    far = math.sqrt(dot(way, way))
    if far > 1.98 * length:
        end = added(root, way, 1.98 * length / far)
        way, far = added(end, root, -1), 1.98 * length
    aside = added(hint, way, -dot(hint, way) / (far * far or 1.0))
    return added(added(root, way, 0.5), sized(aside), math.sqrt(max(0.0, length * length - far * far / 4))), end


class Puppet:
    """The surfer and its board as solids: x to the right of the screen, y up, z toward the camera, from the pivot. The
    front one shows at each pixel, in the three tones of what it is made of."""

    def __init__(self, nose, deck, middle=(0, 0)):
        self.turn(nose, deck, middle)
        # at each pixel: how far to the front, the letter, and the part it belongs to
        self.cells, self.count = {}, 0

    def place(self, spot):
        """A spot of the board, ahead, to the side of the toes and over the deck, on the screen."""
        return added(self.way(spot), self.middle)

    def way(self, spot):
        """A way from the board on the screen."""
        return tuple(self.nose[axis] * spot[0] + self.toes[axis] * spot[1] + self.deck[axis] * spot[2]
                     for axis in range(3))

    def turn(self, nose, deck, middle=(0, 0)):
        """Gives the way of the nose and the one the deck faces, and where their middle is."""
        self.nose = sized(nose)
        self.deck = sized(added(deck, self.nose, -dot(deck, self.nose)))
        self.toes, self.middle = cross(self.nose, self.deck), (*middle, 0)

    def lower(self):
        """The side of the board that is lower on the screen: 1 for the toes."""
        return 1 if self.toes[1] < 0 else -1

    def solid(self, start, end, radii, stuff, paint=None):
        """A limb between two places, round, its radius from one to the other."""
        self.count += 1
        (x, y, z), (to_x, to_y, to_z), (thick, thin) = start, end, radii
        across, up = to_x - x, to_y - y
        long, reach = across * across + up * up, max(radii) + 1
        for column in range(math.floor(min(x, to_x) - reach), math.ceil(max(x, to_x) + reach) + 1):
            for row in range(math.floor(min(-y, -to_y) - reach), math.ceil(max(-y, -to_y) + reach) + 1):
                here, high = column + 0.5, -row - 0.5
                part = ((here - x) * across + (high - y) * up) / long if long > 0.01 else 1.0 if to_z > z else 0.0
                part = min(1.0, max(0.0, part))
                radius = thick + (thin - thick) * part
                right, over = here - x - across * part, high - y - up * part
                left = radius * radius - right * right - over * over
                if left <= 0:
                    continue
                out = math.sqrt(left)
                depth = z + (to_z - z) * part + out
                if (column, row) in self.cells and self.cells[column, row][0] >= depth:
                    continue
                normal = right / radius, over / radius, out / radius
                tones = STUFFS[paint(normal) if paint else stuff]
                light = dot(normal, BODY_LIGHT)
                self.cells[column, row] = depth, tones[0 if light > 0.62 else 1 if light > 0.08 else 2], self.count

    def board(self, name):
        """The board of a name: its deck or its bottom, whichever is seen, then its rail where neither is. It has the outline
        and the parts of the one seen from above, at its own scale."""
        self.count += 1
        _, inches, outline = UI.BOARDS[name]
        length, wide = front_length(name), inches * 0.0254 * front_scale() / 2
        # the parts of the board are given at the scale of the one seen from above
        small, seen = inches * ASSETS.BOARD_WIDE / wide, 0 if self.deck[2] > 0 else 2
        surface, rail, steps = {}, {}, round(length * 2.5)
        for index in range(steps + 1):
            along = index / steps
            at, bend = 100 * (1 - along), 2 * along - 1
            half = max(0.6, wide * UI.breadth(outline, at) / 100)
            lift = 4.0 * max(0.0, bend) ** 3 + 1.2 * max(0.0, -bend) ** 3
            for layer, cells in enumerate(surface if layer == seen else rail for layer in range(3)):
                middle = self.place((FRONT_TAIL + along * length, 0, lift - BOARD_THICK * layer / 2))
                for side in range(-14, 15):
                    aside = side / 14 * half
                    away = abs(aside) * small
                    # the two tails of a fish
                    if name == "fish" and at > 84 and away < (at - 84) * 0.25:
                        continue
                    x, y, z = (middle[axis] + self.toes[axis] * aside for axis in range(3))
                    pixel = math.floor(x), math.floor(-y)
                    far = (x - pixel[0] - 0.5) ** 2 + (-y - pixel[1] - 0.5) ** 2
                    if pixel not in cells or far < cells[pixel][0]:
                        cells[pixel] = far, z, (away, half * small - away - 1, at, 1 if side > 0 else -1)
        self.painted(name, surface, rail)

    def painted(self, name, surface, rail):
        """Paints the board: the edge that takes the light, those that do not, the rail in the shade, and the parts inside."""
        whole = set(surface) | set(rail)
        for (x, y), (_, z, spot) in {**rail, **surface}.items():
            open_sides = [(dx, dy) for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)) if (x + dx, y + dy) not in whole]
            if open_sides:
                light = sum(dx * BODY_LIGHT[0] - dy * BODY_LIGHT[1] for dx, dy in open_sides)
                letter = "1" if light > 0.3 else "3" if light < -0.3 else "2"
            elif (x, y) not in surface:
                letter = "3"
            else:
                letter = ASSETS.board_letter(name, spot, (x, y))
            self.cells[x, y] = z, letter, self.count

    def fins(self, count):
        """The fins under the board, a letter of their own, when its bottom is seen."""
        self.count += 1
        if self.deck[2] < 0.25:
            for ahead, aside in FIN_PLACES[count]:
                for down in range(12):
                    for wide in range(-6, 7):
                        if abs(wide) / 6 < 1 - down / 14:
                            x, y, z = self.place((ahead - down / 5 + wide / 2.4, aside, -BOARD_THICK - down / 2.4))
                            pixel = math.floor(x), math.floor(-y)
                            if pixel not in self.cells or self.cells[pixel][0] < z:
                                self.cells[pixel] = z, "fin", self.count

    def body(self, hips, neck, hands, look, feet=((10, 0), (-13, 0)), twist=(1, 0, 0),
             knees=((0.25, 1, 0.5), (0.3, 1, 0.5)), elbows=((0.2, -0.4, -0.8), (-0.2, -0.4, -0.8)),
             nod=(0.15, 0.2, 1), lifted=(0, 0)):
        """The body on the deck, in spots of the board: the hips, the neck, the hand and the foot in front then those
        behind, where it looks, the way from the shoulder behind to the one in front, and where the knees and the elbows
        go."""
        self.dressed(self.place(hips), self.place(neck), [self.place(hand) for hand in hands], self.way(look),
                     [(self.place((x, y - 1.5, 1.6 + up)), self.place((x + 0.8, y + 4.2, 1.2 + up)))
                      for (x, y), up in zip(feet, lifted)],
                     self.way(twist), [self.way(knee) for knee in knees], [self.way(elbow) for elbow in elbows],
                     self.way(nod))

    def dressed(self, hips, neck, hands, look, feet, twist, knees, elbows, nod):
        """The body on the screen."""
        spine = added(neck, hips, -1)
        twist = sized(added(twist, spine, -dot(twist, spine) / dot(spine, spine)))
        chest = cross(twist, sized(spine))
        for side, foot, knee in zip((1, -1), feet, knees):
            top = added(hips, twist, 2.6 * side)
            joint, ankle = bent(top, foot[0], LEG, knee)
            self.solid(top, joint, (4.1, 3.2), "suit")
            shin = added(joint, added(ankle, joint, -1), 0.72)
            self.solid(joint, shin, (3.1, 2.3), "suit")
            self.solid(shin, ankle, (1.9, 1.6), "skin")
            self.solid(ankle, added(foot[1], added(ankle, foot[0], -1)), (1.8, 1.5), "skin")
        ribs = added(hips, spine, 0.72)
        self.solid(hips, ribs, (4.4, 5.0), "suit")
        self.solid(added(ribs, twist, -2.6), added(ribs, twist, 2.6), (4.3, 4.3), "suit")
        if chest[2] < 0.15:
            back = [added(added(hips, spine, part), chest, -5.2) for part in (0.95, 0.42)]
            self.solid(*back, (0.75, 0.75), "zip")
        for side, hand, elbow in zip((1, -1), hands, elbows):
            top = added(added(hips, spine, 0.88), twist, 5.2 * side)
            joint, wrist = bent(top, hand, ARM, elbow)
            self.solid(top, joint, (2.8, 2.2), "suit")
            cuff = added(joint, added(wrist, joint, -1), 0.72)
            self.solid(joint, cuff, (2.2, 1.7), "suit")
            self.solid(cuff, wrist, (1.6, 2.0), "skin")
        self.skull(added(neck, sized(nod), HEAD_UP), neck, look, sized(nod))

    def skull(self, middle, neck, look, up):
        """The head: the hair, the face on the side it looks at, the eyes."""
        look = sized(added(look, up, -dot(look, up)))
        aside = cross(look, up)
        self.solid(neck, middle, (2.2, 2.2), "skin")

        def paint(normal):
            ahead, high = dot(normal, look), dot(normal, up)
            return "skin" if ahead > 0.22 and high < 0.42 + 0.2 * ahead or ahead > -0.1 and high < -0.55 else "hair"
        self.solid(middle, middle, (5.4, 5.4), "hair", paint)
        for side in (-1, 1):
            way = sized(added(added(look, aside, 0.42 * side), up, 0.02))
            if way[2] > 0.25:
                x, y, z = added(middle, way, 5.0)
                self.cells[math.floor(x), math.floor(-y)] = z + 2, "k", self.count

    def picture(self):
        """The letters by pixel: a line where a part passes before another one, and around the whole."""
        letters = {}
        for (x, y), (depth, letter, part) in self.cells.items():
            for beside in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                other = self.cells.get(beside)
                if other and other[2] != part and other[0] > depth + 3.2 and letter in "Nnd":
                    letter = "d"
            letters[x, y] = letter
        # a pixel alone among others of one color takes it
        for x, y in list(letters):
            beside = {letters.get(place) for place in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1))}
            if len(beside) == 1 and None not in beside and letters[x, y] != "k":
                letters[x, y] = beside.pop()
        around = {(x + dx, y + dy) for x, y in letters for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))}
        return {**dict.fromkeys(around, "d"), **letters}


# The way the deck faces on the wall in trim: up, and toward the camera as the wall does.
WALL = (0, 0.86, 0.5)


def stance(hips, neck, front, behind, **others):
    """A body on its feet: the hips, the neck, the hands."""
    return {"hips": hips, "neck": neck, "hands": (front, behind), "look": (1, 0.4, -0.05), **others}


# The frames of the take-off, from the last strokes to the feet: 25 of 0.05 second, 3 steps of the game each, the
# POPUP_SECONDS of FrontTuning.java in all.
TAKE_OFF = 25
# The strokes of the arms: the frame the hands leave the water for the deck, the frames of a turn of an arm, then the way of
# a hand in it, ahead, away from the middle of the board and over the deck, at each part of the turn.
STROKES, STROKE = 12, 10
STROKE_WAY = ((0, (20, 7, 5)), (0.15, (20, 9, 0)), (0.35, (11, 10, -4)), (0.55, (-3, 10, -4)), (0.68, (-9, 9, 3)),
              (0.85, (5, 11, 12)), (1, (20, 7, 5)))
# The frames the body goes through: the frame, the nose and the way the deck faces, the hips, the neck, the hands, the feet,
# how far they are lifted, the way across the shoulders, the knees, the elbows, the nod, then the size of the wash.
LYING = {"twist": (0, -1, 0), "knees": ((0, 0, -1), (0, 0, -1)), "elbows": ((-1, -0.6, 0.4), (-1, 0.6, 0.4)),
         "nod": (0.8, 0, 0.8), "look": (1, 0, 0.1), "hips": (-12, 0, 5), "neck": (5, 0, 11),
         "hands": ((8, -7, 1), (8, 7, 1)), "feet": ((-29, -4), (-29, 2)), "lifted": (0, 0)}
STANDING = {"twist": (1, 0, 0), "knees": ((0.25, 1, 0.5), (0.3, 1, 0.5)),
            "elbows": ((0.2, -0.4, -0.8), (-0.2, -0.4, -0.8)), "nod": (0.15, 0.2, 1), "look": (1, 0.4, -0.05),
            "feet": ((10, 0), (-13, 0)), "lifted": (0, 0)}
RISE = (
    # it lies, the wave lifts the tail
    (0, (0.95, -0.12, 0.35), (0.1, 0.84, 0.5), LYING, 12),
    (9, (0.91, -0.22, 0.38), (0.1, 0.8, 0.5), LYING, 20),
    # the hands on the deck, beside the chest
    (13, (0.9, -0.25, 0.38), (0.1, 0.8, 0.5),
     {**LYING, "neck": (5, 0, 10), "hands": ((6, -6, 1), (6, 6, 1))}, 24),
    # the arms push the chest up
    (15, (0.9, -0.28, 0.36), (0.12, 0.8, 0.5),
     {**LYING, "hips": (-11, 0, 8), "neck": (4, 0, 18), "hands": ((7, -6, 1), (7, 6, 1)), "feet": ((-28, -4), (-28, 2)),
      "nod": (0.5, 0, 1)}, 25),
    # the hips up, the feet leave the tail
    (17, (0.9, -0.29, 0.34), (0.14, 0.8, 0.5),
     {**LYING, "hips": (-9, 0, 14), "neck": (7, 0, 16), "hands": ((10, -6, 1), (9, 6, 1)), "feet": ((-13, -2), (-24, 1)),
      "lifted": (3, 1), "twist": (0.1, -1, 0), "knees": ((0.8, 0.4, 0.1), (0.6, 0.4, 0)), "nod": (0.7, 0, 0.8)}, 24),
    # the feet under the chest
    (19, (0.91, -0.3, 0.3), (0.15, 0.82, 0.5),
     {**STANDING, "hips": (-7, -1, 12), "neck": (6, 2, 17), "hands": ((13, -2, 3), (7, 7, 4)), "feet": ((6, -1), (-14, 0)),
      "lifted": (1, 0), "twist": (0.6, -0.7, 0), "knees": ((0.8, 0.8, 0.3), (0.5, 0.8, 0.2)), "nod": (0.6, 0.1, 0.9)}, 22),
    # low on its feet, the arms open
    (21, (0.93, -0.27, 0.22), (0.14, 0.85, 0.5),
     {**STANDING, "hips": (-5, -3, 10), "neck": (4, 3, 20), "hands": ((16, 7, 13), (-10, 7, 17)),
      "nod": (0.45, 0.3, 1)}, 19),
    # it stands, as in trim
    (24, (0.99, -0.05, 0.05), (0.03, 0.86, 0.5),
     {**STANDING, "hips": (-3, -4, 14), "neck": (2, 4, 27), "hands": ((18, 6, 24), (-16, 3, 30))}, 15),
)
# How far the tail throws the water as the surfer gets to its feet, by frame.
STAND_SPRAY = {18: 12, 19: 22, 20: 31, 21: 37, 22: 34, 23: 25, 24: 14}


def blended(one, other, part):
    """A value between two, whatever the numbers, the tuples of them or the parts of a body."""
    if isinstance(one, dict):
        return {name: blended(one[name], other[name], part) for name in one}
    if isinstance(one, tuple):
        return tuple(blended(first, second, part) for first, second in zip(one, other))
    return one + (other - one) * part


def take_off(rank, near):
    """A frame of the take-off, as those of front_poses: the last strokes of the surfer that lies on its board, then its
    chest up on its arms, its feet under it, and the surfer that stands, in the water its board throws. The last whole
    stroke is the one of the arm on the side of the camera: near is 1 when it is the one of the toes, or else -1."""
    after = next(index for index, key in enumerate(RISE) if index and key[0] >= rank)
    (start, *one), (end, *other) = RISE[after - 1], RISE[after]
    nose, deck, body, size = blended(tuple(one), tuple(other), (rank - start) / (end - start))
    water = [("wash", round(size))]
    if rank < STROKES:
        hands, elbows = [], []
        for side in (-1, 1):
            turn = (rank / STROKE + (0.65 if side == near else 0.15)) % 1
            last = next(index for index, (part, _) in enumerate(STROKE_WAY) if part > turn)
            (first, begin), (then, to) = STROKE_WAY[last - 1], STROKE_WAY[last]
            ahead, aside, over = blended(begin, to, (turn - first) / (then - first))
            hands.append((ahead, side * aside, over))
            elbows.append((-0.3, 0.8 * side, 1))
            if over < 1:
                water.append(("stroke", ahead, side * aside))
        # the last stroke ends on the deck
        rest = max(0.0, (rank - STROKES + 2) / 3)
        # the shoulders roll with the arms, and the feet beat
        roll = 0.22 * near * math.sin(math.tau * rank / STROKE)
        beat = math.sin(math.tau * rank / STROKE * 2)
        body = {**body, "hands": blended(tuple(hands), body["hands"], rest),
                "elbows": blended(tuple(elbows), body["elbows"], rest), "twist": (0, -1, roll * (1 - rest)),
                "lifted": (max(0.0, 2.5 * beat), max(0.0, -2.5 * beat))}
    if rank in STAND_SPRAY:
        water.append(("fan", -29, -10, (-0.7, 0.75), STAND_SPRAY[rank]))
    return nose, deck, body, tuple(water)


def front_poses(toes):
    """The frames of each animation, for a surfer who goes right; the wave is on the side of the toes (1) or of the
    heels (-1), so a spot nearer to it is that many times farther to the toes. A frame: the way of the nose, the one the
    deck faces, the body, then the water, and the board or the body that left its place."""
    trim = stance((-3, -4, 14), (2, 4, 28), (18, 6, 25), (-17, 3, 30))
    return {
        "popup": tuple(take_off(rank, -toes) for rank in range(TAKE_OFF)),
        "trim": (
            ((1, 0.03, 0), WALL, trim, (("wash", 14),)),
            ((1, -0.02, 0), WALL, stance((-3, -4, 13), (2, 4, 27), (19, 5, 22), (-18, 2, 27)), (("wash", 17),)),
        ),
        "pump": (
            ((0.92, -0.36, 0.15), (0.2, 0.86, 0.5),
             stance((-4, -5, 11), (5, 4, 22), (18, 8, 16), (-12, -2, 28), nod=(0.5, 0.2, 1)), (("wash", 15),)),
            ((0.96, -0.24, 0.1), (0.15, 0.86, 0.5),
             stance((-3, -4, 14), (4, 4, 27), (17, 7, 25), (-14, -2, 34), nod=(0.35, 0.2, 1)), (("wash", 17),)),
        ),
        "climb": (
            ((0.84, 0.5, -0.1), (-0.3, 0.8, 0.45),
             stance((-1, -4, 15), (5, 3, 28), (19, 5, 31), (-13, 4, 25), nod=(0.4, 0.2, 1)), (("wash", 15),)),
            ((0.8, 0.58, -0.1), (-0.36, 0.78, 0.45),
             stance((0, -4, 17), (5, 3, 31), (17, 4, 37), (-14, 5, 28), nod=(0.35, 0.2, 1)), (("wash", 17),)),
        ),
        "bottom-turn": (
            ((0.9, -0.3, 0.3), (0.28, 0.86, 0.12),
             stance((-3, 3 * toes, 10), (5, 7 * toes, 20), (17, 9 * toes, 22), (-3, 17 * toes, 8),
                    nod=(0.4, 0.3 * toes, 1)),
             (("wash", 18), ("fan", -28, -8, (-0.85, 0.5), 18))),
            ((1, 0.02, 0.05), (0.12, 0.9, -0.2),
             stance((-3, 4 * toes, 9), (5, 10 * toes, 19), (18, 12 * toes, 20), (2, 20 * toes, 5),
                    nod=(0.4, 0.3 * toes, 1)),
             (("wash", 22), ("fan", -30, -2, (-0.6, 0.6), 30))),
            ((0.86, 0.46, -0.1), (-0.3, 0.86, 0.1),
             stance((-1, 2 * toes, 13), (6, 6 * toes, 25), (18, 8 * toes, 32), (-9, 12 * toes, 16), nod=(0.4, 0.2, 1)),
             (("wash", 20), ("fan", -28, -8, (-0.9, 0.25), 24))),
        ),
        "top-turn": (
            ((0.42, 0.86, 0.05), (-0.62, 0.42, 0.6),
             stance((-1, -3, 12), (5, 1, 24), (18, 2, 24), (-3, -14, 26), look=(0.8, 0.6, 0), nod=(0.4, 0.2, 1)),
             (("wash", 16), ("fan", -28, -14, (-0.8, 0.5), 20))),
            ((0.86, 0.16, 0.62), (-0.42, 0.66, 0.62),
             stance((-3, -2, 10), (4, -1, 21), (14, -12, 20), (-14, 9, 27), look=(0.8, 0.5, -0.4),
                    twist=(1, -0.6, 0), nod=(0.4, -0.1, 1)),
             (("wash", 18), ("fan", -30, -4, (-0.35, 0.9), 44))),
            ((0.82, -0.44, 0.45), (0.05, 0.75, 0.6),
             stance((-5, -4, 10), (3, 1, 21), (16, -6, 20), (-13, 6, 28), look=(1, 0.3, -0.3), twist=(1, -0.4, 0),
                    nod=(0.3, 0.1, 1)),
             (("wash", 18), ("fan", -30, -10, (-0.55, 0.85), 34))),
        ),
        "cutback": (
            ((0.72, -0.12, 0.7), (-0.45, 0.66, 0.6),
             stance((-3, -3, 11), (2, 2, 24), (17, -8, 24), (-16, 7, 28), look=(1, -0.3, 0), twist=(1, -0.3, 0)),
             (("wash", 18), ("fan", -28, 8, (0.5, 0.8), 24))),
            ((-0.84, 0.05, 0.5), (-0.1, 0.72, 0.62),
             stance((-3, -3, 10), (4, 3, 21), (17, 7, 22), (-13, 1, 28), nod=(0.4, 0.2, 1)),
             (("wash", 20), ("fan", -30, 0, (0.55, 0.75), 38))),
            ((0.76, -0.3, 0.6), (0.05, 0.82, 0.5),
             stance((-3, -3, 12), (3, 2, 25), (17, 8, 26), (-16, -4, 28), look=(1, 0.4, 0), twist=(1, 0.2, 0)),
             (("wash", 18), ("fan", -28, 0, (-0.7, 0.6), 24))),
        ),
        "floater": (
            ((1, 0.1, 0.12), (-0.05, 0.95, 0.3),
             stance((-3, -4, 12), (2, 3, 25), (16, 7, 30), (-16, 0, 32)), (("chips", 0, 8, 30),)),
            ((0.98, -0.12, 0.15), (0.1, 0.95, 0.3),
             stance((-3, -4, 10), (3, 3, 22), (17, 6, 24), (-16, 0, 30), nod=(0.3, 0.2, 1)), (("chips", -4, 8, 32),)),
        ),
        "tube": (
            ((1, 0.02, 0.08), (0, 0.88, 0.46),
             stance((-7, -3, 8), (3, 3, 15), (19, 4, 15), (-10, 15 * toes, 17), nod=(0.7, 0.2, 0.8)),
             (("wash", 16),)),
            ((1, -0.03, 0.08), (0, 0.88, 0.46),
             stance((-7, -3, 7), (3, 3, 14), (20, 5, 12), (-12, 15 * toes, 14), nod=(0.75, 0.2, 0.75)),
             (("wash", 19),)),
        ),
        "air": (
            ((0.62, 0.74, 0.2), (-0.55, 0.45, 0.6),
             stance((-3, -3, 10), (4, 4, 21), (17, -3, 25), (-14, 4, 27), nod=(0.4, 0.2, 1)),
             (("rain", -18, 24, 14),)),
            ((0.97, 0.14, 0.25), (-0.1, 0.78, 0.6),
             stance((-3, -4, 9), (3, 5, 18), (6, 8, 2), (-15, -4, 28), nod=(0.35, 0.3, 1),
                    elbows=((1, 0.4, 0), (-0.2, -0.4, -0.8))),
             (("rain", -26, 10, 16),)),
            ((0.8, -0.48, 0.35), (0.3, 0.78, 0.5),
             stance((-4, -4, 11), (3, 3, 23), (15, 8, 30), (-15, -3, 32), nod=(0.3, 0.2, 1)),
             (("rain", -24, -8, 14),)),
        ),
        "fall": (
            ((0.94, 0.3, 0.15), (-0.2, 0.7, 0.65),
             stance((-9, -7, 13), (-13, -10, 27), (0, -14, 38), (-24, -6, 34), look=(1, 0.4, 0.2), nod=(-0.1, -0.1, 1),
                    feet=((8, 0), (-13, -1)), lifted=(4, 0)),
             (("wash", 16), ("fan", -28, -10, (-0.8, 0.5), 20))),
            ((0.6, 0.76, 0.25), (-0.7, 0.4, 0.5),
             {"hips": (0, 0, 0), "neck": (-4, 3, 15), "hands": ((8, 6, 26), (-20, 4, 20)), "look": (0.6, 1, 0.3),
              "feet": ((17, 6), (13, -8)), "lifted": (4, -8), "nod": (-0.2, 0.2, 1), "knees": ((0.6, 1, 1), (1, 1, 0))},
             (("rain", -6, 14, 18),), {"board": (17, -2), "body": ((0.9, 0.3, 0.2), (-0.5, 0.8, 0.3), (-15, 4))}),
            ((0.25, 0.9, 0.3), (-0.7, 0.2, 0.65),
             {"hips": (0, 0, 0), "neck": (15, 2, -5), "hands": ((29, -6, -1), (24, 12, -8)), "look": (1, 0, -0.4),
              "feet": ((-15, 5), (-19, -5)), "lifted": (12, 4), "nod": (1, 0, -0.2), "knees": ((0, 1, 1), (0, 1, 1)),
              "twist": (0, -1, 0.3)},
             (("burst", -6, 6, 24),), {"board": (24, -10), "body": ((0.3, -0.9, 0.2), (0.8, 0.4, 0.4), (-12, -16))}),
            ((0.45, 0.8, 0.3), (-0.6, 0.3, 0.65), None, (("burst", -2, 6, 30),), {"board": (16, -8)}),
        ),
    }


# The seconds of a frame of each animation, and how it plays.
FRONT_PLAYS = {"popup": (0.05, "once"), "trim": (0.25, "loop"), "pump": (0.2, "loop"), "climb": (0.2, "loop"),
               "bottom-turn": (0.18, "once"), "top-turn": (0.16, "once"), "cutback": (0.25, "once"),
               "floater": (0.2, "loop"), "tube": (0.25, "loop"), "air": (0.3, "once"), "fall": (0.15, "once")}


# The frames of each animation.
FRONT_COUNTS = {name: len(frames) for name, frames in front_poses(1).items()}


class Water:
    """The water around the surfer in a cell, under it and over it: letters by pixel from the pivot."""

    def __init__(self, way, puppet, seed):
        self.puppet = puppet
        self.way, self.rng, self.under, self.over = way, ASSETS.Rng(seed), {}, {}

    def lumps(self, cells, lumps):
        """White water, its lumps by their place on a surfer who goes right."""
        plate = Plate(FRONT_CELL, FRONT_CELL)
        x, y = FRONT_PIVOT
        heap(plate, [(x + self.way * across, y + down, radius, front) for across, down, radius, front in lumps])
        for row in range(FRONT_CELL):
            for column in range(FRONT_CELL):
                if plate.rows[row][column] != " ":
                    cells[column - x, row - y] = plate.rows[row][column]

    def spot(self, ahead, aside):
        """A spot of the board on the cell of a surfer who goes right, down the screen."""
        x, y, _ = self.puppet.place((ahead, aside * BOARD_WIDE * self.puppet.lower(), 0))
        return self.way * x, -y

    def wash(self, size):
        """The water that the board parts: a line of foam along the rail that is in the wall, from the feet back, that
        opens and breaks behind the tail."""
        some = []
        for index in range(size):
            part = (index + self.rng.between(0, 9) / 10) / size
            ahead = -6 - 33 * part
            x, y = self.spot(ahead, 0.9 if ahead > -30 else 0.2)
            wide = 1.2 + 2.6 * part
            some.append((x, y + self.rng.between(-10, 10) / 10 * wide, 1.3 + 1.6 * (1 - abs(2 * part - 1.1)),
                         index % 3))
            if index % 2:
                place = self.pixel(x - self.rng.between(2, 9), y + self.rng.between(-6, 4))
                self.under.setdefault(place, "f")
        self.lumps(self.over, [(round(x), round(y), radius, front) for x, y, radius, front in some])

    def fan(self, first, last, way, reach):
        """The spray thrown from the rail, between two spots along it: streaks, their mist, then drops."""
        start, end = self.spot(first, 0.8), self.spot(last, 0.8)
        rays = []
        for index in range(13):
            part = index / 12
            foot = start[0] + (end[0] - start[0]) * part, start[1] + (end[1] - start[1]) * part
            ahead = sized((way[0] - way[1] * (part - 0.5), way[1] + way[0] * (part - 0.5)))
            far = reach * (0.6 + 0.4 * (index * 7 % 5) / 4) * (1 - 0.45 * part)
            rays.append([self.pixel(foot[0] + ahead[0] * far * at, foot[1] - ahead[1] * far * at + 6 * at * at)
                         for at in (0, 0.3, 0.55, 0.75, 0.9, 1.0, 1.1)])
        mist = [(one[at], other[at]) for one, other in zip(rays, rays[1:]) for at in (1, 2)]
        mist += [(ray[at], ray[at + 1]) for ray in rays for at in (0, 1, 2)]
        for reached, letter, parts in ((1.6, "g", mist), (1.7, "e", [ray[:2] for ray in rays]),
                                       (1.2, "f", [ray[:2] for ray in rays]), (0.6, "f", [ray[1:3] for ray in rays])):
            for place in ASSETS.around(parts, reached):
                self.under[place] = letter
        for ray in rays:
            for x, y in ray[3:]:
                self.under[x + self.rng.between(-1, 1), y + self.rng.between(-1, 1)] = "f"

    def pixel(self, x, y):
        """The pixel of a place on a surfer who goes right."""
        return math.floor(self.way * x), math.floor(y)

    def stroke(self, ahead, aside):
        """The water a hand opens beside the board, over the hand on the side of the camera."""
        x, y, z = self.puppet.way((ahead, aside, -1))
        near = z > self.puppet.way((ahead, 0, -1))[2]
        column, row = round(self.way * x), round(-y)
        self.lumps(self.over if near else self.under,
                   [(column + across, row + down, radius, front)
                    for across, down, radius, front in ((0, 1, 2.8, 2), (-4, 1, 2.2, 1), (3, 2, 1.7, 1), (-7, 2, 1.5, 0))])
        for index in range(5):
            place = self.pixel(column + self.rng.between(-9, 5), row - self.rng.between(1, 6))
            self.under[place] = "fe"[index % 2]

    def rain(self, x, y, count):
        """The drops that leave the board in the air."""
        for index in range(count):
            place = self.pixel(x + self.rng.between(-8, 6), y + self.rng.between(-3, 14))
            self.under[place] = "fe"[index % 2]
            if index % 3 == 0:
                self.under[place[0], place[1] + 1] = "F"

    def chips(self, x, y, count):
        """The foam under the board on the broken part."""
        self.lumps(self.over, [(x + self.rng.between(-31, 27), y + self.rng.between(-2, 4),
                                self.rng.between(16, 40) / 10, index % 4) for index in range(count)])

    def burst(self, x, y, size):
        """The splash of a fall."""
        some = []
        for index in range(size * 2):
            across, down = self.rng.between(-size, size), self.rng.between(-size // 2, size // 3)
            if across * across + 4 * down * down < size * size:
                some.append((x + across, y + down, self.rng.between(35, 75) / 10, down // 3 + 4))
        self.lumps(self.over, some)
        for index in range(size * 2):
            across = self.rng.between(-size - 6, size + 6)
            place = self.pixel(x + across, y - self.rng.between(size // 3, size + 8) + abs(across) // 2)
            self.under.setdefault(place, "ffe"[index % 3])


def front_puppet(name, rank, side):
    """The board of a frame of the surfer seen from the front, not drawn yet, then the way its body is turned to, if it left
    its board."""
    way = 1 if side == "right" else -1
    nose, deck, _, _, *apart = front_poses(-way)[name][rank]
    apart = apart[0] if apart else {}

    def turned(nose, deck, middle):
        return (nose[0] * way, *nose[1:]), (deck[0] * way, *deck[1:]), (middle[0] * way, -middle[1])
    return Puppet(*turned(nose, deck, apart.get("board", (0, 0)))), turned(*apart["body"]) if "body" in apart else None


@functools.cache
def front_surfer(name, rank, side):
    """A frame of the surfer seen from the front, without its board: the pixels of the water under it, of its body and of
    the water over it, all together; then those of its body with their depth, and those of the water over it."""
    way = 1 if side == "right" else -1
    nose, deck, body, water, *_ = front_poses(-way)[name][rank]
    puppet, apart = front_puppet(name, rank, side)
    if apart:
        puppet.turn(*apart)
    if body:
        puppet.body(**body)
    figure = puppet.picture()
    puppet.turn((nose[0] * way, *nose[1:]), (deck[0] * way, *deck[1:]))
    # the water of the take-off, whose frames are short, changes at every second one
    seed = rank // 2 if name == "popup" else 10 * list(FRONT_PLAYS).index(name) + rank
    around = Water(way, puppet, 1000 + seed)
    for kind, *values in water:
        getattr(around, kind)(*values)
    return {**around.under, **figure, **around.over}, puppet.cells, set(around.over)


@functools.cache
def front_board(board, name, rank, side, fins=0):
    """The pixels of a board under the surfer of a frame, with some fins: what shows of it only, so the game lays it over
    the surfer. The feet, the hands and the water that hide it are left out."""
    puppet, _ = front_puppet(name, rank, side)
    puppet.board(board)
    whole = set(puppet.cells)
    puppet.fins(fins)
    surfer, body, over = front_surfer(name, rank, side)
    shown = {place: letter for place, (depth, letter, _) in puppet.cells.items()
             if place not in over and (place not in body or body[place][0] <= depth)}
    cells = {}
    if name not in ("air", "floater", "fall"):
        cells.update({(x + 2, y + 4): "a" for x, y in whole if (x + 2, y + 4) not in surfer})
    around = {(x + dx, y + dy) for x, y in shown for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))}
    # the rim, but where the surfer or the water has its own
    cells.update({place: "k" for place in around
                  if place not in puppet.cells and place not in over and surfer.get(place, "g") in "gfeF"})
    return {**cells, **shown}


# ------------------------------------------------------------------------------------------- front: the sheets

FRONT_WAVES = ("front-face", "front-lip", "front-foam", "front-water", "front-spray",
               *(f"front-tube-{wall}" for wall in TUBE_WALLS))

TUBE_SHEETS = FRONT_WAVES[-len(TUBE_WALLS):]


def both(name, draw, ages=FRONT_AGES):
    """The cells of a piece for the two ways: the second one is the first one the other way."""
    cells = [draw(age) for age in range(ages)]
    return {f"{name}_right": cells, f"{name}_left": [cell.mirrored() for cell in cells]}


def front_cells(sheet):
    """The cells of a sheet of the wave by the name of their animation, by rows of the sheet."""
    if sheet == "front-face":
        walls = {name: face(name) for name in FACES}
        return {**{f"{name}_right": [cell] for name, cell in walls.items()},
                **{f"{name}_left": [cell.mirrored()] for name, cell in walls.items()}}
    if sheet == "front-lip":
        return {**both("crest", crest), **both("soft", lambda age: lip_soft(age, False)),
                **both("soft-end", lambda age: lip_soft(age, True)), **both("throw", lambda age: lip_throw(age, False)),
                **both("throw-end", lambda age: lip_throw(age, True))}
    if sheet == "front-foam":
        return {name: [draw(age) for age in range(FRONT_AGES)] for name, draw in (
            ("body", foam_body), ("top", foam_top), ("foot", foam_foot),
            ("edge_right", lambda age: foam_edge(age, "right")), ("edge_left", lambda age: foam_edge(age, "left")))}
    if sheet == "front-water":
        return {"sky-high": [sky(True)], "sky-low": [sky(False)], "sea": [offing(age) for age in range(SMOOTH_AGES)],
                **{f"cloud-{which + 1}": [cloud(which)] for which in range(4)},
                "trough": [flat("trough", age) for age in range(SMOOTH_AGES)],
                "flat": [flat("flat", age) for age in range(SMOOTH_AGES)], **both("shade", foot)}
    if sheet == "front-spray":
        return {f"{name}_{side}": [draw(age, side) for age in range(FRONT_AGES)] for name, draw in (
            ("ball", ball), ("spray", turn_spray), ("trail", wall_trail)) for side in FRONT_SIDES}
    wall = int(sheet.rpartition("-")[2])
    return {**both("back", lambda age: tube_back(wall, age)), **both("curtain", lambda age: tube_front(wall, age))}


# The boards seen from the front: a sheet for each shape, all with the same cells, their pivot the one of the surfer. The
# fins show where the bottom of the board does, in one animation: it has cells for each number of them.
FRONT_BOARD, FRONT_BOARD_CELL, FRONT_BOARD_PIVOT, FRONT_BOARD_COLUMNS = "front-board", (124, 100), (62, 67), 14
FRONT_BOARDS = {f"{FRONT_BOARD}-{name}": name for name in ASSETS.SHAPES_OF_BOARD}
FINNED = "bottom-turn"
# Its colors are the keys of the boards seen from above, that the game changes, and the one of the fins.
FRONT_BOARD_COLORS = {**{letter: (*color, 255) for letter, color in ASSETS.BOARD_COLORS.items()},
                      "a": EXTRA_COLORS["a"], "fin": (94, 60, 142, 255)}


def front_board_frames():
    """The frames of a board seen from the front by the name of their animation: those of the surfer, in its order, then
    those with fins. Each is a pose, its rank, its side and the number of fins."""
    poses = front_poses(1)
    return {**{f"{name}_{side}": [(name, rank, side, 0) for rank in range(len(poses[name]))]
               for side in FRONT_SIDES for name in FRONT_PLAYS},
            **{f"{FINNED}-fins-{fins}_{side}": [(FINNED, rank, side, fins) for rank in range(len(poses[FINNED]))]
               for fins in FIN_PLACES if fins for side in FRONT_SIDES}}


def front_board_cell(name, frame):
    """A frame of a board seen from the front, as an image."""
    image, (across, down) = Image.new("RGBA", FRONT_BOARD_CELL, CLEAR), FRONT_BOARD_PIVOT
    for (x, y), letter in front_board(name, *frame).items():
        if not (0 <= x + across < image.width and 0 <= y + down < image.height):
            raise ValueError(f"the {name} leaves its cell in {frame}, at {x}, {y}")
        image.putpixel((across + x, down + y), FRONT_BOARD_COLORS[letter])
    return image


def front_board_sheet(name):
    """The sheet of a board seen from the front."""
    frames = [frame for some in front_board_frames().values() for frame in some]
    width, height = FRONT_BOARD_CELL
    image = Image.new("RGBA", (FRONT_BOARD_COLUMNS * width, -(-len(frames) // FRONT_BOARD_COLUMNS) * height), CLEAR)
    for index, frame in enumerate(frames):
        image.paste(front_board_cell(name, frame),
                    (index % FRONT_BOARD_COLUMNS * width, index // FRONT_BOARD_COLUMNS * height))
    return image


def mounted(name, rank, side, board="shortboard", fins=0):
    """A frame of the surfer seen from the front with its board over it, as the game lays them, in the cell of the board."""
    image = Image.new("RGBA", FRONT_BOARD_CELL, CLEAR)
    image.paste(surfer_image(name, rank, side), tuple(one - other for one, other in zip(FRONT_BOARD_PIVOT, FRONT_PIVOT)))
    image.alpha_composite(front_board_cell(board, (name, rank, side, fins)))
    return image


def front_board_definition():
    """The definition of all the boards seen from the front."""
    animations, first = {}, 0
    for name, frames in front_board_frames().items():
        seconds, loop = FRONT_PLAYS[frames[0][0]]
        animations[name] = {"frames": list(range(first, first + len(frames))), "frameDuration": seconds, "loop": loop}
        first += len(frames)
    (width, height), (across, down) = FRONT_BOARD_CELL, FRONT_BOARD_PIVOT
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": f"{FOLDER}{next(iter(FRONT_BOARDS))}.png", "cellWidth": width, "cellHeight": height,
            "columns": FRONT_BOARD_COLUMNS, "rows": -(-first // FRONT_BOARD_COLUMNS), "pivotX": across, "pivotY": down,
            "animations": animations}


FRONT_COLUMNS = {"front-surfer": 17, "front-face": 3, "front-lip": 8, "front-water": 5}
# The seconds of a frame of the pieces, 1 for those that have one frame, and those that play once.
FRONT_SECONDS = {**dict.fromkeys(("sea", "trough", "flat"), SMOOTH_SECONDS), "spray": 0.09, "trail": 0.3}
FRONT_ONCE = ("spray", "trail")


@functools.cache
def front_frames(sheet):
    """The frames of a sheet of the front, as images, by the name of their animation."""
    if sheet == "front-surfer":
        poses = front_poses(1)
        return {f"{name}_{side}": [surfer_image(name, rank, side) for rank in range(len(poses[name]))]
                for side in FRONT_SIDES for name in FRONT_PLAYS}
    return {name: [Image.frombytes("RGBA", (cell.width, cell.height), cell.bytes()) for cell in cells]
            for name, cells in front_cells(sheet).items()}


# The layer of the surfer that the game tints, its wetsuit: the letters it covers, as grays.
SUIT_GRAYS = ASSETS.LAYERS[ASSETS.SURFER_SUIT]
FRONT_LAYERS = ("front-surfer-suit",)


def front_layer():
    """The layer of the wetsuit of the surfer seen from the front, in the same cells."""
    base = front_picture("front-surfer")
    colors = {COLORS[letter]: (gray, gray, gray, 255) for letter, gray in SUIT_GRAYS.items()}
    data, image = base.tobytes(), Image.new("RGBA", base.size, CLEAR)
    image.putdata([colors.get(tuple(data[place:place + 4]), CLEAR) for place in range(0, len(data), 4)])
    return image


def surfer_image(name, rank, side):
    """A frame of the surfer seen from the front, as an image, without its board."""
    image = Image.new("RGBA", (FRONT_CELL, FRONT_CELL), CLEAR)
    for (x, y), letter in front_surfer(name, rank, side)[0].items():
        place = x + FRONT_PIVOT[0], y + FRONT_PIVOT[1]
        if not (0 <= place[0] < FRONT_CELL and 0 <= place[1] < FRONT_CELL):
            if letter in FRONT_COLORS:
                continue
            raise ValueError(f"the surfer leaves its cell in {name}_{side}, at {x}, {y}")
        image.putpixel(place, FRONT_COLORS.get(letter) or COLORS[letter])
    return image


def front_picture(sheet):
    """The image of a sheet of the front: its cells by rows, in the order of their animations."""
    cells = [cell for frames in front_frames(sheet).values() for cell in frames]
    columns, (width, height) = FRONT_COLUMNS.get(sheet, 4), cells[0].size
    image = Image.new("RGBA", (columns * width, -(-len(cells) // columns) * height), CLEAR)
    for index, cell in enumerate(cells):
        image.paste(cell, (index % columns * width, index // columns * height))
    return image


def front_played(sheet):
    """The animations of a sheet of the front: their frames, the seconds of a frame, how they play."""
    found = {}
    for name, frames in front_frames(sheet).items():
        base = name.partition("_")[0]
        if sheet == "front-surfer":
            found[name] = len(frames), *FRONT_PLAYS[base]
        elif len(frames) == 1:
            found[name] = 1, 1, "once"
        else:
            found[name] = len(frames), FRONT_SECONDS.get(base, 0.15), "once" if base in FRONT_ONCE else "loop"
    return found


# ------------------------------------------------------------------------------------------------------- outputs

FRONT_SHEETS = ("front-surfer", *FRONT_WAVES)
SHEETS = ("wake", "lineup", "bubble", "manoeuvres", "manoeuvres-16", *FRONT_SHEETS)
PROVENANCE = FOLDER + "provenance.json"
OUTPUTS = tuple(FOLDER + name + kind for name in SHEETS for kind in (".png", ".json")) + tuple(
    f"{FOLDER}{name}.png" for name in (*FRONT_LAYERS, *FRONT_BOARDS)) + tuple(
    f"{FOLDER}{name}.json" for name in (*FRONT_LAYERS, FRONT_BOARD))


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
    if name in FRONT_LAYERS:
        return front_layer()
    if name in FRONT_BOARDS:
        return front_board_sheet(FRONT_BOARDS[name])
    if name == "wake":
        return assembled(wake_cells(), WAKE_CELL, PIECES * AGES, "wake")
    if name == "lineup":
        return assembled(lineup_cells(), WAKE_CELL, AGES, "lineup")
    if name == "bubble":
        return assembled(bubble_cells(), BUBBLE_CELL, AGES, "bubble")
    if name in FRONT_SHEETS:
        return front_picture(name)
    size = 16 if name.endswith("-16") else 32
    sheet = UI.Canvas(len(MANOEUVRES) * size, size)
    for index, manoeuvre in enumerate(MANOEUVRES):
        sheet.paste(icon(manoeuvre, size), index * size, 0)
    return sheet.image()


@functools.cache
def played(name):
    """The animations of a sheet, in the order of its cells: their frames, the seconds of a frame, how they play."""
    if name == "wake":
        return {animation: (AGES, SPRAY_SECONDS if animation.startswith("spray") else FADE_SECONDS, "once")
                for animation in wake_cells()}
    if name == "lineup":
        return {animation: (AGES, LINEUP_SECONDS, "loop") for animation in lineup_cells()}
    if name == "bubble":
        return {animation: (AGES, LINEUP_SECONDS if animation == "first" else BUBBLE_SECONDS, "loop")
                for animation in bubble_cells()}
    if name in FRONT_SHEETS:
        return front_played(name)
    return {manoeuvre: (1, 1, "once") for manoeuvre in MANOEUVRES}


def definition(name):
    """The sheet definition file of the engine: the grid, the pivot, the animations."""
    animations, first = {}, 0
    for animation, (count, seconds, loop) in played(name).items():
        animations[animation] = {"frames": list(range(first, first + count)), "frameDuration": seconds, "loop": loop}
        first += count
    if name in FRONT_SHEETS:
        width, height = next(iter(front_frames(name).values()))[0].size
        pivot = {"pivotX": FRONT_PIVOT[0], "pivotY": FRONT_PIVOT[1]} if name == "front-surfer" else {}
    else:
        width = height = {"wake": WAKE_CELL, "lineup": WAKE_CELL, "bubble": BUBBLE_CELL,
                          "manoeuvres": 32, "manoeuvres-16": 16}[name]
        pivot = {} if name.startswith("manoeuvres") else {"pivotX": width // 2, "pivotY": height // 2}
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": f"{FOLDER}{name}.png", "cellWidth": width, "cellHeight": height,
            "columns": picture(name).width // width, "rows": picture(name).height // height, **pivot,
            "animations": animations}


def write(folder):
    """Writes every output under a folder, with its provenance."""
    files = {}
    for output in OUTPUTS:
        name, kind = output.removeprefix(FOLDER).rsplit(".", 1)
        if kind == "png":
            image = picture(name)
            ASSETS.save(ASSETS.indexed(image) if name in FRONT_BOARDS else image, folder / output)
        else:
            if name in FRONT_LAYERS:
                content = ASSETS.layer_sheet(definition("front-surfer"), f"{FOLDER}{name}.png")
            else:
                content = front_board_definition() if name == FRONT_BOARD else definition(name)
            (folder / output).write_bytes(ASSETS.json_bytes(content))
        # the outlines of the boards are those of the shop
        tools = ["Python 3", *([f"Pillow {PIL.__version__}"] if kind == "png" else []), SCRIPT,
                 *(UI_SCRIPT for _ in range(name in FRONT_BOARDS))]
        files[f"{name}.{kind}"] = {"author": "Byron 3D Games Studio", "source": "generated",
                                   "license": "GPL-3.0-or-later", "tools": tools, "comment": "No generative model."}
    (folder / PROVENANCE).write_bytes(ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first)
        for cached in (picture, played, front_frames, front_surfer, front_board):
            cached.cache_clear()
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


def ridden(name, direction, rank):
    """A frame of the surfer on its shortboard, seen from above, as the game lays both, in the cells of the board."""
    size, half = ASSETS.BOARD_CELL, (ASSETS.BOARD_CELL - CELL) // 2
    first = ASSETS.board_moves()["animations"][f"{name}_{direction}"]["frames"][rank]
    whole = ASSETS.cell(ASSETS.board_sheet("shortboard"), size, first)
    body = ASSETS.cell(ASSETS.rider(), CELL, ASSETS.rider_moves()["animations"][f"{name}_{direction}"]["frames"][rank])
    # in the splash of a fall the board is over the surfer
    layers = [whole, Image.new("RGBA", whole.size, CLEAR)]
    layers[1].paste(body, (half, half))
    under, over = layers[::-1] if (name, rank) == ("fall", 2) else layers
    return Image.alpha_composite(under, over)


def preview_sheet():
    """The surfer in every direction, 3 times larger, then the wake as the game lays it, and its spray."""
    frames, left, top = [(name, rank) for name, (poses, _, _) in ANIMATIONS.items() for rank in range(len(poses))], 100, 40
    source = Image.new("RGBA", (len(frames) * ASSETS.BOARD_CELL, len(DIRECTIONS) * ASSETS.BOARD_CELL), CLEAR)
    for row, direction in enumerate(DIRECTIONS):
        for column, (name, rank) in enumerate(frames):
            source.paste(ridden(name, direction, rank), (column * ASSETS.BOARD_CELL, row * ASSETS.BOARD_CELL))
    whole = Image.new("RGBA", (source.width * 3 + left, source.height * 3 + top + 420), SEA)
    whole.alpha_composite(source.resize((source.width * 3, source.height * 3), Image.Resampling.NEAREST), (left, top))
    place = left
    for name, (poses, _, _) in ANIMATIONS.items():
        label(whole, name, (place + 6, 10), 2)
        whole.paste((*ASSETS.PALETTES["shallow-water"][1], 255), (place, 0, place + 1, top + source.height * 3))
        place += 3 * ASSETS.BOARD_CELL * len(poses)
    for row, direction in enumerate(DIRECTIONS):
        label(whole, direction, (6, top + row * 3 * ASSETS.BOARD_CELL + 90))
    wake = Image.new("RGBA", (whole.width // 3, 136), CLEAR)
    for index, (direction, (ahead, up)) in enumerate(DIRECTIONS.items()):
        place = 80 + index * 130 + round(40 * ahead), 50 - round(30 * up)
        lay(wake, direction, place, 5)
        wake.alpha_composite(ridden("ride", direction, 0), (place[0] - ASSETS.BOARD_PIVOT, place[1] - ASSETS.BOARD_PIVOT))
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
        layer.alpha_composite(ridden(name, direction, rank), (place[0] - ASSETS.BOARD_PIVOT, place[1] - ASSETS.BOARD_PIVOT))
    whole.alpha_composite(layer.resize(whole.size, Image.Resampling.NEAREST))
    return whole


# --------------------------------------------------------------------------------------- front: the composition

# The frame of the view, drawn twice as large; the row of the trough and the one of the horizon; how many columns and
# rows are laid at once.
VIEW_WIDTH, VIEW_HEIGHT, TROUGH, HORIZON, SLICE, ROW_SLICE = 640, 360, 298, 214, 2, 4


def wall_height(meters):
    """The height of the wall in the frame for a wave, where it is the highest."""
    return round(min(232, 40 + 64 * meters))


class View:
    """The view from the front, composed from the pieces as the game does, still. Everything is placed for a surfer who
    goes right, and laid the other way for one who goes left."""

    def __init__(self, meters, kind, side, edge, scroll=0, age=0, tube=False):
        self.wall, self.kind, self.side = wall_height(meters), kind, side
        self.edge, self.scroll, self.age, self.tube = edge, scroll, age, tube
        self.image = Image.new("RGBA", (VIEW_WIDTH, VIEW_HEIGHT), CLEAR)

    def cell(self, sheet, name, age=None):
        """A cell of a sheet of the front, the one of the side of the surfer when there are two."""
        frames = front_frames(sheet)
        some = frames.get(name) or frames[f"{name}_{self.side}"]
        return some[(self.age if age is None else age) % len(some)]

    def lay(self, cell, box, x, y):
        """Lays a part of a cell, its left, top, width and height as in the cell of a surfer who goes right."""
        left, top, width, height = box
        if self.side == "left":
            left, x = cell.width - left - width, VIEW_WIDTH - x - width
        cut, over = max(0, -x), max(0, -y)
        width, height = min(width, VIEW_WIDTH - x), min(height, VIEW_HEIGHT - y)
        if width > cut and height > over:
            part = cell.crop((left + cut, top + over, left + width, top + height))
            self.image.alpha_composite(part, (x + cut, y + over))

    def rise(self, x):
        """The part of the height of the wall at a column: all of it at the foam, less and less on the shoulder, and
        lower where it is broken."""
        ahead = x - self.edge
        if ahead < 0:
            return (0.95 if self.tube else 1) * (1 - 0.36 * ASSETS.smooth(-ahead / 210))
        if self.tube:
            if ahead < 90:
                return 1 - 0.05 * (1 - ahead / 90) ** 2
            ahead -= 70
        return 1 - 0.62 * ASSETS.smooth((ahead - 50) / 430)

    def trough(self, x):
        """The row of the trough at a column: it goes up a little on the shoulder."""
        return TROUGH - round(6 * (1 - self.rise(x)))

    def top(self, x):
        """The row of the lip at a column."""
        return self.trough(x) - round(self.wall * self.rise(x))

    def front(self, y):
        """How far the edge of the foam is at a row: the lip falls first on a hollow or steep wave, and the foam spills
        down from the lip on a mushy one."""
        high = (TROUGH - y) / self.wall
        if self.tube:
            return self.edge - round(0.10 * self.wall) - 14
        if self.kind == "soft":
            return round(self.edge + 26 - 90 * (1 - high) ** 1.4)
        return round(self.edge + 34 * high * high + 16 * max(0, 1 - 5 * high) - 6)

    def spot(self, x, high):
        """The row of the board on the wall, for a height from 0 to 1, over 1 in the air."""
        top, low = self.top(x) + 3, self.trough(x) - 9
        if high > 1:
            return top - round((high - 1) * 90)
        return round(low + (top - low) * high)

    def behind(self):
        """The sky, the sea far away, the wall with its shade, the flat water."""
        for x in range(0, VIEW_WIDTH, 256):
            for y in range(HORIZON - 256, HORIZON - 64, 64):
                self.lay(self.cell("front-water", "sky-high"), (0, 0, 256, 64), x, y)
            self.lay(self.cell("front-water", "sky-low"), (0, 0, 256, 64), x, HORIZON - 64)
            self.lay(self.cell("front-water", "sea"), (0, 0, 256, 64), x, HORIZON)
            self.lay(self.cell("front-water", "sea"), (0, 32, 256, 32), x, HORIZON + 64)
        for x, y, which in ((-40, 34, 1), (430, 12, 3), (270, 48, 2)):
            self.lay(self.cell("front-water", f"cloud-{which}"), (0, 0, 256, 64), x, y)
        for x in range(0, VIEW_WIDTH, SLICE):
            top, low, offset = self.top(x), self.trough(x), (x + self.scroll) % 256
            self.lay(self.cell("front-face", self.kind), (offset, 0, SLICE, low - top), x, top)
            tall = min(64, round((low - top) * 0.55))
            self.lay(self.cell("front-water", "shade"), (offset, 64 - tall, SLICE, tall), x, low - tall)
            self.lay(self.cell("front-water", "trough"), (offset, 0, SLICE, 64), x, low)
            self.lay(self.cell("front-water", "flat"), (offset, 0, SLICE, 64), x, low + 64)

    def lip(self):
        """The lip from the foam on: it crumbles or it is thrown, then it ends, then the crest that holds."""
        name, long = ("throw", 128) if self.kind == "hollow" else ("soft", 64 if self.kind == "soft" else 32)
        start = self.edge + 6
        for x in range(start, VIEW_WIDTH, SLICE):
            along = x - start
            if along < long:
                cell, offset = self.cell("front-lip", name), along - long + 128
            elif along < long + 128:
                cell, offset = self.cell("front-lip", f"{name}-end"), along - long
            else:
                cell, offset = self.cell("front-lip", "crest"), (x + self.scroll) % 128
            self.lay(cell, (offset, 0, SLICE, LIP_HEIGHT), x, self.top(x) - LIP_LINE)

    def foam(self):
        """The broken part: the wall of white water by rows, under the edge of each, then its top and its foot."""
        high = (TROUGH - self.top(self.edge)) // ROW_SLICE * ROW_SLICE
        for y in range(TROUGH - high, TROUGH, ROW_SLICE):
            front, offset = self.front(y), (y - TROUGH) % 128
            for x in range(front - 64, -128, -128):
                cell = self.cell("front-foam", "edge" if x == front - 64 else "body")
                hidden = next((some for some in range(0, 128, 4) if self.top(x + some) + 6 <= y), 128)
                self.lay(cell, (hidden, offset, 128 - hidden, ROW_SLICE), x + hidden, y)
        for x in range(0, self.edge + 10, SLICE):
            self.lay(self.cell("front-foam", "top"), ((x - self.edge) % 128, 0, SLICE, 80), x, self.top(x) - 60)
        last = self.front(TROUGH) - 4
        self.lay(self.cell("front-spray", "ball"), (0, 0, 96, 96), last - 48, TROUGH - 58)
        for x in range(last % SLICE, last, SLICE):
            self.lay(self.cell("front-foam", "foot"), ((x - last) % 128, 56, SLICE, 72), x, self.trough(x) - 8)

    def barrel(self, layer):
        """A layer of the tube, on its own columns: it follows the lip."""
        cell, first = self.cell(f"front-tube-{self.wall}", layer), self.edge - tube_left(self.wall)
        for x in range(0, cell.width, SLICE):
            top = self.top(max(first + x, self.edge)) - TUBE_LINE
            self.lay(cell, (x, 0, SLICE, TROUGH - top if layer == "back" else cell.height), first + x, top)

    def trail(self, x, path):
        """The trail of the board behind a column, along the heights it had, a few pixels each."""
        last = None
        for index, high in enumerate(path):
            column = x - 26 - SLICE * index
            cell, row = self.cell("front-spray", "trail", min(3, 4 * index // len(path))), self.spot(column, high) + 2
            last = row if last is None else last
            # where the board climbs or falls fast, pieces between fill the column
            steps = max(1, abs(row - last) // 3)
            for step in range(steps):
                self.lay(cell, ((column + self.scroll + 5 * step) % SPRAY_CELL // SLICE * SLICE, 32, SLICE, 32), column,
                         last + (row - last) * (step + 1) // steps - 16)
            last = row

    def surfer(self, x, high, name, rank=0):
        """The surfer on a shortboard at a column and a height of the wall."""
        self.lay(mounted(name, rank, self.side), (0, 0, *FRONT_BOARD_CELL), x - FRONT_BOARD_PIVOT[0],
                 self.spot(x, high) - FRONT_BOARD_PIVOT[1])

    def spray(self, x, y, age):
        """The spray of a turn, its foot at a place."""
        self.lay(self.cell("front-spray", "spray", age), (0, 0, 96, 96), x - 83, y - 83)


def between(*knots, count):
    """Heights that go smoothly from one to the next."""
    found = []
    for index in range(count):
        place = index * (len(knots) - 1) / count
        first = int(place)
        found.append(knots[first] + (knots[first + 1] - knots[first]) * ASSETS.smooth(place - first))
    return found


def mock_trim():
    """A wave of 1.5 m, the surfer in trim going right, the foam behind it."""
    view = View(1.5, "steep", "right", 206, 40)
    view.behind()
    view.trail(352, between(0.46, 0.4, 0.62, 0.7, count=90))
    view.lip()
    view.foam()
    view.surfer(352, 0.48, "trim")
    return view.image


def mock_top():
    """A wave of 2 m, a snap at the lip going left."""
    view = View(2, "steep", "left", 216, 100, 1)
    view.behind()
    view.trail(330, between(0.92, 0.5, 0.15, 0.1, 0.3, 0.5, count=130))
    view.lip()
    view.foam()
    view.spray(310, view.top(310) + 12, 1)
    view.surfer(330, 0.93, "top-turn", 1)
    return view.image


def mock_tube():
    """A hollow wave of 2.5 m, the surfer in the tube."""
    view = View(2.5, "hollow", "right", 190, 90, tube=True)
    view.behind()
    view.barrel("back")
    view.lip()
    view.foam()
    view.trail(272, between(0.28, 0.28, 0.32, count=34))
    view.lay(view.cell("front-spray", "ball", 1), (0, 0, 96, 96), 158, view.spot(272, 0.28) - 52)
    view.surfer(272, 0.28, "tube")
    view.barrel("curtain")
    return view.image


def mock_small():
    """A soft wave of 0.8 m."""
    view = View(0.8, "soft", "right", 230, 30, 2)
    view.behind()
    view.trail(362, between(0.4, 0.5, 0.3, 0.4, count=80))
    view.lip()
    view.foam()
    view.surfer(362, 0.42, "trim", 1)
    return view.image


def mock_fall():
    """A wave of 2 m, the surfer thrown off its board."""
    view = View(2, "steep", "right", 214, 160, 3)
    view.behind()
    view.trail(344, between(0.5, 0.75, 0.6, 0.3, count=70))
    view.lip()
    view.foam()
    view.surfer(344, 0.42, "fall", 1)
    return view.image


MOCKS = {"mock-trim": mock_trim, "mock-top": mock_top, "mock-tube": mock_tube, "mock-small": mock_small,
         "mock-fall": mock_fall}


# ------------------------------------------------------------------------------------------- front: the previews

# The place of the crop of the sea seen from above, and the one of the surfer in it, at the end of the foam.
ABOVE = ROOT / "docs/batches/2026-12-22-shore/captures/after-wide.png"
ABOVE_LEFT, ABOVE_TOP, ABOVE_SPOT = 870, 8, (1042, 172)


def doubled(image, factor=2):
    """An image larger, its pixels whole."""
    return image.resize((image.width * factor, image.height * factor), Image.Resampling.NEAREST)


def preview_compare():
    """The same moment in the two views: from above on the left, at the size of the game in the water, then from the
    front."""
    with Image.open(ABOVE) as capture:
        sea = capture.convert("RGBA").crop((ABOVE_LEFT, ABOVE_TOP, ABOVE_LEFT + 320, ABOVE_TOP + 360))
    x, y = ABOVE_SPOT[0] - ABOVE_LEFT, ABOVE_SPOT[1] - ABOVE_TOP
    lay(sea, "right", (x, y), 4)
    sea.alpha_composite(ridden("ride", "right", 0), (x - ASSETS.BOARD_PIVOT, y - ASSETS.BOARD_PIVOT))
    whole = Image.new("RGBA", (1928, 720), SAND)
    whole.paste(doubled(sea), (0, 0))
    whole.paste(doubled(mock_trim()), (648, 0))
    return whole


def preview_front():
    """Every frame of the surfer on a shortboard twice as large, as the game shows them, the two ways one under the other,
    then every piece of the wave at its size."""
    columns = 10
    # an animation that is longer goes on under itself
    parts = [(name, range(first, min(FRONT_COUNTS[name], first + columns))) for name in FRONT_PLAYS
             for first in range(0, FRONT_COUNTS[name], columns)]
    whole = Image.new("RGBA", (1960, 5000), SEA)
    left = top = 0
    for name, ranks in parts:
        cut = FRONT_BOARD_PIVOT[0] - FRONT_PIVOT[0], FRONT_BOARD_PIVOT[1] - FRONT_PIVOT[1]
        frames = [[mounted(name, rank, side).crop((*cut, cut[0] + FRONT_CELL, cut[1] + FRONT_CELL)) for rank in ranks]
                  for side in FRONT_SIDES]
        if left + len(frames[0]) > columns:
            left, top = 0, top + 1
        label(whole, name, (20 + left * 192, 12 + top * 410), 2)
        for row, some in enumerate(frames):
            for index, cell in enumerate(some):
                whole.alpha_composite(doubled(cell), (20 + (left + index) * 192, 24 + top * 410 + row * 192))
        left += len(frames[0])
    y = 24 + (top + 1) * 410
    x = tall = 0
    for sheet in FRONT_WAVES:
        # the tubes follow each other, three then two
        if sheet not in TUBE_SHEETS[1:3] + TUBE_SHEETS[4:]:
            x, y = 20, y + tall + (26 if tall else 0)
            label(whole, sheet if sheet not in TUBE_SHEETS else "front-tube-104 to 232", (20, y), 2)
            y, tall = y + 24, 0
        for name, cells in front_frames(sheet).items():
            if name.endswith("_left"):
                continue
            some = cells[:1] if sheet in TUBE_SHEETS else cells
            if x + len(some) * (some[0].width + 4) > whole.width:
                x, y, tall = 20, y + tall + 22, 0
            label(whole, name if sheet not in TUBE_SHEETS else f"{name} {sheet[-3:]}", (x, y))
            for cell in some:
                whole.alpha_composite(cell, (x, y + 14))
                x += cell.width + 4
            tall = max(tall, some[0].height)
            x += 12
    return whole.crop((0, 0, whole.width, y + tall + 20))


FRONT_PREVIEWS = {**{name: lambda draw=draw: doubled(draw()) for name, draw in MOCKS.items()},
                  "sheet": preview_front, "compare": preview_compare}


def main(arguments):
    """Runs the command line."""
    parser = argparse.ArgumentParser(description="Generate the images of the ride.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources of the game")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write the review pictures only")
    parser.add_argument("--preview-front", type=Path, metavar="FOLDER",
                        help="write the review pictures of the view from the front only")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(OUTPUTS) + 1} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview or options.preview_front:
        above = {"sheet": preview_sheet, "icons": preview_icons, "on-wave": preview_on_wave}
        for folder, drawings in ((options.preview, above), (options.preview_front, FRONT_PREVIEWS)):
            for name, drawing in drawings.items() if folder else ():
                ASSETS.save(drawing().convert("RGB"), folder / f"{name}.png")
        return 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
