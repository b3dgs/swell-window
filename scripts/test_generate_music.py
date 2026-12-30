"""Unit tests of game/src/assets/generate-music.py: python3 -I scripts/test_generate_music.py

They check the score and measure the committed music, since a build cannot render it (no synthesizer there) nor listen
to it. The standard library is enough."""
import importlib.util
import json
from pathlib import Path
import struct
import sys
import unittest

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_music", ROOT / "game/src/assets/generate-music.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

# The bit rates of MPEG-1 Layer III in kb/s and its sample rates in Hz, by the index of the frame header.
BIT_RATES = (0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320)
SAMPLE_RATES = (44100, 48000, 32000)
# Samples in a frame.
FRAME = 1152


def frames(data):
    """The frames of an MPEG-1 Layer III file: (offset, length, bit rate, sample rate, channels) of each."""
    found = []
    offset = 0
    while offset + 4 <= len(data):
        head, = struct.unpack(">I", data[offset:offset + 4])
        if head >> 21 != 0x7FF or (head >> 19) & 3 != 3 or (head >> 17) & 3 != 1:
            raise ValueError(f"no MPEG-1 Layer III frame at byte {offset}")
        bit_rate = BIT_RATES[(head >> 12) & 15]
        sample_rate = SAMPLE_RATES[(head >> 10) & 3]
        length = 144000 * bit_rate // sample_rate + ((head >> 9) & 1)
        found.append((offset, length, bit_rate, sample_rate, 1 if (head >> 6) & 3 == 3 else 2))
        offset += length
    if offset != len(data):
        raise ValueError("the last frame is cut")
    return found


class GenerateMusicTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.data = (GENERATOR.RESOURCES / GENERATOR.NAME).read_bytes()
        cls.frames = frames(cls.data)

    def test_the_score_is_the_same_at_each_call(self):
        first = [(part.name, part.notes) for part in GENERATOR.score()]
        second = [(part.name, part.notes) for part in GENERATOR.score()]
        self.assertEqual(first, second)
        self.assertEqual(len(first), 10)
        self.assertEqual(len({name for name, _ in first}), 10)

    def test_every_note_is_inside_the_music_and_can_be_played(self):
        beats = GENERATOR.SECONDS / GENERATOR.BEAT
        for part in GENERATOR.score():
            self.assertTrue(part.notes, part.name)
            for start, length, pitch, velocity in part.notes:
                self.assertGreaterEqual(start, 0.0, part.name)
                self.assertGreater(length, 0.0, part.name)
                self.assertLess(start + length, beats, part.name)
                self.assertTrue(0 <= pitch <= 127 and 1 <= velocity <= 127, part.name)

    def test_the_sections_and_the_chords_cover_every_bar(self):
        bar = 1
        for _, first, count in GENERATOR.SECTIONS:
            self.assertEqual(first, bar)
            bar += count
        self.assertEqual(bar - 1, GENERATOR.BARS)
        for bar in range(1, GENERATOR.BARS + 1):
            for name in GENERATOR.HARMONY[bar].split("/"):
                self.assertIn(name, GENERATOR.CHORDS)

    def test_the_file_is_what_the_engine_plays_everywhere(self):
        for _, _, bit_rate, sample_rate, channels in self.frames:
            self.assertEqual(bit_rate, GENERATOR.MP3_KBPS)
            self.assertEqual(sample_rate, GENERATOR.MP3_RATE)
            self.assertEqual(channels, 2)

    def test_the_file_has_the_header_that_loops_without_a_gap(self):
        offset, length, _, _, _ = self.frames[0]
        first = self.data[offset:offset + length]
        self.assertTrue(b"Info" in first or b"Xing" in first)
        self.assertFalse(self.data.startswith(b"ID3"))

    def test_the_file_lasts_as_long_as_the_score(self):
        seconds = (len(self.frames) - 1) * FRAME / GENERATOR.MP3_RATE
        self.assertAlmostEqual(seconds, GENERATOR.SECONDS, delta=0.1)

    def test_the_provenance_is_the_one_of_the_generator(self):
        committed = json.loads((GENERATOR.RESOURCES / GENERATOR.PROVENANCE).read_text(encoding="utf-8"))
        self.assertEqual(committed, GENERATOR.provenance())
        self.assertIn("game/src/assets/generate-music.py", committed["files"][GENERATOR.NAME]["tools"])


if __name__ == "__main__":
    unittest.main()
