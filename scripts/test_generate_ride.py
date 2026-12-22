"""Unit tests of game/src/assets/generate-ride.py: python3 -I scripts/test_generate_ride.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import importlib.util
import io
import json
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
SIZES = {"surfer-ride": (23 * 48, 8 * 48), "wake": (8 * 32, 10 * 32), "manoeuvres": (9 * 32, 32),
         "manoeuvres-16": (9 * 16, 16)}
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
    source = (ROOT / "game/src/main/java/com/b3dgs/swellwindow/Facing.java").read_text(encoding="utf-8")
    return [name.lower() for name in re.findall(r"^    ([A-Z_]+)[,;]$", source, re.MULTILINE)]


def cells(name):
    """Return the committed cells of a sheet by their animation and their rank."""
    image, content, found = picture(name), definition(name), {}
    size, columns = content["cellWidth"], content["columns"]
    for animation, entry in content["animations"].items():
        for rank, index in enumerate(entry["frames"]):
            left, top = index % columns * size, index // columns * size
            found[animation, rank] = image.crop((left, top, left + size, top + size))
    return found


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
            (folder / "ride/surfer-ride.json").write_text("{}\n", encoding="utf-8")
            (folder / "ride/manoeuvres.png").unlink()
            (folder / "ride/old.png").write_bytes(b"")
            found = GENERATOR.differences(folder)
            self.assertEqual({"ride/wake.png", "ride/surfer-ride.json", "ride/manoeuvres.png", "ride/old.png"},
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
            pivot = None if name.startswith("manoeuvres") else cell // 2
            self.assertEqual((pivot, pivot), (content.get("pivotX"), content.get("pivotY")), name)

    def test_animations(self):
        """The definition of the surfer has each animation in each direction of the game, with its frames, its duration
        and its loop."""
        self.assertEqual(directions(), list(GENERATOR.DIRECTIONS))
        expected = {f"{name}_{direction}": move for name, move in MOVES.items() for direction in directions()}
        self.assertEqual(expected, {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                                    for name, entry in definition("surfer-ride")["animations"].items()})

    def test_rows(self):
        """A direction has a row of its own, in the order of the game."""
        content = definition("surfer-ride")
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

    def test_inside(self):
        """A pixel out of its cell stops the generator, naming the animation."""
        for sheet, frames in (("surfer", GENERATOR.rider_cells()), ("wake", GENERATOR.wake_cells())):
            with self.assertRaisesRegex(ValueError, f"the {sheet} leaves its cell in "):
                GENERATOR.assembled(frames, 16, 8, sheet)

    def test_colors(self):
        """Every pixel has a color of the surfer, or one of the documented translucent ones; the icons are opaque, in
        the colors of the interface."""
        colors = {(*color, 255) for color in GENERATOR.ASSETS.SURFER_COLORS.values()} | {GENERATOR.CLEAR}
        colors |= {*GENERATOR.ASSETS.SUNK_COLORS.values(), *GENERATOR.EXTRA_COLORS.values()}
        icons = {(*color, 255) for color in GENERATOR.UI.COLORS.values()} | {GENERATOR.CLEAR}
        for name in SIZES:
            image = picture(name)
            allowed = icons if name.startswith("manoeuvres") else colors
            self.assertEqual(set(), {color for _, color in image.getcolors(1 << 20)} - allowed, name)

    def test_person(self):
        """Every pose of every direction shows the hair and the wetsuit, and a part of the deck of the board."""
        for cell, image in cells("surfer-ride").items():
            for letters, least in (("hH", 25), ("nNd", 25), ("cCwW", 30)):
                self.assertGreater(len(places(image, letters)), least, (cell, letters))

    def test_standing(self):
        """Standing, the board is on the pivot, along the way it goes; trimming, a hand is out on each side of it."""
        found = cells("surfer-ride")
        for direction in directions():
            for name in ("ride", "low"):
                for rank in range(2):
                    image, cell = found[f"{name}_{direction}", rank], (name, direction, rank)
                    (left, right), (tail, nose) = ((min(part), max(part)) for part in zip(*seen(image, "k", direction)))
                    self.assertAlmostEqual(0, (left + right) / 2, delta=1.5, msg=cell)
                    self.assertAlmostEqual(-1, (tail + nose) / 2, delta=1.5, msg=cell)
                    self.assertGreater(nose - tail, 27, cell)
                    if name == "ride":
                        hands = [x for x, _ in seen(image, "sS", direction)]
                        self.assertGreater(max(hands), 9, cell)
                        self.assertLess(min(hands), -9, cell)

    def test_leans(self):
        """The body leans over the rail that is in the water, to the right of the way it goes with lean-in and to the
        left with lean-out, and the spray is on the other side."""
        found = cells("surfer-ride")
        for direction in directions():
            for name, side in (("lean-in", 1), ("lean-out", -1)):
                for rank in range(2):
                    image = found[f"{name}_{direction}", rank]
                    for letters, way in (("hH", side), ("uvV", side), ("g", -side)):
                        aside = [x for x, _ in seen(image, letters, direction)]
                        self.assertGreater(sum(aside) / len(aside) * way, 2, (name, direction, rank, letters))

    def test_snap(self):
        """The snap throws its spray up the screen, over the lip, but for the two directions across the wave."""
        found = cells("surfer-ride")
        for direction in directions():
            if direction not in ("up", "down"):
                self.assertLess(middle(places(found[f"top_{direction}", 0], "g"))[1], -5, direction)

    def test_air(self):
        """Off the water the shadow is large, away from the light; on it, it is only the one of the body."""
        found = cells("surfer-ride")
        for direction in directions():
            shadow = places(found[f"air_{direction}", 0], "a")
            self.assertGreater(len(shadow), 2 * len(places(found[f"ride_{direction}", 0], "a")), direction)
            x, y = middle(shadow)
            self.assertGreater(x, 4, direction)
            self.assertGreater(y, 2, direction)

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
        for sheet in ("manoeuvres", "manoeuvres-16"):
            self.assertEqual({name: (1, 1, "once") for name in MANOEUVRES},
                             {name: (len(entry["frames"]), entry["frameDuration"], entry["loop"])
                              for name, entry in definition(sheet)["animations"].items()})
            ink = (*GENERATOR.UI.COLORS[GENERATOR.UI.INK], 255)
            for cell, image in cells(sheet).items():
                edge = {image.getpixel((x, y)) for x in range(image.width) for y in range(image.height)
                        if x in (0, image.width - 1) or y in (0, image.height - 1)}
                self.assertLessEqual(edge, {ink, GENERATOR.CLEAR}, (sheet, cell))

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
