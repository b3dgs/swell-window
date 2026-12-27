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
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.MixerGroup;

/**
 * Test {@link SoundOutput}.
 */
final class SoundOutputTest
{
    /**
     * Test the volume: the one the player chose for all the sounds, the one of the beach shown for its own alone, and
     * silence.
     */
    @Test
    void testVolume()
    {
        final Audio audio = new Audio(new FakeAudioBackend(SoundTrack.createInbox()));
        final SoundOutput output = new SoundOutput(audio);
        assertSame(audio, output.getAudio());
        assertEquals(SoundTuning.SOUND_MASTER, audio.getMasterGain(), 1.0e-9);
        output.setVolume(0.5);
        assertEquals(0.5 * SoundTuning.SOUND_MASTER, audio.getMasterGain(), 1.0e-9);
        output.setScene(0.4);
        assertEquals(0.5 * SoundTuning.SOUND_MASTER, audio.getMasterGain(), 1.0e-9);
        assertEquals(0.4, audio.getGroup(MixerGroup.EFFECTS).getGain());
        assertEquals(1.0, audio.getGroup(MixerGroup.UI).getGain());
        output.setVolume(1.0);
        assertEquals(SoundTuning.SOUND_MASTER, audio.getMasterGain(), 1.0e-9);
        output.setVolume(0.0);
        assertEquals(0.0, audio.getMasterGain());
    }
}
