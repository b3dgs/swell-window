#!/usr/bin/env python3
"""Generates the life of the beach of Swell Window: gulls, sea birds, a dolphin, driftwood, seaweed, wind and rain.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-life.py                     write the game resources
    python3 -I game/src/assets/generate-life.py --check             check them: same bytes twice, and as committed
    python3 -I game/src/assets/generate-life.py --preview <folder>  write sheet.png and on-beach.png, to review them
    python3 -I game/src/assets/generate-life.py --output <folder>   write them under another root

Everything is drawn here from fixed seeds: no third-party material, no generative model, so the images share the
license of the repository. The palettes, the directions, the random numbers and the writing of files are those of
generate-assets.py, the shapes those of generate-identity.py, both loaded from their paths. A shape is the set of the
pixels whose center is inside it. The light comes from the left of the screen and from its top, so a shadow is at the
right of a thing and under it. EXTRA_COLORS are the colors no other image has; CLEAR_COLORS are the only ones that let
the ground through: every shadow has the same one, and a body under water has those of the surfer.

Files, in game/src/main/resources/com/b3dgs/swellwindow/life/, each image with its definition (lionengine.sheet), all
with their pivot at the middle of the cell, and the provenance.json of the folder. The pixels are those of the surfer:
    gulls.png      8 rows of 26 cells of 48 by 48, a row a direction in the order of the surfer: <animation>_<direction>
        stand          3 cells: it looks ahead, turns its head, shuffles; its shadow is in the cell
        walk, peck     4 cells, then 3, played once, the shadow in them too
        takeoff        4 cells, once: the wings open, then beat, and the shadow goes away from the bird, to 9 pixels at
                       its right and 5 under it in the last cell
        fly, glide     4 cells, then 2, without any shadow
        shadow-fly     4 cells and 2: only the shadow of a bird that flies, for the same frame of fly or glide, to
        shadow-glide   draw on the ground from (9, 5) off the bird, farther when it is higher
    birds.png      8 rows of 16 cells of 24 by 24: sea birds that fly high, <animation>_<direction>
        fly, shadow    a tern, 4 cells, and its shadow, 4 cells for the same frames
        dark-fly, dark-shadow     the same of a cormorant
    dolphin.png    2 rows of 10 cells of 96 by 48: <animation>_right, <animation>_left
        surface        8 cells, once: the ring on the water, the back and the fin that arc over it, the flukes, the
                       splash that closes. The body goes 28 pixels ahead inside the cells: the sprite stays at its place
        fin            2 cells: the fin of a dolphin far off and its wake; the scene moves this one
    wood.png       7 cells of 72 by 40, 2 a row: wood-1 to wood-7, driftwood of about 8, 12, 20, 32, 32, 48 and 64
                   pixels, its shadow in the cell. The sand covers a part of wood-5 and of wood-6
    weed.png       7 cells of 32 by 24, 4 a row: kelp, green, red and scraps, then wrack-1 to wrack-3, the line the tide
                   leaves: each fills the width of its cell and its thread crosses the sides at the same row, so the
                   pieces follow each other every 32 pixels in any order
And what the wind does to the sea, whose pieces the scene lays and moves, each for the ways it needs so that none is turned:
    wind-streaks.png  8 rows of 9 cells of 48 by 48: streak-1_<turn>, a cat's paw, small ripples across the wind,
                   then streak-2 and streak-3, glints along it of about 20 and 34 pixels, 3 cells each: it comes, is
                   whole, breaks. A turn is 22.5 degrees from the right to the top; 8 turns are all the ways, as a
                   streak has no head
    wind-caps.png  8 rows of 8 cells of 32 by 32: cap-1 and cap-2_<direction>, 4 cells each, a white cap that comes,
                   tumbles that way, spreads and leaves flecks
    wind-spray.png 5 rows of 8 cells of 80 by 80: spray-1 and spray-2_<lean>, 4 cells each, the spray torn off the top of a
                   wave, which is at the pivot, toward the ocean, up to about 18 and 34 pixels: lean 0 goes to the upper
                   left, 2 straight up and 4 to the upper right
And what the air carries, the same way:
    air-rain.png   4 rows of 9 cells of 32 by 32: rain-1 to rain-3_<lean>, a cell each, a drop that falls, of 8, 14 and 20
                   pixels, its head at the bottom: lean 0 falls to the lower left, 4 straight down and 8 to the lower right,
                   by steps of 12 degrees; then ring, 3 cells, a drop on the water, fleck, 2 cells, a drop on the sand,
                   and veil, a white cell to tint, stretch and fade
    air-sand.png   8 rows of 6 cells of 48 by 48: sand-1 and sand-2_<turn>, 3 cells each, wisps of dry sand close to the
                   ground, about 20 and 36 pixels along the wind, that come, are whole, then break; the turns are those of
                   the streaks
"""
import argparse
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
SCRIPT = "game/src/assets/generate-life.py"
LIFE = "game/src/main/resources/com/b3dgs/swellwindow/life/"
PROVENANCE = "provenance.json"


def load_module(name):
    """Another generator, loaded as a module."""
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), ROOT / f"game/src/assets/{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


SHAPES = load_module("generate-identity")
ASSETS = SHAPES.ASSETS

# -------------------------------------------------------------------------------------------------------- colors

SUIT, SUNK, FOAM = ASSETS.SURFER_COLORS, ASSETS.SUNK_COLORS, ASSETS.PALETTES["foam"]
WET, DUNE = ASSETS.PALETTES["wet-sand"], ASSETS.PALETTES["dune"]
# The colors no other image has: the feathers and the skin of the dolphin, the bleached wood, the weed.
EXTRA_COLORS = {
    "Y": (246, 160, 44), "g": (170, 186, 202), "G": (128, 146, 168), "D": (88, 104, 130),
    "1": (220, 212, 196), "2": (176, 164, 150), "3": (130, 116, 106), "4": (82, 68, 64),
    "5": (150, 102, 48), "6": (104, 68, 40), "7": (62, 44, 38),
    "8": (170, 66, 72), "9": (112, 40, 58), "0": (60, 78, 50),
    "@": (255, 255, 255),
}
# The colors that let the ground through: a shadow, then a body under water as the surfer has it, and foam that closes.
CLEAR_COLORS = {"x": SUIT["k"] + (84,), "u": SUNK["u"], "V": SUNK["v"], "q": FOAM[0] + (150,),
                # the wind on the sea: a glint and its shade, then the spray, thinner and thinner
                "s": FOAM[0] + (152,), "d": SUIT["k"] + (76,), "e": FOAM[0] + (78,), "m": FOAM[0] + (205,),
                "n": FOAM[0] + (92,),
                # the air: a drop from its tail to its head and the ring it leaves, a fleck on the sand, a wisp of sand
                "h": (232, 242, 246, 76), "H": (232, 242, 246, 136), "O": (240, 248, 250, 186), "l": (232, 242, 246, 96),
                "f": (112, 92, 84, 76), "i": (255, 244, 220, 168), "I": (255, 244, 220, 92), "j": (150, 116, 84, 44)}
COLORS = {letter: color + (255,) for letter, color in ({
    "k": SUIT["k"], "y": SUIT["y"], "w": FOAM[0], "W": FOAM[1], "v": FOAM[2],
    "a": DUNE[4], "A": DUNE[5], "b": WET[3], "B": WET[4],
} | EXTRA_COLORS).items()} | CLEAR_COLORS
INK, SHADE = "k", "x"
SIDES = ((1, 0), (-1, 0), (0, 1), (0, -1))

# ------------------------------------------------------------------------------------------------------- drawing


