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

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.ui.ScreenCue;

/**
 * Test {@link SoundCues}.
 */
final class SoundCuesTest
{
    /**
     * Test that each cue has its own sound, over a beach that is lowered, with the volume of the player, off included.
     */
    @Test
    void testCues()
    {
        final Inbox inbox = SoundTrack.createInbox();
        final FakeAudioBackend backend = new FakeAudioBackend(inbox);
        try (SoundOutput output = new SoundOutput(given -> backend))
        {
            output.open(inbox, new Log());
            output.setScene(0.4);
            output.setVolume(0.5);
            try (SoundCues cues = new SoundCues(output.getAudio().orElseThrow(), Game.createResources()))
            {
                for (final ScreenCue cue : ScreenCue.values())
                {
                    cues.accept(cue);
                    assertEquals("UI_" + cue.name(), SoundCues.getName(cue).name());
                    assertEquals(0.5 * SoundTuning.SOUND_MASTER * SoundTuning.SOUND_SCREENS,
                                 backend.getGain(cue.ordinal() + 1),
                                 1.0E-9);
                }
                assertEquals(ScreenCue.values().length, backend.getPlayed().stream().distinct().count());
                output.setVolume(0.0);
                cues.accept(ScreenCue.BUY);
                assertEquals(0.0, backend.getGain(ScreenCue.values().length + 1));
            }
        }
    }
}
