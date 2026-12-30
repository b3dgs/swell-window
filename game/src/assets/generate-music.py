#!/usr/bin/env python3
"""Generates the music of the screens of Swell Window, the one of its trailer.

Usage (from the repository root):
    python3 -I game/src/assets/generate-music.py                     write the game resource
    python3 -I game/src/assets/generate-music.py --check             check it: same bytes twice, and as committed
    python3 -I game/src/assets/generate-music.py --output <folder>   write the outputs elsewhere

Writes menu.mp3 and its provenance.json into game/src/main/resources/com/b3dgs/swellwindow/music/.

The music is written here, note by note: D major, a beat of 34 frames at 60 a second (105.9 beats a minute), 50 bars
of four beats and a tail, 115.8 seconds. Each instrument is a list of notes rendered alone by FluidSynth with the
FluidR3 GM sound font, then mixed here with a reverb, a riser and two impacts made of noise, limited and set at
-15 LUFS. No recording of a performance and no generative model: the score is the code below, its seeds are fixed.
The sound font is a set of instrument samples under the MIT license (Frank Wen and contributors): the music is made
with them, as a sampler plays, and none is shipped.

Unlike the other generators this one needs tools a build machine does not have: numpy, scipy, FluidSynth, the sound
font and ffmpeg with LAME (TOOLS gives the versions the committed file was made with). The bytes are the same for the
same versions only, so --check is run by hand where they are installed; scripts/test_generate_music.py, which every
build runs with Python alone, checks the score and measures the committed file.

The format is MP3, 44100 Hz, stereo, 128 kb/s with the LAME header: the engine decodes it on every platform, the web
page included, streams it and loops it without a gap.

The sections, by bars: dawn 1-8 (guitar alone, then vibraphone), walk 9-16 (marimba theme, bass, shaker), build 17-20
(strings, a riser), ride 21-32 (lead guitar, strums, drums), trouble 33-36 (an impact, held chords, a tiptoe), days
37-44 (the theme again, lighter), home 45-48, ring 49-50 (the last chord).
"""
import argparse
import hashlib
import json
import os
from pathlib import Path
import random
import shutil
import struct
import subprocess
import sys
import tempfile

try:
    import numpy as np
    from scipy import signal
    from scipy.io import wavfile
    from scipy.ndimage import minimum_filter1d, uniform_filter1d
except ImportError:  # The score and the constants are read without them (scripts/test_generate_music.py).
    np = signal = wavfile = minimum_filter1d = uniform_filter1d = None

sys.dont_write_bytecode = True
ROOT = Path(__file__).resolve().parents[3]
RESOURCES = ROOT / "game/src/main/resources/com/b3dgs/swellwindow/music"
NAME = "menu.mp3"
PROVENANCE = "provenance.json"
SF2 = '/usr/share/sounds/sf2/FluidR3_GM.sf2'
# The SHA-256 of the sound font the committed file was made with (FluidR3_GM.sf2 of fluid-soundfont-gm 3.1).
SF2_SHA256 = '74594e8f4250680adf590507a306655a299935343583256f3b722c48a1bc1cb0'
# The tools the committed file was made with, as its provenance names them.
TOOLS = ["Python 3", "numpy 2.5.3", "scipy 1.18.1", "FluidSynth 2.3.4", "FluidR3 GM sound font 3.1 (MIT, samples)",
         "ffmpeg 6.1.1 with LAME", "game/src/assets/generate-music.py"]
# Where the parts are rendered, set by write().
WORK = None
# The format of the file: sample rate in Hz, bit rate in kb/s.
MP3_RATE = 44100
MP3_KBPS = 128
RATE = 48000
BEAT = 34 / 60.0
BPM = 60.0 / BEAT
BAR = 4 * BEAT
PPQ = 480
BARS = 50
TAIL = 2.5
RNG = random.Random(11)
# The length of the whole, in seconds.
SECONDS = BARS * BAR + TAIL

# The sections: name, first bar (from 1), bars.
SECTIONS = [('dawn', 1, 8), ('walk', 9, 8), ('build', 17, 4), ('ride', 21, 12), ('trouble', 33, 4),
            ('days', 37, 8), ('home', 45, 4), ('ring', 49, 2)]

# What the quiet sections are raised by in the mix, in dB.
LIFT = {'dawn': 4.5, 'walk': 2.0, 'home': 3.5, 'ring': 3.5}

