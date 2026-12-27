/*
 * Copyright (C) 2013-2026 Byron 3D Games Studio (www.b3dgs.com) Pierre-Alexandre (contact@b3dgs.com)
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.b3dgs.swellwindow.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.MixerGroup;

/**
 * Test {@link SoundEar}.
 */
final class SoundEarTest
{
    /** The precision of the comparisons. */
    private static final double PRECISION = 1.0E-9;

    /** The ears. */
    private final SoundEar ear = new SoundEar();

    /**
     * Create the test with a surfer beyond the break.
     */
    SoundEarTest()
    {
        super();
        ear.go(1000.0, 200.0);
    }

    /**
     * Test that a wave is louder nearer, that the last meters count the most, and that it is still heard from far, then
     * no more.
     */
    @Test
    void testGain()
    {
        assertEquals(1.0, SoundEar.getGain(0.0), PRECISION);
        assertEquals(1.0, SoundEar.getGain(SoundTuning.SOUND_EAR_NEAR), PRECISION);
        final double half = SoundTuning.SOUND_EAR_NEAR + SoundTuning.SOUND_EAR_HALF;
        assertEquals(0.5, SoundEar.getGain(half), PRECISION);
        assertEquals(0.25, SoundEar.getGain(half + 2.0 * SoundTuning.SOUND_EAR_HALF), PRECISION);
        double before = 1.0;
        for (double away = SoundTuning.SOUND_EAR_NEAR + 1.0; away < SoundTuning.SOUND_FAR; away += 1.0)
        {
            final double gain = SoundEar.getGain(away);
            assertTrue(gain < before && gain > 0.0, "at " + away);
            before = gain;
        }
        assertTrue(SoundEar.getGain(250.0) > 0.15);
        assertEquals(0.0, SoundEar.getGain(SoundTuning.SOUND_FAR), PRECISION);
        assertEquals(0.0, SoundEar.getGain(2.0 * SoundTuning.SOUND_FAR), PRECISION);
        assertEquals(SoundEar.getGain(50.0), ear.getGain(1030.0, 240.0), PRECISION);
        assertEquals(SoundEar.getGain(50.0), ear.getGain(970.0, 160.0), PRECISION);
        assertEquals(1.0, ear.getFoamGain(1000.0, 205.0), PRECISION);
        assertTrue(ear.getFoamGain(1030.0, 240.0) < ear.getGain(1030.0, 240.0));
    }

    /**
     * Test that a wave is on the side where it breaks, in the middle ahead and behind, never all in an ear, and that it
     * goes from a side to the other with the surfer.
     */
    @Test
    void testPan()
    {
        assertEquals(0.0, ear.getPan(1000.0, 300.0), PRECISION);
        assertEquals(0.0, ear.getPan(1000.0, 100.0), PRECISION);
        assertEquals(-ear.getPan(1080.0, 260.0), ear.getPan(920.0, 260.0), PRECISION);
        assertTrue(ear.getPan(1080.0, 260.0) > 0.5, "a wave aside " + ear.getPan(1080.0, 260.0));
        assertTrue(ear.getPan(1020.0, 320.0) < 0.15, "a wave ahead " + ear.getPan(1020.0, 320.0));
        assertTrue(ear.getPan(1400.0, 200.0) < SoundTuning.SOUND_EAR_SIDE);
        assertTrue(ear.getPan(1400.0, 200.0) > 0.95 * SoundTuning.SOUND_EAR_SIDE);
        double before = ear.getPan(1100.0, 200.0);
        for (double x = 1000.0; x <= 1200.0; x += 1.0)
        {
            ear.go(x, 200.0);
            final double pan = ear.getPan(1100.0, 200.0);
            assertTrue(x < 1001.0 || before - pan > 0.0 && before - pan < 0.05, "no jump at " + x);
            before = pan;
        }
        assertTrue(before < -0.7);
    }

    /**
     * Test what is behind: only the side of the shore, in a group of its own that is muffled, the same each time.
     */
    @Test
    void testBehind()
    {
        assertTrue(ear.isBehind(1000.0, 190.0));
        assertTrue(ear.isBehind(1080.0, 150.0));
        assertFalse(ear.isBehind(1100.0, 190.0), "beside");
        assertFalse(ear.isBehind(1000.0, 250.0), "ahead");
        final Audio audio = new Audio(new FakeAudioBackend(SoundTrack.createInbox(), 4));
        final MixerGroup behind = SoundEar.getBehind(audio);
        assertSame(behind, SoundEar.getBehind(audio));
        assertEquals(SoundTuning.SOUND_BEHIND_HERTZ, behind.getLowPass(), PRECISION);
        assertEquals(Audio.NO_LOW_PASS, audio.getGroup(MixerGroup.EFFECTS).getLowPass(), PRECISION);
    }

    /**
     * Test that the closest parts of a wide wave lead its place.
     */
    @Test
    void testWeight()
    {
        assertTrue(ear.weigh(1010.0, 210.0) > 10.0 * ear.weigh(1100.0, 210.0));
        assertEquals(ear.weigh(1050.0, 210.0), ear.weigh(950.0, 190.0), PRECISION);
    }
}
