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
import com.b3dgs.swellwindow.common.Curve;

/**
 * The ears of the surfer, turned to the ocean: how loud a wave is there, and on which side. The view has no part in it.
 * The volume falls fast near the surfer and slowly far from it. What is on the side of the shore, behind, is a little
 * dull and low: the two ears cannot tell it from what is ahead.
 */
final class SoundEar
{
    /** The group of the sounds behind the surfer. */
    private static final String BEHIND = "behind";

    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;

    /**
     * Create at the start of the beach.
     */
    SoundEar()
    {
        super();
    }

    /**
     * Get the group of the sounds behind the surfer, muffled.
     * 
     * @param audio The audio, that has it from the first time on.
     * @return The group.
     */
    static MixerGroup getBehind(Audio audio)
    {
        if (!audio.hasGroup(BEHIND))
        {
            audio.addGroup(BEHIND).setLowPass(SoundTuning.SOUND_BEHIND_HERTZ);
        }
        return audio.getGroup(BEHIND);
    }

    /**
     * Get the volume of a wave at a distance.
     * 
     * @param away The distance, in meters.
     * @return The part of its volume, from 0 to 1.
     */
    static double getGain(double away)
    {
        final double beyond = Math.max(0.0, away - SoundTuning.SOUND_EAR_NEAR);
        final double last = SoundTuning.SOUND_FAR * SoundTuning.SOUND_EAR_LAST;
        final double end = Curve.clamp((away - last) / (SoundTuning.SOUND_FAR - last), 0.0, 1.0);
        return SoundTuning.SOUND_EAR_HALF / (SoundTuning.SOUND_EAR_HALF + beyond) * (1.0 - Curve.smooth(end));
    }

    /**
     * Go to the place of the surfer.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     */
    void go(double placeX, double placeY)
    {
        x = placeX;
        y = placeY;
    }

    /**
     * Get the volume of a wave at a place.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The part of its volume, from 0 to 1.
     */
    double getGain(double placeX, double placeY)
    {
        return getGain(StrictMath.hypot(placeX - x, placeY - y));
    }

    /**
     * Get the volume of the foam that rolls at a place: it is not heard as far as a wave that breaks.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The part of its volume, from 0 to 1.
     */
    double getFoamGain(double placeX, double placeY)
    {
        final double gain = getGain(placeX, placeY);
        return gain * gain;
    }

    /**
     * Get the side of a place: the way to it, softened close to the surfer.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The side, from -1 on the left to 1 on the right.
     */
    double getPan(double placeX, double placeY)
    {
        final double along = placeX - x;
        final double out = StrictMath.hypot(placeY - y, SoundTuning.SOUND_EAR_WIDTH);
        return SoundTuning.SOUND_EAR_SIDE * along / StrictMath.hypot(along, out);
    }

    /**
     * Check if a place is behind the surfer, and not only beside it.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return <code>true</code> on the side of the shore, <code>false</code> aside and on the side of the ocean.
     */
    boolean isBehind(double placeX, double placeY)
    {
        return y - placeY > SoundTuning.SOUND_BEHIND_SLOPE * Math.abs(placeX - x);
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get how much a place counts in where a wide wave is heard from: the closest parts lead.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The weight, over 0.
     */
    double weigh(double placeX, double placeY)
    {
        final double along = placeX - x;
        final double out = placeY - y;
        return 1.0 / (along * along + out * out + SoundTuning.SOUND_EAR_NEAR * SoundTuning.SOUND_EAR_NEAR);
    }
}
