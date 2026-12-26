#!/usr/bin/env python3
"""Generates the life of the beach of Swell Window: gulls, sea birds, a dolphin, driftwood, seaweed, rain, and what
stands on the coast: the sea front of the town, its huts and its lifeguards, the groynes, the stream, the bunkers, pines;
then the bathers, what they bring on the sand and the photographers.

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
    weed.png       10 cells of 32 by 24, 4 a row: kelp, green, red and scraps, then wrack-1 to wrack-6, the line the tide
                   leaves: each fills the width of its cell and its thread crosses the sides at the same row, so the
                   pieces follow each other every 32 pixels in any order
And what the air carries, whose pieces the scene lays and moves, each for the ways it needs so that none is turned:
    air-rain.png   4 rows of 9 cells of 32 by 32: rain-1 to rain-3_<lean>, a cell each, a drop that falls, of 8, 14 and 20
                   pixels, its head at the bottom: lean 0 falls to the lower left, 4 straight down and 8 to the lower right,
                   by steps of 12 degrees; then ring, 3 cells, a drop on the water, fleck, 2 cells, a drop on the sand,
                   and veil, a white cell to tint, stretch and fade
And what stands on the coast, with the shadow of each thing in its cell:
    coast-town.png     8 columns of 32 by 48, each cell full: a length of the sea front, the wall at the top (the sea), then
                       the paving, then the road; any one follows any other. plain, joint, lamp, bench, bikes, tree, kiosk,
                       car, van, steps, then left and right, the two ends of it, the sand showing at their corner
    coast-things.png   4 columns of 64 by 64: hut-1 to hut-4, post (the lifeguards), rack (surfboards), boat, stairs and
                       planks (from the steps down the sand), rock-1 to rock-4, wet-1 to wet-4 (the same in the water),
                       bunker-1 to bunker-3, pine-1 to pine-3, fence, sign
    coast-flag.png     3 columns of 32 by 48: green, yellow and red, 3 cells each, a flag at its mast in the wind; the foot
                       of the mast is 16 pixels under the pivot
    coast-stream.png   8 columns of 64 by 32: stream-1 to stream-4, a frame each of the whole stream: 8 cells that follow
                       each other from the land to the sea, up, then again from the first
And who is on the beach without surfing, from above as the surfer is, with the shadow of each in its cell:
    people.png         32 columns of 40 by 40: adult-1 to adult-5, child-1 and child-2, each <look>-<pose>_<direction>:
        walk           4 cells; photographer-1 and photographer-2 have it too, to go to their place
        wade, swim     2 cells in the water to the waist, its ring around, then 4 cells of a stroke, the body under the water
        back, front    2 cells, an adult that lies on a towel, on its back then on its front, its head toward the land;
        sit, read      2 cells, it sits toward the sea, then with a book. These have the ways of a towel: straight, and
                       leaning to the left and to the right
        dig            3 cells, a child that digs, <look>-dig
                       then towel-1 to towel-5 with the ways of a towel, parasol-1 to parasol-4, bag, cooler, castle, ball,
                       and case, the bag of a photographer
    photographer.png   18 columns of 56 by 56: <frame>-<photographer>_<way>, a cell each, 2 photographers, for 9 ways from
                       the left to the right of the sea: aim behind its long lens, shot with the glint of the picture,
                       back when the camera jumps, rest when it looks over it; the middle of the tripod is at the pivot
The wind over the sea and the sand is in sprites/wind-*, from generate-assets.py, that takes its colors and the class Drawing
here.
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
# What stands on the coast: the stone, the road, the leaves, the paints, the concrete, then the stream and its wet sand.
COAST_COLORS = {
    "S": (236, 226, 208), "T": (212, 200, 184), "t": (170, 157, 148),
    "E": (92, 90, 106), "F": (108, 106, 122), "z": (70, 68, 84),
    "L": (128, 162, 82), "M": (84, 126, 72), "N": (52, 86, 62),
    "R": (220, 78, 66), "r": (166, 48, 56), "P": (74, 140, 192), "p": (46, 98, 152),
    "C": (78, 178, 162), "c": (46, 132, 126), "K": (178, 174, 168), "Q": (142, 138, 138), "Z": (108, 104, 110),
    "U": ASSETS.PALETTES["shallow-water"][0], "X": ASSETS.PALETTES["shallow-water"][2],
    "J": ASSETS.PALETTES["shallow-water"][3], "o": WET[0],
}
# The people of the beach: a clear skin, a tanned one and a dark one, each with its shade, the hair, a pink, the straw.
PEOPLE_COLORS = {
    "(": SUIT["s"], ")": SUIT["S"], "[": (214, 148, 104), "]": (170, 106, 76), "{": (142, 92, 66), "}": (104, 64, 50),
    "<": (232, 188, 96), ">": (52, 42, 48), "+": (176, 88, 46), "*": (238, 116, 158), "=": (236, 206, 134),
    "-": (200, 158, 92),
}
# The colors that let the ground through: a shadow, then a body under water as the surfer has it, and foam that closes.
CLEAR_COLORS = {"x": ASSETS.GROUND_COLORS["x"], "u": SUNK["u"], "V": SUNK["v"], "q": FOAM[0] + (150,),
                # the wind on the sea: a glint and its shade, then the spray, thinner and thinner
                "s": FOAM[0] + (152,), "d": SUIT["k"] + (76,), "e": FOAM[0] + (78,), "m": FOAM[0] + (205,),
                "n": FOAM[0] + (92,),
                # the air: a drop from its tail to its head and the ring it leaves, a fleck on the sand, a wisp of sand
                "h": (232, 242, 246, 76), "H": (232, 242, 246, 136), "O": (240, 248, 250, 186), "l": (232, 242, 246, 96),
                "f": (112, 92, 84, 76), "i": (255, 244, 220, 168), "I": (255, 244, 220, 92), "j": (150, 116, 84, 44)}
COLORS = {letter: color + (255,) for letter, color in ({
    "k": SUIT["k"], "y": SUIT["y"], "w": FOAM[0], "W": FOAM[1], "v": FOAM[2],
    "a": DUNE[4], "A": DUNE[5], "b": WET[3], "B": WET[4],
} | EXTRA_COLORS | COAST_COLORS | PEOPLE_COLORS).items()} | CLEAR_COLORS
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
HEAPS = (((-6, 6), (5, 9)), ((1, 8),), ((-9, 5), (8, 6)), ((-3, 7),), ((-10, 4), (2, 5)), ((-5, 3), (9, 6)))
# The red one is old and dull there: a bright spot would show each time the piece comes back.
AMONG = (GREEN, ("9", "7", "7"), KELP, KELP, ("a", "0", "7"), KELP)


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
         **{f"wrack-{index + 1}": lambda index=index: wrack(index) for index in range(len(HEAPS))}}

# ----------------------------------------------------------------------------------------------------------- air

DROPS, RAIN_LEANS, RAIN_STEP = (8, 14, 20), 9, 12.0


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


def air_sheets():
    """What the air carries: the rain."""
    rain = Sheet(32, 32, RAIN_LEANS)
    for size, length in enumerate(DROPS):
        for lean in range(RAIN_LEANS):
            rain.add(f"rain-{size + 1}_{lean}", [drop(length, lean)], {"seconds": 1.0, "loop": "once"})
    for name, drawings in (("ring", [ring(step) for step in range(3)]), ("fleck", [fleck(step) for step in range(2)]),
                           ("veil", [veil()])):
        rain.add(name, drawings, {"seconds": 0.1, "loop": "once"})
    return {"air-rain": rain}


# --------------------------------------------------------------------------------------------------------- coast

# The sea front, from the sea to the land: the wall, the paving, the kerb and the road, by row of its cell.
FRONT_WIDE, FRONT_TALL, PAVING, KERB, ROAD = 32, 48, 6, 30, 33
# What a color becomes in the shadow of a thing that stands on it.
SHADED = {"S": "T", "T": "t", "t": "Q", "E": "z", "F": "z", "w": "v", "W": "v"}


def box(left, top, width, height):
    """The pixels of a rectangle."""
    return {(x, y) for x in range(left, left + width) for y in range(top, top + height)}


def cast(drawing, pixels, across, down):
    """The shadow of a thing on what is already drawn."""
    for x, y in pixels:
        place = (x + across, y + down)
        if place not in pixels and place in drawing.cells:
            drawing.cells[place] = SHADED.get(drawing.cells[place], drawing.cells[place])


def stand(drawing, pixels, colors, away=(2, 2)):
    """A thing on the ground of a cell: its shadow, its line, then its colors by its edges."""
    whole = SHAPES.grown(pixels)
    cast(drawing, whole, *away)
    drawing.fill({place for place in whole if place in drawing.cells}, INK)
    drawing.lit(pixels, *colors)


def front(kind="plain"):
    """A length of the sea front of the town; the light and the pattern join at the sides."""
    drawing, rng = Drawing(), ASSETS.Rng(900 + sum(map(ord, kind)))
    for x in range(FRONT_WIDE):
        for y in range(FRONT_TALL):
            if y < PAVING:
                letter = INK if y == 0 else "t" if y == PAVING - 1 else "T" if x == 15 or y == PAVING - 2 else "S"
            elif y < KERB:
                row = (y - PAVING) // 8
                joint = (y - PAVING) % 8 == 7 or (x + 4 * (row % 2)) % 8 == 7
                letter = "t" if y == PAVING else "T" if joint else "S"
            elif y < ROAD:
                letter = "S" if y < ROAD - 1 else "z"
            else:
                letter = "w" if y in (40, 41) and 6 <= x < 22 else "F" if not rng.between(0, 7) else "E"
            drawing.cells[x - 16, y - 24] = letter
    for _ in range(5):
        drawing.cells[rng.between(-15, 14), rng.between(-16, 4)] = "T"
    FRONTS[kind](drawing)
    return drawing


def front_joint(drawing):
    """A worn joint of the wall and a grid of the gutter."""
    drawing.fill(box(-4, -23, 1, 5), "t")
    drawing.fill(box(5, 7, 7, 1), "z")


def front_lamp(drawing):
    """A street lamp and its two arms."""
    stand(drawing, box(-7, -13, 14, 1), ("Z", "Z", "z"), (3, 3))
    stand(drawing, SHAPES.disc(0.5, -12.5, 2.2), ("Q", "Z", "z"), (3, 3))
    for x in (-7, 5):
        drawing.fill(box(x, -14, 3, 3), "y")
        drawing.fill([(x, -14)], "w")


def front_bench(drawing):
    """A bench that looks at the sea."""
    stand(drawing, box(-9, -13, 18, 5), ("5", "5", "6"))
    drawing.fill(box(-9, -11, 18, 1), "6")
    drawing.fill(box(-9, -8, 18, 1), "7")


def bike(drawing, x, y, paint):
    """A bicycle on its stand."""
    for wheel in (x, x + 8):
        around = SHAPES.disc(wheel + 0.5, y + 0.5, 3.1) - SHAPES.disc(wheel + 0.5, y + 0.5, 2.0)
        cast(drawing, around, 1, 1)
        drawing.fill(around, INK)
    for start, end in (((0, 0), (3, -4)), ((3, -4), (7, -4)), ((3, 0), (7, -4)), ((0, 0), (3, 0)), ((8, 0), (6, -6))):
        steps = max(abs(end[0] - start[0]), abs(end[1] - start[1]))
        drawing.fill([(x + round(start[0] + (end[0] - start[0]) * step / steps),
                       y + round(start[1] + (end[1] - start[1]) * step / steps)) for step in range(steps + 1)], paint)
    drawing.fill([(x + 2, y - 6), (x + 3, y - 6), (x + 6, y - 7), (x + 7, y - 7)], INK)


def front_bikes(drawing):
    """The rack of bicycles."""
    for x, y, paint in ((-13, -7, "R"), (1, -7, "p"), (-9, 2, "c"), (4, 2, "Y")):
        bike(drawing, x, y, paint)


def crown(drawing, discs, seed, away):
    """The leaves of a tree seen from above, in clumps."""
    rng = ASSETS.Rng(seed)
    pixels = set().union(*(SHAPES.disc(x + 0.5, y + 0.5, size) for x, y, size in discs))
    if away[2]:
        drawing.lit(pixels, "M", "M", "N")
        drawing.outline()
        drawing.shadow(*away[:2])
    else:
        stand(drawing, pixels, ("M", "M", "N"), away[:2])
    for x, y, size in discs:
        drawing.fill(SHAPES.disc(x + 1.5, y + 1.8, size - 1.0) & pixels, "N")
        drawing.fill(SHAPES.disc(x - 0.2, y - 0.2, size - 1.4) & pixels, "M")
        drawing.fill({place for place in SHAPES.disc(x - 1.0, y - 1.2, size * 0.5) if rng.between(0, 3)}, "L", pixels)


def front_tree(drawing):
    """A tree in its square of earth."""
    drawing.fill(box(-8, -15, 16, 16), "6")
    crown(drawing, ((-3, -10, 5.5), (4, -11, 5.0), (0, -4, 6.0), (5, -5, 4.6), (-5, -4, 4.2)), 931, (3, 3, False))


def front_kiosk(drawing):
    """The kiosk of the ice creams, its awning on the side of the wall."""
    roof = box(-12, -9, 24, 12)
    stand(drawing, box(-13, -16, 26, 20), ("w", "w", "v"), (1, 3))
    for x in range(-13, 13):
        drawing.fill(box(x, -16, 1, 7), "R" if (x + 13) // 4 % 2 else "w")
        drawing.fill([(x, -10)], "r" if (x + 13) // 4 % 2 else "v")
    drawing.lit(roof, "C", "C", "c")
    drawing.fill(box(-12, -3, 24, 1), "c")
    drawing.fill(box(-2, -7, 4, 3) | {(-1, -8), (0, -8)}, "w")
    drawing.fill([(-1, -4), (0, -4), (-1, -3), (0, -3), (0, -2)], "Y")


def front_car(drawing):
    """A car parked along the kerb."""
    stand(drawing, box(-11, 11, 22, 9) - {(-11, 11), (10, 11), (-11, 19), (10, 19)}, ("P", "P", "p"), (1, 2))
    drawing.fill(box(-6, 12, 3, 7) | box(4, 12, 2, 7), "z")
    drawing.fill(box(-3, 12, 7, 7), "P")
    drawing.fill(box(-3, 12, 7, 1), "g")
    drawing.fill([(-11, 12), (-11, 18)], "y")
    drawing.fill([(10, 12), (10, 18)], "r")


def front_van(drawing):
    """The van of a surfer, two boards on its roof."""
    stand(drawing, box(-14, 10, 27, 11) - {(-14, 10), (12, 10), (-14, 20), (12, 20)}, ("w", "W", "Y"), (1, 2))
    drawing.fill(box(-14, 17, 27, 3) - {(-14, 19), (12, 19)}, "Y")
    drawing.fill(box(-12, 12, 3, 7), "z")
    for y, paint in ((12, "C"), (15, "R")):
        drawing.fill(box(-7, y, 17, 2) - {(-7, y + 1), (9, y + 1)}, paint)
    drawing.fill([(12, 12), (12, 18)], "r")


def front_steps(drawing):
    """The gap of the wall where the steps go down to the sand."""
    drawing.fill(box(-11, -24, 22, 9), "S")
    for y in range(-24, -15, 3):
        drawing.fill(box(-10, y + 1, 20, 1), "t")
        drawing.fill(box(-10, y + 2, 20, 1), "T")
    for x in (-12, 11):
        drawing.fill(box(x, -24, 1, 11), INK)
    drawing.fill(box(-10, -15, 20, 1), "t")


def front_end(drawing, side):
    """The end of the sea front: the wall turns round it, down to the land."""
    radius = 26.0
    for x, y in list(drawing.cells):
        across, down = side * (x + 0.5) - (16 - radius), y + 0.5 - (-24 + radius)
        if across <= 0:
            continue
        away = math.sqrt(across ** 2 + min(0.0, down) ** 2)
        if away > radius:
            del drawing.cells[x, y]
        elif away > radius - PAVING:
            edge = radius - away
            drawing.cells[x, y] = INK if edge < 1.2 else "t" if edge > PAVING - 1.2 else "S"
        elif y >= ROAD - 24:
            drawing.cells[x, y] = "S" if y < 14 else "L" if (x * 5 + y * 3) % 7 < 2 else "M"


FRONTS = {"plain": lambda drawing: None, "joint": front_joint, "lamp": front_lamp, "bench": front_bench,
          "bikes": front_bikes, "tree": front_tree, "kiosk": front_kiosk, "car": front_car,
          "van": front_van, "steps": front_steps,
          "left": lambda drawing: front_end(drawing, -1), "right": lambda drawing: front_end(drawing, 1)}


def hut(paint, shade):
    """A beach hut from above: the boards of its two slopes, painted by bands, and the step of its door."""
    drawing = Drawing()
    for x in range(-13, 13):
        for y in range(-13, 13):
            band = (y + 13) // 4 % 2
            left = x < 0
            letter = ("w" if left else "W") if band else (paint if left else shade)
            drawing.cells[x, y] = "v" if x == 12 or y == 12 else letter
    drawing.fill(box(-1, -13, 2, 26), "w")
    drawing.fill(box(1, -13, 1, 26), shade)
    drawing.fill(box(-5, -17, 10, 4), "1")
    drawing.fill(box(-5, -15, 10, 1), "2")
    drawing.outline()
    drawing.shadow(3, 3)
    return drawing


def post():
    """The post of the lifeguards: a cabin on a deck of wood, its ramp to the sand, its buoy."""
    drawing = Drawing()
    drawing.fill(box(-20, -10, 40, 28), "1")
    for x in range(-20, 20, 4):
        drawing.fill(box(x, -10, 1, 28), "2")
    ramp = box(-6, -24, 11, 14)
    drawing.fill(ramp, "1")
    for y in range(-24, -10, 3):
        drawing.fill(box(-6, y, 11, 1), "3")
    drawing.outline()
    drawing.shadow(4, 4)
    cabin = box(-15, -4, 30, 19)
    drawing.fill({(x + 2, y + 2) for x, y in cabin} & set(drawing.cells), "3")
    drawing.fill(SHAPES.grown(cabin), INK)
    drawing.lit(box(-15, -4, 30, 10), "R", "R", "r")
    drawing.lit(box(-15, 5, 30, 10), "r", "r", "r")
    drawing.fill(box(-15, 5, 30, 1), "w")
    drawing.fill(box(-3, -4, 6, 19), "y")
    drawing.fill(box(2, -4, 1, 19), "Y")
    ring = SHAPES.disc(13.0, -7.0, 3.6) - SHAPES.disc(13.0, -7.0, 1.3)
    drawing.fill(ring, "w")
    drawing.fill({(x, y) for x, y in ring if (x < 13) == (y < -7)}, "R")
    return drawing


def rack():
    """Surfboards for hire, side by side on their rack."""
    drawing = Drawing()
    drawing.fill(box(-23, -4, 46, 2) | box(-23, 5, 46, 2), "6")
    for index, (paint, line) in enumerate((("w", "R"), ("y", "p"), ("C", "w"), ("w", "P"), ("R", "w"))):
        middle = -18 + 9 * index
        board = SHAPES.polygon([(middle + side * half + 0.5, y + 0.5) for side, places in (
            (1, ((0.4, -13), (2.6, -9), (3.4, -1), (3.0, 7), (1.6, 12))),
            (-1, ((1.6, 12), (3.0, 7), (3.4, -1), (2.6, -9), (0.4, -13)))) for half, y in places])
        drawing.fill(SHAPES.grown(board), INK)
        drawing.lit(board, paint, paint, "v" if paint == "w" else paint)
        drawing.fill(box(middle, -10, 1, 20), line, board)
    drawing.shadow(3, 3)
    return drawing


def boat():
    """A small boat pulled up on the sand."""
    drawing = Drawing()
    hull = SHAPES.polygon([(-21, -5), (10, -7), (18, -4), (23, 0), (18, 4), (10, 7), (-21, 5)])
    inside = SHAPES.polygon([(-18, -3), (9, -4.5), (15, -2), (18, 0), (15, 2), (9, 4.5), (-18, 3)])
    drawing.lit(hull, "w", "w", "p")
    drawing.fill(inside, "5")
    drawing.fill({place for place in inside if place[1] < -2 or place[0] < -16}, "6")
    for x in (-10, 0, 9):
        drawing.fill(box(x, -6, 3, 12), "1", inside)
    drawing.fill(drawing.line([(-14, 1), (6, -1)], 0.5), "4")
    drawing.outline()
    drawing.shadow(2, 3)
    return drawing


def stairs():
    """The steps from the wall down to the sand."""
    drawing = Drawing()
    for step in range(4):
        half = 12 + step
        drawing.fill(box(-half, 5 - 4 * step, 2 * half, 4), "S")
        drawing.fill(box(-half, 7 - 4 * step, 2 * half, 1), "T")
        drawing.fill(box(-half, 8 - 4 * step, 2 * half, 1), "t")
    drawing.outline("t")
    drawing.shadow(2, 1)
    return drawing


def planks():
    """A length of the way of planks laid on the sand, that ends under it."""
    drawing, rng = Drawing(), ASSETS.Rng(951)
    for y in range(-24, 24, 4):
        left, right = -9 - rng.between(0, 1), 9 + rng.between(0, 1)
        color = rng.pick("112")
        drawing.fill(box(left, y, right - left, 3), color)
        drawing.fill(box(left, y + 3, right - left, 1), "4")
        for _ in range(max(0, -12 - y) // 2):
            drawing.cells.pop((rng.between(-10, 9), y + rng.between(0, 3)), None)
    drawing.shadow(1, 1)
    return drawing


# The rocks of the groynes: their corners.
ROCKS = (((-15, -4), (-7, -12), (6, -11), (15, -3), (12, 8), (-2, 12), (-13, 7)),
         ((-13, -9), (2, -13), (13, -7), (14, 5), (4, 11), (-10, 9), (-15, 0)),
         ((-10, -11), (8, -10), (13, 1), (7, 11), (-7, 12), (-14, 2)),
         ((-16, -2), (-9, -10), (9, -12), (16, -1), (9, 9), (-9, 10)))


def rock(index, wet):
    """A block of a groyne: its top in the light, its sides, and the weed on it where the sea comes."""
    drawing, rng = Drawing(), ASSETS.Rng(960 + index)
    corners = ROCKS[index]
    light, middle, dark = ("Q", "Z", "E") if wet else ("K", "Q", "Z")
    whole = SHAPES.polygon([(float(x), float(y)) for x, y in corners])
    top = SHAPES.polygon([(x * 0.66 - 1.6, y * 0.62 - 2.2) for x, y in corners])
    drawing.fill(whole, dark)
    drawing.fill({(x, y) for x, y in whole if x + y < 0}, middle)
    drawing.lit(top, "S" if not wet else "K", light, middle)
    for _ in range(12):
        drawing.fill([(rng.between(-10, 10), rng.between(-9, 8))], middle, top)
    if wet:
        for _ in range(40):
            drawing.fill([(rng.between(-15, 15), rng.between(-13, 13))], rng.pick("0N"), whole - top)
    drawing.outline()
    drawing.shadow(2, 2)
    return drawing


def bunker(index):
    """A block of the Atlantic wall, fallen from the dune: its slab, its slit, its rust and its paint, the sand on it."""
    turn, wide, tall = ((0.32, 23, 14), (-0.5, 19, 15), (0.1, 24, 12))[index]
    drawing, rng = Drawing((math.sin(turn), math.cos(turn))), ASSETS.Rng(970 + index)
    slab = drawing.shape([(-wide, -tall), (wide, -tall), (wide, tall - 7), (wide - 8, tall), (8 - wide, tall),
                          (-wide, tall - 7)])
    top = drawing.shape([(3 - wide, 4 - tall), (wide - 4, 4 - tall), (wide - 4, tall - 8), (wide - 10, tall - 3),
                         (10 - wide, tall - 3), (3 - wide, tall - 8)])
    drawing.lit(slab, "Q", "Q", "Z")
    drawing.lit(top, "S", "K", "Q")
    drawing.fill(drawing.shape([(-11, tall - 7), (7, tall - 7), (5, tall - 3), (-9, tall - 3)]), INK)
    drawing.fill(drawing.line([(-wide + 6, -2), (-4, -5), (2, 1), (wide - 6, -3)], 0.5), "Z", top)
    drawing.fill(drawing.line([(-10, tall - 9), (-10, tall - 13)], 0.5), "5", top)
    for start, paint in ((-9, "P"), (-2, "R"), (5, "y")):
        drawing.fill(drawing.line([(start, -8), (start + 2, -4), (start + 4, -8), (start + 5, -4)], 0.8), paint, top)
    for _ in range(60):
        drawing.fill([(rng.between(-wide, wide), rng.between(-tall, tall))], rng.pick("QKt"), top)
    drawing.outline()
    drawing.shadow(4, 4)
    return drawing


PINES = (((-9, -4, 8.5), (3, -9, 8.0), (10, 0, 8.0), (-4, 6, 8.5), (6, 9, 7.0), (0, 0, 8.0)),
         ((-7, -6, 8.0), (6, -6, 8.5), (0, 5, 9.0), (-10, 4, 6.0), (10, 5, 6.0)),
         ((-4, -4, 7.5), (6, -2, 7.0), (0, 6, 7.0)))


def pine(index):
    """The crown of a pine of the dune."""
    drawing = Drawing()
    crown(drawing, PINES[index], 980 + index, (4, 4, True))
    return drawing


def fence():
    """A fence of chestnut that holds the sand."""
    drawing, rng = Drawing(), ASSETS.Rng(990)
    for x in range(-28, 28, 4):
        top = -5 + rng.between(-1, 1) + round(2 * math.sin(x / 9))
        drawing.fill(box(x, top, 2, 9), "5")
        drawing.fill(box(x + 1, top + 1, 1, 8), "6")
    for x in range(-28, 27):
        y = round(2 * math.sin(x / 9))
        drawing.fill([(x, y - 3), (x, y + 1)], "7")
    drawing.shadow(2, 2)
    return drawing


def sign():
    """The board with the name of a spot, on its two posts."""
    drawing = Drawing()
    drawing.fill(box(-9, -2, 2, 12) | box(7, -2, 2, 12), "6")
    drawing.fill(box(-12, -9, 24, 10), "w")
    drawing.fill(box(-12, -9, 24, 3), "p")
    for left, wide in ((-10, 7), (-2, 4), (3, 6)):
        drawing.fill(box(left, -4, wide, 1), "E")
    drawing.fill(box(-10, -2, 14, 1), "Q")
    drawing.outline()
    drawing.shadow(2, 2)
    return drawing


def flag(paint, shade, step):
    """A flag at its mast, that beats in the wind."""
    drawing = Drawing()
    drawing.fill({(x + 4 + (y + 12) // 3, 16) for x in range(3) for y in range(0, 12)}, SHADE)
    drawing.fill(box(-10, -20, 2, 36), "w")
    drawing.fill(box(-9, -20, 1, 36), "v")
    for x in range(-8, 11):
        wave = 1.8 * math.sin(math.tau * (x / 13 - step / 3)) * min(1.0, (x + 8) / 6)
        top = math.floor(-18 + wave + 0.5)
        color = shade if math.cos(math.tau * (x / 13 - step / 3)) > 0.35 else paint
        drawing.fill(box(x, top, 1, 12), color)
    drawing.outline()
    return drawing


FLAGS = {"green": ("M", "N"), "yellow": ("y", "Y"), "red": ("R", "r")}
# The stream: its cells from the land to the sea, its frames, and the rows its glints go in all of them.
STREAM_CELLS, STREAM_FRAMES, STREAM_WIDE, STREAM_TALL = 8, 4, 64, 32
STREAM_LONG = STREAM_CELLS * STREAM_TALL


def stream(part, frame):
    """A length of the stream that goes to the sea: it winds, and its first cell follows its last one."""
    drawing, rng = Drawing(), ASSETS.Rng(1000 + part)
    for down in range(STREAM_TALL):
        way = part * STREAM_TALL + STREAM_TALL - 1 - down
        turn = math.tau * way / STREAM_LONG
        middle = 8 * math.sin(turn) + 3 * math.sin(3 * turn + 1.0)
        half = 10 + 2.2 * math.sin(2 * turn + 0.5) + 0.8 * math.sin(9 * turn)
        for x in range(-STREAM_WIDE // 2 + 1, STREAM_WIDE // 2 - 1):
            edge = half - abs(x + 0.5 - middle)
            if edge > 0:
                letter = "X" if edge < 2.4 else "U"
                # the glints go with the water
                lane = (x + 32) // 3
                if edge > 3 and lane % 2 and (way - 8 * frame + lane * 11) % 32 < 7 and (x + 32) % 3 == 1:
                    letter = "J"
                drawing.cells[x, down - 16] = letter
            elif edge > -4 or (edge > -6 and rng.between(0, 1)):
                drawing.cells[x, down - 16] = "o"
    return drawing


def coast_sheets():
    """What stands on the coast."""
    things = {f"hut-{index + 1}": lambda paints=paints: hut(*paints) for index, paints in enumerate(
        (("P", "p"), ("R", "r"), ("C", "c"), ("y", "Y")))}
    things |= {"post": post, "rack": rack, "boat": boat, "stairs": stairs, "planks": planks}
    for name, wet in (("rock", False), ("wet", True)):
        things |= {f"{name}-{index + 1}": lambda index=index, wet=wet: rock(index, wet) for index in range(len(ROCKS))}
    things |= {f"bunker-{index + 1}": lambda index=index: bunker(index) for index in range(3)}
    things |= {f"pine-{index + 1}": lambda index=index: pine(index) for index in range(len(PINES))}
    things |= {"fence": fence, "sign": sign}
    flags = Sheet(32, 48, 3)
    for name, paints in FLAGS.items():
        flags.add(name, [flag(*paints, step) for step in range(3)], {"seconds": 0.16, "loop": "loop"})
    water = Sheet(STREAM_WIDE, STREAM_TALL, STREAM_CELLS)
    for frame in range(STREAM_FRAMES):
        water.add(f"stream-{frame + 1}", [stream(part, frame) for part in range(STREAM_CELLS)],
                  {"seconds": 0.2, "loop": "once"})
    return {"coast-town": named(FRONT_WIDE, FRONT_TALL, 8, {kind: lambda kind=kind: front(kind) for kind in FRONTS}),
            "coast-things": named(64, 64, 4, things), "coast-flag": flags, "coast-stream": water}


# -------------------------------------------------------------------------------------------------------- people

# Who is on the beach without surfing: the skin and its shade, the hair, what is worn on the body and at the hips, a hat
# of straw or a cap, long hair, then the size. A letter that is None leaves the skin.
LOOKS = {
    "adult-1": {"skin": "()", "hair": "6", "top": None, "hips": "P"},
    "adult-2": {"skin": "[]", "hair": "<", "top": "R", "hips": "R", "long": True},
    "adult-3": {"skin": "{}", "hair": ">", "top": None, "hips": "y"},
    "adult-4": {"skin": "()", "hair": "+", "top": "C", "hips": "C", "long": True},
    "adult-5": {"skin": "[]", "hair": "6", "top": "w", "hips": "p", "hat": "=-"},
    "child-1": {"skin": "()", "hair": "<", "top": None, "hips": "R", "size": 0.74},
    "child-2": {"skin": "[]", "hair": ">", "top": "*", "hips": "*", "size": 0.7, "long": True},
    "photographer-1": {"skin": "()", "hair": "6", "top": "M", "hips": "E", "hat": "4>"},
    "photographer-2": {"skin": "{}", "hair": ">", "top": "R", "hips": "E", "hat": "=-"},
}
ADULTS = [name for name in LOOKS if name.startswith("adult")]
CHILDREN = [name for name in LOOKS if name.startswith("child")]
# The sides of the cells of the people and of the photographer.
PERSON_CELL, CAMERA_CELL = 40, 56
# The ways a towel lies: the head of who is on it toward the land, straight or leaning to a side.
TOWEL_WAYS = {"straight": (0.0, 1.0), "left": (-0.34, 1.0), "right": (0.34, 1.0)}
# The stripes of the towels.
TOWELS = (("R", "w"), ("P", "w"), ("y", "Y"), ("C", "w"), ("*", "w"))
PARASOLS = (("R", "w"), ("P", "w"), ("y", "C"), ("C", "w"))


def oval(drawing, x, y, across, ahead):
    """The pixels of an oval of the body."""
    return drawing.shape([(x + across * math.cos(math.tau * step / 16), y + ahead * math.sin(math.tau * step / 16))
                          for step in range(16)])


def person_head(drawing, look, x, y, up=False):
    """A head from above, the hair with a line of the face ahead of it, or the face of who lies on the back."""
    size = 0.5 + look.get("size", 1.0) / 2
    skin, shade = look["skin"]
    if look.get("long"):
        drawing.fill(oval(drawing, x, y - 1.6 * size, 2.9 * size, 3.0 * size), look["hair"])
    if look.get("hat") and not up:
        brim, crown_letter = look["hat"]
        drawing.lit(oval(drawing, x, y, 4.6 * size, 4.6 * size), brim, brim, crown_letter)
        drawing.fill(oval(drawing, x, y, 2.4 * size, 2.4 * size), crown_letter)
        return
    skull = oval(drawing, x, y, 3.2 * size, 3.4 * size)
    drawing.fill(skull, skin if up else look["hair"])
    if up:
        drawing.fill(oval(drawing, x, y + 2.6 * size, 3.4 * size, 2.0 * size) & skull, look["hair"])
        drawing.fill(drawing.line([(x - 1.6, y - 0.1), (x + 1.6, y - 0.1)], 0.6) & skull, INK)
    else:
        drawing.fill(oval(drawing, x, y + 4.4 * size, 2.6 * size, 2.2 * size) & skull, skin)
        drawing.fill(drawing.line([(x - 1.4, y - 0.8), (x - 0.4, y + 0.6)], 0.5) & skull,
                     {"6": "5", "<": "y", "+": "5"}.get(look["hair"], look["hair"]))


def person_torso(drawing, look):
    """The shoulders of who stands, from above."""
    size = look.get("size", 1.0)
    skin, shade = look["skin"]
    body = oval(drawing, 0, 0, 5.9 * size, 3.3 * size)
    if look["top"] and not look.get("long"):
        drawing.lit(body, look["top"], look["top"], SHADED.get(look["top"], look["top"]))
    else:
        drawing.lit(body, skin, skin, shade)
        if look["top"]:
            for side in (-1, 1):
                drawing.fill(drawing.line([(side * 3.2 * size, -3 * size), (side * 3.2 * size, 3 * size)], 0.6), look["top"],
                             body)


def limbs(drawing, look, lines, half=1.3):
    """Arms or legs of skin, in the shade of the body."""
    skin, shade = look["skin"]
    size = look.get("size", 1.0)
    for line in lines:
        drawing.lit(drawing.line([(x * size, y * size) for x, y in line], half * (0.4 + 0.6 * size)), skin, skin, shade)


def walking(forward, look, step):
    """Who walks, from above: a foot ahead of the other, the arms the other way."""
    drawing, swing = Drawing(forward), (1.0, 0.0, -1.0, 0.0)[step]
    limbs(drawing, look, [((side * 2.3, 0.0), (side * 2.3, side * swing * 5.2 + 0.1)) for side in (-1, 1)], 1.5)
    limbs(drawing, look, [((side * 5.2, 0.0), (side * 6.2, -side * swing * 4.2 + 0.1)) for side in (-1, 1)])
    person_torso(drawing, look)
    person_head(drawing, look, 0.0, 0.8)
    drawing.outline()
    drawing.shadow(3, 3)
    return drawing


def lapping(drawing, radius, step, letter="w"):
    """The ring of the water around who stands in it, that breaks and turns."""
    ring_cells = set()
    for index in range(48):
        if (index + 4 * step) % 12 > 7:
            continue
        angle = math.tau * index / 48
        ring_cells.add((math.floor(radius * math.cos(angle) + 0.5), math.floor(radius * 0.86 * math.sin(angle) + 1.0)))
    drawing.fill(ring_cells - set(drawing.cells), letter)


def wading(forward, look, step):
    """Who stands in the water to the waist: the arms on it, the ring it makes."""
    drawing, size = Drawing(forward), look.get("size", 1.0)
    reach = (1.0, 2.6)[step]
    limbs(drawing, look, [((side * 5.0, 0.4), (side * 7.6, reach)) for side in (-1, 1)])
    person_torso(drawing, look)
    person_head(drawing, look, 0.0, 0.8)
    drawing.outline()
    drawing.shadow(1, 2)
    lapping(drawing, 10.6 * size + 1.0, step)
    return drawing


def swimming(forward, look, step):
    """Who swims: the head and the arms over the water, the rest under it, a kick behind."""
    drawing, size = Drawing(forward), look.get("size", 1.0)
    sunk = drawing.profile(((-11.0 * size, 0.8), (-6.0 * size, 1.9 * size), (0.0, 3.4 * size), (3.0 * size, 3.0 * size)))
    hands = (((1.6, 8.6),), ((5.6, 6.6),), ((7.4, 1.0),), ((3.0, 2.0),))[step][0]
    limbs(drawing, look, [((side * 3.6, 1.8), (side * hands[0], hands[1])) for side in (-1, 1)])
    person_head(drawing, look, 0.0, 3.4 * size)
    drawing.outline()
    drawing.fill(sunk - set(drawing.cells), "V")
    if step in (2, 3):
        for x, y in ((-2.0, -12.0), (1.6, -13.0), (3.4, -11.0), (-0.4, -14.2))[:4 if step == 2 else 2]:
            drawing.fill(drawing.line([(x * size, y * size), (x * size + 0.4, y * size)], 0.8), "w")
    drawing.fill({(x, y) for x, y in drawing.line([(-4.4 * size, -3 * size), (-5.6 * size, -9 * size)], 0.5)
                  | drawing.line([(4.4 * size, -3 * size), (5.6 * size, -9 * size)], 0.5)} - set(drawing.cells), "q")
    return drawing


def lying(forward, look, front_up, step):
    """Who lies on a towel, the head toward the land: on the back, or on the front with a foot in the air."""
    drawing = Drawing((-forward[0], -forward[1]))
    skin, shade = look["skin"]
    kick = step * 4.0 if not front_up else 0.0
    limbs(drawing, look, [((-1.9, -3.0), (-2.4, -11.5)), ((1.9, -3.0), (2.6, -11.5 + kick))], 1.5)
    if front_up:
        elbow = 7.0 if step else 5.2
        limbs(drawing, look, [((-4.2, 4.4), (-6.0, -1.6)), ((4.2, 4.4), (elbow, 7.4 if step else -1.6))], 1.1)
    else:
        limbs(drawing, look, [((-4.0, 4.6), (-5.0, 8.6)), ((4.0, 4.6), (5.0, 8.6))], 1.1)
    trunk = drawing.profile(((-3.8, 2.9), (0.0, 2.7), (3.2, 3.7), (5.4, 4.3), (6.6, 2.4)))
    drawing.lit(trunk, skin, skin, shade)
    drawing.fill(drawing.profile(((-4.4, 3.4), (-3.0, 3.6), (-1.4, 3.2))), look["hips"])
    if look["top"]:
        shirt = not look.get("long")
        drawing.fill(drawing.profile(((-1.6, 4.4), (6.0, 4.6)) if shirt else ((3.2, 4.4), (5.0, 4.6))) & trunk, look["top"])
    person_head(drawing, look, 0.0, 9.2, front_up)
    drawing.outline()
    drawing.shadow(1, 2)
    return drawing


def sitting(forward, look, book, step):
    """Who sits on a towel toward the sea: the arms behind, or a book on the knees."""
    drawing = Drawing(forward)
    limbs(drawing, look, [((-1.9, 0.0), (-2.4, 9.6)), ((1.9, 0.0), (2.4, 9.6 - 1.4 * step))], 1.5)
    drawing.fill(oval(drawing, 0, 0.8, 3.8, 2.6), look["hips"])
    if book:
        limbs(drawing, look, [((side * 4.6, -1.0), (side * 3.0, 4.6)) for side in (-1, 1)], 1.1)
    else:
        limbs(drawing, look, [((side * 4.6, -2.0), (side * 6.6, -6.0)) for side in (-1, 1)], 1.1)
    spin = Drawing(forward)
    person_torso(spin, look)
    ahead = forward[1] / math.hypot(*forward)
    drawing.cells |= {(x, y + math.floor(1.6 * ahead + 0.5)): letter for (x, y), letter in spin.cells.items()}
    turn = 0.0 if book else (0.0, 1.2)[step]
    person_head(drawing, look, turn, -1.0)
    drawing.outline()
    if book:
        pages = drawing.shape([(-3.4, 4.2), (3.4, 4.2), (3.4, 8.2), (-3.4, 8.2)])
        drawing.fill(SHAPES.grown(pages), INK)
        drawing.fill(pages, "w")
        drawing.fill(drawing.line([(0.0, 4.4), (0.0, 8.0)], 0.5) & pages, "v")
        if step:
            drawing.fill(drawing.line([(0.8, 5.0), (3.0, 7.6)], 0.6) & pages, "W")
    drawing.shadow(2, 2)
    return drawing


def digging(forward, look, step):
    """A child on its knees that fills a bucket of sand."""
    drawing = Drawing(forward)
    limbs(drawing, look, [((side * 2.6, -1.0), (side * 3.4, -5.6)) for side in (-1, 1)], 1.6)
    reach = (5.0, 8.2, 6.6)[step]
    limbs(drawing, look, [((-4.0, 1.0), (-3.0, 7.0)), ((4.6, 1.0), (4.0, reach))])
    person_torso(drawing, look)
    person_head(drawing, look, 0.0, 1.4)
    drawing.outline()
    drawing.fill(drawing.line([(4.0 * 0.74, reach * 0.74), (4.0 * 0.74 + 0.8, reach * 0.74 + 3.0)], 0.7), "y")
    if step == 2:
        for x, y in ((6.0, 9.0), (3.0, 11.0), (7.6, 11.0)):
            drawing.fill(drawing.line([(x, y), (x + 0.1, y)], 0.6), "B")
    drawing.shadow(2, 2)
    return drawing


def towel(forward, paint, other):
    """A towel laid on the sand, its stripes across it."""
    drawing = Drawing(forward)
    cloth = drawing.shape([(-7.2, -14.0), (7.2, -14.0), (7.2, 14.0), (-7.2, 14.0)])
    drawing.fill(cloth, paint)
    for y in (-10.6, -4.2, 4.2, 10.6):
        drawing.fill(drawing.shape([(-7.2, y - 1.5), (7.2, y - 1.5), (7.2, y + 1.5), (-7.2, y + 1.5)]) & cloth, other)
    drawing.outline()
    drawing.shadow(1, 1)
    return drawing


def parasol(paint, other):
    """A parasol from above, its eight sides painted in turn, the light on those of the left."""
    drawing = Drawing()
    corners = [(13.4 * math.cos(math.tau * (step + 0.5) / 8), 13.4 * math.sin(math.tau * (step + 0.5) / 8))
               for step in range(8)]
    top = SHAPES.polygon([(x + 0.5, y + 0.5) for x, y in corners])
    dark = {"R": "r", "P": "p", "y": "Y", "C": "c", "w": "W"}
    for x, y in top:
        side = math.floor((math.atan2(y, x) / math.tau + 1.0 / 16) * 8) % 8
        letter = (paint, other)[side % 2]
        drawing.cells[x, y] = dark[letter] if x + y > 5 else letter
    drawing.outline()
    drawing.fill(SHAPES.disc(0.5, 0.5, 1.6), INK)
    drawing.fill({(0, 0)}, "w")
    drawing.shadow(4, 4)
    return drawing


def bag():
    """A beach bag, a corner of a towel out of it."""
    drawing = Drawing()
    drawing.lit(SHAPES.rounded(-6, -4, 12, 9, 2.5), "=", "=", "-")
    drawing.fill(box(-4, -2, 8, 4), "6")
    drawing.fill(box(-3, -2, 4, 3), "C")
    drawing.fill(box(-6, 3, 12, 1), "R")
    drawing.outline()
    drawing.shadow(2, 2)
    return drawing


def cooler():
    """An ice box, its handle over its lid."""
    drawing = Drawing()
    drawing.lit(box(-6, -4, 12, 9), "P", "P", "p")
    drawing.fill(box(-5, -3, 10, 5), "w")
    drawing.fill(box(-3, -1, 6, 1), "v")
    drawing.outline()
    drawing.shadow(2, 2)
    return drawing


def castle():
    """A castle of sand, its four towers and its flag, a bucket beside it."""
    drawing = Drawing()
    wall = box(-6, -6, 11, 11)
    drawing.lit(wall, "b", "o", "B")
    drawing.fill(box(-3, -3, 5, 5), "o")
    for x, y in ((-6, -6), (4, -6), (-6, 4), (4, 4)):
        tower = SHAPES.disc(x + 0.5, y + 0.5, 2.6)
        drawing.fill(SHAPES.grown(tower), "3")
        drawing.lit(tower, "1", "b", "o")
    drawing.fill({(-1, -1), (0, -1), (1, -1), (0, 0), (-1, 0)}, "R")
    pail = SHAPES.disc(11.5, 3.5, 3.0)
    drawing.fill(SHAPES.grown(pail), INK)
    drawing.fill(pail, "R")
    drawing.fill(SHAPES.disc(11.5, 3.5, 1.8), "r")
    drawing.shadow(2, 2)
    return drawing


def ball():
    """A beach ball."""
    drawing = Drawing()
    whole = SHAPES.disc(0.0, 0.0, 4.4)
    for x, y in whole:
        side = math.floor((math.atan2(y + 1.5, x + 1.5) / math.tau + 1.0) * 6) % 3
        drawing.cells[x, y] = "wRP"[side]
    drawing.outline()
    drawing.shadow(2, 3)
    return drawing


def case():
    """The open bag of the photographer: its lenses in their foam."""
    drawing = Drawing()
    drawing.lit(SHAPES.rounded(-8, -6, 16, 12, 2.5), "F", "E", "z")
    drawing.fill(box(-6, -4, 12, 8), "4")
    for x, y, letter in ((-3.5, -1.5, "w"), (-3.5, 2.0, INK), (2.5, 0.5, "w")):
        lens = SHAPES.disc(x, y, 2.4 if x > 0 else 1.6)
        drawing.fill(lens, letter)
        drawing.fill(SHAPES.disc(x, y, 1.1), "P")
    drawing.outline()
    drawing.shadow(2, 2)
    return drawing


# How many ways the camera looks at, from its left to its right, the degrees between two of them, then its frames.
CAMERA_WAYS, CAMERA_STEP, CAMERA_FRAMES = 9, 11.0, ("aim", "shot", "back", "rest")


def photographer(look, turn, frame):
    """A photographer behind a camera on its tripod, its long white lens toward the sea: it aims, the glint of a picture,
    the camera that jumps back, then a look over it."""
    angle = math.radians(CAMERA_STEP * (CAMERA_WAYS // 2 - turn))
    drawing = Drawing((-math.sin(angle), math.cos(angle)))
    jump = -1.2 if frame == "back" else 0.0
    # the legs of the tripod stay where they are
    legs = Drawing()
    for x, y in ((-9.0, 6.0), (9.0, 6.0), (0.0, -8.5)):
        drawing.fill(legs.line([(0.0, 0.0), (x, y)], 0.9), INK)
        drawing.fill(legs.line([(x * 0.86, y * 0.86), (x, y)], 1.1), INK)
    body = {**look, "hat": None if frame == "rest" else look["hat"]}
    behind = Drawing(drawing.forward)
    limbs(behind, body, [((-2.4, 0.0), (-3.4, -2.6)), ((2.4, 0.0), (3.0, -3.4))], 1.6)
    person_torso(behind, body)
    ahead, up = drawing.forward
    moved = lambda x, y, by: (x + math.floor(ahead * by + 0.5), y - math.floor(up * by + 0.5))
    drawing.fill(SHAPES.grown({moved(x, y, -9.0) for x, y in behind.cells}), INK)
    drawing.cells |= {moved(x, y, -9.0): letter for (x, y), letter in behind.cells.items()}
    hands = [((side * 5.2, -8.6), (side * 2.4, -1.4 + jump)) for side in (-1, 1)]
    if frame == "rest":
        hands[0] = ((-5.2, -8.6), (-6.6, -3.6))
    for line in hands:
        arm = drawing.line(line, 1.2)
        drawing.fill(SHAPES.grown(arm) - set(drawing.cells), INK)
        drawing.fill(arm, look["skin"][0])
    camera = drawing.shape([(-3.0, -3.4 + jump), (3.0, -3.4 + jump), (3.0, 1.4 + jump), (-3.0, 1.4 + jump)])
    barrel = drawing.shape([(-1.8, 1.4 + jump), (1.8, 1.4 + jump), (2.0, 9.0 + jump), (2.9, 9.4 + jump), (2.9, 15.0 + jump),
                            (-2.9, 15.0 + jump), (-2.9, 9.4 + jump), (-2.0, 9.0 + jump)])
    drawing.fill(SHAPES.grown(camera | barrel), INK)
    drawing.lit(barrel, "w", "w", "v")
    drawing.fill(drawing.line([(-2.9, 10.0 + jump), (2.9, 10.0 + jump)], 0.6) & barrel, "R")
    drawing.fill(camera, "E")
    drawing.fill(drawing.line([(-1.6, 0.0 + jump), (1.6, 0.0 + jump)], 0.7) & camera, "F")
    head = Drawing(drawing.forward)
    person_head(head, body if frame != "rest" else look, 0.0, 0.0)
    near = -10.6 if frame == "rest" else -7.0 + jump
    drawing.fill(SHAPES.grown({moved(x, y, near) for x, y in head.cells}) - {*camera}, INK)
    drawing.cells |= {moved(x, y, near): letter for (x, y), letter in head.cells.items()}
    drawing.shadow(3, 3)
    if frame == "shot":
        for x, y in ((0.0, 0.0), (-3.0, 0.0), (3.0, 0.0), (0.0, 3.4), (-1.6, 1.8), (1.6, 1.8), (0.0, -1.4)):
            drawing.fill(drawing.line([(0.0, 18.0), (x, 18.0 + y + 0.1)], 0.6), "@")
        drawing.fill(drawing.line([(-1.2, 18.0), (1.2, 18.0)], 1.2), "@")
        drawing.fill(drawing.line([(0.0, 22.2), (0.0, 22.6)], 0.6), "y")
    return drawing


WALK, WADE = {"seconds": 0.14, "loop": "loop"}, {"seconds": 0.7, "loop": "loop"}
STROKE = {"seconds": (0.35, 0.2, 0.3, 0.45), "loop": "loop"}
CALM = {"seconds": (1.9, 1.3), "loop": "loop"}


def people_sheets():
    """Who is on the beach without surfing, and what they bring; then the photographers at work."""
    sheet = Sheet(PERSON_CELL, PERSON_CELL, 32)
    for name, look in LOOKS.items():
        for way, forward in ASSETS.DIRECTIONS.items():
            sheet.add(f"{name}-walk_{way}", [walking(forward, look, step) for step in range(4)], WALK)
            if name in ADULTS + CHILDREN:
                sheet.add(f"{name}-wade_{way}", [wading(forward, look, step) for step in range(2)], WADE)
                sheet.add(f"{name}-swim_{way}", [swimming(forward, look, step) for step in range(4)], STROKE)
    for name in ADULTS:
        for way, forward in TOWEL_WAYS.items():
            for pose, drawings in (("back", [lying(forward, LOOKS[name], True, step) for step in range(2)]),
                                   ("front", [lying(forward, LOOKS[name], False, step) for step in range(2)]),
                                   ("sit", [sitting(forward, LOOKS[name], False, step) for step in range(2)]),
                                   ("read", [sitting(forward, LOOKS[name], True, step) for step in range(2)])):
                sheet.add(f"{name}-{pose}_{way}", drawings, CALM)
    for name in CHILDREN:
        sheet.add(f"{name}-dig", [digging((-0.5, 1.0), LOOKS[name], step) for step in range(3)],
                  {"seconds": 0.3, "loop": "loop"})
    still = {"seconds": 1.0, "loop": "once"}
    for index, paints in enumerate(TOWELS):
        for way, forward in TOWEL_WAYS.items():
            sheet.add(f"towel-{index + 1}_{way}", [towel(forward, *paints)], still)
    for index, paints in enumerate(PARASOLS):
        sheet.add(f"parasol-{index + 1}", [parasol(*paints)], still)
    for drawing in (bag, cooler, castle, ball, case):
        sheet.add(drawing.__name__, [drawing()], still)
    camera = Sheet(CAMERA_CELL, CAMERA_CELL, 2 * CAMERA_WAYS)
    for index in range(2):
        for turn in range(CAMERA_WAYS):
            for frame in CAMERA_FRAMES:
                camera.add(f"{frame}-{index + 1}_{turn}", [photographer(LOOKS[f"photographer-{index + 1}"], turn, frame)], still)
    return {"people": sheet, "photographer": camera}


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
    } | air_sheets() | coast_sheets() | people_sheets()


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
    """Every animation, 4 times as large: two directions of the birds, one of the people, the others at the bottom."""
    drawn = sheets()
    rows = [("gulls", name, SAND) for name in GULL_POSES] + [("birds", name, SEA) for name in BIRD_POSES]
    strips = [(sheet, f"{name}_{way}", color) for sheet, name, color in rows for way in ("right", "up_left")]
    strips += [("dolphin", f"{name}_{way}", SEA) for name in DOLPHIN_POSES for way in DOLPHIN_WAYS]
    strips += [("wood", name, SAND) for name in drawn["wood"].animations]
    strips += [("weed", name, SAND) for name in WEEDS]
    strips += [("air-rain", name, SEA) for name in drawn["air-rain"].animations]
    strips += [(sheet, name, SAND) for sheet in drawn if sheet.startswith("coast-") for name in drawn[sheet].animations]
    strips += [("people", name, SAND) for name in drawn["people"].animations
               if "_" not in name or name.endswith(("_right", "_straight")) and "up" not in name and "down" not in name]
    strips += [("photographer", name, SAND) for name in drawn["photographer"].animations if name.endswith(("_0", "_4", "_8"))]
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
