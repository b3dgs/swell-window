#!/usr/bin/env python3
"""Generates the images of Swell Window (font, beach tiles, their limits, surfer, boards, waves, shore) and the data of its
tiles and sprites.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-assets.py                     write the game resources (cells of 32 pixels)
    python3 -I game/src/assets/generate-assets.py --check             check them: same bytes twice, pixels as committed
    python3 -I game/src/assets/generate-assets.py --preview <folder>  write review pictures of all of them
    python3 -I game/src/assets/generate-assets.py --output <folder> [--cell 16]   write the outputs elsewhere

Writes fonts/font.png, tiles/beach.png, tiles/beach.json, tiles/beach-terrains.json, tiles/limits.png,
sprites/surfer.png, sprites/rider.png, a sprites/board-<shape>.png for each board, their definitions, sprites/waves.png and
sprites/shore.png, with the provenance.json of their folders, into game/src/main/resources/com/b3dgs/swellwindow/. Everything is drawn here from fixed seeds: no font file, no
third-party material, no generative model, so the images share the license of the repository. The cells of the
font follow Strings.FONT_CHARACTERS, read from Strings.java.

The game uses a grid of 32 pixels for the tiles; the surfer has cells of 48 pixels, the font of 8 by 12. The drawing at
16 pixels stays as the record of the drawing test: --cell 16 writes it, only under --output. It keeps the five plain
materials, a row each, and the six plain poses of the surfer, that faces the top only: the dune, the splash, the
transitions, the directions and the animations of the surfer, and the data files are for the game only.

Layout of tiles/beach.png, 64 columns by 52 rows of cells of 32 pixels, the terrains from the land to the ocean:
    row   0        dune        a block, its borders over dry sand
    row   1        dry sand    columns 0 to 3: the plain tile and its variants; no border, its neighbors draw them
    row   2        wet sand    a block, its borders over dry sand
    rows  3 to 10  splash      a block a row, 8 frames, its borders over wet sand
    rows 11 to 34  water       a block a row, 24 frames, its borders over splash
    rows 35 to 42  deep water  a block a row, 8 frames, its borders over water
    row  43        foam        columns 0 to 3: the breaking waves
                   water       columns 4 to 7: 4 more variants of the plain tile, at the first step
                   deep water  columns 8 to 11: the same
                   splash      columns 32 to 63: the same, for each of its 8 frames
    rows 44 to 51  the smooth frames of the plain tiles, 32 for the water then 32 for the deep water, 8 variants each
The columns 4 to 63 of the row 1 and 12 to 31 of the row 43 are transparent; every other cell is opaque. A block is 64 tiles:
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
frames of the animated tiles. The plain tiles of the water go through their smooth frames, 4 a step, 0.1 seconds each, where
each ripple is a part of a pixel farther: the pace is the one of the steps. A border only has the frame of the step, and
so has the plain tile of the splash, whose foam stays as it is.
tiles/beach-terrains.json is that rules file (lionengine.autotile, version 2): the terrains by name with their tiles,
the variants of a tile, and the tile of each shape. No game code needs a tile number.
A border is drawn inside the cells of the terrain that has it, up to the plain tile of the other one. So a cell of
splash, water or deep water may only touch, sides and corners, cells at most one terrain nearer to the land.
The game only shows the plain tiles: it draws the limits between them at the pixel, with the sheet that follows. The
borders are for a map made of cells.

Layout of tiles/limits.png, 128 by 144 pixels, the parts of the limits, each one continuing from its right edge to its
left one, and the grains from their bottom to their top too:
    rows    0 to  63  the grain of the water: long flat grains, as the ripples lie
    rows   64 to 127  the grain of the sand: small ones
    rows  128 to 143  the foot of the dune, from the sand to the dune: a dark damp rim, its shade, tufts of grass;
                      transparent elsewhere. The foot is the top of the row 136.
A grain is an opaque gray from 0 to 255, each as frequent as the others: where a terrain covers a part of the ground, it
shows on the pixels whose grain is under that part. So a passage has no edge, however wide the game makes it.

Layout of sprites/surfer.png, 24 columns by 9 rows of cells of 48 pixels, transparent, the surfer seen from straight
above, its shoulders on the pivot at the center of the cell: a turn takes the board around the person. The board is not
there: the game draws it under the surfer, from a sheet of its own, and nothing for a surfer who has lost it. A row a
direction, in the order of Facing: right, up_right, up (the ocean), up_left, left, down_left, down, down_right.
In a row, with the board as the sheets of the boards have it:
    column   0        stand   1 frame   the board on its edge against the right hip: a line 4 pixels wide, as
                                        long as the flat board, the arm over it; the toes side by side
    columns  1 to  4  walk    4 frames  a loop: the left foot in front, the right one passing with its heel up, the
                                        right foot in front, the left one passing; the free arm swings against the feet
    columns  5 to  8  enter   4 frames  once: lowering the board, half open between its edge and flat, wading behind it,
                                        flat on the water, jumping on, lying; backwards for the way out
    column   9        float   1 frame   lying on the board, the hands under the chin
    columns 10 to 17  paddle  8 frames  a loop: the left arm in front, going down, pulling, pushing back, then the right
                                        one, each coming back over the water as the other pulls; foam at the tail
    columns 18 to 21  dive    4 frames  once: the nose pushed under, all under water, the nose out, lying again
    columns 22 to 23  bail    2 frames  a loop: swimming, the board across behind, at the end of its leash
    row 8, columns 0 to 3: tumble, 4 frames, a loop for all the directions: rolled with the board in the white water
The other cells of the row 8 are transparent. The pose is described once and drawn at the angle of each direction, lit
from the left of the screen in all of them, so no direction is a turned picture, and the game must not turn the cells.
What is under water is translucent, and so is the shadow of the surfer who stands or walks, 2 pixels to the right and down;
everything else is opaque.
sprites/surfer-suit.png is a layer for the same cells: only the pixels of the wetsuit, in grays that tell their light. The
game lays it over the surfer in the color of the piece (GearColor); without it the wetsuit is black. sprites/surfer-suit.json has
its cells, without any animation.
sprites/surfer.json is the sheet definition file of the engine (lionengine.sheet): the grid, the pivot, and the
animations, <animation>_<direction> (walk_up_right) and tumble, the one that has no direction.
sprites/rider.png, rider-suit.png, rider.json and rider-suit.json are the same for the surfer on a wave, 23
columns by 8 rows: the poses are those of generate-ride.py, which describes them.

Layout of sprites/board-<shape>.png, 22 columns by 9 rows of cells of 64 pixels, transparent, a board seen from above, the
pivot at the center of the cell, on the one of the surfer. The nine boards have the same cells. Their outlines are those
of the shop (generate-ui.py), their lengths those of BoardTuning.java: the scale is the same for all, 16 pixels for a
meter, so a longboard has 45 pixels where a shortboard has 29. Under a surfer that lies, the tail is at the toes, whatever
the length. A row a direction, in the same order; the columns are the poses of BOARD_POSES: on its edge against the hip, as
the surfer lowers it, wades and jumps on it, flat, the nose under water, under water, coming out of it, out, adrift twice; then
on a wave, under a surfer that sits twice and turns, on its right rail and on its left one, at the lip twice, in the air
twice over its shadow, and flying away twice.
    row 8, columns 0 to 3: the board in the four frames of the tumble; columns 4 to 11: in the splash of a fall, a column a
    direction. These cells only have what shows of the board in the white water, to draw over the surfer.
A board carried has its shadow on the sand, 3 pixels to the right and down; one that floats has a line of darker water on
these sides; and one that dives has a ring of foam around it, as long as it.
Each part of a board has a color of its own (BOARD_COLORS), so the game changes them for those of a color and a material.
sprites/board.json is the definition of all of them: its animations have the names of those of the surfer and of the rider,
with the cell of the board in each frame.

Layout of sprites/waves.png, 256 pixels wide, transparent, every part continuing from its right edge to its left one:
    rows    0 to  191  the swell lines, 8 strips of 24 rows from the smallest wave to the largest: darker water
    rows  192 to  383  the foam fronts, 8 strips of 24 rows from the smallest wave to the largest
    rows  384 to 1023  the foam left behind, 5 squares of 128 rows from the freshest to the last lace; each continues
                       from its bottom to its top too, and the foam of one is inside the foam of the one before
    rows 1024 to 1071  the edge of the swash on the sand, 4 strips of 12 rows from the freshest to the last
The crest is the bottom of the row 18 of a strip of 24, the edge of the water the one of the row 8 of a strip of 12.
The land is under it. The game cuts the strips in narrow columns, each at the place of the wave there.

Layout of sprites/wind-streaks.png, wind-caps.png, wind-spray.png and wind-sand.png, transparent: the pieces of the wind over
the sea and the sand, that the scene lays and moves, each for the ways it needs so that none is turned. A piece has 12, 14,
10 and 12 frames of 0.1 seconds: it grows, breaks and fades a few pixels at a time. Their definitions are beside them.
    wind-streaks  42 columns by 16 rows of cells of 40 pixels: streak-1_<turn>, a cat's paw, small ripples across the wind,
                  then three drawings of a short and of a long streak, glints along it of about 20 and 34 pixels, in dashes:
                  streak-2 and streak-3, streak-4 and streak-5, streak-6 and streak-7. A turn is 22.5 degrees from the
                  right to the top; 8 turns are all the ways, as a streak has no head
    wind-caps     cells of 32 pixels: cap-1 and cap-2_<direction>, a row a direction, a white cap that comes, tumbles that
                  way, spreads and leaves threads of foam
    wind-spray    cells of 80 pixels: spray-1 and spray-2_<lean>, a row a lean, the spray torn off the top of a wave, which is
                  at the pivot, toward the ocean, up to about 18 and 34 pixels: lean 0 goes to the upper left, 2 straight up
                  and 4 to the upper right
    wind-sand     cells of 48 pixels: sand-1 and sand-2_<turn>, a row a turn, wisps of dry sand close to the ground, about 20
                  and 36 pixels along the wind

Layout of sprites/shore.png, 256 by 96 pixels, transparent, continuing from its right edge to its left one: the edge of
the water, a loop of 6 frames of 16 rows under each other, 0.2 seconds each. In a frame, from the ocean to the land:
    rows  0 to  1  thin water that lets the ground through, over the foam of the splash tiles
    rows  2 to  5  thin water that hides nearly all the ground: the end of the splash tiles goes there
    rows  6 to 14  less and less water, then the foam lace, its tongues down to the row 14 at most
    rows 12 to 15  a few bubbles, and nothing else
The waterline is the row 10 (SHORE_LINE): the outer line of the lace moves around it.
"""
import argparse
import functools
import importlib.util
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
STRINGS = ROOT / "game/src/main/java/com/b3dgs/swellwindow/settings/Strings.java"
SCRIPT = "game/src/assets/generate-assets.py"
FONT, TILES, SURFER, WAVES = "fonts/font.png", "tiles/beach.png", "sprites/surfer.png", "sprites/waves.png"
TILESET, RULES, MOVES = "tiles/beach.json", "tiles/beach-terrains.json", "sprites/surfer.json"
SHORE, LIMITS = "sprites/shore.png", "tiles/limits.png"
SURFER_SUIT, RIDER, RIDER_SUIT = "sprites/surfer-suit.png", "sprites/rider.png", "sprites/rider-suit.png"
RIDER_MOVES, BOARD_MOVES = "sprites/rider.json", "sprites/board.json"
SURFER_SUIT_CELLS, RIDER_SUIT_CELLS = "sprites/surfer-suit.json", "sprites/rider-suit.json"
WADE, WADE_MOVES = "sprites/wade.png", "sprites/wade.json"
RIPPLE, RIPPLE_MOVES = "sprites/ripple.png", "sprites/ripple.json"
# The boards, in the order of Board.java, by the name of their piece in the shop, each with a sheet of its own.
SHAPES_OF_BOARD = ("shortboard", "fish", "hybrid", "funboard", "egg", "longboard", "gun", "soft-top", "retro")
BOARDS = {name: f"sprites/board-{name}.png" for name in SHAPES_OF_BOARD}
BOARD_TUNING = ROOT / "game/src/main/java/com/b3dgs/swellwindow/surfer/view/BoardTuning.java"
WINDS = {name: f"sprites/{name}.png" for name in ("wind-streaks", "wind-caps", "wind-spray", "wind-sand")}
IMAGES = (FONT, TILES, LIMITS, SURFER, SURFER_SUIT, RIDER, RIDER_SUIT, *BOARDS.values(), WAVES, SHORE, WADE,
          RIPPLE, *WINDS.values())
OUTPUTS = (FONT, TILES, TILESET, RULES, LIMITS, SURFER, SURFER_SUIT, MOVES, SURFER_SUIT_CELLS, RIDER, RIDER_SUIT,
           RIDER_MOVES, RIDER_SUIT_CELLS,
           *BOARDS.values(), BOARD_MOVES, WAVES, SHORE, WADE, WADE_MOVES, RIPPLE, RIPPLE_MOVES,
           *(name for path in WINDS.values() for name in (path, path.replace(".png", ".json"))))
# The images drawn at every size.
SIZED = (FONT, TILES, SURFER)
# The cell size of the tiles of the game, and every size they are drawn for. The surfer has cells of its own.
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
    "\u00b0": ".##.. #..#. #..#. .##.. ..... ..... .....",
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

