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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.MixerGroup;

/**
 * Test {@link SoundOutput}.
 */
final class SoundOutputTest
{
    /** The inbox. */
    private final Inbox inbox = SoundTrack.createInbox();
    /** What is logged. */
    private final List<LogLevel> levels = new ArrayList<>();
    /** The log. */
    private final Log log = new Log((level, message, error) -> levels.add(level));

    /**
     * Fail as a platform without a device.
     * 
     * @param unused The inbox.
     * @return Nothing.
     */
    private static AudioBackend refuse(Inbox unused)
    {
        throw new IllegalStateException("No line");
    }

    /**
     * Test the life of an output: opened with its audio told, then closed, twice without harm.
     */
    @Test
    void testOpen()
    {
        final FakeAudioBackend backend = new FakeAudioBackend(inbox);
        final List<Audio> told = new ArrayList<>();
        try (SoundOutput output = new SoundOutput(given ->
        {
            assertSame(inbox, given);
            return backend;
        }, told::add))
        {
            assertEquals(Optional.empty(), output.getAudio());

            output.open(inbox, log);
            assertEquals(told, List.of(output.getAudio().orElseThrow()));
            assertFalse(backend.isClosed());

            output.close();
            assertTrue(backend.isClosed());
            assertEquals(Optional.empty(), output.getAudio());
        }
        assertEquals(List.of(), levels);
    }

    /**
     * Test an output without a device: no audio, and no warning.
     */
    @Test
    void testNoDevice()
    {
        final List<Audio> told = new ArrayList<>();
        try (SoundOutput output = new SoundOutput(SoundOutputTest::refuse, told::add))
        {
            output.open(inbox, log);
            assertEquals(Optional.empty(), output.getAudio());
            assertEquals(List.of(), levels);

            log.setLevel(LogLevel.INFO);
            output.open(inbox, log);
            assertEquals(List.of(LogLevel.INFO), levels);
        }
        assertEquals(List.of(), told);
    }

    /**
     * Test the volume: the one the player chose for all the sounds, the one of the beach shown for its own alone, and
     * silence.
     */
    @Test
    void testVolume()
    {
        try (SoundOutput output = new SoundOutput(FakeAudioBackend::new))
        {
            output.setVolume(0.5);
            output.open(inbox, log);
            final Audio audio = output.getAudio().orElseThrow();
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
}