# Chords: bass note, then the voicing of the guitar from low to high, the last one its colour.
CHORDS = {
    'Dmaj7': (38, [50, 57, 62, 66, 69, 73]),
    'Bm7': (35, [47, 54, 59, 62, 66, 69]),
    'Gmaj7': (31, [43, 50, 55, 59, 62, 66]),
    'Asus4': (33, [45, 52, 57, 62, 64, 69]),
    'A7sus4': (33, [45, 52, 57, 62, 64, 67]),
    'A': (33, [45, 52, 57, 61, 64, 69]),
    'D': (38, [50, 57, 62, 66, 69, 74]),
    'Bm': (35, [47, 54, 59, 62, 66, 71]),
    'G': (31, [43, 50, 55, 59, 62, 67]),
    'Bb': (34, [46, 53, 58, 62, 65, 70]),
    'C': (36, [48, 55, 60, 64, 67, 72]),
    'Em7': (40, [52, 59, 62, 67, 71, 74]),
    'A7': (33, [45, 52, 57, 61, 64, 67]),
    'Dadd9': (38, [50, 57, 62, 66, 69, 76]),
}

# The chord of each bar; a bar with two chords gives them two beats each.
HARMONY = {}
for first, names in ((1, ['Dmaj7', 'Dmaj7', 'Bm7', 'Bm7', 'Gmaj7', 'Gmaj7', 'Asus4', 'A']),
                     (9, ['Dmaj7', 'Dmaj7', 'Bm7', 'Bm7', 'Gmaj7', 'Gmaj7', 'Asus4', 'A']),
                     (17, ['G', 'G', 'A7sus4', 'A']),
                     (21, ['D', 'A', 'Bm', 'G'] * 2 + ['D', 'A', 'Bm', 'G/A']),
                     (33, ['Bb', 'C', 'Em7', 'A7']),
                     (37, ['D', 'A', 'Bm', 'G', 'D', 'A', 'Bm', 'G/A']),
                     (45, ['Dmaj7', 'Bm7', 'Gmaj7', 'A7sus4', 'Dadd9', 'Dadd9'])):
    for index, name in enumerate(names):
        HARMONY[first + index] = name


