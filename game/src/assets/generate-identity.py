#!/usr/bin/env python3
"""Generates the identity of Swell Window: the emblem, the titles, the badge and the icons of both launchers.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-identity.py                     write the files at their places
    python3 -I game/src/assets/generate-identity.py --check             check them: same twice, and as committed
    python3 -I game/src/assets/generate-identity.py --preview <folder>  write sheet-final.png, all of it on one picture
    python3 -I game/src/assets/generate-identity.py --output <folder>   write them under another root

Everything is drawn here, with no random number: no font file, no third-party material, no generative model, so the
images share the license of the repository. The colors are those of the beach and of the surfer (PALETTES and
SURFER_COLORS of generate-assets.py, loaded from its path), two excepted, EXTRA_COLORS, that generate-ui.py has too. A
shape is the set of the pixels whose center is inside it: no gradient, no partly transparent pixel.

The emblem is "the window": a frame of sand, through it a big wave that curls over a half sun, and the board of the
surfer planted in the sand. It is drawn for each size, never scaled down: 64, 48, 32 and 16 pixels. The one of 16
pixels has no outline and a darker sky, so that the white lip shows without it, and keeps the board, the curl, a spot of
the sun and the sand of the four sides.

Files, from the root of the repository, with the provenance.json of each group:
    game/src/main/resources/com/b3dgs/swellwindow/identity/     for the game
        title.png                520 by 174, the title of the menu: the wave over the words, the board on the sand, a
                                 line of sand around it all, for it is drawn over the sea. A pixel of the drawing is 2
                                 of the image, as in the interface; the words are centered at 248, on a line at 130
        emblem-64.png, emblem-48.png, emblem-32.png, emblem-16.png     the emblem, for the icon of the window
    android/src/main/res/     the adaptive icon; provenance in android/src/main/provenance.json, for it cannot be in res
        mipmap-anydpi/ic_launcher.xml     names the three layers; no -v26, for the application starts at API 26
        raw/keep.xml             tells lint that the icon of the engine, merged from its resources, is known as unused
        mipmap-<density>/ic_launcher_background.png, ic_launcher_foreground.png, ic_launcher_monochrome.png
                                 mdpi 108, hdpi 162, xhdpi 216, xxhdpi 324 and xxxhdpi 432 pixels: 1, 2, 3 and 4 times a
                                 drawing of 108, but hdpi 2 times another of 81. The background is the sand around the
                                 window, so the mask of any launcher leaves a border of sand; the foreground is the
                                 wave, the board and the sand at its foot; the monochrome layer, one color, is for the
                                 themed icons. Both are inside the safe zone, the disc of 66 in the 108
    desktop/src/main/package/     for scripts/package-desktop.py
        icon.png                 256 by 256, 4 times the emblem of 64
        icon.ico                 16, 32, 48 and 64 pixels, the emblem of each size, and 256
        icon.icns                32 and 64 pixels, the emblem of each size, and 128 to 1024, that of 64 enlarged
    docs/images/     for the documents and GitHub
        title.png                444 by 142, the title of the README: the emblem, then the words one over the other
        badge.png, badge-512.png     128 by 128 and 4 times that: the emblem in a round frame, its name on a ribbon
        social-preview.png       1280 by 640: the title and the badge over the beach seen from above, as in the game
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
SCRIPT = "game/src/assets/generate-identity.py"
GAME = "game/src/main/resources/com/b3dgs/swellwindow/identity/"
ANDROID = "android/src/main/res/"
PACKAGE = "desktop/src/main/package/"
IMAGES = "docs/images/"


def load_assets():
    """The generator of the images of the beach, loaded as a module: its palettes, its glyphs and its files."""
    spec = importlib.util.spec_from_file_location("generate_assets", ROOT / "game/src/assets/generate-assets.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


ASSETS = load_assets()

# -------------------------------------------------------------------------------------------------------- colors

DRY, WET, DUNE = ASSETS.PALETTES["dry-sand"], ASSETS.PALETTES["wet-sand"], ASSETS.PALETTES["dune"]
SHALLOW, DEEP, FOAM = ASSETS.PALETTES["shallow-water"], ASSETS.PALETTES["deep-water"], ASSETS.PALETTES["foam"]
SUIT = ASSETS.SURFER_COLORS
# Water in the shade of a wave, and the warm light on the ribbon.
EXTRA_COLORS = {"a": (24, 108, 118), "p": (250, 196, 150)}
# The letters of the drawings.
COLORS = {
    "k": SUIT["d"], "w": FOAM[0], "W": FOAM[1], "v": FOAM[2],
    "z": SHALLOW[0], "t": SHALLOW[1], "T": SHALLOW[2], "u": SHALLOW[3],
    "q": DEEP[0], "b": DEEP[1], "D": DEEP[2], "B": DEEP[3], "c": DEEP[4],
    "s": DRY[0], "L": DRY[2], "d": DRY[3], "S": DRY[4], "E": WET[0], "g": DUNE[4], "G": DUNE[5], "j": DUNE[6],
    "r": SUIT["c"], "R": SUIT["C"], "C": SUIT["w"], "y": SUIT["y"],
} | EXTRA_COLORS
CLEAR = (0, 0, 0, 0)
INK = "k"

# -------------------------------------------------------------------------------------------------------- shapes


def curve(points, steps=24):
    """A smooth line through points (Catmull-Rom)."""
    line = []
    for index in range(len(points) - 1):
        p0, p1 = points[max(index - 1, 0)], points[index]
        p2, p3 = points[index + 1], points[min(index + 2, len(points) - 1)]
        for step in range(steps):
            t = step / steps
            line.append(tuple(0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t
                                     + (3 * b - a - 3 * c + d) * t ** 3) for a, b, c, d in zip(p0, p1, p2, p3)))
    return line + [tuple(map(float, points[-1]))]


def polygon(points):
    """The pixels whose center is inside a closed line."""
    cells = set()
    low, high = min(y for _, y in points), max(y for _, y in points)
    for row in range(math.floor(low), math.ceil(high) + 1):
        y, cuts = row + 0.5, []
        for (x0, y0), (x1, y1) in zip(points, points[1:] + points[:1]):
            if (y0 <= y) != (y1 <= y):
                cuts.append(x0 + (y - y0) * (x1 - x0) / (y1 - y0))
        cuts.sort()
        for left, right in zip(cuts[::2], cuts[1::2]):
            cells |= {(x, row) for x in range(math.ceil(left - 0.5), math.ceil(right - 0.5))}
    return cells


def disc(cx, cy, r):
    """A disc."""
    return {(x, y) for y in range(math.floor(cy - r), math.ceil(cy + r) + 1)
            for x in range(math.floor(cx - r), math.ceil(cx + r) + 1)
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 < r * r}


def stroke(points, radii):
    """A line with round ends, its half thickness at each point."""
    cells = set()
    for (x0, y0), (x1, y1), r0, r1 in zip(points, points[1:], radii, radii[1:]):
        dx, dy, r = x1 - x0, y1 - y0, max(r0, r1)
        size = dx * dx + dy * dy
        for y in range(math.floor(min(y0, y1) - r), math.ceil(max(y0, y1) + r) + 1):
            for x in range(math.floor(min(x0, x1) - r), math.ceil(max(x0, x1) + r) + 1):
                px, py = x + 0.5 - x0, y + 0.5 - y0
                t = min(max((px * dx + py * dy) / size, 0), 1)
                if (px - t * dx) ** 2 + (py - t * dy) ** 2 < (r0 + (r1 - r0) * t) ** 2:
                    cells.add((x, y))
    return cells


def box(left, top, width, height):
    """A rectangle."""
    return {(x, y) for y in range(top, top + height) for x in range(left, left + width)}


def rounded(left, top, width, height, r):
    """A rectangle with round corners."""
    cells = set()
    for x, y in box(left, top, width, height):
        dx = max(left + r - x - 0.5, x + 0.5 - (left + width - r), 0)
        dy = max(top + r - y - 0.5, y + 0.5 - (top + height - r), 0)
        if dx * dx + dy * dy < r * r:
            cells.add((x, y))
    return cells


def grown(cells, corners=False):
    """A shape and the pixels at its sides."""
    around = ((1, 0), (-1, 0), (0, 1), (0, -1)) + (((1, 1), (1, -1), (-1, 1), (-1, -1)) if corners else ())
    return cells | {(x + dx, y + dy) for x, y in cells for dx, dy in around}


def closed(cells):
    """A shape without its gaps of one or two pixels."""
    wide = grown(cells, True)
    around = [(dx, dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1)]
    return {(x, y) for x, y in wide if all((x + dx, y + dy) in wide for dx, dy in around)}


def placed(points, scale, dx=0.0, dy=0.0):
    """Points at another scale, then moved."""
    return [(x * scale + dx, y * scale + dy) for x, y in points]


class Canvas:
    """A picture made of the letters of COLORS, None where it is transparent."""

    def __init__(self, width, height):
        self.width, self.height, self.cells = width, height, {}

    def fill(self, cells, letter, within=None):
        """Colors pixels, only those within a shape if there is one."""
        for x, y in cells:
            if 0 <= x < self.width and 0 <= y < self.height and (within is None or (x, y) in within):
                self.cells[x, y] = letter

    def of(self, letters):
        """The pixels that have one of these letters."""
        return {place for place, letter in self.cells.items() if letter in letters}

    def stamp(self, rows, left=0, top=0):
        """Draws rows of letters, a dot for nothing."""
        for y, row in enumerate(rows.split()):
            for x, letter in enumerate(row):
                if letter != ".":
                    self.fill([(left + x, top + y)], letter)
        return self

    def paste(self, other, left=0, top=0):
        """Draws another canvas."""
        for (x, y), letter in other.cells.items():
            self.fill([(left + x, top + y)], letter)
        return self

    def cut(self, within):
        """Clears what is outside a shape."""
        self.cells = {place: letter for place, letter in self.cells.items() if place in within}

    def image(self, scale=1):
        """The picture, each pixel enlarged."""
        picture = Image.new("RGBA", (self.width, self.height), CLEAR)
        for place, letter in self.cells.items():
            picture.putpixel(place, COLORS[letter] + (255,))
        return picture.resize((self.width * scale, self.height * scale), Image.Resampling.NEAREST)


# ---------------------------------------------------------------------------------------------------------- wave

# The bands of a wave from its back (0) to its hollow (1): a letter, two places between them, the part of the way from
# its foot to its lip, and whether the band closes at its ends.
BANDS = {
    "large": (("D", 0.0, 0.10, 0.0, 0.75, 0), ("B", 0.15, 0.20, 0.05, 0.88, 1), ("B", 0.29, 0.34, 0.1, 0.92, 1),
              ("t", 0.42, 1.0, 0.0, 1.0, 0), ("T", 0.50, 0.60, 0.02, 0.97, 1), ("T", 0.68, 0.73, 0.1, 0.95, 1),
              ("u", 0.83, 0.91, 0.08, 0.94, 1)),
    "medium": (("D", 0.0, 0.12, 0.0, 0.7, 0), ("B", 0.22, 0.30, 0.05, 0.85, 1), ("t", 0.42, 1.0, 0.0, 1.0, 0),
               ("T", 0.54, 0.68, 0.02, 0.96, 1), ("u", 0.80, 0.90, 0.08, 0.90, 1)),
    "small": (("B", 0.18, 0.28, 0.05, 0.85, 1), ("t", 0.42, 1.0, 0.0, 1.0, 0), ("T", 0.60, 0.80, 0.02, 0.94, 1)),
    "tiny": (("t", 0.40, 1.0, 0.0, 1.0, 0), ("T", 0.62, 0.88, 0.02, 0.94, 1)),
}


def band(outer, inner, low, high, start, end, taper):
    """A band of a wave, between two lines that go from its foot to its lip with as many points."""
    count = len(outer) - 1
    first, last = round(start * count), round(end * count)
    one, other = [], []
    for index in range(first, last + 1):
        t = (index - first) / (last - first)
        half = (high - low) / 2 * (1 - taper * (2 * t - 1) ** 2)
        for part, line in (((low + high) / 2 - half, one), ((low + high) / 2 + half, other)):
            line.append(tuple(p * (1 - part) + q * part for p, q in zip(outer[index], inner[index])))
    return polygon(one + other[::-1])


def foam(line, start, thin, thick, scallops):
    """The foam of a lip: along the back of a wave from a part of the way up, thicker to its tip, scalloped inside."""
    cells, last = set(), len(line) - 1
    first = round(start * last)
    for index in range(first, last + 1):
        t = (index - first) / (last - first)
        (x0, y0), (x1, y1) = line[max(index - 2, 0)], line[min(index + 2, last)]
        long = math.hypot(x1 - x0, y1 - y0)
        nx, ny = -(y1 - y0) / long, (x1 - x0) / long
        r, (x, y), place = thin + (thick - thin) * t, line[index], t * scallops
        cells |= disc(x + nx * r * 0.6, y + ny * r * 0.6, r)
        if abs(place - round(place)) < scallops / (last - first) / 2 and 0 < round(place) < scallops:
            deep = r * (1.7 if round(place) % 2 else 1.35)
            cells |= disc(x + nx * deep, y + ny * deep, r * 0.72)
    return cells


def wave(canvas, lines, lip, bands, within, drops=(), thick=False):
    """A wave from the side that curls to the right: its lines (the back and the hollow), its foam, its bands."""
    outer, inner = (curve(line) for line in lines)
    body = polygon(outer + inner[::-1])
    white = foam(outer, *lip)
    for drop in drops:
        white |= disc(*drop)
    edge = grown(body | white)
    canvas.fill(grown(edge, True) if thick else edge, INK, within)
    canvas.fill(body, "b", within)
    for letter, *place in BANDS[bands]:
        canvas.fill(band(outer, inner, *place), letter, within)
    canvas.fill(white, "w", within)
    # the foam is in the shade where it hangs
    canvas.fill({(x, y) for x, y in white if (x, y + 1) not in white or (x - 1, y + 1) not in white and
                 (x - 1, y + 1) in body}, "v", within)


# --------------------------------------------------------------------------------------------------------- board

# The half width of a board at each part of its length, from the nose: planted in the sand, and lying on it.
SHORT = ((0, 0.0), (0.05, 0.3), (0.14, 0.58), (0.28, 0.85), (0.45, 1.0), (0.62, 0.98), (0.8, 0.8), (0.93, 0.55),
         (1.0, 0.3))
LONG = ((0, 0.0), (0.03, 0.3), (0.08, 0.52), (0.16, 0.74), (0.28, 0.92), (0.42, 1.0), (0.6, 0.98), (0.76, 0.85),
        (0.9, 0.62), (0.97, 0.46), (1.0, 0.36))
PAD = ((0.80, 0.83), (0.85, 0.88), (0.90, 0.93))


def board(canvas, nose, length, half, lying=False, stripe=0.0):
    """The board of the surfer: red, a rail in the shade, a cream stripe and nose. It stands, or lies on the sand with
    its nose to the right and a pad at its tail."""
    profile, shape = LONG if lying else SHORT, {}
    stripe = stripe or max(half * 0.17, 0.75)
    for along in range(math.ceil(length) + 1):
        at = (along + 0.5) / length
        if at > 1:
            continue
        wide = max(next(w0 + (w1 - w0) * (at - a0) / (a1 - a0) for (a0, w0), (a1, w1) in zip(profile, profile[1:])
                        if a0 <= at <= a1) * half, 0.55)
        for across in range(-math.ceil(half) - 1, math.ceil(half) + 1):
            place = (math.ceil(nose[0]) - 1 - along, math.floor(nose[1]) + across) if lying else (
                math.floor(nose[0]) + across, math.floor(nose[1]) + along)
            side = place[1] + 0.5 - nose[1] if lying else place[0] + 0.5 - nose[0]
            if abs(side) >= wide:
                continue
            letter = "C" if abs(side) < stripe or at < (0.05 if lying else 0.1) else "R" if side > wide * 0.45 else "r"
            if lying and abs(side) >= stripe and any(low < at < high for low, high in PAD):
                letter = INK
            shape[place] = letter
    canvas.fill(grown(set(shape)), INK)
    canvas.cells |= {(x, y): letter for (x, y), letter in shape.items()
                     if 0 <= x < canvas.width and 0 <= y < canvas.height}


# ---------------------------------------------------------------------------------------------------------- sand

# The grains, on a pattern of 32 by 18 pixels.
GRAINS = {(3, 5): "d", (11, 2): "S", (17, 9): "L", (23, 4): "d", (29, 12): "S", (6, 13): "L", (14, 16): "d",
          (26, 17): "L", (20, 14): "S", (1, 9): "S", (9, 7): "L", (31, 8): "L"}
TUFT = """
..g...j..
g..g.G..j
.G.gG..G.
.gGgG.G..
..gGgGg..
"""
TUFT_SMALL = """
g..j.
.gG.j
.gGg.
"""


def sand(canvas, cells):
    """Sand and its grains."""
    for x, y in cells:
        canvas.fill([(x, y)], GRAINS.get((x % 32, y % 18), "s"))


def dune(canvas, line, bottom, within):
    """The sand in front, lit along its top, under a line of ink where it hides the picture."""
    cells = polygon(curve(line) + [(line[-1][0], bottom), (line[0][0], bottom)])
    canvas.fill({(x, y - 1) for x, y in cells} - cells, INK, within)
    sand(canvas, cells)
    canvas.fill({(x, y) for x, y in cells if (x, y - 1) not in cells and (x, y - 1) in within}, "S")


def frame(canvas, outside, hole):
    """The border of the emblem: sand, lit at the top left, in the shade at the bottom right, between two lines."""
    canvas.fill(grown(outside), INK)
    sand(canvas, outside)
    half = canvas.height / 2
    canvas.fill({(x, y) for x, y in outside if (x, y - 1) not in outside or y < half and (x - 1, y) not in outside},
                "S")
    canvas.fill({(x, y) for x, y in outside if (x, y + 1) not in outside or y > half and (x + 1, y) not in outside},
                "d")
    canvas.fill(grown(hole), INK)


def ripples(canvas, lines, within=None):
    """Light on the water: short lines, each a place and a length."""
    for x, y, long in lines:
        canvas.fill(box(x, y, long, 1), "T", within)


# -------------------------------------------------------------------------------------------------------- emblem


def emblem_64():
    """The emblem, 64 pixels."""
    canvas = Canvas(64, 64)
    hole = rounded(7, 7, 50, 46, 6)
    frame(canvas, rounded(1, 1, 62, 62, 11), hole)
    canvas.fill(hole, "v")
    canvas.fill({(x, y) for x, y in hole if y > 38}, "W")
    canvas.fill(disc(46, 47, 6), "y", hole)
    wave(canvas, ([(6, 58), (12, 46), (17, 32), (22, 18), (31, 7), (42, 4.5), (50.5, 11), (53, 25)],
                  [(62, 49), (48, 48.5), (38, 44), (33, 35), (34, 26), (39.5, 19), (45, 19), (48, 26)]),
         (0.42, 1.0, 3.4, 9), "medium", hole | box(20, 0, 44, 36), ((49.6, 32, 1.7), (45.6, 26, 1.6)))
    canvas.fill({(x, y) for x, y in hole if y >= 50}, "t")
    ripples(canvas, ((22, 50, 5), (40, 51, 7), (30, 51, 4), (51, 50, 4)), hole)
    board(canvas, (11, 2), 56, 6)
    dune(canvas, [(5, 51), (13, 50), (22, 51.5), (32, 53.4), (44, 53), (52, 51.6), (60, 51.4)], 60,
         hole | box(4, 44, 14, 10))
    canvas.fill(box(7, 53, 9, 1) | box(9, 54, 8, 1), "d")
    return canvas.stamp(TUFT, 46, 54)


def emblem_48():
    """The emblem, 48 pixels: a streak less, no spray, no grass."""
    canvas = Canvas(48, 48)
    hole = rounded(5, 6, 38, 34, 4)
    frame(canvas, rounded(1, 1, 46, 46, 8), hole)
    canvas.fill(hole, "v")
    canvas.fill(disc(35.5, 35.5, 4.5), "y", hole)
    wave(canvas, ([(4, 45), (9, 35), (13, 24), (17, 13), (24, 5.5), (32, 4), (38.5, 9), (40, 19)],
                  [(47, 36), (37, 36), (29, 33), (25, 27), (26, 19.5), (30, 15), (34, 15), (36.5, 20)]),
         (0.42, 0.8, 2.7, 7), "small", hole | box(14, 0, 34, 28))
    canvas.fill({(x, y) for x, y in hole if y >= 37}, "t")
    ripples(canvas, ((18, 37, 4), (31, 38, 5)), hole)
    board(canvas, (8, 1), 43, 4.6)
    dune(canvas, [(3, 38), (10, 37.6), (18, 39), (26, 40.4), (36, 39.4), (45, 38.4)], 45, hole | box(3, 33, 10, 8))
    canvas.fill(box(6, 41, 8, 1), "d")
    return canvas


def emblem_32():
    """The emblem, 32 pixels: a tone for the back of the wave, one for its lip, a streak on its face."""
    canvas = Canvas(32, 32)
    outside, hole = rounded(1, 1, 30, 30, 5), rounded(4, 4, 25, 23, 3)
    canvas.fill(grown(outside), INK)
    canvas.fill(outside, "s")
    canvas.fill({(x, y) for x, y in outside if (x, y + 1) not in outside}, "d")
    canvas.fill(grown(hole), INK)
    canvas.fill(hole, "v")
    canvas.fill(disc(24, 24.5, 3.6), "y", hole)
    wave(canvas, ([(2, 31), (6, 23), (9, 15), (12, 8), (17, 3.6), (22, 3.2), (26, 7), (27, 13)],
                  [(32, 24), (25, 24), (19.5, 22), (17, 18), (17.5, 13), (20, 10.5), (22.5, 10.5), (24, 14)]),
         (0.42, 0.7, 1.9, 5), "tiny", hole | box(9, 0, 21, 16))
    canvas.fill({(x, y) for x, y in hole if y >= 25}, "t")
    ripples(canvas, ((20, 25, 5),))
    board(canvas, (5.5, 0), 27, 3.0, stripe=0.51)
    canvas.fill(box(2, 26, 9, 1), INK)
    canvas.fill(box(2, 27, 9, 1), "S")
    canvas.fill(box(2, 28, 9, 2), "s")
    canvas.fill([(14, 28), (21, 29), (26, 28)], "d")
    return canvas


EMBLEM_16 = """
.sCsssssssssssd.
srCRcccwwwwccccd
srCRccwwwwwwcccd
srCRcwwBBtwwwccd
srCRcwBbttTwwwcd
srCRwBbtTcctwwcd
srCRwbbtTcccwwcd
srCRbbttTcccwwcd
srCRbbttTccccccd
srCRbbttTccccccd
srCRbbtttTcyyccd
srCRbbttttTTTTTd
SSSSSttttttttTtd
ssssssSSSSSSSSSd
sssdsssssssLsssd
.dddddddddddddd.
"""


def emblem_16():
    """The emblem, 16 pixels."""
    return Canvas(16, 16).stamp(EMBLEM_16)


EMBLEMS = {64: emblem_64, 48: emblem_48, 32: emblem_32, 16: emblem_16}

# --------------------------------------------------------------------------------------------------------- titles

# The letters of the name: their height, the top of the low ones, 22 pixels tall.
CAP, LOW = 30, 8


def bowl():
    """The round part of the low letters: stems of 6 pixels, 5 at the top and at the bottom."""
    return rounded(0, LOW, 18, 22, 8.5) - rounded(6, LOW + 5, 6, 12, 3)


def letter_shapes():
    """The width and the pixels of each letter. The strokes of the W get thinner to their feet, that would be heavy."""
    arch = {(x, y) for x, y in rounded(0, LOW, 18, 30, 8.5) if y < 21} - rounded(6, LOW + 5, 6, 30, 3)
    snake = curve([(15.2, 8.8), (13, 4.6), (9, 3.2), (4.9, 4.6), (3.2, 8.6), (5, 12.5), (9, 14.9), (13.1, 17.3),
                   (14.8, 21.4), (13, 25.4), (9, 26.8), (5, 25.4), (2.8, 21.2)], 12)
    return {
        "S": (18, stroke(snake, [3.2] * len(snake))),
        "w": (28, stroke([(3, 11), (7.5, 27), (14, 14.5), (20.5, 27), (25, 11)], (3, 2.3, 2.6, 2.3, 3))),
        "e": (18, rounded(0, LOW, 18, 22, 8.5) - rounded(6, LOW + 4, 6, 4, 1.5) - box(6, LOW + 12, 12, 4)),
        "l": (6, rounded(0, 0, 6, CAP, 3)),
        "W": (36, stroke([(3, 3), (9, 27), (18, 10.5), (27, 27), (33, 3)], (3.05, 2.3, 2.6, 2.3, 3.05))),
        "i": (6, rounded(0, LOW, 6, 22, 3) | rounded(0, -1, 6, 6, 2.5)),
        "n": (18, arch | box(3, LOW, 6, 3) | rounded(0, LOW, 6, 22, 3) | rounded(12, 14, 6, 16, 3)),
        "d": (18, bowl() | box(9, CAP - 3, 6, 3) | rounded(12, 0, 6, CAP, 3)),
        "o": (18, bowl()),
    }


LETTERS = letter_shapes()
# The space after a letter, and what a slanted neighbor takes from it.
SPACE, TIGHT = 3, {"Sw": 1, "we": 1, "Wi": 2, "ow": 1}
# The line of the water in the letters, in rows, along a swell of 32 pixels.
SWELL = (0, 0, 0, 1, 1, 2, 2, 3, 3, 3, 3, 3, 2, 2, 1, 1)


# The place of the words in the title of the menu.
TITLE_LEFT, TITLE_TOP = 6, 34


def letter_places(text):
    """The left side of each letter of a word, then its width."""
    places, left = [], 0
    for index, character in enumerate(text):
        places.append(left)
        left += LETTERS[character][0] + SPACE - TIGHT.get(text[index:index + 2], 0)
    return places, left - SPACE


def word(canvas, text, left, top):
    """A word: dry sand at its top, a line of foam, the sea at its bottom, on a thick outline and its shadow."""
    cells = {(left + place + x, top + y) for place, character in zip(letter_places(text)[0], text)
             for x, y in LETTERS[character][1]}
    edge = closed(grown(grown(cells), True))
    # what the outline surrounds closely is ink as well: the counters
    edge |= {(x, y) for x, y in box(left, top, letter_places(text)[1], CAP)
             if all(any((x + side * step, y) in edge for step in range(1, 7)) for side in (-1, 1))
             and all(any((x, y + side * step) in edge for step in range(1, 16)) for side in (-1, 1))}
    canvas.fill({(x, y + down) for x, y in edge for down in range(3)}, INK)
    for x, y in cells:
        row = y - top - SWELL[(x // 2) % len(SWELL)]
        canvas.fill([(x, y)], "S" if row < 9 else "w" if row < 15 else "u" if row < 17 else "T" if row < 22 else "t")
    canvas.fill({(x, y) for x, y in cells if (x, y - 1) not in cells and y < top + 12}, "w")


def outside(canvas):
    """The transparent pixels that the border of a picture reaches."""
    empty = box(0, 0, canvas.width, canvas.height) - set(canvas.cells)
    found = {(x, y) for x, y in empty if x in (0, canvas.width - 1) or y in (0, canvas.height - 1)}
    edge = found
    while edge:
        edge = (grown(edge) & empty) - found
        found = found | edge
    return found


def title_menu():
    """The words on the beach, under the wave that breaks over them, the board on the sand below. The title is over the
    sea of the game, whose turquoise is that of the wave: the hollow of the wave is dark, and a line of sand goes around
    the outline."""
    canvas = Canvas(258, 85)
    hollow = polygon(curve([(232, 66), (214, 57), (205, 44), (206, 30), (215, 19), (228, 18), (237, 24)])
                     + curve([(245, 27), (250, 42), (250, 60)]))
    canvas.fill(grown(grown(hollow), True), INK)
    canvas.fill(hollow, "b")
    for wall in (((224, 58), (215, 45), (215, 34), (222, 25)), ((236, 60), (226, 46), (225, 37), (230, 30))):
        canvas.fill(stroke(curve(wall), [0.8] * 73), "q", hollow)
    splash = disc(249, 61, 4.4) | disc(243, 63, 4) | disc(237, 66, 3.4) | disc(251, 66, 4.6)
    water = polygon([(0, 0), (253, 0), (253, 76), (0, 76)])
    canvas.fill(grown(grown(splash), True), INK, box(0, 0, 258, 76))
    wave(canvas, ([(14, 74), (40, 62.5), (112, 60), (146, 51), (168, 32), (187, 12), (210, 3.5), (234, 9), (246, 25)],
                  [(262, 72), (252, 66), (232, 64), (214, 57), (205, 44), (206, 30), (215, 19), (228, 18), (237, 27)]),
         (0.46, 1.4, 5.8, 13), "large", water, (), True)
    canvas.fill(splash, "w")
    canvas.fill({(x, y) for x, y in splash if (x + 1, y + 2) not in splash}, "v")
    beach = polygon(curve([(2, 74), (8, 69), (22, 66.5), (48, 67.5), (80, 66), (120, 67), (160, 66), (200, 67.5),
                           (232, 67), (248, 69), (254, 74)]) + [(254, 79), (247, 83.5), (12, 83.5), (3, 79)])
    canvas.fill(grown(beach, True), INK)
    sand(canvas, beach)
    canvas.fill({(x, y) for x, y in beach if (x, y - 1) not in beach}, "S")
    canvas.fill({(x, y) for x, y in beach if (x, y + 1) not in beach}, "d")
    word(canvas, "Swell", TITLE_LEFT, TITLE_TOP)
    word(canvas, "Window", TITLE_LEFT + letter_places("Swell")[1] + 12, TITLE_TOP)
    canvas.fill(box(84, 80, 86, 2), "d")
    board(canvas, (188, 75), 116, 6, lying=True)
    canvas.stamp(TUFT, 14, 70).stamp(TUFT_SMALL, 28, 74).stamp(TUFT_SMALL, 222, 74)
    whole = Canvas(canvas.width + 2, canvas.height + 2).paste(canvas, 1, 1)
    around = outside(whole)
    whole.fill(box(0, 0, whole.width, whole.height) - around - set(whole.cells), "D")
    whole.fill(grown(set(whole.cells)) & around, "S")
    return whole


def title_readme():
    """The emblem, then the words one over the other."""
    canvas = Canvas(222, 71)
    canvas.paste(emblem_64(), 2, 3)
    word(canvas, "Swell", 75, 2)
    word(canvas, "Window", 75, 37)
    return canvas


# ---------------------------------------------------------------------------------------------------------- badge

CAPITALS = {
    "S": ".#####. ####### ##...## ##..... ######. .###### .....## ##...## ####### .#####.",
    "W": "##......## ##......## ##..##..## ##..##..## ##..##..## ##.####.## ##.####.## .###..###. .###..###. "
         ".##....##.",
    "E": "###### ###### ##.... ##.... #####. #####. ##.... ##.... ###### ######",
    "L": "##.... ##.... ##.... ##.... ##.... ##.... ##.... ##.... ###### ######",
    "I": "## ## ## ## ## ## ## ## ## ##",
    "N": "##...## ###..## ###..## ####.## ####.## ##.#### ##.#### ##..### ##..### ##...##",
    "D": "#####.. ######. ##..### ##...## ##...## ##...## ##...## ##..### ######. #####..",
    "O": ".#####. ####### ##...## ##...## ##...## ##...## ##...## ##...## ####### .#####.",
}
RIBBON_TEXT, RIBBON_TOP, RIBBON_HEIGHT = "SWELL WINDOW", 98, 17


def lift(x):
    """How far the ribbon is up at a column: its ends are higher than its middle."""
    return round(((x - 64) / 64) ** 2 * 4)


def ribbon_text(canvas, down, letter):
    """The name on the ribbon, each letter lifted with it."""
    widths = [len(CAPITALS[c].split()[0]) + 2 if c != " " else 5 for c in RIBBON_TEXT]
    left = 64 - (sum(widths) - 2) // 2
    for character, wide in zip(RIBBON_TEXT, widths):
        if character != " ":
            top = RIBBON_TOP + down - lift(left + wide / 2 - 1)
            canvas.fill({(left + x, top + y) for y, row in enumerate(CAPITALS[character].split())
                         for x, dot in enumerate(row) if dot == "#"}, letter)
        left += wide


def ribbon(canvas):
    """The ribbon across the bottom and the name on it."""
    for side in (0, 1):
        def turned(x, side=side):
            return 64 + x if side else 63 - x
        tail = {(turned(x), RIBBON_TOP - 5 + y - lift(64 + x)) for x in range(47, 63) for y in range(RIBBON_HEIGHT)
                if x < 62 - max(0, 5 - abs(y - 8))}
        canvas.fill(grown(tail), INK)
        canvas.fill(tail, "R")
        fold = {(turned(x), RIBBON_TOP + y - lift(64 + x)) for x in range(47, 55) for y in range(8, RIBBON_HEIGHT)
                if y < 66 - x}
        canvas.fill(grown(fold), INK)
    flat = {(x, RIBBON_TOP + y - lift(x + 0.5)) for x in range(9, 119) for y in range(RIBBON_HEIGHT)}
    canvas.fill(grown(flat), INK)
    canvas.fill(flat, "r")
    canvas.fill({(x, y) for x, y in flat if (x, y - 1) not in flat}, "p")
    canvas.fill({(x, y) for x, y in flat if (x, y + 2) not in flat}, "R")
    ribbon_text(canvas, 4, INK)
    ribbon_text(canvas, 3, "C")


def badge():
    """The emblem in a round frame of sand, 128 pixels."""
    canvas = Canvas(128, 128)
    ring, hole = disc(64, 62, 60), disc(64, 62, 49)
    canvas.fill(grown(ring), INK)
    sand(canvas, ring)
    canvas.fill({(x, y) for x, y in ring if (x - 1, y - 1) not in ring}, "S")
    canvas.fill({(x, y) for x, y in ring if (x + 1, y + 1) not in ring}, "d")
    canvas.fill(grown(hole), INK)
    canvas.fill(hole, "v")
    canvas.fill({(x, y) for x, y in hole if y > 70}, "W")
    canvas.fill(disc(82, 85, 13), "y", hole)
    wave(canvas, ([(24, 112), (27, 88), (31, 63), (41, 42), (62, 25), (88, 24), (106, 39), (110, 62)],
                  [(122, 84), (98, 86), (78, 82), (66, 70), (66, 54), (75, 43.5), (88, 43), (97, 57)]),
         (0.36, 1.8, 6.0, 13), "large", hole, ((94, 63, 2), (103, 74.5, 2.4)))
    canvas.fill({(x, y) for x, y in hole if y >= 87}, "t")
    ripples(canvas, ((58, 89, 9), (80, 91, 14), (68, 94, 7), (98, 90, 6)), hole)
    board(canvas, (23, 5), 105, 9.5)
    ribbon(canvas)
    return canvas


# ------------------------------------------------------------------------------------------------- adaptive icon

# The units of a layer, and the radius of the safe zone around its middle: no launcher cuts anything there.
LAYER, SAFE = 108, 33
# The width of the drawing of each density, and how many times it is enlarged.
DENSITIES = {"mdpi": (108, 1), "hdpi": (81, 2), "xhdpi": (108, 2), "xxhdpi": (108, 3), "xxxhdpi": (108, 4)}
LAYERS = ("background", "foreground", "monochrome")
ADAPTIVE_WAVE = ([(24, 86), (31, 72), (36, 58), (41, 44), (50, 32.5), (61.5, 29), (70.5, 36), (73.5, 50)],
                 [(88, 73), (70, 73), (59, 68.5), (53.5, 60), (54.5, 51), (60, 44), (65.5, 44), (68, 51)])
ADAPTIVE_DUNE = [(18, 74.6), (32, 74), (42, 75.4), (54, 78), (68, 78), (90, 75)]
LAUNCHER_XML = f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Written by {SCRIPT}. -->
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
KEEP_XML = f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Written by {SCRIPT}. The icon of the engine comes with its resources and is not used any more. -->
<resources xmlns:tools="http://schemas.android.com/tools" tools:keep="@mipmap/lionengine_icon" />
"""


