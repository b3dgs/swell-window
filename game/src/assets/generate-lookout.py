#!/usr/bin/env python3
"""Generates the pictures of the lookout of Swell Window: the spot seen from the beach, far over the sea.

Usage (from the repository root, Python 3 with Pillow):
    python3 -I game/src/assets/generate-lookout.py                     write the game resources
    python3 -I game/src/assets/generate-lookout.py --check             check them: same bytes twice, and as committed
    python3 -I game/src/assets/generate-lookout.py --preview <folder>  write review pictures only
    python3 -I game/src/assets/generate-lookout.py --output <folder>   write them under another root

Everything is drawn here from fixed seeds: no third-party material, no generative model, so the images share the
license of the repository. The random numbers, the palettes and the writing of files are those of generate-assets.py. The
place of the eye is the one of LookoutTuning.java: the row of a picture of the water tells how far the water of that row
is, so the ripples, the net of the foam and the grains of the sand get smaller and closer with the distance. The colors are
those of the view from above, so that the light of the hour does the same to both views.

Files, in game/src/main/resources/com/b3dgs/swellwindow/lookout/, and the provenance.json of the folder. ROWS is the
number of rows from the horizon to the bottom of the picture, 292; the sheets that join themselves alongshore say so.
    sky.png      640 by 204: the clear sky, 68 rows down to the horizon, the one of the rain, 68 rows, then the glow around a
                 low sun, 68 rows, its middle at the bottom of the middle column
    clouds.png   2 columns and 3 rows of 160 by 40, a cloud each, from a large one to a scrap, its foot on the last row
    ground.png   320 by 6 times ROWS, joining: deep water, shallow water, a bank with little water over it, thin water on
                 the sand, wet sand, dry sand
    water.png    4 columns of 320 by 3 times ROWS, joining: the ripples, clear between them, 4 frames, for a smooth sea, a
                 breeze and a strong wind
    glitter.png  4 columns of 320 by ROWS: the sun on the water, 4 frames, the sun over the middle column
    waves.png    7 columns of 128 by 24 strips of 28, joining: the waves of 1 to 24 pixels, a strip each, their foot on row
                 24 of the strip: a swell, a wave that rises, a wave about to break, then 4 frames of its foam
    foam.png     320 by 5 times ROWS, joining: the net of foam a wave leaves, from a new one to an old one
    edge.png     128 by 64, joining: the foam that runs up the sand, 4 ages of 12 rows, then the edge of the water, 4 frames
                 of 4 rows
    things.png   cells of 40 by 32 with its definition (lionengine.sheet), the pivot at the foot of each thing: the surfers,
                 the birds, the dolphin, the people of the beach, what stands on it and the sun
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
SCRIPT = "game/src/assets/generate-lookout.py"
TUNING = ROOT / "game/src/main/java/com/b3dgs/swellwindow/lookout/LookoutTuning.java"
FOLDER = "lookout/"


def load(name):
    """Another generator, loaded as a module."""
    spec = importlib.util.spec_from_file_location(name.replace("-", "_"), ROOT / f"game/src/assets/{name}.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


ASSETS = load("generate-assets")
Rng = ASSETS.Rng


def number(constant):
    """A number of LookoutTuning.java."""
    found = re.search(rf"\b(?:int|double) {constant} = ([0-9.]+);", TUNING.read_text(encoding="utf-8"))
    if not found:
        sys.exit(f"{constant} not found in {TUNING}")
    return float(found.group(1))


WIDTH, HEIGHT, HORIZON = (int(number(name)) for name in ("WIDTH", "HEIGHT", "HORIZON"))
FOCAL, EYE_HEIGHT, EYE_BACK = number("FOCAL"), number("EYE_HEIGHT"), number("EYE_BACK")
ROWS, REPEAT = HEIGHT - HORIZON, 320

# -------------------------------------------------------------------------------------------------------- colors

CLEAR = (0, 0, 0, 0)
DEEP, WATER, FOAM, SPLASH, WET, DRY, DUNE = (ASSETS.PALETTES[name] for name in (
    "deep-water", "shallow-water", "foam", "splash", "wet-sand", "dry-sand", "dune"))
SURFER = ASSETS.SURFER_COLORS
# The high sky and the band under it, those of the ride seen from the front.
SKY_HIGH, SKY_LOW = (168, 211, 223), (206, 232, 233)
COLORS = {letter: (*color, 255) for letter, color in ({
    # the water, from the darkest to the brightest, then the foam
    "D": DEEP[2], "b": DEEP[1], "q": DEEP[0], "B": DEEP[3], "i": DEEP[4], "o": (46, 132, 126), "t": WATER[1], "z": WATER[0],
    "T": WATER[2], "u": WATER[3], "f": FOAM[0], "e": FOAM[1], "F": FOAM[2],
    # the bodies and the boards
    "k": SURFER["k"], "n": SURFER["n"], "N": SURFER["N"], "s": SURFER["s"], "S": SURFER["S"], "h": SURFER["h"],
    "c": SURFER["c"], "C": SURFER["C"], "w": SURFER["w"], "W": SURFER["W"], "y": SURFER["y"],
    # the birds, the wood, the stone, the leaves and the paints
    "g": (170, 186, 202), "G": (128, 146, 168), "d": (88, 104, 130), "Y": (246, 160, 44),
    "K": (178, 174, 168), "Q": (142, 138, 138), "Z": (108, 104, 110), "p": (74, 140, 192), "P": (46, 98, 152),
    "r": (220, 78, 66), "R": (166, 48, 56), "m": (78, 178, 162), "M": (46, 132, 126), "L": (128, 162, 82),
    "l": (84, 126, 72), "O": (150, 102, 48), "v": (104, 68, 40), "a": (238, 116, 158),
}).items()} | {
    # a shadow on the sand, the darker water under what floats
    "x": SURFER["k"] + (84,), "X": DEEP[2] + (110,), " ": CLEAR, ".": CLEAR,
}


def number_of(row):
    """The distance of the water of a row from the eye, in meters."""
    return EYE_HEIGHT * FOCAL / (row + 0.5)


def scale_of(row):
    """The pixels a meter takes on a row under the horizon."""
    return FOCAL / number_of(row)


class Plate:
    """A picture: a color a pixel."""

    def __init__(self, width, height, color=CLEAR):
        self.width, self.height = width, height
        self.rows = [[color] * width for _ in range(height)]

    def put(self, x, y, color, around=False):
        """Colors a pixel, nothing outside, or round to the other side."""
        if around:
            x %= self.width
        if 0 <= x < self.width and 0 <= y < self.height:
            self.rows[y][x] = color

    def paste(self, other, left, top):
        """Lays another picture, its clear pixels too."""
        for y, row in enumerate(other.rows):
            self.rows[top + y][left:left + other.width] = row

    def image(self):
        """The picture as an image."""
        image = Image.new("RGBA", (self.width, self.height))
        image.putdata([color for row in self.rows for color in row])
        return image


def wavy(seed, length, step):
    """Smooth numbers from 0 to 1 along a length, the end joining the start."""
    rng, count = Rng(seed), length // step
    knots = [rng.between(0, 1000) / 1000 for _ in range(count)]
    return [knots[x // step] + (knots[(x // step + 1) % count] - knots[x // step]) * ASSETS.smooth(x % step / step)
            for x in range(length)]


# ----------------------------------------------------------------------------------------------------------- sky

# The bands of the sky, from the top: their color and their first row, as parts of the height of the sky.
CLEAR_BANDS = (((150, 199, 217), 0.0), (SKY_HIGH, 0.2), (FOAM[2], 0.46), (SKY_LOW, 0.68), (FOAM[1], 0.86))
RAIN_BANDS = (((122, 142, 156), 0.0), ((138, 158, 170), 0.18), ((154, 173, 183), 0.42), ((170, 188, 196), 0.66),
              ((190, 205, 210), 0.86))


def sky(bands, seed, torn_more):
    """The sky down to the horizon: bands that lighten, their edges torn as thin clouds."""
    plate = Plate(WIDTH, HORIZON, (*bands[0][0], 255))
    for rank, (color, start) in enumerate(bands[1:]):
        edge, torn, apart = (wavy(seed + 7 * rank + part, WIDTH, step) for part, step in ((0, 64), (1, 16), (2, 32)))
        under, before = (*color, 255), (*bands[rank][0], 255)
        for x in range(WIDTH):
            limit = round(start * HORIZON) + round((3 + torn_more) * (edge[x] - 0.5))
            for y in range(limit, HORIZON):
                plate.rows[y][x] = under
            away = 2 + round(2 * apart[x])
            if torn[x] > 0.66:
                plate.put(x, limit - away, under)
            if torn[x] < 0.3:
                plate.put(x, limit + away - 1, before)
            if torn_more and torn[(x + 40) % WIDTH] > 0.6:
                plate.put(x, limit + away + 2, before)
                plate.put(x, limit + away + 3, before)
    return plate


# The order of the pixels of a square of 4 by 4 that opens little by little, from 0 to 15.
GRAIN = (0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)


def grain(x, y):
    """When a pixel of a soft edge opens, from 0 to 1."""
    return (GRAIN[y % 4 * 4 + x % 4] + 0.5) / 16


# The rings of the light around the sun, from the widest: the color, the opacity and the radius.
RINGS = ((SURFER["w"], 34, 60), (SURFER["w"], 58, 44), (SURFER["y"], 74, 30), (SURFER["y"], 120, 18))


def glow():
    """The light around a sun near the horizon: rings, wider than high, their edges in steps as the bands of the sky."""
    plate = Plate(WIDTH, HORIZON)
    for y in range(HORIZON):
        for x in range(WIDTH):
            away = math.hypot((x - WIDTH / 2 + 0.5) / 2.4, (HORIZON - y // 2 * 2 - 1) * 1.1)
            for color, opacity, radius in RINGS:
                if away < radius:
                    plate.rows[y][x] = (*color, opacity)
    return plate


# The clouds: the length, the height and the seed of the heaps of each one.
CLOUD_WIDTH, CLOUD_HEIGHT = 160, 40
CLOUDS = ((132, 30, 5), (96, 24, 12), (72, 16, 21), (54, 11, 34), (40, 7, 45), (26, 4, 56))


def cloud(length, tall, seed):
    """A flat cloud: heaps of several sizes, the light on their top, their foot in the shade."""
    plate, rng = Plate(CLOUD_WIDTH, CLOUD_HEIGHT), Rng(4000 + seed)
    left, white, shade = (CLOUD_WIDTH - length) // 2, (*FOAM[0], 255), (*FOAM[1], 255)
    foot, x = CLOUD_HEIGHT - 1, left
    while x < left + length:
        part = (x - left) / length
        high = tall * (1 - (2 * part - 1) ** 2) ** 0.8 * rng.between(62, 100) / 100 + 1
        wide = rng.between(3, 6) + tall // 5
        for column in range(x - wide, x + wide + 1):
            reach = high * math.sqrt(max(0.0, 1 - ((column - x) / (wide + 0.5)) ** 2))
            for y in range(foot - round(reach), foot):
                plate.put(column, y, white)
        x += rng.between(3, 4 + tall // 4)
    under = wavy(4100 + seed, CLOUD_WIDTH, 8)
    for x in range(CLOUD_WIDTH):
        whole = sum(plate.rows[y][x] == white for y in range(CLOUD_HEIGHT))
        for up in range(1, min(whole, round(1 + tall / 11 + tall / 8 * under[x] + (x - left) / length)) + 1):
            plate.rows[foot - up][x] = shade if up > 1 + tall // 14 else (*FOAM[2], 255)
    return plate


# -------------------------------------------------------------------------------------------------------- ground

# Each ground: its color, then its marks: a color, how many on a square of 10 meters by 10, their length in meters, and their
# thickness in meters.
GROUNDS = (
    (DEEP[0], ((DEEP[1], 0.12, 9.0, 1.2), (DEEP[3], 0.05, 7.0, 1.0))),
    (WATER[0], ((WATER[1], 0.3, 6.0, 1.0), (WATER[2], 0.16, 5.0, 0.8))),
    ((94, 196, 182), ((WATER[2], 0.4, 5.0, 1.0), (WATER[0], 0.3, 5.0, 0.8))),
    (SPLASH[0], ((SPLASH[2], 0.5, 5.0, 0.9), (SPLASH[1], 0.5, 4.0, 0.9))),
    (WET[0], ((WET[1], 0.9, 4.0, 0.8), (WET[2], 0.5, 3.6, 0.8), (WET[3], 0.12, 3.0, 0.5))),
    (DRY[0], ((DRY[2], 1.2, 2.6, 0.7), (DRY[1], 0.9, 2.6, 0.7), (DRY[3], 0.14, 1.2, 0.5))),
)


def marks(plate, seed, color, wanted, long, thick):
    """Lays marks on a water or on a sand seen from the eye, as many on a meter whatever the row: a dash far away, two rows
    of it near."""
    rng, owed = Rng(seed), 0.0
    for row in range(ROWS):
        scale = scale_of(row)
        # the depth a row covers, seen so flat
        deep = number_of(row) ** 2 / (EYE_HEIGHT * FOCAL)
        # far away the marks would only be a noise: fewer and fewer of them
        owed += wanted * deep * REPEAT / scale / 100 * min(1.0, (row / 120) ** 2.5)
        while owed >= 1:
            owed -= 1
            length = max(1, round(long * scale * rng.between(60, 140) / 100))
            x, high = rng.between(0, REPEAT - 1), max(1, round(thick * scale))
            for step in range(length):
                plate.put(x + step, row, (*color, 255), True)
                if high > 1 and length // 4 <= step < length * 3 // 4:
                    plate.put(x + step, row + 1, (*color, 255), True)


def ground():
    """The grounds, one under the other."""
    sheet = Plate(REPEAT, ROWS * len(GROUNDS))
    for rank, (color, kinds) in enumerate(GROUNDS):
        plate = Plate(REPEAT, ROWS, (*color, 255))
        for kind, (mark, wanted, long, thick) in enumerate(kinds):
            marks(plate, 5000 + 10 * rank + kind, mark, wanted, long, thick)
        if rank == 0:
            offing(plate)
        sheet.paste(plate, 0, rank * ROWS)
    return sheet


def offing(plate):
    """The deep water near the horizon: paler by thin lines, as the air between makes it."""
    edges = [wavy(5100 + part, REPEAT, 32) for part in range(3)]
    for y in range(26):
        for x in range(REPEAT):
            for (color, reach), edge in zip(((DEEP[3], 14), (DEEP[4], 4)), edges):
                if y < reach * (0.6 + 0.8 * edge[(x + 60 * (y // 2)) % REPEAT]) - (y % 2) * reach / 3:
                    plate.rows[y][x] = (*color, 255)


# -------------------------------------------------------------------------------------------------------- water

FRAMES = 4
# The ripples of each wind: how many on a square of 10 meters by 10 of each color, their length and their thickness.
WINDS = (
    ((DEEP[4] + (120,), 0.035, 9.0, 0.7), (FOAM[2] + (90,), 0.02, 7.0, 0.6)),
    ((DEEP[2] + (110,), 0.16, 5.0, 1.0), (FOAM[2] + (120,), 0.1, 4.0, 0.7)),
    ((DEEP[2] + (140,), 0.34, 4.2, 1.2), (FOAM[2] + (150,), 0.22, 3.2, 0.8)),
)


def ripples(wind, frame):
    """The ripples of a wind, that open and close as they go down a little."""
    plate, rng = Plate(REPEAT, ROWS), Rng(6000 + wind)
    for color, wanted, long, thick in WINDS[wind]:
        owed = 0.0
        for row in range(6, ROWS):
            scale, deep = scale_of(row), number_of(row) ** 2 / (EYE_HEIGHT * FOCAL)
            owed += wanted * deep * REPEAT / scale / 100 * min(1.0, (row / 130) ** 2.2)
            while owed >= 1:
                owed -= 1
                x, length = rng.between(0, REPEAT - 1), max(1.0, long * scale * rng.between(60, 140) / 100)
                open_part = 0.55 + 0.45 * math.sin(math.tau * (frame / FRAMES + rng.between(0, 7) / 8))
                shown, high = round(length * open_part), max(1, round(thick * scale))
                first = x + round((length - shown) / 2)
                for step in range(shown):
                    plate.put(first + step, row, color, True)
                    if high > 1 and shown // 4 <= step < shown * 3 // 4:
                        plate.put(first + step, row + 1, color, True)
    return plate


def glitter(frame):
    """The sun on the water: dashes, close to each other under the sun, that light and go out."""
    plate, rng = Plate(REPEAT, ROWS), Rng(6100)
    for row in range(ROWS):
        scale = scale_of(row)
        half = 11 + 0.36 * row
        for _ in range(4 + row // 15):
            away = (rng.between(0, 1000) + rng.between(0, 1000) + rng.between(0, 1000)) / 1500 - 1
            length = max(1, round((3.0 + 7.0 * (1 - abs(away))) * scale * rng.between(50, 130) / 100))
            phase = rng.between(0, FRAMES - 1)
            lit = (frame + phase) % FRAMES
            if row % 2 and row < 60 or lit == 3:
                continue
            shown = length if lit == 1 else max(1, length * 2 // 3)
            middle = REPEAT / 2 + away * half
            for step in range(shown):
                plate.put(round(middle - shown / 2) + step, row, (*FOAM[0], 255) if lit == 1 else (*SURFER["w"], 255))
    return plate


# -------------------------------------------------------------------------------------------------------- waves

WAVE_WIDTH, WAVE_ROWS, WAVE_FOOT, TALLEST = 128, 28, 24, 24
STAGES, FOAM_FRAMES = 3, 4
# The light on the white water, from the left and above, toward the eye, as in the ride seen from the front.
LIGHT = (-0.42, -0.70, 0.58)


def face(stage, high):
    """The face of a wave, from its foot to its crest, seen from the shore: a dark band far out, a wall of green water with
    the light through its top once it is about to break."""
    plate = Plate(WAVE_WIDTH, WAVE_ROWS)
    seed = 7000 + 100 * stage + high
    fine, wide, foot = wavy(seed, WAVE_WIDTH, 4), wavy(seed + 40, WAVE_WIDTH, 16), wavy(seed + 80, WAVE_WIDTH, 8)
    # the tones from the crest down: the color, and the part of the height where it ends
    tones = ((("B", 0.24), ("q", 0.34), ("b", 0.8), ("D", 1.1)),
             (("T", 0.16), ("z", 0.34), ("t", 0.6), ("o", 1.1)),
             (("u", 0.16), ("T", 0.36), ("z", 0.58), ("t", 0.78), ("o", 1.1)))[stage]
    # the lowest waves have a row for the light and a row for the shade, or the shade alone
    if stage == 0 and high < 4:
        tones = (("b", 1.1),) if high == 1 else (("B", 0.4), ("b", 0.7), ("D", 1.1))
    for x in range(WAVE_WIDTH):
        for up in range(high):
            part = (high - 1 - up + 0.4) / high
            if high > 3:
                part += (0.16 * (fine[x] - 0.5) + 0.2 * (wide[(x + 2 * up) % WAVE_WIDTH] - 0.5)) * min(1.0, 3 * part)
            letter = next(tone for tone, end in tones if part < end or tone == tones[-1][0])
            plate.rows[WAVE_FOOT - 1 - up][x] = COLORS[letter]
        crest = WAVE_FOOT - high
        if stage == 0:
            # a swell far out has no hard edge
            if high < 3 and fine[x] < 0.2:
                plate.rows[crest][x] = COLORS["q"]
        elif stage == 2 and high > 2 and fine[x] > 0.55:
            # the lip starts to feather
            plate.rows[crest][x] = COLORS["f"]
            if fine[x] > 0.8 and high > 5:
                plate.put(x, crest - 1, COLORS["e"])
        # the trough before the wave takes its shade
        if high > 2 and foot[x] > 0.3:
            plate.rows[WAVE_FOOT][x] = COLORS["b" if stage == 0 else "t"]
        if high > 6 and foot[(x + 5) % WAVE_WIDTH] > 0.62:
            plate.rows[WAVE_FOOT + 1][x] = COLORS["b" if stage == 0 else "t"]
    return plate


def relief(lumps, width, height):
    """The lump in front at each pixel, joining alongshore: how far to the front it is there, and the way it faces."""
    depth = {}
    for x, y, radius, front in lumps:
        reach = math.ceil(radius)
        for down in range(-reach, reach + 1):
            for right in range(-reach, reach + 1):
                left = radius * radius - right * right - down * down
                row, column = math.floor(y + down), math.floor(x + right) % width
                if left <= 0 or not 0 <= row < height:
                    continue
                out = math.sqrt(left)
                if (column, row) not in depth or depth[column, row][0] < front + out:
                    depth[column, row] = front + out, right / radius, down / radius, out / radius
    return depth


def broken(high, frame):
    """The white water of a wave: heaps that roll, torn at the top, lit from the left and above, in the shade at the foot."""
    plate, rng = Plate(WAVE_WIDTH, WAVE_ROWS), Rng(7500 + high)
    turn = math.tau * frame / FOAM_FRAMES
    if high < 4:
        top = wavy(7600 + high + 10 * frame, WAVE_WIDTH, 4)
        for x in range(WAVE_WIDTH):
            shown = high if top[x] > 0.3 else high - 1
            for up in range(shown):
                plate.rows[WAVE_FOOT - 1 - up][x] = COLORS["F" if up == 0 and high > 1 and top[-x] > 0.4 else "f"]
            if top[-x] > 0.72:
                plate.rows[WAVE_FOOT][x] = COLORS["e"]
        return plate
    lumps, size = [], 1.5 + high * 0.2
    for _ in range(round(WAVE_WIDTH / size * 2.6)):
        x, part = rng.between(0, WAVE_WIDTH * 10) / 10, rng.between(0, 100) / 100
        radius, phase = size * rng.between(70, 130) / 100, rng.between(0, 100) / 100 * math.tau
        up = part ** 0.8 * (high - radius) * rng.between(75, 104) / 100
        y = WAVE_FOOT - radius * 0.7 - up
        if y < radius + 1:
            # the highest waves fill their strip: the heaps at the top end at different rows of it
            y = radius + rng.between(10, 70) / 10
        lumps.append((x + 0.8 * math.sin(turn + phase), y + 0.7 * math.cos(turn + phase), radius,
                      (1 - part) * high * 0.8))
    for (x, y), (_, right, down, out) in relief(lumps, WAVE_WIDTH, WAVE_FOOT + 1).items():
        light = right * LIGHT[0] + down * LIGHT[1] + out * LIGHT[2]
        plate.rows[y][x] = COLORS["f" if light > 0.2 else "e" if light > -0.12 else "F"]
    under = wavy(7700 + high + 30 * frame, WAVE_WIDTH, 4)
    for x in range(WAVE_WIDTH):
        # what it throws before it, and a fleck over it
        if under[x] > 0.45:
            plate.rows[WAVE_FOOT][x] = COLORS["f" if under[x] > 0.66 else "F"]
        if under[x] > 0.74:
            plate.rows[WAVE_FOOT + 1][x] = COLORS["e"]
        if under[-x] > 0.9 and high > 6:
            plate.put(x, WAVE_FOOT - high - 1 - round(3 * under[(x + 9) % WAVE_WIDTH]), COLORS["f"])
    return plate


def waves():
    """The strips of the waves, by height, for each stage then for each frame of the foam."""
    sheet = Plate(WAVE_WIDTH * (STAGES + FOAM_FRAMES), WAVE_ROWS * TALLEST)
    for high in range(1, TALLEST + 1):
        strips = [face(stage, high) for stage in range(STAGES)] + [broken(high, frame) for frame in range(FOAM_FRAMES)]
        for rank, strip in enumerate(strips):
            sheet.paste(strip, rank * WAVE_WIDTH, (high - 1) * WAVE_ROWS)
    return sheet


# --------------------------------------------------------------------------------------------------------- foam

AGES = 5
# The size of a hole of the net, in meters, and the part of the net that is foam at each age.
HOLE, NET = 6.5, (0.62, 0.36, 0.23, 0.15, 0.09)


@functools.cache
def net():
    """How far each pixel is from the closest thread of the net, as a part of a hole: cells between points laid a little off
    a grid, in bands of rows whose holes have about the size their distance gives."""
    rows, top = [None] * ROWS, 0
    while top < ROWS:
        wide = max(3.0, HOLE * scale_of(top + 4))
        count = max(8, round(REPEAT / wide))
        wide = REPEAT / count
        # a hole is seen flat: its depth takes fewer rows than its width takes columns
        flat = max(1.6, HOLE * (top + 4.5) ** 2 / (EYE_HEIGHT * FOCAL) * 1.5)
        lines = max(2, round(max(8.0, min(24.0, flat * 4)) / flat))
        rng = Rng(8000 + top)
        points = [[(column + rng.between(12, 88) / 100, line + rng.between(12, 88) / 100) for column in range(count)]
                  for line in range(-1, lines + 1)]
        tall = round(lines * flat)
        for y in range(top, min(ROWS, top + tall)):
            line = (y - top + 0.5) / flat
            row = []
            for x in range(REPEAT):
                place = (x + 0.5) / wide
                near = sorted(math.hypot((place - (points[index + 1][column % count][0] + column - column % count)),
                                         line - points[index + 1][column % count][1])
                              for index in range(max(-1, int(line) - 1), min(lines, int(line) + 1) + 1)
                              for column in range(int(place) - 1, int(place) + 2))
                row.append(near[1] - near[0])
            rows[y] = row
        top += tall
    return rows


def foam():
    """The net of foam of each age: its holes open, its threads get thinner, then break."""
    sheet = Plate(REPEAT, ROWS * AGES)
    for age, part in enumerate(NET):
        patches = wavy(8100 + age, REPEAT, 20)
        for y, row in enumerate(net()):
            for x, away in enumerate(row):
                reach = part * (0.7 + 0.6 * patches[(x + 53 * (y // 5)) % REPEAT])
                if away < reach and not (age > 2 and grain(x + y // 3, y) > 1.25 - 0.17 * age):
                    sheet.rows[age * ROWS + y][x] = COLORS["f" if away < 0.7 * reach and age < 4 else "e"]
    return sheet


# --------------------------------------------------------------------------------------------------------- edge

SWASH_ROWS, EDGE_ROWS = 12, 4


def edge():
    """The foam that runs up the sand, from the one that comes to the one that slips back, then the edge of the water."""
    sheet = Plate(WAVE_WIDTH, SWASH_ROWS * 4 + EDGE_ROWS * FRAMES)
    for age in range(4):
        line, hole = wavy(9000 + age, WAVE_WIDTH, 16), wavy(9010 + age, WAVE_WIDTH, 4)
        for x in range(WAVE_WIDTH):
            foot = SWASH_ROWS - 2 - round(2 * line[x])
            thick = (4, 3, 2, 1)[age]
            for y in range(foot):
                if y > foot - 1 - thick:
                    lit = age < 3 or hole[x] > 0.4
                    sheet.rows[age * SWASH_ROWS + y][x] = COLORS["f" if lit else "e"] if lit or y % 2 else CLEAR
                elif hole[(x + 7 * y) % WAVE_WIDTH] > (0.5, 0.62, 0.74, 0.86)[age]:
                    sheet.rows[age * SWASH_ROWS + y][x] = COLORS["e"]
    top = SWASH_ROWS * 4
    for frame in range(FRAMES):
        line = wavy(9100, WAVE_WIDTH, 16)
        gap = wavy(9110, WAVE_WIDTH, 8)
        for x in range(WAVE_WIDTH):
            foot = 1 + round(1.2 * line[x] + 0.8 * math.sin(math.tau * (frame / FRAMES + x / WAVE_WIDTH * 3)) * 0.5)
            if gap[x] > 0.22:
                sheet.rows[top + frame * EDGE_ROWS + max(0, min(EDGE_ROWS - 1, foot))][x] = COLORS["f"]
            if gap[x] > 0.62 and foot > 0:
                sheet.rows[top + frame * EDGE_ROWS + min(EDGE_ROWS - 1, foot) - 1][x] = COLORS["e"]
    return sheet


# ------------------------------------------------------------------------------------------------------- things

CELL_WIDTH, CELL_HEIGHT = 40, 32
# The row of the foot of a thing in its cell: two rows are left under it for its shade.
FOOT = 29
# The things: the frames of each, drawn a letter of COLORS a pixel, the last row at the foot; a row that starts with "_" is
# under the foot. The surfers go to the right: the ones to the left are the same mirrored. The sizes go from 1, far out, to 4,
# on the sand.
SIT = {
    1: (".h.", ".n.", "wnw", "_XXX"),
    2: ("..h..", "..s..", ".nnn.", "wnnnw", "_.XXX."),
    3: ("..hh...", "..ss...", ".nnnn..", ".nnnns.", "wwnnwww", "_.XXXXX."),
}
PADDLE = {
    1: (("...h", "nnnn", "wwww", "_XXXX"), ("...h", "nnns", "wwww", "_XXXX")),
    2: ((".....h.", ".nnnns.", "wwwwwww", "_.XXXXX."), (".....h.", ".nnnn..", "wwwwwsw", "_.XXXXX.")),
    3: ((".......hh.", ".snnnnnss.", "wwwwwwwwsw", "_.XXXXXXXX."), (".......hh.", ".snnnnns..", "wwwwwwwwww", "_.XXXXXXXXf")),
}
RIDE = {
    1: (("..h.", ".nn.", "..n.", "wwww"), ("....", "..h.", ".nn.", "wwww")),
    2: (("...h..", "..nn.s", ".snn..", "..nn..", ".n..n.", "wwwwww"),
        ("......", "...h..", "s.nn.s", "..nn..", ".nn.n.", "wwwwww")),
    3: (("....hh...", "....ss...", "...nnn..s", "..nnnnns.", ".s.nnn...", "...nnnn..", "..nn..n..", "..n...nn.", "wwwwwwwww"),
        (".........", "....hh...", "....ss..s", "s..nnnns.", ".nnnnn...", "...nnnn..", "..nnn.nn.", "..n....n.", "wwwwwwwww")),
}
FALL = {
    1: ((".s.", "fhf"), ("...", "fhf")),
    2: (("..s..", ".hs..", "fssff"), (".....", ".h...", "fsfff")),
    3: (("...s..", ".hh.s.", ".ssn..", "ffnfff"), ("......", ".hh...", "sssn..", "ffffff")),
}
WALK = (
    ("....hhh....", "....sss....", "....ss.....", "...nnnn....", "..nnnnnn...", "..nwwwwwwww", "wwwwwwwwwww", "wwwsnn.....",
     "...nnnn....", "...nn.nn...", "..nn...nn..", "..ss...ss..", "_.xxxxxxxx.."),
    ("....hhh....", "....sss....", "....ss.....", "...nnnn....", "..nnnnnn...", "..nwwwwwwww", "wwwwwwwwwww", "wwwsnn.....",
     "...nnnn....", "....nnn....", "....nnn....", "....ss.....", "_.xxxxxxxx.."),
)
PLAYER = (
    ("..........w..", ".........cwc.", "...hhh...cwc.", "...hhh...cwc.", "...sss...cwc.", "..nnnnn..cwc.", ".nnyynnn.cwc.",
     ".nnyyn.nnscc.", ".s.nnn...cwc.", "...nnn...cwc.", "...nnnn..cwc.", "...nn.nn.cwc.", "...nn.nn..c..", "...ss.ss.....",
     "_..xxxxxxxxxx."),
)
GULL = (
    ("..kw.....wk..", "...gww.wwg...", ".....www.....", "......wY....."),
    (".............", ".kgw.....wgk.", "...gwwwwwg...", ".....wwY....."),
    (".............", "....wwwww....", "..gwwwwwwwg..", "kkg....Y..gkk"),
    (".............", "...gwwwwwg...", ".kgw.wwY.wgk.", "............."),
)
FAR_GULL = (("k..k", ".ww."), ("....", "kwwk"), (".ww.", "k..k"), ("....", "kwwk"))
BIRD = (("d...d", ".ddd."), (".....", "ddddd"), (".ddd.", "d...d"), (".....", "ddddd"))
STAND_GULL = ((".ww....", ".wkY...", ".wwww..", "gwwwgk.", "..Y....", "_xxxxx.."), ("..ww...", "..wkY..", ".wwww..", "gwwwgk.",
                                                                                "..Y....", "_xxxxx.."))
DOLPHIN = (
    ("...........", "....d......", "...ddd.....", "ff.dGd..fff"),
    ("....dd.....", "...dddddd..", "..dddGGGdd.", ".fdGggggGff"),
    ("...ddd.....", ".dddddddd..", "dd..GggGGdd", "f......fggf"),
    ("d..........", "dd.........", ".ddd...f...", "ffdGffffff."),
)
BATHER = (
    ("..hh..", "..ss..", ".saas.", "s.aa.s", "..aa..", "..ss..", ".s..s.", ".s..s.", "_xxxxxx"),
    ("..kk..", "..SS..", ".SSSS.", "S.SS.S", "..pp..", "..pp..", ".S..S.", ".S..S.", "_xxxxxx"),
    ("......", "..vv..", "..ss..", ".syys.", "s.yy.s", "..ss..", "..ss..", ".s..s.", "_xxxxxx"),
)
WADER = (("..hh..", "..ss..", ".ssss.", "s.aa.s", "_XXXXXX"), ("..kk..", "..SS..", ".SSSS.", "S.SS.S", "_XXXXXX"),
         ("......", "..vv..", "..ss..", ".syys.", "_XXXXXX"))
LYING = (("rrrrrrrrr.", ".hsaassss.", "rrrrrrrrr."), ("pppppppppp", ".kSSppSSS.", "pppppppppp"),
         ("yyyyyyyyyy", ".vssmmsss.", "yyyyyyyyyy"))


def parasol(one, other):
    """A parasol over the sand and its shade."""
    return (f"......{one}{one}......", f"...{one}{one}{other}{other}{other}{other}{one}{one}...",
            f".{one}{one}{one}{other}{other}{other}{other}{other}{one}{one}{one}.",
            f"{one}{one}{one}{one}{other}{other}{other}{other}{other}{one}{one}{one}{one}"[:13],
            "......W......", "......W......", "......W......", "......W......", "......W......", "_...xxxxxxxxx.")


def hut(one, other):
    """A bathing hut, its roof and its stripes, its door toward the sea on the other side."""
    roof = [("." * (11 - 2 * step) + one * (4 * step + 2) + "." * (11 - 2 * step))[:24].ljust(24, ".") for step in range(1, 6)]
    wall = "." + "".join((one if column // 3 % 2 else other) for column in range(21)) + "x."
    return (*roof, *(wall for _ in range(12)), "_.xxxxxxxxxxxxxxxxxxxxxx.")


def flag(color, frame):
    """The flag of the bathing at its mast."""
    waves_of = ((0, 0, 1, 1, 1, 0, 0, 0), (0, 1, 1, 1, 0, 0, 0, 1), (1, 1, 0, 0, 0, 1, 1, 1))[frame]
    rows = [["."] * 20 for _ in range(24)]
    for y in range(24):
        rows[y][10] = "Q"
    for x, down in enumerate(waves_of):
        for y in range(5):
            rows[1 + down + y][11 + x] = color
    return tuple("".join(row) for row in rows) + ("_.........xxxx.......",)


POST = ("....rrrrrrrrrr....", "...rrrrrrrrrrrr...", "...wwwwwwwwwwww...", "...wNNNwwwNNNww...", "...wNNNwwwNNNww...", "...rrrrryyrrrrr...",
        "...rrrryyyyrrrr...", "...rrrrryyrrrrr...", "...RRRRRRRRRRRR...", "...O..O....O..O...", "...O..O....O..O...", "...OOOOOOOOOOOO...",
        "...O..O....O..O...", "...O..O....O..O...", "_..xxxxxxxxxxxxxxx.")
BOAT = ("..................", "wW..............Ww", ".wwWWWWWWWWWWWWww.", ".pwwOOOOOOOOOOwwp.", "..pppppppppppppp..", "...ppppppppppp....",
        "_..xxxxxxxxxxxxx..")
RACK = ("..c...w...m...y...", ".ccc.www.mmm.yyy..", ".cwc.wrw.mwm.ywy..", ".cwc.wrw.mwm.ywy..", ".cwc.wrw.mwm.ywy..", "OOOOOOOOOOOOOOOOO.",
        ".cwc.wrw.mwm.ywy..", ".ccc.www.mmm.yyy..", ".O..............O.", "_xxxxxxxxxxxxxxxxx")
ROCKS = (
    ("....KKKK.....", "..KKKKKQQQ...", ".KKKKQQQQQZ..", "KKKQQQQQZZZZ.", "KQQQQZZZZZZZ.", "_.xxxxxxxxxxx"),
    ("...KKKK......", ".KKKKKQQ.....", "KKKKQQQQQ....", "KKQQQQZZZZZ..", "_xxxxxxxxxxx."),
)
WET_ROCKS = (
    ("....QQQQ.....", "..QQQQQZZZ...", ".QQQQZZZZZd..", "QQZZZZZZdddd.", "fMZZddddddMff", "_ffFFfffFFff.."),
    ("...QQQQ......", ".QQQQQZZ.....", "QQQQZZZZZ....", "fMZZZZddddMf.", "_.ffFFffFff..."),
)
BUNKER = ("......KKKKKKKKKKKK......", "...KKKKKKKKKKKKKKKKK....", "..KKKKKKKKKKKKKKKKKKQ...", ".QQQQQQQQQQQQQQQQQQQQQ..", ".QQkkkkkkkkkQQQQQaQQQZ..",
          ".QQkkkkkkkkkQQaaQaQQZZ..", ".QQQQQQQQQQQQaQQaaQZZZ..", ".QQQQZZQQQQQQQQQQQZZZZ..", "ZQQZZZZZZQQZZZZZZZZZZZZ.", "_xxxxxxxxxxxxxxxxxxxxxxx")
SIGN = ("OOOOOOOOOO", "OwwwwwwwwO", "OwNNNwNNwO", "OwwwwwwwwO", "OOOOOOOOOO", "....OO....", "....OO....", "....OO....", "_..xxxxxx..")
SHOOTER = (("..kkkk...", "...ss....", "..NNNNkkk", "..NNNkkkk", "..NNN.k..", "..NNN.kk.", "..kk.k.k.", "..kk.k..k", "_xxxxxxxxx"),)
SPRAY = (("..f..f....", ".f.ff.f..."), (".f..f...f.", "f..f..f..."), ("f...f....f", "..f....f.."))
SUNS = {"high": ("w", "f", 6.5), "low": ("y", "w", 7.5), "set": ("Y", "y", 8.5)}


def sun(edge_color, inside, radius):
    """The sun, a disc with its lighter middle, its middle at the foot of its cell."""
    rows = [["."] * CELL_WIDTH for _ in range(2 * math.ceil(radius) + 1)]
    middle = math.ceil(radius)
    for y in range(len(rows)):
        for x in range(CELL_WIDTH):
            away = math.hypot(x - CELL_WIDTH // 2 + 0.5, y - middle)
            if away <= radius:
                rows[y][x] = inside if away < radius - 1.6 else edge_color
    return tuple("".join(row) for row in rows)


def mirrored(rows):
    """The same thing the other way."""
    return tuple("_" + row[:0:-1] if row.startswith("_") else row[::-1] for row in rows)


def painted(rows, colors):
    """The same thing with other colors."""
    return tuple("".join(colors.get(letter, letter) for letter in row) for row in rows)


# The boards of the other surfers, so that a line of them is not one surfer again and again.
BOARDS = ({}, {"w": "y"}, {"w": "m"})
# The seconds of a frame of what moves, then those that play once.
SECONDS = {"paddle": 0.45, "ride": 0.3, "fall": 0.3, "walk": 0.22, "gull": 0.14, "far-gull": 0.14, "bird": 0.12, "stand": 1.7,
           "dolphin": 0.3, "flag": 0.2, "spray": 0.14}


@functools.cache
def things():
    """The things by name: their frames."""
    drawn = {}
    for board, colors in enumerate(BOARDS, 1):
        for size in (1, 2, 3):
            drawn[f"sit-{board}-{size}"] = [painted(SIT[size], colors)]
            for name, frames in (("paddle", PADDLE), ("ride", RIDE)):
                right = [painted(rows, colors) for rows in frames[size]]
                drawn[f"{name}-{board}-{size}_right"] = right
                drawn[f"{name}-{board}-{size}_left"] = [mirrored(rows) for rows in right]
        walking = [painted(rows, colors) for rows in WALK]
        drawn[f"walk-{board}_right"], drawn[f"walk-{board}_left"] = walking, [mirrored(rows) for rows in walking]
    for size in (1, 2, 3):
        drawn[f"fall-{size}"] = list(FALL[size])
    drawn |= {"player": list(PLAYER), "gull": list(GULL), "far-gull": list(FAR_GULL), "bird": list(BIRD),
              "stand": list(STAND_GULL), "dolphin_right": list(DOLPHIN), "dolphin_left": [mirrored(rows) for rows in DOLPHIN]}
    for look in range(3):
        drawn |= {f"bather-{look + 1}": [BATHER[look]], f"wader-{look + 1}": [WADER[look]], f"lying-{look + 1}": [LYING[look]]}
    for rank, pair in enumerate(("rw", "pw", "yw", "mw"), 1):
        drawn[f"parasol-{rank}"] = [parasol(*pair)]
        drawn[f"hut-{rank}"] = [hut(*pair)]
    for name, color in (("green", "l"), ("yellow", "y"), ("red", "r")):
        drawn[f"flag-{name}"] = [flag(color, frame) for frame in range(3)]
    drawn |= {"post": [POST], "boat": [BOAT], "rack": [RACK], "rock-1": [ROCKS[0]], "rock-2": [ROCKS[1]], "wet-1": [WET_ROCKS[0]],
              "wet-2": [WET_ROCKS[1]], "bunker": [BUNKER], "sign": [SIGN], "photographer": list(SHOOTER), "spray": list(SPRAY)}
    return drawn | {f"sun-{name}": [sun(*look)] for name, look in SUNS.items()}


THING_COLUMNS = 12


def thing_cell(rows):
    """The cell of a thing."""
    plate = Plate(CELL_WIDTH, CELL_HEIGHT)
    over = [row for row in rows if not row.startswith("_")]
    under = [row[1:] for row in rows if row.startswith("_")]
    if len(over) > FOOT or max(map(len, over)) > CELL_WIDTH:
        raise ValueError(f"a thing leaves its cell: {rows}")
    for top, lines in ((FOOT - len(over), over), (FOOT, under)):
        for y, row in enumerate(lines):
            left = CELL_WIDTH // 2 - len(row) // 2
            for x, letter in enumerate(row):
                plate.put(left + x, top + y, COLORS[letter])
    return plate


def thing_sheet():
    """The sheet of the things, the cells of each one after the other."""
    cells = [rows for frames in things().values() for rows in frames]
    sheet = Plate(CELL_WIDTH * THING_COLUMNS, CELL_HEIGHT * -(-len(cells) // THING_COLUMNS))
    for index, rows in enumerate(cells):
        sheet.paste(thing_cell(rows), index % THING_COLUMNS * CELL_WIDTH, index // THING_COLUMNS * CELL_HEIGHT)
    return sheet


def definition():
    """The sheet definition file of the engine: the grid, the pivot, the animations."""
    animations, first = {}, 0
    for name, frames in things().items():
        seconds = next((SECONDS[start] for start in sorted(SECONDS, key=len, reverse=True) if name.startswith(start)), 1.0)
        animations[name] = {"frames": list(range(first, first + len(frames))), "frameDuration": seconds, "loop": "loop"}
        first += len(frames)
    return {"format": "lionengine.sheet", "version": 1,
            "comment": f"Written by {SCRIPT}, which documents the layout of the sheet.",
            "image": f"{FOLDER}things.png", "cellWidth": CELL_WIDTH, "cellHeight": CELL_HEIGHT,
            "columns": THING_COLUMNS, "rows": -(-first // THING_COLUMNS), "pivotX": CELL_WIDTH // 2, "pivotY": FOOT,
            "animations": animations}


# -------------------------------------------------------------------------------------------------------- files

def stacked(plates, columns=1):
    """Pictures of the same size, side by side then one row under the other."""
    first = plates[0]
    sheet = Plate(first.width * columns, first.height * -(-len(plates) // columns))
    for index, plate in enumerate(plates):
        sheet.paste(plate, index % columns * first.width, index // columns * first.height)
    return sheet


PICTURES = {
    "sky": lambda: stacked([sky(CLEAR_BANDS, 4200, 0), sky(RAIN_BANDS, 4300, 5), glow()]),
    "clouds": lambda: stacked([cloud(*kind) for kind in CLOUDS], 2),
    "ground": ground,
    "water": lambda: stacked([ripples(wind, frame) for wind in range(len(WINDS)) for frame in range(FRAMES)], FRAMES),
    "glitter": lambda: stacked([glitter(frame) for frame in range(FRAMES)], FRAMES),
    "waves": waves,
    "foam": foam,
    "edge": edge,
    "things": thing_sheet,
}
PROVENANCE = FOLDER + "provenance.json"
OUTPUTS = tuple(f"{FOLDER}{name}.png" for name in PICTURES) + (f"{FOLDER}things.json",)


@functools.cache
def picture(name):
    """An image."""
    return PICTURES[name]().image()


def write(folder):
    """Writes every output under a folder, with its provenance."""
    files = {}
    for output in OUTPUTS:
        name, kind = output.removeprefix(FOLDER).rsplit(".", 1)
        if kind == "png":
            ASSETS.save(ASSETS.indexed(picture(name)), folder / output)
        else:
            (folder / output).write_bytes(ASSETS.json_bytes(definition()))
        tools = ["Python 3", *([f"Pillow {PIL.__version__}"] if kind == "png" else []), SCRIPT]
        files[f"{name}.{kind}"] = {"author": "Byron 3D Games Studio", "source": "generated",
                                   "license": "GPL-3.0-or-later", "tools": tools, "comment": "No generative model."}
    (folder / PROVENANCE).write_bytes(ASSETS.json_bytes({"format": "game.provenance", "version": 1, "files": files}))


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first)
        for cached in (picture, things, net):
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


def preview(name):
    """A picture twice as large on the colors of the water and of the sand."""
    image = picture(name)
    under = Image.new("RGBA", image.size, (*(DRY[0] if name in ("things", "edge") else DEEP[0]), 255))
    under.alpha_composite(image)
    factor = 3 if name in ("things", "waves", "edge") else 1
    return under.resize((image.width * factor, image.height * factor), Image.Resampling.NEAREST)


def main(arguments):
    """Runs the command line."""
    parser = argparse.ArgumentParser(description="Generate the images of the lookout.")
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
        for name in PICTURES:
            ASSETS.save(preview(name).convert("RGB"), options.preview / f"{name}.png")
        return 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
