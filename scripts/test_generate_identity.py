"""Unit tests of game/src/assets/generate-identity.py: python3 -I scripts/test_generate_identity.py

They need Pillow, as the generator does: without it they fail with its message."""
import contextlib
import importlib.util
import io
import json
import math
from pathlib import Path
import sys
import tempfile
import unittest
import xml.etree.ElementTree as ElementTree

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_identity", ROOT / "game/src/assets/generate-identity.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

# The sizes the docstring of the generator gives.
SIZES = {GENERATOR.GAME + "title.png": (520, 174), GENERATOR.GAME + "emblem-64.png": (64, 64),
         GENERATOR.GAME + "emblem-48.png": (48, 48), GENERATOR.GAME + "emblem-32.png": (32, 32),
         GENERATOR.GAME + "emblem-16.png": (16, 16), GENERATOR.PACKAGE + "icon.png": (256, 256),
         GENERATOR.IMAGES + "title.png": (444, 142), GENERATOR.IMAGES + "badge.png": (128, 128),
         GENERATOR.IMAGES + "badge-512.png": (512, 512), GENERATOR.IMAGES + "social-preview.png": (1280, 640)}
DENSITIES = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
LAYERS = ("background", "foreground", "monochrome")
ANDROID_NAME = "{http://schemas.android.com/apk/res/android}"


def picture(name):
    """Return a committed image by its path from the root."""
    with GENERATOR.Image.open(ROOT / name) as image:
        return image.convert("RGBA")


def layer(density, name):
    """Return a committed layer of the adaptive icon."""
    return picture(f"{GENERATOR.ANDROID}mipmap-{density}/ic_launcher_{name}.png")


def pixels(image):
    """Return the colors of the pixels of an image, by rows."""
    data = image.convert("RGBA").tobytes()
    return [tuple(data[index:index + 4]) for index in range(0, len(data), 4)]


def colors(*letters):
    """Return the opaque colors of letters of the generator."""
    return {GENERATOR.COLORS[letter] + (255,) for letter in letters}


