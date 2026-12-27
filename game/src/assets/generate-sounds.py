#!/usr/bin/env python3
"""Generates the sounds of Swell Window: the sea, the waves, the swash, the rain and the wind, what the surfer does and the
life of the beach.

Usage (from the repository root, Python 3 alone; Pillow only for the review pictures):
    python3 -I game/src/assets/generate-sounds.py                     write the game resources
    python3 -I game/src/assets/generate-sounds.py --check             check them: same bytes twice, and as committed
    python3 -I game/src/assets/generate-sounds.py --preview <folder>  write review pictures of the committed sounds
    python3 -I game/src/assets/generate-sounds.py --output <folder>   write the outputs elsewhere

Writes the files below and their provenance.json into game/src/main/resources/com/b3dgs/swellwindow/sounds/. Every
sound is synthesized here from fixed seeds: noise, filters, envelopes and damped sines. No recording, no sample, no
generative model, so the sounds share the license of the repository.

The format is WAV, PCM of 16 bits, mono, 22050 Hz: the engine decodes it on desktop and on Android without a
definition file, and places a mono sound in the view. A sound of at most 10 seconds loads as a short sound.

The files, and what each is made of:
    sea.wav           a loop: distant surf, three bands of noise under slow swells of level that fit the loop
    rain.wav          a loop: rain on the water, a hiss of drops too many to tell, and closer ones that tick over it
    wind.wav          a loop: wind in the ears, low noise whose gusts rise and open, and a faint breath over it
    wave-small.wav    a wave breaking and running out: a roar that rises fast and closes, a rumble under it that
    wave-medium.wav   lasts longer, a hiss over it, then the fizz of the foam. The larger the wave, the longer, the
    wave-large.wav    lower and the louder
    swash-1.wav       thin water running up the sand, a hiss that swells, then draws back lower with a few bubbles
    swash-2.wav       another one, slower
    step-sand-1.wav   a step on dry sand: grains crushed under the heel, then under the toes
    step-sand-2.wav   another one
    step-wet-1.wav    a step on wet sand: a dull pat, then the squelch of a few bubbles
    step-wet-2.wav    another one
    wade-1.wav        a leg pushed through shallow water: a low swirl and the bubbles behind it
    wade-2.wav        another one
    paddle-1.wav      a hand that enters the water, the pull under it, a few drops
    paddle-2.wav      another one
    board.wav         the surfer dropping onto the board: a slap, the hollow board, a splash
    dive.wav          under a wave: a rush that closes into a low murmur with bubbles, then opens again
    tumble.wav        a loop: rolled in white water, a loud rush that churns
    foam.wav          a loop: the foam of a broken wave that rolls, a low rumble, a steady rush and a fizz over them; the
                      game places it where the foam is, louder as it comes
    tick-good.wav     a timed action done well: a clear pluck
    tick-miss.wav     a timed action missed: a dull low one
    gull-1.wav        a gull: one long cry that rises, then falls, a voice of harmonics made rough
    gull-2.wav        a larger one, a fourth lower and full: a short "kyow", twice
    gull-3.wav        a young one, shrill: a laugh, five short cries, higher and closer, then lower
    gull-flight.wav   a few gulls that fly away: the beats of their wings, quicker and farther, and short cries
    splash-small.wav  a body that drops into the water: a slap, the bubble that closes behind it, the drops that fall
    splash-big.wav    a surfer that falls, or lands from the air: a heavy slap, the water that closes, a rain of drops
    ride.wav          a loop: the water under a board that glides, a hiss along the rails, a rush, the slaps of the chop;
                      the game makes it louder and higher with the speed, lower on the foam
    carve.wav         a turn: the rail that bites, the spray that rises, opens and falls
    leash-snap.wav    a leash that snaps: a dry crack and the twang of the cord
    board-break.wav   a board that breaks: a few cracks, the foam that tears, the hollow of both halves
    board-thrown.wav  a board thrown away: the slide, the flat slap on the water, a last rock
    ui-move.wav       the interface, all under 0.12 seconds: a soft tick from a line to the next
    ui-choose.wav     a choice: two notes up
    ui-refuse.wav     a refusal: two low dull notes down
    ui-buy.wav        a purchase: three quick notes up

A loop is written longer than it is, then its tail is faded into its head: the last sample runs into the first one.
Every other sound starts and ends on a short fade. A level is that of the loudest tenth of a second, without the
lowest frequencies, which small speakers do not play: LEVELS sets it for each file, so that every sound can be played
at the same volume.

The bytes are the same on every machine: the samples only go through additions, multiplications, divisions and square
roots, which IEEE 754 defines to the last bit. The sine and the exponential are made here from them, because those of
the math module change with the system; sum() changes with the version of Python, so no sample goes through it.
"""
import argparse
import array
import json
import math
from pathlib import Path
import sys
import tempfile
import wave

sys.dont_write_bytecode = True

ROOT = Path(__file__).resolve().parents[3]
RESOURCES = ROOT / "game/src/main/resources/com/b3dgs/swellwindow/sounds"
SCRIPT = "game/src/assets/generate-sounds.py"
PROVENANCE = "provenance.json"
RATE = 22050
# The full scale of a sample, and the peak no sample reaches: 0.85 is -1.4 dBFS. Over KNEE a sample is bent under it.
FULL, CEILING, KNEE = 32767, 0.85, 0.55
# The window a level is measured on, in seconds, and the frequency under which a small speaker plays little, in hertz.
LEVEL_WINDOW, SMALL_SPEAKER = 0.1, 250.0
# The fades of the sounds played once, in seconds.
FADE_IN, FADE_OUT = 0.002, 0.012


class Rng:
    """A 32-bit xorshift generator: the same numbers on every machine and with every Python."""

    def __init__(self, seed):
        self.state = (seed * 2654435761 + 1013904223) & 0xFFFFFFFF or 1
        for _ in range(8):
            self.next()

    def next(self):
        """The next 32 bits."""
        state = self.state
        state ^= (state << 13) & 0xFFFFFFFF
        state ^= state >> 17
        state ^= (state << 5) & 0xFFFFFFFF
        self.state = state
        return state

    def uniform(self, low, high):
        """A number from low to high."""
        return low + (high - low) * (self.next() >> 8) / 16777216.0


# ---------------------------------------------------------------------------------------------------- arithmetic

def exponential(value):
    """The exponential: its series near zero, then squared ten times."""
    small, term, total = value / 1024.0, 1.0, 1.0
    for order in range(1, 9):
        term = term * small / order
        total += term
    for _ in range(10):
        total *= total
    return total


