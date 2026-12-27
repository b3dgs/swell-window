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
import com.b3dgs.lionengine.audio.SoundEmitter;

/**
 * A loop that plays while it has a volume. What it follows changes smoothly, so it does too; what ends at once is
 * released, and goes silent in a short time.
 */
final class SoundLoop
{
    /** The audio. */
    private final Audio audio;
    /** The sound. */
    private final ShortSound sound;
    /** The pitch and the side of the voice, in the middle until it is told. */
    private final SoundEmitter emitter = new SoundEmitter();
    /** The voice. */
    private int voice = AudioBackend.NO_VOICE;
    /** The time left to a loop released, in seconds, 0 for one that plays. */
    private double left;

    /**
     * Create a loop that does not play yet.
     * 
     * @param audio The audio.
     * @param sound The sound, looping.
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
     * @param gain The volume, from 0 to 1. At 0 the loop is stopped.
     */
    void follow(double gain)
    {
        if (gain > 0.0)
        {
            if (left > 0.0)
            {
                // the voice that goes silent is not the one that starts
                stop();
            }
            sound.setGain(gain);
            if (voice == AudioBackend.NO_VOICE)
            {
                voice = audio.play(sound, Audio.MAX_PRIORITY, emitter);
            }
        }
        else
        {
            stop();
        }
    }

    /**
     * Set the pitch, heard at once.
     * 
     * @param pitch The pitch, 1 for the one of the file.
     */
    void setPitch(double pitch)
    {
        emitter.setPitch(pitch);
    }

    /**
     * Set the side, heard at once.
     * 
     * @param pan The side, from -1 on the left to 1 on the right.
     */
    void setPan(double pan)
    {
        emitter.setPan(pan);
    }

    /**
     * Let the loop go silent, in {@link SoundTuning#SOUND_RELEASE_SECONDS}. Nothing if it does already.
     */
    void release()
    {
        if (isOn())
        {
            sound.fade(0.0, SoundTuning.SOUND_RELEASE_SECONDS);
            left = SoundTuning.SOUND_RELEASE_SECONDS;
        }
    }

    /**
     * Go on with the time: a loop released is stopped once silent.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        if (left > 0.0)
        {
            left -= stepSeconds;
            if (left <= 0.0)
            {
                stop();
            }
        }
    }

    /**
     * Stop the loop at once.
     */
    void stop()
    {
        left = 0.0;
        if (voice != AudioBackend.NO_VOICE)
        {
            audio.stop(voice);
            voice = AudioBackend.NO_VOICE;
        }
    }

    /**
     * Check if the loop plays and is not released.
     * 
     * @return <code>true</code> if so.
     */
    boolean isOn()
    {
        return voice != AudioBackend.NO_VOICE && left <= 0.0;
    }
}
