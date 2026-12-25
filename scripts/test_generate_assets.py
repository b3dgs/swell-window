"""Unit tests of game/src/assets/generate-assets.py: python3 -I scripts/test_generate_assets.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import functools
import importlib.util
import io
import json
from pathlib import Path
import re
import struct
import sys
import tempfile
import unittest

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_assets", ROOT / "game/src/assets/generate-assets.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)


def size_of(path):
    """Return the width and the height in the header of a PNG file."""
    header = path.read_bytes()[:24]
    if header[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"{path} is not a PNG file")
    return struct.unpack(">II", header[16:24])


@functools.cache
def tile_sheet():
    """Return the tile sheet of the game, drawn once."""
    return GENERATOR.tiles(32)


def pixels(image):
    """Return the colors of the pixels of an RGB image, by rows."""
    data = image.tobytes()
    return [tuple(data[index:index + 3]) for index in range(0, len(data), 3)]


@functools.cache
def surfer_cells():
    """Return each frame of the surfer by its animation, its direction (None for the tumble) and its rank."""
    sheet = GENERATOR.surfer()
    cells = {(name, direction, rank): GENERATOR.cell(sheet, 48, index)
             for name in GENERATOR.ANIMATIONS for direction in GENERATOR.DIRECTIONS
             for rank, index in enumerate(GENERATOR.surfer_frames(name, direction))}
    cells.update({("tumble", None, rank): GENERATOR.cell(sheet, 48, index)
                  for rank, index in enumerate(GENERATOR.surfer_frames("tumble"))})
    return cells


def places(image, letters):
    """Return the pixels of a frame, from its pivot, that have the color of one of the letters."""
    colors = {(*GENERATOR.SURFER_COLORS[letter], 255) if letter in GENERATOR.SURFER_COLORS
              else (GENERATOR.SUNK_COLORS | GENERATOR.GROUND_COLORS)[letter] for letter in letters}
    return {(x - 24, y - 24) for x in range(48) for y in range(48) if image.getpixel((x, y)) in colors}


def middle(pixels):
    """Return the center of pixels, from the pivot."""
    return tuple(sum(place[axis] for place in pixels) / len(pixels) + 0.5 for axis in (0, 1))


# Under water the wetsuit has another color.
SUNK_FRAMES = {("dive", 1), ("dive", 2)}


class GenerateAssetsTest(unittest.TestCase):
    """The generated images against the committed ones and the code of the game."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed pixel, a changed provenance and a missing file are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            GENERATOR.write(folder, GENERATOR.CELL)
            self.assertEqual([], GENERATOR.differences(folder))
            with GENERATOR.Image.open(folder / GENERATOR.TILES) as image:
                changed = image.copy()
            changed.putpixel((3, 3), (1, 2, 3, 255))
            GENERATOR.save(changed, folder / GENERATOR.TILES)
            (folder / "fonts/provenance.json").write_text("{}\n", encoding="utf-8")
            (folder / GENERATOR.RULES).write_text("{}\n", encoding="utf-8")
            (folder / GENERATOR.SURFER).unlink()
            found = GENERATOR.differences(folder)
            self.assertEqual(["fonts/provenance.json", GENERATOR.TILES, GENERATOR.RULES, GENERATOR.SURFER],
                             [line.partition(":")[0] for line in found], found)

    def test_font_sheet(self):
        """The committed font has 16 cells of 8 by 12 pixels a row, and rows for every character of the game."""
        characters = GENERATOR.font_characters()
        self.assertEqual(" !\"#$%&'()*+,-./0", characters[:17])
        self.assertIn("[\\]", characters)
        rows = -(-len(characters) // 16)
        self.assertEqual((16 * 8, rows * 12), size_of(GENERATOR.RESOURCES / GENERATOR.FONT))

    def test_glyphs(self):
        """Every glyph fits its cell with an empty first column, and no two characters look the same."""
        seen = {}
        for character in GENERATOR.font_characters():
            pixels = GENERATOR.glyph(character)
            for x, y in pixels:
                self.assertTrue(1 <= x < 8 and 0 <= y < 12, character)
            shape = tuple(sorted(pixels))
            self.assertNotIn(shape, seen, f"{character} looks like {seen.get(shape)}")
            seen[shape] = character

    def test_missing_glyph(self):
        """A character without a glyph stops the generator, naming it."""
        with self.assertRaisesRegex(SystemExit, "no glyph .*U\\+4E00"):
            GENERATOR.font("A\u4e00")

    def test_java_string(self):
        """A concatenation of literals is read with its escapes, whatever signs it has."""
        text = 'static final String SIGNS = "a;\\"+"\n    + "\\\\\\u00e9" + "=";\nString OTHER = "no";'
        self.assertEqual('a;"+\\\u00e9=', GENERATOR.java_string(text, "SIGNS"))
        with self.assertRaisesRegex(SystemExit, "not a concatenation"):
            GENERATOR.java_string("String SIGNS = OTHER;", "SIGNS")
        with self.assertRaisesRegex(SystemExit, "not found"):
            GENERATOR.java_string(text, "MISSING")

    def test_materials(self):
        """At each size: four opaque and different variants a material, in the four to six colors of its palette."""
        for size in GENERATOR.CELLS:
            sheet = GENERATOR.materials(size)
            self.assertEqual((4 * size, 5 * size), sheet.size)
            for row, material in enumerate(GENERATOR.MATERIALS):
                variants = [sheet.crop((column * size, row * size, (column + 1) * size, (row + 1) * size))
                            for column in range(4)]
                self.assertEqual(4, len({variant.tobytes() for variant in variants}), material)
                colors = {color for variant in variants for _, color in variant.getcolors()}
                self.assertTrue(4 <= len(colors) <= 6, f"{material}: {len(colors)} colors")
                self.assertEqual({255}, {color[3] for color in colors}, material)

    def test_grid(self):
        """The committed tiles and a plain run have cells of 32 pixels; 16 is written elsewhere on demand."""
        self.assertEqual(32, GENERATOR.CELL)
        self.assertEqual((64 * 32, 52 * 32), size_of(GENERATOR.RESOURCES / GENERATOR.TILES))
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            self.assertEqual(0, GENERATOR.main(["--cell", "16", "--output", temp]))
            self.assertEqual((4 * 16, 5 * 16), size_of(folder / GENERATOR.TILES))
            self.assertEqual((6 * 16, 16), size_of(folder / GENERATOR.SURFER))
            self.assertFalse((folder / GENERATOR.TILESET).exists())
            self.assertFalse((folder / GENERATOR.WAVES).exists())
            self.assertFalse((folder / GENERATOR.SHORE).exists())
            self.assertFalse((folder / GENERATOR.LIMITS).exists())
            self.assertFalse((folder / GENERATOR.RULES).exists())
            self.assertFalse((folder / GENERATOR.MOVES).exists())

    def test_layout(self):
        """The sheet, in a texture any device takes: a block of 64 opaque tiles a row, a row a frame, 4 tiles for the
        dry sand and the foam, then the smooth frames, the rest transparent; the materials that stay still are the plain
        ones."""
        self.assertEqual((64, 52), (GENERATOR.SHEET_COLUMNS, GENERATOR.SHEET_ROWS))
        self.assertLessEqual(64 * 32, 2048)
        self.assertEqual({"dune": 0, "dry-sand": 1, "wet-sand": 2, "splash": 3, "water": 11, "deep-water": 35,
                          "foam": 43}, GENERATOR.FIRST_ROWS)
        self.assertEqual((64, 47), (len(GENERATOR.SHAPES), len(set(GENERATOR.SHAPES))))
        sheet, plain = tile_sheet(), GENERATOR.materials(32)
        drawn = {number + row * 64 for name in GENERATOR.FIRST_ROWS for number, _ in GENERATOR.terrain_tiles(name)
                 for row in range(len(GENERATOR.FRAMES.get(name, GENERATOR.STILL)))}
        self.assertEqual((2 + 8 + 24 + 8) * 64 + 2 * 4, len(drawn))
        smooth = {GENERATOR.smooth_tile(name, variant, frame) for name in ("water", "deep-water")
                  for variant in range(8) for frame in range(32)}
        self.assertEqual(set(range(44 * 64, 52 * 64)), smooth)
        splash = {GENERATOR.splash_tile(variant, row) for variant in range(4, 8) for row in range(8)}
        self.assertEqual(set(range(43 * 64 + 32, 44 * 64)), splash)
        more = {*GENERATOR.more_tiles("water"), *GENERATOR.more_tiles("deep-water")}
        self.assertEqual(set(range(43 * 64 + 4, 43 * 64 + 12)), more)
        self.assertFalse(drawn & (smooth | splash | more))
        drawn |= smooth | splash | more
        for number in range(64 * 52):
            alpha = set(GENERATOR.sheet_tile(sheet, number).getchannel("A").tobytes())
            self.assertEqual({255 if number in drawn else 0}, alpha, number)
        for row, name in enumerate(("dry-sand", "wet-sand", "water", "deep-water", "foam")):
            numbers = [number for number, shape in GENERATOR.terrain_tiles(name) if shape == GENERATOR.ALL]
            for column, number in enumerate(numbers):
                box = (column * 32, row * 32, column * 32 + 32, row * 32 + 32)
                same = plain.crop(box).tobytes() == GENERATOR.sheet_tile(sheet, number).tobytes()
                self.assertEqual(name not in GENERATOR.FRAMES, same, number)

    def test_animations(self):
        """Each tile of the sea has frames of its own shape and no other tile has; a border has a frame a step, a plain tile
        four, for the same time; two frames of a border that follow differ, the last and the first one no more."""
        tileset = json.loads((GENERATOR.RESOURCES / GENERATOR.TILESET).read_text(encoding="utf-8"))
        moves = {entry["tile"]: entry["animation"] for entry in tileset["tiles"]}
        self.assertEqual({number for name in GENERATOR.FRAMES for number in (
            *(number for number, _ in GENERATOR.terrain_tiles(name)), *GENERATOR.more_tiles(name))}, set(moves))
        self.assertEqual({"loop"}, {move["loop"] for move in moves.values()})
        sheet = tile_sheet()
        for name, steps in GENERATOR.FRAMES.items():
            first = GENERATOR.FIRST_ROWS[name]
            for number, shape in GENERATOR.terrain_tiles(name):
                frames, plain = moves[number]["frames"], shape == GENERATOR.ALL
                self.assertEqual(0.1 if plain else 0.4, moves[number]["frameDuration"])
                # one loop for the plain tiles: their clocks never part
                self.assertEqual(0, 96 - len(frames) if plain else 24 % len(frames))
                if plain and name != "splash":
                    continue
                self.assertEqual(number, frames[0])
                self.assertEqual({number % 64}, {frame % 64 for frame in frames})
                self.assertEqual(list(range(first, first + len(steps))), sorted({frame // 64 for frame in frames}))
                shown = [GENERATOR.sheet_tile(sheet, frame).convert("RGB") for frame in dict.fromkeys(frames)]
                changes = [sum(one != other for one, other in zip(pixels(before), pixels(after)))
                           for before, after in zip(shown, shown[1:] + shown[:1])]
                # a corner of water between borders may stay the same for a step
                self.assertGreater(min(changes) if plain else max(changes), 0, number)
                self.assertLessEqual(changes[-1], 1.5 * max(changes[:-1]), number)

    def test_smooth(self):
        """The ripples of a plain tile go on by as much in each of its 32 frames, the last one and the first one too, and by a
        lot less than from a step to the next one; the splash, all foam, has the frames it had."""
        moves, sheet = GENERATOR.animations(), tile_sheet()

        def far(one, other):
            return sum(abs(a - b) for a, b in zip(one.tobytes(), other.tobytes()))
        for name in ("water", "deep-water"):
            for variant, number in enumerate((*(number for number, shape in GENERATOR.terrain_tiles(name)
                                                if shape == GENERATOR.ALL), *GENERATOR.more_tiles(name))):
                self.assertEqual([GENERATOR.smooth_tile(name, variant, frame % 32) for frame in range(96)], moves[number])
                shown = [GENERATOR.sheet_tile(sheet, frame).convert("RGB") for frame in moves[number][:32]]
                changes = [far(one, other) for one, other in zip(shown, shown[1:] + shown[:1])]
                self.assertLess(max(changes), 2 * min(changes), (name, variant))
                steps = [far(one, other) for one, other in zip(shown[::4], shown[4::4] + shown[:1])]
                self.assertGreater(min(steps), 1.5 * max(changes), (name, variant))
        for number, shape in GENERATOR.terrain_tiles("splash"):
            if shape == GENERATOR.ALL:
                self.assertEqual([number + 64 * (frame // 12) for frame in range(96)], moves[number])

    def test_winds(self):
        """The committed pieces of the wind: 10 to 14 frames each, none empty, that change little from one to the next, come
        from little and end with little."""
        for name, path in GENERATOR.WINDS.items():
            size, start, sizes, ways, _ = GENERATOR.WIND_PIECES[name]
            count = GENERATOR.WIND_FRAMES[name]
            content = json.loads((GENERATOR.RESOURCES / path.replace(".png", ".json")).read_text(encoding="utf-8"))
            self.assertEqual({f"{start}-{rank + 1}_{way}": count for rank in range(len(sizes)) for way in ways},
                             {piece: len(entry["frames"]) for piece, entry in content["animations"].items()})
            shape, data = GENERATOR.decoded(GENERATOR.RESOURCES / path)
            lines = 2 if name == "wind-streaks" else 1
            self.assertEqual((size * count * len(sizes) // lines, size * len(ways) * lines), shape)
            sheet = GENERATOR.Image.frombytes("RGBA", shape, data)
            for piece, entry in content["animations"].items():
                cells = [GENERATOR.cell(sheet, size, frame).getchannel("A").tobytes() for frame in entry["frames"]]
                weights = [sum(cell) for cell in cells]
                self.assertGreater(min(weights), 0, piece)
                self.assertLess(max(weights[0], weights[-1]), 0.6 * max(weights), piece)
                changes = [sum(abs(one - other) for one, other in zip(cell, after)) for cell, after in zip(cells, cells[1:])]
                self.assertLess(max(changes), 0.95 * max(weights), piece)

    def test_wind_streaks(self):
        """A streak lies along its turn, nearly straight, in dashes, longer with its size, in three drawings for each; a cat's
        paw is small."""
        path = GENERATOR.WINDS["wind-streaks"]
        moves = json.loads((GENERATOR.RESOURCES / path.replace(".png", ".json")).read_text(encoding="utf-8"))["animations"]
        shape, data = GENERATOR.decoded(GENERATOR.RESOURCES / path)
        sheet = GENERATOR.Image.frombytes("RGBA", shape, data)

        def drawn(rank, turn):
            image = GENERATOR.cell(sheet, 40, moves[f"streak-{rank}_{turn}"]["frames"][5]).getchannel("A")
            return {(x, y) for x in range(40) for y in range(40) if image.getpixel((x, y))}

        def size(pixels):
            return [max(place[axis] for place in pixels) - min(place[axis] for place in pixels) + 1 for axis in (0, 1)]
        for turn in (0, 4):
            self.assertLessEqual(max(size(drawn(1, turn))), 18)
            for rank in range(2, 8):
                along, across = size(drawn(rank, turn))[::1 if turn == 0 else -1]
                self.assertLessEqual(abs(along - (20, 34)[rank % 2]), 6, (rank, turn))
                self.assertLess(across, 9, (rank, turn))
            for size_ in (2, 3):
                self.assertEqual(3, len({frozenset(drawn(size_ + 2 * which, turn)) for which in range(3)}))

    def test_helpers(self):
        """The provenance names every generator that draws a sheet."""
        files = json.loads((GENERATOR.RESOURCES / "sprites/provenance.json").read_text(encoding="utf-8"))["files"]
        for name, helpers in (("surfer.png", ()), ("rider.png", ("ride",)), ("board-gun.png", ("ride", "ui")),
                              ("wind-caps.json", ("life",))):
            self.assertEqual([GENERATOR.SCRIPT, *(f"game/src/assets/generate-{helper}.py" for helper in helpers)],
                             [tool for tool in files[name]["tools"] if tool.startswith("game/")], name)

    def test_ripples(self):
        """A ripple that crosses an edge has the same steps on both sides, in each of the 8 variants; each one ends where it is
        the shortest, and never goes back to the ocean."""
        for name in ("water", "deep-water"):
            steps = [[ripple[1] for ripple in tile.ripples[1:7]] for tile in GENERATOR.plain(name)]
            self.assertEqual([steps[0]] * 8, steps, name)
            self.assertEqual(steps[0][::2], steps[0][1::2])
        downs, parts = zip(*GENERATOR.RIPPLE_LIFE)
        self.assertEqual(sorted(downs), list(downs))
        self.assertEqual({min(parts)}, {parts[0], parts[-1]})

    def test_waters_repeat_little(self):
        """The sea has 8 variants of each plain tile, and its brightest mark is on other rows in each of them, once a tile:
        moved by a tile, a mock of it looks a lot less like itself than with the 4 variants it had."""
        for name, bright in (("water", 3), ("deep-water", 4)):
            tiles = GENERATOR.plain(name)
            self.assertEqual(8, len(tiles))
            marks = [[ripple for ripple in tile.ripples if bright in ripple[0].values()] for tile in tiles]
            self.assertEqual([1] * 8, list(map(len, marks)), name)
            self.assertEqual(8, len({min(y for _, y in mark[0][0]) for mark in marks}), name)
        sheet, rng, moves = tile_sheet(), GENERATOR.Rng(3), GENERATOR.animations()
        for name in GENERATOR.FRAMES:
            numbers = [number for number, shape in GENERATOR.terrain_tiles(name) if shape == GENERATOR.ALL]
            shown = [GENERATOR.sheet_tile(sheet, moves[number][0]).convert("L").tobytes()
                     for number in (*numbers, *GENERATOR.more_tiles(name))]
            row = [rng.pick(shown) for _ in range(400)]
            mean = sum(map(sum, row)) / (len(row) * 1024)
            whole = sum((value - mean) ** 2 for tile in row for value in tile)
            alike = sum((one - mean) * (other - mean) for tile, after in zip(row, row[1:]) for one, other in zip(tile, after))
            self.assertLess(alike / whole, 0.35, name)

    def test_frames_in_step(self):
        """At every step a border goes on with the plain tile of its terrain at that step, and the splash covers more
        of the wet sand the higher it surges."""
        sheet = tile_sheet()
        for name, steps in GENERATOR.FRAMES.items():
            first = GENERATOR.FIRST_ROWS[name]
            for row in range(first, first + len(steps)):
                for variant in range(4):
                    # a border on the north, and the plain tile it has under it
                    border, whole = (GENERATOR.sheet_tile(sheet, row * 64 + column + variant).crop((0, 31, 32, 32))
                                     for column in (0, 16))
                    self.assertEqual(whole.tobytes(), border.tobytes(), f"{name} {row} {variant}")
        wet = set(GENERATOR.PALETTES["wet-sand"])
        sand = [sum(pixel in wet for column in range(8, 12) for pixel in
                    pixels(GENERATOR.sheet_tile(sheet, (3 + row) * 64 + column).convert("RGB"))) for row in range(8)]
        order = sorted(range(8), key=lambda row: GENERATOR.SURGES[row])
        self.assertGreater(sand[order[0]], sand[order[-1]] + 100)
        self.assertEqual(max(sand), sand[order[0]])
        self.assertEqual(min(sand), sand[order[-1]])

    def test_borders(self):
        """On a side with another terrain, a frame of a tile ends in the colors of the plain tile of that terrain."""
        sheet = tile_sheet()
        ends = {GENERATOR.NORTH: (0, 0, 32, 1), GENERATOR.EAST: (31, 0, 32, 32), GENERATOR.SOUTH: (0, 31, 32, 32),
                GENERATOR.WEST: (0, 0, 1, 32)}
        for name, under in GENERATOR.UNDER.items():
            rows = range(len(GENERATOR.FRAMES.get(name, GENERATOR.STILL)))
            for number, shape in [(number + row * 64, shape) for number, shape in GENERATOR.terrain_tiles(name)
                                  for row in rows]:
                tile = GENERATOR.sheet_tile(sheet, number)
                for side, box in ends.items():
                    if not shape & side:
                        colors = {color[:3] for _, color in tile.crop(box).getcolors()}
                        self.assertLessEqual(colors, set(GENERATOR.PALETTES[under]), f"{name} {number}")

    def test_rules(self):
        """The tileset file matches the sheet; each terrain has its own drawn tiles, and one rule for each set of
        neighbors, that gives a tile of that shape."""
        tileset = json.loads((GENERATOR.RESOURCES / GENERATOR.TILESET).read_text(encoding="utf-8"))
        self.assertEqual((2048, 1664), (tileset["columns"] * tileset["cellWidth"],
                                      tileset["rows"] * tileset["cellHeight"]))
        self.assertEqual((GENERATOR.TILES, GENERATOR.RULES), (tileset["image"], tileset["autoTileRules"]))
        rules = json.loads((GENERATOR.RESOURCES / GENERATOR.RULES).read_text(encoding="utf-8"))
        self.assertEqual([*GENERATOR.TERRAINS, "foam"], [terrain["name"] for terrain in rules["terrains"]])
        shapes, owners = {}, {}
        for terrain in rules["terrains"]:
            name, ranges = terrain["name"], terrain["tiles"]
            shapes[name] = dict(GENERATOR.terrain_tiles(name)) | dict.fromkeys(GENERATOR.more_tiles(name), GENERATOR.ALL)
            self.assertEqual(list(shapes[name]), [number for tiles in ranges
                                                  for number in range(tiles["first"], tiles["last"] + 1)])
            self.assertFalse(owners.keys() & shapes[name].keys(), name)
            owners.update(dict.fromkeys(shapes[name], name))
        self.assertLess(max(owners), tileset["columns"] * tileset["rows"])
        for name, tiles in shapes.items():
            own = [rule for rule in rules["rules"] if rule["terrain"] == name]
            for neighbors in range(256):
                found = [rule["tile"] for rule in own if neighbors & rule["care"] == rule["neighbors"] & rule["care"]]
                self.assertEqual(1, len(found), f"{name} {neighbors}")
                shape = GENERATOR.shape_of(neighbors) if name in GENERATOR.UNDER else GENERATOR.ALL
                self.assertEqual(shape, tiles[found[0]], f"{name} {neighbors}")
        ruled = {rule["tile"] for rule in rules["rules"]}
        for entry in rules["variants"]:
            self.assertIn(entry["tile"], ruled)
            for variant in entry["variants"]:
                self.assertNotIn(variant, ruled)
                self.assertEqual(shapes[owners[entry["tile"]]][entry["tile"]], shapes[owners[variant]].get(variant))
        varied = {variant for entry in rules["variants"] for variant in entry["variants"]}
        self.assertEqual(set(owners), ruled | varied)

    def test_mock_beach(self):
        """The mock beach has 40 by 22 cells and a border of each terrain, and no cell touches a terrain too far."""
        cells, rules = GENERATOR.mock_terrains(), GENERATOR.rules()
        self.assertEqual([40] * 22, [len(row) for row in cells])
        self.assertEqual(cells, GENERATOR.stepped(cells))
        plain = {rule["tile"] for rule in rules["rules"] if rule["neighbors"] == GENERATOR.ALL}
        borders = {(cells[y][x], tile) for y, row in enumerate(GENERATOR.auto_tiled(cells, rules))
                   for x, tile in enumerate(row) if tile not in plain}
        self.assertEqual(set(GENERATOR.UNDER), {name for name, _ in borders})
        self.assertGreater(len(borders), 30)

    def test_stepped(self):
        """A terrain beside one too near to the land becomes the next one, over as many cells as it takes; the dune
        may touch the wet sand."""
        self.assertEqual([["dry-sand", "wet-sand", "splash", "water", "deep-water"]],
                         GENERATOR.stepped([["dry-sand"] + ["deep-water"] * 4]))
        kept = [["dune", "wet-sand", "splash"], ["dry-sand", "wet-sand", "splash"]]
        self.assertEqual(kept, GENERATOR.stepped(kept))

    def test_surfer_record(self):
        """The surfer at 16 pixels keeps its row of six different poses on a transparent ground, and the same place for
        the board from the wading to the prone pose."""
        sheet = GENERATOR.surfer_record()
        self.assertEqual((6 * 16, 16), sheet.size)
        poses = [GENERATOR.cell(sheet, 16, index) for index in range(6)]
        self.assertEqual(6, len({pose.tobytes() for pose in poses}))
        for pose in poses:
            self.assertEqual({0, 255}, set(pose.getchannel("A").tobytes()))
        self.assertEqual(1, len({pose.crop((6, 0, 10, 2)).tobytes() for pose in poses[2:]}))

    def test_surfer_sheet(self):
        """The committed surfer: a row a direction and one for the tumble; with a board no frame is empty, cut by its cell
        or like another one, every other cell transparent."""
        self.assertEqual((24 * 48, 9 * 48), size_of(GENERATOR.RESOURCES / GENERATOR.SURFER))
        cells = surfer_cells()
        self.assertEqual(8 * 24 + 4, len(cells))
        self.assertEqual(len(cells), len({image.tobytes() for image in cells.values()}))
        for name, image in cells.items():
            self.assertGreater(len(places(image, "f" if name[0] == "tumble" else "kuv")), 20, name)
        sheet, used = GENERATOR.surfer(), 8 * 24 + 4
        for index in range(used, 9 * 24):
            self.assertEqual({0}, set(GENERATOR.cell(sheet, 48, index).getchannel("A").tobytes()), index)
        # a pixel out of its cell stops the generator
        pivot, GENERATOR.PIVOT = GENERATOR.PIVOT, 10
        try:
            with self.assertRaisesRegex(ValueError, "the surfer leaves its cell"):
                GENERATOR.surfer.__wrapped__()
        finally:
            GENERATOR.PIVOT = pivot

    def test_surfer_suit(self):
        """The layer covers the pixels of the wetsuit, and only them, in grays; the committed surfer has no part of a board."""
        for bare, layer, name, suit in ((GENERATOR.surfer(False), GENERATOR.surfer_suit(), GENERATOR.SURFER,
                                         GENERATOR.SURFER_SUIT),
                                        (GENERATOR.rider(), GENERATOR.rider(True), GENERATOR.RIDER, GENERATOR.RIDER_SUIT)):
            self.assertEqual((bare.size, bare.tobytes()), GENERATOR.decoded(GENERATOR.RESOURCES / name))
            self.assertEqual((bare.size, layer.tobytes()), GENERATOR.decoded(GENERATOR.RESOURCES / suit))
            data, pixels, covered = bare.tobytes(), layer.tobytes(), 0
            wanted = {bytes((*GENERATOR.SURFER_COLORS[letter], 255)): bytes(color)
                      for letter, color in GENERATOR.SUIT_LAYER.items()}
            for place in range(0, len(data), 4):
                expected = wanted.get(data[place:place + 4], bytes(4))
                self.assertEqual(expected, pixels[place:place + 4], (name, place))
                covered += expected != bytes(4)
            self.assertGreater(covered, 5000, name)
            board = {bytes((*GENERATOR.SURFER_COLORS[letter], 255)) for letter in "cCk"}
            self.assertEqual(set(), board & {data[place:place + 4] for place in range(0, len(data), 4)}, name)

    def test_boards(self):
        """The committed boards: the same cells for all, a frame for each one of the surfer and of the rider, none empty, and
        nothing but the parts of a board, the water, the foam of a dive and the shadow."""
        content = json.loads((GENERATOR.RESOURCES / GENERATOR.BOARD_MOVES).read_text(encoding="utf-8"))
        self.assertEqual((64, 64, 22, 9, 32, 32), tuple(content[name] for name in ("cellWidth", "cellHeight", "columns",
                                                                                  "rows", "pivotX", "pivotY")))
        moves = {}
        for name in (GENERATOR.MOVES, GENERATOR.RIDER_MOVES):
            moves |= json.loads((GENERATOR.RESOURCES / name).read_text(encoding="utf-8"))["animations"]
        self.assertEqual({name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                          for name, entry in moves.items()},
                         {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                          for name, entry in content["animations"].items()})
        used = {frame for entry in content["animations"].values() for frame in entry["frames"]}
        self.assertEqual(set(range(8 * 22 + 4 + 8)), used)
        for name, path in GENERATOR.BOARDS.items():
            size, data = GENERATOR.decoded(GENERATOR.RESOURCES / path)
            self.assertEqual((22 * 64, 9 * 64), size, name)
            sheet = GENERATOR.Image.frombytes("RGBA", size, data)
            opaque = {(*color, 255) for color in GENERATOR.BOARD_COLORS.values()}
            opaque |= {(*GENERATOR.SURFER_COLORS[letter], 255) for letter in "fF"}
            for index in range(9 * 22):
                colors = {color: count for count, color in GENERATOR.cell(sheet, 64, index).getcolors()}
                colors.pop((0, 0, 0, 0))
                self.assertEqual(index in used, bool(colors), (name, index))
                self.assertLessEqual({color for color in colors if color[3] == 255}, opaque, (name, index))

    def test_board_lengths(self):
        """Under a surfer that lies the tail is at the toes in every direction, whatever the length of the board; on the
        sand its edge has the same length; and a longboard is half as long again as a shortboard."""
        lengths = {name: GENERATOR.board_length(name) for name in GENERATOR.BOARDS}
        self.assertEqual("longboard", max(lengths, key=lengths.get))
        self.assertGreaterEqual(lengths["longboard"], 1.5 * lengths["shortboard"])
        for name, length in lengths.items():
            for direction, (ahead, up) in GENERATOR.DIRECTIONS.items():
                for pose, tail in (("flat", -17), ("edge", length // 2 - length)):
                    cells = GENERATOR.board_cell(name, pose, direction)
                    along = [(x + 0.5) * ahead - (y + 0.5) * up for (x, y), letter in cells.items() if letter not in "xa"]
                    self.assertAlmostEqual(tail, min(along), delta=1.3, msg=(name, direction, pose))
                    self.assertAlmostEqual(tail + length, max(along), delta=1.3, msg=(name, direction, pose))
        # the colors are apart, so that the game may change each of them
        self.assertEqual(len(GENERATOR.BOARD_COLORS), len(set(GENERATOR.BOARD_COLORS.values())))

    def test_shadows(self):
        """On the sand the surfer and its board have a shadow, to the right and down, and in the water the board has a darker
        line on these sides; what flies or is under water has neither."""
        cells = surfer_cells()
        for direction in GENERATOR.DIRECTIONS:
            for name, rank in (("stand", 0), *(("walk", rank) for rank in range(4))):
                self.assertGreater(len(places(cells[name, direction, rank], "x")), 30, (name, direction, rank))
            self.assertEqual(set(), places(cells["paddle", direction, 0], "xa"))
            for name in GENERATOR.BOARDS:
                for pose, letter in (("edge", "x"), ("flat", "a"), ("sit-up", "a")):
                    board = GENERATOR.board_cell(name, pose, direction)
                    solid = {place for place, found in board.items() if found not in "xauvV"}
                    shade = {place for place, found in board.items() if found == letter}
                    self.assertGreater(len(shade), 10, (name, pose, direction))
                    self.assertGreater(sum(middle(shade)), sum(middle(solid)), (name, pose, direction))
                    near = 1 if letter == "a" else 3
                    self.assertTrue(all({(x - near, y - near), (x - near, y), (x, y - near)} & solid for x, y in shade))
            self.assertNotIn("a", GENERATOR.board_cell("longboard", "under", direction).values())

    def test_dive_rings(self):
        """The ring of a dive goes around the whole board, however long it is, and never over its deck; the surfer has none."""
        for direction, (ahead, up) in GENERATOR.DIRECTIONS.items():
            for pose in GENERATOR.DIVES:
                self.assertEqual(set(), set("fF") & set(GENERATOR.drawn(pose, (ahead, up), False).values()))
                for name in GENERATOR.BOARDS:
                    ring = [(x + 0.5) * ahead - (y + 0.5) * up
                            for (x, y), letter in GENERATOR.board_cell(name, pose, direction).items() if letter in "fF"]
                    self.assertGreater(len(ring), 15, (name, pose, direction))
                    self.assertGreater(max(ring), GENERATOR.board_length(name) - 17, (name, pose, direction))

    def test_stringers(self):
        """The boards with a stringer in the shop have one in the water, a pixel wide, and the others none."""
        for name in GENERATOR.BOARDS:
            rows = {}
            for (x, y), letter in GENERATOR.board_cell(name, "flat", "up").items():
                if letter == "9":
                    rows.setdefault(y, []).append(x)
            self.assertEqual(name in GENERATOR.STRINGERS, bool(rows), name)
            self.assertTrue(all(len(row) == 1 for row in rows.values()), name)

    def test_indexed(self):
        """A picture of few colors keeps them all with a palette, one of many colors stays as it is."""
        image = GENERATOR.surfer(False)
        self.assertEqual(("P", image.tobytes()), (GENERATOR.indexed(image).mode,
                                                  GENERATOR.indexed(image).convert("RGBA").tobytes()))
        many = GENERATOR.Image.new("RGBA", (300, 1))
        many.putdata([(x % 256, x // 256, 0, 255) for x in range(300)])
        self.assertIs(many, GENERATOR.indexed(many))

    def test_surfer_definition(self):
        """The committed definition names each animation in each direction of the game, its frames inside the sheet, and
        keeps the first names for the direction up."""
        content = json.loads((GENERATOR.RESOURCES / GENERATOR.MOVES).read_text(encoding="utf-8"))
        self.assertEqual(("lionengine.sheet", 1, GENERATOR.SURFER),
                         (content["format"], content["version"], content["image"]))
        self.assertEqual((48, 48, 24, 24), tuple(content[name] for name in ("cellWidth", "cellHeight", "pivotX",
                                                                            "pivotY")))
        self.assertEqual(size_of(GENERATOR.RESOURCES / GENERATOR.SURFER), (48 * content["columns"],
                                                                           48 * content["rows"]))
        source = (ROOT / "game/src/main/java/com/b3dgs/swellwindow/common/Facing.java").read_text(encoding="utf-8")
        directions = [name.lower() for name in re.findall(r"^    ([A-Z_]+)[,;]$", source, re.MULTILINE)]
        self.assertEqual(list(GENERATOR.DIRECTIONS), directions)
        moves = {"stand": (1, 1.0, "loop"), "walk": (4, 0.12, "loop"), "enter": (4, 0.15, "once"),
                 "float": (1, 1.0, "loop"), "paddle": (8, 0.15, "loop"), "dive": (4, 0.15, "once"),
                 "bail": (2, 0.25, "loop")}
        expected = {f"{name}_{direction}": move for name, move in moves.items() for direction in directions}
        expected["tumble"] = 4, 0.1, "loop"
        animations = content["animations"]
        self.assertEqual(expected, {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                                    for name, entry in animations.items()})
        frames = [frame for entry in animations.values() for frame in entry["frames"]]
        self.assertEqual(sorted(set(frames)), sorted(frames))
        self.assertTrue(all(0 <= frame < content["columns"] * content["rows"] for frame in frames))

    def test_surfer_pivot(self):
        """The shoulders are on the pivot, within a pixel, in every frame of every direction: where a disc as wide as
        the shoulders fits in the wetsuit and the head. Under water, the whole shape is centered across the way it goes."""
        disc = [(x, y) for x in range(-4, 5) for y in range(-4, 5) if x * x + y * y <= 4.6 * 4.6]
        for (name, direction, rank), image in surfer_cells().items():
            if name == "tumble":
                continue
            if (name, rank) in SUNK_FRAMES:
                x, y = middle(places(image, "nNdyhHsSkcCwWuvV"))
                ahead, up = GENERATOR.DIRECTIONS[direction]
                self.assertLessEqual(abs(x * up + y * ahead), 1, (name, direction, rank))
                continue
            body = places(image, "nNdyhH")
            shoulders = [(x, y) for x, y in body if all((x + dx, y + dy) in body for dx, dy in disc)]
            self.assertTrue(shoulders, (name, direction, rank))
            for part in middle(shoulders):
                self.assertLessEqual(abs(part), 1, (name, direction, rank))

    def test_surfer_board(self):
        """On the feet the board is against the right of the person in every direction and stays there in the walk; lying,
        it is under it."""
        cells = surfer_cells()
        for direction, (ahead, up) in GENERATOR.DIRECTIONS.items():
            for name, side in (("stand", 10), ("walk", 10), ("float", 0), ("paddle", 0)):
                for rank in range(len(GENERATOR.surfer_frames(name))):
                    rim = places(cells[name, direction, rank], "k")
                    x, y = middle(rim)
                    self.assertAlmostEqual(side, x * up + y * ahead, delta=1.5, msg=(name, direction, rank))
                    if side:
                        # a foot may hide a few pixels of it
                        moved = places(cells["stand", direction, 0], "k") ^ rim
                        self.assertLessEqual(len(moved), 4, (name, direction, rank))

    def test_surfer_board_on_edge(self):
        """On the feet only the edge of the board shows: 4 pixels at most across it, and the length of the flat board.
        It is half open when the surfer lowers it."""
        def spans(image, direction, letters):
            pixels = places(image, letters)
            sizes = [max(place[axis] for place in pixels) - min(place[axis] for place in pixels) + 1 for axis in (0, 1)]
            return sizes if direction in ("up", "down") else sizes[::-1]

        cells, length = surfer_cells(), len(GENERATOR.BOARD)
        for direction in ("right", "up", "left", "down"):
            for name in ("stand", "walk"):
                for rank in range(len(GENERATOR.surfer_frames(name))):
                    self.assertEqual([4, length], spans(cells[name, direction, rank], direction, "kcCwW"),
                                     (name, direction, rank))
            # the ends of the flat board, where nothing covers its rim
            self.assertEqual(length, spans(cells["bail", direction, 0], "right" if direction in ("up", "down") else "up",
                                           "cCwW")[1] + 2, direction)
        self.assertEqual(max(GENERATOR.BOARD), 2 * max(GENERATOR.HALF_OPEN))

    def test_surfer_directions(self):
        """A diagonal is as sharp as a main direction: the same colors, none between two of them, and as many pixels of
        person and of board; the main directions have the same shape a quarter turn apart."""
        cells, main = surfer_cells(), ("right", "up", "left", "down")
        palette = {(*color, 255) for color in GENERATOR.SURFER_COLORS.values()}
        palette |= {*GENERATOR.SUNK_COLORS.values(), *GENERATOR.GROUND_COLORS.values(), (0, 0, 0, 0)}
        for name, image in cells.items():
            self.assertLessEqual({color for _, color in image.getcolors()}, palette, name)
        for name, (poses, _, _) in GENERATOR.ANIMATIONS.items():
            for rank in range(len(poses)):
                shapes = {direction: places(cells[name, direction, rank], "nNdyhHsSkcCwWuvV")
                          for direction in GENERATOR.DIRECTIONS}
                for direction, shape in shapes.items():
                    self.assertAlmostEqual(1, len(shape) / len(shapes["up"]), delta=0.12, msg=(name, direction, rank))
                for one, other in zip(main, main[1:]):
                    turned = {(y, -1 - x) for x, y in shapes[one]}
                    self.assertGreater(len(turned & shapes[other]), 0.97 * len(turned | shapes[other]),
                                       (name, other, rank))

    def test_limits(self):
        """The committed limits: two grains with each gray as often as the others, the grains of the water long and flat,
        and the foot of the dune around its line, in the colors of the sands, clear on both sides."""
        self.assertEqual((128, 144), size_of(GENERATOR.RESOURCES / GENERATOR.LIMITS))
        image, lengths = GENERATOR.limits(), []
        for top in (0, 64):
            grain = image.crop((0, top, 128, top + 64))
            counts = grain.getchannel("R").histogram()
            self.assertEqual({32}, set(counts))
            self.assertEqual({255}, set(grain.getchannel("A").tobytes()))
            red = grain.getchannel("R")
            across = sum(abs(red.getpixel((x, y)) - red.getpixel(((x + 1) % 128, y))) for x in range(128)
                         for y in range(64))
            down = sum(abs(red.getpixel((x, y)) - red.getpixel((x, (y + 1) % 64))) for x in range(128)
                       for y in range(64))
            lengths.append(across / down)
        self.assertLess(lengths[0], 0.6)
        self.assertLess(lengths[0], lengths[1])
        foot = image.crop((0, 128, 128, 144))
        clear = foot.getchannel("A")
        self.assertEqual({0, 255}, set(clear.tobytes()))
        colors = set(GENERATOR.PALETTES["dune"]) | set(GENERATOR.PALETTES["dry-sand"])
        for x in range(128):
            rows = [y for y in range(16) if clear.getpixel((x, y))]
            self.assertTrue(rows and 1 <= rows[0] <= 9 and rows[-1] <= 14, (x, rows))
            self.assertLessEqual({foot.getpixel((x, y))[:3] for y in rows}, colors)

    def test_shore(self):
        """The committed edge of the water: six different frames, water, then the lace around its line, then nothing;
        each goes on from its right edge to its left one, and from a frame to the next, the last to the first too."""
        self.assertEqual((256, 6 * 16), size_of(GENERATOR.RESOURCES / GENERATOR.SHORE))
        strip = GENERATOR.shore()
        frames = [strip.crop((0, 16 * tick, 256, 16 * tick + 16)) for tick in range(6)]
        self.assertEqual(6, len({frame.tobytes() for frame in frames}))
        palette, edges = set(GENERATOR.PALETTES["splash"]), []
        for frame in frames:
            self.assertLessEqual({color[:3] for _, color in frame.getcolors() if color[3]}, palette)
            alpha = [[frame.getpixel((x, y))[3] for y in range(16)] for x in range(256)]
            edges.append([(column + [0]).index(0) for column in alpha])
            # the end of the tiles is hidden, and the thin water lets more and more of the sand through
            self.assertGreaterEqual(min(column[y] for column in alpha for y in range(2, 5)), 190)
            self.assertGreater(sum(column[3] for column in alpha), sum(column[8] for column in alpha))
            jumps = [abs(one - other) for one, other in zip(edges[-1], edges[-1][1:] + edges[-1][:1])]
            self.assertLessEqual(max(jumps), 3)
            self.assertLessEqual(jumps[-1], 1)
            self.assertAlmostEqual(GENERATOR.SHORE_LINE, sum(edges[-1]) / 256 - 1, delta=1)
        steps = [sum(abs(x - y) for x, y in zip(one, other)) / 256 for one, other in zip(edges, edges[1:] + edges[:1])]
        self.assertLessEqual(max(steps), 1.5)
        self.assertLessEqual(steps[-1], 1.5 * max(steps[:-1]))

    def test_waves(self):
        """The committed sheet of the waves: larger strips for larger waves, dark lines, white fronts, and foam that only
        loses pixels with the age; every part continues from its right edge to its left one."""
        self.assertEqual((256, 1072), size_of(GENERATOR.RESOURCES / GENERATOR.WAVES))
        sheet = GENERATOR.waves()
        self.assertEqual((256, 1072), sheet.size)

        def part(top, rows):
            return sheet.crop((0, top, 256, top + rows))

        def drawn(image):
            return sum(alpha > 0 for alpha in image.getchannel("A").tobytes())

        def darkness(image):
            return sum(image.getchannel("A").tobytes())
        lines = [part(size * 24, 24) for size in range(8)]
        fronts = [part(192 + size * 24, 24) for size in range(8)]
        for strips, measure in ((lines, darkness), (fronts, drawn)):
            sizes = [measure(strip) for strip in strips]
            self.assertEqual(sorted(set(sizes)), sizes)
        for strip in lines:
            self.assertLess(max(strip.getchannel("A").tobytes()), 255)
        self.assertGreater(min(sum(strip.getpixel((x, 17))[3] == 255 for x in range(256)) for strip in fronts), 200)
        ages = [part(384 + age * 128, 128).getchannel("A").tobytes() for age in range(5)]
        for fresh, old in zip(ages, ages[1:]):
            self.assertLess(sum(alpha > 0 for alpha in old), sum(alpha > 0 for alpha in fresh))
            self.assertTrue(all(before for before, after in zip(fresh, old) if after))
        swash = [drawn(part(1024 + age * 12, 12)) for age in range(4)]
        self.assertEqual(sorted(set(swash), reverse=True), swash)
        for strip in (*lines, *fronts):
            for rows in range(24):
                step = abs(strip.getpixel((0, rows))[3] - strip.getpixel((255, rows))[3])
                self.assertTrue(step < 255 or rows < 21, rows)

    def test_bends(self):
        """A bend goes from its end to its start without a jump, within its reach."""
        for step, reach in ((8, 100), (32, 250)):
            heights = GENERATOR.bends(GENERATOR.Rng(3), 256, step, reach)
            self.assertEqual(256, len(heights))
            self.assertLessEqual(max(map(abs, heights)), reach)
            jumps = [abs(one - other) for one, other in zip(heights, heights[1:] + heights[:1])]
            self.assertLessEqual(max(jumps), 4 * reach // step)

    def test_preview(self):
        """The review pictures, with the entry into the water there and back, stay out of the resources."""
        with tempfile.TemporaryDirectory() as temp:
            GENERATOR.main(["--preview", temp])
            self.assertEqual(["font.png", "sheet-16.png", "sheet-32.png", "shore.gif", "surfer-dive.gif",
                              "surfer-entry-16.gif", "surfer-entry-32.gif", "surfer-entry.gif", "surfer-paddle-8.gif",
                              "surfer-sheet.png", "surfer-turn.gif", "surfer-walk-8.gif", "tiles-16.png",
                              "tiles-32.png", "transitions-32.png"], sorted(path.name for path in Path(temp).iterdir()))
            frames = [frame.tobytes() for frame in GENERATOR.preview_poses()]
            self.assertEqual((12, frames), (len(frames), frames[::-1]))
            for name, count, size in (("surfer-walk-8", 4, (3 * 48 * 6, 3 * 48 * 6)), ("shore", 6, (1024, 256)),
                                      ("surfer-paddle-8", 8, (3 * 48 * 6, 3 * 48 * 6)),
                                      ("surfer-turn", 16, (48 * 8, 48 * 8)), ("surfer-entry", 22, (130 * 8, 64 * 8))):
                with GENERATOR.Image.open(Path(temp) / f"{name}.gif") as moving:
                    self.assertEqual((count, size), (moving.n_frames, moving.size))

    def test_resources_keep_their_cell(self):
        """The 16 pixel version is never written into the resources, and the refusal says what it needs."""
        error = io.StringIO()
        with contextlib.redirect_stderr(error), self.assertRaises(SystemExit) as refusal:
            GENERATOR.main(["--cell", "16"])
        self.assertEqual(2, refusal.exception.code)
        self.assertIn("--cell 16 needs --output <folder>", error.getvalue())


if __name__ == "__main__":
    unittest.main()