def sine(turns):
    """The sine of an angle in turns, from its series on a half turn around zero."""
    turns -= math.floor(turns + 0.5)
    if turns > 0.25:
        turns = 0.5 - turns
    elif turns < -0.25:
        turns = -0.5 - turns
    angle = 2.0 * math.pi * turns
    term, total = angle, angle
    for order in range(1, 11):
        term = -term * angle * angle / ((2 * order) * (2 * order + 1))
        total += term
    return total


SINES = 4096
SINE_TABLE = [sine(index / SINES) for index in range(SINES)]


def gain(decibels):
    """The factor of a level in decibels."""
    return exponential(decibels * 0.11512925464970229)


def decibels_of(level):
    """The decibels of a level, for the reports only."""
    return 20.0 * math.log10(max(level, 1e-6))


def frames(seconds):
    """The samples of a duration."""
    return round(seconds * RATE)


# -------------------------------------------------------------------------------------------------- noise, filters

def noise(rng, count):
    """White noise from -1 to 1. Its own generator starts from a scrambled seed: started from the number drawn, two
    noises in a row would be the same one a sample apart, and their sum would cancel at some frequencies."""
    state, samples = Rng(rng.next()).state, []
    for _ in range(count):
        state ^= (state << 13) & 0xFFFFFFFF
        state ^= state >> 17
        state ^= (state << 5) & 0xFFFFFFFF
        samples.append(state / 2147483648.0 - 1.0)
    return samples


def curve(count, *points):
    """A value for each sample, from points (seconds, value), eased from one to the next."""
    values, last = [], points[0][1]
    for (start, low), (end, high) in zip(points, points[1:]):
        first, length = frames(start), max(1, frames(end) - frames(start))
        for index in range(len(values), min(count, first + length)):
            part = (index - first) / length
            values.append(low + (high - low) * part * part * (3.0 - 2.0 * part))
        last = high
    return values + [last] * (count - len(values))


def strike(count, start, rise, decay):
    """An envelope: silence, a rise in seconds, then an exponential decay, its time constant in seconds."""
    first, climb = frames(start), max(1, frames(rise))
    values = [0.0] * min(count, first)
    for index in range(min(climb, count - len(values))):
        part = index / climb
        values.append(part * part * (3.0 - 2.0 * part))
    level, factor = 1.0, exponential(-1.0 / (decay * RATE))
    for _ in range(count - len(values)):
        values.append(level)
        level *= factor
    return values


def lowpass(samples, cutoff, poles=2):
    """The samples under a frequency, one value or one for each sample, 6 decibels an octave a pole."""
    step = 2.0 * math.pi / RATE
    if isinstance(cutoff, list):
        factors = [value * step / (1.0 + value * step) for value in cutoff]
    else:
        factors = [cutoff * step / (1.0 + cutoff * step)] * len(samples)
    for _ in range(poles):
        state, filtered = 0.0, []
        for sample, factor in zip(samples, factors):
            state += factor * (sample - state)
            filtered.append(state)
        samples = filtered
    return samples


def highpass(samples, cutoff, poles=1):
    """The samples over a frequency."""
    for _ in range(poles):
        samples = [sample - low for sample, low in zip(samples, lowpass(samples, cutoff, 1))]
    return samples


def band(rng, count, low, high, poles=2):
    """Noise between two frequencies, brought to a root mean square of 1; high may change with the sample."""
    samples = highpass(lowpass(noise(rng, count), high, poles), low, poles)
    level = rms(samples)
    return [sample / level for sample in samples]


def rough(rng, count, speed, depth):
    """A factor around 1 that wanders at a speed in hertz: what keeps a noise from sounding like a machine."""
    samples = lowpass(noise(rng, count + RATE), speed, 2)[RATE:]
    level = rms(samples)
    return [max(0.0, 1.0 + depth * sample / level) for sample in samples]


def mixed(*layers):
    """The sum of layers (level, samples, envelope, ...): each is the product of its lists."""
    total = [0.0] * len(layers[0][1])
    for level, samples, *envelopes in layers:
        for envelope in envelopes:
            samples = [sample * value for sample, value in zip(samples, envelope)]
        total = [value + level * sample for value, sample in zip(total, samples)]
    return total


def ring(target, start, level, pitch, decay, glide=0.0):
    """Adds a damped sine at a time in seconds: a bubble when its pitch glides up, a mode of the board, a pluck."""
    first, phase, step = frames(start), 0.0, pitch / RATE
    grow = 1.0 + glide / RATE
    factor, attack = exponential(-1.0 / (decay * RATE)), max(1, frames(0.0008))
    for index in range(min(frames(6.0 * decay), len(target) - first)):
        value = level * SINE_TABLE[int(phase * SINES) & (SINES - 1)]
        target[first + index] += value if index >= attack else value * index / attack
        level *= factor
        phase += step
        step *= grow


def bubbles(rng, count, density, pitches, decays, glide=3.0):
    """Bubbles that burst, the density of them a second for each sample. Small ones ring high and short."""
    samples, position = [0.0] * count, 0.0
    while True:
        rate = density[min(count - 1, int(position))]
        # The mean time to the next one, or a look at the density a hundredth of a second later.
        wait = RATE / rate if rate > 1.0 else RATE / 100.0
        position += wait * rng.uniform(0.2, 1.8)
        if position >= count - 1:
            return samples
        if rate > 1.0:
            size = rng.uniform(0.0, 1.0)
            size *= size
            pitch = pitches[1] + (pitches[0] - pitches[1]) * size
            decay = decays[0] + (decays[1] - decays[0]) * size
            level = rng.uniform(0.15, 1.0)
            ring(samples, position / RATE, level * level * (0.5 + 0.5 * size), pitch, decay, glide)


# ---------------------------------------------------------------------------------------------------- the measures

def rms(samples):
    """The root mean square of samples."""
    total = 0.0
    for sample in samples:
        total += sample * sample
    return math.sqrt(total / len(samples))


def mean(samples):
    """The mean of samples."""
    total = 0.0
    for sample in samples:
        total += sample
    return total / len(samples)


def loudest(samples):
    """The level of a sound: the root mean square of its loudest window, without the lowest frequencies."""
    window = frames(LEVEL_WINDOW)
    heard = highpass(samples, SMALL_SPEAKER)
    heard += [0.0] * (window - len(heard))
    step = window // 4
    return max(rms(heard[start:start + window]) for start in range(0, len(heard) - window + 1, step))


# ------------------------------------------------------------------------------------------------------ the sounds

def looped(samples, count):
    """A loop of a number of samples, from a longer sound: what is after its end is faded into its start."""
    extra = len(samples) - count
    head = [samples[index] * math.sqrt(index / extra) + samples[count + index] * math.sqrt(1.0 - index / extra)
            for index in range(extra)]
    return head + samples[extra:count]