class Drawing:
    """A cell: letters of COLORS by place from its pivot, x to the right and y down, for the way a body looks at."""

    def __init__(self, forward=(0.0, 1.0)):
        length = math.sqrt(forward[0] ** 2 + forward[1] ** 2)
        self.forward, self.cells = (forward[0] / length, forward[1] / length), {}

    def turned(self, points):
        """Where places of the body are, x to its right and y ahead of it; its origin is the center of a pixel."""
        ahead, up = self.forward
        return [(x * up + y * ahead + 0.5, x * ahead - y * up + 0.5) for x, y in points]

    def shape(self, points):
        """The pixels inside a closed line of the body."""
        return SHAPES.polygon(self.turned(points))

    def pair(self, points):
        """The pixels of a shape and of the same one on the other side of the body."""
        return self.shape(points) | self.shape([(-x, y) for x, y in points])

    def profile(self, halves, bend=0.0):
        """The pixels of a body given by points (place ahead, half width), bent to its right."""
        first, last = halves[0][0], halves[-1][0]

        def side(sign):
            line = [(sign * half + bend * ((2 * y - first - last) / (last - first)) ** 2, y) for y, half in halves]
            return line if sign > 0 else line[::-1]
        return self.shape(side(1) + side(-1))

    def line(self, points, half=0.6):
        """The pixels along a line of the body."""
        return SHAPES.stroke(self.turned(points), [half] * len(points))

    def thread(self, start, end):
        """The pixels of a line one pixel thick, without a corner: a bill."""
        (x0, y0), (x1, y1) = ((math.floor(x), math.floor(y)) for x, y in self.turned([start, end]))
        steps = max(abs(x1 - x0), abs(y1 - y0), 1)
        return {(x0 + (2 * (x1 - x0) * step + steps) // (2 * steps), y0 + (2 * (y1 - y0) * step + steps) // (2 * steps))
                for step in range(steps + 1)}

    def fill(self, pixels, letter, within=None):
        """Colors pixels, only those within a shape if there is one."""
        for place in pixels:
            if within is None or place in within:
                self.cells[place] = letter

    def lit(self, pixels, light, middle, dark):
        """Colors a shape by its edges: the light comes from the left of the screen."""
        for x, y in pixels:
            bright = (x - 1, y) not in pixels or (x, y - 1) not in pixels
            shaded = (x + 1, y) not in pixels or (x, y + 1) not in pixels
            self.cells[x, y] = {(True, False): light, (False, True): dark}.get((bright, shaded), middle)

    def outline(self, letter=INK):
        """A line around what is drawn."""
        self.fill(SHAPES.grown(set(self.cells)) - set(self.cells), letter)

    def shadow(self, across, down):
        """The shadow of what is drawn, moved away from it and under it."""
        self.fill({(x + across, y + down) for x, y in self.cells} - set(self.cells), SHADE)

    def silhouette(self):
        """The same shape, as a shadow only."""
        self.cells = dict.fromkeys(self.cells, SHADE)
        return self


# --------------------------------------------------------------------------------------------------------- gulls

# A wing: the lines of its front and of its back from the shoulder to the tip, x away from the body and y ahead.
WINGS = {
    "level": (((1.0, 2.8), (5.6, 5.3), (8.6, 3.9), (13.4, -1.4)), ((9.2, 0.2), (5.4, 0.7), (1.0, -2.8))),
    "raised": (((1.0, 2.8), (5.0, 5.0), (7.6, 4.4), (10.7, 0.8)), ((7.4, 1.1), (4.7, 0.9), (1.0, -2.8))),
    "lowered": (((1.0, 2.8), (4.9, 5.5), (8.2, 3.6), (11.7, -0.4)), ((8.0, 0.4), (4.9, 1.1), (1.0, -2.6))),
    "bent": (((1.0, 2.8), (5.2, 5.6), (7.5, 3.0), (10.2, -4.6)), ((7.2, -0.8), (5.0, 0.5), (1.0, -2.8))),
    "glide": (((1.0, 2.8), (5.4, 5.6), (8.4, 3.6), (12.8, -2.8)), ((8.8, -0.4), (5.3, 0.7), (1.0, -2.8))),
    "half": (((1.0, 2.8), (4.8, 4.4), (6.0, 1.6), (6.6, -5.3)), ((4.4, -2.2), (3.4, -1.6), (1.0, -3.4))),
}
# A beat of the wings, from the end of a take-off.
BEAT = ("bent", "raised", "level", "lowered")
# The half of a head, across and ahead.
SKULL = ((0.9, 3.0), (2.2, 4.0), (2.3, 5.4), (1.3, 6.9))


def wing_parts(drawing, wings):
    """The pixels of two wings, of their dark tips and of the white line behind them."""
    front, back = wings
    whole = drawing.pair([*front, *back])
    (x0, y0), (x1, y1) = front[-2], front[-1]
    (x2, y2) = back[0]
    cut = 0.42
    tips = drawing.pair([(x0 + (x1 - x0) * cut, y0 + (y1 - y0) * cut + 0.9), (x1 + 1.5, y1 + 1.0), (x1 + 1.0, y1 - 1.5),
                         (x2 + (x1 - x2) * cut, y2 + (y1 - y2) * cut - 1.0)]) & whole
    return whole, tips


def gull_flying(forward, pose, away=None):
    """A gull with its wings open, and its shadow so far from it, right and down, if it is just off the sand."""
    drawing = Drawing(forward)
    whole, tips = wing_parts(drawing, WINGS[pose])
    drawing.lit(whole, "W", "g", "g")
    behind = drawing.pair([(x, y + 0.9) for x, y in WINGS[pose][1][:2]] + [(1.0, -1.9), (1.0, -4.0)]
                          + [(x, y - 1.2) for x, y in WINGS[pose][1][1::-1]]) & whole
    drawing.fill(behind, "w")
    drawing.fill(tips, INK)
    fan = drawing.profile(((-6.9, 1.2), (-6.0, 2.3), (-4.0, 1.2)))
    drawing.lit(fan, "w", "w", "v")
    body = drawing.profile(((-5.0, 1.2), (-2.0, 2.2), (1.0, 2.5), (3.2, 2.0), (5.0, 1.9), (6.4, 1.6), (7.2, 0.7)))
    drawing.lit(body, "w", "w", "v")
    drawing.fill(drawing.profile(((-3.6, 1.0), (-1.0, 1.9), (1.8, 1.6), (2.6, 0.6))), "g")
    drawing.outline()
    drawing.fill(drawing.thread((0, 7.4), (0, 9.0)), "Y")
    if away:
        drawing.shadow(*away)
    return drawing


def gull_standing(forward, head=(0.0, 0.0), look=0.0, yaw=0.0, feet=(), wide=0.0, grit=False):
    """A gull on its feet, its wings folded: where its head is moved, the side it looks at, the way its body turns, its
    feet (side, place ahead), how much its wings are loose, and the sand its bill throws."""
    ahead, up = forward
    drawing = Drawing((ahead + yaw * up, up - yaw * ahead))
    body = drawing.profile(((-7.6, 0.8), (-5.0, 1.8), (-2.4, 3.1 + wide), (0.2, 3.7 + wide), (1.8, 3.0 + wide),
                            (2.8, 1.5)))
    drawing.lit(body, "w", "g", "G")
    drawing.fill(drawing.profile(((-7.6, 0.8), (-5.0, 1.8), (-4.2, 2.6))), INK)
    drawing.fill(drawing.line([(0, -7.2), (0, -6.0)]), "w")
    drawing.fill(drawing.line([(-1.4, -3.6), (0, -4.4), (1.4, -3.6)]), "W", body)
    x, y = head
    neck = drawing.shape([(-2.0, 1.3), (2.0, 1.3), (x + 1.2, y + 4.4), (x - 1.2, y + 4.4)])
    skull = drawing.shape([(x + side * across, y + place) for side, places in ((1, SKULL), (-1, SKULL[::-1]))
                           for across, place in places])
    drawing.lit(neck | skull, "w", "w", "v")
    drawing.outline()
    side = math.sqrt(max(0.0, 1.0 - look * look))
    drawing.fill(drawing.thread((x + look * 2.6, y + 4.9 + side * 2.6), (x + look * 4.6, y + 4.9 + side * 4.4)), "Y")
    for foot, place in feet:
        drawing.fill(drawing.line([(foot * 3.6, place), (foot * 3.6, place + 1.4)]) - body, "Y")
    drawing.shadow(2, 2)
    if grit:
        drawing.fill([place for spot in ((x - 2.6, y + 9.0), (x + 2.4, y + 8.2), (x + 3.6, y + 9.6))
                      for place in drawing.line([spot, (spot[0], spot[1] + 0.1)], 0.5)], "B")
    return drawing


# The seconds of a frame, or of each one, and how they play; then the poses, each for a way to look at.
STAND = {"seconds": (1.6, 0.9, 1.2, 0.3), "loop": "loop", "order": (0, 1, 0, 2)}
GULL_POSES = {
    "stand": (STAND, (lambda way: gull_standing(way), lambda way: gull_standing(way, look=0.9),
                      lambda way: gull_standing(way, (0.0, -0.6), look=-0.5, wide=0.8))),
    "walk": ({"seconds": 0.12, "loop": "loop"}, (
        lambda way: gull_standing(way, (0.0, 0.9), yaw=0.14, feet=((-1, 2.6), (1, -2.4))),
        lambda way: gull_standing(way),
        lambda way: gull_standing(way, (0.0, 0.9), yaw=-0.14, feet=((1, 2.6), (-1, -2.4))),
        lambda way: gull_standing(way, (0.0, -0.4)))),
    "peck": ({"seconds": (0.14, 0.12, 0.24), "loop": "once"}, (
        lambda way: gull_standing(way, (0.0, 1.4)), lambda way: gull_standing(way, (0.0, 2.8), grit=True),
        lambda way: gull_standing(way, (0.4, 1.0), look=0.4))),
    "takeoff": ({"seconds": 0.09, "loop": "once"}, tuple(
        lambda way, pose=pose, away=away: gull_flying(way, pose, away)
        for pose, away in (("half", (3, 2)), ("raised", (4, 3)), ("level", (6, 4)), ("lowered", (9, 5))))),
    "fly": ({"seconds": 0.1, "loop": "loop"}, tuple(
        lambda way, pose=pose: gull_flying(way, pose) for pose in BEAT)),
    "glide": ({"seconds": 0.5, "loop": "loop"}, tuple(
        lambda way, pose=pose: gull_flying(way, pose) for pose in ("level", "glide"))),
    "shadow-fly": ({"seconds": 0.1, "loop": "loop"}, tuple(
        lambda way, pose=pose: gull_flying(way, pose).silhouette() for pose in BEAT)),
    "shadow-glide": ({"seconds": 0.5, "loop": "loop"}, tuple(
        lambda way, pose=pose: gull_flying(way, pose).silhouette() for pose in ("level", "glide"))),
}

# ----------------------------------------------------------------------------------------------------- sea birds

# The wings of the two kinds: the shoulder, the wrist and the tip (away from the body, ahead), then their half widths.
SMALL_WINGS = {
    "tern": {"level": ((3.8, 2.4), (8.0, -1.2)), "raised": ((3.2, 2.2), (6.0, 0.6)),
             "lowered": ((3.4, 2.8), (7.0, -0.2)), "bent": ((3.6, 2.6), (5.9, -2.6))},
    "cormorant": {"level": ((4.2, 2.3), (8.0, -1.0)), "raised": ((3.4, 2.0), (6.0, 0.4)),
                  "lowered": ((3.7, 2.7), (6.9, 0.0)), "bent": ((3.9, 2.4), (5.8, -2.4))},
}
SMALL_WIDTHS = {"tern": (1.3, 1.1, 0.6), "cormorant": (1.9, 1.5, 0.7)}


def small_bird(forward, kind, pose):
    """A sea bird high over the water: no line around it, that would be thicker than its wings."""
    drawing = Drawing(forward)
    wrist, tip = SMALL_WINGS[kind][pose]
    wings, ends = set(), set()
    for side in (-1, 1):
        line = drawing.turned([(side * x, y) for x, y in ((0.6, 0.6), wrist, tip)])
        wings |= SHAPES.stroke(line, SMALL_WIDTHS[kind])
        ends |= SHAPES.disc(*line[-1], 1.5)
    if kind == "tern":
        drawing.lit(wings, "w", "W", "g")
        drawing.fill(ends, "D", wings)
        for side in (-1, 1):
            drawing.fill(drawing.line([(0.0, -2.6), (side * 1.6, -5.8)], 0.62), "W")
        drawing.lit(drawing.line([(0.0, -2.4), (0.0, 1.0), (0.0, 4.0)], 1.25), "w", "w", "v")
        drawing.fill(drawing.line([(0.0, 3.8), (0.0, 4.6)], 0.95), INK)
        drawing.fill(drawing.thread((0.0, 6.0), (0.0, 7.0)), "Y")
    else:
        drawing.lit(wings, "3", "4", INK)
        drawing.fill(ends, INK, wings)
        drawing.lit(drawing.line([(0.0, -4.4), (0.0, -1.4), (0.0, 1.0)], 1.25), "3", "4", INK)
        drawing.fill(drawing.line([(0.0, 1.0), (0.0, 5.0)], 0.75), "4")
        drawing.fill(drawing.line([(0.0, 5.0), (0.0, 5.8)], 0.95), "3")
        drawing.fill(drawing.thread((0.0, 7.0), (0.0, 7.2)), "Y")
    return drawing


BIRD_POSES = {start + name: pose for start, kind in (("", "tern"), ("dark-", "cormorant")) for name, pose in {
    "fly": ({"seconds": 0.11, "loop": "loop"}, tuple(
        lambda way, kind=kind, pose=pose: small_bird(way, kind, pose) for pose in BEAT)),
    "shadow": ({"seconds": 0.11, "loop": "loop"}, tuple(
        lambda way, kind=kind, pose=pose: small_bird(way, kind, pose).silhouette() for pose in BEAT)),
}.items()}

# ------------------------------------------------------------------------------------------------------- dolphin

DOLPHIN = ((-20.0, 0.9), (-16.0, 1.3), (-10.0, 2.5), (-3.0, 4.0), (5.0, 4.6), (11.0, 4.2), (15.0, 3.2), (17.6, 1.9),
           (21.6, 0.8))
# Each frame: how far the body went, the part of it that is out of the water, then the ring around it: its middle, its
# two radii, and how much of it is left, in hundredths.
SURFACING = (
    (-11, None, (9, 6.0, 4.5, 60)),
    (-8, (10.5, 22.0), (9, 10.0, 7.5, 80)),
    (-4, (0.5, 19.0), (9, 14.5, 9.5, 85)),
    (1, (-8.5, 11.5), (7, 18.0, 11.0, 75)),
    (6, (-15.0, 3.5), (4, 20.5, 12.5, 60)),
    (11, (-24.0, -9.0), (0, 23.0, 14.0, 45)),
    (15, None, (-2, 11.0, 7.5, 80)),
    (17, None, (-2, 15.0, 10.0, 45)),
)


def dolphin_body(drawing, moved):
    """The pixels of a dolphin that went so far: its body, its flippers and its flukes."""
    body = drawing.shape([(half, y + moved) for y, half in DOLPHIN] + [(-half, y + moved) for y, half in DOLPHIN[::-1]])
    flippers = drawing.pair([(4.2, 10.5 + moved), (9.0, 5.2 + moved), (8.6, 4.0 + moved), (4.4, 6.2 + moved)])
    flukes = drawing.pair([(0.0, moved - 18.2), (3.4, moved - 19.4), (6.6, moved - 23.2), (3.0, moved - 22.4),
                           (0.0, moved - 21.2)])
    return body | flippers | flukes


def water_ring(drawing, rng, middle, across, down, left):
    """A broken ring of foam on the water, in arcs."""
    arcs = [rng.between(0, 99) < left for _ in range(24 * 24)]
    for y in range(-CELL_DOWN, CELL_DOWN):
        for x in range(-CELL_ACROSS, CELL_ACROSS):
            far = ((x + 0.5 - middle) / across) ** 2 + ((y + 0.5) / down) ** 2
            if 0.8 <= far < 1.0 and arcs[(x + CELL_ACROSS) // 6 + 24 * ((y + CELL_DOWN) // 5)]:
                drawing.cells.setdefault((x, y), "w" if far > 0.87 else "q")


def dolphin(way, step):
    """A frame of a dolphin that comes up, arcs over the water and goes under."""
    drawing, rng = Drawing((way, 0.0)), ASSETS.Rng(600 + step)
    moved, out, ring = SURFACING[step]
    whole = dolphin_body(drawing, moved)
    if step < len(SURFACING) - 1:
        inner = {(x, y) for x, y in whole if all((x + dx, y + dy) in whole for dx, dy in SIDES)}
        drawing.fill(whole - inner, "V")
        drawing.fill(inner, "u" if step < len(SURFACING) - 2 else "V")
    if out:
        low, high = out[0] + moved, out[1] + moved
        above = whole & drawing.shape(cap(low, -5.0) + cap(high, 5.0)[::-1])
        drawing.lit(above, "g", "G", "D")
        spine = drawing.line([(0.0, max(low, moved - 18.0)), (0.0, min(high, moved + 14.0))], 1.1) & above
        drawing.fill(spine, "D")
        rim = SHAPES.grown(above) - above
        foam = {place for place in rim if place in whole}
        drawing.fill(rim - foam, INK)
        drawing.fill(foam, "w")
        drawing.fill({place for place in SHAPES.grown(foam, True) - rim - above if rng.between(0, 2)}, "q")
        if out[0] < -3.0 < out[1]:
            fin(drawing, way, moved)
        if 21.0 < out[1]:
            drawing.fill(drawing.line([(0.0, moved + 13.0), (0.0, moved + 13.6)], 0.8), INK)
    if step in (5, 6):
        heap = moved - 21.0 if step == 5 else -4.0
        for _ in range(26):
            x, y = rng.between(-9, 9), rng.between(-7, 7)
            if x * x + 2 * y * y < 90:
                drawing.fill(drawing.line([(y, heap + x), (y, heap + x + 0.1)], 0.6 + rng.between(0, 9) / 10), "w")
    water_ring(drawing, rng, ring[0] * way, *ring[1:])
    return drawing


def cap(place, reach):
    """A round end across the body, from its left to its right."""
    return [(across, place + reach * (1 - (across / 6.0) ** 2))
            for across in (-6.0, -4.5, -3.0, -1.5, 0.0, 1.5, 3.0, 4.5, 6.0)]


def fin(drawing, way, moved):
    """The fin of the back: it leans up the screen, or a line would be all that is seen of it from above."""
    blade = SHAPES.polygon([(way * (x + moved) + 0.5, y + 0.5) for x, y in
                            ((3.6, 0.9), (1.4, -2.6), (-3.6, -5.6), (-2.2, -2.4), (-2.6, 0.9))])
    drawing.fill({(x + 1, y + 1) for x, y in blade}, "D")
    drawing.fill(blade, INK)
    ahead = 1 if way > 0 else -1
    drawing.fill({(x, y) for x, y in blade
                  if (x, y + 1) in blade and not {(x, y - 1), (x + ahead, y - 1)} & blade}, "D")


def far_fin(way, step):
    """The fin of a dolphin that swims far off, a line of foam behind it."""
    drawing = Drawing((way, 0.0))
    back = drawing.profile(((-10.0, 0.6), (-4.0, 2.4), (4.0, 2.9), (11.0, 1.0)))
    drawing.fill(back, "u")
    fin(drawing, way, 0)
    for side in (-1, 1):
        near = [(side * 1.8, 6.4), (side * 2.8, 2.0 - step), (side * 4.4, -5.0 - 2 * step)]
        drawing.fill(drawing.line(near, 0.55), "w")
        drawing.fill(drawing.line([(side * 5.0, -8.0 - 2 * step), (side * 5.8, -11.0 - 2 * step)], 0.55), "q")
    return drawing


CELL_ACROSS, CELL_DOWN = 48, 24
DOLPHIN_WAYS = {"right": 1.0, "left": -1.0}
DOLPHIN_POSES = {
    "surface": ({"seconds": 0.13, "loop": "once"}, tuple(
        lambda way, step=step: dolphin(way, step) for step in range(len(SURFACING)))),
    "fin": ({"seconds": 0.5, "loop": "loop"}, tuple(lambda way, step=step: far_fin(way, step) for step in range(2))),
}

# ---------------------------------------------------------------------------------------------------------- wood


def along(line, x, y):
    """The place of a pixel along a line, in pixels, and how far it is from it, to its right when positive."""
    best, walked = None, 0.0
    for (x0, y0), (x1, y1) in zip(line, line[1:]):
        dx, dy = x1 - x0, y1 - y0
        length = math.sqrt(dx * dx + dy * dy)
        part = min(1.0, max(0.0, ((x - x0) * dx + (y - y0) * dy) / (length * length)))
        px, py = x - x0 - part * dx, y - y0 - part * dy
        far = math.sqrt(px * px + py * py)
        if best is None or far < best[0]:
            best = far, walked + part * length, 1.0 if dx * py - dy * px > 0 else -1.0
        walked += length
    return best[1], best[0] * best[2]


def limb(drawing, rng, points, radii, cut=False):
    """A piece of wood through points, its half thickness at each one: its lit side, its grain, and its cut end."""
    line = SHAPES.curve(points, 8)
    sizes = [first + (second - first) * step / 8 for first, second in zip(radii, radii[1:]) for step in range(8)]
    sizes.append(radii[-1])
    pixels = SHAPES.stroke(line, sizes)
    drawing.lit(pixels, "1", "2", "3")
    thick = max(radii)
    grains = [(rng.between(-70, 70) / 100, rng.between(0, 40), rng.between(5, 13), rng.between(2, 6))
              for _ in range(round(thick * 1.6))]
    for x, y in pixels:
        place, side = along(line, x + 0.5, y + 0.5)
        for across, start, long, gap in grains:
            if abs(side - across * thick) < 0.5 and (place + start) % (long + gap) < long and place > 1:
                drawing.cells[x, y] = "4" if long > 10 else "3"
    if cut:
        x, y = line[-1]
        end = SHAPES.disc(x, y, radii[-1] * 0.95)
        drawing.fill(end, "3")
        drawing.fill(SHAPES.disc(x, y, radii[-1] * 0.95 - 0.9), "1")
        drawing.fill(SHAPES.disc(x, y, 0.8), "3")
    return pixels


def bury(drawing, line):
    """Hides what is under a line of sand, and throws the sand up along it."""
    hidden = SHAPES.polygon(line)
    kept = {place: letter for place, letter in drawing.cells.items() if place not in hidden}
    edge = {place for place in SHAPES.grown(set(kept)) if place in hidden and place in drawing.cells}
    drawing.cells = kept
    return edge


# The pieces, from a twig to a trunk: limbs (points, half thicknesses, whether the end is cut), a knot or more, then
# the sand over it.
WOOD = (
    ((((-3.5, 1.0), (0.0, -0.6), (3.6, 0.2)), (0.7, 0.9, 0.6), False),),
    ((((-5.0, 2.0), (-1.0, 0.4), (5.2, -0.6)), (0.8, 1.1, 0.6), False), (((0.0, 0.2), (3.0, 3.0)), (0.9, 0.6), False)),
    ((((-9.0, -2.0), (-3.0, 0.6), (3.0, 0.4), (9.0, 2.2)), (1.0, 1.5, 1.4, 0.7), False),
     (((-2.0, 0.4), (1.0, -3.6)), (1.0, 0.6), False)),
    ((((1.0, 0.6), (6.0, -3.4), (14.6, -5.0)), (1.7, 1.3, 0.6), False),
     (((2.0, 1.0), (8.0, 3.2), (13.6, 6.6)), (1.6, 1.2, 0.6), False),
     (((-14.0, 2.4), (-6.0, 0.2), (2.0, 0.8)), (2.2, 2.3, 2.1), False)),
    ((((-4.0, 0.0), (-8.0, -6.0), (-13.0, -8.6)), (1.5, 1.1, 0.6), False),
     (((-15.0, 2.6), (-2.0, 0.6), (12.6, -2.0)), (2.0, 3.0, 3.2), True)),
    ((((3.0, -2.0), (7.0, -8.6), (13.6, -10.4)), (1.8, 1.3, 0.7), False),
     (((-20.0, 3.0), (-8.0, 0.0), (6.0, -0.6), (20.0, 2.0)), (3.8, 4.0, 3.4, 2.4), False),
     (((-20.0, 3.0), (-19.8, 3.0)), (3.8, 3.8), True)),
    ((((6.0, -1.0), (10.0, -7.6), (17.0, -10.2)), (2.0, 1.4, 0.7), False),
     (((-22.0, 0.4), (-12.0, -0.8), (4.0, 0.6), (26.0, -1.2)), (6.0, 4.9, 4.4, 3.0), True),
     *(((start, bend, end), (2.4, 1.6, 0.6), False) for start, bend, end in (
         ((-19.6, -3.0), (-20.6, -7.4), (-18.0, -10.0)), ((-22.0, -3.0), (-27.0, -7.0), (-28.0, -13.0)),
         ((-24.0, 0.0), (-29.0, -1.6), (-32.4, -4.4)), ((-23.6, 2.0), (-28.0, 5.4), (-32.0, 5.8)),
         ((-20.6, 3.6), (-22.6, 8.0), (-26.6, 12.6))))),
)
KNOTS = {5: ((-3, 0),), 6: ((-8, -2), (13, 1))}
# The two that are half under the sand: the line of the sand over them.
BURIED = {
    4: ((-20, 1.4), (-15, 0.6), (-11, 1.6), (-6, 3.6), (0, 6), (4, 9), (-20, 9)),
    5: ((2, 6), (7, 3.0), (11, 0.4), (15, 1.4), (18, -0.4), (25, -1.4), (26, 9), (2, 9)),
}


def wood(index):
    """A piece of driftwood."""
    drawing, rng = Drawing(), ASSETS.Rng(700 + index)
    for points, radii, cut in WOOD[index]:
        limb(drawing, rng, points, radii, cut)
    for x, y in KNOTS.get(index, ()):
        drawing.fill([(x + dx, y + dy) for dx, dy in SIDES], "4")
        drawing.fill([(x, y)], "1")
    if index < 3:
        # too thin for a line all around: on the side of the shade only
        drawn = set(drawing.cells)
        drawing.fill({(x + dx, y + dy) for x, y in drawn for dx, dy in ((1, 0), (0, 1))} - drawn, "4")
    else:
        drawing.outline("4")
    edge = bury(drawing, [(float(x), float(y)) for x, y in BURIED[index]]) if index in BURIED else set()
    across = 1 if index < 3 else 2 if index < 5 else 3
    drawing.shadow(across, across)
    if edge:
        # no shadow on the sand that covers it, a line of sand thrown up instead
        hidden = SHAPES.polygon([(float(x), float(y)) for x, y in BURIED[index]])
        drawing.cells = {place: letter for place, letter in drawing.cells.items()
                         if letter != SHADE or place not in hidden}
        drawing.fill(edge, "b")
        drawing.fill({(x, y + 1) for x, y in edge if rng.between(0, 2)} - edge, "B")
    return drawing


# ---------------------------------------------------------------------------------------------------------- weed


def ribbon(drawing, points, letters, half):
    """A ribbon of weed: its two tones change along it, as it turns over."""
    line = SHAPES.curve(points, 6)
    pixels = SHAPES.stroke(line, [half] * len(line))
    light, middle, dark = letters
    for x, y in pixels:
        place, side = along(line, x + 0.5, y + 0.5)
        near, far = (light, middle) if place % 9 < 5 else (middle, dark)
        drawing.cells[x, y] = near if side < 0 else far


KELP = ("5", "6", "7")
GREEN = ("A", "a", "0")
RED = ("8", "9", "7")


def kelp():
    """A clump of kelp the tide combed to one side: its foot, its long ribbons and their bladders."""
    drawing = Drawing()
    for points in (((-10, 1), (-4, -4), (2, -3), (7, -7)), ((-10, 2), (-5, 5), (1, 4), (6, 7)),
                   ((-10, 1), (-3, 1), (3, 3), (9, 1), (12, 3)), ((-10, 0), (-3, -1), (4, -1), (8, -4), (12, -3))):
        ribbon(drawing, [tuple(map(float, point)) for point in points], KELP, 1.2)
    ribbon(drawing, [(-12.6, 0.4), (-11.4, 1.4), (-9.0, 1.0)], KELP, 1.7)
    drawing.fill([(-6, -3), (-5, 4), (0, 1), (5, -2)], "y")
    drawing.shadow(1, 1)
    return drawing


def green_weed():
    """Sea lettuce: small leaves, thin and wrinkled."""
    drawing, rng = Drawing(), ASSETS.Rng(720)
    for x, y, size in ((-5, 1, 3.4), (3, -2, 3.8), (6, 3, 2.6), (-1, 3, 3.0), (-8, -3, 1.8)):
        leaf = {place for place in SHAPES.disc(x + 0.5, y * 0.8 + 0.5, size)
                if rng.between(0, 5) or place == (x, y)}
        drawing.lit(leaf, "A", "a", "0")
    drawing.fill([(rng.between(-8, 8), rng.between(-4, 5)) for _ in range(9)], "A", set(drawing.cells))
    drawing.shadow(1, 1)
    return drawing


def red_weed():
    """Red weed: a fan of fine branches."""
    drawing = Drawing()
    for points in (((-8, 3), (-3, 1), (2, -2), (5, -6)), ((-3, 1), (0, -4), (0, -7)), ((-3, 1), (4, 1), (9, -1)),
                   ((4, 1), (8, 3), (9, 5)), ((-8, 3), (-4, -1), (-5, -5)), ((-4, 2), (1, 4), (4, 6)),
                   ((2, -2), (7, -3))):
        ribbon(drawing, [tuple(map(float, point)) for point in points], RED, 0.62)
    drawing.shadow(1, 1)
    return drawing


def scraps():
    """A few torn ribbons with a shell among them."""
    drawing = Drawing()
    ribbon(drawing, [(-9.0, -2.0), (-5.0, 0.0), (-1.0, -2.0), (3.0, -1.0)], KELP, 1.0)
    ribbon(drawing, [(-3.0, 4.0), (2.0, 2.6), (7.0, 4.0)], KELP, 1.0)
    ribbon(drawing, [(6.0, -4.0), (9.0, -1.0)], GREEN, 0.9)
    drawing.fill([(0, 0), (1, 0), (0, 1), (1, 1)], "w")
    drawing.fill([(1, 1), (0, 0)], "b")
    drawing.shadow(1, 1)
    return drawing


# The wrack line: a cell is one piece, and the thread of every piece crosses its sides at the same row, flat. A piece
# has a few heaps (their place along it, their ribbons) and a color among the brown of the kelp.
WRACK_CELL = 32
HEAPS = (((-6, 6), (5, 9)), ((1, 8),), ((-9, 5), (8, 6)))
AMONG = (GREEN, RED, KELP)


def wrack(index):
    """A piece of the line the tide leaves, from the left side of its cell to the right one."""
    drawing, rng = Drawing(), ASSETS.Rng(740 + index)
    half = WRACK_CELL // 2
    middle = [(float(x), rng.between(-22, 22) / 10) for x in (-8, 0, 8)]
    ribbon(drawing, [(-half - 6.0, 0.5), (-half + 0.0, 0.5), *middle, (half + 0.0, 0.5), (half + 6.0, 0.5)], KELP, 0.75)
    # the sand shows through: the thread is cut, never at the sides of the cell
    for place, heap in HEAPS[index]:
        for x in range(place + heap // 2 + 2, place + heap // 2 + 4):
            drawing.cells = {spot: letter for spot, letter in drawing.cells.items()
                             if spot[0] != x or x > half - 4}
    ends = {place: letter for place, letter in drawing.cells.items() if not -half + 2 < place[0] < half - 3}
    for place, heap in HEAPS[index]:
        for piece in range(heap):
            x, y = place + rng.between(-4, 4), rng.between(-3, 3)
            bend, long = rng.between(-15, 15) / 10, rng.between(3, 6)
            ribbon(drawing, [(x - long / 2, y + 0.5), (x + 0.0, y + bend), (x + long / 2, y - bend / 2)],
                   AMONG[index] if piece == heap - 1 else KELP, 0.62)
    drawing.cells = {place: letter for place, letter in drawing.cells.items() if -half + 2 < place[0] < half - 3} | ends
    for _ in range(6):
        drawing.fill([(rng.between(-half + 3, half - 4), rng.between(-6, 6))], rng.pick("67B"))
    drawing.shadow(0, 1)
    drawing.cells = {(x, y): letter for (x, y), letter in drawing.cells.items() if -half <= x < half}
    return drawing


WEEDS = {"kelp": kelp, "green": green_weed, "red": red_weed, "scraps": scraps,
         **{f"wrack-{index + 1}": lambda index=index: wrack(index) for index in range(3)}}

# ---------------------------------------------------------------------------------------------------------- wind

STREAKS, STREAK_TURNS = (0, 20, 34), 8
SPRAYS, SPRAY_LEANS = (18, 34), 5


def between(rng, low, high):
    """A number between two others."""
    return low + (high - low) * rng.between(0, 999) / 1000


def paw(turn, step):
    """A cat's paw, the mark of a light breeze: a few small ripples across the wind that go ahead together."""
    drawing = Drawing()
    angle = math.pi * turn / STREAK_TURNS
    ahead = (math.cos(angle), -math.sin(angle))
    for rank, half in enumerate(((2.5, 3.5), (3.0, 5.0, 4.0), (2.5, 4.0, 5.0, 3.0))[step]):
        far = 4.0 * (rank - (1, 1, 1.5)[step])
        for index in range(-round(2 * half), round(2 * half) + 1):
            side = index / 2
            if step == 2 and (index + 3 * rank) % 7 < 3:
                continue
            place = far - 0.06 * side * side
            x, y = place * ahead[0] - side * ahead[1], place * ahead[1] + side * ahead[0]
            drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "s" if step < 2 and abs(side) < 0.5 * half else "e"
    for (x, y), letter in list(drawing.cells.items()):
        if letter == "s":
            drawing.cells.setdefault((x, y + 1), "d")
    return drawing


def streak(length, turn, step):
    """A line of glints along the wind, that winds a little and gets thin at its ends: it comes, is whole, breaks."""
    drawing, rng = Drawing(), ASSETS.Rng(700 + 8 * length + turn)
    angle, bend, wave = math.pi * turn / STREAK_TURNS, between(rng, 0.0, math.tau), between(rng, 0.2, 0.3)
    ahead, whole = (math.cos(angle), -math.sin(angle)), length / 2
    lines = [(0.0, whole, 0.0)] + [(3.6, whole * 0.4, -length * 0.2)]
    for away, half, shift in lines:
        reach = half * (0.6, 1.0, 1.0)[step]
        count = max(2, round(2 * reach))
        for index in range(count + 1):
            if (index + rng.between(0, 2)) % 5 < (1, 0, 3)[step]:
                continue
            place = 2 * reach * index / count - reach
            off = away + 1.7 * math.sin(bend + wave * (place + shift))
            x, y = (place + shift) * ahead[0] - off * ahead[1], (place + shift) * ahead[1] + off * ahead[0]
            drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "s" if abs(place) < 0.6 * reach and not away else "e"
    for (x, y), letter in list(drawing.cells.items()):
        if letter == "s":
            drawing.cells.setdefault((x, y + 1), "d")
    return drawing


def white_cap(forward, kind, step):
    """A crest that tumbles the way the wind goes, the foam it leaves behind it: small, whole, spread, then flecks."""
    rng = ASSETS.Rng(1000 + step + 4 * kind + 16 * round(4 * forward[0]) + 256 * round(4 * forward[1] + 4))
    # the two kinds are not quite in line with each other
    aside = (-0.2, 0.24)[kind]
    drawing = Drawing((forward[0] - aside * forward[1], forward[1] + aside * forward[0]))
    wide, thick, tail = ((5.0, 2.4, 2.4), (9.5, 3.2, 5.0), (10.5, 2.0, 8.5), (10.0, 0.0, 9.0))[step]
    rough = [between(rng, -1.1, 1.1) for _ in range(9)]
    line = [wide * (index / 4 - 1.0) for index in range(9)]
    front = [2.6 * (1.0 - (x / wide) ** 2) + away for x, away in zip(line, rough)]
    if thick:
        back = [y - 0.7 - thick * (1.0 - (x / wide) ** 2) * between(rng, 0.6, 1.2) for x, y in zip(line, front)]
        crest = list(zip(line, front))
        drawing.fill(drawing.shape([(x, y + 1.2) for x, y in crest] + crest[::-1]), "d")
        drawing.fill(drawing.shape(crest + list(zip(line, back))[::-1]), "w")
    # the foam lies in threads along the wind
    for index in range(round(1.4 * wide) if tail > 2.0 else 0):
        rank = rng.between(0, 8)
        x, start = line[rank] * 0.9, front[rank] - thick - between(rng, 0.0, 0.5 * tail)
        for place in drawing.line([(x, start), (x + between(rng, -1.0, 1.0), start - between(rng, 0.2, 0.5) * tail)], 0.55):
            if rng.between(0, 3):
                drawing.cells.setdefault(place, "qsn"[(step - 1 + index % 2) % 3])
    return drawing


def spray(length, lean, step):
    """The top of a wave torn off by a wind from the land: threads of drops, longer, then loose from the wave."""
    drawing = Drawing()
    angle = math.radians(22.5 * (lean - SPRAY_LEANS // 2))
    start, end = ((0.0, 0.5), (0.0, 0.9), (0.22, 1.0), (0.6, 1.1))[step]
    for thread in range(11):
        # the same threads in the four cells
        rng = ASSETS.Rng(3000 + 64 * length + 8 * lean + 1000 * thread)
        base, most = 1.7 * (thread - 5), length * (1.0 - 0.08 * abs(thread - 5)) * between(rng, 0.55, 1.0)
        bend, gap = between(rng, 0.0, math.tau), rng.between(4, 7)
        for index in range(math.floor(start * most), math.floor(end * most) + 1):
            part = index / length
            if (index + thread * 3) % gap >= gap - 1 - (part > 0.35) - (step == 3):
                continue
            side = base * (1.0 + 0.25 * part) + 1.5 * math.sin(0.28 * index + bend) * part
            x = side + index * math.sin(angle)
            y = -index * math.cos(angle) + 0.15 * abs(base)
            drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "m" if part < 0.25 else "q" if part < 0.55 else "n"
    return drawing


# ----------------------------------------------------------------------------------------------------------- air

DROPS, RAIN_LEANS, RAIN_STEP = (8, 14, 20), 9, 12.0
WISPS = (20, 36)


def drop(length, lean):
    """A drop that falls, a line one pixel wide, faint at its tail and bright at its head, which is under the middle."""
    drawing, angle = Drawing(), math.radians(RAIN_STEP * (lean - RAIN_LEANS // 2))
    for index in range(length):
        place = length / 2 - index
        x, y = place * math.sin(angle), place * math.cos(angle)
        drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "O" if index < length // 4 else "H" if index < length * 2 // 3 else "h"
    return drawing


def ring(step):
    """The ring of a drop on the water, seen from above: a point, then a circle that opens and breaks."""
    drawing, radius = Drawing(), (0.6, 2.0, 3.4)[step]
    for index in range(24):
        if step == 2 and index % 6 > 3:
            continue
        x, y = radius * math.cos(math.tau * index / 24), radius * math.sin(math.tau * index / 24)
        drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "OHl"[step]
    return drawing


def fleck(step):
    """The mark of a drop on the sand, darker, that dries."""
    drawing = Drawing()
    for place in ((0, 0), (1, 0), (0, 1), (-1, 0))[:4 - 2 * step]:
        drawing.cells[place] = "f"
    return drawing


def veil():
    """A white cell."""
    drawing = Drawing()
    drawing.cells = {(x, y): "@" for x in range(-16, 16) for y in range(-16, 16)}
    return drawing


def wisp(length, turn, step):
    """Dry sand that runs along the wind: a few thin threads side by side, that wind a little, with a shade under them."""
    drawing, rng = Drawing(), ASSETS.Rng(5000 + 8 * length + turn)
    angle = math.pi * turn / STREAK_TURNS
    ahead = (math.cos(angle), -math.sin(angle))
    for thread, (away, part, shift) in enumerate(((0.0, 1.0, 0.0), (2.6, 0.55, -0.2), (-2.8, 0.45, 0.24))):
        bend, wave, gaps = between(rng, 0.0, math.tau), between(rng, 0.16, 0.24), rng.between(0, 6)
        reach = length / 2 * part * (0.6, 1.0, 1.0)[step]
        for index in range(-round(reach), round(reach) + 1):
            if (index + gaps) % 7 < (2, 0, 4)[step]:
                continue
            place = index + shift * length
            off = away + 1.3 * math.sin(bend + wave * place)
            x, y = place * ahead[0] - off * ahead[1], place * ahead[1] + off * ahead[0]
            drawing.cells[math.floor(x + 0.5), math.floor(y + 0.5)] = "i" if abs(index) < 0.6 * reach and not thread else "I"
    for (x, y), letter in list(drawing.cells.items()):
        if letter == "i":
            drawing.cells.setdefault((x, y + 1), "j")
    return drawing


def air_sheets():
    """What the air carries: the rain, and the sand of the dry beach."""
    rain = Sheet(32, 32, RAIN_LEANS)
    for size, length in enumerate(DROPS):
        for lean in range(RAIN_LEANS):
            rain.add(f"rain-{size + 1}_{lean}", [drop(length, lean)], {"seconds": 1.0, "loop": "once"})
    for name, drawings in (("ring", [ring(step) for step in range(3)]), ("fleck", [fleck(step) for step in range(2)]),
                           ("veil", [veil()])):
        rain.add(name, drawings, {"seconds": 0.1, "loop": "once"})
    return {
        "air-rain": rain,
        "air-sand": rows_of(48, 48, [[(f"sand-{size + 1}_{turn}", [wisp(length, turn, step) for step in range(3)])
                                      for size, length in enumerate(WISPS)] for turn in range(STREAK_TURNS)]),
    }


def rows_of(width, height, rows):
    """A sheet with a row for each way of the wind, the ways of a piece one after the other."""
    sheet = Sheet(width, height, sum(len(drawings) for _, drawings in rows[0]))
    for row in rows:
        for name, drawings in row:
            sheet.add(name, drawings, {"seconds": 0.2, "loop": "once"})
    return sheet


def wind_sheets():
    """What the wind does to the sea."""
    return {
        "wind-streaks": rows_of(48, 48, [[(f"streak-{size + 1}_{turn}", [streak(length, turn, step) if length else paw(turn, step) for step in range(3)])
                                          for size, length in enumerate(STREAKS)] for turn in range(STREAK_TURNS)]),
        "wind-caps": rows_of(32, 32, [[(f"cap-{kind + 1}_{way}", [white_cap(forward, kind, step) for step in range(4)])
                                       for kind in range(2)]
                                      for way, forward in ASSETS.DIRECTIONS.items()]),
        "wind-spray": rows_of(80, 80, [[(f"spray-{size + 1}_{lean}", [spray(length, lean, step) for step in range(4)])
                                        for size, length in enumerate(SPRAYS)] for lean in range(SPRAY_LEANS)]),
    }


# -------------------------------------------------------------------------------------------------------- sheets


class Sheet:
    """Drawings on a grid, with the names of their animations."""

    def __init__(self, width, height, columns):
        self.width, self.height, self.columns, self.cells, self.animations = width, height, columns, [], {}

    def add(self, name, drawings, play):
        """Adds an animation, a cell a drawing; its order may show a cell more than once."""
        first, seconds = len(self.cells), play["seconds"]
        self.cells += drawings
        frames = [first + index for index in play.get("order", range(len(drawings)))]
        entry = {"frames": frames, "frameDuration": seconds[0] if isinstance(seconds, tuple) else seconds}
        if isinstance(seconds, tuple):
            entry["frameDurations"] = list(seconds)
        self.animations[name] = entry | {"loop": play["loop"]}

    def image(self):
        """The picture of the sheet."""
        rows = -(-len(self.cells) // self.columns)
        picture = Image.new("RGBA", (self.columns * self.width, rows * self.height), (0, 0, 0, 0))
        for index, drawing in enumerate(self.cells):
            left, top = index % self.columns * self.width, index // self.columns * self.height
            for (x, y), letter in drawing.cells.items():
                x, y = x + self.width // 2, y + self.height // 2
                if not (0 <= x < self.width and 0 <= y < self.height):
                    raise ValueError(f"cell {index} is left at {x}, {y}")
                picture.putpixel((left + x, top + y), COLORS[letter])
        return picture

    def definition(self, name):
        """The sheet definition file of the engine; the pivot is the middle of the cell."""
        return {"format": "lionengine.sheet", "version": 1,
                "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
                "image": f"life/{name}.png", "cellWidth": self.width, "cellHeight": self.height,
                "columns": self.columns,
                "rows": -(-len(self.cells) // self.columns), "pivotX": self.width // 2, "pivotY": self.height // 2,
                "animations": self.animations}


def moving(width, height, poses, ways):
    """A sheet of animations for each way to look at, a row a way."""
    sheet = Sheet(width, height, sum(len(drawings) for _, drawings in poses.values()))
    for way, forward in ways.items():
        for name, (play, drawings) in poses.items():
            sheet.add(f"{name}_{way}", [drawing(forward) for drawing in drawings], play)
    return sheet


def named(width, height, columns, cells):
    """A sheet of still cells, each an animation of one frame."""
    sheet = Sheet(width, height, columns)
    for name, drawing in cells.items():
        sheet.add(name, [drawing()], {"seconds": 1.0, "loop": "once"})
    return sheet


def sheets():
    """Every sheet by its name."""
    return {
        "gulls": moving(48, 48, GULL_POSES, ASSETS.DIRECTIONS),
        "birds": moving(24, 24, BIRD_POSES, ASSETS.DIRECTIONS),
        "dolphin": moving(2 * CELL_ACROSS, 2 * CELL_DOWN, DOLPHIN_POSES, DOLPHIN_WAYS),
        "wood": named(72, 40, 2, {f"wood-{index + 1}": lambda index=index: wood(index) for index in range(len(WOOD))}),
        "weed": named(WRACK_CELL, 24, 4, WEEDS),
    } | wind_sheets() | air_sheets()


# ------------------------------------------------------------------------------------------------------- outputs


def write(folder):
    """Writes every output under a folder, with its provenance; returns their paths."""
    files = {}
    for name, sheet in sheets().items():
        ASSETS.save(sheet.image(), folder / LIFE / f"{name}.png")
        (folder / LIFE / f"{name}.json").write_bytes(ASSETS.json_bytes(sheet.definition(name)))
        for suffix, tools in ((".json", ["Python 3", SCRIPT]),
                              (".png", ["Python 3", f"Pillow {PIL.__version__}", SCRIPT])):
            files[name + suffix] = {"author": "Byron 3D Games Studio", "source": "generated",
                                    "license": "GPL-3.0-or-later", "tools": tools, "comment": "No generative model."}
    (folder / LIFE / PROVENANCE).write_bytes(
        ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))
    return [*files, PROVENANCE]


def decoded(path):
    """What a file holds: the pixels of an image, or its bytes."""
    return ASSETS.decoded(path) if path.suffix == ".png" else path.read_bytes()


def differences(committed):
    """The number of files, and the differences between two runs and between a run and the committed files."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        outputs = write(Path(one))
        write(Path(two))
        first, second, folder = Path(one) / LIFE, Path(two) / LIFE, committed / LIFE
        for name in outputs:
            if (first / name).read_bytes() != (second / name).read_bytes():
                found.append(f"{name}: two runs differ")
            if not (folder / name).is_file():
                found.append(f"{name}: not committed, run {SCRIPT}")
            elif decoded(first / name) != decoded(folder / name):
                found.append(f"{name}: the committed file is not the one of {SCRIPT} with Pillow {PIL.__version__}")
        known = {path.relative_to(folder).as_posix() for path in folder.rglob("*") if path.is_file()}
        found += [f"{name}: not an output of {SCRIPT}" for name in sorted(known - set(outputs))]
    return len(outputs), found


# ------------------------------------------------------------------------------------------------------- preview

CAPTURE = "docs/batches/2026-12-22-shore/captures/after-wide.png"
SAND, SEA = ASSETS.PALETTES["dry-sand"][0], ASSETS.PALETTES["deep-water"][0]


def frames_of(sheet, name):
    """The pictures of the frames of an animation."""
    picture = sheet.image()
    return [picture.crop((left, top, left + sheet.width, top + sheet.height)) for left, top in (
        (frame % sheet.columns * sheet.width, frame // sheet.columns * sheet.height)
        for frame in sheet.animations[name]["frames"])]


def preview_sheet():
    """Every animation, 4 times as large: two directions of the birds, the others at the bottom."""
    drawn = sheets()
    rows = [("gulls", name, SAND) for name in GULL_POSES] + [("birds", name, SEA) for name in BIRD_POSES]
    strips = [(sheet, f"{name}_{way}", color) for sheet, name, color in rows for way in ("right", "up_left")]
    strips += [("dolphin", f"{name}_{way}", SEA) for name in DOLPHIN_POSES for way in DOLPHIN_WAYS]
    strips += [("wood", name, SAND) for name in drawn["wood"].animations]
    strips += [("weed", name, SAND) for name in WEEDS]
    strips += [(sheet, name, SEA) for sheet in ("wind-streaks", "wind-caps", "wind-spray", "air-rain")
               for name in drawn[sheet].animations]
    strips += [("air-sand", name, SAND) for name in drawn["air-sand"].animations]
    places, x, y, high = [], 8, 8, 0
    for name, animation, color in strips:
        sheet = drawn[name]
        frames = frames_of(sheet, animation)
        wide, tall = 4 * sheet.width * len(frames), 4 * sheet.height
        if x > 8 and x + wide > 2400:
            x, y, high = 8, y + high, 0
        places.append((frames, f"{name}: {animation}", color, x, y))
        x, high = x + max(wide, 16 * len(name + animation) + 40) + 8, max(high, tall + 34)
    board = SHAPES.Sheet(8 + max(x + 4 * len(frames) * frames[0].width for frames, _, _, x, _ in places), y + high)
    for frames, label, color, x, y in places:
        board.label(x, y, label)
        for index, frame in enumerate(frames):
            large = frame.resize((4 * frame.width, 4 * frame.height), Image.Resampling.NEAREST)
            board.put(large, x + index * large.width, y + 26, color, 0)
    return board.picture


# What is on the beach of the review: a sheet, an animation, its frame, then where its pivot is.
SCENE = (
    *(("weed", f"wrack-{1 + index % 3}", 0, 420 + 32 * index, 604 - down) for index, down in enumerate(
        (0, 8, 18, 28, 38, 46, 51, 54, 55, 55, 54, 52, 50))),
    ("wood", "wood-1", 0, 590, 630), ("wood", "wood-2", 0, 716, 566), ("wood", "wood-3", 0, 560, 598),
    ("wood", "wood-4", 0, 760, 602), ("wood", "wood-5", 0, 900, 590), ("wood", "wood-6", 0, 480, 640),
    ("wood", "wood-7", 0, 820, 640), ("weed", "kelp", 0, 690, 612), ("weed", "green", 0, 620, 530),
    ("weed", "red", 0, 850, 560), ("weed", "scraps", 0, 520, 570),
    ("gulls", "stand_left", 0, 664, 510), ("gulls", "stand_right", 1, 700, 518), ("gulls", "walk_up_left", 0, 728, 506),
    ("gulls", "stand_down", 0, 770, 522), ("gulls", "peck_right", 1, 806, 516),
    ("gulls", "stand_up_right", 2, 640, 604),
    ("gulls", "takeoff_up_left", 2, 590, 540), ("gulls", "shadow-fly_left", 2, 540, 505),
    ("gulls", "fly_left", 2, 524, 495), ("gulls", "shadow-glide_up_right", 0, 910, 480),
    ("gulls", "glide_up_right", 0, 880, 464),
    *((("birds", f"{start}shadow_{way}", frame, x + 14, y + 8), ("birds", f"{start}fly_{way}", frame, x, y))[part]
      for start, way, x, y, frame in (("", "left", 330, 96, 2), ("", "left", 352, 110, 0), ("", "up_left", 390, 90, 1),
                                      ("dark-", "right", 160, 60, 2), ("dark-", "right", 140, 74, 0),
                                      ("dark-", "down_right", 420, 330, 2), ("", "down", 700, 250, 3))
      for part in range(2)),
    ("dolphin", "surface_right", 3, 240, 40), ("dolphin", "surface_left", 2, 400, 40),
    ("dolphin", "fin_right", 0, 60, 30), ("dolphin", "surface_right", 5, 260, 340),
)


def preview_beach():
    """The things on a picture of the game at its size, then two parts of it twice as large."""
    with Image.open(ROOT / CAPTURE) as capture:
        beach = capture.convert("RGBA")
    drawn = sheets()
    for name, animation, frame, x, y in SCENE:
        sheet = drawn[name]
        beach.alpha_composite(frames_of(sheet, animation)[frame], (x - sheet.width // 2, y - sheet.height // 2))
    whole = Image.new("RGBA", (beach.width, 3 * beach.height))
    whole.paste(beach, (0, 0))
    for index, (left, top) in enumerate(((400, 360), (0, 0))):
        part = beach.crop((left, top, left + beach.width // 2, top + beach.height // 2))
        whole.paste(part.resize(beach.size, Image.Resampling.NEAREST), (0, (index + 1) * beach.height))
    return whole


def main(arguments):
    """Runs the command line."""
    parser = argparse.ArgumentParser(description="Generate the life of the beach.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the repository")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write review pictures only")
    options = parser.parse_args(arguments)
    if options.check:
        count, found = differences(ROOT)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {count} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        for name, picture in (("sheet", preview_sheet()), ("on-beach", preview_beach())):
            ASSETS.save(picture.convert("RGB"), options.preview / f"{name}.png")
        return 0
    write(options.output or ROOT)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
