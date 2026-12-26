#!/usr/bin/env python3
"""Generates the images of the menu, of the preparation screens and of the interface of the session of Swell Window,
and the data of their sheets.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-ui.py                     write the game resources
    python3 -I game/src/assets/generate-ui.py --check             check them: same bytes twice, pixels as committed
    python3 -I game/src/assets/generate-ui.py --preview <folder>  write review pictures and mock screens
    python3 -I game/src/assets/generate-ui.py --output <folder>   write the outputs elsewhere

Writes the images below, a sheet definition file beside each sheet and their provenance.json into
game/src/main/resources/com/b3dgs/swellwindow/ui/. Everything is drawn here from fixed seeds: no font file, no
third-party material, no generative model, so the images share the license of the repository. The colors of the beach
(PALETTES, SURFER_COLORS), the number generator (Rng, with seeds of this script) and the glyphs of the font are those of
generate-assets.py, loaded from its path; the few colors only the interface has are in EXTRA_COLORS.

One pixel of the interface is 2 pixels of the logical frame, 3 on a 1080p display: the frames are drawn at scale 2, the
scale of the theme and of the texts, and the pictures of the days, the tabs and the icons already have that
size, for they are drawn at scale 1. The boards, the pieces of gear and the edges of the larger icons are finer. No gradient,
no partly transparent pixel.

Frames, an image each, stretched by a NineSlice of the engine (left, top, right, bottom borders in FRAMES). The engine
stretches the edges and the center, so an edge is the same all along and the center is one color or empty; what is
worn or knotted is in the corners:
    panel.png            24 by 24, borders of 8   driftwood around sand, behind a screen
    panel-inset.png      12 by 12, borders of 4   a paler area in a panel; also for the tooltips
    panel-selected.png   12 by 12, borders of 4   the same area for what is selected: a slot, a board, a wetsuit
    title-bar.png        16 by 16, borders of 6   deep water and a line of foam, under a title
    button.png           12 by 12, borders of 4   a button, WidgetState.NORMAL
    button-focused.png   12 by 12, borders of 4   the same, FOCUSED
    button-pressed.png   12 by 12, borders of 4   the same, PRESSED
    button-disabled.png  12 by 12, borders of 4   the same, DISABLED
    focus.png            16 by 16, borders of 6   the cursor, around any widget; the center is empty
    owned.png            16 by 16, borders of 6   a rope around a piece of gear owned; the center is empty

Sheets, each with a definition file of the engine (lionengine.sheet) of the same name, whose animations of one frame
name the cells. The cells are numbered by rows:
    icons-16.png, icons-32.png   8 columns by 10 rows of 16 or 32 pixels, the names in ICON_ROWS. A new icon
                   goes after the last one, so that the others keep their numbers; the cells left in the last row are
                   empty and have no name. The sign of a gear refused is warning, that of a forecast less sure is
                   forecast-uncertain. Those of the session: energy, dive under a wave, bail for a board thrown
                   away, paddle for the sprint, leave to end it. The last three are over columns of the calendar:
                   swell-direction, session (possible or not), rating. Those of the log: log, record for the best
                   session of something, waves for those caught, ride-length, ride-time, water-time, wave-average,
                   manoeuvre, wave-largest. That of the quick session: sky, a sun behind a cloud. Those of
                   the options: sound, language, timing for the aid of the timed actions. Those of the session too: pause,
                   breath, bubbles of air, clock, a watch for the hour of the day, stopwatch for the time spent in it, wind
                   and wave for their size of the moment, compass
    days.png       4 columns by 5 rows of 92 by 140 pixels, a day of the calendar: the columns free, leave, work and
                   blocked; the rows plain, today, selected, today and selected, past. The game writes over it: the
                   weekday in the band (rows 0 to 27), the date on its left (rows 32 to 71), the surf under the line
                   (from row 76). The mark of the availability is drawn, at (55, 36): a date of two digits at 3 times the
                   size of the font, from column 6, ends 7 pixels before it
    tabs.png       4 columns by 2 rows of 304 by 48 pixels: character, calendar, equipment, log; plain, then selected.
                   The icon is drawn, the text goes from column 52, 15 characters at twice the size of the font. The
                   game draws a tab narrower, without the middle of its plank: up to 12 pixels from its right end are
                   an edge
    boards.png     24 columns by 9 rows of 48 by 144 pixels, the boards from above, the nose at the top, all at one
                   scale: 5 pixels for 4 inches. A cell for each shape, material and color, in this order: the four
                   materials of a shape, six colors each; the soft board has one material, the end of its row is that of
                   the next shape and the end of the sheet is empty. Their names are board-<shape>-<material>-<color>
    gear.png       24 columns by 15 rows of 64 by 76 pixels, a small picture of each piece of gear, for a box of the
                   inventory: the boards at half the scale, the sets of fins (fins-<setup>-<material>-<color>), the
                   leashes (leash-<quality>-<color>), the wetsuits, the thickness on the chest, their legs shorter
                   (suit-<thickness>-<color>), the waxes (wax-<water>) and the covers (cover-<kind>). Those of the other
                   pieces than the boards are drawn at scale 2 where there is room
    clock.png      5 columns of 160 by 160 pixels, the clock of the day that passes, drawn at scale 2: its face, the
                   sea in its lower part, its hour hand, a board, and its minute hand, both at noon, then the sun and
                   the moon. The game turns the hands about the middle of their cells
    rings.png      15 columns by 15 rows of 72 by 72 pixels, the parts of a round gauge of the session, each at its place
                   in the cell: its ground, then in white, for the game to tint, arc-1 to arc-70 for the first steps of
                   its ring, clockwise from the lower left, notch-0 to notch-70 for a mark at a step, rate-1 to rate-5
                   for the marks of the presses inside of it, and cursor-0 to cursor-70, in its colors
    compass.png    4 columns of 136 by 136 pixels, the dial of the compass of the session, the ocean at the top, by the
                   side the wind comes from: glassy without any, offshore, cross-shore, onshore. The game writes the
                   four letters
    compass-marks.png  16 columns by 8 rows of 64 by 64 pixels, the marks of the compass: wind-0 to wind-63, its arrow,
                   then waves-0 to waves-63, three crests, by the direction they come from, in 64ths of a turn clockwise
                   from the ocean. Both point to where they go
"""
import argparse
import functools
import importlib.util
import json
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
SCRIPT = "game/src/assets/generate-ui.py"
FOLDER = "ui/"


