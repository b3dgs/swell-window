#!/usr/bin/env python3
"""Generates the images of Swell Window (font, beach tiles, surfer), deterministically.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-assets.py                     write the game resources (cells of 32 pixels)
    python3 -I game/src/assets/generate-assets.py --check             check them: same bytes twice, pixels as committed
    python3 -I game/src/assets/generate-assets.py --preview <folder>  write review pictures, at 16 and 32 pixels
    python3 -I game/src/assets/generate-assets.py --output <folder> [--cell 16]   write the outputs elsewhere

Writes fonts/font.png, tiles/beach.png and sprites/surfer.png, each with the provenance.json of its folder, into
game/src/main/resources/com/b3dgs/swellwindow/. Everything is drawn here from integers: no font file, no third-party
material, no generative model, so the images share the license of the repository. The cells of the font follow
Strings.FONT_CHARACTERS, read from Strings.java.

The game uses a grid of 32 pixels for the tiles and the surfer; the font has its own cells of 8 by 12 pixels. The
drawing at 16 pixels stays as the record of the drawing test: --cell 16 writes it, only under --output.
"""
import argparse
import json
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
STRINGS = ROOT / "game/src/main/java/com/b3dgs/swellwindow/Strings.java"
SCRIPT = "game/src/assets/generate-assets.py"
FONT, TILES, SURFER = "fonts/font.png", "tiles/beach.png", "sprites/surfer.png"
IMAGES = (FONT, TILES, SURFER)
# The cell size of the game resources, and every size the tiles and the surfer are drawn for.
CELL, CELLS = 32, (16, 32)


class Rng:
    """A 32-bit xorshift generator: the same numbers on every machine and with every Python."""

    def __init__(self, seed):
        self.state = (seed * 2654435761 + 1013904223) & 0xFFFFFFFF or 1
        for _ in range(8):
            self.next()

    def next(self):
        """The next 32 bits."""
        state = self.state
        state ^= (state << 13) & 0xFFFFFFFF
        state ^= state >> 17
        state ^= (state << 5) & 0xFFFFFFFF
        self.state = state
        return state

    def between(self, low, high):
        """A number from low to high, both included."""
        return low + (self.next() >> 8) % (high - low + 1)

    def pick(self, values):
        """One of the values."""
        return values[self.between(0, len(values) - 1)]


# ---------------------------------------------------------------------------------------------------------- font

FONT_COLUMNS, FONT_WIDTH, FONT_HEIGHT = 16, 8, 12
# In a cell: the first column of a glyph, and the row of the top of a capital. The baseline is the bottom of row 9:
# accents of capitals take the rows 0 and 1, descenders and cedillas the rows 10 and 11.
GLYPH_LEFT, GLYPH_TOP = 1, 3