def chord(bar, beat=0.0):
    """The chord at a beat of a bar."""
    names = HARMONY[bar].split('/')
    return CHORDS[names[min(len(names) - 1, int(beat // 2))] if len(names) > 1 else names[0]]


def at(bar, beat=1.0):
    """Beats since the start, of a beat (from 1) of a bar (from 1)."""
    return 4.0 * (bar - 1) + beat - 1.0


class Part:
    """The notes of an instrument."""

    def __init__(self, name, program, drums=False, jitter=0.012, level=-24.0, send=0.25, pan=0.0, low=110.0):
        self.name = name
        self.program = program
        self.drums = drums
        self.jitter = jitter
        self.level = level
        self.send = send
        self.pan = pan
        self.low = low
        self.notes = []

    def add(self, start, length, pitch, velocity, exact=False):
        """Add a note: beats since the start, length in beats, pitch, velocity."""
        if not exact:
            start += RNG.uniform(-self.jitter, self.jitter)
            velocity += RNG.randint(-5, 5)
        self.notes.append((max(0.0, start), length, pitch, max(1, min(127, int(velocity)))))


def write_midi(part, path):
    """Write a part as a MIDI file of one track."""
    channel = 9 if part.drums else 0
    events = [(0, 0, bytes([0xFF, 0x51, 0x03]) + struct.pack('>I', int(60_000_000 / BPM))[1:])]
    if not part.drums:
        events.append((0, 1, bytes([0xC0 | channel, part.program])))
    for start, length, pitch, velocity in part.notes:
        on = int(round(start * PPQ))
        off = max(on + 1, int(round((start + length) * PPQ)))
        events.append((on, 3, bytes([0x90 | channel, pitch, velocity])))
        events.append((off, 2, bytes([0x80 | channel, pitch, 0])))
    end = int(round((4 * BARS + TAIL / BEAT) * PPQ))
    events.append((end, 2, bytes([0x80 | channel, 0, 0])))
    events.sort(key=lambda event: (event[0], event[1]))
    data = bytearray()
    last = 0
    for tick, _, message in events:
        delta = tick - last
        last = tick
        stack = [delta & 0x7F]
        delta >>= 7
        while delta:
            stack.append(0x80 | (delta & 0x7F))
            delta >>= 7
        data += bytes(reversed(stack)) + message
    data += bytes([0x00, 0xFF, 0x2F, 0x00])
    with open(path, 'wb') as out:
        out.write(b'MThd' + struct.pack('>IHHH', 6, 0, 1, PPQ) + b'MTrk' + struct.pack('>I', len(data)) + data)


# ---------------------------------------------------------------------------------------------------------- parts

def guitar():
    """Nylon guitar: the arpeggio of the calm sections, and the last chord."""
    part = Part('guitar', 24, level=-23.0, send=0.28, pan=-0.25)
    up_down = [0, 2, 3, 4, 5, 4, 3, 2]
    for bar in list(range(1, 21)) + list(range(45, 49)):
        voicing = chord(bar)[1]
        loud = 1.0
        if bar <= 2:
            loud = 0.8
        if 17 <= bar <= 20:
            loud = 1.0 + 0.1 * (bar - 16)
        for step, index in enumerate(up_down):
            beat = 1.0 + step * 0.5
            accent = 74 if step == 0 else 62 if step == 4 else 54
            part.add(at(bar, beat), 1.9 if step in (0, 4) else 1.2, voicing[index], accent * loud)
        if bar == 20:
            for step in range(8):
                part.add(at(bar, 3.0 + step * 0.25), 0.4, voicing[2 + step % 4], 60 + 4 * step)
    for step, pitch in enumerate([50, 57, 62, 66, 69, 76]):
        part.add(at(49, 1.0) + step * 0.09, 9.0, pitch, 70 + step * 2, exact=True)
    return part


def pad():
    """Warm pad: the chords held, under everything."""
    part = Part('pad', 89, jitter=0.0, level=-30.0, send=0.35, low=160.0)
    for bar in range(1, BARS + 1):
        if bar == 50:
            continue
        names = HARMONY[bar].split('/')
        length = 4.0 / len(names)
        for half, name in enumerate(names):
            voicing = CHORDS[name][1]
            velocity = 60 if 21 <= bar <= 32 else 70 if bar in (33, 34) else 52
            if bar == 49:
                length = 8.5
            for pitch in voicing[2:6]:
                part.add(at(bar, 1.0 + half * length), length + 0.15, pitch, velocity)
    return part


def strings():
    """Strings: the swell of the build, the lift of the ride, the held chords of the trouble."""
    part = Part('strings', 48, jitter=0.0, level=-29.0, send=0.35, low=160.0)
    for bar in range(17, 21):
        for pitch in chord(bar)[1][3:6]:
            part.add(at(bar), 4.1, pitch + 12, 48 + 12 * (bar - 17))
    for bar in range(21, 33):
        names = HARMONY[bar].split('/')
        length = 4.0 / len(names)
        for half, name in enumerate(names):
            voicing = CHORDS[name][1]
            lift = 12 if bar >= 29 else 0
            for pitch in (voicing[3] + 12, voicing[4] + 12, voicing[2] + 12 + lift):
                part.add(at(bar, 1.0 + half * length), length + 0.1, pitch, 62 if bar < 29 else 72)
    for bar in (33, 34):
        voicing = chord(bar)[1]
        for pitch in (voicing[0], voicing[2], voicing[3], voicing[4] + 12):
            part.add(at(bar), 4.1, pitch, 84)
    for bar in range(45, 49):
        for pitch in chord(bar)[1][3:5]:
            part.add(at(bar), 4.1, pitch + 12, 46)
    for pitch in (74, 78, 81):
        part.add(at(49), 8.5, pitch, 50)
    return part


def neighbour(pitch, way):
    """The note of D major next to a pitch, below it (-1) or above it (1)."""
    pitch += way
    while pitch % 12 not in (2, 4, 6, 7, 9, 11, 1):
        pitch += way
    return pitch


def bass():
    """Fingered bass."""
    part = Part('bass', 33, jitter=0.006, level=-21.5, send=0.0, low=35.0)
    for bar in range(9, 17):
        root = chord(bar)[0]
        part.add(at(bar, 1.0), 2.3, root, 84)
        part.add(at(bar, 3.0), 1.4, root + 7, 70)
        part.add(at(bar, 4.5), 0.5, root, 66)
    for bar in range(17, 21):
        root = chord(bar)[0]
        for step in range(8):
            part.add(at(bar, 1.0 + step * 0.5), 0.45, root + (12 if bar == 20 and step >= 6 else 0),
                     62 + 5 * (bar - 17) + 2 * step)
    for bar in range(21, 33):
        for step in range(8):
            root = chord(bar, step * 0.5)[0]
            pitch = root + (12 if step == 6 else 0)
            if step == 7:
                following = chord(bar + 1)[0] if bar < 32 else 34
                pitch = neighbour(following, -1 if following > root else 1)
            part.add(at(bar, 1.0 + step * 0.5), 0.46, pitch, 96 if step in (0, 4) else 84)
    part.add(at(33), 4.0, 34, 100)
    part.add(at(34), 3.6, 36, 100)
    for bar in (35, 36):
        root = chord(bar)[0]
        part.add(at(bar, 1.0), 0.3, root, 86)
        part.add(at(bar, 3.0), 0.3, root, 80)
        if bar == 36:
            part.add(at(bar, 4.0), 0.4, root + 2, 82)
            part.add(at(bar, 4.5), 0.4, root + 4, 86)
    for bar in range(37, 45):
        root = chord(bar)[0]
        second = chord(bar, 2.0)[0]
        part.add(at(bar, 1.0), 1.4, root, 92)
        part.add(at(bar, 2.5), 0.45, root, 76)
        part.add(at(bar, 3.0), 0.9, second + 7 if second == root else second, 84)
        part.add(at(bar, 4.0), 0.9, second + (12 if bar % 2 == 0 else 0), 80)
    for bar in range(45, 49):
        part.add(at(bar), 3.8, chord(bar)[0], 74)
    part.add(at(49), 8.5, 38, 78)
    return part


WALK_THEME = [  # bar offset, beat, length, pitch
    (0, 1, 1, 66), (0, 2, 1, 69), (0, 3, 1.5, 74), (0, 4.5, 0.5, 71),
    (1, 1, 2, 69), (1, 4, 0.5, 66), (1, 4.5, 0.5, 69),
    (2, 1, 1, 71), (2, 2, 1, 74), (2, 3, 1.5, 78), (2, 4.5, 0.5, 76),
    (3, 1, 2.5, 74),
    (4, 1, 1, 71), (4, 2, 1, 74), (4, 3, 1.5, 79), (4, 4.5, 0.5, 78),
    (5, 1, 1.5, 76), (5, 2.5, 0.5, 74), (5, 3, 2, 71),
    (6, 1, 1, 69), (6, 2, 1, 74), (6, 3, 1.5, 76), (6, 4.5, 0.5, 74),
    (7, 1, 3, 73)]

DAYS_THEME = [
    (0, 1, 1, 66), (0, 2, 1, 69), (0, 3, 1.5, 74), (0, 4.5, 0.5, 71),
    (1, 1, 1, 69), (1, 2, 1, 73), (1, 3, 1.5, 76), (1, 4.5, 0.5, 73),
    (2, 1, 1, 71), (2, 2, 1, 74), (2, 3, 1.5, 78), (2, 4.5, 0.5, 76),
    (3, 1, 2, 74), (3, 3, 1, 71), (3, 4, 1, 74),
    (4, 1, 1, 69), (4, 2, 1, 74), (4, 3, 1.5, 78), (4, 4.5, 0.5, 81),
    (5, 1, 2, 76), (5, 3, 1, 73), (5, 4, 1, 76),
    (6, 1, 1, 74), (6, 2, 1, 78), (6, 3, 1.5, 83), (6, 4.5, 0.5, 81),
    (7, 1, 1, 79), (7, 2, 1, 78), (7, 3, 2, 76)]


def marimba():
    """Marimba: the theme of the walk and of the days, the tiptoe of the drop-in."""
    part = Part('marimba', 12, level=-23.5, send=0.3, pan=0.2)
    for offset, beat, length, pitch in WALK_THEME:
        part.add(at(9 + offset, beat), length, pitch, 84)
        if length >= 2:
            part.add(at(9 + offset, beat + 1), 0.5, pitch, 52)
    for offset, beat, length, pitch in DAYS_THEME:
        part.add(at(37 + offset, beat), length, pitch, 88)
        part.add(at(37 + offset, beat), length, pitch + 12, 58)
    tiptoe = [64, 67, 71, 67, 64, 67, 71, 74]
    for step, pitch in enumerate(tiptoe):
        part.add(at(35, 1.0 + step * 0.5), 0.2, pitch, 70 + 3 * step)
    for step, pitch in enumerate([69, 73, 76, 79]):
        part.add(at(36, 1.0 + step * 0.5), 0.2, pitch, 80)
    return part


def vibes():
    """Vibraphone: the hints of the theme at dawn, its echo in the walk, the way home."""
    part = Part('vibes', 11, level=-27.0, send=0.42, pan=0.3)
    for bar, beat, length, pitch in ((5, 1, 2, 71), (5, 3, 2, 74), (6, 1, 3.5, 78), (7, 1, 2, 76), (7, 3, 2, 74),
                                     (8, 1, 3.5, 73)):
        part.add(at(bar, beat), length, pitch, 62)
    for offset, beat, length, pitch in WALK_THEME:
        if length >= 1.5:
            part.add(at(9 + offset, beat), length, pitch + 12, 46)
    for bar, beat, length, pitch in ((45, 1, 2, 78), (45, 3, 2, 81), (46, 1, 3.5, 74), (47, 1, 2, 71), (47, 3, 2, 74),
                                     (48, 1, 2, 76), (48, 3, 2, 74)):
        part.add(at(bar, beat), length, pitch, 64)
    for pitch in (74, 78, 81):
        part.add(at(49, 1.3), 8.0, pitch, 60)
    return part


RIDE_A = [
    (0, 1, 0.5, 74), (0, 1.5, 0.5, 78), (0, 2, 1, 81), (0, 3, 0.5, 78), (0, 3.5, 0.5, 81), (0, 4, 1, 83),
    (1, 1, 1.5, 81), (1, 2.5, 0.5, 76), (1, 3, 1, 73), (1, 4, 1, 76),
    (2, 1, 0.5, 74), (2, 1.5, 0.5, 78), (2, 2, 1, 83), (2, 3, 0.5, 81), (2, 3.5, 0.5, 78), (2, 4, 1, 74),
    (3, 1, 1, 76), (3, 2, 0.5, 74), (3, 2.5, 0.5, 71), (3, 3, 2, 74)]
RIDE_B = [
    (0, 1, 0.5, 78), (0, 1.5, 0.5, 81), (0, 2, 1.5, 86), (0, 3.5, 0.5, 83), (0, 4, 1, 81),
    (1, 1, 1, 85), (1, 2, 0.5, 83), (1, 2.5, 0.5, 81), (1, 3, 1, 76), (1, 4, 1, 81),
    (2, 1, 1.5, 83), (2, 2.5, 0.5, 81), (2, 3, 1, 78), (2, 4, 0.5, 74), (2, 4.5, 0.5, 78),
    (3, 1, 1, 79), (3, 2, 0.5, 78), (3, 2.5, 0.5, 76), (3, 3, 1, 74), (3, 4, 0.5, 76), (3, 4.5, 0.5, 78)]
RIDE_END = [(3, 1, 0.5, 71), (3, 1.5, 0.5, 74), (3, 2, 1, 79), (3, 3, 0.5, 81), (3, 3.5, 0.5, 85), (3, 4, 1, 88)]


def lead():
    """Clean electric guitar: the tune of the ride."""
    part = Part('lead', 27, level=-22.0, send=0.38, pan=0.12)
    for offset, beat, length, pitch in RIDE_A:
        part.add(at(21 + offset, beat), length * 0.95, pitch, 96)
    for offset, beat, length, pitch in RIDE_B:
        part.add(at(25 + offset, beat), length * 0.95, pitch, 100)
    last = [note for note in RIDE_A if note[0] < 3] + RIDE_END
    for offset, beat, length, pitch in last:
        part.add(at(29 + offset, beat), length * 0.95, pitch, 104)
        tones = sorted(set(p % 12 for p in chord(29 + offset, beat - 1.0)[1]))
        below = pitch - 3
        while below % 12 not in tones:
            below -= 1
        part.add(at(29 + offset, beat), length * 0.95, below, 80)
    return part


def strum():
    """Steel guitar: the strums of the ride and of the days."""
    part = Part('strum', 25, jitter=0.004, level=-27.0, send=0.2, pan=-0.35, low=140.0)
    pattern = [(0, True), (2, True), (3, False), (5, False), (6, True), (7, False)]
    for bar in list(range(21, 33)) + list(range(37, 45)):
        soft = 0.85 if bar >= 37 else 1.0
        for step, down in pattern:
            voicing = chord(bar, step * 0.5)[1][:5]
            order = voicing if down else list(reversed(voicing[1:]))
            for string, pitch in enumerate(order):
                part.add(at(bar, 1.0 + step * 0.5) + string * 0.022, 0.75, pitch + 12 if pitch < 50 else pitch,
                         (78 if down else 62) * soft - string * 2)
    return part


def pizz():
    """Pizzicato strings: the tiptoe of the drop-in."""
    part = Part('pizz', 45, level=-25.0, send=0.25, pan=-0.15)
    for step, pitch in enumerate([52, 59, 55, 59, 52, 59, 55, 62]):
        part.add(at(35, 1.0 + step * 0.5), 0.3, pitch, 84)
    for step, pitch in enumerate([45, 52, 49, 55]):
        part.add(at(36, 1.0 + step * 0.5), 0.3, pitch, 88)
    return part


KICK, STICK, SNARE, HAT, OPEN, CRASH, RIDE_BELL, TAMB, SHAKER = 36, 37, 38, 42, 46, 49, 53, 54, 70
TOMS = [50, 47, 45, 41]


def drums():
    """Drums."""
    part = Part('drums', 0, drums=True, jitter=0.003, level=-20.5, send=0.1, low=30.0)

    def hit(bar, step, pitch, velocity):
        part.add(at(bar) + step * 0.25, 0.2, pitch, velocity)

    for bar in range(5, 9):
        for step in range(0, 16, 2):
            hit(bar, step, SHAKER, 30 if step % 4 else 40)
    for bar in range(9, 17):
        hit(bar, 0, KICK, 72)
        hit(bar, 8, KICK, 62)
        hit(bar, 4, STICK, 58)
        hit(bar, 12, STICK, 62)
        for step in range(0, 16, 2):
            hit(bar, step, SHAKER, 44 if step % 4 else 56)
        if bar == 16:
            for step, tom in ((12, 47), (13, 47), (14, 45), (15, 45)):
                hit(bar, step, tom, 60 + 4 * (step - 12))
    for bar in range(17, 21):
        for step in (0, 4, 8, 12):
            hit(bar, step, KICK, 78 + 4 * (bar - 17))
        for step in range(0, 16, 2):
            hit(bar, step, SHAKER, 56)
        if bar == 19:
            for step in range(0, 16, 2):
                hit(bar, step, SNARE, 40 + 3 * step)
        if bar == 20:
            for step in range(16):
                hit(bar, step, SNARE, 62 + 3 * step)
            for step, tom in ((12, 50), (13, 47), (14, 45), (15, 41)):
                hit(bar, step, tom, 104)
    for bar in range(21, 33):
        if bar in (21, 25, 29):
            hit(bar, 0, CRASH, 108)
        for step in ([0, 6, 8] if bar % 2 else [0, 6, 8, 11]):
            hit(bar, step, KICK, 108 if step == 0 else 96)
        hit(bar, 4, SNARE, 104)
        hit(bar, 12, SNARE, 108)
        for step in range(0, 16, 2):
            if step == 14 and bar % 4 == 0:
                hit(bar, step, OPEN, 84)
            else:
                hit(bar, step, HAT, 82 if step % 4 == 0 else 60)
        if bar >= 29:
            for step in range(16):
                hit(bar, step, TAMB, 62 if step % 4 == 2 else 40)
        if bar in (24, 28):
            for step in (13, 14, 15):
                hit(bar, step, SNARE, 80 + 8 * (step - 13))
        if bar == 32:
            for step, tom in ((8, 50), (9, 50), (10, 47), (11, 47), (12, 45), (13, 45), (14, 41), (15, 41)):
                hit(bar, step, tom, 100 + step)
    hit(33, 0, CRASH, 120)
    hit(33, 0, KICK, 120)
    hit(33, 0, 41, 118)
    for bar, step, velocity in ((33, 8, 76), (34, 0, 92), (34, 8, 80), (34, 12, 70)):
        hit(bar, step, 41, velocity)
    for bar in (35, 36):
        for step in (0, 4, 8, 12):
            hit(bar, step, STICK, 70)
        for step in (2, 6, 10, 14):
            hit(bar, step, SHAKER, 46)
    for step, pitch in ((10, SNARE), (11, SNARE), (12, 50), (13, 47), (14, 45), (15, 41)):
        hit(36, step, pitch, 86 + 3 * (step - 10))
    for bar in range(37, 45):
        if bar in (37, 41):
            hit(bar, 0, CRASH, 90)
        for step in ([0, 8, 10] if bar % 2 else [0, 7, 8]):
            hit(bar, step, KICK, 98 if step == 0 else 86)
        hit(bar, 4, STICK, 84)
        hit(bar, 12, STICK, 88)
        hit(bar, 4, TAMB, 66)
        hit(bar, 12, TAMB, 70)
        for step in range(16):
            hit(bar, step, SHAKER, 58 if step % 4 == 0 else 40 if step % 2 else 48)
        if bar == 44:
            for step, tom in ((12, 47), (13, 45), (14, 45), (15, 41)):
                hit(bar, step, tom, 76)
    hit(45, 0, RIDE_BELL, 40)
    for bar in range(45, 49):
        for step in range(0, 16, 4):
            hit(bar, step + 2, SHAKER, 34)
    return part


# ------------------------------------------------------------------------------------------------------------ mix

def render(part):
    """Render a part alone, as float stereo."""
    midi = os.path.join(WORK, part.name + '.mid')
    wav = os.path.join(WORK, part.name + '.wav')
    write_midi(part, midi)
    subprocess.run(['fluidsynth', '-ni', '-q', '-R', '0', '-C', '0', '-g', '0.6', '-r', str(RATE), '-F', wav, SF2,
                    midi], check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    rate, data = wavfile.read(wav)
    assert rate == RATE
    data = data.astype(np.float64) / 32768.0
    total = int((BARS * BAR + TAIL) * RATE)
    out = np.zeros((total, 2))
    count = min(total, len(data))
    out[:count] = data[:count]
    return out


def loudness(audio):
    """The level of the loud moments of a sound: the 95th centile of its level over 0.4 second, in dBFS."""
    mono = audio.mean(axis=1)
    window = int(0.4 * RATE)
    frames = len(mono) // window
    levels = np.sqrt((mono[:frames * window].reshape(frames, window) ** 2).mean(axis=1) + 1e-12)
    levels = levels[levels > 1e-4]
    return 20 * np.log10(np.percentile(levels, 95)) if len(levels) else -120.0


def highpass(audio, cutoff):
    sos = signal.butter(2, cutoff, 'highpass', fs=RATE, output='sos')
    return signal.sosfilt(sos, audio, axis=0)


def lowpass(audio, cutoff):
    sos = signal.butter(2, cutoff, 'lowpass', fs=RATE, output='sos')
    return signal.sosfilt(sos, audio, axis=0)


def balance(audio, pan):
    left = min(1.0, 1.0 - pan)
    right = min(1.0, 1.0 + pan)
    return audio * np.array([left, right])


def reverb(audio):
    """A hall made of decaying noise: 2.1 seconds, darker with time."""
    rng = np.random.default_rng(5)
    length = int(2.4 * RATE)
    time = np.arange(length) / RATE
    tail = rng.standard_normal((length, 2)) * np.exp(-time / 0.42)[:, None]
    tail = lowpass(tail, 5200.0)
    tail = highpass(tail, 250.0)
    tail[:int(0.018 * RATE)] = 0.0
    tail /= np.sqrt((tail ** 2).sum(axis=0))
    return np.stack([signal.fftconvolve(audio[:, side], tail[:, side])[:len(audio)] for side in (0, 1)], axis=1)


def riser(start, seconds):
    """Noise that opens and grows into a downbeat."""
    rng = np.random.default_rng(7)
    count = int(seconds * RATE)
    noise = rng.standard_normal((count, 2))
    ramp = np.linspace(0.0, 1.0, count)
    out = np.zeros_like(noise)
    block = 2048
    state = None
    for index in range(0, count, block):
        cutoff = 300.0 * (30.0 ** ramp[index])
        sos = signal.butter(2, [cutoff * 0.6, min(cutoff * 1.6, RATE * 0.45)], 'bandpass', fs=RATE, output='sos')
        if state is None:
            state = np.zeros((sos.shape[0], 2, 2))
        out[index:index + block], state = signal.sosfilt(sos, noise[index:index + block], axis=0, zi=state)
    return int(start * RATE), out * (ramp ** 2.2)[:, None] * 0.5


def impact(start, depth=1.0):
    """A low drop and a burst of noise on a downbeat."""
    rng = np.random.default_rng(9)
    count = int(2.2 * RATE)
    time = np.arange(count) / RATE
    pitch = 34.0 + 60.0 * np.exp(-time / 0.12)
    low = np.sin(2 * np.pi * np.cumsum(pitch) / RATE) * np.exp(-time / 0.55)
    burst = lowpass(rng.standard_normal((count, 2)), 1800.0) * np.exp(-time / 0.25)[:, None]
    return int(start * RATE), (low[:, None] * 0.9 + burst * 0.5) * depth


def limit(mix, ceiling):
    """Hold the peaks under a ceiling: the gain goes down 30 ms before a peak and comes back after it."""
    peak = np.abs(mix).max(axis=1)
    hold = int(0.03 * RATE)
    need = np.minimum(1.0, ceiling / np.maximum(peak, 1e-9))
    gain = uniform_filter1d(minimum_filter1d(need, 2 * hold + 1), hold)
    return mix * gain[:, None]


def lufs(path):
    """The integrated loudness of a file, by ffmpeg."""
    done = subprocess.run(['ffmpeg', '-hide_banner', '-nostats', '-i', path, '-af', 'ebur128', '-f', 'null', '-'],
                          capture_output=True, text=True)
    lines = [line for line in done.stderr.splitlines() if line.strip().startswith('I:')]
    return float(lines[-1].split()[1])


def master(mix, path, target=-15.0):
    """Set the loudness of the whole at the target, its peaks under -1.2 dBFS, and write it."""
    ceiling = 10 ** (-1.2 / 20)
    gain = 1.0
    for _ in range(3):
        out = limit(mix * gain, ceiling)
        wavfile.write(path, RATE, (out * 32767).astype(np.int16))
        gain *= 10 ** ((target - lufs(path)) / 20)
    return out


def score():
    """The parts with their notes, the same at each call."""
    RNG.seed(11)
    return [guitar(), pad(), strings(), bass(), marimba(), vibes(), lead(), strum(), pizz(), drums()]


def mix_parts(wav):
    """Render the parts, mix them and write the whole as a WAV file."""
    total = int(SECONDS * RATE)
    dry = np.zeros((total, 2))
    wet = np.zeros((total, 2))
    for part in score():
        audio = render(part)
        audio = highpass(audio, part.low)
        gain = 10 ** ((part.level - loudness(audio)) / 20)
        audio = balance(audio * gain, part.pan)
        dry += audio
        wet += audio * part.send
    for start, audio in (riser(at(19) * BEAT, 2 * BAR), impact(at(21) * BEAT, 0.8), impact(at(33) * BEAT, 1.2)):
        audio = audio * 10 ** (-16 / 20)
        dry[start:start + len(audio)] += audio[:total - start]
        wet[start:start + len(audio)] += audio[:total - start] * 0.3
    mix = dry + reverb(wet) * 0.9
    lift = np.ones(total)
    for name, first, count in SECTIONS:
        lift[int((first - 1) * BAR * RATE):int((first - 1 + count) * BAR * RATE)] = 10 ** (LIFT.get(name, 0.0) / 20)
    mix *= uniform_filter1d(lift, int(0.8 * RATE))[:, None]
    fade = int(1.6 * RATE)
    mix[-fade:] *= np.linspace(1.0, 0.0, fade)[:, None] ** 2
    master(mix, wav)


def provenance():
    """The provenance of the folder."""
    return {"format": "game.provenance", "version": 1, "files": {NAME: {
        "author": "Byron 3D Games Studio",
        "source": "generated",
        "license": "GPL-3.0-or-later",
        "tools": TOOLS,
        "comment": "The score is written in the script and played by FluidSynth with the samples of the FluidR3 GM "
                   "sound font (MIT, Frank Wen and contributors). No generative model, no recording."}}}


def write(folder):
    """Write the music and its provenance into a folder."""
    global WORK
    if np is None:
        raise SystemExit("generate-music: numpy and scipy are needed to render the music")
    for tool in ("fluidsynth", "ffmpeg"):
        if shutil.which(tool) is None:
            raise SystemExit(f"generate-music: {tool} is needed to render the music")
    if hashlib.sha256(Path(SF2).read_bytes()).hexdigest() != SF2_SHA256:
        raise SystemExit(f"generate-music: {SF2} is not the sound font the music is made with")
    folder.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as work:
        WORK = work
        wav = os.path.join(work, "music.wav")
        mix_parts(wav)
        subprocess.run(["ffmpeg", "-hide_banner", "-loglevel", "error", "-y", "-i", wav, "-map_metadata", "-1",
                        "-fflags", "+bitexact", "-flags:a", "+bitexact", "-ar", str(MP3_RATE), "-ac", "2",
                        "-c:a", "libmp3lame", "-b:a", f"{MP3_KBPS}k", "-id3v2_version", "0", "-write_id3v1", "0",
                        str(folder / NAME)], check=True)
    (folder / PROVENANCE).write_text(json.dumps(provenance(), indent=2) + "\n", encoding="utf-8", newline="\n")


def differences(committed):
    """What differs between two runs, and between a run and the committed files."""
    found = []
    with tempfile.TemporaryDirectory() as first, tempfile.TemporaryDirectory() as second:
        write(Path(first))
        write(Path(second))
        for name in (NAME, PROVENANCE):
            one = (Path(first) / name).read_bytes()
            if one != (Path(second) / name).read_bytes():
                found.append(f"{name}: two runs differ")
            if not (committed / name).is_file() or one != (committed / name).read_bytes():
                found.append(f"{name}: differs from the committed file")
    return found


def main(arguments):
    parser = argparse.ArgumentParser(description="Generate the music of the game.")
    parser.add_argument("--output", type=Path, help="folder to write instead of the resources")
    parser.add_argument("--check", action="store_true", help="compare two runs and the committed files")
    options = parser.parse_args(arguments)
    if options.check:
        found = differences(RESOURCES)
        for difference in found:
            print(difference)
        print(f"{'FAILED' if found else 'OK'}: 2 file(s), {len(found)} difference(s)")
        return 1 if found else 0
    write(options.output or RESOURCES)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