def cycles(count, *waves):
    """A factor around 1 that fits a loop, from waves (times in the loop, depth, phase in turns)."""
    values = [1.0] * count
    for times, depth, phase in waves:
        values = [value + depth * SINE_TABLE[int((times * index / count + phase) * SINES) & (SINES - 1)]
                  for index, value in enumerate(values)]
    return values


def sea():
    """The bed of the scene. The swells of the three bands do not rise together, so that no moment of it stands out."""
    rng, count, extra = Rng(1001), frames(9.5), frames(1.5)
    layers = []
    for level, low, high, wander, swells in (
            (1.0, 45.0, 260.0, 0.10, ((2, 0.16, 0.10), (3, 0.12, 0.55))),
            (0.75, 220.0, 900.0, 0.10, ((2, 0.24, 0.00), (5, 0.10, 0.30))),
            (0.34, 900.0, 3800.0, 0.12, ((2, 0.30, 0.93), (3, 0.16, 0.20)))):
        samples = band(rng, count + extra, low, high)
        samples = mixed((level, samples, rough(rng, count + extra, 1.5, wander)))
        layers.append((1.0, looped(samples, count), cycles(count, *swells)))
    return mixed(*layers)


def rain():
    """Rain on the sea and on the sand: an even hiss, a softer patter under it, and drops close enough to be heard."""
    rng, count, extra = Rng(1023), frames(5.0), frames(0.8)
    length, layers = count + extra, []
    for level, low, high, wander, swells in (
            (1.0, 1100.0, 5200.0, 0.10, ((1, 0.08, 0.10), (3, 0.05, 0.60))),
            (0.55, 350.0, 1200.0, 0.16, ((2, 0.10, 0.40), (3, 0.06, 0.10)))):
        samples = mixed((level, band(rng, length, low, high), rough(rng, length, 6.0, wander)))
        layers.append((1.0, looped(samples, count), cycles(count, *swells)))
    drops = bubbles(rng, length, [240.0] * length, (1400.0, 5200.0), (0.0012, 0.005), 6.0)
    return mixed(*layers, (2.2, looped(drops, count)))


def wind():
    """Wind over the beach: two bands of noise that open in the gusts, those of the higher one a little later."""
    rng, count, extra = Rng(1024), frames(7.5), frames(1.2)
    length, layers = count + extra, []
    for level, low, high, wander, gusts in (
            (1.0, 90.0, 420.0, 0.14, ((1, 0.22, 0.00), (3, 0.16, 0.30))),
            (0.60, 380.0, 950.0, 0.18, ((1, 0.34, 0.95), (3, 0.24, 0.24), (4, 0.10, 0.70))),
            (0.10, 1500.0, 3200.0, 0.20, ((1, 0.40, 0.92), (3, 0.30, 0.20)))):
        samples = mixed((level, band(rng, length, low, high), rough(rng, length, 2.5, wander)))
        layers.append((1.0, looped(samples, count), cycles(count, *gusts)))
    return mixed(*layers)


def breaking(seed, seconds, rise, pitch, low, tail):
    """A wave: its length and its rise in seconds, the top of its roar and of its rumble in hertz, the decay of its
    roar in seconds."""
    rng, count = Rng(seed), frames(seconds)
    closing = curve(count, (0.0, pitch * 0.5), (rise, pitch), (rise + tail * 1.2, pitch * 0.42), (seconds, pitch * 0.2))
    roar = band(rng, count, low * 0.9, closing)
    rumble = band(rng, count, 38.0, low, 3)
    hiss = band(rng, count, 1800.0, 6500.0)
    foam = curve(count, (0.0, 0.0), (rise, 200.0), (rise + tail, 420.0), (seconds * 0.8, 130.0), (seconds, 20.0))
    fizz = bubbles(rng, count, foam, (1100.0, 6200.0), (0.0015, 0.006))
    out = curve(count, (0.0, 1.0), (seconds * 0.55, 1.0), (seconds, 0.0))
    return mixed((1.0, roar, strike(count, 0.0, rise, tail), rough(rng, count, 9.0, 0.22), out),
                 (0.85, rumble, strike(count, rise * 0.35, rise, tail * 1.7), rough(rng, count, 5.0, 0.25), out),
                 (0.30, hiss, strike(count, rise * 0.2, rise, tail * 0.9), rough(rng, count, 24.0, 0.30), out),
                 (1.1, fizz, strike(count, rise, tail * 0.5, tail * 2.0), out))


def swash(seed, seconds, turn, pitch):
    """Thin water: it runs up until a time in seconds, then draws back lower and slower."""
    rng, count = Rng(seed), frames(seconds)
    tone = curve(count, (0.0, pitch * 0.45), (turn, pitch), (turn * 1.7, pitch * 0.6), (seconds, pitch * 0.35))
    level = curve(count, (0.0, 0.0), (turn * 0.8, 1.0), (turn * 1.35, 0.55), (seconds * 0.7, 0.35), (seconds, 0.0))
    foam = curve(count, (0.0, 0.0), (turn, 120.0), (turn * 1.6, 380.0), (seconds, 60.0))
    return mixed((1.0, band(rng, count, 500.0, tone), level, rough(rng, count, 14.0, 0.25)),
                 (0.30, band(rng, count, 2500.0, 7000.0), level, rough(rng, count, 30.0, 0.40)),
                 (0.75, bubbles(rng, count, foam, (1300.0, 5600.0), (0.0015, 0.005)),
                  curve(count, (0.0, 0.0), (turn, 0.6), (turn * 1.6, 1.0), (seconds, 0.0))))


def step_sand(seed, seconds, toes, pitch):
    """A step on dry sand: grains crushed under the heel, then under the toes at a time in seconds."""
    rng, count = Rng(seed), frames(seconds)
    press = mixed((1.0, strike(count, 0.0, 0.012, 0.026)), (0.75, strike(count, toes, 0.018, 0.030)))
    grains = [value * value for value in rough(rng, count, 420.0, 0.45)]
    return mixed((1.0, band(rng, count, 700.0, pitch), press, grains),
                 (0.55, band(rng, count, 120.0, 420.0), strike(count, 0.0, 0.010, 0.030)))


def step_wet(seed, seconds, pitch, squelch):
    """A step on wet sand: a pat, its top in hertz, then bubbles (seconds, level, hertz)."""
    rng, count = Rng(seed), frames(seconds)
    pat = mixed((1.0, band(rng, count, 110.0, pitch), strike(count, 0.0, 0.006, 0.026)),
                (0.22, band(rng, count, 900.0, 2600.0), strike(count, 0.035, 0.030, 0.030),
                 rough(rng, count, 70.0, 0.6)))
    ring(pat, 0.002, 1.1, 128.0, 0.022, -6.0)
    for start, level, tone in squelch:
        ring(pat, start, level, tone, 0.011, 14.0)
    return pat