# One string of 7 rows per glyph, 5 columns (7 for the ligatures), plus 2 rows for the descenders.
GLYPHS = {
    " ": "..... ..... ..... ..... ..... ..... .....",
    "!": "..#.. ..#.. ..#.. ..#.. ..#.. ..... ..#..",
    "\"": ".#.#. .#.#. .#.#. ..... ..... ..... .....",
    "#": ".#.#. .#.#. ##### .#.#. ##### .#.#. .#.#.",
    "$": "..#.. .#### #.#.. .###. ..#.# ####. ..#..",
    "%": "##... ##..# ...#. ..#.. .#... #..## ...##",
    "&": ".##.. #..#. #.#.. .#... #.#.# #..#. .##.#",
    "'": "..#.. ..#.. ..#.. ..... ..... ..... .....",
    "(": "...#. ..#.. .#... .#... .#... ..#.. ...#.",
    ")": ".#... ..#.. ...#. ...#. ...#. ..#.. .#...",
    "*": "..... ..#.. #.#.# .###. #.#.# ..#.. .....",
    "+": "..... ..#.. ..#.. ##### ..#.. ..#.. .....",
    ",": "..... ..... ..... ..... ..... ..##. ..##. ..#.. .....",
    "-": "..... ..... ..... .###. ..... ..... .....",
    ".": "..... ..... ..... ..... ..... ..##. ..##.",
    "/": "....# ....# ...#. ..#.. .#... #.... #....",
    "0": ".###. #...# #..## #.#.# ##..# #...# .###.",
    "1": "..#.. .##.. ..#.. ..#.. ..#.. ..#.. .###.",
    "2": ".###. #...# ....# ...#. ..#.. .#... #####",
    "3": ".###. #...# ....# ..##. ....# #...# .###.",
    "4": "...#. ..##. .#.#. #..#. ##### ...#. ...#.",
    "5": "##### #.... ####. ....# ....# #...# .###.",
    "6": "..##. .#... #.... ####. #...# #...# .###.",
    "7": "##### ....# ...#. ..#.. ..#.. ..#.. ..#..",
    "8": ".###. #...# #...# .###. #...# #...# .###.",
    "9": ".###. #...# #...# .#### ....# ...#. .##..",
    ":": "..... ..##. ..##. ..... ..##. ..##. .....",
    ";": "..... ..##. ..##. ..... ..... ..##. ..##. ..#.. .....",
    "<": "...#. ..#.. .#... #.... .#... ..#.. ...#.",
    "=": "..... ..... ##### ..... ##### ..... .....",
    ">": ".#... ..#.. ...#. ....# ...#. ..#.. .#...",
    "?": ".###. #...# ....# ...#. ..#.. ..... ..#..",
    "@": ".###. #...# #.### #.#.# #.### #.... .####",
    "A": ".###. #...# #...# ##### #...# #...# #...#",
    "B": "####. #...# #...# ####. #...# #...# ####.",
    "C": ".###. #...# #.... #.... #.... #...# .###.",
    "D": "####. #...# #...# #...# #...# #...# ####.",
    "E": "##### #.... #.... ####. #.... #.... #####",
    "F": "##### #.... #.... ####. #.... #.... #....",
    "G": ".###. #...# #.... #.### #...# #...# .###.",
    "H": "#...# #...# #...# ##### #...# #...# #...#",
    "I": ".###. ..#.. ..#.. ..#.. ..#.. ..#.. .###.",
    "J": "..### ...#. ...#. ...#. ...#. #..#. .##..",
    "K": "#...# #..#. #.#.. ##... #.#.. #..#. #...#",
    "L": "#.... #.... #.... #.... #.... #.... #####",
    "M": "#...# ##.## #.#.# #.#.# #...# #...# #...#",
    "N": "#...# ##..# ##..# #.#.# #..## #..## #...#",
    "O": ".###. #...# #...# #...# #...# #...# .###.",
    "P": "####. #...# #...# ####. #.... #.... #....",
    "Q": ".###. #...# #...# #...# #.#.# #..#. .##.#",
    "R": "####. #...# #...# ####. #.#.. #..#. #...#",
    "S": ".###. #...# #.... .###. ....# #...# .###.",
    "T": "##### ..#.. ..#.. ..#.. ..#.. ..#.. ..#..",
    "U": "#...# #...# #...# #...# #...# #...# .###.",
    "V": "#...# #...# #...# #...# #...# .#.#. ..#..",
    "W": "#...# #...# #...# #.#.# #.#.# ##.## #...#",
    "X": "#...# #...# .#.#. ..#.. .#.#. #...# #...#",
    "Y": "#...# #...# .#.#. ..#.. ..#.. ..#.. ..#..",
    "Z": "##### ....# ...#. ..#.. .#... #.... #####",
    "[": ".###. .#... .#... .#... .#... .#... .###.",
    "\\": "#.... #.... .#... ..#.. ...#. ....# ....#",
    "]": ".###. ...#. ...#. ...#. ...#. ...#. .###.",
    "^": "..#.. .#.#. #...# ..... ..... ..... .....",
    "_": "..... ..... ..... ..... ..... ..... ..... ##### .....",
    "`": ".#... ..#.. ..... ..... ..... ..... .....",
    "a": "..... ..... .###. ....# .#### #...# .####",
    "b": "#.... #.... ####. #...# #...# #...# ####.",
    "c": "..... ..... .###. #...# #.... #...# .###.",
    "d": "....# ....# .#### #...# #...# #...# .####",
    "e": "..... ..... .###. #...# ##### #.... .###.",
    "f": "..##. .#..# .#... ###.. .#... .#... .#...",
    "g": "..... ..... .#### #...# #...# #...# .#### ....# .###.",
    "h": "#.... #.... ####. #...# #...# #...# #...#",
    "i": "..#.. ..... .##.. ..#.. ..#.. ..#.. .###.",
    "j": "...#. ..... ..##. ...#. ...#. ...#. ...#. #..#. .##..",
    "k": "#.... #.... #..#. #.#.. ##... #.#.. #..#.",
    "l": ".##.. ..#.. ..#.. ..#.. ..#.. ..#.. .###.",
    "m": "..... ..... ##.#. #.#.# #.#.# #.#.# #.#.#",
    "n": "..... ..... ####. #...# #...# #...# #...#",
    "o": "..... ..... .###. #...# #...# #...# .###.",
    "p": "..... ..... ####. #...# #...# #...# ####. #.... #....",
    "q": "..... ..... .#### #...# #...# #...# .#### ....# ....#",
    "r": "..... ..... #.##. ##..# #.... #.... #....",
    "s": "..... ..... .#### #.... .###. ....# ####.",
    "t": ".#... .#... ###.. .#... .#... .#..# ..##.",
    "u": "..... ..... #...# #...# #...# #...# .####",
    "v": "..... ..... #...# #...# #...# .#.#. ..#..",
    "w": "..... ..... #...# #.#.# #.#.# #.#.# .#.#.",
    "x": "..... ..... #...# .#.#. ..#.. .#.#. #...#",
    "y": "..... ..... #...# #...# #...# #...# .#### ....# .###.",
    "z": "..... ..... ##### ...#. ..#.. .#... #####",
    "{": "...## ..#.. ..#.. .#... ..#.. ..#.. ...##",
    "|": "..#.. ..#.. ..#.. ..#.. ..#.. ..#.. ..#..",
    "}": "##... ..#.. ..#.. ...#. ..#.. ..#.. ##...",
    "~": "..... ..... .#... #.#.# ...#. ..... .....",
    "\u00df": ".##.. #..#. #..#. #.##. #...# #...# #.##.",
    "\u0152": ".###### #..#... #..#... #..###. #..#... #..#... .######",
    "\u0153": "....... ....... .##.##. #..#..# #..#### #..#... .##.###",
    "\u00ab": "..... ..... ..#.# .#.#. #.#.. .#.#. ..#.#",
    "\u00bb": "..... ..... #.#.. .#.#. ..#.# .#.#. #.#..",
    "\u20ac": "..##. .#..# ###.. .#... ###.. .#..# ..##.",
    "\u2019": "..##. ..##. ..#.. ..... ..... ..... .....",
    "\u2026": "..... ..... ..... ..... ..... ..... #.#.#",
    "\u00ba": ".##.. #..#. #..#. #..#. .##.. ..... ####.",
    "\u00aa": ".##.. ...#. .###. #..#. .###. ..... ####.",
}

