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

One pixel of the interface is 2 pixels of the logical frame, 3 on a 1080p display: the frames, the clock and the pieces
of gear-large.png are drawn at scale 2, the scale of the theme and of the texts, and every picture drawn at scale 1
already has its pixels twice as large in its file. Only the small icons that need more detail than 8 by 8 of them, the
warning first, are finer. What makes a picture clean, that scripts/test_generate_ui.py checks:
    - an outline is one pixel wide all along and all around: the parts of an icon are 1 pixel apart, or 3 at least;
    - what is round is the pixels whose middle is in a circle, and its steps are in order: disc, even_steps;
    - what turns is drawn again at each step and never turned as an image: its first eighth of a turn from its geometry,
      then the same pixels mirrored and turned by quarters: turned;
    - a color is plain, with one shade and one light at most. No gradient, no partly transparent pixel, no smoothing.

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
    icons-16.png, icons-32.png   8 columns by 10 rows of 16 or 32 pixels, the names in ICON_ROWS, drawn 14 by 14 and
                   their outline around. Those of SMALL_DRAWINGS and the arrows have their own small drawing. A new icon
                   goes after the last one, so that the others keep their numbers; the cells left in the last row are
                   empty and have no name. The sign of a gear refused is warning, that of a forecast less sure is
                   forecast-uncertain. Those of the session: energy, dive under a wave, bail for a board thrown
                   away, paddle for the sprint, leave to end it. The last three are over columns of the calendar:
                   swell-direction, session (possible or not), rating. Those of the log: log, record for the best
                   session of something, waves for those caught, ride-length, ride-time, water-time, wave-average,
                   manoeuvre, wave-largest. That of the quick session: sky, a sun behind a cloud. Those of
                   the options: sound, language, timing for the aid of the timed actions. Those of the session too:
                   pause, breath, bubbles of air, clock, a watch for the hour of the day, stopwatch for the time spent
                   in it, wind and wave for their size of the moment, compass
    days.png       4 columns by 5 rows of 92 by 140 pixels, a day of the calendar: the columns free, leave, work and
                   blocked; the rows plain, today, selected, today and selected, past. The game writes over it: the
                   weekday in the band (rows 0 to 27), the date on its left (rows 32 to 71), the surf under the line
                   (from row 76). The mark of the availability is drawn, at (54, 36): a date of two digits at 3 times
                   the size of the font, from column 6, ends 6 pixels before it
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
                   (suit-<thickness>-<color>), the waxes (wax-<water>) and the covers (cover-<kind>)
    gear-large.png 24 columns by 7 rows of 64 by 76 pixels, the same pieces but the boards, with twice the detail, for
                   the game to draw them at scale 2 where there is room
    clock.png      3 columns of 160 by 160 pixels, the clock of the day that passes, drawn at scale 2: its face, the sea
                   in its lower part, then the sun and the moon
    clock-hands.png  15 columns by 8 rows of 128 by 128 pixels, its hands, drawn at scale 2: hour-0 to hour-59, a board,
                   then minute-0 to minute-59, by the 60ths of a turn clockwise from noon, about the middle of the cell
    rings.png      15 columns by 15 rows of 72 by 72 pixels, the parts of a round gauge of the session, each at its
                   place in the cell: its ground, then in white, for the game to tint, arc-1 to arc-70 for the first
                   steps of its ring, clockwise from the lower left, notch-0 to notch-70 for a mark at a step, rate-1 to
                   rate-5 for the marks of the presses inside of it, and cursor-0 to cursor-70, in its colors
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

    def rows(self):
        """The rows of letters, a dot for nothing."""
        return ["".join(self.get(x, y) or "." for x in range(self.width)) for y in range(self.height)]

    def paste(self, other, left, top):
        """Draws another canvas."""
        for (x, y), letter in other.cells.items():
            self.set(left + x, top + y, letter)

    def moved(self, place):
        """The same picture, each pixel where a function puts it."""
        result = Canvas(self.width, self.height)
        result.cells = {place(x, y): letter for (x, y), letter in self.cells.items()}
        return result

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
    """Four planks of driftwood nailed over each other around the sand, those of the top and of the bottom over the two
    others."""
    size, wide = 24, 6
    canvas = Canvas(size, size)
    canvas.box(0, 0, size, size, "l")
    canvas.box(wide, wide, size - 2 * wide, 1, "L")
    plank = "xFEEfx"
    for left in (0, size - wide):
        for x, letter in enumerate(plank):
            canvas.box(left + x, 0, 1, size, letter)
    for top in (0, size - wide):
        for y, letter in enumerate(plank):
            canvas.box(0, top + y, size, 1, letter)
        canvas.box(0, top, 1, wide, "x")
        canvas.box(size - 1, top, 1, wide, "x")
        for left in (2, size - 4):
            canvas.box(left, top + 2, 2, 2, "x")
            canvas.set(left, top + 2, "N")
    cut(canvas, (1,))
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
        canvas = Canvas(size, size)
        canvas.box(0, 0, size, size, "k")
        canvas.box(1, 1, size - 2, size - 2, "b")
        for y, letter in ((1, "B"), (12, "t"), (13, "w"), (14, "T")):
            canvas.box(1, y, size - 2, 1, letter)
        cut(canvas, (1,))
    elif name == "button":
        canvas = rings(size, "xSFF", "xeEF", "xFFF", "F")
        canvas.box(1, size - 3, size - 2, 1, "E")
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
            canvas.stamp((".xxx.", "xSSdx", "xSSdx", "xddex", ".xxx."), x, y)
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
# The drawings, 14 by 14 pixels, in the letters of COLORS. The outline is added around them, one pixel everywhere: two
# parts are one pixel apart, or three and more, never two.
DRAWINGS = {
    "swell-height": """
...wwwww....r.
..wwwwwww..rrr
.wwwBBwww...r.
.wwBBB..w...r.
wwBBB...w...r.
wBBBB.......r.
wBBB........r.
BBBB........r.
BBBB........r.
BBBBB......rrr
BBBBBB......r.
BBBBBBBB......
BBBBBBBBBBBBBB
cccccccccccccc
""",
    "swell-period": """
.....wwww.....
...wwwwwwww...
...wwwkwwww...
..wwwwkwwwww..
..wwwwkwwwww..
..wwwwkkkwww..
..wwwwwwwwww..
...wwwwwwww...
...wwwwwwww...
.....wwww.....
uuuu......uuuu
TTTTuuuuuuTTTT
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "air-temperature": """
..ww......o...
.wwww.........
.wrrw....yyy..
.wrrw..o.yyy.o
.wrrw....yyy..
.wrrw.........
.wrrw.....o...
.wrrw.........
.wrrw.........
wwrrww........
wrrrrw........
wrrrrw........
wwrrww........
.wwww.........
""",
    "water-temperature": """
..ww..........
.wwww.....T...
.wwww.....T...
.wwww....TTT..
.wwww....TTT..
.wBBw...uTTTt.
.wBBw...uTTTt.
.wBBw...uTTTt.
.wBBw....TTt..
wwBBww........
wBBBBw.uuuuuuu
wBBBBw.TTTTTTT
wwBBww.TTTTTTT
.wwww..ttttttt
""",
    "tide-high": """
...rr.........
...ww.........
...rr.........
uuuuuuuuuuuuuu
TTTTTTTTTTTTTT
TTTuuuTTTTTTTT
TTTTTTTTTuuuTT
TTTTTTTTTTTTTT
tttttttttttttt
tttttttttttttt
BBBBBBBBBBBBBB
BBBBBBBBBBBBBB
BBBBBBBBBBBBBB
BBBBBBBBBBBBBB
""",
    "tide-low": """
...rr.........
...rr.........
...ww.........
...ww.........
...rr.........
...rr.........
...ww.........
...ww.........
...rr.........
...rr.........
sssssssuuuuuuu
ssssssssTTTTTT
ssLssssssTTTTT
ssssssLssstttt
""",
    "tide-rising": """
..........r...
.........rrr..
...rr...rrrrr.
...rr..rrrrrrr
...ww....rrr..
...ww....rrr..
...rr....rrr..
...rr.........
uuuuuuuuuuuuuu
TTTTTTTTTTTTTT
TTTuuuTTTTTTTT
tttttttttttttt
tttttttttttttt
BBBBBBBBBBBBBB
""",
    "tide-falling": """
...ww....www..
...ww....www..
...rr....www..
...rr..wwwwwww
...ww...wwwww.
...ww....www..
...rr.....w...
...rr.........
ssssss........
sssssssuuuuuuu
ssssssssTTTTTT
ssLssssssTTTTT
sssssssssstttt
sssssLsssssttt
""",
    "wind-glassy": """
nN............
nNrrrr........
nNrrrrr.......
nNrrrrr.......
nNwwwww.......
nNwwwww.......
nNwwwww.......
nN.rrrr.......
nN.rrrr.......
nN.rrrr.......
nN.wwww.......
nN..ww........
nN............
nN............
""",
    "wind-light": """
nN............
nNrrr.........
nNrrrr........
nNrrrww.......
nN.rwwww......
nN..wwwrr.....
nN...wrrrr....
nN....rrrww...
nN.....rwwww..
nN......wwww..
nN.......ww...
nN............
nN............
nN............
""",
    "wind-moderate": """
nN............
nNrrr.........
nNrrrwww......
nNrrrwwwrrr...
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nN...wwwrrrwww
nN......rrrwww
nN............
nN............
nN............
nN............
nN............
nN............
""",
    "wind-strong": """
nN............
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nNrrrwwwrrrwww
nN............
nN.vvvvvvvvv..
nN............
nN...vvvvvvv..
nN............
nN............
nN............
nN............
""",
    "tide-coefficient": """
......yyyy....
....yyyyy.....
...yyyyy......
...yyyy.......
...yyyy.......
...yyyyy......
....yyyyy.....
......yyyy....
..............
..............
..............
uuuuuuuuuuuuuu
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "slot-dawn": """
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
pppppppppppppp
pppppppppppppp
pppppyyyyppppp
ooooyyyyyyoooo
oooyyyyyyyyooo
oooyyyyyyyyooo
BBBBBBBBBBBBBB
BBByyyyyyyyBBB
BBBBBBBBBBBBBB
BBBBByyyyBBBBB
BBBBBBBBBBBBBB
""",
    "slot-morning": """
vvvvvvvvvvvvvv
vvyyyyvvvvvvvv
vyyyyyyvvvvvvv
vyyyyyyvvvvvvv
vyyyyyyvvvwwvv
vyyyyyyvvwwwwv
vvyyyyvvvvvvvv
vvvvvvvvvvvvvv
vvvvvvvvvvvvvv
tttttttttttttt
tuuuuuuttttttt
tttttttttttttt
ttuuuutttttttt
tttttttttttttt
""",
    "slot-afternoon": """
TTTTTTyyTTTTTT
TTTyTTTTTTyTTT
TTTTTTyyTTTTTT
TTTTTyyyyTTTTT
TTyTTyyyyTTyTT
TTTTTyyyyTTTTT
TTTTTTyyTTTTTT
TTTyTTTTTTyTTT
TTTTTTyyTTTTTT
bbbbbbbbbbbbbb
bbbbuuuuuubbbb
bbbbbbbbbbbbbb
bbbbbuuuubbbbb
bbbbbbbbbbbbbb
""",
    "slot-evening": """
DDDDDDDDDDDDDD
DDwDDDDDDDDwDD
DDDDDDwDDDDDDD
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
PPPPPPPPPPPPPP
RRRRRRRRRRRRRR
RRRRRooooRRRRR
RRRRooooooRRRR
DDDDDDDDDDDDDD
DDDDooooooDDDD
DDDDDDDDDDDDDD
DDDDDooooDDDDD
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
...yyyyyyyo...
...yyyyyyoo...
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
.....wwww.....
...wwwwwwww...
..wwwkkkkwww..
.wwwkkwwkkwww.
.wwwwwwwkkwww.
wwwwwwwkkwwwww
wwwwwwkkwwwwww
wwwwwwkkwwwwww
wwwwwwwwwwwwww
.wwwwwkkwwwwv.
.wwwwwkkwwwwv.
..wwwwwwwwvv..
...wwwwvvvv...
.....vvvv.....
""",
    "chosen": """
.....tttt.....
...tttttttt...
..tttttttttt..
.tttttttttttt.
.tttttttttwtt.
tttttttttwwttt
ttttttttwwtttt
tttwtttwwttttt
tttwwtwwtttttt
.tttwwwtttttt.
.ttttwttttttt.
..tttttttttt..
...tttttttt...
.....tttt.....
""",
    "level": """
.....hhhh.....
.....hhhh.....
.....iiii.....
.i...iiii...i.
.ii..rrrr..ii.
..iirrrrrrii..
....rrrrrr....
.....rrrr.....
....MMMMMM....
...MMMMMMMM...
...ii....ii...
yyyyyyyyyyyyyy
.yyyyyyyyyyyy.
...oooooooo...
""",
    "endurance": """
..............
..rrr....rrr..
.rrrrr..rrrrr.
rrrrrrrrrrrrrr
rrrrrwrrrrrrrr
rrrrwrwrrrrrrr
wwwwrrrwrwwwww
.rrrrrrrwrrrR.
..rrrrrrrrRR..
...rrrrrrRR...
....rrrrRR....
.....rrRR.....
......RR......
..............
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
yyykkkkkkkkyyy
.yykwwwwwwkyy.
.yyykkkkkkyyo.
..yyyyyyyyoo..
...yyyyoooo...
.....oooo.....
""",
    "money": """
..............
........yyyyy.
.......yyyyyyy
.......ooooooo
.......yyyyyyy
.yyyy..ooooooo
yyyyyy.yyyyyyy
oooooo.ooooooo
yyyyyy.yyyyyyy
oooooo.ooooooo
yyyyyy.yyyyyyy
oooooo.ooooooo
yyyyyy.yyyyyyy
oooooo.ooooooo
""",
    "leave-days": """
..nn......nn..
rrnnrrrrrrnnrr
rrrrrrrrrrrrrr
wwwwwwwwwwwwww
wwwGGGwwGGGwww
wwGGGGGGGGGGww
wwGwwGGGGwwGww
wwwwGwHHwGwwww
wwwwwwHHwwwwww
wwwwwwHHwwwwww
wwwwwwHHwwwwww
wwwyyyyyyyywww
wwyyyyyyyyyyww
wwwwwwwwwwwwww
""",
    "height": """
...hhh....yyyy
..hhhhh...yyoo
..iiiii...yyyy
...iii....yyyy
.rrrrrrr..yyoo
rrrrrrrrr.yyyy
r.rrrrr.r.yyyy
r.rrrrr.r.yyoo
i.MMMMM.i.yyyy
..MMMMM...yyyy
..MM.MM...yyoo
..MM.MM...yyyy
..MM.MM...yyyy
..hh.hh...yyoo
""",
    "weight": """
.....nnnn.....
....nn..nn....
....nnnnnn....
..NNnnnnnnnn..
..NNnnnnnnnn..
..Nnnnnnnnnn..
.NNnwnwnwwwnn.
.Nnnwnwnwnnnn.
.Nnnwwnnwnwnn.
.Nnnwnwnwnwnn.
NNnnwnwnwwwnnn
Nnnnnnnnnnnnnn
nnnnnnnnnnnnnn
nnnnnnnnnnnnnn
""",
    "previous": """
..............
..........MM..
........MMMM..
......MMMMMM..
....MMMMMMMM..
..MMMMMMMMMM..
MMMMMMMMMMMM..
MMMMMMMMMMMM..
..MMMMMMMMMM..
....MMMMMMMM..
......MMMMMM..
........MMMM..
..........MM..
..............
""",
    "character": """
....hhhhhh....
...hhhhhhhh...
..hhhhhhhhhh..
..hhiiiiiihh..
..hiiiiiiiih..
..iikiiiikii..
..iikiiiikii..
..iiiiiiiiii..
...iiikkiii...
....iiiiii....
..rrriiiirrr..
.rrrrriirrrrr.
rrrrrrrrrrrrrr
rrrrrrrrrrrrrr
""",
    "calendar": """
..nn......nn..
rrnnrrrrrrnnrr
rrrrrrrrrrrrrr
wwwwwwwwwwwwww
wMMwMMwwMMwMMw
wMMwMMwwMMwMMw
wwwwwwwwwwwwww
wMMwttwwMMwMMw
wMMwttwwMMwMMw
wwwwwwwwwwwwww
wMMwMMwwMMwMMw
wMMwMMwwMMwMMw
wwwwwwwwwwwwww
vvvvvvvvvvvvvv
""",
    "equipment": """
.S.....KtK....
rSr..KKKtKKK..
rSr.KKKKtKKKK.
rSr.KKKKtKKKK.
rSr.K.KKtKK.K.
rSr.K.KKtKK.K.
rSr.K.KKKKK.K.
rSr.t.KKKKK.t.
rSr...KKKKK...
rSr...KK.KK...
rSr...KK.KK...
rSr...KK.KK...
rSr...KK.KK...
.S....tt.tt...
""",
    "day-free": """
....rSr.......
....rSr.......
...rrSrr......
...rrSrr......
...rrSrr......
...rrSrr..uuu.
...rrSrr.uTTTu
...rrSrr.TTTTT
...rrSrr.TTTTT
...rrSrr.ttttt
sssrrSrrssssss
ssssrSrsssssss
ssssssssssssss
ssssssssssssss
""",
    "day-leave": """
...GGG..GGG...
..GGGGGGGGGG..
.GGgGGGGGGgGG.
.Gg.gGGGGg.gG.
.g..GgHHgG..g.
....G.HH.G....
....g.HH.g....
......HH......
......HH......
......HH......
....ssssss....
..ssssssssss..
ssssssssssssss
uuuuuuuuuuuuuu
""",
    "day-work": """
.....hhhh.....
....hh..hh....
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHyyHHHHHH
hhhhhhyyhhhhhh
HHHHHHyyHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
HHHHHHHHHHHHHH
hhhhhhhhhhhhhh
""",
    "day-blocked": """
.....rrrr.....
...rrrrrrrr...
..rrrrrrrrrr..
.rrrrrrrrrrrr.
.rrrrrrrrrrrr.
rrwwwwwwwwwwrr
rrwwwwwwwwwwrr
rrwwwwwwwwwwrr
rrwwwwwwwwwwrr
.rrrrrrrrrrrR.
.rrrrrrrrrrrR.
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
....yykkyy....
...yyykkyyy...
...yyykkyyy...
..yyyykkyyyy..
..yyyyyyyyyy..
.yyyyykkyyyyy.
.yyyyykkyyyyy.
yyyyyyyyyyyyyy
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
uuuurrrrrruuuu
TTTTvvvvvvTTTT
TTTTvvvaaaTTTT
TTTTvvvvvvTTTT
ttttvvvvaatttt
ttttvvvvvvtttt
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
......yyyo....
.....yyyo.....
.....yyo......
....yyo.......
....yo........
...yo.........
""",
    "paddle": """
......ww......
.....wwww.....
....wwwwww....
...wwwwwwww...
..wwww..wwww..
.wwww.uu.wwww.
.www.uuuu.www.
.ww.uuuuuu.ww.
.w.uuuuuuuu.w.
..uuuu..uuuu..
.uuuu....uuuu.
.uuu......uuu.
.uu........uu.
.u..........u.
""",
    "swell-direction": """
wwwwwwwwwwwwww
wwTTwwwwwwTTww
TTTTTTTTTTTTTT
tttttttttttttt
..............
.....rrrr.....
.....rrrr.....
.....rrrr.....
.....rrrr.....
.rrrrrrrrrrrr.
..rrrrrrrrrr..
...rrrrrrrr...
....rrrrrr....
.....rrrr.....
""",
    "session": """
...nnnnnnnn...
...nnnrrnnn...
...nnrrrrnn...
...nnrrrrnn...
...nnnrrnnn...
...nnnyynnn...
...nnyyyynn...
...nnyyyynn...
...nnnyynnn...
...nnnjjnnn...
...nnjjjjnn...
...nnjjjjnn...
...nnnjjnnn...
...nnnnnnnn...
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
..yyyyyyyyyy..
.yyyyy..yyyyy.
.yyy......yyy.
.y..........y.
""",
    "log": """
hhHHHHHHHHHHHH
hhHwwwwwwrrwwH
hhHwttttwrrwwH
hhHwwwwwwrrwwH
hhHwttttwrrwwH
hhHwwwwwwwwwwH
hhHwttttttttwH
hhHwwwwwwwwwwH
hhHwttttttttwH
hhHwwwwwwwwwwH
hhHwttttttttwH
hhHwwwwwwwwwwH
hhHvvvvvvvvvvH
hhHHHHHHHHHHHH
""",
    "record": """
..yyyyyyyyyy..
yyyyyyyyyyyyyy
y.yywyyyyyoy.y
y.yywyyyyyoy.y
y.yywyyyyyoy.y
yyyywyyyyyoyyy
...yyyyyyyy...
....yyyyyy....
.....yyyy.....
......yy......
......yy......
....yyyyyy....
...nnnnnnnn...
...nnnnnnnn...
""",
    "waves": """
......hh......
......ii......
...iirrrrii...
..ii.rrrr.ii..
.....rrrr.....
.....rrrr.....
....bbbbbb....
....bb..bb....
.yyyyyyyyyyyy.
..oooooooooo..
wwwwwwwwwwwwww
wwTTwwwwwwTTww
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "ride-length": """
...r......r...
..rr......rr..
.rrrrrrrrrrrr.
rrrrrrrrrrrrrr
rrrrrrrrrrrrrr
.rrrrrrrrrrrr.
..rr......rr..
...r......r...
..............
wwwwwwwwwwwwww
wwTTwwwwwwTTww
TTTTTTTTTTTTTT
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "ride-time": """
....rrrrrr....
......rr......
.....rrrr...r.
...rrwwwwrr..r
..rwwwwwwwwr..
..rwwwkwwwwr..
.rwwwwkwwwwwr.
.rwwwwkwwwwwr.
.rwwwwkkkwwwr.
.rwwwwwwwwwwr.
..rwwwwwwwwr..
..rwwwwwwwwr..
...rrwwwwrr...
.....rrrr.....
""",
    "water-time": """
.nnnnnnnnnnnn.
.nnnnnnnnnnnn.
..wTTTTTTTTw..
..wTTTTTTTTw..
...wTTTTTTw...
....wTTTTw....
.....wTTw.....
.....wTTw.....
....wwTTww....
...wwwTTwww...
..wwttttttww..
..wttttttttw..
.nnnnnnnnnnnn.
.nnnnnnnnnnnn.
""",
    "wave-average": """
....wwwwww....
..wwwwwwwwww..
.wwwTTTwwwwww.
.wwTTT...wwww.
wwTTT......www
wwTT........w.
wTTT..........
rrrrrrrrrrrrrr
rrrrrrrrrrrrrr
wTTT..........
TTTTT.........
TTTTTT........
tttttttttttttt
tttttttttttttt
""",
    "manoeuvre": """
...yyyyyyy....
..yyyyyyyyy...
.yyyy...yyyy..
.yyy.....yyy..
.yyy...yyyyyyy
.yyy....yyyyy.
.yyy.....yyy..
.yyy......y...
.yyy..........
.yyy..........
wwwwwwwwwwwwww
wwTTwwwwwwTTww
TTTTTTTTTTTTTT
tttttttttttttt
""",
    "wave-largest": """
....wwwwww....
..wwwwwwwwww..
.wwwTTTwwwwww.
.wwTTT...wwww.
wwTTT......www
wwTT........w.
wTTT..........
wTTT...y..y..y
wTTT...yyyyyyy
TTTT...yyyyyyy
TTTTT..ooooooo
TTTTTT........
tttttttttttttt
tttttttttttttt
""",
    "sky": """
....yy........
.y......y.....
...yyyy.......
..yyyyyy......
y.yyyyyy.www..
y.yyyyy.wwwww.
..yyyy.wwwwwww
...yy.wwwwwwww
.y..wwwwwwwwww
...wwwwwwwwwww
...wwwwwwwwwww
...vvvvvvvvvvv
....vvvvvvvvv.
..............
""",
    "sound": """
..............
.....y........
....yy...t....
...yyy....t...
yyyyyy.....t..
yyyyyy.t...t..
yyyyyy.t...t..
yyyyyy.t...t..
yyyyyy.t...t..
oooooo.....t..
...ooo....t...
....oo...t....
.....o........
..............
""",
    "language": """
.wwwwwwwwwwww.
wwwwwwwwwwwwww
wwwwwwbbwwwwww
wwwwwbbbbwwwww
wwwwbbwwbbwwww
wwwwbbwwbbwwww
wwwwbbbbbbwwww
wwwwbbwwbbwwww
wwwwbbwwbbwwww
wwwwwwwwwwwwww
.wwwwwwwwwwww.
..www.........
..ww..........
..w...........
""",
    "pause": """
..............
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.yyyy....yyyy.
.oooo....oooo.
..............
""",
    "timing": """
..............
......ww......
......ww......
......ww......
bbbtttwwtttbbb
bbbtttwwtttbbb
bbbtttwwtttbbb
bbbtttwwtttbbb
bbbtttwwtttbbb
bbbtttwwtttbbb
......ww......
......ww......
......ww......
..............
""",
    "breath": """
.........www..
........wuTTw.
....ww..wTTTw.
...wuTw.wTTTw.
...wTTw..www..
....ww........
..wwww........
.wuuTTw.......
wuuTTTTw..ww..
wuTTTTTw.wuTw.
wTTTTTTw.wTTw.
wTTTTTTw..ww..
.wTTTTw.......
..wwww........
""",
    "clock": """
....bbbbbb....
....bbbbbb....
.....yyyy.....
...yywwwwyy...
...ywwkwwwy...
..ywwwkwwwwy..
..ywwwkwwwwy..
..ywwwkkkwwy..
..ywwwwwwwwy..
...ywwwwwwy...
...yywwwwyy...
.....yyyy.....
....bbbbbb....
....bbbbbb....
""",
    "stopwatch": """
.....rrrr.....
......NN......
.....NNNN...r.
...NNwwwwNN..r
..NwwwwwwwwN..
..NwwwwwwrwN..
.NwwwwwwrwwwN.
.NwwwwwrwwwwN.
.NwwwwrwwwwwN.
.NwwwwwwwwwwN.
..NwwwwwwwwN..
..NwwwwwwwwN..
...NNwwwwNN...
.....NNNN.....
""",
    "wind": """
......yyyyy...
..........yy..
..........yy..
..........yy..
yyyyyyyyyyyy..
yyyyyyyyyyy...
..............
ooooooooooooo.
oooooooooooooo
............oo
............oo
............oo
........ooooo.
..............
""",
    "wave": """
....wwwwww....
..wwwwwwwwww..
.wwwuTTwwwwww.
.wwuTT...wwww.
wwuTT......www
wuTT........w.
uuTT..........
uTTt..........
uTTt..........
uTTtt.........
TTTttt........
TTTtttttttuuuu
tttttttttttttt
bbbbbbbbbbbbbb
""",
    "compass": """
.....wwww.....
...wwbbbbww...
..wbbbbbbbbw..
.wbbbbbbbyybw.
.wbbbbbyyyybw.
wbbbbbyyyyybbw
wbbbbwyyyybbbw
wbbbwwwwybbbbw
wbbwwwwwbbbbbw
.wbwwwwbbbbbw.
.wbwwbbbbbbbw.
..wbbbbbbbbw..
...wwbbbbww...
.....wwww.....
""",
}
# What some icons put an arrow on, that has its own outline: the coast, from the sea to the sand, the foam of a wave
# over the deep water, and an open door.
GROUNDS = {
    "coast": ("BBBBBBBBBBBBBB",) * 5 + ("TTTTTTTTTTTTTT",) * 2 + ("uuuuuuuuuuuuuu",) + ("ssssssssssssss",) * 6,
    "foam": ("..wwwwwwwwww..", ".wwwwwwwwwwww.") + ("wwwwwwwwwwwwww",) * 2 + ("TTwwwwTTwwwwTT",)
            + ("TTTTTTTTTTTTTT",) * 3 + ("bbbbbbbbbbbbbb",) * 6,
    "door": ("HHHHHHHHH.....",) + ("HbbbbbbbH.....",) * 12 + ("HHHHHHHHH.....",),
}
# The icons made of a ground and of an arrow: its color, the quarter turns from the one that points up, and its place.
ARROWED = {"wind-offshore": ("coast", "w", 0, (3, 2)), "wind-cross-shore": ("coast", "y", 1, (2, 3)),
           "wind-onshore": ("coast", "r", 2, (3, 2)), "dive": ("foam", "y", 2, (3, 2)),
           "leave": ("door", "y", 1, (3, 3))}
