#!/usr/bin/env python3
"""Generates the images of Swell Window (font, beach tiles, surfer, waves) and the data of its tiles and sprites.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-assets.py                     write the game resources (cells of 32 pixels)
    python3 -I game/src/assets/generate-assets.py --check             check them: same bytes twice, pixels as committed
    python3 -I game/src/assets/generate-assets.py --preview <folder>  write review pictures, at 16 and 32 pixels
    python3 -I game/src/assets/generate-assets.py --output <folder> [--cell 16]   write the outputs elsewhere

Writes fonts/font.png, tiles/beach.png, tiles/beach.json, tiles/beach-terrains.json, sprites/surfer.png,
sprites/surfer.json and sprites/waves.png, with the provenance.json of their folders, into
game/src/main/resources/com/b3dgs/swellwindow/. Everything is drawn here from fixed seeds: no font file, no
third-party material, no generative model, so the images share the license of the repository. The cells of the
font follow Strings.FONT_CHARACTERS, read from Strings.java.

The game uses a grid of 32 pixels for the tiles and the surfer; the font has its own cells of 8 by 12 pixels. The
drawing at 16 pixels stays as the record of the drawing test: --cell 16 writes it, only under --output. It keeps the
five plain materials, a row each, and the six plain poses of the surfer: the dune, the splash, the transitions, the
animations of the surfer and the data files exist at 32 pixels only.

Layout of tiles/beach.png, 64 columns by 44 rows of cells of 32 pixels, the terrains from the land to the ocean:
    row   0        dune        a block, its borders over dry sand
    row   1        dry sand    columns 0 to 3: the plain tile and its variants; no border, its neighbors draw them
    row   2        wet sand    a block, its borders over dry sand
    rows  3 to 10  splash      a block a row, 8 frames, its borders over wet sand
    rows 11 to 34  water       a block a row, 24 frames, its borders over splash
    rows 35 to 42  deep water  a block a row, 8 frames, its borders over water
    row  43        foam        columns 0 to 3: the breaking waves
The columns 4 to 63 of the rows 1 and 43 are transparent; every other cell is opaque. A block is 64 tiles:
    columns  0 to 15  a straight border on one side, 4 variants each: north, east, south, west (north is the top)
    columns 16 to 31  the plain tile and 3 variants, the outer corners (borders on two sides: north-east, south-east,
                      south-west, north-west), the inner corners (a border on one corner, in the same order), the
                      strips (borders north and south, then east and west) of 2 variants each
    columns 32 to 63  the 32 other shapes of a cell among its 8 neighbors, in the order of SHAPES
The sea moves in a loop of TICKS steps, one clock for every tile, so that a border stays in step with the plain tiles
beside it. The ripples of the water and of the deep water drift toward the shore, each one growing, then shrinking, over
RIPPLE_TICKS steps: 8 frames. The splash surges up the sand and slips back once in a loop: 8 frames of SURGE_TICKS steps
each. A border of the water shows both, so it has a frame a step. The rules only name the first frame of a tile, the one
a map holds; the tileset file gives the others.
tiles/beach.json is the tileset file of the engine (lionengine.tileset): the grid of the sheet, its rules file and the
frames of the animated tiles.
tiles/beach-terrains.json is that rules file (lionengine.autotile, version 2): the terrains by name with their tiles,
the variants of a tile, and the tile of each shape. No game code needs a tile number.
A border is drawn inside the cells of the terrain that has it, up to the plain tile of the other one. So a cell of
splash, water or deep water may only touch, sides and corners, cells at most one terrain nearer to the land.

Layout of sprites/surfer.png, 4 columns by 5 rows of cells of 32 pixels, transparent, the surfer seen from straight
above and facing the top (the ocean), an animation a row, its frames from the left:
    row 0  stand   1 frame   the board under the right arm, the feet side by side
    row 1  walk    4 frames  a loop: the left foot in front, passing, the right foot in front, passing
    row 2  enter   4 frames  once: lowering the board, wading behind it, jumping on, lying; backwards for the way out
    row 3  float   1 frame   lying on the board, the hands under the chin
    row 4  paddle  4 frames  a loop: the left arm in front, pulling, the right arm in front, pulling
The other cells of the rows 0 and 3 are transparent. The board has one place in stand and walk, and one from the second
frame of enter to the end of paddle; only the limbs and the water at the hands move there.
sprites/surfer.json is the sheet definition file of the engine (lionengine.sheet): the grid, the pivot at the center of
a cell, to turn the surfer to where it goes, and the animations by the names above.

Layout of sprites/waves.png, 256 pixels wide, transparent, every part continuing from its right edge to its left one:
    rows    0 to  191  the swell lines, 8 strips of 24 rows from the smallest wave to the largest: darker water
    rows  192 to  383  the foam fronts, 8 strips of 24 rows from the smallest wave to the largest
    rows  384 to 1023  the foam left behind, 5 squares of 128 rows from the freshest to the last lace; each continues
                       from its bottom to its top too, and the foam of one is inside the foam of the one before
    rows 1024 to 1071  the edge of the swash on the sand, 4 strips of 12 rows from the freshest to the last
The crest is the bottom of the row 18 of a strip of 24, the edge of the water the one of the row 8 of a strip of 12.
The land is under it. The game cuts the strips in narrow columns, each at the place of the wave there.
"""
import argparse
import functools
import json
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
STRINGS = ROOT / "game/src/main/java/com/b3dgs/swellwindow/Strings.java"
SCRIPT = "game/src/assets/generate-assets.py"
FONT, TILES, SURFER, WAVES = "fonts/font.png", "tiles/beach.png", "sprites/surfer.png", "sprites/waves.png"
TILESET, RULES, MOVES = "tiles/beach.json", "tiles/beach-terrains.json", "sprites/surfer.json"
IMAGES = (FONT, TILES, SURFER, WAVES)
OUTPUTS = (FONT, TILES, TILESET, RULES, SURFER, MOVES, WAVES)
# The images drawn at every size.
SIZED = (FONT, TILES, SURFER)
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
    # the three last ones: the blades of the grass, from their foot
    "dune": ((239, 223, 187), (248, 238, 211), (224, 204, 163), (205, 181, 138), (98, 116, 68), (136, 150, 86),
             (182, 187, 116)),
    # thin water over the wet sand, then its foam
    "splash": ((132, 190, 174), (146, 184, 162), (168, 214, 198), (212, 234, 231), (250, 253, 252)),
}


# The loop of the sea, in steps of so many seconds: 9.6 seconds, near the period of a swell.
TICKS, TICK_SECONDS = 24, 0.4
# The steps of a ripple from its birth to its end, then at each one how far it is down and which part of it shows.
RIPPLE_TICKS = 8
RIPPLE_LIFE = ((-2, 0.35), (-1, 0.75), (-1, 1.0), (0, 1.0), (0, 1.0), (1, 1.0), (1, 0.75), (2, 0.35))
# The steps of a frame of the splash, and how far it is up the sand in each frame, in pixels: fast up, slowly back.
SURGE_TICKS = 3
SURGES = (-1.5, 0.0, 1.5, 2.0, 1.5, 0.5, -0.5, -1.2)