def safe_zone(size):
    """The pixels of a layer that are wholly in its safe zone."""
    middle, reach = size / 2, SAFE * size / LAYER
    return {(x, y) for x, y in box(0, 0, size, size)
            if math.hypot(abs(x + 0.5 - middle) + 0.5, abs(y + 0.5 - middle) + 0.5) <= reach}


def window_of(size):
    """The hole of the window in a layer: its corners are on the edge of the safe zone."""
    unit = size / LAYER
    return rounded(round(24 * unit), round(24 * unit), round(60 * unit), round(60 * unit), 25 * unit)


def icon_background(size):
    """The sand around the window, the sky and the sea in it."""
    canvas, hole, level = Canvas(size, size), window_of(size), round(73 * size / LAYER)
    sand(canvas, box(0, 0, size, size))
    canvas.fill(grown(hole), INK)
    canvas.fill(hole, "v")
    canvas.fill({(x, y) for x, y in hole if y > round(62 * size / LAYER)}, "W")
    canvas.fill({(x, y) for x, y in hole if y >= level}, "t")
    canvas.fill({(x, y) for x, y in hole if y == level - 1}, INK)
    dune(canvas, placed(ADAPTIVE_DUNE, size / LAYER), size, hole)
    return canvas


def icon_foreground(size):
    """The wave, the sun, the board and the sand at its foot."""
    unit, hole = size / LAYER, window_of(size)
    canvas, large = Canvas(size, size), size == LAYER
    canvas.fill(disc(67 * unit, 70.5 * unit, 6 * unit), "y", hole)
    wave(canvas, [placed(line, unit) for line in ADAPTIVE_WAVE], (0.42, 1.0, 3.5, 9) if large else (0.42, 0.8, 2.7, 7),
         "medium" if large else "small", hole, ((69, 58.5, 1.8), (64.5, 50, 1.7)) if large else ((53.2, 39.4, 1.9),))
    canvas.fill({(x, y) for x, y in hole if y >= round(74 * unit)}, "t")
    ripples(canvas, ((48, 75, 7), (63, 75, 6)) if large else ((36, 56, 5), (47, 56, 5)))
    board(canvas, (round(32 * unit), round(28 * unit)), round(48 * unit), 5.4 if large else 4.4)
    planted = box(round(26 * unit), round(70 * unit), round(12 * unit), round(10 * unit))
    dune(canvas, placed(ADAPTIVE_DUNE, unit), size, hole | planted)
    canvas.cut(safe_zone(size))
    return canvas