# The two rows of each accent, over the letter and an empty row.
ACCENTS = {
    "grave": ".#... ..#..",
    "acute": "...#. ..#..",
    "circumflex": "..#.. .#.#.",
    "tilde": ".##.# #.##.",
    "diaeresis": "..... .#.#.",
}
CEDILLA = "..#.. .##.."
DOTLESS = {"i": "..... ..... .##.. ..#.. ..#.. ..#.. .###."}
# Each accent with its letters, base letter first: the composed characters of the languages of the game.
COMPOSED = {
    "grave": "A\u00c0 E\u00c8 I\u00cc O\u00d2 U\u00d9 a\u00e0 e\u00e8 i\u00ec o\u00f2 u\u00f9",
    "acute": "A\u00c1 E\u00c9 I\u00cd O\u00d3 U\u00da a\u00e1 e\u00e9 i\u00ed o\u00f3 u\u00fa",
    "circumflex": "A\u00c2 E\u00ca I\u00ce O\u00d4 U\u00db a\u00e2 e\u00ea i\u00ee o\u00f4 u\u00fb",
    "tilde": "A\u00c3 N\u00d1 O\u00d5 a\u00e3 n\u00f1 o\u00f5",
    "diaeresis": "A\u00c4 E\u00cb I\u00cf O\u00d6 U\u00dc a\u00e4 e\u00eb i\u00ef o\u00f6 u\u00fc",
    "cedilla": "C\u00c7 c\u00e7",
    "inverted": "!\u00a1 ?\u00bf",
}


def lit(rows, top):
    """The lit pixels of glyph rows, in a cell, from a first row."""
    return [(GLYPH_LEFT + x, top + y) for y, row in enumerate(rows.split(" ")) for x, dot in enumerate(row)
            if dot == "#"]


def glyph(character):
    """The lit pixels of a character in its cell, None without a glyph."""
    if character in GLYPHS:
        return lit(GLYPHS[character], GLYPH_TOP)
    for mark, pairs in COMPOSED.items():
        for pair in pairs.split(" "):
            if pair[1] != character:
                continue
            base = pair[0]
            if mark == "inverted":
                # turned upside down, on the x-height and under the baseline as in print
                rows = " ".join(row[::-1] for row in reversed(GLYPHS[base].split(" ")))
                return lit(rows, GLYPH_TOP + 2)
            if mark == "cedilla":
                return lit(GLYPHS[base], GLYPH_TOP) + lit(CEDILLA, GLYPH_TOP + 7)
            top = 0 if base.isupper() else 2
            return lit(DOTLESS.get(base, GLYPHS[base]), GLYPH_TOP) + lit(ACCENTS[mark], top)
    return None


ESCAPES = {"b": "\b", "t": "\t", "n": "\n", "f": "\f", "r": "\r", "s": " ", "\"": "\"", "'": "'", "\\": "\\"}
LITERAL = re.compile(r'\s*"((?:[^"\\\n]|\\.)*)"\s*([+;])')


def java_string(text, name):
    """The value of a Java String constant: one literal, or a concatenation of literals."""
    start = re.search(r"\bString\s+" + re.escape(name) + r"\s*=", text)
    if not start:
        sys.exit(f"{name}: constant not found in {STRINGS.name}")
    position, value, more = start.end(), "", "+"
    while more == "+":
        part = LITERAL.match(text, position)
        if not part:
            sys.exit(f"{name}: not a concatenation of string literals in {STRINGS.name}")
        value += part[1]
        position, more = part.end(), part[2]

    def unescape(match):
        code = match[1]
        if code[0] == "u":
            return chr(int(code.lstrip("u"), 16))
        if code not in ESCAPES:
            sys.exit(f"{name}: unknown escape \\{code} in {STRINGS.name}")
        return ESCAPES[code]
    return re.sub(r"\\(u+[0-9a-fA-F]{4}|.)", unescape, value)


def font_characters():
    """The characters of the font, in the order of its cells."""
    characters = java_string(STRINGS.read_text(encoding="utf-8"), "FONT_CHARACTERS")
    twice = sorted({c for c in characters if characters.count(c) > 1})
    if twice:
        sys.exit(f"FONT_CHARACTERS: {' '.join(twice)} more than once")
    return characters


def font(characters):
    """Font sheet: 16 columns of 8 by 12 cells, opaque white glyphs on a transparent background."""
    missing = [f"{c} (U+{ord(c):04X})" for c in characters if glyph(c) is None]
    if missing:
        sys.exit(f"FONT_CHARACTERS: no glyph in {SCRIPT} for {', '.join(missing)}")
    rows = (len(characters) + FONT_COLUMNS - 1) // FONT_COLUMNS
    sheet = Image.new("RGBA", (FONT_COLUMNS * FONT_WIDTH, rows * FONT_HEIGHT), (0, 0, 0, 0))
    for index, character in enumerate(characters):
        left, top = index % FONT_COLUMNS * FONT_WIDTH, index // FONT_COLUMNS * FONT_HEIGHT
        for x, y in glyph(character):
            sheet.putpixel((left + x, top + y), (255, 255, 255, 255))
    return sheet


# --------------------------------------------------------------------------------------------------------- tiles

VARIANTS = 4
MATERIALS = ("dry-sand", "wet-sand", "shallow-water", "deep-water", "foam")
# The colors of each material, its ground first.
PALETTES = {
    "dry-sand": ((233, 210, 160), (241, 222, 178), (219, 193, 141), (196, 166, 116), (250, 240, 214)),
    "wet-sand": ((177, 151, 115), (166, 140, 107), (189, 165, 131), (202, 184, 155), (143, 119, 93)),
    "shallow-water": ((76, 184, 174), (62, 169, 165), (110, 205, 188), (154, 224, 204), (100, 189, 165)),
    "deep-water": ((31, 91, 146), (24, 77, 130), (18, 64, 114), (47, 110, 164), (68, 133, 181)),
    "foam": ((250, 253, 252), (224, 240, 241), (188, 223, 224), (76, 184, 174), (62, 169, 165)),
}


