"""Unit tests of game/src/assets/generate-ride.py: python3 -I scripts/test_generate_ride.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import importlib.util
import io
import json
import math
from pathlib import Path
import re
import sys
import tempfile
import unittest

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_ride", ROOT / "game/src/assets/generate-ride.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

# What the docstring of the generator gives: the size of each image, then the animations of the surfer, their frames,
# the seconds of a frame and how they play.
SIZES = {"wake": (8 * 32, 10 * 32), "lineup": (4 * 32, 3 * 32), "bubble": (4 * 96, 6 * 96),
         "manoeuvres": (9 * 32, 32),
         "manoeuvres-16": (9 * 16, 16), "front-surfer": (17 * 96, 6 * 96), "front-face": (3 * 256, 2 * 240),
         "front-lip": (8 * 128, 5 * 48), "front-foam": (4 * 128, 5 * 128), "front-water": (5 * 256, 10 * 64),
         "front-spray": (4 * 96, 6 * 96), "front-tube-104": (4 * 156, 4 * 128), "front-tube-136": (4 * 208, 4 * 160),
         "front-tube-168": (4 * 260, 4 * 192), "front-tube-200": (4 * 312, 4 * 224),
         "front-tube-232": (4 * 364, 4 * 256)}
FRONT = [name for name in SIZES if name.startswith("front-")]
FRONT_MOVES = {"popup": (25, 0.05, "once"), "trim": (2, 0.25, "loop"), "pump": (2, 0.2, "loop"),
               "climb": (2, 0.2, "loop"), "bottom-turn": (3, 0.18, "once"), "top-turn": (3, 0.16, "once"),
               "cutback": (3, 0.25, "once"), "floater": (2, 0.2, "loop"), "tube": (2, 0.25, "loop"),
               "air": (3, 0.3, "once"), "fall": (4, 0.15, "once")}
# The pieces of the wave: their frames, those with a cell for each way first, then the others.
PIECES = {"front-face": ({"soft": 1, "steep": 1, "hollow": 1}, {}),
          "front-lip": ({"crest": 4, "soft": 4, "soft-end": 4, "throw": 4, "throw-end": 4}, {}),
          "front-foam": ({"edge": 4}, {"body": 4, "top": 4, "foot": 4}),
          "front-water": ({"shade": 4}, {"sky-high": 1, "sky-low": 1, "sea": 12, "trough": 12, "flat": 12,
                                         **{f"cloud-{which}": 1 for which in range(1, 5)}}),
          "front-spray": ({"ball": 4, "spray": 4, "trail": 4}, {}),
          **{name: ({"back": 4, "curtain": 4}, {}) for name in FRONT if "tube" in name}}
MOVES = {"sit": (2, 0.8, "loop"), "turn": (2, 0.2, "once"), "popup": (4, 0.1, "once"), "ride": (2, 0.25, "loop"),
         "low": (2, 0.25, "loop"), "lean-in": (2, 0.15, "loop"), "lean-out": (2, 0.15, "loop"),
         "top": (2, 0.15, "once"), "air": (2, 0.2, "once"), "fall": (3, 0.12, "once")}
MANOEUVRES = ("take-off", "bottom-turn", "cutback", "carve", "snap", "floater", "tube", "aerial", "kick-out")


def picture(name):
    """Return a committed image of the ride by its name."""
    with GENERATOR.Image.open(GENERATOR.RESOURCES / f"ride/{name}.png") as image:
        return image.convert("RGBA")


def definition(name):
    """Return a committed definition by its name."""
    return json.loads((GENERATOR.RESOURCES / f"ride/{name}.json").read_text(encoding="utf-8"))


def directions():
    """Return the names of the directions of the game, in their order."""
    source = (ROOT / "game/src/main/java/com/b3dgs/swellwindow/common/Facing.java").read_text(encoding="utf-8")
    return [name.lower() for name in re.findall(r"^    ([A-Z_]+)[,;]$", source, re.MULTILINE)]


def rider():
    """Return the committed definition of the surfer seen from above, whose poses are those of this generator."""
    return json.loads((GENERATOR.RESOURCES / "sprites/rider.json").read_text(encoding="utf-8"))


def cells(name, grid=None):
    """Return the committed cells of a sheet by their animation and their rank, with its own definition or another one."""
    image, content, found = picture(name), definition(grid or name), {}
    width, height, columns = content["cellWidth"], content["cellHeight"], content["columns"]
    for animation, entry in content["animations"].items():
        for rank, index in enumerate(entry["frames"]):
            left, top = index % columns * width, index // columns * height
            found[animation, rank] = image.crop((left, top, left + width, top + height))
    return found


def ridden():
    """Return the frames of the surfer seen from above on its shortboard, by their animation and their rank."""
    return {(f"{name}_{direction}", rank): GENERATOR.ridden(name, direction, rank)
            for name, (count, _, _) in MOVES.items() for direction in directions() for rank in range(count)}


def places(image, letters):
    """Return the pixels of some letters in a cell, from its middle."""
    wanted, half, data = {bytes(GENERATOR.COLORS[letter]) for letter in letters}, image.width // 2, image.tobytes()
    return {(index % image.width - half, index // image.width - half) for index in range(image.width * image.height)
            if data[4 * index:4 * index + 4] in wanted}


def seen(image, letters, direction):
    """Return the pixels of some letters as the surfer has them: how far to its right, how far ahead."""
    ahead, up = GENERATOR.DIRECTIONS[direction]
    return [((x + 0.5) * up + (y + 0.5) * ahead, (x + 0.5) * ahead - (y + 0.5) * up) for x, y in places(image, letters)]


def middle(pixels):
    """Return the center of pixels."""
    return tuple(sum(place[axis] for place in pixels) / len(pixels) + 0.5 for axis in (0, 1))


def apart(one, other):
    """Return how many pixels of two lines of the same length differ by more than a shade of the foam."""
    first, second = one.tobytes(), other.tobytes()
    return sum(max(abs(first[index + part] - second[index + part]) for part in range(4)) > 40
               for index in range(0, len(first), 4))


def seams(one, other, down=False):
    """Return how much the last line of a cell differs from the first one of the cell laid after it, and the most two
    lines beside each other differ inside the first cell."""
    if down:
        one, other = (cell.transpose(GENERATOR.Image.Transpose.TRANSPOSE) for cell in (one, other))
    lines = [one.crop((x, 0, x + 1, one.height)) for x in range(one.width)]
    inside = max(apart(first, second) for first, second in zip(lines, lines[1:]))
    return apart(lines[-1], other.crop((0, 0, 1, other.height))), inside


class GenerateRideTest(unittest.TestCase):
    """The images of the ride against the committed ones, their definitions and the directions of the game."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed pixel, a changed definition, a missing file and a file too many are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            self.assertEqual(0, GENERATOR.main(["--output", temp]))
            self.assertEqual([], GENERATOR.differences(folder))
            changed = GENERATOR.picture("wake").copy()
            changed.putpixel((3, 3), (1, 2, 3, 255))
            GENERATOR.ASSETS.save(changed, folder / "ride/wake.png")
            (folder / "ride/lineup.json").write_text("{}\n", encoding="utf-8")
            (folder / "ride/manoeuvres.png").unlink()
            (folder / "ride/old.png").write_bytes(b"")
            found = GENERATOR.differences(folder)
            self.assertEqual({"ride/wake.png", "ride/lineup.json", "ride/manoeuvres.png", "ride/old.png"},
                             {line.partition(":")[0] for line in found}, found)
            self.assertEqual(4, len(found), found)

    def test_sheets(self):
        """Every image has its documented size, and its definition the grid of its cells, the pivot in their middle."""
        self.assertEqual(set(SIZES), set(GENERATOR.SHEETS))
        for name, size in SIZES.items():
            content = definition(name)
            self.assertEqual(size, picture(name).size, name)
            self.assertEqual(("lionengine.sheet", 1, f"ride/{name}.png"),
                             (content["format"], content["version"], content["image"]), name)
            cell = content["cellWidth"]
            self.assertEqual(size, (cell * content["columns"], content["cellHeight"] * content["rows"]), name)
            pivot = (cell // 2, cell // 2) if name in ("wake", "lineup", "bubble") else (None, None)
            pivot = (48, 64) if name == "front-surfer" else pivot
            self.assertEqual(pivot, (content.get("pivotX"), content.get("pivotY")), name)
            self.assertLessEqual(max(size), 2048, name)

    def test_animations(self):
        """The definition of the surfer seen from above has each animation in each direction of the game, with its frames, its duration
        and its loop."""
        self.assertEqual(directions(), list(GENERATOR.DIRECTIONS))
        expected = {f"{name}_{direction}": move for name, move in MOVES.items() for direction in directions()}
        self.assertEqual(expected, {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                                    for name, entry in rider()["animations"].items()})

    def test_rows(self):
        """A direction has a row of its own, in the order of the game."""
        content = rider()
        for row, direction in enumerate(directions()):
            frames = [frame for name in MOVES for frame in content["animations"][f"{name}_{direction}"]["frames"]]
            self.assertEqual(list(range(row * 23, row * 23 + 23)), frames, direction)

    def test_cells(self):
        """No two animations share a cell, every cell of a sheet is used, none is empty nor like another one."""
        for name in SIZES:
            content, found = definition(name), cells(name)
            frames = [frame for entry in content["animations"].values() for frame in entry["frames"]]
            self.assertEqual(list(range(content["columns"] * content["rows"])), sorted(frames), name)
            self.assertEqual(len(found), len({image.tobytes() for image in found.values()}), name)
            for cell, image in found.items():
                self.assertIsNotNone(image.getbbox(), (name, cell))

    def test_bubbles(self):
        """Each cry has four frames in a loop, over the end of its tail."""
        content, found = definition("bubble"), cells("bubble")
        self.assertEqual(["first", "grumble", "rage", "sorry", "swear", "thanks"], sorted(content["animations"]))
        for name, entry in content["animations"].items():
            self.assertEqual((4, "loop"), (len(entry["frames"]), entry["loop"]), name)
            for rank in range(4):
                left, _, right, bottom = found[name, rank].getbbox()
                self.assertLessEqual(bottom, content["pivotY"], name)
                self.assertTrue(left < content["pivotX"] < right, name)

    def test_inside(self):
        """A pixel out of its cell stops the generator, naming the animation."""
        with self.assertRaisesRegex(ValueError, "the wake leaves its cell in trail-1_right"):
            GENERATOR.assembled(GENERATOR.wake_cells(), 16, 8, "wake")

    def test_colors(self):
        """Every pixel has a color of the surfer, or one of the documented translucent ones; the icons are opaque, in
        the colors of the interface."""
        colors = {(*color, 255) for color in GENERATOR.ASSETS.SURFER_COLORS.values()} | {GENERATOR.CLEAR}
        colors |= {*GENERATOR.ASSETS.SUNK_COLORS.values(), *GENERATOR.EXTRA_COLORS.values()}
        icons = {(*color, 255) for color in GENERATOR.UI.COLORS.values()} | {GENERATOR.CLEAR}
        for name in SIZES:
            image = picture(name)
            allowed = icons if name.startswith("manoeuvres") else colors
            if name in FRONT:
                waves = {*GENERATOR.FRONT_COLORS.values(), GENERATOR.CLEAR}
                allowed = waves | colors if name == "front-surfer" else waves
            self.assertEqual(set(), {color for _, color in image.getcolors(1 << 20)} - allowed, name)

    def test_person(self):
        """Every pose of every direction shows the hair and the wetsuit, and a part of the deck of the board."""
        deck = {(*color, 255) for letter, color in GENERATOR.ASSETS.BOARD_COLORS.items() if letter != "k"}
        for cell, image in ridden().items():
            for letters, least in (("hH", 25), ("nNd", 25)):
                self.assertGreater(len(places(image, letters)), least, (cell, letters))
            self.assertGreater(sum(count for count, color in image.getcolors() if color in deck), 25, cell)

    def test_standing(self):
        """Standing, the board is along the way it goes, its tail 17 pixels behind the pivot; trimming, a hand is out on each
        side of it."""
        found = ridden()
        for direction in directions():
            for name in ("ride", "low"):
                for rank in range(2):
                    image, cell = found[f"{name}_{direction}", rank], (name, direction, rank)
                    (left, right), (tail, nose) = ((min(part), max(part)) for part in zip(*seen(image, "k", direction)))
                    self.assertAlmostEqual(0, (left + right) / 2, delta=1.5, msg=cell)
                    self.assertAlmostEqual(-17, tail, delta=1.5, msg=cell)
                    self.assertGreater(nose - tail, 26, cell)
                    if name == "ride":
                        hands = [x for x, _ in seen(image, "sS", direction)]
                        self.assertGreater(max(hands), 9, cell)
                        self.assertLess(min(hands), -9, cell)

    def test_leans(self):
        """The body leans over the rail that is in the water, to the right of the way it goes with lean-in and to the
        left with lean-out, and the spray is on the other side."""
        found = ridden()
        for direction in directions():
            for name, side in (("lean-in", 1), ("lean-out", -1)):
                for rank in range(2):
                    image = found[f"{name}_{direction}", rank]
                    for letters, way in (("hH", side), ("uvV", side), ("g", -side)):
                        aside = [x for x, _ in seen(image, letters, direction)]
                        self.assertGreater(sum(aside) / len(aside) * way, 2, (name, direction, rank, letters))

    def test_snap(self):
        """The snap throws its spray up the screen, over the lip, but for the two directions across the wave."""
        found = ridden()
        for direction in directions():
            if direction not in ("up", "down"):
                self.assertLess(middle(places(found[f"top_{direction}", 0], "g"))[1], -5, direction)

    def test_air(self):
        """Off the water the shadow is large, away from the light; on it, it is only the one of the body."""
        found = ridden()
        for direction in directions():
            shadow = places(found[f"air_{direction}", 0], "a")
            self.assertGreater(len(shadow), len(places(found[f"ride_{direction}", 0], "a")), direction)
            x, y = middle(shadow)
            self.assertGreater(x, 4, direction)
            self.assertGreater(y, 1.5, direction)

    def test_wake(self):
        """The wake has two pieces of trail a direction and a spray a side, of 4 frames played once."""
        names = [f"trail-{piece}_{direction}" for direction in directions() for piece in (1, 2)]
        names += [f"spray_{side}" for side in ("left", "right", "up", "down")]
        content = definition("wake")["animations"]
        self.assertEqual(names, list(content))
        for name, entry in content.items():
            self.assertEqual((4, 0.08 if name.startswith("spray") else 0.35, "once"),
                             (len(entry["frames"]), entry["frameDuration"], entry["loop"]), name)

    def test_trail(self):
        """The pieces of the trail laid a step apart never overlap, touch when they are fresh, and fade away."""
        found = cells("wake")
        for direction, (ahead, up) in GENERATOR.DIRECTIONS.items():
            step = 12 if ahead and up else 16
            across, down = (step * ((part > 0) - (part < 0)) for part in (ahead, -up))
            fresh = {piece: places(found[f"trail-{piece}_{direction}", 0], "fFgG") for piece in (1, 2)}
            for piece, other in ((1, 2), (2, 1), (1, 1), (2, 2)):
                following = {(x + across, y + down) for x, y in fresh[other]}
                self.assertEqual(set(), fresh[piece] & following, (direction, piece))
                beside = {(x + dx, y + dy) for x, y in fresh[piece] for dx in (-1, 0, 1) for dy in (-1, 0, 1)}
                self.assertGreater(len(beside & following), 6, (direction, piece))
            for piece in (1, 2):
                sizes = [len(places(found[f"trail-{piece}_{direction}", age], "f")) for age in range(4)]
                self.assertEqual(sorted(sizes, reverse=True), sizes, (direction, piece))
                self.assertLess(sizes[3], sizes[0] / 3, (direction, piece))

    def test_trail_opens(self):
        """The trail is wider the older it is, and its end is no straight line."""
        for direction, (ahead, up) in GENERATOR.DIRECTIONS.items():
            for piece in (0, 1):
                wide = []
                for age in range(3):
                    across = [abs((x + 0.5) * up + (y + 0.5) * ahead) for x, y in GENERATOR.trail(direction, piece, age)]
                    wide.append(max(across))
                self.assertEqual(sorted(wide), wide, (direction, piece))
        fresh = GENERATOR.trail("right", 0, 0)
        ends = {min(x for x, row in fresh if row == y) for y in {row for _, row in fresh}}
        self.assertGreater(len(ends), 3)

    def test_spray(self):
        """A spray goes to its side: its drops are farther that way than its first heap."""
        found = cells("wake")
        for side, (right, down) in GENERATOR.SIDES.items():
            far = [x * right + y * down for x, y in
                   (middle(places(found[f"spray_{side}", age], "fFg")) for age in range(4))]
            self.assertEqual(sorted(far), far, side)
            self.assertLess(far[0], 0, side)
            self.assertGreater(far[3], 3, side)

    def test_icons(self):
        """The icons are named after the manoeuvres, drawn on 14 rows of 14 letters, with an outline inside the cell."""
        self.assertEqual(MANOEUVRES, tuple(GENERATOR.MANOEUVRES))
        for name, rows in GENERATOR.MANOEUVRES.items():
            self.assertEqual([14] * 14, [len(row) for row in rows.split()], name)
            # an outline of one pixel: those of two parts never make a block, and the large one has the same pixels
            small = GENERATOR.icon(name, 16)
            ink = {(x, y) for x, y in small.cells if not 0 < x < 15 or not 0 < y < 15
                   or rows.split()[y - 1][x - 1] == "."}
            blocks = [(x, y) for x, y in ink if {(x + 1, y), (x, y + 1), (x + 1, y + 1)} <= ink]
            self.assertEqual([], blocks, name)
            self.assertEqual(small.doubled().cells, GENERATOR.icon(name, 32).cells, name)
        for sheet in ("manoeuvres", "manoeuvres-16"):
            self.assertEqual({name: (1, 1, "once") for name in MANOEUVRES},
                             {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                              for name, entry in definition(sheet)["animations"].items()})
            ink = (*GENERATOR.UI.COLORS[GENERATOR.UI.INK], 255)
            for cell, image in cells(sheet).items():
                edge = {image.getpixel((x, y)) for x in range(image.width) for y in range(image.height)
                        if x in (0, image.width - 1) or y in (0, image.height - 1)}
                self.assertLessEqual(edge, {ink, GENERATOR.CLEAR}, (sheet, cell))

    def test_lineup(self):
        """The marks of the lineup loop, the ring stays round its middle, and the chevrons of a side mirror the other."""
        self.assertEqual({name: (4, 0.2, "loop") for name in ("spot", "peel_left", "peel_right")},
                         {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                          for name, entry in definition("lineup")["animations"].items()})
        for (name, rank), image in cells("lineup").items():
            mark = places(image, "y")
            if name == "spot":
                self.assertTrue(all(8 < math.hypot(x + 0.5, y + 0.5) < 14 for x, y in mark), rank)
            elif name == "peel_left":
                other = places(cells("lineup")["peel_right", rank], "y")
                self.assertEqual({(-1 - x, y) for x, y in mark}, other, rank)

    def test_front_colors(self):
        """The colors of the wave are those of the palettes of the game, or the documented translucent ones."""
        palettes = {color for palette in GENERATOR.ASSETS.PALETTES.values() for color in palette}
        palettes |= {*GENERATOR.ASSETS.FOAM_COLORS, *GENERATOR.UI.EXTRA_COLORS.values(), *GENERATOR.SKY_COLORS}
        for letter, color in GENERATOR.FRONT_COLORS.items():
            if letter in GENERATOR.EXTRA_COLORS:
                self.assertEqual(GENERATOR.EXTRA_COLORS[letter], color, letter)
            else:
                self.assertEqual(255, color[3], letter)
                self.assertIn(color[:3], palettes, letter)

    def test_front_animations(self):
        """The surfer seen from the front has each animation to the right then to the left, and the wave its pieces."""
        expected = {f"{name}_{side}": move for side in ("right", "left") for name, move in FRONT_MOVES.items()}
        self.assertEqual(expected, {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                                    for name, entry in definition("front-surfer")["animations"].items()})
        for sheet, (sided, others) in PIECES.items():
            expected = {f"{name}_{side}": count for name, count in sided.items() for side in ("right", "left")} | others
            self.assertEqual(expected, {name: len(entry["frames"])
                                        for name, entry in definition(sheet)["animations"].items()}, sheet)

    def test_front_person(self):
        """The surfer seen from the front shows its hair and its suit, but the end of its fall, and no board, that has
        sheets of its own; its chest and its face going right, the zip of its back going left."""
        found = cells("front-surfer")
        for (name, rank), image in found.items():
            if name.startswith("fall") and rank > 1:
                continue
            for letters, least in (("hH", 25), ("nNd", 60)):
                self.assertGreater(len(places(image, letters)), least, (name, rank, letters))
            self.assertEqual(0, len(places(image, "cCwW")), (name, rank))
        for rank in range(2):
            right, left = found["trim_right", rank], found["trim_left", rank]
            self.assertGreater(len(places(left, "y")), 5)
            self.assertEqual(0, len(places(right, "y")))
            hair = places(right, "hH")
            low, high = max(y for _, y in hair), min(y for _, y in hair)
            face = [(x, y) for x, y in places(right, "sS") if high <= y <= low and abs(x - middle(hair)[0]) < 9]
            self.assertGreater(middle(face)[0], middle(hair)[0])
            self.assertNotEqual(right.tobytes(), left.transpose(GENERATOR.Image.Transpose.FLIP_LEFT_RIGHT).tobytes())

    def test_front_take_off(self):
        """The take-off lasts as long as the game shows it. The surfer lies on its board, one hand then the other in the
        water, goes up little by little from its arms to its feet, and ends as in trim; its board never jumps."""
        text = GENERATOR.FRONT_TUNING.read_text(encoding="utf-8")
        seconds = float(GENERATOR.re.search(r"POPUP_SECONDS = ([0-9.]+);", text).group(1))
        count, frame, _ = FRONT_MOVES["popup"]
        self.assertAlmostEqual(seconds, count * frame)
        found, boards = cells("front-surfer"), cells("front-board-longboard", "front-board")
        for side in ("right", "left"):
            heads = [middle(places(found[f"popup_{side}", rank], "hH"))[1] for rank in range(count)]
            trim = middle(places(found[f"trim_{side}", 0], "hH"))[1]
            self.assertGreater(min(heads[:12]), trim + 12, side)
            self.assertAlmostEqual(trim, heads[-1], delta=3)
            for before, after in zip(heads, heads[1:]):
                self.assertLess(abs(after - before), 6, (side, heads))
            boxes = [boards[f"popup_{side}", rank].getbbox() for rank in range(count)]
            for before, after in zip(boxes, boxes[1:]):
                self.assertLess(max(abs(one - other) for one, other in zip(before, after)), 9, (side, before, after))
        for near in (-1, 1):
            strokes = {way: [rank for rank in range(count) for kind, *spot in GENERATOR.take_off(rank, near)[3]
                             if kind == "stroke" and spot[1] * way > 0] for way in (-near, near)}
            # the last one is whole, on the side of the camera, once the mist of the change of view has cleared
            self.assertGreaterEqual(len(strokes[near]), 4)
            self.assertGreater(min(strokes[near]), 2)
            self.assertGreater(len(strokes[-near]), 2)
            self.assertLess(max(strokes[near] + strokes[-near]), 12)

    def test_layers(self):
        """The layer of the wetsuit covers its pixels alone."""
        self.assertEqual(("front-surfer-suit",), GENERATOR.FRONT_LAYERS)
        data = picture("front-surfer").tobytes()
        colors = {bytes(GENERATOR.COLORS[letter]) for letter in "Nnd"}
        layer = picture("front-surfer-suit").tobytes()
        self.assertEqual(len(data), len(layer))
        expected = [data[place:place + 4] in colors for place in range(0, len(data), 4)]
        self.assertEqual(expected, [layer[place + 3] == 255 for place in range(0, len(layer), 4)])

    def test_front_boards(self):
        """A sheet for each board of the shop, all with the cells of one definition: those of the surfer, then those with
        fins. Each has the parts of the one seen from above, and no color more but the fins, twice as long."""
        content = definition("front-board")
        self.assertEqual((124, 100, 14, 9, 62, 67), tuple(content[part] for part in (
            "cellWidth", "cellHeight", "columns", "rows", "pivotX", "pivotY")))
        moves = {f"{name}_{side}": move for side in ("right", "left") for name, move in FRONT_MOVES.items()}
        moves |= {f"bottom-turn-fins-{fins}_{side}": FRONT_MOVES["bottom-turn"]
                  for fins in range(1, 5) for side in ("right", "left")}
        self.assertEqual(moves, {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                                 for name, entry in content["animations"].items()})
        self.assertEqual(list(range(14 * 9)), [frame for entry in content["animations"].values()
                                               for frame in entry["frames"]])
        fin = GENERATOR.FRONT_BOARD_COLORS["fin"]
        for name in GENERATOR.ASSETS.SHAPES_OF_BOARD:
            sheet = picture(f"front-board-{name}")
            self.assertEqual((14 * 124, 9 * 100), sheet.size, name)
            with GENERATOR.Image.open(GENERATOR.RESOURCES / f"sprites/board-{name}.png") as image:
                above = {color for _, color in image.convert("RGBA").getcolors()}
            parts = {color for _, color in sheet.getcolors()} - {fin}
            foam = {(*GENERATOR.ASSETS.SURFER_COLORS[letter], 255) for letter in "fF"}
            solid = {color for color in above if color[3] == 255} - foam
            self.assertEqual(solid, {color for color in parts if color[3] == 255}, name)
            self.assertAlmostEqual(2 * GENERATOR.ASSETS.board_length(name), GENERATOR.front_length(name), delta=1.5)
            found = cells(f"front-board-{name}", "front-board")
            for (animation, rank), image in found.items():
                self.assertIsNotNone(image.getbbox(), (name, animation, rank))
            shown = [sum(image.tobytes()[place:place + 4] == bytes(fin) for (animation, _), image in found.items()
                         if animation == f"bottom-turn-fins-{fins}_right" for place in range(0, 124 * 100 * 4, 4))
                     for fins in range(1, 5)]
            self.assertEqual(sorted(set(shown)), shown, name)
            self.assertGreater(shown[0], 5, name)

    def test_front_size(self):
        """In trim the surfer and its board are 32 to 48 pixels tall, 64 to 96 in the frame, twice as large."""
        for side in ("right", "left"):
            box = GENERATOR.mounted("trim", 0, side).getchannel("A").point(lambda alpha: 255 * (alpha == 255)).getbbox()
            rows = range(box[1], box[3])
            self.assertTrue(32 <= max(rows) - min(rows) + 1 <= 52, (side, min(rows), max(rows)))

    def test_front_lean(self):
        """The nose of the board is higher than its tail in climb and in the air, and lower in pump."""
        found, columns = cells("front-board-shortboard", "front-board"), range(124)
        for side, way in (("right", 1), ("left", -1)):
            for name, up in (("climb", 1), ("air", 1), ("pump", -1)):
                alpha = found[f"{name}_{side}", 0].getchannel("A").load()
                board = [(x - 62, y) for x in columns for y in range(100) if alpha[x, y] == 255]
                ahead = [y for x, y in board if x * way > 12]
                behind = [y for x, y in board if x * way < -12]
                self.assertGreater((sum(behind) / len(behind) - sum(ahead) / len(ahead)) * up, 6, (name, side))

    def test_front_opaque(self):
        """The wall, the white water, the sea, the sky and the flat water let nothing through."""
        for sheet, names in (("front-face", ("soft_right", "steep_left", "hollow_right")), ("front-foam", ("body",)),
                             ("front-water", ("sky-high", "sky-low", "sea", "trough", "flat"))):
            for (name, rank), image in cells(sheet).items():
                if name in names:
                    self.assertEqual((255, 255), image.getchannel("A").getextrema(), (name, rank))

    def test_front_joins(self):
        """The pieces join themselves along the wave, those of the foam up and down too: the line where two of them meet
        is about as little seen as the lines inside."""
        joined = {"front-face": ("soft", "steep", "hollow"), "front-lip": ("crest", "soft", "throw"),
                  "front-foam": ("body", "top", "foot"), "front-spray": ("trail",),
                  "front-water": ("sky-high", "sky-low", "sea", "trough", "flat", "shade")}
        for sheet, names in joined.items():
            for (name, rank), image in cells(sheet).items():
                if name.partition("_")[0] in names:
                    seam, inside = seams(image, image)
                    self.assertLessEqual(seam, inside * 1.25, (sheet, name, rank))
        for (name, rank), image in cells("front-foam").items():
            if name in ("body", "edge_right", "edge_left"):
                seam, inside = seams(image, image, down=True)
                self.assertLessEqual(seam, inside * 1.25, (name, rank))

    def test_front_water(self):
        """The water of the view from the front goes on by little in each of its 12 frames, the last and the first too; the sky
        lightens by bands to the horizon."""
        found, frames = cells("front-water"), definition("front-water")["animations"]
        for name in ("sea", "trough", "flat"):
            self.assertEqual((12, 0.1), (len(frames[name]["frames"]), frames[name]["frameDuration"]))
            shown = [found[name, rank].tobytes() for rank in range(12)]
            changes = [sum(one[place:place + 4] != other[place:place + 4] for place in range(0, len(one), 4))
                       for one, other in zip(shown, shown[1:] + shown[:1])]
            self.assertGreater(min(changes), 0, name)
            self.assertLess(max(changes), 256 * 64 * 0.12, name)
            self.assertLessEqual(changes[-1], 1.5 * max(changes[:-1]), name)
        sky = found["sky-low", 0].convert("L")
        light = [sum(sky.crop((0, y, 256, y + 16)).tobytes()) for y in range(0, 64, 16)]
        self.assertEqual(sorted(set(light)), light)
        self.assertEqual(4, len(sky.getcolors()))

    def test_front_face_foot(self):
        """No wedge of the darkest tone hangs in the face over its foot, but the streaks, a pixel or two wide."""
        dark = GENERATOR.FRONT_COLORS["b"]
        for name in ("soft", "steep", "hollow"):
            image = cells("front-face")[f"{name}_right", 0].crop((0, 0, 256, 240))
            for y in range(240):
                line = "".join("b" if image.getpixel((x, y)) == dark else "." for x in range(256))
                self.assertNotIn("b" * 8, line, (name, y))

    def test_front_lip_ends(self):
        """The piece that ends a lip joins the lip before it, on the side of the foam, and is thin at its end."""
        found = cells("front-lip")
        for name in ("soft", "throw"):
            for rank in range(4):
                for side in ("right", "left"):
                    lip, end = found[f"{name}_{side}", rank], found[f"{name}-end_{side}", rank]
                    before, after = (lip, end) if side == "right" else (end, lip)
                    seam, inside = seams(before, after)
                    self.assertLessEqual(seam, inside * 1.25, (name, side, rank))
                whole, last = (sum(image.getchannel("A").crop((112, 0, 128, 48)).tobytes()) for image in
                               (found[f"{name}_right", rank], found[f"{name}-end_right", rank]))
                self.assertLess(last, whole * 0.6, (name, rank))

    def test_front_edge(self):
        """The edge of the foam is white water behind its line and open ahead, on the side the surfer goes to."""
        for side, behind, ahead in (("right", (0, 56), (112, 128)), ("left", (72, 128), (0, 16))):
            for rank in range(4):
                alpha = cells("front-foam")[f"edge_{side}", rank].getchannel("A")
                self.assertEqual((255, 255), alpha.crop((behind[0], 0, behind[1], 128)).getextrema(), (side, rank))
                self.assertEqual((0, 0), alpha.crop((ahead[0], 0, ahead[1], 128)).getextrema(), (side, rank))

    def test_front_tube(self):
        """The curtain of a tube leaves its opening free, where the back of the tube is dark."""
        dark = {bytes(GENERATOR.FRONT_COLORS[letter]) for letter in "Dbo"}
        for wall in GENERATOR.TUBE_WALLS:
            found, place = cells(f"front-tube-{wall}"), (GENERATOR.tube_left(wall) + wall // 8, 16 + wall * 9 // 16)
            for rank in range(4):
                self.assertEqual(0, found["curtain_right", rank].getpixel(place)[3], (wall, rank))
                self.assertIn(bytes(found["back_right", rank].getpixel(place)), dark, (wall, rank))

    def test_front_heights(self):
        """A larger wave has a higher wall, up to the tallest one, and each tube has the wall of a half meter."""
        heights = [GENERATOR.wall_height(meters / 10) for meters in range(5, 31)]
        self.assertEqual(sorted(set(heights)), heights)
        self.assertEqual(GENERATOR.TUBE_WALLS, tuple(GENERATOR.wall_height(half / 2) for half in range(2, 7)))
        self.assertEqual(232, GENERATOR.wall_height(6))

    def test_preview_front(self):
        """The review pictures of the view from the front are written, the mocks at the size of the frame."""
        with tempfile.TemporaryDirectory() as temp:
            self.assertEqual(0, GENERATOR.main(["--preview-front", temp]))
            names = sorted(path.stem for path in Path(temp).iterdir())
            mocks = [f"mock-{name}" for name in ("fall", "small", "top", "trim", "tube")]
            self.assertEqual(["compare", *mocks, "sheet"], names)
            for name in mocks:
                with GENERATOR.Image.open(Path(temp) / f"{name}.png") as image:
                    self.assertEqual((1280, 720), image.size, name)

    def test_preview(self):
        """The review pictures are written, and nothing else."""
        with tempfile.TemporaryDirectory() as temp:
            self.assertEqual(0, GENERATOR.main(["--preview", temp]))
            names = sorted(path.name for path in Path(temp).iterdir())
            self.assertEqual(["icons.png", "on-wave.png", "sheet.png"], names)

    def test_provenance(self):
        """Every file has its entry, generated by the script, and every entry its file."""
        content = json.loads((GENERATOR.RESOURCES / GENERATOR.PROVENANCE).read_text(encoding="utf-8"))
        self.assertEqual({name.rpartition("/")[2] for name in GENERATOR.OUTPUTS}, set(content["files"]))
        for name, entry in content["files"].items():
            self.assertTrue((GENERATOR.RESOURCES / "ride" / name).is_file(), name)
            self.assertEqual(("generated", "GPL-3.0-or-later"), (entry["source"], entry["license"]), name)
            self.assertIn(GENERATOR.SCRIPT, entry["tools"], name)


if __name__ == "__main__":
    unittest.main()
