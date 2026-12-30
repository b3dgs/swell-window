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

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.PcmFormat;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link SoundMusic}.
 */
final class SoundMusicTest
{
    /** The sample rate of the music, in Hz. */
    private static final int RATE = 44_100;

    /**
     * Test that the music is silent until a screen is shown, loops over the lowered beach with the volume of the
     * player, fades for a session and starts again from its beginning after it, twice the same.
     */
    @Test
    void testScreensAndSession()
    {
        final Inbox inbox = SoundTrack.createInbox();
        final FakeAudioBackend backend = new FakeAudioBackend(inbox);
        final SoundOutput output = new SoundOutput(new Audio(backend));
        output.setScene(0.4);
        output.setVolume(0.5);
        try (SoundMusic music = new SoundMusic(output.getAudio(), Game.createResources(), new Log()))
        {
            assertFalse(music.isPlaying());
            music.update(false);
            assertEquals(0, backend.getPlayingCount());

            for (int round = 0; round < 2; round++)
            {
                music.update(true);
                music.update(true);
                assertTrue(music.isPlaying());
                assertFalse(music.isFailed());
                assertEquals(1, backend.getStreamVoices().size());
                final int voice = backend.getStreamVoices().get(0).intValue();
                assertEquals(new PcmFormat(RATE, PcmFormat.STEREO), backend.getStreams().get(round).getFormat());
                assertEquals(0.5 * SoundTuning.SOUND_MASTER * SoundTuning.SOUND_MUSIC, backend.getGain(voice), 1.0E-9);
                assertEquals(0L, backend.getPlayedFrames(voice));

                // heard for a while, and still there
                backend.advance(RATE);
                inbox.deliverAll();
                assertTrue(music.isPlaying());
                assertEquals(RATE, backend.getPlayedFrames(voice));

                // the volume of the player, off included
                output.setVolume(0.0);
                assertEquals(0.0, backend.getGain(voice));
                output.setVolume(0.5);

                // a session: faded, then stopped
                music.update(false);
                assertTrue(backend.isFading(voice));
                assertEquals(0.0, backend.getFadeTarget(voice));
                backend.advance((int) Math.ceil(SoundTuning.SOUND_MUSIC_FADE * RATE) + 1);
                inbox.deliverAll();
                assertFalse(music.isPlaying());
                assertEquals(0, backend.getPlayingCount());
            }
        }
        assertEquals(0, backend.getPlayingCount());
    }

    /**
     * Test that the screens that come back before the end of the fade have their music from its beginning, that goes
     * on once the fade would have ended.
     */
    @Test
    void testBackBeforeTheEndOfTheFade()
    {
        final Inbox inbox = SoundTrack.createInbox();
        final FakeAudioBackend backend = new FakeAudioBackend(inbox);
        final Audio audio = new Audio(backend);
        try (SoundMusic music = new SoundMusic(audio, Game.createResources(), new Log()))
        {
            music.update(true);
            backend.advance(RATE);
            music.update(false);
            music.update(true);
            assertEquals(1, backend.getStreamVoices().size());
            final int voice = backend.getStreamVoices().get(0).intValue();
            assertFalse(backend.isFading(voice));
            assertEquals(SoundTuning.SOUND_MUSIC, backend.getGain(voice), 1.0E-9);
            backend.advance(RATE);
            inbox.deliverAll();
            assertTrue(music.isPlaying());
            assertEquals(RATE, backend.getPlayedFrames(voice));
        }
    }

    /**
     * Test that the music loops: it still plays after more than its length.
     */
    @Test
    void testLoop()
    {
        final Inbox inbox = SoundTrack.createInbox();
        final FakeAudioBackend backend = new FakeAudioBackend(inbox);
        try (SoundMusic music = new SoundMusic(new Audio(backend), Game.createResources(), new Log()))
        {
            music.update(true);
            final int voice = backend.getStreamVoices().get(0).intValue();
            for (int second = 0; second < 125; second++)
            {
                backend.advance(RATE);
                inbox.deliverAll();
            }
            assertTrue(music.isPlaying());
            assertEquals(125L * RATE, backend.getPlayedFrames(voice));
        }
    }

    /**
     * Test that a game whose music cannot be read goes on without it, tells it once and does not try again.
     */
    @Test
    void testMissing()
    {
        final FakeAudioBackend backend = new FakeAudioBackend(SoundTrack.createInbox());
        final List<LogLevel> told = new ArrayList<>();
        final Log log = new Log((level, message, error) -> told.add(level));
        try (SoundMusic music = new SoundMusic(new Audio(backend), new Resources(new MemoryProvider()), log))
        {
            music.update(true);
            assertTrue(music.isFailed());
            assertFalse(music.isPlaying());
            music.update(false);
            music.update(true);
            assertEquals(0, backend.getPlayingCount());
        }
        assertEquals(List.of(LogLevel.WARNING), told);
    }
}