class GenerateIdentityTest(unittest.TestCase):
    """The files of the identity against what the game, the launchers and the documents expect."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed pixel, a changed icon, a changed text, a missing file and a file too many are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            GENERATOR.write(folder)
            self.assertEqual([], GENERATOR.differences(folder)[1])
            changed = GENERATOR.badge().image()
            changed.putpixel((3, 3), (1, 2, 3, 255))
            GENERATOR.ASSETS.save(changed, folder / "docs/images/badge.png")
            changed.save(folder / GENERATOR.ICO, format="ICO", sizes=[(16, 16)])
            (folder / GENERATOR.ANDROID / "raw/keep.xml").write_text("<resources />\n", encoding="utf-8")
            (folder / GENERATOR.GAME / "title.png").unlink()
            (folder / "docs/images/old.png").write_bytes(b"")
            _, found = GENERATOR.differences(folder)
            self.assertEqual({"docs/images/badge.png", GENERATOR.ICO, GENERATOR.ANDROID + "raw/keep.xml",
                              GENERATOR.GAME + "title.png", "docs/images/old.png"},
                             {line.partition(":")[0] for line in found}, found)
            self.assertEqual(5, len(found), found)

    def test_sizes(self):
        """Every image has its documented size."""
        for name, size in SIZES.items():
            self.assertEqual(size, picture(name).size, name)

    def test_colors(self):
        """Every pixel is transparent or opaque, in a color of the palette."""
        allowed = {color + (255,) for color in GENERATOR.COLORS.values()} | {GENERATOR.CLEAR}
        names = [*SIZES, *(f"{GENERATOR.ANDROID}mipmap-{density}/ic_launcher_{name}.png" for density in DENSITIES
                           for name in LAYERS)]
        for name in names:
            self.assertEqual(set(), set(pixels(picture(name))) - allowed, name)

    def test_emblem(self):
        """At every size the emblem has the red of the board at its left, the white of the lip over the turquoise of the
        wave, the sun, and sand on its four sides."""
        for size in GENERATOR.EMBLEMS:
            image = picture(f"{GENERATOR.GAME}emblem-{size}.png")
            places = {}
            for index, color in enumerate(pixels(image)):
                places.setdefault(color, []).append((index % size, index // size))

            def of(*letters, found=places):
                return [place for color in colors(*letters) for place in found.get(color, [])]
            red, white, face = of("r", "R"), of("w"), of("t", "T")
            self.assertGreater(len(red), size * size * 0.06, size)
            self.assertLess(max(x for x, _ in red), size * 0.35, size)
            self.assertGreater(len(white), size * size * 0.04, size)
            self.assertLess(min(y for _, y in white), min(y for _, y in face), size)
            self.assertGreater(len(face), size * size * 0.1, size)
            self.assertTrue(of("y"), size)
            edge, sides = size // 10 + 1, of("s", "S", "d")
            for name, side in (("left", [x < edge for x, _ in sides]), ("right", [x >= size - edge for x, _ in sides]),
                               ("top", [y < edge for _, y in sides]), ("bottom", [y >= size - edge for _, y in sides])):
                self.assertGreater(sum(side), size * 0.5, f"{size}: {name}")

    def test_layers(self):
        """The layers of the adaptive icon have the size of their density; the background is opaque."""
        for density, size in DENSITIES.items():
            for name in LAYERS:
                self.assertEqual((size, size), layer(density, name).size, f"{density}: {name}")
            self.assertEqual((255, 255), layer(density, "background").getchannel("A").getextrema(), density)

    def test_safe_zone(self):
        """The two layers in front hold everything in the disc of 66 of the 108 units, and fill most of its height."""
        for density, size in DENSITIES.items():
            middle, reach = size / 2, size * 33 / 108
            for name in ("foreground", "monochrome"):
                alpha = layer(density, name).getchannel("A")
                drawn = [(x, y) for y in range(size) for x in range(size) if alpha.getpixel((x, y))]
                far = max(math.hypot(abs(x + 0.5 - middle) + 0.5, abs(y + 0.5 - middle) + 0.5) for x, y in drawn)
                self.assertLessEqual(far, reach + 0.001, f"{density}: {name}")
                high = max(y for _, y in drawn) - min(y for _, y in drawn)
                self.assertGreater(high, reach * 1.6, f"{density}: {name}")

    def test_monochrome(self):
        """The themed layer is one color, and leaves gaps between its parts."""
        for density in DENSITIES:
            image = layer(density, "monochrome")
            self.assertEqual(colors(GENERATOR.INK) | {GENERATOR.CLEAR}, set(pixels(image)), density)

    def test_launcher(self):
        """The adaptive icon names its three layers, and the manifest names the icon."""
        root = ElementTree.parse(ROOT / GENERATOR.ANDROID / "mipmap-anydpi/ic_launcher.xml").getroot()
        self.assertEqual("adaptive-icon", root.tag)
        self.assertEqual({name: f"@mipmap/ic_launcher_{name}" for name in LAYERS},
                         {child.tag: child.get(ANDROID_NAME + "drawable") for child in root})
        manifest = ElementTree.parse(ROOT / "android/src/main/AndroidManifest.xml").getroot()
        self.assertEqual("@mipmap/ic_launcher", manifest.find("application").get(ANDROID_NAME + "icon"))

    def test_windows_icon(self):
        """The icon of Windows holds five sizes, each the drawing of its size, the largest 4 times that of 64."""
        with GENERATOR.Image.open(ROOT / GENERATOR.ICO) as icon:
            self.assertEqual({(size, size) for size in (16, 32, 48, 64, 256)}, icon.ico.sizes())
            for size in GENERATOR.EMBLEMS:
                drawn = icon.ico.getimage((size, size)).convert("RGBA")
                self.assertEqual(picture(f"{GENERATOR.GAME}emblem-{size}.png").tobytes(), drawn.tobytes(), size)
            large = icon.ico.getimage((256, 256)).convert("RGBA")
        self.assertEqual(picture(GENERATOR.PACKAGE + "icon.png").tobytes(), large.tobytes())

    def test_mac_icon(self):
        """The icon of macOS holds the emblem of 32 and of 64 pixels, and the latter enlarged without smoothing."""
        with GENERATOR.Image.open(ROOT / GENERATOR.ICNS) as icon:
            found = {side * scale: icon.icns.getimage((side, side, scale)).convert("RGBA")
                     for side, _, scale in icon.icns.itersizes()}
        self.assertEqual({32, 64, 128, 256, 512, 1024}, set(found))
        self.assertEqual(picture(f"{GENERATOR.GAME}emblem-32.png").tobytes(), found[32].tobytes())
        for size in (64, 128, 256, 512, 1024):
            drawn = GENERATOR.emblem_64().image(size // 64)
            self.assertEqual(drawn.tobytes(), found[size].tobytes(), size)

    def test_provenance(self):
        """Every file has its entry, generated by the script, and every entry its file."""
        named = set()
        for path, start in GENERATOR.PROVENANCES.items():
            content = json.loads((ROOT / path).read_text(encoding="utf-8"))
            for name, entry in content["files"].items():
                self.assertTrue((ROOT / (start + name)).is_file(), start + name)
                self.assertEqual("generated", entry["source"], name)
                self.assertIn(GENERATOR.SCRIPT, entry["tools"], name)
                self.assertEqual("No generative model.", entry["comment"], name)
                named.add(start + name)
        self.assertEqual({*GENERATOR.images(), GENERATOR.ICO, GENERATOR.ICNS, *GENERATOR.TEXTS}, named)


if __name__ == "__main__":
    unittest.main()