def icon_monochrome(size):
    """The same in one color, that the launcher replaces: the parts are told by the gaps between them."""
    unit, hole, canvas = size / LAYER, window_of(size), Canvas(size, size)
    outer, inner = (curve(placed(line, unit)) for line in ADAPTIVE_WAVE)
    body, white = polygon(outer + inner[::-1]), foam(outer, 0.42, 1.2 * unit, 3.7 * unit, 7)
    level = round(75 * unit)
    wide = grown(white, True) if size == LAYER else grown(white)
    back, face = (band(outer, inner, *place, 0) for place in ((0.0, 0.34, 0.0, 0.45), (0.46, 1.0, 0.0, 1.0)))
    sea = (body & (back | face)) - wide | {(x, y) for x, y in hole if round(73 * unit) <= y and x > 40 * unit}
    sun = {(x, y) for x, y in disc(67.5 * unit, 69 * unit, 5.5 * unit) if y < round(70 * unit)} - grown(grown(body))
    model = Canvas(size, size)
    board(model, (round(32 * unit), round(28 * unit)), round(47 * unit), 5.4 if size == LAYER else 4.4)
    planted = model.of("rRC")
    cells = (white | sea | sun) - grown(grown(planted), True)
    cells = {(x, y) for x, y in cells if y < level + 2 * unit} | (planted - model.of("C") | {
        (x, y) for x, y in model.of("C") if y < 35 * unit})
    beach = polygon(curve(placed(ADAPTIVE_DUNE, unit, 0, 1.5 * unit)) + [(size, size), (0, size)])
    canvas.fill({(x, y) for x, y in cells if (x, y + 1) not in beach and (x, y + 2) not in beach} - beach, INK)
    canvas.fill(beach, INK)
    canvas.cut(safe_zone(size))
    return canvas


