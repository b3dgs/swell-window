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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The foam that rolls on a side of the surfer, ahead or behind: one loop, that goes with the loudest of the waves
 * there. There is never more than one voice on each side, so that a set does not add up to a roar. When a wave goes by,
 * the loop goes softly to the next one.
 */
final class SoundRoll
{
    /** The volume under which the loop is not worth its voice. */
    private static final double SILENCE = 0.004;

    /** The loop. */
    private final SoundLoop loop;
    /** The volume. */
    private double gain;
    /** The side. */
    private double pan;
    /** The volume to go to. */
    private double nextGain;
    /** The side to go to. */
    private double nextPan;

    /**
     * Create a silent foam.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     * @param behind <code>true</code> for the one behind the surfer.
     */
    SoundRoll(Audio audio, SoundBank bank, boolean behind)
    {
        super();
        final var sound = bank.load(SoundName.FOAM);
        sound.setGroup(behind ? SoundEar.getBehind(audio).getId() : MixerGroup.EFFECTS);
        loop = new SoundLoop(audio, sound);
        loop.setPitch(behind ? SoundTuning.SOUND_BEHIND_PITCH : 1.0);
    }

    /**
     * Get the volume of a foam at the place of the surfer.
     * 
     * @param height Its height, in meters.
     * @param width Its width, in meters.
     * @return The volume, from 0 to {@link SoundTuning#SOUND_FOAM}.
     */
    static double getGain(double height, double width)
    {
        final double high = Curve.clamp(height / SoundTuning.SOUND_FOAM_HEIGHT, 0.0, 1.0);
        final double wide = Curve.clamp(width / SoundTuning.SOUND_WAVE_WIDTH, 0.0, 1.0);
        return SoundTuning.SOUND_FOAM * Values.lerp(SoundTuning.SOUND_FOAM_LOW, 1.0, high) * wide;
    }

    /**
     * Offer the foam of a wave, taken if it is the loudest of the step.
     * 
     * @param level Its volume at the surfer, from 0 to 1.
     * @param side Its side, from -1 to 1.
     */
    void offer(double level, double side)
    {
        if (level > nextGain)
        {
            nextGain = level;
            nextPan = side;
        }
    }

    /**
     * Go toward the loudest foam offered since the last step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        final double kept = StrictMath.exp(-stepSeconds / SoundTuning.SOUND_FOAM_SECONDS);
        loop.update(stepSeconds);
        final boolean on = loop.isOn();
        // a foam that starts to be heard starts on its side
        pan = on ? Values.lerp(nextPan, pan, kept) : nextPan;
        gain = Values.lerp(nextGain, gain, kept);
        loop.setPan(pan);
        if (on || gain > SILENCE)
        {
            loop.follow(gain > SILENCE ? gain : 0.0);
        }
        nextGain = 0.0;
    }

    /**
     * Let it go silent, until the next step.
     */
    void pause()
    {
        loop.release();
        gain = 0.0;
    }
}