class Tile:
    """A square of color indices of a palette. A variant only shares with its neighbors what crosses an edge, so
    any variant continues any other: a mark lies inside the tile, or starts on an edge at a place all share."""

    def __init__(self, size, variant, rng):
        self.size = size
        self.variant = variant
        self.rng = rng
        self.cells = {}
        # the pixels of each tuft of grass
        self.tufts = []
        # the marks that never move, then the ripples: pixels, first step, column they shrink to, half their width
        self.still, self.ripples = {}, []
        self.phases = Rng(8800 + variant)
        # the cells at each surge of the splash
        self.surges = []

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

    def mark(self, pixels, ripple=None):
        """Draws the pixels (x, y, color) that lie in the tile. ripple: for a mark that moves, its first step, the
        column it shrinks to and half its width."""
        inside = {(x, y): color for x, y, color in pixels if 0 <= x < self.size and 0 <= y < self.size}
        self.cells.update(inside)
        if ripple:
            self.ripples.append((inside, *ripple))
        else:
            self.still.update(inside)

    def at(self, tick):
        """The cells at a step of the loop: the ripples drift down, toward the shore."""
        if self.surges:
            return self.surges[tick // SURGE_TICKS]
        cells = dict(self.still)
        for pixels, phase, middle, half in self.ripples:
            down, part = RIPPLE_LIFE[(tick + phase) % RIPPLE_TICKS]
            cells.update({(x, y + down): color for (x, y), color in pixels.items()
                          if abs(x - middle) <= half * part and 0 <= y + down < self.size})
        return cells

    def scatter(self, count, gap, shape, moving=False):
        """Places up to count shapes (a function of the generator giving pixels from 0, 0) where there is room."""
        for _ in range(count):
            for _ in range(60):
                if self.place(shape(self.rng), self.rng.between(0, self.size - 1), self.rng.between(0, self.size - 1),
                              gap, moving=moving):
                    break

    def feature(self, count, gap, shape, across=True, moving=False, rim=None):
        """Places up to count shapes the eye catches, in another part of the tile in each variant: marks at the same
        place in every variant would draw a grid. across: also from side to side. A rim may be cut by an edge."""
        quarter = self.size // 4
        for index in range(count):
            row = (self.variant * 3 + index * 2) % 4 * quarter
            column = (self.variant * 2 + self.variant // 2 + index * 3) % 4 * quarter if across else 0
            for _ in range(60):
                left = column + self.rng.between(0, (quarter if across else self.size) - 1)
                if self.place(shape(self.rng), left, row + self.rng.between(0, quarter - 1), gap, moving,
                              rim):
                    break

    def place(self, pixels, left, top, gap, moving=False, rim=None):
        """Draws a shape at a place if there is room for it, all but its rim."""
        placed = [(left + x, top + y, color) for x, y, color in pixels]
        if not self.free([(x, y) for x, y, color in placed if color != rim], gap):
            return False
        half = (max(x for x, _, _ in pixels) + 1) / 2
        self.mark(placed, (self.phases.between(0, RIPPLE_TICKS - 1), left + half - 0.5, half) if moving else None)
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


def crossing(tile, rows, lengths, profile, bend=5, moving=False):
    """Ripples across the left and right edges, at rows all the variants share: each variant ends them where it
    wants, or runs them from edge to edge. A ripple that moves has the same steps in every variant."""
    size = tile.size
    for row in rows:
        left = tile.rng.between(*lengths)
        right = tile.rng.between(*lengths)
        to_right = ripple(tile.rng, min(left, size), profile, 1, bend)
        to_left = ripple(tile.rng, min(right, size), profile, 1, bend)
        phase = Rng(40 + row).between(0, RIPPLE_TICKS - 1)
        tile.mark([(x, row + y, color) for x, y, color in to_right], (phase, 0, left) if moving else None)
        tile.mark([(size - 1 - x, row + y, color) for x, y, color in to_left],
                  (phase, size - 1, right) if moving else None)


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
        crossing(tile, (5, 13, 25), (2, 9), ((0, 2, 0), (0, 3, 4), (1, 1, 1)), 4, True)
        tile.feature(tile.rng.between(1, 3), (1, 1), patch(((3, 6), (5, 11), (7, 12), (4, 9), (2, 5)), 4))
        tile.scatter(5, (3, 1), line(7, 12, ((0, 2, 0), (0, 3, 3), (1, 2, 3), (2, 1, 2)), 4), True)
        tile.scatter(8, (2, 1), line(3, 8, ((0, 1, 0),), 4), True)
        tile.scatter(6, (2, 2), grain(((0, 0, 4), (1, 0, 4)), ((0, 0, 4), (1, 0, 4), (1, 1, 4)), ((0, 0, 2),)))


def deep_water(tile):
    """Dark blue water: long ripples lying across the way of the swell, lit on top and dark below."""
    if tile.size == 16:
        crossing(tile, (3, 9), (1, 8), ((0, 3, 0), (1, 1, 1)), 5)
        tile.feature(1, (2, 1), line(7, 12, ((0, 3, 0), (0, 4, 3), (1, 2, 1)), 5), False)
        tile.scatter(2, (2, 1), line(4, 8, ((0, 3, 0), (1, 1, 1)), 5))
        tile.scatter(4, (1, 1), line(3, 8, ((0, 1, 0),), 5))
    else:
        crossing(tile, (3, 12, 23), (2, 16), ((0, 3, 0), (1, 1, 0), (2, 2, 3)), 6, True)
        tile.feature(3, (3, 1), line(13, 22, ((0, 3, 0), (0, 4, 5), (1, 3, 5), (2, 1, 1), (3, 2, 4)), 6), False, True)
        tile.scatter(4, (3, 1), line(6, 13, ((0, 3, 0), (1, 1, 1)), 6), True)
        tile.scatter(9, (2, 1), line(5, 13, ((0, 1, 0),), 6), True)


def foam(tile):
    """Broken water: white lace with soft shades, the shallow water showing through some of its holes."""
    if tile.size == 16:
        lace(tile, 5, (0, 1, 2, 2, 3, 3), (0, 1, 1, 2))
        tile.scatter(3, (1, 1), line(2, 5, ((0, 1, 0),), 3))
    else:
        lace(tile, 6, (0, 1, 1, 2, 2, 3, 3), (0, 1, 1, 2))
        tile.scatter(6, (1, 1), line(3, 8, ((0, 1, 0),), 3))


DRAWINGS = (dry_sand, wet_sand, shallow_water, deep_water, foam)


def materials(size):
    """The plain materials: a row each, in the order of MATERIALS, and a column per variant."""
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


# ------------------------------------------------------------------------------------------------------- terrains

# The terrains of the tile map, from the land to the ocean.
TERRAINS = ("dune", "dry-sand", "wet-sand", "splash", "water", "deep-water")
# The terrain under the borders of each terrain that draws some.
UNDER = {"dune": "dry-sand", "wet-sand": "dry-sand", "splash": "wet-sand", "water": "splash", "deep-water": "water"}
# The steps of the loop each animated terrain has a frame at, a row of the sheet each.
FRAMES = {"splash": range(0, TICKS, SURGE_TICKS), "water": range(TICKS), "deep-water": range(RIPPLE_TICKS)}
STILL = (0,)
# The first row of each terrain in the sheet, and of the foam, that is no terrain of the map.
FIRST_ROWS = {"dune": 0, "dry-sand": 1, "wet-sand": 2, "splash": 3, "water": 11, "deep-water": 35, "foam": 43}
SHEET_COLUMNS, SHEET_ROWS = 64, 44
# The number each terrain had in the first sheet, 16 columns wide: the seed of its borders.
SEEDS = {"dune": 0, "wet-sand": 5, "splash": 9, "water": 13, "deep-water": 17}
# The neighbors of a cell as the engine numbers them, a bit each from the north, clockwise.
NORTH, NORTH_EAST, EAST, SOUTH_EAST, SOUTH, SOUTH_WEST, WEST, NORTH_WEST = (1 << bit for bit in range(8))
ALL = 255
SIDES = (NORTH, EAST, SOUTH, WEST)
# Each corner with the two sides it lies between.
CORNERS = {NORTH_EAST: NORTH | EAST, SOUTH_EAST: SOUTH | EAST, SOUTH_WEST: SOUTH | WEST, NORTH_WEST: NORTH | WEST}


def shape_of(neighbors):
    """The shape of a cell: its neighbors of the same terrain, a corner only between two sides of the terrain, since
    a border on a side hides the corners of that side. 47 shapes stand for the 256 sets of neighbors."""
    return neighbors & ~sum(corner for corner, sides in CORNERS.items() if neighbors & sides != sides)


def block():
    """The shape of each tile of a block, a border toward each neighbor that is missing. The first tile of a shape is
    the one of its rule, the others its variants."""
    straight = [shape_of(ALL & ~side) for side in SIDES for _ in range(4)]
    second = [ALL] * VARIANTS + [shape_of(ALL & ~sides) for sides in CORNERS.values()]
    second += [ALL & ~corner for corner in CORNERS]
    second += [shape_of(ALL & ~sides) for sides in (NORTH | SOUTH, EAST | WEST) for _ in range(2)]
    others = {shape_of(neighbors) for neighbors in range(ALL + 1)} - set(straight + second)
    return tuple(straight + second + sorted(others, reverse=True))


SHAPES = block()


def terrain_tiles(name):
    """The tiles of a terrain, or of the foam, in the sheet, and the shape of each: their first frame."""
    first = FIRST_ROWS[name] * SHEET_COLUMNS
    return [(first + index, shape) for index, shape in enumerate(SHAPES if name in UNDER else (ALL,) * VARIANTS)]


TUFTS = (
    ("...l.....", ".l.g..l..", "..g.d.g.l", "l.gdg.dg.", ".g.dgdg..", "..gddgdg.", "...sddsss"),
    ("..l...l..", "...g..g..", ".l.gd.d.l", "..g.dgdg.", "g..gdddg.", ".gdgdgd..", "..sdddsss"),
    ("..l....", "l.g..l.", ".gd.g..", ".gdgd.g", "..dgdg.", "..sddss"),
    (".l..l", ".g.g.", "gdg.g", ".ddg.", ".sdss"),
    ("l....", ".g.l.", ".gdg.", "..dss"),
    (".l.", "g.g", ".ds"),
)
GRASS = {"s": 3, "d": 4, "g": 5, "l": 6}


def tuft(choices):
    """A shape: one of the tufts of marram grass."""
    return lambda rng: [(x, y, GRASS[dot]) for y, row in enumerate(rng.pick(choices)) for x, dot in enumerate(row)
                        if dot != "."]


def animations():
    """The frames of each animated tile, a list a step: the clock is the same for all, the loop shorter for some."""
    result = {}
    for name, steps in FRAMES.items():
        # the splash keeps a frame for some steps
        rows = [row for row in range(len(steps)) for _ in range(steps.step)]
        for number, _ in terrain_tiles(name):
            result[number] = [number + row * SHEET_COLUMNS for row in rows]
    return result


def dune(tile):
    """Pale dry sand of the dune: small wind ripples and tufts of marram grass."""
    crossing(tile, (4, 14, 25), (3, 12), ((0, 1, 0), (1, 2, 1)), 3)
    # a clump here, a lone tuft there: as many in every variant would draw a grid
    for choices in ((), (TUFTS[:2], TUFTS[3:5]), (TUFTS[4:],), (TUFTS[2:4],))[tile.variant]:
        for _ in range(60):
            near = next(iter(tile.tufts[0])) if tile.tufts else None
            left, top = tile.rng.between(0, CELL - 5), tile.rng.between(0, CELL - 5)
            if near and max(abs(left - near[0]), abs(top - near[1])) > 11:
                continue
            pixels = tuft(choices)(tile.rng)
            if tile.place(pixels, left, top, (1, 1)):
                tile.tufts.append({(left + x, top + y): color for x, y, color in pixels})
                break
    tile.scatter(6, (2, 2), line(5, 11, ((0, 1, 0), (1, 2, 1)), 3))
    tile.scatter(5, (2, 2), line(3, 6, ((0, 2, 0),), 3))
    tile.scatter(8, (2, 2), grain(((0, 0, 3),), ((0, 0, 1),), ((0, 0, 2), (1, 0, 2))))


def splash(tile):
    """The swash: a thin sheet of water, the wet sand showing through, under torn strands of foam and bubbles."""
    size, shared, step = tile.size, Rng(tile.size + 7), 8
    points = []
    for y in range(0, size, step):
        for x in range(0, size, step):
            place = [(x + rng.between(0, step - 1), y + rng.between(0, step - 1)) for rng in (shared, tile.rng)]
            # the points near an edge are those of every variant: the strands go on in the next tile
            inside = x not in (0, size - step) and y not in (0, size - step)
            if (tile.rng if inside else shared).between(1, 4) > 1:
                points.append(place[inside])

    def noise(*octaves):
        return Field.shared(shared.next(), octaves).blended(Field(tile.rng, octaves), ALL)
    bend_x, bend_y, torn = noise((8, 8, 1)), noise((8, 8, 1)), noise((16, 16, 1), (8, 8, 2))
    patches, whole = Field(tile.rng, ((16, 8, 2), (4, 4, 1))).scaled(), inner(ALL)

    def owner(x, y):
        place = x % size, y % size
        x, y = x + 4 * bend_x[place], y + 3 * bend_y[place]

        def far(index):
            across, down = abs(points[index][0] - x) % size, abs(points[index][1] - y) % size
            return min(across, size - across) ** 2 + 2 * min(down, size - down) ** 2, index
        return min(range(len(points)), key=far)
    owners = {(x, y): owner(x, y) for y in range(size + 1) for x in range(size + 1)}
    strands = {(x, y) for y in range(size) for x in range(size)
               if owners[x, y] != owners[x + 1, y] or owners[x, y] != owners[x, y + 1]}

    def net(surge):
        """The foam and the sand under it: the net tears as the water slips back."""
        cells, tear = {}, -0.08 - 0.05 * surge
        for y in range(size):
            for x in range(size):
                if (x, y) in strands and torn[x, y] > tear:
                    cells[x, y] = 4 if torn[x, y] > tear + 0.2 else 3
                elif patches.values[x, y] * whole[x, y] > 0.5:
                    cells[x, y] = 1
                elif patches.values[x, y] * whole[x, y] < -0.7:
                    cells[x, y] = 3
        return cells
    tile.cells = net(0)
    tile.still = {}
    tile.scatter(7, (1, 1), line(4, 9, ((0, 2, 0),), 4))
    tile.scatter(9, (1, 1), grain(((0, 0, 4),), ((0, 0, 3),), ((0, 0, 4), (1, 0, 3)), ((0, 0, 3), (1, 1, 4))))
    for surge in SURGES:
        # the net goes on from the bottom to the top, where all the variants have the same one
        down = round(surge)
        cells = {(x, (y + down) % size): color for (x, y), color in net(surge).items()}
        cells.update({(x, y + down): color for (x, y), color in tile.still.items() if 0 <= y + down < size})
        tile.surges.append(cells)


def smooth(value):
    """A number from 0 to 1 eased at both ends."""
    value = min(1.0, max(0.0, value))
    return value * value * (3 - 2 * value)


PLACES = tuple((x, y) for y in range(CELL) for x in range(CELL))


@functools.cache
def inner(shape):
    """How much each pixel of a cell belongs to it alone, from 0 at the sides where the terrain goes on to 1 inside."""
    result = {}
    for x, y in PLACES:
        away, part = {NORTH: y, EAST: CELL - 1 - x, SOUTH: CELL - 1 - y, WEST: x}, 1.0
        for side in SIDES:
            if shape & side:
                part *= smooth(away[side] / 9)
        result[x, y] = part
    return result


class Field:
    """Smooth noise around 0 over a tile, that goes on from an edge to the opposite one."""

    def __init__(self, rng, octaves):
        """Adds octaves of (columns, rows, weight): the pixels between two random values, dividing the tile."""
        lines = [[0.0] * CELL for _ in range(CELL)]
        for across, down, weight in octaves:
            columns, rows = CELL // across, CELL // down
            right = [smooth((x % across + 0.5) / across) for x in range(across)]
            knots = []
            for _ in range(rows):
                row = [weight * rng.between(-1000, 1000) for _ in range(columns)]
                knots.append([row[x // across] + (row[(x // across + 1) % columns] - row[x // across])
                              * right[x % across] for x in range(CELL)])
            for y, pixels in enumerate(lines):
                upper, lower = knots[y // down], knots[(y // down + 1) % rows]
                below = smooth((y % down + 0.5) / down)
                for x in range(CELL):
                    pixels[x] += upper[x] + (lower[x] - upper[x]) * below
        scale = 1000 * sum(weight for _, _, weight in octaves)
        self.values = {(x, y): lines[y][x] / scale for x, y in PLACES}

    @staticmethod
    @functools.cache
    def shared(seed, octaves):
        """A field with no lean along any edge: every tile has its values there, a lean would draw the grid."""
        rng = Rng(seed)
        while True:
            field = Field(rng, octaves)
            edges = [[field.values[at, y] for y in range(CELL)] for at in (0, CELL - 1)]
            edges += [[field.values[x, at] for x in range(CELL)] for at in (0, CELL - 1)]
            if all(abs(sum(edge)) < 0.05 * CELL for edge in edges):
                return field

    def scaled(self):
        """The same relief from -1 to 1, so that no tile is flat."""
        most = max(abs(value) for value in self.values.values())
        self.values = {place: value / most for place, value in self.values.items()}
        return self

    def folded(self):
        """Broad round bumps with narrow creases between them, from -1 to 1."""
        self.values = {place: 2 * min(1.0, 1.35 * math.sqrt(abs(value))) - 1 for place, value in self.values.items()}
        return self

    def blended(self, own, shape):
        """The values of this field at the sides where the terrain goes on, those of another one farther inside: tiles
        that share this field continue each other there."""
        part = inner(shape)
        return {place: value + part[place] * (own.values[place] - value) for place, value in self.values.items()}


@functools.cache
def distances(shape):
    """How far each pixel of a cell is from the neighbors of the other terrain, the outer corners rounded. Two cells
    side by side agree on the edge they share."""
    result = {}
    for y in range(CELL):
        for x in range(CELL):
            away = {NORTH: y + 0.5, EAST: CELL - x - 0.5, SOUTH: CELL - y - 0.5, WEST: x + 0.5}
            near = [away[side] for side in SIDES if not shape & side] + [float(CELL)]
            for corner, sides in CORNERS.items():
                one, other = (away[side] for side in SIDES if sides & side)
                if not shape & sides:
                    # the arc ends before a border on the opposite side
                    radius = 28 if shape & (ALL & ~sides) & sum(SIDES) == sum(SIDES) & ~sides else CELL / 2
                    if one < radius and other < radius:
                        near.append(radius - math.sqrt((radius - one) ** 2 + (radius - other) ** 2))
                elif shape & sides == sides and not shape & corner:
                    near.append(math.sqrt(one ** 2 + other ** 2))
            result[x, y] = min(near)
    return result


def mixed(one, other, part, whole):
    """A color between two, at a part of the whole way."""
    return tuple((a * (whole - part) + b * part + whole // 2) // whole for a, b in zip(one, other))


class Border:
    """What the pixels of a border are chosen from: the plain tiles of both terrains at a step, the noise, and how far
    the splash is up the sand."""

    def __init__(self, tiles_of, noises, shape, surge):
        self.over, self.under = tiles_of
        self.wave, self.fine, self.inner = *noises, inner(shape)
        self.surge = surge


def past(border, place, away, middle, reach):
    """How far a pixel is inside its terrain, past an edge that wanders around a distance from the other cells. Middle
    plus reach under half a cell keeps some terrain between two edges."""
    return away - middle - reach * border.wave[place]


def dune_border(border, place, away):
    """The foot of the dune: a dark damp rim, its shade on the dune and a broken one on the sand."""
    _, light, shade_, dark = PALETTES["dune"][:4]
    sand, fine = PALETTES["dry-sand"], border.fine[place]
    inside = past(border, place, away, 8.5, 5)
    if inside < -3:
        return border.under[place]
    if inside < 0:
        return sand[2] if fine * 3 > -inside - 1.5 else border.under[place]
    if inside < 1.6:
        return sand[3] if fine > -0.35 else dark
    if inside < 3.4:
        return dark if fine > -0.1 else shade_
    if inside < 5.5:
        return shade_ if fine > -0.1 else border.over[place]
    return light if inside < 7 and fine > 0.15 else border.over[place]


def wet_border(border, place, away):
    """The edge of the wet sand: damp patches on the dry sand, a dark irregular line, then a thin sheen."""
    wet, dry, fine = PALETTES["wet-sand"], PALETTES["dry-sand"], border.fine[place]
    inside = past(border, place, away, 9.5, 6.4)
    if inside < -4.5:
        return border.under[place]
    if inside < 0:
        # drier toward the other cells, that are plain
        damp = fine * 4 - inside + 1.5 * max(0.0, 3 - away)
        return mixed(dry[2], wet[2], 1, 2) if damp < 1.3 else dry[2] if damp < 3 else border.under[place]
    if inside < 1.4:
        return wet[4] if fine > -0.2 else wet[1]
    if inside < 2.6:
        return wet[1]
    if inside < 4.2 and fine > -0.05:
        return wet[3] if inside > 3 else wet[2]
    return border.over[place]


def splash_border(border, place, away):
    """The front of the swash: rounded tongues edged with foam, bubbles left on the wet sand, a second line of foam
    behind the first. It goes nearer to the other cells with the surge."""
    wet, thin, fine = PALETTES["wet-sand"], PALETTES["splash"], border.fine[place]
    # the noise folded: round tongues toward the land, narrow creases between them
    inside = past(border, place, away, 9.5 - border.surge, -4.5)
    if inside < -1.6:
        bubble = away > 2 and -5 < inside < -2.4 and fine > 0.52
        return thin[3] if bubble else wet[2] if inside > -3 and fine < -0.25 else border.under[place]
    if inside < 0:
        return wet[4] if fine > -0.4 else wet[1]
    if inside < 2.4:
        return thin[4] if fine < 0.5 else thin[3]
    if inside < 3.8:
        return thin[3] if fine > -0.1 else thin[2]
    if inside < 8:
        return thin[2] if fine > 0.42 else thin[1] if fine < -0.5 else thin[0]
    if inside < 9.6 and fine > -0.15:
        return thin[4] if fine > 0.1 else thin[3]
    return border.over[place]


def water_border(border, place, away):
    """The swash going back to the water: its net of foam breaks up and fades while the ripples come."""
    thin, water, fine = PALETTES["splash"], PALETTES["water"], border.fine[place]
    part = (away - 2 + 4 * border.wave[place]) / 20
    under, over = border.under[place], border.over[place]
    if under in thin[3:] and part < 0.95:
        if fine > part * 1.7 - 0.95:
            return under if part < 0.4 else thin[3] if part < 0.65 else water[3]
    if part < 0.25:
        return thin[0] if under in thin[3:] else under
    if part < 0.6:
        ground = mixed(thin[0], water[0], 1 if part < 0.42 else 2, 3)
        return water[2] if over in water[2:4] and part > 0.35 else ground
    return over


def deep_border(border, place, away):
    """The bottom going down: the turquoise turns blue by uneven steps, with light patches of sand left behind."""
    steps = 6
    noise = 6 * border.wave[place] + 2 * border.fine[place]
    step = math.floor((away - 1 + noise * smooth(away / 9)) / 24 * steps)
    if 1 < step < steps and border.fine[place] * border.inner[place] > 0.35:
        step -= 2
    if step <= 0:
        return border.under[place]
    if step >= steps:
        return border.over[place]
    water, deep = PALETTES["water"], PALETTES["deep-water"]
    if step <= 2:
        # the ripples of the shallow water, each color toward the one it becomes
        index = water.index(border.under[place])
        return mixed(water[index], deep[(0, 1, 3, 4, 3)[index]], step, steps)
    index = deep.index(border.over[place])
    return mixed(water[(0, 1, 1, 2, 2)[index]], deep[index], step, steps)


# How each border is drawn: the drawing of a pixel, then the octaves of its shape and of its details.
BORDERS = {
    "dune": (dune_border, ((16, 16, 3), (8, 8, 2), (4, 4, 1)), ((4, 4, 1), (2, 2, 2))),
    "wet-sand": (wet_border, ((16, 16, 5), (8, 8, 2), (4, 4, 0.5)), ((8, 4, 2), (4, 2, 2))),
    "splash": (splash_border, ((16, 16, 5), (8, 8, 1)), ((4, 4, 1), (2, 2, 2))),
    "water": (water_border, ((16, 16, 2), (8, 8, 2)), ((8, 4, 2), (4, 2, 2))),
    "deep-water": (deep_border, ((16, 16, 3), (16, 8, 2), (8, 4, 0.5)), ((8, 2, 1), (4, 2, 1))),
}
GROUNDS = {"dune": dune, "dry-sand": dry_sand, "wet-sand": wet_sand, "splash": splash, "water": shallow_water,
           "deep-water": deep_water, "foam": foam}
PALETTES["water"] = PALETTES["shallow-water"]


def plain(name):
    """The variants of the plain tile of a terrain. Those of the first materials are the ones of materials()."""
    made = []
    row = DRAWINGS.index(GROUNDS[name]) if GROUNDS[name] in DRAWINGS else len(DRAWINGS) + tuple(GROUNDS).index(name)
    for variant in range(VARIANTS):
        tile = Tile(CELL, variant, Rng(1000 * CELL + 100 * row + variant))
        GROUNDS[name](tile)
        made.append(tile)
    return made


def colored(tile, palette, tick, without=()):
    """The color of each pixel of a tile at a step of the loop, its ground in place of some."""
    cells = tile.at(tick)
    return {place: palette[0 if place in without else cells.get(place, 0)] for place in PLACES}


def bordered(name, index, shape, grounds, shared):
    """The pixels of a tile of a block with a border, at each step the terrain has a frame at."""
    rng = Rng(7200000 + 1000 * SEEDS[name] + index)
    draw, *octaves = BORDERS[name]
    over, under = grounds[name][index % VARIANTS], grounds[UNDER[name]][rng.between(0, VARIANTS - 1)]
    wave, fine = Field(rng, octaves[0]), Field(rng, octaves[1])
    wave = shared[0].blended(wave.scaled().folded() if name == "splash" else wave.scaled(), shape)
    fine = shared[1].blended(fine, shape)
    grass, away, frames = set().union(*over.tufts), distances(shape), []
    for tick in FRAMES.get(name, STILL):
        plains = (colored(over, PALETTES[name], tick, grass), colored(under, PALETTES[UNDER[name]], tick))
        border = Border(plains, (wave, fine), shape, SURGES[tick // SURGE_TICKS])
        cells = {place: draw(border, place, away[place]) for place in away}
        if name == "dune":
            plant(cells, over, rng, {place: past(border, place, away[place], 8.5, 5) for place in away})
        frames.append(cells)
    return frames


def plant(cells, over, rng, inside):
    """Grows the grass of a dune over its border: the tufts of the plain tile whose foot is on the dune, then smaller
    ones along the rim, thinning out on the sand."""
    palette, taken = PALETTES["dune"], set()

    def grow(pixels):
        if any((x + dx, y + dy) in taken for x, y in pixels for dx in (-1, 0, 1) for dy in (-1, 0, 1)):
            return False
        taken.update(pixels)
        cells.update({place: palette[color] for place, color in pixels.items()})
        return True
    for pixels in over.tufts:
        foot = [place for place in pixels if pixels[place] == 3]
        if min(inside[place] for place in foot) > 1:
            grow(pixels)
    for low, high, count, choices in ((0, 6, rng.between(0, 1), TUFTS[1:4]), (0, 5, rng.between(0, 1), TUFTS[3:]),
                                      (-4, 0, rng.between(0, 1), TUFTS[5:])):
        for _ in range(40):
            left, top, shape = rng.between(1, CELL - 7), rng.between(1, CELL - 7), tuft(choices)(rng)
            pixels = {(left + x, top + y): color for x, y, color in shape}
            foot = max(pixels, key=lambda place: (place[1], place[0]))
            if count and pixels.keys() <= inside.keys() and low <= inside[foot] < high and grow(pixels):
                count -= 1


def tiles(size):
    """The tile sheet: the terrains and their borders as the top of this file lays them out, or at 16 pixels the
    plain materials."""
    if size != CELL:
        return materials(size)
    sheet = Image.new("RGBA", (SHEET_COLUMNS * CELL, SHEET_ROWS * CELL), (0, 0, 0, 0))
    grounds = {name: plain(name) for name in FIRST_ROWS}
    for name, first in FIRST_ROWS.items():
        shared = [Field.shared(9000 + 10 * SEEDS[name] + part, octaves)
                  for part, octaves in enumerate(BORDERS[name][1:])] if name in UNDER else []
        for number, shape in terrain_tiles(name):
            index = number - first * SHEET_COLUMNS
            frames = [colored(grounds[name][index % VARIANTS], PALETTES[name], tick)
                      for tick in FRAMES.get(name, STILL)] if shape == ALL \
                else bordered(name, index, shape, grounds, shared)
            for row, pixels in enumerate(frames, first):
                drawn = Image.new("RGBA", (CELL, CELL))
                drawn.putdata([pixels[place] + (255,) for place in PLACES])
                sheet.paste(drawn, (index * CELL, row * CELL))
    return sheet


def tileset():
    """The tileset file of the engine: the grid of the sheet, the rules of its borders and its animated tiles."""
    return {"format": "lionengine.tileset", "version": 1, "image": TILES, "cellWidth": CELL, "cellHeight": CELL,
            "columns": SHEET_COLUMNS, "rows": SHEET_ROWS, "autoTileRules": RULES,
            "tiles": [{"tile": number, "animation": {"frames": frames, "frameDuration": TICK_SECONDS, "loop": "loop"}}
                      for number, frames in animations().items()]}


def rules():
    """The auto-tiling rules file of the engine. A terrain counts as its own every one farther in the ocean: it goes
    on whole under their borders. The foam is listed last, so that the game finds its tiles as those of a terrain."""
    terrains, variants, shapes = [], [], []
    for name in TERRAINS + ("foam",):
        numbers = terrain_tiles(name)
        terrain = {"name": name, "tiles": [{"first": numbers[0][0], "last": numbers[-1][0]}]}
        farther = TERRAINS[TERRAINS.index(name) + 1:] if name in UNDER and name != "dune" else ()
        if farther:
            terrain["joins"] = list(farther)
        terrains.append(terrain)
        by_shape = {}
        for number, shape in numbers:
            by_shape.setdefault(shape, []).append(number)
        for shape, (first, *others) in by_shape.items():
            if others:
                variants.append({"tile": first, "variants": others})
            care = sum(SIDES) | sum(corner for corner, sides in CORNERS.items() if shape & sides == sides)
            shapes.append({"terrain": name, "neighbors": shape, "care": care if name in UNDER else 0, "tile": first})
    return {"format": "lionengine.autotile", "version": 2,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "terrains": terrains, "variants": variants, "rules": shapes}


# -------------------------------------------------------------------------------------------------------- surfer

SURFER_COLORS = {
    "k": (38, 34, 52), "c": (236, 92, 70), "C": (196, 62, 60), "w": (255, 240, 206), "W": (228, 200, 164),
    "h": (92, 56, 38), "H": (138, 88, 52), "s": (240, 184, 138), "S": (204, 142, 104),
    "n": (46, 62, 104), "N": (82, 108, 158), "d": (34, 44, 78), "y": (255, 206, 84),
    "f": (250, 253, 252), "F": (188, 223, 224),
}
# The poses at 16 pixels, a cell each from the left: the record of the drawing test, which keeps its six plain poses and
# has no animation. In this order they are the entry into the water, backwards the way out of it. From the wading on,
# the board stays where the prone pose has it and the body comes onto it.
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


# The animations of the sheet of 32 pixels, a row each from the top: their poses, a cell each from the left, the seconds
# of a frame, and how they play. The game drives the entry itself from the progress of the transition, backwards for the
# way out of the water; its duration is the one of Tuning.PLAYER_TRANSITION_SECONDS over its frames.
ANIMATIONS = {
    "stand": (("standing",), 1.0, "loop"),
    "walk": (("left-step", "left-passing", "right-step", "right-passing"), 0.12, "loop"),
    "enter": (("lowering", "wading", "jumping", "lying"), 0.15, "once"),
    "float": (("floating",), 1.0, "loop"),
    "paddle": (("left-reach", "left-pull", "right-reach", "right-pull"), 0.18, "loop"),
}
SURFER_COLUMNS = max(len(poses) for poses, _, _ in ANIMATIONS.values())
# The board at 32 pixels: its half width at each row, flat, half tilted on the way down, and tilted under the arm.
BOARD_32 = (1, 2, 3, 4, 5, 5, 6, 6, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 7, 7, 7, 6, 6, 6, 5, 4)
HALF_32 = (1, 2, 3, 4, 4, 5, 5, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 6, 6, 6, 6, 6, 5, 5, 4, 3)
TILTED_32 = (1, 2, 3, 3, 4, 4, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 5, 5, 5, 5, 5, 4, 4, 3, 2)
# The half widths of the head and of the back, lying and standing.
HEAD_32, LYING_32 = (2, 3, 4, 4, 4, 3, 2), (5, 6, 6, 5, 5, 4, 4, 4, 4, 4)
STANDING_32 = (5, 7, 8, 8, 8, 8, 7, 6, 5)


def walking(left, right, arm):
    """A pose on the feet, the board under the right arm: only the legs and the left arm move."""
    return ((TILTED_32, 23, 31), (left, right), (arm, ((14, 14), (27, 16))), (10, 11, STANDING_32), (10, 10, HEAD_32),
            None)


def prone(left, right, wake):
    """A pose lying on the board, the feet together: only the arms move, and the water at the hands."""
    return ((BOARD_32, 16, 31), (((13, 20), (13, 29)), ((16, 20), (16, 29))), (left, right), (16, 12, LYING_32),
            (16, 6, HEAD_32), wake)


def mirrored(joints):
    """The joints of a limb on the other side of the board."""
    return tuple((29 - x, y) for x, y in joints)


def splash_of(rows, left):
    """The places of the water at a hand, from rows of letters and their first place, and on the other side too."""
    column, top = left
    drops = {(column + x, top + y): dot for y, row in enumerate(rows) for x, dot in enumerate(row) if dot != "."}
    return drops, {(31 - x, y): dot for (x, y), dot in drops.items()}


# The arm of a stroke, on the left: reaching forward, pulling through the water, at the hip, and coming back over it.
REACH, PULL = ((9, 13), (5, 9), (4, 3)), ((9, 13), (3, 12), (2, 17))
HIP, RETURN = ((9, 13), (4, 17), (4, 22)), ((9, 13), (4, 14), (1, 10))
REACH_WAKE = splash_of(("..f.f..", ".f...f.", "f.FFF.f", ".F...F.", "F.....F"), (2, 0))
PULL_WAKE = splash_of(("f.....", "F....F", "f....f", "F....F", "f....F", "ff..ff", ".fFff.", "..F.F.", ".F..f."),
                      (0, 14))
HIP_WAKE = splash_of((".f...f", "f....f", "F...fF", "ff.ffF", ".fFff.", "..fF..", "..F...", ".F.f.."), (2, 21))
# A pose at 32 pixels: the board, its middle and how many of its rows show; the legs, then the arms, each the places a
# square of 3 pixels goes through; the back and the head, each its middle, its top and its half widths; the foam, a
# ring by its middle, its two radii and the row it starts from, or the letters of the water by place.
SURFER_32 = {
    "standing": walking(((7, 17), (7, 19)), ((10, 17), (10, 19)), ((2, 13), (1, 15), (1, 17))),
    # A foot in front, the other one behind, the free arm against its leg; then the foot behind lifted past the other.
    "left-step": walking(((6, 13), (6, 6)), ((11, 18), (11, 26)), ((2, 14), (1, 18), (2, 23))),
    "left-passing": walking(((6, 13), (6, 15)), ((11, 18), (11, 21)), ((2, 14), (1, 17), (2, 19))),
    "right-step": walking(((6, 18), (6, 26)), ((11, 13), (11, 6)), ((2, 14), (1, 11), (3, 7))),
    "right-passing": walking(((6, 18), (6, 21)), ((11, 13), (11, 15)), ((2, 14), (1, 16), (2, 18))),
    "lowering": ((HALF_32, 20, 31), (((8, 21), (8, 26)), ((13, 21), (13, 27))),
                 (((5, 18), (5, 13), (12, 10)), ((17, 18), (24, 14))),
                 (12, 16, STANDING_32), (12, 14, HEAD_32), None),
    "wading": ((BOARD_32, 16, 26), (),
               (((8, 23), (6, 21), (7, 15)), ((21, 23), (23, 21), (22, 15))),
               (16, 21, STANDING_32), (16, 20, HEAD_32), (16, 25, 14, 6, 19)),
    "jumping": ((BOARD_32, 16, 31), (((12, 25), (10, 29)), ((17, 25), (19, 29))),
                (((9, 20), (4, 20), (7, 15)), ((20, 20), (25, 20), (22, 15))),
                (16, 19, LYING_32[:8]), (16, 14, HEAD_32), (16, 27, 13, 4, 24)),
    "lying": ((BOARD_32, 16, 31), (((12, 20), (10, 29)), ((17, 20), (19, 29))),
              (((9, 12), (6, 8), (8, 1)), ((20, 12), (23, 8), (21, 1))),
              (16, 12, LYING_32), (16, 6, HEAD_32), (16, 28, 10, 3, 28)),
    # The hands under the chin.
    "floating": prone(((9, 13), (6, 9), (12, 5)), mirrored(((9, 13), (6, 9), (12, 5))), None),
    "left-reach": prone(REACH, mirrored(HIP), {**REACH_WAKE[0], **HIP_WAKE[1]}),
    "left-pull": prone(PULL, mirrored(RETURN), PULL_WAKE[0]),
    "right-reach": prone(HIP, mirrored(REACH), {**HIP_WAKE[0], **REACH_WAKE[1]}),
    "right-pull": prone(RETURN, mirrored(PULL), PULL_WAKE[1]),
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
    if isinstance(foam, dict):
        cells.update((place, dot) for place, dot in foam.items() if place not in cells)
    elif foam:
        x, y, across, down, first = foam
        rng = Rng(across)
        for row in range(first, 32):
            for column in range(32):
                far = ((2 * column + 1 - 2 * x) * down) ** 2 + ((2 * row + 1 - 2 * y) * across) ** 2
                unit = (2 * across * down) ** 2
                if (column, row) not in cells and 6 * unit <= 10 * far <= 13 * unit and rng.between(1, 6) > 1:
                    cells[column, row] = "f" if 10 * far >= 8 * unit else "F"
    for joints, sleeve_colors, bare_colors in zip(legs, ("Nnd", "nnd"), ("sSS", "sSS")):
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
    """The surfer seen from straight above, facing the top, a cell a pose: a row an animation in the order of
    ANIMATIONS, at 16 pixels a single row in the order of POSES."""
    rows, draw = (((POSES,), surfer_16) if size == 16 else
                  ([poses for poses, _, _ in ANIMATIONS.values()], surfer_32))
    image = Image.new("RGBA", (max(map(len, rows)) * size, len(rows) * size), (0, 0, 0, 0))
    for row, poses in enumerate(rows):
        for column, pose in enumerate(poses):
            for (x, y), dot in draw(pose).items():
                if not (0 <= x < size and 0 <= y < size):
                    raise ValueError(f"{pose} at {size} pixels leaves its cell at {x}, {y}")
                image.putpixel((column * size + x, row * size + y), SURFER_COLORS[dot] + (255,))
    return image


def surfer_frames(name):
    """The cells of an animation in the sheet of 32 pixels, counted by rows from the top left one."""
    first = list(ANIMATIONS).index(name) * SURFER_COLUMNS
    return list(range(first, first + len(ANIMATIONS[name][0])))


def surfer_sheet():
    """The sheet definition file of the engine: the grid of the surfer, turned about the center of a cell, and its
    animations."""
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": SURFER, "cellWidth": CELL, "cellHeight": CELL, "columns": SURFER_COLUMNS, "rows": len(ANIMATIONS),
            "pivotX": CELL // 2, "pivotY": CELL // 2,
            "animations": {name: {"frames": surfer_frames(name), "frameDuration": seconds, "loop": loop}
                           for name, (_, seconds, loop) in ANIMATIONS.items()}}


# --------------------------------------------------------------------------------------------------------- waves

WAVES_WIDTH, WAVE_SIZES, WAVE_ROWS, WAVE_CREST = 256, 8, 24, 18
TRAIL_AGES, TRAIL_ROWS = 5, 128
SWASH_AGES, SWASH_ROWS, SWASH_EDGE = 4, 12, 8
WAVES_HEIGHT = 2 * WAVE_SIZES * WAVE_ROWS + TRAIL_AGES * TRAIL_ROWS + SWASH_AGES * SWASH_ROWS
# Darker water, then the back of the swell that takes the light; white foam, then its shades down to the water.
SWELL_DARK, SWELL_LIGHT = (10, 52, 96), (150, 222, 210)
FOAM_COLORS = ((250, 253, 252), (224, 240, 241), (188, 223, 224))
FOAM_SHADOW = (14, 72, 104)
# The size of the holes of the foam left behind, and at each age how much of a strand is left, in hundredths.
TRAIL_HOLES, TRAIL_LEFT, TRAIL_ALPHA = (16, 8), (96, 64, 42, 33, 26), (255, 255, 240, 215, 170)


def bends(rng, length, step, reach):
    """Heights that bend smoothly between random knots, from -reach to reach in hundredths, the end joining the start."""
    knots = [rng.between(-100, 100) for _ in range(length // step)]
    heights = []
    for x in range(length):
        part = x % step * 1000 // step
        part = part * part * (3000 - 2 * part) // 1000000
        one, other = knots[x // step], knots[(x // step + 1) % len(knots)]
        heights.append((one * 1000 + (other - one) * part) * reach // 100000)
    return heights


def near(hundredths):
    """The nearest whole number of a number in hundredths."""
    return (hundredths + 50) // 100


def swell_strip(rng, size):
    """The swell line of a wave: a band darker toward the land, its edges uneven, fainter in places for the smallest
    waves; over it, for the largest ones, the lighter back of the wave."""
    pixels = {}
    thick, strength = 350 + 125 * size, 52 + 15 * size
    long, short, faint = (bends(rng, WAVES_WIDTH, step, reach) for step, reach in ((32, 100), (8, 60), (32, 100)))
    light = bends(rng, WAVES_WIDTH, 16, 100)
    for x in range(WAVES_WIDTH):
        left = min(100, 62 + 13 * size - faint[x] * max(0, 55 - 11 * size) // 100)
        bottom = WAVE_CREST + near(long[x] // 2 + short[x] // 2)
        top = bottom - near(thick + long[x] - short[x])
        for y in range(top, bottom + 1):
            band = (y - top) * 4 // max(1, bottom - top + 1)
            pixels[x, y] = SWELL_DARK + (strength * (45, 70, 90, 100)[band] * left // 10000,)
        if size >= 2 and light[x] > 30 - 10 * size:
            pixels[x, top - 1] = SWELL_LIGHT + (40 + 14 * size,)
    return pixels


def front_strip(rng, size):
    """The foam front of a broken wave: white water in lumps, shaded at its foot, torn at its back."""
    pixels = {}
    thick = 260 + 165 * size
    lumps, back = bends(rng, WAVES_WIDTH, 8, 80 + 15 * size), bends(rng, WAVES_WIDTH, 4, 120 + 12 * size)
    for x in range(WAVES_WIDTH):
        bottom = WAVE_CREST + near(lumps[x])
        top = min(bottom - 1, WAVE_CREST - near(thick + back[x]))
        for y in range(top, bottom + 1):
            foot = bottom - y
            shade = 2 if foot == 0 else 1 if foot == 1 and size > 1 or rng.between(1, 7) == 1 else 0
            if y - top > 1 or rng.between(1, 3) > 1:
                pixels[x, y] = FOAM_COLORS[shade] + (255,)
        for y in range(bottom + 1, bottom + 2 + size // 4):
            pixels[x, y] = FOAM_SHADOW + (95,)
    return pixels


def trail_field(rng):
    """How far each pixel of the foam left behind is from a strand, in hundredths: holes between random points, the
    edges joining the opposite ones."""
    across, down = TRAIL_HOLES
    columns, rows = WAVES_WIDTH // across, TRAIL_ROWS // down
    points = {(column, row): (column * across + rng.between(0, across - 1), row * down + rng.between(0, down - 1))
              for row in range(rows) for column in range(columns)}
    field = {}
    for y in range(TRAIL_ROWS):
        for x in range(WAVES_WIDTH):
            first = second = 1 << 30
            for row in range(y // down - 1, y // down + 2):
                for column in range(x // across - 1, x // across + 2):
                    left, top = points[column % columns, row % rows]
                    away = abs(left - x) % WAVES_WIDTH, abs(top - y) % TRAIL_ROWS
                    far = min(away[0], WAVES_WIDTH - away[0]) ** 2 + 4 * min(away[1], TRAIL_ROWS - away[1]) ** 2
                    if far < first:
                        first, second = far, first
                    elif far < second:
                        second = far
            field[x, y] = 100 * (math.isqrt(100 * second) - math.isqrt(100 * first)) // 110
    return field


def trail(field, wide, age):
    """The foam left behind at an age: the strands get thinner, and more and more so in some places, up to nothing."""
    pixels = {}
    for (x, y), far in field.items():
        # below 0, so that a place left without foam at an age stays without it at the next ones
        patch = (wide[0][(x + y * 2) % WAVES_WIDTH] + wide[1][(y * 4 - x) % WAVES_WIDTH] - 200) // 2
        left = TRAIL_LEFT[age] * (110 + patch * (20 + 22 * age) // 100) // 100
        if far < left:
            shade = 0 if far * 10 < left * 6 else 1 if far * 10 < left * 9 else 2
            pixels[x, y] = FOAM_COLORS[shade] + (TRAIL_ALPHA[age],)
    return pixels


def swash_strip(rng, age):
    """The edge of the water on the sand: a thin white line, then only pieces of it."""
    pixels = {}
    edge, torn = bends(rng, WAVES_WIDTH, 16, 200), bends(rng, WAVES_WIDTH, 8, 100)
    for x in range(WAVES_WIDTH):
        if torn[x] > 90 - 45 * age:
            continue
        bottom = SWASH_EDGE + near(edge[x])
        for y, shade in ((bottom, 0), (bottom - 1, 1 if age else 0), (bottom - 2, 2)):
            if shade < 2 or torn[x] < 20 - 30 * age:
                pixels[x, y] = FOAM_COLORS[shade] + ((255, 235, 200, 150)[age],)
    return pixels


def waves():
    """The sheet of the waves: strips and squares under each other."""
    image = Image.new("RGBA", (WAVES_WIDTH, WAVES_HEIGHT), (0, 0, 0, 0))
    field = trail_field(Rng(410))
    wide = bends(Rng(420), WAVES_WIDTH, 32, 100), bends(Rng(421), WAVES_WIDTH, 16, 100)
    parts = [(WAVE_ROWS, swell_strip(Rng(430), size)) for size in range(WAVE_SIZES)]
    parts += [(WAVE_ROWS, front_strip(Rng(440), size)) for size in range(WAVE_SIZES)]
    parts += [(TRAIL_ROWS, trail(field, wide, age)) for age in range(TRAIL_AGES)]
    parts += [(SWASH_ROWS, swash_strip(Rng(450), age)) for age in range(SWASH_AGES)]
    top = 0
    for rows, pixels in parts:
        for (x, y), color in pixels.items():
            if not 0 <= y < rows:
                raise ValueError(f"a wave leaves its strip at {x}, {y}, under {top}")
            image.putpixel((x, top + y), color)
        top += rows
    return image


# ------------------------------------------------------------------------------------------------------- outputs

def save(image, path):
    """Writes a PNG with fixed options and no metadata."""
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG", optimize=False, compress_level=9)


def provenance_of(name):
    """The path of the provenance file of an output."""
    return name.rpartition("/")[0] + "/provenance.json"


def json_bytes(content):
    """A data file: two spaces, the members in their order, a line feed at the end."""
    return (json.dumps(content, indent=2) + "\n").encode("utf-8")


def outputs_of(size):
    """The outputs at a cell size: the data files and the waves are for the grid of the game only."""
    return OUTPUTS if size == CELL else SIZED


def write(folder, size):
    """Writes every output under a folder."""
    images = {FONT: font(font_characters()), TILES: tiles(size), SURFER: surfer(size)}
    if size == CELL:
        images[WAVES] = waves()
    data, provenance = {TILESET: tileset(), RULES: rules(), MOVES: surfer_sheet()}, {}
    for name in outputs_of(size):
        if name in images:
            save(images[name], folder / name)
        else:
            (folder / name).write_bytes(json_bytes(data[name]))
        tools = ["Python 3", f"Pillow {PIL.__version__}", SCRIPT] if name in images else ["Python 3", SCRIPT]
        entry = {"author": "Byron 3D Games Studio", "source": "generated", "license": "GPL-3.0-or-later",
                 "tools": tools, "comment": "No generative model."}
        provenance.setdefault(provenance_of(name), {})[name.rpartition("/")[2]] = entry
    for name, files in provenance.items():
        (folder / name).write_bytes(json_bytes({"format": "game.provenance", "version": 1, "files": files}))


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
        for output in dict.fromkeys(output for name in OUTPUTS for output in (name, provenance_of(name))):
            if (first / output).read_bytes() != (second / output).read_bytes():
                found.append(f"{output}: two runs differ")
            if not (committed / output).is_file():
                found.append(f"{output}: not committed, run {SCRIPT}")
            elif output in IMAGES and decoded(first / output) != decoded(committed / output):
                found.append(f"{output}: the committed pixels are not those of {SCRIPT}")
            elif output not in IMAGES and (first / output).read_bytes() != (committed / output).read_bytes():
                found.append(f"{output}: the committed file is not the one of {SCRIPT} with Pillow "
                             f"{PIL.__version__}")
    return found


# ------------------------------------------------------------------------------------------------------- preview

SENTENCES = ("Swell Window 0123456789", "\u00c0\u00c9\u00ce\u00d5\u00dc \u00e7\u00f1\u00df \u0153 \u00bf\u00a1 "
             "\u00ab\u20ac\u00bb \u2026")
# The mock beach at 16 pixels: 40 by 22 cells, the rows of each material from the top, and the cells of the surfers in
# halves.
MOCK_COLUMNS = 40
MOCK_BANDS = (("deep-water", 8), ("shallow-water", 5), ("foam", 2), ("wet-sand", 3), ("dry-sand", 4))
MOCK_SURFERS = ((14, 7), (37, 11), (61, 5), (24, 20), (55, 22), (44, 27), (20, 27), (11, 32), (50, 33), (68, 38),
                (29, 40))
# The mock entry into the water: 3 cells wide, the ground of each row from the top.
ENTRY_ROWS, ENTRY_COLUMNS = ("shallow-water", "shallow-water", "shallow-water", "wet-sand", "dry-sand"), 3
# The same at 32 pixels, longer for the animations, and the quarter turns, clockwise, of the four main directions.
WALK_ROWS, TURNS = ("shallow-water",) * 4 + ("wet-sand",) + ("dry-sand",) * 2, range(4)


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
    """A cell of a sheet, counted by rows from the top left one."""
    left, top = index * size % sheet.width, index * size // sheet.width * size
    return sheet.crop((left, top, left + size, top + size))


def preview_beach(size):
    """The mock beach at 16 pixels with surfers: walking on the sand, entering through the foam, prone in the water."""
    grounds = [material for material, rows in MOCK_BANDS for _ in range(rows)]
    sprites, beach = surfer(size), mock(materials(size), size, grounds, MOCK_COLUMNS, Rng(77))
    for index, (x, y) in enumerate(MOCK_SURFERS):
        # the ground under the middle of the surfer
        ground = grounds[(y + 1) // 2]
        pose = ("walking" if ground.endswith("sand") else
                ("wading", "jumping")[index % 2] if ground == "foam" else "prone")
        beach.alpha_composite(cell(sprites, size, POSES.index(pose)), (x * size // 2, y * size // 2))
    return beach.convert("RGB")


def preview_poses():
    """The frames of the entry into the water at 16 pixels, then of the way out, a pose each."""
    size = 16
    sprites, ground = surfer(size), mock(materials(size), size, ENTRY_ROWS, ENTRY_COLUMNS, Rng(5))
    frames = []
    for index in range(len(POSES)):
        frame = ground.copy()
        frame.alpha_composite(cell(sprites, size, index), (size, 50 - 9 * index))
        frames.append(enlarged(frame, 128 // size).convert("RGB"))
    return frames + frames[::-1]


def played(name, times=1):
    """The cells of an animation played some times, each with its duration in milliseconds."""
    return [(index, round(1000 * ANIMATIONS[name][1])) for index in surfer_frames(name) * times]


def preview_cycle(name, material):
    """An animation on a ground, enlarged by 8, facing up, right, down and left: its frames and their durations."""
    sprites, frames = surfer(CELL), []
    ground = mock(materials(CELL), CELL, (material,), len(TURNS), Rng(5))
    for index, _ in played(name):
        frame = ground.copy()
        for column, turn in enumerate(TURNS):
            frame.alpha_composite(turned(cell(sprites, CELL, index), turn), (column * CELL, 0))
        frames.append(enlarged(frame, 8).convert("RGB"))
    return frames, [duration for _, duration in played(name)]


def turned(image, turn):
    """A cell turned clockwise by a number of quarter turns."""
    return image if turn == 0 else image.transpose(
        (Image.Transpose.ROTATE_270, Image.Transpose.ROTATE_180, Image.Transpose.ROTATE_90)[turn - 1])


def preview_entry():
    """The surfer at 32 pixels up the view, from the sand to the water, then back, at the speeds of the game: the
    frames, enlarged by 4, and their durations."""
    sprites, ground = surfer(CELL), mock(materials(CELL), CELL, WALK_ROWS, ENTRY_COLUMNS, Rng(5))
    entry = played("enter")
    # the cells, the quarter turns, and the pixels of a frame up the view
    acts = ((played("stand"), 0, 0), (played("walk", 2), 0, 12), (entry, 0, 7), (played("paddle", 2), 0, 7),
            (played("float"), 0, 0), (played("paddle"), 2, -7), (entry[::-1], 2, -7), (played("walk", 2), 2, -12),
            (played("stand"), 2, 0))
    frames, durations, top = [], [], (len(WALK_ROWS) - 1) * CELL - 4
    for shown, turn, step in acts:
        for index, duration in shown:
            top -= step
            frame = ground.copy()
            frame.alpha_composite(turned(cell(sprites, CELL, index), turn), (CELL, top))
            frames.append(enlarged(frame, 4).convert("RGB"))
            durations.append(duration)
    return frames, durations


def preview_sheet(size):
    """The plain materials, the sheet of the surfer under them, enlarged to the same width at every size, on a gray."""
    factor, gap = 128 // size, 16
    sheet, sprites = enlarged(materials(size), factor), surfer(size)
    columns, rows = sprites.width // size, sprites.height // size
    picture = Image.new("RGBA", (max(sheet.width + gap, columns * (128 + gap)) + gap,
                                 sheet.height + rows * (128 + gap) + 2 * gap), (128, 128, 128, 255))
    picture.alpha_composite(sheet, (gap, gap))
    for index in range(columns * rows):
        picture.alpha_composite(enlarged(cell(sprites, size, index), factor),
                                (gap + index % columns * (128 + gap),
                                 sheet.height + 2 * gap + index // columns * (128 + gap)))
    return picture.convert("RGB")


# The mock beach at 32 pixels: the terrain of each cell, north at the top.
MOCK_LETTERS = {"u": "dune", ".": "dry-sand", "w": "wet-sand", "s": "splash", "~": "water", "D": "deep-water"}
MOCK_MAP = """
DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD
DDDDDDDD~~~~~DDDDDDDDDDDDDDDDDDDDDDDDDDD
DDDDDD~~~~~~~~~DDDDDDDDDDDDDDDDDDDDDDDDD
DDDDD~~~~~~~~~~~DDDDDDDDDDDDDDDDDDDDDDDD
DDDDDD~~~~~~~~~DDDDDDDDDDDDDDDDDDDDDDDDD
DDDDDDDD~~~~~DDDD~~~DDDDDDDDDDDDDDDDDDDD
DDDDDDDDDDDDD~~~~~~~~~DDDDDDDDDDDDDD~~~D
~~~~~~DDDDD~~~~~~~~~~~DDDDD~~~DDDD~~~~~~
~~~~~~~~~~~~~~~~~~~~~~DDDDD~~~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~DDDD~~~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~DDD~~~~~~~~~~~~~~
~~~~~~~~~~~~sss~~~~~~~~~~~~~~~~~~~~ssss~
~~~~~~~~~~~ssssssssssss~~~~~~~~~~sssssss
ssssssssssswwwwwsswsssss~~sssssswwwwssss
wsssswwwwwwwwwwwwwwwwsssswwwwwwwwwwwwwww
wwwwww....wwww..wwwwwwwwwwwwwww.....wwww
wwww..............wwwwww................
........................................
.............uu..............uuu........
......uuuuuuuuuu...........uuuuuu.......
....uuuuuuuuuuuuu....uuuuuuuuuuuuuuuuuu.
uuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuuu
"""
# The breaking waves of the mock beach: the first cell of each row of foam (column, row), and its cells.
MOCK_FOAM = ((8, 1, 4), (6, 2, 4))
# The surfers of the mock beach, in halves of a cell: walking on sand, wading at the fringe, prone in the water.
MOCK_RIDERS = ((33, 6), (66, 5), (14, 13), (50, 17), (60, 19), (26, 24), (46, 25), (10, 28), (31, 29), (52, 33),
               (15, 35), (72, 36))


def mock_terrains():
    """The terrain of each cell of the mock beach, a list per row from the north."""
    return stepped([[MOCK_LETTERS[letter] for letter in row] for row in MOCK_MAP.split()])


def stepped(cells):
    """The terrains without a jump: a cell of splash, water or deep water that touches a terrain more than one nearer
    to the land takes the terrain after that one. The game needs the same before the borders, that show the terrain
    just before theirs. The dune and the wet sand may touch: both have dry sand at their borders."""
    levels = [[max(0, TERRAINS.index(name) - 1) for name in row] for row in cells]
    height, width = len(cells), len(cells[0])
    # a cell lowered at a level only matters to those of the next one: once in the order of the levels is enough
    for level in range(2, len(TERRAINS) - 1):
        low = {(x, y) for y in range(height) for x in range(width) if levels[y][x] < level - 1}
        for x, y in low:
            for near_y in range(max(0, y - 1), min(height, y + 2)):
                for near_x in range(max(0, x - 1), min(width, x + 2)):
                    levels[near_y][near_x] = min(levels[near_y][near_x], level - 1)
    return [[name if TERRAINS.index(name) - 1 <= level else TERRAINS[level + 1] for name, level in zip(row, limits)]
            for row, limits in zip(cells, levels)]


def auto_tiled(cells, content):
    """The tile of each cell, as the engine shapes a map: the first rule of the terrain of the cell that matches its
    neighbors, set where they are outside the map, of its terrain or of one it joins. Reads the rules file alone."""
    joins = {terrain["name"]: {terrain["name"], *terrain.get("joins", ())} for terrain in content["terrains"]}
    around = ((0, -1), (1, -1), (1, 0), (1, 1), (0, 1), (-1, 1), (-1, 0), (-1, -1))

    def tile_of(x, y):
        name, neighbors = cells[y][x], 0
        for bit, (dx, dy) in enumerate(around):
            outside = not (0 <= y + dy < len(cells) and 0 <= x + dx < len(cells[0]))
            neighbors |= (outside or cells[y + dy][x + dx] in joins[name]) << bit
        for rule in content["rules"]:
            if rule["terrain"] == name and rule["neighbors"] & rule["care"] == neighbors & rule["care"]:
                return rule["tile"]
        raise ValueError(f"no rule of {name} for the neighbors {neighbors}")
    return [[tile_of(x, y) for x in range(len(cells[0]))] for y in range(len(cells))]


def varied(tiles_of_map, content, rng):
    """The tiles with variants drawn at random."""
    variants = {entry["tile"]: [entry["tile"], *entry["variants"]] for entry in content["variants"]}
    return [[rng.pick(variants.get(tile, [tile])) for tile in row] for row in tiles_of_map]


def sheet_tile(sheet, number):
    """A tile of the sheet by its number."""
    left, top = number % SHEET_COLUMNS * CELL, number // SHEET_COLUMNS * CELL
    return sheet.crop((left, top, left + CELL, top + CELL))


def preview_terrains():
    """The mock beach at 32 pixels, its borders shaped by the rules file as the engine does."""
    content, sheet, sprites, rng = json.loads(json_bytes(rules())), tiles(CELL), surfer(CELL), Rng(77)
    cells = mock_terrains()
    beach = Image.new("RGBA", (len(cells[0]) * CELL, len(cells) * CELL))
    for y, row in enumerate(varied(auto_tiled(cells, content), content, rng)):
        for x, number in enumerate(row):
            beach.paste(sheet_tile(sheet, number), (x * CELL, y * CELL))
    foams = auto_tiled([["foam"]], content)
    for left, y, count in MOCK_FOAM:
        for x in range(left, left + count):
            beach.alpha_composite(sheet_tile(sheet, varied(foams, content, rng)[0][0]), (x * CELL, y * CELL))
    for index, (x, y) in enumerate(MOCK_RIDERS):
        # the ground under the middle of the surfer
        ground = cells[(y + 1) // 2][(x + 1) // 2]
        name, frame = (("walk", index % 4) if TERRAINS.index(ground) < TERRAINS.index("splash") else
                       ("enter", 1 + index % 2) if ground == "splash" else ("paddle", index % 4))
        beach.alpha_composite(cell(sprites, CELL, surfer_frames(name)[frame]), (x * CELL // 2, y * CELL // 2))
    return beach.convert("RGB")


def draw_text(picture, sheet, characters, text, place):
    """Draws a line of text with the font sheet, its top left corner at a place."""
    for column, character in enumerate(text):
        index = characters.index(character)
        left, top = index % FONT_COLUMNS * FONT_WIDTH, index // FONT_COLUMNS * FONT_HEIGHT
        picture.alpha_composite(sheet.crop((left, top, left + FONT_WIDTH, top + FONT_HEIGHT)),
                                (place[0] + column * FONT_WIDTH, place[1]))


def preview_transitions():
    """The first frame of the tiles on a neutral gray, a block in 4 rows of 16, the name of each terrain on its left,
    enlarged by 2."""
    characters, gap, margin, columns = font_characters(), 8, 11 * FONT_WIDTH, 16
    letters, sheet, top = font(characters), tiles(CELL), gap
    rows = sum(-(-len(terrain_tiles(name)) // columns) for name in FIRST_ROWS)
    picture = Image.new("RGBA", (margin + columns * CELL + gap, rows * CELL + (len(FIRST_ROWS) + 1) * gap),
                        (128, 128, 128, 255))
    for name in FIRST_ROWS:
        numbers = [number for number, _ in terrain_tiles(name)]
        for index, number in enumerate(numbers):
            picture.paste(sheet_tile(sheet, number), (margin + index % columns * CELL, top + index // columns * CELL))
        draw_text(picture, letters, characters, name, (gap // 2, top + 2))
        top += -(-len(numbers) // columns) * CELL + gap
    return enlarged(picture, 2).convert("RGB")


def preview_font():
    """The sample sentences and every character, drawn with the font sheet."""
    characters = font_characters()
    sheet = font(characters)
    lines = list(SENTENCES) + [characters[i:i + 32] for i in range(0, len(characters), 32)]
    step = FONT_HEIGHT + 2
    picture = Image.new("RGBA", (34 * FONT_WIDTH, len(lines) * step + FONT_WIDTH), (16, 32, 72, 255))
    for row, text in enumerate(lines):
        draw_text(picture, sheet, characters, text, (FONT_WIDTH, row * step + 4))
    return enlarged(picture, 3).convert("RGB")


def save_moving(moving, path):
    """Writes a GIF that loops, from its frames and their durations in milliseconds."""
    frames, durations = moving
    first, *others = [frame.quantize(256, dither=Image.Dither.NONE) for frame in frames]
    first.save(path, save_all=True, append_images=others, duration=durations, loop=0)


def preview(folder):
    """Writes the review pictures."""
    for size in CELLS:
        save(preview_terrains() if size == CELL else preview_beach(size), folder / f"tiles-{size}.png")
        save(preview_sheet(size), folder / f"sheet-{size}.png")
    save_moving((preview_poses(), 140), folder / "surfer-entry-16.gif")
    save_moving(preview_entry(), folder / "surfer-entry-32.gif")
    save_moving(preview_cycle("walk", "dry-sand"), folder / "surfer-walk-32.gif")
    save_moving(preview_cycle("paddle", "shallow-water"), folder / "surfer-paddle-32.gif")
    save(preview_transitions(), folder / "transitions-32.png")
    save(preview_font(), folder / "font.png")


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the images and the tile data of the game.")
    parser.add_argument("--cell", type=int, choices=CELLS, default=CELL,
                        help=f"pixels of a tile and of the surfer, {CELL} in the resources")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER", help="write review pictures only, at every size")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(OUTPUTS)} file(s), {len(found)} difference(s)")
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