# ------------------------------------------------------------------------------------------------- social preview


def lace(cells, step):
    """The web of old foam behind a broken wave: the borders between the points of a shaken grid."""
    def point(column, row):
        mixed = (column * 7349 + row * 9151 + 30035) * 48271 % 2147483647
        across, down = mixed % 97 / 97, mixed // 97 % 89 / 89
        return (column + 0.15 + across * 0.7) * step, (row + 0.15 + down * 0.7) * step * 0.75
    net = set()
    for x, y in cells:
        column, row = int(x // step), int(y // (step * 0.75))
        near = sorted(math.hypot(x + 0.5 - px, (y + 0.5 - py) * 1.3) for px, py in
                      (point(column + dx, row + dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1)))
        if near[1] - near[0] < 0.9:
            net.add((x, y))
    return net


def breaker(canvas, crest, foot, r):
    """A broken wave that comes to the beach, from above: old foam behind it, its front, its face in its shade."""
    top, low = curve(crest), curve(foot)
    white = polygon(top + low[::-1])
    for index in range(2, len(low), 5):
        size = r * (1.0 + index * 7 % 5 * 0.12)
        white |= disc(low[index][0], low[index][1] - size * 0.65, size) | disc(top[index][0], top[index][1] + 3, size)
    canvas.fill({(x, y + down) for x, y in white for down in range(1, 13)}, "t")
    canvas.fill({(x, y + down) for x, y in white for down in range(1, 5)}, "a")
    canvas.fill({(x, y + 1) for x, y in white}, INK)
    behind = {(x, y - up) for x, y in white for up in range(1, 26)} - white
    canvas.fill(lace(behind, 17), "v")
    canvas.fill(white, "w")
    canvas.fill({(x, y) for x, y in white if (x, y + 1) not in white or (x + 1, y + 2) not in white}, "v")
    canvas.fill(lace({(x, y) for x, y in white if (x, y - 2) in white and (x, y + 3) in white}, 13), "W")


def social_preview():
    """The title and the badge over the beach seen from above, a pixel of the badge for 2 of the picture."""
    canvas = Canvas(640, 320)
    canvas.fill(box(0, 0, 640, 320), "z")
    edge = curve([(0, 86), (80, 92), (170, 84), (260, 94), (360, 88), (450, 96), (540, 86), (640, 92)])
    canvas.fill(polygon([(0, 0), *((x, y + 4) for x, y in edge), (640, 0)]), "t")
    canvas.fill(polygon([(0, 0), *edge, (640, 0)]), "q")
    for index in range(150):
        # the ripples of the game, spread by a fixed hash
        mixed = (index + 1) * 48271 * 7919 % 2147483647
        x, y = mixed % 640, mixed // 640 % 196
        canvas.fill(box(x, y, 5 + index % 7, 1), "B" if canvas.cells[x, y] == "q" else "T")
    breaker(canvas, [(0, 193), (110, 200), (230, 194), (330, 203), (440, 196), (540, 204), (640, 196)],
            [(0, 212), (110, 221), (230, 214), (330, 224), (440, 216), (540, 225), (640, 214)], 5)
    shore = [(0, 262), (90, 256), (190, 266), (300, 274), (420, 267), (530, 257), (640, 264)]
    for down, letter in ((0, "u"), (3, "w"), (7, "E")):
        canvas.fill(polygon(curve([(x, y + down) for x, y in shore]) + [(640, 320), (0, 320)]), letter)
    sand(canvas, polygon(curve([(x, y + 15) for x, y in shore]) + [(640, 320), (0, 320)]))
    for x, y in ((40, 300), (128, 296), (505, 298), (590, 291)):
        canvas.stamp(TUFT, x, y).stamp(TUFT_SMALL, x + 13, y + 5)
    title = title_menu()
    for (x, y), letter in title.cells.items():
        canvas.fill(box(60 + 2 * x, 8 + 2 * y, 2, 2), letter)
    return canvas.paste(badge(), 256, 187)


# ------------------------------------------------------------------------------------------------------- outputs


def layer_image(layer, density):
    """A layer of the adaptive icon at a density."""
    size, scale = DENSITIES[density]
    return {"background": icon_background, "foreground": icon_foreground,
            "monochrome": icon_monochrome}[layer](size).image(scale)


def images():
    """Every image but the icons of Windows and macOS, by its path from the root of the repository."""
    result = {GAME + "title.png": title_menu().image(2)}
    for size, emblem in EMBLEMS.items():
        result[f"{GAME}emblem-{size}.png"] = emblem().image()
    for density in DENSITIES:
        for layer in LAYERS:
            result[f"{ANDROID}mipmap-{density}/ic_launcher_{layer}.png"] = layer_image(layer, density)
    result[PACKAGE + "icon.png"] = emblem_64().image(4)
    result[IMAGES + "title.png"] = title_readme().image(2)
    result[IMAGES + "badge.png"] = badge().image()
    result[IMAGES + "badge-512.png"] = badge().image(4)
    result[IMAGES + "social-preview.png"] = social_preview().image(2)
    return result


ICO = PACKAGE + "icon.ico"
ICNS = PACKAGE + "icon.icns"
TEXTS = {ANDROID + "mipmap-anydpi/ic_launcher.xml": LAUNCHER_XML, ANDROID + "raw/keep.xml": KEEP_XML}
ICO_SIZES = (16, 32, 48, 64, 256)
# The pictures of the icon of macOS that are the emblem of 64 enlarged this many times.
ICNS_SCALES = (2, 8, 16)
# The folder of each provenance file, and what its names start from.
PROVENANCES = {GAME + "provenance.json": GAME, "android/src/main/provenance.json": "android/src/main/",
               PACKAGE + "provenance.json": PACKAGE, IMAGES + "provenance.json": IMAGES}


def write(folder):
    """Writes every output under a folder, with its provenance; returns their paths."""
    drawn = images()
    for name, image in drawn.items():
        ASSETS.save(image, folder / name)
    icons = [EMBLEMS[size]().image() for size in ICO_SIZES[:-1]]
    drawn[PACKAGE + "icon.png"].save(folder / ICO, format="ICO", sizes=[(size, size) for size in ICO_SIZES],
                                     append_images=icons)
    drawn[PACKAGE + "icon.png"].save(folder / ICNS, format="ICNS", append_images=[
        EMBLEMS[32]().image(), emblem_64().image(), *(emblem_64().image(scale) for scale in ICNS_SCALES)])
    for name, text in TEXTS.items():
        (folder / name).parent.mkdir(parents=True, exist_ok=True)
        (folder / name).write_bytes(text.encode("utf-8"))
    outputs = sorted([*drawn, ICO, ICNS, *TEXTS])
    for path, start in PROVENANCES.items():
        files = {}
        for name in outputs:
            if name.startswith(start):
                tools = ["Python 3", SCRIPT] if name in TEXTS else ["Python 3", f"Pillow {PIL.__version__}", SCRIPT]
                files[name[len(start):]] = {"author": "Byron 3D Games Studio", "source": "generated",
                                            "license": "GPL-3.0-or-later", "tools": tools,
                                            "comment": "No generative model."}
        (folder / path).write_bytes(ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))
    return outputs + list(PROVENANCES)