def load_assets():
    """The generator of the images of the beach, loaded as a module: its palettes, its numbers and its glyphs."""
    spec = importlib.util.spec_from_file_location("generate_assets", ROOT / "game/src/assets/generate-assets.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


ASSETS = load_assets()

# -------------------------------------------------------------------------------------------------------- colors

DRY, WET = ASSETS.PALETTES["dry-sand"], ASSETS.PALETTES["wet-sand"]
SHALLOW, DEEP, FOAM = ASSETS.PALETTES["shallow-water"], ASSETS.PALETTES["deep-water"], ASSETS.PALETTES["foam"]
DUNE, SUIT = ASSETS.PALETTES["dune"], ASSETS.SURFER_COLORS
# What the beach has not: old wood, water in the shade, the warm sky, iron, the bands of the days.
EXTRA_COLORS = {
    "x": (88, 66, 54), "a": (24, 108, 118), "o": (240, 148, 66), "p": (250, 196, 150), "P": (112, 86, 132),
    "n": (108, 104, 108), "N": (160, 154, 148), "m": (212, 206, 192), "q": (78, 104, 60),
}
# The letters of the drawings.
COLORS = {
    "k": SUIT["d"], "w": FOAM[0], "W": FOAM[1], "v": FOAM[2],
    "t": SHALLOW[1], "T": SHALLOW[2], "u": SHALLOW[3], "b": DEEP[1], "B": DEEP[3], "c": DEEP[4], "D": DEEP[2],
    "s": DRY[0], "S": DRY[4], "d": DRY[3], "l": DUNE[0], "L": DRY[2],
    "e": WET[4], "E": WET[0], "f": WET[1], "F": WET[3], "g": DUNE[4], "G": DUNE[5], "j": DUNE[6],
    "r": SUIT["c"], "R": SUIT["C"], "y": SUIT["y"], "h": SUIT["h"], "H": SUIT["H"], "i": SUIT["s"],
    "M": SUIT["n"], "K": SUIT["N"],
} | EXTRA_COLORS
# The colors and the grounds of the gear, each in the light, plain and in the shade: the plain ones are those the game
# tints the surfer with (GearColor).
GEAR_TONES = {
    "white": ((250, 253, 252), (232, 234, 226), (190, 196, 196)),
    "yellow": ((255, 226, 124), (250, 200, 62), (214, 154, 40)),
    "red": ((250, 136, 112), SUIT["c"], SUIT["C"]),
    "blue": ((104, 160, 220), (58, 116, 190), (40, 80, 146)),
    "green": ((124, 196, 120), (72, 158, 92), (46, 114, 72)),
    "black": ((88, 92, 116), (58, 62, 84), (42, 42, 60)),
    "wood": ((226, 184, 126), (204, 156, 98), (168, 116, 68)),
    "carbon": ((78, 82, 94), (54, 56, 68), (40, 40, 50)),
}
COLORS |= {f"{name}-{level}": color for name, tones in GEAR_TONES.items() for level, color in enumerate(tones)}
# The colors of the gauges and of the compass of a session: the ground of a bar, the white the game tints, then the
# sides of the ring of the wind, lit and not. Those lit are the good, best and bad colors of the interface (HudStyle).
COLORS |= {"night": (15, 44, 80), "white": (255, 255, 255), "breeze": (143, 227, 211),
           "offshore": (123, 224, 138), "cross-shore": (255, 207, 77), "onshore": (242, 97, 88),
           "offshore-dim": (46, 104, 92), "cross-shore-dim": (112, 104, 74), "onshore-dim": (112, 66, 84)}
CLEAR = (0, 0, 0, 0)
INK = "k"


class Canvas:
    """A picture made of the letters of COLORS, None where it is transparent."""

    def __init__(self, width, height):
        self.width, self.height = width, height
        self.cells = {}

    def set(self, x, y, letter):
        """Colors a pixel, or clears it with None; nothing outside."""
        if 0 <= x < self.width and 0 <= y < self.height:
            if letter is None:
                self.cells.pop((x, y), None)
            else:
                self.cells[x, y] = letter

    def get(self, x, y):
        """The letter of a pixel, None if it is transparent or outside."""
        return self.cells.get((x, y))

    def box(self, left, top, width, height, letter):
        """Fills a rectangle."""
        for y in range(top, top + height):
            for x in range(left, left + width):
                self.set(x, y, letter)

    def stamp(self, rows, left, top):
        """Draws rows of letters, a dot for nothing."""
        for y, row in enumerate(rows):
            for x, letter in enumerate(row):
                if letter != ".":
                    self.set(left + x, top + y, letter)

    def paste(self, other, left, top):
        """Draws another canvas."""
        for (x, y), letter in other.cells.items():
            self.set(left + x, top + y, letter)

    def outline(self):
        """Colors with the ink the transparent pixels at the side of a colored one."""
        edge = {(x + dx, y + dy) for x, y in self.cells for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))}
        for x, y in edge - set(self.cells):
            self.set(x, y, INK)

    def smoothed(self):
        """Twice as large, the steps of the diagonals cut (the Scale2x rule)."""
        large = Canvas(2 * self.width, 2 * self.height)
        for y in range(self.height):
            for x in range(self.width):
                own = self.get(x, y)
                up, left, right, down = self.get(x, y - 1), self.get(x - 1, y), self.get(x + 1, y), self.get(x, y + 1)
                corners = [own] * 4
                if up != down and left != right:
                    corners = [left if left == up else own, right if up == right else own,
                               left if left == down else own, right if down == right else own]
                for index, letter in enumerate(corners):
                    large.set(2 * x + index % 2, 2 * y + index // 2, letter)
        return large

    def doubled(self):
        """Twice as large, as it is."""
        large = Canvas(2 * self.width, 2 * self.height)
        for (x, y), letter in self.cells.items():
            large.box(2 * x, 2 * y, 2, 2, letter)
        return large

    def image(self):
        """The picture."""
        picture = Image.new("RGBA", (self.width, self.height), CLEAR)
        for (x, y), letter in self.cells.items():
            picture.putpixel((x, y), COLORS[letter] + (255,))
        return picture


# -------------------------------------------------------------------------------------------------------- frames

# Each frame: its size, its borders (left, top, right, bottom), in pixels of the image.
FRAMES = {
    "panel": (24, (8, 8, 8, 8)),
    "panel-inset": (12, (4, 4, 4, 4)),
    "panel-selected": (12, (4, 4, 4, 4)),
    "title-bar": (16, (6, 6, 6, 6)),
    "button": (12, (4, 4, 4, 4)),
    "button-focused": (12, (4, 4, 4, 4)),
    "button-pressed": (12, (4, 4, 4, 4)),
    "button-disabled": (12, (4, 4, 4, 4)),
    "focus": (16, (6, 6, 6, 6)),
    "owned": (16, (6, 6, 6, 6)),
}
# The scale the frames are drawn at, that of the theme.
FRAME_SCALE = 2


def rings(size, top, bottom, sides, center):
    """A frame from its rows at the top and at the bottom and its columns at the sides, from the outside, each one
    going around those after it."""
    canvas = Canvas(size, size)
    if center:
        canvas.box(0, 0, size, size, center)
    for depth in reversed(range(len(top))):
        length = size - 2 * depth
        for index in range(length):
            for x, y, letter in ((depth, depth + index, sides[depth]), (size - 1 - depth, depth + index, sides[depth])):
                canvas.set(x, y, letter)
        for index in range(length):
            canvas.set(depth + index, depth, top[depth])
            canvas.set(depth + index, size - 1 - depth, bottom[depth])
    return canvas


def cut(canvas, steps):
    """Rounds the corners: the pixels cleared in each row from the top, on the four corners."""
    last = canvas.width - 1
    for y, count in enumerate(steps):
        for x in range(count):
            for place in ((x, y), (last - x, y), (x, last - y), (last - x, last - y)):
                canvas.set(*place, None)


def panel():
    """Four planks of driftwood nailed over each other around the sand."""
    size, wide = 24, 6
    canvas = Canvas(size, size)
    canvas.box(0, 0, size, size, "l")
    canvas.box(wide, wide, size - 2 * wide, 1, "L")
    plank = "xFEEfx"
    for left in (0, size - wide):
        for x, letter in enumerate(plank):
            canvas.box(left + x, 1, 1, size - 2, letter)
    for top in (0, size - wide):
        for y, letter in enumerate(plank):
            canvas.box(0, top + y, size, 1, letter)
    for y in range(1, wide - 1):
        for top in (0, size - wide):
            canvas.set(0, top + y, "x")
            canvas.set(size - 1, top + y, "x")
    # the ends of the planks are worn, each its own way, and nailed
    for x, y in ((0, 0), (1, 0), (0, 1), (23, 0), (0, 23), (23, 23), (22, 23), (23, 22), (23, 18), (0, 5)):
        canvas.set(x, y, None)
    for x, y, letter in ((1, 1, "x"), (22, 22, "x"), (1, 0 + 4, "f"), (22, 1, "E"), (5, 2, "f"), (6, 2, "f"),
                         (17, 3, "f"), (18, 3, "f"), (4, 21, "f"), (5, 21, "f"), (18, 20, "F"), (17, 21, "f"),
                         (0, 4, "x"), (22, 18, "x"), (1, 20, "E")):
        canvas.set(x, y, letter)
    for x, y in ((2, 2), (20, 2), (2, 20), (20, 20)):
        canvas.box(x, y, 2, 2, "x")
        canvas.set(x, y, "N")
    return canvas


def frame(name):
    """The image of a frame."""
    if name == "panel":
        return panel()
    size = FRAMES[name][0]
    if name == "panel-inset":
        canvas = rings(size, "eLSS", "FSSS", "eSSS", "S")
        cut(canvas, (1,))
    elif name == "panel-selected":
        canvas = rings(size, "atTT", "auTT", "atTT", "T")
        cut(canvas, (1,))
    elif name == "title-bar":
        canvas = rings(size, "kBbbbb", "kTwtbb", "kbbbbb", "b")
        cut(canvas, (2, 1))
        for x, y in ((1, 1), (14, 1), (1, 14), (14, 14), (1, 13), (14, 13)):
            canvas.set(x, y, "k" if (x, y) != (1, 13) and (x, y) != (14, 13) else "T")
    elif name == "button":
        canvas = rings(size, "xSFF", "xeEF", "xFFF", "F")
        cut(canvas, (1,))
    elif name == "button-focused":
        canvas = rings(size, "kwwT", "kwwT", "kwwT", "T")
        cut(canvas, (1,))
        for x in (1, size - 2):
            for y in (1, size - 2):
                canvas.set(x, y, "k")
    elif name == "button-pressed":
        canvas = rings(size, "kkaa", "ktaa", "kaaa", "a")
        cut(canvas, (1,))
    elif name == "button-disabled":
        canvas = rings(size, "dLLL", "dLLL", "dLLL", "L")
        cut(canvas, (1,))
    elif name == "focus":
        canvas = rings(size, "kwtk", "kwtk", "kwtk", None)
        # a bracket of foam on each corner
        for left in (0, size - 6):
            for top in (0, size - 6):
                canvas.box(left, top, 6, 6, "k")
                canvas.box(left + 1, top + 1, 4, 4, "y")
                inner_left, inner_top = left + (3 if left == 0 else 0), top + (3 if top == 0 else 0)
                canvas.box(inner_left, inner_top, 3, 3, "k")
                canvas.box(left + (4 if left == 0 else 0), top + (4 if top == 0 else 0), 2, 2, None)
        cut(canvas, (1,))
    else:
        canvas = rings(size, "xSd", "xde", "xSd", None)
        for x, y in ((0, 0), (11, 0), (0, 11), (11, 11)):
            canvas.stamp((".xxx.", "xSdSx", "xdSdx", "xSdex", ".xxx."), x, y)
    return canvas


# --------------------------------------------------------------------------------------------------------- icons

ICON_ROWS = (
    ("swell-height", "swell-period", "air-temperature", "water-temperature", "tide-high", "tide-low", "tide-rising",
     "tide-falling"),
    ("arrow-north", "arrow-north-east", "arrow-east", "arrow-south-east", "arrow-south", "arrow-south-west",
     "arrow-west", "arrow-north-west"),
    ("wind-glassy", "wind-light", "wind-moderate", "wind-strong", "wind-offshore", "wind-cross-shore", "wind-onshore",
     "tide-coefficient"),
    ("slot-dawn", "slot-morning", "slot-afternoon", "slot-evening", "rating-full", "rating-empty",
     "forecast-uncertain", "chosen"),
    ("level", "endurance", "form", "money", "leave-days", "height", "weight", "previous"),
    ("character", "calendar", "equipment", "day-free", "day-leave", "day-work", "day-blocked", "next"),
    ("warning", "tide-level", "energy", "dive", "bail", "paddle", "leave", "swell-direction"),
    ("session", "rating", "log", "record", "waves", "ride-length", "ride-time", "water-time"),
    ("wave-average", "manoeuvre", "wave-largest", "sky", "sound", "language", "pause", "timing"),
    ("breath", "clock", "stopwatch", "wind", "wave", "compass"),
)
ICONS = tuple(name for row in ICON_ROWS for name in row)
ICON_COLUMNS, ICON_SIZES = 8, (16, 32)
# The drawings, 14 by 14 pixels, in the letters of COLORS. The outline is added around them.
DRAWINGS = {
    "swell-height": """
....wwww......
..wwwwwww..r..
.wwBBBwww.rrr.
.wBBwwwww..r..
wBB..www...r..
wBB...w....r..
wBB........r..
BBB........r..
BBBB.......r..
BBBBB......r..
BBBBBBB...rrr.
BBBBBBBBB..r..
BcccBBBBBB....
ccccccccBBBBBB
""",
    "swell-period": """
.....wwww.....
...wwwwwwww...
..wwwwkwwwww..
..wwwwkwwwww..
.wwwwwkwwwwww.
.wwwwwkkkwwww.
.wwwwwwwwwwww.
..wwwwwwwwww..
..wwwwwwwwww..
...wwwwwwww...
.uu..wwww..uu.
uTTu......uTTu
TTTTuu..uuTTTT
tttttttttttttt
""",
    "air-temperature": """
..ww.....o....
.wwww.........
.wrrw...yyy...
.wrrw.o.yyy.o.
.wrrw...yyy...
.wrrw.........
.wrrw....o....
.wrrw.........
.wrrw.........
wwrrww........
wrrrrw........
wrirrw........
wwrrww........
.wwww.........
""",
    "water-temperature": """
..ww..........
.wwww.........
.wwww....T....
.wwww....T....
.wccw...uTT...
.wccw..uTTTT..
.wccw..uwTTt..
.wccw..TuTTt..
.wccw...TTt...
wwccww........
wccccw........
wcuccw..uu..uu
wwccwwuuTTuuTT
.wwww.TTTTTTTT
""",
    "tide-high": """
...rr.........
...ww.........
...rr.........
.uuwwuu..uuu..
uTTTTTTuuTTTuu
TTTTTTTTTTTTTT
TTTuuTTTTTuuTT
tttttttttttttt
tttttttttttttt
ttTTtttttTTttt
BBBBBBBBBBBBBB
BBBBBBBBBBBBBB
BBcccBBBBccBBB
BBBBBBBBBBBBBB
""",
    "tide-low": """
...rr.........
...ww.........
...rr.........
...ww.........
...rr.........
...ww.........
...rr.........
...ww.........
...rr.....uuu.
sssssss.uuTTTu
ssssssssTTTTTT
LsssLssssstttt
sssssssLssssst
sssLssssssssss
""",
    "tide-rising": """
.........r....
...ww...rrr...
...rr..rrrrr..
...ww.rrrrrrr.
...rr...rrr...
.uuwwuu.rrr.uu
uTTTTTTurrruTT
TTTTTTTTrrrTTT
TTTuuTTTTTTTTT
TTTTTTTTTTuuTT
tttttttttttttt
ttTTtttttTTttt
tttttttttttttt
BBBBBBBBBBBBBB
""",
    "tide-falling": """
........www...
...ww...www...
...rr...www...
...ww.wwwwwww.
...rr..wwwww..
...ww...www...
...rr....w....
...ww.........
...rr.........
.sswwss...uuu.
ssssssssuuTTTu
ssLssssTTTTTTT
ssssssLssttttt
ssssLsssssssst
""",
    "wind-glassy": """
NN............
wwrrrr........
nNrrrrr.......
nNrrrrr.......
nNwwwww.......
nNwwwww.......
nNwwwww.......
nN.rrrr.......
nN.rrrr.......
nN.wwww.......
nN.wwww.......
nN..ww........
nN............
nN............
""",
    "wind-light": """
NN............
wwrr..........
nNrrr.........
nNrrrww.......
nN.rwww.......
nN..wwwrr.....
nN...wrrr.....
nN....rrrw....
nN.....rww....
nN......w.....
nN............
nN............
nN............
nN............
""",
    "wind-moderate": """
NN............
wwrr..........
nNrrrww.......
nNrrrwwwrr....
nNrrrwwwrrrw..
nN..rwwwrrrwww
nN.....wrrrwww
nN........rww.
nN............
nN............
nN............
nN............
nN............
nN............
""",
    "wind-strong": """
NN............
wwrrrwwwrrrwww
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nNrrrwwwrrrww.
nNrrrwww......
nN............
nN..vvvvvvv...
nN.........v..
nN.......vv...
nN............
nN.vvvvvvvv...
nN............
nN............
""",
    "wind-offshore": """
BBBBBBwwBBBBBB
BBBBBwwwwBBBBB
BBBBwwwwwwBBBB
BcBwwwwwwwwBcB
BBwwwwwwwwwwBB
TTTTTwwwwTTTTT
TTTTTwwwwTTTTT
uuuuuwwwwuuuuu
sssssswwssssss
ssssswwwwsssss
ssssswwwwsssss
ssLsswwwwssLss
ssssssssssssss
ssssssssssssss
""",
    "wind-cross-shore": """
BBBBBBBBBBBBBB
BBcBBBBByBBBBB
BBBBBBBByyBBcB
BBBBBBBByyyBBB
yyyyyyyyyyyyBB
yyyyyyyyyyyyyB
yyyyyyyyyyyyTT
TTTTTTTTyyyTTT
uuuuuuuuyyuuuu
ssssssssysssss
ssssssssssssss
ssLssssssssLss
ssssssssssssss
ssssssssssssss
""",
    "wind-onshore": """
BBBBBrrrrBBBBB
BBBBBrrrrBBBBB
BcBBBrrrrBBcBB
BBBBBrrrrBBBBB
TTTTTrrrrTTTTT
TTTTTrrrrTTTTT
uuuuurrrruuuuu
ssrrrrrrrrrrss
sssrrrrrrrrsss
ssssrrrrrrssss
sssssrrrrsssss
ssLsssrrsssLss
ssssssssssssss
ssssssssssssss
""",
    "tide-coefficient": """
.....yyyy.....
...yyyyy......
..yyyyy.......
..yyyy........
.yyyyy........
.yyyyy.......y
.yyyyyy.....yy
..yyyyyyyyyyy.
...yyyyyyyyy..
.....yyyyy....
..............
.uu..uuu..uuu.
uTTuuTTTuuTTTu
tttttttttttttt
""",
    "slot-dawn": """
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
pppppppppppppp
pppppppppppppp
ppppyyyypppppp
oooyyyyyyooooo
ooyyyyyyyyoooo
ooyyyyyyyyoooo
BBBBBBBBBBBBBB
BByyyyyyyyBBBB
BBBBBBBBBBBBBB
BBByyyyyyBBBBB
BBBBBBBBBBBBBB
""",
    "slot-morning": """
vvvvvvvvvvvvvv
vvvvvvvvvvvvvv
vvyyyyvvvvvvvv
vyyyyyyvvvvvvv
vyyyyyyvvwwwvv
vyyyyyyvwwwwwv
vyyyyyyvvvvvvv
vvyyyyvvvvvvvv
vvvvvvvvvvvvvv
tttttttttttttt
ttuuuutttttttt
tttttttttttttt
tttuuttttttttt
tttttttttttttt
""",
    "slot-afternoon": """
TTTTTTTTyTTTTT
TTTTTyTTTTTyTT
TTTTTTTyyyTTTT
TTTTTTyyyyyTTT
TTTTyTyyyyyTyT
TTTTTTyyyyyTTT
TTTTTTTyyyTTTT
TTTTTyTTTTTyTT
TTTTTTTTyTTTTT
bbbbbbbbbbbbbb
bbbbbbbuuuubbb
bbbbbbbbbbbbbb
bbbbbbbbuubbbb
bbbbbbbbbbbbbb
""",
    "slot-evening": """
DDDDDDDDDDDDDD
DwDDDDDDDDDDDD
DDDDDwDDDDDDwD
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
RRRRRRRRRRRRRR
RRRRRRRooooRRR
RRRRRRooooooRR
RRRRRooooooooR
DDDDDDDDDDDDDD
DDDDDooooooooD
DDDDDDDDDDDDDD
DDDDDDooooooDD
DDDDDDDDDDDDDD
""",
    "rating-full": """
..............
..............
.....yyyy.....
...yyyyyyyy...
...ywwyyyyy...
..yywyyyyyyy..
..yyyyyyyyyy..
..yyyyyyyyyy..
..yyyyyyyyyo..
...yyyyyyoo...
...yyyyyooo...
.....oooo.....
..............
..............
""",
    "rating-empty": """
..............
..............
.....eeee.....
...eeLLLLee...
...eLLLLLLe...
..eLLLLLLLLe..
..eLLLLLLLLe..
..eLLLLLLLLe..
..eLLLLLLLLe..
...eLLLLLLe...
...eeLLLLee...
.....eeee.....
..............
..............
""",
    "forecast-uncertain": """
..............
..............
.....wwwww....
...wwwkkkwww..
..wwwkwwwkwww.
.wwwwwwwwkwwww
wwwwwwwwwkwwww
wwwwwwwwkwwwww
wwwwwwwkwwwwww
wwwwwwwkwwwwwv
vwwwwwwwwwwwvv
vvwwwwwkwwwvvv
.vvvvvvvvvvvv.
..............
""",
    "chosen": """
.....tttt.....
...tttttttt...
..tttttttttt..
.ttttttttttwt.
.tttttttttwwt.
ttttttttttwwtt
ttwwttttwwwttt
ttwwwttwwwtttt
tttwwwwwwttttt
.tttwwwwttttt.
.ttttwwtttttt.
..tttttttttt..
...tttttttt...
.....tttt.....
""",
    "level": """
......hhh.....
......hii.....
......iii..i..
..i..rrr..ii..
..iirrrrrii...
....irrrii....
.....rrr......
.....MMM......
....MMMMM.....
....MM..MM....
....ii...i....
yyyyyyyyyyyyy.
.yyyyyyyyyyyyy
...uuuuuuuu...
""",
    "endurance": """
..rrr....rrr..
.rrrrr..rrrrr.
rrwrrrrrrrrrrr
rwrrrrrrrrrrrr
rrrrrrwrrrrrrr
rrrrrrwrrrrrrR
wwwwrwwwrwwwww
.rrrwwrwwrrrR.
.rrrwrrwwrrRR.
..rrrrrrwrRR..
...rrrrrrRR...
....rrrRRR....
.....rrRR.....
......RR......
""",
    "form": """
.....yyyy.....
...yyyyyyyy...
..yyyyyyyyyy..
.yyyyyyyyyyyy.
.yyykyyyykyyy.
yyyykyyyykyyyy
yyyykyyyykyyyy
yyyyyyyyyyyyyy
yyykyyyyyykyyy
.yykkkkkkkkyy.
.yyykwwwwkyyo.
..yyykkkkyoo..
...yyyyyooo...
.....oooo.....
""",
    "money": """
......yyyyyy..
....yyyyyyyyyy
....yyoooooyyy
....yyyyyyyyyy
....oyyyyyyyyo
....yooooooooy
.yyyyyyyyyyyyy
yyyyyyyyyoyyyo
yyoooooyyyoooy
yyyyyyyyyyyyyy
oyyyyyyyyoyyyo
yooooooooyoooy
yyyyyyyyyyyyyo
.oooooooo.ooo.
""",
    "leave-days": """
...nn....nn...
rrrnnrrrrnnrrr
rrrrrrrrrrrrrr
wwwwwwwwwwwwww
wwgggwwgggwwww
wgGGGgGGGGgwww
wGwwGGGGwwGwww
wwwGGwHGGwwwww
wwwGwwHwwGwwww
wwwwwHHwwwwwww
wwwwwHHwwwwwww
wwwyyyyyyywwww
wwyyyyyyyyywww
wwwwwwwwwwwwww
""",
    "height": """
...ii......yyy
..iiii.....yoo
..iiii.....yyy
...ii......yyy
.rrrrrr....yoo
rrrrrrrr...yyy
r.rrrr.r...yyy
i.rrrr.i...yoo
..MMMM.....yyy
..MMMM.....yyy
..MM.MM....yoo
..MM.MM....yyy
..MM.MM....yyy
..kk.kk....yoo
""",
    "weight": """
.....nnnn.....
....nn..nn....
....n....n....
....nn..nn....
...nnnnnnnn...
..nNNnnnnnnn..
..nNnnnnnnnn..
.nnNwnwnwwwnn.
.nNnwnwnwnnnn.
.nNnwwnnwnwnn.
nnNnwnwnwnwnnn
nnnnwnwnwwwnnn
nnnnnnnnnnnnnn
.nnnnnnnnnnnn.
""",
    "previous": """
..............
.........MM...
.......MMMM...
.....MMMMMM...
...MMMMMMMM...
.MMMMMMMMMM...
MMMMMMMMMMM...
MMMMMMMMMMM...
.MMMMMMMMMM...
...MMMMMMMM...
.....MMMMMM...
.......MMMM...
.........MM...
..............
""",
    "character": """
....hhhhhh....
...hhhhhhhh...
...hHhhhhhh...
...hiiiiiih...
...iikiikii...
...iiiiiiii...
...iiikkiii...
....iiiiii....
.....iiii.....
..rrriiiirrr..
.rrrrrrrrrrrr.
rrrrrwrrwrrrrr
rrrrrrrrrrrrrR
rrrrrrrrrrrrRR
""",
    "calendar": """
...nn....nn...
rrrnnrrrrnnrrr
rrrrrrrrrrrrrr
wwwwwwwwwwwwww
wMMwMMwMMwMMww
wMMwMMwMMwMMww
wwwwwwwwwwwwww
wMMwttttwMMwww
wMMwttttwMMwww
wwwwttttwwwwww
wMMwttttwMMwww
wMMwwwwwwMMwww
wwwwwwwwwwwwvv
vvvvvvvvvvvvvv
""",
    "equipment": """
...S..........
..rSR....KKK..
..rSR...KKtKK.
.rrSrR..KKtKKK
.rrSrR.KKKtKKK
.rrSrR.KKKtKKK
.rrSrR.KKKtKKK
.rrSrR.KKKtKtt
.rrSrR...KKK..
.rrSrR...KKKK.
.rrSrR...KkKK.
..rSR....KkKK.
..rSR....KkKK.
..rSR....tktt.
""",
    "day-free": """
.....S........
....rSR.......
....rSR.......
...rrSrR......
...rrSrR......
...rrSrR..uuu.
...rrSrR.uTTTu
...rrSrRTTTTTT
...rrSrRTTTTTT
...rrSrRtttttt
...rrSrRtttttt
sssrrSrRssssss
ssssrSRsssssss
ssssssssssssss
""",
    "day-leave": """
...ggg...ggg..
..gGGGg.gGGGg.
.gGgggGgGgggGg
.g...gGGGg...g
....gGGHgGg...
...gGg.H.gGg..
...gG..HH.Gg..
...g...HH..g..
.......HH.....
.......HH.....
......HH......
...ssssssss...
.ssssssssssss.
uuuuuuuuuuuuuu
""",
    "day-work": """
.....hhhh.....
....hh..hh....
....h....h....
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
hHHHHHyyHHHHHh
hhhhhhyyhhhhhh
HHHHHHyyHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHh
hhhhhhhhhhhhhh
""",
    "day-blocked": """
.....rrrr.....
...rrrrrrrr...
..rrrrrrrrrr..
.rrrrrrrrrrrr.
.rrrrrrrrrrrr.
rwwwwwwwwwwwwr
rwwwwwwwwwwwwr
rwwwwwwwwwwwwr
rwwwwwwwwwwwwR
.rrrrrrrrrrrR.
.rrrrrrrrrrRR.
..rrrrrrrrRR..
...rrrrRRRR...
.....RRRR.....
""",
    "warning": """
......yy......
......yy......
.....yyyy.....
.....yyyy.....
....yykkyy....
....yykkyo....
...yyykkyyo...
...yyykkyyo...
..yyyykkyyyo..
..yyyykkyyyo..
.yyyyyyyyyyyo.
.yyyyykkyyyyo.
yyyyyykkyyyyoo
oooooooooooooo
""",
    "tide-level": """
....wwwwww....
....wwwkkk....
....wwwwww....
....wwwwkk....
....wwwwww....
....wwwkkk....
....wwwwww....
uuu.rrrrrr.uuu
TTTurrrrrruTTT
TTTTvvvvvvTTTT
TuuTvvvaaaTuuT
ttttvvvvvvtttt
ttttvvvvaatttt
BBBBBBBBBBBBBB
""",
    "energy": """
.......yyyyy..
......yyyyy...
.....yyyyy....
....yyyyy.....
...yyyyy......
..yyyyyyyyyy..
..yyyyyyyyyo..
......yyyyo...
.....yyyyo....
....yyyyo.....
....yyyo......
...yyyo.......
...yyo........
...yo.........
""",
    "dive": """
....wwwwww....
..wwwwwwwwww..
.wwwvwwwwvwww.
wwwwwwwwwwwwww
wvvwwvwwvwwvvw
TTTTTyyyyTTTTT
TTTTTyyyyTTTTT
TTTTTyyyyTTTTT
tttyyyyyyyyttt
ttttyyyyyytttt
bbbbbyyyybbbbb
bbbbbbyybbbbbb
bbbbbbbbbbbbbb
bbbbbbbbbbbbbb
""",
    "bail": """
.y.......rrrr.
..y....rrrrwr.
......rrrrwrr.
.....rrrrwrrr.
yy..rrrrwrrR..
...rrrrwrrrR..
..rrrrwrrrR...
..rrrwrrrR....
.rrrwrrrR..yy.
.rrwrrrR......
.rwrrrR....y..
.rrrrR......y.
.rrR..........
..............
""",
    "paddle": """
......ww......
.....wwww.....
....wwwwww....
...wwwwwwww...
..wwww..wwww..
.wwww....wwww.
.www..uu..www.
.....uuuu.....
....uuuuuu....
...uuuuuuuu...
..uuuu..uuuu..
.uuuu....uuuu.
.uuu......uuu.
..............
""",
    "leave": """
HHHHHHHHH.....
HbbbbbbbH.....
HbbbbbbbH.....
HbbbbbbbHy....
HbbbbbbbHyy...
Hbbyyyyyyyyy..
Hbbyyyyyyyyyy.
Hbbyyyyyyyyyyy
Hbbyyyyyyyyyo.
Hbboooooooyo..
HbbbbbbbHyo...
HbbbbbbbHo....
HbbbbbbbH.....
HHHHHHHHH.....
""",
    "swell-direction": """
...www....www.
.wwwwww.wwwwww
wwTTTwwwwTTTww
TTTTTTTTTTTTTT
tttttttttttttt
bbbbbbbbbbbbbb
.....rrrr.....
.....rrrr.....
.....rrrr.....
.rrrrrrrrrrrr.
..rrrrrrrrrr..
...rrrrrrRR...
....rrrrRR....
.....rRRR.....
""",
    "session": """
....nnnnnn....
...nnnnnnnn...
...nnrrrrnn...
...nnrrrrnn...
...nnrrRRnn...
...nnnnnnnn...
...nnyyyynn...
...nnyyyynn...
...nnyyoonn...
...nnnnnnnn...
...nnjjjjnn...
...nnjjjjnn...
...nnjjGGnn...
....nnnnnn....
""",
    "rating": """
......yy......
......yy......
.....yyyy.....
.....yyyy.....
yyyyyyyyyyyyyy
.yyyyyyyyyyyy.
..yyyyyyyyyy..
...yyyyyyyy...
...yyyyyyyy...
..yyyyyyyyyy..
..yyyyyyyyoo..
.yyyyo..oyyoo.
.yyo......yoo.
.o..........o.
""",
    "log": """
.HHHHHHHHHHH..
HbHwwwwwrrwwH.
HbHwttttrrwwH.
HbHwwwwwrrwwH.
HbHwtttttttwH.
HbHwwwwwwwwwH.
HbHwtttttttwH.
HbHwwwwwwwwwH.
HbHwttttttwwH.
HbHwwwwwwwwwH.
HbHwtttttttwH.
HbHwwwwwwwwwH.
HbHvvvvvvvvvH.
.HHHHHHHHHHH..
""",
    "record": """
..yyyyyyyyyy..
yyyyyyyyyyyyyy
yy.ywyyyyyo.yy
yy.ywyyyyyo.yy
yy.ywyyyyyo.yy
.yyywyyyyyoyy.
..yyyyyyyyoy..
....yyyyoo....
.....yyoo.....
......yo......
......yo......
....yyyyoo....
...nnnnnnnn...
...nnnnnnnn...
""",
    "waves": """
......pp......
......pp......
.....rrrr.....
...prrrrrrp...
..pp.rrrr.pp..
.....bbbb.....
....bb..bb....
.yyyyyyyyyyyy.
..oooooooooo..
wwww....wwww..
TwwwwwwwwTwwww
tTTTTTTTttTTTT
tttttttttttttt
bbbbbbbbbbbbbb
""",
    "ride-length": """
..............
...r......r...
..rr......rr..
.rrrrrrrrrrrr.
rrrrrrrrrrrrrr
.rrrrrrrrrrrr.
..rr......rr..
...r......r...
...www........
.wwwwwww...www
wwTTTTwwwwwwww
TTTTTTTTwwTTTT
tttttttttttttt
bbbbbbbbbbbbbb
""",
    "ride-time": """
.....rrrr.....
......rr...r..
....rrrrrr.rr.
...rwwwwwwrr..
..rwwwkkwwwr..
.rwwwwkkwwwwr.
.rwwwwkkwwwwr.
.rwwwwkkkkkwr.
.rwwwwkkkkkwr.
.rwwwwwwwwwwr.
..rwwwwwwwwr..
...rwwwwwwr...
....rrrrrr....
..............
""",
    "water-time": """
nnnnnnnnnnnnnn
.nnnnnnnnnnnn.
..wTTTTTTTTw..
..wTTTTTTTTw..
...wTTTTTTw...
....wTTTTw....
.....wTTw.....
.....wTTw.....
....wwTTww....
...wwwTTwww...
..wwwttttwww..
..wttttttttw..
.nnnnnnnnnnnn.
nnnnnnnnnnnnnn
""",
    "wave-average": """
......wwww....
....wwwwwwww..
...wwTTTwwwww.
..wwTTTT..www.
..wTTTTT...w..
.wwTTTTT......
rrrrrrrrrrrrrr
rrrrrrrrrrrrrr
wTTttttTT.....
TTttttttTTT...
TttttttttTTTTT
tttttttttttttt
bbbbbbbbbbbbbb
bbbbbbbbbbbbbb
""",
    "manoeuvre": """
...yyyyyyy....
..yyyyyyyyyy..
.yyyo...oyyyy.
.yyo......yyy.
yyyo......oyy.
yyo.....yyyyyy
yyo......yyyyo
yyo.......yyo.
yyyo.......o..
.yyo..........
.yyyo...wwww..
..yyywwwwTTwww
wwwwwwTTTTTTTT
TTTTTTtttttttt
""",
    "wave-largest": """
....wwwwww....
..wwwwwwwwww..
.wwwwTTTwwwww.
.wwTTTTT..www.
wwTTTTT....ww.
wTTTTT.....w..
wTTTTT........
TTTTT...y..y..
TTTTT...yyyy..
TTTTTT..yyyy..
tTTTTTT.oooo..
ttTTTTTTTTTTTT
tttttttttttttt
bbbbbbbbbbbbbb
""",
    "sky": """
.....y........
.y...y...y....
..y.....y.....
....yyy.......
...yyyyy.www..
yy.yyyywwwwwww
...yyywwwwwwww
..y.wwwwwwwwww
.y.wwwwwwwwwww
..wwwwwwwwwwww
..wwwwwwwwwwWW
..WwwwwwwwWWWv
...WWWWWWWWvv.
..............
""",
    "sound": """
.....y......t.
....yy...t...t
...yyy....t..t
.yyyyy.t...t.t
yyyyyy..t..t.t
yyyyyy..t..t.t
yyyyyy..t..t.t
yyyyyy..t..t.t
oyyyyy..t..t.t
.ooyyy.t...t.t
...oyy....t..t
....oy...t...t
.....o......t.
..............
""",
    "language": """
.wwwwwwwwwwww.
wwwwwwwwwwwwww
wwwwwwbbwwwwww
wwwwwbbbbwwwww
wwwwwbwwbwwwww
wwwwbbwwbbwwww
wwwwbbbbbbwwww
wwwbbwwwwbbwww
wwwbbwwwwbbwww
wwwwwwwwwwwwww
.WWWWWWWWWWWW.
...WWW........
...WW.........
...W..........
""",
    "pause": """
..............
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.yyyyy..yyyyy.
.ooooo..ooooo.
.ooooo..ooooo.
..............
""",
    "timing": """
.......ww.....
.......ww.....
.......ww.....
.......ww.....
bbbbbttwwttbbb
bbbbtttwwtttbb
bbbbtttwwtttbb
bbbbtttwwtttbb
bbbbtttwwtttbb
bbbbbttwwttbbb
.......ww.....
.......ww.....
.......ww.....
.......ww.....
""",
    "breath": """
..........ww..
.........wwtw.
..wwww...wtTw.
.wwwttw...ww..
wwwttttw......
wwttttTw......
wtttttTw......
wttttTTw......
.wtTTTw...ww..
..wwww...wwtw.
.........wtTw.
.....ww...ww..
....wttw......
.....ww.......
""",
    "clock": """
.....bbbb.....
.....bbbb.....
...ryyyyyyr...
..yywwkkwwyy..
..ywwwkkwwwy..
.yywwwkkwwwyy.
.ywwwwkkwwwwy.
.ywwwwkkkkkwy.
.yywwwwwwwwyy.
..ywwwwwwwwy..
..yywwwwwwyy..
...oyyyyyyo...
.....bbbb.....
.....bbbb.....
""",
    "stopwatch": """
.....rrrr.....
......TT...rr.
....wwwwww.Tr.
..wwvwwwwvww..
..wwwwwwwrww..
.wvwwwwwrrwvw.
.wwwwwwrrwwww.
.wwwwwrrwwwww.
.wwwwwwwwwwww.
.wvwwwwwwwwvw.
..wwwwwwwwww..
..wwvwwwwvww..
....wwwwww....
..............
""",
    "wind": """
.......yyyy...
......yy..yy..
..........yy..
yyyyyyyyyyy...
yyyyyyyyyy....
..............
yyyyyyyyyyyy..
yyyyyyyyyyyyy.
...........oy.
.oooooooo..oo.
.oooooooo.oo..
.......oo.....
...oo..oo.....
....oooo......
""",
    "wave": """
.....wwww.....
...wwwwwwww...
..wwwuuTwwww..
.wwuuTTT..www.
.wuuTTT....ww.
wuuTTT......w.
uuTTTt........
uTTTtt........
TTTttt.......u
TTtttt......uT
Tttttttt..uuTT
ttttttttttTTTT
tttttttttttttt
bbbbbbbbbbbbbb
""",
    "compass": """
.....wwww.....
...wwbbbbww...
..wbbbbbbbbw..
.wbbbbbbbyybw.
.wbbbbbyyyybw.
wbbbbbyyyybbbw
wbbbbyyyybbbbw
wbbbbwwwwbbbbw
wbbbwwwwbbbbbw
.wbwwwwbbbbbw.
.wbwwbbbbbbbw.
..wbbbbbbbbw..
...wwbbbbww...
.....wwww.....
""",
}
# The drawings of the small size alone, where the larger one is too fine for it.
SMALL_DRAWINGS = {
    "equipment": """
.S............
rSR....KttK...
rSR...KKttKK..
rSR...KKttKKK.
rSR..KKKttKKKK
rSR..KK.KKK.KK
rSR..KK.KKK.KK
rSR..tt.KKK.tt
rSR....KKKKK..
rSR....KK.KK..
rSR....KK.KK..
rSR....KK.KK..
rSR....KK.KK..
.S.....tt.tt..
""",
}
# The arrow to the north and the one to the north-east; the others are their quarter turns.
ARROWS = {
    "arrow-north": """
......ww......
.....wwww.....
....wwwwww....
...wwwwwwww...
..wwwwwwwwww..
.wwwwwwwwwwww.
.....wwww.....
.....wwww.....
.....wwww.....
.....wwww.....
.....wwww.....
.....wwww.....
.....vvvv.....
.....vvvv.....
""",
    "arrow-north-east": """
....wwwwwwwwww
.....wwwwwwwww
......wwwwwwww
.......wwwwwww
.......wwwwwww
......wwwwwwww
.....wwwww.www
....wwwww...ww
...wwwww.....w
..wwwww.......
.wwwww........
vvwww.........
.vvw..........
..v...........
""",
}
# The drawings that fill their square: their corners are rounded.
SCENES = ("tide-high", "wind-offshore", "wind-cross-shore", "wind-onshore", "slot-dawn", "slot-morning",
          "slot-afternoon", "slot-evening")


def quarter_turn(rows):
    """Rows of letters turned clockwise."""
    return ["".join(row[x] for row in reversed(rows)) for x in range(len(rows[0]))]


def drawing(name, size=32):
    """The 14 rows of an icon at a size."""
    if size == 16 and name in SMALL_DRAWINGS:
        return SMALL_DRAWINGS[name].split()
    if name in DRAWINGS:
        return DRAWINGS[name].split()
    if name == "next":
        return [row[::-1] for row in drawing("previous")]
    turns, start = divmod(ICON_ROWS[1].index(name), 2)
    rows = ARROWS[ICON_ROWS[1][start]].split()
    for _ in range(turns):
        rows = quarter_turn(rows)
    return rows


def icon(name, size):
    """An icon, its outline around it."""
    rows = drawing(name, size)
    canvas = Canvas(len(rows[0]), len(rows))
    canvas.stamp(rows, 0, 0)
    if name in SCENES:
        for x in (0, canvas.width - 1):
            for y in (0, canvas.height - 1):
                canvas.set(x, y, None)
    if size == 32:
        canvas = canvas.smoothed()
    border = size // 16
    whole = Canvas(size, size)
    whole.paste(canvas, border, border)
    for _ in range(border):
        whole.outline()
    return whole


def icons(size):
    """The sheet of the icons at a size."""
    sheet = Canvas(ICON_COLUMNS * size, len(ICON_ROWS) * size)
    for index, name in enumerate(ICONS):
        sheet.paste(icon(name, size), index % ICON_COLUMNS * size, index // ICON_COLUMNS * size)
    return sheet


# ---------------------------------------------------------------------------------------------------------- days

DAY_WIDTH, DAY_HEIGHT, DAY_BAND, DAY_LINE, DAY_MARK = 92, 140, 28, 74, (55, 36)
AVAILABILITIES = ("free", "leave", "work", "blocked")
DAY_STATES = ("plain", "today", "selected", "today-selected", "past")
# The band and the ground of a day by availability.
DAY_COLORS = {"free": ("q", "S"), "leave": ("b", "S"), "work": ("R", "S"), "blocked": ("n", "m")}
# The faded colors of a day past, from the darkest.
FADED = "eEFL"


def faded(canvas):
    """The same picture in the colors of wet sand, by lightness."""
    result = Canvas(canvas.width, canvas.height)
    for (x, y), letter in canvas.cells.items():
        lightness = sum(COLORS[letter]) // 3
        result.set(x, y, FADED[(lightness > 70) + (lightness > 130) + (lightness > 190)])
    return result


def day(availability, state):
    """A day of the calendar."""
    width, height, band = DAY_WIDTH // 2, DAY_HEIGHT // 2, DAY_BAND // 2
    top, ground = DAY_COLORS[availability]
    selected, today = state.endswith("selected"), state.startswith("today")
    canvas = Canvas(width, height)
    canvas.box(0, 0, width, height, "k")
    canvas.box(1, 1, width - 2, height - 2, "u" if selected else ground)
    canvas.box(1, 1, width - 2, band - 1, top)
    if availability == "blocked" and not selected:
        # hatched, nothing to choose there
        for y in range(DAY_LINE // 2 + 1, height - 1):
            for x in range(1, width - 1):
                if (x + y) % 6 == 0:
                    canvas.set(x, y, "N")
    canvas.box(4, DAY_LINE // 2, width - 8, 1, "t" if selected else "d")
    if today:
        # a yellow pennant hangs from the band
        canvas.box(1, band, width - 2, 2, "y")
        for y in range(5):
            canvas.box(width - 9 + y, band - 8 + y, 8 - y, 1, "y")
        canvas.box(1, 1, width - 2, 1, "y")
    if selected:
        for left, right, letter in ((0, 0, "k"), (1, 1, "w"), (2, 2, "t")):
            for x in (left, width - 1 - right):
                canvas.box(x, left, 1, height - 2 * left, letter)
            for y in (left, height - 1 - left):
                canvas.box(left, y, width - 2 * left, 1, letter)
    large = canvas.doubled()
    large.paste(icon("day-" + availability, 32), *DAY_MARK)
    for x in (0, 1, DAY_WIDTH - 2, DAY_WIDTH - 1):
        for y in (0, 1, DAY_HEIGHT - 2, DAY_HEIGHT - 1):
            large.set(x, y, None)
    return faded(large) if state == "past" else large


def days():
    """The sheet of the days: a column an availability, a row a state."""
    sheet = Canvas(len(AVAILABILITIES) * DAY_WIDTH, len(DAY_STATES) * DAY_HEIGHT)
    for row, state in enumerate(DAY_STATES):
        for column, availability in enumerate(AVAILABILITIES):
            sheet.paste(day(availability, state), column * DAY_WIDTH, row * DAY_HEIGHT)
    return sheet


# ---------------------------------------------------------------------------------------------------------- tabs

TAB_WIDTH, TAB_HEIGHT, TAB_TEXT = 304, 48, 52
TABS = ("character", "calendar", "equipment", "log")


def tab(name, selected):
    """A tab: a plank, or a wet plank a little higher when it is selected."""
    width, height, top = TAB_WIDTH // 2, TAB_HEIGHT // 2, 0 if selected else 3
    canvas = Canvas(width, height)
    canvas.box(0, top, width, height - top, "k" if selected else "x")
    canvas.box(1, top + 1, width - 2, height - top - 1, "T" if selected else "F")
    canvas.box(1, top + 1, width - 2, 1, "w" if selected else "S")
    if selected:
        canvas.box(1, height - 2, width - 2, 2, "t")
    else:
        rng = ASSETS.Rng(200 + TABS.index(name))
        # the grain of the wood, clear of the text, then the shadow of the panel
        for y in (top + 3, height - 4):
            x = rng.between(2, 20)
            while x < width - 12:
                length = rng.between(4, 14)
                canvas.box(x, y, min(length, width - 3 - x), 1, "E")
                x += length + rng.between(10, 40)
        canvas.box(1, height - 2, width - 2, 1, "E")
        canvas.box(1, height - 1, width - 2, 1, "x")
    for x in (0, width - 1):
        canvas.set(x, top, None)
    large = canvas.doubled()
    large.paste(icon(name, 32), 12, 6 if selected else 10)
    return large


def tabs():
    """The sheet of the tabs: plain, then selected."""
    sheet = Canvas(len(TABS) * TAB_WIDTH, 2 * TAB_HEIGHT)
    for column, name in enumerate(TABS):
        for row in range(2):
            sheet.paste(tab(name, row == 1), column * TAB_WIDTH, row * TAB_HEIGHT)
    return sheet


# ---------------------------------------------------------------------------------------------------------- gear

# The names of the materials and of the colors of the pieces, those of the game, in the order of the sheets.
MATERIALS = ("fiberglass", "plastic", "wood", "carbon")
GEAR_COLORS = ("white", "yellow", "red", "blue", "green", "black")
# What goes with each color, so that a pattern shows on it: its bands, its stripes.
SECONDS = {"white": "blue", "yellow": "black", "red": "white", "blue": "white", "green": "white", "black": "red"}
SOFT_BOARD = "soft-top"

BOARD_WIDTH, BOARD_HEIGHT = 48, 144
# Each board: its length and its width in inches, then the part of its width at places from the nose, in hundredths.
BOARDS = {
    "shortboard": (72, 19, ((0, 0), (3, 22), (10, 50), (22, 78), (38, 96), (50, 100), (65, 96), (80, 80), (92, 58),
                            (98, 44), (100, 36))),
    "fish": (66, 21, ((0, 0), (2, 24), (8, 54), (20, 84), (38, 100), (55, 100), (72, 92), (88, 78), (100, 66))),
    "hybrid": (75, 21, ((0, 0), (2, 26), (8, 56), (20, 83), (38, 99), (52, 100), (68, 95), (82, 80), (93, 58),
                        (98, 36), (100, 14))),
    "funboard": (90, 22, ((0, 0), (1, 26), (5, 54), (14, 80), (32, 98), (50, 100), (68, 94), (84, 76), (94, 56),
                          (99, 42), (100, 32))),
    "egg": (82, 22, ((0, 0), (1, 34), (5, 64), (13, 85), (30, 99), (50, 100), (70, 98), (86, 82), (95, 56), (99, 28),
                     (100, 8))),
    "longboard": (110, 23, ((0, 0), (1, 36), (3, 58), (9, 78), (22, 93), (45, 100), (68, 96), (86, 80), (96, 64),
                            (99, 58), (100, 50))),
    "gun": (100, 19, ((0, 0), (4, 16), (12, 42), (26, 74), (42, 97), (50, 100), (64, 92), (80, 66), (92, 34),
                      (100, 0))),
    SOFT_BOARD: (96, 23, ((0, 0), (1, 34), (4, 58), (11, 80), (25, 95), (45, 100), (68, 98), (86, 86), (96, 72),
                          (99, 62), (100, 50))),
    "retro": (79, 22, ((0, 0), (2, 30), (7, 60), (18, 90), (34, 100), (50, 98), (68, 90), (84, 72), (94, 50), (99, 26),
                       (100, 8))),
}


def breadth(profile, place):
    """The part of the width at a place, between two points of a profile, both in hundredths, as a curve."""
    after = next(index for index, (at, _) in enumerate(profile) if at >= place)
    if after == 0:
        return profile[0][1]
    (x0, y0), (x1, y1) = profile[after - 1], profile[after]
    before, beyond = profile[max(after - 2, 0)], profile[min(after + 1, len(profile) - 1)]
    slope0 = (y1 - before[1]) / (x1 - before[0])
    slope1 = (beyond[1] - y0) / (beyond[0] - x0)
    step, t = x1 - x0, (place - x0) / (x1 - x0)
    return (y0 * (1 + 2 * t) * (1 - t) ** 2 + slope0 * step * t * (1 - t) ** 2 + y1 * t * t * (3 - 2 * t)
            - slope1 * step * t * t * (1 - t))


def tone(color, level):
    """The letter of a color of the gear: 0 in the light, 1 plain, 2 in the shade."""
    return f"{color}-{level}"


def stuff_letter(material, color, x, y, level=1):
    """The letter of the ground of a piece at a pixel, as its material looks: smooth for fiber glass, dotted for
    plastic, in planks for wood, woven for carbon fiber. The color is then left to its bands."""
    if material == "wood":
        plank = x // 5
        grain = (y + 7 * plank + (y // 11) % 2) % 13
        return tone("wood", 2 if x % 5 == 0 or level == 2 else 0 if grain in (3, 4) and x % 5 != 1 else 1)
    if material == "carbon":
        return tone("carbon", 2 if level == 2 else (x // 2 + y // 2) % 2)
    if material == "plastic":
        return tone(color, 0 if (x + 2 * y) % 5 == 0 and level == 1 else level)
    return tone(color, level)


def is_band(name, away, rail, at):
    """Tells if a point of a board is in its pattern, that tells its shape from the others: its distance to the middle
    and to the rail, and its place from the nose in hundredths."""
    if name == "shortboard":
        return at < 14
    if name == "fish":
        return away < 1 or 3 <= rail < 5
    if name == "hybrid":
        return 30 < at < 35 or 37 < at < 39 or rail < 2
    if name == "funboard":
        return 60 < at < 78 or 80 < at < 83 or 54 < at < 58
    if name == "egg":
        return 3 <= rail < 5
    if name == "longboard":
        return 3 <= away < 6
    if name == "gun":
        return 34 < at < 40 or 43 < at < 46 or away < 1
    if name == SOFT_BOARD:
        return rail < 3 or 70 < at < 73
    return away < 1 or 4 <= away < 6


def board_letter(name, material, color, spot, pixel):
    """The color of a point of a board: its distance to the middle, the half width there, its place from the nose in
    hundredths, and its side, -1 at the left; then its pixel."""
    away, half, at, side = spot
    rail = half - away
    if at > 80 and name in ("shortboard", SOFT_BOARD) and at < 95 and rail >= 3:
        # the pad of the back foot
        return "n" if away > 1 and int(at) % 3 else INK
    if is_band(name, away, rail, at):
        # a ground that has a color of its own leaves the one of the piece to the pattern
        return tone(color if material in ("wood", "carbon") else SECONDS[color], 1)
    if material in ("wood", "carbon") and rail < 2:
        return tone(color, 1)
    if material == "fiberglass" and away < 1 and name not in ("longboard", "egg"):
        return "d"
    return stuff_letter(material, color, *pixel, 2 if rail < 3 and side > 0 else 0 if (
        material == "fiberglass" and 2 <= rail < 4 and side < 0) else 1)


def board(name, material, color, small=False):
    """A board from above, its nose at the top, at the scale of the shop or, small, at half of it."""
    length, width, profile = BOARDS[name]
    divisor = 2 if small else 1
    canvas = Canvas(*(GEAR_CELL if small else (BOARD_WIDTH, BOARD_HEIGHT)))
    tall, middle = length * 5 // (4 * divisor), canvas.width / 2
    top = (canvas.height - tall) // 2
    for y in range(tall):
        at = (y + 0.5) * 100 / tall
        half = width * 5 / 8 * breadth(profile, at) / 100
        for x in range(canvas.width):
            away = abs(x + 0.5 - middle) * divisor
            if away >= max(half, 0.6 * divisor):
                continue
            if name == "fish" and at > 86 and away < (at - 86) * 0.6:
                continue
            spot = (away - 0.5 * divisor, half, at, 1 if x > middle else -1)
            canvas.set(x, top + y, board_letter(name, material, color, spot, (x, y)))
    canvas.outline()
    # a thicker line on the side of the shadow
    for x, y in [place for place, letter in canvas.cells.items() if letter == INK]:
        if not small and canvas.get(x - 1, y) not in (None, INK) and canvas.get(x + 1, y) is None and x > middle:
            canvas.set(x + 1, y, INK)
    return canvas


def board_pieces():
    """The boards as they are sold: a shape, a material and a color."""
    return tuple((name, material, color) for name in BOARDS
                 for material in (("plastic",) if name == SOFT_BOARD else MATERIALS) for color in GEAR_COLORS)


# The small pictures of all the pieces: a box of the inventory holds one.
GEAR_CELL = (64, 76)
# Each set of fins: the left, the base and the height of each one.
FINS = {
    "single": ((14, 64, 48),),
    "twin": ((2, 60, 36), (32, 60, 36)),
    "thruster": ((2, 50, 30), (36, 50, 30), (18, 72, 32)),
    "quad": ((4, 36, 28), (34, 36, 28), (4, 71, 28), (34, 71, 28)),
}


def fin(canvas, left, base, height, material, color):
    """A fin seen from the side, swept back, the band of its base and its tip in its color."""
    width = height * 7 // 8
    for row in range(height):
        rise = (row + 0.5) / height
        lead = width * 0.72 * (1 - rise) ** 1.7
        trail = width * (0.98 - 0.62 * rise * (1 - rise) - 0.14 * rise)
        y = base - height + row
        for x in range(math.floor(lead), max(math.ceil(trail), math.floor(lead) + 2)):
            band = material in ("wood", "carbon") and (rise > 0.78 or rise < 0.22)
            shade = 2 if x > trail - 3 else 0 if x < lead + 2 and material in ("fiberglass", "plastic") else 1
            canvas.set(left + x, y, tone(color, 1) if band else stuff_letter(material, color, left + x, y, shade))
    canvas.box(left + width // 6, base, width * 3 // 5, 2, INK)


def fins(name, material, color):
    """A set of fins."""
    canvas = Canvas(*GEAR_CELL)
    for left, base, height in FINS[name]:
        fin(canvas, left, base, height, material, color)
    canvas.outline()
    return canvas


# Each leash: how thick its cord is, the turns of its coil, and if its cuff has a second strap and its ends a swivel.
LEASHES = {"basic": (2, 2, False), "standard": (3, 2, False), "premium": (3, 3, True), "big-wave": (5, 2, True)}


def leash(name, color):
    """A leash in a coil, its cuff at the bottom."""
    thick, turns, strong = LEASHES[name]
    canvas = Canvas(*GEAR_CELL)
    for turn in range(turns):
        across, down = 25 - (thick + 3) * turn, 19 - (thick + 2) * turn
        for y in range(GEAR_CELL[1]):
            for x in range(GEAR_CELL[0]):
                far = math.hypot((x + 0.5 - 32) / across, (y + 0.5 - 24) / down)
                inner = math.hypot((x + 0.5 - 32) / (across - thick), (y + 0.5 - 24) / (down - thick))
                if far < 1 <= inner:
                    light = y < 24 and x < 40
                    canvas.set(x, y, tone(color, 0 if light and inner > 1.04 else 1 if y < 34 else 2))
    # the cord goes down to the cuff
    canvas.box(31, 42, thick, 12, tone(color, 1))
    if strong:
        canvas.box(29, 46, thick + 4, 4, "N")
        canvas.box(29, 46, thick + 4, 1, "w")
    for y in range(54, 70):
        inset = 2 if y in (54, 69) else 0
        canvas.box(12 + inset, y, 40 - 2 * inset, 1, tone(color, 2 if y > 66 else 1))
    canvas.box(14, 56, 36, 1, tone(color, 0))
    canvas.box(36, 54, 8, 16, "n")
    canvas.box(37, 56, 6, 12, "N")
    if strong:
        canvas.box(16, 54, 8, 16, "n")
        canvas.box(17, 56, 6, 12, "N")
    canvas.outline()
    return canvas


# Each wax: its paper, the wax, and what its paper shows.
WAXES = {"cold": ("b", "v", "flake"), "cool": ("t", "w", "wave"), "warm": ("o", "s", "sun"), "tropical": ("r", "p", "palm")}
WAX_MARKS = {
    "flake": ("..w..w..w..", "...w.w.w...", "....www....", "wwwwwwwwwww", "....www....", "...w.w.w...", "..w..w..w.."),
    "wave": ("...www.....", "..ww.ww....", ".ww...w....", "ww.........", "ww......www", "wwwwwwwww..", "wwwwwwww..."),
    "sun": (".....w.....", "..w.....w..", "....www....", "w..wwwww..w", "....www....", "..w.....w..", ".....w....."),
    "palm": (".www.www...", "w..www..w..", "..w.w.w....", "....w......", "....ww.....", ".....w.....", "..wwwwwww.."),
}


def wax(name):
    """A bar of wax in its paper, a corner of it out."""
    paper, bar, mark = WAXES[name]
    canvas = Canvas(*GEAR_CELL)
    for y in range(18, 60):
        inset = 2 if y in (18, 59) else 1 if y in (19, 58) else 0
        canvas.box(6 + inset, y, 52 - 2 * inset, 1, bar)
    canvas.box(8, 56, 48, 2, "L")
    for y in range(18, 60):
        torn = 20 - (y - 18) // 3 + (y % 4 == 0)
        canvas.box(6 + max(0, torn), y, 52 - max(0, torn) - (2 if y in (18, 59) else 0), 1, paper)
    canvas.box(20, 53, 36, 2, "w")
    for row, line in enumerate(WAX_MARKS[mark]):
        for column, letter in enumerate(line):
            if letter != ".":
                canvas.box(27 + 2 * column, 27 + 2 * row, 2, 2, letter)
    # the comb lines of the bar
    for x in range(8, 20, 4):
        canvas.box(x, 36 + x // 2, 1, 14 - x // 2, "L")
    canvas.outline()
    return canvas


# Each cover: its half width, its cloth in the light, plain and in the shade, and what it has.
COVERS = {"sock": (11, ("w", "T", "t"), "stripes"), "day-bag": (14, ("W", "m", "N"), "zip"),
          "travel-bag": (17, ("N", "n", "K"), "wheels")}


def cover(name):
    """A cover of a board, standing, the nose at the top."""
    wide_part, (light, plain, shade), detail = COVERS[name]
    canvas = Canvas(*GEAR_CELL)
    for y in range(4, 70):
        half = round(wide_part * math.sqrt(min(1.0, (y - 3) / 24))) if y < 27 else wide_part - max(0, y - 60) // 4
        for x in range(32 - half, 32 + half):
            rail = min(x - 32 + half, 31 + half - x)
            letter = shade if x > 32 + half - 4 else light if rail < 3 else plain
            if detail == "stripes":
                letter = shade if y % 8 < 3 else "w"
            canvas.set(x, y, letter)
    if detail == "zip":
        for y in range(10, 66):
            canvas.box(31, y, 2, 1, INK if y % 3 else "y")
        canvas.box(24, 34, 16, 10, "B")
        canvas.box(26, 38, 12, 2, "w")
    if detail == "wheels":
        for y in range(10, 62):
            canvas.box(23, y, 1, 1, "y" if y % 3 else INK)
        canvas.box(28, 26, 12, 5, INK)
        canvas.box(30, 28, 8, 3, "o")
        canvas.box(20, 48, 25, 4, "o")
        canvas.box(20, 70, 6, 4, INK)
        canvas.box(38, 70, 6, 4, INK)
    if detail == "stripes":
        canvas.box(24, 66, 16, 4, "B")
        canvas.box(40, 68, 6, 2, "w")
    canvas.outline()
    return canvas


SUIT_WIDTH, SUIT_HEIGHT = 64, 96
# Each wetsuit: the panels of a black one, the ends of its sleeves and of its legs, and if it has a hood. The marks on
# the thighs count its place among the four.
SUITS = {"2-2": ("u", 32, 66, False), "3-2": ("T", 56, 90, False), "4-3": ("r", 56, 90, False),
         "5-4": ("o", 56, 90, True)}


def wide(points, y):
    """The inner and the outer distances to the middle at a row, from points (row, inner, outer)."""
    for (y0, in0, out0), (y1, in1, out1) in zip(points, points[1:]):
        if y0 <= y <= y1:
            return in0 + (in1 - in0) * (y - y0) // (y1 - y0), out0 + (out1 - out0) * (y - y0) // (y1 - y0)
    return None


TORSO = ((13, 0, 5), (16, 0, 11), (20, 0, 14), (36, 0, 10), (50, 0, 13), (54, 0, 13))
SLEEVE = ((17, 9, 14), (22, 12, 18), (56, 21, 26))
LEG = ((54, 1, 13), (72, 2, 11), (90, 4, 10))


def wetsuit(name, color):
    """A wetsuit laid flat, the thickness written on its chest."""
    mark, sleeve_end, leg_end, hood = SUITS[name]
    rubber, seam = tone(color, 1), tone(color, 2)
    panel_color = mark if color == "black" else tone("black", 1)
    canvas, middle = Canvas(SUIT_WIDTH, SUIT_HEIGHT), SUIT_WIDTH // 2
    for y in range(SUIT_HEIGHT):
        parts = [(wide(SLEEVE, y) if y < sleeve_end else None, "sleeve"),
                 (wide(LEG, y) if y < leg_end else None, "leg"), (wide(TORSO, y), "torso")]
        for part, kind in parts:
            if part is None:
                continue
            for away in range(part[0], part[1]):
                letter = rubber
                if kind == "sleeve" and y >= sleeve_end - 3 or kind == "leg" and y >= leg_end - 3:
                    letter = panel_color
                if kind == "torso" and y > 24 and away >= part[1] - 3 or kind == "leg" and away >= part[1] - 2:
                    letter = panel_color
                for x in (middle + away, middle - 1 - away):
                    canvas.set(x, y, letter)
    # the sleeves stand apart from the chest
    for y in range(24, 54):
        body, sleeve = wide(TORSO, y), wide(SLEEVE, y)
        if y < sleeve_end and sleeve[0] <= body[1]:
            for x in (middle + body[1], middle - 1 - body[1]):
                canvas.set(x, y, seam)
    if hood:
        for y in range(2, 16):
            half = (4, 6, 7, 8, 8, 8, 8, 8, 8, 8, 7, 7, 6, 6)[y - 2]
            canvas.box(middle - half, y, 2 * half, 1, rubber)
        for y in range(6, 12):
            half = 3 if y in (6, 11) else 4
            canvas.box(middle - half, y, 2 * half, 1, INK)
    else:
        canvas.box(middle - 5, 12, 10, 2, panel_color)
        canvas.box(middle - 3, 12, 6, 1, INK)
    label = name.replace("-", "/")
    canvas.box(middle - 10, 23, 20, 11, "w")
    for column, character in enumerate(label):
        for x, y in ASSETS.glyph(character):
            canvas.set(middle - 10 + column * 6 + x, 23 + y - 1, INK)
    marks = "w" if color != "white" else tone("black", 1)
    for index in range(list(SUITS).index(name) + 1):
        for left in (middle + 4, middle - 10):
            canvas.box(left, 57 + 4 * index - (0 if leg_end > 70 else 1), 6, 2, marks)
    canvas.outline()
    return canvas


def folded(suit):
    """A wetsuit in a cell of the inventory: its legs, below the row of the hips, half as long."""
    canvas, hips = Canvas(*GEAR_CELL), 56
    for (x, y), letter in suit.cells.items():
        if y < hips or (y - hips) % 2 == 0:
            canvas.set(x, y if y < hips else hips + (y - hips) // 2, letter)
    return canvas


def suit_pieces():
    """The wetsuits as they are sold: a thickness and a color."""
    return tuple((name, color) for name in SUITS for color in GEAR_COLORS)


def gear_pieces():
    """The small picture of each piece, by the name the game makes from what it is: the kind, the model, then the
    material and the color of those made in several."""
    drawings = {f"board-{'-'.join(piece)}": functools.partial(board, *piece, small=True) for piece in board_pieces()}
    drawings |= {f"fins-{name}-{material}-{color}": functools.partial(fins, name, material, color)
                 for name in FINS for material in MATERIALS for color in GEAR_COLORS}
    drawings |= {f"leash-{name}-{color}": functools.partial(leash, name, color)
                 for name in LEASHES for color in GEAR_COLORS}
    drawings |= {f"suit-{name}-{color}": lambda name=name, color=color: folded(wetsuit(name, color))
                 for name, color in suit_pieces()}
    drawings |= {f"wax-{name}": functools.partial(wax, name) for name in WAXES}
    return drawings | {f"cover-{name}": functools.partial(cover, name) for name in COVERS}


def laid(cells, width, height, columns):
    """A sheet of cells by rows."""
    cells = list(cells)
    sheet = Canvas(columns * width, -(-len(cells) // columns) * height)
    for index, cell in enumerate(cells):
        sheet.paste(cell, index % columns * width, index // columns * height)
    return sheet


def boards():
    """The sheet of the boards."""
    return laid((board(*piece) for piece in board_pieces()), BOARD_WIDTH, BOARD_HEIGHT, GEAR_COLUMNS)


GEAR_COLUMNS = len(MATERIALS) * len(GEAR_COLORS)


def gear():
    """The sheet of the small pictures of all the pieces."""
    return laid((draw() for draw in gear_pieces().values()), *GEAR_CELL, GEAR_COLUMNS)


# --------------------------------------------------------------------------------------------------------- clock

CLOCK_SIZE, CLOCK_RIM, CLOCK_DIAL = 160, 78, 68
CLOCK = ("face", "hour-hand", "minute-hand", "sun", "moon")
# The sea in the dial: the row of its foam under the middle, and the letters under it with their height.
CLOCK_SEA = ((26, "w", 2), (28, "u", 8), (36, "T", 12), (48, "t", 40))


def around(canvas, radius, letter, middle=(CLOCK_SIZE - 1) / 2):
    """Fills a disc about the middle of a cell."""
    for y in range(canvas.height):
        for x in range(canvas.width):
            if (x - middle) ** 2 + (y - middle) ** 2 <= radius ** 2:
                canvas.set(x, y, letter)


def clock_sea(canvas):
    """Colors the sea in the lower part of the dial, its foam along a swell of three waves."""
    for x in range(CLOCK_SIZE):
        # whole numbers only, the same everywhere
        rise = CLOCK_SIZE // 2 - (0, 1, 2, 3, 3, 2, 1, 0)[x // 3 % 8]
        for top, letter, height in CLOCK_SEA:
            for y in range(top + rise, top + rise + height):
                if canvas.get(x, y) == "s":
                    canvas.set(x, y, letter)


def clock_mark(canvas, x, y, size):
    """Draws the mark of an hour, and those at the same place in the other quarters."""
    for turn_x, turn_y in ((x, -y), (y, x), (-x, y), (-y, -x)):
        left, top = CLOCK_SIZE // 2 + turn_x - size // 2, CLOCK_SIZE // 2 + turn_y - size // 2
        canvas.box(left - 1, top - 1, size + 2, size + 2, "w")
        canvas.box(left, top, size, size, INK)


def clock_face():
    """The face: a ring of driftwood, a dial of sand with the sea in its lower part, a mark for each hour."""
    canvas = Canvas(CLOCK_SIZE, CLOCK_SIZE)
    for radius, letter in ((CLOCK_RIM, INK), (CLOCK_RIM - 1, "E"), (CLOCK_RIM - 3, "e"), (CLOCK_DIAL + 2, "x"),
                           (CLOCK_DIAL, "s")):
        around(canvas, radius, letter)
    clock_sea(canvas)
    for x, y, size in ((0, 58, 4), (30, 51, 3), (51, 30, 3)):
        clock_mark(canvas, x, y, size)
    return canvas


def clock_hand(name):
    """A hand at noon: a red board for the hours, a thin iron one with its cap for the minutes."""
    canvas, middle = Canvas(CLOCK_SIZE, CLOCK_SIZE), CLOCK_SIZE // 2
    if name == "hour-hand":
        for away in range(-10, 42):
            half = min(5, 1 + (41 - away) // 3, 3 + (away + 10) // 3)
            canvas.box(middle - half, middle - 1 - away, 2 * half, 1, "r" if away % 16 else "R")
        canvas.box(middle - 1, middle - 40, 2, 48, "w")
    else:
        canvas.box(middle - 1, middle - 60, 2, 74, "M")
        around(canvas, 5, "M")
        around(canvas, 3, "y")
    canvas.outline()
    return canvas


def clock_sun():
    """The sun with its rays, in the middle of a cell."""
    canvas, middle = Canvas(CLOCK_SIZE, CLOCK_SIZE), CLOCK_SIZE // 2
    rays = [place for away in (13, 14, 15, 16) for place in ((away, 0), (away * 3 // 4, away * 3 // 4))]
    for x, y in rays:
        for side_x, side_y in ((x, y), (-y, x), (-x, -y), (y, -x)):
            canvas.box(middle - 1 + side_x, middle - 1 + side_y, 2, 2, "o")
    around(canvas, 10, "o")
    around(canvas, 9, "y")
    canvas.outline()
    return canvas


def clock_moon():
    """The moon, a crescent in the middle of a cell."""
    canvas, middle = Canvas(CLOCK_SIZE, CLOCK_SIZE), CLOCK_SIZE // 2
    around(canvas, 12, "W")
    for x, y in list(canvas.cells):
        if (x - middle - 5) ** 2 + (y - middle + 4) ** 2 <= 100:
            canvas.set(x, y, None)
    canvas.outline()
    return canvas


def clock():
    """The sheet of the clock."""
    sheet = Canvas(len(CLOCK) * CLOCK_SIZE, CLOCK_SIZE)
    drawn = (clock_face(), clock_hand("hour-hand"), clock_hand("minute-hand"), clock_sun(), clock_moon())
    for index, cell in enumerate(drawn):
        sheet.paste(cell, index * CLOCK_SIZE, 0)
    return sheet


# ------------------------------------------------------------------------------------------------------- shapes

# What is round is drawn at half its size, as the icons, then smoothed. The angles are in degrees, 0 to the top,
# clockwise. The middle of a pixel is half a pixel after its corner.


def fill(canvas, inside, letter):
    """Colors the pixels whose middle is inside a shape."""
    for y in range(canvas.height):
        for x in range(canvas.width):
            if inside(x + 0.5, y + 0.5):
                canvas.set(x, y, letter)


def ring(canvas, inner, outer, letter, start=0.0, length=360.0):
    """Colors a part of a ring about the middle of a canvas, from an angle and clockwise; a disc without a start."""
    middle_x, middle_y = canvas.width / 2, canvas.height / 2

    def inside(x, y):
        away = math.hypot(x - middle_x, y - middle_y)
        angle = math.degrees(math.atan2(x - middle_x, middle_y - y))
        return inner < away <= outer and (length >= 360.0 or (angle - start) % 360.0 <= length)

    fill(canvas, inside, letter)


def polygon(canvas, points, letter):
    """Colors a polygon."""
    def inside(x, y):
        odd = False
        for (one_x, one_y), (two_x, two_y) in zip(points, points[1:] + points[:1]):
            if (one_y > y) != (two_y > y) and x < (two_x - one_x) * (y - one_y) / (two_y - one_y) + one_x:
                odd = not odd
        return odd

    fill(canvas, inside, letter)


def coming(points, angle, middle):
    """Points of a drawing that goes down, turned to go away from an angle, about the middle of a square canvas."""
    sine, cosine = math.sin(math.radians(angle)), math.cos(math.radians(angle))
    return [(middle + x * cosine - y * sine, middle + x * sine + y * cosine) for x, y in points]


# --------------------------------------------------------------------------------------------------------- rings

# The gauges of a session: the size of a cell, the radius of a gauge at half its size, the steps of its ring (those of
# the game, ScreenTuning.HUD_RING_STEPS), its first angle and the angle it covers, and the marks of the presses.
RING_SIZE, RING_RADIUS, RING_STEPS, RING_START, RING_LENGTH, RING_RATES = 72, 17, 70, -140.0, 280.0, 5
RINGS = (("ground",) + tuple(f"arc-{step}" for step in range(1, RING_STEPS + 1))
         + tuple(f"notch-{step}" for step in range(RING_STEPS + 1)) + tuple(f"rate-{rate + 1}" for rate in range(RING_RATES))
         + tuple(f"cursor-{step}" for step in range(RING_STEPS + 1)))
RING_COLUMNS = 15


def ring_cell(name):
    """A part of a gauge, at its place in the cell."""
    canvas, radius = Canvas(RING_SIZE // 2, RING_SIZE // 2), RING_RADIUS
    kind, _, number = name.partition("-")
    angle = RING_START + RING_LENGTH * int(number or 0) / RING_STEPS
    if kind == "ground":
        for outer, letter in ((radius, INK), (radius - 1, "night"), (radius - 6, "b")):
            ring(canvas, -1.0, outer, letter)
    elif kind == "arc":
        ring(canvas, radius - 5.2, radius - 1.6, "white", RING_START, angle - RING_START)
    elif kind == "notch":
        ring(canvas, radius - 7, radius - 0.5, "white", angle - 4.0, 8.0)
    elif kind == "rate":
        for rate in range(int(number)):
            ring(canvas, radius - 8.6, radius - 6.4, "white", RING_START + 2.0 + 56.0 * rate, 42.0)
    else:
        ring(canvas, radius - 7, radius, INK, angle - 11.0, 22.0)
        ring(canvas, radius - 7, radius - 0.5, "w", angle - 6.0, 12.0)
    return canvas.smoothed()


def rings_sheet():
    """The sheet of the gauges."""
    return laid([ring_cell(name) for name in RINGS], RING_SIZE, RING_SIZE, RING_COLUMNS)


# ------------------------------------------------------------------------------------------------------- compass

# The dial: the size of its cell, its radius at half its size, and the parts of its ring: the first angle, the angle
# covered and the side of the wind. The limits are those of the rules, 60 and 120 degrees from the ocean.
DIAL_SIZE, DIAL_RADIUS = 136, 33
DIALS = ("glassy", "offshore", "cross-shore", "onshore")
DIAL_SIDES = ((-60.0, 120.0, "onshore"), (60.0, 60.0, "cross-shore"), (120.0, 120.0, "offshore"),
              (240.0, 60.0, "cross-shore"))
# The marks: the size of a cell and the directions, those of the game (HudCompass.STEPS).
MARK_SIZE, MARK_STEPS, MARK_COLUMNS = 64, 64, 16
MARKS = tuple(f"{kind}-{step}" for kind in ("wind", "waves") for step in range(MARK_STEPS))


def dial(side):
    """The dial, the part of its ring the wind comes from lit and thicker."""
    canvas, radius = Canvas(DIAL_SIZE // 2, DIAL_SIZE // 2), DIAL_RADIUS
    for outer, letter in ((radius, INK), (radius - 1, "w"), (radius - 2, "night")):
        ring(canvas, -1.0, outer, letter)
    for start, length, name in DIAL_SIDES:
        lit = name == side
        ring(canvas, radius - (8 if lit else 5.5), radius - 2, name if lit else name + "-dim", start + 2.0, length - 4.0)
    return canvas.smoothed()


def wind_mark(angle):
    """The arrow of the wind that comes from an angle: its feathers there, its head where the wind goes."""
    canvas, middle = Canvas(MARK_SIZE // 2, MARK_SIZE // 2), MARK_SIZE / 4
    half, wide, thin = 13.2, 4.5, 1.5
    neck = half - 1.6 * wide
    shapes = [[(-thin, -half), (thin, -half), (thin, neck), (wide, neck), (0.0, half), (-wide, neck), (-thin, neck)]]
    for top in (0.5 - half, 3.8 - half):
        side = 0.8 * wide
        shapes.append([(-side, top - 2.4), (0.0, top), (side, top - 2.4), (side, top - 0.2), (0.0, top + 2.4),
                       (-side, top - 0.2)])
    for shape in shapes:
        polygon(canvas, coming(shape, angle, middle), "cross-shore")
    canvas.outline()
    return canvas.smoothed()


def waves_mark(angle):
    """Three crests that come from an angle one after the other, the first one the widest."""
    canvas, middle, scale = Canvas(MARK_SIZE // 2, MARK_SIZE // 2), MARK_SIZE / 4, 1.05
    for away, width in ((-6.0, 3.4), (-1.0, 6.0), (4.4, 9.0)):
        top = [(x * width * scale / 5, (away + 1.5 * (1 - (x / 5) ** 2)) * scale) for x in range(-5, 6)]
        under = [(x, y + 2.7 * scale) for x, y in reversed(top)]
        polygon(canvas, coming(top + under, angle, middle), "breeze")
    canvas.outline()
    return canvas.smoothed()


def compass():
    """The sheet of the dials."""
    return laid([dial(side) for side in DIALS], DIAL_SIZE, DIAL_SIZE, len(DIALS))


def compass_marks():
    """The sheet of the marks of the compass."""
    angles = [360.0 * step / MARK_STEPS for step in range(MARK_STEPS)]
    return laid([wind_mark(angle) for angle in angles] + [waves_mark(angle) for angle in angles], MARK_SIZE, MARK_SIZE,
                MARK_COLUMNS)


# ------------------------------------------------------------------------------------------------------- outputs

SHEETS = ("icons-16", "icons-32", "days", "tabs", "boards", "gear", "clock", "rings", "compass", "compass-marks")
PROVENANCE = FOLDER + "provenance.json"
IMAGES = tuple(FRAMES) + SHEETS


def sheet_data(name):
    """The size of the cells of a sheet, its columns and the names of its cells."""
    if name.startswith("icons-"):
        size = int(name.rpartition("-")[2])
        return (size, size), ICON_COLUMNS, ICONS
    if name == "days":
        return (DAY_WIDTH, DAY_HEIGHT), len(AVAILABILITIES), tuple(
            availability + ("" if state == "plain" else "-" + state) for state in DAY_STATES
            for availability in AVAILABILITIES)
    if name == "tabs":
        return (TAB_WIDTH, TAB_HEIGHT), len(TABS), TABS + tuple(tab_name + "-selected" for tab_name in TABS)
    if name == "boards":
        return (BOARD_WIDTH, BOARD_HEIGHT), GEAR_COLUMNS, tuple(f"board-{'-'.join(piece)}" for piece in board_pieces())
    if name == "gear":
        return GEAR_CELL, GEAR_COLUMNS, tuple(gear_pieces())
    if name == "clock":
        return (CLOCK_SIZE, CLOCK_SIZE), len(CLOCK), CLOCK
    if name == "rings":
        return (RING_SIZE, RING_SIZE), RING_COLUMNS, RINGS
    if name == "compass":
        return (DIAL_SIZE, DIAL_SIZE), len(DIALS), DIALS
    if name == "compass-marks":
        return (MARK_SIZE, MARK_SIZE), MARK_COLUMNS, MARKS
    raise ValueError(f"no such sheet: {name}")


def definition(name):
    """The sheet definition file of the engine: the grid, and a name for each cell as an animation of one frame."""
    (width, height), columns, names = sheet_data(name)
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}. An animation is the name of a cell: one frame.",
            "image": FOLDER + name + ".png", "cellWidth": width, "cellHeight": height, "columns": columns,
            "rows": -(-len(names) // columns),
            "animations": {cell: {"frames": [index], "frameDuration": 1, "loop": "once"}
                           for index, cell in enumerate(names)}}


@functools.cache
def canvas_of(name):
    """The drawing of an output."""
    if name in FRAMES:
        return frame(name)
    if name.startswith("icons-"):
        return icons(int(name.rpartition("-")[2]))
    return {"days": days, "tabs": tabs, "boards": boards, "gear": gear,
            "clock": clock, "rings": rings_sheet, "compass": compass, "compass-marks": compass_marks}[name]()


OUTPUTS = tuple(sorted([FOLDER + name + ".png" for name in IMAGES] + [FOLDER + name + ".json" for name in SHEETS]))


def write(folder):
    """Writes every output under a folder, with its provenance."""
    files = {}
    for output in OUTPUTS:
        name, _, kind = output[len(FOLDER):].rpartition(".")
        if kind == "png":
            ASSETS.save(canvas_of(name).image(), folder / output)
        else:
            (folder / output).parent.mkdir(parents=True, exist_ok=True)
            (folder / output).write_bytes(ASSETS.json_bytes(definition(name)))
        tools = ["Python 3", f"Pillow {PIL.__version__}", SCRIPT] if kind == "png" else ["Python 3", SCRIPT]
        files[f"{name}.{kind}"] = {"author": "Byron 3D Games Studio", "source": "generated",
                                   "license": "GPL-3.0-or-later", "tools": tools, "comment": "No generative model."}
    (folder / PROVENANCE).write_bytes(ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first)
        write(second)
        for output in OUTPUTS + (PROVENANCE,):
            if (first / output).read_bytes() != (second / output).read_bytes():
                found.append(f"{output}: two runs differ")
            if not (committed / output).is_file():
                found.append(f"{output}: not committed, run {SCRIPT}")
            elif output.endswith(".png") and ASSETS.decoded(first / output) != ASSETS.decoded(committed / output):
                found.append(f"{output}: the committed pixels are not those of {SCRIPT}")
            elif output.endswith(".json") and (first / output).read_bytes() != (committed / output).read_bytes():
                found.append(f"{output}: the committed file is not the one of {SCRIPT} with Pillow "
                             f"{PIL.__version__}")
        known = {FOLDER + path.name for path in (committed / FOLDER).glob("*")}
        found += [f"{output}: not an output of {SCRIPT}" for output in sorted(known - set(OUTPUTS) - {PROVENANCE})]
    return found


# ------------------------------------------------------------------------------------------------------- preview

GRAY = (128, 128, 128, 255)


class Letters:
    """The font of the game, to write on a picture."""

    def __init__(self):
        self.lit = {}

    def write(self, picture, text, left, top, letter="k", scale=2):
        """Writes a line of text, its top left corner at a place; returns its right end."""
        color = COLORS[letter] + (255,)
        for index, character in enumerate(text):
            for x, y in self.lit.setdefault(character, ASSETS.glyph(character)):
                picture.paste(color, (left + (index * ASSETS.FONT_WIDTH + x) * scale, top + y * scale,
                                      left + (index * ASSETS.FONT_WIDTH + x + 1) * scale, top + (y + 1) * scale))
        return left + len(text) * ASSETS.FONT_WIDTH * scale


LETTERS_OF_GAME = Letters()


def preview_sheet(name, columns):
    """The cells of a sheet enlarged by 2 on a neutral gray, their names under them."""
    (width, height), _, names = sheet_data(name)
    sheet = canvas_of(name).image()
    pitch, tall, gap = max(width, 8 * max(map(len, names))) + 8, height + 20, 8
    rows = -(-len(names) // columns)
    picture = Image.new("RGBA", (columns * pitch + gap, rows * tall + gap), GRAY)
    for index, cell in enumerate(names):
        left, top = gap + index % columns * pitch, gap + index // columns * tall
        source = index * width % sheet.width, index * width // sheet.width * height
        picture.alpha_composite(sheet.crop((*source, source[0] + width, source[1] + height)), (left, top))
        LETTERS_OF_GAME.write(picture, cell, left, top + height + 2, "w", 1)
    return ASSETS.enlarged(picture, 2).convert("RGB")


def draw_frame(picture, name, left, top, width, height, scale=FRAME_SCALE):
    """Draws a frame as the engine does: the corners at the scale, the edges and the center stretched."""
    size, (west, north, east, south) = FRAMES[name]
    source = canvas_of(name).image()
    columns = ((0, west, left, west * scale), (west, size - east, left + west * scale, width - (west + east) * scale),
               (size - east, size, left + width - east * scale, east * scale))
    rows = ((0, north, top, north * scale), (north, size - south, top + north * scale,
                                             height - (north + south) * scale),
            (size - south, size, top + height - south * scale, south * scale))
    for from_x, to_x, x, wide_part in columns:
        for from_y, to_y, y, tall_part in rows:
            if wide_part > 0 and tall_part > 0:
                part = source.crop((from_x, from_y, to_x, to_y))
                picture.alpha_composite(part.resize((wide_part, tall_part), Image.Resampling.NEAREST), (x, y))


def preview_frames():
    """Every frame at its own size, then stretched to a button, a square, a long bar and a tall box, enlarged by 2 as
    the game draws them."""
    boxes = ((24, 24), (110, 24), (20, 20), (200, 20), (60, 60))
    picture = Image.new("RGBA", (680, len(FRAMES) * 72 + 8), GRAY)
    for row, name in enumerate(FRAMES):
        left, top, size = 136, 8 + 72 * row, FRAMES[name][0]
        LETTERS_OF_GAME.write(picture, name, 8, top, "w", 1)
        picture.alpha_composite(canvas_of(name).image(), (left, top))
        left += size + 12
        for width, height in boxes:
            draw_frame(picture, name, left, top, width, height, 1)
            left += width + 12
    return ASSETS.enlarged(picture, 2).convert("RGB")


# The day of the month in a day, as the calendar writes it.
DATE_LEFT, DATE_TOP, DATE_SCALE = 6, 34, 3


def preview_dates():
    """The dates of two digits, 10 to 30, over the days in every availability and state, enlarged by 2."""
    names, columns, gap = sheet_data("days")[2], 7, 8
    dates = range(10, 31)
    picture = Image.new("RGBA", (columns * (DAY_WIDTH + gap) + gap, len(dates) // columns * (DAY_HEIGHT + gap) + gap),
                        GRAY)
    for index, date in enumerate(dates):
        left, top = gap + index % columns * (DAY_WIDTH + gap), gap + index // columns * (DAY_HEIGHT + gap)
        availability, _, state = names[index % len(names)].partition("-")
        picture.alpha_composite(day(availability, state or "plain").image(), (left, top))
        LETTERS_OF_GAME.write(picture, str(date), left + DATE_LEFT, top + DATE_TOP, "k", DATE_SCALE)
    return ASSETS.enlarged(picture, 2).convert("RGB")


# The mock screens, proposals of layout for the review: made up values, texts in English.
FRAME_SIZE = (1280, 720)
# The rows of cells of the beach behind the menu, from the top: the row and the first column of the tiles.
BACKDROP = ((35, 16),) * 7 + ((35, 8),) + ((11, 16),) * 4 + ((11, 8), (3, 8)) + ((2, 16), (2, 8)) + ((1, 0),) * 7
DAYS_MOCK = (("Fri", 12, "free", "1.8", "offshore", 4), ("Sat", 13, "free", "1.6", "cross-shore", 3),
             ("Sun", 14, "blocked", "1.2", "onshore", 1), ("Mon", 15, "work", "1.4", "onshore", 2),
             ("Tue", 16, "work", "2.1", "offshore", 5), ("Wed", 17, "leave", "2.4", "offshore", 5),
             ("Thu", 18, "work", "2.0", "cross-shore", 3), ("Fri", 19, "work", "1.5", "onshore", 2),
             ("Sat", 20, "free", "1.1", "cross-shore", 2), ("Sun", 21, "free", "0.9", "onshore", 1),
             ("Mon", 22, "work", "0.8", "offshore", 2))
SLOTS_MOCK = (("dawn", "Dawn", "1.8 m", "13 s", "south-east", "light", "offshore", "6 kn", "11\u00ba", "rising",
               "2.9 m", 5),
              ("morning", "Morning", "1.8 m", "13 s", "south-east", "glassy", "offshore", "2 kn", "15\u00ba", "high",
               "4.6 m", 4),
              ("afternoon", "Afternoon", "1.6 m", "12 s", "south", "moderate", "cross-shore", "14 kn", "18\u00ba",
               "falling", "2.7 m", 3),
              ("evening", "Evening", "1.5 m", "12 s", "south", "strong", "onshore", "19 kn", "16\u00ba", "low",
               "1.1 m", 1))


class Mock:
    """A mock screen: a picture of the size of the logical frame, and what the screens draw on it."""

    def __init__(self, rows=((35, 16),) * 23, seed=7):
        self.picture = Image.new("RGBA", FRAME_SIZE)
        rng = ASSETS.Rng(seed)
        with Image.open(RESOURCES / ASSETS.TILES) as tiles:
            for y, (row, first) in enumerate(rows):
                for x in range(FRAME_SIZE[0] // 32):
                    left = 32 * (first + rng.between(0, 3))
                    self.picture.paste(tiles.crop((left, 32 * row, left + 32, 32 * row + 32)), (32 * x, 32 * y))

    def frame(self, name, left, top, width, height):
        """Draws a frame."""
        draw_frame(self.picture, name, left, top, width, height)

    def text(self, text, left, top, letter="k", scale=2):
        """Writes a line of text."""
        LETTERS_OF_GAME.write(self.picture, text, left, top, letter, scale)

    def cell(self, sheet, name, left, top, faint=False):
        """Draws a cell of a sheet, faint as a widget that cannot be used."""
        (width, height), columns, names = sheet_data(sheet)
        x, y = names.index(name) % columns * width, names.index(name) // columns * height
        part = canvas_of(sheet).image().crop((x, y, x + width, y + height))
        if faint:
            mask = part.getchannel("A").point(lambda alpha: alpha // 3)
            part.putalpha(mask)
        self.picture.alpha_composite(part, (left, top))

    def icon(self, name, left, top, size=32):
        """Draws an icon."""
        self.cell(f"icons-{size}", name, left, top)

    def button(self, text, left, top, width, height=48, state=""):
        """Draws a button with its text in the middle."""
        self.frame("button" + state, left, top, width, height)
        letter = {"-pressed": "w", "-disabled": "e"}.get(state, "k")
        self.text(text, left + (width - 16 * len(text)) // 2, top + (height - 22) // 2, letter)

    def rating(self, count, left, top, size=32, pitch=28):
        """Draws the five pips of a rating."""
        for index in range(5):
            self.icon("rating-full" if index < count else "rating-empty", left + index * pitch, top, size)

    def screen(self, selected, focused=True):
        """Draws the tabs, the panel and the two buttons of a preparation screen."""
        for index, (name, text) in enumerate(zip(TABS[:3], ("Character", "Calendar", "Equipment"))):
            left = 24 + index * (TAB_WIDTH + 8)
            self.cell("tabs", name + ("-selected" if name == selected else ""), left, 8)
            self.text(text, left + TAB_TEXT, 8 + (10 if name == selected else 14))
        self.icon("money", 978, 16)
        self.text("420", 1016, 20, "w")
        self.icon("leave-days", 1100, 16)
        self.text("18 days", 1138, 20, "w")
        self.frame("panel", 16, 56, 1248, 656)
        self.button("Go surfing", 584, 640, 320, state="-focused" if focused else "")
        self.button("Next day", 920, 640, 320)


def mock_menu():
    """The menu over the beach."""
    mock = Mock(BACKDROP)
    with Image.open(RESOURCES / "identity/title.png") as title:
        mock.picture.alpha_composite(title.convert("RGBA"), (392, 70))
    mock.frame("panel", 440, 280, 400, 260)
    for index, (text, state) in enumerate((("Continue", "-disabled"), ("New game", "-focused"), ("Quick session", ""))):
        mock.button(text, 472, 312 + 68 * index, 336, 56, state)
    return mock.picture.convert("RGB")


def mock_calendar():
    """The calendar: today with its slots, the tides, the ten days ahead."""
    mock = Mock()
    mock.screen("calendar", False)
    mock.frame("title-bar", 40, 80, 1200, 40)
    mock.text("Friday 12 October", 60, 87, "w")
    mock.text("Coefficient 84", 1000, 87, "w")
    for name, left in (("swell-height", 276), ("swell-period", 376), ("wind-moderate", 540), ("air-temperature", 704),
                       ("water-temperature", 784), ("tide-level", 896)):
        mock.icon(name, left, 122)
    for index, (slot, name, height, period, swell, wind, side, knots, air, tide, level, count) in enumerate(SLOTS_MOCK):
        top = 156 + 44 * index
        mock.frame("panel-selected" if index == 0 else "panel-inset", 40, top, 1200, 42)
        mock.icon("slot-" + slot, 52, top + 5)
        for text, left in ((name, 94), (height, 252), (period, 356), (knots, 588), (air, 696), ("15\u00ba", 776),
                           (level, 896)):
            mock.text(text, left, top + 9)
        mock.icon("arrow-" + swell, 436, top + 5)
        mock.icon("wind-" + wind, 500, top + 5)
        mock.icon("wind-" + side, 544, top + 5)
        mock.icon("tide-" + tide, 852, top + 5)
        mock.rating(count, 1080, top + 5)
    mock.icon("tide-high", 52, 338)
    mock.text("High 09:42  22:04", 92, 343)
    mock.icon("tide-low", 420, 338)
    mock.text("Low 03:28  15:51", 460, 343)
    mock.frame("title-bar", 40, 378, 1200, 36)
    mock.text("Today and the ten days ahead", 60, 383, "w")
    for index, (weekday, date, availability, height, side, count) in enumerate(DAYS_MOCK):
        left, top = 50 + index * 109, 422
        state = "-today" if index == 0 else "-selected" if index == 5 else ""
        mock.cell("days", availability + state, left, top)
        mock.text(weekday, left + 8, top + 4, "w")
        mock.text(str(date), left + DATE_LEFT, top + DATE_TOP, "k", DATE_SCALE)
        mock.text(height, left + 6, top + 82)
        mock.icon("wind-" + side, left + 55, top + 77)
        mock.rating(count, left + 6, top + 116, 16, 16)
        if index > 6:
            mock.icon("forecast-uncertain", left + 70, top + 7, 16)
    mock.frame("focus", 50 + 5 * 109 - 8, 414, DAY_WIDTH + 16, DAY_HEIGHT + 16)
    mock.frame("panel-inset", 40, 584, 1200, 44)
    mock.icon("day-leave", 52, 590)
    mock.text("Wednesday 17: on leave. Swell 2.4 m, 15 s, wind offshore", 94, 595)
    mock.button("Take leave", 40, 640, 320)
    return mock.picture.convert("RGB")


def mock_character():
    """The character: what it is, what it can do today."""
    mock = Mock()
    mock.screen("character")
    mock.frame("title-bar", 40, 80, 1200, 40)
    mock.text("Noa", 60, 87, "w")
    mock.frame("panel-inset", 40, 136, 360, 480)
    portrait = ASSETS.enlarged(icon("character", 32).image(), 5)
    mock.picture.alpha_composite(portrait, (140, 196))
    for index, (name, text) in enumerate((("height", "1.78 m"), ("weight", "72 kg"))):
        mock.icon(name, 100, 400 + 60 * index)
        mock.text(text, 152, 405 + 60 * index)
    for index, (name, text, value, note) in enumerate((("level", "Level", 35, "Beginner"),
                                                       ("endurance", "Endurance", 60, "Fair"),
                                                       ("form", "Form today", 85, "Rested"))):
        top = 136 + 88 * index
        mock.frame("panel-inset", 416, top, 824, 80)
        mock.icon(name, 436, top + 24)
        mock.text(text, 484, top + 28)
        mock.picture.paste(COLORS["x"] + (255,), (676, top + 28, 1052, top + 52))
        mock.picture.paste(COLORS["L"] + (255,), (678, top + 30, 1050, top + 50))
        mock.picture.paste(COLORS["t"] + (255,), (678, top + 30, 678 + 372 * value // 100, top + 50))
        mock.text(note, 1076, top + 28)
    for index, (name, text, value) in enumerate((("money", "Money", "420"), ("leave-days", "Leave left", "18 days"),
                                                 ("day-free", "Today", "Free day"))):
        top = 408 + 72 * index
        mock.frame("panel-inset", 416, top, 824, 64)
        mock.icon(name, 436, top + 16)
        mock.text(text, 484, top + 21)
        mock.text(value, 676, top + 21)
    return mock.picture.convert("RGB")


def mock_equipment():
    """The equipment: the boards and the wetsuits, those owned roped, the ones chosen ticked."""
    mock = Mock()
    mock.screen("equipment")
    mock.frame("title-bar", 40, 80, 1200, 40)
    mock.text("Boards", 60, 87, "w")
    for index, name in enumerate(BOARDS):
        left, owned = 44 + index * 133, name in ("fish", "longboard", "soft-top")
        ground = "panel-selected" if name == "fish" else "button" if owned else "button-disabled"
        mock.frame(ground, left, 128, 128, 172)
        mock.cell("boards", f"board-{name}-{'plastic' if name == SOFT_BOARD else 'fiberglass'}-red", left + 40, 142,
                  not owned)
        if owned:
            mock.frame("owned", left, 128, 128, 172)
        if name == "fish":
            mock.icon("chosen", left + 90, 262)
    mock.frame("panel-inset", 40, 308, 1200, 44)
    mock.text("Fish, 5'6\". Fast in small and weak waves.", 60, 319)
    mock.frame("title-bar", 40, 368, 1200, 40)
    mock.text("Wetsuits", 60, 375, "w")
    for index, name in enumerate(SUITS):
        left, owned = 44 + index * 164, name in ("3-2", "4-3")
        ground = "panel-selected" if name == "4-3" else "button" if owned else "button-disabled"
        mock.frame(ground, left, 416, 156, 128)
        mock.cell("gear", f"suit-{name}-black", left + 46, 442, not owned)
        if owned:
            mock.frame("owned", left, 416, 156, 128)
        if name == "4-3":
            mock.icon("chosen", left + 118, 506)
    mock.frame("panel-inset", 704, 416, 536, 128)
    mock.icon("water-temperature", 724, 432)
    mock.text("Water 15\u00ba: 4/3 mm advised", 772, 437)
    mock.text("A thicker suit is warmer", 724, 474)
    mock.text("but costs more energy.", 724, 502)
    mock.frame("panel-inset", 40, 560, 1200, 64)
    mock.text("Chosen: fish, 4/3 mm", 60, 581)
    return mock.picture.convert("RGB")


def preview(folder):
    """Writes the review pictures: the sheets with the names of their cells, then the mock screens."""
    ASSETS.save(preview_frames(), folder / "frames.png")
    ASSETS.save(preview_dates(), folder / "days-dates.png")
    for name, columns in (("icons-16", 6), ("icons-32", 6), ("days", 4), ("tabs", 4), ("boards", 12),
                          ("gear", 12), ("clock", 5), ("rings", 15), ("compass", 4), ("compass-marks", 16)):
        ASSETS.save(preview_sheet(name, columns), folder / f"{name}.png")
    for name, draw in (("menu", mock_menu), ("calendar", mock_calendar), ("character", mock_character),
                       ("equipment", mock_equipment)):
        ASSETS.save(draw(), folder / f"mock-{name}.png")


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the images of the menu and of the preparation screens.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write review pictures only")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(OUTPUTS) + 1} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        preview(options.preview)
        return 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