def wade(seed, seconds, crest, pitch):
    """A leg through shallow water: a swirl, loudest at a time in seconds, and the bubbles it leaves."""
    rng, count = Rng(seed), frames(seconds)
    level = curve(count, (0.0, 0.0), (crest, 1.0), (crest * 1.8, 0.55), (seconds, 0.0))
    tone = curve(count, (0.0, pitch * 0.5), (crest, pitch), (seconds, pitch * 0.4))
    wake = curve(count, (0.0, 10.0), (crest, 70.0), (seconds, 30.0))
    return mixed((1.0, band(rng, count, 180.0, tone), level, rough(rng, count, 18.0, 0.35)),
                 (0.22, band(rng, count, 1500.0, 5000.0), level, rough(rng, count, 40.0, 0.5)),
                 (1.5, bubbles(rng, count, wake, (380.0, 1700.0), (0.004, 0.014), 9.0), level))


def paddle(seed, seconds, plop, pull):
    """A stroke: the hand enters, a bubble of a pitch in hertz closes behind it, then the pull, its top in hertz."""
    rng, count = Rng(seed), frames(seconds)
    drops = curve(count, (0.0, 0.0), (seconds * 0.35, 20.0), (seconds * 0.6, 55.0), (seconds, 15.0))
    level = curve(count, (0.03, 0.0), (seconds * 0.38, 1.0), (seconds * 0.7, 0.5), (seconds, 0.0))
    stroke = mixed((1.0, band(rng, count, 300.0, 2600.0), strike(count, 0.0, 0.006, 0.030)),
                   (0.62, band(rng, count, 150.0, pull), level, rough(rng, count, 14.0, 0.35)),
                   (0.9, bubbles(rng, count, drops, (600.0, 2600.0), (0.003, 0.010), 9.0), level))
    ring(stroke, 0.018, 1.2, plop, 0.024, 10.0)
    ring(stroke, 0.055, 0.6, plop * 1.45, 0.016, 12.0)
    return stroke


def board():
    """The drop onto the board: a slap, the modes of a hollow board, the splash around it, a few drops."""
    rng, seconds = Rng(1015), 0.65
    count = frames(seconds)
    drops = curve(count, (0.0, 0.0), (0.12, 90.0), (0.4, 50.0), (seconds, 10.0))
    out = curve(count, (0.0, 1.0), (0.35, 1.0), (seconds, 0.0))
    sound = mixed((1.5, band(rng, count, 250.0, 3800.0), strike(count, 0.0, 0.002, 0.013)),
                  (0.55, band(rng, count, 500.0, 4200.0), strike(count, 0.012, 0.045, 0.11),
                   rough(rng, count, 28.0, 0.4), out),
                  (0.6, bubbles(rng, count, drops, (800.0, 3400.0), (0.002, 0.008), 8.0), out))
    for level, pitch, decay in ((1.4, 152.0, 0.045), (1.0, 274.0, 0.034), (0.6, 431.0, 0.022), (0.35, 688.0, 0.014)):
        ring(sound, 0.001, level, pitch, decay)
    return sound


def dive():
    """Under a wave: the rush closes, a murmur with large bubbles, then the air again."""
    rng, seconds = Rng(1016), 1.2
    count = frames(seconds)
    tone = curve(count, (0.0, 3600.0), (0.10, 4200.0), (0.32, 240.0), (0.82, 200.0), (1.02, 3800.0), (seconds, 2600.0))
    level = curve(count, (0.0, 0.0), (0.07, 1.0), (0.34, 0.60), (0.80, 0.55), (0.98, 0.85), (seconds, 0.0))
    under = curve(count, (0.0, 0.0), (0.30, 0.0), (0.42, 1.0), (0.75, 1.0), (0.90, 0.0))
    air = curve(count, (0.0, 0.3), (0.06, 1.0), (0.26, 0.0), (0.86, 0.0), (1.0, 0.8), (seconds, 0.0))
    blown = curve(count, (0.0, 0.0), (0.25, 0.0), (0.4, 34.0), (0.8, 26.0), (0.9, 0.0))
    rush = lowpass(highpass(noise(rng, count), 70.0), tone, 2)
    return mixed((4.5, rush, level, rough(rng, count, 8.0, 0.2)),
                 (0.55, band(rng, count, 60.0, 260.0), under, rough(rng, count, 7.0, 0.3)),
                 (0.25, band(rng, count, 1600.0, 6000.0), air),
                 (0.9, bubbles(rng, count, blown, (240.0, 620.0), (0.012, 0.030), 5.0), under))


def tumble():
    """Rolled in white water: a rush whose level and color turn over a few times in the loop."""
    rng, count, extra = Rng(1017), frames(2.2), frames(0.4)
    length = count + extra
    layers = []
    for level, low, high, churn in ((1.0, 45.0, 240.0, ((3, 0.35, 0.0), (7, 0.18, 0.4))),
                                    (1.0, 200.0, 1300.0, ((3, 0.38, 0.3), (5, 0.22, 0.1))),
                                    (0.45, 1200.0, 5000.0, ((3, 0.42, 0.6), (8, 0.20, 0.7)))):
        samples = mixed((level, band(rng, length, low, high), rough(rng, length, 11.0, 0.25)))
        layers.append((1.0, looped(samples, count), cycles(count, *churn)))
    gurgle = bubbles(rng, length, [60.0] * length, (260.0, 1100.0), (0.006, 0.022), 7.0)
    return mixed(*layers, (1.3, looped(gurgle, count), cycles(count, (3, 0.5, 0.8))))


def foam():
    """White water that rolls on: steadier and brighter than the tumble, for who hears it come from outside."""
    rng, count, extra = Rng(1041), frames(3.4), frames(0.6)
    length, layers = count + extra, []
    for level, low, high, churn in ((1.0, 50.0, 280.0, ((2, 0.16, 0.0), (5, 0.10, 0.4))),
                                    (0.80, 260.0, 1500.0, ((2, 0.14, 0.4), (3, 0.10, 0.1))),
                                    (0.40, 1500.0, 6000.0, ((3, 0.16, 0.7), (4, 0.10, 0.2)))):
        samples = mixed((level, band(rng, length, low, high), rough(rng, length, 8.0, 0.18)))
        layers.append((1.0, looped(samples, count), cycles(count, *churn)))
    fizz = bubbles(rng, length, [260.0] * length, (1100.0, 6200.0), (0.0015, 0.006))
    return mixed(*layers, (0.9, looped(fizz, count)))


# How strong each harmonic of the voice of a gull is, from the lowest.
VOICE = (0.50, 1.0, 0.85, 0.50, 0.30, 0.16, 0.08)
# A larger bird, whose voice is full and dark, and a young one, shrill.
DARK_VOICE, SHRILL_VOICE = (1.0, 0.70, 0.26, 0.12, 0.05, 0.02, 0.01), (0.22, 0.60, 1.0, 0.75, 0.40, 0.20, 0.10)