def decoded(path):
    """What a file holds: the pixels of an image, of each size for an icon, or its bytes."""
    if path.suffix == ".png":
        return ASSETS.decoded(path)
    if path.suffix == ".ico":
        with Image.open(path) as icon:
            return {size: icon.ico.getimage(size).convert("RGBA").tobytes() for size in sorted(icon.ico.sizes())}
    if path.suffix == ".icns":
        with Image.open(path) as icon:
            return {size: icon.icns.getimage(size).convert("RGBA").tobytes() for size in sorted(icon.icns.itersizes())}
    return path.read_bytes()


def differences(committed):
    """The number of files, and the differences between two runs and between a run and the committed files."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        outputs = write(first)
        write(second)
        for name in outputs:
            if (first / name).read_bytes() != (second / name).read_bytes():
                found.append(f"{name}: two runs differ")
            if not (committed / name).is_file():
                found.append(f"{name}: not committed, run {SCRIPT}")
            elif decoded(first / name) != decoded(committed / name):
                found.append(f"{name}: the committed file is not the one of {SCRIPT} with Pillow {PIL.__version__}")
    known = {path.relative_to(committed).as_posix() for start in (GAME, PACKAGE, IMAGES, ANDROID)
             for path in (committed / start).rglob("*") if path.is_file()}
    found += [f"{name}: not an output of {SCRIPT}" for name in sorted(known - set(outputs))]
    return len(outputs), found


# ------------------------------------------------------------------------------------------------------- preview

PAPER, WHITE, DARK = (238, 240, 242), (255, 255, 255), (32, 33, 36)
# The two colors a launcher may give to a themed icon: the drawing, the ground.
THEMES = (((0, 74, 119), (194, 231, 255)), ((194, 231, 255), (0, 51, 84)))


class Sheet:
    """A review picture."""

    def __init__(self, width, height):
        self.picture = Image.new("RGBA", (width, height), PAPER + (255,))

    def label(self, x, y, text):
        """Writes a line in the font of the game."""
        for index, character in enumerate(text):
            for dx, dy in ASSETS.glyph(character) or ():
                self.ground(x + 2 * (index * ASSETS.FONT_WIDTH + dx), y + 2 * dy, 2, 2, COLORS[INK])

    def ground(self, x, y, width, height, color):
        """Draws a rectangle."""
        self.picture.paste(color + (255,), (x, y, x + width, y + height))

    def put(self, image, x, y, color=None, margin=12):
        """Draws an image, on a ground of its own if it has a color."""
        if color:
            self.ground(x, y, image.width + 2 * margin, image.height + 2 * margin, color)
            x, y = x + margin, y + margin
        self.picture.alpha_composite(image, (x, y))


def mask_of(kind, size):
    """The mask of a launcher: a disc, a squircle or a square with round corners."""
    inside = {"circle": lambda x, y: x * x + y * y < 1, "squircle": lambda x, y: x ** 4.4 + y ** 4.4 < 1,
              "square": lambda x, y: max(x - 0.62, 0) ** 2 + max(y - 0.62, 0) ** 2 < 0.38 ** 2}[kind]
    half, mask = size * 2, Image.new("L", (size * 4, size * 4))
    mask.putdata([255 if inside(abs(x + 0.5 - half) / half, abs(y + 0.5 - half) / half) else 0
                  for y in range(size * 4) for x in range(size * 4)])
    return mask.resize((size, size), Image.Resampling.BOX)


def launcher_icon(kind, size, theme=None):
    """What a launcher shows: the middle 72 of the 108 units, reduced smoothly, under its mask."""
    if theme:
        whole = Image.new("RGBA", (432, 432), theme[1] + (255,))
        whole.paste(theme[0] + (255,), (0, 0), layer_image("monochrome", "xxxhdpi").getchannel("A"))
    else:
        whole = layer_image("background", "xxxhdpi")
        whole.alpha_composite(layer_image("foreground", "xxxhdpi"))
    icon = Image.new("RGBA", (size, size), CLEAR)
    icon.paste(whole.crop((72, 72, 360, 360)).resize((size, size), Image.Resampling.BOX), (0, 0), mask_of(kind, size))
    return icon


def preview():
    """Every piece of the identity on one picture."""
    sheet, sea, menu = Sheet(1600, 1690), COLORS["z"], COLORS["q"]
    sheet.label(24, 12, "Emblem: 64, 48, 32, 16 pixels, enlarged and 1:1")
    place = 24
    for (size, emblem), scale in zip(EMBLEMS.items(), (6, 6, 7, 9)):
        sheet.put(emblem().image(scale), place, 48)
        place += size * scale + 20
    for color, top in ((WHITE, 330), (DARK, 380)):
        for index, (size, emblem) in enumerate(EMBLEMS.items()):
            if size < 64:
                sheet.put(emblem().image(), 730 + index * 80, top, color, 1)
    sheet.label(24, 452, "Title of the menu, 1:1")
    sheet.put(title_menu().image(2), 24, 486, menu)
    sheet.put(title_menu().image(2), 24, 692, sea)
    sheet.put(title_menu().image(2), 24, 898, WHITE)
    sheet.label(590, 452, "Title of the README")
    sheet.put(title_readme().image(2), 590, 486, WHITE)
    sheet.put(title_readme().image(2), 590, 664, DARK)
    sheet.label(590, 852, "Badge, 3 times and 1:1")
    sheet.put(badge().image(3), 590, 886)
    sheet.put(badge().image(), 990, 886, WHITE)
    sheet.put(badge().image(), 990, 1050, DARK)
    sheet.label(1160, 452, "Android, 96 and 192 pixels")
    for index, kind in enumerate(("circle", "squircle", "square")):
        sheet.put(launcher_icon(kind, 96), 1160 + index * 110, 486)
        sheet.put(launcher_icon(kind, 96, THEMES[0]), 1160 + index * 110, 596)
        sheet.put(launcher_icon(kind, 96, THEMES[1]), 1160 + index * 110, 706)
    sheet.put(launcher_icon("circle", 192), 1160, 820)
    sheet.put(launcher_icon("circle", 192, THEMES[0]), 1370, 820)
    sheet.label(1160, 1030, "hdpi: its own drawing")
    hdpi = layer_image("background", "hdpi")
    hdpi.alpha_composite(layer_image("foreground", "hdpi"))
    sheet.put(hdpi, 1160, 1064)
    sheet.put(layer_image("monochrome", "hdpi"), 1340, 1064, WHITE, 0)
    sheet.label(24, 1290, "Desktop: 256, 64, 48, 32, 16")
    for left, color in ((24, (243, 243, 243)), (466, DARK)):
        sheet.ground(left, 1324, 430, 280, color)
        sheet.put(emblem_64().image(4), left + 12, 1336)
        place = left + 282
        for size, emblem in list(EMBLEMS.items())[1:]:
            sheet.put(emblem().image(), place, 1592 - size)
            place += size + 12
        sheet.put(emblem_64().image(), left + 282, 1460)
    sheet.label(920, 1290, "Social preview, reduced by half")
    sheet.put(social_preview().image(), 920, 1324)
    return sheet.picture


def main(arguments):
    """Runs the command line."""
    parser = argparse.ArgumentParser(description="Generate the identity of the game.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the repository")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write a review picture only")
    options = parser.parse_args(arguments)
    if options.check:
        count, found = differences(ROOT)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {count} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        ASSETS.save(preview().convert("RGB"), options.preview / "sheet-final.png")
        return 0
    write(options.output or ROOT)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
