"""Unit tests of game/src/assets/generate-assets.py: python3 -I scripts/test_generate_assets.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import importlib.util
import io
from pathlib import Path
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
            (folder / GENERATOR.SURFER).unlink()
            found = GENERATOR.differences(folder)
            self.assertEqual(["fonts/provenance.json", GENERATOR.TILES, GENERATOR.SURFER],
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

    def test_tiles(self):
        """At each size: four opaque and different variants a material, in the four to six colors of its palette."""
        for size in GENERATOR.CELLS:
            sheet = GENERATOR.tiles(size)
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
        self.assertEqual((4 * 32, 5 * 32), size_of(GENERATOR.RESOURCES / GENERATOR.TILES))
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            self.assertEqual(0, GENERATOR.main(["--cell", "16", "--output", temp]))
            self.assertEqual((4 * 16, 5 * 16), size_of(folder / GENERATOR.TILES))
            self.assertEqual((6 * 16, 16), size_of(folder / GENERATOR.SURFER))

    def test_surfer(self):
        """The committed surfer and each size: a row of six cells, six different poses on a transparent ground, and
        the same place for the board from the wading to the prone pose."""
        self.assertEqual((6 * 32, 32), size_of(GENERATOR.RESOURCES / GENERATOR.SURFER))
        for size in GENERATOR.CELLS:
            sheet = GENERATOR.surfer(size)
            self.assertEqual((6 * size, size), sheet.size)
            poses = [GENERATOR.cell(sheet, size, index) for index in range(6)]
            self.assertEqual(6, len({pose.tobytes() for pose in poses}))
            for pose in poses:
                self.assertEqual({0, 255}, set(pose.getchannel("A").tobytes()))
            nose = (size * 3 // 8, 0, size * 5 // 8, size // 8)
            self.assertEqual(1, len({pose.crop(nose).tobytes() for pose in poses[2:]}), size)

    def test_preview(self):
        """The review pictures, with the entry into the water there and back, stay out of the resources."""
        with tempfile.TemporaryDirectory() as temp:
            GENERATOR.main(["--preview", temp])
            self.assertEqual(["font.png", "sheet-16.png", "sheet-32.png", "surfer-entry-16.gif", "surfer-entry-32.gif",
                              "tiles-16.png", "tiles-32.png"], sorted(path.name for path in Path(temp).iterdir()))
            for size in GENERATOR.CELLS:
                frames = GENERATOR.preview_entry(size)
                self.assertEqual([frame.tobytes() for frame in frames], [frame.tobytes() for frame in frames[::-1]])
                self.assertEqual(12, len(frames))

    def test_resources_keep_their_cell(self):
        """The 16 pixel version is never written into the resources, and the refusal says what it needs."""
        error = io.StringIO()
        with contextlib.redirect_stderr(error), self.assertRaises(SystemExit) as refusal:
            GENERATOR.main(["--cell", "16"])
        self.assertEqual(2, refusal.exception.code)
        self.assertIn("--cell 16 needs --output <folder>", error.getvalue())


if __name__ == "__main__":
    unittest.main()