# The variants of a plain tile, and those of the ones that cover the sea.
VARIANTS, WATERS = 4, 8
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
# The frames of the plain tiles of the water in a step, and how far a ripple goes down in its life, in pixels.
SMOOTH, DRIFT = 4, 4.0
# The step of a component of a color of the smooth frames.
FINE = 3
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

    def smooth(self, palette, time):
        """The colors at a time of the loop, in steps: each ripple drifts down at an even pace, a part of a pixel in a frame,
        so it shows on two rows; it comes and goes little by little. The colors between those of the palette go by a few
        steps, so that the sheet keeps to 256 of them."""
        known, ground = set(palette), palette[0]
        colors = {place: palette[self.still.get(place, 0)] for place in PLACES}
        for pixels, phase, middle, half in self.ripples:
            age = (time + phase) % RIPPLE_TICKS
            first, way = int(age), age - int(age)
            part = RIPPLE_LIFE[first][1] + (RIPPLE_LIFE[(first + 1) % RIPPLE_TICKS][1] - RIPPLE_LIFE[first][1]) * way
            whole, down = min(1.0, age, RIPPLE_TICKS - age), DRIFT * (age / RIPPLE_TICKS - 0.5)
            row = math.floor(down)
            rows = [{(x, y + row + step): palette[color] for (x, y), color in pixels.items()
                     if abs(x - middle) <= half * part} for step in (0, 1)]
            colors.update({place: blended(colors[place], blended(rows[0].get(place, colors[place]),
                                                                 rows[1].get(place, colors[place]), down - row), whole)
                           for place in rows[0].keys() | rows[1].keys() if place in colors})
        return {place: color if color in known else tuple(
            base + math.floor((part - base) / FINE + 0.5) * FINE for part, base in zip(color, ground))
                for place, color in colors.items()}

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

    def alone(self, gap, shape):
        """Places the one mark that shines, a ripple, inside the tile: on other rows in each of the variants of a water, so
        that two tiles side by side never line it up."""
        band = self.size - 6
        for _ in range(60):
            row = 1 + self.variant * 5 % WATERS * band // WATERS + self.rng.between(0, band // WATERS - 1)
            if self.place(shape(self.rng), self.rng.between(0, self.size - 1), row, gap, True):
                break

    def place(self, pixels, left, top, gap, moving=False, rim=None):
        """Draws a shape at a place if there is room for it, all but its rim."""
        placed = [(left + x, top + y, color) for x, y, color in pixels]
        if not self.free([(x, y) for x, y, color in placed if color != rim], gap):
            return False
        half = (max(x for x, _, _ in pixels) + 1) / 2
        self.mark(placed, (self.phases.between(0, RIPPLE_TICKS - 1), left + half - 0.5, half) if moving else None)
        return True


def blended(one, other, part):
    """A color between two others."""
    return tuple(math.floor(first + (second - first) * part + 0.5) for first, second in zip(one, other))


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
        tile.alone((3, 1), line(10, 15, ((0, 2, 0), (0, 3, 3), (1, 2, 3), (2, 1, 2)), 4))
        # what crosses the edges is the same in every variant: short and pale, or it would draw the grid
        crossing(tile, (5, 13, 25), (1, 6), ((0, 2, 0),), 4, True)
        tile.scatter(tile.rng.between(0, 2), (1, 1), patch(((3, 6), (5, 11), (7, 12), (4, 9), (2, 5)), 4))
        tile.scatter(5, (3, 1), line(6, 12, ((0, 2, 0), (1, 1, 2)), 4), True)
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
        tile.alone((3, 1), line(13, 20, ((0, 3, 0), (0, 4, 5), (1, 3, 5), (2, 1, 1), (3, 2, 4)), 6))
        # as in the shallow water, what crosses the edges is short and pale
        crossing(tile, (3, 12, 23), (2, 9), ((0, 1, 0),), 6, True)
        tile.scatter(2, (3, 1), line(11, 20, ((0, 3, 0), (1, 1, 1), (2, 2, 4)), 6), True)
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
SHEET_COLUMNS, SHEET_ROWS = 64, 52
# The first row of the smooth frames of the plain tiles, and the terrains that have some.
SMOOTH_ROW, SMOOTHED = 44, ("water", "deep-water")
# The first column of the variants of the splash that its block has no room for.
SPLASH_COLUMN = 32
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


def more_tiles(name):
    """The first frame of the variants of a plain tile past those of its block: the sea has more of them than the land. They
    are on the row of the foam, the last one the tiles of a map may be on."""
    first = FIRST_ROWS["foam"] * SHEET_COLUMNS + VARIANTS * (1 + SMOOTHED.index(name)) if name in SMOOTHED \
        else splash_tile(VARIANTS, 0)
    return range(first, first + WATERS - VARIANTS) if name in FRAMES else ()


def splash_tile(variant, row):
    """The tile of a frame of a variant of the splash past those of its block: on the row of the foam."""
    return FIRST_ROWS["foam"] * SHEET_COLUMNS + SPLASH_COLUMN + (WATERS - VARIANTS) * row + variant - VARIANTS


def smooth_tile(name, variant, frame):
    """The tile of a smooth frame of a plain tile of the water, from the start of the loop of the ripples."""
    first = SMOOTHED.index(name) * RIPPLE_TICKS * SMOOTH + frame % (RIPPLE_TICKS * SMOOTH)
    return SMOOTH_ROW * SHEET_COLUMNS + WATERS * first + variant


def animations():
    """The frames of each animated tile: a list a step for a border, SMOOTH a step for a plain tile, whose ripples go on
    between two steps. The loops have the same duration, and those of the plain tiles the same clock."""
    result = {}
    for name, steps in FRAMES.items():
        # the splash keeps a frame for some steps
        rows = [row for row in range(len(steps)) for _ in range(steps.step)]
        for index, (number, shape) in enumerate(terrain_tiles(name)):
            if shape != ALL:
                result[number] = [number + row * SHEET_COLUMNS for row in rows]
            elif name in SMOOTHED:
                result[number] = [smooth_tile(name, index % VARIANTS, frame) for frame in range(TICKS * SMOOTH)]
            else:
                result[number] = [number + row * SHEET_COLUMNS for row in rows for _ in range(SMOOTH)]
        for variant, number in enumerate(more_tiles(name), VARIANTS):
            result[number] = [smooth_tile(name, variant, frame) for frame in range(TICKS * SMOOTH)] if name in SMOOTHED \
                else [splash_tile(variant, row) for row in rows for _ in range(SMOOTH)]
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
                # near the edges, where every variant has the same strands, they are thinner, or they would draw the grid
                left = torn[x, y] - 0.16 * (1 - whole[x, y])
                if (x, y) in strands and left > tear:
                    cells[x, y] = 4 if left > tear + 0.2 else 3
                elif patches.values[x, y] * whole[x, y] > 0.62:
                    cells[x, y] = 1
                elif patches.values[x, y] * whole[x, y] < -0.85:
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
# The seeds of the variants of the splash: those whose net is open, without a loop or a heap the eye finds again.
SPLASH_SEEDS = (0, 1, 2, 3, 9, 12, 18, 23)