SHORT_ARROW = ("...##...", "..####..", ".######.", "########", "..####..", "..####..", "..####..", "..####..",
               "..####..", "..####..")
# The drawings of the small size the game shows, 6 by 6 pixels, twice as large as the others of that size so that their
# pixels are those of the texts: a rating, a doubt, a record and the arrows of the keys.
SMALL_DRAWINGS = {
    "rating-full": """
......
..yy..
.ywyy.
.yyyy.
..yy..
......
""",
    "rating-empty": """
......
..LL..
.LLLL.
.LLLL.
..LL..
......
""",
    "forecast-uncertain": """
.wwww.
ww..ww
...ww.
..ww..
......
..ww..
""",
    "record": """
yyyyyy
yyyyyy
.yyyy.
..yy..
..yy..
.nnnn.
""",
}
# The drawings that fill their square: their corners are rounded.
SCENES = ("tide-high", "wind-offshore", "wind-cross-shore", "wind-onshore", "slot-dawn", "slot-morning",
          "slot-afternoon", "slot-evening")


def quarter_turn(rows):
    """Rows of letters turned clockwise."""
    return ["".join(row[x] for row in reversed(rows)) for x in range(len(rows[0]))]


def arrow(size, slanted):
    """The arrow to the north, or the one to the north-east, in a square: a head with sides of 45 degrees and a shaft,
    the end of its tail in the shade. The second one is the same on both sides of its diagonal."""
    last = size - 1
    head, shaft, shade = (6, 2, 2) if size == 14 else (3, 1, 0)

    def letter(x, y):
        if slanted:
            # along the arrow and across it; 45 degrees, so whole numbers
            along, across = x - y, x + y - last
            if along >= size - 2 * (head - 1) and size == 14 or size < 14 and along >= 2:
                return "w"
            inside = abs(across) <= shaft and along >= -last + shaft + 1
            return "." if not inside else "v" if along < -last + shaft + 1 + 2 * shade else "w"
        away = abs(x + 0.5 - size / 2)
        if away < (y + 1 if y < head else shaft):
            return "v" if y > last - shade else "w"
        return "."

    return ["".join(letter(x, y) for x in range(size)) for y in range(size)]