class Tile:
    """A square of color indices of a palette. A variant only shares with its neighbors what crosses an edge, so
    any variant continues any other: a mark lies inside the tile, or starts on an edge at a place all share."""

    def __init__(self, size, variant, rng):
        self.size = size
        self.variant = variant
        self.rng = rng
        self.cells = {}

    def free(self, pixels, gap):
        """If pixels lie inside the tile, with no mark nearer than the gap (columns, rows)."""
        across, down = gap
        for x, y in pixels:
            if not (0 <= x < self.size and 0 <= y < self.size):
                return False
            for near_y in range(y - down, y + down + 1):
                for near_x in range(x - across, x + across + 1):
                    if (near_x % self.size, near_y % self.size) in self.cells:
                        return False
        return True

    def mark(self, pixels):
        """Draws the pixels (x, y, color) that lie in the tile."""
        for x, y, color in pixels:
            if 0 <= x < self.size and 0 <= y < self.size:
                self.cells[x, y] = color

    def scatter(self, count, gap, shape):
        """Places up to count shapes (a function of the generator giving pixels from 0, 0) where there is room."""
        for _ in range(count):
            for _ in range(60):
                if self.place(shape(self.rng), self.rng.between(0, self.size - 1), self.rng.between(0, self.size - 1),
                              gap):
                    break

    def feature(self, count, gap, shape, across=True, rim=None):
        """Places up to count shapes the eye catches, in another part of the tile in each variant: marks at the same
        place in every variant would draw a grid. across: also from side to side. A rim may be cut by an edge."""
        quarter = self.size // 4
        for index in range(count):
            row = (self.variant * 3 + index * 2) % 4 * quarter
            column = (self.variant * 2 + self.variant // 2 + index * 3) % 4 * quarter if across else 0
            for _ in range(60):
                left = column + self.rng.between(0, (quarter if across else self.size) - 1)
                if self.place(shape(self.rng), left, row + self.rng.between(0, quarter - 1), gap, rim):
                    break

    def place(self, pixels, left, top, gap, rim=None):
        """Draws a shape at a place if there is room for it, all but its rim."""
        placed = [(left + x, top + y, color) for x, y, color in pixels]
        if not self.free([(x, y) for x, y, color in placed if color != rim], gap):
            return False
        self.mark(placed)
        return True


def ripple(rng, length, profile, start=0, bend=5, reach=1):
    """The pixels of a ripple going right from 0, 0: a line that steps up or down by one pixel now and then, painted
    along a profile of (rows below the line, color, pixels shorter at each end). start: 1 to leave whole the left
    end, that continues in the next tile."""
    y, heights, since = 0, [], 0
    for _ in range(length):
        if since >= 2 and rng.between(1, bend) == 1:
            y = max(-reach, min(reach, y + rng.pick((-1, 1))))
            since = 0
        heights.append(y)
        since += 1
    pixels = []
    for below, color, shorter in profile:
        first = 0 if start else shorter
        pixels += [(x, heights[x] + below, color) for x in range(first, length - shorter)]
    return pixels


def crossing(tile, rows, lengths, profile, bend=5):
    """Ripples across the left and right edges, at rows all the variants share: each variant ends them where it
    wants, or runs them from edge to edge."""
    size = tile.size
    for row in rows:
        left = tile.rng.between(*lengths)
        right = tile.rng.between(*lengths)
        to_right = ripple(tile.rng, min(left, size), profile, 1, bend)
        to_left = ripple(tile.rng, min(right, size), profile, 1, bend)
        tile.mark([(x, row + y, color) for x, y, color in to_right])
        tile.mark([(size - 1 - x, row + y, color) for x, y, color in to_left])


def line(low, high, profile, bend=5):
    """A shape: a ripple of a random length."""
    return lambda rng: ripple(rng, rng.between(low, high), profile, 0, bend)


def grain(*choices):
    """A shape: one of the choices, each a tuple of pixels."""
    return lambda rng: rng.pick(choices)


def patch(widths, color, rim=None):
    """A shape: an uneven patch of rows of random widths, each sliding under the one above, with an optional rim
    color one pixel around it, broken here and there."""
    def shape(rng):
        inside, left = set(), 2
        for y, limits in enumerate(widths, 1):
            width = rng.between(*limits)
            inside |= {(x, y) for x in range(left, left + width)}
            left = max(1, left + rng.between(-1, 1))
        pixels = [(x, y, color) for x, y in sorted(inside)]
        if rim is not None:
            around = {(x + dx, y + dy) for x, y in inside for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1))} - inside
            pixels += [(x, y, rim) for x, y in sorted(around) if rng.between(1, 4) > 1]
        return pixels
    return shape