def cry(target, rng, start, level, rasp, *pitches, voice=VOICE):
    """Adds a cry of a gull at a time in seconds: its pitch from points (seconds, hertz), how rough it is, its voice."""
    seconds = pitches[-1][0]
    count, first = frames(seconds), frames(start)
    wander = rough(rng, count, 12.0, 0.012)
    grain = rough(rng, count, 170.0, rasp)
    loud = curve(count, (0.0, 0.0), (min(0.03, seconds * 0.25), 1.0), (seconds * 0.6, 0.8), (seconds, 0.0))
    phase = 0.0
    for index, pitch in enumerate(curve(count, *pitches)):
        phase += pitch * wander[index] / RATE
        value = 0.0
        for harmonic, weight in enumerate(voice):
            if pitch * (harmonic + 1) < 8500.0:
                value += weight * SINE_TABLE[int(phase * (harmonic + 1) * SINES) & (SINES - 1)]
        if first + index < len(target):
            target[first + index] += level * value * loud[index] * grain[index]


def gull(seed, seconds, *cries, voice=VOICE):
    """A call of a gull, from cries (seconds, level, roughness, points of its pitch), a little dulled by the air."""
    rng, samples = Rng(seed), [0.0] * frames(seconds)
    for start, level, rasp, *pitches in cries:
        cry(samples, rng, start, level, rasp, *pitches, voice=voice)
    return lowpass(samples, 5200.0, 1)


def laugh():
    """The laugh of a young gull: five short cries, higher and closer, then lower."""
    cries, start = [], 0.0
    for tone, level, wait in ((1180.0, 0.6, 0.21), (1390.0, 0.85, 0.17), (1540.0, 1.0, 0.15), (1450.0, 0.95, 0.18),
                              (1210.0, 0.65, 0.22)):
        cries.append((start, level, 0.30, (0.0, tone * 0.72), (0.030, tone), (0.055, tone * 0.93), (0.105, tone * 0.62)))
        start += wait
    return gull(1020, start, *cries, voice=SHRILL_VOICE)


def flight():
    """A few gulls that take off: each beats its wings on its own, quicker and softer as it goes away."""
    rng, seconds = Rng(1021), 1.5
    count = frames(seconds)
    air, wings = band(rng, count, 160.0, curve(count, (0.0, 1500.0), (seconds, 900.0)), 2), [0.0] * count
    for start, wait, level in ((0.0, 0.135, 1.0), (0.07, 0.122, 0.8), (0.21, 0.145, 0.65)):
        while start < seconds - 0.12:
            beat = strike(count, start, 0.022, 0.026)
            wings = [value + level * part for value, part in zip(wings, beat)]
            start, wait, level = start + wait * rng.uniform(0.92, 1.08), wait * 0.98, level * 0.86
    calls = [0.0] * count
    for start, level, tone in ((0.16, 1.0, 1240.0), (0.52, 0.8, 1420.0), (0.80, 0.6, 1130.0), (1.08, 0.4, 1330.0)):
        cry(calls, rng, start, level, 0.25, (0.0, tone * 0.7), (0.05, tone), (0.12, tone * 0.92), (0.26, tone * 0.6))
    return mixed((1.0, air, wings, rough(rng, count, 90.0, 0.35)), (0.60, lowpass(calls, 4200.0, 1)))


def splash_small():
    """A body that drops into the water."""
    rng, seconds = Rng(1022), 0.8
    count = frames(seconds)
    drops = curve(count, (0.0, 0.0), (0.12, 30.0), (0.28, 90.0), (0.55, 40.0), (seconds, 8.0))
    out = curve(count, (0.0, 1.0), (0.4, 1.0), (seconds, 0.0))
    sound = mixed((1.2, band(rng, count, 220.0, 2600.0), strike(count, 0.0, 0.004, 0.030)),
                  (0.55, band(rng, count, 600.0, 4600.0), strike(count, 0.03, 0.070, 0.13),
                   rough(rng, count, 30.0, 0.4), out),
                  (0.9, bubbles(rng, count, drops, (700.0, 3000.0), (0.003, 0.009), 9.0), out))
    ring(sound, 0.030, 1.3, 230.0, 0.040, 9.0)
    ring(sound, 0.090, 0.6, 390.0, 0.024, 11.0)
    return sound


def splash_big():
    """A surfer and a board that fall into the water: a heavy slap, the water closing over them, then a rain of drops."""
    rng, seconds = Rng(1025), 1.2
    count = frames(seconds)
    drops = curve(count, (0.0, 0.0), (0.15, 60.0), (0.40, 170.0), (0.80, 70.0), (seconds, 10.0))
    out = curve(count, (0.0, 1.0), (0.6, 1.0), (seconds, 0.0))
    sound = mixed((1.5, band(rng, count, 140.0, 2200.0), strike(count, 0.0, 0.005, 0.055)),
                  (0.8, band(rng, count, 90.0, 420.0), strike(count, 0.03, 0.060, 0.16), out),
                  (0.75, band(rng, count, 500.0, 5200.0), strike(count, 0.04, 0.110, 0.22),
                   rough(rng, count, 26.0, 0.40), out),
                  (0.9, bubbles(rng, count, drops, (420.0, 2800.0), (0.003, 0.014), 8.0), out))
    for start, level, pitch, decay in ((0.020, 1.6, 118.0, 0.070), (0.075, 0.9, 205.0, 0.050), (0.150, 0.5, 330.0, 0.034)):
        ring(sound, start, level, pitch, decay, 7.0)
    return sound


def ride():
    """The water under a board that glides: a hiss along the rails, the rush under it, and small slaps of the chop."""
    rng, count, extra = Rng(1026), frames(3.6), frames(0.7)
    length, layers = count + extra, []
    for level, low, high, wander, waves in (
            (1.0, 480.0, 2700.0, 0.16, ((2, 0.10, 0.10), (5, 0.09, 0.45), (9, 0.06, 0.20))),
            (0.80, 200.0, 700.0, 0.20, ((3, 0.18, 0.30), (7, 0.12, 0.05))),
            (0.30, 90.0, 300.0, 0.22, ((3, 0.24, 0.35), (4, 0.12, 0.80)))):
        samples = mixed((level, band(rng, length, low, high), rough(rng, length, 13.0, wander)))
        layers.append((1.0, looped(samples, count), cycles(count, *waves)))
    slaps = bubbles(rng, length, [70.0] * length, (520.0, 2400.0), (0.003, 0.010), 8.0)
    return mixed(*layers, (1.1, looped(slaps, count), cycles(count, (3, 0.3, 0.3))))


