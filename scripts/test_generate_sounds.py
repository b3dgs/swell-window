"""Unit tests of game/src/assets/generate-sounds.py: python3 -I scripts/test_generate_sounds.py

They measure the committed sounds, since a build cannot listen to them. The standard library is enough."""
import contextlib
import functools
import importlib.util
import io
import json
import math
from pathlib import Path
import sys
import tempfile
import unittest
import wave

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("generate_sounds", ROOT / "game/src/assets/generate-sounds.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(GENERATOR)

# Each file: its shortest and longest duration in seconds, its lowest and highest root mean square in decibels.
BOUNDS = {
    "sea.wav": (8.0, 10.0, -28.0, -22.0),
    "rain.wav": (4.0, 6.0, -31.0, -24.0),
    "wind.wav": (6.0, 9.0, -31.0, -24.0),
    "wave-small.wav": (1.8, 2.2, -31.0, -25.0),
    "wave-medium.wav": (2.7, 3.3, -27.0, -21.0),
    "wave-large.wav": (4.2, 4.8, -25.0, -19.0),
    "swash-1.wav": (1.2, 1.8, -34.0, -27.0),
    "swash-2.wav": (1.2, 1.8, -34.0, -27.0),
    "step-sand-1.wav": (0.1, 0.25, -30.0, -22.0),
    "step-sand-2.wav": (0.1, 0.25, -30.0, -22.0),
    "step-wet-1.wav": (0.1, 0.25, -28.0, -20.0),
    "step-wet-2.wav": (0.1, 0.25, -28.0, -20.0),
    "wade-1.wav": (0.3, 0.5, -28.0, -21.0),
    "wade-2.wav": (0.3, 0.5, -28.0, -21.0),
    "paddle-1.wav": (0.4, 0.6, -26.0, -19.0),
    "paddle-2.wav": (0.4, 0.6, -26.0, -19.0),
    "board.wav": (0.3, 0.8, -26.0, -19.0),
    "dive.wav": (1.0, 1.4, -24.0, -17.0),
    "tumble.wav": (1.8, 2.4, -20.0, -13.0),
    "foam.wav": (3.0, 4.0, -23.0, -16.0),
    "tick-good.wav": (0.05, 0.2, -27.0, -19.0),
    "tick-miss.wav": (0.05, 0.2, -25.0, -17.0),
    "gull-1.wav": (0.9, 1.4, -33.0, -26.0),
    "gull-2.wav": (0.6, 0.9, -34.0, -27.0),
    "gull-3.wav": (0.8, 1.1, -34.0, -27.0),
    "gull-flight.wav": (1.3, 1.7, -35.0, -28.0),
    "splash-small.wav": (0.6, 1.0, -37.0, -29.0),
    "splash-big.wav": (1.0, 1.4, -24.0, -17.0),
    "ride.wav": (3.0, 4.0, -24.0, -17.0),
    "carve.wav": (0.5, 0.7, -26.0, -19.0),
    "leash-snap.wav": (0.2, 0.35, -25.0, -17.0),
    "board-break.wav": (0.4, 0.7, -24.0, -16.0),
    "board-thrown.wav": (0.5, 0.8, -26.0, -18.0),
    "ui-move.wav": (0.04, 0.12, -28.0, -20.0),
    "ui-choose.wav": (0.04, 0.12, -28.0, -20.0),
    "ui-refuse.wav": (0.04, 0.12, -28.0, -20.0),
    "ui-buy.wav": (0.04, 0.12, -28.0, -20.0),
}
LOOPS = ("sea.wav", "rain.wav", "wind.wav", "tumble.wav", "foam.wav", "ride.wav")
SIZES = ("wave-small.wav", "wave-medium.wav", "wave-large.wav")
GULLS = ("gull-1.wav", "gull-2.wav", "gull-3.wav")
LIFE = (*GULLS, "gull-flight.wav", "splash-small.wav")
PAIRS = ("swash", "step-sand", "step-wet", "wade", "paddle")
# The peak allowed, in decibels under full scale.
PEAK = -1.0


@functools.cache
def samples_of(name):
    """Return the samples of a committed file, from -1 to 1, read once."""
    return GENERATOR.load(GENERATOR.RESOURCES / name)


def steps(samples):
    """Return the differences between neighboring samples."""
    return [abs(after - before) for before, after in zip(samples, samples[1:])]


class GenerateSoundsTest(unittest.TestCase):
    """The committed sounds against their generator and the bounds of what each is for."""

    def test_check(self):
        """Two runs give the same bytes, and the committed files are those of the generator."""
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            code = GENERATOR.main(["--check"])
        self.assertEqual(0, code, output.getvalue())

    def test_check_finds_differences(self):
        """A changed sound, a changed provenance and a missing file are each reported."""
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            GENERATOR.main(["--output", temp])
            changed = bytearray((folder / "sea.wav").read_bytes())
            changed[1000] ^= 1
            (folder / "sea.wav").write_bytes(changed)
            (folder / "board.wav").unlink()
            (folder / "provenance.json").write_text("{}\n", encoding="utf-8")
            found = GENERATOR.differences(folder)
            self.assertEqual(["sea.wav", "board.wav", "provenance.json"], [line.partition(":")[0] for line in found])

    def test_files(self):
        """The folder holds the sounds of the game and their provenance, under 3 MB, and no other file."""
        files = {path.name: path.stat().st_size for path in GENERATOR.RESOURCES.iterdir()}
        self.assertEqual({*BOUNDS, "provenance.json"}, set(files))
        self.assertEqual(set(BOUNDS), set(GENERATOR.SOUNDS))
        self.assertLess(sum(files.values()), 3_000_000)

    def test_format(self):
        """Every file is PCM of 16 bits, mono, 22050 Hz, and short enough for a short sound of the engine."""
        for name in BOUNDS:
            with self.subTest(name), wave.open(str(GENERATOR.RESOURCES / name), "rb") as source:
                self.assertEqual((1, 2, 22050, "NONE"), (source.getnchannels(), source.getsampwidth(),
                                                         source.getframerate(), source.getcomptype()))
                self.assertLessEqual(source.getnframes(), 10 * 22050)

    def test_durations_and_levels(self):
        """Every sound has the length and the level of what it is for, does not clip and is centered on zero."""
        for name, (shortest, longest, low, high) in BOUNDS.items():
            samples = samples_of(name)
            with self.subTest(name):
                self.assertTrue(shortest <= len(samples) / 22050 <= longest, len(samples) / 22050)
                self.assertLess(max(map(abs, samples)), 10.0 ** (PEAK / 20.0))
                level = 20.0 * math.log10(math.sqrt(math.fsum(value * value for value in samples) / len(samples)))
                self.assertTrue(low <= level <= high, level)
                self.assertLess(abs(math.fsum(samples) / len(samples)), 0.0005)

    def test_ends(self):
        """A sound played once starts and ends on silence: no click."""
        for name in BOUNDS:
            if name not in LOOPS:
                samples = samples_of(name)
                with self.subTest(name):
                    self.assertEqual((0.0, 0.0), (samples[0], samples[-1]))
                    self.assertLess(max(map(abs, samples[:4] + samples[-22:])), 0.02)

    def test_seams(self):
        """A loop runs into its start as it runs elsewhere: in its samples, its slope and its level."""
        for name in LOOPS:
            samples = samples_of(name)
            around = samples[-3:] + samples[:3]
            with self.subTest(name):
                self.assertLessEqual(max(steps(around)), max(steps(samples)))
                self.assertLessEqual(max(steps(steps(around))), max(steps(steps(samples))))
                # The level of a quarter of a second changes no more over the seam than elsewhere in the loop.
                size = 22050 // 4
                turned = samples[-size:] + samples
                levels = [GENERATOR.rms(turned[start:start + size]) for start in range(0, len(turned) - size, size)]
                self.assertLessEqual(abs(levels[1] - levels[0]), max(steps(levels[1:])))

    def test_wave_sizes(self):
        """A larger wave is longer, louder and lower."""
        sounds = [samples_of(name) for name in SIZES]
        for measure, order in ((len, 1), (GENERATOR.rms, 1), (GENERATOR.loudest, 1), (GENERATOR.centroid, -1)):
            values = [order * measure(samples) for samples in sounds]
            self.assertTrue(values[0] < values[1] < values[2], values)

    def test_waves_decay(self):
        """A wave rises in its first quarter, then falls, and its low frequencies last the longest."""
        for name in SIZES:
            samples = samples_of(name)
            size = len(samples) // 8
            parts = [samples[start * size:(start + 1) * size] for start in range(8)]
            levels = [GENERATOR.rms(part) for part in parts]
            with self.subTest(name):
                self.assertIn(levels.index(max(levels)), (0, 1))
                self.assertLess(levels[7], levels[3])
                self.assertLess(levels[3], levels[1])
                self.assertLess(GENERATOR.centroid(parts[6]), GENERATOR.centroid(parts[0]))

    def test_dive_closes(self):
        """The middle of the dive is duller than its two ends."""
        samples = samples_of("dive.wav")
        start, middle, end = (GENERATOR.centroid(samples[round(from_ * 22050):round(to * 22050)])
                              for from_, to in ((0.02, 0.2), (0.4, 0.8), (0.95, 1.15)))
        self.assertLess(middle, 0.5 * min(start, end))

    def test_ticks(self):
        """The tick of a success is far brighter than the one of a miss."""
        self.assertGreater(GENERATOR.centroid(samples_of("tick-good.wav")),
                           3.0 * GENERATOR.centroid(samples_of("tick-miss.wav")))

    def test_life_is_under_the_sea(self):
        """The gulls and the small splash are quieter than the sea and than every wave."""
        lowest = min(GENERATOR.loudest(samples_of(name)) for name in ("sea.wav", *SIZES))
        for name in LIFE:
            self.assertLess(GENERATOR.loudest(samples_of(name)), lowest, name)

    def test_air_is_told_from_the_sea(self):
        """The rain is brighter than the sea and the wind is darker than the rain; both are quieter than the sea."""
        sea, rain, wind = (samples_of(name) for name in ("sea.wav", "rain.wav", "wind.wav"))
        self.assertGreater(GENERATOR.centroid(rain), 2.0 * GENERATOR.centroid(sea))
        self.assertLess(GENERATOR.centroid(wind), 0.5 * GENERATOR.centroid(rain))
        self.assertLess(max(GENERATOR.loudest(rain), GENERATOR.loudest(wind)), GENERATOR.loudest(sea))

    def test_wind_gusts(self):
        """The wind comes in gusts, the rain is even."""
        def swing(name):
            samples, size = samples_of(name), 22050 // 2
            levels = [GENERATOR.rms(samples[start:start + size]) for start in range(0, len(samples) - size, size)]
            return max(levels) / min(levels)
        self.assertGreater(swing("wind.wav"), 1.3)
        self.assertLess(swing("rain.wav"), 1.25)

    def test_gull_cries(self):
        """The cries are one long note, two of a larger bird, far lower, and five of a young one, shrill; the wings and the
        splash are lower than the first."""
        size = 22050 // 50
        for name, notes in zip(GULLS, (1, 2, 5)):
            samples = samples_of(name)
            levels = [GENERATOR.rms(samples[start:start + size]) for start in range(0, len(samples) - size, size // 2)]
            heard = [level > 0.15 * max(levels) for level in levels]
            with self.subTest(name):
                self.assertEqual(notes, sum(now and not before for before, now in zip([False, *heard], heard)))
        first, large, young = (GENERATOR.centroid(samples_of(name)) for name in GULLS)
        self.assertLess(large, 0.6 * first)
        self.assertGreater(young, 1.3 * first)
        for name in LIFE[3:]:
            self.assertLess(GENERATOR.centroid(samples_of(name)), 2000.0, name)

    def test_ride(self):
        """The sound of a ride is between the sea and the tumble, brighter than both, and a turn is brighter still."""
        sea, ride, tumble, carve = (samples_of(name) for name in ("sea.wav", "ride.wav", "tumble.wav", "carve.wav"))
        self.assertTrue(GENERATOR.loudest(sea) < GENERATOR.loudest(ride) < GENERATOR.loudest(tumble))
        self.assertGreater(GENERATOR.centroid(ride), max(GENERATOR.centroid(sea), GENERATOR.centroid(tumble)))
        self.assertGreater(GENERATOR.centroid(carve), 1.5 * GENERATOR.centroid(ride))
        # the spray rises, then falls
        size = len(carve) // 6
        levels = [GENERATOR.rms(carve[start * size:(start + 1) * size]) for start in range(6)]
        self.assertIn(levels.index(max(levels)), (1, 2))

    def test_foam(self):
        """The foam that comes is over the sea and under the tumble, brighter than it, and never swells by itself."""
        sea, foam, tumble = (samples_of(name) for name in ("sea.wav", "foam.wav", "tumble.wav"))
        self.assertTrue(GENERATOR.loudest(sea) < GENERATOR.loudest(foam) < GENERATOR.loudest(tumble))
        self.assertGreater(GENERATOR.centroid(foam), GENERATOR.centroid(tumble))
        size = 22050 // 4
        levels = [GENERATOR.rms(foam[start:start + size]) for start in range(0, len(foam) - size, size)]
        self.assertLess(max(levels), 1.5 * min(levels))

    def test_breaks(self):
        """What breaks starts at once, and the big splash is louder, longer and lower than the small one."""
        for name in ("leash-snap.wav", "board-break.wav", "ui-choose.wav"):
            samples = samples_of(name)
            peak = max(range(len(samples)), key=lambda index: abs(samples[index]))
            self.assertLess(peak, len(samples) // 2, name)
        small, big = samples_of("splash-small.wav"), samples_of("splash-big.wav")
        self.assertGreater(len(big), len(small))
        self.assertGreater(GENERATOR.loudest(big), 2.0 * GENERATOR.loudest(small))
        self.assertLess(GENERATOR.centroid(big), GENERATOR.centroid(small))
        self.assertLess(GENERATOR.centroid(samples_of("ui-refuse.wav")), 0.5 * GENERATOR.centroid(samples_of("ui-move.wav")))

    def test_pairs(self):
        """The two variants of a sound are two sounds: another length, and samples that do not follow each other."""
        for name in PAIRS:
            one, two = samples_of(f"{name}-1.wav"), samples_of(f"{name}-2.wav")
            with self.subTest(name):
                self.assertNotEqual(len(one), len(two))
                product = math.fsum(first * second for first, second in zip(one, two)) / min(len(one), len(two))
                self.assertLess(abs(product), 0.5 * GENERATOR.rms(one) * GENERATOR.rms(two))

    def test_noises_do_not_follow_each_other(self):
        """Two noises of one generator are independent at every small shift, or their sum would cancel in places."""
        rng, count = GENERATOR.Rng(5), 8000
        one, two = GENERATOR.noise(rng, count), GENERATOR.noise(rng, count)
        for shift in range(-4, 5):
            product = math.fsum(one[index] * two[index + shift] for index in range(4, count - 4)) / count
            self.assertLess(abs(product), 0.03, shift)

    def test_arithmetic(self):
        """The sine and the exponential made from basic operations are those of the math module."""
        for index in range(-40, 41):
            self.assertAlmostEqual(math.sin(2.0 * math.pi * index / 16.7), GENERATOR.sine(index / 16.7), 12)
            self.assertAlmostEqual(1.0, GENERATOR.exponential(index / 5.0) / math.exp(index / 5.0), 11)

    def test_provenance(self):
        """The provenance names every sound, generated by the script."""
        content = json.loads((GENERATOR.RESOURCES / "provenance.json").read_text(encoding="utf-8"))
        self.assertEqual(set(BOUNDS), set(content["files"]))
        for entry in content["files"].values():
            self.assertEqual(("generated", "No generative model, no sample."), (entry["source"], entry["comment"]))
            self.assertIn(GENERATOR.SCRIPT, entry["tools"])


if __name__ == "__main__":
    unittest.main()
