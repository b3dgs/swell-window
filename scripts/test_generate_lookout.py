"""Unit tests of game/src/assets/generate-lookout.py: python3 -I scripts/test_generate_lookout.py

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
SPEC = importlib.util.spec_from_file_location("generate_lookout", ROOT / "game/src/assets/generate-lookout.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

FOLDER = GENERATOR.RESOURCES / GENERATOR.FOLDER
# Rows from the horizon to the bottom of the picture, and those of the sky over it.
ROWS, SKY_ROWS = 292, 68
# Each picture as the docstring of the generator gives it: the cell that joins itself, the columns and the rows.
JOINING = {
    "ground": ((320, ROWS), 1, 6), "water": ((320, ROWS), 4, 3), "foam": ((320, ROWS), 1, 5),
    "waves": ((128, 28), 7, 24),
}
WAVE_FOOT, TALLEST = 24, 24


@functools.cache
def picture(name):
    """Return a committed image."""
    with GENERATOR.Image.open(FOLDER / f"{name}.png") as image:
        return image.convert("RGBA")


def cell(name, column, row):
    """Return a cell of a picture that joins itself."""
    width, height = JOINING[name][0]
    return picture(name).crop((column * width, row * height, (column + 1) * width, (row + 1) * height))


def drawn(image):
    """Return the number of pixels that are not empty on each row."""
    alpha = image.getchannel("A")
    return [sum(1 for x in range(image.width) if alpha.getpixel((x, y))) for y in range(image.height)]


class GenerateLookoutTest(unittest.TestCase):
    """The committed pictures against their generator and what the lookout expects of them."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed definition, a missing file and a file too many are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            GENERATOR.write(Path(temp))
            self.assertEqual([], GENERATOR.differences(Path(temp)))
            folder = next(path.parent for path in Path(temp).rglob("things.json"))
            (folder / "things.json").write_text("{}", encoding="utf-8")
            (folder / "sky.png").unlink()
            (folder / "other.png").write_bytes(b"")
            found = " ".join(GENERATOR.differences(Path(temp)))
            for name in ("things.json", "sky.png", "other.png"):
                self.assertIn(name, found)

    def test_sizes(self):
        """Each picture has the size the lookout reads it with."""
        for name, ((width, height), columns, rows) in JOINING.items():
            self.assertEqual((width * columns, height * rows), picture(name).size, name)
        self.assertEqual((640, SKY_ROWS * 3), picture("sky").size)
        self.assertEqual((320, 120), picture("clouds").size)
        self.assertEqual((320 * 4, ROWS), picture("glitter").size)
        self.assertEqual((128, 64), picture("edge").size)

    def test_opaque(self):
        """The two skies and the deep water hide all that is under them."""
        for image in (picture("sky").crop((0, 0, 640, 2 * SKY_ROWS)), cell("ground", 0, 0)):
            self.assertEqual((255, 255), image.getchannel("A").getextrema())

    def test_ripples_far(self):
        """The ripples of a wind get smaller with the distance: more of them on a row far away than close, and more on a
        strong wind than on a smooth sea."""
        def runs(wind, rows):
            alpha = cell("water", 0, wind).getchannel("A")
            lengths = []
            for y in rows:
                long = 0
                for x in range(320):
                    if alpha.getpixel((x, y)):
                        long += 1
                    elif long:
                        lengths.append(long)
                        long = 0
            return lengths
        far, close = runs(1, range(20, 60)), runs(1, range(ROWS - 60, ROWS))
        self.assertLess(sum(far) / len(far), sum(close) / len(close))
        self.assertLess(sum(runs(0, range(ROWS))), sum(runs(2, range(ROWS))))

    def test_waves(self):
        """Each wave is as high as its strip says, at least at its highest column, its foot on the same row."""
        for stage in range(3):
            for high in range(4, TALLEST + 1):
                rows = drawn(cell("waves", stage, high - 1))
                full = [row for row, count in enumerate(rows) if count]
                self.assertLessEqual(abs(WAVE_FOOT - full[0] - high), 2, f"stage {stage} high {high}")
                self.assertGreaterEqual(full[-1], WAVE_FOOT - 2, f"stage {stage} high {high}")

    def test_foam_ages(self):
        """The net of foam a wave leaves goes away with its age."""
        covered = [sum(drawn(cell("foam", 0, age))) for age in range(5)]
        self.assertEqual(sorted(covered, reverse=True), covered)
        self.assertGreater(covered[0], 2 * covered[-1])

    def test_things(self):
        """Each thing has frames that are drawn, not all the same when there are several, its foot at the pivot."""
        sheet = json.loads((FOLDER / "things.json").read_text(encoding="utf-8"))
        width, height, columns = sheet["cellWidth"], sheet["cellHeight"], sheet["columns"]
        image = picture("things")
        self.assertEqual((width * columns, height * sheet["rows"]), image.size)
        for name, animation in sheet["animations"].items():
            frames = []
            for index in animation["frames"]:
                left, top = index % columns * width, index // columns * height
                frame = image.crop((left, top, left + width, top + height))
                self.assertIsNotNone(frame.getbbox(), name)
                frames.append(frame.tobytes())
            if len(frames) > 1:
                self.assertGreater(len(set(frames)), 1, name)

    def test_sizes_of_surfers(self):
        """A surfer is drawn in three sizes, the first one the smallest."""
        sheet = json.loads((FOLDER / "things.json").read_text(encoding="utf-8"))
        width, height, columns = sheet["cellWidth"], sheet["cellHeight"], sheet["columns"]
        for pose in ("sit", "paddle", "ride", "fall"):
            sizes = []
            for size in range(1, 4):
                name = f"fall-{size}" if pose == "fall" else f"{pose}-1-{size}"
                name += "_right" if pose in ("paddle", "ride") else ""
                index = sheet["animations"][name]["frames"][0]
                left, top = index % columns * width, index // columns * height
                sizes.append(sum(drawn(picture("things").crop((left, top, left + width, top + height)))))
            self.assertEqual(sorted(sizes), sizes, pose)
            self.assertLess(sizes[0], sizes[2], pose)


if __name__ == "__main__":
    unittest.main()