def carve():
    """A turn: the rail bites, a fan of spray rises, opens, and falls back on the water."""
    rng, seconds = Rng(1027), 0.62
    count = frames(seconds)
    tone = curve(count, (0.0, 1500.0), (0.20, 6200.0), (0.38, 4200.0), (seconds, 1700.0))
    level = curve(count, (0.0, 0.0), (0.17, 1.0), (0.30, 0.70), (seconds, 0.0))
    drops = curve(count, (0.0, 0.0), (0.22, 40.0), (0.40, 220.0), (seconds, 60.0))
    return mixed((1.0, band(rng, count, 700.0, tone), level, rough(rng, count, 30.0, 0.28)),
                 (0.45, band(rng, count, 180.0, 750.0), curve(count, (0.0, 0.0), (0.08, 1.0), (0.32, 0.0)),
                  rough(rng, count, 16.0, 0.25)),
                 (0.9, bubbles(rng, count, drops, (1200.0, 4800.0), (0.002, 0.006), 7.0), level))


def leash_snap():
    """A leash that snaps: a dry crack, the cord that whips back, its short twang."""
    rng, count = Rng(1028), frames(0.26)
    sound = mixed((1.6, band(rng, count, 1100.0, 7000.0), strike(count, 0.0, 0.0008, 0.0045)),
                  (0.35, band(rng, count, 900.0, 3600.0), strike(count, 0.020, 0.018, 0.030)))
    for start, level, pitch, decay, glide in ((0.0, 1.0, 640.0, 0.030, -9.0), (0.002, 0.7, 1130.0, 0.018, -9.0),
                                              (0.001, 0.8, 210.0, 0.022, -4.0)):
        ring(sound, start, level, pitch, decay, glide)
    return sound


def board_break():
    """A board that breaks: the stringer cracks, the foam tears, the hollow of both halves."""
    rng, count = Rng(1029), frames(0.55)
    cracks = [0.0] * count
    for start, level, decay in ((0.0, 1.0, 0.007), (0.028, 0.65, 0.005), (0.047, 0.85, 0.009), (0.096, 0.40, 0.006),
                                (0.150, 0.25, 0.005)):
        cracks = [value + level * part for value, part in zip(cracks, strike(count, start, 0.0008, decay))]
    grain = [value * value for value in rough(rng, count, 190.0, 0.6)]
    sound = mixed((1.9, band(rng, count, 700.0, 6500.0), cracks),
                  (0.40, band(rng, count, 450.0, 2600.0), strike(count, 0.012, 0.050, 0.085), grain))
    for start, level, pitch, decay in ((0.0, 1.5, 124.0, 0.055), (0.0, 0.8, 236.0, 0.036), (0.047, 0.9, 171.0, 0.048),
                                       (0.047, 0.5, 398.0, 0.020)):
        ring(sound, start, level, pitch, decay)
    return sound


def board_thrown():
    """A board thrown away: it slides off with a rush, slaps the water on its flat side, and rocks there."""
    rng, count = Rng(1030), frames(0.7)
    drops = curve(count, (0.0, 0.0), (0.16, 20.0), (0.30, 90.0), (0.7, 12.0))
    out = curve(count, (0.0, 1.0), (0.45, 1.0), (0.7, 0.0))
    sound = mixed((0.45, band(rng, count, 500.0, 2800.0), curve(count, (0.0, 0.0), (0.10, 1.0), (0.17, 0.0)),
                   rough(rng, count, 24.0, 0.3)),
                  (1.4, band(rng, count, 220.0, 3000.0), strike(count, 0.13, 0.002, 0.018)),
                  (0.5, band(rng, count, 450.0, 3800.0), strike(count, 0.145, 0.050, 0.12), rough(rng, count, 27.0, 0.4), out),
                  (0.6, bubbles(rng, count, drops, (700.0, 2900.0), (0.003, 0.009), 8.0), out))
    for start, level, pitch, decay in ((0.131, 1.5, 116.0, 0.060), (0.131, 0.9, 211.0, 0.042), (0.131, 0.5, 334.0, 0.026),
                                       (0.330, 0.45, 122.0, 0.045)):
        ring(sound, start, level, pitch, decay)
    return sound


def pluck(seconds, *partials):
    """A tick of the interface: damped sines (level, hertz, decay in seconds)."""
    return notes(seconds, *((0.0, *partial) for partial in partials))


def notes(seconds, *partials):
    """Plucks one after the other: damped sines (seconds, level, hertz, decay in seconds)."""
    samples = [0.0] * frames(seconds)
    for start, level, pitch, decay in partials:
        ring(samples, start, level, pitch, decay)
    return samples


