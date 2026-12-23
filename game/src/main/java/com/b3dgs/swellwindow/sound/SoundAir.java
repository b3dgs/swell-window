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
import com.b3dgs.swellwindow.air.AirScene;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.SkyRule;

/**
 * The sounds of the air, heard everywhere on the beach: the rain and the wind, each a loop that is there only while it
 * is heard, as loud as what is drawn, both under the sea.
 */
final class SoundAir
{
    /** The rain. */
    private final SoundLoop rain;
    /** The wind. */
    private final SoundLoop wind;

    /**
     * Create the sounds.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundAir(Audio audio, SoundBank bank)
    {
        super();
        rain = new SoundLoop(audio, bank.get(SoundName.RAIN));
        wind = new SoundLoop(audio, bank.get(SoundName.WIND));
    }

    /**
     * Get the volume of the rain.
     * 
     * @param strength The strength of the rain, from 0 to 1.
     * @return The volume, from 0 to {@link AirTuning#SOUND_RAIN}, that starts from nothing.
     */
    static double getRainGain(double strength)
    {
        final double there = Math.min(1.0, strength / AirTuning.SKY_LEAST);
        return there * Curve.mix(AirTuning.SOUND_RAIN_LEAST, AirTuning.SOUND_RAIN, strength);
    }

    /**
     * Get the volume of the wind.
     * 
     * @param speed The speed of the wind, in knots.
     * @return The volume, 0 in a light wind, to {@link AirTuning#SOUND_WIND}.
     */
    static double getWindGain(double speed)
    {
        return AirTuning.SOUND_WIND
               * SkyRule.part(speed, AirTuning.SOUND_WIND_LEAST, AirTuning.SOUND_WIND_FULL);
    }

    /**
     * Follow the sky.
     * 
     * @param air The sky.
     */
    void update(AirScene air)
    {
        rain.follow(getRainGain(air.getShown().rain()));
        wind.follow(getWindGain(air.getBreeze().getSpeed()));
    }
}