def thrown_board():
    """The rows of the board thrown away: along the diagonal, the same on both sides of it but for its shade."""
    canvas = Canvas(14, 14)
    for y in range(14):
        for x in range(14):
            along, across = abs(x - y), x + y - 13
            if abs(across) <= min(3, 12 - along):
                canvas.set(x, y, "w" if across == 0 and along < 10 else "R" if across == 3 else "r")
    for x, y in ((1, 4), (2, 3), (3, 2), (4, 1), (9, 12), (10, 11), (11, 10), (12, 9)):
        canvas.set(x, y, "y")
    return canvas.rows()


def drawing(name, size=32):
    """The rows of an icon at a size, 14 for the large one."""
    if size == 16 and name in SMALL_DRAWINGS:
        return SMALL_DRAWINGS[name].split()
    if name in DRAWINGS:
        return DRAWINGS[name].split()
    if name == "next":
        return [row[::-1] for row in drawing("previous")]
    if name == "bail":
        return thrown_board()
    if name in ARROWED:
        ground, letter, turns, place = ARROWED[name]
        canvas, over, pointer = Canvas(14, 14), Canvas(14, 14), SHORT_ARROW
        canvas.stamp(GROUNDS[ground], 0, 0)
        for _ in range(turns):
            pointer = quarter_turn(pointer)
        over.stamp([row.replace("#", letter) for row in pointer], *place)
        over.outline()
        canvas.paste(over, 0, 0)
        return canvas.rows()
    turns, start = divmod(ICON_ROWS[1].index(name), 2)
    rows = arrow(6 if size == 16 else 14, start == 1)
    for _ in range(turns):
        rows = quarter_turn(rows)
    return rows