# Each file: how it is made, and its level in decibels under full scale (see the top of this file).
SOUNDS = {
    "sea.wav": (sea, -25.0),
    "rain.wav": (rain, -27.0),
    "wind.wav": (wind, -27.0),
    "wave-small.wav": (lambda: breaking(1002, 2.0, 0.09, 3000.0, 240.0, 0.42), -20.0),
    "wave-medium.wav": (lambda: breaking(1003, 3.0, 0.14, 2200.0, 180.0, 0.66), -17.0),
    "wave-large.wav": (lambda: breaking(1004, 4.5, 0.22, 1550.0, 130.0, 1.0), -14.0),
    "swash-1.wav": (lambda: swash(1005, 1.5, 0.42, 3600.0), -25.0),
    "swash-2.wav": (lambda: swash(1006, 1.75, 0.72, 1900.0), -25.0),
    "step-sand-1.wav": (lambda: step_sand(1007, 0.22, 0.075, 3600.0), -24.0),
    "step-sand-2.wav": (lambda: step_sand(1008, 0.21, 0.060, 3000.0), -24.0),
    "step-wet-1.wav": (lambda: step_wet(1009, 0.22, 620.0, ((0.060, 0.55, 520.0), (0.094, 0.40, 760.0))), -23.0),
    "step-wet-2.wav": (lambda: step_wet(1010, 0.21, 540.0, ((0.052, 0.45, 610.0), (0.078, 0.50, 470.0),
                                                              (0.110, 0.30, 840.0))), -23.0),
    "wade-1.wav": (lambda: wade(1011, 0.42, 0.13, 1500.0), -21.0),
    "wade-2.wav": (lambda: wade(1012, 0.46, 0.17, 1250.0), -21.0),
    "paddle-1.wav": (lambda: paddle(1013, 0.50, 340.0, 1100.0), -21.0),
    "paddle-2.wav": (lambda: paddle(1014, 0.54, 285.0, 950.0), -21.0),
    "board.wav": (board, -17.0),
    "dive.wav": (dive, -17.0),
    "tumble.wav": (tumble, -16.0),
    "foam.wav": (foam, -18.0),
    "tick-good.wav": (lambda: pluck(0.18, (1.0, 1318.5, 0.030), (0.45, 1975.5, 0.022), (0.15, 3951.0, 0.008)), -21.0),
    "tick-miss.wav": (lambda: pluck(0.16, (1.0, 233.0, 0.026), (0.6, 349.0, 0.020), (0.35, 698.0, 0.010)), -21.0),
    "gull-1.wav": (lambda: gull(1018, 1.15, (0.0, 1.0, 0.22, (0.0, 760.0), (0.10, 1380.0), (0.30, 1290.0),
                                             (0.75, 980.0), (1.12, 640.0))), -27.0),
    "gull-2.wav": (lambda: gull(1019, 0.72, *((start, level, 0.34, (0.0, 610.0), (0.07, 1130.0), (0.15, 1010.0),
                                               (0.32, 560.0)) for start, level in ((0.0, 1.0), (0.38, 0.8))),
                                voice=DARK_VOICE), -27.0),
    "gull-3.wav": (laugh, -27.0),
    "gull-flight.wav": (flight, -27.0),
    "splash-small.wav": (splash_small, -26.0),
    "splash-big.wav": (splash_big, -15.0),
    "ride.wav": (ride, -20.0),
    "carve.wav": (carve, -18.0),
    "leash-snap.wav": (leash_snap, -17.0),
    "board-break.wav": (board_break, -15.0),
    "board-thrown.wav": (board_thrown, -18.0),
    # from the keys of the ticks: E, B and their octaves; the refusal is low and dull, as the miss
    "ui-move.wav": (lambda: pluck(0.06, (1.0, 987.8, 0.010), (0.30, 1975.5, 0.006)), -26.0),
    "ui-choose.wav": (lambda: notes(0.11, (0.0, 0.8, 987.8, 0.014), (0.0, 0.2, 1975.5, 0.008),
                                    (0.035, 1.0, 1318.5, 0.020), (0.035, 0.3, 2637.0, 0.010)), -24.0),
    "ui-refuse.wav": (lambda: notes(0.115, (0.0, 1.0, 246.9, 0.018), (0.0, 0.5, 370.0, 0.012),
                                    (0.050, 1.0, 207.7, 0.020), (0.050, 0.45, 311.1, 0.014)), -25.0),
    "ui-buy.wav": (lambda: notes(0.118, (0.0, 0.7, 1318.5, 0.012), (0.030, 0.8, 1661.2, 0.012),
                                 (0.060, 1.0, 1975.5, 0.022), (0.060, 0.3, 3951.0, 0.010)), -24.0),
}
LOOPS = ("sea.wav", "rain.wav", "wind.wav", "tumble.wav", "foam.wav", "ride.wav")


def bent(sample):
    """A sample under the ceiling: unchanged up to the knee, then bent toward the ceiling, which it never reaches."""
    over = (abs(sample) - KNEE) / (CEILING - KNEE)
    if over <= 0.0:
        return sample
    level = KNEE + (CEILING - KNEE) * over / (1.0 + over)
    return level if sample > 0.0 else -level


def finished(name):
    """The samples of a file, from -32768 to 32767: at its level, around zero, its ends faded unless it is a loop."""
    make, level = SOUNDS[name]
    samples = make()
    if name not in LOOPS:
        samples = highpass(samples, 25.0)
    center = mean(samples)
    samples = [sample - center for sample in samples]
    factor = gain(level) / loudest(samples)
    samples = [bent(sample * factor) for sample in samples]
    if name not in LOOPS:
        first, last, end = frames(FADE_IN), frames(FADE_OUT), len(samples) - 1
        for index in range(first):
            samples[index] *= index / first
        for index in range(last):
            samples[end - index] *= index / last
        # The fades moved the mean: it is taken back by an arch that is zero at both ends and 1 on average.
        center = mean(samples)
        samples = [sample - center * 6.0 * index * (end - index) / (end * end) for index, sample in enumerate(samples)]
    return array.array("h", [round(sample * FULL) for sample in samples])


# ------------------------------------------------------------------------------------------------------- outputs

def save(samples, path):
    """Writes a WAV file: PCM of 16 bits, mono."""
    if sys.byteorder == "big":
        samples = array.array("h", samples)
        samples.byteswap()
    with wave.open(str(path), "wb") as output:
        output.setnchannels(1)
        output.setsampwidth(2)
        output.setframerate(RATE)
        output.writeframes(samples.tobytes())


def load(path):
    """The samples of a WAV file from -1 to 1."""
    with wave.open(str(path), "rb") as source:
        samples = array.array("h", source.readframes(source.getnframes()))
    if sys.byteorder == "big":
        samples.byteswap()
    return [sample / FULL for sample in samples]


def write(folder):
    """Writes every output under a folder."""
    folder.mkdir(parents=True, exist_ok=True)
    for name in SOUNDS:
        save(finished(name), folder / name)
    entry = {"author": "Byron 3D Games Studio", "source": "generated", "license": "GPL-3.0-or-later",
             "tools": ["Python 3", SCRIPT], "comment": "No generative model, no sample."}
    content = {"format": "game.provenance", "version": 1, "files": {name: entry for name in SOUNDS}}
    (folder / PROVENANCE).write_bytes((json.dumps(content, indent=2) + "\n").encode("utf-8"))


def differences(committed):
    """The differences between two runs, and between a run and the committed files, a line each."""
    found = []
    with tempfile.TemporaryDirectory() as one, tempfile.TemporaryDirectory() as two:
        first, second = Path(one), Path(two)
        write(first)
        write(second)
        for output in (*SOUNDS, PROVENANCE):
            if (first / output).read_bytes() != (second / output).read_bytes():
                found.append(f"{output}: two runs differ")
            if not (committed / output).is_file():
                found.append(f"{output}: not committed, run {SCRIPT}")
            elif (first / output).read_bytes() != (committed / output).read_bytes():
                found.append(f"{output}: the committed file is not the one of {SCRIPT}")
    return found


# ------------------------------------------------------------------------------------------------------- preview

# The window of a spectrum in samples, the frequencies of the pictures and their lines in hertz, the decibels shown.
WINDOW, LOWEST, HIGHEST, LINES, RANGE = 512, 40.0, 11000.0, (100, 300, 1000, 3000, 10000), 75.0
# The colors of a level, from silence to the loudest.
HEAT = ((8, 10, 24), (30, 40, 96), (32, 110, 150), (90, 180, 130), (240, 200, 80), (255, 250, 225))
GROUND, INK, WAVE, GRID = (8, 10, 24), (225, 230, 240), (110, 190, 235), (70, 78, 100)


