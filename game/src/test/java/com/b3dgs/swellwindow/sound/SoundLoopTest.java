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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link SoundLoop}.
 */
final class SoundLoopTest
{
    /** The backend. */
    private final FakeAudioBackend backend = new FakeAudioBackend(SoundTrack.createInbox());
    /** The sounds. */
    private final SoundBank bank = new SoundBank(Game.createResources(), EnumSet.of(SoundName.RIDE));
    /** The loop. */
    private final SoundLoop loop = new SoundLoop(new Audio(backend), bank.get(SoundName.RIDE));

    /**
     * Release the sounds.
     */
    @AfterEach
    void close()
    {
        bank.close();
    }

    /**
     * Test that a loop plays once, with its volume and its pitch followed at once, until its volume is 0.
     */
    @Test
    void testFollow()
    {
        assertFalse(loop.isOn());
        loop.release();
        loop.follow(0.0);
        assertEquals(0, backend.getPlayingCount());

        loop.setPitch(0.9);
        loop.follow(0.5);
        assertTrue(loop.isOn());
        assertTrue(backend.isLooping(1));
        assertEquals(0.5, backend.getGain(1));
        assertEquals(0.9, backend.getPitch(1));
        loop.setPitch(1.2);
        loop.follow(0.3);
        assertEquals(1, backend.getPlayed().size());
        assertEquals(0.3, backend.getGain(1));
        assertEquals(1.2, backend.getPitch(1));
        loop.follow(0.0);
        assertFalse(loop.isOn());
        assertEquals(0, backend.getPlayingCount());
    }

    /**
     * Test that a loop released goes silent, then stops, and that one that starts again meanwhile is heard whole.
     */
    @Test
    void testRelease()
    {
        loop.follow(0.5);
        loop.release();
        assertFalse(loop.isOn());
        assertTrue(backend.isFading(1));
        assertEquals(0.0, backend.getFadeTarget(1));
        loop.update(SoundTuning.SOUND_RELEASE_SECONDS / 2.0);
        loop.release();
        assertTrue(backend.isPlaying(1));
        loop.update(SoundTuning.SOUND_RELEASE_SECONDS);
        assertFalse(backend.isPlaying(1));

        loop.follow(0.5);
        loop.release();
        loop.follow(0.4);
        assertTrue(loop.isOn());
        assertEquals(1, backend.getPlayingCount());
        assertFalse(backend.isFading(3));
        assertEquals(0.4, backend.getGain(3));
        loop.update(2.0 * SoundTuning.SOUND_RELEASE_SECONDS);
        assertTrue(backend.isPlaying(3));
    }
}