def icon(name, size):
    """An icon, its outline of one pixel around it: a pixel of the drawing is two of the large size, and of the small
    one for the drawings of 6 pixels. The others of the small size, that the game does not show, are half the large
    ones."""
    rows = drawing(name, size)
    canvas = Canvas(len(rows[0]), len(rows))
    canvas.stamp(rows, 0, 0)
    if name in SCENES:
        for x in (0, canvas.width - 1):
            for y in (0, canvas.height - 1):
                canvas.set(x, y, None)
    whole = Canvas(canvas.width + 2, canvas.height + 2)
    whole.paste(canvas, 1, 1)
    whole.outline()
    return whole if whole.width == size else whole.doubled()


def icons(size):
    """The sheet of the icons at a size."""
    sheet = Canvas(ICON_COLUMNS * size, len(ICON_ROWS) * size)
    for index, name in enumerate(ICONS):
        sheet.paste(icon(name, size), index % ICON_COLUMNS * size, index // ICON_COLUMNS * size)
    return sheet


# ---------------------------------------------------------------------------------------------------------- days

DAY_WIDTH, DAY_HEIGHT, DAY_BAND, DAY_LINE, DAY_MARK = 92, 140, 28, 74, (54, 36)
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
        # a yellow line under the band, and a corner of the same color over its end
        canvas.box(1, band, width - 2, 2, "y")
        for y in range(8):
            canvas.box(width - 2 - y, band - 8 + y, y + 1, 1, "y")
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
        # the grain of the wood, clear of the icon and of the text, then the shadow of the panel
        for y in (top + 3, height - 4):
            x = rng.between(TAB_TEXT // 2, TAB_TEXT // 2 + 18)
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

BOARD_WIDTH, BOARD_HEIGHT, BOARD_THIN = 48, 144, 0.3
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


def small_stuff_letter(material, color, x, y, level):
    """The same for a small board, that has no room for planks: a few marks of the grain or of the dots."""
    if material == "wood" and level == 1:
        return tone("wood", 0 if (y + 5 * x) % 16 < 3 else 1)
    if material == "plastic" and level == 1:
        return tone(color, 0 if y % 4 == 0 and (x + y // 4) % 2 == 0 else 1)
    return stuff_letter(material, color, x, y, level)


def stuff_letter(material, color, x, y, level=1):
    """The letter of the ground of a piece at a pixel, as its material looks: smooth for fiber glass, dotted for
    plastic, in planks for wood, woven for carbon fiber. The color is then left to its bands."""
    if material == "wood":
        if x % 4 == 0 or level == 2:
            return tone("wood", 2)
        plank = x // 4
        return tone("wood", 0 if (y + 5 * plank) % 12 < 3 and x % 4 == 1 + plank % 2 else 1)
    if material == "carbon":
        return tone("carbon", 2 if level == 2 else (x // 2 + y // 2) % 2)
    if material == "plastic":
        return tone(color, 0 if x % 4 == 2 and (y + x // 2) % 4 == 0 and level == 1 else level)
    return tone(color, level)


def even_steps(insets):
    """The same slope with its steps in order, the shortest first: how far a side is from the straight at each row, that
    only gets nearer. A round side has no step longer than the next one."""
    lengths = sorted(insets.count(inset) for inset in range(min(insets), max(insets) + 1))
    result = []
    for inset, length in zip(range(max(insets), min(insets) - 1, -1), lengths):
        result += [inset] * length
    return result


def board_rows(name, divisor):
    """The rows of a board, the nose first: how many pixels are out of it on each side, and its width in all."""
    length, width, profile = BOARDS[name]
    tall, wide_part = round(length * 5 / (8 * divisor)), round(width * 5 / (8 * divisor))
    # a large one is a little on the thin side, for its nose to stay a point
    thin = BOARD_THIN if divisor == 1 else 0
    insets = [min((wide_part - 1) // 2, max(0, round(
        wide_part * (1 - breadth(profile, (y + 0.5) * 100 / tall) / 100) / 2 + thin))) for y in range(tall)]
    first = insets.index(0)
    last = tall - 1 - insets[::-1].index(0)
    return even_steps(insets[:first + 1])[:-1] + [0] * (last - first) + even_steps(insets[last:][::-1])[::-1], wide_part


def is_band(name, away, rail, at, small):
    """Tells if a pixel of a board is in its pattern, that tells its shape from the others: how many pixels it is from
    the middle and from the side, its place from the nose in hundredths, and if the board is a small one."""
    if name == "shortboard":
        return at < 14
    if name == "fish":
        return away < 1 or rail == (1 if small else 2)
    if name == "hybrid":
        return 30 < at < 35 or 38 < at < 41 or rail == 0
    if name == "funboard":
        return 60 < at < 78 or 81 < at < 85 or 53 < at < 57
    if name == "egg":
        return rail == (1 if small else 2)
    if name == "longboard":
        return 1 <= away < 2 if small else 2 <= away < 4
    if name == "gun":
        return 34 < at < 40 or 43 < at < 47 or away < 1
    if name == SOFT_BOARD:
        return rail == 0 or 70 < at < 73
    return away < 1 or 2 <= away < 3


def board_letter(name, material, color, spot, pixel):
    """The color of a pixel of a board: how many pixels it is from the middle and from the side, its place from the nose
    in hundredths, if it is on the right, and if the board is a small one; then its place in the board."""
    away, rail, at, right, small = spot
    if name in ("shortboard", SOFT_BOARD) and 80 < at < 95 and rail >= (1 if small else 2):
        # the pad of the back foot
        return "n" if pixel[1] % 2 else INK
    if is_band(name, away, rail, at, small):
        # a ground that has a color of its own leaves the one of the piece to the pattern
        return tone(color if material in ("wood", "carbon") else SECONDS[color], 1)
    if material in ("wood", "carbon") and rail == 0:
        return tone(color, 1)
    if material == "fiberglass" and away < 1 and name not in ("longboard", "egg"):
        return "d"
    if small:
        return small_stuff_letter(material, color, *pixel, 2 if rail < 1 and right else 1)
    if rail < 2 and right:
        return stuff_letter(material, color, *pixel, 2)
    return stuff_letter(material, color, *pixel, 0 if material == "fiberglass" and rail == 1 else 1)


def board(name, material, color, small=False):
    """A board from above, its nose at the top, at the scale of the shop or, small, at half of it."""
    canvas = Canvas(*(side // 2 for side in (GEAR_CELL if small else (BOARD_WIDTH, BOARD_HEIGHT))))
    rows, wide_part = board_rows(name, 2 if small else 1)
    left, top = (canvas.width - wide_part) // 2, (canvas.height - len(rows)) // 2
    for y, inset in enumerate(rows):
        at = (y + 0.5) * 100 / len(rows)
        notch = wide_part % 2 + 2 * (y - len(rows) + (3 if small else 5)) if name == "fish" else 0
        for x in range(inset, wide_part - inset):
            away = abs(2 * x + 1 - wide_part) // 2
            if 2 * away + wide_part % 2 < notch + 1 and notch > 0:
                continue
            spot = away, min(x, wide_part - 1 - x) - inset, at, 2 * x >= wide_part, small
            canvas.set(left + x, top + y, board_letter(name, material, color, spot, (x, y)))
    canvas.outline()
    return canvas.doubled()


def board_pieces():
    """The boards as they are sold: a shape, a material and a color."""
    return tuple((name, material, color) for name in BOARDS
                 for material in (("plastic",) if name == SOFT_BOARD else MATERIALS) for color in GEAR_COLORS)


# The small pictures of all the pieces: a box of the inventory holds one. The pieces that are not boards are drawn
# twice, for a box and for the shop, that shows them twice as large: a function that draws one takes its scale, 1 or 2,
# and gives a drawing of GEAR_CELL at half the size for the first, at the full size for the second.
GEAR_CELL = (64, 76)
# Each set of fins: the left, the base and the height of each one, in the small drawing.
FINS = {
    "single": ((6, 32, 24),),
    "twin": ((1, 28, 16), (16, 28, 16)),
    "thruster": ((1, 18, 14), (17, 18, 14), (9, 33, 16)),
    "quad": ((2, 16, 14), (17, 16, 14), (2, 34, 14), (17, 34, 14)),
}


def gear_canvas(scale):
    """An empty drawing of a piece at a scale."""
    return Canvas(GEAR_CELL[0] * scale // 2, GEAR_CELL[1] * scale // 2)


def fin(scale, height, material, color):
    """A fin seen from the side, swept back, the band of its base and its tip in its color, its outline around it."""
    height, width = height * scale, height * scale * 7 // 8
    canvas = Canvas(width + 4, height + 3)
    for row in range(height):
        rise = 1 - (row + 0.5) / height
        lead = round(width * 0.72 * rise ** 1.7)
        trail = round(width * (0.98 - 0.62 * rise * (1 - rise) - 0.02 * rise))
        for x in range(lead, trail):
            band = material in ("wood", "carbon") and (rise > 0.78 or rise < 0.22)
            shade = 2 if x >= trail - scale else 0 if x < lead + scale and material in ("fiberglass", "plastic") else 1
            canvas.set(1 + x, 1 + row, tone(color, 1) if band else stuff_letter(material, color, x, row, shade))
    canvas.box(1 + width // 6, 1 + height, width * 3 // 5, 1, INK)
    canvas.outline()
    return canvas


def fins(name, material, color, scale):
    """A set of fins, each with its own outline."""
    canvas = gear_canvas(scale)
    for left, base, height in FINS[name]:
        canvas.paste(fin(scale, height, material, color), left * scale - 1, (base - height) * scale - 1)
    return canvas


# Each leash: how thick its cord is in the small drawing and in the large one, the turns of its coil, and if its cuff
# has a second strap and its ends a swivel.
LEASHES = {"basic": ((1, 2), 2, False), "standard": ((2, 3), 2, False), "premium": ((2, 3), 3, True),
           "big-wave": ((3, 5), 2, True)}


def leash(name, color, scale):
    """A leash in a coil, its cuff at the bottom."""
    (*thicks,), turns, strong = LEASHES[name]
    thick, canvas = thicks[scale - 1], gear_canvas(scale)
    middle_x, middle_y, radius = 16 * scale, 12 * scale, 11 * scale
    for turn in range(turns):
        outer = radius - (thick + 1) * turn

        def inside(x, y, outer=outer):
            return outer - thick < math.hypot(x - middle_x, y - middle_y) <= outer

        fill(canvas, inside, tone(color, 1))
        # the light is up on the left, one pixel along the outside of the cord
        for x, y in [place for place in canvas.cells if inside(place[0] + 0.5, place[1] + 0.5)]:
            aside = x + 0.5 - middle_x + y + 0.5 - middle_y
            if thick > 1 and abs(aside) > radius and math.hypot(x + 0.5 - middle_x, y + 0.5 - middle_y) > outer - 1:
                canvas.set(x, y, tone(color, 0 if aside < 0 else 2))
    # the cord goes down to the cuff
    wide_part = 2 * ((thick + 1) // 2)
    canvas.box(middle_x - wide_part // 2, 23 * scale, wide_part, 4 * scale, tone(color, 1))
    if strong:
        canvas.box(middle_x - wide_part // 2 - 1, 24 * scale, wide_part + 2, scale + 1, "N")
        canvas.box(middle_x - wide_part // 2 - 1, 24 * scale, wide_part + 2, 1, "w")
    left, top, width, height = 6 * scale, 27 * scale, 20 * scale, 8 * scale
    canvas.box(left, top, width, height, tone(color, 1))
    canvas.box(left, top, width, 1, tone(color, 0))
    canvas.box(left, top + height - scale, width, scale, tone(color, 2))
    for place in (18, 9) if strong else (18,):
        canvas.box(place * scale, top, 4 * scale, height, "n")
        canvas.box(place * scale + 1, top + 1, 4 * scale - 2, height - 2, "N")
    for x in (left, left + width - 1):
        for y in (top, top + height - 1):
            canvas.set(x, y, None)
    canvas.outline()
    return canvas


# Each wax: its paper, the wax, and what its paper shows, small then large.
WAXES = {"cold": ("b", "v", "flake"), "cool": ("t", "w", "wave"), "warm": ("o", "s", "sun"),
         "tropical": ("r", "p", "palm")}
WAX_MARKS = {
    "flake": (("...w...", ".w.w.w.", "..www..", "wwwwwww", "..www..", ".w.w.w.", "...w..."),
              ("......w......", ".w...www...w.", ".ww...w...ww.", "..ww..w..ww..", "....w.w.w....", ".w...www...w.",
               "wwwwwwwwwwwww", ".w...www...w.", "....w.w.w....", "..ww..w..ww..", ".ww...w...ww.", ".w...www...w.",
               "......w......")),
    "wave": (("..www..", ".w...w.", "ww.....", "ww.....", "ww.....", "wwww..w", "wwwwwww"),
             ("....wwwwww...", "..wwwwwwwww..", ".wwww....www.", ".www......ww.", "www........w.", "www..........",
              "www..........", "www..........", "wwww.........", "wwwww.......w", "wwwwwww...www", "wwwwwwwwwwwww",
              "wwwwwwwwwwwww")),
    "sun": (("...w...", ".w...w.", "..www..", "w.www.w", "..www..", ".w...w.", "...w..."),
            ("......w......", ".w....w....w.", "..w.......w..", ".....www.....", "....wwwww....", "...wwwwwww...",
             "ww.wwwwwww.ww", "...wwwwwww...", "....wwwww....", ".....www.....", "..w.......w..", ".w....w....w.",
             "......w......")),
    "palm": ((".ww.ww.", "wwwwwww", "w..w..w", "...w...", "...w...", "...w...", ".wwwww."),
             ("...www.www...", "..wwwwwwwww..", ".ww.wwwww.ww.", ".w.ww.w.ww.w.", "...w..w..w...", "...w..w..w...",
              "......w......", "......w......", "......w......", "......w......", "....wwwww....", "..wwwwwwwww..",
              "wwwwwwwwwwwww")),
}


def wax(name, scale):
    """A bar of wax in its paper, a corner of it out."""
    paper, bar, mark = WAXES[name]
    canvas = gear_canvas(scale)
    left, top, width, height = 3 * scale, 9 * scale, 26 * scale, 20 * scale
    canvas.box(left, top, width, height, bar)
    # the lines of the bar, then the paper, torn at 45 degrees
    for y in range(top + 3 * scale, top + height, 3 * scale):
        canvas.box(left, y, width, 1, "L")
    for y in range(height):
        torn = max(0, 10 * scale - y)
        canvas.box(left + torn, top + y, width - torn, 1, paper)
        if torn:
            canvas.set(left + torn, top + y, "w")
    canvas.box(left, top + height - 3 * scale, width, 1, "w")
    canvas.stamp(WAX_MARKS[mark][scale - 1], left + (26 * scale - 7 * scale) // 2 + 3 * scale + scale // 2,
                 top + (17 * scale - 7 * scale) // 2)
    for x in (left, left + width - 1):
        for y in (top, top + height - 1):
            canvas.set(x, y, None)
    canvas.outline()
    return canvas


# Each cover: its half width in the small drawing, its cloth in the light, plain and in the shade, and what it has.
COVERS = {"sock": (6, ("w", "T", "t"), "stripes"), "day-bag": (7, ("W", "m", "N"), "zip"),
          "travel-bag": (8, ("N", "n", "K"), "wheels")}


def cover(name, scale):
    """A cover of a board, standing, the nose at the top."""
    wide_part, (light, plain, shade), detail = COVERS[name]
    canvas, middle, wide_part = gear_canvas(scale), 16 * scale, wide_part * scale
    top, tall, nose = 2 * scale, 33 * scale, 12 * scale
    insets = even_steps([round(wide_part * (1 - math.sqrt(1 - ((nose - y - 0.5) / nose) ** 2))) for y in range(nose)])
    for y in range(tall):
        half = wide_part - (min(insets[y], wide_part - 1) if y < nose else max(0, y - tall + scale + 1))
        for x in range(middle - half, middle + half):
            letter = shade if x >= middle + half - scale else light if x < middle - half + scale else plain
            if detail == "stripes":
                letter = shade if y // (2 * scale) % 2 else light
            canvas.set(x, top + y, letter)
    if detail == "stripes":
        canvas.box(middle - 4 * scale, top + tall - 2 * scale, 8 * scale, 2 * scale, "B")
    elif detail == "zip":
        for y in range(top + 3 * scale, top + tall - 2 * scale):
            canvas.box(middle - 1, y, 2, 1, "y" if y // scale % 2 else INK)
        canvas.box(middle - 4 * scale, 16 * scale, 8 * scale, 5 * scale, "B")
        canvas.box(middle - 3 * scale, 18 * scale, 6 * scale, scale, "w")
    else:
        for y in range(top + 5 * scale, top + tall - 4 * scale):
            canvas.box(middle - 5 * scale, y, scale, 1, "y" if y // scale % 2 else INK)
        canvas.box(middle - 2 * scale, 13 * scale, 6 * scale, 2 * scale, "o")
        canvas.box(middle - wide_part, 23 * scale, 2 * wide_part, 2 * scale, "o")
        for left in (middle - 6 * scale, middle + 3 * scale):
            canvas.box(left, top + tall, 3 * scale, scale, "x")
    canvas.outline()
    return canvas


# Each wetsuit: the panels of a black one, where its sleeves and its legs end in the small drawing, and if it has a
# hood. The marks on the thighs count its place among the four.
SUITS = {"2-2": ("u", 15, 30, False), "3-2": ("T", 26, 36, False), "4-3": ("r", 26, 36, False),
         "5-4": ("o", 26, 36, True)}
# The parts of a wetsuit in the small drawing: rows with the distances to the middle where the part starts and ends.
TORSO = ((5, 0, 3), (6, 0, 5), (8, 0, 7), (12, 0, 7), (17, 0, 5), (20, 0, 5), (24, 0, 7), (27, 0, 7))
SLEEVE = ((6, 4, 6), (8, 5, 8), (13, 7, 10), (26, 10, 13))
LEG = ((25, 0, 7), (27, 1, 7), (36, 2, 6))
# The figures of the thickness, small then large, with the strokes of the texts in both.
SUIT_FIGURES = (
    {"2": ("##.", "..#", ".#.", "#..", "###"), "3": ("##.", "..#", ".#.", "..#", "##."),
     "4": ("#.#", "#.#", "###", "..#", "..#"), "5": ("###", "#..", "##.", "..#", "##."),
     "-": (".#", ".#", "..", "#.", "#.")},
    {"2": (".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"),
     "3": (".###.", "#...#", "....#", "..##.", "....#", "#...#", ".###."),
     "4": ("...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."),
     "5": ("#####", "#....", "####.", "....#", "....#", "#...#", ".###."),
     "-": ("...#", "...#", "..#.", "..#.", ".#..", ".#..", "#...")})


def wide(points, y, scale):
    """The inner and the outer distances to the middle at a row of a drawing, from points of the small one; None out of
    them."""
    place = (y + 0.5) / scale
    for (y0, in0, out0), (y1, in1, out1) in zip(points, points[1:]):
        if y0 <= place < y1:
            part = (place - y0) / (y1 - y0)
            return round((in0 + (in1 - in0) * part) * scale), round((out0 + (out1 - out0) * part) * scale)
    return None


def wetsuit(name, color, scale):
    """A wetsuit laid flat, the thickness written on its chest."""
    mark, sleeve_end, leg_end, hood = SUITS[name]
    rubber = tone(color, 1)
    panel_color = mark if color == "black" else tone("black", 1)
    canvas, middle = gear_canvas(scale), 16 * scale

    def limb(points, end, trim):
        """A part drawn on its own, so that its outline tells it from the chest."""
        part = Canvas(canvas.width, canvas.height)
        for y in range(end * scale):
            row = wide(points, y, scale)
            for away in range(*(row or (0, 0))):
                paneled = y >= end * scale - trim or points is not SLEEVE and away >= row[1] - scale
                letter = panel_color if paneled else rubber
                part.set(middle + away, y, letter)
                part.set(middle - 1 - away, y, letter)
        part.outline()
        return part

    for points, end, trim in ((SLEEVE, sleeve_end, 2 * scale), (LEG, leg_end, 2 * scale), (TORSO, 27, 0)):
        canvas.paste(limb(points, end, trim), 0, 0)
    # the legs go on from the hips, and the neck is open
    for y in range(24 * scale, 27 * scale + 1):
        for away in range(wide(LEG, y, scale)[1] if y >= 25 * scale else 0):
            letter = panel_color if away >= wide(LEG, y, scale)[1] - scale else rubber
            canvas.set(middle + away, y, letter)
            canvas.set(middle - 1 - away, y, letter)
    if hood:
        head = Canvas(8 * scale + 2, 6 * scale + 2)
        disc(head, 4 * scale, rubber)
        disc(head, 2 * scale, INK)
        head.outline()
        canvas.paste(head, middle - 4 * scale - 1, 0)
        canvas.box(middle - 3 * scale, 5 * scale + 1, 6 * scale, scale, rubber)
    else:
        canvas.box(middle - 2 * scale, 5 * scale, 4 * scale, scale, INK)
    # the label, then the marks
    canvas.box(middle - 6 * scale, 10 * scale, 12 * scale, 7 * scale, "w")
    figures = [SUIT_FIGURES[scale - 1][character] for character in name]
    left = middle - (sum(len(figure[0]) for figure in figures) + 2) // 2
    for figure in figures:
        canvas.stamp([row.replace("#", INK) for row in figure], left, 13 * scale + scale // 2 - len(figure) // 2)
        left += len(figure[0]) + 1
    marks = "w" if color != "white" else tone("black", 1)
    for index in range(list(SUITS).index(name) + 1):
        for left in (middle + 2 * scale, middle - 5 * scale):
            canvas.box(left, (27 + 2 * index) * scale - (3 * scale if leg_end < 36 else 0), 3 * scale, scale, marks)
    return canvas


def suit_pieces():
    """The wetsuits as they are sold: a thickness and a color."""
    return tuple((name, color) for name in SUITS for color in GEAR_COLORS)


def piece_drawings():
    """How to draw each piece that is not a board at a scale, by the name the game makes from what it is: the kind, the
    model, then the material and the color of those made in several."""
    drawings = {f"fins-{name}-{material}-{color}": functools.partial(fins, name, material, color)
                for name in FINS for material in MATERIALS for color in GEAR_COLORS}
    drawings |= {f"leash-{name}-{color}": functools.partial(leash, name, color)
                 for name in LEASHES for color in GEAR_COLORS}
    drawings |= {f"suit-{name}-{color}": functools.partial(wetsuit, name, color) for name, color in suit_pieces()}
    drawings |= {f"wax-{name}": functools.partial(wax, name) for name in WAXES}
    return drawings | {f"cover-{name}": functools.partial(cover, name) for name in COVERS}


def gear_names():
    """The names of all the pieces, the boards first."""
    return tuple(f"board-{'-'.join(piece)}" for piece in board_pieces()) + tuple(piece_drawings())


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
    pictures = [board(*piece, small=True) for piece in board_pieces()]
    pictures += [draw(1).doubled() for draw in piece_drawings().values()]
    return laid(pictures, *GEAR_CELL, GEAR_COLUMNS)


def gear_large():
    """The sheet of the pieces that are not boards, that the game shows twice as large."""
    return laid((draw(2) for draw in piece_drawings().values()), *GEAR_CELL, GEAR_COLUMNS)


# ------------------------------------------------------------------------------------------------------- shapes

# What is round or turned is drawn at its own size, for each of its angles, and never turned nor made larger as a
# picture. The angles are in degrees, 0 to the top, clockwise. The middle of a pixel is half a pixel after its corner.


def fill(canvas, inside, letter):
    """Colors the pixels whose middle is inside a shape."""
    for y in range(canvas.height):
        for x in range(canvas.width):
            if inside(x + 0.5, y + 0.5):
                canvas.set(x, y, letter)


def disc(canvas, radius, letter):
    """Colors a disc about the middle of a canvas."""
    middle_x, middle_y = canvas.width / 2, canvas.height / 2
    fill(canvas, lambda x, y: (x - middle_x) ** 2 + (y - middle_y) ** 2 <= radius * radius, letter)


def polygon(canvas, points, letter):
    """Colors a polygon."""
    def inside(x, y):
        odd = False
        for (one_x, one_y), (two_x, two_y) in zip(points, points[1:] + points[:1]):
            if (one_y > y) != (two_y > y) and x < (two_x - one_x) * (y - one_y) / (two_y - one_y) + one_x:
                odd = not odd
        return odd

    fill(canvas, inside, letter)


def segment(canvas, start, end, width, letter):
    """Colors a straight line of a width: as many pixels in each of its columns, or in each of its rows when it is
    closer to the vertical, so its steps are even."""
    (x0, y0), (x1, y1) = start, end
    steep = abs(y1 - y0) >= abs(x1 - x0)
    thick = round(width * math.hypot(x1 - x0, y1 - y0) / max(abs(x1 - x0), abs(y1 - y0)))
    if steep:
        x0, y0, x1, y1 = y0, x0, y1, x1
    if x0 > x1:
        x0, y0, x1, y1 = x1, y1, x0, y0
    for along in range(math.floor(x0 + 0.5), math.floor(x1 + 0.5)):
        side = y0 + (y1 - y0) * (along + 0.5 - x0) / (x1 - x0)
        first = math.floor(side - thick / 2 + 0.5)
        for across in range(first, first + thick):
            canvas.set(*((across, along) if steep else (along, across)), letter)


def coming(points, angle, middle):
    """Points of a drawing that goes down, turned to go away from an angle, about the middle of a square canvas."""
    sine, cosine = math.sin(math.radians(angle)), math.cos(math.radians(angle))
    return [(middle + x * cosine - y * sine, middle + x * sine + y * cosine) for x, y in points]


def tidied(canvas):
    """The same picture without the pixels that stand out of an edge nor the holes of one pixel in an edge."""
    result = Canvas(canvas.width, canvas.height)
    for y in range(canvas.height):
        for x in range(canvas.width):
            own = canvas.get(x, y)
            near = [canvas.get(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]
            filled = [letter for letter in near if letter]
            if own and len(filled) > 1 or not own and len(filled) > 2:
                result.set(x, y, own or filled[0])
    return result


def turned(draw, step, steps):
    """What a function draws for an angle on a square canvas, at a step of a turn: drawn for the first eighth of the
    turn, then mirrored and turned by quarters, so that all the eighths are the same."""
    quarter = steps // 4
    turns, part = divmod(step, quarter)
    mirrored = 2 * part > quarter
    canvas = draw(360.0 * (quarter - part if mirrored else part) / steps)
    last = canvas.width - 1
    if 2 * part == quarter:
        # on the diagonal, only what is on both sides of it
        for x, y in [place for place in canvas.cells if (last - place[1], last - place[0]) not in canvas.cells]:
            canvas.set(x, y, None)
    if mirrored:
        canvas = canvas.moved(lambda x, y: (last - y, last - x))
    for _ in range(turns):
        canvas = canvas.moved(lambda x, y: (last - y, x))
    return canvas


# --------------------------------------------------------------------------------------------------------- clock

CLOCK_SIZE, CLOCK_RIM, CLOCK_DIAL = 160, 78, 68
CLOCK = ("face", "sun", "moon")
# The sea in the dial: the row of its foam under the middle, and the letters under it with their height.
CLOCK_SEA = ((26, "w", 2), (28, "u", 8), (36, "T", 12), (48, "t", 40))
# The hands: the size of a cell and the steps of a turn, those of the game (DayClock.HAND_STEPS).
HAND_SIZE, HAND_STEPS, HAND_COLUMNS = 128, 60, 15
HANDS = tuple(f"{hand}-{step}" for hand in ("hour", "minute") for step in range(HAND_STEPS))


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
        disc(canvas, radius, letter)
    clock_sea(canvas)
    for x, y, size in ((0, 58, 4), (29, 50, 2), (50, 29, 2)):
        clock_mark(canvas, x, y, size)
    return canvas


def hour_hand(angle):
    """The hand of the hours at an angle, a red board with a white stringer."""
    canvas, middle = Canvas(HAND_SIZE, HAND_SIZE), HAND_SIZE / 2
    side = [(0.0, -42.0), (2.6, -36.0), (4.4, -28.0), (5.0, -18.0), (5.0, -6.0), (4.0, 4.0), (2.6, 10.0)]
    polygon(canvas, coming(side + [(-x, y) for x, y in reversed(side)], angle, middle), "r")
    canvas = tidied(canvas)
    segment(canvas, *coming([(0.0, -37.0), (0.0, 7.0)], angle, middle), 2, "w")
    canvas.outline()
    return canvas


def minute_hand(angle):
    """The hand of the minutes at an angle, a thin iron one with its cap."""
    canvas, middle = Canvas(HAND_SIZE, HAND_SIZE), HAND_SIZE / 2
    segment(canvas, *coming([(0.0, -60.0), (0.0, 14.0)], angle, middle), 2, "M")
    disc(canvas, 5, "M")
    disc(canvas, 3, "y")
    canvas.outline()
    return canvas


def clock_sun():
    """The sun with its rays, in the middle of a cell."""
    canvas, middle = Canvas(CLOCK_SIZE, CLOCK_SIZE), CLOCK_SIZE // 2
    for turn_x, turn_y in ((0, -1), (1, 0), (0, 1), (-1, 0)):
        for away in range(14, 18):
            canvas.box(middle - 1 + turn_x * away, middle - 1 + turn_y * away, 2, 2, "o")
        for away in range(10, 13):
            canvas.box(middle - 1 + (turn_x - turn_y) * away, middle - 1 + (turn_x + turn_y) * away, 2, 2, "o")
    disc(canvas, 10, "o")
    disc(canvas, 9, "y")
    canvas.outline()
    return canvas


def clock_moon():
    """The moon, a crescent in the middle of a cell."""
    canvas, middle = Canvas(CLOCK_SIZE, CLOCK_SIZE), CLOCK_SIZE // 2
    disc(canvas, 12, "W")
    fill(canvas, lambda x, y: (x - middle - 6) ** 2 + (y - middle) ** 2 <= 100, None)
    canvas.outline()
    return canvas


def clock():
    """The sheet of the clock."""
    return laid((clock_face(), clock_sun(), clock_moon()), CLOCK_SIZE, CLOCK_SIZE, len(CLOCK))


def clock_hands():
    """The sheet of the hands of the clock, a cell for each step of their turn."""
    return laid((turned(draw, step, HAND_STEPS) for draw in (hour_hand, minute_hand) for step in range(HAND_STEPS)),
                HAND_SIZE, HAND_SIZE, HAND_COLUMNS)


# --------------------------------------------------------------------------------------------------------- rings

# The gauges of a session: the size of a cell, the radius of a gauge at half its size, the steps of its ring (those of
# the game, ScreenTuning.HUD_RING_STEPS), its first angle and the angle it covers, and the marks of the presses.
RING_SIZE, RING_RADIUS, RING_STEPS, RING_START, RING_LENGTH, RING_RATES = 72, 17, 70, -140.0, 280.0, 5
RINGS = (("ground",) + tuple(f"arc-{step}" for step in range(1, RING_STEPS + 1))
         + tuple(f"notch-{step}" for step in range(RING_STEPS + 1))
          + tuple(f"rate-{rate + 1}" for rate in range(RING_RATES))
         + tuple(f"cursor-{step}" for step in range(RING_STEPS + 1)))
RING_COLUMNS = 15


@functools.cache
def ring_places(inner, outer):
    """The pixels of the part of a ring that a gauge fills, in the order it fills them, by the angle from its start in
    degrees: the same on both sides, for the top is in its middle."""
    half, places = RING_SIZE / 4, []
    for y in range(RING_SIZE // 2):
        for x in range(RING_SIZE // 2):
            away = math.hypot(x + 0.5 - half, y + 0.5 - half)
            angle = math.degrees(math.atan2(x + 0.5 - half, half - y - 0.5)) - RING_START
            if inner < away <= outer and 0.0 <= angle <= RING_LENGTH:
                places.append((round(angle, 6), x, y))
    return sorted(places)


def ring_cell(name):
    """A part of a gauge, at its place in the cell. A step of an arc has as many pixels as the others: its end follows
    the radius, for the pixels come in the order of their angle."""
    canvas, radius = Canvas(RING_SIZE // 2, RING_SIZE // 2), RING_RADIUS
    kind, _, number = name.partition("-")
    angle = RING_START + RING_LENGTH * int(number or 0) / RING_STEPS
    if kind == "ground":
        for outer, letter in ((radius, INK), (radius - 1, "night"), (radius - 6, "b")):
            disc(canvas, outer, letter)
    elif kind == "arc":
        places = ring_places(radius - 5.0, radius - 2.0)
        for _, x, y in places[:len(places) * int(number) // RING_STEPS]:
            canvas.set(x, y, "white")
    elif kind == "notch":
        segment(canvas, *coming([(0.0, 0.5 - radius), (0.0, 6.0 - radius)], angle, RING_SIZE / 4), 2, "white")
    elif kind == "rate":
        for place, x, y in ring_places(radius - 9.0, radius - 7.0):
            if place // 57.0 < int(number) and place % 57.0 <= 52.0:
                canvas.set(x, y, "white")
    else:
        segment(canvas, *coming([(0.0, 1.0 - radius), (0.0, 6.0 - radius)], angle, RING_SIZE / 4), 2, "w")
        canvas.outline()
    return canvas.doubled()


def rings_sheet():
    """The sheet of the gauges."""
    return laid([ring_cell(name) for name in RINGS], RING_SIZE, RING_SIZE, RING_COLUMNS)


# ------------------------------------------------------------------------------------------------------- compass

# The dial: the size of its cell, its radius at half its size, and how far from its middle the parts of its ring end, up
# and down. The limits are those of the rules, 60 and 120 degrees from the ocean.
DIAL_SIZE, DIAL_RADIUS, DIAL_LIMIT = 136, 33, 14
DIALS = ("glassy", "offshore", "cross-shore", "onshore")
# The marks: the size of a cell and the directions, those of the game (HudCompass.STEPS).
MARK_SIZE, MARK_STEPS, MARK_COLUMNS = 64, 64, 16
MARKS = tuple(f"{kind}-{step}" for kind in ("wind", "waves") for step in range(MARK_STEPS))


def dial(side):
    """The dial, the part of its ring the wind comes from lit and thicker. The parts end along a row of pixels, 2 rows
    from each other."""
    canvas, radius, middle = Canvas(DIAL_SIZE // 2, DIAL_SIZE // 2), DIAL_RADIUS, DIAL_SIZE / 4
    for outer, letter in ((radius, INK), (radius - 1, "w"), (radius - 2, "night")):
        disc(canvas, outer, letter)

    def part(name, inner):
        def inside(x, y):
            up = middle - y
            high = name == "cross-shore" and abs(up) < DIAL_LIMIT - 1 or name != "cross-shore" and (
                up if name == "onshore" else -up) > DIAL_LIMIT + 1
            return high and inner < math.hypot(x - middle, up) <= radius - 3
        return inside

    for name in DIALS[1:]:
        lit = name == side
        fill(canvas, part(name, radius - (8 if lit else 6)), name if lit else name + "-dim")
    return canvas.doubled()


def wind_mark(angle):
    """The arrow of the wind that comes from an angle: its head where the wind goes."""
    canvas, middle = Canvas(MARK_SIZE // 2, MARK_SIZE // 2), MARK_SIZE / 4
    segment(canvas, *coming([(0.0, -10.0), (0.0, 4.0)], angle, middle), 3.6, "cross-shore")
    polygon(canvas, coming([(0.0, 10.4), (7.1, 1.2), (-7.1, 1.2)], angle, middle), "cross-shore")
    canvas = tidied(canvas)
    canvas.outline()
    return canvas.doubled()


def in_crest(from_x, from_y, angle, outer, x, y):
    """Tells if a point is in a crest that comes from an angle: a part of a ring about a point, by its outer radius."""
    away, aside = math.hypot(x - from_x, y - from_y), math.degrees(math.atan2(x - from_x, from_y - y)) - angle
    return outer - 3.0 < away <= outer and abs(aside % 360.0 - 180.0) <= 38.0


def waves_mark(angle):
    """Three crests that come from an angle one after the other, the first one the widest: parts of circles about a
    point on their way."""
    canvas, middle = Canvas(MARK_SIZE // 2, MARK_SIZE // 2), MARK_SIZE / 4
    (from_x, from_y), = coming([(0.0, -11.0)], angle, middle)

    for outer in (5.0, 11.0, 17.0):
        crest = Canvas(canvas.width, canvas.height)
        fill(crest, functools.partial(in_crest, from_x, from_y, angle, outer), "breeze")
        canvas.paste(tidied(crest), 0, 0)
    canvas.outline()
    return canvas.doubled()


def compass():
    """The sheet of the dials."""
    return laid([dial(side) for side in DIALS], DIAL_SIZE, DIAL_SIZE, len(DIALS))


def compass_marks():
    """The sheet of the marks of the compass."""
    return laid([turned(draw, step, MARK_STEPS) for draw in (wind_mark, waves_mark) for step in range(MARK_STEPS)],
                MARK_SIZE, MARK_SIZE, MARK_COLUMNS)


# ------------------------------------------------------------------------------------------------------- outputs

SHEETS = ("icons-16", "icons-32", "days", "tabs", "boards", "gear", "gear-large", "clock", "clock-hands", "rings",
          "compass",
          "compass-marks")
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
        return GEAR_CELL, GEAR_COLUMNS, gear_names()
    if name == "gear-large":
        return GEAR_CELL, GEAR_COLUMNS, tuple(piece_drawings())
    if name == "clock":
        return (CLOCK_SIZE, CLOCK_SIZE), len(CLOCK), CLOCK
    if name == "clock-hands":
        return (HAND_SIZE, HAND_SIZE), HAND_COLUMNS, HANDS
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
    return {"days": days, "tabs": tabs, "boards": boards, "gear": gear, "gear-large": gear_large,
            "clock": clock, "clock-hands": clock_hands, "rings": rings_sheet, "compass": compass,
            "compass-marks": compass_marks}[name]()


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
                          ("gear", 12), ("gear-large", 12), ("clock", 3), ("clock-hands", 15),
                          ("rings", 15), ("compass", 4), ("compass-marks", 16)):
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
