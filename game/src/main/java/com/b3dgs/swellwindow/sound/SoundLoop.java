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

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.ShortSound;

/**
 * A loop that plays while it has a volume. What it follows changes smoothly, so it does too.
 */
final class SoundLoop
{
    /** The audio. */
    private final Audio audio;
    /** The sound. */
    private final ShortSound sound;
    /** The voice. */
    private int voice = AudioBackend.NO_VOICE;

    /**
     * Create a loop that does not play yet.
     * 
     * @param audio The audio.
     * @param sound The sound.
     */
    SoundLoop(Audio audio, ShortSound sound)
    {
        super();
        this.audio = audio;
        this.sound = sound;
    }

    /**
     * Follow a volume.
     * 
     * @param gain The volume, 0 to stop.
     */
    void follow(double gain)
    {
        if (gain > 0.0)
        {
            sound.setGain(gain);
            if (voice == AudioBackend.NO_VOICE)
            {
                voice = audio.play(sound, Audio.MAX_PRIORITY);
            }
        }
        else if (voice != AudioBackend.NO_VOICE)
        {
            audio.stop(voice);
            voice = AudioBackend.NO_VOICE;
        }
    }
}