def powers(samples):
    """The power of each frequency of a window, by a fast Fourier transform; 0.25 is a sine at full scale."""
    size = len(samples)
    values = [complex(sample * (0.5 - 0.5 * math.cos(2.0 * math.pi * index / size)))
              for index, sample in enumerate(samples)]
    turns = [complex(math.cos(2.0 * math.pi * k / size), -math.sin(2.0 * math.pi * k / size))
             for k in range(size // 2)]

    def transform(part):
        if len(part) == 1:
            return part
        even, odd = transform(part[::2]), transform(part[1::2])
        half, step = len(even), size // len(part)
        spun = [odd[k] * turns[k * step] for k in range(half)]
        return [even[k] + spun[k] for k in range(half)] + [even[k] - spun[k] for k in range(half)]
    return [abs(value * 2.0 / size) ** 2 for value in transform(values)[:size // 2]]


def spectra(samples, columns):
    """The powers of a number of windows, their centers spread from the start to the end."""
    padded = [0.0] * (WINDOW // 2) + list(samples) + [0.0] * WINDOW
    return [powers(padded[start:start + WINDOW])
            for start in (round(column * len(samples) / columns) for column in range(columns))]


def centroid(samples):
    """The mean frequency of a sound, in hertz: what makes it bright or dull."""
    total = [math.fsum(column) for column in zip(*spectra(samples, max(1, len(samples) // WINDOW)))]
    return math.fsum(k * RATE / WINDOW * power for k, power in enumerate(total)) / math.fsum(total)


def heat(decibels):
    """The color of a level in decibels under full scale."""
    place = min(1.0, max(0.0, 1.0 + (decibels + 12.0) / RANGE)) * (len(HEAT) - 1)
    index = min(len(HEAT) - 2, int(place))
    return tuple(round(low + (high - low) * (place - index)) for low, high in zip(HEAT[index], HEAT[index + 1]))


def draw_wave(draw, samples, box):
    """Draws the extent of the samples of each column, full scale being the height of the box."""
    left, top, width, height = box
    middle, count = top + height / 2.0, len(samples)
    draw.line((left, middle, left + width - 1, middle), fill=GRID)
    for x in range(width):
        part = samples[x * count // width:max(x * count // width + 1, (x + 1) * count // width)]
        draw.line((left + x, middle - max(part) * height / 2.0, left + x, middle - min(part) * height / 2.0), fill=WAVE)


def draw_spectra(image, samples, box):
    """Draws a spectrum every two columns, the low frequencies at the bottom, an octave as high as another."""
    left, top, width, height = box
    ratio = HIGHEST / LOWEST
    places = [LOWEST * ratio ** ((height - 0.5 - y) / height) * WINDOW / RATE for y in range(height)]
    for x, column in enumerate(spectra(samples, (width + 1) // 2)):
        for y, place in enumerate(places):
            low = min(len(column) - 2, int(place))
            power = column[low] + (column[low + 1] - column[low]) * (place - low)
            color = heat(10.0 * math.log10(max(power, 1e-12)))
            image.putpixel((left + 2 * x, top + y), color)
            image.putpixel((left + min(2 * x + 1, width - 1), top + y), color)


def caption(name, samples):
    """What is written on a picture: the name, the duration, the peak, the mean and the loudest levels."""
    return (f"{name}  {len(samples) / RATE:.2f} s  peak {decibels_of(max(map(abs, samples))):.1f} dB  "
            f"RMS {decibels_of(rms(samples)):.1f} dB  loudest {decibels_of(loudest(samples)):.1f} dB  "
            f"centroid {centroid(samples):.0f} Hz{'  loop' if name in LOOPS else ''}")


def picture(name, samples, tools):
    """The picture of a file; a loop is drawn from its middle, over its seam, to its middle again."""
    image_type, draw_type = tools
    width, left = 760, 48
    image = image_type.new("RGB", (left + width + 8, 440), GROUND)
    draw = draw_type.Draw(image)
    half = len(samples) // 2
    shown = samples[half:] + samples[:half] if name in LOOPS else samples
    draw.text((8, 5), caption(name, samples), fill=INK)
    draw_wave(draw, shown, (left, 24, width, 130))
    draw_spectra(image, shown, (left, 164, width, 250))
    for line in LINES:
        y = 164 + 250 * (1.0 - math.log(line / LOWEST) / math.log(HIGHEST / LOWEST))
        draw.line((left - 5, y, left - 1, y), fill=INK)
        draw.text((4, y - 6), f"{line}", fill=INK)
    for index in range(5):
        x = left + index * (width - 1) / 4
        draw.line((x, 414, x, 418), fill=INK)
        draw.text((min(x, left + width - 34), 421), f"{index * len(samples) / RATE / 4:.2f} s", fill=INK)
    if name in LOOPS:
        draw.text((left + width // 2 - 14, 156 - 4), "seam", fill=INK)
    return image


def overview(sounds, tools):
    """Every sound at one scale of time and of level."""
    image_type, draw_type = tools
    width, second, tall, gap, places = 1200, 115, 60, 10, []
    x, y = gap, gap
    for name, samples in sounds.items():
        size = max(1, round(len(samples) / RATE * second))
        room = max(size, 120)
        if x + room > width:
            x, y = gap, y + 2 * tall + 24 + gap
        places.append((name, samples, x, y, size))
        x += room + gap
    image = image_type.new("RGB", (width, y + 2 * tall + 24 + gap), GROUND)
    draw = draw_type.Draw(image)
    for name, samples, x, y, size in places:
        draw.text((x, y), name, fill=INK)
        draw_wave(draw, samples, (x, y + 16, size, tall))
        draw_spectra(image, samples, (x, y + 18 + tall, size, tall))
    return image


def save_picture(image, path):
    """Writes a picture with 64 colors, enough for the review and three times smaller."""
    image.quantize(64, dither=0).save(path, optimize=True)


def preview(folder):
    """Writes the review pictures of the files of the game, and prints their measures."""
    sounds = {name: load(RESOURCES / name) for name in SOUNDS}
    for name, samples in sounds.items():
        print(caption(name, samples))
    try:
        from PIL import Image, ImageDraw
    except ImportError:
        print("SKIP pictures: Pillow is missing: python3 -m pip install pillow")
        return
    folder.mkdir(parents=True, exist_ok=True)
    for name, samples in sounds.items():
        save_picture(picture(name, samples, (Image, ImageDraw)), folder / name.replace(".wav", ".png"))
    save_picture(overview(sounds, (Image, ImageDraw)), folder / "overview.png")


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the sounds of the game.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    parser.add_argument("--preview", type=Path, metavar="FOLDER",
                        help="write review pictures of the committed sounds only")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: {len(SOUNDS) + 1} file(s), {len(found)} difference(s)")
        return 1 if found else 0
    if options.preview:
        preview(options.preview)
        return 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
