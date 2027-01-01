"""Unit tests of scripts/check-android.py, with Pillow: python3 scripts/test_check_android.py"""
import importlib.util
import json
from pathlib import Path
import unittest
from xml.etree import ElementTree

from PIL import Image, ImageDraw

SPEC = importlib.util.spec_from_file_location("check_android", Path(__file__).with_name("check-android.py"))
CHECK_ANDROID = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(CHECK_ANDROID)

SEA = (0x33, 0x89, 0xA0)
SAND = (0xD0, 0xBA, 0x97)
ANDROID_NAME = "{http://schemas.android.com/apk/res/android}"
ASPECT = {"width": 16, "height": 9}


def region(name, y, height, color, coverage=0.9, most=1.0):
    """Return a region of the whole width of the frame."""
    return {"name": name, "x": 0.0, "y": y, "width": 1.0, "height": height,
            "color": "#%02X%02X%02X" % color, "tolerance": 8, "coverage": coverage, "most": most}


def screen(size, frame):
    """Draw a black screen with its frame: the sea on the upper half, the sand on the lower one."""
    image = Image.new("RGB", size)
    draw = ImageDraw.Draw(image)
    left, top, right, bottom = frame
    middle = (top + bottom) // 2
    draw.rectangle((left, top, right - 1, middle - 1), SEA)
    draw.rectangle((left, middle, right - 1, bottom - 1), SAND)
    return image


class CheckAndroidTest(unittest.TestCase):
    """The frame of the game on a screen and the shares of its regions."""

    def test_coverage(self):
        """The share counts the pixels within the tolerance on each channel."""
        image = screen((160, 90), (0, 0, 160, 90))
        self.assertAlmostEqual(0.5, CHECK_ANDROID.coverage(image, SEA, 8))
        self.assertAlmostEqual(0.5, CHECK_ANDROID.coverage(image, (0x33 + 8, 0x89 - 8, 0xA0), 8))
        self.assertEqual(0, CHECK_ANDROID.coverage(image, (0x33 + 9, 0x89, 0xA0), 8))
        self.assertEqual(0, CHECK_ANDROID.coverage(Image.new("RGB", (4, 4)), SEA, 8))

    def test_frame(self):
        """The frame is the largest centered rectangle of the aspect: bars at the sides or above and below."""
        self.assertEqual((0, 0, 1600, 900), CHECK_ANDROID.frame_of((1600, 900), ASPECT))
        self.assertEqual((100, 0, 1700, 900), CHECK_ANDROID.frame_of((1800, 900), ASPECT))
        self.assertEqual((0, 50, 1600, 950), CHECK_ANDROID.frame_of((1600, 1000), ASPECT))

    def test_shares(self):
        """The regions are read inside the frame, whatever the bars around it."""
        check = {"aspect": ASPECT, "regions": [region("sea", 0.0, 0.5, SEA), region("sand", 0.5, 0.5, SAND),
                                               region("all", 0.0, 1.0, SEA, 0.4, 0.6)]}
        for size in ((160, 90), (200, 90), (160, 120)):
            image = screen(size, CHECK_ANDROID.frame_of(size, ASPECT))
            shares = CHECK_ANDROID.shares_of(image, check)
            self.assertEqual(["sea", "sand", "all"], [found["name"] for found, _ in shares], size)
            self.assertEqual([1.0, 1.0, 0.5], [share for _, share in shares], size)

    def test_first_scene_check(self):
        """The check of the game has an aspect and regions inside the frame, each with its bounds of coverage."""
        check = json.loads(CHECK_ANDROID.CHECK.read_text(encoding="utf-8"))
        self.assertGreater(check["aspect"]["width"] * check["aspect"]["height"], 0)
        self.assertTrue(check["regions"])
        for found in check["regions"]:
            self.assertTrue(0 <= found["x"] < found["x"] + found["width"] <= 1, found["name"])
            self.assertTrue(0 <= found["y"] < found["y"] + found["height"] <= 1, found["name"])
            self.assertTrue(0 <= found["coverage"] <= found["most"] <= 1, found["name"])
            self.assertRegex(found["color"], r"^#[0-9A-Fa-f]{6}$", found["name"])

    def test_large_heap(self):
        """The images of the front view need more than the 192 MB that many phones give an application by default."""
        manifest = ElementTree.parse(Path("android/src/main/AndroidManifest.xml")).getroot()
        self.assertEqual("true", manifest.find("application").get(ANDROID_NAME + "largeHeap"))


if __name__ == "__main__":
    unittest.main()
