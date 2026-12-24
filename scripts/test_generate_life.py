"""Unit tests of game/src/assets/generate-life.py: python3 -I scripts/test_generate_life.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import functools
import importlib.util
import io
import json
from pathlib import Path
import sys
import tempfile
import unittest

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_life", ROOT / "game/src/assets/generate-life.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

WAYS = ("right", "up_right", "up", "up_left", "left", "down_left", "down", "down_right")
# Each sheet as the docstring of the generator gives it: the cell, the columns and the rows, then for each animation the
# frames it plays, its cells and how it plays, and the directions its name ends with.
SHEETS = {
    "gulls": ((48, 48), (26, 8), {
        "stand": (4, 3, "loop"), "walk": (4, 4, "loop"), "peck": (3, 3, "once"), "takeoff": (4, 4, "once"),
        "fly": (4, 4, "loop"), "glide": (2, 2, "loop"), "shadow-fly": (4, 4, "loop"), "shadow-glide": (2, 2, "loop"),
    }, WAYS),
    "birds": ((24, 24), (16, 8), {
        "fly": (4, 4, "loop"), "shadow": (4, 4, "loop"), "dark-fly": (4, 4, "loop"), "dark-shadow": (4, 4, "loop"),
    }, WAYS),
    "dolphin": ((96, 48), (10, 2), {"surface": (8, 8, "once"), "fin": (2, 2, "loop")}, ("right", "left")),
    "wood": ((72, 40), (2, 4), {f"wood-{index}": (1, 1, "once") for index in range(1, 8)}, ()),
    "weed": ((32, 24), (4, 2), {name: (1, 1, "once") for name in (
        "kelp", "green", "red", "scraps", "wrack-1", "wrack-2", "wrack-3")}, ()),
    "wind-streaks": ((48, 48), (9, 8), {f"streak-{size}": (3, 3, "once") for size in (1, 2, 3)},
                     tuple(str(turn) for turn in range(8))),
    "wind-caps": ((32, 32), (8, 8), {f"cap-{kind}": (4, 4, "once") for kind in (1, 2)}, WAYS),
    "wind-spray": ((80, 80), (8, 5), {f"spray-{size}": (4, 4, "once") for size in (1, 2)},
                   tuple(str(lean) for lean in range(5))),
    "air-rain": ((32, 32), (9, 4), {f"rain-{size}_{lean}": (1, 1, "once") for size in (1, 2, 3) for lean in range(9)}
                 | {"ring": (3, 3, "once"), "fleck": (2, 2, "once"), "veil": (1, 1, "once")}, ()),
    "air-sand": ((48, 48), (6, 8), {f"sand-{size}": (3, 3, "once") for size in (1, 2)},
                 tuple(str(turn) for turn in range(8))),
}
# The length of each piece of wood without its shadow, in pixels, and how far from it the drawing may be.
WOOD_LENGTHS, WOOD_MARGIN = (8, 12, 20, 32, 32, 48, 64), 4
# What fills its cell from side to side, and the sheet whose drops and marks are a few pixels only.
FULL, SMALL = ("veil",), "air-rain"
WRACK = ("wrack-1", "wrack-2", "wrack-3")
SHADOW = GENERATOR.COLORS[GENERATOR.SHADE]


@functools.cache
def picture(name):
    """Return a committed image."""
    with GENERATOR.Image.open(ROOT / GENERATOR.LIFE / f"{name}.png") as image:
        return image.convert("RGBA")


@functools.cache
def definition(name):
    """Return a committed definition."""
    return json.loads((ROOT / GENERATOR.LIFE / f"{name}.json").read_text(encoding="utf-8"))


def cell(name, index):
    """Return the drawn pixels of a cell: their colors by place."""
    sheet = definition(name)
    width, height = sheet["cellWidth"], sheet["cellHeight"]
    left, top = index % sheet["columns"] * width, index // sheet["columns"] * height
    image = picture(name)
    colors = {(x, y): image.getpixel((left + x, top + y)) for y in range(height) for x in range(width)}
    return {place: color for place, color in colors.items() if color[3]}


def frames(name, animation):
    """Return the drawn pixels of each frame of an animation."""
    return [cell(name, index) for index in definition(name)["animations"][animation]["frames"]]


def size(pixels):
    """Return the width and the height of drawn pixels."""
    columns, rows = [x for x, _ in pixels], [y for _, y in pixels]
    return max(columns) - min(columns) + 1, max(rows) - min(rows) + 1


def body(pixels):
    """Return the pixels that are not a shadow."""
    return {place for place, color in pixels.items() if color != SHADOW}


class GenerateLifeTest(unittest.TestCase):
    """The committed sheets against their generator and what the scene expects of them."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed pixel, a changed definition, a missing file and a file too many are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            GENERATOR.write(Path(temp))
            self.assertEqual([], GENERATOR.differences(Path(temp))[1])
            folder = Path(temp) / GENERATOR.LIFE
            changed = picture("birds").copy()
            changed.putpixel((3, 3), (1, 2, 3, 255))
            GENERATOR.ASSETS.save(changed, folder / "birds.png")
            (folder / "gulls.json").write_text("{}\n", encoding="utf-8")
            (folder / "wood.png").unlink()
            (folder / "old.png").write_bytes(b"")
            _, found = GENERATOR.differences(Path(temp))
            self.assertEqual(["birds.png", "gulls.json", "old.png", "wood.png"],
                             sorted(line.partition(":")[0] for line in found), found)

    def test_sheets(self):
        """Every sheet has its size, its grid, its pivot, and its animations with their frames."""
        for name, ((width, height), (columns, rows), animations, ways) in SHEETS.items():
            sheet = definition(name)
            with self.subTest(name):
                self.assertEqual((width * columns, height * rows), picture(name).size)
                self.assertEqual((width, height, columns, rows, width // 2, height // 2), tuple(
                    sheet[key] for key in ("cellWidth", "cellHeight", "columns", "rows", "pivotX", "pivotY")))
                self.assertEqual(f"life/{name}.png", sheet["image"])
                expected = {f"{animation}_{way}" if way else animation: play
                            for animation, play in animations.items() for way in ways or ("",)}
                self.assertEqual(expected, {key: (len(entry["frames"]), len(set(entry["frames"])), entry["loop"])
                                            for key, entry in sheet["animations"].items()})
                for entry in sheet["animations"].values():
                    seconds = entry.get("frameDurations", [entry["frameDuration"]] * len(entry["frames"]))
                    self.assertEqual(len(entry["frames"]), len(seconds))
                    self.assertTrue(all(0.05 <= value <= 2.0 for value in seconds))

    def test_cells(self):
        """Every cell belongs to one animation and has pixels; only the wrack line and the veil touch the sides of theirs, and
        only the drops of the rain and their marks are tiny."""
        for name in SHEETS:
            sheet = definition(name)
            used = [index for entry in sheet["animations"].values() for index in set(entry["frames"])]
            self.assertEqual(sorted(used), list(range(len(used))), name)
            wrack = {index for piece in WRACK + FULL for index in sheet["animations"].get(piece, {"frames": ()})["frames"]}
            for index in used:
                pixels = cell(name, index)
                with self.subTest(sheet=name, cell=index):
                    self.assertGreater(len(pixels), 1 if name == SMALL else 10)
                    if index not in wrack:
                        self.assertTrue(all(0 < x < sheet["cellWidth"] - 1 and 0 < y < sheet["cellHeight"] - 1
                                            for x, y in pixels))

    def test_colors(self):
        """Every pixel has a color of the generator; those that let the ground through are the documented ones."""
        for name in SHEETS:
            image = picture(name)
            found = {color for _, color in image.getcolors(image.width * image.height) if color[3]}
            self.assertEqual(set(), found - set(GENERATOR.COLORS.values()), name)
            self.assertEqual(set(), {color for color in found if color[3] < 255} - set(GENERATOR.CLEAR_COLORS.values()))

    def test_gull_sizes(self):
        """A gull is 14 to 20 pixels long on its feet, with its outline and its bill, and 24 to 30 wide in a glide."""
        for animation, low, high in (("stand_right", 14, 20), ("stand_left", 14, 20)):
            for pixels in frames("gulls", animation):
                self.assertTrue(low <= size(body(pixels))[0] <= high, size(body(pixels)))
        for animation in ("glide_right", "glide_left"):
            for pixels in frames("gulls", animation):
                self.assertTrue(24 <= size(pixels)[1] <= 30, size(pixels))

    def assert_shadows(self, sheet, flight, shadow):
        """Each frame of a flight has no shadow in its cell, and a shadow of its shape at the same rank."""
        birds, shades = frames(sheet, flight), frames(sheet, shadow)
        self.assertEqual(len(birds), len(shades), shadow)
        for bird, shade in zip(birds, shades):
            self.assertEqual(set(bird), body(bird))
            self.assertEqual((set(bird), {SHADOW}), (set(shade), set(shade.values())))

    def test_bird_shadows(self):
        """The shadow of a bird of the sea beats its wings with it."""
        for way in WAYS:
            for start in ("", "dark-"):
                self.assert_shadows("birds", f"{start}fly_{way}", f"{start}shadow_{way}")

    def test_gull_shadows(self):
        """A flying gull has no shadow in its cell, its shadow has its shape, and that of a take-off goes away."""
        for way in WAYS:
            for name in ("fly", "glide"):
                self.assert_shadows("gulls", f"{name}_{way}", f"shadow-{name}_{way}")
            shown = [len(pixels) - len(body(pixels)) for pixels in frames("gulls", f"takeoff_{way}")]
            self.assertEqual(sorted(shown[:3]), shown[:3], way)
            last = frames("gulls", f"takeoff_{way}")[-1]
            self.assertTrue({(x + 9, y + 5) for x, y in body(last)} <= set(last), way)

    def test_birds(self):
        """The two kinds are 12 to 18 pixels across, one far lighter than the other."""
        light = []
        for start in ("", "dark-"):
            pixels = frames("birds", f"{start}fly_right")[2]
            self.assertTrue(12 <= size(pixels)[1] <= 18, size(pixels))
            light.append(sum(sum(color[:3]) for color in pixels.values()) / len(pixels))
        self.assertGreater(light[0], 2 * light[1])

    def test_dolphin(self):
        """The body comes out of the water, then goes back under it: first and last nothing of it is opaque."""
        skin = {GENERATOR.COLORS[letter] for letter in "gGD"}
        for way in ("right", "left"):
            shown = [sum(color in skin for color in pixels.values()) for pixels in frames("dolphin", f"surface_{way}")]
            self.assertEqual([0, 0, 0], [shown[0], *shown[-2:]], way)
            self.assertIn(shown.index(max(shown)), (2, 3), way)
            self.assertTrue(all(shown[1:6]), way)

    def test_wood(self):
        """The pieces have their lengths, and no two of them are alike."""
        shapes = set()
        for index, length in enumerate(WOOD_LENGTHS):
            pixels = body(frames("wood", f"wood-{index + 1}")[0])
            self.assertLessEqual(abs(size(pixels)[0] - length), WOOD_MARGIN, f"wood-{index + 1}: {size(pixels)}")
            shapes.add(frozenset(pixels))
        self.assertEqual(len(WOOD_LENGTHS), len(shapes))

    def test_wind_streaks(self):
        """A streak lies along its turn and grows with its size; a cat's paw is small and across the wind."""
        for turn, (wide, high) in {"0": (1, 0), "4": (0, 1)}.items():
            for name, length in (("streak-2", 20), ("streak-3", 34)):
                across, down = size(frames("wind-streaks", f"{name}_{turn}")[1])
                self.assertLessEqual(abs(across * wide + down * high - length), 6, f"{name}_{turn}")
                self.assertLess(across * high + down * wide, 11, f"{name}_{turn}")
            self.assertLessEqual(max(size(frames("wind-streaks", f"streak-1_{turn}")[1])), 16)

    def test_wind_caps(self):
        """A white cap comes, is whole and ends in flecks that let the water through; its foam trails behind it."""
        white = GENERATOR.COLORS["w"]
        for way in WAYS:
            for kind in (1, 2):
                cells = frames("wind-caps", f"cap-{kind}_{way}")
                shown = [sum(color == white for color in pixels.values()) for pixels in cells]
                self.assertLess(shown[0], shown[1], way)
                self.assertEqual(0, shown[3], way)
        for way, sign in (("down", 1), ("up", -1)):
            pixels = frames("wind-caps", f"cap-1_{way}")[2]
            rows = {part: [y for (_, y), color in pixels.items() if (color == white) == part] for part in (True, False)}
            self.assertGreater(sign * sum(rows[True]) / len(rows[True]), sign * sum(rows[False]) / len(rows[False]), way)

    def test_wind_spray(self):
        """The spray goes up from the top of the wave, at the middle of its cell, longer when larger, and leans."""
        middle = 40
        for lean in range(5):
            reach = []
            for kind in (1, 2):
                pixels = frames("wind-spray", f"spray-{kind}_{lean}")[1]
                self.assertTrue(all(y <= middle + 2 for _, y in pixels))
                self.assertTrue(all(color[3] < 255 for color in pixels.values()))
                reach.append(middle - min(y for _, y in pixels))
            self.assertLess(reach[0] + 6, reach[1], lean)
            top = [x for x, y in pixels if y < middle - reach[1] // 2]
            aside = sum(top) / len(top) - middle
            self.assertTrue(abs(aside) < 3 if lean == 2 else aside * (lean - 2) > 4, f"{lean}: {aside}")

    def test_rain(self):
        """A drop is one pixel wide, longer when larger, brightest at its head at the bottom, and leans by its lean."""
        middle = 16
        for lean in range(9):
            lengths = []
            for kind in (1, 2, 3):
                pixels = frames("air-rain", f"rain-{kind}_{lean}")[0]
                lengths.append(len(pixels))
                head, tail = max(pixels, key=lambda place: place[1]), min(pixels, key=lambda place: place[1])
                self.assertGreater(pixels[head][3], pixels[tail][3], lean)
                self.assertTrue(head[0] == tail[0] if lean == 4 else (head[0] - tail[0]) * (lean - 4) > 0, lean)
                self.assertTrue(tail[1] < middle <= head[1], lean)
            self.assertEqual(sorted(set(lengths)), lengths, lean)
        rings = [size(pixels)[0] for pixels in frames("air-rain", "ring")]
        self.assertEqual(sorted(set(rings)), rings)
        self.assertEqual({(255, 255, 255, 255)}, set(frames("air-rain", "veil")[0].values()))

    def test_sand(self):
        """A wisp lies along its turn, grows with its size, and lets the sand through everywhere."""
        for turn, (wide, high) in {"0": (1, 0), "4": (0, 1)}.items():
            for name, length in (("sand-1", 20), ("sand-2", 36)):
                pixels = frames("air-sand", f"{name}_{turn}")[1]
                across, down = size(pixels)
                self.assertLessEqual(abs(across * wide + down * high - length), 6, f"{name}_{turn}")
                self.assertLess(across * high + down * wide, 14, f"{name}_{turn}")
                self.assertTrue(all(color[3] < 200 for color in pixels.values()))

    def test_wrack_chains(self):
        """The right side of a piece meets the left one of every piece, and the sand shows through each of them."""
        pieces = [frames("weed", name)[0] for name in WRACK]
        for left in pieces:
            self.assertLess(len(left), 32 * 24 // 3)
            for right in pieces:
                ends = {y for x, y in body(left) if x == 31}
                self.assertTrue(ends)
                self.assertEqual(ends, {y for x, y in body(right) if x == 0})

    def test_provenance(self):
        """Every file has its entry, generated by the script, and every entry its file."""
        content = json.loads((ROOT / GENERATOR.LIFE / "provenance.json").read_text(encoding="utf-8"))
        self.assertEqual({f"{name}{suffix}" for name in SHEETS for suffix in (".json", ".png")}, set(content["files"]))
        for entry in content["files"].values():
            self.assertEqual(("generated", "No generative model."), (entry["source"], entry["comment"]))
            self.assertIn(GENERATOR.SCRIPT, entry["tools"])


if __name__ == "__main__":
    unittest.main()