def plain(name):
    """The variants of the plain tile of a terrain. Those of the first materials are the ones of materials()."""
    made = []
    row = DRAWINGS.index(GROUNDS[name]) if GROUNDS[name] in DRAWINGS else len(DRAWINGS) + tuple(GROUNDS).index(name)
    for variant in range(WATERS if name in FRAMES else VARIANTS):
        tile = Tile(CELL, variant, Rng(1000 * CELL + 100 * row + (SPLASH_SEEDS[variant] if name == "splash" else variant)))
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
    moving = [(smooth_tile(name, variant, frame), grounds[name][variant].smooth(PALETTES[name], frame / SMOOTH))
              for name in SMOOTHED for frame in range(RIPPLE_TICKS * SMOOTH) for variant in range(WATERS)]
    moving += [(splash_tile(variant, row), colored(grounds["splash"][variant], PALETTES["splash"], tick))
               for row, tick in enumerate(FRAMES["splash"]) for variant in range(VARIANTS, WATERS)]
    moving += [(number, colored(grounds[name][variant], PALETTES[name], 0))
               for name in SMOOTHED for variant, number in enumerate(more_tiles(name), VARIANTS)]
    for number, pixels in moving:
        drawn = Image.new("RGBA", (CELL, CELL))
        drawn.putdata([pixels[place] + (255,) for place in PLACES])
        sheet.paste(drawn, (number % SHEET_COLUMNS * CELL, number // SHEET_COLUMNS * CELL))
    return sheet


def tileset():
    """The tileset file of the engine: the grid of the sheet, the rules of its borders and its animated tiles."""
    return {"format": "lionengine.tileset", "version": 1, "image": TILES, "cellWidth": CELL, "cellHeight": CELL,
            "columns": SHEET_COLUMNS, "rows": SHEET_ROWS, "autoTileRules": RULES,
            "tiles": [{"tile": number, "animation": {"frames": frames, "loop": "loop",
                                                      "frameDuration": TICK_SECONDS / (SMOOTH if len(frames) > TICKS else 1)}}
                      for number, frames in animations().items()]}


def rules():
    """The auto-tiling rules file of the engine. A terrain counts as its own every one farther in the ocean: it goes
    on whole under their borders. The foam is listed last, so that the game finds its tiles as those of a terrain."""
    terrains, variants, shapes = [], [], []
    for name in TERRAINS + ("foam",):
        numbers = terrain_tiles(name)
        more = more_tiles(name)
        terrain = {"name": name, "tiles": [{"first": numbers[0][0], "last": numbers[-1][0]}]}
        if more:
            terrain["tiles"].append({"first": more[0], "last": more[-1]})
        farther = TERRAINS[TERRAINS.index(name) + 1:] if name in UNDER and name != "dune" else ()
        if farther:
            terrain["joins"] = list(farther)
        terrains.append(terrain)
        by_shape = {}
        for number, shape in numbers:
            by_shape.setdefault(shape, []).append(number)
        by_shape[ALL].extend(more)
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
# What lets the ground through: a shadow on the sand, the same for all that lies there, and the darker line of the water
# along what floats, on the side away from the light.
GROUND_COLORS = {"x": SURFER_COLORS["k"] + (84,), "a": (18, 64, 114, 110)}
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


def surfer_record():
    """The surfer at 16 pixels, facing the top: a row, a cell a pose in the order of POSES."""
    size = 16
    image = Image.new("RGBA", (len(POSES) * size, size), (0, 0, 0, 0))
    for column, pose in enumerate(POSES):
        for (x, y), dot in surfer_16(pose).items():
            if not (0 <= x < size and 0 <= y < size):
                raise ValueError(f"{pose} at {size} pixels leaves its cell at {x}, {y}")
            image.putpixel((column * size + x, y), SURFER_COLORS[dot] + (255,))
    return image


# The surfer of the game: cells of 48 pixels, the shoulders on the pivot at their center, so that a turn takes the board
# around the person. The directions are those of Facing, in its order: their names and the way they look at, y up.
SURFER_CELL, PIVOT, SLANT = 48, 24, math.sqrt(0.5)
DIRECTIONS = {
    "right": (1.0, 0.0), "up_right": (SLANT, SLANT), "up": (0.0, 1.0), "up_left": (-SLANT, SLANT),
    "left": (-1.0, 0.0), "down_left": (-SLANT, -SLANT), "down": (0.0, -1.0), "down_right": (SLANT, -SLANT),
}
# The animations that have the eight directions: their poses, a cell each from the left, the seconds of a frame, and how
# they play. The game drives the entry itself from the progress of the transition, backwards for the way out of the
# water; its duration is the one of Tuning.PLAYER_TRANSITION_SECONDS over its frames.
ANIMATIONS = {
    "stand": (("standing",), 1.0, "loop"),
    "walk": (("left-step", "left-passing", "right-step", "right-passing"), 0.12, "loop"),
    "enter": (("lowering", "wading", "jumping", "lying"), 0.15, "once"),
    "float": (("floating",), 1.0, "loop"),
    "paddle": (("left-reach", "left-catch", "left-pull", "left-push", "right-reach", "right-catch", "right-pull",
                "right-push"), 0.15, "loop"),
    "dive": (("pushing", "under", "rising", "surfacing"), 0.15, "once"),
    "bail": (("left-stroke", "right-stroke"), 0.25, "loop"),
}
# The one animation that has no direction, on the row under them.
TUMBLE, TUMBLE_POSES, TUMBLE_SECONDS = "tumble", 4, 0.1
SURFER_COLUMNS = sum(len(poses) for poses, _, _ in ANIMATIONS.values())
SURFER_ROWS = len(DIRECTIONS) + 1
# The board: its half width at each pixel from the nose, flat, tilted behind a swimmer, half open between its edge and
# flat, and on its edge under the arm, where only the thickness of its rail shows.
BOARD = (1, 2, 2, 3, 4, 4, 5, 5, 6, 6, 7, 7, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 7, 7, 6, 6, 5, 5, 4, 2)
TILTED = (1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 5, 5, 5, 4, 4, 3, 3, 1)
HALF_OPEN = (1, 1, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 3, 3, 3, 3, 3, 3, 2, 2, 1)
# On its edge its deck, against the body, is straight; the bottom, away from it, comes to it at the nose and the tail.
RAIL_DECK, RAIL_BOTTOM = (2,) * len(BOARD), (0, 1, 1, 1, 1) + (2,) * 22 + (1, 1, 1, 0)
# The place its nose has from its middle, a whole pixel so that both sides are alike in every direction.
NOSE = 15
# The half widths of the back from the neck, on the feet and lying, and how far in front of the shoulders they start.
STANDING_BACK, STANDING_TOP = (5, 7, 8, 8, 8, 8, 7, 6, 5), 4
LYING_BACK, LYING_TOP = (5, 6, 6, 6, 5, 5, 4, 4, 4, 4, 4), 3
# The half width of a limb and of the head, the length of a bare hand or foot, and where the light comes from.
LIMB, HEAD, BARE, LIGHT = 1.5, 3.9, 2.0, (-0.87, -0.5)
# How far to the right and down the shadows on the sand are: the one of the body and, higher, the one of the board.
BODY_SHADOW, BOARD_SHADOW = (2, 2), (3, 3)
# The colors of what is under water, a dark shape seen through it: the rim and the body, the board, the stringer.
SUNK_COLORS = {"u": (18, 64, 114, 200), "v": (24, 77, 130, 150), "V": (68, 133, 181, 150)}
SUNK = {**dict.fromkeys("kCnNdhHsSyb", "u"), **dict.fromkeys("cW012345678", "v"), **dict.fromkeys("w9", "V")}


def standing(left, right, arm, twist=0.0, lean=0):
    """The parts of a pose on the feet, the board on its edge against the right hip, the arm over it and the hand on the
    far side: the feet, the free arm, how much the shoulders turn and the side the head leans to. The board stays."""
    return (("rail", (10, 0), (0, 1)), ("limb", *left), ("limb", *right), ("limb", arm, BARE),
            ("back", STANDING_BACK, STANDING_TOP, (twist, 1)), ("limb", ((5.5, -0.5), (12.5, -0.5)), 1.0),
            ("zip", (-0.5, -1.5), (-0.5, -4.5)), ("head", (lean, 1)), ("shadow", *BODY_SHADOW))


def lying(left, right, *water, board=(0, -1), feet=(2.5, 3.5)):
    """The parts of a pose lying on the board: the two arms, the water around them, drawn first, the place of the board
    and how far the feet are from the middle."""
    return (*water, ("board", board, (0, 1), BOARD),
            ("limb", ((-1.5, -6.5), (-feet[0], -16.5)), BARE), ("limb", ((1.5, -6.5), (feet[1], -16.5)), BARE),
            ("back", LYING_BACK, LYING_TOP, (0, 1)), ("limb", left, BARE), ("limb", right, BARE),
            ("zip", (-0.5, -1.5), (-0.5, -7.5)), ("head", (0, 6)))


def mirrored(places):
    """The places of a limb on the other side of the body."""
    return tuple((-x, y) for x, y in places)


# The left arm of a stroke: reaching forward, the hand going down, pulling through the water, pushing it back, at the hip,
# then out of the water, coming back over it and in front again.
REACH, CATCH = ((-5.5, 0.5), (-9.5, 4.5), (-10.5, 11.5)), ((-5.5, 0.5), (-11.5, 3.5), (-12.5, 7.5))
PULL, PUSH = ((-5.5, 0.5), (-11.5, 1.5), (-12.5, -3.5)), ((-5.5, 0.5), (-11.5, -1.5), (-11.5, -7.5))
HIP, LIFT = ((-5.5, 0.5), (-10.5, -3.5), (-10.5, -9.5)), ((-5.5, 0.5), (-11.5, -2.5), (-13.5, -5.5))
RETURN, SWING = ((-5.5, 0.5), (-10.5, -0.5), (-13.5, 4.5)), ((-5.5, 0.5), (-10.5, 2.5), (-12.5, 9.5))
# The water at that hand: a ripple in front of it, two lines along it, then the trail it leaves.
REACH_WAKE = (("line", ((-14.5, 12.5), (-12.5, 15.5), (-8.5, 15.5), (-6.5, 12.5))),
              ("line", ((-11.5, 17.5), (-9.5, 17.5))))
CATCH_WAKE = (("line", ((-16.5, 7.5), (-15.5, 10.5), (-12.5, 11.5))), ("line", ((-10.5, 13.5), (-8.5, 13.5)), "F"),
              ("line", ((-9.5, 5.5), (-9.5, 3.5))))
PULL_WAKE = (("line", ((-15.5, -0.5), (-15.5, -6.5), (-13.5, -8.5))), ("line", ((-10.5, -6.5), (-11.5, -9.5))),
             ("line", ((-13.5, -11.5), (-12.5, -13.5)), "F"))
PUSH_WAKE = (("line", ((-14.5, -4.5), (-14.5, -9.5), (-12.5, -11.5))), ("line", ((-9.5, -10.5), (-10.5, -13.5))),
             ("line", ((-11.5, -15.5), (-10.5, -16.5)), "F"))
HIP_WAKE = (("line", ((-13.5, -7.5), (-13.5, -11.5), (-11.5, -14.5))), ("line", ((-10.5, -17.5), (-10.5, -18.5)), "F"),
            ("line", ((-7.5, -11.5), (-8.5, -14.5)), "F"))
LIFT_WAKE = (("line", ((-12.5, -11.5), (-11.5, -14.5))), ("line", ((-9.5, -18.5), (-9.5, -20.5)), "F"),
             ("line", ((-13.5, -8.5), (-13.5, -8.5)), "F"))


def other(wake):
    """The water of the right hand, from the one of the left hand."""
    return tuple((kind, mirrored(places), *color) for kind, places, *color in wake)


def stroke(left, right, side, *water):
    """The parts of a stroke: the two arms, their water, and two pixels of foam at the tail, one ahead of the other in
    turns."""
    return lying(left, mirrored(right), *water, ("line", ((-1.5 * side, -18.5), (-1.5 * side, -18.5))),
                 ("line", ((2.5 * side, -19.5), (2.5 * side, -19.5)), "F"))


# The elbows out, the hands on the rails or under the chin.
GRIP, CHIN = ((-5.5, 0.5), (-9.5, -1.5), (-6.5, 4.5)), ((-5.5, 0.5), (-9.5, 4.5), (-3.5, 8.5))
FORWARD = ((-5.5, 1.5), (-7.5, 6.5), (-5.5, 12.5))
# The arms of a swimmer, on the left: in front, and along the body.
CRAWL, DRAG = ((-5.5, 1.5), (-7.5, 6.5), (-5.5, 14.5)), ((-5.5, 0.5), (-10.5, -1.5), (-9.5, -7.5))


def swimming(left, right, adrift, *water):
    """The parts of a pose swimming, the board on its side behind, across, at the end of its leash: the arms, how far
    the board is, and the water at the hands and at the feet."""
    return (*water, ("board", (0, adrift), (1, 0), TILTED),
            ("line", ((-3.5, -8.5), (-7.5, -7.5), (-13.5, -10.5), (-14.5, adrift + 0.5)), "k"),
            ("limb", ((-2.5, -4.5), (-2.5, adrift + 8.5)), BARE), ("limb", ((2.5, -4.5), (2.5, -23.5 - adrift)), BARE),
            ("back", LYING_BACK[:9], LYING_TOP, (0, 1)), ("limb", left, BARE), ("limb", right, BARE),
            ("zip", (-0.5, -1.5), (-0.5, -5.5)), ("head", (0, 6)))


# The water in front of the hand of a swimmer, and around the foot that kicks.
SWIM_WAKE = (("line", ((-9.5, 15.5), (-7.5, 17.5), (-3.5, 17.5))), ("line", ((7.5, -6.5), (6.5, -9.5))),
             ("line", ((9.5, -4.5), (9.5, -5.5)), "F"))


# A pose: its parts from the back to the front, in pixels from the shoulders, x to the right of the person, y ahead.
# A limb goes from joint to joint, then how much of it is bare.
SURFER_48 = {
    "standing": standing((((-3.5, 0.5), (-3.5, 3.5)), BARE), (((2.5, 0.5), (2.5, 3.5)), BARE),
                         ((-6.5, -0.5), (-8.5, -1.5), (-8.5, -3.5))),
    # A foot in front, the other one behind, the free arm against its leg and the shoulders with it; then the foot
    # behind comes past the other, its heel up, the arm halfway, the head over the foot that carries.
    "left-step": standing((((-3.5, 0.5), (-3.5, 8.5)), 3.0), (((2.5, -0.5), (2.5, -10.5)), 3.0),
                          ((-6.5, -0.5), (-9.5, -4.5), (-8.5, -9.5)), 0.14),
    "left-passing": standing((((-3.5, 0.5), (-3.5, 3.5)), BARE), (((3.5, -0.5), (3.5, -7.5)), 1.0),
                             ((-6.5, -0.5), (-9.5, -1.5), (-10.5, -5.5)), 0.0, -1),
    "right-step": standing((((-3.5, -0.5), (-3.5, -10.5)), 3.0), (((2.5, 0.5), (2.5, 8.5)), 3.0),
                           ((-6.5, 0.5), (-9.5, 3.5), (-7.5, 8.5)), -0.14),
    "right-passing": standing((((-4.5, -0.5), (-4.5, -7.5)), 1.0), (((2.5, 0.5), (2.5, 3.5)), BARE),
                              ((-6.5, 0.5), (-9.5, 0.5), (-10.5, 4.5)), 0.0, 1),
    # The board swings in front of the body and turns from its edge to flat, half open here.
    "lowering": (("board", (7, 5), (-1, 3), HALF_OPEN, "ccC"), ("limb", ((-3.5, -2.5), (-3.5, -8.5)), BARE),
                 ("limb", ((2.5, -2.5), (2.5, -8.5)), BARE),
                 ("back", STANDING_BACK, STANDING_TOP, (0.2, 1)),
                 ("limb", ((-6.5, 0.5), (-6.5, 6.5), (1.5, 9.5)), BARE), ("limb", ((5.5, 0.5), (12.5, 4.5)), BARE),
                 ("zip", (-0.5, -1.5), (-0.5, -4.5)), ("head", (0, 3))),
    "wading": (("ring", (0, -2), 14, 8, "f....fff.fff"), ("board", (0, 7), (0, 1), BOARD[:22]),
               ("back", STANDING_BACK, STANDING_TOP, (0, 1)),
               ("limb", ((-6.5, 0.5), (-9.5, 3.5), (-7.5, 8.5)), BARE),
               ("limb", ((6.5, 0.5), (9.5, 3.5), (7.5, 8.5)), BARE), ("zip", (-0.5, -2.5), (-0.5, -4.5)),
               ("head", (0, 2))),
    "jumping": (("ring", (0, -10), 15, 8, "f....ff.ff.f"), ("board", (0, 4), (0, 1), BOARD),
                ("limb", ((-3.5, -5.5), (-6.5, -12.5)), BARE), ("limb", ((3.5, -5.5), (6.5, -12.5)), BARE),
                ("back", LYING_BACK[:9], LYING_TOP, (0, 1)),
                ("limb", ((-5.5, 0.5), (-10.5, 1.5), (-7.5, 6.5)), BARE),
                ("limb", ((5.5, 0.5), (10.5, 1.5), (7.5, 6.5)), BARE), ("zip", (-0.5, -1.5), (-0.5, -5.5)),
                ("head", (0, 6))),
    "lying": lying(FORWARD, mirrored(FORWARD), ("ring", (0, -14), 11, 5, "f....ffffff."), feet=(4.5, 4.5)),
    "floating": lying(CHIN, mirrored(CHIN)),
    "left-reach": stroke(REACH, HIP, 1, *REACH_WAKE, *other(HIP_WAKE)),
    "left-catch": stroke(CATCH, LIFT, 1, *CATCH_WAKE, *other(LIFT_WAKE)),
    "left-pull": stroke(PULL, RETURN, -1, *PULL_WAKE),
    "left-push": stroke(PUSH, SWING, -1, *PUSH_WAKE),
    "right-reach": stroke(HIP, REACH, 1, *HIP_WAKE, *other(REACH_WAKE)),
    "right-catch": stroke(LIFT, CATCH, 1, *LIFT_WAKE, *other(CATCH_WAKE)),
    "right-pull": stroke(RETURN, PULL, -1, *other(PULL_WAKE)),
    "right-push": stroke(SWING, PUSH, -1, *other(PUSH_WAKE)),
    # The nose goes under the hands, all of it under water, the nose first out, then the water runs off.
    "pushing": (*lying(GRIP, mirrored(GRIP), ("ring", (0, 10), 11, 9, "ffffff......"), feet=(1.5, 4.5)),
                ("sink", 8, 1)),
    "under": (*lying(FORWARD, mirrored(FORWARD), ("ring", (0, -1), 15, 21, "ff.ffff.fff.")),
              ("sink", 99, -1)),
    "rising": (*lying(GRIP, mirrored(GRIP), ("ring", (0, 0), 14, 20, "f.ff.fff..ff")), ("sink", -2, -1)),
    "surfacing": lying(GRIP, mirrored(GRIP), ("ring", (0, -1), 15, 20, ".ff.f..ff.f.")),
    "left-stroke": swimming(CRAWL, mirrored(DRAG), -15, *SWIM_WAKE),
    "right-stroke": swimming(DRAG, mirrored(CRAWL), -16, *other(SWIM_WAKE)),
}


class Figure:
    """A frame of the surfer, drawn for the way it looks at: a letter of SURFER_COLORS by place from the pivot, x to the
    right and y down. Every edge is found at the centers of the pixels, so it is as sharp in all the directions."""

    def __init__(self, forward):
        self.forward, self.cells = forward, {}

    def turned(self, x, y):
        """Where a place of the person is on the screen."""
        ahead, up = self.forward
        return x * up + y * ahead, x * ahead - y * up

    def seen(self, column, row):
        """The place of the person at the center of a pixel."""
        ahead, up = self.forward
        x, y = column + 0.5, row + 0.5
        return x * up + y * ahead, x * ahead - y * up

    def profile(self, halves, middle, start, axis, right=None):
        """The pixels of a shape given by its half width at each pixel along an axis, from start in front of its middle,
        that goes to a corner of a pixel. Its right side has other half widths when they are given."""
        left, top = (math.floor(part + 0.5) for part in self.turned(*middle))
        ahead, up = self.turned(*axis)
        length = math.sqrt(ahead * ahead + up * up)
        ahead, up = ahead / length, up / length

        def within(x, y):
            along, across = start - (x * ahead + y * up), y * ahead - x * up
            if not 0 <= along < len(halves):
                return False
            sides = right if right and across > 0 else halves
            along = min(max(along - 0.5, 0.0), len(halves) - 1.0)
            first = int(along)
            half = sides[first] + (sides[min(first + 1, len(sides) - 1)] - sides[first]) * (along - first)
            return abs(across) < half
        reach = range(-len(halves), len(halves))
        return {(left + x, top + y) for x in reach for y in reach if within(x + 0.5, y + 0.5)}

    def path(self, places):
        """The pixels that places of the person are in."""
        return [tuple(math.floor(part) for part in self.turned(*place)) for place in places]

    def board(self, middle, axis, halves, colors="wcC"):
        """The board: a dark line around it, lit from the left, its stringer in the middle."""
        whole = self.profile(halves, middle, NOSE, axis)
        inside = {(x, y) for x, y in whole if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= whole}
        self.cells.update(dict.fromkeys(whole, "k"))
        self.shade(inside, colors)
        stringer = self.profile((1,) * len(halves), middle, NOSE, axis) & inside
        self.shade(stringer, "wwW")

    def rail(self, middle, axis):
        """The board on its edge: a dark line around its rail, and one line that takes the light on the side of it."""
        whole = self.profile(RAIL_DECK, middle, NOSE, axis, RAIL_BOTTOM)
        inside = {(x, y) for x, y in whole if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= whole}
        across, down = self.turned(axis[1], -axis[0])
        side = 1 if across * LIGHT[0] + down * LIGHT[1] > 0 else -1
        x, y = ((part > 0.1) - (part < -0.1) for part in (across * side, down * side))
        self.cells.update(dict.fromkeys(whole, "k"))
        self.cells.update({(left, top): "c" if {(left + x, top), (left, top + y)} <= inside else "w"
                           for left, top in inside})

    def limb(self, joints, bare):
        """A limb through its joints: the sleeve, then the bare end."""
        path = self.path(joints)
        parts = list(zip(path, path[1:]))
        (x, y), (to_x, to_y) = parts[-1]
        length = math.sqrt((to_x - x) ** 2 + (to_y - y) ** 2)
        part = max(0.0, 1 - bare / length)
        wrist = x + (to_x - x) * part, y + (to_y - y) * part
        hand = around([(wrist, (to_x, to_y))], LIMB)
        self.shade(around([*parts[:-1], ((x, y), wrist)], LIMB) - hand, "Nnd")
        self.shade(hand, "ssS")

    def back(self, halves, top, axis):
        """The back, in its wetsuit."""
        self.shade(self.profile(halves, (0, 0), top, axis), "Nnd")

    def line(self, places, color="f"):
        """A line of one pixel from place to place."""
        path = self.path(places)
        for (x, y), (to_x, to_y) in zip(path, path[1:]):
            steps = max(abs(to_x - x), abs(to_y - y), 1)
            for i in range(steps + 1):
                self.cells[x + (2 * (to_x - x) * i + steps) // (2 * steps),
                           y + (2 * (to_y - y) * i + steps) // (2 * steps)] = color

    def zip(self, top, bottom):
        """The zip of the wetsuit."""
        self.line((top, bottom), "y")

    def head(self, middle):
        """The head: the hair, a lock that takes the light, and a line of the face in front."""
        left, top = (math.floor(part + 0.5) for part in self.turned(*middle))
        ahead, up = self.turned(0, 1)
        disc = {(x, y) for x in range(-5, 5) for y in range(-5, 5) if (x + 0.5) ** 2 + (y + 0.5) ** 2 < HEAD * HEAD}
        self.shade({(left + x, top + y) for x, y in disc}, "Hhh")
        self.cells.update({(left + x, top + y): "H" for x in (-3, -2) for y in (-2, -1, 0)})
        for x, y in disc:
            if (x + 0.5) * ahead + (y + 0.5) * up > 3.2:
                self.cells[left + x, top + y] = "s"

    def ring(self, middle, across, down, arcs):
        """A broken ring of foam, an oval given by its middle, its two radii and the twelfths of a turn it has, from the
        right of the person to its front."""
        for column in range(-BOARD_PIVOT, BOARD_PIVOT):
            for row in range(-BOARD_PIVOT, BOARD_PIVOT):
                x, y = self.seen(column, row)
                x, y = (x - middle[0]) / across, (y - middle[1]) / down
                far = math.sqrt(x * x + y * y)
                if 0.86 <= far < 1.0 and arcs[sector(x / far, y / far)] != ".":
                    self.cells[column, row] = "f" if far > 0.92 else "F"

    def foam(self, rng, step, ways, far, sizes):
        """Heaps of white water around the middle, each one swelling, then shrinking, over the steps of the tumble."""
        for index, (across, down) in enumerate(ways):
            reach = (far + rng.between(-2, 2)) / math.sqrt(across * across + down * down)
            size = rng.between(*sizes) + (0, 1, 0, -1)[(step + index) % TUMBLE_POSES] + 0.5
            x, y = across * reach + (0, 1, 0, -1)[step], down * reach + (0, 0, -1, -1)[step]
            self.shade(around([((x, y), (x, y))], size), "ffF")

    def drops(self, rng, count):
        """Drops thrown out of the white water, others at each step."""
        for _ in range(count):
            place = rng.between(-22, 21), rng.between(-22, 21)
            if place[0] ** 2 + place[1] ** 2 < 480:
                self.cells.setdefault(place, "f")

    def shadow(self, across, down):
        """The shadow on the sand of what is drawn, moved to the right and down."""
        for x, y in list(self.cells):
            self.cells.setdefault((x + across, y + down), "x")

    def waterline(self):
        """The darker line of the water along what floats, on its right and under it; what is under water has none."""
        for x, y in [place for place, letter in self.cells.items() if letter not in "fFgGauvV"]:
            for place in ((x + 1, y), (x, y + 1), (x + 1, y + 1)):
                self.cells.setdefault(place, "a")

    def sink(self, limit, side):
        """What is in front of a line, or behind it, is under water: a darker shape, the foam stays."""
        for place, color in self.cells.items():
            x, y = self.seen(*place)
            if (y - limit - 0.05 * x * x * side) * side > 0:
                self.cells[place] = SUNK.get(color, color)

    def shade(self, pixels, colors):
        """Paints pixels by the way their edge faces: toward the light, else, away from it."""
        light, middle, dark = colors
        for x, y in pixels:
            facing = 0.0
            if not {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= pixels:
                out = [(dx, dy) for dx, dy in AROUND if (x + dx, y + dy) not in pixels]
                across, down = sum(dx for dx, _ in out), sum(dy for _, dy in out)
                facing = (across * LIGHT[0] + down * LIGHT[1]) / math.sqrt(across * across + down * down or 1)
            self.cells[x, y] = light if facing > 0.2 else dark if facing < -0.2 else middle


AROUND = tuple((dx, dy) for dx in range(-2, 3) for dy in range(-2, 3) if (dx, dy) != (0, 0))
# The ones of them at the edge, a whole turn of ways.
RIM = tuple((dx, dy) for dx, dy in AROUND if 2 in (abs(dx), abs(dy)))


def around(parts, reach):
    """The pixels nearer than a reach to one of some segments between pixels."""
    pixels = set()
    for (x, y), (to_x, to_y) in parts:
        length = (to_x - x) ** 2 + (to_y - y) ** 2
        columns = range(math.floor(min(x, to_x) - reach), math.ceil(max(x, to_x) + reach) + 1)
        rows = range(math.floor(min(y, to_y) - reach), math.ceil(max(y, to_y) + reach) + 1)
        for column in columns:
            for row in rows:
                part = ((column - x) * (to_x - x) + (row - y) * (to_y - y)) / length if length else 0.0
                part = min(1.0, max(0.0, part))
                far = (x + (to_x - x) * part - column) ** 2 + (y + (to_y - y) * part - row) ** 2
                if far <= reach * reach:
                    pixels.add((column, row))
    return pixels


def sector(x, y):
    """The twelfth of a turn a way is in, without any trigonometry: the same on every machine."""
    a, b = abs(x), abs(y)
    third = 0 if b < 0.5 else 1 if b < 0.8660254 else 2
    quarter = (0 if y >= 0 else 3) if x >= 0 else (1 if y >= 0 else 2)
    return quarter * 3 + (third if quarter % 2 == 0 else 2 - third) if a or b else 0


def is_carried(kind, values):
    """Tells if a part of a pose is the board or its leash, the only dark line."""
    return kind in ("board", "rail") or kind == "line" and values[-1] == "k"


# The poses whose foam is over the board, not around it: the water that closes on it, and runs off it.
DIVES = ("pushing", "under", "rising", "surfacing")
AWASH = (*DIVES, "left-stroke", "right-stroke")


def drawn(pose, forward, board=True):
    """The pixels of a pose for the way it looks at, from its parts, with or without the board. Without it, the water
    is left out where a board of any length lies: the game draws the board under the surfer. The ring of a dive is as long
    as the board, so it is in the sheet of the board."""
    figure = Figure(forward)
    for kind, *values in SURFER_48[pose]:
        if board or not (is_carried(kind, values) or kind == "ring" and pose in DIVES):
            getattr(figure, kind)(*values)
        elif kind == "board" and pose not in AWASH:
            clear(figure, values[1])
    return figure.cells


def clear(figure, axis):
    """Takes away the water where the narrowest board lies, up to the nose of the longest one."""
    for place in figure.profile((7,) * (LONGEST + FLAT_TAIL), (0, 0), LONGEST, axis):
        figure.cells.pop(place, None)


# The surfer rolled in the white water: at each step of the loop the way the board points to and its half widths, seen
# flat, then on its edge; the way the head is, then the places of the hands and of the feet.
TUMBLE_ROLLS = (
    ((-6, 3), (1, 2), BOARD, (3, 1), ((9.5, -9.5), (-3.5, 11.5)), ((-14.5, -2.5), (-11.5, -9.5))),
    ((5, 5), (-2, 1), HALF_OPEN, (-1, 2), ((-13.5, 5.5), (10.5, 8.5)), ((9.5, -12.5), (1.5, -14.5))),
    ((5, -5), (-1, -2), BOARD, (-2, 1), ((-11.5, -8.5), (2.5, 13.5)), ((12.5, 4.5), (13.5, -3.5))),
    ((-4, -6), (2, -1), HALF_OPEN, (1, -3), ((-10.5, -10.5), (12.5, -7.5)), ((-7.5, 13.5), (1.5, 14.5))),
)


def tumble(step, board=True):
    """A frame of the surfer and its board rolled in the foam, half hidden by it, or without the board, or with the one of
    a name."""
    figure, rng = Figure(DIRECTIONS["up"]), Rng(500)
    middle, axis, halves, way, hands, feet = TUMBLE_ROLLS[step]
    figure.foam(rng, step, RIM, 12, (4, 6))
    figure.foam(rng, step, RIM[::3], 5, (4, 6))
    if board in BOARDS:
        lay(figure, board, middle, axis, board_length(board) // 2, 1.0 if halves is BOARD else 0.5)
    elif board:
        figure.board(middle, axis, halves)
    length = math.sqrt(way[0] ** 2 + way[1] ** 2)
    ahead, up = way[0] / length, way[1] / length

    def at(x, y):
        return x * up + y * ahead, y * up - x * ahead
    for foot, side in zip(feet, (-2.0, 2.0)):
        figure.limb((at(side, -6.0), foot), BARE)
    figure.back(LYING_BACK[:9], LYING_TOP, way)
    for hand, side in zip(hands, (-5.0, 5.0)):
        figure.limb((at(side, 0.0), hand), BARE)
    figure.head(tuple(math.floor(part + 0.5) for part in at(0.0, 6.0)))
    figure.foam(rng, step, [RIM[(5 * index + 3 * step) % len(RIM)] for index in range(8)], 10, (1, 4))
    figure.drops(Rng(510 + step), 60)
    return figure.cells


@functools.cache
def surfer_rows(board=True):
    """The pixels of the surfer seen from straight above: a row a direction, its animations one after the other, then
    the tumble."""
    return [[drawn(pose, forward, board) for poses, _, _ in ANIMATIONS.values() for pose in poses]
            for forward in DIRECTIONS.values()] + [[tumble(step, board) for step in range(TUMBLE_POSES)]]


@functools.cache
def surfer(board=True):
    """The sheet of the surfer, with its board or without it."""
    return surfer_image(board, {**{letter: color + (255,) for letter, color in SURFER_COLORS.items()}, **SUNK_COLORS,
                                **GROUND_COLORS})


# The layer the game tints, the wetsuit: the letters it covers, in the light and in the shade, as grays. The boards have
# sheets of their own.
LAYERS = {SURFER_SUIT: {"N": 255, "n": 200, "d": 150}}
SUIT_LAYER = {letter: (gray, gray, gray, 255) for letter, gray in LAYERS[SURFER_SUIT].items()}


def surfer_suit():
    """The layer of the wetsuit of the surfer, transparent elsewhere."""
    return surfer_image(False, SUIT_LAYER)


def surfer_image(board, colors):
    """The cells of the surfer in some colors, a letter that has none being transparent."""
    return pasted(surfer_rows(board), SURFER_CELL, SURFER_COLUMNS, colors, "the surfer")


def pasted(rows, size, columns, colors, what):
    """A sheet: rows of cells of letters by place from the pivot at their middle, a letter without a color being
    transparent."""
    image = Image.new("RGBA", (columns * size, len(rows) * size), (0, 0, 0, 0))
    pivot = PIVOT if size == SURFER_CELL else size // 2
    for row, frames in enumerate(rows):
        for column, cells in enumerate(frames):
            for (x, y), dot in cells.items():
                if not (-pivot <= x < pivot and -pivot <= y < pivot):
                    raise ValueError(f"{what} leaves its cell in row {row}, column {column}, at {x}, {y}")
                if dot in colors:
                    image.putpixel((column * size + pivot + x, row * size + pivot + y), colors[dot])
    return image


def sheet_file(image, size, pivot, columns, rows, moves):
    """A sheet definition file of the engine: the grid, the pivot, the animations."""
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": image, "cellWidth": size, "cellHeight": size, "columns": columns, "rows": rows,
            "pivotX": pivot, "pivotY": pivot, "animations": moves}


def layer_sheet(sheet, image):
    """The sheet definition file of a layer: the cells of a sheet, drawn with it, without its animations."""
    return {**sheet, "image": image, "animations": {}}


def surfer_frames(name, direction="up"):
    """The cells of an animation in a direction, counted by rows from the top left one."""
    if name == TUMBLE:
        first, count = len(DIRECTIONS) * SURFER_COLUMNS, TUMBLE_POSES
    else:
        before = list(ANIMATIONS)[:list(ANIMATIONS).index(name)]
        first = list(DIRECTIONS).index(direction) * SURFER_COLUMNS + sum(len(ANIMATIONS[other][0]) for other in before)
        count = len(ANIMATIONS[name][0])
    return list(range(first, first + count))


def surfer_sheet():
    """The sheet definition file of the engine: the grid of the surfer, its pivot at the shoulders, and its
    animations, <animation>_<direction>."""
    animations = {f"{name}_{direction}": {"frames": surfer_frames(name, direction), "frameDuration": seconds,
                                          "loop": loop}
                  for name, (_, seconds, loop) in ANIMATIONS.items() for direction in DIRECTIONS}
    animations[TUMBLE] = {"frames": surfer_frames(TUMBLE), "frameDuration": TUMBLE_SECONDS, "loop": "loop"}
    return sheet_file(SURFER, SURFER_CELL, PIVOT, SURFER_COLUMNS, SURFER_ROWS, animations)


# -------------------------------------------------------------------------------------------------------- boards


@functools.cache
def generator(name):
    """Another generator of this folder, loaded as a module: they load this one, so not before it is needed."""
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), ROOT / f"game/src/assets/{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


# The cells of the boards, wider than those of the surfer, with the same pivot; how far a nose may go in them, and how far
# behind the shoulders the tail of a board that lies under the surfer is, at the toes.
BOARD_CELL, BOARD_PIVOT, LONGEST, FLAT_TAIL = 64, 32, 30, 17
# The half width of a board, in pixels for an inch of the boards of the shop: more than true, as the surfer.
BOARD_WIDE = 0.365
# The parts of a board, each a color of its own that the game changes for the one of the color and of the material (the
# keys of BoardPalette): the rim, the edge in the light, plain and in the shade, the ground, the lines of its planks, its
# weave and where both cross, the bands that tell its shape, the stringer and the pad of the back foot. As they are, they
# show a red board of fiber glass.
BOARD_COLORS = {
    "k": (38, 34, 52), "1": (250, 136, 112), "2": (236, 92, 70), "3": (196, 62, 60), "4": (236, 92, 71),
    "5": (236, 93, 70), "6": (235, 92, 70), "7": (235, 93, 70), "8": (232, 234, 226), "9": (255, 240, 206),
    "0": (58, 52, 74),
}
# The poses of a board, a column each, in the eight directions: against the hip, brought down, laid on the water, under
# the surfer that jumps on it, flat; pushed under, under, coming out; adrift behind a swimmer; then those of the ride: under
# a surfer that sits and that turns, on a rail, across at the lip, over its shadow, and flying away.
BOARD_POSES = ("edge", "half-open", "wading", "jumping", "flat", "pushing", "under", "rising",
               "surfacing", "left-stroke", "right-stroke", "sit-up", "sit-down", "swing", "in", "out", "snap-1", "snap-2", "air-1", "air-2", "thrown",
               "flung")
# The frames half hidden by white water, that are drawn over the surfer: only what shows of the board. They are on the row
# after the directions: those of the tumble, then the splash in each direction.
SPLASH = "splash"
# The pose of the board for each pose of the surfer that has not its own.
BOARD_OF = {
    **dict.fromkeys(("standing", "left-step", "left-passing", "right-step", "right-passing"), "edge"),
    "lowering": "half-open",
    **dict.fromkeys((*ANIMATIONS["paddle"][0], "lying", "floating", "settle", "press",
                      "tuck", "crouch", "stand-up", "trim-1", "trim-2", "low-1", "low-2"), "flat"),
    "in-1": "in", "in-2": "in", "out-1": "out", "out-2": "out",
}


@functools.cache
def board_number(constant):
    """A number of BoardTuning.java."""
    found = re.search(rf"\bdouble {constant} = ([0-9.]+);", BOARD_TUNING.read_text(encoding="utf-8"))
    if not found:
        sys.exit(f"{constant} not found in {BOARD_TUNING}")
    return float(found.group(1))


def board_meters(name):
    """The length of a board in meters."""
    return board_number(f"{name.upper().replace('-', '_')}_LENGTH")


@functools.cache
def board_length(name):
    """The length of a board seen from above in pixels."""
    return math.floor(board_number("BOARD_SCALE") * board_meters(name) + 0.5)


# The boards that show a stringer in the shop, a pixel wide; the middle line of the fish, the gun and the retro is a band.
STRINGERS = ("shortboard", "hybrid", "funboard")


def board_letter(name, spot, pixel):
    """The part of a board inside its edge: at a distance from its middle and from its rim, at a place from the nose in
    hundredths, on its left or on its right; then its pixel."""
    away, rail, at, side = spot
    middle = away < 1 and side > 0
    if name in ("shortboard", "soft-top") and 82 < at < 96 and rail > 1:
        return "0"
    # the bands of the shop, as wide as this scale can show
    if {"shortboard": at < 21, "fish": 2 <= rail < 3 or middle, "hybrid": 26 < at < 34, "funboard": 62 < at < 76 or 80 < at < 84,
            "egg": 2 <= rail < 3, "longboard": 2 <= away < 4, "gun": 32 < at < 37 or 41 < at < 44 or middle,
            "soft-top": rail < 2 or 72 < at < 76, "retro": 3 <= away < 4 or middle}[name]:
        return "8"
    if middle and name in STRINGERS:
        return "9"
    plank, weave = math.floor(away) == 3 or math.floor(away) == 6 and side > 0, (pixel[0] + 2 * pixel[1]) % 4 == 0
    return "7" if plank and weave else "5" if plank else "6" if weave else "4"


def lay(figure, name, middle, axis, start, thin=1.0, cut=None):
    """Draws a board seen from above on a figure: its shape, its nose at a distance from its middle, thinner when it is
    seen from the side, and cut at a length."""
    shop, length = generator("generate-ui"), board_length(name)
    _, inches, outline = shop.BOARDS[name]
    left, top = (math.floor(part + 0.5) for part in figure.turned(*middle))
    ahead, up = figure.turned(*axis)
    size = math.sqrt(ahead * ahead + up * up)
    ahead, up = ahead / size, up / size
    spots, reach = {}, range(-max(start, length - start) - 9, max(start, length - start) + 9)
    for x in reach:
        for y in reach:
            along = start - ((x + 0.5) * ahead + (y + 0.5) * up)
            if not 0 <= along < (cut or length):
                continue
            across, at = (y + 0.5) * ahead - (x + 0.5) * up, 100 * along / length
            if abs(across) > 9:
                continue
            half = max(1.0, inches * BOARD_WIDE * thin * shop.breadth(outline, at) / 100)
            # the two tails of a fish
            if abs(across) < half and not (name == "fish" and at > 84 and abs(across) < (at - 84) * 0.25 * thin):
                spots[left + x, top + y] = abs(across), half - abs(across) - 1, at, 1 if across > 0 else -1
    whole = set(spots)
    inside = {(x, y) for x, y in whole if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= whole}
    figure.cells.update(dict.fromkeys(whole, "k"))
    figure.shade(inside, "123")
    deep = {(x, y) for x, y in inside if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= inside}
    figure.cells.update({place: board_letter(name, spots[place], place) for place in deep})


def rail(figure, name):
    """Draws a board on its edge against the hip: a dark line around its rail, and one line that takes the light."""
    length = board_length(name)
    whole = figure.profile((2,) * length, (10, 0), length // 2, (0, 1), (0, 1, 1, 1, 1) + (2,) * (length - 9) + (1, 1, 1, 0))
    inside = {(x, y) for x, y in whole if {(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)} <= whole}
    across, down = figure.turned(1, 0)
    side = 1 if across * LIGHT[0] + down * LIGHT[1] > 0 else -1
    x, y = ((part > 0.1) - (part < -0.1) for part in (across * side, down * side))
    figure.cells.update(dict.fromkeys(whole, "k"))
    figure.cells.update({(left, top): "4" if {(left + x, top), (left, top + y)} <= inside else "1" for left, top in inside})


def dive_ring(figure, pose, nose):
    """The broken ring of foam around a board that dives, as long as it, open where the deck goes through."""
    _, _, across, down, arcs = next(part for part in SURFER_48[pose] if part[0] == "ring")
    if pose == "pushing":
        # around the nose, from where it goes in
        middle, down = (nose + 8) / 2, max(down, (nose - 8) / 2 + 4)
    else:
        middle, down = (nose - FLAT_TAIL) / 2, (nose + FLAT_TAIL) / 2 + down - 16
    figure.ring((0, middle), across, min(down, BOARD_PIVOT - 1 - middle), arcs)


def place_board(figure, name, pose):
    """Draws a board as a pose has it. Under the surfer its tail stays at the toes, whatever its length."""
    length = board_length(name)
    nose, half = length - FLAT_TAIL, length // 2
    if pose == "edge":
        rail(figure, name)
        cast(figure)
    elif pose == "half-open":
        lay(figure, name, (7, 5), (-1, 3), half, 0.5)
    elif pose == "wading":
        # the surfer is on its feet behind it: its tail is under the body
        far = min(nose + 8, LONGEST)
        lay(figure, name, (0, 0), (0, 1), far, cut=far)
        figure.waterline()
    elif pose == "jumping":
        lay(figure, name, (0, 0), (0, 1), min(nose + 5, LONGEST))
        figure.waterline()
    elif pose in ("left-stroke", "right-stroke"):
        adrift = -15 if pose == "left-stroke" else -16
        lay(figure, name, (0, adrift), (1, 0), half, 0.78)
        figure.waterline()
        figure.line(((-3.5, -8.5), (-7.5, -7.5), (-11.5, -9.5), (half - length + 1.5, adrift + 0.5)), "k")
    else:
        if pose in DIVES:
            dive_ring(figure, pose, nose)
        lay(figure, name, (0, 0), (0, 1), nose)
        for kind, *values in SURFER_48.get(pose, ()):
            if kind == "sink":
                figure.sink(*values)
        figure.waterline()


def cast(figure):
    """The shadow on the sand of a board carried, but where the surfer beside it has its own."""
    body = drawn("standing", figure.forward, False)
    figure.shadow(*BOARD_SHADOW)
    figure.cells = {place: letter for place, letter in figure.cells.items() if letter != "x" or place not in body}


def ride_board(name, pose, direction):
    """A figure with a board alone, as a pose of the ride has it, on its shadow and with its rail in the water."""
    ride, length = generator("generate-ride"), board_length(name)
    nose, half, side = length - FLAT_TAIL, length // 2, 1
    ahead, up = DIRECTIONS[direction]
    if pose.startswith("snap-"):
        side = 1 if ahead > 0 or not ahead and up > 0 else -1
        along, aside = ride.ACROSS[int(pose[-1]) - 1]
        ahead, up = ahead * along + up * aside * side, up * along - ahead * aside * side
    figure = ride.Rider((ahead, up))
    if pose in ("sit-up", "sit-down"):
        # on the tail, that is under water; a long board is held nearer to its middle
        lay(figure, name, (0, 0), (0, 1), min(length - 10, LONGEST) - (pose == "sit-down"))
        figure.sink(-5, -1)
        figure.waterline()
    elif pose == "swing":
        lay(figure, name, (0, 5), (-1, 5), min(length - 10, LONGEST) - 6)
        figure.sink(-5, -1)
        figure.waterline()
    elif pose in ("in", "out"):
        side = 1 if pose == "in" else -1
        lay(figure, name, (-side, 0), (0, 1), nose)
        figure.dip((-side, 0), (0, 1), side, 3.5)
        figure.waterline()
    elif pose.startswith("snap-"):
        lay(figure, name, (0, 0), (0, 1), nose)
        figure.dip((0, 0), (0, 1), -side, 4.5)
        figure.waterline()
    elif pose in ("air-1", "air-2"):
        figure.rise(8)
        lay(figure, name, (0, 0), (0, 1) if pose == "air-1" else (-1, 4), min(nose, 23))
    elif pose == "thrown":
        lay(figure, name, (-3, -3), (1, 3), half, 0.78)
    else:
        if pose == "flung":
            figure.rise(5)
        lay(figure, name, (-6, -8) if pose == "flung" else (-7, -7), (3, -2), half, 0.5)
    figure.land()
    return figure


def board_cell(name, pose, direction):
    """The pixels of a board alone in a pose."""
    if pose in BOARD_POSES[BOARD_POSES.index("sit-up"):]:
        return ride_board(name, pose, direction).cells
    figure = Figure(DIRECTIONS[direction])
    place_board(figure, name, pose)
    return figure.cells


def shown_board(cells):
    """What shows of a board in the white water: the pixels of the board and nothing else."""
    return {place: letter for place, letter in cells.items() if letter in BOARD_COLORS}


def tumble_board(name, step):
    """What shows of a board rolled in the foam with its surfer."""
    return shown_board(tumble(step, name))


def splash_board(name, direction):
    """What shows of a board in the splash of a fall."""
    ride = generator("generate-ride")
    figure = ride.Rider(DIRECTIONS[direction])
    for kind, *values in ride.POSES[SPLASH]:
        if kind == "board":
            lay(figure, name, (-7, -7), (3, -2), board_length(name) // 2, 0.5)
        else:
            getattr(figure, kind)(*values)
    figure.land()
    return shown_board(figure.cells)


@functools.cache
def board_sheet(name):
    """The sheet of a board: a row a direction with its poses, then what shows of it in the white water."""
    rows = [[board_cell(name, pose, direction) for pose in BOARD_POSES] for direction in DIRECTIONS]
    rows.append([tumble_board(name, step) for step in range(TUMBLE_POSES)]
                + [splash_board(name, direction) for direction in DIRECTIONS])
    colors = {**generator("generate-ride").COLORS, **SUNK_COLORS, **GROUND_COLORS,
              **{letter: color + (255,) for letter, color in BOARD_COLORS.items()}}
    return pasted(rows, BOARD_CELL, len(BOARD_POSES), colors, f"the {name}")


def board_moves():
    """The sheet definition file of the boards, the same grid for all: for each animation of the surfer and of the
    ride, the cell of the board in each of its frames."""
    ride, moves = generator("generate-ride"), {}
    over = len(DIRECTIONS) * len(BOARD_POSES)
    for name, (poses, seconds, loop) in {**ANIMATIONS, **ride.ANIMATIONS}.items():
        for row, direction in enumerate(DIRECTIONS):
            frames = [over + TUMBLE_POSES + row if pose == SPLASH
                      else row * len(BOARD_POSES) + BOARD_POSES.index(BOARD_OF.get(pose, pose))
                      for pose in poses]
            moves[f"{name}_{direction}"] = {"frames": frames, "frameDuration": seconds, "loop": loop}
    moves[TUMBLE] = {"frames": [over + step for step in range(TUMBLE_POSES)], "frameDuration": TUMBLE_SECONDS,
                     "loop": "loop"}
    return sheet_file(BOARDS["shortboard"], BOARD_CELL, BOARD_PIVOT, len(BOARD_POSES), SURFER_ROWS, moves)


# --------------------------------------------------------------------------------------------------------- rider


def rider_cell(pose, direction):
    """The pixels of a pose of the ride without the board, that the game draws under it."""
    ride = generator("generate-ride")
    ahead, up = DIRECTIONS[direction]
    if pose.startswith("snap-"):
        side = 1 if ahead > 0 or not ahead and up > 0 else -1
        along, aside = ride.ACROSS[int(pose[-1]) - 1]
        ahead, up = ahead * along + up * aside * side, up * along - ahead * aside * side
        pose = f"snap-{'right' if side > 0 else 'left'}-{pose[-1]}"
    figure, flying = ride.Rider((ahead, up)), pose.startswith("air-")
    for kind, *values in ride.POSES[pose]:
        if kind == "board" and pose not in ("thrown", "flung", SPLASH) and not flying:
            clear(figure, values[1])
        elif not is_carried(kind, values):
            getattr(figure, kind)(*values)
    figure.land()
    if flying or pose.startswith("sit-") or pose == "swing":
        # the shadow of the body falls on the board, that hides the legs under it
        hidden = figure.profile((7,) * 2 * PIVOT, (0, 0), PIVOT, (0, 1))
        figure.cells = {place: letter for place, letter in figure.cells.items() if letter not in "au" or place not in hidden}
    return figure.cells


@functools.cache
def rider(suit=False):
    """The sheet of the surfer on a wave, without its board, or the layer of its wetsuit."""
    ride = generator("generate-ride")
    rows = [[rider_cell(pose, direction) for poses, _, _ in ride.ANIMATIONS.values() for pose in poses]
            for direction in DIRECTIONS]
    return pasted(rows, SURFER_CELL, len(rows[0]), SUIT_LAYER if suit else ride.COLORS, "the rider")


def rider_moves():
    """The sheet definition file of the surfer on a wave."""
    moves, first = {}, 0
    for direction in DIRECTIONS:
        for name, (poses, seconds, loop) in generator("generate-ride").ANIMATIONS.items():
            moves[f"{name}_{direction}"] = {"frames": list(range(first, first + len(poses))), "frameDuration": seconds,
                                            "loop": loop}
            first += len(poses)
    return sheet_file(RIDER, SURFER_CELL, PIVOT, first // len(DIRECTIONS), len(DIRECTIONS), moves)


# ---------------------------------------------------------------------------------------------------------- wade

# The rings around a surfer on its feet in the water: how many frames for one to go out and vanish, the seconds of each,
# the pixels from the middle where it starts and where it ends, the arcs it is cut in, and how much of them stays.
WADE_FRAMES, WADE_SECONDS, WADE_REACH, WADE_ARCS, WADE_LEFT = 8, 0.12, (9.0, 19.0), 16, (92, 45)


def wade_cell(frame):
    """Two rings that follow each other, thinner and more broken as they go out."""
    cell, middle = Image.new("RGBA", (SURFER_CELL, SURFER_CELL), (0, 0, 0, 0)), PIVOT
    for rank in (0, 1):
        way = (frame + rank * WADE_FRAMES / 2) % WADE_FRAMES / WADE_FRAMES
        radius = WADE_REACH[0] + (WADE_REACH[1] - WADE_REACH[0]) * way
        rng = Rng(470 + rank)
        arcs = [rng.between(1, 100) for _ in range(WADE_ARCS)]
        left = WADE_LEFT[0] + (WADE_LEFT[1] - WADE_LEFT[0]) * way
        for y in range(SURFER_CELL):
            for x in range(SURFER_CELL):
                across, down = x + 0.5 - middle, y + 0.5 - middle
                arc = int((math.atan2(down, across) / math.tau + 0.5) * WADE_ARCS) % WADE_ARCS
                if abs(math.hypot(across, down) - radius) < 0.95 - 0.35 * way and arcs[arc] <= left:
                    # brighter on the side of the light, the upper left
                    lit = across + down < 0
                    cell.putpixel((x, y), FOAM_COLORS[0 if lit else 2] + (round(235 - 150 * way),))
    return cell


def wade():
    """The sheet of the rings, one row."""
    image = Image.new("RGBA", (WADE_FRAMES * SURFER_CELL, SURFER_CELL), (0, 0, 0, 0))
    for frame in range(WADE_FRAMES):
        image.paste(wade_cell(frame), (frame * SURFER_CELL, 0))
    return image


def wade_moves():
    """The sheet definition file of the rings."""
    moves = {"wade": {"frames": list(range(WADE_FRAMES)), "frameDuration": WADE_SECONDS, "loop": "loop"}}
    return sheet_file(WADE, SURFER_CELL, PIVOT, WADE_FRAMES, 1, moves)


# -------------------------------------------------------------------------------------------------------- ripple

# The water under a board that an unbroken wave lifts: how many frames for a ring to go out and vanish, the seconds of
# each, the pixels from the middle where it starts and where it ends, how much flatter than wide it is, the arcs it is cut
# in and how much of them stays, then the half sizes and the opacity of the darker water the board has left under it.
RIPPLE_FRAMES, RIPPLE_SECONDS, RIPPLE_REACH, RIPPLE_FLAT = 8, 0.16, (12.0, 22.0), 0.8
RIPPLE_ARCS, RIPPLE_LEFT, RIPPLE_SHADE = 20, (80, 40), (12.0, 9.0, 62)


def lifted_cell(frame):
    """Darker water, and two thin rings around it that follow each other, more broken as they go out."""
    cell, middle = Image.new("RGBA", (SURFER_CELL, SURFER_CELL), (0, 0, 0, 0)), PIVOT
    wide, tall, dark = RIPPLE_SHADE
    for y in range(SURFER_CELL):
        for x in range(SURFER_CELL):
            across, down = x + 0.5 - middle, y + 0.5 - middle
            if (across / wide) ** 2 + (down / tall) ** 2 < 1.0:
                cell.putpixel((x, y), (*SWELL_DARK, dark))
    for rank in (0, 1):
        way = (frame + rank * RIPPLE_FRAMES / 2) % RIPPLE_FRAMES / RIPPLE_FRAMES
        radius = RIPPLE_REACH[0] + (RIPPLE_REACH[1] - RIPPLE_REACH[0]) * way
        rng = Rng(530 + rank)
        arcs = [rng.between(1, 100) for _ in range(RIPPLE_ARCS)]
        left = RIPPLE_LEFT[0] + (RIPPLE_LEFT[1] - RIPPLE_LEFT[0]) * way
        for y in range(SURFER_CELL):
            for x in range(SURFER_CELL):
                across, down = x + 0.5 - middle, (y + 0.5 - middle) / RIPPLE_FLAT
                arc = int((math.atan2(down, across) / math.tau + 0.5) * RIPPLE_ARCS) % RIPPLE_ARCS
                if abs(math.hypot(across, down) - radius) < 0.7 and arcs[arc] <= left:
                    # brighter on the side of the light, the upper left
                    lit = across + down < 0
                    cell.putpixel((x, y), (*(FOAM_COLORS[1] if lit else SWELL_LIGHT), round(210 - 150 * way)))
    return cell


def lifted():
    """The sheet of the water under a lifted board, one row."""
    image = Image.new("RGBA", (RIPPLE_FRAMES * SURFER_CELL, SURFER_CELL), (0, 0, 0, 0))
    for frame in range(RIPPLE_FRAMES):
        image.paste(lifted_cell(frame), (frame * SURFER_CELL, 0))
    return image


def lifted_moves():
    """The sheet definition file of the water under a lifted board."""
    moves = {"ripple": {"frames": list(range(RIPPLE_FRAMES)), "frameDuration": RIPPLE_SECONDS, "loop": "loop"}}
    return sheet_file(RIPPLE, SURFER_CELL, PIVOT, RIPPLE_FRAMES, 1, moves)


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


# --------------------------------------------------------------------------------------------------------- shore

SHORE_WIDTH, SHORE_TICKS, SHORE_ROWS, SHORE_LINE, SHORE_SECONDS = 256, 6, 16, 10, 0.2
# The loop as a turn cut in six, in hundredths: the lace goes up and down with the first, slides with the second.
SHORE_TURN = ((100, 0), (50, 87), (-50, 87), (-100, 0), (-50, -87), (50, -87))
# The thin water toward the sand: the rows each band goes to, about, and how much of the ground it hides: little at the
# top, over the foam of the tiles, then all the end of the tiles, then less and less.
SHORE_BANDS = ((1, 120), (6, 235), (8, 190), (10, 150), (SHORE_ROWS, 115))


def lobes(rng):
    """The tongues of the lace: for each column, how far it is from the root of its tongue to the tip, in hundredths,
    then the reach and the place in the loop of that tongue."""
    columns, left = [], SHORE_WIDTH
    while left:
        width = rng.between(15, 33) if left > 66 else left if left <= 33 else left // 2
        reach, born = rng.between(300, 560), rng.between(0, SHORE_TICKS - 1)
        for x in range(width):
            away = abs(2 * x + 1 - width) * 100 // width
            columns.append((100 - away * away // 100, reach, born))
        left -= width
    return columns


def shore_frame(tick):
    """The edge of the water at a step of its loop: the thin water, the lace on its line, an inner strand of it from
    root to root, then the bubbles it leaves."""
    rng, (thin, _, pale, soft, white), pixels = Rng(600), PALETTES["splash"], {}
    tongues, base = lobes(rng), bends(rng, SHORE_WIDTH, 32, 100)
    torn, border = bends(rng, SHORE_WIDTH, 8, 100), bends(rng, SHORE_WIDTH, 16, 110)
    slide, lines = round(SHORE_TURN[tick][1] / 60), []
    for x, (part, reach, born) in enumerate(tongues):
        breath = 100 + SHORE_TURN[(tick + born // 2) % SHORE_TICKS][0] * 28 // 100
        out = part * reach * breath // 10000
        lines.append((SHORE_LINE - 3 + near(base[x] + out), SHORE_LINE - 4 + near(base[x] + out * 30 // 100)))
    for x, (edge, inner_line) in enumerate(lines):
        column = (x + slide) % SHORE_WIDTH
        for y in range(edge):
            alpha = next(alpha for bottom, alpha in SHORE_BANDS if y < bottom + near(border[x]))
            pixels[column, y] = (pale if y > inner_line else thin) + (alpha,)
        # both go on where they step up or down, and the outer one is thick at the tip
        before = lines[x - 1]
        pixels.update({(column, y): soft + (255,) for y in range(min(inner_line, before[1] + 1), inner_line + 1)
                       if torn[x] < 40})
        thick = edge - (tongues[x][0] > 45 and torn[x] > -50)
        pixels.update({(column, y): white + (255,) for y in range(min(thick, before[0] + 1), edge + 1)})
        if tongues[x][0] < 15:
            pixels.update({(column, inner_line - 1 - y): soft + (255 - 60 * y,) for y in range(2)})
    for index in range(32):
        bubble(pixels, rng, tick, slide, 8 * index, lines)
    return pixels


def bubble(pixels, rng, tick, slide, left, lines):
    """A bubble under the lace, or one inside it: it comes, grows and goes in a part of the loop."""
    x, born, down = left + rng.between(0, 7), rng.between(0, SHORE_TICKS - 1), rng.pick((-2, 2, 2, 3))
    age, row = (tick - born) % SHORE_TICKS, lines[x][0] + down
    if age < 4 and row < SHORE_ROWS:
        color = PALETTES["splash"][4 if age in (1, 2) else 3] + (255,)
        for place in range(x, x + 1 + (age == 2)):
            pixels[(place + slide) % SHORE_WIDTH, row] = color


def shore():
    """The strip of the edge of the water: its frames under each other."""
    image = Image.new("RGBA", (SHORE_WIDTH, SHORE_TICKS * SHORE_ROWS), (0, 0, 0, 0))
    for tick in range(SHORE_TICKS):
        for (x, y), color in shore_frame(tick).items():
            if not 0 <= y < SHORE_ROWS:
                raise ValueError(f"the edge of the water leaves its frame {tick} at {x}, {y}")
            image.putpixel((x, tick * SHORE_ROWS + y), color)
    return image


# -------------------------------------------------------------------------------------------------------- limits

LIMITS_WIDTH, GRAIN_ROWS, FOOT_ROWS, FOOT_LINE = 128, 64, 16, 8


def grains(seed, lengths):
    """A grain: rows of short lines of random lengths, each of one gray, the grays as frequent as each other. The ends of
    the lines are uneven, so that no gray draws a rectangle."""
    rng, values = Rng(seed), {}
    for y in range(GRAIN_ROWS):
        x, first = 0, rng.between(0, LIMITS_WIDTH - 1)
        while x < LIMITS_WIDTH:
            length, value = rng.between(*lengths), rng.between(0, 9999)
            for place in range(x, min(LIMITS_WIDTH, x + length)):
                values[(first + place) % LIMITS_WIDTH, y] = value * 100 + rng.between(0, 180000)
            x += length
    order = sorted(values, key=lambda place: (values[place], place))
    return {place: rank * 256 // len(order) for rank, place in enumerate(order)}


def dune_foot():
    """The foot of the dune: a rim of damp sand, dark in places, its shade on the dune, and tufts of grass on it."""
    rng, (_, light, shade_, dark, *_), sand, pixels = Rng(930), PALETTES["dune"], PALETTES["dry-sand"], {}
    edge = bends(rng, LIMITS_WIDTH, 8, 150)
    for x in range(LIMITS_WIDTH):
        top = FOOT_LINE + near(edge[x])
        if rng.between(1, 3) == 1:
            pixels[x, top - 1] = sand[2]
        pixels[x, top] = sand[3] if rng.between(1, 4) > 1 else dark
        pixels[x, top + 1] = dark if rng.between(1, 5) > 2 else shade_
        pixels[x, top + 2] = shade_
        if rng.between(1, 4) == 1:
            pixels[x, top + 3] = shade_ if rng.between(1, 2) == 1 else light
    left = rng.between(4, 14)
    while left < LIMITS_WIDTH:
        for x, y, color in tuft(TUFTS)(rng):
            pixels[(left + x) % LIMITS_WIDTH, FOOT_LINE - 3 + y] = PALETTES["dune"][color]
        left += rng.between(13, 44)
    return pixels


def limits():
    """The parts of the limits: the grain of the water, the one of the sand, then the foot of the dune."""
    image = Image.new("RGBA", (LIMITS_WIDTH, 2 * GRAIN_ROWS + FOOT_ROWS), (0, 0, 0, 0))
    for top, grain_ in ((0, grains(910, (3, 9))), (GRAIN_ROWS, grains(920, (1, 3)))):
        for (x, y), value in grain_.items():
            image.putpixel((x, top + y), (value, value, value, 255))
    for (x, y), color in dune_foot().items():
        image.putpixel((x, 2 * GRAIN_ROWS + y), color + (255,))
    return image


# ---------------------------------------------------------------------------------------------------------- wind

# What the wind moves, in the colors of generate-life.py: each frame is a moment of a life that goes on without a jump. The frames of each piece, and the letters a pixel goes through as it fades.
WIND_FRAMES = {"wind-streaks": 12, "wind-caps": 14, "wind-spray": 10, "wind-sand": 12}
FADED = {"s": "e", "e": "E", "E": "E", "q": "s", "n": "e", "m": "q", "i": "I", "I": "J", "d": "D", "j": "K", "w": "m"}


@functools.cache
def wind_colors():
    """The colors of the pieces of the wind, then the faintest ones."""
    colors = generator("generate-life").COLORS
    return {**{letter: colors[letter] for letter in "wdqsnemiIj"}, "E": colors["e"][:3] + (38,),
            "D": colors["d"][:3] + (36,), "J": colors["I"][:3] + (44,), "K": colors["j"][:3] + (22,)}


def noise(rng):
    """A number from 0 to 1."""
    return rng.between(0, 999) / 1000


def living(letter, time, born, dies, soft=0.07):
    """The letter of a pixel at a time between its birth and its end, fainter near both, None out of them."""
    if not born <= time < dies:
        return None
    return FADED[letter] if time < born + soft or time >= dies - soft else letter


def put(cells, x, y, letter):
    """Colors the pixel a place is in, unless there is nothing to show."""
    if letter:
        cells[math.floor(x + 0.5), math.floor(y + 0.5)] = letter


def shaded(cells, letter, shade):
    """Adds the shade under the pixels of a letter."""
    for (x, y), found in list(cells.items()):
        if found == letter:
            cells.setdefault((x, y + 1), shade)
    return cells


def wind_paw(turn, time):
    """A cat's paw, small ripples across the wind: each one opens then closes, the ones ahead later."""
    cells, angle = {}, math.pi * turn / 8
    ahead, up = math.cos(angle), -math.sin(angle)
    for rank, most in enumerate((3.5, 5.0, 5.0, 3.5)):
        age = (time - 0.1 * rank) / 0.7
        if not 0 < age < 1:
            continue
        half, far = most * math.sin(math.pi * age) ** 0.7, 4.0 * (rank - 1.5)
        for index in range(-round(2 * half), round(2 * half) + 1):
            side = index / 2
            place = far - 0.06 * side * side
            put(cells, place * ahead - side * up, place * up + side * ahead,
                "s" if abs(side) < 0.5 * half and 0.2 < age < 0.8 else "e")
    return shaded(cells, "s", "d")


def wind_line(cells, rng, angle, line, time, letters, gaps=()):
    """A line along the wind, that winds a little: it opens from its middle, then breaks into pieces. With gaps, half pixels
    along it, it is made of dashes and its ends are the faintest."""
    half, away, shift, swing, bend, wave = line
    ahead, up = math.cos(angle), -math.sin(angle)
    ends = [noise(rng) for _ in range(64)]
    if gaps:
        # a pixel of its middle is the last to go
        ends[(min((index for index in range(-9, 10) if index not in gaps), key=abs) + 64) // 3 % 64] = 1.0
    for index in range(-round(2 * half), round(2 * half) + 1):
        place = index / 2
        if index in gaps:
            continue
        bright = abs(place) < 0.6 * half and not shift
        letter = living(letters[0] if bright else FADED[letters[1]] if gaps and abs(place) > 0.8 * half else letters[1], time, 0.3 * abs(place) / half - 0.05,
                        0.6 + 0.42 * ends[(index + 64) // 3 % 64])
        off = away + swing * math.sin(bend + wave * (place + shift))
        put(cells, (place + shift) * ahead - off * up, (place + shift) * up + off * ahead, letter)


def wind_streak(size, turn, time):
    """A streak: glints along the wind, nearly straight, in two or three dashes, and a shorter line beside them; or a cat's
    paw without a length. A size is a length and which of its drawings it is."""
    length, which = size
    if not length:
        return wind_paw(turn, time)
    cells, rng, angle = {}, Rng(700 + 8 * length + turn + 4000 * which), math.pi * turn / 8
    bend, wave = math.tau * noise(rng), 0.08 + 0.04 * noise(rng)
    side, back = rng.pick((-1, 1)) * (3.0 + noise(rng)), 0.36 * noise(rng) - 0.18
    for half, away, shift in ((0.5, 0.0, 0.0), (0.12 + 0.1 * noise(rng), side, back)):
        # one gap or two, off the middle, a few pixels long
        gaps = {2 * near_ + step for near_ in {round(length * half * part) for part in (
            0.2 + 0.4 * noise(rng), *((-0.25 - 0.35 * noise(rng),) if which != 1 else ()))}
                for step in range(rng.between(4, 7))} if half == 0.5 else {length * 9}
        wind_line(cells, rng, angle, (half * length, away, shift * length, 0.6, bend, wave), time, "se", gaps)
    return shaded(cells, "s", "d")


def wind_wisp(length, turn, time):
    """Dry sand that runs along the wind: a few thin threads side by side, with a shade under them."""
    cells, rng, angle = {}, Rng(5000 + 8 * length + turn), math.pi * turn / 8
    for part, away, shift in ((1.0, 0.0, 0.0), (0.55, 2.6, -0.2), (0.45, -2.8, 0.24)):
        bend, wave = math.tau * noise(rng), 0.16 + 0.08 * noise(rng)
        wind_line(cells, rng, angle, (length * part / 2, away, shift * length, 1.3, bend, wave), time, "iI")
    return shaded(cells, "i", "j")


def along(points, time):
    """The numbers at a time from 0 to 1, between those of a few moments."""
    place = time * (len(points) - 1)
    first = min(int(place), len(points) - 2)
    return [one + (other - one) * (place - first) for one, other in zip(points[first], points[first + 1])]


def wind_cap(direction, kind, time):
    """A white cap: a crest that comes, tumbles the way the wind goes and spreads, long and low, bright in front and ragged
    behind, the foam it leaves behind it in threads, that go last."""
    life, (ahead, up) = generator("generate-life"), DIRECTIONS[direction]
    rng, aside = Rng(1000 + 4 * kind + 16 * round(4 * ahead) + 256 * round(4 * up + 4)), (-0.2, 0.24)[kind]
    drawing = life.Drawing((ahead - aside * up, up + aside * ahead))
    wide, thick, tail = along(((4.0, 1.0, 1.0), (9.0, 2.6, 3.0), (11.0, 3.0, 4.6), (11.8, 2.4, 7.0), (12.2, 0.9, 8.4),
                               (12.0, 0.0, 9.0)), time)
    rough, deep = ([noise(rng) for _ in range(13)] for _ in range(2))
    line = [wide * (index / 6 - 1.0) for index in range(13)]
    round_ = [math.sqrt(max(0.0, 1.0 - (x / wide) ** 2)) for x in line]
    front = [1.6 * part + 2.6 * away - 1.4 for part, away in zip(round_, rough)]
    if thick > 0.5:
        back = [y - 0.5 - thick * part * (0.25 + 1.05 * far) for y, part, far in zip(front, round_, deep)]
        crest = list(zip(line, front))
        drawing.fill(drawing.shape([(x, y + 1.2) for x, y in crest] + crest[::-1]), "d")
        drawing.fill(drawing.shape(crest + list(zip(line, back))[::-1]), "m")
        # the edge that falls, whole at first, then only its middle
        edge = [(x, y) for x, y in crest if abs(x) < (0.9 if time < 0.5 else 0.6) * wide]
        drawing.fill(drawing.shape(edge + [(x, y - 1.3) for x, y in edge[::-1]]), "w")
    for index in range(14):
        rank, start, lean, reach, last = rng.between(0, 12), *(noise(rng) for _ in range(4))
        x, y = line[rank] * 0.9, front[rank] - thick - 0.5 * start * tail
        letter = living("qs"[index % 2], time, 0.18 + 0.3 * start, 0.74 + 0.5 * last, 0.12)
        end = x + 2 * lean - 1.0, y - (0.2 + 0.3 * reach) * tail
        for place in sorted(drawing.line([(x, y), end], 0.55)) if letter else ():
            if (place[0] * 7 + place[1] * 13) % 5:
                drawing.cells.setdefault(place, letter)
    return drawing.cells


def wind_spray(length, lean, time):
    """The top of a wave torn off by a wind from the land: threads of drops that rise, then are loose from the wave and
    thin out."""
    cells, angle = {}, math.radians(22.5 * (lean - 2))
    start, end = along(((0.0, 0.25), (0.0, 0.6), (0.0, 0.9), (0.2, 1.0), (0.42, 1.06), (0.65, 1.1)), time)
    for thread in range(11):
        rng = Rng(3000 + 64 * length + 8 * lean + 1000 * thread)
        base, most = 1.7 * (thread - 5), length * (1.0 - 0.08 * abs(thread - 5)) * (0.55 + 0.45 * noise(rng))
        bend, gap = math.tau * noise(rng), rng.between(4, 7)
        for index in range(math.floor(start * most), math.floor(end * most) + 1):
            part = index / length
            if (index + thread * 3) % gap >= gap - 1 - (part > 0.35):
                continue
            letter = living("m" if part < 0.25 else "q" if part < 0.55 else "n", time, 0.0,
                            0.66 + 0.44 * ((index * 5 + thread * 3) % 11) / 10, 0.1 if time > 0.5 else 0.0)
            side = base * (1.0 + 0.25 * part) + 1.5 * math.sin(0.28 * index + bend) * part
            put(cells, side + index * math.sin(angle), 0.15 * abs(base) - index * math.cos(angle), letter)
    return cells


# Each sheet: the side of its cells, the start of the names of its pieces, their sizes or kinds, the ways and the drawing.
WIND_PIECES = {
    "wind-streaks": (40, "streak", ((0, 0), *((length, which) for which in range(3) for length in (20, 34))), range(8),
                     wind_streak),
    "wind-caps": (32, "cap", (0, 1), DIRECTIONS, lambda kind, way, time: wind_cap(way, kind, time)),
    "wind-spray": (80, "spray", (18, 34), range(5), wind_spray),
    "wind-sand": (48, "sand", (20, 36), range(8), wind_wisp),
}


@functools.cache
def wind_sheet(name):
    """A sheet of the wind and its definition: a way of the wind after the other, each with the sizes of the piece."""
    size, start, sizes, ways, drawing = WIND_PIECES[name]
    count, columns = WIND_FRAMES[name], WIND_FRAMES[name] * len(sizes)
    cells = [drawing(each, way, (frame + 0.5) / count) for way in ways for each in sizes for frame in range(count)]
    # a way is on two rows when it has too many cells for one
    lines = 2 if columns * size > 2048 else 1
    moves = {f"{start}-{rank + 1}_{way}": {"frames": list(range(row * columns + rank * count,
                                                                row * columns + (rank + 1) * count)),
                                           "frameDuration": 0.1, "loop": "once"}
             for row, way in enumerate(ways) for rank in range(len(sizes))}
    columns //= lines
    rows = [cells[first:first + columns] for first in range(0, len(cells), columns)]
    return (pasted(rows, size, columns, wind_colors(), name),
            sheet_file(WINDS[name], size, size // 2, columns, len(rows), moves))


# ------------------------------------------------------------------------------------------------------- outputs

def save(image, path):
    """Writes a PNG with fixed options and no metadata."""
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, format="PNG", optimize=False, compress_level=9)


def indexed(image):
    """The same picture with a palette, a byte a pixel in place of four, when it has 256 colors at most: a smaller file, that
    the game reads faster."""
    colors = image.getcolors(256)
    if not colors:
        return image
    ranks = {color: rank for rank, color in enumerate(sorted((color for _, color in colors), key=lambda color: color[3]))}
    data = image.tobytes()
    picture = Image.new("P", image.size)
    picture.putdata([ranks[tuple(data[place:place + 4])] for place in range(0, len(data), 4)])
    picture.putpalette([part for color in ranks for part in color[:3]])
    picture.info["transparency"] = bytes(color[3] for color in ranks)
    return picture


def provenance_of(name):
    """The path of the provenance file of an output."""
    return name.rpartition("/")[0] + "/provenance.json"


def helpers_of(name):
    """The other generators whose functions or outlines draw an output."""
    helpers = {"rider": ("ride",), "board": ("ride", "ui"), "wind": ("life",)}
    return [f"game/src/assets/generate-{helper}.py"
            for helper in helpers.get(re.split("[-.]", name.rpartition("/")[2])[0], ())]


def json_bytes(content):
    """A data file: two spaces, the members in their order, a line feed at the end."""
    return (json.dumps(content, indent=2) + "\n").encode("utf-8")


def outputs_of(size):
    """The outputs at a cell size: the data files, the limits, the waves and the edge of the water are
    for the grid of the game only."""
    return OUTPUTS if size == CELL else SIZED


def write(folder, size):
    """Writes every output under a folder."""
    images = {FONT: font(font_characters()), TILES: tiles(size), SURFER: surfer(False) if size == CELL else surfer_record()}
    if size == CELL:
        images[WAVES], images[SHORE], images[LIMITS], images[WADE] = waves(), shore(), limits(), wade()
        images[RIPPLE] = lifted()
        images |= {SURFER_SUIT: surfer_suit(), RIDER: rider(), RIDER_SUIT: rider(True)}
        images |= {path: board_sheet(name) for name, path in BOARDS.items()}
        winds = {path: wind_sheet(name) for name, path in WINDS.items()}
        images |= {path: picture for path, (picture, _) in winds.items()}
    data, provenance = {TILESET: tileset(), RULES: rules(), MOVES: surfer_sheet()}, {}
    if size == CELL:
        data |= {SURFER_SUIT_CELLS: layer_sheet(surfer_sheet(), SURFER_SUIT),
                 RIDER_SUIT_CELLS: layer_sheet(rider_moves(), RIDER_SUIT)}
        data |= {RIDER_MOVES: rider_moves(), BOARD_MOVES: board_moves(), WADE_MOVES: wade_moves(),
                 RIPPLE_MOVES: lifted_moves()}
        data |= {path.replace(".png", ".json"): moves for path, (_, moves) in winds.items()}
    for name in outputs_of(size):
        if name in images:
            save(images[name] if name == FONT else indexed(images[name].convert("RGBA")), folder / name)
        else:
            (folder / name).write_bytes(json_bytes(data[name]))
        tools = ["Python 3", *((f"Pillow {PIL.__version__}",) if name in images else ()), SCRIPT, *helpers_of(name)]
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
# The same at 32 pixels, longer for the animations.
SHORE_WALK = ("shallow-water",) * 5 + ("wet-sand",) + ("dry-sand",) * 5
WALK_ROWS = ("shallow-water",) * 4 + ("wet-sand",) + ("dry-sand",) * 2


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
    sprites, beach = surfer_record(), mock(materials(size), size, grounds, MOCK_COLUMNS, Rng(77))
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
    sprites, ground = surfer_record(), mock(materials(size), size, ENTRY_ROWS, ENTRY_COLUMNS, Rng(5))
    frames = []
    for index in range(len(POSES)):
        frame = ground.copy()
        frame.alpha_composite(cell(sprites, size, index), (size, 50 - 9 * index))
        frames.append(enlarged(frame, 128 // size).convert("RGB"))
    return frames + frames[::-1]


def surfer_cell(name, direction="up", frame=0):
    """A frame of an animation of the surfer."""
    return cell(surfer(), SURFER_CELL, surfer_frames(name, direction)[frame])


def played(name, direction="up", times=1):
    """The cells of an animation played some times, each with its duration in milliseconds."""
    seconds = TUMBLE_SECONDS if name == TUMBLE else ANIMATIONS[name][1]
    count = len(surfer_frames(name, direction))
    return [(surfer_cell(name, direction, frame), round(1000 * seconds)) for frame in range(count)] * times


def ground_of(material, width, height):
    """A ground of one material, of a size in pixels."""
    columns, rows = -(-width // CELL), -(-height // CELL)
    return mock(materials(CELL), CELL, (material,) * rows, columns, Rng(5)).crop((0, 0, width, height))


def preview_turn():
    """The surfer standing on the sand, then lying on the water, turning through the eight directions, enlarged by 8:
    the frames and their durations."""
    frames = []
    for name, material in (("stand", "dry-sand"), ("float", "shallow-water")):
        ground = ground_of(material, SURFER_CELL, SURFER_CELL)
        for direction in DIRECTIONS:
            frame = ground.copy()
            frame.alpha_composite(surfer_cell(name, direction))
            frames.append(enlarged(frame, 8).convert("RGB"))
    return frames, 220


def preview_cycle(name, material):
    """The eight directions of an animation in a ring, each at the side it goes to, enlarged by 6: the frames and their
    durations."""
    frames, ground = [], ground_of(material, 3 * SURFER_CELL, 3 * SURFER_CELL)
    cycles = {direction: played(name, direction) for direction in DIRECTIONS}
    for step in range(len(cycles["up"])):
        frame = ground.copy()
        for direction, (ahead, up) in DIRECTIONS.items():
            column, row = 1 + (ahead > 0) - (ahead < 0), 1 + (up < 0) - (up > 0)
            frame.alpha_composite(cycles[direction][step][0], (column * SURFER_CELL, row * SURFER_CELL))
        frames.append(enlarged(frame, 6).convert("RGB"))
    return frames, [duration for _, duration in cycles["up"]]


def preview_dive():
    """The surfer facing up, then up and right, under one foam front, rolled by the next one, then swimming away from
    it, enlarged by 6: the frames and their durations."""
    width, height, size = 128, 112, WAVE_SIZES - 1
    ground, top = ground_of("shallow-water", width, height), (WAVE_SIZES + size) * WAVE_ROWS
    front = waves().crop((0, top, width, top + WAVE_ROWS))
    # an animation in the two directions, the row of the front in its first frame, then how far it goes in a frame, and
    # if the front passes over the surfer
    acts = (("paddle", ("up", "up_right"), -30, 4, False), ("dive", ("up", "up_right"), 6, 22, True),
            ("paddle", ("up", "up_right"), 94, 6, False), ("paddle", ("up", "up_right"), -26, 7, False),
            (TUMBLE, ("up", "up_right"), 24, 7, False), (TUMBLE, ("up", "up_right"), 52, 7, False),
            (TUMBLE, ("up", "up_right"), 80, 7, False), ("bail", ("down", "down_right"), 108, 9, False),
            ("bail", ("down", "down_right"), 126, 9, False), ("bail", ("down", "down_right"), 140, 9, False))
    frames, durations = [], []
    for name, directions, row, step, over in acts:
        for index, (_, duration) in enumerate(played(name)):
            frame = ground.copy()
            shown = [(surfer_cell(name, direction, index), (8 + 64 * side, 32))
                     for side, direction in enumerate(directions)]
            place = row + step * index
            wave = [(front.crop((0, max(0, -place), width, WAVE_ROWS)), (0, max(0, place)))] \
                if -WAVE_ROWS < place < height else []
            for picture, corner in shown + wave if over and index == 1 else wave + shown:
                frame.alpha_composite(picture, corner)
            frames.append(enlarged(frame, 6).convert("RGB"))
            durations.append(duration)
    return frames, durations


def preview_shore():
    """The edge of the water over the end of the splash tiles and the wet sand, enlarged by 4: the frames and their
    duration."""
    sheet, strip, frames, rng = tiles(CELL), shore(), [], Rng(9)
    plain = {name: [number for number, shape in terrain_tiles(name) if shape == ALL] for name in ("splash", "wet-sand")}
    ground = Image.new("RGBA", (SHORE_WIDTH, 2 * CELL))
    for row, numbers in enumerate(plain.values()):
        for column in range(SHORE_WIDTH // CELL):
            ground.paste(sheet_tile(sheet, rng.pick(numbers)), (column * CELL, row * CELL))
    for tick in range(SHORE_TICKS):
        frame = ground.copy()
        frame.alpha_composite(strip.crop((0, tick * SHORE_ROWS, SHORE_WIDTH, (tick + 1) * SHORE_ROWS)),
                              (0, CELL - SHORE_LINE // 2))
        frames.append(enlarged(frame, 4).convert("RGB"))
    return frames, round(1000 * SHORE_SECONDS)


def preview_surfer():
    """The whole sheet of the surfer on a neutral gray, its animations and directions named, enlarged by 4."""
    characters, sheet = font_characters(), surfer()
    letters, margin, header = font(characters), 11 * FONT_WIDTH, FONT_HEIGHT + 4
    picture = Image.new("RGBA", (margin + sheet.width, header + sheet.height), (128, 128, 128, 255))
    picture.alpha_composite(sheet, (margin, header))
    for name in ANIMATIONS:
        draw_text(picture, letters, characters, name, (margin + surfer_frames(name, "right")[0] * SURFER_CELL + 4, 2))
    for row, name in enumerate((*DIRECTIONS, TUMBLE)):
        draw_text(picture, letters, characters, name, (4, header + row * SURFER_CELL + 18))
    return enlarged(picture, 4).convert("RGB")


def preview_entry():
    """The surfer up the view, from the sand to the water, then back, at the speeds of the game: the frames, enlarged by
    4, and their durations."""
    ground = mock(materials(CELL), CELL, WALK_ROWS, ENTRY_COLUMNS, Rng(5))
    # the cells, and the pixels of a frame up the view
    acts = ((played("stand"), 0), (played("walk", times=2), 12), (played("enter"), 7), (played("paddle"), 7),
            (played("float"), 0), (played("paddle", "down"), -4), (played("enter", "down")[::-1], -7),
            (played("walk", "down", 2), -12), (played("stand", "down"), 0))
    frames, durations, top = [], [], (len(WALK_ROWS) - 1) * CELL - 16
    for shown, step in acts:
        for picture, duration in shown:
            top -= step
            frame = ground.copy()
            frame.alpha_composite(picture, ((ENTRY_COLUMNS * CELL - SURFER_CELL) // 2, max(0, top)))
            frames.append(enlarged(frame, 4).convert("RGB"))
            durations.append(duration)
    return frames, durations


def preview_board():
    """The surfer up the sand, laying the board flat on the water, then a few strokes, facing up in one half, up and
    right in the other one, the view following it, enlarged by 8: the frames and their durations."""
    size, frames, durations, far = 64, [], [], 0.0
    ground = mock(materials(CELL), CELL, SHORE_WALK, 3 * ENTRY_COLUMNS, Rng(5))
    # the animations, and the pixels of a frame
    for name, times, step in (("stand", 1, 0), ("walk", 2, 12), ("enter", 1, 7), ("paddle", 1, 7), ("float", 1, 0)):
        for index in range(times * len(ANIMATIONS[name][0])):
            far += step
            frame = Image.new("RGBA", (2 * size + 2, size), SURFER_COLORS["k"] + (255,))
            for side, direction in enumerate(("up", "up_right")):
                ahead, up = DIRECTIONS[direction]
                # both are at the edge of the water at the first frame of the entry
                left, top = CELL + round(far * ahead), 5 * CELL - 8 - size // 2 + round((103 - far) * up)
                view = ground.crop((left, top, left + size, top + size))
                view.alpha_composite(surfer_cell(name, direction, index % len(ANIMATIONS[name][0])),
                                     ((size - SURFER_CELL) // 2,) * 2)
                frame.paste(view, (side * (size + 2), 0))
            frames.append(enlarged(frame, 8).convert("RGB"))
            durations.append(round(1000 * ANIMATIONS[name][1]))
    return frames, durations


def preview_sheet(size):
    """The plain materials enlarged to the same width at every size, on a gray, the poses of the record under those of
    16 pixels."""
    factor, gap = 128 // size, 16
    sheet, poses = enlarged(materials(size), factor), len(POSES) if size == 16 else 0
    picture = Image.new("RGBA", (max(sheet.width + gap, poses * (128 + gap)) + gap,
                                 sheet.height + (128 + gap if poses else 0) + 2 * gap), (128, 128, 128, 255))
    picture.alpha_composite(sheet, (gap, gap))
    for index in range(poses):
        picture.alpha_composite(enlarged(cell(surfer_record(), size, index), factor),
                                (gap + index * (128 + gap), sheet.height + 2 * gap))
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
    content, sheet, rng = json.loads(json_bytes(rules())), tiles(CELL), Rng(77)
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
        aside = (SURFER_CELL - CELL) // 2
        beach.alpha_composite(surfer_cell(name, frame=frame), (x * CELL // 2 - aside, y * CELL // 2 - aside))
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
    save_moving(preview_board(), folder / "surfer-entry.gif")
    save(preview_surfer(), folder / "surfer-sheet.png")
    save_moving(preview_turn(), folder / "surfer-turn.gif")
    save_moving(preview_cycle("walk", "dry-sand"), folder / "surfer-walk-8.gif")
    save_moving(preview_cycle("paddle", "shallow-water"), folder / "surfer-paddle-8.gif")
    save_moving(preview_dive(), folder / "surfer-dive.gif")
    save_moving(preview_shore(), folder / "shore.gif")
    save(preview_transitions(), folder / "transitions-32.png")
    save(preview_font(), folder / "font.png")


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the images and the tile data of the game.")
    parser.add_argument("--cell", type=int, choices=CELLS, default=CELL,
                        help=f"pixels of a tile, {CELL} in the resources")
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
