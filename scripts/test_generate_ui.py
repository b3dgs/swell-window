"""Unit tests of game/src/assets/generate-ui.py: python3 -I scripts/test_generate_ui.py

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
SPEC = importlib.util.spec_from_file_location("generate_ui", ROOT / "game/src/assets/generate-ui.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

# The sizes the docstring of the generator gives.
SHEET_SIZES = {"icons-16": (128, 160), "icons-32": (256, 320), "days": (368, 700), "tabs": (1216, 96),
               "boards": (1152, 1296), "gear": (1536, 1140), "gear-large": (1536, 532),
               "clock": (480, 160), "clock-hands": (1920, 1024),
               "rings": (1080, 1080), "compass": (544, 136), "compass-marks": (1024, 512)}
FRAME_SIZES = {"panel": (24, 8), "panel-inset": (12, 4), "panel-selected": (12, 4), "title-bar": (16, 6),
               "button": (12, 4), "button-focused": (12, 4), "button-pressed": (12, 4), "button-disabled": (12, 4),
               "focus": (16, 6), "owned": (16, 6)}
HOLLOW = ("focus", "owned")
# The sheets the game draws at scale 1: their pixels are already twice as large, as those of the texts and the frames.
# It draws the others at scale 2.
DOUBLED = ("icons-32", "days", "tabs", "boards", "gear", "rings", "compass", "compass-marks")
# The icons by the number of their cell, from 0: the screens read them, so a new one goes at the end.
ICON_CELLS = """
swell-height swell-period air-temperature water-temperature tide-high tide-low tide-rising tide-falling
arrow-north arrow-north-east arrow-east arrow-south-east arrow-south arrow-south-west arrow-west
arrow-north-west wind-glassy wind-light wind-moderate wind-strong wind-offshore wind-cross-shore wind-onshore
tide-coefficient slot-dawn slot-morning slot-afternoon slot-evening rating-full rating-empty
forecast-uncertain chosen level endurance form money leave-days height weight previous character calendar
equipment day-free day-leave day-work day-blocked next
warning tide-level energy dive bail paddle leave swell-direction
session rating log record waves ride-length ride-time water-time wave-average manoeuvre
wave-largest sky sound language pause timing
breath clock stopwatch wind wave compass look
""".split()


def picture(name):
    """Return a committed image of the interface."""
    with GENERATOR.Image.open(GENERATOR.RESOURCES / GENERATOR.FOLDER / f"{name}.png") as image:
        return image.convert("RGBA")


def grown(image):
    """Tells if a picture is made of pixels twice as large, on an even grid."""
    half = image.resize((image.width // 2, image.height // 2), GENERATOR.Image.Resampling.NEAREST)
    return half.resize(image.size, GENERATOR.Image.Resampling.NEAREST).tobytes() == image.tobytes()


def drawn_places(image, scale=1):
    """The places of the pixels that are not empty, at a scale."""
    width = image.width
    return {(index % width // scale, index // width // scale)
            for index, color in enumerate(pixels(image)) if color != GENERATOR.CLEAR}


def outline_of(rows):
    """The places of the pixels of ink added around a drawing."""
    canvas = GENERATOR.Canvas(len(rows[0]) + 2, len(rows) + 2)
    canvas.stamp(rows, 1, 1)
    own = set(canvas.cells)
    canvas.outline()
    return set(canvas.cells) - own


def pixels(image):
    """Return the colors of the pixels of an image, by rows."""
    data = image.convert("RGBA").tobytes()
    return [tuple(data[index:index + 4]) for index in range(0, len(data), 4)]


def cells(name):
    """Return the cells of a sheet by name, as its definition file cuts it."""
    path = GENERATOR.RESOURCES / GENERATOR.FOLDER / f"{name}.json"
    content, image = json.loads(path.read_text(encoding="utf-8")), picture(name)
    width, height, columns = content["cellWidth"], content["cellHeight"], content["columns"]
    result = {}
    for cell, animation in content["animations"].items():
        (index,) = animation["frames"]
        left, top = index % columns * width, index // columns * height
        result[cell] = image.crop((left, top, left + width, top + height))
    return result


class GenerateUiTest(unittest.TestCase):
    """The images of the interface against their layout and the rules of the engine."""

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
            GENERATOR.write(folder)
            self.assertEqual([], GENERATOR.differences(folder))
            changed = GENERATOR.canvas_of("panel").image()
            changed.putpixel((3, 3), (1, 2, 3, 255))
            GENERATOR.ASSETS.save(changed, folder / "ui/panel.png")
            (folder / "ui/days.json").write_text("{}\n", encoding="utf-8")
            (folder / "ui/tabs.png").unlink()
            (folder / "ui/old.png").write_bytes(b"")
            found = GENERATOR.differences(folder)
            self.assertEqual(["ui/days.json", "ui/panel.png", "ui/tabs.png", "ui/old.png"],
                             [line.partition(":")[0] for line in found], found)

    def test_sheets(self):
        """Each sheet has its documented size, and its definition cuts it in whole cells with one name each."""
        self.assertEqual(set(SHEET_SIZES), set(GENERATOR.SHEETS))
        for name, size in SHEET_SIZES.items():
            image = picture(name)
            self.assertEqual(size, image.size, name)
            content = GENERATOR.definition(name)
            self.assertEqual(size, (content["columns"] * content["cellWidth"], content["rows"] * content["cellHeight"]))
            frames = [animation["frames"] for animation in content["animations"].values()]
            self.assertEqual([[index] for index in range(len(frames))], frames, name)
            unnamed = content["columns"] * content["rows"] - len(frames)
            filled = not name.startswith("icons-") and name not in ("boards", "gear", "gear-large", "rings")
            self.assertIn(unnamed, (0,) if filled else range(content["columns"]), name)

    def test_cells(self):
        """Every named cell is drawn, and no two of a sheet look the same."""
        for name in GENERATOR.SHEETS:
            seen = {}
            for cell, image in cells(name).items():
                self.assertIsNotNone(image.getbbox(), f"{name}: {cell} is empty")
                self.assertNotIn(image.tobytes(), seen, f"{name}: {cell} looks like {seen.get(image.tobytes())}")
                seen[image.tobytes()] = cell

    def test_icons(self):
        """The icons have the same names in both sizes, and the drawings are the ones the rows name."""
        self.assertEqual(list(cells("icons-16")), list(cells("icons-32")))
        self.assertEqual(set(), (set(GENERATOR.DRAWINGS) | set(GENERATOR.ARROWED)) - set(GENERATOR.ICONS))
        for name in GENERATOR.ICONS:
            rows = GENERATOR.drawing(name)
            self.assertEqual([14] * 14, [len(row) for row in rows], name)

    def test_icon_cells(self):
        """Every icon keeps the number of its cell, in the committed definitions of both sizes."""
        for size in GENERATOR.ICON_SIZES:
            path = GENERATOR.RESOURCES / GENERATOR.FOLDER / f"icons-{size}.json"
            animations = json.loads(path.read_text(encoding="utf-8"))["animations"]
            self.assertEqual({name: [index] for index, name in enumerate(ICON_CELLS)},
                             {name: animation["frames"] for name, animation in animations.items()}, size)

    def test_small_drawings(self):
        """A drawing of the small size alone replaces that of an icon, at that size only, with larger pixels."""
        self.assertEqual(set(), set(GENERATOR.SMALL_DRAWINGS) - set(GENERATOR.DRAWINGS))
        drawn = cells("icons-16")
        for name, small in GENERATOR.SMALL_DRAWINGS.items():
            self.assertEqual([6] * 6, [len(row) for row in small.split()], name)
            self.assertEqual(small.split(), GENERATOR.drawing(name, 16), name)
            self.assertEqual(GENERATOR.DRAWINGS[name].split(), GENERATOR.drawing(name, 32), name)
        for name in tuple(GENERATOR.SMALL_DRAWINGS) + tuple(GENERATOR.ICON_ROWS[1]):
            self.assertTrue(grown(drawn[name]), name)

    def test_grid(self):
        """Every picture the game draws at scale 1 has pixels twice as large, on the grid of the texts."""
        for name in DOUBLED:
            for cell, image in cells(name).items():
                self.assertTrue(grown(image), f"{name}: {cell}")

    def test_outlines(self):
        """The outline of an icon is one pixel wide everywhere: those of two parts never make a block."""
        for name in GENERATOR.ICONS:
            for size in GENERATOR.ICON_SIZES if name in GENERATOR.SMALL_DRAWINGS else (32,):
                ink = outline_of(GENERATOR.drawing(name, size))
                blocks = [(x, y) for x, y in ink if {(x + 1, y), (x, y + 1), (x + 1, y + 1)} <= ink]
                self.assertEqual([], blocks, f"{name} at {size}")

    def test_round(self):
        """What is round is a true circle: the same pixels after a quarter of a turn and in a mirror."""
        transpose = GENERATOR.Image.Transpose
        for sheet, name in (("rings", "ground"), ("compass", "glassy")):
            image = cells(sheet)[name]
            places = drawn_places(image)
            for how in (transpose.ROTATE_90, transpose.FLIP_LEFT_RIGHT, transpose.TRANSPOSE):
                self.assertEqual(places, drawn_places(image.transpose(how)), f"{name}: {how}")

    def test_turned(self):
        """What turns is never smeared: each step is its first eighth of a turn, mirrored or turned by quarters."""
        transpose = GENERATOR.Image.Transpose
        for sheet, names, steps in (("compass-marks", ("wind", "waves"), 64), ("clock-hands", ("hour", "minute"), 60)):
            drawn = cells(sheet)
            for name in names:
                for step in range(steps):
                    image = drawn[f"{name}-{step}"]
                    quarter = drawn[f"{name}-{(step + steps // 4) % steps}"]
                    self.assertEqual(drawn_places(image.transpose(transpose.ROTATE_270)), drawn_places(quarter), step)
                    mirror = drawn[f"{name}-{-step % steps}"]
                    self.assertEqual(drawn_places(image.transpose(transpose.FLIP_LEFT_RIGHT)), drawn_places(mirror),
                                     step)

    def test_steps_of_boards(self):
        """The nose and the tail of a board get wider by regular steps, and its two sides are the same."""
        for name in GENERATOR.BOARDS:
            for divisor in (1, 2):
                insets, _ = GENERATOR.board_rows(name, divisor)
                middle = insets.index(0)
                for side in (insets[:middle], insets[::-1][:insets[::-1].index(0)]):
                    self.assertEqual(sorted(side, reverse=True), side, name)
                    lengths = [side.count(inset) for inset in sorted(set(side), reverse=True)]
                    self.assertEqual(sorted(lengths), lengths, name)

    def test_arrows(self):
        """Each arrow is the one two places before it, turned by a quarter clockwise."""
        names = GENERATOR.ICON_ROWS[1]
        for size in GENERATOR.ICON_SIZES:
            drawn = cells(f"icons-{size}")
            for index, name in enumerate(names):
                turned = drawn[names[index - 2]].transpose(GENERATOR.Image.Transpose.ROTATE_270)
                self.assertEqual(turned.tobytes(), drawn[name].tobytes(), f"{name} at {size}")

    def test_frames(self):
        """Between its borders, each edge of a frame is the same all along and the center is one color or empty: the
        engine stretches them."""
        self.assertEqual(set(FRAME_SIZES), set(GENERATOR.FRAMES))
        for name, (size, border) in FRAME_SIZES.items():
            image = picture(name)
            self.assertEqual((size, size), image.size, name)
            self.assertEqual((size, (border,) * 4), GENERATOR.FRAMES[name])
            inner = range(border, size - border)
            self.assertGreater(len(inner), 0, name)
            for line in range(size):
                self.assertEqual(1, len({image.getpixel((x, line)) for x in inner}), f"{name}: row {line}")
                self.assertEqual(1, len({image.getpixel((line, y)) for y in inner}), f"{name}: column {line}")
            self.assertEqual(name in HOLLOW, image.getpixel((size // 2, size // 2))[3] == 0, name)

    def test_buttons(self):
        """The four states of a button share their borders and look different, at the edge as in the middle."""
        states = [picture("button" + state) for state in ("", "-focused", "-pressed", "-disabled")]
        for place in ((6, 6), (6, 1)):
            self.assertEqual(4, len({state.getpixel(place) for state in states}), place)

    def test_days(self):
        """The band of a day tells its availability in every state but the past one, and the pennant tells today."""
        drawn = cells("days")
        for state in ("", "-today", "-selected", "-today-selected"):
            bands = {drawn[name + state].getpixel((12, 14)) for name in GENERATOR.AVAILABILITIES}
            self.assertEqual(4, len(bands), state)
        yellow = GENERATOR.COLORS["y"] + (255,)
        for name in GENERATOR.AVAILABILITIES:
            for state, today in (("", False), ("-today", True), ("-selected", False), ("-today-selected", True)):
                self.assertEqual(today, drawn[name + state].getpixel((12, GENERATOR.DAY_BAND)) == yellow, name + state)

    def test_dates(self):
        """A date of two digits stays 6 pixels at least from the mark of the availability, and the mark in its cell."""
        left, _ = GENERATOR.DAY_MARK
        self.assertLessEqual(left + 32, GENERATOR.DAY_WIDTH - 4)
        for date in range(10, 32):
            right = max(GENERATOR.DATE_LEFT + (index * GENERATOR.ASSETS.FONT_WIDTH + x + 1) * GENERATOR.DATE_SCALE
                        for index, digit in enumerate(str(date)) for x, _ in GENERATOR.ASSETS.glyph(digit))
            self.assertLessEqual(right + 6, left, date)

    def test_boards(self):
        """The boards keep the proportions of their lengths and widths."""
        drawn, small = cells("boards"), cells("gear")
        for name, material, color in GENERATOR.board_pieces():
            piece, (length, width, _) = f"board-{name}-{material}-{color}", GENERATOR.BOARDS[name]
            left, top, right, bottom = drawn[piece].getbbox()
            self.assertAlmostEqual(length * 5 / 4, bottom - top - 4, delta=2.5, msg=piece)
            self.assertAlmostEqual(width * 5 / 4, right - left - 4, delta=2.5, msg=piece)
            left, top, right, bottom = small[piece].getbbox()
            self.assertAlmostEqual(length * 5 / 8, bottom - top - 4, delta=2.5, msg=piece)
            self.assertAlmostEqual(width * 5 / 8, right - left - 4, delta=2.5, msg=piece)

    def test_gear(self):
        """Every piece the surf shop can sell has its small picture: the materials and the colors, those of the game."""
        folder = GENERATOR.ROOT / "game/src/main/java/com/b3dgs/swellwindow/gear"
        for enum, names in (("GearMaterial", GENERATOR.MATERIALS), ("GearColor", GENERATOR.GEAR_COLORS),
                            ("Board", GENERATOR.BOARDS), ("FinSetup", GENERATOR.FINS), ("Leash", GENERATOR.LEASHES),
                            ("Wax", GENERATOR.WAXES), ("Cover", GENERATOR.COVERS)):
            source = (folder / f"{enum}.java").read_text(encoding="utf-8")
            found = re.findall(r"^    ([A-Z][A-Z_]+)[(,;]", source, re.MULTILINE)
            constants = {name.lower().replace("_", "-") for name in found} - {"plain"}
            self.assertEqual(constants, set(names), enum)
        self.assertEqual(198 + 96 + 24 + 24 + 4 + 3, len(cells("gear")))
        self.assertEqual([name for name in cells("gear") if not name.startswith("board-")], list(cells("gear-large")))

    def test_gear_colors(self):
        """A piece shows the plain tone of its color, and the ground of wood or of carbon fiber under it."""
        for name, image in tuple(cells("gear").items()) + tuple(cells("gear-large").items()):
            kind, *parts = name.split("-")
            if kind in ("wax", "cover"):
                continue
            seen, color = set(pixels(image)), parts[-1]
            self.assertIn(GENERATOR.COLORS[f"{color}-1"] + (255,), seen, name)
            for ground in ("wood", "carbon"):
                self.assertEqual(ground in parts, GENERATOR.COLORS[f"{ground}-0"] + (255,) in seen, name)

    def test_clock(self):
        """The hands of the clock turn about the middle of their cells, that they never leave, a step of the game each,
        and the lights are around it."""
        source = (GENERATOR.ROOT / "game/src/main/java/com/b3dgs/swellwindow/ui/DayClock.java").read_text("utf-8")
        steps = int(re.search(r"HAND_STEPS = (\d+);", source).group(1))
        hands, size = cells("clock-hands"), GENERATOR.HAND_SIZE
        self.assertEqual(2 * steps, len(hands))
        for name in ("hour-0", "minute-0"):
            left, top, right, bottom = hands[name].getbbox()
            self.assertEqual(size, left + right, name)
            self.assertLess(top, size // 2 - 30, name)
            self.assertGreater(bottom, size // 2, name)
        for name, image in hands.items():
            left, top, right, bottom = image.getbbox()
            self.assertGreater(min(left, top, size - right, size - bottom), 0, name)
        self.assertLess(hands["minute-0"].getbbox()[1], hands["hour-0"].getbbox()[1])
        for name, image in cells("clock").items():
            left, top, right, bottom = image.getbbox()
            self.assertAlmostEqual(GENERATOR.CLOCK_SIZE, left + right, delta=8, msg=name)
            self.assertAlmostEqual(GENERATOR.CLOCK_SIZE, top + bottom, delta=8, msg=name)

    def test_rings(self):
        """The arcs grow from the lower left to the lower right, one step of the game each, in white for it to tint."""
        source = (GENERATOR.ROOT / "game/src/main/java/com/b3dgs/swellwindow/ui/ScreenTuning.java").read_text("utf-8")
        steps = int(re.search(r"HUD_RING_STEPS = (\d+);", source).group(1))
        drawn = cells("rings")
        self.assertEqual(steps, len([name for name in drawn if name.startswith("arc-")]))
        last, white = set(), GENERATOR.COLORS["white"] + (255,)
        for step in range(1, steps + 1):
            image = drawn[f"arc-{step}"]
            colors = pixels(image)
            self.assertLessEqual(set(colors), {white, GENERATOR.CLEAR}, step)
            filled = {index for index, color in enumerate(colors) if color == white}
            self.assertGreater(len(filled), len(last), step)
            self.assertEqual(set(), last - filled, step)
            last = filled
        self.assertIn(f"notch-{steps}", drawn)
        self.assertIn(f"cursor-{steps}", drawn)
        self.assertLess(drawn["arc-5"].getbbox()[2], 36)
        self.assertEqual(GENERATOR.CLEAR, drawn[f"arc-{steps}"].getpixel((36, 66)))

    def test_compass(self):
        """The dial is lit at the bottom by the wind from the land, at the top by the one from the ocean, on both sides
        by the one along the beach, and nowhere without any wind."""
        lit = {name: GENERATOR.COLORS[name] + (255,) for name in ("offshore", "cross-shore", "onshore")}
        for name, image in cells("compass").items():
            seen = {side for side, color in lit.items() if color in set(pixels(image))}
            self.assertEqual({name} - {"glassy"}, seen, name)
        places = {name: [divmod(index, 136) for index, color in enumerate(pixels(cells("compass")[name]))
                         if color == lit[name]] for name in lit}
        self.assertGreater(min(row for row, _ in places["offshore"]), 68)
        self.assertLess(max(row for row, _ in places["onshore"]), 68)
        self.assertEqual({True, False}, {column > 68 for _, column in places["cross-shore"]})

    def test_compass_marks(self):
        """The first mark of the wind and of the waves comes from the top, and one a quarter of a turn later is the same
        one turned."""
        drawn = cells("compass-marks")
        for name in ("wind", "waves"):
            left, top, right, bottom = drawn[f"{name}-0"].getbbox()
            self.assertAlmostEqual(64, left + right, delta=2, msg=name)
            self.assertAlmostEqual(64, top + bottom, delta=8, msg=name)
            box = drawn[f"{name}-16"].getbbox()
            self.assertAlmostEqual(right - left, box[3] - box[1], delta=2, msg=name)
            self.assertAlmostEqual(bottom - top, box[2] - box[0], delta=2, msg=name)

    def test_compass_arrow(self):
        """The arrow of the wind stays inside the letters of the dial, 34 pixels from its middle and 22 pixels high,
        whatever its angle."""
        for name, image in cells("compass-marks").items():
            if name.startswith("wind-"):
                left, top, right, bottom = image.getbbox()
                self.assertGreaterEqual(min(left, top), 32 - 22, name)
                self.assertLessEqual(max(right, bottom), 32 + 22, name)

    def test_colors(self):
        """Every pixel is transparent or opaque, in a color of the palettes."""
        allowed = {color + (255,) for color in GENERATOR.COLORS.values()} | {GENERATOR.CLEAR}
        for name in GENERATOR.IMAGES:
            self.assertEqual(set(), set(pixels(picture(name))) - allowed, name)

    def test_provenance(self):
        """Every file has its entry, generated by the script."""
        content = json.loads((GENERATOR.RESOURCES / GENERATOR.PROVENANCE).read_text(encoding="utf-8"))
        self.assertEqual({output.rpartition("/")[2] for output in GENERATOR.OUTPUTS}, set(content["files"]))
        for name, entry in content["files"].items():
            self.assertEqual("generated", entry["source"], name)
            self.assertIn(GENERATOR.SCRIPT, entry["tools"], name)
            self.assertEqual("No generative model.", entry["comment"], name)


if __name__ == "__main__":
    unittest.main()
