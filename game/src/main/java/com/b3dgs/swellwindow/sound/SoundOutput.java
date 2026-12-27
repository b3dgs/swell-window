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
import com.b3dgs.lionengine.audio.MixerGroup;

/**
 * Where the sounds of the game go: the audio of a launcher, that opens and closes it, at the volumes of the game. On a
 * machine without a sound device it is silent, and the game plays the same.
 */
public final class SoundOutput
{
    /** The audio. */
    private final Audio audio;
    /** The volume of the beach shown, 1 for the one of a session. */
    private double scene = 1.0;
    /** The volume the player chose, from 0 to 1. */
    private double volume = 1.0;

    /**
     * Create an output, at the volume of a session.
     * 
     * @param audio The audio of the launcher.
     */
    public SoundOutput(Audio audio)
    {
        super();
        this.audio = audio;
        apply();
    }

    /**
     * Set the volume of the beach shown. The interface keeps its own.
     * 
     * @param scene The volume, 1 for the one of a session, from 0 to 1.
     */
    public void setScene(double scene)
    {
        this.scene = scene;
        apply();
    }

    /**
     * Set the volume the player chose, heard at once.
     * 
     * @param volume The volume, from 0 for silence to 1.
     */
    public void setVolume(double volume)
    {
        if (Double.compare(volume, this.volume) != 0)
        {
            this.volume = volume;
            apply();
        }
    }

    /**
     * Give the volume to the audio.
     */
    private void apply()
    {
        audio.setMasterGain(SoundTuning.SOUND_MASTER * volume);
        audio.getGroup(MixerGroup.EFFECTS).setGain(scene);
        SoundEar.getBehind(audio).setGain(scene);
    }

    /**
     * Get the audio to play the sounds with.
     * 
     * @return The audio.
     */
    public Audio getAudio()
    {
        return audio;
    }
}