def lace(tile, step, inner, border):
    """Foam torn into lace: strands one pixel wide around holes wider than high, colored at random. The strands are the
    same in every variant and go on across the edges, as do the colors of the holes an edge cuts; the others vary."""
    size, shared = tile.size, Rng(tile.size)
    points = [(x + shared.between(0, step - 1), y + shared.between(0, step - 2))
              for y in range(0, size - step // 2, step - 1) for x in range(0, size - step // 2, step)]

    def owner(x, y):
        def far(index):
            across, down = abs(points[index][0] - x % size), abs(points[index][1] - y % size)
            return min(across, size - across) ** 2 + 2 * min(down, size - down) ** 2, index
        return min(range(len(points)), key=far)
    owners = {(x, y): owner(x, y) for y in range(size + 1) for x in range(size + 1)}
    cut = {index for (x, y), index in owners.items() if x in (0, size - 1) or y in (0, size - 1)}
    colors = [shared.pick(border) if index in cut else tile.rng.pick(inner) for index in range(len(points))]
    tile.mark([(x, y, colors[owners[x, y]]) for y in range(size) for x in range(size)
               if colors[owners[x, y]] and owners[x, y] == owners[x + 1, y] == owners[x, y + 1]])


def dry_sand(tile):
    """Light warm sand: faint wind marks and sparse grains."""
    if tile.size == 16:
        tile.scatter(3, (2, 2), line(3, 5, ((0, 1, 0),)))
        tile.scatter(2, (2, 2), line(2, 4, ((0, 2, 0),)))
        tile.scatter(4, (2, 2), grain(((0, 0, 2),), ((0, 0, 1),), ((0, 0, 3),)))
    else:
        tile.scatter(4, (3, 3), line(5, 10, ((0, 1, 0), (1, 2, 2))))
        tile.scatter(3, (3, 2), line(3, 6, ((0, 1, 0),)))
        tile.scatter(3, (3, 3), grain(((0, 0, 4), (1, 0, 1), (0, 1, 3), (1, 1, 3)), ((0, 0, 2), (1, 0, 3), (1, 1, 3)),
                                      ((0, 0, 1), (1, 0, 3))))
        tile.scatter(16, (2, 2), grain(((0, 0, 2),), ((0, 0, 1),), ((0, 0, 3),), ((0, 0, 2), (1, 1, 2))))


def wet_sand(tile):
    """Dark cool sand: flat sheens of the water left behind and a few grains."""
    if tile.size == 16:
        crossing(tile, (5,), (1, 6), ((0, 2, 0),), 9)
        tile.feature(1, (2, 1), line(5, 9, ((0, 2, 0), (1, 3, 2)), 14), False)
        tile.scatter(1, (2, 2), line(4, 8, ((0, 2, 0),), 9))
        tile.scatter(3, (2, 1), line(3, 6, ((0, 1, 0),), 6))
        tile.scatter(3, (2, 2), grain(((0, 0, 1),), ((0, 0, 4),)))
    else:
        crossing(tile, (6, 21), (2, 11), ((0, 2, 0), (1, 2, 3)), 9)
        tile.feature(3, (3, 1), line(9, 16, ((0, 2, 0), (1, 3, 3), (2, 2, 5)), 16), False)
        tile.scatter(3, (3, 2), line(6, 11, ((0, 2, 0),), 9))
        tile.scatter(6, (2, 2), line(4, 10, ((0, 1, 0),), 6))
        tile.scatter(12, (2, 2), grain(((0, 0, 1),), ((0, 0, 4),), ((0, 0, 4), (1, 0, 1)), ((0, 0, 2), (0, 1, 4))))


def shallow_water(tile):
    """Turquoise water: short soft ripples, the sand showing through in places."""
    if tile.size == 16:
        crossing(tile, (3, 10), (1, 5), ((0, 2, 0), (1, 1, 1)), 3)
        tile.feature(tile.rng.between(1, 2), (1, 1), patch(((2, 4), (3, 6), (2, 4)), 4))
        tile.scatter(2, (2, 1), line(4, 7, ((0, 2, 0), (0, 3, 2), (1, 1, 1)), 3))
        tile.scatter(3, (2, 1), line(2, 5, ((0, 1, 0),), 3))
    else:
        crossing(tile, (5, 13, 25), (2, 9), ((0, 2, 0), (0, 3, 4), (1, 1, 1)), 4)
        tile.feature(tile.rng.between(1, 3), (1, 1), patch(((3, 6), (5, 11), (7, 12), (4, 9), (2, 5)), 4))
        tile.scatter(5, (3, 1), line(7, 12, ((0, 2, 0), (0, 3, 3), (1, 2, 3), (2, 1, 2)), 4))
        tile.scatter(8, (2, 1), line(3, 8, ((0, 1, 0),), 4))
        tile.scatter(6, (2, 2), grain(((0, 0, 4), (1, 0, 4)), ((0, 0, 4), (1, 0, 4), (1, 1, 4)), ((0, 0, 2),)))


def deep_water(tile):
    """Dark blue water: long ripples lying across the way of the swell, lit on top and dark below."""
    if tile.size == 16:
        crossing(tile, (3, 9), (1, 8), ((0, 3, 0), (1, 1, 1)), 5)
        tile.feature(1, (2, 1), line(7, 12, ((0, 3, 0), (0, 4, 3), (1, 2, 1)), 5), False)
        tile.scatter(2, (2, 1), line(4, 8, ((0, 3, 0), (1, 1, 1)), 5))
        tile.scatter(4, (1, 1), line(3, 8, ((0, 1, 0),), 5))
    else:
        crossing(tile, (3, 12, 23), (2, 16), ((0, 3, 0), (1, 1, 0), (2, 2, 3)), 6)
        tile.feature(3, (3, 1), line(13, 22, ((0, 3, 0), (0, 4, 5), (1, 3, 5), (2, 1, 1), (3, 2, 4)), 6), False)
        tile.scatter(4, (3, 1), line(6, 13, ((0, 3, 0), (1, 1, 1)), 6))
        tile.scatter(9, (2, 1), line(5, 13, ((0, 1, 0),), 6))


def foam(tile):
    """Broken water: white lace with soft shades, the shallow water showing through some of its holes."""
    if tile.size == 16:
        lace(tile, 5, (0, 1, 2, 2, 3, 3), (0, 1, 1, 2))
        tile.scatter(3, (1, 1), line(2, 5, ((0, 1, 0),), 3))
    else:
        lace(tile, 6, (0, 1, 1, 2, 2, 3, 3), (0, 1, 1, 2))
        tile.scatter(6, (1, 1), line(3, 8, ((0, 1, 0),), 3))


DRAWINGS = (dry_sand, wet_sand, shallow_water, deep_water, foam)


def tiles(size):
    """Tile sheet: a row per material, in the order of MATERIALS, and a column per variant."""
    sheet = Image.new("RGBA", (VARIANTS * size, len(MATERIALS) * size))
    for row, (material, draw) in enumerate(zip(MATERIALS, DRAWINGS)):
        palette = PALETTES[material]
        for column in range(VARIANTS):
            tile = Tile(size, column, Rng(1000 * size + 100 * row + column))
            draw(tile)
            for y in range(size):
                for x in range(size):
                    sheet.putpixel((column * size + x, row * size + y), palette[tile.cells.get((x, y), 0)] + (255,))
    return sheet


# -------------------------------------------------------------------------------------------------------- surfer

SURFER_COLORS = {
    "k": (38, 34, 52), "c": (236, 92, 70), "C": (196, 62, 60), "w": (255, 240, 206), "W": (228, 200, 164),
    "h": (92, 56, 38), "H": (138, 88, 52), "s": (240, 184, 138), "S": (204, 142, 104),
    "n": (46, 62, 104), "N": (82, 108, 158), "d": (34, 44, 78), "y": (255, 206, 84),
    "f": (250, 253, 252), "F": (188, 223, 224),
}
# The poses, a cell each from the left. In this order they are the entry into the water, backwards the way out of it.
# From the wading on, the board stays where the prone pose has it and the body comes onto it.
POSES = ("walking", "lowering", "wading", "jumping", "lying", "prone")
# The board at 16 pixels: flat, and tilted under the arm.
BOARD_16 = """
...kk...
..kwwk..
..kwwk..
.kcwwCk.
.kcwwCk.
kccwwCCk
kccwwCCk
kccwwCCk
kccwwCCk
kccwwCCk
kccwwCCk
kccwwCCk
.kcwwCk.
.kcwwCk.
..kkkk..
"""
TILTED_16 = """
..kk..
.kwwk.
.kwwk.
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
kcwwCk
.kwwk.
..kk..
"""
# A pose at 16 pixels: the board, its left column, how many of its rows show, and the body drawn over it.
SURFER_16 = {
    "walking": (TILTED_16, 9, 15, """
................
................
................
...SS...........
...nn...........
...NHHhh........
..NNHhhhn.......
.NNNHhhhnnnnnn..
.NNNhhhhnnnnnss.
.NNnyynnn.......
.Nn..nnn........
.ss..nnd........
.s...nnd........
.....SS.........
................
................
"""),
    "lowering": (BOARD_16, 5, 11, """
................
................
................
................
................
................
....ss......ss..
....NN......nn..
...NNN......nn..
...NNHHhh..nnn..
..NNNHhhhnnnnn..
..NNNHhhhnnnnn..
..NNNNhhnnnnn...
...NNNyynnn.....
....Nn..nnd.....
....SS...SS.....
"""),
    "wading": (BOARD_16, 4, 13, """
................
................
................
................
................
................
................
................
...ss......ss...
...NN......nn...
.f.NN.HHhh.nn.f.
f..NNNHhhhnnn..f
fF.NNNHhhhnnn.Ff
f..NNNNhhnnnn..f
.fF.NNNyynnn.Ff.
..fffFFffFFfff..
"""),
    "jumping": (BOARD_16, 4, 15, """
................
................
................
................
................
................
................
......HHhh......
...ss.Hhhh.ss...
..NNs.Hhhh.snn..
..NNNNNhhnnnnn..
...NNNNyynnnn...
.f...NNyynn...f.
f.F..Nn..nd..F.f
.fF..Nn..nd..Ff.
..ff.ss..SS.ff..
"""),
    "lying": (BOARD_16, 4, 15, """
................
....s......s....
...ss......ss...
...NN......nn...
...NN.HHhh.nn...
...NNNHhhhnnn...
....NNHhhhnn....
....NNNhhnnn....
.....NNyynn.....
.....NNyynn.....
......Nyyn......
......Nnnn......
.....NNnnnd.....
.....Nn..nd.....
.....N....d.....
...f.s....S.f...
"""),
    "prone": (BOARD_16, 4, 15, """
................
................
..s.............
..ss............
..NN..HHhh......
..NNN.Hhhh......
...NNNHhhh......
....NNNhhnnn....
.....NNyynnnn...
.....NNyynnnnn..
......Nyyn..nnn.
......Nnnn...nn.
......Nnnn...ss.
......N..d...s..
......N..d......
......s..S......
"""),
}


def surfer_16(pose):
    """The pixels of a pose at 16 pixels, a letter of SURFER_COLORS by place."""
    board, left, visible, body = SURFER_16[pose]
    cells = {(left + x, y): dot for y, row in enumerate(board.split()[:visible]) for x, dot in enumerate(row)}
    cells.update({(x, y): dot for y, row in enumerate(body.split()) for x, dot in enumerate(row) if dot != "."})
    return {place: dot for place, dot in cells.items() if dot != "."}


# The board at 32 pixels: its half width at each row, flat and tilted.
BOARD_32 = (1, 2, 3, 4, 5, 5, 6, 6, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 7, 7, 7, 6, 6, 6, 5, 4)
TILTED_32 = (1, 2, 3, 3, 4, 4, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 5, 5, 5, 5, 5, 4, 4, 3, 2)
# The half widths of the head and of the back, lying and standing.
HEAD_32, LYING_32 = (2, 3, 4, 4, 4, 3, 2), (5, 6, 6, 5, 5, 4, 4, 4, 4, 4)
STANDING_32 = (5, 7, 8, 8, 8, 8, 7, 6, 5)
# A pose at 32 pixels: the board, its middle and how many of its rows show; the legs, then the arms, each the places a
# square of 3 pixels goes through; the back and the head, each its middle, its top and its half widths; the foam, a
# ring by its middle, its two radii and the row it starts from.
SURFER_32 = {
    "walking": ((TILTED_32, 23, 31), (((6, 13), (6, 6)), ((11, 18), (11, 26))),
                (((2, 14), (1, 18), (2, 23)), ((14, 14), (27, 16))),
                (10, 11, STANDING_32), (10, 10, HEAD_32), None),
    "lowering": ((BOARD_32, 18, 23), (((8, 25), (8, 28)), ((14, 25), (14, 29))),
                 (((5, 21), (5, 17), (8, 12)), ((18, 21), (24, 18), (25, 12))),
                 (13, 20, STANDING_32), (13, 18, HEAD_32), None),
    "wading": ((BOARD_32, 16, 26), (),
               (((8, 23), (6, 21), (7, 15)), ((21, 23), (23, 21), (22, 15))),
               (16, 21, STANDING_32), (16, 20, HEAD_32), (16, 25, 14, 6, 19)),
    "jumping": ((BOARD_32, 16, 31), (((12, 25), (10, 29)), ((17, 25), (19, 29))),
                (((9, 20), (4, 20), (7, 15)), ((20, 20), (25, 20), (22, 15))),
                (16, 19, LYING_32[:8]), (16, 14, HEAD_32), (16, 27, 13, 4, 24)),
    "lying": ((BOARD_32, 16, 31), (((12, 20), (10, 29)), ((17, 20), (19, 29))),
              (((9, 12), (6, 8), (8, 1)), ((20, 12), (23, 8), (21, 1))),
              (16, 12, LYING_32), (16, 6, HEAD_32), (16, 28, 10, 3, 28)),
    "prone": ((BOARD_32, 16, 31), (((12, 20), (12, 29)), ((17, 20), (17, 29))),
              (((9, 13), (5, 9), (4, 3)), ((20, 13), (25, 18), (26, 21))),
              (16, 12, LYING_32), (16, 6, HEAD_32), None),
}


def oval(middle, top, halves):
    """The places of rows of the given half widths."""
    return {(x, y) for y, half in enumerate(halves, top) for x in range(middle - half, middle + half)}


def limb(joints, end):
    """The places a square of 3 pixels covers from joint to joint: the sleeve, then the bare end, of end steps."""
    path = []
    for (x, y), (to_x, to_y) in zip(joints, joints[1:]):
        steps = max(abs(to_x - x), abs(to_y - y))
        path += [(x + (2 * (to_x - x) * i + steps) // (2 * steps), y + (2 * (to_y - y) * i + steps) // (2 * steps))
                 for i in range(steps + 1)]
    sleeve, bare = ({(x + dx, y + dy) for x, y in part for dx in range(3) for dy in range(3)}
                    for part in (path[:-end], path[-end:]))
    return sleeve - bare, bare


def shade(cells, pixels, colors):
    """Paints places lit from the left: the colors of their left edge, of their inside and of their right edge."""
    light, middle, dark = colors
    for x, y in pixels:
        cells[x, y] = light if (x - 1, y) not in pixels else dark if (x + 1, y) not in pixels else middle


def surfer_32(pose):
    """The pixels of a pose at 32 pixels, a letter of SURFER_COLORS by place."""
    (halves, middle, visible), legs, arms, back, head, foam = SURFER_32[pose]
    cells, whole = {}, oval(middle, 0, halves)
    inside = {(x, y) for x, y in whole if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= whole}
    shade(cells, whole, "kkk")
    shade(cells, inside, "wcC")
    shade(cells, {(x, y) for x, y in inside if x in (middle - 1, middle)}, "wWW")
    cells = {(x, y): dot for (x, y), dot in cells.items() if y < visible}
    if foam:
        x, y, across, down, first = foam
        rng = Rng(across)
        for row in range(first, 32):
            for column in range(32):
                far = ((2 * column + 1 - 2 * x) * down) ** 2 + ((2 * row + 1 - 2 * y) * across) ** 2
                unit = (2 * across * down) ** 2
                if (column, row) not in cells and 6 * unit <= 10 * far <= 13 * unit and rng.between(1, 6) > 1:
                    cells[column, row] = "f" if 10 * far >= 8 * unit else "F"
    for joints, sleeve_colors, bare_colors in zip(legs, ("Nnn", "nnd"), ("sSS", "sSS")):
        sleeve, bare = limb(joints, 1)
        shade(cells, sleeve, sleeve_colors)
        shade(cells, bare, bare_colors)
    shade(cells, oval(*back), "Nnd")
    for x, y in oval(back[0], back[1] + 1, (1,) * (len(back[2]) - 2)):
        cells[x, y] = "y" if x < back[0] else "n"
    for joints, sleeve_colors in zip(arms, ("NNn", "nnd")):
        sleeve, bare = limb(joints, 3)
        shade(cells, sleeve, sleeve_colors)
        shade(cells, bare, "ssS")
    shade(cells, oval(*head), "Hhh")
    shade(cells, oval(head[0] - 2, head[1] + 1, (1, 1, 1)), "HHH")
    return cells


def surfer(size):
    """The surfer seen from straight above, facing the top, a cell a pose in the order of POSES."""
    image = Image.new("RGBA", (len(POSES) * size, size), (0, 0, 0, 0))
    for index, pose in enumerate(POSES):
        for (x, y), dot in (surfer_16(pose) if size == 16 else surfer_32(pose)).items():
            if not (0 <= x < size and 0 <= y < size):
                raise ValueError(f"{pose} at {size} pixels leaves its cell at {x}, {y}")
            image.putpixel((index * size + x, y), SURFER_COLORS[dot] + (255,))
    return image


# ------------------------------------------------------------------------------------------------------- outputs

def save(image, path):
    """Writes a PNG with fixed options and no metadata."""
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG", optimize=False, compress_level=9)


def provenance_of(name):
    """The path of the provenance file of an image."""
    return name.rpartition("/")[0] + "/provenance.json"


def write(folder, size):
    """Writes every output under a folder."""
    images = {FONT: font(font_characters()), TILES: tiles(size), SURFER: surfer(size)}
    for name in IMAGES:
        save(images[name], folder / name)
        entry = {"author": "Byron 3D Games Studio", "source": "generated", "license": "GPL-3.0-or-later",
                 "tools": ["Python 3", f"Pillow {PIL.__version__}", SCRIPT], "comment": "No generative model."}
        content = {"format": "game.provenance", "version": 1, "files": {name.rpartition("/")[2]: entry}}
        text = json.dumps(content, indent=2) + "\n"
        (folder / provenance_of(name)).write_bytes(text.encode("utf-8"))


def decoded(path):
    """The size and the pixels of an image."""
    with Image.open(path) as image:
        return image.size, image.convert("RGBA").tobytes()


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first, CELL)
        write(second, CELL)
        for name in IMAGES:
            for output in (name, provenance_of(name)):
                if (first / output).read_bytes() != (second / output).read_bytes():
                    found.append(f"{output}: two runs differ")
                if not (committed / output).is_file():
                    found.append(f"{output}: not committed, run {SCRIPT}")
                elif output == name and decoded(first / output) != decoded(committed / output):
                    found.append(f"{output}: the committed pixels are not those of {SCRIPT}")
                elif output != name and (first / output).read_bytes() != (committed / output).read_bytes():
                    found.append(f"{output}: the committed file is not the one of {SCRIPT} with Pillow "
                                 f"{PIL.__version__}")
    return found


# ------------------------------------------------------------------------------------------------------- preview

SENTENCES = ("Swell Window 0123456789", "\u00c0\u00c9\u00ce\u00d5\u00dc \u00e7\u00f1\u00df \u0153 \u00bf\u00a1 "
             "\u00ab\u20ac\u00bb \u2026")
# The mock beach: 40 by 22 cells, the rows of each material from the top, and the cells of the surfers in halves.
MOCK_COLUMNS = 40
MOCK_BANDS = (("deep-water", 8), ("shallow-water", 5), ("foam", 2), ("wet-sand", 3), ("dry-sand", 4))
MOCK_SURFERS = ((14, 7), (37, 11), (61, 5), (24, 20), (55, 22), (44, 27), (20, 27), (11, 32), (50, 33), (68, 38),
                (29, 40))
# The mock entry into the water: 3 cells wide, the ground of each row from the top.
ENTRY_ROWS, ENTRY_COLUMNS = ("shallow-water", "shallow-water", "shallow-water", "wet-sand", "dry-sand"), 3


def enlarged(image, factor):
    """An image enlarged without smoothing."""
    return image.resize((image.width * factor, image.height * factor), Image.Resampling.NEAREST)


def mock(sheet, size, grounds, columns, rng):
    """A ground of random variants of the tiles, a material a row."""
    ground = Image.new("RGBA", (columns * size, len(grounds) * size))
    for row, material in enumerate(grounds):
        source = MATERIALS.index(material) * size
        for column in range(columns):
            left = rng.between(0, VARIANTS - 1) * size
            ground.paste(sheet.crop((left, source, left + size, source + size)), (column * size, row * size))
    return ground


def cell(sheet, size, index):
    """A cell of the first row of a sheet."""
    return sheet.crop((index * size, 0, (index + 1) * size, size))


def preview_beach(size):
    """A mock beach with a few surfers: walking on the sand, entering through the foam, prone in the water."""
    grounds = [material for material, rows in MOCK_BANDS for _ in range(rows)]
    sprites, beach = surfer(size), mock(tiles(size), size, grounds, MOCK_COLUMNS, Rng(77))
    for index, (x, y) in enumerate(MOCK_SURFERS):
        # the ground under the middle of the surfer
        ground = grounds[(y + 1) // 2]
        pose = ("walking" if ground.endswith("sand") else
                ("wading", "jumping")[index % 2] if ground == "foam" else "prone")
        beach.alpha_composite(cell(sprites, size, POSES.index(pose)), (x * size // 2, y * size // 2))
    return beach.convert("RGB")


def preview_entry(size):
    """The frames of the entry into the water, then of the way out, walked from the sand to the water."""
    sprites, ground = surfer(size), mock(tiles(size), size, ENTRY_ROWS, ENTRY_COLUMNS, Rng(5))
    frames = []
    for index in range(len(POSES)):
        frame = ground.copy()
        frame.alpha_composite(cell(sprites, size, index), (size, (50 - 9 * index) * size // 16))
        frames.append(enlarged(frame, 128 // size).convert("RGB"))
    return frames + frames[::-1]


def preview_sheet(size):
    """The tile sheet, and the poses of the surfer under it, enlarged to the same width at every size, on a gray."""
    factor, gap = 128 // size, 16
    sheet, sprites = enlarged(tiles(size), factor), surfer(size)
    picture = Image.new("RGBA", (len(POSES) * (128 + gap) + gap, sheet.height + 128 + 3 * gap), (128, 128, 128, 255))
    picture.alpha_composite(sheet, (gap, gap))
    for index in range(len(POSES)):
        picture.alpha_composite(enlarged(cell(sprites, size, index), factor),
                                (gap + index * (128 + gap), sheet.height + 2 * gap))
    return picture.convert("RGB")


def preview_font():
    """The sample sentences and every character, drawn with the font sheet."""
    characters = font_characters()
    sheet = font(characters)
    lines = list(SENTENCES) + [characters[i:i + 32] for i in range(0, len(characters), 32)]
    step = FONT_HEIGHT + 2
    picture = Image.new("RGBA", (34 * FONT_WIDTH, len(lines) * step + FONT_WIDTH), (16, 32, 72, 255))
    for row, text in enumerate(lines):
        for column, character in enumerate(text):
            index = characters.index(character)
            left, top = index % FONT_COLUMNS * FONT_WIDTH, index // FONT_COLUMNS * FONT_HEIGHT
            cell = sheet.crop((left, top, left + FONT_WIDTH, top + FONT_HEIGHT))
            picture.alpha_composite(cell, ((column + 1) * FONT_WIDTH, row * step + 4))
    return enlarged(picture, 3).convert("RGB")


def preview(folder):
    """Writes the review pictures."""
    for size in CELLS:
        save(preview_beach(size), folder / f"tiles-{size}.png")
        save(preview_sheet(size), folder / f"sheet-{size}.png")
        first, *others = [frame.quantize(256, dither=Image.Dither.NONE) for frame in preview_entry(size)]
        first.save(folder / f"surfer-entry-{size}.gif", save_all=True, append_images=others, duration=140, loop=0)
    save(preview_font(), folder / "font.png")


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the images of the game into its resources.")
    parser.add_argument("--cell", type=int, choices=CELLS, default=CELL, help=f"pixels of a tile and of the surfer, {CELL} in the resources")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write review pictures only, at every size")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(IMAGES)} image(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        preview(options.preview)
        return 0
    if options.cell != CELL and options.output is None:
        parser.error(f"the resources have cells of {CELL} pixels: --cell {options.cell} needs --output <folder>")
    write(options.output or RESOURCES, options.cell)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
